// Headless smoke test for the viewer: stub DOM + localStorage, run the real
// viewer script, drive selectMove/render across representative moves.
const fs = require("fs");
const script = fs.readFileSync("/tmp/viewer_check.js", "utf8");

function ctxStub() {
  return {
    fillStyle: "", strokeStyle: "", lineWidth: 0, lineCap: "", lineJoin: "",
    font: "", textAlign: "",
    clearRect(){}, fillRect(){}, fillText(){}, beginPath(){}, moveTo(){},
    lineTo(){}, stroke(){}, arc(){}, fill(){},
  };
}
class El {
  constructor(id) {
    this.id = id; this.style = {}; this.textContent = ""; this.innerHTML = "";
    this.value = ""; this.max = 0; this.children = [];
    this.classList = { add(){}, remove(){}, toggle(){} };
    this.onclick = null; this.oninput = null; this.onchange = null;
    if (id === "cv2k" || id === "cvban") { this.width = 560; this.height = 430; }
  }
  appendChild(c) { this.children.push(c); return c; }
  getContext() { return ctxStub(); }
  click() { if (this.onclick) this.onclick({ preventDefault(){} }); }
}
const els = {};
global.document = {
  getElementById: (id) => (els[id] ||= new El(id)),
  createElement: (tag) => new El(tag),
  addEventListener: () => {},
};
global.localStorage = {
  _s: {},
  getItem(k) { return this._s[k] ?? null; },
  setItem(k, v) { this._s[k] = String(v); },
};

eval(script + "\n;\n" + `
function assert(cond, msg) { if (!cond) { console.error("FAIL:", msg); process.exit(1); } console.log("ok:", msg); }
assert(typeof DATA === "object" && DATA.moves.length === 175, "175 moves loaded");
assert(cur.id === "gore", "default move is gore");
assert(stops.length >= 5, "gore has >=5 stops, got " + stops.length + ": " + stops.map(s => s.label).join(","));
assert(cur.ban_fk && cur.ban_fk.att.kf.length === 5, "gore has 5 sampled AKI attacker kfs");

// drive every representative move through selectMove + render, both views
const probe = ["gore", "chokeslam", "deadlift_german", "crowd_roar", "piledriver",
               "german_suplex", "ankle_lock", "wake_up_call", "moonsault_verdict",
               "spinout_power_bomb_pin", "camel_clutch_hold", "frog_splash"];
for (const id of probe) {
  selectMove(id);
  assert(cur.id === id, "selectMove(" + id + ")");
  render();
  view = "side"; render();
  view = "front"; render();
  for (let i = 0; i < stops.length; i++) { stopIdx = i; render(); }
  console.log("  " + id + ": stops=" + stops.map(s => s.label).join(",") +
    " ban=" + cur.ban.status + " ban_fk=" + !!cur.ban_fk + " cov=" + cur.cov);
}
for (const m of DATA.moves) { selectMove(m.id); render(); }
console.log("ok: all 175 moves render without throwing");
$("filter").value = "needs"; renderList();
assert(filtered.length > 0, "needs filter non-empty: " + filtered.length);
$("filter").value = "none"; renderList();
assert(filtered.length === 26, "none filter = 26, got " + filtered.length);
$("filter").value = "all"; $("search").value = "choke"; renderList();
assert(filtered.some(m => m.id === "chokeslam"), "search finds chokeslam");
selectMove("gore");
$("note").value = "test note";
$("confirmOk").click();
assert(review.gore && review.gore.v === "ok", "confirm ok stored");
assert(JSON.parse(localStorage.getItem("bannon-move-review-v1")).gore.v === "ok", "confirm persisted");
console.log("ALL VIEWER SMOKE TESTS PASSED");
`);
