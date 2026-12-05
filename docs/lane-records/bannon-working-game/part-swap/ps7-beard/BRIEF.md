# PS-7 — Beard via head/face (beards are NOT parts)

Steer item (7). Texture path after PS-2; mesh path after PS-6's guard.
Beards are NOT parts — 0 beard meshes exist anywhere. NEVER a mesh swap:
there is no beard mesh to swap. No new mesh slot invented.

## FIRST: verify the 122 facial-hair entries' mesh-vs-texture nature
The PS-1 decode found 122 facial-hair entries (GOATEE 53 + MUSTACHE 43 +
SIDEBURNS 26). PS-8 classified them as texture-mechanism (badged TEXTURE
in the browser — see `../ps8-browser/REPORT.md` + proof shot
`02-hair-browser.png`). Start from PS-8's classification and verify it
against the catalog data before building — the PLAN's old "0 facial-hair
CAS parts" claim was corrected by the decode. If the check finds a real
beard MESH anywhere, say so in the report — that changes the plan.

## Existing work it builds from (do NOT start from scratch)
- The 0-beard-mesh finding (0 beard meshes across all converted GLBs; no
  FACIAL/BEARD category — part-swap REPORT §4).
- CUSTOMIZE's `addLogo`/`uvAtPoint` texture-composite machinery (L1040).
- Pablo's bob graft precedent (grafted mesh, 100% `J_Head`).
- The face-texture pipeline.
- The guarded `graft_hair.py` (PR #514, `tools/customize/graft_hair.py` —
  refuses a second hair mesh, `--replace` strips first). The guard applies
  to hair meshes — check whether the beard graft needs the same guard
  treatment and say so in the report.
- Program PLAN.md §PS-7 + §5 (Big Cash check) + LOG.md in
  `~/workspace/bannon-working-game/part-swap/`.

## Scope
(a) Face-texture composite beard — paint the beard into the face texture
    via the existing composite machinery (the 2K26 way, since beards are
    baked into head + face texture).
(b) Grafted-mesh beard for 3D beards (Pablo-bob recipe, guarded
    `graft_hair.py`).
Gray beard for Big Cash is the acceptance case (§5).

## Done criteria
- Gray beard buildable in-game on a reference head by both paths (or a
  documented ruling that one path is enough).
- Renders eye-checked.
- No new mesh slot invented.

## Branching
- Base on `main` directly (main head is now `3efde87e` after the #516
  merge — fetch the live main head right before pushing). Push via Data
  API only (gh api / curl — NEVER urllib for large POSTs; build token/key
  names by concatenation). Verify on origin via compare API. Check PR
  state via API, not branch head. Do NOT merge — the parent merges after
  verification.

## Report
- REPORT.md + HANDOFF.md in this workdir; checkpoint the program LOG.md
  (`~/workspace/bannon-working-game/part-swap/LOG.md`).
- Report back: PR number, head, files, proof renders (Big Cash gray
  beard), and which path(s) work.
