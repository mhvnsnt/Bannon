import json, subprocess, sys

def api(path):
    r = subprocess.run(["gh","api",path], capture_output=True, text=True)
    if r.returncode != 0:
        print("API FAIL", path, r.stdout[:300], r.stderr[:300]); sys.exit(1)
    return json.loads(r.stdout)

REPO="repos/mhvnsnt/Bannon"
pr = api(f"{REPO}/pulls/393/files?per_page=100")
paths = [f["filename"] for f in pr]
print("PR files:", len(paths))
# tree of PR head commit
head_tree = api(f"{REPO}/git/trees/6e520a1c23ba8138d171f8e7cc532b5f97a90c70?recursive=1")["tree"]
head_map = {t["path"]: t["sha"] for t in head_tree if t["type"]=="blob"}
# tree of merge commit
merge_tree = api(f"{REPO}/git/trees/63e7c58b7e191acbade35ca8895aa5d212661b2f?recursive=1")["tree"]
merge_map = {t["path"]: t["sha"] for t in merge_tree if t["type"]=="blob"}
# tree of current web-upgrade head
cur = api(f"{REPO}/commits/muse/web-upgrade")["sha"]
print("current head:", cur)
cur_tree = api(f"{REPO}/git/trees/{cur}?recursive=1")["tree"]
cur_map = {t["path"]: t["sha"] for t in cur_tree if t["type"]=="blob"}
ok_m = ok_c = 0
for p in paths:
    hs = head_map.get(p); ms = merge_map.get(p); cs = cur_map.get(p)
    m_ok = hs is not None and hs == ms
    c_ok = hs is not None and hs == cs
    ok_m += m_ok; ok_c += c_ok
    print(("OK " if m_ok else "MISS-MERGE "), ("OK " if c_ok else "MOVED     "), p, (hs or "?")[:12])
print(f"merge-commit match: {ok_m}/{len(paths)}; current-head match: {ok_c}/{len(paths)}")
