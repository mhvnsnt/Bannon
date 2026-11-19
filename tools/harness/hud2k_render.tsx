// tools/harness/hud2k_render.tsx — standalone HUD2K render check.
//
// Renders HUD2K to static HTML with (a) a LIVE bridge-shaped state (the
// exact shape BANNON_HUD_BRIDGE.getState() posts) and (b) the SIM fallback
// state GameClient uses when the bridge is not posting. Proves the
// component renders without crashing on real bridge data, and produces
// screenshots for eyes-on review. Bundle with esbuild (tsx ignores the
// tsconfig jsx setting and compiles classic, which HUD2K — automatic
// runtime, no React import — cannot run under):
//   node_modules/.bin/esbuild tools/harness/hud2k_render.tsx --bundle \
//     --platform=node --format=cjs --jsx=automatic --outfile=/tmp/hud2k/bundle.cjs
//   node /tmp/hud2k/bundle.cjs /tmp/hud2k
// Then generate the real Tailwind CSS for the markup and screenshot:
//   node_modules/.bin/tailwindcss -i tools/harness/hud2k_input.css \
//     -o /tmp/hud2k/hud.css --content /tmp/hud2k/live.html --content /tmp/hud2k/sim.html
//   node tools/harness/hud2k_shot.cjs /tmp/hud2k
import React from 'react';
import { writeFileSync, mkdirSync } from 'node:fs';
import { renderToStaticMarkup } from 'react-dom/server';
import { HUD2K, type HudState } from '../../src/components/wwe2k/HUD2K';

// A mid-match live state, exactly as the bridge posts it: 2 finisher
// stocks banked, signature + finisher ready, left arm dislocated (100),
// Resiliency payback ready, full meters from a real fight.
const LIVE: HudState = {
  finisherMeter: 2,
  signatureReady: true,
  finisherReady: true,
  limbDamage: { head: 0, torso: 0, leftArm: 100, rightArm: 0, leftLeg: 0, rightLeg: 0 },
  vitality: 62,
  specialMeter: 80,
  paybackName: 'Resiliency',
  paybackReady: true,
  stamina: 74,
  cooldownSeconds: 0,
  danger: false,
  managers: [],
};

// The SIM fallback GameClient renders when the bridge is not posting.
const SIM: HudState = {
  finisherMeter: 0,
  signatureReady: false,
  finisherReady: false,
  limbDamage: { head: 0, torso: 0, leftArm: 0, rightArm: 0, leftLeg: 0, rightLeg: 0 },
  vitality: 100,
  specialMeter: 0,
  paybackName: '',
  paybackReady: false,
  stamina: 100,
  cooldownSeconds: 0,
  danger: false,
  managers: [],
};

function page(state: HudState, label: string): string {
  const hud = renderToStaticMarkup(<HUD2K state={state} />);
  return `<!doctype html><html><head><meta charset="utf-8"><title>HUD2K — ${label}</title>`
    + `<link rel="stylesheet" href="hud.css"></head>`
    + `<body style="margin:0;background:#111">`
    // Fake ring backdrop so the HUD reads as it would over the game.
    + `<div style="position:relative;width:1280px;height:800px;background:radial-gradient(ellipse at 50% 40%,#2a2a35,#0a0a0f)">`
    + `<div style="position:absolute;top:8px;left:12px;color:#666;font:11px monospace">HUD2K — ${label}</div>`
    + hud
    + `</div></body></html>`;
}

const out = process.argv[2] || '/tmp/hud2k';
mkdirSync(out, { recursive: true });
writeFileSync(`${out}/live.html`, page(LIVE, 'LIVE (bridge state)'));
writeFileSync(`${out}/sim.html`, page(SIM, 'SIM (fallback state)'));
console.log('wrote ' + out + '/live.html + sim.html');
