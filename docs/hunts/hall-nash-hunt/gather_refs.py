import json, os, subprocess, hashlib
REF = os.path.expanduser("~/workspace/hall-nash-hunt/references")
os.makedirs(f"{REF}/nash-tna", exist_ok=True)
os.makedirs(f"{REF}/razor-ramon", exist_ok=True)
os.makedirs(f"{REF}/scott-hall", exist_ok=True)
os.makedirs(f"{REF}/kevin-nash", exist_ok=True)
UA = "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 Chrome/120 Safari/537.36"
manifest = []

def fetch(url, dest, what, source):
    if os.path.exists(dest) and os.path.getsize(dest) > 0:
        print(f"SKIP {dest}")
    else:
        r = subprocess.run(["curl", "-fsSL", "--connect-timeout", "15", "--max-time", "120",
                            "-A", UA, "-o", dest, url], capture_output=True, text=True)
        if r.returncode != 0:
            print(f"FAIL {what}: {r.stderr[:150]}")
            return
    # verify it's an image
    with open(dest, "rb") as f:
        magic = f.read(12)
    ok = magic.startswith((b"\xff\xd8\xff", b"\x89PNG", b"RIFF", b"GIF8"))
    if not ok:
        print(f"NOT-IMAGE {what} ({len(magic)} bytes magic {magic[:8]!r}) — removing")
        os.remove(dest)
        return
    h = hashlib.sha256(open(dest, "rb").read()).hexdigest()
    manifest.append({"file": os.path.relpath(dest, REF), "source_url": url, "source_page": source,
                     "shows": what, "bytes": os.path.getsize(dest), "sha256": h})
    print(f"OK {what}: {os.path.getsize(dest)} B")

# PWM previews for the key character mods (author in-game previews)
RAW = os.path.expanduser("~/workspace/hall-nash-hunt/raw")
WANT = {
    13085: ("nash-tna", "Kevin Nash Main Event Mafia 2K25 (slimhimbo)"),
    14156: ("razor-ramon", "Razor Ramon attire pack 2K26 (boz2306)"),
    14579: ("scott-hall", "Scott Hall '98 Pack 2K26 (Jeb)"),
    13345: ("kevin-nash", "Kevin Nash 2003 2K25 (Jebuscrisps)"),
    10431: ("kevin-nash", "nWo Kevin Nash 2K23 (keno)"),
    8483: ("razor-ramon", "Razor Ramon 5-Pack 2K19 (Tricky McGee)"),
    3408: ("kevin-nash", "Diesel Wrestlemania 11 2K19 (Just Not)"),
    8558: ("scott-hall", "Scott Hall B&W 2K22 (sixZzRipZz)"),
    6730: ("kevin-nash", "Kevin Nash Modern 2K22 (NicolasSync)"),
}
seen = set()
for fn in os.listdir(RAW):
    if not fn.endswith(".json"):
        continue
    d = json.load(open(os.path.join(RAW, fn)))
    for it in d.get("data", []):
        if it.get("id") in WANT and it["id"] not in seen:
            seen.add(it["id"])
            folder, label = WANT[it["id"]]
            for key in ("thumbnail", "preview1", "preview2", "preview3"):
                u = it.get(key)
                if not u:
                    continue
                ext = "jpg" if ".jpg" in u or ".jpeg" in u else ("png" if ".png" in u else "webp")
                dest = f"{REF}/{folder}/pwm-{it['id']}-{key}.{ext}"
                fetch(u, dest, f"{label} — PWM {key}", f"https://prowrestlingmods.io (PWM id {it['id']})")

# Web reference photos
fetch("https://static0.thesportsterimages.com/wordpress/wp-content/uploads/2016/11/Kevin-Nash-e1479160067397.jpg",
      f"{REF}/nash-tna/nash-tna-no-surrender-red-trunks.jpg",
      "Kevin Nash in TNA (No Surrender) — shirtless, red trunks, long graying hair, goatee, holding TNA Legends title",
      "https://www.thesportster.com/wrestling/15-wwe-employees-who-have-a-chance-to-make-the-tna-hall-of-fame/")
fetch("https://www.wwe.com/f/styles/gallery_img_l/public/photo/image/2013/03/Nitro_01041999_0072.jpg",
      f"{REF}/kevin-nash/nash-wcw-nitro-1999-red-wolf.jpg",
      "Kevin Nash WCW Nitro 1999 entrance — red wolf sleeveless shirt, black leather pants with red fringe, long blonde hair, goatee",
      "https://www.wwe.com/classics/wcw/wcw-nitro-photos")
fetch("https://www.pwpix.net/wp/wp-content/uploads/2019/01/42986274_2125767087740548_6877822951013002584_n.jpg",
      f"{REF}/razor-ramon/razor-purple-vest-gold-chains.jpg",
      "Razor Ramon studio portrait — signature purple vest, gold chains, toothpick pose",
      "https://www.pwpix.net/")
fetch("https://i.pinimg.com/originals/7d/c8/7d/7dc87d57ba111d98943abe6ac986f4e0.jpg",
      f"{REF}/razor-ramon/razor-studio-arms-crossed.jpg",
      "Razor Ramon studio portrait, arms crossed — vest + tights + boots full look",
      "https://www.pinterest.com/")
fetch("https://www.wwe.com/f/styles/gallery_img_l/public/photo/image/2012/09/SS-95-08.jpg",
      f"{REF}/razor-ramon/razor-summerslam-95-ring.jpg",
      "Razor Ramon in-ring SummerSlam 1995 — vest, tights, pointing pose",
      "https://www.wwe.com/")
fetch("https://static0.thesportsterimages.com/wordpress/wp-content/uploads/2017/11/Razor-Ramon.jpg",
      f"{REF}/razor-ramon/razor-entrance-pyro.jpg",
      "Razor Ramon entrance with pyro — vest and tights in arena lighting",
      "https://www.thesportster.com/")
json.dump(manifest, open(f"{REF}/manifest.json", "w"), indent=1)
print(f"MANIFEST: {len(manifest)} images")
