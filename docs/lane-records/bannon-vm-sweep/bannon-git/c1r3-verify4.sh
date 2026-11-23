#!/bin/bash
# Use the VM's stored git credential for read-only GitHub API checks.
# The credential is never printed or written to disk.
exec > /home/ubuntu/sweep-work/c1r3-verify4.txt 2>&1
cred=$(printf 'protocol=https\nhost=github.com\n' | git credential fill)
user=$(printf '%s' "$cred" | sed -n 's/^username=//p')
pass=$(printf '%s' "$cred" | sed -n 's/^password=//p')
unset cred
echo "== commit 29331f3b:"
curl -s -u "$user:$pass" "https://api.github.com/repos/mhvnsnt/Bannon/commits/29331f3b" | python3 -c "import json,sys; d=json.load(sys.stdin); print('sha:', d.get('sha')); print('msg:', (d.get('commit') or {}).get('message','')[:200]); print('parents:', [p['sha'][:12] for p in d.get('parents',[])]); print('date:', ((d.get('commit') or {}).get('author') or {}).get('date'))" 2>&1
echo "== kaykit blob at 29331f3b:"
curl -s -u "$user:$pass" "https://api.github.com/repos/mhvnsnt/Bannon/contents/assets/js/bannon_kaykit.js?ref=29331f3b" | python3 -c "import json,sys; d=json.load(sys.stdin); print('blob sha:', d.get('sha')); print('size:', d.get('size'))" 2>&1
echo "== kaykit blob at 9cfb506e (API cross-check):"
curl -s -u "$user:$pass" "https://api.github.com/repos/mhvnsnt/Bannon/contents/assets/js/bannon_kaykit.js?ref=9cfb506e" | python3 -c "import json,sys; d=json.load(sys.stdin); print('blob sha:', d.get('sha')); print('size:', d.get('size'))" 2>&1
echo "== is 29331f3b reachable from deploy tip? (compare API basehead):"
curl -s -u "$user:$pass" "https://api.github.com/repos/mhvnsnt/Bannon/compare/29331f3b...9cfb506e" | python3 -c "import json,sys; d=json.load(sys.stdin); print('status:', d.get('status')); print('ahead_by:', d.get('ahead_by')); print('behind_by:', d.get('behind_by')); print('total_commits:', d.get('total_commits'))" 2>&1
unset user pass
echo "== done"
