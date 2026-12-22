#!/usr/bin/env bash
# Probe 5: orders at the same moment, half cents, and the checkout page.
set -uo pipefail
cd "$(dirname "$0")/.."
compose="docker compose -f docker/shop/docker-compose.yml"
sql() { $compose exec -T mariadb mysql -h 127.0.0.1 -uuser -proot toolshop -e "$1"; }
root() { $compose exec -T mariadb mysql -h 127.0.0.1 -uroot -proot toolshop -e "$1"; }
api="http://localhost:8091"
j() { echo "--- $*"; }
H=(-H 'Content-Type: application/json' -H 'Accept: application/json')

stamp=$(date +%s); pw='Str0ng-Pass!word42'
user() { local e="$1-$stamp@example.com"; curl -s -o /dev/null "${H[@]}" -d "$(jq -n --arg e "$e" --arg p "$pw" '{first_name:"Probe",last_name:"Tester",email:$e,password:$p}')" $api/users/register; curl -s "${H[@]}" -d "{\"email\":\"$e\",\"password\":\"$pw\"}" $api/users/login | jq -r .access_token; }
pid() { sql "SELECT id FROM products WHERE name='$1'" | tail -1; }
cart() { local c; c=$(curl -s -X POST "${H[@]}" $api/carts | jq -r .id); while [ $# -gt 0 ]; do curl -s -o /dev/null "${H[@]}" -d "{\"product_id\":\"$(pid "$1")\",\"quantity\":$2}" $api/carts/$c; shift 2; done; echo $c; }
look=$(curl -s "$api/postcode-lookup?country=AT&postcode=1010")
addr() { jq -n --arg c "$1" --argjson l "$look" '{billing_street:"Test street 98",billing_city:$l.city,billing_state:$l.state,billing_country:"AT",billing_postal_code:"1010",payment_method:"cash-on-delivery",cart_id:$c,payment_details:{}}'; }
order() { curl -s -H "Authorization: Bearer $1" "${H[@]}" -d "$(addr "$2")" $api/invoices; }

tok=$(user money)
j "rounding"
for spec in "Drawer Tool Cabinet 2" "Wood Saw 2" "Ear Protection 5" "Protective Gloves 5" "Safety Goggles 5" "Tool Cabinet 2" "Construction Helmet 2" "Super-thin Protection Gloves 2"; do
  name="${spec% *}"; q="${spec##* }"; c=$(cart "$name" "$q"); r=$(order "$tok" "$c")
  echo "$spec => $(echo "$r" | jq -c '{invoice_number,subtotal,eco_discount_amount,total}')"
done
j "rows that don't add up"; sql "SELECT invoice_number, subtotal, eco_discount_amount, additional_discount_amount, total, subtotal - eco_discount_amount - COALESCE(additional_discount_amount, 0) - total AS diff FROM invoices WHERE user_id IS NOT NULL AND created_at > NOW() - INTERVAL 1 HOUR"
j "half eco"; c=$(cart "Wood Saw" 1 "Hammer" 1); order "$tok" "$c" | jq -c '{subtotal,eco_discount_percentage,total}'
c=$(cart "Wood Saw" 2 "Hammer" 1); order "$tok" "$c" | jq -c '{subtotal,eco_discount_percentage,total}'
c=$(cart "Wood Saw" 1 "Ear Protection" 1 "Hammer" 2); order "$tok" "$c" | jq -c '{subtotal,eco_discount_percentage,total}'

j "ten at once, one user"
for i in $(seq 1 10); do cart "Hammer" 1; done > carts.txt
xargs -P 10 -I{} sh -c 'curl -s -H "Authorization: Bearer '"$tok"'" -H "Content-Type: application/json" -H "Accept: application/json" -d "$(jq -n --arg c {} --argjson l '"'$look'"' "{billing_street:\"Test street 98\",billing_city:\$l.city,billing_state:\$l.state,billing_country:\"AT\",billing_postal_code:\"1010\",payment_method:\"cash-on-delivery\",cart_id:\$c,payment_details:{}}")" '"$api"'/invoices | jq -r .invoice_number' < carts.txt | sort | uniq -c
j "ten at once, ten users"
for i in $(seq 1 10); do t=$(user "u$i"); c=$(cart "Hammer" 1); echo "$t $c"; done > pairs.txt
xargs -P 10 -L 1 sh -c 'curl -s -H "Authorization: Bearer $0" -H "Content-Type: application/json" -H "Accept: application/json" -d "$(jq -n --arg c $1 --argjson l '"'$look'"' "{billing_street:\"Test street 98\",billing_city:\$l.city,billing_state:\$l.state,billing_country:\"AT\",billing_postal_code:\"1010\",payment_method:\"cash-on-delivery\",cart_id:\$c,payment_details:{}}")" '"$api"'/invoices | jq -r ".invoice_number // ."' < pairs.txt | sort | uniq -c
j "duplicate numbers in the table"; sql "SELECT invoice_number, COUNT(*) n FROM invoices GROUP BY invoice_number HAVING n > 1"
j "number formats"; sql "SELECT LENGTH(invoice_number) len, COUNT(*), MIN(invoice_number), MAX(invoice_number) FROM invoices GROUP BY len"
j "generator config"; $compose exec -T laravel-api sh -c 'grep -rn -B2 -A6 "invoiceNumberGenerator->generate\|InvoiceNumberGenerator.*generate" app/ | head -30'

j "read-only user"
root "CREATE USER 'checker'@'%' IDENTIFIED BY 'checker'; GRANT SELECT ON toolshop.* TO 'checker'@'%'"
$compose exec -T mariadb mysql -h 127.0.0.1 -uchecker -pchecker toolshop -e "SELECT COUNT(*) FROM products; UPDATE products SET price = 1 WHERE name = 'Hammer'" 2>&1
$compose exec -T mariadb mysql -h 127.0.0.1 -uchecker -pchecker toolshop -e "DELETE FROM carts" 2>&1

j "checkout templates"; $compose exec -T angular-ui sh -c 'ls src/app/checkout; for f in $(find src/app/checkout -name "*.html"); do echo "== $f"; grep -oE "data-test=\"[^\"]+\"" $f | tr "\n" " "; echo; done' 2>&1 | head -60
j "confirmation"; $compose exec -T angular-ui sh -c 'grep -rn -i "invoice number\|Thanks for your order\|order_confirmation\|INV-" src/app/checkout | head -12; grep -rn -i "payment-success\|finish" src/app/checkout/payment/*.ts | head -20'
j "cart total in the page"; $compose exec -T angular-ui sh -c 'grep -rn -i "total\|eco" src/app/checkout/cart/*.html | head -20; grep -rn -i "eco\|total" src/app/checkout/cart/*.ts | head -30'
j "login page"; $compose exec -T angular-ui sh -c 'grep -oE "data-test=\"[^\"]+\"" src/app/auth/login/login.component.html | tr "\n" " "; echo; grep -rn "locked\|error" src/app/auth/login/login.component.html | head -8'
j "account invoices page"; $compose exec -T angular-ui sh -c 'ls src/app/account; grep -oE "data-test=\"[^\"]+\"" src/app/account/invoices/*.html src/app/account/invoice/*.html 2>/dev/null | tr "\n" " "; echo; grep -n "total\|currency" src/app/account/invoice*/*.html | head -20'
