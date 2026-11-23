#!/bin/bash
for repo in "$@"; do
  slug="${repo//\//_}"
  curl -s -m 45 "https://api.github.com/repos/$repo" -o "meta_${slug}.json"
  branch=$(python3 -c "import json;d=json.load(open('meta_${slug}.json'));print(d.get('default_branch','main'))" 2>/dev/null)
  curl -s -m 45 "https://api.github.com/repos/$repo/git/trees/${branch:-main}?recursive=1" -o "tree_${slug}.json"
  curl -s -m 45 "https://api.github.com/repos/$repo/releases?per_page=5" -o "rel_${slug}.json"
  python3 - "$repo" "$slug" <<'PY'
import json, sys
repo, slug = sys.argv[1], sys.argv[2]
try:
    m = json.load(open(f'meta_{slug}.json'))
    print(f"== {repo} | {(m.get('description') or '')[:110]} | {m.get('size')}KB | pushed {m.get('pushed_at','')[:10]}")
except Exception as e:
    print(f'== {repo} META ERR {e}'); sys.exit()
try:
    rels = json.load(open(f'rel_{slug}.json'))
    if isinstance(rels, list):
        for r in rels[:3]:
            tot = sum(a.get('size',0) for a in r.get('assets',[]))
            names = ', '.join(a.get('name','') for a in r.get('assets',[])[:4])
            print(f"   rel {r.get('tag_name')} {r.get('published_at','')[:10]} {tot/1048576:.1f}MB [{names}]")
    else: print('   rel err', rels.get('message'))
except Exception as e: print('   rel err', e)
try:
    t = json.load(open(f'tree_{slug}.json'))
    blobs = [x for x in t.get('tree',[]) if x['type']=='blob']
    tot = sum(x.get('size',0) for x in blobs)
    exts = {}
    for x in blobs:
        e = x['path'].rsplit('.',1)[-1].lower() if '.' in x['path'] else '(none)'
        exts[e] = exts.get(e,0)+1
    print(f"   tree: {len(blobs)} files {tot/1048576:.2f}MB | exts {dict(sorted(exts.items(), key=lambda kv:-kv[1])[:8])}")
    for x in sorted(blobs, key=lambda x:-x.get('size',0))[:4]:
        print(f"     big: {x['size']/1048576:.2f}MB {x['path']}")
except Exception as e: print('   tree err', e)
PY
done
