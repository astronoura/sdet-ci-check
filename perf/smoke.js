import http from 'k6/http';
import { check, sleep } from 'k6';

const SHOP = __ENV.SHOP || 'http://127.0.0.1:8090';
const JSON_BODY = { headers: { 'Content-Type': 'application/json' } };

export const options = { vus: 1, iterations: 5 };

export default function () {
  const list = http.get(`${SHOP}/products`);
  check(list, { 'products: 200': (r) => r.status === 200, 'products: 10 of them': (r) => r.json().length === 10 });
  sleep(0.5);
  const cart = http.post(`${SHOP}/carts`, JSON.stringify({ productId: 2, quantity: 1 }), JSON_BODY);
  check(cart, { 'cart: 201': (r) => r.status === 201 });
  const order = http.post(`${SHOP}/orders`, JSON.stringify({ cartId: cart.json('cartId') }), JSON_BODY);
  check(order, { 'order: 201': (r) => r.status === 201, 'order: total 250': (r) => r.json('total') === 250 });
}
