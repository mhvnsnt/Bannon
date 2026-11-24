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

## v6 — visual gap (2026-11-20 ~21:00-22:30 EST)
- Trigger: Mars looked at the v5 side-by-side (~16:21) and said there's
  STILL a big difference vs the real 2K screen in every way — close the
  gap, ours should look JUST LIKE the 2K screen. v5 layout stays (ring
  band above menus, no overlay, ringside framing); this pass is the LOOK.
- ARENA (app.js buildArena): procedural Three.js arena — tiered empty
  dark seats (one InstancedMesh, ~1,180 seats, with per-seat brightness
  jitter), solid risers, arena floor, back wall, dim light strips, a
  faint red BANNON wall sign. No usable crowd/arena asset exists in the
  workspace (Bannon-side 2K crowd work still in flight; workspace-wide
  find found no crowd textures) — procedural is the route, and it is
  faithful because 2K's editor arena shows EMPTY dark seats. Lighting
  rebalanced for it: ambient 0.95 -> 0.5, new spotlight over the ring
  (the arena sits in the dark, the ring stays bright).
  - NO barricade: measured — at this ringside camera the sight line to
    the apron passes exactly where a barricade rail would sit, so any
    in-frame rail occludes the apron logo. Removed rather than faked.
  - NO foreground seat-backs: at ringside distance they fall below the
    frame. Removed.
- RING (dressRing): white ropes + white turnbuckle pads, light-blue mat
  (#8aa8c8), lightened posts, darkened deck edge (#17171a, kills the
  brown cast under the warm rim light). Apron wordmark is a separate
  PLANE (apronLogo, front + back), not a texture on the apron mesh:
  stripe tests proved the GLB box's UVs map the apron face to a thin
  ROTATED sliver of any texture (canvas rows -> face width, only rows
  0-64 of 256 land on the face), so no readable wordmark can live on
  the mesh. The plane sits just proud of the skirt face and spans the
  platform face below the deck edge; black panel, white BANNON.
- MENUS: header logo tile (red square, white B) replacing the big
  BANNON text; crumb restyled (11px, fits without truncating);
  nameplate initials tile restyled as a dark portrait-like square;
  compact category rows (8px padding, 15px names, small dim fill
  counts); sub-panel block for FRONT/REAR/CARRY/FOOT CATCH/LEVERAGE
  PIN (2K's two-panel structure — STANDING opens by default, as in
  2K); finisher selected cards get the full red-gradient background;
  badges are small outline chips; slot cards tightened.
- FOOTER (renderFooter): full 2K prompt sets per view with button
  glyphs (A SELECT / B BACK / X RESET TO DEFAULT or PREVIEW /
  Y SWAP MOVE / LS PRACTICE PLAY / RS CAMERA MOVE / RS CAMERA RESET).
  Working buttons where an action exists; PREVIEW / SWAP MOVE /
  PRACTICE PLAY / CAMERA MOVE are DIM LEGENDS — shown like 2K shows
  them, honestly not wired, not faked as working.
- NAMEPLATE / PORTRAITS: no usable headshots exist — the 12 full-body
  renders don't crop into clean headshots (test crop showed a smeared
  low-poly face, rejected). Initials tile kept in the header; the 12
  renders (300x400 JPEG, portraits/, 133KB) show in the roster detail
  panel instead (Chono, Taue, Tenryu, Tenzan, Akiyama, Izumida,
  Yamazaki, Kobashi, Misawa, Hashimoto, Kawada, Vader).
- Framing: CAM_HOME r 9.0, lookY 1.75 (was 9.5/1.95) so the apron
  panel sits fully in frame. Ring-bar chip shortened to "MODEL COMING"
  (the name is in the header + section already; the full name
  ellipsized).
- Bannon model loading state (NEW, honest): the model takes ~25s to
  arrive under SwiftShader (heavy scene + GLB parse); the ring-bar now
  says "LOADING BANNON..." until it lands, instead of claiming Bannon
  is in the ring while the ring is visibly empty. NOT a v6 regression
  — v5's lighter scene loaded it inside the shot wait; verified the
  load completes (diag9: bannonModel=true at t+25s).
- Screenshot pipeline notes (for the next lane): local server MUST be
  threaded (python -c ThreadingHTTPServer) — the single-threaded
  http.server wedges on keep-alive connections; use the FULL Chrome
  binary, not headless-shell (no WebGL); never pipe server output to
  head (SIGPIPE kills it after 5 requests); kill by PID, never pkill
  with an unbracketed pattern (self-matches). THREE is only defined on
  views that init the 3D band — loader tests on #v=roster silently
  fail (ReferenceError inside evaluate, no exception event).
- Verification (shot6.js + make_sbs6.py): v6-roster.png,
  v6-roster-detail.png (Chono render in the detail panel),
  v6-chono-moves.png, v6-chono-moves-scrolled.png, v6-chono-ground.png,
  v6-chono-finishers.png, v6-chono-signatures.png, v6-chono-bannon.png
  (close-up, model loaded). Side-by-sides vs the real 2K screens:
  shots/sbs6-1-moves.png (2K25 category list vs v6 MOVES),
  sbs6-2-slots.png, sbs6-3-finishers.png, sbs6-4-preview.png (2K26
  Leaping Stomp browser vs Bannon close-up), sbs6-5-roster.png.
- Honest gaps remaining (vs the real 2K screens): (1) layout geometry
  — 2K's menus are narrow left panels with the ring visible beside
  them; ours stacks ring-above-menu (v5 layout, kept by design — a
  phone in portrait can't do side-by-side); (2) no move previews —
  2K's finisher/browser screens show wrestlers PERFORMING the move;
  ours shows the empty ring (retarget pipeline still missing);
  (3) no wrestler model in the ring by default — "MODEL COMING"
  (real models not pulled yet; SHOW BANNON is the one model we have);
  (4) nameplate is initials, not a portrait photo (no usable headshots
  exist); (5) our crowd is empty seats — 2K's editor arena is also
  mostly-empty dark seats, so this one is close.
- DEPLOYED 2026-11-20 ~22:40 EST to /var/www/arcade/moveset/ (rsync
  --delete --checksum). Live tree SHA-256 MATCHES local exactly
  (42303a90…); 231 files; all URLs curl 200 (index.html, app.js?v=6
  62,777B, styles.css?v=6 19,112B, roster.json, portraits/chono,
  both GLBs). Cache-bust ?v=6 added to the CSS/JS links so Mars's
  phone can't serve stale v5 code. VM disk 7.8G free (unchanged).
- NOTE — Bannon-side 2K crowd brick landed DURING this job (PR #177,
  ~17:33: procedural seated humanoid fans on 2K19 bowl profiles,
  55KB, 3,000 fans at medium). NOT pulled into v6: it lives in the
  repo, not the workspace; it is not yet proven in-game (standalone
  harness only); and 2K's editor arena shows EMPTY seats, which is
  what v6 builds. Candidate for a future pass if Mars wants a
  populated crowd in the editor.
- Live-browser screenshot of the deployed URL still needs the parent's
  browser-task route (sandbox can't reach the VM IP).

## v7 — source-first full-screen rebuild (2026-11-20 ~17:54–19:45 EST)
- Trigger: Mars rejected v6 OUTRIGHT (~17:53): the side-by-sides were
  amateur hand-tooled imitations, not the real thing — menus too big,
  text too big, preview too small, stacked ring-above-menu layout
  nothing like 2K. Order: pull the menus/layout/ring from the REAL
  2K26 code and wire it up, 100% like the real screens on EVERY view
  (MOVES, GROUND slots, FINISHERS, preview, ROSTER) PLUS what we've
  built on top (209 wrestlers, 55,410 slots, pooled moves, clip links).
  Superstar Select (Custom Moveset → Normal Edit → Select Superstar)
  explicitly in scope. General principle: the GAME is the focus, menus
  and text stay small. Measured-from-screenshot is a FALLBACK only for
  genuinely unrecoverable files, each named in the report.
- SOURCE-FIRST TRACK (done before layout code):
  - CAS_Screens.jsfb (159,872 B, sources/) parsed for strings — ZERO
    "moveset" hits. It is the Create-A-Superstar screen file
    (create_button_list, create_body_height_weight, create_paybacks,
    2K23_CASFaceTextureSelect, MyPlayerWizard_heightweight, ...). NO
    create_moveset layouts, NO usable positions for this editor.
    Walk JSON + generic FlatBuffers walker in sources/ (jsfb_walk.py).
  - The 13 real create_moveset layout files
    (UI/Projects/2K21_CREATE/create_moveset/*.jsfb, catalogued in
    ui_paths_all.txt) are CONFIRMED MISSING workspace-wide: a full
    inventory of every *.jsfb in ~/workspace (2026-11-20 ~19:30,
    200+ files) contains ZERO of the 13. Related moveset DATA files
    exist (CAMMoveData, CharMoveSetDataTable, MoveSetComboLinkersTable,
    MoveSetPatch, MovesStylelistTemplateDataTable, InvalidMovesetMoves,
    CAMoveSet_Blocker) — data, not layouts, no positions. VM search:
    no *moveset*.jsfb anywhere. They live in bakedfile01.cak, 12.7%
    present (521 MB of 4.1 GB, sparse); the create_moveset spans are
    holes. FitGirl repack stalled (99.7%, 327 MB left, 0 seeds/peers,
    pausedDL); unpack needs ~115 GB free, VM has ~1.5 GB.
  - Re-completion path (nothing started): (1) VM disk relief first
    (TeraBox move, QR login waiting on Mars); (2) re-download the
    missing ~87% of bakedfile01.cak (~3.6 GB) + extract with the
    cak-reader, OR unpack FitGirl (needs seeders + 115 GB free);
    (3) parse the 13 .jsfb (FlatBuffers, no schema) and replace the
    measured numbers with real source values.
  - Ring/arena inventory: NO real 2K ring geometry in hand
    (bannon_ring.glb is Blender procedural — and the diag proved it is
    RECTANGULAR, 7.0 × 4.32 m, not square). Real 2K19 arena geometry
    in hand and WIRED in v7 (below). Real 2K26 arenas: none
    (disk-blocked .cak). Real 2K crowd people: none in hand.
- MEASURED GEOMETRY (MEASURED_GEOMETRY.md, 8 KB): all five real
  screens measured with bounding boxes (0–1000 = % of screen). Shared
  skeleton: menu panel(s) left at ~26% width, nameplate top-right,
  footer at bottom, preview everywhere else. MOVES panel 26.3% ×
  69.4%; slots panel 26.3% × 66.7%; finishers 25.8% × 58.2%; browser
  list 26.4% × 78.3%, wrestler performing 29.7% × 67.1%; roster list
  28.4% wide, model 35.4% × 96.2% (~70% image/preview, ~28% menu).
  Portrait adaptation: panels keep roughly their fraction of screen
  AREA (2K main panel ≈ 18% of screen area); a 26%-of-width panel on a
  390px phone would be 101px wide — unreadable — so widths grow in %
  terms while area and hierarchy are preserved.
- REAL 2K19 ARENA WIRED (app/arena/, 17 MB): arstadium00029.glb
  (7.9 MB, 216 meshes, 162,604 tris) + arfloor00062.glb (3.6 MB,
  75 meshes, 78,380 tris) + 42 textures (5.6 MB) + texmap2k.json —
  copied from the arena lane's staged payload
  (~/workspace/bannon-2k-arena-web/repo-files/). Loader ported from
  its BANNON_ARENA_2K.html brick (RAW preset, accent 0xd21f2c, group
  drops 0.85 m). Texmap coverage: stadium 216/216 meshes, floor
  69/75 (6 fallback). On success the procedural arena hides; on ANY
  failure it stays (no black gap). 2K19, not 2K26 — named as such.
  Ambient raised 0.5 → 0.7 so the real bowl reads instead of
  rendering pure black; the wide-angle diag shot proves the textured
  bowl + seats are really there (v7-arena-wide.png).
- LAYOUT REBUILD (index.html 3,735 B, styles.css 21,440 B, app.js):
  stacked layout KILLED. Full-screen 3D preview (#arena fixed inset
  0, z 0); #content fixed inset 0, z 2, pointer-events none; panels
  are SMALL floating windows (.fp, rgba(8,8,10,0.93), internal
  scroll). Text scaled down across the board (row names 12.5px, meta
  10px, footer prompts 10.5px, header 44px). Roster: list panel left
  (50% wide), full-body render dominant right (68% tall, edge-masked
  to blend), detail strip at bottom. Browser: floating list + compare
  cards over the preview. Footer is a transparent gradient, no solid
  bar. Cache-bust ?v=7.
- PREVIEW MODEL: Bannon is the DEFAULT now (ringMode "bannon",
  SHOW BANNON button removed). Camera: CAM_HOME = CAM_MODEL
  { az 0.12, el 0.30, r 12.0, lookX -1.1, lookY 2.3 }, FOV 58
  portrait / 28 landscape, far 400. Bannon stands toward the camera
  side of the ring (z +1.0) so he reads larger in frame.
- BUGS FOUND + FIXED during verification (each proven by screenshot):
  (1) Bannon was SUNK 1.15 m into the floor — fitObject sets
  position.y = -box.min.y (his crouch pose puts his feet 1.15 m below
  the model origin) and the loader overwrote it with `= MAT_Y`.
  Fixed with `+= MAT_Y`; diag confirmed feet at y -0.25 before,
  on the mat after. Only his head/shoulders showed before the fix.
  (2) Roster render cropped the wrestler out — object-position:
  top right kept the image's empty right side; fixed to center top.
  (3) Harness served STALE app.js (Chrome profile cache, same ?v=7
  URL) — shot7.js now sets Network.setCacheDisabled.
  (4) Sub-panel "LEVERAGE PIN" truncated by the "NO MOVES YET" meta —
  meta now shows only when slots exist. (5) SAVE below the fold —
  row padding 5px → 4px, fp-moves max-height 65%.
  (6) Roster list overlapped the detail strip — fp-roster max-height
  68% → 62%.
  (7) Browser bleed-through: the move-browser panels were 0.93-alpha
  over the slots view, so slot-card text ghosted through the list
  (readable at ~7% bleed). ALL browser panels now fully opaque
  (.br-head/.br-alpha/#br-search/#br-list/#br-compare). The .fp
  panels keep 0.93 alpha — they sit over the dark 3D preview, where
  bleed is invisible. (8) Footer bled through under the browser's
  CONFIRM bar (v7's overlay is transparent, v6's was opaque) —
  openBrowser/closeBrowser now hide/show #ftr. (9) On two-panel slots
  views Bannon hid behind the panels (they cover the left 72%) —
  Bannon now stands at x +0.5 (front-right quadrant), visible on
  every view. (10) "LEVERAGE PIN" still truncated in the 24% subcat
  column even with no counts — column widened to 28%, slots panel
  narrowed to 40% (left 32%); panels still end at 72%, Bannon clear.
  Ambient 0.5 → 0.7 (bowl reads instead of pure black).
- Screenshot pipeline: shot7.js (CDP driver, 390×844, polls
  threeReady / bannonModel / arena2k, up to 120 s each — the real
  arena + Bannon take 25–95 s under SwiftShader); diag.js (scene
  diagnostic: camera, bounding boxes, screen projection); arena_view.js
  (long-settle + wide-angle arena check); make_sbs7.py (side-by-sides
  with the measured panel boxes drawn on BOTH halves — red on the real
  2K screen, green on ours).
- Environment notes: TWO runtime restarts during this session killed
  the local server + Chrome each time (restart both: threaded
  HTTP server on 8931, full Playwright Chromium with
  --remote-debugging-port=9222; the server/Chrome do NOT survive
  restarts). A workspace find was SIGTERM'd by a restart at 6/13
  files — re-ran as a single-pass *.jsfb inventory instead.
- DEPLOYED 2026-11-21 ~01:45 EST to /var/www/arcade/moveset/ (rsync
  --delete --checksum). Live tree SHA-256 MATCHES local exactly
  (88fa5253…); 276 files, 24M (was 7.0M v6 — the 17M 2K19 arena
  payload is in); all 10 URLs curl 200 (index.html 3,735B,
  app.js?v=7 70,801B, styles.css?v=7 22,209B, roster.json, portrait,
  both GLBs, both arena GLBs, texmap2k.json). Cache-bust ?v=7.
  VM disk note: 8.9G free before the deploy, 2.9G free after — the
  drop is NOT this deploy (17MB); other lanes' VM work refilled the
  disk during the deploy window (99% full again). First rsync
  attempt was interrupted by a service restart with unknown outcome
  — verified the remote was still v6 (hash 42303a90…) before
  re-running; the re-run landed cleanly. Host key had changed (VM
  replaced again) — re-added with accept-new after verifying
  hostname bannon-oracle-vm + /data/steam + /data/2k.
- Live-browser screenshot of the deployed URL still needs the parent's
  browser-task route (sandbox can't reach the VM IP).


## 2026-11-21 — CREATOR 2K RING (real 2K26 ring, procedural -> legacy)
- Mars's 2K ENVIRONMENT RULE (2026-11-21 ~06:42): ring/posts/ropes/
  arenas/barricades/crowd come straight from the WWE 2K games; the
  procedural 3JS ring becomes a LEGACY option, never the default.
  Arcade side owns the creator ring; Bannon side owns in-game
  environments (confirmed 2026-11-21 ~07:01).
- PRE-MADE PARTS FIRST: the full 2K26 ring kit already existed as
  converted GLBs in ~/workspace/bannon-2k26-models/converted/arena/
  (39 files, mcd2glb from WWE 2K26 bakedfile01.cak, 119/119, 0
  failures, 2026-11-20) — no new conversion needed. 2K19 route
  checked and set aside: arfloor00062.glb has NO ring (its ten_rope
  meshes are lighting-truss ropes at y 14-21); 2K26 preferred per
  the brief and available.
- Assembler: assemble_ring2k26.py (hand-rolled GLB reader/writer,
  numpy; bakes placement transforms into vertices, strips
  JOINTS/WEIGHTS/COLOR_0 — the skins are bind-pose-identity, verified,
  so raw POSITIONs are final; keeps POSITION/NORMAL/TEXCOORD_0).
  Outputs in app/arena/glb/: ring2k26_cloth.glb (45 meshes, 81,464
  tris, 2.6MB), ring2k26_led.glb (49 meshes, 75,544 tris, 2.5MB),
  barricade2k26.glb (46 meshes, 49,451 tris, 2.9MB — full LED
  barricade + floor mattress). Ring is SQUARE 5.96x5.96m, mat top
  1.07m (the old procedural ring was rectangular 7.0x4.32m).
- Rope heights: no 2K26-specific values exist (arenaprofile stores
  opaque part hashes). Chosen above-mat [0.45, 0.90, 1.35]m, the
  midpoint of Def Jam Vendetta recomp [0.40, 0.88, 1.36] and TNA
  [0.508, 0.965, 1.422]; floor heights [1.52, 1.97, 2.42], top rope
  5cm below the 2.47m post top. To verify visually vs real 2K26.
- No textures in ANY 2K26 GLB (1 shared white default material;
  .mcd carries no textures — separate pass). Materials assigned by
  mesh-name prefix at load (dressRing2k26): mat #8aa8c8, ropes white
  #f5f5f5, posts chrome, pads RAW red #d21f2c, apron black. Checked
  against a real 2K26 RAW ring screenshot
  (refs/2k26ring/ref-raw-gamerant.jpg — GameRant Ringside Report #4):
  white ropes, black apron, light mat, chrome posts.
- Wiring (app.js, surgical edits only — the v8 layout lane edits the
  same files concurrently; snapshots app.js.pre-ring2k26.bak +
  index.html.pre-ring2k26.bak taken 2026-11-21 ~12:00 UTC):
  loadRing() replaces the bannon_ring.glb load; NO fitObject on the
  2K26 ring (real-scale metres); MAT_Y 0.9 -> matY() (1.07 for 2K26,
  0.9 legacy); Bannon re-seats via bannonBaseY on switch; legacy
  fallback if the 2K26 ring fails to load (session-only, not
  persisted); RING button (#ring-style, next to RESET CAMERA) cycles
  2K26 -> 2K26 LED -> LEGACY -> 2K26, persisted in localStorage
  (default 2k26). Apron wordmark: BANNON planes on all 4 sides of
  the cloth apron (panel face ±3.035, planes at ±3.06, 5.2x0.70m,
  y centre 0.56); LED variant carries BANNON screen textures.
- Verification: render_ring2k26.py (Blender 4.0.2, EEVEE, wrapper
  ~/workspace/.blender-libs/bin/blender) — cloth-wide VERIFIED by
  eye: square ring, light mat, black apron, 4 chrome posts, 3 white
  ropes/side, red pads at all 3 heights/corner, LED barricade around
  the ring. shot-ring.js (CDP driver) + make_sbs_ring.py (real 2K26
  vs creator side-by-sides) for the creator proof.

## v8 — layout tightening toward real 2K proportions (2026-11-21 ~06:49–07:45 EST)

Mars's v7 verdict: "kind of better, but get the layout cleaner and
more like the WWE games." v7 was ~60% of the way there — structure
right, panels ~2x too wide, text ~2x too big, header a heavy band,
preview squeezed. v8 is a layout/proportion pass only: no feature
changes, all v7 data kept (209 wrestlers, 55,410 slots, clip links).

- Panels narrowed toward the real ~26% width: MOVES 54%->34%,
  sub 40%->32%, slots 40/54%->34% both, subcats 28%->26%,
  finishers 56%->36%, browser list 56%->40%, roster 50%->40%.
  Width ratios vs real 2K now 1.2-1.5x (was 1.6-2.2x).
- Text densified instead of widening panels: rows ~44px->24px
  (2.84%h, real ~2.6%h), row name 12.5->11.5px, meta 10->9px,
  sec-titles 13/14->12/12.5px, footer 10.5->9.5px, glyphs 16->14px.
  Roster rows visible 9->11.
- Header slimmed: 44px->37px (4.4%h, real ~4%h), logo 26->20px,
  nameplate gradient darkened, crumb 10->9px.
- Preview gets more room on every screen: panels end at x64-70%,
  ring + Bannon own the right third and everything below the
  panels. Detail strip 19%->16.5% max-height (14.5% clipped EDIT).
- Browser: list/head/alpha/search 56%->40%, compare cards 96%->76%
  wide @ right 22%, confirm 14->12px. Count shows "1,559" when
  unfiltered, "N / 1,559" only when filtered (fixes the clip).
  Head buttons 24->20px. RESET CAMERA chip moved up (bottom
  88->175px) so it clears the compare cards.
- Render-only app.js edits: MOVES sec-sub shortened to slot count,
  roster sec-sub "SLOTS FILLED"->"FILLED", empty-category meta
  "NO MOVES YET"->"EMPTY", roster row sub-line promotion-only (the
  finisher always truncated to "Finisher: ..." — it still shows in
  the detail strip when a wrestler is selected).
- Cache-bust ?v=7 -> ?v=8 (index.html, 2 places).
- Verification: shot8.js (CDP, 390x844) full run 7 shots + 2
  re-shoots; side-by-sides shots/sbs8-*.png via make_sbs8.py;
  measured table MEASURED_GEOMETRY_V8.md. 5 bugs found + fixed in
  verification: detail-strip clip, "MATCH TY..." truncation,
  finisher-card wraps (name + role), browser head count
  wrap-then-clip, RESET CAMERA chip clipped behind compare cards.
  Plus the roster row-sub cleanup (promotion-only) found on the
  sbs8-5 review, and a ring wait added to shot8.js after a moves
  re-shoot caught the 2K26 ring mid-load (empty floor).
  One transient "ARENA UNAVAILABLE — 3D DIDN'T LOAD" on a moves
  re-shoot (arena GLB fetch under machine load; re-shot fine).
- Portrait floor (documented in MEASURED_GEOMETRY_V8.md): panels
  cannot hit real 26% width on a 390px phone without unreadable
  text — MOVES floor is ~34% ("CROWD INTERACTION" + badge),
  finishers ~33-36%, browser ~40%, roster ~40%. The remaining gap
  closes only in LANDSCAPE (844px wide: real 26% = 219px, clears
  every floor) — v9 step.
- Truncation accepted: 53/209 roster names elide (full name in the
  detail strip when selected); 53/65 visible browser rows elide
  long names (full name in the ADD card when selected). Moves /
  slots / finishers: 0 truncation.
- NOT deployed (parent holds deploy until the ring lane lands).
  NOT pushed yet: the ring lane edited the same three app files
  concurrently (app.js / index.html / styles.css, 12:07-12:15 UTC)
  — v8 edits verified intact in the merged tree (its backup was
  taken from the v8 tree; diff shows ring-only changes). The v8 PR
  must sequence after the ring lane's PR (or stack on it) — see the
  handoff note in the v8 report.
- Ring-lane note: re-shot frames show a magenta/pink floor area at
  the bottom of the frame (below the BANNON apron) that was grey
  in v7 — flagged for the ring lane, not verified, not a v8 issue.

## 2026-11-21 — CREATOR 2K26 ARENA (FleetCenter replaces the 2K19 arena)
- Follow-up task: the 2K26 extraction lane verified all 39 2K26 arena
  GLBs (48.8MB, 313 meshes, 516k tris; inventory
  ~/workspace/2k26-extraction/arena-glb-inventory.txt). The creator
  now uses the real 2K26 stadium shell + floor instead of the 2K19
  arena (2K19 stays as the load-failure fallback, procedural last).
  2K26 is modular arena-creator parts — no single arstadium/arfloor
  mesh — all in world coords with the ring at the origin, floor at
  y~0 (no -0.85 drop like the 2K19 arena needed).
- Assembler: assemble_arena2k26.py -> app/arena/glb/arena2k26.glb
  (110 meshes, 378,486 verts, 153,332 tris, 13.7MB):
  fleetcenter_new shell (64/71 kept), floor (14/15), titantron (2/4),
  header (20/21), curtain (4/5), wall_l/r (3/4 each).
  DROPPED: gi_blocker* x6 + Arena_GI_Blocker12 (GI light blockers —
  giant boxes that would render as walls across the bowl), GI_Proxy
  (floor + titantron lightmap dups), _caa_scroll x4 (coplanar screen
  duplicates), Curtain_Back (coplanar with the movie plane).
  Z-FIGHT FIXES (baked): floor is 3 coplanar layers at y=-0.03 —
  staggered 1cm lifts (_ar_ground18 as-is, _ar_ground022 +0.01,
  centre tiles +0.02, carpet +0.03); titantron + wall screens pushed
  0.02 toward the ring off their frames' front faces. Non-indexed
  FleetCenter meshes handled (indices generated). NOT in v1:
  modern_ceiling_lighting (74,928 tris — camera barely sees the
  ceiling), fence (37,102 tris, ramp-side), light fixtures, chairs
  (single templates), banners/signs (blank untextured; wmmr26_sign
  is WrestleMania-specific — wrong in a Bannon arena).
- Wiring (app.js): loadArena2k26() is the primary arena loader;
  dressArena2k26() assigns fresh materials by mesh-name prefix
  (seats, bowl concrete, rafters, glass, rails, floor, carpet,
  stage, truss, ropes; screens get the BANNON screen texture).
  Shell/bowl materials are DoubleSide — the shell may be wound for
  exterior viewing and the camera sits INSIDE the bowl. On 2K26 load
  failure it falls back to load2KArena() (2K19); finish2KArena is
  shared (fog 30-220, far 400, hide procedural).
- NO FAKE 2K BRANDING (Mars 2026-11-21 ~08:24, firm): the v7
  screenTexture2k drew "2K ARENA" under BANNON on every arena screen
  — REMOVED (BANNON only, re-centred). The RING button labels changed
  from "RING: 2K26 / 2K26 LED" to "RING: REAL / REAL LED / LEGACY"
  (factual source stays in code comments + this log, not on the UI).
- PINK FLOOR — FIXED + ROOT-CAUSED: the pink/magenta floor v8 named
  was the LED barricade panels' red emissive (0.25) washing pink
  under the creator's ~3.5x summed white lights — NOT the mattress
  (proven by hide-tests: mattress hidden, pink stayed; LED panels
  hidden, pink gone; pixel sample (140,85,105)). Fix: LED panels are
  now plain dark, no emissive. Mat deepened #8aa8c8 -> #6f93c0 (still
  renders near-white under these lights — correct for a RAW mat).
- HARNESS LESSONS: CDP Page.captureScreenshot hangs under load 25+
  (90s+ timeouts) — canvas toDataURL reads are reliable; rAF does
  NOT run in a backgrounded CDP tab, so camera moves set by eval
  never take effect unless the dump sets the camera position
  directly before rendering (fix-high/fix-corner were stale-camera
  duplicates of fix-default). verify-arena.js does both correctly.
- Blender render_ring2k26.py DIED after 1/6 renders (cloth-wide
  only, verified by eye) — EEVEE/llvmpipe under load 25. The
  creator harness is the primary proof now; Blender top/corner views
  are superseded by the in-app camera shots.

## 2026-11-21 (afternoon UTC) — LED screen UV fix, arena colour pass,
##   barricade-in-legacy, final verification
- LED SCREEN UVs — MEASURED + FIXED: the source `_movie_810` (LED
  apron) UVs span 0..4 in BOTH u and v (texture-atlas UVs) — with the
  default clamp that tiled the BANNON texture into unreadable strips.
  The titantron `_movie_823_Titan` spans u -1.75..1.75 (read only by
  luck — the middle 28% showed the texture); the header strips
  `_movie_830_StageH` span a small atlas region (u 0.026..0.35).
  FIX: `planar_uv()` in assemble_ring2k26.py re-maps screen meshes'
  UVs with a planar projection from their FINAL positions (u = longest
  axis, v = middle axis, both 0..1). Applied to: led_screen x4 (ring
  assembler), tron__movie_823_Titan + wallL/wallR__movie_830_StageR
  (arena assembler, new `planar_names` param on add_file). Header
  strips (18.7 x 0.26 m, 72:1 — no text could ever read) get a plain
  dark-red material instead of the screen texture (app.js
  dressArena2k26 hdr__movie_ branch). Both assemblers re-run; counts
  unchanged (ring2k26_led 49 meshes / 75,544 tris; arena2k26 110
  meshes / 153,332 tris).
- LED VERIFIED (verify-uv run 3, 15:25): "BANNON" reads crisp and
  clear across the full LED apron screen; the titantron now spans the
  full 19.5 m screen too.
- ARENA COLOUR PASS (the ~3.5x summed white lights wash every dark
  material toward light gray; same treatment as the mat): bowl
  #232428 -> #141518, glass #1a222c -> #0a0e14, rafters #101114 ->
  #080809, curtain #1a1a20 -> #0a0a0d. Verified in run 4 (15:38 /
  15:41): the ceiling and bowl now read as a dark arena with the lit
  ring popping; the floor stays clean (no z-fight stripes).
- TURNBUCKLE PADS — PINK -> RED: the pads read PINK at #d21f2c and
  still pink at #a01020 — under 3.5x light the red channel saturates
  while green/blue rise. Fix: #400a0e (very dark red, ~zero
  green/blue) renders as proper red. Verified in the final run (LED
  + default shots): pads read red at all three rope heights.
- BARRICADE IN LEGACY MODE: the legacy ring used to load bare (no
  barricade, no floor mattress) because ringFilesFor returned
  barricade: null for legacy. The barricade is ringside furniture,
  not part of the ring — it now loads in every style (the 2K26
  rectangle fits around the legacy ring). Diag proves it: legacy
  ringChildren 1 -> 2. Verified in the final legacy shot (16:09).
- HARNESS: the daemon restart killed the local server + Chrome twice
  in one session. Restarting Chrome with --disable-gpu leaves WebGL
  NULL (both webgl1 + webgl2) — initThree never runs and every dump
  fails with "canvas read failed". Working flags:
  --use-gl=angle --use-angle=swiftshader --enable-unsafe-swiftshader
  (no --disable-gpu). Verify WebGL with /tmp/webgl-test.js before
  any run. ALSO: pkill/pgrep with the literal "remote-debugging-port"
  in the same command line self-matches and SIGTERMs your own shell
  (AGENTS.md bracket-trick rule) — happened once here.
- LEGACY DUMP FLAKINESS: runs 3 and 4 both died after the legacy
  diag without writing the dump — the tab was exhausted after 3
  dumps + 2 ring switches. verify-final.js reloads the page before
  the legacy step (fresh tab) — the legacy dump wrote first try.
- FINAL VERIFICATION (verify-final.js, 16:09): all four views pass.
  default (cloth) — BANNON apron, white ropes, red pads, dark arena,
  BANNON titantron. high — full bowl, clean floor, BANNON titantron
  spanning the screen. LED — BANNON crisp on all four apron screens.
  legacy — procedural ring + 2K26 barricade in the dark 2K26 arena.
  Diags: ringChildren 2 in every style; arena 110 meshes / 153,349
  tris; procHidden true; arena2k26 true.
- SIDE-BY-SIDES: make_sbs_ring.py rebuilt (label overlap fixed —
  title shortened to "BANNON CREATOR", the sub carries the detail).
  shots/sbs-ring-arena26.png (default), sbs-arena26-high.png,
  sbs-ring-led26.png vs the real 2K26 RAW ring (GameRant Ringside
  Report #4). All three eye-checked.
- OPEN (not mine): the arena is UNTEXTURED — assigned colours, not
  game textures (textures pass = arena coordinator). Ceiling rig,
  fence, light fixtures, chairs, banners/signs not included in the
  creator arena (see the assembly notes above). The 2K19 arena is
  the load-failure fallback; the procedural arena is the last
  fallback; the procedural ring is the legacy option.

- DEPLOYED 2026-11-21 ~11:20 EST to /var/www/arcade/moveset/ (rsync
  --delete --checksum, --chmod flags). Live tree SHA-256 MATCHES
  local exactly (40a1f286...); 280 files, 46M (was 276 files / 24M
  at v7 — the +22M is the four 2K26 GLBs). All 10 URLs curl 200
  (index.html 3,764B, app.js?v=8 86,690B, styles.css?v=8 23,857B,
  all 4 new GLBs at exact sizes, 2K19 arena GLB still present as
  fallback, roster.json, legacy ring GLB). Cache-bust ?v=8 — this
  deploy carries the v8 layout (PR #229 held its app files for the
  ring lane) + the 2K26 ring + the 2K26 FleetCenter arena together.
  The two .bak snapshots were removed from the live server (kept in
  the workdir). VM disk 5.0G free at deploy time (the FitGirl unpack
  lane is burning ~300MB/min — the deploy went out promptly).
  Live: http://132.145.194.139/moveset/
