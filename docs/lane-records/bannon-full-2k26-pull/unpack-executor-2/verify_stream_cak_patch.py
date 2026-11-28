#!/usr/bin/env python3
"""Verify the VM's stream-cak.sh matches EXACTLY what (k2)'s
patch-stream-cak.py would produce (static check, run locally against
the scp-fetched copy). Also checks the old unguarded restore_temp is gone
and the guard matches pull-bf01-only.sh's semantics."""
import sys

PATCH = "/home/hatch/workspace/bannon-full-2k26-pull/unpack-executor-2/patch-stream-cak.py"
FETCHED = "/home/hatch/workspace/bannon-full-2k26-pull/unpack-executor-2/stream-cak.sh.patched"

patch = open(PATCH).read()
fetched = open(FETCHED).read()

# Extract the old/new literals from the patch script via ast (robust to
# escaped quotes inside the triple-quoted blocks).
import ast
tree = ast.parse(patch)
ns = {}
for node in ast.walk(tree):
    if isinstance(node, ast.Assign) and len(node.targets) == 1:
        t = node.targets[0]
        if isinstance(t, ast.Name) and t.id in ("old1", "new1", "old2", "new2", "old3", "new3"):
            ns[t.id] = ast.literal_eval(node.value)
assert set(ns) == {"old1", "new1", "old2", "new2", "old3", "new3"}, f"missing literals: {set(ns)}"

ok = True
for name in ("new1", "new2", "new3"):
    if ns[name] in fetched:
        print(f"OK   {name} present verbatim in VM stream-cak.sh")
    else:
        print(f"FAIL {name} NOT present verbatim")
        ok = False

# Old unguarded restore_temp must be gone
if ns["old2"] in fetched:
    print("FAIL old unguarded restore_temp still present")
    ok = False
else:
    print("OK   old unguarded restore_temp gone")

# No duplicate flag declaration (patch must not have run twice)
if fetched.count("TEMP_REDIRECTED=0") == 1 and fetched.count("TEMP_REDIRECTED=1") == 1:
    print("OK   TEMP_REDIRECTED declared once, set once")
else:
    print(f"FAIL flag counts: =0 x{fetched.count('TEMP_REDIRECTED=0')}, =1 x{fetched.count('TEMP_REDIRECTED=1')}")
    ok = False

# Guard semantics match pull-bf01-only.sh: restore only if flag==1 and symlink
if 'if [ "$TEMP_REDIRECTED" = "1" ] && [ -L "$WINE_TEMP" ]; then' in fetched:
    print("OK   restore guard matches pull-bf01-only.sh semantics")
else:
    print("FAIL restore guard does not match bf01 semantics")
    ok = False

# k2's patch is STRICTER than bf01 on shm cleanup (bf01 rm -rf's unconditionally)
if 'if [ "$TEMP_REDIRECTED" = "1" ]; then\n    rm -rf "$SHM_TEMP"' in fetched:
    print("OK   shm cleanup also flag-guarded (stricter than bf01)")
else:
    print("FAIL shm cleanup not flag-guarded")
    ok = False

print("STATIC VERIFICATION:", "PASS" if ok else "FAIL")
sys.exit(0 if ok else 1)
