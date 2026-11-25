var LIFTPHYS_MODEL = (function(){
  var K = { F:0.00970, R:0.00091, TC:6.0, LD:10, LR:10, LOAD_SCALE:0.62, HILL_K:0.25, L_REF:0.60, SINK:1.6,
            G:9.81, FOOT_HALF:0.13, STANCE_HALF:0.17, KP:2.2, KD:1.4, DT:1/120, MAX_BODY_VEL:3.8, DMG_SCALE:8.0 };
  var OUT = { HOISTING:0, CLEAN:1, STRUGGLE:2, DROPPED:3, COLLAPSE:4, CRASH:5, STALL:6 };
  var NAMES = ['hoisting','clean','struggle','dropped','collapse','crash','stall'];
  function cl(v,lo,hi){ return v<lo?lo:(v>hi?hi:v); }
  function fatigue(){ return { MA:0, MR:1, MF:0 }; }
  function fatigueStep(m, TL, dt){
    TL = cl(TL,0,1); var C;
    if (m.MA < TL) C = (m.MR > TL - m.MA) ? K.LD*(TL - m.MA) : K.LD*m.MR;
    else C = K.LR*(TL - m.MA);
    var F = K.F*K.TC, R = K.R*K.TC;
    var dMA = C - F*m.MA, dMR = -C + R*m.MF, dMF = F*m.MA - R*m.MF;
    m.MA = cl(m.MA + dMA*dt, 0, 1); m.MR = cl(m.MR + dMR*dt, 0, 1); m.MF = cl(m.MF + dMF*dt, 0, 1);
    var s = m.MA + m.MR + m.MF; if (s > 1e-6){ m.MA/=s; m.MR/=s; m.MF/=s; }
  }
  function available(m){ return m.MA + m.MR; }
  function targetLoad(sr, stam01, resist01){
    sr = sr < 0.05 ? 0.05 : sr;
    return K.LOAD_SCALE*(1 + 0.45*cl(resist01,0,1)) / (sr*(0.72 + 0.28*cl(stam01,0,1)));
  }
  function resistance(poise01, stam01, conscious, mash01){
    if (!conscious) return 0;
    return cl(0.6*cl(poise01,0,1)*(0.35 + 0.65*cl(stam01,0,1)) + 0.4*cl(mash01,0,1), 0, 1);
  }
  function hillRate(L){
    if (L < 1){ var v=(1-L)/(1+L/K.HILL_K), vref=(1-K.L_REF)/(1+K.L_REF/K.HILL_K); return v/vref > 1 ? 1 : v/vref; }
    var s = -K.SINK*(L-1); return s < -1.5 ? -1.5 : s;
  }
  function sim(){ return { h:0, th:0, thd:0, ph:0, phd:0, t:0, peakH:0, overT:0, L:0, maxL:0, teeter:0, maxTeeter:0, hc:1, reached:false, outcome:0 }; }
  function failed(s){ return s.outcome >= OUT.DROPPED; }
  // in: {massA, massV, strengthRatio, stam01, resist01, liftDur}
  function step(s, m, inp, dt){
    if (failed(s)) return false;
    s.t += dt;
    var TL = targetLoad(inp.strengthRatio, inp.stam01, inp.resist01);
    var av = available(m) < 0.02 ? 0.02 : available(m);
    s.L = TL/av; if (s.L > s.maxL) s.maxL = s.L;
    fatigueStep(m, s.h < 1 ? TL*1.15 : TL, dt);
    var rate = hillRate(s.L);
    var T = inp.liftDur < 0.2 ? 0.2 : inp.liftDur;
    if (s.h < 1 || rate < 0) s.h = cl(s.h + rate*dt/T, 0, 1);
    if (s.h > s.peakH) s.peakH = s.h;
    var M = inp.massA + inp.massV;
    s.hc = (inp.massA*0.95 + inp.massV*(1.05 + 0.85*s.h))/M;
    var w0sq = K.G/s.hc, w0 = Math.sqrt(w0sq);
    var ths = K.FOOT_HALF/s.hc, phs = K.STANCE_HALF/s.hc;
    var spare = cl((1 - s.L)/0.4, 0.35, 1);
    var share = inp.massV/M;
    var legs = cl(s.h/0.3, 0, 1);                       // his feet are still on the mat below h=0.3
    var A = ths*(0.10 + 0.85*cl(inp.resist01,0,1))*share*2*legs;
    var t = s.t;
    var dth = A*(Math.sin(2.3*t) + 0.6*Math.sin(3.7*t+1.1) + 0.3*Math.sin(6.1*t+2.3))/1.9;
    var dph = A*0.8*(Math.sin(1.7*t+0.4) + 0.5*Math.sin(4.3*t+2.0))/1.5;
    var u = cl(K.KP*s.th + K.KD*s.thd/w0, -ths*spare, ths*spare);
    s.thd += w0sq*(s.th - u + dth)*dt; s.th += s.thd*dt;
    var v = cl(K.KP*s.ph + K.KD*s.phd/w0, -phs*spare, phs*spare);
    s.phd += w0sq*(s.ph - v + dph)*dt; s.ph += s.phd*dt;
    s.teeter = Math.max(Math.abs(s.th)/ths, Math.abs(s.ph)/phs);
    if (s.teeter > s.maxTeeter) s.maxTeeter = s.teeter;
    if (s.L >= 1) s.overT += dt; else s.overT = Math.max(0, s.overT - 2*dt);
    if (s.teeter > 1)                                  { s.outcome = OUT.CRASH;    return false; }
    if (s.h >= 0.5 && (s.L >= 1.25 || s.overT > 0.6))  { s.outcome = OUT.COLLAPSE; return false; }
    if (s.peakH > 0.3 && s.h < 0.12)                   { s.outcome = OUT.DROPPED;  return false; }
    if (s.peakH <= 0.3 && s.overT > 1.5)               { s.outcome = OUT.STALL;    return false; }
    if (!s.reached && s.h >= 1){ s.reached = true; s.outcome = (s.maxL > K.L_REF + 0.05 || s.maxTeeter > 0.35) ? OUT.STRUGGLE : OUT.CLEAN; }
    return true;
  }
  var BOTCH = { DROPPED:0, COLLAPSE:1, CRASH:2 };
  function clampLen(v, mx){ var l=Math.sqrt(v[0]*v[0]+v[1]*v[1]+v[2]*v[2]); if (l>mx && l>0){ var k=mx/l; return [v[0]*k,v[1]*k,v[2]*k]; } return v; }
  // mirrors bannon_weapon.h botchRelease()
  function botchRelease(k, facing, th, thd, ph, phd, h, hc){
    var f = facing < 0 ? -1 : 1, hh = cl(h,0,1), r = {};
    if (k === BOTCH.DROPPED){
      r.victimVel=[f*0.15, -0.25-0.5*hh, 0]; r.lifterKnock=0; r.lifterDir=f;
      r.victimDmg=(20+60*hh)*K.DMG_SCALE*0.5; r.lifterDmg=0; r.staminaCost=14;
    } else if (k === BOTCH.COLLAPSE){
      r.victimVel=[f*0.25, -0.9-0.6*hh, ph*2.0]; r.lifterKnock=1.0; r.lifterDir=-f;
      r.victimDmg=(40+90*hh)*K.DMG_SCALE*0.5; r.lifterDmg=45*K.DMG_SCALE*0.5; r.staminaCost=22;
    } else {
      var s = th < 0 ? -1 : 1, hcc = hc < 0.3 ? 0.3 : hc;
      var ths = K.FOOT_HALF/hcc, phs = K.STANCE_HALF/hcc;
      var lateral = Math.abs(ph)/phs > Math.abs(th)/ths;
      var vt = Math.abs(lateral ? phd : thd)*hc + 0.8; if (vt < 1) vt = 1;
      var sz = ph < 0 ? -1 : 1;
      r.victimVel = lateral ? [f*s*0.3, -0.5-0.4*hh, sz*vt] : [f*s*vt, -0.5-0.4*hh, sz*Math.abs(phd)*hc*0.6];
      var kn = 0.6*vt; r.lifterKnock = kn < 0.8 ? 0.8 : (kn > 2.2 ? 2.2 : kn); r.lifterDir = f*s;
      r.victimDmg=(60+120*hh)*K.DMG_SCALE*0.5; r.lifterDmg=30*K.DMG_SCALE*0.5; r.staminaCost=26;
    }
    r.victimVel = clampLen(r.victimVel, K.MAX_BODY_VEL);
    return r;
  }
  return { BOTCH:BOTCH, botchRelease:botchRelease, K:K, OUT:OUT, NAMES:NAMES, fatigue:fatigue, fatigueStep:fatigueStep, available:available, targetLoad:targetLoad,
           resistance:resistance, hillRate:hillRate, sim:sim, step:step, failed:failed };
})();