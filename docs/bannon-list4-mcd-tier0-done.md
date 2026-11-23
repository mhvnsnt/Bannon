# Task 4 — .mcd to GLB (13 weapons) + Tier 0 bf02 + announce-table — DONE / BLOCKED items

**Date:** 2026-11-22 · **Lane:** bannon-list4 · **Repo:** mhvnsnt/Bannon (private)

## 0. Headline

- **13/13 weapon GLBs: already existed, re-verified this lane** — they were
  converted by a prior lane (2026-11-22, `~/workspace/bannon-weapons-glb/glb/`,
  20.5 MB). No re-conversion was needed or done: every GLB reloads in trimesh
  5.2.2 with verts/tris exactly matching `INVENTORY.md` and the `mcd.py` parse
  totals. The brief's "zero .mcd files in workspace / tools absent" is stale:
  `tools/mcd2glb/mcd.py` + `mcd2glb.py` (+ dup-fix `mcd2glb_dup.py`) are pinned
  at `~/workspace/bannon-100-mcd-props/tools/`, and no loose `.mcd` exists
  anywhere under `~/workspace` (re-confirmed: `find -iname '*.mcd'` → 0).
- **Decimation: 2 new GLBs produced this lane** — door 146,073 → 29,751 tris
  (−80%); cone 142,433 → 109,739 tris (−23%, automatic floor — see §2.2).
  Weapons total with dec versions: 470,729 → **321,713 tris**.
- **Tier 0 bf02 decodes: VERIFIED DONE on main 2026-11-20 — not redone.**
  What remains is wiring, and the wiring gap is now pinned to two exact edits
  (§3). The live v150 build does NOT contain Tier 0 yet (0 mentions).
- **Announce table: NO new measurement possible from this sandbox.**
  The 0006/0007 `.mcd` files exist only inside bakedfile01 on the Oracle VM;
  no copy in any mod zip, no announce GLB anywhere in the workspace. The
  standing measurement remains the UE slot default 240 × 75 × 76 cm (Bannon
  default, NOT a 2K26 mesh measurement). Exact VM step is §4.

## 1. The 13 weapon GLBs — re-verified this lane

Location: `~/workspace/bannon-weapons-glb/glb/` (15 files now, 27,960,480 B
total incl. the 2 new decimated GLBs). Re-verified with trimesh 5.2.2
(`~/workspace/bannon-rings-6-8/.venv`, which had trimesh but no
`fast_simplification` until this lane installed it — see §2). All counts
match `bannon-weapons-glb/INVENTORY.md` exactly.

| Prop ID | File | Meshes | Verts | Tris | GLB bytes |
|---|---|---|---|---|---|
| 0005 | `0005_table.glb` | 3 | 29,913 | 40,989 | 2,167,232 |
| 0046 | `0046_safety_cone.glb` | 1 | 99,288 | 142,433 | 6,874,460 |
| 4112 | `4112_kendo_stick.glb` | 3 | 3,623 | 3,728 | 263,172 |
| 4124 | `4124_icepick.glb` | 1 | 786 | 1,312 | 50,920 |
| 4125 | `4125_clown_shoe.glb` | 1 | 2,707 | 4,126 | 200,364 |
| 4128 | `4128_crowbar.glb` | 1 | 258 | 272 | 17,236 |
| 4328 | `4328_rr_chair.glb` | 3 | 9,920 | 13,922 | 726,144 |
| 4412 | `4412_large_door.glb` | 3 | 93,306 | 146,073 | 6,854,496 |
| 6333 | `6333_guitar.glb` | 3 | 43,601 | 70,703 | 3,223,056 |
| 9299 | `9299_casket.glb` | 12 | 64,600 | 46,054 | 3,652,492 |
| 9426 | `9426_thumbtack.glb` | 1 | 123 | 109 | 9,228 |
| 9431 | `9431_thumbtacks_pouch.glb` | 2 | 632 | 596 | 42,336 |
| 7962 | `7962_microphone.glb` | 1 | 419 | 412 | 26,588 |
| **Total** | | | | **470,729** | **20,543,216** |

Sources (unchanged from prior lane): free mod packs in `~/workspace/bannon-mods/`
(GOLDENMODDERS, Jumbo vol.1, Icepick Rulz, Running With Scissors, Halloween
Pumpkin, IRL BakeMe, Enzo & Cass ports). Converter: repo `tools/mcd2glb/`
@ `3e65f2ab`. Casket note stands: rebuilt with the local dup-name fix
(`mcd2glb_dup.py`); the 10 `*_Col` collision boxes are still render meshes
in that GLB — loader should skip `*_Col` or use them as colliders.

No `.mcd` file was extracted or converted this lane because there is nothing
left to convert among the 13: all 13 sources were already converted. The 10
unconverted variant blobs from the prior lane (0005 with-legos, light-tube
table/door/crutch, pumpkin door, etc.) are variants, not the 13 — out of
scope here, resume list is in `bannon-100-mcd-props.md` §2c/§5.

## 2. Decimation — cone 0046 + door 4412 (NEW this lane)

Tooling: `@gltf-transform/cli` 4.5.1 via npx (meshoptimizer simplify) +
`fast-simplification` 0.2.0 pip-installed into
`~/workspace/bannon-rings-6-8/.venv` (trimesh 5.2.2 was already there).
Method that worked: `weld` first, then `simplify --ratio 0.1 --error 0.01`.
Originals untouched (mtimes still Nov 22 21:38); decimated files are new
siblings, `*_dec.glb`.

### 2.1 Results

| File | Tris before → after | Verts before → after | Bytes before → after | SHA-256 (first 16) |
|---|---|---|---|---|
| `0046_safety_cone_dec.glb` | 142,433 → **109,739** (−23%) | 99,288 → 30,225 | 6,874,460 → 2,231,836 | `445924a40fdd14aa` |
| `4412_large_door_dec.glb` | 146,073 → **29,751** (−80%) | 93,306 → 22,465 | 6,854,496 → 1,620,920 | `99f17e6368865c30` |

Both verified: glTF 2.0 magic, declared length == actual file size, reload in
trimesh, UVs (`TEXCOORD_0`) and skinning (`JOINTS_0`/`WEIGHTS_0`) preserved.
BBox drift: cone ≤ 5 mm (y-max 0.264 → 0.259); door ≤ 13 mm
(M_Table_01/02 z −0.841 → −0.828, 0.856 → 0.844). Door per-mesh:
M_Table_01/02 51,720 → 12,767 each, M_Table_03 42,633 → 4,217.

Weapons total with dec versions in place of originals:
470,729 − 32,694 − 116,322 = **321,713 tris** (cone+door combined 288,506 →
139,490). Against the 617k-tri live-build baseline, cone+door fall from ~47%
to ~23% of baseline.

### 2.2 Why the cone stops at 109,739 — diagnosed, not a tool failure

First attempt (simplify alone, default error 0.0001): cone 142,433 → 142,289,
door 146,073 → 139,112 — the error bound quit immediately. After `weld` +
error 0.01 the door fell 80% but the cone only 23%. Retries at error 0.02,
0.05 and `--lock-border false` all land at the same ~109k — error and borders
are NOT the limiter. Topology is:

- Cone `_0046`: **5,897 disconnected components**, largest 494 tris;
  5,697 components < 100 tris, 318 single-tri. Door meshes: 1,468–1,539
  components each, same pattern. Neither mesh is watertight.
- meshoptimizer cannot collapse across components, and the bulk of the tris
  live in the thousands of tiny shells — so ~109k is the topology-preserving
  floor for this mesh. Weld merged duplicate verts (99k → 30k) but the
  components stay separate shells.

### 2.3 Rejected: aggressive quadric decimation of the cone

`fast_simplification.simplify(pts, faces, target_reduction=0.9)` (pure
position quadric, ignores UVs/skinning) reached 19,783 tris — but the shape
broke: bbox z-min −0.421 → −0.267 (**−15.4 cm**, base/skirt collapsed),
volume 0.0107 → 0.0009. NOT shipped; no file kept (its export also hit
`/tmp` full — see §2.4). The cone needs manual retopo / component-aware LOD
work, or the 109,739-tri version is accepted for phone (still ~18% of the
617k baseline on its own — flag for the phone_play census).

### 2.4 Scratch-disk note

`/tmp` is a 512 MB tmpfs and was 99% full during this lane (my weld
intermediates filled it; one export failed `ENOSPC`). I deleted all my
`/tmp/*.glb` intermediates afterwards. It is still ~95% full from other
lanes' files — future lanes should use `~/workspace` scratch, not `/tmp`,
for multi-MB intermediates.

### 2.5 Still to do per weapon (unchanged)

Textures (`.dds` → WebP), colliders (`.hkt` → Rapier; casket `*_Col` handling),
wiring onto the 10 `BANNON_WEAPONS` entries + `BANNON_WEAPONS_2K26.html`,
then **VM git-push of the GLBs** (binaries — the API text push cannot carry
them; that includes the 2 new `*_dec.glb` files, +3.85 MB) + append +
`phone_play` census. Note: the live v150 build already references
`BANNON_WEAPONS` (15 mentions) with spawn/db code — the weapons brick is
wired; the GLB assets are the missing piece.

## 3. Tier 0 bf02 decodes — VERIFIED DONE, wiring gap pinned

### 3.1 Verification (all on repo default branch, 2026-11-22)

- `docs/2K26-PULL-TIERS.md` — SHA `64e1f892f8b6fe4874400d86e3ffbc5fc5423231`,
  dated 2026-11-20, lane bannon-2k26-boltin/pull-tiers, source WWE 2K26 v1.06
  (FitGirl), bf02 fully extracted on the Oracle VM. **Tier 0 decoded and
  landed — nothing re-decoded this lane.**
- `tools/2k26-pull-tiers/jsfb-walk.js` — SHA
  `d5c50122030b25d9ef0ac01e3cf1b0abc9845ae3` — **matches the task's
  `d5c50122` prefix exactly.**
- Landed Tier 0 assets confirmed present on main (both carry `_meta`:
  generated 2026-11-20, lane bannon-2k26-boltin/pull-tiers, bf02 source):
  `assets/creation/wwe2k26-tier0-entrance-assignments.json` (SHA `738199d8…`),
  `assets/modes/wwe2k26-mygm-stars.json` (SHA `5db15911…`), plus per the doc
  `assets/creation/wwe2k26-tier0-teams.json`,
  `assets/matchtypes/wwe2k26-match-creator-tables.json`,
  `assets/modes/wwe2k26-universe-data.json`,
  `assets/data/wwe2k26-tier23-tables.json` (Tiers 2–3).
- Counts per doc: 631 entrance sets, 606 victory rows, 2,080 hash-registry
  rows, 304 motion-table rows, 302 trons, 40 teams, 156 match-creator
  configs, 29 universe shows, 479 MyGM stars (all named), 63 star phrases.
- Runtime brick exists on main: `tools/bricks-2k26/BANNON_2K26_TIER0.html`
  (SHA `b3912ad9…`), kill switch `localStorage bannon_2k26_tier0 = "off"`.
- Tier 1 (Sdb strings) stays BLOCKED (2K26 `.sdb` file-level encryption —
  see the doc §Tier 1); Tier 4 is plan-only. Neither is this task's scope.

### 3.2 The wiring gap — what remains

Live build check: full download of
`http://132.145.194.139/bannon/BANNON_v150.html` (5,614,597 B, same size as
the 2026-11-22 VM report) contains:

| String | Mentions in live v150 |
|---|---|
| `BANNON_2K26_ENTRANCE` | 4 |
| `BANNON_2K26_MATCHTYPES` | 4 |
| `BANNON_2K26_MODES` | 4 |
| `BANNON_WEAPONS` | 15 |
| `TIER0` / `tier0` / `2K26_TIER0` | **0** |

So the sweep bricks ARE in the live build, the weapons brick IS in the live
build, but **Tier 0 is not wired into the build at all**. Root cause found
in the repo — `tools/bricks-2k26/append_bricks.py` (SHA `c85dbac5…`):

```python
BRICKS = [
    "tools/bricks-2k26/BANNON_2K26_ENTRANCE.html",
    "tools/bricks-2k26/BANNON_2K26_CHAMPIONSHIPS.html",
    "tools/bricks-2k26/BANNON_2K26_MATCHTYPES.html",
    "tools/bricks-2k26/BANNON_2K26_CREATION_EXT.html",
    "tools/bricks-2k26/BANNON_2K26_MODES.html",
]
```

`BANNON_2K26_TIER0.html` is **not in the list**. Wiring is therefore two
edits + one run, all needing a repo checkout (VM or a git-authed machine —
not doable from this sandbox: no local checkout, `gh` not logged in, no VM
SSH creds here):

1. **Add the brick to the list** in `tools/bricks-2k26/append_bricks.py`:
   add `"tools/bricks-2k26/BANNON_2K26_TIER0.html",` to `BRICKS`
   (after `BANNON_2K26_MODES.html` keeps the Tier 0 brick last).
2. **Fix the brick's header marker first** — `append_bricks.py`'s
   idempotency check looks for `<!-- BANNON · 2K26_TIER0` (marker derived
   from the filename), but the brick's actual first line is
   `<!-- BANNON_2K26_TIER0 v1.0.0 — ...` (compare the ENTRANCE brick, which
   correctly starts `<!-- BANNON · 2K26 ENTRANCE v2 — ...`). Without this
   fix, every re-run of the script would append the Tier 0 brick AGAIN.
   Change the brick's first line to `<!-- BANNON · 2K26_TIER0 v1.0.0 — ...`
   (rest of the comment block unchanged).
3. **Run it on a checkout and deploy:**
   `python3 tools/bricks-2k26/append_bricks.py` (appends to
   `BANNON_v150.html` + `BANNON_v150.src.html`, idempotent via marker
   check), commit, then `bash tools/hosting/deploy.sh` on the VM and
   re-verify the live build contains `TIER0`.

Why the edits were NOT pushed from here: edit (2) rewrites the whole brick
file, whose embedded `__DATA_JSON__` is too large to read back whole through
the API path available in this sandbox — a blind full-file rewrite risks
corrupting it. Edit (1) alone would create the double-append hazard. Both
belong in one checkout commit. Exact diffs are specified above; no
re-decoding is needed for any of it.

## 4. Announce table — no new measurement (VM-only source)

- **No 0006/0007 `.mcd` anywhere reachable:** not in any of the 25 mod zips
  in `~/workspace/bannon-mods/` (zip listings grepped for 0006/0007/4407/
  4408/4409/Announcer → 0 hits), not in the extracted CAK dirs, no loose
  `.mcd` anywhere in the workspace, no announce-table GLB in the workspace
  (only `0005_table.glb` — the wrestling table — and branding PNGs of
  announce-table art). The `.mcd` files live only in bakedfile01 on the VM:
  `Props/0006_Announcer_Table/0006_Announcer_Table.mcd` (534,088 B),
  `Props/0007_Announcer_Table_Cover/0007_Announcer_Table_Cover.mcd`
  (112,928 B), plus '22 variants 4407/4408/4409 — all per
  `tools/2k26-everything-sweep/extracts/extract_props.txt` (local copy in
  `~/workspace/bannon-2k26-announce-table/extract_props.txt`).
- **Standing measurement (unchanged):** UE slot default **240 × 75 × 76 cm**
  (`BannonArenaBuilder.cpp` `BuildRingside`, two tables at X −120/+140 cm,
  centre Y −469.5 cm, top Z 76 cm, canvas 1024×256) — a Bannon-authored slot
  default, NOT a 2K26 mesh measurement. Full spec:
  `~/workspace/bannon-2k26-announce-table/announce-table-measurements.md`.
- **Exact VM step to finish it** (from that file §4, unchanged): on the VM,
  extract bakedfile01 with Aurora CAK Foundry, pull 0006/0007 (+4407/4408/
  4409) `.mcd` + `PropConfig.jsfb`, convert with
  `tools/mcd2glb/mcd.py`, measure with `tools/scale/measure_glb.py`
  (GLB units are metres), decode PropConfigs with
  `node tools/2k26-pull-tiers/jsfb-walk.js`, read cover DDS headers for true
  texture px, and grep per-arena placements in
  `assets/reference/wwe2k26/arenas/wwe2k26-arena-propsets.json` (branch
  `muse/web-upgrade` only, PR #369).
- **VM status this lane:** HTTP up but flaky from this sandbox — root `/`
  answered 200 in 0.24 s once, then two curls timed out (exit 28), then a
  full 5,614,597 B download of `BANNON_v150.html` succeeded. No SSH access
  from here (no credentials, no `~/.oci`, `oci` CLI not installed) and no
  `/data/2k` paths — so no extraction was possible here. No Oracle money
  spent; no restore needed (VM is up).

## 5. Open items / next steps

1. **VM git-push** the 15 GLBs in `~/workspace/bannon-weapons-glb/glb/`
   (13 originals + 2 new `*_dec.glb`, 27.96 MB total), then append +
   `phone_play` census — the census will judge whether the cone's 109,739
   tris is acceptable or needs manual retopo.
2. **Tier 0 wiring:** apply edits §3.2(1)+(2) in one checkout commit, run
   `append_bricks.py`, deploy, verify `TIER0` in the live build.
3. **Cone manual LOD** (if the census flags 109k): the automatic floor is
   diagnosed (§2.2); a hand-built low-poly cone or component-aware rebuild
   is the remaining path — the aggressive quadric attempt is proven to break
   the silhouette (§2.3).
4. **Announce-table measurement:** VM-only step (§4) — needs someone with
   VM SSH + the 2K26 install at `/data/2k/extracted/2k26-subsets/`.
5. Textures (`.dds` → WebP) and colliders (`.hkt` → Rapier) for the 13
   weapons — still open from the prior lane.
