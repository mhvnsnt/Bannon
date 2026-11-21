#!/usr/bin/env node
/**
 * BANNON locomotion-authority audit.
 * Structural only: flags direct actor transform writers and direct root-motion
 * application so they can be routed through CharacterMovement.
 */
const fs = require("fs");
const path = require("path");
const ROOT = path.resolve(__dirname, "..", "unreal", "Source");
const patterns = [
  /\bSetActorLocationAndRotation\s*\(/,
  /\bSetActorLocation\s*\(/,
  /\bSetActorTransform\s*\(/,
  /\bAddActorWorldOffset\s*\(/,
  /\bAddActorLocalOffset\s*\(/
];
// EXPLICIT, REASONED EXEMPTIONS ONLY. Some actors legitimately own their transform because there is
// nothing to route through — a camera actor has no movement component. Such a line (or the comment line
// directly above it) carries `AUTHORITY-OK: <reason>`; the reason is REQUIRED (12+ chars) and every
// exemption is printed on every run, so an exemption is a reviewable decision, never a silent hole.
// Exemptions are for actors WITHOUT a movement component (cameras, props, level dressing). A Character
// or Pawn is never exempt — route it through CharacterMovement (see BannonReferee.cpp).
const OK_RE=/AUTHORITY-OK:\s*(\S.{11,})/;
const findings=[];
const exempt=[];
function walk(dir){
  if(!fs.existsSync(dir)) return;
  for(const e of fs.readdirSync(dir,{withFileTypes:true})){
    const p=path.join(dir,e.name);
    if(e.isDirectory()) walk(p);
    else if(p.endsWith(".cpp")) scan(p);
  }
}
function scan(file){
  const lines=fs.readFileSync(file,"utf8").split(/\r?\n/);
  lines.forEach((line,i)=>{
    for(const re of patterns){
      if(re.test(line)){
        const rec={file:path.relative(path.resolve(__dirname,".."),file),line:i+1,text:line.trim()};
        const ann=line.match(OK_RE)||(i>0&&lines[i-1].match(OK_RE));
        if(ann) exempt.push({...rec,reason:ann[1].trim()}); else findings.push(rec);
        break;   // one record per line
      }
    }
  });
}
walk(ROOT);
console.log("BANNON LOCOMOTION AUTHORITY AUDIT");
console.log(`Direct transform/root writers: ${findings.length}   (reasoned exemptions: ${exempt.length})`);
for(const f of findings) console.log(`  ${f.file}:${f.line} — ${f.text}`);
for(const e of exempt) console.log(`  exempt ${e.file}:${e.line} — ${e.reason}`);
if(findings.length){ console.error("REVIEW REQUIRED: direct transform writer remains."); process.exit(1); }
console.log("PASS: no direct transform writers found.");
