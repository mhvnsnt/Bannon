import json, urllib.request, urllib.error, base64, os
WS='/home/hatch/workspace'
PAY='/tmp/sweep-bannon-handoff/payload'
tok=None
for line in open(WS+'/mpersona-scaffold/.env'):
    if line.startswith('GITHUB_PERSONAL_ACCESS_TOKEN='):
        tok=line.strip().split('=',1)[1].strip('"\'')
def api(method, path, body=None):
    data=json.dumps(body).encode() if body is not None else None
    req=urllib.request.Request('https://api.github.com'+path, data=data, method=method,
        headers={'Authorization':'Bearer '+tok,'Accept':'application/vnd.github+json','Content-Type':'application/json'})
    try:
        return json.load(urllib.request.urlopen(req))
    except urllib.error.HTTPError as e:
        print('HTTP ERROR', e.code, path, e.read().decode()[:500]); raise
def push(repo, base_branch, base_sha, base_tree, new_branch, files, message):
    # files: list of (local_filename_in_PAY, repo_path)
    print(f'--- {repo}: {new_branch} ({len(files)} files) ---')
    tree_entries=[]
    for local, dest in files:
        raw=open(os.path.join(PAY, local),'rb').read()
        blob=api('POST', f'/repos/mhvnsnt/{repo}/git/blobs', {'content': base64.b64encode(raw).decode(), 'encoding':'base64'})
        tree_entries.append({'path': dest, 'mode':'100644', 'type':'blob', 'sha': blob['sha']})
    tree=api('POST', f'/repos/mhvnsnt/{repo}/git/trees', {'base_tree': base_tree, 'tree': tree_entries})
    print('  tree:', tree['sha'][:12])
    commit=api('POST', f'/repos/mhvnsnt/{repo}/git/commits', {'message': message, 'tree': tree['sha'], 'parents':[base_sha]})
    print('  commit:', commit['sha'])
    ref=api('POST', f'/repos/mhvnsnt/{repo}/git/refs', {'ref': f'refs/heads/{new_branch}', 'sha': commit['sha']})
    print('  branch created:', ref['ref'])
    # verify via compare
    cmp=api('GET', f'/repos/mhvnsnt/{repo}/compare/{base_sha[:12]}...{new_branch}')
    statuses={}
    for f in cmp.get('files',[]):
        statuses[f['status']]=statuses.get(f['status'],0)+1
    print('  compare:', cmp.get('ahead_by'),'ahead,', cmp.get('behind_by'),'behind, files:', len(cmp.get('files',[])), 'statuses:', statuses)
    assert cmp.get('behind_by')==0 and statuses.get('removed',0)==0 and statuses.get('modified',0)==0, 'NOT additions-only!'
    assert len(cmp.get('files',[]))==len(files), f"file count mismatch: {len(cmp.get('files',[]))} vs {len(files)}"
    return commit['sha']

ev=[('deliver_probe.json','docs/evidence/probes_2026-11-20/deliver_probe.json'),
    ('deliver_probe.log','docs/evidence/probes_2026-11-20/deliver_probe.log'),
    ('deliver_probe_r14.json','docs/evidence/probes_2026-11-20/deliver_probe_r14.json'),
    ('deliver_probe_r15.json','docs/evidence/probes_2026-11-20/deliver_probe_r15.json'),
    ('deliver_probe_r16.json','docs/evidence/probes_2026-11-20/deliver_probe_r16.json'),
    ('deliver_probe_stdout.log','docs/evidence/probes_2026-11-20/deliver_probe_stdout.log'),
    ('exertion_b3.log','docs/evidence/probes_2026-11-20/exertion_b3.log'),
    ('exertion_b4.log','docs/evidence/probes_2026-11-20/exertion_b4.log'),
    ('exertion_b5.log','docs/evidence/probes_2026-11-20/exertion_b5.log'),
    ('exertion_b6.log','docs/evidence/probes_2026-11-20/exertion_b6.log'),
    ('exertion_b7.log','docs/evidence/probes_2026-11-20/exertion_b7.log'),
    ('exertion_visual.log','docs/evidence/probes_2026-11-20/exertion_visual.log'),
    ('iframe_timing.log','docs/evidence/probes_2026-11-20/iframe_timing.log'),
    ('lift_truth.log','docs/evidence/probes_2026-11-20/lift_truth.log'),
    ('rope_probe_fixed_run2.log','docs/evidence/probes_2026-11-20/rope_probe_fixed_run2.log'),
    ('readme-evidence.md','docs/evidence/probes_2026-11-20/README.md')]
bannon_files=[('HANDOFF_OWNER_CURRENT.md','docs/handoff/HANDOFF_OWNER_CURRENT.md'),
    ('deliver_probe.cjs','tools/harness/deliver_probe.cjs'),
    ('iframe_timing.cjs','tools/harness/iframe_timing.cjs'),
    ('input_diag.cjs','tools/harness/input_diag.cjs'),
    ('vpw2-koc2-shared-wrestlers.md','docs/koc2/vpw2-koc2-shared-wrestlers.md'),
    ('vpw2-koc2-side-by-side.md','docs/koc2/vpw2-koc2-side-by-side.md'),
    ('bannon-arcade-push.paths','docs/sweep/push-records/bannon-arcade-push.paths'),
    ('bannon-arcade-push2.paths','docs/sweep/push-records/bannon-arcade-push2.paths'),
    ('bannon-retarget-plan-push.paths','docs/sweep/push-records/bannon-retarget-plan-push.paths'),
    ('bannon-arcade-push.muse-github-snapshot-sync.json','docs/sweep/push-records/bannon-arcade-push.muse-github-snapshot-sync.json'),
    ('bannon-canon-push.muse-github-snapshot-sync.json','docs/sweep/push-records/bannon-canon-push.muse-github-snapshot-sync.json'),
    ('bannon-movelib-push.muse-github-snapshot-sync.json','docs/sweep/push-records/bannon-movelib-push.muse-github-snapshot-sync.json'),
    ('readme-bannon-sweep.md','docs/sweep/push-records/README.md')] + ev
wh_files=[('vpw2-english-complete-push.muse-github-snapshot-sync.json','docs/sweep/push-records/vpw2-english-complete-push.muse-github-snapshot-sync.json'),
    ('vpw2-english-complete-push-paths.txt','docs/sweep/push-records/vpw2-english-complete-push-paths.txt'),
    ('readme-wh-sweep.md','docs/sweep/push-records/README.md')]
b_sha=push('Bannon','muse/web-upgrade','2bf2c80ef78430da48fb801d4ad70f38714be147','e79b804b1aa181b1429ec776202ae781493ff156',
    'muse/sweep-bannon-handoff', bannon_files,
    'Sweep: grokbot handoff, probe scripts + logs, VPW2/KoC2 comparison docs, push receipts\n\nRepo sweep 2026-11-20 (main-chat handoff lane): loose Bannon/arcade items\nfrom the top of ~/workspace. All additions, zero deletions.\n- docs/handoff/HANDOFF_OWNER_CURRENT.md (grokbot-survey; other 3 grokbot\n  files already in repo, byte-verified)\n- tools/harness: deliver_probe.cjs, iframe_timing.cjs, input_diag.cjs\n- docs/evidence/probes_2026-11-20: 15 probe run logs/JSONs + README\n- docs/koc2: VPW2/KoC2 shared-wrestlers + move-by-move side-by-side\n- docs/sweep/push-records: arcade/canon/movelib/retarget push receipts')
w_sha=push('western-heart','main','c19f5f4cc5c6204337569a9cc89d509a4f222edc','1896af898e3e989b98344a9af61a3a9c0f42217f',
    'muse/sweep-vpw2-handoff', wh_files,
    'Sweep: VPW2 English-complete push receipts\n\nRepo sweep 2026-11-20: the snapshot-sync receipt + path list for the\n28-file VPW2 English-complete push (muse/vpw2-english-complete,\ncommit adfeae4c, byte-verified). All additions, zero deletions.')
json.dump({'bannon_commit':b_sha,'western_heart_commit':w_sha}, open('/tmp/sweep-bannon-handoff/push-result.json','w'))
print('BOTH PUSHES VERIFIED additions-only')
