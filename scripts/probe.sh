#!/usr/bin/env bash
# Probe 3: an order from start to finish, and what each layer shows.
set -uo pipefail
cd "$(dirname "$0")/.."
compose="docker compose -f docker/shop/docker-compose.yml"
sql() { $compose exec -T mariadb mysql -h 127.0.0.1 -uuser -proot toolshop -e "$1"; }
api="http://localhost:8091"
j() { echo "--- $*"; }
H=(-H 'Content-Type: application/json' -H 'Accept: application/json')

j "address rule"; $compose exec -T laravel-api sh -c 'sed -n 1,72p app/Rules/AddressMatchesCountry.php'
j "token key"; $compose exec -T angular-ui sh -c 'cat src/app/_services/token-storage.service.ts | head -30'
j "in_stock in the api"; $compose exec -T laravel-api sh -c 'grep -rn "in_stock" app/ | head -12'
j "eco"; $compose exec -T laravel-api sh -c 'grep -rln "eco_discount" app/ | head; grep -rn -A12 "function.*[Ee]co" app/Services/*.php 2>/dev/null | head -60'
j "invoice service"; $compose exec -T laravel-api sh -c 'ls app/Services; grep -rn "stock" app/Services app/Http/Controllers | head -20'
j "postcode lookup"; curl -s "$api/postcode-lookup?country=NL&postcode=1122AB" | head -c 400; echo; curl -s "$api/postcode-lookup?country=AT&postcode=1010" | head -c 400; echo

stamp=$(date +%s)
email="probe-$stamp@example.com"; pw='Str0ng-Pass!word42'
body=$(jq -n --arg e "$email" --arg p "$pw" '{first_name:"Probe",last_name:"Tester",dob:"1990-02-03",email:$e,password:$p,address:{street:"Test street 98",city:"Vienna",state:"Vienna",country:"AT",postal_code:"1010"}}')
j register; curl -s -w ' [%{http_code}]\n' "${H[@]}" -d "$body" $api/users/register | cut -c1-300
tok=$(curl -s "${H[@]}" -d "{\"email\":\"$email\",\"password\":\"$pw\"}" $api/users/login | jq -r .access_token)
echo "token length ${#tok}, parts $(echo "$tok" | tr -cd . | wc -c)"
echo "$tok" | cut -d. -f2 | tr '_-' '/+' | base64 -d 2>/dev/null; echo

j products; sql "SELECT id, name, price, stock, co2_rating, is_rental FROM products ORDER BY name LIMIT 60"
j "stock zero"; sql "SELECT id, name, stock FROM products WHERE stock = 0 OR stock IS NULL"
pid=$(sql "SELECT id FROM products WHERE name='Combination Pliers'" | tail -1); pid2=$(sql "SELECT id FROM products WHERE name='Claw Hammer'" | tail -1)
echo "pid=$pid pid2=$pid2"
j "product api"; curl -s $api/products/$pid | jq '{id,name,price,in_stock,stock,co2_rating,is_eco_friendly}' 2>/dev/null || curl -s $api/products/$pid | head -c 600

cart=$(curl -s -X POST "${H[@]}" $api/carts | jq -r .id)
curl -s -o /dev/null "${H[@]}" -d "{\"product_id\":\"$pid\",\"quantity\":3}" $api/carts/$cart
curl -s -o /dev/null "${H[@]}" -d "{\"product_id\":\"$pid2\",\"quantity\":1}" $api/carts/$cart
j "cart api"; curl -s "${H[@]}" $api/carts/$cart | jq 'del(.cart_items[].product.description)' | head -80
j "stock before"; sql "SELECT name, stock FROM products WHERE id IN ('$pid','$pid2')"
inv=$(jq -n --arg c "$cart" '{billing_street:"Test street 98",billing_city:"Vienna",billing_state:"Vienna",billing_country:"Austria",billing_postal_code:"1010",payment_method:"cash-on-delivery",cart_id:$c,payment_details:{}}')
j "invoice Austria"; curl -s -w ' [%{http_code}]\n' -H "Authorization: Bearer $tok" "${H[@]}" -d "$inv" $api/invoices | tee inv.json | cut -c1-600
inv2=$(echo "$inv" | jq '.billing_country="AT"')
j "invoice AT"; curl -s -w ' [%{http_code}]\n' -H "Authorization: Bearer $tok" "${H[@]}" -d "$inv2" $api/invoices | tee inv2.json | cut -c1-900
id=$(sed 's/ \[[0-9]*\]$//' inv2.json | jq -r .id 2>/dev/null); [ -z "$id" -o "$id" = null ] && id=$(sed 's/ \[[0-9]*\]$//' inv.json | jq -r .id 2>/dev/null)
echo "invoice id $id"
j "invoice row"; sql "SELECT * FROM invoices WHERE id='$id'\G"
j "invoice items"; sql "SELECT l.unit_price, l.quantity, l.discount_percentage, l.discounted_price, p.name, p.price FROM invoice_items l JOIN products p ON p.id=l.product_id WHERE l.invoice_id='$id'"
j "payment"; sql "SELECT * FROM payments WHERE invoice_id='$id'\G"; sql "SELECT * FROM payment_cash_on_delivery_details ORDER BY created_at DESC LIMIT 1\G"
j "stock after"; sql "SELECT name, stock FROM products WHERE id IN ('$pid','$pid2')"
j "cart after"; sql "SELECT COUNT(*) FROM carts WHERE id='$cart'"; sql "SELECT COUNT(*) FROM cart_items WHERE cart_id='$cart'"
j "invoice api"; curl -s -H "Authorization: Bearer $tok" -H 'Accept: application/json' $api/invoices/$id | jq 'del(.invoicelines[].product.description)' | head -90
j "same cart again"; curl -s -w ' [%{http_code}]\n' -H "Authorization: Bearer $tok" "${H[@]}" -d "$inv2" $api/invoices | cut -c1-300
j "invoices count"; sql "SELECT COUNT(*) FROM invoices WHERE user_id=(SELECT id FROM users WHERE email='$email')"
j "integrity totals"; sql "SELECT i.invoice_number, i.subtotal, i.total, (SELECT SUM(l.unit_price*l.quantity) FROM invoice_items l WHERE l.invoice_id=i.id) AS items FROM invoices i ORDER BY i.created_at DESC, i.invoice_number DESC LIMIT 5"
j "seed totals that differ"; sql "SELECT COUNT(*) FROM invoices i WHERE i.total <> (SELECT SUM(l.unit_price*l.quantity) FROM invoice_items l WHERE l.invoice_id=i.id)"
sql "SELECT i.invoice_number, i.total, (SELECT SUM(l.unit_price*l.quantity) FROM invoice_items l WHERE l.invoice_id=i.id) AS items FROM invoices i WHERE i.total <> (SELECT SUM(l.unit_price*l.quantity) FROM invoice_items l WHERE l.invoice_id=i.id) LIMIT 5"
j "invoices without items"; sql "SELECT COUNT(*) FROM invoices i WHERE NOT EXISTS (SELECT 1 FROM invoice_items l WHERE l.invoice_id=i.id)"
j "invoices without payment"; sql "SELECT COUNT(*) FROM invoices i WHERE NOT EXISTS (SELECT 1 FROM payments p WHERE p.invoice_id=i.id)"
j "duplicate numbers"; sql "SELECT invoice_number, COUNT(*) FROM invoices GROUP BY invoice_number HAVING COUNT(*) > 1"
j "carts left"; sql "SELECT COUNT(*) FROM carts"
j "eco product"; eco=$(sql "SELECT id FROM products WHERE co2_rating='A' LIMIT 1" | tail -1); echo "eco=$eco"
c3=$(curl -s -X POST "${H[@]}" $api/carts | jq -r .id); curl -s -o /dev/null "${H[@]}" -d "{\"product_id\":\"$eco\",\"quantity\":2}" $api/carts/$c3
curl -s "${H[@]}" $api/carts/$c3 | jq 'del(.cart_items[].product.description) | del(.cart_items[].product.product_image)' | head -40
inv3=$(echo "$inv2" | jq --arg c "$c3" '.cart_id=$c')
curl -s -H "Authorization: Bearer $tok" "${H[@]}" -d "$inv3" $api/invoices | jq '{invoice_number,subtotal,total,eco_discount_percentage,eco_discount_amount}'
j "stock zero into cart"; sql "UPDATE products SET stock=0 WHERE id='$pid2'"; c4=$(curl -s -X POST "${H[@]}" $api/carts | jq -r .id)
curl -s -w ' [%{http_code}]\n' "${H[@]}" -d "{\"product_id\":\"$pid2\",\"quantity\":1}" $api/carts/$c4
curl -s $api/products/$pid2 | jq '{name,in_stock,stock}'
j "time zones"; sql "SELECT @@global.time_zone, @@session.time_zone, NOW(), UTC_TIMESTAMP()"; $compose exec -T laravel-api sh -c 'date; php -r "echo date_default_timezone_get(), PHP_EOL;"'
