# TeraBox 2K move — UPLOAD PLAN

**Goal:** move /data/2k (Oracle VM) to TeraBox folder `Bannon/2K26-source`.
**Status 2026-11-20 ~12:45:** route confirmed + tooling staged + inventory complete. **BLOCKED on auth** — needs the `ndus` session cookie from Mars's logged-in terabox.com session (see §6). Nothing has been uploaded yet. Nothing has been deleted.

## 1. Inventory (verified on the VM 2026-11-20 ~12:35, manifest: inventory.tsv)

| Bucket | Files | Apparent size | Real (allocated) size | Action |
|---|---|---|---|---|
| Complete, ≤20 GB | 8,655 | 3.43 GB | 3.43 GB | **Phase 1 — direct upload** |
| Complete, >20 GB | 3 | 115.4 GB | 115.4 GB | **Phase 2 — split into 4 GB parts, upload parts** |
| Sparse / incomplete | 7 | 108.0 GB | 2.01 GB | **SKIP — do not upload (broken data)** |
| Credential-bearing | 2 | 8 KB | 8 KB | **NEVER upload** |
| **Total** | **8,665** | **226.8 GB** | **120.8 GB** | **Upload ≈ 118.8 GB real data** |

Full per-file inventory (apparent size, allocated size, % complete) is in [inventory.tsv](sandbox://workspace/terabox-2k-move/inventory.tsv).

### The 3 big complete files (Phase 2 — split)
All 100% allocated (complete), all in the 2K26 FitGirl HV Repack:
- `downloads/2k26fg/WWE 2K26 [FitGirl HV Repack]/fg-01.bin` — 61.9 GB → 16 × 4 GB parts
- `downloads/2k26fg/WWE 2K26 [FitGirl HV Repack]/fg-02.bin` — 27.9 GB → 7 parts
- `downloads/2k26fg/WWE 2K26 [FitGirl HV Repack]/fg-03.bin` — 25.6 GB → 7 parts

SHA-256 of the originals: being computed on the VM (`/dev/shm/tbtools/bigfiles.sha256`, background job started ~12:38).

### The 7 sparse files (SKIP — uploading stores broken data)
These are unfinished qBittorrent downloads (sparse pre-allocated files, mostly zeros):
- `downloads/wwe2k25-fitgirl-v128/WWE 2K25 [FitGirl Repack]/fg-01.bin` — **0.4%** downloaded (74.85 GB apparent, 0.30 GB real)
- `downloads/wwe2k25-fitgirl-v128/WWE 2K25 [FitGirl Repack]/fg-02.bin` — **0.4%** (19.46 GB apparent, 0.09 GB real)
- `downloads/2k26/WWE 2K26/bakedfile90.cak` — **11.1%** (5.45 GB apparent, 0.60 GB real)
- `downloads/2k26/WWE 2K26/bakedfile01.cak` — **12.6%** (4.32 GB apparent, 0.55 GB real)
- `downloads/2k26/WWE 2K26/bakedfile52.cak` — **13.3%** (2.20 GB apparent, 0.29 GB real)
- `downloads/2k26/WWE 2K26/bakedfile03.cak` — **10.6%** (1.66 GB apparent, 0.18 GB real)
- `downloads/2k26/.941c3f0db1b1626e6870e9b3f95fc5a3ad06c2a6.parts` — qBittorrent parts file (10 MB)

qBittorrent is still running on the VM (2 instances, WebUI 8080/8090), but the disk is 100% full so the torrents cannot progress. These files need their torrents finished first (after disk relief) — or Mars's call to abandon them. Note: the complete 2K26 FitGirl repack contains the full 2K26 game, so the raw CAK torrent is redundant as a content source; the 2K25 repack has no other copy.

### Never upload (credentials)
- `/data/2k/qb2k-pw.txt` — qBittorrent password
- `/data/2k/qb.log` — contains a temporary WebUI password in the log text

## 2. Route decision

| Route | Verdict |
|---|---|
| Official rclone | **No TeraBox backend** (issue #7496, help wanted) |
| **rclone-extra (gulp79 fork, v1.72.0-extra)** | **CHOSEN.** Unofficial rclone fork with a Terabox backend. Single static binary, `rclone copy` semantics, retries, `rclone check` verification. Auth = `ndus` cookie (or full cookie string). Binary staged on the VM at `/dev/shm/tbtools/rclone`, smoke-tested: `rclone v1.72.0-extra`, backend present, config option `--terabox-cookie` confirmed. Zip SHA-256: `8bf3fe3bb46f55252f4a6585a67e3ebd5c255673e57834e3bf618619318d80a0`. |
| Alist (Terabox driver) | Works (cookie auth, jsToken+sign), but a server + WebDAV/API layer — more moving parts than direct rclone. Fallback. |
| TeraboxUploaderCLI (Python, dnigamer) | Small, direct API, needs jsToken + 5 cookies. Fallback if rclone-extra fails on big files. |
| terabox-node (seiya-dev) | Node CLI suite, tb-upload with RapidUpload, ndus auth. Fallback. |
| terabox-complete-api | Needs a Cloudflare Worker token proxy — overkill. Rejected. |
| CloudsLinker | Paid third-party service. Rejected. |
| TeraBox official integrations API | Requires developer registration/app approval — not a quick path. |

**Why the VM, not the sandbox:** the files live on the VM and the VM has direct internet. The sandbox proxy cannot move 119 GB.

**Disk-full handling:** the VM disk is 100% full (9.9M free). Everything stages in `/dev/shm` (RAM tmpfs, 7.9G total, 7.8G free): rclone binary (~70MB), config, one 4GB split part at a time, logs, manifests. Nothing big is written to the VM disk. **Caveat: /dev/shm vanishes on reboot** — after any reboot, re-stage the binary + config (5-minute job, commands in §5).

## 3. TeraBox limits (verified from TeraBox's own blog + multiple sources)

- Free plan: **4 GB** max single file.
- Premium / Premium+: **20 GB** max single file (desktop client / API route; web upload capped at 4 GB regardless).
- Mars's account: Premium+ through Dec 18, 2026, auto-renew OFF; 58 GB used of 5,157 GB. The ~119 GB upload fits easily. After Dec 18 the free 1TB plan still covers the stored total (58 + 119 = 177 GB), and already-uploaded files stay.
- **Split size 4 GB** was chosen deliberately: safe under every plan (including free, if anything ever needs re-uploading), fits one part in /dev/shm with headroom, and keeps any single failure cheap to retry.

## 4. The upload (scripts in this dir — ready to run once auth exists)

Remote layout mirrors the source tree under `terabox:Bannon/2K26-source/`:
- `extracted/`, `tools/`, `torrents/` — copied as-is (Phase 1)
- `downloads/2k26fg/WWE 2K26 [FitGirl HV Repack]/fg-0{1,2,3}.bin.partNN` — split parts (Phase 2) + `fg-0N.bin.REASSEMBLY.txt` + `fg-0N.bin.parts.sha256` per file
- `MANIFEST.md` at the remote root — what was uploaded, what was skipped and why, hashes

### Phase 1 — `phase1_copy.sh`
`rclone copy /data/2k terabox:Bannon/2K26-source` with `--exclude` for the 3 big files, the 7 sparse files, and the 2 credential files. Then `rclone check` (size + hash) over the same set. ~8,653 files, 3.43 GB. Fast; also the end-to-end proof that the backend works.

### Phase 2 — `split_upload.sh <file> <remote-dir>` (×3 files)
For each big file: split into 4 GB parts with `dd`, one part at a time in /dev/shm → sha256sum the part → `rclone copy` the part → `rclone check` the part → delete the part → log to manifest. Resumable: on start it seeds the manifest from `rclone lsjson` of the remote dir, so already-uploaded parts are skipped even if /dev/shm was wiped. 30 parts total (16 + 7 + 7).

### Orchestrator — `run_all.sh`
Runs Phase 1, then Phase 2 for all three files, then writes `MANIFEST.md` (local + remote) and a final summary. Designed to run detached: `nohup ./run_all.sh > run.log 2>&1 &` (or tmux). Progress is in the logs + manifests.

### Time estimate
TeraBox ingest speed is unmeasured until Phase 1 runs. At 50 Mbps the full ~119 GB takes ~5.5 hours; at 20 Mbps ~13 hours. The job is resumable at every level (rclone retries per file, per-part manifest for splits), so it can run unattended across that window.

## 5. Re-staging after a reboot (VM disk is full — everything lives in /dev/shm)
```bash
mkdir -p /dev/shm/tbtools && cd /dev/shm/tbtools
curl -sL -o rclone.zip "https://github.com/gulp79/rclone-extra/releases/download/v1.72.0-extra/rclone-linux-amd64.zip"
# verify: sha256sum rclone.zip == 8bf3fe3bb46f55252f4a6585a67e3ebd5c255673e57834e3bf618619318d80a0
python3 -c "import zipfile; zipfile.ZipFile('rclone.zip').extractall('.')"
chmod +x rclone
# config: write rclone.conf from rclone.conf.template (cookie from the auth step), chmod 600
# scripts: scp phase1_copy.sh split_upload.sh run_all.sh from ~/workspace/terabox-2k-move/
```

## 6. BLOCKED — what is needed: the TeraBox session cookie

**UPDATE 2026-11-20 ~13:35 — the browser-cookie route below is DEAD:**
the cloud browser signed into terabox.com fine via Google but its
tooling CANNOT open DevTools, run JS, or read cookies (no CDP, no
cookie API), and Mars is phone-only so F12 cookie-copying is not
realistic. **The password route is prepared instead — see
[PASSWORD-LOGIN-PLAN.md](PASSWORD-LOGIN-PLAN.md):** `aioterabox`
logs in with email + password and yields the `ndus` cookie; `tb_login.py`
+ `run_login.sh` in this dir run it in one SSH call the moment the
password arrives via the Secure Vault. One open question gates it:
whether Mars's Google-created account can have a password at all
(UNVERIFIED — official docs lean NO; test in PASSWORD-LOGIN-PLAN.md
§4; QR login is the no-password fallback). The cookie facts below
still apply — the password route just obtains the same cookie
differently.

**Exactly what:** the `ndus` cookie value from a logged-in terabox.com browser session (starts with `Y-`). The rclone Terabox backend takes either the bare `ndus` value or the full browser cookie string. (The old "no password needed" line below is superseded — the password route DOES need Mars's TeraBox password via the Secure Vault; see PASSWORD-LOGIN-PLAN.md.)

**How the browser login agent gets it:** — SUPERSEDED 2026-11-20 ~13:35
(the browser cannot open DevTools or read cookies; see the update at
the top of this section and PASSWORD-LOGIN-PLAN.md). Kept for
reference only:
1. Sign in to https://www.terabox.com (Mars's standing authorization: use Google sign-in, fmmg.mars@gmail.com — no need to ask unless Google demands phone 2FA).
2. Open DevTools (F12) → Application → Cookies → `https://www.terabox.com` → copy the `ndus` value.
3. Hand the value to the upload lane through the secure flow (never in chat, never in a file in the workspace, never logged). It goes into `/dev/shm/tbtools/rclone.conf` on the VM (chmod 600, RAM-only, vanishes on reboot) — or as the `RCLONE_TERABOX_COOKIE` env var for the run.

**Notes:**
- The `ndus` cookie is long-lived (per TeraBox session-keeper docs: it does not expire on its own; only an explicit Sign Out kills it). It is equivalent to a password for the TeraBox account — treat it as a credential throughout.
- The previously documented uploader (`~/workspace/tools/terabox-uploader/tbupload.py` + `.creds.json` + session-keeper cron, per older AGENTS.md docs) does **not** exist on disk in this workspace — verified 2026-11-20 ~12:45. No existing session could be reused; a fresh sign-in is required.
- If the cookie expires mid-run (uploads start failing with auth errors), the run pauses at the manifest boundary and a fresh cookie resumes it — nothing already uploaded is lost.

## 7. After the upload (NOT yet authorized)
1. Verify: `rclone check` clean on Phase 1; all 30 parts present at the right sizes + hashes match the parts manifest; reassembly docs in place.
2. Report the verified upload to Mars with the exact folder + counts + hashes.
3. **Delete /data/2k ONLY when Mars says to** — the delete is his call, per the task order and the never-delete-game-files rule. (The PPP _work clear is a separate lane's job.)
