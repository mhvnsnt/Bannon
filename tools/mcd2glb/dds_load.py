"""DDS -> PIL Image with an FFmpeg fallback for BC7.

Pillow's DDS plugin only handles DXT1/3/5 (BC1/2/3). 2K26 mods (Jeb's
Scott Hall '98 pack) ship BC7 (DXGI formats 72/98) textures, which Pillow
rejects with "Unimplemented DXGI format 72" — that failure blocked all 7
Scott Hall attires in wave 2 (114 of 163 textures are BC7, including
body_color + head_color in every set).

FFmpeg's native DDS decoder handles BC7 correctly (verified 2026-11-21:
head_color.dds decodes to a correct 2048x2048 face texture — natural skin
tones, dark slicked hair, grey-streaked beard, no channel swap, no
garbling). This module tries Pillow first (fast path for DXT), then falls
back to FFmpeg, disk-cached by content hash so identical files (the 6
byte-identical Scott Hall BaseModel texture sets) decode once.

This is a permanent pipeline fix (Mars's rule): the canonical copy lives
in tools/mcd2glb/dds_load.py in the Bannon repo, used by texture_glbs.py
and verify_gate.py.
"""
import hashlib
import os
import subprocess

from PIL import Image

_cache_dir = None


def _cache():
    global _cache_dir
    if _cache_dir is None:
        _cache_dir = os.path.join(
            os.path.dirname(os.path.abspath(__file__)), "texcache")
        os.makedirs(_cache_dir, exist_ok=True)
    return _cache_dir


def load_dds_image(path):
    """Return a PIL Image for a DDS file (any format Pillow or FFmpeg
    handles). Raises RuntimeError if neither can decode it."""
    try:
        im = Image.open(path)
        im.load()
        return im
    except Exception:
        pass
    # FFmpeg fallback (BC7 etc.) — disk-cached by content hash.
    with open(path, "rb") as f:
        h = hashlib.sha256(f.read()).hexdigest()[:16]
    out = os.path.join(_cache(), f"{h}.png")
    if not os.path.exists(out):
        r = subprocess.run(
            ["ffmpeg", "-hide_banner", "-loglevel", "error", "-y",
             "-i", path, "-frames:v", "1", "-update", "1", out],
            capture_output=True, text=True)
        if r.returncode != 0 or not os.path.exists(out):
            raise RuntimeError(
                f"ffmpeg DDS decode failed for {path}: {r.stderr[-300:]}")
    im = Image.open(out)
    im.load()
    return im
