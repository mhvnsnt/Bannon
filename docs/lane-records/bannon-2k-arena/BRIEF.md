# Bannon 2K Arena Upgrade — Coordinator Brief

**Mars (2026-11-20 ~08:47):** ropes don't have good enough physics — get rope
physics from WWE 2K; upgrade ALL arena stuff from the 2K arena parts; get the
audience from the most recent 2K game (2K26); upgrade EVERYTHING from the most
recent 2K game + all the other wrestling game stuff. **PRE-DONE RULE
(standing):** before building ANYTHING, check what's already done out there
(decoded/decompiled/pre-built work, modding communities, GitHub) — pull it in
and build on top of it. Don't redo work that exists.

**Deliverable:** ONE branch `muse/web-upgrade-2k-arena` + ONE PR vs
`muse/web-upgrade` in mhvnsnt/Bannon. NO merges (Mars reviews first).
Three lanes build in parallel (separate branches), coordinator integrates.

## Pre-done inventory — DO NOT REDO

- **A1 lane (verify program, PR #141, open, base main):** all 163 2K19 arena
  PACs indexed (7,624 files, 3,889 YOBJs), 8 GLBs converted (~40 MB), 4 arenas
  wired as UE JSONs. Lane dir:
  `~/workspace/bannon-verify-and-complete/lanes/arenas-a1/` — `A1_2K19_ARENAS.md`
  (read it), `arena-index.json`, `arenaInfo.json` (181 entries — the Rosetta
  Stone: Stadium/Apron/Floor/CeilingLighting/Barricade/Crowd part IDs per
  arena), `arena-xref.json`, `glb/` (8 GLBs + stats), `renders/`.
  The 8 GLBs: arstadium00029 (Raw shell, 191,917 verts), arstadium00022
  (SmackDown shell), arstadium00011 (WM outdoor bowl), arentrance00105 (WM31
  stage), arentrance00018 (NXT TakeOver: Arrival stage), arfloor00062,
  arceilinglight00007 (WM31 truss rig), arledapron05. **Untextured** —
  textures were indexed but not embedded (DDS/TextureLibrary).
- **Converters (reuse):** `yobj_fixed.py` (multi-segment tri-strip face fix —
  the original `yobj.py` read_faces drops up to 44% of faces on arena YOBJs)
  + `merge_yobj_glb.py` + `index_arenas.py`, all in the A1 lane dir.
  PAC unpacker: `~/workspace/pac-toolchain/pac_unpack.py`.
- **Rope-fix PR #159** (open, base muse/web-upgrade, mergeable): stuck-body
  re-anchor + recovery net. DO NOT duplicate it. The tangle is still live in
  the deployed game because #159 isn't deployed — our rope work goes BEYOND
  the fix (real 2K rope physics), and deployment needs #159 merged first.
- **Mod-content hunt (PR #146):** catalog of 1,241 items; downloads in
  `~/workspace/bannon-verify-and-complete/lanes/mod-content-hunt/downloads/`.
  Relevant staged files:
  - `pwm_tools/audiencelab-2k26.zip` — AudienceLab 2K26 (crowd/audience
    editor, Windows .exe + texconv). README read: 2K26 crowds are data-driven
    (`Audience\AudienceDefs.jsfb` crowd list + `.audiencelab` crowd files +
    shirt textures, baked with CakeView). Can't run here (Windows-only) but
    the architecture is the model for our crowd system.
  - `pwm_arenas/*.zip` — 2K26 arena mods: ERAS 2K26 (14 classic arenas),
    Arenas Free Pack #1 (Raw/SD 2026, Elimination Chamber 2026), WM42, WM20,
    The Colosseum, gm_construct. Each = `.cak` (geometry) + `.arenaprofile`
    (single-line CSV: venue size class, announcer, flags — read one already).
    NOTE: ERAS/WM20/WM42 are RAR v5 despite the .zip name; use `7z`.
  - Six-sided ring: NO public 2K26 six-sided ring mod exists — Bannon's own
    was built instead (PR #146). Don't re-hunt it.
- **GitHub/Xentax checks done 2026-11-20:** 2KLive/Genesis (2K19 modding suite,
  PAC import + GFX + arena packs — Windows .exe; our PAC/YOBJ toolchain
  already covers its formats); X-Rey 4 (paid YOBJ viewer — our yobj_fixed.py
  covers conversion); prowrestlingmods.io wiki (format knowledge base).
  Verlet rope is the standard method everywhere (Bannon already implements
  it) — the rope upgrade is tuning + rendering + wave dynamics, not a new
  library. No drop-in Three.js rope/crowd library beats what's in hand.
- **2K26 game CAKs: DISK-BLOCKED.** Oracle VM has ~15 GB free (93% used);
  remaining 2K26 CAKs need 8–25 GB each to extract. 2K26 crowd geometry and
  model geometry are NOT obtainable until the volume grows (needs Mars's
  Oracle sign-in + Authenticator code). State this honestly in every handoff.
  2K26 textures for 22 wrestlers ARE in hand (verify program, subsets dir).

## Current state (measured 2026-11-20, muse/web-upgrade)

- **Ropes:** Verlet chains, 9 nodes/rope, 12 ropes (3 heights × 4 sides),
  instanced cylinder segments (1 draw call). `BANNON_ROPES.update`:
  sag (ROPE_SAG 0.45), bow on lean (ROPE_BOW 0.9), tension-to-rest pull
  0.06/frame, 3 constraint iters. `BANNON_ROPES_RAPIER`: chained Rapier ball
  bodies, anisotropic tension (tensionY 1200, tensionXZ 70, link 900),
  springs applied per 1/120 s substep (the dt-instability tangle cause was
  diagnosed + fixed this way). Body coupling: ROPE_CATCH 14 (spring),
  ROPE_REB 0.55 (Irish-whip rebound). Rope heights 0.65/1.11/1.57 m, radius
  0.055 m, posts at ±3.35/±2.35 m. Ring deck 7.0 × 5.0 m.
- **Crowd:** instanced BOX crowd (~240 fans: body=box, head=sphere,
  arms=cylinders, phones, signs) in bands + KayKit FANTASY figures
  (`assets/models/crowd/*.glb`: Barbarian/Knight/Mage/Rogue/Skeletons) on
  the front row. `crowdReaction(intensity)` exists; `Crowd.updateMomentum`
  exists. 2K19 arena PACs contain NO crowd people — only `crowdseats`
  textures (3 DDS). arenaInfo `Crowd` is an integer ID (0–11, -1 = none);
  crowd people are a separate 2K system, not in the arena pack.
- **Arena (web):** 3 procedural base themes (FIRE PIT / ICE CAGE / VOID DOJO)
  + 17 promotion presets (ARENA_PRESETS, procedural stage/ramp/trons) +
  environments. `tools/arenas/export_web_arenas.cjs` exports web arenas to UE
  JSONs (one-way: web → UE). The 2K19 GLBs are wired into UE JSONs ONLY
  (PR #141) — NOT into the web engine. That's this program's arena job.
- **Engine:** single-file brick system. `BANNON_v150.html` is the LIVE engine;
  `BANNON_v150.src.html` is the source — bricks go in BOTH, byte-identical.
  Add features as NEW bricks appended at the end; do NOT refactor the 4 MB
  file. Physics is Rapier.

## Lanes

| Lane | Workdir | Branch | Scope |
|---|---|---|---|
| ROPES | ~/workspace/bannon-2k-ropes/ | muse/web-upgrade-2kropes | 2K rope physics brick |
| ARENA | ~/workspace/bannon-2k-arena-web/ | muse/web-upgrade-2karena | 2K19 GLBs + web loader + presets + textures |
| CROWD | ~/workspace/bannon-2k-crowd/ | muse/web-upgrade-2kcrowd | 2K-style instanced crowd in 2K bowl |

## Integration rules (binding on all lanes)

- Branch off `muse/web-upgrade` (fetch fresh first). Partial clone
  (`--filter=blob:none`) + sparse checkout ONLY — Bannon is 5.87 GB, never
  full-clone.
- **APPEND-ONLY bricks.** Your engine change is ONE new brick appended at the
  end of BANNON_v150.html AND BANNON_v150.src.html (byte-identical), delimited
  by clear markers (`<!-- BANNON · 2K ROPES ... -->`). Use wrapping /
  monkey-patching from the brick — DO NOT edit existing engine code. If an
  edit is truly unavoidable, document the exact lines in your handoff.
- New files (docs, tools, assets, harness) are free — no conflict risk.
- **Repo laws:** NO-SPARSE-COMMIT — never `git add -A` / `git commit -a` in a
  sparse checkout; always `git add <specific files>`; before every push read
  git status + diff stat and run `git diff --no-renames --diff-filter=D`; any
  unintended deletion = STOP. Run gitleaks before every push.
- **PAT:** `GITHUB_PERSONAL_ACCESS_TOKEN` in `~/workspace/mpersona-scaffold/.env`;
  creds file `~/.git-credentials-bannon` (chmod 600); export
  `GIT_CONFIG_COUNT=1 / GIT_CONFIG_KEY_0=credential.helper /
  GIT_CONFIG_VALUE_0="store --file $HOME/.git-credentials-bannon"`. Never
  print the token.
- **Do NOT open a PR.** Push your branch; the coordinator integrates all
  three into ONE branch + ONE PR vs muse/web-upgrade.
- **Visual proof rule:** show the work IN BANNON ITSELF, before/after,
  screenshots or video. Capture harness pattern:
  `~/workspace/bannon-upgrade-program/capture_before_after.cjs` and
  `tools/harness/arena_catalog_capture.cjs` (serves repo root, headless
  Chrome/SwiftShader — live capture runs ~1fps, so use PHASE-POSED captures
  for moves; arena/crowd stills are fine live). Captures MUST wait for GLBs
  to load before screenshotting. Procedural must NEVER appear first.
- **Look-check rule:** before showing ANY visual, compare against the REAL
  2K reference and ask "does this LOOK like the real thing?" If it doesn't,
  don't ship it — fix it. No stick figures as proof. Charts are fine as data.
- **Handoff:** each lane writes `HANDOFF.md` in its workdir (what landed,
  branch + head commit, files changed, verification evidence, honest gaps,
  what it needs from the other lanes) + saves captures under `evidence/`.

## VM access (all lanes)

SSH ONLY via the tunnel:
`ssh -o ProxyCommand="nc -X connect -x 198.19.0.1:3128 %h %p" -o IdentitiesOnly=yes -i ~/.ssh/id_ed25519 ubuntu@132.145.194.139`
Batch remote work into few, long calls (each exec may trigger an approval
card). VM disk: 15 GB free — CHECK before any unpack/extract; do NOT unpack
all 155 arena PACs. 2K19 pack: `/data/alt-sources/wwe2k19`. A1 leftovers:
`~/a1/` (index + glb + renders; unpack dir cleaned). Wine exists
(`/usr/bin/wine`) — CAK extraction runs under it.
