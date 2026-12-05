# PR-A #490 body

# Land gallery sources (round 2)

Round 2 landing, survey lane S2 (gallery + animation). Lands the sources behind
the already-merged v2 sheets (#430) into `docs/gallery/` — 150 files, ~112 MB,
pure additions, no existing file modified.

- `renders-src/` — 63 PNGs (render sources)
- `previews/` — 71 files (gallery v1 previews; NOT previously in the repo)
- `GALLERY.md`, `versions.json`, `gallery.html`, build scripts, manifests
- `showme/` — 4 show-me sheets
- `checks/` — 2 check files

3 commits (renders-src / previews / rest). Base `muse/web-upgrade`.
Blob SHAs verified against local files after push (see lane workdir
`landing-round2-2026-11-23/lane-gallery-anim/`).

**Do not merge here** — handoff to the Bannon merge coordinator (web-upgrade
merges belong to the coordinator, same as round 1).

---

# PR-B #491 body

# Land animation evidence + retarget pipeline (round 2)

Round 2 landing, survey lane S2 (gallery + animation). Lands the animation
evidence and the retarget pipeline next to the #431 proof videos — 793 files,
~211 MB, pure additions, no existing file modified.

- `docs/evidence/anim-proof/` — 4 real-models videos + 35 frame checks
  (perfect/real/proof-check) + 10 final rigs + 144 evidence/report files
- `tools/animation/anim-retarget/` (new) — 139 files: the retarget pipeline
  (`shared/` scripts incl. the fixed `flip_2k26.py`, clips, part-a/part-b
  scripts and logs). The pre-fix `flip_2k26.py` lands under `real-models/`
  with a note; 57 byte-identical dupes skipped.
- `docs/evidence/nakamura-sbs/` (new) — 461 files: Nakamura side-by-side
  (6 moves rendered + 6 `koc2-real` variants + 2 `not_reading` moves,
  clips JSONs + manifest, work scripts/tools/models/decode/frame/probe).

6 commits (videos+checks / Ronye rigs / rigs-rest / retarget / evidence /
nakamura). Base `muse/web-upgrade`. Blob SHAs verified against local files
after push (see lane workdir `landing-round2-2026-11-23/lane-gallery-anim/`).

Not landed here: Drive-bound intermediates (frame dumps, raw `.clips` dumps,
superseded rig variants), ROMs, `ppp-visuals/` (held for a PPP decision).

**Do not merge here** — handoff to the Bannon merge coordinator (web-upgrade
merges belong to the coordinator, same as round 1).
