import subprocess, json, os, sys
BASE=os.path.expanduser("~/workspace/bannon-actual-arenas/glb")
OUT=os.path.expanduser("~/workspace/bannon-actual-arenas/remote-urls.json")
urls={}
if os.path.exists(OUT): urls=json.load(open(OUT))
for f in sorted(os.listdir(BASE)):
    if not f.endswith(".glb"): continue
    if f in urls: print("have", f); continue
    r=subprocess.run(["/opt/hatch/bin/remote-storage","upload-file","--path",os.path.join(BASE,f)],capture_output=True,text=True,timeout=600)
    try:
        d=json.loads(r.stdout)
        if d.get("ok"): urls[f]=d; print("OK",f,d["url"],"expires",d["expires_at"])
        else: print("FAIL",f,r.stdout[:200],r.stderr[:200])
    except Exception as e:
        print("ERR",f,e,r.stdout[:200])
    json.dump(urls,open(OUT,"w"),indent=1)
print("done", len(urls))
