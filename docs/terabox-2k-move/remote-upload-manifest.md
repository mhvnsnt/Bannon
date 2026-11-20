# TeraBox 2K move — REMOTE UPLOAD MANIFEST

Route: TeraBox Remote Upload (TeraBox's servers fetch an HTTP URL straight into the
account). No cookie needed. The rclone-extra route stays staged as a fallback but is
BLOCKED on the ndus cookie (cloud browser cannot read cookies).

## Serving setup (Oracle VM 132.145.194.139, nginx port 80)
- Token path: `/tb-46d45aabd70ca6b9c8b808a9/` → alias `/data/2k/` (the 2K tree)
- Stage path: `/tb-46d45aabd70ca6b9c8b808a9-stage/` → alias `/dev/shm/tbserve/` (archives/parts, one at a time)
- Blocked (404): `/tb-…/qb2k-pw.txt`, `/tb-…/qb.log` (credential files — NEVER served)
- Directory listing: off (403). Config: /etc/nginx/sites-enabled/arcade;
  original backed up at /etc/nginx/arcade.bak-tb; copy of the new config in
  nginx-arcade-tb.conf in this workdir.
- REMOVAL (when the move is done): `sudo cp /etc/nginx/arcade.bak-tb
  /etc/nginx/sites-enabled/arcade && sudo nginx -t && sudo systemctl reload nginx`,
  then `rm -rf /dev/shm/tbserve`.

## Big-file SHA-256 (computed on the VM, /dev/shm/tbtools/bigfiles.sha256 — DONE ~12:55)
- fg-01.bin (61,895,801,021 B): 0ef75a131f8e7619506ab06783a9a7d2659dde89694ec5e9156ae3c82180d8dc
- fg-02.bin (27,859,156,815 B): b4ff34bdbaf1224e92b92fc3b1dd2dbfdefbe9829b869b72a56b09d58fc078ab
- fg-03.bin (25,617,425,603 B): d4a4a7319e50d154fc0ff9fdd27efd70593f03aac52dc591574fef5a30bb64b9

## Submissions (URL → TeraBox destination → status)
| # | URL | TeraBox destination | Size | SHA-256 | Status |
|---|---|---|---|---|---|
| TEST | http://132.145.194.139/tb-46d45aabd70ca6b9c8b808a9/tools/adefs-catalog.json | Bannon/2K26-source/ (test) | 1,384,227 | 017e8221587ab3c4b31ce16540ae1ee39b6dbaead2c8be14e45d3ac0817e342e | SERVED — awaiting parent's Remote Upload confirmation |

## Scale plan (only after the test is confirmed)
- Small files (8,655 complete, 3.43 GB): bundle into ≤4 GB archives (tar, uncompressed —
  the data is already compressed .dds/.clips/.dll), stage ONE archive at a time in
  /dev/shm/tbserve/, serve via the -stage path, submit, confirm, delete, next.
  Target layout: `Bannon/2K26-source/extracted-2k26-subsets.tar`,
  `Bannon/2K26-source/tools.tar`, `Bannon/2K26-source/torrents+downloads-small.tar`
  (exact splits decided at build time from inventory.tsv; each archive gets a
  .sha256 + a contents list uploaded alongside).
- Big files (115.4 GB): split into 4 GB parts (30 total: fg-01 ×16, fg-02 ×7, fg-03 ×7)
  with dd, one part at a time in /dev/shm, sha256sum each part, serve, submit,
  confirm, delete, next. REASSEMBLY.txt + parts.sha256 per file, uploaded last.
- SKIP (never submitted): the 7 sparse/incomplete files (2K25 repack 0.4%, raw 2K26
  CAKs ~11–13%) + the 2 credential files.
