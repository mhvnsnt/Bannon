# Bannon missing-list lane 2 — Tier 0 bf02 decode + Sdb decode status (verified live)

**Date verified:** 2026-11-22 ~22:15–22:25 UTC (17:15–17:25 ET).
**Repo:** `mhvnsnt/Bannon` (private). **Main head:** `eb352e4bf6ed2a54fb6beaeb56d4e56e12c571b1`
(merge PR #357, 2026-11-22 16:45 UTC). **Web-upgrade head:** `2ce41ce047b2ab2e1404e9c6d50996ae3cc2c125`
(merge PR #390, 2026-11-22 21:52 UTC). All file checks below were done live via the
GitHub connector (`get_file_contents`, `list_commits`, `pull_request_read`, `search_code`)
against both refs, plus `curl` against the live host. No SHA in this file is invented:
every SHA is copied verbatim from a tool return.

**Headline verdict: the decodes are BOTH DONE. The contradiction is in the handoff
doc, not in the repo. What is actually missing is wiring — and only for Tier 0.
Sdb is decoded, wired, and live-served. Tier 0 is decoded, sitting in the repo,
but not appended and not deployed.**

| Item | Decoded? | In repo (main)? | Wired into live build? |
|---|---|---|---|
| Tier 0 bf02 (8 files) | **YES, 2026-11-20** | YES, all outputs + brick + tools | **NO** — brick not appended, JSONs 404 live |
| Sdb (12 + 6 Orion) | **YES, 2026-11-21, PR #227** | YES, 12 `.strings.json` + manifest + decoders | **YES** — `BANNON_SDB2K26` brick appended, ENG + manifest served 200 live |

## 1. Tier 0 — DECODED, verified on main (and identical on `muse/web-upgrade`)

Report: `docs/2K26-PULL-TIERS.md`, blob SHA
`64e1f892f8b6fe4874400d86e3ffbc5fc5423231` (full text downloaded and read).
Lane `bannon-2k26-boltin/pull-tiers`, branch `muse/2k26-boltin-tier0`, 2026-11-20,
source WWE 2K26 v1.06 (FitGirl), bf02 on the Oracle VM.

Outputs — counts below were **re-counted by this lane from the downloaded JSONs**,
not copied from the doc:

| File (main) | Blob SHA | Size / counts re-counted |
|---|---|---|
| `assets/creation/wwe2k26-tier0-teams.json` | `1fc851b92c4dd07286e7f66e97ed7b74a39f160e` | 9,329 chars; **40 teams**; `_meta.generated 2026-11-20` |
| `assets/creation/wwe2k26-tier0-entrance-assignments.json` | `738199d8d512f8333068693b5366e067856bf32d` | 408,878 chars; entrance_sets **631**, victory **606**, hash_registry **2,080**, motion_table_f7 **304**, tron **302**, f4 76, f5 9, f6 88 |
| `assets/matchtypes/wwe2k26-match-creator-tables.json` | `5218a65f1dee247e936741de334d25d98001f0a5` | configs **156**, definitions 3 groups, definition_groups_f4 **17**, f5_hashes **16** |
| `assets/modes/wwe2k26-universe-data.json` | `acb23bbbbd85cd0d42bb54a6f8799c2b05f9dc16` | 216,041 chars; shows **29, all named as real strings** (Custom PLE, NXT New Year's Evil, SNME 38, Royal Rumble…); sections 24 keys + nested 13 |
| `assets/modes/wwe2k26-mygm-stars.json` | `5db159114371d5f5a33d6c038029036210f73202` | stars **479**, star_phrases **63** |
| `assets/data/wwe2k26-tier23-tables.json` | `b86a5bb5bc76ad37667002c6fae625421837acea` | tag_finishers **31**, referees, weight_classes, locations, string_databases **6**, gameplay_group **74** sections, motion_parameter_group **11** (structural summaries only) |
| `tools/bricks-2k26/BANNON_2K26_TIER0.html` | `b3912ad9f534744d2a3b75eaf0f40282ec1e662d` | 146,239 chars; runtime brick, data embedded inline (`__DATA_JSON__`), menu-only panel, kill switch `localStorage bannon_2k26_tier0 = "off"` |

Tools (all match `~/workspace/bannon-batch-A1-prep.md` exactly):
`tools/2k26-pull-tiers/jsfb-walk.js` `d5c50122030b25d9ef0ac01e3cf1b0abc9845ae3`,
`summarize.js` `53edf89194c8c040dbe9ccd393e96e663ee39eaa`,
`analyze-tier0.js` `441b2261dda0109363685feb97e3da88c2218371`.
All six files above were re-fetched on ref `muse/web-upgrade` — **identical blob SHAs**.

**Not decoded / not in repo (confirmed, not assumed):**
- No raw `.jsfb` is tracked in the repo. Code search for `UniverseData.jsfb` returns
  8 hits, all doc mentions. Raw Tier 0 inputs live only at
  `/data/2k/extracted/2k26-subsets/bakedfile02/` on the Oracle VM.
- `CharProfileTable.jsfb` + `CharMoveSetDataTable.jsfb` deliberately not re-decoded
  (hashes match the movesets lane's copies, sha256 `f7e9dcd7…` / `05e1bb17…` per the
  doc). Their outputs (14,999 records, 8,167 IDs) live only in the VM workdir
  `~/workspace/bannon-2k26-movesets/out/`. In the repo the only CharProfileTable
  trace is `docs/moveset-library-2k/work/vm-data/CharProfileTable.jsfb.walk.json`
  (code search, 23 hits for `CharProfileTable`, all docs/walk artefacts).
- The walker cannot re-run in this workspace: `jsfb-walk.js` line 9 hard-codes
  `require('/home/hatch/workspace/bannon-2k26-clip-link/aurora/animation-toolchain-src/animation-toolchain/animation/tools/jsfb-append-lib')`.
  A re-run needs the VM (commands in §6). **No re-run is needed** — the decoded
  compact JSONs are already on main.
- Trivial counting note: the doc says UniverseData has "36 sections"; the landed
  JSON has 24 top-level `sections` keys + 13 `nested` keys = 37 entries because
  `f21` appears in both. Source had 36 sections (f0–f35); this is a presentation
  split, not a missing/extra decode.

## 2. Sdb — DECODED, verified on main, and independently re-verified at string level from the LIVE host

Report: `docs/2K26-SDB-DECODED.md`, blob SHA
`6d3520c5f7d0695182e9b3c644dfaf5b14c6824c` (full text downloaded and read).
PR #227, **closed, merged `true`, merged 2026-11-21T18:33:34Z, base `muse/web-upgrade`**,
head `muse/sdb-decrypted-strings`. Decoder found, not built: AuroraForge NT100 2.2.25
`sdb-container-2k26.js` (outer ChaCha20 + RotateCryptV9_9) + `sdb-2k26.js` inner codec.

Directory listing of `assets/data/wwe2k26-sdb/` on main (13 entries) — every file's
**size matches `_manifest.json` byte-for-byte**:

| File | Size (B) | Git blob SHA |
|---|---|---|
| `ARA.strings.json` | 11,679,952 | `b840be72a5f67163e238c0902b626aef9e7f53ee` |
| `ARA_Orion.strings.json` | 787,695 | `97de1b3842ce8793cdc22b3cf2801af16df16196` |
| `ENG.strings.json` | 8,548,195 | `811dea94a3993ea8a39f5fbc7468f0609a28c89c` |
| `ENG_Orion.strings.json` | 557,876 | `de6051bcb279372537624170338202b9393b87e5` |
| `FRA.strings.json` | 9,525,692 | `8d50704c35791cb05a28e18cbf43df1977750b70` |
| `FRA_Orion.strings.json` | 626,566 | `32a379048b77037b9cd5f903e3dc2501c06148b6` |
| `GER.strings.json` | 9,454,923 | `c9e1870a899a4302a39f9c625da4109d8ac9e824` |
| `GER_Orion.strings.json` | 629,934 | `002978e29e753fb38fd26ff98003704ba1d55fe5` |
| `ITA.strings.json` | 9,041,691 | `1f1f2b648ac4b505b9a3349ac060b8a5b6326f37` |
| `ITA_Orion.strings.json` | 600,714 | `116706800837173ee251556f06fe656b826a2783` |
| `SPA.strings.json` | 9,077,060 | `337dd68cf6c470a9bf6a4e6b1351b40f3d662ce3` |
| `SPA_Orion.strings.json` | 600,270 | `3c1b6f8b8d198a0161bc00cb9a7c9586fc46bcfb` |
| `_manifest.json` | 6,564 | `10b3a66bd1c3c19aa0e44e18be3bcd289995e525` |

Manifest (`_manifest.json`, read in full): `total_strings` **714,104**.
Re-summed by this lane: main DBs ARA/FRA/GER/ITA/SPA 112,344 each + ENG 112,310 =
674,030; six Orion DBs × 6,679 = 40,074; 674,030 + 40,074 = **714,104 ✓**.

Decoders on main: `tools/2k26-pull-tiers/sdb-container-2k26.js`
`712102b99783b21a2cd1b5800f2c4e22df3da820`,
`sdb-2k26.js` `714aac381d1dcc6506e9f75b0bd6aebf99fd6a35`,
driver `decode-sdb.js` `0ea239f121cd308c234f662fed25e73b9658481b`.

**Independent string-level check (this lane, from the live host — not from the doc):**
downloaded `http://132.145.194.139/bannon/assets/data/wwe2k26-sdb/ENG.strings.json`
(8,548,195 B, HTTP 200): **112,310 keys**; SHA-256
`49b46193e93afae339360b518ff7618c6a0ab38853bffbf77bb2833f84418400` — **exactly the
SHA-256 recorded for ENG in the repo manifest**. Spot checks: id `1172164990` →
"Finally The Rock has come back to your phone."; `1347023978` → "Spear",
`315326906` → "Suplex", `978258772` → "Sharpshooter". "Spear 16" and "F-5 1" do
**not** appear as exact strings. (Note: 4,561 ENG values do match a generic
`<name> <number>` pattern, e.g. "TARGET 8" — the gap is specifically the moveset
numbered names, not numbered strings in general.)
Live `_manifest.json` is byte-identical to the repo manifest; live
`wwe2k26-mygm-stars.json` is byte-identical to the repo file (45,863 chars).

**Not re-verified by this lane:** the other 11 `.strings.json` files' contents
(only ENG was downloaded live; the other 11 are verified by manifest size +
manifest SHA-256 records, not by recomputation — the MCP refuses files that
large for display and the raw download URL carries a redacted token). The
StarPhrases 63/63 join and the deterministic re-decode were **not re-run**;
they are PR #227's measured claims, and this lane spot-checked 1/63 (Rock)
end-to-end from the live file. PR #385 ("247 slots unmasked", merge #385,
2026-11-22 21:10 UTC, on web-upgrade) is a model-audit name join, not an Sdb
decode — moot for this question, as the prior lane found.

## 3. The contradiction, reconciled

The stale document is `docs/HANDOFF_2K26_100_PERCENT.md` (PR #376, **closed,
merged `true`, merged 2026-11-22T19:42:10Z, base `muse/web-upgrade`** — it is
**NOT on main**: `get_file_contents` on main fails "does not exist"; it exists
on `muse/web-upgrade`, blob SHA `271a9995aaa62e7925886b5141dba851a3e4694c`).
It was written 2026-11-22 ~13:45 ET from a baseline that predates / ignores the
two landings:

- §3 scores: Universe 1 — "`UniverseData.jsfb` 238 KB (bf02, Tier 0) missing";
  MyGM 1 — "stars/DCGs missing (bf02)"; Match types 1 — "per-type rule VALUES
  missing (`MatchCreatorTables.jsfb` 73 KB, bf02 Tier 0)"; Stables **0** —
  "`TeamsTable.jsfb` 14 KB missing (bf02 Tier 0)"; String DBs **0** —
  "12 extracted, 0 decoded — encrypted".
- §4/A1 orders "Tier 0 bf02 decodes (DO FIRST, on the VM)" as if unstarted.
- §4/A6 says Sdb "**0 decoded — encrypted**" and "no dialogue words exist anywhere".
- The handoff contains **0 mentions** of `docs/2K26-PULL-TIERS.md`,
  `docs/2K26-SDB-DECODED.md`, or "714,104".

`CHECKPOINT.md` on `muse/web-upgrade` repeats the same stale next step
("Batch A1 — Tier 0 bf02 decodes, on the VM").

**Timeline that explains it:** Tier 0 landed 2026-11-20, Sdb landed (PR #227)
2026-11-21 — both into `muse/web-upgrade`, and both are present on main at
`eb352e4` (verified above). The handoff (written 2026-11-22, merged 19:42 UTC)
was evidently drafted from the pre-landing baseline and never re-checked
against main before merge. **Fix: correct §3/§4 of the handoff + CHECKPOINT to
"decoded, in repo, wiring remains" — do not re-run the decodes.**

What the handoff gets RIGHT and is still true: §2 "Code (systems at score 2)
**0/28**, appended/live **0%**" — as a *wiring* statement. Decoding alone never
scored 2 in its own terms ("only after wiring + playability; decoding alone
does not score 2").

## 4. What is decoded, what is only wired / not wired, what remains

### Decoded (in repo, verified)
- All 8 Tier 0 bf02 files → compact JSONs (§1) + Tier 2–3 tables (§1).
- All 12 Sdb files (6 languages × main + Orion) → 714,104 strings (§2).
- MyGM star names (479) + Universe show names (29) come from the `.jsfb`
  decodes themselves and do **not** need Sdb.

### Wired / live (verified against the live host, §5)
- **Sdb: WIRED AND LIVE.** `tools/bricks-2k26/BANNON_SDB2K26.html` (main,
  SHA `5d0b485204f5a3504af8f78db59f9ee2d2adad1f`) is **appended** to the live
  `BANNON_v150.html` (9 hits incl. `STAR_PHRASES_FALLBACK` ×2, `getOrion` ×5,
  literal path `assets/data/wwe2k26-sdb/ENG.strings.json` ×1). It is lazy
  (`ensure()` first, loads nothing at boot, 8.5 MB ENG) with an embedded
  63-row StarPhrases fallback. `docs/DECRYPTED-WIRING.md` (2026-11-21) documents
  this wiring lane. The Sdb JSONs reach the live host through the literal-path
  scan in `tools/hosting/build_deploy_tree.py` (the brick's literal refs) —
  `assets/data/wwe2k26-sdb` is **not** in `WHOLE_DIRS`.
- **Tier 0: NOT WIRED, NOT LIVE.** `BANNON_2K26_TIER0` occurs **0 times** in
  the live `BANNON_v150.html`; scoped code search for
  `BANNON_2K26_TIER0 BANNON_v150` returns 0 hits on main. Older bricks
  (`BANNON_2K26_ENTRANCE`, `MATCHTYPES`, `MODES`, `CREATION`, `CHAMPIONSHIPS`,
  `UI`) **are** in the live build.
- **New gap found by this lane:** none of the three append scripts lists the
  Tier 0 brick — `tools/bricks-2k26/append_bricks.py` lists CHAMPIONSHIPS,
  CREATION_EXT, ENTRANCE, MATCHTYPES, MODES; `append_bricks_modes.py` lists
  HUDS, MODE_SCREENS, RENAMES, SETTINGS; `append_bricks_creation.py` lists
  CREATION only. **Running Batch A3 as written would still not append TIER0.**
  The append list must gain `BANNON_2K26_TIER0.html` first. Likewise the
  Tier 0 JSON dirs (`assets/creation`, `assets/modes`, `assets/matchtypes`)
  are in neither `WHOLE_DIRS` nor `SMALL_DIRS` in `build_deploy_tree.py`
  (the Tier 0 brick embeds its data inline, so it does not need them at
  runtime — but any future loader that fetches the JSONs by name would 404
  unless the dirs/paths are added to BOTH `build_deploy_tree.py` and
  `scripts/bundle_apk_assets.cjs`).
- `tools/harness/phone_play.cjs` exists on main, SHA
  `7868fab6c3bc6a47d3f2a1a2873b99fddce7ffbe` (matches the prior lane's claim).

### Still genuinely remaining
1. **Numbered move names** — "Spear 16", "F-5 1", "GTS 4" are NOT in the SDB
   (verified: absent from live ENG; doc: only 49/8,516 moveset display names
   appear as exact SDB strings). Composed at runtime or in another table
   (CAMMoveData / MotionParameter). Movesets lane owns that join.
2. **Team / belt-name hash joins** — TeamsTable/Belt tables carry hashes whose
   function is unknown; strings are now available but the join is open.
3. **MatchCreator definition hashes** — not FNV-1a-32 of known names (0/36
   tested, per pull-tiers doc); config-index → match-type mapping needs
   `GameTypeData.jsfb` (bf01, not extracted).
4. **UniverseData / MatchCreatorTables raw `.jsfb`** — VM-only inputs; no
   re-decode needed, but any *re*-decode or audit of the raw files needs §6.
5. **Tier 0 wiring** — append-list fix + append run + deploy + `phone_play`
   census (§6). Until then Universe / MyGM / Match types / Stables stay at
   their handoff scores for the *wiring* half, even though the *decode* half
   is done. A corrected score would be "values in repo, not wired/playable",
   not "missing".

## 5. Live-host check (this lane — VM status CHANGED)

`curl http://132.145.194.139/` → **200 in 0.29 s**;
`curl http://132.145.194.139/bannon/BANNON_v150.html` → **200 in 3.6 s,
5.4 MB downloaded** 2026-11-22 ~22:18 UTC. Prior lanes' `curl 000 / 15 s
timeout` is **no longer true from this sandbox right now** — the VM is
reachable at the time of this check. (No guarantee it stays up; re-check
before relying on it.)

| Live URL (`http://132.145.194.139/bannon/…`) | Result |
|---|---|
| `BANNON_v150.html` | 200, 5.4 MB; contains `BANNON_SDB2K26` (9×), `BANNON_2K26_ENTRANCE/MATCHTYPES/MODES/CREATION/CHAMPIONSHIPS/UI`; contains `BANNON_2K26_TIER0` **0×** |
| `assets/data/wwe2k26-sdb/_manifest.json` | **200**, 6,564 B, byte-identical to repo |
| `assets/data/wwe2k26-sdb/ENG.strings.json` | **200**, 8,548,195 B, SHA-256 = manifest value (§2) |
| `assets/modes/wwe2k26-mygm-stars.json` | **200**, byte-identical to repo |
| `assets/creation/wwe2k26-tier0-teams.json` | **404** (nginx) |
| `assets/modes/wwe2k26-universe-data.json` | **404** (nginx) |
| `assets/matchtypes/wwe2k26-match-creator-tables.json` | **404** (nginx) |

## 6. Exact VM commands (only if a re-decode or the wiring run is wanted)

Re-decodes are **not needed** — §1/§2 are already on main. These are for audit /
re-run only, on the Oracle VM (reachable now, §5), from a Bannon checkout:

```sh
# 0. Re-check the VM + disk first
curl -s -o /dev/null -w "%{http_code}\n" http://132.145.194.139/bannon/BANNON_v150.html
df -h /data

# 1. Tier 0 re-decode (one run per file; walker + lib are VM paths)
cd <bannon-checkout> && git checkout -b muse/tier0-bf02-decodes muse/web-upgrade
node tools/2k26-pull-tiers/jsfb-walk.js \
  /data/2k/extracted/2k26-subsets/bakedfile02/Universe/DataTables/UniverseData.jsfb \
  /tmp/UniverseData.walk.json
# repeat for Entrances/EntranceListData.jsfb, Entrances/SuperStarTronSetup.jsfb,
# Entrances/VictoryListData.jsfb, MatchCreator/MatchCreatorTables.jsfb,
# Stable/TeamsTable.jsfb, GMMode/stars.jsfb (+ GMMode/DCGs/)
node tools/2k26-pull-tiers/summarize.js <out.json>
node tools/2k26-pull-tiers/analyze-tier0.js
# Land as compact JSONs (same convention as assets/creation/wwe2k26-tier0-*.json);
# do NOT land raw walker output. PR vs muse/web-upgrade, CHECKPOINT.md first.

# 2. Sdb re-decode (reproduces the landed JSONs byte-for-byte, per the doc)
node tools/2k26-pull-tiers/decode-sdb.js \
  /data/2k/extracted/2k26-subsets/bakedfile03/Sdb/ <out-dir>

# 3. Tier 0 wiring (the actual remaining work) — add the brick to the append
# list FIRST (it is in none of the three scripts today), then run the append:
#   edit tools/bricks-2k26/append_bricks.py — add BANNON_2K26_TIER0.html
#   (to the same list as BANNON_2K26_MODES / ENTRANCE / MATCHTYPES)
python3 tools/bricks-2k26/append_bricks.py
python3 tools/bricks-2k26/append_bricks_modes.py
python3 tools/bricks-2k26/append_bricks_creation.py
# Deploy-tree check in BOTH tools/hosting/build_deploy_tree.py WHOLE_DIRS and
# scripts/bundle_apk_assets.cjs for any JSON loaded by name, then fresh census:
node tools/harness/phone_play.cjs --out <dir> \
  --url http://132.145.194.139/bannon/BANNON_v150.html
# save report.json; verify BANNON_2K26_TIER0 present in the served HTML and the
# Tier 0 JSONs no longer 404 before claiming any score moves.
```

## 7. What this lane did NOT verify (stated plainly)

- Contents of the other 11 `.strings.json` files (ENG only, §2; the rest rest on
  manifest sizes + recorded SHA-256s, not recomputation).
- The StarPhrases 63/63 join end-to-end (1/63 spot-checked live: Rock).
- The 49/8,516 moveset-display-name ratio in the SDB doc (only "Spear 16" /
  "F-5 1" absence was checked live).
- GameplayGroup / MotionParameterGroup beyond structural counts (74 / 11 sections).
- Whether `BANNON_SDB2K26`'s own PR merged vs was appended by another route —
  live presence in `BANNON_v150.html` is the verified fact; the PR number was
  not chased.
- `bundle_apk_assets.cjs` contents (only `build_deploy_tree.py` was read).

## Sources checked this lane

- `~/workspace/bannon-batch-A1-prep.md` (VM run sheet; tool SHAs confirmed)
- `~/workspace/bannon-100-a1-sdb-textures.md` (prior lane; its Tier 0 + Sdb
  DONE claims **confirmed** — every SHA and count it cited re-verified)
- `~/workspace/bannon-everything-wired-100.md` (§2 stale-label table confirmed;
  note its §4 is "what is now live", a different §4 from the handoff's)
- Live GitHub: main `eb352e4`, `muse/web-upgrade` `2ce41ce0`, PR #227 (merged
  2026-11-21), PR #376 (merged 2026-11-22), PR #385 (merge 2026-11-22, name join)
- Live host `132.145.194.139` via curl, 2026-11-22 ~22:18–22:25 UTC
