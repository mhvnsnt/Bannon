#!/usr/bin/env python3
"""Fix blank class imports in ZenTools-written UE 5.2 legacy .uasset files.

ZenTools cannot resolve script classes (SkeletalMesh, Texture2D, ...) because
they live in the game's global ScriptObjects container, so it writes blank
(all-None) imports for them. umodel/CUE4Parse then see the export's class as
"None" and skip the object entirely.

This script appends the class names ('/Script/Engine', 'Class', <ClassName>)
to the file's name map, points the export's ClassIndex import at them, and
shifts every header offset after the name map by the growth delta. The .uexp
is untouched: bulk-data offsets inside it are relative to BulkDataStartOffset
(which we shift in the summary), and SerialOffset is adjusted in the export
entry. Safe to re-run: already-fixed files are detected and skipped.
"""
import struct
import sys
import os


def i32(d, o):
    return struct.unpack('<i', d[o:o + 4])[0]


def u32(d, o):
    return struct.unpack('<I', d[o:o + 4])[0]


def i64(d, o):
    return struct.unpack('<q', d[o:o + 8])[0]


def parse_summary(d):
    """Parse the UE 5.2 legacy summary, returning field file-offsets."""
    assert d[0:4] == b'\xc1\x83\x2a\x9e', 'not a legacy .uasset'
    legacy = i32(d, 4)
    assert legacy <= -8, f'expected -8 legacy version, got {legacy}'
    f = {}
    f['total_header_size'] = 28
    ln = i32(d, 32)
    assert ln > 0, 'unexpected unicode package name'
    o = 36 + ln
    o += 4  # PackageFlags
    f['name_count'] = o
    f['name_offset'] = o + 4
    o += 8
    o += 4  # SoftObjectPathsCount
    f['soft_obj_paths_offset'] = o
    o += 4
    o += 8  # GatherableTextDataCount/Offset
    o += 4  # ExportCount
    f['export_offset'] = o
    o += 4
    o += 4  # ImportCount
    f['import_offset'] = o
    o += 4
    f['depends_offset'] = o
    o += 4
    o += 8  # SoftPackageReferencesCount/Offset
    o += 4  # SearchableNamesOffset
    o += 4  # ThumbnailTableOffset
    o += 16  # Guid
    gen_count = i32(d, o)
    o += 4 + 8 * gen_count
    # EngineVersion: 3x uint16 + int32 changelist + FString branch
    o += 6 + 4
    blen = i32(d, o)
    o += 4 + (blen if blen >= 0 else -blen * 2)
    # CompatibleVersion: same shape
    o += 6 + 4
    blen = i32(d, o)
    o += 4 + (blen if blen >= 0 else -blen * 2)
    o += 4  # CompressionFlags
    cc = i32(d, o)
    assert cc == 0, f'compressed chunks not supported (count={cc})'
    o += 4
    o += 4  # PackageSource
    apc = i32(d, o)
    assert apc == 0, f'additional packages not supported (count={apc})'
    o += 4
    f['asset_registry_offset'] = o
    o += 4
    f['bulk_data_start'] = o  # int64
    o += 8
    o += 4  # WorldTileInfoDataOffset
    chc = i32(d, o)
    assert chc == 0, f'chunk ids not supported (count={chc})'
    o += 4
    o += 4  # PreloadDependencyCount
    f['preload_offset'] = o
    o += 4
    o += 4  # NamesReferencedFromExportDataCount
    o += 4  # PayloadTocOffset
    o += 4  # unknown UE5.2 field (always -1 in our files)
    f['data_resource_offset'] = o
    o += 4
    f['summary_end'] = o
    return f


def parse_names(d, name_offset, name_count):
    names = []
    o = name_offset
    for _ in range(name_count):
        ln = i32(d, o)
        o += 4
        if ln < 0:
            s = d[o:o + (-ln) * 2].decode('utf-16-le', 'replace')
            o += (-ln) * 2
        else:
            s = d[o:o + ln - 1].decode('latin1')
            o += ln
        o += 4  # hash (unverified by umodel)
        names.append(s)
    return names, o


def name_entry(s):
    b = s.encode('latin1') + b'\x00'
    return struct.pack('<i', len(b)) + b + struct.pack('<i', 0)


def fix_file(path, class_name):
    with open(path, 'rb') as fh:
        d = bytearray(fh.read())
    f = parse_summary(d)
    name_count = i32(d, f['name_count'])
    name_offset = i32(d, f['name_offset'])
    import_offset = i32(d, f['import_offset'])
    export_offset = i32(d, f['export_offset'])
    total_header = i32(d, f['total_header_size'])
    assert len(d) == total_header, f'{path}: file size {len(d)} != TotalHeaderSize {total_header}'
    assert f['summary_end'] == name_offset, f'{path}: summary end {f["summary_end"]} != NameOffset {name_offset}'
    names, names_end = parse_names(d, name_offset, name_count)
    assert names_end == import_offset, f'{path}: name map end {names_end} != ImportOffset {import_offset}'

    # Export 0: ClassIndex -> class import index
    class_index = i32(d, export_offset)
    assert class_index < 0, f'{path}: ClassIndex {class_index} is not an import'
    imp_idx = -class_index - 1
    imp_off = import_offset + 32 * imp_idx
    obj_name_idx = i32(d, imp_off + 20)
    if names[obj_name_idx] == class_name:
        return f'{os.path.basename(path)}: already fixed ({class_name})'

    # Names to add (reuse existing indices where present)
    want = ['/Script/Engine', 'Class', class_name]
    new_entries = b''
    idx = {}
    for w in want:
        if w in names:
            idx[w] = names.index(w)
    # assign fresh indices in order
    nxt = name_count
    for w in want:
        if w not in names:
            idx[w] = nxt
            nxt += 1
            new_entries += name_entry(w)
    delta = len(new_entries)
    n_new = nxt - name_count

    # Build new file: insert new name entries at end of name map (== import_offset)
    out = bytearray()
    out += d[:import_offset]
    out += new_entries
    out += d[import_offset:]

    def put32(off, val):
        out[off:off + 4] = struct.pack('<i', val)

    def put64(off, val):
        out[off:off + 8] = struct.pack('<q', val)

    # Shift summary offsets (all point at/after the old ImportOffset)
    put32(f['name_count'], name_count + n_new)
    put32(f['soft_obj_paths_offset'], i32(d, f['soft_obj_paths_offset']) + delta)
    put32(f['export_offset'], export_offset + delta)
    put32(f['import_offset'], import_offset + delta)
    put32(f['depends_offset'], i32(d, f['depends_offset']) + delta)
    put32(f['asset_registry_offset'], i32(d, f['asset_registry_offset']) + delta)
    put64(f['bulk_data_start'], i64(d, f['bulk_data_start']) + delta)
    put32(f['preload_offset'], i32(d, f['preload_offset']) + delta)
    dro = i32(d, f['data_resource_offset'])
    if dro >= 0:
        put32(f['data_resource_offset'], dro + delta)
    put32(f['total_header_size'], total_header + delta)

    # Fix the class import (now at shifted offset)
    new_imp_off = import_offset + delta + 32 * imp_idx
    put32(new_imp_off + 0, idx['/Script/Engine'])
    put32(new_imp_off + 4, 0)
    put32(new_imp_off + 8, idx['Class'])
    put32(new_imp_off + 12, 0)
    put32(new_imp_off + 20, idx[class_name])
    put32(new_imp_off + 24, 0)

    # Fix the export's SerialOffset (logical offset incl. TotalHeaderSize)
    new_exp_off = export_offset + delta
    serial_off_pos = new_exp_off + 36
    put64(serial_off_pos, i64(d, export_offset + 36) + delta)

    with open(path, 'wb') as fh:
        fh.write(out)
    return (f'{os.path.basename(path)}: fixed class={class_name} '
            f'(+{n_new} names, +{delta} bytes, import {imp_idx})')


if __name__ == '__main__':
    print(fix_file(sys.argv[1], sys.argv[2]))
