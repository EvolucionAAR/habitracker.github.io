// Habit Tracker: permite abrir la app sin internet.
// La página siempre intenta traer la versión más nueva; si no hay internet, usa la última guardada.
const CACHE = 'ht-offline-v1';
self.addEventListener('install', e => { self.skipWaiting(); e.waitUntil(caches.open(CACHE).then(c => c.addAll(['./', './index.html']).catch(() => { }))); });
self.addEventListener('activate', e => { e.waitUntil(self.clients.claim()); });
self.addEventListener('fetch', e => {
    const req = e.request; if (req.method !== 'GET') return;
    const url = new URL(req.url);
    // Base de datos e inicio de sesión: siempre directo (nunca se guardan)
    if (/firestore\.googleapis|identitytoolkit|securetoken|googleapis\.com\/(?!css)|accounts\.google/.test(url.href)) return;
    if (url.origin === location.origin) {
        // Primero internet (para tener siempre lo último); si falla, la copia guardada
        e.respondWith(fetch(req).then(res => { if (res.ok && !url.search.includes('v=')) { const cp = res.clone(); caches.open(CACHE).then(c => c.put(req, cp)); } return res; })
            .catch(() => caches.match(req, { ignoreSearch: true }).then(r => r || caches.match('./index.html'))));
        return;
    }
    // Librerías y fuentes externas: si ya están guardadas se usan; si no, se bajan y se guardan
    if (/gstatic\.com|fonts\.googleapis\.com|cdnjs|jsdelivr/.test(url.host)) {
        e.respondWith(caches.match(req).then(r => r || fetch(req).then(res => { const cp = res.clone(); caches.open(CACHE).then(c => c.put(req, cp)); return res; })));
    }
});
