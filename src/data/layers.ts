// layers.ts — the 2K26 layer-stack model for Bannon's Creation Suite.
//
// The 2K26 numbers (from the teardown): the body gets 40 layers, EACH attire
// gets 60 layers, there are 4 attire slots (Ring 1, Entrance 1, Ring 2,
// Entrance 2), 128 part points total, and 96 uploaded images.
//
// NO CAPS (Mars, 2026-11-21): the image + layer caps are LIFTED in Bannon.
// Layers (body + attire) are uncapped — Infinity, no limit at all. Images
// go to 2,000, the size of 2K26's own image registry (PR #208) — the
// per-wrestler 96 was an artificial cap; the registry itself is the only
// ceiling. The 128 PART cap is NOT a layer/image cap and stays: it counts
// equipped pieces (a shirt, a boot), not artwork.
//
// Plain-language glossary, because 2K uses three different counts:
//  - PARTS: the actual pieces on the wrestler (a shirt, a boot, a mask).
//    One equipped item = one part. Max 128 across the whole wrestler.
//  - LAYERS: the stacked artwork on top of a piece (decals, logos, paint,
//    tattoos). Max 40 on the body, 60 on each attire.
//  - IMAGES: uploaded pictures (logos, custom art) used by the layers.
//    Max 96. Bannon has no image upload yet, so this is 0 for now.
//
// The LayerStack type below is the gap doc's plan: an ordered stack of
// decals/pieces, each with its own colour + placement + opacity, decoupled
// from the body. The helpers bridge a stack to FEquippedItem, the format the
// save profile already stores.
import type { FEquippedItem } from './schemas';
import type { SuperstarProfile } from '../types/character';

// ---------------------------------------------------------------------------
// The 2K26 limits
// ---------------------------------------------------------------------------

/** Layers on the head/body (paint, makeup, scars, tattoos). NO CAP (was 40 in 2K26). */
export const LAYER_MAX_BODY = Infinity;
/** Layers on ONE attire slot (decals, logos, patterns, trim). NO CAP (was 60 in 2K26). */
export const LAYER_MAX_ATTIRE = Infinity;
/** Attire slots: Ring 1, Entrance 1, Ring 2, Entrance 2. */
export const ATTIRE_SLOT_COUNT = 4;
/** Total equipped pieces across the whole wrestler. Unchanged — not a layer/image cap. */
export const PART_POINTS_MAX = 128;
/** Uploaded images/logos across the whole wrestler. 2,000 = 2K26's image-registry size (was 96). */
export const IMAGES_MAX = 2000;

/** Render a counter as "used / max" — or just "used" when the cap is lifted (max is Infinity). */
export function formatCount(used: number, max: number): string {
    return Number.isFinite(max) ? `${used} / ${max}` : `${used}`;
}

// ---------------------------------------------------------------------------
// Attire slots
// ---------------------------------------------------------------------------

export type AttireSlotId = 'ring1' | 'entrance1' | 'ring2' | 'entrance2';

export interface AttireSlot {
    id: AttireSlotId;
    /** "Ring Attire" or "Entrance". */
    label: string;
    kind: 'ring' | 'entrance';
    /** 1 or 2 — the "ATTIRE SLOT 1 / 2" grouping on the Attires screen. */
    slot: 1 | 2;
}

export const ATTIRE_SLOTS: AttireSlot[] = [
    { id: 'ring1', label: 'Ring Attire', kind: 'ring', slot: 1 },
    { id: 'entrance1', label: 'Entrance', kind: 'entrance', slot: 1 },
    { id: 'ring2', label: 'Ring Attire', kind: 'ring', slot: 2 },
    { id: 'entrance2', label: 'Entrance', kind: 'entrance', slot: 2 },
];

// ---------------------------------------------------------------------------
// Layer stack model (the gap doc's plan)
// ---------------------------------------------------------------------------

export type LayerKind = 'decal' | 'piece' | 'pattern' | 'trim' | 'tattoo' | 'paint' | 'logo' | 'text';

export interface LayerStackItem {
    id: string;
    name: string;
    kind: LayerKind;
    /** Hex colour, e.g. '#e31837'. */
    color: string;
    /** Where it sits, in plain words, e.g. 'chest, front, centred'. */
    placement: string;
    /** 0 (invisible) to 1 (solid). */
    opacity: number;
    /** Stack order, bottom = 1. */
    layerOrder: number;
}

export interface LayerStack {
    id: string;
    name: string;
    maxLayers: number;
    /** Ordered bottom (first) to top (last). */
    items: LayerStackItem[];
}

export function createLayerStack(id: string, name: string, maxLayers: number): LayerStack {
    return { id, name, maxLayers, items: [] };
}

/** Add a layer on top. Returns the stack unchanged when it is already full.
 *  Layer stacks are uncapped now (maxLayers Infinity), so this never
 *  rejects — the check stays for any future capped stack. */
export function addLayerToStack(stack: LayerStack, item: Omit<LayerStackItem, 'layerOrder'>): LayerStack {
    if (stack.items.length >= stack.maxLayers) return stack;
    const layerOrder = stack.items.length === 0 ? 1 : Math.max(...stack.items.map((i) => i.layerOrder)) + 1;
    return { ...stack, items: [...stack.items, { ...item, layerOrder }] };
}

/** Remove a layer and close up the order numbers. */
export function removeLayerFromStack(stack: LayerStack, itemId: string): LayerStack {
    const items = stack.items
        .filter((i) => i.id !== itemId)
        .sort((a, b) => a.layerOrder - b.layerOrder)
        .map((item, index) => ({ ...item, layerOrder: index + 1 }));
    return { ...stack, items };
}

/** Move a layer to a new position in the stack (1 = bottom). */
export function moveLayer(stack: LayerStack, itemId: string, newOrder: number): LayerStack {
    const sorted = [...stack.items].sort((a, b) => a.layerOrder - b.layerOrder);
    const from = sorted.findIndex((i) => i.id === itemId);
    if (from < 0) return stack;
    const [moved] = sorted.splice(from, 1);
    const clamped = Math.max(0, Math.min(sorted.length, newOrder - 1));
    sorted.splice(clamped, 0, moved);
    return { ...stack, items: sorted.map((item, index) => ({ ...item, layerOrder: index + 1 })) };
}

function hexToRgb(hex: string): { r: number; g: number; b: number } {
    const clean = hex.replace('#', '');
    const value = parseInt(clean.length === 3 ? clean.split('').map((c) => c + c).join('') : clean, 16);
    if (Number.isNaN(value)) return { r: 1, g: 1, b: 1 };
    return { r: ((value >> 16) & 255) / 255, g: ((value >> 8) & 255) / 255, b: (value & 255) / 255 };
}

/** Bridge a layer stack to the FEquippedItem format the save profile stores. */
export function stackToEquippedItems(stack: LayerStack): FEquippedItem[] {
    return stack.items.map((item) => {
        const { r, g, b } = hexToRgb(item.color);
        return {
            ItemID: item.id,
            LayerOrder: item.layerOrder,
            ColorOverride: { r, g, b, a: 1 },
            Opacity: item.opacity,
        };
    });
}

// ---------------------------------------------------------------------------
// Counting helpers — everything the counters boxes show
// ---------------------------------------------------------------------------

/** ItemID 'none' means "nothing equipped" — it never counts. */
export function isRealItem(item: FEquippedItem | undefined | null): item is FEquippedItem {
    return Boolean(item && item.ItemID && item.ItemID !== 'none');
}

function realItems(items: FEquippedItem[] | undefined): FEquippedItem[] {
    return (items ?? []).filter(isRealItem);
}

/** Parts = equipped pieces. One real item = one part. */
export function countParts(items: FEquippedItem[] | undefined): number {
    return realItems(items).length;
}

/** Layers = stacked artwork items (paint, makeup, decals, logos, tattoos). */
const LAYER_PREFIXES = ['paint_', 'makeup_', 'decal_', 'logo_', 'image_', 'tattoo_'];

export function countLayers(items: FEquippedItem[] | undefined): number {
    return realItems(items).filter((item) => LAYER_PREFIXES.some((p) => item.ItemID.startsWith(p))).length;
}

/** Images = items that are uploaded pictures (logos, custom art). */
const IMAGE_PREFIXES = ['image_', 'logo_', 'decal_'];

export function countImages(items: FEquippedItem[] | undefined): number {
    return realItems(items).filter((item) => IMAGE_PREFIXES.some((p) => item.ItemID.startsWith(p))).length;
}

/** Turn an item id like 'trunks_default' into plain words: 'Trunks Default'. */
export function prettyItemName(itemId: string): string {
    return itemId
        .split('_')
        .filter(Boolean)
        .map((word) => word.charAt(0).toUpperCase() + word.slice(1))
        .join(' ');
}

// ---------------------------------------------------------------------------
// Whole-profile counts
// ---------------------------------------------------------------------------

/** Every equipped item on the wrestler, body and attire together. */
export function allEquippedItems(profile: SuperstarProfile): FEquippedItem[] {
    return [
        ...(profile.face.makeupLayers ?? []),
        ...(profile.face.paintLayers ?? []),
        profile.hair.style,
        profile.hair.facialHair,
        profile.torso.base,
        ...(profile.torso.accessories ?? []),
        ...(profile.masks ?? []),
        ...(profile.clothing.headwear ?? []),
        ...profile.clothing.upperBody,
        ...profile.clothing.lowerBody,
        ...(profile.clothing.footwear ?? []),
        ...(profile.accessories ?? []),
    ].filter(isRealItem);
}

/** Items that live on the body itself (not on an attire). */
export function bodyPartItems(profile: SuperstarProfile): FEquippedItem[] {
    return [
        ...(profile.face.makeupLayers ?? []),
        ...(profile.face.paintLayers ?? []),
        profile.hair.style,
        profile.hair.facialHair,
        profile.torso.base,
        ...(profile.torso.accessories ?? []),
    ].filter(isRealItem);
}

/** Items that live on the attire (clothes, pads, masks, headwear). */
export function attirePartItems(profile: SuperstarProfile): FEquippedItem[] {
    return [
        ...(profile.masks ?? []),
        ...(profile.clothing.headwear ?? []),
        ...profile.clothing.upperBody,
        ...profile.clothing.lowerBody,
        ...(profile.clothing.footwear ?? []),
        ...(profile.accessories ?? []),
    ].filter(isRealItem);
}

/** Total parts across the whole wrestler (the PART(S) counter). */
export function totalParts(profile: SuperstarProfile): number {
    return allEquippedItems(profile).length;
}

/** Total uploaded images across the whole wrestler (the IMAGES counter). */
export function totalImages(profile: SuperstarProfile): number {
    return countImages(allEquippedItems(profile));
}

/**
 * Body layers used (the LAYERS counter on the Body Parts screen — no cap):
 * face paint + makeup + scars + blemishes — the artwork stacked on the body.
 */
export function bodyLayersUsed(profile: SuperstarProfile): number {
    const art = countLayers([...(profile.face.paintLayers ?? []), ...(profile.face.makeupLayers ?? [])]);
    return art + (profile.face.scars?.length ?? 0) + (profile.face.blemishes?.length ?? 0);
}

/** Attire layers used (the LAYERS counter on the Upper/Lower Body screens — no cap). */
export function attireLayersUsed(profile: SuperstarProfile): number {
    return countLayers(attirePartItems(profile));
}

// ---------------------------------------------------------------------------
// Body-part rows (Body Parts screen)
// ---------------------------------------------------------------------------

export type BodyZone =
    | 'neck'
    | 'upperArms'
    | 'lowerArms'
    | 'chest'
    | 'stomach'
    | 'shoulders'
    | 'hips'
    | 'legs'
    | 'legLength'
    | 'head';

/**
 * Each body-part row counts as 1 part when its body slider has been moved off
 * the default, plus any equipped item that belongs to that zone (a necklace
 * on the neck, elbow pads on the arms, the skin base on the chest...).
 */
const BODY_ZONE_MAP: Record<BodyZone, { slider: keyof SuperstarProfile['bodySliders']; def: number; prefixes: string[] }> = {
    neck: { slider: 'neck', def: 50, prefixes: ['acc_necklace'] },
    upperArms: { slider: 'arms', def: 50, prefixes: ['acc_elbowpads'] },
    lowerArms: { slider: 'armLength', def: 0, prefixes: ['acc_wristbands'] },
    chest: { slider: 'chest', def: 50, prefixes: ['skin_', 'torso_acc_'] },
    stomach: { slider: 'waist', def: 50, prefixes: [] },
    shoulders: { slider: 'shoulders', def: 50, prefixes: [] },
    hips: { slider: 'hips', def: 50, prefixes: [] },
    legs: { slider: 'legs', def: 50, prefixes: ['acc_kneepads'] },
    legLength: { slider: 'legLength', def: 0, prefixes: [] },
    head: { slider: 'headSize', def: 50, prefixes: ['acc_glasses', 'headwear_', 'hat_'] },
};

export function bodyZonePartCount(profile: SuperstarProfile, zone: BodyZone): number {
    const map = BODY_ZONE_MAP[zone];
    const sliderValue = profile.bodySliders[map.slider] ?? map.def;
    const morphPart = sliderValue !== map.def ? 1 : 0;
    const items = allEquippedItems(profile).filter((item) =>
        map.prefixes.some((p) => item.ItemID.startsWith(p)),
    ).length;
    return morphPart + items;
}

// ---------------------------------------------------------------------------
// Upper-body rows (Upper Body screen)
// ---------------------------------------------------------------------------

export type UpperBodyRow = 'tops' | 'tops2' | 'jackets' | 'outfits' | 'elbowLeft' | 'elbowRight';

export function upperBodyRowCount(profile: SuperstarProfile, row: UpperBodyRow): number {
    const upper = realItems(profile.clothing.upperBody);
    const hasElbowPads = realItems(profile.accessories).some((i) => i.ItemID === 'acc_elbowpads');
    switch (row) {
        case 'tops':
            return upper.filter((i) => i.ItemID === 'upper_shirt' || i.ItemID.startsWith('shirt_')).length;
        case 'tops2':
            return upper.filter((i) => i.ItemID === 'upper_vest').length;
        case 'jackets':
            return upper.filter((i) => i.ItemID === 'upper_jacket' || i.ItemID.startsWith('jacket_')).length;
        case 'outfits':
            return upper.filter((i) => i.ItemID.startsWith('outfit_')).length;
        // Elbow pads come as a pair, so both elbows show the pad when equipped.
        case 'elbowLeft':
        case 'elbowRight':
            return hasElbowPads ? 1 : 0;
        default:
            return 0;
    }
}

// ---------------------------------------------------------------------------
// Lower-body rows (Lower Body screen)
// ---------------------------------------------------------------------------

export type LowerBodyRow =
    | 'trunks'
    | 'tights'
    | 'pants'
    | 'shorts'
    | 'kneeLeft'
    | 'kneeRight'
    | 'socks'
    | 'kickpads'
    | 'boots';

export function lowerBodyRowCount(profile: SuperstarProfile, row: LowerBodyRow): number {
    const lower = realItems(profile.clothing.lowerBody);
    const feet = realItems(profile.clothing.footwear ?? []);
    const hasKneePads = realItems(profile.accessories).some((i) => i.ItemID === 'acc_kneepads');
    switch (row) {
        case 'trunks':
            return lower.some((i) => i.ItemID === 'trunks_default') ? 1 : 0;
        case 'tights':
            return lower.some((i) => i.ItemID === 'lower_tights') ? 1 : 0;
        case 'pants':
            return lower.some((i) => i.ItemID === 'lower_pants') ? 1 : 0;
        case 'shorts':
            return lower.some((i) => i.ItemID === 'lower_shorts') ? 1 : 0;
        // Knee pads come as a pair, so both knees show the pad when equipped.
        case 'kneeLeft':
        case 'kneeRight':
            return hasKneePads ? 1 : 0;
        case 'socks':
            return feet.filter((i) => i.ItemID.startsWith('socks_')).length;
        case 'kickpads':
            return feet.some((i) => i.ItemID === 'footwear_kickpads') ? 1 : 0;
        case 'boots':
            return feet.filter((i) => i.ItemID !== 'footwear_kickpads' && !i.ItemID.startsWith('socks_')).length;
        default:
            return 0;
    }
}

// ---------------------------------------------------------------------------
// Item editing helpers — the screens use these to change the profile
// ---------------------------------------------------------------------------

/**
 * NOTE on item ids: the save profile's loader only picks footwear back up
 * when the id starts with 'footwear_', 'boots_', or 'shoes_'. New footwear
 * ids MUST use one of those prefixes (the old 'feet_*' ids would be saved
 * but silently dropped on the next load). Same rule elsewhere: headwear
 * needs 'headwear_'/'hat_', masks need 'mask_', accessories need 'acc_'.
 */

/** A plain white, fully visible equipped item, ready to store. */
export function makeItem(itemId: string, layerOrder = 1): FEquippedItem {
    return {
        ItemID: itemId,
        LayerOrder: layerOrder,
        ColorOverride: { r: 1, g: 1, b: 1, a: 1 },
        Opacity: 1,
    };
}

/**
 * Swap one item in a slot list: remove anything matching the given id
 * prefixes, then add the new item (unless itemId is null, which just clears
 * the slot). Other items in the list are left alone, so a shirt and a jacket
 * can sit in the upper-body list together — the 2K layering way.
 */
export function setSlotItem(
    items: FEquippedItem[] | undefined,
    itemId: string | null,
    matchPrefixes: string[],
): FEquippedItem[] {
    const kept = realItems(items).filter(
        (item) => !matchPrefixes.some((p) => item.ItemID.startsWith(p)),
    );
    if (!itemId) return kept;
    return [...kept, makeItem(itemId)];
}

/** Add an accessory if it is missing, remove it if it is there. */
export function toggleAccessory(accessories: FEquippedItem[] | undefined, itemId: string): FEquippedItem[] {
    const list = realItems(accessories);
    if (list.some((i) => i.ItemID === itemId)) {
        return list.filter((i) => i.ItemID !== itemId);
    }
    return [...list, makeItem(itemId)];
}
