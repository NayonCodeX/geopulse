/* GeoPulse service worker — PWA offline support.
   Caches the app shell (page, manifest, icon, Leaflet CDN files) so the
   dashboard opens without internet and shows the last known location/route
   (the page itself caches the last data in localStorage).
   NEVER caches Firebase data: live location always comes from the network.
   Full offline map TILES are out of scope — the map background needs
   internet, but all panels/stats/stops work offline. */
const CACHE = 'geopulse-v2';
const SHELL = [
  'index.html',
  'manifest.json',
  'icon.svg',
  'icon-192.png',
  'icon-512.png',
  'https://unpkg.com/leaflet@1.9.4/dist/leaflet.css',
  'https://unpkg.com/leaflet@1.9.4/dist/leaflet.js'
];

self.addEventListener('install', e => {
  e.waitUntil(caches.open(CACHE).then(c => c.addAll(SHELL)).catch(() => {}));
  self.skipWaiting();
});

self.addEventListener('activate', e => {
  e.waitUntil(
    caches.keys().then(ks => Promise.all(ks.filter(k => k !== CACHE).map(k => caches.delete(k))))
  );
  self.clients.claim();
});

self.addEventListener('fetch', e => {
  const url = new URL(e.request.url);
  // Live Firebase data must never be cached or served stale.
  if (url.hostname.indexOf('firebasedatabase.app') !== -1 || url.pathname.indexOf('/devices/') !== -1) return;
  if (e.request.method !== 'GET') return;
  e.respondWith(
    caches.match(e.request).then(hit => {
      const net = fetch(e.request).then(res => {
        if (res && (res.ok || res.type === 'opaque')) {
          const copy = res.clone();
          caches.open(CACHE).then(c => c.put(e.request, copy)).catch(() => {});
        }
        return res;
      }).catch(() => hit);
      return hit || net;
    })
  );
});
