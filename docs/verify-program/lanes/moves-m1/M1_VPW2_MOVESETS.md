# Lane M1 — VPW2 movesets → Bannon

**Lane:** M1 (moves lane, Bannon verify-and-complete) · **Date:** 2026-11-19
**Workdir:** `~/workspace/bannon-verify-and-complete/lanes/moves-m1/`
**Repo:** Bannon · **Branch:** `muse/m1-vpw2-movesets` (off main) · **PR:** [#128](https://github.com/mhvnsnt/Bannon/pull/128) · **Commit:** `ff6f34b6`
**No merge** — Mars reviews first.

Mars's directive (2026-11-19 ~18:02): "let's start getting the actual
moves from the actual games wired up and then adding our physics on top
of them." The moves are the choreography; Bannon's physics goes ON TOP.
This lane wires the biggest unwired move source: VPW2.

## What was done

Converted the 98 cracked VPW2 movesets (W2, western-heart branch
`muse/jp-sourcing`) into per-wrestler moveset data in Bannon, with
move→animation linkage (which NPY clip plays each move). The remote
source files were downloaded fresh via the GitHub API and verified
byte-identical to the W2 lane's local copies.

## Counts (verified by recounting the pushed files)

| | |
|---|---|
| Wrestlers | 98 |
| Moves total | 14,118 |
| Moves linked to a clip | 10,765 |
| Moves unlinked (empty moveset slot, mod_value 0) | 3,353 |
| Linked moves with no name (clip known, name unknown) | 193 |
| Moves with a verified recv (P2) clip | 5,291 |
| Clips total (western-heart VPW2 animations) | 6,291 (4,813 move + 1,478 system) |
| Clips used by the 98 movesets | 1,101 |
| Clips unused | 5,190 (3,712 move + 1,478 system) |

## File layout (Bannon `assets/moves/vpw2/` + one generator)

| File | What it is |
|---|---|
| `<slug>.json` (98) | Full-fidelity moveset per wrestler: every move with move_id, menu_item, VPW2 slot, Bannon slot, category, mod_value, flags, anim_id, file_id, NPY clip + frames, toki1 windows, full damage record, recv clip where verified, link status. |
| `moveset_sources_vpw2.json` | Engine registry in the sibling `moveset_sources.json` schema. |
| `vpw2_slot_map.json` | Menu_item → category → Bannon slot mapping (85 menu items used; 11 unmapped). |
| `vpw2_roster.json` | The 98 wrestlers: id4, JP + romanized names, slug, style, height/weight, counts. |
| `README.md` | Layout, counts, provenance, schema notes (in-repo). |
| `tools/moves/build_vpw2_movesets.py` | The generator — re-run to regenerate (new file; does not touch the sibling's generator). |

Decision: one file per wrestler (not grouped). 98 files ≈ 137 KB each;
the registry is the engine-facing projection, the per-wrestler files are
the full-fidelity source. Nothing is copied twice without a reason: the
registry carries what the engine needs, the per-wrestler files carry
everything (toki1, damage records, flags, mod values, W2 label detail).

## Schema

`moveset_sources_vpw2.json` follows the sibling web-game lane's
`assets/moves/moveset_sources.json` schema (read from branch
`muse/web-upgrade`, read-only): top-level `_note` / `version` /
`generated` / `generator` / `wrestlers`; wrestler → `movesets` →
`vpw2` → `source_game` / `source_ref` / `coverage` / `moves`; moves
with `slot` / `move` / `clip` / `clip_status`. Extras (all documented
in the in-repo README):

- Slot vocabulary extended from the sibling's 12 slots to 85, in the
  same `position_strength_type` convention, reusing sibling slots where
  they fit. Full mapping in `vpw2_slot_map.json`.
- `kind: "special"` marks VPW2's own Special/Maximum categories only —
  not a finisher claim (the VPW2 flag bits are still undeciphered).
- Menu items 55/68 + never-set items carry `slot_ref: "vpw2_menu_NN"`
  (sibling Tekken 8 precedent) instead of a guessed slot.
- Unset slots included with `clip: null` + `clip_status` reason —
  never silently dropped.

## Rules followed

- Clips REFERENCED by western-heart path, never copied. No ROMs, ISOs,
  or whole-game binaries. No NPY clip was copied into Bannon (none
  needed to be — references suffice).
- No guessing: unlinked moves recorded unlinked; unnamed-but-linked
  moves keep clip + `move: null` + `note`; recv clips only where
  `move_anim_map.json` verifies the P1/P2 pairing (516 anims).
- Did not touch `muse/web-upgrade`, the HTML engine files, or the
  sibling's bricks. Did not touch Grok Bot's branches.

## Verification

- Misawa spot-check matches the W2 crack exactly: Tiger Driver (Front
  Strong, dmg 25), Tiger Suplex (Back Strong, 35), Tiger Suplex '85
  (Back Special, 40), Apron Powerbomb (45) — each with its verified
  recv clip.
- Every clip + recv reference checked against the western-heart clip
  manifest: 0 missing. AnimID ↔ file_id mapping (fid = anim_id +
  0x2056) verified 0 mismatches across all 4,813 move anims.
- Registry recounts exactly to 14,118 / 10,765 / 3,353 / 193 / 5,291;
  per-wrestler move counts match the decoded source exactly; registry
  ↔ per-wrestler files cross-checked move by move (Misawa, all 154).
- All 101 JSON files parse.

## Findings worth knowing

- **None of W2's 208 named anim labels is used by the 98 shipped
  movesets** — those labels cover edit-mode/unused anims. The 14
  labeled anims the movesets DO use are all unnamed (menu items 55/68,
  193 moves). The labels still matter for the anim index, just not for
  these movesets.
- Menu 55's anim (2851) sits between Counter Kick Special and Test of
  Strength anims; menu 68's block (3603–3649) sits between Sitting
  Strike and Mounted Face Up Grapple. Neighborhood context only — no
  category or slot inferred from it.
- Only the AJPW wrestlers are real names in the ROM; the rest use the
  game's generic/parody names. They are romanized as-is, NOT mapped to
  the real wrestlers they resemble.
- Name sources: 12 KoC2 FAQ/override, 9 explicit overrides, 77 machine
  pykakasi Hepburn (8 with uncertainty notes). Japanese name + id4 kept
  on every record.

## Branch / PR

- Branch: `muse/m1-vpw2-movesets` (off Bannon main `e3f2d4b0`)
- Commit: `ff6f34b6` (103 files, all additions, 819,186 lines)
- PR: [#128](https://github.com/mhvnsnt/Bannon/pull/128) — open, mergeable, base `main`

## Generator

`build_vpw2_movesets.py` in this lane workdir (also pushed to Bannon as
`tools/moves/build_vpw2_movesets.py`). Inputs: the five western-heart
source files (env `VPW2_DIR`) + the KoC2 romanized roster (env
`KOC2_ROMANIZED`); needs `pip install pykakasi`. Run:
`python3 build_vpw2_movesets.py build`.
