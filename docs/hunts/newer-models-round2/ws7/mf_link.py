# Extract direct download link + file size from a MediaFire file page.
import re, sys, urllib.request
UA = {"User-Agent": "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120 Safari/537.36"}
for url in sys.argv[1:]:
    try:
        req = urllib.request.Request(url, headers=UA)
        html = urllib.request.urlopen(req, timeout=60).read().decode("utf-8", "replace")
    except Exception as e:
        print("ERR", url, e); continue
    m = re.search(r'href="(https://download\d*\.mediafire\.com/[^"]+)"', html)
    size = re.search(r'File size:</span>\s*<span[^>]*>([^<]+)', html) or re.search(r'\(([\d.]+ ?[KMG]B)\)', html)
    name = re.search(r'<div class="filename">([^<]+)</div>', html) or re.search(r'<title>([^<]+) - MediaFire', html)
    print(url)
    print("  direct:", m.group(1) if m else "NOT FOUND")
    print("  size:", size.group(1) if size else "?")
    print("  name:", name.group(1).strip() if name else "?")
