// Build a STANDALONE verification page for the WE theme + layout.
// Why: the full 4.3MB engine takes 4-10 min to boot under VM load (load 30-58
// this evening) and the capture couldn't reach a fight. The standalone page is
// the REAL engine menu/HUD DOM (byte-for-byte from BANNON_v150.html) + the REAL
// engine <style> blocks + the REAL new bricks — only the 3D engine JS is absent.
// Menu shots are therefore faithful; the HUD shot is STAGED (bar widths set by
// hand, dark backdrop instead of the 3D ring) and is labeled as such everywhere
// it lands. A live-fight HUD capture is still owed when load allows.
const fs = require('fs');
const path = require('path');

const W = '/home/hatch/workspace/bannon-we-theme';
const html = fs.readFileSync(path.join(W, 'test/BANNON_v150.html'), 'utf8');

// 1. All engine <style> blocks (verified: exactly 6, all real blocks).
const styles = [];
const re = /<style>[\s\S]*?<\/style>/g;
let m;
while ((m = re.exec(html))) styles.push(m[0]);
if (styles.length !== 6) throw new Error('expected 6 style blocks, got ' + styles.length);

// 2. The body DOM: from #gameCanvas to just before the first <script> after it.
const lines = html.split('\n');
let start = -1, end = -1;
for (let i = 0; i < lines.length; i++) {
  if (start < 0 && lines[i].includes('id="gameCanvas"')) start = i;
  else if (start >= 0 && end < 0 && lines[i].includes('<script')) { end = i; break; }
}
if (start < 0 || end < 0) throw new Error('DOM range not found: ' + start + ' ' + end);
const dom = lines.slice(start, end).join('\n');
for (const id of ['mainMenu', 'playMenu', 'pauseMenu', 'winnerMenu', 'hud', 'p1-wrap', 'p2-wrap']) {
  if (!dom.includes('id="' + id + '"')) throw new Error('DOM missing #' + id);
}

// 3. The two NEW bricks (workdir root = what lands).
const themes = fs.readFileSync(path.join(W, 'BANNON_UI_THEMES.js'), 'utf8');
const layouts = fs.readFileSync(path.join(W, 'BANNON_MENU_LAYOUTS.js'), 'utf8');
if (!themes.includes("'we': {") || !layouts.includes("'we': {")) throw new Error('bricks lack we entry');

const page = `<!DOCTYPE html>
<html lang="en"><head><meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>BANNON WE standalone verification</title>
${styles.join('\n')}
<style>
/* harness-only: dark arena-ish backdrop so the staged HUD shot isn't void black */
body{ background: radial-gradient(1200px 600px at 50% 0%, #1c2233 0%, #0a0c12 55%, #05070d 100%); }
#gameCanvas{ display:none; }
</style>
</head><body>
${dom}
<script>
try{
  window.localStorage.setItem('bannon_ui_theme_menu','we');
  window.localStorage.setItem('bannon_ui_theme_hud','we');
  window.localStorage.setItem('bannon_ui_layout','we');
}catch(e){}
</script>
<script>${themes}</script>
<script>${layouts}</script>
<script>
// Harness helpers (standalone only — NOT part of the bricks).
window.__show = function(id){
  ['mainMenu','playMenu','pauseMenu','winnerMenu'].forEach(function(x){
    var el = document.getElementById(x);
    if (el) el.classList.toggle('hidden', x !== id);
  });
  var hud = document.getElementById('hud');
  if (hud) hud.style.display = 'none';
};
window.__stageHud = function(){
  ['mainMenu','playMenu','pauseMenu','winnerMenu'].forEach(function(x){
    var el = document.getElementById(x);
    if (el) el.classList.add('hidden');
  });
  var hud = document.getElementById('hud');
  if (hud) hud.style.display = 'block';
  // The real engine hides the touch controls on desktop; the standalone has
  // no engine JS to do it, so hide them here to match the real desktop HUD.
  var mc = document.getElementById('mobileControls');
  if (mc) mc.style.display = 'none';
  // Stage bar widths to mirror the real WE shot (one fighter hurt, one fresh).
  var p1hp = document.getElementById('p1-hp'), p2hp = document.getElementById('p2-hp');
  var p1st = document.getElementById('p1-stam'), p2st = document.getElementById('p2-stam');
  if (p1hp) p1hp.style.width = '100%';
  if (p2hp) p2hp.style.width = '62%';
  if (p1st) p1st.style.width = '100%';
  if (p2st) p2st.style.width = '71%';
  var t = document.getElementById('timer');
  if (t) t.textContent = '7:52';
  var ann = document.getElementById('announcer');
  if (ann) ann.style.opacity = '0';
};
</script>
</body></html>`;

fs.writeFileSync(path.join(W, 'test/standalone.html'), page);
console.log('standalone.html written:', page.length, 'bytes; styles:', styles.length, '; DOM lines:', end - start);
