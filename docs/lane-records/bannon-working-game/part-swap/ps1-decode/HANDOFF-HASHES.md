# BODY_MORPH HASH HANDOFF — for the (k2) bf03 lane and the full-pull bf100/fg-02 work

Lane PS-1, 2026-11-23. 144 unresolved u64 hashes from the 2K26 CAS body-morph system.
Each hash is most likely the FNV-1a-64 of the lowercase native path of the file that
holds that morph target's geometry (proven: the CAK catalog hash IS FNV-1a-64 of the
lowercase native path — PS-1 REPORT.md section 4). Match procedure: compute the catalog hash
for every entry in a newly produced CAK catalog and look these values up directly.
Both byte orientations were already checked against bf01/bf02/bf03/bf50/bf52 — 0 hits.

## How to use
1. When a new CAK catalog lands (bf100, fg-02, bf04-bf99, bf03 re-extract), load its
   entries and compare each entry hash field against the list below (exact string match).
2. On a hit, extract that entry and hand the file to the PS-4 lane with the
   region + channel index from the Source column.
3. If a catalog has NO hash field, compute FNV-1a-64(lowercase(nativeName)) per entry
   and compare. (FNV-1a-64: offset 0xcbf29ce484222325, prime 0x100000001b3.)
4. Do NOT re-run the 57,788-candidate name brute force — PS-1 already did (0 hits).
   New candidates should come from real catalog paths, not guesses.

## Status by CAK (proven by PS-1)
- bakedfile01 (41,298 entries): 0 hits. Only morph files are the 25 pointer files.
- bakedfile02 (197 entries): 0 hits.
- bakedfile03 (full 7,800-entry catalog): 0 hits, 0 morph-named entries. (k2) lane:
  extraction will NOT resolve these hashes — the catalog already lists every bf03 file.
- bakedfile50 (89), bakedfile52 (2,515): 0 hits.
- jtable f13 hashes (14,404 catalog + 165 BODY/HEAD_TYPE): 0 hits.
- bf100 / fg-02 / bf04-bf99 (except 50/52): NO LOCAL CATALOG — the remaining candidates.

## The 144 hashes

| Hash (u64, big-endian hex) | Source | Region | Channel (f2-2) |
|---|---|---|---|
| `a964d82c74c9944f` | Arms/Arms_00000.jsfb[0] | Arms | 0 |
| `a262bc439e36b62d` | Arms/Arms_00000.jsfb[1] | Arms | 1 |
| `0e0ca03765984d9c` | Arms/Arms_00000.jsfb[2] | Arms | 2 |
| `9b1752bfc7d4dce2` | Arms/Arms_00000.jsfb[3] | Arms | 3 |
| `beb987c8cbb99030` | Arms/Arms_00000.jsfb[4] | Arms | 4 |
| `c478af7f74a9c7c2` | Arms/Arms_00000.jsfb[5] | Arms | 5 |
| `37d0870213dc1201` | Arms/Arms_00000.jsfb[6] | Arms | 6 |
| `b14ea33f62aa101b` | Arms/Arms_00000.jsfb[7] | Arms | 7 |
| `6129b6d5a6b4cea5` | Arms/Arms_00000.jsfb[8] | Arms | 8 |
| `9a6cfccac8112860` | Arms/Arms_00000.jsfb[9] | Arms | 9 |
| `6536565361137e21` | Arms_Lower/Arms_Lower_00000.jsfb[0] | Arms_Lower | 0 |
| `cb9da579b9a90a3b` | Arms_Lower/Arms_Lower_00000.jsfb[1] | Arms_Lower | 1 |
| `bb8c31de7a980586` | Arms_Lower/Arms_Lower_00000.jsfb[2] | Arms_Lower | 2 |
| `7c8f12f2dc4ab5e8` | Arms_Lower/Arms_Lower_00000.jsfb[3] | Arms_Lower | 3 |
| `9e44632e8d26dcea` | Arms_Lower/Arms_Lower_00000.jsfb[4] | Arms_Lower | 4 |
| `9e6a2f589598edf8` | Arms_Lower/Arms_Lower_00000.jsfb[5] | Arms_Lower | 5 |
| `7392d460f374136b` | Arms_Lower/Arms_Lower_00000.jsfb[6] | Arms_Lower | 6 |
| `6b2e64bdfc75d971` | Arms_Lower/Arms_Lower_00000.jsfb[7] | Arms_Lower | 7 |
| `6dce73095b9cbe77` | Arms_Lower/Arms_Lower_00000.jsfb[8] | Arms_Lower | 8 |
| `f470fd3a78efed42` | Arms_Lower/Arms_Lower_00000.jsfb[9] | Arms_Lower | 9 |
| `720f7f267399451c` | Arms_Upper/Arms_Upper_00000.jsfb[0] | Arms_Upper | 0 |
| `f652305b75c13006` | Arms_Upper/Arms_Upper_00000.jsfb[1] | Arms_Upper | 1 |
| `4a329fd0103c799d` | Arms_Upper/Arms_Upper_00000.jsfb[2] | Arms_Upper | 2 |
| `97f84dbe02d1c94f` | Arms_Upper/Arms_Upper_00000.jsfb[3] | Arms_Upper | 3 |
| `90f631d52c3eeb2d` | Arms_Upper/Arms_Upper_00000.jsfb[4] | Arms_Upper | 4 |
| `382320737f46c27f` | Arms_Upper/Arms_Upper_00000.jsfb[5] | Arms_Upper | 5 |
| `53d327835cded866` | Arms_Upper/Arms_Upper_00000.jsfb[6] | Arms_Upper | 6 |
| `2ef22948adf2137c` | Arms_Upper/Arms_Upper_00000.jsfb[7] | Arms_Upper | 7 |
| `09bc459866efb67e` | Arms_Upper/Arms_Upper_00000.jsfb[8] | Arms_Upper | 8 |
| `d18ae7c3d81e5657` | Arms_Upper/Arms_Upper_00000.jsfb[9] | Arms_Upper | 9 |
| `da9a8a72a619aadb` | Back/Back_00000.jsfb[0] | Back | 0 |
| `17cb9b20d1ec96c1` | Back/Back_00000.jsfb[1] | Back | 1 |
| `53d356a64d9da798` | Back/Back_00000.jsfb[2] | Back | 2 |
| `1760d02d994034fe` | Back/Back_00000.jsfb[3] | Back | 3 |
| `73dc103144fe6c24` | Back/Back_00000.jsfb[4] | Back | 4 |
| `a41c6b4a2ceffcae` | Back/Back_00000.jsfb[5] | Back | 5 |
| `c064adc0fa9d38fd` | Back/Back_00000.jsfb[6] | Back | 6 |
| `8b7b559a18e34e3f` | Back/Back_00000.jsfb[7] | Back | 7 |
| `6976c83923033e41` | Back/Back_00000.jsfb[8] | Back | 8 |
| `239d89a6f670eaa4` | Back/Back_00000.jsfb[9] | Back | 9 |
| `e10a3e473093c811` | Buttocks/Buttocks_00000.jsfb[0] | Buttocks | 0 |
| `e637e16d7b64b20b` | Buttocks/Buttocks_00000.jsfb[1] | Buttocks | 1 |
| `b413b572322ea436` | Buttocks/Buttocks_00000.jsfb[2] | Buttocks | 2 |
| `cf6396e40ccf4598` | Buttocks/Buttocks_00000.jsfb[3] | Buttocks | 3 |
| `8eaefb238859c7ba` | Buttocks/Buttocks_00000.jsfb[4] | Buttocks | 4 |
| `c50c43bc32d29a08` | Buttocks/Buttocks_00000.jsfb[5] | Buttocks | 5 |
| `6ce910c3f21ba43b` | Buttocks/Buttocks_00000.jsfb[6] | Buttocks | 6 |
| `0681c19d99861821` | Buttocks/Buttocks_00000.jsfb[7] | Buttocks | 7 |
| `334d3184312ad9c7` | Buttocks/Buttocks_00000.jsfb[8] | Buttocks | 8 |
| `a7d5a9630461d6d2` | Buttocks/Buttocks_00000.jsfb[9] | Buttocks | 9 |
| `43cec922909e0917` | Chest/Chest_00000.jsfb[0] | Chest | 0 |
| `76712275d838d4c5` | Chest/Chest_00000.jsfb[1] | Chest | 1 |
| `76636df2126fe8a4` | Chest/Chest_00000.jsfb[2] | Chest | 2 |
| `9bc05f69c291762a` | Chest/Chest_00000.jsfb[3] | Chest | 3 |
| `bd3a2747a2ec6128` | Chest/Chest_00000.jsfb[4] | Chest | 4 |
| `2a2649630a46063a` | Chest/Chest_00000.jsfb[5] | Chest | 5 |
| `0cc9989c223c2209` | Chest/Chest_00000.jsfb[6] | Chest | 6 |
| `6723e20c482bd333` | Chest/Chest_00000.jsfb[7] | Chest | 7 |
| `88b5cd9013d0d15d` | Chest/Chest_00000.jsfb[8] | Chest | 8 |
| `0bf0780e1c7a0ac8` | Chest/Chest_00000.jsfb[9] | Chest | 9 |
| `5c401b5eb82a5571` | Legs/Legs_00000.jsfb[0] | Legs | 0 |
| `64a48b01af288f6b` | Legs/Legs_00000.jsfb[1] | Legs | 1 |
| `85ef410b79dd9056` | Legs/Legs_00000.jsfb[2] | Legs | 2 |
| `66e13a122397b578` | Legs/Legs_00000.jsfb[3] | Legs | 3 |
| `188c8439e1406d9a` | Legs/Legs_00000.jsfb[4] | Legs | 4 |
| `833a24e6b2a228a8` | Legs/Legs_00000.jsfb[5] | Legs | 5 |
| `aeda02a4d380439b` | Legs/Legs_00000.jsfb[6] | Legs | 6 |
| `355be66784b24581` | Legs/Legs_00000.jsfb[7] | Legs | 7 |
| `263e53fdf6bcf2e7` | Legs/Legs_00000.jsfb[8] | Legs | 8 |
| `ed1f63535c0e60f2` | Legs/Legs_00000.jsfb[9] | Legs | 9 |
| `81de2c1735e5d033` | Legs_Lower/Legs_Lower_00000.jsfb[0] | Legs_Lower | 0 |
| `2783e2a70ff61f09` | Legs_Lower/Legs_Lower_00000.jsfb[1] | Legs_Lower | 1 |
| `900afce0d0c27470` | Legs_Lower/Legs_Lower_00000.jsfb[2] | Legs_Lower | 2 |
| `c1a9d1bab5bc2176` | Legs_Lower/Legs_Lower_00000.jsfb[3] | Legs_Lower | 3 |
| `9655d78a1709c72c` | Legs_Lower/Legs_Lower_00000.jsfb[4] | Legs_Lower | 4 |
| `ce945df2fc49d456` | Legs_Lower/Legs_Lower_00000.jsfb[5] | Legs_Lower | 5 |
| `fe2969e630239d75` | Legs_Lower/Legs_Lower_00000.jsfb[6] | Legs_Lower | 6 |
| `abcd024227006f67` | Legs_Lower/Legs_Lower_00000.jsfb[7] | Legs_Lower | 7 |
| `b63e0f08071b1ae9` | Legs_Lower/Legs_Lower_00000.jsfb[8] | Legs_Lower | 8 |
| `acff48cac0b5d97c` | Legs_Lower/Legs_Lower_00000.jsfb[9] | Legs_Lower | 9 |
| `fc1de0d2dff53b16` | Legs_Upper/Legs_Upper_00000.jsfb[0] | Legs_Upper | 0 |
| `aac3289ff532464c` | Legs_Upper/Legs_Upper_00000.jsfb[1] | Legs_Upper | 1 |
| `ef34ed24a433ccef` | Legs_Upper/Legs_Upper_00000.jsfb[2] | Legs_Upper | 2 |
| `1b957930f53baf25` | Legs_Upper/Legs_Upper_00000.jsfb[3] | Legs_Upper | 3 |
| `ee5b4a56150c9b77` | Legs_Upper/Legs_Upper_00000.jsfb[4] | Legs_Upper | 4 |
| `51a94bd818dfa965` | Legs_Upper/Legs_Upper_00000.jsfb[5] | Legs_Upper | 5 |
| `5236fa69726a7c08` | Legs_Upper/Legs_Upper_00000.jsfb[6] | Legs_Upper | 6 |
| `7f9bf96a88c3018a` | Legs_Upper/Legs_Upper_00000.jsfb[7] | Legs_Upper | 7 |
| `d0e48695e2305298` | Legs_Upper/Legs_Upper_00000.jsfb[8] | Legs_Upper | 8 |
| `fa7d5cf1507268e9` | Legs_Upper/Legs_Upper_00000.jsfb[9] | Legs_Upper | 9 |
| `c4ca1d65a653417b` | Neck/Neck_00000.jsfb[0] | Neck | 0 |
| `639bc5345e739461` | Neck/Neck_00000.jsfb[1] | Neck | 1 |
| `6f812517dfdb1578` | Neck/Neck_00000.jsfb[2] | Neck | 2 |
| `a23d6c19e31c031e` | Neck/Neck_00000.jsfb[3] | Neck | 3 |
| `77279981e3dadf44` | Neck/Neck_00000.jsfb[4] | Neck | 4 |
| `18900e1271878b0e` | Neck/Neck_00000.jsfb[5] | Neck | 5 |
| `4a430b337ba77f1d` | Neck/Neck_00000.jsfb[6] | Neck | 6 |
| `7911dfee448f755f` | Neck/Neck_00000.jsfb[7] | Neck | 7 |
| `ad00e867aee138a1` | Neck/Neck_00000.jsfb[8] | Neck | 8 |
| `16aa246e7470a884` | Neck/Neck_00000.jsfb[9] | Neck | 9 |
| `48ab02dbbe3a3fbb` | Shoulders/Shoulders_00000.jsfb[0] | Shoulders | 0 |
| `e243b3b565a4b3a1` | Shoulders/Shoulders_00000.jsfb[1] | Shoulders | 1 |
| `88f491ba8bbf30b8` | Shoulders/Shoulders_00000.jsfb[2] | Shoulders | 2 |
| `6292a529126ed75e` | Shoulders/Shoulders_00000.jsfb[3] | Shoulders | 3 |
| `72c2ff49612a5a84` | Shoulders/Shoulders_00000.jsfb[4] | Shoulders | 4 |
| `4805d2141a5cc64e` | Shoulders/Shoulders_00000.jsfb[5] | Shoulders | 5 |
| `1f09f16e4b1d935d` | Shoulders/Shoulders_00000.jsfb[6] | Shoulders | 6 |
| `7fcb3bb2ce6d959f` | Shoulders/Shoulders_00000.jsfb[7] | Shoulders | 7 |
| `d0de68ee8c981be1` | Shoulders/Shoulders_00000.jsfb[8] | Shoulders | 8 |
| `8cf0d4bca9f907c4` | Shoulders/Shoulders_00000.jsfb[9] | Shoulders | 9 |
| `6c18de580d16e38b` | Stomach/Stomach_00000.jsfb[0] | Stomach | 0 |
| `66eb3b31c245f991` | Stomach/Stomach_00000.jsfb[1] | Stomach | 1 |
| `79a808d7e81af088` | Stomach/Stomach_00000.jsfb[2] | Stomach | 2 |
| `22c9ebe6e6513bee` | Stomach/Stomach_00000.jsfb[3] | Stomach | 3 |
| `0d7afe962f8060f4` | Stomach/Stomach_00000.jsfb[4] | Stomach | 4 |
| `3b68edbc4cb834fe` | Stomach/Stomach_00000.jsfb[5] | Stomach | 5 |
| `ff59f2452e68238d` | Stomach/Stomach_00000.jsfb[6] | Stomach | 6 |
| `ae12fe8519013baf` | Stomach/Stomach_00000.jsfb[7] | Stomach | 7 |
| `a912e6065527d9d1` | Stomach/Stomach_00000.jsfb[8] | Stomach | 8 |
| `78076fd701918ef4` | Stomach/Stomach_00000.jsfb[9] | Stomach | 9 |
| `9236e3efc0887381` | BodyMorphTypes rec10[1] | BodyMorphTypes | -- |
| `2cc7b3f3dafb80be` | BodyMorphTypes rec10[2] | BodyMorphTypes | -- |
| `4a4cc76df82a94d9` | BodyMorphTypes rec11[1] | BodyMorphTypes | -- |
| `43b176e59912c476` | BodyMorphTypes rec11[2] | BodyMorphTypes | -- |
| `26fe369a893e1015` | BodyMorphTypes rec12[1] | BodyMorphTypes | -- |
| `9a1f9ea71f3c1bc2` | BodyMorphTypes rec12[2] | BodyMorphTypes | -- |
| `4fb567adfda11f35` | BodyMorphTypes rec1[1] | BodyMorphTypes | -- |
| `c5270027dbcd1362` | BodyMorphTypes rec1[2] | BodyMorphTypes | -- |
| `64995a7b9bb538eb` | BodyMorphTypes rec2[1] | BodyMorphTypes | -- |
| `5fc484a17e04d790` | BodyMorphTypes rec2[2] | BodyMorphTypes | -- |
| `1a2ee9d7a4bedcd1` | BodyMorphTypes rec3[1] | BodyMorphTypes | -- |
| `d0737bd610caf30e` | BodyMorphTypes rec3[2] | BodyMorphTypes | -- |
| `395fda82317eb371` | BodyMorphTypes rec4[1] | BodyMorphTypes | -- |
| `f2378dc8bc31b02e` | BodyMorphTypes rec4[2] | BodyMorphTypes | -- |
| `caebc3fc160c5881` | BodyMorphTypes rec5[1] | BodyMorphTypes | -- |
| `657c9400307f65be` | BodyMorphTypes rec5[2] | BodyMorphTypes | -- |
| `eba7deebcf056ed1` | BodyMorphTypes rec6[1] | BodyMorphTypes | -- |
| `a1ec70ea3b11850e` | BodyMorphTypes rec6[2] | BodyMorphTypes | -- |
| `b004c46397ba5cc9` | BodyMorphTypes rec7[1] | BodyMorphTypes | -- |
| `f3761f9c73e36c66` | BodyMorphTypes rec7[2] | BodyMorphTypes | -- |
| `1517f169fdbbd98f` | BodyMorphTypes rec8[1] | BodyMorphTypes | -- |
| `33c701010d880074` | BodyMorphTypes rec8[2] | BodyMorphTypes | -- |
| `25221d53d354ca6d` | BodyMorphTypes rec9[1] | BodyMorphTypes | -- |
| `c9fe8c0e41a775ba` | BodyMorphTypes rec9[2] | BodyMorphTypes | -- |
