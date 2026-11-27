#!/usr/bin/env python3
"""analyze.py — model/animation defect catalog from an anim_qa samples.json. Usage: analyze.py <run_dir> [--json out.json]"""
import json,sys,math,collections,os
run=sys.argv[1]; D=json.load(open(os.path.join(run,'samples.json'))); S=D['S']
marks=D['marks']
def seg(fr):
    n=None
    for m in marks:
        if m['fr']<=fr: n=m['name']
    return n
STAND={'idle','walk','walking','run','running','block','taunt','ready','stance','circle'}
GRAP={'grab','grabbed','deliver','grappling'}
issues=collections.defaultdict(list)
def add(kind,fr,i,**kw): issues[kind].append(dict(fr=fr,f=i,seg=seg(fr),**kw))
prev=[None,None]; still=[0,0]; lowcnt=[0,0]
loco_frames=[0,0]; loco_slide=[0,0]
for k,r in enumerate(S):
    fy=r.get('floorY',0) or 0
    for i,o in enumerate(r['f']):
        st=o.get('st'); 
        if o.get('noModel'): add('NO_MODEL_PROCEDURAL',r['fr'],i,st=st,proc=o.get('proc')); continue
        if o.get('proc',0)>0 and o.get('vis'): add('PROCEDURAL_VISIBLE_WITH_GLB',r['fr'],i,n=o['proc'])
        base=fy+(o.get('zy') or 0)
        p=prev[i]
        if o.get('fL') and o.get('fR'):
            fmin=min(o['fL'][1],o['fR'][1])-base
            if st in STAND and not o.get('rag') and fmin>0.22: add('FEET_FLOATING',r['fr'],i,st=st,footY=round(fmin,3))
            if st in STAND and fmin< -0.04: add('FEET_SINKING',r['fr'],i,st=st,footY=round(fmin,3))
        lh=o.get('lohi')
        if lh and st in STAND and not o.get('rag'):
            lo=lh[0]-base
            if lo>0.10: add('BODY_FLOATING(lowest vertex)',r['fr'],i,st=st,lo=round(lo,3))
            if lo<-0.07: add('BODY_SINKING(lowest vertex)',r['fr'],i,st=st,lo=round(lo,3))
            h=lh[1]-lh[0]
            if h<1.35 or h>2.45: add('WRONG_SCALE(height)',r['fr'],i,st=st,h=round(h,3),sc=o.get('sc'))
        if o.get('armL') and o.get('armR') and o['armL']>80 and o['armR']>80 and st not in GRAP and st!='attack' and not o.get('rag'): add('T_POSE_ARMS',r['fr'],i,st=st,armL=o['armL'],armR=o['armR'])
        if p and o.get('hips') and p.get('hips'):
            dh=math.dist(o['hips'],p['hips'])
            if dh>0.45 and not o.get('rag'): add('TELEPORT(hips>0.45m/frame)',r['fr'],i,st=st,prev=p.get('st'),d=round(dh,3))
            dxz=math.hypot(o['x']-p['x'],o['z']-p['z'])
            if o.get('pop',0)>35 and not o.get('rag') and st==p.get('st'): add('POP_SNAP(>35deg/frame same state)',r['fr'],i,st=st,deg=o['pop'],bone=o.get('popB'))
            if o.get('pop',0)>35 and not o.get('rag') and st!=p.get('st'): add('POP_ON_TRANSITION(>35deg/frame)',r['fr'],i,frm=p.get('st'),to=st,deg=o['pop'],bone=o.get('popB'))
            # locomotion: moving but skeleton frozen
            if st in STAND and dxz>0.012:
                loco_frames[i]+=1
                for fk in ('fL','fR'):
                    if o.get(fk) and p.get(fk) and o[fk][1]-base<0.15 and p[fk][1]-base<0.15:
                        sl=math.hypot(o[fk][0]-p[fk][0],o[fk][2]-p[fk][2])
                        if sl>0.025: loco_slide[i]+=1; add('FOOT_SLIDING(planted foot >0.75m/s)',r['fr'],i,st=st,foot=fk,m=round(sl,3)); break
                if o.get('pop',0)<0.5: add('MOVING_WITH_FROZEN_POSE',r['fr'],i,st=st,speed=round(dxz*30,2))
            if st=='idle' and o.get('pop',0)<0.05: still[i]+=1
            else:
                if still[i]>=45: add('IDLE_FROZEN_STATUE(>=1.5s no bone motion)',r['fr'],i,frames=still[i])
                still[i]=0
        prev[i]=o
    # paired alignment
    a,b=r['f'][0],r['f'][1]
    if a.get('st') in GRAP or b.get('st') in GRAP:
        if a.get('hips') and b.get('hips'):
            dh=math.dist(a['hips'],b['hips'])
            hands=[h for h in (a.get('hR'),a.get('hL')) if h]
            tgt=[t for t in (b.get('hips'),b.get('head')) if t]
            dmin=min(math.dist(h,t) for h in hands for t in tgt) if hands and tgt else None
            if dh<0.18: add('PAIRED_INTERPENETRATION(hips<0.18m)',r['fr'],0,sa=a['st'],sb=b['st'],d=round(dh,3))
            if dmin is not None and dmin>0.75 and a.get('st') in ('grab','deliver'): add('PAIRED_MISALIGNED(no hand contact >0.75m)',r['fr'],0,sa=a['st'],sb=b['st'],d=round(dmin,3))
summary={k:len(v) for k,v in sorted(issues.items(),key=lambda kv:-len(kv[1]))}
out={'run':run,'p1':D['p1'],'p2':D['p2'],'frames':len(S),'marks':marks,'events':D['events'][:200],'locomotion_frames':loco_frames,'locomotion_slide_frames':loco_slide,
     'summary':summary,'examples':{k:v[:6] for k,v in issues.items()},'by_seg':{k:dict(collections.Counter(x['seg'] for x in v)) for k,v in issues.items()},
     'urls':[ (S[-1]['f'][i].get('url'),S[-1]['f'][i].get('rig2k'),S[-1]['f'][i].get('sc')) for i in range(2)],'nErr':D['nErr'],'errs':D['errs'][:8],'k26':D['info'].get('k26') if D.get('info') else None}
json.dump(out,open(os.path.join(run,'catalog.json'),'w'),indent=1)
print(json.dumps({k:out[k] for k in ('p1','p2','frames','summary','locomotion_frames','locomotion_slide_frames','urls','nErr')},indent=1))
