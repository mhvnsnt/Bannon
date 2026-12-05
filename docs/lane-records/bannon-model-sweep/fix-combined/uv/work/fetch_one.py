import json, subprocess, sys, os
GH = os.path.expanduser("~/workspace/bannon-merge-coordinator/gh.sh")
REPO = "mhvnsnt/Bannon"
shipped, dst = sys.argv[1], sys.argv[2]
cmd = [GH, "api", "-H", "Accept: application/vnd.github.raw",
       f"repos/{REPO}/contents/{shipped}?ref=main"]
with open(dst, "wb") as f:
    p = subprocess.run(cmd, stdout=f, stderr=subprocess.PIPE, timeout=600)
print("rc", p.returncode, p.stderr.decode()[:200])
print("size", os.path.getsize(dst))
print(subprocess.run(["git", "hash-object", dst], capture_output=True, text=True).stdout.strip())
