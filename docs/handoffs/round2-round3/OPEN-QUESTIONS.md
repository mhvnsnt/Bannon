# Open Questions + Boundary — Land-Everything, Arcade Half (rounds 2 + 3)

**Written:** 2026-11-24 ~17:00 EST. Companion to `ROUND-3-INDEX.md`.
**Status key:** 🔴 blocked on a decision · 🟡 awaiting an owner · ⚪ informational.

## Open questions

### 🔴 #166 merge plan — merge LAST, awaiting parent go-ahead — DO NOT ACT

PR #166 (`muse/wrestling-arcade` → `main`) is OPEN, not a draft,
`mergeable=false`, `mergeable_state=dirty`. Head tracks the arcade branch
(`ba29a16a30` at last check). Scoped read-only by `lane-scope-166/`
(`SCOPE-166.md` + 20,571-row manifest; ~41 API calls; NO merges/closes/
pushes — report only).

- **Live diff vs true merge-base `e8ba2804ca` (Nov 21 14:24Z):** 123 commits
  ahead / 1,371 behind, **20,571 files (20,555 added, 16 modified, 0
  deleted), 2,380 MB**. The PR's displayed 22,090 files / 224 commits /
  +13.1M lines are STALE (computed vs the Nov-19 base `e3f2d4b0`; 1,561 files
  reached main via the Nov 19–21 sweeps since).
- **Classification** (blob SHA vs main `435ef503c7` + web-upgrade
  `d572784cff`): ARCADE-ONLY **20,549 files / 2,379.5 MB** (99.9% — genuinely
  unlanded anywhere); CLEAN-APPLY 15; ALREADY-ON-MAIN 6; CONFLICTING **1**;
  ON-WEB-UPGRADE-ONLY **0**; WEBUP-DIFFERS 0.
- **Contents reconcile exactly** with the round-2/3 arcade merges (#525 9,933
  + #520 4,831 + #503 2,946 + #500 465 + #544 380 + #541 325 + #533 30 +
  1,071 pre-round-2). **#166 is the vehicle carrying all of them to main.**
- **The ONE conflict:** `docs/evidence/vm-sweep-2026-11-22-round2/README.md`
  (both-added). Arcade 771 B (preview-clips-harness + v91-verify sections) vs
  main 3,353 B (7 other harness subdirs + held-on-VM notes) — two Lane C
  re-runs, neither a subset; subdirs don't overlap. Resolution = UNION text.
  Zero both-modified, zero file-vs-dir, zero modify/delete conflicts.
- **Web-upgrade independence:** web-upgrade's `arcade/` + `moveset-creator/`
  trees are byte-identical to main's — the sweep's final web-upgrade→main
  merge lands ZERO of #166's content, and the two merges are fully
  independent (either order).
- **RECOMMENDED PLAN (reported to parent, NO action taken):** merge #166
  as-is via a manual Data-API merge commit (established `api_merge.py`
  pattern) with the README hand-resolved to the union — ~100–300 calls, 0 new
  PRs. CLOSE refuted (99.9% unlanded); REBASE unnecessary + forbidden; SPLIT
  wasteful (thousands of calls to re-land content one merge away). Fallback:
  PR into arcade adopting main's README blob → API-merge #166 → 1-file
  follow-up PR restoring arcade's sections.
- **SEQUENCE: merge #166 LAST** — after handoff-docs + B2/Lane-A follow-ups
  land on arcade (they ride along free); nothing else blocks it. The PR
  body's "Do not merge — Mars reviews first" is stale (Nov 20, 4-file console
  PR) — superseded by the land-everything order.
- **Largest file 14.1 MB; no file >50 MB; secrets-name scan 0 hits.**
- **The +13.1M lines explained:** the 1.43 GB of preview JSONs are minified
  single-line (≈0 lines); ~7M lines are already on main (pooled-library
  pretty JSONs 157 MB ≈ 6M lines + godwithin Pascal/BlitzBasic); the live
  diff adds ~6–7M lines, dominated by variants moveset JSONs (116 MB ≈ 4.5M)
  + preview-clips maps (≈1.5M) + VPW2 .obj (≈355k).

### 🔴 #544 port question — unanswered

#538 (images) + #541 (spaces) were ported to web-upgrade as #553/#555 (sweep-6
steer). #544 (PC-4 preview-clips tooling, `tools/preview-clips/`, 380 files)
was NOT ported — the parent named only #538 + #541. **Question to the parent:
port #544 too, or is it arcade-only by design?** Flagged; no answer yet.

### 🔴 Mirror-flip ruling — pending with Mars

All fight/move renders are L/R-mirrored vs the real games. NOTHING was
flipped in any landed clip or render; no evidence went to Mars. The ruling +
proof sign-off are still pending with Mars. No new move showcases go out
until he signs off on the proof and rules on the mirror flip. (B2's batch:
"NO L/R flip — Mars's mirror ruling pending." Lane A: "nothing was flipped;
Mars's L/R ruling + proof sign-off still pending.")

### 🟡 BANNON_XFER_MESH vector-bone flag

`BANNON_XFER_MESH` carries **1,763 verts weighted to the origin-pinned
`vector` bone** — they stay behind as a black spike/streak when the body walks
away on root motion. The repo's character GLBs should be checked for `vector`
weights before in-engine play (same strip applies). Flagged for Bannon via
parent (from the 4022 handoff). Owner: Bannon wiring lane.

### 🟡 Stale clip-map flag

All 2,329 Phase-2 rows in the repo clip-map say `convertible=no` with block
"bank not extracted" — a Nov 22 availability flag, not a content verdict.
The content test (bone-hash resolution) proves 2,309 are skeleton clips. A
clip-map refresh should flip those rows to skeleton/`convertible=yes`; the 20
excluded rows stay non-convertible. Coordinator/Bannon follow-up — Lane A did
not touch the repo clip-map.

### 🟡 Retargeting the 7,458 clips — the next pass

Lane B2 retargeted the 232 already-landed clips only. Retargeting the new
7,458-clip set (#571) onto the universal 175-joint rig is the next retarget
pass (same proven retargeter + conjugation fix; Lane A's FK notes apply:
receiver root snaps, below-mat clips, the ~6 m fall motion 1672). No lane
spawned yet.

### 🟡 B2's disclosed defects (follow-up, not the retarget lane)

From `HANDOFF-fight-move-retarget-batch-2026-11-24.md` — disclosed, recorded
in the lane HANDOFF §3/§7, `render_check.json`, WORKLOG:

1. **TELEPORT on the 3 root-Y-flipped clips** (`A343801F` 55256__080 "Standing
   Shooting Star", `9BC5551F` 55256__100, `8747AFF0` 55257__025 "Running
   Avalanche Splash"): the `--flip-root-y` fix restored the jumps and the 3
   pairs rebuilt clean (staging Y −1.40/−1.51 → +0.001/+0.002/0.000, renders
   9/9 PASS) — BUT the flip breaks the source root/Hips-local step
   compensation, so the retargeted Hips **teleports +109/+172/+221 cm in ONE
   frame** at f16/f13/f20. The 3 sampled render frames straddle it, so renders
   pass — live 60 fps playback would show a 1-frame jump at 0.22–0.33 s. A
   full root+Hips flip was tested and REJECTED (teleport gone, but f0 floats
   to Hips +2.12). Fix direction: step-aware flip or Lane A's root blending.
   Applies to universal + Mixamo variants + the 3 rebuilt pairs.
2. **3 traverse solos stay FLAG** (`3F4D42E9`, `D5875712`, `D5875812`): their
   plunge is a smooth fast drop, not a snap — the FLAG is the end rest
   (−0.34/−0.36), which matches no level in the batch (mat cluster +0.07, no
   floor cluster). Per-clip fix pass owed (a blanket negation does NOT fix a
   both-signs traverse).
3. **MoveId gaps — library owner's call, NOT invented:** 5 ambiguous (40, 54,
   130, 133, 65535) + 28 unmapped; provisional `animit_<motion>` used
   throughout. Full list in `code/moveid_map.json` (landed as
   `assets/moves/2k26/clips-animit-retargeted/moveid-map.json`).
4. Optional: V2c gate tightening (1 mm Hips reduction); IK contact pass if
   renders ever show >~10 cm contact misses.

Also from B2's verification: 97/232 numeric FAILs are V2b-max (62) and/or
V2c (47) only — V2b-max is rest-difference amplification on fingertips/toes +
small-displacement noise (V2b mean passes on 223/232); V2c is
keyframe-reduction stack-up (2.02–3.09 mm vs the 2 mm bar, visually
irrelevant). The 3 root-Y-flipped clips fail V2b BY DESIGN (mean 67–85°).
Renders are the decisive gate throughout.

### 🟡 Other open items

| Item | Status |
|---|---|
| 94 GB FitGirl zeros on Drive | Mars's call (delete or keep). See `DRIVE-STATE.md`. |
| 12,561 post-transfer files (14.36 GiB) | Follow-up Drive sync decision. List in `drive-evidence/`. |
| Drive uploads (U1–U7) | Blocked on the shared-client quota; dedicated OAuth client needs Mars's sign-in. See `DRIVE-STATE.md`. |
| DODI repack | Not started (VM disk 100% full; +200 GB expansion blocked on Oracle console sign-in — main chat owns). |
| Toukon `games.json` flip | BLOCKED on the live PCSX ReARMed browser test (parent/browser work; no `games.json.new` locally). |
| Toukon ROMs gone from VM (76 files, 1.07 GB) | Rebuild from western-heart `muse/toukon-english` is a Bannon-side decision. Live `games.json` claims toukon playable while its ROM is gone. |
| MPersona / concretedragon HOLD | Until the programs resume. |
| PPP HOLD (17 files) | PPP decision pending. |
| Tekken HOLD (1 browser-download shot) | No home decided. |
| `moveset-library-2k/SPEC.md` unrecoverable | Absent locally, branch doesn't exist, path 404s on all 3 branches. Its slot table survives in `fill_movesets.py` and is quoted in the mechanics spec (#528). If any lane holds a copy, it lands under `docs/2k26-mechanics/`. |
| `bannon-2k26-movesets/out/movesets_raw.json` | NOT copied (Bannon workdir, brief constraint). Phase 2 can proceed from repo derived products; raw file needed only to re-derive. |
| All-up signal to the sweep | Gated on: fight/move PRs up (#571/#573 ✓) + Drive done-or-decided + handoff docs landed (this PR). The sweep's final web-upgrade→main merge waits on the coordinator's signal. The sweep could merge the 10 open web-upgrade PRs into web-upgrade NOW (independent of the all-up signal — only the final web-upgrade→main merge gates on it). |
| VM disk critical (45 MB free, 100% full) | Expansion parked on Mars's Oracle sign-in. |
| v14 receiver-sits-up | FIXED by B2's Mixamo variant (#573) — the 4022 pair proven LIVE on the VM (receiver flat). No longer open; listed here so nobody re-opens it. |
| 2 FK screenshots (F5 HOLD) | Lane A's handoff owns them; Lane A's conversion handoff does not list them — still unlanded. |

## Boundary — arcade half vs Bannon half

**This program (arcade half) owns:** the landing work in `ROUND-3-INDEX.md`,
the surveys in `survey/` + `survey/round3/`, the lane workdirs under
`~/workspace/landing-round2-2026-11-23/lane-*/`, and the handoff notes in
`handoffs/`. It does NOT touch `bannon-*` workdirs or re-land Bannon-side
work.

**Bannon's half (do NOT touch):**

| Area | Detail |
|---|---|
| `~/workspace/bannon-*` workdirs (~150) | All Bannon-side work, incl. 31 workdirs modified since 11:00 EST Nov 23. |
| web-upgrade→main sweeps | The Bannon merge coordinator/sweep owns merging web-upgrade PRs and the final web-upgrade→main merge. Arcade-side web-upgrade PRs are HANDED to the sweep, never self-merged. |
| `unreal-engine/` + `UnrealEngine/` + `Bannon/` (UE project) | 41.6 GB UE5/Lyra work; engine source stays in `mhvnsnt/UnrealEngine`. |
| Licensed Morpheme middleware | Private-repo-only; Bannon half. |
| 2k26-preextracted-hunt Bannon-side files (197 / 3.06 GB) | Bannon half. |
| physics/evidence/, JSFB tables, showcase-match/, crowd/, hunt downloads/ | Bannon half (see `HELD-ITEMS.md`). |
| Ring re-brand lane | Owns the 13 ring pieces + 4 ring-kit overlaps; inventories + re-skins them from the repos + the brand kit (`assets/branding/kit/`). Uses repo-pulled art ONLY, generates NOTHING. |
| Arena wiring lane | Slots the 39 arena GLBs in from main once #535 merges (decimates the FleetCenter shells first); slots the re-skinned set under the same loader. |
| Bannon Phase 2 wiring lane | Implements from the mechanics spec (#528); wires from the retargeted-clip paths (#529/#573); pulls `code/retarget_animit.py` from the workdir if wanted. |
| Toukon ROM rebuild | Bannon-side decision (western-heart `muse/toukon-english`). |
| DODI repack | Bannon half; blocked on VM disk. |

**Shared / coordinated:** the parent relays PR numbers to Bannon as they land;
the all-up signal gates the sweep's final merge; Bannon-side held files are
flagged with paths, NOT landed by the Bannon sweep (no double-landing —
parent passes flagged paths to the arcade coordinator). The Bannon sweep
inventories the WHOLE machine but lands Bannon-side only.
