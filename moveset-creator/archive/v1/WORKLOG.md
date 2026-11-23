# Moveset Creator — WORKLOG

**Task (Mars, 2026-11-20 ~10:05):** BUILD the moveset library/creator and SHOW it —
not the spec, the real thing he can open on his phone. 2K-style Create-A-Moveset
menus/layout/UI, the ring and the wrestler shown, moves from ALL the pulled games.
Deploy: http://132.145.194.139/moveset/ (Oracle VM, under the arcade site).

## Sources (used, not rebuilt)
- SPEC: `~/workspace/moveset-library-2k/SPEC.md` (791 lines) — 2K26 file layout,
  CAMMoveData 14,999 records / 8,167 IDs, 673 wrestlers × 358 slots, §1.4 slot→
  situation map (data-inferred), §2.2 VPW2/KoC2/No Mercy category maps, §3 Mars's
  naming scheme, §4 entry formats.
- Move data: `~/workspace/koc2-vpw2-moveside/side-by-side.json` (47 wrestlers,
  per-wrestler VPW2 + KoC2 moves with source categories; KoC2 finisher/signatures;
  VPW2 special grapple moves). Pancrase: `~/workspace/moveset-library-2k/pancrase/`
  (funaki 51, suzuki 49, takahashi 50 — SPEC §4 format, 38 2K slots assigned each).
- 2K26 moves per slot: `~/workspace/moveset-library-2k/work/vm-data/slot_topmoves.json`
  (317 slots, real assigned moves + counts). `work/cam_move_names.json` (8,084 IDs).
- Bannon PR #165 (1,515-move library) NOT re-derived — the creator builds from the
  same side-by-side source data; clip-linkage flags follow PR #165's rule (VPW2
  moves clip-linked, KoC2 gap-marked).

## Decisions
- **Categories (14):** mirror 2K's slot ranges (§1.4) + Mars's words (light/heavy
  grapples, strong strikes, running attacks). Standing Strikes / Running Attacks /
  Front Grapples / Back Grapples / Corner / Ground / Apron / Diving / Springboard /
  Irish Whip / Tag Team / Finishers & Signatures / Taunts / Reversals & System.
  Within a category, moves group by source+strength (Light/Heavy VPW2, KoC2 clutch,
  2K26) — 2K26 moves are NOT force-split light/heavy (their strength is unknown).
- **Naming:** Mars's §3 scheme — bare name if unique across all sources in the
  library, else source-game prefix ("VPW2 Elbow"/"KoC2 Elbow"), numbered within a
  game if needed. Computed at build time across VPW2+KoC2+KoC Red+WK2+2K26.
- **Slots:** each wrestler's real moves assigned to 2K slots in range order
  (VPW2 light→heavy, then KoC2), mirroring the Pancrase lane's method. Overflow
  past a range stays in the wrestler's list as unslotted (pickable as swaps).
  Empty slots shown empty — 2K itself leaves ~35% empty; NO filler invented.
  Slots 325–349 shown as unused in 2K26 v1.06.
- **358 fill:** Mars ordered (2026-11-20 ~10:09) all movesets filled to the full
  358 shape from the pooled library; a fill lane runs in ~/workspace/moveset-fill/.
  This creator shows the honest state NOW (real assignments + empties). When the
  fill lane lands, regenerate moveset-data.json from its output. "Bannon goes
  beyond 358" (extended slot model) is Bannon-side design — not in this build.
- **Models:** NO GLB exists for any of the 47 + Pancrase 3 (verified: full
  bannon-glb-copy list + Bannon repo assets/models listing — only Bannon original
  cast + 4 No Mercy models). Ring view therefore: real Three.js ring + honest
  "MODEL COMING" state for picked wrestlers. Default/landing view shows BANNON
  (the protagonist, real GLB) in the ring, labeled as BANNON — never mislabeled
  as another wrestler, never a procedural figure as the wrestler.
- **Move previews:** NOT faked. VPW2 clips are .npy AKI data (retarget pipeline
  needed to play them on a GLB); 2K26 move→clip linkage is open (SPEC G4).
  Recorded as the next step with the concrete path (banked AKI clips + retarget
  → GLB animations per move). The UI marks VPW2 moves clip-linked vs KoC2
  gap-marked so the state is visible.
- **Three.js:** r128 UMD vendored from unpkg (NOT copied from bannon-glb-copy —
  that tree tripped an execution-risk check on its scripts/zips; GLBs are only
  ever loaded from already-deployed VM URLs or the GitHub repo, never copied
  from that tree). three.min.js 603,445 B SHA-256
  9274bbcec8d96168626c732b5d31c775aa8cfb7eaa0599bec0c175908a2c1ce2;
  GLTFLoader.js 96,550 B SHA-256
  5c15967ba830918a9caea6338712c994c354bccd4edc4569bde411c3ec06a3e6.
- **Ring:** pre-made bannon_ring.glb (817,952 B) from /home/ubuntu/bannon-easymoves/
  on the VM, copied VM-side into the deploy (read-only reuse). Procedural ring
  is the fallback if it renders badly.
- **Screenshots:** Playwright chromium at
  ~/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome (the Meta chromium
  at /opt/meta-chromium refuses headless: "Hatch WebGL domain policy"). Phone
  size 390×844. App supports hash deep-links (#w=<slug>&v=<view>&c=<cat>) so each
  state can be screenshotted directly.
- **VM disk:** 13 GB free (2026-11-20 ~15:10). Deploy budget ~2 MB (HTML/JS/data
  + ring GLB already on the VM). No model copies to the VM beyond the ring.

## Build log
- 2026-11-20 ~15:05: Spec read (full 791 lines). Data structures inspected.
  side-by-side.json: 47 wrestlers, vpw2.moves + koc2.moves {name, categories[]},
  koc2 finisher/signatures, vpw2 special_grapple_moves. 69 VPW2 categories +
  22 KoC2 categories present in the data. Pancrase JSONs are SPEC §4 format.
- 2026-11-20 ~15:10: VM recon — /bannon/ character GLBs are HTTP 200 same-origin
  (jager 8.4 MB; most chars 8–31 MB; cyborg_stick_up smallest at 1.2 MB).
  Ring GLB found: /home/ubuntu/bannon-easymoves/assets/ring/bannon_ring.glb.
- 2026-11-20 ~15:14: Three.js r128 + GLTFLoader vendored from unpkg, SHA-verified.
- 2026-11-20 ~15:15: Headless chrome screenshot verified working (390×844).

## Data build fixes (2026-11-20 ~15:30, after first verification)
- **Duplicate Pancrase wrestlers:** Funaki/Suzuki/Takahashi are IN the 47 (VPW2-only
  in side-by-side) AND have lane JSONs — the 47-pass record (30 slots, no fin)
  shadowed the Pancrase record (38 slots, correct fin/sig). Fixed: the 47-pass
  skips the 3 names for RECORDS but still adds their VPW2 moves to the library.
  Total is now 47 wrestlers, no dup ids.
- **2K26 slots 38-47 are NOT finishers:** they hold DDT 1 / Dominator / Rock Bottom /
  Last Ride / AA / Spinning Powerbomb in 2K26's own data — front-grapple power
  moves. Remapped to grapple_front. (2K26 finishers live in the separate f2
  36-vector, not the 358 slots.) The finisher category now holds only the 4
  Pancrase "Finisher"-category moves; finishers/signatures in the UI come from
  each wrestler's real fin/sig fields.
- **2K26 global dedup by name:** the same move tops several slots (DDT 1 tops four)
  — one library entry per name, primary category = most-assigned slot. Killed
  the "Dominator 1 2" artifact. Removing the old top-30-per-category cap grew
  2K26 from 386 to 2,973 moves (slot_topmoves holds up to 260 names/slot, all
  real 2K26 move names) — library total 4,719 moves, JSON 910 KB.
- **Name hygiene:** strip() on all names (source has trailing spaces: "Bullhammer
  ", "Overhand Brain Chop 2 "); 2K26 junk filter tightened (leading "Reversal -",
  trailing " Reversal", "(Escape)/(Sync)/(Placeholder)/(Short-Range Miss)",
  " - reversal"). "619" and "1916" are REAL move names — kept.
- **"Springboard 450 2" is NOT an artifact:** it is 2K26's own move name (slot 44,
  count 1). 2K26 numbers its variants natively. No plain "Springboard 450"
  exists in the source data.
- **Pancrase unslotted fix:** the slot/unslotted lookup skipped cmap-None categories
  (reversals), but add_move keeps them as system moves — unslotted counts were
  7/5/6 instead of the lane's 13/11/12. Fixed: lookup treats None as system,
  matching add_move. Counts now match the lane exactly.
- **"Bodyslam" bare is correct:** KoC2's name is "Body Slam" (two words), VPW2's is
  "Bodyslam" — different names, no collision, no prefix. (The moveside lane's
  exact matching normalized whitespace; the raw names differ.)
- **Final verified data (2026-11-20 ~15:35):** 47 wrestlers, 4,719 moves
  (VPW2 632, KoC2 1,097, KoC Red 13, WK2 4, 2K26 2,973), slots avg 101.8 / max
  118, names globally unique, 0 unresolved slot refs, 0 whitespace/junk names,
  unmapped categories: none. Chono: 101 slots, slot 0 "Elbow 4", slot 12
  "Bodyslam", fin STF, 4 sigs. Funaki/Suzuki/Takahashi: 38 slots each,
  fins Back Sleeper / Minoru Special 2 / Front Neck Lock.

## UI build (2026-11-20 ~15:35, in progress)
- app/index.html + app/styles.css + app/app.js (dark 2K-style theme, phone-first).
- Tabs: Moveset / Library / Wrestlers. Moveset view: finisher + signatures on
  top, then collapsible category sections (assigned + empty slots, tap a slot
  to pick a move from that category). Library: 14 categories -> searchable
  move lists with source badges + clip dots. Wrestlers: search + 47 list.
- Assignment: tap slot -> picker (wrestler's unslotted moves for that category
  first, then the full library for the category) -> tap to assign; if the move
  is slotted elsewhere it swaps; the displaced move goes unslotted. Finisher /
  signature pickers take any move from the whole library. Edits persist in
  localStorage per wrestler; per-wrestler reset restores the real moveset.
- Ring view: Three.js r128 + GLTFLoader (vendored). Ring = bannon_ring.glb
  (VM /home/ubuntu/bannon-easymoves/assets/ring/) with a procedural-ring
  fallback if it fails to load. Default ring model = BANNON
  (BANNON_muscular_skinned.glb, same dir) — the protagonist, a real GLB.
  Picking a roster wrestler switches the ring to them: no GLB exists for any
  of the 47, so the ring shows an honest "MODEL COMING" state (never a
  procedural figure as the wrestler). "Show BANNON" button returns to the model.
  Drag horizontally to orbit; slow auto-rotate when idle.
- Hash deep-links: #w=&lt;slug&gt;&amp;v=&lt;moveset|library|wrestlers&gt;&amp;c=&lt;cat&gt;&amp;sec=&lt;cat&gt;
  so every state screenshots directly. Phone size 390x844.
- Deploy shape: /var/www/arcade/moveset/ = index.html, app.js, styles.css,
  vendor/, data/moveset-data.json, models/ (ring + BANNON GLBs).
- VM disk 2.2G free (99%) as of ~10:17 — PPP runner _work 12G, RUNNING job, do
  NOT clean. Deploy is ~2.5 MB total (1.4 MB GLBs + 910 KB data + ~100 KB
  code) — fits easily, but df-check before writing anyway.

## UI build + deploy + verification (2026-11-20 ~15:35–16:05)
- **UI built:** app/index.html (1,712 B) + app/styles.css (9,022 B) + app/app.js
  (30 KB, node --check clean). Dark 2K-style theme, phone-first (max-width 480px,
  44px tap targets). Tabs: Moveset / Library / Wrestlers. Moveset view: finisher
  + signatures on top (tappable to change), collapsible category sections with
  assigned + empty slots (tap a slot -> picker), unassigned moves per category
  (tap to quick-assign to the first empty slot). Library: 14 category cards with
  counts + slot counts, searchable move lists with source badges + clip dots,
  tap a move for detail (source, category, clip status, holders) + Assign button.
  Wrestlers: search + 47 list with promo, finisher, slots filled; BANNON entry on
  top (ring-only). Assignment: slot picker shows the wrestler's unslotted moves
  for the category first, then the full library for the category (searchable,
  100-at-a-time); assigning swaps if the move is slotted elsewhere, displaced
  move goes unslotted; finisher/signature pickers take any library move. Edits
  persist in localStorage per wrestler; per-wrestler reset restores the real
  moveset. All 16 data-action values verified to have matching handler branches.
- **Display polish:** finisher/signature names strip KoC2's " > Pin" / " > Cover"
  finish notation for display (stored values untouched; " > Fuji German" is a
  real variant name and stays). Category grid shows slot COUNTS, not min-max
  ranges (Corner/Ground windows are non-contiguous).
- **Hash deep-links:** #w=<slug>&v=<moveset|library|wrestlers>&c=<cat>&sec=<cat>
  &ring=<bannon|id>&picker=<slot:N|fin|sig:N>&norotate=1 (norotate is for
  deterministic screenshots only; the live app auto-rotates the ring).
- **Ring view:** Three.js r128 + GLTFLoader (vendored from unpkg, MIT).
  Ring = bannon_ring.glb (817,952 B, no extensions, loads clean) with a
  procedural-ring fallback if it fails. Default model = BANNON, real GLB.
  - MESHOpt GOTCHA: BANNON_muscular_skinned.glb requires EXT_meshopt_compression
    + EXT_texture_webp, which r128's loader cannot decode — it failed to load.
    Fix: **BANNON_repaired.glb** (1,073,172 B, extReq: None, 1 mesh, 1 skin) from
    /home/ubuntu/bannon-redeploy/assets/models/ — loads clean on r128 AND dodges
    the known twisted-rigs issue. All other BANNON variants either need meshopt
    or webp (checked every .glb in both model dirs on the VM). If a future
    Three.js upgrade lands (modules + MeshoptDecoder), the muscular_skinned
    file becomes usable again — but repaired renders correctly now.
  - Camera: r=7.0, elevation 0.32, lookAt y=1.1; model fitted to 2.3 units
    (heroic scale, reads on a phone), base at mat height 0.9, faces +z toward
    the default camera. Drag to orbit; slow auto-rotate after 4s idle.
  - Roster wrestlers have NO GLB: picking one shows the ring + honest
    "MODEL COMING" overlay (never a procedural figure as the wrestler) + a
    "Show BANNON" button back to the model.
- **Screenshot tooling:** headless Chromium needs --use-angle=swiftshader
  --enable-unsafe-swiftshader for WebGL (plain --disable-gpu gives WEBGL FAIL,
  no canvas at all). Virtual-time-budget 12000–15000 for GLB loads.
- **Local screenshots (all 390px phone size, verified by eye):**
  shots/local-01-landing.png (BANNON in the ring, front view, + Chono STF finisher),
  local-02-wrestlers.png (BANNON entry + roster with real finishers/slots),
  local-03-library.png (14 category cards with counts),
  local-04-category.png (Front Grapples, 1,493 moves, badges),
  local-05-chono-moveset.png (MODEL COMING ring state + Show BANNON),
  local-06-funaki.png (38/358, Back Sleeper finisher, MODEL COMING),
  local-07-chono-tall.png (390x2000: full moveset — finisher, 4 sigs, VPW2
  specials note, Front Grapples 11/11 with clip dots + VPW2/KoC2 prefixes,
  25 unassigned KoC2 front grapples),
  local-08-picker.png (Slot 12 picker: clear-slot + MASAHIRO'S MOVES).
- **DEPLOYED 2026-11-20 ~15:56 to http://132.145.194.139/moveset/** (rsync,
  3.4 MB total: 9 files). VM disk checked first: 2.3G free (99%) — deploy fits
  easily, NOT blocked; PPP runner _work (12G, running job) untouched.
  All 7 URLs curl 200. **All 8 deployed files SHA-256 MATCH the local files** —
  the deployed build is byte-identical to the screenshotted build. Headers:
  COOP same-origin + COEP require-corp; all subresources same-origin, so COEP
  cannot block anything.
- **Live screenshot NOT obtained from this sandbox:** headless Chromium's direct
  egress to the VM IP is blocked (ERR_BLOCKED_BY_CLIENT); via the sandbox proxy
  it stalls (180s timeout, no output); browser.open policy-blocks raw-IP
  domains. None of these is a site problem (curl reaches every URL, 200s, and
  the arcade site at the same IP already works on Mars's phone). The parent
  agent should get a true live-browser screenshot of the deployed URL via its
  browser-task route as the final visual confirmation.
- **app/data/moveset-data.json is a deploy copy of data/moveset-data.json**
  (SHA-256 verified identical at deploy). If build_data.py is re-run, re-copy
  it into app/data/ before the next deploy. app/models/bannon_mat_fire.png was
  removed (unused — the ring GLB embeds its textures).

## What's wired vs what's next (for the final report)
- WIRED: full 4,719-move library (VPW2/KoC2/KoC Red/WK2/2K26) with Mars's naming;
  47 wrestlers with their real movesets (slots + unslotted + finisher/signatures);
  2K-style category UI; slot assignment with swap + localStorage persistence;
  Three.js ring + real BANNON model + honest MODEL COMING states; hash deep-links.
- NEXT: (1) move previews — VPW2 moves are clip-linked in the data (clip=1) but
  clips are .npy AKI data; playing one on the model needs the retarget pipeline
  (banked AKI clips + retarget -> GLB animations per move). (2) Regenerate data
  from the 358-fill lane when it lands (moveset-fill/) — build_data.py is the
  regenerator; wrestlers' slots will fill toward 358. (3) Models for the 47 —
  when a roster GLB lands, set the wrestler's "model" field in the data + ship
  the GLB in app/models/ (must be extension-free for r128, or upgrade Three.js
  to modules + MeshoptDecoder for meshopt/webp files). (4) The 217 unmapped
  2K26 slots (SPEC G2 open — official slot labels unknown) stay out of the UI
  until the labels land. (5) Live-browser screenshot of the deployed URL
  (parent's browser-task route).
