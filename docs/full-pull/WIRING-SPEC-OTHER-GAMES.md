# Wiring Spec — Other-Games Payloads → Bannon `wwe2k-wireup`

**Bannon branch:** `wwe2k-wireup` @ `55ec872` (sparse checkout at
`~/workspace/bannon-glb-copy/Bannon`). All target paths below were verified
to exist on that branch. **This lane stages only — the wiring lane does the
single branch update.** Do NOT push from a sparse checkout (western-heart
NO-SPARSE-COMMIT LAW applies by analogy: verify the tree before any commit).

## Bannon target map (verified on-branch)

| Target | What it is |
|---|---|
| `assets/moves/bannon_move_library.json` | 150-move library: grapples 48, dives 22, submissions 19, strikes 29, ground 12, pins 6, taunts 8, positions 6. Entries are metadata (`name/pos/mode/from/style/deliver/power/desc`) — no clip pointer in the entry itself. |
| `assets/moves/clips/*.json` | 973 single-performer clips: `{"dur", "keys": [{"t", "bones": {"J_Hips": {"rx","ry","rz"}, …}}]}` — Euler keys on the `J_*` rig. |
| `assets/moves/roster_movesets.json` | AUTO-GENERATED (120 chars × 439 slots) by `tools/moves/gen_roster_movesets.cjs`. Regenerate after library changes; never hand-edit. |
| `assets/moves/moveset_schema.json` | Schema (built by `tools/moves/build_moveset_schema.cjs`). |
| `assets/moves/authored_clips.json`, `clip_conventions.json` | Hand-keyed clips; absolute-vs-offset decisions (643/973 decided). New clips need a conventions entry. |
| `tools/generative/retarget/` | `bvh_retarget.py`, `mixamo_map.json` (Mixamo→Bannon bone map — EXISTS), `mediapipe_to_glb.py`. |
| `tools/rigging/retarget_clip.cjs`, `tools/extract_anim.py` | Clip retarget + extraction helpers. |
| `assets/customizer/{facepaint,gloves,footwear,masks,wristbands,hair,chains,hoods}/` | CAW part slots (GLBs). |
| `assets/models/`, `assets/models/props/`, `assets/models/arena_props/` | Models, ring/desk props, arena prop kit. |
| `docs/MOVESET_2K.md`, `docs/CREATION_SUITE.md`, `docs/CREATORS_2K.md`, `docs/ARENA_MAP_WWE.md`, `docs/2K26_caw_moveset_gaps.md` | 2K system docs — update alongside wiring. |
| `unreal/Source/BannonEngine/Public/BannonMovesetLibraryAsset.h` | Unreal moveset asset (pattern-matched, not compiled — see branch caveats). |
| `canon/godwithin/numbered_roster.md` | Numbered roster (Perk Spangled, Stone Core, O. Godd Damme, Wildebeest). |

---

## Payload 1 — Wrestling FBX moves (6) — WIRE FIRST, cleanest payload

**Staged:** `wrestling-moves-fbx/` — 6 FBX + 6 JSON + pipeline doc.

| Move | Bannon library slot (suggested) | Notes |
|---|---|---|
| Suplex | `grapples` — verify against existing Suplex entries first (library has 48 grapples; do not duplicate names) | 6.00 s, 144 frames |
| GermanSuplex | `grapples` (cf. existing "Deadlift German") | 7.83 s, 188 frames |
| BrainBuster | `grapples` | 7.47 s, 179 frames |
| Chokeslam | `grapples` | 5.67 s, 135 frames |
| DDT | `grapples`/`strikes` (DDT is a grapple-into-strike; check library convention) | 5.73 s, 137 frames |
| Tombstone | `grapples` (finisher-tier; cf. Piledriver engine key added on this branch) | 8.00 s, 192 frames |

**Conversion (required, mechanical):** JSON clips are
`{"dur","times","atk":{bone:[quats]},"vic":{bone:[quats]}}` — two-performer,
quaternion tracks, Mixamo-style bone names. Bannon clips are single-performer
Euler keys on `J_*` bones. Steps:
1. Split `atk`/`vic` into two single-performer tracks (or see Decision D1).
2. Quats → Euler (rx/ry/rz), resample `times` → Bannon `keys[]` (`t` + `bones`).
3. Bone-map via `tools/generative/retarget/mixamo_map.json` (Mixamo names →
   Bannon `J_*`); verify against `assets/models/wrestler_base_rig28.glb`.
4. Write to `assets/moves/clips/<MOVE>_ATK.json` + `<MOVE>_VIC.json` (naming
   per Decision D1), add `clip_conventions.json` entries (absolute vs offset
   — measure, don't guess: the conventions file documents the method).
5. Add library entries to `assets/moves/bannon_move_library.json`
   (`grapples[]`), regenerate `roster_movesets.json` via
   `tools/moves/gen_roster_movesets.cjs`, update `docs/MOVESET_2K.md`.
6. FBX files: keep as source next to the JSONs OR under
   `assets/moves/fbx/` (new dir — wiring lane's call; the branch has no
   FBX dir yet). Unreal side can import the FBX directly if the web-JSON
   path is skipped for a move.

**Wires cleanly:** YES, after the mechanical conversion. No RE needed.
**Needs decision:** D1 (two-performer format), D2 (naming collisions).

## Payload 2 — Urban Reign general motion banks (829 clips) — WIRE SECOND

**Staged:** `urban-reign/anim-banks/{ur-general-normal,ur-general-30frame,ur-general-weapon}/`
— `clips.json` + `rows.pack.json` + `skeleton.json` each.
Format `wh-anim/1`, 21 bones, 60 fps, root `bone_12`.
Counts: normal 342, 30frame 373, weapon 114 = **829 clips**.

**Conversion:** `wh-anim/1` packed rows → Bannon clip JSONs. The WH-side
converter is staged (`urban-reign/tools/ur_bank_convert.py`,
`ur_gyu.py` — the decode side). The wiring lane writes the
`wh-anim/1 → bannon-clip-JSON` converter (new file, suggest
`tools/moves/ur_bank_to_bannon.cjs` or `.py`, following the repo's
existing `tools/moves/*.cjs` pattern):
1. Read `rows.pack.json` + `skeleton.json` (`mapping` field gives the
   bone map — use it, don't re-derive).
2. Retarget 21-bone UR skeleton → Bannon `J_*` rig (same class of job as
   the proven AKI→Tekken3 retarget; UR bones are a standard humanoid).
3. Emit `assets/moves/clips/UR_<BANK>_<NAME>.json`.
4. **Selection, not bulk:** 829 clips is a lot — the wiring lane should
   wire the grapple/brawler subset first (see Payload 3 for the named
   grapple vocabulary) and index the rest. Do NOT dump all 829 into the
   library in one commit; stage by category (strikes → grapples →
   weapon → locomotion).
5. Library entries: UR moves go in as Bannon moves with
   `source_game: "urban-reign"` (follow the 2K19 convention in the
   branch docs: `source_game` tagging). New `clip_conventions.json`
   entries per clip.

**Wires cleanly:** YES with a converter to write (1 new tool, mechanical).
**Needs decision:** D3 (which 829 subset first — Mars's call on
brawl-vs-wrestling priority), D4 (weapon clips: Bannon has no weapon
system yet — hold or wire as strikes?).

## Payload 3 — Urban Reign named moves (484) + bank index — WIRE WITH PAYLOAD 2

**Staged:** `urban-reign/motion-names/` (27 proven bridge JSONs + Phase 5/6
summaries + BANK-INVENTORY-PHASE6.json) and
`urban-reign/brutal-fist/ur-banks.json` (31 fighters, 1,151 clips,
**484 named** via `motdatName`).

**Use:** the `motdatName` values (e.g. `cbco_bckrariat`, `cbco_spd_chuka`)
are the PROVEN move identities for the 31 pmot fighters' clips — use them
as the clip names / library `name` fields instead of inventing names.
The 667 unnamed clips keep `ur_mNNN` ids until named (never guess a name —
western-heart NO-GUESSING law).
**Target:** `assets/moves/bannon_move_library.json` entries carry the
`motdatName` as `name` (or `ur_name` if Bannon renames per its canon rule —
see Decision D5) + `source_game: "urban-reign"` + `source_bank` (pmotNNN).

**Wires cleanly:** YES — data only, no conversion.

## Payload 4 — Urban Reign stage JSONs (7 stages) — WIRE WITH ARENA WORK

**Staged:** `urban-reign/stages/` — `stage{003,004,020,028,029,030,031}.json`
+ `.mesh.json` + `.vmd.json` (22 files). Decoded stage data (rooms, meshes,
VMD). Stage decoders staged at `urban-reign/tools/stage_*.py`.

**Target:** Bannon's arena creator + reskin pipeline (branch commit
4236398) — `docs/ARENA_MAP_WWE.md` is the arena-mapping doc (currently
awaiting Mars's call on Bannon-arena→WWE-arena mapping). UR stages are
back-alley/bar/rooftop/Chinatown/junkyard brawl arenas — they fit Bannon's
Backyard/ECW-style slot and any future brawl mode, NOT the WWE ring slots.
**Wires cleanly:** PARTIAL — JSON geometry needs a stage→Bannon-arena
converter (new tool); the arena-mapping decision (D6) gates which slot
each stage lands in.

## Payload 5 — Def Jam WAZA move names (676) + design docs — DATA ONLY, WIRE NOW

**Staged:** `def-jam/motion/waza_names.txt` (675 lines),
`def-jam/ANIMATION-FINDINGS.md`, `def-jam/surgical/xml/*.XML`,
`def-jam/surgical/motion/MAIN_ALL.DAT`, `def-jam/surgical/audio/ANIMTAGS.DAT`.

**Use:**
- The 676 plaintext WAZA names are a ready-made grappling vocabulary
  (POWERBOMB, POWERPLEX, PILEDRIVER, SIDESLAM, ARMBAR, CHOKE, CHOKEOUT,
  HEADBUTT, DROPKICK, …). Cross-check against the 150-move Bannon library
  and ADD THE MISSING GRAPPLES as library entries (metadata first,
  clips later — the library already carries moves whose clips land later;
  follow that pattern, don't invent clips).
- ANIMATION-FINDINGS.md §6 is the design spec to steal from: one grappling
  state machine + N style skins; two-gate finishers (meter + danger zone);
  finishers as a separate bank; tag indirection (`ANIMTAGS.DAT`, 1,919
  tags); combos as data (`COMBS.XML` skill-ID sequences); environmental
  grapples; analog-pressure weak/strong grapples.
- `COMBS.XML` → combo system data (Bannon has no data-driven combo system
  yet — new system, see D7). `FIGHTER.XML` (142 fighters, 5 styles) →
  style-system reference for Bannon's style tags. `VENUE.XML` (48 venues)
  → arena-name/structure reference.
**Target:** `assets/moves/bannon_move_library.json` (new grapple entries),
`docs/MOVESET_2K.md` (grappling-system design notes from ANIMATION-FINDINGS
§6), new `docs/GRAPPLING-SYSTEM.md` if the wiring lane adds the state
machine (suggested, not required).
**Wires cleanly:** YES — names + docs, no conversion.

## Payload 6 — Def Jam `.orl` bone tracks (306) + `.mnl` (143) — HOLD FOR RE

**Staged:** `def-jam/motion/{wres,blazin,base00}/`.
`.orl` = per-bone animation tracks (quantized `11 07 VV` triplets) but the
**bone map + time base are undecoded** (ANIMATION-FINDINGS §7, open work).
`.mnl` = move script bytecode (hypothesis, unconfirmed).
**Do NOT wire yet.** The wiring lane should NOT guess a bone map. Next step
is an RE lane (`.orl` track decode per EAGL-FORMAT-SPEC.md), then the
decoded curves convert like Payload 2. Staged here so the RE lane starts
from data, not from re-extraction.

## Payload 7 — WWE 2K19 YOBJ models (6) + CNPC/CNCT (10) — HOLD FOR TOOLING

**Staged:** `wwe2k19/extracted/ch/` (both characters, full) +
`wwe2k19/extracted/edit/ch/*/*.{cnpc,cnct}`.
- YOBJ needs a YOBJ→glTF converter (does not exist). Once converted:
  target `assets/models/` (as wrestler bodies) or `assets/customizer/`
  (as CAW parts) — D8 decides, and the two characters are UNIDENTIFIED
  (hash IDs only), so Mars or the wiring lane must identify them before
  they become roster/attire entries (no guessing).
- CNPC/CNCT are CAW part data (5 pairs) — format undecoded; hold with the
  YOBJ work. Target once decoded: `assets/customizer/` slots +
  `docs/CREATION_SUITE.md` catalog entries with `source_game: "wwe2k19"`.
- The 597 DDS textures + 1,000 motion `.bin` + 34 body/head/hair blobs
  are INDEXED ONLY (`wwe2k19/INDEX.csv`) — pull from western-heart when
  the converter/decoder exists. DDS→PNG conversion is standard (no RE);
  the YANM motion decode is the hard part.
**Wires cleanly:** NO — blocked on missing tooling (see INVENTORY.md §13.1).

## Payload 8 — Fire Pro / Wrestling Empire / Gang Beasts decompiles — STUDY, DON'T COPY

**Indexed:** `notes/gre-firepro/INDEX-*.csv` (1,792 C# + 2,886 data files),
`notes/gre-wrestling-empire/INDEX-decompiled.csv` (88 C#),
`notes/gre-gang-beasts/INDEX-decompiled-signatures.csv` (1,430 sig files).
Full detail: `notes/gre-decompiles.md`.

These are **technique references**, not assets. The wiring lane (or a
follow-up design lane) reads them and re-implements the TECHNIQUE in
Bannon's own code:
- Fire Pro `PlayerController_AI.cs` / `AIParam.cs` / `AIPriorityAct*.cs` /
  `Cpu_Fight.cs` → Bannon's CPU AI / MatchDirector (`MatchDirector.ts` at
  repo root; `CombatAI.ts`). Fire Pro is Mars's model for CPU-vs-CPU
  simulation — this is the highest-value study item in the lane.
- Fire Pro `WazaCraft_*` / `PartsList.cs` / `StatusList.cs` → creation
  suite depth (`app/src/main/cpp/creation/`, `docs/CREATION_SUITE.md`,
  `docs/CREATORS_2K.md`).
- Fire Pro `MatchMain.cs` / `Referee.cs` / `Ring.cs` → match logic.
- Wrestling Empire `World.cs` / `Progress.cs` / `Scene_Match_Setup.cs` →
  career/world/match-variety design (new systems; D9).
- Gang Beasts `Actor*`/`Grab*` signatures → ragdoll grab/punch physics
  technique (Bannon physics layer; bodies need the Ghidra pass first).
**Wires cleanly:** N/A — study input, not a wire. No decompiled code goes
into Bannon verbatim.

## Payload 9 — Urban Reign textured GLBs (72) — NOT STAGED, MARS'S CALL

Indexed at `urban-reign/INDEX-textured-models.csv` (+ game-side
`INDEX-street-reign-game-glbs.csv`, 31 with embedded clips). These are WH
fighters with OWNER-PENDING identities — Bannon using them as bodies needs
Mars's explicit call (D10) plus a rename/re-skin pass per the canon rule
(no source-game character names/identities in-player-facing Bannon).
If approved: target `assets/models/` + rig check via
`tools/generative/retarget/` (Bannon's rig is `J_*`; UR GLBs are skinned
21-bone — verify joint correspondence before wiring as playable).

---

## Decisions needed (D1–D10)

| # | Decision | Who | Blocks |
|---|---|---|---|
| D1 | Two-performer clip format: split FBX atk/vic into two single-performer clips, or extend the engine for two-performer clips? | Wiring lane proposes; Mars approves if engine change | Payload 1 |
| D2 | FBX move naming collisions vs the existing 48 grapples (e.g. Suplex, German variants) — merge or rename? | Wiring lane (check library first) | Payload 1 |
| D3 | Which UR subset first: grapples/brawling first, or the full 829 in category order? | Mars | Payload 2 |
| D4 | UR weapon clips (114): hold until Bannon has a weapon system, or wire as strikes? | Mars | Payload 2 |
| D5 | UR move naming: keep `motdatName` verbatim or Bannon-rename per canon rule? | Mars (canon rule is his) | Payload 3 |
| D6 | UR stage → Bannon arena mapping (which slot each of the 7 stages lands in) | Mars (same call as the WWE arena mapping already open on this branch) | Payload 4 |
| D7 | Data-driven combo system (Def Jam COMBS.XML pattern): build it now or backlog? | Mars | Payload 5 (partial) |
| D8 | 2K19 YOBJ characters: identify ch10002/ch10102 before they become roster/attire entries; models vs CAW parts? | Mars + wiring lane | Payload 7 |
| D9 | Wrestling Empire career/world systems: in scope for this Bannon update or a later mode? | Mars | Payload 8 (partial) |
| D10 | Urban Reign GLBs as Bannon bodies: yes/no (+ re-skin)? | Mars | Payload 9 |

## Explicit non-goals for the wiring lane (this spec)

- No Mercy (sibling lane) and WrestleMania XIX (sibling lane) payloads.
- No full-game downloads (2K15–2K23, ~412 GB) — TeraBox/browser lane.
- No ROM/ISO/binary commits anywhere.
- No decompiled code copied verbatim into Bannon.
- No guessed names, bone maps, or identities — index it and flag it.

## Suggested wiring order

1. Payload 5 (Def Jam names + design — data only, zero conversion).
2. Payload 1 (FBX 6 — one converter, highest wrestling value per file).
3. Payload 3 (UR names — data only) then Payload 2 (UR banks — one converter).
4. Payload 4 (UR stages — needs D6).
5. Payload 8 (study — parallel, no branch impact until design lands).
6. Payloads 6, 7, 9 — blocked (RE / tooling / Mars's call); do not force.
