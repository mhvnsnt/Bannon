// UpperBodyScreen.tsx — the UPPER BODY screen from the 2K26 screenshot.
//
// Rows TOPS / TOPS 2 / JACKETS / OUTFITS / ELBOW PAD (LEFT) / ELBOW PAD
// (RIGHT), each with its "N PART(S)" count and a wrench (something equipped)
// or + (empty) box. Pick a row and its picker appears underneath: tops,
// vests, and jackets are separate layers, so a shirt and a jacket can be
// worn together — the 2K layering way. ACCEPT saves.
import { useState } from 'react';
import { Check } from 'lucide-react';
import type { SuperstarProfile } from '../../types/character';
import {
    setSlotItem,
    toggleAccessory,
    upperBodyRowCount,
    type UpperBodyRow,
} from '../../data/layers';
import { K2CategoryList, type K2CategoryItem } from './K2CategoryList';
import { K2_COLORS } from './k2Theme';

type ProfilePatch = Partial<SuperstarProfile>;

interface UpperRow {
    id: UpperBodyRow;
    label: string;
    hint: string;
    /** Picker choices for this row; empty means "nothing to pick yet". */
    options?: { id: string | null; label: string }[];
    /** Which item ids this row's picker owns (for the active highlight). */
    prefixes?: string[];
}

const UPPER_ROWS: UpperRow[] = [
    {
        id: 'tops',
        label: 'Tops',
        hint: 'The main shirt or singlet. Worn under a jacket.',
        options: [
            { id: null, label: 'None' },
            { id: 'upper_shirt', label: 'Shirt' },
        ],
        prefixes: ['upper_shirt', 'shirt_'],
    },
    {
        id: 'tops2',
        label: 'Tops 2',
        hint: 'A second layer over the top — a vest.',
        options: [
            { id: null, label: 'None' },
            { id: 'upper_vest', label: 'Vest' },
        ],
        prefixes: ['upper_vest'],
    },
    {
        id: 'jackets',
        label: 'Jackets',
        hint: 'The outer layer, worn over everything else.',
        options: [
            { id: null, label: 'None' },
            { id: 'upper_jacket', label: 'Jacket' },
        ],
        prefixes: ['upper_jacket', 'jacket_'],
    },
    {
        id: 'outfits',
        label: 'Outfits',
        hint: 'Full one-piece outfits. None in the wardrobe yet — they arrive with the 2K content pull.',
    },
    {
        id: 'elbowLeft',
        label: 'Elbow Pad (Left)',
        hint: 'Elbow pads come as a pair — switching one switches both.',
    },
    {
        id: 'elbowRight',
        label: 'Elbow Pad (Right)',
        hint: 'Elbow pads come as a pair — switching one switches both.',
    },
];

export function UpperBodyScreen({
    profile,
    onChange,
    onAccept,
}: {
    profile: SuperstarProfile;
    onChange: (patch: ProfilePatch) => void;
    onAccept?: () => void;
}) {
    const [activeId, setActiveId] = useState<UpperBodyRow>('tops');

    const items: K2CategoryItem[] = UPPER_ROWS.map((row) => {
        const count = upperBodyRowCount(profile, row.id);
        return {
            id: row.id,
            label: row.label,
            sublabel: `${count} PART(S)`,
            icon: count > 0 ? 'wrench' : 'plus',
        };
    });

    const activeRow = UPPER_ROWS.find((r) => r.id === activeId) ?? UPPER_ROWS[0];
    const hasElbowPads = (profile.accessories ?? []).some((i) => i.ItemID === 'acc_elbowpads');
    const equippedUpperId = (prefixes: string[]) =>
        profile.clothing.upperBody.find((i) => prefixes.some((p) => i.ItemID.startsWith(p)))?.ItemID ?? null;

    const pickUpper = (itemId: string | null, prefixes: string[]) => {
        onChange({
            clothing: {
                ...profile.clothing,
                upperBody: setSlotItem(profile.clothing.upperBody, itemId, prefixes),
            },
        });
    };

    return (
        <div className="flex flex-col gap-4">
            <K2CategoryList items={items} activeId={activeId} onSelect={(id) => setActiveId(id as UpperBodyRow)} />

            {/* Detail panel for the selected row */}
            <div
                className="p-4"
                style={{ backgroundColor: K2_COLORS.panel, border: `1px solid ${K2_COLORS.panelBorder}` }}
            >
                <div className="text-xs font-black uppercase tracking-widest text-white mb-1">
                    {activeRow.label}
                </div>
                <p className="text-[11px] text-neutral-400 leading-relaxed mb-3">{activeRow.hint}</p>

                {activeRow.options && activeRow.prefixes ? (
                    <div className="grid grid-cols-2 gap-2">
                        {activeRow.options.map((option) => {
                            const current = equippedUpperId(activeRow.prefixes!);
                            const isActive = option.id === null ? current === null : current === option.id;
                            return (
                                <button
                                    key={option.label}
                                    type="button"
                                    onClick={() => pickUpper(option.id, activeRow.prefixes!)}
                                    className="px-2 py-2.5 text-xs font-bold uppercase tracking-wider border transition-colors cursor-pointer"
                                    style={
                                        isActive
                                            ? { backgroundColor: K2_COLORS.red, borderColor: K2_COLORS.red, color: '#fff' }
                                            : {
                                                  backgroundColor: K2_COLORS.panelDark,
                                                  borderColor: K2_COLORS.panelBorder,
                                                  color: K2_COLORS.muted,
                                              }
                                    }
                                >
                                    {option.label}
                                </button>
                            );
                        })}
                    </div>
                ) : activeRow.id === 'elbowLeft' || activeRow.id === 'elbowRight' ? (
                    <button
                        type="button"
                        onClick={() =>
                            onChange({
                                accessories: toggleAccessory(profile.accessories, 'acc_elbowpads'),
                            })
                        }
                        className="w-full px-2 py-2.5 text-xs font-bold uppercase tracking-wider border transition-colors cursor-pointer"
                        style={
                            hasElbowPads
                                ? { backgroundColor: K2_COLORS.red, borderColor: K2_COLORS.red, color: '#fff' }
                                : {
                                      backgroundColor: K2_COLORS.panelDark,
                                      borderColor: K2_COLORS.panelBorder,
                                      color: K2_COLORS.muted,
                                  }
                        }
                    >
                        {hasElbowPads ? 'Elbow pads on — take them off' : 'Put elbow pads on'}
                    </button>
                ) : (
                    <p className="text-[11px] text-neutral-500 leading-relaxed">
                        Nothing to pick here yet. (Kept as a placeholder so the row list matches 2K.)
                    </p>
                )}
            </div>

            {onAccept && (
                <button
                    type="button"
                    onClick={onAccept}
                    className="flex items-center gap-3 px-4 py-2.5 text-left cursor-pointer hover:brightness-125 transition-all"
                    style={{ backgroundColor: K2_COLORS.panelDark, border: `1px solid ${K2_COLORS.panelBorder}` }}
                >
                    <span className="flex items-center justify-center w-5 h-5 rounded-full border-2 border-white/70">
                        <Check className="w-3 h-3 text-white" strokeWidth={3} />
                    </span>
                    <span className="text-[13px] font-black uppercase tracking-wider text-white">
                        Accept
                    </span>
                </button>
            )}
        </div>
    );
}
