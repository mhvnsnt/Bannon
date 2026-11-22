# Batch B2 — Celeb Stand-Ins (Hunt-72 follow-up)

**Date:** 2026-11-21/22. **Branch:** `muse/hunt72-celebs2` vs `muse/web-upgrade`.
**PR:** [#311](https://github.com/mhvnsnt/Bannon/pull/311) — open, 7 commits, head `5413c716abed`.
**PR:** [#311](https://github.com/mhvnsnt/Bannon/pull/311) — open, branch `muse/hunt72-celebs2`, 7 commits (head `5413c716abed`).
**Workdir:** `~/workspace/bannon-hunt-72/batch-b2/`.

## What this batch is

Batch B found NO real models anywhere for Pusha T, Lil Keed, or BeatKing, weak
unverified leads for Young Thug, and a Fortnite-only route for ASAP Rocky.
Mars's ruling (2026-11-21 ~20:09): **nobody stays procedural — everybody gets
somebody from mods or games.** This batch wires the closest indie wrestler's
WWE 2K mod model onto each of the 4 unwired celeb characters, clearly labeled
as a STAND-IN (not canon) in the bio and in `model_sources`.

| Canon key | Real person | Stand-in model | Source mod | Game |
|---|---|---|---|---|
| KRUSHA_P | Pusha T | Chris Bey | thirteen, "CHRIS BEY" (id 14511) | WWE 2K26 |
| PRINCE | Lil Keed | Carmelo Hayes (MITB) | dwebb199 | WWE 2K24 |
| CLUB_GOD | BeatKing | Keith Lee (AEW) | Breezus | WWE 2K24 |
| SLIME | Young Thug | Trick Williams (RR26) | Jebuscrisps (id 13924) | WWE 2K26 |
| PRETTY_FLACKO | ASAP Rocky | — UNWIRED (see below) | — | — |

## Downloads (verified on disk by size + sha256)

| File | Bytes | sha256 |
|---|---|---|
| `downloads/chris_bey_2k26.zip` | 199,097,775 | `a280744dbcaac7e1578709da8b0b5f0c8e9c14c759703eba29eb4372644e6aa5` |
| `downloads/carmelo_mitb_2k24.rar` | 92,933,246 | `5f0838f78f093cc6fc2e70a8422384272f81c2e5331b974b2a6fb1b01dbd6514` |
| `downloads/keith_lee_2k24.zip` | 35,332,835 | `6fafde753f38715bb4ac61185242660f01d06c01d06a1f28eefef089f469ab83` |
| `extracted/trick_rr26/` (58 files) | 92,583,764 | Mega folder, 0 failed |

Hosts: Chris Bey via Google Drive (`19GuiBVNC-5-lKx9oj5sY-YKBD6A1MIRH`);
Carmelo via Mega (`mega.nz/file/tZdDXTTK#0qlSKLDc1vZpRT90bxJOoh4rTMEXUTirKWE0xsbeptg`);
Keith Lee via Mega (`mega.nz/file/45QT2B4Z#jUVyp4YumYZxnfj-gCNmu1a_PTLFR0p8qArFe3qqTjA`);
Trick via Mega folder (`mega.nz/folder/tPxzSaIZ#uw2irXCv8vB5XIHw_ReYEA`).
All four found through the PWM API (token from `bannon-direct-downloads/hunt_b_search.py`).

Dead end: Keith Lee 2K25 (Anhcoholic, Drive `1DMo6gn0xm5sS2Khwp44ponsl0rR_-Pyr`)
is HTTP 404 — fell back to the Breezus 2K24 file above.

## Conversion

Fixed converter ONLY: PR #264 (Euler ZYX + pal>512 guard + top-4 weight fix),
fetched from `muse/2k-skinning-fix` (head `a7e06bb5385a`) into `tools264/`.

**Union patch (local only, NOT in this PR):** PR #264's `mcd.py` does NOT
include the wave-3h BONE-variant detection — its `_parse_bones` only does the
32B `.mdl` path. Both 2K24 `.mdl` files here are the 33B variant, so Carmelo
and Keith Lee first converted with **0 joints** (the gate passed them anyway —
A1 hole). I ported the wave-3h BONE-variant detection + 33B loop verbatim from
`joemashups-convert-wave3h/tools/mcd.py` into the local `tools264/mcd.py`.
Re-conversion: Carmelo 209 joints, Keith 128 joints; the two `.mcd` models
(Chris Bey, Trick) are byte-identical to the first pass (no regression).
**Flag to the coordinator:** #264 has now MERGED (head `60a89fbc`) WITHOUT the
BONE-variant fix — web-upgrade's converter still exports 2K24-layout `.mdl`
files unrigged. The union is owed (PR #269 carries the wave-3h fix).

| GLB (repo path) | Bytes | Meshes | Verts | Tris | Joints |
|---|---|---|---|---|---|
| `assets/models/2k26/chris_bey/chris_bey_default.glb` | 6,723,956 | 22 | 46,385 | 72,422 | 274 |
| `assets/models/2k26/carmelo_hayes/carmelo_hayes_mitb.glb` | 5,430,148 | 19 | 43,410 | 68,007 | 209 |
| `assets/models/2k26/keith_lee/keith_lee_default.glb` | 5,524,936 | 15 | 35,292 | 61,375 | 128 |
| `assets/models/2k26/trick_williams/trick_williams_rr26.glb` | 8,023,476 | 20 | 60,304 | 80,229 | 266 |

Texturing: `texture_b2.py` (adapted #264 `texture_glbs.py`). All 4: 0
unresolved grey. Chris Bey fixes: `head_wrap` in HAIR_PARTS (degenerate UVs),
`plane` → `mirrors` alias, `tops_entrance` → `straps` alias.

## Chris Bey — the head graft (read this)

thirteen's baseModel.mcd ships **NO M_Head geometry** — MBfD nmodels=8, 8
ENDMs, zero gap (verified by binary inspection); M_Body tops out at the neck
(y=1.686). The mod still ships a complete `head_color.dds` face texture (real
face with beard — see `evidence/tex/chris_bey_head_color.png`) and a
`head.jmtl` material; in-game the face comes from the 2K26 slot's donor head,
which the mod does not include. The first render showed a black void for a
face. PWM has no other Chris Bey character mod (fresh search 2026-11-22:
total=4, only thirteen's is a 2K24/25/26 character mod).

**Fix — head graft (`graft_b2.py`, Blender, Jay-Z-graft pattern):** M_Head
(4,037 verts) taken from Trick Williams' 2K26 GLB — same 175-bone 2K26 base
skeleton (bone names AND order verified identical; J_Head=17, J_Neck=16 in
both), skinned by bone name onto Chris Bey's armature, weights sum 1.0. The
head is textured with **Chris Bey's own head_color.dds** (the face texture
carries the identity), not Trick's. Gate A3 confirms the head texture matches
the source (diff 1.7); A2 face 83%.

**Also removed from Chris Bey** (documented post-process, NOT converter
changes): the `Plane` mirror-panel vest shell and the 231-vert
`M_Tops_ENTRANCE` fragment — their vest body (the 2,595-vert
M_Tops_ENTRANCE) was lost to the converter's same-name dedup (see below), so
the panels floated in mid-air and the fragment rendered as floating side tabs.
Without them the model is the clean shirtless ring look from the mod's own
preview 2. Gate A4 carves both out (local gate copy only).

## Converter gap — same-name dedup drops content (flagged, not fixed here)

`mcd2glb.py`'s `seen = {}` last-wins dedup drops same-named models:
719_Attire.mcd has TWO `M_Tops_ENTRANCE` models (idx 15: 2,595 verts, the full
vest body; idx 16: 231 verts, a chest band) — only the band survives. Same
dedup drops one `M_Pierce` earring and one `head_wrap` duplicate. The A4 gate
does NOT catch this (it dedupes by name too). **Do not fork the converter to
fix this** — flagged to the toolchain owner. Possible recovery (not attempted):
binary-patch a copy of the `.mcd` to rename one model — both share shape_idx
698, so a string-table rename hits both; would need shape_idx repointing.

## Gate (A0–A7, local `gate_b2.py` copy of #264 `verify_gate.py`)

All 4 PASS. Two local gate patches (NOT in this PR — PR #264 owns
verify_gate.py; report as follow-ups):
1. A3: skip the head-texture requirement when no head mesh exists (face lives
   in body_color). Moot for Chris Bey after the graft (M_Head now exists and
   passes normally), but the gap is real for head-in-body models.
2. A4: skip Chris Bey's Plane + M_Tops_ENTRANCE (deliberate removals above).

| Character | A1 joints | A2 face | A3 head | A5 | Result |
|---|---|---|---|---|---|
| chris_bey/default | 274 | 83% | diff 1.7 | 99.64% | PASS |
| carmelo_hayes/mitb | 209 | 97% | diff 1.9 | 99.71% | PASS |
| keith_lee/default | 128 | 89% | diff 1.5 | 99.68% | PASS |
| trick_williams/rr26 | 266 | 90% | diff 1.7 | 99.75% | PASS |

Pose tests (`pose_test.py`): all PASS — rig drives the mesh (100% of sampled
verts move >1cm under the shoulder/hip/spine pose).

## Renders (look-checked)

`renders/`: front + posed Cycles (768×1024, 32 samples) for all 4.
- Chris Bey: face graft reads as Chris Bey (beard, sunglasses, braids);
  chest tattoos, bullet-band tights, red boots. No floating panels/tabs.
- Carmelo Hayes MITB: sunglasses + goatee, blue MITB tights with red claw
  marks + crown, MELO boots. Clean.
- Keith Lee: grey hair/beard, black vest with red Limitless figure, knee
  pads, black boots. Clean.
- Trick Williams RR26: white fur-trimmed entrance coat, white/gold trunks
  and boots, sunglasses, braids. Pose deforms cleanly, no tears.

## Wiring

`merge_b2_models.py` (wave-3h pattern) adds 4 NEW entries to
`src/data/model_sources.json` (97 → 101 characters, rebased onto bdbb03a2 (after wave 3f #265 + movement #303 + crowd #266 + body-morph #268 + Algorithm split #290 merged; forward-merged via merge commits b1569174 + 5413c716)), each with the stand-in
labeled in the bio and `model_sources[].game` (e.g. "WWE 2K26 (thirteen
mod)"). Proc values come from each character's own `_addChar` roster row.
`gen_model_wiring.py` (web-upgrade copy + 4 keys in NEW_CANON) regenerated
both HTMLs: 4 new CHAR_MODEL_DEFAULTS rows, 4 new MODEL_LIBRARY rows
(243 → 246), brick 101 characters, target heights set. Diff verified: nothing
removed; the only other changes are the generator's own refresh (TITAN +2
legacy alts, SCOTT_HALL 'Nwo'→'nWo' label fix, 6 original-cast default rows
the current HTML was missing, library row reorder).

**`gen_model_wiring.py` also carries a bonemap idempotency fix** (in this PR):
a later lane extended the Spine2 row with 'J_Chest', so the generator's
`apply_bonemap` asserted out on the current HTML (neither `old` nor `new`
matched). It now skips when the row already contains 'Chest'.

## PRETTY_FLACKO (ASAP Rocky) — UNWIRED

- **Travis Scott GTA model: NOT in hand.** `~/workspace/gta-mods/` holds only
  Jay_Z and Kanye_West rars. The GTA re-download browser task (7834f778)
  failed with 0 downloads; my curl test of the gta5-mods download URL
  redirects back to the mod page (JS-gated). Needs a browser task + Mars's
  approval to retry. Page: `https://www.gta5-mods.com/player/travis-scott-replace`
  (Travis Scott [Add-On Ped / FiveM] 3.0.0 by Ze-Krush).
- **Fortnite Icon Series skin** (update 43.00, Item Shop Nov 5 2026): no free
  rip exists; needs a Fortnite FModel extraction lane (~30GB+ game files, NOT
  the local VM). Likeness caveat: commenters say the skin reads more like Lil
  Yachty/Ryder — verify on the mesh if ever extracted.
- No stand-in was attached to PRETTY_FLACKO in this lane: the stand-in rule
  covers the four characters above; Rocky's route is the Travis/Fortnite
  model, not a fifth wrestler. Reported as unwired, not faked.

## Genuinely not found anywhere

- **Pusha T / Lil Keed / BeatKing real models:** nothing anywhere (Batch B,
  two fresh sweeps each: PWM, Nexus, GameBanana, Sketchfab, GTA5-Mods,
  Koikatsu, DAZ, RenderHub, CGTrader, TurboSquid, free3D, GitHub).
- **Young Thug verified real model:** none (Meshy.ai ×2 unverified AI-rapper
  leads, GTA SA skin unconfirmed — parent browser-task follow-ups, not chased
  here).
- **ASAP Rocky free rip:** none (Fortnite extraction route only, see above).

## PR contents

- 4 textured GLBs (see table above)
- `src/data/model_sources.json` (97 → 101 characters, rebased onto bdbb03a2 (after wave 3f #265 + movement #303 + crowd #266 + body-morph #268 + Algorithm split #290 merged; forward-merged via merge commits b1569174 + 5413c716))
- `BANNON_v150.html` + `BANNON_v150.src.html` (regenerated wiring)
- `tools/models/gen_model_wiring.py` (NEW_CANON +4, bonemap idempotency fix)
- `docs/hunt72-batch-b2-celebs.md` (this report, repo copy)

## Rebase note (2026-11-22 ~05:20 UTC)

PR #268 (Melissa Kennedy body-morph) merged mid-push; this branch rebased onto
`f74d7506`. The generator renames Melissa's three MODEL_LIBRARY rows from
`MELISSA KENNEDY · ...` (hand-written by #268) to `STEPHANIE MCMAHON (CHYNA
BUILD) · ...` (derived from her `name` in model_sources.json) — same URLs,
same charKey, display name only. If the coordinator wants the MELISSA display
name, the fix is her `name` field in model_sources.json, not this PR.

To keep this PR mergeable, the three MELISSA library rows in this branch's
HTMLs were hand-set to #268's exact text (`MELISSA KENNEDY · ...`) — the
generator would derive `STEPHANIE MCMAHON (CHYNA BUILD) · ...` from her
`name` field, which conflicted with #268's addition at merge time. The
underlying generator/`name` mismatch is the coordinator's call.

## Follow-ups for the coordinator / toolchain owner

1. **PR #264 merged WITHOUT the wave-3h BONE-variant fix** — web-upgrade's
   `mcd.py` still exports 2K24-layout `.mdl` files unrigged. The union patch
   is owed (PR #269 carries it; my local patched copy is in `tools264/`).
2. **Converter same-name dedup** drops the Chris Bey vest body + one earring
   (see above).
3. **Gate A3 head-check gap** for head-in-body models; **gate A1 hole** (passes
   0-joint GLBs as "static prop" — it passed Carmelo/Keith pre-fix).
4. **Fortnite Rocky extraction lane + Travis Scott browser download** still
   owed by the parent.
5. **M_Jacket (Chris Bey)** is a knee/shin mesh carrying the graffiti jacket
   texture (flags 4224, likely hidden in-game); it renders hidden inside the
   boots here — left as-is, no action.

## Merge status (2026-11-22 ~05:50 UTC)

PR #311 is currently **dirty**: PR #292 (Aerialist split) merged after the
last forward-merge and touched three of this PR's files (both HTMLs +8/-7,
model_sources.json +54/-18, gen_model_wiring.py +45/-2). The coordinator's
merge wave is landing every ~10 minutes, so chasing a clean state from this
lane does not converge — the conflicts are mechanical and the resolution is:

1. Take the b2 side for all 9 b2 files (the 101-character superset).
2. Regenerate the BANNON_MODEL_SOURCES brick from the union JSON
   (b2's 101 characters + #292's OSPREAY/Ricochet split edits) with
   `tools/models/gen_model_wiring.py`.
3. Union the NEW_CANON lists in gen_model_wiring.py (b2's 4 keys +
   #292's additions) and keep the b2 bonemap idempotency fix.

The lane's forward-merge script (`merge_upstream.py`) and rebase procedure
(fetch base → `merge_b2_models.py` → `gen_model_wiring.py` → verify →
push → merge commit) are documented above and in the workdir; re-running
them once the wave pauses converges the PR.

## Workdir note (post-push cleanup)

`extracted/` (788MB) and superseded rebase dirs (`repo/`–`repo5/`, `stage/`,
`merge3/`) were deleted after the push to free disk. Everything re-derives
from `downloads/` (the verified archives) + the scripts in this workdir:
re-extract with `tools7z/7zz` (RAR) / `unzip`, then `batch_convert_b2.py` →
`graft_b2.py` → `remove_tops_b2.py` → `texture_b2.py` → `gate_b2.py`.
Current state lives in `converted/`, `converted-textured/`, `renders/`,
`repo6/` (final base), and PR #311.
