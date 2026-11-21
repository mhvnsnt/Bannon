# Reassembly — entrance-orig.zip

Split into 23 pieces of 25,000,000 bytes (last piece shorter) because the GitHub blob API rejects ~99 MB blobs.

```sh
cat entrance-orig.zip.part* > entrance-orig.zip
sha256sum -c entrance-orig.zip.PIECES.sha256
```

Pieces: 23 · total bytes: 567318331 · original size: 567318331
Verify: `sha256sum -c` checks every piece AND the reassembled file (last line of the .PIECES.sha256 file).
