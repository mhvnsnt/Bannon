import re, subprocess, sys

def extract(html_path, js_path):
    text = open(html_path, encoding='utf-8').read()
    parts = []
    for m in re.finditer(r'<script(?:\s[^>]*)?>(.*?)</script>', text, re.S):
        tag = text[m.start():text.index('>', m.start())+1]
        if 'src=' in tag:
            continue
        parts.append(m.group(1))
    open(js_path, 'w', encoding='utf-8').write('\n;\n'.join(parts))
    return len(parts)

for label, html in (('base-dist', 'base/BANNON_v150.html'),
                    ('new-dist', 'BANNON_v150.corrected.html'),
                    ('base-src', 'base/BANNON_v150.src.html'),
                    ('new-src', 'BANNON_v150.src.corrected.html')):
    js = label + '.check.js'
    n = extract(html, js)
    r = subprocess.run(['node', '--check', js], capture_output=True, text=True)
    print(f'{label}: {n} script blocks, node --check exit {r.returncode}')
    if r.returncode != 0:
        print('  ', (r.stderr.strip().splitlines() or [''])[-1][:200])
