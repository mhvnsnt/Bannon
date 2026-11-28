#!/usr/bin/env python3
"""Decode bf03 remainder .jsfb files with the repo's jsfb_dump.py (lane (f)'s
decoder, PR #325 — same tool lane (k) used for bf01's 13 create-moveset files).

Runs ON the VM. Reads sel-bf03-jsfb.json (CAK-relative paths), decodes each
file under SRC into OUT mirroring the relative path + '.dump.json', and writes
a manifest (raw bytes, decoded bytes, records, file_id, error) for the landing.

v3 (lane k5, 2026-11-23): EVERY file decodes in a WORKER SUBPROCESS with a
2 GB RLIMIT_AS cap. Why: the v1/v2 in-process decoder was OOM-killed 3x —
dmesg proved it (anon-rss 8.2 GB, then 9.2 GB) — because jsfb_dump builds
the whole dump dict in RAM before writing, and single monster files
(MyF_FW_Stage: 25 MB raw -> 1.69 GB JSON) balloon past 8 GB. The cap makes
a monster kill only its own worker (recorded as an error + survey), never
the run. The parent process never touches file content, so its RSS stays
flat. Per-file timeout 300 s.

Per-file dump cap (--max-decoded-mb, default 25): decoded JSONs over the cap
are NOT written (the write aborts mid-stream and the partial file is
deleted); the file is marked over_cap in the manifest with a survey_file()
structural summary instead. Rationale (k5 sample, 2026-11-22): the 2,796
files project to ~8.17 GB decoded (9.77x) — more than the free disk — and
the blob API caps pieces at 25 MB, so over-cap dumps can't land anyway.

Resume: manifest.json flushes every 10 files. Error/over_cap records are
final (no dump file needed to skip them on resume); success records require
their dump file to exist.

Modes:
  --sample N     decode a stratified sample only (largest/median/smallest),
                 print raw->decoded expansion + projection.
  (default)      full decode, resumable, logs every 100 files, aborts if
                 free disk drops below 1 GB.
  --worker REL   (internal) decode ONE file in a capped child; prints one
                 JSON record line to stdout. Not for direct use.

Usage (on VM):
  python3 decode-bf03-jsfb.py --sample 40
  python3 decode-bf03-jsfb.py
"""
import argparse, json, os, shutil, subprocess, sys, time

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

SEL = "/data/2k/extracted/sel-bf03-jsfb.json"
SRC = "/data/2k/extracted/2k26-subsets/bakedfile03"
OUT = "/data/2k/extracted/2k26-subsets/bakedfile03-jsfb-decoded"
MANIFEST = os.path.join(OUT, "manifest.json")

WORKER_MEM_BYTES = 2_000_000_000   # RLIMIT_AS per worker child
WORKER_TIMEOUT_S = 300


class _OverCap(Exception):
    pass


def free_bytes(path):
    return shutil.disk_usage(path).free


def load_selection(sel_path):
    with open(sel_path) as f:
        return json.load(f)["files"]


# ---------------------------------------------------------------- worker
def worker_main(rel, src_dir, out_dir, max_decoded_bytes):
    """Decode ONE file. Runs in a child with RLIMIT_AS set. Prints exactly
    one JSON record line to stdout; exit 0 even on decode failure (the
    failure is IN the record). A MemoryError anywhere is caught and
    recorded — the child dies only if the rlimit kills it outright."""
    import resource
    resource.setrlimit(resource.RLIMIT_AS,
                       (WORKER_MEM_BYTES, WORKER_MEM_BYTES))
    import jsfb_dump  # noqa: E402  (import AFTER the rlimit is set)

    src = os.path.join(src_dir, rel)
    outp = os.path.join(out_dir, rel + ".dump.json")
    os.makedirs(os.path.dirname(outp), exist_ok=True)
    rec = {"rel": rel, "over_cap": False, "error": None,
           "decoded_bytes": 0}
    try:
        raw = os.path.getsize(src)
        rec["raw_bytes"] = raw
    except OSError as e:
        rec["error"] = f"missing source: {e}"
        print(json.dumps(rec), flush=True)
        return
    try:
        dump = jsfb_dump.dump_file(src)
    except Exception as e:  # noqa: BLE001  (incl. MemoryError from the cap)
        rec["error"] = f"{type(e).__name__}: {e}"
        try:
            rec["survey"] = jsfb_dump.survey_file(src)
        except Exception as e2:  # noqa: BLE001
            rec["survey_error"] = f"{type(e2).__name__}: {e2}"
        print(json.dumps(rec), flush=True)
        return
    rec["records"] = dump.get("count")
    rec["file_id"] = dump.get("file_id")

    class CapWriter:
        def __init__(self, fh, cap):
            self.fh, self.cap, self.n = fh, cap, 0

        def write(self, s):
            self.n += len(s)
            if self.n > self.cap:
                raise _OverCap()
            return self.fh.write(s)

    try:
        with open(outp, "w") as f:
            json.dump(dump, CapWriter(f, max_decoded_bytes), indent=1)
        rec["decoded_bytes"] = os.path.getsize(outp)
    except _OverCap:
        try:
            os.remove(outp)
        except OSError:
            pass
        rec["over_cap"] = True
        try:
            rec["survey"] = jsfb_dump.survey_file(src)
        except Exception as e2:  # noqa: BLE001
            rec["survey_error"] = f"{type(e2).__name__}: {e2}"
    except Exception as e:  # noqa: BLE001  (e.g. MemoryError during write)
        try:
            os.remove(outp)
        except OSError:
            pass
        rec["error"] = f"{type(e).__name__}: {e}"
        try:
            rec["survey"] = jsfb_dump.survey_file(src)
        except Exception as e2:  # noqa: BLE001
            rec["survey_error"] = f"{type(e2).__name__}: {e2}"
    print(json.dumps(rec), flush=True)


# ---------------------------------------------------------------- parent
def decode_one(rel, src_dir, out_dir, max_decoded_bytes):
    """Spawn a capped worker for one file; return its record dict."""
    cmd = [sys.executable, os.path.abspath(__file__), "--worker", rel,
           "--src", src_dir, "--out", out_dir,
           "--max-decoded-mb", str(max_decoded_bytes / 1_000_000)]
    try:
        p = subprocess.run(cmd, capture_output=True, text=True,
                           timeout=WORKER_TIMEOUT_S)
    except subprocess.TimeoutExpired:
        return {"rel": rel, "error": f"worker timeout after {WORKER_TIMEOUT_S}s",
                "over_cap": False, "decoded_bytes": 0,
                "raw_bytes": os.path.getsize(os.path.join(src_dir, rel))}
    if p.returncode != 0:
        # Worker died without a record (rlimit SIGKILL, segfault, ...).
        # Treat as a memory-cap failure; do NOT retry in-process.
        err = (p.stderr or "").strip().splitlines()
        return {"rel": rel,
                "error": f"worker died rc={p.returncode}: "
                         f"{err[-1] if err else 'no stderr'}",
                "over_cap": False, "decoded_bytes": 0,
                "raw_bytes": os.path.getsize(os.path.join(src_dir, rel))}
    try:
        return json.loads(p.stdout.strip().splitlines()[-1])
    except (ValueError, IndexError):
        return {"rel": rel, "error": "worker produced no JSON record",
                "over_cap": False, "decoded_bytes": 0,
                "raw_bytes": os.path.getsize(os.path.join(src_dir, rel))}


def main():
    global SEL, SRC, OUT, MANIFEST
    ap = argparse.ArgumentParser()
    ap.add_argument("--sample", type=int, default=0)
    ap.add_argument("--max-decoded-mb", type=float, default=25)
    ap.add_argument("--selection", default=SEL)
    ap.add_argument("--src", default=SRC)
    ap.add_argument("--out", default=OUT)
    ap.add_argument("--worker", default=None)
    args = ap.parse_args()

    if args.worker is not None:
        worker_main(args.worker, args.src, args.out,
                    int(args.max_decoded_mb * 1_000_000))
        return

    SEL, SRC, OUT = args.selection, args.src, args.out
    max_decoded_bytes = int(args.max_decoded_mb * 1_000_000)
    MANIFEST = os.path.join(OUT, "manifest.json")
    os.makedirs(OUT, exist_ok=True)

    rels = load_selection(SEL)
    print(f"selection: {len(rels)} files; src={SRC}; out={OUT}", flush=True)
    print(f"free disk: {free_bytes(OUT)/1e9:.2f} GB; "
          f"worker cap {WORKER_MEM_BYTES/1e9:.1f} GB / {WORKER_TIMEOUT_S}s",
          flush=True)

    if args.sample:
        sized = []
        for rel in rels:
            try:
                sized.append((os.path.getsize(os.path.join(SRC, rel)), rel))
            except OSError:
                pass
        sized.sort()
        n = min(args.sample, len(sized))
        n_small, n_mid = n // 4, n // 2
        n_large = n - n_small - n_mid
        mid0 = len(sized) // 2 - n_mid // 2
        picks = sized[:n_small] + sized[mid0:mid0 + n_mid]
        if n_large:
            picks += sized[-n_large:]
        raw_tot = dec_tot = 0
        over = errs = 0
        for _, rel in picks:
            m = decode_one(rel, SRC, OUT, max_decoded_bytes)
            raw_tot += m.get("raw_bytes", 0)
            dec_tot += m["decoded_bytes"]
            over += 1 if m.get("over_cap") else 0
            errs += 1 if m.get("error") else 0
            print(f"  {rel}: {m.get('raw_bytes')} -> {m['decoded_bytes']} "
                  f"(id={m.get('file_id')} records={m.get('records')} "
                  f"err={m.get('error')} over_cap={m.get('over_cap')})",
                  flush=True)
        ratio = dec_tot / raw_tot if raw_tot else 0
        total_raw = sum(s for s, _ in sized)
        print(f"SAMPLE: {len(picks)} files, raw {raw_tot} B -> decoded "
              f"{dec_tot} B (ratio {ratio:.2f}x; {over} over cap, {errs} "
              f"errors)", flush=True)
        print(f"PROJECTION (capped set only): all {len(sized)} files raw "
              f"{total_raw} B -> decoded ~{total_raw * ratio / 1e9:.2f} GB",
              flush=True)
        print(f"free disk now: {free_bytes(OUT)/1e9:.2f} GB", flush=True)
        return

    done = {}
    if os.path.exists(MANIFEST):
        try:
            done = {m["rel"]: m for m in json.load(open(MANIFEST))}
            print(f"resuming: {len(done)} already decoded", flush=True)
        except Exception:  # noqa: BLE001
            done = {}
    t0 = time.time()
    for i, rel in enumerate(rels):
        if rel in done:
            m0 = done[rel]
            # Error/over_cap records are final; success needs its dump file.
            if m0.get("error") or m0.get("over_cap") or os.path.exists(
                    os.path.join(OUT, rel + ".dump.json")):
                continue
        if free_bytes(OUT) < 1_000_000_000:
            print("ABORT: free disk < 1 GB — manifest saved, resume later",
                  flush=True)
            break
        m = decode_one(rel, SRC, OUT, max_decoded_bytes)
        done[rel] = m
        if (i + 1) % 100 == 0 or m.get("error") or m.get("over_cap"):
            el = time.time() - t0
            print(f"[{i+1}/{len(rels)}] {el:.0f}s {rel} "
                  f"({m.get('raw_bytes')}->{m['decoded_bytes']} "
                  f"err={m.get('error')} over_cap={m.get('over_cap')})",
                  flush=True)
        if (i + 1) % 10 == 0:
            json.dump(list(done.values()), open(MANIFEST, "w"), indent=1)
    json.dump(list(done.values()), open(MANIFEST, "w"), indent=1)
    errs = [m for m in done.values() if m.get("error")]
    over = [m for m in done.values() if m.get("over_cap")]
    raw_tot = sum(m.get("raw_bytes", 0) for m in done.values())
    dec_tot = sum(m["decoded_bytes"] for m in done.values())
    print(f"DONE: {len(done)}/{len(rels)} decoded, {len(errs)} errors, "
          f"{len(over)} over {args.max_decoded_mb} MB cap (survey only), "
          f"raw {raw_tot/1e9:.2f} GB -> decoded {dec_tot/1e9:.2f} GB "
          f"in {time.time()-t0:.0f}s; manifest {MANIFEST}", flush=True)


if __name__ == "__main__":
    main()
