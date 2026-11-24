/* BANNON service worker — PERF P2-12.
 * Streaming rule it serves (owner, 2026-11-23): files live on the server;
 * the phone pulls only the match's two fighters + the arena + the clips in
 * play, and keeps them cached for repeat visits. Nothing in this file is a
 * 2K26 behavior — it is standard web Cache Storage.
 * Versioned cache names: bump SW_VERSION when the engine shell changes so a
 * new deploy never serves a stale engine from an old cache.
 * Deploy location: bannon/sw.js (same directory as BANNON_v150.html).
 * Registration: _frag_P2-12_PWA_REGISTER.js (https/localhost, web build only).
 */
'use strict';
var SW_VERSION = 'bannon-v150-1';
var SHELL_CACHE = 'bannon-shell-' + SW_VERSION;
var ASSET_CACHE = 'bannon-assets-' + SW_VERSION;
var MAX_ASSET_ENTRIES = 60; /* GLBs/clips: the match's fighters + arena + clips in play, not the roster */

var PRECACHE = [
  './',
  'BANNON_v150.html',
  'bannon.webmanifest',
  'assets/vendor/three.min.js',
  'assets/vendor/GLTFLoader.js',
  'assets/vendor/SkeletonUtils.js',
  'assets/js/bannon_kaykit.js',
  'assets/vendor/meshopt_decoder.js',
  'assets/vendor/fflate.min.js',
  'assets/vendor/FBXLoader.js',
  'assets/vendor/BVHLoader.js',
  'assets/vendor/EffectComposer.js',
  'assets/vendor/UnrealBloomPass.js'
  /* NO fighter GLBs here. Streaming design §3f: precache = shell + vendor +
     manifest + icons only. Fighters load on first use into the runtime
     cache (below) — never precached, never the roster. The two fighters
     that were here (BANNON_rigged + VIPER) are the CURRENT boot pair and
     are pinned instead (RESIDENT_PINS, below) — they load on first use
     like every other fighter, then are never evicted. */
];

/* Resident set (streaming design §3f rule 7): the menu pair + the default
   arena are PINNED — trimCache NEVER evicts them, and never evicts
   mid-match. Defaults are what the engine actually loads TODAY:
   BANNON + VIPER, the boot pair verified in lane A §2 step 5 (fetched at
   boot by applyCharModels(), 5.1 MB) and the P0-2 fragment's MENU_PAIR.
   The menu design's target pair (Toxin vs Locomotive, M-1) becomes the
   pin set when the live-menu brick lands — the page sends it via
   postMessage ('bannon-pin-resident', below); until then the pins follow
   the engine that actually runs, not the design target. Default arena =
   Raw shell + floor from STEP P1-8 (assumption: if the default arena
   changes, the pin list follows it the same way). */
var RESIDENT_PINS = [
  'assets/models/BANNON_rigged.glb',
  'assets/models/VIPER.glb',
  'assets/reference/wwe2k19/glb/arenas/arstadium00029.glb',
  'assets/reference/wwe2k19/glb/arenas/arfloor00062.glb'
];
function isResident(url){
  for (var i = 0; i < RESIDENT_PINS.length; i++){
    if (url.indexOf(RESIDENT_PINS[i]) !== -1) return true;
  }
  return false;
}

function isAssetRequest(url){
  return /\.(glb|gltf|json|png|jpg|jpeg|webp|ogg|mp3|m4a)(\?|#|$)/i.test(url);
}
function trimCache(cacheName, maxEntries){
  return caches.open(cacheName).then(function(cache){
    return cache.keys().then(function(keys){
      /* Resident set is PINNED: never evict it. Evict only non-resident
         entries, oldest first. If the cache is over the cap but everything
         in it is resident, evict nothing — the cap is a soft budget, the
         resident set is a hard pin (better a cache a few entries over cap
         than the menu pair evicted mid-match). */
      var evictable = keys.filter(function(k){ return !isResident(k.url); });
      var excess = keys.length - maxEntries;
      if (excess <= 0) return;
      var extra = evictable.slice(0, excess);
      return Promise.all(extra.map(function(k){ return cache.delete(k); }));
    });
  });
}

/* The page updates the pinned resident set at runtime: on match pick (the
   two fighters in the ring) and on arena switch. Format:
   { type: 'bannon-pin-resident', pins: ['assets/models/...glb', ...] }
   The fragment side that sends this is a follow-up for the fixes/menu lane
   (the register fragment does not send it yet); until it does, the
   defaults above (today's boot pair + default arena) stand. */
self.addEventListener('message', function(event){
  var d = event.data;
  if (d && d.type === 'bannon-pin-resident' && Array.isArray(d.pins)){
    RESIDENT_PINS = d.pins.filter(function(p){ return typeof p === 'string' && p.length > 0; });
  }
});

self.addEventListener('install', function(event){
  event.waitUntil(
    caches.open(SHELL_CACHE).then(function(cache){ return cache.addAll(PRECACHE); })
      .then(function(){ return self.skipWaiting(); })
      .catch(function(err){ /* a missing vendor file must not kill install; runtime caching covers it */
        return self.skipWaiting();
      })
  );
});

self.addEventListener('activate', function(event){
  event.waitUntil(
    caches.keys().then(function(keys){
      return Promise.all(keys.map(function(k){
        if (k !== SHELL_CACHE && k !== ASSET_CACHE && k.indexOf('bannon-') === 0) return caches.delete(k);
        return null;
      }));
    }).then(function(){ return self.clients.claim(); })
  );
});

self.addEventListener('fetch', function(event){
  var req = event.request;
  if (req.method !== 'GET') return;
  var url = new URL(req.url);
  if (url.origin !== self.location.origin) return; /* same-origin only; CDN fallbacks stay network */

  /* Engine shell + manifest: stale-while-revalidate — fast repeat visit,
     never a stale engine after a deploy (SW_VERSION bump clears it). */
  if (url.pathname.endsWith('BANNON_v150.html') || url.pathname.endsWith('/') || url.pathname.endsWith('bannon.webmanifest')){
    event.respondWith(
      caches.match(req).then(function(cached){
        var network = fetch(req).then(function(res){
          if (res && res.ok){
            var copy = res.clone();
            caches.open(SHELL_CACHE).then(function(cache){ cache.put(req, copy); });
          }
          return res;
        }).catch(function(){ return cached; });
        return cached || network;
      })
    );
    return;
  }

  /* GLBs / clips / JSON / media: cache-first, versioned. A cached URL binds
     in milliseconds (the parse cache does the rest); a miss goes to the
     network and is stored for next time, trimmed to the match's working set. */
  if (isAssetRequest(url.pathname)){
    event.respondWith(
      caches.match(req, { cacheName: ASSET_CACHE }).then(function(cached){
        if (cached) return cached;
        return fetch(req).then(function(res){
          if (res && res.ok){
            var copy = res.clone();
            caches.open(ASSET_CACHE).then(function(cache){
              cache.put(req, copy).then(function(){ return trimCache(ASSET_CACHE, MAX_ASSET_ENTRIES); });
            });
          }
          return res;
        });
      })
    );
    return;
  }

  /* Everything else (vendor scripts, CSS): cache-first from the shell cache,
     network fallback. */
  event.respondWith(
    caches.match(req, { cacheName: SHELL_CACHE }).then(function(cached){
      if (cached) return cached;
      return fetch(req).then(function(res){
        if (res && res.ok){
          var copy = res.clone();
          caches.open(SHELL_CACHE).then(function(cache){ cache.put(req, copy); });
        }
        return res;
      });
    })
  );
});
