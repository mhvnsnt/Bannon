#include "bannon_mdickie_world.h"
#include <cstdio>
#include <cmath>
using namespace bannon;
int main(){
  int fails=0; char b[256];
  auto check=[&](const char*n,bool ok,const char*d){ printf("[%s] %s %s\n",ok?"ok":"FAIL",n,d); if(!ok)fails++; };

  // ── show types ──
  check("show-names", std::strcmp(showTypeName(SHOW_TV),"TV Taping")==0 &&
        std::strcmp(showTypeName(SHOW_PPV),"Pay-Per-View")==0 &&
        std::strcmp(showTypeName(SHOW_TOURNAMENT),"Tournament")==0 &&
        std::strcmp(showTypeName(SHOW_INTER_PROMO),"Inter-Promotional Contest")==0 &&
        std::strcmp(showTypeName(SHOW_CHARITY),"Charity Event")==0 &&
        std::strcmp(showTypeName(SHOW_MEMORIAL),"Memorial")==0 &&
        std::strcmp(showTypeName(SHOW_COURT),"Court Case")==0 &&
        std::strcmp(showTypeName(SHOW_INJURED),"Injured")==0 &&
        std::strcmp(showTypeName(0),"No Show")==0, "all 8 show types named");

  // ── card slot weights sum to 1.0 for both card sizes ──
  float w10=0.f, w6=0.f;
  for(int i=1;i<=10;i++) w10+=cardSlotWeight(10,i);
  for(int i=1;i<=6;i++) w6+=cardSlotWeight(6,i);
  snprintf(b,sizeof b,"10-card sum=%.3f 6-card sum=%.3f",w10,w6);
  check("slot-weights-sum-1", fabsf(w10-1.f)<1e-4f && fabsf(w6-1.f)<1e-4f, b);
  check("main-event-heaviest", cardSlotWeight(10,1)==0.20f && cardSlotWeight(6,1)==0.30f &&
        cardSlotWeight(10,1)>cardSlotWeight(10,2) && cardSlotWeight(10,7)==0.05f, "slot 1 carries the show");

  // ── position labels ──
  check("position-labels", std::strcmp(cardPositionLabel(10,1),"Main Event")==0 &&
        std::strcmp(cardPositionLabel(10,2),"Semi Main")==0 &&
        std::strcmp(cardPositionLabel(10,5),"Mid Card")==0 &&
        std::strcmp(cardPositionLabel(10,8),"Under Card")==0 &&
        std::strcmp(cardPositionLabel(6,2),"Mid Card")==0 &&
        std::strcmp(cardPositionLabel(6,5),"Under Card")==0 &&
        std::strcmp(cardPositionLabel(6,5,true),"Prelim")==0, "labels match the source card map");

  // ── show rating is the slot-weighted sum of segments that ran ──
  {
    int ratings[11]={0, 90, 70, 60, 50, 40, 30, 0,0,0,0};
    int times[11]  ={0, 12, 10, 8, 8, 6, 5, 0,0,0,0};
    float r = scoreCard(ratings, times, 6);
    // 90*.30 + 70*.20 + 60*.20 + 50*.10 + 40*.10 + 30*.10 = 27+14+12+5+4+3 = 65
    snprintf(b,sizeof b,"6-card rating=%.1f (expect 65)",r);
    check("score-card-6", fabsf(r-65.f)<1e-3f, b);
    int times2[11]={0, 12, 0, 0, 0, 0, 0, 0,0,0,0};   // only the main event ran
    float r2 = scoreCard(ratings, times2, 6);
    check("unrun-segments-score-0", fabsf(r2-27.f)<1e-3f, "time==0 segments contribute nothing");
  }

  // ── main-event gate ──
  check("main-event-gate", canMainEvent(true,10.f,90.f,95.f,0) &&            // champ: always
        canMainEvent(false,95.f,90.f,95.f,0) &&                              // pop >= fed rating
        canMainEvent(false,80.f,90.f,75.f,0) &&                              // pop >= champ pop
        canMainEvent(false,10.f,90.f,95.f,CLAUSE_MAIN_EVENT) &&              // clause 8
        !canMainEvent(false,50.f,90.f,95.f,0), "four ways in, nobody else");
  check("school-trainee-gate", !canOpenCard(2,true) && canOpenCard(4,true) && canOpenCard(1,false),
        "trainees never open the top 3 slots");

  // ── attendance curve: dead below 40, explodes above, indie doubles ──
  {
    int a40 = attendanceFromRating(40.f, 1);
    int a50 = attendanceFromRating(50.f, 1);   // (10)^4*0.05 = 500
    int a60 = attendanceFromRating(60.f, 1);   // (20)^4*0.05 = 8000
    int a60i = attendanceFromRating(60.f, INDIE_FED);
    int a0 = attendanceFromRating(80.f, 0);
    snprintf(b,sizeof b,"r40=%d r50=%d r60=%d r60-indie=%d fed0=%d",a40,a50,a60,a60i,a0);
    check("attendance-curve", a40==0 && a50==500 && a60==8000 && a60i==16000 && a0==0, b);
    check("attendance-rounds-100", attendanceFromRating(55.f,1)%100==0, "rounded to ticket blocks");
  }

  // ── payroll ──
  check("payroll", payOwed(1000,0)==1000 && payOwed(1000,3)==3000 && payOwed(1000,-1)==500, "0/3/no-show");
  check("payable-gate", isPayable(1,0,false) && isPayable(0,CLAUSE_APPEARANCE_PAY,false) &&
        isPayable(0,CLAUSE_INJURY_PAY,true) && !isPayable(0,0,false) &&
        !isPayable(0,CLAUSE_INJURY_PAY,false), "worked / appearance clause / injured+clause 5");

  // ── missions ──
  {
    Mission m; char t[128];
    m.type=M_POPULARITY; m.target=80; missionText(m,t,sizeof t);
    check("mission-pop", std::strcmp(t,"increase your Popularity to 80%")==0, t);
    m.type=M_WIN_TITLE; missionText(m,t,sizeof t);
    check("mission-title", std::strcmp(t,"win a championship")==0, t);
    m.type=M_MONEY; m.target=0; missionText(m,t,sizeof t);
    check("mission-debt", std::strcmp(t,"get out of debt")==0, t);
    m.type=M_MONEY; m.target=50000; missionText(m,t,sizeof t);
    check("mission-bank", std::strcmp(t,"amass a bank balance of $50000")==0, t);
    m.type=M_SIGN_WRESTLER; m.target=42; missionText(m,t,sizeof t);
    check("mission-sign-id", std::strcmp(t,"sign #42")==0, t);
    m.type=M_ROSTER_GROW; m.target=30; missionText(m,t,sizeof t);
    check("mission-roster", std::strcmp(t,"expand the roster to 30 employees")==0, t);
    m.type=M_FED_RATINGS; m.target=75; missionText(m,t,sizeof t);
    check("mission-fed", std::strcmp(t,"increase their ratings to 75%")==0, t);
  }

  // ── rivalry: inter-promo doubles the risk denominator ──
  check("rivalry-chance", fabsf(rivalryMatchChance(4,false)-0.25f)<1e-6f &&
        fabsf(rivalryMatchChance(4,true)-0.125f)<1e-6f, "same-fed 1/4, inter-promo 1/8");
  {
    float h = rivalryHeatStep(50.f, true, false, false);
    float hppv = rivalryHeatStep(50.f, true, true, true);
    float cold = rivalryHeatStep(50.f, false, false, false);
    snprintf(b,sizeof b,"fight=%.0f ppv+title=%.0f idle=%.0f",h,hppv,cold);
    check("rivalry-heat", h==60.f && hppv==78.f && cold==46.f, b);
    check("rivalry-heat-clamped", rivalryHeatStep(95.f,true,true,true)==100.f &&
          rivalryHeatStep(2.f,false,false,false)==0.f, "0..100 clamp");
  }

  // ── title gimmick decode ──
  {
    int f=0, bl=0;
    check("gimmick-decode", decodeTitleGimmick(-23,f,bl) && f==2 && bl==3, "fed 2 belt 3");
    check("gimmick-decode-2", decodeTitleGimmick(-71,f,bl) && f==7 && bl==1, "fed 7 belt 1");
    check("gimmick-reject", !decodeTitleGimmick(5,f,bl) && !decodeTitleGimmick(-5,f,bl) &&
          !decodeTitleGimmick(-100,f,bl), "positive / out-of-band codes rejected");
  }

  // ── hall of fame score ──
  check("hof-score", hallOfFameScore(100, 60.f, 5, 80.f, 50000)==100+60+5+80+500,
        "weeks + win% + titles + stats + wealth/100");
  check("hof-debt-0", hallOfFameScore(0,0.f,0,0.f,-5000)==0, "debt counts as zero wealth");

  // ── schedule helpers ──
  {
    int show[SEASON_DATES+1]={0}, opp[SEASON_DATES+1]={0}, match[SEASON_DATES+1]={0}, res[SEASON_DATES+1]={0};
    show[10]=SHOW_TV; show[11]=SHOW_PPV; show[12]=SHOW_TV; opp[10]=7; // date 10 taken
    check("next-free-date", nextFreeDate(show,opp,9,0)==11 && nextFreeDate(show,opp,9,SHOW_TV)==12,
        "first future show with no opponent");
    check("next-free-none", nextFreeDate(show,opp,47,0)==0, "no dates left");
    match[5]=2; match[6]=2; match[7]=2; opp[5]=1; opp[6]=2; opp[7]=3; show[5]=show[6]=show[7]=SHOW_TV;
    res[5]=1; res[6]=1; res[7]=1;
    check("win-streak-3", winStreak(show,match,opp,res,8)==3, "three straight wins");
    res[6]=-1;
    check("win-streak-breaks", winStreak(show,match,opp,res,8)==1, "a loss breaks the streak");
  }

  printf(fails?"RESULT: %d FAILURES\n":"RESULT: ALL PASS\n", fails);
  return fails?1:0;
}
