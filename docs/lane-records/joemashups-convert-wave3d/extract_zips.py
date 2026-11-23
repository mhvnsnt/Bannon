#!/usr/bin/env python3
"""Extract wave-3d ZIP mods into extracted/."""
import os, shutil, zipfile
SRC = os.path.expanduser("~/workspace/joemashups-pull/sources/pwm-free")
EXT = os.path.expanduser("~/workspace/joemashups-convert-wave3d/extracted")
JOBS = [
    ("THE_MIZ_26_by_Breezus.zip", "The_Miz_26"),
    ("The V Pack/Big_Daddy_V_Breezus.zip", "VPack/Big_Daddy_V"),
    ("The V Pack/Big_Daddy_Voodoo_Breezus.zip", "VPack/Big_Daddy_Voodoo"),
    ("The V Pack/Viscera_2006_Breezus.zip", "VPack/Viscera_2006"),
    ("The V Pack/Viscera_Mabel_WWF_Breezus.zip", "VPack/Mabel_WWF"),
    ("The V Pack/Viscera_Ministry_Breezus.zip", "VPack/Viscera_Ministry"),
    ("VISCERA_1999_by_Breezus.zip", "Viscera_1999"),
]
for arc, dest in JOBS:
    out = os.path.join(EXT, dest)
    os.makedirs(out, exist_ok=True)
    with zipfile.ZipFile(os.path.join(SRC, arc)) as z:
        bad = z.testzip()
        assert bad is None, f"{arc}: corrupt member {bad}"
        z.extractall(out)
        print(f"{arc}: {len(z.namelist())} entries -> {dest}")
# Gallows: already a directory, copy as-is
shutil.copytree(os.path.join(SRC, "SES_LUKE_GALLOWS_2010"),
                os.path.join(EXT, "Luke_Gallows_2010"), dirs_exist_ok=True)
n = sum(len(fs) for _, _, fs in os.walk(os.path.join(EXT, "Luke_Gallows_2010")))
print(f"SES_LUKE_GALLOWS_2010: {n} files copied")
