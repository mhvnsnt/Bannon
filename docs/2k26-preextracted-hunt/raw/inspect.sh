#!/bin/bash
# inspect one repo: metadata, releases w/ assets, recursive tree summary
inspect() {
  local repo="$1"
  local slug="${repo//\//_}"
  curl -s -m 60 "https://api.github.com/repos/$repo" -o "meta_${slug}.json"
  curl -s -m 60 "https://api.github.com/repos/$repo/releases?per_page=20" -o "rel_${slug}.json"
  local branch=$(python3 -c "import json;d=json.load(open('meta_${slug}.json'));print(d.get('default_branch','main'))" 2>/dev/null)
  curl -s -m 60 "https://api.github.com/repos/$repo/git/trees/${branch:-main}?recursive=1" -o "tree_${slug}.json"
  echo "== $repo (branch $branch)"
  python3 - "$slug" <<'PY'
import json, sys
slug = sys.argv[1]
try:
    m = json.load(open(f'meta_{slug}.json'))
    print(f"  desc: {m.get('description')} | size_kb={m.get('size')} | stars={m.get('stargazers_count')} | forks={m.get('forks_count')} | pushed={m.get('pushed_at')} | private={m.get('private')}")
except Exception as e:
    print('  meta err', e)
try:
    rels = json.load(open(f'rel_{slug}.json'))
    if isinstance(rels, dict): print('  releases err:', rels.get('message'))
    else:
        print(f"  releases: {len(rels)}")
        for r in rels[:6]:
            assets = r.get('assets', [])
            tot = sum(a.get('size',0) for a in assets)
            print(f"    {r.get('tag_name')} {r.get('published_at','')[:10]} assets={len(assets)} total={tot/1048576:.1f}MB draft={r.get('draft')} prerelease={r.get('prerelease')}")
            for a in assets[:12]:
                print(f"      - {a.get('name')} {a.get('size',0)/1048576:.2f}MB dl={a.get('download_count')} {a.get('browser_download_url')}")
except Exception as e:
    print('  rel err', e)
try:
    t = json.load(open(f'tree_{slug}.json'))
    if 'tree' not in t:
        print('  tree err:', t.get('message'))
    else:
        blobs = [x for x in t['tree'] if x['type']=='blob']
        tot = sum(x.get('size',0) for x in blobs)
        print(f"  tree: {len(blobs)} files, {tot/1048576:.2f} MB total, truncated={t.get('truncated')}")
        exts = {}
        for x in blobs:
            e = x['path'].rsplit('.',1)[-1].lower() if '.' in x['path'] else '(none)'
            exts[e] = exts.get(e,0)+1
        print('  exts:', dict(sorted(exts.items(), key=lambda kv:-kv[1])[:15]))
        big = sorted(blobs, key=lambda x:-x.get('size',0))[:10]
        for x in big:
            print(f"    big: {x['size']/1048576:.2f}MB {x['path']}")
except Exception as e:
    print('  tree err', e)
PY
}
inspect "$1"
