import gzip, json, re, sys

# Stream each catalog and find entries whose nativeName mentions Fenix or char 1453.
# Catalogs are one big JSON doc; we scan raw text for candidate windows instead of
# parsing the whole thing (too big for memory under load).
targets = [b'fenix', b'Fenix', b'FENIX', b'1453_Rey', b'1453_Fenix', b'Characters/1453']
for path in sys.argv[1:]:
    print(f"=== {path} ===")
    try:
        data = gzip.open(path, 'rb').read()
    except Exception as e:
        print(f"  READ FAIL: {e}")
        continue
    print(f"  decompressed: {len(data)} bytes")
    found = set()
    for t in targets:
        start = 0
        while True:
            i = data.find(t, start)
            if i == -1:
                break
            # grab the enclosing JSON object window
            lo = data.rfind(b'{"id":', 0, i)
            hi = data.find(b'}', i)
            if lo != -1 and hi != -1:
                chunk = data[lo:hi+1]
                try:
                    obj = json.loads(chunk)
                    key = (obj.get('nativeName'), obj.get('type'))
                    if key not in found:
                        found.add(key)
                        print(f"  MATCH {t.decode()}: nativeName={obj.get('nativeName')} type={obj.get('type')} stored={obj.get('storedSize')} expanded={obj.get('expandedSize')} offset={obj.get('offset')} id={obj.get('id')}")
                except Exception:
                    # fall back to raw context
                    ctx = data[max(0,i-200):i+200].decode('utf-8', 'replace').replace('\n',' ')
                    print(f"  RAW {t.decode()}: ...{ctx}...")
            start = i + 1
    if not found:
        print("  no matches")
