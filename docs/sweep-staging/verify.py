#!/usr/bin/env python3
"""Verify pushed paths: list head, then compare remote blob SHA vs local git hash-object."""
import sys, json, subprocess, hashlib

def git_blob_sha(path):
    data = open(path,'rb').read()
    return hashlib.sha1(b"blob %d\x00" % len(data) + data).hexdigest()

def gh(tool, args):
    out = subprocess.run(["/opt/hatch/bin/github","call-read-tool","--name",tool,
        "--arguments-json",json.dumps(args)], capture_output=True, text=True)
    d = json.loads(out.stdout)
    return d

def head():
    d = gh("list_commits", {"owner":"mhvnsnt","repo":"Bannon","sha":"muse/wrestling-arcade","perPage":1})
    c = json.loads(d["result"]["content"][0]["text"])[0]
    return c["sha"], c["commit"]["message"]

def check_dir(repo_dir, local_dir, files):
    """files: list of (repo_rel, local_path). Returns list of (path, ok, remote_sha, local_sha)."""
    d = gh("get_file_contents", {"owner":"mhvnsnt","repo":"Bannon","path":repo_dir,"ref":"muse/wrestling-arcade"})
    txt = d["result"]["content"][0]["text"]
    try:
        entries = json.loads(txt)
    except Exception:
        return [("DIR LIST FAILED: "+txt[:200], False, "", "")]
    by_name = {e["name"]: e for e in entries if e.get("type")=="file"}
    res=[]
    for rel, local in files:
        name = rel.split("/")[-1]
        e = by_name.get(name)
        if not e: res.append((rel, False, "MISSING", "")); continue
        ls = git_blob_sha(local)
        res.append((rel, e["sha"]==ls, e["sha"], ls))
    return res

if __name__ == "__main__":
    print("HEAD:", head())
