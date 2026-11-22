import json, sys
r = json.load(open(sys.argv[1] if len(sys.argv) > 1 else 'showcase_report.json'))
print('=== failedReqs:', len(r['failedReqs']))
for f in r['failedReqs']:
    print('  ', f.get('t'), f.get('status', f.get('err')), f.get('url', '')[-120:])
print('=== probes:', len(r['probes']))
for p in r['probes']:
    fs = p.get('fighters') or []
    print('-- %s gs=%s frames=%s upd=%s rend=%s paint=%s show=%s' % (
        p.get('phase') or p.get('t'), p.get('gs'), p.get('frames'), p.get('updateCalls'),
        p.get('renderer'), p.get('paint'), p.get('showcase')))
    for f in fs:
        print('    %s: hp=%s x=%s z=%s st=%s url=%s skin=%s vis=%s/%s modelVis=%s procVis=%s clip=%s vx=%s vz=%s fail=%s stall=%s mapped=%s' % (
            f.get('name'), f.get('hp'), f.get('x'), f.get('z'), f.get('state'), f.get('url'),
            f.get('skinned'), f.get('visibleMeshes'), f.get('totalMeshes'), f.get('modelVisible'),
            f.get('procSegVisible'), f.get('clip'), f.get('vx'), f.get('vz'), f.get('failed'),
            f.get('stalled'), f.get('mapped')))
print('=== results:')
print(json.dumps(r['results'], indent=1)[:3000])
print('=== rpSummary errors/throws:')
rp = r['results'].get('rpSummary') or {}
for e in (rp.get('errors') or [])[:5]: print('  err:', e)
for e in (rp.get('throws') or [])[:5]: print('  throw:', e)
