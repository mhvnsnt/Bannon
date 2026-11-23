import os, glob
from PIL import Image
base = os.path.expanduser("~/workspace/bannon-universe-gm-rosters-shows/images")
OUT = base + "/INDEX.md"

SHOWS = [
 ("monday-night-nwc","MONDAY NIGHT NWC","Monday","NWC","#7a3ad0 / #22ff88","They fight for honor. We fight for equity.","NWC_2K"),
 ("wednesday-night-slaughterhouse","WEDNESDAY NIGHT SLAUGHTERHOUSE","Wednesday","STICKUP","#ff2222 / #1e1e1e","Blood for the Martyr.","STICKUP_2K"),
 ("friday-night-jpcw","FRIDAY NIGHT JPCW","Friday","JPCW","#2c3e78 / #33ccff","We are the bone-breakers. We are the architects of pain.","JPCW_2K"),
 ("saturday-night-level-99","SATURDAY NIGHT LEVEL 99","Saturday","SHINOBI","#39ff14 / #0a0a0a","I am the meta. I am the frame rate.","SHINOBI_2K"),
 ("sunday-night-core-unlocked","SUNDAY NIGHT CORE UNLOCKED","Sunday","BUC","#ffcf33 / #111111","You can't delete the root directory.","BANNON_2K"),
 ("monday-night-iron","MONDAY NIGHT IRON","Monday","IRONDOJO","#8895a5 / #34495e","We don't fight for ratings. We fight for rations.","IRONDOJO_2K"),
 ("wednesday-night-vogue","WEDNESDAY NIGHT VOGUE","Wednesday","HOLLYWOOD","#d4af37 / #111111","Tonight we don't wrestle. We perform.","HOLLYWOOD_2K"),
]
BRANDS = [
 ("bannon","BANNON","BANNON","THE ARCHITECT","#ff7a1a","—"),
 ("buc","BUC","BANNON Underground Championship","UNDERGROUND","#ffcf33","SUNDAY NIGHT CORE UNLOCKED"),
 ("awe","AWE","Apex Wrestling Entertainment","GLOBAL SPECTACLE","#ffcc33","TBD — no weekly show name in canon"),
 ("jpcw","JPCW","Japan Proresu Championship Wrestling","STRONG STYLE","#33ccff","FRIDAY NIGHT JPCW"),
 ("nwc","NWC","NWC","HOSTILE TAKEOVER","#22ff88","MONDAY NIGHT NWC"),
 ("lucha","LUCHA","Lucha Eternal","LUCHA ETERNAL","#e67e22 / #ffd24a","TBD — no weekly show name in canon"),
 ("rising","RISING","Rising Sun Circuit","KING'S ROAD","#ff3b3b","TBD — no weekly show name in canon"),
 ("maple","MAPLE","Maple Chain","THE DUNGEON","#16a085","TBD — no weekly show name in canon"),
 ("irondojo","IRONDOJO","Iron Dojo","SHOOT-STYLE","#8895a5","MONDAY NIGHT IRON"),
 ("sandlot","SANDLOT","Sandlot","BACKYARD WARFARE","#b8862f","TBD — no weekly show name in canon"),
 ("octagon","OCTAGON","Octagon League","NO ESCAPE","#11cfff","TBD — no weekly show name in canon"),
 ("legacy","LEGACY","Legacy Territories","TERRITORY DAYS","#b8912f","TBD — no weekly show name in canon"),
 ("netfed","NETFED","NetFed","GONE VIRAL","#2980f0","TBD — no weekly show name in canon"),
 ("proving","PROVING","The Proving Ground","PROVE IT","#7f8c8d","TBD — no weekly show name in canon"),
 ("stickup","STICKUP","Stick-Up Cult","THE CONGREGATION","#ff2222","WEDNESDAY NIGHT SLAUGHTERHOUSE"),
 ("hollywood","HOLLYWOOD","Hollywood","BOX OFFICE","#d4af37","WEDNESDAY NIGHT VOGUE"),
 ("shinobi","SHINOBI","Shinobi 99","LEVEL 99","#39ff14","SATURDAY NIGHT LEVEL 99"),
]
def fsize(p):
    im = Image.open(p); return f"{im.size[0]}x{im.size[1]}"
L=[]
L.append("# Bannon show images — logos, wordmarks, show images (Lane 3)\n")
L.append("**Date:** 2026-11-22 · **Status: COMPLETE for this lane's scope — 72/72 images** (3 per entity: 7 weekly shows + 17 canon brands).")
L.append("**Location:** `~/workspace/bannon-universe-gm-rosters-shows/images/` — `brands/` (51) + `shows/` (21).")
L.append("**Sources:** palettes/taglines/slogans from `~/workspace/bannon-branded-rings-rebrand.md` §2.1–2.2;")
L.append("ratios from `~/workspace/bannon-branding-measurements.md` §4. **No WWE/AAA/IMPACT/TNA branding anywhere;")
L.append("no WWE files touched, deleted or overwritten — these are all new Bannon files, Bannon-first ordering")
L.append("(BANNON brand first, then the other 16 brands; shows in weekday order).**")
L.append("**Method:** deterministic PIL vector-style text art (DejaVu Sans Bold), not AI generation — exact pixel")
L.append("sizes by construction, no rate-limit risk. No AI wrestler faces, no renders — logo/wordmark/banner art")
L.append("only, text-in-image. Builder: `../build_show_images.py` (re-runnable); QA: `../verify2.py`, contact sheets below.\n")
L.append("## Ratios used — and where 2K uses each\n")
L.append("| File type | Canvas (px) | Aspect | Where 2K / Bannon uses it |")
L.append("|---|---|---|---|")
L.append("| show/brand logo (`*-logo-512x512.png`) | 512×512 | 1:1 | Registry logo slot 200xx (logo-primary); menu tile / Create-An-Image logo; composited at mat centre; turnbuckle pads (Bannon-defined 512×512). Logo PNGs here have transparent corners with a dark disc backing. |")
L.append("| wordmark (`*-wordmark-2048x512.png`) | 2048×512 | 4:1 | Bannon-defined horizontal lockup strip, apron family — the apron canvas is 1024×256 (4:1, ruled §3 C1); the wordmark is the 2×-scale lockup for apron/header/announce-table strips. |")
L.append("| show image (`*-show-image-1024x512.png`) | 1024×512 | 2:1 | Titantron / mini-tron / stage wall / stage panel canvas (`CANVAS_SIZES` titantron 1024×512) and arena banner (Bannon-defined 1024×512). |")
L.append("\n**Correction to the task brief's example:** the wordmark (2048×512, 4:1) is *not* the titantron size —")
L.append("the titantron canvas is 1024×512 (2:1) per the measurements file §3 C2. The wordmark is the 4:1")
L.append("lockup; the show image is the titantron/banner art. Other measured ratios NOT used in this lane (they")
L.append("belong to other surfaces, covered by the 20-surface packs in `~/workspace/bannon-branding/`): apron")
L.append("1024×256 (4:1), mat 1024×1024 (1:1), barricade 1024×768 (4:3), posters 1024×1536 (2:3), crowd signs")
L.append("1024×1280 (4:5), ribbon 1024×128 (8:1).\n")
L.append("## The 7 weekly shows (21 images)\n")
L.append("| Show | Day | Brand | Arena | Colours | Slogan |")
L.append("|---|---|---|---|---|---|")
for slug,name,day,brand,col,slogan,arena in SHOWS:
    L.append(f"| {name} | {day} | {brand} | {arena} | {col} | \"{slogan}\" |")
L.append("\n### Show files\n")
L.append("| Show | Logo 512×512 | Wordmark 2048×512 | Show image 1024×512 |")
L.append("|---|---|---|---|")
for slug,name,day,brand,col,slogan,arena in SHOWS:
    L.append(f"| {name} | `shows/{slug}-logo-512x512.png` | `shows/{slug}-wordmark-2048x512.png` | `shows/{slug}-show-image-1024x512.png` |")
L.append("\nShow logos carry the day-night line on top, the brand code centre, and the brand tagline at the base;")
L.append("wordmarks and show images carry the full show name + the book slogan verbatim.\n")
L.append("## The 17 canon brands (51 images)\n")
L.append("| Brand | Full name | Tagline | Accent | Weekly show |")
L.append("|---|---|---|---|---|")
for slug,code,full,tag,acc,weekly in BRANDS:
    L.append(f"| {code} | {full} | {tag} | {acc} | {weekly} |")
L.append("\n### Brand files\n")
L.append("| Brand | Logo 512×512 | Wordmark 2048×512 | Show image 1024×512 |")
L.append("|---|---|---|---|")
for slug,code,full,tag,acc,weekly in BRANDS:
    L.append(f"| {code} | `brands/{slug}-logo-512x512.png` | `brands/{slug}-wordmark-2048x512.png` | `brands/{slug}-show-image-1024x512.png` |")
L.append("\nBrand wordmarks use the full brand name; show images are headed \"BANNON CANON BRAND\".")
L.append("LUCHA carries both canon colours (#e67e22 primary, #ffd24a secondary ring/stripe).\n")
L.append("## Verification (2026-11-22)\n")
L.append("- PIL check on all 72 files (`../verify2.py`): **72/72 PASS** — exact target size, correct mode")
L.append("  (logos RGBA transparent corners, wordmarks/show images RGB), non-blank (opaque fraction 0.88 logos /")
L.append("  1.00 others; luminance std 54–84), canon accent present in every file (≥5.6% of pixels within")
L.append("  tolerance of the canon accent), saturated-colour pixels present in every file.")
L.append("- Eye check on contact sheets (all 24 logos, all 24 wordmarks, all 24 show images read and inspected):")
L.append("  all names/taglines/slogans legible, including the longest — WEDNESDAY NIGHT SLAUGHTERHOUSE,")
L.append("  FRIDAY NIGHT JPCW's full slogan, SATURDAY NIGHT LEVEL 99. Two defects found and fixed in the")
L.append("  rebuild: (1) long monograms (HOLLYWOOD, IRON DOJO) sat high with an empty middle — main block is")
L.append("  now vertically centred; (2) the dark-navy JPCW show accent (#2c3e78) was illegible as small text —")
L.append("  small accent text is now lightened toward white (same hue) when the accent luminance is < 70;")
L.append("  bars/rings keep the exact canon hex.")
L.append("- Grey canon brands (IRONDOJO #8895a5, PROVING #7f8c8d, MONDAY NIGHT IRON): the background gradient")
L.append("  and logo inner ring use a saturation-boosted tint of the *same hue* so the art does not read as flat")
L.append("  grey; all bars, rings, frames and text accents stay the exact canon hex. No grey/untextured renders —")
L.append("  every image is dark gradient + white bold type + canon accent.")
L.append("- QA contact sheets (not deliverables, kept for the record): `contact-sheet-logos.png`,")
L.append("  `contact-sheet-wordmark.png` (name in file is `contact-sheet-wordmarks.png`), `contact-sheet-show-images.png`.\n")
L.append("## Still missing / TBD — not invented here\n")
L.append("- **10 brands with no weekly show name — show-name TBD:** AWE, LUCHA, RISING, MAPLE, SANDLOT,")
L.append("  OCTAGON, LEGACY, NETFED, PROVING, BANNON. For these, only the brand logo/wordmark/show image")
L.append("  exists (brand art, no weekly show). Do not invent a weekly name — the owner / books decide.")
L.append("  (NETFED / PROVING / SANDLOT weekly names were already flagged GAP in `bannon-gap5-rebrands.md`.)")
L.append("- **The 6 canon companies:** names + palettes still pending from the owner (per")
L.append("  `bannon-branded-rings-rebrand.md` §2.5) — no show/brand art made for them.")
L.append("- **Other surfaces for these shows/brands** (apron 1024×256, mat 1024×1024, floor/wall, barricade,")
L.append("  posters, crowd signs, turnbuckle pads, announce table) are NOT in this lane — they live in the")
L.append("  20-surface packs under `~/workspace/bannon-branding/` (137/340 files on disk there; NETFED /")
L.append("  PROVING / SANDLOT 20/20, STICKUP 1/20, the rest 4–8/20). Nothing in this lane duplicates or")
L.append("  overwrites that work.")
L.append("- **Registry slot IDs** (200xx logo / 201xx apron / 202xx titantron) are not assigned to these new")
L.append("  files — the files live in this lane's directory, not in `assets/images/shows/`. Wiring them into")
L.append("  `bannon_show_images.json` / `arena_reskin.ts` is follow-up work, not done here.")
L.append("- No faction-specific show art (factions map to their promotion's brand; see rebrand file §2.4).")
open(OUT,"w").write("\n".join(L))
print("wrote", OUT, len(L), "lines")
# sanity: every listed file exists at the stated size
missing=[]
for p in glob.glob(base+"/brands/*.png")+glob.glob(base+"/shows/*.png"):
    if "contact-sheet" in p: continue
    im=Image.open(p)
    exp={"logo-512x512":(512,512),"wordmark-2048x512":(2048,512),"show-image-1024x512":(1024,512)}
    k=next(k for k in exp if k in p)
    if im.size!=exp[k]: missing.append((p,im.size))
print("size mismatches:", missing)
print("total deliverable pngs:", len([p for p in glob.glob(base+'/**/*.png',recursive=True) if 'contact-sheet' not in p]))
