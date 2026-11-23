# NAKAMURA ERA HAIR FIX — lane brief (Mars ~13:00, 2026-11-22)

Spawn attempted twice; both failed on backend DB pool timeouts. Retry the
spawn — this brief is the task.

The young KoC2 era attire on the NOAH base
(~/workspace/bannon-nakamura-noah-swap/era/raja_ascendant_era_koc2.glb) has
the WRONG hairstyle. Mars sent a reference photo
(~/workspace/user/files/1000185876_19_kvby.png — a screenshot of a real-life
photo of young Nakamura, ~2004: medium-length dark shaggy hair, swept across
the forehead, longer on the sides, covering the ears, NO shaved side, light
goatee).

Give the ERA attire that hairstyle — longer, shaggy, swept — matching the
photo. Sources: the KoC2 Nakamura hair mesh (glb_fullcolor 05315_1, already
used for the hair texture) is the era-correct hair; graft/restyle it onto
the NOAH head, or lengthen/restyle the existing hair mesh — whichever reads
closest to the photo. Keep everything else as-is (silver pants, orange
boots, beard, normal skin, bare chest).

Do NOT touch the OTHER NOAH attire (the default NOAH model) — the
shaved-side cut STAYS there as its own look.

Re-render front + 3/4 in the real 2K26 idle + head zooms, eye-check against
the photo, and replace the era GLB in the swap push kit
(~/workspace/bannon-nakamura-noah-swap/era/ + note it in PR_BODY.md) with
the fixed version — the resume lane pushes it when #342 + the landing NOAH
PR land. Gate: verify_era.py must still pass 12/12.

Workdir: ~/workspace/bannon-nakamura-hair-fix/. Report back with the renders.
