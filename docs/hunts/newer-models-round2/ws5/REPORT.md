# WS5 — Reference Image Packs (Round-2 Newer-Models Hunt)

**Date:** 2026-11-22 · **Location:** `~/workspace/newer-models-round2/references/`
**Manifest:** `references/manifest.json` (80 entries: wrestler, file, source URL, what it shows, dimensions, size, sha256 prefix)
**Total:** 80 images, 11 MB. All JPEG, max width 1400px, each ≤ ~380 KB. Every file on disk is in the manifest and vice versa. 11 images were visually verified by eye (see notes); the rest were selected from detailed search descriptions.

**Method:** web image search (34 queries, incl. Japanese-language queries) → curated picks → downloaded with curl (UA + referer) → validated + normalized with PIL → duplicates removed by content hash. Action figures, trading-card *product shots*, illustrations, and fan art were rejected as picks — but a few trading-card/DVD-cover *photos* were kept for young Nakamura because clean press photos of his 2002–2005 look barely exist online; they are flagged as card/cover photos in the manifest.

## Coverage by priority

### 1. Shinsuke Nakamura (young, KoC2 era) — 7 images
Covered: short spiky hair + face (best shot: `06-bbm-article.jpg`, verified close-up); black trunks + black knee pads + black boots w/ red accents (2002 BBM card photo, `02-`); in-ring armbar action (`03-`, verified); light-blue tights + boots variant (`07-`, card photo); KoC2 character-select 3D model (`01-`, black trunks, stats 188cm/104kg); 2005 card mid-scream (`04-`); 10th Anniversary DVD-BOX cover portrait (`05-`).
**GAP — orange boots + silver pants NOT FOUND.** Three targeted searches (English + Japanese) found no photo of this specific look. Everything found shows black trunks/boots or the light-blue variant. The build lane will need Mars's confirmation of the source for that colorway, or to work from the KoC2 GLB textures themselves.

### 2. Big Van Vader (2004 / NJPW gear) — 6 images
Covered: black leather mask w/ red V + white fur-trimmed robe (`01-`); full monster mask w/ ram horns, respirator mouthpiece, spiked shoulder armor, smoke entrance (`02-`); red/black "VADER TIME" singlet (`03-`, WM13 era); FULL BODY studio, black singlet w/ red lightning bolts, horned mask, green knee pads (`04-`); red-mask studio portrait (`05-`); NJPW match action vs Inoki (`06-`).
**Note:** no photo could be dated specifically to 2004; the set covers his NJPW-era gear family (mask variants, singlet, armor, robe) which is what the 2004 build needs. The 2K26 stock model (337) is the base; these refs define the mask/armor/robe details.

### 3. Black Tiger (red scorpion tights) — 7 images
Covered: official NJPW Black Tiger IV studio portrait, white background (`01-`); Eddie Guerrero-era full body, black mask w/ white/silver design, blond hair (`03-`, **source file has horizontal glitch banding — mask design still legible, use for mask only**); two mask close-ups on mannequin/stand (`05-`, `06-`); NJPW in-ring back view showing the mask's white spine-stripe back design + black/gold boots (`08-`, verified); CMLL Black Tiger vs Tiger Mask match, gold mask + silver singlet (`07-`, verify identity against canon); spotlight shot w/ dark cape + silver belts (`09-`).
**GAP — red scorpion tights NOT FOUND.** A dedicated search for the red scorpion tights outfit returned only fashion hosiery. No photo of Black Tiger in red scorpion tights exists in the sources searched. The build lane has the mask (excellent detail) and the black-trunks base, but the red scorpion tights themselves have no visual reference — needs Mars's direction or a build from description.
**Also:** two search results mislabeled as Black Tiger were caught by eye-checking and moved: one was Liger (→ `jushin-thunder-liger/09-`), one was Tiger Mask in red velvet pants (→ `tiger-mask/09-`).

### 4. Great Muta + Keiji Muto (unpainted) — 8 + 5 images
**Muta (8):** green-mist era in-ring (`01-`); elaborate reptilian/dragon headpiece + kimono entrance look (`02-`, verified — spectacular detail); green paint action w/ wooden object (`03-`); RED face paint WCW photoshoot, black robe w/ gold embroidery (`04-`); BLACK-AND-WHITE paint studio (`05-`); paint + kimono promo (`06-`); BLACK/SILVER paint, white background (`07-`); 2025 kabuki close-up w/ headdress (`08-`).
**Muto unpainted (5):** side-by-side Muta/Muto official NOAH studio portrait (`01-`, verified — best single ref for both personas); 2009 white fur-trimmed coat + colorful patterned pants (`02-`, Wikimedia); 2023 retirement white fringed/feathered coat, bald w/ gray goatee (`03-`, `04-`); official Muto Office white robe + colorful trunks (`05-`).
**Missing:** no distinct "different tights" set for old-man Muto beyond the colorful patterned trunks/pants shown; no blue-paint Muta variant found (search returned black/silver instead — close enough that it is included as `07-`).

### 5. Jushin Thunder Liger (+ Kishin) — 9 images
Covered: RED costume in-ring WK14 (`01-`), victory pose (`02-`), full-body studio white bg (`03-`), studio w/ long black hair (`04-`), signed promo (`08-`); red/white/silver horned-mask + leopard vest + cape on turnbuckle (`09-`, verified — was mislabeled Black Tiger); **KISHIN (3):** full body paint white/black/red in ring (`05-`, 640×360 screenshot), video still (`06-`, 480×360, paint layout only), in-ring match (`07-`).
**Gaps:** no clean blue/white Liger costume found (searches returned red variants); the two best Kishin close-ups failed to download (404/520 from source sites) and the replacements are low-res — paint layout is visible but fine detail is limited. A distinct white-costume Liger shot is still missing.

### 6. Tiger Mask (all versions) — 9 images
Covered: **IV (3):** gold/black arms-out (`01-`), NJPW official promo (`02-`), entrance close-up (`03-`); **Original Sayama (3):** w/ belt on blue bg (`04-`), studio white bg (`05-`), studio blue bg (`06-`); **II Misawa (2):** 1990 Tokyo Dome vs Bret Hart (`07-`), arms-out behind ropes (`08-`); **Mexico/indy variant (1):** white/gold mask + red velvet pants w/ gold chevrons (`09-`, verified — was mislabeled Black Tiger).

### 7. 112 fallback builds — biggest names first — 24 images
| Wrestler | # | Looks covered |
|---|---|---|
| Antonio Inoki | 3 | Red trunks + belt (vintage), vintage in-ring medium shot, red robe over black trunks arms-raised |
| Bruiser Brody | 3 | Shirtless dark-bg portrait (long curly hair, beard), match close-up w/ chain + taped hand, vintage AJPW yelling w/ chain |
| Stan Hansen | 4 | Cowboy hat + bullrope/lariat promo, signed vintage mustard-bg promo, lasso promo, cowboy attire promo |
| Genichiro Tenryu | 3 | In-ring power pose (black tights), fighting stance, older seated face/hair ref |
| Hiroshi Hase | 3 | Colorful theatrical attire studio (white bg), blue-gradient studio, suplex match action |
| Akira Taue | 5 | Red trunks mid-action (verified, small), high-kick match, AJPW 1991 vs Kawada, red "PRO COLLECTION" entrance jacket, headshot face ref |
| Jun Akiyama | 3 | Green/black outfit pose, green tights + white side panels + white boots (verified), studio portrait w/ belt |

**Scope note:** only the 7 biggest names were covered (24 images). The remaining ~105 of the 112 have no reference packs yet — that is follow-up work for a later lane if the coordinator wants it; each additional name is ~2–3 searches + downloads.

### Bonus: King of Colosseum 2 screenshots — 5 images
`king-of-colosseum-2/`: 5 gameplay screenshots (vgtimes gallery + Launchbox), incl. Mutoh vs Kojima mid-air. Useful as in-game attire/era cross-checks alongside the real photos.

## Download failures (honest log)
- 6 first-round failures: 403s (ewrestlingnews, TV Tropes proxy, OWW), 404s (webisjericho Kishin close-up, Yahoo Tenryu image), 520 (socialsuplex Kishin). 5 of 6 were replaced with alternates; the TV Tropes Brody studio-chains shot failed twice (403 proxy, empty reply direct) — Brody still has 3 images.
- Full failure log: `ws5/failures.json`, `failures2.json`, `failures3.json`, `failures4.json`.
- Raw search results kept in `ws5/searches/` (34 JSON files); picks + scripts in `ws5/picks*.json`, `ws5/download*.py`.

## Gaps summary (for the coordinator)
1. **Nakamura orange boots + silver pants** — no photo found anywhere searched; black-trunks era is well covered instead.
2. **Black Tiger red scorpion tights** — no photo found; mask + black base well covered.
3. **Liger blue/white costume + high-res Kishin close-up** — not found / sources dead; red costume + low-res Kishin covered.
4. **~105 of the 112 fallback names** — not started; only the 7 biggest names done.
5. **No VPW2 screenshots** — KoC2 screenshots included; VPW2-specific shots were not targeted (no VPW2 query run).
