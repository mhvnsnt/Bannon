# 2K26 crowd head textures (real, from bakedfile01.cak)

64 head textures for the 14 2K26 Audience bodies (Child_00–02, Female_00–03,
Man_00–06): every body's `_h0` color + normal, most `_h1`, and Man_00–06 `_h2`.
Extracted 2026-11-21 from `bakedfile01.cak` (FitGirl repack, fg-01.bin) via
AuroraCakHelper + Oodle, 64/64 OK. These are the exact files C_00's `.mtls`
references (`c_00_h0_color`, `c_00_h0_nrm`) — the face Mars ordered after the
flat-headed C_00 seated render.

**Format:** headerless raw BC blocks, mip 0 first, full mip chain in file.
These are NOT valid standalone .dds files (no header).

- `_color` = **BC1** 512x512 (174,776 B). Decode with
  `tools/crowd/bc_decode.py` (`decode_bc1`).
- `_nrm` = **BC7** 512x512 (349,552 B). NOT BC5 — the ring lane's BC5 proof
  is for ring normals only; BC1/BC3/BC5 all give pure noise on crowd `_nrm`,
  and a BC5-decoded normal map speckles the whole head in render. Decode
  with texconv (DirectXTex, ships in AudienceLab_1.1.0.zip): first wrap
  the raw file with `tools/crowd/dds_wrap.py` (DX10 BC7 header), then
  `texconv -f R8G8B8A8_UNORM -ft png`. All 32 files verified coherent
  (eye-checked C_00 + M_00). G channel is flipped for glTF on embed.
  NOTE: the BC7 stores X in R, Y in G, and a NON-normal scalar in B
  (measured B ~110 across the face front, where a real Z would be ~255
  — B is flat-ish per material, likely AO/cavity). Using B as Z points
  the normals backward and blacks out the face in render. Z must be
  RECONSTRUCTED from X/Y (`sqrt(1-x^2-y^2)`, B discarded) — this is
  what `tools/crowd/apply_head_texture.py` does.

**Applied so far:** C_00 only (`assets/reference/wwe2k26/glb/audience/
C_00_textured.glb` — head material `c_00_h0` now carries the real face +
normal map). Apply others with `tools/crowd/apply_head_texture.py`
(`--nrm` takes the texconv-decoded PNG). The other 13 bodies' heads are
in hand here, ready to apply when those bodies land.

**Still missing:** the other 103 of the 167 known `_h0/_h1/_h2` paths —
`_jap` / `_mex` regional variants and a few h1/h2 pairs — which live in
other CAKs, not bf01. The 2K22 `bakedfile00.cak` catalog lists 121 head
textures as a fallback (needs a DepotDownloader pull; the VM copy was
swept after the alt-sources push).
