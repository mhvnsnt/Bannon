import sys, urllib.request, json, io, os, time
import py7zr
item, target, outdir = sys.argv[1], sys.argv[2], sys.argv[3]
meta=json.loads(urllib.request.urlopen(f"https://archive.org/metadata/{item}", timeout=60).read())
f7=[f for f in meta["files"] if f["name"].endswith(".7z")][0]
url=f"https://archive.org/download/{item}/{f7['name']}"; size=int(f7["size"])
print(f"[{time.strftime('%H:%M:%S')}] archive: {f7['name']} {size/1e9:.2f} GB  target: {target}", flush=True)
CHUNK=16*1024*1024
class RangeFile(io.RawIOBase):
    def __init__(self, url, size):
        self.url=url; self.size=size; self.pos=0; self.total=0
        self.buf=b""; self.buf_start=0; self.t0=time.time(); self.nextlog=500*1024*1024
    def seekable(self): return True
    def seek(self, off, whence=0):
        if whence==0: self.pos=off
        elif whence==1: self.pos+=off
        elif whence==2: self.pos=self.size+off
        return self.pos
    def tell(self): return self.pos
    def _fetch(self, start, n):
        for attempt in range(4):
            try:
                req=urllib.request.Request(self.url, headers={"Range": f"bytes={start}-{start+n-1}"})
                with urllib.request.urlopen(req, timeout=60) as r:
                    data=r.read(n)
                if len(data)==0 and n>0: raise IOError("empty read")
                return data
            except Exception as e:
                print(f"[{time.strftime('%H:%M:%S')}] fetch retry {attempt} @{start}: {type(e).__name__} {str(e)[:100]}", flush=True)
                time.sleep(2*(attempt+1))
        raise IOError(f"fetch failed @{start} after retries")
    def readinto(self, b):
        n=len(b)
        if n<=0: return 0
        n=min(n, self.size-self.pos)
        if n<=0: return 0
        got=0
        while got<n:
            bs=self.buf_start; be=bs+len(self.buf)
            if bs<=self.pos<be:
                avail=be-self.pos; take=min(avail, n-got)
                b[got:got+take]=self.buf[self.pos-bs:self.pos-bs+take]
                self.pos+=take; got+=take
            else:
                want=min(CHUNK, self.size-self.pos)
                data=self._fetch(self.pos, want)
                self.buf=data; self.buf_start=self.pos
                self.total+=len(data)
                if self.total>=self.nextlog:
                    el=time.time()-self.t0
                    print(f"[{time.strftime('%H:%M:%S')}] read {self.total/1e9:.2f} GB in {el:.0f}s ({self.total/1e6/max(el,1):.1f} MB/s)", flush=True)
                    self.nextlog+=500*1024*1024
                if len(data)==0: break
        return got
rf=RangeFile(url, size)
with py7zr.SevenZipFile(rf, mode="r") as z:
    z.extract(targets=[target], path=outdir)
print(f"[{time.strftime('%H:%M:%S')}] DONE total bytes read: {rf.total/1e9:.2f} GB", flush=True)
