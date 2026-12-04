#!/bin/bash
# getfile.sh <path> <ref> <outfile>  — contents API, decodes base64
TOK=$(grep '^GITHUB_PERSONAL_ACCESS_TOKEN=' ~/workspace/mpersona-scaffold/.env | cut -d= -f2-)
curl -s -H "Authorization: Bearer $TOK" -H "Accept: application/vnd.github+json" \
  "https://api.github.com/repos/mhvnsnt/Bannon/contents/$1?ref=$2" | \
  python3 -c "import json,sys,base64; d=json.load(sys.stdin);
if 'content' in d: open(sys.argv[1],'wb').write(base64.b64decode(d['content']))
else: print('ERR', d.get('message')); sys.exit(1)" "$3"
