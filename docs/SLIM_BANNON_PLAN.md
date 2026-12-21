# Slim BANNON plan (boss order 2026-12-14)

Boss: repos can all be public for Actions/smooth work, live build on,
finish the slim plan so new work can land — the Bannon repo is too big
to take pushes. **No rewriting the big repo's history without the
boss's yes.** Main chat has flipped Bannon/XXXSL/etc public (per parent
handoff 2026-12-14); this plan is the local blueprint the browser/
Actions lane executes.

## Why it's stuck (size math, verified numbers only)

- `mhvnsnt/Bannon`: **101.58 GB** verified in triage 2026-12-12 (over
  GitHub's 100 GB repo limit — pushes of new bulk fail, #715 videos
  hard-blocked: 87/127 files pushed, 34 could not push). Boss figure
  150–160 GB: **unverified** — connector returns no repo size
  (UNPACKED_RETAIL_QUEUE.md). Either way: 20–30× GitHub's recommended
  <5 GB, 100× the ideal <1 GB. Single-file push cap is 100 MB.
- Where the weight is (UNPACKED_RETAIL_QUEUE.md, sampled/manifest):
  - `alt-sources/` whole retail installs ~**27.5 GB** packed split
    pieces (Overgrowth 8.1, Fire Pro 5.1, wwe2k22 5.7, wwe2k19 2.7,
    Human Fall Flat 2.3, Gang Beasts 1.3, Trauma 1.2, Wrestling
    Empire 0.41, Toribash 0.40 GB) — game references none of it.
  - Wrestler libraries extracted but mostly unwired: `models/2k26/`
    238 dirs (sample cm_punk 15 GLB = 140.98 MB → tens of GB alone),
    `models/2k19/` 44 dirs (sample edge 24 GLB = 246.05 MB).
  - Clips: `moves/2k26/clips-animit/` ≥1,000 files ≥684.15 MB
    (listing capped, true size higher), `moves/clips/` ≥187.53 MB,
    `clips-animit-retargeted/` ≥155.1 MB with **0 refs**.
  - `assets/2k19-packs/` 825.6 MB packed, `retargeted-2k26rig/`
    382.5 MB unwired, `2k26-raw/` 686.6 MB, audio 412.3 + 70.7 MB
    with 4 refs, creation 128.18 MB / 2,122 files with 38 refs.
  - Playable-pack manifest (27 bundler dirs): 4,870 files /
    **1,312.00 MB listed, understated** (both clip dirs truncated at
    the 1,000-entry cap) — bannon-pack-manifest/SUMMARY.md.
- What actually plays today (local pack, measured 2026-12-14):
  `bannon-pack/assets` **345 MB** (models 198, reference 96, moves 48,
  rest ~3) + game HTML ~12 MB. That is the slim core. Everything
  above it is library/archive weight the live game doesn't load.

## The slim shape (no history rewrite)

Bannon stays as the **archive/source repo** — untouched history, no
force-push, no filter-repo without the boss's yes. New work lands in
small repos that can actually take pushes and run Actions:

| Repo | Role | Size budget | What goes there |
|---|---|---|---|
| `mhvnsnt/Bannon` (public now) | Archive + source of truth for extracted retail, docs, law pack | Frozen bulk; text/small commits only | AGENTS.md + LOOK_FIX_PROVE_RULE, handoffs, audits, manifests. No new bulk binaries. |
| `mhvnsnt/Bannon-play` (public, Pages live) | **The live build** — phone-playable, boss's link | **< ~900 MB** (Pages site cap ~1 GiB) | index/mspawn HTML (~12 MB), wired roster (92 models, deduped), arena kit, audience, weapons, clips actually fetched (jgz), vendor/ring/js/portraits. Only what the game loads same-origin. |
| `mhvnsnt/Bannon-clips` (new, public) | Move-clip library | <5 GB, split again if needed | `moves/clips` full set, `clips-animit` + retargeted, pairs, maps/indexes. Game fetches by raw URL (public = works) or pack step copies the wired subset into Bannon-play. |
| `mhvnsnt/Bannon-models-2k` (new, public) | 2K wrestler/creation library | <5 GB per repo; shard by game (2k26 / 2k19) if over | 238 2k26 dirs, 44 2k19 dirs, creation 736 GLB, retargeted-2k26rig. Wiring sweep promotes chosen wrestlers into Bannon-play. |
| `mhvnsnt/Bannon-retail-archive` (new, public) | Packed retail installs | Chunk-store pattern (parts + MANIFEST + REASSEMBLE, byte-verified) | alt-sources ~27.5 GB, 2k19-packs, 2k26-raw. Extraction happens here/in Actions, wired output moves up — archive itself never ships in the game. |
| Sibling per #710 registry | Future video packs (#715 remainder) | <5 GB | The 34 unpushable video files + future captures; never into Bannon again. |

Rules that keep it slim:
- **Wired-or-it-doesn't-ship:** Bannon-play only carries assets with a
  code reference or a builder catalog card. 15 dead twins, SOMBRA_NEGRA
  (20.7 MB unrigged), STICKUP_HQ (81.8 MB → v3 868 KB or compressed)
  come out of the pack (named deletions, read back before commit).
- **Clips ship gzipped** (`.jgz`): bundler math 946 clips 257 MB →
  ~22 MB; clips-animit 207.5 MB → ~19 MB. Literal-named stay plain.
- **One wrestler = one promoted set**, not 15 GLB/141 MB per dir:
  wiring sweep picks the in-ring GLB + attire, rest stays in library.
- **Add-only, deletions named.** Slimming = stop adding bulk to
  Bannon + promote subsets out; nothing is deleted from Bannon to
  "make room" and history is never rewritten without the boss's yes.

## Pack via Actions now that repos are public

Public changes everything that was blocked on 2026-12-14 morning:
- **Actions minutes:** public repos get free standard-runner minutes —
  the private-repo billing/spending-limit block that killed
  `pack-backup.yml` (#719, job never started) no longer applies to
  public Bannon/Bannon-play. Re-run that workflow first as the smoke
  test.
- **Raw fallback works:** game fetches `assets/...` same-origin, then
  raw.githubusercontent.com — private repo refused, public serves.
  Unpacked-but-unwired library assets can stream from Bannon/
  Bannon-clips/Bannon-models-2k while the wired subset packs local.
- **No PAT/passkey needed for reads:** pack workflow in Bannon-play
  can `curl` public raw files from Bannon (no token, no tap). Cross-
  repo *writes* still need a token — avoid them; each repo's workflow
  writes only to itself.
- **Pages on Bannon itself** becomes available (public) — optional
  mirror; Bannon-play stays the boss's live link either way.

Pack pipeline (Actions, replaces file-by-file browser batches):
1. `pack.yml` in Bannon-play (manual + on push): read pack manifest
   (bundler dir list + wired-model list + clip batches), fetch each
   file from public Bannon raw, gzip clips to `.jgz`, verify counts/
   sizes vs manifest, commit to Bannon-play, Pages deploys.
2. Census job in Bannon (public): full tree walk beyond the
   1,000-entry contents cap (git ls-tree in Actions) → true clip
   counts, true repo size (settles 101 vs 150–160 GB), uncapped
   manifest committed as text.
3. Extraction jobs in Bannon-retail-archive: reassemble split parts,
   unpack (2k28 zip 72.78 MB first per queue), inventory, publish
   extracted subsets to Bannon-clips / Bannon-models-2k via release
   assets or same-repo branches — wired output only moves up.
4. Verify job: headless load of the live build, screenshot the match
   (look-fix-prove), fail the run if MODEL UNAVAILABLE / black canvas
   / placeholder crowd. Proof shot attached to the run + handoff.

Browser route stays for what Actions can't do (settings flips, Pages
enable, boss-eye proof) — signed-in session only, no taps, plain
Allow OK, passkey never.

## Order of work

1. Smoke-test Actions on public Bannon (re-run pack-backup #719) +
   census job (true size/counts). 
2. Land LOOK_FIX_PROVE_RULE.md into Bannon AGENTS.md + handoffs.
3. Bannon-play pack.yml fetching from public Bannon; retire manual
   zip batches; combined proof load (weapons+gameplay+clips).
4. Create Bannon-clips + Bannon-models-2k; move clip/model libraries
   by Actions fetch (add-only; Bannon copies stay until verified,
   then boss decides on cleanup — no silent deletion).
5. Bannon-retail-archive for alt-sources/2k19-packs/2k26-raw;
   extraction queue per UNPACKED_RETAIL_QUEUE.md (moves first).
6. #715 videos → sibling repo; #628/#631 lanes land in the slim repos
   where pushes work (ANIMFIX collision resolved first, proof video,
   boss eye — unchanged gates).
7. Ongoing: every new asset enters through library → wiring → pack,
   never bulk into Bannon. Disk sweep keeps local copies deleted
   after repo verification.

## Open boss calls (not blockers for steps 1–3)

- History rewrite of Bannon: **not without his yes** — plan works
  without it.
- #634 hold-vs-merge, #715 partial-accept, 76 extra motions,
  GitHub billing/spending limit (moot for public Actions; private
  leftovers only).
