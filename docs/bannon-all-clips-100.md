# Bannon — All clips to 100%: consolidated record

Date: 2026-11-23 ~00:45 UTC. Owner order: everything decoded, extracted, verified, wired up 100%.
Coordinator record. Lane records in `~/workspace/bannon-all-clips-100/`:
`inventory.md` (33 KB), `mod-verify-land.md`, `other-banks.md`, `wiring-proof.md`,
plus `BANNON_MOVE_EXECUTION_SEAM.html`, `render-proof.html`, `render-shots.py`,
`renders/` (31 files), `vpw2-clips/` (15 JSONs), `vpw2_to_bannon.py`.

## Headline — NOT 100%

- Grand total across counted clip banks: **19,655 clips** (six banks); **21,473 motion
  records** all-source. Live in a real match: **1 clip** (the chop, 4662).
- Newly decoded + verified + landed in this push: **135 unique mod-pack clip hashes**
  (137 registry rows) + **15 VPW2 clips**. That is real progress, not 100%.
- Nothing in this push was merged to main or put on the playable build: no
  Bannon checkout / git auth in this sandbox. Wiring is draft bricks + a
  working creator + eye-checked renders, not live play.

## 1. Full inventory (lane 2, verified live via GitHub connector)

| Source | Total | Decoded | Landed | Live | Not decoded / blocked |
|---|---|---|---|---|---|
| 2K26 bank | 11,372 clip-map rows | 5,277 parsed records; 169 AnimIT-full | 97 JSONs (99 dir entries incl. manifest + report) | 1 (chop 4662) | 5,890 bank-not-extracted; 6,100 non-convertible |
| Mod packs (Dexter 60 + Golden 77) | 137 clips, 35 moves | 135 unique hashes (this push) | 135 landed JSONs in workspace | 0 | 8 moves defs-only (0 clips, excluded) |
| 2K26 port packs | 28 `.clips` bank files | 0 | 0 | 0 | Banks, not clips — records inside uncounted |
| 2K19 | 973 Bannon-format clips; 279 YANM; manifest 1,000 motions (873 non-empty, keyframes NOT decoded) | 973 in Bannon format | — | partial (engine samples bank) | YANM keyframe decode pending; PAC unpacker missing |
| VPW2 | 6,291 (4,813 move + 1,478 system); 14,118 moves, 10,765 linked, 5,291 with verified P2 | 15 converted (this push) | 0 in repo | 0 | 6,276 unconverted; NPY→Bannon + retarget owed |
| No Mercy (AKI, separate) | 499 JSON clips, 12,081,265 B | 499 JSONs in repo | — | unknown | Wiring unverified |
| KoC2 | 0 decoded; 16,660 MVS files, 271 slots | 0 | 0 | 0 | MVS bitstream uncracked (longest pole) |
| Tekken | 383 clip JSONs (T3 230 / T7 96 / DW 54 / MADE 3) | 383, all PARTIAL | — | 0 | No receiver; root x/z dropped |
| King .tkmvst | 2,787 moves, not clips — excluded | 1 file, 15.7 MB, 4/10 throw clips PASS | artifact only | 0 | Actions artifact only, expires ~2027-02-19; no durable home |
| Wrestling Empire | 0 clips | 0 | 0 | 0 | Engine logic only (PR #140 open); no Animator→Bannon pipeline |
| TNA iMPACT! | 0 decoded; 5 ANIM WADs, 12,080,320 B, unparsed; ANIMATIO.WAD 0 B | 0 | 0 | 0 | WAD parser + PHM decode blocked; PR #382 DRAFT |
| Def Jam | 306 `.ord` motion files (INDEX-motion.csv: 759 rows); FFNY 141 anim sets + 676 WAZA moves (same content, counted once) | 0 to Bannon format | 0 | 0 | No Def Jam→Bannon pipeline |
| WMXIX | 170 YANM clips in Bannon index | 170 indexed | 0 | 0 | Retarget build does not exist |
| Urban Reign | 1,151 (484 named + 667 unnamed), 31 banks | 1,151 in JSON | 0 | 0 | Not wired |
| MDickie / Fire Pro | 191 anim sequences (75 moves in mdickie_moves.json); Fire Pro game: no count found | 0 clips | 0 | 0 | Specs/logic only |

Grand totals: A — six counted clip banks **19,655** = 2K26 11,372 + mods 137 + 2K19 973
+ VPW2 6,291 + No Mercy 499 + Tekken 383. B — all-source motion records **21,473** =
A + Def Jam 306 + Urban Reign 1,151 + WMXIX 170 + MDickie 191. Excluded: TNA WADs
(unparsed), KoC2 MVS (undecoded), King 2,787 moves, 2K26 full-bank estimate
73,986–84,138, 28 port-pack banks. Baked (PR #352): 150 clips.

Conflicts resolved: 4,829 is STALE — `selection-all-verified.json` does not exist in
the repo; 11,372 (`animit-coverage.json`, fetched + parsed live) is current.
97 vs 99 landed: both true (97 clips + manifest + report). 11,343 vs 11,372 parsed
and 932 vs 838 verified moves: gaps between `linkage-index.json` and
`animit-coverage.json`, unresolved, quoted with file. 169 vs 5,277 "decoded":
different definitions (AnimIT-full JSONs vs parsed records). Status changes found
live: PR #128 (VPW2) and PR #352 (150 baked clips) are both closed, merged True —
VPW2 data is on main too (102 entries, 20,852,218 B). WH PR #1803 merged;
WH #1814/#1817/#1818 and Bannon #140/#382 still open.

Caveats: 2K19 "973" was not re-counted (listing caps at 1,000 entries). No Mercy
499 vs VPW2 6,291 overlap unverified — counted separately. 12 arcade games with no
pipeline have no clip counts anywhere — inventory still owed.

## 2. Mod-pack decodes — verified + landed (lane 1)

Parallel decode lane ran approved K26Decode; lane 1 verified + landed, did not re-run it.
- `decoded/raw/`: 135 clip JSONs + manifest (137 entries, 135 unique — 2 extra
  entries are shared hashes). `decoded/raw-staged/`: 24 + manifest (24/24).
  Staged is a strict subset of raw. Unique hashes: **135**. Registry: 137 rows,
  135 unique hashes, 27 moves with clips — matches exactly both directions.
- Missing hashes: none. Duplicates: only the 2 known shared ones —
  `1145318C3C435AC2` and `5C87C5834969F791` (Powerbomb H-Bomb 1/2; source files
  differ in exactly one byte, the motion-id byte, decode to identical t/q).
- Verification (independent scripts, every output): raw 135 checked, **133 strict
  PASS, 0 real failures**, worst |q|−1 dev 3.331e-16. The 2 nominal "fails" are
  only the shared hashes' `motion_id` (file carries 55252, first registry row
  says 55251; t/q identical). Staged 24/24 PASS.
- FK-check (27 moves, one clip each): `tools/fk_verify.py` as written 0/27 pass
  its printed criterion — solely because it counts `J_Root→J_Hips`, which carries
  animated hips translation by design. Every true rigid bone: spread exactly
  0.000 cm on all 27 moves — rigid-bone PASS 27/27. 9 moves have single-frame
  root steps of 58–114 cm; verified source-authored root/hips re-basing, not
  decode errors. PNGs under `fk/` (26 files, all 27 moves).
- Landing (§8 step 6): `tools/build_mod_landing.py`: **135 files in
  `decoded/<clip_hash>.json` + `decoded/clips-manifest.json` (137 rows),
  146,488,116 bytes.** Post-landing re-verification 135/135 PASS — metadata
  exact, t ≤ 4dp / q ≤ 6dp, every value == round(raw), worst |q|−1 after
  rounding 9.155e-07.
- DECODE_REPORT.md §6 Decode column updated by a sibling lane using lane 1
  numbers; audited: all 137 rows OK, frames/tracks/used-bits match registry.
- Caveats: FK criterion as written cannot pass for any real 2K26 clip with
  animated hips — amend to exclude `J_Root→J_Hips`. Engine must handle root
  re-basing: absolute world-Y heights go negative in re-based clips (e.g.
  Stinger feet −142 cm); heights only meaningful relative to the re-based root
  frame. Shared landed files carry `move_name` "Powerbomb H-Bomb 1" but
  `motion_id` 55252; consumers should use the manifest row's `motion_id`.

## 3. Other banks (lane 3)

**VPW2 — 15 clips decoded and verified (15/15), the only new decodes this lane.**
In `bannon-all-clips-100/vpw2-clips/` as Bannon clip JSON, using repo-vendored AKI
converter (`tools/aki/aki_to_bannon.py` v3.1, adapted — copy `vpw2_to_bannon.py`):
Frog Splash 0x2FED (15f), Shooting Star Press 0x2FE3 (13f), Moonsault Press
0x2FDE (14f), Superplex 0x2C25 P1 (40f) + verified receiver 0x2C26 P2 (45f),
full springboard set 0x30D9–0x30E2 (10 clips, incl. 116f Walking Elbowdrop).
Verification (independent script): all finite; key counts equal source NPY frames;
max bone-length error vs Bannon REST 0.0001 m; no foot below mat; pelvis arcs
sensible (dives start ~1.9 m on turnbuckle, peak 2.46–2.62 m). Cross-check: VPW2
Frog Splash pelvis arc matches No Mercy Frog Splash in repo to ≤0.02 m/frame.
Findings: (1) PR #128 MERGED (closed, merged True, by mhvnsnt 2026-11-21 15:25 UTC)
— "open, unmerged" in plans/diving docs is stale; the merge unblocked this
conversion. (2) No Mercy's stance clip 0x2DD9 does NOT transfer to VPW2
(VPW2's 0x2DD9 is a moving clip, OM-y 8). VPW2 stance found empirically by
scanning all 1,478 system clips: **anim_1A92** (OM-y 43.2, 7.2° mean distance) —
empirical, not labeled, regenerable. Limits: Moonsault/Shooting Star end mid-air
(source clips don't include landing); Superplex P1 40f vs P2 45f (alignment is a
wiring decision, not guessed); OM-x/z travel dropped in v1; nothing landed or
wired — 15 JSONs workspace-only, no PR, no viewer/live-match proof yet.
6,276 of 6,291 VPW2 clips remain.

Other banks — 0 decoded, exact blockers:
- 2K19: 0/0. 973-clip bank already in Bannon format. Blocker: PAC unpacker exists
  only as a `.pyc` referenced from a path that does not exist in this workspace,
  and `assets/2k19-packs/` does not exist on Bannon main at the returned ref —
  packs location must be re-confirmed, unpacker must run on the machine that holds it.
- Tekken: 0/0. 383 IK JSONs confirmed PARTIAL (no receiver, no root travel).
  King `.tkmvst` artifact checked live: exists, unexpired (14,386,774 B, expires
  2027-02-19), but download returns 401 Requires authentication — needs a
  GitHub-authed agent/VM or browser download, then re-extraction with
  `--compression none` (converter refuses LZ4 type 1).
- KoC2: 0/0. Only README + manifest in repo; MVS bitstream undeciphered. Next:
  Route A disassemble ELF MotionBase loader (xref 0x1189B8, MIPS64 via Capstone);
  Route B needs a candidate plaintext that doesn't exist; then file 01999 for
  slot mapping.
- TNA: 0/0. 5 ANIM WADs in hand locally, but no WAD/anim decoder exists —
  unblock is reverse-engineering the WAD format from `TNAPOV.ELF`.
- Def Jam: 0/0. 450 `.orl` motion files + 41 KB EAGL spec in repo, but README
  says "HOLD FOR RE" and no `.orl`→Bannon decoder exists — unblock is building
  that decoder from the spec.
- Wrestling Empire: 0/0. No clip bank exists anywhere; Unity Animator→Bannon
  pipeline not built.
- Nothing from `~/workspace/bannon-predecoded/` was processed, built, or wired
  (hold respected); no Windows .exe run; 2K26 AnimIT lane not touched.

## 4. Wiring + playable proof (lane 4)

- Moveset creator: `MOVESET_CREATOR_MOVES.json` rebuilt via
  `build_moveset_creator_moves.py`, patched with per-move primaries:
  **27 of 35 moves decoded and choosable** (1 finisher + 2 signature + 4 regular
  slots), 8 defs-only. `BANNON_MOVESET_CREATOR.html` re-embedded, `node --check`
  clean, headless harness **20/20 PASS** (finisher slot starts empty, defs-only
  refused with "needs decode", all 11 decoded finishers resolve from their own
  launch spot). Primary-clip map `adef-clip-map.json` (26/27 have a slot-0
  primary; Rope Walk has none by hash).
- Move-execution seam: draft brick `BANNON_MOVE_EXECUTION_SEAM.html` — resolver
  (refuses unless decoded + verified; paired play refuses without FK-evidenced
  receiver), creator→engine `fighterFromMoveset()`, finisher triggers in
  diving-brick order, `playMatch` tick hook. Tested **20/20 PASS** headlessly
  against real engines + comebacks + diving bricks (fatal-4-way match, Finn's
  CDG2 triggered from `top_rope` onto Cass; refusals verified). Exact blocker:
  no Bannon checkout in this VM and no git auth — seam cannot be appended to
  `BANNON_v150.html` or PR #130 (open, stacked on #117) from here.
- Playable proof: `render-proof.html` + `render-shots.py` (Playwright/Chromium,
  vendored three r128). **6 families proven with 23 eye-checked stills** in
  `renders/`: Coup De Grace 2 on Big Cass (7 stills: perch → airborne tuck →
  feet-first landing on Cass → recovery), Chaotic Dragon Suplex bridge,
  Rainmaker lariat (f97, max arm reach), Kyle Fletcher Scoop Slam lift,
  Helluva/Blue Thunder Bomb (attacker segment), SSP Kamigoye + landing segment.
  Findings: D-conjugation fix (`q→(x,−y,−z,w)`) verified empirically; CDG2
  re-base +1.3332 m measured from the clip (group on top turnbuckle, landing on
  mat); Cass staged from the clip's own `J_Opponent` track. Two "primaries"
  turned out to be victim clips (Helluva `3500F4DA73BF6AA0`, SSP
  `ED974C07E0D0FCB8` — both lying flat by FK profile); proofs use real attacker
  segments instead and say so. Pairing sync is approximate (separate segments,
  not one timeline) — labeled in the record.
- Demo viewer: parallel lane replaced lane 4's rewrite with a v2; lane 4 verified
  it — **27/27 Play buttons enable** via `clips-manifest.json` headlessly,
  D-conjugation correct, local vendor three. Divergence flagged: v2 assigns
  receivers by first-'b'-bracket naming, not FK evidence (its Helluva
  "receiver" is a crouched figure, not a downed one) — disagrees with the
  seam's FK-only rule; owner should pick one.
- Still blocked: 8 defs-only moves (Middle Rope Bomaye, Military Press GTS,
  Project Angle, Sacred Silence, Saiba Express, Sandie Driver 3, Standing Lawn
  Dart, Switchblade Combo) — no clips exist; never faked. Rope Walk incomplete
  — segment `61000a000` missing; `[40944a000]` is an orphan, not that segment;
  stomp part payload-identical to CDG2. Missing slot-0 segments — Helluva Kick
  `42215a000`, SSP flight `55144a000`, Stinger Splash `42208a000`, Rainmaker 2
  `42008b010`, Remigiri `39963b010`. Paired play for 26/27 moves — FK receiver
  roles exist for CDG2 only. Damage/impact/pin/table-break — MatchCreatorTables
  values null, never invented. GLBs have no textures (white renders are the
  asset's real state).

## 5. What is still NOT 100% — next unblock steps

1. Repo landing (biggest): no Bannon checkout / git auth in sandbox. Next: a
   git-authed machine / VM — branch, CHECKPOINT first, land 135 mod JSONs +
   15 VPW2 JSONs in `assets/moves/2k26/clips-animit/` (and VPW2 dir), refresh
   manifests, append seam + creator bricks, BOTH deploy lists, PR vs
   `muse/web-upgrade`, then merge to main, fresh `phone_play` census.
2. 2K26 bank: 5,890 clip-map records bank-not-extracted — VM pull, disk-gated
   (7 unknown CAKs, 95.94 GB, VM disk was 100% full when last checked);
   6,100 non-convertible by type.
3. VPW2: 6,276 clips remain — run the proven NPY→Bannon converter in batch +
   VPW2 skeleton→Bannon rig retarget.
4. KoC2: MVS bitstream — Route A ELF disassembly (see §3).
5. King .tkmvst: GitHub-authed download (401 now), re-extract `--compression none`.
6. TNA / Def Jam / 2K19 PAC / Wrestling Empire: decoder-building work, each with
   its own spec/source in §3.
7. Paired play: FK receiver roles for 26/27 mod moves; missing slot-0 segments
   listed in §4.
