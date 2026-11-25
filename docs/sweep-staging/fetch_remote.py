import json, subprocess, sys
def fetch(path, ref, out):
    a = json.dumps({"owner":"mhvnsnt","repo":"western-heart","path":path,"ref":ref})
    r = subprocess.run(["/opt/hatch/bin/github","call-read-tool","--name","get_file_contents","--arguments-json",a], capture_output=True, text=True)
    d = json.loads(r.stdout)
    for it in d["result"]["content"]:
        if it.get("type")=="resource":
            open(out,"w").write(it["resource"]["text"])
            print("OK", path, len(it["resource"]["text"])); return
    print("FAIL", path, d["result"]["content"][0]["text"][:200])
fetch("teardown/toukon-retsuden/WORKLOG.md","refs/heads/muse/toukon-english","/home/hatch/workspace/.sweep-staging/compare/toukon-remote-WORKLOG.md")
fetch("teardown/king-of-colosseum-2/WORKLOG.md","refs/heads/muse/koc2","/home/hatch/workspace/.sweep-staging/compare/koc2-remote-WORKLOG.md")
fetch("teardown/virtual-pro-wrestling-2/english-complete/WORKLOG.md","refs/heads/muse/vpw2-english-complete","/home/hatch/workspace/.sweep-staging/compare/vpw2-remote-WORKLOG.md")
fetch("teardown/toukon-retsuden/tools/rebuild_dpac.py","refs/heads/muse/toukon-english","/home/hatch/workspace/.sweep-staging/compare/toukon-remote-rebuild_dpac.py")
