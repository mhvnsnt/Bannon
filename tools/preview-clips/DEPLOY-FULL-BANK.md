# Full-bank deploy — 2026-11-22 ~01:25 EST (06:25 UTC)

Batch child `0099c1aa` finished 06:21 UTC; all 8 children now complete.

## Verified before deploy
- Counts exact: vpw2 650, koc2 2,927, 2k26 79 → previews/ 3,656 files, 1.3G.
- Pin overlap: all 79 pin files match the pin child's recorded sizes (0 mismatches) —
  the equivalence-map versions are what's on disk; the batch child's naive-map 19
  did not overwrite them.
- Random 20-file schema sample (10 VPW2 + 10 KoC2): 0 defects — 52 tracks/performer,
  no colons, sorted t, Hips p present, min file 20,798 B.
- Batch progress: overall COMPLETE; all stages COMPLETE/VALIDATED, spot_checks PASS.
- SEQUENCING.md: data-only deploy to data/previews/ is safe; live app.js is the
  switcher version (md5 ce047da8…, v=10) — NOT touched.

## Deploy
- rsync previews/ → /var/www/arcade/moveset/data/previews/ : 155.6 MB sent
  (8.65x compression), 1,347,327,659 B total. Live now **4,831 files, 1.4G**
  (3,656 + 1,175 No Mercy). VM disk 31G free (85%).
- known_hosts was wiped again on this VM — re-added with accept-new after verifying
  hostname bannon-oracle-vm + tmux sessions + 4,831 previews.

## Live harness verification (VM, 06:29 UTC)
- Run's stdout was lost to a broken SSH pipe (process hung after finishing instead
  of exiting — 75 min until the pipe broke), but all 7 screenshots landed and the
  log confirms the run completed through the UI tap test.
- vpw2_vpw2_superplex: t12 both bodies mid-air at top-rope height; t25 both landed.
  PASS.
- koc2_avalanche_dragon_screw: t12 carry phase; t25 BOTH bodies airborne (chained
  multi-phase plays through). PASS.
- koc2_frog_diving_body_attack: t12 attacker above the top rope in full frog
  extension (dive height works, not ground-locked); t25 landed, body traveled
  off-frame right (camera framing, not a clip defect). PASS.
- Shots: shots-vm3/ (vpw2_vpw2_superplex-t12/t25, koc2_avalanche_dragon_screw-t12/t25,
  koc2_frog_diving_body_attack-t12/t25, ui-tap-german.png).

## Live coverage after this deploy
- 4,831 / 13,499 library moves = 35.8%
- VPW2 650/973 · KoC2 2,927/2,933 · No Mercy 1,175/1,255 · 2K26 pins 79/111
