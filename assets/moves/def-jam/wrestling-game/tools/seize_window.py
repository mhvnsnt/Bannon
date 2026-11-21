#!/usr/bin/env python3
"""Probe IA at intervals; on first live window, seize ALL small reads W5b needs:
PVD+ISO walk (LBAs for every .VIV), entry0 headers (5), motion BIGF tables (3).
Saves raw bins + parsed JSON under w5b/out/. Logs every probe with timestamps."""
import json, struct, sys, time, datetime, os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from ia_fetch import fetch, URLS
import subprocess
OUT=os.path.expanduser("~/workspace/defjam-work/w5b/out")
SECTOR=2048
def ts(): return datetime.datetime.now(datetime.timezone.utc).isoformat()
LOG=open(os.path.join(OUT,"seize.log"),"a")
def log(m):
    s=f"[{ts()}] {m}"; print(s,file=LOG,flush=True); print(s,flush=True)
def probe_once():
    # single raw attempt, no inner retry storm
    url=URLS[0]
    r=subprocess.run(["curl","-sL","--max-time","60","-w","\n%{http_code}","-r","32768-34815",url],capture_output=True)
    body,_,code=r.stdout.rpartition(b"\n"); code=code.decode(errors="replace")
    ok=r.returncode==0 and code in ("200","206") and len(body)>=2048 and body[1:6]==b'CD001'
    log(f"probe epA rc={r.returncode} http={code} got={len(body)} cd001={body[1:6]==b'CD001' if len(body)>6 else False} {'LIVE' if ok else 'down'}")
    return body[:2048] if ok else None
def F(lo,hi):
    return fetch(lo,hi,attempts=6)
def parse_dir(data):
    recs=[]; i=0
    while i<len(data):
        ln=data[i]
        if ln==0: i=((i//SECTOR)+1)*SECTOR; continue
        rec=data[i:i+ln]
        if len(rec)<34: break
        recs.append((rec[33:33+rec[32]],struct.unpack('<I',rec[2:6])[0],struct.unpack('<I',rec[10:14])[0],rec[25]))
        i+=ln
    return recs
def bigf_table(lba,size):
    base=lba*SECTOR
    head=F(base,base+11)
    assert head[:4]==b'BIGF', head[:4]
    total=struct.unpack('<I',head[4:8])[0]; count=struct.unpack('>I',head[8:12])[0]
    need=min(size,1<<18); buf=F(base,base+need-1); entries=[]; pos=12
    while len(entries)<count:
        while pos+8>len(buf):
            need=min(size,need*2); buf=F(base,base+need-1)
        off,sz=struct.unpack('>II',buf[pos:pos+8]); pos+=8
        end=buf.find(b'\x00',pos)
        while end==-1:
            need=min(size,need*2); buf=F(base,base+need-1); end=buf.find(b'\x00',pos)
        raw=buf[pos:end]; name=raw.decode('latin1'); pos=end+1
        if not name or len(name)>128:
            pos+=3
            end=buf.find(b'\x00',pos)
            while end==-1:
                need=min(size,need*2); buf=F(base,base+need-1); end=buf.find(b'\x00',pos)
            name=buf[pos:end].decode('latin1'); pos=end+1
        entries.append({"name":name,"off":off,"size":sz})
    return {"count":count,"total":total,"entries":entries,"table_bytes_fetched":need}
def seize(pvd):
    res={"seized_at":ts()}
    rlba=struct.unpack('<I',pvd[158:162])[0]; rsize=struct.unpack('<I',pvd[166:170])[0]
    files=[]
    def recurse(lba,size,prefix):
        nsec=(size+SECTOR-1)//SECTOR
        data=F(lba*SECTOR,(lba+nsec)*SECTOR-1)[:size]
        for nb,elba,esize,flags in parse_dir(F(lba*SECTOR,(lba+nsec)*SECTOR-1)):
            if nb in (b'\x00',b'\x01'): continue
            nm=nb.decode('latin1')
            if nm.endswith(';1'): nm=nm[:-2]
            path=prefix+'/'+nm
            if flags&2: recurse(elba,esize,path)
            else: files.append({"path":path,"lba":elba,"size":esize})
    recurse(rlba,rsize,'')
    res["iso_files"]=files
    json.dump(res,open(os.path.join(OUT,"iso_walk.json"),"w"),indent=1)
    log(f"ISO walk: {len(files)} files")
    byname={f["path"].split('/')[-1]:f for f in files}
    # entry0 raw first-160B + parsed
    e0={}
    for nm in ["V2CP_1.VIV","V2CP_2.VIV","V2CP_3.VIV","V2IP.VIV","V2BG.VIV"]:
        f=byname[nm]; base=f["lba"]*SECTOR
        raw=F(base,base+2047)
        open(os.path.join(OUT,f"entry0_{nm}.bin"),"wb").write(raw)
        e0[nm]={"lba":f["lba"],"size":f["size"],"hex160":raw[:160].hex()}
        log(f"entry0 {nm} seized ({len(raw)}B)")
    res["entry0"]=e0
    # motion census
    motion={}
    for nm in ["WRES_ALL.VIV","BASE00.VIV","BLAZIN.VIV"]:
        f=byname[nm]
        t=bigf_table(f["lba"],f["size"]); t["lba"]=f["lba"]; t["iso_size"]=f["size"]
        motion[nm]=t; log(f"motion {nm}: {t['count']} entries total={t['total']}")
    res["motion"]=motion
    json.dump(res,open(os.path.join(OUT,"seized.json"),"w"),indent=1)
    log("SEIZE COMPLETE")
def main():
    for i in range(36):
        pvd=probe_once()
        if pvd:
            try: seize(pvd); return
            except Exception as e: log(f"seize failed mid-window: {e} - resuming probes")
        time.sleep(60)
    log("SEIZE EXHAUSTED: IA never opened a usable window in 36 probes")
    json.dump({"status":"ia_still_down","probes":36},open(os.path.join(OUT,"IA-STILL-DOWN.json"),"w"))
main()
