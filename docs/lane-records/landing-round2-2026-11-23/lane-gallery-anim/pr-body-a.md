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
