# Visual-check list — four Western Heart PRs (for the Bannon chat)

**Verified live via GitHub, 2026-11-22 ~14:55 EST (mhvnsnt/western-heart).**
Owner direction 2026-11-22: these four PRs are already answered and covered — **do NOT re-ask him for a call on them**. The KoC2 files and other raw landings made it to whatever repo they're supposed to go to. What he wants to know is only: **what exactly does he need to visually check for, to merge them?**

No reviews and no comments on any of the four PRs (verified: 0 reviews, 0 comments each). The outstanding gate on each is Mars's visual check, as each PR body itself says ("Mars reviews before merge" / "No merges without Mars's visual check" / "DO NOT MERGE without the owner's call" on #1820 — the call itself is already given; the check is what's left).

One shared blocker to know about first: the `instruction-gate` check (AGENTS.md law 15, "Lock the method" — the PR body must prove the owner's named method was used) is **failing on the head runs of #1817, #1818 and #1814**. #1817 and #1818 show `mergeable_state: blocked`. #1820's latest instruction-gate run **passes** and its `mergeable_state` is `clean`. Everything else is green on all four (game-unit-tests, pr-safety-guard, material-gate, rig-guard, deletion-guard, canon-names, menu-touch-e2e, etc. — 13/14 pass on each of #1817/#1818/#1814, 16/17 on #1820 with only an older superseded run failing). The instruction-gate failure is a PR-body wording fix (add the method/proof sections, as #1820 has), **not** a content re-decision and not a reason to re-open the content.

---

## #1817 — VM sweep: WWE WrestleMania XIX (disc, extraction, w7, tools)

- **Link:** https://github.com/mhvnsnt/western-heart/pull/1817
- **State:** open, not merged. Branch `muse/vm-sweep-wmxix-2026-11-21`, head `be0803cd2ab0`, base `main`. Created 2026-11-21 18:06 UTC.
- **Size:** 7 commits, 1,576 changed files, +129,611 lines. `mergeable_state: blocked` (instruction-gate, see above).

### What is actually in it (verified)

- `teardown/wwe-wrestlemania-xix/disc/` — WWE WrestleMania XIX (USA).rvz, **1,149,575,108 B**, SHA-256 `0fd3540dbf053dfee0fc76ef51ec5ee617cf9ce667e2675ff43e9ce5f1e16f82`, in **12 × 99 MB pieces** (`.part000`–`.part011`) + `MANIFEST.tsv` + `PIECES.sha256` + `README.md`. The plain .iso (1,459,978,240 B) was deleted from the VM after dolphin-tool proved the RVZ decompresses to a byte-identical ISO (SHA-256 `b84472a45f66c2ea968f18a4fec7b9abf44b0f1c6fd834e8727332f054e8fcb0`).
- `teardown/wwe-wrestlemania-xix/extracted/` — **1,495 extracted disc files**, verified NOT already in the repo by blob hash (duplicates were deleted from the VM instead of re-pushed). Top level verified on the branch: `main.dol`, `Entrance/`, `bg/`, `menu/`, `model/`, `motion/`, `ringmotion/`, `viewer/`, `paint_tool/`, `com_dt.mpc`, `static.mpc`, `static_jp.mpc`, `nowload.tex`, `opening.bnr`, `pass8.tpl`, `ringmotion.txt`, `system.cfg`, `viewlist.txt`.
- `teardown/wwe-wrestlemania-xix/w7/` — 10 files: RAM dumps (`mem1_match.bin`, `mem1_title.bin`), Dolphin DTM inputs (`nav1–nav4.dtm`, `obs1.dtm`), probe logs (`dump_match.log`, `obs1_rsp.log`, `probe_result.log`).
- `teardown/wwe-wrestlemania-xix/tools/wit/` — Wiimms ISO Tools v3.05a (`wit.tar.gz` + extracted dir).
- `teardown/wmxix/tools/` — 5 w6 scripts (`w6_probe.py`, `w6_push.sh`, `w6_runfind.py`, `w6_runfind2.py`, `w6_runfind3.py`).
- `teardown/wwe-wrestlemania-xix/work/` — 20 entries: 8 screenshots + 12 logs/disassembly dumps.

### What he should actually look at

1. **The disc manifest** — open `teardown/wwe-wrestlemania-xix/disc/MANIFEST.tsv` on the PR. Confirm one line: the RVZ, 1,149,575,108 bytes, 12 pieces, SHA-256 `0fd3540d…f82`. Then confirm all 12 pieces `.part000`–`.part011` are listed in the Files tab. A missing middle piece is the only silent failure mode here.
2. **The boot screenshots** — open the 8 PNGs in `teardown/wwe-wrestlemania-xix/work/`: `dolphin-boot-45s.png`, `dolphin-boot-90s.png`, `dolphin-debug-40s.png`, `dolphin-main.png`, `dolphin-main2.png`, `w7-gdb-smoke.png`, `w7-gdbA.png`, `w7-gdbB.png`. These are the visual proof the disc actually boots in Dolphin.
3. **The extracted tree (spot-check, not a full read)** — open `teardown/wwe-wrestlemania-xix/extracted/` and confirm `main.dol` is there, plus the `Entrance/` (`entpac.mpq`), `bg/` (`.ymg`/`.tex`), `model/` and `motion/` folders. That is the whole WMXIX moveset/animation source the Western Heart lane works from.

### Pass

- All 12 disc pieces present; MANIFEST line matches size + SHA-256 above.
- Screenshots show a booted game (title screen / match), not a black screen or a Dolphin error.
- `main.dol` + `Entrance/` + `bg/` + `model/` + `motion/` all present under `extracted/`.

### Block

- Any disc piece missing (`.part000`–`.part011` incomplete), or a reassembly SHA-256 that does not match `0fd3540d…f82`.
- Boot screenshots black / error / no game visible.
- `main.dol` or the `model/`/`motion/` folders absent from `extracted/`.
- `instruction-gate` still failing at merge time (PR-body method section — fix the body, do not re-decide the content).

---

## #1818 — VM sweep: TNA Impact PS2 (3.5 GB rar, split)

- **Link:** https://github.com/mhvnsnt/western-heart/pull/1818
- **State:** open, not merged. Branch `muse/vm-sweep-tna-2026-11-21`, head `56c358a910aa`, base `main`. Created 2026-11-21 18:07 UTC.
- **Size:** 18 commits, 39 changed files, +47 lines. `mergeable_state: blocked` (instruction-gate, see above).

### What is actually in it (verified)

- `teardown/tna-impact/tna-impact-ps2.rar` — **3,516,743,481 B**, SHA-256 `edc27224e45e168969125c5644bfb42ef5b445cdc1294423a02644304dcdd9b7`, in **36 × 99 MB pieces** (`.part000`–`.part035`) + `MANIFEST.tsv` + `PIECES.sha256` + `README.md`. Reassembly: `cat tna-impact-ps2.rar.part* > tna-impact-ps2.rar`, verify vs MANIFEST SHA-256.
- Verification claimed in the PR body (already done on the VM): every batch gitleaks-clean and verified on origin before the next; first/middle/last piece hashes re-checked against the rar on disk after the final push; source rar deleted from the VM only after verification.
- **This PR is the raw archive only — no extracted TNA files, no gameplay screenshots.** Do not expect an extraction tree or a boot shot in this PR; those come later.

### What he should actually look at

1. **The manifest** — open `teardown/tna-impact/MANIFEST.tsv`. Confirm one line: the rar, 3,516,743,481 bytes, 36 pieces, SHA-256 `edc27224…b7`. Then confirm all 36 pieces `.part000`–`.part035` are in the Files tab.
2. **The README** — open `teardown/tna-impact/README.md` (6 lines): confirms it is the PS2 game, single RAR, for the emulator hub.
3. **(Optional, strongest check)** — download first/middle/last pieces, `cat` them in order with the rest, SHA-256 the reassembled rar against `edc27224…b7`. The PR body says this was already done on the VM; re-doing it is the visual/real proof, not a re-decision.

### Pass

- All 36 pieces present; MANIFEST line matches size + SHA-256 above.
- Reassembled rar hashes to `edc27224…b7` (if he re-checks it).

### Block

- Any piece missing, or a reassembly SHA-256 mismatch.
- `instruction-gate` still failing at merge time (PR-body method section — fix the body, do not re-decide the content).

### Bannon follow-up (separate from this merge — do not hold #1818 on it)

- **Verified 2026-11-22: `teardown/tna-impact` does NOT exist in mhvnsnt/Bannon** (main head `eb352e4` — path lookup fails). So the TNA rar is not in Bannon yet. After #1818 merges to Western Heart, the same 36 pieces + `MANIFEST.tsv` + `PIECES.sha256` + `README.md` still need to be copied into Bannon as its own branch → PR. Merging #1818 here does not land it in Bannon.

---

## #1814 — Land KoC2 raw files (ISOs, extracts, kactusken v0.2)

- **Link:** https://github.com/mhvnsnt/western-heart/pull/1814
- **State:** open, not merged. Branch `muse/koc2-raw`, head `22bbad2c77c1`, base `main`. Created 2026-11-21 11:44 UTC.
- **Size:** **103 commits** (PR body says 89 — stale count; the head SHA matches, 14 more raw-landing commits followed), **81,672 files**. GitHub cannot render the file list for this PR — `get_files` returns "failed to get pull request files: Server Error: Sorry, this diff is taking too long to generate." **Do not try to check this PR in the Files tab; check it via directory listings and manifests.**

### What is actually in it (verified)

**Raw ISOs — `raw/king-of-colosseum-2/` (each split into 47 × 99 MB pieces, each with a `.manifest.json` next to its pieces; reassembly `cat <name>.part* > <name>`, verify SHA-256 vs manifest):**

| Pack | Path | SHA-256 |
|---|---|---|
| JP original ISO | `raw/king-of-colosseum-2/jp/King-of-Colosseum-II-Japan.iso` (47 pieces) | `7daa1f8c950272f24e9888d26338645fdbac1974da8dbf43b30c0042ceed0511` |
| kactusken v0.2 English ISO | `raw/king-of-colosseum-2/kactusken-v0.2/kactusken-v0.2-english.iso` (47 pieces) | `8184f07ac7559d1e1f5fd3695e7a308ded33688281a32433028fed3f41c5327d` |
| Our M2 English ISO | `raw/king-of-colosseum-2/english/King-of-Colosseum-II-English.iso` (47 pieces) | `e3febfb18878c1c0256e90e4e1bcadee66bfd6b0650739e924a4f5f4c2c398fc` |
| Our M3 hybrid JP/EN ISO | `raw/king-of-colosseum-2/hybrid/King-of-Colosseum-II-Hybrid-JP-EN.iso` (47 pieces) | `4519330547d1974a7f5a40cb4731885a86522129dad6d063e6803c836a082d5c` |

- `raw/king-of-colosseum-2/jp/` also holds the extracted ISO filesystem (`iso/`), the extracted archives (`kc2fire000/`, `kc2fire001/`, `kc2fireafs/`, `kc2firemvs/`, `modules/`), per-archive SHA-256 manifests (`MANIFEST-kc2fire000/001/afs/mvs/modules.txt`), and extraction logs. `raw/king-of-colosseum-2/hybrid/` also holds the hybrid `KC2FIRE-hybrid.000` (split + manifest). `raw/king-of-colosseum-2/kactusken-v0.2/` holds the v0.2 patch zip + xdelta patches + `extracted-english/` (**11,256 files**: 5,524 + 5,732 across two commits) + `review/` + `build/` outputs. `raw/king-of-colosseum-2/ps2/` holds the PS2 BIOS (`ps2-bios-official.zip`, `scph39001.bin` / `.MEC` / `.NVM` memcards).
- **Decoded data — `teardown/king-of-colosseum-2/`** (from the earlier Lane E teardown, PR #1770's branch, which this branch extends): full extraction — KC2FIRE.001 (16,017 files), KC2FIRE.000 (7,519), KC2FIRE.MVS (16,660), KC2FIRE.AFS (9,003 named audio/video), MODULES.BIN (15); Spike container format + custom LZSS variant reverse-engineered (all 20,182 compressed files decode to exactly their catalogued sizes); parsed data in `data/` (363-wrestler roster, music table, commentary script, AFS file-ID header, threshold tables, grade grids, `koc2-strings.json`, `koc2-roster-fixed.json`, `koc2-roster-romanized.json`); `indexes/` per-archive index CSVs; `tools/` (including `koc2_lang_toggle.py` for the hybrid); `work/` (02010/02008/01999 translations — 4,018 + 3,019 + 1,733 fields — and rebuild manifests); `VERIFY-LOG.md`, `LANE-E-WORKLOG.md`, format docs (`FILE-02010-FORMAT.md`, `MOVESET-FORMAT.md`, `MVS-FORMAT.md`).
- Checkpoints claimed PASS in the PR body: P1 / P2 / P2bc / P3 / P4E / P4H, with repo-downloaded pieces SHA-256-matched against local ranges. Freed 38.7 GB total (35.9 GB local, 2.8 GB VM `/data/koc2`). VM ISOs stay live until the repo-player browser verification passes (Phase 5, running at the time).

### What he should actually look at

1. **The raw README** — open `raw/king-of-colosseum-2/README.md`. It lists all four ISO SHAs in one place (table above). Confirm the four SHAs match the table.
2. **The four ISO manifests** — open each `*.iso.manifest.json` next to its 47 pieces (`jp/`, `kactusken-v0.2/`, `english/`, `hybrid/`). Confirm 47 pieces each (`.part000`–`.part046`) and that the manifest SHA matches the README SHA for that ISO.
3. **The boot proof** — the M3 proof shot `m3-v02-boot1` (kactusken v0.2 boot), commit `ecc3c242` ("KoC2 M3: proof shot m3-v02-boot1"). Open that commit's shot: the English build must show the game actually booting in English. (Note: one screenshot blob was removed in commit `2a8cfed5` because the connector double-base64-encoded it — the PNG "stays local until a binary-capable route exists." If the boot shot is not viewable on GitHub, that is a known gap, not a missing proof — check it locally, not on the PR page.)
4. **The verify log** — open `teardown/king-of-colosseum-2/VERIFY-LOG.md` and confirm checkpoints P1/P2/P2bc/P3/P4E/P4H all read PASS.
5. **The decoded-data spot-check** — open `teardown/king-of-colosseum-2/data/koc2-roster-fixed.json` (363-wrestler roster) and `data/koc2-strings.json`. Confirm they open as real parsed data, not empty files.

### Pass

- All four ISOs: 47 pieces each present, manifest SHA matches the README SHA.
- Boot shot shows the English build booting.
- VERIFY-LOG checkpoints all PASS.
- Roster/strings JSONs are real, populated data.

### Block

- Any ISO with missing pieces or a manifest SHA that does not match its README SHA.
- Boot shot missing / shows a crash or a Japanese-only boot where English was claimed.
- Any VERIFY-LOG checkpoint reading FAIL.
- `instruction-gate` still failing at merge time (PR-body method section — fix the body, do not re-decide the content).
- Do not block on the Files tab failing to load — that is GitHub's diff limit on an 81,672-file PR, not a problem with the PR.

---

## #1820 — Lane F model audit: wire Chordz / Scimitar / Cornerstone ladders; correct stale "missing model" claims

- **Link:** https://github.com/mhvnsnt/western-heart/pull/1820
- **State:** open, not merged. Branch `lane-f-model-audit`, head `8eb1a301e932`, base `main`. Created 2026-11-22 01:31 UTC, updated 2026-11-22 08:18 UTC.
- **Size:** 7 commits, 7 changed files, +120 / −30 lines. `mergeable_state: clean`. Latest `instruction-gate` run **passes** (one older run failed; superseded). This is the only one of the four with no failing head check.

### What is actually in it (verified from the diff)

- `game/js/attires.js` — **new ladders** (diff-verified, first entry = current default in every ladder, **no default changes**):
  - `chordz`: Attire 1 · Emo Guitarist (Tripo) — Tripo only, no classic exists.
  - `scimitar`: Attire 1 · Scimitar (Tripo) + Attire 2 · Classic (Shaheen source model).
  - `ryuji-rock` (**this is Cornerstone** — the ladder label reads "ATTIRE 1 · CORNERSTONE (TRIPO)"): Attire 1 · Cornerstone (Tripo, rigged) + Attire 2 · Tripo Source (unrigged).
  - **Removes the duplicate `negativo` key** — the first entry was stale (Attire 2 marked `pending: true` although both rigged builds are on main); the PR body says the second entry already wins at runtime, so removal changes no behaviour.
- `game/js/assets.js` — two new MODEL_URLS keys: `scimitar-classic` → `assets/models/scimitar.glb`, `ryuji-rock-source` → `roster/ryuji-rock/attires/attire1/model.glb`. No quarantined keys involved.
- `roster/chordz/ATTIRE-SLOTS.md`, `roster/scimitar/ATTIRE-SLOTS.md`, `roster/ryuji-rock/ATTIRE-SLOTS.md` — new slot maps (Tripo UUID, size, blob SHA).
- `roster/TRIPO-REGISTRY.md` — owner-queue rows corrected (Dio / Bruno / Scimitar / Negativo / Yukihyo / Chordz HAVE models) + the standing rule added to the law section: **never claim a fighter's model is missing without checking Tripo pulls, URL-uploaded GLBs, and Ash Lane first** (owner correction 2026-11-21 ~20:02 EST).
- `game/assets/models/MODEL-STATUS.md` — stale "No model in repo" list fixed: SCIMITAR / DIO / BRUNO / YUKIHYŌ / CHORDZ removed; KUTZ / REALIZZT stay.
- **Audit finding (in the PR body):** roster is 85 entries in `game/js/roster-full.js`; every one of the 83 model keys resolves in MODEL_URLS. Genuinely missing (all three sources checked — Tripo pulls, URL-uploaded GLBs, Ash Lane): **Byou, Ryuji (bare id — hidden by owner ruling #6 as Cornerstone's same-body hybrid), Kutz, Realizzt — NOT wired here, nothing to wire.** Found but wrongly listed as missing: Dio, Bruno, Scimitar, Negativo, Yukihyo, Chordz — all have owner Tripo models on main since 2026-10-22.

### What he should actually look at (in the game, not just the diff)

1. **The character picker** — open the roster picker on the PR branch build. Confirm **Chordz, Scimitar and Cornerstone (ryuji-rock) now appear as selectable fighters** with their attire ladders. Before this PR the picker never offered them (MODEL_URLS keys + roster defaults existed, but no ladder, so they were invisible).
2. **Each ladder, one by one:**
   - **Chordz** — 1 attire: Emo Guitarist (Tripo). Model loads, no blank/missing-model.
   - **Scimitar** — Attire 1 Tripo (default), Attire 2 Classic (Shaheen base). Switching attires swaps the model.
   - **Cornerstone (ryuji-rock)** — Attire 1 Tripo rigged (default), Attire 2 unrigged Tripo source.
3. **Defaults unchanged** — in each ladder the first entry must still be the same default the fighter already had. If any fighter's default model changed, that is a regression, not this PR.
4. **Negativo — check this one specifically.** The PR removes a duplicate `negativo` key. Open the picker, select Negativo, and confirm Attire 1 (red eye glow) and Attire 2 "Before the Trials" (white eye glow, parked/pending) are **both still there**. If Negativo lost its ladder or an attire in the picker, that is a block — the PR body claims removal changes no behaviour, and the picker is where that claim is proven.
5. **The corrected lists (text check)** — open `game/assets/models/MODEL-STATUS.md` and `roster/TRIPO-REGISTRY.md` on the branch: SCIMITAR / DIO / BRUNO / YUKIHYŌ / CHORDZ must be out of the "No model" list; KUTZ / REALIZZT must still be in it; only Panda / Kuma / Jin-EM / Ogre / Law / Gon remain queued in the registry.

### Pass

- Chordz, Scimitar and Cornerstone all selectable in the picker; all three models load; attires switch.
- Defaults unchanged on all three.
- Negativo's ladder intact (both attires present).
- No other fighter's ladder changed; no other fighter regressed in the picker.
- Corrected lists read as above.

### Block

- Any of the three missing from the picker, or a model failing to load / blank.
- A default changed on any ladder.
- Negativo lost an attire or disappeared from the picker.
- Any other fighter's ladder changed or regressed.
- Do NOT block on Byou / Ryuji / Kutz / Realizzt having no model — the audit verified all three sources and there is nothing to wire for them. Their source hunt (Kutz/Realizzt) belongs to the Xbox teardown pull lane, not this PR.

---

## Merge order (suggested, not a re-decision)

1. **#1820 first** — smallest (7 files), clean merge state, only head check passing. In-game picker check is the whole gate.
2. **#1817, then #1818** — raw landings; manifest + piece-count + screenshot checks. Fix the instruction-gate PR-body sections first so `mergeable_state` clears.
3. **#1814 last** — biggest (81,672 files); check via manifests/README/verify-log, not the Files tab. Same instruction-gate body fix first.
4. **After #1818 merges:** copy the TNA rar pieces + manifests into **Bannon** (`teardown/tna-impact/`) as its own branch → PR — verified not there yet as of 2026-11-22.
