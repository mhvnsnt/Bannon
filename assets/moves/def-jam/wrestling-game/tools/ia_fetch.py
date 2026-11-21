#!/usr/bin/env python3
"""W5b resilient IA range fetcher for the Def Jam ISO.
Rotates endpoints, requires HTTP 200/206 + exact length; logs every attempt.
  A download redirector (archive.org/download/...)
  B legacy CDN node dn721808.ca.archive.org (HTTP500 page = 170B HTML, rejected by status check)
"""
import subprocess, sys, time, datetime
ITEM="slus-210.04.-def-jam-fight-for-ny"
FILE="SLUS_210.04.Def%20Jam%20-%20Fight%20for%20NY.iso"
URLS=[
 f"https://archive.org/download/{ITEM}/{FILE}",
 f"https://dn721808.ca.archive.org/0/items/{ITEM}/{FILE}",
]
def ts(): return datetime.datetime.now(datetime.timezone.utc).isoformat()
def fetch(lo,hi,want=None,attempts=16):
    want = want if want is not None else hi-lo+1
    for i in range(attempts):
        url=URLS[i%len(URLS)]
        r=subprocess.run(["curl","-sL","--max-time","120","-w","\n%{http_code}","-r",f"{lo}-{hi}",url],capture_output=True)
        body,_,code = r.stdout.rpartition(b"\n")
        code=code.decode(errors="replace")
        ok = r.returncode==0 and code in ("200","206") and len(body)>=want
        print(f"[{ts()}] attempt{i} ep={'A' if i%2==0 else 'B'} range {lo}-{hi} rc={r.returncode} http={code} got={len(body)} want={want} {'OK' if ok else 'FAIL'}",file=sys.stderr,flush=True)
        if ok: return body[:want]
        time.sleep(min(5*(i+1),30))
    raise RuntimeError(f"range {lo}-{hi} failed after {attempts} attempts")
if __name__=="__main__":
    lo,hi=int(sys.argv[1]),int(sys.argv[2])
    sys.stdout.buffer.write(fetch(lo,hi))
