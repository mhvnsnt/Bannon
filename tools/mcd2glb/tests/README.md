# Gate A0 test fixtures

Two conversions of the 2K26 crowd child body `C_00.mcd`, for proving the
gate's A0 (indices) check both ways. See
`docs/CONVERTER_SECTION_LODS_FIX.md` for the full story.

| File | What it is | A0 verdict |
|------|-----------|------------|
| `C_00_prefixed.glb` | Pre-fix conversion (old `_parse_lods`): 12 meshes, only mesh 0 indexed | MUST FAIL (11 of 12 meshes unindexed — 10 triangle soup + 1 dropped index block) |
| `C_00_fixed.glb` | Fixed conversion (section-aware `_parse_lods`): 12 meshes, all indexed | MUST PASS (12/12) |

Quick check (from the repo root):

```bash
python3 -c "
import sys; sys.path.insert(0, 'tools/mcd2glb')
import verify_gate as vg
for p in ('tools/mcd2glb/tests/C_00_prefixed.glb',
          'tools/mcd2glb/tests/C_00_fixed.glb'):
    js, b = vg.load_glb(p); log = []
    vg.check_indices(js, b, log)
    print(p, '->', 'PASS' if log[0][1] else 'FAIL', '-', log[0][2][:120])
"
```

Expected: `C_00_prefixed.glb -> FAIL`, `C_00_fixed.glb -> PASS`.
