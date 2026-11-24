# VM handoff — weapons / cages / MITB / match types (Bannon)

Date prepared: 2026-11-22. Repo: `mhvnsnt/Bannon` (private), base branch
`muse/web-upgrade`, head cited `eb352e4` (re-verify at run time).
Drafts: `~/workspace/bannon-wiring-weapons-cages-mitb/` (3 bricks + this file
+ `BANNON_2K26_MATCHTYPES_WIRING.json` + `CHECKPOINT.md` draft).
Full record: `~/workspace/bannon-wiring-weapons-cages-mitb.md`.

Everything below is VM-only or needs a logged-in browser / git-auth machine.
Nothing in this lane was pushed, appended, or run in a browser.

## 0. Pre-flight (VM, every batch)

```bash
df -h            # CAK work needs 13-22 GB free per CAK; Tier 0 needs ~nothing
git -C <bannon-checkout> status
git -C <bannon-checkout> log --oneline -1   # confirm head; eb352e4 was cited 2026-11-22
git checkout muse/web-upgrade && git pull --ff-only
```

GitHub write access from this sandbox: `gh` is NOT logged in here and
`git clone https://github.com/mhvnsnt/Bannon.git` fails (private repo).
A fine-grained PAT ("Muse Bannon VM") browser task was already in flight
per the 100% execution lane — use that machine/account for push + PR.
Standing rules: branch → PR → merge, CHECKPOINT.md first, no force,
no direct main pushes, add-only (no deletions of live code).

## 1. Batch W1 — Tier 0 decode FIRST (unblocks match types + MITB)

Same run as Batch A1 (`bannon-batch-A1-prep.md`). Inputs live on the VM:
`/data/2k/extracted/2k26-subsets/bakedfile02/`. Walker:
`tools/2k26-pull-tiers/jsfb-walk.js` (SHA d5c50122 at head eb352e4).

```bash
git checkout -b muse/tier0-bf02-decodes muse/web-upgrade
# CHECKPOINT.md first (update in the same PR when state changes).
node tools/2k26-pull-tiers/jsfb-walk.js \
  /data/2k/extracted/2k26-subsets/bakedfile02/MatchCreator/MatchCreatorTables.jsfb \
  <out>/MatchCreatorTables.json
node tools/2k26-pull-tiers/jsfb-walk.js \
  /data/2k/extracted/2k26-subsets/bakedfile02/Universe/DataTables/UniverseData.jsfb \
  <out>/UniverseData.json
# + EntranceListData.jsfb, SuperStarTronSetup.jsfb, VictoryListData.jsfb,
#   Stable/TeamsTable.jsfb, GMMode/stars.jsfb (see bannon-batch-A1-prep.md)
node tools/2k26-pull-tiers/summarize.js <out>/MatchCreatorTables.json
node tools/2k26-pull-tiers/analyze-tier0.js
```

MITB tiny files (bf01 — confirm the bf01 subset path on the VM first;
do not guess it):

```bash
node tools/2k26-pull-tiers/jsfb-walk.js <bf01>/MITB/MITB_PresetBriefcaseThumbnails.jsfb <out>/MITB_PresetBriefcaseThumbnails.json  # 112 B
node tools/2k26-pull-tiers/jsfb-walk.js <bf01>/MITB/MrMoneySettings.jsfb <out>/MrMoneySettings.json                                # 84 B
```

Land as compact JSONs next to the `assets/data/godwithin/island/` pattern.
Do not land raw walker output. Then feed the decoded values into
`BANNON_MITB.applyDecodedRules()` and clear `rulesPending2k26` on the
33 types (update `BANNON_2K26_MATCHTYPES_WIRING.json` rules fields).
If the walker lib path is stale, point the `require` at the VM's actual
clip-link workdir and record the path in the PR — do not hand-edit output.

## 2. Batch W2 — .mcd → GLB conversion (13 meshes)

Inputs: `~/workspace/bannon-mods/*.zip` (or the VM copy of them).
Tool (per task): `tools/mcd2glb/mcd.py` in the repo.

**VERIFY FIRST — this lane could not confirm the tool in the repo**
(`gh` not authed here; the path is not in this workspace). On the VM:

```bash
ls tools/mcd2glb/ && python3 tools/mcd2glb/mcd.py --help   # read the real CLI; do NOT guess flags
```

Then, one mesh at a time, primary picks first (`.mcd` sizes verified by
`unzip -l` 2026-11-22 — see the wiring record §1 table):

| # | Prop | Source zip → .mcd | .mcd bytes | Target GLB |
|---|---|---|---|---|
| 1 | Light-tube table (0005) | jumbo vol.1 | 8,871,252 | `assets/reference/wwe2k26/glb/weapons/0005_table_lighttube.glb` |
| 2 | Barbed-wire trampoline (0046) | golden-modders | 7,271,812 | `.../0046_safety_cone_trampoline.glb` |
| 3 | Kendo stick (4112, v1 lighter) | icepick-rulz | 257,392 | `.../4112_kendo_stick.glb` |
| 4 | Icepick (4124) | icepick-rulz | 52,656 | `.../4124_icepick.glb` |
| 5 | Clown shoe (4125) | running-with-scissors | 188,000 | `.../4125_clown_shoe.glb` |
| 6 | Crowbar (4128) | icepick-rulz | 16,848 | `.../4128_crowbar.glb` |
| 7 | Royal Rumble chair (4328, black) | jumbo vol.1 | 710,540 | `.../4328_royal_rumble_chair.glb` |
| 8 | Large door (4412) | jumbo vol.1 | 6,055,340 | `.../4412_large_door.glb` |
| 9 | Elias guitar (6333) | jumbo vol.1 | 1,152,172 | `.../6333_elias_guitar.glb` |
| 10 | Barbed-wire casket (9299) | golden-modders | 3,898,008 | `.../9299_casket.glb` |
| 11 | Thumbtack (9426) | irl-bakeme | 12,984 | `.../9426_thumbtack.glb` |
| 12 | Thumbtacks pouch (9431) | irl-bakeme | 64,856 | `.../9431_thumbtacks_pouch.glb` |
| 13 | Microphone (7962) | EnzoAndCassPorts.zip (1.1 GB) | 26,632 | `.../7962_microphone.glb` |

Per mesh: `.mcd` → GLB, `.dds` → WebP, `.hkt` → Rapier collider
(rebuild from the shape — do NOT ship Havok data). Per-mesh tri dump
after conversion; decimation if a mesh blows the phone budget
(baseline 617,185 tris — re-census with `phone_play` after landing).
Convert ONE variant per prop id (the primary above); the alternates
(Golden table variants, RR chair blue/brown, kendo v2, door variants,
guitar copy) are alternates, not separate conversions.

Landing (branch `muse/weapons-2k26-mcd`, vs `muse/web-upgrade`):

```bash
git checkout -b muse/weapons-2k26-mcd muse/web-upgrade
# CHECKPOINT.md first. Copy this lane's BANNON_WEAPONS_2K26.html to
# tools/bricks-2k26/BANNON_WEAPONS_2K26.html (new file, add-only).
# Copy converted GLBs to assets/reference/wwe2k26/glb/weapons/ (git push
# of binaries from the VM — the text-only push path cannot carry GLBs).
# Flip each converted entry status mesh-pending -> mesh-ready in the brick.
# Deploy rule, BOTH lists in the same PR:
#   tools/hosting/build_deploy_tree.py WHOLE_DIRS += assets/reference/wwe2k26/glb/weapons
#   scripts/bundle_apk_assets.cjs whole-dir list += same dir
git add <brick> <glbs> <deploy edits> <CHECKPOINT.md>
git commit -m "weapons: 13 2K26-format .mcd meshes -> GLB + BANNON_WEAPONS_2K26 brick"
git push origin muse/weapons-2k26-mcd   # then open PR vs muse/web-upgrade
```

## 3. Batch W3 — CAK extraction lane (cages first)

Tool: Aurora CAK Foundry / `unarc` (community readers only — no
hand-rolled CAK parsing). YOBJ → GLB. Do NOT commit raw `.cak`s.
Order: Rev Chamber → HIAC 2009 → TLC 2009 → WM42/20/30 + Colosseum →
ERAS resume (`curl -C -`, ~1.06 GB left; do not re-download).

```bash
git checkout -b muse/cages-2k26-cak muse/web-upgrade   # CHECKPOINT.md first
# 1. Rev_Free_Pack_2026.cak (532,799,912 B) — Chamber 2026 arena.
#    Profile slot 183 already read: ELIMINATION CHAMBER 2026, ALICIA TAYLOR.
#    Also extract Props 2511 + 6312 (Chamber generations) from the CAKs.
# 2. RedWolf_5_HIAC09.cak (75,634,723 B) — HIAC 2009 cell/arena.
#    Profile slot 905 already read: MIKE ROME, ATTITUDE ERA SCRATCH LOGO.
# 3. TLC2009_SEs.cak (148,970,023 B) — TLC 2009.
#    NOTE: this sandbox has no unrar and 7z cannot extract this RAR5
#    (Unsupported Method). Extract the .cak from the RAR5 on the VM with
#    unrar first, then re-read TLC2009.propsprofile (2,726 B) with unrar
#    and wire its PROP placement rows — the prior lane's rows were cited,
#    not re-verified here.
# Per mesh: tri dump first, then decimation, then re-skin to Bannon canon.
# Land GLB + arena JSON only. Copy BANNON_CAGES.html to
# tools/bricks-2k26/BANNON_CAGES.html; flip statuses extract-pending ->
# extracted; add assets/reference/wwe2k26/glb/cages to BOTH deploy lists.
```

## 4. Batch W4 — MITB landing (after W1)

```bash
git checkout -b muse/mitb-wiring muse/web-upgrade   # CHECKPOINT.md first
# Copy BANNON_MITB.html to tools/bricks-2k26/BANNON_MITB.html.
# Feed W1 decode output via BANNON_MITB.applyDecodedRules().
# Briefcase geometry: extract from bf01/02/03 (2.3 GB belt/MITB geometry,
# one CAK at a time, 13-22 GB free each) — extract, do NOT model.
# Ladder mesh: TLC .cak (W3) or DUST Attitude Era Ladder (browser fetch,
# free Patreon attachment — parent to arrange; no paywall to bypass).
# Sim path first (holder state + cash-in flow in BANNON_UNIVERSE);
# live ladder-climb/grab waits on live multi-man.
```

## 5. Batch W5 — match types: merge PR #174 + wire the values

```bash
# Merge PR #174 (33-type brick + registries) after W1 lands, Mars review
# where required. Then update the brick's RULE_DEFAULTS from the W1
# decode (data update, not a rebuild) and land
# BANNON_2K26_MATCHTYPES_WIRING.json as
# assets/matchtypes/wwe2k26-match-types-wiring.json.
# Append (Batch A3 pattern): tools/bricks-2k26/append_bricks.py +
# append_bricks_modes.py + append_bricks_creation.py, deploy-tree check
# in BOTH lists, fresh phone_play census, save report.json.
```

## 6. Browser-only pulls (parent to arrange — subagents cannot do these)

- DUST Weapons Pack (SMashZ, free Patreon post): Unreal Table,
  Dominik's Hammer, Flash Grenade, Attitude Era Ladder. Only hammer +
  grenade have no stock equivalent. Free attachment behind a login —
  no paywall to bypass; needs a logged-in browser fetch.
- Mega batch (needs a Mega client): Chair Variants, Lightsaber Pack,
  JCW Arena+Weapons, Tribute move packs. Free; transfer quotas mean
  multiple sessions.
- Do NOT: bypass ChucketCharls64 six-sided Patreon ($5/mo — owner call),
  re-attempt the dead OG Chamber zip (Drive 404, dead twice), buy
  anything unasked, copy Def Jam / AKI / Tekken / VPW2-decomp code.

## 7. Verification gates (per batch — a batch is done only when merged AND appended AND phone-verified)

1. Decode proof (walker output + summarize + analyze-tier0 join rates).
2. Registry proof (entries appear in the brick/JSON with earned values).
3. Brick proof (`node --check` on extracted script; `test_show_logic.cjs`
   48 checks green where it touches show logic).
4. Live-match proof (hosted build http://132.145.194.139/bannon/BANNON_v150.html).
5. `phone_play` census + `report.json` (baseline 617,185 tris / 77 skinned /
   75 shader programs, Wave 5 — re-census after each landing).
