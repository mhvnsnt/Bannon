#!/usr/bin/env python3
"""Build manifest.tsv for the round-3 hidden-files survey (S1).
Reads hidden_all_raw.txt + per-group file lists; aggregates embedded from measured sizes."""
import os, json

WS = "/home/hatch/workspace"
rows = []  # (src, dest, bytes, verdict, notes)

def add(src, dest, nbytes, verdict, notes):
    rows.append((src, dest, nbytes, verdict, notes))

# ---------- LAND: .sweep-staging non-copy files (27) ----------
SWEEP_LAND = [
    ("compare/koc2-remote-WORKLOG.md", "remote KoC2 worklog (sweep compare)"),
    ("compare/toukon-remote-WORKLOG.md", "remote Toukon worklog (sweep compare)"),
    ("compare/toukon-remote-rebuild_dpac.py", "remote Toukon rebuild script"),
    ("compare/vpw2-remote-WORKLOG.md", "remote VPW2 worklog (sweep compare)"),
    ("driver-state.json", "snapshot-push driver state (done/results)"),
    ("driver.py", "snapshot-push driver tooling"),
    ("fetch_remote.py", "snapshot-push remote-fetch tooling"),
    ("push_binary.py", "snapshot-push binary-push tooling"),
    ("push_png.py", "snapshot-push png-push tooling"),
    ("stage.py", "snapshot-push staging tooling"),
    ("verify.py", "snapshot-push verify tooling"),
    ("watchdog.sh", "snapshot-push watchdog"),
    ("godwithin-delete-manifest.json", "godwithin deletion manifest (hash/path maps)"),
    ("godwithin-deletion-record.json", "godwithin deletion record (freed bytes)"),
    ("godwithin-remote-verify.json", "godwithin remote-verify record"),
    ("godwithin-transcode-check.json", "godwithin transcode-check record"),
    ("moveset-fill-delete-manifest.json", "moveset-fill deletion manifest"),
    ("moveset-fill-deletion-record.json", "moveset-fill deletion record"),
    ("moveset-fill-remote-verify.json", "moveset-fill remote-verify record"),
    ("joemashups-pull-stage.muse-github-snapshot-sync.json", "snapshot-sync state: joemashups-pull (owner/repo/branch/commit/paths; no secrets)"),
    ("joemashups-pull.paths", "snapshot-sync path list: joemashups-pull"),
    ("moveset-creator-v2-b1-stage.muse-github-snapshot-sync.json", "snapshot-sync state: moveset-creator-v2 b1"),
    ("moveset-creator-v2-b1.paths", "snapshot-sync path list: moveset-creator-v2 b1"),
    ("moveset-creator-v2-b2-stage.muse-github-snapshot-sync.json", "snapshot-sync state: moveset-creator-v2 b2"),
    ("moveset-creator-v2-b2.paths", "snapshot-sync path list: moveset-creator-v2 b2"),
    ("terabox-2k-move-stage.muse-github-snapshot-sync.json", "snapshot-sync state: terabox-2k-move"),
    ("terabox-2k-move.paths", "snapshot-sync path list: terabox-2k-move"),
]
for rel, note in SWEEP_LAND:
    p = os.path.join(WS, ".sweep-staging", rel)
    add(f".sweep-staging/{rel}", f"Bannon:docs/sweep-staging/{rel}@muse/wrestling-arcade",
        os.path.getsize(p), "LAND", note + "; docs/sweep-staging/ absent on arcade (verified)")

# ---------- LAND: .mega-staging (3 of 4) ----------
for f, note in [("dl_mega_file.py", "MEGA download helper script"),
                ("apt-megatools.log", "apt/megatools install log (URLs: ubuntu mirrors + github/cli + nodesource only)"),
                ("mega-jebus.log", "MEGA download run log (no mega.nz URLs)")]:
    p = os.path.join(WS, ".mega-staging", f)
    add(f".mega-staging/{f}", f"Bannon:docs/sweep-staging/mega-staging/{f}@muse/wrestling-arcade",
        os.path.getsize(p), "LAND", note)

# ---------- LAND: ts-spaces .harness (45 files) ----------
with open("/tmp/harness_files.txt") as fh:
    for line in fh:
        size, path = line.split(None, 1)
        path = path.strip()
        rel = path[len(WS)+1:]  # ts-spaces/<name>/.harness/...
        add(rel, f"Bannon:{rel}@muse/wrestling-arcade", int(size), "LAND",
            "space build/audit harness state (build+ audit JSON, probe-ui session/summary); no secrets; repo home = coordinator decision (follows remainder lane's spaces home)")

# ---------- LAND: space_data .previews (57 files) ----------
with open("/tmp/previews_files.txt") as fh:
    for line in fh:
        size, path = line.split(None, 1)
        path = path.strip()
        rel = path[len(WS)+1:]
        add(rel, f"Bannon:{rel}@muse/wrestling-arcade", int(size), "LAND",
            "space preview-card set (source PNG + thumbnail + preview card + OG card, or current.json pointer); generated from space builds; repo home = coordinator decision")

# ---------- LAND: avatars hidden frames/thumbs (14 files) ----------
with open("/tmp/avatar_hidden_files.txt") as fh:
    for line in fh:
        size, path = line.split(None, 1)
        path = path.strip()
        rel = path[len(WS)+1:]
        add(rel, f"Bannon:{rel}@muse/wrestling-arcade", int(size), "LAND",
            "Muse avatar generated frames/thumbnails (Mars's chosen avatar); Muse-system asset — repo home flagged for coordinator")

# ---------- LAND: voices (3 files) ----------
for f, note in [(".voice_history.jsonl", "voice pick history (2 entries: onboarding_pick + avatar_update voice_ids + descriptions)"),
                (".voice_onboarding_greeting.json", "onboarding greeting voice config (voice_id + description + prompt hashes)"),
                (".voice_preview_line.json", "voice preview line config (v2, greeting text + hashes)")]:
    p = os.path.join(WS, "voices", f)
    add(f"voices/{f}", f"Bannon:voices/{f}@muse/wrestling-arcade",
        os.path.getsize(p), "LAND", note + "; no secrets (ids + sha256 hashes only); Muse-system state — repo home flagged for coordinator")

# ---------- LANDED (already in repo; verified, do not re-push) ----------
# godwithin-we-devilwithin 8 dotfiles -> #515 (web-upgrade; spot-verified 2/2 CLWEAR + .cargo config)
GOD = [("sources/IngoHHacks_CLWEAR/.gitattributes", 66), ("sources/IngoHHacks_CLWEAR/.gitignore", 9121),
       ("sources/IngoHHacks_SWEAR/.gitattributes", 66), ("sources/IngoHHacks_SWEAR/.gitignore", 9121),
       ("sources/MrPrinceYL_devilwithin-coop/.gitignore", 554), ("sources/MrPrinceYL_tekken5-recomp/.gitignore", 554)]
for rel, sz in GOD:
    add(f"godwithin-we-devilwithin/{rel}", f"Bannon:docs/godwithin-sources/we-devilwithin/{rel}@muse/web-upgrade",
        sz, "LANDED", "in round-2 games manifest as land; landed in Bannon #515 (merged to web-upgrade); spot-verified present on web-upgrade")
for coop in ("MrPrinceYL_devilwithin-coop", "MrPrinceYL_tekken5-recomp"):
    add(f"godwithin-we-devilwithin/sources/{coop}/rust/.cargo", f"Bannon:docs/godwithin-sources/we-devilwithin/sources/{coop}/rust/.cargo@muse/web-upgrade",
        0, "LANDED", "dir container; config.toml inside landed in #515 (spot-verified 1/1)")
# pac-toolchain 6 -> #515 (spot-verified 4/4 ooz)
for rel, sz in [("ooz/.clang-format", 93), ("ooz/.editorconfig", 49), ("ooz/.gitignore", 65), ("ooz/.gitmodules", 82),
                ("yukesbpe/.gitattributes", 2518), ("yukesbpe/.gitignore", 4305)]:
    add(f"pac-toolchain/{rel}", f"Bannon:tools/pac-toolchain/{rel}@muse/web-upgrade",
        sz, "LANDED", "in round-2 games manifest as land; landed in Bannon #515; ooz 4/4 spot-verified present on web-upgrade")
# grok-declined-items 11 + expanded-moves-pull 4 -> #507 (merged)
GROK = [("lane-jp-sourcing/pulls/VPWStudio/.gitignore", 280),
        ("lane-jp-sourcing/pulls/VPWStudio/VPWStudio/.editorconfig", 206),
        ("lane-jp-sourcing/pulls/VPWStudio/VPWStudio/packages/Be.Windows.Forms.HexBox.1.6.1/.signature.p7s", 9461),
        ("lane-jp-sourcing/pulls/VPWStudio/VPWStudio/packages/OpenTK.3.3.2/.signature.p7s", 9473),
        ("lane-jp-sourcing/pulls/VPWStudio/VPWStudio/packages/OpenTK.GLControl.3.1.0/.signature.p7s", 9480),
        ("lane-jp-sourcing/pulls/menubg/.gitignore", 13),
        ("lane-jp-sourcing/pulls/vpw2-decomp/.gitignore", 159),
        ("lane-jp-sourcing/pulls/vpw2-decomp/.gitmodules", 343),
        ("lane-jp-sourcing/pulls/vpw2-decomp/tools/.gitignore", 9),
        ("lane-jp-sourcing/pulls/vpw2romid/.gitignore", 38),
        ("lane-jp-sourcing/pulls/vpwspal/.gitignore", 35)]
for rel, sz in GROK:
    add(f"grok-declined-items/{rel}", f"Bannon:docs/grok-declined-items/{rel}@muse/web-upgrade",
        sz, "LANDED", "in round-2 hunts-docs manifest as land; landed in Bannon #507 (merged); VPWStudio .gitignore spot-verified present on web-upgrade")
for rel, sz in [("sources/urban-reign-recomp/.gitattributes", 129), ("sources/urban-reign-recomp/.gitignore", 745),
                ("sources/urban-reign-recomp/.recomp.json", 915),
                ("sources/urban-reign-recomp/thirdparty/pcsx2/3rdparty/cpuinfo/deps/clog/.gitignore", 180)]:
    add(f"expanded-moves-pull/{rel}", f"Bannon:docs/expanded-moves-pull/{rel}@muse/web-upgrade",
        sz, "LANDED", "in round-2 hunts-docs manifest as land; landed in Bannon #507 (merged); 3/3 spot-verified present on web-upgrade")
# no-mercy fresh-clone .github dir + root dotfiles
add("no-mercy-reextract/work/fresh-clone/.github", "western-heart:.github@main", 0, "LANDED",
    "dir container; contents in round-2 games manifest: 2 landed in WH #1854 (clobber_guard.py, test_clobber_guard.py -> teardown/wwf-no-mercy/misc/), rest same as WH main")
add("no-mercy-reextract/work/fresh-clone/.gitignore", "western-heart:.gitignore@main", 183, "LANDED",
    "round-2 games manifest: same as WH main")
add("no-mercy-reextract/work/fresh-clone/.gitleaks.toml", "western-heart:.gitleaks.toml@main", 757, "LANDED",
    "round-2 games manifest: same as WH main")
# preview-clips wh dotfiles (sha256-identical to WH main files)
add("preview-clips/urban-reign/wh/.gitignore", "western-heart:.gitignore@main", 183, "LANDED",
    "sha256 4eb26e4c... identical to fresh-clone .gitignore, already in WH main (round-2: same)")
add("preview-clips/urban-reign/wh/.gitleaks.toml", "western-heart:.gitleaks.toml@main", 757, "LANDED",
    "sha256 f6fa9a96... identical to fresh-clone .gitleaks.toml, already in WH main (round-2: same)")
# western-heart-sourcing-rule 2
add("western-heart-sourcing-rule/.gitignore", "western-heart:.gitignore@main", 183, "LANDED",
    "round-2 hunts-docs manifest: same as WH main")
add("western-heart-sourcing-rule/.gitleaks.toml", "western-heart:.gitleaks.toml@main", 757, "LANDED",
    "round-2 hunts-docs manifest: same as WH main")
# .sweep-staging staging copies (31) — blob-SHA SAME verified this lane
with open("sweep_compare.json") as fh:
    comp = json.load(fh)
for local_rel, size, lsha, repo, branch, repo_path, verdict, rsha in comp:
    assert verdict == "SAME", (local_rel, verdict)
    short = repo.split("/")[1]
    add(local_rel, f"{short}:{repo_path}@{branch}", size, "LANDED",
        f"staging copy byte-identical to repo blob (git blob SHA {lsha} verified this lane); do not re-push")

# ---------- HOLD-SECRET ----------
add("mpersona-scaffold/.env", "HOLD", 2507, "HOLD-SECRET",
    "CONTAINS LIVE SECRETS (incl. the GitHub PAT the landing tooling reads) — never land, never read, never copy. Contents NOT opened by this lane.")

# ---------- HOLD-OTHER ----------
add("mpersona-scaffold/.env.example", "HOLD", 12840, "HOLD-OTHER",
    "env template (no live secrets) but MPersona scaffold is HOLD (program paused) — lands with the scaffold when resumed, not in round 3")
add("mpersona-scaffold/.gitignore", "HOLD", 598, "HOLD-OTHER",
    "MPersona scaffold on HOLD (program paused) — lands with the scaffold when resumed")
add(".mega-staging/mega-breezus.log", "HOLD", 196, "HOLD-OTHER",
    "contains 1 mega.nz share URL WITH a #-key fragment (counted, URL not printed) — coordinator decides whether a share-link key may land in the private repo")
# unreal-engine aggregates (from hidden_all_raw.txt)
ue_files, ue_dirs = [], []
with open("hidden_all_raw.txt") as fh:
    for line in fh:
        typ, size, path = line.split(None, 2)
        path = path.strip()
        if "/unreal-engine/" in path or path.endswith("/unreal-engine"):
            (ue_dirs if typ == "d" else ue_files).append((path, int(size)))
ue_fbytes = sum(s for _, s in ue_files)
add("unreal-engine/** (hidden files)", "HOLD", ue_fbytes, "HOLD-OTHER",
    f"BANNON HALF — {len(ue_files)} hidden files (upstream UE + third-party config: .gitignore/.editorconfig/.clang-format/.github etc.); unreal-engine/ is Bannon-side per HANDOFF, owned by their sweep; see plan for per-name breakdown")
add("unreal-engine/** (hidden dirs)", "HOLD", 0, "HOLD-OTHER",
    f"BANNON HALF — {len(ue_dirs)} hidden dirs (.github/.vscode/.deps/.calcite/.gitlab/.devcontainer/.idea/.tipi/.settings/.config/.ci/.azure-pipelines); contents not inventoried (Bannon half)")
# Bannon-* top-level dot entries (27)
import subprocess
bannon_git, bannon_wave, bannon_tmp = [], [], []
out = subprocess.run(["bash", "-c", "ls -d /home/hatch/workspace/bannon-*/.* 2>/dev/null | grep -v '/\\.$' | grep -v '/\\.\\.$'"],
                     capture_output=True, text=True).stdout.splitlines()
for p in out:
    rel = p[len(WS)+1:]
    if rel.endswith("/.git"):
        bannon_git.append(rel)
    elif ".env.example" in rel or ".gitignore" in rel or ".gitmodules" in rel or ".sync_hash" in rel:
        bannon_wave.append(rel)
    else:
        bannon_tmp.append(rel)
def _sz(rel):
    try:
        return os.path.getsize(os.path.join(WS, rel))
    except OSError:
        return 0
add("bannon-*/.git (top-level)", "HOLD", 0, "HOLD-OTHER",
    f"BANNON HALF — {len(bannon_git)} repo checkouts at workdir top level ({', '.join(bannon_git)}); repo metadata, never land; Bannon sweep owns")
add("bannon-wave3{{d,e,f}}/.env.example,.gitignore,.gitmodules,.sync_hash_*", "HOLD",
    sum(_sz(r) for r in bannon_wave), "HOLD-OTHER",
    f"BANNON HALF — {len(bannon_wave)} repo-checkout dotfiles in wave3d/e/f workdirs (incl. .env.example templates, .sync_hash_BANNON/CODEDUMMY markers); Bannon sweep owns")
add("bannon-direct-downloads/.gallows_tmp.html,.py7zr + bannon-real-crowd-arena/.api-tmp", "HOLD",
    sum(_sz(r) for r in bannon_tmp), "HOLD-OTHER",
    f"BANNON HALF — {len(bannon_tmp)} temp/state entries in Bannon workdirs ({', '.join(bannon_tmp)}); Bannon sweep owns")
# .git dirs (non-bannon, 30) — repo metadata, never land
GIT_GROUPS = [
    ("unreal-engine/.git dirs (2)", 618086882 + 65961560, "unreal-engine/UnrealEngine/.git (618 MB) + unreal-engine/Bannon/.git (66 MB); Bannon-side UE checkouts"),
    ("western-heart clones .git (4)", 92628563 + 60921040 + 14871284 + 14345463, "koc2-disk-decision/wh-size-probe, no-mercy-reextract/work/fresh-clone, preview-clips/urban-reign/wh, western-heart-sourcing-rule"),
    ("pulled upstream trees .git (21)", 12933112 + 11995963 + 11995963 + 8880753 + 8880753 + 5204778 + 460354 + 396060 + 123351 + 123351 + 80976 + 52591 + 51204 + 49642 + 49642 + 40202 + 36195 + 34729 + 34108 + 34072 + 33973,
     "VPWStudio/vpw2-decomp/menubg/vpw2romid/vpwspal (grok + moveside copies), akiarc/akifiletable/akitext/emuscripts, urban-reign-recomp, IngoHHacks x2, MrPrinceYL x2, bethesda bae/xedit, yukesbpe"),
    ("misc workdir .git (3)", 2630094 + 2157730 + 30638, "arcade-fight-move-2k26/lane-conversion/repo-ref, wrestling-game-coverage, steam-games-list"),
]
for name, sz, note in GIT_GROUPS:
    add(name, "HOLD", sz, "HOLD-OTHER", f"repo metadata — NEVER LAND (contents not inventoried): {note}")

# ---------- SKIP ----------
SKIP_DIRS = [
    (".hatch-browser", 583456064, 4669, "browser-task runtime state: snapshots/ 581 MB (2,327 jpg + 2,314 json + 9 png across browser-task:* dirs), outputs/ 249 KB (3 browser-page PDFs), 17 ga-child-tool JPGs; tool state, regenerable, far too big for GitHub"),
    (".qrvenv", 280459596, 2732, "python venv (QR tooling); reinstallable; contains numpy .f2py_f2cmap test files"),
    (".dotnet-extract", 70738852, 256, "extracted dotnet 8.0.34 runtime; re-extractable from the dotnet install"),
    (".mega-venv", 25960803, 1839, "python venv (mega tooling); reinstallable"),
    (".gdown-venv", 20780301, 1544, "python venv (gdown tooling); reinstallable"),
    (".bin", 17677617, 12, "tool binaries: rar/unrar distribution + gitleaks binary (16 MB); re-downloadable upstream"),
    (".pw-tmp", 12135995, 458, "playwright node_modules + package.json; npm-reinstallable"),
    (".tools", 10371328, 2, "gitleaks binary + tarball; re-downloadable upstream"),
    (".tools-bin", 6676074, 28, "extracted Debian packages (unrar-pkg, 7zip-pkg); apt-reinstallable"),
    (".local", 5353758, 13, "extracted innoextract Debian package; apt-reinstallable"),
    (".tmp-pw", 5148671, 122, "chromium temp profiles (org.chromium.Chromium.*) + playwright temp profiles; temp state"),
    (".blender-libs", 442248, 9, "local libEGL copy (Blender 4.0.2 reboot workaround, see AGENTS.md); system-lib copy, re-obtainable"),
    (".content-migrations", 2, 2, "runtime migration state (rollout/lock + copied.json); tool state"),
    (".pip-tmp", 0, 0, "empty dir; nothing to land"),
    (".tb-restore", 0, 0, "empty dir; nothing to land"),
]
for d, sz, cnt, note in SKIP_DIRS:
    add(d, "—", sz, "SKIP", f"{cnt} files; {note}")
# chrome profiles
for d, sz, note in [
    ("moveset-creator-features/.chrome-profile", 9872347, "browser profile for creator testing"),
    ("moveset-creator-features/.chrome-profile-pw", 89841212, "playwright browser profile for creator testing"),
    ("moveset-creator-v2/.chrome-profile", 63004559, "browser profile for creator v2 testing"),
    ("preview-clips/.chrome-profile-live", 7338371, "browser profile for preview-clips live checks"),
]:
    add(d, "—", sz, "SKIP", f"tool state (Chromium profile incl. cache/cookies/storage); regenerable; {note}")
# node_modules / venvs (non-top-level)
add("gltftools/node_modules", "—", 37126514, "SKIP", "npm tool state; reinstallable")
add("mpersona-scaffold/.venv", "—", 1920153682, "SKIP", "python venv, 1.92 GB; reinstallable; MPersona paused in any case")
add("unreal-engine + blender bundled venv dirs (5)", "—", 579540 + 52391 + 39188 + 38334 + 34080, "SKIP",
    "UE-bundled Python3 venv stubs (WinArm64/Win64/Linux/Mac) + Blender python venv stub; tool-install state")
# round-2-decided skips (do not re-litigate)
add("koc2-vpw2-moveside/sources/aki/github/** (14 dotfiles)", "—", 280+206+9461+9473+9480+13+60+15+13+159+343+9+38+537, "SKIP",
    "round-2 games manifest: skip-upstream (whole aki/github upstream tree skipped; 692 files skip-upstream + 1 same). The grok copy of VPWStudio/vpw2-decomp/menubg/vpw2romid/vpwspal dotfiles DID land in #507 — these are the duplicate moveside copies")
add("moveset-creator-v2/.chrome.log + .chrome8.log", "—", 6387 + 7919, "SKIP",
    "round-2 creator manifest: SKIP (run logs; 'SKIP unless lane wants diagnostics'); decision stands — 14 KB of Chrome run logs")
add("koc2-english/pcsx2/squashfs-root/.DirIcon", "—", 0, "SKIP",
    "round-2 games manifest: skip-junk (symlink inside a squashfs extract)")
add("sweep-binary-retry/retry-b2-arcade-text-stage/arcade/emulatorjs/data/cores/.npmignore", "—", 27, "SKIP",
    "upstream EmulatorJS file; EmulatorJS delta is NO-LAND (re-pullable upstream v4.2.3) per round-2 S5")
# build/tool artifacts
add("arcade-fight-move-2k26/lane-conversion/decoder-src/K26Decode/obj/Release/net8.0/.NETCoreApp,Version=v8.0.AssemblyAttributes.cs", "—", 194, "SKIP",
    "dotnet build artifact in obj/; regenerable on build")
add("arcade-fight-move-2k26/lane-conversion/dotnet-extract/usr/lib/dotnet/shared/Microsoft.NETCore.App/8.0.34/.version", "—", 48, "SKIP",
    "dotnet runtime version marker inside an extracted runtime; re-extractable")
add("bin/blender-4.0.2-linux-x64/.../.doxyfile + rigify/.pep8", "—", 58 + 35, "SKIP",
    "files inside the Blender 4.0.2 install tree; tool-install state")
add("custom-skills/*/.write-lock (5 files)", "—", 0, "SKIP",
    "0-byte skill lock files (pre_made_parts_first, time_sensitive_auth, verify_downloads_on_disk, verify_live_before_asserting, verify_widget_tokens); runtime lock state")
# .space-build outputs
add("space-versions/*/*/tree/.space-build* (12 space-versions)", "—", 5932544, "SKIP",
    "regenerable build outputs (built index.html + manifest.json per version; .space-build-cloudflare holds deploy-manifest.json, no secrets found); source trees land via remainder lane, outputs rebuild")
add("ts-spaces/*/.space-build* (9 spaces)", "—", 3765867, "SKIP",
    "regenerable build outputs (built index.html + manifest.json per space); source lands via remainder lane, outputs rebuild")
# empty dirs
add("empty hidden dirs (5)", "—", 0, "SKIP",
    "ts-spaces/.proposals, avatars/.uploads, voices/.preview_clips, voices/.voice_preview_line_pending, mpersona-scaffold/.deepeval — all 0 bytes, nothing to land")
add("mpersona-scaffold/.pytest_cache", "—", 37, "SKIP",
    "pytest cache (contains only a .gitignore); regenerable test-runner state")
add("ts-spaces/*/.harness/probe-ui/sock (9 sockets)", "—", 0, "SKIP",
    "Unix sockets (live probe-ui IPC endpoints); not files, not landable")

# ---------- write ----------
with open("manifest.tsv", "w") as fh:
    fh.write("src\tdest\tbytes\tverdict\tnotes\n")
    for src, dest, nbytes, verdict, notes in rows:
        fh.write(f"{src}\t{dest}\t{nbytes}\t{verdict}\t{notes}\n")

from collections import defaultdict
tot = defaultdict(lambda: [0, 0])
for src, dest, nbytes, verdict, notes in rows:
    tot[verdict][0] += 1
    tot[verdict][1] += nbytes
print(f"rows: {len(rows)}")
for v in ("LAND", "LANDED", "HOLD-SECRET", "HOLD-OTHER", "SKIP"):
    print(f"{v}: {tot[v][0]} rows, {tot[v][1]} bytes")
# LAND file count (per-file rows only)
land_files = sum(1 for r in rows if r[3] == "LAND")
print(f"LAND files (per-file rows): {land_files}")
json.dump({v: tot[v] for v in tot}, open("totals.json", "w"), indent=1)
