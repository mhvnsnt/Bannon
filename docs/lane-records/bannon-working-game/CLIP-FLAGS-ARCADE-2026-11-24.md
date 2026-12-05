# Clip flags for in-engine wiring + verification lane

Source: arcade fight/move program completion handoff, 2026-11-24 ~01:03 EST.
Program: 7,458 clips converted (K26Decode --decodebank, 100% verified), 232 clips +
89 paired moves retargeted onto the universal 175-joint rig (conjugation, no bone
limiting, no L/R flip), 841-line mechanics spec at docs/2k26-mechanics/,
playable proof v14 live at /moveset/. Landing via arcade round-2 coordinator
(PRs owed — arcade relays them as they open). L/R mirror ruling + proof sign-off
STILL PENDING from Mars — nothing flipped, showcase hold stands.

## Flags (do not treat as corrupt unless noted)

(a) VECTOR-WEIGHTS: BANNON_XFER_MESH carries 1,763 verts on the origin-pinned
    vector bone → black spike on root motion. Check repo character GLBs before
    in-engine play.
(b) RECEIVER ROOT SNAPS (~1 m in one frame, FAITHFUL source data — blend or
    re-stage the root, do NOT treat as corrupt): Brainbuster 2, Seated
    Cannonball, N.L. Suplex, Dropkick 8, rope climbs, motions 711/158.
(c) BELOW-MAT CLIPS — stage by clip: motions 1200/158 floor/ringside;
    1672 is a ~6 m fall.
(d) TELEPORT DEFECT (3 clips — real defect, fix direction documented by arcade):
    A343801F / 9BC5551F / 8747AFF0 (Standing Shooting Star ×2, Running
    Avalanche Splash) — retargeted Hips teleports +109/+172/+221 cm in ONE
    frame (f13–f20); renders pass but live 60 fps shows a 1-frame jump.

## Landing catches (round-2 owns; verify at merge)

- selection-all-verified.json MUST BE MERGED (Lane A extended it with conversion
  fields, B2 with the retarget key — never land one over the other).
- Retarget-batch note supersedes the 4022 delivery-#1 note.
- v14 lands AFTER the v13 PR merges.

## Correction

'1,952' was moves with a VPW2/KoC2 preview equivalent, NOT AnimIT clips.
The true converted set is 7,458 clips (0 hash overlap with the 234 landed).
