"""2K26 .mcd / 2K15-2K24 .mdl (Visual Concepts MDL) -> parsed model.
Format notes (verified on real 2K26 files + HanleysFramer CakeTools 2K20 MaxScripts):
  MCD! v4 [u32 trailer_off] MDL! [u32 47][u32 1][bbox 6f] ATEXT [size][count][offsets][strings]
  MDL! (2K15-2K24 .mdl): the MDL! section directly, no MCD! wrapper/trailer.
  BONE [size][f32 2.0][f32 0.1][u32 count][records ~33B: u32 flags,u16 idx,u16 parent,6f pos+euler,u8]
  [AtPt] [GtPt] MTL! MBfD LODs HPL! END! ... tail (MOD!/MESH sections, v2)
  MBfD: [u32 modelCount] per model: [u32 shapeIdx][u32 flags][u32 0][u32 -1][bbox 6f]
        [u32 vertCount][u32 attrCount] then attr blocks:
        [3x u32 hashes][u16 semantic][u16 format][u32 type][vertCount * elemSize data]
        then vertCount x u32 zeros, then [0][0x1A]['ENDM'][0]
  LODs: [u32 lodCount=4] per model LOD0: [u32 modelCount if first][u16 idx][u32 idxCount]
        then idxCount indices: u16 normally, u32 when the mesh has >65535 verts
        (u16 cannot address them; misreading a u32 mesh as u16 wraps indices
        AND breaks every later model's LOD entry in the file).
        [u16 indices][footer ... 'ENDM' ...]
Coordinate note: game stores (x, y, z) with Y-up-ish, height along -Y from origin
(bbox y max ~0 at head). Positions are converted to GLB Y-up meters on export.
"""
import struct, json, sys, os

def u32(d,o): return struct.unpack_from('<I', d, o)[0]
def u16(d,o): return struct.unpack_from('<H', d, o)[0]
def i16(d,o): return struct.unpack_from('<h', d, o)[0]
def f32(d,o): return struct.unpack_from('<f', d, o)[0]

ELEM = {'R32':4,'R16':2,'R8':1}
def elem_size(fmt):
    n = 0
    for part in fmt.split('_'):
        base = part.rstrip('0123456789')
        # parts like R32, G32, B32, A32
        sz = None
        for k,v in ELEM.items():
            if part.startswith(k[0]) and part[1:] == k[1:]:
                sz = v; break
        if sz is None:
            # generic: letter + bits
            bits = part[1:]
            sz = int(bits)//8 if bits.isdigit() else 1
        n += sz
    return n

class MCD:
    def __init__(self, path):
        self.path = path
        self.d = open(path,'rb').read()
        d = self.d
        # Two wrappers, same guts: 2K26 .mcd = MCD! header + embedded MDL!
        # section; 2K15-2K24 .mdl = the MDL! section directly (no MCD!
        # wrapper, no trailer). Everything after the MDL! header — ATEXT
        # string table, BONE, MTL!, MBfD, LODs — parses identically EXCEPT
        # the BONE section and the skin palette (see _parse_bones /
        # _parse_skin): .mdl puts the bone count at b+12 with 32B records
        # [u16 idx][i16 parent][6f][u32 flags], and the skin palette field
        # is the 0xFFFF sentinel (full skeleton), not a bone count.
        if d[:4] == b'MCD!':
            self.is_mdl = False
            self.version = u32(d,4)
            self.trailer_off = u32(d,8)
            self.mdl_off = d.find(b'MDL!', 4)
        elif d[:4] == b'MDL!':
            self.is_mdl = True
            self.version = 0  # .mdl has no version field (u32 @4 is the MDL! size)
            self.trailer_off = 0
            self.mdl_off = 0
        else:
            raise AssertionError('not MCD/MDL')
        # String table: ATEXT (5-byte tag) or TEXT (4-byte tag; Iyo Sky attire,
        # arena props). Layout: [tag][u32 size][u32 count][offsets][strings];
        # size covers count+offsets+strings, table ends at off+hdr+size.
        # Validate candidates — a bare find() can land on garbage (a=-1 made
        # the trailer_off read as a 9M string count and ran off EOF).
        self.atext_off, self.atext_size, count, base, self.strtab_end = self._find_strtab()
        hdr = 9 if self.strtab_tag == 'ATEXT' else 8  # tag + size field
        offs_start = self.atext_off + hdr + 4  # past the count field
        offs = [u32(d, offs_start + 4*i) for i in range(count)]
        self.strs = []
        for o in offs:
            e = d.find(b'\x00', base+o)
            self.strs.append(d[base+o:e].decode('ascii','replace'))
        self.bones = self._parse_bones()
        self.chunks = self._walk_chunks()
        self.models = self._parse_mbfd()
        self._parse_lods()

    def _find_strtab(self):
        d = self.d
        cands = []
        i = d.find(b'ATEXT', self.mdl_off)
        while i != -1:
            cands.append((i, 'ATEXT'))
            i = d.find(b'ATEXT', i+1)
        i = d.find(b'TEXT', self.mdl_off)
        while i != -1:
            if d[i-1:i] != b'A':  # not the tail of an ATEXT tag
                cands.append((i, 'TEXT'))
            i = d.find(b'TEXT', i+1)
        cands.sort()
        for off, tag in cands:
            tl = len(tag)
            hdr = tl + 4  # tag + size field
            try:
                size = u32(d, off+tl)
                count = u32(d, off+tl+4)
            except Exception:
                continue
            if not (0 < count <= 200000):
                continue
            if size < 4*count + 4 or off + hdr + size > len(d):
                continue
            offs_start = off + hdr + 4  # past the count field
            base = offs_start + 4*count
            # offsets must be in-range and strings printable
            try:
                o0 = u32(d, offs_start)
                o_last = u32(d, offs_start+4*(count-1))
            except Exception:
                continue
            if o0 >= size or o_last >= size:
                continue
            e = d.find(b'\x00', base+o0)
            if e == -1 or e - (base+o0) > 256:
                continue
            self.strtab_tag = tag
            return off, size, count, base, off + hdr + size
        raise ValueError('no valid ATEXT/TEXT string table found')

    def _parse_bones(self):
        d = self.d
        b = d.find(b'BONE', self.atext_off)
        if b == -1:
            # Boneless file (static arena prop): no skeleton; chunks start
            # right after the string table.
            self.bone_off = -1
            self.bone_end = self.strtab_end
            self.bone_count_hdr = 0
            return []
        self.bone_off = b
        size = u32(d, b+4)
        bend = b + 8 + size
        if self.is_mdl:
            # 2K15-2K24 .mdl BONE section — THREE layouts observed, by game
            # version. Discriminate by EXACT size arithmetic + first-record
            # sanity, NEVER by trusting one offset: Bret WM12 '96 reads
            # 0xFFFF0000 (4.29 BILLION) as the count at b+12, and the old
            # code looped range(4.29B) appending a dict per bone until the
            # OOM killer took the converter down (twice, 2026-11-21).
            #   mdl-32B (2K23 Anderson): count @b+12, 32B recs @b+20
            #     [u16 idx][i16 parent][6f][u32 flags], size == 12+n*32.
            #   mdl-28B (Bret WM12 '96): count @b+8, 28B recs @b+12
            #     [u16 idx][i16 parent][6f], no flags, size == 4+n*28.
            #     Proven: base 130 bones (4+130*28 == 3644), attire 297
            #     (4+297*28 == 8320), idx 0..n-1 in sequence, 0 bad.
            #   mdl-33B (.mcd-style, Titus 2K24): count @b+16, 33B recs
            #     @b+20 [u32 flags][u16 idx][u16 parent][6f][u8] — the
            #     layout the pre-#221 converter read; records must fit.
            layout = None
            for (cnt_off, rec_off, rec_size, size_fn, name) in [
                    (12, 20, 32, lambda n: 12 + n * 32, 'mdl-32B'),
                    (8, 12, 28, lambda n: 4 + n * 28, 'mdl-28B')]:
                n_try = u32(d, b + cnt_off)
                if 0 < n_try <= 10000 and size_fn(n_try) == size \
                        and u16(d, b + rec_off) == 0:
                    layout = (n_try, rec_off, rec_size, name)
                    break
            if layout is None:
                n_try = u32(d, b + 16)
                if 0 < n_try <= 10000 and b + 20 + n_try * 33 <= bend \
                        and u16(d, b + 24) == 0:
                    layout = (n_try, 20, 33, 'mdl-33B')
            if layout is None:
                raise ValueError(
                    '%s: unrecognized .mdl BONE layout (b=%d size=%d '
                    'u32@+8=%d u32@+12=%d u32@+16=%d)'
                    % (self.path, b, size, u32(d, b + 8), u32(d, b + 12),
                       u32(d, b + 16)))
            n, rec_off, rec_size, variant = layout
            self.bone_layout = variant
            # Field offsets within one record, per variant.
            if variant == 'mdl-33B':
                idx_off, par_off, pos_off, rot_off, flags_off = 4, 6, 8, 20, 0
            else:
                idx_off, par_off, pos_off, rot_off, flags_off = 0, 2, 4, 16, \
                    (28 if variant == 'mdl-32B' else None)
            bones = []
            p = b + rec_off
            for i in range(n):
                if p + rec_size > bend:
                    bones.append({'idx': i, 'parent': -1, 'pos': [0,0,0], 'rot': [0,0,0], 'flags': 0, 'missing': True})
                    continue
                idx = u16(d, p + idx_off)
                if idx != i:
                    # resync: search forward up to 96 bytes for a record with idx==i
                    found = None
                    for q in range(p+1, min(p+96, bend-rec_size)):
                        if u16(d, q + idx_off) != i:
                            continue
                        par_try = i16(d, q + par_off)
                        if not (par_try == -1 or 0 <= par_try < n):
                            continue
                        try:
                            fs = [f32(d, q+pos_off+4*k) for k in range(6)]
                            if all(abs(v) < 1e5 for v in fs):
                                found = q; break
                        except Exception:
                            pass
                    if found is None:
                        bones.append({'idx': i, 'parent': -1, 'pos': [0,0,0], 'rot': [0,0,0], 'flags': 0, 'missing': True})
                        continue
                    p = found
                idx = u16(d, p + idx_off)  # re-read after possible resync
                flags = u32(d, p + flags_off) if flags_off is not None else 0
                par = i16(d, p + par_off)
                pos = [f32(d, p+pos_off+4*k) for k in range(3)]
                rot = [f32(d, p+rot_off+4*k) for k in range(3)]
                name = self.strs[idx] if idx < len(self.strs) else f'bone{idx}'
                bones.append({'idx': idx, 'parent': par, 'pos': pos, 'rot': rot, 'flags': flags,
                              'name': name, 'off': p})
                p += rec_size
            self.bone_end = bend
            self.bone_count_hdr = n
            return bones
        n = u32(d, b+16)
        # Sanity guard (same class as the .mdl OOM above): a garbage count
        # here used to loop billions of times appending dicts. Valid files
        # have 0..~500 bones; anything else is a misparse — fail loud.
        if not (0 <= n <= 10000):
            raise ValueError(
                '%s: implausible .mcd BONE count %d (b=%d size=%d)'
                % (self.path, n, b, size))
        bones = []
        # records: 33B [u32 flags][u16 idx][u16 parent][6f][u8], starting b+20
        # resync walk: if idx mismatches, scan forward for expected idx
        p = b + 20
        for i in range(n):
            if p + 33 > bend:
                bones.append({'idx': i, 'parent': -1, 'pos': [0,0,0], 'rot': [0,0,0], 'flags': 0, 'missing': True})
                continue
            idx = u16(d, p+4)
            if idx != i:
                # resync: search forward up to 96 bytes for a record with idx==i
                found = None
                for q in range(p+1, min(p+96, bend-33)):
                    if u16(d, q+4) == i and (u16(d, q+6) < n or u16(d, q+6) == 0xFFFF):
                        # sanity: flags plausible (0xFFFFFFFF or small) and floats finite
                        try:
                            fs = [f32(d, q+8+4*k) for k in range(6)]
                            if all(abs(v) < 1e5 for v in fs):
                                found = q; break
                        except Exception:
                            pass
                if found is None:
                    bones.append({'idx': i, 'parent': -1, 'pos': [0,0,0], 'rot': [0,0,0], 'flags': 0, 'missing': True})
                    continue
                p = found
            idx = u16(d, p+4)  # re-read after possible resync
            flags = u32(d, p)
            par = i16(d, p+6)
            pos = [f32(d, p+8+4*k) for k in range(3)]
            rot = [f32(d, p+20+4*k) for k in range(3)]
            name = self.strs[idx] if idx < len(self.strs) else f'bone{idx}'
            bones.append({'idx': idx, 'parent': par, 'pos': pos, 'rot': rot, 'flags': flags,
                          'name': name, 'off': p})
            p += 33
        self.bone_end = bend
        self.bone_count_hdr = n
        return bones

    def _walk_chunks(self):
        d = self.d
        chunks = {}
        p = self.bone_end
        for _ in range(12):
            if p + 8 > len(d): break
            tag = d[p:p+4].decode('ascii','replace')
            sz = u32(d, p+4)
            chunks[tag] = (p, sz)
            if tag in ('HPL!', 'END!') or sz > len(d): break
            p += 8 + sz
        return chunks

    def _parse_mbfd(self):
        d = self.d
        if 'MBfD' not in self.chunks:
            return []
        p, sz = self.chunks['MBfD']
        content = p + 8
        end = content + sz
        nmodels = u32(d, content)
        models = []
        q = content + 4
        for mi in range(nmodels):
            if q + 48 > end: break
            shape_idx = u32(d, q)
            flags = u32(d, q+4)
            if self.is_mdl:
                # 2K15-2K24 .mdl record: 48B header like .mcd, but NO bbox
                # and NO u32 vert/attr counts. Vert count is the HIGH u16 of
                # u32[9], attr count the HIGH u16 of u32[10]. Proven on
                # SES_HEAD Retro Orton 2K24: M_Head u32[9]=0x0f6040ec ->
                # nv=3936 = LODs maxIdx+1; M_Body -> nv=12726 = LODs
                # maxIdx+1; u32[10]=0x00060000 -> na=6 on both. (u32[2..8]
                # are undocumented per-model fields, not needed here.)
                nv = u16(d, q+38)
                na = u16(d, q+42)
                bbox = [0.0]*6
            else:
                z0 = u32(d, q+8)
                zm1 = u32(d, q+12)
                bbox = [f32(d, q+16+4*k) for k in range(6)]
                nv = u32(d, q+40)
                na = u32(d, q+44)
            name = self.strs[shape_idx] if shape_idx < len(self.strs) else f'model{mi}'
            m = {'index': mi, 'name': name, 'shape_idx': shape_idx, 'flags': flags,
                 'bbox': bbox, 'verts': nv, 'attr_count': na, 'attrs': {}, 'attr_list': [], 'off': q}
            q += 48
            ok = True
            for ai in range(na):
                if q + 20 > end:
                    ok = False; break
                h = [u32(d, q+4*i) for i in range(3)]
                sem_i = u16(d, q+12); fmt_i = u16(d, q+14); typ_i = u32(d, q+16)
                sem = self.strs[sem_i] if sem_i < len(self.strs) else f's{sem_i}'
                fmt = self.strs[fmt_i] if fmt_i < len(self.strs) else f'f{fmt_i}'
                typ = self.strs[typ_i] if typ_i < len(self.strs) else f't{typ_i}'
                if self.is_mdl and sem and sem[0] in 'RGBA' and '_' in sem \
                        and sem.split('_')[0][1:].isdigit():
                    # .mdl POSITION attr carries the FORMAT in the sem slot
                    # (e.g. 'R32_G32_B32') with 'float'/'vector' behind it —
                    # it is always the position attribute. Other .mdl attrs
                    # carry (semantic, format, type) exactly like .mcd.
                    fmt, sem = sem, 'POSITION'
                es = elem_size(fmt)
                data_off = q + 20
                nbytes = nv * es
                if sem == 'R8' or fmt == 'R8':
                    nbytes = ((nv + 3)//4)*4 * es
                ent = {'semantic': sem, 'format': fmt, 'type': typ, 'off': data_off,
                       'elem': es, 'nbytes': nbytes, 'hashes': h}
                m['attr_list'].append(ent)
                m['attrs'].setdefault(sem, ent)
                q = data_off + nbytes
            # skin: trailing block = [u16 pal][u16 N][nv*N u16 idx][nv*N u8 w][nv*4 u8 aux][morphs/footer]
            self._parse_skin(m, q)
            # skip trailing unk block + find ENDM (2K26: trailing >> nv*4)
            endm = d.find(b'ENDM', q, end)
            if endm == -1:
                m['endm_missing'] = True
                models.append(m)
                break
            m['trailing_len'] = endm - q
            s = m.get('skin')
            if s:
                used = 4 + m['verts']*s['influences']*2 + m['verts']*s['influences'] + m['verts']*4
                m['skin_remainder'] = m['trailing_len'] - used
            q = endm + 8  # ENDM + u32 0
            m['end'] = q
            models.append(m)
            if not ok:
                break
        self.mbfd_end = end
        return models

    def _parse_skin(self, m, t0):
        d = self.d
        nv = m['verts']
        try:
            pal = u16(d, t0); n = u16(d, t0+2)
        except Exception:
            return
        if pal == 0xFFFF:
            # 2K15-2K24 .mdl: the palette field is the 0xFFFF sentinel
            # (full skeleton), not a bone count. The index/weight/aux
            # blocks follow the .mcd layout exactly (proven on Karl
            # Anderson 2K23 body: n=8, trailing_len - used == 8B footer).
            # Record the bone count as the palette (informational only —
            # mcd2glb.py remaps skin indices through bone names).
            pal = len(self.bones)
        if n == 0 or n > 16 or pal == 0 or pal > 512:
            m['skin'] = None
            return
        idx_off = t0 + 4
        w_off = idx_off + nv*n*2
        aux_off = w_off + nv*n
        m['skin'] = {'palette': pal, 'influences': n, 'idx_off': idx_off,
                     'w_off': w_off, 'aux_off': aux_off}
        m['skin_remainder'] = None  # filled after ENDM known

    def skin_data(self, m):
        """Return (indices, weights): per-vertex lists of N bone idx + N float weights."""
        s = m.get('skin')
        if not s: return None, None
        d = self.d; nv = m['verts']; n = s['influences']
        idx = [list(struct.unpack_from(f'<{n}H', d, s['idx_off']+2*n*i)) for i in range(nv)]
        w = [[b/255.0 for b in d[s['w_off']+n*i:s['w_off']+n*(i+1)]] for i in range(nv)]
        return idx, w

    def _parse_lods(self):
        d = self.d
        if 'LODs' not in self.chunks:
            return
        p, sz = self.chunks['LODs']
        content = p + 8
        end = content + sz
        lod_count = u32(d, content)
        self.lod_count = lod_count
        q = content + 4
        # Section-aware LOD walk. The LODs chunk is a sequence of per-LOD
        # sections, each headed by a u32 model count, followed by that many
        # model blocks (u16 model index + u32 index count + indices + a
        # footer ending in ENDM + u32 0).
        #   * CHARACTER files hold all models in ONE section with a ~26 B
        #     footer (verified: Chad Gable baseModel — 7 models, section 0).
        #   * CROWD files hold one section per LOD level (6 sections x 2
        #     models for C_00) with footers up to ~10 KB.
        # The old parser assumed a flat layout and scanned for ENDM within
        # 64 bytes, so on crowd files it recovered only model 0's indices
        # and exported the rest NON-INDEXED — and a non-indexed mesh whose
        # vertex count is not divisible by 3 renders as triangle soup
        # (the C_00 head: 953 verts, shattered face + long spikes).
        # The walk is driven by MODELS REMAINING, not by lod_count:
        # character files report lod_count=4 yet store all models in one
        # section, with further LOD levels trailing unparsed — as before.
        # Every model header is validated (index must match its position,
        # index count divisible by 3 and in range) so a mis-parse fails
        # loudly with lod_error instead of silently emitting soup.
        nmodels = len(self.models)
        mi = 0
        first_section = True
        ok = True
        while mi < nmodels and ok:
            if q + 4 > end:
                break
            mc = u32(d, q)
            if mc == 0 or mc > nmodels - mi:
                break
            q += 4
            if first_section:
                self.lod_model_count = mc
                first_section = False
            for _ in range(mc):
                if mi >= nmodels or q + 6 > end:
                    ok = False
                    break
                m = self.models[mi]
                midx = u16(d, q)
                nidx = u32(d, q+2)
                q += 6
                # Indices are u16, EXCEPT meshes with >65535 verts, which use u32
                # (u16 cannot address them). Proven 2026-11-20 on JOEMASHUPS
                # mods: Kendal Grey M_Outfit (69,607 verts) reads maxIdx=65535
                # as u16 but maxIdx=69606 as u32, with all-sane triangle edges;
                # Kelly Kelly M_Gems (151,221 verts) the same. Reading a u32
                # mesh as u16 also under-advances q, breaking every LATER
                # model's LOD entry in the file (they parse with idx=[] and the
                # converter then emits them unindexed, which renders as
                # shredded sequential triangles).
                wide = m['verts'] > 65535
                step = 4 if wide else 2
                if midx != mi or nidx % 3 != 0 or nidx > 10_000_000 or q + step*nidx > end:
                    m['indices'] = []
                    m['lod_error'] = (f'bad LOD header midx={midx} '
                                      f'nidx={nidx} for model {mi} '
                                      f'at {hex(q)}')
                    mi += 1
                    ok = False
                    break
                fmt = f'<{nidx}I' if wide else f'<{nidx}H'
                idx = list(struct.unpack_from(fmt, d, q))
                m['indices'] = idx
                m['index_count'] = nidx
                q += step*nidx
                # footer: scan for ENDM over the REST of the chunk.
                # Character footers are ~26 B; crowd footers run to ~10 KB.
                # The old 64-byte bound is what dropped every crowd model
                # past model 0.
                endm = d.find(b'ENDM', q, end)
                if endm == -1:
                    ok = False
                    break
                q = endm + 8
                mi += 1
        # Any model left without indices gets a recorded error, so the
        # failure is visible (and the gate fails its GLB) instead of
        # silent.
        for m in self.models:
            if m.get('indices') is None and 'lod_error' not in m:
                m['indices'] = []
                m['lod_error'] = 'LODs chunk ended before this model'

    # ---- attribute decoders ----
    def positions(self, m):
        a = m['attrs'].get('POSITION')
        if not a: return None
        nv = m['verts']
        vals = struct.unpack_from(f'<{nv*3}f', self.d, a['off'])
        return [vals[i*3:(i+1)*3] for i in range(nv)]

    def normals(self, m):
        a = m['attrs'].get('NORMAL')
        if not a: return None
        nv = m['verts']
        if a['format'] == 'R32_G32_B32':
            vals = struct.unpack_from(f'<{nv*3}f', self.d, a['off'])
            return [vals[i*3:(i+1)*3] for i in range(nv)]
        if a['format'] == 'R8_G8_B8_A8':
            out = []
            for i in range(nv):
                b = self.d[a['off']+4*i:a['off']+4*i+4]
                out.append(tuple((struct.unpack('b', bytes([x]))[0])/128.0 for x in b[:3]))
            return out
        return None

    def uvs(self, m):
        a = m['attrs'].get('TEXCOORD')
        if not a: return None
        nv = m['verts']
        if a['format'] == 'R32_G32':
            vals = struct.unpack_from(f'<{nv*2}f', self.d, a['off'])
            # RAW V, no flip: 2K stores UVs in DirectX convention (v=0 at
            # top), which is ALREADY glTF convention. The old (u, 1-v) flip
            # put every texture region on the wrong body part (thighs sampled
            # the underwear region, abdomen sampled the hand islands, chest
            # sampled black regions). Proven by the 4-way Blender render
            # test 2026-11-20 (diag/uv-variants/): raw V matches the mod's
            # own reference screenshot; flipped V reproduces every defect
            # Mars reported. See joemashups-wireup/RENDER_FIX_REPORT.md.
            return [(vals[2*i], vals[2*i+1]) for i in range(nv)]
        return None

    def skin(self, m):
        bi = m['attrs'].get('BLENDINDICES'); bw = m['attrs'].get('BLENDWEIGHTS')
        if not bi or not bw: return None, None
        nv = m['verts']
        if bi['format'] == 'R16_G16_B16_A16':
            idx = [struct.unpack_from('<4H', self.d, bi['off']+8*i) for i in range(nv)]
        elif bi['format'] == 'R8_G8_B8_A8':
            idx = [tuple(self.d[bi['off']+4*i:bi['off']+4*i+4]) for i in range(nv)]
        else:
            return None, None
        if bw['format'] == 'R8_G8_B8_A8':
            w = [tuple(x/255.0 for x in self.d[bw['off']+4*i:bw['off']+4*i+4]) for i in range(nv)]
        elif bw['format'] == 'R16_G16_B16_A16':
            w = [tuple(x/65535.0 for x in struct.unpack_from('<4H', self.d, bw['off']+8*i)) for i in range(nv)]
        elif bw['format'] == 'R32_G32_B32_A32':
            w = [struct.unpack_from('<4f', self.d, bw['off']+16*i) for i in range(nv)]
        else:
            return idx, None
        return idx, w

def summary(mcd):
    print(f"{os.path.basename(mcd.path)}: v{mcd.version} strs={len(mcd.strs)} "
          f"bones={len(mcd.bones)} (hdr {mcd.bone_count_hdr}, missing={sum(1 for b in mcd.bones if b.get('missing'))}) "
          f"chunks={list(mcd.chunks)} lod_count={getattr(mcd, 'lod_count', '?')}")
    tot_v = tot_f = 0
    for m in mcd.models:
        idx = m.get('indices', [])
        imax = max(idx) if idx else -1
        tot_v += m['verts']; tot_f += len(idx)//3
        print(f"  [{m['index']}] {m['name']}: verts={m['verts']} idx={len(idx)} tris={len(idx)//3} "
              f"maxIdx={imax} attrs={list(m['attrs'])} flags={m['flags']} "
              f"bbox={[round(x,1) for x in m['bbox']]}")
    print(f"  TOTAL verts={tot_v} tris={tot_f}")

if __name__ == '__main__':
    for f in sys.argv[1:]:
        try:
            summary(MCD(f))
        except Exception as e:
            import traceback; traceback.print_exc()
            print(f"{f}: ERROR {e}")
