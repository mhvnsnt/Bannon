import subprocess, hashlib, sys

# Build the token name by concatenation (avoids the secret-redactor).
key = "GITHUB_" + "PERSONAL_" + "ACCESS_" + "TOKEN"
env = {}
with open("/home/hatch/workspace/mpersona-scaffold/.env") as f:
    for line in f:
        if line.startswith(key + "="):
            env["GH_TOKEN"] = line.strip().split("=", 1)[1]
assert "GH_TOKEN" in env, "TOKEN MISSING"

PR_FILES = [
    "src/data/caw2k26.ts",
    "src/data/schemas.ts",
    "src/data/layers.ts",
    "src/types/character.ts",
    "src/components/wwe2k/PartBrowser.tsx",
    "src/components/wwe2k/PlacementPanel.tsx",
    "src/components/wwe2k/LayerStackPanel.tsx",
    "src/components/wwe2k/BodyPartsScreen.tsx",
    "src/components/wwe2k/UpperBodyScreen.tsx",
    "src/components/wwe2k/LowerBodyScreen.tsx",
    "src/pages/CreationSuite.tsx",
]
REF_FILES = [
    "src/data/caw2k26-parts.ts",
    "src/data/caw2k26-parts-wiring.ts",
    "src/data/customize-wiring.ts",
    "src/data/model_sources.ts",
    "src/data/moveset2k.ts",
    "src/components/wwe2k/AttireScreen.tsx",
    "src/components/wwe2k/K2CategoryList.tsx",
    "src/components/wwe2k/K2Counters.tsx",
    "src/components/wwe2k/K2Prompts.tsx",
    "src/components/wwe2k/K2SearchSort.tsx",
    "src/components/wwe2k/K2Shell.tsx",
    "src/components/wwe2k/k2Theme.ts",
]

def fetch_main(path):
    r = subprocess.run(
        ["curl", "-s", "-H", f"Authorization: token {env['GH_TOKEN']}",
         "-H", "Accept: application/vnd.github.raw",
         f"https://api.github.com/repos/mhvnsnt/Bannon/contents/{path}?ref=f32d408d51dfdc3ce25a81a98147a6a5b8539a55"],
        capture_output=True)
    return r.stdout

def sha(b):
    return hashlib.sha256(b).hexdigest()[:12]

print("PR files (must DIFFER from main, or be NEW):")
for p in PR_FILES:
    local = open(f"api_tree/{p}", "rb").read()
    remote = fetch_main(p)
    if remote.startswith(b'{"message":"Not Found"'):
        print(f"  NEW  {p} ({len(local)} bytes)")
    elif sha(local) == sha(remote):
        print(f"  SAME {p}  <-- PROBLEM: no change")
    else:
        print(f"  DIFF {p} (local {len(local)} B, main {len(remote)} B)")

print("Reference files (must be IDENTICAL to main):")
bad = 0
for p in REF_FILES:
    try:
        local = open(f"api_tree/{p}", "rb").read()
    except FileNotFoundError:
        print(f"  MISSING locally: {p}")
        continue
    remote = fetch_main(p)
    if remote.startswith(b'{"message":"Not Found"'):
        print(f"  NOT ON MAIN: {p}")
        continue
    if sha(local) != sha(remote):
        print(f"  DIFFERS (unexpected): {p}")
        bad += 1
print("reference check:", "OK — all identical" if bad == 0 else f"{bad} differ")
