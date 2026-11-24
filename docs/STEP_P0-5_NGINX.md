# STEP P0-5 — nginx gzip/Brotli + Cache-Control (VM config step, NOT a merge-job file)

- **Fix:** enable gzip (or Brotli) for `.js` / `.json` + long Cache-Control for versioned assets + ETag revalidation for the engine.
- **Measured basis (lane A §1/§5, lane C §4):** the HTML itself gzips (5,614,597 → 2,088,224 B) but `.js`/`.json` do NOT: `three.min.js` returns 603,445 B with or without `Accept-Encoding: gzip`; `roster_movesets.json` returns 2,075,928 B either way. ~2.8 MB of JSON is fetched eagerly today. No `Cache-Control` headers on any checked response (engine HTML, `three.min.js`, `manifest.json` — only ETag / Last-Modified / Accept-Ranges); the 5.6 MB engine is revalidated and re-parsed on every load. Host: nginx 1.24.0 on 132.145.194.139.
- **2K26 grounding — NOT APPLICABLE.** This is server configuration, not a game behavior. Do not present it as "how 2K does it". The only 2K-adjacent fact is the file layout it serves (versioned GLB/clip assets that are immutable once shipped — hence long Cache-Control is safe for them).
- **Route — VM / deploy lane, NOT the merge job:** this is a config change on the VM's nginx, not a repo merge. It needs the deploy/VM lane (or the owner on the VM). No repo file in this folder can do it.
- **Config (apply on the VM, then `nginx -t && nginx -s reload`):**
  ```nginx
  # gzip (or brotli, if the brotli module is present — gzip alone closes the measured gap)
  gzip on;
  gzip_types text/css application/javascript text/javascript application/json image/svg+xml;
  gzip_min_length 1024;
  # versioned / immutable assets: long cache (GLBs, clips, vendor JS, versioned JSON)
  location ~* \.(js|json|glb|gltf|png|jpg|jpeg|webp|ogg|mp3|m4a|woff2?)$ {
    add_header Cache-Control "public, max-age=31536000, immutable";
  }
  # the engine shell itself: revalidate every load, never serve stale after a deploy
  location = /bannon/BANNON_v150.html {
    add_header Cache-Control "public, max-age=0, must-revalidate";
  }
  ```
  Notes: `immutable` only on assets whose URL changes when the content changes (versioned/hash-named). If any asset URL is stable across deploys (e.g. `BANNON_rigged.glb` overwritten in place), do NOT mark it immutable — use `max-age=86400, must-revalidate` for those, or the phone will keep a stale fighter after a model update. The service worker (P2-12, `sw.js`, versioned cache `bannon-v150-1`) is the second layer; nginx headers are the first.
- **Verify (from any machine with curl):**
  - `curl -H 'Accept-Encoding: gzip' -I http://132.145.194.139/bannon/assets/vendor/three.min.js` → `Content-Encoding: gzip`, size ≪ 603,445 B.
  - Same for `assets/moves/roster_movesets.json` → compressed, ≪ 2,075,928 B.
  - Repeat-visit load: engine returns 304 on revalidation; versioned assets return `Cache-Control: public, max-age=31536000, immutable`.
  - After the change, confirm the live game still loads (one phone check — a bad gzip config can break JS parsing; if it does, revert the `gzip_types` line first).
