#!/usr/bin/env bash
# Probe 4: an order with an address the lookup accepts.
set -uo pipefail
cd "$(dirname "$0")/.."
compose="docker compose -f docker/shop/docker-compose.yml"
sql() { $compose exec -T mariadb mysql -h 127.0.0.1 -uuser -proot toolshop -e "$1"; }
api="http://localhost:8091"
j() { echo "--- $*"; }
H=(-H 'Content-Type: application/json' -H 'Accept: application/json')

j "invoice service"; $compose exec -T laravel-api sh -c 'grep -n "eco\|stock\|total\|subtotal\|discount\|delete\|function " app/Services/InvoiceService.php | head -80'
j "number generator"; $compose exec -T laravel-api sh -c 'sed -n 1,80p app/Services/InvoiceNumberGenerator.php'
j "eco friendly"; $compose exec -T laravel-api sh -c 'grep -n -A6 "IsEcoFriendly\|is_eco_friendly\|InStock" app/Models/Product.php | head -40'
j "postcode"; $compose exec -T laravel-api sh -c 'ls app/Services/Postcode; grep -rn "driver\|POSTCODE" config/*.php | head; grep -n "=>" app/Services/Postcode/PostcodeFormat.php | head -40'
for i in 1 2; do curl -s "$api/postcode-lookup?country=AT&postcode=1010"; echo; done
curl -s "$api/postcode-lookup?country=NL&postcode=1011AB"; echo
curl -s "$api/postcode-lookup?country=EG&postcode=11511"; echo
curl -s "$api/postcode-lookup?country=AT&postcode=1010&house_number=5"; echo

stamp=$(date +%s); email="probe-$stamp@example.com"; pw='Str0ng-Pass!word42'
body=$(jq -n --arg e "$email" --arg p "$pw" '{first_name:"Probe",last_name:"Tester",dob:"1990-02-03",email:$e,password:$p}')
curl -s -o /dev/null -w 'register %{http_code}\n' "${H[@]}" -d "$body" $api/users/register
tok=$(curl -s "${H[@]}" -d "{\"email\":\"$email\",\"password\":\"$pw\"}" $api/users/login | jq -r .access_token)
look=$(curl -s "$api/postcode-lookup?country=AT&postcode=1010"); city=$(echo "$look" | jq -r .city); state=$(echo "$look" | jq -r .state)
pid=$(sql "SELECT id FROM products WHERE name='Combination Pliers'" | tail -1); pid2=$(sql "SELECT id FROM products WHERE name='Wood Saw'" | tail -1)
cart=$(curl -s -X POST "${H[@]}" $api/carts | jq -r .id)
curl -s -o /dev/null "${H[@]}" -d "{\"product_id\":\"$pid\",\"quantity\":3}" $api/carts/$cart
curl -s -o /dev/null "${H[@]}" -d "{\"product_id\":\"$pid2\",\"quantity\":2}" $api/carts/$cart
inv=$(jq -n --arg c "$cart" --arg city "$city" --arg st "$state" '{billing_street:"Test street 98",billing_city:$city,billing_state:$st,billing_country:"AT",billing_postal_code:"1010",payment_method:"cash-on-delivery",cart_id:$c,payment_details:{}}')
j "invoice"; t0=$(date +%s%N); curl -s -w ' [%{http_code}]\n' -H "Authorization: Bearer $tok" "${H[@]}" -d "$inv" $api/invoices > inv.json; echo "took $(( ($(date +%s%N)-t0)/1000000 )) ms"; cut -c1-700 inv.json
id=$(sed 's/ \[[0-9]*\]$//' inv.json | jq -r .id)
j "invoice row"; sql "SELECT invoice_number, invoice_date, subtotal, total, eco_discount_percentage, eco_discount_amount, additional_discount_percentage, additional_discount_amount, status, billing_country, user_id FROM invoices WHERE id='$id'\G"
j "items"; sql "SELECT p.name, p.co2_rating, l.unit_price, l.quantity, l.discount_percentage, l.discounted_price FROM invoice_items l JOIN products p ON p.id=l.product_id WHERE l.invoice_id='$id'"
j "payment"; sql "SELECT payment_method, payment_details_type FROM payments WHERE invoice_id='$id'"
j "stock after"; sql "SELECT name, stock FROM products WHERE id IN ('$pid','$pid2')"
j "cart after"; sql "SELECT (SELECT COUNT(*) FROM carts WHERE id='$cart') c, (SELECT COUNT(*) FROM cart_items WHERE cart_id='$cart') i"
j "api invoice"; curl -s -H "Authorization: Bearer $tok" -H 'Accept: application/json' $api/invoices/$id | jq 'del(.invoicelines[].product)' | head -70
j "same cart again"; curl -s -w ' [%{http_code}]\n' -H "Authorization: Bearer $tok" "${H[@]}" -d "$inv" $api/invoices | cut -c1-300
j "guest invoice"; c2=$(curl -s -X POST "${H[@]}" $api/carts | jq -r .id); curl -s -o /dev/null "${H[@]}" -d "{\"product_id\":\"$pid\",\"quantity\":1}" $api/carts/$c2
curl -s -w ' [%{http_code}]\n' "${H[@]}" -d "$(echo "$inv" | jq --arg c "$c2" '.cart_id=$c')" $api/invoices | cut -c1-300
j "other user's invoice"; e2="probe2-$stamp@example.com"; curl -s -o /dev/null "${H[@]}" -d "$(echo "$body" | jq --arg e "$e2" '.email=$e')" $api/users/register
t2=$(curl -s "${H[@]}" -d "{\"email\":\"$e2\",\"password\":\"$pw\"}" $api/users/login | jq -r .access_token)
curl -s -w ' [%{http_code}]\n' -H "Authorization: Bearer $t2" -H 'Accept: application/json' $api/invoices/$id | cut -c1-200
j "quantity 30 with stock 25"; c5=$(curl -s -X POST "${H[@]}" $api/carts | jq -r .id); curl -s -w ' [%{http_code}]\n' "${H[@]}" -d "{\"product_id\":\"$pid2\",\"quantity\":30}" $api/carts/$c5
curl -s -w ' [%{http_code}]\n' -H "Authorization: Bearer $tok" "${H[@]}" -d "$(echo "$inv" | jq --arg c "$c5" '.cart_id=$c')" $api/invoices | cut -c1-400
sql "SELECT name, stock FROM products WHERE id='$pid2'"
j "eco B"; eco=$(sql "SELECT id FROM products WHERE co2_rating='B' LIMIT 1" | tail -1); curl -s $api/products/$eco | jq '{name,co2_rating,is_eco_friendly,price}'
c3=$(curl -s -X POST "${H[@]}" $api/carts | jq -r .id); curl -s -o /dev/null "${H[@]}" -d "{\"product_id\":\"$eco\",\"quantity\":2}" $api/carts/$c3
curl -s "${H[@]}" $api/carts/$c3 | jq '[.cart_items[] | {quantity, discount_percentage}], .additional_discount_percentage'
curl -s -H "Authorization: Bearer $tok" "${H[@]}" -d "$(echo "$inv" | jq --arg c "$c3" '.cart_id=$c')" $api/invoices | jq '{invoice_number,subtotal,total,eco_discount_percentage,eco_discount_amount}'
j "users api for admin only"; curl -s -w ' [%{http_code}]\n' -H "Authorization: Bearer $tok" -H 'Accept: application/json' "$api/users" | cut -c1-200
j "delete own user"; uid=$(curl -s -H "Authorization: Bearer $t2" -H 'Accept: application/json' $api/users/me | jq -r .id); curl -s -w ' [%{http_code}]\n' -X DELETE -H "Authorization: Bearer $t2" -H 'Accept: application/json' $api/users/$uid | cut -c1-200
j "token after 5 minutes"; sleep 305; curl -s -w ' [%{http_code}]\n' -H "Authorization: Bearer $tok" -H 'Accept: application/json' $api/users/me | cut -c1-200
