import http from "k6/http";
import { check, sleep } from "k6";

// Smoke load profile for the public backend surface.
// Run: k6 run -e BASE_URL=https://nudgey.onrender.com backend/load/smoke.js
// Authenticated sync/claim flows need a real token and are intentionally not
// included here so the script never embeds credentials.
export const options = {
  vus: 10,
  duration: "30s",
  thresholds: {
    http_req_failed: ["rate<0.01"],
    http_req_duration: ["p(95)<800"],
  },
};

const BASE = __ENV.BASE_URL || "http://localhost:8080";

export default function () {
  const health = http.get(`${BASE}/v1/healthz`);
  check(health, { "healthz 200": (r) => r.status === 200 });

  const content = http.get(`${BASE}/v1/content/activities`);
  check(content, {
    "content 200": (r) => r.status === 200,
    "content has items": (r) => r.body.includes('"items"'),
  });

  const ready = http.get(`${BASE}/v1/readyz`);
  check(ready, { "readyz 200": (r) => r.status === 200 });

  sleep(1);
}
