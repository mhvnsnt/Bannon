// W3b: Wrestling Empire match engine + promo engine laws (bannon_we_match.h,
// bannon_we_promo.h). Every check pins a number measured from the v1.77
// decompile; the anchors are in the headers.
#include "bannon_we_match.h"
#include "bannon_we_promo.h"
#include <cstdio>
#include <cmath>
#include <cstring>
using namespace bannon;
int main(){
  int fails=0;
  auto check=[&](const char*n,bool ok,const char*d){ printf("[%s] %s %s\n",ok?"ok":"FAIL",n,d); if(!ok)fails++; };
  auto near=[&](float a,float b){ return std::fabs(a-b)<0.001f; };

  // ── stats ──
  check("stats", std::strcmp(weStatName(0),"Health")==0 && std::strcmp(weStatName(1),"Popularity")==0 &&
        std::strcmp(weStatName(2),"Strength")==0 && std::strcmp(weStatName(6),"Attitude")==0 &&
        std::strcmp(weStatName(9),"Unknown")==0, "stat names 0-6");

  // ── match rules + description ──
  {
    WeMatchRules r;
    char aim[128], cond[512];
    weMatchRulesDescribe(r, aim, sizeof aim, cond, sizeof cond);
    check("rules-default", std::strcmp(aim,"First fall wins")==0 &&
          std::strstr(cond,"count-out outside the ring")!=nullptr &&
          std::strstr(cond,"weapons illegal")!=nullptr &&
          std::strstr(cond,"15 minute time limit")!=nullptr, aim);
    check("rules-pins", wePinAllowed(r) && weSubAllowed(r) && weDqPossible(r), "default allows pin/sub/DQ");
    r.fallType = WE_FALL_NONE;
    check("rules-no-falls", !wePinAllowed(r) && !weSubAllowed(r), "fall type 0 allows neither pin nor sub");
    r.fallType = WE_FALL_PIN;
    check("rules-pin-only", wePinAllowed(r) && !weSubAllowed(r), "fall type 1 is pin only");
    r.format = WE_FMT_IRON_MAN; r.timeLimitMin = 30;
    weMatchRulesDescribe(r, aim, sizeof aim, cond, sizeof cond);
    check("rules-ironman", std::strcmp(aim,"Most falls in the time limit")==0 &&
          std::strstr(cond,"30 minute time limit")!=nullptr, aim);
  }

  // ── finishes: names + sim gates (FFCEGMEAIBP.OLHNDCHLPMH) ──
  {
    WeMatchRules r;  // default: pin/sub, stoppage 1, outside 1, DQ on
    check("finish-names", std::strcmp(weFinishName(1),"Pinfall")==0 &&
          std::strcmp(weFinishName(3),"Knockout")==0 && std::strcmp(weFinishName(6),"Disqualification")==0 &&
          std::strcmp(weFinishName(-1),"Forfeit")==0 && std::strcmp(weFinishName(0),"No contest")==0,
          "finish names");
    check("finish-gates-default", weFinishAllowed(r,1) && weFinishAllowed(r,2) && weFinishAllowed(r,3) &&
          !weFinishAllowed(r,4) && !weFinishAllowed(r,5) && weFinishAllowed(r,6) && !weFinishAllowed(r,7),
          "default rules: pin/sub/KO/DQ allowed, 4/escape/furniture rejected");
    r.fallType = WE_FALL_SUB;
    check("finish-gates-sub", !weFinishAllowed(r,1) && weFinishAllowed(r,2), "sub-only rejects pins");
    r.fallType = WE_FALL_PIN_OR_SUB; r.stoppage = WE_STOP_FURNITURE; r.outside = WE_OUT_ESCAPE;
    check("finish-gates-furniture", !weFinishAllowed(r,3) && weFinishAllowed(r,5) && weFinishAllowed(r,7),
          "furniture stoppage: no KO, escape + furniture allowed");
    r.dqMode = WE_DQ_NONE_ANYWHERE;
    check("finish-gates-nodq", !weFinishAllowed(r,6), "no-DQ rules reject DQ finishes");
  }

  // ── result text ──
  {
    WeMatchRules r; char out[256];
    weResultText("Bannon","Vain",1,r,1,0,false,out,sizeof out);
    check("text-pin", std::strcmp(out,"Bannon pinned Vain.")==0, out);
    weResultText("Bannon","Vain",2,r,1,0,false,out,sizeof out);
    check("text-sub", std::strcmp(out,"Bannon made Vain submit.")==0, out);
    weResultText("Bannon","Vain",6,r,1,0,false,out,sizeof out);
    check("text-dq", std::strcmp(out,"Vain was disqualified.")==0, out);
    weResultText("Bannon","Vain",-1,r,0,0,false,out,sizeof out);
    check("text-forfeit", std::strcmp(out,"Vain forfeited to Bannon.")==0, out);
    r.stoppage = WE_STOP_BLEEDING;
    weResultText("Bannon","Vain",3,r,1,0,false,out,sizeof out);
    check("text-stopped", std::strcmp(out,"Bannon stopped Vain.")==0, out);
    r.stoppage = WE_STOP_HEALTH; r.format = WE_FMT_FIRST_TO_2;
    weResultText("Bannon","Vain",1,r,2,1,false,out,sizeof out);
    check("text-falls", std::strcmp(out,"Bannon beat Vain 2-1.")==0, out);
    weResultText("Bannon","Vain",0,r,1,1,false,out,sizeof out);
    check("text-tie", std::strcmp(out,"Bannon tied with Vain 1-1.")==0, out);
    weResultText("Bannon","Vain",1,r,1,0,true,out,sizeof out);
    check("text-spar", std::strcmp(out,"Bannon sparred with Vain.")==0, out);
  }

  // ── sim score / length / falls ──
  {
    // Actor score: (pop-25)/100 * (50 + health/2). pop 75, health 100 -> 0.5 * 100 = 50.
    check("sim-actor-score", near(weSimActorScore(75.f,100.f),50.f), "pop 75 + health 100 scores 50");
    // Score: 6000 * (50/75) = 4000, x0.9 no-ref, x1.05 stip, x1.05 title, d4=1 spread 0.75.
    float s = weSimScore(50.f,false,true,true,1,0.f);
    check("sim-score", near(s, 4000.f*0.9f*1.05f*1.05f*0.75f), "modifiers + d4 band 1");
    float s4 = weSimScore(50.f,true,false,false,4,1.f);
    check("sim-score-band4", near(s4, 4000.f*1.25f), "d4 band 4 tops at 1.25x");
    WeMatchRules r; int m, sec;
    weSimLength(5,r,3,30,m,sec);
    check("sim-length", m==8 && sec==30, "base + roll, seconds rolled");
    weSimLength(20,r,10,59,m,sec);
    check("sim-length-cap", m==15 && sec==0, "over the limit caps at the limit");
    r.format = WE_FMT_IRON_MAN;
    weSimLength(5,r,0,0,m,sec);
    check("sim-length-ironman", m==15 && sec==0, "iron man always runs the full limit");
    int wf=0, lf=0; WeRand rng(42);
    weSimFalls(WE_FMT_FIRST_FALL,wf,lf,rng);
    check("sim-falls-first", wf==1 && lf==0, "a winner with 0 falls gets loser+1");
    wf=0; lf=1; weSimFalls(WE_FMT_FIRST_TO_2,wf,lf,rng);
    check("sim-falls-2of3", wf==2 && lf>=0 && lf<=1, "first-to-2 sets winner 2, loser 0-1");
    wf=0; lf=0; weSimFalls(WE_FMT_IRON_MAN,wf,lf,rng);
    check("sim-falls-ironman", wf>lf && lf>=0 && lf<=3 && wf-lf>=1 && wf-lf<=3, "iron man: loser +0-3, winner +1-3 more");
  }

  // ── sim winner/loser pick + finish roll ──
  {
    WeSimActor actors[4];
    actors[0].team=0; actors[1].team=0; actors[2].team=1; actors[3].team=1;
    actors[3].eliminated=true; actors[3].hasMomentum=false;  // eliminated: no momentum left
    WeRand rng(7);
    int w = weSimPickWinner(actors,4,0,-1,0,rng);
    check("sim-pick-winner", w>=0 && w<3, "winner is a live wrestler (eliminated never picked)");
    int l = weSimPickLoser(actors,4,0,rng);
    check("sim-pick-loser", l==2, "loser is on the other team");
    WeMatchRules r;
    WeRand rng2(11);
    int f = weSimFinish(r,rng2,5);
    check("sim-finish-allowed", f>=1 && f<=7 && f!=4 && weFinishAllowed(r,f), "rolled finish passes the gates");
    int nc = weSimFinish(r,rng2,0);
    check("sim-finish-nocontest", nc==0, "the 1-in-10 roll forces no contest");
  }

  // ── pin + count machines ──
  {
    check("pin-threshold", wePinCountThreshold(0)==35 && wePinCountThreshold(1)==40 &&
          wePinCountThreshold(2)==45, "35 + 5xcount ticks");
    WeMatchRules r; WePinState p;
    check("pin-tick-1", wePinTick(p,r,36,true,true)==1 && p.count==1, "36 ticks passes the first count");
    check("pin-tick-2", wePinTick(p,r,41,true,true)==1 && p.count==2, "41 ticks passes the second");
    check("pin-tick-3", wePinTick(p,r,46,true,true)==3 && p.count==3, "46 ticks passes the third — fall");
    WePinState pr; pr.ropeTimer = 20;
    check("pin-ropebreak", wePinTick(pr,r,1,true,true)==2 && pr.count==0, "rope break with DQ on + rope timer past 15");
    r.dqMode = WE_DQ_NONE_ANYWHERE;
    WePinState pr2; pr2.ropeTimer = 20;
    check("pin-no-ropebreak-nodq", wePinTick(pr2,r,36,true,true)==1, "no DQ rules, no rope break");
    check("pin-side", wePinSide(5.f,10.f,10.f,1.f,false)==1 && wePinSide(10.f,3.f,10.f,1.f,false)==2 &&
          wePinSide(10.f,10.f,3.f,1.f,false)==4 && wePinSide(10.f,10.f,10.f,1.f,false)==0,
          "head 6x, sides 4x, out of reach 0");
    check("pin-side-facing", wePinSide(6.5f,10.f,10.f,1.f,true)==1, "facing counts distance at 0.9x");
    WeCountState c;
    check("countout-cap", !weCountTick(c,60,59) && !weCountTick(c,60,481) && c.count==9,
          "9 counts in, not over yet");
    check("countout-10", weCountTick(c,60,60) && c.count==10, "the 10th count ends it");
    check("count-threshold", weCountOutThreshold(r)==60, "60 x outside rule ticks per count");
  }

  // ── DQ witness ──
  {
    check("dq-witness", weRefWitnessesFoul(true,true,50.f,true,true) &&
          !weRefWitnessesFoul(true,true,100.f,true,true) &&
          !weRefWitnessesFoul(true,false,50.f,true,true) &&
          !weRefWitnessesFoul(true,true,50.f,false,true) &&
          weRefWitnessesFoul(false,false,0.f,false,false),
          "in ring, within 90, facing, line of sight — or no ref at all");
  }

  // ── damage model ──
  {
    check("health-pool", near(weHealthPool(100.f),10000.f) && near(weHealthPool(50.f),5000.f) &&
          near(wePersistentHealth(7500.f),75.f), "10,000 at full health, pool/100 persistent");
    check("pain-setup", weMovePainSetupBonus(211,632)==1 && weMovePainSetupBonus(218,692)==1 &&
          weMovePainSetupBonus(220,690)==1 && weMovePainSetupBonus(226,691)==1 &&
          weMovePainSetupBonus(211,999)==0, "four +1 setup combos");
    check("pain-cap", weMovePainCap(280,0)==6 && weMovePainCap(244,0)==6 && weMovePainCap(0,465)==5 &&
          weMovePainCap(211,632)==10, "anim caps 6, setup 465 caps 5");
    // Pain: base 8 + jitter 0 + bonus 0, x(0.75+80/400=0.95), x1 -> 7.6.
    check("pain-basic", near(weMovePain(8.f,0.f,211,0,80.f,1.f,true,false),7.6f), "strength factor 0.95");
    check("pain-finisher", near(weMovePain(2.f,0.f,211,0,80.f,1.f,true,true),9.5f),
          "finisher meter forces pain 10 before the strength factor");
    check("pain-not-clean", near(weMovePain(8.f,0.f,211,0,80.f,1.f,false,false),3.8f),
          "a hit that is not clean is halved");
    check("pain-cap10", near(weMovePain(10.f,1.f,211,632,100.f,3.f,true,false),10.f),
          "pain caps at 10 even with the bonus multiplier");
    // Pain points: 8 x (80+90)/2 = 680; bleeding x1.1 = 748.
    check("pain-points", near(wePainPoints(8.f,80.f,false,false),680.f) &&
          near(wePainPoints(8.f,80.f,true,false),748.f), "pain x (str+90)/2, bleeding x1.1");
    // Down time: pain 8, full tolerance -> 8 x 0.25 x 1 = 2; zero tolerance -> 8 x 1.25 = 10.
    check("down-time", near(weDownTime(8.f,10000.f,1.f),2.f) && near(weDownTime(8.f,0.f,1.f),10.f),
          "0.25x fresh, 1.25x spent");
    check("ko", weKoCheck(50.f,60.f) && !weKoCheck(50.f,40.f), "roll beats stamina or it does not");
    check("ko-chance", near(weKoChance(100.f,50.f),50.f/300.f) && near(weKoChance(0.f,50.f),0.5f),
          "(100-stamina)/(100+2*health)");
    check("momentum", near(weSpiritGainAttacker(6.f),0.6f) && near(weSpiritLossVictim(6.f),0.4f),
          "attacker +pain/10, victim -pain/15");
    check("crowd-pop", weCrowdPopLevel(5.f)==0 && weCrowdPopLevel(6.f)==1 && weCrowdPopLevel(8.f)==2,
          "pops at 6 and 8");
    check("finisher-meter", weFinisherMeterFull(101.f) && !weFinisherMeterFull(100.f), "spirit over 100");
    check("hp-regen", near(weHpRegenPerTick(50.f),0.5f), "stamina/100 per tick");
  }

  // ── reversal / break ──
  {
    WeBreakMods m;
    // ((80-40)+(110-60)) x 20 = 90 x 20 = 1800.
    check("hold-strength", near(weHoldStrength(80.f,60.f,1.f,m),1800.f), "((str-40)+(110-skill)) x 20");
    m.attackerBleeding = true;
    check("hold-bleeding", near(weHoldStrength(80.f,60.f,1.f,m),1350.f), "bleeding x0.75");
    m.attackerBleeding = false; m.attackerOnFire = true;
    check("hold-onfire", near(weHoldStrength(80.f,60.f,1.f,m),18000.f), "on fire x10");
    check("breaks", weBreaksHold(2.f,2.f) && !weBreaksHold(2.f,2.5f), "roll at or under the threshold breaks");
    check("break-chance", near(weBreakChance(1800.f,2.f),2.f/1800.f), "threshold / strength");
  }

  // ── pin attempt ──
  {
    WeMatchRules r;
    check("pin-gates", wePinAttemptGates(true,r,true,true,false) &&
          !wePinAttemptGates(false,r,true,true,false) &&
          !wePinAttemptGates(true,r,true,true,true), "clean hit, legal, not same team");
    r.fallType = WE_FALL_SUB;
    check("pin-gates-sub", !wePinAttemptGates(true,r,true,true,false), "sub-only forbids pins");
    check("pin-cpu", weCpuGoesForPin(0,5000.f) && weCpuGoesForPin(3,150.f) &&
          !weCpuGoesForPin(3,5000.f), "1-in-(k+1) roll, or low victim tolerance");
  }

  // ── strike AI ──
  {
    check("move-range", near(weMoveRange(1000),8.5f) && near(weMoveRange(1014),10.f) &&
          near(weMoveRange(1053),11.f) && near(weMoveRange(9999),8.f), "42 entries, default 8");
    check("fight-style", weFightStyleFromMoveset(1021)==-1 && weFightStyleFromMoveset(1045)==-1 &&
          weFightStyleFromMoveset(1052)==1 && weFightStyleFromMoveset(1069)==1 &&
          weFightStyleFromMoveset(1002)==0, "derived from the signature kick");
    check("high-strike", weIsHighStrike(1052) && weIsHighStrike(1063) && !weIsHighStrike(1021),
          "high kicks are the running/high sets");
    WeRand rng(99);
    WeStrikePick p = weSelectStrike(1,false,5.f,1.f,0,80.f,1002,1051,false,true,rng);
    check("strike-punch", (p.moveId>=1000 && p.moveId<=1017) || p.moveId==1070 || p.moveId==1071,
          "level 1 picks a right punch (or the 1-in-21 special 1070-1071)");
    WeStrikePick k = weSelectStrike(2,false,5.f,1.f,0,80.f,1002,1051,false,true,rng);
    check("strike-kick", (k.moveId>=1021 && k.moveId<=1025) || k.moveId==1051, "level 2 picks a right kick or the signature");
    WeStrikePick arms = weSelectStrike(1,false,5.f,1.f,0,80.f,1002,1051,true,true,rng);
    check("strike-arms", arms.moveId>=1021, "both arms injured means kicks only");
    // 1052 needs Agility 70: with agility 10 and a forced high-kick signature,
    // the pick never lands on 1052 across many seeds.
    bool never1052=true;
    for (uint32_t s=1;s<=200;s++){ WeRand r2(s);
      WeStrikePick q = weSelectStrike(2,false,20.f,1.f,1,10.f,1002,1052,false,true,r2);
      if (q.moveId==1052) never1052=false; }
    check("strike-1052-agility", never1052, "1052 is rejected below 70 Agility");
    check("stance", std::strcmp(weStanceName(3),"Martial Arts")==0 &&
          std::strcmp(weStanceName(6),"Powerful")==0, "stance names");
    check("default-moveset", WE_DEFAULT_GROUND_MOVES[0]==412 && WE_DEFAULT_GROUND_MOVES[5]==452 &&
          WE_DEFAULT_ATTACK_MOVES[0]==1002 && WE_DEFAULT_ATTACK_MOVES[7]==1311, "character defaults");
  }

  // ── post-match economy ──
  {
    check("health-after", near(weHealthAfterMatch(80.f,50.f,false,100.f),90.f) &&
          near(weHealthAfterMatch(80.f,50.f,true,100.f),75.f), "health + stamina/5, 75% cap when eliminated");
    check("spirit-after", near(weSpiritAfterMatch(100.f),30.f), "(50 + momentum/10)/2");
    WePopGainFlags f;
    // Base = 60/100 = 0.6; raw = (60-40)/10 = 2 -> gain 2.
    check("pop-gain", near(wePopularityGainWinner(40.f,60.f,f),2.f), "winner gains (loser-winner)/10");
    check("pop-gain-floor", near(wePopularityGainWinner(80.f,60.f,f),0.6f), "floored at loser/100");
    f.titleWin = true; f.bigShow = true;
    check("pop-gain-extras", near(wePopularityGainWinner(40.f,60.f,f),3.2f), "+base per extra");
    f.titleWin = false; f.bigShow = false; f.beatenUp = true;
    check("pop-gain-halved", near(wePopularityGainWinner(40.f,60.f,f),1.f), "beaten up halves it");
    check("pop-gain-cap", near(wePopularityGainWinner(0.f,100.f,f),5.f) ||
          wePopularityGainWinner(0.f,100.f,f)<=5.f, "gain caps at +5");
    check("pop-loss", near(wePopularityLossLoser(40.f,60.f,f),-0.4f), "loser loses at most own/100 base");
    check("pop-cap", near(wePopularityCap(70.f),70.f) && near(wePopularityHardCap(70.f),75.f),
          "popularity cannot pass the fed rating");
    check("exposure", near(weExposureGain(50.f),1.f) && near(weExposureGain(60.f),0.f), "under-60s get +1");
    check("drift", weStatDriftDelta(5,30,false,1,0)==1 && weStatDriftDelta(5,30,false,-1,0)==-1 &&
          weStatDriftDelta(2,30,false,1,0)==0 && weStatDriftDelta(5,30,true,-1,0)==0 &&
          weStatDriftDelta(5,45,false,1,0)==0 && weStatDriftDelta(5,45,false,1,1)==1,
          "over 2 minutes, +/-1, sparring never loses, 40+ gains halved");
    check("injury-chance", near(weInjuryChance(49.f),0.04f) && near(weInjuryChance(0.f),1.f),
          "2/(stamina+1), 1.0 at stamina 0");
    check("injury-occurs", weInjuryOccurs(50.f,80.f,5,1) && !weInjuryOccurs(50.f,80.f,5,2) &&
          !weInjuryOccurs(50.f,20.f,5,1) && !weInjuryOccurs(50.f,80.f,2,1),
          "roll <= 1, health > 25, match > 2 minutes");
    check("injury-outcome", weInjuryOutcome(0)==WE_INJURY_RECOVERY && weInjuryOutcome(3)==WE_INJURY_NORMAL &&
          weInjuryOutcome(8)==WE_INJURY_DOUBLE && weInjuryOutcome(9)==WE_INJURY_TENFOLD &&
          weInjuryOutcome(10)==WE_INJURY_DEATH, "0-10 roll outcomes");
    check("second-pop", near(weSecondPopDelta(true,0.5f),0.5f) && near(weSecondPopDelta(false,0.5f),-0.5f),
          "seconds ride their wrestler's result");
  }

  // ── score / attendance ──
  {
    check("score-cap", near(weScoreFromHeat(20000.f,2.f),6000.f) && near(weScoreFromHeat(4000.f,2.f),2000.f),
          "heat / normalizer, capped 6000");
    check("violence-cap", near(weViolenceFromHeat(5000.f,2.f),1000.f), "violence capped 1000");
    WeMatchRules r;
    check("normalizer-singles", near(weScoreNormalizer(2,r,0),2.f), "2 wrestlers floors at 2");
    check("normalizer-multiman", near(weScoreNormalizer(4,r,0),5.f), "4 wrestlers x1.25");
    r.teamMode = WE_TEAM_TAG;
    check("normalizer-tag", near(weScoreNormalizer(4,r,0),3.f), "tag caps at 3");
    r.teamMode = WE_TEAM_SINGLES; r.format = WE_FMT_ELIMINATION;
    check("normalizer-elim", near(weScoreNormalizer(4,r,0),3.2f), "elimination x0.8 on top");
    r.format = WE_FMT_FIRST_FALL; r.teamMode = WE_TEAM_GAUNTLET;
    check("normalizer-gauntlet", near(weScoreNormalizer(4,r,0),3.2f), "gauntlet x0.8");
    r.teamMode = WE_TEAM_MYSTERY_GAUNTLET;
    check("normalizer-mystery", near(weScoreNormalizer(4,r,2),4.8f), "mystery gauntlet adds the extras first");
    // Draw: rating 70, champ 80 available -> (40) x (50) x (90)/50 = 3600 x rand 1.0.
    check("draw", near(weAttendanceDraw(70.f,80.f,true,false,1.f,true,0,false),3600.f),
          "(rating-30) x (champ-30) x (sum)/50");
    check("draw-nochamp", near(weAttendanceDraw(70.f,0.f,false,false,1.f,true,0,false),40.f*30.f*70.f/50.f),
          "no champion: 0.75 x (rating-30)");
    check("draw-booker", near(weAttendanceDraw(70.f,80.f,true,true,1.f,true,0,false),2000.f),
          "booker career own fed skips the (sum)/50 factor");
    check("draw-zero", near(weAttendanceDraw(70.f,80.f,true,false,1.f,false,0,false),0.f) &&
          near(weAttendanceDraw(70.f,80.f,true,false,1.f,true,4,false),0.f) &&
          near(weAttendanceDraw(70.f,80.f,true,false,1.f,true,0,true),0.f),
          "no show, gimmick 4, school type-1 all draw zero");
    // Gain: (6000/60) x (75-30) x (40/55) x 1 = 100 x 45 x 0.7272 = 3272.7 -> 3273.
    check("attendance-gain", weAttendanceGain(6000.f,75.f,70.f,1.f)==3273, "(score/60) x (pop-30) x (rating-30)/55");
    check("avg-pop", near(weAveragePopularity(70.f,1.1f,true),80.85f), "stipulation x1.1, title x1.05");
  }

  // ── fall declaration / title change ──
  {
    check("fall-heat", near(weFallHeatGain(60.f),120.f), "elimination heat is loser pop x 2");
    check("winner-heat", near(weWinnerHeatGain(60.f,false,false),60.f) &&
          near(weWinnerHeatGain(60.f,true,false),120.f) &&
          near(weWinnerHeatGain(60.f,false,true),240.f), "title x2, squash x4");
    check("squash", weIsSquash(0,1) && !weIsSquash(0,5) && !weIsSquash(1,1), "0 minutes, finish 1-4");
    check("title-change", weTitleChangesHands(1,WE_FMT_FIRST_FALL,true) &&
          !weTitleChangesHands(6,WE_FMT_FIRST_FALL,true) &&
          weTitleChangesHands(6,WE_FMT_IRON_MAN,true) &&
          !weTitleChangesHands(1,WE_FMT_FIRST_FALL,false) &&
          !weTitleChangesHands(0,WE_FMT_FIRST_FALL,true),
          "DQ keeps the title except in iron man / last-fall; winner's fed must run the show");
    check("title-tag", weTitleIsTag(4) && weTitleIsTag(5) && !weTitleIsTag(3), "1-3 singles, 4-5 tag");
  }

  // ── promo engine (bannon_we_promo.h) ──
  {
    const WePromoRange* pr = wePromoRange(818);
    check("promo-range-court", pr && std::strcmp(pr->handler,"DDFCHMANLEL")==0, "818 routes to the court handler");
    check("promo-range-invasion", wePromoRange(1446) && std::strcmp(wePromoRange(1446)->handler,"JNILAIIOHPJ")==0,
          "1446 routes to the invasion handler");
    check("promo-range-angle", wePromoRange(1735) && std::strcmp(wePromoRange(1735)->handler,"ACDKBNEJDKE")==0,
          "1735 routes to the post-match angle handler");
    check("promo-range-gap", wePromoRange(750)==nullptr && wePromoRange(1800)==nullptr, "700-800 and 1800+ have no handler");
    // Invasion: foreign territory, 1-in-4 hits, both feds 10+ -> 1446 or 1447.
    check("invasion-hit", weInvasionPromo(7,1,0,true,0,10,10,0,9)==1446 &&
          weInvasionPromo(7,1,0,true,0,10,10,1,9)==1447, "the confrontation fires on the 1-in-4 roll");
    check("invasion-small-fed", weInvasionPromo(7,1,0,true,0,9,10,0,9)==0,
          "a fed under 10 members never gets the confrontation");
    check("invasion-meetings", weInvasionPromo(7,1,0,true,1,10,10,0,0)==1450 &&
          weInvasionPromo(7,1,0,true,1,10,10,0,1)==1448 &&
          weInvasionPromo(7,1,0,false,1,10,10,0,1)==0 &&
          weInvasionPromo(7,1,0,true,1,10,10,0,3)==1449 &&
          weInvasionPromo(7,1,0,true,1,10,10,0,9)==0, "0-12 roll: 0->1450, 1-2 foreign->1448, 3-4->1449");
    check("invasion-gates", weInvasionPromo(0,1,0,true,0,10,10,0,9)==0 &&
          weInvasionPromo(7,3,0,true,0,10,10,0,9)==0 &&
          weInvasionPromo(7,1,4,true,0,10,10,0,9)==0,
          "needs a territory, a TV/PPV show, and a previous show that was not inter-promo");
    WeInvasionOutcome acc = weInvasion1446Response(true);
    check("invasion-1446-accept", acc.rivalryDeclared && acc.warMatchScheduled && !acc.showCancelled,
          "accept the fight: rivalry + war match");
    WeInvasionOutcome dec = weInvasion1446Response(false);
    check("invasion-1446-decline", dec.showCancelled && dec.fedRatingDelta==-1 &&
          dec.bookerPopDelta==-1 && dec.bookerAttitudeDelta==-1,
          "decline: show cancelled, rating/pop/attitude -1");
    WeInvasionOutcome ap = weInvasion1447Response(true);
    check("invasion-1447-apologize", ap.showCancelled && ap.fedRatingDelta==-1, "apologize: same cancellation penalty");
    WeInvasionOutcome def = weInvasion1447Response(false);
    check("invasion-1447-defy", def.rivalryDeclared && !def.showCancelled, "defy: rivalry, show goes on");
    check("court-booked", weCourtCaseBooked(0) && !weCourtCaseBooked(1), "1-in-(k+1) booking roll");
    check("court-too-soon", weCourtCaseTooSoon(10,11) && weCourtCaseTooSoon(10,12) &&
          !weCourtCaseTooSoon(10,13), "refused within +/-2 weeks");
    check("court-seize-denom", weCourtCaseSeizeDenominator(4)==10, "(count+1) x 2");
    WeCourtVerdict v = weCourt818Verdict(true);
    check("court-818", v.territoryReturned && v.plaintiffRatingDelta==1 && v.defendantRatingDelta==-1,
          "a plaintiff win returns the territory, ratings move 1");
    check("court-818-lose", !weCourt818Verdict(false).territoryReturned, "a defendant win changes nothing");
    check("book-promo", weBookPromo(0,true) && !weBookPromo(1,true) && !weBookPromo(0,false),
          "1-in-(k+1), wrestler career only");
    check("postmatch-meeting", wePostMatchMeeting(0,false) && !wePostMatchMeeting(1,false) &&
          wePostMatchMeeting(0,true) && !wePostMatchMeeting(1,true), "1-in-25, 1-in-13 on mission 9");
    check("postmatch-confront", wePostMatchConfrontation(0,4) && !wePostMatchConfrontation(1,4),
          "1-in-(participants x 4) winner confrontation");
    check("postmatch-ringside", wePostMatchRingside(0,4) && !wePostMatchRingside(3,4),
          "1-in-participants ringside confrontation");
    check("old-champ-turns", weOldChampTurns(0,false) && !weOldChampTurns(1,false) &&
          weOldChampTurns(0,true) && !weOldChampTurns(1,true), "1-in-2, 1-in-3 same alignment");
    check("matchtype-promo", weMatchTypeFiresPromo(12) && weMatchTypeFiresPromo(18) &&
          !weMatchTypeFiresPromo(14) && !weMatchTypeFiresPromo(1), "codes 12/13/15/16/17/18 fire promos");
  }

  printf("%s: %d checks failed\n", fails?"FAIL":"PASS", fails);
  return fails?1:0;
}
