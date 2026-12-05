# Landing plan — Round-3 Survey S4: VM + Drive remainder

**Surveyed:** 2026-11-23 ~23:12–23:40 EST. **Read-only** — no pushes, merges,
deletions, copies, or uploads anywhere. No writes to VM disk (all hashing
streamed stdout→local files; rclone used read-only `lsf`/`size`).
**Companion file:** `manifest.tsv` (same dir). Evidence in this dir:
`previews.sha1`, `koc2.sha1`, `arena.sha1`, `emulatorjs.sha1` (git blob SHAs
computed on the VM), `roms.sha256`, `live-small-files.b64` (7 live text files),
`repo-VERSION-emulatorjs.md`, `hashwalk.py`.

**Repo refs:** Bannon `muse/wrestling-arcade` **14f9b18a7e** (full recursive
tree fetched, truncated=False, 31,723 entries — saved at
`survey/round3/_trees/tree-arcade-14f9b18a7e.json` for reuse); main ae60ccf895;
web-upgrade c5b5d1ab63; western-heart main ebfd81e13f. Rate: 2,420 at start,
1,919 at end (~20 API calls used — 1 tree fetch, ~8 contents fetches, heads,
rate checks).

**VM state:** hostname bannon-oracle-vm verified, up 4d 13h. **Disk 100% FULL:
45 MB free** (47 MB at 03:25 UTC, 46 MB at first check this session — still
shrinking ~1 MB/hr). qBittorrent PIDs 111901 + 119774 alive, untouched.
`/dev/shm/tbtools/` intact (no reboot since the drive lane); rclone binary at
`/dev/shm/tbtools/rclone`, config `/dev/shm/tbtools/rclone.conf` (`[drive]`
section, 5TB account marquiswhitacre@gmail.com).

---

## Headline

**The VM remainder is much smaller than S5 scoped — most of it already landed
via other round-2 lanes.** Of S5's live-only list, only **158 files / 64.2 MB**
still need a GitHub landing (13 koc2 GLBs + 2 PS2 HTML files + games.json),
and **none of the five Drive-bound sets has been uploaded yet** — the Drive
backlog is the real remaining work: **~14.28 GB unique bytes** across 5 sets.

| Group | Files | Bytes | Verdict |
|---|---|---:|---|
| GitHub: koc2 (155) + PS2 html (2) + games.json (1) | 158 | 64,232,999 | LAND (1 PR, ~170 API calls) |
| Drive: pwm-free + S2 + G5 + S3 + roms (unique) | 5,312 | ~14,284,846,478 | LAND-DRIVE (5 upload jobs) |
| Already landed / repo-newer / re-pullable (VM) | 5,121+ | ~1.9 GB | DONE / SKIP (verified) |
| Held (Bannon half, backups, decisions) | — | ~24 GB | HOLD (see §5) |

---

## 1. VM items — current-state verification

Every item below was re-verified against **current** VM state (fresh hashes,
not the S5 snapshot) and the **current** arcade head.

### 1.1 previews/ — DONE (VM copy matches what landed)

- VM: 4,831 files, 1,432,920,445 B. Repo `arcade/moveset/data/previews/`:
  4,831 blobs.
- **4,831/4,831 git blob SHAs match**: 3,656 at the same path + 1,175 flat
  `nm_*.json` files matching the repo's `nm-deploy/nm_*.json` blobs.
  0 mismatches, 0 missing, 0 extra.
- **Layout note (not a gap):** the live deploy keeps the 1,175 No Mercy
  preview JSONs FLAT under `previews/`, while the repo nests them under
  `previews/nm-deploy/`. Content is identical; do not "fix" by re-pushing.
  If a future deploy mirrors the repo layout, the app's preview loader must
  look in `nm-deploy/` for those files (or the deploy flattens them).

### 1.2 moveset/arena/ — DONE (landed by G1, not from the VM)

- VM: 49 files, 39,810,293 B (6 GLBs + texmap2k.json + 42 textures).
- **49/49 SHAs match** `moveset-creator/app/arena/` on arcade (G1, PR #499).
  S5's landing item evaporated: G1 landed from local v2 copies that were
  byte-identical to live. No action.

### 1.3 moveset/models/koc2/ — LAND (13 new + 142 zero-cost dupes)

- VM: 155 GLBs, 64,167,804 B. Repo `moveset-creator/app/models/koc2/`:
  still empty (only the 2 root GLBs exist under `models/`).
- **142 of 155 are byte-identical to files already in the repo** at
  `moveset-creator/koc2-renders/glb_fullcolor/` (landed by G3, PR #503).
  The 13 genuinely new GLBs (5,392,848 B): black-tiger, gedo,
  genichiro-tenryu, hashif-khan, hiroshi-hase, katsuhiko-nakajima,
  kenta-kobashi, manabu-nakanishi, mitsuharu-misawa, shinsuke-nakamura,
  shinya-hashimoto, wataru-inoue, yoshihito-sasaki.
- **Recommendation: land all 155** to `moveset-creator/app/models/koc2/`
  (the live path mirror). The 142 add ~0 bytes of object storage — git
  dedupes identical blobs; only the 13 new blobs are new content. Landing
  only the 13 would leave `models/koc2/` a 13-file stub that doesn't mirror
  the deploy.
- Note the VM GLBs are the **fullcolor** builds (~410 KB each), NOT the
  smaller `glb/` builds (~292 KB) — the live deploy serves fullcolor.

### 1.4 The two PS2 HTML files — LAND

- `play-ps2-repo.html` (25,751 B, blob 00a2cad8fc27) and
  `play-ps2-vmfile.html` (21,825 B, blob 2c56a0d5ea80) — absent from the
  arcade tree. Land to `arcade/`.

### 1.5 games.json — LAND (live is newer)

- Live 17,619 B (blob 10f3be02acb6) vs repo 16,575 B (blob 9049f2e8).
  Structured JSON diff: live has **31 games vs repo 30** — adds
  `toukon-hybrid`, and upgrades `toukon` from `coming_soon` to `playable`
  (rom `roms/toukon-fullen.chd`, 372,039,105 B, sha1 `6e2b31dc...`).
- **Caution:** the toukon ROMs the live file references are **not on the
  VM** (see §5). Land games.json as metadata; the ROM gap is separate.

### 1.6 Diff-first files — all resolve to SKIP (repo newer or already present)

| File | Live | Repo | Direction | Verdict |
|---|---|---|---|---|
| `moveset/data/roster.json` | 64,677 B, 96a294b4 | `moveset-creator/app/data/roster.json`, 64,734 B, be0678c0 | **Repo newer** — run #4 + move-variants pinning pass (2026-11-21): 7 wrestlers (akira, d-lo-brown, great-muta, jamal, keiji-mutoh, shinsuke-nakamura, vader) gained pinned 2K26 moves; same 209 wrestlers, same categories | SKIP; live needs a **redeploy** |
| `moveset/styles.css` | 30,825 B, 38bc36ca | Canonical `moveset-creator/app/styles.css` 30,779 B, 9ce7bdfa — BUT live blob **already in repo** at `moveset-creator/live/styles.css` + `archive/{features,switcher}/app/styles.css` | Content present; 46 B diff vs canonical is a deploy question | SKIP |
| `README.md` | 6,791 B, f0d7c794 | `arcade/README.md` 6,868 B, 8a026d2e | **Repo newer** — carries Mars's 2026-11-20 order ('Raw and whole-game files CAN go in repos'); live still has the old 'Never commit ROMs…' line | SKIP; live needs a **redeploy** |
| `emulatorjs/VERSION.md` | 2,176 B, f9d43bad | `arcade/emulatorjs/VERSION.md` 2,638 B, 30bf4774 | **Repo newer** — has the 4.3.0-pre prerelease record (games lane, 2026-11-23) | SKIP; live needs a **redeploy** |

**Redeploy note (not a landing):** three live files are stale vs the repo
(roster.json, README.md, emulatorjs/VERSION.md). The arcade deploy lane
should sync them from `muse/wrestling-arcade` @ 14f9b18a7e at the next
deploy. Do NOT push the live copies — that would regress the repo.

### 1.7 EmulatorJS delta — NO-LAND confirmed

- Live: full upstream v4.2.3, 281 files, 309,377,839 B (VERSION.md: release
  `4.2.3.7z`, 303,554,683 B, SHA-256 `07d451bc…`). Repo: 158-file subset.
- **157/158 repo files match live SHAs**; the only diff is VERSION.md
  (repo newer, §1.6). 123 live-only files are re-pullable upstream via
  `arcade/tools/pull-emulatorjs.sh`. No action.

### 1.8 New files since S5 (~11:31 EST) — all already landed

- Under `/var/www/arcade`, exactly **3 files** changed since S5: the v14
  trio (`moveset/app.js` 181,165 B, `moveset/index.html` 4,326 B,
  `moveset/PREVIEW_CLIPS.md` 5,351 B; 2026-11-24 02:26Z). SHAs match PR
  #527 (merged) exactly. No action.
- New top-level `/home/ubuntu` dirs since S5 (both Bannon half — flag only):
  `texconv-arena/` (1 file, 2,418 B — arena-rebrand texture lane) and
  `bannon-roster-proof/` (7 files, 1,342,800 B — roster-proof lane).
- Deep-new-file detection inside existing Bannon workdirs is the Bannon
  sweep's scope (it inventories the whole machine); this survey covered
  `/var/www/arcade` exhaustively + new top-level dirs. `/var/www/bannon-v3`
  was modified 2026-11-24 01:48Z by the Bannon deploy lane (out of scope).

### 1.9 Hunt downloads/ — BANNON HALF (size/count only)

1,111 files, ~8.0 GB total: dlc-personas/hunt 949/2.3G, nxt-hunt/downloads
28/1.1G, 2k26-preextracted-hunt/downloads 58/2.6G, pull-batch-a/downloads
36/392M, hunt-72 batch-c 15/380M, d1 17/927M, b2 5/313M, u5 3/61M;
batch-d2 + batch-zh downloads are EMPTY (0 files). Not inventoried per brief.

---

## 2. Drive-bound sets — NONE is on Drive yet

Verified via the VM's rclone against the **5TB account**
(marquiswhitacre@gmail.com): Drive root listing + `Bannon/` listing +
11 targeted `lsf` probes (pwm-free, roms, creator-koc2-renders,
koc2-renders, arcade, Bannon/* variants, Bannon/games) — every probe
returned "directory not found". **`Bannon/` contains only `2K26-source/`.**
No upload job has run for any of these five sets.

**Account note:** the Google Drive connector on this VM is connected to
Mars's **personal/music account** (Mochiichao, songs — no Bannon content at
all), NOT the 5TB account. All 5TB Drive access goes through the VM's
rclone token. Local rclone is NOT installed.

| Set | Files | Bytes | Manifest in repo? | On Drive? |
|---|---:|---:|---|---|
| pwm-free (+ perry-saturn RAR) | 615 | 11,105,697,383 (10.343 GiB) | YES — web-upgrade `docs/joemashups-pull/pwm-free-manifest.tsv` (105,603 B, sha 2bab0405a30d, verified) | **NO** |
| S2 Drive-bound | 3,697 | 460,559,149 (439.2 MiB) | NO — generate from `survey/gallery-anim/manifest.tsv` (status=drive) | **NO** |
| S1 G5 KoC2 bulk | 973 | 304,560,923 (290.5 MB) | YES — arcade `moveset-creator/koc2-renders/DRIVE-MANIFEST.tsv` (104,783 B, sha eb47f41e055d, verified on head) | **NO** |
| S3 Drive (13 files) | 13 | 718,430,349 (685.1 MiB; 684,875,917 unique) | NO — generate from `survey/games/manifest.tsv` (action=drive). PR #1854 body confirms it was NOT included | **NO** |
| VM roms/ | 14 | 1,806,907,389 (1.68 GiB) | NO — generate from `roms.sha256` (this dir) + sizes | **NO** |
| **Total (unique)** | **5,312** | **~14,284,846,478 (13.30 GiB)** | | |

Local source check: all five sets' sources are present and complete —
pwm-free 614 files / 21 over 100 MB (re-verified); S2 0 missing; G5 0
missing; S3 0 missing; roms 14/14 on the VM.

**Dedupes (upload once, reference from both manifests):**
- S3's two No Mercy `.z64` rows are the same file (sha fc561fce…) —
  33,554,432 B saved.
- 3 roms/ files are byte-identical to S3 files (77,754,283 B):
  no-mercy-rev-a.zip, vpw2-english-complete.zip, vpw2-english.zip
  (= vpw2-english-beta3.zip).

### Upload job specs

No destination folder was ever specified for any set — the manifests just
say "the 5TB Google Drive". Proposed destinations below need the
coordinator's sign-off (one decision, five folders):

| Job | Source | Dest (proposed) | Size | Manifest status |
|---|---|---|---|---|
| U1 pwm-free | `~/workspace/joemashups-pull/sources/pwm-free/` + `sources/perry-saturn-2k23-smacktalks/perry_saturn_2k23_tkn57.rar` | `Bannon/pwm-free/` | 10.343 GiB | Landed (web-upgrade) |
| U2 S2 | `~/workspace/{anim-perfect-rigs,anim-real-models,nakamura-side-by-side,vpw2-hidden25-renders}/` per manifest rows | `Bannon/gallery-anim-drive/` (mirror local paths) | 439.2 MiB | Generate + land with/after upload |
| U3 G5 | `~/workspace/creator-koc2-renders/{renders,obj,elf}/` | `Bannon/creator-koc2-renders-drive/` (mirror renders/+obj/+elf/) | 290.5 MB | Landed (arcade) |
| U4 S3 | `~/workspace/{koc2-english,no-mercy-rom,no-mercy-reextract,vpw2-english-complete}/` per manifest rows | `Bannon/games-drive/` | 685.1 MiB (684.9 unique) | Generate + land with/after upload |
| U5 roms | VM `/var/www/arcade/roms/` | `Bannon/arcade-roms/` | 1.68 GiB | Generate + land with/after upload |

**Upload mechanics (for the Drive lane):**
- U1–U4 sources are on **this VM** (local workspace); U5's source is on
  the **Oracle VM**. The only 5TB Drive token lives in the VM's rclone
  config (`/dev/shm/tbtools/rclone.conf` — RAM, dies on reboot; a copy also
  exists at `/home/ubuntu/.config/rclone/rclone.conf`).
- Options: (a) install rclone locally + fresh OAuth for the 5TB account
  (needs Mars's sign-in — the account's sign-in was previously blocked,
  usable from his phone); (b) rsync sources to the Oracle VM and upload
  from there with its rclone — **but the VM disk is 100% full (45 MB
  free)**, so nothing can stage there; a streaming pipe (rsync→rclone
  via stdin / `rclone rcat`) would be needed, or the disk expansion first.
  **Recommend (a)** for U1–U4 (local, 11.8 GB) and the VM's rclone for U5
  (source already there, 1.68 GB, no staging needed).
- Quota-friendly settings per the drive lane (proven: 0 quota errors):
  `--checkers 2 --tpslimit 5-6 --drive-pacer-min-sleep 100ms`.
- Drive space is fine: 304.283 GiB used of 5 TB; +13.3 GiB is ~0.3%.
- Verify after upload with `rclone check` (hash) per set; never delete
  sources until verified on Drive AND Mars says so (standing rule).
- S2 + S3 + roms manifests should be generated (path/size/sha256 — all
  already in the survey manifests / `roms.sha256`) and landed in the repo
  next to the related work when the uploads complete.

---

## 3. 2K26-source transfer + 12,561 post-transfer files (status only)

- **Transfer re-confirmed intact:** `rclone size drive:Bannon/2K26-source`
  = **9,319 objects / 326,721,001,798 B** — byte-exact match to the
  drive-completion lane's verified figure. Not re-verified in full, per
  brief.
- **12,561 post-transfer files** (15,416,948,724 B / ~14.36 GiB), list at
  `lane-drive-complete/evidence/post-transfer-missing-12561.txt`: a
  follow-up sync **DECISION**, not re-planned here. Contents include
  Denuvo-related source, WWE2K26_x64.exe, a wine prefix, and new subset
  extractions. Coordinator/Mars decide whether to sync them to Drive.

---

## 4. Recommended GitHub landing (one group)

**Group G-VM1 — VM remainder, base `muse/wrestling-arcade`, one PR:**

| Content | Files | Bytes | Dest |
|---|---:|---:|---|
| koc2 GLBs (all 155: 13 new + 142 blob-dupes) | 155 | 64,167,804 | `moveset-creator/app/models/koc2/` |
| play-ps2-repo.html + play-ps2-vmfile.html | 2 | 47,576 | `arcade/` |
| games.json (live, overwrites repo 9049f2e8) | 1 | 17,619 | `arcade/games.json` |
| **Total** | **158** | **64,232,999** | |

- Est. API calls: ~158 blob POSTs + ~8 bottom-up trees + commit + ref +
  PR ≈ **~170 calls** — fits easily in one rate window. Single batch or
  two commits; verify via destination subtree (as #520/#525 did).
- Base: `muse/wrestling-arcade` (all three dest dirs live there; G1/G2/G3
  precedent). Coordinator merges after verify (arcade rule).
- Re-check the arcade head + the 3 destination SHAs at push time (heads
  move constantly; games.json is an overwrite — confirm the base blob is
  still 9049f2e8 before pushing).
- The S2/S3/roms Drive manifests (3 small files) can ride in a second
  small PR or with the handoff-docs phase — coordinator's call.

---

## 5. Held items + why

| Item | Why held |
|---|---|
| `games.json.bak-toukon-test` (17 KB) | Backup file; do not land. |
| toukon ROMs (toukon-fullen.chd 372 MB + hybrid track1 210 MB) | **Files absent from the VM.** Bannon sweep laneB's blobcheck (`/home/ubuntu/vm-sweep-laneB/blobcheck/toukon.txt`): `/home/ubuntu/toukon-english` 76 files NOWHERE (1,072,027,256 B), only 3 files / 5,654 B found. Rebuild from western-heart branch `muse/toukon-english` tools/docs is a Bannon-side decision. Live games.json references them anyway (it still lands as metadata). |
| texconv-arena/ + bannon-roster-proof/ (new VM dirs) | Bannon-half lane workdirs; flag to the Bannon sweep. |
| Hunt downloads/ (~8.0 GB, 1,111 files) | Bannon half; needs a modhunt-style landing lane (GitHub small + Drive+manifest big). |
| 12,561 post-transfer files (14.36 GiB) | Follow-up sync decision (coordinator/Mars). |
| 94.3 GB of 2K25 zeros on Drive | Mars's call (delete vs keep) — standing decision item. |

---

## 6. Decisions needed

1. **Drive destination folder names** for U1–U5 (proposed in §2 — one
   sign-off covers all five).
2. **Upload route for U1–U4** (local sources): install rclone locally +
   fresh 5TB OAuth (needs Mars's sign-in) vs streaming through the Oracle
   VM (disk 100% full — no staging possible). Recommend local rclone.
3. **Toukon ROMs**: rebuild from `muse/toukon-english` (Bannon side) or
   leave games.json pointing at absent files? (Also: the live toukon entry
   claims `playable` while its ROM is gone — the arcade deploy should
   arguably flip it back to `coming_soon` until the ROM exists.)
4. **Live redeploy** of the three stale files (roster.json, README.md,
   emulatorjs/VERSION.md) from the repo — arcade deploy lane's job, not a
   landing.
5. **12,561 post-transfer sync** — standing decision (see §3).
6. **94 GB of 2K25 zeros on Drive** — standing Mars decision.

---

## 7. Surprises / things the coordinator should know

1. **S5's VM landing list mostly evaporated.** Arena (49/49) and previews
   (4,831/4,831) already match the repo; 142/155 koc2 GLBs are already in
   at `glb_fullcolor/`; live styles.css content is already in the repo at
   3 paths. Round-2 lanes landed the same content from other copies.
2. **No Drive upload has happened for any set.** `Bannon/` on Drive holds
   only `2K26-source/`. The Drive backlog (~13.3 GiB) is now the biggest
   remaining chunk of round 3.
3. **The locally-connected Drive account is the wrong one** for this work
   (personal/music account, zero Bannon content). All 5TB checks went
   through the VM's rclone.
4. **Live games.json claims toukon is playable, but its ROM is gone.**
   The Bannon sweep lane already documented the loss (76 files NOWHERE).
5. **VM disk still shrinking** (47 → 45 MB free over ~20 h) with no
   expansion in sight — the DODI repack and any VM staging stay blocked.
6. **Previews layout differs live vs repo** (flat vs `nm-deploy/`-nested)
   — content-identical, but a future repo-mirroring deploy must account
   for it.
