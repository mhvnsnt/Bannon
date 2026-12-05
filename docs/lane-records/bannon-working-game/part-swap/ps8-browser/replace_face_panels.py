#!/usr/bin/env python3
"""PS-8: replace the four renderFacePanel blocks in CreationSuite.tsx with
real 2K26-catalog browsers. Anchored replacement, reverse order so earlier
edits don't shift later anchors. Run from the workdir."""
import sys

PATH = "api_tree/src/pages/CreationSuite.tsx"

FACE_DETAILS = """        if (panelId === 'face_details') {
            return (
                <div className="space-y-4">
                    <div className="bg-neutral-900 border border-neutral-800 p-4 rounded-xl">
                        <label className="block text-xs font-bold text-neutral-400 uppercase mb-1 flex items-center justify-between">
                            <span>Facial Scars</span>
                            <span className="text-red-400">{profile.face.scars.length} layers</span>
                        </label>
                        <p className="text-[11px] text-neutral-500 leading-relaxed mb-3">
                            Tap a scar to add it, tap again to take it off. No cap — 2K&apos;s
                            /3 is a reference, not a limit.
                        </p>
                        <PartBrowser
                            categories={['SCARS', 'MARKS_SCARS']}
                            activeCategory={pickerCategory('scars', 'SCARS')}
                            onCategoryChange={(next) => setPickerCategory('scars', next)}
                            mode="toggle"
                            selectedIds={profile.face.scars}
                            onToggle={(part) => toggleFaceString('scars', part)}
                        />
                    </div>

                    <div className="bg-neutral-900 border border-neutral-800 p-4 rounded-xl">
                        <label className="block text-xs font-bold text-neutral-400 uppercase mb-1 flex items-center justify-between">
                            <span>Blemishes &amp; Texture</span>
                            <span className="text-red-400">{profile.face.blemishes.length} layers</span>
                        </label>
                        <p className="text-[11px] text-neutral-500 leading-relaxed mb-3">
                            Tap to add, tap again to remove.
                        </p>
                        <PartBrowser
                            categories={['HEAD_BLEMISHES', 'HEADWRINKLE']}
                            activeCategory={pickerCategory('blemishes', 'HEAD_BLEMISHES')}
                            onCategoryChange={(next) => setPickerCategory('blemishes', next)}
                            mode="toggle"
                            selectedIds={profile.face.blemishes}
                            onToggle={(part) => toggleFaceString('blemishes', part)}
                        />
                    </div>
                </div>
            );
        }
"""

MAKEUP = """        if (panelId === 'makeup') {
            return (
                <div className="space-y-4">
                    <div className="bg-neutral-900 border border-neutral-800 p-4 rounded-xl">
                        <label className="block text-xs font-bold text-neutral-400 uppercase mb-2">Face Paint</label>
                        <PartBrowser
                            categories={['FACE_PAINT']}
                            activeCategory="FACE_PAINT"
                            selectedId={profile.face.paintLayers[0]?.ItemID ?? null}
                            onPick={(part) => pickPaintLayer('paintLayers', part?.itemId ?? null)}
                            showNone
                            legacyOptions={[
                                { id: 'paint_warrior', label: 'Warrior (legacy)' },
                                { id: 'paint_skull', label: 'Skull (legacy)' },
                                { id: 'paint_clown', label: 'Clown (legacy)' },
                            ]}
                            onPickLegacy={(id) => pickPaintLayer('paintLayers', id)}
                        />
                    </div>
                    <div className="bg-neutral-900 border border-neutral-800 p-4 rounded-xl">
                        <label className="block text-xs font-bold text-neutral-400 uppercase mb-2">Make-Up</label>
                        <PartBrowser
                            categories={['MAKE_UP']}
                            activeCategory="MAKE_UP"
                            selectedId={profile.face.makeupLayers[0]?.ItemID ?? null}
                            onPick={(part) => pickPaintLayer('makeupLayers', part?.itemId ?? null)}
                            showNone
                        />
                    </div>
                </div>
            );
        }
"""

HAIR = """        if (panelId === 'hair') {
            const hairColorHex = profile.hair.style.ColorOverride
                ? rgbToHex(profile.hair.style.ColorOverride)
                : '#1a1a1a';
            const twoTone = profile.caw2k26?.hairExtras?.twoTone;
            const updateTwoTone = (patch: {
                color2?: { r: number; g: number; b: number; a: number };
                blendPosition?: number;
                sharpness?: number;
            }) =>
                setProfile((prev) => {
                    const prevTwoTone = prev.caw2k26?.hairExtras?.twoTone ?? {
                        color2: { r: 0.5, g: 0.5, b: 0.5, a: 1 },
                        blendPosition: 0.5,
                        sharpness: 0.5,
                    };
                    return {
                        ...prev,
                        caw2k26: {
                            ...prev.caw2k26,
                            hairExtras: {
                                ...prev.caw2k26?.hairExtras,
                                twoTone: { ...prevTwoTone, ...patch },
                            },
                        },
                    };
                });
            const facialHairId = profile.hair.facialHair?.ItemID ?? 'none';
            return (
                <div className="space-y-4">
                    <div className="bg-neutral-900 border border-neutral-800 p-4 rounded-xl">
                        <label className="block text-xs font-bold text-neutral-400 uppercase mb-2">Hair Style</label>
                        <PartBrowser
                            categories={['HAIR']}
                            activeCategory="HAIR"
                            selectedId={profile.hair.style.ItemID}
                            onPick={(part) =>
                                setProfile((prev) => ({
                                    ...prev,
                                    hair: {
                                        ...prev.hair,
                                        style: { ...prev.hair.style, ItemID: part ? part.itemId : 'hair_short' },
                                    },
                                }))
                            }
                            showNone
                            legacyOptions={[
                                { id: 'hair_short', label: 'Short (legacy)' },
                                { id: 'hair_long', label: 'Long (legacy)' },
                                { id: 'hair_dreadlocks', label: 'Dreadlocks (legacy)' },
                                { id: 'hair_mohawk', label: 'Mohawk (legacy)' },
                            ]}
                            onPickLegacy={(id) =>
                                setProfile((prev) => ({
                                    ...prev,
                                    hair: {
                                        ...prev.hair,
                                        style: { ...prev.hair.style, ItemID: id ?? 'hair_short' },
                                    },
                                }))
                            }
                        />
                    </div>
                    <div className="bg-neutral-900 border border-neutral-800 p-4 rounded-xl">
                        <label className="block text-xs font-bold text-neutral-400 uppercase mb-2">Hair Colour</label>
                        <div className="flex items-center gap-3">
                            <input
                                type="color"
                                value={hairColorHex}
                                onChange={(e) => setHairColor(e.target.value)}
                                className="w-16 h-8 rounded cursor-pointer bg-neutral-950 border border-neutral-800"
                            />
                            <span className="text-xs font-mono text-neutral-400">{hairColorHex}</span>
                        </div>
                    </div>
                    <div className="bg-neutral-900 border border-neutral-800 p-4 rounded-xl">
                        <label className="block text-xs font-bold text-neutral-400 uppercase mb-2">Two-Tone Hair</label>
                        <p className="text-[11px] text-neutral-500 leading-relaxed mb-3">
                            A second colour blended down the hair — tips, streaks, or a half-and-half split.
                        </p>
                        <div className="flex items-center gap-3 mb-3">
                            <input
                                type="color"
                                value={twoTone ? rgbToHex(twoTone.color2) : '#808080'}
                                onChange={(e) => {
                                    const { r, g, b } = hexToRgb(e.target.value);
                                    updateTwoTone({ color2: { r, g, b, a: 1 } });
                                }}
                                className="w-16 h-8 rounded cursor-pointer bg-neutral-950 border border-neutral-800"
                            />
                            <span className="text-xs font-mono text-neutral-400">
                                {twoTone ? rgbToHex(twoTone.color2) : 'not set'}
                            </span>
                            {twoTone && (
                                <button
                                    type="button"
                                    onClick={() =>
                                        setProfile((prev) => ({
                                            ...prev,
                                            caw2k26: {
                                                ...prev.caw2k26,
                                                hairExtras: { ...prev.caw2k26?.hairExtras, twoTone: undefined },
                                            },
                                        }))
                                    }
                                    className="text-xs font-bold text-red-400 hover:text-red-300 uppercase"
                                >
                                    Single colour
                                </button>
                            )}
                        </div>
                        {twoTone && (
                            <div className="space-y-3">
                                <div>
                                    <div className="flex justify-between text-xs mb-1">
                                        <span className="font-bold text-neutral-300 uppercase">Blend position</span>
                                        <span className="font-mono text-neutral-400">{Math.round(twoTone.blendPosition * 100)}%</span>
                                    </div>
                                    <input
                                        type="range"
                                        min="0"
                                        max="1"
                                        step="0.01"
                                        value={twoTone.blendPosition}
                                        onChange={(e) => updateTwoTone({ blendPosition: Number(e.target.value) })}
                                        className="w-full accent-red-600 bg-neutral-800 h-1 rounded cursor-pointer"
                                    />
                                </div>
                                <div>
                                    <div className="flex justify-between text-xs mb-1">
                                        <span className="font-bold text-neutral-300 uppercase">Sharpness</span>
                                        <span className="font-mono text-neutral-400">{Math.round(twoTone.sharpness * 100)}%</span>
                                    </div>
                                    <input
                                        type="range"
                                        min="0"
                                        max="1"
                                        step="0.01"
                                        value={twoTone.sharpness}
                                        onChange={(e) => updateTwoTone({ sharpness: Number(e.target.value) })}
                                        className="w-full accent-red-600 bg-neutral-800 h-1 rounded cursor-pointer"
                                    />
                                </div>
                            </div>
                        )}
                    </div>
                    <div className="bg-neutral-900 border border-neutral-800 p-4 rounded-xl">
                        <label className="block text-xs font-bold text-neutral-400 uppercase mb-2">Facial Hair</label>
                        <PartBrowser
                            categories={['GOATEE', 'MUSTACHE', 'SIDEBURNS']}
                            activeCategory={pickerCategory('facialHair', 'GOATEE')}
                            onCategoryChange={(next) => setPickerCategory('facialHair', next)}
                            selectedId={facialHairId === 'none' ? null : facialHairId}
                            onPick={(part) =>
                                setProfile((prev) => ({
                                    ...prev,
                                    hair: {
                                        ...prev.hair,
                                        facialHair: makeItem(part ? part.itemId : 'none'),
                                    },
                                }))
                            }
                            showNone
                            legacyOptions={[
                                { id: 'beard_full', label: 'Full Beard (legacy)' },
                                { id: 'beard_goatee', label: 'Goatee (legacy)' },
                                { id: 'beard_stubble', label: 'Stubble (legacy)' },
                            ]}
                            onPickLegacy={(id) =>
                                setProfile((prev) => ({
                                    ...prev,
                                    hair: { ...prev.hair, facialHair: makeItem(id ?? 'none') },
                                }))
                            }
                        />
                    </div>
                    <div className="bg-neutral-900 border border-neutral-800 p-4 rounded-xl">
                        <label className="block text-xs font-bold text-neutral-400 uppercase mb-2">Shave Designs</label>
                        <PartBrowser
                            categories={['HAIR_SHAVE_DESIGNS']}
                            activeCategory="HAIR_SHAVE_DESIGNS"
                            selectedId={profile.caw2k26?.hairExtras?.shaveDesign ?? null}
                            onPick={(part) =>
                                setProfile((prev) => ({
                                    ...prev,
                                    caw2k26: {
                                        ...prev.caw2k26,
                                        hairExtras: { ...prev.caw2k26?.hairExtras, shaveDesign: part?.itemId },
                                    },
                                }))
                            }
                            showNone
                        />
                    </div>
                </div>
            );
        }
"""

FACE = """        // panelId === 'face'
        return (
            <div className="space-y-4">
                <div className="bg-neutral-900 border border-neutral-800 p-4 rounded-xl">
                    <label className="block text-xs font-bold text-neutral-400 uppercase mb-2">Head Shape</label>
                    <PartBrowser
                        categories={['HEAD_TYPE']}
                        activeCategory="HEAD_TYPE"
                        selectedId={profile.caw2k26?.faceExtras?.headShape ?? null}
                        onPick={(part) => setFaceExtra('headShape', part)}
                        showNone
                    />
                </div>

                <div className="bg-neutral-900 border border-neutral-800 p-4 rounded-xl">
                    <label className="block text-xs font-bold text-neutral-400 uppercase mb-2">Head (Other)</label>
                    <PartBrowser
                        categories={['HEAD_OTHER']}
                        activeCategory="HEAD_OTHER"
                        selectedId={profile.caw2k26?.faceExtras?.headOther ?? null}
                        onPick={(part) => setFaceExtra('headOther', part)}
                        showNone
                    />
                </div>

                <div className="bg-neutral-900 border border-neutral-800 p-4 rounded-xl">
                    <label className="block text-xs font-bold text-neutral-400 uppercase mb-2">Eyes</label>
                    <PartBrowser
                        categories={['EYE']}
                        activeCategory="EYE"
                        selectedId={profile.caw2k26?.faceExtras?.eyes ?? null}
                        onPick={(part) => setFaceExtra('eyes', part)}
                        showNone
                    />
                </div>

                <div className="bg-neutral-900 border border-neutral-800 p-4 rounded-xl">
                    <label className="block text-xs font-bold text-neutral-400 uppercase mb-2">Eyebrows</label>
                    <PartBrowser
                        categories={['EYEBROW']}
                        activeCategory="EYEBROW"
                        selectedId={profile.caw2k26?.faceExtras?.eyebrows ?? null}
                        onPick={(part) => setFaceExtra('eyebrows', part)}
                        showNone
                    />
                </div>

                <div className="bg-neutral-900 border border-neutral-800 p-4 rounded-xl">
                    <label className="block text-xs font-bold text-neutral-400 uppercase mb-2">Eyelashes</label>
                    <PartBrowser
                        categories={['EYELASHE']}
                        activeCategory="EYELASHE"
                        selectedId={profile.face.eyelashes}
                        onPick={(part) =>
                            setProfile((prev) => ({
                                ...prev,
                                face: { ...prev.face, eyelashes: part ? part.itemId : 'standard' },
                            }))
                        }
                        showNone
                        legacyOptions={[{ id: 'standard', label: 'Standard (legacy)' }]}
                        onPickLegacy={(id) =>
                            setProfile((prev) => ({
                                ...prev,
                                face: { ...prev.face, eyelashes: id ?? 'standard' },
                            }))
                        }
                    />
                </div>

                <div className="bg-neutral-900 border border-neutral-800 p-4 rounded-xl">
                    <label className="block text-xs font-bold text-neutral-400 uppercase mb-2">Lips</label>
                    <PartBrowser
                        categories={['LIP']}
                        activeCategory="LIP"
                        selectedId={profile.caw2k26?.faceExtras?.lips ?? null}
                        onPick={(part) => setFaceExtra('lips', part)}
                        showNone
                    />
                </div>

                <div className="space-y-3">
                    {['Jaw_Width', 'Jaw_Height', 'Cheek_Depth', 'Nose_Width', 'Nose_Length', 'Eye_Spacing', 'Eye_Angle', 'Brow_Depth', 'Mouth_Width'].map(slider => (
                        <div key={slider} className="bg-neutral-900 border border-neutral-800 p-3 rounded-lg flex flex-col gap-1">
                            <div className="flex justify-between text-xs">
                                <span className="font-bold text-neutral-300 uppercase">{slider.replace('_', ' ')}</span>
                                <span className="font-mono text-neutral-400">50</span>
                            </div>
                            <input
                                type="range"
                                min="0"
                                max="100"
                                defaultValue="50"
                                className="w-full accent-indigo-500 bg-neutral-800 h-1 rounded cursor-pointer"
                            />
                        </div>
                    ))}
                </div>

                <div className="bg-neutral-900 border border-neutral-800 p-4 rounded-xl">
                    <label className="block text-xs font-bold text-neutral-400 uppercase mb-2">Eye Color</label>
                    <input
                        type="color"
                        value={profile.face.eyes.color}
                        onChange={(e) => setProfile(prev => ({
                            ...prev,
                            face: { ...prev.face, eyes: { ...prev.face.eyes, color: e.target.value } }
                        }))}
                        className="w-16 h-8 rounded cursor-pointer bg-neutral-950 border border-neutral-800"
                    />
                </div>
                <div className="bg-neutral-900 border border-neutral-800 p-4 rounded-xl">
                    <label className="block text-xs font-bold text-neutral-400 uppercase mb-2">Teeth</label>
                    <PartBrowser
                        categories={['TEETH']}
                        activeCategory="TEETH"
                        selectedId={profile.face.teeth}
                        onPick={(part) =>
                            setProfile((prev) => ({
                                ...prev,
                                face: { ...prev.face, teeth: part ? part.itemId : 'clean' },
                            }))
                        }
                        showNone
                        legacyOptions={[
                            { id: 'clean', label: 'Clean (legacy)' },
                            { id: 'teeth_normal', label: 'Normal (legacy)' },
                            { id: 'teeth_missing', label: 'Missing (legacy)' },
                            { id: 'teeth_gold', label: 'Gold (legacy)' },
                        ]}
                        onPickLegacy={(id) =>
                            setProfile((prev) => ({
                                ...prev,
                                face: { ...prev.face, teeth: id ?? 'clean' },
                            }))
                        }
                    />
                </div>
            </div>
        );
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

    # Reverse order: face, hair, makeup, face_details.
    text = replace_between(
        text,
        "        // panelId === 'face'",
        "\n    };\n\n    const renderTraitsPanel",
        FACE,
        "face",
    )
    text = replace_between(
        text,
        "        if (panelId === 'hair') {",
        "\n        // panelId === 'face'",
        HAIR,
        "hair",
    )
    text = replace_between(
        text,
        "        if (panelId === 'makeup') {",
        "\n        if (panelId === 'hair') {",
        MAKEUP,
        "makeup",
    )
    text = replace_between(
        text,
        "        if (panelId === 'face_details') {",
        "\n        if (panelId === 'makeup') {",
        FACE_DETAILS,
        "face_details",
    )

    with open(PATH, "w", encoding="utf-8") as f:
        f.write(text)
    print("OK — four face panels replaced")


if __name__ == "__main__":
    main()
