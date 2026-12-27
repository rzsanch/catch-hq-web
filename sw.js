/* The Catch HQ — lets hq.fishermenscatch.com open with no signal (Nov 29 2026).
   Always tries the network first so updates show right away; if there's no signal it opens the
   last copy saved on this device. Only this site's own page is saved — never database data,
   which the app keeps (and clears on sign-out) itself. */
const CACHE = 'catchhq-page-v1';

self.addEventListener('install', e => {
  e.waitUntil(caches.open(CACHE).then(c => c.add(new Request('/', { cache: 'reload' }))).then(() => self.skipWaiting()));
});

self.addEventListener('activate', e => {
  e.waitUntil(caches.keys()
    .then(keys => Promise.all(keys.filter(k => k !== CACHE && !k.startsWith('sig-')).map(k => caches.delete(k))))
    .then(() => self.clients.claim()));
});

self.addEventListener('fetch', e => {
  const req = e.request;
  const url = new URL(req.url);
  if (req.method !== 'GET' || url.origin !== self.location.origin || url.pathname === '/sw.js' || url.pathname.startsWith('/tv')) return; // /tv is the TV player; it has its own worker
  const isPage = url.pathname === '/' || url.pathname === '/index.html'; // only HQ itself is the saved page; other pages (e.g. /onboard/) cache under their own address (Dec 27 2026)
  e.respondWith((async () => {
    const cache = await caches.open(CACHE);
    try {
      const ctl = new AbortController();
      const t = setTimeout(() => ctl.abort(), 8000); // weak signal: don't wait forever
      const res = await fetch(req, { signal: ctl.signal });
      clearTimeout(t);
      if (res.ok) cache.put(isPage ? '/' : req, res.clone());
      return res;
    } catch (err) {
      const hit = await cache.match(isPage ? '/' : req);
      if (hit) return hit;
      throw err;
    }
  })());
});
