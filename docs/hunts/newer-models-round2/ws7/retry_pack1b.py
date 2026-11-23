import os
os.environ["TMPDIR"] = "/home/hatch/workspace/newer-models-round2/ws7/staging/"
from mega import Mega
m = Mega()
print("DL 2K23 Character Pack 1 via mega.py", flush=True)
try:
    p = m.download_url("https://mega.nz/file/IOViBb5A#y-C-dhlnJCPP6SiZzATJTba-3Ko9-3WDmSkuC8AxZoI", "/home/hatch/workspace/newer-models-round2/ws7/staging/")
    print("done ->", p, os.path.getsize(p), flush=True)
except Exception as e:
    print("ERR", e, flush=True)
