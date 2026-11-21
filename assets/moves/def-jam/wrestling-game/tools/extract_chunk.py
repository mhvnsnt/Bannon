#!/usr/bin/env python3
"""W5b chunk-1 extraction: per-archive Range fetch -> BIGF extract -> manifest.
Usage: extract_chunk.py <iso_walk.json> <ARCHIVE_NAME> <outdir>
Fetches the archive slice-by-slice (8MB) via ia_fetch (status-checked),
never stages the full ISO. Writes <outdir>/../<NAME>.extract-manifest.json"""
import json, os, struct, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from ia_fetch import fetch
SECTOR=2048; SLICE=8<<20
def main():
    walk=json.load(open(sys.argv[1])); name=sys.argv[2]; outdir=sys.argv[3]
    f=next(x for x in walk["iso_files"] if x["path"].split('/')[-1]==name)
    base=f["lba"]*SECTOR; size=f["size"]
    os.makedirs(outdir,exist_ok=True)
    vivpath=os.path.join(outdir,name)
    with open(vivpath,"wb") as out:
        pos=0
        while pos<size:
            hi=min(size,pos+SLICE)-1
            out.write(fetch(base+pos,base+hi,attempts=10)); pos=hi+1
    sys.path.insert(0, os.path.expanduser("~/workspace/defjam-work/tools"))
    from bigf_extract import extract
    entries=extract(vivpath, os.path.join(outdir,name.replace('.VIV','')+"_extracted"))
    os.remove(vivpath)
    man={"archive":name,"lba":f["lba"],"iso_size":size,"entries":[{"name":n,"off":o,"size":s} for n,o,s in entries]}
    mp=os.path.join(outdir,name.replace('.VIV','')+".extract-manifest.json")
    json.dump(man,open(mp,"w"),indent=1)
    print(f"{name}: extracted {len(entries)} entries -> {outdir}; manifest {mp}")
if __name__=="__main__": main()
