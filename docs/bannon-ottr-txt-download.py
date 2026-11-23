#!/usr/bin/env python3
"""Download OTTR .txt files from mhvnsnt/Bannon (main) via the GitHub MCP CLI.
Writes each file's text to ~/workspace/bannon-ottr-txt/ and prints a summary only.
Usage: download_txt.py <batch>   (batch 1 or 2)
"""
import json, subprocess, sys, hashlib, os

OUT = os.path.expanduser("~/workspace/bannon-ottr-txt")
os.makedirs(OUT, exist_ok=True)

FILES = {
 1: [
  "(no preface) Off The Top Rope_ Life In Limbo Book 1 (book only no preface).txt",
  "Off The Top Rope_ Life In Limbo Book 1.txt",
  "Off The Top Rope_ Life In Limbo Book 1 (1).txt",
  "Off The Top Rope Book 2_ The Structural Collapse & The Tower of Babel .txt",
  "Off The Top Rope Book 3_ The War of Warped Corruption.txt",
  "Off the top rope_ book 3 final chapters.txt",
  "Off The Top Rope cast and characters .txt",
  "off the top rope book 1 2 and 3 world builder.txt",
 ],
 2: [
  "Off The Top Rope Book 4_ Core Unlocked.txt",
  "Off The Top Rope Book 4_ Core Unlocked (1).txt",
  "Off The Top Rope Book 4_ Core Unlocked pt 2.txt",
  "Off The Top Rope Book 5_ Level 99.txt",
  "Off The Top Rope Book 5_ Level 99 (1).txt",
  "Off The Top Rope Book 5_ Level 99 Pt. 2.txt",
  "Off The Top Rope Book 6_ Kayfabe Is Real _ Hollywood, Heaven, and Hell.txt",
  "Off The Top Rope Book 6_ Kayfabe Is Real _ Hollywood, Heaven, and Hell pt 2.txt",
  "Off The Top Rope Book 7_ The God Within (Act 3.5 & New Game Plus).txt",
  "Book help idea Off the top rope improvements tips and honest feedback from claude.txt",
 ],
}

def slug(name):
    s = name.replace(".txt", "")
    s = "".join(c if c.isalnum() or c in " -_" else "_" for c in s)
    return s.strip().replace(" ", "_") + ".txt"

batch = int(sys.argv[1])
for name in FILES[batch]:
    args = {"owner": "mhvnsnt", "repo": "Bannon", "path": name, "ref": "main"}
    p = subprocess.run(["/opt/hatch/bin/github", "call-read-tool", "--name",
                        "get_file_contents", "--arguments-json", json.dumps(args)],
                       capture_output=True, text=True, timeout=120)
    try:
        d = json.loads(p.stdout)
        content = d["result"]["content"]
        text = None
        for c in content:
            if isinstance(c, dict) and "resource" in c and "text" in c["resource"]:
                text = c["resource"]["text"]
            elif isinstance(c, dict) and c.get("type") == "text" and c.get("text", "").startswith("#"):
                text = c["text"]
        if text is None:
            print(f"FAIL {name}: no text in response; stdout[:300]={p.stdout[:300]!r} stderr={p.stderr[:200]!r}")
            continue
    except Exception as e:
        print(f"FAIL {name}: parse error {e}; stdout[:300]={p.stdout[:300]!r}")
        continue
    dest = os.path.join(OUT, slug(name))
    with open(dest, "w", encoding="utf-8") as f:
        f.write(text)
    lines = text.count("\n") + (1 if text and not text.endswith("\n") else 0)
    print(f"OK {len(text.encode('utf-8')):>7}B {lines:>6} lines sha256={hashlib.sha256(text.encode('utf-8')).hexdigest()[:12]}  {dest}")
