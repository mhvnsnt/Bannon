# ROLE-LOAD VERIFICATION — wiring lane A (AUDIT.md §6 P0-1)

Date: 2026-11-27. Branch: `wiring/role-map-load-451` (base `lane2/convert-role-map-451`
@ `e7bb31f9246b9a842e6f3ac83acf53a8ea339a8a`). Every number below was measured by this lane
from the branch/main via the GitHub API; nothing is copied from an earlier lane's notes
without re-checking it.

## 1. Base files (hashes)

| File | Ref | Size | Git blob SHA | Match? |
|---|---|---|---|---|
| `tools/retarget/bricks/BANNON_ANIMFIX.js` | branch `wiring/role-map-load-451` | 65,365 B | `ddbf344fe8d1650f9fd7e684e1a3db7d736c7115` | == main, exact |
| `tools/retarget/bricks/BANNON_ANIMFIX.js` | `main` | 65,365 B | `ddbf344fe8d1650f9fd7e684e1a3db7d736c7115` | — |
| `assets/moves/2k26/role-map.json` | `main` | 220,836 B | `bc691cd26643abdef834d950032f5d58a483ec11` | == branch, exact |
| `assets/moves/2k26/role-map.json` | branch | 220,836 B | `bc691cd26643abdef834d950032f5d58a483ec11` | — |
| `tools/retarget/inject_animfix.py` | branch | 1,067 B | `676de467f3712276c3c1eb4e40dc0351f027f36f` | — |

Local re-fetch check: `git hash-object` on the downloaded files reproduces both blob SHAs
above. Branch head verified via API: `wiring/role-map-load-451` → `e7bb31f9…` (== lane-2
head, per the coordinator checkpoint).

## 2. role-map.json — exact role list (from the file, not the brief)

Format `bannon-role-map/1`, generated `2026-11-27`. `roles` = ordered hash lists (18 roles,
451 clips, lists pairwise disjoint — 451 distinct hashes). `clips` = 451 entries keyed by
hash, each `{mid, role, why, dur, hips0, hipsEnd, …}`. Role names come from this file only.

| Role | Clips | REACT-bound today | Role-map list head == REACT? |
|---|---|---|---|
| getup | 38 | 0 (CFG.getup ×4 instead — see §6) | n/a (not in REACT) |
| groggy_idle | 22 | 3 | yes |
| hurt_back | 26 | 3 | yes |
| hurt_front | 18 | 3 | yes |
| hurt_left | 12 | 3 | yes |
| hurt_right | 12 | 3 | yes |
| knocked_down | 21 | 0 | n/a (unbound — child B) |
| locomotion | 13 | 0 (CFG walk/jog/run instead) | n/a (not in REACT) |
| lying_idle | 14 | 3 | yes |
| other | 109 | 0 | n/a (unbound) |
| pin_cover | 14 | 3 | yes |
| pin_kickout | 10 | 3 | yes |
| rope_lean | 18 | 3 | yes |
| rope_rebound | 5 | 3 | yes |
| standing_other | 14 | 0 | n/a (unbound) |
| stumble | 51 | 3 | yes |
| tie_up | 51 | 3 | yes |
| turnbuckle_climb | 3 | 2 (3rd deliberately excluded) | yes (first 2) |
| **Total** | **451** | **38** | **13/13 REACT roles verified** |

Counts match the brief's per-role numbers exactly (38/22/26/18/12/12/21/13/14/109/14/10/
18/5/14/51/51/3 = 451).

### 2a. The 36 vs 38 discrepancy (flagged, not papered over)

The brief and `ROLE-MAP.md` say "36 already-bound clips / 415 unreachable". Measured from
the file, the `REACT` literal contains **38 entries (38 distinct hashes, no duplicates)**:
11 roles × 3 + `turnbuckle_climb` × 2 + `rope_rebound` × 3. So **413 clips are unreachable,
not 415** — the 2-clip gap is exactly the `turnbuckle_climb` pair (the earlier count appears
to have counted 12 roles × 3). All deliverables in this lane use the measured 38 / 413.
Keeping behaviour for all 38 covers the 36.

### 2b. Priority order verified

For every one of the 13 REACT roles, `REACT[role] == role-map.json roles[role][:N]`
(N = 2 for `turnbuckle_climb`, 3 otherwise). The full list therefore preserves today's
picks as its head. `firstLoaded()` returns the first cached entry or `list[0]`, so with the
full list the first-played clip is unchanged.

### 2c. The one excluded clip

`turnbuckle_climb[2]` = `A55F84B6E80E4E41` (mid 150, dur 3.3 s, hips 1.227 → 0.166) — ends on
the mat, i.e. a fall off the buckle, not a climb. ANIMFIX v1.3 deliberately leaves it out
(comment on the `turnbuckle_climb` line). `roleList()` filters it out; it is listed in
`role_load_binding.json` with `bound: false` and is counted in the 451 but never bound.

## 3. BANNON_ANIMFIX.js — what was read (650 lines, v1.3.0, full read)

- `CFG` (lines 37–47): idle `A55F81B6E80E4928`, stance `17926A6CD2694320`, walk
  `CBEF2D6D73B16E4E` @ 1.58 m/s, jog `5650ECD59002AE53` @ 2.85, run `5650F2D59002B885`
  @ 4.86, getup ×4 (`894EAF0D30FA0421`, `960FB848C4C11D11`, `6F090B371DC57850`,
  `A00B7C4868167529`).
- `REACT` (lines 137–139): 13 roles, 38 entries (see §2). `REACT_STATES` (lines 141–143):
  hurt/flinch→`hurt` (resolved to `hurt_<dir>` in `reactWant`), stumble/stagger→`stumble`,
  stun→`groggy_idle`, grab/grabbed→`tie_up`, ropegrab/ropelean→`rope_lean`,
  pinCover→`pin_cover`, pinnedDown/down→`lying_idle`, climb/ropeclimb/turnbuckleClimb→
  `turnbuckle_climb`. `rope_rebound` is NOT in `REACT_STATES` — it is handled by the
  dedicated rebound branch in `want()` (lines 171–173).
- `firstLoaded(list)` (line 154): first cached entry, else triggers load of the list and
  returns `list[0]`.
- `reactWant(f, st)` (lines 155–166): role resolution, `tieUpOk` gate, hurt-direction pick,
  `pin_kickout` override (prevSt `pinnedDown`, stateTime < 1.4 s), `lying_idle` face-match
  loop over the list, loop/rate table (`flinch` 1.3, `rope_rebound` 1.4).
- `want(f, dt)` (lines 168–196): rebound branch → `REACT_STATES` branch → getup
  (`pickGetup`, face-matched) → block/guard stance → locomotion (speed-matched) → idle
  fallback (`CFG.idle[0]`).
- `mixReact(f)` (lines 503–532) + `mixRole` (473–483) + `mixProxy` (457–471): Mixamo
  bodies play the same `REACT` lists on a hidden 2K proxy GLB (first 2K body URL found,
  else `assets/models/2k26/referee_00_2019/base.glb`); `LOOP_ROLES` (line 538).
- Preload (line 562): CFG clips only. Export (lines 647–648): `window.BANNON_ANIMFIX`
  (`version`, `config: CFG`, `stats()` incl. `o.react = RST`).
- All `REACT` read sites in the file (verified by grep): line 162 (`reactWant`), line 172
  (`REACT.rope_rebound` in `want()`), line 513 (`mixReact`). All three are re-pointed at
  `roleList()` by the patch. No other read site exists.

### CFG hashes vs the role map (measured)

- idle `A55F81B6E80E4928` → role `tie_up`, mid 150. Walk `CBEF2D6D73B16E4E` → role
  `stumble`, mid 53. Jog/run → `locomotion` (mids 50/50). Getup ×4 → `getup` (mids
  70/35/20/21). Stance `17926A6CD2694320` → **not in role-map.json** (ATK clip, expected).
  These are the known probe flags from `ROLE-MAP.md`, re-verified against the file.

## 4. Lane-2 branch tree — exact on-branch path pattern (measured, not assumed)

Tree `assets/moves/2k26/clips-animit-retargeted/` on `lane2/convert-role-map-451`, git tree
`6182c5ac13d4eedf460e2d81d1ea6a89f510201a`: **4,778 entries = 4,776 blobs + 2 subdirs**.

| Location | Entries | Contents |
|---|---|---|
| `clips-animit-retargeted/` (top level, flat) | 4,776 files | 4,774 hash JSONs + `clips-manifest.json` + `moveid-map.json` |
| `clips-animit-retargeted/mixamo/` | 4,774 files | hash JSONs — the **same 4,774-hash set** as top level (no extras, none missing) |
| `clips-animit-retargeted/moves/` | 1,687 files | pair files `2k26_<name>__f<…>.json` — NOT per-role-clip paths |

**There is no `universal/` subdir.** The top-level files ARE the universal variant —
verified on sample hash `02ACB75220D9B0F0` (role `other`, mid 226): top-level file
`_retarget.variant` = `universal (canonical)`, `mixamo/` file variant = `mixamo-rest
(creator path only)`; both carry the same `move` id `animit_226_02acb75220d9b0f0`,
60 fps, 4.0167 s, 70 tracks; sizes 192,907 B vs 193,342 B. The sample top-level size
matches lane 2's spot check (192,907 B).

**Path pattern (per role-map clip):**

- universal: `assets/moves/2k26/clips-animit-retargeted/<HASH>.json`
- mixamo: `assets/moves/2k26/clips-animit-retargeted/mixamo/<HASH>.json`
- decoded (current runtime path): `assets/moves/2k26/clips-animit/<HASH>.json`

**Coverage (measured from the live trees, per role): 451/451 in the universal top level
AND 451/451 in `mixamo/` — every role 100%.** Decoded bank
(`assets/moves/2k26/clips-animit/`, 7,692 files on the branch): also 451/451.

### 4a. Stale manifest warning

`clips-animit-retargeted/clips-manifest.json` (169,457 B, blob
`511b240dc9cf369fbc8f33e92329dc253f8810d4`) covers only **232 clips**
(`unique_files: 232`, `source_tree: assets/moves/2k26/clips-animit/ (232 clips)`,
`verify_pass: 135`, `verify_fail: 97` — fails are V2b/V2c noise per its own note, renders
decisive). It does **not** index the 4,774-file bank or lane 2's 451. The binding table in
this lane was built from the live git trees, not from this manifest. Regenerating the
manifest to cover the branch bank is a follow-up, not part of this patch.

## 5. Brick → HTML mechanism (measured)

- `BANNON_ANIMFIX.js` is **inlined** into the playable build, not fetched. Both
  `BANNON_v150.html` (9,332,054 B, blob `62df8c50…`) and `BANNON_v150.src.html`
  (8,307,755 B, blob `c2b60a7c…`) carry it between
  `<!-- BANNON_ANIMFIX:BEGIN (canonical: tools/retarget/bricks/BANNON_ANIMFIX.js; inject: tools/retarget/inject_animfix.py) -->`
  and `<!-- BANNON_ANIMFIX:END -->`, wrapped in `<script>` tags.
- Verified: the inlined block in **both** files is byte-identical to the canonical brick
  (extracted lines 139772–140423 of `BANNON_v150.html` and 119106–119757 of
  `BANNON_v150.src.html`; `diff` vs the canonical file shows only the added `<script>` /
  `</script>` lines; 65,384 B inlined vs 65,365 B canonical = the 19-byte wrapper).
- `role-map.json` is mentioned in the built HTML exactly **once** — the ANIMFIX comment at
  `BANNON_v150.html:139904` (`// Source: assets/moves/2k26/role-map.json …`). The map file
  itself is never loaded.
- No `<script src>` loads any brick (the only `:BEGIN` marker in the HTML is ANIMFIX).
- **Rebuild step:** `tools/retarget/inject_animfix.py` (1,067 B) — injects the canonical
  brick into BOTH HTML files (identical bytes each; "the two HTML files are never rebuilt
  from each other"). There is no other build step for the brick: no bundler, no workflow
  assembles `BANNON_v150.html` from the bricks (code search for `BANNON_ANIMFIX` returns
  no build script; the workflows do not reference the injector).
- **How this lane's wiring reaches the build:** the coordinator stages `BANNON_ROLEMAP.js`
  to `tools/retarget/bricks/`, applies `ANIMFIX-PATCH.md` (Diff 1 + companion Diff 2), and
  runs `python3 tools/retarget/inject_animfix.py`. Proven end-to-end on copies of the branch
  HTMLs: ROLEMAP block lands **before** the ANIMFIX block in both files, both inlined blocks
  are byte-identical to their brick files, and a second injector run changes nothing
  (sha-identical). Expected injector output is in `ANIMFIX-PATCH.md`.

### 5a. Open item this lane does NOT close: the clip-bank switch

`BANNON_K26.load(hash)` (inlined in `BANNON_v150.html`) does
`fetch('assets/moves/2k26/clips-animit/' + hash + '.json')` and **rejects** any clip
without `c.bones && c.frames` (`not a decoded 2K26 clip`). There are **zero** references
to `clips-animit-retargeted` anywhere in `BANNON_v150.html`. A retargeted file has shape
`{move, fps, duration, loop, performers, _retarget}` — no top-level `bones` — so it would
fail that validation. Consequence: after this lane lands, the game consults the full role
list but the clips it plays still come from the **decoded** bank. Pointing the loader at
the retargeted bank (universal for 2K bodies, mixamo variant for Mixamo bodies, plus a
shape adapter for the retargeted format) is a separate, named follow-up — it needs a
loader change in `BANNON_K26` / `CLIPS2K26`, not an ANIMFIX patch. This lane does not
claim the retargeted clips play yet.

## 6. What the patch changes vs what it preserves (verified in node)

- `node --check` passes on the patched `BANNON_ANIMFIX.js` and on `BANNON_ROLEMAP.js`.
- The `REACT` literal is byte-identical between original and patched files.
- `roleList()` evaluated standalone: **without** a ROLEMAP brick it returns the `REACT`
  list for all 13 roles (identical); **with** the brick it returns the full role lists
  (450 clips across roles = 451 − 1 excluded climb clip), REACT top-N as list heads.
- `BANNON_ROLEMAP.js` evaluated in node: baked map 18 roles / 451 clips, every list ==
  `role-map.json`, per-role counts equal, `moveId('02ACB75220D9B0F0')` =
  `animit_226_02acb75220d9b0f0`; a valid live fetch is adopted, an invalid one is rejected
  (`role-map failed validation`), a failed fetch keeps the baked-in map.
- `pickGetup` second pass runs only when no CFG get-up face-matches (code path: `if
  (!best)` guarding the pass; the CFG loop above it is untouched).
- `firstLoaded` cap: for ≤3-entry lists the new code issues the identical loads as the old
  code (verified by reading the single changed bound, `Math.min(3, list.length)`).

## 7. Deliverables (this lane)

| File | Size | Contents |
|---|---|---|
| `staging/a-role-load/BANNON_ROLEMAP.js` | 24,569 B | New brick: baked-in full 451-clip map + best-effort live fetch; `window.BANNON_ROLEMAP` |
| `staging/a-role-load/ANIMFIX-PATCH.md` | 21,590 B | 8-hunk unified diff vs the original branch ANIMFIX.js + 1-hunk injector companion diff |
| `staging/a-role-load/ROLE-LOAD-VERIFICATION.md` | this file | How everything above was verified, with exact numbers |
| `staging/a-role-load/role_load_binding.json` | 206,868 B | Machine-readable: all 18 roles → ordered clips (hash, mid, `animit_<mid>_<hash>` move id, REACT position, universal + mixamo + decoded paths) |
| `staging/a-role-load/CHECKPOINT.md` | — | Lane checkpoint |

Evidence (not deliverables, kept for audit):
`~/workspace/_bannon-wiring-20261127/evidence/a-role-load/` — `ORIG_BANNON_ANIMFIX.js`,
`ORIG_role-map.json`, `ORIG_BANNON_v150.html`, `ORIG_BANNON_v150.src.html`,
`ORIG_inject_animfix.py`, `PATCHED_BANNON_ANIMFIX.js`, `PATCHED_inject_animfix.py`,
`animfix_laneA.diff`, `inject_laneA.diff`, tree listings, `react_vs_rolemap.txt`.

## 8. Things this lane could not wire (and why)

1. **Retargeted clips do not play yet** — §5a. Needs the `BANNON_K26` loader change
   (bank switch + retargeted-format adapter). Out of scope for P0-1; the role list is
   wired, the bank is not.
2. **`knocked_down` (21), `other` (109), `standing_other` (14) have no engine state
   binding** — the full lists are exposed by the ROLEMAP brick and present in the binding
   table, but no `REACT_STATES` entry routes an engine state to them. That is child B's
   binding work (plus the corner/apron states, which have no role at all).
3. **`getup` position split (supine/prone/kneeling) and `other` second-pass
   classification** — not in any file; flagged in `ROLE-MAP.md`, needs child B / a probe
   pass. The patch only adds the 38-clip `getup` list as a face-match fallback.
4. **No in-game play proof** — child D proves it once A–C land (this lane verified code
   paths, file identities, and the injection round-trip only).
