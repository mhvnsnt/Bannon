# Other-Games Gaps — Bannon Gap Audit (non-2K26 games)

**Date:** 2026-11-21 ~22:15 EST · **Lane:** other-games gaps (read-only; no downloads, no repo writes, no PRs)
**Baseline:** the 2026-11-20 coverage audit (`~/workspace/bannon-coverage-audit/`, ~8% wired overall, 45 games).
**Method:** Nov 20 per-group lane reports + `expanded-moves-pull` inventory + PR #232 roster docs, re-checked against Nov 21 workdirs (wave reports, lane handoffs, merge-coordinator records). PR states are inferred from workdir records only (merge-coordinator TSVs + MERGE_LOG.md + lane PR-landing records); where no workdir record exists the state is marked **UNVERIFIED**, not guessed.
**"Wired"** = content working in Bannon's engine on `muse/web-upgrade` (the integration branch). Content on an open PR branch or in a workdir only = NOT wired. Content merged into `muse/web-upgrade` counts as landed; in-game play verification is a separate step and is flagged where owed.

## Coordinator corrections (live GitHub API checks, 2026-11-21 ~17:30 EST)

1. **The "vanished" main-targeting PRs are RESOLVED — they are MERGED into
   `main`.** All of #110–#115, #117, #119, #122, #124–#128, #132–#134, #136–
   #139, #141–#143, #145, #146, #149, #164, #167, #175, #176 (and #108, #238,
   #245, #247, #249, #223) show `merged_at=2026-11-21T15:25:56Z` (10:25:56
   EST) with base `main`. The content is safe in the repo. **BUT it is NOT on
   `muse/web-upgrade`:** live compare shows web-upgrade **44 ahead / 268
   behind main** (merge base `d47ebc26`, main head `a27baf73` @ 15:55Z). The
   gap is now a **branch-divergence gap** — main's 268 commits (incl. the
   verify-and-complete content: M1 VPW2 movesets, M3 No Mercy clips, K1/K2
   studies, A1 2K19 arenas, Nemesis header, 2K moveset library, bios, canon
   docs) need a main→web-upgrade merge or cherry-picks before the game Mars
   plays has them. Read every "UNVERIFIED (see flag above)" in this doc as
   "merged into main, NOT on web-upgrade."
2. **Jay-Z graft landing is IN FLIGHT, not stopped.** The parent spawned a
   landing resume lane (455abd9f) after Mars's ~17:00 go-ahead; the
   ~13:20 EST flag-stop is superseded.
3. **Miz default RULED (Mars 2026-11-21 ~17:20): '09 is the default, NOT
   '26.** #251 is UNHELD — it may merge with Miz '26 NOT as default (later
   attire / new character, name still TBD).
4. **Titan split (Mars ~17:25): Abyss and Great Khali get their OWN
   characters** — they do NOT go to Titan, not even as later attires
   (supersedes the ~17:16 re-slot order). Split lane dd14b8af is correcting
   #259 + #275; the coordinator holds both until the corrections land. A
   canon audit lane (8ed6b041) is checking all mappings for Titan-class
   mistakes (Aerialist, Melissa/Stephanie/Chyna, Mangle/Funk, Cain/New
   Jack). Read the wave-3b Titan rows below with that correction.
5. **PR #114 (Fire Pro decompile path fixes) is merged into main**
   (15:25:56Z) — not "open, state unverified."

## The one thing that changed everything since Nov 20: the merge wave

On 2026-11-21 the merge gap — the Nov 20 audit's #1 finding — largely closed for web-upgrade-targeting work:

- **PR #220 (integration) merged** 64 web-upgrade-targeting PRs into `muse/web-upgrade` in one branch (`d47ebc26`, merged 2026-11-21 ~13:2x EST). Among them: #165 (1,515 VPW2+KoC2 moves), #156 (20 No Mercy clips), #152 (Gore retarget), #173 (Gang Beasts/HFF movement research), #180 (UVPW/Neckbreaker research), #181/#182 (UI themes + menu layouts, incl. `we`, `hardtime`, `tekken7`), #184 (2K19 PAC toolchain), #199 (God Within WE v1.8.0 + Devil Within 100%), #209 (real 2K19 arenas), #211 (119 re-converted GLBs), #160–#163 (exertion phases), #215 (wave 2 models), #216 (Gangrel→Grave), #217 (2K26 universal rig), #198's content (JOEMASHUPS 23 mods, via the d47ebc26 fix commit — #198 itself is now redundant, still open), #192 (God Within saves), #170/#174/#177/#178/#188/#190 (2K26 bricks).
- **The merge coordinator then merged ~25 more**, in order: #219 (Trap Shinobi, Tekken 8), #225 (2K ropes), #227 (SDB strings), #236, #232, #234, #240, #244, #242, #243, #228, #230, #233, #235, #250, #253, #254, #261, #252 (canon→model alias), #255, #257, #226, #246 (wave 3g), #221 (wave 3c), #222 (wave 3a). `muse/web-upgrade` head is now `87b5a42a`.
- **Still open (coordinator's `open-prs-now.tsv`, 2026-11-21 22:07 UTC):** #239 (GTA Ronye), #251 (wave 3d — **HELD**, Miz default ruling), #259 (wave 3b — NEXT in queue), #262 (wave 3e), #265 (wave 3f), #269 (wave 3h), #274 (alt-sources, 10 games), #264 (skinning fix), #266, #268, #273, #271, #267, #256, #258, #260, #231, #224, #218, #123 (UVPW, vs main), #166 (arcade, vs main), #237, #116/#121 (2K19, vs wwe2k-wireup), #118/#130/#144 (stacked physics), #120/#140 (WE UE), #147/#148, #229/#241/#270/#272 (arcade/creator). Plus #275 (wave 3b characters) pushed ~17:15 EST, after the TSV snapshot.
- **Jay-Z graft is done but unlanded:** `kray_z_default.glb` complete (gates 10/10, renders 4/4 PASS) in `~/workspace/bannon-jayz-graft/`; the landing was STOPPED by an execution-risk flag — no branch/PR exists yet.

## ⚠️ FLAG — RESOLVED (see Coordinator corrections above): the main-targeting PRs are merged into `main`, NOT on `muse/web-upgrade`

The #220 PR body (~03:27 EST Nov 21) lists **34 open PRs vs `main`** as "report only, not merged here" — including #119 (WE Atlas + CPU logic), #127 (M2 2K→No Mercy anims), #128 (M1 VPW2 movesets, 98 wrestlers / 14,118 moves), #137 (M3 No Mercy moves, 499 clips), #139 (K1 AKI move study), #141 (A1 2K19 arenas), #142 (K2 2K19 per-move IK), #149 (industry pull — the Nemesis-inspired `bannon_rivalry.h`), #167 (research notes), #175 (2K moveset library), #176 (VPW2↔KoC2 side-by-side). **Live API check 2026-11-21 ~17:30 EST: they are all merged into `main`** (batch `merged_at=2026-11-21T15:25:56Z`). The content is in the repo — but web-upgrade is 268 commits behind main, so **the game Mars plays does not have it**. The gap is a main→web-upgrade merge (or cherry-picks), not a re-landing. This affects the No Mercy, VPW2, 2K19, Shadow of War, and Wrestling Empire rows below: read their "UNVERIFIED" marks as "merged into main, NOT on web-upgrade."

## ⚠️ FLAG: two source losses on Nov 21

- **Toukon Retsuden game files are GONE.** `/home/ubuntu/toukon-english/` (incl. the 372 MB full-English v6 CHD) no longer exists on the VM — lost in the 2026-11-20 VM replacement. No Toukon files exist anywhere reachable now. The Nov 20 "provisionally playable" arcade flip is moot until re-downloaded.
- **KoC2's `lane-koc2/extract/kc2firemvs` was DELETED** (disk-clear). The KoC2 v1.2 converter now runs against the surviving `v11_mvs` copy in `~/workspace/preview-clips/export/`. The full `grok-declined-items/lane-koc2/` dir is gone from the workspace listing.

---

## 1. WWE 2K19

| Item | Source / location | Has now | Missing | Needs |
|---|---|---|---|---|
| Arenas (brick + payload) | PR #209 `muse/web-upgrade-2karena` | **MERGED via #220**: BANNON_ARENA_2K brick + 8 GLBs (RAW/SD/WM31/WM34 presets), 102 PNGs, 8 UE arena JSONs | Black Titantron, dark stage, crumpled PBR drapes, procedural crowd, NXT has no bowl (per arena-program starting state) | WIRE (fix the 5 arena defects; NXT bowl) |
| PAC toolchain | PR #184 `muse/sweep-verify-canon` | **MERGED via #220**: `pac_unpack.py`, `yuke_bpe`, `HSPC` | — | — (done) |
| A1 arenas (163-PAC index + 8 piece-GLBs) | PR #141 `muse/a1-2k19-arenas` (vs main) | 163-PAC index + 8 converted arena-piece GLBs on the branch | PR state **UNVERIFIED** (see flag above); arena OBJs are point clouds (0 faces); no wrestler textures | WIRE (verify PR state; arena faces) |
| K2 per-move IK study (175 moves) | PR #142 (vs main) | 175 DataTable moves (FULL 3 / PARTIAL 138 / GAP 34) on the branch | PR state **UNVERIFIED**; study data, not engine wiring | WIRE (verify PR state; wire IK data into the move system) |
| Converted GLBs (W4) | PR #121 `muse/w4-2k19-glb` (vs `wwe2k-wireup`) | 52 files on the branch | Still open (stacked base); not on web-upgrade | WIRE (retarget to web-upgrade after #220, per coordinator note) |
| W1 fixes (app ID) | PR #116 (vs `wwe2k-wireup`) | 2 files on the branch | Still open (stacked base) | WIRE (retarget) |
| Raw game files | `alt-sources/wwe2k19/` on branch `muse/alt-sources` (PR #274, open) | **NEW 2026-11-21**: 2,743,029,612 B / 1,102 items, verified + pushed (3 batches) | Contents not inventoried in workdirs — what subset of the game this is (install? extracts?) is unverified; not merged (#274 open) | WIRE (merge #274; inventory contents; extraction from repo copy now possible) |
| XIX ISO (1.46 GB) | Another agent's local working copy (Nov 20) | Not on this VM or TeraBox | Still not in hand | PULL (locate the ISO or re-source) |
| 445 wrestler entrance PACs (285 MB) | Secured-not-downloaded (Nov 20) | Located, never pulled | Still not downloaded | PULL |
| YOBJ→glTF converter | JBOY pipeline (`tools/yobj2glb/`) | **PROVEN Nov 21**: Gangrel (merged via #220, #216) + Ospreay 4 GLBs (wave 3b, PR #259 open) | Oodle install.sh landed in #259; `pac_unpack.py` texlib case fix landed in #259 | — (done; Ospreay wiring awaits #259 merge) |
| YANM (animation) decoder | — | Nothing | Still missing — no 2K19 motion decoding exists | BUILD |
| Ospreay 2K19 models | Wave 3b, PR #259 (open) | 4 GLBs converted, gated, rendered | PR open, not merged; Ospreay-half moveset OWED (needs AEW-game pull or later 2K pull) | WIRE (merge #259; moveset PULL) |
| Older-2K Audience (crowd) data | — | None in workspace (crowd lane checked Nov 21) | 2K19/2K20/2K22/2K24/2K25 audience bodies for the crowd factory | PULL (follow-up hunt; 2K19 raw files in #274 are the first place to look) |

**2K19 verdict:** biggest mover of the older 2Ks — arenas + PAC toolchain are now on web-upgrade, raw files are in-repo via #274, and the YOBJ pipeline is proven. Remaining: merge #274/#259/#121/#116, verify #141/#142, YANM decoder, XIX ISO + entrance PACs.

## 2. WWE 2K20

| Item | Source / location | Has now | Missing | Needs |
|---|---|---|---|---|
| Gangrel 2K20 mod → Grave | PR #216 `muse/jboy-gangrel` | **MERGED via #220**: Grave is the only fully-wired wave character (canon key == model key) | Gangrel GFX entrance media (5 `.bk2` + `Blood (Gangrel).wem`) is in wave 3f PR #265 (open) | WIRE (merge #265 for entrance media) |
| 34 motion PACs (2K15–2K20) | Located 2026-11-19, "secured on release but not downloaded" | Located only | Still never downloaded — the only known 2K20 motion lead | PULL |
| Game files | — | None anywhere | Entire game | PULL (not in Mars's Steam library; swarm/repack route per his rule) |
| Matt Hardy / Shane McMahon finishers | Wave 3b characters doc | AKI move pools in registry; Twist of Fate / Leap of Faith / Coast to Coast flagged owed | Need a 2K20/2K22-era pull (data not held) | PULL |

**2K20 verdict:** one character (Grave) fully wired; everything else is the un-downloaded motion PACs + no game files.

## 3. WWE 2K22

| Item | Source / location | Has now | Missing | Needs |
|---|---|---|---|---|
| Raw game files | `alt-sources/wwe2k22/` on branch `muse/alt-sources` (PR #274, open) | **NEW 2026-11-21**: 5,701,116,343 B / 11,931 items, verified + pushed (6 batches) — the largest 2K22 holding ever | Contents not inventoried in workdirs; not merged (#274 open) | WIRE (merge #274; inventory; this is now the extraction source for stock 2K22 models) |
| 4 `.mdl` models (Vader #11, Andre #98, Jamal/Umaga #184, Nakamura #297) | Oracle VM `/data/2k` area (bf00–bf02, JSFB-era `.mdl`) | In hand on VM (Nov 20) | Still 0 converted — no 2K22 `.mdl`→GLB conversion has run; Nakamura is attire-only (baseModel in bf03–07, unextracted) | WIRE (run the converter — it now supports 2K15–2K24 `.mdl` incl. the 2K22 28B BONE variant + 0xFFFF skin sentinel fixes from wave 3b) |
| Road Warrior Animal 2K22 mod | Wave 3b, PR #259 (open) | 1 GLB converted (tkn57), gated, rendered | PR open, not merged | WIRE (merge #259) |
| JBL Judgement Day '04 | Wave 3d, PR #251 (HELD) | Texture-only mod (2 `.dds`, no model) — no conversion possible | The '04 look needs a stock-2K22 extraction (now possible from the #274 files) or another mod | PULL (extract stock JBL from #274 files) / WIRE |
| Game (Steam) | Mars owns, 49.2 hrs | Owned | DepotDownloader pull never run (VM Steam works; this VM's doesn't) | PULL (optional — #274 files may already cover it; inventory first) |

**2K22 verdict:** transformed by #274 — from 4 loose `.mdl` files to 5.7 GB in-repo. The work is now inventory + conversion, not acquisition.

## 4. WWE 2K24

| Item | Source / location | Has now | Missing | Needs |
|---|---|---|---|---|
| Retro Orton attires (3 GLBs) | JOEMASHUPS 31 (SES_HEAD) | **MERGED via #220** (#198 content): retro / retro_polo / retro_tee | — | — (done) |
| Tensai 2012 | Wave 3h, PR #269 (open) | 1 GLB (Breezus 2K24), 211 joints, gated, rendered | PR open, conflicts (6 files, recipes in the wave report) | WIRE (merge #269) |
| Great Khali | Wave 3b, PR #259 (open) | 1 GLB (felipevaldebbnn 2K24), 130 joints — **old-converter GLB kept** (PR #221's converter REGRESSED it to 0 joints; wave 3h's BONE-variant fix may fix it — Khali re-test owed to wave 3b) | Re-test vs the BONE-variant fix not run; PR open | WIRE (re-test + merge #259) |
| Edge WM16 (Stephanie + Triple H) | Wave 3e, PR #262 (open) | 2 GLBs (AlcLegacy 2K24 `.mdl`), gated, rendered | PR open, conflicts (7 files) | WIRE (merge #262) |
| Game files / AnimIT | — | Nothing — no files, no torrent, no directory (verified Nov 21; the one staged VM torrent is Casual Pro Wrestling, NOT 2K24) | Entire game; 0 clips decoded | PULL (re-source from scratch — swarm search as the 2K25 lane did) |
| Titus 2K24 port (default) | PR #222 (merged) | Titus default REVERTED to the 2K24 port on merge | — | — (done) |

**2K24 verdict:** mod-only, same as Nov 20, but 4 more mod models converted. The game itself is still entirely absent and was never even staged.

## 5. WWE 2K25

| Item | Source / location | Has now | Missing | Needs |
|---|---|---|---|---|
| Mods converted (waves 3b/3e/3f/3g) | PRs #259 (open), #262 (open), #246 (MERGED), #265 (open) | Priest '25, Muta '05, Flair Starrcade '87 (MERGED, true default), Titus port pack 2019+suit (MERGED), Lita Jun 2001, Stephanie 2002, Gorgon V Pack (in #251, HELD) | #259/#262/#265 open; #251 held | WIRE (merge the wave PRs) |
| Andre Chase mod | `joemashups-pull/sources/pwm-free/Andre_Chase_By_Jebuscrisps_2K25` (37 MB) | In hand | Still not extracted, not converted (no evidence any wave touched it) | WIRE (extract → convert → wire) |
| Game files | VM `/data/2k/downloads/wwe2k25-fitgirl-v128` | **PARTIAL — 368 MB** (`fg-01.bin`, `fg-02.bin` only; full repack ~50–100 GB) + RUNE stub (300 KB, torrent entry only) | ~99% of the repack | PULL (finish the FitGirl v128 download — 37 seeds, staged paused — or the RUNE ISO) |
| Ladder finishers (mechanic) | Weapons/physics lane, PR #273 (open) | **VERIFIED Nov 21**: 2K25 (Mar 14, 2025) was the last WWE game with finishers off the ladder; 2K26 removed them (26 ladder moves, ZERO ladder finishers in the 2K26 catalogue). `ladder_finishers.js` payload built (436 lines, harness 51/51) | Motion is RECONSTRUCTED on Bannon's systems — no real 2K25 clips (no K25 decoder, no 2K25 clip bank); AI use + creator UI unwired; PR #273 conflicted (base moved) | WIRE (merge #273) + PULL (2K25 clips later — decode RKO/Rock Bottom-class clips, swap the motion layer) |
| AnimIT clips | — | 0 decoded, 0 landed, 0 retargeted | Entire 2K25 clip set | PULL (needs the full game first, then the same `.clips` decode path as 2K26) |
| Titus Complete Port Pack 2K25 | Wave 3g (PR #246, merged) | 2 attires landed | — | — (done) |

**2K25 verdict:** the mod side is nearly done; the game side is 0.4% present. The ladder-finisher finding makes finishing the 2K25 download a named follow-up (real 2K25 motion clips).

## 6. JOEMASHUPS / community mods (cross-game)

| Item | Source / location | Has now | Missing | Needs |
|---|---|---|---|---|
| JOEMASHUPS 31 (wave 1) | PR #198 `muse/joemashups-2k26` | Content **MERGED via #220** (d47ebc26 fix commit, a superset — #198 itself now redundant, still open) | — | — (done; #198 can be closed as redundant) |
| Wave 2 (Scott Hall, Boogeyman, Ricochet) | PR #215 | **MERGED via #220** | — | — (done) |
| Wave 3a (Nash, Rock, Jericho, Steiner, Cactus, Titus, Sting) | PR #222 | **MERGED** (merge commit `87b5a42a`, 2026-11-21 ~17:0x) | Sting's rigging predates the PR #264 Euler fix — Toxin lane re-verifies/re-converts | WIRE (Toxin perfection lane, in flight) |
| Wave 3c (AJ, Flair, Miz, Anderson) | PR #221 | **MERGED** (merge commit `e49bde1b`) | The Miz's new character name still TBD (Mars's call); Miz default '09 vs '26 still Mars's call | WIRE (Mars ruling) |
| Wave 3g (Flair '87, Titus 2019/suit) | PR #246 | **MERGED** (merge commit `7bd60afd`) | — | — (done) |
| Wave 3b (10 mods, 18 GLBs) | PR #259 `muse/wave3b-huntbd` | Converted, gated 18/18, rendered 18/18, wired | **OPEN — NEXT in merge queue** (conflicted) | WIRE (merge #259) |
| Wave 3d (Miz '26, Gorgon ×6, Funk, Benoit ×20, Gallows, Farooq, Bradshaw) | PR #251 `muse/wave3d-followup` | 32 GLBs landed on branch, gated 32/32, rendered 32/32 | **OPEN — HELD** (Miz default-at-merge '09 vs '26 is Mars's call; NOT covered by the ~17:00 merge go-ahead) | WIRE (Mars ruling, then merge) |
| Wave 3e (Jeff Hardy, Lita, Road Dogg, Stephanie ×2, Triple H) | PR #262 `muse/wave3e-huntb` | 6 GLBs, gates PASS, pal>512 skinning bug FIXED in this PR | **OPEN**, conflicts (7 files; merged converter must carry BOTH sides' fixes — 3e's pal fix + base's 3b 2K22 fix) | WIRE (merge #262 with the special resolution) |
| Wave 3f (Bret ×2, Goldberg, Shane KOTR, Edge ×24) | PR #265 `muse/wave3f-lane4` | 28 GLBs, gates PASS, 56 renders look-checked | **OPEN** (mergeable) | WIRE (merge #265) |
| Wave 3h (Locomotive, 7 attires) | PR #269 `muse/wave3h-bloom` | 7 GLBs + entrance media (89 MB), gates PASS | **OPEN**, conflicts (6 files, recipes in the wave report) | WIRE (merge #269; Locomotive perfection lane then re-rigs onto the 175-joint rig) |
| Perry Saturn 2K23 (Gary Venus) | `joemashups-pull/sources/perry-saturn-2k23-smacktalks/perry_saturn_2k23_tkn57.rar` (75 MB) | In hand | Still not extracted, not converted — no wave report mentions it | WIRE (extract → convert → wire as Gary Venus) |
| Andre Chase 2K25 | See §5 | In hand, 37 MB | Still not extracted, not converted | WIRE |
| Gangrel ×2 (entrance media) | Wave 3f, PR #265 | 5 `.bk2` + `Blood (Gangrel).wem` on the branch | PR open | WIRE (merge #265) |
| A-Train (2002–2004) | — | NO mod anywhere (wave 3h searched) | No A-Train model exists in any source found; Albert 2000 T&A is the closest coverage | PULL (continued hunt) / BUILD (only if Mars orders a build) |
| Canon/model key split | PR #252 `muse/canon-model-alias` | **MERGED**: 23-row alias table (10 LIVE, 13 FORWARD); select dedup; harness 35/35 | In-game check QUEUED (needs v3 deploy); BANNON_FRONTEND MODEL cycler fix belongs in a follow-up | WIRE (in-game verification on v3) |
| Movesets for wave characters | PR #275 (wave 3b characters, pushed ~17:15 EST) + roster program | 23 of 34 audited wave characters had NO moveset (Nov 21 ~09:05); #275 adds 12 movesets / 217 moves for 8 wave-3b wrestlers | Animal moveset OWED (needs 2K17/18/19 legend pull); Ospreay-half OWED (AEW-game pull or later 2K pull); Matt Hardy + Shane finishers OWED (2K20/2K22-era pull); 8 in-flight characters not in the 127 at all | PULL (the three owed moveset sources) + WIRE (author movesets for the rest) |
| Skinning re-verification | Waves 2/3a/3c/3d/3f/3g | Never ran posed renders or an A7 check | Any source with a >512-bone skeleton silently lost skinning (same class as Jeff/Lita in 3e, Abyss in 3b) — re-conversion owed | WIRE (re-convert with the fixed converter + A7 gate) |

**Mods verdict:** the landing bottleneck is broken — 5 wave PRs merged Nov 21, 5 more open (1 held on a Mars ruling). Remaining work is merges + the three owed moveset sources + Saturn/Andre Chase + the A7 re-conversion sweep.

## 7. WWF No Mercy (N64, 2000)

| Item | Source / location | Has now | Missing | Needs |
|---|---|---|---|---|
| Full ROM extraction | western-heart PR #1759 (MERGED) + #1755 (MERGED) + #1757 (MERGED) | 12,409 files on WH main (`teardown/wwf-no-mercy/`); 5,781-file animation bank; 4 Numbered signature move→AnimID map | — | — (done) |
| 4 models as default attires | Live deployed build + web-upgrade | Angle, Austin, RVD, Rhino rigged GLBs in the live game | 38 of 42 roster models, incl. the 11 canon-sweep targets (assembly + face mapping undone — face→wrestler mapping needs WrestlerDefs parsing at 0x465B8) | WIRE (assemble + face-map the 38; PR #87 "10 wrestler models (13 GLBs)" stays closed-unmerged — re-do, don't revive) |
| 12 AKI clips playable | `move_clip_map.json` in the live build | Angle Slam, Ankle Lock, Frog Splash, German Suplex Pin, Lou Thesz Press, Piledriver, Rolling Germans, Senton Splash, Spear, Spinebuster, Spinning Heel Kick, Stunner | 4,397 of 4,409 move clips unconverted | WIRE (convert in batches; the preview-clips AKI-N64 lane is converting No Mercy banks now — see below) |
| M3 No Mercy moves (499 clips + 1,626-move universe) | PR #137 `muse/m3-nomercy-moves` (vs main) | 510 files on the branch | PR state **UNVERIFIED** (see flag above) | WIRE (verify PR state; land) |
| M2 wire 2K moves to NM anims + damage | PR #127 (vs main) | 2 files on the branch | PR state **UNVERIFIED** | WIRE (verify PR state) |
| Easy-move retarget (20 clips) | PR #156 | **MERGED via #220** | — | — (done) |
| Gore retarget fix | PR #152 | **MERGED via #220** | — | — (done) |
| K1 AKI move study | PR #139 (vs main) | 216 files on the branch | PR state **UNVERIFIED** | WIRE (verify PR state) |
| AKI N64 family conversion (in flight) | `~/workspace/preview-clips/aki-n64/` | **NEW Nov 21**: No Mercy bank + clips + `nomercy-map.json` + 10 proof previews (incl. German Suplex Pin, Chokeslam From Hell, Austin Elbow Drop) | Full-batch conversion + engine wiring not done; preview-clips lane is running | WIRE (let the lane finish; then land clips in the engine) |
| Arenas / sound / UI / CAW | `~/workspace/no-mercy-reextract/full-rom/` | Extracted (arenas 1.8M, sound 31M, textures 6.0M, ui 1.1M, caw 271K) | None in the engine | WIRE |

**No Mercy verdict:** the only AKI game with anything in the engine (4 models + 12 clips + 20 easy-move clips now merged). The 499-clip M3 PR's state is the open question; the preview-clips lane is the live conversion path.

## 8. Virtual Pro Wrestling 2 (N64, 2000)

| Item | Source / location | Has now | Missing | Needs |
|---|---|---|---|---|
| Teardown (full extraction) | western-heart PR #1769 `muse/jp-sourcing` | 28,359 files on the branch (animations, models, moveset, roster, sound, text, textures, file-table.csv, FILES-SHA256.txt) | Still open on WH (no evidence of merge; WH had no sweep Nov 21 — state unverified, presumed open) | WIRE (merge WH #1769) |
| English completion | western-heart PR #1784 + #1785 | 634 strings (help screens + Royal Road Succession + credits); sweep receipts | Still open on WH (presumed) | WIRE (merge WH #1784/#1785) |
| M1 VPW2 movesets (98 wrestlers, 14,118 moves) | PR #128 `muse/m1-vpw2-movesets` (vs main) | 104 files on the branch | PR state **UNVERIFIED** (see flag above) | WIRE (verify PR state; land) |
| All VPW2 + KoC2 moves (1,515 distinct) | PR #165 `muse/allmoves-vpw2-koc2` | **MERGED via #220**: 560 VPW2 + 955 KoC2 moves as catalog entries, 47 wrestlers, from 8,482 instances | Catalog entries only — clips need AKI-to-Bannon conversion to play; 193 real-but-unnamed VPW2 moves have no library entry yet | WIRE (convert the 560 VPW2 clip links into runtime clips; add the 193 unnamed) |
| VPW2 move map (preview-clips) | `~/workspace/preview-clips/maps/vpw2-map.json` | **NEW Nov 21**: all 973 VPW2 moves → (P1 fid, P2 fid); 650 have bank clips; 323 have verified fids but the .npy isn't in the bank yet | 323 `.npy` extractions owed (ROM extraction follow-up) | PULL (extract the 323 missing bank clips) + WIRE (convert) |
| ~100 assembled VPW2 wrestlers (OBJ+MTL + renders) | `~/workspace/creator-vpw2-renders/` | ~100 assembled OBJ+MTL + head/body renders (44 VPW2-textured renders live in the creator app, winning on overlaps) | OBJ, not rigged GLB; not in the Bannon engine as fighters; 127 of the 481 canon names are VPW2 low-poly only and need an upgrade to a real model | WIRE (OBJ→GLB + rig + wire; or route via 2K26 stock/mods per the stock-first rule) |
| Terry Funk (LOW model) | PR #143 (open) + wave 3d | VPW2 source in repo (481-map entry); a 2K23 Terry Funk mod converted in wave 3d (PR #251, HELD) | VPW2 Funk model not converted; the 2K23 Funk's role (Mangle attire?) awaits Mars's ruling | WIRE (Mars ruling; merge #251) |
| 13 hidden-25 VPW2 models | `~/workspace/vpw2-hidden25-renders/` | 13 assembled OBJ+MTL + renders | Not converted to rigged GLB; not in the engine | WIRE (OBJ→GLB + rig) |
| Arcade | VM arcade | VPW2 Complete English LIVE + playable (card `vpw2-english-complete`, first of 4 VPW2 cards) | — | — (done; arcade-playable ≠ Bannon-wired) |

**VPW2 verdict:** the catalog is now on web-upgrade (#165 merged) and the move map is complete (973 moves). The gap is now purely clip conversion + model conversion (OBJ→GLB).

## 9. Virtual Pro Wrestling 64 (N64, 1997)

| Item | Source / location | Has now | Missing | Needs |
|---|---|---|---|---|
| 12 assembled wrestlers (OBJ+MTL) | `~/workspace/vpw2-hidden25-renders/vpw64/` | 12 wrestlers (Onita, Shinzaki, Tenzan, Tenryu, Brody, Yamazaki, Chono, Hashimoto, Maeda, Hayabusa, Mil Mascaras, Sasuke — in VPW64 but NOT VPW2) + 539 parsed models + roster JSON + textures + renders | Zero repo presence (0 PRs in either repo, verified Nov 20; no change Nov 21) | WIRE (first PR: land the 12 + tools; OBJ→GLB + rig) |
| Movesets + anims decoded | `bannon-tier0-moves/aki-n64-five/` (`vpw64-anims.json`, `vpw64-movesets-params.json`, `vpw64-twinmap.json`) | Decoded | Not in the engine | WIRE |
| AKI N64 family conversion (in flight) | `~/workspace/preview-clips/aki-n64/` | **NEW Nov 21**: VPW64 bank + clips + `vpw64-map.json` + 10 proof previews | Full-batch conversion + engine wiring not done | WIRE (let the lane finish; then land) |
| Arcade card | — | None | Not in the arcade either | WIRE (add a card when a ROM is staged) |

**VPW64 verdict:** still the easiest new win in the program — the most complete raw material relative to its size, zero repo presence. The preview-clips lane is converting its moves now; the models still need their first PR.

## 10. King of Colosseum II (PS2, 2004) — the MVS decoder gap is CLOSED

| Item | Source / location | Has now | Missing | Needs |
|---|---|---|---|---|
| **MVS motion decoder** | `~/workspace/preview-clips/export/koc2_to_bannon_v12.py` + `koc2_to_bannon_v12w.py` (wrapper — v12.py alone DROPS the root channel) | **CRACKED Nov 21 (our own RE, not a public doc)**: 16-byte header, root track, 53 joint tracks, 11-bit angles; v1.2 drives 28 joints (wrists, hands, ankles, toes, fingers) with per-rig RESTs; German Suplex (move 3491, motions 7641–7646, 161 frames) converted + rendered on real models, all pop-fix gates pass | Batch conversion of all motions not done; the chain-prep is German-specific (generalize for other slot counts); per-segment spine REST is a refinement owed | WIRE (batch-convert via the preview-clips lane; generalize chain prep) |
| KoC2 move map (preview-clips) | `~/workspace/preview-clips/maps/koc2-map.json` | **NEW Nov 21**: all 2,933 KoC2 moves → P1/P2 MVS lists + phases; 2,929 mapped; 4 have no motions in MoveBase (honest gaps); 28 placeholder-flagged (2 fully generic — do NOT ship as previews) | Conversion + engine wiring | WIRE |
| 155 rigged KoC2 GLBs | Creator app `models/koc2/` (Part B, done ~16:31 Nov 21) | 155 GLBs live in the creator app; MODEL line fixed; preview swap proven | Gray (untextured) until the Part A batch lands; NOT in the Bannon engine as fighters | WIRE (deploy textured GLBs; engine fighter wiring is a separate job) |
| Face textures | `~/workspace/creator-koc2-renders/` (Part A) | **SOLVED + VALIDATED Nov 21**: texture file = 5136 + face_id (Liger 5516, Muta 5303, Mutoh 5233, Nakamura 5315 all proven); pic 0 = face, pic 1 = hair, pic 2 = eye/mouth (shared), pic 3 = sunglasses (shared); all 155 face texture files downloaded + decoded | Batch render running (~55 min from ~21:47); deploy + eye-check owed | WIRE (finish batch; deploy; verify live) |
| Body textures | `~/workspace/koc2-bodytex-map/` (child lane, done ~21:54) | **CRACKED Nov 21**: `file = base[slot] + count[slot] * part_id + sub`, ELF-verified (base table 0x32FC08, count table 0x32FC58); 16 files/wrestler; content-verified on Nakamura, Liger + 20 more parts | 2 flagged ambiguities (within-group L/R order; upper-arm vs forearm) — check on the first color render; second batch pass with body textures owed | WIRE (second render pass; resolve the 2 ambiguities on the render) |
| 955 KoC2 moves (catalog) | PR #165 | **MERGED via #220** (catalog entries, gap-marked) | No clips — conversion is the preview-clips lane's job | WIRE (convert via the v1.2 converter) |
| KoC2 teardown (49,269 files) | western-heart PR #1770 `muse/koc2` | 354 changed files on the branch (title says 49,214 — the gap is unreconciled) | Still open on WH (presumed); the 354-vs-49,214 gap unreconciled | WIRE (merge WH #1770; reconcile the file count) |
| Translation (4,018/4,021 strings) + English/Hybrid ISOs | VM `/home/ubuntu/koc2-english/` | English + Hybrid ISOs live, boot-verified in PCSX2 in both modes | Arcade card status `desktop` (PCSX2 guide, not browser-playable) | — (arcade-side; not Bannon-engine work) |
| 344 "undecodable" canon names | PR #232 roster gap list | The decoder EXISTS now — the "undecodable" label is STALE | Batch model conversion + wiring for the 344 | WIRE (batch-convert the 155+ models; wire as fighters) |
| Other 108 KoC2 wrestlers | — | 44 in PR #165 + 155 in the creator manifest | Variant movesets + wrestlers beyond the manifest | WIRE |

**KoC2 verdict:** the single biggest Nov 21 turnaround outside the merge wave — the "no decoder" blocker that defined this game on Nov 20 is gone, the texture maps are cracked, and 155 models are built. What remains is batch conversion + engine wiring (not creator previews). The 481's "344 undecodable" is now a conversion backlog, not a research blocker.

## 11. Toukon Retsuden / Fighting Spirit Legends (PS1, 1995)

| Item | Source / location | Has now | Missing | Needs |
|---|---|---|---|---|
| Game files | — | **NONE — the VM copy is GONE** (see flag above); local `~/workspace/toukon-english/` is tools + docs only (5.8 MB, `data/` empty) | The full-English v6 CHD (372 MB), the hybrid CUE/BIN, everything | PULL (re-download: TR1 JP zip 456,447,924 B, SHA-1 `a63d2bf8…` + PMPW CHD 150,380,461 B, SHA-1 `bb9639d0…`, both archive.org, free — per the feasibility survey) |
| ACTP animation format | `~/workspace/toukon-english/WORKLOG.md` | Container IDENTIFIED (`PAC_ACT`, magic `ACTP`, animation names `OKIA8`, `OKIUT`, `AO_DOWN`) — not decoded | Record layout, keyframe encoding, time base, channel→bone map, YMD skeleton format — no skeleton doc, no motion decode, no extraction tool | BUILD (fresh RE from scratch; GitHub search Nov 21 found zero tools/docs for any Toukon game) |
| Move data | `~/workspace/toukon-english/docs/faq-wbaker.txt` | 595 move-entry lines (15 wrestler sections) + roster (12 + 4 hidden) | Hidden "rush" moves not in the FAQ (unknown count) | — (data in hand) |
| DPAC container | `~/workspace/toukon-english/tools/dpac.py` | Parsed (layout verified, rebuild proven) | — | — (done) |
| Arcade status | VM arcade `games.json` | Was flipped to `playable` (provisional, VM-only, untested) on Nov 20 | The CHD it pointed at is gone — the card's current state is unverified and the flip is moot | WIRE (re-download, re-test in browser, then commit the flip) |
| Repo | western-heart PR #1783 `muse/toukon-english` | 35 files (partial patch tools + docs, lane 1) | Still open on WH (presumed) | WIRE (merge WH #1783) |
| Bannon engine | — | 0 content (1 text mention in a comment) | All moves/models/data | BUILD (after the ACTP RE) |

**Toukon verdict:** went BACKWARDS on Nov 21 (files lost). The largest fresh-RE item in the survey after BYW `.rtt`.

## 12. Fire Pro Wrestling (World, PC / series)

| Item | Source / location | Has now | Missing | Needs |
|---|---|---|---|---|
| Full game (v2.15.2) | `alt-sources/firepro/` on branch `muse/alt-sources` (PR #274, open) | **NEW 2026-11-21**: 5,063,884,219 B / 7,808 items, verified + pushed (5 batches) — was VM-only on Nov 20 | Not merged (#274 open) | WIRE (merge #274) |
| 1,792-file C# decompile | `~/workspace/wrestling-full-pull/other-games/notes/gre-firepro/` (indexes only) | INDEX-data.csv (2,886 rows) + INDEX-decompiled.csv (1,793 rows) + PULL.md (ilspycmd 8.2, app 564230, pulled 2026-10-23) | The decompile itself is STILL location-unknown (not found locally Nov 20; no change Nov 21) | PULL (locate or redo the decompile — now redoable from the #274 game files) |
| Repo | western-heart `teardown/firepro/` | README.md only (1,922 B) | No game content in any repo | WIRE (land the decompile + indexes) |
| Bannon engine | — | 0 content (1 benchmark comment) | All moves/AI/data — Fire Pro is 2D, so per Mars's rule it contributes data/movesets/logic/params, NOT sprites; **do NOT fake 3D clips** (standing rule) | WIRE (decide what Fire Pro contributes — its CPU AI / match logic / edit-mode / move-craft design is the obvious value — then wire the chosen systems) |
| W1 Fire Pro decompile path fixes | PR #114 (per Nov 20 audit; doc fixes only) | Open (per Nov 20; not in the Nov 21 coordinator records — state unverified) | — | WIRE (verify PR state) |

**Fire Pro verdict:** the game is now in-repo via #274, which unblocks re-doing the lost decompile. The value is its AI/logic design, not art.

## 13. Wrestling Empire + MDickie Blitz3D source

| Item | Source / location | Has now | Missing | Needs |
|---|---|---|---|---|
| WE v1.8.0 decompile | `~/workspace/godwithin-we-devilwithin/sources/we-decompile/` + game-reverse-engineering `teardown/wrestling-empire/` | 86 `.cs`, 212,870 lines, v1.8.0 proven; 43 obfuscated classes identified | 2-file count discrepancy (86 local vs 88 in GRE) unreconciled | — (minor) |
| WE v1.8.0 + Devil Within brick | PR #199 `muse/godwithin-we-dw-v2` | **MERGED via #220**: WE v1.8.0 100% + Devil Within 100% (brick v1.1.0) — supersedes #186 (do not merge #186) | In-game verification owed (PR #186's own body said "no live-game verification yet"; #199's status on that point is unverified) | WIRE (live-play verification; the `nearestNPC` fix rides in #199 — engine lane verifies) |
| WE systems (LIFE/UNIVERSE/LEGACY/GODWITHIN/WORLD) | `BANNON_v150.html` on web-upgrade | Live in the engine (verified Nov 20) | — | — (done) |
| WE game files | `alt-sources/wrestling-empire/` on branch `muse/alt-sources` (PR #274, open) | **NEW 2026-11-21**: 428,845,853 B / 319 items, verified + pushed | Not merged (#274 open); no WE game assets (models/textures/audio) have ever been pulled into Bannon | WIRE (merge #274; pull WE assets if wanted) |
| WE match engine (native + UE) | PR #140 `muse/w3b-we-match-engine` (vs `muse/w3-mdickie-ue`) | 17 files on the branch (`bannon_we_match.h`, `bannon_we_promo.h`, `assets/data/we/moves.json`, docs) | Still open (stacked base); native + UE only, not the web game | WIRE (retarget to web-upgrade after #220, per coordinator note) |
| W3 Atlas + CPU logic | PR #119 (vs main) | 18 files on the branch (native C++ only) | PR state **UNVERIFIED** (see flag above) | WIRE (verify PR state) |
| W3 UE wiring | PR #120 `muse/w3-mdickie-ue` (vs `muse/w3-mdickie`) | 26 files on the branch (UE only) | Still open (stacked base) | WIRE (retarget) |
| UI theme `we` + menu layout `we` | PRs #181/#182 | **MERGED via #220** | — | — (done) |
| God Within saves (Bethesda-order) | PR #192 `muse/godwithin-saves` | **MERGED via #220**: per-character multi-slot saves + per-person storylines | Whether the save system follows the Bethesda approach Mars ordered (~21:03 Nov 20) vs MDickie-derived is UNVERIFIED — engine lane verifies | WIRE (verify the approach; if MDickie-only, the Bethesda-save build is still owed — see §19) |
| 28-game Blitz3D source (436 `.bb`, ~614K lines) | `~/workspace/godwithin-sources/sources/mdickie/extracted/games/` | In hand (28 dirs; wm2008ce 29 files; original RARs kept) | **0 `.bb` files in any repo** (old policy — predates Mars's 2026-11-20 ~13:30 rule change allowing raw files in-repo split ≤100MB; nobody has landed them under the new rule) | WIRE (land the `.bb` under the current repo-in-pieces rule — decision owed) |
| ASTs / distillation | Bannon `tools/bbparse/` | 16 ASTs (wm2008ce only) + 191-move catalog + `surrounding_systems.json` | The other 27 games have NO ASTs (studied only — inventory + file counts) | BUILD (distill the other 27, esp. Remix 2011 — the most refined Blitz3D version — and Hard Time) |
| Hard Time (2007) systems | `.../hardtime/` (18 `.bb`, 798,182 B) | Crime/missions/schedule source in hand | 0% wired (only HT3 world assets + unmerged theme/layout existed Nov 20; theme/layout now merged via #181/#182) | WIRE (wire the 2007 prison systems — crime, missions, schedule-driven NPC life) |
| Hard Time III | Bannon repo catalog + 137 `ht3/` GLBs | Catalog + world GLBs wired as God Within roam locations | HT3 source never released (Unity extraction only) | — (source unavailable) |

**Wrestling Empire / MDickie verdict:** the v1.8.0 + DW brick and the WE theme/layout are now on web-upgrade. The remaining work is the native/UE match-engine PRs (stacked), the main-targeting #119 (unverified), and the 27 undistilled Blitz3D games.

## 14. Tekken 5 / Devil Within

| Item | Source / location | Has now | Missing | Needs |
|---|---|---|---|---|
| Tekken 5 ISO (USA, SLUS-21059) | — | **STILL NO ISO** — Mars's own disc was asked for and is still unanswered (Nov 20 → Nov 21, no change) | The single hard blocker for all real DW models + motions | PULL (Mars's disc/ISO — his call, still owed) |
| Pantera's DW moveset | `assets/moves/moveset_sources.json` | 54 moves, 54 baked clips, 100% clip coverage — animates in the engine | Yukihyō has no DW moveset | WIRE (extend the DW moveset beyond Pantera) |
| Devil Within MODE (gauntlet/gauge/mobs) | PR #199 (merged via #220) | DW data + brick on web-upgrade (26,511 B `devilwithin.json`: moves+damage, stages+bosses, 30 mobs, rank tables, 40 Evil Symbols; gauntlet/gauge in the brick) | Data + Bannon-body stand-ins only (real DW models need the ISO); the 1.5x daemon damage is a flag, not patched into the hit path | WIRE (patch `BANNON_DAEMON_DMG_MULT` into the hit path; real models need the ISO) |
| `gym_*` motion converter | — | None — no public converter exists | All DW motions undecodable without it | BUILD (build-lane work, no public tool exists) |
| Recomp + tools | `~/workspace/godwithin-we-devilwithin/sources/` | MrPrinceYL recomp (113 files) + co-op mod (123 files) + Tekken5_Tools (21 files: NUDP model tools, asset rip/inject) | Recomp repos have no licence (reference only); `LutWatch/pine_c.dll` (152 KB) not fetched | — (reference only; the ISO is the blocker, not the tools) |

**Tekken 5 verdict:** unchanged except the DW mode data/brick landing via #199. The ISO is still the whole ballgame.

## 15. Tekken 7

| Item | Source / location | Has now | Missing | Needs |
|---|---|---|---|---|
| Teardown | game-reverse-engineering `teardown/tekken7-steam/` | 9,550 files (lower bound): **216 GLB skeletal meshes** (207–233 joints — the richest rig in the program), 1,138 textures, 621 tkdata files (full movesets for every character incl. DLC), 103 motbin JSONs | 15 meshes failed in UModel; `pakchunk1_P` (18.2 GB, patches/DLC) extraction was in progress 2026-10-28 — status NOT re-verified | PULL (verify/finish `pakchunk1_P`; re-run the 15 failed meshes) |
| King movesets (Pantera + Yukihyō) | `moveset_sources.json` | 166 moves each, 96 distinct baked clips, 100% coverage — animates | Movesets beyond King (all characters' motbin JSONs exist in GRE) | WIRE (convert + wire the other characters' movesets) |
| T7 GLB models | GRE only | 216 in GRE, **0 in the Bannon repo**, 0 wired as fighter models | The entire model set | WIRE (land the GLBs in Bannon; wire as fighter models — the 207–233-joint rig is the "most bones" preferred rig and is unused) |
| Stages / collision / camera | tkdata/motbin in GRE | In hand as data | Still pending per the GRE README | WIRE |
| UI theme `tekken7` + layout | PRs #181/#182 | **MERGED via #220** | — | — (done) |

**Tekken 7 verdict:** the biggest ready-to-wire model set in the Tekken family — 216 rigged GLBs sitting in GRE, zero in Bannon. Moves animate; models don't exist in the game.

## 16. Tekken 8 — the UE5 pipeline NOW EXISTS

| Item | Source / location | Has now | Missing | Needs |
|---|---|---|---|---|
| **UE5 `.pak`→GLB pipeline** | `~/workspace/bannon-tekken-convert/tools/` + `TEKKEN_PIPELINE.md` (landed in PR #219) | **PROVEN Nov 21**: 7z → retoc (confirm) → ZenTools ExtractPackages (Zen→legacy `.uasset`/`.uexp`) → `fix_classes.py` (repair blank class imports) → CUE4Parse.CLI (GLB + PNG textures) → Blender (bind + assemble). Tools: ZenTools 1.06UE5.1-5.2, CUE4Parse.CLI 0.2.0, Mappings.usmap, Wine 9.0, Oodle + zlib-ng DLLs | Texture binding is manual in Blender (material parents are game assets, so CUE4Parse can't resolve texture params); `_OBD` detail maps skipped in v1 | — (pipeline done; the manual bind step is the known rough edge) |
| Trap Shinobi ninja form | PR #219 `muse/trap-shinobi-tekken8` | **MERGED** (merge commit `9ff50e95`): `trap_shinobi.glb` (73,825,892 B) + README + pipeline doc + renders | Jaleel White civilian form still needs a model (Trap Shinobi's other form) | PULL (civilian-form source) / WIRE |
| Ninja For Everyone (ESNOL) | `~/workspace/tekken-mods/` | 25 KB zip, 63 files — **CONFIRMED dead end**: 339-byte redirectors, no mesh (Raven's ninja mesh lives in the base T8 game files, NOT in hand) | Base T8 game files | PULL (base T8 files — only route to the Raven ninja mesh) |
| T3 Yoshimitsu (fertexhid) | `~/workspace/tekken-mods/` | 147 MB RAR — extracted + converted (the Trap Shinobi source) | — | — (done) |
| T8 moveset rows | `moveset_sources.json` | Pantera 9 moves + Yukihyō 73 moves, **data-only, 0 clips** (`clip: null`, `clip_status: "t8-data-only"`) | All clips | WIRE (convert T8 motions to clips — needs the T8 motion path; no T8 skeleton exists in `tools/tekken/skeletons/`) |
| T8 skeleton + converter | `tools/tekken/` | Only t3/t7/t5_dw skeletons; converter handles T3/T7/T5DW packs only | T8 skeleton + converter support | BUILD |

**Tekken 8 verdict:** the Nov 20 "no UE5 pipeline exists anywhere" blocker is GONE — proven end-to-end and landed. Remaining: the base game files (for the Raven mesh), T8 motion clips, and the civilian form.

## 17. Urban Reign (+ Redux)

| Item | Source / location | Has now | Missing | Needs |
|---|---|---|---|---|
| Teardown | western-heart `teardown/urban-reign/` (3,981 files, 1.49 GB) | 72 textured GLBs, 3 `.gyu` banks (342 normal + 373 30frame + 114 weapon clips), 484 named moves, 7 decoded stages, 31 pmot banks, full toolchain | — | — (done) |
| Staged data in Bannon | `assets/moves/urban-reign/` (commit `e1f55d52`, 2026-11-19) | Anim-banks, brutal-fist, docs, models, motion-names, stages, textured-models, tools + `urban-reign-named-moves.json` + converter | `ur_bone_map.json`, `ur_reference_skeleton.json`, `verify_ur.py`, `URBAN_REIGN_WIRING.md` still 404 on web-upgrade (Nov 20; unverified now) | WIRE (land the 4 missing files) |
| **Clip conversion (IN FLIGHT)** | `~/workspace/preview-clips/urban-reign/` | **NEW Nov 21**: 829 general-bank clips converted to Bannon clip JSONs (`clips/`: 373× 30frame + 342× normal + 114× weapon, with manifests) + `ur_to_bannon.py` + bind files (`bind_jts.npy`, `bind_pos.npy`, `bind_wts.npy`) + 5 preview JSONs + shots (golemnage, dwngnuke, lreversk, nc01_lp, senpukyaku) | Engine wiring (move_clip_map entries, loader); per-fighter assignment of the 829 clips; ground-move root-rotation fix (no root-rotation track in `.gyu`); frame-map chirality validation vs footage; 5 P1 live PCSX2 captures | WIRE (let the lane finish; then land clips + loader in the engine) |
| Bone map (the Nov 20 blocker) | `tools/moves/ur_bank_to_bannon.py` | The preview-clips UR lane is converting with bind files in hand — the bone-map gap appears to be closing in that lane (its `ur_move_map.json` + bind data exist); whether a canonical `ur_bone_map.json` now exists is unverified from the listing alone | Canonical bone map file (if the lane hasn't produced one) | WIRE (confirm the lane's bone map; land it) |
| Tier 0 push | Branch `muse/tier0-aki-n64-five-urban-reign` | Branch did NOT exist Nov 20 (API 404); blocked on Mars's go-ahead | Branch state unverified Nov 21 (the AKI N64 five + UR content is now moving through preview-clips instead) | WIRE (the preview-clips lane is the live path; the Tier 0 branch may be superseded — coordinator to confirm) |
| Mars's decisions D3 (subset) + D5 (naming) | — | Still owed (which of the 1,151 moves go in; verbatim vs Bannon-rename) | Both decisions | — (Mars's call) |
| Redux | Teardown `docs/ + redux/ + rigging-reference/` (18 files) | Reports + extraction tools only | No separate Redux game files anywhere | PULL (Mod Manager + Editor route only, with an owned USA ISO — do NOT download the 2.67 GB all-in-one Drive package) |
| Stages | 7 decoded stage PPKs in the teardown | Decoded (Nov 20 audit) / "not decoded" per the expanded-moves inventory — **conflicting records, unverified** | Stage geometry wiring either way | WIRE (reconcile the two records; wire stages) |
| 5 P1 records (jump kicks, double air kick) | — | No source bank in the shipped disc | Only a live emulator capture can source them | PULL (live PCSX2 capture) |

**Urban Reign verdict:** the deepest decoded data in the program is finally converting — 829 clips as Bannon JSONs in the preview-clips lane. Engine wiring + Mars's D3/D5 calls are the remaining steps.

## 18. Def Jam (Vendetta / Fight for NY / The Takeover / Icon)

| Item | Source / location | Has now | Missing | Needs |
|---|---|---|---|---|
| FFNY PS2 motion files | `~/workspace/wrestling-full-pull/other-games/def-jam/motion/` | 306 `.orl` + 143 `.mnl` + **1 of 306 `.ord`** (`base00.ord`, 2,197,856 B); `waza_names.txt` (676 lines — exactly matches the 676-named-moves claim); disc index (759 entries, 70,363,258 B) | **305 of 306 `.ord` files** — the bulk animation payload lives in `.ord` (blazin 7–32 KB each; wres 300–755 KB each); `.orl` files are ~340 B structure + selectors only. `MAIN_ALL.DAT` / `ANIMTAGS.DAT` / `CAMERA.XML` are index-only, not on disk | PULL (re-extract the `.ord` files from the FFNY PS2 ISO `SLUS_210.04`, Archive.org, 4,694,573,056 B, with the existing `bigf_extract.py`/`iso_tree.py` — same source as the 2026-10-13 extraction) |
| FFNY animation-format docs | `~/workspace/expanded-moves-pull/sources/defjam/ffny-recomp-vyanhursky/` | 28 files (~444 KB): bank records, quaternion/scalar/vector codecs (oracle-verified), curve docs, Blazin registration (164 entries), disc layout — the deepest animation-format RE in the survey | The parser code (`setup/fighter_animation.py`) is NOT in the pulled files; the full repo (78 MB) was never cloned (disk quota); **verified false Nov 21**: no def-jam files exist on the VM | PULL (clone `vyanhursky/DefJamFFNY-recomp`, MIT, 78 MB — to the VM) |
| FFNY EAGL serialization + bone map | `EAGL-FORMAT-SPEC.md` (758 lines) | ~94–95 bone shared CAW skeleton documented; `11 07` tag structure tokenized (PoC Nov 21) | PS2 SHPS serialization semantics undocumented locally (the vyanhursky docs decode post-relocation Xbox records, not the PS2 serialized form); the block→bone map is undecoded (spec §342–349) — without it, decoded curves can't be assigned to joints | BUILD (decode the EAGL serialization tags + channel→bone map against the 94-bone palette, using the cloned parser as reference) |
| FFNY Blazin' moves | `sources/defjam/blazin-moves.md` + `motion/blazin/` | 82 moves × 2 roles = 164 banks on disk (A/B pairing confirmed); 68 named Blazin' entries | 0 convertible today (blocked on `.ord` + serialization + bone map) | PULL + BUILD (the three steps above) |
| Vendetta | `sources/defjam/vendetta-recomp-jcsix694/` (7 files, ~152 KB) | Docs only (README, CHANGELOG, LICENSE GPL-3.0, 3 tools scripts, `standard/mod.json`) | **NO game files anywhere**; the mod kit + Blender plugin were NOT pulled (61 MB clone failed on disk quota) | PULL (PS2 ISO SLUS-20639 or GC ISO; clone `jcsix694/def-jam-vendetta-recomp`, 61 MB, for the mod kit + Blender plugin) |
| Vendetta moves | GameFAQs Witedawg movelist (51 KB) + Blazin' table | 1,500+ moves claimed; 82 Blazin' transcribed; 44 characters (manual) | 0 convertible (no files) | PULL (above) |
| The Takeover (PSP) | — | 67 Blazin' (same list as FFNY minus Suspect); MODZARF Spanish text-patch tool (proves PSP file access) | **NO game files**; FFNY-format carryover assumed, unverified | PULL (PSP ISO; verify the format carries over) |
| Def Jam Icon (EA Chicago, NOT AKI) | — | Barely-started recomp (PercAngle312/Icon-Recomp, 0 stars, playtest stage, no licence) | Everything | — (lowest priority; watch the recomp) |
| GORILLA Def Jam Finishers Pack (2K26) | Patreon, paid | NOT pulled (no paid spending allowed) | — | — (proof only: Def Jam anim → 2K conversion works, "frame for frame") |
| Six-sided ring (THE FACE CLUB SIX SIDES) | jcsix694 recomp `standard/arenas/` | Documented in the recomp | Not pulled (recomp not cloned) | PULL (clone the recomp — a named Bannon target) |

**Def Jam verdict:** FFNY is one re-extraction + one clone away from convertible (the codecs are documented well enough to author new animations). Vendetta/Takeover have no files at all.

## 19. Skyrim / Fallout (Bethesda saves)

| Item | Source / location | Has now | Missing | Needs |
|---|---|---|---|---|
| Tooling + docs | `~/workspace/godwithin-sources/sources/bethesda/` (43 MB, 672 files) | xEdit shallow clone (record defs Skyrim/Oblivion/Morrowind/FO3/FNV/FO4/FO76/Starfield + BSA/NIF code, MPL 2.0); 13 UESP docs via Wayback (PACK schedules, QUST quests, DIAL/INFO dialogue, CELL/WRLD layout, NPC_ actors, ESP/BSA/strings formats); nif.xml (GPL-3.0); BAE extractor (no licence — reference only); fo4docs BA2 spec | Papyrus scripting reference NOT pulled (flagged follow-up) | PULL (Papyrus reference) |
| Game files | — | **NO Skyrim or Fallout install anywhere** (VM disk) | Skyrim SE is owned on Steam (77.4 hrs, #3 by playtime); Fallout 3 GOTY owned (8 min); Fallout Shelter owned | PULL (DepotDownloader pull on the Oracle VM when disk allows — Skyrim SE first) |
| Bethesda-save/schedule/quest brick | — | 0 engine hits for bethesda/skyrim/fallout (Nov 20); God Within exists but is MDickie/Wrestling-Empire-based | Mars's 2026-11-20 ~21:03 order (per-person God Within storylines/progression/saves using the Bethesda save approach) — PR #192 (God Within saves) merged via #220, but whether it follows the Bethesda approach is UNVERIFIED | WIRE (verify #192's approach; if MDickie-only, build the Bethesda-save/schedule/quest brick: PACK-style schedules, QUST quest stages, per-person saves) |
| Repo | — | 0 PRs mention bethesda/skyrim/fallout in Bannon (Nov 20; unchanged Nov 21) | Nothing from `godwithin-sources/` has been pushed | WIRE (land the tooling/docs) |

**Bethesda verdict:** still 0% wired. The only movement is PR #192 (saves) merging — its approach needs verification before anyone claims the Bethesda order is done.

## 20. GTA V (+ GTA VI)

| Item | Source / location | Has now | Missing | Needs |
|---|---|---|---|---|
| **`.ydd`→GLB pipeline** | `~/workspace/bannon-gta-convert/convert_ydd_glb.py` + `tools/gta/` (PR #239) | **PROVEN Nov 21**: fivefury 0.5.1 → pygltflib GLB with skin; Z-up → Y-up; DDS → PNG embedded; tolerant `.ydd` load; stub-texture skip (≤8px); embedded-texture merge | — | — (done) |
| Ronye (Kanye West) | PR #239 `muse/gta-ronye-krayz` (open) | Converted + rendered + look-checked 5/5 PASS; GLB 30,956,248 B, 215,216 verts, 98 joints, 1.838 m; wired as canon main attire (defaults +1, library +1, 0 existing rows changed) | **PR OPEN, conflicted** (in the merge queue); in-game fight verification owed | WIRE (merge #239; in-game verification) |
| Kray-Z (Jay-Z) head + teef | PR #239 (parts only) | Head (1,271,316 B, 7 bones) + teef (459,488 B, 32 facial bones), rendered + look-checked 2/2 PASS | Head ships diffuse-only (the mod's embedded normal is a 4×4 stub) | — (parts done) |
| Kray-Z full body (graft) | `~/workspace/bannon-jayz-graft/kray_z_default.glb` | **GRAFT COMPLETE Nov 21**: Jay-Z head + teef grafted onto the Titus O'Neil suit body ("The Mogul"); 4,057,396 B, 7 meshes, 199 joints, 1.96 m; gates 10/10 PASS; renders 4/4 PASS; skin tone matched (body median 98,65,50 vs head 99,65,49); neck poke-through fixed (v8: 30/30 raycast hits on the jacket) | **NO BRANCH, NO PR** — landing STOPPED by an execution-risk flag (~18:20 Nov 21); staged work only; in-game fight verification owed after landing | WIRE (land from the workdir per `HANDOFF.md` §4 — branch `muse/gta-jayz-graft` vs web-upgrade; then in-game verification) |
| Remaining GTA peds (7) | gta5-mods (browser-only) | Download IDs known for MIB, Travis, Ryu | **NOT downloaded** (browser-only, approval cards timed out 3×): Will Smith ×5 (MIB /download/22580, Mike Lowrey, 01), Trump Pack, Musk pack, Travis Scott re-download (/download/117250), Ryu Hayabusa | PULL (healthy browser session or Mars's approval to retry) |
| Kanye voice clips (45 mp3s) | `extracted/kanye/KanyeWest/` | In hand | Deliberately NOT landed in the repo | — (by design) |
| GTA V game install | — | None anywhere | No install (peds only) | — (not needed for peds) |
| GTA VI / Kodak Black | — | Nothing (console-only, no PC version, no extraction tools) | Kodak's model must come from elsewhere (hunt-first queue, PR #183 — merged via #220) | PULL (elsewhere — GTA VI route is blocked by platform, not effort) |

**GTA verdict:** the pipeline went from "unproven, no Blender, no Sollumz" to two converted characters in one day. Remaining: merge #239, land the Jay-Z graft, retry the 7 ped downloads.

## 21. Yakuza 0 (+ Kiwami) — the biggest ready-to-wire asset

| Item | Source / location | Has now | Missing | Needs |
|---|---|---|---|---|
| Full teardown | game-reverse-engineering `teardown/yakuza-0/` (main, landed) | **24,106 unpacked files / ~846 MB**: Batch 1 (10 PARs → 11,629 files / 176 MB; 7,902 `.gmt` files verified `GSGT` magic) + Batch 2 (`hact.par` 416,931,840 B → 12,477 files / 670 MB); battle params, Kiryu + Majima style movesets/animations (GMT), behaviour/action-set tables, **heat-action trigger/condition tables** (`hact.chp`, `hactpre.chh`); hashes verified | **0% wired — UNCHANGED Nov 21**: 0 engine hits, 0 Bannon PRs mention yakuza, nothing has crossed into the Bannon repo | WIRE (GMT animation conversion; heat-action tables → Spirit Actions; Kiryu/Majima style movesets → Bannon style switching) |
| Yakuza Kiwami teardown | game-reverse-engineering `teardown/yakuza-kiwami/` | Extracted battle/motion/hact, 1,491 per-scene HAct PARs | 0% wired | WIRE (same pass as Yakuza 0) |
| Yakuza Kiwami 2 | — | Nothing (only Yakuza 0 + Kiwami 1 have teardowns) | Entire game | PULL (later; Kiwami 2 is owned, 19 min) |

**Yakuza verdict:** UNCHANGED and still the group's biggest ready-to-wire asset — 24k files in hand, zero wiring work, zero Bannon PRs. Sourcing is DONE; the gap is pure wiring.

## 22. Red Faction: Guerrilla

| Item | Source / location | Has now | Missing | Needs |
|---|---|---|---|---|
| Raw game files | `alt-sources/red-faction-guerrilla/` on branch `muse/alt-sources` (PR #274, open) | **NEW 2026-11-21**: 199,143,003 B / 4,252 items, verified + pushed (1 batch) — was "nothing, 0 files" on Nov 20 | Not merged (#274 open) | WIRE (merge #274) |
| Geo-Mod destruction study | — | Nothing | No study, no docs, no PRs | BUILD (pull the game apart for the Geo-Mod destruction model, then wire arena/ring destruction) |
| Engine | `BANNON_v150.html` | Destructible barricades exist (PHASE C) but are Bannon-original code — no Red Faction data/physics behind them | Real Geo-Mod system | WIRE (after the study) |

**Red Faction verdict:** went from "nothing exists" to raw files in-repo in one day. The study + wiring are still entirely ahead. Lowest priority of the systems picks (the barricade feature covers the visible half).

## 23. Shadow of War (Nemesis system)

| Item | Source / location | Has now | Missing | Needs |
|---|---|---|---|---|
| Game files | — | **None anywhere** (owned on Steam, 6.9 hrs, never pulled; no teardown dir in GRE) | Entire game | PULL (Steam DepotDownloader when disk/VM allows) |
| Nemesis-inspired header | PR #149 `muse/industry-pull` (vs main) | `native/include/bannon_rivalry.h` on the branch (grudge memory, heat law, vendetta at 0.75, rematch stakes) — Bannon-original code INSPIRED BY the Nemesis concept, not SoW files | PR state **UNVERIFIED** (see flag above); native C++ only, unmerged, no web path | WIRE (verify PR state; finish + merge + web-wire the header) |
| Engine rivalry graph | `BANNON_v150.html` | `BANNON_UNIVERSE` promoBattle/turnHeel/turnFace/topFeuds — Wrestling-Empire-derived, not Nemesis-derived; 0 "nemesis" hits | A real Nemesis system (grudge/rivalry tables from SoW, or the finished PR #149 header wired in) | WIRE (decide: pull SoW and study its real tables, OR finish + merge + web-wire #149 — right now it's neither) |

**Shadow of War verdict:** unchanged at 0%. The only movement is negative: the one PR holding Nemesis code is now state-unverified.

## 24. Gang Beasts

| Item | Source / location | Has now | Missing | Needs |
|---|---|---|---|---|
| Full install | `alt-sources/gang-beasts/` on branch `muse/alt-sources` (PR #274, open) | **NEW 2026-11-21**: 1,313,233,938 B / 204 items, verified + pushed (2 batches) — was VM-only on Nov 20 | Not merged (#274 open) | WIRE (merge #274) |
| Decompile | `~/workspace/bannon-verify-and-complete/lanes/study-s4/evidence/decompiled/` (1,436 C# files, 4.0 MB) + GRE `teardown/gang-beasts/` (Il2CppDumper pass 1: `dump.cs` 27 MB, `il2cpp.h` 43 MB, `script.json` 81 MB, 1,429 signature files) | Curated extract + signatures in hand; full trees deleted in cleanup | Full-tree re-decompile if the 4 MB extract proves insufficient | PULL (only if needed) |
| Grip-tension brick (78) | `BANNON_v150.html` | LIVE: Hooke's-law spring grip, stamina-scaled, MANIFESTO-registered | No runtime verification log | WIRE (per-brick runtime verification) |
| Movement research | PR #173 `muse/movement-research` | **MERGED via #220** (`STUDY_GANGBEASTS.md` + KEY_FILES manifest) | — | — (done) |
| Exertion phases (grab/KO vocabulary) | PRs #160–#163 | **MERGED via #220** | Runtime verification owed | WIRE (verify live) |
| S5 physics wire-up | PR #144 `muse/s5-physics-wireup` (vs `muse/m5-physics-seam`) | Carries the S4 GB spec | Still open (stacked base) | WIRE (retarget to web-upgrade after #220) |

**Gang Beasts verdict:** studies + exertion phases merged; install now in-repo via #274. Remaining: #144 + runtime verification.

## 25. Human Fall Flat

| Item | Source / location | Has now | Missing | Needs |
|---|---|---|---|---|
| Full install | `alt-sources/human-fall-flat/` on branch `muse/alt-sources` (PR #274, open) | **NEW 2026-11-21**: 2,280,332,920 B / 45 items, verified + pushed (3 batches) | Not merged (#274 open); **completeness still unverified** — the Nov 19 S5 doc said the download was only 54% partial and numbers were `[HFF-PROVISIONAL]` from a public decomp mirror, NOT re-verified against the sourced build's DLL | WIRE (merge #274; verify completeness against the pushed set; re-verify decomp numbers vs the sourced DLL) |
| Grip-decay brick (92) | `BANNON_v150.html` | LIVE: asymptotic grip decay, MANIFESTO-registered (minor: brick number 92 is ALSO used by a GOAP-AI brick — numbering collision) | No runtime verification log; balance-controller / wobble model lives only in open PRs/docs | WIRE (runtime verification; fix the brick-92 numbering collision) |
| Movement research | PR #173 | **MERGED via #220** (`STUDY_HFF.md` + KEY_FILES manifest) | — | — (done) |
| S5 physics wire-up | PR #144 (vs `muse/m5-physics-seam`) | Carries the S3 HFF spec | Still open (stacked base) | WIRE (retarget) |
| Ownership | Mars's Steam library | **NOT owned** (absent from the 88-game list) | — | — (the install came from elsewhere; no Steam pull available) |

**HFF verdict:** install now in-repo; the 54%-partial question is still open and now answerable from the pushed files.

## 26. Toribash (+ Toribash Next)

| Item | Source / location | Has now | Missing | Needs |
|---|---|---|---|---|
| Toribash install | `alt-sources/toribash/` on branch `muse/alt-sources` (PR #274, open) | **NEW 2026-11-21**: 397,192,975 B / 6,609 items, verified + pushed (1 batch, 0 pieces — all files under 99 MB) | Not merged (#274 open) | WIRE (merge #274) |
| Toribash bricks (71 + 83) | `BANNON_v150.html` | LIVE: kinetic-energy slam injection + joint hardening (pre-impact tension), both MANIFESTO-registered | No runtime verification log; no Toribash assets/moves/models; no study/doc; no PRs | WIRE (runtime verification; study/doc; any moves or joint-model wiring) |
| Toribash Next | — | **NOTHING** — the VM placeholder dir was EMPTY and has now been DELETED (alt-sources sweep: "only an empty .DepotDownloader dir") | Entire pull | PULL (owned on Steam — download on the VM, study, push, wire) |

**Toribash verdict:** the original's files are now in-repo; Next is still a blank (and its placeholder is gone).

## 27. Overgrowth

| Item | Source / location | Has now | Missing | Needs |
|---|---|---|---|---|
| Full install | `alt-sources/overgrowth/` on branch `muse/alt-sources` (PR #274, open) | **NEW 2026-11-21**: 8,148,603,901 B / 83 items, verified + pushed (9 batches) — the largest single alt-source | Not merged (#274 open) | WIRE (merge #274) |
| Bricks (58/70/82/124) | `BANNON_v150.html` | FOUR live bricks (most of any game here): Verlet velocity clamp + self-collision, joint stress deformation, tumble preservation, Node 12 CoM weight transfer — all MANIFESTO-registered; brick 58's code read in full | No runtime verification log; no Overgrowth assets, moves, or models; no study doc; no PRs | WIRE (runtime verification; study doc; any content pull) |

**Overgrowth verdict:** 8.1 GB now in-repo; the four feel bricks were already the group's strongest physics contribution. Content is still untouched.

## 28. Neckbreaker (Steve Masson — unreleased)

| Item | Source / location | Has now | Missing | Needs |
|---|---|---|---|---|
| Game files | — | **NONE EXIST ANYWHERE** (unreleased; Steam app 3083730, release "TBA"; a forum 2026-12-27 date is UNVERIFIED/placeholder) | The game itself | — (nothing to pull until it releases; do NOT contact Masson — Mars owns the relationship; no response as of 2026-10-05) |
| Research evidence | `~/workspace/bannon-verify-and-complete/lanes/study-s1/work/` (261 MB: trailer/spike/Dec frames + crit52 audio chunks) | In hand | — | — (done) |
| Deep-dive + research | `docs/northstars/NECKBREAKER_DEEP_DIVE.md` (on web-upgrade) + PR #180 | **PR #180 MERGED via #220** (`NECKBREAKER_RESEARCH.md` + `sources/neckbreaker/`) | PR #167 (research reports) state **UNVERIFIED** (main-targeting — see flag above) | WIRE (verify #167) |
| Design DNA in engine | `BANNON_v150.html` | Active ragdoll (ACTIVE_RAG), overexertion gate on lifts, strength-vs-exhaustion lift struggle, environment-as-weapon physics — live | The full "recreate Neckbreaker" platinum goal (career/booker/sandbox, creation suite, no-two-grapples-identical) is mostly unbuilt | BUILD (the platinum-goal systems) |
| S5 physics wire-up | PR #144 (vs `muse/m5-physics-seam`) | S1 study (48 findings, 32 wire-up specs) feeds S5 | Still open (stacked base) | WIRE (retarget) |

**Neckbreaker verdict:** research merged; the game doesn't exist to pull. The work is building the platinum-goal systems, not sourcing.

## 29. Ultra Violence Pro Wrestling / UVPW (Gackdaw — cancelled)

| Item | Source / location | Has now | Missing | Needs |
|---|---|---|---|---|
| Game files | — | **NONE EXIST** (cancelled May 8, 2026; no public files anywhere — 30+ sources checked) | — | — (nothing to pull; do NOT contact Gackdaw) |
| Research | `~/workspace/uvpw-reverse-engineering/` (322 files, 1.2 GB) + `UVPW_DESIGN.md` (61 KB, 27 sections, every claim sourced + dated) | In hand | — | — (done) |
| Shot Caller mechanic | `BANNON_v150.html` (~L47338–47510) | **LIVE**: call-the-spot system, 7 spots, call windows, pay/fail ratings, wired to engine events (`trackDamage` hook), ctrl+1..7 — the only game in the brawler group whose signature mechanic actually works in Bannon | No runtime verification of Shot Caller | WIRE (runtime verification) |
| Native laws (ghoul, contraptions, impalement, hazards, downstate) | PR #123 `muse/owner-uvpw-reverse` (vs main) | 9 native law headers + `shotcaller` mod + 3 tests on the branch | Still open (vs main — one of the 3 main PRs that survived); the design exists only as unlanded native headers (1 passing mention in the web file) | WIRE (merge #123; web-wire ghoul/contraptions/hazards/downstate) |
| Research docs | PR #180 | **MERGED via #220** (`UVPW_RESEARCH.md`, `UVPW-FILES-MANIFEST.md`, `UVPW-RESEARCH-INDEX.md`, `sources/uvpw/`) | PR #167 state **UNVERIFIED** (main-targeting) | WIRE (verify #167) |
| Deep-dive | `docs/northstars/ULTRAVIOLENCE_DEEP_DIVE.md` | On web-upgrade | — | — (done) |

**UVPW verdict:** the signature mechanic is live; the rest of the design waits on PR #123 (still open vs main).

## 30. TRAUMA (TRAUMA Pro Wrestling)

| Item | Source / location | Has now | Missing | Needs |
|---|---|---|---|---|
| Full game | `alt-sources/trauma/` on branch `muse/alt-sources` (PR #274, open) | **NEW 2026-11-21**: 1,236,902,807 B / 218 items, verified + pushed (2 batches) — was VM-only raw files on Nov 20 | Not merged (#274 open) | WIRE (merge #274) |
| Study / docs / PRs / bricks | — | **NOTHING** (the 46 "trauma" hits in the engine are the English word, not the game) | Everything downstream of the raw files | BUILD (study first, then push content, then wire) |

**TRAUMA verdict:** files now in-repo; zero downstream work of any kind.

## 31. Casual Pro (Casual Pro Wrestling)

| Item | Source / location | Has now | Missing | Needs |
|---|---|---|---|---|
| Game (acquisition lead) | VM qBittorrent | **NEW Nov 21**: `Casual.Pro.Wrestling.rar` (419,963,635 B) is the ONE torrent staged on the VM (found by the feasibility survey — it had been misread as a 2K24 torrent) | Not downloaded; no game install anywhere; the VM `alt-sources/casual-pro-wrestling` dir holds only 815 KB (manual/docs, contents unverified) | PULL (finish the staged download; verify contents) |
| Study doc | `docs/physics-references/casual-pro-wrestling.md` (15.5 KB) | On web-upgrade (commit `b6abbe1c`) | S2 study lane dir is EMPTY (0 KB) — the S2 source doc cited by S5 is not in hand locally | PULL (recover the S2 source doc) |
| Engine | `BANNON_v150.html` | NOTHING wired — studied only (1 inspiration comment); its wire-up specs live in open PR #144 | Any CPW-specific brick | WIRE (merge #144; build a CPW-specific brick if the study justifies one) |

**Casual Pro verdict:** a download lead appeared (the staged torrent); the game itself is still not in hand.

## 32. The 9 zero-percent brawler/indie games — ALL STILL 0%

No change on any of them Nov 21. None appears in any Nov 21 workdir, PR, or merge record.

| Game | Owned? | In hand | Needs |
|---|---|---|---|
| Party Animals | No | Nothing (no VM dir, no local files, no repo mentions, 0 engine mentions) | PULL (acquire — not owned) → study → wire |
| AEW Fight Forever | No | Nothing (only 2 passing comments in the engine — "WWE+AEW mainstream apex", "WWE/AEW TV" — not content) | PULL (acquire — not owned) → study → wire |
| Action Arcade Wrestling | No | Nothing | PULL (acquire — not owned) → study → wire |
| RetroMania | No | Nothing | PULL (acquire — not owned) → study → wire |
| Wrestle Bounce | No | Nothing | PULL (acquire — not owned) → study → wire |
| TNA iMPACT! (2008) | No | Nothing (0 word-boundary "TNA" matches in the engine) | PULL (acquire — not owned) → study → wire |
| **Drunken Wrestlers 2** | **Yes — 7.5 hrs played** (most-played of the un-pulled indies) | Nothing — VM placeholder dir EMPTY; picked #4 "Pull in full" 2026-11-19, never executed | PULL (Steam download on the VM — the most fixable 0% in the audit; license already owned) |
| **Pro Wrestling X** | **Yes — 55 min** | Nothing — VM placeholder dir EMPTY; picked #5 "Pull in full", never executed | PULL (Steam download on the VM — license already owned) |
| **Toribash Next** | **Yes** | Nothing — VM placeholder dir was EMPTY and has now been DELETED by the alt-sources sweep | PULL (Steam download on the VM — license already owned) |

## 33. Backyard Wrestling 1 + 2 (Paradox)

| Item | Source / location | Has now | Missing | Needs |
|---|---|---|---|---|
| Move DATA | `~/workspace/expanded-moves-pull/sources/backyard-wrestling/faqs/` | BYW1 FAQ (26 KB: 31 wrestlers, 23 styles) + BYW2 strategy guide (147 KB, §4.8 Moves, 25 supermoves) | — | — (done) |
| Models | Models Resource (Henchman800, 2022–2024) | Nearly all BYW1+2 models (.dae/.obj + textures): characters, CAW parts, weapons, map objects, NPCs | Not pulled into Bannon | PULL (pull the Models Resource sets) + WIRE |
| Archive/texture/mesh scripts | ResHax (Henchman800 + AlbinoLeopard) | Identified (GAMEDATA.WAD unpacker, texture extractor, static + skeletal mesh extractors) | **LOGIN-GATED — not downloaded** (no ResHax account created, no login attempted — browser-gated) | PULL (browser-task agent with a ResHax account, or Mars provides one) |
| Animations (`.rtt`) | — | **NOTHING decoded** — no community animation extraction exists | The `.rtt` format + the debug-menu animation player (the oracle: run it, observe which `.rtt` data drives which animation) | BUILD (fresh `.rtt` format work — the largest fresh-RE item in the survey alongside Toukon ACTP; may also apply to X-Men: Next Dimension and Mortal Kombat: Shaolin Monks, same Paradox PS2 engine) |
| Engine | — | 0 content | Everything | BUILD (after the `.rtt` work) |

**BYW verdict:** data + models available; animations are fresh RE. The ResHax login is the first step.

## 34. The rest of the AKI catalogue (from `expanded-moves-pull`)

| Game(s) | Source / location | Has now | Missing | Needs |
|---|---|---|---|---|
| WCW vs. nWo: World Tour (N64) | `bannon-tier0-moves/aki-n64-five/` + `preview-clips/aki-n64/` | Movesets/anims decoded (same PORTABLE format as VPW2); **NEW Nov 21**: bank + clips + `worldtour-map.json` + 10 proof previews in preview-clips | Engine wiring; repo landing | WIRE (let the lane finish; land) |
| WCW/nWo Revenge (N64) | Same | Same; **NEW Nov 21**: bank + clips + `revenge-map.json` + 10 proof previews | Same | WIRE |
| WWF WrestleMania 2000 (N64) | Same | Same; **NEW Nov 21**: bank + clips + `wm2k-map.json` + 10 proof previews | Same; Toxin's moveset draws from Revenge + 2K data (Toxin lane in flight) | WIRE |
| AKI PS1 pair: Virtual Pro-Wrestling (1996) + WCW vs. the World (1997) | FAQs only | Move DATA exists (WCW vs. the World ~1,800–2,400 instances, full per-wrestler lists as FAQs) | **FRESH format work** — no format doc exists; the PS1 format is the N64 format's ancestor, so the Monero N64 doc is the starting hypothesis | BUILD (decode the PS1 format from the English version first — PMPW lesson) |
| Ultimate Muscle (GC 2002) + Galactic Wrestling (PS2 2004) + Muscle Generations (PSP 2006) | `sources/aki/faqs/ultimate-muscle-move-list-supertriforce.txt` (74 KB) | Move DATA (Ultimate Muscle); same-family engine ("streamlined No Mercy engine") | Format verification per game (compare containers against the Monero N64 doc); no game files in hand | PULL (game files server-side) + BUILD (verify format, then extract) |
| Kinnikuman Muscle Grand Prix ×4 (Arcade/PS2 2006–2008) | Korean text patch for MGP2 Tokumori (~3,060 strings, text only) | Text patch proves PS2 file access | **FRESH format work** — different (Virtua-Fighter-style) engine, no format work exists | BUILD (after Tiers 0–2; lower priority) |
| Kurohyō 1 + 2 (PSP 2010/2012) | `mosamadeeb/kurohyo_lib` (MIT) + `kurohyo_elpk_blender` | Format library EXISTS: ELPK containers, `pose` = animations (skeletons + cameras), `mode` = models, `skel` = skeleton hierarchy; README pulled | No extraction run; no game files in hand | PULL (PSP ISOs) + WIRE (extract `pose` clips, convert to Bannon format) |
| Ready 2 Rumble Revolution (Wii 2009) | — | Nothing | **FRESH format work**, lowest priority (boxing only — punches/dodges; value covered better elsewhere) | BUILD (do last, if at all) |
| King of Colosseum 1 (Red + Green, PS2 2002–2003) | — | **NOTHING anywhere** (verified Nov 21: no ISO, no extracts, no tools, no docs) | Both ISOs; the move→MVS linkage; the stance-reference file | PULL (both ISOs from archive.org Japan Redump — free) + BUILD (run the MVS carryover test: `pak.py` + `parse_motion()` on one entry — if it passes, the KoC2 v1.2 converter applies) |
| Def Jam Icon | — | Barely-started recomp | Everything | — (lowest priority; see §18) |
| Fire Pro (GBA) / Animastar GB | — | 2D-only | — | — (data only, do NOT fake clips) |
| WCW Mayhem 2 / WCW 2000 (PS2) | — | CANCELLED, never released; engine recycled into Def Jam Vendetta | — | — (lineage only, not pullable) |
| UFC (Dreamcast 2000) / K-1 series / Toukon Road 1+2 | — | **Verified NOT AKI** (Anchor / Daft / Yuke's) — do not claim | — | — (excluded; Toukon Road belongs to the Yuke's/Toukon family) |

**AKI catalogue verdict:** the N64 five are converting NOW in preview-clips. Everything else is either same-family verification (Ultimate Muscle), a format library waiting for ISOs (Kurohyō), or fresh RE (PS1 pair, MGP, R2R). KoC1 is a cheap carryover test away from convertible.

## 35. Other Steam-library games with teardowns (from the Nov 20 Steam table)

| Game | Source / location | Has now | Missing | Needs |
|---|---|---|---|---|
| Nioh: Complete Edition | game-reverse-engineering `teardown/nioh/` | Chunk 1 + archives 04/16 split (1,803 + 167 + 183 entries), K300 format decoded, raw archives in box-storage releases | Full depot is 79.4 GB; pull is chunk-by-chunk, mostly NOT pulled; 0% wired | PULL (continue the chunk pull) + WIRE |
| Nioh 2 | — | Nothing (only Nioh 1 has a teardown) | Entire game | PULL (later) |
| Dragon's Dogma: Dark Arisen (39.1 hrs) | — | Nothing | Entire game | — (not a named pull target; skip unless Mars names it) |
| L.A. Noire (36.8 hrs) | — | Nothing | Entire game | — (same) |
| Metal Gear Solid V: TPP (24 hrs) + Ground Zeroes | — | Nothing | Entire game | — (same) |
| The Witcher 3 (9.9 hrs) | — | Nothing | Entire game | — (same) |
| Max Payne 3 / Max Payne 2 | — | Nothing | Entire game | — (same) |
| Spore (6.2 hrs) | — | Nothing | Entire game | — (same) |
| Borderlands 3 (85.3 hrs), Yu-Gi-Oh! (69.2 + 3.8 hrs), War Robots, Crossout, RuneScape, Destiny 2, CS2, etc. | — | Nothing | — | — (skip per `STEAM_LIBRARY.md`) |

**Steam verdict:** 1 of 88 wired (Wrestling Empire, partial) on Nov 20. The Nov 21 change is the alt-sources push: Fire Pro, Gang Beasts, HFF, Overgrowth, Toribash, TRAUMA, Red Faction Guerrilla, Wrestling Empire game files, WWE 2K19, WWE 2K22 are all now in-repo on the `muse/alt-sources` branch (PR #274, open). Everything else in the 88 is still NOT STARTED.

---

## Ready-to-wire assets (sourcing DONE, wiring NOT started)

Flagged separately per the brief. These need no new acquisition — only conversion/wiring work.

| # | Asset | Size / scope | Location | What it unlocks | Needs |
|---|---|---|---|---|---|
| 1 | **Yakuza 0 teardown** | 24,106 files / ~846 MB; heat-action tables, Kiryu + Majima styles, GMT animations | GRE `teardown/yakuza-0/` (main) | Heat actions → Spirit Actions; style switching | WIRE (GMT conversion + table wiring) |
| 2 | **KoC2 motions + models** | 2,933 moves mapped; 16,660 MVS entries; 155 rigged GLBs; face + body texture maps cracked | `preview-clips/` + `creator-koc2-renders/` + `koc2-bodytex-map/` | 955 KoC2 moves playable; 155 fighters; the 344 "undecodable" canon names | WIRE (batch-convert via v1.2; wire into the engine, not just creator previews) |
| 3 | **VPW2 moves + models** | 973 moves mapped (650 bank clips); ~100 assembled OBJs; 1,515-move library merged | `preview-clips/maps/` + `creator-vpw2-renders/` + web-upgrade | 560 VPW2 moves playable; ~100 low-poly models upgraded | WIRE (convert clips; OBJ→GLB + rig) |
| 4 | **Urban Reign clips** | 829 clips converted to Bannon JSONs; 72 textured GLBs; 484 named moves | `preview-clips/urban-reign/` + WH teardown | 1,151 UR moves playable; 72 fighters | WIRE (engine loader + move_clip_map; Mars's D3/D5 calls) |
| 5 | **AKI N64 five** | Banks + clips + maps for World Tour / VPW64 / Revenge / WM2000 / No Mercy; 10 proof previews each | `preview-clips/aki-n64/` | The full N64 AKI move catalogue in the engine | WIRE (finish the batch; land) |
| 6 | **Tekken 7 GLBs + movesets** | 216 rigged GLBs (207–233 joints); all-character motbin JSONs; 621 tkdata files | GRE `teardown/tekken7-steam/` | The richest rig in the program as fighter models; every T7 character's moveset | WIRE (land GLBs in Bannon; convert + wire movesets beyond King) |
| 7 | **2K22 + 2K19 raw files** | 5.7 GB / 11,931 items + 2.7 GB / 1,102 items | `muse/alt-sources` branch (PR #274, open) | Stock 2K22/2K19 model + motion extraction from the repo (JBL '04, the 4 `.mdl` models, 2K19 audience data) | WIRE (merge #274; inventory; extract) |
| 8 | **Fire Pro full game** | 5.1 GB / 7,808 items | `muse/alt-sources` branch (PR #274, open) | Re-do the lost 1,792-file decompile; Fire Pro AI/logic design | WIRE (merge #274; re-decompile; study) |
| 9 | **Red Faction Guerrilla files** | 199 MB / 4,252 items | `muse/alt-sources` branch (PR #274, open) | Geo-Mod destruction model for arena/ring destruction | WIRE (merge #274; study Geo-Mod) |
| 10 | **GTA peds (7, download-only)** | Will Smith ×5, Trump, Musk, Travis, Ryu Hayabusa — IDs known | gta5-mods (browser-only) | 7 more real-person characters through the PROVEN `.ydd`→GLB pipeline | PULL (browser download retry — the only step) |
| 11 | **Def Jam FFNY** | 306 `.orl` + 143 `.mnl` on disk; codecs documented (oracle-verified) | `wrestling-full-pull/other-games/def-jam/` + `expanded-moves-pull/sources/defjam/` | 676 named moves + 82 Blazin' (×2 roles) | PULL (`.ord` re-extraction + 78 MB repo clone) + BUILD (serialization + bone map) |
| 12 | **KoC1 ISOs** | Free on archive.org; KoC2 tools plausibly apply | archive.org Japan Redump | ~120+ licensed wrestlers' moves (Red 96 + Green) | PULL (both ISOs) + BUILD (carryover test — cheap) |
| 13 | **Kurohyō 1 + 2** | Format library exists (MIT) | `mosamadeeb/kurohyo_lib` (GitHub) | Brawler strikes/grapples from a Yakuza-style engine | PULL (PSP ISOs) + WIRE (extract `pose` clips) |
| 14 | **Casual Pro Wrestling** | 419 MB RAR staged on the VM | VM qBittorrent | The full game (architectural validation + a CPW-specific brick) | PULL (finish the staged download) |

## In flight RIGHT NOW (do not list as unowned gaps)

- Merge coordinator queue: #259 (NEXT), #239, #262, #265, #269, #274, #264, #266, #268, #273, #275 + conflicted #258/#260/#224/#231/#218/#256. #251 HELD on Mars's Miz ruling.
- Preview-clips lane: EVERY move from EVERY wrestling game talked about — VPW2/KoC2 maps done, AKI N64 five converting, Urban Reign converting (829 clips), expanded survey done (Def Jam/Toukon/KoC1/2K-other).
- KoC2 texture lane: face-color batch rendering (~55 min from ~21:47); body-texture second pass after.
- Jay-Z graft landing (staged, needs the flag cleared or another route).
- Toxin perfection (2nd perfected character) + Locomotive perfection (1st) + showcase match + Sting strike showcase (AnimIT 166-vs-175 joint mapping part of the job).
- Wave 3b characters (PR #275 pushed ~17:15 EST) + wave 3b-characters follow-ups (Animal/Ospreay/Matt/Shane movesets owed).
- NXT hunt wave 3i (Husky Harris, Ryback/Skip, Bray versions, Harper/Brodie Lee, Trevor Lee + Bray '18 converts).
- Crowd face hunt + ring assembly + arena systems + weapons/physics (PR #273) + customization engine (PR #268 + #255 + #257).
- FitGirl remaining: bf100 extract + fg-02 all-3-in-one (gated on the +200GB Oracle expansion); DODI 2K26 download for bf51/52/60/61/80 recovery.

---

## Ranked summary

Ranked by what matters most for the game FEELING like 2K26 + Bannon extras (coordinator's framework: blocks showcase/playability → unlocks whole surfaces → ready-to-wire → Mars-named priorities).

1. **Merge the open wave + alt-sources PRs (#259, #239, #262, #265, #269, #274, #275).** The work is done; the merge queue is the bottleneck. #274 alone lands 27.5 GB across 10 games (2K19, 2K22, Fire Pro, Red Faction, Overgrowth, Gang Beasts, HFF, Toribash, TRAUMA, Wrestling Empire). #251 needs Mars's Miz ruling first.
2. **Verify the vanished main-targeting PRs (#128, #137, #141, #142, #149, #119, #127, #139, #167, #175, #176 + ~22 others) with a live API check.** They held the VPW2 movesets, the 499 No Mercy clips, the 2K19 arenas + IK study, the Nemesis header, and the WE Atlas — and they appear in no Nov 21 record. If they were closed-unmerged in the bulk sweep, that content needs re-landing; if they're still open, they need merging.
3. **Wire Yakuza 0.** 24,106 files, heat-action tables, zero Bannon PRs. The biggest ready-to-wire asset in the program, untouched for a month. GMT conversion + heat actions → Spirit Actions + style switching.
4. **Finish the KoC2 batch (motions + models into the ENGINE).** The decoder, the maps, the 155 GLBs, and both texture maps are done. The remaining work is batch conversion + engine fighter wiring — the 344 "undecodable" canon names are now a conversion backlog, not a research problem.
5. **Land the Jay-Z graft + merge #239 (Ronye).** Both GTA characters are converted and verified; the graft is staged with no branch because of a flag. Land from `~/workspace/bannon-jayz-graft/` per its handoff.
6. **Wire Tekken 7's 216 GLBs.** The richest rig in the program (207–233 joints) sits in GRE with zero in Bannon. Land + wire as fighter models; convert the non-King movesets from the motbin JSONs.
7. **Inventory + extract from the #274 2K22/2K19 files.** Stock JBL '04, the 4 unconverted 2K22 `.mdl` models, and 2K19 audience data are all now extractable from the repo instead of hunted.
8. **Finish the 2K25 download.** 368 MB of ~50 GB in hand; the ladder-finisher finding (2K25 was the last game with them) makes real 2K25 motion clips a named follow-up, and 2K25 AnimIT needs the full game.
9. **Pull the three owned-but-empty indies (Drunken Wrestlers 2, Pro Wrestling X, Toribash Next).** One Steam download each on the VM moves them from 0% to in-hand. DW2 (7.5 hrs played) is the most fixable 0% in the audit.
10. **Def Jam FFNY: re-extract the `.ord` files + clone the recomp.** One re-extraction (305 files) + one 78 MB clone + the serialization/bone-map RE unlocks 676 named moves + 82 Blazin' pairs.
11. **Re-download Toukon + start the ACTP RE.** Files were lost Nov 21; the re-download is free (archive.org) and the ACTP format is the largest fresh-RE item after BYW `.rtt`.
12. **VPW64's first PR.** 12 assembled wrestlers + full moveset/anims decode, zero repo presence. Still the easiest new win.
13. **Finish the staged Casual Pro download + recover the S2 doc.** The 419 MB RAR is already staged on the VM.
14. **Red Faction Geo-Mod study + Fire Pro decompile redo.** Both games are now in-repo via #274; the studies are the work.
15. **KoC1 carryover test.** Two free ISOs + one cheap test decides whether the whole KoC2 pipeline applies to ~120 more wrestlers.
16. **Shadow of War: decide pull-vs-finish.** Either pull SoW (owned, 6.9 hrs) and study its real grudge tables, or finish + merge + web-wire the PR #149 header — but verify #149's state first (see #2).
17. **Bethesda: verify PR #192's approach, then pull Skyrim SE.** If #192 is MDickie-derived, the Bethesda-save/schedule/quest brick is still owed; Skyrim SE (77.4 hrs owned) is the pull.
18. **The 6 unowned zero-percent games (Party Animals, AEW FF, AAW, RetroMania, Wrestle Bounce, TNA iMPACT!)** — acquire or deprioritize explicitly; they need a purchase decision Mars hasn't made.
19. **Kurohyō + Ultimate Muscle + PS1 AKI pair + MGP + R2R** — in that order (library-exists → same-family → fresh RE). Lowest priority: R2R Revolution, Def Jam Icon.
20. **Tekken 5 ISO** — still the only route to real Devil Within models/motions; Mars's disc is the ask, still unanswered.

## Evidence index

- Nov 20 baseline: `~/workspace/bannon-coverage-audit/coverage-{aki-jp,brawlers-indies,mdickie-tekken,bethesda-gta-steam,2k}.md`
- Moves sources: `~/workspace/expanded-moves-pull/INVENTORY.md` + `NEXT-STEPS.md`
- Roster: `~/workspace/bannon-roster-completeness/ROSTER_GAP_LIST.md` + `WIRING_AUDIT.md` (PR #232)
- Steam library: `~/workspace/bannon-verify-and-complete/STEAM_LIBRARY.md` (88 games)
- Merge state: `~/workspace/bannon-merge-coordinator/MERGE_LOG.md` + `open-prs.tsv` (113, 13:21 EST) + `open-prs-after220.tsv` (49) + `open-prs-now.tsv` (39, 22:07 UTC) + `closed-unmerged.tsv` + `reopen-list.txt` + `reopen-2026-11-21.log`
- Integration PR body (34 main-targeting PRs): `~/workspace/bannon-claude-pickup/pr-body-integration.md` (~03:27 EST)
- Waves: `~/workspace/joemashups-convert-wave3{b,d,e,f,g,h}/REPORT.md` + `PR_BODY.md` (3b); `~/workspace/bannon-wave3b-characters/WAVE3B_CHARACTERS.md`
- GTA: `~/workspace/bannon-gta-convert/RESUME_STATUS.md` + `PR_LANDING.md` (PR #239); `~/workspace/bannon-jayz-graft/HANDOFF.md`
- Tekken 8: `~/workspace/bannon-tekken-convert/TEKKEN_PIPELINE.md` + `PR_LANDING.md` (PR #219)
- KoC2: `~/workspace/anim-real-models/REPORT.md` (converters v1.2/v1.3, driver v3); `~/workspace/creator-koc2-renders/PART-A.md`; `~/workspace/koc2-bodytex-map/REPORT.md`; `~/workspace/preview-clips/PIPELINE-NOTES.md` + `maps/`
- Preview-clips expansions: `~/workspace/preview-clips/urban-reign/` (829 clips), `~/workspace/preview-clips/aki-n64/` (5 games), `~/workspace/preview-clips/expanded-survey/FEASIBILITY.md` (Def Jam/Toukon/KoC1/2K-other)
- Alt-sources: `~/workspace/bannon-vm-sweep/alt-sources/PROGRESS.md` + `ENDGAME.md` (PR #274, all 10 games verified + pushed)
- Arena program: `~/workspace/bannon-2k-arena-program/COORDINATOR.md` (PRs #209/#225/#260/#266)
- Weapons/ladder/physics: `~/workspace/bannon-weapons-physics/STATUS.md` (PR #273; 2K25 ladder finishers)
- Canon alias: `~/workspace/bannon-canon-alias/PR_BODY.md` (PR #252, merged)
- Stock audit: `~/workspace/bannon-2k26-stock-audit/2K26_STOCK_COVERAGE.md` (PR #234, merged)
- Coordinator synthesis: `~/workspace/bannon-gap-audit/SYNTHESIS-NOTES.md`
