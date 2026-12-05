VM remainder (round-3 survey S4) — the last live-only files from the Oracle VM deploy (`/var/www/arcade`), caught up to the repo. 158 files / 61.3 MB.

- `moveset-creator/app/models/koc2/` (155 GLBs, mirrors the live deploy path): 13 are NEW to the repo (black-tiger, gedo, genichiro-tenryu, hashif-khan, hiroshi-hase, katsuhiko-nakajima, kenta-kobashi, manabu-nakanishi, mitsuharu-misawa, shinsuke-nakamura, shinya-hashimoto, wataru-inoue, yoshihito-sasaki — 5.4 MB, SHAs match no blob on the arcade branch). The other 142 are byte-identical to the G3-landed `moveset-creator/koc2-renders/glb_fullcolor/` copies — included so the live path mirrors completely; zero new blob bytes (git dedupes identical blobs).
- `arcade/play-ps2-repo.html` + `arcade/play-ps2-vmfile.html` (live-only, absent from the repo).
- `arcade/games.json` OVERWRITE (repo `9049f2e8` → live `10f3be02ac`): live is NEWER (31 vs 30 games; +toukon-hybrid entry; toukon coming_soon → playable).

CAUTION (toukon): the live games.json references toukon ROMs (`roms/toukon-fullen.chd`, 372 MB) that do NOT exist on the VM — Bannon sweep laneB documented 76 files NOWHERE (1.07 GB). This PR lands games.json as metadata only; rebuilding the ROMs from western-heart `muse/toukon-english` is a Bannon-side decision.

Verified NOT landed (S4 re-hashed live, not trusted from S5): previews/ matches #520 (4,831/4,831); arena/ matches #499 (49/49); roster.json / README.md / emulatorjs/VERSION.md are NEWER in the repo (live needs a redeploy, not a landing); styles.css already in the repo; EmulatorJS delta is NO-LAND (re-pullable upstream v4.2.3).

Source: round-3 survey S4 manifest + plan (`survey/round3/vm-drive/`). Staged from the VM via tar-over-SSH (read-only on the VM; VM disk is 100% full — nothing written there).
