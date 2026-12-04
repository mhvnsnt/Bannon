import os
os.environ["TMPDIR"] = "/home/hatch/workspace/newer-models-round2/ws7/staging/"
from mega import Mega
m = Mega()
PF = "/home/hatch/workspace/joemashups-pull/sources/pwm-free/"
jobs = [
 ("https://mega.nz/file/nRMklLxD#X6YHZtKNdjswNgURbMFYv09OAf5qqT5qYHwAgNyqOBQ", "Suicide TNA GFX 2K24"),
 ("https://mega.nz/file/GIxVyZqD#-0pNqwMjT5THi_O6grlh1NQ6ksIlFTzfkyGV10bFH3U", "John Morrison GFX 2K19"),
]
for url, name in jobs:
    print("DL", name, flush=True)
    try:
        p = m.download_url(url, PF)
        print("done", name, "->", p, os.path.getsize(p), flush=True)
    except Exception as e:
        print("ERR", name, e, flush=True)
print("GFX MEGA DONE", flush=True)
