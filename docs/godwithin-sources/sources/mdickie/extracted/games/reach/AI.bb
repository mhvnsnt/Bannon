;//////////////////////////////////////////////////////////////////////////////
;----------------------- REACH: ARTIFICIAL INTELLIGENCE -----------------------
;//////////////////////////////////////////////////////////////////////////////

;----------------------------------------------------------------
;///////////////////// GET INPUT ////////////////////////////////
;----------------------------------------------------------------
Function GetInput(cyc)
 ;reset commands
 cUp(cyc)=0 : cDown(cyc)=0 : cLeft(cyc)=0 : cRight(cyc)=0
 cUpperLeft(cyc)=0 : cUpperRight(cyc)=0
 cLowerLeft(cyc)=0 : cLowerRight(cyc)=0
 cSwitch(cyc)=0 : cTaunt(cyc)=0
 If pOutTim(cyc)>0
  ;get keyboard input
  If pControl(cyc)=1 Or pControl(cyc)=3
   If KeyDown(200) Then cUp(cyc)=1
   If KeyDown(208) Then cDown(cyc)=1
   If KeyDown(203) Then cLeft(cyc)=1
   If KeyDown(205) Then cRight(cyc)=1
   If KeyDown(keyUpperLeft) Then cUpperLeft(cyc)=1
   If KeyDown(keyUpperRight) Then cUpperRight(cyc)=1
   If KeyDown(keyLowerLeft) Then cLowerLeft(cyc)=1
   If KeyDown(keyLowerRight) Then cLowerRight(cyc)=1
   If KeyDown(keySwitch) Then cSwitch(cyc)=1
   If KeyDown(keyTaunt) Then cTaunt(cyc)=1
  EndIf
  ;get gamepad input
  If pControl(cyc)=2 Or pControl(cyc)=3
   If JoyYDir()=-1 Then cUp(cyc)=1
   If JoyYDir()=1 Then cDown(cyc)=1
   If JoyXDir()=-1 Then cLeft(cyc)=1
   If JoyXDir()=1 Then cRight(cyc)=1
   If JoyDown(buttUpperLeft) Then cUpperLeft(cyc)=1
   If JoyDown(buttUpperRight) Then cUpperRight(cyc)=1
   If JoyDown(buttLowerLeft) Then cLowerLeft(cyc)=1
   If JoyDown(buttLowerRight) Then cLowerRight(cyc)=1
   If JoyDown(buttSwitch) Then cSwitch(cyc)=1
   If JoyDown(buttTaunt) Then cTaunt(cyc)=1
  EndIf
  ;get CPU input
  If pControl(cyc)=0
   AI(cyc)
  EndIf
 EndIf
End Function

;----------------------------------------------------------------
;/////////////// ARTIFICIAL INTELLIGENCE ////////////////////////
;----------------------------------------------------------------
Function AI(cyc)
 ;GET AGENDA
 ;change focus
 If SwitchViable(cyc)
  If matchState<>1 Or InsideRing(pX#(cyc),pZ#(cyc),40)
   randy=Rnd(0,500)
   If randy=0
    If pRole(cyc)=0 Then pFoc(cyc)=pRival(cyc)
    If pRole(cyc)>0 Or matchState<>2
     Repeat
      pFoc(cyc)=Rnd(0,no_plays)
     Until (pFoc(cyc)<>cyc And pOutTim(pFoc(cyc))>0 And InProximity(cyc,pFoc(cyc),200)) Or pFoc(cyc)=0
    EndIf
   EndIf
   If randy=1
    If pRole(cyc)=1 And matchState=2 Then pFoc(cyc)=Rnd(1,2)
    If pRole(cyc)=2 Then pFoc(cyc)=pClient(cyc)
   EndIf
  EndIf
  If matchState=1 And matchEnter>0 And cyc<>matchEnter Then pFoc(cyc)=matchEnter
  If matchState=3 And pRole(cyc)=2 Then pFoc(cyc)=pClient(cyc)
 EndIf
 ;new agenda
 pRelocate(cyc)=pRelocate(cyc)-1
 If pRelocate(cyc)<0 Then pRelocate(cyc)=0
 If pRelocate(cyc)=0
  randy=Rnd(0,500)
  If pRole(cyc)=0 And matchState=2 And Grounded(pRival(cyc)) Then randy=Rnd(0,1000)
  If matchState<>2 Then randy=Rnd(0,1000)
  If randy=0 Then pAgenda(cyc)=0
  If randy=1 And pFoc(cyc)>0 Then pAgenda(cyc)=1
  If randy=<1 And pAgenda(cyc)=1 Then pSubX#(cyc)=9999 : pSubZ#(cyc)=9999
  If randy=2 And matchState=1 And pRole(cyc)=0 And cyc<>matchEnter Then pAgenda(cyc)=2
  If pFoc(cyc)>0 And InsideRing(pX#(pFoc(cyc)),pZ#(pFoc(cyc)),-15) And Grounded(pFoc(cyc))=0
   If pHP(cyc)>pHP(pFoc(cyc))/2 Then pAgenda(cyc)=1
   If pDizzyTim(cyc)=0 And pDizzyTim(pFoc(cyc))>0 Then pAgenda(cyc)=1
   If FindInjury(cyc)=0 And FindInjury(pFoc(cyc))>0 Then pAgenda(cyc)=1
   If pSpecial(cyc)>0 And pSpecial(pFoc(cyc))=0 Then pAgenda(cyc)=1
   If pRole(cyc)=0 And pRole(pFoc(cyc))=0 And pThrown(cyc)<pLanded(pFoc(cyc)) Then pAgenda(cyc)=1
  EndIf
  If pAgenda(cyc)=1 And pRole(cyc)=0 And pRole(pFoc(cyc))=0 And matchState=2
   If (pSpecial(pFoc(cyc))>0 Or pHP(pFoc(cyc))>pHP(cyc)*2) And pSpecial(cyc)=0 Then pAgenda(cyc)=0
   If Grounded(pFoc(cyc)) Then pAgenda(cyc)=0
   randy=Rnd(0,500)
   If randy=<1 And matchCountOuts>0 And InsideRing(pX#(pFoc(cyc)),pZ#(pFoc(cyc)),-15)=0 Then pAgenda(cyc)=0
  EndIf
  If RushViable(cyc) Then pAgenda(cyc)=0
  If matchState=2 And pRole(cyc)=2 Then pAgenda(cyc)=0
  If matchState=3 And pRole(cyc)=0 Then pAgenda(cyc)=2
  If matchState=3 And pRole(cyc)=2 Then pAgenda(cyc)=1
  If matchState=4 And matchTim>500 And pRole(cyc)=0 Then pAgenda(cyc)=0
  If matchState=4 And pRole(cyc)=2 And pFoc(cyc)=pClient(cyc) Then pAgenda(cyc)=1
  If matchState=5 Then pAgenda(cyc)=0
  If pDizzyTim(cyc)>0 Then pAgenda(cyc)=0
 EndIf 
 If matchState=<1 And matchLocation=0 Then pAgenda(cyc)=0
 If matchState=1 And pRole(cyc)=2 And pTeam(cyc)=pTeam(matchEnter) Then pAgenda(cyc)=1 
 ;refereeing
 If pRole(cyc)=1
  If matchState=2
   For v=1 To 2
    If InProximity(cyc,v,30) And GetPunch(v)>0 And pTX#(cyc)>pX#(v)-30 And pTX#(cyc)<pX#(v)+30 And pTZ#(cyc)>pZ#(v)-30 And pTZ#(cyc)<pZ#(v)+30 
     pNowhere(cyc)=99
    EndIf
   Next
  EndIf
  duty=RefDuty(cyc)
  randy=Rnd(0,200)
  If InProximity(cyc,pRefVictim(cyc),50) Then randy=0
  If (randy=0 And duty=4) Or duty<>4
   If duty>0 And pRelocate(cyc)=0 And SwitchViable(cyc) Then pAgenda(cyc)=1 : pFoc(cyc)=pRefVictim(cyc)
  EndIf
 EndIf
 ;relocate if smothering stool
 If pRole(cyc)>0 And InsideRing(pX#(cyc),pZ#(cyc),-15)
  If ReachedCord(pX#(cyc),pZ#(cyc),-64,64,15) Or ReachedCord(pX#(cyc),pZ#(cyc),64,-64,15) Then pNowhere(cyc)=99
 EndIf
 ;relocate if interrupting count
 If pRole(cyc)=0 And matchState=2 And InProximity(cyc,pRival(cyc),50)
  If pRecovered(pRival(cyc))=0 Then pNowhere(cyc)=99 
  If RushViable(pRival(cyc)) And pCount(cyc)<pCount(pRival(cyc)) Then pNowhere(cyc)=99 
 EndIf
 ;rethink if getting nowhere
 pNowhere(cyc)=pNowhere(cyc)-1
 If pNowhere(cyc)<0 Then pNowhere(cyc)=0 
 If pNowhere(cyc)>50 And pRelocate(cyc)=0
  If pSubX#(cyc)=9999 And pSubZ#(cyc)=9999
   Repeat
    satisfied=1
    pSubX#(cyc)=pX#(cyc)+Rnd(-100,100)
    pSubZ#(cyc)=pZ#(cyc)+Rnd(-100,100)
    If pSubX#(cyc)>pX#(cyc)-30 And pSubX#(cyc)<pX#(cyc)+30 And pSubZ#(cyc)>pZ#(cyc)-30 And pSubZ#(cyc)<pZ#(cyc)+30 Then satisfied=0
    If InsideRing(pX#(cyc),pZ#(cyc),-15) And InsideRing(pSubX#(cyc),pSubZ#(cyc),-15)=0 Then satisfied=0
    If InsideRing(pX#(cyc),pZ#(cyc),-15)=0 And InsideRing(pSubX#(cyc),pSubZ#(cyc),-15) Then satisfied=0
    If BlockConflict(pSubX#(cyc),pY#(cyc),pSubZ#(cyc)) Then satisfied=0
   Until satisfied=1
  Else
   pSubX#(cyc)=9999 : pSubZ#(cyc)=9999
  EndIf
  pAgenda(cyc)=0
  pNowhere(cyc)=0
  pRelocate(cyc)=100
 EndIf 
 ;HONOUR AGENDA
 ;general exploration
 If pAgenda(cyc)=0
  randy=Rnd(0,250)
  If pRole(cyc)=0 And matchState=2 And Grounded(pRival(cyc)) Then randy=Rnd(0,500)
  If (pRole(cyc)>0 And matchState=2) Or matchState<>2 Then randy=Rnd(0,500)
  If randy=0 Or pAgenda(cyc)<>pOldAgenda(cyc)
   If matchCountOuts=0 And matchState=2
    sourceX#=pX#(cyc) : sourceZ#=pZ#(cyc)
    If pRole(cyc)=1 Then sourceX#=GetCentre#(pX#(1),pX#(2)) : sourceZ#=GetCentre#(pZ#(1),pZ#(2))
    If pRole(cyc)=2 Then sourceX#=pX#(pClient(cyc)) : sourceZ#=pZ#(pClient(cyc))
    Repeat
     pTX#(cyc)=sourceX#+Rnd(-100,100)
     pTZ#(cyc)=sourceZ#+Rnd(-100,100)
    Until BlockConflict(pTX#(cyc),pY#(cyc),pTZ#(cyc))=0
   Else
    pTX#(cyc)=Rnd(-60,60) : pTZ#(cyc)=Rnd(-60,60)
    If pRole(cyc)=2 And matchState=2
     Repeat
      If pTeam(cyc)=1 Then pTX#(cyc)=Rnd(-135,60) : pTZ#(cyc)=Rnd(-60,135)
      If pTeam(cyc)=2 Then pTX#(cyc)=Rnd(-60,135) : pTZ#(cyc)=Rnd(-135,60)
     Until InsideRing(pTX#(cyc),pTZ#(cyc),-15)=0
    EndIf
   EndIf
   If matchState=4
    If pTeam(cyc)=1 Then pTX#(cyc)=Rnd(-250,250) : pTZ#(cyc)=Rnd(610,890)
    If pTeam(cyc)=2 Then pTX#(cyc)=Rnd(-150,150) : pTZ#(cyc)=Rnd(-800,-610)
   EndIf
   pSubX#(cyc)=9999 : pSubZ#(cyc)=9999
  EndIf
  If matchState=1 And matchEnter=cyc And (pZ#(cyc)>140 Or pZ#(cyc)<-140)
   If pTX#(cyc)<-20 Then pTX#(cyc)=-20
   If pTX#(cyc)>20 Then pTX#(cyc)=20 
   If (pZ#(cyc)>300 Or pZ#(cyc)<-300) Then pTX#(cyc)=0
  EndIf
  If randy=1 And pDizzyTim(cyc)>0 Then pTX#(cyc)=pX#(cyc) : pTZ#(cyc)=pZ#(cyc)
  If RushViable(cyc)
   While InsideRing(pTX#(cyc),pTZ#(cyc),-15)=0
    pTX#(cyc)=Rnd(-60,60) : pTZ#(cyc)=Rnd(-60,60)
   Wend
  EndIf
  If matchState=2 And pRole(cyc)=0 And Grounded(pRival(cyc))
   While ReachedCord(pTX#(cyc),pTZ#(cyc),pX#(pRival(cyc)),pZ#(pRival(cyc)),50)
    pTX#(cyc)=Rnd(-60,60) : pTZ#(cyc)=Rnd(-60,60)
   Wend
  EndIf
  If matchState=2 And pRole(cyc)=2
   While InsideRing(pTX#(cyc),pTZ#(cyc),-15)
    pTX#(cyc)=Rnd(-135,135) : pTZ#(cyc)=Rnd(-135,135)
    randy=Rnd(0,1)
    If randy=0 And InsideRing(pTX#(cyc),pTZ#(cyc),0) Then pTX#(cyc)=0 : pTZ#(cyc)=0
   Wend
  EndIf
  pFollow(cyc)=5
 EndIf
 ;following
 v=pFoc(cyc)
 If pAgenda(cyc)=1 And v>0
  pTX#(cyc)=pX#(v) : pTZ#(cyc)=pZ#(v)
  pFollow(cyc)=15
  If pRole(cyc)=0
   If pHugTim(cyc)>0 And HugViable(v) And pRole(v)<>1 Then pFollow(cyc)=10
  EndIf
  If pRole(cyc)=1
   duty=RefDuty(cyc)
   pFollow(cyc)=50 
   If CountViable(v) Or matchState<>2 Or duty=3 Then pFollow(cyc)=30
   If CountViable(v) And pAnim(cyc)<20 Then pFollow(cyc)=20
   If duty=2
    pTX#(cyc)=GetCentre#(pX#(1),pX#(2))
    pTZ#(cyc)=GetCentre#(pZ#(1),pZ#(2))
    pFollow(cyc)=10
   EndIf
   If duty=4 Then pFollow(cyc)=10
   If InsideRing(pX#(v),pZ#(v),-15) And InsideRing(pX#(cyc),pZ#(cyc),0)=0 Then pFollow(cyc)=1
  EndIf
  If pRole(cyc)=2
   pFollow(cyc)=30
   If matchState=3 And InsideRing(pX#(v),pZ#(v),-15) And InsideRing(pX#(cyc),pZ#(cyc),0)=0 Then pFollow(cyc)=1
  EndIf
 EndIf
 ;return to stool
 If pAgenda(cyc)=2
  If pTeam(cyc)=1 Then pTX#(cyc)=-64 : pTZ#(cyc)=64
  If pTeam(cyc)=2 Then pTX#(cyc)=64 : pTZ#(cyc)=-64
  pFollow(cyc)=1
  If matchState=2 And pRole(cyc)=0 Then pAgenda(cyc)=1
 EndIf
 ;clock last agenda
 pOldAgenda(cyc)=pAgenda(cyc) 
 ;avoid inaccessible co-ord's
 If InsideRing(pTX#(cyc),pTZ#(cyc),0)
  If pTX#(cyc)>blockX1#(2) Then pTX#(cyc)=81
  If pTX#(cyc)<blockX2#(4) Then pTX#(cyc)=-81 
  If pTZ#(cyc)>blockZ1#(1) Then pTZ#(cyc)=81
  If pTZ#(cyc)<blockZ2#(3) Then pTZ#(cyc)=-81 
 EndIf
 ;CONSIDER SUB-ROUTES
 ;reset once satisified
 satisfiedSubX=0 : satisfiedSubZ=0
 If Reached(pX#(cyc),pSubX#(cyc),5) Then pSubX#(cyc)=9999
 If Reached(pZ#(cyc),pSubZ#(cyc),5) Then pSubZ#(cyc)=9999
 If pSubX#(cyc)=9999 And pSubZ#(cyc)=9999
  ;get through curtains
  If pX#(cyc)<-10 Or pX#(cyc)>10
   If (pTZ#(cyc)>395 And pZ#(cyc)<395) Or (pTZ#(cyc)<395 And pZ#(cyc)>395) Or (pTZ#(cyc)<-395 And pZ#(cyc)>-395) Or (pTZ#(cyc)>-395 And pZ#(cyc)<-395)
    If pTX#(cyc)<-10 Then pSubX#(cyc)=-10
    If pTX#(cyc)>10 Then pSubX#(cyc)=10
   EndIf
  EndIf
  ;leave aisles
  If pX#(cyc)>-25 And pX#(cyc)<25
   If (pTZ#(cyc)<140 And pZ#(cyc)>140) Or (pTZ#(cyc)>-140 And pZ#(cyc)<-140) 
    If pTX#(cyc)<-15 Then pSubX#(cyc)=-15
    If pTX#(cyc)>15 Then pSubX#(cyc)=15
   EndIf
  EndIf
  ;enter north aisle
  If pTZ#(cyc)>140 And pZ#(cyc)<140 And (pX#(cyc)<-15 Or pX#(cyc)>15)
   If (pTX#(cyc)>-25 And pTX#(cyc)<-25) Or pTZ#(cyc)>610
    If pX#(cyc)<-15 Then pSubX#(cyc)=-15
    If pX#(cyc)>15 Then pSubX#(cyc)=15
    pSubZ#(cyc)=140
   EndIf
  EndIf
  ;enter south aisle
  If pTZ#(cyc)<-140 And pZ#(cyc)>-140 And (pX#(cyc)<-15 Or pX#(cyc)>15)
   If (pTX#(cyc)>-25 And pTX#(cyc)<-25) Or pTZ#(cyc)<-610
    If pX#(cyc)<-15 Then pSubX#(cyc)=-15
    If pX#(cyc)>15 Then pSubX#(cyc)=15
    pSubZ#(cyc)=-140
   EndIf
  EndIf
  ;leave north backstage area
  If pTZ#(cyc)<610 And pZ#(cyc)>610 And (pX#(cyc)<-25 Or pX#(cyc)>25)
   If (pTX#(cyc)>-40 And pTX#(cyc)<-40) Or pTZ#(cyc)<395
    If pX#(cyc)<-25 Then pSubX#(cyc)=-25
    If pX#(cyc)>25 Then pSubX#(cyc)=25
    pSubZ#(cyc)=610
   EndIf
  EndIf 
  ;leave south backstage area
  If pTZ#(cyc)>-610 And pZ#(cyc)<-610 And (pX#(cyc)<-25 Or pX#(cyc)>25)
   If (pTX#(cyc)>-40 And pTX#(cyc)<-40) Or pTZ#(cyc)>-395
    If pX#(cyc)<-25 Then pSubX#(cyc)=-25
    If pX#(cyc)>25 Then pSubX#(cyc)=25
    pSubZ#(cyc)=-610
   EndIf
  EndIf
  ;get around ring
  If pRole(cyc)=>2 And matchState=2
   If pTZ#(cyc)=>blockZ1#(0) And pTZ#(cyc)=<blockZ2#(0)
    If (pX#(cyc)<blockX1#(0) And pTX#(cyc)>blockX2#(0)) Or (pX#(cyc)>blockX2#(0) And pTX#(cyc)<blockX1#(0))
     If pZ#(cyc)=>0 Then pSubZ#(cyc)=100 Else pSubZ#(cyc)=-100
    EndIf
   EndIf 
   If pTX#(cyc)=>blockX1#(0) And pTX#(cyc)=<blockX2#(0)
    If (pZ#(cyc)<blockZ1#(0) And pTZ#(cyc)>blockZ2#(0)) Or (pZ#(cyc)>blockZ2#(0) And pTZ#(cyc)<blockZ1#(0))
     If pX#(cyc)=>0 Then pSubX#(cyc)=100 Else pSubX#(cyc)=-100
    EndIf
   EndIf
  EndIf
 EndIf
 ;MOVEMENT INPUT
 ;get working values
 pActX#(cyc)=pTX#(cyc) : pActZ#(cyc)=pTZ#(cyc) 
 If pSubX#(cyc)<>9999 Then pActX#(cyc)=pSubX#(cyc) : pFollow(cyc)=1
 If pSubZ#(cyc)<>9999 Then pActZ#(cyc)=pSubZ#(cyc) : pFollow(cyc)=1
 ;check satisfied
 pSatisfied(cyc)=pSatisfied(cyc)-1
 If pSatisfied(cyc)<0 Or pOutTim(cyc)=0 Then pSatisfied(cyc)=0
 If ReachedCord(pX#(cyc),pZ#(cyc),pTX#(cyc),pTZ#(cyc),pFollow(cyc)) Then pSatisfied(cyc)=50
 ;pursue target
 If ReachedCord(pX#(cyc),pZ#(cyc),pActX#(cyc),pActZ#(cyc),pFollow(cyc))=0
  If pSatisfied(cyc)=0 Or pAgenda(cyc)<>1
   PositionEntity dummy,pActX#(cyc),pY#(cyc),pActZ#(cyc)
   PointEntity p(cyc),dummy
   tA#=CleanAngle#(EntityYaw(p(cyc)))
   RotateEntity p(cyc),0,pA#(cyc),0
   RequestDirection(cyc,tA#,2)
  EndIf
 EndIf
 ;add running
 pRunTim(cyc)=pRunTim(cyc)-1
 If pRunTim(cyc)<0 Then pRunTim(cyc)=0
 If pRunTim(cyc)>250 Then pRunTim(cyc)=250
 If pRunTim(cyc)=0 And ReachedCord(pX#(cyc),pZ#(cyc),pActX#(cyc),pActZ#(cyc),30)=0
  journey=Int(GetDistance#(pX#(cyc),pZ#(cyc),pActX#(cyc),pActZ#(cyc)))
  randy=Rnd(0,600)
  If matchState=>2 And matchState=<3 Then randy=Rnd(0,300)
  If randy=<RushViable(cyc)*2 Then pRunTim(cyc)=Rnd(50,journey*2)
 EndIf
 If ReachedCord(pX#(cyc),pZ#(cyc),pActX#(cyc),pActZ#(cyc),30) Then pRunTim(cyc)=0
 ;pursue hug
 pHugTim(cyc)=pHugTim(cyc)-1
 If pHugTim(cyc)<0 Then pHugTim(cyc)=0
 If pRole(cyc)=0 And pHP(pRival(cyc))>pHP(cyc) 
  chance=(500*optLength)-(pHP(pRival(cyc))-pHP(cyc))
  randy=Rnd(1,chance)
  If randy=<optLength And pHugTim(cyc)=0 Then pHugTim(cyc)=Rnd(50,300)
 EndIf
 ;ATTACKING
 v=pFoc(cyc)
 If AttackSensible(cyc,v)
  ;range enhancement
  extra=0
  If pAnim(v)=>40 And pAnim(v)=<49 Then extra=1
  If pAnim(v)=200 Then extra=1
  If pRole(cyc)=0 And pRole(v)=0 And pThrown(cyc)<pLanded(v) Then extra=extra+1
  ;assess priority
  priority=2
  randy=Rnd(0,5-optLevel)
  If randy=<0
   If GetPunch(v)>0
    move=charPunch(pChar(v),GetPunch(v))
    If (pAnimTim(v)=<Int(punchExpire(move)/pAnimSpeed#(v)) And pSting(v)=1) Or PunchType(v)=1 Then priority=1
    If (pAnimTim(v)>Int(punchExpire(move)/pAnimSpeed#(v)) Or pSting(v)=<0) And PunchType(v)=>2 Then priority=1;Rnd(2,3)
   EndIf
   If pAnim(v)=>40 And pAnim(v)=<69 Then priority=Rnd(1,3)
   If pDizzyTim(v)>0 Then priority=Rnd(2,3)
   If pDexterity(cyc)=<pDexterity(v)-10 Or pSpecial(v)>0 Then priority=priority-Rnd(0,1)
   If pDexterity(cyc)=>pDexterity(v)+10 Or pSpecial(cyc)>0 Then priority=priority+Rnd(0,1)
   If matchRounds>0 And pThrown(cyc)<pLanded(pRival(cyc)) Then priority=1
   If priority<1 Then priority=1
   If priority>3 Then priority=3
  EndIf
  ;assess intensity
  intensity=GetIntensity()
  If pAnim(cyc)=11 And DirPressed(cyc) And SatisfiedAngle(RequestAngle(cyc),pA#(v),45) And BlockClear(cyc,pA#(cyc)+180,10) Then intensity=intensity*10
  If pAnim(cyc)=20 And pAnimTim(cyc)<20 Then intensity=intensity*10
  If pAgenda(cyc)=1 And GetPunch(v)=0 And HugViable(v) And pHugTim(cyc)>0 Then intensity=intensity*10
  If (matchState<>2 And GetPunch(v)=0) Or pRole(cyc)>0 Or pRole(v)>0 Then intensity=10000
  If RushViable(cyc) And GetPunch(v)=0 Then intensity=10000
  If RefDuty(cyc)=4 Then intensity=1000
  randy=Rnd(0,intensity)
  ;urgent priority
  If priority=1
   If randy=>1 And randy=<10 And SwingViable(cyc,v,1,extra) Then cUpperLeft(cyc)=1 : cJab(cyc)=1 ;left upper jab
   If randy=>11 And randy=<20 And SwingViable(cyc,v,2,extra) Then cUpperRight(cyc)=1 : cJab(cyc)=1 ;right upper jab
   If randy=>21 And randy=<30 And SwingViable(cyc,v,5,extra) Then cLowerLeft(cyc)=1 : cJab(cyc)=1 ;left lower jab
   If randy=>31 And randy=<40 And SwingViable(cyc,v,6,extra) Then cLowerRight(cyc)=1 : cJab(cyc)=1 ;right lower jab
   If randy=41 And SwingViable(cyc,v,3,extra) Then cUpperLeft(cyc)=1 : cJab(cyc)=0 ;left upper hook
   If randy=42 And SwingViable(cyc,v,4,extra) Then cUpperRight(cyc)=1 : cJab(cyc)=0 ;right upper hook
   If randy=43 And SwingViable(cyc,v,7,extra) Then cLowerLeft(cyc)=1 : cJab(cyc)=0 ;left lower hook
   If randy=44 And SwingViable(cyc,v,8,extra) Then cLowerRight(cyc)=1 : cJab(cyc)=0 ;right lower hook
   If randy=45 And SwingViable(cyc,v,9,extra) Then cUpperLeft(cyc)=1 : cLowerLeft(cyc)=1 ;left special
   If randy=46 And SwingViable(cyc,v,10,extra) Then cUpperRight(cyc)=1 : cLowerRight(cyc)=1 ;right special
  EndIf
  ;normal priority
  If priority=2
   If randy=>1 And randy=<5 And SwingViable(cyc,v,1,extra) Then cUpperLeft(cyc)=1 : cJab(cyc)=1 ;left upper jab
   If randy=>6 And randy=<10 And SwingViable(cyc,v,2,extra) Then cUpperRight(cyc)=1 : cJab(cyc)=1 ;right upper jab
   If randy=>11 And randy=<15 And SwingViable(cyc,v,5,extra) Then cLowerLeft(cyc)=1 : cJab(cyc)=1 ;left lower jab
   If randy=>16 And randy=<20 And SwingViable(cyc,v,6,extra) Then cLowerRight(cyc)=1 : cJab(cyc)=1 ;right lower jab
   If randy=>21 And randy=<22 And SwingViable(cyc,v,3,extra) Then cUpperLeft(cyc)=1 : cJab(cyc)=0 ;left upper hook
   If randy=>23 And randy=<24 And SwingViable(cyc,v,4,extra) Then cUpperRight(cyc)=1 : cJab(cyc)=0 ;right upper hook
   If randy=>25 And randy=<26 And SwingViable(cyc,v,7,extra) Then cLowerLeft(cyc)=1 : cJab(cyc)=0 ;left lower hook
   If randy=>27 And randy=<28 And SwingViable(cyc,v,8,extra) Then cLowerRight(cyc)=1 : cJab(cyc)=0 ;right lower hook
   If randy=29 And SwingViable(cyc,v,9,extra) Then cUpperLeft(cyc)=1 : cLowerLeft(cyc)=1 ;left special
   If randy=30 And SwingViable(cyc,v,10,extra) Then cUpperRight(cyc)=1 : cLowerRight(cyc)=1 ;right special
  EndIf
  ;relaxed priority
  If priority=3
   If randy=>1 And randy=<3 And SwingViable(cyc,v,1,extra) Then cUpperLeft(cyc)=1 : cJab(cyc)=1 ;left upper jab
   If randy=>4 And randy=<6 And SwingViable(cyc,v,2,extra) Then cUpperRight(cyc)=1 : cJab(cyc)=1 ;right upper jab
   If randy=>7 And randy=<9 And SwingViable(cyc,v,5,extra) Then cLowerLeft(cyc)=1 : cJab(cyc)=1 ;left lower jab
   If randy=>10 And randy=<12 And SwingViable(cyc,v,6,extra) Then cLowerRight(cyc)=1 : cJab(cyc)=1 ;right lower jab
   If randy=>13 And randy=<15 And SwingViable(cyc,v,3,extra) Then cUpperLeft(cyc)=1 : cJab(cyc)=0 ;left upper hook
   If randy=>16 And randy=<18 And SwingViable(cyc,v,4,extra) Then cUpperRight(cyc)=1 : cJab(cyc)=0 ;right upper hook
   If randy=>19 And randy=<21 And SwingViable(cyc,v,7,extra) Then cLowerLeft(cyc)=1 : cJab(cyc)=0 ;left lower hook
   If randy=>22 And randy=<24 And SwingViable(cyc,v,8,extra) Then cLowerRight(cyc)=1 : cJab(cyc)=0 ;right lower hook
   If randy=>25 And randy=<26 And SwingViable(cyc,v,9,extra) Then cUpperLeft(cyc)=1 : cLowerLeft(cyc)=1 ;left special
   If randy=>27 And randy=<28 And SwingViable(cyc,v,10,extra) Then cUpperRight(cyc)=1 : cLowerRight(cyc)=1 ;right special 
  EndIf
 EndIf
 ;DEFENDING
 v=pFoc(cyc)
 If v>0 And FindThreat(cyc)>0 And InProximity(cyc,v,pBlockRange(cyc)+5) And pY#(cyc)=pY#(v) And pDizzyTim(cyc)=0
  move=charPunch(pChar(v),GetPunch(v))
  ;blocking
  If pAnim(cyc)<>20
   intensity=GetIntensity()
   ;If InProximity(cyc,v,pBlockRange(cyc))=0 Then intensity=intensity*2
   ;If PunchType(v)=1 Then intensity=intensity*2
   If pAnim(cyc)=11 And DirPressed(cyc) And SatisfiedAngle(RequestAngle(cyc),pA#(v),45) And BlockClear(cyc,pA#(cyc)+180,10) And InProximity(cyc,v,pBlockRange(cyc)-5)=0 Then intensity=intensity*1000
   If pSpecial(cyc)>0 Or RushViable(cyc) Then intensity=intensity*10
   If DirPressed(cyc)=0 Or ActionPressed(cyc)=0 Then intensity=intensity/2
   If pAnimTim(v)<Int(punchActive(move)/pAnimSpeed#(v)) Then intensity=intensity*10
   If matchRounds>0 And pThrown(cyc)<pLanded(pRival(cyc)) Then intensity=intensity*5
   randy=Rnd(0,intensity)
   If randy=<10 Or (pAnim(cyc)=>40 And pAnim(cyc)=<69 And pAnimTim(v)=>Int(punchActive(move)/pAnimSpeed#(v)))
    If FindThreat(cyc)=1 Then cUpperLeft(cyc)=1 : cUpperRight(cyc)=1 : cLowerLeft(cyc)=0 : cLowerRight(cyc)=0 : pBlockTim(cyc,2)=0
    If FindThreat(cyc)=2 Then cLowerLeft(cyc)=1 : cLowerRight(cyc)=1 : cUpperLeft(cyc)=0 : cUpperRight(cyc)=0 : pBlockTim(cyc,1)=0
    If randy=<5 And BlockClear(cyc,pA#(cyc)+180,10)=0 Then RequestDirection(cyc,pA#(cyc)+180,20)
   EndIf
  EndIf
  ;evading
  If BlockClear(cyc,pA#(cyc)+180,10)
   intensity=GetIntensity()
   If ActionPressed(cyc)=0 Then intensity=intensity/2
   If BlockPressed(cyc) Then intensity=intensity*2
   If RushViable(cyc) Then intensity=intensity*10
   If pAnimTim(v)<Int(punchActive(move)/pAnimSpeed#(v)) Then intensity=intensity*10
   randy=Rnd(0,intensity)
   If randy=<10 And InProximity(cyc,v,pBlockRange(cyc)-5)=0
    If punchHand(move)=1 Then RequestDirection(cyc,pA#(cyc)+135,20)
    If punchHand(move)=2 Then RequestDirection(cyc,pA#(cyc)+225,20)
    cUpperLeft(cyc)=0 : cUpperRight(cyc)=0 : cLowerLeft(cyc)=0 : cLowerRight(cyc)=0
   EndIf
   If randy=>11 And randy=<12 And InProximity(cyc,v,pBlockRange(cyc))
    If pAnim(cyc)<>20 And pDashState(cyc)<>3
     pDashState(cyc)=3 : pDashA#(cyc)=CleanAngle#(pA#(v)+Rnd(-135,135))
     cUpperLeft(cyc)=0 : cUpperRight(cyc)=0 : cLowerLeft(cyc)=0 : cLowerRight(cyc)=0
    EndIf 
   EndIf
  EndIf
 EndIf
 ;random blocking
 For count=1 To 2
  pBlockTim(cyc,count)=pBlockTim(cyc,count)-1
  If pBlockTim(cyc,count)<0 Then pBlockTim(cyc,count)=0
 Next
 If matchState=2 And v>0 And pRole(v)=0 And pRole(cyc)=0 And InProximity(cyc,v,pBlockRange(cyc)+10) And pY#(cyc)=pY#(v) And Grounded(v)=0 And pDizzyTim(v)=0 And RushViable(cyc)=0 And ReactViable(v)
  If pBlockTim(cyc,1)=0 And pBlockTim(cyc,2)=0
   chance=2000 
   If pSpecial(cyc)>0 Then chance=chance*2
   If pHP(cyc)<pHP(v)/2 Then chance=chance/2
   randy=Rnd(0,chance)
   If randy=1 Then pBlockTim(cyc,1)=Rnd(20,200)
   If randy=2 Then pBlockTim(cyc,2)=Rnd(20,200)
  EndIf
  If pBlockTim(cyc,1)>0 Then cUpperLeft(cyc)=1 : cUpperRight(cyc)=1 : cLowerLeft(cyc)=0 : cLowerRight(cyc)=0
  If pBlockTim(cyc,2)>0 Then cLowerLeft(cyc)=1 : cLowerRight(cyc)=1 : cUpperLeft(cyc)=0 : cUpperRight(cyc)=0
 EndIf
 ;taunts
 If RushViable(cyc)=0 And RefDuty(cyc)<10
  chance=1000
  If pRole(cyc)=2 Or matchState=1 Or matchState=3 Then chance=chance/2
  If matchState=2 And pRole(cyc)=0
   If pFalls(pRival(cyc))+pFouls(pRival(cyc))>pFalls(cyc)+pFouls(cyc) Or (pFalls(cyc)+pFouls(cyc)=<pFalls(pRival(cyc))+pFouls(pRival(cyc)) And pLanded(cyc)>pThrown(pRival(cyc)) And pLanded(cyc)>25)
    chance=chance/2
   EndIf
   If InProximity(cyc,pFoc(cyc),pBlockRange(cyc)) And ReactViable(pFoc(cyc)) Then chance=chance*2
  EndIf
  If matchState=4 And matchWinner>0 And pTeam(cyc)=pTeam(matchWinner) Then chance=chance/4
  If FindInteractions(cyc)>0 Then chance=chance/4
  randy=Rnd(0,chance)
  If randy=0 Then cTaunt(cyc)=1
 EndIf
 ;TRANSLATE MOVEMENT INPUT
 cUpTim(cyc)=cUpTim(cyc)-1
 If cUpTim(cyc)<0 Then cUpTim(cyc)=0
 cDownTim(cyc)=cDownTim(cyc)-1
 If cDownTim(cyc)<0 Then cDownTim(cyc)=0
 cLeftTim(cyc)=cLeftTim(cyc)-1
 If cLeftTim(cyc)<0 Then cLeftTim(cyc)=0
 cRightTim(cyc)=cRightTim(cyc)-1
 If cRightTim(cyc)<0 Then cRightTim(cyc)=0
 If cUpTim(cyc)>0 And cUpTim(cyc)>cDownTim(cyc) Then cUp(cyc)=1
 If cDownTim(cyc)>0 And cDownTim(cyc)>cUpTim(cyc) Then cDown(cyc)=1
 If cLeftTim(cyc)>0 And cLeftTim(cyc)>cRightTim(cyc) Then cLeft(cyc)=1
 If cRightTim(cyc)>0 And cRightTim(cyc)>cLeftTim(cyc) Then cRight(cyc)=1 
End Function

;----------------------------------------------------------------
;////////////////// TRANSLATE INPUT /////////////////////////////
;----------------------------------------------------------------
Function TranslateInput(cyc)
 ;declaw
 If matchState=1 And Isolated(cyc,30)=0 Then declaw=1
 If matchState=2 And pRole(cyc)=0 And pRecovered(cyc) And pRecovered(pRival(cyc))=0 Then declaw=1
 If matchState=2 And pRole(cyc)=2 And InsideRing(pX#(cyc),pZ#(cyc),-15) Then declaw=1 
 If game=1 And pRole(cyc)=0 And pChar(cyc)=gamChar And gamVariable=2 Then declaw=1
 If game=1 And pRole(cyc)=0 And pChar(cyc)<>gamChar And gamVariable=1 Then declaw=1
 If declaw>0 
  cUpperLeft(cyc)=0 : cUpperRight(cyc)=0
  cLowerLeft(cyc)=0 : cLowerRight(cyc)=0
 EndIf 
 If matchState=<1 And pOutTim(cyc)<2 Then cTaunt(cyc)=0 : cSwitch(cyc)=0
 ;forced entrance
 If matchState=1 And matchEnter=cyc And pOutTim(cyc)=1
  If pZ#(cyc)>0 Then RequestDirection(cyc,180,1)
  If pZ#(cyc)<0 Then RequestDirection(cyc,0,1)
  If cUpTim(cyc)>0 Then cUp(cyc)=1
  If cDownTim(cyc)>0 Then cDown(cyc)=1
  If cLeftTim(cyc)>0 Then cLeft(cyc)=1
  If cRightTim(cyc)>0 Then cRight(cyc)=1 
 EndIf
 ;switch focus
 If cSwitch(cyc)=1 And pAnim(cyc)<20 And pFocTim(cyc)<40
  PlaySound sMenuBrowse
  SwitchFocus(cyc)
 EndIf
 ;movement
 If pAnim(cyc)<11
  If DirPressed(cyc) Then ChangeAnim(cyc,11)
 EndIf
 ;dashing
 If pDashState(cyc)=0 And DirPressed(cyc) And pAnim(cyc)<>20 Then pDashState(cyc)=1 : pDashA#(cyc)=RequestAngle#(cyc)
 If pDashState(cyc)=1 And DirPressed(cyc)=0 Then pDashState(cyc)=2
 If pDashState(cyc)=>2 Then pDashTim(cyc)=pDashTim(cyc)+1 Else pDashTim(cyc)=0
 If pDashState(cyc)=2 And pDashTim(cyc)>10 Then pDashState(cyc)=0 
 If pControl(cyc)>0 And pDashState(cyc)=2 And DirPressed(cyc)
  If SatisfiedAngle(RequestAngle#(cyc),pDashA#(cyc),45) Then pDashState(cyc)=3
 EndIf
 v=pFoc(cyc)
 If pControl(cyc)=0 And pDashState(cyc)<>3 And pAnim(cyc)<>20 And v>0 And FightViable(cyc,v) And pSpecial(cyc)=0 And pRole(cyc)=0 And pRole(v)=0 And matchState=2 And AttackViable(v)>0 And RushViable(cyc)=0
  randy=Rnd(0,200)
  If randy=0
   Repeat
    pDashA#(cyc)=Rnd(0,360)
   Until SatisfiedAngle(pDashA#(cyc),pA#(cyc),45)=0 Or InProximity(cyc,pFoc(cyc),30)=0 Or pHugTim(cyc)>0
   pDashState(cyc)=3
  EndIf
 EndIf
 If pDashState(cyc)=3 And pDashTim(cyc)>20 Then pDashState(cyc)=0
 If pDashState(cyc)=3 And pAnim(cyc)<12 And pDizzyTim(cyc)=0
  If DodgeViable(cyc,pFoc(cyc)) And (FindInjury(cyc)=0 Or pInjured(cyc,0)>0 Or pInjured(cyc,4)>0)
   ChangeAnim(cyc,20)
  Else 
   If pControl(cyc)>0 And FindInjury(cyc)=0 Then ChangeAnim(cyc,12)
  EndIf
  pDashState(cyc)=0
 EndIf
 ;blocks
 If pAnim(cyc)<20 And pDizzyTim(cyc)=0
  If cUpperLeft(cyc)=1 And cUpperRight(cyc)=1 Then pStagger#(cyc)=0 : ChangeAnim(cyc,40)
  If cLowerLeft(cyc)=1 And cLowerRight(cyc)=1 Then pStagger#(cyc)=0 : ChangeAnim(cyc,43)
 EndIf
 ;blocking sway
 If pAnim(cyc)=40 Or pAnim(cyc)=41 Or pAnim(cyc)=42 Or pAnim(cyc)=43 Or pAnim(cyc)=44 Or pAnim(cyc)=45
  If DirPressed(cyc) And GetPunch(pFoc(cyc))>0
   If SatisfiedAngle(RequestAngle#(cyc),CleanAngle#(pA#(cyc)+77),35) Then pBlockTXA#(cyc)=0 : pBlockTZA#(cyc)=20 ;west
   If SatisfiedAngle(RequestAngle#(cyc),CleanAngle#(pA#(cyc)+135),23) Then pBlockTXA#(cyc)=-25 : pBlockTZA#(cyc)=10 ;south west
   If SatisfiedAngle(RequestAngle#(cyc),CleanAngle#(pA#(cyc)+180),23) Then pBlockTXA#(cyc)=-40 : pBlockTZA#(cyc)=0 ;south  
   If SatisfiedAngle(RequestAngle#(cyc),CleanAngle#(pA#(cyc)+225),23) Then pBlockTXA#(cyc)=-25 : pBlockTZA#(cyc)=-15 ;south east 
   If SatisfiedAngle(RequestAngle#(cyc),CleanAngle#(pA#(cyc)+283),35) Then pBlockTXA#(cyc)=0 : pBlockTZA#(cyc)=-30 ;east 
  EndIf
 EndIf
 ;punches
 If pAnim(cyc)<30 And pDizzyTim(cyc)=0
  anim=0 : jab=0
  If pControl(cyc)=0 And cJab(cyc)=1 Then jab=1
  If pControl(cyc)>0 And DirPressed(cyc)=1 Then jab=1
  If cUpperLeft(cyc)=1 And jab=1 Then anim=201 ;left upper jab
  If cUpperRight(cyc)=1 And jab=1 Then anim=202 ;right upper jab
  If cUpperLeft(cyc)=1 And jab=0 Then anim=203 ;left upper hook
  If cUpperRight(cyc)=1 And jab=0 Then anim=204 ;right upper hook
  If cLowerLeft(cyc)=1 And jab=1 Then anim=205 ;left lower jab
  If cLowerRight(cyc)=1 And jab=1 Then anim=206 ;right lower jab
  If cLowerLeft(cyc)=1 And jab=0 Then anim=207 ;left lower hook
  If cLowerRight(cyc)=1 And jab=0 Then anim=208 ;right lower hook
  If cUpperLeft(cyc)=1 And cLowerLeft(cyc)=1 Then anim=209 ;left special
  If cUpperRight(cyc)=1 And cLowerRight(cyc)=1 Then anim=210 ;right special
  If anim>0
   If pFoc(cyc)>0
    If InLine(cyc,p(pFoc(cyc)),45)=0 Then InstantTurn(cyc,p(pFoc(cyc)))
   EndIf
   ChangeAnim(cyc,anim)
  EndIf
 EndIf 
 ;taunts
 issue=FindInteractions(cyc)
 If cTaunt(cyc)=1 And issue=0 And pAnim(cyc)<30 And pDizzyTim(cyc)=0 And RefDuty(cyc)<10
  anim=130
  If pControl(cyc)>0 And DirPressed(cyc) Then anim=131 
  If pControl(cyc)=0 Then anim=Rnd(130,131) 
  If pRole(cyc)<>0 And matchState=>2 And matchState=<3
   anim=Rnd(130,132)
   randy=Rnd(0,2)
   If randy=0 And pRole(cyc)=2 And pChampion(pClient(cyc))>0 Then anim=133
  EndIf
  If (matchState=4 And pTeam(cyc)=pTeam(matchWinner)) Or pSpecial(cyc)>0 Then anim=132
  randy=Rnd(0,2)
  If randy=0 And pChampion(cyc)>0 And (matchState=1 Or matchState=4) Then anim=132+charBeltStyle(pChar(cyc))
  If screenAgenda=11 And cupFoc(cupSlot)=1 And matchWinner=cyc And matchState=4 Then anim=135
  ChangeAnim(cyc,anim)
 EndIf
 ;interactions
 If cTaunt(cyc)=1 And issue>0 And pAnim(cyc)<30 And pDizzyTim(cyc)=0 And RefDuty(cyc)<10
  v=pInteract(cyc) : pFoc(cyc)=v
  InstantTurn(cyc,p(v))
  If issue=1 Then ChangeAnim(cyc,107)
 EndIf
 ;referee count
 duty=RefDuty(cyc)
 If duty=11 And pAnim(cyc)<30 And pDizzyTim(cyc)=0
  If (pControl(cyc)=0 And matchCountTim>CountSpeed()) Or (pControl(cyc)>0 And cTaunt(cyc)=1)
   v=pRefVictim(cyc) : pFoc(cyc)=v
   InstantTurn(cyc,p(v))
   anim=100
   If CountViable(1) And CountViable(2)
    PositionEntity dummy,GetCentre#(RealX#(1),RealX#(2)),pY#(cyc),GetCentre#(RealZ#(1),RealZ#(2))
    InstantTurn(cyc,dummy)
    anim=101 
   EndIf
   ChangeAnim(cyc,anim)
  EndIf
 EndIf
 ;referee break hug
 If duty=12 And matchState=>2 And pAnim(cyc)<30 And pDizzyTim(cyc)=0
  If pControl(cyc)=0 Or (pControl(cyc)>0 And cTaunt(cyc)=1)
   v=pRefVictim(cyc) : pFoc(cyc)=v 
   PositionEntity dummy,GetCentre#(RealX#(v),RealX#(pHugging(v))),pY#(cyc),GetCentre#(RealZ#(v),RealZ#(pHugging(v)))
   InstantTurn(cyc,dummy)
   ChangeAnim(cyc,103)
  EndIf
 EndIf
 ;referee separate fighters before match
 If duty=12 And matchState=1 And pAnim(cyc)<30 And pDizzyTim(cyc)=0
  If pControl(cyc)=0 Or (pControl(cyc)>0 And cTaunt(cyc)=1)
   v=pRefVictim(cyc) : pFoc(cyc)=v 
   randy=Rnd(-1,2)
   If randy=<0
    PositionEntity dummy,GetCentre#(RealX#(v),RealX#(pRival(v))),pY#(cyc),GetCentre#(RealZ#(v),RealZ#(pRival(v)))
    InstantTurn(cyc,dummy)
    ChangeAnim(cyc,103)
   EndIf
   If randy=>1 And randy=<2
    pFoc(cyc)=randy
    InstantTurn(cyc,p(randy))
    ChangeAnim(cyc,107)
   EndIf
  EndIf
 EndIf
 ;referee request space
 If duty=13 And pAnim(cyc)<30 And pDizzyTim(cyc)=0
  If pControl(cyc)=0 Or (pControl(cyc)>0 And cTaunt(cyc)=1)
   v=pRefVictim(cyc) : pFoc(cyc)=v
   InstantTurn(cyc,p(v))
   ChangeAnim(cyc,107)
  EndIf
 EndIf
 ;ring interaction
 If (pAnim(cyc)=11 Or pAnim(cyc)=12) And pDizzyTim(cyc)=0
  FindClimbing(cyc)
 EndIf
 ;sit on stools
 If matchState<>2 And InsideRing(pX#(cyc),pZ#(cyc),-15) And (pAnim(cyc)<30 Or pAnim(cyc)=40 Or pAnim(cyc)=42 Or pAnim(cyc)=43 Or pAnim(cyc)=45)
  If cyc=1 And pX#(cyc)=<-56 And pZ#(cyc)=>56 Then ChangeAnim(cyc,34)
  If cyc=2 And pX#(cyc)=>56 And pZ#(cyc)=<-56 Then ChangeAnim(cyc,34)
 EndIf
 ;trigger hugs
 If matchState=>2
  For v=1 To no_plays 
   logic=1
   If pRole(cyc)=1 Or pRole(v)=1 Then logic=0
   If matchState=<3 And pRole(v)=2 And v<>pManager(cyc) Then logic=0
   If matchState=<3 And pRole(cyc)=2 And v<>pClient(cyc) Then logic=0
   If matchState=3 And v=pRival(cyc) Then logic=0
   If matchState=2 And pHP(cyc)>PercentOf#(pHealth(cyc)/10,85) Then logic=0
   If matchState=2 And pRole(cyc)=0 And pRole(v)=0 Then hugRange=13 Else hugRange=11
   If pDizzyTim(cyc)>0 Or pDizzyTim(v)>0 Then hugRange=hugRange+1
   If (pAnim(cyc)=>40 And pAnim(cyc)=<49) Or (pAnim(v)=>40 And pAnim(v)=<49) Then hugRange=hugRange+1
   If logic=1 And cyc<>v And InProximity(cyc,v,hugRange) And HugViable(cyc) And HugViable(v) And RushViable(cyc)=0 And RushViable(v)=0 And pPlatform(cyc)=0 And pPlatform(v)=0
    If InLine(cyc,p(v),25) And InLine(v,p(cyc),25) ;And (pAnim(cyc)=11 Or pAnim(v)=11)
     pHugging(cyc)=v : ChangeAnim(cyc,150)
     pHugging(v)=cyc : ChangeAnim(v,150)
     Pop(cyc,Rnd(2,9),Rnd(0.1,0.5))
     Pop(v,Rnd(2,9),Rnd(0.1,0.5))
    EndIf
   EndIf
  Next
 EndIf
 ;trigger reactions
 TriggerReactions(cyc)
End Function

;--------------------------------------------------------------
;////////////////// RELATED FUNCTIONS /////////////////////////
;--------------------------------------------------------------

;DIRECTION PRESSED?
Function DirPressed(cyc)
 value=0
 If cUp(cyc)=1 Or cDown(cyc)=1 Or cLeft(cyc)=1 Or cRight(cyc)=1 Then value=1
 Return value
End Function

;ACTION PRESSED?
Function ActionPressed(cyc)
 value=0
 If cUpperLeft(cyc)=1 Or cUpperRight(cyc)=1 Or cLowerLeft(cyc)=1 Or cLowerRight(cyc)=1 Then value=1
 Return value
End Function

;ACTION PRESSED?
Function BlockPressed(cyc)
 value=0
 If cUpperLeft(cyc)=1 And cUpperRight(cyc)=1 Then value=1
 If cLowerLeft(cyc)=1 And cLowerRight(cyc)=1 Then value=2
 Return value
End Function

;FIND DESIRED ANGLE
Function RequestAngle#(cyc)
 ;get orientation
 orient#=EntityYaw(cam)
 If camType=>8 And camType=<9 And cyc=camFoc Then orient#=pA#(cyc)
 angle#=pA#(cyc)
 ;standard directions
 If cLeft(cyc)=1 Then angle#=orient#+90
 If cRight(cyc)=1 Then angle#=orient#+270
 If cUp(cyc)=1 Then angle#=orient#
 If cDown(cyc)=1 Then angle#=orient#+180
 ;diagonal angles
 If cLeft(cyc)=1 And cUp(cyc)=1 Then angle#=orient#+45
 If cLeft(cyc)=1 And cDown(cyc)=1 Then angle#=orient#+135
 If cRight(cyc)=1 And cUp(cyc)=1 Then angle#=orient#+315
 If cRight(cyc)=1 And cDown(cyc)=1 Then angle#=orient#+225
 angle#=CleanAngle#(angle#)
 Return angle#
End Function

;FIND REQUIRED DIRECTIONS
Function RequestDirection(cyc,angle#,hold)
 ;reset status
 value=0
 orient#=EntityYaw(cam) 
 If camType=>8 And camType=<9 And cyc=camFoc Then orient#=pA#(cyc)
 ;standard directions
 If SatisfiedAngle(angle#,CleanAngle#(orient#),45) Then cUpTim(cyc)=hold ;north
 If SatisfiedAngle(angle#,CleanAngle#(orient#+270),45) Then cRightTim(cyc)=hold ;east
 If SatisfiedAngle(angle#,CleanAngle#(orient#+180),45) Then cDownTim(cyc)=hold ;south
 If SatisfiedAngle(angle#,CleanAngle#(orient#+90),45) Then cLeftTim(cyc)=hold ;west
 ;diagonal directions
 If SatisfiedAngle(angle#,CleanAngle#(orient#+315),45) Then cRightTim(cyc)=hold : cUpTim(cyc)=hold ;north east 
 If SatisfiedAngle(angle#,CleanAngle#(orient#+225),45) Then cRightTim(cyc)=hold : cDownTim(cyc)=hold ;south east
 If SatisfiedAngle(angle#,CleanAngle#(orient#+135),45) Then cLeftTim(cyc)=hold : cDownTim(cyc)=hold ;south west
 If SatisfiedAngle(angle#,CleanAngle#(orient#+45),45) Then cLeftTim(cyc)=hold : cUpTim(cyc)=hold ;north west
 Return value
End Function

;CHANGE FOCUS MANUALLY
Function SwitchFocus(cyc)
 ;nearest enemy
 oldFoc=pFoc(cyc)
 If pFocTim(cyc)=0 
  pFoc(cyc)=0 : hi=100
  For v=1 To no_plays
   If cyc<>v And v<>oldFoc And pOutTim(v)>0 And GetDistance#(pX#(cyc),pZ#(cyc),pX#(v),pZ#(v))<hi
    pFoc(cyc)=v : hi=GetDistance#(pX#(cyc),pZ#(cyc),pX#(v),pZ#(v))
   EndIf
  Next
 EndIf
 ;browse all
 If pFocTim(cyc)>0 Or pFoc(cyc)=oldFoc 
  Repeat
   satisfied=1
   pFoc(cyc)=pFoc(cyc)+1
   If pFoc(cyc)>no_plays Then pFoc(cyc)=0
   If pFoc(cyc)=cyc Then satisfied=0
   If pFoc(cyc)>0 And pOutTim(pFoc(cyc))=0 Then satisfied=0
  Until satisfied=1
 EndIf
 pFocTim(cyc)=50
End Function

;GET INTENSITY
Function GetIntensity()
 ;standard settings
 If optLevel=<1 Then value=1000
 If optLevel=2 Then value=500
 If optLevel=3 Then value=200
 If optLevel=4 Then value=100
 If optLevel=>5 Then value=50
 ;ignored for 2 CPU's
 If pControl(1)=0 And pControl(2)=0 Then value=50
 ;toned down for sparring
 If game=1 And screenAgenda=10 Then value=value*2
 Return value
End Function

;FIND INCOMING THREAT
Function FindThreat(cyc)
 value=0
 For v=1 To no_plays
  If GetPunch(v)>0
   move=charPunch(pChar(v),GetPunch(v))
   If pFoc(v)=cyc And pAnimTim(v)=<Int(punchExpire(move)/pAnimSpeed#(v)) And pSting(v)=1
    If InLine(v,p(cyc),45) Then value=punchHeight(move)
   EndIf
  EndIf
 Next
 Return value
End Function

;IN PROXIMITY OF OTHER PLAYER?
Function InProximity(cyc,v,range#)
 value=0
 If pY#(v)>pY#(cyc)-30 And pY#(v)<pY#(cyc)+30 
  If pX#(cyc)>pX#(v)-range# And pX#(cyc)<pX#(v)+range# And pZ#(cyc)>pZ#(v)-range# And pZ#(cyc)<pZ#(v)+range# Then value=1
 EndIf
 Return value
End Function

;IN LINE WITH ENTITY?
Function InLine(cyc,entity,range)
 value=0
 If entity>0
  ;get target angle
  PointEntity p(cyc),entity
  tA#=CleanAngle#(EntityYaw(p(cyc)))
  RotateEntity p(cyc),0,pA#(cyc),0
  ;find match
  If SatisfiedAngle(pA#(cyc),tA#,range) Then value=1
 EndIf
 Return value
End Function

;ISOLATED FROM AGGRESSORS?
Function Isolated(cyc,range)
 value=1
 For v=1 To no_plays
  If cyc<>v And pTeam(v)<>pTeam(cyc) And pRole(v)=0 And Grounded(v)=0 ;And pFoc(v)=cyc And matchState=2
   If InProximity(cyc,v,range) Then value=0
  EndIf
 Next
 Return value
End Function

;INSIDE RING?
Function InsideRing(x#,z#,offset#)
 value=0
 If x#>blockX1#(0)-offset# And x#<blockX2#(0)+offset# And z#>blockZ1#(0)-offset# And z#<blockZ2#(0)+offset#
  value=1
 EndIf
 Return value
End Function

;FIND CLIMBING 
Function FindClimbing(cyc)
 accessRange=60
 ;CLIMBING UP TO APRON
 If InsideRing(pX#(cyc),pZ#(cyc),2) And pY#(cyc)=wGround# And pPlatform(cyc)=0 And pAnim(cyc)<>30 And pAnim(cyc)<>31 And pAnim(cyc)<>32 And pAnim(cyc)<>33
  ;north side
  If SatisfiedAngle(RequestAngle#(cyc),180,accessRange) And pZ#(cyc)=>blockZ2#(0) And pX#(cyc)>blockX1#(0)+30 And pX#(cyc)<blockX2#(0)-30
   pFriction(cyc)=pFriction(cyc)+2
   If pFriction(cyc)>35 And HumanClear(cyc,180,15) Then pPlatform(cyc)=1 : pA#(cyc)=180 : ChangeAnim(cyc,30)
  EndIf
  ;east side
  If SatisfiedAngle(RequestAngle#(cyc),90,accessRange) And pX#(cyc)=>blockX2#(0) And pZ#(cyc)>blockZ1#(0)+30 And pZ#(cyc)<blockZ2#(0)-30 
   pFriction(cyc)=pFriction(cyc)+2
   If pFriction(cyc)>35 And HumanClear(cyc,90,15) Then pPlatform(cyc)=2 : pA#(cyc)=90 : ChangeAnim(cyc,30)
  EndIf
  ;south side
  If SatisfiedAngle(RequestAngle#(cyc),0,accessRange) And pZ#(cyc)=<blockZ1#(0) And pX#(cyc)>blockX1#(0)+30 And pX#(cyc)<blockX2#(0)-30
   pFriction(cyc)=pFriction(cyc)+2
   If pFriction(cyc)>35 And HumanClear(cyc,0,15) Then pPlatform(cyc)=3 : pA#(cyc)=0 : ChangeAnim(cyc,30)
  EndIf
  ;west side
  If SatisfiedAngle(RequestAngle#(cyc),270,accessRange) And pX#(cyc)=<blockX1#(0) And pZ#(cyc)>blockZ1#(0)+30 And pZ#(cyc)<blockZ2#(0)-30
   pFriction(cyc)=pFriction(cyc)+2
   If pFriction(cyc)>35 And HumanClear(cyc,270,15) Then pPlatform(cyc)=4 : pA#(cyc)=270 : ChangeAnim(cyc,30)
  EndIf
 EndIf
 ;CLIMB IN FROM APRON
 locked=0
 If matchState=2 And pRole(cyc)=2 Then locked=1
 If locked=0 And pPlatform(cyc)=>1 And pPlatform(cyc)=<4 And pAnim(cyc)<>30 And pAnim(cyc)<>31 And pAnim(cyc)<>32 And pAnim(cyc)<>33
  ;north ropes
  If pPlatform(cyc)=1 And SatisfiedAngle(RequestAngle#(cyc),180,accessRange) And pX#(cyc)>blockX1#(0)+30 And pX#(cyc)<blockX2#(0)-30
   pFriction(cyc)=pFriction(cyc)+2
   If pFriction(cyc)>20 And HumanClear(cyc,180,15) Then pA#(cyc)=180 : ChangeAnim(cyc,31) : ropeAnim(1)=20+RopeSegment(1,pX#(cyc),pZ#(cyc)) : ropeAnimTim(1)=0
  EndIf
  ;east ropes
  If pPlatform(cyc)=2 And SatisfiedAngle(RequestAngle#(cyc),90,accessRange) And pZ#(cyc)>blockZ1#(0)+30 And pZ#(cyc)<blockZ2#(0)-30
   pFriction(cyc)=pFriction(cyc)+2
   If pFriction(cyc)>20 And HumanClear(cyc,90,15) Then pA#(cyc)=90 : ChangeAnim(cyc,31) : ropeAnim(2)=20+RopeSegment(2,pX#(cyc),pZ#(cyc)) : ropeAnimTim(2)=0
  EndIf
  ;south ropes
  If pPlatform(cyc)=3 And SatisfiedAngle(RequestAngle#(cyc),0,accessRange) And pX#(cyc)>blockX1#(0)+30 And pX#(cyc)<blockX2#(0)-30
   pFriction(cyc)=pFriction(cyc)+2
   If pFriction(cyc)>20 And HumanClear(cyc,0,15) Then pA#(cyc)=0 : ChangeAnim(cyc,31) : ropeAnim(3)=20+RopeSegment(3,pX#(cyc),pZ#(cyc)) : ropeAnimTim(3)=0
  EndIf
  ;west ropes
  If pPlatform(cyc)=4 And SatisfiedAngle(RequestAngle#(cyc),270,accessRange) And pZ#(cyc)>blockZ1#(0)+30 And pZ#(cyc)<blockZ2#(0)-30
   pFriction(cyc)=pFriction(cyc)+2
   If pFriction(cyc)>20 And HumanClear(cyc,270,15) Then pA#(cyc)=270 : ChangeAnim(cyc,31) : ropeAnim(4)=20+RopeSegment(4,pX#(cyc),pZ#(cyc)) : ropeAnimTim(4)=0
  EndIf
 EndIf 
 ;CLIMB OUT TO APRON
 locked=0
 If pControl(cyc)=0 And pAgenda(cyc)=2 Then locked=1
 If locked=0 And InsideRing(pX#(cyc),pZ#(cyc),-15) And pY#(cyc)=wStage# And pPlatform(cyc)=0 And pAnim(cyc)<>30 And pAnim(cyc)<>31 And pAnim(cyc)<>32 And pAnim(cyc)<>33
  ;north ropes
  If SatisfiedAngle(RequestAngle#(cyc),0,accessRange) And pX#(cyc)>blockX1#(1)+30 And pX#(cyc)<blockX2#(1)-30 And pZ#(cyc)>blockZ1#(1)-2 And pZ#(cyc)<blockZ1#(1)+2
   pFriction(cyc)=pFriction(cyc)+2
   If pFriction(cyc)>35 And HumanClear(cyc,0,15) Then pPlatform(cyc)=1 : pA#(cyc)=0 : ChangeAnim(cyc,32) : ropeAnim(1)=20+RopeSegment(1,pX#(cyc),pZ#(cyc)) : ropeAnimTim(1)=0
  EndIf
  ;east ropes
  If SatisfiedAngle(RequestAngle#(cyc),270,accessRange) And pX#(cyc)>blockX1#(2)-2 And pX#(cyc)<blockX1#(2)+2 And pZ#(cyc)>blockZ1#(2)+30 And pZ#(cyc)<blockZ2#(2)-30
   pFriction(cyc)=pFriction(cyc)+2
   If pFriction(cyc)>35 And HumanClear(cyc,270,15) Then pPlatform(cyc)=2 : pA#(cyc)=270 : ChangeAnim(cyc,32) : ropeAnim(2)=20+RopeSegment(2,pX#(cyc),pZ#(cyc)) : ropeAnimTim(2)=0
  EndIf
  ;south ropes
  If SatisfiedAngle(RequestAngle#(cyc),180,accessRange) And pX#(cyc)>blockX1#(3)+30 And pX#(cyc)<blockX2#(3)-30 And pZ#(cyc)>blockZ2#(3)-2 And pZ#(cyc)<blockZ2#(3)+2
   pFriction(cyc)=pFriction(cyc)+2
   If pFriction(cyc)>35 And HumanClear(cyc,180,15) Then pPlatform(cyc)=3 : pA#(cyc)=180 : ChangeAnim(cyc,32) : ropeAnim(3)=20+RopeSegment(3,pX#(cyc),pZ#(cyc)) : ropeAnimTim(3)=0
  EndIf
  ;west ropes
  If SatisfiedAngle(RequestAngle#(cyc),90,accessRange) And pX#(cyc)>blockX2#(4)-2 And pX#(cyc)<blockX2#(4)+2 And pZ#(cyc)>blockZ1#(4)+30 And pZ#(cyc)<blockZ2#(4)-30
   pFriction(cyc)=pFriction(cyc)+2
   If pFriction(cyc)>35 And HumanClear(cyc,90,15) Then pPlatform(cyc)=4 : pA#(cyc)=90 : ChangeAnim(cyc,32) : ropeAnim(4)=20+RopeSegment(4,pX#(cyc),pZ#(cyc)) : ropeAnimTim(4)=0
  EndIf 
 EndIf
 ;CLIMB DOWN FROM APRON
 If pPlatform(cyc)=>1 And pPlatform(cyc)=<4 And pAnim(cyc)<>30 And pAnim(cyc)<>31 And pAnim(cyc)<>32 And pAnim(cyc)<>33
  ;north side
  If pPlatform(cyc)=1 And SatisfiedAngle(RequestAngle#(cyc),0,accessRange)
   pFriction(cyc)=pFriction(cyc)+2
   If pFriction(cyc)>20 And HumanClear(cyc,0,15) Then pA#(cyc)=0 : ChangeAnim(cyc,33)
  EndIf
  ;east side
  If pPlatform(cyc)=2 And SatisfiedAngle(RequestAngle#(cyc),270,accessRange)
   pFriction(cyc)=pFriction(cyc)+2
   If pFriction(cyc)>20 And HumanClear(cyc,270,15) Then pA#(cyc)=270 : ChangeAnim(cyc,33)
  EndIf
  ;south side
  If pPlatform(cyc)=3 And SatisfiedAngle(RequestAngle#(cyc),180,accessRange)
   pFriction(cyc)=pFriction(cyc)+2
   If pFriction(cyc)>20 And HumanClear(cyc,180,15) Then pA#(cyc)=180 : ChangeAnim(cyc,33)
  EndIf
  ;west side
  If pPlatform(cyc)=4 And SatisfiedAngle(RequestAngle#(cyc),90,accessRange)
   pFriction(cyc)=pFriction(cyc)+2
   If pFriction(cyc)>20 And HumanClear(cyc,90,15) Then pA#(cyc)=90 : ChangeAnim(cyc,33)
  EndIf
 EndIf
End Function

;PASSAGE CLEAR OF HUMANS?
Function HumanClear(cyc,angle#,range)
 ;prepare probe 
 PositionEntity dummy,pX#(cyc),pY#(cyc),pZ#(cyc)
 RotateEntity dummy,0,angle#,0
 MoveEntity dummy,0,0,range
 checkX#=EntityX(dummy) : checkZ#=EntityZ(dummy)
 ;find conflicts
 clear=1
 For v=1 To no_plays
  If cyc<>v And checkX#>pX#(v)-10 And checkX#<pX#(v)+10 And checkZ#>pZ#(v)-10 And checkZ#<pZ#(v)+10 Then clear=0
 Next
 Return clear
End Function

;PASSAGE CLEAR OF BLOCKS?
Function BlockClear(cyc,angle#,range)
 ;prepare probe 
 PositionEntity dummy,pX#(cyc),pY#(cyc),pZ#(cyc)
 RotateEntity dummy,0,angle#,0
 ;find conflicts
 clear=1
 For depth=1 To 3
  MoveEntity dummy,0,0,range/3
  checkX#=EntityX(dummy) : checkZ#=EntityZ(dummy)
  For v=1 To no_blocks
   If pY#(cyc)=>blockY1#(v) And pY#(cyc)=<blockY2#(v)
    If checkX#=>blockX1#(v) And checkX#=<blockX2#(v) And checkZ#=>blockZ1#(v) And checkZ#=<blockZ2#(v) Then clear=0
   EndIf
  Next
 Next
 ;never clear if beyond ring
 If InsideRing(pX#(cyc),pZ#(cyc),-15) And InsideRing(checkX#,checkZ#,-20)=0 Then clear=0
 Return clear
End Function

;CO-ORDINATES BLOCKED?
Function BlockConflict(x#,y#,z#)
 conflict=0
 For v=0 To 100
  If v>4 And blockType(v)>0
   If x#=>blockX1#(v) And x#=<blockX2#(v) And y#=>blockY1#(v) And y#=<blockY2#(v) And z#=>blockZ1#(v) And z#=<blockZ2#(v) Then conflict=1
  EndIf
 Next
 Return conflict
End Function

;LIMB OVERLAPS WITH BLOCK? (i.e. clipping)
Function LimbBlockConflict(limb)
 conflict=0
 For v=0 To 100
  If blockType(v)>0
   If EntityY(limb,1)=>blockY1#(v) And EntityY(limb,1)=<blockY2#(v)
    If EntityX(limb,1)=>blockX1#(v) And EntityX(limb,1)=<blockX2#(v) And EntityZ(limb,1)=>blockZ1#(v) And EntityZ(limb,1)=<blockZ2#(v)
     conflict=1
    EndIf
   EndIf
  EndIf
 Next
 Return conflict
End Function

;PASSAGE CLEAR FOR REACHING?
Function ReachViable(cyc)
 viable=1 : v=pFoc(cyc)
 move=charPunch(pChar(cyc),GetPunch(cyc))
 ;If v>0 And InProximity(cyc,v,30) And InLine(cyc,p(v),45) And pPlatform(cyc)=0 And pPlatform(v)=0
  ;prepare probe
  ;PositionEntity dummy,pX#(cyc),pY#(cyc),pZ#(cyc)
  ;RotateEntity dummy,0,pA#(cyc),0
  ;range#=(punchRange#(move)+4.0)+(Float#(charHeight(pChar(cyc))-12)/4)
  ;MoveEntity dummy,0,0,range#
  ;If pAnim(v)=>40 And pAnim(v)=<45 Then MoveEntity dummy,0,0,4
  ;checkX#=EntityX(dummy) : checkZ#=EntityZ(dummy)
  ;find block conflicts
  ;For count=1 To no_blocks
   ;If pY#(cyc)>blockY1#(count) And pY#(cyc)<blockY2#(count)
    ;If checkX#>blockX1#(count) And checkX#<blockX2#(count) And checkZ#>blockZ1#(count) And checkZ#<blockZ2#(count) Then viable=0
   ;EndIf
  ;Next
  ;never clear if beyond ring
  ;If InsideRing(pX#(cyc),pZ#(cyc),0) And InsideRing(checkX#,checkZ#,0)=0 Then viable=0
  ;too close to target anyway
  ;range#=punchRange#(move)+(Float#(charHeight(pChar(cyc))-12)/4)
  ;If pAnim(v)=>40 And pAnim(v)=<49 Then range#=range#+1.0
  ;If InProximity(cyc,v,range#) Then viable=0
 ;EndIf
 If v>0 And BlockClear(v,pA#(v),-15)=0
  range#=punchRange#(move)+Float#(charHeight(pChar(cyc))/5)
  If pGloves(cyc)=0 Then range#=range#-(range#/10)
  If pAnim(v)=>40 And pAnim(v)=<49 And pBlockXA#(v)=>0 Then range#=range#+(range#/10)
  If InProximity(cyc,v,range#) Then viable=0
 EndIf
 Return viable
End Function

;CLOSE ENOUGH TO TAKE A SHOT?
Function SwingViable(cyc,v,punch,range)
 value=0
 move=charPunch(pChar(cyc),punch)
 If AttackViable(v)=>1 And AttackViable(v)=<punchHeight(move)
  If punchHeight(move)=1 And GetDistance#(pX#(cyc),pZ#(cyc),pHeadX#(v),pHeadZ#(v))=<charPunchRange(pChar(cyc),punch)+range Then value=1
  If punchHeight(move)=2 And GetDistance#(pX#(cyc),pZ#(cyc),pX#(v),pZ#(v))=<charPunchRange(pChar(cyc),punch)+range Then value=1
 EndIf
 Return value
End Function

;SENSIBLE TO ATTACK?
Function AttackSensible(cyc,v)
 sensible=0
 ;essential requirements
 If v>0 And pTeam(v)<>pTeam(cyc) And AttackViable(v)=1 And pRecovered(v)=1 And pY#(cyc)>pY#(v)-30 And pY#(cyc)<pY#(v)+10 And InProximity(cyc,v,50) And InLine(cyc,p(v),45)
  sensible=1
 EndIf
 ;exceptions
 If pRole(cyc)=1 And pRole(v)=0 And pFoc(v)<>cyc Then sensible=0 ;don't let ref attack boxers
 If pRole(cyc)=1 And pRole(v)=2 And matchState<>2 Then sensible=0 ;don't pester managers if allowed in
 If pRole(v)=1 And pRole(cyc)=0 And (matchState<>4 Or pTeam(matchWinner)=pTeam(cyc)) Then sensible=0 ;don't let boxers attack ref
 Return sensible
End Function

;TOO BUSY TO ENGAGE IN ACTIVITY?
Function RushViable(cyc)
 viable=0
 If pRole(cyc)=0 And matchState=2 And matchCountOuts>0 And InsideRing(pX#(cyc),pZ#(cyc),-15)=0
  If pCount(cyc)=>3 And InsideRing(pX#(cyc),pZ#(cyc),750)=0 Then viable=1
  If pCount(cyc)=>4 And InsideRing(pX#(cyc),pZ#(cyc),600)=0 Then viable=1
  If pCount(cyc)=>5 And InsideRing(pX#(cyc),pZ#(cyc),450)=0 Then viable=1
  If pCount(cyc)=>6 And InsideRing(pX#(cyc),pZ#(cyc),200)=0 Then viable=1
  If pCount(cyc)=>7 And InsideRing(pX#(cyc),pZ#(cyc),50)=0 Then viable=1
  If pCount(cyc)=>8 Then viable=1
 EndIf
 Return viable
End Function

;READY TO REACT?
Function ReactViable(cyc)
 viable=0
 If pAnim(cyc)<20 And pDizzyTim(cyc)=0 Then viable=1 ;moving
 If pAnim(cyc)=40 Or pAnim(cyc)=42 Or pAnim(cyc)=43 Or pAnim(cyc)=45 Then viable=1 ;deliberately blocking
 If pAnim(cyc)=>201 And pAnim(cyc)=<210 Then viable=1 ;punching
 Return viable
End Function

;FIND REFEREE DUTIES
Function RefDuty(cyc) ;1-9=in pursuit, +10=ready to act
 value=0
 If pRole(cyc)=1
  For v=1 To no_plays
   ;KO's and count-out's
   If value<>3 And value<>13 And matchState=2 And CountViable(v) And pCount(v)<10 And pCount(pRival(v))<10
    value=1 : pRefVictim(cyc)=v
    If InProximity(cyc,v,50) Then value=11
    If (InProximity(cyc,v,200) Or InsideRing(pX#(cyc),pZ#(cyc),0)) And InsideRing(pX#(v),pZ#(v),-15)=0 Then value=11
    If InsideRing(pX#(cyc),pZ#(cyc),0) And CountViable(1) And CountViable(2) Then value=11
   EndIf
   ;separate fighters before match
   If matchState=1 And matchEnter=0 And matchTim>100 And pRole(v)=0 And InProximity(v,pRival(v),50)
    value=2 : pRefVictim(cyc)=v
    If ReachedCord(pX#(cyc),pZ#(cyc),GetCentre#(pX#(v),pX#(pRival(v))),GetCentre#(pZ#(v),pZ#(pRival(v))),30) Then value=12
   EndIf
   ;break hugs
   If matchState=2 And pRole(v)=0 And pAnim(v)=150 And pAnimTim(v)>50
    value=2 : pRefVictim(cyc)=v
    If ReachedCord(pX#(cyc),pZ#(cyc),GetCentre#(pX#(v),pX#(pHugging(v))),GetCentre#(pZ#(v),pZ#(pHugging(v))),30) Then value=12
   EndIf
   ;request space during knock-down
   If matchState=2 And pRole(v)=0 And pRecovered(v) And pRecovered(pRival(v))=0 And InProximity(v,pRival(v),30)
    value=3 : pRefVictim(cyc)=v
    If InProximity(cyc,v,30) Then value=13
   EndIf
   ;request space for guy stuck outside
   If matchState=2 And pRole(v)=0 And Grounded(v)=0 And pCount(v)<pCount(pRival(v)) And RushViable(pRival(v)) And InProximity(v,pRival(v),30)
    value=3 : pRefVictim(cyc)=v
    If InProximity(cyc,v,30) Then value=13
   EndIf
   ;chase intruders
   If value=0 And matchState=2 And pRole(v)=>2 And InsideRing(pX#(v),pZ#(v),0) And Grounded(v)=0 Then value=4 : pRefVictim(cyc)=v
  Next
 EndIf
 Return value
End Function

;GET COUNTING SPEED
Function CountSpeed()
 value=150
 If matchCountOuts>0
  If InsideRing(pX#(1),pZ#(1),-15)=0 And CountViable(2)=0 Then value=300
  If InsideRing(pX#(2),pZ#(2),-15)=0 And CountViable(1)=0 Then value=300 
  If InsideRing(pX#(1),pZ#(1),-15)=0 And InsideRing(pX#(2),pZ#(2),-15)=0 Then value=300
 EndIf
 If pCount(1)=0 And pCount(2)=0 Then value=75 
 Return value
End Function

;FIND INTERACTIONS
Function FindInteractions(cyc)
 value=0
 For v=1 To no_plays 
  If InProximity(cyc,v,50)
   ;1. request space
   If pTeam(v)<>pTeam(cyc) And InProximity(cyc,v,20)=0 And InsideRing(pX#(cyc),pZ#(cyc),0) And InsideRing(pX#(v),pZ#(v),0)
    If matchState=2 And pRole(cyc)=<1 And pRole(v)=>2 Then pInteract(cyc)=v : value=1
    If matchState=3 And pRole(cyc)<>1 And pRole(v)<>1 And InProximity(v,pTeam(cyc),30) And pAnim(v)<>36 Then pInteract(cyc)=v : value=1
   EndIf
  EndIf
 Next
 Return value
End Function