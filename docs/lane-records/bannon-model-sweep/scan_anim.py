#!/usr/bin/env python3
"""scan_anim.py — check shipped GLBs for stray embedded animation clips.

Downloads each target via the GitHub contents API (raw Accept), parses
only the GLB JSON chunk, records any `animations` array (names + channel
counts), then DELETES the local copy. Resume-safe: skips files already
in results JSONL. Main head pinned at invocation; pass --ref to override.

Usage: scan_anim.py [--ref SHA] [--targets CSV] [--out JSONL]
"""
import argparse, csv, json, os, struct, subprocess, sys, time

GH = os.path.expanduser("~/workspace/bannon-merge-coordinator/gh.sh")
HERE = os.path.dirname(os.path.abspath(__file__))

def fetch(path, ref, tmp):
    """Contents API, raw Accept. Retries 3x — large blobs sometimes get
    an HTTP/2 stream CANCEL from the peer (transient)."""
    url = f"repos/mhvnsnt/Bannon/contents/{path}?ref={ref}"
    last_err = ""
    for attempt in range(3):
        with open(tmp, "wb") as f:
            r = subprocess.run([GH, "api", url, "-H",
                                "Accept: application/vnd.github.raw"],
                               stdout=f, stderr=subprocess.PIPE, timeout=180)
        if r.returncode == 0:
            return
        last_err = r.stderr.decode()[:300]
        time.sleep(5 * (attempt + 1))
    raise RuntimeError(last_err)

def parse_anim(tmp):
    with open(tmp, "rb") as f:
        hdr = f.read(20)
        if len(hdr) < 20:
            return {"error": "short file"}
        magic, ver, total = struct.unpack_from("<III", hdr, 0)
        jlen, jtype = struct.unpack_from("<II", hdr, 12)
        if magic != 0x46546C67 or jtype != 0x4E4F534A:
            return {"error": f"bad glb magic={magic:#x} jtype={jtype:#x}"}
        f.seek(20)
        js = json.loads(f.read(jlen))
    anims = js.get("animations", [])
    return {
        "has_animations": len(anims) > 0,
        "n_anims": len(anims),
        "anim_names": [a.get("name") for a in anims],
        "anim_channels": [len(a.get("channels", [])) for a in anims],
        "json_len": jlen,
        "file_bytes": total,
    }

def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--ref", default="9ecf777b3d55d3487a2dfa240abec94ee52f7c45")
    ap.add_argument("--targets", default=os.path.join(HERE, "scan-anim-targets.csv"))
    ap.add_argument("--out", default=os.path.join(HERE, "scan-anim-results.jsonl"))
    args = ap.parse_args()
    done = set()
    if os.path.exists(args.out):
        with open(args.out) as f:
            for line in f:
                try:
                    done.add(json.loads(line)["shipped"])
                except Exception:
                    pass
    targets = list(csv.DictReader(open(args.targets)))
    print(f"{len(targets)} targets, {len(done)} already done, ref {args.ref[:12]}", flush=True)
    tmp = os.path.join(HERE, ".scan_anim_tmp.glb")
    n_carrier = 0
    with open(args.out, "a") as out:
        for i, t in enumerate(targets):
            p = t["shipped"]
            if p in done:
                continue
            rec = {"shipped": p, "group": t["group"]}
            try:
                fetch(p, args.ref, tmp)
                rec.update(parse_anim(tmp))
            except Exception as e:
                rec["error"] = str(e)[:300]
            finally:
                if os.path.exists(tmp):
                    os.remove(tmp)
            out.write(json.dumps(rec) + "\n")
            out.flush()
            if rec.get("has_animations"):
                n_carrier += 1
                print(f"[{i+1}/{len(targets)}] CARRIER {p}: {rec.get('anim_names')}", flush=True)
            elif i % 10 == 0:
                print(f"[{i+1}/{len(targets)}] {p} clean", flush=True)
            time.sleep(0.2)
    print(f"DONE. carriers in this run: {n_carrier}", flush=True)

if __name__ == "__main__":
    main()
