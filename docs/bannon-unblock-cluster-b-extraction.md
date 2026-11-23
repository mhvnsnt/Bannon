# Bannon — Cluster B unblock: game-file extraction / conversion

Date: 2026-11-22 (evening, UTC). Lane: research + execute, no purchases.
Scope: for EACH Cluster B blocker, the top-level industry-standard /
commercial-source unblock, its cost/licence, the owner action needed, and
what was actually executed/verified today with evidence.

**Money spent: $0. Nothing bought. No Windows .exe / .dll / .asi / .dlp
from any mod pack was run. No .cak was unpacked. No original GLB was
modified — every decimation test ran on copies in scratch.**

Scratch evidence dir: `~/workspace/bannon-unblock-cluster-b/` (test GLBs,
`package.json`, `blender_decimate.py`). The 66 MB `node_modules/` was
removed after the tests; reinstall with
`npm install @gltf-transform/cli@4.5.1` in that dir.

---

## 0. Verdict table

| # | Blocker | Industry-standard unblock | Cost | Status after today |
|---|---|---|---|---|
| A | 8× `.cak` opaque (7× FDIR, 1× RVFREE01) | **Aurora CAK Foundry v1.7.5** on Windows (+ owner's 2K26 install for Oodle) | Free (Patreon post) | STILL BLOCKED — official GitHub release URL returns **HTTP 404 today**; binary not in hand |
| B | 796 props' `.mcd` only inside `bakedfile01` on Oracle VM | **Repo `tools/mcd2glb/mcd.py`** (already proven 13/13) run on the VM, or pull the `.mcd` files down | Free (own code) | Converter verified present + compiling; sources unreachable from here — needs VM SSH path |
| C | Decimation: 0046 cone 142,433 tris, 4412 door 146,073 tris | **meshoptimizer via glTF-Transform** first; **Blender Decimate** where meshoptimizer stalls; InstaLOD Pioneer as the commercial-grade free tier | Free | **UNBLOCKED + PROVEN TODAY** — 4412 → 29,751 tris; 0046 → 70,719 tris via Blender |
| D | TNA PHM: 12 of 14 files undeciphered | Reuse the proven ORLANDO builder (`work/build_tna_ring.py`) + Ghidra MIPS64 ELF analysis already done | Free | Unblock is a rerun, not research — files are local, builder exists |
| E | Face Club GS part-1 decoder (7,335/7,719 tris vertex-colour only) | **PCSX2 `GSLocalMemory` as the reference unswizzle** + the in-repo `vendetta_arenas.cpp` upload replay; scaffolding already exists in `work/gs/` | Free (GPL ref code) | PARTLY BUILT — GIF upload parse + swizzle solver exist; PNG output + wiring still to do |
| F | 2K19 texture embed (102 PNGs + 775-entry texmap) | The in-hand `embed_texmap_2k19.py` (stdlib GLB editor) | Free | **DONE — correction to the brief.** Embed ran 2026-11-22 22:10–22:21; 8/8 GLBs textured |
| G | `.dds` → WebP (241 `.dds` in workspace) | **Pillow** (verified) / texconv / AMD Compressonator | Free | **PROVEN TODAY** — 699 KB DDS → 127 KB WebP |
| H | Havok `.hkt` → Rapier | No off-the-shelf tool verified; custom parse → Rapier colliders | n/a | NO FILES IN HAND — 0 `.hkt`/`.hkx` in workspace; nothing to execute |

---

## A. `.cak` extraction — Aurora CAK Foundry (Windows)

### Verified today (headers, by reading first 16 bytes + entropy probe)

| `.cak` | Size (B) | Magic | Payload entropy [8:4104] |
|---|---|---|---|
| `fbx_Colosseum_Flat.cak` | 277,716,278 | `FDIR 09 09 00 81` | 7.95 |
| `RedWolf_5_HIAC09.cak` | 75,634,723 | `FDIR 09 09 00 81` | 7.95 |
| `RedWolf_1_WrestleMania30.cak` | 23,220,852 | `FDIR 09 09 00 81` | 7.95 |
| `LIGHTTUBE.cak` | 1,275 | `FDIR 09 09 00 81` | 2.84 (whole-file 7.50) |
| `Rev_Free_Pack_2026.cak` | 532,799,912 | `RVFREE01 01 00 00 00 60 00 00 00` | 7.95 |
| `TLC2009_SEs.cak` | 148,970,023 | `FDIR 09 09 00 81` | 7.96 |
| `BITW_WM20.cak` | 94,008,179 | `FDIR 09 09 00 81` | 7.96 |
| `WRESTLEMANIA_42_MF.cak` | 239,209,480 | `FDIR 09 09 00 81` | 7.95 |

Entropy ≈7.95 bits/byte in every large file = compressed/encrypted payload,
no readable directory. First-16 MB scans found no `Oodle`/`oo2core`/`YOBJ`/
`.mcd`/`.dds` strings — only the `FDIR` magic (×2 in HIAC09), `LZ4` (3 hits
in HIAC09, 1 in WM20 — bare token, not a parseable frame), and the
`Created Using ArenaFX addon` tag (in LIGHTTUBE and 3 others). LIGHTTUBE's
full 1,275 B dump confirms the same: header + opaque bytes + the ArenaFX
tag, nothing else legible. **Conclusion stands: no Linux-side listing of
`.cak` internals is possible with 7z/`strings`/header parsing.** The
obfuscation is proprietary to the CAK format, not a standard archive.

### Industry-standard unblock: Aurora CAK Foundry v1.7.5

- **What it is:** standalone WWE 2K26 `.cak` browser / extractor /
  rebuilder / baker / verifier by Dgran98 (Aurora Forge). Tested by the
  author against all 15 stock 2K26 CAKs (release + v1.14). Never edits an
  original `.cak`; the user's own WWE 2K26 installation supplies Oodle —
  no WWE files or Oodle DLL are included.
- **Cost/licence:** **Free** — distributed via a Patreon post (not a paid
  tier, per the post). No licence text verified; treat as a tool to run,
  not code to vendor. Do not commit it or its output `.cak` files.
- **Official source (verified today):**
  - Patreon post: <https://www.patreon.com/dgranletmwo/posts/aurora-cak-v1-7-168370678>
    (SHA-256 per that post: `9616EFF638E195763CE6260DA5416F6902BC58684C7F3A0D789381F2B65F3748`
    — quoted from the post, not independently verified: no file in hand).
  - The post points to GitHub release
    `github.com/davegranlet/AuroraForge_WWE_PC-Game_Modding_Tool/releases/tag/v1.7.5`.
    **Verified today: that URL returns HTTP 404** (browser fetch,
    2026-11-22). The full Aurora Forge workspace v1.7.5 post lists a
    different SHA (`AE06262D…`) for the whole workspace, same 404 risk.
  - Community contact in the post: Discord `https://discord.gg/pBuHF4mugQ`.
- **What it is NOT:** QuickBMS is the generic industry-standard extractor
  (v0.12.0, free, GPL-2.0, Windows/Linux/macOS, 2,900+ formats,
  <https://aluigi.altervista.org/quickbms.htm> / GitHub
  LittleBigBug/QuickBMS), but **there is no known FDIR/RVFREE01 BMS
  script** — no evidence of one turned up — so QuickBMS cannot unblock
  these files until someone reverse-engineers the obfuscation and writes
  the script. Aurora is the only existing tool for this format. Do not
  spend time on QuickBMS for `.cak` unless Aurora stays unavailable.

### Windows route (Aurora is Windows-only)

| Option | Spec for this job | Cost (verified today) |
|---|---|---|
| **Azure B-series, pay-as-you-go, East US** (recommended) | `Standard_B2s` 2 vCPU / 4 GB Windows: **$0.0496/hr ≈ $36.21/mo** at 730 h. `B2ms` 2 vCPU / 8 GB: **$0.0912/hr ≈ $66.58/mo**. `B4ms` 4 vCPU / 16 GB: **$0.182/hr ≈ $132.86/mo**. B-series is burstable (baseline 40%/60%/22.5%) — fine for batch extraction. | Compute only; managed disk extra (not verified today). Stop/deallocate when idle — a weekend of extraction is a few dollars, not a month. |
| Azure free tier | 750 h/mo of B1s / B2pts v2 / B2ats v2 for 12 months + $200 credit for 30 days. B1s (1 vCPU / 1 GB) is too small for this job. | $0 while inside the allowance. |
| **Oracle — "Always Free Windows" does NOT exist** | Always Free is ARM Ampere A1 (2 OCPU / 12 GB) + 2× AMD E2.1.Micro — **no Windows Server image on A1**, and Windows on Oracle is a paid licence: **$0.092/OCPU-hr = $67.16/mo per OCPU** on top of compute. A 2 vCPU Windows box on Oracle is ~$98/mo by third-party comparison (Raff, not Oracle-verified). | Do not plan on free Oracle Windows. |
| Oracle $300 trial credit | 30 days, already referenced in the VM-restore lane (balance unverified, $0 spent/confirmed). Could fund a paid Windows shape briefly. | $0 out of pocket while credit lasts. |
| Windows 365 Cloud PC | 2 vCPU / 8 GB Cloud PC exists as a product; **price not verified today** — confirm in the Microsoft 365 admin centre before budgeting. | Unverified. |
| Existing Oracle Linux VM (132.145.194.139) | Cannot run Aurora (Linux, ARM or AMD — either way no Windows). Only useful as a file store / for the `.mcd` step (§B). | $0 (already up; HTTP 200 re-verified today, 0.37 s). |

**Hidden requirement — disk + game:** Aurora needs the user's own WWE 2K26
install to supply Oodle. Per SteamDB the game is **142 GB on disk**
(15 `.cak` totalling 113.9 GB). Any Windows VM for this job realistically
needs a **200 GB+ disk and a Steam copy of WWE 2K26** (or at minimum the
`oo2core_*.dll` copied from the owner's install — that DLL is the only
Oodle piece Aurora needs; confirm with the author docs before relying on
the DLL-only shortcut). Budget the game + disk, not just the VM hours.

### Wine — checked, not recommended as the plan

- `wine` / `wine64`: **not installed**; Ubuntu noble (24.04) repos carry
  Wine **9.0~repack-4build3** (`apt-cache policy` verified). Installing it
  is free and quick, but Aurora is a Windows desktop app of unknown
  framework (.NET/WPF apps commonly need `wine-mono` / `winetricks`
  dotnet), and it must load Oodle from a Windows game install — two
  failure points, zero test data. **Verdict: untested, low confidence.
  Do not make Wine the plan.** Only worth a 30-minute try *after* the
  Aurora binary is in hand; it is blocked behind the 404 anyway.

### Owner action needed (A)

1. **Get the Aurora binary.** The GitHub release link is 404 today.
   Owner/parent to fetch it from the Patreon post (link above) or the
   author's Discord, and verify SHA-256 `9616EFF6…` before running.
   If the repo moved/renamed, record the new canonical URL.
2. **Provide a Windows host + 2K26 install (or its Oodle DLL)** — Azure
   B2s at ~$0.05/hr is the cheapest verified route; or use the $300
   Oracle credit for a paid Windows shape. Confirm which before anyone
   provisions anything.

---

## B. `.mcd` → GLB — 796 props stuck on the Oracle VM

### Verified today

- `find ~/workspace -iname '*.mcd'` → **0 files** (re-confirmed).
  The 13 converted weapon GLBs in `~/workspace/bannon-weapons-glb/glb/`
  (24 MB) are the only `.mcd` output in the workspace.
- Converter pinned at `~/workspace/bannon-100-mcd-props/tools/`:
  `mcd.py` (32 KB), `mcd2glb.py` (26 KB), `mcd2glb_dup.py` (dup-name
  fix for the casket's two `Casket_b` meshes). **`python3 -m py_compile`
  passes on all three today.** Format notes in `mcd.py` are verified on
  real 2K26 files (MCD! v4 + embedded MDL!, ATEXT string table, BONE,
  MBfD, 4 LODs, u16/u32 index-width detection).
- Census (from `bannon-100-mcd-props.md` + `extract_props.txt`,
  4,993 lines in `~/workspace/bannon-2k26-announce-table/`): **823
  `.mcd` entries / 809 props with a mesh, 422.96 MB, inside
  `bakedfile01` on the Oracle VM**; 13 converted → **796 props / 810
  `.mcd` files still unconverted**. Plus **10 unconverted variant blobs**
  already in local mod zips (0005 table ×4 variants, 6333 guitar ×2,
  4412 door ×3, 4128 crowbar ×1) — variants of 6 already-converted
  weapons, not priority props.
- The 7 priority props (6058 seats, 6312 Chamber, 2067 HIAC Rust,
  2080 Wargames, 2511 Chamber, 2064 Steel Cage, 2754 Goldberg
  Backstage) live only in `bakedfile01` — same VM-only problem.
- Oracle VM is **UP** (HTTP 200 re-verified today), but this sandbox has
  **no SSH path to it**: no `~/.ssh/config`, no `~/.oci/` config, no
  Oracle credential anywhere in `~/workspace`. HTTP reachability ≠ file
  access.

### Industry-standard unblock

There is no commercial `.mcd` converter — the repo's own `mcd2glb` **is**
the tool (it is the format-specific equivalent of what Aurora is for
`.cak`). The unblock is purely logistical, in this order:

1. **Fastest:** run the converter **on the VM** where `bakedfile01`
   already sits — `tools/mcd2glb/mcd2glb_dup.py` over the 810 files,
   output GLBs + tri counts, then pull only the GLBs down. No 423 MB
   upload/download of sources.
2. **Alternative:** copy `bakedfile01` (or just its `.mcd` members)
   down and convert here — the pinned tools already run here.
3. **Immediate, no VM needed:** convert the **10 local variant blobs**
   from the mod zips (resume list with SHA-256s in
   `bannon-100-mcd-props.md` §5). Small, unblocks nothing priority,
   but proves the pipeline end-to-end here.
4. Use `mcd2glb_dup.py`, not stock `mcd2glb.py`, for any multi-mesh
   file (stock dedups by mesh name, last-wins — it silently dropped the
   casket's 45,024-tri main mesh).

### Owner action needed (B)

- **Provide the VM path**: SSH access (key/host) to 132.145.194.139, or
  have the VM agent run step 1 and return the GLBs. This sandbox cannot
  do it alone — that is the whole blocker.

---

## C. Decimation — EXECUTED AND PROVEN TODAY

### Tools installed / checked

| Tool | Version verified today | Licence / cost | How |
|---|---|---|---|
| **glTF-Transform CLI** (`@gltf-transform/cli`) | **4.5.1** (`npm view` + installed) | Apache-2.0, free. `simplify` is built on **meshoptimizer** (MIT, by zeux — the industry-standard mesh library; also behind `gltfpack -si`). | `npm install @gltf-transform/cli@4.5.1` (177 packages, 33 s). Runs on this Linux VM, no Windows needed. |
| **Blender** | **5.0.1** (build 2025-12-16), already in workspace at `_cape-jones-parking-lot-2d/tools/blender-5.0.1-linux-x64/blender` | GPL, free. Decimate modifier (Collapse). | Headless `-b --python` verified today. |
| Python `meshoptimizer` pip package | **Not usable** — no wheel on PyPI; only sdist `meshoptimizer-0.2.30a0.tar.gz` (needs a build). Not needed: glTF-Transform bundles meshoptimizer as WASM. | — | Do not chase this package. |
| **InstaLOD Studio, Pioneer licence** | Current pricing page verified via web today | **Free** for individuals/businesses with annual revenue **or** total funding **< $100,000**, commercial use, attribution required. Windows/macOS/Linux (native Linux since 2026-05). Studio licence is $99/mo billed annually; games licences from $11,880/yr. Blender integration is **not** included in Pioneer — use Studio standalone and round-trip via GLB. | The commercial-grade fallback if meshoptimizer/Blender quality is insufficient. Sign-up needs an Abstract ID (owner action, free). |
| **Simplygon — CORRECTION** | — | The brief's "free for < $100k" is **out of date: the free tier was discontinued 2024-03-31**. Lowest paid tier was ~$5,350/yr for < $100k projects (FSDeveloper, 2024); current listings show $30,000/feature/yr starting price (Capterra). A free-licence install path still appears in Simplygon's own docs (MSA account), but its terms are contradictory — **do not present Simplygon as free**. Use InstaLOD Pioneer instead. | — |

### Test results (copies only; originals untouched)

Counts verified by parsing each output GLB's JSON chunk (index accessor
counts ÷ 3). All runs on `0046_safety_cone.glb` (142,433 tris, 6,874,460 B)
and `4412_large_door.glb` (146,073 tris, 6,854,496 B).

| Run | Command (essence) | Result tris | Result size |
|---|---|---|---|
| 0046 baseline | — | 142,433 | 6.87 MB |
| 0046 `simplify --ratio 0.10 --error 0.01` | gltf-transform, no weld | 126,201 | 5.62 MB |
| 0046 `simplify --ratio 0.10 --error 0.05` | looser error | 125,649 | 5.58 MB |
| 0046 `weld` only | gltf-transform weld | 142,433 (same) | **3.59 MB** (split verts deduped) |
| 0046 `weld` → `simplify r0.10 e0.01` | | 109,739 | 2.23 MB |
| 0046 `weld` → `simplify r0.25 e0.01` | | 109,739 (same) | 2.23 MB |
| 0046 `weld` → `simplify r0.10 e0.05` | | 109,183 | 2.20 MB |
| **0046 Blender Decimate ratio 0.2** | Blender 5.0.1 headless, Collapse | **70,719** | **2.70 MB** |
| 4412 baseline | — | 146,073 | 6.85 MB |
| 4412 `weld` only | | 146,073 (same) | 6.81 MB |
| **4412 `weld` → `simplify r0.10 e0.01`** | | **29,751** | **1.62 MB** |

Key findings:

1. **4412 is solved by the free pipeline**: `weld` → `simplify --ratio
   0.10 --error 0.01` = **146,073 → 29,751 tris (−80%), 6.85 → 1.62 MB**.
   Adopt as the default recipe.
2. **0046 stalls in meshoptimizer at ~109k tris** no matter the ratio
   (0.10 vs 0.25 identical) or error (0.01–0.05 identical). The
   simplifier is error-limited, not ratio-limited — the cone's dense
   small-scale detail (it is a safety cone / barbed-wire trampoline
   prop; mesh `_0046`, single mesh, 99,288 uploaded verts) cannot
   collapse further within 1–5% of mesh radius. Both GLBs also carry
   `JOINTS_0`/`WEIGHTS_0` skinning from the character-pipeline converter.
3. **Blender Decimate beats meshoptimizer on 0046**: ratio 0.2 →
   **142,433 → 70,719 tris (−50%), 2.70 MB**, skin preserved (1 skin in
   output). Blender's Collapse ignores the error bound that stops
   meshoptimizer, so it is the right tool for stubborn meshes — at the
   cost of needing a visual check (Decimate can thin wires/ropes).
   Caveat: my Blender run imported a stray 80-tri `Icosphere` from
   factory settings (16 tris after decimate) into the output — delete
   default objects before import in the production script; the 16 tris
   are negligible but the file is not a clean export.
4. **Weld first, always**: on 0046 it halved the file (6.87 → 3.59 MB)
   at identical tri count — the converter emits split verts. The
   glTF-Transform docs say the same ("split vertices will limit the
   simplifier — weld first").
5. `/tmp` is a **512 MB tmpfs** — it filled (100%) during the first test
   run and broke the 4412 simplify with `ENOSPC`. All work after that
   ran in `~/workspace/bannon-unblock-cluster-b/`. Do not do GLB work
   in `/tmp` again.

### Recommended decimation recipe (adopted)

```
gltf-transform weld in.glb weld.glb
gltf-transform simplify weld.glb out.glb --ratio 0.10 --error 0.01
# if tris still > budget: Blender Decimate (Collapse, ratio 0.2), then
# visual check against the original render. Then meshopt/Draco compress.
```

### Owner action needed (C)

- **None to unblock.** Only a quality decision: confirm the target tri
  budget per prop (suggested: ≤ ~30k for a weapon/prop, ≤ ~10k for
  small props — **proposal, not an owner decision yet**) and eyeball
  the 0046 Blender output before it ships, since Decimate is lossy on
  thin geometry.

---

## D. TNA PHM — remaining venues are a rerun, not research

### Verified today

- `~/workspace/bannon-rings-6-8/phm/`: **14 PHM files** — 7 level
  (ARMORY1 1,798,600 B; ENGLAND1 1,436,072 B; FREEDOM1 961,144 B;
  JAPAN1 1,625,304 B; MEXICO1 1,756,760 B; ORLANDO1 1,507,464 B;
  VEGAS1 1,230,712 B) + 7 turnbuckle (`*_TURN.phm`, ~15–24 KB each).
- Decoded: **ORLANDO level + turnbuckle only** → `glb/tna_sixsided_ring.glb`
  (1,066,044 B, 1,482 tris, 17 materials/images — re-verified by parsing
  today). **Remaining: 6 level + 6 turnbuckle = 12 PHM files.**
- The hard work is done and documented in `TNA_PHM_DECODED.md`: PHM is a
  raw VIF packet stream for VU1 (UNPACK V3-32 positions/UVs, V4-16
  normals/colours, triangle strips, MSCAL 0x10); Ghidra 11.4.2 headless
  import of `TNAPOV.ELF` (MIPS64 LE) succeeded; strip topology is
  empirically verified (469 packets agree with file normals, 0 disagree).
- Builder exists: `work/build_tna_ring.py` (+ `tools/phm_decode.py`
  superseded, `tools/wad_parse.py`, `tools/tim_decode.py`).
- Open items from the doc §11 (still true): VU program at MSCAL 0x10 not
  disassembled; S-32 IMM / node-table fields unexplained; IDX65 cap
  material is a documented fallback; turnbuckle placement in-level not
  established; vertex colours skipped in the GLB.

### Industry-standard unblock

No commercial tool decodes a custom Midway PHM container — the
industry-standard route **is** what the lane already did: Ghidra
(NSA, free) for the ELF + a bespoke VIF-stream parser. The unblock for
the remaining 12 files is to **run the ORLANDO builder pattern across
venues** (same packet template; ENGLAND's turnbuckle differs from
ORLANDO's in only 22 of 15,192 bytes, so cross-venue variance is small).
Textures for the ring come from the TIM path (`tools/tim_decode.py`;
TIM fine-detail swizzle caveat in §6 of the doc).

### Owner action needed (D)

- **None.** This is executable now, locally, with files in hand. Only
  note: each new venue needs its own eye-check (strip winding was
  verified for ORLANDO, not for the other six).

---

## E. Face Club GS part-1 decoder — scaffolding exists, finish it

### Verified today (correction to the brief: more is built than "NOT built")

- `faceclub_arena.glb`: **7,719 tris, 2,045,448 B, 10 meshes, 4
  materials, 2 images** (re-parsed today). Textured: **384 tris**
  (mat 216 + floor 168, TBP 0x22BE / 0x23F7). Untextured:
  **7,335 tris** — matches the brief.
- Source: `model.arena` (DJARENA1, **2,774,816 B**, venue 7), parsed by
  `work/djarena_parse.py` following the recomp's
  `vendetta_arenas.cpp readMesh/readBatch/sceneParts` exactly.
- **What already exists in `work/gs/`:**
  - `parse_uploads.py` (66 lines) — parses part 1 (577,536 B; the
    `uploads.json` stream is 576,448 B) as a PS2 GIF stream: PACKED
    A+D setup packets + IMAGE transfers, tracking BITBLTBUF (0x50) /
    TRXPOS (0x51) / TRXREG (0x52) / TRXDIR (0x53) exactly as
    `uploadBlocks()` does.
  - `uploads.json` (4,035 lines) — the full parsed upload list
    (destination BP, BW, PSM, rect w/h per upload; e.g. first upload:
    8,192 B, DBP 8200, PSM 0, 64×32).
  - `solve_swizzle.py` / `solve_swizzle2.py` — solving the GS swizzle
    from the byte-index correspondence between CT32-wrapped uploads
    and native PSMT8/PSMT4 reads (row/col/Morton/8×8-sub-block
    candidates; block tables from `rectBlocks()`).
- **What is still missing:** replaying the uploads into a GS-memory
  image, unswizzling PSMCT32/PSMT8/PSMT4, applying CLUTs, emitting
  PNGs, and wiring them to the remaining batches/materials. No PNG
  output from part 1 exists yet.

### Industry-standard unblock

- **Reference implementation: PCSX2's `GSLocalMemory`** (free, GPL) —
  `GSLocalMemory.cpp/.h` is the canonical unswizzle: per-PSM swizzle
  tables (`swizzle32/16/8/4`), `ReadTexel*`/`ReadPixel*`, CLUT handling
  (`GSClut`). Use it as the spec (or port the needed tables), not as a
  library to link — the Bannon decoder stays a small Python port, which
  is what `solve_swizzle.py` is already doing.
- **Noesis** (freeware viewer by Rich Whitehouse) is the usual
  quick-look tool for PS2 TIM/texture formats, but it cannot replay a
  custom `model.arena` GIF stream — it is a viewer, not this decoder.
  The decoder must be finished in-repo.
- Texture-swizzle theory reference: the PS2-Linux "Texture Swizzling"
  doc (2003) + PCSX2 source are the standard citations; the
  `vendetta_arenas.cpp` recomp source in the workspace is the
  ground-truth for this game's upload order.

### Owner action needed (E)

- **None.** Continue from `work/gs/` — the next step is a concrete
  coding task (finish swizzle solve → emit PNGs → wire materials),
  not a purchase or permission.

---

## F. 2K19 texture embed — DONE (brief was stale)

### Correction — record this

The task brief said the embed lane was stopped by a safeguard
execution-risk hold and needed fresh plain-words owner confirmation,
noting the owner "has since said yes yes yes in chat 2026-11-22".
**That confirmation is corroborated in the workspace, and the embed
has since RUN:**

- `bannon-stages-textured/embed-record.md` §1: "Go-ahead: owner
  plain-words go-ahead 2026-11-22 to resume the PNG/embed work and let
  him see it (relayed via parent agent)."
- `bannon-cak-vm-restore.md` §1: "Owner go-ahead given in plain words:
  yes, process the .cak and mod zip packs; yes, restore Oracle VM access
  if it will not charge anything; yes, use some of the $300 credit if
  needed."
- The brief's own "yes yes yes in chat 2026-11-22" is the third
  statement of the same go-ahead.

### Verified today — embed output exists and parses

`~/workspace/bannon-stages-textured/glb-arena-textured/` (written
2026-11-22 22:21) + `embed-report.json` (22:10) + `repair-report.json`
(22:21) + 16 renders in `renders-2k19/`:

| GLB | In → Out | Images | Materials with baseColorTexture | Tris |
|---|---|---|---|---|
| arstadium00029 | 7,894,348 → 9,124,352 B | 16 | 216/216 | 162,604 |
| arstadium00022 | 7,893,124 → 9,123,036 B | 16 | 215/215 | 162,603 |
| arstadium00011 | 1,508,824 → 3,009,216 B | 23 | 148/148 | 24,557 |
| arentrance00105 | 7,572,192 → 10,443,716 B | 29 | 59/77 | 83,244 |
| arentrance00018 | 3,005,856 → 5,030,336 B | 18 | 63/74 | 60,852 |
| arfloor00062 | 3,625,064 → 8,397,996 B | 26 | 67/75 | 78,380 |
| arceilinglight00007 | 9,874,120 → 10,489,940 B | 13 | 57/57 | 116,237 |
| arledapron05 | 58,116 → 115,876 B | 2 | 2/4 | 384 |

Embed report totals: **729 of 775 texmap meshes textured, 46 unmapped**
(29 in arstadium00011, 6 arfloor00062, 6 arceilinglight00007, 4
arentrance00105, 1 arentrance00018). The repair step gave the 46
unmapped meshes documented fallback textures (e.g. `alumi_bil.png`,
`cloth.png`, `black_truss.png` in arstadium00011) and repaired planar
UVs on 7 meshes per stadium — that is why baseColorTexture counts
exceed the "textured" counts in the report. Inputs verified in hand:
102 PNGs in `textures-2k19/`, `texmap-full.json` (775 entries).
Embedder: `embed_texmap_2k19.py` (stdlib GLB editor; map →
baseColorTexture, normalMap → normalTexture, emissiveMap →
emissiveTexture; `{procedural: screen}` entries left for the Bannon
loader). **Note: only base-colour maps were embedded in the rings
lane; whether normal/emissive maps made it into these 8 arena GLBs was
not re-verified here — spot-check one GLB's `normalTexture` presence
before calling the 8 finished.**

### Remaining (F)

- The 46 unmapped meshes need either a re-harvest from the YOBJ
  `textures[]` lists on the VM or an owner-confirmed flat-PBR fallback
  decision. Minor; the arenas are no longer grey.
- **Owner action: none.** The hold is moot — the step it blocked has
  completed under the recorded go-ahead. Parent should stop listing
  this as blocked.

---

## G. `.dds` → WebP — proven today (bonus, supports B/C/F)

- Workspace holds **241 `.dds` files** (e.g. under
  `bannon-list3-work/mcd-stage/…/Textures/`, `*_color.dds` /
  `*_nrm.dds` pairs).
- **Tested today:** Pillow 10.2.0 (already installed) opened
  `9426_Thumbtack/Textures/tac_color.dds` (699,192 B, 1024×1024 RGBA,
  DXT) and wrote WebP at quality 85 → **130,094 B** (−81%).
- Industry-standard routes: **texconv** (Microsoft DirectXTex, MIT,
  free, Windows CLI — the standard DDS tool); **AMD Compressonator**
  (MIT, free, cross-platform CLI with Linux builds); Pillow/`cwebp`
  for scripted batch conversion on Linux. Pillow is enough for the
  DXT1/3/5 textures in hand; BC6H/BC7 (HDR) DDS would need
  Compressonator/texconv — flag any file Pillow rejects rather than
  silently skipping it.
- Owner action: none.

## H. Havok `.hkt` → Rapier — no files, no tool

- `find ~/workspace -iname '*.hkt' -o -iname '*.hkx'` → **0 hits**.
  Nothing to convert, nothing to test. There is no verified
  off-the-shelf `.hkt`→Rapier converter: the industry route is the
  Havok SDK / `hkxcmd` (commercial, Havok licence) to get data out of
  Havok binary, then a custom mapping to Rapier colliders/shapes.
  Do not budget or promise this until a real `.hkt` is in hand and its
  contents (rigid bodies? ragdoll? cloth?) are known.

---

## Owner actions — consolidated (only 3 real ones)

1. **Aurora binary (A):** GitHub v1.7.5 release is 404 today. Fetch
   from the Patreon post / author Discord, verify SHA-256
   `9616EFF6…`, and say where the canonical download now lives.
2. **Windows host + 2K26 install for Aurora (A):** cheapest verified is
   Azure B2s Windows at $0.0496/hr (~$36/mo if left on; a few dollars
   for a weekend's extraction). Needs 200 GB+ disk + the 142 GB game
   (or its Oodle DLL). Alternatively spend part of the $300 Oracle
   credit on a paid Windows shape — owner call.
3. **VM path for `.mcd` (B):** SSH/key access to 132.145.194.139, or
   have the VM agent run the converter there and return the GLBs.
   (Everything else — decimation, TNA rerun, Face Club decoder,
   DDS→WebP, 2K19 embed — needs no owner action.)

## What was executed / verified today (evidence list)

- Hexdump + entropy probe of all 8 `.cak` (first 16 MB each): magics,
  sizes, entropy ≈7.95, `ArenaFX` tag, `LZ4` tokens — payload opaque.
- GitHub Aurora v1.7.5 release URL fetched → **HTTP 404** (do not
  re-fetch unchanged; use Patreon/Discord).
- `apt-cache policy wine/wine64` → Wine 9.0 available, not installed.
- `mcd.py` / `mcd2glb.py` compile OK; `.mcd` census re-confirmed (0
  local, 823 in `bakedfile01` listing).
- glTF-Transform 4.5.1 installed via npm (33 s) and run: weld,
  simplify matrix on 0046 + 4412 copies; tri counts re-parsed from
  output GLBs (4412: 146,073 → 29,751; 0046 meshoptimizer floor
  ~109k).
- Blender 5.0.1 headless Decimate on 0046 copy: 142,433 → 70,719
  tris, skin preserved; stray-Icosphere caveat noted.
- `/tmp` 512 MB tmpfs filled to 100% mid-test (ENOSPC) — work moved to
  `~/workspace/bannon-unblock-cluster-b/`; do not use `/tmp` for GLB work.
- Pillow DDS → WebP test: 699,192 B → 130,094 B, verified.
- 2K19 embed outputs re-parsed: 8/8 GLBs textured, 729/775 meshes,
  46 fallback-textured; go-ahead corroborated in two workspace docs.
- Face Club `work/gs/` scaffolding inventoried (GIF upload parser +
  uploads.json + 2 swizzle solvers); TNA PHM census (14 files, 12
  remaining) + builder located; Oracle VM HTTP 200 re-verified.
- $0 spent. No executables/DLLs from mod packs run. No `.cak`
  unpacked. No original GLB modified.

## Things deliberately NOT done

- Did not download Aurora from any mirror (only the official Patreon /
  GitHub sources were consulted; GitHub is 404 — no third-party
  re-upload was used).
- Did not install Wine (no binary to test it with).
- Did not provision any cloud VM or spend any credit.
- Did not SSH to the Oracle VM (no credentials exist here).
- Did not run the 2K19 embed myself — it had already run; re-running
  it would have duplicated a completed step.
- Did not invent `.cak` internal file lists, `.mcd` tri counts for the
  796, or Havok contents — all are recorded as unknown.
