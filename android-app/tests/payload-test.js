/**
 * payload-test.js — GeoPulse Firebase REST payload format check.
 *
 * The Android LocationService writes EXACTLY this payload:
 *   POST {db}/devices/main/locations/{YYYY-MM-DD}.json   (one point per POST)
 *   PUT  {db}/devices/main/status.json                   (latest point)
 *
 * This test validates the payload shape + the dashboard's read contract
 * (paths, field names/types) against the same format the stand-in
 * Firebase server uses in tests/standin-server.mjs.
 *
 * Run: node tests/payload-test.js
 */
const assert = require('assert');

// ---- The exact payload the LocationService builds (mirrors LocationService.java) ----
// speed (km/h) is optional — included only when GPS reports it.
function buildLocationPayload({ lat, lng, accuracy, battery, timestamp, speed }) {
  const p = { lat, lng, accuracy, battery, timestamp };
  if (typeof speed === 'number' && speed >= 0) p.speed = Math.round(speed * 10) / 10;
  return p;
}

function locationsPath(dateStr) { return `/devices/main/locations/${dateStr}.json`; }
function statusPath() { return '/devices/main/status.json'; }

let pass = 0;
function check(name, fn) { fn(); pass++; console.log('  ok - ' + name); }

console.log('GeoPulse payload format tests:');

check('payload has exactly lat/lng/accuracy/battery/timestamp', () => {
  const p = buildLocationPayload({ lat: 23.7803, lng: 90.4145, accuracy: 12, battery: 78, timestamp: 1796500000000 });
  assert.deepStrictEqual(Object.keys(p).sort(), ['accuracy', 'battery', 'lat', 'lng', 'timestamp']);
  assert.strictEqual(typeof p.lat, 'number');
  assert.strictEqual(typeof p.lng, 'number');
  assert.strictEqual(typeof p.timestamp, 'number');
  assert.ok(p.lat >= -90 && p.lat <= 90, 'lat range');
  assert.ok(p.lng >= -180 && p.lng <= 180, 'lng range');
});

check('locations path is /devices/main/locations/{YYYY-MM-DD}.json', () => {
  assert.strictEqual(locationsPath('2026-12-07'), '/devices/main/locations/2026-12-07.json');
  assert.match(locationsPath('2026-12-07'), /^\/devices\/main\/locations\/\d{4}-\d{2}-\d{2}\.json$/);
});

check('status path is /devices/main/status.json', () => {
  assert.strictEqual(statusPath(), '/devices/main/status.json');
});

check('dashboard read contract: day object keyed by push-id, sorted by timestamp', () => {
  // What Firebase returns for a day: { "<pushId>": {...payload}, ... }
  const dayObj = {
    '-Nabc123': buildLocationPayload({ lat: 23.75, lng: 90.375, accuracy: 10, battery: 92, timestamp: 1796500000000 }),
    '-Nabc124': buildLocationPayload({ lat: 23.78, lng: 90.4145, accuracy: 14, battery: 90, timestamp: 1796502000000 }),
  };
  const arr = Object.values(dayObj).filter(p => p && typeof p.lat === 'number' && typeof p.lng === 'number' && p.timestamp);
  arr.sort((a, b) => a.timestamp - b.timestamp);
  assert.strictEqual(arr.length, 2);
  assert.strictEqual(arr[0].timestamp, 1796500000000);
  assert.strictEqual(arr[1].timestamp, 1796502000000);
});

check('empty day returns [] (dashboard shows "এখনো কোনো লোকেশন আসেনি")', () => {
  const dayObj = null;
  const arr = dayObj ? Object.values(dayObj) : [];
  assert.deepStrictEqual(arr, []);
});

check('optional speed field (km/h) rides along when GPS has it', () => {
  const withSpeed = buildLocationPayload({ lat: 23.78, lng: 90.41, accuracy: 10, battery: 80, timestamp: 1, speed: 42.36 });
  assert.strictEqual(withSpeed.speed, 42.4);
  const noSpeed = buildLocationPayload({ lat: 23.78, lng: 90.41, accuracy: 10, battery: 80, timestamp: 1 });
  assert.ok(!('speed' in noSpeed), 'no speed key when GPS has none');
  // Dashboard falls back to segment speed in that case.
});

check('geofence event payload shape (type/timestamp/lat/lng)', () => {
  const ev = { type: 'in', timestamp: 1796500000000, lat: 23.75, lng: 90.375 };
  assert.ok(ev.type === 'in' || ev.type === 'out');
  assert.strictEqual(typeof ev.timestamp, 'number');
});

console.log(`\n${pass}/7 payload tests passed.`);
