# 2K26 BOLT-IN — CREATION (stream 5)

**Branch:** `muse/2k26-boltin-creation` · **PR:** TBD (vs `muse/web-upgrade`)
· **Date:** 2026-11-20 · **Base:** `muse/web-upgrade` @ `2bf2c80`
· **Companion PR:** #203 (modes/menus/settings/HUDs, same stream)

Mars's directive (2026-11-20 ~22:22): the **complete** 2K26 creation system
100%, then **beyond** it — every model editable, even the ones 2K26 locks
down — plus our tools and every other game's creation parts folded in on top.

## What landed

| Area | Files | Notes |
|------|-------|-------|
| CAW payload (2K26) | `assets/creation/wwe2k26-caw-catalog.json`, `src/data/caw2k26.ts`, `tools/caw2k26/decode_jtables.py`, `tools/caw2k26/README.md`, `docs/2K26-CAW.md` | Copied verbatim from `~/workspace/bannon-2k26-caw/payload/` (verified, not landed before this PR) |
| Creation brick | `tools/bricks-2k26/BANNON_2K26_CREATION.html` | `window.BANNON_2K26_CREATION` — CAS hub, unlock, 6 new sliders, hair, attire, other creators |
| Append script | `tools/bricks-2k26/append_bricks_creation.py` | Appends the creation brick only; real markers (see the #174 marker-bug note in the modes doc) |
| Registries | `assets/creation/wwe2k26-creation-unlock.json`, `assets/creation/bannon-creation-parts-other-games.json` | The unlock table + the other-games parts record |
| Docs | `docs/2k26-boltin-creation/{2K26-BOLTIN-CREATION,UNLOCK,COMMUNITY_SOURCES}.md` + `img/` | This doc, the unlock doc, the community-sources record, proof screenshots |
| Tests + harness | `tools/2k26-boltin-creation/{test_bricks.cjs,harness.template.html,build_harness.py,harness.html,shoot.cjs}` | Node VM test (stubs incl. GNM/DNA/CAW_FRONT/bindEditTarget); Playwright shots at 412×915 |
| Addendum (ONLY modification) | `docs/CREATION_SUITE.md` (+2 edits: §5 2K26 bullet + status-table row) | Everything else in this PR is a new file |

## 2K26 creation — what's in (complete list)

- **54 CAS part categories**, all landed with Bannon section/view/target
  mappings (24 attire, 12 body, 18 face) — from the catalog.
- **24 CAS menu screens** mirroring the real `CAS_Screens.jsfb` layout
  (onboarding, persona, body template, height/weight, body, body blocks,
  face, face texture, skin, attire overview, color parts, parts placement,
  custom images, gimmick, paybacks, attributes, personality, abilities,
  skills, hit-point ratio, statistics, personal info, import, full-body
  painting). Each screen names its engine route or its pending reason.
- **Official limits** (200 CAW slots, 40+ body templates, 40 body layers,
  60 attire layers/slot, 4 attire slots, 2,000 image slots, two-tone hair,
  body + face morphing) — from 2K's own Ringside Report.
- **12 body-morph regions** — the 6 Bannon already had, plus the **6 NEW
  sliders** (back, buttocks, armsUpper, armsLower, legsUpper, legsLower)
  that write real DNA shape keys and restyle the bound fighter live.
- **31 hairstyles** (the engine's `HAIR_LIST`) + two-tone hair + the
  GOATEE/MUSTACHE/SIDEBURNS facial-hair categories.
- **Other creators routed from one door:** arena (PR #188's
  `BANNON_CREATE_ARENA_2K26` when present, else the engine arena hub),
  show (PR #188), moveset (`openMovesetLib`), Create-A-Move
  (`openCreator` / `btnHubMoves`), entrance (`BANNON_ENTRANCE_EDITOR`),
  the engine's own creation suite router.

## Beyond 2K26 — the unlock

See [UNLOCK.md](UNLOCK.md). In short: 2K26 locks hairstyle, face morph,
body morph, attire parts, facial hair, and gender/NPC/attributes on its
in-game models. Bannon unlocks all six — the editor opens on **any** model
(stock, community mod, or ours) via `bindEditTarget` → sculpt editor →
GNM Face Lab → DNA save. No CAW slot needed; stock models edit in place
and save as DNA recipes.

## Other games' parts (folded in)

- **No Mercy** — mesh-pool index in the repo (3,570 entries); 2,700 OBJs
  referenced in `mhvnsnt/wwe-wrestler-models` under `no-mercy/models/`;
  No Mercy rigs already ride as attires.
- **XIX** — catalog in the repo (2,690 rows); meshes still on the ISO.
- **MDickie** — the DNA system IS the MDickie-style editor (procedural
  bodies, MDickie base bodies, palette + attire + morph authoring).
- **VPW2 / KoC2** — moves only in hand; no edit-part inventory. Pending,
  nothing claimed.

## Pending (honest, with reasons)

| Item | Reason |
|------|--------|
| Part names/counts per category | The jtable FlatBuffers decode needs Mars's approval to run on the pulled `.jsfb` files (decoder landed, not run). partCount stays null until then. |
| Custom images upload + 2,000-slot library | No image pipeline in the engine yet. |
| Paybacks + hit-point-ratio | No Bannon equivalent yet. |
| Body paint / face paint / makeup layers | Need the jtable part names. |
| VPW2/KoC2 edit parts | No inventory in hand. |
| No Mercy part identification | Most mesh-pool entries are unlabeled; no identity guessed from a file id. |
| GLB morph-target coverage for the 6 new sliders | The DNA keys write on every model; a GLB only morphs where its own morph-target set matches. The 2K26 universal-rig morph mapping is a follow-up. |
| Model GLBs | **Not wired in this PR** — the 119 flipped-UV GLBs (render-fix lane, PR #198) stay out until re-converted. Models are data/references only. |

## Proof

Node tests: `tools/2k26-boltin-creation/test_bricks.cjs` — **43/43 PASS**
(stubbed engine surfaces incl. GNM/DNA/CAW_FRONT/bindEditTarget).

Screenshots (412×915, look-checked) — **12 total: 9 harness + 3 real-engine**
(local-append capture; the brick loads live in the real engine in 52 s and
its `status()` reports all 11 hooks — bindEditTarget, openGnmFace,
openCawFront, openMovesetLib, openCreationSuite and modelSources live; DNA /
applyHair / restyleFighter show false only because the `file://` capture
breaks the engine's own THREE load and those script blocks never run —
all three are verified present in `BANNON_v150.src.html` by grep: BANNON_DNA
10 hits incl. `save(name, f)` at line 6797, applyHair 4 hits, restyleFighter
6 hits incl. its definition at 6708. Same pre-existing caveat as the modes
PR's real-engine shots. The real-engine unlock picker falls back to
`BANNON` because the roster never initialized in the broken `file://`
engine; the harness shot shows the real roster picker):
- `img/creation-hub.png` — CAS hub
- `img/creation-unlock.png` — Edit ANY Model (the unlock)
- `img/creation-cas.png` — the 2K26 CAS menu layout
- `img/creation-body.png` — body morph, incl. the 6 new sliders
- `img/creation-face.png` — Face Lab screen
- `img/creation-hair.png` — hairstyles + facial hair
- `img/creation-attire.png` — attire slots + categories
- `img/creation-othergames.png` — other games' parts
- `img/creation-creators.png` — other creators
- `img/realengine-creation-hub.png` — CAS hub in the real engine
- `img/realengine-creation-unlock.png` — the unlock in the real engine
- `img/realengine-creation-body.png` — body morph in the real engine

## Rename note

Create-A-Superstar → **Create-A-Wrestler** (proposal, see the modes PR's
RENAMES.md). The brick uses Create-A-Wrestler throughout.
