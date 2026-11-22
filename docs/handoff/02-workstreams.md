# Workstreams (2026-11-22 ~10:15 EST)

Status key: **DONE** = merged to `muse/web-upgrade` (or otherwise complete).
**RUNNING** = a lane is live. **OWED** = ordered, no live owner or not started.
**BLOCKED** = gated on something in `04-blockers.md`.

## DONE — merged to `muse/web-upgrade`

### Engine / playability
- **Freeze fix — PR #316 MERGED** (entry 63). try/catch around BPHYS.step; verified
  live in the v3 playtest (203/203 injected throws caught). Workdir:
  `~/workspace/bannon-movement/fix/` (FREEZE_FIX.md, FREEZE_INVESTIGATION.md).
- **Movement v1.0.11 — PR #303 MERGED** (entry 48). Fighters get up 5.4s BEFORE the
  bell (was 13s after). Brick-only, +2,736/−0.
- **Ring assembly — PR #312 MERGED** (entry 78). Rings built per 2K26's own assembly
  data + per-show Bannon branding/colors; harnesses 304/304 + 68/68; 12 renders
  look-checked. In-game verification owed after redeploy. Workdir:
  `~/workspace/bannon-ring-assembly/`.
- **Showcase match — PR #291 MERGED** (entry 44). Toxin vs Locomotive; entrances play,
  paint wear works, pin + tapout declare, winner screen. Workdir:
  `~/workspace/bannon-showcase-match/`.
- **Weapons + physics — PR #273 MERGED** (entry 66). 59 real 2K26 weapons (gate PASS
  + propconfig for 41/59, field meanings UNPROVEN), ladder finishers reconstructed
  (2K25 was the last WWE game with them), physics replacement (BANNON_MOVEMENT.js
  v1.0.9 ForceBased PD motor law + BANNON_ACTIVERAGDOLL.js v1.0.0; gravity −30→−9.81;
  Euphoria evidence: Endorphin LE 2.7.1 + Morpheme Runtime 5.2 SDK obtained
  READ-ONLY). Live in-game verification owed. startGrab wrap bug FIXED (commit
  bc9c6933 — wrapGrabs assumed a defender argument the real functions never take, so
  grapple-docking was dead on arrival). Workdir:
  `~/workspace/bannon-weapons-physics/`.
- **Customization engine — PR #306 MERGED** (entry 68). BANNON_CUSTOMIZE brick v1.1.0
  (kill switch, no UI — arcade owns EDIT screens): part swap, colors, logos (uncapped
  layer stack), face paint (31 real VPW2 designs), name, height, weight, face/body
  sculpt, body blends, registerProvider. Parts/hair provider fall-through FIXED.
  Harness 129/129; proof 11/11 stages on real GLBs. Honest limits: donor chest panel
  can sit inside a much larger target's chest; thigh-top gaps on broad targets; paint
  sits under beard mesh; sculpt has nothing to drive on 2K26 models (no morph
  targets). In-game verification owed after deploy. Workdir:
  `~/workspace/bannon-customization/`.
- **Arena systems — PR #317 MERGED** (~05:59). BANNON_ARENA_SYSTEMS brick: real 2K26
  ceiling rig + light heads (zero new real lights), real 2K26 chairs instanced at
  every near seat, fans shifted so buttocks land ON seats, physics on 2K26's own bone
  rigs (mat dent/bounce, apron flex, rope rebound). Harness 104/104.
- **2K arena program — PRs #225 (ropes), #260 (ring kit, harness 68/68, 17 TEXTURED
  real-2K26 GLBs), #266 (crowd, 63/63) MERGED.** #266 SUPERSEDES #177 (procedural
  crowd — Mars rejected it).
- **Crowd faces — PR #283 MERGED** (entry 50). Real 2K26 head textures from
  bakedfile01.cak (64 files, all 14 Audience bodies; BC7 _nrm — B channel is a
  non-normal scalar ~110, Z reconstructed from X/Y, G flipped for glTF). C_00 wears
  C_00_h0_color + C_00_h0_nrm. Workdir: `~/workspace/bannon-crowd-faces/`.
- **Crowd chair render — DONE 2026-11-21 ~20:49.** Faced C_00 seated IN the real 2K26
  chair (front + 3/4, eye-checked PASS). Workdir:
  `~/workspace/bannon-crowd-chair-render/`.

### Models / rigs / conversion
- **Canonical converter fix — PR #264 MERGED** (entry 45). The 2K skinning fix (ZYX
  root cause, pal>512, top-4 weights, gate A7). Canonical converter = PR #221 + later
  permanent fixes (3b 2K22 skin blocks, 3e pal guard, 3f .mdl 28B, skinning ZYX, 3h
  BONE-variant; 3i BONE-variant detection 2K22–2K24 + R8 fallback + palette cap 2000
  — PR #296). **PR #313's "union converter" was STALE** — coordinator merged mcd.py
  as OURS (it would have regressed the 3-variant detection + BLENDINDICES skin path
  + OOM cap). Always diff a PR's converter against the LIVE head.
- **Waves 3a–3i — ALL MERGED** (#222 3a, #221 3c, #251 3d, #259 3b, #265 3f, #246 3g,
  #269 3h, #296 3i). Wave 3i: 31 models, 8 new characters (Husky Harris, Ryback, Skip
  Sheffield, Bray Wyatt ×11, The Fiend ×3, Luke Harper, Brodie Lee, Trevor Lee).
  Brodie repair root cause: merged GLBs carry EIGHT influences per vertex
  (JOINTS_0 + JOINTS_1) — repairs must process BOTH sets (repair_yobj_skin.py).
- **Locomotive rig — PR #302 MERGED** (entry 60). 7 attires on 2K26's real 175-joint
  rig; real No Mercy moveset (98 moves); match verification 6/6 (incl. THE DERAILMENT
  finisher). Workdir: `~/workspace/bannon-locomotive-perfected/`. **Label note:**
  lanes called this "perfected" — Mars ruled 2026-11-22 ~08:49 that NOTHING is
  perfected until HE says so (his bar: side-by-side vs real 2K26 footage).
- **Toxin rig — PR #315 MERGED** (entry 79). Sting model on the 2K26 rig, 7 attires;
  `vector` joint-0 weight defect root-caused + fixed (strip + redistribute, 1,662
  verts/attire); 166↔175 AnimIT mapping RESOLVED (clip hashes = FNV-1a 64 of bone
  name; AnimIT 166 is a strict subset of universal 175; 9 extra = face joints).
  Strike showcase delivered (5 strikes, video 12.87s). Workdir:
  `~/workspace/bannon-toxin-perfected/`.
- **Batch A — PR #308 MERGED** (entry 75). 8 characters get real models as MAIN
  defaults: Crux, Vince M ×3, Captain Unity ×3, X-Kid ×2, Agent Canuck, Machine
  Tiger, Billy Gunn, Cold Frost. Workdir: `~/workspace/bannon-pull-batch-a/`.
- **Hunt-72 — ALL 6 PRs MERGED** (#293 D2 ×5, #295 Zenith+Hammer, #310 Batch C ×10,
  #311 celebs ×4 stand-ins, #313 unblocked-5, #314 D1 ×18; 44 of 59 characters in).
  15 NOT landed (Trump + Rihanna browser-blocked, PRETTY_FLACKO unwired, D2 remainder
  12). Joe Hendry correction: the "Joe Hendry 2K26" file is actually Xia Brookside —
  NO Joe Hendry model in hand. Workdir: `~/workspace/bannon-hunt-72/`
  (COORDINATOR.md + per-batch dirs).
- **Tilt fix — PRs #337 + #338 MERGED (~09:43).** All 44 hunt-72 characters re-rigged
  onto the fixed 2K26 rig and re-rendered in a real 2K26 idle. The tilt was
  render_posed.py's FAKE pose (shoulder X +0.6, thigh X −0.5, spine Z +0.3 ≈17° on
  ONE spine joint; pick() grabbed ONE arm + ONE leg). **The idle is frame 1355/1361
  of Entrance 8407** — a real 2K26 standing frame, NOT a dedicated idle clip (none
  exists among the 97 landed; a true idle may exist in the unconverted 8,321 — when
  it lands, regenerate `tools/mcd2glb/idle_pose_2k26.json` + re-cut renders). Iron
  Tusk shoulder pinch fixed (v7 smooth falloff); Raja blue skin preserved (reskin
  catch). KoC2 residual spike spread 0.097–0.127m (sub-visual); VPW2 gaps inherent.
  11 render_posed.py copies existed; the 10 display-pose copies now throw a hard
  RuntimeError pointing at the fixed repo script. Workdirs:
  `~/workspace/bannon-idle-rig-fix/` + `~/workspace/bannon-idle-rig-koc2-celeb/`.
- **Deform fix — PR #333 MERGED (~09:08, merge cbcc3746), VERIFIED LIVE ~10:03.**
  See `01-state-of-the-game.md`. Workdir: `~/workspace/bannon-model-deform-fix/`.
- **Camera fix — PR #335 MERGED (merge d82585d2, ~09:17), DEPLOYED to v3.** Broadcast
  reframe, tron z-fight, real mat, real ref. Lane still verifying (see RUNNING).
- **Audio — PR #336 MERGED (merge c1ad11da, ~09:27).** Real 2K26 samples — crowd
  beds, hits, pops, 10 entrance themes. Not yet live (head moved past the deploy).
- **Roster entries — PR #334 MERGED (~09:10, merge e1bf3fac).** Roster 59→79 (19
  book characters + Ronye). **Alias catch:** the 4 book-count alias rows were in
  `src/modules/canon_model_alias.js` but the DIST's inlined alias brick was still the
  stale 23-row version — the module fix never reached the live engine; PR syncs the
  brick to 34 rows. THE_AERIALIST fixed RICOCHET→OSPREAY per Mars's split ruling.
  The 20 have NO roster_movesets.json entries (archetype defaults cover them);
  movesets owed (7 have real 2K26 charIds, 13 have none). Workdir:
  `~/workspace/bannon-roster-entries/`.
- **DLC/persona — PRs #309 + #289 MERGED** (entries 76/77). Retro AJ Styles (4 Chep
  2K23 attires, June '02 new default, fixed converter) + DLC moveset index (130
  chars; only S1 + Joe Hendry confirmed DLC). Retro Jeff Hardy ~2000 in PR #262
  (re-converted via #330). PENTA '26 (slot 613) + Blanka 26 (slot 299) downloaded,
  conversion + wiring owed. Workdir: `~/workspace/bannon-dlc-personas/`.
- **Jay-Z graft — PR #276 MERGED** (entry 67). KRAY_Z + RONYE wired (Kray-Z = "The
  Dynasty", label "The Wildcard"). Kray-Z's GLB re-converted via #330.
- **39-GLB pre-#264 re-conversion wave — DONE via #330** (bone-twist fix + full
  re-conversion, merge 4e346de3).

### Data / movesets / pull-ins
- **673 movesets — PR #329 MERGED** (merge 31aded41). Full CharMoveSetDataTable
  decode landed.
- **AnimIT full-bank mapping — PR #340 MERGED** (merge dafa8b1c). Every 2K26 move
  resolved to its clips (the full 8,321 bank — Mars's ~08:59 mapping order).
- **Arena + crowd + creation data part 1 — PR #343 MERGED** (merge b91f33bf, current
  head). ArenaData, PropsSets, crowd defs, Create-A-Show menus, entrance lists, CAS
  screens.
- **Pull-in packages — ALL 6 MERGED** (entries 69–74): #304 WH creation-suite (1,968
  files; 9 template GLBs are MB-Lab bakes, AGPL-3.0 per WH records — MPFB2/CC0
  re-bake is a follow-up), #301 WH grappling physics, #300 PPP + M-Hero physics, #299
  morph systems, #298 hair/texture, #307 moves + retargeting. Plus #294 (NM + 2K19 +
  WMXIX) + #297 (Wrestling Empire decompile port) MERGED (entries 58/59). Workdir:
  `~/workspace/bannon-pullin-all/` (STATE.md).
- **Moves — PR #278 MERGED** (entry 54). moveset_2k26_index.json (33 chars, 51
  charIds) + moveset_priority.json (294 chars). PR #288 (index gap: Nakamura 630,
  Tozawa 707, Jamal 1301, D-Lo 1328) MERGED (entry 55).
- **Decrypted wiring — PRs #255/#257 MERGED.** SDB text, 14,440 parts, 97 AnimIT
  clips, Island content. **#255 → #257 wiring follow-up still owed.**
- **Main→web-upgrade port — 6 PRs MERGED** (entries 34–39: #280 p-systems, #281
  p-moves-b, #282 p-moves-a, #284 p-bios, #285 p-residual, #287 p-engine). 3,728
  files, 0 dropped. Record: `~/workspace/bannon-main-port/PORT_LOG.md`.
- **Canon splits — PRs #290/#292 MERGED** (entries 56/57). Ospreay IS The Aerialist
  (Ricochet split out, own character, name TBD); Logan Paul keeps The Algorithm
  (Theory split out, name TBD); Chyna her own character (name TBD). Melissa =
  Stephanie with Chyna-type build via morph (PR #268). **Melissa key ruled ~05:48:
  MELISSA_KENNEDY is THE key — fixed + merged as PR #318.**
- **Canon rulings — PRs #286 (Anaconda), #318 (Melissa), #319 (Why-line) MERGED
  ~05:58–06:00.** Tenzan = ANACONDA (Mars ~05:47). Workdir:
  `~/workspace/bannon-canon-rulings/`.
- **Titan split — DONE ~18:59 2026-11-21.** Abyss + Great Khali standalone (names
  TBD); Titan = Crevice only.
- **Book count — DONE 2026-11-21 ~22:24.** 168 characters across Books 1–7. Report:
  `~/workspace/bannon-book-count/COUNT.md` + `game/book_persons.json`
  (machine-readable 168-entry table).
- **Canon audit — DONE 2026-11-21 ~18:10.** Report:
  `~/workspace/bannon-canon-audit/REPORT.md`.
- **Gap audit — DONE 2026-11-21 ~18:20.** ~11% wired (strict count: 729 source files
  literally loaded). Report: `~/workspace/bannon-gap-audit/`.
- **Model count + hunt — DONE 2026-11-21 ~18:48.** 93 real models on web-upgrade +
  25 in open PRs = 118; 72 procedural-only. Report:
  `~/workspace/bannon-model-count/COUNT.md` + `HUNT.md`.
- **Newer-models hunt — DONE 2026-11-22 ~08:55** (arcade lane). All 209 wrestlers
  surveyed; 52 have a newer-model path; **44 mods downloaded + verified (1.59 GiB)**
  into `~/workspace/joemashups-pull/sources/pwm-free/`. **The three era looks Mars
  named DO NOT exist as mods** (young short-haired Nakamura, KoC2-era Vader 2004
  gear, Black Tiger red scorpion tights) — all three must be BUILT. Manifest:
  `~/workspace/koc2-newer-models/newer_models.csv` + `deepdive.md`.
- **Preview clips full bank — LIVE 2026-11-22 ~02:42** (arcade side). 4,831 clips at
  /var/www/arcade/moveset/data/previews/ (1.4GB). Record:
  `~/workspace/preview-clips/DEPLOY-FULL-BANK.md`.
- **Claude pickup — DONE 2026-11-21 ~21:15–21:26.** Main verified still a27baf73;
  deploy re-triggered (run 44975565389, success); live link verified HTTP 200.
- **Disk landing — DONE 2026-11-21 ~20:55.** packs/ + bannon-upgrade landed
  (Bannon PR #279 + WWE-2k-repo PR #1, 1,220/1,220 blobs verified on BOTH repos;
  PR #277 NO CAPS change). ~2.90GB freed that session.

## RUNNING (lanes live as of ~10:15 EST)

- **44-mod landing lane** (agent 2fd05a4b, spawned ~09:50). Converts the 44 downloaded
  mods (45 wrestlers) via the canonical converter, wires each as FRONT/default attire
  (KoC2/VPW2 kept as later attire, 3JS dead last, Tripo #1 still ahead), renders in
  the real 2K26 idle, PR + MERGE under Mars's explicit authorization scoped to this
  landing (~09:48). Black Tiger mask-only skipped (build stands). Extreme Invitational
  Pack extras (Mike Awesome, Trent Acid, Sabu) convert too. Workdir:
  `~/workspace/bannon-newer-models-landing/`. When it reports landing PRs/branches,
  flag them to the arcade chat (they wire converted GLBs into the creator's front
  attires + re-render portraits).
- **Camera-fix lane** (agent e6c67c7c). #335 merged + deployed; lane still verifying
  (ring_mat GLB fail, ref white-mannequin check, dark apron object, menu nits,
  Locomotive moveset registry entry, stop /health polling). Do NOT hand Mars a link —
  it reports to the parent.
- **Working-game coordinator** (agent 0148c7dc). Mars's order ~05:49: 2K26 combat
  wired first like a modded 2K26, then Lyra + all other games 100%, then custom
  mechanics on top. Children: (a) 2K26 combat wiring — RUNNING (retargeter live
  playtest + batch-convert 97 AnimIT clips, BANNON_REACH shoulder regex fix — name
  must END in shoulder/arm + L/R no underscore so J_Shoulder_L/R never matches,
  punch scale clamps 0.78, restore VULNERABLE includes idle+walk and/or non-ragdoll
  `down` exit); (b) physics reconciliation — RUNNING (ONE physics: fold v1.0.11
  get-up outcomes into the #273 future); (c) other games 100% — DONE ~08:12
  (PRs #321/#322/#323 open, see `06-open-prs.md`); (d) custom mechanics — NOT
  SPAWNED, gated on (a) playing (docs/controls_and_mechanics_spec.md +
  `~/workspace/bannon-controls/CONTROLS_SPEC.md`); (e) Lyra scoping — DONE ~06:01
  (UE5 M3 disk-blocked ≥45G); (f) HEAL quarantine investigation — SPAWNED ~10:04
  (see `01-state-of-the-game.md`). Workdir: `~/workspace/bannon-working-game/`
  (STATUS.md). **Mars's bar for "perfected" is side-by-side vs real 2K26 footage;
  video proof must include the side-by-side, never label anything "perfected."**
- **In-game defects (Mars ~10:11, replying to the deform-fix shots) — working-game
  coordinator owns, fix the 2K26 way, show Mars again fixed:** (1) models
  stretch/expand like a balloon during movement (dynamic — #333 covered static
  proportions only); (2) fighters stand in T-pose instead of the real 2K26
  idle/movements; (3) a white blob floats between them (verified in m02/m21) and
  fighters walk through each other (no collision); (4) entrances aren't separate —
  both in the ring at once (verified in m20), 2K26 entrances are one at a time; (5)
  m22: winner menu + SKIP ENTRANCES/TAP TO SKIP coexisting (UI state confusion).
- **Full-2K26-pull coordinator** (agent caf340f3). Mars's order ~05:56: pull in ALL of
  2K26 and wire it up 100%. #329/#330 merged. Workstreams: PERSONA (2000s Matt Hardy
  for Mokk Gnarly, 2000s Jeff Hardy for Jett Gnarly; survey all 40 persona groups/102
  charIds; don't duplicate PR #262's retro Jeff or the refresh-queue Matt mods);
  DEFORM (fix body-shape bending using 2K26's OWN code — #333 is interim); MAPPING
  (all 8,321 AnimIT clips resolved — #340 merged); UNPACK (fg-02 when disk fits;
  run.mcd pulls for in-stock models the moment any Tier 4 CAK lands: Nakamura 630,
  Vader 337, Muta 1117, Tozawa 707, D-Lo 1328, Jamal 1301 + 7th per
  newer_models.csv); CAW part-names 404 fix (engine wants
  assets/creation/wwe2k26-caw-part-names.json, tree HAS
  wwe2k26-caw-parts.named.json 3.4MB). **100% unpack target added ~10:06** (fg-03
  sound + fg-04 exe now in scope). Workdir: `~/workspace/bannon-full-2k26-pull/`.
- **Crowd + arena coordinator** (agent 3c801dc9). Mars's order ~05:47: ALL crowd →
  2K crowd, seated in audience NOT on ramp (harness asserts zero crowd in ramp
  volume); full Create-A-Show + Create-An-Arena for all book shows (AWE/JPCW/NWC).
  Builds on merged #266/#283/#312/#317. PRs open: #324 (book shows), #328 (crowd
  placement), #332 (all 14 crowd bodies). Workdir:
  `~/workspace/bannon-crowd-arena-program/`.
- **Era-attires program — DONE 2026-11-22 ~10:11 (PRs open, in the merge sweep).**
  The three era looks built on modern models (NO mods exist): Nakamura young
  short-hair on 2K26 stock 630; Vader 2004 gear on stock 337; Black Tiger (ALL
  versions) on 2K26 Eddie Guerrero stock. Reference: Dimma "KENTA 2003" 2K19. PRs
  open: #331 (Vader), #339 (Black Tiger), #342 (Nakamura — includes the reusable
  apply_era_look.py tool), #344 (pipeline doc). Workdir:
  `~/workspace/bannon-era-attires/` (STATUS.md).
- **Raja / NOAH Nakamura swap (Mars ~10:11–10:13).** Raja Ascendant's default swaps
  to the NOAH Nakamura (2K23 pack, most recent NOAH model) with the KoC2 look built
  on top — hair + facial hair in the KoC2 color + silver pants/orange boots attire.
  **Blue skin HELD:** blue is canon for Raja but NOT applied until Mars decides —
  default is normal skin; the blue reskin is demoted to a later attire. **Source
  clarified:** the current Raja/Nakamura model is KoC2 (~2004), NOT VPW2. Landing
  lane converting NOAH first; follow-up lane applies the era look via
  apply_era_look.py (PR #342's tool).
- **John Ford face/hair fix lane** (spawned ~10:14). Mars ~10:11–10:14: the face
  texture reads as a five o'clock shadow goatee (mustache shaved) + the hair came out
  blonde — Mars LIKES both. He wants the cause explained, the FIXED version as
  default, the messed-up version saved as a variant he can get back to, and the parts
  (blonde hair, facial-hair face texture) as separate swappable creator parts in the
  exact spot (manually placeable by him). Mars will do the customization edits himself
  in the creator (or together later). Workdir:
  `~/workspace/bannon-john-ford-fix/`.
- **Model-gap lane** (agent fe7cdbe9). Every character still missing a model gets one,
  incl. the 25 one-scene Book 5 victims. Gap list from `~/workspace/bannon-book-count/`
  + hunt-72 remainder 15 + procedural-only roster chars. PR #341 open (The Dogg, Jett
  Gnarly, Luna Gnarly, Chief Red Cloud). Canon-first sourcing: 2K26 stock/persona →
  mods → other games → CAS build → Tripo LAST. 112 FALLBACK = CAS build only AFTER
  the arcade wider search reports back. 4 new-roster characters tracked as pending
  (don't hunt, no invented names). Workdir: `~/workspace/bannon-model-gap/`
  (GAP_LIST.md, BROWSER-QUEUE.md).
- **2K26 full model audit lane** (agent 11d6a910, spawned ~10:01). Mars's order: audit
  ALL 2K26 models/personas/hidden — who-can-be-who, every unnamed used (name Mars's
  call, numbers, moveset; refs + staff too). Starts from bf01/bf02/bf50 catalogs +
  PR #234's 936 charIds; grows in waves as CAKs land. **Standing reporting
  requirement: hidden finds get reported to Mars** (running log in workdir).
  Workdir: `~/workspace/bannon-2k26-model-audit/` (HIDDEN_FINDS.md).
- **Merge sweep** (new coordinator run, spawned ~10:08). Mars's order: "don't hold any
  work hostage — get it all pushed and merged clean into main." Sweeps all open PRs
  vs `muse/web-upgrade`, merges everything clean, surfaces Mars-only blocks. Workdir:
  `~/workspace/bannon-merge-coordinator/` (MERGE_LOG.md — extend, don't restart).
- **Raw-push driver** (restarted 2026-11-21 ~11:08, pack.window=0). Verify batch-006
  lands on BOTH repos. Records: `~/workspace/bannon-2k26-raw/LANDING.md`.
- **Disk cleanup round 2** (coordinator spawned ~10:03). Mars's order: move everything
  to repos + clear disk, incl. the /home/hatch tree. Clear-after-verified; live lanes'
  workdirs off-limits; no git commands in fresh clones; data-API route for binaries.
  Workdir: `~/workspace/disk-cleanup-round2/`.
- **Arcade-side lanes (awareness, not Bannon-owned):** round-2 hunt (00c33d8d,
  `~/workspace/newer-models-round2/` — older 2K stock, deeper free search, multi-
  version sets, mask-removal + morph tools, reference image packs, Tripo inventory,
  new-roster hunts); pre-extracted 2K26 hunt (spawned ~10:06,
  `~/workspace/2k26-preextracted-hunt/` — GitHub repos + releases first, modding
  communities, archive.org, file hosts, mapped against blocked Tier 4 CAKs); full-
  sweep coordinator (bc699515); KoC2 full-color drivers (relaunched ~02:42) + deploy
  cron `koc2-fullcolor-deploy-finish-2` (fires 04:30 EST; never deploys partial).

## OWED — ordered, no live owner or not started

- **Tripo wire-up — NO LIVE OWNER.** Original lane b472e927 is gone from the agent
  list (verified ~09:47). Tripo wiring waits on the round-2 inventory (labeled list +
  tier ladder); when it lands, spawn a fresh lane (or steer the gap lane) applying the
  Tripo #1 rule. Cain Elias's 2–3 Tripo models first.
- **Ospreay moveset — 0 moves**, none in any held game. The Aerialist's registry entry
  is Ricochet's real 2K26 moveset (charId 822) — Ospreay's own entry is empty.
- **Moveset verification:** 158 unchecked + 21 unclassified need 2K26-moveset
  verification; MoveSetPatch.jsfb not decoded; no real 2K26 moves pinned into 358
  slots yet (move-variants pins staged in `~/workspace/moveset-variants/staging/`).
- **Refresh-mods conversion wave (queued):** Big Boss Man, Boogeyman '05, Vader RAW
  '12, Eddie Guerrero '04 (on disk in pwm-free/); Matt Hardy V1, Matt Hardy TNA '26,
  Hollywood Hogan Halloween Havoc '98, Mark Henry NOD (NOD source dead; 2K24
  replacement gutted — Breezus '96 PWM 10916 vs Kanetaru PWM 9759 pick pending with
  Mars, arcade-side).
- **DLC follow-ups:** convert + wire PENTA '26 (slot 613) + Blanka 26 (slot 299) —
  files in `~/workspace/bannon-dlc-personas/hunt/downloads2/`; download + convert
  Drive-folder mods (Trish SS2000 id 14355, Jade '26 id 14589) + 2K25 DLC finds
  (Earthquake, Cardona, La Parka, Bigelow, Pagano); browser/Discord lane for
  Danhausen 2K26 (Mega blocked) + Cody WM42 re-fetch; Chep AJ 2007–2023 attires —
  resume truncated RAR with `curl -C -` if wanted; resolve Joe's j.gs links (TNA
  '03/'08); web search Jelly Roll.
- **GTA downloads (browser task, owed retry):** list in
  `~/workspace/bannon-direct-downloads/gta-urls.md` — Will Smith ×5, Trump Pack +
  Elon Musk (Darth Elgor), Travis Scott real archive (NOT the 130-byte stub; also ASAP
  Rocky stand-in), Ryu Hayabusa, Momiji, Ospreay MediaFire. Verify every download ON
  DISK by size + hash (skill `~/workspace/custom-skills/verify_downloads_on_disk/`).
- **Hunt-72 browser/Discord follow-ups (generic subagents cannot do these):** F1
  gta5-mods Trump pack (file 74203, 26.7MB); F2 Sketchfab Rihanna (free account); F3
  Meshy Young Thug ×2; F4 gtaall Young Thug SA skin; F5 Fortnite extraction lane for
  Rocky (FModel ~30GB+, NOT local VM); F6 Discord ask for chunkyyaboi's Rocky ped
  (Mars's call; F5 outranks); F7 Travis Scott GTA retry (Ze-Krush 3.0.0) — needs
  Mars's approval to retry. D2 queue: Hayabusa 2K26 mod (PWM + Smacktalks +
  JOEMASHUPS Discord) #1; Warhol searches; luchador twins; Thinker STL mirrors
  (MyMiniFactory 207764, Cults3D 515876) + Wikimedia retry; PWM search Misawa/Kobashi
  last check.
- **Integration + small owed:** wire #255 into #257; src/dist drift ~2,920 lines
  (reconcile lane); BANNON_FRONTEND MODEL cycler follow-up; v3 verification for
  #260/#266; ONE unified gate (A0 + A5/A6 + painted-face 75% + .mdl names + A7 — TWO
  lanes added an "A7", renumber; wave 3i INTENTIONAL_REMOVED; **NEW gap: joint-0/
  `vector` weight not caught by A7** — toolchain owner; hunt-72: A3 head-in-body
  check, A1 passes 0-joint GLBs, converter same-name dedup drops Chris Bey vest body
  + earring, A4 misses it); Anderson goatee fix (Titus 2019 same class); WWE-2k-repo
  PR #1 merge; api_push.py defensive fix (TypeError at PR-print); repair_skin.py into
  yobj_to_gltf.py (toolchain owner); fold vector-strip into the canonical converter;
  converter doesn't read BLENDINDICES/BLENDWEIGHTS (inject_paige_skin.py is the
  workaround); Nakota KoC2 GLB owed to KoC2 lane (koc2-roster-romanized.json index 14
  of 363); generator bonemap drift (Spine2 assert vs J_Chest — guard in PR #302; DLC
  lane patched local copy only); timestep mismatch (Rapier 1/60 vs BPHYS 1/120);
  world rebuild on persistent throws (~60 consecutive); Rapier upgrade from 0.14.0
  (long-term); CHOKESLAM-position delivers fail to release in 20s; ringToss never
  unlinks; pre-existing library drift (~260 lines — JSON has rows HTML lacks: CM Punk
  ×8, Edge 2K19 pack, Roman WM41, Ospreay 2K19s — reconcile lane).
- **V3 in-game verification (gated on fixes + redeploy):** ring #312, arenas #260/#266,
  waves 3b/3d/3e/3f/3h + Ronye + Kray-Z + wave 3i's 31 models in real matches; #264's
  fixed models driving in a match; submission tapout hp=0 winner-declare bug (same
  class as pin fix; retest on real phone); weapons/physics #273 live check; CUSTOMIZE
  #306 in-match check; C1 smoke (BANNON_WH_PHYSICS.status()/selfTest(), real-match
  grab + submission) + phone playtest; C2 Rapier 0.14.0 check + Jolt vendor file +
  three-mesh-bvh + face-paint PNGs (Jolt + three-mesh-bvh now in open PR #323);
  MPFB2/CC0 re-bake.
- **UE5 / Lyra:** Milestone 2 DONE (GenerateProjectFiles finished, UBT built). M3
  disk-blocked (≥45G). Lyra adaptation map (LYRA_ADAPTATION.md) is part of
  milestone 5. Workdir: `~/workspace/unreal-engine/` (PROGRESS.md is the program
  state). Lyra clone was deleted ~05:34 UTC to free space — re-clone at milestone 5
  (mhvnsnt/Lyra main 6ad14d622459). Lyra fork EngineAssociation 5.3 vs engine 5.8.2
  MISMATCH (5.3 → 5.8 upgrade is the path; no upstream 5.8 Lyra).
- **KoC2 full-color deploy:** drivers relaunched ~02:42; deploy cron fires 04:30 EST;
  never deploys partial. KoC2 on Mars's phone was a black screen at 0 fps; a fix with
  download timeouts, retries, and an on-screen diagnostics box is deployed — his
  retest is still pending.
- **Misc:** Daz Genesis pull needs Mars's Daz account; look direction owed for
  Cierra/Nexus Prime/Brisk CJ/Blue P6 + final Cassian look (Mars's call); Marquis
  ideal Tripo3D version (Mars's call); Iron Tusk shoulder pads (Hawk.pac u_acce is the
  spiked COLLAR — LoD pads need another source or a build); VPW2 trio joint-gap limit
  in #314 (~3–4cm, inherent); Wrestling Empire DepotDownloader needs Mars's Steam
  password or skip; Scott Hall VM cleanup
  (/home/ubuntu/mega-downloads/Scott Hall by Jeb.rar 248MB); qBittorrent PIDs 111901
  + 119774 DO NOT touch; downloads sequencing (2K25 v128 → DODI 2K26 → GameDrive, one
  at a time).

## Questions pending with Mars (do NOT re-ask resolved ones)

- Wave 3i canon names (8): Husky Harris, Ryback, Skip Sheffield, Bray Wyatt, The
  Fiend, Luke Harper, Brodie Lee, Trevor Lee — real names are working labels (asked
  ~22:01 2026-11-21). Keep both identical Grix Brodie attires or drop one (same
  message).
- Canon names TBD: Chyna, Austin Theory, Ricochet, Miz (default ruled '09), Abyss,
  Great Khali — AND the new-roster four (Manik/Suicide, Drago, Mil Muertes/Ricky
  Banderas, John Morrison — real names as working labels, Mars's call only).
- Book-count flags: The Velocity (epithet vs person), The Showstopper (= Hall Nighter
  vs hybrid), Beast Mortos (part of El Toro vs own), The Guardian (own person vs Cody
  Callahan). Canon audit: Terry Funk (own character or Mangle attire?), Warhol/Rodin
  (own or forms of Repetition/Thinker?).
- Bannon default model: change engine default from BANNON_rigged.glb to
  BANNON_repaired.glb? (unconfirmed).
- 50G disk target: pause downloads or lower target?
- Animation: L/R mirror ruling + verdict on German Suplex proof videos + 4 perfected
  videos (arcade side eye-checking) before full re-run (~8–9h).
- Ronin collision (#149 El Samurai "Ronin" vs original RONIN). Iron Tusk mapping
  conflict (mapping_481 #140 Iron Blaster/Ike Cannon, UNDECODABLE, not Mars-
  confirmed; book points at Hawk, PR #313 attach).
- Older open calls: Chainmail vs Chainlink spelling; NFS Unbound sourcing (ASAP
  Rocky); Tekken 5 ISO (his disc only route to Devil Within); Finxsse ruling (Eddie +
  Brock style basis); hidden-25 photos repo or local-only; PAT rotation ×2 (token in
  bannon-verify-and-complete/lanes/w6-wmxix/w6_push.sh:8, never pushed); PR #203
  rename list; Cascadeur Indie ~$19/mo; Ricochet 1.962m bind vs 1.75m real — roster
  height policy; wave-3 placeholder defaults (AJ Styles 2002–05 TNA, Anderson 2014–16
  Bullet Club w/ hair, Nash Diesel '94–95, Rock Rocky Maivia '96–97, Jericho Y2J
  '99–01, Steiner '93–94, Cactus WCW/ECW '91–94, Titus PTP 2012–15, Sting Wolfpac
  '97–98 primary, Benoit WCW/ECW '95–99, Farooq Nation '96–97, Bradshaw Justin "Hawk"
  '95–97, Chyna DX '97–98, Matt Hardy Team Xtreme '99–01); controls spec §9 questions;
  D3 (Urban Reign all 1,151 moves or subset) + D5 (move names verbatim or renamed);
  11 JOEMASHUPS name proposals + 9 UNCERTAIN (do NOT hunt until he rules); Gary Venus
  middle name (Arthur per Wikipedia rule); Theory GLB variant; arena mapping + 53
  move renames + XIX mapping; storage unit size; GPU rental ~$0.35–0.50/hr; Oracle A10
  quota (needs PIN + work phone + state); taunts rest-or-cost + botch knob;
  DepotDownloader-from-Steam for 2K26 (conflicts with his "2K26 NOT from Steam, do NOT
  buy"); creator PR landing (muse/creator-2k26-ring) needs his visual confirmation;
  Donny Jr. key rename (RONALD_SLUMP_JR everywhere); move-variants push (11 files
  staged, needs 3 approval cards while he's watching); crowd bodies Discord ask
  (TRIBUTE server) — his call. PPP runner listener PID 575324 — stopping is his call.

**RESOLVED (do not re-ask):** Tenzan = ANACONDA (2026-11-22 ~05:47; #286 amended +
merged; #319 Why-line fix). Melissa = MELISSA_KENNEDY is THE key (~05:48; #318
merged). V3 deploy go-ahead GIVEN ~05:44 (deployed ~06:25). Oracle password reset:
explained ~06:53 — MOOT since lock lifted ~07:04. Archive purge victims: ANSWERED
~09:23 (models for all). 44-mod landing: ANSWERED ~09:48 (CONFIRMED, lane running).
