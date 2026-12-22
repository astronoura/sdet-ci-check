#!/usr/bin/env bash
# Probe: what the shop's database holds, and what the API writes there.
set -uo pipefail
cd "$(dirname "$0")/.."
compose="docker compose -f docker/shop/docker-compose.yml"
sql() { $compose exec -T mariadb mysql -uuser -proot toolshop -e "$1"; }
api="http://localhost:8091"
j() { echo "--- $*"; }

j versions; $compose exec -T mariadb mysql --version; $compose exec -T laravel-api php -v | head -1
j tables; sql "SHOW TABLES"
for t in users carts cart_items invoices invoicelines invoice_items payments payment_details products brands categories favorites; do
  j "describe $t"; sql "SHOW CREATE TABLE $t\G" 2>&1 | head -60
done
j counts; sql "SELECT (SELECT COUNT(*) FROM products) p, (SELECT COUNT(*) FROM users) u, (SELECT COUNT(*) FROM invoices) i, (SELECT COUNT(*) FROM carts) c"
j "users"; sql "SELECT id, first_name, last_name, email, role, LEFT(password, 7) pw, created_at FROM users"
j "products"; sql "SELECT * FROM products ORDER BY name LIMIT 4\G"
j "out of stock"; sql "SELECT id, name, price, in_stock FROM products WHERE in_stock = 0"
j "grants"; sql "SHOW GRANTS"
j "api docs"; $compose exec -T laravel-api sh -c 'ls storage/api-docs; ls /var/www | head -30'
$compose exec -T laravel-api sh -c 'cat storage/api-docs/api-docs.json' > /tmp/docs.json
jq '.info.version, (.paths | keys)' /tmp/docs.json
jq '.paths["/users/register"].post.requestBody, .paths["/invoices"].post.requestBody, .paths["/carts/{id}"].post.requestBody' /tmp/docs.json
jq '.components.schemas | keys' /tmp/docs.json
jq '.components.schemas | to_entries[] | select(.key|test("User|Invoice|Cart|Payment";"i")) | {key, req: .value.required, props: (.value.properties|keys?)}' /tmp/docs.json

stamp=$(date +%s)
email="probe-$stamp@example.com"
body=$(jq -n --arg e "$email" '{first_name:"Probe",last_name:"Tester",dob:"1990-02-03",phone:"0123456789",email:$e,password:"Str0ng-Pass!word42",address:{street:"1 Test Street",city:"Cairo",state:"Cairo",country:"EG",postal_code:"11511"}}')
j register; curl -s -w ' [%{http_code}]\n' -H 'Content-Type: application/json' -H 'Accept: application/json' -d "$body" $api/users/register
j "register again"; curl -s -w ' [%{http_code}]\n' -H 'Content-Type: application/json' -H 'Accept: application/json' -d "$body" $api/users/register
j "weak password"; curl -s -w ' [%{http_code}]\n' -H 'Content-Type: application/json' -H 'Accept: application/json' -d "$(echo "$body" | jq '.email="weak-'$stamp'@example.com" | .password="password"')" $api/users/register
j "pwned password"; curl -s -w ' [%{http_code}]\n' -H 'Content-Type: application/json' -H 'Accept: application/json' -d "$(echo "$body" | jq '.email="pwned-'$stamp'@example.com" | .password="Password123!"')" $api/users/register
j "user row"; sql "SELECT * FROM users WHERE email='$email'\G"
j login; tok=$(curl -s -H 'Content-Type: application/json' -H 'Accept: application/json' -d "{\"email\":\"$email\",\"password\":\"Str0ng-Pass!word42\"}" $api/users/login | tee /dev/stderr | jq -r .access_token); echo
j "wrong password x4"; for i in 1 2 3 4; do curl -s -w ' [%{http_code}]\n' -H 'Content-Type: application/json' -H 'Accept: application/json' -d "{\"email\":\"$email\",\"password\":\"nope\"}" $api/users/login; done
j "login after"; curl -s -w ' [%{http_code}]\n' -H 'Content-Type: application/json' -H 'Accept: application/json' -d "{\"email\":\"$email\",\"password\":\"Str0ng-Pass!word42\"}" $api/users/login | cut -c1-80
sql "SELECT id,email,failed_login_attempts,enabled FROM users WHERE email='$email'" 2>&1
j me; curl -s -H "Authorization: Bearer $tok" -H 'Accept: application/json' $api/users/me; echo
pid=$(curl -s "$api/products?page=1" | jq -r '.data[0].id'); price=$(curl -s "$api/products/$pid" | jq -r .price); echo "product $pid price $price"
pid2=$(curl -s "$api/products?page=1" | jq -r '.data[1].id')
j cart; cart=$(curl -s -X POST -H 'Accept: application/json' $api/carts | tee /dev/stderr | jq -r .id); echo
curl -s -w ' [%{http_code}]\n' -H 'Content-Type: application/json' -H 'Accept: application/json' -d "{\"product_id\":\"$pid\",\"quantity\":2}" $api/carts/$cart
curl -s -w ' [%{http_code}]\n' -H 'Content-Type: application/json' -H 'Accept: application/json' -d "{\"product_id\":\"$pid2\",\"quantity\":1}" $api/carts/$cart
curl -s -H 'Accept: application/json' $api/carts/$cart; echo
j "cart rows"; sql "SELECT * FROM carts WHERE id='$cart'\G"; sql "SELECT * FROM cart_items WHERE cart_id='$cart'\G"
j invoice; inv=$(jq -n --arg c "$cart" '{billing_street:"1 Test Street",billing_city:"Cairo",billing_state:"Cairo",billing_country:"EG",billing_postal_code:"11511",payment_method:"cash-on-delivery",cart_id:$c,payment_details:{}}')
curl -s -w ' [%{http_code}]\n' -H "Authorization: Bearer $tok" -H 'Content-Type: application/json' -H 'Accept: application/json' -d "$inv" $api/invoices | tee /tmp/inv.txt
j "invoice rows"; sql "SELECT * FROM invoices ORDER BY created_at DESC LIMIT 1\G"
for t in invoicelines invoice_items payments payment_details; do sql "SELECT * FROM $t ORDER BY 1 DESC LIMIT 3\G" 2>&1 | head -40; done
j "cart after"; sql "SELECT COUNT(*) FROM carts WHERE id='$cart'"; sql "SELECT COUNT(*) FROM cart_items WHERE cart_id='$cart'"
j "stock after"; sql "SELECT id,name,stock,in_stock FROM products WHERE id IN ('$pid','$pid2')" 2>&1
j "invoices api"; curl -s -H "Authorization: Bearer $tok" -H 'Accept: application/json' "$api/invoices" | jq '.data[0] // .' | head -60
j "out of stock into cart"; oos=$(sql "SELECT id FROM products WHERE in_stock=0 LIMIT 1" | tail -1); echo "oos=$oos"
c2=$(curl -s -X POST -H 'Accept: application/json' $api/carts | jq -r .id); curl -s -w ' [%{http_code}]\n' -H 'Content-Type: application/json' -H 'Accept: application/json' -d "{\"product_id\":\"$oos\",\"quantity\":1}" $api/carts/$c2
j "unknown product into cart"; curl -s -w ' [%{http_code}]\n' -H 'Content-Type: application/json' -H 'Accept: application/json' -d '{"product_id":"01NOPE","quantity":1}' $api/carts/$c2
j "ui files"; $compose exec -T angular-ui sh -c 'ls; ls dist 2>/dev/null | head; find / -name "main*.js" -path "*dist*" 2>/dev/null | head -3' 2>&1 | head -20
mainjs=$($compose exec -T angular-ui sh -c 'find / -name "main*.js" -not -path "/proc/*" 2>/dev/null | head -1')
echo "main: $mainjs"
$compose exec -T angular-ui sh -c "grep -oE 'localStorage\.(setItem|getItem)\(\"[^\"]+\"' $mainjs | sort | uniq -c; grep -oE 'sessionStorage\.(setItem|getItem)\(\"[^\"]+\"' $mainjs | sort | uniq -c" 2>&1 | head -30
j "integrity"; sql "SELECT i.invoice_number, i.total, (SELECT SUM(l.unit_price*l.quantity) FROM invoice_items l WHERE l.invoice_id=i.id) lines FROM invoices i ORDER BY i.created_at DESC LIMIT 5" 2>&1
j "seed invoices"; sql "SELECT COUNT(*), MIN(created_at), MAX(created_at) FROM invoices"
