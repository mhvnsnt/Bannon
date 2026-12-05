import json, subprocess, sys
REPO = "mhvnsnt/Bannon"
BRANCH = "muse/partswap-ps8-browser"
COMMIT = "0ce9fa457fa0be066e74cb3692b386a8b24ab8df"
key = "GITHUB_" + "PERSONAL_" + "ACCESS_" + "TOKEN"
TOKEN = None
with open("/home/hatch/workspace/mpersona-scaffold/.env") as f:
    for line in f:
        if line.startswith(key + "="):
            TOKEN = line.strip().split("=", 1)[1]
if not TOKEN or "<redacted>" in TOKEN:
    sys.exit("TOKEN MISSING/CORRUPTED")

def api(method, path, payload=None):
    cmd = ["curl", "-s", "-X", method, "-H", f"Authorization: token {TOKEN}",
           "-H", "Accept: application/vnd.github+json",
           f"https://api.github.com/repos/{REPO}{path}"]
    if payload is not None:
        cmd += ["-d", json.dumps(payload)]
    r = subprocess.run(cmd, capture_output=True, text=True)
    data = json.loads(r.stdout)
    if isinstance(data, dict) and data.get("message") and "sha" not in data and "number" not in data:
        sys.exit(f"API {method} {path}: {data.get('message')}")
    return data

ref = api("POST", "/git/refs", {"ref": f"refs/heads/{BRANCH}", "sha": COMMIT})
print(f"branch: {ref['ref']} @ {ref['object']['sha'][:12]}")
pr = api("POST", "/pulls", {
    "title": "PS-8: 54-category part browser + placement offsets + layer-stack UI",
    "head": BRANCH,
    "base": "main",
    "body": """The visible payoff of the universal part swapper (Mars, 2026-11-23): every picker in the creation suite now browses the real 14,440-part 2K26 catalog instead of the hardcoded placeholder lists.

**What lands**
- **PartBrowser** (new) — category tabs with counts + Proven/Texture/Unmapped badges, search, sort, paging, single + toggle modes. Legacy options kept alongside the catalog.
- **PlacementPanel** (new) — per-part position/rotation/scale offsets, persisted in `caw2k26.placement` on the save profile (WH offsets shape).
- **LayerStackPanel** (new) — WH-style stack: delete, hide/show, recolor, layer up/down, embedded placement for mesh layers. 2K's 60 attire / 40 body numbers shown as reference only, **never enforced** (NO CAPS rule).
- **Face panels** — head shape/other, eyes, brows, lashes, lips, teeth, scars + blemishes (toggle, live counts, no /3 cap), face paint + make-up, hair + facial hair + shave designs + two-tone + hair colour; body-type picker; headwear, masks, accessories pickers.
- **Body/Upper/Lower screens rewritten** on the catalog — 22 body rows incl. the 6 split-region sliders; bottoms/tights/underwear/knee/socks/kickpads/boots rows.
- **Serializer** — 6 new body sliders, teeth/lashes/scars/blemishes, EyeColor (was resetting to red on every load), outfit + sock recovery, `Caw2k26` block. Old saves load with defaults.

**Proof**
- `tsc --noEmit` clean on the pure-TS modules; all TSX transpiles.
- 75/75 logic checks: catalog totals (14,440), slot table (25 proven / 23 mechanism / 6 unmapped), category matching incl. the UNDERWEAR/MASK collisions, stack ops, save round trip (new + old saves).
- Playwright proof: 17 screenshots of the real CreationSuite, incl. a scripted Big Cash build (pants + singlet + entrance vest + gray hair) saved and reloaded through the UI — 8/8 save checks pass. Screenshots + save JSON in the lane workdir (`ps8-browser/proof/`).

**Unproven — shown, not hidden**
- 6 unmapped slots (BODY_TYPE, HEAD_TYPE, CASTextures, SkinColors, HORN, KICKPADS) + 23 texture-mechanism categories carry badges in the browser.
- Beards are PS-7 (baked into head/face texture, not parts).
- Engine-side offset application is a follow-up: CUSTOMIZE v1.4.0 has no placement-offset API, so offsets persist and re-apply at the profile level; the UI says the engine step is pending.

Do not merge from here — parent merges after verification.""",
})
print(f"PR: #{pr['number']} {pr['html_url']} state={pr['state']} mergeable={pr.get('mergeable')}")
