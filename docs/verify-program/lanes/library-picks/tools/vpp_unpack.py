#!/usr/bin/env python3
"""VPP v3 (Red Faction: Guerrilla) unpacker — port of Gibbed.Volition PackageFileV3.

Format (all LE):
  Header block 2048 bytes:
    u32 magic 0x51890ACE @0, u32 version=3 @4
    Name 65 ASCII @8, Path 256 ASCII @73, skip 3 @329
    Flags u32 @332 (bit0 Compressed, bit1 Condensed)
    Unknown150 u32 @336, DirectoryCount u32 @340, PackageSize u32 @344
    DirectorySize u32 @348, NamesSize u32 @352
    UncompressedSize u32 @356, CompressedSize u32 @360
    DirectoryPointer/NamesPointer/DataPointer u32 @364/368/372 (runtime addrs, ignored)
  Directory: DirectoryCount x 28-byte entries, section aligned to 2048:
    nameOffset u32, skip 4, offset u32, skip 4 (name hash),
    uncompressedSize u32, compressedSize u32, skip 4
  Names section (null-terminated ASCII strings), aligned to 2048.
  DataOffset = 2048 + align(DirectorySize,2048) + align(NamesSize,2048)
  Entry data at DataOffset + entry.offset, zlib-compressed if Compressed flag
  (not condensed); each entry's stored block aligned to 2048.

Usage:
  vpp_unpack.py list <file.vpp_pc>
  vpp_unpack.py extract <file.vpp_pc> <outdir> [name-substring ...]
  vpp_unpack.py extract-all <file.vpp_pc> <outdir>
"""
import struct, sys, os, zlib

MAGIC = 0x51890ACE

def align(n, a=2048):
    return (n + a - 1) // a * a

class VPP:
    def __init__(self, path):
        self.path = path
        self.f = open(path, 'rb')
        hdr = self.f.read(2048)
        magic, version = struct.unpack_from('<II', hdr, 0)
        assert magic == MAGIC, f'bad magic {magic:08x} (expected {MAGIC:08x})'
        assert version == 3, f'unsupported version {version}'
        self.name = hdr[8:73].split(b'\x00')[0].decode('ascii', 'replace')
        self.pypath = hdr[73:329].split(b'\x00')[0].decode('ascii', 'replace')
        (self.flags, self.unk150, self.dir_count, self.pkg_size,
         self.dir_size, self.names_size, self.unc_size, self.comp_size,
         self.dir_ptr, self.names_ptr, self.data_ptr) = struct.unpack_from('<11I', hdr, 332)
        self.compressed = bool(self.flags & 1)
        self.condensed = bool(self.flags & 2)
        self.dir_off = 2048
        self.names_off = 2048 + align(self.dir_size)
        self.data_off = self.names_off + align(self.names_size)
        # read directory
        self.f.seek(self.dir_off)
        raw = self.f.read(self.dir_size)
        self.f.seek(self.names_off)
        names = self.f.read(self.names_size)
        self.entries = []
        for i in range(self.dir_count):
            name_off, _r, off, _h, unc, comp, _p = struct.unpack_from('<7I', raw, i * 28)
            end = names.find(b'\x00', name_off)
            nm = names[name_off:end].decode('ascii', 'replace')
            self.entries.append(dict(name=nm, offset=off, unc=unc, comp=comp, index=i))
        # Entry.Offset is the offset in the game's virtual/uncompressed address
        # space, NOT the file offset. On disk, entries are stored sequentially
        # (in Offset order), each compressed block padded to 2048 bytes.
        # (Gibbed Unpacker.cs seeks a running dataOffset and ignores Entry.Offset.)
        self._file_off = {}
        run = self.data_off
        for e in sorted(self.entries, key=lambda x: x['offset']):
            self._file_off[e['index']] = run
            step = e['comp'] if self.compressed else e['unc']
            run += align(step)
        self._condensed_data = None
        # NOTE: RFG's zlib streams are Z_SYNC_FLUSH-terminated (they end with
        # the 00 00 FF FF sync marker, no final block, no Adler-32), so the
        # one-shot zlib.decompress() raises "incomplete or truncated stream"
        # even though ALL the data is produced. decompressobj() yields the
        # full output with eof=False; verify by length instead.
        if self.condensed and self.compressed:
            self.f.seek(self.data_off)
            d = zlib.decompressobj()
            self._condensed_data = d.decompress(self.f.read(self.comp_size))
            assert len(self._condensed_data) == self.unc_size

    def read_entry(self, e):
        if self._condensed_data is not None:
            return self._condensed_data[e['offset']:e['offset'] + e['unc']]
        self.f.seek(self._file_off[e['index']])
        blob = self.f.read(e['comp'] if self.compressed else e['unc'])
        if self.compressed:
            d = zlib.decompressobj()
            data = d.decompress(blob)
            assert len(data) == e['unc'], f"{e['name']}: got {len(data)} want {e['unc']}"
            return data
        return blob

    def close(self):
        self.f.close()

def main():
    cmd = sys.argv[1]
    v = VPP(sys.argv[2])
    print(f"{v.path}: name={v.name!r} path={v.pypath!r} flags={v.flags} "
          f"compressed={v.compressed} condensed={v.condensed}")
    print(f"  entries={v.dir_count} pkg_size={v.pkg_size} dir_size={v.dir_size} "
          f"names_size={v.names_size} unc_size={v.unc_size} comp_size={v.comp_size}")
    print(f"  data_off={v.data_off} (0x{v.data_off:x})")
    if cmd == 'list':
        for e in v.entries:
            print(f"  [{e['index']:5d}] off={e['offset']:10d} unc={e['unc']:10d} "
                  f"comp={e['comp']:10d} {e['name']}")
    elif cmd == 'extract':
        outdir = sys.argv[3]
        filters = sys.argv[4:]
        os.makedirs(outdir, exist_ok=True)
        n = 0
        for e in v.entries:
            if filters and not any(f in e['name'] for f in filters):
                continue
            data = v.read_entry(e)
            outp = os.path.join(outdir, e['name'].replace('\\', '/'))
            os.makedirs(os.path.dirname(outp) or outdir, exist_ok=True)
            with open(outp, 'wb') as o:
                o.write(data)
            n += 1
        print(f"extracted {n} files to {outdir}")
    elif cmd == 'extract-all':
        outdir = sys.argv[3]
        os.makedirs(outdir, exist_ok=True)
        for i, e in enumerate(v.entries):
            data = v.read_entry(e)
            outp = os.path.join(outdir, e['name'].replace('\\', '/'))
            os.makedirs(os.path.dirname(outp) or outdir, exist_ok=True)
            with open(outp, 'wb') as o:
                o.write(data)
            if (i + 1) % 200 == 0:
                print(f"  {i+1}/{len(v.entries)}")
        print(f"extracted {len(v.entries)} files to {outdir}")
    v.close()

if __name__ == '__main__':
    main()
