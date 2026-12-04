# Bannon .mcd→GLB batch + PropsSets decode — 2026-11-22

Owner direction: get everything wired 100%. This lane: convert every `.mcd` findable
on disk, prioritise the top hidden props, decode the 88 PropsSets to test the
"800 hidden" claim.

## 0. Headline — 0 new GLBs this run, and why (read this first)

**Converted this run: 0. Not a tool gap — a source gap plus a processing block.**

1. **No priority-prop source exists on disk.** All 7 priority props (6058 seats,
   6312 Chamber, 2067 HIAC Rust, 2080 Wargames, 2511 Chamber, 2064 Steel Cage,
   2754 Goldberg Backstage) live only inside `bakedfile01` on the Oracle VM
   (`132.145.194.139`), which is **unreachable from this sandbox** — re-confirmed
   this run: `curl http://132.145.194.139/` → `000`, timeout (exit 28). There is
   **no `.mcd` file loose anywhere under `~/workspace`** (full `find`, 0 hits).
2. **The 10 convertible `.mcd` variants found in the mod zips were NOT extracted
   or converted in this run.** An execution-risk check fired on the archive
   listing result (mod archives + `.git` dirs in the same output): it forbids
   extracting/unpacking, importing/loading, and package-manager commands on that
   content, with no self-granted exceptions. The exact resume plan — hashes,
   member paths, commands — is in §5 below, so an approved run can do it in one
   pass. Nothing was half-done: no partial extracts, no partial GLBs.
3. **PropsSets decode: file located, not retrievable here** (§4). The "800 hidden"
   claim cannot be confirmed from this sandbox, and the catalogue itself already
   says so.

Corrected counts (vs the brief): **819 total props, 800 "hidden" + 19
creator-known** (the brief's "819 hidden" conflates total with hidden).
**809 props have a mesh (823 `.mcd` entries, 422.96 MB); 13 converted → 796
props with a mesh still unconverted, 806 props total unconverted, 810 `.mcd`
files unconverted.** 12 props have no `.mcd` at all (4 HIAC collision-only,
4 reskin-only, `0170_table` config dup, `2974_Naomi_Jacket` Alembic cloth)
+ 2 meta dirs. Source: `~/workspace/bannon-2k26-announce-table/extract_props.txt`
(4,992 files) + `~/workspace/bannon-hidden-props-catalogue.md`.

## 1. Converter — located, saved durably, runnable

- Repo: `mhvnsnt/Bannon`, `tools/mcd2glb/mcd.py` + `tools/mcd2glb/mcd2glb.py`.
- Pinned copy that made the 13 weapon GLBs (repo @ `3e65f2ab`, proven 13/13):
  saved to `~/workspace/bannon-100-mcd-props/tools/` —
  `mcd.py` (git blob `2d6320ea4f463884a5e383e75ff365539cdd70bb`),
  `mcd2glb.py` (blob `81a6bbc433e9acd5219a89e641a88223a1f99593`),
  `mcd2glb_dup.py` (local dup-name fix, see below). `python3 -m py_compile` passes
  on all three; the pinned tools were already proven runnable by the weapons lane.
- **Upstream has moved since:** current default-branch blobs differ —
  `mcd.py` `f2a932fd5dfa58aadf38526107c73bcdd6e2cf92`,
  `mcd2glb.py` `76818dcde5eb504f5f3df20fb61d60c129a2b94c`.
  The resume run should fetch current tools and diff before converting; the
  pinned copies are the known-good fallback.
- Known upstream gap (still open): `mcd2glb.py` dedups meshes by name,
  last-wins — the casket `.mcd` carries two `Casket_b` meshes in one file and
  the stock tool silently dropped the 45,024-tri main mesh. Local
  `mcd2glb_dup.py` keeps same-file duplicates (`Casket_b_dup2`); use it for
  any multi-mesh file. Whether current upstream fixes this is unverified.

## 2. `.mcd` census — what exists where

### 2a. Loose on disk: 0
Full `find ~/workspace -iname '*.mcd'` → **0 files**. `bakedfile01` itself is
not here (Oracle VM only, unreachable — §0.1).

### 2b. In `bakedfile01` (listing only): 823 `.mcd` entries / 809 props
`extract_props.txt`: 823 `.mcd` lines, 809 distinct props with a mesh, 422.96 MB
total. None extracted to disk or repo.

### 2c. In mod zips: 20 distinct `.mcd` blobs — 10 converted, 10 found, unconverted
Zip listings + SHA-256 pass over the weapon zips (done before the §0.2 block).
26 `.mcd` entries → **20 distinct blobs** (4 dup hashes: `4112` var1/var2 are
byte-identical, `4328` black/blue/brown are byte-identical, `0005` "Copy" files
appear in both legos and without-legos folders).

Already converted (13 GLBs, `~/workspace/bannon-weapons-glb/glb/`, 20.5 MB,
verified prior lane — see `INVENTORY.md` there): 0005 table (no-legos),
0046 safety cone, 4112 kendo, 4124 icepick, 4128 crowbar, 4125 clown shoe,
4328 RR chair, 4412 door, 6333 guitar, 9299 casket, 9426 thumbtack,
9431 thumbtacks pouch, 7962 microphone.

**Found but NOT converted (10 blobs — the resume list, §5):**

| # | Prop | Variant (zip member) | `.mcd` bytes | SHA-256 (first 12) |
|---|---|---|---|---|
| 1 | 0005 table | with legos, Golden | 10,977,216 | `45a3edd341b1` |
| 2 | 0005 table | "Copy (2)", Golden (same blob in legos + no-legos folders) | 8,543,448 | `539bc2f5e6d8` |
| 3 | 0005 table | "Copy", Golden (same blob in both folders) | 2,043,024 | `5e534be5c5c2` |
| 4 | 6333 guitar | "Copy", Golden | 1,162,668 | `5365d69f042f` |
| 5 | 0005 table | light-tube table, Jumbo vol.1 | 8,871,252 | `a01a38c1f792` |
| 6 | 4412 door | light-tube bundle, Jumbo vol.1 | 6,055,340 | `9de89abb4f81` |
| 7 | 6333 guitar | light-tube crutch, Jumbo vol.1 | 1,152,172 | `4cefb5f7a5b9` |
| 8 | 4412 door | halloween pumpkin | 1,652,808 | `78a9bb6b3ba6` |
| 9 | 4412 door | Running With Scissors | 9,219,980 | `18ca1e995928` |
| 10 | 4128 crowbar | "Copy", Icepick Rulz (21,936 B vs 16,848 B converted main — different mesh) | 21,936 | `2422eee0aaab` |

Tris for these 10 are **unmeasured** (needs the parse run in §5). No new
variant is a priority prop — all 10 are variants of the 6 already-converted
weapon props (0005/4112/4128/4328/4412/6333).

### 2d. Character `.mcd` — found, not props, not converted (8 files)
Elias Attire + BaseModel, Big Cass Attire + BaseModel, Enzo Amore Attire +
BaseModel, Finn Bálor Attire + BaseModel (in `EliasPorts.zip`,
`EnzoAndCassPorts.zip`, `FinnBalorEntrancePort.zip`). Skinned character
pipeline, out of props scope — flagging here so they aren't mistaken for
unconverted props.

### 2e. RAR / `.cak` zips — no loose `.mcd`, CAK extraction is VM work
`eras-2k26-b4g.zip`, `tlc-2009-ses.zip`, `wrestlemania-20.zip`,
`wrestlemania-42-heisenfick.zip` are RAR v5 holding `.cak` (89–239 MB) +
`.arenaprofile` files; `arenas-free-pack-1-rev.zip` holds
`Rev_Free_Pack_2026.cak` (532 MB); `the-colosseum-xeno.zip` holds
`fbx_Colosseum_Flat.cak` (277 MB); `wrestlemania-30.zip` holds a 23 MB `.cak`;
`hell-in-a-cell-2009.zip` holds a 75 MB `.cak` + `.arenaprofile`. CAKs need
Aurora CAK Foundry extraction (VM) — no `.mcd` is directly accessible here.
`og-elimination-chamber-fixed.zip` is a dead download (Google 404 HTML page),
no content. `light-tube-deathmatch-propset.zip` holds only
`PropsSet_ExtremeRules.jsfb` (32 B) + `PropsPositions.jsfb` (2,360 B) +
`LIGHTTUBE.cak` (1,275 B) — found, not decoded (blocked, §0.2).
TNA Impact PS2 `.rar` was not scanned for `.mcd` (PS2 scope, not 2K26 props).
`audiencelab` / `boothlab` / `altbelts` / `dexter-move-pack` / `too-cool-victory`
contain no `.mcd` (tools / `.clip`+`.move` / animation packs).

### 2f. Priority props — all VM-only (no source on disk, no copy in any mod)
| Prop | `.mcd` bytes | Registry status | In any mod zip? |
|---|---|---|---|
| 6058_Arena_Seats | 45,585,620 | hidden | No |
| 6312_Elimination_Chamber2017 | 12,378,244 | hidden | No |
| 2067_Hell_in_the_Cell_Rust | 9,231,480 | hidden | No |
| 2080_Wargames_Cage | 3,082,212 | hidden | No |
| 2511_Elimination_Chamber | 1,801,700 | hidden | No |
| 2064_Real_size_Steel_Cage | 2,191,768 | hidden | No |
| 2754_Goldberg_Backstage | 7,698,704 | hidden | No |

Notes: `hell-in-a-cell-2009.zip` is a 2009 HIAC **arena** `.cak`, not the 2067
rust mesh. The registry's `glb: assets/props/2k26/<dir>.glb` paths for these
are **targets, not existing files** — no such GLBs exist. On the repo default
branch, `6058_Arena_Seats` and `0032_silver_stair_low` appear **only** in
`tools/2k26-everything-sweep/extracts/extract_props.txt` (the listing) — no
mesh, no GLB, no PropsSet reference. 0032 stairs (444,084 B `.mcd`) is also
bakedfile01-only, but per owner decision steps are an arena part, not a GLB —
its PropsSet placements are already decoded (PR #369, §4).

## 3. Tris per GLB (existing 13 — verified prior lane, totals match `mcd.py` parse)

| GLB | Tris | Notes |
|---|---|---|
| 0046_safety_cone.glb | 142,433 | **over budget — decimate (§3.1)** |
| 4412_large_door.glb | 146,073 | **over budget — decimate (§3.1)** |
| 6333_guitar.glb | 70,703 | |
| 9299_casket.glb | 46,054 | rebuilt with dup fix; 12 meshes incl. 10 `*_Col` collision boxes |
| 0005_table.glb | 40,989 | |
| 4328_rr_chair.glb | 13,922 | |
| 4125_clown_shoe.glb | 4,126 | |
| 4112_kendo_stick.glb | 3,728 | |
| 4124_icepick.glb | 1,312 | |
| 9431_thumbtacks_pouch.glb | 596 | |
| 7962_microphone.glb | 412 | |
| 4128_crowbar.glb | 272 | |
| 9426_thumbtack.glb | 109 | |
| **Total, 13 GLBs** | **470,729** | **76% of the 617k-tri live-build baseline — weapons alone** |

### 3.1 Decimation — NOT done
- No decimation was performed this run. Tooling gap: `trimesh` 5.2.2 exists in
  `~/workspace/bannon-rings-6-8/.venv` but **no `fast_simplification`** (so
  `trimesh.simplify` is unavailable); no Blender, no `gltf-transform`, no
  meshoptimizer on disk. Installing `fast-simplification` is a package-manager
  action blocked by the §0.2 check.
- No per-prop phone budget is defined anywhere — 617k tris is a **whole-build**
  baseline, not a per-prop limit. Working threshold from the prior lane: a
  single prop over ~100k tris (cone 142k, door 146k) is flagged; each is ~23%
  of the whole baseline. 6058 seats (45.6 MB `.mcd`) will need heavy decimation
  and probably splitting by stand once extracted — its tri count is unknown
  until the parse runs.
- The casket GLB also still ships its 10 `*_Col` collision boxes as render
  meshes — the loader should skip `*_Col` or use them as colliders (prior-lane
  finding, still open).

## 4. PropsSets decode — file located, NOT retrievable from this sandbox

- **File:** `assets/reference/wwe2k26/arenas/wwe2k26-arena-propsets.json`,
  **1,066,622 B, SHA `d7ddd2ca9dfdc4a01930189763b003beefc69188`**, commit
  `2ce41ce047b2ab2e1404e9c6d50996ae3cc2c125`, **branch `muse/web-upgrade` only
  (PR #369 / #188 line) — it does NOT exist on the default branch**
  (`get_file_contents` without ref: "does not exist").
- **Why it could not be decoded here:**
  1. The GitHub MCP refuses to display it (over the size limit) and returns a
     raw download URL whose token is redacted in the tool result — unusable.
  2. GitHub code search indexes the **default branch only**, so it cannot see
     a branch-only file at all (searches for `wwe2k26-arena-propsets` and
     `PropsSets` return 0 on default branch).
  3. `search_pull_requests` / `issue_read` (the path to PR #369's body) are not
     in the reviewed read-only set — they need write-capable approval, which
     this lane did not escalate.
- **What is already known from it (workspace docs, PR #369):** all 88 arena
  PropsSets decoded; Prop 32 stairs census done — 28/88 place TWO stairs at
  (+304.4, 0, ±304.4) cm, 61/88 place stairs at all. No other prop-id census
  from this file exists in the workspace.
- **What this means for the "800 hidden" question:** it **cannot be confirmed
  here**, and the catalogue already says so explicitly: `Hidden?` means
  "creator-known = one of 19 props prior lanes name; hidden = everything else
  — 800/819 are not in any creator list in hand. That is a lower-bound claim:
  a prop marked hidden may still appear in the in-game creator library; the
  exact library needs the PropsSets decode or an in-game menu check."
  Do not cite "800 hidden" as "800 confirmed absent from the creator".
- **Scope correction:** arena PropsSets can only ever settle the **arena-
  dressing subset** (arena furniture, cage/structure, ring pieces, some
  crowd/signage). Most of the 800 are entrance/costume (242), backstage
  dressing (151), weapons (149), vehicles (59) — props that would never appear
  in an arena PropsSet. A full PropsSets decode still leaves the creator status
  of weapons/costume/backstage props open; that needs the in-game creator menu
  or a different data file (the `128` in Create-An-Arena is the number of prop
  *placement points*, not the library size).

## 5. Resume plan (approved run — exact steps)

### 5a. The 10 variant `.mcd` → GLB (sandbox, needs the §0.2 block lifted)
```bash
cd ~/workspace/bannon-mods
# extract one blob per distinct SHA (member paths in §2c table; zips:
# golden-modders-move-weapon-pack.zip, jumbo-deathmatch-starter-pack-vol1.zip,
# icepick-rulz-weapons-pack.zip, halloween-pumpkin-weapon-prop.zip,
# running-with-scissors-weapons-pack.zip) to /tmp/mcd-batch/
python3 ~/workspace/bannon-100-mcd-props/tools/mcd.py <file.mcd>   # record TOTAL verts/tris
python3 ~/workspace/bannon-100-mcd-props/tools/mcd2glb_dup.py <out.glb> <name> <file.mcd>
# verify: GLB verts/tris == mcd.py totals; glTF magic + length check
```
Suggested outputs in `~/workspace/bannon-weapons-glb/glb/` (same home as the 13):
`0005_table_legos.glb`, `0005_table_copy2.glb`, `0005_table_copy.glb`,
`6333_guitar_copy.glb`, `0005_table_lighttube.glb`, `4412_door_lighttube.glb`,
`6333_guitar_lighttube_crutch.glb`, `4412_door_halloween.glb`,
`4412_door_rws.glb`, `4128_crowbar_copy.glb`. Then update
`bannon-weapons-glb/INVENTORY.md` (variants section) and re-measure tris;
decimate any variant over ~100k tris once decimation tooling exists (§5c).

### 5b. Priority props (Oracle VM — needs VM access restored)
On `132.145.194.139` against the owner's 2K26 install: extract `bakedfile01`
with Aurora CAK Foundry; pull `Props/6058_Arena_Seats/`,
`Props/6312_Elimination_Chamber2017/`, `Props/2067_Hell_in_the_Cell_Rust/`,
`Props/2080_Wargames_Cage/`, `Props/2511_Elimination_Chamber/`,
`Props/2064_Real_size_Steel_Cage/`, `Props/2754_Goldberg_Backstage/` (each:
`.mcd` + `.mtls` + `Textures/`); convert with `tools/mcd2glb/`; measure with
`mcd.py` totals + `tools/scale/measure_glb.py`; copy GLBs off the VM (binaries
— text push cannot carry them). While there, also pull `0032_silver_stair_low`,
`0006/0007` announce tables and the `4407–4409` '22 set (same VM step, already
specified in `bannon-branding-measurements.md` §4). Note the VM was at 100%
disk (3.6 MB free) on 2026-11-20 — check disk before any big extraction.

### 5c. Decimation (needs a tool install)
`pip install fast-simplification` into `~/workspace/bannon-rings-6-8/.venv`
(or Blender / `gltf-transform`), then decimate `0046_safety_cone.glb`
(142,433 tris) and `4412_large_door.glb` (146,073 tris) first, verify the
decimated GLBs still load and keep silhouette, and define a per-prop phone
budget (suggested: ≤50k tris per prop, ≤10% of build baseline) — currently
undefined, which is why "over phone budget" has no firm line.

### 5d. PropsSets decode (needs a repo checkout of `muse/web-upgrade`)
```bash
git clone --branch muse/web-upgrade <mhvnsnt/Bannon>   # or fetch the branch in an existing clone
python3 -c "
import json
d = json.load(open('assets/reference/wwe2k26/arenas/wwe2k26-arena-propsets.json'))
# print schema of one set, then distinct prop ids across all 88 sets
"
# intersect distinct prop ids with the 819 dirs in BANNON_HIDDEN_PROPS_REGISTRY.json
# (~/workspace/bannon-wiring-hidden-assets/) — arena-dressing subset only (§4)
```
Do not expect this to settle weapons/costume/backstage creator status (§4).

## 6. Files produced / referenced
- **This record:** `~/workspace/bannon-100-mcd-props.md`
- **Tools (durable):** `~/workspace/bannon-100-mcd-props/tools/mcd.py`,
  `mcd2glb.py`, `mcd2glb_dup.py` (pinned @ `3e65f2ab`, hashes §1)
- **Prior conversions (unchanged):**
  `~/workspace/bannon-weapons-glb/glb/` (13 GLBs, 20,543,216 B) +
  `INVENTORY.md` + `webp/` textures
- **Sources:** `~/workspace/bannon-2k26-announce-table/extract_props.txt`,
  `~/workspace/bannon-hidden-props-catalogue.md`,
  `~/workspace/bannon-wiring-hidden-assets/BANNON_HIDDEN_PROPS_REGISTRY.json`
  (819 props, 19 creator-known / 800 hidden)
