# Reversal Manifest — ALL reversals in WWE 2K26

**Lane:** unlock-2k26 lane 2 (reversal identification), 2026-12-05.
**Deliverable:** `reversals-manifest.json` (this directory) — the single manifest:
2,432 clip-hash entries with status each, 541 distinct named reversal moves,
173 grounded pairings, 23 chain reversals, 5 system slots, blockers per group.

## Counts (recomputed this lane from the files, not trusted blindly)

| Group | Count |
|---|---|
| Reversal clip hashes total (`reversals.clips`) | **2,432** |
| Verified — name + clip (hash routes A–D) | 217 (8.9%) |
| Content-linked — NEW this lane (fp4-exact MotionArea twin; name still unknown) | 10 |
| Near-match candidates — NEW this lane (frames/tracks/length identical, group90 Δ1–3) | 10 |
| Unidentified (hash + fingerprint only) | **2,195** |
| Identified-or-linked total | 227 (9.3%) |
| Named reversal moves, distinct (CAM 575 ∪ map 528) | 541 |
| Move-map reversal rows | 530 (262 file-known + 36 verified + 232 name-only, motion 65535) |
| Grounded attack↔reversal pairings | 173 (150 suffix / 22 prefix / 1 numeric); 6 playable end-to-end |
| Chain reversals ("X into Y") | 23 (6 with clips, 17 name-only, 0 grounded pairings) |

## What this lane actually moved

1. **ENG.sdb DECODED — and the standing hypothesis about it is dead.** The
   prior lanes parked ENG.sdb as "outer-encrypted, probably the clip-name
   table". AuroraForge NT100 **2.2.19** (on the VM at
   `/data/2k/tools/AuroraForge-NT100-2.2.19-Linux-x64.tar.gz`) ships
   `sdb-container-2k26.js`: the packed SDB is a cake v9.9 container
   (RotateCryptV9_9 on the first 256 bytes + ChaCha20, constant key/nonce/
   sigma, key-recovery fallback from the known raw tag `00 01 00 00` — no
   archive key needed). Decoded
   `/data/2k/extracted/2k26-subsets/bakedfile03/Sdb/ENG.sdb`:
   **112,310 records, 95,058 printable.** FNV-1a-64 of all 95,016 printable
   strings: **0 hits** vs all 6,240 catalog clip ids, **0 hits** vs the 2,432
   reversal hashes. ENG.sdb is the UI/localization string table (commentary,
   tutorials, menus), not a clip-name table. It holds 1 of 575 CAM reversal
   names verbatim ("Reversal") and 47 of 8,279 map names. `ENG_Orion.sdb`
   decoded the same way (6,679 records, 6,199 printable): also 0 hits.
   The decoded strings are landed in WWE-2k-repo
   `docs/lane-records/bannon-2k26-clip-link/decoded-eng-sdb/`.
   (Changelog claimed 113,992 records; the bf03 copy decodes to 112,310 —
   note the discrepancy, do not quote 113,992 for this copy.)
2. **"Bank not extracted" is stale.** Verified live on the VM:
   `reversals.clips` IS extracted in bakedfile01 **and** bakedfile03
   (`/data/2k/extracted/2k26-subsets/bakedfile0{1,3}/Animation/animbanks/
   ingame/general_purpose/reversals.clips`, 62,299,576 bytes, sha256
   `0871B718E6D321F40B06BD0705AE5DD21A5C93A2B3D70D6E3BD5A3BD223B9A88`).
3. **Prior routes reproduced, 0 missed.** Hash overlap (137 linkage + 11
   nonmove), map route-B (76), baked manifest (21), roles/D set — every
   previously identified hash re-derives; the 217 stands.
4. **New route — content fingerprint.** A reversal record's
   (frames, tracks, length, group90Count) matched against every catalogued
   clip. Validation on the 217 verified: 76 unique fp4 matches, **76/76
   agree on motion, 0 disagree** (bf01/bf03 duplicate copies accounted for).
   Result: **10 new content-links** (content identity, NOT name identity)
   and **10 near-matches** (group90 Δ1–3, needs keyframe confirmation).
5. **FNV brute force extended, 0 hits.** 523,974 candidates (CAM/map names
   × adefs grammar `_a_00_m/_f/_wm/_facial/_atk/_def/_vic/_rev`, motion-
   number adefs grammar on all 276 reversal motions, `rev_`/`reversal_`
   prefixes) + 64,840 path-prefixed candidates — 0 hits on the 2,215.
   FNV-1a-64(lowercased name) validated 843/843 on `.adefs` clip-name
   references, so the negative is trustworthy: reversal clip names follow
   none of the tried families.
6. **Community check.** No public reversal list/mapping and no SDB
   outer-decrypt breakthrough found (GitHub + web, 2026-12-05). AuroraForge
   current line is Beta3 / 2.2.19; the 2.2.19 container decoder is the new
   piece and was used here. The old GitHub repo
   `davegranlet/AuroraForge_WWE_PC-Game_Modding_Tool` 404s;
   auroraforge.live is the source.

## The 10 new content-links (status `content-linked` in the manifest)

Content identity only — same frames/tracks/length/group90 as the stated
MotionArea clip. The clip NAME is still unknown.

| Reversal hash | Content = motion | Move name |
|---|---|---|
| `0x7164DF9E01169C41` | 100 | Waist Lock Grab & Lockup (2k22) |
| `0xE6FBEBAF4D7BF7FE` | 1282 | motion 1282 (TBD) |
| `0x7C86307255E4F832` | 1289 | motion 1289 (TBD) |
| `0x3A3983FA7DB22289` | 802 | non-move motion 802 |
| `0xEFFA5C12467C19BA` | 802 | non-move motion 802 |
| `0x1FC73CC6441587E7` | 905 | motion 905 (TBD) |
| `0x07F02C12956B4AB6` | 50496 | Dance Appealing Punch 2 |
| `0xE143E25F14C086E6` | 42562 | Finn Comeback 2 |
| `0x7AF406FAD2D13175` | 50983 | KTFO |
| `0x2861ABEC669C3525` | 50581 | Single Axe Handle 1 |

(Twin clip ids + files are in the manifest JSON per entry. The 4 bottom rows
were confirmed by parsing `MotionArea_50375_50990.clips` and
`MotionArea_42550_42850.clips` fresh on the VM this lane — those files were
not in the 147-file catalog.)

## The 10 near-matches (status `near-match`)

Frames/tracks/length identical, group90 differs by 1–3. Probable same motion;
needs keyframe-level confirmation (decode both payloads with Aurora
`clips-codec/parse-clips-record.js`, compare joint trajectories).

| Reversal hash | Twin motion | Move name | group90 Δ |
|---|---|---|---|
| `0xE0B38B3C55990956` | 50533 | Monstrous Punch | 2 |
| `0x5D5045BED54A9697` | 50571 | Headbutt 14 | 2 |
| `0xCC2F68046DE66801` | 50646 | Fallaway Slam 1 | 2 |
| `0xF9A910A3069E686A` | 42601 | Clothesline 21 | 1 |
| `0x1E874AD027C78EF4` | 50763 | Arm Trapped Hatch Suplex | 3 |
| `0xD2F86A20BFABD4AF` | 50426 | RKO 1 | 1 |
| `0xA5465D4BF701B036` | 42593 | Fallaway Moonsault Slam | 1 |
| `0x8909C3397A0AE73B` | 42610 | Clothesline 12 | 1 |
| `0x34AC1512ED7750DC` | 486 | non-move motion 486 | 1 |
| `0x3E5DE6A4556DFD97` | 1383 | non-move motion 1383 | 2 |

Also: 8 within-bank fp4 duplicate pairs (same content, two ids, both inside
`reversals.clips`) — listed in the lane workdir notes, not separate manifest
entries. `GameAnimData.jsfb` / `JaseSolution.jsfb` samples checked: no
readable name strings (binary FlatBuffers).

## Blockers, per group (exact file / location / unlock step)

| Group | Blocker | Unlock step |
|---|---|---|
| 2,195 unidentified hashes | No name table for general-purpose animbank clips exists in any decoded 2K26 file held. ENG.sdb was the suspect — decoded and disproven (above). | (a) Find the real clip-name table: candidates are the game executable / script tables (location unknown — not in any extracted file held), or an unparsed per-bank name section. (b) OR decode `reversals.clips` payloads (bank IS extracted on the VM) with Aurora `clips-codec/parse-clips-record.js` and content-match keyframe trajectories against the 4,394 converted clips — identifies CONTENT, not names. |
| 232 name-only rows (motion 65535) | CAM records exist (names) but 65535 is the no-move sentinel; no clip file, no hash. Same name-table gap. 17 of the 23 chains sit here. | Same as above. |
| 10 near-matches | group90 Δ1–3 vs the MotionArea twin. | Keyframe-level comparison (above); promote or drop. |
| 36 motions permanently uncovered | No source clip in anything held (prior finding). | DLC/expansion CAKs — Lane 1. |

## Follow-ups (not done by this lane)

- Keyframe-compare the 10 near-matches (above).
- Hunt the real clip-name table in the game executable/scripts, or a
  per-bank name section in the `.clips` format (Aurora `clips.js` /
  `clips-layout.js` show no name field — confirmed by inspection).
- Steam login is now SAVED + VERIFIED on the VM (2026-12-05 10:40,
  DepotDownloader with `-remember-password` on every run) — Lane 1 can pull
  fresh CAKs (bf100 etc.) without the old password blocker.
- The decoded ENG.sdb strings do NOT close the TBD move-name gap (SPEC G3):
  1/575 reversal names, 47/8,279 map names verbatim. That gap needs the same
  unknown name table.

## Sources

- `clip-catalog.json`, `animit-move-map.json`, `move-clip-linkage.json`,
  `nonmove-motion-clips.json`, `k26-baked-manifest.json`,
  `k26-clip-roles.json`, `adefs-catalog.json` (repos, see manifest
  `sources`); `reversals.json` (2026-11-29); `expansion-report.md`;
  `DESIGN.md` + `revision/d-reversal-systems.md`.
- AuroraForge NT100 2.2.19 (`/data/2k/tools/` on the VM):
  `sdb-container-2k26.js` (cake v9.9 rotate + ChaCha20),
  `sdb-read.js`, `sdb-2k26.js`, `clip-catalog.js`, `clips-layout`.
- Workdir: `~/workspace/unlock-2k26/lane2-reversals/` (prior files under
  `prior/`, builder `build_manifest.py`, FNV sweeps `fnv_sweep.py`).
