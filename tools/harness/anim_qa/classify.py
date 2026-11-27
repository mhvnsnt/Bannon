import json,subprocess,sys,math
def fnv(s):
    h=0xcbf29ce484222325
    for b in s.encode(): h^=b; h=(h*0x100000001b3)&0xffffffffffffffff
    return '%016X'%h
H={fnv(n):n for n in ['J_Root','J_Hips','J_Foot_L','J_Foot_R','J_Knee_L','J_Knee_R','J_Head']}
names=[l.strip() for l in open(sys.argv[1]) if l.strip()]
p=subprocess.Popen(['git','-C','/workspace/ban1','cat-file','--batch'],stdin=subprocess.PIPE,stdout=subprocess.PIPE)
out=open(sys.argv[2],'w')
for n in names:
    p.stdin.write((n+'\n').encode()); p.stdin.flush()
    hdr=p.stdout.readline().decode().split()
    if len(hdr)<3 or hdr[1]!='blob': out.write(json.dumps({'f':n,'err':hdr})+'\n'); continue
    data=p.stdout.read(int(hdr[2])); p.stdout.read(1)
    try: c=json.loads(data)
    except Exception as e: out.write(json.dumps({'f':n,'err':str(e)})+'\n'); continue
    B={H[b['hash']]:b for b in c['bones'] if b['hash'] in H}
    r=B.get('J_Root',{}).get('t') or []; h=B.get('J_Hips',{}).get('t') or []
    fr=c.get('frames'); fps=c.get('fps',60)
    rec={'f':n.split('/')[-1],'mid':c.get('motion_id'),'frames':fr,'tracks':c.get('tracks')}
    if r:
        xs=[x[0] for x in r]; zs=[x[2] for x in r]; 
        path=sum(math.hypot(r[i][0]-r[i-1][0],r[i][2]-r[i-1][2]) for i in range(1,len(r)))/100
        rec.update(rootNet=round(math.hypot(xs[-1]-xs[0],zs[-1]-zs[0])/100,2),rootPath=round(path,2),speed=round(path/(len(r)/fps),2))
    if h:
        ys=[-x[1] for x in h]; rec.update(hipsMin=round(min(ys),1),hipsMax=round(max(ys),1),hips0=round(ys[0],1),hipsEnd=round(ys[-1],1))
    out.write(json.dumps(rec)+'\n'); out.flush()
