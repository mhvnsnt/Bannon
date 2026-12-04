import sys
from mega import Mega
url, dest = sys.argv[1], sys.argv[2]
mega = Mega()
m = mega.login()
print("downloading", url, "->", dest, flush=True)
f = m.download_url(url, dest)
print("DONE", f, flush=True)
