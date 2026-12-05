# LANDING PLAN — Round-3 Survey S1: Hidden Files

**Lane:** read-only survey, 2026-11-23 ~23:12–23:55 EST. **Manifest:** `manifest.tsv` in this dir (264 rows + header).
**Scope:** dotfiles/dotdirs across `~/workspace`, hidden staging dirs, `.git`/`node_modules`/venv presence (never descended),
Bannon-`*` top-level dot entries only. **Secrets rule honored:** `.env` contents never opened; `~/.ssh` never listed;
`.git` contents never inventoried.

## Verdict totals

| Verdict | Rows | Bytes | Meaning |
|---|---:|---:|---|
| LAND | 149 | 8,817,919 (~8.4 MiB) | per-file rows; new work product, proposed dests on `muse/wrestling-arcade` |
| LANDED | 67 | 481,245 | already in a repo — verified, do NOT re-push |
| HOLD-SECRET | 1 | 2,507 | `.env` — live secrets, never land |
| HOLD-OTHER | 12 | 951,596,010 (~907 MiB) | Bannon half (UE + Bannon workdirs), MPersona-held, 1 MEGA-key log, 30 `.git` dirs |
| SKIP | 35 | 3,177,024,730 (~2.96 GiB) | regenerable tool state / caches / round-2-decided skips / empty dirs |
| **Total inventoried** | **264** | | |

**Coverage check:** the raw hidden-entry find returned exactly 725 entries (175 dirs, 549 files, 1 symlink);
every one is accounted for in the manifest (reconciled entry-by-entry — see §7). Plus 38 meta dirs
(`.git`/`node_modules`/venv, presence only) and the contents of hidden staging dirs inventoried separately
(`.sweep-staging` 58 files, `.mega-staging` 4, `.harness` 45, `.previews` 57, avatar hidden 14, voices 3).

**Rate used by this lane:** ~20 API calls (3× `/rate_limit` + 17 content-listing fetches). Rate at lane end:
4,906 remaining (fresh window, reset 1795497913). All fetched listings cached under `survey/round3/_trees/`
(16 files from this lane; 2 more there are a sibling lane's).

## 1. LAND groups (149 files, ~8.4 MiB)

### H1 — Sweep staging + MEGA evidence (30 files, ~385 KB) → 1 PR, base `muse/wrestling-arcade`
| Subgroup | Files | Bytes | Dest (Bannon, arcade) |
|---|---:|---:|---|
| `.sweep-staging/compare/` — remote WORKLOGs (koc2/toukon/vpw2) + rebuild script | 4 | 90,963 | `docs/sweep-staging/compare/` |
| `.sweep-staging/` driver tooling (driver.py, stage.py, verify.py, push_*.py, fetch_remote.py, watchdog.sh, driver-state.json) | 8 | 27,264 | `docs/sweep-staging/` |
| `.sweep-staging/` delete-manifests + verify records (godwithin + moveset-fill) | 7 | 191,653 | `docs/sweep-staging/` |
| `.sweep-staging/` snapshot-sync state (`*.muse-github-snapshot-sync.json` + `*.paths`, 4 syncs) | 8 | 27,992 | `docs/sweep-staging/` |
| `.mega-staging/` (dl_mega_file.py + 2 logs) | 3 | 47,353 | `docs/sweep-staging/mega-staging/` |

- `docs/sweep-staging/` verified ABSENT on arcade — pure addition, no collisions.
- Secret-screened: JSON key-names only, no secret-like keys (the one `token` match is `dojo_tokens`,
  a KoC2 game-data field in an already-landed file). `mega-breezus.log` is the ONLY hold from this group (§4).
- Suggested branch: `muse/land-hidden-sweep-r3`. Coordinator merges (arcade base).

### H2 — Spaces + Muse-system assets (119 files, ~8.0 MiB) → 1 PR, base `muse/wrestling-arcade`
| Subgroup | Files | Bytes | Dest (Bannon, arcade — mirrored layout) |
|---|---:|---:|---|
| `ts-spaces/*/.harness/` — build/audit JSONs (5 per space × 9 spaces) | 45 | ~10 KB | `ts-spaces/<name>/.harness/` |
| `space_data/*/.previews/` — preview-card sets (12 sets + 9 current.json) | 57 | ~5.16 MB | `space_data/<name>/.previews/` |
| `avatars/.frames/` + `.thumbnails/` — avatar frames/thumbs (Mars's chosen avatar) | 14 | ~2.76 MB | `avatars/.frames/`, `avatars/.thumbnails/` |
| `voices/.voice_*` — voice pick history + greeting/preview-line configs | 3 | 1,412 | `voices/` |

- Suggested branch: `muse/land-hidden-spaces-r3`. Coordinator merges (arcade base).
- **Repo home is a coordinator decision (D1/D2 below):** the spaces' non-hidden content is the remainder
  lane's call — if it picks a different repo/home for the spaces, the harness + previews rows follow it
  (dests change, verdicts don't). Avatars/voices are Muse-system assets; if the coordinator doesn't want
  them in the Bannon repo, H2 drops to 102 files and they go HOLD-OTHER.
- Excluded from H2 (not landable): 9 `probe-ui/sock` Unix sockets inside `.harness/` (SKIP row).

### API-call estimate for the LAND set
- 149 blob POSTs + ~4 batches × (tree + commit + ref) ≈ 12 + 2 PR creates + verify (~6 subtree fetches) ≈ **~170 calls total**
  (1 PR ≈ 165, 2 PRs ≈ 175). Fits easily in one window. Batch ≤ ~3 MB escaped per push as usual;
  the previews images are the largest single blobs (space-source.png up to ~500 KB each — no 100 MB risk).

## 2. LANDED — already in a repo (67 rows, do not re-push)

| Group | Entries | Where | How verified |
|---|---|---|---|
| `.sweep-staging` staging copies (koc2-m3 9, toukon-stage 16, creator-v8 6) | 31 | WH main `teardown/...` + arcade `moveset-creator/` | **This lane: git blob SHA identical for all 31** (sweep_compare.json) |
| godwithin-we-devilwithin dotfiles + 2 `.cargo` dirs | 8 | Bannon web-upgrade `docs/godwithin-sources/we-devilwithin/` | Round-2 manifest `land` + Bannon #515 (merged) + spot-check 3/3 present on web-upgrade |
| pac-toolchain dotfiles | 6 | Bannon web-upgrade `tools/pac-toolchain/` | Round-2 manifest `land` + #515 + spot-check 4/4 (ooz) present |
| grok-declined-items dotfiles | 11 | Bannon web-upgrade `docs/grok-declined-items/` | Round-2 manifest `land` + #507 (merged) + spot-check present |
| expanded-moves-pull dotfiles | 4 | Bannon web-upgrade `docs/expanded-moves-pull/` | Round-2 manifest `land` + #507 + spot-check 3/3 present |
| no-mercy fresh-clone `.github` dir + `.gitignore` + `.gitleaks.toml` | 3 | WH main | Round-2 manifest: 2 landed in WH #1854, rest `same` |
| preview-clips `wh/.gitignore` + `.gitleaks.toml` | 2 | WH main | **This lane: sha256 byte-identical to the WH-main files** |
| western-heart-sourcing-rule dotfiles | 2 | WH main | Round-2 manifest: `same` |

Note: the #507/#515 content sits on `muse/web-upgrade`, not main yet — it reaches main with the Bannon
sweep's final web-upgrade→main merge. Spot-checks in this lane targeted web-upgrade (a first attempt
against main 404'd, which is how the branch state was confirmed — not a gap).

## 3. HOLD-SECRET (1)

- `mpersona-scaffold/.env` (2,507 B) — contains live secrets including the GitHub PAT the landing tooling
  reads (known from `gh_check.py`, NOT from opening the file). Never land, never read, never copy.

## 4. HOLD-OTHER (12 rows, ~907 MiB)

| Item | Size | Why held |
|---|---|---|
| `unreal-engine/**` hidden files (480) + dirs (53) | 18.4 MB files | **Bannon half.** Upstream UE + third-party config; `unreal-engine/` is Bannon-side per HANDOFF. Their sweep owns it. Per-name breakdown in §6. |
| `bannon-*/` top-level dot entries (27) | ~small | **Bannon half.** 9 `.git` checkouts, 15 wave3d/e/f checkout dotfiles (incl. `.env.example` templates + `.sync_hash_*` markers), 3 temp entries. Flag to the Bannon sweep; not landed here. |
| 30 `.git` dirs (non-Bannon) | ~914 MB | Repo metadata — NEVER LAND (contents not inventoried). Groups: UE checkouts 684 MB, WH clones 183 MB (wh-size-probe, fresh-clone, wh, sourcing-rule), pulled upstream trees 21 dirs, misc 3. |
| `mpersona-scaffold/.env.example` + `.gitignore` | 13,438 B | MPersona scaffold HOLD (program paused) — land with the scaffold when resumed. Templates contain no live secrets. |
| `.mega-staging/mega-breezus.log` | 196 B | Contains 1 mega.nz share URL **with a `#`-key fragment** (counted only, URL not printed). Coordinator decides (D3). |

## 5. SKIP (35 rows, ~2.96 GiB)

| Group | Size | Reason |
|---|---|---|
| `mpersona-scaffold/.venv` | 1.92 GB | Python venv; reinstallable |
| `.hatch-browser` | 583 MB | Browser-task runtime state: `snapshots/` 581 MB (4,650 jpg/json/png across `browser-task:*` dirs), `outputs/` 249 KB (3 page PDFs), 17 ga-child-tool JPGs; tool state, regenerable |
| `.qrvenv` / `.mega-venv` / `.gdown-venv` | 280 / 26 / 21 MB | Python venvs; reinstallable |
| `.dotnet-extract` | 71 MB | Extracted dotnet 8.0.34 runtime; re-extractable |
| Chrome profiles ×4 (creator-features ×2, creator-v2, preview-clips) | ~170 MB | Chromium profile state (cache/cookies/storage); regenerable |
| `gltftools/node_modules` + `.pw-tmp` (+ its node_modules) | 37 + 12 MB | npm tool state; reinstallable |
| `.bin` / `.tools` / `.tools-bin` / `.local` | 18 + 10 + 7 + 5 MB | Tool binaries + extracted Debian pkgs (rar/unrar, gitleaks, 7zip, innoextract); re-downloadable / apt-reinstallable |
| `.tmp-pw` | 5 MB | Chromium temp profiles; temp state |
| `.blender-libs` | 442 KB | Local libEGL copy (Blender reboot workaround); system-lib copy |
| UE + Blender bundled `venv` stubs (5) | ~0.75 MB | Tool-install state |
| `.space-build*` (space-versions 12 + ts-spaces 9) | 5.9 + 3.8 MB, 111 files | Regenerable build outputs (built index.html + manifest.json; Cloudflare deploy-manifests screened — no secrets) |
| `koc2-vpw2-moveside` 14 dotfiles | ~31 KB | Round-2 decision stands: skip-upstream (whole aki/github tree skipped; the grok copies DID land in #507) |
| `.chrome.log` + `.chrome8.log` | 14 KB | Round-2 creator manifest SKIP (run logs) |
| `.DirIcon`, `.npmignore`, arcade build artifacts (2), Blender install files (2) | ~1 KB | Round-2 skip-junk / upstream EmulatorJS (NO-LAND) / build + install artifacts |
| `custom-skills/*/.write-lock` (5) | 0 B | 0-byte runtime lock files |
| Empty hidden dirs (5) + `.pytest_cache` + 9 `sock` sockets | 37 B | Nothing to land / cache / non-files |

## 6. Unreal Engine hidden-entry breakdown (for the Bannon sweep)

480 hidden files (18,436,888 B) + 53 hidden dirs. By name (files): `.gitignore` 202, `.editorconfig` 40,
`.clang-format` 38, `.p4ignore.txt` 27, `.version` 22, `.gitattributes` 19, `.travis.yml` 15, `.gitmodules` 13,
`.ubtignore` 11, `.appveyor.yml` 8, `.appveyor-clean-cache.txt` 7, `.toolsetversion` 6, `.gitlab-ci.yml` 5,
`.clang-tidy` 5, `.dockerignore` 4, `.metadata` 3, `.mailmap` 3, `.bazelversion` 3, `.bazelrc` 3,
`.readthedocs.yml` 2, `.pylintrc` 2, `.project` 2, `.git-blame-ignore-revs` 2, `.cproject` 2, `.codecov.yml` 2,
+ 41 singletons (incl. `.env.example`, `.sync_hash_BANNON`, `.sync_hash_CODEDUMMY`, `.donotdelete`).
Dirs: `.github` 23, `.vscode` 7, `.calcite` 6, `.deps` 4, `.gitlab` 3, `.devcontainer` 3, `.idea` 2,
`.tipi`/`.settings`/`.config`/`.ci`/`.azure-pipelines` 1 each. No `.git` at `unreal-engine/` top level;
the checkouts are `unreal-engine/UnrealEngine/.git` (618 MB) and `unreal-engine/Bannon/.git` (66 MB).

## 7. Reconciliation (raw find → manifest)

Raw find: 725 entries. UE 533 + top-level dotdirs 17 + godwithin 8 + pac 6 + grok 11 + expanded 4 +
koc2-vpw2 14 + fresh-clone 3 + wh 2 + sourcing-rule 2 + chrome logs 2 + `.DirIcon` 1 + `.npmignore` 1 +
arcade 2 + blender 2 + write-locks 5 + chrome profiles 4 + `.harness` dirs 9 + `.previews`+`.tmp` dirs 18 +
`.space-build*` dirs 63 + avatars dirs 3 + voices 5 + mpersona 6 + `.proposals` 1 + venv-nested 3 = **725. ✓**
Meta dirs (38: 30 `.git`, 2 `node_modules`, 1 `.venv`, 5 `venv`) were pruned from the raw find and are
covered by their own rows. Hidden-dir contents inventoried separately: `.sweep-staging` 58, `.mega-staging` 4,
`.harness` 45, `.previews` 57, avatar hidden 14, voices 3.

## 8. Decisions needed from the coordinator

- **D1 — Spaces repo home.** Default: Bannon `muse/wrestling-arcade`, mirrored `ts-spaces/` + `space_data/`
  layout (H2). If the remainder lane puts the spaces elsewhere (e.g. money-machine-hq), the 102 harness +
  previews rows follow — verdicts unchanged, dests change. Coordinate before the H2 lane runs.
- **D2 — Avatars + voices home.** Default: Bannon arcade, mirrored `avatars/` + `voices/`. These are
  Muse-system assets (Mars's avatar frames, his voice picks), not game content. If the coordinator doesn't
  want them in the Bannon repo, they go HOLD-OTHER and H2 drops to 102 files.
- **D3 — `mega-breezus.log`.** Holds 1 mega.nz share URL with a key fragment. Land in the private repo
  (it's a public share link, not a credential) or keep held? Default: keep held.
- **D4 — MPersona `.env.example` + `.gitignore`.** Confirm they stay held until MPersona resumes (default: yes).
- **D5 — Round-2 skips under the round-3 "everything" order.** `koc2-vpw2` 14 upstream dotfiles + 2 chrome
  logs were deliberately SKIPped in round 2. Flipping them costs 16 files / ~45 KB. Default: decisions stand.
- **D6 — Bannon-half flag.** 533 UE entries + 27 Bannon workdir entries + the 2 UE `.git` dirs belong to the
  Bannon sweep — pass this plan's §4/§6 to the parent for flagging (no double-landing).

## 9. Surprises / notes

- **`.sweep-staging` is mostly already landed.** All 31 staging copies of teardown/creator content are
  byte-identical to repo blobs — the staging dir was the push source, not new content. Only its 27
  tooling/log/manifest/state files are new (H1).
- **Only ONE live-secret file in the entire hidden sweep:** `mpersona-scaffold/.env`. No keys, tokens,
  PATs, or credentials anywhere else (the only other `.env*` files are `.env.example` templates).
- **The biggest hidden bytes are venvs and browser state, not work:** `.venv` 1.92 GB, `.hatch-browser`
  583 MB, `.qrvenv` 280 MB, chrome profiles 170 MB — all SKIP.
- **`.hatch-browser/snapshots/` (581 MB)** is browser-task screenshots + page JSON, not user work product.
- **No hidden files at all** in the landing workdir itself (`landing-round2-2026-11-23/`), and
  `~/.sweep-staging` does not exist at home level (the task's example was the workspace one).
- The `voices/` dir contains ONLY dotfiles (3 JSONs + 2 empty dirs) — the whole dir is hidden state.

## 10. Workdir files (this lane)

- `manifest.tsv` — 264 rows (this plan's source of truth)
- `LANDING-PLAN.md` — this file
- `hidden_all_raw.txt` — raw find output (725 entries, with type + size + path)
- `meta_dirs.txt` — 38 `.git`/`node_modules`/venv dirs (presence only)
- `sweep_compare.json` — 31 blob-SHA comparisons (all SAME)
- `sweep_compare.py`, `spot_check.py`, `build_manifest.py`, `find_hidden.sh`, `find_meta.sh` — lane tooling
- `totals.json` — verdict totals
- `survey/round3/_trees/` — 16 cached repo dir listings from this lane (reusable by sibling lanes)
