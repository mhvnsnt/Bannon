#!/usr/bin/env python3
"""Generate the 33-entry work list for the HUNT-OLDER download lane.
Reads download_list.json 'older', skips Black Tiger, maps names to target
base filenames (extension added later from the actual downloaded file type).
Output: TSV base_name <TAB> url"""
import json

NAMES = {
    "Abdullah The Butcher": "ABDULLAH_THE_BUTCHER_by_rahmanrefat16_2K19",
    "Buchanan": "BULL_BUCHANAN_RTC_by_Joe_2K19",
    "C.W. Anderson": "CW_ANDERSON_2K24_BACKPORT_by_mindolo2712_2K19",
    "Gedo": "GEDO_by_Dimma_2K19",
    "Giant Baba": "GIANT_BABA_by_Dimma_2K19",
    "Hirooki Goto": "HIROOKI_GOTO_by_Dimma_2K19",
    "Hiroyoshi Tenzan": "HIROYOSHI_TENZAN_by_Dimma_2K19",
    "Jado": "JADO_by_Dimma_2K19",
    "KAZ Hayashi": "KAZ_HAYASHI_by_Dimma_2K19",
    "Katsuhiko Nakajima": "KATSUHIKO_NAKAJIMA_V2_by_Dimma_2K19",
    "Katsuyori Shibata": "KATSUYORI_SHIBATA_MODERN_by_Dimma_2K19",
    "Kensuke Sasaki": "KENSUKE_SASAKI_V2_by_Dimma_2K19",
    "Koji Kanemoto": "KOJI_KANEMOTO_by_Dimma_2K19",
    "Masakatsu Funaki": "MASAKATSU_FUNAKI_by_Joe_2K19",
    "Masato Tanaka": "MASATO_TANAKA_by_Dimma_2K19",
    "Minoru Suzuki": "MINORU_SUZUKI_by_No_One_2K19",
    "Mohammed Yone": "MOHAMMED_YONE_by_Dimma_2K19",
    "Naomichi Marufuji": "NAOMICHI_MARUFUJI_CLASSIC_by_Dimma_2K19",
    "Riki Choshu": "RIKI_CHOSHU_by_Dimma_2K19",
    "Ryusuke Taguchi": "RYUSUKE_TAGUCHI_by_Dimma_2K19",
    "Satoshi Kojima": "SATOSHI_KOJIMA_by_Dimma_2K19",
    "Shinya Hashimoto": "SHINYA_HASHIMOTO_by_Dimma_2K19",
    "Takao Omori": "TAKAO_OMORI_by_Dimma_2K19",
    "Takashi Sugiura": "TAKASHI_SUGIURA_V2_by_Dimma_2K19",
    "Takeshi Morishima": "TAKESHI_MORISHIMA_by_Dimma_2K19",
    "Takeshi Rikio": "TAKESHI_RIKIO_by_Dimma_2K19",
    "Tatsumi Fujinami": "TATSUMI_FUJINAMI_by_Dimma_2K19",
    "Toru Yano": "TORU_YANO_by_Dimma_2K19",
    "Toshiaki Kawada": "TOSHIAKI_KAWADA_by_Dimma_2K19",
    "Yoshihiro Takayama": "YOSHIHIRO_TAKAYAMA_by_Dimma_2K19",
    "Yoshinari Ogawa": "YOSHINARI_OGAWA_by_Dimma_2K19",
    "Yoshinobu Kanemaru": "YOSHINOBU_KANEMARU_by_Dimma_2K19",
    "Yuji Nagata": "YUJI_NAGATA_by_Dimma_2K19",
}

with open("/home/hatch/workspace/koc2-newer-models/download_list.json") as f:
    data = json.load(f)

rows = []
for name, meta in data["older"]:
    if name == "Black Tiger":
        continue  # already in hand as BLACK_TIGER_MASK_by_Dimma_2K19.rar
    assert name in NAMES, f"no target name for {name!r}"
    rows.append((NAMES[name], meta["url"]))

assert len(rows) == 33, f"expected 33 rows, got {len(rows)}"
with open("/home/hatch/workspace/joemashups-pull/hunt-older-worklist.tsv", "w") as f:
    for base, url in rows:
        f.write(f"{base}\t{url}\n")
print(f"wrote {len(rows)} rows")
mega = sum(1 for _, u in rows if "mega.nz" in u)
drive = sum(1 for _, u in rows if "drive.google.com" in u)
print(f"drive={drive} mega={mega}")
