#!/usr/bin/env python3
"""run_chunk.py — render a slice of render_list.csv in small sub-batches.

Renders rows START..END (1-based data rows of render_list.csv) via
render_flagged.py, in sub-batches of N (default 5) so peak disk stays
low (fetch 5 -> render 5 -> delete GLBs, repeat). Resumable: slugs
whose two renders already exist are skipped by render_flagged.py.

Usage: run_chunk.py START END [--sub N] [--tag TAG]
Log: chunk_<tag>.log in the workdir.
"""
import argparse, csv, os, subprocess, sys, time

WD = os.path.dirname(os.path.abspath(__file__))


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("start", type=int)
    ap.add_argument("end", type=int)
    ap.add_argument("--sub", type=int, default=5)
    ap.add_argument("--tag", default=None)
    args = ap.parse_args()
    rows = list(csv.DictReader(open(os.path.join(WD, "render_list.csv"))))
    sel = rows[args.start - 1:args.end]
    tag = args.tag or f"{args.start}-{args.end}"
    logf = open(os.path.join(WD, f"chunk_{tag}.log"), "a")
    def log(*a):
        msg = " ".join(str(x) for x in a)
        print(msg, flush=True)
        logf.write(msg + "\n"); logf.flush()
    chunkdir = os.path.join(WD, "chunks")
    os.makedirs(chunkdir, exist_ok=True)
    renders = os.path.join(WD, "renders")
    todo = [r for r in sel
            if not (os.path.exists(os.path.join(renders, r["slug"] + "_idle_front.jpg"))
                    and os.path.exists(os.path.join(renders, r["slug"] + "_idle_threeq.jpg")))]
    log(f"CHUNK {tag}: rows {args.start}-{args.end}, {len(sel)} rows, {len(todo)} to render")
    t0 = time.time()
    for i in range(0, len(todo), args.sub):
        sub = todo[i:i + args.sub]
        csvp = os.path.join(chunkdir, f"chunk_{tag}_sub{i // args.sub + 1}.csv")
        with open(csvp, "w", newline="") as f:
            w = csv.DictWriter(f, fieldnames=["shipped", "slug", "reasons", "n_exposed"])
            w.writeheader()
            w.writerows(sub)
        log(f"--- sub-batch {i // args.sub + 1}: {[r['slug'] for r in sub]}")
        p = subprocess.run([sys.executable, os.path.join(WD, "render_flagged.py"), csvp],
                           cwd=WD, capture_output=True, text=True)
        log(p.stdout[-3000:])
        if p.stderr:
            log("STDERR:", p.stderr[-1500:])
        log(f"--- sub-batch exit {p.returncode}, elapsed {time.time() - t0:.0f}s")
    done = sum(1 for r in sel
               if os.path.exists(os.path.join(renders, r["slug"] + "_idle_front.jpg"))
               and os.path.exists(os.path.join(renders, r["slug"] + "_idle_threeq.jpg")))
    log(f"CHUNK {tag} DONE: {done}/{len(sel)} rows have both renders, "
        f"elapsed {time.time() - t0:.0f}s")


if __name__ == "__main__":
    main()
