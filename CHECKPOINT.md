# CHECKPOINT — Bannon

**Last updated: 2026-11-22 (America/New_York).**
**Repo:** `mhvnsnt/Bannon` (PRIVATE), default branch `main`, main tip `eb352e4` (PR #357, merged 2026-11-22 16:45 UTC) at last re-check. Main = `muse/web-upgrade` at the same head.

**Purpose of this file:** the save point. Read this first alongside `HANDOFF.md`, then resume from the stated next step — never restart, never re-derive finished work. Update this file in the same PR whenever the state changes (add, don't delete).

## Current checkpoint — 2026-11-22: WWE 2K26 to 100% handoff landed

- **What:** `docs/HANDOFF_2K26_100_PERCENT.md` — the single consolidated handoff for the 100% WWE 2K26 pull-in (100% content, 100% structure, 100% files and code, starting Create-A-Show / Universe / Island, then everything else). Branch `muse/2k26-100-percent-handoff` → PR vs `muse/web-upgrade`.
- **Re-scored baseline (2026-11-22 ~13:45 ET):** content ~10%, structure 12/28 ≈ 43%, files mapped 38.5% / extracted ≤1.8% / decoded ≤0.2%, code 0/28 systems at score 2, appended/live 0%. Live footholds: ring kit (PR #351) + chop clip 4662 (PR #353). 7 show/mode PRs merged (#169/#170/#174/#178/#186/#188/#196) but bricks only under `tools/` — **not** appended to `BANNON_v150.html`. The append (Batch A3) is the headline gap.
- **Retired lines — do not repeat:** "zero 2K26 data live" (ring kit + chop are live); "0% merged" (7 show/mode PRs merged 2026-11-21); "#309/#310/#311 dirty/conflicted" (all three merged True 2026-11-22); "abandoned arcade" (Bannon Arcade is live, merged 2026-11-19).
- **Next step (do this first): Batch A1 — Tier 0 bf02 decodes, on the VM.** 8 files (~1.1 MB, already extracted) via `tools/2k26-pull-tiers/jsfb-walk.js`, land as compact JSONs, branch `muse/tier0-bf02-decodes` → PR vs `muse/web-upgrade`. Cannot run in this workspace — inputs and walker lib are on the Oracle VM. After A1: A2 (merge #369 → #352 → #356), then A3 (the append — first batch that moves live % off 0%), then A4 (show-creator merge + 7 weekly shows).
- **Standing rules:** branch → PR → merge always, never push to main directly, no force pushes, add-only zero-conflict PRs. Any asset loaded BY NAME at runtime must be added to **BOTH** `tools/hosting/build_deploy_tree.py` `WHOLE_DIRS` **and** `scripts/bundle_apk_assets.cjs`, or it 404s on phone.
- **Blockers:** VM-only work (A1, A3 `phone_play`, A8 CAK extraction); CI down / Pages frozen at run #213; GitHub write from this VM needs the PAT (browser task waiting on owner's login); Sdb encrypted (0 decoded); Steam login for prowrestlingmods.io (future pulls only — all 9 packs have landed).

## How to pick up

1. Read `HANDOFF.md` first, then `docs/HANDOFF_2K26_100_PERCENT.md` (§4 batches, §7 blockers, §8 open owner decisions).
2. Check what other agents are already doing before starting anything (never start a duplicate session).
3. Resume from the stated next step above — never restart.
4. Land work branch → PR → merge, add-only. Update this CHECKPOINT.md in the same PR when the state changes.

## TNA Impact PS2 — landing in progress (2026-11-22)

- **What:** TNA Impact (PS2) archive, same as Western Heart PR #1818 (open, branch `muse/vm-sweep-tna-2026-11-21`, tip `56c358a910aa`). Owner direction: it can be used in Western Heart, but it must be in Bannon too.
- **Archive:** `teardown/tna-impact/tna-impact-ps2.rar`, 3,516,743,481 B, SHA-256 `edc27224e45e168969125c5644bfb42ef5b445cdc1294423a02644304dcdd9b7`, in 36 x 99,000,000 B pieces (`part000`–`part035`) + `MANIFEST.tsv` + `PIECES.sha256` + `README.md` + `reassemble.sh`.
- **Status: TEXT FILES ONLY on branch `muse/tna-impact-ps2` — DO NOT MERGE until the 36 binary pieces are pushed.** All 36 pieces are downloaded and verified on disk (`~/workspace/bannon-tna-impact-ps2/staging/`, 36/36 piece hashes OK, reassembled RAR hash matches MANIFEST). The pieces could NOT be pushed from this sandbox: no git auth in shell, `gh` not logged in, and the GitHub MCP `push_files` snapshot is text-only, 16 MiB max — it cannot carry 99 MB binary pieces.
- **To finish (on a machine with git auth, e.g. the Oracle VM):** run `teardown/tna-impact/push-batches.sh` from a `muse/tna-impact-ps2` checkout — it pushes the 36 pieces in 18 batched commits (2 per commit, mirroring WH #1818), verifying each batch on origin before the next. Then verify on origin (all 36 pieces + reassembled hash), then this PR may merge. **Do NOT delete the Western Heart source** (PR #1818 branch) until this PR is merged AND verified on origin.
- **Method (repo precedent, no LFS):** split pieces ≤100 MB pushed via git from the VM, same as `docs/research/vm-sweep-2026-11-21/2k26-raw-push/` (2K26 raw, ~119 GB). Bannon has no LFS (`.gitattributes` has no LFS rules).
