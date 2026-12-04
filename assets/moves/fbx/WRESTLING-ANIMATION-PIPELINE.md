# WRESTLING-ANIMATION-PIPELINE.md

**The measured path from WMXIX/No Mercy animation data into our games.**
Owner go-ahead 2026-10-15. All claims below are measured from the teardowns
unless marked HYPOTHESIS.

## Source inventory (measured)

| Source | Engine | Format | Anim count | Skeleton |
|---|---|---|---|---|
| WWE WrestleMania XIX (GC) | Yukes | `.yag` (YANM) + `.atr` | **170** ringmotion clips | 21 joint-groups (`.ycg`, 1-DOF hinges) + 8 unknown tracks |
| WWF No Mercy (N64) | AKI | AkiAnimation in ROM FileTable | **5,787** clips | 25 fixed-order joints, s8 degrees |
| Def Jam FFNY | EAGL | motion triplets + blazin' finishers | 141 + 329 | (proprietary, RE ongoing) |
| WWE 2K19 | — | animation packs (ported) | 34 motion PACs + 445 entrances | (packaged) |

WMXIX wrestler models: **126 OBJs** extracted (`model/wrestler/`, slots 000–110).
No Mercy models: **3,570** OBJs.

## YANM letter groups → move categories

Measured from 167 decoded `.atr` files + the item-10 cycle (2026-10-14):

| Group | Count (disc) | Count (atr census) | Category | Confidence |
|---|---|---|---|---|
| **c** | 208 | 104 | **Grapples** | HIGH — item-10 doc explicitly calls c### clips "c-grapples" (c013/c113/c118/c140/c211/c226) |
| **a** | 68 | 34 | **Strikes + taunts** | MED — a002/a004/a015/a023 named as "4 a-taunts"; remainder unclassified |
| **b** | 46 | 23 | Strikes / brawling | LOW (hypothesis) — unclassified |
| **d** | 12 | 6 | Special / short one-shots | LOW — d-clips are tiny (2 events; type 0x00 init + 0x01 end or single 0x51 hit at tick ~20) |

### .atr event vocabulary (13 types, 167-clip census)

The `.atr` companion is NOT hit timing — cross-correlation proved events do
NOT align with the performer's motion-energy peaks. They drive opponent,
camera, sound, or particles.

| Type | Count | Reading |
|---|---|---|
| 0x01 | 94 | **End marker** — last event when present; tick ≈ 0.6–0.8× clip duration |
| 0x33 | 1117 | Cadenced one-shots (c + d families; median gap 36 ticks) |
| 0x34 | 1320 | Transition pairs (params 0/1/2) — not a clean state machine |
| 0x88/0x89 | 585/474 | Paired 2-channel system |
| 0x8B | 299 | Init @t=0 + periodic ("camera-ish", unconfirmed) |
| others | rare | 0x32/0x14/0x30/0x49/0x98/0x99 |

**For Bannon:** parse `.atr` alongside `.yag` — 0x01 marks the playable end
of the move, 0x33/0x34 events are hooks for sound/camera/particle triggers.

## Retarget paths (existing tools)

### Yukes YANM → Tekken-style skeleton (WORKING, v2)

Tool: `wwe-wrestlemania-xix/tools/yanm_to_tekken3_v2.py`
Docs: `wwe-wrestlemania-xix/docs/YANM-TEKKEN3-RETARGET.md`

Pipeline: decode YANM (asin hinge decode) → FK the ycg chains → ankle/wrist
trajectories → map to Tekken normalized-skeleton IK targets → overlay on
fighting stance (`pose = stance0 + (yanm(t) − mean(yanm))`).

- Legs: BD5B5259→R, BD5B2A59→L (IK channels); leg tracks use **half-angle
  encoding** `hinge = 2·unwrap(atan2(c2,c1))`
- Arms: 6198F425→R, 6198F4D5→L (pure IK); arm tracks use small-regime
  `asin(c/32767)`
- Hinge axis = ycg lateral Y; ycg→T3 map `T3=(−x,−z,−y)`, chirality-preserving
- Mean-subtraction keeps the fighter's stance; the wrestling *motion* rides on top

### AKI (No Mercy) → Tekken 3 (WORKING, v2)

Tool: `wwe-wrestlemania-xix/tools/aki_to_tekken3.py` (v2 regenerated on the
corrected bank, commit 9c11122f — VERIFY merge)
Doc: `wwe-wrestlemania-xix/docs/AKI-TEKKEN3-RETARGET.md`
Calibration: s8 = degrees × 182.04; motion correlation 0.69–1.0 onto T3.

### Yukes vs AKI (measured comparison)

Doc: `wwe-wrestlemania-xix/docs/YUKES-VS-AKI-ANIMATION.md`
- AKI: frame-based, 25 joints, s8 degrees — simple, dense, easy to retarget
- Yukes: track-based, 21 hinge groups, delta-time keys, dual A/B tracks —
  richer, needs the v2 pipeline above

## Target game mapping

**Rule (CHIMERA-ARCHITECTURE):** "Tekken's inputs are the language. Every
federated mechanic must speak that language."

### Bannon (PRIMARY — WWE Ultraviolence Pro / Neckbreaker visceral-pro style)

Use the wrestling animations **natively** — no Tekken translation needed.
- c-group grapples → Bannon grapple system (the deep system; Bannon's Pantera-tier equivalent gets the full 100+ c-clip library)
- a-group strikes/taunts → strike + taunt slots
- `.atr` 0x33/0x34 events → gameplay hooks (impact sound, camera shake, crowd)
- 126 wrestler OBJs + mat-legends renames → Bannon roster base (CAW parts from `edit_data/` feed Bannon's creation suite)

### Western Heart (Tekken-vibe fighter)

- Yukes grapples (c-group) → WH grappling depth tiers via the YANM→Tekken
  retarget (v2). Pantera is Tier 1 (deepest); the c-library is the move pool.
- AKI anims (5,787) → WH moveset library via AKI→T3 retarget — the bulk
  source for strike/grapple variety.
- Everything speaks Tekken inputs: retargeted clips get bound to limb
  buttons (1/2/3/4) + directions, NOT played as canned sequences.

### AshLane (Urban Reign vibe brawler)

- a/b-group brawling anims → multi-fighter brawl movesets
- UR-style: destructibles + weapons + multi-fighter — WMXIX `bg/weapon/`
  (61 files) + `bg/object/` (61 files) are the reference set

### Brutal Fist (Tekken/SF vibe)

- Strike anims (a/b groups) → fighter movesets via the same YANM→Tekken
  retarget path as Western Heart

### Urban Reign style game

- Same brawling source set as AshLane; UR's own 1,132 ADX audio + motion
  files layer on top

## Open work

1. **Letter-group semantics**: a/b/d categories are LOW confidence —
   needs in-game observation or move-name linkage (check `motion/*.mpc`
   package names for move→clip mapping).
2. **8 unknown YANM tracks**: match NO ycg (0/175 files); 2nd performer /
   camera / prop candidates. Open.
3. **Root motion**: YANM f32 triple in header undecoded; AKI uses
   OverallMovementXYZ per frame (decoded).
4. **CAW save format**: `edit_data/` layout documented in
   `docs/CAW-EDIT-DATA-WMXIX.md`; save-record byte layout awaits the
   Dolphin-extracted `.gci` (browser task launched 2026-10-15).
5. **Mat-legends rename**: physical rename deferred until teardown lane
   resolves; owner assigns all 70 names (worksheet:
   `~/workspace/agent-ops/MAT-LEGENDS-RENAME-WORKSHEET.md`).
6. **TeraBox**: tasks 1A/1D/2D in `~/workspace/terabox-staging/BROWSER-TASKS.md`
   need the parent browser lane.

## Sources

All analysis lives in the wrestling teardown lane:
`~/workspace/agent-ops/worktrees/wrestling-teardown/wwe-wrestlemania-xix/`
(docs/, tools/) and `wwf-no-mercy/`. Teardown scoreboard: WMXIX 80%,
No Mercy 100%.
