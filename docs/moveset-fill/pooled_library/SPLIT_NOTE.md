# pooled_library.json — split note

The original `pooled_library.json` (27,144,250 bytes) exceeds the ~3 MB per-batch
push limit, so it is stored here split into 9 chunk files, each a valid JSON
object shaped like the original: `{"meta": <meta>, "moves": [<slice of the moves list>]}`.
Chunks are in order: part01 holds moves[0..], part02 continues, and so on.

Original file SHA-256: `15f04a5edb309ee765594604cb3edd60072446f54730797339f5f4c03d1b60fd`

## Chunk map

| file | moves | bytes | sha256 |
|---|---|---|---|
| pooled_library.part01.json | 2279 | 3292645 | `c53bc85f10bcd550a15b61d347c567ec3003c24f52ceaf19f1161b3d5aa0921a` |
| pooled_library.part02.json | 2297 | 3283000 | `2b835418bad83c7f0ecd396feeb8fb9c7959b9c4b5598524b07fcc820b129bb2` |
| pooled_library.part03.json | 2290 | 3273120 | `c278cf153e6be0d8028a220e7af9cc3ae14b7dc944cad1b73fdfe87d85686fa5` |
| pooled_library.part04.json | 1990 | 3294541 | `f18e198336a6cb9e994553c9a9491f4e805265d9706f3fcdc253525d508eb034` |
| pooled_library.part05.json | 1364 | 3318455 | `276d08fbc3f9f840fdf39b7274ab6c02260ee14094a70d748e762fcdaf8cf550` |
| pooled_library.part06.json | 1789 | 3305997 | `8456abfe473e884899bccc52e2ad5142af54f013bd3931256878fcc4110672dc` |
| pooled_library.part07.json | 885 | 3402783 | `a48a67409635a67773420370abd2a4b56798a52603e4df9111a5de5dcf24e43c` |
| pooled_library.part08.json | 462 | 3429291 | `1486291698c80810fe748f652592097b9e9a47184f8671a65485a0e38b34888b` |
| pooled_library.part09.json | 91 | 624198 | `ebbe1c2382df609daa3d4b2c0a71b0f8feadb7ede217ba272c7aa8969f69380f` |
## Reassembly (Python)

```python
import json, glob
merged = {"meta": None, "moves": []}
for path in sorted(glob.glob("pooled_library.part*.json")):
    d = json.load(open(path))
    if merged["meta"] is None:
        merged["meta"] = d["meta"]
    merged["moves"].extend(d["moves"])
json.dump(merged, open("pooled_library.json", "w"), indent=1, sort_keys=True)
```

Note: reassembly reproduces the same data (same meta + same moves list, in order);
byte-for-byte equality with the original depends on the original's formatting, so verify
by comparing the parsed JSON (e.g. `json.load` equality), not raw bytes.
