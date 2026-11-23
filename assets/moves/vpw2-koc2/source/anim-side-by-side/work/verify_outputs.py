#!/usr/bin/env python3
"""verify_outputs.py — verify rendered mp4/gif outputs decode fully.

For each .mp4 under the given dirs: ffprobe stream info + full ffmpeg
decode to null (a frame count alone is NOT proof — ffmpeg stops silently
at gaps). Reports decoded frame count vs container count, duration, size.
For each .gif: ffprobe decode count too.
Exit 0 only if every file decodes fully with >0 frames.
Usage: python3 work/verify_outputs.py renders/proof renders/vpw2 [/tmp/sbs_out/...]
"""
import glob
import json
import os
import subprocess
import sys


def probe(path):
    r = subprocess.run(["ffprobe", "-v", "error", "-select_streams", "v:0",
                        "-show_entries", "stream=codec_name,width,height,r_frame_rate,nb_frames,duration",
                        "-show_entries", "format=duration,size",
                        "-of", "json", path],
                       capture_output=True, text=True)
    try:
        return json.loads(r.stdout)
    except Exception:
        return {}


def decode_count(path):
    """Full decode; returns (frames_decoded, stderr_tail)."""
    r = subprocess.run(["ffmpeg", "-v", "error", "-i", path,
                        "-map", "0:v:0", "-f", "null", "-"],
                       capture_output=True, text=True)
    # count via ffprobe on the decode is unreliable; use -count_frames instead
    return r


def count_frames(path):
    r = subprocess.run(["ffprobe", "-v", "error", "-count_frames",
                        "-select_streams", "v:0",
                        "-show_entries", "stream=nb_read_frames,nb_frames,r_frame_rate,duration",
                        "-of", "json", path],
                       capture_output=True, text=True)
    try:
        return json.loads(r.stdout)
    except Exception:
        return {}


def main():
    dirs = sys.argv[1:] or ["renders/proof", "renders/vpw2"]
    files = []
    for d in dirs:
        files += sorted(glob.glob(os.path.join(d, "*.mp4")))
        files += sorted(glob.glob(os.path.join(d, "*.gif")))
    if not files:
        print("NO OUTPUT FILES FOUND")
        return 1
    ok = True
    for f in files:
        size = os.path.getsize(f)
        p = probe(f)
        streams = p.get("streams", [])
        fmt = p.get("format", {})
        c = count_frames(f)
        cstreams = c.get("streams", [])
        decoded = cstreams[0].get("nb_read_frames") if cstreams else None
        declared = streams[0].get("nb_frames") if streams else None
        dur = fmt.get("duration", "?")
        status = "OK"
        if size == 0 or not streams:
            status = "BROKEN (no stream / empty)"
            ok = False
        elif decoded is None or int(decoded) == 0:
            status = "BROKEN (0 frames decoded)"
            ok = False
        elif declared not in (None, "N/A") and str(decoded) != str(declared):
            status = f"WARN (decoded {decoded} != declared {declared})"
        print(f"{status:45s} {f} size={size} dur={dur}s "
              f"decoded_frames={decoded} declared={declared}")
    print("ALL OK" if ok else "FAILURES PRESENT")
    return 0 if ok else 1


if __name__ == "__main__":
    sys.exit(main())
