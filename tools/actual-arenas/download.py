import json, base64, subprocess, sys, os
OUT = os.path.expanduser("~/workspace/bannon-actual-arenas/glb")
def fetch(path, dest):
    if os.path.exists(dest) and os.path.getsize(dest) > 0:
        print("exists", dest, os.path.getsize(dest)); return True
    r = subprocess.run(["/opt/hatch/bin/github","call-read-tool","--name","get_file_contents",
        "--arguments-json", json.dumps({"owner":"mhvnsnt","repo":"Bannon","path":path})],
        capture_output=True, text=True, timeout=300)
    try:
        d = json.loads(r.stdout)
    except Exception as e:
        print("JSON FAIL", path, e, r.stdout[:500], r.stderr[:500]); return False
    try:
        blob = d["result"]["content"][1]["resource"]["blob"]
    except Exception as e:
        print("NO BLOB", path, str(d)[:600]); return False
    data = base64.b64decode(blob)
    open(dest,"wb").write(data)
    print("wrote", dest, len(data)); return True
def fetch_text(path, dest):
    r = subprocess.run(["/opt/hatch/bin/github","call-read-tool","--name","get_file_contents",
        "--arguments-json", json.dumps({"owner":"mhvnsnt","repo":"Bannon","path":path})],
        capture_output=True, text=True, timeout=300)
    d = json.loads(r.stdout)
    txt = d["result"]["content"][1]["resource"]["text"]
    open(dest,"w").write(txt); print("text", dest, len(txt))
if __name__ == "__main__":
    mode = sys.argv[1]
    if mode == "text":
        fetch_text(sys.argv[2], sys.argv[3])
    else:
        fetch(sys.argv[2], os.path.join(OUT, sys.argv[3]))
