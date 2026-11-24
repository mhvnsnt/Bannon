# Bannon — append_all.py simulation check (PR #424 reconcile)

Date: 2026-11-23 ~05:38 EST (10:38 UTC). Simulation only.
No GitHub writes, no real deploy, nothing faked. Live results below are from real curl fetches.

## 1. What was run

- Script: `~/workspace/bannon-append-wire/append_all.py` (PR #417 — the runbook).
  Note: the script has no `--help`/argparse; running it with `--help` outside a repo checkout
  aborts with `ABORT: required brick missing: tools/bricks-2k26/BANNON_2K26_TIER0.html`.
  `--check` is the documented dry-run mode and it exists.
- Fixture: `~/workspace/bannon-append-wire/sim/repo` — a fake checkout holding the real live
  engine, the real verified bricks, and 232 stand-in clip JSONs + the real clips-manifest.json.
  The sim's engines were already in POST-append state (sha `8405236a…`), so the from-scratch
  run below used a fresh copy in `/tmp/bannon-sim-fresh` with both engines replaced by the
  pre-append live engine (`~/workspace/bannon-append-wire/live-engine.html`, 5,614,597 B,
  sha256 `cb20104b3f5313ac6cca4bdb8cc1bb73f1859137f78256b4b730e61d02698d5c` — identical to the
  live build fetched 2026-11-23 01:30 UTC and to the live build re-fetched for §3).

## 2. `--check` output (fresh pre-append copy, `/tmp/bannon-sim-fresh`)

- Clips guard: `assets/moves/2k26/clips-animit holds 233 *.json (need >= 200)` — PASS
  (232 stand-in clip JSONs + `clips-manifest.json`; the real repo has 234 files there —
  232 clips + manifest + decode-report.json. Manifest itself: rows 234, clips 234,
  unique_files 232, entries list 234.)
- Per engine (`BANNON_v150.html` and `BANNON_v150.src.html`, identical):
  **14 would append, 1 would replace, 8 present.**
  - Would append (14): TIER0, RENAMES, MODE_SCREENS, SETTINGS, HUDS, VICTORY, CREATION,
    SHOW MODE WIRING, CREATED ARENAS SHOWS PICKER, BRAWL ARENAS (generated),
    CHOOSABLE 2K26, CHOOSABLE CREATION, CHOOSABLE CATALOGS, CAW INFINITE (generated).
  - Would replace (1): CLIPS v1.0.0 -> v1.1.0.
  - Already present / skipped (8): SDB, ENTRANCE, CHAMPIONSHIPS, MATCHTYPES, CREATION_EXT,
    MODES, ISLAND CONTENT, CAW PARTS.
  - `SKIP (not landed yet)`: BANNON_MOVESET_CREATOR.html, BANNON_HIDDEN_ASSETS.html,
    BANNON_RING_NSIDED.html — correct, those bricks are not in the repo.
  - `check only — nothing written`. Full output saved in the run logs referenced in §6.

## 3. Real sim runs (same fresh copy) — idempotency

| Run | Result per engine | Engine size | SHA-256 |
|---|---|---|---|
| Before | pre-append live engine | 5,614,597 B | `cb20104b3f5313ac6cca4bdb8cc1bb73f1859137f78256b4b730e61d02698d5c` |
| Run 1 (real) | appended 14, replaced 1, skipped 8 | 6,139,515 B | `8405236aa636d7d781d2f3e4586c236acc8002726a11c5e23544d30b6a27deca` |
| Run 2 | **no changes (23 already present)** | 6,139,515 B | `8405236aa636d7d781d2f3e4586c236acc8002726a11c5e23544d30b6a27deca` — unchanged |
| Run 3 | **no changes (23 already present)** | 6,139,515 B | `8405236aa636d7d781d2f3e4586c236acc8002726a11c5e23544d30b6a27deca` — unchanged |

**Idempotency: PASS.** Run 2 and run 3 are byte-identical no-ops (same size, same full SHA-256,
for both `BANNON_v150.html` and `BANNON_v150.src.html`).

Exact-marker verification on the post-run-1 engine (both engines identical):
- All 23 markers exactly x1: TIER0, SDB, ENTRANCE, CHAMPIONSHIPS, MATCH TYPES, CREATION EXT,
  MODES, RENAMES, MODE SCREENS, SETTINGS, HUDS, VICTORY, CREATION (em-dash marker),
  SHOW MODE WIRING, CREATED ARENAS SHOWS PICKER, ISLAND CONTENT, CAW PARTS, BRAWL ARENAS,
  CHOOSABLE 2K26, CHOOSABLE CREATION, CHOOSABLE CATALOGS, CLIPS, CAW INFINITE.
- `BANNON_CLIPS2K26 v1.1.0`: 1. `BANNON_CLIPS2K26 v1.0.0`: 0.
- Bare `module.exports = {`: 0. `window.BANNON_BRAWL_ARENAS`: 2 (assignment + guarded export
  reference in the generated fragment), `window.BANNON_CAW_INFINITE`: 2 (same).
- Insertion order holds: TIER0 < SHOW MODE WIRING < BRAWL ARENAS < CHOOSABLE 2K26 <
  CAW INFINITE < `</html>`; nothing appended after `</html>` (only a trailing newline).
- `node --check` on both extracted generated fragments: **OK** (brawl 31,525 B, caw 17,070 B).

## 4. Tier 0 JSON deploy-tree finding — COVERED by the PR, with two notes

- The TIER0 brick itself has **zero `fetch()` calls** — its data is inlined in a `DATA` var.
  Its header only *names* the full registries in comments.
- The consumers that DO fetch at runtime are the SHOW MODE WIRING brick and the CHOOSABLE
  2K26 brick, both with the same `TIER0_URLS`:
  `assets/modes/wwe2k26-universe-data.json`, `assets/modes/wwe2k26-mygm-stars.json`,
  `assets/matchtypes/wwe2k26-match-creator-tables.json`,
  `assets/creation/wwe2k26-tier0-teams.json`, `assets/data/wwe2k26-tier23-tables.json`.
  CHOOSABLE CREATION also fetches `assets/creation/wwe2k26-tier0-entrance-assignments.json`;
  CHOOSABLE CATALOGS fetches `BANNON_HIDDEN_PROPS_REGISTRY.json` (relative path).
- **Gap status: COVERED in the deploy script, NOT covered in the sim fixture.**
  - The sim fixture's `assets/` holds ONLY `assets/moves/2k26/clips-animit/` (233 JSONs).
    All five Tier 0 JSONs above are MISSING from the sim checkout — the sim proves the
    append, not the deploy tree.
  - The PR's verified copy of `tools/hosting/build_deploy_tree.py`
    (`~/workspace/bannon-append-wire/verified/tools/hosting/build_deploy_tree.py`) DOES
    carry them: `WHOLE_DIRS` includes `assets/modes`, `assets/matchtypes`, `assets/creation`
    (whole dirs, so the entrance-assignments file is covered too if it exists in the repo),
    and `EXTRA_FILES` includes `assets/data/wwe2k26-tier23-tables.json` plus
    `assets/moves/2k26/clip-joint-hashes.json`, `move-clip-linkage.json`,
    `nonmove-motion-clips.json`, `assets/images/bannon_show_images.json`. The script's own
    comment says the REF_RE scan also picks these up — but ONLY if the tree is built AFTER
    the append. Build order: append first, deploy tree second.
  - **Open note 1:** `BANNON_HIDDEN_PROPS_REGISTRY.json` (choosable-catalogs brick, relative
    path, no `assets/` prefix) is NOT named anywhere in `build_deploy_tree.py`. Confirm it
    ships with the deploy or the catalogs brick degrades loudly — the redeploy checklist
    (§6 of the checklist) flags this.
  - **Open note 2:** the verified snapshot only contains 2 of the 5 Tier 0 JSONs as files
    (`assets/creation/wwe2k26-tier0-teams.json`, `assets/modes/wwe2k26-universe-data.json`);
    the other three were not in the snapshot — they must be confirmed present in the real
    `muse/web-upgrade` checkout before redeploy (the checklist's §1/§5 steps cover this).

## 5. Live-build re-verification (fetched 2026-11-23 ~05:38 EST)

Fetched `http://132.145.194.139/bannon/BANNON_v150.html` in full (5,614,597 B downloaded).

| Check | Result | Actual value |
|---|---|---|
| HTML status | FAIL (stale, not new) | HTTP 200 |
| Content-Length | FAIL (stale size) | 5,614,597 B (expect 6,139,515 after redeploy) |
| Last-Modified | FAIL (stale stamp) | Sun, 22 Nov 2026 16:49:46 GMT |
| SHA-256 | FAIL (stale hash) | `cb20104b3f5313ac6cca4bdb8cc1bb73f1859137f78256b4b730e61d02698d5c` (expect `8405236a…` after redeploy) |
| TIER0 marker | FAIL | 0 hits |
| SHOW MODE WIRING marker | FAIL | 0 hits |
| BRAWL ARENAS marker | FAIL | 0 hits |
| CHOOSABLE 2K26 marker | FAIL | 0 hits |
| CHOOSABLE CREATION marker | FAIL | 0 hits |
| CHOOSABLE CATALOGS marker | FAIL | 0 hits |
| CAW INFINITE marker | FAIL | 0 hits |
| CLIPS v1.1.0 | FAIL | 0 hits |
| CLIPS v1.0.0 (old) | present (expected pre-redeploy) | 1 hit |
| Tier 0 JSON `assets/creation/wwe2k26-tier0-teams.json` | FAIL | HTTP 404 |
| Clips manifest `assets/moves/2k26/clips-animit/clips-manifest.json` | FAIL (old manifest) | HTTP 200, 35,662 B, **97 clips** (no `rows` field; expect 234 rows after redeploy) |
| CDG2 clip `assets/moves/2k26/clips-animit/3F4D42E950B75DE4.json` | FAIL | HTTP 404 |
| Chop clip live? | PASS (old live content) | `Reach - Chop` present x1 in the HTML (the literal string `4662` does not occur in the HTML — the clip id is not stored as that string; chop presence is by name, not by id) |
| Ring kit (PR #351) | PASS (old live content) | `BANNON_2K26` occurs 35 times |

**Live build is still the stale 2026-11-22 build. Nothing new is live.** The CDG2 clip file
`3F4D42E950B75DE4.json` IS named in the sim manifest's entries (so it is one of the 232 real
clip files), but the sim fixture only holds stand-in `CLIPxxxx.json` files — its presence on
disk could not be verified from the sim; live it 404s, as expected pre-redeploy.

## 6. Redeploy checklist

`~/workspace/bannon-424-reconcile/redeploy-checklist.md` — git checkout, real append run,
redeploy, verification (HTML 200 + new SHA, Tier 0 JSON 200, clips manifest 234 rows,
CDG2 clip 200, brawl/choosable/CAW markers x1, fresh phone census vs baseline
617,185 tris / 77 skinned / 75 shader programs), plus the exact blocker below.

## 7. Blocker — real append / redeploy / census CANNOT be done from this sandbox

Verified 2026-11-23:
- `which oci` → not found (exit 1).
- `ls ~/.oci` → `No such file or directory`.
- SSH attempt (`ssh -o BatchMode=yes -o ConnectTimeout=10 ubuntu@132.145.194.139`) →
  `kex_exchange_identification: read: Connection reset by peer` /
  `Connection reset by 198.19.0.1 port 3128`, exit 255 — the sandbox egress proxy resets
  outbound SSH. HTTP(S) to the VM works (the live checks above used it), SSH does not.
- No real deploy or census was attempted and none is claimed. The real append, redeploy,
  and phone census must run from a machine with SSH/OCI access to 132.145.194.139
  (the VM lane), following the redeploy checklist.

## 8. Run logs / sources

- `--check` output: `/tmp/bannon-check1.txt` (ephemeral; key lines reproduced in §2)
- Run 1 output: `/tmp/bannon-run1.txt`; run 2 output: `/tmp/bannon-run2.txt`
- Fresh sim copy: `/tmp/bannon-sim-fresh` (pre-append engines replaced, then appended in place)
- Live build fetched: `/tmp/BANNON_v150.live.html` (5,614,597 B, sha256 `cb20104b…`)
- Live manifest fetched: `/tmp/live-manifest.json` (97 clips)
- Plan / ground truth: `~/workspace/bannon-append-wire/APPEND_WIRE_ALL_PLAN.md`
