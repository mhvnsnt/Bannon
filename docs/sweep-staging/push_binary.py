#!/usr/bin/env python3
"""Push one binary file via create_or_update_file with base64 content. Usage: push_binary.py <local> <repo_path> <message>"""
import sys, os, json, base64, subprocess
local, repo_path, message = sys.argv[1], sys.argv[2], sys.argv[3]
data = open(local, 'rb').read()
b64 = base64.b64encode(data).decode()
args = {"owner":"mhvnsnt","repo":"Bannon","branch":"muse/wrestling-arcade",
        "path": repo_path, "message": message, "content": b64}
out = subprocess.run(["/opt/hatch/bin/github","call-tool","--name","create_or_update_file",
                      "--arguments-json", json.dumps(args)], capture_output=True, text=True)
print(out.stdout[-2000:])
print(out.stderr[-500:], file=sys.stderr)
