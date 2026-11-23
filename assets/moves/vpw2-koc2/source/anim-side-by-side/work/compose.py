#!/usr/bin/env python3
"""compose.py — side-by-side VPW2<->KoC2 move videos (mp4 + GIF).

Renders each side with work/render_clip_blender.py (SAME model, SAME camera,
SAME framing), time-aligns by freeze-padding the shorter side to the longer
(no speed change — honest timing), stacks them left/right with labels.

Usage:
  # side-by-side (VPW2 left, KoC2 right)
  python3 compose.py --move "German Suplex" --wrestler Chono \\
      --left vpw2-clips/chono_german.json [--left-recv ...] \\
      --right koc2-clips/chono_german.json [--right-recv ...] \\
      --out renders/chono/german-suplex

  # single clip only (proof / unique moves)
  python3 compose.py --single --move "German Suplex" \\
      --left clips/AKI_ROLLING_GERMANS_REPEAT.json --left-recv ...__RECV.json \\
      --out renders/proof/german-suplex

Outputs: <out>.mp4, <out>.gif. Frames go to /tmp (workspace is at its disk
quota) and are deleted after assembly unless --keep-frames is given.
"""
import argparse
import glob
import json
import os
import shutil
import subprocess
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
RENDER = os.path.join(HERE, "render_clip_blender.py")
# Blender binary: /usr/bin/blender does NOT survive VM restarts — the
# workspace copy does (~/workspace/bin/blender-4.0.2-linux-x64/blender).
# Set BLENDER to it when the system one is gone.
BLENDER = os.environ.get("BLENDER", "blender")
# Local copy (2026-11-20 resume): ~/workspace/bannon-glb-copy/ was deleted by
# the repo sweep; this is the identical file (md5 c326269b296d67877d4a7b2e79cf0e9a,
# 1,073,172 B) recovered from bannon-upgrade/assets/models/ and kept in-lane
# so no sweep can take it again.
GLB = os.path.join(HERE, "models", "BANNON_repaired.glb")
FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"


def run(cmd, **kw):
    print("+", " ".join(str(c) for c in cmd), flush=True)
    r = subprocess.run(cmd, **kw)
    if r.returncode != 0:
        raise SystemExit(f"FAILED ({r.returncode}): {cmd[0]}")
    return r


def clip_frames(path):
    with open(path) as f:
        d = json.load(f)
    return len(d["keys"])


def impact_frame(clip):
    """Frame of max downward pelvis velocity — the slam/landing moment."""
    keys = clip["keys"]
    best, bestv = 0, 0.0
    for i in range(1, len(keys)):
        v = keys[i]["pose"]["pelvis"][1] - keys[i - 1]["pose"]["pelvis"][1]
        if v < bestv:
            bestv, best = v, i
    return best


def shift_clip(clip, frames, fps=60):
    """Shift a clip's key times by `frames` (negative = earlier). Holds the
    first pose at t=0 when the shift pushes the start later; drops keys
    pushed before t=0 when earlier."""
    import copy
    d = copy.deepcopy(clip)
    dt = frames / fps
    keys = []
    for k in d["keys"]:
        t = round(k["t"] + dt, 4)
        if t >= 0:
            keys.append({"t": t, "pose": k["pose"]})
    if not keys:
        keys = [dict(d["keys"][0], t=0.0)]
    if keys[0]["t"] > 0:
        keys.insert(0, {"t": 0.0, "pose": keys[0]["pose"]})
    d["keys"] = keys
    d["dur"] = round(keys[-1]["t"] + 1.0 / fps, 4)
    return d


def align_pair(main_path, recv_path, tag, fps=60):
    """Shift the receiver clip so its impact frame matches the attacker's.
    Returns the (possibly shifted) recv path; no-op when already aligned
    within 1 frame. Shifted copies live in /tmp (quota)."""
    with open(main_path) as f:
        main = json.load(f)
    with open(recv_path) as f:
        recv = json.load(f)
    diff = impact_frame(main) - impact_frame(recv)
    if abs(diff) <= 1:
        print(f"align {tag}: impacts already aligned "
              f"(P1 {impact_frame(main)} / P2 {impact_frame(recv)})")
        return recv_path
    out = f"/tmp/sbs_frames/{tag}_recv_shifted.json"
    os.makedirs(os.path.dirname(out), exist_ok=True)
    with open(out, "w") as f:
        json.dump(shift_clip(recv, diff, fps), f)
    print(f"align {tag}: shifted receiver by {diff:+d} frames "
          f"(P1 impact {impact_frame(main)}, P2 was {impact_frame(recv)})")
    return out


def render_side(glb, clip, recv, frames_dir, fps=60, width=960, height=540,
                recv_offset=0.65, recv_side=0.0, renderer=None,
                scale_spine=False, resume=False):
    os.makedirs(frames_dir, exist_ok=True)
    cmd = [BLENDER, "-b", "--python", renderer or RENDER, "--",
           "--glb", glb, "--clip", clip,
           "--out", os.path.join(frames_dir, "f_"),
           "--fps", str(fps), "--width", str(width), "--height", str(height),
           "--recv-offset", str(recv_offset), "--recv-side", str(recv_side)]
    if scale_spine:
        cmd += ["--scale-spine"]
    if resume:
        cmd += ["--resume"]
    if recv:
        cmd += ["--recv", recv]
    run(cmd)
    n = len(glob.glob(os.path.join(frames_dir, "f_*.jpg")))
    print(f"rendered {n} frames -> {frames_dir}")
    if n == 0:
        raise SystemExit(f"FAILED: Blender rendered 0 frames into {frames_dir} "
                         f"(clip {clip}) — check the Blender output above")
    return n


def frames_to_mp4(frames_dir, out_mp4, fps=60):
    run(["ffmpeg", "-y", "-v", "error",
         "-framerate", str(fps), "-i", os.path.join(frames_dir, "f_%04d.jpg"),
         "-c:v", "libx264", "-pix_fmt", "yuv420p", "-crf", "20",
         "-movflags", "+faststart", out_mp4])


def mp4_to_gif(in_mp4, out_gif, width=640, fps=20):
    pal = out_gif + ".palette.png"
    run(["ffmpeg", "-y", "-v", "error", "-i", in_mp4,
         "-vf", f"fps={fps},scale={width}:-1:flags=lanczos,palettegen",
         pal])
    run(["ffmpeg", "-y", "-v", "error", "-i", in_mp4, "-i", pal,
         "-lavfi", f"fps={fps},scale={width}:-1:flags=lanczos[x];[x][1:v]paletteuse",
         "-loop", "0", out_gif])
    os.remove(pal)


def side_by_side(left_mp4, right_mp4, out_mp4, left_label, right_label,
                 move_title, fps=60):
    # durations via ffprobe
    def dur(p):
        r = subprocess.run(["ffprobe", "-v", "error", "-show_entries",
                            "format=duration", "-of", "csv=p=0", p],
                           capture_output=True, text=True)
        return float(r.stdout.strip())
    dl, dr = dur(left_mp4), dur(right_mp4)
    d = max(dl, dr)
    # freeze-pad the shorter side (tpad) so both run the same length
    filt = (
        "[0:v]tpad=stop_mode=clone:stop_duration={:.3f},"
        "drawtext=fontfile={}:text='{}':fontsize=28:fontcolor=white:"
        "box=1:boxcolor=black@0.6:boxborderw=8:x=16:y=16[l];"
        "[1:v]tpad=stop_mode=clone:stop_duration={:.3f},"
        "drawtext=fontfile={}:text='{}':fontsize=28:fontcolor=white:"
        "box=1:boxcolor=black@0.6:boxborderw=8:x=w-text_w-16:y=16[r];"
        "[l][r]hstack,"
        "drawtext=fontfile={}:text='{}':fontsize=32:fontcolor=yellow:"
        "box=1:boxcolor=black@0.6:boxborderw=10:x=(w-text_w)/2:y=16"
    ).format(d - dl, FONT, left_label.replace("'", r"\'"),
             d - dr, FONT, right_label.replace("'", r"\'"),
             FONT, move_title.replace("'", r"\'"))
    run(["ffmpeg", "-y", "-v", "error", "-i", left_mp4, "-i", right_mp4,
         "-filter_complex", filt,
         "-c:v", "libx264", "-pix_fmt", "yuv420p", "-crf", "20",
         "-movflags", "+faststart", "-t", f"{d:.3f}", out_mp4])


def main():
    p = argparse.ArgumentParser()
    p.add_argument("--move", required=True)
    p.add_argument("--wrestler", default="")
    p.add_argument("--left", required=True)
    p.add_argument("--left-recv", default=None)
    p.add_argument("--right", default=None)
    p.add_argument("--right-recv", default=None)
    p.add_argument("--left-label", default="VPW2")
    p.add_argument("--right-label", default="KoC2")
    p.add_argument("--out", required=True)
    p.add_argument("--single", action="store_true")
    p.add_argument("--glb", default=GLB)
    p.add_argument("--fps", type=int, default=60)
    p.add_argument("--width", type=int, default=960)
    p.add_argument("--height", type=int, default=540)
    p.add_argument("--skip-render", action="store_true",
                   help="reuse existing frames in the /tmp frames dir")
    p.add_argument("--keep-frames", action="store_true",
                   help="keep /tmp frames after assembly (default: delete)")
    p.add_argument("--no-align", action="store_true",
                   help="skip impact alignment of P1/P2 (KoC2 pairs are "
                        "phase-locked by construction; aligning them on "
                        "impact MISALIGNS them — e.g. Tiger P1 impact f181 "
                        "vs P2 f49 would shift the receiver +132 frames)")
    p.add_argument("--recv-offset", type=float, default=0.65,
                   help="receiver offset in meters along facing (default "
                        "0.65: the lane convention, eye-validated on the "
                        "Germans; KoC2 mat moves need less — see "
                        "work/batch_koc2.sh)")
    p.add_argument("--recv-side", type=float, default=0.0,
                   help="receiver lateral offset in meters (+ = left)")
    p.add_argument("--frames-root", default="/tmp/sbs_frames",
                   help="where per-side frames live (default /tmp: quota)")
    p.add_argument("--renderer", default=None,
                   help="Blender driver script (default: render_clip_blender.py v1; "
                        "use work/render_clip_blender_v2.py for the IK/root-motion driver)")
    p.add_argument("--scale-spine", action="store_true",
                   help="pass --scale-spine to the driver (v2 only: scale spine "
                        "bones to clip segment lengths)")
    p.add_argument("--resume", action="store_true",
                   help="pass --resume to the driver (v2 only: skip frames "
                        "already rendered on disk)")
    args = p.parse_args()

    base = args.out
    tag = os.path.basename(base.rstrip("/"))
    frames_root = os.path.join(args.frames_root, tag)
    left_dir = os.path.join(frames_root, "left")
    title = f"{args.wrestler} - {args.move}".strip(" -")

    left_recv = args.left_recv
    if left_recv and not args.skip_render and not args.no_align:
        left_recv = align_pair(args.left, left_recv, tag + "_left", args.fps)
    right_recv = args.right_recv
    if right_recv and args.right and not args.skip_render and not args.no_align:
        right_recv = align_pair(args.right, right_recv, tag + "_right", args.fps)
    # side-by-side: align the right side's impact to the left side's
    right_clip = args.right
    if right_clip and not args.single and not args.skip_render \
            and not args.no_align:
        with open(args.left) as f:
            li = impact_frame(json.load(f))
        with open(right_clip) as f:
            rclip = json.load(f)
        ri = impact_frame(rclip)
        if abs(li - ri) > 1:
            out = f"/tmp/sbs_frames/{tag}_right_shifted.json"
            os.makedirs(os.path.dirname(out), exist_ok=True)
            with open(out, "w") as f:
                json.dump(shift_clip(rclip, li - ri, args.fps), f)
            right_clip = out
            print(f"align sides: shifted right clip by {li - ri:+d} frames "
                  f"(left impact {li}, right was {ri})")
            if right_recv:
                with open(right_recv) as f:
                    rr = json.load(f)
                out2 = f"/tmp/sbs_frames/{tag}_right_recv_shifted.json"
                with open(out2, "w") as f:
                    json.dump(shift_clip(rr, li - ri, args.fps), f)
                right_recv = out2

    if not args.skip_render:
        render_side(args.glb, args.left, left_recv, left_dir,
                    args.fps, args.width, args.height,
                    args.recv_offset, args.recv_side,
                    renderer=args.renderer, scale_spine=args.scale_spine,
                    resume=args.resume)
    left_mp4 = os.path.join(frames_root, "left.mp4")
    frames_to_mp4(left_dir, left_mp4, args.fps)

    if args.single or not args.right:
        # single side: label + mp4/gif
        run(["ffmpeg", "-y", "-v", "error", "-i", left_mp4,
             "-vf", f"drawtext=fontfile={FONT}:text='{title}':fontsize=30:"
                    "fontcolor=yellow:box=1:boxcolor=black@0.6:boxborderw=10:"
                    "x=(w-text_w)/2:y=16",
             "-c:v", "libx264", "-pix_fmt", "yuv420p", "-crf", "20",
             "-movflags", "+faststart", base + ".mp4"])
    else:
        right_dir = os.path.join(frames_root, "right")
        if not args.skip_render:
            render_side(args.glb, right_clip, right_recv, right_dir,
                        args.fps, args.width, args.height,
                        args.recv_offset, args.recv_side,
                        renderer=args.renderer, scale_spine=args.scale_spine,
                        resume=args.resume)
        right_mp4 = os.path.join(frames_root, "right.mp4")
        frames_to_mp4(right_dir, right_mp4, args.fps)
        side_by_side(left_mp4, right_mp4, base + ".mp4",
                     f"{args.left_label} - {args.move}",
                     f"{args.right_label} - {args.move}",
                     title, args.fps)
    mp4_to_gif(base + ".mp4", base + ".gif")
    if not args.keep_frames:
        shutil.rmtree(frames_root, ignore_errors=True)
    print(f"DONE {base}.mp4 + {base}.gif")


if __name__ == "__main__":
    main()
