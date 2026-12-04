import sys

def apply_edits(path, out):
    s = open(path, encoding='utf-8').read()
    n0 = len(s)
    def rep(old, new, tag):
        nonlocal s
        c = s.count(old)
        assert c == 1, "%s: count=%d for %r" % (tag, c, old[:60])
        s = s.replace(old, new)
        print("  %s: ok" % tag)
    def span(start_anchor, end_anchor, new, tag):
        nonlocal s
        assert s.count(start_anchor) == 1, "%s: start anchor count=%d" % (tag, s.count(start_anchor))
        i = s.find(start_anchor)
        j = s.find(end_anchor, i)
        assert j >= 0, "%s: end anchor not found" % tag
        s = s[:i] + new + s[j+len(end_anchor):]
        print("  %s: ok" % tag)

    # (a) CAMERA — broadcast eye over the crowd, phone closer not further
    rep("const tgtY = (lowAction ? 1.55 : 1.9) + RING.floorY + CAM_CFG.height;",
        "const tgtY = (lowAction ? 3.0 : 3.6) + RING.floorY + CAM_CFG.height;   // v2 playtest: was 1.55/1.9 — the eye sat at crowd-head height and the near stands filled the phone screen",
        "camera-tgtY")
    rep("if (portrait) dist += 2.6;",
        "if (portrait) dist += 0.5;   // v2 playtest: was +2.6 — pushed the phone camera deeper into the stands",
        "camera-portrait-dist")
    # (f) ARENA LIGHTS — dim the washout
    rep("const key=new THREE.DirectionalLight(0xfff5e0, cold?1.85:2.20);",
        "const key=new THREE.DirectionalLight(0xfff5e0, cold?1.0:1.2);   // v2 playtest: was 1.85/2.20 — part of the white washout",
        "light-key")
    rep("const rim=new THREE.DirectionalLight(accentCol, cold?1.80:2.00);",
        "const rim=new THREE.DirectionalLight(accentCol, cold?0.9:0.8);   // v2 playtest: was 1.80/2.00",
        "light-rim")
    rep("const spot=new THREE.SpotLight(0xffffff, cold?1.4:2.0, 30, Math.PI/5.5, 0.25);",
        "const spot=new THREE.SpotLight(0xffffff, cold?0.8:1.0, 30, Math.PI/5.5, 0.25);   // v2 playtest: was 1.4/2.0",
        "light-spot")
    rep("const warm=new THREE.PointLight(accentCol, 0.75, 16);",
        "const warm=new THREE.PointLight(accentCol, 0.4, 16);   // v2 playtest: was 0.75",
        "light-warm")
    rep("const apronGlow=new THREE.PointLight(accentCol, 0.50, 8);",
        "const apronGlow=new THREE.PointLight(accentCol, 0.3, 8);   // v2 playtest: was 0.50",
        "light-apronGlow")
    rep("const sl=new THREE.SpotLight(col, 2.4, 34, Math.PI/9, 0.5, 1.2);",
        "const sl=new THREE.SpotLight(col, 1.0, 34, Math.PI/9, 0.5, 1.2);   // v2 playtest: was 2.4",
        "light-stage1")
    rep("const sl0=new THREE.SpotLight(acc, 2.2, 26, Math.PI/6, 0.4);",
        "const sl0=new THREE.SpotLight(acc, 0.9, 26, Math.PI/6, 0.4);   // v2 playtest: was 2.2",
        "light-stage2")
    # (f) BLOOM + EXPOSURE
    rep("const bloom=new THREE.UnrealBloomPass(new THREE.Vector2(window.innerWidth*pxRatio, window.innerHeight*pxRatio), 1.35, 0.52, 0.72);",
        "const bloom=new THREE.UnrealBloomPass(new THREE.Vector2(window.innerWidth*pxRatio, window.innerHeight*pxRatio), 0.45, 0.52, 0.85);   // v2 playtest: was strength 1.35 / threshold 0.72 — the white/yellow washout",
        "bloom")
    rep("renderer.toneMappingExposure = 1.22;",
        "renderer.toneMappingExposure = 1.0;",
        "exposure-122")
    rep("// slightly hot \u2014 arena lights are bright",
        "// v2 playtest: was 1.22 (hot)",
        "exposure-122-comment")
    rep("renderer.toneMappingExposure = 1.18;",
        "renderer.toneMappingExposure = 1.0;   // v2 playtest: was 1.18",
        "exposure-118")
    # (g) APRON — no canvas-drawn brand text
    span("g.font='bold 66px Arial Black, sans-serif';",
         "g.globalAlpha=1;",
         "// v2 playtest: no canvas-drawn brand text on the apron — the show's apron image (paintOnto,\n  // below) is the branding, and without it the band stays plain. Preset labels are internal IDs.",
         "apron-text")
    # (g) TITANTRON — no canvas-drawn label/tagline
    span("g.font='bold 108px Arial Black, sans-serif';",
         "if(tagline){ g.font='bold 30px Arial, sans-serif'; g.globalAlpha=0.85; g.fillStyle='#e8e8ee'; g.fillText(tagline,256,196); g.globalAlpha=1; }",
         "// v2 playtest: no canvas-drawn label on the titantron — the show's titantron image (below)\n  // is the branding, and without it the screen stays dark with the accent glow. Preset labels\n  // are internal IDs. (The animated entrance name is drawn by BANNON_TRON.draw, not here.)",
         "tron-text")
    # (a) GRAPPLE WATCHDOG — a hold with no input must never strand the match
    rep("  if (this._liftMinT > 0) this._liftMinT = Math.max(0, this._liftMinT - dt * speedF);",
        "  if (this._liftMinT > 0) this._liftMinT = Math.max(0, this._liftMinT - dt * speedF);\n"
        "  // GRAPPLE WATCHDOG (v2 playtest): a hold with no input must never strand the match — the\n"
        "  // grabbed fighter's escape only runs in stage 1, and a stage-2/3 hold waits forever for a\n"
        "  // deliver press. 6s of game time in one stage is far beyond any deliberate hold/reposition:\n"
        "  // stage 2/3 auto-delivers, stage 1 breaks apart.\n"
        "  if (this.state==='grab' && this.grappling && this.stateTime > 6){\n"
        "    try{\n"
        "      if (this.grappleStage >= 2 && typeof this.grappleDeliver==='function'){ this.grappleDeliver('slam', 0); }\n"
        "      else { var _gt=this.grabTarget; this.grappling=false; this.grappleStage=0; this.state='idle'; this.stateTime=0; this.grabTarget=null; if(_gt){ _gt.grabbedBy=null; if(_gt.state==='grabbed'){ _gt.state='idle'; _gt.stateTime=0; } } }\n"
        "    }catch(e){}\n"
        "  }",
        "grapple-watchdog")
    # (b) AI GATE — the CPU does not attack a fighter still walking in
    rep("    for (const f of fighters){ if (_combat && f && !f.isPlayer && f.updateAI){",
        "    // v2 playtest: the CPU does not attack a fighter still walking in — the entrance is a\n"
        "    // ceremony, not an ambush. (The player can still start a brawl: any input skips it.)\n"
        "    var _anyEntering = fighters.some(function(_ef){ return _ef && _ef._entering; });\n"
        "    for (const f of fighters){ if (_combat && !_anyEntering && f && !f.isPlayer && f.updateAI){",
        "ai-entrance-gate")
    open(out, 'w', encoding='utf-8').write(s)
    print("%s -> %s: %d -> %d bytes" % (path, out, n0, len(s)))

apply_edits('repo_BANNON_v150.html', 'fixed_BANNON_v150.html')
apply_edits('repo_BANNON_v150.src.html', 'fixed_BANNON_v150.src.html')
print("ALL EDITS APPLIED")
