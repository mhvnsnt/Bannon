#!/usr/bin/env python3
"""Batch 10 deletion: regenerable pair/preview alternates + verification renders
+ re-downloadable PCSX2 AppImage. Final push to open the editor-build gate.

a. pairs/ + stage3/out/previews/: delete ONLY .json files with st_nlink == 1
   (re-checked at delete time). These are alternate pair/preview variants NOT
   in the staged creator payload (deploy/previews/ holds 1,026 files, ALL
   hard-linked: 890 from pairs/ + 136 solos from stage3/out/previews/).
   The selected (linked) files are untouched. Regenerable: build_pairs_new.py
   + build_solo_previews.py (kept in the workdirs) run on the repo clips
   (in main). Scripts, clip_index.json, probe_checkpoint.json, staging.json,
   preview_build_log.json, work/ docs are KEPT.
b. stage4/frames/: rendered PNG frames (per-hash subdirs), regenerable via
   the moveset lane's renderer from the repo clips. The stage4 manifests,
   .md, .py files are KEPT.
c. lane-retargeter/renders/: Blender verification renders + contact sheets,
   regenerable via code/render_verify.py from the repo clips. The verdicts
   are kept in code/render_check.json + HANDOFF.md + WORKLOG.md.
d. universal-rig/ .png files (529): bind + posed verification renders
   (renders_w*/ subdirs), regenerable via Blender from the kept local GLBs.
   Verdicts are kept in TRACKER.md / reports. All .glb/.json/.log/.pre-strip/
   docs are KEPT.
e. koc2-english/pcsx2/pcsx2-v2.8.2-linux-appimage-x64-Qt.AppImage
   (sha256 0c46bb6a88aa2782b10853a7b07cf3387ba99cbef2b966372cd2315b8571abea):
   pristine upstream PCSX2 v2.8.2 release, re-downloadable from
   github.com/PCSX2/pcsx2/releases. The WORKING copy (squashfs-root/, used
   by the lane's documented ./squashfs-root/AppRun -batch path) is KEPT.
   The BIOS (only copies, not re-downloadable) and memcards are KEPT.
f. koc2-english/pcsx2/shots/*.png: boot-test screenshots, regenerable by
   re-running the boot tests (pcsx2-nav.sh shot). The WORKLOG's written
   boot record is kept. The shots/ dir itself is KEPT (live script target).
"""
import os, shutil

deleted, skipped = [], []
freed = 0

def delete_file(p, label):
    global freed
    size = os.path.getsize(p)
    os.remove(p)
    deleted.append(f"{p} [{label}]")
    freed += size

# (a) link-1 .json in pairs/ + stage3/out/previews/
for d in ['/home/hatch/workspace/bannon-moveset-preview/stages/pairs',
          '/home/hatch/workspace/bannon-moveset-preview/stages/stage3/out/previews']:
    for root, dirs, files in os.walk(d):
        for fn in sorted(files):
            if not fn.endswith('.json'):
                continue
            p = os.path.join(root, fn)
            if os.lstat(p).st_nlink == 1:
                delete_file(p, 'link-1 pair/preview alternate, regenerable')
            # else: linked into deploy payload — untouched

# (b) stage4/frames/
frames = '/home/hatch/workspace/bannon-moveset-preview/stages/stage4/frames'
n = 0
for root, dirs, files in os.walk(frames):
    for fn in files:
        delete_file(os.path.join(root, fn), 'stage4 render frame, regenerable')
        n += 1
for root, dirs, files in os.walk(frames, topdown=False):
    for dd in dirs:
        dp = os.path.join(root, dd)
        if not os.listdir(dp):
            os.rmdir(dp)
if os.path.isdir(frames) and not os.listdir(frames):
    os.rmdir(frames)

# (c) lane-retargeter/renders/
rdir = '/home/hatch/workspace/arcade-fight-move-2k26/lane-retargeter/renders'
for root, dirs, files in os.walk(rdir):
    for fn in files:
        delete_file(os.path.join(root, fn), 'retargeter verification render, regenerable')
for root, dirs, files in os.walk(rdir, topdown=False):
    for dd in dirs:
        dp = os.path.join(root, dd)
        if not os.listdir(dp):
            os.rmdir(dp)
if os.path.isdir(rdir) and not os.listdir(rdir):
    os.rmdir(rdir)

# (d) universal-rig .png files
urig = '/home/hatch/workspace/bannon-working-game/universal-rig'
for root, dirs, files in os.walk(urig):
    for fn in files:
        if fn.endswith('.png'):
            delete_file(os.path.join(root, fn), 'universal-rig verification render, regenerable')
# remove render-output subdirs that are now empty (renders_w*, sheets, etc.)
for root, dirs, files in os.walk(urig, topdown=False):
    for dd in dirs:
        dp = os.path.join(root, dd)
        if not os.listdir(dp) and ('render' in dd or 'sheet' in dd):
            os.rmdir(dp)

# (e) PCSX2 AppImage
appimage = '/home/hatch/workspace/koc2-english/pcsx2/pcsx2-v2.8.2-linux-appimage-x64-Qt.AppImage'
if os.path.isfile(appimage):
    delete_file(appimage, 'PCSX2 v2.8.2 upstream AppImage, re-downloadable; squashfs-root kept')

# (f) koc2 pcsx2 shots/*.png (keep the dir)
shots = '/home/hatch/workspace/koc2-english/pcsx2/shots'
if os.path.isdir(shots):
    for fn in os.listdir(shots):
        p = os.path.join(shots, fn)
        if os.path.isfile(p) and fn.endswith('.png'):
            delete_file(p, 'koc2 boot-test screenshot, regenerable')

print(f"deleted: {len(deleted)} files, {freed} bytes ({freed//1024} KB)")
print(f"skipped: {len(skipped)}")
import json
json.dump({'deleted': len(deleted), 'freed_bytes': freed, 'freed_kb': freed // 1024},
          open('/home/hatch/workspace/disk-clear-editor-build/batch10_final.json', 'w'), indent=2)
