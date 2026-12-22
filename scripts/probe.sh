#!/usr/bin/env bash
# Probe 6: the checkout page's code.
set -uo pipefail
cd "$(dirname "$0")/.."
compose="docker compose -f docker/shop/docker-compose.yml"
ui() { $compose exec -T angular-ui sh -c "$1"; }
echo "--- payment ts"; ui 'sed -n 60,200p src/app/checkout/payment/payment.component.ts'
echo "--- payment html"; ui 'grep -n -B2 -A8 "payment-success-message\|finish\|INV\|invoice" src/app/checkout/payment/payment.component.html | head -80'
echo "--- login step"; ui 'grep -n "proceed-2\|already logged\|isLoggedIn\|canExit\|proceed" src/app/checkout/login/login.component.html | head -20'
echo "--- address ts"; ui 'grep -n "lookup\|patchValue\|debounce\|country" src/app/checkout/address/address.component.ts | head -40'
echo "--- address countries"; ui 'grep -n "option\|country" src/app/checkout/address/address.component.html | head -20'
echo "--- cart ts"; ui 'sed -n 40,140p src/app/checkout/cart/cart.component.ts'
echo "--- angular version"; ui 'grep -n "\"@angular/core\"" package.json'
echo "--- routes"; ui 'cat src/app/checkout/checkout-routing.module.ts | grep -v "^import"; grep -rn "path:" src/app/app-routing.module.ts src/app/app.routes.ts 2>/dev/null | head -30'
echo "--- invoice detail page"; ui 'ls src/app/account/invoices; grep -rn "total\|subtotal\|eco" src/app/account/invoices/*.html | head -20'
echo "--- invoice detail route"; ui 'grep -rln "invoicelines" src/app | head; '
