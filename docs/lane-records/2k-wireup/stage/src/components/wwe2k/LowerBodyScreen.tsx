// LowerBodyScreen.tsx — the LOWER BODY screen from the 2K screenshot.
//
// Rows KNEE PAD (LEFT/RIGHT) / SOCKS, ETC. / KICKPADS / BOOTS & SHOES, plus
// Bannon's lower-body outfits as their own rows: TRUNKS / TIGHTS / PANTS /
// SHORTS. Pick an outfit row to wear it; pick a pad row to switch the pads
// on or off; pick BOOTS & SHOES for the footwear picker. ACCEPT saves.
import { useState } from 'react';
import { Check } from 'lucide-react';
import type { SuperstarProfile } from '../../types/character';
import {
    lowerBodyRowCount,
    makeItem,
    setSlotItem,
    toggleAccessory,
    type LowerBodyRow,
} from '../../data/layers';
import { K2CategoryList, type K2CategoryItem } from './K2CategoryList';
import { K2_COLORS } from './k2Theme';

type ProfilePatch = Partial<SuperstarProfile>;

interface LowerRow {
    id: LowerBodyRow;
    label: string;
    hint: string;
    /** What a click on this row does: wear an outfit, toggle pads, or open the picker. */
    action: 'outfit' | 'toggleKnees' | 'toggleKickpads' | 'picker' | 'none';
}

const LOWER_ROWS: LowerRow[] = [
    { id: 'trunks', label: 'Trunks', hint: 'Classic wrestling trunks.', action: 'outfit' },
    { id: 'tights', label: 'Tights', hint: 'Full-length tights.', action: 'outfit' },
    { id: 'pants', label: 'Pants', hint: 'Loose pants, street style.', action: 'outfit' },
    { id: 'shorts', label: 'Shorts', hint: 'Shorts, fight style.', action: 'outfit' },
    { id: 'kneeLeft', label: 'Knee Pad (Left)', hint: 'Knee pads come as a pair — switching one switches both.', action: 'toggleKnees' },
    { id: 'kneeRight', label: 'Knee Pad (Right)', hint: 'Knee pads come as a pair — switching one switches both.', action: 'toggleKnees' },
    { id: 'socks', label: 'Socks, Etc.', hint: 'No socks in the wardrobe yet — they arrive with the 2K content pull.', action: 'none' },
    { id: 'kickpads', label: 'Kickpads', hint: 'Padded boots for strikers.', action: 'toggleKickpads' },
    { id: 'boots', label: 'Boots & Shoes', hint: 'What goes on the feet.', action: 'picker' },
];

const OUTFIT_IDS: Record<string, string> = {
    trunks: 'trunks_default',
    tights: 'lower_tights',
    pants: 'lower_pants',
    shorts: 'lower_shorts',
};

// Footwear ids use the 'footwear_' prefix — the save profile's loader only
// picks footwear back up under 'footwear_'/'boots_'/'shoes_' (see layers.ts).
const BOOT_OPTIONS = [
    { id: null as string | null, label: 'None' },
    { id: 'footwear_boots_standard', label: 'Boots' },
    { id: 'footwear_sneakers', label: 'Sneakers' },
    { id: 'footwear_barefoot', label: 'Barefoot' },
];

export function LowerBodyScreen({
    profile,
    onChange,
    onAccept,
}: {
    profile: SuperstarProfile;
    onChange: (patch: ProfilePatch) => void;
    onAccept?: () => void;
}) {
    const [activeId, setActiveId] = useState<LowerBodyRow>('trunks');
    const [status, setStatus] = useState<string>('');

    const items: K2CategoryItem[] = LOWER_ROWS.map((row) => {
        const count = lowerBodyRowCount(profile, row.id);
        return {
            id: row.id,
            label: row.label,
            sublabel: `${count} PART(S)`,
            icon: count > 0 ? 'wrench' : 'plus',
        };
    });

    const activeRow = LOWER_ROWS.find((r) => r.id === activeId) ?? LOWER_ROWS[0];
    const hasKneePads = (profile.accessories ?? []).some((i) => i.ItemID === 'acc_kneepads');
    const hasKickpads = (profile.clothing.footwear ?? []).some((i) => i.ItemID === 'footwear_kickpads');
    const currentBoot =
        (profile.clothing.footwear ?? []).find(
            (i) => i.ItemID !== 'footwear_kickpads' && !i.ItemID.startsWith('socks_'),
        )?.ItemID ?? null;

    const handleSelect = (id: string) => {
        const row = LOWER_ROWS.find((r) => r.id === id)!;
        setActiveId(row.id);

        if (row.action === 'outfit') {
            const itemId = OUTFIT_IDS[row.id];
            onChange({
                clothing: { ...profile.clothing, lowerBody: [makeItem(itemId)] },
            });
            setStatus(`${row.label} on.`);
        } else if (row.action === 'toggleKnees') {
            onChange({ accessories: toggleAccessory(profile.accessories, 'acc_kneepads') });
            setStatus(hasKneePads ? 'Knee pads off.' : 'Knee pads on.');
        } else if (row.action === 'toggleKickpads') {
            onChange({
                clothing: {
                    ...profile.clothing,
                    footwear: hasKickpads
                        ? (profile.clothing.footwear ?? []).filter((i) => i.ItemID !== 'footwear_kickpads')
                        : [...(profile.clothing.footwear ?? []), makeItem('footwear_kickpads')],
                },
            });
            setStatus(hasKickpads ? 'Kickpads off.' : 'Kickpads on.');
        } else {
            setStatus('');
        }
    };

    const pickBoot = (itemId: string | null) => {
        onChange({
            clothing: {
                ...profile.clothing,
                footwear: setSlotItem(profile.clothing.footwear ?? [], itemId, [
                    'footwear_boots_standard',
                    'footwear_sneakers',
                    'footwear_barefoot',
                ]),
            },
        });
        setStatus(itemId ? `${BOOTS_LABEL(itemId)} on.` : 'Feet cleared.');
    };

    return (
        <div className="flex flex-col gap-4">
            <K2CategoryList items={items} activeId={activeId} onSelect={handleSelect} />

            {/* Detail panel for the selected row */}
            <div
                className="p-4"
                style={{ backgroundColor: K2_COLORS.panel, border: `1px solid ${K2_COLORS.panelBorder}` }}
            >
                <div className="text-xs font-black uppercase tracking-widest text-white mb-1">
                    {activeRow.label}
                </div>
                <p className="text-[11px] text-neutral-400 leading-relaxed mb-3">{activeRow.hint}</p>

                {status && (
                    <p className="text-[11px] font-bold text-green-400 mb-3">{status}</p>
                )}

                {activeRow.action === 'picker' ? (
                    <div className="grid grid-cols-2 gap-2">
                        {BOOT_OPTIONS.map((option) => {
                            const isActive =
                                option.id === null ? currentBoot === null : currentBoot === option.id;
                            return (
                                <button
                                    key={option.label}
                                    type="button"
                                    onClick={() => pickBoot(option.id)}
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
                ) : activeRow.action === 'toggleKnees' ? (
                    <p className="text-[11px] text-neutral-300">
                        Knee pads are {hasKneePads ? 'on' : 'off'} — pick the row again to switch them.
                    </p>
                ) : activeRow.action === 'toggleKickpads' ? (
                    <p className="text-[11px] text-neutral-300">
                        Kickpads are {hasKickpads ? 'on' : 'off'} — pick the row again to switch them.
                    </p>
                ) : activeRow.action === 'outfit' ? (
                    <p className="text-[11px] text-neutral-300">
                        {lowerBodyRowCount(profile, activeRow.id) > 0
                            ? 'This outfit is on now.'
                            : 'Pick this row to wear it.'}
                    </p>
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

function BOOTS_LABEL(itemId: string): string {
    const found = BOOT_OPTIONS.find((o) => o.id === itemId);
    return found ? found.label : itemId;
}
