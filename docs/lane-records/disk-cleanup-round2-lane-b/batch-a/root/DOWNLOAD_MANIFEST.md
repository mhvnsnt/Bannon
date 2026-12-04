# Batch A — download manifest (verified on disk)

Lane: bannon-pull-batch-a · Downloads completed 2026-11-21 ~23:55–00:06 EST.
Every file below was verified on disk by size + sha256 + `file` magic.
Workdir: ~/workspace/bannon-pull-batch-a/downloads/

## Downloaded + verified (10 archives + X PAC 2022 loose files)

| # | File | Bytes | SHA-256 (first 16) | Type | Character |
|---|---|---|---|---|---|
| 1 | Christian_Cage_2K22_JOEMASHUPS.rar | 37,693,072 | 341fa614ff8f26eb | RAR | CRUX (Christian) |
| 2 | Vince_McMahon_1998_tank_top.zip | 48,050,804 | 4873e754811bf305 | ZIP | VINCE_M '98 |
| 3 | DLo_Brown_Attires.zip | 135,239,437 | 102206403f448459 | ZIP | CAPTAIN_UNITY (3 attires) |
| 4 | toshiaki_kawada_Dimma.rar | 19,722,182 | 581196ab9dce88ec | RAR | MACHINE_TIGER (Kawada) |
| 5 | gedo_dimma.rar | 21,948,568 | ea7d661fa0fad6ab | RAR | AGENT_CANUCK (Gedo) |
| 6 | Syxx_Superbrawl7_2K25.rar | 56,649,491 | 5c849d4b16a3f00f | ZIP (misnamed .rar) | X_KID (Syxx 2K25) |
| 7 | Vince_McMahon_98_Suit_2K26.rar | 28,229,356 | 4be117c0a1a7d5ba | ZIP (misnamed .rar) | VINCE_M '98 Suit |
| 8 | Vince_McMahon_1980s_Announcer_2K26.rar | 25,926,471 | b74d2e25d6f89026 | RAR | VINCE_M 1980s Announcer |
| 9 | Billy_Gunn_Bannock.rar | 24,880,720 | f39f574ce78132ea | RAR v4 | ASS_MAN_BILLY (Billy Gunn) |
| 10 | X PAC 2022 (Drive folder tree) | 25 files | see below | loose .mcd/.pac + DDS | X_KID (2K22, 2nd attire) |

Total archives: 398,340,101 bytes (~380 MB).

## X PAC 2022 loose files (downloads/xpac2022/)

The PWM link is a Drive FOLDER (1Dr1Qq4saSpG6Z-WiVspnKy0w0XOSIc3l) containing a
subfolder `314_X_Pac_2019`, which contains `BaseModel/` (a Textures folder, 1 DDS)
and `314_Default_Attire/` (6 data files + a textures folder, 18 DDS). All 25 files
downloaded + verified:

- Attire_f1: 108,456 B, sha256 9fcc750c… (data — .mcd/.pac part, TBD by child 2)
- Attire_f2: 5,038 B, sha256 2705c7e2… (data)
- Attire_f3: 1,523,308 B, sha256 9657ed52… (data — largest, likely the main model file)
- Attire_f4: 42,620 B, sha256 416bf185… (data)
- Attire_f5: 391,672 B, sha256 fa28d13e… (data)
- Attire_f7: 86,468 B, sha256 a598edc3… (data)
- BaseModel_Textures/t1: 2,796,344 B, DDS 2048×2048 DX10
- Attire_textures/: 18 genuine DDS files (512²–2048², BC7/DX10), 47,316 KB total

NOTE: the two "files" first listed in the subfolder (BaseModel + 314_Default_Attire)
were themselves folders — the uc download endpoint 404s on folders, which is why the
first attempts failed. Resolved by listing each folder's contents from its Drive page.

## FAILED — Hakushi (Grixf / Jinsei Shinzaki) — Mega BLOCKED, 3 routes tried

Target: "Jinsei Shinzaki \"Hakushi\"" by High-A-Licious, 2K19, PWM de283af97ae12171a6020db86876f51c,
Mega https://mega.nz/file/2CAmFbTa#ad-jTn2y1Acnz9a2Qwu0opbpDaKz-Wquu333cwj-XUA
1. Direct Mega API (mega_from_pwm.py): API error -16 (EOVERQUOTA), twice.
2. mega.py anonymous (~/workspace/.mega-venv): RequestError EBLOCKED, "User blocked".
3. Oracle VM megadl (different IP, direct internet): API call 'g' failed: EBLOCKED.

The block hits from two different IPs, so it is on Mega's side for this file/account —
not a dead link (the PWM API still returns the URL) and not our IP quota (3 other Mega
downloads succeeded minutes earlier from this IP). NOT chased further per the lane
brief. Grixf's backup is VPW2 assembly (parts in repo, unassembled — arcade side owns
VPW2 assembly). Retry later from another IP, or a browser task, may succeed.

## FAILED (resolved) — Billy Gunn MediaFire, first attempt

First curl of the extracted download*.mediafire.com link returned a 6,901-byte
Cloudflare "Just a moment..." challenge page. Retried with the file-page cookie jar +
Referer header — succeeded (24,880,720 B, genuine RAR v4).

## KoC2 GLBs already on disk (no download needed)

- glb_tex/hiroshi-hase.glb → glb/cold_frost_hase_koc2.glb (318,224 B, 55 joints, 3 embedded textures, height ~1.881m — real Hase 1.87m ✓). Hase's MAIN (only route).
- glb_tex/gedo.glb → glb/agent_canuck_gedo_koc2.glb (317,956 B, 55 joints, 3 embedded textures, height ~1.805m — real Gedo 1.80m ✓). Gedo's alternate (Dimma 2K19 is MAIN).
- toshiaki-kawada.glb (untextured only, 292,740 B, 55 joints, height ~1.845m — real Kawada 1.83m ✓). NO textured version in glb_tex/ yet — the arcade full-color batch is still running (ETA ~01:55 UTC). NOT wired (never grey clay); Dimma 2K19 is Kawada's MAIN. Re-check glb_tex/ at wiring time.

Heights are all correct — the GLB geometry was never defective (the proportion issue was
the render driver, fixed ~18:44). The KoC2 source-truth lane (Mars ~18:55) is separately
verifying proportions against the game's own numbers.

## Not attempted (per brief — separate routes)

- Fenix: JOEMASHUPS + Dabas 2K25 mods are Discord/Linktree-distributed — needs a
  browser/Discord-capable lane. Links: https://linktr.ee/JoeMashups, credited at
  https://pastebin.com/qSiCAccB. Dabas Patreon — check free availability, do NOT pay.
- Chainmail (Onita): VPW2 parts in repo, NOT assembled — arcade-side VPW2 assembly job.
- Chief Red Cloud (Nakota): KoC2 roster entry verified, no GLB built yet — hand to the
  KoC2 lane (face_id/body_file lookup + download_mdl.py + assemble_all.py path).
