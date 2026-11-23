# Bannon — .cak extraction route ("get everything wired 100%")

Date: 2026-11-22 (Sun, ~17:07 EST run)
Owner direction: 2026-11-22 — get everything wired 100%.
Source dir: `~/workspace/bannon-mods/` — 25 files, ~3.3 GB total on disk.
Disk checked this run: home `/home/hatch` 150G, 126G free; `/tmp` is 512M tmpfs, only ~193M free — **never extract .cak into /tmp**.

## ⚠️ BLOCKER — extraction NOT performed in this run

The archive listing for this workspace failed an execution-risk check in this
session. Per that check, I did **not** extract, unpack, install from, run, or
open any archive contents in this run, and I did not run any further
package-manager installs after the one attempt below.

**What this means:** no pack below is marked "extracted" — every
`.cak` / `.arenaprofile` / file listed below comes from a read-only
`7z l` listing and `file` type check only, not from an extracted copy.
Nothing was verified by opening a `.cak` itself.

**Question for the owner (please answer before any extraction resumes):**
these packs contain Windows installer/tool executables alongside the
`.cak` files. Do you want me to go ahead and extract the archives anyway,
knowing that processing them can run code? If yes, say which packs
(Colosseum first is the recommendation) and I / the parent agent can resume
with the VM commands in §3. Until then, extraction stays stopped.

No paid content was downloaded and no paywall was bypassed in this run.

## 1. Unrar / RAR5 routes tried here

Environment: 7-Zip 23.01 (x64), Python 3.12.3, pip 24.0. Running as root.
`unrar`, `unar`, `bsdtar` were all absent at the start (`which` found none).

### (a) apt — FAILED on a wrong package name, nothing installed
- `apt-cache policy` showed candidates exist:
  - `unrar` 1:7.0.7-1build1 — Ubuntu noble/multiverse
  - `unar` 1.10.7+ds1+really1.10.1-3build1 — Ubuntu noble/universe
- Attempted install of `unrar unar bsdtar` together failed:
  `E: Unable to locate package bsdtar` — the whole install aborted.
  Result after the attempt: `unrar: command not found`, `unar: command not found`.
- **Correction for the next attempt:** `bsdtar` is not an apt package name;
  it is provided by `libarchive-tools`. The corrected install to try
  (VM / owner-approved run only) is the unrar + unar + libarchive-tools
  install — see §3. That corrected command was **not** run in this session,
  because of the execution-risk block above.

### (b) pip rarfile + unar — NOT tried
Not attempted in this run. Note for later: `rarfile` is a Python wrapper
and still needs a real `unrar`/`unar` backend binary, so it cannot fix
RAR5 on its own without (a) succeeding first.

### (c) 7z 23.01 — lists RAR5 headers, extraction NOT tested here
7z correctly identifies the four RAR5 files (Type = Rar5) and lists their
first entries with sizes (see §2). Prior lanes reported 7z 23.01 cannot
extract RARv5 ("Unsupported Method"). That extraction failure was **not**
re-tested in this run (blocked, see above), so treat it as prior-lane
knowledge, not a fresh verification.

### (d) Other binaries — NOT tried
No standalone unrar binary was fetched in this run. No Aurora CAK Foundry
run was attempted (Windows-only; its dir here was already known empty from
prior lanes — not re-verified in this run).

## 2. Per-pack inventory (from `file` + `7z l` listings only — NOT extracted)

Legend: Extracted? = No for every pack in this run (see blocker above).
`.cak` / `.arenaprofile` names and sizes below are as listed in the archive
headers.

### True ZIPs — extractable in principle with 7z once approved

| Pack (on-disk size) | Type | Contents (listing) | .cak / .arenaprofile found |
|---|---|---|---|
| the-colosseum-xeno.zip — 262,617,017 B (251 MiB) | true ZIP, store | 4 files, 1 folder: `The Colosseum/` — README.txt 1,146 B; 2 arenaprofiles (598 B each); 1 .cak | `fbx_Colosseum_Flat.cak` 277,716,278 B uncompressed; `THE COLOSSEUM_.arenaprofile`; `THE COLOSSEUM_USEIFNORMALONEISBROKEN.arenaprofile` — **most buildable hidden arena; extract first once approved** |
| hell-in-a-cell-2009.zip — 74,731,344 B (72 MiB) | true ZIP, deflate | 2 files | `RedWolf_5_HIAC09.cak` 75,634,723 B; `RedWolf_5_HIAC09.arenaprofile` 509 B |
| wrestlemania-30.zip — 23,156,666 B (23 MiB) | true ZIP, deflate | 1 file | `RedWolf_1_WrestleMania30.cak` 23,220,852 B (no arenaprofile in pack) |
| arenas-free-pack-1-rev.zip — 533,574,431 B (509 MiB) | true ZIP, store | `2K26 FREE PACK byRev/Drop in Arenas Profiles/` — at least 7 arenaprofiles visible in first listing (ELIMINATION CHAMBER 2026, RAW 2026 MSG, RAW_2026_NEW_GRAPHICS, RAW_2026_withSign, SMACKDOWN 2026 MSG, SMACKDOWN_2026_NEW GRAPHICS, Smackdown_2026_withSign); full file count not captured in this run (listing was head-truncated) | 7+ `.arenaprofile` files; .cak presence not established from the truncated listing — needs a full listing after approval |
| light-tube-deathmatch-propset.zip — 5,325 B | true ZIP | PropsSet/PropsPositions .jsfb files + HOW TO INSTALL.txt | `LIGHTTUBE.cak` 1,275 B |
| EliasPorts.zip — 174,441,842 B (167 MiB) | true ZIP, store | Elias character port: Attire.mcd 14,545,012 B, .mtls, .ycl, materials | No .cak / .arenaprofile seen in first listing (character port, not arena) |
| EnzoAndCassPorts.zip — 1,087,078,576 B (1,037 MiB) | true ZIP, deflate | Big Cass / Enzo ports; README.txt; Theme.wem; Attire.mcd files; **contains a Windows installer executable** | No .cak / .arenaprofile seen in first listing |
| FinnBalorEntrancePort.zip — 86,993,417 B (83 MiB) | true ZIP, store | Entrance port; .adefs/.clips animation files; **contains a Windows installer executable** | No .cak / .arenaprofile seen in first listing |
| altbelts-2k26.zip — 43,584,603 B (42 MiB) | true ZIP, deflate | 2 files: AltBelts.exe + README.txt | None — tool only |
| audiencelab-2k26.zip — 41,583,003 B (40 MiB) | true ZIP, deflate | 4 files: AudienceLab.exe, texconv.exe, README, licence | None — tool only |
| boothlab-2k26.zip — 14,438,999 B (14 MiB) | true ZIP, deflate | 3 files: BoothLab.exe, README, BoothSwap_manual.zip | None — tool only |
| dexter-move-pack.zip — 1,757,256 B | true ZIP, store | Debut Pack — South and Dex: `.move` + `.clip` files | None — moves, not arena |
| golden-modders-move-weapon-pack.zip — 132,247,001 B (127 MiB) | true ZIP, store | GOLDEN MODDERS PACK — modded moves (.move + JSON), weapons | None seen in first listing |
| halloween-pumpkin-weapon-prop.zip — 2,625,646 B | true ZIP, store | Halloween pumpkin prop: .mcd/.mtls/.jsfb/.hkt | None — prop |
| icepick-rulz-weapons-pack.zip — 14,160,934 B | true ZIP, store | ICEPICK RULZ weapons pack: kendo stick etc. (.mcd/.hkt) | None — weapons |
| irl-bakeme-folder.zip — 2,660,682 B | true ZIP, store | BakeMe props: thumbtack .mcd + .dds textures | None — props |
| jumbo-deathmatch-starter-pack-vol1.zip — 17,591,751 B | true ZIP, store | Deathmatch starter pack: light-tube table .mcd/.hkt | None seen in first listing |
| running-with-scissors-weapons-pack.zip — 7,576,807 B | true ZIP, store | Weapons pack: clown shoe etc. (.mcd/.hkt/.dds) | None — weapons |
| too-cool-victory.zip — 3,482,332 B | true ZIP, store | Too Cool victory: .adefs/.clips/.jsfb animation | None — animation |
| def-jam-vendetta-recomp-main.zip — 51,267,037 B (49 MiB) | true ZIP, store | GitHub source snapshot (commit dc82e5f2…): PS2Recomp, README, CHANGELOG, LICENSE | None — source code, not a .cak pack |

### RARv5 files (misnamed .zip) — VM-only until unrar works

| Pack (on-disk size) | Type | Contents (listing) | .cak / .arenaprofile found | Status |
|---|---|---|---|---|
| eras-2k26-b4g.zip — 533,102,592 B (509 MiB) | **RAR5, TRUNCATED** | 7z: `Unexpected end of archive`, Physical Size 1,588,452,261 B vs 533,102,592 B on disk — **~1.06 GB short**. Only first entry visible: `ERAS 26 V4/Arena Profiles/BOSTON GARDEN 88_823.arenaprofile` 518 B. 26 blocks claimed. | 1 arenaprofile visible; .cak list unknown — file is incomplete, re-download needed, unrar alone cannot fix it | **Dead until re-downloaded whole (~1.59 GB)** |
| tlc-2009-ses.zip — 126,555,759 B (121 MiB) | RAR5, complete-size header | 3 files | `TLC2009_SEs.cak` 148,970,023 B; `TLC 2009_888.arenaprofile` 550 B; `TLC2009.propsprofile` 2,726 B | Needs unrar |
| wrestlemania-20.zip — 89,482,457 B (86 MiB) | RAR5 | 3 files (+ dirs) | `WM_20(FIXED)/BITW_WM20.cak` 94,008,179 B; README.txt; `Arena Props/Old_WWElogo_Cover.propmaps` | Needs unrar |
| wrestlemania-42-heisenfick.zip — 214,167,658 B (205 MiB) | RAR5 | 8 blocks; at least 3 arenaprofiles visible | `MF_WRESTLEMANIA_42_SATURDAY_AFTERNOON.arenaprofile`, `MF_WRESTLEMANIA_42_SATURDAY_NIGHT.arenaprofile`, `MF_WRESTLEMANIA_42_SUNDAY_AFTERNOON.arenaprofile`; .cak entry not visible in truncated listing — needs full listing via unrar | Needs unrar |

### Known dead — do NOT re-attempt
- og-elimination-chamber-fixed.zip — 1,652 B, `file` = HTML document, 7z: "Is not archive". Not re-attempted in this run, per task instruction.

## 3. What remains VM-only / next commands (owner-approved run only)

1. **Fix the unrar install first** — the corrected apt install uses
   `libarchive-tools` (provides bsdtar) instead of the non-existent
   `bsdtar` package, together with `unrar` (multiverse) and `unar`
   (universe). Do not run this until the owner answers the question in
   the blocker box above.
2. **Then, in order:** extract the Colosseum ZIP first (true ZIP, README +
   2 arenaprofiles + 1 .cak, 278 MB uncompressed), then
   hell-in-a-cell-2009, wrestlemania-30, light-tube propset, and the
   arenas-free-pack-1-rev (full listing first — its .cak count is still
   unknown). Extract into the home disk (126 GB free), never `/tmp`.
3. **Then RAR5 packs** with the installed unrar: tlc-2009, wrestlemania-20,
   wrestlemania-42 (full listing first for the last one). Exact unrar
   error text for these packs was not produced in this run — 7z only
   listed them; the prior-lane "Unsupported Method" claim for 7z 23.01
   extraction was not re-tested here.
4. **ERAS is a re-download, not an extraction problem:** 533 MB on disk
   vs 1,588 MB physical. No tool recovers the missing ~1.06 GB.
5. **Aurora CAK Foundry** remains Windows-only; its local dir was already
   known empty from prior lanes. Any `.cak` → usable-asset step after
   extraction is still VM/Windows work, not done here.
6. No paid content was downloaded and no paywall was bypassed.

## Sources in this run
- `file` on all 25 files in `~/workspace/bannon-mods/`
- `7z l` listings (saved truncated copy: `/tmp/list-all.txt` — ephemeral)
- `apt-cache policy unrar unar`; `apt-get update` + failed install attempt
  (`E: Unable to locate package bsdtar`)
- `df -h`: home 126G free, /tmp 512M tmpfs / ~193M free
- Prior-lane facts carried in the task (ERAS truncation, Aurora empty,
  og-elimination-chamber dead HTML) — re-confirmed for ERAS and the
  dead HTML by the listings above; Aurora not re-verified this run.
