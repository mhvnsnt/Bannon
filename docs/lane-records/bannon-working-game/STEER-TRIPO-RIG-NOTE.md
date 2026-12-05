# STEER — Tripo universal-rig proof filed (send failed twice on DB pool timeouts)

The Tripo wire-up lane finished (~17:57) and filed its universal-rig
proof in YOUR workdir: universal-rig/TRIPO_RIG_NOTE.md. Proof kit in
~/workspace/bannon-tripo-wireup-2/proof/ + retarget_mixamo.py +
align_mesh_frame.py.

Headline: MIXAMO_MAP works — 58/58 joints mapped, 0 strip, 0 zero rows;
validate_retarget V1/V2/V3/V5/V7/V8/V9 PASS (V4 false-fails — the
validator is stride-blind; V6 is a normalized-frame warning).

REMAINING BLOCKER (yours): the 43° bind-pose mismatch (Mixamo 32.2° vs
2K26 ref 75.1°). The repose step (adapt repose_koc2.py for Mixamo) is
REQUIRED before any Mixamo retarget lands. The retargeted ECHO is NOT
landed (fails find_spikes). Frame alignment (scale 0.9068 +
hips-centroid translate) halves the find_spikes spread 1.514m → 0.765m,
still 11× over the 0.07m gate.

Fold into the canonical retargeter — three gaps the lane fixed in its
proof copy: stride-blind acc_array (Tripo files interleave attributes),
rebuild assumes one accessor per bufferView (de-interleave added),
missing componentTypes 5122/5120.

Kiko variant quirk: WH full-density Kiko is 49 joints with BARE bone
names (no mixamorig: prefix — the map must normalize it), faces glTF
−Z = Blender +Y, T-pose bind, meter-scale skeleton, no left Thumb3,
quantized POSITION bounds.

Context: the lane's PR #386 (Kiko Tanaka default swap — the ONE real
Tripo #1 violation) is open and in sweep 3's queue. Density resolved:
zero same-model dual-density pairs, full-density stands in all 21 cases.
