#!/usr/bin/env python3
"""Probe fivefury's .ydd/.ytd structure for the GTA peds.

Run AFTER `pip install fivefury` is approved and installed:
  cd ~/workspace/bannon-gta-convert && ./venv/bin/python probe_ydd.py

Uses only the documented fivefury API (read_ydd, iter_drawables) plus
runtime introspection (dir/vars) to DISCOVER the geometry / skeleton /
skinning attribute names. Writes probe_report.json — the real converter
(convert_ydd_glb.py) is written from that report, not from guesses.

Every section is wrapped in try/except so one failure does not kill the
whole probe. UNTESTED as of 2026-11-21: fivefury is not installed yet
(the pip install needs Mars's approval — see RESUME_STATUS.md).
"""
import json
import sys
from pathlib import Path

WORKDIR = Path(__file__).resolve().parent
KANYE_YDD = WORKDIR / "extracted/kanye/KanyeWest.ydd"
KANYE_YTD = WORKDIR / "extracted/kanye/KanyeWest.ytd"
JAYZ_HEAD = WORKDIR / "extracted/jayz/Jay Z 1.1/head_000_r.ydd"


def safe_len(v):
    try:
        return len(v)
    except Exception:
        return None


def describe(obj, max_depth=2, depth=0):
    """Small, safe structural summary: type, public attrs, lengths.
    Never reprs big arrays — records shape/len only."""
    if obj is None:
        return None
    out = {"type": type(obj).__name__}
    ln = safe_len(obj)
    if ln is not None:
        out["len"] = ln
    shape = getattr(obj, "shape", None)
    if shape is not None:
        out["shape"] = [int(x) for x in shape]
    dtype = getattr(obj, "dtype", None)
    if dtype is not None:
        out["dtype"] = str(dtype)
    if depth >= max_depth:
        return out
    attrs = [a for a in dir(obj) if not a.startswith("_")]
    out["attrs"] = attrs
    # One level of scalar-ish values for the most useful attrs.
    vals = {}
    for a in attrs:
        try:
            v = getattr(obj, a)
        except Exception as e:  # noqa: BLE001 - introspection must not die
            vals[a] = f"<error {e}>"
            continue
        if callable(v):
            continue
        if isinstance(v, (str, int, float, bool)):
            vals[a] = v
        elif hasattr(v, "shape"):
            vals[a] = {"shape": [int(x) for x in v.shape], "dtype": str(v.dtype)}
        elif isinstance(v, (list, tuple)):
            vals[a] = {"len": len(v),
                       "item_type": type(v[0]).__name__ if v else None}
        else:
            vals[a] = {"type": type(v).__name__, "len": safe_len(v)}
    out["values"] = vals
    return out


def probe_ydd(path):
    from fivefury import read_ydd

    report = {"path": str(path)}
    ydd = read_ydd(str(path))
    report["ydd_attrs"] = [a for a in dir(ydd) if not a.startswith("_")]
    report["drawables"] = []
    for entry in ydd.iter_drawables():
        d = entry.drawable
        item = {
            "name": entry.name,
            "model_count": getattr(d, "model_count", None),
            "material_count": safe_len(getattr(d, "materials", None)),
            "drawable": describe(d, max_depth=1),
        }
        # Models / LODs: discover the container attribute names at runtime.
        for cand in ("models", "lod_models", "render_models", "geometries",
                     "meshes", "lods"):
            if hasattr(d, cand):
                item[f"has_{cand}"] = safe_len(getattr(d, cand))
        for cand in ("skeleton", "bones", "skin", "skinning"):
            if hasattr(d, cand):
                item[f"has_{cand}"] = True
                item[cand] = describe(getattr(d, cand), max_depth=1)
        report["drawables"].append(item)
    return report


def probe_ytd(path):
    """List textures in the .ytd. Tries read_ytd first, then GameFileCache."""
    report = {"path": str(path)}
    try:
        from fivefury import read_ytd

        ytd = read_ytd(str(path))
        report["via"] = "read_ytd"
        report["ytd"] = describe(ytd, max_depth=1)
        for cand in ("textures", "entries", "items", "dictionary"):
            if hasattr(ytd, cand):
                v = getattr(ytd, cand)
                report[f"has_{cand}"] = safe_len(v)
                if isinstance(v, dict):
                    report["texture_names"] = sorted(v.keys())[:50]
                elif isinstance(v, (list, tuple)) and v:
                    report["texture_names"] = [
                        getattr(t, "name", type(t).__name__) for t in v[:50]]
        return report
    except Exception as e:  # noqa: BLE001 - fall through to the cache route
        report["read_ytd_error"] = f"{type(e).__name__}: {e}"
    try:
        from fivefury import GameFileCache

        cache = GameFileCache([str(path.parent)])
        cache.scan_game(use_index_cache=False)
        names = list(cache.list_asset_textures(path.stem))
        report["via"] = "GameFileCache"
        report["texture_names"] = [str(n) for n in names]
    except Exception as e:  # noqa: BLE001 - report, don't die
        report["cache_error"] = f"{type(e).__name__}: {e}"
    return report


def main():
    report = {"fivefury": None, "ydd": {}, "ytd": {}}
    try:
        import fivefury

        report["fivefury"] = getattr(fivefury, "__version__", "installed")
    except Exception as e:  # noqa: BLE001
        report["fivefury"] = f"IMPORT FAILED: {type(e).__name__}: {e}"
        print(json.dumps(report, indent=2))
        return 1
    for label, path in (("kanye", KANYE_YDD), ("jayz_head", JAYZ_HEAD)):
        try:
            report["ydd"][label] = probe_ydd(path)
        except Exception as e:  # noqa: BLE001
            report["ydd"][label] = {"error": f"{type(e).__name__}: {e}"}
    try:
        report["ytd"]["kanye"] = probe_ytd(KANYE_YTD)
    except Exception as e:  # noqa: BLE001
        report["ytd"]["kanye"] = {"error": f"{type(e).__name__}: {e}"}
    out = WORKDIR / "probe_report.json"
    out.write_text(json.dumps(report, indent=2, default=str))
    print(f"wrote {out}")
    print(json.dumps(report, indent=2, default=str)[:6000])
    return 0


if __name__ == "__main__":
    sys.exit(main())
