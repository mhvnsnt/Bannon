import json, subprocess, sys, os
recs = [json.loads(l) for l in open("results.jsonl") if l.strip()]
done = [r for r in recs if r.get("status") == "DONE"]
seen = set()
if os.path.exists("crosscheck.jsonl"):
    for l in open("crosscheck.jsonl"):
        try: seen.add(json.loads(l)["name"])
        except Exception: pass
out = open("crosscheck.jsonl", "a")
for r in done:
    if r["name"] in seen:
        continue
    subprocess.run(["/home/hatch/workspace/bannon-merge-coordinator/gh.sh", "api", "-H",
                    "Accept: application/vnd.github.raw",
                    f"repos/mhvnsnt/Bannon/contents/{r['shipped']}?ref=main"],
                   stdout=open("/tmp/xcheck_orig.glb", "wb"), check=True)
    h = subprocess.run(["git", "hash-object", "/tmp/xcheck_orig.glb"], capture_output=True, text=True).stdout.strip()
    assert h == r["sha_before"], f"SHA mismatch on {r['name']}"
    p = subprocess.run([sys.executable, "crosscheck_riga.py", "/tmp/xcheck_orig.glb", r["staged"]],
                       capture_output=True, text=True)
    verdict = "PASS" if "VERDICT: PASS" in p.stdout else "FAIL"
    out.write(json.dumps({"name": r["name"], "shipped": r["shipped"],
                          "verdict": verdict, "log": p.stdout}) + "\n")
    out.flush()
    print(f"{r['name']}: {verdict}", flush=True)
    os.remove("/tmp/xcheck_orig.glb")
print("CROSSCHECK DONE")
