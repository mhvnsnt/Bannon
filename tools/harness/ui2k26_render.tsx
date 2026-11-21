// tools/harness/ui2k26_render.tsx — standalone render check for the 2K26
// UI lane's React pieces: the K2MainMenu tile menu, the K2Options screen
// (Gameplay tab + a wired row changed), and HUD2K in the 2K26 two-meter
// layout (live + sim states). Same pattern as hud2k_render.tsx — the React
// app has no servable entry in this repo, so the components are rendered
// to static HTML with the real Tailwind CSS and screenshotted.
//
// Bundle + render:
//   node_modules/.bin/esbuild tools/harness/ui2k26_render.tsx --bundle \
//     --platform=node --format=cjs --jsx=automatic --outfile=/tmp/ui2k26/bundle.cjs
//   node /tmp/ui2k26/bundle.cjs /tmp/ui2k26
// Then generate the real Tailwind CSS for the markup and screenshot:
//   node_modules/.bin/tailwindcss -i tools/harness/hud2k_input.css \
//     -o /tmp/ui2k26/hud.css --content /tmp/ui2k26/menu.html \
//     --content /tmp/ui2k26/options.html --content /tmp/ui2k26/hud2k26-live.html \
//     --content /tmp/ui2k26/hud2k26-sim.html
//   node tools/harness/ui2k26_shot.cjs /tmp/ui2k26
import React from 'react';
import { writeFileSync, mkdirSync } from 'node:fs';
import { renderToStaticMarkup } from 'react-dom/server';
import { HUD2K, type HudState } from '../../src/components/wwe2k/HUD2K';
import { K2MainMenu } from '../../src/components/wwe2k/K2MainMenu';
import { K2Options } from '../../src/components/wwe2k/K2Options';
import { K26_SETTINGS_SCHEMA } from '../../src/data/wwe2k26_ui';

const defaults: Record<string, string | boolean | number> = {};
for (const s of K26_SETTINGS_SCHEMA) defaults[s.id] = s.default;

function shell(title: string, inner: string, height = 900): string {
  return `<!doctype html><html><head><meta charset="utf-8"><title>${title}</title>`
    + `<link rel="stylesheet" href="hud.css"></head>`
    + `<body style="margin:0;background:#0a0a0f">`
    + `<div style="position:relative;width:1280px;height:${height}px;">${inner}</div>`
    + `</body></html>`;
}

// A mid-match live state, exactly as the bridge posts it — rendered in the
// 2K26 two-meter layout (signature meter = momentum 80, 2 finisher stocks).
const LIVE26: HudState = {
  finisherMeter: 2,
  signatureReady: true,
  finisherReady: true,
  limbDamage: { head: 0, torso: 0, leftArm: 100, rightArm: 0, leftLeg: 0, rightLeg: 0 },
  vitality: 62,
  specialMeter: 80,
  signatureMeter: 80,
  meterModel: '2k26',
  paybackName: 'Resiliency',
  paybackReady: true,
  stamina: 74,
  cooldownSeconds: 0,
  danger: false,
  managers: [],
};

const SIM26: HudState = {
  finisherMeter: 0,
  signatureReady: false,
  finisherReady: false,
  limbDamage: { head: 0, torso: 0, leftArm: 0, rightArm: 0, leftLeg: 0, rightLeg: 0 },
  vitality: 100,
  specialMeter: 0,
  signatureMeter: 0,
  meterModel: '2k26',
  paybackName: '',
  paybackReady: false,
  stamina: 100,
  cooldownSeconds: 0,
  danger: false,
  managers: [],
};

function hudPage(state: HudState, label: string): string {
  const hud = renderToStaticMarkup(<HUD2K state={state} />);
  return `<!doctype html><html><head><meta charset="utf-8"><title>HUD2K 2K26 — ${label}</title>`
    + `<link rel="stylesheet" href="hud.css"></head>`
    + `<body style="margin:0;background:#111">`
    + `<div style="position:relative;width:1280px;height:800px;background:radial-gradient(ellipse at 50% 40%,#2a2a35,#0a0a0f)">`
    + `<div style="position:absolute;top:8px;left:12px;color:#666;font:11px monospace">HUD2K 2K26 two-meter — ${label}</div>`
    + hud
    + `</div></body></html>`;
}

const out = process.argv[2] || '/tmp/ui2k26';
mkdirSync(out, { recursive: true });
writeFileSync(`${out}/menu.html`, shell('K2MainMenu — 2K26 tile menu',
  renderToStaticMarkup(<K2MainMenu onTile={() => undefined} />), 1100));
writeFileSync(`${out}/options.html`, shell('K2Options — Gameplay tab',
  renderToStaticMarkup(<K2Options values={defaults} onChange={() => undefined} onBack={() => undefined} />), 900));
writeFileSync(`${out}/hud2k26-live.html`, hudPage(LIVE26, 'LIVE (bridge state)'));
writeFileSync(`${out}/hud2k26-sim.html`, hudPage(SIM26, 'SIM (fallback state)'));
console.log('wrote ' + out + '/menu.html + options.html + hud2k26-live.html + hud2k26-sim.html');
