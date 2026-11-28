import subprocess, os, sys
# current sha map
cur={}
for f,prefix in [('tree_2k26.tsv','assets/models/2k26/'),('tree_2k19.tsv','assets/models/2k19/')]:
    for line in open(f):
        p,s,sz=line.rstrip('\n').split('\t')
        cur[prefix+p]=(s,int(sz))
env=dict(os.environ)
ok=0; fail=[]
for line in open('wave_glbs.tsv'):
    w,pr,path,sha=line.rstrip('\n').split('\t')
    csha,csz=cur[path]
    dest=os.path.join('audit',path)
    os.makedirs(os.path.dirname(dest),exist_ok=True)
    if os.path.exists(dest) and os.path.getsize(dest)==csz:
        ok+=1; continue
    r=subprocess.run(['gh','api',f'repos/mhvnsnt/Bannon/git/blobs/{csha}','-H','Accept: application/vnd.github.raw'],
                     stdout=open(dest,'wb'), stderr=subprocess.PIPE, env=env)
    if r.returncode!=0 or os.path.getsize(dest)!=csz:
        fail.append((path, r.stderr.decode()[:200], os.path.getsize(dest) if os.path.exists(dest) else -1, csz))
    else:
        ok+=1
    print(f'{ok} ok', flush=True)
print('DONE ok=',ok,'fail=',len(fail))
for f in fail: print('FAIL', f)
