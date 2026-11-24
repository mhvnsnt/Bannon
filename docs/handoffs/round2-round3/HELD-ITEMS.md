# Held Items + Why — Land-Everything, Arcade Half (rounds 2 + 3)

**Written:** 2026-11-24 ~17:00 EST. Companion to `ROUND-3-INDEX.md`.
**Rule:** unclear status → list as held + why, NEVER push. Secrets NEVER land.
Nothing here is deleted from any computer until verified in its destination
AND Mars says so.

## Secrets — NEVER land (2 files)

| File | Why held |
|---|---|
| `mpersona-scaffold/.env` (2,507 B) | Holds the live GitHub PAT. Contents never opened. The ONLY live-secret file found in the entire hidden sweep (S1: the only other `.env*` files are `.env.example` templates). HOLD-SECRET. |
| `.mega-staging/mega-breezus.log` | Contains a mega.nz share URL with a `#`-key fragment. Coordinator decision (D3): a share URL with a key fragment is access-credential-equivalent — secrets never land. Described here by filename + reason only; the URL is never quoted anywhere in these docs. HOLD-SECRET (upgraded from S1's HOLD-OTHER). |

Also never landed (credential-adjacent / system): `~/.ssh`, all `.git` metadata
(30 non-Bannon `.git` dirs, ~914 MB), venvs (mpersona `.venv` 1.92 GB + qr/mega/
gdown venvs), `.hatch-browser` (583 MB browser-task snapshots/outputs, not work
product), chrome profiles ×4 (~170 MB), the TeraBox QR login image, `~/.dotnet-
extract`, tool binaries + extracted Debian packages.

## Paused programs — HOLD until resumed

| Item | Size | Why held |
|---|---|---|
| MPersona scaffold (real content ~420 files / 6.3 MiB) | 6.3 MiB (+ `.venv` 1.83 GB never land) | MPersona PAUSED (Mars). HOLD until MPersona resumes (D6). Its `.env.example` + `.gitignore` templates also stay held. |
| `concretedragon-itch/` | 372 MB | Concrete Dragon PAUSED. HOLD (D8). 3 concretedragon images held with it (S2 group I). |

## Dupes — already in the repo, LAND 0

| Item | Proof |
|---|---|
| **418 JPGs** (v2 headshots/portraits) | Round 2 SKIP per S1's proof (196 byte-identical to repo originals, 222 lower-quality re-encodes — repo holds better copies via #359's `.b64` chunks). Round 3 REVERSED the skip, then S2 proved it MOOT: all 418 are ALREADY in the repo as plain JPGs — 196 byte-identical to G4-landed `vpw2-renders/renders/*-head.jpg`, 222 byte-identical to G3-landed `koc2-renders/headshots\|portraits/*.jpg` (S1's proof re-verified exactly on current heads; b64-blob-sha encoder reproduces 196/196, 0 false pos/neg; 6/6 manifest-sha256 sample agrees). Switcher 418 ≡ v2 418/418; app-copy 418 ≡ v2 418/418; live-images 418 ≡ both. **DUPE 418/418, LAND 0.** Only the 24 features/v91 third-encode portraits (12 unique) landed (#538). |
| 8 pre-pin data files (roster + 7 wrestlers) | Field-diffed (`lane-creator/data8_diff.md`): local v2 has ZERO fields the repo lacks; repo is strictly newer (built 2026-11-21 vs local 2026-11-20, post-pin #433 re-fill, repo-only slots 292/293/294+). Landing them would REGRESS #433. |
| `preview-clips/app-copy/app/PREVIEW_CLIPS.md` | One of S3's 12 app-copy differs: repo strictly newer (`moveset-creator/app/PREVIEW_CLIPS.md` on arcade, blob `b147f7c6ae1a` vs local `d0d1e2540b`). The other 11 differs files match Bannon-main blobs (not in the inventory). |
| 10 in-repo preview-clips shots | F1: byte-identical to `docs/evidence/vm-sweep-2026-11-22-round2/preview-clips-harness/shots/` (re-verified 10/10 by blob SHA) — noted as dupes, not re-pushed. |
| `repo_styles.css` | Byte-identical to the repo's `moveset-creator/app/styles.css` (blob `9ce7bdfa9a…`) — nothing to land. |
| 67 hidden-sweep rows | Already in repo (31 `.sweep-staging` staging copies byte-identical to repo blobs; round-2 dotfiles via #507/#515). |

## Active-lane / handoff-owned — HOLD (owned by another lane's handoff)

| Item | Why held |
|---|---|
| **Retargeter renders** (`lane-retargeter/renders/`, 200 in S2's snapshot; 452 files by B2's handoff) | F4 HOLD. B2's follow-up handoff owns them. The dir was LIVE during the survey (grew 176→268, ~1 file/min). B2's handoff is explicit: renders are verification evidence ONLY, not for landing. **Do not land renders from this dir.** |
| 2 conversion FK screenshots | F5 HOLD. Lane A's handoff owns them. (Lane A's conversion handoff does not list them — they remain unlanded; the conversion lane's FK plots live in `lane-conversion/logs/fk-*.png`.) |
| `lane-conversion/` + `lane-retargeter/` workdirs (while active) | Both lanes were ACTIVE during the round-3 surveys (conversion `out/` grew 853→3,151 files / 2.85 GB during S3). Handoff-owned; do not plan separately. Now landed via #571/#573 (clips + manifests only — renders/logs/scripts excluded). |
| v11/v12 fight-move files | SUPERSEDED — never land. v13/v14 are the landed versions. |
| Pre-flip clips (`clips/retargeted-pre-flip/`, 3 old sunk clips) | Evidence only, preserved in the workdir. Not for landing. |
| `_retarget-log.json`, `verify/` reports, `logs/`, `code/` scripts (retargeter) | Working files. The manifest carries the summary; Bannon can pull `code/retarget_animit.py` from the workdir if the wiring lane wants it. |

## Decisions pending — HOLD

| Item | Size | Why held / who decides |
|---|---|---|
| **PPP** (`ppp-visuals/` + `ppp-verify-dl/`, 17 files) | — | PPP HOLD (D6). PPP decision pending — not a Bannon-side item. No destination until the PPP decision lands. |
| **Tekken** (browser-download Tekken 3 shot, 1 file) | — | Tekken HOLD (D5). No home decided. (The Universal Console evidence set in #539 DOES include a Tekken 3 title shot identified by eye — that one landed; this is a separate browser-download file.) |
| **94 GB FitGirl zeros** (wwe2k25-fitgirl fg-01+fg-02, 87.84 GiB, 28.9% of the Drive remote) | 94 GB on Drive | Mars's call. The `[FitGirl]` excludes never matched during the phase-1 copy, so 2K25 sparse files uploaded as 94 GB of zeros; the remote MANIFEST was wrong. NOT deleted — delete-or-keep is Mars's decision. |
| **12,561 post-transfer files** (14.36 GiB) | 14.36 GiB | Follow-up sync decision. All post-transfer lane work (by inode ctime; 0 before/during the copy window) — NOT copied to Drive. List staged at `lane-drive-complete/evidence/post-transfer-missing-12561.txt` (landed with these docs under `drive-evidence/`). |
| 14 stale Nov-22 handoff docs + INDEX (`arcade-handoffs-2026-11-22/docs/handoffs/01–13.md` + `INDEX.md`, 300,385 B) | 300 KB | Stale, never pushed. These FRESH docs supersede them — the old bytes do not land (coordinator rule; hunts-docs §5 staleness table). |
| 5 v12 proof shots | — | F3 SKIP — v11/v12 SUPERSEDED per program HANDOFF (authoritative). |
| 3 solid-black captures | 21,234 B | SKIP — byte-identical solid-black failed screenshots in `preview-clips/shots/` (7,078 B each, verified by pixel decode). |
| 62 files: `space_data/*/.previews/` + `avatars/.frames/`+`.thumbnails/` | — | D8 SKIP (S2's verdict over S1's LAND): generated/cache previews, regenerable from their sources (spaces definitions, avatar videos) — not irreplaceable work product. (S1 counted 57 `.previews` files; S2 counted 48 image + 9 other — the 9-file delta was to be reconciled by manifest row; if any of the 9 are non-generated config, flag back, do not silently land.) |

## NEVER land — superseded / forbidden

| Item | Why |
|---|---|
| **Corporate-branded arena textures** (`bannon-2k26-arena-textures/textured/`, 22 GLBs) | SUPERSEDED by the rebrand (#535). Carries Minute Maid, Snickers, Visual Concepts, WWE logos, and the WrestleMania plate. Mars's re-brand order (~22:31, 2026-11-23) explicitly forbids landing them. The 29 arena-textures renders are held with the set (re-brand hold). **NEVER land the `textured/` set.** |
| User's profile photo + personal user files (25 files) | Personal — never land. |
| `western-heart-sourcing-rule` local copies | Merged via WH #1768; local copies stale — do NOT push. |
| `urban-reign/wh/` stale clone snapshot (119 files) | 3 root docs would REGRESS WH main; `.git` never lands. |
| `steam-games-list` + `wrestling-game-coverage` local clones | Needed a PULL, not a push (local 2/6 behind origin, clean trees). Pulls DONE 2026-11-24 ~00:0x EST (steam-games-list → `3f5e272ed2`, wrestling-game-coverage → `c9ff241e03`, both fast-forward, 0 local commits). |

## Data loss — documented, not recoverable from the machine

| Item | What happened |
|---|---|
| **`vpw2-hidden25-renders/` work product** | LOST. Directories are empty; ROMs only. The renders are gone from the machine — nothing to land, nothing to recover locally. (The hidden-25 reference PHOTOS are a different set — 25 photos + `photos.json` landed in #539.) |
| Toukon ROMs on the VM (76 files, 1.07 GB incl. `tr1-fullen.chd` + `tr1-en-final-track1.bin`) | GONE from the VM (Bannon sweep laneB blobcheck: NOWHERE). Rebuild from western-heart `muse/toukon-english` is a Bannon-side decision. Live `games.json` still claims toukon is playable. |

## Bannon's half — flagged, NOT landed by this program

These are arcade-survey findings that belong to the Bannon side. Listed here
so they don't fall through the cracks; do NOT land them from the arcade side
(no double-landing).

| Item | Size / detail |
|---|---|
| Licensed Morpheme middleware mirror | 131 MB (125–131 MB by survey). Licensed middleware — private-repo-only. Bannon half. |
| `unreal-engine/` (UE5/Lyra lane workdir) | 41.6 GB. Bannon-side; engine source stays in `mhvnsnt/UnrealEngine`. `UnrealEngine/` (41G) is a clone of the mhvnsnt/UnrealEngine fork (UE 5.8.2, already in its own repo); `Bannon/` (156M) is the UE project git repo. NOT touched. |
| `bannon-*` workdirs (~150) | All Bannon-side work. Includes 31 workdirs modified since 11:00 EST Nov 23 (listed in S3, not inventoried). |
| 2k26-preextracted-hunt Bannon-side files | 197 files / 3.06 GB. |
| physics/evidence/ | 190–198.5 MB. Bannon half. |
| JSFB tables | ~76–78 MB. Bannon half. |
| showcase-match/ | ~275–284 MB + 38 MB (flag-blocked). Bannon half. |
| crowd/ (`bannon-repo`) | RESOLVED — 34 MB `.git` only. |
| hunt downloads/ (VM) | 1,111 files / ~8.0 GB (Bannon half; hunt-72 batch-d2 + zh downloads EMPTY). |
| joemashups-convert wave renders | 211 files / 136.3 MB (wave2/wave3b survey-only; wave3d-h never surveyed). |
| disk-cleanup-round2 VM-pulled Bannon evidence | 78 files / 37 MB. |
| texconv-arena/ + bannon-roster-proof/ (VM) | 1 file + 7 files / 1.34 MB. New VM dirs since S5, both Bannon half. |
| 533 UE hidden entries + 27 Bannon workdir dot entries (S1 D6) | 18.4 MB files + 2 UE `.git` dirs (~684 MB). Flagged to parent/Bannon sweep. |
| EmulatorJS delta (~123 files / ~51 MB) | NO-LAND — re-pullable upstream (live full v4.2.3, 281 files; repo 158-subset, 157/158 match live). |
| 7,520 dangling symlinks | No content; reproducible from the koc2-raw KC2FIRE archive. Skipped. |
| `.webm` 2.9 GB (VM) + test-root 2.2 GB | Bannon half. |
| DODI repack | NOT started (VM disk 100% full; expansion blocked on Oracle console sign-in). |
