# Reassembly — wwe2k19-moves-pack.tar.gz

Split into 5 pieces of 25,000,000 bytes (last piece shorter) because the GitHub blob API rejects ~99 MB blobs.

```sh
cat wwe2k19-moves-pack.tar.gz.part* > wwe2k19-moves-pack.tar.gz
sha256sum -c wwe2k19-moves-pack.tar.gz.PIECES.sha256
```

Pieces: 5 · total bytes: 123317410 · original size: 123317410
Verify: `sha256sum -c` checks every piece AND the reassembled file (last line of the .PIECES.sha256 file).
