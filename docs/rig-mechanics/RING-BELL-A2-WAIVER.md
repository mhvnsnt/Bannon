# Ring Bell Staff — A2 Waiver (W1 follow-up)

**File:** `assets/models/2k26/ring_bell_staff_2017/base.glb`
(character RING_BELL_STAFF). **Branch:** `muse/web-upgrade`.
**Lane:** h5b, 2026-11-23. **This PR:** 1 retargeted GLB + 1 label
refresh + this waiver doc.

Nothing in this document is called "perfected" — that word is Mars's
call only. Gate verdicts below are what the tools measured.

## 1. The waiver (coordinator ruling, decided)

The working-game coordinator ruled (2026-11-23): grant a DOCUMENTED
A2 waiver for this ONE file only, record the render evidence + the
waiver in the gate report, and file the probe fix (skip
uniform-texture regions in A2) as a tool-owner follow-up. The gate
tool was NOT modified by this lane.

Scope: this waiver covers ONLY `ring_bell_staff_2017/base.glb`. It
does NOT cover the 18 W1 referee base-body failures — those are a REAL
UV defect (render-proven brown grid instead of stripes; a converter
follow-up), untouched by this lane.

## 2. Why the A2 failure is a false positive

The file fails A2-ONLY with numbers IDENTICAL across two independent
runs (W1 lane h2i + this re-run, same live source):

- thigh 0% (n=54, min 55%)
- chest 84% (n=1806, min 85% — marginally below threshold)
- shin 0% (n=120, min 80%)
- face 95% (n=830, min 60%)

A2 measures UV orientation by texture direction. This outfit is SOLID
BLACK — there is no visible texture direction to orient, so the
orientation reading is meaningless on it (the leg UV islands are
likely rotated 90° in the atlas, invisible on black). V4b PASS proves
the UVs are byte-identical to the source: the reading is a
source/converter property, not a retarget defect.

## 3. Render evidence

Two render sets, both confirming a correct solid-black outfit:

- **W1 set** (`universal-rig/w0-w1/renders_w0/ring_bell_staff_2017__base_bind.png`
  + `_posed.png`, lane h2i): perfect solid-black outfit in bind + posed
  (fake-Euler diagnostic pose) — correct textures, clean deformation
  (elbow/knee/spine flex, no tears).
- **This lane's set** (`universal-rig/w5/renders/ring_bell_staff_2017__base_bind.png`
  + `_idle.png` + `_idle_front.png`): bind + REAL 2K26 idle frame
  (Entrance 8407 f=1355, 60 bones applied; EEVEE, 768×1024, 3/4 +
  front views) — solid-black turtleneck, trousers, shoes and belt in
  all three views; arms hang naturally in the idle; no brown grid, no
  tears, no spikes. Eye-checked PASS.

## 4. Disclosed minor: 4 tiny chest triangles in the idle frame

The idle-frame renders show 4 tiny (~2–4 px at full frame)
skin-colored triangles on the upper chest (2 per side, near the
collarbones), visible in both idle views, ABSENT in bind and in the
W1 fake-Euler posed render. This is a pose-dependent micro
poke-through of chest skin through the shirt under the idle frame's
shoulder/spine motion (LBS offset-surface divergence class — the
skin swings slightly past the shirt shell in the pose).

Disposition: disclosed, NOT fixed. It is not a gate failure (no gate
checks poke-through; A5 99.75%, flip CLEAN, pose/clip PASS), it is
invisible at full-frame distance, and fixing it would be a geometry
edit (pushing shirt verts), which would break V4 and invalidate the
gate pass. If the coordinator wants it chased, it belongs to a
garment/skin follow-up (diagnose by camera raycast per the
STEER-MODEL-GAP-LESSONS rule; push the exact covering triangles).

## 5. Full pipeline verdict (re-run, this lane)

LIGHT retarget (W1 route) against the fixed-Cody reference
(w2/refs — the verified substitute; the bannon-2k-skinning path is
gone). Source: 718,788 bytes, 175 joints, core 175/175, inverted
frame (head y 0.398 m). Output: 743,376 bytes.

| Check | Result |
|---|---|
| Joint map | 175 identity / 0 ancestor / 0 position / 0 strip; 0 stripped mass, 0 truncated, 0 stray repairs |
| Validate V1–V9 | PASS, no warnings (V6 median 52.9 mm, p90 114.4, max 317.6) |
| Flip check | CLEAN (max tri edge 0.225 m, 0 tris > 0.5 m) |
| Pose test | OK — no blades (max disp 0.741 m) |
| Clip playback | PASS (Reach-Chop f10–80; max disp 1.653 m < 3.0; jump 0.328 m < 0.5; 55/55 driven deformers move >1 cm) |
| Gate A0/A1/A5/A6/A8/A9/A10/A11/V4b | PASS (A5 99.75%, 9764/9788; A10 0 verts on `vector`; A11 100%, 5952/5952; V4b geometry bytes identical to source) |
| Gate A2 | FAIL — **WAIVED** (see §1–§2) |
| Vector strip | not needed (A10 PASS on first gate run) |
| Label | `175-joint 2K26 universal (named retarget, fixed-Cody donor)` (base head `09eb8c99`, blob `3ccf9210`) |

## 6. Tool-owner follow-up (filed, not done here)

**A2 probe fix:** skip uniform-texture regions in the A2 UV-orientation
probe. On a solid-color garment the probe's orientation reading has no
signal — it should report N/A (or skip the region) instead of 0%.
Owner: whoever owns `verify_gate.py` / the gate suite. This lane did
not modify the gate tool.
