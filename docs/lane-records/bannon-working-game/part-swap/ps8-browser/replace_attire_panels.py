#!/usr/bin/env python3
"""PS-8: replace renderWeightClass + renderHeadwearPanel + renderMasksPanel +
renderAccessoriesPanel in CreationSuite.tsx with real 2K26-catalog browsers.
Anchored replacement, reverse order. Run from the workdir."""
import sys

PATH = "api_tree/src/pages/CreationSuite.tsx"

WEIGHT_CLASS = """    const renderWeightClass = () => (
        <div className="space-y-4">
            <div className="bg-neutral-900 border border-neutral-800 p-4 rounded-xl">
                <label className="block text-xs font-bold text-neutral-400 uppercase mb-2">Base Body Template</label>
                <PartBrowser
                    categories={['BODY_TYPE']}
                    activeCategory="BODY_TYPE"
                    selectedId={profile.bodyTemplate === 'heavyweight_A' ? null : profile.bodyTemplate}
                    onPick={(part) =>
                        setProfile((prev) => ({ ...prev, bodyTemplate: part ? part.itemId : 'heavyweight_A' }))
                    }
                    showNone
                    legacyOptions={[
                        { id: 'lightweight_A', label: 'Lightweight A (legacy)' },
                        { id: 'cruiserweight_A', label: 'Cruiserweight A (legacy)' },
                        { id: 'giant_A', label: 'Giant A (legacy)' },
                    ]}
                    onPickLegacy={(id) =>
                        setProfile((prev) => ({ ...prev, bodyTemplate: id ?? 'heavyweight_A' }))
                    }
                />
            </div>

            <div className="space-y-3">
                {[
                    { slider: 'height' as const, label: 'Height', min: 150, max: 230, unit: 'cm' },
                    { slider: 'muscleWeight' as const, label: 'Weight', min: 50, max: 150, unit: 'kg' },
                ].map(({ slider, label, min, max, unit }) => (
                    <div key={slider} className="bg-neutral-900 border border-neutral-800 p-3 rounded-lg flex flex-col gap-1">
                        <div className="flex justify-between text-xs">
                            <span className="font-bold text-neutral-300 uppercase">{label}</span>
                            <span className="font-mono text-neutral-400">{profile.bodySliders[slider]}{unit}</span>
                        </div>
                        <input
                            type="range"
                            min={min}
                            max={max}
                            value={profile.bodySliders[slider]}
                            onChange={(e) => {
                                const num = parseInt(e.target.value);
                                setProfile(prev => ({
                                    ...prev,
                                    bodySliders: { ...prev.bodySliders, [slider]: num }
                                }));
                            }}
                            className="w-full accent-indigo-500 bg-neutral-850 h-1 rounded cursor-pointer"
                        />
                    </div>
                ))}
            </div>

            <p className="text-[11px] text-neutral-500 leading-relaxed">
                Height and weight change how the wrestler moves and how moves look on them. The
                rest of the body sliders (neck, arms, chest...) live under Body.
            </p>
        </div>
    );
"""

HEADWEAR = """    // Headwear — the real 2K26 catalog: caps & hats (CAP_HATS) plus horns
    // (HORN). The old Cap/Bandana/Beanie stay as Legacy options. HORN is
    // unmapped (no mesh target known) — the browser shows that honestly.
    const renderHeadwearPanel = () => {
        const headwear = viewProfile.clothing.headwear ?? [];
        const activeCategory = pickerCategory('headwear', 'CAP_HATS');
        const legacyPrefixes = ['headwear_cap', 'headwear_bandana', 'headwear_beanie'];
        const current =
            categoryItem(headwear, activeCategory)?.ItemID ??
            headwear.find((i) => legacyPrefixes.some((p) => i.ItemID.startsWith(p)))?.ItemID ??
            null;
        return (
            <div className="space-y-4">
                <div className="bg-neutral-900 border border-neutral-800 p-4 rounded-xl">
                    <label className="block text-xs font-bold text-neutral-400 uppercase mb-2">Headwear</label>
                    <PartBrowser
                        categories={['CAP_HATS', 'HORN']}
                        activeCategory={activeCategory}
                        onCategoryChange={(next) => setPickerCategory('headwear', next)}
                        selectedId={current}
                        onPick={(part) =>
                            handleAttireChange({
                                clothing: {
                                    ...viewProfile.clothing,
                                    headwear: setCategoryItem(headwear, activeCategory, part?.itemId ?? null, legacyPrefixes),
                                },
                            })
                        }
                        showNone
                        legacyOptions={[
                            { id: 'headwear_cap', label: 'Cap (legacy)' },
                            { id: 'headwear_bandana', label: 'Bandana (legacy)' },
                            { id: 'headwear_beanie', label: 'Beanie (legacy)' },
                        ]}
                        onPickLegacy={(id) =>
                            handleAttireChange({
                                clothing: {
                                    ...viewProfile.clothing,
                                    headwear: setCategoryItem(headwear, activeCategory, id, legacyPrefixes),
                                },
                            })
                        }
                    />
                </div>
            </div>
        );
    };
"""

MASKS = """    // Masks — the real 2K26 catalog: MASK (the mask itself) plus MASK_DESIGN
    // (the print on it). One of each at a time. The old Luchador/Skull/Hood
    // stay as Legacy options. Masks sit on the wrestler, not on an attire
    // slot — one mask for every look.
    const renderMasksPanel = () => {
        const masks = profile.masks ?? [];
        const activeCategory = pickerCategory('masks', 'MASK');
        const legacyPrefixes = ['mask_luchador', 'mask_skull', 'mask_hood'];
        const current =
            categoryItem(masks, activeCategory)?.ItemID ??
            masks.find((i) => legacyPrefixes.some((p) => i.ItemID.startsWith(p)))?.ItemID ??
            null;
        return (
            <div className="space-y-4">
                <div className="bg-neutral-900 border border-neutral-800 p-4 rounded-xl">
                    <label className="block text-xs font-bold text-neutral-400 uppercase mb-2">Masks</label>
                    <PartBrowser
                        categories={['MASK', 'MASK_DESIGN']}
                        activeCategory={activeCategory}
                        onCategoryChange={(next) => setPickerCategory('masks', next)}
                        selectedId={current}
                        onPick={(part) =>
                            setProfile((prev) => ({
                                ...prev,
                                masks: setCategoryItem(masks, activeCategory, part?.itemId ?? null, legacyPrefixes),
                            }))
                        }
                        showNone
                        legacyOptions={[
                            { id: 'mask_luchador', label: 'Luchador (legacy)' },
                            { id: 'mask_skull', label: 'Skull (legacy)' },
                            { id: 'mask_hood', label: 'Hood (legacy)' },
                        ]}
                        onPickLegacy={(id) =>
                            setProfile((prev) => ({
                                ...prev,
                                masks: setCategoryItem(masks, activeCategory, id, legacyPrefixes),
                            }))
                        }
                    />
                </div>
            </div>
        );
    };
"""

ACCESSORIES = """    // Accessories — the real 2K26 catalog, one picker per category. Each
    // category holds ONE part at a time: picking a new pair of glasses
    // replaces the old pair (the old panel toggled each accessory on/off,
    // which would have switched all 198 glasses on at once). Necklaces have
    // no 2K26 category, so the legacy one keeps its own toggle.
    const renderAccessoriesPanel = () => {
        const accessories = viewProfile.accessories ?? [];
        const activeCategory = pickerCategory('accessories', 'GLASSES');
        const legacyByCategory: Record<string, { options: { id: string; label: string }[]; prefixes: string[] }> = {
            GLASSES: { options: [{ id: 'acc_glasses', label: 'Glasses (legacy)' }], prefixes: ['acc_glasses'] },
            WRIST: { options: [{ id: 'acc_wristbands', label: 'Wristbands (legacy)' }], prefixes: ['acc_wristbands'] },
            ELBOW_PADS: { options: [{ id: 'acc_elbowpads', label: 'Elbow Pads (legacy)' }], prefixes: ['acc_elbowpads'] },
            KNEE_PADS: { options: [{ id: 'acc_kneepads', label: 'Knee Pads (legacy)' }], prefixes: ['acc_kneepads'] },
        };
        const legacy = legacyByCategory[activeCategory] ?? { options: [], prefixes: [] };
        const current =
            categoryItem(accessories, activeCategory)?.ItemID ??
            accessories.find((i) => legacy.prefixes.some((p) => i.ItemID.startsWith(p)))?.ItemID ??
            null;
        const necklaceOn = accessories.some((a) => a.ItemID === 'acc_necklace');
        return (
            <div className="space-y-4">
                <div className="bg-neutral-900 border border-neutral-800 p-4 rounded-xl">
                    <label className="block text-xs font-bold text-neutral-400 uppercase mb-2">Accessories &amp; Gear</label>
                    <PartBrowser
                        categories={['GLASSES', 'PIERCE', 'BELT', 'WRIST', 'ARM_ACCESSORY', 'UPPER_ACCESSORY', 'ELBOW_PADS', 'KNEE_PADS']}
                        activeCategory={activeCategory}
                        onCategoryChange={(next) => setPickerCategory('accessories', next)}
                        selectedId={current}
                        onPick={(part) =>
                            handleAttireChange({
                                accessories: setCategoryItem(accessories, activeCategory, part?.itemId ?? null, legacy.prefixes),
                            })
                        }
                        showNone
                        legacyOptions={legacy.options}
                        onPickLegacy={(id) =>
                            handleAttireChange({
                                accessories: setCategoryItem(accessories, activeCategory, id, legacy.prefixes),
                            })
                        }
                    />
                </div>
                <div className="bg-neutral-900 border border-neutral-800 p-4 rounded-xl">
                    <label className="block text-xs font-bold text-neutral-400 uppercase mb-2">Legacy Only</label>
                    <p className="text-[11px] text-neutral-500 leading-relaxed mb-3">
                        Necklaces have no 2K26 category — this one is the original placeholder.
                    </p>
                    <button
                        type="button"
                        onClick={() => handleAttireChange({ accessories: toggleAccessory(accessories, 'acc_necklace') })}
                        className={`p-3 rounded text-xs font-bold uppercase border transition-colors ${necklaceOn ? 'bg-indigo-600 border-indigo-500 text-white' : 'bg-neutral-950 border-neutral-800 text-neutral-400 hover:border-neutral-700'}`}
                    >
                        Necklace
                    </button>
                </div>
            </div>
        );
    };
"""


def replace_between(text, start_marker, end_marker, replacement, name):
    start = text.find(start_marker)
    if start < 0:
        sys.exit(f"START anchor not found: {name}")
    if text.count(start_marker) != 1:
        sys.exit(f"START anchor not unique: {name}")
    end = text.find(end_marker, start)
    if end < 0:
        sys.exit(f"END anchor not found: {name}")
    return text[:start] + replacement + text[end:]


def main():
    with open(PATH, encoding="utf-8") as f:
        text = f.read()

    # Reverse order: accessories, masks, headwear, weight class.
    text = replace_between(
        text,
        "    // Accessories — wired now",
        "    // -----------------------------------------------------------------------\n    // Frontend lane",
        ACCESSORIES,
        "accessories",
    )
    text = replace_between(
        text,
        "    // Masks — new panel",
        "    // Accessories —",
        MASKS,
        "masks",
    )
    text = replace_between(
        text,
        "    // Headwear — wired now",
        "    // Masks — the real 2K26 catalog",
        HEADWEAR,
        "headwear",
    )
    text = replace_between(
        text,
        "    const renderWeightClass = () => (",
        "\n    // Statistics = the live stat dashboard",
        WEIGHT_CLASS,
        "weightClass",
    )

    with open(PATH, "w", encoding="utf-8") as f:
        f.write(text)
    print("OK — weight class, headwear, masks, accessories replaced")


if __name__ == "__main__":
    main()
