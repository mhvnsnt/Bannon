#!/bin/bash
# $1=repo $2=ref $3=path $4=dest
mkdir -p "$(dirname "$4")"
/home/hatch/workspace/bannon-verify-and-complete/lanes/naming-n1/gh.sh api "repos/$1/contents/$3?ref=$2" -H "Accept: application/vnd.github.raw" > "$4" 2>/tmp/dl_err_$$.txt
if [ ! -s "$4" ] || head -c 30 "$4" | grep -q '"message": "Not Found"'; then echo "FAIL: $3"; fi
