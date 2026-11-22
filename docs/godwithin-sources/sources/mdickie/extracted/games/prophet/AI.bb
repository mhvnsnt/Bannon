;//////////////////////////////////////////////////////////////////////////////
;------------------ MUHAMMAD PROJECT: ARTIFICIAL INTELLIGENCE -----------------
;//////////////////////////////////////////////////////////////////////////////

;----------------------------------------------------------------
;///////////////////// GET INPUT ////////////////////////////////
;----------------------------------------------------------------
Function GetInput(cyc)
 ;reset commands
 cOldMeditate(cyc)=cMeditate(cyc)
 ResetInput(cyc)
 If gotim>0
  ;get keyboard input
  If (pControl(cyc)=1 Or pControl(cyc)=3) And charMind(pChar(cyc))=>0
   If KeyDown(200) Then cUp(cyc)=1
   If KeyDown(208) Then cDown(cyc)=1
   If KeyDown(203) Then cLeft(cyc)=1
   If KeyDown(205) Then cRight(cyc)=1
   If KeyDown(keyAttack) Then cAttack(cyc)=1
   If KeyDown(keyRun) Then cRun(cyc)=1
   If KeyDown(keyManipulate) Then cManipulate(cyc)=1
   If KeyDown(keyPickUp) Then cPickUp(cyc)=1
   If KeyDown(keyMeditate) Then cMeditate(cyc)=1
  EndIf
  ;get gamepad input
  If (pControl(cyc)=2 Or pControl(cyc)=3) And charMind(pChar(cyc))=>0
   If JoyYDir()=-1 Then cUp(cyc)=1
   If JoyYDir()=1 Then cDown(cyc)=1
   If JoyXDir()=-1 Then cLeft(cyc)=1
   If JoyXDir()=1 Then cRight(cyc)=1
   If JoyDown(buttAttack) Then cAttack(cyc)=1
   If JoyDown(buttRun) Then cRun(cyc)=1
   If JoyDown(buttManipulate) Then cManipulate(cyc)=1
   If JoyDown(buttPickUp) Then cPickUp(cyc)=1
   If JoyDown(buttMeditate) Then cMeditate(cyc)=1
  EndIf
  ;get CPU input
  If pControl(cyc)=0 Or charMind(pChar(cyc))<0
   AI(cyc)
  EndIf
 EndIf
End Function

;----------------------------------------------------------------
;/////////////// ARTIFICIAL INTELLIGENCE ////////////////////////
;----------------------------------------------------------------
Function AI(cyc)
 ;GET AGENDA
 ;new agenda
 pRelocate(cyc)=pRelocate(cyc)-1
 If pRelocate(cyc)<0 Then pRelocate(cyc)=0
 If pRelocate(cyc)=0 And FindActor(cyc)=0
  randy=Rnd(0,1000)
  If randy=<1 And AtWar(cyc)=0 Then pAgenda(cyc)=0 : pFocBlock(cyc)=0 : pSubX#(cyc)=9999 : pSubZ#(cyc)=9999
  If (randy=>2 And randy=<3) Or (randy=<4 And AtWar(cyc)) Or (charMind(pChar(cyc))<0 And pAgenda(cyc)<>1)
   Repeat
    satisfied=1
    pFoc(cyc)=Rnd(0,no_plays)
    If pFoc(cyc)=cyc Then satisfied=0
    If AtWar(cyc)
     If charRole(pChar(cyc))=1 And charRole(pChar(pFoc(cyc)))<>2 Then satisfied=0
     If charRole(pChar(cyc))=2 And charRole(pChar(pFoc(cyc)))<>1 Then satisfied=0
    EndIf
   Until satisfied=1
   If pFoc(cyc)>0 Then pAgenda(cyc)=1 : pFollow(cyc)=Rnd(20,100) : pFocBlock(cyc)=100 : pSubX#(cyc)=9999 : pSubZ#(cyc)=9999
  EndIf
  If randy=4 And AtWar(cyc)=0 And gamStory=>6 And charPlayer(charJesus)>0 And pChar(cyc)<>charJesus And charVisibility#(charJesus)>0.5 And charRole(pChar(cyc))<>1
   pAgenda(cyc)=1 : pFollow(cyc)=Rnd(20,50)
   pFoc(cyc)=charPlayer(charJesus) : pFocBlock(cyc)=100
   pSubX#(cyc)=9999 : pSubZ#(cyc)=9999
  EndIf
  If randy=5
   If no_weaps>0 And pHolding(cyc)=0 And pScar(cyc,21)=<4 Then pAgenda(cyc)=20 : pWeapFoc(cyc)=0
  EndIf
  If randy=>6 And randy=<10
   If FindPrison(cyc,1)>0 Then pAgenda(cyc)=-1 : pTX#(cyc)=pX#(cyc) : pTZ#(cyc)=pZ#(cyc)
  EndIf  
 EndIf
 ;regular prayers
 If charRole(pChar(cyc))=2 And AtWar(cyc)=0 And FindActor(cyc)=0 And gamStory=>29 And gamStory<>36
  If gamClock=>19950 Or gamClock=<50 Or Reached(gamClock,3000,50) Or Reached(gamClock,8000,50) Or Reached(gamClock,11000,50) Or Reached(gamClock,14000,50)
   pSitAgenda(cyc)=Rnd(300,1000)
  EndIf
 EndIf
 ;random sitting
 If FindActor(cyc)=0 Or pSitAgenda(cyc)>125 Then pSitAgenda(cyc)=pSitAgenda(cyc)-1
 If pSitAgenda(cyc)<0 Then pSitAgenda(cyc)=0
 If charAngerTim(pChar(cyc),pChar(pFoc(cyc)))=0 And FindActor(cyc)=0 And AtWar(cyc)=0 And gamStory<>54
  chance=10000
  If FindPrison(cyc,1)>0 Then chance=chance/20
  If gamClock=>14000 And gamClock=<17000 And charRole(pChar(cyc))=0 Then chance=chance/20
  If pChar(cyc)=charJesus Then chance=chance/2
  If pFoc(cyc)>0 And InProximity(cyc,pFoc(cyc),50) And charRole(pChar(cyc))=0
   If pAnim(pFoc(cyc))=21 Or pAnim(pFoc(cyc))=23 Or pAnim(pFoc(cyc))=191 Or pAnim(pFoc(cyc))=194 Then chance=chance/2
  EndIf
  randy=Rnd(0,chance)
  If randy=0 And pSitAgenda(cyc)=0 Then pSitAgenda(cyc)=Rnd(50,250)
  If randy=1 And pSitAgenda(cyc)<250 Then pSitAgenda(cyc)=Rnd(50,1000)
 EndIf
 If charRole(pChar(cyc))=1 And pSitAgenda(cyc)>250 Then pSitAgenda(cyc)=250
 If pY#(cyc)<wWaterLevel#-10 Then pSitAgenda(cyc)=0 
 If charMind(pChar(cyc))<0 And gamPromo=0 Then pSitAgenda(cyc)=0  
 ;story override
 If pRelocate(cyc)=0
  StoryOverride(cyc)
 EndIf 
 ;weapon attraction
 If pAnim(cyc)<20 And pHolding(cyc)=0 And pScar(cyc,21)=<4 And pAgenda(cyc)<>20 And FindActor(cyc)=0
  For v=1 To no_weaps
   If WeaponProximity(cyc,v,30) And weapY#(v)=>pY#(cyc)-5 And weapY#(v)=<pY#(cyc)+25 And weapAccess(v)=0
    chance=500
    If charRole(pChar(cyc))=1 Then chance=chance/2
    If gamStory=53 And InsideKaba(pX#(cyc),pY#(cyc),pZ#(cyc)) 
     chance=chance/10
    Else
     If pChar(cyc)=charJesus Then chance=chance*10
    EndIf
    If AtWar(cyc) Then chance=chance/2
    If weapHold(weapType(v))=3 Then chance=chance*10
    If weapCarrier(v)>0
     If pChar(weapCarrier(v))<>charSpouse(pChar(cyc)) And pChar(weapCarrier(v))<>charFather(pChar(cyc))
      chance=chance*10
      If charRelationship(pChar(cyc),pChar(weapCarrier(v)))>0 And charAngerTim(pChar(cyc),pChar(weapCarrier(v)))=0 Then chance=chance*10
     EndIf
     If charRole(pChar(cyc))=2 Then chance=chance*10
     If charAngerTim(pChar(cyc),pChar(weapCarrier(v)))>0 Then chance=chance/2
     If weapPurpose(weapType(v))=1 Or weapPurpose(weapType(v))=2 Or weapPurpose(weapType(v))=4 Then chance=chance/2
     If pChar(weapCarrier(v))=charStar Then chance=chance/2
    EndIf
    randy=Rnd(0,chance)
    If randy=<1 Then pWeapFoc(cyc)=v : pAgenda(cyc)=20
   EndIf
  Next
 EndIf
 ;avoid conversation area
 If gamPromo>0 And promoSpeaker>0 And cyc<>promoSpeaker And FindActor(cyc)=0 And pRelocate(cyc)=0 And promoPublic=0
  If ReachedCord(pTX#(cyc),pTZ#(cyc),pX#(promoSpeaker),pZ#(promoSpeaker),50) And pAnim(cyc)<20
   PositionEntity dummy,pTX#(cyc),pY#(promoSpeaker),pTZ#(cyc)
   If InLine(promoSpeaker,dummy,90) Then pNowhere(cyc)=99 : pHumanBlock(cyc)=1
  EndIf
 EndIf
 ;rethink if getting nowhere
 pNowhere(cyc)=pNowhere(cyc)-1
 If pNowhere(cyc)<0 Then pNowhere(cyc)=0 
 If pNowhere(cyc)>50 And pRelocate(cyc)=0
  randy=Rnd(0,5)
  If randy=<1 And pHumanBlock(cyc)=0 And FindPrison(cyc,1)=0 
   pClamberState(cyc)=3
  Else
   If pAgenda(cyc)=1 And pFoc(cyc)>0 And InProximity(cyc,pFoc(cyc),50)
    pTX#(cyc)=pX#(cyc) : pTZ#(cyc)=pZ#(cyc)
    pAgenda(cyc)=-1
   Else
    its=0
    Repeat
     satisfied=1 : its=its+1
     pSubX#(cyc)=pX#(cyc)+Rnd(-100,100)
     pSubZ#(cyc)=pZ#(cyc)+Rnd(-100,100)
     If gamLocation=14
      If InsideKaba(pX#(cyc),pY#(cyc),pZ#(cyc)) Then pSubX#(cyc)=125 : pSubZ#(cyc)=30
      If InsideKaba(pTX#(cyc),70,pTZ#(cyc)) And InsideKaba(pX#(cyc),pY#(cyc),pZ#(cyc))=0 Then pSubX#(cyc)=135 : pSubZ#(cyc)=40
     EndIf
     If pSubX#(cyc)>pX#(cyc)-30 And pSubX#(cyc)<pX#(cyc)+30 And pSubZ#(cyc)>pZ#(cyc)-30 And pSubZ#(cyc)<pZ#(cyc)+30 Then satisfied=0
    Until satisfied=1 Or its>1000
    pAgenda(cyc)=0
   EndIf
  EndIf
  pNowhere(cyc)=0
  pRelocate(cyc)=50
 EndIf 
 ;HONOUR AGENDA
 ;pin-pointed location
 If pAgenda(cyc)=-1
  pFollow(cyc)=5
 EndIf
 ;general exploration
 If pAgenda(cyc)=0
  randy=Rnd(0,500)
  If randy=<1 Or pAgenda(cyc)<>pOldAgenda(cyc)
   Repeat
    pTX#(cyc)=Rnd(areaSpawnX1#(gamLocation),areaSpawnX2#(gamLocation))
    pTZ#(cyc)=Rnd(areaSpawnZ1#(gamLocation),areaSpawnZ2#(gamLocation))
    satisfied=1
    If gamLocation=11 And ReachedCord(pTX#(cyc),pTZ#(cyc),0,0,50) Then satisfied=0
    If gamLocation=14
     If InsideKaba(pX#(cyc),pY#(cyc),pZ#(cyc))=0
      If pX#(cyc)>0 And pZ#(cyc)>0 Then pTX#(cyc)=Rnd(90,300) : pTZ#(cyc)=Rnd(70,300)
      If pX#(cyc)>0 And pZ#(cyc)<0 Then pTX#(cyc)=Rnd(100,300) : pTZ#(cyc)=Rnd(-300,-80)
      If pX#(cyc)<0 And pZ#(cyc)<0 Then pTX#(cyc)=Rnd(-300,-55) : pTZ#(cyc)=Rnd(-300,-85)
      If pX#(cyc)<0 And pZ#(cyc)>0 Then pTX#(cyc)=Rnd(-300,-50) : pTZ#(cyc)=Rnd(65,300)
      If InsideKaba(pTX#(cyc),70,pTZ#(cyc)) Or ReachedCord(pTX#(cyc),pTZ#(cyc),25,-10,140) Then satisfied=0
     EndIf
     If gamStory=53 And promoUsed(169)=0 And pChar(cyc)=charJesus And InsideKaba(pX#(cyc),pY#(cyc),pZ#(cyc))
      If InsideKaba(pTX#(cyc),pY#(cyc),pTZ#(cyc))=0 Then satisfied=0
     EndIf
    EndIf
   Until satisfied=1
  EndIf
  pFollow(cyc)=5
 EndIf
 ;follow character
 If pAgenda(cyc)=1
  pTX#(cyc)=pX#(pFoc(cyc)) : pTZ#(cyc)=pZ#(pFoc(cyc))
  If pFollow(cyc)<20 Then pFollow(cyc)=Rnd(20,100)
  If charAngerTim(pChar(cyc),pChar(pFoc(cyc)))>0 And pFollow(cyc)>20 Then pFollow(cyc)=20
  If pAnim(pFoc(cyc))=>160 And pAnim(pFoc(cyc))=<169 And pFollow(cyc)<50 Then pFollow(cyc)=50
  If pFoc(cyc)=0 Or charVisibility#(pChar(pFoc(cyc)))<0.5 Then pAgenda(cyc)=0 : pTX#(cyc)=pX#(cyc) : pTZ#(cyc)=pZ#(cyc)
  If gamStory=53 And pChar(pFoc(cyc))=charJesus Then pAgenda(cyc)=0 : pTX#(cyc)=pX#(cyc) : pTZ#(cyc)=pZ#(cyc)
 EndIf
 ;follow weapon
 If pAgenda(cyc)=20 And no_weaps>0
  If pWeapFoc(cyc)=0 
   Repeat
    pWeapFoc(cyc)=Rnd(0,no_weaps) : satisfied=1
    If pWeapFoc(cyc)>0
     If WeaponProximity(cyc,pWeapFoc(cyc),200)=0 Then satisfied=0
     If gamLocation=14 And WeaponProximity(cyc,pWeapFoc(cyc),100)=0 Then satisfied=0
     If InsideKaba(pX#(cyc),pY#(cyc),pZ#(cyc)) And InsideKaba(weapX#(pWeapFoc(cyc)),weapY#(pWeapFoc(cyc)),weapZ#(pWeapFoc(cyc)))=0 Then satisfied=0 
     If InsideKaba(pX#(cyc),pY#(cyc),pZ#(cyc))=0 And InsideKaba(weapX#(pWeapFoc(cyc)),weapY#(pWeapFoc(cyc)),weapZ#(pWeapFoc(cyc))) Then satisfied=0 
    EndIf
   Until satisfied=1
  EndIf
  If pHolding(cyc)>0 Then pWeapFoc(cyc)=0
  rival=weapCarrier(pWeapFoc(cyc))
  If rival>0 And pChar(cyc)=charJesus And charAngerTim(pChar(cyc),pChar(rival))=0 Then pWeapFoc(cyc)=0
  randy=Rnd(0,100)
  If randy=<1 And rival>0 And charRelationship(pChar(cyc),pChar(rival))=>0 And pChar(rival)<>charSpouse(pChar(cyc)) And pChar(rival)<>charFather(pChar(cyc)) And charAngerTim(pChar(cyc),pChar(rival))=0
   pWeapFoc(cyc)=0
  EndIf
  If pWeapFoc(cyc)>0 And weapHidden(pWeapFoc(cyc))=0
   pTX#(cyc)=weapX#(pWeapFoc(cyc)) : pTZ#(cyc)=weapZ#(pWeapFoc(cyc))
   pFollow(cyc)=5
  Else
   pAgenda(cyc)=0
  EndIf
 EndIf
 ;stay upstairs at trial location
 If gamLocation=15 And pY#(cyc)>30 And pX#(cyc)<-260
  If pTX#(cyc)>-260 Then pAgenda(cyc)=0 : pTX#(cyc)=Rnd(-340,-260) : pTZ#(cyc)=Rnd(-350,350)
 EndIf
 ;clock last agenda
 pOldAgenda(cyc)=pAgenda(cyc) 
 ;CONSIDER SUB-ROUTES
 ;reset once satisified
 If Reached(pX#(cyc),pSubX#(cyc),5) Then pSubX#(cyc)=9999
 If Reached(pZ#(cyc),pSubZ#(cyc),5) Then pSubZ#(cyc)=9999 
 ;MOVEMENT INPUT
 ;get working values
 pActX#(cyc)=pTX#(cyc) : pActZ#(cyc)=pTZ#(cyc) 
 If pSubX#(cyc)<>9999 Then pActX#(cyc)=pSubX#(cyc) : pFollow(cyc)=1
 If pSubZ#(cyc)<>9999 Then pActZ#(cyc)=pSubZ#(cyc) : pFollow(cyc)=1
 ;check satisfied
 pSatisfied(cyc)=pSatisfied(cyc)-1
 If pSatisfied(cyc)<0 Then pSatisfied(cyc)=0
 If ReachedCord(pX#(cyc),pZ#(cyc),pTX#(cyc),pTZ#(cyc),pFollow(cyc)) Then pSatisfied(cyc)=30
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
 If pRunTim(cyc)=0 And ReachedCord(pX#(cyc),pZ#(cyc),pActX#(cyc),pActZ#(cyc),20)=0
  journey=Int(GetDistance#(pX#(cyc),pZ#(cyc),pActX#(cyc),pActZ#(cyc)))
  If journey<25 Then journey=25
  chance=500
  If pAgenda(cyc)=1 And pFoc(cyc)>0 And charAngerTim(pChar(cyc),pChar(pFoc(cyc)))>0 Then chance=chance/2
  If charMind(pChar(cyc))<0 Then chance=chance/2
  If gamStory=21 And gamLocation=19 Then chance=chance/2
  If gamStory=27 And gamLocation=10 Then chance=chance*10
  randy=Rnd(0,chance)
  If randy=<1 Then pRunTim(cyc)=Rnd(25,journey*2)
 EndIf
 If ReachedCord(pX#(cyc),pZ#(cyc),pActX#(cyc),pActZ#(cyc),15) Then pRunTim(cyc)=0
 If pRunTim(cyc)>0 Then cRun(cyc)=1
 ;ATTACKING
 v=pFoc(cyc)
 If v>0 And cyc<>v And AttackViable(v)>0 And AttackSensible(cyc,v)
   ;assess intensity
   intensity=100
   If charMind(pChar(cyc))>0 And AtWar(cyc)=0
    If AttackViable(v)=>3 Then intensity=intensity*5 
    If charHealth(pChar(v))<250 Then intensity=intensity*5
    If charRole(pChar(v))=1 Then intensity=intensity*5
    If charRelationship(pChar(cyc),pChar(v))>0 Then intensity=intensity*5
    If charRole(pChar(cyc))=2 
     excluded=0
     If pChar(v)=charSatan Then excluded=1 
     If pChar(cyc)=charSlaveMaster And pChar(v)=charSlave Then excluded=1
     If pChar(cyc)=charWomanAbuser And pChar(v)=charWoman Then excluded=1
     If pChar(cyc)=charChildAbuser And pChar(v)=charChild Then excluded=1
     If pChar(cyc)=charChild And pChar(v)=charChildAbuser Then excluded=1
     If excluded=0 Then intensity=intensity*10 
    EndIf
   EndIf
   If AtWar(cyc) And charRole(pChar(cyc))=1 Then chance=chance*2
   If gamPromo>0 Then intensity=intensity*10
   randy=Rnd(0,intensity)
   ;get working range
   distance#=GetDistance#(pX#(cyc),pZ#(cyc),pX#(v),pZ#(v))
   If AttackViable(v)=<2 And GetDistance#(pX#(cyc),pZ#(cyc),pLimbX#(v,1),pLimbZ#(v,1))<distance#
    distance#=GetDistance#(pX#(cyc),pZ#(cyc),pLimbX#(v,1),pLimbZ#(v,1))  
   EndIf
   ;weak attacks
   anim=60 : cAttackAgenda(cyc)=Rnd(0,2)
   If cAttackAgenda(cyc)=0 Or AttackViable(v)=2 Or charHeight(pChar(v))<charHeight(pChar(v))-20 Then anim=61
   If pHolding(cyc)>0 And cAttackAgenda(cyc)>0 Then anim=70+(weapHold(weapType(pHolding(cyc)))*2)
   If pAnim(cyc)=12 And pAnimTim(cyc)=>5 Then anim=63
   If AttackViable(v)=>3
    anim=64
    If pHolding(cyc)>0 Then anim=77
   EndIf
   If randy=<30
    If distance#<RequiredRange#(cyc,anim)+blockOffset# Then cAttack(cyc)=1 : cRun(cyc)=0 : pFoc(cyc)=v : pFocBlock(cyc)=25
   EndIf
   ;big attacks
   anim=62
   If pHolding(cyc)>0 And weapHold(weapType(pHolding(cyc)))=<2 Then anim=69+(weapHold(weapType(pHolding(cyc)))*2)
   If pAnim(cyc)=12 And pAnimTim(cyc)=>5 Then anim=63
   If AttackViable(v)=>3
    anim=64
    If pHolding(cyc)>0 Then anim=77
   EndIf
   If randy=>31 And randy=<50 And AttackViable(v)=1
    If distance#<RequiredRange#(cyc,anim)+blockOffset# Then cAttack(cyc)=1 : cRun(cyc)=1 : pFoc(cyc)=v : pFocBlock(cyc)=25
   EndIf
   ;negate action
   If cAttack(cyc)=1
    If InLine(cyc,p(v),90)=0 Then cAttack(cyc)=0 : cRun(cyc)=0 ;not in line
   EndIf
 EndIf
 ;ITEM INTERACTION
 ;pick up weapon
 If pAgenda(cyc)=20 And pWeapFoc(cyc)>0 And pHolding(cyc)=0 And pScar(cyc,21)=<4 And gamPromo<>35
  v=pWeapFoc(cyc)
  If weapCarrier(v)=0 Or FindActor(weapCarrier(v))=0
   range#=5+(weapSize#(weapType(v))/2)
   If weapY#(v)>pY#(cyc)+10 Then range#=range#+10
   If weapCarrier(v)>0 Then range#=15+(weapSize#(weapType(v))/2)
   If WeaponProximity(cyc,v,range#) And weapY#(v)=>pY#(cyc)-5 And weapY#(v)=<pY#(cyc)+25 Then cPickUp(cyc)=1 : cManipulate(cyc)=0
  EndIf
 EndIf
 ;weapon dropping/throwing
 excluded=0
 If charRole(pChar(cyc))=1 And weapType(pHolding(cyc))=3 Then excluded=1 
 If AtWar(cyc) And weapType(pHolding(cyc))=3 Then excluded=1 
 If gamStory=20 And gamLocation=19 Then excluded=1
 If gamStory=33 And gamLocation=10 Then excluded=1 
 If gamStory=54 And gamLocation=15 Then excluded=1  
 If pHolding(cyc)>0 And excluded=0
  chance=10000
  If weapHold(weapType(pHolding(cyc)))=3 Then chance=chance/4
  If pChar(cyc)=charJesus Then chance=chance/2
  randy=Rnd(0,chance)
  If randy=0 Then cPickUp(cyc)=1 : cThrowAgenda(cyc)=0
  If randy=1 Or (randy=<10 And gamLocation=15 And ReachedCord(pX#(cyc),pZ#(cyc),185,180,100)) Or (randy=<100 And gamStory=53 And InsideKaba(pX#(cyc),pY#(cyc),pZ#(cyc)))
   If weapHold(weapType(pHolding(cyc)))<>3 Then cPickUp(cyc)=1 : cThrowAgenda(cyc)=1
  EndIf
 EndIf
 ;eating
 If pHolding(cyc)>0 And FindActor(cyc)=0
  If (weapPurpose(weapType(pHolding(cyc)))=>1 And weapPurpose(weapType(pHolding(cyc)))=<2) Or weapPurpose(weapType(pHolding(cyc)))=5 ;Or pChar(cyc)=charJesus
   chance=10000
   If pChar(cyc)=charSpouse(charStar) Or pChar(cyc)=charOffspring(charStar) Then chance=chance/10
   randy=Rnd(0,chance)
   If randy=<1 And pAnim(cyc)<20 Then ChangeAnim(cyc,56)
  EndIf
 EndIf
 ;drinking
 If pY#(cyc)<wWaterLevel#-2 And pLimbY#(cyc,1)>wWaterLevel# And pHolding(cyc)=0 And pScar(cyc,21)=<4 And FindActor(cyc)=0
  chance=5000
  If charRole(pChar(cyc))=2 Then chance=chance/2
  If gamStory=30 And gamLocation=6 Then chance=chance/2
  randy=Rnd(0,chance)
  If randy=<1 And pAnim(cyc)<20 Then ChangeAnim(cyc,50) : pDrinkAgenda(cyc)=1
 EndIf
 ;reaching
 If gamStory=>10 And (pChar(cyc)=charJesus Or pChar(cyc)=charSatan Or charRole(pChar(cyc))=2)
  randy=Rnd(0,10000)
  If randy=<1 And pReachAgenda(cyc)=0 And FindActor(cyc)=0 Then pReachAgenda(cyc)=Rnd(25,100)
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
 If FindActor(cyc)>0 Or (gamPromo>0 And promoPublic>0) Or UnderArrest(cyc) Then ResetInput(cyc) 
 ;movement
 If DirPressed(cyc) And pAnim(cyc)<11 Then ChangeAnim(cyc,11) 
 ;lucid actions
 If pDizzyTim(cyc)=0 And pBlindTim(cyc)=0 And UnderArrest(cyc)=0
  ;running
  If cRun(cyc)=1 And pAnim(cyc)=<11 And weapHold(weapType(pHolding(cyc)))<>3 And FindInjury(cyc)=<1 And charHealth(pChar(cyc))>100
   ChangeAnim(cyc,12)
  EndIf
  ;clamber
  If pControl(cyc)>0 And charMind(pChar(cyc))=>0
   If cRun(cyc)=1 And pClamberState(cyc)=0 Then pClamberState(cyc)=1
   If pAnim(cyc)=12 And pAnimTim(cyc)>10 Then pClamberState(cyc)=0
   If pClamberState(cyc)=1 And cRun(cyc)=0 Then pClamberState(cyc)=2
   If pClamberState(cyc)=2
    pClamberTim(cyc)=pClamberTim(cyc)+1 
    If cRun(cyc)=1 Then pClamberState(cyc)=3
    If pClamberTim(cyc)>15 Then pClamberState(cyc)=0
   Else 
    pClamberTim(cyc)=0
   EndIf
  EndIf
  If pClamberState(cyc)=3 ;And FindInjury(cyc)=<1 And charHealth(pChar(cyc))>100
   If pAnim(cyc)<20 And weapHold(weapType(pHolding(cyc)))<>3 Then ChangeAnim(cyc,142)
   pClamberState(cyc)=0
  EndIf
  ;attacks
  If cAttack(cyc)=1 And pAnim(cyc)<20
   If NearGrounded(cyc,30)
    anim=64 ;stomp
   Else
    anim=61 ;lower attack
    If (pControl(cyc)>0 And DirPressed(cyc)) Or (pControl(cyc)=0 And cAttackAgenda(cyc)>0) Then anim=60 ;upper attack
    If pFoc(cyc)>0
     If AttackViable(pFoc(cyc))=2 And pY#(pFoc(cyc))<pY#(cyc)+TranslateHeight#(cyc,attackHeight#(2)) Then anim=61 ;force low
    EndIf
    If cRun(cyc)=1 Then anim=62 ;big attack
    If pAnim(cyc)=12 And pAnimTim(cyc)=>5 Then anim=63 ;running attack
   EndIf
   If anim>0 Then ChangeAnim(cyc,anim)
  EndIf
  ;manipulation 
  pReachAgenda(cyc)=pReachAgenda(cyc)-1
  If pReachAgenda(cyc)<0 Then pReachAgenda(cyc)=0
  If (pControl(cyc)>0 And cManipulate(cyc) And charPower(pChar(cyc))<>7) Or ((pControl(cyc)=0 Or gamPromo>0) And pReachAgenda(cyc)>0) 
   If pAnim(cyc)<20 Then ChangeAnim(cyc,25)
  EndIf 
  ;sit down
  If (pControl(cyc)>0 And cMeditate(cyc)) Or (pControl(cyc)=0 And pSitAgenda(cyc)=>50) 
   anim=20
   If (pChar(cyc)=charStar And powerLearned(1)>0) Or pChar(cyc)=charJesus Or pChar(cyc)=charSatan Or charRole(pChar(cyc))=2 Then anim=190
   If pAnim(cyc)<20 Then ChangeAnim(cyc,anim)
  EndIf
  ;random gestures
  If pAnim(cyc)<20 And pControl(cyc)=0 And pFoc(cyc)>0 And InProximity(cyc,pFoc(cyc),50) And FindActor(cyc)=0 And weapHold(weapType(pHolding(cyc)))<>3
   If InLine(cyc,p(pFoc(cyc)),90)
    randy=Rnd(0,1000)
    If randy=<1
     anim=Rnd(175,188)
     If anim<180 Then anim=180
     ChangeAnim(cyc,anim) : pPromoStance(cyc)=Rnd(1,5)
    EndIf
    If charRole(pChar(cyc))=1
     randy=Rnd(0,10000)
     If randy=<1 And pAnim(cyc)<20 Then InstantTurn(cyc,p(pFoc(cyc))) : ChangeAnim(cyc,186)
    EndIf
   EndIf
  EndIf
  ;trigger hugs
  randy=Rnd(0,1000)
  If randy=<1 Or pControl(cyc)>0 Or pChar(cyc)=charJesus
   If pAnim(cyc)=>11 And pAnim(cyc)=<12 And charRole(pChar(cyc))<>1 And FindActor(cyc)=0 And UnderArrest(cyc)=0
    v=pFoc(cyc)
    If v>0 And pFoc(v)=cyc
     logic=1
     If charAngerTim(pChar(cyc),pChar(v))>0 Then logic=0
     If logic=1 And cyc<>v And InProximity(cyc,v,10) And pY#(cyc)>pY#(v)-2 And pY#(cyc)<pY#(v)+2 And pAnim(v)<20 And pDizzyTim(v)=0 And pBlindTim(v)=0 And FindActor(v)=0 And UnderArrest(v)=0
      If InLine(cyc,p(v),25) And InLine(v,p(cyc),25)
       pHugging(cyc)=v : ChangeAnim(cyc,30) : InstantTurn(cyc,p(v))
       pHugging(v)=cyc : ChangeAnim(v,31) : InstantTurn(v,p(cyc))
      EndIf
     EndIf
    EndIf
   EndIf
  EndIf
  ;ITEM INTERACTION
  If cPickUp(cyc)=1 And pAnim(cyc)<20
   ;handover
   handover=FindRecipient(cyc)
   If handover>0 Then HandOver(cyc,handover)
   ;consume
   If pAnim(cyc)<20 And pControl(cyc)>0 And pHolding(cyc)>0 And optEasyEat=1
    If weapPurpose(weapType(pHolding(cyc)))=1 Or weapPurpose(weapType(pHolding(cyc)))=2 Or weapPurpose(weapType(pHolding(cyc)))=5 ;Or charPower(pChar(cyc))=2
     ChangeAnim(cyc,56)
    EndIf
   EndIf 
   ;throw
   If ((pControl(cyc)>0 And DirPressed(cyc)) Or (pControl(cyc)=0 And cThrowAgenda(cyc)=1))
    If pAnim(cyc)<20 And pHolding(cyc)>0 And weapHold(weapType(pHolding(cyc)))<>3 Then ChangeAnim(cyc,53)
   EndIf
   ;forecast weapon pick-up
   picker=0
   If pHolding(cyc)=0 And pAnim(cyc)<20
    v=NearestWeapon(cyc)
    range#=10+weapSize#(weapType(v)) 
    If weapY#(v)>pY#(cyc)+10 Then range#=range#+10
    If weapCarrier(v)>0 Then range#=20+(weapSize#(weapType(v))/2)
    If WeaponProximity(cyc,v,range#) Then picker=v
    If pControl(cyc)=0 And pAgenda(cyc)=20 And pWeapFoc(cyc)>0 Then picker=pWeapFoc(cyc)
   EndIf
   ;drop weapon
   If pHolding(cyc)>0 And pAnim(cyc)<20 And picker=0 Then ChangeAnim(cyc,52)
   ;execute weapon pick-up
   v=picker
   If v=0 And pAnim(cyc)<20 Then v=NearestWeapon(cyc)
   If v>0 And pAnim(cyc)<20 And weapCarrier(v)=0 
    InstantTurn(cyc,weap(v))
    If weapY#(v)>pY#(cyc)+TranslateHeight#(cyc,15) Then anim=51 Else anim=50
    ChangeAnim(cyc,anim) : pDrinkAgenda(cyc)=0
   EndIf
   If v>0 And pAnim(cyc)<20 And weapCarrier(v)>0
    InstantTurn(cyc,pLimb(weapCarrier(v),21))
    If pLimbY#(weapCarrier(v),21)>pY#(cyc)+TranslateHeight#(cyc,15) Then anim=51 Else anim=50
    ChangeAnim(cyc,anim) : pDrinkAgenda(cyc)=0
   EndIf
   If v=0 And pAnim(cyc)<20 Then ChangeAnim(cyc,50) : pDrinkAgenda(cyc)=0
  EndIf
 EndIf
End Function

;--------------------------------------------------------------
;////////////////// RELATED FUNCTIONS /////////////////////////
;--------------------------------------------------------------

;RESET INPUT
Function ResetInput(cyc) 
 ;directions
 cUp(cyc)=0 : cDown(cyc)=0
 cLeft(cyc)=0 : cRight(cyc)=0
 ;commands 
 cAttack(cyc)=0 : cManipulate(cyc)=0
 cRun(cyc)=0 : cPickUp(cyc)=0
 cMeditate(cyc)=0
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
 If cAttack(cyc)=1 Or cRun(cyc)=1 Or cManipulate(cyc)=1 Or cPickUp(cyc)=1 Or cMeditate(cyc)=1 Then value=1
 Return value
End Function

;FIND DESIRED ANGLE
Function RequestAngle#(cyc)
 ;get orientation
 orient#=EntityYaw#(cam)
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
 orient#=EntityYaw#(cam) 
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

;IN PROXIMITY OF OTHER PLAYER?
Function InProximity(cyc,v,range#)
 value=0
 If cyc>0 And v>0
  If pY#(v)>pY#(cyc)-45 And pY#(v)<pY#(cyc)+45
   If pX#(cyc)>pX#(v)-range# And pX#(cyc)<pX#(v)+range# And pZ#(cyc)>pZ#(v)-range# And pZ#(cyc)<pZ#(v)+range# Then value=1
  EndIf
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

;FIND DISTURBANCES
Function FindDisturbance(cyc)
 disturbed=0
 For v=1 To no_plays
  If (pFoc(cyc)=v Or pFoc(v)=cyc) And InProximity(cyc,v,30)
   If pChar(cyc)=charSpouse(pChar(v)) Or pChar(cyc)=charFather(pChar(v)) Or pChar(cyc)=charMother(pChar(v))
    disturbed=1 
   EndIf
  EndIf
 Next
 Return disturbed
End Function

;NEAR GROUNDED OPPONENT?
Function NearGrounded(cyc,range#)
 ;extend range
 If pHolding(cyc)>0 And weapHold(weapType(pHolding(cyc)))=1
  range#=range#+weapSize#(weapType(pHolding(cyc)))
 EndIf
 ;check target
 value=0
 If pFoc(cyc)>0
  v=pFoc(cyc)
  If InProximity(cyc,v,range#) And pY#(v)>pY#(cyc)-10 And pY#(v)<pY#(cyc)+10 
   If AttackViable(v)=>3 And AttackViable(v)=<4 Then value=1
   If pAnim(v)=>120 And pAnim(v)=<139 And pAnim(v)<>123 And pAnim(v)<>126
    If pAnimTim(v)>20 Then value=1
   EndIf
  EndIf
 Else
  ;check all targets
  For v=1 To no_plays
   If cyc<>v And InProximity(cyc,v,range#) And pY#(v)>pY#(cyc)-10 And pY#(v)<pY#(cyc)+10 And AttackViable(v)=>3 And AttackViable(v)=<4
    If InLine(cyc,FindChild(p(v),"Hips"),45) Or InProximity(cyc,v,8) Then value=1
   EndIf
  Next
 EndIf
 Return value
End Function

;FIND NEAREST PERSON
Function NearestPerson(cyc,limit#) 
 value=0 : hi#=9999
 For v=1 To no_plays
  If cyc<>v And (charVisibility(pChar(v))>0.5 Or pChar(cyc)=charJesus)
   distance#=GetDistance#(pX#(cyc),pZ#(cyc),pX#(v),pZ#(v)) 
   If GetDiff#(pY#(cyc),pY#(v))>30 Then distance#=distance#+(GetDiff#(pY#(cyc),pY#(v))/2)
   If charAngerTim(pChar(cyc),pChar(v))>0 Or charAngerTim(pChar(v),pChar(cyc))>0 Then distance#=distance#/2
   If charRelationship(pChar(cyc),pChar(v))>0 And charAngerTim(pChar(cyc),pChar(v))=0 Then distance#=distance#*2
   If AtWar(cyc) And charRole(pChar(v))=charRole(pChar(cyc)) Then distance#=distance#*2
   If AtWar(cyc) And (pAnim(v)=162 Or pAnim(v)=163) Then distance#=distance#*2
   If distance#<hi#
    If InLine(cyc,p(v),90)=0 Then distance#=distance#*2
   EndIf
   If distance#<hi# And (distance#<limit# Or limit#=0) Then value=v : hi#=distance#
  EndIf
 Next
 Return value
End Function

;MANAGE RELATIONSHIPS
Function ManageRelationships(cyc)
 ;anger
 If FindActor(cyc)=0
  For v=1 To no_plays
   charAngerTim(pChar(cyc),pChar(v))=charAngerTim(pChar(cyc),pChar(v))-1
   If AttackViable(v)=>3 Then charAngerTim(pChar(cyc),pChar(v))=charAngerTim(pChar(cyc),pChar(v))-1
   If charRole(pChar(v))=1 Then charAngerTim(pChar(cyc),pChar(v))=charAngerTim(pChar(cyc),pChar(v))-1
   If pHolding(v)>0 And (weapPurpose(weapType(pHolding(v)))=0 Or weapPurpose(weapType(pHolding(v)))=3)
    charAngerTim(pChar(cyc),pChar(v))=charAngerTim(pChar(cyc),pChar(v))-1
   EndIf
   If gamPromo>0 Then charAngerTim(pChar(cyc),pChar(v))=charAngerTim(pChar(cyc),pChar(v))-1
   If charAngerTim(pChar(cyc),pChar(v))<0 Then charAngerTim(pChar(cyc),pChar(v))=0
   If AtWar(cyc) 
    If charRole(pChar(cyc))=2 And charRole(pChar(v))=1 Then charAngerTim(pChar(cyc),pChar(v))=100
    If charRole(pChar(cyc))=1 And charRole(pChar(v))=2 Then charAngerTim(pChar(cyc),pChar(v))=100 
   EndIf
  Next
 EndIf
 ;react to star
 FindIssues(cyc,charPlayer(charStar))
 ;focus
 If FindActor(cyc)=0 Then pFocBlock(cyc)=pFocBlock(cyc)-1
 If pFocBlock(cyc)<0 Then pFocBlock(cyc)=0 
 If pFocBlock(cyc)=0 And FindActor(cyc)=0
  pFoc(cyc)=NearestPerson(cyc,100) 
  If charPower(pChar(cyc))=14 And charOvershadow(pChar(cyc))>0 And charOvershadow(pChar(cyc))<>pChar(cyc)
   pFoc(cyc)=charPlayer(charOvershadow(pChar(cyc)))
  EndIf
 EndIf
 If pFoc(cyc)>0 And charVisibility#(pChar(pFoc(cyc)))<0.5 And pChar(cyc)<>charJesus Then pFoc(cyc)=0
 ;spontaneous anger
 v=pFoc(cyc)
 If pControl(cyc)=0 And v>0 And charAngerTim(pChar(cyc),pChar(v))=0 And InProximity(cyc,v,50) And gamPromo=0
  chance=10000
  If pChar(v)<>charStar Then chance=chance*100
  If pHolding(v)>0 And (weapPurpose(weapType(pHolding(v)))=0 Or weapPurpose(weapType(pHolding(v)))=3) Then chance=chance*2
  If gamStory=>6 And gamStory=<50 And charRole(pChar(v))=2
   If charRole(pChar(cyc))=0 And gamLocation<>17 And gamLocation<>6 Then chance=chance/2
   If charRole(pChar(cyc))=1 Then chance=chance/10
  EndIf
  randy=Rnd(0,chance)
  If randy=<1 And charRelationship(pChar(cyc),pChar(v))=0 Then charAngerTim(pChar(cyc),pChar(v))=Rnd(0,1000)
  If randy=<10 And charRelationship(pChar(cyc),pChar(v))<0 Then charAngerTim(pChar(cyc),pChar(v))=Rnd(0,1000)
 EndIf
 ;deliver spontaneous promos
 v=charPlayer(charStar)
 If gotim>50 And gamPromo=0 And gamTrial=0 And promoDelay=0
  If InProximity(cyc,v,50) And cyc<>v And charHealth(pChar(cyc))>0 And charHealth(pChar(v))>0 And charVisibility(pChar(v))>0.5
   RevisePromo(cyc)
   If charPromo(pChar(cyc))=116
    kid=0
    For count=1 To no_plays
     If charFather(pChar(count))=charStar Then kid=count
    Next
    If kid>0 And InProximity(cyc,kid,30) Then TriggerPromo(charPromo(pChar(cyc)),v,cyc,kid) : charPromo(pChar(cyc))=0
   Else
    If charPromo(pChar(cyc))>0 Then TriggerPromo(charPromo(pChar(cyc)),v,cyc,0) : charPromo(pChar(cyc))=0
   EndIf
  EndIf
 EndIf
End Function

;IDENTIFY FRIENDLY RELATIONSHIP
Function Friendly(cyc,v)
 friendly=0
 If charAngerTim(pChar(cyc),pChar(v))=0
  If charRelationship(pChar(cyc),pChar(v))>0 Then friendly=1
  If charRole(pChar(cyc))=charRole(pChar(v)) Then friendly=1
 EndIf
 Return friendly
End Function

;FIND CONSEQUENCES (of action)
Function FindConsequences(cyc,v,crime) ;1=assault, 2=theft, 3=miracles
 If v>0
  ;anger victim 
  If charVisibility#(pChar(cyc))>0.5
   charAttacker(pChar(v))=pChar(cyc)
   pAgenda(v)=1 : pFoc(v)=cyc : pFocBlock(v)=100
   If crime=2 And pHolding(cyc)>0 Then pAgenda(v)=20 : pWeapFoc(v)=pHolding(cyc)
   pSubX#(v)=9999 : pSubZ#(v)=9999 
   If charAngerTim(pChar(v),pChar(cyc))=0 Then charAngerTim(pChar(v),pChar(cyc))=Rnd(0,100)
   If (crime=2 And charRole(pChar(cyc))<>1) Or (charRole(pChar(v))=1 And charRole(pChar(cyc))=0)
    charAngerTim(pChar(v),pChar(cyc))=charAngerTim(pChar(v),pChar(cyc))*10
   EndIf
  Else 
   blame=NearestPerson(v,100) 
   If blame>0
    pAgenda(v)=1 : pFoc(v)=blame : pFocBlock(v)=100
    pSubX#(v)=9999 : pSubZ#(v)=9999 
    If charAngerTim(pChar(v),pChar(blame))<100 Then charAngerTim(pChar(v),pChar(blame))=100
   EndIf
  EndIf
  ;psychological effects
  If crime=1
   randy=Rnd(0,20)
   If randy=<1 And charVisibility#(pChar(cyc))>0.5 Then charRelationship(pChar(v),pChar(cyc))=-1 
   If charMind(pChar(cyc))>0 Then charMind(pChar(cyc))=charMind(pChar(cyc))+10
   If AtWar(cyc)=0 Then charSoul(pChar(cyc))=charSoul(pChar(cyc))-50
   If charMind(pChar(v))>0 Then charMind(pChar(v))=charMind(pChar(v))-25
   charSoul(pChar(v))=charSoul(pChar(v))+10
  EndIf 
  If crime=2
   randy=Rnd(0,10)
   If randy=<1 And charVisibility#(pChar(cyc))>0.5 Then charRelationship(pChar(v),pChar(cyc))=-1 
   If charMind(pChar(cyc))>0 Then charMind(pChar(cyc))=charMind(pChar(cyc))+50
   If AtWar(cyc)=0 Then charSoul(pChar(cyc))=charSoul(pChar(cyc))-100
   If charMind(pChar(v))>0 Then charMind(pChar(v))=charMind(pChar(v))-100
   charSoul(pChar(v))=charSoul(pChar(v))+25
  EndIf
  ;trigger promos
  If pChar(cyc)=charStar And charVisibility#(pChar(cyc))>0.5 And charVisibility#(pChar(v))>0.5 And pDizzyTim(v)=0 And pBlindTim(v)=0
   If gamPromo=0 And charPromo(pChar(v))=0 And promoDelay=0
    If pChar(v)=charJesus Or charRole(pChar(v))=2
     If crime=1 And promoUsed(124)=0 Then charPromo(pChar(v))=124 : charPromoVariable(pChar(v))=pChar(v)
     If crime=2 And weapHold(weapType(pHolding(v)))<>3 And promoUsed(126)=0 Then charPromo(pChar(v))=126 : charPromoVariable(pChar(v))=pHolding(v)
    Else
     randy=Rnd(0,25)
     If randy=<1 And crime=<2 And charAttacker(pChar(cyc))<>pChar(v) And promoBlock(122)=0 Then charPromo(pChar(v))=122
     randy=Rnd(0,5)
     If randy=<1 And crime=2 And weapHold(weapType(pHolding(v)))<>3 And promoBlock(117)=0 Then charPromo(pChar(v))=117 : charPromoVariable(pChar(v))=pHolding(v)
    EndIf
    If charRole(pChar(v))=1 And areaWarrant(gamLocation)=0 And FindPrison(cyc,1)=0
     randy=Rnd(0,100)
     If randy=<10 And crime=<2 And promoBlock(107)=0 Then charPromo(pChar(v))=107
     If randy=<1 And crime=3 And promoBlock(108)=0 Then charPromo(pChar(v))=108
    EndIf
   EndIf
   If charRole(pChar(v))=1 And FindPrison(cyc,1)=0
    randy=Rnd(0,500)
    If randy=<10 And crime=1 And areaWarrant(gamLocation)<3 Then areaWarrant(gamLocation)=3
    If randy=<100 And crime=2 And areaWarrant(gamLocation)<2 Then areaWarrant(gamLocation)=2
    If randy=<1 And crime=3 And areaWarrant(gamLocation)<4 Then areaWarrant(gamLocation)=4
   EndIf
  EndIf
 EndIf
 ;stimulate witnesses
 excluded=0
 If pChar(cyc)=charSlaveMaster And pChar(v)=charSlave Then excluded=1
 If pChar(cyc)=charWomanAbuser And pChar(v)=charWoman Then excluded=1
 If pChar(cyc)=charChildAbuser And pChar(v)=charChild Then excluded=1
 If pChar(cyc)=charVictim And pChar(v)=charCriminal Then excluded=1
 If gamStory=51 And pChar(v)=charPilate Then excluded=1 
 If gamStory=54 And pChar(v)=charSatan Then excluded=1 
If charVisibility#(pChar(cyc))>0.5 And AtWar(cyc)=0 And excluded=0
 For witness=1 To no_plays
  If witness<>cyc And witness<>v And pChar(witness)<>charStar And HeadViable(witness) And InProximity(witness,cyc,100) And charVisibility#(pChar(witness))>0.5
   If InLine(witness,p(cyc),90)
    ;anger friends
    If (v>0 And Friendly(witness,v)>0 And Friendly(witness,cyc)=0) Or (charRole(pChar(witness))=1 And charRole(pChar(cyc))<>1)   
     If pFoc(witness)<>cyc Then pSubX#(witness)=9999 : pSubZ#(witness)=9999
     pAgenda(witness)=1 : pSitAgenda(witness)=0
     pFoc(witness)=cyc : pFocBlock(witness)=100 
     If crime=2 And pHolding(cyc)>0 Then pAgenda(witness)=20 : pWeapFoc(v)=pHolding(cyc)  
     If charAngerTim(pChar(witness),pChar(cyc))=0 Then charAngerTim(pChar(witness),pChar(cyc))=Rnd(0,100)
     If crime=2 Then charAngerTim(pChar(witness),pChar(cyc))=charAngerTim(pChar(witness),pChar(cyc))*2
     If pChar(cyc)=charStar
      If gamPromo=0 And charPromo(pChar(witness))=0 And promoDelay=0
       randy=Rnd(0,10)
       If randy=<1 And v>0 And crime=<2 And promoBlock(121)=0 Then charPromo(pChar(witness))=121 : charPromoVariable(pChar(witness))=pChar(v)
       If charRole(pChar(witness))=1 And FindPrison(cyc,1)=0 And areaWarrant(gamLocation)=0
        randy=Rnd(0,500)
        If randy=<10 And crime=1 And charRole(pChar(v))=0 And promoBlock(106)=0 Then charPromo(pChar(witness))=106
        If randy=<10 And crime=1 And charRole(pChar(v))=1 And promoBlock(107)=0 Then charPromo(pChar(witness))=107
        If randy=<100 And crime=2 And promoBlock(105)=0 Then charPromo(pChar(witness))=105 : charPromoVariable(pChar(witness))=pHolding(v)
        If randy=<1 And crime=3 And promoBlock(108)=0 Then charPromo(pChar(witness))=108
       EndIf 
      EndIf
      If charRole(pChar(witness))=1 And FindPrison(cyc,1)=0
       randy=Rnd(0,5000)
       If randy=<100 And crime=1 And areaWarrant(gamLocation)<3 Then areaWarrant(gamLocation)=3
       If randy=<1000 And crime=2 And areaWarrant(gamLocation)<2 Then areaWarrant(gamLocation)=2
       If randy=<1 And crime=3 And areaWarrant(gamLocation)<4 Then areaWarrant(gamLocation)=4
      EndIf
     EndIf
    EndIf
    ;amaze all
    randy=Rnd(0,10)
    If randy=<1 And crime=3 And pChar(witness)<>charJesus
     If pFoc(witness)<>cyc Then pSubX#(witness)=9999 : pSubZ#(witness)=9999
     pAgenda(witness)=1 : pSitAgenda(witness)=0
     pFoc(witness)=cyc : pFocBlock(witness)=250
    EndIf
    ;inspire advice
    If pChar(witness)=charJesus Or charRole(pChar(witness))=2
     If InProximity(witness,cyc,50) And gamPromo=0 And charPromo(pChar(witness))=0 And promoDelay=0
      randy=Rnd(0,50)
      If randy=<1 And pChar(v)=charStar And crime=<2 And promoUsed(123)=0 Then charPromo(pChar(witness))=123 : charPromoVariable(pChar(witness))=pChar(cyc)
      If randy=<1 And pChar(cyc)=charStar And crime=<2 And promoUsed(124)=0 Then charPromo(pChar(witness))=124 : charPromoVariable(pChar(witness))=pChar(v)
      If randy=<10 And pChar(v)=charStar And crime=2 And promoUsed(125)=0 Then charPromo(pChar(witness))=125 : charPromoVariable(pChar(witness))=pChar(cyc)
      If randy=<10 And pChar(cyc)=charStar And crime=2 And promoUsed(126)=0 Then charPromo(pChar(witness))=126 : charPromoVariable(pChar(witness))=pHolding(v)
     EndIf
    EndIf
   EndIf
  EndIf
  ;calm down after intervention
  If charRole(pChar(cyc))=1 And charRole(pChar(v))=0
   charAngerTim(pChar(v),witness)=charAngerTim(pChar(v),witness)/2
  EndIf
 Next
EndIf
End Function

;MAKE OTHER CHARACTERS REACT TO STAR
Function FindIssues(cyc,v)
 If cyc<>v And pChar(cyc)<>charStar And gamPromo=0 And HeadViable(cyc) And InProximity(cyc,v,100) And charVisibility#(pChar(v))>0.5 And charHealth(pChar(v))>0 And charCrucified(pChar(v))=0
  If InLine(cyc,p(v),90)
   ;law enforcement
   If charRole(pChar(cyc))=1 And charRole(pChar(v))<>1 And FindPrison(v,1)=0 And AtWar(cyc)=0 And AtWar(v)=0
    alert=0
    ;up during the night
    If pAnim(v)<20 And gamClock=>14000 And gamClock=<17000 And gamStory=<50
     randy=Rnd(0,1000)
     If randy=<1 Or (randy=<10 And promoUsed(103)=0)
      If pChar(v)=charStar And gamPromo=0 And charPromo(pChar(cyc))=0 And promoDelay=0 And areaWarrant(gamLocation)=0
       If promoBlock(103)=0 Then charPromo(pChar(cyc))=103 
      EndIf
     EndIf 
     If randy=<10 Then alert=1
    EndIf
    ;resting during the day
    If gamClock=>3000 And gamClock=<8000 And (pScar(cyc,40)=<4 Or pScar(cyc,43)=<4) And gamStory=<50
     If (pAnim(v)=21 Or pAnim(v)=23 Or pAnim(v)=24 Or pAnim(v)=150 Or pAnim(v)=152 Or pAnim(v)=154 Or pAnim(v)=156) And pDT(v)=0
      randy=Rnd(0,1000)
      If randy=<1 Or (randy=<10 And promoUsed(104)=0)
       If pChar(v)=charStar And gamPromo=0 And charPromo(pChar(cyc))=0 And promoDelay=0 And areaWarrant(gamLocation)=0
        If promoBlock(104)=0 Then charPromo(pChar(cyc))=104
       EndIf
      EndIf
      If randy=<10 Then alert=1
     EndIf
    EndIf
    ;carrying a weapon
    If pHolding(v)>0 And (weapPurpose(weapType(pHolding(v)))=0 Or weapPurpose(weapType(pHolding(v)))=3) And InProximity(cyc,v,50)
     randy=Rnd(0,1000)
     If randy=<1 Or (randy=<10 And weapPurpose(weapType(pHolding(v)))=3)
      If pChar(v)=charStar And gamPromo=0 And charPromo(pChar(cyc))=0 And promoDelay=0 And areaWarrant(gamLocation)=0
       If promoBlock(102)=0 Then charPromo(pChar(cyc))=102 : charPromoVariable(pChar(cyc))=pHolding(v)
      EndIf
     EndIf
     If randy=<1 Or (randy=<10 And weapPurpose(weapType(pHolding(v)))=3)
      If charAngerTim(pChar(cyc),pChar(v))=0 Then charAngerTim(pChar(cyc),pChar(v))=Rnd(0,100)
      If pHolding(cyc)=0 Then pAgenda(cyc)=20 : pWeapFoc(cyc)=pHolding(v)
      alert=1
     EndIf
    EndIf
    ;wanted!
    If pChar(v)=charStar And areaWarrant(gamLocation)>0 And charCrucified(charStar)=0
     If AttackViable(v)=>3 And charAttacker(pChar(v))=pChar(cyc) And InProximity(cyc,v,30) 
      If promoBlock(110)=0 Then charPromo(pChar(cyc))=110
     EndIf
     alert=1
    EndIf
    ;stimulate
    If alert>0
     If pFoc(cyc)<>v Then pSubX#(cyc)=9999 : pSubZ#(cyc)=9999
     pAgenda(cyc)=1 : pSitAgenda(cyc)=0
     pFoc(cyc)=v : pFocBlock(cyc)=100   
    EndIf
   EndIf
   ;spontaneous conversations
   If pChar(v)=charStar And InProximity(cyc,v,50) And gamPromo=0 And charPromo(pChar(cyc))=0 And promoDelay=0
    ;civilian warns of arrest
    randy=Rnd(0,1000)
    If randy=<1 And areaWarrant(gamLocation)>0 And charRole(pChar(cyc))=0 And pChar(cyc)<>charJesus And charAngerTim(pChar(cyc),pChar(v))=0
     If promoBlock(109)=0 Then charPromo(pChar(cyc))=109
    EndIf
    ;lead rebellion
    randy=Rnd(0,100000)
    If randy=<1 And charRole(pChar(cyc))=0 And charRole(pChar(v))<>1 And pChar(cyc)<>charJesus And DeathViable(pChar(cyc)) And charAngerTim(pChar(cyc),pChar(v))=0 And gamStory=>3 And gamStory=<50
     If promoBlock(143)=0 And CountPopulation(gamLocation,1)>1 Then charPromo(pChar(cyc))=143
    EndIf
    ;mocked for no power
    randy=Rnd(0,1000)
    If randy=<1 And pAnim(v)=25 And charPower(pChar(v))=0 And pChar(cyc)<>charJesus And DeathViable(pChar(cyc))
     If promoBlock(142)=0 Then charPromo(pChar(cyc))=142
    EndIf
    ;demand for a miracle
    randy=Rnd(0,100000)
    If randy=<1 And powerLearned(1)>0 And pAnim(v)<20 And charRelationship(pChar(cyc),pChar(v))=<0 And charRole(pChar(cyc))=0 And pChar(cyc)<>charJesus And DeathViable(pChar(cyc))
     If promoBlock(148)=0 Then charPromo(pChar(cyc))=148
    EndIf
    ;denying jesus
    If charRole(pChar(cyc))=1 Then randy=Rnd(0,1000) Else randy=Rnd(0,10000)
    If randy=<1 And charRole(pChar(v))=2 And pChar(cyc)<>charJesus And pChar(cyc)<>charPilate And charRole(pChar(cyc))<2 And DeathViable(pChar(cyc)) And charRelationship(pChar(cyc),pChar(v))=<0 And gamStory=>3 And gamStory=<50
     If promoBlock(135)=0 Then charPromo(pChar(cyc))=135
    EndIf
    ;caught praying
    If gamStory=>10 And pAnim(v)=>193 And pAnim(v)=<195
     ;group meditation
     randy=Rnd(0,10000)
     If randy=<1 And pAnim(cyc)<20 And charRole(pChar(cyc))=2 And pChar(cyc)<>charJesus And charAngerTim(pChar(cyc),pChar(v))=0
      If promoBlock(152)=0 Then charPromo(pChar(cyc))=152
     EndIf
     ;convert another 
     randy=Rnd(0,10000)
     If randy=<1 And charRole(pChar(cyc))<2 And charAngerTim(pChar(cyc),pChar(v))=0 And pChar(cyc)<>charPilate And pChar(cyc)<>charSatan
      If promoBlock(181)=0 Then charPromo(pChar(cyc))=181
     EndIf
     ;persecuted
     If charRole(pChar(cyc))=1 Then randy=Rnd(0,100) Else randy=Rnd(0,1000)
     If randy=<1 And charRole(pChar(cyc))<2 And gamStory=<50 
      If promoBlock(136)=0 Then charPromo(pChar(cyc))=136
     EndIf
    EndIf
    ;dressed as muslim
    If charRole(pChar(cyc))=1 Then randy=Rnd(0,1000) Else randy=Rnd(0,10000)
    If randy=<1 And charUpperCostume(pChar(cyc))=5 And charRole(pChar(cyc))<2 And gamStory=>17 And gamStory=<50
     If promoBlock(137)=0 Then charPromo(pChar(cyc))=137
    EndIf
    ;warning from the cross
    randy=Rnd(0,1000)
    If randy=<1 And charCrucified(pChar(cyc))>0 And charHealth(pChar(cyc))>0 And pChar(cyc)<>charJesus
     If promoUsed(156)=0 Then charPromo(pChar(cyc))=156
    EndIf
    ;item issues
    If InProximity(cyc,v,30) And pAnim(cyc)<20 And pAnim(v)<20 And pChar(cyc)<>charJesus
     randy=Rnd(0,1000)
     If randy=<1 And pHolding(v)>0 And pHolding(cyc)=0 And weapHold(weapType(pHolding(v)))<>3 And charAngerTim(pChar(cyc),pChar(v))=0 And pScar(cyc,21)=<4 And charRole(pChar(cyc))<2 
      If promoBlock(118)=0 Then charPromo(pChar(cyc))=118 : charPromoVariable(pChar(cyc))=pHolding(v) ;demand one
     EndIf
     If randy=2 And pHolding(cyc)>0 And pHolding(v)=0 And weapHold(weapType(pHolding(cyc)))<>3 And charRole(pChar(cyc))=0 And charAngerTim(pChar(cyc),pChar(v))=0
      If promoBlock(119)=0 Then charPromo(pChar(cyc))=119 : charPromoVariable(pChar(cyc))=pHolding(cyc) ;offer one
     EndIf
    EndIf 
    ;drought panic
    If gamStory=29 And promoUsed(157)=0 And gamLocation<>6 And wWaterLevel#<-10
     randy=Rnd(0,1000)
     If randy=<1 And pChar(cyc)<>charJesus And promoBlock(158)=0 Then charPromo(pChar(cyc))=158
    EndIf
    ;flood panic
    If gamStory=>42 And gamStory=<43 And gamLocation<>6 And wWaterLevel#>10
     randy=Rnd(0,1000)
     If randy=<1 And pChar(cyc)<>charJesus And promoBlock(164)=0 Then charPromo(pChar(cyc))=164
    EndIf
    ;take a wife/child
    If DeathViable(pChar(cyc)) And charRole(pChar(cyc))<>1
     chance=100000
     If gamStory=>45 Then chance=chance/10
     If gamStory=45 Then chance=chance/10
     randy=Rnd(0,chance)
     If randy=<1 And charAge(pChar(cyc))=>18 And GetGender(pChar(cyc))=1 And charSpouse(pChar(cyc))=0
      If promoBlock(165)=0 Then charPromo(pChar(cyc))=165
     EndIf
     If randy=>2 And randy=<3 And charAge(pChar(cyc))<18 And charFather(pChar(cyc))=0 And charMother(pChar(cyc))=0
      If promoBlock(166)=0 Then charPromo(pChar(cyc))=166
     EndIf
    EndIf
    ;satanic advice
    If pChar(cyc)=charSatan And gamStory=<53 And promoBlock(127)=0 And promoBlock(128)=0 And promoBlock(129)=0 And promoBlock(130)=0 And promoBlock(131)=0 And promoBlock(132)=0 And promoBlock(133)=0
     randy=Rnd(0,100)
     If randy=0 And powerLearned(1)>0 And charSoul(pChar(cyc))<0 And promoUsed(127)=0 Then charPromo(pChar(cyc))=127 
     If randy=1 And powerLearned(2)>0 And promoUsed(128)=0 Then charPromo(pChar(cyc))=128
     If randy=2 And powerLearned(4)>0 And promoUsed(129)=0 Then charPromo(pChar(cyc))=129 
     If randy=3 And powerLearned(5)>0 And promoUsed(130)=0 Then charPromo(pChar(cyc))=130
     If randy=4 And powerLearned(6)>0 And promoUsed(131)=0 Then charPromo(pChar(cyc))=131 
     If randy=5 And powerLearned(17)>0 And promoUsed(132)=0 Then charPromo(pChar(cyc))=132
     If randy=6 And powerLearned(18)>0 And promoUsed(133)=0 Then charPromo(pChar(cyc))=133 
    EndIf
   EndIf
  EndIf
 EndIf
End Function

;ATTACK SENSIBLE?
Function AttackSensible(cyc,v)
 sensible=1
 If charMind(pChar(cyc))>0 And pChar(cyc)<>charSatan
  If charAngerTim(pChar(cyc),pChar(v))=<0 Then sensible=0 
  If pChar(cyc)=charJesus Or pChar(cyc)=charChrist Or pChar(cyc)=charChristian Or charRole(pChar(cyc))=2
   excluded=0
   If AtWar(cyc) Then excluded=1
   If pChar(v)=charSatan Then excluded=1 
   If gamStory=14 And pChar(cyc)=charChild And pChar(v)=charChildAbuser Then excluded=1
   If excluded=0 Then sensible=0
  EndIf
  If AtWar(cyc) And charRole(pChar(v))=charRole(pChar(cyc)) Then sensible=0
  If gamStory=36 And gamLocation=4 And charRole(pChar(cyc))=1 Then sensible=0
  If gamStory=>52 And gamLocation=14 Then sensible=0
 EndIf
 If charHealth(pChar(v))=<0 Then sensible=0
 If charVisibility(pChar(v))<0.5 Then sensible=0 
 If FindActor(cyc)>0 Or FindActor(v)>0 Then sensible=0 
 If gamStory=10 And pChar(cyc)=charSlave And pChar(v)=charSlaveMaster Then sensible=0 
 If gamStory=12 And pChar(cyc)=charWoman And pChar(v)=charWomanAbuser Then sensible=0 
 If gamStory=13 And pChar(cyc)=charChild And pChar(v)=charChildAbuser Then sensible=0 
 If gamStory=14 And pChar(cyc)=charChildAbuser And pChar(v)=charChild Then sensible=0
 If gamStory=14 And pChar(cyc)=charCriminal And pChar(v)=charVictim Then sensible=0  
 Return sensible
End Function

;AT WAR?
Function AtWar(cyc)
 war=0
 ;battle of badr
 If gamStory=34 And gamLocation=10
  If charRole(pChar(cyc))=1 And CountInScene(1)>0 And CountInScene(2)>0 Then war=1
  If charRole(pChar(cyc))=2 And CountInScene(2)>0 And CountInScene(1)>0 Then war=1
 EndIf
 ;battle of uhud
 If gamStory=39 And gamLocation=2 
  If charRole(pChar(cyc))>0 And pAnim(charPlayer(charJesus))<>162 And pAnim(charPlayer(charJesus))<>163 Then war=1
 EndIf
 ;march on Mecca
 If gamStory=51 And gamLocation=10 
  If charRole(pChar(cyc))>0 And pAnim(charPlayer(charPilate))<>162 And pAnim(charPlayer(charPilate))<>163 Then war=1
 EndIf
 Return war
End Function
 