const CACHE_NAME = 'qvp-pwa-v1.0.2';
const CORE_ASSETS = [
  './',
  './index.html',
  './app.css',
  './app.js',
  './audio.js',
  './manifest.webmanifest',
  './icons/apple-touch-icon.png',
  './icons/icon-192.png',
  './icons/icon-512.png',
  './data/catalog.json',
  './data/daily_verses.json',
  './data/plan_bible.json',
];

const FULL_BIBLE_URL = './data/vbl_bible.json';

self.addEventListener('install', (event) => {
  event.waitUntil(
    caches.open(CACHE_NAME).then((cache) => cache.addAll(CORE_ASSETS)).then(() => self.skipWaiting())
  );
});

self.addEventListener('activate', (event) => {
  event.waitUntil(
    caches
      .keys()
      .then((keys) => Promise.all(keys.filter((k) => k !== CACHE_NAME).map((k) => caches.delete(k))))
      .then(() => self.clients.claim())
  );
});

self.addEventListener('message', (event) => {
  if (event.data && event.data.type === 'PRECACHE_FULL_BIBLE') {
    event.waitUntil(
      caches.open(CACHE_NAME).then(async (cache) => {
        const existing = await cache.match(FULL_BIBLE_URL);
        if (!existing) {
          try {
            const resp = await fetch(FULL_BIBLE_URL);
            if (resp.ok) {
              await cache.put(FULL_BIBLE_URL, resp);
            }
          } catch {
            // Offline: will retry next time online
          }
        }
      })
    );
  }
});

self.addEventListener('fetch', (event) => {
  const req = event.request;
  if (req.method !== 'GET') return;

  const url = new URL(req.url);

  // Never intercept GoatCounter analytics or cross-origin media streams
  if (url.origin !== self.location.origin) return;

  // Cache-first for data JSON and icons; stale-while-revalidate for app shell
  const isStaticData = url.pathname.includes('/data/') || url.pathname.includes('/icons/');
  if (isStaticData) {
    event.respondWith(
      caches.match(req).then((cached) => {
        if (cached) return cached;
        return fetch(req).then((networkResp) => {
          if (networkResp && networkResp.ok) {
            const clone = networkResp.clone();
            caches.open(CACHE_NAME).then((cache) => cache.put(req, clone));
          }
          return networkResp;
        });
      })
    );
    return;
  }

  event.respondWith(
    caches.match(req).then((cached) => {
      const networkFetch = fetch(req)
        .then((networkResp) => {
          if (networkResp && networkResp.ok) {
            const clone = networkResp.clone();
            caches.open(CACHE_NAME).then((cache) => cache.put(req, clone));
          }
          return networkResp;
        })
        .catch(() => cached || caches.match('./index.html'));

      return cached || networkFetch;
    })
  );
});
