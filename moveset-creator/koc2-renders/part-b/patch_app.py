#!/usr/bin/env python3
"""Part B patch: wire the 155 rigged KoC2 GLBs into the moveset creator's
3D preview + flip the detail-strip MODEL line.

Input:  app.js.live (current live app.js, v9.1 + renders wiring, 3087 lines)
Output: app.js (patched)
All replacements are exact-match, asserted to hit exactly once.
"""
import glob
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
SRC = os.path.join(HERE, "app.js.live")
DST = os.path.join(HERE, "app.js")
GLB_DIR = os.path.expanduser("~/workspace/creator-koc2-renders/glb")

with open(SRC) as f:
    src = f.read()

def sub_once(old, new, label):
    global src
    n = src.count(old)
    assert n == 1, "%s: expected 1 occurrence, found %d" % (label, n)
    src = src.replace(old, new)
    print("patched:", label)

# ---- 1. KOC2_MODELS map (after the HEADSHOTS map, which ends at line 175) ----
ids = sorted(os.path.basename(p)[:-4] for p in glob.glob(os.path.join(GLB_DIR, "*.glb")))
assert len(ids) == 155, "expected 155 GLBs, found %d" % len(ids)
lines = []
for i in range(0, len(ids), 4):
    chunk = ids[i:i + 4]
    lines.append("  " + ", ".join('"%s": 1' % x for x in chunk) + ",")
koc2_map = (
    "/* Rigged KoC2 GLBs for the 3D preview (155 of 209 wrestlers — the\n"
    "   VPW2-only 54 have no KoC2 model). models/koc2/<id>.glb, 55-bone\n"
    "   armatures, Y-up meters, rest pose, feet at y~0. The KoC2 rig\n"
    "   (j1_pelvis, j2_spine, ...) does NOT match the Mixamo bone names\n"
    "   the preview clips drive, so a KoC2 model is the DISPLAY body\n"
    "   only: when a clip plays, the Bannon body swaps in (see\n"
    "   startPreview/stopPreview). Generated from glb/ filenames —\n"
    "   keep in sync with models/koc2/ on the server. */\n"
    "var KOC2_MODELS = {\n" + "\n".join(lines) + "\n};\n"
)
# HEADSHOTS ends with the "yutaka-yoshie" line + "};". Anchor on the unique
# tail of the HEADSHOTS literal.
anchor = '  "yutaka-yoshie": 1,\n};\n'
assert src.count(anchor) == 2, "HEADSHOTS tail anchor count %d" % src.count(anchor)
# The tail appears twice (PORTRAITS + HEADSHOTS end identically). Insert
# after the SECOND occurrence (HEADSHOTS).
first = src.find(anchor)
second = src.find(anchor, first + 1)
src = src[:second + len(anchor)] + koc2_map + src[second + len(anchor):]
print("patched: KOC2_MODELS map (%d ids)" % len(ids))

# ---- 2. Detail-strip MODEL line ----
sub_once(
    "'<div class=\"drow\"><span class=\"dl\">MODEL</span><span class=\"dv\">COMING — NO 3D MODEL PULLED YET</span></div>' +",
    "'<div class=\"drow\"><span class=\"dl\">MODEL</span><span class=\"dv\">' + (KOC2_MODELS[sel.id] ? \"KOC2 3D MODEL\" : \"NO 3D MODEL YET\") + \"</span></div>\" +",
    "detail-strip MODEL line",
)

# ---- 3. KoC2 display state, declared with the other model vars ----
sub_once(
    "var ringGroup = null, modelGroup = null, bannonModel = null, bannonFailed = false, bannonLoading = false;",
    "var ringGroup = null, modelGroup = null, bannonModel = null, bannonFailed = false, bannonLoading = false;\n"
    "/* KoC2 per-wrestler display models (see KOC2_MODELS): cached by id so\n"
    "   switching wrestlers never re-downloads; previewSwap tracks the\n"
    "   preview-playback body swap (startPreview/stopPreview). */\n"
    "var koc2Cache = {}, koc2Loading = {}, koc2Failed = {}, koc2BaseY = {};\n"
    "var previewSwap = false;",
    "KoC2 state vars",
)

# ---- 4. Ring-switch re-seat: KoC2 models too ----
sub_once(
    "  /* Re-seat Bannon on the new mat height (no-op before he loads). */\n"
    "  if (bannonModel && typeof bannonBaseY === \"number\") bannonModel.position.y = bannonBaseY + matY();",
    "  /* Re-seat Bannon on the new mat height (no-op before he loads). */\n"
    "  if (bannonModel && typeof bannonBaseY === \"number\") bannonModel.position.y = bannonBaseY + matY();\n"
    "  /* Same for any loaded KoC2 display model. */\n"
    "  Object.keys(koc2Cache).forEach(function (id) {\n"
    "    if (typeof koc2BaseY[id] === \"number\") koc2Cache[id].position.y = koc2BaseY[id] + matY();\n"
    "  });",
    "ring-switch KoC2 re-seat",
)

# ---- 5. setRingModel rework: KoC2 display + background Bannon load ----
old_setring = """function setRingModel(which) {
  ringMode = which;
  var chip = $("model-loading");
  if (!modelGroup) return;
  while (modelGroup.children.length) modelGroup.remove(modelGroup.children[0]);
  if (which !== "bannon") { if (chip) chip.classList.add("hidden"); return; }
  if (bannonModel) {
    modelGroup.add(bannonModel);
    if (chip) chip.classList.add("hidden");
    return;
  }
  if (bannonFailed) { if (chip) chip.classList.add("hidden"); return; }
  bannonLoading = true;
  if (chip) chip.classList.remove("hidden");
  new THREE.GLTFLoader().load("models/BANNON_repaired.glb", function (gltf) {
    fitObject(gltf.scene, 2.3);
    /* fitObject already set position.y = -box.min.y (feet at y 0);
       ADD the mat height — do NOT overwrite it (the old `= MAT_Y`
       sank him 1.15 m into the floor: his crouch pose puts his feet
       1.15 m below the model origin). The pre-mat height is kept so
       a ring switch can re-seat him on the new mat. */
    bannonBaseY = gltf.scene.position.y;
    gltf.scene.position.y = bannonBaseY + matY();
    /* Stand him toward the camera side of the ring (z +1.0): closer to
       the viewer, larger in frame, clear of the far ropes — the preview
       is about the wrestler, not the empty ring behind him. And x +0.5
       (front-right quadrant): on the two-panel slots views the panels
       cover the left 72%, so dead-centre hides him behind them. */
    gltf.scene.position.z = 1.0;
    gltf.scene.position.x = 0.5;
    bannonModel = gltf.scene;
    bannonLoading = false;
    if (chip) chip.classList.add("hidden");
    if (ringMode === "bannon") modelGroup.add(bannonModel);
    render();
  }, undefined, function () { bannonFailed = true; bannonLoading = false; if (chip) chip.classList.add("hidden"); render(); });
}"""

new_setring = """/* Which KoC2 model (if any) should be on display right now: the
   selected wrestler's, unless a preview clip owns the ring body
   (previewSwap — clips drive Mixamo bone names, which the KoC2 rig
   doesn't have) or practice is staging both Bannon bodies. */
function displayKoc2Id() {
  if (previewSwap) return null;
  if (state.view === "practice") return null;
  var id = state.wrestler;
  return (id && KOC2_MODELS[id] && !koc2Failed[id]) ? id : null;
}
/* Load the Bannon body (no scene add): the preview player needs it even
   while a KoC2 model is on display, and the display path needs it as
   the fallback. Idempotent — the load callback seats it only if Bannon
   is the current display body. */
function ensureBannonModel() {
  if (bannonModel || bannonFailed || bannonLoading) return;
  bannonLoading = true;
  new THREE.GLTFLoader().load("models/BANNON_repaired.glb", function (gltf) {
    fitObject(gltf.scene, 2.3);
    /* fitObject already set position.y = -box.min.y (feet at y 0);
       ADD the mat height — do NOT overwrite it (the old `= MAT_Y`
       sank him 1.15 m into the floor: his crouch pose puts his feet
       1.15 m below the model origin). The pre-mat height is kept so
       a ring switch can re-seat him on the new mat. */
    bannonBaseY = gltf.scene.position.y;
    gltf.scene.position.y = bannonBaseY + matY();
    /* Stand him toward the camera side of the ring (z +1.0): closer to
       the viewer, larger in frame, clear of the far ropes — the preview
       is about the wrestler, not the empty ring behind him. And x +0.5
       (front-right quadrant): on the two-panel slots views the panels
       cover the left 72%, so dead-centre hides him behind them. */
    gltf.scene.position.z = 1.0;
    gltf.scene.position.x = 0.5;
    bannonModel = gltf.scene;
    bannonLoading = false;
    var chip = $("model-loading");
    if (chip) chip.classList.add("hidden");
    if (ringMode === "bannon" && !displayKoc2Id()) modelGroup.add(bannonModel);
    render();
  }, undefined, function () { bannonFailed = true; bannonLoading = false; var chip = $("model-loading"); if (chip) chip.classList.add("hidden"); render(); });
}
function setRingModel(which) {
  ringMode = which;
  var chip = $("model-loading");
  if (!modelGroup) return;
  while (modelGroup.children.length) modelGroup.remove(modelGroup.children[0]);
  if (which !== "bannon") { if (chip) chip.classList.add("hidden"); return; }
  var kid = displayKoc2Id();
  if (kid) {
    /* The selected wrestler's own KoC2 model is the display body.
       Bannon still loads in the background — previews swap him in. */
    ensureBannonModel();
    if (koc2Cache[kid]) {
      modelGroup.add(koc2Cache[kid]);
      if (chip) chip.classList.add("hidden");
      return;
    }
    if (koc2Loading[kid]) { if (chip) chip.classList.remove("hidden"); return; }
    koc2Loading[kid] = true;
    if (chip) chip.classList.remove("hidden");
    new THREE.GLTFLoader().load("models/koc2/" + kid + ".glb", function (gltf) {
      fitObject(gltf.scene, 2.3);
      /* KoC2 GLBs are Y-up meters, rest pose, feet at y~0 — fitObject
         seats them the same way as Bannon. They face +Z (measured
         from the mesh: nose/toe box on +Z), i.e. straight at the
         camera — no rotation needed, unlike Bannon (+X). */
      koc2BaseY[kid] = gltf.scene.position.y;
      gltf.scene.position.y = koc2BaseY[kid] + matY();
      gltf.scene.position.z = 1.0;
      gltf.scene.position.x = 0.5;
      koc2Cache[kid] = gltf.scene;
      koc2Loading[kid] = false;
      if (chip) chip.classList.add("hidden");
      /* Seat it only if it's still the wanted display model — the
         user may have switched wrestlers or started a preview
         while it loaded. */
      if (ringMode === "bannon" && displayKoc2Id() === kid) modelGroup.add(koc2Cache[kid]);
      render();
    }, undefined, function () {
      koc2Failed[kid] = true; koc2Loading[kid] = false;
      if (chip) chip.classList.add("hidden");
      render();  // re-evaluates: displayKoc2Id() is null now → Bannon
    });
    return;
  }
  if (bannonModel) {
    modelGroup.add(bannonModel);
    if (chip) chip.classList.add("hidden");
    return;
  }
  if (bannonFailed) { if (chip) chip.classList.add("hidden"); return; }
  if (chip) chip.classList.remove("hidden");
  ensureBannonModel();
}"""
sub_once(old_setring, new_setring, "setRingModel KoC2 display + ensureBannonModel")

# ---- 6a. Preview start: swap the display body to Bannon for playback ----
sub_once(
    "    function begin() {\n"
    "      preview = { moveId: moveId, clip: clip, start: performance.now(), bones: bones, base: base };\n"
    "      previewChip(\"PREVIEWING: \" + name.toUpperCase(), true);\n"
    "    }",
    "    function begin() {\n"
    "      preview = { moveId: moveId, clip: clip, start: performance.now(), bones: bones, base: base };\n"
    "      previewChip(\"PREVIEWING: \" + name.toUpperCase(), true);\n"
    "      /* Clips drive Mixamo bone names — only the Bannon body can play\n"
    "         them. Swap the display body to Bannon for playback; the KoC2\n"
    "         model comes back when the preview stops. */\n"
    "      previewSwap = true;\n"
    "      setRingModel(ringMode);\n"
    "    }",
    "preview begin() swap to Bannon",
)

# ---- 6b. Preview stop: restore the KoC2 display model ----
sub_once(
    "function stopPreview() {\n"
    "  if (!preview) { previewChip(null); return; }\n"
    "  restoreBase(preview.bones.attacker, preview.base.attacker);\n"
    "  if (preview.bones.receiver && preview.base.receiver) restoreBase(preview.bones.receiver, preview.base.receiver);\n"
    "  if (oppModel && !practiceStaged) oppModel.visible = false;\n"
    "  preview = null;\n"
    "  previewChip(null);\n"
    "}",
    "function stopPreview() {\n"
    "  if (!preview) {\n"
    "    previewChip(null);\n"
    "    /* Defensive: if the swap flag outlived the preview, restore the display. */\n"
    "    if (previewSwap) { previewSwap = false; setRingModel(ringMode); }\n"
    "    return;\n"
    "  }\n"
    "  restoreBase(preview.bones.attacker, preview.base.attacker);\n"
    "  if (preview.bones.receiver && preview.base.receiver) restoreBase(preview.bones.receiver, preview.base.receiver);\n"
    "  if (oppModel && !practiceStaged) oppModel.visible = false;\n"
    "  preview = null;\n"
    "  previewChip(null);\n"
    "  /* Playback done — restore the KoC2 display model, if there is one. */\n"
    "  if (previewSwap) { previewSwap = false; setRingModel(ringMode); }\n"
    "}",
    "stopPreview() restore KoC2",
)

with open(DST, "w") as f:
    f.write(src)
print("wrote", DST, len(src.splitlines()), "lines")
