// PS-8 visual proof — drives the real CreationSuite in Playwright and
// screenshots the browser, the layer stack, the placement panel, and a
// scripted Big Cash build (pants + singlet + entrance vest + gray hair),
// then saves and reloads to prove the round trip through the UI.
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

const MIME = { '.html': 'text/html', '.js': 'text/javascript', '.css': 'text/css', '.json': 'application/json' };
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
const page = await browser.newPage({ viewport: { width: 1280, height: 900 } });
const errors = [];
page.on('pageerror', (e) => errors.push(`pageerror: ${e.message}`));
page.on('console', (m) => { if (m.type() === 'error') errors.push(`console: ${m.text()}`); });

const sleep = (ms) => new Promise((r) => setTimeout(r, ms));
async function shot(name, fullPage = true) {
    await page.screenshot({ path: path.join(SHOTS, name), fullPage });
    console.log(`  shot ${name}`);
}
// K2 rows: the label sits in its own span, so match it exactly — 'Face'
// must not match 'Face Details', 'Tops' must not match 'Tops 2'.
function escapeRegExp(s) {
    return s.replace(/[.*+?^${}()|[\]\\]/g, '\\$&');
}
function rowButton(label) {
    return page
        .locator('button')
        .filter({ has: page.locator('span', { hasText: new RegExp(`^${escapeRegExp(label)}$`) }) })
        .first();
}
// K2 lists need two taps: first selects, second opens — unless the row is
// already active, in which case one tap opens. Click once, then click again
// only if the destination hasn't appeared.
async function openRow(label, expectText) {
    const row = rowButton(label);
    await row.click();
    await sleep(300);
    const appeared = expectText
        ? await page.getByText(expectText).first().isVisible().catch(() => false)
        : false;
    if (!appeared && (await row.count()) > 0) {
        await row.click();
        await sleep(300);
    }
    if (expectText) await page.getByText(expectText).first().waitFor({ timeout: 10000 });
}
async function selectRow(label) {
    await rowButton(label).click();
    await sleep(300);
}
async function goBack(expectText) {
    // The LAST Back button is the shell's B prompt — content can hold its
    // own Back buttons ('Back to Face', and the Body screen's 'Back' row).
    await page.getByRole('button', { name: 'Back' }).last().click();
    if (expectText) {
        try {
            await page.getByText(expectText).first().waitFor({ timeout: 10000 });
        } catch (e) {
            const text = (await page.locator('body').innerText()).split('\n').slice(0, 15).join(' | ');
            console.log(`  goBack(${expectText}) FAILED — page shows: ${text}`);
            await page.screenshot({ path: path.join(SHOTS, 'DEBUG-goback-fail.png') });
            throw e;
        }
    }
    await sleep(200);
}
// Click the first catalog part row whose NAME span matches a pattern
// (e.g. /^Tops #\d+$/"). The row button also carries a "#partId" span, so
// match the name span, not the whole button text.
async function pickFirstPart(pattern) {
    const row = page
        .locator('button')
        .filter({ has: page.locator('span', { hasText: pattern }) })
        .first();
    const name = (await row.locator('span').first().textContent())?.trim();
    await row.click();
    await sleep(200);
    return name;
}

await page.goto('http://127.0.0.1:8765/');
await page.getByText('Create Your Superstar').first().waitFor({ timeout: 30000 });
await sleep(500);
await shot('01-menu.png', false);

// --- Face → Hair: the browser (tabs, counts, search, paging) ---
await openRow('Face', 'Hair & Facial Hair');
await openRow('Hair & Facial Hair', 'Hair Style');
await page.getByText('Hair Style').first().waitFor();
await shot('02-hair-browser.png');
const search = page.locator('input[type="text"], input:not([type])').first();
await search.fill('12');
await sleep(400);
await shot('03-hair-search.png');
await search.fill('');
await sleep(300);
await page.getByRole('button', { name: 'Next →' }).first().click();
await sleep(300);
await shot('04-hair-paging.png');

// --- Face Details: scars toggle mode ---
await goBack('Face Details');
await openRow('Face Details', 'Facial Scars');
await page.getByText('Facial Scars').first().waitFor();
await shot('05-scars.png');
await pickFirstPart(/^Scars #\d+$/);
await shot('05b-scars-on.png');

// --- Makeup: face paint + make-up ---
await goBack('Makeup & Facepaint');
await openRow('Makeup & Facepaint', 'Face Paint');
await page.getByText('Face Paint').first().waitFor();
await shot('06-makeup.png');

// --- Head & Face: six browsers + teeth ---
await goBack('Head & Face');
await openRow('Head & Face', 'Eyelashes');
await page.getByText('Eyelashes').first().waitFor();
await shot('07-face.png');

// --- Body: rows + body layer stack (the scar is already a layer) ---
await goBack('Face Details');
await goBack('Create Your Superstar');
await openRow('Body', 'Skin Colour');
await page.getByText('Body Parts').first().waitFor();
await shot('08-body.png');
await selectRow('Body Layers');
await page.getByText('Body Layers', { exact: false }).first().waitFor();
await shot('09-body-stack.png');

// --- Weight Class: BODY_TYPE browser (unmapped badge) ---
await goBack('Create Your Superstar');
await openRow('Weight Class', 'Base Body Template');
await page.getByText('Base Body Template').first().waitFor();
await shot('10-body-type.png');

// --- Attire → Upper Body: pick a top + a singlet (Big Cash) ---
await goBack('Create Your Superstar');
await openRow('Attire', 'Ring Attire');
await page.getByRole('button', { name: 'Ring Attire' }).first().click();
await sleep(400);
await openRow('Upper Body', 'Tops');
await page.getByText('Tops', { exact: true }).first().waitFor();
await shot('11-upper-tops.png');
const topName = await pickFirstPart(/^Tops #\d+$/);
console.log(`  picked top: ${topName}`);
await selectRow('Outfits');
const outfitName = await pickFirstPart(/^Outfits #\d+$/);
console.log(`  picked outfit: ${outfitName}`);

// --- Lower Body: pick pants (Big Cash) ---
await goBack('Layer Stack');
await openRow('Lower Body', 'Bottoms');
await page.getByText('Bottoms', { exact: true }).first().waitFor();
await shot('12-lower-bottoms.png');
const bottomName = await pickFirstPart(/^Bottoms #\d+$/);
console.log(`  picked bottoms: ${bottomName}`);

// --- Layer Stack: the picked pieces as layers + placement panel ---
await goBack('Layer Stack');
await openRow('Layer Stack', 'layers · 2K: 60');
await page.getByText('Layer Stack').first().waitFor();
await shot('13-layer-stack.png');
// Select the top layer row (click the deepest div carrying its name —
// the click bubbles to the row's onClick) to open the placement panel.
const layerRow = page.locator('div', { hasText: topName ?? 'Tops' }).last();
await layerRow.click({ timeout: 5000 }).catch(() => {});
await sleep(300);
await shot('14-placement.png');
// Set Position X to 0.05 (first range slider in the placement panel).
const sliders = page.locator('input[type="range"]');
if (await sliders.count() > 0) {
    await sliders.first().fill('0.05');
    await sleep(300);
    await shot('14b-placement-set.png');
} else {
    console.log('  WARN: no placement sliders found — layer row click may have missed');
}

// --- Entrance vest: switch to Entrance slot, pick a jacket ---
await goBack('Layer Stack'); // → parts
await goBack('Ring Attire'); // → slots
await page.getByRole('button', { name: 'Entrance' }).first().click();
await sleep(400);
await openRow('Upper Body', 'Tops');
await selectRow('Jackets');
const jacketName = await pickFirstPart(/^Jackets #\d+$/);
console.log(`  picked jacket (entrance): ${jacketName}`);

// --- Gray hair: Face → Hair, pick hair + set colour #808080 ---
await goBack('Layer Stack'); // → parts
await goBack('Ring Attire'); // → slots
await goBack('Create Your Superstar'); // → menu
await openRow('Face', 'Hair & Facial Hair');
await openRow('Hair & Facial Hair', 'Hair Style');
const hairName = await pickFirstPart(/^Hair #\d+$/);
console.log(`  picked hair: ${hairName}`);
const colorInputs = page.locator('input[type="color"]');
await colorInputs.first().fill('#808080');
await sleep(300);
await shot('15-big-cash-hair.png');

// --- Save + read the profile JSON ---
await page.getByRole('button', { name: 'Save' }).first().click();
await sleep(1500);
const savedJson = await page.evaluate(() => localStorage.getItem('customSuperstar'));
if (!savedJson) {
    console.log('  FAIL: no customSuperstar in localStorage after Save');
    process.exitCode = 1;
} else {
    fs.writeFileSync(path.join(DIR, 'big-cash-save.json'), savedJson);
    const saved = JSON.parse(savedJson);
    const eq = saved.EquippedItems ?? [];
    const checks = [
        ['bottoms in EquippedItems', eq.some((i) => i.ItemID.startsWith('lower_2k26_bottoms_'))],
        ['outfit in EquippedItems', eq.some((i) => i.ItemID.startsWith('outfit_2k26_outfits_'))],
        ['top in EquippedItems', eq.some((i) => i.ItemID.startsWith('shirt_2k26_tops_'))],
        ['hair in EquippedItems', eq.some((i) => i.ItemID.startsWith('hair_2k26_hair_'))],
        ['scar in EquippedItems', eq.some((i) => i.ItemID.startsWith('scar_2k26_scars_'))],
        ['jacket on entrance1', JSON.stringify(saved.ExtraAttires ?? {}).includes('jacket_2k26_jackets_')],
        ['hair colour is gray', (() => {
            const h = eq.find((i) => i.ItemID.startsWith('hair_2k26_hair_'));
            const c = h?.ColorOverride;
            return !!c && Math.abs(c.r - 0.502) < 0.01 && Math.abs(c.g - 0.502) < 0.01 && Math.abs(c.b - 0.502) < 0.01;
        })()],
        ['placement offset stored', Object.keys(saved.Caw2k26?.placement ?? {}).length > 0],
    ];
    for (const [name, ok] of checks) console.log(`  ${ok ? 'PASS' : 'FAIL'} ${name}`);
    if (checks.some(([, ok]) => !ok)) process.exitCode = 1;
}

// --- Reload: the profile comes back from localStorage ---
await page.reload();
await page.getByText('Create Your Superstar').first().waitFor({ timeout: 30000 });
await sleep(800);
await shot('16-reloaded-menu.png', false);
await openRow('Attire', 'Ring Attire');
await page.getByRole('button', { name: 'Ring Attire' }).first().click();
await sleep(400);
await openRow('Upper Body', 'Tops');
await page.getByText('Tops', { exact: true }).first().waitFor();
await shot('17-reloaded-upper.png');

console.log(`\npage errors: ${errors.length}`);
for (const e of errors.slice(0, 10)) console.log(`  ${e}`);
if (errors.length > 0) process.exitCode = 1;

await browser.close();
server.close();
console.log('done');
