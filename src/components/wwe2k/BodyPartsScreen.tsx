// BodyPartsScreen.tsx — the BODY PARTS screen from the 2K26 screenshot.
//
// Left rows NECK / UPPER ARMS / LOWER ARMS / CHEST / STOMACH, each with its
// "N PART(S)" count, then Bannon's extras: SHOULDERS / HIPS / LEGS /
// LEG LENGTH / HEAD SIZE (the body sliders 2K doesn't show on this screen)
// and MENU POSE (Bannon's menu-screen posing). Pick a row and its slider (or
// the pose picker) appears underneath; ACCEPT saves.
import { useState } from 'react';
import { Check } from 'lucide-react';
import type { SuperstarProfile } from '../../types/character';
import { bodyZonePartCount, type BodyZone } from '../../data/layers';
import { K2CategoryList, type K2CategoryItem } from './K2CategoryList';
import { K2_COLORS } from './k2Theme';

type ProfilePatch = Partial<SuperstarProfile>;

interface BodyRow {
    id: string;
    label: string;
    zone?: BodyZone;
    /** Which body slider this row moves (pose rows have none). */
    slider?: keyof SuperstarProfile['bodySliders'];
    /** Plain-words hint shown under the slider. */
    hint: string;
}

const BODY_ROWS: BodyRow[] = [
    { id: 'neck', label: 'Neck', zone: 'neck', slider: 'neck', hint: 'Thicker or thinner neck.' },
    { id: 'upperArms', label: 'Upper Arms', zone: 'upperArms', slider: 'arms', hint: 'Bigger or smaller upper arms.' },
    { id: 'lowerArms', label: 'Lower Arms', zone: 'lowerArms', slider: 'armLength', hint: 'Longer or shorter forearms.' },
    { id: 'chest', label: 'Chest', zone: 'chest', slider: 'chest', hint: 'Broader or narrower chest.' },
    { id: 'stomach', label: 'Stomach', zone: 'stomach', slider: 'waist', hint: 'Thicker or slimmer waist.' },
    { id: 'shoulders', label: 'Shoulders', zone: 'shoulders', slider: 'shoulders', hint: 'Wider or narrower shoulders. (Bannon extra)' },
    { id: 'hips', label: 'Hips', zone: 'hips', slider: 'hips', hint: 'Wider or narrower hips. (Bannon extra)' },
    { id: 'legs', label: 'Legs', zone: 'legs', slider: 'legs', hint: 'Thicker or thinner legs. (Bannon extra)' },
    { id: 'legLength', label: 'Leg Length', zone: 'legLength', slider: 'legLength', hint: 'Longer or shorter legs. (Bannon extra)' },
    { id: 'head', label: 'Head Size', zone: 'head', slider: 'headSize', hint: 'Bigger or smaller head. (Bannon extra)' },
    { id: 'pose', label: 'Menu Pose', hint: 'How the wrestler stands on the menu screens. (Bannon extra)' },
];

const POSES = [
    { id: 'pose_ready', label: 'Ready' },
    { id: 'pose_idle', label: 'Idle' },
    { id: 'pose_taunt', label: 'Taunt' },
    { id: 'pose_flex', label: 'Flex' },
    { id: 'pose_entrance', label: 'Entrance' },
];

export function BodyPartsScreen({
    profile,
    onChange,
    onAccept,
}: {
    profile: SuperstarProfile;
    onChange: (patch: ProfilePatch) => void;
    onAccept?: () => void;
}) {
    const [activeId, setActiveId] = useState('upperArms');

    const items: K2CategoryItem[] = BODY_ROWS.map((row) => {
        if (row.id === 'pose') {
            return {
                id: row.id,
                label: row.label,
                sublabel: profile.pose.replace('pose_', '').toUpperCase(),
                icon: 'wrench',
            };
        }
        const count = bodyZonePartCount(profile, row.zone!);
        return {
            id: row.id,
            label: row.label,
            sublabel: `${count} PART(S)`,
            icon: count > 0 ? 'wrench' : 'plus',
        };
    });

    const activeRow = BODY_ROWS.find((r) => r.id === activeId) ?? BODY_ROWS[0];
    const sliderValue =
        activeRow.slider !== undefined ? profile.bodySliders[activeRow.slider] ?? 50 : 50;

    return (
        <div className="flex flex-col gap-4">
            <K2CategoryList items={items} activeId={activeId} onSelect={setActiveId} />

            {/* Detail panel for the selected row */}
            <div
                className="p-4"
                style={{ backgroundColor: K2_COLORS.panel, border: `1px solid ${K2_COLORS.panelBorder}` }}
            >
                <div className="flex items-center justify-between mb-1">
                    <span className="text-xs font-black uppercase tracking-widest text-white">
                        {activeRow.label}
                    </span>
                    {activeRow.slider !== undefined && (
                        <span className="text-xs font-mono font-bold text-white">{sliderValue}</span>
                    )}
                </div>
                <p className="text-[11px] text-neutral-400 leading-relaxed mb-3">{activeRow.hint}</p>

                {activeRow.slider !== undefined ? (
                    <input
                        type="range"
                        min="0"
                        max="100"
                        step="1"
                        value={sliderValue}
                        onChange={(e) => {
                            const value = parseInt(e.target.value, 10);
                            onChange({
                                bodySliders: { ...profile.bodySliders, [activeRow.slider!]: value },
                            });
                        }}
                        className="w-full cursor-pointer"
                        style={{ accentColor: K2_COLORS.red }}
                        aria-label={activeRow.label}
                    />
                ) : (
                    <div>
                        <div className="grid grid-cols-3 gap-2">
                            {POSES.map((pose) => (
                                <button
                                    key={pose.id}
                                    type="button"
                                    onClick={() => onChange({ pose: pose.id })}
                                    className="px-2 py-2 text-[11px] font-bold uppercase tracking-wider border transition-colors cursor-pointer"
                                    style={
                                        profile.pose === pose.id
                                            ? { backgroundColor: K2_COLORS.red, borderColor: K2_COLORS.red, color: '#fff' }
                                            : {
                                                  backgroundColor: K2_COLORS.panelDark,
                                                  borderColor: K2_COLORS.panelBorder,
                                                  color: K2_COLORS.muted,
                                              }
                                    }
                                >
                                    {pose.label}
                                </button>
                            ))}
                        </div>
                        <p className="text-[11px] text-neutral-500 leading-relaxed mt-3">
                            Ready is the pose the game knows best. The other poses need the pose
                            pack wired up before they show in the preview.
                        </p>
                    </div>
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
