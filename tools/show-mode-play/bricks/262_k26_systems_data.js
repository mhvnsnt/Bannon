// VERBATIM EXTRACT from BANNON_v150.live.html (live host snapshot, see live_build_census.json)
// script block 262 of 274, 7816 chars, sha256 482df2afeef92c09…
// DO NOT EDIT the body below; the harness loads it as-is.

(function(){
'use strict';
/* __DATA_JSON__ */
var DATA = {"systems":["Defaults: archetypes / personas / appearances (8 files)","FullBodyPaintingBrushes (body-paint brushes)","PartMaterialData + SuperstarHairMaterialData (materials)","CameraOffsets / CameraPresets / CameraTripods + CasMenuPoseList","BodyTypeMatrixData + BodyTypeThumbnails","CASPartCategories + CASPartTags","LicensedItemTable","SampleDataGlobalRetainByCategory + SampleData.sample","CorrelationControl","SuperstarDataTable (CAS-to-roster link)","jtables/_MasterLookupList","CasGlobalData + SafeParts + _Global/Textures (60 .dds)","NGSS_Setting + NGSS_Setting_FTC","Male/Female pose + attire thumbnails (8 files)","CASBodyAdjustments + CASBodySetDefinitions","CASFaceStructure + CASFacialParts (+Templates)","GeneralSettings + DefaultCASData"],"editors":[{"id":"mitb","name":"Create-A-MITB","screens":"UI/Screens/CAMITB/CAMITB_Screens.jsfb","note":"Money in the Bank briefcase designer. Data: MITB/ (2 files).","fields":[{"label":"Briefcase name","placeholder":"Money in the Bank"},{"label":"Briefcase design","placeholder":"Design id","pending":"MITB data files"},{"label":"Strap color","placeholder":"#000000"}]},{"id":"video","name":"Create-A-Video","screens":"UI/Screens/CAVID/CAVID_Screens.jsfb","note":"Custom titantron / entrance video editor. Data: CAV/ (8 files).","fields":[{"label":"Video name","placeholder":"My titantron"},{"label":"Clips","placeholder":"Clip list","pending":"CAV data files"},{"label":"Music","placeholder":"Track","pending":"MusicList.jsfb"}]},{"id":"victory","name":"Create-A-Victory","screens":"UI/Screens/CAVictory/CAVictoryScreens.jsfb","note":"Victory celebration editor (motion + camera). Flow: CavMenuFlow.","fields":[{"label":"Victory motion","placeholder":"Motion id","pending":"CAVictory data files"},{"label":"Celebration name","placeholder":"My victory"}]},{"id":"sign","name":"Create-A-Sign","screens":"Main-menu tile MM_Tile_Create_Sign (no dedicated UI/Screens path in the 8,073 paths)","note":"Crowd-sign creator. No dedicated screen file found \u2014 likely inside CommunityCreations / image flow.","fields":[{"label":"Sign text","placeholder":"What the sign says"},{"label":"Sign image","placeholder":"Image slot","pending":"image system"}]},{"id":"image","name":"Create-An-Image","screens":"UI/Screens/Creations/Image/ScreenList.jsfb","note":"Custom image upload \u2014 2,000 image slots in 2K26.","fields":[{"label":"Image name","placeholder":"My logo"},{"label":"Upload","placeholder":"Choose a file"}]},{"id":"prop","name":"Create-A-Prop","screens":"CAProp/ (3 files)","note":"New 2K26 creation surface \u2014 only 3 data files catalogued.","fields":[{"label":"Prop type","placeholder":"Prop","pending":"CAProp data files"},{"label":"Prop name","placeholder":"My prop"}]}],"limits":{"source":"2K Ringside Report \u2014 Universe and Creations (2k.com) + Operation Sports 2K26 Creation Suite report","caw_save_slots":200,"body_templates":"40+","body_layers":40,"attire_layers_per_slot":60,"attire_slots":4,"create_image_slots":2000,"two_tone_hair":true,"body_morphing":true,"face_morphing_interface":"improved in 2K26"},"missingSliders":["back","buttocks","armsUpper","armsLower","legsUpper","legsLower"]};

var LS_STORE = 'bannon_2k26_creation_ext';
var enabled = true;
try{ enabled = window.localStorage.getItem(LS_STORE) !== '0'; }catch(e){}

function systems(){ return DATA.systems.slice(); }
function editors(){ return DATA.editors.slice(); }
function limits(){ return DATA.limits; }
/* Morph sliders 2K26 has that Bannon lacks — the brick exposes them so the
   creation suite can add the sliders; values come from Body_Morph files. */
function missingSliders(){ return DATA.missingSliders.slice(); }

/* ---- Editor shells (menu-only panels) ---- */
function openPanel(editorId){
  if(!enabled) return null;
  var ed = null;
  DATA.editors.forEach(function(e){ if(e.id === editorId) ed = e; });
  if(!ed) return null;
  var existing = document.getElementById('k26-creation-ext');
  if(existing) existing.remove();
  var panel = document.createElement('div');
  panel.id = 'k26-creation-ext';
  panel.style.cssText = 'position:fixed;inset:8% 6%;z-index:9999;background:#0d0d12;color:#eee;font-family:system-ui,sans-serif;border:2px solid #c9a227;border-radius:12px;padding:18px;overflow:auto;';
  var fields = ed.fields.map(function(f){
    return '<label style="display:block;margin:8px 0">' + f.label +
      (f.pending ? ' <span style="color:#c9a227;font-size:12px">(values pending ' + f.pending + ')</span>' : '') +
      '<br><input style="width:100%;padding:8px;background:#222;color:#fff" placeholder="' + (f.placeholder || '') + '"' + (f.pending ? ' disabled' : '') + '></label>';
  }).join('');
  panel.innerHTML =
    '<h2 style="margin:0 0 4px;color:#ffd700">' + ed.name + ' — WWE 2K26</h2>' +
    '<p style="margin:0 0 12px;color:#aaa;font-size:13px">' + ed.note + '</p>' +
    fields +
    '<p style="color:#888;font-size:12px">Screens: ' + ed.screens + '</p>' +
    '<button id="k26ce-close" style="padding:10px 18px;background:#333;color:#fff;border:0;border-radius:8px">Close</button>';
  document.body.appendChild(panel);
  document.getElementById('k26ce-close').addEventListener('click', function(){ panel.remove(); });
  return panel;
}
function openHub(){
  if(!enabled) return null;
  var existing = document.getElementById('k26-creation-ext');
  if(existing) existing.remove();
  var panel = document.createElement('div');
  panel.id = 'k26-creation-ext';
  panel.style.cssText = 'position:fixed;inset:8% 6%;z-index:9999;background:#0d0d12;color:#eee;font-family:system-ui,sans-serif;border:2px solid #c9a227;border-radius:12px;padding:18px;overflow:auto;';
  var cards = DATA.editors.map(function(e){
    return '<button data-ed="'+e.id+'" style="display:block;width:100%;text-align:left;margin:6px 0;padding:12px;background:#181820;color:#eee;border:1px solid #333;border-radius:8px">' +
      '<b style="color:#ffd700">' + e.name + '</b><br><span style="color:#aaa;font-size:13px">' + e.note + '</span></button>';
  }).join('');
  panel.innerHTML =
    '<h2 style="margin:0 0 4px;color:#ffd700">Creation Suite — WWE 2K26 Extended</h2>' +
    '<p style="margin:0 0 12px;color:#aaa;font-size:13px">Beyond the 54 CAW categories: ' + DATA.systems.length + ' CAS-adjacent systems · ' +
    DATA.limits.caw_save_slots + ' CAW slots · ' + DATA.limits.body_layers + ' body / ' + DATA.limits.attire_layers_per_slot + ' attire layers · ' +
    DATA.limits.create_image_slots + ' image slots · two-tone hair.</p>' + cards +
    '<p style="color:#888;font-size:12px;margin-top:12px">Missing Bannon morph sliders (2K26 has them): ' + DATA.missingSliders.join(', ') + '.</p>' +
    '<button id="k26ce-close" style="padding:10px 18px;background:#333;color:#fff;border:0;border-radius:8px">Close</button>';
  document.body.appendChild(panel);
  panel.querySelectorAll('[data-ed]').forEach(function(btn){
    btn.addEventListener('click', function(){ openPanel(btn.getAttribute('data-ed')); });
  });
  document.getElementById('k26ce-close').addEventListener('click', function(){ panel.remove(); });
  return panel;
}

window.BANNON_2K26_CREATION_EXT = {
  systems: systems, editors: editors, limits: limits, missingSliders: missingSliders,
  openPanel: openPanel, openHub: openHub,
  isEnabled: function(){ return enabled; },
  setEnabled: function(v){
    enabled = !!v;
    try{ window.localStorage.setItem(LS_STORE, enabled ? '1' : '0'); }catch(e){}
  },
  status: function(){
    return { enabled:enabled, systems:DATA.systems.length, editors:DATA.editors.length,
      limits:DATA.limits, missingSliders:DATA.missingSliders };
  }
};
try{ console.log('%c[BANNON_2K26_CREATION_EXT] live — 2K26 creation suite beyond the 54 CAW categories', 'color:#ffd700'); }catch(e){}
})();
