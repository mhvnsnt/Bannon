#!/usr/bin/env python3
"""Build the Bannon web-game deploy tree from the repo checkout.

The deploy tree mirrors repo-relative paths so the engine's relative fetches
(assets/..., src/data/model_sources.json) resolve unchanged:

    <out>/BANNON_v150.html            the live engine (NOT index.html)
    <out>/index.html                  landing page (tools/hosting/landing.html)
    <out>/iframe-test.html            bridge test page (tools/hosting/iframe-test.html)
    <out>/roster.json
    <out>/src/data/model_sources.json
    <out>/assets/...                  only what the engine fetches at runtime

What "the engine fetches" means (derived, not guessed — see
docs/handoff/web-upgrade-hosting.md):
  * every literal assets/... path in BANNON_v150.html (211 refs: 162 GLBs,
    27 JSONs, 16 JS, 4 PNGs, 2 tron videos), minus the one phantom
    (assets/BANNON_mocap_full_data.json, referenced but not in the tree);
  * the whole assets/moves/clips/ dir (1,414 JSONs — clips load lazily by
    name from the moveset registry + CAPTURES, so the full set is the
    honest unit) PLUS a generated .json.jgz (gzip) twin of every clip.
    The engine's __clipJsonFetch tries '<key>.json.jgz' FIRST and only
    stops asking after the first miss — but it loads clips in PARALLEL,
    so every concurrent fetch probes .jgz before any miss lands: the
    deployed play test measured 1,011 failed requests (mostly .jgz 404s)
    in one run, and the storm starved the moveset-registry fetch
    (loaded=false) and the Rapier init. Shipping the .jgz twins turns
    every probe into a hit (the engine gunzips with its vendored fflate)
    and kills the storm. The twins are GENERATED at deploy time, never
    committed — the repo holds only the .json sources;
  * the whole assets/mocap/ dir (206 files — the FBX library
    auto-loads them; names are built dynamically as 'assets/mocap/' + name);
  * the 16 jukebox tracks in assets/audio/ (built dynamically as
    'assets/audio/' + name; dbz.m4a is referenced but not in the tree);
  * the whole assets/models/crowd/ + assets/models/arena_props/ dirs
    (KayKit CC0 crowd + arena dressing, 36 files — loaded dynamically by
    assets/js/bannon_kaykit.js as dir + name + '.glb'; found by the
    deployed boot probe 2026-11-19: 125x 404s until these dirs shipped);
  * src/data/model_sources.json (fetched by the engine at runtime).

Deliberately NOT deployed (not fetched by the match path):
  * assets/models/env/ (~196 MB of MDickie roam-venue GLBs — free-roam only;
    venues.json itself IS deployed, the venue GLBs stream per-file on demand
    in roam mode and 404 gracefully there; a follow-up sync can add them);
  * assets/moves/{fbx,datasets,urban-reign,def-jam,sheets,wmxix-*} (source
    data, zero runtime references);
  * assets/{stages,customizer,fonts,data,creation,
    voice_references,mdickie_extracted}/ (zero runtime references);
    EXCEPT assets/reference/modhunt/glb/rings/ — the six/eight-sided
    ring GLBs load by name at runtime (BANNON_RING_NSIDED), so the
    whole dir ships via WHOLE_DIRS below. The 2K kit dirs
    (assets/reference/wwe2k26/glb/{audience,arena} +
    assets/reference/wwe2k19/{glb/arenas,textures}) had the same by-name
    problem; ported from main #355 (2026-11-22) + the phone-speed lane
    (j1b), they now ship via WHOLE_DIRS below (WIRING_PLAN.md §6 gap closed).
  * BANNON_v150.src.html (dev snapshot, not served), index.html (stale v116).

Usage: python3 tools/hosting/build_deploy_tree.py [--repo .] [--out DIR]
Writes a manifest.json into the deploy tree (file list + sizes + sha256 of
the engine file) and prints a size summary. Safe to re-run (rebuilds clean).
"""
import argparse
import gzip
import hashlib
import json
import os
import re
import shutil
import sys

ENGINE = "BANNON_v150.html"
# jukebox tracks (BANNON_JUKEBOX DEFAULT_TRACKS, 'assets/audio/' + name).
AUDIO_TRACKS = [
    "bannon_theme.m4a", "opps_fallin.ogg", "gmg_champion.ogg", "dx.ogg",
    "cult.ogg", "caution.ogg", "jeans.ogg", "ceo_mindset.ogg",
    "sickness.mp3", "slo_burn.mp3", "dbz.m4a",
    "mars_japanese_denim.m4a", "mars_zumbando.m4a", "mars_dio.m4a",
    "mars_picadero.m4a", "mars_obscuro.m4a",
]
# Whole directories deployed in full (dynamic by-name loads inside them).
WHOLE_DIRS = ["assets/moves/clips", "assets/mocap",
              # LOADED BY NAME AT RUNTIME, so the literal-path scan below never sees them (Claude,
              # 2026-11-22). MEASURED on the live VM build: the 2K26 ring kit 404'd and every match fell
              # back to the procedural ring the owner keeps reporting; the 2K19 arenas and the decoded
              # 2K26 clips (BANNON_K26: DIR + hash + '.json') were missing the same way.
              "assets/moves/2k26/clips-animit",
              "assets/reference/modhunt/glb/rings",
              "assets/reference/wwe2k26/glb/arena", "assets/reference/wwe2k26/arenas",
              "assets/reference/wwe2k19/glb/arenas", "assets/reference/wwe2k19/textures",
              # Real 2K26 arena GLBs (arena wiring lane, 2026-11-23):
              # BANNON_ARENA_2K26 loads them BY NAME (dir + stem), so the
              # literal-path scan never sees them — same as the 2K19 arenas.
              "assets/models/2k26/arena",
              "assets/reference/defjam-vendetta-recomp/six-sided-ring",
              # Append-wire-all (2026-11-23): the show-mode wiring brick
              # fetches these dirs' JSONs at runtime (universe-data,
              # modes-registry, mygm-stars, match-types,
              # match-creator-tables, championship-registry, tier0-teams
              # + other files in the dirs load by name). Same three dirs
              # already ship whole in scripts/bundle_apk_assets.cjs
              # (~11 MB together). The 8 named JSONs are also literals in
              # the appended bricks, so the REF_RE scan below picks them
              # up too — but ONLY if this tree is built AFTER the append.
              # Build order is append first, deploy tree second.
              "assets/modes", "assets/matchtypes", "assets/creation",
              # 2K kit (phone-speed lane j1b, 2026-11-22): the real 2K26
              # crowd (audience/ — LOD0 + lod1/lod2 subdirs), the 2K26 ring
              # kit (arena/), and the 2K19 arena geometry + its external
              # textures. All load BY NAME at runtime (registry / PRESETS /
              # RING_GLBS / texmap), so the HTML grep can never find them —
              # without these entries the live site 404s them and the match
              # silently falls back (old crowd, procedural arena).
              "assets/reference/wwe2k26/glb/audience",
              "assets/reference/wwe2k26/glb/arena",
              "assets/reference/wwe2k19/glb/arenas",
              "assets/reference/wwe2k19/textures"]
# Small whole dirs (every file in them is referenced or trivially small).
SMALL_DIRS = ["assets/ring", "assets/vendor", "assets/dialogue",
              "assets/icons", "assets/js", "assets/tron",
              "assets/models/crowd", "assets/models/arena_props"]
# Extra single files (referenced outside the HTML grep, or named by task).
EXTRA_FILES = ["roster.json", "src/data/model_sources.json",
               "assets/moves/moveset_sources.json",
               # Append-wire-all (2026-11-23): single JSONs the new bricks
               # fetch at runtime. All are also literals in the appended
               # bricks (REF_RE picks them up post-append); listing them
               # here makes the deploy correct even if the tree is built
               # before the append. assets/props/2k26 is deliberately NOT
               # a whole dir here (size unverified; the 19 prop GLBs the
               # choosable catalogs brick names ARE literals, so REF_RE
               # covers them post-append).
               "assets/data/wwe2k26-tier23-tables.json",
               "assets/moves/2k26/clip-joint-hashes.json",
               "assets/moves/2k26/move-clip-linkage.json",
               "assets/moves/2k26/nonmove-motion-clips.json",
               "assets/images/bannon_show_images.json"]
# Literal-path pattern: only the extensions the engine fetches.
REF_RE = re.compile(r"assets/[A-Za-z0-9_./-]*\.(?:glb|json|png|js|mp4|webm)")


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--repo", default=".")
    ap.add_argument("--out", default=None,
                    help="deploy staging dir (default: <repo>/dist-bannon)")
    # --list: print the sparse-checkout patterns this tree needs and exit (no file reads beyond the
    #   engine HTML). Lets .github/workflows/deploy-vm.yml check out ONLY what ships — a full checkout
    #   of this repo is ~8 GB and the VM has ~15 GB free (Claude, 2026-11-21).
    # --link: hard-link repo files into the tree instead of copying (same filesystem), so staging the
    #   ~3.4 GB tree costs no extra disk. Falls back to a copy per file when linking is not possible.
    ap.add_argument("--list", action="store_true")
    ap.add_argument("--link", action="store_true")
    args = ap.parse_args()
    repo = os.path.abspath(args.repo)
    out = os.path.abspath(args.out or os.path.join(repo, "dist-bannon"))

    engine_path = os.path.join(repo, ENGINE)
    if not os.path.exists(engine_path):
        print(f"engine not found: {engine_path}", file=sys.stderr)
        return 1
    with open(engine_path, encoding="utf-8", errors="replace") as f:
        html = f.read()
    refs = sorted(set(REF_RE.findall(html)))
    if args.list:
        pats = ["/" + ENGINE, "/tools/hosting/"]
        pats += ["/" + r for r in refs]
        pats += ["/assets/audio/" + t for t in AUDIO_TRACKS]
        pats += ["/" + e for e in EXTRA_FILES]
        pats += ["/" + d + "/" for d in WHOLE_DIRS + SMALL_DIRS]
        print("\n".join(pats))
        return 0

    files = set()
    missing = []
    for r in refs:
        if os.path.exists(os.path.join(repo, r)):
            files.add(r)
        else:
            missing.append(r)
    for t in AUDIO_TRACKS:
        p = "assets/audio/" + t
        if os.path.exists(os.path.join(repo, p)):
            files.add(p)
        else:
            missing.append(p)
    for extra in EXTRA_FILES:
        if os.path.exists(os.path.join(repo, extra)):
            files.add(extra)
        else:
            missing.append(extra)
    for d in WHOLE_DIRS + SMALL_DIRS:
        dpath = os.path.join(repo, d)
        if not os.path.isdir(dpath):
            missing.append(d + "/ (dir absent)")
            continue
        for root, _dirs, names in os.walk(dpath):
            for n in names:
                files.add(os.path.relpath(os.path.join(root, n), repo))

    if os.path.isdir(out):
        shutil.rmtree(out)
    os.makedirs(out)
    total = 0
    manifest_files = []
    for rel in sorted(files):
        src = os.path.join(repo, rel)
        dst = os.path.join(out, rel)
        os.makedirs(os.path.dirname(dst), exist_ok=True)
        if args.link:
            try:
                os.link(src, dst)
            except OSError:
                shutil.copyfile(src, dst)
        else:
            shutil.copyfile(src, dst)
        size = os.path.getsize(dst)
        total += size
        manifest_files.append({"path": rel, "bytes": size})
    # Generated .json.jgz twins of every clip (see docstring: kills the
    # parallel .jgz probe storm). Deterministic gzip (mtime=0) so the
    # deploy tree is reproducible.
    jgz = 0
    jgz_bytes = 0
    for rel in sorted(files):
        if not (rel.startswith("assets/moves/clips/") and rel.endswith(".json")):
            continue
        src = os.path.join(repo, rel)
        dst = os.path.join(out, rel + ".jgz")
        with open(src, "rb") as f:
            raw = f.read()
        with open(dst, "wb") as out_f:
            with gzip.GzipFile(filename="", mode="wb", fileobj=out_f, mtime=0) as g:
                g.write(raw)
        size = os.path.getsize(dst)
        jgz += 1
        jgz_bytes += size
        total += size
        manifest_files.append({"path": rel + ".jgz", "bytes": size, "generated": "gzip"})
    print(f"generated .jgz twins: {jgz} files, {jgz_bytes / 1048576:.1f} MB")
    # Engine + landing + iframe test page.
    for src_rel, dst_rel in [(ENGINE, ENGINE),
                             ("tools/hosting/landing.html", "index.html"),
                             ("tools/hosting/iframe-test.html", "iframe-test.html")]:
        src = os.path.join(repo, src_rel)
        if not os.path.exists(src):
            print(f"WARNING: missing {src_rel}", file=sys.stderr)
            continue
        dst = os.path.join(out, dst_rel)
        shutil.copyfile(src, dst)
        size = os.path.getsize(dst)
        total += size
        manifest_files.append({"path": dst_rel, "bytes": size})

    with open(engine_path, "rb") as f:
        engine_sha = hashlib.sha256(f.read()).hexdigest()
    manifest = {
        "engine": ENGINE,
        "engine_sha256": engine_sha,
        "engine_bytes": os.path.getsize(engine_path),
        "files": len(manifest_files),
        "total_bytes": total,
        "missing_referenced": sorted(set(missing)),
        "entries": manifest_files,
    }
    with open(os.path.join(out, "manifest.json"), "w") as f:
        json.dump(manifest, f, indent=1)
    print(f"deploy tree: {out}")
    print(f"files: {len(manifest_files)}  total: {total/1048576:.1f} MB")
    print(f"engine sha256: {engine_sha[:16]}...")
    if missing:
        print(f"referenced-but-absent ({len(set(missing))}): "
              + ", ".join(sorted(set(missing))))
    return 0


if __name__ == "__main__":
    sys.exit(main())
