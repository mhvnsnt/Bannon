#!/usr/bin/env python3
"""Name-independent GLB check vs main tree; writes glb_inrepo.tsv (path, size, sha, repo_path)."""
import hashlib, os
by_sha={}
with open("/home/hatch/workspace/bannon-disk-clear/repo_tree.tsv") as f:
    for line in f:
        sha,size,path=line.rstrip("\n").split("\t",2)
        by_sha.setdefault(sha,[]).append(path)
def git_blob_sha(p):
    size=os.path.getsize(p)
    h=hashlib.sha1(); h.update(f"blob {size}\0".encode())
    with open(p,"rb") as f:
        while True:
            c=f.read(1<<20)
            if not c: break
            h.update(c)
    return h.hexdigest()
DIRS=["bannon-working-game","bannon-jericho-eras","preview-clips","bannon-newer-models-landing","bannon-movement","bannon-model-gap","bannon-lod-animal","bannon-crowd-arena-program","bannon-era-fix"]
out=open("/home/hatch/workspace/bannon-disk-clear/glb_inrepo.tsv","w")
n=0; hit=0
for d in DIRS:
    for dirpath,_,fns in os.walk("/home/hatch/workspace/"+d):
        if "/.git/" in dirpath: continue
        for fn in fns:
            if not fn.endswith(".glb"): continue
            p=os.path.join(dirpath,fn)
            if os.path.islink(p): continue
            n+=1
            sha=git_blob_sha(p)
            r=by_sha.get(sha)
            if r:
                hit+=1
                out.write(f"{os.path.getsize(p)}\t{sha}\t{os.path.relpath(p,'/home/hatch/workspace')}\t{r[0]}\n")
    print(f"done {d}", flush=True)
out.close()
print(f"GLBs checked {n}, IN-REPO {hit}", flush=True)
