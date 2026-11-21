# W5b converter batch plan (prep, IA-independent)
Source of truth: W5a REMAINDER.json j4_catalog_check + chunk_1_scope.
Converter: western-heart customization/tools/ (from merged PR #411):
  convert_defjam_o.py + eagl_shps.py + eagl_refpack.py
Existing J4 catalog: western-heart customization/parts-converted/defjam/CATALOG.json
  2624 entries == wrestling-game caw .o set; status: converted 1201,
  compiled_variant 654, no_valid_refpack_record 767, pose_palette_only 2.
Chunk-1 archives (912 entries): SHOPS 52, V2TA 313, V2WP 212, V2CM 128,
  PROPS 41, TROPHIES 41, FEPOSES 18, V2GA 21, BLINGFX 2, DECALFX 1,
  V2IP_CIN 56, V2BG_CIN 27.
Applicability rule: converter applies ONLY to EAGL .o parts (and .ssh SHPS
  companions where the J4 path already handles them). Non-.o entries
  (textures .ssh-only sets, .xml, .dat, cinema/audio payloads) are
  extracted + cataloged as raw entries, NOT forced through the converter;
  catalog status records the honest per-file outcome using the existing
  status vocabulary (converted / compiled_variant /
  no_valid_refpack_record / pose_palette_only / raw_not_applicable).
Plan per archive-group PR (wrestling-game extraction + western-heart
  catalog extension kept 1:1 catalog<->disk):
  G1 small: BLINGFX, DECALFX, FEPOSES, V2GA (42)
  G2 mid:   V2BG_CIN, TROPHIES, PROPS, SHOPS, V2IP_CIN (217)
  G3 large: V2CM, V2WP, V2TA (653)
Store-first: extract per-archive via Range (never stage full ISO),
  push archive group, verify via gh blob/tree API, then clear local.
