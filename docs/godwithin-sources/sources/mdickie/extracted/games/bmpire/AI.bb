;///////////////////////////////////// BOOKING MPIRE ////////////////////////////////////
;------------------ ARTIFICIAL INTELLIGENCE (& OTHER PLAYER FUNCTIONS) ---------------------

;////////////////// ARTIFICIAL INTELLIGENCE ///////////////////////////////
Function AI(cyc)
 ;adjust attitude
 If matchState=4 Or LockedOut(cyc) Then randy=Rnd(0,3000) Else randy=Rnd(0,200)
 If randy=0 And matchState=>3 Then GetNewAtt(cyc)
 ;hunt for item/weapon
 If matchState=>3 And matchOTT=0 And matchOfficial=1
  If matchRules=0 Then randy=Rnd(0,3000) Else randy=Rnd(0,5000)
  If randy=2 And no_items>0 And pCarrying(cyc)=0 And pJob(cyc)<>1 And pLimbIntact(cyc,10)=1 Then pAtt(cyc)=10
  If randy=<1 And no_weaps>0 And pCarrying(cyc)=0 And pHolding(cyc)=0 And pJob(cyc)<>1 And pLimbIntact(cyc,10)=1 Then pAtt(cyc)=11
 EndIf
 ;adjust target
 randy=Rnd(0,200)
 If randy=0 And matchState=>3 Then GetNewFoc(cyc)
 If matchState=1 And matchEnter>0 And matchEnter<>cyc And matchEnter=<no_wrestlers And pTeam(cyc)<>pTeam(matchEnter) And pOutTim(matchEnter)<100 And pJob(cyc)<>3
  pFoc(cyc)=matchEnter
 EndIf
 ;force managers out
 If LockedOut(cyc) And matchState=3 And pChaosTim(cyc)=0 And InConfines(pTX#(cyc),pTZ#(cyc),0) Then pAtt(cyc)=1
 ;favour the ring
 If InConfines(pX#(cyc),pZ#(cyc),0)=0 And (matchRules>0 Or matchOTT=1) And matchState=3 And pJob(cyc)=<1 And pEliminated(cyc)=0
  randy=Rnd(0,100)
  If randy=0 Then pTX#(cyc)=Rnd(wBlockX2#(2),wBlockX1#(3)) : pTZ#(cyc)=Rnd(wBlockZ2#(5),wBlockZ1#(4)) : pAtt(cyc)=0
 EndIf
 ;----------------------- ROUTES
 ;RANDOM LOCATION
 If pAtt(cyc)=1
  pFoc(cyc)=0 : pAtt(cyc)=0 : pAttRange(cyc)=10
  If matchRules=0 And matchTeams<2 Then randy=Rnd(1,75) Else randy=Rnd(1,150)
  If pEliminated(cyc)=1 Then randy=Rnd(0,4) ;eliminated
  If pJob(cyc)=3 Then randy=0 ;favour outer ring as manager
  If matchState=4 Or (matchOfficial=0 And matchRules=0) Then randy=4 ;favour backstage after matches
  If matchState<3 Then randy=10 ;favour ring during entrances
  If matchState=3 And matchOTT=1 And pJob(cyc)=<1 And pEliminated(cyc)=0 Then randy=10 ;favour ring in OTT mode
  If matchState=3 And arenaCage>0 And pJob(cyc)=<2 And pEliminated(cyc)=0 Then randy=10 ;favour ring in cage matches
  ;translate
  If randy=0 ;manager moat
   Repeat
    pTX#(cyc)=Rnd(-56,203) : pTZ#(cyc)=Rnd(-157,139)
    If matchTeams>0 And pTeam(cyc)=1 Then pTX#(cyc)=Rnd(-56,70) : pTZ#(cyc)=Rnd(-157,0)
    If matchTeams>0 And pTeam(cyc)=2 Then pTX#(cyc)=Rnd(70,203) : pTZ#(cyc)=Rnd(0,139)
    If KeyDown(207) Then Exit
   Until InConfines(pTX#(cyc),pTZ#(cyc),40)=1 And InConfines(pTX#(cyc),pTZ#(cyc),1)=0
  EndIf
  If randy=1 Or randy=2 Then pTX#(cyc)=Rnd(-56,203) : pTZ#(cyc)=Rnd(-157,139) ;outside ring
  If randy=3 Then pTX#(cyc)=Rnd(49,89) : pTZ#(cyc)=Rnd(140,561) ;aisle
  If randy=4 Then pTX#(cyc)=Rnd(-154,323) : pTZ#(cyc)=Rnd(562,844) ;backstage
  If randy=>5 Then pTX#(cyc)=Rnd(wBlockX2#(2),wBlockX1#(3)) : pTZ#(cyc)=Rnd(wBlockZ2#(5),wBlockZ1#(4)) ;ring
  ;remove existing checkpoints
  pRouteX#(cyc)=999 : pRouteZ#(cyc)=999 : pRouteSatisfied(cyc)=100
 EndIf
 ;FOLLOWING
 ;2. follow enemy close
 If pAtt(cyc)=2 And pFoc(cyc)>0
  pTX#(cyc)=pX#(pFoc(cyc)) : pTZ#(cyc)=pZ#(pFoc(cyc)) : pAttRange(cyc)=10
  If pAnim(pFoc(cyc))=60 Or pAnim(pFoc(cyc))=61 Then pTX#(cyc)=pX#(cyc) : pTZ#(cyc)=pZ#(cyc)
  ;run to win threats
  If pPinning(pFoc(cyc))>0 And (pX#(cyc)<pTX#(cyc)-25 Or pX#(cyc)>pTX#(cyc)+25 Or pZ#(cyc)<pTZ#(cyc)-25 Or pZ#(cyc)>pTZ#(cyc)+25)
   cRunTim(cyc)=10
  EndIf
 EndIf
 ;3. follow enemy medium
 If pAtt(cyc)=3 And pFoc(cyc)>0
  pTX#(cyc)=pX#(pFoc(cyc)) : pTZ#(cyc)=pZ#(pFoc(cyc)) : pAttRange(cyc)=30
 EndIf
 ;4. follow enemy far
 If pAtt(cyc)=4 And pFoc(cyc)>0
  pTX#(cyc)=pX#(pFoc(cyc)) : pTZ#(cyc)=pZ#(pFoc(cyc)) : pAttRange(cyc)=50
  If InVicinity(cyc,pFoc(cyc),8) Then pAtt(cyc)=1 ;reposition if too close
 EndIf
 ;5. follow enemy close for REFEREEING
 If pAtt(cyc)=5 And pFoc(cyc)>0 And pJob(cyc)=1
  pTX#(cyc)=pX#(pFoc(cyc)) : pTZ#(cyc)=pZ#(pFoc(cyc)) : pAttRange(cyc)=10
  If WorthaLook(pFoc(cyc))=2 Then range=20 Else range=18
  If InVicinity(cyc,pFoc(cyc),range)=1
   If WorthaLook(pFoc(cyc))>0 And pChecked(pFoc(cyc))=0 Then cTaunt(cyc)=1 Else GetNewAtt(cyc)
  EndIf
  ;run to it
  If pX#(cyc)<pTX#(cyc)-35 Or pX#(cyc)>pTX#(cyc)+35 Or pZ#(cyc)<pTZ#(cyc)-35 Or pZ#(cyc)>pTZ#(cyc)+35
   cRunTim(cyc)=10
   If InConfines(pX#(cyc),pZ#(cyc),0)=1 And InConfines(pX#(cyc),pZ#(cyc),-30)=0 Then cRunTim(cyc)=0
  EndIf
 EndIf
 ;6. follow enemy close for PINNING
 If pAtt(cyc)=6 And pFoc(cyc)>0 And pJob(cyc)=0
  pTX#(cyc)=pX#(pFoc(cyc)) : pTZ#(cyc)=pZ#(pFoc(cyc)) : pAttRange(cyc)=10
  If InVicinity(cyc,pFoc(cyc),15)=1
   If PinViable(pFoc(cyc)) Then cTaunt(cyc)=1 Else GetNewAtt(cyc)
  EndIf
  ;run to it
  If pX#(cyc)<pTX#(cyc)-30 Or pX#(cyc)>pTX#(cyc)+30 Or pZ#(cyc)<pTZ#(cyc)-30 Or pZ#(cyc)>pTZ#(cyc)+30
   cRunTim(cyc)=10
   If InConfines(pX#(cyc),pZ#(cyc),0)=1 And InConfines(pX#(cyc),pZ#(cyc),-30)=0 Then cRunTim(cyc)=0
  EndIf
 EndIf
 ;10. follow item
 If pAtt(cyc)=10
  If pItemFoc(cyc)=0 Then pItemFoc(cyc)=Rnd(1,no_items)
  pTX#(cyc)=iX#(pItemFoc(cyc)) : pTZ#(cyc)=iZ#(pItemFoc(cyc)) : pAttRange(cyc)=5
 EndIf
 ;11. follow weapon
 If pAtt(cyc)=11
  If pItemFoc(cyc)=0 Then pItemFoc(cyc)=Rnd(1,no_weaps)
  pTX#(cyc)=weapX#(pItemFoc(cyc)) : pTZ#(cyc)=weapZ#(pItemFoc(cyc)) : pAttRange(cyc)=5
 EndIf
 ;-------- TAG ROUTES
 If matchTeams=2 And matchState=3 And pJob(cyc)=0 And pEliminated(cyc)=0 And tmLegal(pTeam(cyc))<>cyc And pChaosTim(cyc)=0 And pAtt(cyc)<15 And pAnim(cyc)<>84
  randy=Rnd(0,1)
  If randy=0 Then pAtt(cyc)=Rnd(16,17) Else pAtt(cyc)=Rnd(15,18)
 EndIf
 ;find pleads
 If matchTeams=2 And matchState=3 And tmLegal(pTeam(cyc))=cyc
  pleader=0
  For v=1 To no_wrestlers
   If cyc<>v And pTeam(cyc)=pTeam(v) And pAnim(v)=82 And pOldAnim(v)=84 And pAnimTim(v)>6 Then pleader=v
  Next
 EndIf
 ;think about making tag
 If pleader>0 Then randy=Rnd(0,5) Else randy=Rnd(0,20+pHealth(cyc)) 
 If randy=0 And matchTeams=2 And matchState=3 And tmLegal(pTeam(cyc))=cyc
  checker=0
  For v=1 To no_wrestlers
   If cyc<>v And pTeam(cyc)=pTeam(v) And pJob(v)=0 And pEliminated(v)=0 And pHealth(v)=>pHealth(cyc) And pAnim(v)=84
    checker=v
   EndIf
  Next
  If pleader>0 Then checker=pleader
  If checker>0 Then pTX#(cyc)=pX#(checker) : pTZ#(cyc)=pZ#(checker) : pAtt(cyc)=0 : pAttRange(cyc)=1 
 EndIf
 ;aim for Position A
 If pAtt(cyc)=15
  pAttRange(cyc)=1
  If pTeam(cyc)=1 Then pTX#(cyc)=wBlockX2#(2)-15 : pTZ#(cyc)=wBlockZ2#(5)+30
  If pTeam(cyc)=2 Then pTX#(cyc)=wBlockX1#(3)-30 : pTZ#(cyc)=wBlockZ1#(4)+15
 EndIf
 ;aim for Position B
 If pAtt(cyc)=16
  pAttRange(cyc)=1
  If pTeam(cyc)=1 Then pTX#(cyc)=wBlockX2#(2)-15 : pTZ#(cyc)=wBlockZ2#(5)+12
  If pTeam(cyc)=2 Then pTX#(cyc)=wBlockX1#(3)-12 : pTZ#(cyc)=wBlockZ1#(4)+15
 EndIf
 ;aim for Position C
 If pAtt(cyc)=17
  pAttRange(cyc)=1
  If pTeam(cyc)=1 Then pTX#(cyc)=wBlockX2#(2)+12 : pTZ#(cyc)=wBlockZ1#(5)-15
  If pTeam(cyc)=2 Then pTX#(cyc)=wBlockX1#(3)+15 : pTZ#(cyc)=wBlockZ1#(4)-12
 EndIf
 ;aim for Position D
 If pAtt(cyc)=18
  pAttRange(cyc)=1
  If pTeam(cyc)=1 Then pTX#(cyc)=wBlockX2#(2)+30 : pTZ#(cyc)=wBlockZ1#(5)-15
  If pTeam(cyc)=2 Then pTX#(cyc)=wBlockX1#(3)+15 : pTZ#(cyc)=wBlockZ1#(4)-30
 EndIf
 ;---------- FOLLOW ROUTE
 PathFinding(cyc)
 ;---------- ITEM INTERACTION
 If pAtt(cyc)=10 And pItemFoc(cyc)>0 And pCarrying(cyc)=0 And pReady(cyc)=1 And Isolated(cyc,17) And pLimbIntact(cyc,10)=1
  If ItemInVicinity(cyc,pItemFoc(cyc),10)=1 
   cPick(cyc)=1 : cRun(cyc)=0
   randy=Rnd(0,2)
   If randy=0 And pHolding(cyc)>0 And weapBurning(pHolding(cyc))=1 And iBurning(pItemFoc(cyc))=0 And iFlammable(iType(pItemFoc(cyc)))=1 And pCarrying(cyc)=0 Then cRun(cyc)=1
  EndIf
  If pCarrying(cyc)>0 Then pAtt(cyc)=1 : pItemFoc(cyc)=0
 EndIf
 If pAtt(cyc)=11 And pItemFoc(cyc)>0 And pCarrying(cyc)=0 And pHolding(cyc)=0 And Isolated(cyc,17) And pLimbIntact(cyc,10)=1
  If WeaponCollide(cyc,pItemFoc(cyc),pX#(cyc),pZ#(cyc),0)=1
   cPick(cyc)=1 : cRun(cyc)=0
   randy=Rnd(0,5)
   If randy=0 And weapBurning(pItemFoc(cyc))=0 And weapFlammable(weapType(pItemFoc(cyc)))=1 And pCarrying(cyc)=0 Then cRun(cyc)=1
  EndIf
  If pHolding(cyc)>0 Then GetNewAtt(cyc) : pItemFoc(cyc)=0
 EndIf
 ;occassional drop
 randy=Rnd(0,50)
 If randy=0 And pCarrying(cyc)>0 Then cPick(cyc)=1 : cGrab(cyc)=0 : cRun(cyc)=0 : cAttack(cyc)=0
 randy=Rnd(0,500)
 If matchState=3 And matchRules=2 And pHolding(cyc)>0 And FindPolice()>0 And InConfines(pX#(cyc),pZ#(cyc),0)=1 And pJob(cyc)=0 And pEliminated(cyc)=0
  randy=Rnd(1,2) ;don't get DQ'ed!
 EndIf
 If matchState<3 And matchPromo>0 And weapType(pHolding(cyc))=6 Then randy=5
 If randy=<1 And pHolding(cyc)>0 And matchState=>3 Then cGrab(cyc)=1 : cPick(cyc)=0 : cAttack(cyc)=0
 If randy=2 And pHolding(cyc)>0 And matchState=>3 Then cGrab(cyc)=0 : cPick(cyc)=1 : cAttack(cyc)=0
 ;item attraction
 If pReady(cyc)=1 And no_items>0 And pCarrying(cyc)=0 And pAtt(cyc)<>5 And pLimbIntact(cyc,10)=1 And matchState=>3 And Isolated(cyc,17)
  For v=1 To no_items
   randy=Rnd(0,500)
   If ItemBusy(v)=pFoc(cyc) Then randy=0
   If randy=0 And ItemInVicinity(cyc,v,12)=1 And iCarrier(v)=0 And iCarryY#(iType(v),iState(v))=>0 And (pLimbIntact(cyc,10)=1 Or pLimbIntact(cyc,11)=1)
    pItemFoc(cyc)=v : pAtt(cyc)=10
   EndIf
  Next
 EndIf
 If pReady(cyc)=1 And no_weaps>0 And pHolding(cyc)=0 And pAtt(cyc)<>5 And pLimbIntact(cyc,10)=1 And Isolated(cyc,17)
  For v=1 To no_weaps
   randy=Rnd(0,10)
   If randy=0 And WeaponCollide(cyc,v,pX#(cyc),pZ#(cyc),3)=1 Then pItemFoc(cyc)=v : pAtt(cyc)=11
  Next
 EndIf
 ;---------- ENEMY INTERACTION
 If pReady(cyc)=1
  ;enemy attraction
  For v=1 To no_plays
   If pJob(cyc)=1 Then range=30 Else range=20
   If InVicinity(cyc,v,range)=1 And pTeam(v)<>pTeam(cyc) And pAtt(cyc)<>5 And matchState=>3
    If pCarrying(cyc)>0 And pFoc(v)=cyc And pReady(v)=1 And pJob(v)<>1 Then cPick(cyc)=1 : cGrab(cyc)=0 : cRun(cyc)=0 : cAttack(cyc)=0
    If pFoc(v)=cyc And pJob(cyc)=0 Then randy=Rnd(0,3) Else randy=Rnd(0,100) ;standard attraction
    If InConfines(CurrX#(v),CurrZ#(v),0)=0 Then randy=Rnd(0,300) ;less interested in outside antics
    If pEliminated(v)=1 Or pJob(v)<>0 Then randy=Rnd(0,2000) ;less interested in non-wrestlers
    If matchTeams=2 And LegalMan(cyc)=1 And LegalMan(v)=0 Then randy=Rnd(0,2000) ;less interested in teammates
    If pJob(cyc)=1 And LockedOut(v) And InConfines(pX#(v),pZ#(v),0) Then randy=Rnd(0,20) ;punish intruders
    If randy=0 And pFoc(cyc)<>v Then pFoc(cyc)=v : pAtt(cyc)=2
   EndIf
  Next
 EndIf
 ;ATTACKING
 If StompViable(pFoc(cyc))=1 Then range=13 Else range=17
 If InVicinity(cyc,pFoc(cyc),range)=1 And pFoc(cyc)>0 And pTeam(pFoc(cyc))<>pTeam(cyc) And AttackSensible(cyc,pFoc(cyc)) And cPick(cyc)=0 And pAtt(cyc)<>6
  If InRange(cyc,pFoc(cyc),3,5)=1
   randy=Rnd(0,pIntensity(cyc))
   If pJob(cyc)=1 And pChar(pFoc(cyc))<>charEnemy(pChar(cyc)) Then randy=99 ;castrate refs
   If matchState<>3 Or LockedOut(cyc) Or pJob(pFoc(cyc))=1 Then randy=Rnd(0,pIntensity(cyc)*3)
   If pJob(cyc)=1 And LockedOut(pFoc(cyc)) Then randy=Rnd(0,50)
   If pJob(cyc)=1 And pRefPissed(cyc)>0 Then randy=0
   ;be quick against potent enemies
   If pReady(pFoc(cyc))=1 Or pHolding(cyc)>0 Or pHolding(pFoc(cyc))>0
    If randy=<8 And AttackViable(pFoc(cyc)) Then cRun(cyc)=0 : cAttack(cyc)=1 : cGrab(cyc)=0
    If randy=9 And AttackViable(pFoc(cyc)) Then cAttack(cyc)=1 : cGrab(cyc)=1
    If randy=10 And GrabViable(pFoc(cyc)) Then cRun(cyc)=0 : cAttack(cyc)=0 : cGrab(cyc)=1
   EndIf
   ;be strong against weakened enemies
   If (pReady(pFoc(cyc))=0 Or pSpecial(cyc)>0) And pHolding(pFoc(cyc))=0
    If randy=<4
     rando=Rnd(0,pIntensity(cyc))
     If rando=0 Or StompViable(pFoc(cyc)) Or AttackViable(pFoc(cyc)) Then cRun(cyc)=0 : cAttack(cyc)=1 : cGrab(cyc)=0
    EndIf
    If randy=5 Or randy=6
     rando=Rnd(0,pIntensity(cyc))
     If rando=0 Or StompViable(pFoc(cyc)) Or AttackViable(pFoc(cyc)) Then cAttack(cyc)=1 : cGrab(cyc)=1
    EndIf
    If randy=>7 And randy=<10 And pAnim(pFoc(cyc))<>90
     rando=Rnd(0,pIntensity(cyc))
     If rando=0 Or StompViable(pFoc(cyc)) Or GrabViable(pFoc(cyc)) Then cRun(cyc)=0 : cAttack(cyc)=0 : cGrab(cyc)=1
    EndIf
   EndIf
   If pCarrying(cyc)>0 Then cPick(cyc)=1 : cGrab(cyc)=0 : cRun(cyc)=0 : cAttack(cyc)=0
  EndIf
 EndIf
 ;------------- REFEREEING
 If pJob(cyc)=1 And pRefPissed(cyc)=0 And pReady(cyc)=1
   For v=1 To no_wrestlers
    If WorthaLook(v)>0 And pChecked(v)=0 And cyc<>v And pAtt(cyc)<>5
     pFoc(cyc)=v : pAtt(cyc)=5
     If pCarrying(cyc)>0 Then cPick(cyc)=1 : cGrab(cyc)=0 : cRun(cyc)=0 : cAttack(cyc)=0
    EndIf
   Next
 EndIf
 ;FIND PIN OPPORTUNITIES
 If pJob(cyc)=0 And pEliminated(cyc)=0 And matchPins=1 And matchState=3 And FallsCount(cyc) And pAtt(cyc)<>6 ;And pReady(cyc)=1
   For v=1 To no_wrestlers
    If pJob(v)=0 And pEliminated(v)=0 And PinViable(v) And pTeam(cyc)<>pTeam(v) And pDT(v)>100 And pPinner(v)=0
     chance=(250-pDT(v))+pIntensity(cyc)
     If chance<0 Then chance=1
     randy=Rnd(0,chance)
     If randy=0 And InVicinity(cyc,v,50) Then pAtt(cyc)=6 : pFoc(cyc)=v
    EndIf
   Next
 EndIf
 ;FIND WIN THREATS
 randy=Rnd(0,25)
 If randy=0 And pJob(cyc)<>1 And matchState=3 And pReady(cyc)=1 
   For v=1 To no_wrestlers
    If cyc<>v And pTeam(cyc)<>pTeam(v) And pPinning(v)>0 And (pTeam(pPinning(v))=pTeam(cyc) Or matchType<>5) Then pFoc(cyc)=v : pAtt(cyc)=2
    If cyc<>v And pTeam(cyc)<>pTeam(v) And pGrappling(v)>0 And pStretched(pGrappling(v))>0 And (pTeam(pGrappling(v))=pTeam(cyc) Or matchType<>5) Then pFoc(cyc)=v : pAtt(cyc)=2
   Next
 EndIf
End Function

;GET NEW AI ATTITUDE
Function GetNewAtt(cyc)
 pAtt(cyc)=Rnd(1,3)
 randy=Rnd(0,4)
 If matchRules>0 And InConfines(pX#(cyc),pZ#(cyc),0)=0 Then randy=0
 If randy>0 And LockedOut(cyc)=0 Then pAtt(cyc)=2
 If pJob(cyc)=1 And pAtt(cyc)=>2 Then pAtt(cyc)=4
 If pSpecial(cyc)>0 Or pJob(cyc)=2 Then pAtt(cyc)=2
 If pJob(cyc)=0 And pEliminated(cyc)=0 And matchTimeLim>0 And matchTimeLim=matchMins-1 Then pAtt(cyc)=2
 If pAtt(cyc)>1 And pFoc(cyc)=0 And pControl(cyc)=0 Then GetNewFoc(cyc)
 If pJob(cyc)<>3 And matchState<3 Then pAtt(cyc)=1
 ;ref's ignore outsiders
 If pJob(cyc)=1 And pAtt(cyc)=4 And InConfines(pX#(pFoc(cyc)),pZ#(pFoc(cyc)),0)=0 And matchState=3 And matchRules>0
  pAtt(cyc)=1
 EndIf
 ;remove existing checkpoints
 pRouteX#(cyc)=999 : pRouteZ#(cyc)=999 : pRouteSatisfied(cyc)=100
End Function

;GET NEW ENEMY
Function GetNewFoc(cyc)
 its=0
 Repeat
  satisfied=1 : v=Rnd(1,no_plays)
  ;If matchTeams=2 Then v=Rnd(0,no_plays) Else v=Rnd(1,no_plays)
  randy=Rnd(0,1)
  If randy=0 And matchTeams=<0 And matchLeader>0 And cyc<>matchLeader And pTeam(matchLeader)<>pTeam(cyc) 
   v=matchLeader ;hunt for leader
  EndIf
  If matchState=3 And pJob(cyc)=<1 And (LegalMan(cyc) Or pJob(cyc)=1) 
   If pJob(v)<>0 Or pEliminated(v)=1 Or LegalMan(v)=0 Then satisfied=0 ;focus on combatants
  EndIf
  If pJob(cyc)=0 And pTeam(cyc)=pTeam(v) Then satisfied=0 ;bypass team-mates
  If v>0 And pOutTim(v)=0 Then satisfied=0 ;don't focus on inactive characters
  If v=cyc Then satisfied=0 ;don't focus on self!
  its=its+1
  If its>500 Then v=0 : satisfied=1 : Exit
  If KeyDown(207) Then Marque(cyc,99,1) : Exit
 Until satisfied=1
 pFoc(cyc)=v 
End Function

;///////////////////// PATH FINDING CODE /////////////////////////////
Function PathFinding(cyc)
 ;controllers
 pRefPissed(cyc)=pRefPissed(cyc)-1
 If pRefPissed(cyc)<0 Then pRefPissed(cyc)=0
 pNowhere(cyc)=pNowhere(cyc)-1
 If pNowhere(cyc)<0 Then pNowhere(cyc)=0
 pSatisfied(cyc)=pSatisfied(cyc)-1
 If pSatisfied(cyc)<0 Then pSatisfied(cyc)=0
 pRouteSatisfied(cyc)=pRouteSatisfied(cyc)-1
 If pRouteSatisfied(cyc)<0 Then pRouteSatisfied(cyc)=0
 cUpTim(cyc)=cUpTim(cyc)-1
 If cUpTim(cyc)<0 Then cUpTim(cyc)=0
 cDownTim(cyc)=cDownTim(cyc)-1
 If cDownTim(cyc)<0 Then cDownTim(cyc)=0
 cLeftTim(cyc)=cLeftTim(cyc)-1
 If cLeftTim(cyc)<0 Then cLeftTim(cyc)=0
 cRightTim(cyc)=cRightTim(cyc)-1
 If cRightTim(cyc)<0 Then cRightTim(cyc)=0
 ;------------------ SUB ROUTE?
 If matchState=>3 And pRouteSatisfied(cyc)=0 And pRouteX#(cyc)=999 And pRouteZ#(cyc)=999 
  FindDetour(cyc)
 EndIf
 ;has it been used?
 If pX#(cyc)>pRouteX#(cyc)-5 And pX#(cyc)<pRouteX#(cyc)+5 And pZ#(cyc)>pRouteZ#(cyc)-5 And pZ#(cyc)<pRouteZ#(cyc)+5 And pRouteSatisfied(cyc)=0 
  pTX#(cyc)=pTempX#(cyc) : pTZ#(cyc)=pTempZ#(cyc) : pAtt(cyc)=0
  pRouteX#(cyc)=999 : pRouteZ#(cyc)=999 : pRouteSatisfied(cyc)=100
  FindDetour(cyc)
 EndIf
 ;apply route
 If pRouteX#(cyc)<>999 And pRouteZ#(cyc)<>999 Then pTX#(cyc)=pRouteX#(cyc) : pTZ#(cyc)=pRouteZ#(cyc) : pAttRange(cyc)=3
 ;---------- EXECUTION
 If pSatisfied(cyc)=0
  If pX#(cyc)<pTX#(cyc) Then cRightTim(cyc)=15
  If pX#(cyc)>pTX#(cyc) Then cLeftTim(cyc)=15
  If pZ#(cyc)<pTZ#(cyc) Then cUpTim(cyc)=15
  If pZ#(cyc)>pTZ#(cyc) Then cDownTim(cyc)=15
  If pX#(cyc)<pTX#(cyc)-100 Or pX#(cyc)>pTX#(cyc)+100 Or pZ#(cyc)<pTZ#(cyc)-100 Or pZ#(cyc)>pTZ#(cyc)+100
   cRunTim(cyc)=15 ;running
   If InConfines(pX#(cyc),pZ#(cyc),0)=1 And InConfines(pX#(cyc),pZ#(cyc),-30)=0 Then cRunTim(cyc)=0
  EndIf
 EndIf
 If cUpTim(cyc)>0 Then cUp(cyc)=1
 If cDownTim(cyc)>0 Then cDown(cyc)=1
 If cLeftTim(cyc)>0 Then cLeft(cyc)=1
 If cRightTim(cyc)>0 Then cRight(cyc)=1
 If cRunTim(cyc)>0 Then cRun(cyc)=1
 ;satisfied?
 If pX#(cyc)>pTX#(cyc)-pAttRange(cyc) And pX#(cyc)<pTX#(cyc)+pAttRange(cyc) Then cLeft(cyc)=0 : cRight(cyc)=0
 If pZ#(cyc)>pTZ#(cyc)-pAttRange(cyc) And pZ#(cyc)<pTZ#(cyc)+pAttRange(cyc) Then cUp(cyc)=0 : cDown(cyc)=0
 If pX#(cyc)>pTX#(cyc)-pAttRange(cyc) And pX#(cyc)<pTX#(cyc)+pAttRange(cyc) And pZ#(cyc)>pTZ#(cyc)-pAttRange(cyc) And pZ#(cyc)<pTZ#(cyc)+pAttRange(cyc) 
  ;pTX#(cyc)=pX#(cyc) : pTZ#(cyc)=pZ#(cyc)
  If matchState=4 Then pSatisfied(cyc)=100 Else pSatisfied(cyc)=20
  If matchState=3 And LockedOut(cyc) And InConfines(pX#(cyc),pZ#(cyc),0)=0 Then pSatisfied(cyc)=200 
  If matchState<3 And InConfines(pX#(cyc),pZ#(cyc),0) Then pSatisfied(cyc)=100
  If pJob(cyc)=1 And pAtt(cyc)=2 Then pAtt(cyc)=4
 EndIf
 ;sensible direction use
 If cUp(cyc)=1 And cDownTim(cyc)>0 Then cUp(cyc)=0
 If cDown(cyc)=1 And cUpTim(cyc)>0 Then cDown(cyc)=0
 If cLeft(cyc)=1 And cRightTim(cyc)>0 Then cLeft(cyc)=0
 If cRight(cyc)=1 And cLeftTim(cyc)>0 Then cRight(cyc)=0
 ;check making progress
 If pNowhere(cyc)>30;45
  pNowhere(cyc)=0 : pAtt(cyc)=1 ;GetNewAtt(cyc)
  pRouteX#(cyc)=999 : pRouteZ#(cyc)=999
  randy=Rnd(0,2)
  If randy=0
   For v=1 To no_items
    If ItemInVicinity(cyc,v,20)=1 And iCarryY#(iType(v),iState(v))=>0 Then pItemFoc(cyc)=v : cPick(cyc)=1 : cRun(cyc)=0 : cGrab(cyc)=0
   Next
  EndIf
 EndIf
 ;--- TAUNTING
 If matchState=4 Then randy=Rnd(0,75) Else randy=Rnd(0,300)
 If DirPressed(cyc) And pReady(cyc)=1 And matchState=3 Then randy=1
 If randy=0 And (Isolated(cyc,15)=1 Or pAnim(cyc)=84) Then cTaunt(cyc)=1
End Function

;FIND DETOURS
Function FindDetour(cyc)
  ;get through video legs
  sider=0
  If pTZ#(cyc)>433 And pZ#(cyc)>433 And pZ#(cyc)<465 And (pX#(cyc)<40 Or pX#(cyc)>90) Then sider=1
  If sider=1 Or (pTZ#(cyc)>436 And pZ#(cyc)<436) Or (pTZ#(cyc)<436 And pZ#(cyc)>436)
   pTempX#(cyc)=pTX#(cyc) : pTempZ#(cyc)=pTZ#(cyc)
   pRouteX#(cyc)=69
   If sider=1 Then pRouteZ#(cyc)=433 Else pRouteZ#(cyc)=436
  EndIf
  ;get out of office
  If pX#(cyc)<-39 And pZ#(cyc)>560 And (pTX#(cyc)>-39 Or pTZ#(cyc)<560)
   pTempX#(cyc)=pTX#(cyc) : pTempZ#(cyc)=pTZ#(cyc)
   pRouteX#(cyc)=69 : pRouteZ#(cyc)=667
  EndIf 
  ;get into office
  If pTX#(cyc)<-39 And pTZ#(cyc)>560 And (pX#(cyc)>-39 Or pZ#(cyc)<560)
   pTempX#(cyc)=pTX#(cyc) : pTempZ#(cyc)=pTZ#(cyc)
   If pZ#(cyc)>465 Then pRouteX#(cyc)=-39 Else pRouteX#(cyc)=69
   pRouteZ#(cyc)=667
  EndIf
  ;get out of locker
  If pX#(cyc)>153 And pZ#(cyc)>560 And (pTX#(cyc)<153 Or pTZ#(cyc)<560)
   pTempX#(cyc)=pTX#(cyc) : pTempZ#(cyc)=pTZ#(cyc)
   pRouteX#(cyc)=69 : pRouteZ#(cyc)=721
  EndIf 
  ;get into locker
  If pTX#(cyc)>153 And pTZ#(cyc)>560 And (pX#(cyc)<153 Or pZ#(cyc)<560)
   pTempX#(cyc)=pTX#(cyc) : pTempZ#(cyc)=pTZ#(cyc)
   If pZ#(cyc)>465 Then pRouteX#(cyc)=153 Else pRouteX#(cyc)=69
   pRouteZ#(cyc)=721
  EndIf
  ;avoid railings on way up 
  If pTZ#(cyc)>140 And pZ#(cyc)<140 And (pX#(cyc)<45 Or pX#(cyc)>85)
   pTempX#(cyc)=pTX#(cyc) : pTempZ#(cyc)=pTZ#(cyc)
   pRouteX#(cyc)=69 : pRouteZ#(cyc)=140
  EndIf
  ;avoid railings on way down
  If pTZ#(cyc)<140 And pZ#(cyc)>140 And (pTX#(cyc)<45 Or pTX#(cyc)>85) And pZ#(cyc)<450
   pTempX#(cyc)=pTX#(cyc) : pTempZ#(cyc)=pTZ#(cyc)
   pRouteX#(cyc)=69 : pRouteZ#(cyc)=140
  EndIf
End Function

;/////////////////////////// COLLISION DETECTION //////////////////////////////////////
Function EnforceBlocks(cyc)
 ;world limits
 If CurrX#(cyc)>wEast# Then pX#(cyc)=wEast#
 If CurrX#(cyc)<wWest# Then pX#(cyc)=wWest#
 If CurrZ#(cyc)>wNorth# Then pZ#(cyc)=wNorth#
 If CurrZ#(cyc)<wSouth# Then pZ#(cyc)=wSouth#
 ;WORLD BLOCKS
 If pExcusedWorld(cyc)=0 
  For v=1 To no_blocks
   If pOldX#(cyc)<wBlockX2#(v) And pOldX#(cyc)>wBlockX1#(v) And pOldZ#(cyc)<wBlockZ2#(v) And pOldZ#(cyc)>wBlockZ1#(v)
   Else
    excused=0
    If pExcusedEdge(cyc)=1 And v=>2 And v=<5 Then excused=1 ;excused ropes (for throw outs)
    ;If pAnim(cyc)=41 And v=1 Then excused=1
	If CurrX#(cyc)<wBlockX2#(v) And CurrX#(cyc)>wBlockX1#(v) And CurrZ#(cyc)<wBlockZ2#(v) And CurrZ#(cyc)>wBlockZ1#(v) And pY#(cyc)>wBlockY1#(v) And pY#(cyc)<wBlockY2#(v) And excused=0
     If pOldX#(cyc)<wBlockX2#(v) And pOldX#(cyc)>wBlockX1#(v) Then pZ#(cyc)=pOldZ#(cyc)
	 If pOldZ#(cyc)<wBlockZ2#(v) And pOldZ#(cyc)>wBlockZ1#(v) Then pX#(cyc)=pOldX#(cyc)
	 If DirPressed(cyc)=1 And pX#(cyc)=pOldX#(cyc) And pZ#(cyc)=pOldZ#(cyc) Then pNowhere(cyc)=pNowhere(cyc)+2
	EndIf
   EndIf
  Next
  ;additional checks
  If pReady(cyc)=1 And pY#(cyc)<>wGround# And InConfines(pX#(cyc),pZ#(cyc),0)=0 Then pY#(cyc)=wGround#
  If pReady(cyc)=1 Or pAnim(cyc)=40 Or pAnim(cyc)=41 ;confine to ring
   If pY#(cyc)=wStage# And CurrX#(cyc)<wBlockX2#(2) Then pX#(cyc)=wBlockX2#(2) 
   If pY#(cyc)=wStage# And CurrX#(cyc)>wBlockX1#(3) Then pX#(cyc)=wBlockX1#(3) 
   If pY#(cyc)=wStage# And CurrZ#(cyc)<wBlockZ2#(5) Then pZ#(cyc)=wBlockZ2#(5) 
   If pY#(cyc)=wStage# And CurrZ#(cyc)>wBlockZ1#(4) Then pZ#(cyc)=wBlockZ1#(4) 
  EndIf
  If pReady(cyc)=1 And pY#(cyc)<>wStage# And InConfines(pX#(cyc),pZ#(cyc),-10) Then pY#(cyc)=wStage#
  ;hide eliminated guys
  If pEliminated(cyc)=1 And optHideElim=1 And matchRemaining=>4 And pOutTim(cyc)>1200 And pControl(cyc)=0 And pPinner(cyc)=0 And pGrappler(cyc)=0 And cyc<>camFoc
   pX#(cyc)=0 : pZ#(cyc)=1000 : pOldX#(cyc)=0 : pOldZ#(cyc)=1000
   pReady(cyc)=0 : pAnim(cyc)=999
   HideEntity p(cyc)
  EndIf
 EndIf
 ;ITEM BLOCKS
 If pExcusedItems(cyc)=0 
  For v=1 To no_items
   If CurrX#(cyc)<iX#(v)+30 And CurrX#(cyc)>iX#(v)-30 And CurrZ#(cyc)<iZ#(v)+30 And CurrZ#(cyc)>iZ#(v)-30 And pY#(cyc)>iY#(v)-5 And pY#(cyc)<iY#(v)+10 And iState(v)=0
    If ItemCollide(cyc,v,pOldX#(cyc),pOldZ#(cyc),0)=0 
     If ItemCollide(cyc,v,CurrX#(cyc),CurrZ#(cyc),0.5)=1
      If ItemCollide(cyc,v,pOldX#(cyc),CurrZ#(cyc),0.5)=1 Then pZ#(cyc)=pOldZ#(cyc)
      If ItemCollide(cyc,v,CurrX#(cyc),pOldZ#(cyc),0.5)=1 Then pX#(cyc)=pOldX#(cyc)
      ;If ItemCollide(cyc,v,pX#(cyc),pZ#(cyc),0)=1 Then pX#(cyc)=pOldX#(cyc) : pZ#(cyc)=pOldZ#(cyc)  
      If DirPressed(cyc)=1 And pReady(cyc)=1 ;interact
       If pX#(cyc)=pOldX#(cyc) And pZ#(cyc)=pOldZ#(cyc) Then pNowhere(cyc)=pNowhere(cyc)+3
       If cRun(cyc)=1 Then pFriction(cyc)=pFriction(cyc)+4 Else pFriction(cyc)=pFriction(cyc)+2
       If pFriction(cyc)=>20 And iClimbable#(iType(v))>0 And pCarrying(cyc)=0 And iCarrier(v)=0 And ItemBusy(v)=0
        PointEntity p(cyc),i(v)
        pYA#(cyc)=CleanAngle#(EntityYaw(p(cyc)))
        pPerch(cyc)=v : pPerchY#(cyc)=iClimbable#(iType(v))
        pPerchX#(cyc)=iX#(v) : pPerchZ#(cyc)=iZ#(v) : pGround#(cyc)=iY#(v)
        pAnim(cyc)=62 : pAnimTim(cyc)=-1 : pFriction(cyc)=0
       EndIf
      EndIf
     EndIf
    EndIf
   EndIf
  Next
 EndIf
 ;HUMAN BLOCKS
 If pExcusedPlays(cyc)=0
  size#=7
  For v=1 To no_plays
   ;excused=0
   ;If matchTeams=-1 And optHideElim=1 And pOutTim(v)=0 And pJob(v)=0 Then excused=1 ;excuse hidden
   If pOldX#(cyc)<CurrX#(v)+size# And pOldX#(cyc)>CurrX#(v)-size# And pOldZ#(cyc)<CurrZ#(v)+size# And pOldZ#(cyc)>CurrZ#(v)-size# And cyc<>v
   Else
	If CurrX#(cyc)<CurrX#(v)+size# And CurrX#(cyc)>CurrX#(v)-size# And CurrZ#(cyc)<CurrZ#(v)+size# And CurrZ#(cyc)>CurrZ#(v)-size# And pY#(cyc)=>pY#(v) And pY#(cyc)<pY#(v)+15 And cyc<>v And pExcusedPlays(v)=0
     If pOldX#(cyc)<CurrX#(v)+size# And pOldX#(cyc)>CurrX#(v)-size# Then pZ#(cyc)=pOldZ#(cyc)
     If pOldZ#(cyc)<CurrZ#(v)+size# And pOldZ#(cyc)>CurrZ#(v)-size# Then pX#(cyc)=pOldX#(cyc)
     If DirPressed(cyc)=1 And pX#(cyc)=pOldX#(cyc) And pZ#(cyc)=pOldZ#(cyc) Then pNowhere(cyc)=pNowhere(cyc)+2
	EndIf
   EndIf
  Next
 EndIf
End Function

;ENFORCE BLOCKS FOR PROJECTIONS
Function EnforceProjection(cyc)
 PositionEntity dummy,pX#(cyc),pY#(cyc),pZ#(cyc)
 RotateEntity dummy,0,pYA#(cyc),0
 MoveEntity dummy,(EntityX(pLimb(cyc,12))/2.5),(EntityY(pLimb(cyc,12))/2.5),(EntityZ(pLimb(cyc,12))/2.5)
 pProjX#(cyc)=EntityX(dummy)
 pProjY#(cyc)=EntityY(dummy)
 pProjZ#(cyc)=EntityZ(dummy)
 ;check blocks
 If pExcusedWorld(cyc)=0 
  For v=1 To no_blocks
   If pProjX#(cyc)<wBlockX2#(v) And pProjX#(cyc)>wBlockX1#(v) And pProjZ#(cyc)<wBlockZ2#(v) And pProjZ#(cyc)>wBlockZ1#(v) And pY#(cyc)>wBlockY1#(v) And pY#(cyc)<wBlockY2#(v)
    its=0
    Repeat
     conflict=0 : excused=0
     If pExcusedEdge(cyc)=1 And v=>2 And v=<5 Then excused=1
     If pProjX#(cyc)<wBlockX2#(v) And pProjX#(cyc)>wBlockX1#(v) And pProjZ#(cyc)<wBlockZ2#(v) And pProjZ#(cyc)>wBlockZ1#(v) And pY#(cyc)>wBlockY1#(v) And pY#(cyc)<wBlockY2#(v) And excused=0
      If pOldZ#(cyc)<wBlockZ2#(v) And pOldZ#(cyc)>wBlockZ1#(v)
       If pProjX#(cyc)>pOldProjX#(cyc) Then pX#(cyc)=pX#(cyc)-1
       If pProjX#(cyc)<pOldProjX#(cyc) Then pX#(cyc)=pX#(cyc)+1
      EndIf
      If pOldX#(cyc)<wBlockX2#(v) And pOldX#(cyc)>wBlockX1#(v)
       If pProjZ#(cyc)>pOldProjZ#(cyc) Then pZ#(cyc)=pZ#(cyc)-1
       If pProjZ#(cyc)<pOldProjZ#(cyc) Then pZ#(cyc)=pZ#(cyc)+1
      EndIf
      PositionEntity dummy,pX#(cyc),pY#(cyc),pZ#(cyc)
      RotateEntity dummy,0,pYA#(cyc),0
 	  MoveEntity dummy,(EntityX(pLimb(cyc,12))/2.5),0,(EntityZ(pLimb(cyc,12))/2.5)
 	  pProjX#(cyc)=EntityX(dummy)
 	  pProjZ#(cyc)=EntityZ(dummy)
      conflict=1
     EndIf
     its=its+1
     If its>1000 Then conflict=0
     If KeyDown(207) Then Exit   
    Until conflict=0 
   EndIf
  Next
 EndIf
End Function

;/////////////////////////////// UTILITY FUNCTIONS //////////////////////////////////////

;RESET ALL EXCUSES
Function ResetExcuses(cyc,value)
 pExcusedWorld(cyc)=value : pExcusedEdge(cyc)=value
 pExcusedItems(cyc)=value : pExcusedPlays(cyc)=value
End Function

;GET CLEAN ANGLE
Function CleanAngle#(a#)
 value#=a#
 If a#<0 Then value#=360-(a#-a#-a#)
 If a#>360 Then value#=a#-360
 Return value#
End Function

;GET BEST ANGLE ROUTE
Function BestRoute#(sA#,tA#,speed#)
 If sA#<tA# Then value#=speed# Else value#=-speed#
 If sA#>270 And tA#<90 Then value#=speed#
 If sA#<90 And tA#>270 Then value#=-speed#
 Return value#
End Function

;OPPONENT IN RANGE?
Function InRange(cyc,v,width,depth)
 value=0
 If cyc<>v
  PositionEntity dummy,pX#(cyc),pY#(cyc),pZ#(cyc)
  RotateEntity dummy,0,pYA#(cyc),0
  MoveEntity dummy,-width,0,-2
  ;find collision
  For countX=0 To width*2
   For countZ=0 To depth
    MoveEntity dummy,0,0,0.5
    If countZ>0 And EntityX(dummy)>CurrX#(v)-5 And EntityX(dummy)<CurrX#(v)+5 And EntityZ(dummy)>CurrZ#(v)-5 And EntityZ(dummy)<CurrZ#(v)+5 And pY#(cyc)>pY#(v)-22 And pY#(cyc)<pY#(v)+22
     value=1 
    EndIf
   Next
   MoveEntity dummy,1,0,0
  Next
 EndIf
 Return value
End Function

;OPPONENT IN VICINITY?
Function InVicinity(cyc,v,range)
 value=0
 If pX#(cyc)<CurrX#(v)+range And pX#(cyc)>CurrX#(v)-range And pZ#(cyc)<CurrZ#(v)+range And pZ#(cyc)>CurrZ#(v)-range And pY#(cyc)>pY#(v)-22 And pY#(cyc)<pY#(v)+22 And cyc<>v
  value=1
 EndIf
 Return value
End Function

;FLIGHT IN LINE WITH OPPONENT?
Function InLineWIth(cyc,v,range)
 value=0
 If pX#(cyc)<pX#(v)+range And pX#(cyc)>pX#(v)-range And pZ#(cyc)<pZ#(v)+range And pZ#(cyc)>pZ#(v)-range And cyc<>v
  value=1
 EndIf
 Return value
End Function

;ENTITY IN CONFINES OF RING?
Function InConfines(x#,z#,offset#)
 value=0
 If x#=>wBlockX1#(1)-offset# And x#=<wBlockX2#(1)+offset# And z#=>wBlockZ1#(1)-offset# And z#=<wBlockZ2#(1)+offset#
  value=1
 EndIf
 Return value
End Function

;CONFINE CHARACTER TO RING
Function ConfineToRing(cyc)
 If pX#(cyc)<wBlockX2#(2) Then pX#(cyc)=wBlockX2#(2)
 If pX#(cyc)>wBlockX1#(3) Then pX#(cyc)=wBlockX1#(3)
 If pZ#(cyc)<wBlockZ2#(5) Then pZ#(cyc)=wBlockZ2#(5)
 If pZ#(cyc)>wBlockZ1#(4) Then pZ#(cyc)=wBlockZ1#(4)
 If pY#(cyc)<>wStage# Then pY#(cyc)=wStage#
End Function

;FORCE OUT OF RING
Function ForceOutRing(cyc,dir)
 While InConfines(pX#(cyc),pZ#(cyc),0)
  MoveEntity p(cyc),0,0,dir
  pX#(cyc)=EntityX(p(cyc)) : pZ#(cyc)=EntityZ(p(cyc))
  pOldX#(cyc)=pX#(cyc) : pOldZ#(cyc)=pZ#(cyc)
  If KeyDown(207) Then Exit
 Wend
End Function

;CHECK DIRECTIONS EMPLOYED
Function DirPressed(cyc)
 If cLeft(cyc)=1 Or cRight(cyc)=1 Or cUp(cyc)=1 Or cDown(cyc)=1 Then value=1 Else value=0
 Return value
End Function

;CHECK ACTIONS ARE EMPLOYED
Function ActionPressed(cyc)
 If cAttack(cyc)=1 Or cGrab(cyc)=1 Or cRun(cyc)=1 Or cPick(cyc)=1 Then value=1 Else value=0
 Return value
End Function

;NEAR GROUNDED OPPONENT?
Function NearGrounded(cyc,range)
 grounder=0
 For v=1 To no_plays
   If StompViable(v)=1 And InVicinity(cyc,v,range*3)=1
    If InRange(cyc,v,3,range)=1 Then grounder=v
   EndIf
 Next
 Return grounder
End Function

;PLAYER ISOLATED FROM THREAT?
Function Isolated(cyc,range)
 alone=1
 For v=1 To no_plays
  If cyc<>v And InVicinity(cyc,v,range)=1 Then alone=0
 Next
 Return alone
End Function

;CHECK NO BLOCKS IN VICINITY
Function PassageClear(cyc,angle#,range)
 value=1
 PositionEntity dummy,pX#(cyc),pY#(cyc),pZ#(cyc)
 RotateEntity dummy,0,angle#,0
 MoveEntity dummy,0,0,range
 x#=EntityX(dummy) : z#=EntityZ(dummy)
 For v=1 To no_blocks
  If x#>wBlockX1#(v)+1 And x#<wBlockX2#(v)-1 And z#>wBlockZ1#(v)+1 And z#<wBlockZ2#(v)-1
   value=0
   ;If v=1 And pGround#(cyc)=wStage# Then value=1
   If v=1 And InConfines(pX#(cyc),pZ#(cyc),0)=1 Then value=1 ;excused ring if inside
  EndIf
 Next
 ;confine to ring if caged
 If arenaCage>0 And InConfines(pX#(cyc),pZ#(cyc),0)=1 And InConfines(x#,z#,-20)=0 Then value=0
 Return value
End Function

;CHECK RING IS CLEAR TO CLIMB IN
Function RingClear(cyc,angle#)
 value=1
 PositionEntity dummy,pX#(cyc),pY#(cyc),pZ#(cyc)
 RotateEntity dummy,0,angle#,0
 MoveEntity dummy,0,0,28
 x#=EntityX(dummy) : z#=EntityZ(dummy)
 ;items
 For v=1 To no_items
  If x#<iX#(v)+10 And x#>iX#(v)-10 And z#<iZ#(v)+10 And z#>iZ#(v)-10 And iY#(v)=wStage# And iState(v)=0
   value=0
  EndIf
 Next
 ;wrestlers
 For v=1 To no_plays
  If x#<pX#(v)+6 And x#>pX#(v)-6 And z#<pZ#(v)+6 And z#>pZ#(v)-6 And pY#(v)=wStage#
   value=0
  EndIf
 Next
 If matchState<3 Then value=1
 Return value
End Function

;CHECK UNDER RING?
Function UnderRing(cyc)
 value=0 
 If InConfines(pX#(cyc),pZ#(cyc),0)=1 And pY#(cyc)=wGround# Then value=1
 Return value
End Function

;SITUATED OVER BUCKLES?
Function OverBuckles(cyc)
 value=0
 If pX#(cyc)<wBlockX1#(1)+30 And pZ#(cyc)>wBlockZ2#(1)-30 Then value=1 ;top right
 If pX#(cyc)<wBlockX1#(1)+30 And pZ#(cyc)<wBlockZ1#(1)+30 Then value=1 ;lower right
 If pX#(cyc)>wBlockX2#(1)-30 And pZ#(cyc)>wBlockZ2#(1)-30 Then value=1 ;top left
 If pX#(cyc)>wBlockX2#(1)-30 And pZ#(cyc)<wBlockZ1#(1)+30 Then value=1 ;lower left
 Return value 
End Function

;BUCKLE OCCUPIED
Function BuckleBusy(cyc,buck)
 value=0 
 For guy=1 To no_plays
  If cyc<>guy And (pY#(guy)=wStage#+20 Or pAnim(guy)=65)
   If buck=1 And pX#(guy)<wBlockX1#(1)+30 And pZ#(guy)>wBlockZ2#(1)-30 Then value=1 ;top right
   If buck=2 And pX#(guy)>wBlockX2#(1)-30 And pZ#(guy)>wBlockZ2#(1)-30 Then value=1 ;top left
   If buck=3 And pX#(guy)<wBlockX1#(1)+30 And pZ#(guy)<wBlockZ1#(1)+30 Then value=1 ;lower right
   If buck=4 And pX#(guy)>wBlockX2#(1)-30 And pZ#(guy)<wBlockZ1#(1)+30 Then value=1 ;lower left
  EndIf
 Next
 Return value 
End Function

;LAUNCH FLYING ATTACK
Function LaunchAttack(cyc)
 pFlyer#(cyc)=(pPerchY#(cyc)/24)+(Float(pAgl(cyc))/160) : pAnimTim(cyc)=-1 : pPerch(cyc)=0
 If (StompViable(pFoc(cyc))=1 And pFoc(cyc)>0) Or cGrab(cyc)=1 Then pAnim(cyc)=17 Else pAnim(cyc)=15
End Function

;IS FLIGHT LANDING BLOCKED?
Function FlightBlocked(cyc)
 value=0
 For v=1 To no_blocks
  If pX#(cyc)<wBlockX2#(v) And pX#(cyc)>wBlockX1#(v) And pZ#(cyc)<wBlockZ2#(v) And pZ#(cyc)>wBlockZ1#(v) And pY#(cyc)>wBlockY1#(v) And pY#(cyc)<wBlockY2#(v) And wBlockCam(v)=1
   value=1
  EndIf
 Next
 Return value
End Function

;FIND MOST SUITABLE PIN
Function FindPin(cyc,v)
 value=1
 If PinScan(cyc,v,0,-15,6) Then value=0 ;check head pin
 If PinScan(cyc,v,-7,-2,8) ;check left side pin 
  randy=Rnd(0,2)
  If randy=0 Then value=1 Else value=2 
 EndIf
 If PinScan(cyc,v,7,-2,8) ;check right side pin
  randy=Rnd(0,2)
  If randy=0 Then value=3 Else value=4 
 EndIf
 Return value
End Function

;BEST PIN SCANNING
Function PinScan(cyc,v,posX#,posZ#,range)
 value=0
 ;check in correct area
 PlaceDummy(v,pYA#(v))
 MoveEntity dummy,posX#,0,posZ#
 checkX#=EntityX(dummy) : checkZ#=EntityZ(dummy)
 If pX#(cyc)>checkX#-range And pX#(cyc)<checkX#+range And pZ#(cyc)>checkZ#-range And pZ#(cyc)<checkZ#+range
  value=1
 EndIf
 ;check no obstacles
 conflict=0
 For b=1 To no_blocks
  If checkX#<wBlockX2#(b) And checkX#>wBlockX1#(b) And checkZ#<wBlockZ2#(b) And checkZ#>wBlockZ1#(b) And pY#(cyc)>wBlockY1#(b) And pY#(cyc)<wBlockY2#(b)
   conflict=1
  EndIf
 Next
 For b=1 To no_items
  If checkX#<iX#(b)+30 And checkX#>iX#(b)-30 And checkZ#<iZ#(b)+30 And checkZ#>iZ#(b)-30 And pY#(cyc)>iY#(b)-5 And pY#(cyc)<iY#(b)+10 And iState(b)=0
   If ItemCollide(cyc,b,checkX#,checkZ#,0.5)=1 Then conflict=1
  EndIf
 Next
 If conflict=1 Then value=0
 Return value
End Function

;PIN CRUISING
Function ApplyPin(cyc,v,posX#,posZ#,pointZ#)
 PlaceDummy(v,pYA#(v)) : MoveEntity dummy,posX#,0,posZ#
 CruiseToPosition(cyc,EntityX(dummy),EntityZ(dummy),0.5)
 PlaceDummy(v,pYA#(v)) : MoveEntity dummy,0,0,pointZ#
 PointEntity p(cyc),dummy : pYA#(cyc)=CleanAngle#(EntityYaw(p(cyc))) 
End Function

;FALLS COUNT
Function FallsCount(cyc)
 value=0
 If matchRules=0 Then value=1
 If matchRules>0 And InConfines(pX#(cyc),pZ#(cyc),0) Then value=1
 Return value
End Function

;LOCKED OUT OF PLAY?
Function LockedOut(cyc)
 value=0
 If matchState=3
  If pEliminated(cyc)=1 Then value=1 ;eliminated wrestlers
  If pJob(cyc)=3 Then value=1 ;managers
  If pChaosTim(cyc)>0 And arenaCage=0 Then value=0
 EndIf
 Return value
End Function

;IS AN ATTACK THE RIGHT MOVE?
Function AttackSensible(cyc,v)
 value=1
 ;don't attack allies!
 If pTeam(cyc)=pTeam(v) Then value=0
 ;don't interfere with ref that's counting an enemy
 If matchType=5 And pJob(v)=1 And pRefVictim(v)>0 And pTeam(pRefVictim(v))<>pTeam(cyc) Then value=0
 ;don't interfere with enemy that's being checked
 For count=1 To no_plays
  If pJob(count)=1 And pRefVictim(count)=v And pHealth(v)=<10 Then value=0
 Next
 ;don't interfere with wrestler that's pinning a mutual enemy
 If matchType=5 And pJob(v)=0 And pPinning(v)>0 And pTeam(pPinning(v))<>pTeam(cyc) Then value=0
 ;don't interfere with wrestler that's stretching a mutual enemy
 If matchType=5 And pJob(v)=0 And pGrappling(v)>0 And pStretched(pGrappling(v))>0 And pTeam(pGrappling(v))<>pTeam(cyc) Then value=0
 ;don't interfere with wrestler that's being pinned by a friend
 If pPinner(v)>0 And pTeam(pPinner(v))=pTeam(cyc) Then value=0
 ;don't interfere with wrestler that's being attacked by a friend
 If pGrappler(v)>0 And pTeam(pGrappler(v))=pTeam(cyc) Then value=0 
 Return value
End Function

;ELIIMNATION CONDITIONS WORTH CHECKING
Function WorthaLook(cyc)
 value=0 : t=pTouched(cyc)
 If matchState=3 And pJob(cyc)=0 And pEliminated(cyc)=0 And LegalMan(cyc)
  ;pin
  If matchPins=1 And FallsCount(cyc) And pExamined(cyc)<2 And pAnim(cyc)=40 And pPinner(cyc)>0 And pAnimTim(pPinner(cyc))>20 And pEliminated(pPinner(cyc))=0 And pJob(pPinner(cyc))=0 And LegalMan(pPinner(cyc)) Then value=2
  ;submission
  If matchSubs=1 And FallsCount(cyc) And pStretched(cyc)>0 And pExamined(cyc)=0 And t>0 And pEliminated(t)=0 And pJob(t)=0 And LegalMan(t) Then value=1
  ;KO
  If matchKOs=1 And StompViable(cyc)=1 And pExamined(cyc)=0 And pHealth(cyc)=<50 And pDT(cyc)>25 And t>0 And pEliminated(t)=0 And pJob(t)=0 And LegalMan(t) Then value=1
  ;injury
  If matchInjs=1 And StompViable(cyc)=1 And pExamined(cyc)=0 And pInjured(cyc)>0 Then value=1
  ;first blood
  If matchBlood=1 And StompViable(cyc)=1 And pExamined(cyc)=0 And pBloody(cyc)>0 Then value=1
 EndIf
 Return value
End Function

;ELIIMNATION CONDITIONS MET
Function Eliminatable(cyc)
 value=0 : t=pTouched(cyc)
 If matchState=3 And pJob(cyc)=0 And pEliminated(cyc)=0
  ;pinned for 3?
  If matchPins=1 And FallsCount(cyc) And pCount(cyc)=>3 And pPinner(cyc)>0 And pAnim(cyc)=40 And pEliminated(pPinner(cyc))=0 And pJob(pPinner(cyc))=0 And LegalMan(pPinner(cyc)) Then value=2 : matchWinStyle=1
  ;submission tap out?
  If matchSubs=1 And FallsCount(cyc) And pStretched(cyc)=2 And t>0 And pEliminated(t)=0 And pJob(t)=0 And LegalMan(t) Then value=1 : matchWinStyle=2
  ;KO found?
  If matchKOs=1 And StompViable(cyc)=1 And pHealth(cyc)=<0 And pDT(cyc)>25 And t>0 And pEliminated(t)=0 And pJob(t)=0 And LegalMan(t) Then value=1 : matchWinStyle=3
  ;injury found?
  If matchInjs=1 And pInjured(cyc)>0 Then value=1 : matchWinStyle=4
  ;full face of blood found?
  If matchBlood=1 And pBloody(cyc)=>3 Then value=1 : matchWinStyle=5
 EndIf
 Return value
End Function

;LEGAL MAN ISSUES MET?
Function LegalMan(cyc)
 value=0
 If tmLegal(pTeam(cyc))=cyc Or matchTeams<2 Then value=1
 If pJob(cyc)<>0 Then value=0
 Return value
End Function

;ASSIGN NEW LEGAL
Function GetNewLegal(cyc)
 If matchState=3 And matchTeams=2
  v=cyc
  Repeat
   v=v+1 : satisfied=1
   If v>no_wrestlers Then v=1
   If pTeam(v)<>pTeam(cyc) Or pEliminated(v)=1 Then satisfied=0
   If KeyDown(207) Then Exit
  Until satisfied=1 Or v=cyc
  tmLegal(pTeam(cyc))=v
  If cyc<>v Then SwapControls(cyc,v,0) : camTemper=50 : camTempFoc=cyc : camOldFoc=camFoc
 EndIf
 ;eliminated effects
 pOutTim(cyc)=1000
End Function

;SWAP CONTROLS
Function SwapControls(cyc,v,style) ;0=tag, 1=forced
 temp=pControl(v)
 If (optTagControl=1 Or style=1) And pControl(v)=0
  If matchPlayer=0 And style=1 Then pControl(cyc)=3 : matchPlayer=cyc
  pControl(v)=pControl(cyc) : pControl(cyc)=temp
  If matchPlayer=cyc Then matchPlayer=v
 EndIf
 If camFoc=cyc Then camFoc=v
End Function

;FIND & IMPLEMENT A *DQ*
Function DQ(cyc,v)
 potentV=0
 If (pJob(v)=0 And pEliminated(v)=0 And LegalMan(v)) Or pJob(v)=1 Then potentV=1
 If matchRules=2 And matchState=3 And pJob(cyc)=0 And pEliminated(cyc)=0 And LegalMan(cyc) And InConfines(pX#(cyc),pZ#(cyc),0) And potentV=1 And (matchSecs>3 Or matchMins>1)
  ;witnessed?
  witness=FindPolice()
  If witness>0 And no_refs>0 And pReady(witness)=0 And pAnim(witness)<>20 And pAnim(witness)<>21 And pAnim(witness)<>24 Then witness=0
  ;blind eye for friends
  If no_refs>0 And (pChar(cyc)=charFriend(pChar(witness)) Or pChar(v)=charEnemy(pChar(witness)))
   witness=0 
  EndIf
  ;make sure punished
  If pJob(v)=1 And matchType=>1 And matchType=<4
   its=0
   Repeat
    satisfied=1 : its=its+1
    v=Rnd(1,no_wrestlers)
    If pJob(v)<>0 Or pEliminated(v)=1 Then satisfied=0
    If its>1000 Then satisfied=1
    If KeyDown(207) Then Exit
   Until satisfied=1
  EndIf
  ;call it
  If witness>0 Then PlaySound sDQ : matchWinStyle=0 : entScore=entScore+5
  If witness>0 And no_refs>0 
   pAnim(witness)=81 : pAnimTim(witness)=0
   pRefVerdict(witness)=cyc : pTouched(cyc)=v
   PointEntity p(witness),p(cyc)
   pYA#(witness)=EntityYaw(p(witness))
  EndIf
  If witness>0 And no_refs=0
   Pop(0,3,1) : Pop(0,9,1) : vTCrowd#=vCrowdMax#
   ProduceSound(sBell,11000,1)
   If matchType=>1 And matchType=<3 ;increment falls
    pFalls(v)=pFalls(v)+1
    tmFalls(pTeam(v))=tmFalls(pTeam(v))+1
    Marque(v,1,1)
   EndIf
   If matchType=4 Then matchWinner=v : Marque(v,2,1) ;become 24/7 leader
   If matchType=5 Then pEliminated(cyc)=1 : GetNewLegal(cyc) : Marque(cyc,3,0) ;eliminated
   If matchTeams=2 Then CauseChaos(100)
   DeclareLoser(cyc)
  EndIf 
  If witness=0 Then Pop(0,3,0) : Pop(0,9,0) : entScore=entScore+5
 EndIf
End Function

;FIND AN IN-RING REF
Function FindPolice()
 value=0
 For count=1 To no_plays
  If pJob(count)=1 And InConfines(pX#(count),pZ#(count),0) And StompViable(count)=0 Then value=count
 Next
 If no_refs=0 Then value=1
 Return value
End Function

;CAUSE CHAOS
Function CauseChaos(chaos)
 For count=1 To no_plays
  pChaosTim(count)=chaos
 Next
End Function

;////////////////////////// BLADING & SCARRING ///////////////////////
;BLADE
Function Blade(cyc,degree)    
 randy=Rnd(0,degree)
 If randy=0
  ;pHeat(cyc)=pHeat(cyc)+Rnd(1,5)
  pBloody(cyc)=pBloody(cyc)+1 : Pop(cyc,Rnd(2,9),0)
  If optBlood=0 Then pBloody(cyc)=1
  If pBloody(cyc)=>2 Then PlaySound sBleed : pDazeTim(cyc)=pDazeTim(cyc)+Rnd(100,250)
  If pBloody(cyc)>4 Then pBloody(cyc)=4
  randy=Rnd(0,5) ;lose accessories!
  If randy=0 And charHat(pChar(cyc),pCostume(cyc))=1 Then HideEntity FindChild(p(cyc),"Hat")
  If randy=0 And (charHat(pChar(cyc),pCostume(cyc))=2 Or charHat(pChar(cyc),pCostume(cyc))=3) Then HideEntity FindChild(p(cyc),"CapA")
  If randy=0 And (charHat(pChar(cyc),pCostume(cyc))=4 Or charHat(pChar(cyc),pCostume(cyc))=5) Then HideEntity FindChild(p(cyc),"CapB")
  If randy=0 And charHat(pChar(cyc),pCostume(cyc))=6 Then HideEntity FindChild(p(cyc),"Horns")
  If randy=1 And charSpecs(pChar(cyc),pCostume(cyc))>0 Then HideEntity FindChild(p(cyc),"Specs")
  If randy=2 And charSpecs(pChar(cyc),pCostume(cyc))>0 Then HideEntity FindChild(p(cyc),"LensA")
  If randy=3 And charSpecs(pChar(cyc),pCostume(cyc))>0 Then HideEntity FindChild(p(cyc),"LensB")
  If pBloody(cyc)>0 Then EntityTexture pLimb(cyc,1),tBlood(pBloody(cyc)),0,2
  entHardcore=entHardcore+2 : entScore=entScore+5
 EndIf
End Function

;SCAR
Function Scar(cyc,degree) 
 If degree<1 Then degree=1
 For count=1 To degree
   limber=Rnd(-1,18)
   If limber=>2
    doit=1
    If pScarred(cyc,limber)=>1 And degree=<2 Then doit=0
    If optBlood=0 And pScarred(cyc,limber)=>1 Then doit=0
    If doit=1 Then pScarred(cyc,limber)=pScarred(cyc,limber)+1
    If pScarred(cyc,limber)=>3 And pScarred(cyc,limber)=<4 And pBurning(cyc)=0 Then PlaySound sBleed
    If pScarred(cyc,limber)>4 Then pScarred(cyc,limber)=4
    If limber<>2 Then EntityTexture pLimb(cyc,limber),tScar(pScarred(cyc,limber)),0,2
    If limber=2 And charHair(pChar(cyc),pCostume(cyc))>0 ;apply to all hairstyles
     For count=1 To no_hairLimbs
      EntityTexture FindChild(p(cyc),textHairLimb$(count)),tScar(pScarred(cyc,limber)),0,2
     Next
    EndIf
   EndIf
 Next
 ;lose limbs!!!
 If degree>2 And optLimbs>0
  If optLimbs=2 Then randy=Rnd(0,10) Else randy=Rnd(0,50)
  If randy=0 And pScarred(cyc,4)=4 And pScarred(cyc,6)=4 And pLimbIntact(cyc,6)=1 And pLimbIntact(cyc,8)=0 Then LoseLimb(cyc,6,4) ;right bicep
  If randy=1 And pScarred(cyc,5)=4 And pScarred(cyc,7)=4 And pLimbIntact(cyc,7)=1 And pLimbIntact(cyc,9)=0 Then LoseLimb(cyc,7,5) ;left bicep
  If randy=0 And pScarred(cyc,6)=4 And pScarred(cyc,8)=4 And pLimbIntact(cyc,8)=1 And pLimbIntact(cyc,10)=0 Then LoseLimb(cyc,8,6) ;right arm
  If randy=1 And pScarred(cyc,7)=4 And pScarred(cyc,9)=4 And pLimbIntact(cyc,9)=1 And pLimbIntact(cyc,11)=0 Then LoseLimb(cyc,9,7) ;left arm
  If randy=0 And pScarred(cyc,8)=4 And pScarred(cyc,10)=4 And pLimbIntact(cyc,10)=1 Then LoseLimb(cyc,10,8) ;right hand
  If randy=1 And pScarred(cyc,9)=4 And pScarred(cyc,11)=4 And pLimbIntact(cyc,11)=1 Then LoseLimb(cyc,11,9) ;left hand
  If randy=2 And pScarred(cyc,12)=4 And pScarred(cyc,13)=4 And pLimbIntact(cyc,13)=1 And pLimbIntact(cyc,15)=0 Then LoseLimb(cyc,13,12) ;right thigh
  If randy=3 And pScarred(cyc,12)=4 And pScarred(cyc,14)=4 And pLimbIntact(cyc,14)=1 And pLimbIntact(cyc,16)=0 Then LoseLimb(cyc,14,12) ;left thigh
  If randy=2 And pScarred(cyc,13)=4 And pScarred(cyc,15)=4 And pLimbIntact(cyc,15)=1 And pLimbIntact(cyc,17)=0 Then LoseLimb(cyc,15,13) ;right leg
  If randy=3 And pScarred(cyc,14)=4 And pScarred(cyc,16)=4 And pLimbIntact(cyc,16)=1 And pLimbIntact(cyc,18)=0 Then LoseLimb(cyc,16,14) ;left leg
  If randy=2 And pScarred(cyc,15)=4 And pScarred(cyc,17)=4 And pLimbIntact(cyc,17)=1 Then LoseLimb(cyc,17,15) ;right foot
  If randy=3 And pScarred(cyc,16)=4 And pScarred(cyc,18)=4 And pLimbIntact(cyc,18)=1 Then LoseLimb(cyc,18,16) ;left foot
  If randy=4 And pScarred(cyc,2)=4 And pBloody(cyc)=>2 And pLimbIntact(cyc,1)=1 And pLimbIntact(cyc,2)=1 And charHairStyle(pChar(cyc),pCostume(cyc))>0 Then LoseLimb(cyc,2,1) ;hair!!!
  If randy=5 And optLimbs=2 And pScarred(cyc,3)=4 And pScarred(cyc,4)=4 And pScarred(cyc,5)=4 And pBloody(cyc)=>3 And pLimbIntact(cyc,1)=1 Then LoseLimb(cyc,1,3) ;head!!!
 EndIf
End Function

;LOSE LIMB!
Function LoseLimb(cyc,limb,source)
 PlaySound sBleed : PlaySound sHit(4)
 ProduceSound(sPain(5),44000,1) : Pop(cyc,9,1)
 Spurt(pX#(cyc),pY#(cyc)+5,pZ#(cyc),2) 
 Spurt(pX#(cyc),pY#(cyc)+5,pZ#(cyc),1)
 Spurt(pX#(cyc),pY#(cyc)+5,pZ#(cyc),2)
 Gore(pX#(cyc),pY#(cyc),pZ#(cyc),Rnd(7,12),1)
 If pInjured(cyc)=0 And optLimbs=2 Then pInjured(cyc)=1
 If pInjured(cyc)=<1 And optLimbs=1 Then pInjured(cyc)=Rnd(1,2)
 HideEntity pLimb(cyc,limb) : pLimbIntact(cyc,limb)=0 
 If source=1 Then EntityTexture pLimb(cyc,source),tScar(4),0,6 Else EntityTexture pLimb(cyc,source),tScar(5),0,4
 If (limb=1 Or limb=2) And charHairStyle(pChar(cyc),pCostume(cyc))>0
  For count=1 To no_hairLimbs
   EntityAlpha FindChild(p(cyc),textHairLimb$(count)),0
  Next
 EndIf
 entHardcore=entHardcore+20 :  : entScore=entScore+25
End Function

;CHECK IF BLOODSOAKED!
Function BloodSoaked(cyc)
 value=0 : wounds=0
 For limber=0 To 18
   If pScarred(cyc,limber)=>2 Then wounds=wounds+1
 Next
 If wounds=>3 Then value=1
 Return value
End Function

;INJURE
Function Injure(cyc,degree)    
 randy=Rnd(0,(pTough(cyc)+5)*2)
 If randy=<0 And pInjured(cyc)=<1
  Pop(cyc,9,1) : ProduceSound(sPain(5),44000,1)
  pHealth(cyc)=pHealth(cyc)/2 : entHardcore=entHardcore+5
  If pInjured(cyc)=1 Then pInjured(cyc)=2
  If pInjured(cyc)=0 Then pInjured(cyc)=Rnd(-2,2)
  If pInjured(cyc)<1 Then pInjured(cyc)=1 
  entScore=entScore+10
 EndIf
End Function

;BLOOD SPURT
Function Spurt(x#,y#,z#,style)
 If optFX=>1
  ;ProduceSound(sBleed,22000,0.4)
  If style=-1 Then spurter=1 : style=0 Else spurter=10
  If style=1 And optBlood=0 Then style=Rnd(3,4)
  r=Rnd(0,255) : g=Rnd(0,255) : b=Rnd(0,255)
  For count=1 To spurter
   parter=parter+1
   If parter>no_parts Then parter=1
   partX#(parter)=Rnd(x#-3,x#+3)
   partY#(parter)=Rnd(y#-3,y#+3)
   partZ#(parter)=Rnd(z#-3,z#+3)
   partTim(parter)=0 : partAlpha#(parter)=Rnd(0.4,0.9)
   If style=0 Then r=Rnd(180,255) : EntityColor part(parter),r,r,r
   If style=1 Then EntityColor part(parter),Rnd(180,230),0,0
   If style=2 Then EntityColor part(parter),255,Rnd(50,180),0
   If style=3 Then EntityColor part(parter),r,g,b
   If style=4 Then EntityColor part(parter),Rnd(0,255),Rnd(0,255),Rnd(0,255)
   partType(cyc)=style
   size#=Rnd(0.5,3)
   ScaleSprite part(parter),size#,size#+Rnd(-0.3,0.3)
   ShowEntity part(parter)
  Next
 EndIf
End Function

;PRODUCE POOL
Function Gore(x#,y#,z#,size#,style)
 If optFX=2 And optBlood=1
   pooler=pooler+1
   If pooler>no_pools Then pooler=1
   poolX#(pooler)=x# : poolY#(pooler)=y# : poolZ#(pooler)=z#
   If InConfines(x#,z#,-5) Then poolY#(pooler)=wStage#+0.55 Else poolY#(pooler)=wGround#+0.1
   If style=1 Then poolAlpha#(pooler)=Rnd(0.7,0.9) Else poolAlpha#(pooler)=0.7
   If style=1 Then EntityColor pool(pooler),Rnd(175,240),0,0 ;blood
   If style=2 Then EntityColor pool(pooler),255,255,255 ;foam
   If style=3 Then EntityColor pool(pooler),150,50,0 ;beer
   If style=4 Then EntityColor pool(pooler),100,200,255 ;water
   poolA#(pooler)=Rnd(0,360) : poolSz#(pooler)=size#
   ScaleSprite pool(pooler),poolSz#(pooler),poolSz#(pooler)
   ShowEntity pool(pooler)
 EndIf
End Function