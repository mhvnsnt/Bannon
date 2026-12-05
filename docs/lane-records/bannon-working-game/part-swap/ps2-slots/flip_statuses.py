#!/usr/bin/env python3
"""Flip the PS-2 slot statuses in the workdir slots file.

22 of the 24 PS-2 slots are proven (status mechanism -> proven, with a
note naming the donor, the target, and the render evidence, following
HAIR's convention). ELBOW_PADS + KNEE_PADS stay `mechanism`: their
mechanism is proven but the visual proof fails on the current fit (the
per-axis fit centres on the body, so limb parts sit ~2cm too far back
and bury inside the arm/leg) — PS-3's limb-aware fit owns the fix.
"""
import json
import os

WORK = os.path.dirname(os.path.abspath(__file__))
P = os.path.join(WORK, "wwe2k26-customize-slots.json")

# slot -> (donor, target, renders, note)
PROVEN = {
    "ARM_ACCESSORY": ("CM Punk (aj_lee_husband.glb)", "Locomotive Albert 1999",
        "ps2-arm-accessory-{bind-full,bind-close,posed-full}.png",
        "White sleeve on the forearm, L+R."),
    "BELT": ("Kelly Kelly (kelly_kelly_default.glb)", "Astrid",
        "ps2-belt-astrid-{bind-full,bind-close,posed-full}.png",
        "Black belt + buckle on the waist. On Albert the belt is buried under his singlet (the push-out targets the body, not overlying garments) — see ps2-belt-*.png."),
    "BOTTOMS": ("Cody Rhodes (suit.glb)", "Locomotive Albert 1999",
        "ps2-bottoms-{bind-full,posed-full}.png",
        "White suit pants fitted to the legs; Albert's own kneepads poke through at the knees (push-out limit)."),
    "BRASSIERE": ("Alexa Bliss 2019 (default_attire.glb)", "Astrid",
        "ps2-brassiere-{bind-full,bind-close,posed-full}.png",
        "White top fitted to the torso."),
    "CAP_HATS": ("John Cena (john_cena_snme.glb)", "Locomotive Albert 1999",
        "ps2-cap-hats-{bind-full,bind-close,posed-full}.png",
        "'U Can't C Me' cap sits on the head, logo readable."),
    "COMBINATION": ("CM Punk (aj_lee_husband.glb)", "Locomotive Albert 1999",
        "ps2-combination-{bind-full,posed-full}.png",
        "The donor's M_Combinations is a neck/choker piece (y 1.69-1.83), not a full-body suit — the visual difference from Albert's own neck piece is subtle. Mechanism (attach/remap/hide) proven."),
    "EYE": ("CM Punk (aj_lee_husband.glb)", "Locomotive Albert 1999",
        "ps2-eye-{bind-full,bind-close,posed-full}.png",
        "Eyes sit in the sockets. Needed the v1.2.0 small-head-part push-out skip (before the fix the push-out shoved them to x +-0.112, floating on the brow)."),
    "EYELASHE": ("CM Punk (aj_lee_husband.glb)", "Locomotive Albert 1999",
        "ps2-eyelashe-{bind-full,bind-close,posed-full}.png",
        "Lashes sit on the eyelids. Needed the v1.2.0 push-out skip (before the fix they stretched to x +-0.098, white wires past the temples)."),
    "GLASSES": ("Jey Uso 2019 (default_attire.glb)", "Locomotive Albert 1999",
        "ps2-glasses-{bind-full,bind-close,posed-full}.png",
        "Positioned correctly over the eyes (bounds-verified); renders as an opaque white visor in the proof renderer — the lens material's transparency doesn't show."),
    "JACKETS": ("Bron Breakker (bron_breakker_backlash.glb)", "Locomotive Albert 1999, singlet hidden",
        "ps2-jackets-bron-{bind-full,posed-full}.png",
        "Spiked black leather jacket, fully visible (open front is the source design). The CM Punk donor's chest panels sink into Albert's chest (documented per-axis limit) — see ps2-jackets-*.png."),
    "MAKE_UP": ("Ric Flair (ric_flair_starrcade_87.glb)", "Locomotive Albert 1999",
        "ps2-make-up-{bind-full,bind-close,posed-full}.png",
        "Eyeshadow sits on the eyelids (subtle at proof resolution). Needed the v1.2.0 push-out skip (before the fix it stretched into grey slabs past the temples)."),
    "MASK": ("El Grande Americano (el_grande_americano_default.glb)", "Locomotive Albert 1999",
        "ps2-mask-{bind-full,bind-close,posed-full}.png",
        "Gold mask sits on the head, eyes/nose/mouth aligned. Only one donor exists anywhere."),
    "OUTFITS": ("Big E (big_e_nxt.glb)", "Locomotive Albert 1999",
        "ps2-outfits-{bind-full,posed-full}.png",
        "Outfit + straps-down variant replace Albert's singlet."),
    "PIERCE": ("Jey Uso 2019 (default_attire.glb)", "Locomotive Albert 1999",
        "ps2-pierce-{bind-full,bind-close,posed-full}.png",
        "1cm stud on the right cheek at mouth height (bounds x 0.076-0.086, y 1.765-1.779) — bounds-verified in place, subtle at proof resolution."),
    "SHOES": ("Big E (big_e_nxt.glb)", "Locomotive Albert 1999",
        "ps2-shoes-bige-{bind-full,bind-close,posed-full}.png",
        "Tall black boots; small ankle/toe poke-through on Albert's broader feet (disclosed). The CM Punk donor's boots tear badly on Albert (calf poke-through) — see ps2-shoes-*.png."),
    "SOCKS": ("John Cena (john_cena_snme.glb)", "Astrid, shoes hidden",
        "ps2-socks-astrid-{bind-full,bind-close,posed-full}.png",
        "Blue 'U C ME' socks on the feet/ankles; minor toe poke-through. On Albert the socks hide inside his boots — see ps2-socks-*.png."),
    "TEETH": ("CM Punk (aj_lee_husband.glb)", "Locomotive Albert 1999",
        "ps2-teeth-{bind-full,bind-close,posed-full}.png",
        "Bounds-verified inside the mouth (x +-0.035, y 1.73-1.78); invisible with a closed mouth (interior by design). Needed the v1.2.0 push-out skip (before the fix the teeth floated in front of the mouth as a white grille)."),
    "TIGHTS": ("Cody Rhodes (default_attire.glb)", "Locomotive Albert 1999",
        "ps2-tights-{bind-full,posed-full}.png",
        "White/black tights fitted, follow the pose, no tears."),
    "TOPS": ("John Cena (john_cena_snme.glb)", "Astrid, jacket hidden",
        "ps2-tops-astrid-{bind-full,posed-full}.png",
        "Blue 'U C ME' tee reads fully; Astrid's brassiere pokes through the chest (layering artifact, disclosed). On Albert even Cena's top sinks into his disproportionately broad chest (the fit scales by arm span, not chest width) — see ps2-tops-*.png."),
    "UNDERWEAR": ("CM Punk (aj_lee_husband.glb)", "Locomotive Albert 1999, singlet hidden",
        "ps2-underwear-bare-{bind-full,posed-full}.png",
        "White briefs fitted to the hips. Under the singlet only the waistband shows (by design) — see ps2-underwear-*.png."),
    "UPPER_ACCESSORY": ("Boogeyman (boogeyman_default.glb)", "Locomotive Albert 1999",
        "ps2-upper-accessory-{bind-full,bind-close,posed-full}.png",
        "Small right-neck piece placed exactly as in the donor (fitted bounds identical to the donor's) — the forward jut is the source shape, not a fit defect."),
    "WRIST": ("Austin Theory (austin_theory_vision.glb)", "Locomotive Albert 1999",
        "ps2-wrist-{bind-full,bind-close,posed-full}.png",
        "Black wristbands on both wrists."),
}

UNPROVABLE = {
    "ELBOW_PADS": "Mechanism proven (attach/remap/hide; both donors swap OK, incl. the capital-P M_R_ElbowPad variant) but NOT visually provable on the current fit: the per-axis fit centres on the body, so the pads sit ~2cm too far back and bury inside the arm — only their edges peek out (see ps2-elbow-pads-*.png). Needs PS-3's limb-aware fit. Donors tried: IShowSpeed (ishowspeed_wm42.glb, L+R) + CM Punk WM42 (M_R_ElbowPad).",
    "KNEE_PADS": "Mechanism proven (attach/remap/hide; M_R_Kneepad + M_L_Kneepad + M_L_Kneepad_Chain all swap OK) but NOT visually provable on the current fit: the pads bury inside the leg the same way the elbow pads bury in the arm (see ps2-knee-pads-*.png; the chain sub-mesh renders correctly). Needs PS-3's limb-aware fit. Donor: CM Punk (aj_lee_husband.glb).",
}


def main():
    with open(P) as f:
        d = json.load(f)
    slots = d["slots"]
    n = 0
    for slot, (donor, target, renders, note) in PROVEN.items():
        e = slots[slot]
        assert e["status"] == "mechanism", (slot, e["status"])
        assert e["kind"] == "mesh", slot
        e["status"] = "proven"
        e["note"] = ("Proven by PS-2 (2026-11-23, swap -> render bind + posed -> eye-check). "
                     f"Donor: {donor}; target: {target}. Renders: docs/2k26-customize/renders/{renders}. {note}")
        n += 1
    for slot, note in UNPROVABLE.items():
        e = slots[slot]
        assert e["status"] == "mechanism", (slot, e["status"])
        e["note"] = "PS-2 (2026-11-23): " + note
    # _meta counts, if present.
    meta = d.get("_meta", {})
    print("meta:", json.dumps(meta)[:300])
    with open(P, "w") as f:
        json.dump(d, f, indent=1, sort_keys=True)
        f.write("\n")
    counts = {}
    for e in slots.values():
        counts[e["status"]] = counts.get(e["status"], 0) + 1
    print(f"flipped {n} slots to proven; status counts now: {counts}")


if __name__ == "__main__":
    main()
