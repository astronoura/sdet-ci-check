// one compact line per run
export function line(tag) {
  return (data) => {
    const m = data.metrics, d = m.http_req_duration.values, f = (n) => (n === undefined ? '-' : n.toFixed(0));
    return { stdout: `${tag}  rps=${m.http_reqs.values.rate.toFixed(0)} avg=${f(d.avg)} med=${f(d.med)} p95=${f(d['p(95)'])} p99=${f(d['p(99)'])} max=${f(d.max)} failed=${(m.http_req_failed.values.rate * 100).toFixed(2)}% dropped=${m.dropped_iterations ? m.dropped_iterations.values.count : 0} vus_max=${m.vus_max ? m.vus_max.values.max : '-'} iters=${m.iterations.values.count}\n` };
  };
}
