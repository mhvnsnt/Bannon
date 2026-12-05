// PS-8b visual proof — drives the real CreationSuite in Playwright and
// screenshots the 2K26 presentation: the donor-hair gallery, the beard
// style tiles, LEGACY LAST in every picker, the real-GLB preview (default
// Bannon model + the Big Cash proof: Nash GLB + Bret donor hair + gray
// beard), at 1280x900 AND at 412x915. Keeps PS-8's regression flow
// (scars, makeup, body, layer stack, placement, save + reload).
//
// Run: node shots.mjs  (serves this dir on 127.0.0.1:8765)
import http from 'node:http';
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
import { chromium } from 'playwright';

const DIR = path.dirname(fileURLToPath(import.meta.url));
const SHOTS = path.join(DIR, 'shots');
fs.mkdirSync(SHOTS, { recursive: true });

const MIME = {
    '.html': 'text/html', '.js': 'text/javascript', '.css': 'text/css',
    '.json': 'application/json', '.png': 'image/png',
    '.glb': 'model/gltf-binary',
};
const server = http.createServer((req, res) => {
    const urlPath = decodeURIComponent(new URL(req.url, 'http://x').pathname);
    const file = path.join(DIR, urlPath === '/' ? 'index.html' : urlPath);
    if (!file.startsWith(DIR) || !fs.existsSync(file) || fs.statSync(file).isDirectory()) {
        res.writeHead(404); res.end('not found'); return;
    }
    res.writeHead(200, { 'Content-Type': MIME[path.extname(file)] || 'application/octet-stream' });
    fs.createReadStream(file).pipe(res);
});
await new Promise((resolve) => server.listen(8765, '127.0.0.1', resolve));

let browser;
try {
    browser = await chromium.launch();
} catch {
    browser = await chromium.launch({
        executablePath: path.join(process.env.HOME, '.cache/ms-playwright/chromium-1187/chrome-linux/chrome'),
    });
}

const errors = [];
const checks = [];
function check(name, ok, detail = '') {
    checks.push([name, ok]);
    console.log(`  ${ok ? 'PASS' : 'FAIL'} ${name}${detail ? ` — ${detail}` : ''}`);
    if (!ok) process.exitCode = 1;
}

const sleep = (ms) => new Promise((r) => setTimeout(r, ms));
// waitForText: poll-free waiting for a label. Playwright's locator.waitFor
// polls the DOM on a tight schedule — under this VM's load each CDP
// round-trip takes 15-90s, so the polling never converges and the wait
// expires even though the app navigated fine (probe2 proved the Back
// navigation works; it just took ~90s to become observable). This helper
// issues ONE cheap evaluate per 15s instead, with a 180s budget.
async function waitForText(pg, text, budgetMs = 180000, substring = false) {
    const start = Date.now();
    while (Date.now() - start < budgetMs) {
        const found = await pg.evaluate(({ t, sub }) => {
            return [...document.querySelectorAll('*')].some((e) => {
                if (e.children.length !== 0) return false;
                const txt = (e.textContent || '').trim();
                return sub ? txt.includes(t) : txt === t;
            });
        }, { t: text, sub: substring }).catch(() => false);
        if (found) return true;
        await sleep(15000);
    }
    // Final check: a navigation completing just as the budget expired
    // must not be reported as a miss.
    return await pg.evaluate(({ t, sub }) => {
        return [...document.querySelectorAll('*')].some((e) => {
            if (e.children.length !== 0) return false;
            const txt = (e.textContent || '').trim();
            return sub ? txt.includes(t) : txt === t;
        });
    }, { t: text, sub: substring }).catch(() => false);
}
function escapeRegExp(s) {
    return s.replace(/[.*+?^${}()|[\]\\]/g, '\\$&');
}

// ---------------------------------------------------------------- desktop
const page = await browser.newPage({ viewport: { width: 1280, height: 900 } });
page.on('pageerror', (e) => errors.push(`pageerror: ${e.message}`));
page.on('console', (m) => { if (m.type() === 'error') errors.push(`console: ${m.text()}`); });

async function shot(name, fullPage = false) {
    await page.screenshot({ path: path.join(SHOTS, name), fullPage, timeout: 120000 });
    console.log(`  shot ${name}`);
}
function rowButton(label) {
    return page
        .locator('button')
        .filter({ has: page.locator('span', { hasText: new RegExp(`^${escapeRegExp(label)}$`) }) })
        .first();
}
async function openRow(label, expectText) {
    const row = rowButton(label);
    // Long timeout: under load the live WebGL preview starves the main
    // thread and Playwright's stability polling needs the extra budget.
    await row.click({ timeout: 120000, force: true, noWaitAfter: true });
    await sleep(3000);
    if (!expectText) return;
    // K2 lists need two taps: first selects, second opens — unless the row
    // is already active, in which case one tap opens.
    if (await waitForText(page, expectText, 60000)) return;
    if ((await row.count()) > 0) {
        await row.click({ timeout: 120000, force: true, noWaitAfter: true });
    }
    if (!(await waitForText(page, expectText, 180000))) {
        throw new Error(`openRow(${label}): '${expectText}' never appeared`);
    }
}
// openRow with a substring destination (the layer-stack counter line).
async function openRowSub(label, expectText) {
    const row = rowButton(label);
    await row.click({ timeout: 120000, force: true, noWaitAfter: true });
    await sleep(3000);
    if (await waitForText(page, expectText, 60000, true)) return;
    if ((await row.count()) > 0) {
        await row.click({ timeout: 120000, force: true, noWaitAfter: true });
    }
    if (!(await waitForText(page, expectText, 180000, true))) {
        throw new Error(`openRowSub(${label}): '${expectText}' never appeared`);
    }
}
async function selectRow(label) {
    await rowButton(label).click({ timeout: 120000, force: true, noWaitAfter: true });
    await sleep(300);
}
// goBack: one Back click, then wait for the destination. The retry only
// fires when the page is STILL on the panel we came from (stillHere text
// present) — a blind retry navigates a second level back (the makeup-panel
// overshoot: Face -> menu -> hub). If we're neither at the destination nor
// on the panel, report the state and stop — don't click blindly.
async function goBack(expectText, stillHereText = null, stillHereSub = false) {
    await page.getByRole('button', { name: 'Back' }).last().click({ timeout: 120000, force: true, noWaitAfter: true });
    if (!expectText) return;
    if (await waitForText(page, expectText, 180000)) return;
    const state = await page.evaluate(({ dest, here, hereSub }) => {
        const leaves = [...document.querySelectorAll('*')]
            .filter((e) => e.children.length === 0)
            .map((e) => (e.textContent || '').trim())
            .filter(Boolean);
        return {
            dest: leaves.some((t) => t === dest),
            here: here ? leaves.some((t) => hereSub ? t.includes(here) : t === here) : false,
            head: leaves.slice(0, 12).join(' | '),
        };
    }, { dest: expectText, here: stillHereText, hereSub: stillHereSub }).catch(() => null);
    if (state && state.dest) return; // arrived late, after the budget
    if (state && state.here) {
        console.log(`  goBack(${expectText}): still on the panel — retrying the click`);
        await page.getByRole('button', { name: 'Back' }).last().click({ timeout: 120000, force: true, noWaitAfter: true });
        if (await waitForText(page, expectText, 180000)) return;
    }
    console.log(`  goBack(${expectText}) FAILED — page shows: ${state ? state.head : '(unreadable)'}`);
    await page.screenshot({ path: path.join(SHOTS, 'DEBUG-goback-fail.png'), timeout: 120000 }).catch(() => {});
    throw new Error(`goBack(${expectText}) failed`);
}
async function pickFirstPart(pattern) {
    const row = page
        .locator('button')
        .filter({ has: page.locator('span', { hasText: pattern }) })
        .first();
    const name = (await row.locator('span').first().textContent())?.trim();
    await row.click({ timeout: 120000, force: true, noWaitAfter: true });
    await sleep(200);
    return name;
}
// Scroll the picker panel to its bottom (the K2Shell panel is the
// scrollable ancestor of the visible panel content).
async function scrollPanelToBottom() {
    await page.evaluate(() => {
        const els = [...document.querySelectorAll('*')].filter(
            (el) => el.scrollHeight > el.clientHeight + 20 && el.clientHeight > 200,
        );
        els.sort((a, b) => b.clientHeight - a.clientHeight);
        if (els[0]) els[0].scrollTop = els[0].scrollHeight;
    });
    await sleep(300);
}
async function scrollPanelToTop() {
    await page.evaluate(() => {
        const els = [...document.querySelectorAll('*')].filter(
            (el) => el.scrollHeight > el.clientHeight + 20 && el.clientHeight > 200,
        );
        els.sort((a, b) => b.clientHeight - a.clientHeight);
        if (els[0]) els[0].scrollTop = 0;
    });
    await sleep(300);
}
// LEGACY LAST, scoped to one picker card: every legacy button must come
// after every catalog row in document order, and no red (selected) button
// may sit inside the legacy section. PartBrowser rows use inline styles
// (active = K2 red #e31837), not a class, so the check reads computed style.
async function checkLegacyLast(cardLabel, catalogPattern, label) {
    const r = await page.evaluate(({ cardLabel, pat, flags }) => {
        const re = new RegExp(pat, flags);
        const labelEl = [...document.querySelectorAll('label')].find((l) => l.textContent.trim() === cardLabel);
        if (!labelEl) return { error: 'no card label ' + cardLabel };
        const card = labelEl.closest('div.bg-neutral-900');
        if (!card) return { error: 'no card container for ' + cardLabel };
        const buttons = [...card.querySelectorAll('button')];
        const legacyHeading = [...card.querySelectorAll('div')].find(
            (d) => d.textContent.trim() === 'Legacy' && d.children.length === 0,
        );
        const legacySection = legacyHeading ? legacyHeading.parentElement : null;
        const isLegacyBtn = (b) => (legacySection ? legacySection.contains(b) : false);
        const catalogIdx = buttons.map((b, i) => (re.test((b.innerText || '').replace(/\n/g, ' ').trim()) ? i : -1)).filter((i) => i >= 0);
        const legacyIdx = buttons.map((b, i) => (isLegacyBtn(b) ? i : -1)).filter((i) => i >= 0);
        const red = buttons.filter((b) => getComputedStyle(b).backgroundColor === 'rgb(227, 24, 55)');
        return {
            lastCatalog: catalogIdx.length ? catalogIdx[catalogIdx.length - 1] : -1,
            firstLegacy: legacyIdx.length ? legacyIdx[0] : -1,
            redInLegacy: red.filter(isLegacyBtn).length,
            redTexts: red.map((b) => (b.innerText || '').replace(/\n/g, ' ').trim()),
        };
    }, { cardLabel, pat: catalogPattern.source, flags: catalogPattern.flags });
    if (r.error) {
        check(`${label}: card found`, false, r.error);
        return;
    }
    check(`${label}: LEGACY after last catalog row`, r.firstLegacy > r.lastCatalog && r.lastCatalog >= 0,
        `legacy@${r.firstLegacy} lastCatalog@${r.lastCatalog}`);
    check(`${label}: selected row is not legacy`, r.redInLegacy === 0,
        `selected=[${r.redTexts.join(' | ')}]`);
}
// Scroll an element with exact text into view inside the panel.
async function scrollTextIntoView(text) {
    await page.evaluate((t) => {
        const el = [...document.querySelectorAll('*')].find(
            (e) => e.children.length === 0 && e.textContent.trim() === t,
        );
        if (el) el.scrollIntoView({ block: 'start' });
    }, text);
    await sleep(400);
}

// --- Hub: the real preview (default Bannon model) ---
await page.goto('http://127.0.0.1:8765/');
if (!(await waitForText(page, 'Create Your Superstar', 180000))) throw new Error('menu never loaded');
await sleep(4000); // let the Bannon GLB load into the preview
await shot('01-menu-preview.png');

// --- Face → Hair: donor gallery + catalog + LEGACY LAST ---
await openRow('Face', 'Hair & Facial Hair');
await openRow('Hair & Facial Hair', 'Hair Style');
if (!(await waitForText(page, 'Hair Style', 180000))) throw new Error('missing text ' + 'Hair Style');
await sleep(1500); // gallery thumbs load
await shot('02-hair-browser.png');
await checkLegacyLast('Hair Style', /^Hair #\d+/i, 'hair');
// Pick Bret Hart's donor hair (tile label is his canon name, 'The Hitman';
// click by the tile's title = the stored item id), then prove the preview
// swaps to it.
await page.locator('button[title="hair_donor_bret_hart"]').click({ timeout: 120000, force: true, noWaitAfter: true });
await sleep(3500); // donor GLB fetch + setHair
await shot('03-hair-donor-picked.png');
// The hair card's LEGACY block, at the bottom of the Hair Style browser.
await scrollTextIntoView('Legacy');
await shot('04-hair-legacy-last.png');

// --- Facial Hair: same panel, below the hair cards (style tiles + swatches) ---
await scrollTextIntoView('Beard Styles');
await sleep(1000);
await shot('05-facial-hair.png');
await checkLegacyLast('Facial Hair', /^(Goatee|Mustache|Sideburns) #\d+/i, 'facial hair');
await page.getByText('Full Beard', { exact: true }).first().click({ timeout: 120000, force: true, noWaitAfter: true });
await sleep(500);
const beardColor = page.locator('input[type="color"]').last();
await beardColor.fill('#8a8378');
await sleep(2500); // beard composite
await scrollTextIntoView('Beard Styles'); // show the picked tile, not the scrolled-down panel
await shot('06-beard-picked.png');

// --- Head & Face: teeth + eyelashes defaults ---
await goBack('Face Details', 'Hair Style');
await openRow('Head & Face', 'Eyelashes');
if (!(await waitForText(page, 'Eyelashes', 180000))) throw new Error('missing text ' + 'Eyelashes');
await shot('07-face.png');
await checkLegacyLast('Eyelashes', /^Eyelashes #\d+/i, 'eyelashes');
await checkLegacyLast('Teeth', /^Teeth #\d+/i, 'teeth');

// --- Regression: scars, makeup, body, layer stack, placement (PS-8 flow) ---
await goBack('Face Details', 'Eyelashes');
await openRow('Face Details', 'Facial Scars');
if (!(await waitForText(page, 'Facial Scars', 180000))) throw new Error('missing text ' + 'Facial Scars');
await shot('08-scars.png');
await pickFirstPart(/^Scars #\d+$/);
await goBack('Makeup & Facepaint', 'Facial Scars');
await openRow('Makeup & Facepaint', 'Face Paint');
if (!(await waitForText(page, 'Face Paint', 180000))) throw new Error('missing text ' + 'Face Paint');
await shot('09-makeup.png');
await goBack('Head & Face', 'Face Paint');
await goBack('Create Your Superstar', 'Face Details');
await openRow('Body', 'Skin Colour');
if (!(await waitForText(page, 'Body Parts', 180000))) throw new Error('missing text ' + 'Body Parts');
await shot('10-body.png');
await selectRow('Body Layers');
if (!(await waitForText(page, 'Body Layers', { exact: false }, 180000))) throw new Error('missing text ' + 'Body Layers', { exact: false });
await shot('11-body-stack.png');
await goBack('Create Your Superstar', 'Skin Colour');
await openRow('Attire', 'Ring Attire');
await page.getByRole('button', { name: 'Ring Attire' }).first().click();
await sleep(400);
await openRow('Upper Body', 'Tops');
if (!(await waitForText(page, 'Tops', { exact: true }, 180000))) throw new Error('missing text ' + 'Tops', { exact: true });
const topName = await pickFirstPart(/^Tops #\d+$/);
await selectRow('Outfits');
const outfitName = await pickFirstPart(/^Outfits #\d+$/);
await goBack('Layer Stack', 'Tops');
await openRow('Lower Body', 'Bottoms');
if (!(await waitForText(page, 'Bottoms', { exact: true }, 180000))) throw new Error('missing text ' + 'Bottoms', { exact: true });
const bottomName = await pickFirstPart(/^Bottoms #\d+$/);
await goBack('Layer Stack', 'Bottoms');
await openRowSub('Layer Stack', 'layers · 2K: 60');
if (!(await waitForText(page, 'Layer Stack', 180000))) throw new Error('missing text ' + 'Layer Stack');
await shot('12-layer-stack.png');
const layerRow = page.locator('div', { hasText: topName ?? 'Tops' }).last();
// PS-8's 5s click timed out silently under load (clicks take 15-90s to
// resolve with the live preview running) — the panel never opened and the
// placement check failed. Standard 120s force click + a poll-free wait for
// the sliders before screenshotting.
await layerRow.click({ timeout: 120000, force: true, noWaitAfter: true }).catch(() => {});
await sleep(3000);
for (let i = 0; i < 12; i++) {
    const found = await page.evaluate(() => document.querySelectorAll('input[type="range"]').length > 0).catch(() => false);
    if (found) break;
    await sleep(5000);
}
await shot('13-placement.png');
const sliders = page.locator('input[type="range"]');
if (await sliders.count() > 0) {
    await sliders.first().fill('0.05', { timeout: 120000 });
    await sleep(300);
    await shot('13b-placement-set.png');
} else {
    console.log('  WARN: no placement sliders found');
}
await goBack('Layer Stack', 'layers · 2K: 60', true);
await goBack('Ring Attire', 'Upper Body');
await page.getByRole('button', { name: 'Entrance' }).first().click();
await sleep(400);
await openRow('Upper Body', 'Tops');
await selectRow('Jackets');
const jacketName = await pickFirstPart(/^Jackets #\d+$/);

// --- Save + round-trip checks (PS-8's 8, adapted: donor hair + beard) ---
await page.getByRole('button', { name: 'Save' }).first().click({ timeout: 120000, force: true, noWaitAfter: true });
await sleep(1500);
const savedJson = await page.evaluate(() => localStorage.getItem('customSuperstar'));
if (!savedJson) {
    check('save writes customSuperstar', false);
} else {
    fs.writeFileSync(path.join(DIR, 'big-cash-save.json'), savedJson);
    const saved = JSON.parse(savedJson);
    const eq = saved.EquippedItems ?? [];
    check('bottoms saved', eq.some((i) => i.ItemID.startsWith('lower_2k26_bottoms_')));
    check('outfit saved', eq.some((i) => i.ItemID.startsWith('outfit_2k26_outfits_')));
    check('top saved', eq.some((i) => i.ItemID.startsWith('shirt_2k26_tops_')));
    check('donor hair saved', eq.some((i) => i.ItemID === 'hair_donor_bret_hart'));
    check('beard style saved', eq.some((i) => i.ItemID === 'beard_style_full'));
    check('scar saved', eq.some((i) => i.ItemID.startsWith('scar_2k26_scars_')));
    check('jacket on entrance1', JSON.stringify(saved.ExtraAttires ?? {}).includes('jacket_2k26_jackets_'));
    check('beard colour is gray #8a8378', (() => {
        const b = eq.find((i) => i.ItemID === 'beard_style_full');
        const c = b?.ColorOverride;
        return !!c && Math.abs(c.r - 0.541) < 0.01 && Math.abs(c.g - 0.514) < 0.01 && Math.abs(c.b - 0.471) < 0.01;
    })());
    check('placement offset stored', Object.keys(saved.Caw2k26?.placement ?? {}).length > 0);
}

// --- Reload: the profile comes back ---
await page.reload();
if (!(await waitForText(page, 'Create Your Superstar', 180000))) throw new Error('menu never loaded');
await sleep(800);
await shot('14-reloaded-menu.png');
await openRow('Attire', 'Ring Attire');
await page.getByRole('button', { name: 'Ring Attire' }).first().click();
await sleep(400);
await openRow('Upper Body', 'Tops');
if (!(await waitForText(page, 'Tops', { exact: true }, 180000))) throw new Error('missing text ' + 'Tops', { exact: true });
await shot('15-reloaded-upper.png');
await page.close();

// ------------------------------------------------------- Big Cash proof
// A fresh context seeded with the Nash profile: ring1 model = Kevin Nash
// 2K26 GLB, Bret donor hair, full gray beard (#8a8378). The preview must
// show the real Nash model with both applied — full body + head close-up.
const bigCashSave = {
    ProfileID: 'bannon_superstar_1',
    SuperstarName: 'Big Cash',
    BodyTemplate: 'heavyweight_A',
    SliderValues: {},
    EquippedItems: [
        { ItemID: 'hair_donor_bret_hart', LayerOrder: 0, ColorOverride: { r: 0.1, g: 0.1, b: 0.1, a: 1 }, Opacity: 1 },
        { ItemID: 'beard_style_full', LayerOrder: 0, ColorOverride: { r: 0.541, g: 0.514, b: 0.471, a: 1 }, Opacity: 1 },
        { ItemID: 'teeth_2k26_teeth_1', LayerOrder: 0, ColorOverride: { r: 1, g: 1, b: 1, a: 1 }, Opacity: 1 },
        { ItemID: 'lash_2k26_eyelashe_1', LayerOrder: 0, ColorOverride: { r: 0.1, g: 0.1, b: 0.1, a: 1 }, Opacity: 1 },
    ],
    AttireModels: { ring1: 'assets/models/2k26/kevin_nash/kevin_nash_default.glb' },
};
const ctx2 = await browser.newContext({ viewport: { width: 1280, height: 900 } });
const page2 = await ctx2.newPage();
page2.on('pageerror', (e) => errors.push(`bigcash pageerror: ${e.message}`));
page2.on('console', (m) => { if (m.type() === 'error') errors.push(`bigcash console: ${m.text()}`); });
await page2.addInitScript((save) => {
    localStorage.setItem('customSuperstar', JSON.stringify(save));
}, bigCashSave);
await page2.goto('http://127.0.0.1:8765/');
if (!(await waitForText(page2, 'Create Your Superstar', 180000))) throw new Error('bigcash menu never loaded');
await sleep(9000); // Nash GLB + Bret donor GLB + beard composite
await page2.screenshot({ path: path.join(SHOTS, '16-bigcash-full.png'), timeout: 120000 });
console.log('  shot 16-bigcash-full.png');
// The preview caption must not report a failed hair/beard apply.
const caption = await page2.evaluate(() => {
    const el = [...document.querySelectorAll('div')].find(
        (d) => d.className.includes('bg-neutral-950/80') && d.textContent.includes('hair'),
    );
    return el ? el.textContent : '';
});
check('Big Cash preview: no hair/beard failure caption', !caption.includes("didn't fit") && !caption.includes("couldn't be applied"), caption);
await page2.getByRole('button', { name: 'HEAD' }).click({ timeout: 120000, force: true, noWaitAfter: true });
await sleep(1500);
await page2.screenshot({ path: path.join(SHOTS, '17-bigcash-head.png'), timeout: 120000 });
console.log('  shot 17-bigcash-head.png');
await ctx2.close();

// ------------------------------------------------------- mobile 412x915
const ctx3 = await browser.newContext({ viewport: { width: 412, height: 915 } });
const m = await ctx3.newPage();
m.on('pageerror', (e) => errors.push(`mobile pageerror: ${e.message}`));
m.on('console', (mm) => { if (mm.type() === 'error') errors.push(`mobile console: ${mm.text()}`); });
await m.goto('http://127.0.0.1:8765/');
if (!(await waitForText(m, 'Create Your Superstar', 180000))) throw new Error('mobile menu never loaded');
await sleep(4000);
await m.screenshot({ path: path.join(SHOTS, 'm01-menu-mobile.png'), timeout: 120000 });
console.log('  shot m01-menu-mobile.png');
async function mOpenRow(label, expectText) {
    const row = m.locator('button').filter({ has: m.locator('span', { hasText: new RegExp(`^${escapeRegExp(label)}$`) }) }).first();
    await row.click({ timeout: 120000, force: true, noWaitAfter: true });
    await sleep(3000);
    if (!expectText) return;
    if (await waitForText(m, expectText, 60000)) return;
    if ((await row.count()) > 0) {
        await row.click({ timeout: 120000, force: true, noWaitAfter: true });
    }
    if (!(await waitForText(m, expectText, 180000))) {
        throw new Error(`mOpenRow(${label}): '${expectText}' never appeared`);
    }
}
await mOpenRow('Face', 'Hair & Facial Hair');
await mOpenRow('Hair & Facial Hair', 'Hair Style');
if (!(await waitForText(m, 'Hair Style', 180000))) throw new Error('missing text ' + 'Hair Style');
await sleep(1500);
await m.screenshot({ path: path.join(SHOTS, 'm02-hair-mobile.png'), timeout: 120000 });
console.log('  shot m02-hair-mobile.png');
// Facial hair is in the same panel — scroll to the Beard Styles card.
await m.evaluate(() => {
    const el = [...document.querySelectorAll('*')].find(
        (e) => e.children.length === 0 && e.textContent.trim() === 'Beard Styles',
    );
    if (el) el.scrollIntoView({ block: 'start' });
});
await sleep(1000);
await m.screenshot({ path: path.join(SHOTS, 'm03-facial-hair-mobile.png'), timeout: 120000 });
console.log('  shot m03-facial-hair-mobile.png');
// Mobile: no horizontal overflow (the 440px panel was the old failure).
const overflow = await m.evaluate(() => document.documentElement.scrollWidth - document.documentElement.clientWidth);
check('mobile: no horizontal overflow', overflow <= 1, `overflow=${overflow}px`);
await ctx3.close();

console.log(`\npage errors: ${errors.length}`);
for (const e of errors.slice(0, 10)) console.log(`  ${e}`);
if (errors.length > 0) process.exitCode = 1;
const failed = checks.filter(([, ok]) => !ok);
console.log(`checks: ${checks.length - failed.length} passed, ${failed.length} failed`);

await browser.close();
server.close();
console.log('done');
