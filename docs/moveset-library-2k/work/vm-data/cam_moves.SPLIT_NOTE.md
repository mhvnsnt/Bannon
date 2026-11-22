# cam_moves.json — split note

The full decoded CAMMoveData dump (`cam_moves.json`, 14,999 records,
5,011,632 bytes) could not be pushed as one file: the GitHub push
transport rejects the request (HTTP 413, request body too large), even
though the file is UTF-8 text inside the snapshot size limit. So it is
stored here as 4 chunk files, each a valid JSON array:

| File | Records (field `i`) | Count |
|---|---|---|
| `cam_moves_part1.json` | 0–3749 | 3,750 |
| `cam_moves_part2.json` | 3750–7499 | 3,750 |
| `cam_moves_part3.json` | 7500–11249 | 3,750 |
| `cam_moves_part4.json` | 11250–14998 | 3,749 |

Reassemble (byte-identical record list, verified at split time):

```python
import json
moves = []
for n in range(1, 5):
    moves += json.load(open(f"cam_moves_part{n}.json"))
assert len(moves) == 14999
```

Original single-file SHA-256: `dc0cd1496a417dc3f287788c8b2cbf16b4b51f60dec24c37d249fcc81c67f40d`
Original file: `~/workspace/moveset-library-2k/work/vm-data/cam_moves.json`
(SPEC.md references `cam_moves.json` — read the 4 parts above instead.)
