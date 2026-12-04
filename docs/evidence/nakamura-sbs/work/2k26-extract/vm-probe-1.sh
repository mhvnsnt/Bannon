#!/bin/bash
# READ-ONLY probe for the Nakamura 2K26 extraction plan.
# No extractions, no downloads, no deletes, no writes except stdout.
echo "===== 1. DISK ====="
df -h / /data 2>&1
echo
echo "===== 2. PPP RUNNER STATUS ====="
ps aux | grep -i "[R]unner.Worker" || echo "NO Runner.Worker process running"
ps aux | grep -i "[a]ctions-runner" | head -10 || true
echo "--- _work sizes ---"
du -sh /home/ubuntu/actions-runner-ppp/_work 2>&1
du -sh /home/ubuntu/actions-runner-ppp/_work/* 2>/dev/null | sort -rh | head -10
echo "--- listener services ---"
systemctl is-active actions.runner.* 2>/dev/null | head -5; systemctl list-units --type=service 2>/dev/null | grep -i runner | head -5
echo
echo "===== 3. GAMEDRIVE PARTIAL CAKs ====="
ls -la /data/2k/downloads/2k26/ 2>&1
echo "--- find bakedfile90 anywhere under /data/2k ---"
find /data/2k -iname "*bakedfile90*" 2>/dev/null
echo
echo "===== 4. SPARSE MAP of GameDrive bakedfile90.cak ====="
BF90=$(find /data/2k/downloads/2k26 -iname "*bakedfile90*" 2>/dev/null | head -1)
echo "BF90=$BF90"
if [ -n "$BF90" ]; then
  ls -l "$BF90"
  du -h --apparent-size "$BF90"; du -h "$BF90"
  xxd -l 64 "$BF90" 2>&1 | head -5
  python3 - "$BF90" <<'PYEOF'
import os, sys
p = sys.argv[1]
f = os.open(p, os.O_RDONLY)
size = os.fstat(f).st_size
print("logical size:", size)
extents = []
pos = 0
try:
    while pos < size:
        try:
            d = os.lseek(f, pos, os.SEEK_DATA)
        except OSError:
            break
        h = os.lseek(f, d, os.SEEK_HOLE)
        extents.append((d, h))
        pos = h
except OSError as e:
    print("SEEK_DATA unsupported:", e)
data = sum(h - d for d, h in extents)
print("data extents:", len(extents), "| real bytes:", data, "| pct:", round(100.0 * data / size, 2) if size else 0)
print("offset 0 present:", bool(extents) and extents[0][0] == 0)
for d, h in extents[:25]:
    print(f"  data [{d} .. {h}) len {h-d}")
if len(extents) > 25:
    print(f"  ... +{len(extents)-25} more extents")
    print("  last:", extents[-1])
os.close(f)
PYEOF
fi
echo
echo "===== 5. TOOLS PRESENT? ====="
ls -la /data/2k/tools/ 2>&1 | head -40
echo "--- cak-list.js head (usage) ---"
head -60 /data/2k/tools/cak-list.js 2>&1
echo "--- cak-extract-plan.js head ---"
head -40 /data/2k/tools/cak-extract-plan.js 2>&1
echo "--- animation sources on VM ---"
ls /data/2k/tools/animation-converter-src/ /data/2k/tools/animation-toolchain-src/ 2>&1 | head -20
echo
echo "===== 6. NAKAMURA .mcd ANYWHERE ON VM? ====="
find /data/2k/extracted -path "*630*" -name "*.mcd" 2>/dev/null; echo "(end 630 .mcd find)"
find /data/2k/extracted -iname "*nakamura*" 2>/dev/null | head -20; echo "(end nakamura find)"
echo "--- Kinshasa MotionArea .clips in extracted subsets? ---"
find /data/2k/extracted -name "MotionArea_33000_33200.clips" -o -name "MotionArea_33400_33500.clips" -o -name "MotionArea_42550_42850.clips" -o -name "MotionArea_50375_50990.clips" 2>/dev/null; echo "(end clips find)"
find /data/2k/extracted -name "*.clips" 2>/dev/null | wc -l
echo
echo "===== 7. FITGIRL BIN PATHS (for the extraction script) ====="
ls -la /data/2k/downloads/2k26fg/ 2>&1 | head; find /data/2k/downloads -maxdepth 3 -name "fg-0*.bin" 2>/dev/null
echo "--- wine C: toolchain present? ---"
ls ~/.wine/drive_c/ 2>/dev/null | head -30
ls ~/.wine/drive_c/unarc* ~/.wine/drive_c/arc.ini 2>/dev/null
echo "===== DONE ====="
