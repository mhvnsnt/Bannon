#include "bannon_atlas.h"
#include <cstdio>
#include <cmath>
using namespace bannon;
int main(){
  int fails=0; char b[256];
  auto check=[&](const char*n,bool ok,const char*d){ printf("[%s] %s %s\n",ok?"ok":"FAIL",n,d); if(!ok)fails++; };

  // ── territory names (Atlas.cs OIAFOMBJKEO) ──
  check("names", std::strcmp(atlasTerritoryName(0),"Parts Unknown")==0 &&
        std::strcmp(atlasTerritoryName(1),"Alaska")==0 &&
        std::strcmp(atlasTerritoryName(2),"Canada")==0 &&
        std::strcmp(atlasTerritoryName(7),"North East USA")==0 &&
        std::strcmp(atlasTerritoryName(16),"United Kingdom")==0 &&
        std::strcmp(atlasTerritoryName(19),"Scandanavia")==0 &&
        std::strcmp(atlasTerritoryName(24),"Japan")==0 &&
        std::strcmp(atlasTerritoryName(46),"Antarctica")==0 &&
        std::strcmp(atlasTerritoryName(99),"Parts Unknown")==0, "46 names + 0 + out-of-range");
  check("territory-count", ATLAS_TERRITORIES==46, "no_territories = 46");

  // ── like/dislike topics (Atlas.cs DBFEEPCMHEM) ──
  check("topics", std::strcmp(atlasLikeTopicName(1,true),"gore")==0 &&
        std::strcmp(atlasLikeTopicName(2,true),"weapons")==0 &&
        std::strcmp(atlasLikeTopicName(6,true),"hot tags")==0 &&
        std::strcmp(atlasLikeTopicName(6,false),"tag teams")==0 &&
        std::strcmp(atlasLikeTopicName(19,true),"high flyers")==0 &&
        std::strcmp(atlasLikeTopicName(19,false),"vanilla midgets")==0 &&
        std::strcmp(atlasLikeTopicName(25,true),"holds")==0 &&
        std::strcmp(atlasLikeTopicName(31,true),"hot crowds")==0 &&
        std::strcmp(atlasLikeTopicName(31,false),"noisy crowds")==0 &&
        std::strcmp(atlasLikeTopicName(32,true),"ticket prices")==0 &&
        atlasLikeTopicName(0,true)==nullptr && atlasLikeTopicName(-5,true)==nullptr &&
        atlasLikeTopicName(201,true)==nullptr, "32 topics, 3 like/dislike splits, unnameable codes null");

  // ── adjacency (Atlas.cs JNALJGECOMJ, evaluated for every pair) ──
  check("adj-land", atlasLinkType(1,2)==1 && atlasLinkType(2,1)==1 &&
        atlasLinkType(2,7)==1 && atlasLinkType(7,10)==1 &&
        atlasLinkType(26,39)==1, "land borders read 1");
  check("adj-sea", atlasLinkType(3,4)==2 && atlasLinkType(4,3)==2 &&
        atlasLinkType(16,5)==2 && atlasLinkType(44,45)==2 &&
        atlasLinkType(15,46)==2, "sea links read 2");
  check("adj-none", atlasLinkType(1,46)==0 && atlasLinkType(1,1)==0 &&
        atlasLinkType(0,2)==0 && atlasLinkType(2,99)==0, "no link reads 0");
  // The decompile's three asymmetric pairs, preserved exactly — not symmetrized.
  check("adj-asymmetric", atlasLinkType(3,6)==1 && atlasLinkType(6,3)==2 &&
        atlasLinkType(17,18)==1 && atlasLinkType(18,17)==2 &&
        atlasLinkType(29,21)==2 && atlasLinkType(21,29)==0, "3 asymmetric pairs kept as written");
  {
    int links=0, asym=0;
    for(int a=1;a<=46;a++) for(int bb=1;bb<=46;bb++) {
      if (atlasLinkType(a,bb)!=0) links++;
      if (atlasLinkType(a,bb)!=atlasLinkType(bb,a)) asym++;
    }
    snprintf(b,sizeof b,"directed links=%d asymmetric entries=%d",links,asym);
    check("adj-totals", links==203 && asym==6, b);
    check("adj-symmetric-helper", atlasIsAdjacent(1,2) && !atlasIsAdjacent(1,46), "adjacency helper");
  }

  // ── fan formula (World.cs KJJJAHKNCOH) ──
  {
    // rating 70, no champ: num2=40, num3=30, 40*30=1200, *(70/50)=1680
    int f1 = atlasFansBase(70.f, 0.f, false, 1.0f);
    // rating 70, champ pop 80: num3=50, 40*50=2000, *(90/50)=3600
    int f2 = atlasFansBase(70.f, 80.f, true, 1.0f);
    // rating 50, no champ: num2=20, num3=15, 300*(35/50)=210
    int f3 = atlasFansBase(50.f, 0.f, false, 1.0f);
    // random factor scales it
    int f4 = atlasFansBase(70.f, 0.f, false, 0.8f);
    snprintf(b,sizeof b,"r70=%d r70+champ=%d r50=%d r70x0.8=%d",f1,f2,f3,f4);
    check("fans-formula", f1==1680 && f2==3600 && f3==210 && f4==1344, b);
    check("fans-floor", atlasFansBase(30.f,0.f,false,1.0f)==0 && atlasFansBase(20.f,0.f,false,1.0f)==0,
          "rating at/below 30 draws no fans");
  }

  // ── reset: homes respected, owners in 1..8, deterministic per seed ──
  {
    int homes[MAX_FEDS+1]={0}; homes[1]=7; homes[2]=16; homes[3]=24;
    float ratings[MAX_FEDS+1]={0}; ratings[1]=70.f; ratings[2]=60.f; ratings[3]=55.f;
    for(int i=4;i<=8;i++) ratings[i]=50.f;
    float champs[MAX_FEDS+1]={0}; bool avail[MAX_FEDS+1]={0};
    AtlasState s1, s2;
    atlasInitState(s1, homes, 8, ratings, champs, avail, 200, 12345u, true);
    atlasInitState(s2, homes, 8, ratings, champs, avail, 200, 12345u, true);
    bool same=true, ownersOk=true, fansOk=true;
    for(int i=1;i<=46;i++) {
      if (s1.t[i].owner!=s2.t[i].owner || s1.t[i].fans!=s2.t[i].fans ||
          s1.t[i].like!=s2.t[i].like || s1.t[i].dislike!=s2.t[i].dislike) same=false;
      if (s1.t[i].owner<1 || s1.t[i].owner>8) ownersOk=false;
      if (s1.t[i].fans<0) fansOk=false;
      if (s1.t[i].like!=0 && s1.t[i].like==s1.t[i].dislike) fansOk=false;
    }
    check("reset-deterministic", same, "same seed replays the same map");
    // W3b: there is no separate attendance record any more — the fans array
    // IS the record (IMNHOCBFGHJ.LEHPBNDOJAP), so nothing to seed here.
    check("reset-homes", s1.t[7].owner==1 && s1.t[16].owner==2 && s1.t[24].owner==3,
          "fed home territories assigned first");
    check("reset-owners-range", ownersOk, "every owner is a fed 1..8");
    check("reset-sane", fansOk, "fans >= 0, like != dislike");
    check("reset-fresh-seeds", s1.t[2].like==25 && s1.t[2].dislike==15 &&
          s1.t[8].like==17 && s1.t[8].dislike==22 &&
          s1.t[25].like==26 && s1.t[25].dislike==1 &&
          s1.t[32].like==32 && s1.t[32].dislike==7, "hardcoded opening likes/dislikes");
    // A different seed makes a different map (owners differ somewhere).
    AtlasState s3;
    atlasInitState(s3, homes, 8, ratings, champs, avail, 200, 999u, true);
    bool diff=false;
    for(int i=1;i<=46;i++) if (s3.t[i].owner!=s1.t[i].owner) diff=true;
    check("reset-seed-matters", diff && s3.t[7].owner==1, "seed changes the map, homes stay");
  }

  // ── territory share (Atlas.cs BHBLNLBAHFM) ──
  {
    AtlasState s;
    for(int i=1;i<=46;i++){ s.t[i].owner = (i<=23)?1:2; }
    check("share-count", atlasTerritoryShare(s,1,false)==23 && atlasTerritoryShare(s,2,false)==23 &&
          atlasTerritoryShare(s,3,false)==0, "counts per fed");
    check("share-pct", atlasTerritoryShare(s,1,true)==50 && atlasTerritoryShare(s,3,true)==0,
          "23 of 46 is 50%");
    s.t[1].owner=3;
    check("share-rounds", atlasTerritoryShare(s,3,true)==2, "1 of 46 rounds to 2%");
  }

  // ── random territory pick (Atlas.cs IEAIDIKOFGA) ──
  {
    AtlasState s;
    for(int i=1;i<=46;i++){ s.t[i].owner = (i<=10)?1:2; }
    AtlasRand rng; rng.s=777u;
    int owned = atlasRandomTerritory(s, 1, 0, rng);
    check("random-owned", owned>=1 && owned<=10, "fed-restricted pick is owned by the fed");
    // Adjacent to 2 (Canada): neighbours are 1,3,6,7,10 — all owned by fed 1 here.
    int near = atlasRandomTerritory(s, 1, 2, rng);
    check("random-near", near!=2 && atlasIsAdjacent(near,2) && s.t[near].owner==1,
          "near pick is adjacent to the target, not the target, owned by the fed");
    int any = atlasRandomTerritory(s, 0, 0, rng);
    check("random-any", any>=1 && any<=46, "unrestricted pick is a valid territory");
  }

  // ── seize (corrected, lane W3b — IMNHOCBFGHJ.LEHPBNDOJAP: fans ARE the
  // record; a show that beats the fans sets fans = attendance and seizes a
  // foreign territory; no adjacency test in the seize check itself) ──
  {
    AtlasState s;
    for(int i=1;i<=46;i++){ s.t[i].owner=2; s.t[i].fans=1000; }
    s.t[7].owner=1; s.t[7].fans=5000;   // fed 1 holds North East USA
    // atlasCanSeize is the TRAVEL test (can this fed book a show there):
    // 8 (South East USA) borders 7, Japan (24) does not, own land excluded.
    check("seize-border-is-travel", atlasCanSeize(s,1,8) && !atlasCanSeize(s,1,24) &&
          !atlasCanSeize(s,1,7), "border is the travel test, own territory excluded, Japan too far");
    check("seize-needs-crowd", !atlasSeizeByShow(s,1,8,1000) && s.t[8].owner==2,
          "a crowd that only matches the fans does not flip a territory");
    bool took = atlasSeizeByShow(s,1,8,5000);
    check("seize-flips", took && s.t[8].owner==1 && s.t[8].oldOwner==2 && s.t[8].fans==5000,
          "owner flips, old owner kept, fans BECOME the show's attendance");
    check("seize-share-moves", atlasTerritoryShare(s,1,false)==2, "share counts the seized territory");
    // The fans defend: a second invasion must now beat 5000, not 1000.
    check("seize-fans-defend", !atlasSeizeByShow(s,2,8,4000) && s.t[8].owner==1,
          "after the flip, the new fan count (5000) blocks a smaller show");
    // No adjacency test in the seize check: Japan does not border fed-1 land
    // but a big enough show still takes it.
    check("seize-no-adjacency", !atlasCanSeize(s,1,24) && atlasSeizeByShow(s,1,24,5000) &&
          s.t[24].owner==1 && s.t[24].fans==5000,
          "a far territory seizes by crowd alone — adjacency is travel, not the seize test");
    // Your own territory: no flip, but the fans still grow when beaten.
    check("seize-own-raises-fans", !atlasSeizeByShow(s,1,7,6000) && s.t[7].fans==6000,
          "a big show on home soil raises the fans without a flip");
    // War seize: no crowd check, border still required.
    check("seize-war", atlasSeizeByWar(s,2,7) && s.t[7].owner==2 && s.t[7].oldOwner==1,
          "a war win seizes regardless of attendance");
    // Noting attendance raises the fans without flipping the owner.
    check("note-attendance", atlasNoteShowAttendance(s,30,3000) && s.t[30].fans==3000 &&
          s.t[30].owner==2 && !atlasNoteShowAttendance(s,30,2000),
          "a bigger show raises the fans; a smaller one leaves them alone");
    // Court-case follow-up: fed 1 now holds 2 territories (8, 24), so the
    // denominator is (2+1)x2 = 6.
    check("seize-court-denominator", atlasSeizeCourtCaseDenominator(s,1)==6,
          "1-in-6 the old owner sues after losing a territory");
    // Best-attendance seed: fed 1's biggest crowd is 5000 (territories 8, 24).
    check("best-attendance-seed", atlasBestAttendanceSeed(s,1)==5000,
          "best attendance starts at the most fans in owned land");
  }
  {
    // A war win still needs a border: fed 1 holds only North East USA (7),
    // Japan (24) does not border it.
    AtlasState s;
    for(int i=1;i<=46;i++){ s.t[i].owner=2; s.t[i].fans=1000; }
    s.t[7].owner=1;
    check("seize-war-needs-border", !atlasSeizeByWar(s,1,24) && s.t[24].owner==2,
          "a war win against a far territory does not seize it");
  }

  // ── AI-fed expansion (IMNHOCBFGHJ.PBOFPNBOONL) ──
  {
    // Fed 1 is strong (rating 70) with a foothold; fed 2 is weak (rating 50)
    // with tiny crowds everywhere. The expansion is probabilistic by design,
    // so the test tries fixed seeds and requires at least one seize.
    float ratings[MAX_FEDS+1]={0}; ratings[1]=70.f; ratings[2]=50.f;
    bool anySeized=false;
    for (uint32_t seed=1; seed<=50 && !anySeized; seed++) {
      AtlasState s;
      for(int i=1;i<=46;i++){ s.t[i].owner=2; s.t[i].fans=100; }
      s.t[7].owner=1; s.t[7].fans=5000;
      AtlasRand rng; rng.s=seed;
      int took = atlasAiExpand(s, 1, 70.f, 0.f, false, ratings, rng);
      if (took>=1 && took<=46 && s.t[took].owner==1 && s.t[took].fans>100) anySeized=true;
    }
    check("ai-expand-seizes", anySeized,
          "a strong AI fed eventually takes a weak neighbour's territory");
    // ...but never when the crowds are far bigger than any draw it can roll.
    bool neverSeized=true;
    for (uint32_t seed=1; seed<=50; seed++) {
      AtlasState s;
      for(int i=1;i<=46;i++){ s.t[i].owner=2; s.t[i].fans=999999; }
      s.t[7].owner=1; s.t[7].fans=5000;
      AtlasRand rng; rng.s=seed;
      if (atlasAiExpand(s, 1, 70.f, 0.f, false, ratings, rng)!=0) neverSeized=false;
    }
    check("ai-expand-blocked", neverSeized, "huge crowds block AI expansion outright");
    // Invasion-rumor news rolls.
    check("ai-rumor-241", atlasAiInvasionRumor(5,0,1)==241, "1-in-(count x 8) rumor fires news 241");
    check("ai-rumor-242", atlasAiInvasionRumor(5,1,0)==242, "1-in-33 rumor fires news 242");
    check("ai-rumor-none", atlasAiInvasionRumor(5,1,1)==0, "no roll, no rumor");
  }

  // ── territory missions ──
  {
    AtlasState s;
    for(int i=1;i<=46;i++){ s.t[i].owner=2; }
    s.t[24].owner=1;
    Mission m; char t[128];
    m.type=M_SEIZE_TERRITORY; m.target=24;
    check("mission-seize-done", atlasMissionComplete(s,m,1) && !atlasMissionComplete(s,m,2),
          "seize completes when the fed owns the target");
    m.target=25;
    check("mission-seize-open", !atlasMissionComplete(s,m,1), "seize open while another fed holds it");
    m.type=M_EXPAND_TERRITORY; m.target=50;
    check("mission-expand-open", !atlasMissionComplete(s,m,1), "1 of 46 is not beyond 50%");
    for(int i=1;i<=24;i++) s.t[i].owner=1;
    check("mission-expand-done", atlasMissionComplete(s,m,1), "24 of 46 (52%) is beyond 50%");
    m.type=M_POPULARITY;
    check("mission-other-false", !atlasMissionComplete(s,m,1), "non-territory missions are not the Atlas's call");
    m.type=M_SEIZE_TERRITORY; m.target=24; atlasMissionText(m,t,sizeof t);
    check("mission-text-seize", std::strcmp(t,"seize Japan")==0, t);
    m.type=M_EXPAND_TERRITORY; m.target=50; atlasMissionText(m,t,sizeof t);
    check("mission-text-expand", std::strcmp(t,"expand their territory beyond 50%")==0, t);
    m.type=M_FED_RATINGS; m.target=75; atlasMissionText(m,t,sizeof t);
    check("mission-text-delegates", std::strcmp(t,"increase their ratings to 75%")==0, t);
  }

  printf(fails?"RESULT: %d FAILURES\n":"RESULT: ALL PASS\n", fails);
  return fails?1:0;
}
