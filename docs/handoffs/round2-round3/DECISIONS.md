# Decisions — Land-Everything, Arcade Half (rounds 2 + 3)

**Written:** 2026-11-24 ~17:00 EST. Companion to `ROUND-3-INDEX.md`.
**Standing rule:** do not re-litigate these. If a decision looks wrong, flag it
to the coordinator/parent with evidence — do not silently re-decide it.

## ⚠️ Numbering warning — the D-series collide

Four different decision series all use D-numbers. They are NOT one series:

| Series | Source | Range |
|---|---|---|
| S4 hunts-docs decisions | Round-2 survey S4 (`survey/hunts-docs/`) | D1–D5, D6, D8, D9, D10 |
| S1 hidden-plan decisions | Round-3 survey S1, plan §8 (`survey/round3/hidden/`) | D1–D6 |
| S2 images decisions | Round-3 survey S2 (`survey/round3/images/`) | D1–D7 |
| Inventory decisions | Round-3 inventory reconciliation, plan §9 (`survey/round3/inventory/`) | D1–D5 |
| Coordinator rulings | The landing coordinator (this program) | D1/D2/D3/D8 + F1–F5 (see §1) |

When a note says "D2", check WHICH series. The two most-confused pairs:
inventory-D2 (PC-1's 34 byte-dupes → land anyway) vs S1-D2 (avatars/voices
home) vs S2-D2 (v12 shots → SKIP); inventory-D5 (#1814 → resolved, no action)
vs S4-D5 (grok-declined → land as-is) vs S2-D5 (Tekken → HOLD).

## 1. Coordinator rulings (round 3 — authoritative)

### Spaces + hidden files

- **D1/D2 — spaces repo home:** Bannon `muse/wrestling-arcade`, mirrored layout
  (`ts-spaces/<name>/`, `space-versions/<name>/`, `voices/` at repo root).
  Confirms S1's default; S3's remainder survey independently reached the same
  verdict. Rationale: no separate spaces repo exists; money-machine-hq is
  paused; the 9 spaces span MPersona/Forge3D/Oracle/Bannon topics; arcade is
  the web-content branch; the 45 `.harness` JSONs are meaningless unless
  adjacent to the spaces they describe. H2 unblocked by this ruling. Voices
  (3 files, 1,412 B) LAND with H2 at `voices/` — no secrets (ids + hashes
  only), records Mars's voice picks.
- **D3 — `mega-breezus.log`:** HOLD-SECRET (upgraded from S1's HOLD-OTHER). A
  mega.nz share URL with a `#`-key fragment is access-credential-equivalent;
  secrets never land. Listed in `HELD-ITEMS.md` by filename + reason only.
- **D8 — S1 LAND vs S2 SKIP on 62 files** (`space_data/*/.previews/` +
  `avatars/.frames/`+`.thumbnails/`): **SKIP** (S2's verdict). Generated/cache
  previews, regenerable from their sources (spaces definitions, avatar videos)
  — not irreplaceable work product. H2 therefore drops to `.harness` JSONs
  (45) + voices (3) = 48 files LAND. The 9-file `.previews` count delta
  (S1: 57; S2: 48 image + 9 other) was to be reconciled by manifest row — if
  any of the 9 are non-generated config, flag back, do not silently land.

### Images flags F1–F5 (S2 vs S3 reconciliation, row-by-row)

- **F1 — SKIP-dupe:** 10 in-repo preview-clips shots S2 would have re-landed
  at `moveset-creator/shots/preview-clips/` (second copy). Byte-identical =
  note dupe, skip re-push.
- **F2 — WH:** the 9 Urban Reign shots land with PC-3 on western-heart (with
  the lane's work product, one place only) — NOT in the arcade shots dir.
- **F3 — SKIP:** 5 v12 proof shots S2 would land; v11/v12 SUPERSEDED per
  program HANDOFF (authoritative).
- **F4 — HOLD:** 200 retargeter renders — B2's follow-up handoff owns them.
  (B2's handoff later confirmed: renders are verification evidence only, NOT
  for landing. The hold stands permanently for that dir.)
- **F5 — HOLD:** 2 conversion FK screenshots — Lane A's handoff owns them.

### Other round-3 rulings

- **PC-1 → GitHub (western-heart)** per kit README + WH multi-GB precedent
  (not Drive — 4.12 GB is round 3's biggest group, and WH already holds
  multi-GB sets).
- **PC-2D/PC-3D intermediates → Drive + manifest** (regenerable Blender
  exports; manifests land with PC-2/PC-3).
- **aki-n64 dest `teardown/aki-n64/`** confirmed (no existing home).
- **Fight-move top-level docs land as snapshot now** (refresh at completion —
  the final version lands when the program completes).
- **S2 D1:** live-images `*-raw/` NOT landed (DUPE — all 418 already in repo
  as plain JPGs).
- **D4:** G5 renders stay Drive (regenerable; `koc2_mdl_parse.py` verified in
  repo at `docs/evidence/nakamura-sbs/work/koc2-model/`, so the claim holds).
- **D5:** Tekken browser download HOLD. **D6:** PPP HOLD. **D7:** Bannon-half
  flags (wave3 renders 211 + disk-cleanup VM pulls 78) → parent for Bannon
  sweep.
- **Clone pulls:** steam-games-list + wrestling-game-coverage needed a PULL
  not a push (local 2/6 behind origin, clean trees). DONE 2026-11-24 ~00:0x
  EST (fast-forward, 0 local commits; GIT_ASKPASS from .env, script deleted
  after use).
- **Drive resume:** STOP re-attempting on the shared rclone OAuth client
  (two attempts 13+ hrs apart both stopped on the same per-minute quota;
  attempt 2 proved even a passing gate flips within minutes). The
  dedicated-OAuth-client mitigation (own project quota, needs Mars's sign-in)
  is now the realistic path, not a fallback. See `DRIVE-STATE.md`.
- **#544 port:** NOT ported to web-upgrade — the parent named only #538 +
  #541 for ports. Flagged as an open question (see `OPEN-QUESTIONS.md`).
- **S3 Branch A redirect:** base `muse/web-upgrade`, not main (web-upgrade
  holds the fullest `assets/moves/`; a 3,700-file direct-to-main PR would
  collide with sweep-5's main sequencing).
- **Preview-clips base override:** kit `run.sh` hardcodes `muse/web-upgrade`
  — overridden to `muse/wrestling-arcade` (arcade deploy content; coordinator
  merges directly; keeps the 4,831-file PR off sweep-5 sequencing). The kit
  itself was NOT modified (its batch-13 `$PRFLAGS` quoting bug is fixed only
  in the lane's copy).
- **14 stale handoff docs NOT landed as-is** — this phase writes FRESH docs
  (update, don't duplicate).
- **418 JPGs:** round-2 SKIP → round-3 reversal → S2 proved MOOT (DUPE
  418/418, LAND 0). See `HELD-ITEMS.md`.
- **#166:** NOT merged unilaterally — decision item for parent (still open;
  merge-last plan scoped, awaiting parent go-ahead). See `OPEN-QUESTIONS.md`.

## 2. S1 hidden-plan decisions (plan §8) — resolutions

| # | Question | Resolution |
|---|---|---|
| D1 | Spaces repo home | Arcade-mirrored (coordinator D1/D2, §1). |
| D2 | Avatars/voices home (Muse-system assets) | Voices LAND with H2 at `voices/`; avatars frames/thumbs SKIP per D8 (§1). |
| D3 | mega-breezus.log key URL | HOLD-SECRET (coordinator D3, §1). |
| D4 | MPersona templates (`.env.example` + `.gitignore`) | Stay HELD (scaffold paused). |
| D5 | Round-2 skips stand under the round-3 "everything" order? | YES — round-2 skips stand (koc2-vpw2 14 upstream dotfiles, 2 chrome logs, `.DirIcon`, `.npmignore`, etc.). |
| D6 | Bannon-half items (§4/§6: 533 UE hidden entries + 27 Bannon dot entries) | Flagged to the parent for the Bannon sweep. |

## 3. S2 images decisions — resolutions

| # | Question | Resolution |
|---|---|---|
| D1 | Live-images `*-raw/` dest | NOT landed (DUPE — S2's headline finding). |
| D2 | v12 shots (4 unique, superseded-version evidence) | F3 SKIP. |
| D3 | Urban Reign shots home | F2 WH with PC-3. |
| D4 | G5 renders (764 PNGs / 199 MB) | Stay Drive (regenerable). |
| D5 | Tekken 3 browser-download shot home | HOLD (no home). |
| D6 | PPP destination | HOLD (PPP decision pending). |
| D7 | Bannon-half flags (wave3 renders 211 + disk-cleanup VM pulls 78) | → parent for Bannon sweep. |
| D8 | S1 LAND vs S2 SKIP on 62 files | Coordinator D8: SKIP (§1). |

## 4. S4 hunts-docs decisions (round 2)

| # | Decision |
|---|---|
| D1 | Skip 8 media-generation `.json` sidecars (3 hall-nash + 5 more). |
| D2 | MOOT — #479 merged (verified: state closed, merged_at 2026-11-23T16:17:50Z). |
| D3 | `research_notes/` → Bannon docs now. |
| D4 | GPL-3.0 code lands as-is (private repo, LICENSE + PROVENANCE intact). Applies to expanded-moves-pull (#507). |
| D5 | Grok-declined items land as-is (#507). |
| D6 | MPersona HOLD until MPersona resumes (Mars). |
| D8 | concretedragon-itch HOLD (paused). |
| D9 | Snapshot-sync JSONs → `docs/landing-records/` (coordinate the koc2 one with S3). |
| D10 | `repo_styles.css` verify-first (verified byte-identical to repo — nothing landed). |

Also S4: `western-heart-sourcing-rule` — NOTHING to land (merged via WH #1768;
local copies stale — do NOT push). Conversion waves: nothing arcade-side to
land.

## 5. Inventory reconciliation decisions (plan §9) — coordinator rulings

| # | Question | Ruling |
|---|---|---|
| **D1** | PS2-REC dest | **APPROVED:** `docs/handoffs/ps2-player-push/` on `muse/wrestling-arcade` (push-record-359 precedent). Landed as #556 (MERGED → `ba29a16a30`). |
| **D2** | PC-1's 34 byte-dupes (vpw2 clips == pins/ copies already on arcade via #544) | **Land anyway** at the canonical WH dest (master bank complete at its home; s01 already pushed, dropping now saves nothing). No action — L3 continued. |
| **D3** | PC-2 spawn timing | Spawns after PC-1 (per-group lists ready at `survey/round3/inventory/groups/`). Done — #1858 merged. |
| **D4** | Drive resume (U6/U7 + the rest) | Already with coordinator/parent (shared rclone quota; dedicated OAuth client needs Mars's sign-in). See `DRIVE-STATE.md`. |
| **D5** | #1814 (koc2-raw) merge — the lane read the 16,665 v11_mvs `.bin` files as living ONLY on "open PR #1814" | **RESOLVED — NO ACTION.** The lane's reading was WRONG. Verified by coordinator: WH #1814 is CLOSED + MERGED (2026-11-23T17:08:18Z, merge commit `46794ba994`); compare main...`muse/koc2-raw` shows ahead_by=0, 0 files differing — the branch is fully contained in main, so all 16,665 `.bin` files ARE on WH main. The lane's manifest labels those rows "koc2-raw only" (first-match branch ordering) — a labeling correction, not a landing gap. Corrected in the log; no re-plan needed. |

## 6. Standing program rules (do not re-decide)

### Deconfliction — one file lands in exactly one PR

Applied throughout round 3: images arcade PR = 70 files (proof shots 43 +
preview-clips shots 15 + portraits 12); images web-upgrade PR = 35 (console 9
+ hidden-25 26); PC-4 = 380 (395 − 15 shots via images PR); FM-1+MS-1 = S3's
82 minus any S2-LAND file (lane joins manifests). `koc2_mdl_parse.py` NOT
duplicated (lives on #491's branch). The 4022 pair bytes in #573 must match
#529's branch blobs (pre-verified byte-identical).

### Merge rules

- `muse/wrestling-arcade` PRs: merge after verify (coordinator merges).
- Main-base docs/evidence PRs: merge.
- `muse/web-upgrade` PRs: open, verify, HAND to the Bannon merge
  coordinator/sweep — NEVER self-merge.
- Western-heart main PRs: coordinator merges after verify + instruction-gate
  pass.
- Never merge a DRAFT or SKIP/HOLD PR. #382 DRAFT — do not merge. #198
  standing SKIP.

### The coverage rule for merges

A PR merges when: open + mergeable + not a draft + its failing checks are a
subset of the base head's pre-existing failures. **When the base head has thin
coverage, compare against the LAST FULLY-CHECKED commit on the branch** —
merge commits don't get the full suite (e.g. base head `177078e1b8` had only 1
run recorded; the last fully-checked commit `695868bd7f` had 11 runs, 9
failing incl. all 6 of #520's). Pre-existing repo-wide CI breakage (Build
Node.js Backend, Verify Unreal Module Wiring, gate, guard, instruction-gate,
integrity) is NOT the PR's fault — confirmed against main head `74d6a41cab`
(21 runs, 19 failing incl. the same checks). Reference commit for the
failing set: `695868bd7f` (9 failing).

### Instruction-gate body fix (western-heart PRs — proven 4×: #1814, #1854, #1855, #1857, #1858)

WH main branch protection requires instruction-gate (enforce_admins=true).
It fails when the PR BODY lacks the 6 sections: Owner instruction (verbatim
quote) / Method the owner specified / Method actually used / Deviations /
Proof / Self-check (ticked `- [x]`). Specified MUST equal used (normalized)
or deviations need approval links. **Proof must list ONLY API-resolvable
items** (full commit SHAs + PR URL in backticks) — directory paths fail in
CI's sparse checkout (only `.github` fetched; `git cat-file -e HEAD:<dir>`
fails) and aren't in the truncated changed-files list; one unresolvable proof
path fails the whole gate. Workflow triggers on `edited`, so a body PATCH
re-runs the gate. **Simulate locally first** with the repo's
`.github/scripts/instruction_gate.py` before PATCHing (see
`lane-games/pr-body-b-gate.md` + `lane-games/instruction_gate.py`;
`lane-pc1/gate_sim.py`, `lane-pc2/gate_sim.py`, `lane-pc3/gate_sim.py`).
Caveats: `pr_check.py` lists ALL runs incl. stale failures — the LATEST run
per name governs (a CANCELLED `opened` run superseded by the `edited` run
reads as "failing" in the tool; the direct check-runs query by `started_at`
governs). For #1814 the gate also needed the empty-commit re-trigger
(`95bce452`, same tree) before the body fix was diagnosed.

### Drive destinations (approved)

| Job | Destination |
|---|---|
| U1 pwm-free | `Bannon/pwm-free/` |
| U2 gallery-anim | `Bannon/gallery-anim-drive/` |
| U3 KoC2 renders | `Bannon/creator-koc2-renders-drive/` |
| U4 games | `Bannon/games-drive/` |
| U5 VM roms | `Bannon/arcade-roms/` |
| U6 aki-n64 intermediates | `Bannon/aki-n64-intermediates/` |
| U7 urban-reign intermediates | `Bannon/urban-reign-intermediates/` |

Route: VM streaming via `/dev/shm` slices with the VM's rclone token — no
new auth, no credential handling. The Drive connector on the Muse VM is
Mars's personal/music account, NOT the 5TB account — all 5TB access is via
the VM's rclone token.

### Rate + push mechanics

- **Data API only** (`~/workspace/disk-clear/api_push.py` + PAT; token from
  `~/workspace/mpersona-scaffold/.env`, never printed/copied). Never the MCP
  connector for writes; no approval cards.
- **Pushes SEQUENTIAL.** Check `/rate_limit` DIRECTLY before big runs and on
  any 403 — headers lie (off by up to 2,450) and the direct counter itself
  lags consumption (keep a margin). Under burst load the POST-path
  `X-RateLimit-Remaining` tracks blob uploads 1:1 and is the binding gauge
  (`/rate_limit` lags by ~1,000–3,000 calls; its reset missed the real refill
  by 25 min). **700-call floor** (500 task floor + ~200 direct-counter lag /
  sweep margin). Batch ≤ ~3 MB escaped (snapshot-push transport); `api_push`
  per-blob POSTs are NOT subject to it (proven by the 29.5 MB canary).
- **Exec sessions SIGTERM at ~5 min** — resumable runs only, `--blob-state` +
  `--resume`. A timed-out/failed call SOMETIMES RAN ANYWAY — verify state on
  origin before any retry (proven: #1814's merge 502'd but merged; #1857/#1858/
  #571 PR-create 502s but the PRs existed; b-05 tree 422 where the subtree
  existed seconds later).
- **Verify every file on origin by blob SHA.** PR files endpoint caps at
  3,000 files; compare API caps at 300 (and does NOT paginate reliably for
  #491 — page 2 came back empty). For big PRs verify via branch destination
  subtrees (see `lane-games/verify_tree.py`, `lane-clips/verify_clips.py`,
  `lane-pc1/verify_branch.py`). Never trust a truncated recursive tree.
  Recursive fetches can 500 on very large trees (21.9k entries) — fetch per
  subgroup with 5xx retries.
- **New branches only**; no force-push/rebase/deletions; no touching other
  agents' branches. Re-check base heads at push time (all heads move
  constantly). Re-run blob comparison before pushing. Check PR state
  (open/closed/merged), not just branch head.
- **A 429 / rate-limit 403 is a HARD STOP** for that provider in this
  attempt: no retry, no sleep-and-retry, no alternate endpoint, no subagent
  re-run. Report partial progress and queue the resume for a later attempt.
- **Files too big for GitHub** (100 MB/file; multi-GB sets) → 5TB Google
  Drive + manifests/indexes in the repo.
- **NEVER delete from any computer** until verified in its destination AND
  Mars says so.
- **SECRETS NEVER LAND:** no `.env`, no keys/tokens/PATs, no `~/.ssh`, no
  credentials, no `.git` metadata. A share URL with a key fragment counts as
  access-credential-equivalent.

### Mars's standing rules (verbatim intent)

- Licensing NEVER blocks a pull (decode/decrypt authorized for the game pulls,
  2026-11-19; licensing never blocks a pull, 2026-11-21).
- Pre-made parts first: search GitHub + community before building from
  scratch; never claim "first ever" without a GitHub check.
- Procedural models sit at the very back as a legacy option, never shown
  first; real models are always the default.
- Real 3D clothing meshes only — never flat images pasted on as clothing.
- No fake WWE/2K branding — Bannon arenas carry Bannon show branding.
- MPersona / money-machine-hq / ConcreteDragon PAUSED.
