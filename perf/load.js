import http from 'k6/http';
import { check, sleep } from 'k6';

const SHOP = __ENV.SHOP || 'http://127.0.0.1:8090';
const JSON_BODY = { headers: { 'Content-Type': 'application/json' } };

export const options = {
  scenarios: {
    browse: { executor: 'ramping-vus', exec: 'browse', startVUs: 0,
      stages: [{ duration: '5s', target: 50 }, { duration: '15s', target: 50 }, { duration: '3s', target: 0 }] },
    buy: { executor: 'constant-arrival-rate', exec: 'buy', rate: 5, timeUnit: '1s', duration: '20s', preAllocatedVUs: 20 },
  },
  thresholds: {
    http_req_failed: ['rate<0.01'],
    checks: ['rate>0.99'],
    'http_req_duration{name:list}': ['p(95)<100'],
    'http_req_duration{name:order}': ['p(95)<300'],
  },
};

export function browse() {
  const list = http.get(`${SHOP}/products`, { tags: { name: 'list' } });
  check(list, { 'list: 200': (r) => r.status === 200, 'list: 10 products': (r) => r.json().length === 10 });
  sleep(Math.random() * 2);
  const id = 2 + Math.floor(Math.random() * 9);
  const one = http.get(`${SHOP}/products/${id}`, { tags: { name: 'product' } });
  check(one, { 'product: the right one': (r) => r.json('id') === id });
  sleep(Math.random() * 2);
}

export function buy() {
  const cart = http.post(`${SHOP}/carts`, JSON.stringify({ productId: 2, quantity: 1 }), { ...JSON_BODY, tags: { name: 'cart' } });
  check(cart, { 'cart: 201': (r) => r.status === 201 });
  const order = http.post(`${SHOP}/orders`, JSON.stringify({ cartId: cart.json('cartId') }), { ...JSON_BODY, tags: { name: 'order' } });
  check(order, { 'order: 201': (r) => r.status === 201, 'order: total 250': (r) => r.json('total') === 250 });
}
