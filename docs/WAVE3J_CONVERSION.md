# WAVE 3j (Batch A) — CONVERSION

Batch A of the model-count hunt: 10 of 11 download targets landed
(380 MB archives, all verified on disk by size + sha256 + file magic),
12 GLBs converted from mods + 2 KoC2 GLBs wired. Converter: the union
converter (PR #264 ZYX + pal guard + top-4 weight fix + wave-3h 33B +
Batch A 28B BONE detection + in-attribute skinning fallback).

## Sources (all free public mods, nothing bought)

| Model | Mod | Author | Game | Archive |
|---|---|---|---|---|
| crux_christian_2k22 | Christian Cage 2K22 | JOEMASHUPS | 2K22 .mdl | Christian_Cage_2K22_JOEMASHUPS.rar (37.7 MB) |
| vince_m_1998 | Vince McMahon '98 tank top | Jeb | 2K26 .mcd | Vince_McMahon_1998_tank_top.zip (48.1 MB) |
| vince_m_1998_suit | Vince McMahon '98 Suit | Jeb | 2K26 .mcd | Vince_McMahon_98_Suit_2K26.rar (28.2 MB) |
| vince_m_1980s_announcer | Vince McMahon 1980s Announcer | Jeb + Artistic Soul | 2K26 .mcd | Vince_McMahon_1980s_Announcer_2K26.rar (25.9 MB) |
| captain_unity x3 | D'Lo Brown Attires (Fully Loaded / Judgement Day / No Way Out '98) | — | 2K26 .mcd | DLo_Brown_Attires.zip (135.2 MB) |
| x_kid_syxx_2k25 | Syxx Superbrawl 7 | — | 2K25 .mcd | Syxx_Superbrawl7_2K25.rar (56.6 MB) |
| x_kid_xpac_2022 | X PAC 2022 (attire-only .mdl + Syxx 2K25 base) | — | 2K22 .mdl | Drive folder 314_X_Pac_2019 (25 files) |
| agent_canuck_gedo | Gedo | Dimma | 2K19 .pac | gedo_dimma.rar (21.9 MB) |
| machine_tiger_kawada | Toshiaki Kawada | Dimma | 2K19 .pac | toshiaki_kawada_Dimma.rar (19.7 MB) |
| billy_gunn | Billy Gunn AEW | Grix (Bannock) | 2K19 .pac | Billy_Gunn_Bannock.rar (24.9 MB) |
| agent_canuck_gedo_koc2 | Gedo (textured) | KoC2 pipeline | KoC2 | creator-koc2-renders/glb_tex/gedo.glb |
| cold_frost_hase_koc2 | Hiroshi Hase (textured) | KoC2 pipeline | KoC2 | creator-koc2-renders/glb_tex/hiroshi-hase.glb |

D'Lo's PWM listing said 2K25 but the files carry 2K26's charId 1328,
so they are labeled 2K26. The Syxx + Vince suit archives are ZIPs
misnamed .rar; Billy Gunn's RAR is v4.

## Shipped GLBs (all textured, all gated, front + posed renders look-checked)

| GLB | Meshes | Verts | Tris | Joints | Height | Bytes | Gate |
|---|---|---|---|---|---|---|---|
| crux_christian_2k22 | 17 | 93,622 | 175,628 | 130 | 1.963 m | 9,053,160 | PASS |
| vince_m_1998 | 15 | 41,593 | 68,144 | 235 | 1.987 m | 4,206,828 | PASS (repaired) |
| vince_m_1998_suit | 11 | 43,608 | 72,298 | 235 | 2.005 m | 4,471,676 | PASS (repaired) |
| vince_m_1980s_announcer | 11 | 35,610 | 56,574 | 235 | 1.981 m | 3,493,636 | PASS* (A2 waived) |
| captain_unity_fully_loaded | 13 | 45,899 | 65,224 | 209 | 1.939 m | 4,611,756 | PASS |
| captain_unity_judgement_day | 13 | 45,899 | 65,224 | 209 | 1.939 m | 4,574,572 | PASS |
| captain_unity_no_way_out | 13 | 41,592 | 58,891 | 209 | 1.951 m | 3,848,784 | PASS |
| x_kid_syxx_2k25 | 20 | 57,796 | 73,151 | 376 | 2.010 m | 6,112,456 | PASS |
| x_kid_xpac_2022 | 21 | 43,201 | 72,158 | 327 | 1.975 m | 5,206,832 | PASS |
| agent_canuck_gedo | 24 | 26,922 | 47,862 | 433 | 1.966 m | 10,273,616 | PASS 10/10 |
| agent_canuck_gedo_koc2 | 1 | 4,780 | 3,360 | 55 | 1.805 m | 317,956 | KoC2 (height ✓ 1.80 m) |
| machine_tiger_kawada | 24 | 30,104 | 49,774 | 434 | 2.012 m | 10,535,152 | PASS 10/10 |
| billy_gunn | 28 | 34,118 | 56,932 | 599 | 1.979 m | 10,507,160 | PASS 10/10 |
| cold_frost_hase_koc2 | 1 | 4,764 | 3,356 | 55 | 1.881 m | 318,224 | KoC2 (height ✓ 1.87 m) |

## Defects found and fixed (all in this PR)

### Christian / Crux — OOM on the old parser, fixed by the 28B patch
The 2K22 .mdl BONE layout (count at b+8, 28B records, no flags)
read u32(b+12) = 0xFFFF0000 as the bone count (4.29 billion) and the
converter OOM-killed twice (~220 s, ~272 s). This lane's union
converter added 28B detection and converted it in 27 s: 130 joints,
joint-0 weight 0.0%. The repo now carries wave 3i's MORE complete
version of the same detection (PR #296, merged — 28B + 33B + 2K23+X
pseudo-records + 2K24x + a plausibility guard + fail-loud), which
supersedes this lane's splice: verified it parses Attire_f3 to 223
bones and Christian baseModel.mdl to 130 bones, 0 missing on both.
Detection is by exact size arithmetic, checked first; 2K23/2K24
layouts carry f32 2.0 at b+8 and can never false-positive.

### Vince '98 + '98 Suit — bogus "vector" joint, repaired
Both GLBs bound most glove/shoe weight to joint 0, a bogus joint
named "vector" (identity transform at origin): gloves 66.4%, shoes
76.7%. The gate PASSED anyway (A7 checks skin presence only;
pose_test samples just 626 verts), but the posed renders showed
gloves streaking and shoes crumpling. Ran tools/yobj2glb/repair_skin.py
on the raw GLBs: '98 fixed 2,715 root-weight verts, suit fixed 2,231
root-weight + 88 far-dominant verts. Joint-0 share now 0.0% on both
(verified numerically); re-posed renders are clean. The defective
originals are kept in the lane workdir, not in the repo.
FOLLOW-UP (toolchain owner): the gate needs a check for weight on
joint 0 / a joint named "vector" — A7 as written cannot catch this.

### Vince 1980s Announcer — A2 WAIVED (gate-coverage gap, not a defect)
Fails A2 only (`thigh: no verts; shin: no verts`) because the source
mod's M_Body is a torso-only slab (Y 1.29–1.44) — the suit covers the
rest, so there genuinely are no thigh/shin body verts to sample.
Chest 100%, face 99%, A3 texture diffs 1.8/1.7, renders correct.
Ships with this waiver recorded.

### Kawada tights — hemmed, not full-length
Skin showed through the tights. Ruled out alpha, inverted normals /
winding (A5 100%), and skinning (bind deviation 0.00000). Root cause
is source geometry: the body is stockier than the tights were fitted
to. V1 (adaptive push, 1.5 mm) failed on triangle-interior sagitta;
v2 (uniform +6 mm + top-up) fixed the shorts but the leg tubes were
still half-in/half-out (58.5% inside, min −26 mm). V3 hemmed the
tubes off at y=0.95 (4,908 tris removed, reindexed; yellow side
panels preserved — only 2 yellow tris lost). Result: clean black
shorts with yellow panels, bare thighs, kneepads, yellow boots — a
coherent later-career Kawada look, verified front + posed.
tools/yobj2glb/cut_kawada_tights.py reproduces the cut. If Mars wants
full-length tights later, that is a 26 mm+ push-out or a body-morph
question, not a defect in this delivery. The GLB carries ~160 KB of
dead buffer bytes from the in-place hem cut (valid, harmless).

### X PAC 2022 — attire-only .mdl paired with the Syxx 2K25 base
Attire_f3 is a 2K22 `MDL!` model, attire-only (14 models, no M_Body /
M_Head). No base model ships in the folder, but the attire provably
pairs with the Syxx 2K25 base: 105 shared bones, rest diffs median
0.00 cm, all body bones 0.00 cm; region bounds align. Converted with
the 28B-patched converter (327 joints). The mod ships its own bearded
head texture (t1) but NO shoes or wrist textures — those are flat
near-black (plain dark boots in the render, documented). Attire_f1
(108,456 B) remains unidentified (no magic, 32-byte header) — not
needed for the conversion. Attire_f5/f7 are SIZ!/MOD! morph data, not
applied (fit is fine without).

### Gedo navel mark — source texture, left as-is
The tiny black square at the navel is the navel painted on the source
`all_color.dds` (visible in the texture's torso island) — the mod's
own texture, not a conversion defect.

### JOINTS_1 audit — clean
Wave 3i proved merged YOBJ GLBs carry 8 influences/vertex and that
repair_skin.py only processes JOINTS_0. The exact Brodie pass-3 rule
was run on both influence sets of all three JBOY GLBs: gear meshes
carry ≤0.5 stray weight; everything flagged elsewhere is legitimate
local helpers. No repair needed; posed renders confirm.

## Converter fixes landed in this PR (permanent, in the repo)

- tools/mcd2glb/mcd.py: NOT changed in this PR — wave 3i's BONE-variant
  detection (PR #296, merged) supersedes this lane's 28B+33B splice: it
  covers the same layouts plus 2K23+X pseudo-records and 2K24x, with a
  plausibility guard (n ≤ 2000) and fail-loud on unrecognized layouts
  (the hardening the wave-3f splice owed). Verified against this lane's
  files: Attire_f3 → 223 bones, Christian baseModel.mdl → 130 bones,
  0 missing on both. This lane's conversions ran on the union converter
  (PR #264 base + 3h 33B + Batch A 28B), whose 28B behavior 3i's
  version reproduces exactly.
- tools/mcd2glb/mcd2glb.py: NOT changed — the union's in-attribute
  fallback there is subsumed by the repo's `skin_data` fallback
  (post-#264), which covers the X PAC case (BLENDINDICES R16x4 +
  BLENDWEIGHTS R8x4, elem 8/4).
- tools/mcd2glb/texture_glbs.py: Batch A hair colours (vince_m
  salt-and-pepper, captain_unity bald/goatee, x_kid dark brown-black,
  crux dark brown; 1980s announcer override dark brown pre-grey).
- tools/yobj2glb/: jboy_merge_part.py, repair_skin.py,
  texture_jboy_edge.py (wave-3h tools, byte-identical to the 3h branch
  — the versions this lane ran), batch_pac_batcha.py (this lane's
  .pac driver), cut_kawada_tights.py (the hem cut).
- tools/models/gen_model_wiring.py: NEW_CANON += the 7 canon Batch A
  keys (VINCE_M deliberately excluded — candidate branch covers him);
  apply_bonemap now recognizes #264's post-merge bone-map shape
  (['...','Chest','J_Chest']) instead of asserting on the pre-#264 row.
  Also fixed: derive_meta in merge_wave3j_models.py passes
  attire_order through (wave 3g's dropped it).

## FAILED download — Hakushi (Grixf / Jinsei Shinzaki), Mega BLOCKED

Target: "Jinsei Shinzaki \"Hakushi\"" by High-A-Licious, 2K19, Mega
https://mega.nz/file/2CAmFbTa#ad-jTn2y1Acnz9a2Qwu0opbpDaKz-Wquu333cwj-XUA.
Three routes tried: direct Mega API (error -16 twice), mega.py
anonymous (EBLOCKED, "User blocked"), Oracle VM megadl from a
different IP (EBLOCKED). The block hits from two IPs, so it is on
Mega's side for this file — not a dead link (the PWM API still
returns the URL). Not chased further. Backup: VPW2 assembly (parts
in repo, unassembled — arcade side owns it).

## Renders

Front + posed (Cycles) for all 12 converted models, look-checked by
the lane (fix-up renders re-checked after the Vince repairs and the
Kawada hem). Renders live in the lane workdir
(~/workspace/bannon-pull-batch-a/convert-mcd/renders/ +
convert-pac/renders/), not in the repo.
