// PS-8 logic harness — pure-TS verification, no DOM. Run via esbuild bundle + node.
// Asserts: catalog totals, slot table, category matching (incl. the two true
// collisions), setCategoryItem, stack ops, and the save-profile round trip
// (new fields survive; old saves still load with defaults).
import { CAW2K26_CATEGORIES, CAW2K26_SLOT_STATUS, caw2k26SlotStatus } from '../api_tree/src/data/caw2k26';
import { caw2k26PartsByCategory, caw2k26PartByItemId } from '../api_tree/src/data/caw2k26-parts-wiring';
import {
    attireLayersUsed,
    bodyLayersUsed,
    categoryItem,
    itemMatchesCategory,
    lowerBodyRowCount,
    makeItem,
    removeEquippedItem,
    reorderEquippedItem,
    setCategoryItem,
    setEquippedItemColor,
    setEquippedItemOpacity,
    upperBodyRowCount,
} from '../api_tree/src/data/layers';
import { createDefaultProfile, SuperstarSerializer, type SuperstarProfile } from '../api_tree/src/types/character';
const { toSaveProfile, fromSaveProfile } = SuperstarSerializer;
import type { FCreationSaveProfile } from '../api_tree/src/data/schemas';

let passed = 0;
let failed = 0;
function check(name: string, cond: boolean, detail?: string) {
    if (cond) {
        passed++;
        console.log(`  PASS ${name}`);
    } else {
        failed++;
        console.log(`  FAIL ${name}${detail ? ` — ${detail}` : ''}`);
    }
}

// --- 1. Catalog totals ---
console.log('1. Catalog');
check('54 categories', CAW2K26_CATEGORIES.length === 54, `got ${CAW2K26_CATEGORIES.length}`);
const total = CAW2K26_CATEGORIES.reduce((sum, c) => sum + (c.partCount ?? 0), 0);
check('14,440 parts total', total === 14440, `got ${total}`);
check('no null partCount', CAW2K26_CATEGORIES.every((c) => c.partCount !== null && c.partCount !== undefined));
const shoes = caw2k26PartsByCategory('SHOES');
const shoesCat = CAW2K26_CATEGORIES.find((c) => c.id === 'SHOES');
check('wiring count matches table (SHOES)', shoes.length === shoesCat?.partCount, `${shoes.length} vs ${shoesCat?.partCount}`);
const hair = caw2k26PartsByCategory('HAIR');
const hairCat = CAW2K26_CATEGORIES.find((c) => c.id === 'HAIR');
check('wiring count matches table (HAIR)', hair.length === hairCat?.partCount, `${hair.length} vs ${hairCat?.partCount}`);

// --- 2. Slot table ---
console.log('2. Slot statuses');
const statuses = CAW2K26_CATEGORIES.map((c) => caw2k26SlotStatus(c.id)?.status);
const proven = statuses.filter((s) => s === 'proven').length;
const mechanism = statuses.filter((s) => s === 'mechanism').length;
const unmapped = statuses.filter((s) => s === 'unmapped').length;
check('25 proven', proven === 25, `got ${proven}`);
check('23 mechanism', mechanism === 23, `got ${mechanism}`);
check('6 unmapped', unmapped === 6, `got ${unmapped}`);
check('every category has a status row', CAW2K26_CATEGORIES.every((c) => c.id in CAW2K26_SLOT_STATUS));
check('BODY_TYPE unmapped', caw2k26SlotStatus('BODY_TYPE')?.status === 'unmapped');
check('KICKPADS unmapped', caw2k26SlotStatus('KICKPADS')?.status === 'unmapped');
check('HORN unmapped', caw2k26SlotStatus('HORN')?.status === 'unmapped');
check('SHOES proven', caw2k26SlotStatus('SHOES')?.status === 'proven');
check('FACE_PAINT mechanism', caw2k26SlotStatus('FACE_PAINT')?.status === 'mechanism');

// --- 3. Category matching + the two true collisions ---
console.log('3. Category matching');
check('TOPS matches its own id', itemMatchesCategory('shirt_2k26_tops_5', 'TOPS'));
check('TOPS does not match JACKETS id', !itemMatchesCategory('jacket_2k26_jackets_5', 'TOPS'));
check('UNDERWEAR does not match UNDERWEAR_DESIGN id', !itemMatchesCategory('lower_2k26_underwear_design_3', 'UNDERWEAR'));
check('UNDERWEAR_DESIGN matches its own id', itemMatchesCategory('lower_2k26_underwear_design_3', 'UNDERWEAR_DESIGN'));
check('MASK does not match MASK_DESIGN id', !itemMatchesCategory('mask_2k26_mask_design_2', 'MASK'));
check('MASK_DESIGN matches its own id', itemMatchesCategory('mask_2k26_mask_design_2', 'MASK_DESIGN'));
check('legacy id matches no category', !itemMatchesCategory('trunks_default', 'BOTTOMS'));
const mixed = [makeItem('shirt_2k26_tops_5'), makeItem('jacket_2k26_jackets_2')];
check('categoryItem finds TOPS', categoryItem(mixed, 'TOPS')?.ItemID === 'shirt_2k26_tops_5');
check('categoryItem finds JACKETS', categoryItem(mixed, 'JACKETS')?.ItemID === 'jacket_2k26_jackets_2');

// --- 4. setCategoryItem ---
console.log('4. setCategoryItem');
const replaced = setCategoryItem(mixed, 'TOPS', 'shirt_2k26_tops_9');
check('replaces within category', replaced.some((i) => i.ItemID === 'shirt_2k26_tops_9'));
check('keeps other categories', replaced.some((i) => i.ItemID === 'jacket_2k26_jackets_2'));
check('removes the old one', !replaced.some((i) => i.ItemID === 'shirt_2k26_tops_5'));
const cleared = setCategoryItem(mixed, 'TOPS', null);
check('null clears the category', cleared.length === 1 && cleared[0].ItemID === 'jacket_2k26_jackets_2');
const withLegacy = [makeItem('trunks_default'), makeItem('lower_tights_2k26_tights_4')];
const replacedLegacy = setCategoryItem(withLegacy, 'BOTTOMS', 'lower_2k26_bottoms_7', ['trunks_default', 'lower_pants', 'lower_shorts']);
check('replaces legacy ids too', replacedLegacy.some((i) => i.ItemID === 'lower_2k26_bottoms_7') && !replacedLegacy.some((i) => i.ItemID === 'trunks_default'));
check('keeps other categories (legacy case)', replacedLegacy.some((i) => i.ItemID === 'lower_tights_2k26_tights_4'));

// --- 5. Stack ops ---
console.log('5. Stack ops');
const stack = [
    { ...makeItem('a'), LayerOrder: 1 },
    { ...makeItem('b'), LayerOrder: 2 },
    { ...makeItem('c'), LayerOrder: 3 },
];
const moved = reorderEquippedItem(stack, 'a', 'up');
check('reorder up swaps LayerOrder with the neighbour', moved.find((i) => i.ItemID === 'a')?.LayerOrder === 2 && moved.find((i) => i.ItemID === 'b')?.LayerOrder === 1);
check('reorder up leaves the rest alone', moved.find((i) => i.ItemID === 'c')?.LayerOrder === 3);
check('reorder down at the bottom is a no-op', reorderEquippedItem(stack, 'a', 'down') === stack);
check('reorder up at the top is a no-op', reorderEquippedItem(stack, 'c', 'up') === stack);
const removed = removeEquippedItem(stack, 'b');
check('remove drops the item', removed.map((i) => i.ItemID).join(',') === 'a,c');
const hidden = setEquippedItemOpacity(stack, 'b', 0);
check('opacity 0 hides', hidden.find((i) => i.ItemID === 'b')?.Opacity === 0);
const recolored = setEquippedItemColor(stack, 'c', '#00ff00');
const cc = recolored.find((i) => i.ItemID === 'c')?.ColorOverride;
check('recolor sets rgb', !!cc && cc.r === 0 && cc.g === 1 && cc.b === 0, JSON.stringify(cc));

// --- 6. Counters ---
console.log('6. Counters');
const p: SuperstarProfile = createDefaultProfile();
p.clothing.upperBody = [makeItem('shirt_2k26_tops_5'), makeItem('jacket_2k26_jackets_2')];
p.clothing.lowerBody = [makeItem('lower_2k26_bottoms_7'), makeItem('lower_tights_2k26_tights_4')];
p.clothing.footwear = [makeItem('shoes_2k26_shoes_1'), makeItem('socks_2k26_socks_2')];
p.accessories = [makeItem('acc_elbowpads_2k26_elbow_pads_3'), makeItem('acc_kneepads_2k26_knee_pads_1')];
p.face.scars = ['scar_2k26_scars_1', 'scar_2k26_scars_2'];
p.face.blemishes = ['blemish_2k26_head_blemishes_1'];
p.face.paintLayers = [makeItem('paint_2k26_face_paint_4')];
check('upperBodyRowCount tops', upperBodyRowCount(p, 'tops') === 1);
check('upperBodyRowCount jackets', upperBodyRowCount(p, 'jackets') === 1);
check('upperBodyRowCount elbowLeft', upperBodyRowCount(p, 'elbowLeft') === 1);
check('upperBodyRowCount elbowRight', upperBodyRowCount(p, 'elbowRight') === 1);
check('lowerBodyRowCount bottoms', lowerBodyRowCount(p, 'bottoms') === 1);
check('lowerBodyRowCount tights', lowerBodyRowCount(p, 'tights') === 1);
check('lowerBodyRowCount boots', lowerBodyRowCount(p, 'boots') === 1);
check('lowerBodyRowCount socks', lowerBodyRowCount(p, 'socks') === 1);
check('lowerBodyRowCount kneeLeft', lowerBodyRowCount(p, 'kneeLeft') === 1);
check('attireLayersUsed counts artwork only (no artwork = 0)', attireLayersUsed(p) === 0, `got ${attireLayersUsed(p)}`);
p.accessories = [...(p.accessories ?? []), makeItem('decal_custom_1')];
check('attireLayersUsed counts a decal as 1 layer', attireLayersUsed(p) === 1, `got ${attireLayersUsed(p)}`);
check('bodyLayersUsed counts scars+blemish+paint', bodyLayersUsed(p) === 4, `got ${bodyLayersUsed(p)}`);

// --- 7. Save-profile round trip (new fields) ---
console.log('7. Round trip (new save)');
const q: SuperstarProfile = createDefaultProfile();
q.name = 'Big Cash';
q.bodySliders.back = 70;
q.bodySliders.buttocks = 60;
q.bodySliders.armsUpper = 80;
q.bodySliders.armsLower = 65;
q.bodySliders.legsUpper = 75;
q.bodySliders.legsLower = 55;
q.face.teeth = 'teeth_2k26_teeth_3';
q.face.eyelashes = 'lash_2k26_eyelashe_2';
q.face.scars = ['scar_2k26_scars_1'];
q.face.blemishes = ['blemish_2k26_head_blemishes_1'];
q.face.eyes.color = '#00aa33';
q.clothing.upperBody = [makeItem('outfit_2k26_outfits_12')];
q.clothing.footwear = [makeItem('socks_2k26_socks_2'), makeItem('shoes_2k26_shoes_1')];
q.caw2k26 = {
    faceExtras: { headShape: 'head_2k26_head_type_4', eyes: 'eye_2k26_eye_7' },
    hairExtras: { twoTone: { color2: { r: 0.5, g: 0.5, b: 0.5, a: 1 }, blendPosition: 0.6, sharpness: 0.4 } },
    bodyDetail: { skinTexture: 'skin_2k26_castextures_9' },
    placement: {
        'outfit_2k26_outfits_12': {
            position: [0.02, 0, -0.01],
            rotation: [0, 15, 0],
            scale: [1, 1.05, 1],
        },
    },
};
const saved = toSaveProfile(q);
check('save has EyeColor', saved.EyeColor === '#00aa33', saved.EyeColor);
check('save has Caw2k26', !!saved.Caw2k26);
check('save keeps teeth item', (saved.EquippedItems ?? []).some((i) => i.ItemID === 'teeth_2k26_teeth_3'));
check('save keeps lash item', (saved.EquippedItems ?? []).some((i) => i.ItemID === 'lash_2k26_eyelashe_2'));
check('save keeps scar item', (saved.EquippedItems ?? []).some((i) => i.ItemID === 'scar_2k26_scars_1'));
const loaded = fromSaveProfile(saved);
check('teeth round-trips', loaded.face.teeth === 'teeth_2k26_teeth_3', loaded.face.teeth);
check('eyelashes round-trip', loaded.face.eyelashes === 'lash_2k26_eyelashe_2', loaded.face.eyelashes);
check('scars round-trip', loaded.face.scars.includes('scar_2k26_scars_1'), JSON.stringify(loaded.face.scars));
check('blemishes round-trip', loaded.face.blemishes.includes('blemish_2k26_head_blemishes_1'), JSON.stringify(loaded.face.blemishes));
check('eye color round-trips', loaded.face.eyes.color === '#00aa33', loaded.face.eyes.color);
check('back slider round-trips', loaded.bodySliders.back === 70, String(loaded.bodySliders.back));
check('armsUpper slider round-trips', loaded.bodySliders.armsUpper === 80, String(loaded.bodySliders.armsUpper));
check('legsLower slider round-trips', loaded.bodySliders.legsLower === 55, String(loaded.bodySliders.legsLower));
check('outfit recovers to upperBody', loaded.clothing.upperBody.some((i) => i.ItemID === 'outfit_2k26_outfits_12'), JSON.stringify(loaded.clothing.upperBody.map((i) => i.ItemID)));
check('socks recover to footwear', (loaded.clothing.footwear ?? []).some((i) => i.ItemID === 'socks_2k26_socks_2'), JSON.stringify((loaded.clothing.footwear ?? []).map((i) => i.ItemID)));
check('caw2k26 faceExtras round-trip', loaded.caw2k26?.faceExtras?.headShape === 'head_2k26_head_type_4');
check('caw2k26 twoTone round-trips', loaded.caw2k26?.hairExtras?.twoTone?.blendPosition === 0.6);
check('caw2k26 skinTexture round-trips', loaded.caw2k26?.bodyDetail?.skinTexture === 'skin_2k26_castextures_9');
check('placement round-trips', loaded.caw2k26?.placement?.['outfit_2k26_outfits_12']?.rotation[1] === 15, JSON.stringify(loaded.caw2k26?.placement));

// --- 8. Old saves still load ---
console.log('8. Round trip (old save)');
const oldSave: FCreationSaveProfile = {
    ProfileID: 'old-1',
    SuperstarName: 'Old Timer',
    BodyTemplate: 'heavyweight_A',
    SliderValues: { Height: 185, MuscleWeight: 95 },
    EquippedItems: [{ ItemID: 'trunks_default', LayerOrder: 1, ColorOverride: { r: 1, g: 1, b: 1, a: 1 }, Opacity: 1 }],
    MovesetSlots: [],
    PoseID: 'default',
    SubTraits: [],
    Injuries: [],
    Moveset: {},
    ExtraAttires: [],
    Bio: { Name: 'Old Timer', Nickname: '', Hometown: '', Gender: 'Male', WeightClass: 'Heavyweight' },
    Personas: [],
    AttireModels: {},
    MixedParts: {},
};
const oldLoaded = fromSaveProfile(oldSave);
check('old save: teeth default clean', oldLoaded.face.teeth === 'clean', oldLoaded.face.teeth);
check('old save: lashes default standard', oldLoaded.face.eyelashes === 'standard', oldLoaded.face.eyelashes);
check('old save: scars empty', oldLoaded.face.scars.length === 0);
check('old save: eye color default red', oldLoaded.face.eyes.color === '#ff0000', oldLoaded.face.eyes.color);
check('old save: new sliders default 50', oldLoaded.bodySliders.back === 50 && oldLoaded.bodySliders.armsUpper === 50);
check('old save: no caw2k26 block', oldLoaded.caw2k26 === undefined);

// --- 9. Part lookup by itemId ---
console.log('9. Part lookup');
const part = caw2k26PartByItemId('shirt_2k26_tops_5');
check('part lookup finds TOPS #5', !!part && part.category === 'TOPS', part ? `${part.category} #${part.partId}` : 'missing');
check('part lookup misses unknown ids', caw2k26PartByItemId('nope_123') === undefined);

console.log(`\n${passed} passed, ${failed} failed`);
process.exit(failed > 0 ? 1 : 0);
