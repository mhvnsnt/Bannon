#include "bannon_cpu_logic.h"
#include <cstdio>
#include <cmath>
using namespace bannon;
int main(){
  int fails=0; char b[256];
  auto check=[&](const char*n,bool ok,const char*d){ printf("[%s] %s %s\n",ok?"ok":"FAIL",n,d); if(!ok)fails++; };

  // ── situations ──
  check("situation-names", std::strcmp(cpuSituationName(CPU_STANDING),"Standing")==0 &&
        std::strcmp(cpuSituationName(CPU_GRAPPLE),"Front Grapple")==0 &&
        std::strcmp(cpuSituationName(CPU_HAMMER_THROUGH),"Irish Whip")==0 &&
        std::strcmp(cpuSituationName(CPU_DOWN_NEAR_CORNER),"Down Near Corner")==0 &&
        std::strcmp(cpuSituationName(CPU_PERFORMANCE),"Performance")==0 &&
        std::strcmp(cpuSituationName(CPU_OPPONENT_OUT),"Opponent Out Of Ring")==0, "names resolve");
  check("situation-count", CPU_SITUATION_COUNT==18, "17 AIOpt situations + Standing");

  // ── damage tiers: TWO systems from the StaminaTable CSV (W3 cross-check) ──
  // LMH (Table B): Low >= 75%, Middle >= 36%, High < 36%.
  check("tiers-lmh", damageTierLMH(0.9f)==DMG_SML && damageTierLMH(0.75f)==DMG_SML &&
        damageTierLMH(0.749f)==DMG_MED && damageTierLMH(0.5f)==DMG_MED &&
        damageTierLMH(0.36f)==DMG_MED && damageTierLMH(0.359f)==DMG_LRG &&
        damageTierLMH(0.0f)==DMG_LRG, "75/36 boundaries, >= on the line");
  // LHF (Table A): Low >= 60%, High >= 18%, Fatal < 18%.
  check("tiers-lhf", damageTierLHF(0.9f)==DMG_SML && damageTierLHF(0.60f)==DMG_SML &&
        damageTierLHF(0.599f)==DMG_LRG && damageTierLHF(0.18f)==DMG_LRG &&
        damageTierLHF(0.179f)==DMG_FATAL && damageTierLHF(0.0f)==DMG_FATAL, "60/18 boundaries");
  check("tiers-compat", damageTierFromHpFrac(0.9f,false)==DMG_SML &&
        damageTierFromHpFrac(0.5f,false)==DMG_MED &&
        damageTierFromHpFrac(0.2f,false)==DMG_LRG &&
        damageTierFromHpFrac(0.9f,true)==DMG_CRITICAL, "LMH + critical override (Bannon extension)");
  check("tier-system-per-situation", cpuTierSystemForSituation(CPU_DOWN)==TIER_LHF &&
        cpuTierSystemForSituation(CPU_DOWN_NEAR_CORNER)==TIER_LHF &&
        cpuTierSystemForSituation(CPU_STUN)==TIER_LHF &&
        cpuTierSystemForSituation(CPU_STUN_NEAR_CORNER)==TIER_LHF &&
        cpuTierSystemForSituation(CPU_GRAPPLE)==TIER_LMH &&
        cpuTierSystemForSituation(CPU_FAR)==TIER_LMH &&
        cpuTierSystemForSituation(CPU_BACK_REVERSAL)==TIER_LMH, "Down/Stun use LHF, the rest LMH");
  check("tier-for-situation", damageTierForSituation(CPU_DOWN,0.5f,false)==DMG_LRG &&
        damageTierForSituation(CPU_DOWN,0.1f,false)==DMG_FATAL &&
        damageTierForSituation(CPU_GRAPPLE,0.5f,false)==DMG_MED &&
        damageTierForSituation(CPU_DOWN,0.9f,true)==DMG_CRITICAL,
        "same HP, different tier by situation system");

  // ── weighted pick (Bannon share-of-total) ──
  {
    CpuLogicRow row; row.count=3;
    row.moveId[0]=11; row.weight[0]=50;
    row.moveId[1]=22; row.weight[1]=30;
    row.moveId[2]=33; row.weight[2]=20;
    check("pick-weighted", pickFromRow(row,0.0f)==11 && pickFromRow(row,0.49f)==11 &&
          pickFromRow(row,0.50f)==22 && pickFromRow(row,0.79f)==22 &&
          pickFromRow(row,0.80f)==33 && pickFromRow(row,0.999f)==33, "50/30/20 split by roll");
    CpuLogicRow zero; zero.count=2; zero.moveId[0]=1; zero.weight[0]=0; zero.moveId[1]=2; zero.weight[1]=0;
    check("pick-empty-row", pickFromRow(zero,0.5f)==0, "all-zero row picks nothing");
    CpuLogicRow one; one.count=1; one.moveId[0]=7; one.weight[0]=5;
    check("pick-single", pickFromRow(one,0.99f)==7, "one weighted slot always wins");
  }

  // ── lottery pick (Fire Pro MatchMisc.LotOption, exact) ──
  {
    CpuLogicRow row; row.count=3;
    row.moveId[0]=11; row.weight[0]=50;
    row.moveId[1]=22; row.weight[1]=30;
    row.moveId[2]=33; row.weight[2]=20;
    check("lottery-100", pickFromRowLottery(row,0)==11 && pickFromRowLottery(row,49)==11 &&
          pickFromRowLottery(row,50)==22 && pickFromRowLottery(row,79)==22 &&
          pickFromRowLottery(row,80)==33 && pickFromRowLottery(row,99)==33,
          "100-sum row: same as share-of-total");
    CpuLogicRow partial; partial.count=2;
    partial.moveId[0]=11; partial.weight[0]=30;
    partial.moveId[1]=22; partial.weight[1]=20;
    check("lottery-remainder", pickFromRowLottery(partial,29)==11 &&
          pickFromRowLottery(partial,49)==22 && pickFromRowLottery(partial,99)==22,
          "a 50-sum row hands the remainder to the last slot");
    CpuLogicRow zero; zero.count=2; zero.moveId[0]=1; zero.weight[0]=0; zero.moveId[1]=2; zero.weight[1]=0;
    check("lottery-empty-row", pickFromRowLottery(zero,50)==2,
          "all-zero row still returns the last slot (source behaviour)");
    CpuLogicRow empty; empty.count=0;
    check("lottery-no-slots", pickFromRowLottery(empty,50)==0, "no slots at all returns 0");
  }

  // ── pacing gate: no big moves on a fresh man (BANNON-ORIGINAL) ──
  check("pacing-gate", !moveSizeFitsTier(SIZE_BIG,DMG_SML) &&
        moveSizeFitsTier(SIZE_BIG,DMG_MED) && moveSizeFitsTier(SIZE_BIG,DMG_LRG) &&
        moveSizeFitsTier(SIZE_BIG,DMG_FATAL) &&
        moveSizeFitsTier(SIZE_SML,DMG_SML) && moveSizeFitsTier(SIZE_MED,DMG_SML),
        "BIG gated to MED+, SML/MED always fine");
  check("counter-risk", fabsf(counterRiskForSize(SIZE_BIG,DMG_SML)-0.60f)<1e-6f &&
        counterRiskForSize(SIZE_BIG,DMG_MED)==0.f &&
        counterRiskForSize(SIZE_SML,DMG_SML)==0.f, "early big move: 60% counter risk");
  check("finisher-decay", fabsf(finisherDamageScale(1)-1.f)<1e-6f &&
        fabsf(finisherDamageScale(2)-0.85f)<1e-6f &&
        fabsf(finisherDamageScale(3)-0.7225f)<1e-4f, "0.85x per repeat use");

  // ── priority chains (Fire Pro semantics: scan all, per-link L/H chance, must hit) ──
  {
    CpuPriorityLink links[3] = {{101, 201, 80, 90}, {102, 202, 100, 100}, {103, 203, 0, 0}};
    check("chain-fires", followPriorityChain(links,3,101,true,DMG_SML,0.5f)==201, "80% chain fires on a 0.5 roll");
    check("chain-roll-fails", followPriorityChain(links,3,101,true,DMG_SML,0.9f)==0, "80% chain misses on a 0.9 roll");
    check("chain-always", followPriorityChain(links,3,102,true,DMG_SML,0.99f)==202, "100% chain always fires");
    check("chain-never", followPriorityChain(links,3,103,true,DMG_SML,0.0f)==0, "0% chain never fires");
    check("chain-no-trigger", followPriorityChain(links,3,999,true,DMG_SML,0.0f)==0, "unknown trigger: no chain");
    check("chain-no-last-move", followPriorityChain(links,3,0,true,DMG_SML,0.0f)==0, "no last move: no chain");
    check("chain-whiff", followPriorityChain(links,3,101,false,DMG_SML,0.0f)==0, "a missed trigger chains into nothing");
    check("chain-high-tier", followPriorityChain(links,3,101,true,DMG_LRG,0.85f)==201 &&
          followPriorityChain(links,3,101,true,DMG_SML,0.85f)==0,
          "High tier uses the 90% chance, Low tier the 80%");
    CpuPriorityLink dup[2] = {{101, 201, 0, 0}, {101, 202, 100, 100}};
    check("chain-scan-continues", followPriorityChain(dup,2,101,true,DMG_SML,0.5f)==202,
          "a dead first link does not stop the scan — the second link fires");
  }

  // ── personality (decompile formulas) ──
  {
    CpuPersonality p; // defaults: ukemi 30/50/70, showmanship 50, discretion 70, flex 90, coop 50, return 40, touch 70, weapons 5, second 5
    check("ukemi-tiers", ukemiTakeFall(p,DMG_SML,0.20f) && !ukemiTakeFall(p,DMG_SML,0.40f) &&
          ukemiTakeFall(p,DMG_MED,0.40f) && !ukemiTakeFall(p,DMG_MED,0.60f) &&
          ukemiTakeFall(p,DMG_LRG,0.60f) && !ukemiTakeFall(p,DMG_LRG,0.80f) &&
          ukemiTakeFall(p,DMG_FATAL,0.60f), "30/50/70 by tier, Fatal uses High");
    // rule-break: (90-30+100-50-30)*0.015 = 1.2 base; HP decile scales it.
    float rbFresh = ruleBreakChance(p, 0.05f);   // decile 0 -> x1.0 -> 1.2%
    float rbMid = ruleBreakChance(p, 0.5f);      // decile 5 -> x0.2 -> 0.24%
    float rbBeaten = ruleBreakChance(p, 0.95f);  // decile 9 -> x0 -> 0%
    snprintf(b,sizeof b,"rule-break fresh=%.2f%% mid=%.2f%% beaten=%.2f%%",rbFresh,rbMid,rbBeaten);
    check("rule-break", fabsf(rbFresh-1.2f)<1e-4f && fabsf(rbMid-0.24f)<1e-4f && rbBeaten==0.f, b);
    check("rule-break-roll", ruleBreakAttempt(p,0.05f,0.01f) && !ruleBreakAttempt(p,0.05f,0.02f),
          "1.2% chance fires on a 1% roll, not a 2% roll");
    check("breath-thresholds", breathSeekThreshold(p)==8192+70*163 &&
          breathHoldThreshold(p)==32768+70*163 &&
          seeksBreath(p,19000) && !seeksBreath(p,20000), "8192+disc*163 / 32768+disc*163");
    int cDef = outsideReturnCount(p);            // (100-40)/5=12 -> re-enter on 13
    int cThresh = outsideReturnCountThreshold(p);
    CpuPersonality heel; heel.outsideReturn=5;   // (95)/5=19 -> 20
    CpuPersonality face; face.outsideReturn=95;  // (5)/5=1 -> 2
    CpuPersonality never; never.outsideReturn=0; // 100/5=20 -> counted out (21)
    snprintf(b,sizeof b,"return default=%d (threshold %d) heel=%d face=%d never=%d",cDef,cThresh,
             outsideReturnCount(heel),outsideReturnCount(face),outsideReturnCount(never));
    check("outside-return", cDef==13 && cThresh==12 && outsideReturnCount(heel)==20 &&
          outsideReturnCount(face)==2 && outsideReturnCount(never)==21, b);
    // tag time: 89 + (100-70)*1.3 +/- 37 -> 128 +/- 37
    check("tag-time", fabsf(tagOutTimeSeconds(70,0.5f)-128.f)<1e-4f &&
          fabsf(tagOutTimeSeconds(70,0.0f)-91.f)<1e-4f &&
          fabsf(tagOutTimeSeconds(70,1.0f)-165.f)<1e-4f, "89 + 30*1.3 +/- 37");
    check("tag-hpsp", shouldTagOutByHpSp(70,50000.f,80000.f) &&
          !shouldTagOutByHpSp(70,50000.f,70000.f),
          "tag when partner is healthier by the 24,618 margin");
    check("weapon-grab", grabWeapon(p,0.04f,100) && !grabWeapon(p,0.06f,100) &&
          !grabWeapon(p,0.04f,64) && !grabWeapon(p,0.0f,0),
          "5% grab, gated on 64+ frames down");
    CpuPersonality mgr; mgr.secondInterference=80;
    check("second-interference", interfereAsSecond(mgr,true,0.5f) &&
          !interfereAsSecond(mgr,true,0.9f) && !interfereAsSecond(mgr,false,0.1f) &&
          !interfereAsSecond(p,true,0.01f),
          "heel manager interferes; faces and passive seconds never do");
    check("cutoff", shouldCutOffTag(p,0.20f) && !shouldCutOffTag(p,0.30f), "cooperation/2 = 25%");
    check("double-team", shouldDoubleTeam(p,0.4f,0.01f) && !shouldDoubleTeam(p,0.4f,0.05f) &&
          !shouldDoubleTeam(p,0.6f,0.01f), "needs coop>20, the coop roll and the 2% roll");
    CpuPersonality lone; lone.cooperation=10;
    check("double-team-gate", !shouldDoubleTeam(lone,0.0f,0.0f), "cooperation <= 20 never double-teams");
    check("flexibility", flexibilityLevel(p)==2 &&
          adaptToShootStyle(p,0.80f,true) && !adaptToShootStyle(p,0.95f,true) &&
          !adaptToShootStyle(p,0.0f,false), "90/33 = level 2; 90% adapt vs shoot styles");
  }

  printf(fails?"RESULT: %d FAILURES\n":"RESULT: ALL PASS\n", fails);
  return fails?1:0;
}
