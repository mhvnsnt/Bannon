# LOOK, FIX, THEN PROVE IT — Bannon rule (boss order 2026-12-14)

Boss's words (photo, 2026-12-14 12:23 CST): *"You can make all of them
public, man, for whatever they need that helps the work and gets the
GitHub actions. Like, I honestly don't need any of them private. They can
be public. Like, we need to get everything going smoothly, bro. Whatever
needs to be done."* Plus: document everything broken in the game with
screenshots; put a "look, fix, then prove it" rule in AGENTS.md and the
handoff docs for every agent; make the repos public and turn on the live
build; finish the slim BANNON plan so new work can land (repo too big to
take pushes); **no rewriting the big Bannon repo's history without the
boss's yes.**

This file is the local master copy. Landing it into Bannon `AGENTS.md` +
handoff docs is a browser/Actions job for the parent lane (repos now
public per main chat) — until that lands, every agent working Bannon
follows this copy.

## The rule

1. **LOOK first.** Before touching a system, look at it running — live
   build on screen, not code, not comments, not old reports. Screenshot
   what it actually does today. Code comments in this game have claimed
   "live" for systems that were flags, and "todo" for systems that
   existed (GAMEPLAY_AUDIT B7/B12). The screen is the truth.
2. **Document broken, with the screenshot.** Every defect found goes on
   the broken list below (or its successor) with: what the boss/player
   sees, evidence (file/line or count), and a screenshot slot. No defect
   lives only in chat.
3. **FIX the root, in the same motion.** A noted shortfall inside
   already-ordered work gets worked automatically (boss law 2026-12-14
   10:11 CST) — never parked as an "honest note." Fix the cause, not
   the symptom; check the FULL checklist for that system before
   presenting (do-it-right-first-time law).
4. **PROVE IT on screen.** A fix counts done only when shown working in
   the live game: screenshot for state, **video for motion**. Menu
   loading is not proof. Logic tests / `node --check` / stub harnesses
   are pre-proof, labeled as such. Partial or substituted work is
   labeled PARTIAL/SUBSTITUTE in the headline, shortfall first — never
   a footnote confession.
5. **Handoff carries the proof.** Every handoff states: ordered /
   delivered / verified-how (with the screenshot/video) / shortfalls
   and their disposition (being worked, or the named blocker outside
   the order). A deliverable without its proof shot is not delivered.
6. **Placeholders die first.** MODEL UNAVAILABLE, blocky stand-ins,
   grey-slab crowds, yellow-slab tables: when the real asset exists in
   the repos (it usually does — 60 real 2K weapons sat unpacked while
   the builder used KayKit), wire the real one. Never substitute
   without labeling it SUBSTITUTE in the headline.
7. **No history rewrite, no silent deletions.** Slimming happens by
   moving work to sibling repos / the playable pack (see
   SLIM_BANNON_PLAN.md), add-only by default, deletions named and read
   back before any commit. Rewriting Bannon history needs the boss's
   explicit yes first.
8. **Public is fine.** Boss authorized public repos for Actions/live
   build smoothness (2026-12-14). Still never commit credentials,
   tokens, or secrets; public does not change that.

## Broken list (2026-12-14, from GAMEPLAY_AUDIT.md + MODELS_SKELETONS_AUDIT.md)

Status key: FIXED-LOGIC = patch built + logic-proven, on-screen proof
still owed. OPEN = not fixed yet, being worked in priority order
(GAMEPLAY_MODELS_PLAN.md). Screenshot slots live in `proofs/` beside
this file; a slot is filled only by a real capture from the live build.

### Gameplay

| # | What the player sees | Evidence | Status | Screenshot slot |
|---|---|---|---|---|
| B1 | AI never pins, submits, or uses finisher — AI can only win by KO, no near-falls against you | GAMEPLAY_AUDIT B1; BT has no finish nodes | FIXED-LOGIC (gameplay_patch.js merged into mspawn.html) | `proofs/B1-ai-pin-count.png` + `proofs/B1-ai-tapout.mp4` — steps: GAMEPLAY_PROOF_STEPS.md #2, #3, #7 |
| B2 | Submission does ~1% damage; AI never retreats/breathes, fights at full aggression to 0 HP | HP pool ~10,000 vs −120 dmg, retreat at hp<28 (B2) | FIXED-LOGIC (thresholds rescaled to %) | `proofs/B2-ai-retreat.png` — GAMEPLAY_PROOF_STEPS.md #6 |
| B3 | Can't win by submission in a normal match | Finish only in SUBMISSION type (B3) | FIXED-LOGIC (tap-out finish both ways) | `proofs/B3-tapout-normal-match.mp4` — GAMEPLAY_PROOF_STEPS.md #3, #4 |
| B4 | Slow boot / fixes land on the dead copy — whole systems duplicated ~35.8k lines apart | WALKOUT/ENTRANCE_SEQ/ROPES/startFight ×2 (B4) | OPEN (dedup = biggest boot/FPS win; needs boot+match proof after) | `proofs/B4-boot-after-dedup.png` |
| B5 | Thumbtack/vehicle hits throw mid-damage, KO check never runs | applyDamage null attacker (B5) | FIXED-LOGIC (guarded; counter in stats) | console shot `proofs/B5-null-attacker-console.png` — GAMEPLAY_PROOF_STEPS.md #8 |
| B6 | Triple Threat / Four-Way / Royale: extra wrestlers fight off-screen | Camera frames fighters[0]+[1] only (B6) | OPEN | `proofs/B6-multiman-camera.png` |
| B7 | HARDCORE/ANYWHERE/TABLES/TLC/CAGE menu types play as plain 1v1 with a label | Flags, not systems (B7) | OPEN (wire Ladder/Tag bricks or honest menu) | `proofs/B7-matchtype-menu.png` |
| B8 | HUD says "DQ ON · COUNT-OUT ON" but neither is enforced — stall outside forever | No count-out/DQ caller (B8) | OPEN | `proofs/B8-countout.png` |
| B9 | Finisher undiscoverable (MOD+SPECIAL at 100, HUD flashes at 98); plain SPECIAL is a free big strike | B9 | OPEN (AI side FIXED-LOGIC; player prompt/meter gate open) | `proofs/B9-finisher-banner.png` — GAMEPLAY_PROOF_STEPS.md #5 |
| B10 | Touch buttons are PlayStation glyphs (□ ✕ △ ○), not A/B/X/Y; no gamepad at all | B10; `gamepad` count = 0 | OPEN | `proofs/B10-touch-abxy.png` |
| B11 | Everything runs 80% fast vs tuning (SIM_PACE = 1.8) — "animations too fast" | B11 | OPEN (verify intent on screen) | `proofs/B11-pace-video.mp4` |
| B12 | Internal status docs contradict code (todo vs live) — can't be trusted | B12 | OPEN (this list replaces them; verify each system by looking) | n/a — doc defect |
| B13 | Dead/placeholder code: BANNON_ENTRANCES ×2 zero callers, retarget "NOT IMPLEMENTED", MODEL UNAVAILABLE fallbacks | B13; placeholder×591 | OPEN | `proofs/B13-model-unavailable.png` (before) |
| B14 | 8 of 21 match types "(soon)" — Tag, Ladder, Gauntlet, I Quit, Casket, Inferno, Stretcher, King of the Pit; no Cell/Chamber/WarGames/MITB; Royale is 6-man KO, no over-the-top | GAMEPLAY_AUDIT §3 | OPEN | `proofs/B14-soon-menu.png` |
| B15 | Entrances: correct order on paper, longest history of silent failure | §1/§6; comments L98800+ | OPEN — prove on screen before claiming | `proofs/B15-entrance-walkout.mp4` |
| B16 | Phone perf: ~2 fps recorded, pixelRatio 2 + soft shadows + bloom start high, 169 intervals, 12 MB / 188,940-line HTML every load | §4 | OPEN (perf default-down + B4 dedup) | `proofs/B16-fps-phone.png` |

### Models / skeletons / clips

| # | What the player sees | Evidence | Status | Screenshot slot |
|---|---|---|---|---|
| M1 | Puppet motion only in pack build — zero move clips were packed while code fetches ~973 + AnimIT hashes | MODELS audit headline; clip paths table | PARTIAL: clips batch 0+1 (80/80, clips01.zip) packed 2026-12-14; ~25 batches remain (CLIP_PACK_BATCHES.md) | `proofs/M1-real-clip-suplex.mp4` |
| M2 | Grip never closes (0/2,828 frames) — finger curl poses the hidden puppet, never GLB finger bones; dead `grapple`/`clinch` state names | MODELS §3 | OPEN (pose GLB fingers from grab/grabbed/deliver) | `proofs/M2-grip-close.png` |
| M3 | No contact IK — hands don't land on the opponent in grapples/suplex | `contactIK` = 0 hits | OPEN (hand-target registry + two-bone solve) | `proofs/M3-suplex-contact.png` |
| M4 | 8 of 92 fighters have NO skeleton; MAIME listed "rigready" with 0 joints — picking her can't play clips | MODELS flags 1–2 | OPEN (rig or relabel static; SOMBRA_NEGRA 20.7 MB unrigged/unreferenced) | `proofs/M4-maime-picker.png` |
| M5 | STICKUP_HQ 81.8 MB = 43% of models folder, phone-load risk; 15 dead pre-repair twins packed alongside wired ones | Flags 3–4 | OPEN (swap/compress; drop twins from pack, named deletions) | `proofs/M5-load-time.png` |
| M6 | 9 plain-22 fighters (GOLEM/KAGE…) have no fingers — can never grip/fist/claw | Family B | OPEN (fingers at source or accept mitten, labeled) | `proofs/M6-golem-hands.png` |
| M7 | Only ONE true 2K26 rig (ATLAS_VANCE 175 joints); 2K26 clips bind rig2k bodies only, retarget to 58/22-joint roster still pending | Families; ANIMFIX v1.4 in game vs #631 v1.5 collision | OPEN (resolve ANIMFIX collision before landing either) | `proofs/M7-2k26-clip-on-roster.mp4` |
| M8 | 639 referenced models not packed (419× 2k26, 111× 2k19…) — 2K library extracted but unwired | MODELS §2; UNPACKED_RETAIL_QUEUE | OPEN (wiring sweep, slim plan) | `proofs/M8-2k26-wrestler-in-ring.png` |
| M9 | Unnamed `bone_10…19` chains on all 69 Mixamo-58 models — unposeable by name | Flag 5 | OPEN (name or strip at export, source-floor) | n/a — export defect |
| M10 | Weapons were blocky KayKit while 60 real 2K weapons sat unpacked in repo | WEAPONS_INVENTORY.md | PARTIAL: 16 packed + placed (banners confirmed); render proof FAILED — black canvas/WebGL in cloud browser 2026-12-14 | `proofs/M10-2k-table-ladder-kendo.png` |
| M11 | Crowd pale/blocky, grey-slab shirts (tint never wired); tan rectangles on tron; fighters dark | CROWD_FIX2.md | PARKED by boss 2026-12-14 (sidetrack — gameplay first); real faces/skin proven, shirts grey | `proofs/M11-crowd.png` |
| M12 | M Spawn builder: tray/place/share-link work; placed table was huge yellow slab, then dark, then flat orange | Proof runs 2026-12-14 | PARTIAL: catalog now real 2K weapons (34 cards); on-screen render proof owed (M10) | `proofs/M12-builder-place.mp4` |

### Proof infrastructure

| # | Defect | Evidence | Status | Screenshot slot |
|---|---|---|---|---|
| P1 | Cloud-browser WebGL black canvas + GitHub Pages rate limit ate the weapons proof (placements confirmed by banner/hash, models not seen) | Browser run 2026-12-14 11:45–12:20 CST | OPEN (one combined proof load: weapons+gameplay+clips; no rapid reloads) | `proofs/P1-combined-proof.png` |
| P2 | Repo too big for pushes (101.58 GB verified earlier; boss figure 150–160 GB unverified by connector) — new work can't land smoothly | UNPACKED_RETAIL_QUEUE headline | OPEN — SLIM_BANNON_PLAN.md; public repos + Actions now authorized | n/a |

## How a proof shot gets taken (every agent, every fix)

1. Load the live build ONCE (Pages rate-limits rapid reloads; wait
   ~5–10 min if limited). Note build/version shown on screen.
2. Do the exact steps tied to the defect's slot above (gameplay:
   GAMEPLAY_PROOF_STEPS.md; builder: mspawn/PROOF_STEPS.md).
3. Capture screenshot (state) or video (motion) showing the fixed
   behavior AND the surrounding game (ring, HUD, fighters) — a cropped
   banner alone is not proof.
4. Save to the slot path, update the row's status to PROVEN with date,
   and put the shot in the handoff to the boss. If it still fails,
   the row stays OPEN/PARTIAL and the failure shot is saved too —
   shortfall first, worked automatically, never footnoted.


## RESEARCH EVERY BLOCKER (boss law 2026-12-14)

Companion rule, full text: `RESEARCH_EVERY_BLOCKER_RULE.md`. Every
issue/blocker/shortfall on the broken list above (and anywhere else)
triggers the same loop: **research → top industry-standard free 2026
ways → apply automatically in the same motion → prove on screen →
log it so it is never repeated.** "Blocked / can't / waiting / honest
note" is never a final status and the same blocker is never repeated
to the boss without new research, a new attempt, or its proof. Only
boss-only calls escalate: real money, a tap/passkey/code,
irreversible moves (e.g. history rewrite), or real game decisions —
stated once, plainly, with researched options. Missing decoder/tool,
machine too small (disk/RAM/runner), repo too big, unknown format:
agent work — research the free standard route (worked examples: the
.pac decoder and the big-machine routes, in the rule file), smoke-test
the smallest unit, wire it in, prove it per the screenshot/video rules
above. If route #1 fails, route #2 starts automatically. Applies to
Muse (all chats/subagents/crons), Claude Duet/Savi, and every repo
(Bannon, Bannon-play, XXXSL, Breakbones, Western Heart) via AGENTS.md
+ handoffs — landing checklist in `RESEARCH_EVERY_BLOCKER_RULE.md`.
