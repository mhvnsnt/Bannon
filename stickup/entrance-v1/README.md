# Stick-Up entrance v1 (in-place editable)

Deliverables: `stickup_entrance_v1.mp4` (16:9) and `stickup_entrance_v1_vertical.mp4` (9:16).

`edit.json` is the edit decision list (EDL). It holds every shot with its beat-locked frame range and its overlays (lower third, finisher titles, taglines, flashes).

To fix something in place, don't rebuild the video:
1. Edit `edit.json` (text, timing, overlays) and/or re-render ONE shot with `node sources/render/render.mjs --no-encode --out <root> --shots SU_XXX`.
2. Re-run `python3 sources/assemble/assemble_su.py edit.json stickup_entrance_v2.mp4` (add `--vertical` for the 9:16 cut).
3. Save the result as v2. Never overwrite v1.

The ENG frame folders live on the build box (`/workspace/game-kits/bannon-ottr/entrance/stick-up/build/eng/`) and aren't committed. The render specs here reproduce them.
