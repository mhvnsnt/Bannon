"""Measure the sliding-clothesline (11704a000, 650300B75FD7102D) fist reach
at contact (f16) in the hips frame, reusing detail_clips.detail() — the same
method as the chop measurement (42.3 cm)."""
import sys

sys.path.insert(0, '/home/hatch/workspace/bannon-toxin-perfected/strikes')
from clip_fk import Rig26  # noqa: E402
from detail_clips import detail  # noqa: E402

d = detail(Rig26(), '650300B75FD7102D')
print('frames:', d['frames'], 'move:', d['move'])
for j in ('J_Wrist_L', 'J_Wrist_R', 'J_Elbow_L', 'J_Elbow_R'):
    fwd = d['out'][j]['fwd'] / 100.0  # cm -> m
    print(f'{j}: f16 fwd={fwd[16]:.3f} m  max-f0-90={fwd[0:91].max():.3f} m')
print('hips height f0/f16/f90 (m):',
      f"{d['hips_h'][0] / 100:.2f} / {d['hips_h'][16] / 100:.2f} / {d['hips_h'][90] / 100:.2f}")
