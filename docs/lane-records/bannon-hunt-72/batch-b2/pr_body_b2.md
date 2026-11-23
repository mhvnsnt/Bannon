## Batch B2 — celeb stand-ins (Hunt-72 follow-up)

Batch B found no real models anywhere for Pusha T, Lil Keed, or BeatKing, and
only unverified leads for Young Thug. Per Mars's stand-in rule (nobody stays
procedural — everybody gets somebody from mods or games), this batch wires the
closest indie wrestler's WWE 2K mod model onto each of the 4 unwired celeb
characters, clearly labeled as a STAND-IN (not canon) in the bio and in
`model_sources`.

| Canon key | Real person | Stand-in model | Source mod | Joints |
|---|---|---|---|---|
| KRUSHA_P | Pusha T | Chris Bey | thirteen, WWE 2K26 | 274 |
| PRINCE | Lil Keed | Carmelo Hayes (MITB) | dwebb199, WWE 2K24 | 209 |
| CLUB_GOD | BeatKing | Keith Lee (AEW) | Breezus, WWE 2K24 | 128 |
| SLIME | Young Thug | Trick Williams (RR26) | Jebuscrisps, WWE 2K26 | 266 |

- `model_sources.json`: 96 → 100 characters. Both HTMLs regenerated
  (4 new defaults, 4 new library rows, brick 100 chars; nothing removed;
  all 1,368 movement-brick lines from #303 preserved).
- Gate A0–A7: **4/4 PASS**. Pose tests: 4/4 PASS. Front + posed renders
  look-checked (see `docs/hunt72-batch-b2-celebs.md`).
- Chris Bey needed a **head graft**: thirteen's baseModel.mcd ships NO M_Head
  geometry (verified by binary inspection — MBfD nmodels=8). M_Head (4,037
  verts) grafted from Trick Williams' 2K26 GLB (same 175-bone skeleton,
  verified identical), textured with Chris Bey's own head_color.dds. The
  floating mirror-panel vest shell + vest fragment were also removed (their
  vest body was lost to the converter's same-name dedup — flagged below).
- `gen_model_wiring.py`: NEW_CANON +4 keys, plus a bonemap idempotency fix
  (a later lane extended the Spine2 row with 'J_Chest', so the generator
  asserted out on the current HTML).

PRETTY_FLACKO (ASAP Rocky) is UNWIRED in this batch: the Travis Scott GTA
model is not in hand (browser download failed, needs a retry + approval) and
the Fortnite skin needs a ~30GB FModel extraction lane. See the docs file.

### Flags for the coordinator / toolchain owner (not in this PR)

1. **PR #264 merged WITHOUT the wave-3h BONE-variant fix** — web-upgrade's
   `mcd.py` still exports 2K24-layout `.mdl` files unrigged (Carmelo/Keith
   first converted with 0 joints here). The union is owed (PR #269 carries
   it). This batch's GLBs were converted with the union applied locally.
2. **Converter same-name dedup** drops the Chris Bey 2,595-vert vest body +
   one earring; A4 doesn't catch it.
3. **Gate A3 head-check gap** for head-in-body models; **A1 hole** (passes
   0-joint GLBs as "static prop").
