

'use strict';
var MOVES_DATA = {
  "generated": "2026-11-22",
  "source_registry": "~/workspace/bannon-all-animations-clips-sources/MOD_MOVES_REGISTRY.json",
  "source_registry_generated": "2026-11-22",
  "packs": {
    "dexter": {
      "zip": "dexter-move-pack.zip",
      "sha256": "649b0dff153884da2477e4850b5105eedc6e176ba83506e6a4b08e9bdefeebf9",
      "size_bytes": 1757256,
      "clip_files": 60,
      "clip_bytes": 1671752,
      "move_files": 10
    },
    "golden-modders": {
      "zip": "golden-modders-move-weapon-pack.zip",
      "sha256": "bc0be5dd3111b79f95d7ca689677a006c7a347c70e353dc88a52678bb0ab59ea",
      "size_bytes": 132247001,
      "clip_files": 77,
      "clip_bytes": 2385464,
      "move_files": 50
    }
  },
  "counts": {
    "moves_total": 35,
    "dexter_moves": 10,
    "golden_moves": 25,
    "clip_files_total": 137,
    "clip_files_dexter": 60,
    "clip_files_golden": 77,
    "decoded": 27,
    "staged_undecoded": 0,
    "in_hand_undecoded": 0,
    "defs_only": 8
  },
  "defs_only_moves": [
    "Middle Rope Bomaye",
    "Military Press GTS",
    "Project Angle",
    "Sacred Silence",
    "Saiba Express",
    "Sandie Driver 3",
    "Standing Lawn Dart",
    "Switchblade Combo"
  ],
  "defs_only_correction": "The brief said 7 Golden defs-only moves; the registry verifies 8 (25 Golden = 17 with clips + 8 defs-only). The 8 are listed in defs_only_moves. Defs-only moves have NO .clip files and are NOT counted as clips in hand.",
  "category_rule": "finisher = flagship named finisher; signature = named variant/combo of a finisher; regular = everything else. All categories are inferred from the move NAME ONLY (see category_source); the .move bytes and hashed-key adef JSONs do not encode category. Owner to confirm.",
  "slots": {
    "finisher": 1,
    "signature": 2,
    "regular": 4
  },
  "status_meaning": {
    "decoded": "A decoded clip JSON exists and is linked in decoded_clip_json. Only these moves can be assigned to a moveset slot.",
    "staged-undecoded": "Clip .clip files are staged for the decode lane but no decoded clip JSON exists yet. Assigning is REFUSED with \"needs decode\".",
    "in-hand-undecoded": "Clip .clip files are in hand (in the pack) but not staged and not decoded. Assigning is REFUSED with \"needs decode\".",
    "defs-only": "No .clip files shipped at all (.move + adefs only, reuses stock 2K26 clips by ID). Assigning is REFUSED with \"needs decode\" until a stock-clip decode lands."
  },
  "moves": [
    {
      "id": "cx-02",
      "move_name": "CX '02",
      "pack": "dexter",
      "move_file": "Debut Pack - South and Dex/CX '02/CX '02/CX_'02.move",
      "move_bytes": 408,
      "clip_ids": [
        "54890"
      ],
      "adef_clip_ids": [
        "54890"
      ],
      "clip_files": [
        {
          "path": "Debut Pack - South and Dex/CX '02/CX '02/Clips/Clip #54890 [50519a000].clip",
          "bytes": 52232,
          "sha256": "7dd5bf008735a4023fb025e7fb04029b5467b064d09f83aca27eb287e5647856"
        },
        {
          "path": "Debut Pack - South and Dex/CX '02/CX '02/Clips/Clip #54890 [50519b000].clip",
          "bytes": 59144,
          "sha256": "421c3a904ec3fd4b40a374408a705b40c65b72ba06866796b56097f4457726c3"
        },
        {
          "path": "Debut Pack - South and Dex/CX '02/CX '02/Clips/Clip #54890 [55022a000].clip",
          "bytes": 40112,
          "sha256": "254e36c22bb7e902dd86af8eff8739268b69eeb9a5bbfeac1330cf25e1749f07"
        },
        {
          "path": "Debut Pack - South and Dex/CX '02/CX '02/Clips/Clip #54890 [55022b000].clip",
          "bytes": 42032,
          "sha256": "085616f0f49b487784ddd8faacd6d6279ac9b3c93324b2559b9f388a3c1c6f2f"
        }
      ],
      "clip_count": 4,
      "clip_bytes_total": 193520,
      "adef_files": [
        "Debut Pack - South and Dex/CX '02/CX '02/Adefs/54890_0_0_0.json",
        "Debut Pack - South and Dex/CX '02/CX '02/Adefs/54890_0_1_0.json",
        "Debut Pack - South and Dex/CX '02/CX '02/Adefs/54890_1_0_0.json",
        "Debut Pack - South and Dex/CX '02/CX '02/Adefs/54890_1_1_0.json"
      ],
      "category": "regular",
      "category_confidence": "low",
      "category_source": "inferred-from-move-name-only",
      "launch_spot": "standing",
      "launch_spot_source": "inferred-from-move-name-only",
      "target_state": "standing",
      "target_state_source": "inferred-from-move-name-only",
      "status": "decoded",
      "staged": false,
      "decoded": true,
      "decoded_clip_json": "decoded/CA07DA594AD891E8.json",
      "registry_status": "IN HAND, UNDECODED",
      "note": "Name gives no launch/target; unconfirmed.",
      "decoded_clip_hashes": [
        "65982F6AA567A83F",
        "7F991E71137A1CDB",
        "99FE4B523F0DEA6C",
        "CA07DA594AD891E8"
      ],
      "decoded_clip_count": 4,
      "primary_clip": {
        "bracket": "50519a000",
        "clip_hash": "CA07DA594AD891E8",
        "adef_slot": 0,
        "adef_sub": 0,
        "adef_frames": 693,
        "frames": 694,
        "basis": "adef-slot-0"
      },
      "missing_segments": [],
      "orphan_clips": []
    },
    {
      "id": "chaotic-dragon-suplex",
      "move_name": "Chaotic Dragon Suplex",
      "pack": "dexter",
      "move_file": "Debut Pack - South and Dex/Chaotic Dragon Suplex/Chaotic_Dragon_Suplex.move",
      "move_bytes": 464,
      "clip_ids": [
        "60213"
      ],
      "adef_clip_ids": [
        "60213"
      ],
      "clip_files": [
        {
          "path": "Debut Pack - South and Dex/Chaotic Dragon Suplex/Clips/Clip #60213 [33980a010].clip",
          "bytes": 24744,
          "sha256": "eccfae34d8ca344ae16040c3fb3e69fd6234ac2da842894605ab09c816cb5f6b"
        },
        {
          "path": "Debut Pack - South and Dex/Chaotic Dragon Suplex/Clips/Clip #60213 [33980a080].clip",
          "bytes": 22424,
          "sha256": "343e77b61a97019b25e5814ada9100a060dd3950a322ed85fe25abd86917a8c9"
        },
        {
          "path": "Debut Pack - South and Dex/Chaotic Dragon Suplex/Clips/Clip #60213 [33980b010].clip",
          "bytes": 22336,
          "sha256": "58614228fd02a6ec341826b5b62684115bbaf92f509a9f5e00ebb2ff0cbc944d"
        },
        {
          "path": "Debut Pack - South and Dex/Chaotic Dragon Suplex/Clips/Clip #60213 [33980b080].clip",
          "bytes": 21624,
          "sha256": "ee6de5e2e0fbb15a3002db93fb0aa012fa463f9d121c9939d825a88e58a9773f"
        },
        {
          "path": "Debut Pack - South and Dex/Chaotic Dragon Suplex/Clips/Clip #60213 [37434a000].clip",
          "bytes": 13488,
          "sha256": "4a39a6943eaaa80a3eaab0daf763e2f3a0080067f22afe7b5d34dacc3b13f3e7"
        },
        {
          "path": "Debut Pack - South and Dex/Chaotic Dragon Suplex/Clips/Clip #60213 [51515a000].clip",
          "bytes": 24160,
          "sha256": "5558c995c5ba6c598d8212f9d0ca1daab9e2199e67ab5fdd6e9e342e9e4e3fe2"
        },
        {
          "path": "Debut Pack - South and Dex/Chaotic Dragon Suplex/Clips/Clip #60213 [51515b000].clip",
          "bytes": 25320,
          "sha256": "9d8802c3d060a9827aa2e78dc7434959e98d2cf271f6ddee3fd3f8fc3189b886"
        },
        {
          "path": "Debut Pack - South and Dex/Chaotic Dragon Suplex/Clips/Clip #60213 [56066a000].clip",
          "bytes": 31792,
          "sha256": "0eac0d8b540578f1387542e42870dd46debce806f23534a9793bb0e58e6b1c79"
        },
        {
          "path": "Debut Pack - South and Dex/Chaotic Dragon Suplex/Clips/Clip #60213 [56066b000].clip",
          "bytes": 29760,
          "sha256": "ebd2471bfff02680db108f3c5dffc53f1c409c77bf6c2c1b02a489f3cfb3a93a"
        },
        {
          "path": "Debut Pack - South and Dex/Chaotic Dragon Suplex/Clips/Clip #60213 [56168a000].clip",
          "bytes": 43288,
          "sha256": "b9806195a76a06426b9de85cef7f1b38ae701ba43c30d146b25d3e38164ac07d"
        },
        {
          "path": "Debut Pack - South and Dex/Chaotic Dragon Suplex/Clips/Clip #60213 [recov_supine_to_dbl_knees_180d].clip",
          "bytes": 26448,
          "sha256": "05816568187c5bb15321f7ba7867b96183d9bf7558c2e3fae38f7978d32d3e81"
        }
      ],
      "clip_count": 11,
      "clip_bytes_total": 285384,
      "adef_files": [
        "Debut Pack - South and Dex/Chaotic Dragon Suplex/Defs/60213_0_0_0.json",
        "Debut Pack - South and Dex/Chaotic Dragon Suplex/Defs/60213_0_1_0.json",
        "Debut Pack - South and Dex/Chaotic Dragon Suplex/Defs/60213_1_0_0.json",
        "Debut Pack - South and Dex/Chaotic Dragon Suplex/Defs/60213_1_1_0.json",
        "Debut Pack - South and Dex/Chaotic Dragon Suplex/Defs/60213_2_0_0.json",
        "Debut Pack - South and Dex/Chaotic Dragon Suplex/Defs/60213_2_1_0.json",
        "Debut Pack - South and Dex/Chaotic Dragon Suplex/Defs/60213_3_0_0.json",
        "Debut Pack - South and Dex/Chaotic Dragon Suplex/Defs/60213_4_0_0.json",
        "Debut Pack - South and Dex/Chaotic Dragon Suplex/Defs/60213_4_1_0.json",
        "Debut Pack - South and Dex/Chaotic Dragon Suplex/Defs/60213_80_0_0.json",
        "Debut Pack - South and Dex/Chaotic Dragon Suplex/Defs/60213_80_1_0.json"
      ],
      "category": "finisher",
      "category_confidence": "medium",
      "category_source": "inferred-from-move-name-only",
      "launch_spot": "standing",
      "launch_spot_source": "inferred-from-move-name-only",
      "target_state": "grappled",
      "target_state_source": "inferred-from-move-name-only",
      "status": "decoded",
      "staged": false,
      "decoded": true,
      "decoded_clip_json": "decoded/F20977B1BCCEDE93.json",
      "registry_status": "IN HAND, UNDECODED",
      "note": "Dragon suplex driver; grappled opponent.",
      "decoded_clip_hashes": [
        "0B92C15F0B5CC4A5",
        "1727E7BE8D6ED90D",
        "173F51BE8D826C0C",
        "320E117AE6DFB4E7",
        "3E7DF81B2DB51D2D",
        "ABFA8D6761EF8976",
        "C239B878CC95726E",
        "CB5415D654E0CB6F",
        "CB6C1FD654F56E4E",
        "D2F81396E38A8DE0",
        "F20977B1BCCEDE93"
      ],
      "decoded_clip_count": 11,
      "primary_clip": {
        "bracket": "56066a000",
        "clip_hash": "F20977B1BCCEDE93",
        "adef_slot": 0,
        "adef_sub": 0,
        "adef_frames": 515,
        "frames": 516,
        "basis": "adef-slot-0"
      },
      "missing_segments": [],
      "orphan_clips": []
    },
    {
      "id": "coup-de-grace-2",
      "move_name": "Coup De Grace 2",
      "pack": "dexter",
      "move_file": "Debut Pack - South and Dex/Coup De Grace 2/Coup De Grace 2/Coup_de_GrÃ¢ce_2.move",
      "move_bytes": 464,
      "clip_ids": [
        "54889"
      ],
      "adef_clip_ids": [
        "54889"
      ],
      "clip_files": [
        {
          "path": "Debut Pack - South and Dex/Coup De Grace 2/Coup De Grace 2/Clips/Clip #54889 [45000b050].clip",
          "bytes": 23552,
          "sha256": "b5fa598f90bbe848d21728d2b24261e5b717e7b0610bf41e2e42497da5ea26ea"
        },
        {
          "path": "Debut Pack - South and Dex/Coup De Grace 2/Coup De Grace 2/Clips/Clip #54889 [45000b140].clip",
          "bytes": 17248,
          "sha256": "786774953b4825c5fde4623f483c4032d3a026337acb8c815b2d680be4a33ec8"
        },
        {
          "path": "Debut Pack - South and Dex/Coup De Grace 2/Coup De Grace 2/Clips/Clip #54889 [45139a000].clip",
          "bytes": 29888,
          "sha256": "71c50049491674a0d4965490041942e049750d150a086ec8abdbbdbef8a97ab4"
        },
        {
          "path": "Debut Pack - South and Dex/Coup De Grace 2/Coup De Grace 2/Clips/Clip #54889 [45139a040].clip",
          "bytes": 15864,
          "sha256": "519830ad41569d3d8b28eb0dd5343365e8463280f533c70497840758dcafb5ce"
        },
        {
          "path": "Debut Pack - South and Dex/Coup De Grace 2/Coup De Grace 2/Clips/Clip #54889 [45139a140].clip",
          "bytes": 12928,
          "sha256": "613c40c7487598cff812380b72161d7a2847eb354f328360d1e805cd6260ab2d"
        }
      ],
      "clip_count": 5,
      "clip_bytes_total": 99480,
      "adef_files": [
        "Debut Pack - South and Dex/Coup De Grace 2/Coup De Grace 2/Adefs/54889_0_0_0.json",
        "Debut Pack - South and Dex/Coup De Grace 2/Coup De Grace 2/Adefs/54889_140_0_0.json",
        "Debut Pack - South and Dex/Coup De Grace 2/Coup De Grace 2/Adefs/54889_140_1_0.json",
        "Debut Pack - South and Dex/Coup De Grace 2/Coup De Grace 2/Adefs/54889_50_0_0.json",
        "Debut Pack - South and Dex/Coup De Grace 2/Coup De Grace 2/Adefs/54889_50_1_0.json"
      ],
      "category": "finisher",
      "category_confidence": "high",
      "category_source": "inferred-from-move-name-only",
      "launch_spot": "top_rope",
      "launch_spot_source": "inferred-from-move-name-only",
      "target_state": "grounded_down",
      "target_state_source": "inferred-from-move-name-only",
      "status": "decoded",
      "staged": true,
      "decoded": true,
      "decoded_clip_json": "decoded/3F4D42E950B75DE4.json",
      "registry_status": "IN HAND, UNDECODED",
      "note": "Diving double foot stomp off the top rope onto a downed opponent.",
      "decoded_clip_hashes": [
        "3F3FAAE950ABD140",
        "3F4D42E950B75DE4",
        "44702D8ACFA6B6F9",
        "4855E5E955F0350B",
        "4D82E28AD4E8013B"
      ],
      "decoded_clip_count": 5,
      "primary_clip": {
        "bracket": "45139a000",
        "clip_hash": "3F4D42E950B75DE4",
        "adef_slot": 0,
        "adef_sub": 0,
        "adef_frames": 345,
        "frames": 346,
        "basis": "adef-slot-0"
      },
      "missing_segments": [],
      "orphan_clips": []
    },
    {
      "id": "gourdbuster-knee-strike-2",
      "move_name": "Gourdbuster + Knee Strike 2",
      "pack": "dexter",
      "move_file": "Debut Pack - South and Dex/Gourdbuster Knee Strike 2/Gourdbuster_+_Knee_Strike_2.move",
      "move_bytes": 456,
      "clip_ids": [
        "55255"
      ],
      "adef_clip_ids": [
        "55255"
      ],
      "clip_files": [
        {
          "path": "Debut Pack - South and Dex/Gourdbuster Knee Strike 2/clips/Clip #55255 [50474a000].clip",
          "bytes": 21400,
          "sha256": "dd0e0952febf774a73709ba623117af62427f9f277cf42701df73e0ab767caab"
        },
        {
          "path": "Debut Pack - South and Dex/Gourdbuster Knee Strike 2/clips/Clip #55255 [50474b000].clip",
          "bytes": 22336,
          "sha256": "27b91cfceab62cc7b7df44f6d997fc817bbe01dad1484f57e4ce081f997aad03"
        },
        {
          "path": "Debut Pack - South and Dex/Gourdbuster Knee Strike 2/clips/Clip #55255 [54734a000].clip",
          "bytes": 31696,
          "sha256": "b6da83539c942ccc6174c306aa10d7518668bba305f44b363ca79e8abdffb5c2"
        },
        {
          "path": "Debut Pack - South and Dex/Gourdbuster Knee Strike 2/clips/Clip #55255 [54734b000].clip",
          "bytes": 31576,
          "sha256": "d31d79b8d116614e37279a9e95baed04a0975561cd1c83bb5990a83059a33b1a"
        }
      ],
      "clip_count": 4,
      "clip_bytes_total": 107008,
      "adef_files": [
        "Debut Pack - South and Dex/Gourdbuster Knee Strike 2/defs/55255_0_0_0.json",
        "Debut Pack - South and Dex/Gourdbuster Knee Strike 2/defs/55255_0_1_0.json",
        "Debut Pack - South and Dex/Gourdbuster Knee Strike 2/defs/55255_1_0_0.json",
        "Debut Pack - South and Dex/Gourdbuster Knee Strike 2/defs/55255_1_1_0.json"
      ],
      "category": "signature",
      "category_confidence": "medium",
      "category_source": "inferred-from-move-name-only",
      "launch_spot": "standing",
      "launch_spot_source": "inferred-from-move-name-only",
      "target_state": "grappled",
      "target_state_source": "inferred-from-move-name-only",
      "status": "decoded",
      "staged": false,
      "decoded": true,
      "decoded_clip_json": "decoded/E754BD598E00D16E.json",
      "registry_status": "IN HAND, UNDECODED",
      "note": "Grapple combo; grappled opponent.",
      "decoded_clip_hashes": [
        "322AD1509ACB75DD",
        "6F1B1094FE015DC7",
        "B91D4C7D3503DA74",
        "E754BD598E00D16E"
      ],
      "decoded_clip_count": 4,
      "primary_clip": {
        "bracket": "50474a000",
        "clip_hash": "E754BD598E00D16E",
        "adef_slot": 0,
        "adef_sub": 0,
        "adef_frames": 350,
        "frames": 351,
        "basis": "adef-slot-0"
      },
      "missing_segments": [],
      "orphan_clips": []
    },
    {
      "id": "helluva-kick-blue-thunder-bomb-combo",
      "move_name": "Helluva Kick/Blue Thunder Bomb Combo",
      "pack": "dexter",
      "move_file": "Debut Pack - South and Dex/Helluva - Blue Thunder Bomb/Helluva_Kick_Blue_Thunder_Bomb_Combo.move",
      "move_bytes": 496,
      "clip_ids": [
        "52259"
      ],
      "adef_clip_ids": [
        "52259"
      ],
      "clip_files": [
        {
          "path": "Debut Pack - South and Dex/Helluva - Blue Thunder Bomb/Clips/Clip #52259 [50653a001].clip",
          "bytes": 9008,
          "sha256": "fd17822f78e6c2de27ba203e44b0d36fd08542df57a876a53bd6bf40a35ee154"
        },
        {
          "path": "Debut Pack - South and Dex/Helluva - Blue Thunder Bomb/Clips/Clip #52259 [50653a002].clip",
          "bytes": 21816,
          "sha256": "c41f59d8185b45194f3367cd45fb5c937064a1c7c690cda6b425c5ee9e654197"
        },
        {
          "path": "Debut Pack - South and Dex/Helluva - Blue Thunder Bomb/Clips/Clip #52259 [50653a003].clip",
          "bytes": 20080,
          "sha256": "428b03791a8e2e92c7d5d9f3cb7732cb9ccf3408ae1035940a4600ef6d58e010"
        },
        {
          "path": "Debut Pack - South and Dex/Helluva - Blue Thunder Bomb/Clips/Clip #52259 [50653a080].clip",
          "bytes": 8456,
          "sha256": "e6b00d98ae23ed37ff37677848ece16e890b2a6676b046e759e6346f1ec621ab"
        },
        {
          "path": "Debut Pack - South and Dex/Helluva - Blue Thunder Bomb/Clips/Clip #52259 [50653b001].clip",
          "bytes": 9560,
          "sha256": "67da6740632b515478907eeab08685be2c2d8d940732140296b4459ce7e124ba"
        },
        {
          "path": "Debut Pack - South and Dex/Helluva - Blue Thunder Bomb/Clips/Clip #52259 [50653b002].clip",
          "bytes": 17336,
          "sha256": "d8c8659abe5fb564cba31c1df821eeb9c51797e74947bd5be564cf9077ef6246"
        },
        {
          "path": "Debut Pack - South and Dex/Helluva - Blue Thunder Bomb/Clips/Clip #52259 [50653b003].clip",
          "bytes": 15256,
          "sha256": "3189195fe18c886f1f3a3735dc9f9608c9d818d839065c6ba2cbd5278e9f6201"
        }
      ],
      "clip_count": 7,
      "clip_bytes_total": 101512,
      "adef_files": [
        "Debut Pack - South and Dex/Helluva - Blue Thunder Bomb/Defs/52259_0_0_0.json",
        "Debut Pack - South and Dex/Helluva - Blue Thunder Bomb/Defs/52259_1_0_0.json",
        "Debut Pack - South and Dex/Helluva - Blue Thunder Bomb/Defs/52259_1_1_0.json",
        "Debut Pack - South and Dex/Helluva - Blue Thunder Bomb/Defs/52259_25_0_0.json",
        "Debut Pack - South and Dex/Helluva - Blue Thunder Bomb/Defs/52259_25_1_0.json",
        "Debut Pack - South and Dex/Helluva - Blue Thunder Bomb/Defs/52259_2_0_0.json",
        "Debut Pack - South and Dex/Helluva - Blue Thunder Bomb/Defs/52259_2_1_0.json",
        "Debut Pack - South and Dex/Helluva - Blue Thunder Bomb/Defs/52259_3_0_0.json",
        "Debut Pack - South and Dex/Helluva - Blue Thunder Bomb/Defs/52259_3_1_0.json",
        "Debut Pack - South and Dex/Helluva - Blue Thunder Bomb/Defs/52259_4_0_0.json",
        "Debut Pack - South and Dex/Helluva - Blue Thunder Bomb/Defs/52259_4_1_0.json",
        "Debut Pack - South and Dex/Helluva - Blue Thunder Bomb/Defs/52259_80_0_0.json",
        "Debut Pack - South and Dex/Helluva - Blue Thunder Bomb/Defs/52259_80_1_0.json"
      ],
      "category": "finisher",
      "category_confidence": "medium",
      "category_source": "inferred-from-move-name-only",
      "launch_spot": "corner",
      "launch_spot_source": "inferred-from-move-name-only",
      "target_state": "corner",
      "target_state_source": "inferred-from-move-name-only",
      "status": "decoded",
      "staged": false,
      "decoded": true,
      "decoded_clip_json": "decoded/3500F4DA73BF6AA0.json",
      "registry_status": "IN HAND, UNDECODED",
      "note": "Corner combo: kick then bomb; opponent in the corner.",
      "decoded_clip_hashes": [
        "15EF92BF9A7B1D53",
        "15EF93BF9A7B1F06",
        "15EF94BF9A7B20B9",
        "34E585DA73A7E64B",
        "3500F4DA73BF6AA0",
        "3500F6DA73BF6E06",
        "3500F7DA73BF6FB9"
      ],
      "decoded_clip_count": 7,
      "primary_clip": {
        "bracket": "50653a001",
        "clip_hash": "3500F4DA73BF6AA0",
        "adef_slot": 1,
        "adef_sub": 0,
        "adef_frames": 113,
        "frames": 114,
        "basis": "lowest-shipped-adef-slot (slot-0 clip not shipped)"
      },
      "missing_segments": [
        {
          "slot": 0,
          "sub": 0,
          "bracket": "42215a000",
          "adef_frames": 241
        },
        {
          "slot": 4,
          "sub": 0,
          "bracket": "50653a000",
          "adef_frames": 428
        },
        {
          "slot": 4,
          "sub": 1,
          "bracket": "50653b000",
          "adef_frames": 428
        },
        {
          "slot": 25,
          "sub": 0,
          "bracket": "42233a025",
          "adef_frames": 198
        },
        {
          "slot": 25,
          "sub": 1,
          "bracket": "42233b025",
          "adef_frames": 198
        },
        {
          "slot": 80,
          "sub": 1,
          "bracket": "50653b080",
          "adef_frames": 73
        }
      ],
      "orphan_clips": []
    },
    {
      "id": "kyle-fletcher-scoop-slam",
      "move_name": "Kyle Fletcher Scoop Slam",
      "pack": "dexter",
      "move_file": "Debut Pack - South and Dex/Kyle Fletcher Scoop Slam/Kyle_Fletcher_Scoop_Slam.move",
      "move_bytes": 416,
      "clip_ids": [
        "60217"
      ],
      "adef_clip_ids": [
        "60217"
      ],
      "clip_files": [
        {
          "path": "Debut Pack - South and Dex/Kyle Fletcher Scoop Slam/Clips/Clip #60217 [50592a000].clip",
          "bytes": 29624,
          "sha256": "cfe0401211cb7d6e36e280dcc46b0eb53382b312d408407734eb09a3981c3a54"
        },
        {
          "path": "Debut Pack - South and Dex/Kyle Fletcher Scoop Slam/Clips/Clip #60217 [50592b000].clip",
          "bytes": 27504,
          "sha256": "db6fd59b66af61cf2d4b1865722db83fdbc99f6a9f264952139666a30765b871"
        },
        {
          "path": "Debut Pack - South and Dex/Kyle Fletcher Scoop Slam/Clips/Clip #60217 [54621a000].clip",
          "bytes": 15144,
          "sha256": "d634170f60f07bc46d756d38fc10ebb682009e0ba6bb603915ce1170c4a5d1d2"
        },
        {
          "path": "Debut Pack - South and Dex/Kyle Fletcher Scoop Slam/Clips/Clip #60217 [54621b000].clip",
          "bytes": 19784,
          "sha256": "2883bd4a7d26b7b1485612dd339b34be0549eb5b15d0c5b3721e06436a627e2a"
        }
      ],
      "clip_count": 4,
      "clip_bytes_total": 92056,
      "adef_files": [
        "Debut Pack - South and Dex/Kyle Fletcher Scoop Slam/Defs/60217_0_0_0.json",
        "Debut Pack - South and Dex/Kyle Fletcher Scoop Slam/Defs/60217_0_1_0.json",
        "Debut Pack - South and Dex/Kyle Fletcher Scoop Slam/Defs/60217_1_0_0.json",
        "Debut Pack - South and Dex/Kyle Fletcher Scoop Slam/Defs/60217_1_1_0.json"
      ],
      "category": "signature",
      "category_confidence": "high",
      "category_source": "inferred-from-move-name-only",
      "launch_spot": "standing",
      "launch_spot_source": "inferred-from-move-name-only",
      "target_state": "grappled",
      "target_state_source": "inferred-from-move-name-only",
      "status": "decoded",
      "staged": false,
      "decoded": true,
      "decoded_clip_json": "decoded/FBE583E116C07231.json",
      "registry_status": "IN HAND, UNDECODED",
      "note": "Scoop slam; grappled opponent.",
      "decoded_clip_hashes": [
        "00889C09F03FBCCE",
        "5BE56FE7959A7FE2",
        "A01BB0037108DD3D",
        "FBE583E116C07231"
      ],
      "decoded_clip_count": 4,
      "primary_clip": {
        "bracket": "50592a000",
        "clip_hash": "FBE583E116C07231",
        "adef_slot": 0,
        "adef_sub": 0,
        "adef_frames": 295,
        "frames": 296,
        "basis": "adef-slot-0"
      },
      "missing_segments": [],
      "orphan_clips": []
    },
    {
      "id": "powerbomb-h-bomb-1",
      "move_name": "Powerbomb H-Bomb 1",
      "pack": "dexter",
      "move_file": "Debut Pack - South and Dex/Powerbomb H-Bomb 1/Powerbomb_H-Bomb_1.move",
      "move_bytes": 456,
      "clip_ids": [
        "55251"
      ],
      "adef_clip_ids": [
        "55251"
      ],
      "clip_files": [
        {
          "path": "Debut Pack - South and Dex/Powerbomb H-Bomb 1/clips/Clip #55251 [50881a000].clip",
          "bytes": 37296,
          "sha256": "f87e840be805b6faf767e1cc0adcf3281a9a3a754ead399980a01e5f68829edf"
        },
        {
          "path": "Debut Pack - South and Dex/Powerbomb H-Bomb 1/clips/Clip #55251 [50881b000].clip",
          "bytes": 39160,
          "sha256": "5df70726da1d5b460b754ba0cc13d00648d69c29a2807ad2e16ecce687631774"
        },
        {
          "path": "Debut Pack - South and Dex/Powerbomb H-Bomb 1/clips/Clip #55251 [64006a000].clip",
          "bytes": 34160,
          "sha256": "0455fb18c2fea26c2883ff5e0d30de63c2a2dc921aac404eabf225376bcdb7f0"
        },
        {
          "path": "Debut Pack - South and Dex/Powerbomb H-Bomb 1/clips/Clip #55251 [64006a090].clip",
          "bytes": 42944,
          "sha256": "ea9f8ed879c7fb26256643ada28c3c12d20d3bb540795940bb48cedb06986c2e"
        },
        {
          "path": "Debut Pack - South and Dex/Powerbomb H-Bomb 1/clips/Clip #55251 [64006b000].clip",
          "bytes": 26688,
          "sha256": "015d903c48150f98b6586f986bf5ae5c0d077d8cebf41bc7f72f148a5c484c75"
        },
        {
          "path": "Debut Pack - South and Dex/Powerbomb H-Bomb 1/clips/Clip #55251 [64006b090].clip",
          "bytes": 36016,
          "sha256": "1f68f76ecdf7f68ab64637236aad7c13de5c28dadce0f0ac26a56c0c71a0d6d5"
        }
      ],
      "clip_count": 6,
      "clip_bytes_total": 216264,
      "adef_files": [
        "Debut Pack - South and Dex/Powerbomb H-Bomb 1/defs/55251_0_0_0.json",
        "Debut Pack - South and Dex/Powerbomb H-Bomb 1/defs/55251_0_1_0.json",
        "Debut Pack - South and Dex/Powerbomb H-Bomb 1/defs/55251_1_0_0.json",
        "Debut Pack - South and Dex/Powerbomb H-Bomb 1/defs/55251_1_1_0.json"
      ],
      "category": "finisher",
      "category_confidence": "high",
      "category_source": "inferred-from-move-name-only",
      "launch_spot": "standing",
      "launch_spot_source": "inferred-from-move-name-only",
      "target_state": "grappled",
      "target_state_source": "inferred-from-move-name-only",
      "status": "decoded",
      "staged": false,
      "decoded": true,
      "decoded_clip_json": "decoded/1145318C3C435AC2.json",
      "registry_status": "IN HAND, UNDECODED",
      "note": "Powerbomb; grappled opponent.",
      "decoded_clip_hashes": [
        "1145318C3C435AC2",
        "2658E2A997960B29",
        "26706CA997A9D488",
        "5C87C5834969F791",
        "86AD64B016B7A4BB",
        "86C56EB016CC479A"
      ],
      "decoded_clip_count": 6,
      "primary_clip": {
        "bracket": "50881a000",
        "clip_hash": "1145318C3C435AC2",
        "adef_slot": 0,
        "adef_sub": 0,
        "adef_frames": 406,
        "frames": 407,
        "basis": "adef-slot-0"
      },
      "missing_segments": [],
      "orphan_clips": [
        {
          "bracket": "64006a090",
          "clip_hash": "86AD64B016B7A4BB",
          "frames": 464
        },
        {
          "bracket": "64006b090",
          "clip_hash": "26706CA997A9D488",
          "frames": 464
        }
      ]
    },
    {
      "id": "powerbomb-h-bomb-2",
      "move_name": "Powerbomb H-Bomb 2",
      "pack": "dexter",
      "move_file": "Debut Pack - South and Dex/Powerbomb H-Bomb 2/Powerbomb_H-Bomb_2.move",
      "move_bytes": 456,
      "clip_ids": [
        "55252"
      ],
      "adef_clip_ids": [
        "55252"
      ],
      "clip_files": [
        {
          "path": "Debut Pack - South and Dex/Powerbomb H-Bomb 2/clips/Clip #55252 [50881a000].clip",
          "bytes": 37296,
          "sha256": "bf2caf97321f2cfc9da09f2a04e68c12cea0e455bd893a2e3282da9ac61d6ba3"
        },
        {
          "path": "Debut Pack - South and Dex/Powerbomb H-Bomb 2/clips/Clip #55252 [50881b000].clip",
          "bytes": 39160,
          "sha256": "647d164a19692cbe1985295c910bb7234063d25087f204ab40d8e3fe3c9f8599"
        },
        {
          "path": "Debut Pack - South and Dex/Powerbomb H-Bomb 2/clips/Clip #55252 [55628a000].clip",
          "bytes": 52632,
          "sha256": "7951dc75fdf181a953e6fdbc4d00b3e9d0a982828d7c5e5b8ba3e7ca8d1e9d3e"
        },
        {
          "path": "Debut Pack - South and Dex/Powerbomb H-Bomb 2/clips/Clip #55252 [55628a090].clip",
          "bytes": 35096,
          "sha256": "06ca8d6941e6139f90c9e915ffd0a11fe306a8b8d254a87b0255e4b95fb9ec66"
        },
        {
          "path": "Debut Pack - South and Dex/Powerbomb H-Bomb 2/clips/Clip #55252 [55628b000].clip",
          "bytes": 44120,
          "sha256": "36b74e45a08c7f19510d5bdad08dc3281fc0d30a367204925849a1233ae2f265"
        },
        {
          "path": "Debut Pack - South and Dex/Powerbomb H-Bomb 2/clips/Clip #55252 [55628b090].clip",
          "bytes": 35224,
          "sha256": "5023a451001f37df68faaaa268f365b8decbd68f63b6ab793b7c79d1a2019186"
        }
      ],
      "clip_count": 6,
      "clip_bytes_total": 243528,
      "adef_files": [
        "Debut Pack - South and Dex/Powerbomb H-Bomb 2/defs/55252_0_0_0.json",
        "Debut Pack - South and Dex/Powerbomb H-Bomb 2/defs/55252_0_1_0.json",
        "Debut Pack - South and Dex/Powerbomb H-Bomb 2/defs/55252_1_0_0.json",
        "Debut Pack - South and Dex/Powerbomb H-Bomb 2/defs/55252_1_1_0.json"
      ],
      "category": "signature",
      "category_confidence": "high",
      "category_source": "inferred-from-move-name-only",
      "launch_spot": "standing",
      "launch_spot_source": "inferred-from-move-name-only",
      "target_state": "grappled",
      "target_state_source": "inferred-from-move-name-only",
      "status": "decoded",
      "staged": false,
      "decoded": true,
      "decoded_clip_json": "decoded/1145318C3C435AC2.json",
      "registry_status": "IN HAND, UNDECODED",
      "note": "Powerbomb variant of H-Bomb 1; grappled opponent.",
      "decoded_clip_hashes": [
        "0216C958E2A60F89",
        "022ED358E2BAB268",
        "1145318C3C435AC2",
        "5C87C5834969F791",
        "B7C01770AB5C3D5B",
        "B7D7A170AB7006BA"
      ],
      "decoded_clip_count": 6,
      "primary_clip": {
        "bracket": "50881a000",
        "clip_hash": "1145318C3C435AC2",
        "adef_slot": 0,
        "adef_sub": 0,
        "adef_frames": 406,
        "frames": 407,
        "basis": "adef-slot-0"
      },
      "missing_segments": [],
      "orphan_clips": [
        {
          "bracket": "55628a090",
          "clip_hash": "0216C958E2A60F89",
          "frames": 408
        },
        {
          "bracket": "55628b090",
          "clip_hash": "B7D7A170AB7006BA",
          "frames": 408
        }
      ]
    },
    {
      "id": "standing-shooting-star-press-kamigoye",
      "move_name": "Standing Shooting Star Press Kamigoye",
      "pack": "dexter",
      "move_file": "Debut Pack - South and Dex/Standing Shooting Star Kamigoye/Standing_Shooting_Star_Press_Kamigoye.move",
      "move_bytes": 464,
      "clip_ids": [
        "55256"
      ],
      "adef_clip_ids": [
        "55256"
      ],
      "clip_files": [
        {
          "path": "Debut Pack - South and Dex/Standing Shooting Star Kamigoye/clips/Clip #55256 [55144a080].clip",
          "bytes": 13064,
          "sha256": "0c0ea76d90cb7113fb47d4f36eb587347f290d358e874fa571aed4efb402e389"
        },
        {
          "path": "Debut Pack - South and Dex/Standing Shooting Star Kamigoye/clips/Clip #55256 [55144a100].clip",
          "bytes": 40016,
          "sha256": "cdd620c6f64179f554613e5d21c62045c360947ab56cdd1aaf856f355e1dd30e"
        },
        {
          "path": "Debut Pack - South and Dex/Standing Shooting Star Kamigoye/clips/Clip #55256 [55144b000].clip",
          "bytes": 20496,
          "sha256": "7a2c69e351ab3cf23e7244ea0a7e4eca341b5c6773637baefe0f681922afc643"
        },
        {
          "path": "Debut Pack - South and Dex/Standing Shooting Star Kamigoye/clips/Clip #55256 [55144b080].clip",
          "bytes": 12032,
          "sha256": "1de051c465e05552ffeb11a5e4c925e82df4512e8d3afe289d1b3c7cd03dbab0"
        },
        {
          "path": "Debut Pack - South and Dex/Standing Shooting Star Kamigoye/clips/Clip #55256 [55144b100].clip",
          "bytes": 37208,
          "sha256": "0351d2b1383718768be2fbffa92353b38fc11c138add377d4a6934a1cc7cda96"
        },
        {
          "path": "Debut Pack - South and Dex/Standing Shooting Star Kamigoye/clips/Clip #55256 [55155a000].clip",
          "bytes": 31720,
          "sha256": "9ba003694450b6551458e4ec78a8e425eea9a291e0445026532b1fcaf9bb7bfb"
        },
        {
          "path": "Debut Pack - South and Dex/Standing Shooting Star Kamigoye/clips/Clip #55256 [55155a080].clip",
          "bytes": 15408,
          "sha256": "86a4e5f8320bf3e21c717ed8c5427eb216b28006b965ad841050fa5d8641ccb3"
        },
        {
          "path": "Debut Pack - South and Dex/Standing Shooting Star Kamigoye/clips/Clip #55256 [55155b000].clip",
          "bytes": 30312,
          "sha256": "a60a524fe305c2493a72941d0fd31218e786f27922446b469cb88277745a7915"
        },
        {
          "path": "Debut Pack - South and Dex/Standing Shooting Star Kamigoye/clips/Clip #55256 [55155b080].clip",
          "bytes": 13048,
          "sha256": "e142730b851ec5de75663cc2d44d9f7187396693176ed85253f3527a292c2416"
        }
      ],
      "clip_count": 9,
      "clip_bytes_total": 213304,
      "adef_files": [
        "Debut Pack - South and Dex/Standing Shooting Star Kamigoye/defs/55256_0_0_0.json",
        "Debut Pack - South and Dex/Standing Shooting Star Kamigoye/defs/55256_0_1_0.json",
        "Debut Pack - South and Dex/Standing Shooting Star Kamigoye/defs/55256_1_0_0.json",
        "Debut Pack - South and Dex/Standing Shooting Star Kamigoye/defs/55256_1_1_0.json",
        "Debut Pack - South and Dex/Standing Shooting Star Kamigoye/defs/55256_80_0_0.json",
        "Debut Pack - South and Dex/Standing Shooting Star Kamigoye/defs/55256_80_1_0.json"
      ],
      "category": "finisher",
      "category_confidence": "high",
      "category_source": "inferred-from-move-name-only",
      "launch_spot": "top_rope",
      "launch_spot_source": "inferred-from-move-name-only",
      "target_state": "grounded_down",
      "target_state_source": "inferred-from-move-name-only",
      "status": "decoded",
      "staged": true,
      "decoded": true,
      "decoded_clip_json": "decoded/ED974C07E0D0FCB8.json",
      "registry_status": "IN HAND, UNDECODED",
      "note": "Standing shooting star / diving press onto a downed opponent. Name says 'standing' for the attacker start; launch is the top rope.",
      "decoded_clip_hashes": [
        "41F0DD574B988B32",
        "420C6D574BB0479A",
        "9BC5551FA59FB860",
        "A343801FA9893433",
        "E19FE150CC7A0B29",
        "E1BAF150CC90EE11",
        "ED7C3C07E0BA19D0",
        "ED974C07E0D0FCB8",
        "F6AD6707E6152A23"
      ],
      "decoded_clip_count": 9,
      "primary_clip": {
        "bracket": "55144b000",
        "clip_hash": "ED974C07E0D0FCB8",
        "adef_slot": 0,
        "adef_sub": 1,
        "adef_frames": 272,
        "frames": 273,
        "basis": "adef-slot-0"
      },
      "missing_segments": [
        {
          "slot": 0,
          "sub": 0,
          "bracket": "55144a000",
          "adef_frames": 272
        }
      ],
      "orphan_clips": [
        {
          "bracket": "55144a080",
          "clip_hash": "A343801FA9893433",
          "frames": 108
        },
        {
          "bracket": "55144a100",
          "clip_hash": "9BC5551FA59FB860",
          "frames": 418
        },
        {
          "bracket": "55144b080",
          "clip_hash": "ED7C3C07E0BA19D0",
          "frames": 108
        },
        {
          "bracket": "55144b100",
          "clip_hash": "F6AD6707E6152A23",
          "frames": 418
        }
      ]
    },
    {
      "id": "stinger-splash-butterfly-suplex",
      "move_name": "Stinger Splash + Butterfly Suplex",
      "pack": "dexter",
      "move_file": "Debut Pack - South and Dex/Stinger Splash - Butterfly Suplex/Stinger_Splash_+_Butterfly_Suplex.move",
      "move_bytes": 464,
      "clip_ids": [
        "55257"
      ],
      "adef_clip_ids": [
        "55257"
      ],
      "clip_files": [
        {
          "path": "Debut Pack - South and Dex/Stinger Splash - Butterfly Suplex/clips/Clip #55257 [42208a025].clip",
          "bytes": 29976,
          "sha256": "94933611541014a233052c3d2fd97081e8c2faa59028fbef3a09f9500a62fa90"
        },
        {
          "path": "Debut Pack - South and Dex/Stinger Splash - Butterfly Suplex/clips/Clip #55257 [42208b025].clip",
          "bytes": 26632,
          "sha256": "c292ff0e218d64d1e50d84edc75bb9e83c945e554fc47e2cbc159805fe0bc9c3"
        },
        {
          "path": "Debut Pack - South and Dex/Stinger Splash - Butterfly Suplex/clips/Clip #55257 [50200a000].clip",
          "bytes": 30488,
          "sha256": "8b4644443987437b03155599ef5884a9cf26008d90f07d11dda0dae31f3ca865"
        },
        {
          "path": "Debut Pack - South and Dex/Stinger Splash - Butterfly Suplex/clips/Clip #55257 [50200b000].clip",
          "bytes": 32600,
          "sha256": "65681fc34d94de13ef98159af89e1735a05508b7ffe9fa760afd3a77e3021f67"
        }
      ],
      "clip_count": 4,
      "clip_bytes_total": 119696,
      "adef_files": [
        "Debut Pack - South and Dex/Stinger Splash - Butterfly Suplex/def/55257_0_0_0.json",
        "Debut Pack - South and Dex/Stinger Splash - Butterfly Suplex/def/55257_1_0_0.json",
        "Debut Pack - South and Dex/Stinger Splash - Butterfly Suplex/def/55257_1_1_0.json",
        "Debut Pack - South and Dex/Stinger Splash - Butterfly Suplex/def/55257_25_0_0.json",
        "Debut Pack - South and Dex/Stinger Splash - Butterfly Suplex/def/55257_25_1_0.json"
      ],
      "category": "signature",
      "category_confidence": "medium",
      "category_source": "inferred-from-move-name-only",
      "launch_spot": "corner",
      "launch_spot_source": "inferred-from-move-name-only",
      "target_state": "corner",
      "target_state_source": "inferred-from-move-name-only",
      "status": "decoded",
      "staged": true,
      "decoded": true,
      "decoded_clip_json": "decoded/E0E6FC6D94613BC7.json",
      "registry_status": "IN HAND, UNDECODED",
      "note": "Corner splash then suplex; opponent in the corner.",
      "decoded_clip_hashes": [
        "2AE93855CB63B874",
        "8747AFF0872088DF",
        "D0E4B9E792E0E40C",
        "E0E6FC6D94613BC7"
      ],
      "decoded_clip_count": 4,
      "primary_clip": {
        "bracket": "50200a000",
        "clip_hash": "E0E6FC6D94613BC7",
        "adef_slot": 1,
        "adef_sub": 0,
        "adef_frames": 409,
        "frames": 410,
        "basis": "lowest-shipped-adef-slot (slot-0 clip not shipped)"
      },
      "missing_segments": [
        {
          "slot": 0,
          "sub": 0,
          "bracket": "42208a000",
          "adef_frames": 374
        }
      ],
      "orphan_clips": []
    },
    {
      "id": "chaos-theory-backbreaker",
      "move_name": "Chaos Theory Backbreaker",
      "pack": "golden-modders",
      "move_file": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Chaos Theory Backbreaker/Chaos_Theory_Backbreaker.move",
      "move_bytes": 464,
      "clip_ids": [
        "26357"
      ],
      "adef_clip_ids": [
        "26357"
      ],
      "clip_files": [
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Chaos Theory Backbreaker/Clip #26357 [26357a000].clip",
          "bytes": 31792,
          "sha256": "767760a1cc056f513d8642300e80c930fd4aa858761196c072ed0dee7fc87d1d"
        },
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Chaos Theory Backbreaker/Clip #26357 [26357a001].clip",
          "bytes": 22432,
          "sha256": "baa7a7018f4121657c0ec5307560f7243174d5ec42b62b7bca609fb34338865c"
        },
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Chaos Theory Backbreaker/Clip #26357 [26357b000].clip",
          "bytes": 29760,
          "sha256": "384d54a8bb9b0693f77d76174ceb33f8e7beaf4231c20c403e671b387ea31e9a"
        },
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Chaos Theory Backbreaker/Clip #26357 [26357b001].clip",
          "bytes": 19520,
          "sha256": "cdfc50877ae50db69980bd889ef753bbe803ee89243dd436917fc9fa0f7992a2"
        }
      ],
      "clip_count": 4,
      "clip_bytes_total": 103504,
      "adef_files": [
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Chaos Theory Backbreaker/26357_0_0_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Chaos Theory Backbreaker/26357_0_1_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Chaos Theory Backbreaker/26357_1_0_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Chaos Theory Backbreaker/26357_1_1_0.json"
      ],
      "category": "finisher",
      "category_confidence": "medium",
      "category_source": "inferred-from-move-name-only",
      "launch_spot": "standing",
      "launch_spot_source": "inferred-from-move-name-only",
      "target_state": "grappled",
      "target_state_source": "inferred-from-move-name-only",
      "status": "decoded",
      "staged": false,
      "decoded": true,
      "decoded_clip_json": "decoded/79BD9A012C630CD3.json",
      "registry_status": "IN HAND, UNDECODED",
      "note": "Backbreaker; grappled opponent.",
      "decoded_clip_hashes": [
        "5AAC35E6531EBC20",
        "5AAC36E6531EBDD3",
        "79BD99012C630B20",
        "79BD9A012C630CD3"
      ],
      "decoded_clip_count": 4,
      "primary_clip": {
        "bracket": "26357a000",
        "clip_hash": "79BD9A012C630CD3",
        "adef_slot": 0,
        "adef_sub": 0,
        "adef_frames": 515,
        "frames": 516,
        "basis": "adef-slot-0"
      },
      "missing_segments": [],
      "orphan_clips": []
    },
    {
      "id": "middle-rope-bomaye",
      "move_name": "Middle Rope Bomaye",
      "pack": "golden-modders",
      "move_file": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Middle Rope Bomaye/Middle_Rope_Bomaye.move",
      "move_bytes": 448,
      "clip_ids": [],
      "adef_clip_ids": [
        "40960"
      ],
      "clip_files": [],
      "clip_count": 0,
      "clip_bytes_total": 0,
      "adef_files": [
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Middle Rope Bomaye/40960_0_0_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Middle Rope Bomaye/40960_0_1_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Middle Rope Bomaye/40960_1_0_0.json"
      ],
      "category": "signature",
      "category_confidence": "high",
      "category_source": "inferred-from-move-name-only",
      "launch_spot": "middle_rope",
      "launch_spot_source": "inferred-from-move-name-only",
      "target_state": "corner",
      "target_state_source": "inferred-from-move-name-only",
      "status": "defs-only",
      "staged": false,
      "decoded": false,
      "decoded_clip_json": null,
      "registry_status": "DEFS-ONLY — no .clip files shipped; .move + Adefs only, reuses stock 2K26 clips by ID",
      "note": "Middle-rope knee; opponent in the corner. DEFS-ONLY: no .clip shipped.",
      "decoded_clip_hashes": [],
      "decoded_clip_count": 0,
      "primary_clip": null,
      "missing_segments": [
        {
          "slot": 0,
          "sub": 0,
          "bracket": "59944a000",
          "adef_frames": 432
        },
        {
          "slot": 0,
          "sub": 1,
          "bracket": "59944b000",
          "adef_frames": 432
        },
        {
          "slot": 1,
          "sub": 0,
          "bracket": "45241a000",
          "adef_frames": 400
        }
      ],
      "orphan_clips": []
    },
    {
      "id": "military-press-gts",
      "move_name": "Military Press GTS",
      "pack": "golden-modders",
      "move_file": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Military Press GTS/Military_Press_GTS.move",
      "move_bytes": 448,
      "clip_ids": [],
      "adef_clip_ids": [
        "40942"
      ],
      "clip_files": [],
      "clip_count": 0,
      "clip_bytes_total": 0,
      "adef_files": [
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Military Press GTS/40942_0_0_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Military Press GTS/40942_0_1_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Military Press GTS/40942_1_0_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Military Press GTS/40942_1_1_0.json"
      ],
      "category": "signature",
      "category_confidence": "medium",
      "category_source": "inferred-from-move-name-only",
      "launch_spot": "standing",
      "launch_spot_source": "inferred-from-move-name-only",
      "target_state": "grappled",
      "target_state_source": "inferred-from-move-name-only",
      "status": "defs-only",
      "staged": false,
      "decoded": false,
      "decoded_clip_json": null,
      "registry_status": "DEFS-ONLY — no .clip files shipped; .move + Adefs only, reuses stock 2K26 clips by ID",
      "note": "Military press into GTS; grappled opponent. DEFS-ONLY: no .clip shipped.",
      "decoded_clip_hashes": [],
      "decoded_clip_count": 0,
      "primary_clip": null,
      "missing_segments": [
        {
          "slot": 0,
          "sub": 0,
          "bracket": "50880a000",
          "adef_frames": 466
        },
        {
          "slot": 0,
          "sub": 1,
          "bracket": "50880b000",
          "adef_frames": 466
        },
        {
          "slot": 1,
          "sub": 0,
          "bracket": "50725a000",
          "adef_frames": 440
        },
        {
          "slot": 1,
          "sub": 1,
          "bracket": "50725b000",
          "adef_frames": 440
        }
      ],
      "orphan_clips": []
    },
    {
      "id": "naomi-s-extended-letter",
      "move_name": "Naomi's Extended Letter",
      "pack": "golden-modders",
      "move_file": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Naomi's Extended Letter/Naomi's_Extended_Letter.move",
      "move_bytes": 456,
      "clip_ids": [
        "26360"
      ],
      "adef_clip_ids": [
        "26360"
      ],
      "clip_files": [
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Naomi's Extended Letter/Clip #26360 [10559500793084656627].clip",
          "bytes": 28024,
          "sha256": "5679242cb5ee9025be345d785574b8251c5111a9a776c129c345eb3abb7785d9"
        },
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Naomi's Extended Letter/Clip #26360 [10559501892596284838].clip",
          "bytes": 9384,
          "sha256": "89891f014f5769922b3d767542a7d17af2242f9aa826fac311444f7c60f97cd2"
        },
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Naomi's Extended Letter/Clip #26360 [10559502992107913049].clip",
          "bytes": 36536,
          "sha256": "fc98595df972c6df3bdcf3ff4bd928507e98ec5fbc688bd09b695d0d0247b779"
        },
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Naomi's Extended Letter/Clip #26360 [5167016421841554916].clip",
          "bytes": 27472,
          "sha256": "12f081490a0e9af78766c14706d101cce2f483d5d72aa69ae077187e6ad1e0eb"
        },
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Naomi's Extended Letter/Clip #26360 [5167019720376439549].clip",
          "bytes": 8976,
          "sha256": "9eaf230b98194e78b1d64d21cfdc3136d39b14df7110ed450978bdecb8d78312"
        }
      ],
      "clip_count": 5,
      "clip_bytes_total": 110392,
      "adef_files": [
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Naomi's Extended Letter/26360_0_0_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Naomi's Extended Letter/26360_1_0_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Naomi's Extended Letter/26360_1_1_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Naomi's Extended Letter/26360_2_0_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Naomi's Extended Letter/26360_2_1_0.json"
      ],
      "category": "signature",
      "category_confidence": "low",
      "category_source": "inferred-from-move-name-only",
      "launch_spot": "standing",
      "launch_spot_source": "inferred-from-move-name-only",
      "target_state": "grappled",
      "target_state_source": "inferred-from-move-name-only",
      "status": "decoded",
      "staged": false,
      "decoded": true,
      "decoded_clip_json": "decoded/928AE40651443F59.json",
      "registry_status": "IN HAND, UNDECODED",
      "note": "Name gives no launch/target; unconfirmed.",
      "decoded_clip_hashes": [
        "47B4EE0F4479CDE4",
        "47B4F10F4479D2FD",
        "928AE20651443BF3",
        "928AE30651443DA6",
        "928AE40651443F59"
      ],
      "decoded_clip_count": 5,
      "primary_clip": {
        "bracket": "26360a000",
        "clip_hash": "928AE40651443F59",
        "adef_slot": 0,
        "adef_sub": 0,
        "adef_frames": 366,
        "frames": 367,
        "basis": "adef-slot-0"
      },
      "missing_segments": [],
      "orphan_clips": []
    },
    {
      "id": "overwatch",
      "move_name": "Overwatch",
      "pack": "golden-modders",
      "move_file": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Overwatch/Overwatch.move",
      "move_bytes": 440,
      "clip_ids": [
        "40950"
      ],
      "adef_clip_ids": [
        "40950"
      ],
      "clip_files": [
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Overwatch/Clip #40950 [2576155025504784691].clip",
          "bytes": 22128,
          "sha256": "a736580950a1a02a1929f70f4dad624035ab30b61dc117d5e0b440d013ede682"
        },
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Overwatch/Clip #40950 [2576158324039669324].clip",
          "bytes": 32280,
          "sha256": "220b181a992fbe85251d10209d9b486441204ab54d2cb9065e57db3a98c80e7d"
        },
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Overwatch/Clip #40950 [4784293347759302176].clip",
          "bytes": 22248,
          "sha256": "05753c8b85651d8c3ed443a08b90ac4dac343246609afc2ecadf6805c0cb4a04"
        },
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Overwatch/Clip #40950 [4784298845317443231].clip",
          "bytes": 24640,
          "sha256": "0020692c1c2851535334b81964e4e0b6f62c60af91b4a7f70b4c8290ba41bc94"
        }
      ],
      "clip_count": 4,
      "clip_bytes_total": 101296,
      "adef_files": [
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Overwatch/40950_0_0_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Overwatch/40950_0_1_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Overwatch/40950_5_0_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Overwatch/40950_5_1_0.json"
      ],
      "category": "regular",
      "category_confidence": "low",
      "category_source": "inferred-from-move-name-only",
      "launch_spot": "standing",
      "launch_spot_source": "inferred-from-move-name-only",
      "target_state": "standing",
      "target_state_source": "inferred-from-move-name-only",
      "status": "decoded",
      "staged": false,
      "decoded": true,
      "decoded_clip_json": "decoded/23C05A58BD8CD64C.json",
      "registry_status": "IN HAND, UNDECODED",
      "note": "Name gives no launch/target; unconfirmed.",
      "decoded_clip_hashes": [
        "23C05758BD8CD133",
        "23C05A58BD8CD64C",
        "4265397396752620",
        "42653E7396752E9F"
      ],
      "decoded_clip_count": 4,
      "primary_clip": {
        "bracket": "40950a000",
        "clip_hash": "23C05A58BD8CD64C",
        "adef_slot": 0,
        "adef_sub": 0,
        "adef_frames": 445,
        "frames": 446,
        "basis": "adef-slot-0"
      },
      "missing_segments": [],
      "orphan_clips": []
    },
    {
      "id": "project-angle",
      "move_name": "Project Angle",
      "pack": "golden-modders",
      "move_file": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Project Angle/Project_Angle.move",
      "move_bytes": 464,
      "clip_ids": [],
      "adef_clip_ids": [
        "40943"
      ],
      "clip_files": [],
      "clip_count": 0,
      "clip_bytes_total": 0,
      "adef_files": [
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Project Angle/40943_0_0_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Project Angle/40943_0_1_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Project Angle/40943_1_0_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Project Angle/40943_1_1_0.json"
      ],
      "category": "regular",
      "category_confidence": "low",
      "category_source": "inferred-from-move-name-only",
      "launch_spot": "standing",
      "launch_spot_source": "inferred-from-move-name-only",
      "target_state": "grappled",
      "target_state_source": "inferred-from-move-name-only",
      "status": "defs-only",
      "staged": false,
      "decoded": false,
      "decoded_clip_json": null,
      "registry_status": "DEFS-ONLY — no .clip files shipped; .move + Adefs only, reuses stock 2K26 clips by ID",
      "note": "Reads as an Angle Slam variant; unconfirmed.",
      "decoded_clip_hashes": [],
      "decoded_clip_count": 0,
      "primary_clip": null,
      "missing_segments": [
        {
          "slot": 0,
          "sub": 0,
          "bracket": "50893a000",
          "adef_frames": 825
        },
        {
          "slot": 0,
          "sub": 1,
          "bracket": "50893b000",
          "adef_frames": 825
        },
        {
          "slot": 1,
          "sub": 0,
          "bracket": "51176a000",
          "adef_frames": 345
        },
        {
          "slot": 1,
          "sub": 1,
          "bracket": "51176b000",
          "adef_frames": 345
        }
      ],
      "orphan_clips": []
    },
    {
      "id": "psychosurgery",
      "move_name": "Psychosurgery",
      "pack": "golden-modders",
      "move_file": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Psychosurgery/Psychosurgery.move",
      "move_bytes": 408,
      "clip_ids": [
        "40952"
      ],
      "adef_clip_ids": [
        "40952"
      ],
      "clip_files": [
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Psychosurgery/Clip #40952 [2340308226914040390].clip",
          "bytes": 42872,
          "sha256": "0863c5688d4034f6bf380cafd55b4ce58195de257509836171c22a6d902cfd75"
        },
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Psychosurgery/Clip #40952 [2340309326425668601].clip",
          "bytes": 40216,
          "sha256": "62a2a4f7eb606ba42a33af67bdb166f50288aa3deb6d2e88f315423cec815bb6"
        },
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Psychosurgery/Clip #40952 [9228760633746443586].clip",
          "bytes": 28920,
          "sha256": "ff479a7baee98cbefefa9026bbc498d7028f56287194ed08a84bdaf262683ca5"
        },
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Psychosurgery/Clip #40952 [9228761733258071797].clip",
          "bytes": 46240,
          "sha256": "80567475b46535fa326a693acf74aeffe2256998cb12b20b8d31963464ad67f6"
        }
      ],
      "clip_count": 4,
      "clip_bytes_total": 158248,
      "adef_files": [
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Psychosurgery/40952_0_0_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Psychosurgery/40952_0_1_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Psychosurgery/40952_1_0_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Psychosurgery/40952_1_1_0.json"
      ],
      "category": "finisher",
      "category_confidence": "medium",
      "category_source": "inferred-from-move-name-only",
      "launch_spot": "standing",
      "launch_spot_source": "inferred-from-move-name-only",
      "target_state": "grappled",
      "target_state_source": "inferred-from-move-name-only",
      "status": "decoded",
      "staged": false,
      "decoded": true,
      "decoded_clip_json": "decoded/207A71EED222BA46.json",
      "registry_status": "IN HAND, UNDECODED",
      "note": "Named finisher; grappled opponent.",
      "decoded_clip_hashes": [
        "207A71EED222BA46",
        "207A72EED222BBF9",
        "801324E67B90CD42",
        "801325E67B90CEF5"
      ],
      "decoded_clip_count": 4,
      "primary_clip": {
        "bracket": "40952a000",
        "clip_hash": "207A71EED222BA46",
        "adef_slot": 0,
        "adef_sub": 0,
        "adef_frames": 548,
        "frames": 549,
        "basis": "adef-slot-0"
      },
      "missing_segments": [],
      "orphan_clips": []
    },
    {
      "id": "rainmaker-4",
      "move_name": "Rainmaker 4",
      "pack": "golden-modders",
      "move_file": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rainmaker Variations/Chaos Theory Rainmaker/Rainmaker_4.move",
      "move_bytes": 448,
      "clip_ids": [
        "40958"
      ],
      "adef_clip_ids": [
        "40958"
      ],
      "clip_files": [
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rainmaker Variations/Chaos Theory Rainmaker/Clip #40958 [40958a000].clip",
          "bytes": 31792,
          "sha256": "679ac7b22284530a39ea5827e20ed414184fe835e53c14b35cd387427513982d"
        },
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rainmaker Variations/Chaos Theory Rainmaker/Clip #40958 [40958a001].clip",
          "bytes": 47088,
          "sha256": "8fe3ddba87ec78cb1cdb2d6d34829a22a0d2db498b72ad2e7a39708b50faee61"
        },
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rainmaker Variations/Chaos Theory Rainmaker/Clip #40958 [40958b000].clip",
          "bytes": 29760,
          "sha256": "80bed6a666d04e94cfa7d6732fdafba33025a1b9a7e52b08e217acbeb1213033"
        },
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rainmaker Variations/Chaos Theory Rainmaker/Clip #40958 [40958b001].clip",
          "bytes": 48176,
          "sha256": "c77d7ce6916c816c3d2d78c0eb43cd56d45d35b1b63f9723e104f7aef5fe0013"
        },
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rainmaker Variations/Chaos Theory Rainmaker/Clip #40958 [40958b002].clip",
          "bytes": 15008,
          "sha256": "ca7f93d4f26488c59fd0d4e6cc6a14d212ef35bdc01e54c413c786beea458b05"
        }
      ],
      "clip_count": 5,
      "clip_bytes_total": 171824,
      "adef_files": [
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rainmaker Variations/Chaos Theory Rainmaker/40958_0_0_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rainmaker Variations/Chaos Theory Rainmaker/40958_0_1_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rainmaker Variations/Chaos Theory Rainmaker/40958_1_0_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rainmaker Variations/Chaos Theory Rainmaker/40958_1_1_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rainmaker Variations/Chaos Theory Rainmaker/40958_2_1_0.json"
      ],
      "category": "signature",
      "category_confidence": "high",
      "category_source": "inferred-from-move-name-only",
      "launch_spot": "standing",
      "launch_spot_source": "inferred-from-move-name-only",
      "target_state": "standing",
      "target_state_source": "inferred-from-move-name-only",
      "status": "decoded",
      "staged": false,
      "decoded": true,
      "decoded_clip_json": "decoded/D30C01056FB529D4.json",
      "registry_status": "IN HAND, UNDECODED",
      "note": "Rainmaker variant (Chaos Theory Rainmaker); standing opponent.",
      "decoded_clip_hashes": [
        "D30C01056FB529D4",
        "D30C02056FB52B87",
        "DDC7C41FACB2DA74",
        "DDC7C51FACB2DC27",
        "DDC7C71FACB2DF8D"
      ],
      "decoded_clip_count": 5,
      "primary_clip": {
        "bracket": "40958a000",
        "clip_hash": "D30C01056FB529D4",
        "adef_slot": 0,
        "adef_sub": 0,
        "adef_frames": 515,
        "frames": 516,
        "basis": "adef-slot-0"
      },
      "missing_segments": [],
      "orphan_clips": [
        {
          "bracket": "40958a001",
          "clip_hash": "D30C02056FB52B87",
          "frames": 547
        },
        {
          "bracket": "40958b001",
          "clip_hash": "DDC7C41FACB2DA74",
          "frames": 547
        },
        {
          "bracket": "40958b002",
          "clip_hash": "DDC7C71FACB2DF8D",
          "frames": 243
        }
      ]
    },
    {
      "id": "rainmaker-5",
      "move_name": "Rainmaker 5",
      "pack": "golden-modders",
      "move_file": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rainmaker Variations/Forearm Rainmaker/Rainmaker_5.move",
      "move_bytes": 408,
      "clip_ids": [
        "26363"
      ],
      "adef_clip_ids": [
        "26363"
      ],
      "clip_files": [
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rainmaker Variations/Forearm Rainmaker/Clip #26363 [26363a000].clip",
          "bytes": 18048,
          "sha256": "fadf5451608bf313a10f3b1b0bc2fc9f313534b19501958936b41462f26a4994"
        },
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rainmaker Variations/Forearm Rainmaker/Clip #26363 [26363a001].clip",
          "bytes": 47088,
          "sha256": "dc9ed538e607eb50af4971f961c2cc3277ac8709c874d049e3e6664acbee63d2"
        },
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rainmaker Variations/Forearm Rainmaker/Clip #26363 [26363a010].clip",
          "bytes": 32560,
          "sha256": "1524586315136078baca89d5805396b62d71c9c9f26f41e26f77b14513572c05"
        },
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rainmaker Variations/Forearm Rainmaker/Clip #26363 [26363b001].clip",
          "bytes": 48176,
          "sha256": "139076ba7d32bdfeba5befdb7b464a69b1cf843fda2a8069dfab92b732a47c47"
        },
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rainmaker Variations/Forearm Rainmaker/Clip #26363 [26363b002].clip",
          "bytes": 14760,
          "sha256": "8743259d440531575126ac0b2a3efac80af5faa67a63f19fa401136d40cb5abc"
        },
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rainmaker Variations/Forearm Rainmaker/Clip #26363 [26363b010].clip",
          "bytes": 29944,
          "sha256": "5f7602ca5e69baba796f8cbb0588dd44a75535699a26160278c51f957eb69fee"
        }
      ],
      "clip_count": 6,
      "clip_bytes_total": 190576,
      "adef_files": [
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rainmaker Variations/Forearm Rainmaker/26363_0_0_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rainmaker Variations/Forearm Rainmaker/26363_10_0_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rainmaker Variations/Forearm Rainmaker/26363_10_1_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rainmaker Variations/Forearm Rainmaker/26363_1_0_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rainmaker Variations/Forearm Rainmaker/26363_1_1_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rainmaker Variations/Forearm Rainmaker/26363_2_1_0.json"
      ],
      "category": "signature",
      "category_confidence": "high",
      "category_source": "inferred-from-move-name-only",
      "launch_spot": "standing",
      "launch_spot_source": "inferred-from-move-name-only",
      "target_state": "standing",
      "target_state_source": "inferred-from-move-name-only",
      "status": "decoded",
      "staged": false,
      "decoded": true,
      "decoded_clip_json": "decoded/9F6EBBB6FF708200.json",
      "registry_status": "IN HAND, UNDECODED",
      "note": "Rainmaker variant (Forearm Rainmaker); standing opponent.",
      "decoded_clip_hashes": [
        "69BF39CF64B29A0A",
        "69C29ECF64B57B80",
        "69C2A1CF64B58099",
        "9F6EBBB6FF708200",
        "9F6EBCB6FF7083B3",
        "9F7241B6FF739B89"
      ],
      "decoded_clip_count": 6,
      "primary_clip": {
        "bracket": "26363a000",
        "clip_hash": "9F6EBBB6FF708200",
        "adef_slot": 0,
        "adef_sub": 0,
        "adef_frames": 174,
        "frames": 175,
        "basis": "adef-slot-0"
      },
      "missing_segments": [],
      "orphan_clips": []
    },
    {
      "id": "rainmaker-2",
      "move_name": "Rainmaker 2",
      "pack": "golden-modders",
      "move_file": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rainmaker Variations/Grounded Rainmaker/Rainmaker_2.move",
      "move_bytes": 432,
      "clip_ids": [
        "40955"
      ],
      "adef_clip_ids": [
        "40955"
      ],
      "clip_files": [
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rainmaker Variations/Grounded Rainmaker/Clip #40955 [40955a000].clip",
          "bytes": 30376,
          "sha256": "e150201644c7500cb7991c201a4d2d3518f40e779e1071d0f5b6ce26468cf7db"
        },
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rainmaker Variations/Grounded Rainmaker/Clip #40955 [40955a001].clip",
          "bytes": 47088,
          "sha256": "1585620688490a45252737bfaed5896ba43c53c84e6615d415a0067144e7ce93"
        },
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rainmaker Variations/Grounded Rainmaker/Clip #40955 [40955b000].clip",
          "bytes": 28808,
          "sha256": "312e4037fdaeba881380ce4d2f6d68e7bc70c696730a007ebe408ea8c76c3fb8"
        },
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rainmaker Variations/Grounded Rainmaker/Clip #40955 [40955b001].clip",
          "bytes": 48176,
          "sha256": "b2e16dcb3593dca150802d4bdfec034955936361b5e7c292bca1205cf9059301"
        }
      ],
      "clip_count": 4,
      "clip_bytes_total": 154448,
      "adef_files": [
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rainmaker Variations/Grounded Rainmaker/40955_0_0_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rainmaker Variations/Grounded Rainmaker/40955_0_1_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rainmaker Variations/Grounded Rainmaker/40955_1_0_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rainmaker Variations/Grounded Rainmaker/40955_1_1_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rainmaker Variations/Grounded Rainmaker/40955_2_1_0.json"
      ],
      "category": "signature",
      "category_confidence": "high",
      "category_source": "inferred-from-move-name-only",
      "launch_spot": "standing",
      "launch_spot_source": "inferred-from-move-name-only",
      "target_state": "grounded_down",
      "target_state_source": "inferred-from-move-name-only",
      "status": "decoded",
      "staged": false,
      "decoded": true,
      "decoded_clip_json": "decoded/63002296CDB25E1F.json",
      "registry_status": "IN HAND, UNDECODED",
      "note": "Rainmaker variant (Grounded Rainmaker); downed opponent.",
      "decoded_clip_hashes": [
        "445B3E7BF4CA05CC",
        "445B3F7BF4CA077F",
        "63002196CDB25C6C",
        "63002296CDB25E1F"
      ],
      "decoded_clip_count": 4,
      "primary_clip": {
        "bracket": "40955a000",
        "clip_hash": "63002296CDB25E1F",
        "adef_slot": 0,
        "adef_sub": 0,
        "adef_frames": 449,
        "frames": 450,
        "basis": "adef-slot-0"
      },
      "missing_segments": [
        {
          "slot": 2,
          "sub": 1,
          "bracket": "42008b010",
          "adef_frames": 320
        }
      ],
      "orphan_clips": []
    },
    {
      "id": "rainmaker-3",
      "move_name": "Rainmaker 3",
      "pack": "golden-modders",
      "move_file": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rainmaker Variations/Short Arm Lariats Into Rainmaker/Rainmaker_3.move",
      "move_bytes": 400,
      "clip_ids": [
        "40957"
      ],
      "adef_clip_ids": [
        "40957"
      ],
      "clip_files": [
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rainmaker Variations/Short Arm Lariats Into Rainmaker/Clip #40957 [13845829091866812836].clip",
          "bytes": 26656,
          "sha256": "6c75c25a0878010aa3f6e511feff15b3751efd51b9e4bdd913f1a8fd885ea643"
        },
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rainmaker Variations/Short Arm Lariats Into Rainmaker/Clip #40957 [13845831290890069258].clip",
          "bytes": 73632,
          "sha256": "1dcb6903ce794919e71d0f5771b193bdff643f61e65416c535ff5ab5a21664d6"
        },
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rainmaker Variations/Short Arm Lariats Into Rainmaker/Clip #40957 [13845832390401697469].clip",
          "bytes": 48176,
          "sha256": "48060f3bd9a902c885d81e9c7bd0b9089070b5db6c10073dc91d4ee3c5e19865"
        },
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rainmaker Variations/Short Arm Lariats Into Rainmaker/Clip #40957 [791570488911991142].clip",
          "bytes": 47088,
          "sha256": "69b03016ebc615afb7af823029177ee9e45e29a622cf6758084546469ded05ee"
        },
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rainmaker Variations/Short Arm Lariats Into Rainmaker/Clip #40957 [791571588423619353].clip",
          "bytes": 74696,
          "sha256": "3b390c09b696b744782cee7a31311fde52c9f76943af96a2bccf2d62e7be3dd7"
        }
      ],
      "clip_count": 5,
      "clip_bytes_total": 270248,
      "adef_files": [
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rainmaker Variations/Short Arm Lariats Into Rainmaker/40957_0_0_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rainmaker Variations/Short Arm Lariats Into Rainmaker/40957_0_1_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rainmaker Variations/Short Arm Lariats Into Rainmaker/40957_1_0_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rainmaker Variations/Short Arm Lariats Into Rainmaker/40957_1_1_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rainmaker Variations/Short Arm Lariats Into Rainmaker/40957_2_1_0.json"
      ],
      "category": "signature",
      "category_confidence": "high",
      "category_source": "inferred-from-move-name-only",
      "launch_spot": "standing",
      "launch_spot_source": "inferred-from-move-name-only",
      "target_state": "standing",
      "target_state_source": "inferred-from-move-name-only",
      "status": "decoded",
      "staged": false,
      "decoded": true,
      "decoded_clip_json": "decoded/0AFC3A2A6E481319.json",
      "registry_status": "IN HAND, UNDECODED",
      "note": "Rainmaker variant (Short Arm Lariats Into Rainmaker); standing opponent.",
      "decoded_clip_hashes": [
        "0AFC392A6E481166",
        "0AFC3A2A6E481319",
        "C0264433617DA1A4",
        "C0264633617DA50A",
        "C0264733617DA6BD"
      ],
      "decoded_clip_count": 5,
      "primary_clip": {
        "bracket": "40957a000",
        "clip_hash": "0AFC3A2A6E481319",
        "adef_slot": 0,
        "adef_sub": 0,
        "adef_frames": 840,
        "frames": 841,
        "basis": "adef-slot-0"
      },
      "missing_segments": [],
      "orphan_clips": []
    },
    {
      "id": "rainmaker",
      "move_name": "Rainmaker",
      "pack": "golden-modders",
      "move_file": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rainmaker Variations/Standing Rainmaker/Rainmaker.move",
      "move_bytes": 432,
      "clip_ids": [
        "40949"
      ],
      "adef_clip_ids": [
        "40949"
      ],
      "clip_files": [
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rainmaker Variations/Standing Rainmaker/Clip #40949 [11054288252685165470].clip",
          "bytes": 29352,
          "sha256": "3c9d19d74b97576c33e04a8218f318050bb28836e062d81640ca0775d6aa032d"
        },
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rainmaker Variations/Standing Rainmaker/Clip #40949 [11054289352196793681].clip",
          "bytes": 47088,
          "sha256": "0c54f8a38160fb7175df0fd09c15a5bc5cf5e168c21006a40c64470111b108a0"
        },
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rainmaker Variations/Standing Rainmaker/Clip #40949 [16446805609277113511].clip",
          "bytes": 15008,
          "sha256": "6332ddc5b1ec18337a3b41d43eed9fb394a66ced27bb508ac89b937c86df200d"
        },
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rainmaker Variations/Standing Rainmaker/Clip #40949 [16446806708788741722].clip",
          "bytes": 48176,
          "sha256": "9db6fd040128a521ef089482282034acd863e7c790719ee1c6be8680a7ec2166"
        },
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rainmaker Variations/Standing Rainmaker/Clip #40949 [16446807808300369933].clip",
          "bytes": 29136,
          "sha256": "dcd37de0da7a76cb8f6a90d0f38b112b1479f0785e8a9b6d4cb49352afd89736"
        }
      ],
      "clip_count": 5,
      "clip_bytes_total": 168760,
      "adef_files": [
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rainmaker Variations/Standing Rainmaker/40949_0_0_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rainmaker Variations/Standing Rainmaker/40949_0_1_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rainmaker Variations/Standing Rainmaker/40949_1_0_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rainmaker Variations/Standing Rainmaker/40949_1_1_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rainmaker Variations/Standing Rainmaker/40949_2_1_0.json"
      ],
      "category": "finisher",
      "category_confidence": "high",
      "category_source": "inferred-from-move-name-only",
      "launch_spot": "standing",
      "launch_spot_source": "inferred-from-move-name-only",
      "target_state": "standing",
      "target_state_source": "inferred-from-move-name-only",
      "status": "decoded",
      "staged": false,
      "decoded": true,
      "decoded_clip_json": "decoded/9968B8990212A39E.json",
      "registry_status": "IN HAND, UNDECODED",
      "note": "Standing Rainmaker lariat; standing opponent.",
      "decoded_clip_hashes": [
        "9968B8990212A39E",
        "9968B9990212A551",
        "E43ECA900EDD44A7",
        "E43ECB900EDD465A",
        "E43ECC900EDD480D"
      ],
      "decoded_clip_count": 5,
      "primary_clip": {
        "bracket": "40949a000",
        "clip_hash": "9968B8990212A39E",
        "adef_slot": 0,
        "adef_sub": 0,
        "adef_frames": 337,
        "frames": 338,
        "basis": "adef-slot-0"
      },
      "missing_segments": [],
      "orphan_clips": []
    },
    {
      "id": "raintrigger-2",
      "move_name": "Raintrigger 2",
      "pack": "golden-modders",
      "move_file": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Raintrigger Variations/Forearm Raintrigger/Raintrigger_2.move",
      "move_bytes": 408,
      "clip_ids": [
        "26364"
      ],
      "adef_clip_ids": [
        "26364"
      ],
      "clip_files": [
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Raintrigger Variations/Forearm Raintrigger/Clip #26364 [26364a000].clip",
          "bytes": 18048,
          "sha256": "c796b146766404c8bb3984740483ea808bee9225ad3fbd54815d116f09b4e115"
        },
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Raintrigger Variations/Forearm Raintrigger/Clip #26364 [26364a001].clip",
          "bytes": 29352,
          "sha256": "e72c5f2d270613c2126351c73eaa348cf272b74254bcc96e53b475180ae4c22b"
        },
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Raintrigger Variations/Forearm Raintrigger/Clip #26364 [26364a010].clip",
          "bytes": 32560,
          "sha256": "bc3c2e2271f5c52e8f4a240c884d5e35130f0047b5ff89867ade54e7b6cc81aa"
        },
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Raintrigger Variations/Forearm Raintrigger/Clip #26364 [26364b001].clip",
          "bytes": 29136,
          "sha256": "3b1f8ad9fd7423896763792803f11bd32c94dcc028dd3b28475975ad20106db7"
        },
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Raintrigger Variations/Forearm Raintrigger/Clip #26364 [26364b010].clip",
          "bytes": 29944,
          "sha256": "016be271b5cf960466d8517f8de655a979a3419dd1efe5cbfcd98b95f8eff0e3"
        }
      ],
      "clip_count": 5,
      "clip_bytes_total": 139040,
      "adef_files": [
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Raintrigger Variations/Forearm Raintrigger/26364_0_0_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Raintrigger Variations/Forearm Raintrigger/26364_10_0_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Raintrigger Variations/Forearm Raintrigger/26364_10_1_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Raintrigger Variations/Forearm Raintrigger/26364_1_0_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Raintrigger Variations/Forearm Raintrigger/26364_1_1_0.json"
      ],
      "category": "signature",
      "category_confidence": "high",
      "category_source": "inferred-from-move-name-only",
      "launch_spot": "standing",
      "launch_spot_source": "inferred-from-move-name-only",
      "target_state": "standing",
      "target_state_source": "inferred-from-move-name-only",
      "status": "decoded",
      "staged": false,
      "decoded": true,
      "decoded_clip_json": "decoded/EF29B2C70EA98225.json",
      "registry_status": "IN HAND, UNDECODED",
      "note": "Raintrigger variant (Forearm Raintrigger); standing opponent.",
      "decoded_clip_hashes": [
        "8F917FCF653C48A9",
        "8F9484CF653E86FF",
        "EF26ACC70EA7421C",
        "EF29B1C70EA98072",
        "EF29B2C70EA98225"
      ],
      "decoded_clip_count": 5,
      "primary_clip": {
        "bracket": "26364a000",
        "clip_hash": "EF29B2C70EA98225",
        "adef_slot": 0,
        "adef_sub": 0,
        "adef_frames": 174,
        "frames": 175,
        "basis": "adef-slot-0"
      },
      "missing_segments": [],
      "orphan_clips": []
    },
    {
      "id": "raintrigger",
      "move_name": "Raintrigger",
      "pack": "golden-modders",
      "move_file": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Raintrigger Variations/Raintrigger/Raintrigger.move",
      "move_bytes": 432,
      "clip_ids": [
        "40956"
      ],
      "adef_clip_ids": [
        "40956"
      ],
      "clip_files": [
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Raintrigger Variations/Raintrigger/Clip #40956 [15827444701069545050].clip",
          "bytes": 30376,
          "sha256": "ed9ff9b7788a83b1e7dd8ce0213694da8506c3d9e9e15153135ead16c70b2eb5"
        },
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Raintrigger Variations/Raintrigger/Clip #40956 [15827445800581173261].clip",
          "bytes": 29352,
          "sha256": "d44a940ca9df9d2e0a0aefa96fc1e79f38a43240dcd6dd800c6fe8cc6c6302f6"
        },
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Raintrigger Variations/Raintrigger/Clip #40956 [8879361316900130870].clip",
          "bytes": 29136,
          "sha256": "7b3ee166779b48498aa553ce566e62c6d3322820be325ad2cf006224882f4db5"
        },
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Raintrigger Variations/Raintrigger/Clip #40956 [8879362416411759081].clip",
          "bytes": 28808,
          "sha256": "4f6305ee6fa94251c5e2cb425c50731d035572733c890db2358d9faa8652cb04"
        }
      ],
      "clip_count": 4,
      "clip_bytes_total": 117672,
      "adef_files": [
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Raintrigger Variations/Raintrigger/40956_0_0_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Raintrigger Variations/Raintrigger/40956_0_1_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Raintrigger Variations/Raintrigger/40956_1_0_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Raintrigger Variations/Raintrigger/40956_1_1_0.json"
      ],
      "category": "finisher",
      "category_confidence": "high",
      "category_source": "inferred-from-move-name-only",
      "launch_spot": "standing",
      "launch_spot_source": "inferred-from-move-name-only",
      "target_state": "standing",
      "target_state_source": "inferred-from-move-name-only",
      "status": "decoded",
      "staged": false,
      "decoded": true,
      "decoded_clip_json": "decoded/DBA6611925638E5A.json",
      "registry_status": "IN HAND, UNDECODED",
      "note": "Raintrigger knee; standing opponent.",
      "decoded_clip_hashes": [
        "7B39D412A62D5036",
        "7B39D512A62D51E9",
        "DBA6611925638E5A",
        "DBA662192563900D"
      ],
      "decoded_clip_count": 4,
      "primary_clip": {
        "bracket": "40956a000",
        "clip_hash": "DBA6611925638E5A",
        "adef_slot": 0,
        "adef_sub": 0,
        "adef_frames": 449,
        "frames": 450,
        "basis": "adef-slot-0"
      },
      "missing_segments": [],
      "orphan_clips": []
    },
    {
      "id": "remigiri",
      "move_name": "Remigiri",
      "pack": "golden-modders",
      "move_file": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Remigiri/Remigiri.move",
      "move_bytes": 440,
      "clip_ids": [
        "40953"
      ],
      "adef_clip_ids": [
        "40953"
      ],
      "clip_files": [
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Remigiri/Clip #40953 [40953a000].clip",
          "bytes": 28344,
          "sha256": "ac7f6e0ea11da61d8222109b87dc768316f6e514db6a45d6dae483dd16843818"
        },
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Remigiri/Clip #40953 [40953a050].clip",
          "bytes": 23328,
          "sha256": "bcd9d8dc8b6bc8d598b87abd485bbd9848e45d29510578147f56e84e73b0d95f"
        },
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Remigiri/Clip #40953 [40953b050].clip",
          "bytes": 16904,
          "sha256": "1a61d73dfa725893211a6346b87bc15c27b86e479469fac3bdad6cdeabba5f6d"
        }
      ],
      "clip_count": 3,
      "clip_bytes_total": 68576,
      "adef_files": [
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Remigiri/40953_0_0_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Remigiri/40953_50_0_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Remigiri/40953_50_1_0.json"
      ],
      "category": "regular",
      "category_confidence": "low",
      "category_source": "inferred-from-move-name-only",
      "launch_spot": "standing",
      "launch_spot_source": "inferred-from-move-name-only",
      "target_state": "standing",
      "target_state_source": "inferred-from-move-name-only",
      "status": "decoded",
      "staged": false,
      "decoded": true,
      "decoded_clip_json": "decoded/679B08EB2BAD55E5.json",
      "registry_status": "IN HAND, UNDECODED",
      "note": "Name gives no launch/target; unconfirmed.",
      "decoded_clip_hashes": [
        "07F862F38237047B",
        "678A0AEB2B9EE618",
        "679B08EB2BAD55E5"
      ],
      "decoded_clip_count": 3,
      "primary_clip": {
        "bracket": "40953a000",
        "clip_hash": "679B08EB2BAD55E5",
        "adef_slot": 0,
        "adef_sub": 0,
        "adef_frames": 260,
        "frames": 261,
        "basis": "adef-slot-0"
      },
      "missing_segments": [
        {
          "slot": 50,
          "sub": 1,
          "bracket": "39963b010",
          "adef_frames": 250
        }
      ],
      "orphan_clips": [
        {
          "bracket": "40953b050",
          "clip_hash": "07F862F38237047B",
          "frames": 227
        }
      ]
    },
    {
      "id": "resident-evil",
      "move_name": "Resident Evil",
      "pack": "golden-modders",
      "move_file": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Resident Evil/Resident_Evil.move",
      "move_bytes": 464,
      "clip_ids": [
        "40945"
      ],
      "adef_clip_ids": [
        "40945"
      ],
      "clip_files": [
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Resident Evil/Clip #40945 [11756929498935508426].clip",
          "bytes": 49232,
          "sha256": "2221b69e805a97c9b6081ed9b7e9fbbff71da3b93f195e5c209dd083b2f54f45"
        },
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Resident Evil/Clip #40945 [11756930598447136637].clip",
          "bytes": 29872,
          "sha256": "1ee326f950be45e116ad636c642a1b055b44488beef5f76035c0c32ba8b15cf3"
        },
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Resident Evil/Clip #40945 [17149412770666981926].clip",
          "bytes": 33768,
          "sha256": "ccd0eb6ec460553ab1a035d4edbf17dd8ea729887a4756676d460a726616bf50"
        },
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Resident Evil/Clip #40945 [17149413870178610137].clip",
          "bytes": 52256,
          "sha256": "c4d8dd6b1d7b2e5962772cecc1308aa90d5c080a2f48bcfde08ace2ac3f157fe"
        }
      ],
      "clip_count": 4,
      "clip_bytes_total": 165128,
      "adef_files": [
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Resident Evil/40945_0_0_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Resident Evil/40945_0_1_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Resident Evil/40945_1_0_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Resident Evil/40945_1_1_0.json"
      ],
      "category": "regular",
      "category_confidence": "low",
      "category_source": "inferred-from-move-name-only",
      "launch_spot": "standing",
      "launch_spot_source": "inferred-from-move-name-only",
      "target_state": "standing",
      "target_state_source": "inferred-from-move-name-only",
      "status": "decoded",
      "staged": false,
      "decoded": true,
      "decoded_clip_json": "decoded/A3290116A15CBDCA.json",
      "registry_status": "IN HAND, UNDECODED",
      "note": "Name gives no launch/target; unconfirmed.",
      "decoded_clip_hashes": [
        "A3290116A15CBDCA",
        "A3290216A15CBF7D",
        "EDFEF40DAE272A26",
        "EDFEF50DAE272BD9"
      ],
      "decoded_clip_count": 4,
      "primary_clip": {
        "bracket": "40945a000",
        "clip_hash": "A3290116A15CBDCA",
        "adef_slot": 0,
        "adef_sub": 0,
        "adef_frames": 825,
        "frames": 826,
        "basis": "adef-slot-0"
      },
      "missing_segments": [],
      "orphan_clips": []
    },
    {
      "id": "rope-walking-coup-de-grace",
      "move_name": "Rope Walking Coup De Grace",
      "pack": "golden-modders",
      "move_file": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rope Walk Coup De Grace/Rope_Walking_Coup_De_Grace.move",
      "move_bytes": 472,
      "clip_ids": [
        "40944"
      ],
      "adef_clip_ids": [
        "40944"
      ],
      "clip_files": [
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rope Walk Coup De Grace/Clip #40944 [40944a000].clip",
          "bytes": 46088,
          "sha256": "df37714e28f66715372a7f5e1e247e560ff1755ded46e190f771a67f06297367"
        },
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rope Walk Coup De Grace/Clip #40944 [40944a001].clip",
          "bytes": 29888,
          "sha256": "ce5ec6183c0e252722362b31e638d6732fe2e225ef6ca30deb698b8731706c33"
        },
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rope Walk Coup De Grace/Clip #40944 [40944a030].clip",
          "bytes": 20272,
          "sha256": "e0697304aad0d2e89cf989b1cc17307ee017173441966e1b6fece18bea682f49"
        },
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rope Walk Coup De Grace/Clip #40944 [40944a040].clip",
          "bytes": 15864,
          "sha256": "74f83d62b4e405bb84b66cfd812e5f2c5df55b5daf971a8cf727f27d8872cd35"
        },
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rope Walk Coup De Grace/Clip #40944 [40944b030].clip",
          "bytes": 17200,
          "sha256": "e58a868e57b80dff73b33cffa2a2f7ef231592d9a725520043f1eaf47b059342"
        },
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rope Walk Coup De Grace/Clip #40944 [40944b040].clip",
          "bytes": 13408,
          "sha256": "1f12448c58f363fa773d3f4130f7d2dddefbd3e34662975e472924eae6c54306"
        }
      ],
      "clip_count": 6,
      "clip_bytes_total": 142720,
      "adef_files": [
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rope Walk Coup De Grace/40944_0_0_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rope Walk Coup De Grace/40944_1_0_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rope Walk Coup De Grace/40944_30_0_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rope Walk Coup De Grace/40944_30_1_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rope Walk Coup De Grace/40944_40_0_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Rope Walk Coup De Grace/40944_40_1_0.json"
      ],
      "category": "finisher",
      "category_confidence": "high",
      "category_source": "inferred-from-move-name-only",
      "launch_spot": "top_rope",
      "launch_spot_source": "inferred-from-move-name-only",
      "target_state": "grounded_down",
      "target_state_source": "inferred-from-move-name-only",
      "status": "decoded",
      "staged": true,
      "decoded": true,
      "decoded_clip_json": "decoded/D58757125E448A96.json",
      "registry_status": "IN HAND, UNDECODED",
      "note": "Walks the ropes, dives onto a downed opponent.",
      "decoded_clip_hashes": [
        "8AADDE1B517704B1",
        "8ABEDC1B5185747E",
        "D58757125E448A96",
        "D58758125E448C49",
        "D58ADE125E47A5D2",
        "D594F0125E5018ED"
      ],
      "decoded_clip_count": 6,
      "primary_clip": {
        "bracket": "45139a000",
        "clip_hash": "D58757125E448A96",
        "adef_slot": 1,
        "adef_sub": 0,
        "adef_frames": 345,
        "frames": 346,
        "basis": "payload-identity: file [40944a001] decodes sample-identical (t/q) to Coup De Grace 2 45139a000 (3F4D42E950B75DE4); Adef slot-1 clip 45139a000 is in hand under the Rope Walk header id"
      },
      "missing_segments": [
        {
          "slot": 0,
          "sub": 0,
          "bracket": "61000a000",
          "adef_frames": 200
        },
        {
          "slot": 30,
          "sub": 0,
          "bracket": "45139a030",
          "adef_frames": 237
        },
        {
          "slot": 30,
          "sub": 1,
          "bracket": "45139b030",
          "adef_frames": 237
        },
        {
          "slot": 40,
          "sub": 1,
          "bracket": "45139b040",
          "adef_frames": 227
        }
      ],
      "orphan_clips": [
        {
          "bracket": "40944a000",
          "clip_hash": "D58758125E448C49",
          "frames": 491
        },
        {
          "bracket": "40944a001",
          "clip_hash": "D58757125E448A96",
          "frames": 346
        },
        {
          "bracket": "40944a030",
          "clip_hash": "D58ADE125E47A5D2",
          "frames": 238
        },
        {
          "bracket": "40944a040",
          "clip_hash": "D594F0125E5018ED",
          "frames": 228
        },
        {
          "bracket": "40944b030",
          "clip_hash": "8AADDE1B517704B1",
          "frames": 238
        },
        {
          "bracket": "40944b040",
          "clip_hash": "8ABEDC1B5185747E",
          "frames": 228
        }
      ]
    },
    {
      "id": "sacred-silence",
      "move_name": "Sacred Silence",
      "pack": "golden-modders",
      "move_file": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Sacred Silence/Sacred_Silence.move",
      "move_bytes": 464,
      "clip_ids": [],
      "adef_clip_ids": [
        "40948"
      ],
      "clip_files": [],
      "clip_count": 0,
      "clip_bytes_total": 0,
      "adef_files": [
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Sacred Silence/40948_0_0_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Sacred Silence/40948_25_0_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Sacred Silence/40948_25_1_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Sacred Silence/40948_26_0_0.json"
      ],
      "category": "regular",
      "category_confidence": "low",
      "category_source": "inferred-from-move-name-only",
      "launch_spot": "standing",
      "launch_spot_source": "inferred-from-move-name-only",
      "target_state": "standing",
      "target_state_source": "inferred-from-move-name-only",
      "status": "defs-only",
      "staged": false,
      "decoded": false,
      "decoded_clip_json": null,
      "registry_status": "DEFS-ONLY — no .clip files shipped; .move + Adefs only, reuses stock 2K26 clips by ID",
      "note": "Name gives no launch/target; unconfirmed. DEFS-ONLY: no .clip shipped.",
      "decoded_clip_hashes": [],
      "decoded_clip_count": 0,
      "primary_clip": null,
      "missing_segments": [
        {
          "slot": 0,
          "sub": 0,
          "bracket": "42861a000",
          "adef_frames": 235
        },
        {
          "slot": 25,
          "sub": 0,
          "bracket": "42877a025",
          "adef_frames": 591
        },
        {
          "slot": 25,
          "sub": 1,
          "bracket": "42877b025",
          "adef_frames": 591
        },
        {
          "slot": 26,
          "sub": 0,
          "bracket": "42215a025",
          "adef_frames": 215
        }
      ],
      "orphan_clips": []
    },
    {
      "id": "saiba-express",
      "move_name": "Saiba Express",
      "pack": "golden-modders",
      "move_file": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Saiba Express/Saiba_Express.move",
      "move_bytes": 440,
      "clip_ids": [],
      "adef_clip_ids": [
        "40941"
      ],
      "clip_files": [],
      "clip_count": 0,
      "clip_bytes_total": 0,
      "adef_files": [
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Saiba Express/40941_0_0_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Saiba Express/40941_0_1_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Saiba Express/40941_1_0_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Saiba Express/40941_1_1_0.json"
      ],
      "category": "regular",
      "category_confidence": "low",
      "category_source": "inferred-from-move-name-only",
      "launch_spot": "standing",
      "launch_spot_source": "inferred-from-move-name-only",
      "target_state": "standing",
      "target_state_source": "inferred-from-move-name-only",
      "status": "defs-only",
      "staged": false,
      "decoded": false,
      "decoded_clip_json": null,
      "registry_status": "DEFS-ONLY — no .clip files shipped; .move + Adefs only, reuses stock 2K26 clips by ID",
      "note": "Name gives no launch/target; unconfirmed. DEFS-ONLY: no .clip shipped.",
      "decoded_clip_hashes": [],
      "decoded_clip_count": 0,
      "primary_clip": null,
      "missing_segments": [
        {
          "slot": 0,
          "sub": 0,
          "bracket": "50938a000",
          "adef_frames": 991
        },
        {
          "slot": 0,
          "sub": 1,
          "bracket": "50938b000",
          "adef_frames": 991
        },
        {
          "slot": 1,
          "sub": 0,
          "bracket": "50706a000",
          "adef_frames": 451
        },
        {
          "slot": 1,
          "sub": 1,
          "bracket": "50706b000",
          "adef_frames": 451
        }
      ],
      "orphan_clips": []
    },
    {
      "id": "sandie-driver-3",
      "move_name": "Sandie Driver 3",
      "pack": "golden-modders",
      "move_file": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Sandie Driver 3/Sandie_Driver_3.move",
      "move_bytes": 448,
      "clip_ids": [],
      "adef_clip_ids": [
        "40951"
      ],
      "clip_files": [],
      "clip_count": 0,
      "clip_bytes_total": 0,
      "adef_files": [
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Sandie Driver 3/40951_0_0_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Sandie Driver 3/40951_0_1_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Sandie Driver 3/40951_1_0_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Sandie Driver 3/40951_1_1_0.json"
      ],
      "category": "regular",
      "category_confidence": "medium",
      "category_source": "inferred-from-move-name-only",
      "launch_spot": "standing",
      "launch_spot_source": "inferred-from-move-name-only",
      "target_state": "grappled",
      "target_state_source": "inferred-from-move-name-only",
      "status": "defs-only",
      "staged": false,
      "decoded": false,
      "decoded_clip_json": null,
      "registry_status": "DEFS-ONLY — no .clip files shipped; .move + Adefs only, reuses stock 2K26 clips by ID",
      "note": "Driver variant; grappled opponent. Owner to confirm finisher vs regular. DEFS-ONLY: no .clip shipped.",
      "decoded_clip_hashes": [],
      "decoded_clip_count": 0,
      "primary_clip": null,
      "missing_segments": [
        {
          "slot": 0,
          "sub": 0,
          "bracket": "50909a000",
          "adef_frames": 345
        },
        {
          "slot": 0,
          "sub": 1,
          "bracket": "50909b000",
          "adef_frames": 345
        },
        {
          "slot": 1,
          "sub": 0,
          "bracket": "51158a000",
          "adef_frames": 750
        },
        {
          "slot": 1,
          "sub": 1,
          "bracket": "51158b000",
          "adef_frames": 745
        }
      ],
      "orphan_clips": []
    },
    {
      "id": "snap-snatch-northern-lights-bomb",
      "move_name": "Snap Snatch Northern Lights Bomb",
      "pack": "golden-modders",
      "move_file": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Snap Snatch Northern Lights Bomb/Snap_Snatch_Northern_Lights_Bomb.move",
      "move_bytes": 424,
      "clip_ids": [
        "26361"
      ],
      "adef_clip_ids": [
        "26361"
      ],
      "clip_files": [
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Snap Snatch Northern Lights Bomb/Clip #26361 [18263370018712849782].clip",
          "bytes": 21592,
          "sha256": "417eb4557298cbdb03772f1858305534e2afc977ff6054033609c215d043b044"
        },
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Snap Snatch Northern Lights Bomb/Clip #26361 [18263371118224477993].clip",
          "bytes": 29968,
          "sha256": "e29182f70903c03df4a677a5b3ae6064b90d15a69366ae16680cb8901b36a0da"
        },
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Snap Snatch Northern Lights Bomb/Clip #26361 [18270988534783210001].clip",
          "bytes": 7920,
          "sha256": "7be29e2776e45193439fb4ffaf63bd3499d6cc48c01e93c5340b0ddac477ab1c"
        },
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Snap Snatch Northern Lights Bomb/Clip #26361 [6756951175125569330].clip",
          "bytes": 8392,
          "sha256": "9df6c09b63ff45f52af47d276a2dd70c23ad65a1616060a35eb8b6b723ce3c13"
        },
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Snap Snatch Northern Lights Bomb/Clip #26361 [6764709329172712346].clip",
          "bytes": 32000,
          "sha256": "d1bc04a4ea0f8f4d8fd2fd523b26a72a31315dd9cd12ec8f69f073ccd44906ef"
        },
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Snap Snatch Northern Lights Bomb/Clip #26361 [6764710428684340557].clip",
          "bytes": 26336,
          "sha256": "5fd5b2e356d920f5e57235aebadd858495f59b1d78f49ec9880d3cfd376e8c96"
        }
      ],
      "clip_count": 6,
      "clip_bytes_total": 126208,
      "adef_files": [
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Snap Snatch Northern Lights Bomb/26361_0_0_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Snap Snatch Northern Lights Bomb/26361_0_1_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Snap Snatch Northern Lights Bomb/26361_1_0_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Snap Snatch Northern Lights Bomb/26361_1_1_0.json"
      ],
      "category": "signature",
      "category_confidence": "medium",
      "category_source": "inferred-from-move-name-only",
      "launch_spot": "standing",
      "launch_spot_source": "inferred-from-move-name-only",
      "target_state": "grappled",
      "target_state_source": "inferred-from-move-name-only",
      "status": "decoded",
      "staged": false,
      "decoded": true,
      "decoded_clip_json": "decoded/5DE1134B3E1C4B9A.json",
      "registry_status": "IN HAND, UNDECODED",
      "note": "Northern Lights bomb; grappled opponent.",
      "decoded_clip_hashes": [
        "5DC5834B3E048F32",
        "5DE1134B3E1C4B9A",
        "5DE1144B3E1C4D4D",
        "FD748644BEE60D76",
        "FD748744BEE60F29",
        "FD8F9744BEFCF211"
      ],
      "decoded_clip_count": 6,
      "primary_clip": {
        "bracket": "26361a000",
        "clip_hash": "5DE1134B3E1C4B9A",
        "adef_slot": 0,
        "adef_sub": 0,
        "adef_frames": 330,
        "frames": 331,
        "basis": "adef-slot-0"
      },
      "missing_segments": [],
      "orphan_clips": [
        {
          "bracket": "18270988534783210001",
          "clip_hash": "FD8F9744BEFCF211",
          "frames": 126
        },
        {
          "bracket": "6756951175125569330",
          "clip_hash": "5DC5834B3E048F32",
          "frames": 126
        }
      ]
    },
    {
      "id": "standing-lawn-dart",
      "move_name": "Standing Lawn Dart",
      "pack": "golden-modders",
      "move_file": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Standing Lawn Dart/Standing_Lawn_Dart.move",
      "move_bytes": 456,
      "clip_ids": [],
      "adef_clip_ids": [
        "40947"
      ],
      "clip_files": [],
      "clip_count": 0,
      "clip_bytes_total": 0,
      "adef_files": [
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Standing Lawn Dart/40947_0_0_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Standing Lawn Dart/40947_0_1_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Standing Lawn Dart/40947_1_0_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Standing Lawn Dart/40947_1_1_0.json"
      ],
      "category": "regular",
      "category_confidence": "medium",
      "category_source": "inferred-from-move-name-only",
      "launch_spot": "standing",
      "launch_spot_source": "inferred-from-move-name-only",
      "target_state": "grappled",
      "target_state_source": "inferred-from-move-name-only",
      "status": "defs-only",
      "staged": false,
      "decoded": false,
      "decoded_clip_json": null,
      "registry_status": "DEFS-ONLY — no .clip files shipped; .move + Adefs only, reuses stock 2K26 clips by ID",
      "note": "Throw into the corner/ropes; grappled opponent. DEFS-ONLY: no .clip shipped.",
      "decoded_clip_hashes": [],
      "decoded_clip_count": 0,
      "primary_clip": null,
      "missing_segments": [
        {
          "slot": 0,
          "sub": 0,
          "bracket": "50586a000",
          "adef_frames": 409
        },
        {
          "slot": 0,
          "sub": 1,
          "bracket": "50586b000",
          "adef_frames": 409
        },
        {
          "slot": 1,
          "sub": 0,
          "bracket": "59969a000",
          "adef_frames": 515
        },
        {
          "slot": 1,
          "sub": 1,
          "bracket": "59969b000",
          "adef_frames": 515
        }
      ],
      "orphan_clips": []
    },
    {
      "id": "switchblade-combo",
      "move_name": "Switchblade Combo",
      "pack": "golden-modders",
      "move_file": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Switchblade Combo/Switchblade_Combo.move",
      "move_bytes": 424,
      "clip_ids": [],
      "adef_clip_ids": [
        "40962"
      ],
      "clip_files": [],
      "clip_count": 0,
      "clip_bytes_total": 0,
      "adef_files": [
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Switchblade Combo/40962_0_0_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Switchblade Combo/40962_0_1_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Switchblade Combo/40962_1_0_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Switchblade Combo/40962_1_1_0.json"
      ],
      "category": "signature",
      "category_confidence": "medium",
      "category_source": "inferred-from-move-name-only",
      "launch_spot": "standing",
      "launch_spot_source": "inferred-from-move-name-only",
      "target_state": "standing",
      "target_state_source": "inferred-from-move-name-only",
      "status": "defs-only",
      "staged": false,
      "decoded": false,
      "decoded_clip_json": null,
      "registry_status": "DEFS-ONLY — no .clip files shipped; .move + Adefs only, reuses stock 2K26 clips by ID",
      "note": "Combo; standing opponent. DEFS-ONLY: no .clip shipped.",
      "decoded_clip_hashes": [],
      "decoded_clip_count": 0,
      "primary_clip": null,
      "missing_segments": [
        {
          "slot": 0,
          "sub": 0,
          "bracket": "50343a000",
          "adef_frames": 585
        },
        {
          "slot": 0,
          "sub": 1,
          "bracket": "50343b000",
          "adef_frames": 585
        },
        {
          "slot": 1,
          "sub": 0,
          "bracket": "50947a000",
          "adef_frames": 375
        },
        {
          "slot": 1,
          "sub": 1,
          "bracket": "50947b000",
          "adef_frames": 355
        }
      ],
      "orphan_clips": []
    },
    {
      "id": "threetrigger",
      "move_name": "Threetrigger",
      "pack": "golden-modders",
      "move_file": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Threetrigger/Threetrigger.move",
      "move_bytes": 456,
      "clip_ids": [
        "26359"
      ],
      "adef_clip_ids": [
        "26359"
      ],
      "clip_files": [
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Threetrigger/Clip #26359 [3585162669921321578].clip",
          "bytes": 29640,
          "sha256": "ac566ac5fd53eca1560bdc225241cecf1271157d12294a8b56e7ad5bcae75d18"
        },
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Threetrigger/Clip #26359 [8977645941652795078].clip",
          "bytes": 26648,
          "sha256": "cc9524f673082fed7327b0c0e876caa2375b310c1454df44f5afabb359e6e6ea"
        },
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Threetrigger/Clip #26359 [8977647041164423289].clip",
          "bytes": 28976,
          "sha256": "f8597b3d61c5c013976db14df1ee1c2564203b68257fe8758d682b5b519a56d7"
        }
      ],
      "clip_count": 3,
      "clip_bytes_total": 85264,
      "adef_files": [
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Threetrigger/26359_0_0_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Threetrigger/26359_0_1_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Threetrigger/26359_1_0_0.json"
      ],
      "category": "regular",
      "category_confidence": "low",
      "category_source": "inferred-from-move-name-only",
      "launch_spot": "standing",
      "launch_spot_source": "inferred-from-move-name-only",
      "target_state": "standing",
      "target_state_source": "inferred-from-move-name-only",
      "status": "decoded",
      "staged": false,
      "decoded": true,
      "decoded_clip_json": "decoded/7C97026B17713079.json",
      "registry_status": "IN HAND, UNDECODED",
      "note": "Name gives no launch/target; unconfirmed.",
      "decoded_clip_hashes": [
        "31C10E740AA6C26A",
        "7C97016B17712EC6",
        "7C97026B17713079"
      ],
      "decoded_clip_count": 3,
      "primary_clip": {
        "bracket": "26359a000",
        "clip_hash": "7C97026B17713079",
        "adef_slot": 0,
        "adef_sub": 0,
        "adef_frames": 360,
        "frames": 361,
        "basis": "adef-slot-0"
      },
      "missing_segments": [],
      "orphan_clips": []
    },
    {
      "id": "total-karnage",
      "move_name": "Total Karnage",
      "pack": "golden-modders",
      "move_file": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Total Karnage/Total_Karnage.move",
      "move_bytes": 448,
      "clip_ids": [
        "40959"
      ],
      "adef_clip_ids": [
        "40959"
      ],
      "clip_files": [
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Total Karnage/Clip #40959 [40959a000].clip",
          "bytes": 44240,
          "sha256": "67620102ad37d9b889202ef4672bfdac4e5e717f342f36201f2c83ff0cd7ec37"
        },
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Total Karnage/Clip #40959 [40959a001].clip",
          "bytes": 11704,
          "sha256": "bb40b4e31f438251cd69aeb99dead4188c2505b272431176a0c8693cc2db5f13"
        },
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Total Karnage/Clip #40959 [40959b000].clip",
          "bytes": 40856,
          "sha256": "ee2b3a870efd4169f6deaa401ddfc8c2565f0be507dc942cb211b94c9505d521"
        },
        {
          "path": "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Total Karnage/Clip #40959 [40959b001].clip",
          "bytes": 14760,
          "sha256": "0e458e9de7e24068950116740d38f4cf5d4924f7787fd193047ecf6e48350eeb"
        }
      ],
      "clip_count": 4,
      "clip_bytes_total": 111560,
      "adef_files": [
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Total Karnage/40959_0_0_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Total Karnage/40959_0_1_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Total Karnage/40959_1_0_0.json",
        "GOLDEN MODDERS PACK/MODDED MOVES (@ARMITAGETHREE)/Manual Install/Total Karnage/40959_1_1_0.json"
      ],
      "category": "finisher",
      "category_confidence": "medium",
      "category_source": "inferred-from-move-name-only",
      "launch_spot": "standing",
      "launch_spot_source": "inferred-from-move-name-only",
      "target_state": "grappled",
      "target_state_source": "inferred-from-move-name-only",
      "status": "decoded",
      "staged": false,
      "decoded": true,
      "decoded_clip_json": "decoded/0822D1C08339EF73.json",
      "registry_status": "IN HAND, UNDECODED",
      "note": "Named finisher; grappled opponent.",
      "decoded_clip_hashes": [
        "0822D0C08339EDC0",
        "0822D1C08339EF73",
        "3DCEEDA81DF4F440",
        "3DCEEEA81DF4F5F3"
      ],
      "decoded_clip_count": 4,
      "primary_clip": {
        "bracket": "40959a000",
        "clip_hash": "0822D1C08339EF73",
        "adef_slot": 0,
        "adef_sub": 0,
        "adef_frames": 515,
        "frames": 516,
        "basis": "adef-slot-0"
      },
      "missing_segments": [],
      "orphan_clips": []
    }
  ],
  "wiring_updated": "2026-11-22",
  "wiring_note": "27 of 35 moves decoded (all 27 moves with .clip files). Primary clip per move = lowest Adef slot whose clip is in hand; 26 are slot-0, 3 fall back to a later slot because the slot-0 clip was not shipped (Helluva Kick slot 1, Stinger Splash slot 1, Standing Shooting Star slot 0 sub 1), and Rope Walking Coup De Grace links the payload-identical encoding of its slot-1 clip (sample-identical t/q verified). 8 moves are defs-only (no .clip files) and stay refused. Missing segments (Adef-referenced clips with no file anywhere) are listed per move in missing_segments; orphan shipped files with no Adef reference are in orphan_clips.",
  "known_discrepancies": [
    {
      "clip": "40949b002",
      "moves": [
        "Rainmaker",
        "Rainmaker 4"
      ],
      "adef_frames": 230,
      "decoded_frames": 243,
      "note": "Adef frame count (2027243719) disagrees with the exact-bit-consumption-verified decode by 13 frames; decode wins, Adef value treated as stale for this clip."
    },
    {
      "clip": "61000a000",
      "move": "Rope Walking Coup De Grace",
      "note": "Rope-walk segment (200f) has no file. File [40944a000] (491f) is an unreferenced orphan, NOT the rope-walk segment: the old by-elimination mapping is disproved by frame count (491 vs 200)."
    },
    {
      "clip": "45139a000 / 45139a040",
      "moves": [
        "Rope Walking Coup De Grace"
      ],
      "note": "Payload-identical encodings confirmed sample-identical (t/q after landing rounding): [40944a001]==[45139a000], [40944a040]==[45139a040]."
    }
  ]
};
var MOVES = MOVES_DATA.moves;
var COUNTS = MOVES_DATA.counts;
/* ------------------------------------------------------------------ */
/* 0. Guards — same rule as BANNON_DIVING_FINISHERS: refuse, never    */
/*    invent, never fall back to a generic move. There is no generic  */
/*    move in this data. The finisher slot starts EMPTY (null).       */
/* ------------------------------------------------------------------ */
function refuse(reason){ return { ok:false, reason:reason }; }
var SLOTS = [
  { id:'finisher',   label:'Finisher',        category:'finisher',  moveId:null },
  { id:'signature_1',label:'Signature 1',     category:'signature', moveId:null },
  { id:'signature_2',label:'Signature 2',     category:'signature', moveId:null },
  { id:'regular_1',  label:'Regular 1',       category:'regular',   moveId:null },
  { id:'regular_2',  label:'Regular 2',       category:'regular',   moveId:null },
  { id:'regular_3',  label:'Regular 3',       category:'regular',   moveId:null },
  { id:'regular_4',  label:'Regular 4',       category:'regular',   moveId:null }
];
function findMove(id){ for (var i=0;i<MOVES.length;i++) if (MOVES[i].id===id) return MOVES[i]; return null; }
function findSlot(id){ for (var i=0;i<SLOTS.length;i++) if (SLOTS[i].id===id) return SLOTS[i]; return null; }
function statusLabel(m){
  if (m.status==='decoded') return 'decoded';
  if (m.status==='defs-only') return 'defs-only — no .clip shipped';
  if (m.status==='staged-undecoded') return 'staged — needs decode';
  return 'in hand — needs decode';
}
/* assignMove: the only way a move enters a slot.
   Refusals (in order): unknown slot/move; not decoded ('needs decode');
   category mismatch. Decoded is checked FIRST so an undecoded move is
   refused with 'needs decode' whatever slot it is tried in.
   A refused assignment leaves the slot exactly as it was — EMPTY stays EMPTY. */
function assignMove(slotId, moveId){
  var slot = findSlot(slotId);
  if (!slot) return refuse('unknown slot ' + slotId);
  var move = findMove(moveId);
  if (!move) return refuse('unknown move ' + moveId);
  if (move.status !== 'decoded' || !move.decoded || !move.decoded_clip_json)
    return refuse(move.move_name + ' needs decode \u2014 clip ' + (move.clip_ids[0] || move.adef_clip_ids[0] || 'none') + ' has no decoded clip JSON yet (status: ' + move.status + '). NOT assigned; slot left exactly as it was.');
  if (move.category !== slot.category)
    return refuse(move.move_name + ' is a ' + move.category + ' and cannot go in the ' + slot.label + ' slot (needs a ' + slot.category + ')');
  slot.moveId = move.id;
  return { ok:true, slot:slot.id, move:move.move_name, clipIds:move.clip_ids, decodedClipJson:move.decoded_clip_json };
}
function clearSlot(slotId){
  var slot = findSlot(slotId);
  if (!slot) return refuse('unknown slot ' + slotId);
  slot.moveId = null;
  return { ok:true, slot:slot.id, cleared:true };
}
function clearMoveset(){
  SLOTS.forEach(function(s){ s.moveId = null; });
  return { ok:true, cleared:true };
}
/* resolveFinisher — mirrors BANNON_DIVING_FINISHERS.resolveFinisher.
   The finisher is the move in the finisher slot, nothing else. No clip
   decoded for it yet = refuse with fallback:'none'. Never a generic. */
function resolveFinisher(attacker, spotId){
  var slot = findSlot('finisher');
  if (!slot || !slot.moveId)
    return { ok:false, reason:'no finisher assigned — finisher slot is EMPTY. Refusing, NOT falling back to a generic move.', fallback:'none', spot:spotId || null };
  var move = findMove(slot.moveId);
  if (!move) return { ok:false, reason:'finisher slot points at an unknown move — refusing', fallback:'none', spot:spotId || null };
  if (!move.decoded || move.status !== 'decoded' || !move.decoded_clip_json)
    return { ok:false, reason:'finisher ' + move.move_name + ' needs decode — no decoded clip JSON yet. Refusing, NOT falling back to a generic move.', fallback:'none', spot:spotId || null, move:move.move_name };
  if (spotId && move.launch_spot !== spotId && move.launch_spot !== 'standing')
    return { ok:false, reason:'finisher ' + move.move_name + ' launches from ' + move.launch_spot + ', not ' + spotId + ' — refusing (wrong launch spot, not a generic)', fallback:'none', spot:spotId, move:move.move_name };
  return { ok:true, attacker:attacker && attacker.id, finisherSlot:move.move_name, clipIds:move.clip_ids, decodedClipJson:move.decoded_clip_json, spot:spotId || move.launch_spot, launchSpot:move.launch_spot, targetState:move.target_state };
}
/* Decode intake: the decode lane calls this (or rebuilds the JSON with
   build_moveset_creator_moves.py --decoded=<id>=<clip-json-path>) when a
   clip JSON lands. Only flips the named move; unknown ids are refused. */
function applyDecoded(moveId, clipJsonPath, opts){
  var move = findMove(moveId);
  if (!move) return refuse('unknown move ' + moveId);
  if (!clipJsonPath) return refuse('applyDecoded needs a decoded clip JSON path');
  if (!/^decoded\/[0-9A-F]{16}\.json$/.test(clipJsonPath)) return refuse('applyDecoded refuses ' + clipJsonPath + ' \u2014 decoded clips live at decoded/<16-hex-hash>.json only; nothing else counts as decoded (no fake clips)');
  opts = opts || {};
  var hashes = opts.hashes || null;
  if (hashes){
    if (!Array.isArray(hashes) || !hashes.length) return refuse('applyDecoded hashes must be a non-empty array of clip hashes');
    for (var i=0;i<hashes.length;i++) if (!/^[0-9A-F]{16}$/.test(hashes[i])) return refuse('applyDecoded refuses bad clip hash ' + hashes[i]);
    if (hashes.indexOf(clipJsonPath.slice(8, -5)) < 0) return refuse('applyDecoded refuses ' + clipJsonPath + ' \u2014 its hash is not in the supplied hashes list');
  }
  if (move.clip_count === 0 && !hashes) return refuse('applyDecoded refuses ' + move.move_name + ' \u2014 defs-only move, no .clip shipped; a single path with no clip-hash list cannot decode it');
  move.status = 'decoded'; move.decoded = true; move.decoded_clip_json = clipJsonPath;
  if (hashes){ move.decoded_clip_hashes = hashes.slice(); move.decoded_clip_count = hashes.length; }
  if (opts.primary_clip) move.primary_clip = opts.primary_clip;
  if (typeof COUNTS !== 'undefined' && COUNTS){
    COUNTS.decoded = MOVES.filter(function(x){ return x.decoded; }).length;
    COUNTS.staged_undecoded = MOVES.filter(function(x){ return x.status === 'staged-undecoded'; }).length;
    COUNTS.in_hand_undecoded = MOVES.filter(function(x){ return x.status === 'in-hand-undecoded'; }).length;
    COUNTS.defs_only = MOVES.filter(function(x){ return x.status === 'defs-only'; }).length;
  }
  if (typeof renderMoves === 'function') renderMoves();
  if (typeof renderSlots === 'function') renderSlots();
  return { ok:true, move:move.move_name, decodedClipJson:clipJsonPath, decodedClipCount:move.decoded_clip_count || null, counts:COUNTS };
}
function exportMoveset(){
  var out = { generated:'2026-11-22', source:'MOVESET_CREATOR_MOVES.json', slots:{} };
  SLOTS.forEach(function(s){
    var m = s.moveId ? findMove(s.moveId) : null;
    out.slots[s.id] = m ? { move:m.move_name, id:m.id, category:m.category, clip_ids:m.clip_ids, decoded_clip_json:m.decoded_clip_json, decoded_clip_hashes:m.decoded_clip_hashes || [], launch_spot:m.launch_spot, target_state:m.target_state } : null;
  });
  out.finisher_assigned = !!out.slots.finisher;
  return out;
}

/* If served over http, prefer a fresher MOVESET_CREATOR_MOVES.json
   (the decode lane may have flipped moves to decoded since build).
   ENGINE-SAFE tail: data-only refresh. The standalone page also re-renders
   (renderMoves/showMsg) — those UI calls are NOT here: there is no page DOM
   in the engine, and calling them would throw. */
if (typeof window !== 'undefined' && window.fetch) {
  window.fetch('assets/moves/2k26/MOVESET_CREATOR_MOVES.json').then(function(r){ return r.json(); }).then(function(j){
    if (j && j.moves && j.moves.length === MOVES.length) {
      var newly = 0;
      j.moves.forEach(function(nm){
        var m = findMove(nm.id);
        if (m && nm.decoded && !m.decoded){ m.status='decoded'; m.decoded=true; m.decoded_clip_json=nm.decoded_clip_json; m.decoded_clip_hashes=nm.decoded_clip_hashes||[]; m.decoded_clip_count=nm.decoded_clip_count||0; if (nm.primary_clip) m.primary_clip=nm.primary_clip; newly++; }
        if (j.counts) COUNTS = j.counts;
      });
      /* newly decoded moves are now assignable via assignMove(); no UI refresh here. */
      if (typeof window !== 'undefined' && window.BANNON_MOVESET_CREATOR) { window.BANNON_MOVESET_CREATOR.newlyDecoded = newly; }
    }
  }).catch(function(){ /* file:// or no server — embedded snapshot stands */ });
}
window.BANNON_MOVESET_CREATOR = {
  MOVES:MOVES, SLOTS:SLOTS, assignMove:assignMove, clearSlot:clearSlot,
  clearMoveset:clearMoveset, resolveFinisher:resolveFinisher,
  applyDecoded:applyDecoded, exportMoveset:exportMoveset, findMove:findMove
};

