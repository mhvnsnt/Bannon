
(function(){
'use strict';

var MOVES = [{"id": "cx-02", "move_name": "CX '02", "pack": "dexter", "category": "regular", "launch_spot": "standing", "target_state": "standing", "status": "decoded", "primary_clip": {"bracket": "50519a000", "clip_hash": "CA07DA594AD891E8", "adef_slot": 0, "adef_sub": 0, "adef_frames": 693, "frames": 694, "basis": "adef-slot-0"}, "decoded_clip_hashes": ["65982F6AA567A83F", "7F991E71137A1CDB", "99FE4B523F0DEA6C", "CA07DA594AD891E8"], "decoded_clip_json": "decoded/CA07DA594AD891E8.json", "clip_ids": ["54890"]}, {"id": "chaotic-dragon-suplex", "move_name": "Chaotic Dragon Suplex", "pack": "dexter", "category": "finisher", "launch_spot": "standing", "target_state": "grappled", "status": "decoded", "primary_clip": {"bracket": "56066a000", "clip_hash": "F20977B1BCCEDE93", "adef_slot": 0, "adef_sub": 0, "adef_frames": 515, "frames": 516, "basis": "adef-slot-0"}, "decoded_clip_hashes": ["0B92C15F0B5CC4A5", "1727E7BE8D6ED90D", "173F51BE8D826C0C", "320E117AE6DFB4E7", "3E7DF81B2DB51D2D", "ABFA8D6761EF8976", "C239B878CC95726E", "CB5415D654E0CB6F", "CB6C1FD654F56E4E", "D2F81396E38A8DE0", "F20977B1BCCEDE93"], "decoded_clip_json": "decoded/F20977B1BCCEDE93.json", "clip_ids": ["60213"]}, {"id": "coup-de-grace-2", "move_name": "Coup De Grace 2", "pack": "dexter", "category": "finisher", "launch_spot": "top_rope", "target_state": "grounded_down", "status": "decoded", "primary_clip": {"bracket": "45139a000", "clip_hash": "3F4D42E950B75DE4", "adef_slot": 0, "adef_sub": 0, "adef_frames": 345, "frames": 346, "basis": "adef-slot-0"}, "decoded_clip_hashes": ["3F3FAAE950ABD140", "3F4D42E950B75DE4", "44702D8ACFA6B6F9", "4855E5E955F0350B", "4D82E28AD4E8013B"], "decoded_clip_json": "decoded/3F4D42E950B75DE4.json", "clip_ids": ["54889"]}, {"id": "gourdbuster-knee-strike-2", "move_name": "Gourdbuster + Knee Strike 2", "pack": "dexter", "category": "signature", "launch_spot": "standing", "target_state": "grappled", "status": "decoded", "primary_clip": {"bracket": "50474a000", "clip_hash": "E754BD598E00D16E", "adef_slot": 0, "adef_sub": 0, "adef_frames": 350, "frames": 351, "basis": "adef-slot-0"}, "decoded_clip_hashes": ["322AD1509ACB75DD", "6F1B1094FE015DC7", "B91D4C7D3503DA74", "E754BD598E00D16E"], "decoded_clip_json": "decoded/E754BD598E00D16E.json", "clip_ids": ["55255"]}, {"id": "helluva-kick-blue-thunder-bomb-combo", "move_name": "Helluva Kick/Blue Thunder Bomb Combo", "pack": "dexter", "category": "finisher", "launch_spot": "corner", "target_state": "corner", "status": "decoded", "primary_clip": {"bracket": "50653a001", "clip_hash": "3500F4DA73BF6AA0", "adef_slot": 1, "adef_sub": 0, "adef_frames": 113, "frames": 114, "basis": "lowest-shipped-adef-slot (slot-0 clip not shipped)"}, "decoded_clip_hashes": ["15EF92BF9A7B1D53", "15EF93BF9A7B1F06", "15EF94BF9A7B20B9", "34E585DA73A7E64B", "3500F4DA73BF6AA0", "3500F6DA73BF6E06", "3500F7DA73BF6FB9"], "decoded_clip_json": "decoded/3500F4DA73BF6AA0.json", "clip_ids": ["52259"]}, {"id": "kyle-fletcher-scoop-slam", "move_name": "Kyle Fletcher Scoop Slam", "pack": "dexter", "category": "signature", "launch_spot": "standing", "target_state": "grappled", "status": "decoded", "primary_clip": {"bracket": "50592a000", "clip_hash": "FBE583E116C07231", "adef_slot": 0, "adef_sub": 0, "adef_frames": 295, "frames": 296, "basis": "adef-slot-0"}, "decoded_clip_hashes": ["00889C09F03FBCCE", "5BE56FE7959A7FE2", "A01BB0037108DD3D", "FBE583E116C07231"], "decoded_clip_json": "decoded/FBE583E116C07231.json", "clip_ids": ["60217"]}, {"id": "powerbomb-h-bomb-1", "move_name": "Powerbomb H-Bomb 1", "pack": "dexter", "category": "finisher", "launch_spot": "standing", "target_state": "grappled", "status": "decoded", "primary_clip": {"bracket": "50881a000", "clip_hash": "1145318C3C435AC2", "adef_slot": 0, "adef_sub": 0, "adef_frames": 406, "frames": 407, "basis": "adef-slot-0"}, "decoded_clip_hashes": ["1145318C3C435AC2", "2658E2A997960B29", "26706CA997A9D488", "5C87C5834969F791", "86AD64B016B7A4BB", "86C56EB016CC479A"], "decoded_clip_json": "decoded/1145318C3C435AC2.json", "clip_ids": ["55251"]}, {"id": "powerbomb-h-bomb-2", "move_name": "Powerbomb H-Bomb 2", "pack": "dexter", "category": "signature", "launch_spot": "standing", "target_state": "grappled", "status": "decoded", "primary_clip": {"bracket": "50881a000", "clip_hash": "1145318C3C435AC2", "adef_slot": 0, "adef_sub": 0, "adef_frames": 406, "frames": 407, "basis": "adef-slot-0"}, "decoded_clip_hashes": ["0216C958E2A60F89", "022ED358E2BAB268", "1145318C3C435AC2", "5C87C5834969F791", "B7C01770AB5C3D5B", "B7D7A170AB7006BA"], "decoded_clip_json": "decoded/1145318C3C435AC2.json", "clip_ids": ["55252"]}, {"id": "standing-shooting-star-press-kamigoye", "move_name": "Standing Shooting Star Press Kamigoye", "pack": "dexter", "category": "finisher", "launch_spot": "top_rope", "target_state": "grounded_down", "status": "decoded", "primary_clip": {"bracket": "55144b000", "clip_hash": "ED974C07E0D0FCB8", "adef_slot": 0, "adef_sub": 1, "adef_frames": 272, "frames": 273, "basis": "adef-slot-0"}, "decoded_clip_hashes": ["41F0DD574B988B32", "420C6D574BB0479A", "9BC5551FA59FB860", "A343801FA9893433", "E19FE150CC7A0B29", "E1BAF150CC90EE11", "ED7C3C07E0BA19D0", "ED974C07E0D0FCB8", "F6AD6707E6152A23"], "decoded_clip_json": "decoded/ED974C07E0D0FCB8.json", "clip_ids": ["55256"]}, {"id": "stinger-splash-butterfly-suplex", "move_name": "Stinger Splash + Butterfly Suplex", "pack": "dexter", "category": "signature", "launch_spot": "corner", "target_state": "corner", "status": "decoded", "primary_clip": {"bracket": "50200a000", "clip_hash": "E0E6FC6D94613BC7", "adef_slot": 1, "adef_sub": 0, "adef_frames": 409, "frames": 410, "basis": "lowest-shipped-adef-slot (slot-0 clip not shipped)"}, "decoded_clip_hashes": ["2AE93855CB63B874", "8747AFF0872088DF", "D0E4B9E792E0E40C", "E0E6FC6D94613BC7"], "decoded_clip_json": "decoded/E0E6FC6D94613BC7.json", "clip_ids": ["55257"]}, {"id": "chaos-theory-backbreaker", "move_name": "Chaos Theory Backbreaker", "pack": "golden-modders", "category": "finisher", "launch_spot": "standing", "target_state": "grappled", "status": "decoded", "primary_clip": {"bracket": "26357a000", "clip_hash": "79BD9A012C630CD3", "adef_slot": 0, "adef_sub": 0, "adef_frames": 515, "frames": 516, "basis": "adef-slot-0"}, "decoded_clip_hashes": ["5AAC35E6531EBC20", "5AAC36E6531EBDD3", "79BD99012C630B20", "79BD9A012C630CD3"], "decoded_clip_json": "decoded/79BD9A012C630CD3.json", "clip_ids": ["26357"]}, {"id": "middle-rope-bomaye", "move_name": "Middle Rope Bomaye", "pack": "golden-modders", "category": "signature", "launch_spot": "middle_rope", "target_state": "corner", "status": "defs-only", "primary_clip": null, "decoded_clip_hashes": [], "decoded_clip_json": null, "clip_ids": []}, {"id": "military-press-gts", "move_name": "Military Press GTS", "pack": "golden-modders", "category": "signature", "launch_spot": "standing", "target_state": "grappled", "status": "defs-only", "primary_clip": null, "decoded_clip_hashes": [], "decoded_clip_json": null, "clip_ids": []}, {"id": "naomi-s-extended-letter", "move_name": "Naomi's Extended Letter", "pack": "golden-modders", "category": "signature", "launch_spot": "standing", "target_state": "grappled", "status": "decoded", "primary_clip": {"bracket": "26360a000", "clip_hash": "928AE40651443F59", "adef_slot": 0, "adef_sub": 0, "adef_frames": 366, "frames": 367, "basis": "adef-slot-0"}, "decoded_clip_hashes": ["47B4EE0F4479CDE4", "47B4F10F4479D2FD", "928AE20651443BF3", "928AE30651443DA6", "928AE40651443F59"], "decoded_clip_json": "decoded/928AE40651443F59.json", "clip_ids": ["26360"]}, {"id": "overwatch", "move_name": "Overwatch", "pack": "golden-modders", "category": "regular", "launch_spot": "standing", "target_state": "standing", "status": "decoded", "primary_clip": {"bracket": "40950a000", "clip_hash": "23C05A58BD8CD64C", "adef_slot": 0, "adef_sub": 0, "adef_frames": 445, "frames": 446, "basis": "adef-slot-0"}, "decoded_clip_hashes": ["23C05758BD8CD133", "23C05A58BD8CD64C", "4265397396752620", "42653E7396752E9F"], "decoded_clip_json": "decoded/23C05A58BD8CD64C.json", "clip_ids": ["40950"]}, {"id": "project-angle", "move_name": "Project Angle", "pack": "golden-modders", "category": "regular", "launch_spot": "standing", "target_state": "grappled", "status": "defs-only", "primary_clip": null, "decoded_clip_hashes": [], "decoded_clip_json": null, "clip_ids": []}, {"id": "psychosurgery", "move_name": "Psychosurgery", "pack": "golden-modders", "category": "finisher", "launch_spot": "standing", "target_state": "grappled", "status": "decoded", "primary_clip": {"bracket": "40952a000", "clip_hash": "207A71EED222BA46", "adef_slot": 0, "adef_sub": 0, "adef_frames": 548, "frames": 549, "basis": "adef-slot-0"}, "decoded_clip_hashes": ["207A71EED222BA46", "207A72EED222BBF9", "801324E67B90CD42", "801325E67B90CEF5"], "decoded_clip_json": "decoded/207A71EED222BA46.json", "clip_ids": ["40952"]}, {"id": "rainmaker-4", "move_name": "Rainmaker 4", "pack": "golden-modders", "category": "signature", "launch_spot": "standing", "target_state": "standing", "status": "decoded", "primary_clip": {"bracket": "40958a000", "clip_hash": "D30C01056FB529D4", "adef_slot": 0, "adef_sub": 0, "adef_frames": 515, "frames": 516, "basis": "adef-slot-0"}, "decoded_clip_hashes": ["D30C01056FB529D4", "D30C02056FB52B87", "DDC7C41FACB2DA74", "DDC7C51FACB2DC27", "DDC7C71FACB2DF8D"], "decoded_clip_json": "decoded/D30C01056FB529D4.json", "clip_ids": ["40958"]}, {"id": "rainmaker-5", "move_name": "Rainmaker 5", "pack": "golden-modders", "category": "signature", "launch_spot": "standing", "target_state": "standing", "status": "decoded", "primary_clip": {"bracket": "26363a000", "clip_hash": "9F6EBBB6FF708200", "adef_slot": 0, "adef_sub": 0, "adef_frames": 174, "frames": 175, "basis": "adef-slot-0"}, "decoded_clip_hashes": ["69BF39CF64B29A0A", "69C29ECF64B57B80", "69C2A1CF64B58099", "9F6EBBB6FF708200", "9F6EBCB6FF7083B3", "9F7241B6FF739B89"], "decoded_clip_json": "decoded/9F6EBBB6FF708200.json", "clip_ids": ["26363"]}, {"id": "rainmaker-2", "move_name": "Rainmaker 2", "pack": "golden-modders", "category": "signature", "launch_spot": "standing", "target_state": "grounded_down", "status": "decoded", "primary_clip": {"bracket": "40955a000", "clip_hash": "63002296CDB25E1F", "adef_slot": 0, "adef_sub": 0, "adef_frames": 449, "frames": 450, "basis": "adef-slot-0"}, "decoded_clip_hashes": ["445B3E7BF4CA05CC", "445B3F7BF4CA077F", "63002196CDB25C6C", "63002296CDB25E1F"], "decoded_clip_json": "decoded/63002296CDB25E1F.json", "clip_ids": ["40955"]}, {"id": "rainmaker-3", "move_name": "Rainmaker 3", "pack": "golden-modders", "category": "signature", "launch_spot": "standing", "target_state": "standing", "status": "decoded", "primary_clip": {"bracket": "40957a000", "clip_hash": "0AFC3A2A6E481319", "adef_slot": 0, "adef_sub": 0, "adef_frames": 840, "frames": 841, "basis": "adef-slot-0"}, "decoded_clip_hashes": ["0AFC392A6E481166", "0AFC3A2A6E481319", "C0264433617DA1A4", "C0264633617DA50A", "C0264733617DA6BD"], "decoded_clip_json": "decoded/0AFC3A2A6E481319.json", "clip_ids": ["40957"]}, {"id": "rainmaker", "move_name": "Rainmaker", "pack": "golden-modders", "category": "finisher", "launch_spot": "standing", "target_state": "standing", "status": "decoded", "primary_clip": {"bracket": "40949a000", "clip_hash": "9968B8990212A39E", "adef_slot": 0, "adef_sub": 0, "adef_frames": 337, "frames": 338, "basis": "adef-slot-0"}, "decoded_clip_hashes": ["9968B8990212A39E", "9968B9990212A551", "E43ECA900EDD44A7", "E43ECB900EDD465A", "E43ECC900EDD480D"], "decoded_clip_json": "decoded/9968B8990212A39E.json", "clip_ids": ["40949"]}, {"id": "raintrigger-2", "move_name": "Raintrigger 2", "pack": "golden-modders", "category": "signature", "launch_spot": "standing", "target_state": "standing", "status": "decoded", "primary_clip": {"bracket": "26364a000", "clip_hash": "EF29B2C70EA98225", "adef_slot": 0, "adef_sub": 0, "adef_frames": 174, "frames": 175, "basis": "adef-slot-0"}, "decoded_clip_hashes": ["8F917FCF653C48A9", "8F9484CF653E86FF", "EF26ACC70EA7421C", "EF29B1C70EA98072", "EF29B2C70EA98225"], "decoded_clip_json": "decoded/EF29B2C70EA98225.json", "clip_ids": ["26364"]}, {"id": "raintrigger", "move_name": "Raintrigger", "pack": "golden-modders", "category": "finisher", "launch_spot": "standing", "target_state": "standing", "status": "decoded", "primary_clip": {"bracket": "40956a000", "clip_hash": "DBA6611925638E5A", "adef_slot": 0, "adef_sub": 0, "adef_frames": 449, "frames": 450, "basis": "adef-slot-0"}, "decoded_clip_hashes": ["7B39D412A62D5036", "7B39D512A62D51E9", "DBA6611925638E5A", "DBA662192563900D"], "decoded_clip_json": "decoded/DBA6611925638E5A.json", "clip_ids": ["40956"]}, {"id": "remigiri", "move_name": "Remigiri", "pack": "golden-modders", "category": "regular", "launch_spot": "standing", "target_state": "standing", "status": "decoded", "primary_clip": {"bracket": "40953a000", "clip_hash": "679B08EB2BAD55E5", "adef_slot": 0, "adef_sub": 0, "adef_frames": 260, "frames": 261, "basis": "adef-slot-0"}, "decoded_clip_hashes": ["07F862F38237047B", "678A0AEB2B9EE618", "679B08EB2BAD55E5"], "decoded_clip_json": "decoded/679B08EB2BAD55E5.json", "clip_ids": ["40953"]}, {"id": "resident-evil", "move_name": "Resident Evil", "pack": "golden-modders", "category": "regular", "launch_spot": "standing", "target_state": "standing", "status": "decoded", "primary_clip": {"bracket": "40945a000", "clip_hash": "A3290116A15CBDCA", "adef_slot": 0, "adef_sub": 0, "adef_frames": 825, "frames": 826, "basis": "adef-slot-0"}, "decoded_clip_hashes": ["A3290116A15CBDCA", "A3290216A15CBF7D", "EDFEF40DAE272A26", "EDFEF50DAE272BD9"], "decoded_clip_json": "decoded/A3290116A15CBDCA.json", "clip_ids": ["40945"]}, {"id": "rope-walking-coup-de-grace", "move_name": "Rope Walking Coup De Grace", "pack": "golden-modders", "category": "finisher", "launch_spot": "top_rope", "target_state": "grounded_down", "status": "decoded", "primary_clip": {"bracket": "45139a000", "clip_hash": "D58757125E448A96", "adef_slot": 1, "adef_sub": 0, "adef_frames": 345, "frames": 346, "basis": "payload-identity: file [40944a001] decodes sample-identical (t/q) to Coup De Grace 2 45139a000 (3F4D42E950B75DE4); Adef slot-1 clip 45139a000 is in hand under the Rope Walk header id"}, "decoded_clip_hashes": ["8AADDE1B517704B1", "8ABEDC1B5185747E", "D58757125E448A96", "D58758125E448C49", "D58ADE125E47A5D2", "D594F0125E5018ED"], "decoded_clip_json": "decoded/D58757125E448A96.json", "clip_ids": ["40944"]}, {"id": "sacred-silence", "move_name": "Sacred Silence", "pack": "golden-modders", "category": "regular", "launch_spot": "standing", "target_state": "standing", "status": "defs-only", "primary_clip": null, "decoded_clip_hashes": [], "decoded_clip_json": null, "clip_ids": []}, {"id": "saiba-express", "move_name": "Saiba Express", "pack": "golden-modders", "category": "regular", "launch_spot": "standing", "target_state": "standing", "status": "defs-only", "primary_clip": null, "decoded_clip_hashes": [], "decoded_clip_json": null, "clip_ids": []}, {"id": "sandie-driver-3", "move_name": "Sandie Driver 3", "pack": "golden-modders", "category": "regular", "launch_spot": "standing", "target_state": "grappled", "status": "defs-only", "primary_clip": null, "decoded_clip_hashes": [], "decoded_clip_json": null, "clip_ids": []}, {"id": "snap-snatch-northern-lights-bomb", "move_name": "Snap Snatch Northern Lights Bomb", "pack": "golden-modders", "category": "signature", "launch_spot": "standing", "target_state": "grappled", "status": "decoded", "primary_clip": {"bracket": "26361a000", "clip_hash": "5DE1134B3E1C4B9A", "adef_slot": 0, "adef_sub": 0, "adef_frames": 330, "frames": 331, "basis": "adef-slot-0"}, "decoded_clip_hashes": ["5DC5834B3E048F32", "5DE1134B3E1C4B9A", "5DE1144B3E1C4D4D", "FD748644BEE60D76", "FD748744BEE60F29", "FD8F9744BEFCF211"], "decoded_clip_json": "decoded/5DE1134B3E1C4B9A.json", "clip_ids": ["26361"]}, {"id": "standing-lawn-dart", "move_name": "Standing Lawn Dart", "pack": "golden-modders", "category": "regular", "launch_spot": "standing", "target_state": "grappled", "status": "defs-only", "primary_clip": null, "decoded_clip_hashes": [], "decoded_clip_json": null, "clip_ids": []}, {"id": "switchblade-combo", "move_name": "Switchblade Combo", "pack": "golden-modders", "category": "signature", "launch_spot": "standing", "target_state": "standing", "status": "defs-only", "primary_clip": null, "decoded_clip_hashes": [], "decoded_clip_json": null, "clip_ids": []}, {"id": "threetrigger", "move_name": "Threetrigger", "pack": "golden-modders", "category": "regular", "launch_spot": "standing", "target_state": "standing", "status": "decoded", "primary_clip": {"bracket": "26359a000", "clip_hash": "7C97026B17713079", "adef_slot": 0, "adef_sub": 0, "adef_frames": 360, "frames": 361, "basis": "adef-slot-0"}, "decoded_clip_hashes": ["31C10E740AA6C26A", "7C97016B17712EC6", "7C97026B17713079"], "decoded_clip_json": "decoded/7C97026B17713079.json", "clip_ids": ["26359"]}, {"id": "total-karnage", "move_name": "Total Karnage", "pack": "golden-modders", "category": "finisher", "launch_spot": "standing", "target_state": "grappled", "status": "decoded", "primary_clip": {"bracket": "40959a000", "clip_hash": "0822D1C08339EF73", "adef_slot": 0, "adef_sub": 0, "adef_frames": 515, "frames": 516, "basis": "adef-slot-0"}, "decoded_clip_hashes": ["0822D0C08339EDC0", "0822D1C08339EF73", "3DCEEDA81DF4F440", "3DCEEEA81DF4F5F3"], "decoded_clip_json": "decoded/0822D1C08339EF73.json", "clip_ids": ["40959"]}];
var VERIFIED = {};
["00889C09F03FBCCE", "0216C958E2A60F89", "022ED358E2BAB268", "07F862F38237047B", "0822D0C08339EDC0", "0822D1C08339EF73", "0AFC392A6E481166", "0AFC3A2A6E481319", "0B92C15F0B5CC4A5", "1145318C3C435AC2", "15EF92BF9A7B1D53", "15EF93BF9A7B1F06", "15EF94BF9A7B20B9", "1727E7BE8D6ED90D", "173F51BE8D826C0C", "207A71EED222BA46", "207A72EED222BBF9", "23C05758BD8CD133", "23C05A58BD8CD64C", "2658E2A997960B29", "26706CA997A9D488", "2AE93855CB63B874", "31C10E740AA6C26A", "320E117AE6DFB4E7", "322AD1509ACB75DD", "34E585DA73A7E64B", "3500F4DA73BF6AA0", "3500F6DA73BF6E06", "3500F7DA73BF6FB9", "3DCEEDA81DF4F440", "3DCEEEA81DF4F5F3", "3E7DF81B2DB51D2D", "3F3FAAE950ABD140", "3F4D42E950B75DE4", "41F0DD574B988B32", "420C6D574BB0479A", "4265397396752620", "42653E7396752E9F", "445B3E7BF4CA05CC", "445B3F7BF4CA077F", "44702D8ACFA6B6F9", "47B4EE0F4479CDE4", "47B4F10F4479D2FD", "4855E5E955F0350B", "4D82E28AD4E8013B", "5AAC35E6531EBC20", "5AAC36E6531EBDD3", "5BE56FE7959A7FE2", "5C87C5834969F791", "5DC5834B3E048F32", "5DE1134B3E1C4B9A", "5DE1144B3E1C4D4D", "63002196CDB25C6C", "63002296CDB25E1F", "65982F6AA567A83F", "678A0AEB2B9EE618", "679B08EB2BAD55E5", "69BF39CF64B29A0A", "69C29ECF64B57B80", "69C2A1CF64B58099", "6F1B1094FE015DC7", "79BD99012C630B20", "79BD9A012C630CD3", "7B39D412A62D5036", "7B39D512A62D51E9", "7C97016B17712EC6", "7C97026B17713079", "7F991E71137A1CDB", "801324E67B90CD42", "801325E67B90CEF5", "86AD64B016B7A4BB", "86C56EB016CC479A", "8747AFF0872088DF", "8AADDE1B517704B1", "8ABEDC1B5185747E", "8F917FCF653C48A9", "8F9484CF653E86FF", "928AE20651443BF3", "928AE30651443DA6", "928AE40651443F59", "9968B8990212A39E", "9968B9990212A551", "99FE4B523F0DEA6C", "9BC5551FA59FB860", "9F6EBBB6FF708200", "9F6EBCB6FF7083B3", "9F7241B6FF739B89", "A01BB0037108DD3D", "A3290116A15CBDCA", "A3290216A15CBF7D", "A343801FA9893433", "ABFA8D6761EF8976", "B7C01770AB5C3D5B", "B7D7A170AB7006BA", "B91D4C7D3503DA74", "C0264433617DA1A4", "C0264633617DA50A", "C0264733617DA6BD", "C239B878CC95726E", "CA07DA594AD891E8", "CB5415D654E0CB6F", "CB6C1FD654F56E4E", "D0E4B9E792E0E40C", "D2F81396E38A8DE0", "D30C01056FB529D4", "D30C02056FB52B87", "D58757125E448A96", "D58758125E448C49", "D58ADE125E47A5D2", "D594F0125E5018ED", "DBA6611925638E5A", "DBA662192563900D", "DDC7C41FACB2DA74", "DDC7C51FACB2DC27", "DDC7C71FACB2DF8D", "E0E6FC6D94613BC7", "E19FE150CC7A0B29", "E1BAF150CC90EE11", "E43ECA900EDD44A7", "E43ECB900EDD465A", "E43ECC900EDD480D", "E754BD598E00D16E", "ED7C3C07E0BA19D0", "ED974C07E0D0FCB8", "EDFEF40DAE272A26", "EDFEF50DAE272BD9", "EF26ACC70EA7421C", "EF29B1C70EA98072", "EF29B2C70EA98225", "F20977B1BCCEDE93", "F6AD6707E6152A23", "FBE583E116C07231", "FD748644BEE60D76", "FD748744BEE60F29", "FD8F9744BEFCF211"].forEach(function(h){ VERIFIED[h] = true; });
var FK_RECEIVERS = {"coup-de-grace-2": {"hash": "44702D8ACFA6B6F9", "bracket": "45000b050", "frames": 268, "basis": "FK profile: hips below 30 cm for 89% of frames, spine horizontal 94%; starts standing (hips 98.5 cm), falls and lies flat. Receiver role FK-evidenced, not by the a/b name."}, "rope-walking-coup-de-grace": {"hash": "44702D8ACFA6B6F9", "bracket": "45000b050", "frames": 268, "basis": "Shared with Coup De Grace 2 (same downed-opponent segment; the Rope Walk stomp clip is payload-identical to the CDG2 main clip)."}};
var ARCHETYPE_BY_MOVE = {"coup-de-grace-2": "super_stomp", "rope-walking-coup-de-grace": "super_stomp", "standing-shooting-star-press-kamigoye": "shooting_star", "stinger-splash-butterfly-suplex": "corner_splash"};
var COUNTS = {"moves_total": 35, "dexter_moves": 10, "golden_moves": 25, "clip_files_total": 137, "clip_files_dexter": 60, "clip_files_golden": 77, "decoded": 27, "staged_undecoded": 0, "in_hand_undecoded": 0, "defs_only": 8};

function refuse(reason){ return { ok:false, live:false, reason:reason }; }
function findMove(id){
  for (var i = 0; i < MOVES.length; i++) if (MOVES[i].id === id) return MOVES[i];
  return null;
}

/* ------------------------------------------------------------------ */
/* 1. Clip resolver. A move resolves to its DECODED clips only.       */
/*    clipHash must be one of the move's decoded_clip_hashes AND in   */
/*    the verified set. needReceiver needs an FK-evidenced receiver.  */
/* ------------------------------------------------------------------ */
function resolve(moveId, opts){
  opts = opts || {};
  var move = findMove(moveId);
  if (!move) return refuse('unknown move ' + moveId);
  if (move.status !== 'decoded' || !move.decoded_clip_hashes.length)
    return refuse(move.move_name + ' is not decoded (status: ' + move.status + ') — refusing, NOT playing a procedural pose or a generic move');
  var clipHash = opts.clipHash || (move.primary_clip && move.primary_clip.clip_hash);
  if (!clipHash) return refuse('no clip hash for ' + moveId + ' — no primary clip recorded');
  if (move.decoded_clip_hashes.indexOf(clipHash) < 0)
    return refuse('clip ' + clipHash + ' is not one of ' + move.move_name + '\'s decoded clips — refusing');
  if (!VERIFIED[clipHash])
    return refuse('clip ' + clipHash + ' is not in the verified set (verification-report.json 135/135) — refusing');
  var out = { ok:true, live:false, moveId:moveId, move:move.move_name, clipHash:clipHash,
    jsonPath:'decoded/' + clipHash + '.json', category:move.category,
    launchSpot:move.launch_spot, targetState:move.target_state,
    archetype:ARCHETYPE_BY_MOVE[moveId] || null,
    primary: !!(move.primary_clip && move.primary_clip.clip_hash === clipHash) };
  if (opts.needReceiver){
    var recv = FK_RECEIVERS[moveId];
    if (!recv)
      return refuse('no FK-evidenced receiver clip for ' + move.move_name + ' yet — paired move cannot play; refusing, NOT playing the attacker solo as a paired move (receiver roles are FK-assigned, never by the a/b variant name)');
    if (!VERIFIED[recv.hash])
      return refuse('receiver clip ' + recv.hash + ' for ' + move.move_name + ' is not in the verified set — refusing');
    out.receiver = { clipHash:recv.hash, bracket:recv.bracket, frames:recv.frames,
      jsonPath:'decoded/' + recv.hash + '.json', basis:recv.basis };
  }
  return out;
}
function resolvePrimary(moveId){ return resolve(moveId, {}); }
function listMoves(){
  return MOVES.map(function(m){
    return { id:m.id, move:m.move_name, pack:m.pack, category:m.category,
      launchSpot:m.launch_spot, status:m.status, clipsDecoded:m.decoded_clip_hashes.length,
      primaryClip:(m.primary_clip && m.primary_clip.clip_hash) || null,
      receiverFk:!!FK_RECEIVERS[m.id] };
  });
}

/* ------------------------------------------------------------------ */
/* 2. Creator -> engine: build a fighter's finisher wiring from a    */
/*    moveset-creator export. The finisher slot must hold a decoded   */
/*    move; otherwise this refuses (the fighter has no finisher).     */
/* ------------------------------------------------------------------ */
function fighterFromMoveset(fighterId, movesetExport, stocks){
  if (!movesetExport || !movesetExport.slots || !movesetExport.slots.finisher)
    return refuse('fighter ' + fighterId + ' has no finisher assigned in the moveset — finisher slot is EMPTY, refusing, NOT defaulting to a generic');
  var fin = movesetExport.slots.finisher;
  var move = findMove(fin.id);
  if (!move) return refuse('finisher slot points at unknown move ' + fin.id);
  if (move.status !== 'decoded' || !move.primary_clip)
    return refuse('finisher ' + move.move_name + ' needs decode — refusing, NOT falling back to a generic move');
  return { ok:true, fighter:{ id:fighterId, finisherSlot:move.id,
    finisherClipId:move.primary_clip.clip_hash, finisherStocks:(stocks == null ? 1 : stocks),
    archetype:ARCHETYPE_BY_MOVE[move.id] || null, launchSpot:move.launch_spot,
    targetState:move.target_state } };
}

/* ------------------------------------------------------------------ */
/* 3. Finisher trigger — the diving brick's call order, end to end.   */
/*    trigger: { fighterId, spotId, targetSurface, landingPoint,      */
/*    moveId? } — moveId defaults to the fighter's finisher slot.     */
/*    deps: { diving, resolver, playClip }. ANY refusal holds the     */
/*    trigger and is recorded; the caller must hold / prompt /        */
/*    cancel, never play a generic dive.                              */
/* ------------------------------------------------------------------ */
function triggerFinisher(deps, match, trigger){
  deps = deps || {};
  var diving = deps.diving, resolver = deps.resolver || { resolve:resolve }, playClip = deps.playClip;
  if (!diving || !diving.resolveFinisher) return refuse('diving.resolveFinisher missing — finisher trigger HELD, no generic dive played');
  if (!match) return refuse('no match state — trigger needs the live match object');
  var fighter = (match.fighters || []).filter(function(f){ return f.id === trigger.fighterId; })[0];
  if (!fighter) return refuse('unknown fighter ' + trigger.fighterId);
  var moveId = trigger.moveId || fighter.finisherSlot;
  if (!moveId) return refuse('fighter ' + trigger.fighterId + ' has no finisher slot — refusing, NOT falling back to a generic dive');
  var resolved = diving.resolveFinisher(fighter, trigger.spotId, { archetype:trigger.archetype || fighter.archetype || null, targetSurface:trigger.targetSurface || null });
  if (!resolved.ok) return resolved;
  if (resolved.clipId && fighter.finisherClipId && resolved.clipId !== fighter.finisherClipId)
    return { ok:false, live:false, reason:'finisher clip mismatch: diving brick resolved ' + resolved.clipId + ' but the fighter carries ' + fighter.finisherClipId + ' — refusing', fallback:'none', spot:trigger.spotId };
  var clip = resolver.resolve(moveId, { clipHash:resolved.clipId || fighter.finisherClipId, needReceiver:true });
  if (!clip.ok) return clip;
  /* Creator's launch-spot rule (BANNON_MOVESET_CREATOR.resolveFinisher):
     a non-standing move fires only from its own launch spot. The diving
     brick is spot-permissive by design, so the seam enforces it here. */
  if (trigger.spotId && clip.launchSpot !== trigger.spotId && clip.launchSpot !== 'standing')
    return { ok:false, live:false, reason:'finisher ' + clip.move + ' launches from ' + clip.launchSpot + ', not ' + trigger.spotId + ' — refusing (wrong launch spot, not a generic)', fallback:'none', spot:trigger.spotId };
  var target = null, sel = null;
  if (diving.selectTarget){
    sel = diving.selectTarget(fighter, (match.fighters || []).filter(function(f){ return f.id !== fighter.id; }), trigger.landingPoint || null, { archetype:resolved.archetype });
    if (!sel.ok) return sel;
    target = sel.target;
  }
  var tableCheck = diving.tableBreakCheck ? diving.tableBreakCheck(target, trigger.tables || [], trigger.spotId) : { throughTable:false };
  if (!playClip) return { ok:false, live:false, reason:'clip player missing — decoded clip ' + clip.clipHash + ' HELD, not played', fallback:'none', spot:trigger.spotId };
  var played = playClip(fighter, clip, target, { spotId:trigger.spotId, throughTable:!!tableCheck.throughTable });
  if (!played || !played.ok) return { ok:false, live:false, reason:'clip player refused ' + clip.clipHash, fallback:'none', spot:trigger.spotId };
  var impactRec = diving.impact ? diving.impact(resolved, sel || { target:target }, tableCheck) : { ok:true, attacker:fighter.id };
  var win = diving.afterDiveWinCheck ? diving.afterDiveWinCheck(match.matchType || 'singles', impactRec) : { pinPrompt:true };
  return { ok:true, live:false, event:{ t:'diving-finisher', fighter:fighter.id, move:moveId,
    spot:trigger.spotId, clipHash:clip.clipHash, receiver:clip.receiver ? clip.receiver.clipHash : null,
    target:target ? target.id : null, throughTable:!!tableCheck.throughTable,
    win:win.win || null, pinPrompt:!!win.pinPrompt } };
}

/* ------------------------------------------------------------------ */
/* 4. playMatch tick hook. The live engine calls tick() once per      */
/*    tick with { fighters, triggers, nowSec }. Drives comebacks      */
/*    (matchTick), finisher triggers (§3, diving-brick order), pin    */
/*    breakups and run-in checks (routed into the comebacks brick).   */
/*    Any missing dep degrades to a recorded refusal, never to a      */
/*    silent generic move.                                            */
/* ------------------------------------------------------------------ */
function createPlayMatchHook(deps){
  deps = deps || {};
  var diving = deps.diving || null, comebacks = deps.comebacks || null;
  var resolver = deps.resolver || { resolve:resolve };
  var playClip = deps.playClip || null;
  function tick(match, dtSec, ctx){
    ctx = ctx || {};
    var out = { ok:true, live:false, elapsedSec:null, events:[], refused:[] };
    if (!match) return refuse('no match state — tick needs the live match object');
    if (comebacks && comebacks.matchTick){
      var mt = comebacks.matchTick(match, dtSec, ctx);
      out.elapsedSec = mt.elapsedSec; out.done = mt.done; out.winner = mt.winner;
      if (mt.done) out.events.push({ t:'match-done', winner:mt.winner });
    } else {
      out.refused.push('comebacks.matchTick missing — multi-man clock, comeback cooldowns and entry queue do NOT advance this tick');
    }
    if (comebacks && match.comebacks && ctx.comebackInputs){
      ctx.comebackInputs.forEach(function(inp){
        var cb = match.comebacks[inp.fighterId];
        if (!cb) return;
        var beat = comebacks.comebackBeat(cb, inp.input, ctx.nowSec != null ? ctx.nowSec : (match.elapsedSec || 0), { match:match });
        out.events.push({ t:'comeback-beat', fighter:inp.fighterId, ok:beat.ok });
        if (beat.completed) out.events.push({ t:'comeback-complete', fighter:inp.fighterId });
      });
    }
    (ctx.triggers || []).forEach(function(tr){
      var r = triggerFinisher({ diving:diving, resolver:resolver, playClip:playClip }, match, tr);
      if (r.ok) out.events.push(r.event);
      else out.refused.push(r.reason || 'finisher trigger refused');
    });
    if (comebacks){
      (ctx.pinBreakups || []).forEach(function(pb){
        var r = comebacks.pinBreakup(match, pb.pinId, pb.breakerId);
        out.events.push({ t:'pin-breakup', pin:pb.pinId, breaker:pb.breakerId, ok:r.ok });
      });
      (ctx.runInTriggers || []).forEach(function(ri){
        var pool = comebacks.createRunInPool ? comebacks.createRunInPool(ri.pool || {}) : null;
        var chk = pool ? comebacks.runInCheck(match, pool.pool || pool, ri.trigger || {}) : { ok:false };
        out.events.push({ t:'run-in-check', ok:chk.ok, runIn:!!chk.runIn });
      });
    }
    return out;
  }
  return { tick:tick, triggerFinisher:function(match, tr){ return triggerFinisher({ diving:diving, resolver:resolver, playClip:playClip }, match, tr); } };
}

/* ------------------------------------------------------------------ */
/* 5. Status / blockers.                                              */
/* ------------------------------------------------------------------ */
function status(){
  return { live:false, simOnly:true,
    movesTotal:COUNTS.moves_total, movesDecoded:COUNTS.decoded, movesDefsOnly:COUNTS.defs_only,
    clipsVerified:Object.keys(VERIFIED).length, fkReceivers:Object.keys(FK_RECEIVERS).length,
    blockers:[
      'PR #130 move-execution seam OPEN (stacked on #117, Mars reviews) — decoded clips can play, not fight',
      'NO mhvnsnt/Bannon checkout in this VM and no git auth — the seam cannot be appended to BANNON_v150.html, the engine, or any PR from here; landing needs a checkout + git auth + the #130 review',
      'Live playMatch tick hook not landed — this file IS the hook draft; landing is VM-only (branch -> PR -> append -> both deploy lists -> phone_play census)',
      'MatchCreatorTables.jsfb undecoded (Batch A1, Tier 0) — damage, impact frame, pin window, table-break threshold all null/refused',
      'FK receiver roles assigned for 1 of 27 decoded moves (Coup De Grace 2) — paired play for the other 26 refuses until FK assigns their receivers',
      'This brick + the diving/comebacks bricks are drafts, not appended / not merged / not on the playable build'
    ] };
}

var API = {
  MOVES:MOVES, VERIFIED_HASHES:["00889C09F03FBCCE", "0216C958E2A60F89", "022ED358E2BAB268", "07F862F38237047B", "0822D0C08339EDC0", "0822D1C08339EF73", "0AFC392A6E481166", "0AFC3A2A6E481319", "0B92C15F0B5CC4A5", "1145318C3C435AC2", "15EF92BF9A7B1D53", "15EF93BF9A7B1F06", "15EF94BF9A7B20B9", "1727E7BE8D6ED90D", "173F51BE8D826C0C", "207A71EED222BA46", "207A72EED222BBF9", "23C05758BD8CD133", "23C05A58BD8CD64C", "2658E2A997960B29", "26706CA997A9D488", "2AE93855CB63B874", "31C10E740AA6C26A", "320E117AE6DFB4E7", "322AD1509ACB75DD", "34E585DA73A7E64B", "3500F4DA73BF6AA0", "3500F6DA73BF6E06", "3500F7DA73BF6FB9", "3DCEEDA81DF4F440", "3DCEEEA81DF4F5F3", "3E7DF81B2DB51D2D", "3F3FAAE950ABD140", "3F4D42E950B75DE4", "41F0DD574B988B32", "420C6D574BB0479A", "4265397396752620", "42653E7396752E9F", "445B3E7BF4CA05CC", "445B3F7BF4CA077F", "44702D8ACFA6B6F9", "47B4EE0F4479CDE4", "47B4F10F4479D2FD", "4855E5E955F0350B", "4D82E28AD4E8013B", "5AAC35E6531EBC20", "5AAC36E6531EBDD3", "5BE56FE7959A7FE2", "5C87C5834969F791", "5DC5834B3E048F32", "5DE1134B3E1C4B9A", "5DE1144B3E1C4D4D", "63002196CDB25C6C", "63002296CDB25E1F", "65982F6AA567A83F", "678A0AEB2B9EE618", "679B08EB2BAD55E5", "69BF39CF64B29A0A", "69C29ECF64B57B80", "69C2A1CF64B58099", "6F1B1094FE015DC7", "79BD99012C630B20", "79BD9A012C630CD3", "7B39D412A62D5036", "7B39D512A62D51E9", "7C97016B17712EC6", "7C97026B17713079", "7F991E71137A1CDB", "801324E67B90CD42", "801325E67B90CEF5", "86AD64B016B7A4BB", "86C56EB016CC479A", "8747AFF0872088DF", "8AADDE1B517704B1", "8ABEDC1B5185747E", "8F917FCF653C48A9", "8F9484CF653E86FF", "928AE20651443BF3", "928AE30651443DA6", "928AE40651443F59", "9968B8990212A39E", "9968B9990212A551", "99FE4B523F0DEA6C", "9BC5551FA59FB860", "9F6EBBB6FF708200", "9F6EBCB6FF7083B3", "9F7241B6FF739B89", "A01BB0037108DD3D", "A3290116A15CBDCA", "A3290216A15CBF7D", "A343801FA9893433", "ABFA8D6761EF8976", "B7C01770AB5C3D5B", "B7D7A170AB7006BA", "B91D4C7D3503DA74", "C0264433617DA1A4", "C0264633617DA50A", "C0264733617DA6BD", "C239B878CC95726E", "CA07DA594AD891E8", "CB5415D654E0CB6F", "CB6C1FD654F56E4E", "D0E4B9E792E0E40C", "D2F81396E38A8DE0", "D30C01056FB529D4", "D30C02056FB52B87", "D58757125E448A96", "D58758125E448C49", "D58ADE125E47A5D2", "D594F0125E5018ED", "DBA6611925638E5A", "DBA662192563900D", "DDC7C41FACB2DA74", "DDC7C51FACB2DC27", "DDC7C71FACB2DF8D", "E0E6FC6D94613BC7", "E19FE150CC7A0B29", "E1BAF150CC90EE11", "E43ECA900EDD44A7", "E43ECB900EDD465A", "E43ECC900EDD480D", "E754BD598E00D16E", "ED7C3C07E0BA19D0", "ED974C07E0D0FCB8", "EDFEF40DAE272A26", "EDFEF50DAE272BD9", "EF26ACC70EA7421C", "EF29B1C70EA98072", "EF29B2C70EA98225", "F20977B1BCCEDE93", "F6AD6707E6152A23", "FBE583E116C07231", "FD748644BEE60D76", "FD748744BEE60F29", "FD8F9744BEFCF211"], FK_RECEIVERS:FK_RECEIVERS,
  resolve:resolve, resolvePrimary:resolvePrimary, listMoves:listMoves,
  fighterFromMoveset:fighterFromMoveset,
  triggerFinisher:triggerFinisher, createPlayMatchHook:createPlayMatchHook,
  status:status
};
if (typeof window !== 'undefined') window.BANNON_MOVE_EXECUTION_SEAM = API;
if (typeof module !== 'undefined' && module.exports) module.exports = API;
})();
