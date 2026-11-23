# Binary batch — for the git-authed machine / VM lane (2026-11-22)

The GitHub connector is text-only: it cannot push binaries. This list is the
exact binary batch a git-authed machine must carry into the repo. Nothing
here was bought, nothing bypassed a paywall. All files live in
`~/workspace/` on this machine right now.

## Measured totals

| Group | Files | Bytes | Note |
|---|---|---|---|
| Mega-batch archives (7 items) | 6 archives + Logo/ folder | 3,965,507,711 (~3.97 GB) | sha256 verified, all match MANIFEST.md |
| Extracted .caks (JCW + GM) | 2 | 2,260,085,763 (~2.26 GB) | FDIR-opaque; carried as-is, NOT extracted |
| Shipped weapon GLBs | 13 | 37,217,968 (~37 MB) | 11 `*_tex.glb` + 2 `*_dec_tex.glb` |
| WebP textures (reference) | 64 | 35,671,808 (~36 MB) | Already embedded in the GLBs; carry as reference |
| **Total (archives + Logo + .caks + shipped GLBs)** | | **6,262,811,442 (~6.26 GB)** | |
| Total incl. WebP | | 6,298,483,250 (~6.30 GB) | |

Note on size: the task brief said "binaries 9.6 GB". The measured haul is
~6.26 GB (6.30 GB incl. WebP). The 9.6 GB figure is not reproduced by these
files — do not quote it as the batch size; use 6.26 GB. (Possible source of
the gap: other batches on disk, e.g. eras-2k26-b4g.zip 1.58 GB, are NOT part
of this haul and are NOT listed here.)

## 1. Mega-batch archives — `~/workspace/bannon-mods/mega-batch-2026-11-22/`

| File | Bytes | sha256 (full, verified this lane) | Proposed repo path (VM decides) |
|---|---|---|---|
| `T-MAX_X-H - JCW_Lunacy_2K26_arena_ShowAssets_and_weapons.zip` | 2,154,564,170 | f40bfaaf12606c62febd0d775b48154f7bffe1563e415d2cb0f4de5c09253796 | `assets/reference/pwm-haul/archives/` |
| `CleanSuds - 7.rar` | 958,059,739 | 2ecc47c476012a3964d70a1bc7fde303c46e1242fd3e6a638a81bec33b5f3cad | `assets/reference/pwm-haul/archives/` |
| `A Pimp Named Moves Pack - 10-28 update compatible.rar` | 446,645,910 | 6addd11297fc80cf73d75a34b1c35600a4ab3a1300d665cfd9b66c1c89d91271 | `assets/reference/pwm-haul/archives/` |
| `` `GOO'S PATCH - PWM Site Release.rar `` | 332,893,187 | d3a0ac71f75d0b47f0cb838f94d18bcebd39c12513c53077422fb2856143e728 | `assets/reference/pwm-haul/archives/` |
| `gm_construct_2k26.zip` | 23,974,377 | 595a90a74a42544a7ec1db707722679f9f5ba7b91a5ed6de486daea7d877b5a7 | `assets/reference/pwm-haul/archives/` |
| `2K26 Lightsaber Pack.rar` | 13,953,980 | 29c2a4818c2df41f4634f2f0b0f34f629825b0f06883c85a0e4b99c69bbbe57c | `assets/reference/pwm-haul/archives/` |
| `Logo/` (extracted folder, 42 files) | 35,416,348 | — (folder; verify per-file on copy) | `assets/reference/pwm-haul/chair-variants/` |

CleanSuds note: the .rar itself is fine and copies normally; it is the
*contents* (CleanSuds.cak + 7 .arenaprofile files) that local Linux tools
cannot extract (RAR5 Unsupported Method). Carry the .rar as-is.

## 2. Extracted .caks — `~/workspace/pwm-scratch/inventory/caks/`

| File | Bytes | Magic | Proposed repo path (VM decides) |
|---|---|---|---|
| `T-MAX_ARENAS_JCW_and_KAOS.cak` (under `T-MAX_X-H - .../`) | 2,235,624,485 | FDIR | `assets/reference/2k26/cak/` |
| `gm_construct.cak` (under `gm_construct_2k26/`) | 24,461,278 | FDIR | `assets/reference/2k26/cak/` |

CleanSuds.cak (1,191,773,228 B in archive) was NOT extracted — blocked, see
above. Do not claim it is in this batch until a Windows/WinRAR extraction
produces it.

## 3. Shipped weapon GLBs — `~/workspace/bannon-weapons-glb/glb/` (13 files, 37,217,968 B)

The actual game payload. Destination (VM decides, suggested):
`assets/weapons/2k26/`. All 13 verified this lane: glTF magic, declared
length == actual, tris match the registry, embedded WebP images, materials
wired baseColor + normal.

| File | Bytes | sha256 (first 16) | Tris |
|---|---|---|---|
| `0005_table_tex.glb` | 2,352,992 | 88270b1096f75841 | 40,989 |
| `0046_safety_cone_dec_tex.glb` | 7,900,944 | 4b1a1a1919b5271e | 109,739 |
| `4112_kendo_stick_tex.glb` | 6,229,932 | 0dafa59003e2ad33 | 3,728 |
| `4124_icepick_tex.glb` | 82,224 | 7f6ff18c77a6710d | 1,312 |
| `4125_clown_shoe_tex.glb` | 972,872 | d40751d350c9c5ba | 4,126 |
| `4128_crowbar_tex.glb` | 421,496 | 3780520b25ba38df | 272 |
| `4328_rr_chair_tex.glb` | 1,045,384 | b5f994ce23454440 | 13,922 |
| `4412_large_door_dec_tex.glb` | 5,465,556 | 038cd40c5be0f243 | 29,751 |
| `6333_guitar_tex.glb` | 3,606,460 | ecc67bc2b4817efe | 70,703 |
| `7962_microphone_tex.glb` | 708,056 | d00140806dd570af | 412 |
| `9299_casket_tex.glb` | 5,793,828 | 2cb922301ab17270 | 46,054 |
| `9426_thumbtack_tex.glb` | 871,504 | 7f8a5d3dfef8f20d | 109 |
| `9431_thumbtacks_pouch_tex.glb` | 1,766,720 | 427b9a210fef2e1e | 596 |

Total tris 321,713. Do NOT ship the undecimated `0046_safety_cone_tex.glb`
(12,543,360 B, 142,433 tris) or `4412_large_door_tex.glb` (10,698,528 B,
146,073 tris) as the live weapons — the `*_dec_tex.glb` files replace them.
The untextured originals (20,543,216 B) and `*_dec.glb` intermediates stay
in the workspace only.

## 4. WebP textures (reference) — `~/workspace/bannon-weapons-glb/webp/` (64 files)

Already embedded in the GLBs above. Carry as reference under
`assets/weapons/2k26/webp/` if the VM lane wants source textures on hand.
Manifest: `webp/manifest.json` (64 files; on-disk 35,671,808 B vs manifest
total 35,655,744 B — 16,064 B stale-manifest gap, on-disk authoritative).

## 5. What the connector CAN push (text, this lane)

`tools/bricks-pwm-haul/` ← `BANNON_PWM_HAUL.html`, `pwm_haul_registry.json`,
`test_pwm_haul.cjs`, `append_pwm_haul.py`, `build_pwm_haul_brick.py`,
`build_registry.py`, `build_dec_tex.py`, `README.md`, `BINARY_BATCH.md`.
Plus the two updated gap-5 arena specs if the VM lane wants them in the
same PR (`bannon-gap5/arenas/netfed.json`, `bannon-gap5/arenas/proving_ground.json`
— workspace files; confirm their repo home before pushing).

## VM lane checklist (after the text PR merges)

1. Copy §1–§4 to the repo paths above (or the VM lane's chosen layout).
2. Run `append_pwm_haul.py --check` then `--run` against the live engine file.
3. Run the repo harness gates + `node test_pwm_haul.cjs` from the repo copy.
4. Fresh `phone_play` census (cone at 109,739 tris must be re-checked
   against the 617k budget — it is the topology floor, not a fixable number).
5. Windows lane (separate): Aurora CAK Foundry v1.7.5 + owner 2K26 install
   Oodle → extract JCW + GM .caks; WinRAR → extract CleanSuds.cak + 7
   Stardom .arenaprofiles; mcd2glb → lightsaber GLBs.
