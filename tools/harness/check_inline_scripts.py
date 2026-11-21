import re, subprocess, tempfile, os
for fn in ('BANNON_v150.html', 'BANNON_v150.src.html'):
    s = open(fn, encoding='utf-8').read()
    blocks = re.findall(r'<script(?![^>]*\bsrc=)[^>]*>(.*?)</script>', s, re.S)
    fails = 0
    for i, b in enumerate(blocks):
        if not b.strip():
            continue
        with tempfile.NamedTemporaryFile('w', suffix='.js', delete=False, encoding='utf-8') as f:
            f.write(b); path = f.name
        r = subprocess.run(['node', '--check', path], capture_output=True, text=True)
        os.unlink(path)
        if r.returncode != 0:
            fails += 1
            print(f"{fn} block {i}: FAIL\n{r.stderr[:500]}")
    print(f"{fn}: {len(blocks)} inline blocks, {fails} failures")
