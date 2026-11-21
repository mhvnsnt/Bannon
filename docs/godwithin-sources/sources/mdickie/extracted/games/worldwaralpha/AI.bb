;//////////////////////////////////////////////////////////////////////////////
;------------------ WORLD WAR ALPHA: ARTIFICIAL INTELLIGENCE ------------------
;//////////////////////////////////////////////////////////////////////////////

;----------------------------------------------------------------
;///////////////////// GET INPUT ////////////////////////////////
;----------------------------------------------------------------
Function GetInput(cyc)
 ;reset commands
 cUp(cyc)=0 : cDown(cyc)=0 : cLeft(cyc)=0 : cRight(cyc)=0
 cAttack(cyc)=0 : cDefend(cyc)=0
 cThrow(cyc)=0 : cPickUp(cyc)=0
 cTactic(cyc)=0 : cChange(cyc)=0
 ;get keyboard input
 If pControl(cyc)=1 Or pControl(cyc)=3
  If KeyDown(200) Then cUp(cyc)=1
  If KeyDown(208) Then cDown(cyc)=1
  If KeyDown(203) Then cLeft(cyc)=1
  If KeyDown(205) Then cRight(cyc)=1
  If KeyDown(keyAttack) Then cAttack(cyc)=1
  If KeyDown(keyDefend) Then cDefend(cyc)=1
  If KeyDown(keyThrow) Then cThrow(cyc)=1
  If KeyDown(keyPickUp) Then cPickUp(cyc)=1
  If KeyDown(keyTactic) Then cTactic(cyc)=1
  If KeyDown(keyChange) Or KeyDown(15) Then cChange(cyc)=1
 EndIf
 ;get gamepad input
 If pControl(cyc)=2 Or pControl(cyc)=3
  If JoyYDir()=-1 Then cUp(cyc)=1
  If JoyYDir()=1 Then cDown(cyc)=1
  If JoyXDir()=-1 Then cLeft(cyc)=1
  If JoyXDir()=1 Then cRight(cyc)=1
  If JoyDown(buttAttack) Then cAttack(cyc)=1
  If JoyDown(buttDefend) Then cDefend(cyc)=1
  If JoyDown(buttThrow) Then cThrow(cyc)=1
  If JoyDown(buttPickUp) Then cPickUp(cyc)=1
  If JoyDown(buttTactic) Then cTactic(cyc)=1
  If JoyDown(buttChange) Then cChange(cyc)=1
 EndIf
 ;get CPU input
 If pControl(cyc)=0 Then AI(cyc)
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
 ;tactic counters
 For count=1 To 4
  pTacticTim(cyc,count)=pTacticTim(cyc,count)-1
  If pTacticTim(cyc,count)<0 Then pTacticTim(cyc,count)=0
 Next
 ;control counters
 cUpTim(cyc)=cUpTim(cyc)-1
 If cUpTim(cyc)<0 Then cUpTim(cyc)=0
 cDownTim(cyc)=cDownTim(cyc)-1
 If cDownTim(cyc)<0 Then cDownTim(cyc)=0
 cLeftTim(cyc)=cLeftTim(cyc)-1
 If cLeftTim(cyc)<0 Then cLeftTim(cyc)=0
 cRightTim(cyc)=cRightTim(cyc)-1
 If cRightTim(cyc)<0 Then cRightTim(cyc)=0
 ;DETERMINE AGENDA
 pOldAgenda(cyc)=pAgenda(cyc)
 randy=Rnd(0,2000)
 If randy=0 Or pTacticTim(cyc,2)>0 Or pNowhere(cyc)>30 Then pAgenda(cyc)=0
 If (randy=1 Or pTacticTim(cyc,1)>0) And pFoc(cyc)>0 Then pAgenda(cyc)=1
 If (randy=2 Or pTacticTim(cyc,4)>0) And pWeapon(cyc)=0 And weapStyle(weapType(pWeapFoc(cyc)))<>2 Then pAgenda(cyc)=2
 If (randy=3 Or pTacticTim(cyc,4)>0) And pShield(cyc)=0 And weapStyle(weapType(pWeapFoc(cyc)))=2 Then pAgenda(cyc)=2 
 If pTacticTim(cyc,3)>0 Then pAgenda(cyc)=3
 If game=1 And gamPromo=>3 And gamPromo=<4 And battleTraitor=pChar(cyc) And promoTim<9950 Then pAgenda(cyc)=1
 ;EXECUTE AGENDA
 ;explore
 If pAgenda(cyc)=0
  randy=Rnd(0,1000)
  If pSatisfied(cyc)>0 Then randy=Rnd(0,500)
  If randy=<1 Or pNowhere(cyc)>30 Or pAgenda(cyc)<>pOldAgenda(cyc)
   pTX#(cyc)=Rnd(-1000,1000)
   pTZ#(cyc)=Rnd(-1000,1000)
   pNowhere(cyc)=0
  EndIf
  pFollow(cyc)=5
 EndIf
 ;pursue enemy
 If pAgenda(cyc)=1 And pFoc(cyc)>0
  pTX#(cyc)=pX#(pFoc(cyc))
  pTZ#(cyc)=pZ#(pFoc(cyc))
  pFollow(cyc)=10
 EndIf
 ;pursue weapon
 If pAgenda(cyc)=2
  its=0
  While pWeapFoc(cyc)>0 And WeaponConflict(cyc)=1
   pWeapFoc(cyc)=Rnd(1,no_weaps)
   its=its+1
   If its>100 Then pWeapFoc(cyc)=0
  Wend
  If pWeapFoc(cyc)>0
   pTX#(cyc)=weapX#(pWeapFoc(cyc))
   pTZ#(cyc)=weapZ#(pWeapFoc(cyc))
   pFollow(cyc)=5
   If pWeapon(cyc)>0 And weapStyle(weapType(pWeapFoc(cyc)))<>2 Then pAgenda(cyc)=1
   If pShield(cyc)>0 And weapStyle(weapType(pWeapFoc(cyc)))=2 Then pAgenda(cyc)=1
  Else
   pAgenda(cyc)=0
  EndIf
 EndIf
 ;follow leader
 If pAgenda(cyc)=3
  If no_cams=2
   For v=1 To no_plays
    If pTeam(v)=pTeam(cyc) And pAnim(v)=93 Then pTX#(cyc)=pX#(v) : pTZ#(cyc)=pZ#(v)
   Next
  Else
   pTX#(cyc)=pX#(camFoc(1))
   pTZ#(cyc)=pZ#(camFoc(1))
  EndIf
  If pFollow(cyc)<15 Then pFollow(cyc)=Rnd(15,75)
 EndIf
 ;retreat
 If battleState=1 And pTeam(cyc)<>battleWinner
  If mapTurn=pTeam(cyc) Then pTX#(cyc)=-1250 : pTZ#(cyc)=-1250
  If mapTurn<>pTeam(cyc) Then pTX#(cyc)=1250 : pTZ#(cyc)=1250
  pFollow(cyc)=5
 EndIf
 ;stay still
 If game=1 And gamPromo=8 And pTeam(cyc)=2 And promoTim<9950 Then pTX#(cyc)=pX#(cyc) : pTZ#(cyc)=pZ#(cyc)
 If game=1 And pTeam(cyc)=3 And gotim<500 Then pTX#(cyc)=pX#(cyc) : pTZ#(cyc)=pZ#(cyc) 
 ;MOVEMENT INPUT
 ;move to target location
 If Reached(pX#(cyc),pTX#(cyc),pFollow(cyc))=0 And pSatisfied(cyc)=0
  If pX#(cyc)>pTX#(cyc) And cRightTim(cyc)=0 Then cLeftTim(cyc)=10
  If pX#(cyc)<pTX#(cyc) And cLeftTim(cyc)=0 Then cRightTim(cyc)=10
 EndIf
 If Reached(pZ#(cyc),pTZ#(cyc),pFollow(cyc))=0 And pSatisfied(cyc)=0
  If pZ#(cyc)>pTZ#(cyc) And cUpTim(cyc)=0 Then cDownTim(cyc)=10
  If pZ#(cyc)<pTZ#(cyc) And cDownTim(cyc)=0 Then cUpTim(cyc)=10
 EndIf
 ;sustained input
 If cLeftTim(cyc)>5 Then cLeft(cyc)=1
 If cRightTim(cyc)>5 Then cRight(cyc)=1 
 If cUpTim(cyc)>5 Then cUp(cyc)=1
 If cDownTim(cyc)>5 Then cDown(cyc)=1 
 ;consider satisfied?
 If Reached(pX#(cyc),pTX#(cyc),pFollow(cyc)) And Reached(pZ#(cyc),pTZ#(cyc),pFollow(cyc))
  pSatisfied(cyc)=20
 EndIf
 ;WEAPON INTERACTION
 ;pick up nearby item
 v=pWeapFoc(cyc)
 If v>0 And weapMineTim(v)=0 And WeaponProximity(cyc,v,20) And Isolated(cyc,20) 
  randy=Rnd(0,10)
  If weapAmmo(v)=0 Then randy=Rnd(0,50)
  If pTacticTim(cyc,4)>0 Then randy=Rnd(0,1)
  If randy=0 And weapStyle(weapType(v))<>2 And pWeapon(cyc)=0
   If pScar(cyc,19)=<4 And pScar(cyc,18)=<4 And pScar(cyc,17)=<4 Then cPickUp(cyc)=1
  EndIf
  If randy=1 And weapStyle(weapType(v))=2 And pShield(cyc)=0
   If pScar(cyc,6)=<4 And pScar(cyc,5)=<4 And pScar(cyc,4)=<4 Then cPickUp(cyc)=1
  EndIf
 EndIf
 ;snatch enemy's weapon
 v=pFoc(cyc)
 If v>0 And InProximity(cyc,v,30) And AttackViable(v)=>1 And AttackViable(v)=<2 And pWeapon(cyc)=0 And pScar(cyc,19)=<4 And pScar(cyc,18)=<4 And pScar(cyc,17)=<4
  If pWeapon(v)>0 Or (pShield(v)>0 And pShield(cyc)=0)
   randy=Rnd(0,20)
   If randy=0 Or pTacticTim(cyc,4)>0 Then cThrow(cyc)=1 : cPickUp(cyc)=0
  EndIf
 EndIf
 ;release current weapon
 If pWeapon(cyc)>0 And Isolated(cyc,20)
  randy=Rnd(0,5000)
  If weapStyle(weapType(pWeapon(cyc)))=>3 And weapStyle(weapType(pWeapon(cyc)))=<5 And weapAmmo(pWeapon(cyc))>0 Then randy=Rnd(0,10000)
  If randy=0 Or weapAmmo(pWeapon(cyc))=0 Then cPickUp(cyc)=1 : cThrow(cyc)=0 ;drop
  If InProximity(cyc,pFoc(cyc),150)
   If randy=>1 And randy=<3 Then cThrow(cyc)=1 : cPickUp(cyc)=0 ;throw
   If randy=>4 And randy=<6 And weapStyle(weapType(pWeapon(cyc)))=7 Then cThrow(cyc)=1 : cPickUp(cyc)=0 ;spear throw
   If randy=<20 And weapStyle(weapType(pWeapon(cyc)))=6 Then cThrow(cyc)=Rnd(0,1) : cPickUp(cyc)=Rnd(0,1) ;explosives
  EndIf
 EndIf
 ;ATTACKING
 ;get intensity
 If teamLevel(pTeam(cyc))=<2 Then intensity=120
 If teamLevel(pTeam(cyc))=3 Then intensity=60
 If teamLevel(pTeam(cyc))=>4 Then intensity=20
 ;assess victim
 v=pFoc(cyc)
 If v>0 And AttackViable(v)>0 And pHealth(v)>0 And cThrow(cyc)=0
  ;basic attacks
  range=30
  If pWeapon(cyc)>0 Then range=range+(weapRange#(weapType(pWeapon(cyc)))*2)
  If AttackViable(v)=3 Then range=range-(range/3) 
  If InProximity(cyc,v,30)=0
   If weapStyle(weapType(pWeapon(cyc)))=>3 And weapStyle(weapType(pWeapon(cyc)))=<4 Then range=500
   If weapStyle(weapType(pWeapon(cyc)))=5 Then range=250
  EndIf
  If InProximity(cyc,v,range)
   randy=Rnd(0,intensity)
   If weapStyle(weapType(pWeapon(cyc)))=>3 And weapStyle(weapType(pWeapon(cyc)))=<5
    If (Isolated(cyc,30) Or AttackViable(v)=3) And intensity<200 Then randy=Rnd(0,200)
   EndIf
   If randy=<4 Then cAttack(cyc)=1 : cDefend(cyc)=0
   If randy=>5 And randy=<6 Then cAttack(cyc)=1 : cDefend(cyc)=1
  EndIf
  ;force low
  If cAttack(cyc)=1 And AttackViable(v)=2
   cUp(cyc)=0 : cDown(cyc)=0 : cLeft(cyc)=0 : cRight(cyc)=0
  EndIf
  ;force rear
  If cAttack(cyc)=1 And AttackViable(v)=1 And InProximity(cyc,v,50)
   If InLine(cyc,p(v),115)=0 Then cAttack(cyc)=1 : cThrow(cyc)=1
  EndIf
 EndIf
 ;DEFENDING
 If AttackViable(cyc)=>1 And AttackViable(cyc)=<2 And cThrow(cyc)=0
  For v=1 To no_plays
   ;hand-to-hand threats
   range=30
   If pWeapon(v)>0 Then range=range+(weapRange#(weapType(pWeapon(v)))*2)
   If cyc<>v And cyc=pFoc(v) And InProximity(cyc,v,range) And pAnim(v)=>30 And pAnim(v)=<49 And pAnim(v)<>35 And pSting(v)=1
    If InLine(v,p(cyc),90)
     randy=Rnd(0,intensity) 
     If randy=<5 Or (randy=<10 And InProximity(cyc,v,range/2)) Or (pAnim(cyc)=>74 And pAnim(cyc)=<76) Or pTacticTim(cyc,2)>0
      cDefend(cyc)=1 : cAttack(cyc)=0
      If InLine(cyc,p(v),90)=0 Then cUp(cyc)=0 : cDown(cyc)=0 : cLeft(cyc)=0 : cRight(cyc)=0
     EndIf
    EndIf
   EndIf 
   ;gun threats
   If cyc<>v And cyc=pFoc(v) And InProximity(cyc,v,500) And pAnim(v)=>60 And pAnim(v)=<61 ;And pFireTim(v)=>5
    randy=Rnd(0,intensity) 
    If randy=<10 Or (pAnim(cyc)=>74 And pAnim(cyc)=<76) Or pTacticTim(cyc,2)>0 
     cDefend(cyc)=1 : cAttack(cyc)=0
     If InLine(cyc,p(v),90)=0 Then cUp(cyc)=0 : cDown(cyc)=0 : cLeft(cyc)=0 : cRight(cyc)=0
    EndIf
   EndIf  
  Next
  ;arrow threats
  For v=1 To no_arrows
   If ArrowProximity(v,cyc,50) And arrowState(v)=1 And arrowSting(v,cyc)=1
    randy=Rnd(0,intensity) 
    If randy=<5 Or (pAnim(cyc)=>74 And pAnim(cyc)=<76) Or pTacticTim(cyc,2)>0 
     cDefend(cyc)=1 : cAttack(cyc)=0
     If InLine(cyc,arrow(v),90)=0 Then cUp(cyc)=0 : cDown(cyc)=0 : cLeft(cyc)=0 : cRight(cyc)=0
    EndIf
   EndIf
  Next
 EndIf
 ;first aid
 If pAnim(cyc)<20 And Isolated(cyc,30)
  For v=1 To no_plays
   If cyc<>v And pTeam(cyc)=pTeam(v) And AttackViable(v)=3 And pHealth(v)>0 And pHealth(v)<PercentOf#(pHealthLimit(v),80) And pDT(v)>25
    If InProximity(cyc,v,20)
     cDefend(cyc)=1 : cPickUp(cyc)=1
    Else
     If InProximity(cyc,v,100) And Isolated(v,30) And pDT(v)>50 Then pTX#(cyc)=pX#(v) : pTZ#(cyc)=pZ#(v) : pAgenda(cyc)=-1
    EndIf
   EndIf
  Next
 EndIf
End Function

;----------------------------------------------------------------
;////////////////// TRANSLATE INPUT /////////////////////////////
;----------------------------------------------------------------
Function TranslateInput(cyc)
 ;declaw
 If battleState<>0 And pAnim(cyc)<20
  cAttack(cyc)=0 : cDefend(cyc)=0
  cThrow(cyc)=0 : cPickUp(cyc)=0
  cTactic(cyc)=0 : cChange(cyc)=0
  If battleState=-1 Then cUp(cyc)=0 : cDown(cyc)=0 : cLeft(cyc)=0 : cRight(cyc)=0
 EndIf
 ;assess orientation
 If pControl(cyc)>0 ;And DirPressed(cyc) And (pAnim(cyc)=12 Or pAnim(cyc)=76)
  For count=1 To no_cams
   If cyc=camFoc(count) Then pOrientation#(cyc)=CleanAngle#(EntityYaw(cam(count)))
  Next
 Else
  pOrientation#(cyc)=0
 EndIf
 ;switch character
 If pDeadTim(cyc)>100 And (teamMen(pTeam(cyc))>1 Or (no_teams=1 And teamMen(0)>1)) Then cChange(cyc)=1
 If pControl(cyc)>0 And cChange(cyc)=1 And battleState=0 And keytim=0
  v=cyc
  Repeat
   v=v+1 : satisfied=1
   If v>no_plays Then v=1
   If no_teams>1 And pTeam(v)<>pTeam(cyc) Then satisfied=0
   If pControl(v)>0 Or v=camFoc(1) Or v=camFoc(2) Then satisfied=0
   If pDeadTim(v)>0 Or pHidden(v)=1 Then satisfied=0
  Until satisfied=1 Or v=cyc
  If v<>cyc
   PlaySound sSwing : keytim=10
   PassControl(cyc,v)
  EndIf
 EndIf
 ;tactical calls
 If cTactic(cyc)=1 And pAnim(cyc)<20 And pDazed(cyc)=0
  If cAttack(cyc)=1 Then ChangeAnim(cyc,91)
  If cDefend(cyc)=1 Then ChangeAnim(cyc,92)
  If cThrow(cyc)=1 Then ChangeAnim(cyc,93)
  If cPickUp(cyc)=1 Then ChangeAnim(cyc,94)
 EndIf
 ;movement
 If pAnim(cyc)=<11
  If DirPressed(cyc) Then ChangeAnim(cyc,12)
 EndIf
 ;attacks
 If cAttack(cyc)=1 And pAnim(cyc)<20 And pDazed(cyc)=0 
  If DirPressed(cyc) Then ChangeAnim(cyc,30) ;upper attack
  If DirPressed(cyc)=0 Then ChangeAnim(cyc,31) ;lower attack
  If cDefend(cyc)=1 Then ChangeAnim(cyc,33) ;big attack
  If AttackViable(pFoc(cyc))=3 Then ChangeAnim(cyc,32) ;stomp
  If cThrow(cyc)=1 Then ChangeAnim(cyc,34) ;rear attack
  If pWeapon(cyc)>0 And InProximity(cyc,pFoc(cyc),25)=0 And cThrow(cyc)=0
   If weapStyle(weapType(pWeapon(cyc)))=5 Then ChangeAnim(cyc,50) ;bow & arrow
   If weapStyle(weapType(pWeapon(cyc)))=3 Then ChangeAnim(cyc,61) ;pistol
   If weapStyle(weapType(pWeapon(cyc)))=4 Then ChangeAnim(cyc,60) ;machine gun
  EndIf
 EndIf
 ;administer first aid
 If cDefend(cyc)=1 And cPickUp(cyc)=1 And pAnim(cyc)<20 And pDazed(cyc)=0  
  pDoctor(cyc)=0
  For v=1 To no_plays
   If pTeam(cyc)=pTeam(v) And InProximity(cyc,v,20) And AttackViable(v)=3 And pHealth(v)>0
    pDoctor(cyc)=v
   EndIf
  Next
  If pDoctor(cyc)>0
   PointEntity pPivot(cyc),p(pDoctor(cyc))
   pA#(cyc)=CleanAngle#(EntityYaw(pPivot(cyc)))
   ChangeAnim(cyc,95)
  Else
   ChangeAnim(cyc,1)
  EndIf
 EndIf
 ;blocks
 If cDefend(cyc)=1 And pAnim(cyc)<20 And pDazed(cyc)=0  
  If pAnim(cyc)=1 Or pAnim(cyc)=11 Then blocker=75 Else blocker=74
  ChangeAnim(cyc,blocker)
 EndIf
 ;weapon interaction
 If cPickUp(cyc)=1 And pAnim(cyc)<20 And pDazed(cyc)=0  
  ;drop current
  If pShield(cyc)>0 Then ChangeAnim(cyc,24)
  If pWeapon(cyc)>0 Then ChangeAnim(cyc,21)
  If pWeapon(cyc)>0 And weapStyle(weapType(pWeapon(cyc)))=6 Then ChangeAnim(cyc,26)
  ;pick up new
  nearest=NearestWeapon(cyc)
  If (weapStyle(weapType(nearest))<>2 And pWeapon(cyc)=0) Or (weapStyle(weapType(nearest))=2 And pShield(cyc)=0)
   If pAnim(cyc)<20 Or WeaponProximity(cyc,nearest,30)
    If pWeapon(cyc)=0 Or pShield(cyc)=0
     If nearest>0
      PointEntity pPivot(cyc),weap(nearest)
      pA#(cyc)=EntityYaw(pPivot(cyc))
     EndIf
     picker=20
     If weapStyle(weapType(nearest))=2 And pShield(cyc)=0 Then picker=23
     ChangeAnim(cyc,picker)
    EndIf
   EndIf
  EndIf
 EndIf
 ;throw/snatch weapon
 If cThrow(cyc)=1 And pAnim(cyc)<20 And pDazed(cyc)=0   
  If pWeapon(cyc)>0 Then ChangeAnim(cyc,22)
  If pWeapon(cyc)=0 Then ChangeAnim(cyc,27)
 EndIf
End Function

;--------------------------------------------------------------
;////////////////// RELATED FUNCTIONS /////////////////////////
;--------------------------------------------------------------

;PASS CONTROL
Function PassControl(cyc,v)
 ;pass control
 temp=pControl(v)
 pControl(v)=pControl(cyc) : pControl(cyc)=temp
 pControlTim(v)=200
 ;update camera
 For count=1 To no_cams
  If camFoc(count)=cyc Then camFoc(count)=v
 Next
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
 If cAttack(cyc)=1 Or cDefend(cyc)=1 Or cThrow(cyc)=1 Or cPickUp(cyc)=1 Then value=1
 Return value
End Function

;BUTTON PRESSED?
Function ButtonPressed()
 value=0
 For count=1 To 12
  If JoyDown(count) Then value=1
 Next
 Return value
End Function

;FIND DESIRED ANGLE
Function RequestAngle#(cyc)
 ;standard directions
 angle#=pOrientation#(cyc)
 If cLeft(cyc)=1 Then angle#=pOrientation#(cyc)+90
 If cRight(cyc)=1 Then angle#=pOrientation#(cyc)+270
 If cUp(cyc)=1 Then angle#=pOrientation#(cyc)
 If cDown(cyc)=1 Then angle#=pOrientation#(cyc)+180
 ;diagonal angles
 If cLeft(cyc)=1 And cUp(cyc)=1 Then angle#=pOrientation#(cyc)+45
 If cLeft(cyc)=1 And cDown(cyc)=1 Then angle#=pOrientation#(cyc)+135
 If cRight(cyc)=1 And cUp(cyc)=1 Then angle#=pOrientation#(cyc)+315
 If cRight(cyc)=1 And cDown(cyc)=1 Then angle#=pOrientation#(cyc)+225
 angle#=CleanAngle#(angle#)
 Return angle#
End Function

;RUNNING BACK INTO CAMERA?
Function RunningBack(cyc)
 value=0
 If pAnim(cyc)=12 Or pAnim(cyc)=76
  If cDown(cyc)=1 And cLeft(cyc)=0 And cRight(cyc)=0 Then value=1
 EndIf
 Return value
End Function

;ADJUST ANGLE
Function AdjustAngle(cyc)
 If TurnViable(cyc)
  ;focus
  If pFoc(cyc)>0 And pDazed(cyc)=0 And pAnim(cyc)<>12 And pAnim(cyc)<>76 And pAnim(cyc)<>87
   PointEntity p(cyc),p(pFoc(cyc))
   pTA#(cyc)=CleanAngle#(EntityYaw(p(cyc)))
  EndIf
  ;gun focus
  targeting=0
  If pAnim(cyc)=>50 And pAnim(cyc)=<61
   If DirPressed(cyc) And pControl(cyc)>0 Then pTA#(cyc)=RequestAngle#(cyc) : targeting=1
  EndIf
  ;none if dazed
  If pDazed(cyc)>0 And DirPressed(cyc)=0 Then pTA#(cyc)=pA#(cyc)
  ;pursue target angle
  If pA#(cyc)<>pTA#(cyc)  
   turner#=pSpeed#(cyc)*8
   If DirPressed(cyc)=0 Then turner#=pSpeed#(cyc)*6
   If pAnim(cyc)=50 Or pAnim(cyc)=60 Or pAnim(cyc)=61 Then turner#=pSpeed#(cyc)*6 ;firing
   If pAnim(cyc)=74 Or pAnim(cyc)=75 Or pAnim(cyc)=76 Then turner#=pSpeed#(cyc)*6 ;blocking
   If pAnim(cyc)=1 Or pAnim(cyc)=11 Or pAnim(cyc)=87 Then turner#=pSpeed#(cyc)*3 ;kneeling
   If targeting=1 Then turner#=pSpeed#(cyc)*3 ;manual shooting
   If pDazed(cyc)>0 Then turner#=pSpeed#(cyc)*3 ;dazed
   If SatisfiedAngle(pA#(cyc),pTA#(cyc),turner#*2)=0 And pDazed(cyc)=0
    If pAnim(cyc)=0 Then ChangeAnim(cyc,10)
    If pAnim(cyc)=1 Then ChangeAnim(cyc,11)
   EndIf
   pA#(cyc)=pA#(cyc)+ReachAngle#(pA#(cyc),pTA#(cyc),turner#)
   If SatisfiedAngle(pA#(cyc),pTA#(cyc),turner#*2) Then pA#(cyc)=pTA#(cyc)
  EndIf
 EndIf
End Function

;ENFORCE BLOCKS
Function EnforceBlocks(cyc)
 ;enemy bumping
 For v=1 To no_plays
  If cyc<>v And pHidden(v)=0
   width=8 : height=35
   If pOldX#(cyc)<pX#(v)+width And pOldX#(cyc)>pX#(v)-width And pOldZ#(cyc)<pZ#(v)+width And pOldZ#(cyc)>pZ#(v)-width
    trapped=1
   Else
    If pX#(cyc)<pX#(v)+width And pX#(cyc)>pX#(v)-width And pZ#(cyc)<pZ#(v)+width And pZ#(cyc)>pZ#(v)-width And pY#(cyc)>pY#(v)-height And pY#(cyc)<pY#(v)+height
     If pOldX#(cyc)<pX#(v)+width And pOldX#(cyc)>pX#(v)-width Then pZ#(cyc)=pOldZ#(cyc)
     If pOldZ#(cyc)<pZ#(v)+width And pOldZ#(cyc)>pZ#(v)-width Then pX#(cyc)=pOldX#(cyc)
     PositionEntity pPivot(cyc),pX#(cyc),EntityY(pPivot(cyc)),pZ#(cyc)
     If pAnim(cyc)=12 Or pAnim(cyc)=76 Then pNowhere(cyc)=pNowhere(cyc)+2
    EndIf
   EndIf
  EndIf
 Next
 ;clock nowhere
 ranger#=pSpeed#(cyc)/2
 If pX#(cyc)>pOldX#(cyc)-ranger# And pX#(cyc)<pOldX#(cyc)+ranger# And pZ#(cyc)>pOldZ#(cyc)-ranger# And pZ#(cyc)<pOldZ#(cyc)+ranger#
  If pAnim(cyc)=12 Or pAnim(cyc)=76 Then pNowhere(cyc)=pNowhere(cyc)+2
 EndIf 
 ;respawn if underground
 If pY#(cyc)<-100
  ResetEntity pPivot(cyc)   
  EntityType pPivot(cyc),1,0
  EntityRadius pPivot(cyc),8,18
  PositionEntity pPivot(cyc),Rnd(-100,100),400,Rnd(-100,100)
 EndIf
End Function

;FIND NEAREST ENEMY
Function NearestEnemy(cyc) 
 value=0 : hi#=9999
 If cyc>0
  For v=1 To no_plays 
   distance#=GetDistance#(pX#(cyc),pZ#(cyc),pX#(v),pZ#(v)) 
   If AttackViable(v)=0 Or AttackViable(v)=3 Or pY#(v)<pY#(cyc)-30 Or pY#(v)>pY#(cyc)+30
    distance#=distance#*2 
    If distance#<30 Then distance#=30
   EndIf
   If cyc<>v And pTeam(cyc)<>pTeam(v) And distance#<hi# And pDeadTim(v)<50 And pHidden(v)=0 Then value=v : hi#=distance#
  Next
 EndIf
 Return value
End Function

;IN PROXIMITY OF ENEMY?
Function InProximity(cyc,v,range)
 value=0
 If pY#(v)>pY#(cyc)-30 And pY#(v)<pY#(cyc)+30 
  If pX#(v)>pX#(cyc)-range And pX#(v)<pX#(cyc)+range And pZ#(v)>pZ#(cyc)-range And pZ#(v)<pZ#(cyc)+range Then value=1
 EndIf
 Return value
End Function

;IN PROXIMITY OF LIMB?
Function LimbProximity(limb,x#,z#,range)
 value=0
 If x#>EntityX(limb,1)-range And x#<EntityX(limb,1)+range And z#>EntityZ(limb,1)-range And z#<EntityZ(limb,1)+range
  value=1
 EndIf
 Return value
End Function

;ENEMY IN RANGE?
Function InRange(cyc,v,range)
 value=0
 If InProximity(cyc,v,range*3)
  ;position probe
  ResetDummy(cyc)
  ;find matches
  For depth=1 To range
   If value=0
    span=6+(depth*2)
    MoveEntity dummy,0,0,4
    checkX#=EntityX(dummy) : checkZ#=EntityZ(dummy)
    If checkX#>pX#(v)-span And checkX#<pX#(v)+span And checkZ#>pZ#(v)-span And checkZ#<pZ#(v)+span Then value=depth
   EndIf
  Next
 EndIf
 Return value
End Function

;IN LINE WITH ENEMY?
Function InLine(cyc,entity,range)
 ;get target angle
 ResetDummy(cyc)
 PointEntity dummy,entity
 tA#=CleanAngle#(EntityYaw(dummy))
 ;find match
 value=0
 If SatisfiedAngle(pA#(cyc),tA#,range) Then value=1
 Return value
End Function

;IS PLAYER ISOLATED?
Function Isolated(cyc,range)
 value=1
 For v=1 To no_plays
  If cyc<>v And pTeam(cyc)<>pTeam(v) And InProximity(cyc,v,range) And AttackViable(v)<>3 Then value=0
 Next
 Return value
End Function

;FIND THREAT (NATURE OF)
Function FindThreat(cyc) ;1=high, 2=low
 threat=0
 If AttackViable(cyc)=>1 And AttackViable(cyc)=<2
  For v=1 To no_plays
   If cyc<>v And cyc=pFoc(v)
    ;hand-to-hand threats
    range=30
    If pWeapon(v)>0 Then range=range+(weapRange#(weapType(pWeapon(v)))*2)
    If InProximity(cyc,v,range) And pAnim(v)=>30 And pAnim(v)=<49 And pSting(v)=1
     If InLine(v,p(cyc),90)
      If pAnim(v)=31 Or pAnim(v)=35 Or pAnim(v)=41 Then threat=2 Else threat=1
      pFoc(cyc)=v
     EndIf
    EndIf 
    ;gun threats
    If InProximity(cyc,v,500) And pAnim(v)=>60 And pAnim(v)=<61 And pFireTim(v)=>5
     If pY#(cyc)<pY#(v)-5 Or pY#(cyc)>pY#(v)+5 Then threat=2 Else threat=1
     pFoc(cyc)=v 
    EndIf  
    ;archer threats
    If InProximity(cyc,v,250) And pAnim(v)=50 Then pFoc(cyc)=v
   EndIf
  Next
  ;arrow threats
  For v=1 To no_arrows
   If ArrowProximity(v,cyc,50) And arrowState(v)=1 And arrowSting(v,cyc)=1
    If arrowY#(v)<pY#(cyc)+20 Then threat=2 Else threat=1
   EndIf
  Next
 EndIf
 Return threat
End Function