import csv, json, subprocess, os
GH = os.path.expanduser("~/workspace/bannon-merge-coordinator/gh.sh")
REPO = "mhvnsnt/Bannon"
paths = []
with open("../../texture_uv.csv") as f:
    for row in csv.DictReader(f):
        paths.append(row["shipped"])
print(f"{len(paths)} paths")
# main head
r = subprocess.run([GH, "api", f"repos/{REPO}/branches/main", "--jq", ".commit.sha"],
                   capture_output=True, text=True, timeout=120)
print("main head:", r.stdout.strip(), r.stderr[:200])
out = open("targets.jsonl", "w")
for p in paths:
    r = subprocess.run([GH, "api", f"repos/{REPO}/contents/{p}?ref=main",
                        "--jq", "{sha: .sha, size: .size}"],
                       capture_output=True, text=True, timeout=120)
    if r.returncode != 0:
        print(f"FAIL {p}: {r.stderr[:300]}")
        continue
    d = json.loads(r.stdout)
    out.write(json.dumps({"shipped": p, "sha": d["sha"], "size": d["size"]}) + "\n")
    print(f"{p} {d['sha'][:8]} {d['size']/1048576:.2f} MB")
out.close()
