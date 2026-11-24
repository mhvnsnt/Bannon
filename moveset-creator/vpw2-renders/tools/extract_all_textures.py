"""Extract all VPW2 CI textures (DB-listed palettes) to textures/ as PNGs.
Uses the recovered .pyc modules: vpw2ft (ROM file table) + extract_game_textures
(decode_ci/write_png). Output: textures/<cat>/tex_<TEXFID>_pal_<PALFID>.png"""
import os, re, sys
sys.path.insert(0, "/home/hatch/workspace/creator-vpw2-renders/tools")
import vpw2ft
import extract_game_textures as egt

DB = "/home/hatch/workspace/creator-vpw2-renders/tools/VPW2-FileTableDB.txt"
OUT = "/home/hatch/workspace/creator-vpw2-renders/textures"

def cat_of(label):
    m = re.search(r'\[([^\]]*)\]', label or '')
    if m:
        return m.group(1).strip().lower().replace(' ', '_')
    return 'unlabeled'

def main():
    # parse DB: fid -> (type, label, palette fid)
    texs = {}  # tex fid -> (pal fid, label, is_ci4)
    pals = {}
    with open(DB) as f:
        for line in f:
            line = line.strip()
            if not line or line.startswith('#'):
                continue
            m = re.match(r'([0-9A-Fa-f]+)=([^;]*);(.*)$', line)
            if not m:
                continue
            fid = int(m.group(1), 16)
            typ = m.group(2)
            label = m.group(3)
            if typ in ('Ci4Texture', 'Ci8Texture'):
                pm = re.search(r'p:([0-9A-Fa-f]+)', label)
                pal = int(pm.group(1), 16) if pm else None
                texs[fid] = (pal, label, typ == 'Ci4Texture')
    print(f"{len(texs)} textures in DB")
    data = vpw2ft.load_rom()
    ft = vpw2ft.FileTable(data)
    n_ok = n_skip = n_fail = 0
    for tfid, (pfid, label, ci4) in sorted(texs.items()):
        if pfid is None:
            n_skip += 1
            continue
        cat = cat_of(label)
        sub = os.path.join(OUT, cat)
        os.makedirs(sub, exist_ok=True)
        path = os.path.join(sub, f"tex_{tfid:04X}_pal_{pfid:04X}.png")
        if os.path.exists(path):
            n_ok += 1
            continue
        try:
            w, h, rgba = egt.decode_ci(ft, tfid, pfid, ci4)
            egt.write_png(path, w, h, rgba)
            n_ok += 1
        except Exception as e:
            n_fail += 1
            if n_fail <= 10:
                print(f"FAIL {tfid:04X} pal {pfid:04X}: {e}")
    print(f"textures: ok={n_ok} skipped(no palette)={n_skip} failed={n_fail}")

if __name__ == '__main__':
    main()
