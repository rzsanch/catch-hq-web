/* Catch HQ TV player — opens with no internet (Dec 15 2026). Network first for the player page so updates show right away;
   falls back to the saved copy. Slides and videos are saved separately by the player (cache "sig-media-v1"). */
const CACHE = 'sig-shell-v2';
const SHELL = ['/tv/', '/brand/logo-approved.webp'];
self.addEventListener('install', e => { e.waitUntil(caches.open(CACHE).then(c => c.addAll(SHELL.map(u => new Request(u, { cache: 'reload' })))).then(() => self.skipWaiting())); });
self.addEventListener('activate', e => { e.waitUntil(caches.keys().then(ks => Promise.all(ks.filter(k => k.startsWith('sig-shell') && k !== CACHE).map(k => caches.delete(k)))).then(() => self.clients.claim())); });
self.addEventListener('fetch', e => {
  const req = e.request, url = new URL(req.url);
  if (req.method !== 'GET' || url.origin !== self.location.origin) return;
  const isPage = url.pathname === '/tv/' || url.pathname === '/tv/index.html';
  // live menu boards (Dec 16 2026): page, fonts and logos saved too, keyed by full URL (?b=tv1 etc.)
  const isMenu = url.pathname.startsWith('/tv/menu/');
  if (!isPage && !isMenu && url.pathname !== '/brand/logo-approved.webp') return;
  e.respondWith((async () => {
    const c = await caches.open(CACHE);
    try { const ac = new AbortController(), t = setTimeout(() => ac.abort(), 8000); const r = await fetch(req, { signal: ac.signal }); clearTimeout(t); if (r.ok) c.put(isPage ? '/tv/' : req, r.clone()); return r; }
    catch (err) { const hit = await c.match(isPage ? '/tv/' : req); if (hit) return hit; throw err; }
  })());
});
