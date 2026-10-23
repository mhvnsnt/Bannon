#!/usr/bin/env python3
"""Beat grid + edl_spec.json -> edl.json (frame-exact shot list + hit frames) and an OTIO timeline (via Bannon tools/video/beat_edl.py contract).
usage: gen_edl.py BEATS.json OUT_edl.json [--end SECONDS]   (end defaults to beats['video_cut_beat_s'])"""
import json, sys, math, os
here = os.path.dirname(os.path.abspath(__file__))
a = sys.argv[1:]; beats_p, out_p = a[0], a[1]
bj = json.load(open(beats_p)); B = bj['beat_times_s']
end = float(a[a.index('--end') + 1]) if '--end' in a else float(bj.get('video_cut_beat_s', B[-1]))
spec = json.load(open(os.path.join(here, 'edl_spec.json'))); fps = spec['fps']
NF = int(math.ceil(end * fps - 1e-6))            # frames 0..NF-1 cover [0, end)
fr = lambda t: int(round(t * fps))
shots = []
for s in spec['shots']:
    t0 = 0.0 if s['b0'] is None else B[s['b0']]
    t1 = end if s['b1'] == 'end' else B[s['b1']]
    f0 = fr(t0); f1 = NF - 1 if s['b1'] == 'end' else fr(t1) - 1
    shots.append(dict(id=s['id'], b0=s['b0'], b1=s['b1'], t0=round(t0, 4), t1=round(t1, 4), f0=f0, f1=f1, frames=f1 - f0 + 1, what=s['what']))
for p, q in zip(shots, shots[1:]): assert p['f1'] + 1 == q['f0'], (p, q)
hits = {}
for k, v in spec['hits'].items():
    hits[k] = [dict(beat=i, t=round(B[i], 4), f=fr(B[i])) for i in v] if isinstance(v, list) else dict(beat=v, t=round(B[v], 4), f=fr(B[v]))
beat_frames = [fr(t) for t in B if t <= end + 1e-6]
json.dump(dict(source_beats=os.path.abspath(beats_p), end_s=end, fps=fps, frames=NF, shots=shots, hits=hits, beat_frames=beat_frames, beat_times=[t for t in B if t <= end + 1e-6]), open(out_p, 'w'), indent=1)
print(f'edl: {len(shots)} shots, {NF} frames ({NF / fps:.3f}s; audio end {end}s), {len(beat_frames)} beats')
for s in shots: print(f"  {s['id']:16s} f{s['f0']:5d}-{s['f1']:5d} ({s['frames']:4d}f)  {s['t0']:7.3f}-{s['t1']:7.3f}s")
