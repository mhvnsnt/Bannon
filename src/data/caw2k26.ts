// caw2k26.ts — the WWE 2K26 Create-A-Superstar (CAS) system, wired into
// Bannon's Creation Suite.
//
// Source: WWE 2K26 v1.06 (FitGirl), bakedfile01/02 CAK catalogs + the
// extracted CAS subsets on the Oracle VM. The full inventory lives in
// assets/creation/wwe2k26-caw-catalog.json; this module is the typed,
// UI-ready shape of it.
//
// What 2K26's CAS is, in plain words: 54 part tables ("jtables") — one per
// kind of thing you can put on a wrestler (hair, tops, boots, masks, face
// paint, scars...). Each table is a FlatBuffers file (.jsfb) listing every
// part in that category. Around the tables sit the system files: body-morph
// targets for 12 body regions, body-type definitions, face-structure data,
// default archetypes/personas/appearances (male + female), and the part
// category/tag tables.
//
// What this module holds TODAY: the full category taxonomy (all 54, mapped
// onto Bannon's Face / Body / Attire screens), the 12 body-morph regions,
// the 2K26 limits, and the profile-extension types. Part NAMES per category
// come from the jtable decode (tools/caw2k26/decode_jtables.py) as a
// generated caw2k26-parts.ts — until that decode runs, CAW2K26_PARTS is
// empty BY DESIGN. No part names are invented here.
//
// Companion catalogs already in Bannon (build on them, don't redo them):
//   - assets/creation/wmxix-caw-catalog.tsv — WrestleMania XIX, 2,690 parts
//   - assets/creation/nomercy-mesh-pool-index.json — No Mercy, 3,570 entries
// The zone vocabulary below (hair, face, upper, lower, shoes, wrist, knee,
// elbow) is shared across all three catalogs on purpose.

// ---------------------------------------------------------------------------
// Sections — these match CreationSuite.tsx exactly.
// ---------------------------------------------------------------------------

/** Top-level CAW menu sections (CreationSuite CawSection). */
export type Caw2k26Section = 'face' | 'body' | 'attire';

/** Face sub-panels (CreationSuite FacePanelId) + attire sub-views. */
export type Caw2k26View =
    | 'face' // Head & Face
    | 'face_details' // Scars, blemishes
    | 'makeup' // Paint layers
    | 'hair' // Hair & facial hair
    | 'body' // Body Parts screen
    | 'upper' // Upper Body screen
    | 'lower' // Lower Body screen
    | 'headwear'
    | 'masks'
    | 'accessories';

// ---------------------------------------------------------------------------
// Categories — the 54 jtables, mapped onto Bannon.
// ---------------------------------------------------------------------------

export interface Caw2k26Category {
    /** The 2K26 jtable name, e.g. 'HAIR'. This is the stable key. */
    id: string;
    /** Plain-words label for the UI, e.g. 'Hair'. */
    label: string;
    /** Where it lives in Bannon's Creation Suite. */
    section: Caw2k26Section;
    /** Which sub-panel/view inside the section. */
    view: Caw2k26View;
    /** The SuperstarProfile field the part lands in. */
    bannonTarget: string;
    /**
     * Item-id prefix for parts in this category. Follows the save-loader
     * prefix rules in layers.ts: footwear needs footwear_/boots_/shoes_,
     * headwear needs headwear_/hat_, masks need mask_, accessories need acc_.
     * Anything else is saved but silently dropped on the next load.
     */
    idPrefix: string;
    /** Source table size in bytes (expanded, from the CAK catalog). */
    tableBytes: number;
    /** Which CAK the table came from. */
    bakedfile: string;
    /**
     * Part count in this category — null until the jtable decode runs.
     * Never guessed: the catalogs don't carry counts.
     */
    partCount: number | null;
}

/**
 * All 54 2K26 CAS part categories. Order is Bannon's UI order: Face first
 * (head → details → makeup → hair), then Body, then Attire (upper → lower →
 * headwear → masks → accessories).
 */
export const CAW2K26_CATEGORIES: Caw2k26Category[] = [
    // --- Face: Head & Face ---
    { id: 'HEAD_TYPE', label: 'Head Shape', section: 'face', view: 'face', bannonTarget: 'face.headShape', idPrefix: 'head_2k26_', tableBytes: 37760, bakedfile: 'bakedfile01', partCount: null },
    { id: 'HEAD_OTHER', label: 'Head (Other)', section: 'face', view: 'face', bannonTarget: 'face.headOther', idPrefix: 'head_2k26_', tableBytes: 467336, bakedfile: 'bakedfile02', partCount: null },
    { id: 'EYE', label: 'Eyes', section: 'face', view: 'face', bannonTarget: 'face.eyes', idPrefix: 'eye_2k26_', tableBytes: 58568, bakedfile: 'bakedfile02', partCount: null },
    { id: 'EYEBROW', label: 'Eyebrows', section: 'face', view: 'face', bannonTarget: 'face.eyebrows', idPrefix: 'brow_2k26_', tableBytes: 81968, bakedfile: 'bakedfile02', partCount: null },
    { id: 'EYELASHE', label: 'Eyelashes', section: 'face', view: 'face', bannonTarget: 'face.eyelashes', idPrefix: 'lash_2k26_', tableBytes: 19888, bakedfile: 'bakedfile02', partCount: null },
    { id: 'LIP', label: 'Lips', section: 'face', view: 'face', bannonTarget: 'face.lips', idPrefix: 'lip_2k26_', tableBytes: 27824, bakedfile: 'bakedfile02', partCount: null },
    { id: 'TEETH', label: 'Teeth', section: 'face', view: 'face', bannonTarget: 'face.teeth', idPrefix: 'teeth_2k26_', tableBytes: 31592, bakedfile: 'bakedfile02', partCount: null },
    // --- Face: Face Details ---
    { id: 'HEAD_BLEMISHES', label: 'Blemishes', section: 'face', view: 'face_details', bannonTarget: 'face.blemishes', idPrefix: 'blemish_2k26_', tableBytes: 89272, bakedfile: 'bakedfile02', partCount: null },
    { id: 'HEADWRINKLE', label: 'Wrinkles', section: 'face', view: 'face_details', bannonTarget: 'face.blemishes', idPrefix: 'blemish_2k26_', tableBytes: 56408, bakedfile: 'bakedfile02', partCount: null },
    { id: 'MARKS_SCARS', label: 'Marks & Scars', section: 'face', view: 'face_details', bannonTarget: 'face.scars', idPrefix: 'scar_2k26_', tableBytes: 24560, bakedfile: 'bakedfile02', partCount: null },
    { id: 'SCARS', label: 'Scars', section: 'face', view: 'face_details', bannonTarget: 'face.scars', idPrefix: 'scar_2k26_', tableBytes: 12792, bakedfile: 'bakedfile02', partCount: null },
    // --- Face: Makeup & Facepaint ---
    { id: 'FACE_PAINT', label: 'Face Paint', section: 'face', view: 'makeup', bannonTarget: 'face.paintLayers', idPrefix: 'paint_2k26_', tableBytes: 217232, bakedfile: 'bakedfile02', partCount: null },
    { id: 'MAKE_UP', label: 'Makeup', section: 'face', view: 'makeup', bannonTarget: 'face.makeupLayers', idPrefix: 'makeup_2k26_', tableBytes: 51064, bakedfile: 'bakedfile02', partCount: null },
    // --- Face: Hair & Facial Hair ---
    { id: 'HAIR', label: 'Hair', section: 'face', view: 'hair', bannonTarget: 'hair.style', idPrefix: 'hair_2k26_', tableBytes: 646128, bakedfile: 'bakedfile02', partCount: null },
    { id: 'HAIR_SHAVE_DESIGNS', label: 'Shave Designs', section: 'face', view: 'hair', bannonTarget: 'hair.shaveDesign', idPrefix: 'hair_2k26_', tableBytes: 55592, bakedfile: 'bakedfile02', partCount: null },
    { id: 'GOATEE', label: 'Goatee', section: 'face', view: 'hair', bannonTarget: 'hair.facialHair', idPrefix: 'beard_2k26_', tableBytes: 46224, bakedfile: 'bakedfile02', partCount: null },
    { id: 'MUSTACHE', label: 'Mustache', section: 'face', view: 'hair', bannonTarget: 'hair.facialHair', idPrefix: 'beard_2k26_', tableBytes: 37368, bakedfile: 'bakedfile02', partCount: null },
    { id: 'SIDEBURNS', label: 'Sideburns', section: 'face', view: 'hair', bannonTarget: 'hair.facialHair', idPrefix: 'beard_2k26_', tableBytes: 22296, bakedfile: 'bakedfile02', partCount: null },
    // --- Body ---
    { id: 'BODY_TYPE', label: 'Body Type', section: 'body', view: 'body', bannonTarget: 'bodyTemplate', idPrefix: 'body_2k26_', tableBytes: 124896, bakedfile: 'bakedfile01', partCount: null },
    { id: 'SkinColors', label: 'Skin Colour', section: 'body', view: 'body', bannonTarget: 'torso.base', idPrefix: 'skin_2k26_', tableBytes: 76744, bakedfile: 'bakedfile01', partCount: null },
    { id: 'CASTextures', label: 'Skin Texture', section: 'body', view: 'body', bannonTarget: 'torso.base', idPrefix: 'skin_2k26_', tableBytes: 1148, bakedfile: 'bakedfile01', partCount: null },
    { id: 'BODY_HAIR_ARM', label: 'Arm Hair', section: 'body', view: 'body', bannonTarget: 'bodyDetail.hairArm', idPrefix: 'bodyhair_2k26_', tableBytes: 17528, bakedfile: 'bakedfile02', partCount: null },
    { id: 'BODY_HAIR_BACK', label: 'Back Hair', section: 'body', view: 'body', bannonTarget: 'bodyDetail.hairBack', idPrefix: 'bodyhair_2k26_', tableBytes: 15888, bakedfile: 'bakedfile02', partCount: null },
    { id: 'BODY_HAIR_FRONT', label: 'Chest Hair', section: 'body', view: 'body', bannonTarget: 'bodyDetail.hairFront', idPrefix: 'bodyhair_2k26_', tableBytes: 20808, bakedfile: 'bakedfile02', partCount: null },
    { id: 'BODY_HAIR_LEG', label: 'Leg Hair', section: 'body', view: 'body', bannonTarget: 'bodyDetail.hairLeg', idPrefix: 'bodyhair_2k26_', tableBytes: 3144, bakedfile: 'bakedfile02', partCount: null },
    { id: 'BODY_PAINT_ARM', label: 'Arm Paint', section: 'body', view: 'body', bannonTarget: 'bodyArt.paintArm', idPrefix: 'paint_2k26_', tableBytes: 80880, bakedfile: 'bakedfile02', partCount: null },
    { id: 'BODY_PAINT_BACK', label: 'Back Paint', section: 'body', view: 'body', bannonTarget: 'bodyArt.paintBack', idPrefix: 'paint_2k26_', tableBytes: 27984, bakedfile: 'bakedfile02', partCount: null },
    { id: 'BODY_PAINT_FRONT', label: 'Chest Paint', section: 'body', view: 'body', bannonTarget: 'bodyArt.paintFront', idPrefix: 'paint_2k26_', tableBytes: 20736, bakedfile: 'bakedfile02', partCount: null },
    { id: 'BODY_PAINT_LEG', label: 'Leg Paint', section: 'body', view: 'body', bannonTarget: 'bodyArt.paintLeg', idPrefix: 'paint_2k26_', tableBytes: 51840, bakedfile: 'bakedfile02', partCount: null },
    { id: 'BODY_VEIN', label: 'Veins', section: 'body', view: 'body', bannonTarget: 'bodyDetail.veins', idPrefix: 'vein_2k26_', tableBytes: 22192, bakedfile: 'bakedfile02', partCount: null },
    // --- Attire: Upper Body ---
    { id: 'TOPS', label: 'Tops', section: 'attire', view: 'upper', bannonTarget: 'clothing.upperBody', idPrefix: 'shirt_2k26_', tableBytes: 915008, bakedfile: 'bakedfile02', partCount: null },
    { id: 'JACKETS', label: 'Jackets', section: 'attire', view: 'upper', bannonTarget: 'clothing.upperBody', idPrefix: 'jacket_2k26_', tableBytes: 1134776, bakedfile: 'bakedfile02', partCount: null },
    { id: 'OUTFITS', label: 'Outfits', section: 'attire', view: 'upper', bannonTarget: 'clothing.upperBody', idPrefix: 'outfit_2k26_', tableBytes: 375832, bakedfile: 'bakedfile02', partCount: null },
    { id: 'COMBINATION', label: 'Combinations', section: 'attire', view: 'upper', bannonTarget: 'clothing.upperBody+lowerBody', idPrefix: 'outfit_2k26_', tableBytes: 147328, bakedfile: 'bakedfile02', partCount: null },
    { id: 'BRASSIERE', label: 'Brassiere', section: 'attire', view: 'upper', bannonTarget: 'clothing.upperBody', idPrefix: 'shirt_2k26_', tableBytes: 239456, bakedfile: 'bakedfile02', partCount: null },
    { id: 'ELBOW_PADS', label: 'Elbow Pads', section: 'attire', view: 'upper', bannonTarget: 'accessories', idPrefix: 'acc_elbowpads_2k26_', tableBytes: 317856, bakedfile: 'bakedfile02', partCount: null },
    { id: 'WRIST', label: 'Wristbands', section: 'attire', view: 'upper', bannonTarget: 'accessories', idPrefix: 'acc_wristbands_2k26_', tableBytes: 762648, bakedfile: 'bakedfile02', partCount: null },
    { id: 'ARM_ACCESSORY', label: 'Arm Accessories', section: 'attire', view: 'upper', bannonTarget: 'accessories', idPrefix: 'acc_2k26_', tableBytes: 766688, bakedfile: 'bakedfile02', partCount: null },
    { id: 'UPPER_ACCESSORY', label: 'Upper Accessories', section: 'attire', view: 'upper', bannonTarget: 'accessories', idPrefix: 'acc_2k26_', tableBytes: 435056, bakedfile: 'bakedfile02', partCount: null },
    // --- Attire: Lower Body ---
    { id: 'BOTTOMS', label: 'Bottoms', section: 'attire', view: 'lower', bannonTarget: 'clothing.lowerBody', idPrefix: 'lower_2k26_', tableBytes: 816624, bakedfile: 'bakedfile02', partCount: null },
    { id: 'TIGHTS', label: 'Tights', section: 'attire', view: 'lower', bannonTarget: 'clothing.lowerBody', idPrefix: 'lower_tights_2k26_', tableBytes: 523696, bakedfile: 'bakedfile02', partCount: null },
    { id: 'UNDERWEAR', label: 'Underwear', section: 'attire', view: 'lower', bannonTarget: 'clothing.lowerBody', idPrefix: 'lower_2k26_', tableBytes: 376888, bakedfile: 'bakedfile02', partCount: null },
    { id: 'UNDERWEAR_DESIGN', label: 'Underwear Designs', section: 'attire', view: 'lower', bannonTarget: 'clothing.lowerBody', idPrefix: 'lower_2k26_', tableBytes: 11888, bakedfile: 'bakedfile02', partCount: null },
    { id: 'KNEE_PADS', label: 'Knee Pads', section: 'attire', view: 'lower', bannonTarget: 'accessories', idPrefix: 'acc_kneepads_2k26_', tableBytes: 720800, bakedfile: 'bakedfile02', partCount: null },
    { id: 'KICKPADS', label: 'Kickpads', section: 'attire', view: 'lower', bannonTarget: 'clothing.footwear', idPrefix: 'footwear_kickpads_2k26_', tableBytes: 41864, bakedfile: 'bakedfile02', partCount: null },
    { id: 'SOCKS', label: 'Socks', section: 'attire', view: 'lower', bannonTarget: 'clothing.footwear', idPrefix: 'socks_2k26_', tableBytes: 98888, bakedfile: 'bakedfile02', partCount: null },
    { id: 'SHOES', label: 'Shoes & Boots', section: 'attire', view: 'lower', bannonTarget: 'clothing.footwear', idPrefix: 'shoes_2k26_', tableBytes: 1444104, bakedfile: 'bakedfile02', partCount: null },
    // --- Attire: Headwear ---
    { id: 'CAP_HATS', label: 'Caps & Hats', section: 'attire', view: 'headwear', bannonTarget: 'clothing.headwear', idPrefix: 'headwear_2k26_', tableBytes: 290544, bakedfile: 'bakedfile02', partCount: null },
    { id: 'HORN', label: 'Horns', section: 'attire', view: 'headwear', bannonTarget: 'clothing.headwear', idPrefix: 'headwear_2k26_', tableBytes: 23584, bakedfile: 'bakedfile02', partCount: null },
    // --- Attire: Masks ---
    { id: 'MASK', label: 'Masks', section: 'attire', view: 'masks', bannonTarget: 'masks', idPrefix: 'mask_2k26_', tableBytes: 254456, bakedfile: 'bakedfile02', partCount: null },
    { id: 'MASK_DESIGN', label: 'Mask Designs', section: 'attire', view: 'masks', bannonTarget: 'masks', idPrefix: 'mask_2k26_', tableBytes: 40240, bakedfile: 'bakedfile02', partCount: null },
    // --- Attire: Accessories ---
    { id: 'GLASSES', label: 'Glasses', section: 'attire', view: 'accessories', bannonTarget: 'accessories', idPrefix: 'acc_glasses_2k26_', tableBytes: 173568, bakedfile: 'bakedfile02', partCount: null },
    { id: 'PIERCE', label: 'Piercings', section: 'attire', view: 'accessories', bannonTarget: 'accessories', idPrefix: 'acc_2k26_', tableBytes: 262136, bakedfile: 'bakedfile02', partCount: null },
    { id: 'BELT', label: 'Belts', section: 'attire', view: 'accessories', bannonTarget: 'accessories', idPrefix: 'acc_belt_2k26_', tableBytes: 194288, bakedfile: 'bakedfile02', partCount: null },
];

export const CAW2K26_CATEGORY_COUNT = CAW2K26_CATEGORIES.length; // 54

export function caw2k26Category(id: string): Caw2k26Category | undefined {
    return CAW2K26_CATEGORIES.find((c) => c.id === id);
}

export function caw2k26CategoriesForSection(section: Caw2k26Section): Caw2k26Category[] {
    return CAW2K26_CATEGORIES.filter((c) => c.section === section);
}

export function caw2k26CategoriesForView(view: Caw2k26View): Caw2k26Category[] {
    return CAW2K26_CATEGORIES.filter((c) => c.view === view);
}

// ---------------------------------------------------------------------------
// Parts — filled by the jtable decode (caw2k26-parts.ts, generated).
// ---------------------------------------------------------------------------

export interface Caw2k26Part {
    /** Bannon item id, e.g. 'hair_2k26_long_wavy_03'. Built from the
     *  category's idPrefix + a slug of the 2K26 part name. */
    itemId: string;
    /** Display name from the 2K26 table (kept verbatim). */
    name: string;
    /** The jtable this part came from. */
    category: string;
    /** The 2K26 part id, when the table carries one. */
    partId?: number | string;
    /** Gender lock from the table, when present: 'male' | 'female' | both. */
    gender?: 'male' | 'female' | 'both';
    /** 2K26 tags, when the table carries them. */
    tags?: string[];
}

/**
 * Every decoded 2K26 part, all categories. EMPTY until the jtable decode
 * runs (tools/caw2k26/decode_jtables.py --emit-ts) and the generated
 * caw2k26-parts.ts replaces this placeholder. The UI must treat an empty
 * list as "not decoded yet", never as "this category has no parts".
 */
export const CAW2K26_PARTS: Caw2k26Part[] = [];

export function caw2k26PartsForCategory(category: string): Caw2k26Part[] {
    return CAW2K26_PARTS.filter((p) => p.category === category);
}

/** True once the decode has landed and parts exist for this category. */
export function caw2k26CategoryReady(category: string): boolean {
    return caw2k26PartsForCategory(category).length > 0;
}

// ---------------------------------------------------------------------------
// Body morphing — 2K26's 12 morph regions (bakedfile01 CAS/Body_Morph/).
// Each region ships a _00000 (min) and _10000 (max) target file.
// ---------------------------------------------------------------------------

export interface Caw2k26MorphRegion {
    /** The 2K26 region name, e.g. 'Arms_Upper'. */
    region: string;
    /** Plain-words label. */
    label: string;
    /**
     * Bannon bodySliders key, or a NEW: key when Bannon has no slider for
     * this region yet. 2K26 splits upper/lower arms and legs; Bannon has
     * one arm slider and one leg slider plus lengths — the splits land as
     * new sliders (see docs/2K26-CAW.md).
     */
    bannonSlider: string;
}

export const CAW2K26_MORPH_REGIONS: Caw2k26MorphRegion[] = [
    { region: 'Neck', label: 'Neck', bannonSlider: 'neck' },
    { region: 'Shoulders', label: 'Shoulders', bannonSlider: 'shoulders' },
    { region: 'Chest', label: 'Chest', bannonSlider: 'chest' },
    { region: 'Stomach', label: 'Stomach', bannonSlider: 'waist' },
    { region: 'Back', label: 'Back', bannonSlider: 'NEW:back' },
    { region: 'Buttocks', label: 'Buttocks', bannonSlider: 'NEW:buttocks' },
    { region: 'Arms', label: 'Arms', bannonSlider: 'arms' },
    { region: 'Arms_Upper', label: 'Upper Arms', bannonSlider: 'NEW:armsUpper' },
    { region: 'Arms_Lower', label: 'Lower Arms', bannonSlider: 'NEW:armsLower' },
    { region: 'Legs', label: 'Legs', bannonSlider: 'legs' },
    { region: 'Legs_Upper', label: 'Upper Legs', bannonSlider: 'NEW:legsUpper' },
    { region: 'Legs_Lower', label: 'Lower Legs', bannonSlider: 'NEW:legsLower' },
];

// ---------------------------------------------------------------------------
// 2K26 limits — from 2K's official Ringside Report (Universe and Creations).
// layers.ts already carries the layer numbers; these are the rest.
// ---------------------------------------------------------------------------

/** Created-superstar save slots in 2K26 (doubled from 100 in 2K25). */
export const CAW2K26_SAVE_SLOTS = 200;
/** Body-type templates 2K26 ships as starting points ("40+"). */
export const CAW2K26_BODY_TEMPLATES = '40+';
/** 2K26's two-tone hair colour blending (two colours + blend position +
 *  sharpness). Bannon's hair colour is a single colour today. */
export const CAW2K26_TWO_TONE_HAIR = true;
/** Create-An-Image slots in 2K26 (doubled from 1,000). */
export const CAW2K26_IMAGE_SLOTS = 2000;

// ---------------------------------------------------------------------------
// Profile extensions — new OPTIONAL fields for SuperstarProfile
// (src/types/character.ts). All optional so old saves keep loading.
// The serializer round-trips them once added; nothing here breaks a save
// that doesn't have them.
// ---------------------------------------------------------------------------

/** Body-hair + vein detail, from the BODY_HAIR_* and BODY_VEIN tables. */
export interface Caw2k26BodyDetail {
    hairArm?: string;
    hairBack?: string;
    hairFront?: string;
    hairLeg?: string;
    veins?: string;
}

/** Body-paint layers, from the BODY_PAINT_* tables. These count as BODY
 *  layers (out of 40) alongside face paint — see layers.ts bodyLayersUsed. */
export interface Caw2k26BodyArt {
    paintArm?: string[];
    paintBack?: string[];
    paintFront?: string[];
    paintLeg?: string[];
}

/** Face extras 2K26 has that Bannon's face type doesn't yet. */
export interface Caw2k26FaceExtras {
    eyebrows?: string;
    eyelashes?: string;
    lips?: string;
    headShape?: string;
    headOther?: string;
}

/** Hair extras: shave designs carved into the head (2K26 HAIR_SHAVE_DESIGNS)
 *  and the two-tone colour blend. */
export interface Caw2k26HairExtras {
    shaveDesign?: string;
    /** Two-tone blend: second colour + where the blend sits (0–1) + how
     *  sharp the blend line is (0–1). */
    twoTone?: { color2: string; blendPosition: number; sharpness: number };
}

/**
 * The whole 2K26 block, hung off the profile as `profile.caw2k26`.
 * One optional field — the profile type gains a single `caw2k26?` member.
 */
export interface Caw2k26ProfileBlock {
    bodyDetail?: Caw2k26BodyDetail;
    bodyArt?: Caw2k26BodyArt;
    faceExtras?: Caw2k26FaceExtras;
    hairExtras?: Caw2k26HairExtras;
    /** The 2K26 archetype this CAW started from (Male/FemaleSuperstarArchetypes). */
    archetype?: string;
    /** The 2K26 persona template (Male/FemaleSuperstarPersonas). */
    personaTemplate?: string;
    /** Body-morph values per 2K26 region, 0–100 (the Body_Morph targets). */
    morphs?: Partial<Record<string, number>>;
}
