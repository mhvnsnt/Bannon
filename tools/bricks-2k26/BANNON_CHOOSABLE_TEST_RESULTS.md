  ok  node --check BANNON_CHOOSABLE_2K26.html
  ok  node --check BANNON_CHOOSABLE_CREATION.html
  ok  node --check BANNON_CHOOSABLE_CATALOGS.html
  ok  node --check BANNON_MOVESET_CREATOR.html (fragment)
  ok  py_compile append_bricks_choosable.py
  ok  py_compile build_deploy_tree.py
  ok  node --check bundle_apk_assets.cjs
  ok  vm-load all 3 bricks
  ok  main brick API present
  ok  creation brick API present
  ok  catalogs brick API present
  ok  28 systems
  ok  audit scores: 1x2, 16x1, 11x0
  ok  listedBefore total 452
  ok  choosableNow total 1877
  ok  22 choosable systems
  ok  4 refused systems
  ok  2 counts-only systems
  ok  per-system choosableNow matches list lengths
  ok  first show option is Bannon
  ok  all 29 WWE PLE names present as 2K26 extras
  ok  no WWE name promoted above Bannon (Bannon block first)
  ok  7 Bannon weekly shows
  ok  match types: 33 named, singles first
  ok  belts: 99 id-only, names refused
  ok  logo groups: 12
  ok  8 creators listed
  ok  moveset creator: 35 moves, 137 files, 0 decoded
  ok  moveset creator: 11 finisher moves
  ok  moveset creator: 31 tag finishers
  ok  arena creator: 53 arenas, 37 profiles, 88 propsets, 16 jsons
  ok  arena creator: 4 ring types, steps default 2x3
  ok  entrance creator: expected 631/606/2080/304/302
  ok  championship creator: 99 belts, 96 geometry, 243 cacd
  ok  MITB creator: mitb_ladder + 2 state machines + 2 data files
  ok  clip census: 11,372 rows (8312+707+2353)
  ok  clips: 169 decoded, 97 landed, 150 baked, 1 live (chop 4662)
  ok  models: 17 ring-kit GLBs, 7 ring GLBs, 59 wired
  ok  arenas catalog: 53 options, 37 profiles, 88 propsets
  ok  props: 819 total, 19 creator-known embedded
  ok  props categories sum to 819
  ok  props byStatus: 19 known + 800 hidden
  ok  images: 73 logo slots, 17 brands, 701 est belt logos
  ok  strings: 714,104 strings, 12 files, ENG 8,548,195 B
  ok  community: 25 on-disk entries, Bannon-first sort stable
  ok  community: dead og-chamber download refused
  ok  community: unknown download refused
  ok  7 catalogs listed
  ok  refuse: team name
  ok  refuse: belt name
  ok  refuse: config->type mapping
  ok  refuse: MyRISE chapter
  ok  refuse: Showcase subject
  ok  refuse: Island quest story
  ok  refuse: 2K26 jukebox list
  ok  refuse: GhostWriter unknown table
  ok  refuse: GhostWriter known table (contents)
  ok  refuse: tournament flow
  ok  refuse: MyStats
  ok  refuse: Director
  ok  refuse: hide/culling
  ok  refuse: tutorials
  ok  refuse: assign undecoded move
  ok  refuse: assign unknown move
  ok  refuse: clip by id
  ok  refuse: model by charId
  ok  refuse: string lookup without SDB brick
  ok  refuse: wrestler charId audit
  ok  refuse: wrestler part names
  ok  refuse: championship belt names
  ok  refuse: finisher dive gap
  ok  refuse: full 819-prop list (until runtime load)
  ok  refuse: draft pool before loadTier0
  ok  refuse: mygm stars before loadTier0
  ok  refuse: match config before loadTier0
  ok  wizard rejects unknown show
  ok  wizard rejects bad month
  ok  wizard accepts 7 shows
  ok  draft rejects non-numeric star
  ok  loadTier0 real fixtures: ok
  ok  loadTier0: tier0.loaded true
  ok  draft pool after load: 479 entries
  ok  draft pool entries are charId-only (names refused)
  ok  mygm stars after load: 479
  ok  mygm phrases after load: 63
  ok  match config 0 after load: ok
  ok  match config 156 after load: refused
  ok  draftMove known star after load: ok
  ok  draftMove unknown star after load: refused
  ok  loadTier0 404 fetch: refuses
  ok  loadTier0 tampered count (478 stars): refuses
  ok  loadEntrance synthetic counts (631/606/2080): ok
  ok  entrance creator loaded after load
  ok  loadEntrance 404: refuses
  ok  loadEntrance tampered (630 sets): refuses
  ok  loadPropsRegistry real fixture (819): ok
  ok  loadPropsRegistry 404: refuses
  ok  marker for BANNON_CHOOSABLE_2K26.html is a substring of its brick
  ok  marker for BANNON_CHOOSABLE_CREATION.html is a substring of its brick
  ok  marker for BANNON_CHOOSABLE_CATALOGS.html is a substring of its brick
  ok  marker for BANNON_SHOW_MODE_WIRING.html is a substring of its brick
  ok  marker for BANNON_HIDDEN_ASSETS.html is a substring of its brick
  ok  marker for BANNON_RING_NSIDED.html is a substring of its brick
  ok  old underscore marker matches NOTHING live
  ok  ENTRANCE v2 marker matches NOTHING live (would double-append)
  ok  unified script uses bare ENTRANCE marker (no v2)
  ok  bare CREATION marker IS a prefix of the EXT header (skip-forever setup)
  ok  unified script uses em-dash CREATION marker
  ok  em-dash CREATION marker does NOT match the EXT header
  ok  deploy parity (show-mode): assets/moves/2k26/clips-animit
  ok  deploy parity (show-mode): assets/reference/wwe2k26/glb/arena
  ok  deploy parity (show-mode): assets/reference/wwe2k26/arenas
  ok  deploy parity (show-mode): assets/reference/wwe2k19/glb/arenas
  ok  deploy parity (show-mode): assets/reference/wwe2k19/textures
  ok  deploy parity (show-mode): assets/data/godwithin
  ok  deploy parity (show-mode): assets/creation
  ok  deploy parity (show-mode): assets/matchtypes
  ok  deploy parity (show-mode): assets/modes
  ok  deploy parity (show-mode): assets/shows
  ok  deploy parity (show-mode): assets/data/wwe2k26-sdb
  ok  deploy parity (show-mode): assets/props/2k26
  ok  deploy parity (show-mode): assets/reference/wwe2k26/glb/props
  ok  deploy parity (choosable): assets/moves/2k26
  ok  deploy parity (choosable): assets/images
  ok  deploy parity (choosable): assets/portraits
  ok  append --check exits 0
  ok  append --check: already-has x6 per engine
  ok  append --check: WOULD append x13 per engine (TIER0+modes4+creation+wiring+hidden+ring+choosable3+moveset)
  ok  append --check: WOULD append CREATION despite EXT header
  ok  append --check: moveset creator WOULD append (fragment, not standalone)
  ok  append --check wrote nothing
  ok  append real run exits 0
  ok  real run: each of 13 new markers exactly x1
  ok  real run: live markers still exactly x1
  ok  real run: moveset-creator marker x1 (fragment appended)
  ok  second run appends nothing (idempotent)
  ok  second run left engine byte-identical
  ok  fragment shape: BANNON_CHOOSABLE_2K26.html
  ok  fragment shape: BANNON_CHOOSABLE_CREATION.html
  ok  fragment shape: BANNON_CHOOSABLE_CATALOGS.html
  ok  fragment shape: show-mode wiring brick
  ok  standalone guard: real moveset creator IS a standalone doc
  ok  fragment shape: moveset creator fragment
  ok  fragment marker: moveset creator marker is in the fragment
  ok  fragment vm-load: engine-like DOM, no page elements, loads clean
  ok  fragment vm-load: finisher slot starts EMPTY (never a generic)
  ok  fragment vm-load: undecoded move assignment refuses

147 passed, 0 failed
