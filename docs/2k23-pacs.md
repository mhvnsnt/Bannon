# Bannon clips — Lane G: 2K23 clips from PACs

Record written 2026-11-23 ~08:35 EST. No repo writes, no pushes, no merges,
no Steam install touched, no purchases, no paywall bypasses, no faked clips.

## Verdict (one line)

**0 2K23 clips decoded — not because a decoder failed, but because the only
2K23 PAC in hand is a character-model PAC, and character PACs contain no
animation data at all.** The PAC unpacked cleanly (38/38 files, 0 errors)
with the pure-Python unpacker already in the workspace. The animation hunt
needs motion PACs, which exist nowhere in hand — they come only from a 2K23
install with CakeTools v1.03 (owner decision) or login-gated community
downloads (browser step).

## 1. PAC inventory — what exists in the workspace

Whole-workspace scan for `*.pac`: exactly **one** file.

| PAC | Size | sha256 | Container | Source |
|---|---|---|---|---|
| `~/workspace/bannon-2k23-pulled/models/ch10002.pac` | 36,608,000 B | `bf5eddeb35a00640b46b055600a7c521e9813735743b7f7939fab1c3417d2666` (matches MANIFEST.md) | EPK8, PACH table at 0x4000, ZLIB inner files | Mega link via SmackTalks, "Matt's Miscellaneous Mods", 2024-01-30 |

Other 2K23 PACs checked and found absent:
- Mega batch (`~/workspace/bannon-mods/mega-batch-2026-11-22` + `bannon-2k26-extract-batch/mega-rars/`): 0 2K23 items — all 7 are 2K26. No `.pac` files anywhere in the mega batch.
- `~/workspace/bannon-2k26-pulled/anim-packs/`: 2K26-era entrance/port zips only (Batista 2008, Brock Lesnar, EliasPorts, Goldberg, Kane 2K15) — no 2K23 PACs.
- Perry Saturn 2K23 mod (78,449,271 B, reported in repo records) and Hawk 2K23 attire (tied to PR #342): files NOT found on this disk — reported, not in hand. Same as the pull manifest found.

### Unpack result — ch10002.pac

Unpacked with `~/workspace/bannon-other-games-extract-scratch/pac_unpack.py`
(the 2K19 PAC unpacker; EPK8 support already in it). Output:
`~/workspace/bannon-clips-all/work-2k23/unpacked/` — **38 files, 58,246,376 B
unpacked, 0 errors, 4 ZLIB decompressed**, manifest `FILES-SHA256.txt`
(38 entries).

| Type | Count | Contents |
|---|---|---|
| YOBJ (`JBOY` magic confirmed) | 8 | `0000.yobj` 18,138,188 B (body), `5606.yobj` 17,938,940 B (second large mesh — gear/attire), `5607.yobj` 206,756 B, `2716.yobj` 123,532 B, `2718.yobj` 84,028 B, `2719.yobj` 84,092 B, `5610.yobj` 14,620 B, `5611.yobj` 13,948 B |
| DDS (valid `DDS ` headers) | 25 | `all_color.dds` 4096×2048, `all_n.dds` 4096×2048, `head.dds`, `head_n.dds`, `eye/eye_n/eye_ov.dds`, `cap/cap_mr/cap_n.dds` (1024×1024), `shoes_mr/shoes_n.dds`, `l_/r_kneepad` + `l_/r_kneepod` mr/n sets, `pierce/pierce_mr/pierce_n.dds`, `wrinkles_n.dds`, `all_mr.dds` |
| BIN (param/morph data) | 5 | `0050.bin` 2,816 B, `00CA.bin` 121,984 B (morph table: `yM_Trapezius_L`, `m000_0000`–`m000_0303` blendshape names), `00CD.bin` 8,448 B, `00CE.bin` 160 B (all zeroes), `2580.bin` 13,344 B (contains `S_Cap`) |

**Animation files found: 0.** Byte-scan of all 38 unpacked files: zero
`YANM` markers, zero YANMPack containers, zero motion/animation entries.
The 5 `.bin` files are morph/param tables, not clips.

Note: the pull manifest mentions readable `Hair_b00*` mesh names — that was
NOT reproduced in this unpack (no hair entries among the 38 files). Do not
quote it as verified.

### Wrestler identity of ch10002.pac — NOT verified

- No wrestler name string exists in any of the 38 unpacked files (full
  printable-string scan: only shader params `yCS_*`/`g_f*`, morph names,
  and binary noise).
- `ch10002` / inner entry `EMD /00010002` gives no name. The staged pofo
  table (`data/pofo-data-values.csv`, 554 rows) contains **no ID 10002**.
- The SmackTalks source thread lists many characters (Chainsaw Charlie,
  Austin, Pantera, Dlo Brown, Bam Bam, Harlem Heat, Cactus Jack, Rock '97,
  Ahmed, Wrath, Harley Race, HHH, Sable, Golga) for the pack this link came
  from — but this is a single PAC, so **no name from that list may be
  attached to it**. Attire clues (`cap`, `pierce`, kneepads) are not
  identifying on their own.
- Identity needs either CakeTools v1.03 opening the PAC (shows the model)
  or a render of the YOBJ+DDS set. Still open.

## 2. Tools — what the staged tools actually are

| Tool | Staged file | Verdict |
|---|---|---|
| CakeTools v0.977a | `tools/CakeTools2021_v0977a.zip`, 55,109,704 B | **NOT verified for 2K23.** Zip listing proves it is a Feb 2021 build: `release/CakeTools.exe` dated 2021-02-07, bundled scripts named `_WWE20_MDLExport/Rig_v101.ms` — a 2K20-era tool. The 2K23 tool is CakeTools v1.03 (PWM Patreon, login-gated — do not fetch). Windows Qt .exe; cannot run in this Linux sandbox (no wine/mono). |
| 2KM ARC v1.8.4.1 | `tools/ARC-1.8.4.1.rar`, 4,966,932 B | Windows .NET (`ARC.exe` + `oo2core_6_win64.dll` + `texconv.exe`). Cannot run here (no wine/mono). |
| pac_unpack.py (2K19 unpacker) | `~/workspace/bannon-other-games-extract-scratch/pac_unpack.py` + `PAC-FORMAT.md` | **This is what actually unpacked the PAC.** Pure Python, already in the workspace. EPK8/PACH/ZLIB handling worked on the 2K23 container with zero changes: 38/38 files, 0 errors. |

Bottom line: neither staged Windows tool was needed for this PAC, and
neither can run here. The unpacker route is proven for 2K23 character
PACs; it is untested on 2K23 motion PACs only because none exist in hand.

## 3. Decode — counts and where the 2K23 format differs

### Counts

| Category | Count | Reason |
|---|---|---|
| 2K23 clips decoded | **0** | No animation data exists in the only PAC in hand |
| Undecodable | 0 | Nothing to attempt a decode on |
| Refused (no clip anywhere) | 0 | Same — the PAC simply has no clips, it is not a refusal case |
| PACs unpacked | 1/1 | ch10002.pac, 38 files, 0 errors |
| YANM clips found | 0 | Byte-scan of all 38 files |

### Target moves — none reachable

- Spinebuster, strike, walk/run/idle: **none** — no motion data in a character PAC.
- Cena Showcase move set: **none** — Showcase files live in `bakedfile*.cak`
  from a 2K23 install; no such files exist anywhere public (pull-manifest
  verdict, re-confirmed: `menu/` and `showcase/` in the staging dir hold
  reference docs only).

### Why the 2K26 decode path does not apply

The 2K26 path (`bannon-2k26-extract-batch/decode_banks.py` + the K26Decode
.NET binary, sha `08ed1272…`) decodes **2K26 MotionArea banks** into clip
JSONs (bones with `t`/`q` tracks, `clip_hash`). It reads neither PACs nor
YANM. It cannot be pointed at 2K23 data — different container, different
clip format, different game generation.

### What the 2K23 decode path would be (documented, not runnable yet)

Per the 2K19 precedent (same Yukes lineage; verified on the 66-PAC moves
pack: 18,862 YANM clips, and the 920-PAC entrance pack: 13,837 YANM):

1. **Motion PAC** (separate from character PACs — in 2K19 the moves pack
   was 34 motion PACs) → `pac_unpack.py` → YANMPack containers → `YANM`
   clips. Character PACs like ch10002.pac never contain these.
2. **YANM → keyframes** via `yanm_decode.py`
   (`bannon-other-games-extract-scratch/yanm_decode.py`, 2K19-validated:
   Part A/B 4-byte records, `dt` sums to frame count, Part A = signed-byte
   Euler angles at 360/256° per unit). **2K23 compatibility is UNTESTED** —
   no 2K23 YANM sample exists to validate against; the format may differ.
   Known open items even for 2K19: Part B meaning, J_Hips Part B root
   motion, knee-entry format.
3. **YANM keyframes → Bannon clip JSON**: converter **does not exist yet**.
   The 2K19 lane has `yanm_to_gltf.py` (Blender validation only), not a
   Bannon-clip converter. Building it needs a real 2K23 YANM sample first.

So a 2K23 clip needs three things that do not exist yet in hand: a motion
PAC, a validated 2K23 YANM sample, and a YANM→Bannon converter.

## 4. Landing plan

**Nothing from 2K23 lands in this round — there are no clips.**

When motion PACs arrive, the route is a **new follow-up bucket** (not
Bucket B/C, which are the #424 merge buckets):

1. Acquire motion PAC(s) — browser step (PWM/Nexus/DeviantArt logins) or
   owner decision on install + CakeTools v1.03. See blocked list.
2. Unpack with `pac_unpack.py` (proven on 2K23 EPK8) into
   `~/workspace/bannon-clips-all/work-2k23/`.
3. Validate `yanm_decode.py` against the first real 2K23 YANM sample;
   record any format drift vs 2K19.
4. Build the YANM→Bannon clip converter; land clips as Bannon JSONs
   (same shape as the 2K26/VPW2 banks: verified frames/tracks/q-norm).
5. Push via the merge route (VM runner `oracle-bannon`, same as the
   anim-live kit) and wire into the anim-live engine — only after the
   clips verify headless, same bar as the 2K26 clips.

Separate, non-clip item from this lane (model lane, not clips): the
ch10002.pac model set (8 YOBJs + 25 DDS, 58 MB unpacked) is landable as a
model once identity is confirmed and YOBJ→GLB conversion runs. The
converter lives in the Bannon repo (`tools/yobj2glb`, per the
extract/decode/decrypt master record) — it is NOT staged in this workspace
(only a directory listing `yobj2glb-dir.json` is here). That is a model-lane
job, not this lane's.

## 5. Blocked list (exact URLs from the pull manifest)

These need a browser agent / login step — this subagent cannot do them.
Do not work around the logins.

| URL | What it holds |
|---|---|
| https://prowrestlingmods.io | Pro Wrestling Mods — 1,500+ free 2K23 mods. Character PACs e.g. Baron Corbin '23 (`/file/dd17be2770907dfd2c907ace1476c887`), Roman Reigns WM39 (`/file/0d09f7f0b29be2b39c14dcd0d1c9b812`). Free account + login to download. |
| https://www.patreon.com/PWMods/posts/caketools-v1-03-83507753 | CakeTools v1.03 — the actual 2K23 PAC view/import/extract tool + `io_wwe_mdl` Blender scripts. Patreon login-gated (PWM Patreon free to join). The key that unlocks ch10002.pac identity and any other PAC. |
| https://www.nexusmods.com/wwe2k23/mods/4?tab=files | Bray Wyatt RR '23 character mod (26.3 MB PAC). Nexus login required. |
| https://www.deviantart.com/dexpac/art/Roman-Reigns-WWE-2K23-%28advanced-rig%29-1012951715 and https://www.deviantart.com/dexpac/art/Kurt-Angle-%2701-WWE-2K23-963270867 | DexPac rigged 2K23 Blender models (Roman Reigns advanced rig, Kurt Angle '01). Free login to download. |
| https://openiv.org/download-wwe-2k23-cody-rhodes-add-on-ped/ | WWE 2K23 Cody Rhodes GTA V add-on ped (33 MB, facial rig). Needs conversion back from GTA format; download link needs a live browser. |
| https://smacktalks.org/forums/topic/80156-wwe-2k23-graphics-placeholder-mod-version-3-updated-for-version-118/ | Graphics Placeholder Mod v3 — Mega link needs browser/click-through. A mod, not menu files. |
| https://www.mediafire.com/file/7n3t2ibvd5a5dpq/WWE_2K23_(Pofos).rar/file | All superstar pofos in one rar. MediaFire JS download page; browser step. (Same data already pulled via Drive.) |
| https://steamcommunity.com/sharedfiles/filedetails/?id=3199948646&searchtext= | "WWE 2K23 Menu Background" — 541 MB video wallpaper extracted from game files. Video only, not menu layout. |

Also blocked, owner decision (say plainly, do not work around):
- **Real 2K23 menu files and Showcase files** need a 2K23 install +
  CakeTools. Owner correction 2026-11-23: do NOT use his Steam install
  (that would mean starting over). No other source for the `.cak` files
  exists. Until that decision is revisited, menu/Showcase stay
  reference-docs only.
- **Motion PACs** (the actual clip source) have no known free public
  download; the community shares individual character PACs, not motion
  packs. The 2K19 moves pack precedent (34 motion PACs) has no 2K23
  equivalent in hand.

## 6. Decrypt-everything coordinator — overlap check

`~/workspace/bannon-decrypt-all.md` **does not exist**. The coordinator
record is `~/workspace/bannon-extract-decode-decrypt-all.md` plus
`~/workspace/bannon-decrypt-all/` (`inventory.md`, `local-decodes.md`,
`cak-unlock.md`). Its 2K23 section (§8) says only "Not torn down",
community route via SmackTalks, menu lane running — **it does not touch
2K23 PACs** (its lanes are VPW2, 2K26, Tekken/TNA/Def Jam/2K19, VM prep).
No overlap, no conflict, no coordination needed beyond this note.

## 7. Working files from this lane

- Unpacked PAC: `~/workspace/bannon-clips-all/work-2k23/unpacked/`
  (38 files + `FILES-SHA256.txt`, 58,246,376 B total).
- This record: `~/workspace/bannon-clips-all/2k23-pacs.md`.

## 8. Note seen while working (out of scope for this lane)

While this lane ran, `~/MEMORY.md` changed outside this conversation: owner
corrections dated 2026-11-23 08:28–08:29 EST — NO automatic delivery, EVER;
the forklift hold lasts until the player delivers via ZONE or the opponent
struggles out; the auto-deliver-after-3s + player-auto-advance in the
grapple-deliver brick must be stripped, and a struggle-out brick is
required. Refined 08:29 EST: it is the HELD fighter who hits/kicks the
carrier while struggling out — carrier strikes during a carry are NOT in
scope. Principle: a fighter can only strike with a hand that is FREE; the
carrier's hands are occupied holding the opponent. Flagging here only so
the parent sees it; this lane took no action on it.
