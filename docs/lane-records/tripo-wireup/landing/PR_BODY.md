# Wire 19 unwired 2K26 models — 8 new characters + Punk/Roman attires

The gap audit found 120 of 198 2K26 GLBs unwired. This PR wires the 19 that are
whole, rigged, playable models. The other 101 are accounted for below — none of
them is a fighter left on the table.

## What's wired (19 files)

**8 NEW characters** (all `status: candidate`, `canon_name: null` — canon names
are Mars's call; real names are working labels):

| Character | Default model | Notes |
|---|---|---|
| ALEXA_BLISS | `2k26/alexa_bliss_2019/default_attire.glb` | 267j |
| BIANCA_BELAIR | `2k26/bianca_belair_2019/default_attire__bakedfile01.glb` | 232j, bakedfile01 = the COMPLETE model |
| CODY_RHODES | `2k26/cody_rhodes/default_attire.glb` | 175j + suit alt (entrance1) |
| IYO_SKY | `2k26/iyo_sky/default_attire.glb` | 318j |
| JEY_USO | `2k26/jey_uso_2019/default_attire.glb` | 197j |
| LIV_MORGAN | `2k26/liv_morgan_2019/default_attire__bakedfile01.glb` | 331j, bakedfile01 = complete |
| NIA_JAX | `2k26/nia_jax_2019/default_attire__bakedfile01.glb` | 309j + QOTR 2024 alt (entrance1) |
| RHEA_RIPLEY | `2k26/rhea_ripley_2019/default_attire__bakedfile01.glb` | 352j, bakedfile01 = complete |

Each gets a `CHAR_MODEL_DEFAULTS` row, `MODEL_LIBRARY` rows, and roster
registration (archetype-template movesets via the generator brick). All 8 are
rigged on the full 2K26 rig (fingers, wrists, clavicles, toes — Cody's rig was
inspected joint-by-joint).

**CM_PUNK +8 stock attires** (default stays JOEMASHUPS): Default Attire (ring2),
WM41 2025 (entrance2), Bad Blood 2024, Mutiny, RAW 2026, RAW Netflix 2025,
WarGames 2025, AJ Lee Husband (picker-only — the generator emits alts from the
4 attire slots only, so 6 Punk attires are `MODEL_LIBRARY` picker-only).

**ROMAN_REIGNS +1**: WM41 2025 (ring2; default stays JOEMASHUPS).

### Why the `__bakedfile01` files for the four women

`__bakedfile01` files are NOT all duplicates (sha256-compared). For Bianca / Liv /
Nia / Rhea, the plain bakedfile03 files are **attire-only** (no `M_Head`/`M_Body` —
they would render headless) while the bakedfile01 files are the **complete**
models (head + body + attire, ~2× the bytes). The bakedfile01 file is the
wireable default for these four. Renders in the lane workdir confirm Bianca's
bakedfile01 is a complete model (head, face, signature braid, jacket, boots).

## The other 101 of the 120

| Bucket | Count | Disposition |
|---|---|---|
| Duplicates (4 byte-identical + 5 float-reserialization) | 9 | Not wired separately (one copy wired) |
| Attire-only (no head/body — would render headless) | 7 | Parts candidates for the creation suite, not whole models |
| Referees (39 full + 2 attire-only) + announcers (5) + ring staff (1) | 47 | Queued — NO referee/announcer registry exists in the engine yet (no `REFEREE_MODELS`/picker; in-match referee is procedural). Keys/roles/heights/rigs are in `unwired-2k26/wiring_payload.json` for the system lane. Booker T / Wade Barrett are queued as announcers (their GLBs are announcer suits); optional fighter entries exist in the payload — Mars's call |
| Arena parts | 39 | Handoff to the arena-systems lane / PR #218 — not `MODEL_LIBRARY` material |
| Cena towel prop (0.24 m, single mesh) | 1 | Queue for the prop/entrance system |

Full per-file table (all 120, 0 unknown): `~/workspace/bannon-tripo-wireup/unwired-2k26/UNWIRED_2K26.md`.

## Generator fix (in this PR)

`tools/models/gen_model_wiring.py`, `apply_bonemap`: the one-time bonemap step
asserted on the EXACT pre-fix Spine2 row string, but the row has since gained a
`'J_Chest'` alias (PR #217's retarget map, landed with #264) — so the assert
failed with count 0 and the generator could not run at all on current HEAD. It
now recognizes the fix as applied whenever `'Chest'` is already in the Spine2
alias list. (The `apply_alts` per-entry dedup fix this lane also found was
independently landed by wave 3i in PR #296 with identical logic — not re-done
here.) Re-run is byte-identical (idempotent).

No incidental regeneration in this PR: the Scott Hall `'nWo'` label and Titan
Legacy alts that an earlier rebase would have carried were already applied to
HEAD by wave 3i's generator run.

## Tripo side — no wiring payload

The Tripo audit (`~/workspace/bannon-tripo-wireup/tripo-audit/TRIPO_AUDIT.md`)
proved all 69 Tripo imports are already wired and the 11 `*_wh` files are
byte-level duplicates (same Tripo UUID, triangle count, texture hashes) — do NOT
wire. Undertaker was NOT found anywhere in Bannon or western-heart (hunt/pull,
not wire-up). 17 static Tripo attires need auto-rig to play — follow-up lane,
not this PR.

## Gates (all run at landing, base `b740b8b4` — merge of #296 wave 3i)

- Model-wiring audit `--gate` logic: **PASS** — 120 defaults, 0 phantom,
  0 unreachable; all 8 new defaults exist in the tree + are reachable.
- Touched script blocks (`node --check`): alts, main (defaults + library),
  brick — all PARSE OK.
- Generator re-run: byte-identical (idempotent).
- Diffs verified: `model_sources.json` 94 → 102 characters (0 removed / 498
  added lines); defaults +8 / −0, library +19 / −0, alts +2 rows (Cody, Nia)
  + 2 changed (Punk, Roman) / −0.
- Renders eye-checked (front + 3/4, EEVEE): Bianca (bakedfile01 complete),
  Cody, Rhea, Punk `aj_lee_husband` (identity), Nia QOTR.
  `~/workspace/bannon-tripo-wireup/landing/renders/`
- Gitleaks: 64 findings staged vs 63 in HEAD — the 1 difference is a
  `generic-api-key` false positive on the `K26_WCW_HALLOWEEN_HAVOC_99` venue
  key, present identically (2× per file) in both; **zero new leaks**.

## Caveats

- 2K26 converted GLBs carry vertex colors only (no embedded textures) — same as
  the 78 already-wired 2K26 models; the game textures at runtime.
- The 8 new characters get archetype-template movesets (4 generic moves) until
  their real 2K26 movesets land.
- `aj_lee_husband` attire label is verbatim from the filename; the render
  confirms it is CM Punk.
- No live in-game check on a deployed build — this PR is wiring only; the
  deploy pipeline + playtest own the live check.
