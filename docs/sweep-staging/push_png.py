import base64, hashlib, json, subprocess, sys
local, repo_path, branch, message = sys.argv[1], sys.argv[2], sys.argv[3], sys.argv[4]
raw = open(local, "rb").read()
b64 = base64.b64encode(raw).decode()
print("local:", local, len(raw), "bytes, sha256:", hashlib.sha256(raw).hexdigest())
args = {"owner":"mhvnsnt","repo":"western-heart","path":repo_path,"branch":branch,"message":message,"content":b64}
r = subprocess.run(["/opt/hatch/bin/github","call-tool","--name","create_or_update_file","--arguments-json",json.dumps(args)], capture_output=True, text=True)
print("exit:", r.returncode)
print(r.stdout[:3000])
print(r.stderr[:1000])
