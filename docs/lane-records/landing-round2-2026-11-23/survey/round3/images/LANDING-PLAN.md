# Landing Plan — Round 3 Survey S2: ALL IMAGES (arcade half)

Survey date: 2026-11-23 ~23:12–23:31 EST. READ-ONLY survey; nothing was pushed,
merged, deleted, or modified. Manifest: `manifest.tsv` in this directory
(2,234 rows: src path, size, sha256, dest-or-dupe, verdict, notes).

Repo heads verified at survey time (via API): Bannon main `882ed15b30`
(moved from `ae60ccf895` during the survey), `muse/web-upgrade` `c5b5d1ab63`,
`muse/wrestling-arcade` `14f9b18a7e`. All trees fetched `truncated: false`.
API calls used by this survey: ~20 (5 subtree fetches, 6 manifest-blob
cross-checks, 2 rate checks). Rate at end: ~2,000 remaining (reset 23:24 EST
window; the Bannon sweep shares the budget — this lane stayed frugal).

## Headline: the 418 reversal is MOOT — all 418 are already in the repo

Mars's round-3 order reversed round 2's SKIP on the 418 v2 headshot/portrait
JPGs ("land them too"). Re-verified against CURRENT heads, the answer is:
**DUPE 418/418, LAND 0** — every one of the 418 bytes already sits in the repo
as a plain JPG, because round-2's G3 + G4 landings put them there after S1's
survey. S1's proof re-verified exactly (see §1), and the G3/G4 landings
superseded the "land the re-encodes" conclusion.

What the 418 actually are (proven by git blob SHA, not by name):

| v2 subset | S1 verdict | Now in repo as plain JPG | Path |
|---|---|---|---|
| 196 files | byte-identical to `.b64` originals | VPW2 head renders (G4) | `moveset-creator/vpw2-renders/renders/*-head.jpg` (+ `*-portrait.jpg`) |
| 222 files | smaller re-encodes (median 73%) | KoC2 headshots (G3) | `moveset-creator/koc2-renders/headshots/*.jpg`, `portraits/*.jpg` |

The v2 app's headshot set is a MIX: 196 files from the VPW2 head renders
(= the `.b64` originals) + 222 from the KoC2 headshots. Both source sets
landed in round 2 (G3 #503, G4 #525). Local byte-comparison confirms it
(e.g. v2 `app/headshots/2-trainee.jpg` ≡ `creator-koc2-renders/headshots/2-trainee.jpg`;
v2 `app/headshots/abdullah-the-butcher.jpg` ≡
`creator-vpw2-renders/renders/abdullah-the-butcher-head.jpg`).

The ONLY headshot/portrait JPGs not in the repo are the 24 features/v91
third-encode portraits (12 unique files, features ≡ v91 byte-for-byte) —
those LAND (group F, 12 files).

## Verdict totals

| Verdict | Files | Size | Meaning |
|--------:|-----:|-----:|---------|
| **LAND** | 331 | 80.6 MB | Genuinely new; push per §4 (2 PRs) |
| **DUPE** | 1,850 | 42.3 MB | Content already in repo (or byte-identical local copy); list only, do not re-push |
| **HOLD** | 50 | 15.8 MB | Held with reason; do not land now |
| **SKIP** | 3 | 0.02 MB | Blank/failed captures; no value |
| **Total inventoried** | **2,234** | **138.7 MB** | |

Scan coverage: 20,184 images/videos (1,931 MB) found across arcade-side
workdirs; 16,171 were already in round-2 manifests (landed / same / Drive /
hold / skip — see §6 for the accounting); 4,013 were NOT in any round-2
manifest (879.5 MB at scan time). Of those 4,013, 711 are covered by manifest
rows below (+92 fight-move files that appeared during the survey as the
retargeter kept rendering), and 3,302 are group-noted only (§7 Bannon-half,
§8 out-of-scope/system/regenerable).

## Groups

| Group | Source | Files | Size | Verdicts |
|---|---|---:|---:|---|
| A | v2 418 (`moveset-creator-v2/app/headshots+portraits/`) | 418 | 4.0 MB | DUPE 418 |
| B | switcher 418 (`moveset-creator-switcher/app/…`) | 418 | 4.0 MB | DUPE 418 (local ≡ v2) |
| C | app-copy 418 (`preview-clips/app-copy/app/…`) | 418 | 4.0 MB | DUPE 418 (local ≡ v2) |
| D | app-copy arena textures (42) | 42 | 5.6 MB | DUPE 42 (≡ G1-landed blobs) |
| E | live-images 418 (`arcade-handoffs-2026-11-22/live-images/`) | 418 | 4.7 MB | DUPE 418 (≡ `.b64` + plain JPGs) |
| F | features/v91 portraits (24) | 24 | 0.3 MB | **LAND 12** (features), DUPE 12 (v91 ≡ features) |
| G | fight-move (`arcade-fight-move-2k26/`) | 268 | 67.6 MB | **LAND 250**, DUPE 18 |
| H | preview-clips shots (38) | 38 | 10.5 MB | **LAND 34**, DUPE 1, SKIP 3 |
| I | arena-textures renders (29) | 29 | 9.4 MB | HOLD 29 (re-brand) |
| J | ppp-visuals (15) + ppp-verify-dl (2) | 17 | 5.8 MB | HOLD 17 (PPP decision) |
| K | concretedragon-itch screenshots (3) | 3 | 0.3 MB | HOLD 3 (paused program) |
| L | hidden-25 photos (25) + photos.json | 26 | 5.0 MB | **LAND 26** |
| M | console-screenshots (9) | 9 | 1.1 MB | **LAND 9** |
| N | browser_downloads Tekken 3 (1) | 1 | 0.3 MB | HOLD 1 (no home) |
| O | S2 dup-local videos (4) | 4 | 1.6 MB | DUPE 4 (≡ #491) |
| P | S1 SKIP-dest non-headshot images (101) | 101 | 14.4 MB | DUPE 101 (cross-variant arena/ref dupes) |

## §1 — The 418, re-verified (do not take S1 on faith — this is fresh proof)

Method (same as S1, against CURRENT heads):
- **Method A — git-blob-sha of re-encoded `.b64.00` chunks (all 418):**
  re-encoded each local JPG as base64 wrapped at 76 cols + newline, git-blob
  SHA'd the encoding, compared to the repo's `.b64.00` blob SHA from the
  FRESH arcade tree (`moveset-creator/` @ `14f9b18a7e`, 15,029 entries,
  `truncated: false`). Encoder validated against S1's `headshot_match.txt`:
  **196/196 S1 matches reproduce, 0 false negatives, 0 false positives.**
  Result: 196 match the `.b64` originals, 222 do not — S1's split
  reproduced exactly on the current head.
- **Method B — manifest sha256 (6-file sample, current head):** fetched 6
  `.manifest.json` blobs from arcade (3 matches + 3 mismatches) via the blob
  API; **6/6 verdicts agree** with Method A (e.g. `2-trainee.jpg`: manifest
  sha256 differs, manifest size 8,763 vs local 5,276 — same numbers S1 saw).
- **Method C — plain-JPG blob SHA (all 418, NEW in round 3):** compared each
  local JPG's git blob SHA against every plain JPG in the fresh
  `moveset-creator/` trees on all three branches (843 blobs). **418/418
  match a plain JPG already in the repo** — 196 to `vpw2-renders/renders/`
  (G4), 222 to `koc2-renders/headshots|portraits/` (G3). This is what makes
  the round-3 reversal moot: the re-encodes are not new content, they are
  the G3-landed KoC2 headshots under the v2 app's filenames.

Copies checked the same way: switcher 418 ≡ v2 418/418; preview-clips
app-copy 418 ≡ v2 418/418; live-images 418 ≡ `.b64` originals 418/418 AND
≡ plain JPGs 418/418 (196 VPW2 + 222 KoC2 `_color` variants); features ≡ v91
portraits 12/12; features/v91 portraits match NOTHING in the repo (0 b64,
0 plain-JPG) — genuinely new.

Per-file repo paths for all 1,850 DUPE rows are in `manifest.tsv`
(dest column `DUPE <branch>:<repo path>`).

## §2 — LAND set detail (331 files, 80.6 MB)

### Arcade PR — branch `muse/land-images-round3-arcade`, base `muse/wrestling-arcade` (coordinator merges)

| Dest | Files | Notes |
|---|---:|---|
| `moveset-creator/shots/fight-move/` | 48 | Proof shots for creator practice player v12/v13/v14 + baseline + animit4022 (v13/v14 landed #526/#527). Flat names inside the new subdir; deduplicated (see below). v12 code was superseded but its 4 unique shots kept as run evidence (decision D2). |
| `moveset-creator/shots/preview-clips/{shots,shots-vm,shots-vm2,shots-vm3,shots-vm4,urban-reign/shots}/` | 34 | VM verification screenshots for the preview-clips bank (landed #520). Urban Reign frames' alternate home is `docs/expanded-moves-pull/` (decision D3). |
| `moveset-creator/archive/features/app/portraits/` | 12 | Third-encode portraits (Misawa/Kobashi/Kawada…); variant-archive routing per G1 precedent. |
| **Arcade subtotal** | **94** | **~20.1 MB. Est. ~110 API calls** (94 blobs + ~10 trees + commit + ref + PR). |

### Web-upgrade PR — branch `muse/land-images-round3-webup`, base `muse/web-upgrade` (hand to Bannon sweep)

| Dest | Files | Notes |
|---|---:|---|
| `docs/evidence/fight-move-retarget/{batch/,sheets/,…}/` | 200 | Proof renders for retargeted 2K26 clips (4022 pair landed #529; 232-clip batch in progress). 3 frames per pair + contact sheets. **RE-SCAN AT PUSH TIME** — see warning below. |
| `docs/evidence/fight-move-conversion/` | 2 | FK diagnostic screenshots from the conversion lane. |
| `docs/evidence/universal-console/` | 9 | Universal Console (Bannon Arcade) UI evidence: 7 console-homepage shots + Tekken 3 title + VPW2 English in-game (game area black in that capture — emulator not rendering). Identified by eye from the images. |
| `docs/jp-sourcing/vpw2-hidden25/photos/` + `photos.json` | 26 | Real-life reference photos of the 25 hidden-25 wrestlers (with the name→photo index). Reference only — Mars's show-me rule (in-game models, not real photos) stands for deliverables. **photos.json contains absolute local paths — rewrite to repo-relative dest paths before landing.** |
| **Web-upgrade subtotal** | **237** | **~60.4 MB. Est. ~250 API calls** (237 blobs + ~10 trees + commit + ref + PR). |

**Total LAND: ~360 API calls across both PRs — fits one rate window.**

Collision check (fresh trees, offline): all LAND dests verified absent —
`shots/fight-move/`, `shots/preview-clips/`, `archive/features/app/portraits/`
(new subdir; `archive/features/app/` holds only app.js/index.html/styles.css),
`docs/evidence/fight-move-retarget/`, `docs/evidence/fight-move-conversion/`,
`docs/evidence/universal-console/`, `docs/jp-sourcing/vpw2-hidden25/photos/`
(all absent on web-upgrade @ `c5b5d1ab63`). Pure additions, no overwrites.
Landing lane re-checks heads at push time per the #309 lesson.

### Fight-move dedup (applied in the manifest)

256→238 unique at first build (18 dupe copies in 8 groups); canonical =
newest landed version (v14 > v13 > v12 > baseline; `shots-v14/` > `shots-v14-run3/`).
Notable: ONE torso image appears 5× (`mixamo-torso-live.png` ≡
`v14-torso-final.png` ≡ `v14-final-a/b/c.png` — the known "receiver sits up"
shot); the nonpractice frame is identical across baseline/v12/v13; the
practice-faceoff frame is identical across v12/v13/v14. Dupe copies are
DUPE rows pointing at the canonical file.

### ⚠️ LIVE-DIR WARNING — fight-move retargeter is still rendering

`lane-retargeter/renders/` grew DURING this survey: 176 files at scan
(~23:15 EST) → 225 → 243 → 256 → 268 at manifest build (23:30 EST).
The manifest is a snapshot at 2026-11-24T04:30:37Z. **The landing lane MUST
re-scan `arcade-fight-move-2k26/lane-retargeter/renders/` at push time and
land whatever the batch has produced by then** (same dest layout, same
dedup rule). The follow-up handoff (232-clip batch + index) may add more
renders still; coordinate with the fight/move coordinator so the two
landings don't double-push the same files.

## §3 — HOLD items (50 files, 15.8 MB)

| Group | Files | Reason |
|---|---|---|
| I — arena-textures renders | 29 / 9.4 MB | Proof renders of the CORPORATE-BRANDED textured arenas. HELD per Mars's re-brand order (~22:31 2026-11-23): all corporate/WWE branding comes out. The re-skinned set gets fresh renders; these depict the superseded branding. (Dir is Bannon-side but explicitly in this survey's scope for the LAND-vs-HOLD call — shallow listing only, no deep inventory.) |
| J — ppp-visuals + ppp-verify-dl | 17 / 5.8 MB | PPP Physique Lab visual-verification output (Playwright screenshots, walkthrough video, probe scripts) + PPP verification downloads. NOT Bannon. Held for a PPP destination decision (S2 Group H). Do NOT plan for Bannon. |
| K — concretedragon-itch screenshots | 3 / 0.3 MB | ConcreteDragon paused (S4 decision D8). Hold until Mars resumes it. |
| N — browser_downloads Tekken 3 shot | 1 / 0.3 MB | Single misc browser download (2026-11-20), no owning workdir. Confirm home before landing (candidate: the console set, group M). Decision D5. |

## §4 — SKIP items (3 files)

`preview-clips/shots/` — 3 files, all byte-identical 7,078-byte 780×1688
PNGs, verified solid-black by pixel decode (raw bytes 99.96% zeros).
Three different moments (t12, t25, ui-tap) all captured black = failed
captures with no evidence value. SKIP.

## §5 — Drive-bound image sets (already inventoried — no rows here)

These are in round-2 manifests WITH sha256; the VM+Drive lane owns the
GitHub-vs-Drive call (round-3 HANDOFF item 3). This survey reaffirms Drive
for all three and does NOT duplicate their ~4,400 rows here:

| Set | Files | Size | Manifest | Why Drive |
|---|---:|---:|---|---|
| S1 G5 KoC2 bulk renders (`creator-koc2-renders/renders/`) | 764 | 199.0 MB | S1, dest DRIVE | Bulk pose renders, regenerable from landed `glb/` + `build_pose_render*.py` + `koc2_mdl_parse.py` — **verified in repo** at `docs/evidence/nakamura-sbs/work/koc2-model/koc2_mdl_parse.py` on web-upgrade (fresh docs tree), so the regenerability claim holds. |
| S2 Drive-bound images (frame dumps, raw `.clips` sources, ROM-adjacent) | 3,662 | ~460 MB total set | S2, status drive | Intermediate frame dumps (2,287 Nakamura + 1,128 anim-rig frames), 4 raw 2K26 `.clips` dumps (70.7 MB), ROMs (116 MB, must never go to GitHub). |
| S4 pwm-free images (mod previews/textures) | 17 | ~33 MB | S4, status drive | Inside pwm-free 10.37 GiB (Eddie Guerrero / Mil Muertes / Razor Ramon / Kevin Nash packs); Drive with the rest of pwm-free. |

Tension noted (decision D4): Mars's round-3 order says ALL images into the
repo. If the coordinator wants the G5 renders in GitHub despite
regenerability, they fold into the G3 branch family (+764 files / +199 MB /
~+780 calls); the S2 frame dumps stay Drive regardless (intermediates +
ROMs).

## §6 — Already-landed / already-in-repo (accounting, no action)

In-manifest images (16,171) reconcile as: landed in round 2 (S1 G1–G4,
S2 L1, S3 L4, S4 L2 + moves-grok #507 — incl. all 8,064 non-SKIP S1
images, 396 S2 images, 1,003 S3 images, 328 S4 images); already in repo
(`same`: 8 S2 + 1,226 S3 + 34 S4); Drive-bound (§5); hold/skip/survey-only
re-surveyed in this manifest (groups A–F, J, K, O, P + wave2/wave3b
survey-only renders in §7). The S4-planned-but-unlanded 418 live-images
are group E (DUPE, §1). No in-manifest image is unaccounted for.

## §7 — Bannon-half (flagged, NOT inventoried per-file — no rows here)

| Set | Files | Size | Note |
|---|---:|---:|---|
| `bannon-*` workdirs (181 dirs) | — | — | Bannon sweep's scope; not scanned (hard boundary), except the shallow arena-textures renders listing in group I. |
| `unreal-engine/` | — | 41.6 GB | Bannon-side; not scanned. |
| joemashups-convert wave renders (wave2, wave3b–wave3h) | 211 | 136.3 MB | Proof renders of converted wrestlers (Benoit, Jeff Hardy, Lita, Edge, Flair, Albert, Abyss, Chyna…). S4 §8 already ruled: "Renders are Bannon-side evidence; GLBs go through central wiring. No arcade-side landing planned." Flag to Bannon sweep via parent. (wave2/wave3b were S4 survey-only; wave3d–h were never surveyed.) |
| `disk-cleanup-round2/lane-c-vm/pull/` evidence | 78 | 37.0 MB | VM-pulled Bannon-lane evidence (showcase-match, v3-deploy, model-deform-fix, movement-probe, scale-probe). Bannon-program content in an arcade-side dir; flag to Bannon sweep, do not land from here. |
| `bannon-2k26-arena-rebrand/` | — | — | Re-skin lane running; its renders (if any) are Bannon-side. |

## §8 — Out-of-scope / system / regenerable (group-noted only, no rows)

| Set | Files | Size | Reason |
|---|---:|---:|---|
| `.hatch-browser/` | 2,352 | 555.2 MB | Browser-task snapshots + tool downloads (hash-named, unindexed). Regenerable tool artifacts, not work product. |
| `ts-spaces/` audit screenshots | 118 | 53.3 MB | Muse Spaces audit captures; Spaces program, not arcade. |
| `space-versions/` + `space_data/` previews | 66 | 11.0 MB | Spaces preview cards/thumbnails (incl. triplicated `hero.webp` build artifacts). Regenerable. **OVERLAP with S1 hidden lane (see D8):** S1 lands `space_data/*/.previews/` (57 files incl. these 48 images) as H2. |
| `avatars/` | 36 | 18.0 MB | Muse's own avatar assets (videos/webp/frames/thumbnails). System, not arcade. **OVERLAP with S1 (see D8):** S1 lands `avatars/.frames/` + `.thumbnails/` (14 files) as H2. |
| `user/files/` | 25 | 5.3 MB | User's personal uploads. Never land in Bannon. |
| `profile-images/user-profile-reference.jpg` | 1 | 0.0 MB | User's profile photo. Personal; never land. |
| `feed/media/` | 25 | 3.4 MB | Muse Feed hero/staging images. System. |
| `onboarding_tour/` | 4 | 2.8 MB | Muse onboarding screenshots. System. |
| `visual_grounding/` | 34 | 6.7 MB | Visual-grounding tool crops. Regenerable. |
| `mpersona-scaffold/.venv/` images | 368 | 5.0 MB | All inside `.venv` (litellm/networkx/cognee package assets). Runtime junk; MPersona paused anyway. |
| `bin/blender-*/` icons/textures | 15 | 0.2 MB | Blender install assets. Reinstallable. |
| `terabox-2k-move/qr-login.png` | 1 | 0.0 MB | Login QR. Credential-adjacent; never land. |

## §9 — Decisions needed

- **D1 — live-images `*-raw/` dest:** S4 planned landing the 418 originals as
  plain JPGs at `moveset-creator/app/{headshots,portraits}-raw/` on arcade.
  This survey marks them DUPE (content already in repo as `.b64` + G3/G4
  plain JPGs). Recommend NOT landing (zero new content). If the coordinator
  wants live-path plain JPGs anyway, the dest is recorded in each row's notes.
- **D2 — v12 proof shots:** v12 app code was superseded (do-not-land per the
  v13 handoff). Its 4 unique shots are LAND rows here as run evidence. Drop
  them if superseded-version evidence is unwanted.
- **D3 — Urban Reign shots home:** proposed arcade
  `moveset-creator/shots/preview-clips/urban-reign/shots/` (with the kit's
  other shots); alternate is web-upgrade `docs/expanded-moves-pull/` (with
  the Urban Reign recomp work, #507).
- **D4 — G5 renders GitHub-vs-Drive:** see §5. VM+Drive lane owns the call;
  Mars's "ALL images" order is the tension against S1's regenerability call.
- **D5 — Tekken 3 browser download:** confirm home (candidate: console set,
  group M) or drop.
- **D6 — PPP destination:** `ppp-visuals/` + `ppp-verify-dl/` need a PPP
  owner decision; not Bannon's to make.
- **D7 — Bannon-half flags:** wave3 renders (211 files) + disk-cleanup VM
  pulls (78 files) flagged for the Bannon sweep — confirm via parent that
  they take them (no arcade landing planned).
- **D8 — Reconcile with S1 hidden lane (H2):** S1 plans to LAND 62 image
  files this survey marks SKIP as system/regenerable: `space_data/*/.previews/`
  (48 images, 5.4 MB) and `avatars/.frames/` + `.thumbnails/` (14 files,
  2.6 MB). S1's H2 rationale is "spaces + Muse-system assets, mirrored to
  arcade"; this survey's is "regenerable derived previews / Muse system
  assets, not arcade work product". Same files, opposite verdicts — the
  coordinator must pick one before either lands (S1's decisions D1/D2 cover
  the same question). This survey's visible-file verdicts in those dirs
  (avatars top-level videos, `ts-spaces/audits/`, `space-versions/`) do not
  overlap S1 and stand as SKIP regardless.

## §10 — What I could not determine / caveats

- The 24 third-encode portraits were compared against `moveset-creator/`
  trees on all 3 Bannon branches only (not the whole repo, not
  western-heart). A match elsewhere is unlikely (S1's G1 survey checked
  Bannon `assets/`/`imports/`/`models/`/`app/`/`public/`/`workspace/` +
  western-heart with zero KoC2/VPW2 hits), but a full-repo sweep wasn't done.
- The fight-move batch is live (§2 warning) — counts in this manifest are a
  23:30 EST snapshot; the landing lane re-scans.
- `.hatch-browser/` (2,352 files) was classified by directory + samples, not
  per-file — it is unindexed browser-task output; if any specific capture
  matters, it needs its task ID to find.
- `bannon-*` workdirs were not inventoried (hard boundary) — their images
  are the Bannon sweep's count to make.
- `showcase/hidden-25-models/` and `showcase/vpw2-koc2/` are empty dirs —
  nothing to land from them.
- Heads move: main advanced `ae60ccf895` → `882ed15b30` during this survey.
  Landing lane re-checks heads + re-runs the blob comparison at push time.

## Files produced (this workdir)

- `manifest.tsv` — 2,234 rows (src, size, sha256, dest-or-dupe, verdict, notes)
- `LANDING-PLAN.md` — this file
- `scan_all.tsv` — full workspace image/video scan (20,184 files)
- `new_images.tsv` — images not in any round-2 manifest (4,013)
- `jpg_analysis.json` — per-file 418 analysis (b64-match, plain-match, sizes, sha256)
- `manifest_totals.json` — verdict totals
- `_trees/` — fetched repo trees for reuse (all `truncated: false`):
  `tree_mc_arcade_14f9b18a7e.json` (15,029 entries),
  `tree_mc_webup_c5b5d1ab63.json`, `tree_mc_main_882ed15b30.json`,
  `tree_docs_webup_c5b5d1ab63.json` (20,551 entries),
  `tree_root_arcade_14f9b18a7e.json`
- Scripts (re-runnable, read-only): `scan_images.py`, `join_manifests.py`,
  `fetch_trees.py`, `fetch_docs_tree.py`, `analyze_418.py`,
  `manifest_sample.py`, `build_manifest.py`
