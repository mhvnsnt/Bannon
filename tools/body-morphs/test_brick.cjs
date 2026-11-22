#!/usr/bin/env node
/* Brick unit test: BANNON_BODY_MORPHS morph logic with stubbed engine objects.
 *
 * Loads the brick's <script> in a vm with a stub window (applyShapeMorphs
 * stub, no THREE), then checks:
 *  1. the Melissa preset writes Body_Chyna 0.5 into shapeMorphs;
 *  2. the kill switch disables the blends;
 *  3. setBlend overrides win over the preset;
 *  4. a non-Melissa model gets no preset (baseline only);
 *  5. the authored GLB default (Body_* initial influence) is preserved;
 *  6. the Chyna-build preset writes Body_Chyna 0.7 into shapeMorphs.
 *
 * 9 checks total (section 3 has 3, section 5 has 2).
 * Usage: node test_brick.cjs   (exit 0 = all pass)
 */
'use strict';
const fs = require('fs');
const path = require('path');
const vm = require('vm');

// Brick location: in the repo it lives at tools/bricks-2k26/ (sibling of
// tools/body-morphs/); in the lane workdir it sits next to this test.
const CANDIDATES = [
    process.env.BRICK_PATH,
    path.join(__dirname, '..', 'bricks-2k26', 'BANNON_BODY_MORPHS.html'),
    path.join(__dirname, 'BANNON_BODY_MORPHS.html'),
].filter(Boolean);
const BRICK = CANDIDATES.find((p) => { try { return fs.existsSync(p); } catch (_) { return false; } });
if (!BRICK) { console.error('FAIL: BANNON_BODY_MORPHS.html not found'); process.exit(1); }
const src = fs.readFileSync(BRICK, 'utf8');
const m = src.match(/<script>([\s\S]*)<\/script>/);
if (!m) { console.error('FAIL: no <script> block in brick'); process.exit(1); }

let failures = 0;
function check(name, cond, extra) {
    if (cond) console.log('  PASS ' + name);
    else { failures++; console.log('  FAIL ' + name + (extra ? ' — ' + extra : '')); }
}

// Stub window: applyShapeMorphs writes a DNA-driven value, like the engine.
const windowStub = {
    applyShapeMorphs: function (f) {
        if (!f.model || !f.model.userData) return;
        f.model.userData.shapeMorphs = f.model.userData.shapeMorphs || {};
    },
    console: console,
};
windowStub.window = windowStub;
const sandbox = vm.createContext(windowStub);
vm.runInContext(m[1], sandbox);
const B = windowStub.BANNON_BODY_MORPHS;
if (!B) { console.error('FAIL: brick did not install BANNON_BODY_MORPHS'); process.exit(1); }
console.log('brick loaded v' + B.version);

// Stub model: traverse visits mesh stubs with morphTargetDictionary/Influences.
function stubModel(url, initialInfluences) {
    const meshes = [{
        isMesh: true,
        name: 'M_Body',
        morphTargetDictionary: { 'Body_Chyna': 0 },
        morphTargetInfluences: [initialInfluences['Body_Chyna'] || 0],
    }];
    return {
        userData: {
            url: url,
            morphMap: { 'Body_Chyna': [{ mesh: meshes[0], idx: 0 }] },
            morphNames: ['Body_Chyna'],
            shapeMorphs: {},
        },
        traverse: function (fn) { meshes.forEach(fn); },
    };
}
function stubFighter(url, initial) {
    return { model: stubModel(url, initial || {}), modelUrl: url, shape: {} };
}

console.log('1. Melissa preset (URL match -> Body_Chyna 0.5)');
{
    const f = stubFighter('assets/models/2k26/melissa_kennedy/melissa_kennedy_blend.glb');
    windowStub.applyShapeMorphs(f);
    check('shapeMorphs.Body_Chyna === 0.5', f.model.userData.shapeMorphs['Body_Chyna'] === 0.5,
        JSON.stringify(f.model.userData.shapeMorphs));
}

console.log('2. Kill switch (enabled=false -> no blend)');
{
    B.enabled = false;
    const f = stubFighter('assets/models/2k26/melissa_kennedy/melissa_kennedy_blend.glb');
    windowStub.applyShapeMorphs(f);
    check('shapeMorphs has no Body_Chyna', !('Body_Chyna' in f.model.userData.shapeMorphs),
        JSON.stringify(f.model.userData.shapeMorphs));
    B.enabled = true;
}

console.log('3. setBlend override wins over the preset');
{
    const f = stubFighter('assets/models/2k26/melissa_kennedy/melissa_kennedy_blend.glb');
    const ok = B.setBlend(f, 'Body_Chyna', 0.75);
    check('setBlend returns true', ok === true);
    check('shapeMorphs.Body_Chyna === 0.75', f.model.userData.shapeMorphs['Body_Chyna'] === 0.75,
        JSON.stringify(f.model.userData.shapeMorphs));
    const ok2 = B.setBlend(f, 'Body_Chyna', 2.5);
    check('weight clamps to 1', ok2 && f.model.userData.shapeMorphs['Body_Chyna'] === 1);
}

console.log('4. Non-Melissa model gets no preset');
{
    const f = stubFighter('assets/models/2k26/chyna/chyna_default.glb');
    windowStub.applyShapeMorphs(f);
    check('shapeMorphs has no Body_Chyna', !('Body_Chyna' in f.model.userData.shapeMorphs),
        JSON.stringify(f.model.userData.shapeMorphs));
}

console.log('5. Authored GLB default preserved (Body_* initial influence)');
{
    const f = stubFighter('assets/models/2k26/someone/someone_blend.glb', { 'Body_Chyna': 0.3 });
    windowStub.applyShapeMorphs(f);
    check('shapeMorphs.Body_Chyna === 0.3 (baseline)', f.model.userData.shapeMorphs['Body_Chyna'] === 0.3,
        JSON.stringify(f.model.userData.shapeMorphs));
    // Second call: the baseline persists even after influences are wiped
    // (simulating the per-frame apply overwriting them).
    f.model.traverse(function (o) { o.morphTargetInfluences[0] = 0; });
    f.model.userData.shapeMorphs = {};
    windowStub.applyShapeMorphs(f);
    check('baseline survives influence wipe', f.model.userData.shapeMorphs['Body_Chyna'] === 0.3,
        JSON.stringify(f.model.userData.shapeMorphs));
}

console.log('6. Chyna-build preset (URL match -> Body_Chyna 0.7)');
{
    const f = stubFighter('assets/models/2k26/melissa_kennedy/melissa_kennedy_chyna_build.glb');
    windowStub.applyShapeMorphs(f);
    check('shapeMorphs.Body_Chyna === 0.7', f.model.userData.shapeMorphs['Body_Chyna'] === 0.7,
        JSON.stringify(f.model.userData.shapeMorphs));
}

console.log(failures === 0 ? 'ALL BRICK TESTS PASS' : failures + ' TEST(S) FAILED');
process.exit(failures === 0 ? 0 : 1);
