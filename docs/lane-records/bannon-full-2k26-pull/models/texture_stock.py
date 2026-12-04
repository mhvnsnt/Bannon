"""Wire the extracted 2K26 STOCK textures INTO the repo character GLBs.

Stock adaptation of the repo tools/mcd2glb/texture_glbs.py (wave-3g
version, proven on the JOEMASHUPS mods). Same core: embed Textures/*.dds
(one *_color per part) as glTF images/textures/materials, one material per
part, mapped by name; strip COLOR_0 (greyscale mask, not colour); DDS ->
JPEG q88 (opaque) or PNG (real alpha), max dimension 2048. Normal maps
(_nrm) are NOT wired yet (follow-up pass).

STOCK DIFFERENCES from the mod version:
  - Inputs: repo GLBs in repo-glb/<slug>/<attire>.glb (the FIXED-converter
    output — ZYX skeleton, unflipped UVs) + wrapped .dds textures in
    tex/bakedfile0X/Characters/<CHAR_DIR>/<attire>/Textures/ (raw CAK .tex
    data wrapped by wrap_tex.py). Index: head/index.json (repo index).
  - GLB paths use the FULL relative path (slug/attire.glb), not basename —
    basenames collide across slugs (default_attire.glb x many).
  - The mod-root fallback walks the CHARACTER dir (bakedfileXX/Characters/
    <CHAR_DIR>/), not the CAK dir — a missing texture must never silently
    pick ANOTHER character's texture.
  - HAIR_COLOR extended with all 57 stock slugs (real looks).
  - Characters only (no props; arena GLBs are lane (e) territory).

Usage: python3 texture_stock.py [--only slug] [--only slug/attire]
Writes textured GLBs to textured-glb/<slug>/<attire>.glb + a report to
texture-stock-report.json.
"""
import json, os, re, struct, sys

from PIL import Image

sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)),
                                "repo-tools"))

MODELS = os.path.dirname(os.path.abspath(__file__))
EXTRACTED = os.path.join(MODELS, "tex")          # wrapped .dds tree
CONVERTED = os.path.join(MODELS, "repo-glb")     # repo GLBs (texturing base)
OUTDIR = os.path.join(MODELS, "textured-glb")
INDEX_JSON = os.path.join(MODELS, "head", "index.json")
MAX_DIM = 2048
JPEG_Q = 88

# Hair has no colour texture (only flow/rai maps); the colour lives in the
# binary .jmtl material tint. Per-wrestler hair colours from their real look.
HAIR_COLOR = {
    "pac": (0.07, 0.05, 0.04), "test": (0.12, 0.09, 0.07),
    "randy_orton": (0.35, 0.27, 0.16), "edge": (0.50, 0.38, 0.22),
    "big_e": (0.05, 0.04, 0.035), "el_grande_americano": (0.05, 0.04, 0.035),
    "kelly_kelly": (0.82, 0.66, 0.38), "bron_breakker": (0.14, 0.10, 0.07),
    "torrie_wilson": (0.68, 0.52, 0.30), "nic_nemeth": (0.09, 0.07, 0.05),
    "roman_reigns": (0.05, 0.04, 0.035), "cm_punk": (0.12, 0.09, 0.07),
    "kendal_grey": (0.28, 0.19, 0.11), "austin_theory": (0.15, 0.11, 0.08),
    "logan_paul": (0.55, 0.42, 0.24), "john_cena": (0.38, 0.29, 0.17),
    "rusev": (0.25, 0.17, 0.10), "ishowspeed": (0.04, 0.03, 0.03),
    "finn_balor": (0.13, 0.10, 0.07),
    # Wave 2 (2026-11-21): Scott Hall (dark brown, nWo-era Razor look),
    # Boogeyman (bald — fallback only, no hair mesh expected),
    # Ricochet (black, PWG era).
    "scott_hall": (0.09, 0.07, 0.05), "boogeyman": (0.05, 0.04, 0.035),
    "ricochet": (0.05, 0.04, 0.035),
    # Wave 3a (2026-11-21): Kevin Nash (silver-grey, 2003), The Rock
    # (bald — fallback only), Chris Jericho (light brown, 2012),
    # Scott Steiner (blonde, Big Poppa Pump), Cactus Jack (dark brown),
    # Titus O'Neil (bald — fallback only), Sting (blonde surfer).
    "kevin_nash": (0.50, 0.50, 0.52), "the_rock": (0.05, 0.04, 0.035),
    "chris_jericho": (0.32, 0.24, 0.14),
    "scott_steiner": (0.72, 0.58, 0.32),
    "cactus_jack": (0.14, 0.10, 0.07), "titus_oneil": (0.04, 0.03, 0.03),
    "sting": (0.78, 0.62, 0.35),
    # Wave 3g (2026-11-21): Ric Flair (platinum blond, '87 Nature Boy —
    # same value as Sting's blond surfer). Titus O'Neil's bald fallback
    # is the wave-3a entry above (same value; goatee takes it too).
    "ric_flair": (0.78, 0.62, 0.35),
    # Wave 3c (2026-11-21, 2k-skinning lane): AJ/Miz/Anderson
    # colours — their GLBs shipped with these but the table never
    # had the entries (ric_flair keeps the wave-3g value above).
    "aj_styles": (0.12, 0.09, 0.07),
    "the_miz": (0.12, 0.09, 0.07), "karl_anderson": (0.09, 0.07, 0.05),
    # Wave 3b (2026-11-21): Chyna (blonde, Summerslam 2000), Penta (masked,
    # fallback only), Muta (black), Abyss (bald/masked, fallback only),
    # Khali (black hair + beard), Animal (dark mohawk), Matt Hardy (dark
    # brown, TNA '26), Shane (dark brown), Priest (black, long).
    "chyna": (0.60, 0.47, 0.28), "penta": (0.05, 0.04, 0.035),
    "muta": (0.05, 0.04, 0.035), "abyss": (0.05, 0.04, 0.035),
    "khali": (0.05, 0.04, 0.035), "animal": (0.08, 0.05, 0.04),
    "matt_hardy": (0.12, 0.09, 0.07), "shane": (0.15, 0.11, 0.08),
    "priest": (0.05, 0.04, 0.035),
    # Wave 3f (2026-11-21): Bret Hart (long dark brown), Goldberg (bald —
    # fallback only, no hair mesh expected), Shane McMahon (dark brown).
    "bret_hart": (0.09, 0.07, 0.05), "goldberg": (0.05, 0.04, 0.035),
    "shane_mcmahon": (0.10, 0.08, 0.06),
    # Wave 3h (2026-11-21): Locomotive / Matt Bloom in all forms —
    # bald with a black goatee (Albert '99/'00, Tensai '12, Kanetaru).
    "locomotive": (0.04, 0.03, 0.03),
    # Wave 3e (2026-11-21): Jeff Hardy RAW '02 (PURPLE hair, verified from
    # Preview1.png — long violet hair, dark roots; facial-hair mesh is
    # face-height, so combinations takes purple too), Lita June 2001
    # (bright red), Road Dogg DX '99 (medium brown), Stephanie McMahon
    # (dark brown, both 2002 + 2018), Triple H NOC 2008 (medium brown).
    "jeff_hardy": (0.38, 0.18, 0.55), "lita": (0.42, 0.09, 0.05),
    "road_dogg": (0.22, 0.14, 0.08),
    "stephanie_mcmahon": (0.14, 0.09, 0.06),
    "triple_h": (0.20, 0.13, 0.08),
    # Wave 3d (2026-11-21): Gorgon (Viscera/Big Daddy V — short black hair
    # + beard), Terry Funk (grey-blonde), Chris Benoit (dark brown/black,
    # both packs), Luke Gallows (black hair + beard), Farooq (black),
    # Bradshaw (dark brown + goatee).
    "gorgon": (0.05, 0.04, 0.035), "terry_funk": (0.45, 0.40, 0.32),
    "chris_benoit": (0.09, 0.07, 0.05), "chris_benoit_2006": (0.09, 0.07, 0.05),
    "luke_gallows": (0.05, 0.04, 0.035), "farooq": (0.05, 0.04, 0.035),
    "bradshaw": (0.12, 0.09, 0.07),
    # Batch A (2026-11-21/22): Vince McMahon '98 salt-and-pepper;
    # Captain Unity / D'Lo Brown bald + black goatee; X-Kid / Syxx
    # dark brown-black; Crux / Christian dark brown.
    "vince_m": (0.30, 0.27, 0.24), "captain_unity": (0.04, 0.03, 0.03),
    "x_kid": (0.09, 0.07, 0.05),
    "crux": (0.12, 0.09, 0.07),
    # Hunt-72 unblocked-5 (2026-11-21): The Vandal is Hollywood Hogan
    # '98 (white-blond hair + mustache); The Cubist is Vader RAW '12
    # (bald, dark mustache); Kid Glide is Adrian Neville NXT (dark hair).
    "the_vandal": (0.85, 0.80, 0.65), "the_cubist": (0.09, 0.07, 0.05),
    "kid_glide": (0.09, 0.07, 0.05),
    # STOCK 2K26 (lane (b), 2026-11-22) — all 57 stock slugs, from their
    # real looks. Referees default dark brown unless the person is
    # distinctive (Charles Robinson famously blonde; Chad Patton greying).
    "alexa_bliss_2019": (0.78, 0.66, 0.42),
    "bianca_belair_2019": (0.05, 0.05, 0.05),
    "booker_t_announcer": (0.05, 0.05, 0.05),
    "cody_rhodes": (0.62, 0.50, 0.32),
    "corey_graves": (0.15, 0.12, 0.10),
    "iyo_sky": (0.10, 0.08, 0.08),
    "jey_uso_2019": (0.05, 0.05, 0.05),
    "liv_morgan_2019": (0.80, 0.68, 0.45),
    "michael_cole": (0.45, 0.40, 0.35),
    "mike_rome": (0.12, 0.10, 0.09),
    "nia_jax_2019": (0.05, 0.05, 0.05),
    "rhea_ripley_2019": (0.75, 0.65, 0.45),
    "ring_bell_staff_2017": (0.12, 0.10, 0.09),
    "wade_barrett_announcer": (0.25, 0.18, 0.12),
    "referee_00_2019": (0.12, 0.10, 0.09),
    "referee_10_2019": (0.12, 0.10, 0.09),
    "referee_10_ecw_oldschool_2": (0.12, 0.10, 0.09),
    "referee_20_2019": (0.12, 0.10, 0.09),
    "referee_2_00": (0.12, 0.10, 0.09),
    "referee_2_10": (0.12, 0.10, 0.09),
    "referee_2_20": (0.12, 0.10, 0.09),
    "referee_2_30": (0.12, 0.10, 0.09),
    "referee_2_40": (0.12, 0.10, 0.09),
    "referee_2_50": (0.12, 0.10, 0.09),
    "referee_2_80_scratchlogo2": (0.12, 0.10, 0.09),
    "referee_2_90_blocklogo2": (0.12, 0.10, 0.09),
    "referee_30_2019": (0.12, 0.10, 0.09),
    "referee_40_2019": (0.12, 0.10, 0.09),
    "referee_50_2019": (0.12, 0.10, 0.09),
    "referee_60_2019": (0.12, 0.10, 0.09),
    "referee_70_2019": (0.12, 0.10, 0.09),
    "referee_80_2019": (0.12, 0.10, 0.09),
    "referee_90_2019": (0.12, 0.10, 0.09),
    "referee_adrian_butler": (0.06, 0.06, 0.06),
    "referee_aja_smith": (0.06, 0.06, 0.06),
    "referee_chad_patton": (0.40, 0.35, 0.28),
    "referee_charles_robinson": (0.60, 0.52, 0.35),
    "referee_chip_danning": (0.30, 0.25, 0.18),
    "referee_dallas_irvin": (0.06, 0.06, 0.06),
    "referee_dan_engler": (0.45, 0.40, 0.32),
    "referee_danilo_anfibio": (0.10, 0.08, 0.07),
    "referee_derek_sanders": (0.06, 0.06, 0.06),
    "referee_eddie_orengo": (0.08, 0.07, 0.06),
    "referee_f_10": (0.20, 0.15, 0.10),
    "referee_felix_fernandez": (0.08, 0.07, 0.06),
    "referee_gary_wilson": (0.12, 0.10, 0.09),
    "referee_jason_ayers": (0.25, 0.20, 0.14),
    "referee_jeremy_marcus": (0.12, 0.10, 0.09),
    "referee_jessika_carr": (0.15, 0.12, 0.10),
    "referee_joey_gonzales": (0.08, 0.07, 0.06),
    "referee_john_cone": (0.30, 0.24, 0.18),
    "referee_rod_zapata": (0.08, 0.07, 0.06),
    "referee_ryan_tran": (0.06, 0.06, 0.06),
    "referee_shawn_bennett": (0.12, 0.10, 0.09),
    "referee_victoria_dericco": (0.55, 0.45, 0.30),
}
# Per-(slug, attire) hair overrides — same wrestler, different era, different
# hair. Retro Orton (SES_HEAD 2K15 port, 2004-06) has short DARK brown hair;
# the slug-level randy_orton colour is Rated RKO's lighter brown.
HAIR_COLOR_ATTIRE = {
    # Batch A: 1980s announcer Vince still dark brown (pre-grey).
    ("vince_m", "1980s_announcer"): (0.12, 0.09, 0.07),
    ("randy_orton", "retro"): (0.09, 0.07, 0.05),
    ("randy_orton", "retro_tee"): (0.09, 0.07, 0.05),
    ("randy_orton", "retro_polo"): (0.09, 0.07, 0.05),
}
# Per-(slug, part) texture overrides, for meshes whose name does not match
# any texture and whose correct texture was proven by UV sampling + a look
# at the texture itself (not guessed):
#   ("priest", "tops") -> "vest": Priest '25 has two Tops meshes (strapsDown
#   + M_Tops, both sleeveless torso pieces) and no tops_color; vest_color is
#   the black studded vest (look-checked), jacket_color is the sleeved
#   "Terror Twins" entrance jacket — a different garment with no mesh here.
TEXTURE_OVERRIDE = {
    ("priest", "tops"): "vest",
    # Wave 3i (2026-11-21): M_SubHide_22214 / M_SubDisp_22215 are the
    # head+upper-torso substitute meshes shown under a hood/mask; no
    # subhide/subdisp texture exists in any mod. UV sampling PROVES
    # body_color is their texture: on Bray 2018, SubHide sampled on
    # body_color gives mean RGB (0.52,0.36,0.29) std (0.29,0.20,0.16) —
    # statistically identical to M_Body on body_color (0.54,0.37,0.30),
    # while head_color gives (0.36,0.24,0.18). Same 22214/22215
    # construct in the JOEMASHUPS 2K23 files (Bray 2018 pack, Fiend).
    ("bray_wyatt", "subhide_22214"): "body",
    ("bray_wyatt", "subdisp_22215"): "body",
    ("fiend", "subhide_22214"): "body",
}
# STOCK (lane (b), 2026-11-22): the 21 NAMED referees ship NO outfit
# textures of their own — their tops/bottoms/shoes come from the SHARED
# referee textures in Characters/_Shared/Textures/ (ref_m_*/ref_f_*,
# brand-specific shirts). Default attire = the current Raw 2025 shirt
# (ref_m/f_raw2025_tops). Socks have no shared texture — flat black
# (see FLAT_COLOR). Generated per slug (male/female split).
_NAMED_REF_F = {"referee_aja_smith", "referee_jessika_carr",
                "referee_victoria_dericco"}
_NAMED_REF_M = {"referee_adrian_butler", "referee_chad_patton",
                "referee_charles_robinson", "referee_chip_danning",
                "referee_dallas_irvin", "referee_dan_engler",
                "referee_danilo_anfibio", "referee_derek_sanders",
                "referee_eddie_orengo", "referee_felix_fernandez",
                "referee_gary_wilson", "referee_jason_ayers",
                "referee_jeremy_marcus", "referee_joey_gonzales",
                "referee_john_cone", "referee_rod_zapata",
                "referee_ryan_tran", "referee_shawn_bennett"}
for _slug in _NAMED_REF_M:
    TEXTURE_OVERRIDE[(_slug, "tops")] = "ref_m_raw2025_tops"
    TEXTURE_OVERRIDE[(_slug, "bottoms")] = "ref_m_bottoms"
    TEXTURE_OVERRIDE[(_slug, "shoes")] = "ref_m_shoes"
for _slug in _NAMED_REF_F:
    TEXTURE_OVERRIDE[(_slug, "tops")] = "ref_f_raw2025_tops"
    TEXTURE_OVERRIDE[(_slug, "bottoms")] = "ref_f_bottoms"
    TEXTURE_OVERRIDE[(_slug, "shoes")] = "ref_f_shoes"
# Parts that carry the wrestler's hair colour (verified by mesh bounds):
# joe = head-height hair piece (Orton Rated RKO, Test); object0 = Test's
# front-of-head hair/beard; h_acce = Test's back-of-head hair piece;
# mesh = Kelly Kelly's long hair tail down her back. Plus any part starting
# with "hair" (hair2, hair_alpha, hair_cs, hair_cs_nohat).
# combinations = the FACIAL-HAIR mesh (beard/mustache shell on the lower
# face, Y 1.65-1.84, verified by bounds on all 14 GLBs that have it).
# It used to get FLAT_COLOR grey (0.16,0.16,0.17), which renders as a LIGHT
# GREY beard — Mars's "wrong beard color" defect (Austin Theory's full grey
# beard, 2026-11-20). Facial hair matches the head hair colour, so it takes
# the wrestler's HAIR_COLOR like every other hair part.
# husky (wave 3i): M_Husky is Husky Harris's long dark shaggy hair + beard
# (flow/rai hair-shader maps), not a head shell — confirmed by eye.
HAIR_PARTS = {"joe", "object0", "h_acce", "mesh", "combinations", "husky"}
# Part name -> texture base name (before "_color"), where 2K's spelling
# differs between the mesh and the texture file.
TEXTURE_ALIASES = {"nail": "nails", "undwear": "underwear",
    # Wave 3a: SES_HEAD's Jericho meshes are l_wrists / r_wrists (plural)
    # but the textures are l_wrist_color / r_wrist_color (singular).
    "l_wrists": "l_wrist", "r_wrists": "r_wrist",
    # Wave 3d (2026-11-21): Bradshaw '99 ships ONLY r_elbowpad_color.dds
    # (right elbow pad) but the model has BOTH elbow-pad meshes — the pads
    # are a matched pair, so the left pad takes the right pad's texture
    # rather than DEFAULT_FLAT grey.
    "l_elbowpad": "r_elbowpad",
    # Wave 3d (2026-11-21): plural/singular mesh-vs-texture mismatches —
    # Gallows' kneepad meshes are M_L_Kneepads/M_R_Kneepads (plural) but the
    # textures are l_kneepad_color/r_kneepad_color (singular). Same class
    # as the wave-3a Jericho wrist fix above.
    "l_kneepads": "l_kneepad", "r_kneepads": "r_kneepad",
    # Wave 3c (2026-11-21): AJ Styles' jacket is split into three meshes
    # (M_Jacket / M_Jacket_noHood / M_HoodUp) that all use the ONE "jacket"
    # material in the .mtls — jacket_color.DDS covers all three.
    "jacket_nohood": "jacket", "hoodup": "jacket",
    # Karl Anderson 2K23 .mdl: the eyeball mesh is "eye_r" (not M_EYE);
    # its texture is eye_color.DDS. eye_overlay is the cornea shell over
    # the front of the eyeball (same UVs) — it takes the same texture, or
    # its opaque grey hides the iris entirely.
    "eye_r": "eye", "eye_overlay": "eye",
    # "bottoms" -> "tights": Muta '05's bottoms mesh IS the tights (spans the
    # full legs, 84% coverage on tights_color vs 42% on underwear_color) and the
    # mod ships no bottoms_color at all. The alias is only consulted when
    # bottoms_color is missing, so mods with their own bottoms texture are
    # unaffected.
    "bottoms": "tights",
    # Wave 3i (2026-11-21): Finn Demon '20's M_L/R_Wrist_CS
    # are the same wrist cuffs as M_L/R_Wrist (the mod ships
    # l/r_wrist_color, already used by the plain meshes);
    # Harper bladez's M_L/R_Wrists (plural) are the same
    # wrist tape as l/r_wrist_color.
    "l_wrist_cs": "l_wrist", "r_wrist_cs": "r_wrist",
    # Wave 3h (2026-11-21): Tensai '12 has no shoes texture — the boots
    # (Object1, feet+shins with toe, verified by bounds) live in the
    # outfit atlas; attire_color is the only unused colour texture.
    "object1": "attire",
    # Hunt-72 unblocked-5: the pudabrown Hogan mod ships NO eye_color.dds
    # (only eye_l_color.dds) — the M_EYE mesh would otherwise fall through
    # to the substring match on eyelash_color (lashes on the eyeballs).
    # Alias is only tried after the direct eye_color match fails, so mods
    # that ship eye_color are unaffected.
    "eye": "eye_l",
    # STOCK (lane (b), 2026-11-22):
    # "body" -> "npc": the 14 generic referees + ring bell staff ship NO
    # body_color — their whole outfit is the npc_color atlas (proven by
    # the 1:1 elimination pairing body+npc_color on 6 refs, and by the
    # npc_color decode: striped shirt + WWE logo). Only fires when
    # body_color is missing, so wrestlers are unaffected.
    "body": "npc",
    # "l_kneepad_chain" -> "l_kneepad1": Punk's kneepad-chain mesh takes
    # the second kneepad texture (proven by the 1:1 elimination on his
    # bf01 bad_blood attire).
    "l_kneepad_chain": "l_kneepad1",
    # "jacketnohood"/"hooddown" -> "jacket": Iyo's jacket meshes use the
    # one jacket material (same class as the wave-3c AJ Styles fix, but
    # her mesh names have no underscore: M_Jacketnohood / M_Hooddown).
    "jacketnohood": "jacket", "hooddown": "jacket",
    # "ula_fala" -> "ula": Jey Uso's + Roman Reigns' Samoan seed necklace
    # takes the SHARED ula_color texture (Characters/_Shared/Textures/).
    # Beats the FLAT_COLOR dark red (kept as fallback when _Shared is
    # absent — the alias only fires when ula_color is in tex_files).
    "ula_fala": "ula"}
FLAT_COLOR = {
    "teeth": (0.95, 0.95, 0.92), "tongue": (0.45, 0.15, 0.18),
    "mouthbag": (0.25, 0.08, 0.10),
    "eye": (0.95, 0.95, 0.95), "eyelash": (0.05, 0.04, 0.04),
    # eyeshadow: the M_transB_eyeshadow mesh has no source texture in some
    # mods (Ricochet PWG ships eyelash_color only) — dark makeup, not
    # unresolved. Was DEFAULT_FLAT grey, which the gate rightly fails.
    "eyeshadow": (0.10, 0.08, 0.08),
    # ula_fala: The Rock's Samoan seed necklace (CryiNinja 2K25) ships no
    # texture. The mod's own preview shows red-dominant seeds — dark red
    # flat, not unresolved grey.
    "ula_fala": (0.45, 0.08, 0.08),
    # s_belt: Ric Flair's Clash '95 robe tie — a real mesh (69 verts, the
    # vertical tie strip down the robe front) with NO texture in the source
    # (no belt material in the .mtls, no belt_color.DDS). The robe is black
    # (jacket_color dominant color) and the tie reads black in the render,
    # so the belt takes the robe's near-black, not DEFAULT_FLAT grey.
    "s_belt": (0.08, 0.08, 0.08),
    # Wave 3h (2026-11-21): Tensai '12 ships NO kneepad / wrist / pierce /
    # underwear textures, and the Albert '99 + Kanetaru mods ship no wrist
    # texture. Flat colours from the real looks (all verified by bounds):
    # black kneepads + black wrist tape; silver lip ring + chest chain
    # (M_N_Pierce is a thin band on the chest front, not a nose ring);
    # dark underwear (hidden under the attire). Texture wins where one
    # exists (the Alberts' kneepads stay textured).
    "l_wrist": (0.05, 0.05, 0.05), "r_wrist": (0.05, 0.05, 0.05),
    "l_kneepad": (0.05, 0.05, 0.05), "r_kneepad": (0.05, 0.05, 0.05),
    "mouth_pierce": (0.65, 0.65, 0.67), "n_pierce": (0.65, 0.65, 0.67),
    "underwear": (0.08, 0.08, 0.08),
    # STOCK (lane (b), 2026-11-22):
    # "u_acce": the generic referees' shoulder-spanning accessory (91
    # verts, Y 1.45-1.60, X +/-0.43 — the black shirt collar). No texture
    # exists for it (u_acce.jmtl references no texture file; its UVs are
    # a leftover patch). Flat near-black, not unresolved grey.
    "u_acce": (0.05, 0.05, 0.05),
    # "socks": the named referees ship NO socks texture (no ref_*_socks
    # in _Shared, no socks_color in their dirs). Referees wear black
    # socks — flat near-black, not unresolved grey.
    "socks": (0.05, 0.05, 0.05),
}
# Per-(slug, attire) flat colours for textureless parts whose colour varies
# by attire. Same shape as HAIR_COLOR_ATTIRE; checked before FLAT_COLOR.
# Wave 3a: Sting's M_U_Acce is the jacket fringe (verified by mesh bounds:
# y 1.15-1.53, x +/-0.69, behind the body). No u_acce texture exists in any
# of the 7 RARs and the .mtls has no u_acce material; the fringe UVs sample
# a mixed strip of the jacket texture (mostly dark + flecks), so a texture
# mapping is wrong. Each attire's fringe matches its jacket accent — colours
# sampled from the mod's own reference screenshots + jacket textures:
# havoc89 bright green (Thunderdome.png shows green fringe), havoc93 same
# green (green-accent jacket + neon green tights), iquit purple (jacket
# texture mean), njpw_rude white/silver (white jacket, light fringe in
# VsRickRudeNJPW.png), cotc_xv gold (jacket trim, sampled), poster
# teal-green (jacket base, sampled), vs_rich91 pink (jacket trim, sampled).
FLAT_COLOR_ATTIRE = {
    ("sting", "havoc89"): {"u_acce": (0.49, 0.74, 0.23)},
    ("sting", "havoc93"): {"u_acce": (0.49, 0.74, 0.23)},
    ("sting", "iquit"): {"u_acce": (0.54, 0.29, 0.51)},
    ("sting", "njpw_rude"): {"u_acce": (0.85, 0.85, 0.85)},
    ("sting", "cotc_xv"): {"u_acce": (0.56, 0.52, 0.38)},
    ("sting", "poster"): {"u_acce": (0.29, 0.40, 0.36)},
    ("sting", "vs_rich91"): {"u_acce": (0.70, 0.36, 0.58)},
}
# NOTE: "combinations" was here at (0.16, 0.16, 0.17) grey — WRONG, it is
# the facial-hair mesh. Moved to HAIR_PARTS 2026-11-20 (see above).
DEFAULT_FLAT = (0.5, 0.5, 0.5)

# ---------------------------------------------------------------- DDS -> img
_tex_cache = {}  # abspath -> (bytes, mime, has_alpha)


def convert_texture(path):
    if path in _tex_cache:
        return _tex_cache[path]
    # BC7 fallback: Pillow only handles DXT1/3/5; 2K26 mods ship BC7.
    # dds_load tries Pillow first, then FFmpeg (verified correct).
    from dds_load import load_dds_image
    im = load_dds_image(path)
    if max(im.size) > MAX_DIM:
        im = im.resize((max(1, im.width * MAX_DIM // max(im.size)),
                        max(1, im.height * MAX_DIM // max(im.size))),
                       Image.LANCZOS)
    has_alpha = False
    if im.mode in ("RGBA", "LA") or (im.mode == "P" and "transparency" in im.info):
        a = im.convert("RGBA").split()[3]
        mn, mx = a.getextrema()
        has_alpha = mn < 250
    import io
    buf = io.BytesIO()
    if has_alpha:
        im.convert("RGBA").save(buf, "PNG", optimize=True)
        mime = "image/png"
    else:
        im.convert("RGB").save(buf, "JPEG", quality=JPEG_Q, optimize=True)
        mime = "image/jpeg"
    out = (buf.getvalue(), mime, has_alpha)
    _tex_cache[path] = out
    return out


# ---------------------------------------------------------------- GLB io
def read_glb(path):
    data = open(path, "rb").read()
    magic, version, total = struct.unpack("<III", data[:12])
    assert magic == 0x46546C67 and version == 2, path
    jlen, jtype = struct.unpack("<II", data[12:20])
    js = json.loads(data[20:20 + jlen])
    off = 20 + jlen
    bin_data = b""
    if off < len(data):
        blen, btype = struct.unpack("<II", data[off:off + 8])
        bin_data = data[off + 8:off + 8 + blen]
    return js, bin_data


def write_glb(path, js, bin_data):
    j = json.dumps(js, separators=(",", ":")).encode()
    j += b" " * (-len(j) % 4)
    b = bin_data + b"\x00" * (-len(bin_data) % 4)
    total = 12 + 8 + len(j) + 8 + len(b)
    with open(path, "wb") as f:
        f.write(struct.pack("<III", 0x46546C67, 2, total))
        f.write(struct.pack("<II", len(j), 0x4E4F534A))
        f.write(j)
        f.write(struct.pack("<II", len(b), 0x004E4942))
        f.write(b)


# ---------------------------------------------------------------- mapping
def norm_mesh(name):
    n = name.lower()
    if n.startswith("m_"):
        n = n[2:]
    if n.startswith("transb_"):
        n = n[7:]
    if n.endswith("_strapsdown"):
        n = n[: -len("_strapsdown")]
    # Wave 3e (2026-11-21): 2K25 chunk names carry a ":skinned" qualifier
    # (Stephanie 2002's meshes are literally "nails:skinned" /
    # "outfit:skinned") — strip any ":xxx" suffix so the part matches its
    # texture (nails_color / outfit_color). Without this the whole outfit
    # rendered flat grey.
    if ":" in n:
        n = n.split(":", 1)[0]
    return n


def find_color_texture(part, tex_files):
    """tex_files: {lowercase_name_without_ext: abspath}. Returns abspath or None.
    Tries, in order: direct match, trailing-digit strip (l_a_acce8 ->
    l_a_acce), alias table, caruncle -> head, substring (towel ->
    cena_towel_color)."""
    if part + "_color" in tex_files:
        return tex_files[part + "_color"]
    stripped = re.sub(r"\d+$", "", part)
    if stripped != part and stripped + "_color" in tex_files:
        return tex_files[stripped + "_color"]
    alias = TEXTURE_ALIASES.get(part)
    if alias and alias + "_color" in tex_files:
        return tex_files[alias + "_color"]
    if part.endswith("_caruncle") and "head_color" in tex_files:
        return tex_files["head_color"]
    # Wave 3e (2026-11-21): Jeff Hardy's head texture is head2_color (no
    # head_color in his Textures/) — the caruncle fell through to grey.
    if part.endswith("_caruncle") and "head2_color" in tex_files:
        return tex_files["head2_color"]
    for name, path in tex_files.items():
        if name.endswith("_color") and part in name:
            return path
    return None


def collect_textures(mcd_files):
    """mcd_files: list of .mcd paths relative to EXTRACTED. Returns
    (own, all): own = {lower_name_noext: abspath} for every .dds in each
    .mcd's own Textures/ dir; all = own plus every other Textures/ dir under
    the same mod root (fallback — e.g. Cena's SNME attire needs
    cena_towel_color from the towel prop's dir). Among the .mcd dirs the
    LAST file wins (later files are more specific: base -> default attire
    -> outfit — matches the converter's last-wins mesh override, so an
    outfit's own outfit_color beats the default attire's). The mod-root
    fallback never shadows a .mcd dir (first-wins there)."""
    own, all_tex = {}, {}

    def scan(d, target, last_wins=False):
        if not os.path.isdir(d):
            return
        for fn in os.listdir(d):
            if fn.lower().endswith(".dds"):
                # Wave 3e (2026-11-21): WM16 files ship "h_other_color..DDS"
                # (double dot) — rsplit leaves a trailing dot on the key
                # ("h_other_color.") and the direct match never fires.
                k = fn.rsplit(".", 1)[0].lower().rstrip(".")
                if last_wins:
                    target[k] = os.path.join(d, fn)
                else:
                    target.setdefault(k, os.path.join(d, fn))

    for rel in mcd_files:
        d = os.path.join(EXTRACTED, os.path.dirname(rel), "Textures")
        scan(d, own, last_wins=True)
        scan(d, all_tex, last_wins=True)
    # STOCK: fallback root = the CHARACTER dir (bakedfileXX/Characters/
    # <CHAR_DIR>/), NOT the CAK dir — a missing texture must never silently
    # pick ANOTHER character's texture. Same character's other attires are
    # fair fallback (e.g. Punk's Raw_2026 attire reusing his BaseModel
    # eye_color).
    parts = mcd_files[0].split("/")
    root = os.path.join(EXTRACTED, *parts[:3])
    for dirpath, _dirs, _files in os.walk(root):
        if os.path.basename(dirpath) == "Textures":
            scan(dirpath, all_tex)
    # STOCK: the .mcd's CAK does NOT determine the texture's CAK — most
    # textures live in bf01 even for bf03 .mcds (e.g. Cody's bf03 attires
    # have 0 .dds in bf03; all 28 are in bf01). Fall back to the SAME
    # character dir under the OTHER bakedfileXX dirs. First-wins, never
    # shadows the .mcd's own textures or the same-CAK fallback.
    char_dir = parts[2]
    for cak in sorted(os.listdir(EXTRACTED)):
        other = os.path.join(EXTRACTED, cak, "Characters", char_dir)
        if other == root or not os.path.isdir(other):
            continue
        for dirpath, _dirs, _files in os.walk(other):
            if os.path.basename(dirpath) == "Textures":
                scan(dirpath, all_tex)
    # STOCK: the SHARED referee textures (Characters/_Shared/Textures/:
    # ref_m_*/ref_f_* outfit pieces + ula_color) are shared by design —
    # every character may use them as a LAST resort (first-wins, never
    # shadows anything above). The named referees' tops/bottoms/shoes
    # resolve here via TEXTURE_OVERRIDE; ula_fala via alias.
    for cak in sorted(os.listdir(EXTRACTED)):
        shared = os.path.join(EXTRACTED, cak, "Characters", "_Shared",
                              "Textures")
        if os.path.isdir(shared):
            scan(shared, all_tex)
    return own, all_tex


# ---------------------------------------------------------------- main
def texture_glb(slug, glb_rel, mcd_files, log):
    # STOCK: full relative path (slug/attire.glb) — basenames collide
    # across slugs (default_attire.glb x many).
    rel = glb_rel.replace("assets/models/2k26/", "")
    src = os.path.join(CONVERTED, rel)
    dst = os.path.join(OUTDIR, rel)
    os.makedirs(os.path.dirname(dst), exist_ok=True)
    js, bin_data = read_glb(src)
    own_tex, tex_files = collect_textures(mcd_files)
    log["textures_available"] = sorted(tex_files)

    new_bin = bytearray(bin_data)
    buffer_views = js.setdefault("bufferViews", [])
    images = js.setdefault("images", [])
    textures = js.setdefault("textures", [])
    samplers = js.setdefault("samplers", [])
    if not samplers:
        samplers.append({"magFilter": 9729, "minFilter": 9987,
                         "wrapS": 10497, "wrapT": 10497})

    mat_cache = {}   # key -> material index
    materials = []
    img_cache = {}   # texture abspath -> texture index

    def texture_index(abspath, part):
        if abspath in img_cache:
            return img_cache[abspath]
        data, mime, has_alpha = convert_texture(abspath)
        pad = (-len(new_bin)) % 4
        new_bin.extend(b"\x00" * pad)
        offset = len(new_bin)
        new_bin.extend(data)
        bv = len(buffer_views)
        buffer_views.append({"buffer": 0, "byteOffset": offset,
                             "byteLength": len(data)})
        img = len(images)
        images.append({"bufferView": bv, "mimeType": mime,
                       "name": part + "_color"})
        tex = len(textures)
        textures.append({"sampler": 0, "source": img})
        img_cache[abspath] = tex
        return tex

    def material_for_key(key):
        """key: ('tex', abspath, part) or ('flat', color, part)."""
        if key in mat_cache:
            return mat_cache[key]
        if key[0] == "tex":
            _, tex_path, part = key
            tex = texture_index(tex_path, part)
            mat = {"name": "jm_" + part,
                   "pbrMetallicRoughness": {
                       "baseColorFactor": [1, 1, 1, 1],
                       "baseColorTexture": {"index": tex},
                       "metallicFactor": 0.0, "roughnessFactor": 0.8}}
            if convert_texture(tex_path)[2]:
                mat["alphaMode"] = "MASK"
                mat["alphaCutoff"] = 0.5
            materials.append(mat)
            log.setdefault("textured", []).append(
                (part, os.path.basename(tex_path)))
        else:
            _, color, part = key
            materials.append({"name": "jm_" + part + "_flat",
                              "pbrMetallicRoughness": {
                                  "baseColorFactor": [color[0], color[1],
                                                      color[2], 1],
                                  "metallicFactor": 0.0,
                                  "roughnessFactor": 0.8}})
            log.setdefault("flat", []).append((part, list(color)))
        mat_cache[key] = len(materials) - 1
        return mat_cache[key]

    # Phase 1: resolve every mesh to a texture or a flat colour.
    resolved = {}   # mesh name -> key
    used_tex = set()
    unresolved = []  # (mesh name, part)
    for mesh in js.get("meshes", []):
        part = norm_mesh(mesh["name"])
        tex_path = None
        # Per-model override first (proven texture for a name-mismatched mesh)
        ov = TEXTURE_OVERRIDE.get((slug, part))
        if ov and ov + "_color" in tex_files:
            tex_path = tex_files[ov + "_color"]
        if tex_path is None:
            tex_path = find_color_texture(part, tex_files)
        if tex_path is not None:
            resolved[mesh["name"]] = ("tex", tex_path, part)
            used_tex.add(tex_path)
        elif part.startswith("hair") or part.startswith("combinations") \
                or part in HAIR_PARTS:
            resolved[mesh["name"]] = (
                "flat", HAIR_COLOR_ATTIRE.get((slug, log.get("attire")),
                        HAIR_COLOR.get(slug, (0.08, 0.06, 0.05))), part)
        elif part in FLAT_COLOR_ATTIRE.get((slug, log.get("attire")), {}):
            resolved[mesh["name"]] = (
                "flat",
                FLAT_COLOR_ATTIRE[(slug, log.get("attire"))][part], part)
        elif part in FLAT_COLOR:
            resolved[mesh["name"]] = ("flat", FLAT_COLOR[part], part)
        else:
            unresolved.append((mesh["name"], part))
    # Phase 2: 1:1 elimination — exactly one unresolved mesh and exactly one
    # unused colour texture left means they belong together (e.g. Kendal
    # Grey's l_a_acce mesh + nails_color; the Cena towel prop's 6385 mesh +
    # cena_towel_color). Prefer the .mcd's OWN textures, so a mod-root
    # fallback texture never blocks the pairing.
    unused_own = [p for n, p in own_tex.items()
                  if n.endswith("_color") and p not in used_tex]
    unused = [p for n, p in tex_files.items()
              if n.endswith("_color") and p not in used_tex]
    candidates = unused_own if len(unused_own) == 1 else unused
    if len(unresolved) == 1 and len(candidates) == 1:
        mesh_name, part = unresolved[0]
        resolved[mesh_name] = ("tex", candidates[0], part)
        used_tex.add(candidates[0])
        log.setdefault("eliminated", []).append(
            (part, os.path.basename(candidates[0])))
        unresolved = []
    for mesh_name, part in unresolved:
        resolved[mesh_name] = ("flat", DEFAULT_FLAT, part)
        log.setdefault("unresolved_grey", []).append(part)

    stripped = 0
    for mesh in js.get("meshes", []):
        mi = material_for_key(resolved[mesh["name"]])
        for prim in mesh["primitives"]:
            prim["material"] = mi
            if "COLOR_0" in prim["attributes"]:
                del prim["attributes"]["COLOR_0"]
                stripped += 1
    log["color0_stripped"] = stripped
    log["materials"] = len(materials)
    js["materials"] = materials
    js["buffers"][0]["byteLength"] = len(new_bin)
    write_glb(dst, js, bytes(new_bin))
    log["out_bytes"] = os.path.getsize(dst)
    log["in_bytes"] = os.path.getsize(src)
    return dst


def main():
    only = sys.argv[1] if len(sys.argv) > 1 else None
    os.makedirs(OUTDIR, exist_ok=True)
    idx = json.load(open(INDEX_JSON))
    report = {"glbs": {}, "warnings": []}
    jobs = []
    for slug, ch in sorted(idx["characters"].items()):
        for att, a in sorted(ch["attires"].items()):
            if only and only not in (slug, f"{slug}/{att}"):
                continue
            jobs.append((slug, att, a["glb"], a["files"]))
    for slug, att, glb_rel, files in jobs:
        log = {"slug": slug, "attire": att}
        try:
            texture_glb(slug, glb_rel, files, log)
            print(f"OK {slug}/{att}: {log['materials']} materials, "
                  f"{len(log.get('textured', []))} textured, "
                  f"{len(log.get('flat', []))} flat, "
                  f"{len(log.get('unresolved_grey', []))} grey, "
                  f"{log['in_bytes']//1024}K -> {log['out_bytes']//1024}K")
        except Exception as e:
            print(f"FAIL {slug}/{att}: {e}")
            log["error"] = str(e)
        report["glbs"][f"{slug}/{att}"] = log
    json.dump(report, open(os.path.join(MODELS, "texture-stock-report.json"),
                           "w"), indent=1)
    print("report ->", os.path.join(MODELS, "texture-stock-report.json"))


if __name__ == "__main__":
    main()
