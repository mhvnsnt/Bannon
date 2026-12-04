#!/usr/bin/env python3
"""Google Drive file downloader with virus-scan confirm handling.
Usage: drive_dl.py <file_id> <out_path>
"""
import re, subprocess, sys

UA = "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0 Safari/537.36"

def curl(args):
    subprocess.run(["curl", "-sL", "-A", UA] + args, check=True)

def main():
    fid, out = sys.argv[1], sys.argv[2]
    jar = out + ".cookies"
    curl(["-c", jar, f"https://drive.google.com/uc?export=download&id={fid}", "-o", out])
    with open(out, "rb") as f:
        head = f.read(200)
    if head.startswith(b"<!DOCTYPE html") or b"<html" in head[:100]:
        html = open(out, encoding="utf-8", errors="ignore").read()
        m = re.search(r'name="uuid" value="([^"]+)"', html)
        size = re.search(r"\((\d+)M\)", html)
        if not m:
            print(f"{fid}: got HTML but no uuid (may be sign-in wall or dead file)")
            sys.exit(3)
        print(f"{fid}: virus-scan interstitial, size ~{size.group(1) if size else '?'}M, confirming...")
        curl(["-b", jar, f"https://drive.usercontent.google.com/download?id={fid}&export=download&confirm=t&uuid={m.group(1)}", "-o", out])
    import os
    print(f"{fid}: {os.path.getsize(out)} bytes -> {out}")

if __name__ == "__main__":
    main()
