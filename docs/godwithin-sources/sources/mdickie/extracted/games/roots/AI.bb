;//////////////////////////////////////////////////////////////////////////////
;-------------------- GRASS ROOTS: ARTIFICIAL INTELLIGENCE --------------------
;//////////////////////////////////////////////////////////////////////////////

;----------------------------------------------------------------
;///////////////////// GET INPUT ////////////////////////////////
;----------------------------------------------------------------
Function GetInput(cyc)
 ;reset commands
 cUp(cyc)=0 : cDown(cyc)=0 : cLeft(cyc)=0 : cRight(cyc)=0
 cShoot(cyc)=0 : cPass(cyc)=0 : cLob(cyc)=0
 ;get keyboard input
 If (pControl(cyc)=1 Or pControl(cyc)=3) And FindOverride(cyc)=0
  If camView=2
   If KeyDown(200) Then cRight(cyc)=1
   If KeyDown(208) Then cLeft(cyc)=1
   If KeyDown(203) Then cUp(cyc)=1
   If KeyDown(205) Then cDown(cyc)=1
  Else
   If KeyDown(200) Then cUp(cyc)=1
   If KeyDown(208) Then cDown(cyc)=1
   If KeyDown(203) Then cLeft(cyc)=1
   If KeyDown(205) Then cRight(cyc)=1
  EndIf
  If KeyDown(keyShoot) Then cShoot(cyc)=1
  If KeyDown(keyPass) Then cPass(cyc)=1
  If KeyDown(keyLob) Then cLob(cyc)=1
 EndIf
 ;get gamepad input
 If (pControl(cyc)=2 Or pControl(cyc)=3) And FindOverride(cyc)=0
  If camView=2
   If JoyYDir()=-1 Then cRight(cyc)=1
   If JoyYDir()=1 Then cLeft(cyc)=1
   If JoyXDir()=-1 Then cUp(cyc)=1
   If JoyXDir()=1 Then cDown(cyc)=1
  Else
   If JoyYDir()=-1 Then cUp(cyc)=1
   If JoyYDir()=1 Then cDown(cyc)=1
   If JoyXDir()=-1 Then cLeft(cyc)=1
   If JoyXDir()=1 Then cRight(cyc)=1
  EndIf
  If JoyDown(buttShoot) Then cShoot(cyc)=1 
  If JoyDown(buttPass) Then cPass(cyc)=1
  If JoyDown(buttLob) Then cLob(cyc)=1
 EndIf
 ;get CPU input
 If pControl(cyc)=0 Or FindOverride(cyc)=1 Then AI(cyc)
 ;declaw prior to kick-off
 If matchState=-1 Or matchState=6
  ready=1
  For v=1 To no_plays
   If v=teamKeeper(pTeam(v)) And ballSpot<>v
    If InsideArea(pX#(v),pZ#(v))<>teamSide(pTeam(v)) Then ready=0
    If matchState=6 And teamSide(pTeam(v))=1 And pX#(v)>pX#(ballSpot)-50 Then ready=0
    If matchState=6 And teamSide(pTeam(v))=2 And pX#(v)<pX#(ballSpot)+50 Then ready=0
   EndIf
  Next
  If ready=0 Or SpotProximity(ballX#,ballZ#,10)=0 Then cShoot(cyc)=0 : cPass(cyc)=0 : cLob(cyc)=0
 EndIf
End Function

;----------------------------------------------------------------
;/////////////// ARTIFICIAL INTELLIGENCE ////////////////////////
;----------------------------------------------------------------
Function AI(cyc)
 ;counters
 pNowhere(cyc)=pNowhere(cyc)-1
 If pNowhere(cyc)<0 Then pNowhere(cyc)=0
 pRelocate(cyc)=pRelocate(cyc)-1
 If pRelocate(cyc)<0 Then pRelocate(cyc)=0
 pSatisfied(cyc)=pSatisfied(cyc)-1
 If pSatisfied(cyc)<0 Then pSatisfied(cyc)=0
 ;control counters
 cUpTim(cyc)=cUpTim(cyc)-1
 If cUpTim(cyc)<0 Then cUpTim(cyc)=0
 cDownTim(cyc)=cDownTim(cyc)-1
 If cDownTim(cyc)<0 Then cDownTim(cyc)=0
 cLeftTim(cyc)=cLeftTim(cyc)-1
 If cLeftTim(cyc)<0 Then cLeftTim(cyc)=0
 cRightTim(cyc)=cRightTim(cyc)-1
 If cRightTim(cyc)<0 Then cRightTim(cyc)=0
 ;FIND AGENDA
 pOldAgenda(cyc)=pAgenda(cyc)
 If pRelocate(cyc)=0
  ;formation by default
  pAgenda(cyc)=1
  ;chase ball
  If LegalMan(cyc) And ballHeld=0 And ballSpot=0
   If cyc<>teamKeeper(pTeam(cyc)) And teamNearest(pTeam(cyc))=cyc
    If teamCount(pTeam(cyc))>1 Or ballOldPossess=0 Or (ballOldPossess>0 And cyc=NearestEnemy(ballOldPossess)) Then pAgenda(cyc)=2
    If teamCount(pTeam(cyc))=1 And cyc<>NearestToBall(1) And cyc<>NearestToBall(2) Then pAgenda(cyc)=1
   EndIf
   If cyc<>teamKeeper(pTeam(cyc)) And ballOldPossess=0 And cyc=NearestPlayer(teamNearest(pTeam(cyc)))
    If BallProximity(teamNearest(pTeam(cyc)),50,0)=0 And PlayerProximity(cyc,teamNearest(pTeam(cyc)),50,0)=0 Then pAgenda(cyc)=2
    If pAnim(teamNearest(pTeam(cyc)))=>20 Then pAgenda(cyc)=2
   EndIf
   If cyc=teamKeeper(pTeam(cyc)) And InsideArea(ballX#,ballZ#)=teamSide(pTeam(cyc)) And pTeam(ballOldPossess)<>pTeam(cyc)
    If Isolated(ballOldPossess,50) Or PlayerProximity(cyc,ballOldPossess,100,0) Or ballOldPossess=0 Then pAgenda(cyc)=2
   EndIf
  EndIf
  ;pursue spot kick
  excused=0
  If matchState=>1 And matchState=<2 And cyc=teamKeeper(pTeam(cyc)) And ballHeld=cyc Then excused=1
  If matchState<>0 And LegalMan(cyc) And excused=0 Then pAgenda(cyc)=2
  ;run with ball
  If ballOldPossess=cyc And ballSpot=0 And (BallProximity(cyc,8,1) Or pOldAgenda(cyc)=0 Or ballHeld=cyc)
   pAgenda(cyc)=0
   If Isolated(cyc,50)=0 And pSatisfied(cyc)>0 Then pNowhere(cyc)=99
  EndIf
 EndIf
 ;rethink if getting nowhere
 If pNowhere(cyc)>30 And pAgenda(cyc)>0
  If pSubX#(cyc)=9999 And pSubZ#(cyc)=9999
   Repeat
    pSubX#(cyc)=pX#(cyc)+Rnd(-100,100) : pSubZ#(cyc)=pZ#(cyc)+Rnd(-100,100)
   Until InsidePitch(pSubX#(cyc),pSubZ#(cyc)) Or InsidePitch(pX#(cyc),pZ#(cyc))=0 Or matchState<>0 Or cyc<>teamKeeper(pTeam(cyc))
  Else
   Repeat
    pTX#(cyc)=pX#(cyc)+Rnd(-100,100) : pTZ#(cyc)=pZ#(cyc)+Rnd(-100,100)
   Until InsidePitch(pTX#(cyc),pTZ#(cyc)) Or InsidePitch(pX#(cyc),pZ#(cyc))=0 Or matchState<>0 Or cyc<>teamKeeper(pTeam(cyc))
   pSubX#(cyc)=9999 : pSubZ#(cyc)=9999
  EndIf
  If pAgenda(cyc)=2 And BallProximity(cyc,50,0) Then cShoot(cyc)=1
  randy=Rnd(0,3)
  If randy=0 And Isolated(cyc,20)=0 And pAnim(cyc)=<2 Then ChangeAnim(cyc,25)
  pAgenda(cyc)=-1 : pNowhere(cyc)=0
  pSatisfied(cyc)=0 : pRelocate(cyc)=50
 EndIf
 ;OBEY AGENDA
 ;run with ball
 If pAgenda(cyc)=0
  randy=Rnd(0,250)
  If randy=0 Or pNowhere(cyc)>30 Or pAgenda(cyc)<>pOldAgenda(cyc) ;explore immediate area
   If InsidePitch(pX#(cyc),pZ#(cyc))
    Repeat
     If teamSide(pTeam(cyc))=1 Then pTX#(cyc)=pX#(cyc)+Rnd(-100,300)
     If teamSide(pTeam(cyc))=2 Then pTX#(cyc)=pX#(cyc)+Rnd(-300,100)
     pTZ#(cyc)=pZ#(cyc)+Rnd(-100,100) 
    Until InsidePitch(pTX#(cyc),pTZ#(cyc)) 
   Else
    pTX#(cyc)=Rnd(wPitchX1#,wPitchX2#)
    pTZ#(cyc)=Rnd(wPitchZ1#,wPitchZ2#)
    If cyc=teamKeeper(pTeam(cyc)) Then pTZ#(cyc)=wGoalZ#
   EndIf
   If teamSide(pTeam(cyc))=1 And pX#(cyc)>wPitchX2#-PercentOf#(wPitchLength#,20.0) Then randy=1
   If teamSide(pTeam(cyc))=2 And pX#(cyc)<wPitchX1#+PercentOf#(wPitchLength#,20.0) Then randy=1
   If pNowhere(cyc)>30 Then pSubX#(cyc)=9999 : pSubZ#(cyc)=9999
   pNowhere(cyc)=0
  EndIf
  If randy=1 ;head for goal
   Repeat
    pTX#(cyc)=Rnd(wPitchX1#,wPitchX2#)
    pTZ#(cyc)=Rnd(wPitchZ1#,wPitchZ2#)
   Until InsideArea(pTX#(cyc),pTZ#(cyc))=teamRival(pTeam(cyc))
   pNowhere(cyc)=0
  EndIf
  If ballHeld=cyc And cyc=teamKeeper(pTeam(cyc)) ;keepers stay in area
   While InsideArea(pTX#(cyc),pTZ#(cyc))<>teamSide(pTeam(cyc))
    pTX#(cyc)=Rnd(wPitchX1#,wPitchX2#)
    pTZ#(cyc)=Rnd(wPitchZ1#,wPitchZ2#)
   Wend
  EndIf
  If pTX#(cyc)<wPitchX1#+20 Then pTX#(cyc)=wPitchX1#+20
  If pTX#(cyc)>wPitchX2#-20 Then pTX#(cyc)=wPitchX2#-20
  If pTZ#(cyc)<wPitchZ1#+20 Then pTZ#(cyc)=wPitchZ1#+20
  If pTZ#(cyc)>wPitchZ2#-20 Then pTZ#(cyc)=wPitchZ2#-20
  pFollow(cyc)=2
 EndIf
 ;formation position
 If pAgenda(cyc)=1
  randy=Rnd(0,250)
  If matchState=99 And pTeam(cyc)=matchWinner Then randy=Rnd(0,500)
  If matchState=99 And pTeam(cyc)<>matchWinner Then randy=Rnd(0,1000)
  If matchType=5 Then randy=Rnd(0,1000) 
  If randy=0 Or pAgenda(cyc)<>pOldAgenda(cyc) Or ballChangePossess=1 ;honour formation
   attack=0
   If ballOldPossess>0 And pTeam(ballOldPossess)=pTeam(cyc) Then attack=1
   If pTeam(ballLastPossess)=pTeam(cyc) And InsideSide(ballX#)=teamRival(pTeam(cyc)) Then attack=1
   If InsideArea(ballX#,ballZ#)=teamRival(pTeam(cyc)) And (pTeam(ballOldPossess)=pTeam(cyc) Or ballOldPossess=0) Then attack=1
   If InsideArea(ballX#,ballZ#)=pTeam(cyc) And pTeam(ballOldPossess)<>pTeam(cyc) Then attack=0
   If matchState=-1 Then attack=0 
   If attack=1
    pTX#(cyc)=wPitchX1#+((wPitchLength#/100)*teamAttackX#(pTeam(cyc),pPosition(cyc)))
    pTZ#(cyc)=wPitchZ1#+((wPitchWidth#/100)*teamAttackZ#(pTeam(cyc),pPosition(cyc)))
   Else
    pTX#(cyc)=wPitchX1#+((wPitchLength#/100)*teamDefendX#(pTeam(cyc),pPosition(cyc)))
    pTZ#(cyc)=wPitchZ1#+((wPitchWidth#/100)*teamDefendZ#(pTeam(cyc),pPosition(cyc)))
   EndIf
   its=0
   Repeat
    If cyc=teamKeeper(pTeam(cyc)) Then pTX#(cyc)=pTX#(cyc)+Rnd(-30,30) : pTZ#(cyc)=pTZ#(cyc)+Rnd(-30,30) 
    If cyc<>teamKeeper(pTeam(cyc)) Then pTX#(cyc)=pTX#(cyc)+Rnd(-60,60) : pTZ#(cyc)=pTZ#(cyc)+Rnd(-60,60)
    its=its+1 
   Until InsidePitch(pTX#(cyc),pTZ#(cyc)) Or its>10
   If matchType=>2 And matchType=<4 And cyc<>teamKeeper(pTeam(cyc)) ;one goal variation
    randy=Rnd(1,2)
    Repeat 
     pTX#(cyc)=Rnd(wPitchX1#,wPitchX2#)
     pTZ#(cyc)=Rnd(wPitchZ1#,wPitchZ2#)
    Until (randy=<1 And InsideSide(pTX#(cyc))=teamRival(pTeam(cyc))) Or (randy=2 And InsideArea(pTX#(cyc),pTZ#(cyc))=teamRival(pTeam(cyc)))
   EndIf
   If matchType=5 And matchState=6 ;penalty shoot-out variation
    Repeat 
     pTX#(cyc)=Rnd(wPitchX1#,wPitchX2#)
     pTZ#(cyc)=Rnd(wPitchZ1#,wPitchZ2#)
    Until InsideSide(pTX#(cyc))=teamRival(ballTeam) And InsideArea(pTX#(cyc),pTZ#(cyc))<>teamRival(ballTeam)
   EndIf
   If matchState=99 And pTeam(cyc)=matchWinner ;end celebration
    pTX#(cyc)=Rnd(wPitchX1#,wPitchX2#)
    pTZ#(cyc)=Rnd(wPitchZ1#,wPitchZ2#)
   EndIf
  EndIf
  If matchType=1 And cyc=LeadingMan(pTeam(cyc),-1) ;mark leading enemy
   enemy=LeadingMan(teamRival(pTeam(cyc)),0)
   If enemy=teamNearest(pTeam(enemy)) And enemy<>ballSpot
    If teamSide(pTeam(cyc))=1 And pX#(cyc)>pX#(enemy) Then pTX#(cyc)=pX#(enemy)
    If teamSide(pTeam(cyc))=2 And pX#(cyc)<pX#(enemy) Then pTX#(cyc)=pX#(enemy)
   EndIf
  EndIf
  If FindCross(ballOldPossess)>0 And cyc=NearestPlayer(ballOldPossess) ;prepare for cross
   While InsideArea(pTX#(cyc),pTZ#(cyc))<>teamRival(pTeam(cyc))
    pTX#(cyc)=Rnd(wPitchX1#,wPitchX2#)
    pTZ#(cyc)=Rnd(wPitchZ1#,wPitchZ2#)
   Wend
  EndIf
  If cyc=teamKeeper(pTeam(cyc)) ;keeper perspective
   If matchState=0
    factor#=GetDiff#(wPitchZ1#,ballZ#)/wPitchWidth#
    pTZ#(cyc)=(wGoalZ#-wGoalWidth#)+((wGoalWidth#*2)*factor#)
   Else
    pTZ#(cyc)=wGoalZ#
   EndIf
   If InsideArea(pX#(cyc),pZ#(cyc))=teamSide(pTeam(cyc))
    If teamSide(pTeam(cyc))=1 And pX#(cyc)>ballX#-100 Then pTX#(cyc)=ballX#-100
    If teamSide(pTeam(cyc))=2 And pX#(cyc)<ballX#+100 Then pTX#(cyc)=ballX#+100
   EndIf
   If ballY#+ballGravity#>pY#(cyc)+30 Or pAnim(ballLastPossess)=32
    If teamSide(pTeam(cyc))=1 Then pTX#(cyc)=wPitchX1#
    If teamSide(pTeam(cyc))=2 Then pTX#(cyc)=wPitchX2#
   EndIf
   If matchState=6 Or matchState=-1
    If teamSide(pTeam(cyc))=1 Then pTX#(cyc)=wPitchX1#+5
    If teamSide(pTeam(cyc))=2 Then pTX#(cyc)=wPitchX2#-5
   EndIf
   If wNet=0 Then buffer=10 Else buffer=5
   If pTX#(cyc)<wPitchX1#+buffer Then pTX#(cyc)=wPitchX1#+buffer
   If pTX#(cyc)>wPitchX2#-buffer Then pTX#(cyc)=wPitchX2#-buffer
  EndIf
  If matchState=3 Or (matchState=5 And InsideSide(ballX#)=teamRival(pTeam(cyc))) ;attend spot kick
   If pTeam(cyc)=ballTeam And cyc<>ballSpot And cyc<>teamKeeper(pTeam(cyc)) And (cyc<>LeadingMan(pTeam(cyc),-1) Or teamCount(pTeam(cyc))=<3) 
    While InsideArea(pTX#(cyc),pTZ#(cyc))<>teamRival(pTeam(cyc))
     pTX#(cyc)=Rnd(wPitchX1#,wPitchX2#)
     pTZ#(cyc)=Rnd(wPitchZ1#,wPitchZ2#)
    Wend
   EndIf
  EndIf
  If matchState=3 Or (matchState=5 And InsideSide(ballX#)=teamRival(pTeam(ballSpot))) ;defend spot kick
   If pTeam(cyc)<>ballTeam And (cyc<>LeadingMan(pTeam(cyc),0) Or teamCount(pTeam(cyc))=<3) 
    While InsideArea(pTX#(cyc),pTZ#(cyc))<>teamRival(pTeam(ballSpot))
     pTX#(cyc)=Rnd(wPitchX1#,wPitchX2#)
     pTZ#(cyc)=Rnd(wPitchZ1#,wPitchZ2#)
    Wend
   EndIf
  EndIf
  If ballHeld>0 And ballHeld=teamKeeper(pTeam(ballHeld)) And pTeam(cyc)<>pTeam(ballHeld) ;evacuate area for goal kicks
   While InsideArea(pTX#(cyc),pTZ#(cyc))=teamSide(pTeam(ballHeld))
    pTX#(cyc)=Rnd(wPitchX1#,wPitchX2#)
    pTZ#(cyc)=Rnd(wPitchZ1#,wPitchZ2#)
   Wend
  EndIf
  If matchState=6 And cyc<>ballSpot And cyc<>teamKeeper(pTeam(cyc)) ;evacuate area for penalties
   While InsideArea(pTX#(cyc),pTZ#(cyc))=teamRival(ballTeam)
    pTX#(cyc)=Rnd(wPitchX1#,wPitchX2#)
    pTZ#(cyc)=Rnd(wPitchZ1#,wPitchZ2#)
   Wend
  EndIf
  If matchType=>2 And matchType=<4 And cyc<>teamKeeper(pTeam(cyc)) ;stay in side for one goal
   While InsideSide(pTX#(cyc))<>teamRival(pTeam(cyc))
    pTX#(cyc)=Rnd(wPitchX1#,wPitchX2#)
    pTZ#(cyc)=Rnd(wPitchZ1#,wPitchZ2#)
   Wend
  EndIf
  If matchState=4 And cyc=NearestPlayer(ballSpot) And cyc<>teamKeeper(pTeam(cyc)) ;attend throw in
   If SpotProximity(pX#(ballSpot),pZ#(ballSpot),10) 
    ResetDummy(ballSpot)
    MoveEntity dummy,0,0,100
    pTX#(cyc)=EntityX(dummy) : pTZ#(cyc)=EntityZ(dummy)
   EndIf
  EndIf
  If matchState=-1 And cyc=NearestPlayer(ballSpot) And SpotProximity(pX#(ballSpot),pZ#(ballSpot),20) ;attend kick off
   pTX#(cyc)=ballSpotX#
   If pZ#(ballSpot)<ballSpotZ# Then pTZ#(cyc)=ballSpotZ#+20 Else pTZ#(cyc)=ballSpotZ#-20
  EndIf
  If ballSpot>0 And pTeam(cyc)<>pTeam(ballSpot) And BallProximity(cyc,50,0) And pRelocate(cyc)=0 ;don't pester spot kick
   pTX#(cyc)=Rnd(wPitchX1#,wPitchX2#)
   pTZ#(cyc)=Rnd(wPitchZ1#,wPitchZ2#)
   pRelocate(cyc)=100
  EndIf
  If matchState=-1 And cyc<>teamKeeper(pTeam(cyc)) ;kick-off limits
   If teamSide(pTeam(cyc))=1 And pTX#(cyc)>wGoalX# Then pTX#(cyc)=wGoalX#
   If teamSide(pTeam(cyc))=2 And pTX#(cyc)<wGoalX# Then pTX#(cyc)=wGoalX#
  EndIf
  If pTX#(cyc)<wPitchX1#+5 Then pTX#(cyc)=wPitchX1#+5
  If pTX#(cyc)>wPitchX2#-5 Then pTX#(cyc)=wPitchX2#-5
  If pTZ#(cyc)<wPitchZ1#+5 Then pTZ#(cyc)=wPitchZ1#+5
  If pTZ#(cyc)>wPitchZ2#-5 Then pTZ#(cyc)=wPitchZ2#-5 
  pFollow(cyc)=2
 EndIf
 ;chase ball
 If pAgenda(cyc)=2
  pTX#(cyc)=ballX# : pTZ#(cyc)=ballZ#
  If cyc=teamKeeper(pTeam(cyc)) And ballOldPossess>0 And pTeam(cyc)<>pTeam(ballOldPossess) ;precede dribbler
   If teamSide(pTeam(cyc))=1 And pTX#(cyc)>pX#(ballOldPossess)-50 Then pTX#(cyc)=pX#(ballOldPossess)-50
   If teamSide(pTeam(cyc))=2 And pTX#(cyc)<pX#(ballOldPossess)+50 Then pTX#(cyc)=pX#(ballOldPossess)+50
   If pTX#(cyc)<wPitchX1# Then pTX#(cyc)=wPitchX1#
   If pTX#(cyc)>wPitchX2# Then pTX#(cyc)=wPitchX2#
  EndIf
  If LegalMan(cyc) And (ballHeld=cyc Or SpotProximity(ballX#,ballZ#,10))
   If matchState=3 ;corner kick stance
    If InsideSide(ballX#)=1 Then pTX#(cyc)=ballSpotX#-2 Else pTX#(cyc)=ballSpotX#+2
    If ballZ#<wGoalZ# Then pTZ#(cyc)=ballSpotZ#-10 Else pTZ#(cyc)=ballSpotZ#+10
    If pZ#(cyc)>wGoalZ#-70 And pZ#(cyc)<wGoalZ#+70
     If pTX#(cyc)<wPitchX1# Then pTX#(cyc)=wPitchX1#+10
     If pTX#(cyc)>wPitchX2# Then pTX#(cyc)=wPitchX2#-10
    EndIf
   EndIf
   If matchState=4 Then pTX#(cyc)=ballSpotX# : pTZ#(cyc)=ballSpotZ# ;throw in stance
   If matchState=>5 ;free kick stance
    If teamSide(pTeam(cyc))=1 Then PositionEntity dummy,wPitchX2#,pY#(cyc),ballGoalZ#
    If teamSide(pTeam(cyc))=2 Then PositionEntity dummy,wPitchX1#,pY#(cyc),ballGoalZ#
    PointEntity ball,dummy
    RotateEntity dummy,0,EntityYaw(ball),0
    PositionEntity dummy,ballSpotX#,pY#(cyc),ballSpotZ#
    MoveEntity dummy,0,0,-15
    pTX#(cyc)=EntityX(dummy) : pTZ#(cyc)=EntityZ(dummy)
    ;If teamSide(pTeam(cyc))=1 Then pTX#(cyc)=ballSpotX#-10 Else pTX#(cyc)=ballSpotX#+10
    ;pTZ#(cyc)=ballSpotZ#
   EndIf
   If matchState=-1 ;kick off stance
    pTX#(cyc)=ballSpotX#
    If teamDefendZ#(pTeam(cyc),pPosition(cyc))=>50 Then pTZ#(cyc)=ballSpotZ#+10 Else pTZ#(cyc)=ballSpotZ#-10
   EndIf
  EndIf
  pFollow(cyc)=2
 EndIf
 ;CONSIDER SUB-ROUTES
 ;reset satisified
 If Reached(pX#(cyc),pSubX#(cyc),2) Then pSubX#(cyc)=9999
 If Reached(pZ#(cyc),pSubZ#(cyc),2) Then pSubZ#(cyc)=9999 
 If pSubX#(cyc)=9999 And pSubZ#(cyc)=9999 And wNet>0
  ;get behind goals
  If (InsidePitch(pX#(cyc),pZ#(cyc)) Or InsideNet(pX#(cyc),pZ#(cyc))>0) And pX#(cyc)>wPitchX1#-50 And pX#(cyc)<wPitchX2#+50
   If (pTX#(cyc)<wPitchX1#-60 Or pTX#(cyc)>wPitchX2#+60) And pTZ#(cyc)>wGoalZ#-80 And pTZ#(cyc)<wGoalZ#+80
    If pZ#(cyc)<wGoalZ# Then pSubZ#(cyc)=wGoalZ#-80
    If pZ#(cyc)>wGoalZ# Then pSubZ#(cyc)=wGoalZ#+80
   EndIf
   If InsidePitch(pTX#(cyc),pTZ#(cyc))=0 And InsideNet(pTX#(cyc),pTZ#(cyc))=0
    If InsideNet(pX#(cyc),pZ#(cyc))=1 Then pSubX#(cyc)=wPitchX1#+10
    If InsideNet(pX#(cyc),pZ#(cyc))=2 Then pSubX#(cyc)=wPitchX2#-10
   EndIf
  EndIf
  ;get out from behind goals
  If (pX#(cyc)<wPitchX1#-50 Or pX#(cyc)>wPitchX2#+50) And pZ#(cyc)>wGoalZ#-80 And pZ#(cyc)<wGoalZ#+80
   If InsidePitch(pTX#(cyc),pTZ#(cyc)) Or InsideNet(pTX#(cyc),pTZ#(cyc))>0
    If pZ#(cyc)<wGoalZ# Then pSubZ#(cyc)=wGoalZ#-80
    If pZ#(cyc)>wGoalZ# Then pSubZ#(cyc)=wGoalZ#+80
    If InsideNet(pTX#(cyc),pTZ#(cyc))=1 Then pSubX#(cyc)=wPitchX1#+10
    If InsideNet(pTX#(cyc),pTZ#(cyc))=2 Then pSubX#(cyc)=wPitchX2#-10
   EndIf
  EndIf
  ;get inside goal from sides
  If pZ#(cyc)<wGoalZ#-70 Or pZ#(cyc)>wGoalZ#+70
   If InsideNet(pTX#(cyc),pTZ#(cyc))=1 And InsideNet(pX#(cyc),pZ#(cyc))<>1
    If pX#(cyc)<wPitchX1#+10 Then pSubX#(cyc)=wPitchX1#+10
   EndIf
   If InsideNet(pTX#(cyc),pTZ#(cyc))=2 And InsideNet(pX#(cyc),pZ#(cyc))<>2
    If pX#(cyc)>wPitchX2#-10 Then pSubX#(cyc)=wPitchX2#-10
   EndIf
  EndIf
  ;get from one side of the goal to the other
  If (pZ#(cyc)>wGoalZ#+70 And pTZ#(cyc)<wGoalZ#-70) Or (pZ#(cyc)<wGoalZ#-70 And pTZ#(cyc)>wGoalZ#+70) 
   If pX#(cyc)>wPitchX1#-60 And pX#(cyc)<wPitchX1# Then pSubX#(cyc)=wPitchX1#+10
   If pX#(cyc)>wPitchX2# And pX#(cyc)<wPitchX2#+60 Then pSubX#(cyc)=wPitchX2#-10
  EndIf
 EndIf
 ;EXECUTE AGENDA
 ;determine values
 pActX#(cyc)=pTX#(cyc) : pActZ#(cyc)=pTZ#(cyc)
 If pSubX#(cyc)<>9999 Then pActX#(cyc)=pSubX#(cyc) : pFollow(cyc)=2
 If pSubZ#(cyc)<>9999 Then pActZ#(cyc)=pSubZ#(cyc) : pFollow(cyc)=2 
 ;move to target location
 If Reached(pX#(cyc),pActX#(cyc),pFollow(cyc))=0 And pSatisfied(cyc)=0
  If pX#(cyc)>pActX#(cyc) And cRightTim(cyc)=0 Then cLeft(cyc)=1 : cLeftTim(cyc)=10
  If pX#(cyc)<pActX#(cyc) And cLeftTim(cyc)=0 Then cRight(cyc)=1 : cRightTim(cyc)=10
 EndIf
 If Reached(pZ#(cyc),pActZ#(cyc),pFollow(cyc))=0 And pSatisfied(cyc)=0
  If pZ#(cyc)>pActZ#(cyc) And cUpTim(cyc)=0 Then cDown(cyc)=1 : cDownTim(cyc)=10
  If pZ#(cyc)<pActZ#(cyc) And cDownTim(cyc)=0 Then cUp(cyc)=1 : cUpTim(cyc)=10
 EndIf
 ;consider satisfied?
 If Reached(pX#(cyc),pActX#(cyc),pFollow(cyc)) And Reached(pZ#(cyc),pActZ#(cyc),pFollow(cyc))
  pSubX#(cyc)=9999 : pSubZ#(cyc)=9999
  pSatisfied(cyc)=20
  If cyc=teamKeeper(pTeam(cyc)) And pAgenda(cyc)=1 Then pSatisfied(cyc)=pSatisfied(cyc)*2
 EndIf
 ;OUTFIELD PLAY
 If ballPossess=cyc Or FindVolley(cyc)>0 Or (ballSpot=cyc And BallProximity(cyc,30,0))
  ;standard chances
  randy=Rnd(0,800) 
  If Isolated(cyc,15)=0 Or ballHeld=cyc Or (ballSpot=cyc And ballSpotTim>500) Then randy=Rnd(0,400)
  ;keeper logic
  If cyc=teamKeeper(pTeam(cyc))
   If matchState=0 And InsideArea(pX#(cyc),pZ#(cyc))<>teamSide(pTeam(cyc)) Then randy=2
   If ballHeld=cyc And randy=>7 And randy=<8 Then randy=0
   If Isolated(cyc,100)=0 Then randy=99
  EndIf
  ;ideal shots
  If matchState=0 And matchMins=0 And matchSecs<10 Then randy=Rnd(-20,0)
  If ballSpot=cyc And ballSpotTim>1000 Then randy=Rnd(-20,0)
  If FindCross(cyc)>0 And randy=>9 And randy=<10 Then randy=8
  If matchState=5 And ballSpot=cyc And InsideSide(ballX#)=teamRival(pTeam(cyc))
   If randy=>9 And randy=<10 Then randy=0
  EndIf
  If (cyc=LeadingMan(pTeam(cyc),0) And matchState<>3) Or (ballSpot=cyc And matchState=6) 
   randy=Rnd(-200,0)
   If Isolated(cyc,20)=0 Then randy=Rnd(-100,0)
  EndIf
  k=0
  For v=1 To no_teams
   If v<>pTeam(cyc) And teamKeeper(v)>0 Then k=teamKeeper(v)
  Next
  If k>0
   If InsideArea(pX#(cyc),pZ#(cyc))=teamRival(pTeam(cyc)) Or InsideArea(pX#(k),pZ#(k))<>teamSide(pTeam(k)) Or pAnim(k)=>20
    randy=Rnd(-20,0)
   EndIf
   If PlayerProximity(cyc,k,75,0) Then randy=0
  EndIf
  ;delay decision
  If matchState=-1 And ballSpot=cyc And PlayerProximity(cyc,NearestPlayer(cyc),50,0)=0 Then randy=99
  If ballSpot=cyc And (Isolated(cyc,50)=0 Or ballSpotTim<200) Then randy=99
  If matchState=4 And ThrowViable(cyc)=0 Then randy=99
  If randy=<1 And matchState=0 And (ballZ#<wGoalZ#-80 Or ballZ#>wGoalZ#+80)
   If ballX#<wPitchX1#+20 Or ballX#>wPitchX2#-20 Then randy=99
  EndIf
  If ballHeld=cyc And matchState<>4 And (ballX#<wPitchX1# Or ballX#>wPitchX2#) Then randy=99
  ;check penalty box is clear
  If matchState=6
   For v=1 To no_plays
    If v<>ballSpot And v<>teamKeeper(pTeam(v)) 
     If InsideArea(pX#(v),pZ#(v))=teamRival(ballTeam) Then randy=99
    EndIf
   Next
  EndIf
  ;shoot
  If randy=>0 And randy=<1 Then cShoot(cyc)=1 : pChargeTarget#(cyc)=Rnd(PredictPower#(cyc,0),6.0)
  ;passing
  open=1 : nearest=NearestPlayer(cyc) : threat=NearestEnemy(cyc)
  If nearest=teamKeeper(pTeam(cyc)) Or Isolated(nearest,30)=0 Or PlayerProximity(cyc,nearest,75,0) Then open=0
  If InsideArea(pX#(nearest),pZ#(nearest))=teamSide(pTeam(cyc)) Then open=0 
  If teamCount(pTeam(cyc))=<1 And cyc<>teamKeeper(pTeam(cyc)) Then open=0
  If cyc=teamKeeper(pTeam(cyc))
   If GetDistance#(pX#(cyc),pZ#(cyc),pX#(threat),pZ#(threat))<GetDistance#(pX#(cyc),pZ#(cyc),pX#(nearest),pZ#(nearest)) Then open=0
  EndIf
  If randy=>5 And randy=<7
   If teamSide(pTeam(cyc))=1 And pX#(nearest)<pX#(cyc) Then open=0
   If teamSide(pTeam(cyc))=2 And pX#(nearest)>pX#(cyc) Then open=0
  EndIf
  If cyc=teamKeeper(pTeam(cyc)) And matchType=>2 And matchType=<4 And Isolated(cyc,50) Then open=1
  If open=1 Or matchState=-1 Or matchState=3 Or matchState=4
   If randy=>2 And randy=<6 Then cPass(cyc)=1 : pChargeTarget#(cyc)=PredictPower#(cyc,1) ;pass
   If randy=>7 And randy=<8 Then cLob(cyc)=1 : pChargeTarget#(cyc)=PredictPower#(cyc,2) ;lob
  EndIf
  ;random tricks
  If matchState=0
   randy=Rnd(0,2000)
   If randy=<1 Then cShoot(cyc)=0 : cPass(cyc)=1 : cLob(cyc)=1 ;flick up
   If randy=2 And BallProximity(cyc,6,1) Then cShoot(cyc)=1 : cPass(cyc)=1 : cLob(cyc)=0 ;crossover
  EndIf
 EndIf
 ;TACKLING
 If ballOldPossess>0 And pTeam(ballOldPossess)<>pTeam(cyc)
  randy=Rnd(0,100)
  If PlayerRange(ballOldPossess,cyc,15) Then randy=Rnd(0,50)
  If randy=<2 And BallProximity(cyc,20,1) Then cPass(cyc)=1 : cShoot(cyc)=0 ;soft tackle
  If (randy=2 And BallProximity(cyc,20,1)=0) Or randy=3 
   If BallProximity(cyc,30,1) Then cShoot(cyc)=1 : cPass(cyc)=0 ;hard tackle
  EndIf
  If (randy=4 And matchFouls=0) Or (randy=5 And matchFouls=<1)
   If BallProximity(cyc,20,1) Then cShoot(cyc)=1 : cPass(cyc)=1 ;frustrated push
  EndIf
 EndIf
 ;unprovoked violence
 randy=Rnd(0,400)
 If matchFouls=0 Then randy=Rnd(0,200)
 If randy=0 And matchFouls=<1 And ballOldPossess<>cyc
  If PlayerProximity(cyc,NearestEnemy(cyc),20,1) Then cShoot(cyc)=1 : cPass(cyc)=1 ;unprovoked push
 EndIf
End Function

;----------------------------------------------------------------
;////////////////// TRANSLATE INPUT /////////////////////////////
;----------------------------------------------------------------
Function TranslateInput(cyc)
 ;MOVEMENT
 ;pre-empt throw-in's
 thrower=0
 If ballHeld=cyc And matchState=4 And SpotProximity(pX#(cyc),pZ#(cyc),10) Then thrower=1
 ;change state
 If pAnim(cyc)=<1 And thrower=0
  If DirPressed(cyc)=1 Then ChangeAnim(cyc,2)
 EndIf
 ;GOALKEEPING
 If LegalMan(cyc) And pAnim(cyc)=<2 And cyc=teamKeeper(pTeam(cyc)) And ballSpot=0
  ;acquire ball
  If ballHeld=0 And (InsideArea(ballX#,ballZ#)=teamSide(pTeam(cyc)) Or matchState<>0)
   If cLob(cyc)=1 Then ChangeAnim(cyc,50) ;manual pick up
   If BallProximity(cyc,15,0) And ballY#<pY#(cyc)+10
    If Isolated(cyc,50)=0 Or ballLastPossess<>cyc Or ballReturn=0 Or pControl(cyc)=0 Then ChangeAnim(cyc,50) ;automatic pick up
    If ballZ#>wGoalZ#-70 And ballZ#<wGoalZ#+70 And (ballX#<wPitchX1#+25 Or ballX#>wPitchX2#-25) Then ChangeAnim(cyc,50) ;goal line pick up 
   EndIf
  EndIf
  ;release ball
  If ballHeld=cyc And ballReturn=1
   If cLob(cyc)=1 Then ChangeAnim(cyc,51) ;manual drop
   If InsidePitch(ballX#,ballZ#) And InsideArea(ballX#,ballZ#)<>teamSide(pTeam(cyc)) Then ChangeAnim(cyc,51) ;automatic drop
   If ballHeldTim>500 And matchState=0 Then cShoot(cyc)=1 : pChargeTarget#(cyc)=Rnd(PredictPower#(cyc,0),6.0)
   If cShoot(cyc)=1 Then ChangeAnim(cyc,52) ;kick out of hands
   help=0
   If pControl(cyc)=0 Or optPassAssist=2 Then help=1
   If pControl(cyc)>0 And optPassAssist=>1 And DirPressed(cyc)=0 Then help=1
   If cPass(cyc)=1 And help=0 Then ChangeAnim(cyc,53) ;roll out of hands (manual)
   If cPass(cyc)=1 And help=1 Then ChangeAnim(cyc,54) ;roll out of hands (automated) 
  EndIf
  ;keeper dives
  If pControl(cyc)=0 Or ActionPressed(cyc)
   FindGoalkeeping(cyc)
  EndIf
 EndIf
 ;force drop if not legal
 If ballHeld=cyc And ballSpot>0 And cyc<>ballSpot And pAnim(cyc)=<2
  If matchType<>5 Then ChangeAnim(cyc,51)
  If matchType=5 Then ChangeAnim(cyc,52) : pChargeTarget#(cyc)=Rnd(PredictPower#(cyc,0),6.0)
 EndIf
 If ballHeld=cyc And matchState=0 And cyc<>teamKeeper(pTeam(cyc)) And pAnim(cyc)=<2 Then ChangeAnim(cyc,51)
 ;SPOT KICKS
 If (matchState=-1 Or matchState=>3) And LegalMan(cyc) And pAnim(cyc)=<2
  ;pick up ball
  If ballHeld=0 And BallProximity(cyc,20,0) And (SpotProximity(ballX#,ballZ#,10)=0 Or matchState=4) And ballY#<pY#(cyc)+10
   ChangeAnim(cyc,50) 
  EndIf
  ;place ball
  If matchState<>4 And ballHeld=cyc And Reached(pX#(cyc),pTX#(cyc),2) And Reached(pZ#(cyc),pTZ#(cyc),2) And Isolated(cyc,50) 
   PositionEntity dummy,ballSpotX#,pY#(cyc),ballSpotZ#
   PointEntity pPivot(cyc),dummy
   pA#(cyc)=CleanAngle#(EntityYaw(pPivot(cyc))) 
   ChangeAnim(cyc,51) 
  EndIf
  ;throw in
  If matchState=4 And ballHeld=cyc And SpotProximity(pX#(cyc),pZ#(cyc),10) And ActionPressed(cyc) And ThrowViable(cyc)
   ChangeAnim(cyc,55) 
  EndIf
 EndIf
 ;VOLLEYS
 volley=FindVolley(cyc)
 If ActionPressed(cyc) And LegalMan(cyc) And pAnim(cyc)=<2 And ballHeld<>cyc And matchState<>4
  If volley=1 Then ChangeAnim(cyc,40) ;horizontal header
  If volley=2 Then ChangeAnim(cyc,41) ;vertical header 
  If volley=3 Then ChangeAnim(cyc,42+ClosestLeg(cyc)) ;side volley
  If volley=4 Then ChangeAnim(cyc,44) ;scissors kick
 EndIf
 ;TACKLING
 ;fake foul!
 If pControl(cyc)=0 And matchFouls>0 And matchState=0 And ballHeld=0 And Isolated(cyc,20)=0 And BallProximity(cyc,50,0)
  randy=Rnd(0,10000)
  If randy=<matchFouls Then cShoot(cyc)=1 : cLob(cyc)=1
 EndIf
 If pAnim(cyc)=<2 And cShoot(cyc)=1 And cLob(cyc)=1 And matchState=0
  pFouler(cyc)=NearestEnemy(cyc)
  randy=Rnd(0,matchFouls)
  If InsideArea(pX#(cyc),pZ#(cyc))=teamRival(pTeam(cyc)) Then randy=Rnd(-1,matchFouls)
  If randy=<0 Or PlayerProximity(cyc,pFouler(cyc),20,0)=0 Or ballHeld>0 Then pFouler(cyc)=0
  ChangeAnim(cyc,Rnd(23,24))
  pDived(cyc)=1
 EndIf
 ;defensive situation
 defend=0
 If pTeam(ballLastPossess)<>pTeam(cyc) Or BallProximity(cyc,50,0)=0 Then defend=1
 If ballOldPossess=0 And Isolated(cyc,20)=0 Then defend=1
 If NearestToBall(1)=cyc And BallProximity(cyc,50,0) And Isolated(cyc,10) Then defend=0 
 If ballSpot>0 And ballHeld=0 Then defend=0
 If ballOldPossess=cyc Then defend=0
 ;actions
 If LegalMan(cyc) And pAnim(cyc)=<2 And defend=1 And ballY#<pY#(cyc)+20 And matchState<>4
  If cShoot(cyc)=1 Or cLob(cyc)=1 Then ChangeAnim(cyc,20) ;sliding tackle
  If cPass(cyc)=1 Then ChangeAnim(cyc,21) ;lunging tackle
  If cPass(cyc)=1 And (cShoot(cyc)=1 Or cLob(cyc)=1) Then ChangeAnim(cyc,25) ;push!
 EndIf
 ;OUTFIELD KICKS
 If LegalMan(cyc) And pAnim(cyc)=<2 And defend=0 And ballHeld<>cyc And matchState<>4
  ;monitor possession
  possess=0
  If ballPossess=cyc Then possess=1
  If BallProximity(cyc,20,1) And (cyc=ballLastPossess Or cyc=ballSpot) Then possess=1
  ;force kick-off
  If matchState=-1 
   If cShoot(cyc)=1 Or cLob(cyc)=1 Then cPass(cyc)=1 : cShoot(cyc)=0 : cLob(cyc)=0
  EndIf
  ;shoot
  help=0
  If pControl(cyc)=0 Or (optShotAssist=1 And ballSpot=0) Then help=1
  If cShoot(cyc)=1 And possess=1 And help=1 Then ChangeAnim(cyc,33) ;automated shot
  If cShoot(cyc)=1 And possess=1 And help=0 Then ChangeAnim(cyc,30) ;manual shot
  If cShoot(cyc)=1 And possess=0
   PointEntity pPivot(cyc),ball
   pA#(cyc)=EntityYaw(pPivot(cyc))
   ChangeAnim(cyc,30) ;wild shot
  EndIf
  ;pass
  help=0
  If teamCount(pTeam(cyc))>1
   If pControl(cyc)=0 Or (optPassAssist=2 And ballSpot=0) Then help=1
   If pControl(cyc)>0 And optPassAssist=>1 And DirPressed(cyc)=0 And ballSpot=0 Then help=1
   If matchState=-1 Then help=1
  EndIf
  If cPass(cyc)=1 And possess=1 And help=1 Then ChangeAnim(cyc,34) ;automated pass
  If cPass(cyc)=1 And possess=1 And help=0 Then ChangeAnim(cyc,31) ;manual pass
  If cPass(cyc)=1 And possess=0
   PointEntity pPivot(cyc),ball
   pA#(cyc)=EntityYaw(pPivot(cyc))
   ChangeAnim(cyc,31) ;wild pass
  EndIf
  ;lob
  help=0
  If teamCount(pTeam(cyc))>1
   If pControl(cyc)=0 Then help=1
   If pControl(cyc)>0 And optPassAssist=>1 And DirPressed(cyc)=0 And ballSpot=0 Then help=1
  EndIf
  If cLob(cyc)=1 And possess=1 And help=1 Then ChangeAnim(cyc,35) ;automated lob
  If cLob(cyc)=1 And possess=1 And help=0 Then ChangeAnim(cyc,32) ;manual lob
  If cLob(cyc)=1 And possess=0
   PointEntity pPivot(cyc),ball
   pA#(cyc)=EntityYaw(pPivot(cyc))
   ChangeAnim(cyc,32) ;wild lob
  EndIf
  ;crossover kick
  If cShoot(cyc)=1 And cPass(cyc)=1
   PointEntity pPivot(cyc),ball
   pA#(cyc)=EntityYaw(pPivot(cyc))
   ChangeAnim(cyc,45)
  EndIf
  ;flick up
  If cLob(cyc)=1 And cPass(cyc)=1
   PointEntity pPivot(cyc),ball
   pA#(cyc)=EntityYaw(pPivot(cyc))
   ChangeAnim(cyc,46)
  EndIf
 EndIf
 ;FORCED GESTURES
 ;goal/win reactions
 randy=Rnd(0,300)
 If randy=0 And matchState=99 And pTeam(cyc)=matchWinner Then pReacted(cyc)=0
 If pAnim(cyc)=<2 And pReacted(cyc)=0 And (matchState=1 Or matchState=99)
  If (matchState=1 And pTeam(cyc)=pTeam(matchScorer)) Or (matchState=99 And pTeam(cyc)=matchWinner)
   ChangeAnim(cyc,10) : pReacted(cyc)=1 ;celebrate
  Else 
   randy=Rnd(1,2)
   If randy=1 Then ChangeAnim(cyc,12) : pReacted(cyc)=1 ;dismay
   If randy=2 Then ChangeAnim(cyc,15) : pReacted(cyc)=1 ;deep dismay 
  EndIf
 EndIf
 ;penalty reactions
 If pAnim(cyc)=<2 And pReacted(cyc)=0 And matchType=5 And penTaken=1 And penResult(penSlot)=-1
  If pTeam(cyc)=pTeam(penTaker(penSlot))
   randy=Rnd(1,2)
   If randy=1 Then ChangeAnim(cyc,12) : pReacted(cyc)=1 ;dismay
   If randy=2 Then ChangeAnim(cyc,15) : pReacted(cyc)=1 ;deep dismay  
  Else
   ChangeAnim(cyc,10) : pReacted(cyc)=1 ;celebrate 
  EndIf
 EndIf
 ;request space
 If ballHeld=cyc Or ballSpot=cyc
  randy=Rnd(0,100)
  If randy=0 And pAnim(cyc)=<2 And Isolated(cyc,50)=0 
   If ballHeld=cyc Then ChangeAnim(cyc,13)
   If ballHeld<>cyc Then ChangeAnim(cyc,14)
  EndIf
 EndIf
 ;random arguments
 If matchState<>0 Or BallProximity(cyc,200,0)=0
  randy=Rnd(0,1000) : enemy=NearestEnemy(cyc)
  If matchState<>0 Then randy=Rnd(0,500)
  If randy=0 And PlayerProximity(cyc,enemy,50,0)
   If pAnim(cyc)=<2 And ballHeld<>cyc Then ChangeAnim(cyc,16)
   If pAnim(enemy)=<2 And ballHeld<>enemy Then ChangeAnim(enemy,16) 
  EndIf
 EndIf
End Function

;--------------------------------------------------------------
;////////////////// RELATED FUNCTIONS /////////////////////////
;--------------------------------------------------------------

;SWAP CONTROLS
Function PassControl(cyc,v)
 temp=pControl(v)
 pControl(v)=pControl(cyc) : pControl(cyc)=temp
 teamPlayer(pTeam(v))=v : camFoc=v
 teamControlTim(pTeam(v))=30
End Function

;FIND OVERRIDE
Function FindOverride(cyc)
 override=0
 ;keeper override
 If matchState=>1 And matchState=<2
  If cyc=teamKeeper(ballTeam) And ballReturn=0 Then override=1
 EndIf
 ;spot kick override
 If (matchState=-1 Or matchState=>3) And ballSpot=cyc 
  If matchState<>4 And (SpotProximity(ballX#,ballZ#,10)=0 Or ballHeld=cyc) Then override=1
  If matchState=4 And (SpotProximity(pX#(cyc),pZ#(cyc),10)=0 Or ballHeld=0) Then override=1
 EndIf
 ;kick off override
 If matchState=-1 And optTeamControl=0 And PlayerVisible(cyc)=0 And cyc<>teamKeeper(pTeam(cyc)) Then override=1
 Return override
End Function

;DIRECTION PRESSED?
Function DirPressed(cyc)
 value=0
 If cUp(cyc)=1 Or cDown(cyc)=1 Or cLeft(cyc)=1 Or cRight(cyc)=1 Then value=1
 Return value
End Function

;ACTION PRESSED?
Function ActionPressed(cyc)
 value=0
 If cShoot(cyc)=1 Or cPass(cyc)=1 Or cLob(cyc)=1 Then value=1
 Return value
End Function

;REACHED DESTINATION?
Function Reached(curr#,dest#,range)
 value=0
 If curr#>dest#-range And curr#<dest#+range Then value=1
 Return value
End Function

;CO-ORDINATES INSIDE PITCH?
Function InsidePitch(x#,z#)
 value=0
 If x#>wPitchX1# And x#<wPitchX2# And z#>wPitchZ1# And z#<wPitchZ2# Then value=1
 Return value
End Function

;SIDE VALUE IS ON
Function InsideSide(x#) ;1=left, 2=right
 value=1
 If x#>wGoalX# Then value=2
 Return value
End Function

;CO-ORDINATES INSIDE GOAL AREA?
Function InsideArea(x#,z#)
 value=0
 If z#>wGoalZ#-PercentOf#(wPitchWidth#,24.2) And z#<wGoalZ#+PercentOf#(wPitchWidth#,24.2)
  If x#>wPitchX1# And x#<wPitchX1#+PercentOf#(wPitchLength#,16.0) Then value=1 ;left side
  If x#>wPitchX2#-PercentOf#(wPitchLength#,16.0) And x#<wPitchX2# Then value=2 ;right side
 EndIf
 Return value
End Function

;CO-ORDINATES INSIDE GOAL NET?
Function InsideNet(x#,z#)
 value=0
 If z#=>wGoalZ#-66 And z#=<wGoalZ#+66
  If x#>wPitchX1#-60 And x#<wPitchX1# And ballY#=<wGoalY# Then value=1 ;left side
  If x#>wPitchX2# And x#<wPitchX2#+60 And ballY#=<wGoalY# Then value=2 ;right side
 EndIf
 Return value
End Function

;GOAL POPULATED?
Function GoalPopulated(goal) ;1=left, 2=right
 value=0
 For team=1 To no_teams
  If teamKeeper(team)>0 And teamSide(team)=goal Then value=1
  If matchState=6 And team=ballTeam Then value=0
 Next
 Return value
End Function

;PLAYER ISOLATED?
Function Isolated(cyc,range)
 value=1
 For v=1 To no_plays
  If cyc<>v And v<>teamKeeper(pTeam(v)) And pTeam(v)<>pTeam(cyc)
   If PlayerProximity(cyc,v,range,0) Then value=0
  EndIf
 Next
 Return value
End Function

;PLAYER PROXIMITY
Function PlayerProximity(cyc,v,range,vertical)
 value=0
 If (pY#(v)>pY#(cyc)-5 And pY#(v)<pY#(cyc)+30) Or vertical=0
  If pX#(v)>pX#(cyc)-range And pX#(v)<pX#(cyc)+range And pZ#(v)>pZ#(cyc)-range And pZ#(v)<pZ#(cyc)+range Then value=1
 EndIf
 Return value
End Function

;PLAYER RANGE
Function PlayerRange(cyc,v,range)
 value=0
 If PlayerProximity(cyc,v,range*3,1)
  ;position probe
  ResetDummy(cyc)
  MoveEntity dummy,0,0,8
  ;find matches
  If pY#(v)>pY#(cyc)-5 And pY#(v)<pY#(cyc)+30
   For depth=1 To range
    If value=0
     span=4+(depth*2)
     MoveEntity dummy,0,0,2
     checkX#=EntityX(dummy) : checkZ#=EntityZ(dummy)
     If checkX#>pX#(v)-span And checkX#<pX#(v)+span And checkZ#>pZ#(v)-span And checkZ#<pZ#(v)+span Then value=depth
    EndIf
   Next
  EndIf
 EndIf
 Return value
End Function

;FIND NEAREST TEAM-MATE
Function NearestPlayer(cyc) 
 value=0 : hi#=9999
 If cyc>0
  For v=1 To no_plays 
   ;assess distance
   distance#=GetDistance#(pX#(cyc),pZ#(cyc),pX#(v),pZ#(v))
   If (teamSide(pTeam(cyc))=1 And pX#(v)>pX#(cyc)) Or (teamSide(pTeam(cyc))=2 And pX#(v)<pX#(cyc))
    distance#=distance#-(distance#/3)
   EndIf
   ;find matches
   excused=0
   If v=teamKeeper(pTeam(v)) And matchState=4 And teamCount(pTeam(cyc))>2 Then excused=1
   If v=teamKeeper(pTeam(v)) And matchState=-1 Then excused=1
   If excused=0 And cyc<>v And pTeam(v)=pTeam(cyc) And distance#<hi# Then value=v : hi#=distance#
  Next
 EndIf
 Return value
End Function

;FIND NEAREST ENEMY
Function NearestEnemy(cyc) 
 value=0 : hi#=9999
 If cyc>0
  For v=1 To no_plays 
   distance#=GetDistance#(pX#(cyc),pZ#(cyc),pX#(v),pZ#(v))
   If pTeam(v)<>pTeam(cyc) And distance#<hi# Then value=v : hi#=distance#
  Next
 EndIf
 Return value
End Function

;FIND NEAREST TO BALL
Function NearestToBall(task) ;1st/2nd nearest 
 ;first nearest
 nearestA=0 : hi#=9999
 For v=1 To no_plays 
  distance#=GetDistance#(pX#(v),pZ#(v),ballX#,ballZ#)
  If distance#<hi# Then nearestA=v : hi#=distance#
 Next
 ;second nearest
 nearestB=0 : hi#=9999
 For v=1 To no_plays 
  distance#=GetDistance#(pX#(v),pZ#(v),ballX#,ballZ#)
  If distance#<hi# And v<>nearestA Then nearestB=v : hi#=distance#
 Next
 ;deliver request
 If task=2 Then value=nearestB Else value=nearestA
 Return value
End Function

;FIND CLOSEST LEG
Function ClosestLeg(cyc) ;0=left, 1=right
 ;find distance from left
 ResetDummy(cyc)
 MoveEntity dummy,-20,0,10
 leftX#=EntityX(dummy) : leftZ#=EntityZ(dummy)
 leftDist#=GetDistance#(leftX#,leftZ#,ballX#,ballZ#)
 ;find distance from right
 ResetDummy(cyc)
 MoveEntity dummy,20,0,10
 rightX#=EntityX(dummy) : rightZ#=EntityZ(dummy)
 rightDist#=GetDistance#(rightX#,rightZ#,ballX#,ballZ#)
 ;return closest
 If leftDist#<rightDist# Then value=0 Else value=1
 Return value
End Function

;FIND IDEAL DIVE DIRECTION
Function DiveDirection(cyc) ;1=left, 2=right
 value=0
 ;forecast ball location
 If PlayerProximity(cyc,ballLastPossess,100,0)
  checkX#=ballX# : checkZ#=ballZ#
 Else
  PositionEntity dummy,ballX#,ballY#,ballZ#
  RotateEntity dummy,0,ballA#,0
  MoveEntity dummy,0,0,ballSpeed#*25
  checkX#=EntityX(dummy) : checkZ#=EntityZ(dummy)
 EndIf
 ;left-hand perspective
 If teamSide(pTeam(cyc))=1 
  If checkZ#>pZ#(cyc) Then value=1 Else value=2
 EndIf
 ;right-hand perspective
 If teamSide(pTeam(cyc))=2 
  If checkZ#<pZ#(cyc) Then value=1 Else value=2
 EndIf
 ;random for penalties!
 If ballPenTim>0 Then value=Rnd(1,2)
 Return value
End Function

;FIND GOALKEEPING
Function FindGoalkeeping(cyc)
 If cyc=teamKeeper(pTeam(cyc)) And ballHeld<>cyc And pAnim(cyc)=<2 And InsideArea(ballX#,ballZ#)=teamSide(pTeam(cyc)) And pTeam(ballOldPossess)<>pTeam(cyc) And ballLastPossess<>cyc
  range=20+(20*ballSpeed#)
  If ballOldPossess>0 Then range=30
  If BallProximity(cyc,range,0)
   ;close catches
   If (ballSpeed#=>1.0 And BallLine(cyc,15-ballSpeed#)) Or (ballSpeed#<1.0 And ballOldPossess=0) Or BallProximity(cyc,15,0)
    If ballY#+MakePositive#(ballGravity#)<pY#(cyc)+15 Then ChangeAnim(cyc,50) ;low catch (pick up)
    If ballY#+MakePositive#(ballGravity#)=>pY#(cyc)+20 And ballY#<pY#(cyc)+30 Then ChangeAnim(cyc,60) ;central catch
    If ballY#+MakePositive#(ballGravity#)=>pY#(cyc)+35 Then ChangeAnim(cyc,61) ;high catch 
   Else
    ;dives
    If matchState=0
     If ballY#+MakePositive#(ballGravity#)=<pY#(cyc)+15 Then ChangeAnim(cyc,61+DiveDirection(cyc)) ;low dive
     If ballY#+MakePositive#(ballGravity#)>pY#(cyc)+15 And ballY#<pY#(cyc)+40 Then ChangeAnim(cyc,63+DiveDirection(cyc)) ;mid dive
     If ballY#+MakePositive#(ballGravity#)=>pY#(cyc)+40 Then ChangeAnim(cyc,65+DiveDirection(cyc)) ;high dive
    EndIf
   EndIf
  EndIf
  ;forced human reaction
  If pAnim(cyc)=<2 And pControl(cyc)>0 And ActionPressed(cyc)
   If ballY#+MakePositive#(ballGravity#)=<pY#(cyc)+15 Then ChangeAnim(cyc,61+DiveDirection(cyc)) ;low dive
   If ballY#+MakePositive#(ballGravity#)>pY#(cyc)+15 And ballY#<pY#(cyc)+40 Then ChangeAnim(cyc,63+DiveDirection(cyc)) ;mid dive
   If ballY#+MakePositive#(ballGravity#)=>pY#(cyc)+40 Then ChangeAnim(cyc,65+DiveDirection(cyc)) ;high dive
  EndIf
 EndIf
End Function

;FIND VOLLEY OPTIONS
Function FindVolley(cyc)
 move=0
 If matchState=>0
  ;distant proximity
  If BallProximity(cyc,60,0) And BallProximity(cyc,30,0)=0
   If ballY#+ballGravity#>pY#(cyc)+10 And ballY#+ballGravity#<pY#(cyc)+45 Then move=1 ;horizontal header
  EndIf
  ;close proximity
  If BallProximity(cyc,20+(10*ballSpeed#),0)
   If ballY#+ballGravity#=>pY#(cyc)+45 Then move=2 ;vertical header
   If ballY#+ballGravity#>pY#(cyc)+10 And ballY#+ballGravity#<pY#(cyc)+45 Then move=3 ;side volley
  EndIf
  ;scissor kicks
  If BallProximity(cyc,30+(15*ballSpeed#),0)
   If ballY#+ballGravity#=>pY#(cyc)+25
    If teamSide(pTeam(cyc))=1 And SatisfiedAngle(pA#(cyc),90,90) Then move=4 ;left-to-right scissors
    If teamSide(pTeam(cyc))=2 And SatisfiedAngle(pA#(cyc),270,90) Then move=4 ;right-to-left scissors
   EndIf
  EndIf
 EndIf
 Return move
End Function

;FIND CROSSING POSITION
Function FindCross(cyc)
 value=0
 If InsideArea(pX#(cyc),pZ#(cyc))=0
  If teamSide(pTeam(cyc))=1 And pX#(cyc)>wPitchX2#-PercentOf#(wPitchLength#,20.0) Then value=1
  If teamSide(pTeam(cyc))=2 And pX#(cyc)<wPitchX1#+PercentOf#(wPitchLength#,20.0) Then value=1
 EndIf
 Return value
End Function

;PREDICT SHOT POWER
Function PredictPower#(cyc,task) ;0=shot, 1=pass, 2=lob
 ;establish target
 If task=0 
  tZ#=wGoalZ#
  If teamSide(pTeam(cyc))=1 Then tX#=wPitchX2#
  If teamSide(pTeam(cyc))=2 Then tX#=wPitchX1#
 EndIf
 If task=>1
  target=NearestPlayer(cyc)
  tX#=pX#(target) : tZ#=pZ#(target) 
 EndIf
 ;calculate distance
 distance#=GetDistance#(pX#(cyc),pZ#(cyc),tX#,tZ#)
 factor#=distance#/500
 If factor#>1.0 Then factor=1.0
 If task=0 Then power#=2.0+(5.0*factor#)
 If task=1 Then power#=1.5+(5.0*factor#)
 If task=2 Then power#=1.5+(4.0*factor#) 
 Return power#
End Function

;LEGAL TO RETRIEVE BALL?
Function LegalMan(cyc)
 ;open play
 legal=0
 If matchState=0 And ballHeld=0 Then legal=1
 ;ball held
 If ballHeld>0 And ballHeld=cyc Then legal=1
 ;spot kick
 If matchState<>0 And ballSpot=cyc Then legal=1
 ;goal kick
 If (matchState=1 Or matchState=2) And cyc=teamKeeper(ballTeam) Then legal=1
 Return legal
End Function

;LEADING MAN (ON PITCH)
Function LeadingMan(team,dir) ;-1=backwards, 0+=forwards
 value=0
 ;scan left to right
 If teamSide(team)=1
  checkX#=wPitchX1#
  range=wPitchLength#/10
  For count=1 To range
   For v=1 To no_plays
    If pX#(v)>checkX# And pTeam(v)=team And v<>teamKeeper(team) Then value=v
   Next
   checkX#=checkX#+10 
   If value>0 And dir=-1 Then Exit
  Next
 EndIf
 ;scan right to left
 If teamSide(team)=2
  checkX#=wPitchX2#
  range=wPitchLength#/10
  For count=1 To range
   For v=1 To no_plays
    If pX#(v)<checkX# And pTeam(v)=team And v<>teamKeeper(team) Then value=v
   Next
   checkX#=checkX#-10 
   If value>0 And dir=-1 Then Exit
  Next
 EndIf
 Return value
End Function

;FIND LEADING MAN (IN FORMATION)
Function FormationLeader(team)
 ;find furthermost player
 value=0 : hi=0
 For v=1 To no_plays
  If pTeam(v)=team And squadAttackX#(teamSquad(pTeam(v)),pPosition(v))>hi
   hi=squadAttackX#(teamSquad(pTeam(v)),pPosition(v))
   value=v
  EndIf
 Next
 ;default if no-one else
 If value=0 Or matchType=3 Or matchType=4
  For v=1 To no_plays
   If value=0 Or matchType<>4
    If pTeam(v)=team Then value=v
   EndIf
  Next
 EndIf
 Return value
End Function

;PLAYER IN PROXIMITY OF SPOT
Function SpotProximity(x#,z#,range)
 value=0
 If x#>ballSpotX#-range And x#<ballSpotX#+range And z#>ballSpotZ#-range And z#<ballSpotZ#+range Then value=1
 Return value
End Function