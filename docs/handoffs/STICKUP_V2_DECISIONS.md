# STICK UP entrance v2: decision log

**Release:** Bannon release `stickup-entrance-v2`
(https://github.com/mhvnsnt/Bannon/releases/tag/stickup-entrance-v2) —
delivered 2026-10-14 ~7:00 PM CT.

**What this is:** WHY each production call was made on v2, so the method is
reproducible from decisions, not just commands. For the commands, see
`docs/production-bible/ENTRANCE_VIDEO_METHOD.md` (the method bible),
`stickup/entrance-v1/edit.json` (the v1 EDL), and
`docs/handoffs/STICKUP_V2_STATUS.md` on branch `stickup/hq-model-v2`
(PR #77, "Rig repair pipeline + STICK UP entrance arena stage (adds only)").

**What I actually did:** read the docs, EDLs, proof/provenance files and PR
bodies listed above. I did not watch the video — nothing here claims to.

## The one decision that drove everything

**v2 is identical to v1 — same shots, timing, cameras, arena, and "Out My
Body" audio. The ONLY change is the model**, which becomes the full-quality
original with repaired weights. Nothing else was touched because v1's
structure was already approved; the defect was the model, so the fix was the
model. v1 is never overwritten: v2 is built as a new EDL (`edit_v2.json`,
`frame_roots = [eng_v2/full, eng/w3a, eng/w3b, eng/w3c, eng/w2]`) and a new
deliverable, per the in-place-edit method (bible §11).

Scope notes from the status doc: Brutal Fist stays on the decimated models.
Owner scope change after delivery: skip the HQ swaps in the other games —
PR #78 ("model swap and repoint") stays a draft, unmerged.

## Shot structure and why each shot exists

The v1 EDL (1502 frames, 30 fps, 50.051 s) is the arc the v2 follows exactly.
The arc mirrors the approved reference
(`pocket-studio:.videos-backup/game-bannon-stickup.mp4`: title card → ring
footage → end card), rebuilt as a real-rig arena entrance. Every shot's
`b0`–`b1` is locked to the 133 BPM beat grid (`stickup/audio/stickup_beats.json`,
266 beats; the owner-supplied 50 s cut of "Out My Body" by GMG JackBoy is the
clock — the music drives the cuts, not the other way around).

| Shot | Beats | Time | Why it exists |
|---|---|---|---|
| SU_S1A_TRON | 0–12 | 0–5.6 s | Cold open: dark arena, titantron emblem pulsing, slow push-in. Classic entrance build — the brand lands before the man. No fighter, so the v1 ENG frames were reused verbatim. |
| SU_S1B_NAME | 12–24 | 5.6–9.6 s | Titantron close: STICK UP + lower-third name card (AMERICUS, GEORGIA \| 6'1" \| 155 LBS). The billing reveal — who he is, where he's from, his size — on-screen in canon words. No fighter; reused from v1. |
| SU_S1C_SIL | 24–35 | 9.6–13.2 s | Silhouette at the top of the ramp in front of the titantron. The tease: you see the shape, not the man. |
| BLACK | 35–37 | 13.2–13.9 s | 20 frames of black on the music's own dropout. Dead air is deliberate — it makes the DROP hit harder. Marked intentional in the grid, same as the bible's El Toro cut. |
| SU_S2A_WALK | 37–45 | 13.9–16.7 s | THE DROP: low front tracking walk (chain + pink cargos) with a 0.15 s flash at the hit. The walk-out is the entrance; everything before it was preamble. |
| SU_S2B_SIDE | 45–49 | 16.7–18.3 s | Side tracking, full body — shows the whole look in motion. |
| SU_S2C_BACK | 49–53 | 18.3–19.8 s | From behind: dreads, walking toward the ring — the departure frame. |
| SU_S2D_CLOSE | 53–57 | 19.8–21.4 s | In the ring, medium close on chain/face — now you're with him. |
| SU_S3A_GUNS | 57–62 | 21.4–23.4 s | Finger guns, pumping on beats. Taunt 1: the gimmick lands on the grid. |
| SU_S3B_CRUCIFIX | 62–67 | 23.4–25.3 s | Arms-spread crucifix, hits beat 63. Taunt 2: the pose that proves the rig (this frame and GUNS are the v1↔v2 side-by-side stress frames). |
| SU_S3C_KISS | 67–72 | 25.3–27.3 s | Kiss blown to the crowd, released on beat 69. Taunt 3: connects him to the crowd. |
| SU_S3D_WHIP | 72–77 | 27.3–29.5 s | Dread-whip headbang on every beat. Taunt 4: the dreads are his silhouette — show them moving. |
| SU_S4A_SHUFFLE | 77–80 | 29.5–30.8 s | Pre-finisher shuffle, opponent staggers — the match starts. |
| SU_S4B_TF | 80–84 | 30.8–32.7 s | Twisted Faith: facelock + twist. Finisher 1 of 2 from canon. |
| SU_S4C_TFHIT | 84–88 | 32.7–34.5 s | Twisted Faith impact ON beat 84 + "TWISTED FAITH" title with a 0.25 s flash. The impact is the shot's reason to exist — the title certifies it. |
| SU_S4D_CLIMB | 88–93 | 34.5–36.8 s | Turnbuckle climb — sets up the high spot. (Known v1 issue: it's a pose blend, not mocap.) |
| SU_S4E_PERCH | 93–96 | 36.8–38.2 s | Perched on top, arms out on beat 93 — the held breath before the dive. |
| SU_S4F_AIR | 96–101 | 38.2–40.5 s | Swanton Bomb: leap on beat 96, airborne — the risk moment. |
| SU_S4G_SWHIT | 101–107 | 40.5–43.2 s | Swanton impact ON beat 101 + "SWANTON BOMB" title with a 0.25 s flash. Finisher 2, same treatment as TF. |
| SU_S5_CLOSE | 107–114 | 43.2–46.4 s | Wild-energy close-up dread whip; taglines at beats 107/111: "THE ENIGMATIC GANGSTER", "THE FLAMBOYANT FLEXER". Character thesis in two lines, after the action proved them. |
| END_CARD | 114–end | 46.4–50.1 s | End card; pulse on beat 121; fade to black. The billing closes the book. |

## Tron, lighting, title-card choices

- **Titantron:** emblem pulse cold open (S1A), then the STICK UP name close
  (S1B). The arena is saved as a reusable stage in PR #77:
  `stages/stickup-entrance-arena/` (arena.ts + `tron_emblem.png`,
  `tron_name.png`) — the owner's standing rule: save the stage, don't rebuild
  it per video.
- **Lighting/arena:** identical to v1 — that was the whole point of the
  swap-only decision. The FIGHTER spec for v2 drops the v1 hacks (see armpit
  triage below) because the model no longer needs them.
- **Cards/titles:** lower third (AMERICUS, GEORGIA \| 6'1" \| 155 LBS) in S1B,
  finisher titles on the impact beats (TWISTED FAITH, SWANTON BOMB), two
  taglines in S5, end card with billing. Every on-screen word traces to the
  character card (`stickup/STICKUP_CHARACTER_CARD.md`); the real name
  Andre Curtis appears nowhere (verified in v1's contact sheets per PROOF.md).

## The armpit triage — why `transfer --limb-separate`

**Why this fix:** the v1 model (decimated to 12,633 verts / 18,000 tris) was
auto-skinned with three defects (RIG_REPAIR_PIPELINE.md worked example):
1. the auto-skin glued the hands and forearms to the hips → **ghost hands at
   the hips** whenever the arms moved;
2. torso-side skin was weighted to the arm → **wings** (skin webbing between
   arm and torso);
3. the v1 render hid both by **culling stretched triangles at render time
   every frame** (the `armFix`/`webCull` hacks in the FIGHTER spec) → and that
   culling **made the holes**.

**Why `--limb-separate`:** the transfer finds the highest cut where both arms
separate from the body (0.383 m for STICK UP) and binds every limb ring below
that cut to its nearest arm or finger bone; the fused armpit band is assigned
to the upper arm. That is exactly the surgery ghost-hands-and-wings needs —
it un-glues the hands from the hips and re-roots the wings onto the arm.
105,861 verts moved onto the arm/finger chains. Result: 0 zero-weight verts,
1 island, 0 floating parts, 0 seam tears — and **render-time culling is OFF**
(the hacks are dropped from the v2 FIGHTER spec), so nothing gets punched out
of the mesh at render.

The HQ source is the owner's banked original: Bannon commit `6559f3cbda`,
`assets/models/STICKUP.glb` — 1,117,762 verts, 1,993,339 tris, three 4096²
textures, SHA-256 `d4bc9455…a4c8a527`. `--cut-fused` (experimental) was NOT
used: it left 266 open edges. The output keeps the canonical 58-joint
`mixamorig:` skeleton and inverse bind matrices, so every existing clip still
plays.

**Why skeleton refit was deferred:** the remaining stretch is at the armpit
because the 58-joint skeleton's arm bones sit about 5 cm outside the mesh's
real shoulder and elbow. Weights can't fix bones that are in the wrong place —
that needs a skeleton refit, which is the pipeline's next step (not this one).

**The honest gate numbers** (`rig_check`, p99.9 edge stretch, threshold **2.5**,
six standard clips — from PR #78):

| clip | v1 model | HQ (v2) |
|---|---|---|
| idle | 16.6 | 9.9 |
| walk | 18.8 | 12.1 |
| jab | 36.7 | 13.1 |
| kick | 49.4 | 16.5 |
| hit_react | 39.0 | 14.1 |
| knockdown | 52.9 | 17.1 |

**BOTH FAIL the 2.5 threshold.** The HQ model is 2–3× better on every clip and
shipped anyway because the residual is a bone-placement problem (skeleton
refit), not a weight problem — re-running weights would not move these
numbers. The v1 numbers (16.6–52.9) are why the swap happened; the HQ numbers
(9.9–17.1) are why the swap was enough for v2.

## What is still broken

- **The Finesse opponent model.** All versus shots (S4A–S4G) use
  `NPC_FINXSSE.glb` — a STAND-IN roster NPC (per the v1 PROVENANCE.md), never
  repaired. Its visible weight artifacts are still in the shipped v2. v2 fixed
  STICK UP; it did not fix Finesse.
- **The gate still fails** (see table above) until the skeleton refit lands.
- PR #78 stays a draft per owner scope change; `tools/rig_repair/` is slated
  to move into western-heart rather than live in the Bannon bible (status
  doc, still to do).

## Deliverable facts (from the status doc)

- v2: 1920×1080, 30 fps, 1502 frames, 50.07 s. Audio PCM hash matches v1
  exactly. SHA-256 `f47f06c24c8c9125d3c1913a39066c2fdeacd1d7af89bc6877f642eee9f932e0`.
- Mobile: Constrained Baseline 720p, faststart, 7.6 MB, SHA-256
  `fd8d0de4041d84ab5d8472c22135880447f43e0317bb966a296657c85381734b`.
- Side-by-side v1|v2 still (crucifix + guns frames): SHA-256 `65fa4ef1…489551`.
- Drive (mobile copy):
  https://drive.google.com/file/d/1aVZeSF127v4jq3OFQfs9KJTRKICVXp6p/view

## Related

- Owner instruction that started this lane (PR #77, verbatim): "use the
  original high quality stick-up model ... rig and get the high quality stick
  up model straight from the original file" (Oct 14).
- Owner's spelling rule: STICK UP, no hyphen — the real name is never shown.
