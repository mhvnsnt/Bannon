# VPW2 Moveset Layer — Systems Knowledge for Bannon

Source data lives in western-heart `teardown/virtual-pro-wrestling-2/`
(full VPW2 extraction, 2026-11-19, Lane D). This doc is the wiring spec:
what VPW2's systems are, how they map onto Bannon's moveset layer, and
what to pull from the teardown. No C++ here — Lane A owns UE wiring; this
is data + specs + docs.

## Why VPW2 is the base

Virtual Pro Wrestling 2 (AKI, N64, 2000) is the consensus best wrestling
game ever made — Cagematch #1 of all wrestling games (9.75), AJ Styles's
pick. Same AKI engine as No Mercy, so the 26-joint animation system, the
move tables, and the retarget pipeline the No Mercy lane proved all
transfer. VPW2 is the deeper game: 4,813 move animations (vs No Mercy's
5,787 total clips including system anims), shoot-style MMA mode, spirit
meters, mask damage, and the best roster in wrestling-game history.

## The animation bank (the moves themselves)

- 6,291 clips, NPY int16 `(nframes, 26, 3)`, same 26-joint AKI system as
  No Mercy (Pelvis, OverallMovement, LowerAb, UpperBody, Neck, Head,
  shoulders/elbows/wrists, hips/knees/ankles — see western-heart
  `animations/manifest.json` for the joint list).
- 4,813 move animations, AnimID = file_id − 0x2056, 4,079 named across
  102 categories. Full map: `moveset/move_anim_map.json` (+ `.csv`).
- 1,478 system animations (locomotion, idles, taunts, entrances).
- Retarget: the AKI→Tekken3 pipeline is proven (No Mercy lane, pelvis
  correlation 1.000). Bannon's engine consumes joint positions; Rapier
  motors chase them. No engine-code change needed for the strike proof.

## Toki1 — per-move timing (the feel data)

Every animation has a 36-byte Toki1 entry (`moveset/toki1.json`, file
0x034B). This is the frame data that makes AKI moves feel right:

| Field | What it means for Bannon |
|---|---|
| damage_frame_start / damage_frame_end | Striking moves: the frames where the hit lands. Drive hit-stop + damage application from these, not from guesswork. |
| first_vulnerable_frame | First frame the attacker can be interrupted. |
| reversal_frame | Front grapples: the frame a reversal can trigger. |
| breakaway_frame | Grapple moves: when the defender can break away. |
| reversal_only_start_frame | Window where only a reversal is possible. |
| ground_hold_interrupt_frame | When a ground hold can be broken. |
| motion_effect / camera_effect | (frame, value) pairs — motion blur / camera punch on impact frames. |
| replay_frame | The money frame for replays. |
| effects 1–8 | (frame, value) pairs — impact effects, sound cues, particles. |
| mist_fire_type / mist_fire_frame | Mist / fire-breath special effects. |

Wire Toki1 into the move definitions: each Bannon move should carry its
VPW2 damage window, reversal window, and vulnerable frame. That is what
makes a move feel like VPW2 instead of a canned clip.

## Move damage — the numbers behind the moves

`moveset/move_damage.json`: 2,302 records, 32 bytes each
(VPWStudio `docs/movedamage.txt` layout):

- damage, spirit_gain, spirit_drain, blood_chance, tko_chance
- attack_param, defense_param
- head/body/arm/leg/speed damage (limb damage feeds the body-part system)
- link (chains into another move at the end — combo links)
- connect_point, strike_reaction, misc

`weapon_damage.json` (100 records, same layout) and
`edit_move_damage.json` (1,010 records, edit-mode custom moves) complete
the set. Use these as the baseline tuning numbers for Bannon's damage
model — they are the numbers AKI shipped, tuned over five games.

## Spirit — the momentum system

VPW2 runs on SPIRIT meters, not health bars alone. Moves gain spirit
(`spirit_gain`) and drain the opponent's (`spirit_drain`); high spirit
unlocks finishers and super finishers. Bannon's momentum system should
start from VPW2's spirit numbers: the gain/drain values in the damage
table ARE the tuning. Specials and super finishers are gated on spirit,
which is why VPW2 matches build instead of spamming finishers.

## Reversals — the defensive game

`moveset/reversals.json`: 6 bit-packed tables (Heavyweight, Heavy
Special, Junior, Junior Special, Martial Arts, Heel), 576 bytes each.
Format not yet decoded (no parser exists) — recorded raw + u16 dump.
The reversal FRAME data in Toki1 is decoded and usable now; the tables
say WHICH reversals each class can do. Decoding the tables is a follow-up
task for the wiring lane.

## Roster + costumes — who does the moves

- `roster/roster.json`: 130 wrestlers with height/weight (validated
  against real measurements), theme, voice, moveset/params file indices.
- `roster/stables.json`: 17 stables with member slots.
- `roster/costumes.json`: 396 costume entries (4 per wrestler) with all
  49 fields resolved to option names (body type, attire, head shape,
  hair, face, mask, accessories).
- `roster/hidden25.json`: the 25 wrestlers No Mercy carries as
  moveset+params only — 23 mapped to VPW2 slots with head models matched
  and verified. Their real models live in VPW2; that is what this pull
  brings to Bannon.

## Moveset/params — the known gap

Wrestler movesets and params are bit-packed (98 per-wrestler file pairs
+ 3 edit-mode pairs — Wrestling / Combo / Shoot, fids 0x0345–0x034A),
`moveset/params_moveset_manifest.json`). No parser exists in VPWStudio —
the No Mercy lane left the same gap. The BitPacking tables and
MasterMoveMods blobs are extracted (`moveset/code_tables.json` + `.bin`)
for whoever decodes them. Until then, per-wrestler move lists come from
the animation labels + the move map, not from the moveset files.

## What to wire first (priority order)

1. Toki1 timing into move definitions (damage/reversal/vulnerable
   frames) — the feel.
2. Move-damage numbers as baseline tuning (damage, spirit, limb damage).
3. The 326 signature moves in `vpw2-moveset-summary.json` (finishers and
   famous moves with AnimIDs) as the first retarget batch.
4. Spirit gain/drain as the momentum model.
5. Reversal tables (once decoded) as the defensive system.

## References (present-references rule)

- western-heart `teardown/virtual-pro-wrestling-2/FILE-TABLE-CATALOGUE.md`
  — the full extraction catalogue.
- VPWStudio (AKI-Club, MIT) — file formats, move-damage doc, Toki1
  field meanings.
- No Mercy re-extraction (western-heart main `11ebc898`) — methods,
  VADPCM decoder, AKI→Tekken3 retarget proof, Hidden 25 list.
