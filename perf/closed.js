import http from 'k6/http';
import { sleep } from 'k6';
import { line } from './line.js';
const SHOP = __ENV.SHOP || 'http://127.0.0.1:8090';
const THINK = Number(__ENV.THINK || 0);
export const options = { vus: Number(__ENV.VUS), duration: __ENV.TIME || '7s', summaryTrendStats: ['avg', 'med', 'max', 'p(95)', 'p(99)'] };
export default function () { http.get(`${SHOP}/products`); if (THINK) sleep(THINK); }
export const handleSummary = line(`vus=${__ENV.VUS} think=${THINK}`);
