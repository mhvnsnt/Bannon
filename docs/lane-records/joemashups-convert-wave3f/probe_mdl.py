import resource, sys, os
resource.setrlimit(resource.RLIMIT_AS, (3*1024**3, 3*1024**3))
import mcd

def rss():
    return resource.getrusage(resource.RUSAGE_SELF).ru_maxrss // 1024

path = sys.argv[1]
print("file:", path, os.path.getsize(path), "bytes", flush=True)
m = object.__new__(mcd.MCD)
m.path = path
m.d = open(path, 'rb').read()
d = m.d
m.is_mdl = True
m.version = 0
m.trailer_off = 0
m.mdl_off = 0
print("strtab...", flush=True)
m.atext_off, m.atext_size, count, base, m.strtab_end = m._find_strtab()
print(f"  atext_off={m.atext_off} size={m.atext_size} count={count} strtab_end={m.strtab_end} tag={m.strtab_tag} rss={rss()}MB", flush=True)
hdr = 9 if m.strtab_tag == 'ATEXT' else 8
offs_start = m.atext_off + hdr + 4
offs = [mcd.u32(d, offs_start + 4*i) for i in range(count)]
m.strs = []
for o in offs:
    e = d.find(b'\x00', base+o)
    m.strs.append(d[base+o:e].decode('ascii','replace'))
print(f"  strs={len(m.strs)} rss={rss()}MB", flush=True)
print("bones...", flush=True)
m.bones = m._parse_bones()
print(f"  bones={len(m.bones)} bone_count_hdr={m.bone_count_hdr} bone_end={m.bone_end} rss={rss()}MB", flush=True)
print("chunks...", flush=True)
m.chunks = m._walk_chunks()
print(f"  chunks={ {k: (v[0], v[1]) for k, v in m.chunks.items()} } rss={rss()}MB", flush=True)
print("mbfd...", flush=True)
m.models = m._parse_mbfd()
print(f"  models={len(m.models)} rss={rss()}MB", flush=True)
for i, mm in enumerate(m.models):
    print(f"  model[{i}]: { {k: v for k, v in mm.items() if k not in ('lods',)} }", flush=True)
print("lods...", flush=True)
m._parse_lods()
print(f"  lods done rss={rss()}MB", flush=True)
for i, mm in enumerate(m.models):
    for j, lod in enumerate(mm.get('lods', [])):
        print(f"  model[{i}] lod[{j}]: keys={list(lod.keys())}", flush=True)
print("PROBE OK", flush=True)
