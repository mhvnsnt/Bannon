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

  // ── damage tiers from HP ──
  check("damage-tiers", damageTierFromHpFrac(0.9f,false)==DMG_SML &&
        damageTierFromHpFrac(0.5f,false)==DMG_MED &&
        damageTierFromHpFrac(0.2f,false)==DMG_LRG &&
        damageTierFromHpFrac(0.9f,true)==DMG_CRITICAL, "SML/MED/LRG + critical override");

  // ── weighted pick ──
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

  // ── pacing gate: no big moves on a fresh man ──
  check("pacing-gate", !moveSizeFitsTier(SIZE_BIG,DMG_SML) &&
        moveSizeFitsTier(SIZE_BIG,DMG_MED) && moveSizeFitsTier(SIZE_BIG,DMG_LRG) &&
        moveSizeFitsTier(SIZE_SML,DMG_SML) && moveSizeFitsTier(SIZE_MED,DMG_SML),
        "BIG gated to MED+, SML/MED always fine");
  check("counter-risk", fabsf(counterRiskForSize(SIZE_BIG,DMG_SML)-0.60f)<1e-6f &&
        counterRiskForSize(SIZE_BIG,DMG_MED)==0.f &&
        counterRiskForSize(SIZE_SML,DMG_SML)==0.f, "early big move: 60% counter risk");
  check("finisher-decay", fabsf(finisherDamageScale(1)-1.f)<1e-6f &&
        fabsf(finisherDamageScale(2)-0.85f)<1e-6f &&
        fabsf(finisherDamageScale(3)-0.7225f)<1e-4f, "0.85x per repeat use");

  // ── priority chains ──
  {
    CpuPriorityLink links[3] = {{101, 201, 80}, {102, 202, 100}, {103, 203, 0}};
    check("chain-fires", followPriorityChain(links,3,101,0.5f)==201, "80% chain fires on a 0.5 roll");
    check("chain-roll-fails", followPriorityChain(links,3,101,0.9f)==0, "80% chain misses on a 0.9 roll");
    check("chain-always", followPriorityChain(links,3,102,0.99f)==202, "100% chain always fires");
    check("chain-never", followPriorityChain(links,3,103,0.0f)==0, "0% chain never fires");
    check("chain-no-trigger", followPriorityChain(links,3,999,0.0f)==0, "unknown trigger: no chain");
    check("chain-no-last-move", followPriorityChain(links,3,0,0.0f)==0, "no last move: no chain");
  }

  // ── personality ──
  {
    CpuPersonality p; // defaults: ukemi 25, showmanship 50, discretion 70, return 40, touch 70, weapons 5, second 5
    check("ukemi", ukemiDeclineReversal(p,0.20f) && !ukemiDeclineReversal(p,0.30f), "25% decline rate");
    check("dive-saved-early", !diveAllowedNow(p,DMG_SML,0.40f) && diveAllowedNow(p,DMG_SML,0.60f) &&
          diveAllowedNow(p,DMG_MED,0.0f), "showman holds dives until the opponent is hurt");
    check("breather", takeBreather(p,0.10f) && !takeBreather(p,0.20f), "70 discretion -> 17.5% breather");
    int c1 = outsideReturnCount(p,0.0f);   // urgency .4 -> 20*.6*.5 = 6 -> count 7
    int c2 = outsideReturnCount(p,1.0f);   // 20*.6*1.5 = 18 -> count 19
    snprintf(b,sizeof b,"return counts: %.0f-roll=%d, 1.0-roll=%d",0.0,c1,c2);
    check("outside-return", c1==7 && c2==19, b);
    CpuPersonality heel; heel.outsideReturn=5;
    check("heel-dawdles", outsideReturnCount(heel,0.9f)>=19, "a 5% returner nearly gets counted out");
    CpuPersonality face; face.outsideReturn=95;
    check("face-hustles-back", outsideReturnCount(face,0.5f)<=2, "a 95% returner is back fast");
    check("tag-out", shouldTagOut(p,0.05f) && !shouldTagOut(p,0.10f), "70 touchwork -> 7% per tick");
    check("weapon-grab", grabWeapon(p,0.04f) && !grabWeapon(p,0.06f), "5% weapon grab");
    CpuPersonality mgr; mgr.secondInterference=80;
    check("second-interference", interfereAsSecond(mgr,0.5f) && !interfereAsSecond(mgr,0.9f) &&
          !interfereAsSecond(p,0.10f), "heel manager interferes, passive second doesn't");
  }

  printf(fails?"RESULT: %d FAILURES\n":"RESULT: ALL PASS\n", fails);
  return fails?1:0;
}
