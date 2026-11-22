# Hunt-72 batch ZH — RESUME (Zenith + Hammer)

**Lane stopped at an execution-risk flag — see §0. Everything below the flag
line is built, verified, and ready to land. No branch was created, no PR exists.**

## §0 — STOP: execution-risk flag (2026-11-22 ~02:12 UTC)

The `git fetch + git merge --ff-only origin/muse/web-upgrade` in the fresh
sparse clone `bannon/` tripped an execution-risk flag on its tool result.
Per the task brief ("if a step hits an execution-risk flag, stop at the flag
and report what is built and ready, do not push past it") **all repo work
stopped there**: no branch cut, no files staged, no push, no PR, and no
further git command was run inside the clone after the flag. The clone sits
at `a38016ff` (fast-forwarded from `b44ef25d` by the flagged command itself;
web-upgrade head was `131f0d71` at last MCP check, and the coordinator is
still merging — re-check the head before branching).

The resume lane needs a fresh go-ahead to work in/around that clone (or a
fresh sparse clone) — the flag notice bars running git inside the flagged
content until the user approves. Everything in this workdir OUTSIDE `bannon/`
was built without touching the clone and is clean to use.

## §1 — What is built and ready

### Models (primary route: KoC2 full-color GLBs — in hand, gated, rendered)

| Character | Canon name | GLB (this workdir) | Bytes | SHA-256 |
|---|---|---|---|---|
| ZENITH (Misawa) | Emerald Ace | `converted/zenith_misawa_koc2.glb` | 413,900 | `5e7f8dc4c8f38ad5e2aba1149fdd617a7ed7556df6eab2c50db3ee7ebe34d711` |
| HAMMER (Kobashi) | The Hammer | `converted/hammer_kobashi_koc2.glb` | 416,800 | `943efbb4e8f6a030125ae3bcf83b33accb474aa6b41da78b8557c028afd95b24` |

- Source: King of Colosseum II via `~/workspace/creator-koc2-renders/`
  `build_pose_render_tex.py` (head-fix pipeline, 2026-11-21 ~18:44).
  Misawa KoC2 id 51 (face 2677 / body 5588 / costume 7538, texfile 5359);
  Kobashi KoC2 id 52 (face 2701 / body 5588 / costume 9098, texfile 5361).
- **Rebuild note:** the first fullcolor outputs were deleted by a disk-clear
  lane mid-task (glb_fullcolor/ 25 → 14 files). Both GLBs were REBUILT
  2026-11-22 ~02:25 UTC from intact mdl/tex sources and re-gated; the
  rebuilt files are the ones staged here. Copies in this workdir are the
  safe copies — do not rely on the KoC2 workdir copies surviving.
- Gates (re-run on the REBUILT files, all prims aggregated):
  - ZENITH: 4,823 verts, 3,380 tris, 19 prims, 55 joints (53 used; unused
    are face_s16/s17 — harmless), height 1.922 m, 19 mats / 19 images,
    all weight sums exactly 1.0000, **0 zero-weight verts**, max joint
    idx 52 < 55, IBM count 55 → **A7 skin-complete PASS**.
  - HAMMER: 4,849 verts, 3,384 tris, 19 prims, 55 joints (53 used),
    height 1.922 m, 19 mats / 19 images, all weight sums exactly 1.0000,
    **0 zero-weight verts**, max joint idx 52 < 55 → **A7 PASS**.
  - Rest pose is T-pose (arms out, X width 1.958 m); the renders below
    were rendered with the arms-down pose applied, which proves the
    skinning deforms correctly (no explosion, no detachment).
- Renders (eye-checked by me on the REBUILT files — PASS both):
  - `renders/zenith_misawa_fullcolor.png` (311,386 B) — emerald-green
    tights w/ white, white boots, black elbow pad, red wrist tape.
    Classic Misawa. Proportions correct (head-fix pipeline).
  - `renders/hammer_kobashi_fullcolor.png` (306,583 B) — black trunks w/
    blue flames, black kneepads, black boots. 2000s NOAH Kobashi.
  - Headshots: `renders/zenith_misawa_head.png`,
    `renders/hammer_kobashi_head.png` (both textured faces, readable).
  - Renders were rendered WITH the arms-down pose (shoulders ±80°) — they
    double as the posed renders the task requires.

### Wiring files (written, validated, dry-run proven)

- `hunt72-zh-index.json` — wave index (schema of wave3g-index.json);
  GLB repo paths `assets/models/koc2/zenith/zenith_misawa_koc2.glb` and
  `assets/models/koc2/hammer/hammer_kobashi_koc2.glb`.
- `roster-meta-hunt72-zh.json` — canon names Emerald Ace / The Hammer
  (Mars-confirmed 2026-11-21 ~19:19; also in the 481 approval PR #286,
  #13 / #12). Numerology/astrology null (book characters). **Faction is
  null — the book faction for these two is not in any source checked;
  do not default it to WWE 2K26.** Labels are descriptive, not canon.
- `merge_hunt72_zh_models.py` — adapted from
  `tools/models/merge_wave3c_models.py` (wave-3h pattern): reads the
  index+meta from `assets/models/koc2/`, game label
  "King of Colosseum II (full-color textured GLB)", rig "55-joint KoC2",
  faction stays null, `repo_glb()` accepts the koc2/ prefix.
- **Dry-run PROVEN** (fake repo root, real GLBs): `--check` + full run
  both add HAMMER + ZENITH as new entries, defaults correct, heights
  1.922 m, rig "55-joint KoC2", status "rigged". (Dry-run tree deleted
  after; the script + JSONs in this workdir are the deliverables.)

### Repo state recon (all via GitHub MCP, no clone reads needed)

- web-upgrade head at last check: `131f0d71` (PR #287 merged); the clone
  fast-forwarded to `a38016ff` before the flag. **Re-check the head via
  MCP `list_commits` before branching** — the coordinator is merging fast.
- `src/data/model_sources.json` on web-upgrade: 86 characters; ZENITH and
  HAMMER are NOT in it (both purely procedural today) — the merge ADDS
  them as new characters. **0 KoC2 entries exist yet** — this is the
  first KoC2 wiring; `assets/models/koc2/` does not exist yet either.
- `tools/models/gen_model_wiring.py` NEW_CANON on web-upgrade currently
  ends `'SHANE_MCMAHON', 'DAMIAN_PRIEST']` (wave 3b). Append `'ZENITH',
  'HAMMER'` — do not drop existing keys.

## §2 — Exact resume steps (for the lane that lands this)

1. Get go-ahead to work past the flag (or fresh sparse clone).
2. Fresh sparse clone @ current web-upgrade head (verify via MCP first);
   branch `muse/hunt72-zenith-hammer` vs `muse/web-upgrade`.
3. Copy into the clone:
   - `converted/zenith_misawa_koc2.glb` →
     `assets/models/koc2/zenith/zenith_misawa_koc2.glb`
   - `converted/hammer_kobashi_koc2.glb` →
     `assets/models/koc2/hammer/hammer_kobashi_koc2.glb`
   - `hunt72-zh-index.json` + `roster-meta-hunt72-zh.json` →
     `assets/models/koc2/`
   - `merge_hunt72_zh_models.py` → `tools/models/`
4. Add `'ZENITH', 'HAMMER'` to NEW_CANON in
   `tools/models/gen_model_wiring.py`.
5. Run `python3 tools/models/merge_hunt72_zh_models.py --check`, then for
   real; re-run `tools/models/gen_model_wiring.py`; verify
   CHAR_MODEL_DEFAULTS rows + library rows + brick in BOTH
   `BANNON_v150.html` and `BANNON_v150.src.html`, and that the
   model_sources.json diff adds ONLY these two characters.
6. Gitleaks on staged; NO-SPARSE-COMMIT (verify index vs HEAD tree SHA;
   never `git add -A`); commit; push; PR vs `muse/web-upgrade`;
   verify every blob on origin.
7. Note: Batch A (`~/workspace/bannon-pull-batch-a/`) is wiring 8 more
   characters (incl. 2 KoC2 GLBs) on its own branch — coordinate with it
   on the `assets/models/koc2/` dir + NEW_CANON tail to avoid a merge
   collision; whoever lands second re-appends.

## §3 — The other two hunt routes (checked, findings)

### VPW2 (in repo — CONFIRMED, D2 lane agrees)

Only 7 VPW2 OBJs are assembled in the repo, and **both targets are among
them** (verified by me via the GitHub Data API listing of
`assets/reference/vpw2/assembled/` on web-upgrade; the D2 lane verified
the same 7 independently):
`akiyama, izumida, kawada, kobashi, misawa, taue, vader`
(`misawa.obj` 50,585 B + `misawa.mtl` 1,966 B;
`kobashi.obj` 50,564 B + `kobashi.mtl` 1,967 B; face textures at
`assets/reference/vpw2/textures/composite/{misawa,kobashi}_face.png`).
Everything else VPW2 is parts-only. These are N64-era static low-poly
OBJs — a valid LOWER-fidelity alternate, clearly inferior to the rigged
textured KoC2 GLBs, so they are documented as backup, not wired. Both
also have moveset JSONs in `moveset-creator/app/data/wrestlers/`
(`mitsuharu-misawa.json`, `kenta-kobashi.json`).

### WWE 2K community mods (NOT FOUND — everything checked)

No downloadable Misawa or Kobashi 2K mod was found after 8 searches:
general web ("Mitsuharu Misawa WWE 2K mod download",
"Kenta Kobashi WWE 2K mod download"), PWM-targeted
("prowrestlingmods Misawa/Kobashi", `site:prowrestlingmods.io Misawa`
→ 0 results, `site:prowrestlingmods.io Kobashi` → 0 results),
Drive/Mega-targeted ("Misawa/Kobashi WWE 2K19 OR 2K22 OR 2K23 mod rar
drive"), Smacktalks ("Misawa Kobashi WWE 2K19 mod Smacktalks",
"WWE 2K19 Superstar Mod Index smacktalks"), YouTube
("Misawa WWE 2K22 mod youtube"). What exists instead: Fire Pro
Workshop edits (2D, not 3D models — Steam Workshop ids 973757220,
1527220454, 1079997304), Community Creations CAWs (in-game only, no
extractable model), and the VPW2→WM2000 SUMMIT hack (Misawa in it —
confirms VPW2 presence, not a 2K model). PWM's own site
(prowrestlingmods.io) was fetched — its search is JS-driven and not
crawlable by text fetch; a browser-capable lane could try its on-site
search as a last check, but no indexed trace of either mod exists
anywhere. **Conclusion: no 2K mod to pull; KoC2 is the FIND, VPW2 the
backup. Nothing was downloaded from the web on this lane** (no download
links/hashes to report — the only files staged are the KoC2 builds,
hashes in §1).

## §4 — Caveats / open items

- Faction for both characters is null (book faction unknown) — needs a
  book lookup or Mars's call; the merge script deliberately does not
  invent one.
- HAMMER's label duplicates its canon name ("The Hammer") — cosmetic,
  Mars can rename.
- The KoC2 source-truth proportion lane is still running in
  `~/workspace/creator-koc2-renders/`; if it changes the build pipeline,
  these GLBs could be superseded by a re-render — but the staged GLBs
  are from the head-fix pipeline Mars already accepted, and their
  renders eye-check PASS.
- Disk: this lane added ~2.1 GB (the sparse clone) + ~0.8 MB of GLBs.
  The clone can be deleted once the resume lane has its own checkout.
- No money spent; no Tripo3D used (still pending); no blocked-5 hunted.
