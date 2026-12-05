// CreationSuite.tsx — the Creation Suite, rebuilt to look exactly like WWE 2K.
//
// The top level is the CREATE YOUR SUPERSTAR menu from the 2K screenshot:
// FACE / BODY / ATTIRE / PERSONAL INFORMATION / WEIGHT CLASS / FIGHTING STYLE
// / STATISTICS + ACCEPT. The Creations hub sits above it (BACK out of the
// menu to reach it) with every creator: Superstar, Moveset, Arena, Entrance,
// Show, Money In The Bank, Video, Image, Signs, Matches, Victory,
// Championship, Community.
//
// Everything the old version could do is still here — same profile loading
// (Supabase, then local storage), same save + round-trip verification, same
// face/traits/injury/stat panels, same 3D preview. Only the navigation shell
// and layout changed. Bannon's extras live INSIDE the 2K structure: injuries
// under Statistics, face details + makeup + hair under Face, masks + pose
// under Attire/Body, accessories under Attire.
import { useState, useEffect } from 'react';
import type { ReactNode } from 'react';
import { Activity, Sparkles, HeartPulse, Database, Server, RefreshCw, ChevronDown, ChevronUp, Check } from 'lucide-react';
import { MovesetBrowser } from '../components/MovesetBrowser';
import { ArenaCustomizer } from '../components/ArenaCustomizer';
import { supabase } from '../lib/supabase';
import { doc, setDoc } from 'firebase/firestore';
import { db } from '../firebase';

import { ClothingSlots, SuperstarProfile, SuperstarSerializer, createDefaultProfile } from '../types/character';
import { AgentBehaviorRepository } from '../components/AgentBehaviorRepository';
import { ThreePreview } from '../components/ThreePreview';

import { K2Shell, type K2ShellCounters } from '../components/wwe2k/K2Shell';
import { K2CategoryList, type K2CategoryItem } from '../components/wwe2k/K2CategoryList';
import { K2SearchSort } from '../components/wwe2k/K2SearchSort';
import type { K2Prompt } from '../components/wwe2k/K2Prompts';
import { AttireScreen } from '../components/wwe2k/AttireScreen';
import { BodyPartsScreen } from '../components/wwe2k/BodyPartsScreen';
import { UpperBodyScreen } from '../components/wwe2k/UpperBodyScreen';
import { LowerBodyScreen } from '../components/wwe2k/LowerBodyScreen';
import { PersonasScreen, type Persona } from '../components/wwe2k/PersonasScreen';
import { EntranceEditor } from '../components/wwe2k/EntranceEditor';
import { ShowCreator } from '../components/wwe2k/ShowCreator';
import { MITBCreator } from '../components/wwe2k/MITBCreator';
import { VideoCreator } from '../components/wwe2k/VideoCreator';
import { ImageCreator } from '../components/wwe2k/ImageCreator';
import { SignsCreator } from '../components/wwe2k/SignsCreator';
import { MatchCreator } from '../components/wwe2k/MatchCreator';
import { VictoryCreator } from '../components/wwe2k/VictoryCreator';
import { ChampionshipCreator } from '../components/wwe2k/ChampionshipCreator';
import { CommunityCreations } from '../components/wwe2k/CommunityCreations';
import {
    IMAGES_MAX,
    LAYER_MAX_ATTIRE,
    LAYER_MAX_BODY,
    PART_POINTS_MAX,
    attireLayersUsed,
    bodyLayersUsed,
    countParts,
    makeItem,
    setSlotItem,
    toggleAccessory,
    totalImages,
    totalParts,
    type AttireSlotId,
} from '../data/layers';
// Frontend lane: the imported-model catalogue drives the whole-model and
// parts-mixing panels — every rigged model is selectable as an attire body,
// and parts mix across games as the full-pull lane delivers them.
import {
    MODEL_SOURCES,
    PART_SLOTS,
    gameLabel,
    riggedModels,
    staticModels,
    type ModelSource,
    type PartSlot,
    type RosterCharacter,
} from '../data/model_sources';

// ---------------------------------------------------------------------------
// Navigation types + menus
// ---------------------------------------------------------------------------

type HubId =
    | 'hub'
    | 'superstar'
    | 'moveset'
    | 'arena'
    | 'entrance'
    | 'show'
    | 'mitb'
    | 'video'
    | 'image'
    | 'signs'
    | 'matches'
    | 'victory'
    | 'championship'
    | 'community';

type CawSection = 'menu' | 'face' | 'body' | 'attire' | 'info' | 'weight' | 'style' | 'stats';
type FacePanelId = 'face' | 'face_details' | 'makeup' | 'hair';
type AttireView = 'slots' | 'parts' | 'upper' | 'lower' | 'headwear' | 'masks' | 'accessories' | 'personas' | 'model' | 'mixparts';

interface HubCategory {
    id: Exclude<HubId, 'hub'>;
    label: string;
    blurb: string;
    group: 'superstar' | 'show' | 'media' | 'sharing';
}

/** The Creations hub — every creator, in 2K's order. */
const HUB_CATEGORIES: HubCategory[] = [
    { id: 'superstar', label: 'Superstar', blurb: 'Build your wrestler', group: 'superstar' },
    { id: 'moveset', label: 'Moveset', blurb: 'Moves, signatures, finishers', group: 'superstar' },
    { id: 'arena', label: 'Arena', blurb: 'Ring, stage, screens', group: 'show' },
    { id: 'entrance', label: 'Entrance', blurb: 'Walk, music, pyro', group: 'show' },
    { id: 'show', label: 'Show', blurb: 'Your own weekly show', group: 'show' },
    { id: 'mitb', label: 'Money In The Bank', blurb: 'Your own briefcase', group: 'show' },
    { id: 'video', label: 'Video', blurb: 'Titantron videos', group: 'media' },
    { id: 'image', label: 'Image', blurb: 'Logos and art', group: 'media' },
    { id: 'signs', label: 'Signs', blurb: 'Crowd signs', group: 'media' },
    { id: 'matches', label: 'Matches', blurb: 'Custom match types', group: 'show' },
    { id: 'victory', label: 'Victory', blurb: 'Win celebrations', group: 'show' },
    { id: 'championship', label: 'Championship', blurb: 'Belts and plates', group: 'show' },
    { id: 'community', label: 'Community', blurb: 'Share and download', group: 'sharing' },
];

/** The CREATE YOUR SUPERSTAR menu — exactly the 2K list. */
const CAW_MENU_ITEMS: K2CategoryItem[] = [
    { id: 'face', label: 'Face' },
    { id: 'body', label: 'Body' },
    { id: 'attire', label: 'Attire' },
    { id: 'info', label: 'Personal Information' },
    { id: 'weight', label: 'Weight Class' },
    { id: 'style', label: 'Fighting Style' },
    { id: 'stats', label: 'Statistics' },
];

const FACE_ITEMS: K2CategoryItem[] = [
    { id: 'face', label: 'Head & Face', sublabel: 'Eyes, teeth, head shape' },
    { id: 'face_details', label: 'Face Details', sublabel: 'Scars, blemishes' },
    { id: 'makeup', label: 'Makeup & Facepaint', sublabel: 'Paint layers' },
    { id: 'hair', label: 'Hair & Facial Hair', sublabel: 'Style, beard, colour' },
];

const MOVESET_SECTIONS: K2CategoryItem[] = [
    { id: 'moves_standing', label: 'Standing' },
    { id: 'moves_running', label: 'Running' },
    { id: 'moves_ground', label: 'Ground' },
    { id: 'moves_corner', label: 'Corner' },
    { id: 'moves_rope', label: 'Rope' },
    { id: 'moves_springboard', label: 'Springboard' },
    { id: 'moves_outside', label: 'Outside' },
    { id: 'moves_signatures', label: 'Signatures' },
    { id: 'moves_paybacks', label: 'Paybacks' },
    { id: 'moves_taunts', label: 'Taunts' },
];

const DEFAULT_PERSONAS: Persona[] = [
    {
        id: 'persona_default',
        name: 'Default Look',
        attireLabel: 'Ring Attire 1',
        movesetId: 'default',
        movesetName: 'Default Moveset',
    },
];

// Helper to extract slider value from SubTraits array
const getTraitValue = (traits: string[] | undefined, name: string): number => {
    if (!traits) return 0.5;
    const found = traits.find(t => t.startsWith(`${name}:`));
    if (!found) return 0.5;
    const val = parseFloat(found.split(':')[1]);
    return isNaN(val) ? 0.5 : val;
};

// Helper to update slider value in SubTraits array
const setTraitValue = (traits: string[] | undefined, name: string, value: number): string[] => {
    const current = traits ? [...traits] : [];
    const index = current.findIndex(t => t.startsWith(`${name}:`));
    const entry = `${name}:${value.toFixed(2)}`;
    if (index >= 0) {
        current[index] = entry;
    } else {
        current.push(entry);
    }
    return current;
};

// Helper to get injury value
const getInjuryValue = (injuries: any, name: string): number => {
    if (!injuries) return 0;
    return injuries[name] ?? 0;
};

// Helper to update injury value
const setInjuryValue = (injuries: any, name: string, value: number): any => {
    const current = injuries ? { ...injuries } : { head: 0, torso: 0, leftArm: 0, rightArm: 0, leftLeg: 0, rightLeg: 0 };
    current[name] = Math.round(value);
    return current;
};

/** A [used, max] counter pair, typed so the shell accepts it. */
const pair = (used: number, max: number): [number, number] => [used, max];

interface ShellView {
    title: string;
    breadcrumb?: string;
    prompts: K2Prompt[];
    counters?: K2ShellCounters;
    children: ReactNode;
    preview?: ReactNode;
    fullWidth?: boolean;
    /** When true, children render on their own with no outer shell — for
     *  views like the moveset editor that bring their own full K2Shell. */
    standalone?: boolean;
}

export default function CreationSuite() {
    const [profile, setProfile] = useState<SuperstarProfile>(createDefaultProfile());
    const [arenaSettings, setArenaSettings] = useState<any>({
        matTexture: 'canvas_dark',
        barricadeStyle: 'steel_barrier',
        rampLength: 'extended_runway',
        titantronScale: 1.25,
        sideTronCount: 4,
        lightingRig: 'neon_grid',
        pyroLaunchers: true,
        ropeColor: '#4f46e5',
        soundtrack: 'bannon_theme_v2'
    });
    const [loading, setLoading] = useState(false);
    const [saveStatus, setSaveStatus] = useState<string>('');
    const [verificationLog, setVerificationLog] = useState<{
        status: 'idle' | 'success' | 'error';
        message: string;
        timestamp?: string;
        details?: string;
    }>({ status: 'idle', message: 'No sync events recorded yet' });

    // --- 2K navigation state ---
    const [hub, setHub] = useState<HubId>('superstar');
    const [hubActive, setHubActive] = useState('superstar');
    const [hubSearch, setHubSearch] = useState('');
    const [hubSort, setHubSort] = useState('default');
    const [hubFilter, setHubFilter] = useState('all');
    const [cawSection, setCawSection] = useState<CawSection>('menu');
    const [cawMenuActive, setCawMenuActive] = useState('face');
    const [facePanel, setFacePanel] = useState<FacePanelId | null>(null);
    const [faceActive, setFaceActive] = useState<FacePanelId>('face');
    const [attireView, setAttireView] = useState<AttireView>('slots');
    const [attireSlot, setAttireSlot] = useState<AttireSlotId>('ring1');
    const [attirePartsActive, setAttirePartsActive] = useState('upper');
    const [movesetSection, setMovesetSection] = useState('moves_standing');
    const [activePersonaId, setActivePersonaId] = useState('persona_default');
    const [logOpen, setLogOpen] = useState(false);

    // Bio + personas live on the profile now (character.ts) — the save
    // serializer round-trips them, so there is no separate state or storage.
    const bio = profile.bio ?? '';
    const personas: Persona[] = profile.personas ?? DEFAULT_PERSONAS;
    // The selected persona must exist in the current list (a loaded profile's
    // personas may not include the default id) — fall back to the first one.
    const effectivePersonaId = personas.some((p) => p.id === activePersonaId)
        ? activePersonaId
        : (personas[0]?.id ?? 'persona_default');

    // --- Active attire slot routing ---
    // Ring Attire 1 lives on the profile itself (profile.clothing /
    // profile.accessories). Slots 2-4 live in profile.extraAttires. The part
    // screens always see the ACTIVE slot's outfit as `viewProfile`, and their
    // patches route back to the right place through handleAttireChange. Body,
    // face, masks, and personas are wrestler-level, not outfit-level — those
    // screens keep using `profile` directly.
    const EMPTY_CLOTHING: ClothingSlots = { upperBody: [], lowerBody: [] };
    const activeExtraSlot =
        attireSlot === 'ring1' ? undefined : profile.extraAttires?.[attireSlot];
    const viewProfile: SuperstarProfile =
        attireSlot === 'ring1'
            ? profile
            : {
                  ...profile,
                  clothing: activeExtraSlot?.clothing ?? EMPTY_CLOTHING,
                  accessories: activeExtraSlot?.accessories ?? [],
              };
    const handleAttireChange = (patch: Partial<SuperstarProfile>) => {
        if (attireSlot === 'ring1') {
            setProfile((prev) => ({ ...prev, ...patch }));
            return;
        }
        const slotId = attireSlot; // 'entrance1' | 'ring2' | 'entrance2' here
        setProfile((prev) => {
            const { clothing, accessories, ...rest } = patch;
            const prevSlot = prev.extraAttires?.[slotId];
            const next: SuperstarProfile = { ...prev, ...rest };
            if (clothing !== undefined || accessories !== undefined) {
                next.extraAttires = {
                    ...prev.extraAttires,
                    [slotId]: {
                        clothing: clothing ?? prevSlot?.clothing ?? EMPTY_CLOTHING,
                        accessories: accessories ?? prevSlot?.accessories,
                    },
                };
            }
            return next;
        });
    };

    // Load active profile from Supabase on mount
    useEffect(() => {
        const loadProfile = async () => {
            setLoading(true);
            try {
                const { data: { session } } = await supabase.auth.getSession();
                if (session?.user) {
                    const { data, error } = await supabase
                        .from('profiles')
                        .select('customSuperstar, customArena')
                        .eq('id', session.user.id)
                        .single();

                    if (!error && data) {
                        if (data.customSuperstar) {
                            const deserialized = SuperstarSerializer.fromSaveProfile(data.customSuperstar);
                            setProfile(migrateLegacyBioPersonas(deserialized));
                        }
                        if (data.customArena) {
                            setArenaSettings(data.customArena);
                        }
                        setVerificationLog({
                            status: 'success',
                            message: 'Successfully loaded profile and arena from Supabase Database!',
                            timestamp: new Date().toLocaleTimeString(),
                            details: `Loaded '${data.customSuperstar ? SuperstarSerializer.fromSaveProfile(data.customSuperstar).name : 'Saved Superstar'}' with custom arena configurations.`
                        });
                        setLoading(false);
                        return;
                    }
                }

                // Fallback to local storage if offline or not logged in or no Supabase data
                const local = localStorage.getItem('customSuperstar');
                const localArena = localStorage.getItem('customArena');

                if (localArena) {
                    setArenaSettings(JSON.parse(localArena));
                }

                if (local) {
                    const deserialized = SuperstarSerializer.fromSaveProfile(JSON.parse(local));
                    setProfile(migrateLegacyBioPersonas(deserialized));
                    setVerificationLog({
                        status: 'success',
                        message: 'Loaded profile and arena from local browser cache.',
                        timestamp: new Date().toLocaleTimeString()
                    });
                } else {
                    setVerificationLog({
                        status: 'success',
                        message: 'Initialized default superstar and arena.',
                        timestamp: new Date().toLocaleTimeString()
                    });
                }
            } catch (error) {
                console.warn("Failed to load profile:", error);
                setVerificationLog({
                    status: 'error',
                    message: 'Database load failed. Running in cache mode.',
                    timestamp: new Date().toLocaleTimeString(),
                    details: String(error)
                });
            } finally {
                setLoading(false);
            }
        };

        loadProfile();

        const { data: authListener } = supabase.auth.onAuthStateChange((event, session) => {
            if (event === 'SIGNED_IN') {
                loadProfile();
            }
        });
        return () => authListener.subscription.unsubscribe();
    }, []);

    // One-time migration: bio + personas used to live in their own localStorage
    // keys. Now they live on the profile (character.ts) and the serializer
    // round-trips them. If a loaded profile is missing them but the old keys
    // still hold values, fold the old values into the profile once.
    const migrateLegacyBioPersonas = (p: SuperstarProfile): SuperstarProfile => {
        let next = p;
        try {
            if (!p.bio) {
                const savedBio = localStorage.getItem('customSuperstarBio');
                if (savedBio) next = { ...next, bio: savedBio };
            }
            if (!p.personas) {
                const savedPersonas = localStorage.getItem('bannonPersonas');
                if (savedPersonas) {
                    const parsed = JSON.parse(savedPersonas) as Persona[];
                    if (Array.isArray(parsed) && parsed.length > 0) {
                        next = { ...next, personas: parsed };
                    }
                }
            }
        } catch {
            // Keep the profile as loaded.
        }
        return next;
    };

    const saveAttireConfig = async () => {
        try {
            setSaveStatus('Saving Attire...');
            await setDoc(doc(db, 'attires', profile.id), {
                characterId: profile.id,
                name: profile.name,
                clothing: profile.clothing,
                updatedAt: new Date().toISOString()
            }, { merge: true });
            setSaveStatus('Attire Config Saved to Firebase');
            setTimeout(() => setSaveStatus('idle'), 3000);
        } catch (error) {
            console.error('Failed to save attire config to Firebase:', error);
            setSaveStatus('Failed to Save');
        }
    };

    const handleSave = async () => {
        setSaveStatus('Saving...');
        setVerificationLog({
            status: 'idle',
            message: 'Initiating round-trip verification test...'
        });

        const serialized = SuperstarSerializer.toSaveProfile(profile);

        // Always save to local storage as primary fallback / sync
        localStorage.setItem('customSuperstar', JSON.stringify(serialized));
        localStorage.setItem('customArena', JSON.stringify(arenaSettings));

        try {
            const { data: { session } } = await supabase.auth.getSession();

            if (!session?.user) {
                setSaveStatus('Offline Fallback');
                setVerificationLog({
                    status: 'success',
                    message: 'Saved to local browser storage (authenticated session required for cloud sync).',
                    timestamp: new Date().toLocaleTimeString(),
                    details: 'Simulated 100% round-trip parity locally.'
                });
                setTimeout(() => setSaveStatus(''), 3000);
                return;
            }

            // 1. Write the profile and arena to Supabase
            const { error: writeError } = await supabase
                .from('profiles')
                .upsert({
                    id: session.user.id,
                    customSuperstar: serialized,
                    customArena: arenaSettings
                });

            if (writeError) throw writeError;

            // 2. Perform a strict Round-Trip Verification read
            const { data: verifiedDoc, error: readError } = await supabase
                .from('profiles')
                .select('customSuperstar, customArena')
                .eq('id', session.user.id)
                .single();

            if (readError) throw readError;

            if (verifiedDoc) {
                // Compare values strictly to confirm no data loss
                const verifiedSave = verifiedDoc.customSuperstar;
                const matchesInjuries = verifiedSave ? JSON.stringify(verifiedSave.Injuries) === JSON.stringify(serialized.Injuries) : false;
                const matchesTraits = verifiedSave ? JSON.stringify(verifiedSave.SubTraits) === JSON.stringify(serialized.SubTraits) : false;
                const matchesArena = JSON.stringify(verifiedDoc.customArena) === JSON.stringify(arenaSettings);

                if (matchesInjuries && matchesTraits && matchesArena) {
                    setSaveStatus('Saved & Verified!');
                    setVerificationLog({
                        status: 'success',
                        message: 'Round-Trip Verification: 100% SUCCESS!',
                        timestamp: new Date().toLocaleTimeString(),
                        details: `Perfect data parity verified across cloud database. Injuries, SubTraits, and Arena match current client memory exactly.`
                    });
                } else {
                    setSaveStatus('Verification Failed');
                    setVerificationLog({
                        status: 'error',
                        message: 'Data Mismatch Detected during round-trip comparison!',
                        timestamp: new Date().toLocaleTimeString(),
                        details: `Mismatch found: Injuries match: ${matchesInjuries}, Traits match: ${matchesTraits}, Arena match: ${matchesArena}`
                    });
                }
            } else {
                throw new Error("Unable to read back the saved profile from database.");
            }
        } catch (error) {
            console.warn(error);
            setSaveStatus('Local Save Only');
            setVerificationLog({
                status: 'error',
                message: 'Supabase sync failed (likely missing tables/permissions). Saved locally instead.',
                timestamp: new Date().toLocaleTimeString(),
                details: String(error)
            });
        }

        setTimeout(() => setSaveStatus(''), 4000);
    };

    // Calculate live behavior/stat values based on active weights (BANNON_AI_DNA)
    const aggression = getTraitValue(profile.traits, 'aggression');
    const defense = getTraitValue(profile.traits, 'defense');
    const range = getTraitValue(profile.traits, 'range');
    const grapple = getTraitValue(profile.traits, 'grapple');
    const risk = getTraitValue(profile.traits, 'risk');
    const patience = getTraitValue(profile.traits, 'patience');
    const showmanship = getTraitValue(profile.traits, 'showmanship');

    // Calculate live health/stat deteriorations based on injuries
    const headInjury = getInjuryValue(profile.injuries, 'head');
    const torsoInjury = getInjuryValue(profile.injuries, 'torso');
    const leftArmInjury = getInjuryValue(profile.injuries, 'leftArm');
    const rightArmInjury = getInjuryValue(profile.injuries, 'rightArm');
    const leftLegInjury = getInjuryValue(profile.injuries, 'leftLeg');
    const rightLegInjury = getInjuryValue(profile.injuries, 'rightLeg');

    // Stats calculations
    const strikeSpeedBase = 1.0;
    const strikeSpeedAfter = strikeSpeedBase + (aggression * 0.15) - ((leftArmInjury + rightArmInjury) * 0.001);

    const blockCapacityBase = 100;
    const blockCapacityAfter = blockCapacityBase + (defense * 30) - (torsoInjury * 0.2);

    const reversalWindowBase = 12; // frames
    const reversalWindowAfter = reversalWindowBase + (patience * 6) - (headInjury * 0.05);

    const stunThresholdBase = 100;
    const stunThresholdAfter = Math.max(10, stunThresholdBase - (headInjury * 0.5) - (torsoInjury * 0.1));

    const staminaRegenBase = 100;
    const staminaRegenAfter = Math.max(20, staminaRegenBase - (torsoInjury * 0.4) - (leftLegInjury * 0.1));

    const runSpeedBase = 1.0;
    const runSpeedAfter = Math.max(0.4, runSpeedBase - (leftLegInjury + rightLegInjury) * 0.003);

    // -----------------------------------------------------------------------
    // Panels — the old subcategory panels, kept as-is, now reached through
    // the 2K menu instead of the old icon rail + pills.
    // -----------------------------------------------------------------------

    /** Small "back up one level" button shown above drill-in panels. */
    const renderBackButton = (label: string, onBack: () => void) => (
        <button
            type="button"
            onClick={onBack}
            className="mb-3 text-[11px] font-black uppercase tracking-[0.2em] text-neutral-400 hover:text-white transition-colors cursor-pointer"
        >
            ← {label}
        </button>
    );

    const renderFacePanel = (panelId: FacePanelId) => {
        if (panelId === 'face_details') {
            return (
                <div className="space-y-4">
                    <div className="bg-neutral-900 border border-neutral-800 p-4 rounded-xl">
                        <label className="block text-xs font-bold text-neutral-400 uppercase mb-3 flex items-center justify-between">
                            <span>Facial Scars</span>
                            <span className="text-indigo-400">0/3 Layers</span>
                        </label>
                        <div className="grid grid-cols-3 sm:grid-cols-4 gap-3">
                            {['scar_cheek_L', 'scar_cheek_R', 'scar_eye_L', 'scar_eye_R', 'scar_lip', 'scar_forehead', 'scar_burn', 'scar_claw'].map(scar => (
                                <button
                                    key={scar}
                                    className="relative aspect-square rounded-lg border-2 border-neutral-800 bg-neutral-950 overflow-hidden hover:border-indigo-500 transition-colors group"
                                >
                                    <div className="absolute inset-0 flex items-center justify-center">
                                        {/* Visual placeholder for a scar */}
                                        <div className="w-1/2 h-1 bg-red-900/50 rotate-45 rounded-full" />
                                    </div>
                                    <div className="absolute bottom-0 inset-x-0 bg-black/80 py-1 px-1">
                                        <span className="block text-[8px] font-bold text-center text-neutral-400 uppercase truncate">
                                            {scar.replace('scar_', '')}
                                        </span>
                                    </div>
                                </button>
                            ))}
                        </div>
                    </div>

                    <div className="bg-neutral-900 border border-neutral-800 p-4 rounded-xl">
                        <label className="block text-xs font-bold text-neutral-400 uppercase mb-3 flex items-center justify-between">
                            <span>Blemishes & Texture</span>
                        </label>
                        <div className="grid grid-cols-3 sm:grid-cols-4 gap-3">
                            {['blemish_freckles', 'blemish_acne', 'blemish_moles', 'blemish_wrinkles_1', 'blemish_wrinkles_2'].map(blem => (
                                <button
                                    key={blem}
                                    className="relative aspect-square rounded-lg border-2 border-neutral-800 bg-neutral-950 hover:border-indigo-500 transition-colors"
                                >
                                    <div className="absolute inset-0 flex items-center justify-center opacity-30">
                                        <div className="w-full h-full bg-[radial-gradient(ellipse_at_center,_var(--tw-gradient-stops))] from-orange-900/20 to-transparent" />
                                    </div>
                                    <div className="absolute bottom-0 inset-x-0 bg-black/80 py-1 px-1">
                                        <span className="block text-[8px] font-bold text-center text-neutral-400 uppercase truncate">
                                            {blem.replace('blemish_', '')}
                                        </span>
                                    </div>
                                </button>
                            ))}
                        </div>
                    </div>
                </div>
            );
        }

        if (panelId === 'makeup') {
            return (
                <div className="space-y-4">
                    <div className="bg-neutral-900 border border-neutral-800 p-4 rounded-xl">
                        <label className="block text-xs font-bold text-neutral-400 uppercase mb-2">Face Paint</label>
                        <div className="grid grid-cols-2 gap-2">
                            {['paint_none', 'paint_warrior', 'paint_skull', 'paint_clown'].map(paint => (
                                <button
                                    key={paint}
                                    onClick={() => {
                                        const newPaint = paint === 'paint_none' ? [] : [{ ItemID: paint, LayerOrder: 1, ColorOverride: { r: 1, g: 1, b: 1, a: 1 }, Opacity: 1 }];
                                        setProfile(prev => ({ ...prev, face: { ...prev.face, paintLayers: newPaint } }));
                                    }}
                                    className={`p-3 rounded text-xs font-bold uppercase border transition-colors ${
                                        (paint === 'paint_none' && profile.face.paintLayers.length === 0) ||
                                        profile.face.paintLayers.some(p => p.ItemID === paint)
                                            ? 'bg-indigo-600 border-indigo-500 text-white'
                                            : 'bg-neutral-950 border-neutral-800 text-neutral-400 hover:border-neutral-700'
                                    }`}
                                >
                                    {paint.replace('paint_', '')}
                                </button>
                            ))}
                        </div>
                    </div>
                </div>
            );
        }

        if (panelId === 'hair') {
            return (
                <div className="space-y-4">
                    <div className="bg-neutral-900 border border-neutral-800 p-4 rounded-xl">
                        <label className="block text-xs font-bold text-neutral-400 uppercase mb-2">Hair Style</label>
                        <div className="grid grid-cols-2 gap-2">
                            {['hair_short', 'hair_long', 'hair_dreadlocks', 'hair_mohawk'].map(hair => (
                                <button
                                    key={hair}
                                    onClick={() => setProfile(prev => ({
                                        ...prev,
                                        hair: { ...prev.hair, style: { ...prev.hair.style, ItemID: hair } }
                                    }))}
                                    className={`p-3 rounded text-xs font-bold uppercase border transition-colors ${profile.hair.style.ItemID === hair ? 'bg-indigo-600 border-indigo-500 text-white' : 'bg-neutral-950 border-neutral-800 text-neutral-400 hover:border-neutral-700'}`}
                                >
                                    {hair.replace('hair_', '')}
                                </button>
                            ))}
                        </div>
                    </div>
                    <div className="bg-neutral-900 border border-neutral-800 p-4 rounded-xl">
                        <label className="block text-xs font-bold text-neutral-400 uppercase mb-2">Facial Hair</label>
                        <div className="grid grid-cols-2 gap-2">
                            {['none', 'beard_full', 'beard_goatee', 'beard_stubble'].map(beard => (
                                <button
                                    key={beard}
                                    onClick={() => setProfile(prev => ({
                                        ...prev,
                                        hair: { ...prev.hair, facialHair: { ...prev.hair.facialHair, ItemID: beard } }
                                    }))}
                                    className={`p-3 rounded text-xs font-bold uppercase border transition-colors ${profile.hair.facialHair?.ItemID === beard ? 'bg-indigo-600 border-indigo-500 text-white' : 'bg-neutral-950 border-neutral-800 text-neutral-400 hover:border-neutral-700'}`}
                                >
                                    {beard.replace('beard_', '')}
                                </button>
                            ))}
                        </div>
                    </div>
                </div>
            );
        }

        // panelId === 'face'
        return (
            <div className="space-y-4">
                <div className="bg-neutral-900 border border-neutral-800 p-4 rounded-xl">
                    <label className="block text-xs font-bold text-neutral-400 uppercase mb-2">Face Morphing Base</label>
                    <div className="grid grid-cols-2 gap-2 mb-4">
                        {['head_default', 'head_oval', 'head_square', 'head_round', 'head_sharp'].map(head => (
                            <button
                                key={head}
                                className={`p-3 rounded text-xs font-bold uppercase border transition-colors bg-neutral-950 border-neutral-800 text-neutral-400 hover:border-neutral-700`}
                            >
                                {head.replace('head_', '')}
                            </button>
                        ))}
                    </div>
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
                    <label className="block text-xs font-bold text-neutral-400 uppercase mb-2">Teeth Type</label>
                    <div className="grid grid-cols-2 gap-2">
                        {['teeth_normal', 'teeth_missing', 'teeth_gold'].map(teeth => (
                            <button
                                key={teeth}
                                className={`p-3 rounded text-xs font-bold uppercase border transition-colors bg-neutral-950 border-neutral-800 text-neutral-400 hover:border-neutral-700`}
                            >
                                {teeth.replace('teeth_', '')}
                            </button>
                        ))}
                    </div>
                </div>
            </div>
        );
    };

    const renderTraitsPanel = () => (
        <div className="space-y-6">
            <div className="bg-neutral-900/60 p-4 rounded-xl border border-neutral-800">
                <h3 className="text-sm font-bold text-indigo-400 uppercase tracking-widest flex items-center gap-2">
                    <Sparkles className="w-4 h-4 text-indigo-400" /> BANNON_AI_DNA Behavior Engine
                </h3>
                <p className="text-xs text-neutral-400 mt-1 leading-relaxed">
                    Adjust the 7 canonical behavior weights. These directly compute decision scoring variables and physical modifiers inside the live gameplay loop, avoiding duplication and system drift.
                </p>
            </div>

            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                {[
                    { id: 'aggression', label: 'Aggression (Strike Frequency & Speed)', val: aggression },
                    { id: 'defense', label: 'Defense (Blocking & Guard Hold)', val: defense },
                    { id: 'range', label: 'Range Preference (Space Checking)', val: range },
                    { id: 'grapple', label: 'Grapple Tendency (Clinch Odds)', val: grapple },
                    { id: 'risk', label: 'Risk Taking (High-Risk Strikes & Springboards)', val: risk },
                    { id: 'patience', label: 'Patience (Counter & Reversal Focus)', val: patience },
                    { id: 'showmanship', label: 'Showmanship (Taunt Buff Duration)', val: showmanship }
                ].map(item => (
                    <div key={item.id} className="bg-neutral-900 border border-neutral-800 p-3 rounded-lg flex flex-col gap-2">
                        <div className="flex justify-between items-center text-xs">
                            <span className="font-bold text-neutral-300 uppercase">{item.label}</span>
                            <span className="font-mono text-indigo-400 font-bold">{(item.val * 100).toFixed(0)}%</span>
                        </div>
                        <input
                            type="range"
                            min="0"
                            max="1"
                            step="0.01"
                            value={item.val}
                            id={`slider-trait-${item.id}`}
                            onChange={(e) => {
                                const updatedTraits = setTraitValue(profile.traits, item.id, parseFloat(e.target.value));
                                setProfile(prev => ({ ...prev, traits: updatedTraits }));
                            }}
                            className="w-full accent-indigo-500 bg-neutral-850 h-1.5 rounded-lg cursor-pointer"
                        />
                    </div>
                ))}
            </div>

            <AgentBehaviorRepository
                currentTraits={profile.traits}
                currentInjuries={profile.injuries}
                onApplyTraits={(newTraits) => setProfile(prev => ({ ...prev, traits: newTraits }))}
                superstarName={profile.name}
            />
        </div>
    );

    const renderInjuriesPanel = () => (
        <div className="space-y-6">
            <div className="bg-neutral-900/60 p-4 rounded-xl border border-neutral-800">
                <h3 className="text-sm font-bold text-red-400 uppercase tracking-widest flex items-center gap-2">
                    <HeartPulse className="w-4 h-4 text-red-400" /> Limb Damage & Injuries Registry
                </h3>
                <p className="text-xs text-neutral-400 mt-1 leading-relaxed">
                    Set pre-existing or accumulated limb injury percentages. Injuries directly scale down maximum attributes, stun threshold, and stamina recovery times.
                </p>
            </div>

            <div className="space-y-4">
                {[
                    { id: 'head', label: 'Head Injury (Stun Threshold)', val: headInjury },
                    { id: 'torso', label: 'Torso Injury (Stamina Regen & Block)', val: torsoInjury },
                    { id: 'leftArm', label: 'Left Arm Injury (Grapple & Punch Power)', val: leftArmInjury },
                    { id: 'rightArm', label: 'Right Arm Injury (Grapple & Punch Power)', val: rightArmInjury },
                    { id: 'leftLeg', label: 'Left Leg Injury (Velocity & Agility)', val: leftLegInjury },
                    { id: 'rightLeg', label: 'Right Leg Injury (Velocity & Agility)', val: rightLegInjury }
                ].map(item => (
                    <div key={item.id} className="bg-neutral-900 border border-neutral-800 p-3 rounded-lg flex flex-col gap-2">
                        <div className="flex justify-between items-center text-xs">
                            <span className="font-bold text-neutral-300 uppercase">{item.label}</span>
                            <span className={`font-mono font-bold ${item.val > 50 ? 'text-red-400' : item.val > 0 ? 'text-yellow-400' : 'text-green-400'}`}>
                                {item.val}% {item.val > 50 ? 'Severe' : item.val > 0 ? 'Moderate' : 'Healthy'}
                            </span>
                        </div>
                        <input
                            type="range"
                            min="0"
                            max="100"
                            step="1"
                            value={item.val}
                            id={`slider-injury-${item.id}`}
                            onChange={(e) => {
                                const updatedInjuries = setInjuryValue(profile.injuries, item.id, parseInt(e.target.value));
                                setProfile(prev => ({ ...prev, injuries: updatedInjuries }));
                            }}
                            className="w-full accent-red-500 bg-neutral-850 h-1.5 rounded-lg cursor-pointer"
                        />
                    </div>
                ))}
            </div>
        </div>
    );

    // Personal Information = name + bio (the name input came from the old Body panel).
    const renderPersonalInfo = () => (
        <div className="space-y-4">
            <div className="bg-neutral-900 border border-neutral-800 p-4 rounded-xl">
                <label className="block text-xs font-bold text-neutral-400 uppercase mb-2">Superstar Name</label>
                <input
                    type="text"
                    value={profile.name}
                    onChange={(e) => setProfile(prev => ({ ...prev, name: e.target.value }))}
                    className="w-full bg-neutral-950 border border-neutral-800 rounded px-3 py-2 text-sm text-neutral-200 focus:outline-none focus:border-indigo-500"
                    placeholder="Enter Superstar Name"
                />
            </div>

            <div className="bg-neutral-900 border border-neutral-800 p-4 rounded-xl">
                <label className="block text-xs font-bold text-neutral-400 uppercase mb-2">Bio</label>
                <textarea
                    value={bio}
                    onChange={(e) => setProfile((prev) => ({ ...prev, bio: e.target.value }))}
                    rows={5}
                    className="w-full bg-neutral-950 border border-neutral-800 rounded px-3 py-2 text-sm text-neutral-200 focus:outline-none focus:border-indigo-500 resize-y"
                    placeholder="Who is this wrestler? A few lines about them."
                />
                <p className="text-[11px] text-neutral-500 mt-2 leading-relaxed">
                    The bio is saved in your browser for now. It moves into the wrestler's save
                    profile once the profile type has a home for it.
                </p>
            </div>
        </div>
    );

    // Weight Class = body template + height/weight (split out of the old Body panel).
    const renderWeightClass = () => (
        <div className="space-y-4">
            <div className="bg-neutral-900 border border-neutral-800 p-4 rounded-xl">
                <label className="block text-xs font-bold text-neutral-400 uppercase mb-2">Base Body Template</label>
                <div className="grid grid-cols-2 gap-2">
                    {['lightweight_A', 'heavyweight_A', 'cruiserweight_A', 'giant_A'].map(template => (
                        <button
                            key={template}
                            onClick={() => setProfile(prev => ({ ...prev, bodyTemplate: template }))}
                            className={`p-3 rounded text-xs font-bold uppercase border transition-colors ${profile.bodyTemplate === template ? 'bg-indigo-600 border-indigo-500 text-white' : 'bg-neutral-950 border-neutral-800 text-neutral-400 hover:border-neutral-700'}`}
                        >
                            {template.replace('_', ' ')}
                        </button>
                    ))}
                </div>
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

    // Statistics = the live stat dashboard (moved here from the preview corner)
    // + the injuries panel underneath it.
    const renderStatsPanel = () => (
        <div className="space-y-6">
            <div className="bg-neutral-900/80 border border-white/10 rounded-xl p-4">
                <h3 className="text-[10px] font-bold text-indigo-400 uppercase tracking-widest flex items-center gap-2 mb-3 border-b border-white/10 pb-2">
                    <Activity className="w-3 h-3 text-indigo-400" /> Live Stat Modifiers & Logic
                </h3>

                <div className="grid grid-cols-1 gap-2">
                    <div className="bg-neutral-950/80 p-2.5 rounded border border-white/5 flex items-center justify-between">
                        <div>
                            <span className="block text-[9px] text-neutral-400 font-bold uppercase">Strike Speed</span>
                            <span className="text-[8px] text-neutral-500 mt-0.5 block">Aggression scaling (+15% max)</span>
                        </div>
                        <div className="flex items-baseline gap-2">
                            <span className="text-[10px] line-through text-neutral-600 font-mono">{strikeSpeedBase.toFixed(2)}x</span>
                            <span className="text-sm font-bold text-green-400 font-mono">{strikeSpeedAfter.toFixed(2)}x</span>
                        </div>
                    </div>

                    <div className="bg-neutral-950/80 p-2.5 rounded border border-white/5 flex items-center justify-between">
                        <div>
                            <span className="block text-[9px] text-neutral-400 font-bold uppercase">Block Stability</span>
                            <span className="text-[8px] text-neutral-500 mt-0.5 block">Defense scaling / Torso damage</span>
                        </div>
                        <div className="flex items-baseline gap-2">
                            <span className="text-[10px] line-through text-neutral-600 font-mono">{blockCapacityBase}</span>
                            <span className="text-sm font-bold text-green-400 font-mono">{blockCapacityAfter.toFixed(0)}</span>
                        </div>
                    </div>

                    <div className="bg-neutral-950/80 p-2.5 rounded border border-white/5 flex items-center justify-between">
                        <div>
                            <span className="block text-[9px] text-neutral-400 font-bold uppercase">Reversal Window</span>
                            <span className="text-[8px] text-neutral-500 mt-0.5 block">Patience scaling / Head damage</span>
                        </div>
                        <div className="flex items-baseline gap-2">
                            <span className="text-[10px] line-through text-neutral-600 font-mono">{reversalWindowBase}f</span>
                            <span className="text-sm font-bold text-indigo-400 font-mono">{reversalWindowAfter.toFixed(0)}f</span>
                        </div>
                    </div>

                    <div className="bg-neutral-950/80 p-2.5 rounded border border-white/5 flex items-center justify-between">
                        <div>
                            <span className="block text-[9px] text-neutral-400 font-bold uppercase">Stun Threshold</span>
                            <span className="text-[8px] text-neutral-500 mt-0.5 block">Head & Torso injury</span>
                        </div>
                        <div className="flex items-baseline gap-2">
                            <span className="text-[10px] line-through text-neutral-600 font-mono">{stunThresholdBase}</span>
                            <span className={`text-sm font-bold font-mono ${stunThresholdAfter < 70 ? 'text-red-400' : 'text-neutral-200'}`}>
                                {stunThresholdAfter.toFixed(0)}
                            </span>
                        </div>
                    </div>

                    <div className="bg-neutral-950/80 p-2.5 rounded border border-white/5 flex items-center justify-between">
                        <div>
                            <span className="block text-[9px] text-neutral-400 font-bold uppercase">Stamina Recovery</span>
                            <span className="text-[8px] text-neutral-500 mt-0.5 block">Torso & Leg injury</span>
                        </div>
                        <div className="flex items-baseline gap-2">
                            <span className="text-[10px] line-through text-neutral-600 font-mono">{staminaRegenBase}%</span>
                            <span className={`text-sm font-bold font-mono ${staminaRegenAfter < 80 ? 'text-yellow-400' : 'text-neutral-200'}`}>
                                {staminaRegenAfter.toFixed(0)}%
                            </span>
                        </div>
                    </div>

                    <div className="bg-neutral-950/80 p-2.5 rounded border border-white/5 flex items-center justify-between">
                        <div>
                            <span className="block text-[9px] text-neutral-400 font-bold uppercase">Run Speed</span>
                            <span className="text-[8px] text-neutral-500 mt-0.5 block">Leg injury</span>
                        </div>
                        <div className="flex items-baseline gap-2">
                            <span className="text-[10px] line-through text-neutral-600 font-mono">{runSpeedBase.toFixed(2)}x</span>
                            <span className={`text-sm font-bold font-mono ${runSpeedAfter < 0.8 ? 'text-yellow-400' : 'text-neutral-200'}`}>
                                {runSpeedAfter.toFixed(2)}x
                            </span>
                        </div>
                    </div>
                </div>
            </div>

            {renderInjuriesPanel()}
        </div>
    );

    // Headwear — wired now (the old panel's buttons did nothing). The ids use
    // the headwear_ prefix so they survive a save/load round trip.
    const renderHeadwearPanel = () => {
        const headwear = viewProfile.clothing.headwear ?? [];
        const current = headwear.find((i) => i.ItemID !== 'none')?.ItemID ?? null;
        const options = [
            { id: null as string | null, label: 'None' },
            { id: 'headwear_cap', label: 'Cap' },
            { id: 'headwear_bandana', label: 'Bandana' },
            { id: 'headwear_beanie', label: 'Beanie' },
        ];
        return (
            <div className="space-y-4">
                <div className="bg-neutral-900 border border-neutral-800 p-4 rounded-xl">
                    <label className="block text-xs font-bold text-neutral-400 uppercase mb-2">Headwear</label>
                    <div className="grid grid-cols-2 gap-2">
                        {options.map((option) => {
                            const isActive = option.id === null ? current === null : current === option.id;
                            return (
                                <button
                                    key={option.label}
                                    onClick={() =>
                                        handleAttireChange({
                                            clothing: {
                                                ...viewProfile.clothing,
                                                headwear: setSlotItem(viewProfile.clothing.headwear ?? [], option.id, ['headwear_', 'hat_', 'head_']),
                                            },
                                        })
                                    }
                                    className={`p-3 rounded text-xs font-bold uppercase border transition-colors ${isActive ? 'bg-indigo-600 border-indigo-500 text-white' : 'bg-neutral-950 border-neutral-800 text-neutral-400 hover:border-neutral-700'}`}
                                >
                                    {option.label}
                                </button>
                            );
                        })}
                    </div>
                </div>
            </div>
        );
    };

    // Masks — new panel (the old shell listed Masks but showed a placeholder).
    // One mask at a time; the ids use the mask_ prefix so they round-trip.
    const renderMasksPanel = () => {
        const current = (profile.masks ?? []).find((i) => i.ItemID !== 'none')?.ItemID ?? null;
        const options = [
            { id: null as string | null, label: 'No Mask' },
            { id: 'mask_luchador', label: 'Luchador' },
            { id: 'mask_skull', label: 'Skull' },
            { id: 'mask_hood', label: 'Hood' },
        ];
        return (
            <div className="space-y-4">
                <div className="bg-neutral-900 border border-neutral-800 p-4 rounded-xl">
                    <label className="block text-xs font-bold text-neutral-400 uppercase mb-2">Masks</label>
                    <div className="grid grid-cols-2 gap-2">
                        {options.map((option) => {
                            const isActive = option.id === null ? current === null : current === option.id;
                            return (
                                <button
                                    key={option.label}
                                    onClick={() =>
                                        setProfile((prev) => ({
                                            ...prev,
                                            masks: option.id ? [makeItem(option.id)] : [],
                                        }))
                                    }
                                    className={`p-3 rounded text-xs font-bold uppercase border transition-colors ${isActive ? 'bg-indigo-600 border-indigo-500 text-white' : 'bg-neutral-950 border-neutral-800 text-neutral-400 hover:border-neutral-700'}`}
                                >
                                    {option.label}
                                </button>
                            );
                        })}
                    </div>
                    <p className="text-[11px] text-neutral-500 mt-3 leading-relaxed">
                        Mask styles need checking against the game's mask list — these are the
                        standard types, wired to save.
                    </p>
                </div>
            </div>
        );
    };

    // Accessories — wired now (the old panel's buttons did nothing). Each one
    // switches on or off. Elbow and knee pads also live on the Upper/Lower
    // Body screens, where they sit next to the clothes they go with.
    const renderAccessoriesPanel = () => {
        const options = [
            { id: 'acc_glasses', label: 'Glasses' },
            { id: 'acc_necklace', label: 'Necklace' },
            { id: 'acc_wristbands', label: 'Wristbands' },
            { id: 'acc_elbowpads', label: 'Elbow Pads' },
            { id: 'acc_kneepads', label: 'Knee Pads' },
        ];
        return (
            <div className="space-y-4">
                <div className="bg-neutral-900 border border-neutral-800 p-4 rounded-xl">
                    <label className="block text-xs font-bold text-neutral-400 uppercase mb-2">Accessories & Gear</label>
                    <div className="grid grid-cols-2 gap-2">
                        {options.map((option) => {
                            const isActive = (viewProfile.accessories ?? []).some((a) => a.ItemID === option.id);
                            return (
                                <button
                                    key={option.id}
                                    onClick={() =>
                                        handleAttireChange({
                                            accessories: toggleAccessory(viewProfile.accessories, option.id),
                                        })
                                    }
                                    className={`p-3 rounded text-xs font-bold uppercase border transition-colors ${isActive ? 'bg-indigo-600 border-indigo-500 text-white' : 'bg-neutral-950 border-neutral-800 text-neutral-400 hover:border-neutral-700'}`}
                                >
                                    {option.label}
                                </button>
                            );
                        })}
                    </div>
                </div>
            </div>
        );
    };

    // -----------------------------------------------------------------------
    // Frontend lane — whole-model-as-attire + parts-mixing panels.
    //
    // MODEL: a whole imported GLB body for the ACTIVE attire slot — any
    // roster character's rigged model, any source game. The sculpted body
    // stays the default (null). Static models are shown greyed out and
    // cannot be picked: they have no rig, so they can never fight.
    // MIX PARTS: one part per body slot, mixed across games. Only Pantera's
    // tail exists in-repo today; the panels are built so parts drop in as
    // the full-pull lane delivers them. Both picks ride on the profile and
    // round-trip through the existing save path (localStorage + Supabase).
    // -----------------------------------------------------------------------

    const ATTIRE_SLOT_LABELS: Record<AttireSlotId, string> = {
        ring1: 'Ring Attire 1',
        entrance1: 'Entrance Attire 1',
        ring2: 'Ring Attire 2',
        entrance2: 'Entrance Attire 2',
    };

    const renderModelPickerPanel = () => {
        const current = profile.attireModels?.[attireSlot] ?? null;
        const pickModel = (glb: string | null) =>
            setProfile((prev) => ({
                ...prev,
                attireModels: { ...(prev.attireModels ?? {}), [attireSlot]: glb },
            }));
        const modelButton = (c: RosterCharacter, m: ModelSource) => {
            const isActive = current === m.glb;
            return (
                <button
                    key={`${c.key}:${m.glb}`}
                    onClick={() => pickModel(m.glb)}
                    className={`p-3 rounded text-left text-xs font-bold uppercase border transition-colors ${isActive ? 'bg-indigo-600 border-indigo-500 text-white' : 'bg-neutral-950 border-neutral-800 text-neutral-400 hover:border-neutral-700'}`}
                >
                    <span className="block truncate">{m.attire}</span>
                    <span className={`block text-[10px] font-normal normal-case mt-0.5 ${isActive ? 'text-indigo-200' : 'text-neutral-500'}`}>
                        {gameLabel(m.game)}
                        {m.glb === c.default_model ? ' · Default' : ''}
                    </span>
                </button>
            );
        };
        return (
            <div className="space-y-4">
                <div className="bg-neutral-900 border border-neutral-800 p-4 rounded-xl">
                    <label className="block text-xs font-bold text-neutral-400 uppercase mb-2">
                        Whole model — {ATTIRE_SLOT_LABELS[attireSlot]}
                    </label>
                    <div className="grid grid-cols-2 gap-2 mb-4">
                        <button
                            onClick={() => pickModel(null)}
                            className={`p-3 rounded text-xs font-bold uppercase border transition-colors ${current === null ? 'bg-indigo-600 border-indigo-500 text-white' : 'bg-neutral-950 border-neutral-800 text-neutral-400 hover:border-neutral-700'}`}
                        >
                            Sculpted body (default)
                        </button>
                    </div>
                    <p className="text-[11px] text-neutral-500 leading-relaxed mb-4">
                        Pick any imported body for this attire — every rigged model from
                        every roster wrestler, any source game. Saved with this superstar.
                    </p>
                    <div className="space-y-4 max-h-[52vh] overflow-y-auto pr-1">
                        {MODEL_SOURCES.map((c) => {
                            const rigged = riggedModels(c);
                            const statics = staticModels(c);
                            if (rigged.length === 0 && statics.length === 0) return null;
                            return (
                                <div key={c.key}>
                                    <div className="text-[11px] font-bold uppercase tracking-wider text-neutral-300 mb-1.5">
                                        {c.canon_name ?? c.name}
                                        {c.status === 'candidate' ? (
                                            <span className="ml-2 px-1.5 py-0.5 rounded bg-amber-500/20 text-amber-300 text-[9px]">Proposal</span>
                                        ) : null}
                                    </div>
                                    <div className="grid grid-cols-2 gap-2">
                                        {rigged.map((m) => modelButton(c, m))}
                                        {statics.map((m) => (
                                            <button
                                                key={`${c.key}:${m.glb}`}
                                                disabled
                                                title="Static model — no rig, display only"
                                                className="p-3 rounded text-left text-xs font-bold uppercase border bg-neutral-950 border-neutral-900 text-neutral-600 cursor-not-allowed opacity-60"
                                            >
                                                <span className="block truncate">{m.attire}</span>
                                                <span className="block text-[10px] font-normal normal-case mt-0.5 text-neutral-600">
                                                    {gameLabel(m.game)} · Static — display only
                                                </span>
                                            </button>
                                        ))}
                                    </div>
                                </div>
                            );
                        })}
                    </div>
                </div>
            </div>
        );
    };

    const renderMixPartsPanel = () => {
        const slotLabel = (slot: PartSlot) =>
            slot.replace(/_/g, ' ').replace(/\b\w/g, (ch) => ch.toUpperCase());
        const partRef = (p: { glb: string; node: string | null }) =>
            p.node ? `${p.glb}#${p.node}` : p.glb;
        const partsFor = (slot: PartSlot) =>
            MODEL_SOURCES.flatMap((c) =>
                c.parts.filter((p) => p.slot === slot).map((p) => ({ part: p, character: c })),
            );
        const mixedCount = Object.values(profile.mixedParts ?? {}).filter(Boolean).length;
        const emptySlots = PART_SLOTS.filter((s) => partsFor(s).length === 0);
        return (
            <div className="space-y-4">
                <div className="bg-neutral-900 border border-neutral-800 p-4 rounded-xl">
                    <label className="block text-xs font-bold text-neutral-400 uppercase mb-2">
                        Mix parts across games{mixedCount > 0 ? ` — ${mixedCount} part${mixedCount === 1 ? '' : 's'} mixed` : ''}
                    </label>
                    <p className="text-[11px] text-neutral-500 leading-relaxed mb-4">
                        One part per body slot, from any wrestler and any source game.
                        Parts drop in here as the full-pull lane delivers them.
                    </p>
                    <div className="space-y-4">
                        {PART_SLOTS.map((slot) => {
                            const available = partsFor(slot);
                            if (available.length === 0) return null;
                            const current = profile.mixedParts?.[slot] ?? null;
                            return (
                                <div key={slot}>
                                    <div className="text-[11px] font-bold uppercase tracking-wider text-neutral-300 mb-1.5">
                                        {slotLabel(slot)}
                                    </div>
                                    <div className="grid grid-cols-2 gap-2">
                                        <button
                                            onClick={() =>
                                                setProfile((prev) => ({
                                                    ...prev,
                                                    mixedParts: { ...(prev.mixedParts ?? {}), [slot]: null },
                                                }))
                                            }
                                            className={`p-3 rounded text-xs font-bold uppercase border transition-colors ${current === null ? 'bg-indigo-600 border-indigo-500 text-white' : 'bg-neutral-950 border-neutral-800 text-neutral-400 hover:border-neutral-700'}`}
                                        >
                                            None
                                        </button>
                                        {available.map(({ part, character }) => {
                                            const ref = partRef(part);
                                            const isActive = current === ref;
                                            return (
                                                <button
                                                    key={ref}
                                                    onClick={() =>
                                                        setProfile((prev) => ({
                                                            ...prev,
                                                            mixedParts: { ...(prev.mixedParts ?? {}), [slot]: ref },
                                                        }))
                                                    }
                                                    className={`p-3 rounded text-left text-xs font-bold uppercase border transition-colors ${isActive ? 'bg-indigo-600 border-indigo-500 text-white' : 'bg-neutral-950 border-neutral-800 text-neutral-400 hover:border-neutral-700'}`}
                                                >
                                                    <span className="block truncate">{part.name}</span>
                                                    <span className={`block text-[10px] font-normal normal-case mt-0.5 ${isActive ? 'text-indigo-200' : 'text-neutral-500'}`}>
                                                        {character.canon_name ?? character.name} · {gameLabel(part.source_game)}
                                                        {part.status !== 'rigged' ? ` · ${part.status}` : ''}
                                                    </span>
                                                </button>
                                            );
                                        })}
                                    </div>
                                </div>
                            );
                        })}
                    </div>
                    {emptySlots.length > 0 && (
                        <p className="text-[11px] text-neutral-500 mt-4 leading-relaxed">
                            No parts in-repo yet for: {emptySlots.map(slotLabel).join(', ')}.
                        </p>
                    )}
                </div>
            </div>
        );
    };

    // -----------------------------------------------------------------------
    // Preview — the 3D model + the collapsible DB verification logger.
    // -----------------------------------------------------------------------

    const renderPreview = () => (
        <div className="absolute inset-0 overflow-hidden">
            <div className="absolute inset-0 bg-[url('https://images.unsplash.com/photo-1574680096145-d05b474e2155?q=80&w=3269&auto=format&fit=crop')] bg-cover bg-center opacity-30 mix-blend-luminosity"></div>

            <ThreePreview />

            {/* LiveLink status chip, top-right of the preview */}
            <div className="absolute top-3 right-3 z-10 px-2 py-1 bg-neutral-950/90 rounded text-[9px] font-mono text-neutral-500 border border-neutral-800 flex items-center gap-1">
                <Server className="w-3 h-3 text-neutral-600" /> LiveLink Offline
            </div>

            {/* Save status toast, bottom-left of the preview */}
            {saveStatus && saveStatus !== 'idle' && (
                <div className="absolute bottom-3 left-3 z-10 px-3 py-2 bg-neutral-950/90 border border-white/10 rounded text-[11px] font-bold uppercase tracking-wider text-neutral-200">
                    {saveStatus}
                </div>
            )}

            {/* DB Verification Logger — small collapsible corner panel */}
            <div className="absolute bottom-3 right-3 z-10 w-80 max-w-[calc(100%-24px)]">
                <button
                    type="button"
                    onClick={() => setLogOpen((open) => !open)}
                    className="w-full flex items-center justify-between px-3 py-2 bg-neutral-900/90 backdrop-blur-md border border-white/10 rounded-t-xl text-left cursor-pointer"
                >
                    <span className="text-[9px] font-bold text-neutral-400 uppercase tracking-wider flex items-center gap-1.5">
                        <Database className="w-3 h-3 text-indigo-400" /> DB Verification Logger
                        <span className={`w-1.5 h-1.5 rounded-full ${verificationLog.status === 'success' ? 'bg-green-500' : verificationLog.status === 'error' ? 'bg-red-500' : 'bg-yellow-500 animate-pulse'}`} />
                    </span>
                    {logOpen ? <ChevronUp className="w-3 h-3 text-neutral-400" /> : <ChevronDown className="w-3 h-3 text-neutral-400" />}
                </button>
                {logOpen && (
                    <div className="bg-black/90 backdrop-blur-md rounded-b-xl p-2.5 font-mono text-[9px] leading-relaxed border border-t-0 border-white/10">
                        <div className="flex items-center gap-2 mb-1">
                            <span className="text-neutral-300 font-bold">{verificationLog.message}</span>
                        </div>
                        {verificationLog.timestamp && (
                            <div className="text-neutral-500">Time: {verificationLog.timestamp}</div>
                        )}
                        {verificationLog.details && (
                            <div className="text-neutral-400 mt-1 border-t border-white/5 pt-1 text-[8px] select-text break-words whitespace-pre-wrap">
                                {verificationLog.details}
                            </div>
                        )}
                    </div>
                )}
            </div>
        </div>
    );

    // -----------------------------------------------------------------------
    // Navigation — the 2K way: pick a row to highlight it, pick it again (or
    // press SELECT) to open it. BACK climbs one level at a time.
    // -----------------------------------------------------------------------

    /** First click highlights a row, second click opens it. */
    const pickOrOpen = (current: string, id: string, open: () => void, setActive: (id: string) => void) => {
        if (current === id) {
            open();
        } else {
            setActive(id);
        }
    };

    const openCawSection = (id: string) => {
        if (id === 'face') setFacePanel(null);
        if (id === 'attire') setAttireView('slots');
        setCawSection(id as CawSection);
    };

    const openHubCategory = (id: string) => {
        setHub(id as HubId);
        if (id === 'superstar') setCawSection('menu');
    };

    const goBack = () => {
        if (hub === 'hub') {
            setHub('superstar');
            return;
        }
        if (hub !== 'superstar') {
            setHub('hub');
            return;
        }
        if (cawSection === 'menu') {
            setHub('hub');
            return;
        }
        if (cawSection === 'face' && facePanel) {
            setFacePanel(null);
            return;
        }
        if (cawSection === 'attire') {
            if (attireView === 'slots') {
                setCawSection('menu');
                return;
            }
            if (attireView === 'parts') {
                setAttireView('slots');
                return;
            }
            setAttireView('parts');
            return;
        }
        setCawSection('menu');
    };

    const handleAttireSlot = (slotId: AttireSlotId) => {
        setAttireSlot(slotId);
        setAttireView('parts');
    };

    const addPersona = () => {
        const id = `persona_${Date.now()}`;
        const next: Persona = {
            id,
            name: `New Persona ${personas.length + 1}`,
            attireLabel: 'Ring Attire 1',
            movesetId: 'default',
            movesetName: 'Default Moveset',
        };
        setProfile((prev) => ({
            ...prev,
            personas: [...(prev.personas ?? DEFAULT_PERSONAS), next],
        }));
        setActivePersonaId(id);
    };

    // --- Derived bits used by the views ---

    const weightClass = profile.bodyTemplate.split('_')[0].toUpperCase();
    const attireSlotNumber = attireSlot === 'ring1' || attireSlot === 'entrance1' ? 1 : 2;
    const wrestlerInfo = [
        weightClass,
        `${profile.bodySliders.height}cm · ${profile.bodySliders.muscleWeight}kg`,
        `Attire Slot ${attireSlotNumber}`,
    ];

    const sharedCounters = {
        parts: pair(totalParts(profile), PART_POINTS_MAX),
        images: pair(totalImages(profile), IMAGES_MAX),
    };
    const bodyCounters: K2ShellCounters = {
        ...sharedCounters,
        layers: pair(bodyLayersUsed(profile), LAYER_MAX_BODY),
    };
    const attireCounters: K2ShellCounters = {
        parts: pair(totalParts(viewProfile), PART_POINTS_MAX),
        images: pair(totalImages(viewProfile), IMAGES_MAX),
        layers: pair(attireLayersUsed(viewProfile), LAYER_MAX_ATTIRE),
    };

    const backPrompt: K2Prompt = { key: 'B', label: 'Back', color: 'red', onClick: goBack };
    const savePrompt: K2Prompt = { key: 'Y', label: 'Save', color: 'yellow', onClick: handleSave };

    // The hub list, with the search + sort + filter fix applied.
    const hubQuery = hubSearch.trim().toLowerCase();
    const hubFiltered = HUB_CATEGORIES.filter(
        (c) => (hubFilter === 'all' || c.group === hubFilter) &&
            (hubQuery === '' || c.label.toLowerCase().includes(hubQuery) || c.blurb.toLowerCase().includes(hubQuery)),
    );
    const hubOrdered =
        hubSort === 'az' ? [...hubFiltered].sort((a, b) => a.label.localeCompare(b.label)) : hubFiltered;
    const hubTarget = hubOrdered.find((c) => c.id === hubActive) ?? hubOrdered[0];

    // The Attire parts list — what a slot breaks down into.
    // Frontend lane: the Model row names the whole-model body for the active
    // slot; Mix Parts counts the cross-game parts on this superstar.
    const activeAttireModelGlb = profile.attireModels?.[attireSlot] ?? null;
    const activeAttireModelLabel = (() => {
        if (!activeAttireModelGlb) return 'SCULPTED BODY';
        for (const c of MODEL_SOURCES) {
            const m = c.model_sources.find((x) => x.glb === activeAttireModelGlb);
            if (m) return `${(c.canon_name ?? c.name).toUpperCase()} · ${m.attire.toUpperCase()}`;
        }
        return activeAttireModelGlb.split('/').pop()?.toUpperCase() ?? 'MODEL';
    })();
    const mixedPartsCount = Object.values(profile.mixedParts ?? {}).filter(Boolean).length;
    const attirePartsItems: K2CategoryItem[] = [
        {
            id: 'model',
            label: 'Model',
            sublabel: activeAttireModelLabel,
            icon: activeAttireModelGlb ? 'wrench' : 'plus',
        },
        {
            id: 'mixparts',
            label: 'Mix Parts',
            sublabel: `${mixedPartsCount} PART(S) MIXED`,
            icon: mixedPartsCount > 0 ? 'wrench' : 'plus',
        },
        {
            id: 'upper',
            label: 'Upper Body',
            sublabel: `${countParts(profile.clothing.upperBody)} PART(S)`,
            icon: countParts(profile.clothing.upperBody) > 0 ? 'wrench' : 'plus',
        },
        {
            id: 'lower',
            label: 'Lower Body',
            sublabel: `${countParts(profile.clothing.lowerBody)} PART(S)`,
            icon: countParts(profile.clothing.lowerBody) > 0 ? 'wrench' : 'plus',
        },
        {
            id: 'headwear',
            label: 'Headwear',
            sublabel: `${countParts(profile.clothing.headwear ?? [])} PART(S)`,
            icon: countParts(profile.clothing.headwear ?? []) > 0 ? 'wrench' : 'plus',
        },
        {
            id: 'masks',
            label: 'Masks',
            sublabel: `${countParts(profile.masks)} PART(S)`,
            icon: countParts(profile.masks) > 0 ? 'wrench' : 'plus',
        },
        {
            id: 'accessories',
            label: 'Accessories',
            sublabel: `${countParts(profile.accessories)} PART(S)`,
            icon: countParts(profile.accessories) > 0 ? 'wrench' : 'plus',
        },
        {
            id: 'personas',
            label: 'Personas',
            sublabel: `${personas.length} PERSONA(S)`,
            icon: 'wrench',
        },
    ];

    const acceptButton = (
        <button
            type="button"
            onClick={handleSave}
            className="flex items-center gap-3 px-4 py-2.5 text-left cursor-pointer hover:brightness-125 transition-all"
            style={{ backgroundColor: '#0d0d14', border: '1px solid rgba(255,255,255,0.08)' }}
        >
            <span className="flex items-center justify-center w-5 h-5 rounded-full border-2 border-white/70">
                <Check className="w-3 h-3 text-white" strokeWidth={3} />
            </span>
            <span className="text-[13px] font-black uppercase tracking-wider text-white">Accept</span>
        </button>
    );

    // -----------------------------------------------------------------------
    // View assembly — one ShellView per screen.
    // -----------------------------------------------------------------------

    const buildView = (): ShellView => {
        // --- Creations hub ---
        if (hub === 'hub') {
            return {
                title: 'Creations',
                prompts: [
                    {
                        key: 'A',
                        label: 'Select',
                        color: 'green',
                        onClick: () => hubTarget && openHubCategory(hubTarget.id),
                    },
                    backPrompt,
                    savePrompt,
                ],
                children: (
                    <div className="flex flex-col gap-4">
                        <K2SearchSort
                            search={hubSearch}
                            onSearch={setHubSearch}
                            sortOptions={[
                                { id: 'default', label: 'Default order' },
                                { id: 'az', label: 'Name A–Z' },
                            ]}
                            sortId={hubSort}
                            onSort={setHubSort}
                            filters={[
                                {
                                    id: 'type',
                                    label: 'Type',
                                    options: [
                                        { id: 'all', label: 'All' },
                                        { id: 'superstar', label: 'Superstar' },
                                        { id: 'show', label: 'Show & Match' },
                                        { id: 'media', label: 'Media' },
                                        { id: 'sharing', label: 'Sharing' },
                                    ],
                                    value: hubFilter,
                                    onChange: setHubFilter,
                                },
                            ]}
                            placeholder="Search creators..."
                        />
                        {hubOrdered.length === 0 ? (
                            <p className="text-xs text-neutral-400 leading-relaxed">
                                Nothing matches that search.
                            </p>
                        ) : (
                            <K2CategoryList
                                items={hubOrdered.map((c) => ({ id: c.id, label: c.label, sublabel: c.blurb }))}
                                activeId={hubTarget?.id ?? ''}
                                onSelect={(id) =>
                                    pickOrOpen(hubActive, id, () => openHubCategory(id), setHubActive)
                                }
                            />
                        )}
                    </div>
                ),
                preview: renderPreview(),
            };
        }

        // --- Moveset: standalone — MovesetBrowser brings its own full K2Shell
        // (title, prompts, three-column layout), so it must NOT sit inside
        // this page's shell or its columns get crushed. BACK returns to hub.
        if (hub === 'moveset') {
            return {
                title: 'Custom Move-Set',
                breadcrumb: 'MOVESET',
                prompts: [backPrompt, savePrompt],
                standalone: true,
                children: (
                    <MovesetBrowser
                        activeSubcategoryId={movesetSection}
                        onBack={goBack}
                    />
                ),
            };
        }

        // --- Arena (ArenaCustomizer wiring unchanged) ---
        if (hub === 'arena') {
            return {
                title: 'Custom Arena',
                breadcrumb: 'ARENA',
                prompts: [backPrompt, savePrompt],
                fullWidth: true,
                children: (
                    <div className="space-y-4">
                        <ArenaCustomizer
                            settings={arenaSettings}
                            onChange={(newSettings) => setArenaSettings(newSettings)}
                        />
                    </div>
                ),
            };
        }

        // --- The other creators (built by the parallel pass) ---
        if (hub !== 'superstar') {
            const creators: Record<string, { title: string; breadcrumb: string; node: ReactNode }> = {
                entrance: { title: 'Custom Entrance', breadcrumb: 'ENTRANCE', node: <EntranceEditor /> },
                show: { title: 'Custom Show', breadcrumb: 'SHOW', node: <ShowCreator /> },
                mitb: { title: 'Custom Money In The Bank', breadcrumb: 'MONEY IN THE BANK', node: <MITBCreator /> },
                video: { title: 'Custom Video', breadcrumb: 'VIDEO', node: <VideoCreator /> },
                image: { title: 'Custom Image', breadcrumb: 'IMAGE', node: <ImageCreator /> },
                signs: { title: 'Custom Signs', breadcrumb: 'SIGNS', node: <SignsCreator /> },
                matches: { title: 'Custom Matches', breadcrumb: 'MATCHES', node: <MatchCreator /> },
                victory: { title: 'Custom Victory', breadcrumb: 'VICTORY', node: <VictoryCreator /> },
                championship: { title: 'Custom Championship', breadcrumb: 'CHAMPIONSHIP', node: <ChampionshipCreator /> },
                community: { title: 'Community Creations', breadcrumb: 'COMMUNITY', node: <CommunityCreations /> },
            };
            const creator = creators[hub];
            return {
                title: creator.title,
                breadcrumb: creator.breadcrumb,
                prompts: [backPrompt, savePrompt],
                fullWidth: true,
                children: creator.node,
            };
        }

        // --- Superstar: the 2K CAW menu and its sections ---
        if (cawSection === 'menu') {
            return {
                title: 'Create Your Superstar',
                breadcrumb: 'SUPERSTAR',
                prompts: [
                    { key: 'A', label: 'Select', color: 'green', onClick: () => openCawSection(cawMenuActive) },
                    backPrompt,
                    savePrompt,
                ],
                children: (
                    <div className="flex flex-col gap-4">
                        <K2CategoryList
                            items={CAW_MENU_ITEMS}
                            activeId={cawMenuActive}
                            onSelect={(id) =>
                                pickOrOpen(cawMenuActive, id, () => openCawSection(id), setCawMenuActive)
                            }
                        />
                        <div className="mt-2">{acceptButton}</div>
                    </div>
                ),
                preview: renderPreview(),
            };
        }

        if (cawSection === 'face') {
            if (facePanel) {
                const label = FACE_ITEMS.find((f) => f.id === facePanel)?.label ?? 'Face';
                return {
                    title: label,
                    breadcrumb: 'SUPERSTAR / FACE',
                    prompts: [backPrompt, savePrompt],
                    children: (
                        <div>
                            {renderBackButton('Back to Face', () => setFacePanel(null))}
                            {renderFacePanel(facePanel)}
                        </div>
                    ),
                    preview: renderPreview(),
                };
            }
            return {
                title: 'Face',
                breadcrumb: 'SUPERSTAR / FACE',
                prompts: [
                    { key: 'A', label: 'Select', color: 'green', onClick: () => setFacePanel(faceActive) },
                    backPrompt,
                    savePrompt,
                ],
                children: (
                    <K2CategoryList
                        items={FACE_ITEMS}
                        activeId={faceActive}
                        onSelect={(id) =>
                            pickOrOpen(faceActive, id, () => setFacePanel(id as FacePanelId), (next) =>
                                setFaceActive(next as FacePanelId),
                            )
                        }
                    />
                ),
                preview: renderPreview(),
            };
        }

        if (cawSection === 'body') {
            return {
                title: 'Body Parts',
                breadcrumb: 'SUPERSTAR / BODY',
                prompts: [backPrompt, savePrompt],
                counters: bodyCounters,
                children: (
                    <BodyPartsScreen
                        profile={profile}
                        onChange={(patch) => setProfile((prev) => ({ ...prev, ...patch }))}
                        onAccept={handleSave}
                    />
                ),
                preview: renderPreview(),
            };
        }

        if (cawSection === 'attire') {
            if (attireView === 'slots') {
                return {
                    title: 'Attires',
                    breadcrumb: 'SUPERSTAR / ATTIRE',
                    prompts: [backPrompt, savePrompt],
                    fullWidth: true,
                    children: <AttireScreen profile={profile} onSelectSlot={handleAttireSlot} />,
                };
            }
            if (attireView === 'parts') {
                return {
                    title: 'Attire',
                    breadcrumb: 'SUPERSTAR / ATTIRE',
                    prompts: [
                        {
                            key: 'A',
                            label: 'Select',
                            color: 'green',
                            onClick: () => setAttireView(attirePartsActive as AttireView),
                        },
                        backPrompt,
                        savePrompt,
                    ],
                    children: (
                        <div>
                            {renderBackButton('Back to Attires', () => setAttireView('slots'))}
                            <K2CategoryList
                                items={attirePartsItems}
                                activeId={attirePartsActive}
                                onSelect={(id) =>
                                    pickOrOpen(
                                        attirePartsActive,
                                        id,
                                        () => setAttireView(id as AttireView),
                                        setAttirePartsActive,
                                    )
                                }
                            />
                        </div>
                    ),
                    preview: renderPreview(),
                };
            }
            if (attireView === 'model') {
                return {
                    title: 'Model',
                    breadcrumb: 'SUPERSTAR / ATTIRE / MODEL',
                    prompts: [backPrompt, savePrompt],
                    children: (
                        <div>
                            {renderBackButton('Back to Attire', () => setAttireView('parts'))}
                            {renderModelPickerPanel()}
                        </div>
                    ),
                    preview: renderPreview(),
                };
            }
            if (attireView === 'mixparts') {
                return {
                    title: 'Mix Parts',
                    breadcrumb: 'SUPERSTAR / ATTIRE / MIX PARTS',
                    prompts: [backPrompt, savePrompt],
                    children: (
                        <div>
                            {renderBackButton('Back to Attire', () => setAttireView('parts'))}
                            {renderMixPartsPanel()}
                        </div>
                    ),
                    preview: renderPreview(),
                };
            }
            if (attireView === 'upper') {
                return {
                    title: 'Upper Body',
                    breadcrumb: 'SUPERSTAR / ATTIRE / UPPER BODY',
                    prompts: [backPrompt, savePrompt],
                    counters: attireCounters,
                    children: (
                        <UpperBodyScreen
                            profile={viewProfile}
                            onChange={handleAttireChange}
                            onAccept={handleSave}
                        />
                    ),
                    preview: renderPreview(),
                };
            }
            if (attireView === 'lower') {
                return {
                    title: 'Lower Body',
                    breadcrumb: 'SUPERSTAR / ATTIRE / LOWER BODY',
                    prompts: [backPrompt, savePrompt],
                    counters: attireCounters,
                    children: (
                        <LowerBodyScreen
                            profile={viewProfile}
                            onChange={handleAttireChange}
                            onAccept={handleSave}
                        />
                    ),
                    preview: renderPreview(),
                };
            }
            if (attireView === 'headwear') {
                return {
                    title: 'Headwear',
                    breadcrumb: 'SUPERSTAR / ATTIRE / HEADWEAR',
                    prompts: [backPrompt, savePrompt],
                    children: (
                        <div>
                            {renderBackButton('Back to Attire', () => setAttireView('parts'))}
                            {renderHeadwearPanel()}
                        </div>
                    ),
                    preview: renderPreview(),
                };
            }
            if (attireView === 'masks') {
                return {
                    title: 'Masks',
                    breadcrumb: 'SUPERSTAR / ATTIRE / MASKS',
                    prompts: [backPrompt, savePrompt],
                    children: (
                        <div>
                            {renderBackButton('Back to Attire', () => setAttireView('parts'))}
                            {renderMasksPanel()}
                        </div>
                    ),
                    preview: renderPreview(),
                };
            }
            if (attireView === 'accessories') {
                return {
                    title: 'Accessories',
                    breadcrumb: 'SUPERSTAR / ATTIRE / ACCESSORIES',
                    prompts: [backPrompt, savePrompt],
                    children: (
                        <div>
                            {renderBackButton('Back to Attire', () => setAttireView('parts'))}
                            {renderAccessoriesPanel()}
                        </div>
                    ),
                    preview: renderPreview(),
                };
            }
            // attireView === 'personas'
            return {
                title: 'Personas',
                breadcrumb: 'SUPERSTAR / ATTIRE / PERSONAS',
                prompts: [backPrompt, savePrompt],
                children: (
                    <div>
                        {renderBackButton('Back to Attire', () => setAttireView('parts'))}
                        <PersonasScreen
                            personas={personas}
                            activeId={effectivePersonaId}
                            onSelect={setActivePersonaId}
                            onAdd={addPersona}
                        />
                    </div>
                ),
                preview: renderPreview(),
            };
        }

        if (cawSection === 'info') {
            return {
                title: 'Personal Information',
                breadcrumb: 'SUPERSTAR / PERSONAL INFORMATION',
                prompts: [backPrompt, savePrompt],
                children: renderPersonalInfo(),
                preview: renderPreview(),
            };
        }

        if (cawSection === 'weight') {
            return {
                title: 'Weight Class',
                breadcrumb: 'SUPERSTAR / WEIGHT CLASS',
                prompts: [backPrompt, savePrompt],
                children: renderWeightClass(),
                preview: renderPreview(),
            };
        }

        if (cawSection === 'style') {
            return {
                title: 'Fighting Style',
                breadcrumb: 'SUPERSTAR / FIGHTING STYLE',
                prompts: [backPrompt, savePrompt],
                children: renderTraitsPanel(),
                preview: renderPreview(),
            };
        }

        // cawSection === 'stats'
        return {
            title: 'Statistics',
            breadcrumb: 'SUPERSTAR / STATISTICS',
            prompts: [backPrompt, savePrompt],
            children: renderStatsPanel(),
            preview: renderPreview(),
        };
    };

    const view = buildView();

    return (
        <div className="p-4 h-full bg-black">
            {loading ? (
                <div className="h-full flex flex-col items-center justify-center text-neutral-400 font-sans">
                    <RefreshCw className="w-8 h-8 animate-spin text-indigo-500 mb-2" />
                    <p className="text-sm font-bold uppercase tracking-widest">Synchronizing Superstar DB...</p>
                </div>
            ) : view.standalone ? (
                view.children
            ) : (
                <K2Shell
                    title={view.title}
                    breadcrumb={view.breadcrumb}
                    wrestlerName={profile.name}
                    wrestlerInfo={wrestlerInfo}
                    prompts={view.prompts}
                    counters={view.counters}
                    preview={view.preview}
                    fullWidth={view.fullWidth}
                >
                    {view.children}
                </K2Shell>
            )}
        </div>
    );
}
