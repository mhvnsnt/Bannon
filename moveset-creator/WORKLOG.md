# Moveset Creator v2 — WORKLOG

Rebuild of the moveset creator frontend on WWE 2K26's REAL Create-A-Moveset UI.
Mars rejected v1's custom UI 2026-11-20 ~11:28 ("still procedural, still ugly, not the
actual UI and layout from how WWE 2K does it"). DATA stays (4,719 moves, 47 real
movesets), LAYOUT goes. Workdir: ~/workspace/moveset-creator-v2/. Live site:
http://132.145.194.139/moveset/ (v1, do NOT break until v2 verified).

## Parent live-check note (2026-11-20 ~11:41)
v1 verified live in a real browser: 3D ring renders, real BANNON model loads and stands
in the ring, all three tabs work, Chono's moveset page renders fully (STF finisher,
4 signatures, filled categories, 101/358 slots, 4,719 moves). Deploy + data + model
plumbing PROVEN live. v2 fixes: (1) "Loading move library…" took ~10s to clear — make
data load faster; (2) Chrome forces an HTTPS upgrade on the HTTP-only IP site (visitors
tap "Continue to site") — known site-wide quirk, HTTPS parked, NOT fixable in-app.
Browser check ran at desktop width (site renders as narrow centered column) — keep
verifying v2 screenshots at true 390px.

## 2026-11-20 ~11:30 — UI file hunt (Oracle VM)
- VM disk 100% FULL (11M free; was 2.3G) — all VM work read-only except /dev/shm
  (7.9G tmpfs). Deploy will need care (rsync --inplace or delete-then-write).
- /data/2k/extracted/2k26-subsets: bakedfile01/02/03/52 extracted (2.7G); catalogs for
  01/02/03/50/52. CAKs in downloads: 00, 01, 03, 52, 90 (bakedfile02.cak NOT present).
- FOUND: real Create-A-Moveset UI files in bakedfile01 + bakedfile03 catalogs:
  UI/Projects/2K21_CREATE/create_moveset/ — 13 .jsfb files:
  CAM_ai_attributes (92K), CAM_attributes (538K), moveset_ai_select (850K),
  moveset_combo_select (363K), moveset_copy_from_superstar (364K),
  moveset_help (73K), moveset_mainmenu_combo (1.29M), moveset_mainmenu (1.05M),
  moveset_practice_match_options (171K), moveset_preview_moves (36K),
  moveset_superstar_nameplate_placement (7.5K), moveset_swap_moves_replace (1.12M),
  moveset_swap_moves_select (562K). Also UI/Projects/2K21_CREATE/create_common/ (18
  files) + Sdb/ENG.sdb (7.1M — the English string database, likely closes SPEC G2
  slot labels). UI/Screens/CAS/CAS_Screens.jsfb (172K) already extracted in the
  bakedfile02 subset. bakedfile52 has CUI_*.tex UI textures.
- Extraction: cak-extract-plan.js (node) + AuroraCakHelper.exe under Wine, staged in
  /dev/shm. Plan picked 32 files / 25.8MB. RESULT: ENG.sdb extracted OK (7,103,601 B);
  ALL 31 .jsfb files FAILED — "The game decompressor returned 0 bytes; N expected."
  Plan said "keyRecovered: false" (key 4142057509) for bakedfile01. All bakedfile01
  files are protected=True + compressed=True in the catalog — INCLUDING files the
  Bannon side already extracted successfully (e.g. CAMoveSet_Blocker.jsfb IS in the
  subset), so protected/compressed alone is not the differentiator. ENG.sdb worked
  (protected=False, compressed=False). bakedfile03 openArchive throws "could not
  recognize this CAK catalog version" in recoverKey — different catalog version.
- NEXT: diagnose — test-extract CAMoveSet_Blocker.jsfb (known-good) with the same
  pipeline; read cak-reader.js recoverKey; check how the Bannon side recovered keys.

## 2026-11-20 ~11:44 — Extraction root cause: sparse torrent CAKs
- Known-good Floor.jsfb ALSO fails the same way from the sparse CAK ("0 bytes"),
  while ENG.sdb "extracted" but is all zeros. Root cause: the downloaded CAKs are
  INCOMPLETE torrents — payload regions are zeros (bakedfile01: 4.3G apparent,
  521M on disk; qBittorrent still running). The Bannon side's complete copies in
  /data/2k/extracted/2k26/ were deleted in disk cleanups. Do NOT re-attempt
  extraction from these CAKs. FitGirl repack bins (115G in /data/2k/downloads/2k26fg/)
  would yield complete CAKs only via a full install — needs disk + hours, not this
  lane's call. 2K22 alt-sources have no UI files; 2K25 is repack bins only.
- CAS_Screens.jsfb (159,872 B, from bakedfile02 subset) pulled local + decoded with
  the jsfb walker (~/workspace/moveset-library-2k/work/jsfb_walk.py): 199 entries,
  332 strings — 2K's creation-UI component vocabulary (create_button_list,
  scrolling_list_layout, create_category\title, 208_margin spacers, etc.).
  Saved: sources/CAS_Screens.jsfb.
- Bannon repo checked: no UI decodes exist there. PR #169 (muse/2k26-cliplink)
  links 8,164/8,167 2K26 moves to clip files, but only 194 have extracted clips;
  playing any clip on the BANNON model needs the retarget pipeline (Bannon side's
  work). Move previews NOT feasible in this lane — record as next step, do NOT fake.

## 2026-11-20 ~11:43–11:50 — Reference screenshots + REFERENCE.md
- Research lane completed 2026-11-20 ~16:43 UTC (agent 9166031b). refs/REFERENCE.md
  (31KB, 16 images): full 2K25/2K26 Create-A-Moveset documentation — wrestler-first
  flow, roster list layout, 14 categories + subcategories, slot cards, ADD/REPLACE
  browser, finishers, AI settings, design system (§9), 2K25 vs 2K26 differences
  (2K25 red-gradient selection; 2K26 white row + red border in browser). Real
  2K25/2K26 screens viewed and layout facts confirmed.
- DESIGN DECISIONS (from REFERENCE.md): wrestler picker FIRST (list + detail panel,
  no ring, fast); MOVES screen = 2K's 14 categories; slot cards (name + type line);
  move browser with A-Z jump strip + ADD MOVE (green ✓) / REPLACE MOVE (red ✕) cards
  + SVG body diagram (zone highlighted ONLY from explicit `c`-label body-part
  keywords, else plain silhouette); finishers (IN RING 1/2, RING SIDE 1/2, 1 vs 2,
  Catching, Ledge, HIAC, Announce Table); favorites (★, localStorage
  bannon-moveset-favs); keep v1's localStorage edits key bannon-moveset-v1 so edits
  carry over; keep swap-between-wrestlers via tappable nameplate → roster. Ring =
  empty by default (2K-faithful) + "MODEL COMING — [wrestler]" chip + "SHOW BANNON"
  button. Three.js + GLBs load lazily on first editor entry; roster.json (242KB)
  loads first for fast paint, library.json (668KB) in background.
- CATEGORY MAPPING: FRONT = strike_stand + strike_run + grapple_front slots;
  REAR = grapple_back; GROUND/CORNER/WHIP/APRON/DIVING/SPRINGBOARD = their v1
  categories; OTHER ATTACKS = tag; PRE-MATCH = taunt; HOLDS = wrestler's gr=sub
  moves (filtered view); SIGNATURES = sig[0–3]; FINISHER = fin + 8 empty fillable
  slots (any move); ROPE/CARRY/FOOT CATCH/LEVERAGE PIN/MATCH TYPE = honest empty
  states (no data). Slot-type labels from gr where real (VPW2 light/strong/heavy/
  sub/etc.), else slot-category label. No combo THEN linkers (no data — don't
  invent). No PREVIEW button (not feasible).
- No WWE logo (trademark; this is Bannon) — "BANNON" wordmark where WWE's logo
  sits. No fake wrestler portraits — initials in the nameplate.

## 2026-11-20 ~11:48–11:53 — v2 app scaffold
- Data split (split_data.py, asserts pass: 47 wrestlers, 4,719 moves, all slot ids
  resolve): app/data/roster.json (242KB) + app/data/library.json (668KB).
- Oswald variable font converted to woff2: app/fonts/Oswald-VF.woff2 (72KB, OFL).
- Vendor + models copied: app/vendor/ (three.min.js r128 + GLTFLoader.js),
  app/models/ (bannon_ring.glb 818KB + BANNON_repaired.glb 1MB — the
  muscular_skinned GLB needs meshopt/webp, r128 can't decode it).
- app/index.html written (2K header, arena backdrop layer, browser overlay,
  ADD/REPLACE cards).

## 2026-11-20 ~12:00 — v2 styles + app logic written
- app/styles.css (14.8KB): 2K design system — Oswald condensed caps, near-black
  sharp-corner panels, red-gradient selection, controller-glyph footer, phone-first
  480px column.
- app/app.js (43.9KB, node --check OK): hash routing (w/v/cat/sub), roster view
  (search + A-Z strip + red detail panel), MOVES view (14 2K categories + STANDING
  sub-panel), slots view (slot cards + wrestler's unassigned pool), finishers +
  signatures views, move browser (A-Z, search, favorites, ADD/REPLACE compare with
  body diagram), assignment rules carried from v1 (swap/dedupe/unslotted),
  lazy Three.js arena (ring empty by default, SHOW BANNON loads the GLB), footer
  prompts (A select / B back / X,Y reset). Total app: 3.5MB.

## 2026-11-20 ~12:05–12:20 — local screenshots + fixes + DEPLOY (v1 data)
- Headless Chromium (Playwright build, swiftshader, 390x844, virtual-time-budget
  15000): roster, moves, slots, finishers, signatures, browser (via `open=`
  deep-link hash param) all screenshotted and viewed. Fixes from review: header
  wrap (crumb/nameplate sizing), ring chip/button moved from fixed overlay into
  the content flow (ring bar under the header), finisher cards reordered to 2K's
  name-first order (name / role / button).
- Side-by-side proof composites built (make_sbs.py, PIL): shots/sbs-1..5.png —
  real 2K25 screen on top, Bannon v2 (390px) below.
- DEPLOYED 2026-11-20 ~12:15 to http://132.145.194.139/moveset/ (rsync, VM disk
  11M free — fit by syncing new files first, then app files, then deleting the
  old moveset-data.json; --chmod for nginx readability). All 11 URLs curl 200;
  all 10 deployed files SHA-256 MATCH local. Live-browser screenshot NOT
  obtainable from this sandbox (egress to the VM IP blocked) — parent to get
  one via its browser-task route. That deploy carries the OLD v1 data
  (47 wrestlers, ~102 slots avg).

## 2026-11-20 ~12:19–12:35 — fill-data regen (209 wrestlers, 235/358)
- Parent: moveset fill program DONE (~/workspace/moveset-fill/movesets/,
  209 files, every one exactly 235/358). Regenerated the creator's data from
  it with a new converter: build_data_v2.py (deterministic, re-runnable).
- Converter verified: category map covers EXACTLY the 235 fillable slots
  (parsed SLOT_RANGES out of fill_movesets.py via ast — no import); 13,447
  distinct pool moves; 209 wrestlers all at 235/358 (49,115 slotted,
  12,803 unslotted); 0 name mismatches vs pool; 0 referenced ids missing;
  0 fin/sig names unresolvable. Output: roster.json 64KB, library.json
  1.73MB, wrestlers/ 1.81MB (209 files). build_report.json saved.
- New category map (from fill SLOT_RANGES; v1's map only covered 143 slots
  and wrongly included system slots 82, 280-282): strike_stand 0-5,
  strike_run 6-11, grapple_front 12-22+38-41+45-47, grapple_back 23-32,
  corner 30, ground 46, rope NEW 11 (87-89, 120, 122-128), whip 92-93,
  carry NEW 18 (94-97, 184-192, 225-227, 229-230), apron 130-136, dive 21
  (138-149, 163-168, 238-240), springboard 9 (150-153, 156-160), tag 5
  (179-183 — 184 is carry, found by the overlap assert), taunt 51
  (241-251, 255-279, 283-294, 296-298). ROPE and CARRY now show real counts
  in the 2K category list (were honest empty states). FOOT CATCH / LEVERAGE
  PIN / MATCH TYPE still empty (no data).
- No Mercy is a new game in the pool (1,255 moves) — added the green NM badge.
  14 VPW2 moves have real clips but NO name — shown honestly as
  "Unnamed VPW2 Move (Anim NNNN)" (distinct per clip, never invented).
- 51 files have NO finisher flagged (VPW2-only; finishers live in unmapped
  params f37–f40) and 50 have no signatures — shown honestly: roster row
  "Finisher: not flagged yet", detail panel "NO FINISHER FLAGGED YET",
  finishers view all 9 slots "EMPTY — TAP TO FILL" (verified on Abdullah
  The Butcher). Finisher display names now strip " > Pin N" too.
- App restructured for 209 wrestlers: roster.json is meta-only (64KB, fast
  first paint); each wrestler's slots live in data/wrestlers/<id>.json,
  fetched on demand (prefetched on roster select); editor views gate on the
  file with a LOADING MOVESET state. localStorage edits key UNCHANGED
  (bannon-moveset-v1) — all 47 v1 wrestler ids match the new ids, so edits
  carry over as slot overrides (note: fill reassigned slots, so an old edit
  now overrides the NEW default at that slot — correct slot semantics).
- Parent bug report (review of early screenshots): arena bleeding through
  the category list. FIXED two ways: (1) the floating chip/button/hint were
  already moved into the in-flow ring bar; (2) all list/card/note panels are
  now fully OPAQUE solid backgrounds (was 0.92–0.94 alpha). Verified in
  v3-moves.png — zero bleed; the ring only shows in the gaps around panels.
- Two more fixes from v3 review: (1) long names truncated the header crumb
  (Abdullah) — nameplate max-width 120px + crumb ellipsis; (2) the STANDING
  sub-panel was buried below the whole category list — now expands IN PLACE
  directly under the STANDING row (tap to toggle), matching 2K's second
  panel. Verified in v3-standing2.png (FRONT 30/30, REAR 10/10, CARRY 18/18).
- v3 screenshots (new data, 390px): roster, moves, standing-expanded,
  slots, browser (1,418 ground moves), finishers (Chono: KoC2 STF),
  finishers-Abdullah (all empty, honest), signatures. Side-by-sides rebuilt:
  shots/sbs3-1..5.png.
- DEPLOY: NOT DONE — parent-ordered hold. VM disk 100% full (9.9M free);
  Mars's orders 2026-11-20 ~12:28: PPP _work survey-then-clear, NO Oracle
  expansion (not free), 2K files into repo in pieces + raw CAKs to TeraBox.
  The live site still runs the v2 build with OLD v1 data until the parent
  confirms room. Deploy delta when unblocked: ~+3.6MB (library.json 1.73MB,
  wrestlers/ 1.81MB, roster.json shrinks to 64KB) + app.js/styles.css.

## 2026-11-20 ~12:55 — Live-browser findings fixed (footer, finisher, header, sliver)
- Parent's live-browser check (post-12:40 deploy) confirmed counts (209 / 13,447 /
  Chono 235/358) and opaque panels, and found 4 things. All fixed + verified at
  390px in headless Chromium (Playwright build, swiftshader, virtual-time 15000)
  against the local build, then re-deployed.
- (1) FOOTER OVERLAP — real bug, confirmed in v3 + baseline shots: the footer's
  transparent-to-opaque gradient left the row behind it washed out (OTHER ATTACKS
  0/5 barely legible; SLOT 53's type line + badge covered). Fix: #content
  bottom padding 76px -> 120px (footer is ~46px one-line / ~74px two-line, so
  the last row/card now scrolls fully clear) AND #ftr is now a solid bar with a
  top border instead of a fade — rows scroll under a clean edge, 2K-style.
  Verified: fix-chono-moves-bottom.png (OTHER ATTACKS, PRE-MATCH 51/51, SAVE bar,
  note all fully readable above the footer) + fix-chono-front-bottom.png (last
  card SLOT 47 + MASAHIRO'S UNASSIGNED fully readable).
- (2) FINISHER "MISMATCH" — NOT a data error. Chono's finisher IS "KoC2 STF" in
  roster.json and in the fill source (KoC2 finisher "STF"); "KoC2 STO 3" is
  #2 Trainee's real finisher. The browser saw Chono's row ("KoC2 STF") while the
  detail panel still showed the default-selected #2 Trainee ("KoC2 STO 3").
  Verified via DOM: #w=masahiro-chono&v=roster renders detail panel "Masahiro
  Chono / FINISHER: KoC2 STF", Chono's row selected. No data change needed.
- (3) HEADER "#2 TRAINEE" — NOT a routing bug. Hash routing loads the right
  wrestler every time (verified: Chono, Tanahashi, Liger MOVES pages all show the
  correct name in nameplate + ring bar + sub-header). Root cause: the default
  roster selection was the first alphabetically sorted wrestler, and "#" sorts
  before letters, so a fresh load selected #2 Trainee — tapping SELECT/EDIT
  without picking anyone opened the trainee. Fix in app.js: sortName() strips
  leading non-letters for sort + A-Z filter + strip, so the four trainees file
  under T (DOM-verified: rows 187-190, between Kawada and Takanaka) and the
  default selection is now Abdullah The Butcher. Hardening: baseWrestler()
  returns null on a bad id instead of silently returning wrestlers[0]; init +
  hashchange both validate the id AND rosterSel (bad hash now drops to the
  roster with Abdullah selected — verified via DOM with #w=bogus-id).
- (4) LEFT-EDGE SLIVER — the rotating ring peeked through the 14px slot-list
  gutters and the transparent title zone at the far left edge (yellow-green bits
  in base-chono-ground.png, ring post by the MOVES title). Fix: #arena-dim gained
  a horizontal edge mask — outer 12px solid background on each side, fading to
  clear by 26px. The ring still shows in the middle behind titles/gaps; the
  column edges are flush. Verified in fix-chono-moves.png + fix-chono-front-top.png.
- NOT bugs, left alone: FRONT slot numbers jumping (0,1,2,4,6,9...) is the
  category aggregating slots 0-2, 12-22, 38-41, 45-47 (verified: FRONT bottom
  shows 40, 41, 45, 46, 47); A-Z strip ending at Y is correct — zero roster
  names start with Z (checked in roster.json; Z renders disabled).
- Nameplate truncation ("HIROSHI TANAHA…", "JUSHIN THUNDER …") is the intentional
  v3 120px max-width + ellipsis fix; full name still shows in the ring bar and
  the MOVES sub-header. Left as is.
- Screenshots: shots/fix-roster.png, fix-chono-moves.png (+ -tall / -bottom),
  fix-chono-front-tall.png (+ -top / -bottom), fix-tanahashi-moves.png,
  fix-liger-moves.png. Baselines kept as shots/base-*.png.

## 2026-11-20 ~12:40 — DEPLOYED new-data build (disk cleared)
- Parent confirmed room: PPP finished-job files verified in-repo and cleared —
  VM now 14G free (was 9.9M). Deployed the FIXED new-data build only (opaque
  panels + 235-slot data, verified in v3 screenshots before deploying).
- rsync --delete --checksum, 3.64MB sent, 219 files, 6.6MB total. Tree SHA-256
  MATCHES local exactly (990bb007…); all 13 URLs curl 200, including the new
  data/wrestlers/<id>.json paths. Live roster.json confirms: 209 wrestlers,
  13,447 moves, 49,115 slots filled, 25,991 clip-linked slots. Disk still 14G
  free after deploy.
- Fresh confirmation screenshots post-deploy (local build, SHA-identical to
  live): v3-confirm-roster.png + v3-confirm-moves.png — 235/358, STANDING
  expanded, zero arena bleed.
- Live-browser screenshot of the deployed URL still needs the parent's
  browser-task route (sandbox can't reach the VM IP).

## 2026-11-20 ~14:20–14:30 — Data refresh: fill run #4 (phase 1 + phase 2 system slots) — DEPLOYED
- Mars approved the refresh (~14:20). Source: ~/workspace/moveset-fill/
  movesets/ run #4 — phase 1 slot-correctness fix (pins/dives out of wrong
  slots, leave-empty rules) + phase 2 system slots (50/wrestler). New
  totals: 209 wrestlers at 249–276/358 (mean 265.1), 55,410 slotted,
  68,113 moves in movesets, 34,929 clip-linked slots (63.0%).
- build_data_v2.py updated: parses SYSTEM_RANGES from fill_movesets.py
  (ast, like SLOT_RANGES) and asserts the category map covers exactly the
  235 fillable + 50 system slots (+ 5 tag = 290 editable); per-wrestler
  asserts now check internal consistency (slots_assigned == len(slots)),
  not a fixed 235; clip-linked slot count moved AFTER the fallback merge
  (system moves are not in the pooled library — counting before the merge
  missed all 10,450 system slots); meta gains moves_in_movesets,
  slots_min/max, system_slots. Converter output verified: 0 name
  mismatches, 0 unresolvable fin/sig, 52 system moves fallback-merged
  from per-file entries (2k26_sys_* ids; library now 13,499 moves).
- SYSTEM-SLOT MAPPING (the decision): all 50 SYSTEM_RANGES slots go into
  the "system" v1 category and show as a new SYSTEM row in the MOVES list,
  AFTER PRE-MATCH, so 2K's 14 categories keep their exact order. Rationale:
  the fill pipeline itself classifies them as system, and in real 2K26
  they are system-assigned, not user-editable moveset slots — folding them
  into FRONT/ROPE/etc. would misfile them. The 51 editable taunts stay in
  PRE-MATCH; system taunts (252-254, 280-282, 295), idle (308-310) and
  entrance/victory (311-313) stay in SYSTEM. Slots: 82, 90-91, 137, 170,
  193, 195-196, 198-202, 203-204, 205-212, 213-216, 217-218, 221, 222-224,
  228, 232, 234, 237, 252-254, 280-282, 295, 308-310, 311-313. Mapping also
  recorded in build_report.json ("system_mapping").
- app.js changes: CATS_2K gains {system, SYSTEM} after prematch; slotType
  adds system -> "System Move"; moveAttrLines pos system "REVERSAL" ->
  "SYSTEM" (only 2 of the 50 are reversals); roster header now shows two
  lines — "209 WRESTLERS · 55,410 SLOTS FILLED" + "68,113 MOVES · 34,929
  CLIP-LINKED · 13,499 IN LIBRARY"; roster note updated (249–276, system
  slots named). All 12:53 fixes untouched (footer 120px + solid bar,
  edge mask, trainees under T / Abdullah default, Chono "KoC2 STF").
- Local 390px screenshots (headless Chromium, shots/v4-*.png): roster
  shows the new totals on two lines (no wrap), Abdullah default-selected
  262/358; Chono MOVES 267/358 with SYSTEM 50/50 last (CORNER 24/30 and
  SPRINGBOARD 0/9 show the leave-empty rules working); SYSTEM slots view
  shows SLOT 82 Ankle Stomp Reversal, 90 Drop Down, 91 Leapfrog, 137
  Apron Splash 2, 170 Head Slam, 193 Dual Powerbombs, 195 Fighting Spirit
  Comeback — all "System Move" + 2K26 badge + clip dot.
- DEPLOYED ~14:28 to /var/www/arcade/moveset/ (rsync --delete --checksum,
  2.09MB delta; VM disk 13G free before and after). Live tree SHA-256
  MATCHES local exactly (ec20580f…); 219 files; all 11 URLs curl 200
  (roster.json 64,677 B, library.json 1,732,944 B, app.js 49,955 B);
  live roster.json meta confirms the new totals.
- Live-browser screenshot of the refreshed URL still needs the parent's
  browser-task route (sandbox can't reach the VM IP).

## TODO
- [x] Diagnose .jsfb extraction → root-caused: sparse torrent CAKs, unobtainable
- [x] Decode CAS_Screens.jsfb (jsfb walker) — component vocabulary only
- [x] REFERENCE.md from research lane → layout decisions locked
- [x] Rebuild frontend (wrestler picker FIRST, keep swap, keep data + persistence)
- [x] Faster data load (split roster/library + lazy WebGL + per-wrestler files)
- [x] Move previews: checked PR #169 → NOT feasible, recorded as next step
- [x] Screenshot v2 at 390px + compare side-by-side vs real 2K26 refs
- [x] Deploy v2 to /moveset/ (v1 data) + verify live via curl + SHA-256
- [x] Regen data from the fill program (209 wrestlers, 235/358) + re-verify
- [x] Fix arena bleed-through (opaque panels) + header truncation + STANDING panel
- [x] Deploy the NEW-DATA build to /moveset/ — DONE 2026-11-20 ~12:40
      (14G free, tree SHA-256 match, all URLs 200)
- [ ] Parent: live-browser screenshot of the deployed URL (browser-task route)

## 2026-11-20 ~11:35 — Reference screenshots (research lane)
- First research subagent killed by daemon restart after saving 12 images to refs/
  (2K25 moveset screens + 2K26 thumbs) but before writing REFERENCE.md. Re-spawned
  continuation lane to view the images, fill gaps, and write refs/REFERENCE.md.
- Saved: 2k25-ai-settings-aj-styles.png, 2k25-ai-settings-panel.png,
  2k25-category-list-alex-shelley.jpg, 2k25-creations-menu.jpg,
  2k25-finishers-adam-cole.jpg, 2k25-finishers-announce-table.jpg,
  2k25-front-rear-slots-veronica.jpg, 2k25-move-browser-cody-cutter.jpg,
  2k25-roster-select-universe.jpeg, 2k26-new-moves-video-thumb.jpg,
  2k26-review-champion-moves.webp, 2k26-ringside-report-gameplay-thumb.jpg.

## TODO
- [ ] Diagnose + fix .jsfb extraction (or find another route to the UI files)
- [ ] scp ENG.sdb local + decode string database (menu labels, slot names)
- [ ] Decode moveset_mainmenu.jsfb etc. with the moveset-library jsfb walker
- [ ] REFERENCE.md from research lane → match layout exactly
- [ ] Rebuild frontend (wrestler picker FIRST, keep swap, keep data + persistence)
- [ ] Faster data load (v1 took ~10s to clear "Loading move library…")
- [ ] Move previews: check PR #169 linkage feasibility (banked clips → model)
- [ ] Deploy v2 to /moveset/ + 390px screenshots side-by-side vs real 2K26 refs

## 2026-11-20 ~14:30–15:00 — LAYOUT REBUILD v5: ring preview band, 2K ringside framing — DEPLOYED
- Mars rejected the v4 layout (~14:28): the live ring preview was a
  three-quarter view (it auto-rotated), the menus sat in the middle of the
  screen blocking the preview, and a dark overlay dimmed it. He told us to
  go look at how 2K26 does it — the files AND visually.
- STUDY (done first): re-read refs/REFERENCE.md + viewed the real 2K
  screens again (2k25-category-list-alex-shelley.jpg, 2k26-finisher-
  browser-leaping-stomp.webp). Real 2K: category screen = LOW, LEVEL,
  FIXED ringside camera from outside the ring, ring centre-right ~60% of
  frame, EMPTY ring, menu panel on the LEFT (~28%), NO overlay dimming the
  ring; browser = camera INSIDE/close to the ring, dummies large, left
  panel + ADD/REPLACE cards at bottom. CAS_Screens.jsfb walk gives only
  component vocabulary (no positions); the 13 create_moveset layout files
  (moveset_mainmenu.jsfb, moveset_preview_moves.jsfb, ...) exist in
  ui_paths_all.txt but were never pulled (gutted CAKs) — the visual refs
  are the authority. Web check confirmed 2K26's editor is the same layout
  as 2K25 (no 2K26 category-list screenshot exists anywhere — the
  REFERENCE.md §12 gap stands; 2K26 browser screens confirm the design).
- THE REBUILD (phone translation of 2K's side-by-side: stacked, not
  overlaid):
  - The arena is NO LONGER a fixed full-screen backdrop. It is an in-flow
    16:9 STICKY BAND under the header, above the menus — the ring has its
    own space, like 2K's ring beside the panels. Header is sticky too.
  - NO dark overlay: #arena-dim (0.72–0.85 black gradient + edge mask)
    DELETED entirely. 2K never dims the preview.
  - Camera: FIXED low level ringside framing — azimuth 0.10 (near-front),
    height ~1.15 (just above mat level), r 9.5, FOV 28 (long lens, flat
    perspective like 2K's broadcast-style shot), lookAt y 1.95 (ring
    vertically centred in the band). NO auto-rotate (removed outright).
    Drag still orbits (2K's CAMERA MOVE); RESET CAMERA chip on the band
    (2K's CAMERA RESET) returns to the home framing.
  - Close-up framing when the Bannon model is in the ring (2K's browser
    shot): r 5.8, lookAt 1.90 — the model fills the band, near ropes
    crossing the shot like 2K's preview. SHOW BANNON / CLEAR RING reset
    the camera to the mode's home framing.
  - Menus scroll BELOW the band and never cover it. Sticky verified live
    in the browser: header + band pin at top while the list scrolls
    (v5-chono-moves-scrolled.png). CAUGHT + FIXED during verification: the
    band stuck (rect y=68) but the list painted OVER it — #content and
    #arena shared z-index 2 and #content is later in the DOM. #arena is
    now z-index 4 (header 5, content 2).
  - Data UNCHANGED (fill run #4: 209 / 55,410 / 68,113 / 34,929). All
    12:53 fixes preserved (footer 120px + solid bar, Abdullah default,
    Chono "KoC2 STF"). Roster view byte-identical to v4 (same SHA-256).
  - NOT done (deliberate): no preview band in the move browser — 2K's
    browser shows the dummies performing the move; we have no move
    previews (retarget pipeline still missing), so a static empty ring
    there adds nothing and risks the working browser. Revisit when move
    previews land.
- Verification (headless Chromium 159 + SwiftShader WebGL, CDP driver
  shot5.js — plain --screenshot can't scroll or click): v5-roster.png
  (identical to v4), v5-chono-moves.png, v5-chono-moves-scrolled.png
  (sticky), v5-chono-ground.png, v5-chono-finishers.png,
  v5-chono-signatures.png, v5-chono-bannon.png (close-up). Side-by-side
  proof vs the real 2K screens (make_sbs5.py): shots/sbs5-1-moves.png
  (2K25 category list vs v5 MOVES), sbs5-2-slots.png, sbs5-3-finishers.png,
  sbs5-4-preview.png (2K26 Leaping Stomp browser vs Bannon close-up),
  sbs5-5-roster.png.
- DEPLOYED (see below).
- DEPLOYED ~15:05 to /var/www/arcade/moveset/ (rsync --delete --checksum,
  21KB delta — only index.html, app.js, styles.css changed). Live tree
  SHA-256 MATCHES local exactly (7c1c955d…); all URLs curl 200
  (index.html, app.js 51,335B, styles.css 16,415B, roster.json, library.json,
  bannon_ring.glb); live roster.json meta confirms run #4 data (209 /
  55,410 / 68,113 / 34,929). VM disk 6.2G free after deploy (was 13G —
  the drop is NOT this deploy, which sent 21KB; other lanes' VM work).
- Live-browser screenshot of the deployed URL still needs the parent's
  browser-task route (sandbox can't reach the VM IP).
