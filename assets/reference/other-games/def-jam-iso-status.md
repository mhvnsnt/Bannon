# Def Jam: Fight for NY — ISO status (verified 2026-11-19)

**The full ISO is NOT available anywhere we can reach.**

- Game: Def Jam: Fight for NY (EA Chicago, 2004), PS2 USA SLUS_210.04.
- ISO: `SLUS_210.04.Def Jam - Fight for NY.iso`, 4,694,573,056 bytes (4.47 GB).
- Source: Internet Archive `slus-210.04.-def-jam-fight-for-ny`.
- TeraBox: the manifest (`western-heart/TERABOX-MANIFEST.md`) lists
  `/western-heart/def-jam-fight-for-ny/` as **PLANNED** — the ISO was never
  uploaded. Verified against the manifest 2026-11-19; no 2K or Def Jam ISO
  entries exist in it at all beyond that PLANNED line.
- The 2026-10-16 partial download (1,480,790,016 bytes, ~31.5%, parked by the
  disk-space law at `~/workspace/terabox-staging/def-jam`) is **gone** — that
  path does not exist on this VM. It was on another machine or was cleaned.
- No GitHub release holds the ISO (the manifest's storage plan listed a
  release + dedicated repo + TeraBox; only the dedicated repo
  `mhvnsnt/def-jam-fight-for-ny` exists, and it holds only AGENTS.md +
  lane-logs — no game data).

**What we DO have (staged here, no ISO needed):** the 2026-10-13 surgical
extraction (~450 MB pulled via HTTP Range requests, no full download):

- All data XMLs: FIGHTER.XML (142 fighters), VENUE.XML (48 venues),
  COMBS.XML, ENTITY.XML, GAMEDATA/GCONFIG/AKI_CFG/CHARS/TAUNT.XML
  → `def-jam/surgical/xml/` (also in `wrestling-game/.../data/`).
- Motion: MAIN_ALL.DAT (WAZA move DB, 676 named moves), ANIMTAGS.DAT
  (1,919 anim tags), CAMERA.XML, waza_names.txt → `def-jam/surgical/motion/`,
  `def-jam/surgical/audio/`, `def-jam/motion/waza_names.txt`.
- Motion triplets: 141 wres sets (`.mnl`/`.ord`/`.orl`) + 329 blazin' sets +
  base00 → `.orl` + `.mnl` staged at `def-jam/motion/{wres,blazin,base00}/`;
  `.ord` files indexed only (`def-jam/INDEX-motion.csv`) — they are the
  300–755 KB EAGL-object payloads, still needing decode.
- Models: 78 fighter sets (`.ssh` mesh + `.o` rig + `_F.o` face) in
  `wrestling-game/.../models/fighters/` (26.9 MB) — SHPS mesh decode is open
  RE work, so only a 1-fighter sample is staged (`def-jam/surgical/chars-sample/`);
  full index at `def-jam/INDEX-models.csv`.
- CAW parts: 7,948 files / 208 MB in `wrestling-game/.../models/caw-parts/`
  — indexed only, same SHPS blocker.
- Venues: 858 files / 48 MB in `wrestling-game/.../models/venues/` —
  indexed only, same blocker.

**To finish Def Jam:** re-pull the ISO (Archive.org URL in
`def-jam/ISO-MANIFEST.md`) on a machine with disk headroom (Oracle VM), or
continue surgical range extraction for the remaining VIV archives. The
`.orl` bone-track decode + SHPS mesh decode are the two open RE jobs; both
are multi-day work, documented in `def-jam/EAGL-FORMAT-SPEC.md` and
`def-jam/ANIMATION-FINDINGS.md` §7.
