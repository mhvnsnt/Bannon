# Bannon — Models Fighting: real models, real decoded moves, visible proof

Date: 2026-11-22. Repo: `mhvnsnt/Bannon` (private). Work dir: `~/workspace/`.
Coordinator record synthesising three lanes: inventory, fighting demo, wiring/gaps.
Full lane records: [bannon-models-inventory.md](sandbox://workspace/bannon-models-inventory.md),
[bannon-models-fighting/DEMO.md](sandbox://workspace/bannon-models-fighting/DEMO.md),
[bannon-models-fighting-wiring.md](sandbox://workspace/bannon-models-fighting-wiring.md).

## 0. Headline — honest first

**Models ARE fighting, in a demo — not yet in a real match, not yet in the game.**

- **Decoded: 135 unique mod clips landed** (137 manifest entries, 2 duplicate hashes), 135/135 `ok`, 135/135 `finite`, 49,389 frames, 27 motions, 60 fps. This supersedes the earlier "0 decoded / decoded/ empty" state.
- **Demo plays real decoded clips:** Finn Bálor 2019 vs Big Cass in a ring. **Coup De Grace 2 is fully verified** — perch, dive, double-foot-stomp impact on Cass's torso, pin cover, walk-away — eye-checked frame by frame, plus a 5.8 s video at true speed. Powerbomb H-Bomb 1 contact segment also verified (leg grab f100, pin cover f200).
- **Live in a real match: still exactly ONE clip** — the chop, motion 4662 'Reach – Chop' (138f, PR #353). Everything else is demo/viewer playback, draft bricks, or repo-only data. No decoded mod clip is merged, appended, or playable on the hosted build yet.
- **Models in hand locally: only 4 fighters.** Finn (best), Big Cass, Elias, Enzo — all rigged/skinned, 0 embedded animations, 0 embedded textures, max 4 influences/vertex (none 16-influence). The 80 stock GLBs / 936 charIds are repo-only; 0 stock GLBs on disk.
- **No idle/walk/run loops in hand. No paired-move runtime exists. No clip-driven impact timing. No active ragdoll.** Those are the gaps to a real match, listed in §5 with exact blockers.

## 1. Models in hand — measured from disk

Location: `~/workspace/bannon-list3-work/glb/` (same 4 mirrored in `glb-textured/`).

| Rank | Model | Bytes | Nodes | Meshes/prims | Tris | Verts | Skin joints | Distinct JOINTS_0 | Max infl./vert | Embedded anims | Embedded images | J_Opponent | Rigged? |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| 1 — best | Finn Bálor 2019 (`finn_balor_2019.glb`) | 3,551,084 | 195 | 17/17 | 71,927 | 50,134 | 177 | 125 | 4 | 0 | 0 | Yes | Rigged/skinned |
| 2 — next-best | Big Cass (`big_cass.glb`) | 4,040,840 | 190 | 14/14 | 90,344 | 57,745 | 175 | 121 | 4 | 0 | 0 | Yes | Rigged/skinned |
| 3 | Elias (`elias.glb`) | 3,706,116 | 330 | 19/19 | 72,333 | 48,590 | 310 | 250 | 4 | 0 | 0 | Yes | Rigged/skinned |
| 4 | Enzo Amore (`enzo_amore.glb`) | 3,580,532 | 483 | 20/20 | 72,224 | 46,280 | 462 | 409 | 4 | 0 | 0 | Yes | Rigged/skinned |

- All glTF 2.0, 1 skin, 1 material, 0 embedded animations/images. No motion lives in any model file.
- All carry only `JOINTS_0`/`WEIGHTS_0` (VEC4) — **max 4 influences/vertex; none is 16-influence**. The Cody/Punk/AJ/Flair 16-influence claim (PR #264 converter fix merged 2026-11-22 04:01 UTC) cannot be verified locally — no such GLB on disk. Re-conversion wave for every other 2K GLB still owed.
- Elias (132-joint hair rig) and Enzo (285-joint hair rig) rank 3/4 for that reason.
- `J_Opponent` exists as a node in all four GLBs — a node name / paired-opponent root, not a second skeleton, not clip data. No runtime code reads it as a clip actor.
- Demo pairing: **Finn (attacker) vs Big Cass (receiver)**.
- Folder total: 4 fighters = 15,078,128 B, 308,828 tris, 202,749 verts. The other 13 files in that folder are weapons/props, not fighters.
- **80 stock GLBs / 936 charIds: repo only, 0 files locally.** Queue lives in `mhvnsnt/Bannon` PRs #358–#367/#385; named stock examples in docs (e.g. iyo_sky 103,798 tris) are repo-side figures, not local files. PR #388 (open) puts 587 fighters on the roster, but 894/936 models are Tier-4 gated and model-less fighters fight on one shared archetype body; real 2K26 moves indexed but NOT pinned into the 439 `roster_movesets` slots.

## 2. Animations in hand — per-animation status

| Item | Status | Evidence |
|---|---|---|
| Mod packs (Dexter + Golden), 35 moves / 137 `.clip` files | **Decoded — 135 unique clips** (manifest 137 entries, 2 dup hashes `1145318C3C435AC2`, `5C87C5834969F791`) | `bannon-modded-move-packs/decoded/raw/`: 135 JSONs, 135/135 ok, 135/135 finite, 74–841f, 49,389 total, tracks 26×30 / 64×25 / 73×80, 27 motions, 213 MB |
| Staged-24 first batch (4 moves) | **Decoded — 24/24** | `decoded/raw-staged/`: 24 JSONs + manifest, all also in `raw/` |
| Coup De Grace 2 clip `45139a000` / `3F4D42E950B75DE4` | **Decoded, verified, played** | 346f (not 345 — Adef counts last frame index), 60 fps, 5.767 s, 73 tracks, `reduced:true`, `used_bits:204811`, ok+finite |
| Chop 4662 'Reach – Chop' (138f, 73 tracks, PR #353) | **Live in repo only — NO clip JSON in workspace** | No `motion_id` 4662 in any of 135 raw clips; no `*4662*` clip file on disk |
| 2K26 stock clips (PR #231: 169 decoded / 97 landed in repo; 4,779 of 4,829 not yet decoded) | **Repo only — none in workspace** | No `assets/moves/2k26/clips-animit/` checkout in workspace |
| 2K26 baked STUDIO clips (150) | **Merged to `muse/web-upgrade` only (PR #352, 2026-11-22 19:51 UTC), NOT main, NOT live** | Engine half still owed |
| VPW2 movesets (98 wrestlers / 14,118 moves) | **Merged to main (PR #128, 2026-11-21 15:25 UTC); 0 VPW2 clips play** | Data in `assets/moves/vpw2/`; NPY→Bannon conversion + retarget owed; 5,291 moves have verified receiver (P2) clip |
| Idle / walk / run loops | **MISSING — no clip in hand** | Locomotion today = frame 0 of the chop. Only source: 4,779 undecoded bank records |
| Dive / submission clips | **MISSING** | `poseDive` fully procedural, Frog Splash data-only; no `poseHold`/`poseSub`. No Swanton/RKO clip in any searched source |
| 8 defs-only Golden moves (incl. Middle Rope Bomaye) | **No clips exist — not decode failures** | `.move` + Adefs only, reuse stock clips by ID |

## 3. The fighting demo — what actually plays

Demo: [bannon-models-fighting/demo.html](sandbox://workspace/bannon-models-fighting/demo.html)
(serve over HTTP from `~/workspace`, e.g. `python3 -m http.server 8902`; three.js r160 vendored in `vendor/`, no CDN).
Registry: [bannon-models-fighting/clips.json](sandbox://workspace/bannon-models-fighting/clips.json) — **27 moves / 135 clips, 18 with receiver pairs**. Build note: [bannon-models-fighting/DEMO.md](sandbox://workspace/bannon-models-fighting/DEMO.md).

Playback: clip JSON `bones[{hash,t:[[x,y,z]],q:[[w,x,y,z]]}]`, 60 fps, cm, +X left / −Y up / −Z forward, `q` absolute local quaternions, `t` offsets from rest local translation. Bone hash = FNV-1a-64 of joint name (proven: FNV("J_Root")=`1F4DA262FC146772`); 72/73 tracks map per clip, 1 unmapped track is an all-zero/identity no-op. Coordinate conversion verified against GLB rest poses for all 166 joints (worst diff 0.0001): `three_t=(x,−y,−z)/100`, `three_q=QD·q·QD⁻¹`, `D=diag(1,−1,−1)`. Receiver: a move's `b` clip (same motion_id, longest b) plays on Big Cass frame-synced; where the clip provides J_Opponent, the receiver group is set every frame to the attacker's J_Opponent bone world transform. Pairing rule (longest a ↔ longest b per motion) is best-available, NOT game-verified. Ring used: `bannon_ring.glb` (complete rebuilt ring), not a raw 2K26 kit assembly — stated honestly. Models render untextured (0 embedded textures in the GLBs) — files as they are, not a render failure.

### Coup De Grace 2 — PASS, real contact (showcase)

Attacker `3F4D42E950B75DE4` ([45139a000], 346f, 73 tracks) + receiver `44702D8ACFA6B6F9` ([45000b050], 268f). Mat at clip y=+133.32 cm; clip y=0 is top-rope level; dive apex ~268 cm above mat is decoded data. Two 1-frame pops at f175/f225 are authored segment cuts, played as-is.

- [cdg2_f60.png](sandbox://workspace/bannon-models-fighting/renders/cdg2_f60.png) — Finn perched on top turnbuckle, Cass flat at centre.
- [cdg2_f175.png](sandbox://workspace/bannon-models-fighting/renders/cdg2_f175.png) — launch, leaving the turnbuckle.
- [cdg2_f190.png](sandbox://workspace/bannon-models-fighting/renders/cdg2_f190.png) — dive apex, horizontal mid-air ~2.7 m above mat.
- [cdg2_f207.png](sandbox://workspace/bannon-models-fighting/renders/cdg2_f207.png) — descending feet-first onto Cass.
- [cdg2_f224.png](sandbox://workspace/bannon-models-fighting/renders/cdg2_f224.png) — **IMPACT: Finn's feet planted ON Cass's torso.**
- [cdg2_f250.png](sandbox://workspace/bannon-models-fighting/renders/cdg2_f250.png) — pin cover.
- [cdg2_f345.png](sandbox://workspace/bannon-models-fighting/renders/cdg2_f345.png) — walk-away, Finn standing, Cass still flat.
- Video: [cdg2-coup-de-grace.mp4](sandbox://workspace/bannon-models-fighting/renders/cdg2-coup-de-grace.mp4) — 346 frames, 1280×720, 87 frames at 15 fps, 5.8 s true speed, verified by extracting frames 10/43/60 from the finished file. Frame sequence in `renders/cdg2_seq/`.

### Powerbomb H-Bomb 1 — PASS with caveats

- Segment a000/b000 (`1145318C3C435AC2` + `B7C01770AB5C3D5B`, 407f each) — contact verified: [1145318C_f100.png](sandbox://workspace/bannon-models-fighting/renders/1145318C_f100.png) (Finn holding Cass's raised legs), [1145318C_f200.png](sandbox://workspace/bannon-models-fighting/renders/1145318C_f200.png) (pin cover). Receiver drifts to east apron edge by f300 — clip data, noted.
- Segment a090/b090 (`86AD64B016B7A4BB` + `26706CA997A9D488`, 464f each) — [86AD64B0_f0.png](sandbox://workspace/bannon-models-fighting/renders/86AD64B0_f0.png), [86AD64B0_f116.png](sandbox://workspace/bannon-models-fighting/renders/86AD64B0_f116.png), [86AD64B0_f232.png](sandbox://workspace/bannon-models-fighting/renders/86AD64B0_f232.png), [86AD64B0_f348.png](sandbox://workspace/bannon-models-fighting/renders/86AD64B0_f348.png), [86AD64B0_f463.png](sandbox://workspace/bannon-models-fighting/renders/86AD64B0_f463.png) — setup/walk portion, **no contact in sampled frames**; do NOT present it alone as "the powerbomb slam". Ground-staging bug found and fixed (fixed corner start parked receiver half off north apron; ground clips now centre receiver at f0).
- Honest fallback: [bind_pose.png](sandbox://workspace/bannon-models-fighting/renders/bind_pose.png) — both rigs in T-pose under banner "BIND POSE — NO CLIP LOADED, NOT A MOVE".

## 4. Wiring toward a real match — subsystem status

Full audit: [bannon-models-fighting-wiring.md](sandbox://workspace/bannon-models-fighting-wiring.md).

| # | Subsystem | Status |
|---|---|---|
| 1 | Live attack clip — chop 4662 + stance frame 0 | **LIVE** (PR #353 merged) — only live clip |
| 2 | 2K26 landed clip bank (97 clips, 26 motions) | LANDED-NOT-LIVE |
| 3 | 2K26 baked STUDIO clips (150) | Merged to web-upgrade only, NOT main, NOT live (PR #352) |
| 4 | Move-execution seam (clip → fought move) | **BLOCKED — PR #130 open**; no longer stacked on #117 (merged); only gate is Mars's review |
| 5 | Side-by-side move viewer | **BLOCKED — PR #147 open**; no longer stacked on #142 (merged); only gate is Mars's review |
| 6 | VPW2 movesets | Merged to main (PR #128); 0 clips play; conversion + retarget owed |
| 7 | Mod-pack decode (35 moves / 137 clips) | **DECODED + VERIFIED in workspace; NOT landed, NOT live** |
| 8 | Clip resolver (refuses until decode proof) | DRAFT BRICK (`BANNON_FILL_GAPS_WIRING.html`, 19/19 harness) |
| 9 | `playMatch` tick hook | DRAFT BRICK — **no engine call site exists** |
| 10 | Diving finishers brick | DRAFT BRICK (`fallback:'none'`; all archetype `clipId:null` until `applyDecodedClips`) |
| 11 | Moveset creator → match wiring | DRAFT BRICK, creator only — **no match call site**; registry still says `decoded: 0`, needs `--decoded=` / `applyDecoded()` refresh |
| 12 | Comebacks + multi-man brick | DRAFT BRICK (27/27 self-test) |
| 13 | Idle / walk / run loops | **MISSING** |
| 14 | Paired moves via J_Opponent / J_Dock / J_FootIK | **MISSING — no runtime code reads them** (`BANNON_K26` skips them; bricks mention them only in prose) |
| 15 | Clip-driven impact timing | **MISSING** (Adef `429398639` proven unstable — do NOT use as impact frame) |
| 16 | Root motion (2K26) | **MISSING** (PR #148 is 2K19-only, open) |
| 17 | Skinning 4 vs 16 influences | **MISSING wave** (converter fix merged PR #264; re-conversion owed) |
| 18 | Twist/helper joints | **MISSING** (left at rest; candy-wraps forearms) |
| 19 | Active ragdoll (euphoria-style) | **MISSING** (Rapier pinned 0.14.0, do NOT bump) |
| 20 | Dive + submission clips | **MISSING** |
| 21 | Other games (2K19/Tekken/KoC2/WE/WMXIX) | PARTIAL / MISSING |
| 22 | Repo landing path | DRAFT PREP ONLY — nothing pushed (no `gh` auth / clone in sandbox; VM-only) |
| 23 | Deploy lists (phone/APK) | MISSING-VERIFICATION (both lists must be checked per batch) |
| 24 | Phone proof (`phone_play` census) | **MISSING — no fresh census** (baseline 617,185 tris / 77 skinned) |

## 5. Top 5 blockers (in order)

1. **PR #130 (move-execution seam) is open** — decoded clips can be played, not fought with, until it merges. Only Mars's review remains.
2. **Nothing decoded is landed** — 135 verified mod clips are workspace-only; landing needs `gh` auth + repo checkout on the VM (branch `muse/all-animations-mod-moves` → `muse/web-upgrade`).
3. **No idle/walk/run loops, and no paired-move runtime** — locomotion is frame 0 of a chop; 4,779 undecoded bank records are the only locomotion source; no code reads `J_Opponent`/`J_Dock`/`J_FootIK`.
4. **FK roles not fully assigned** — only 12 FK plots for 27 moves; resolver (`registerDecoded()`) requires an FK-assigned role and will refuse every clip until they are.
5. **Deploy/CI gate broken** — CI down for billing (Pages frozen run #213, 2026-10-14); a merge is not "in the playable build" until proven on the phone with a fresh `phone_play` census.

## 6. Ordered run-sheet to a real 1v1 match

1. Reconcile decode state (done in workspace: 135 unique / 135 PASS) + rebuild creator registry (`build_moveset_creator_moves.py --decoded=…` / `applyDecoded()` per move).
2. FK-assign attacker/receiver roles, one clip per move (first pair: CDG 2 attacker `45139a000` + receiver candidate `45139a040`).
3. Recover 2 missing Adef clips (`55144a000` Shooting Star 272f, `42208a000` Stinger Splash 374f) via 2K26 bank clip-name search (VM, repo banks).
4. Decode locomotion batch (VM): idle/walk/run first, then next strikes.
5. Land decoded mod clips in repo (VM): branch `muse/all-animations-mod-moves` → `muse/web-upgrade`, CHECKPOINT first, `assets/moves/2k26/clips-animit/` + refresh `clips-manifest.json`.
6. Merge PR #130 (Mars review).
7. Wire first real move through seam: Coup De Grace 2 via `wireCoupDeGrace` → `applyDecodedClips({super_stomp: 45139a000})` → `resolveFinisher` → tick hook → `playClip` → `impact` → `afterDiveWinCheck`; prove with `rig2k_probe.cjs` + `k26_play_truth.cjs` + live Toxin-vs-Locomotive match.
8. Append bricks + deploy-tree check (both lists) in dependency order (`BANNON_MATCH_ENGINES` first).
9. Clip-driven impact timing (impact frame from decoded data + FK, never Adef `429398639`).
10. Paired moves (new runtime reading attacker's `J_Opponent` track per frame; verify in side-by-side viewer after PR #147 merges).
11. Root motion (2K26 equivalent of PR #148).
12. Skinning + twist wave (re-convert all 2K GLBs with fixed converter, `fix_2k_euler.cjs --sweep`, twist driver).
13. Active ragdoll on top (separate lane, after paired moves play).
14. Prove 1v1 on phone (hosted build, fresh `phone_play` census + `report.json`).
15. Scale out one batch at a time: VPW2 conversion → Tekken pairing → 2K19 PAC → dive/submission → multi-man → PR #388 fighter/moveset pinning.

## 7. What is NOT working and why

- **No move fights in a real match yet** — PR #130 unmerged; no engine call site for the tick hook; creator has no match-side consumer.
- **Chop cannot be played in the local demo** — its JSON is repo-only (PR #353); pull it if the demo is to play it.
- **Creator still gates moves as "needs decode"** — registry not refreshed with the landed decodes.
- **Models are untextured in the demo** — 0 embedded textures in the GLBs; textures must come from the 2K texture pipeline.
- **Ring in demo is `bannon_ring.glb`**, not a raw 2K26 kit assembly.
- **Powerbomb a090/b090 has no contact** — it is the setup/walk segment; contact is in a000/b000.
- **CDG has two 1-frame authored segment-cut pops** (f175/f225) — played as-is, not smoothed.
- **PR states are workspace records** — re-verify live on the VM before citing in a PR.
- **`/tmp` (512 MB tmpfs) hit 100% full** during the demo lane (another lane's 428 MB `portpacks-perbank`); video check frames were written to workspace instead and deleted after checking.
