#!/usr/bin/env python3
"""Thin wrapper over /opt/hatch/bin/github call-read-tool.
Usage:
  ghread.py list <owner> <repo> <path> <ref>     -> prints name/type/size per entry
  ghread.py file <owner> <repo> <path> <ref> [out] -> prints file text (or saves to out)
  ghread.py raw  <tool> <json-args>               -> prints raw result JSON
"""
import json, subprocess, sys, base64

GH = "/opt/hatch/bin/github"

def call(tool, args):
    p = subprocess.run([GH, "call-read-tool", "--name", tool,
                        "--arguments-json", json.dumps(args)],
                       capture_output=True, text=True, timeout=300)
    if p.returncode != 0:
        print("CLI ERROR:", p.stderr[:2000], file=sys.stderr)
        sys.exit(2)
    d = json.loads(p.stdout)
    if not d.get("ok"):
        print("NOT OK:", json.dumps(d)[:2000], file=sys.stderr)
        sys.exit(3)
    return d["result"]

def content_text(result):
    parts = result.get("content", [])
    out = []
    for c in parts:
        if c.get("type") == "text":
            out.append(c.get("text", ""))
        elif "resource" in c and isinstance(c["resource"], dict):
            out.append(c["resource"].get("text", ""))
    return "\n".join(out)

def main():
    cmd = sys.argv[1]
    if cmd == "list":
        _, _, owner, repo, path, ref = sys.argv[:6]
        r = call("get_file_contents", {"owner": owner, "repo": repo, "path": path, "ref": ref})
        t = content_text(r)
        try:
            items = json.loads(t)
        except Exception:
            print("NOT A LISTING:", t[:500]); sys.exit(4)
        if isinstance(items, dict):
            items = [items]
        for it in items:
            print(f"{it.get('type'):4} {it.get('size',0):>10}  {it.get('path')}")
    elif cmd == "file":
        _, _, owner, repo, path, ref = sys.argv[:6]
        out = sys.argv[6] if len(sys.argv) > 6 else None
        r = call("get_file_contents", {"owner": owner, "repo": repo, "path": path, "ref": ref})
        # Text files come back as a resource part holding the raw file text.
        res = [c["resource"].get("text", "") for c in r.get("content", [])
               if "resource" in c and isinstance(c["resource"], dict)]
        if res:
            data = res[0]
        else:
            t = content_text(r)
            try:
                obj = json.loads(t)
            except Exception:
                print("NOT JSON:", t[:500]); sys.exit(4)
            if isinstance(obj, list):
                print("IS A DIRECTORY, not a file"); sys.exit(5)
            enc = obj.get("encoding")
            raw = obj.get("content", "")
            if enc == "base64":
                data = base64.b64decode(raw).decode("utf-8", "replace")
            else:
                data = raw
        if out:
            open(out, "w").write(data)
            print(f"saved {len(data)} chars to {out}")
        else:
            print(data)
    elif cmd == "raw":
        tool, args = sys.argv[2], json.loads(sys.argv[3])
        r = call(tool, args)
        print(content_text(r))
    else:
        print("unknown cmd", cmd); sys.exit(1)

if __name__ == "__main__":
    main()
