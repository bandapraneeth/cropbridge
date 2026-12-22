/* CropBridge service worker: keeps visited pages, assets and chart data for weak or missing networks. */
const CACHE = 'cropbridge-v1';
const PRECACHE = ['/offline', '/css/style.css', '/js/app.js', '/js/trends.js', '/img/icon.svg'];

self.addEventListener('install', (event) => {
  event.waitUntil(caches.open(CACHE).then((cache) => cache.addAll(PRECACHE)).then(() => self.skipWaiting()));
});

self.addEventListener('activate', (event) => {
  event.waitUntil(
    caches.keys()
      .then((keys) => Promise.all(keys.filter((k) => k !== CACHE).map((k) => caches.delete(k))))
      .then(() => self.clients.claim())
  );
});

self.addEventListener('fetch', (event) => {
  const request = event.request;
  if (request.method !== 'GET') { return; }
  const url = new URL(request.url);
  if (url.pathname === '/logout') { return; }

  if (url.origin !== self.location.origin) {
    // CDN files (Bootstrap, Chart.js, fonts): cache first
    event.respondWith(
      caches.match(request).then((hit) => hit || fetch(request).then((res) => {
        const copy = res.clone();
        caches.open(CACHE).then((c) => c.put(request, copy));
        return res;
      }))
    );
    return;
  }

  // Same-origin: network first, fall back to the saved copy, then to the offline page
  event.respondWith(
    fetch(request)
      .then((res) => {
        if (res.ok && !res.redirected) {
          const copy = res.clone();
          caches.open(CACHE).then((c) => c.put(request, copy));
        }
        return res;
      })
      .catch(() => caches.match(request).then((hit) => {
        if (hit) { return hit; }
        if (request.mode === 'navigate') { return caches.match('/offline'); }
        return new Response('', { status: 503 });
      }))
  );
});
