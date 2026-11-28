# Lane (i) PERSONAS — summary (2026-11-22)

Workdir: `~/workspace/bannon-full-2k26-pull/personas/`.

## Merged

| PR | Branch commit | Merge commit | Contents |
|---|---|---|---|
| #346 | `88d65788` | `ecbb8dd1` | Penta '26 GLB + wiring (model_sources.json, both engine files) + docs/models/penta-26.md + docs/2K26-PERSONA-SURVEY.md |

Base at push: `b91f33bf` (all three edited-file blob SHAs re-verified
immediately before pushing, #309 lesson). All 6 blobs verified on origin;
post-merge SHAs re-checked on the new head `ecbb8dd1`.

## Survey (the core deliverable)

All 40 persona groups / 102 charIds in v1.06 classified by joining lane
(f)'s assembly table (#325) against all 7 catalogued CAK catalogs
(FNV-1a 64 hash + resolved path; FNV claim re-verified MATCH on a sample):

- **99 / 102 TIER4-GATED** — base .mcd resolves in no catalogued CAK.
- **3 / 102 resolve** — 312 CM Punk, 1455 Booker T (both already landed
  by lane (b)), 1481 CM Punk (MyFACTION duplicate of 312 default).
- **0 new persona models convertible from official v1.06 files.**
- 101 / 102 have movesets (DLC movesets landed in PR #289, merged).

## The Hardys — the honest headline

Matt + Jeff Hardy have **NO charId anywhere in v1.06** (verified across
the 936-charId audit, 567-char assembly, 1,846-row costumes table,
charid-names, superstar-data). They are Season 4 DLC (Jul 22, 2026),
post-v1.06. SDB has 35 Hardy text strings only. **The DODI v1.06
download does NOT unblock them** — they need post-v1.06 depot data or a
newer repack. Stand-ins untouched (Smokey RAW '02 Jeff, Breezus TNA '26
Matt; Jebuscrisps V1 Matt is refresh-queue, not this lane).

## Penta '26 (the one conversion)

thirteen's free PENTA '26 (PWM 14379), 2K26 side. Proven NOT a duplicate
of the repo default by geometry comparison (18 meshes / 47,317 verts /
82,998 tris vs 17 / 35,852 / 61,642; jacket + wristbands, no kneepads).
FIXED converter (PR #330), 15 textured / 3 legit flat / 0 grey, gates
A0–A10 PASS on both harnesses, front + real-idle renders eye-checked
PASS. Wired as PENTAGON_JR ring2 ('26) by structural splice; LU-era
default stays (canon call flagged, not taken).

## Not done (see BLOCKED.md)

- Blanka 26: converts cleanly (8 meshes / 113,356 verts / 141,913 tris)
  but has no roster home or canon name — needs a coordinator/Mars call.
- Trish SS2000 / Jade '26 / Danhausen / Cody WM42 mods: links resolved
  by the DLC hunt lane, not downloaded — DLC-lane follow-up.
- Chep AJ 16 remaining 2002–2006 attires: DLC-lane follow-up (AJ default
  already landed in PR #309, merged).

## Files

- `persona-survey.json` — machine-readable 102-charId table.
- `SURVEY.md` / `BLOCKED.md` / `PUSH_RECORD.json` — survey, blockers, push record.
- `survey_personas.py`, `build_penta_wiring.py`, `push_penta.py` — tooling.
- `converted-textured/penta_26.glb`, `renders/`, `renders-idle/` — landed GLB + proofs.
- `ref/` — assembly/costumes/catalogs/model_sources copies used for the survey.
- `stage/` extracts deleted after landing (sources are the DLC-lane zips).
