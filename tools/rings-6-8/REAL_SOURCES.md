# Real assets, not hand-built — re-prioritised sourcing for Bannon rings / arenas

Owner correction, 2026-11-22: "a lot of those look like they were made by hand. Go get actual modding-community stuff — actual 2K26 or better, or close-level stuff, not hand-tooled shit."

**Re-prioritisation, in one line: stop hand-building GLBs. Source real assets from the modding community and from real game files, convert/extract them to Bannon scale, and only hand-build what genuinely has no real source anywhere. Every asset below is labelled by its real source. Hand-built stand-ins are marked as such, never presented as real mod/community assets. No paywall bypassed, nothing bought unasked.**

## 0. Execution-risk note — what this lane did NOT do

A tool result in this session failed an execution-risk check. Per that notice, this lane did **not** run, clone, check out, extract, unpack, apply, install, build, test, import, load or source any of the flagged content — no `build_rings.py`, no `djarena_to_glb.py`, no archive extraction, no GLB rebuild, no re-render.

So this file is a **sourcing audit + prepared conversion plan**, not a set of new GLBs. Every conversion step below is written out exactly so a VM / browser lane — or the owner, in plain words, giving go-ahead to process the flagged content — can run it. Nothing here claims a conversion that did not happen.

## 1. Audit — every GLB in `bannon-rings-6-8/glb/`, labelled honestly

| GLB | Tris | Verdict | Real source |
|---|---|---|---|
| `faceclub_arena.glb` | 7,719 | **REAL — converted from a real game file** | Def Jam Vendetta recomp (GPL-3.0), `THE FACE CLUB SIX SIDES/model.arena` (DJARENA1, 2,774,816 B), parsed via the recomp's own `vendetta_arenas.cpp` (`loadModArena` / `readMesh` / `readBatch`). 8 real scenery parts, real vertex positions (dm→m), real UVs, real vertex colours. |
| `faceclub_ring.glb` | 864 | **HAND-BUILT from real parameters — NOT real geometry** | Built from `arena.json` exactly as the recomp's `vendetta_ring.cpp` `buildRing` builds it. In Def Jam the ring is procedural code, not a stored mesh — there is no ring mesh in `model.arena` (part 2 is rope bones, not a VIF mesh). So this GLB is a faithful rebuild of real parameters, not a conversion. Label it that way. |
| `sixsided_aaa.glb` | 864 | **HAND-BUILT STAND-IN** | `build_rings.py`, colours copied from Oct 2026 footage (yellow mat, BARDAHL, turquoise ropes), dimensions from Bannon's TNA-dimension script (18 ft corner-to-corner). No mod file. The real mod is ChucketCharls64's, Patreon $5/mo, no public download — see §3. |
| `sixsided_impact.glb` | 864 | **HAND-BUILT STAND-IN** | Same builder, IMPACT blue-rope look from the Oct 14 footage. No mod file. |
| `sixsided_bannon.glb` | 864 | **HAND-BUILT STAND-IN** | Same builder, Bannon orange accent. Bannon-original, not a community asset. |
| `eightsided_ring.glb` | 1,140 | **HAND-BUILT STAND-IN** | Same builder, UFC-octagon diameter (30 ft / 9.144 m). **No eight-sided ring mod exists anywhere found** (PWM search 0 results, all mod sites, other games — see §3). This is the one item that genuinely has no real source as a wrestling ring. |
| `eightsided_cage.glb` | 660 | **HAND-BUILT STAND-IN** | Same builder, fence panels instead of ropes. Closest real source is an MMA octagon cage, not a wrestling ring — see §4. |

The 14 renders in `renders/` are renders of these files. The Face Club arena renders are renders of real geometry. The other 10 renders are renders of hand-built stand-ins — they prove the shape, not a real asset.

## 2. Face Club textures — identified, not yet mapped

Viewed directly, 2026-11-22:

- **`@22BE.png` — 512×512, RGBA.** A hexagonal mat with a beige speckled canvas, dark hex border, and a large black **"Def Jam SOUTH"** logo in the centre. This is the Face Club **mat logo texture**. (Note: it carries Def Jam branding — per the rebrand direction it must be re-skinned to Bannon canon before it ships as a Bannon arena, or kept labelled as the Def Jam original.)
- **`@23F7.png` — 768×768, RGBA.** A grey tiled floor with a large dark hexagonal ring shadow in the centre, posts/ropes casting shadows at the six corners. This is a **floor / shadow-floor tile**, matching the shadow-floor parts (98/99, bbox ±8.04 m, y 0–1.05 m) far better than a mat.

**Why they are not yet mapped to the GLB:** the recomp does not map textures by PNG filename. Per `vendetta_arenas.cpp` (header comment, read in this lane):

- Textures live in the arena's **part 1** (the GS texture upload, read when the game uploads it, replayed into the recomp's own copy of GS memory).
- Each draw's texture comes from its **material slots** (`VU 0x40 + k = object + 0x120 + 16k`, where the game's picture cards write each frame's TEX0).
- The two PNGs are named by **GS address** (`@22BE`, `@23F7` = hex GS addresses), not by part name.
- The Face Club batches in `work/faceclub_batches.pkl` carry a material field (values 0, 83–103, … in the ADAPTED.md record), but `djarena_to_glb.py` drops it — it writes a single vertex-colour material for all 8 parts.

**Exact next step (prepared, not run here):**
1. Read `faceclub_batches.pkl` with plain inspection and list, per part and per batch: material slot value, tri count, bbox.
2. Match material slots to GS addresses 0x22BE / 0x23F7 through the recomp's texture-upload code (`vendetta_arenas.cpp`, part-1 upload + `vendetta_pictures.h`).
3. Split `faceclub_arena.glb` into one material per GS texture (mat logo → the mat/shadow-floor part it belongs to, floor tile → the floor/shadow part), embed the two PNGs as glTF images, and re-render. Verify by eye: the Def Jam SOUTH logo must appear on the mat, the tiled floor with hex shadow on the floor — if either appears on the wrong surface, the mapping is wrong.
4. Do **not** guess the mapping from the filenames alone. The visual identification above is a hypothesis to test against the material slots, not a mapping.

## 3. Real six-sided sources — what exists, what is paywalled, what is next

| Source | Status | File / location |
|---|---|---|
| **ChucketCharls64 2K26 six-sided mod** (AAA yellow/BARDAHL + IMPACT blue) | **REAL, PAYWALLED — not bought, not bypassed** | Patreon https://www.patreon.com/ChucketCharls — $5/mo starting, 1,517 members, 53 exclusive posts. Early access on Discord `#early-access-mods`. No public Patreon post for the ring itself, no public download found anywhere (PWM, Patreon, X, Operation Sports, Facebook/Instagram reels Oct 14–Nov 4). Getting it is a $5/mo join — **owner call**, or wait for it to go free. |
| **Def Jam Vendetta Face Club** | **REAL, IN HAND, GPL-3.0** | `bannon-mods/def-jam-vendetta-recomp-main.zip` (49 MB, 459 files) + `bannon-rings-6-8/source/defjam-face-club-six-sides/`. `model.arena` converted to `faceclub_arena.glb` (real). Ring is procedural code — see §1. |
| **TNA iMPACT! PS2 (2008, Midway LA)** | **REAL, IN HAND, GEOMETRY LOCKED** | Archive on disk `~/workspace/bannon-tna-impact-ps2/` (36 pieces, 3,516,743,481 B, SHA-256 `edc27224…`, Bannon PR #382 draft). ISO extracted (981 files). WAD container reverse-engineered, **160 TIM textures decoded as real PNGs** (`bannon-rings-6-8/tim/` — 8 mat tiles per venue, aprons, floor mats, turnbuckle/post textures, visually verified). **Ring geometry is in PHM files** (14 raw PHMs in `bannon-rings-6-8/phm/`), but the PHM vertex/index encoding is **not decoded** — no public tool decodes it. Next step: Ghidra on the VM, load `TNAPOV.ELF` (2,155,184 B, PS2 MIPS), find the PHM loader via the `PHM` magic comparison and `0x80000000` pointer fixups, recover the vertex layout, decode `phm/ORLANDO1_ORLANDO.phm` + `phm/ORLANDO1_EG_TURN.phm`, export `glb/tna_sixsided_ring.glb` at 2K26 scale. Fallback: PCSX2 + Ninja Ripper frame capture on a Windows/GPU host. **No TNA ring GLB exists yet; none was invented here.** |
| **PWM 2K26 six-sided / hexagon search** | **0 results** | PWM API, all 2K26 uploads (446 total), searched 2026-11-22: "six sided" / "six-sided" / "hexagon" / "hexagonal" / "6 sided" / "Impact Zone" = 0. Confirmed by the 2026-11-19 hunt. Reason: a true hexagonal ring needs custom geometry + custom collision; Create-an-Arena cannot change ring shape. |
| **Neckbreaker: Visceral Pro Wrestling** | Design only | Unreleased, Steam app 3083730, advertises a 4- or 6-sided ring choice. No build, no file. |

**Real textures already in hand for a six-sided ring (use these, don't hand-paint):** the 160 TNA TIM PNGs — ORLANDO `EG_RING1–8` (light-grey speckled canvas mat tiles, 128×256), `EG_APRON1/2`, `EG_FMAT/FMAT2`, `EG_TBKT` (turnbuckle), `EG_CNV`, `EG_MPT` (brushed metal), plus the same sets for ARMORY / ENGLAND / FREEDOM / JAPAN / MEXICO / VEGAS. Once the PHM geometry decodes, these are the textures that go on it — they are the real TNA ring's own textures.

## 4. Real eight-sided / octagon sources — the closest real assets

No eight-sided **wrestling ring** mod exists anywhere found. But a real **MMA octagon cage** does exist in the community, CC-licensed, and that is the correct real source to adapt — not a hand-built cage.

| Source | Licence / size | How to get it | Use for Bannon |
|---|---|---|---|
| **MMA Octagon by wesamtufail** — Sketchfab | **CC Attribution**, 3.7k tris, 1.9k verts, 2,676 downloads, 10.5k views | https://sketchfab.com/3d-models/mma-octagon-a7aef586a9c34fe789c9b2c4acb45588 — **needs a free Sketchfab login to download** (browser task, parent lane) | **Best real octagon source.** 3.7k tris is game-usable. Rescale to UFC 30 ft / 9.144 m corner-to-corner, fence to 1.753 m (see §5), re-skin to Bannon canon (OCTAGON). |
| **UFC MMA Octogon Stadium v.2 by migueltaran** — Sketchfab | **CC Attribution**, 2.9M tris, 1.5M verts, 2,567 downloads | https://skfb.ly/oOtyw — free Sketchfab login to download | Real stadium + octagon, but **2.9M tris is far too heavy** — use as reference / extract the octagon only and decimate, or use wesamtufail's instead. Do not ship 2.9M tris. |
| **WWE Monday Night Raw Ring by FoxnomBoy** — Sketchfab | **CC Attribution**, 15.5k tris, 7.8k verts | https://sketchfab.com/3d-models/wwe-monday-night-raw-ring-98430b81b24a4550b38a6944453e9a23 — free Sketchfab login to download | Real four-sided ring, CC-BY, game-usable. Use as the real four-sided reference / parts source (posts, ropes, turnbuckles) — not six/eight-sided, but real community geometry at 2K26-or-better quality. |
| **Boxing ring by bamgbalat** — Sketchfab | **CC Attribution**, 69.1k tris, 35.5k verts, 4,182 downloads, 6 m × 6 m | https://sketchfab.com/3d-models/boxing-ring-117f158d570e45999d343f0c4478cc22 | Real ring, CC-BY, but 69k tris is heavy and it is a boxing ring (no wrestling apron/ropes layout). Reference only unless decimated. |
| **VR MMA Octagon Cage Ring by Leandro Nicolas** — Sketchfab | Licence not stated in search result (NoAI note only) | https://sketchfab.com/3d-models/vr-mma-octagon-cage-ring-41231817c96e42b68cdf0fa5da19a724 — 1.2M tris | **Do not use without checking the licence.** 1.2M tris is also far too heavy. |
| **UFC Octagon by Yanez Designs** — Sketchfab | Licence not stated in search result | https://sketchfab.com/models/3b174beff6d949339b426c061a845763/embed?autostart=1 | **Do not use without checking the licence.** |
| **UFC Arena 2K23 (601 dl) / 2K22 (267 dl)** — PWM, Mega-hosted | Free, Mega | PWM — **Mega client needed** (`megatools` / `mega-cmd` or browser with a free Mega account) | Octagon **arenas** for older 2K games, not 2K26. Reference for octagon arena dressing (stage, lighting, crowd) when the Mega client is set up. |
| **UFC mod for WWF No Mercy (N64)** — Lucha Joe | Retro mod, Android link offered | Facebook reel, 2026-11-16 — https://www.facebook.com/reel/1677781997140939/ | UFC fighters in a No Mercy octagon. Retro, not 2K26 quality. Design reference only. |

**What genuinely has no real source:** an eight-sided **roped wrestling ring** (ropes, not a cage, 8 posts, wrestling apron/mat). No mod, no community model, no game file found. That one — and only that one — is legitimately hand-built, and must stay labelled as a Bannon-original stand-in until a real source appears.

## 5. Real arena pieces already in hand — use these, don't rebuild them

These are real game files / real community files already on disk. They are the arena pieces and stages the task asked for — the rings above are only one piece of an arena.

| Piece | Real source | Location / size |
|---|---|---|
| **2K26 ring kit, textured** — mat, apron (205 Live + SmackDown 2024), LED apron, corner posts, LED posts, turnbuckles + covers, rope (25-bone skinned), LED barricade, floor, floor mattress, titantron, arena/stadium chairs | WWE 2K26 `bakedfile01.cak`, converted 2026-11-20, textures embedded as JPEG/PNG | `assets/reference/wwe2k26/glb/arena/` in the repo, 17 GLBs, ~30 MB. Placed ring total 120,080 tris. This is the **canonical 2K26 ring** — every other ring scales to it (see §6). |
| **2K19 arena shells** — RAW, SmackDown, WrestleMania bowl, NXT stage, WM31 stage, lighting truss, LED apron | WWE 2K19, Modding Militia Essential Pack | `assets/reference/wwe2k19/glb/arenas/`, 8 GLBs. **Real geometry, zero embedded textures** — renders are honestly grey, not coloured. |
| **2K26 arena packs (.cak, not yet converted)** — Rev Free Pack #1 (RAW/SmackDown 2026 + Elimination Chamber 2026, 7 `.arenaprofile`, `Rev_Free_Pack_2026.cak` 532,799,912 B), WrestleMania 42 (4 `.arenaprofile`, 239 MB `.cak`), WrestleMania 20 (RAR, 4 files), WrestleMania 30 (23 MB `.cak`), TLC 2009 (149 MB), Hell in a Cell 2009 (76 MB), The Colosseum (277 MB `.cak`) | Pro Wrestling Mods, free Drive downloads, verified on disk 2026-11-22 | `~/workspace/bannon-mods/*.zip` (~3.0 GB total). **Conversion path, prepared:** `.cak` → Aurora CAK Foundry extraction on the VM → YOBJ→GLB like the 2K19 arenas → Bannon arena JSON + re-skin to Bannon canon. Do **not** commit raw `.cak` files to the repo — extract on the VM, commit converted GLB + JSON only. ERAS 2K26 is still partial (533 MB / ~1.59 GB, resume with `curl -C -`). OG Elimination Chamber zip is dead HTML (1,652 B, Drive 404) — do not re-attempt. |
| **37 real 2K26 arena profiles** | Same packs above | `assets/reference/wwe2k26/arenas/arenaprofiles-2k26.json` in the repo. Data only — part hashes, no geometry. They drive Bannon's procedural arena until the `.cak` geometry lands. |
| **Weapons, real 2K26-format meshes** — 13 distinct `.mcd` meshes (table, safety cone / barbed-wire trampoline, kendo, icepick/clown horn, clown shoe, crowbar, Royal Rumble chair, large door, Elias guitar, casket, thumbtack, thumbtacks pouch, microphone) + GOLDENMODDERS (132 MB), Jumbo Deathmatch, Icepick Rulz, Running With Scissors, Halloween Pumpkin, IRL BakeMe | Pro Wrestling Mods, free | `~/workspace/bannon-mods/*.zip`. Conversion: `.mcd`→GLB, `.dds`→WebP, `.hkt`→Rapier collider, map to `BANNON_WEAPONS`. |
| **Moves / entrances, real clips** — Dexter Move Pack (10 moves, `.clip` + `Defs/*.json`), Too Cool Victory (`.clips` 4.26 MB), Elias / Finn Bálor / Enzo & Cass entrance ports (1.1 GB) | Pro Wrestling Mods / Foltzyyy direct | `~/workspace/bannon-mods/*.zip`. Decode with the AnimIT K26 decoder into `assets/moves/2k26/clips-animit/`. |

## 6. Scale — reconciled to 2K26, with each ring's authentic scale kept

Canonical Bannon scale is **WWE 2K26 scale, 1:1 metres** (2K26 GLB units are metres, Bannon units are metres — no conversion factor):

- 4-sided ring: mat 5.959×5.959 m, mat top **1.067 m**, posts **±2.943 m**, rope span 4.992 m, rope heights **0.46 / 0.91 / 1.37 m** (WWE 18/36/54 in), barricade ±6.2 m sides / +8.6 m front / −8.5 m back. (From `BANNON_RING_2K.html`, verified.)
- Announce table (from the 2K26 files, corrected 2026-11-22): **240 × 75 × 76 cm**, centre Y −469.5 cm, tables at X −120 / +140 cm. This is the Bannon UE slot default; the 2K26 mesh measurement (`.mcd` → GLB → `measure_glb.py`) is still the VM step to finish it.
- Titantron: 2K26 GLB **19.544 × 5.954 m**; UE default 16.76×7.62 m stays the Bannon spec default. Canvas 1024×512 (2:1).
- Branding canvases (from `bannon-branding-measurements.md`): mat 1024×1024, apron 1024×256, titantron 1024×512, LED apron 1024×256, turnbuckle pads 512×512, announce table 1024×256, floor 1024×1024, barricade 1024×768, arena banner 1024×512, light-rig banner 1024×768, posters 1024×1536, crowd signs 1024×1280.

**Per-ring scale decisions (recorded, not silently picked):**

| Ring | Authentic scale | Bannon scale | Decision |
|---|---|---|---|
| Face Club (Def Jam) | Side 4.041 m, corner-to-corner 8.083 m, mat 1.05 m, ropes 1.36 / 0.88 / 0.40 m above mat (absolute 24.1/19.3/14.5 dm) | **Keep authentic.** Do not rescale the real geometry to 2K26 — that would distort a real file. | Standalone arena piece at its own scale. For Bannon gameplay, the procedural brick already uses **DJV_SCALE ×1.20** — that is a gameplay adaptation, labelled as such, not the authentic size. |
| TNA six-sided (when PHM decodes) | 18 ft / 5.486 m corner-to-corner, 2.7432 m/side, mat 1.016 m, ropes 0.508 / 0.965 / 1.422 m (20/38/56 in) | Rescale mat top to **1.067 m** (2K26) on export; keep rope heights at TNA values and build the live chains at those heights, or rescale ropes to 2K 0.46/0.91/1.37 — **record which one was chosen at export time**. The 5 cm rope offset was already flagged in the wiring plan. | Export step, VM lane. |
| Six-sided hand-built stand-ins (AAA/IMPACT/Bannon) | TNA dimensions above | Same as TNA above. | **Replace with the real TNA ring or the real ChucketCharls64 mod when either lands.** Until then, stand-ins stay labelled. |
| Eight-sided roped ring | UFC 30 ft / 9.144 m corner-to-corner, side 3.499 m | Mat **1.067 m** (2K26, already in the stand-in). | No real source — Bannon-original stand-in until one appears. |
| Eight-sided cage | UFC 30 ft / 9.144 m, fence **2.40 m** in the stand-in vs `octagon.json` spec **1.753 m** vs UFC regulation 5'6" = **1.676 m** | **Use 1.753 m** (the Bannon spec, closest to regulation). Rescale the fence panels from 2.40 m to 1.753 m when the real Sketchfab octagon is adapted — do not keep the 2.40 m stand-in height. | Recorded here; apply at adaptation time. |
| Hexagon gameplay scale | True 18 ft hex does **not** contain the 7×5 m gameplay rect (rect corner 4.30 m vs hex apothem 2.376 m) | **Owner decision, still open — do not silently pick one.** Options: (a) scale ×1.75 → 31.5 ft ring (procedural brick's choice, apothem 4.158 m); (b) scale ×1.20 → DJV scale; (c) shrink the gameplay rect for hex matches (`__ringRX/__ringRZ` = hex bbox). | **Recommendation for the parent to put to the owner:** ship two variants — true-scale (×1.0, authentic display / Face Club) and gameplay-scale (×1.75, playable matches) — rather than one silent compromise. |

## 7. Usable arena pieces / stages — what is ready, what is not

**Ready as arena pieces (real, textured or real-geometry):** the 2K26 ring kit (17 GLBs, §5) — mat, aprons, LED apron, posts, turnbuckles, ropes, barricade, floor, titantron — plus the 2K19 shells and the Face Club arena (real geometry, textures pending §2). These are already registered / registerable in the creator: `src/data/arena_parts_2k.ts` (`CANVAS_SIZES`, 12 surfaces), `src/data/arena_spec_bridge.ts` (`ringSizeId` / `ringShape` / `ropeType` / `fenceHeightCm`), `tools/wwe2k26/bricks/BANNON_CREATE_ARENA_2K26.html` (37 `.arenaprofile` presets), and the draft wiring in `bannon-rings-6-8/wiring/` (brick `BANNON_RING_NSIDED.html` + 7 patches + `lucha_six_sided.json` / `octagon_roped.json`). The wiring drafts were verified dry-run against head `eb352e4` — **nothing was pushed**.

**Not ready until the real source lands:**
- Six-sided ring as a usable arena piece: needs the TNA PHM decode (§3) or the ChucketCharls64 mod (owner call, $5/mo). The hand-built stand-ins are usable as placeholders only.
- Eight-sided cage as a usable arena piece: needs the Sketchfab MMA Octagon download (free login, browser task) + rescale to 9.144 m / fence 1.753 m + re-skin to OCTAGON canon.
- Eight-sided roped ring: no real source — Bannon-original stand-in, label it.
- Face Club as a usable **stage** (ramp, tron, lights): the arena GLB is venue scenery only — the stage/ramp/tron are not in `model.arena` as separate pieces. Stage comes from the 2K26 kit / 2K19 entrance GLBs (§5), not from Face Club.
- `.cak` arena geometry (Rev Chamber, WM42, WM20/30, TLC, HIAC, Colosseum): extraction lane on the VM, Aurora CAK Foundry, then YOBJ→GLB. Not converted yet.

**Deploy rule (already flagged, still open):** `build_deploy_tree.py` `WHOLE_DIRS` at head `eb352e4` is still just `["assets/moves/clips", "assets/mocap"]` — neither the 2K26 kit dir nor any rings dir is listed, despite HANDOFF/CLAUDE.md claiming "all six dirs" were added. Any new GLB dir must be added to **both** `build_deploy_tree.py` and `scripts/bundle_apk_assets.cjs` in the same PR, or it 404s on phone/APK. The wiring patch `deploy.patch` does this for the rings dir; the 2K kit gap is flagged, not fixed.

## 8. Ordered next steps (no hand-building unless marked)

1. **Face Club textures (§2):** read batch material slots, match to GS 0x22BE / 0x23F7, split materials, embed PNGs, re-render, verify by eye. (VM / go-ahead lane — see §0.)
2. **Sketchfab downloads (browser task, parent lane):** free Sketchfab login, download MMA Octagon (wesamtufail, CC-BY, 3.7k tris), WWE Raw Ring (FoxnomBoy, CC-BY, 15.5k tris), and UFC MMA Octogon Stadium v.2 (migueltaran, CC-BY, reference only — 2.9M tris, do not ship). Verify licence on each download page before use.
3. **TNA PHM decode (VM, Ghidra):** §3 exact step. This is the single highest-value real six-sided geometry still locked.
4. **`.cak` extraction lane (VM, Aurora):** Rev Chamber first, then HIAC → TLC → WM42/20/30 → Colosseum → ERAS resume (`curl -C -`, ~1.06 GB left).
5. **Mega batch:** install a Mega client, pull UFC Arena 2K23/2K22, gm_construct, CleanSuds Stardom, JCW Arena, Chair Variants, Tribute move packs.
6. **ChucketCharls64 six-sided mod — owner call:** $5/mo Patreon join, or wait for it to go free. Do not bypass, do not buy unasked.
7. **Replace the stand-ins:** when the TNA ring, the Sketchfab octagon, or the ChucketCharls64 mod lands, swap the corresponding hand-built GLB out and update the label in this file + `INVENTORY.md` + `ADAPTED.md`. The eight-sided roped ring stays hand-built until a real source appears — that is the only one with no real source.
8. **Wire into Bannon:** the wiring drafts in `bannon-rings-6-8/wiring/` (brick + 7 patches + 2 arena specs) apply once the real GLBs are in place — branch → PR, CHECKPOINT.md first, add-only, no force, VM git push for the GLB binaries (text push cannot carry them), `phone_play` census after.

## Sources

- Def Jam Vendetta recomp v0.7.3, GPL-3.0: https://github.com/jcsix694/def-jam-vendetta-recomp
- ChucketCharls Patreon: https://www.patreon.com/ChucketCharls ($5/mo starting)
- Pro Wrestling Mods: https://prowrestlingmods.io — PWM 2K26 totals 446 uploads; arena 36, weapons 11, animation 12, GFX 125
- Operation Sports, How To Download Mods In WWE 2K26: https://www.operationsports.com/how-to-download-mods-in-wwe-2k26/
- Sketchfab MMA Octagon (wesamtufail, CC-BY): https://sketchfab.com/3d-models/mma-octagon-a7aef586a9c34fe789c9b2c4acb45588
- Sketchfab UFC MMA Octogon Stadium v.2 (migueltaran, CC-BY): https://skfb.ly/oOtyw
- Sketchfab WWE Monday Night Raw Ring (FoxnomBoy, CC-BY): https://sketchfab.com/3d-models/wwe-monday-night-raw-ring-98430b81b24a4550b38a6944453e9a23
- Sketchfab Boxing ring (bamgbalat, CC-BY): https://sketchfab.com/3d-models/boxing-ring-117f158d570e45999d343f0c4478cc22
- TNA iMPACT! PS2: Western Heart PR #1818 / Bannon PR #382 (draft), `~/workspace/bannon-tna-impact-ps2/`
- Prior files read for this audit: `bannon-rings-6-8/INVENTORY.md`, `bannon-rings-6-8/ADAPTED.md`, `bannon-rings-6-8/TNA_EXTRACTION.md` (via ADAPTED.md), `bannon-2k26-mods-pull-in.md`, `bannon-actual-arenas/INVENTORY.md`, `bannon-branding-measurements.md` (canvases/scales), `vendetta_arenas.cpp` header comment (texture / GS-slot mapping), `faceclub_summary.json` (8 real parts, 7,719 tris).
