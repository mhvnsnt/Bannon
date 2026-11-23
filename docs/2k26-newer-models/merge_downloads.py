#!/usr/bin/env python3
"""Merge the two download lanes' results into table.json / newer_models.csv."""
import json, csv

WD = "/home/hatch/workspace/koc2-newer-models"

# wrestler -> (file/dir in pwm-free/, bytes)
DOWNLOADED = {
    # newer lane (9 mods, 10 wrestlers)
    "Big John Tenta": ("EARTHQUAKE_2_ATTIRES_by_Breezus_2K25/", 68948197),
    "Hiroshi Tanahashi": ("HIROSHI_TANAHASHI_by_rahmanrefat16_2K24.7z", 32313213),
    "Jushin Thunder Liger": ("JUSHIN_THUNDER_LIGER_by_WhereTheFdidTheEgo_2K25.zip", 118240535),
    "KENTA": ("KENTA_23_by_gg_2K23.rar", 20544112),
    "Kenta Kobashi": ("KENTA_KOBASHI_by_les2theuniverse_2K26/", 84125019),
    "Low Ki": ("KAVAL_10_by_thirteen_2K26.zip", 133191006),
    "Masahiro Chono": ("MASAHIRO_CHONO_by_tkn57_2K23.rar", 28054074),
    "Scott Norton": ("SCOTT_NORTON_by_tkn57_2K23.rar", 58901783),
    "The Gladiator": ("EXTREME_INVITATIONAL_PACK_by_JackCrimsonCAWs_2K26.zip", 228642028),
    "Vansack Acid": ("EXTREME_INVITATIONAL_PACK_by_JackCrimsonCAWs_2K26.zip", 228642028),
    # older lane (32 mods)
    "Abdullah The Butcher": ("ABDULLAH_THE_BUTCHER_by_rahmanrefat16_2K19.7z", 18266639),
    "Buchanan": ("BULL_BUCHANAN_RTC_by_Joe_2K19.rar", 18246954),
    "C.W. Anderson": ("CW_ANDERSON_2K24_BACKPORT_by_mindolo2712_2K19.7z", 30192797),
    "Gedo": ("GEDO_by_Dimma_2K19.rar", 21948568),
    "Giant Baba": ("GIANT_BABA_by_Dimma_2K19.rar", 22864541),
    "Hirooki Goto": ("HIROOKI_GOTO_by_Dimma_2K19.rar", 21742550),
    "Hiroyoshi Tenzan": ("HIROYOSHI_TENZAN_by_Dimma_2K19.rar", 15036865),
    "Jado": ("JADO_by_Dimma_2K19.rar", 14471963),
    "KAZ Hayashi": ("KAZ_HAYASHI_by_Dimma_2K19.rar", 24857632),
    "Katsuhiko Nakajima": ("KATSUHIKO_NAKAJIMA_V2_by_Dimma_2K19.rar", 16219001),
    "Katsuyori Shibata": ("KATSUYORI_SHIBATA_MODERN_by_Dimma_2K19.rar", 15762155),
    "Kensuke Sasaki": ("KENSUKE_SASAKI_V2_by_Dimma_2K19.rar", 14835482),
    "Koji Kanemoto": ("KOJI_KANEMOTO_by_Dimma_2K19.rar", 17230171),
    "Masakatsu Funaki": ("MASAKATSU_FUNAKI_by_Joe_2K19.rar", 42579228),
    "Masato Tanaka": ("MASATO_TANAKA_by_Dimma_2K19.rar", 19248681),
    "Mohammed Yone": ("MOHAMMED_YONE_by_Dimma_2K19.rar", 18174549),
    "Naomichi Marufuji": ("NAOMICHI_MARUFUJI_CLASSIC_by_Dimma_2K19.rar", 14754568),
    "Riki Choshu": ("RIKI_CHOSHU_by_Dimma_2K19.zip", 15003353),
    "Ryusuke Taguchi": ("RYUSUKE_TAGUCHI_by_Dimma_2K19.rar", 20896552),
    "Satoshi Kojima": ("SATOSHI_KOJIMA_by_Dimma_2K19.rar", 72516389),
    "Shinya Hashimoto": ("SHINYA_HASHIMOTO_by_Dimma_2K19.rar", 18213642),
    "Takao Omori": ("TAKAO_OMORI_by_Dimma_2K19.rar", 56503951),
    "Takashi Sugiura": ("TAKASHI_SUGIURA_V2_by_Dimma_2K19.rar", 19733550),
    "Takeshi Morishima": ("TAKESHI_MORISHIMA_by_Dimma_2K19.rar", 15443281),
    "Takeshi Rikio": ("TAKESHI_RIKIO_by_Dimma_2K19.rar", 20506885),
    "Tatsumi Fujinami": ("TATSUMI_FUJINAMI_by_Dimma_2K19.rar", 17492548),
    "Toru Yano": ("TORU_YANO_by_Dimma_2K19.rar", 14568259),
    "Toshiaki Kawada": ("TOSHIAKI_KAWADA_by_Dimma_2K19.rar", 19722182),
    "Yoshihiro Takayama": ("YOSHIHIRO_TAKAYAMA_by_Dimma_2K19.rar", 34614590),
    "Yoshinari Ogawa": ("YOSHINARI_OGAWA_by_Dimma_2K19.rar", 20718347),
    "Yoshinobu Kanemaru": ("YOSHINOBU_KANEMARU_by_Dimma_2K19.rar", 15271502),
    "Yuji Nagata": ("YUJI_NAGATA_by_Dimma_2K19.rar", 21569219),
    # deep-dive (already in pwm-free/)
    "Black Tiger": ("BLACK_TIGER_MASK_by_Dimma_2K19.rar", 39461303),
    "Shinsuke Nakamura": ("SHINSUKE_NAKAMURA_NOAH_by_JackCrimsonCAWs_2K23.zip + SHINSUKE_NAKAMURA_15-19_PACK_by_SES_HEAD_2K25.rar", 164008544),
}

rows = json.load(open(f"{WD}/table.json"))
n_dl = 0
for r in rows:
    name = r["name"]
    if name in DOWNLOADED:
        fn, b = DOWNLOADED[name]
        r["downloaded_file"] = fn
        r["downloaded_bytes"] = b
        if r["status"].startswith("found-free"):
            r["status"] = r["status"].replace("found-free", "downloaded-free", 1)
        n_dl += 1
    else:
        r["downloaded_file"] = ""
        r["downloaded_bytes"] = ""
    if name == "Minoru Suzuki":
        r["status"] = "found-free (2K19 fallback) — DOWNLOAD FAILED (MEGA EBLOCKED, retry later)"
        r["notes"] = ("MEGA returned 'EBLOCKED, User blocked' 3x (IP-level anonymous block, "
                      "not a dead link). Retry in a few hours from this VM, or from another "
                      "IP / a logged-in MEGA account. Re-runnable driver: "
                      "~/workspace/joemashups-pull/hunt-older-download.sh")
    if name == "The Gladiator":
        r["notes"] = ("VERIFIED IN PACK: Mike Awesome (2 variants, slot 111) confirmed inside "
                      "the Extreme Invitational Pack on download, with profile JSON + roster image.")
    if name == "Vansack Acid":
        r["notes"] = ("VERIFIED IN PACK: Trent Acid (slot 128) confirmed inside the Extreme "
                      "Invitational Pack on download, with profile JSON + roster image. "
                      "Pack also contains Brain Damage, Sabu, Sawyer Wreck, Super Dragon.")
    if name == "Power Warrior":
        r["downloaded_file"] = "KENSUKE_SASAKI_V2_by_Dimma_2K19.rar (shared with Sasaki)"
        r["downloaded_bytes"] = 14835482

json.dump(rows, open(f"{WD}/table.json", "w"), indent=1)
fields = list(rows[0].keys())
with open(f"{WD}/newer_models.csv", "w", newline="") as f:
    wr = csv.DictWriter(f, fieldnames=fields)
    wr.writeheader()
    wr.writerows(rows)

from collections import Counter
print("rows:", len(rows), "| with downloaded_file:", n_dl)
print(Counter(r["status"] for r in rows))
total = sum(DOWNLOADED[n][1] for n in DOWNLOADED if n != "Vansack Acid")
print("total downloaded bytes (deduped, incl. deep-dive):", total)
