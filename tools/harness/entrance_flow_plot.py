# plot_flow.py <sampler.json> <out.png> <title> — z position of each wrestler over time, from in-page samples.
# stage deck z=-10.7, apron edge z=-2.75, near ropes z=-2.2, ring centre 0. Held = behind-the-curtain hold.
import sys, json
import matplotlib; matplotlib.use('Agg')
import matplotlib.pyplot as plt
T = json.load(open(sys.argv[1])); out = sys.argv[2]; title = sys.argv[3]
t0 = next((t['t'] for t in T if t['gs'] == 'fight'), T[0]['t'])
fig, ax = plt.subplots(2, 1, figsize=(12, 7), sharex=True, gridspec_kw={'height_ratios': [3, 1]})
cols = {'BANNON': '#e8822a', 'VIPER': '#29a3e0'}
for name, c in cols.items():
    xs, zs, hx, hz, ix, iz = [], [], [], [], [], []
    for t in T:
        f = next((f for f in t['f'] if f['n'] == name), None)
        if not f: continue
        tt = t['t'] - t0; xs.append(tt); zs.append(f['z'])
        if f['hold']: hx.append(tt); hz.append(f['z'])
        if f['vis'] is False: ix.append(tt); iz.append(f['z'])
    ax[0].plot(xs, zs, '-', color=c, lw=2, label=name + ' z')
    ax[0].plot(hx, hz, 's', color=c, ms=5, mfc='none', label=name + ' HELD (waiting)')
    ax[0].plot(ix, iz, 'x', color='red', ms=6, label=name + ' INVISIBLE' if ix else None)
    xx = [t['t'] - t0 for t in T for f in t['f'] if f['n'] == name]
    ax[1].plot(xx, [f['x'] for t in T for f in t['f'] if f['n'] == name], '-', color=c, lw=2, label=name + ' x')
for y, lab in [(-10.7, 'stage'), (-2.75, 'apron edge'), (-2.2, 'near ropes'), (0, 'ring centre')]:
    ax[0].axhline(y, color='#888', lw=0.7, ls=':'); ax[0].text(ax[0].get_xlim()[0], y + 0.15, lab, fontsize=8, color='#555')
last = None
for t in T:
    a = t['ann']
    if a != last and a in ('RING THE BELL', 'FIGHT'):
        ax[0].axvline(t['t'] - t0, color='green' if a == 'RING THE BELL' else '#0a0', lw=1.2, ls='--')
        ax[0].text(t['t'] - t0, 0.6, a, rotation=90, fontsize=8, color='green', va='bottom')
    last = a
ax[0].axvline(0, color='k', lw=1); ax[0].text(0, -12.8, ' FIGHT pressed', fontsize=8)
ax[0].set_ylabel('z (m)  stage → ring'); ax[0].legend(fontsize=7, loc='lower right', ncol=2); ax[0].set_title(title)
ax[1].set_ylabel('x (m)'); ax[1].set_xlabel('seconds since FIGHT pressed (negative = character select)'); ax[1].legend(fontsize=7)
ax[0].set_ylim(-14, 1.5)
plt.tight_layout(); plt.savefig(out, dpi=90); print(out)
