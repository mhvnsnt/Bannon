;//////////////////////////////////////////////////////////////////////////////
;------------------------------ REACH: PLAYERS --------------------------------
;//////////////////////////////////////////////////////////////////////////////

;-----------------------------------------------------------------
;//////////////////////// LOAD PLAYERS ///////////////////////////
;-----------------------------------------------------------------
Function LoadPlayers()
 For cyc=1 To no_plays
  ;establish role
  pHeel(cyc)=0
  If pTeam(cyc)=1 Then pRival(cyc)=2
  If pTeam(cyc)=2 Then pRival(cyc)=1
  ;establish costume
  If pRole(cyc)=0 Then pCostume(cyc)=1
  If pRole(cyc)=1 Then pCostume(cyc)=3
  If pRole(cyc)=>2 Or matchLocation>0 Then pCostume(cyc)=2
  If pRole(cyc)=0 And matchGloves=1 Then pGloves(cyc)=1 Else pGloves(cyc)=0
  ;generate model
  MatchLoader("Please Wait","Loading Character "+cyc+" of "+no_plays) 
  p(cyc)=LoadAnimMesh("Characters/Models/Model0"+GetModel(pChar(cyc))+".3ds")
  HideEntity FindChild(p(cyc),"Barbell")
  EntityShininess FindChild(p(cyc),"Trophy"),1.0
  HideEntity FindChild(p(cyc),"Trophy")
  ;apply costume
  ApplyCostume(cyc)
  ;belts
  pChampion(cyc)=0
  If charFed(pChar(cyc))=<3 And charRank(pChar(cyc))=1 And pRole(cyc)<>1 Then pChampion(cyc)=charFed(pChar(cyc))
  ApplyBelt(cyc,pChampion(cyc))
  ;reset scars
  For limb=1 To 50
   pScar(cyc,limb)=0 : pOldScar(cyc,limb)=-1
  Next
  ;load sequences
  LoadSequences(cyc)
  Animate p(cyc),1,0.25,pSeq(cyc,1),0
  ;initial position
  pOutTim(cyc)=0 : pFoc(cyc)=0
  If pRole(cyc)=0
   If pTeam(cyc)=1 Then pZ#(cyc)=410 : pA#(cyc)=180 
   If pTeam(cyc)=2 Then pZ#(cyc)=-410 : pA#(cyc)=0  
   pX#(cyc)=0 : pY#(cyc)=wGround#
  EndIf
  If pRole(cyc)=1  
   pX#(cyc)=-130 : pZ#(cyc)=105
   pY#(cyc)=wGround# : pA#(cyc)=Rnd(0,360)
   pOutTim(cyc)=100
   If game=1 And screenAgenda=13
    Repeat
     pX#(cyc)=Rnd(-60,60) : pZ#(cyc)=Rnd(-60,60)
     pY#(cyc)=wStage# : pA#(cyc)=Rnd(0,360)
    Until (pX#(cyc)<-25 Or pX#(cyc)>25) And (pZ#(cyc)<-25 Or pZ#(cyc)>25)
   EndIf
  EndIf
  If pRole(cyc)=2
   If pTeam(cyc)=1 Then pZ#(cyc)=430 : pA#(cyc)=180  
   If pTeam(cyc)=2 Then pZ#(cyc)=-430 : pA#(cyc)=0   
   pX#(cyc)=Rnd(-20,20) : pY#(cyc)=wGround#
  EndIf
  If matchLocation>0 ;backstage alternatives
   pOutTim(cyc)=100 : pFoc(cyc)=pRival(cyc)
   pY#(cyc)=wGround# : pA#(cyc)=Rnd(0,360)
   If pRole(cyc)=0
    Repeat
     If matchLocation=1 Then pX#(cyc)=Rnd(-120,120) : pZ#(cyc)=Rnd(660,840) 
     If matchLocation=2 Then pX#(cyc)=Rnd(-90,100) : pZ#(cyc)=Rnd(-740,-640)   
    Until (InProximity(cyc,pRival(cyc),50) And InProximity(cyc,pRival(cyc),30)=0) Or cyc=1
   EndIf
   If pRole(cyc)=1 
    If matchLocation=1 Then pX#(cyc)=0 : pZ#(cyc)=500
    If matchLocation=2 Then pX#(cyc)=0 : pZ#(cyc)=-500
   EndIf
   If pRole(cyc)=2
    If pX#(pClient(cyc))<0 Then pX#(cyc)=pX#(pClient(cyc))-20 Else pX#(cyc)=pX#(pClient(cyc))+20 
    If matchLocation=1 
     If pZ#(pClient(cyc))<750 Then pZ#(cyc)=pZ#(pClient(cyc))-20 Else pZ#(cyc)=pZ#(pClient(cyc))+20   
    EndIf
    If matchLocation=2 
     If pZ#(pClient(cyc))<-690 Then pZ#(cyc)=pZ#(pClient(cyc))-20 Else pZ#(cyc)=pZ#(pClient(cyc))+20   
    EndIf  
   EndIf
  EndIf
  If screenAgenda=10 ;sparring alternatives
   pOutTim(cyc)=100 : pFoc(cyc)=pRival(cyc)
   pY#(cyc)=wStage# : pA#(cyc)=Rnd(0,360)
   If pRole(cyc)=0
    If cyc=1 Then pX#(cyc)=-55 : pZ#(cyc)=55 
    If cyc=2 Then pX#(cyc)=55 : pZ#(cyc)=-55
   EndIf
   If pRole(cyc)=2
    If pX#(pClient(cyc))<0 Then pX#(cyc)=pX#(pClient(cyc))+20 Else pX#(cyc)=pX#(pClient(cyc))-20 
    If pZ#(pClient(cyc))<0 Then pZ#(cyc)=pZ#(pClient(cyc))+20 Else pZ#(cyc)=pZ#(pClient(cyc))-20   
   EndIf
  EndIf
  pOldX#(cyc)=pX#(cyc) : pOldZ#(cyc)=pZ#(cyc) : pTA#(cyc)=pA#(cyc)
  PositionEntity p(cyc),pX#(cyc),pY#(cyc),pZ#(cyc)
  RotateEntity p(cyc),0,pA#(cyc),0
  scaler#=0.055+(GetPercent#(charHeight(pChar(cyc)),24)/10000)
  ScaleEntity p(cyc),scaler#,scaler#,scaler# 
  ;reset values
  pOldEyes(cyc)=-1 : pEyes(cyc)=2
  pAnim(cyc)=0 : pAnimTim(cyc)=0
  pDT(cyc)=0 : pHeat(cyc)=50
  pDizzyTim(cyc)=0 : pConcussed(cyc)=0
  pHurtDelay(cyc)=0 : pBlockRange(cyc)=30 
  pThrown(cyc)=0 : pLanded(cyc)=0
  pFalls(cyc)=0 : pCount(cyc)=0
  pHugging(cyc)=0 : pHugTim(cyc)=0
  pRunTim(cyc)=0 : pPlatform(cyc)=0
  pExcusedPlays(cyc)=0 : pExcusedWorld(cyc)=0
  pImmunity(cyc)=0
  ;default health
  pHealth(cyc)=5000*optLength 
  If game=0 And screenAgenda=11 Then pHealth(cyc)=PercentOf#(5000*optLength,cupCharHealth(cupSlot,pChar(cyc)))
  If game=1 Then pHealth(cyc)=PercentOf#(5000*optLength,charHealth(pChar(cyc)))
  For count=0 To 5
   pInjured(cyc,count)=0
   If game=0 And screenAgenda=11 And cupCharInjured(cupSlot,pChar(cyc),count)>0 Then pInjured(cyc,count)=cupCharInjured(cupSlot,pChar(cyc),count) : pHealth(cyc)=2500*optLength
   If game=1 And charInjured(pChar(cyc),count)>0 Then pInjured(cyc,count)=100000 : pHealth(cyc)=2500*optLength
  Next
  If pHealth(cyc)<100 Then pHealth(cyc)=100
  pHealthLimit(cyc)=pHealth(cyc)
  pHP(cyc)=pHealth(cyc)/10 : pShowHP(cyc)=pHP(cyc)
  ;shadows
  LoadShadows(cyc)
  ;clock player status
  If pControl(cyc)>0
   If matchPlayer=0 Then matchPlayer=cyc Else matchMulti=1
  EndIf
 Next
End Function

;LOAD SHADOWS
Function LoadShadows(cyc)
 For limb=1 To 50
  pShadow(cyc,limb)=0
  If (optShadows>0 And limb=36) Or (optShadows=2 And (limb=1 Or (limb=>6 And limb=<8) Or (limb=>19 And limb=<21) Or limb=40 Or limb=41 Or limb=43 Or limb=44))
   ;load sprite
   pShadow(cyc,limb)=LoadSprite("World/Sprites/Shadow.png",2)
   ScaleSprite pShadow(cyc,limb),13,13
   If limb<>36 Then ScaleSprite pShadow(cyc,limb),10,10
   If limb=8 Or limb=21 Or limb=41 Or limb=44 Then ScaleSprite pShadow(cyc,limb),8,8
   RotateEntity pShadow(cyc,limb),90,0,0
   SpriteViewMode pShadow(cyc,limb),2
   ;set transparency
   EntityAlpha pShadow(cyc,limb),0.1
   If optShadows=2 And (limb=36 Or limb=8 Or limb=21) Then EntityAlpha pShadow(cyc,limb),0.2
   If optShadows=1 Then EntityAlpha pShadow(cyc,limb),0.5
   If optShadows=0 Then EntityAlpha pShadow(cyc,limb),0 
   EntityColor pShadow(cyc,limb),10,10,10
  EndIf
 Next 
End Function

;FIND CHARACTER (in cast list)
Function FindCharacter(char)
 value=0
 For v=1 To no_plays
  If pChar(v)=char Then value=1
 Next
 Return value
End Function

;-----------------------------------------------------------------
;///////////////////////// PLAYER CYCLE //////////////////////////
;-----------------------------------------------------------------
Function PlayerCycle()
 For cyc=1 To no_plays
  ;counters
  pFriction(cyc)=pFriction(cyc)-1
  If pFriction(cyc)<0 Then pFriction(cyc)=0
  pImmunity(cyc)=pImmunity(cyc)-1
  If pImmunity(cyc)<0 Then pImmunity(cyc)=0
  pFocTim(cyc)=pFocTim(cyc)-1
  If pFocTim(cyc)<0 Then pFocTim(cyc)=0 
  pSpecialFlash(cyc)=pSpecialFlash(cyc)+1
  If pSpecialFlash(cyc)>10 Then pSpecialFlash(cyc)=0
  ;reset body sway
  pBlockTXA#(cyc)=0 : pBlockTZA#(cyc)=0
  ;make entrance
  ManageEntrance(cyc)
  ;monitor status
  MonitorStatus(cyc)
  ;get input
  If gotim>0
   GetInput(cyc)
   TranslateInput(cyc)
  EndIf
  ;trigger falls
  If KeyDown(207) And pRole(cyc)=0 Then pHP(cyc)=0 : pDT(cyc)=1000
  If GetPunch(cyc)=0 Then pHurtDelay(cyc)=0
  If pHP(cyc)=<0 And CollapseViable(cyc) And pHurtDelay(cyc)=0
   Repeat
    anim=Rnd(69,78) : satisfied=1
    If anim<70 Then anim=70
    If anim=70 Or anim=71 Or anim=72 Or anim=74 Or anim=75
     randy=Rnd(0,1)
     If BlockClear(cyc,pA#(cyc),-20)=0 And (SpillViable(cyc,3)=0 Or randy=0) Then satisfied=0
    Else
     randy=Rnd(0,1)
     If randy=0 And (BlockClear(cyc,pA#(cyc),-20) Or SpillViable(cyc,3)>0) Then satisfied=0
    EndIf
    If (pPunchReceipt(cyc)=>0 And pPunchReceipt(cyc)=<2) Or (pPunchReceipt(cyc)=>5 And pPunchReceipt(cyc)=<8)
     If anim=71 Or anim=74 Then satisfied=0
    EndIf
   Until satisfied=1
   If pPlatform(cyc)=>1 And pPlatform(cyc)=<4
    If pPlatform(cyc)=1 Then pA#(cyc)=180
    If pPlatform(cyc)=2 Then pA#(cyc)=90
    If pPlatform(cyc)=3 Then pA#(cyc)=0
    If pPlatform(cyc)=4 Then pA#(cyc)=270
    anim=82
   EndIf
   ChangeAnim(cyc,anim)
   If pRole(cyc)=0 Then Pop(pRival(cyc),Rnd(2,9),Float(pPopularity(pRival(cyc)))/100)
   If pRole(cyc)=1 Then Pop(0,Rnd(2,9),0)
   If pRecovered(cyc)=1
    If pHeat(cyc)=>50 Then pHeat(cyc)=pHeat(cyc)/2
    pRestoreTim(cyc)=0
    For count=0 To 5
     pOldInjury(cyc,count)=pInjured(cyc,count)
    Next
   EndIf
  EndIf
  ;grounded restoration
  If Grounded(cyc)
   pRestoreTim(cyc)=pRestoreTim(cyc)+1
   If pRestoreTim(cyc)>1000 Then pRestoreTim(cyc)=1000
   pHP(cyc)=PercentOf#(pHealth(cyc)/10,pRestoreTim(cyc)/10)
   If pHP(cyc)<10 Then pHP(cyc)=10
  EndIf
  ;manage animations
  Animations(cyc)
  ;enforce blocks
  EnforceBlocks(cyc)
  ;force focus
  If SwitchViable(cyc)
   If matchState=1 And matchEnter=0 And pRole(cyc)=0 Then pFoc(cyc)=pRival(cyc)
   If matchState=2 Or (matchState=1 And matchEnter=0)
    If pRole(cyc)=0 And pControl(cyc)=0 Then pFoc(cyc)=pRival(cyc)
   EndIf
   If matchState=3 
    If pRole(cyc)=0
     pFoc(cyc)=0
     If pManager(cyc)>0 And (InProximity(cyc,pManager(cyc),30) Or pAnim(cyc)=36) Then pFoc(cyc)=pManager(cyc)
     If InProximity(cyc,pRival(cyc),30) Then pFoc(cyc)=pRival(cyc) 
    EndIf
    If pRole(cyc)=2 Then pFoc(cyc)=pClient(cyc)
   EndIf
   If matchState=5 And matchReferee>0
    If pRole(cyc)<>1 Then pFoc(cyc)=matchReferee
   EndIf
  EndIf
  ;adjust angle
  AdjustAngle(cyc)
  ;bend body
  If pBlockXA#(cyc)<pBlockTXA#(cyc) Then pBlockXA#(cyc)=pBlockXA#(cyc)+1
  If pBlockXA#(cyc)>pBlockTXA#(cyc) Then pBlockXA#(cyc)=pBlockXA#(cyc)-1
  If pBlockXA#(cyc)=>pBlockTXA#(cyc)-1 And pBlockXA#(cyc)=<pBlockTXA#(cyc)+1 Then pBlockXA#(cyc)=pBlockTXA#(cyc)
  If pBlockZA#(cyc)<pBlockTZA#(cyc) Then pBlockZA#(cyc)=pBlockZA#(cyc)+1
  If pBlockZA#(cyc)>pBlockTZA#(cyc) Then pBlockZA#(cyc)=pBlockZA#(cyc)-1 
  If pBlockZA#(cyc)=>pBlockTZA#(cyc)-1 And pBlockZA#(cyc)=<pBlockTZA#(cyc)+1 Then pBlockZA#(cyc)=pBlockTZA#(cyc) 
  ;footsteps
  If pStepTim#(cyc)>30
   If pAnim(cyc)=12 Or pAnim(cyc)=20 Then vol#=1 Else vol#=0
   If InsideRing(pX#(cyc),pZ#(cyc),20) Then stepper=Rnd(3,4) Else stepper=Rnd(5,6)
   ProduceSound(p(cyc),sStep(stepper),22050,vol#)
   pStepTim#(cyc)=0
  EndIf
  ;constant bleeding
  If pScar(cyc,1)>1
   For count=1 To pScar(cyc,1)-1
    limb=FindChild(p(cyc),"Head") 
    chance=10000
    If pAnim(cyc)=>70 And pAnim(cyc)<90 Then chance=chance/100
    randy=Rnd(0,chance)
    If randy=0 Then CreateParticle(EntityX(limb,1),EntityY(limb,1)-3,EntityZ(limb,1),Rnd(0,360),6)
   Next
  EndIf
  ;negate count
  If CountViable(cyc)=0 And pCount(cyc)<10 Then pCount(cyc)=0
  If Grounded(cyc)=0 And (pDizzyTim(cyc)=0 Or Grounded(pRival(cyc)) Or matchState=4) Then pRecovered(cyc)=1
  If InsideRing(pX#(cyc),pZ#(cyc),-15) And pAnim(cyc)<20 Then pFellOutside(cyc)=0
  If matchCountOuts=0 And pPlatform(cyc)=0 Then pFellOutside(cyc)=0
 Next
End Function

;-----------------------------------------------------------------
;////////////////////// RELATED FUNCTIONS ////////////////////////
;-----------------------------------------------------------------

;DISPLAY PLAYERS
Function DisplayPlayers()
 For cyc=1 To no_plays  
  ;scarring
  ManageScars(cyc)
  ;facial expressions
  If GrimaceViable(cyc)=1 Then pSpeaking(cyc)=1 : pEyes(cyc)=charEyes(pChar(cyc))-1
  If GrimaceViable(cyc)=-1 Then pSpeaking(cyc)=1 : pEyes(cyc)=charEyes(pChar(cyc))+1
  If matchState=3 And pRole(cyc)=2 And pFoc(cyc)=pClient(cyc)
   pEyes(cyc)=charEyes(pChar(cyc))+1
   If matchScore(pClient(cyc),matchRound)<matchScore(pRival(pClient(cyc)),matchRound) Then pEyes(cyc)=charEyes(pChar(cyc))-1
   pSpeaking(cyc)=1
  EndIf
  FacialExpressions(cyc) 
  ;update orientation
  FindElevation(cyc)
  pA#(cyc)=CleanAngle(pA#(cyc))
  RotateEntity p(cyc),0,pA#(cyc),0
  PositionEntity p(cyc),pX#(cyc),pY#(cyc)+pElevation#(cyc),pZ#(cyc)
  ;shadows
  For limb=1 To 50
   If pShadow(cyc,limb)>0
    shadowY#=wGround#+0.1
    If RealX#(cyc)=>-119 And RealX#(cyc)=<119 And RealZ#(cyc)=>-119 And RealZ#(cyc)=<119 Then shadowY#=wGround#+1.5
    If InsideRing(RealX#(cyc),RealZ#(cyc),-5) Then shadowY#=wStage#+0.1 
    If pAnim(cyc)=30 Or (pAnim(cyc)=33 And pAnimTim(cyc)>10) Then shadowY#=wGround#+1.5
    PositionEntity pShadow(cyc,limb),EntityX(pLimb(cyc,limb),1),shadowY#,EntityZ(pLimb(cyc,limb),1)
    RotateEntity pShadow(cyc,limb),90,EntityYaw(pLimb(cyc,limb),1),0
   EndIf
  Next
  ;store old position
  pOldX#(cyc)=pX#(cyc)
  pOldZ#(cyc)=pZ#(cyc)
  ;hiding cheat
  ;If KeyDown(87) Then HideEntity p(cyc)
 Next
End Function

;RESET EXPRESSIONS
Function ResetExpressions(cyc) 
 pOldEyes(cyc)=pEyes(cyc)
 pEyes(cyc)=charEyes(pChar(cyc))
 pSpeaking(cyc)=0
End Function

;APPLY FACIAL EXPRESSIONS
Function FacialExpressions(cyc)
 ;eye expressions 
 If pEyes(cyc)<1 Then pEyes(cyc)=1
 If pEyes(cyc)>3 Then pEyes(cyc)=3
 If pEyes(cyc)<>pOldEyes(cyc) And pEyes(cyc)>0
  EntityTexture pLimb(cyc,1),tEyes(pEyes(cyc)),0,3
  pOldEyes(cyc)=pEyes(cyc)
 EndIf
 ;mouth expressions
 If pSpeaking(cyc)=1
  randy=Rnd(0,3)
  If randy=0 Then pMouth(cyc)=Rnd(-2,5)
  If pMouth(cyc)<0 Then pMouth(cyc)=0
  EntityTexture pLimb(cyc,1),tMouth(pMouth(cyc)),0,4
 EndIf
 If pSpeaking(cyc)=0 And pMouth(cyc)>0
  pMouth(cyc)=0
  EntityTexture pLimb(cyc,1),tMouth(0),0,4
 EndIf
End Function

;MAKE CHARACTER SPEAK
Function Speak(cyc,target,expression)
 ;switch focus
 camFoc=cyc : camType=10
 pFoc(cyc)=target
 For v=1 To no_plays
  If v<>cyc Then pFoc(v)=cyc 
 Next
 ;expression
 pSpeaking(cyc)=1
 If expression>0 Then pEyes(cyc)=expression Else pEyes(cyc)=charEyes(pChar(cyc))
 ;subtitle background
 Color 0,0,0
 Rect rX#(0),rY#(480),rX#(800),rY#(600),1
End Function

;GET REAL X#
Function RealX#(cyc)
 x#=pX#(cyc)
 If ProjectedAnim(cyc) Then x#=EntityX(FindChild(p(cyc),"Hips"),1)
 Return x#
End Function

;GET REAL Y#
Function RealY#(cyc)
 y#=pY#(cyc)
 If ProjectedAnim(cyc) Then y#=EntityY(FindChild(p(cyc),"Hips"),1)
 Return y#
End Function

;GET REAL Z#
Function RealZ#(cyc)
 z#=pZ#(cyc)
 If ProjectedAnim(cyc) Then z#=EntityZ(FindChild(p(cyc),"Hips"),1)
 Return z#
End Function

;ENFORCE BLOCKS
Function EnforceBlocks(cyc)
 ;human blocks
 If pExcusedPlays(cyc)=0
  For v=1 To no_plays
   If cyc<>v
    width#=10 : height#=35
    If pOldX#(cyc)>RealX#(v)-width# And pOldX#(cyc)<RealX#(v)+width# And pOldZ#(cyc)>RealZ#(v)-width# And pOldZ#(cyc)<RealZ#(v)+width#
     trapped=1
    Else
     If pX#(cyc)>RealX#(v)-width# And pX#(cyc)<RealX#(v)+width# And pZ#(cyc)>RealZ#(v)-width# And pZ#(cyc)<RealZ#(v)+width# And pY#(cyc)>pY#(v)-height# And pY#(cyc)<pY#(v)+height#
      If pOldX#(cyc)>RealX#(v)-width# And pOldX#(cyc)<RealX#(v)+width# Then pZ#(cyc)=pOldZ#(cyc)
      If pOldZ#(cyc)>RealZ#(v)-width# And pOldZ#(cyc)<RealZ#(v)+width# Then pX#(cyc)=pOldX#(cyc)
     EndIf
    EndIf
   EndIf
  Next
 EndIf
 ;world blocks
 If pExcusedWorld(cyc)=0
  For v=0 To 100
   If blockType(v)>0
    If pOldX#(cyc)=>blockX1#(v) And pOldX#(cyc)=<blockX2#(v) And pOldZ#(cyc)=>blockZ1#(v) And pOldZ#(cyc)=<blockZ2#(v)
     trapped=1
    Else
     If pX#(cyc)=>blockX1#(v) And pX#(cyc)=<blockX2#(v) And pZ#(cyc)=>blockZ1#(v) And pZ#(cyc)=<blockZ2#(v) And pY#(cyc)=>blockY1#(v) And pY#(cyc)=<blockY2#(v)
      If pOldX#(cyc)=>blockX1#(v) And pOldX#(cyc)=<blockX2#(v) Then pZ#(cyc)=pOldZ#(cyc)
	  If pOldZ#(cyc)=>blockZ1#(v) And pOldZ#(cyc)=<blockZ2#(v) Then pX#(cyc)=pOldX#(cyc)
	  If v=>1 And v=<4 And pAnim(cyc)<>98
	   If ropeAnim(v)=0  
	    ropeAnim(v)=RopeSegment(v,pX#(cyc),pZ#(cyc)) : ropeAnimTim(v)=0
	    ;If (pAnim(cyc)=>50 And pAnim(cyc)=<69) Or pAnim(cyc)=41 Or pAnim(cyc)=44 Then ropeAnim(v)=ropeAnim(v)+10
	   EndIf
	  EndIf
     EndIf
    EndIf
   EndIf
  Next
  ;include stools
  If matchState<>2
   CreateBlock(cyc,-64,64,7)
   CreateBlock(cyc,64,-64,7)
  EndIf
 EndIf
 ;apron limits
 If pExcusedWorld(cyc)=0
  If pPlatform(cyc)=1 ;north
   If pX#(cyc)<blockX2#(4)+2 Then pX#(cyc)=blockX2#(4)+2
   If pX#(cyc)>blockX1#(2)-2 Then pX#(cyc)=blockX1#(2)-2
   pZ#(cyc)=81;pOldZ#(cyc)
  EndIf
  If pPlatform(cyc)=2 ;east
   If pZ#(cyc)<blockZ2#(3)+2 Then pZ#(cyc)=blockZ2#(3)+2
   If pZ#(cyc)>blockZ1#(1)-2 Then pZ#(cyc)=blockZ1#(1)-2
   pX#(cyc)=81;pOldX#(cyc)
  EndIf
  If pPlatform(cyc)=3 ;south
   If pX#(cyc)<blockX2#(4)+2 Then pX#(cyc)=blockX2#(4)+2
   If pX#(cyc)>blockX1#(2)-2 Then pX#(cyc)=blockX1#(2)-2
   pZ#(cyc)=-81;pOldZ#(cyc)
  EndIf
  If pPlatform(cyc)=4 ;west
   If pZ#(cyc)<blockZ2#(3)+2 Then pZ#(cyc)=blockZ2#(3)+2
   If pZ#(cyc)>blockZ1#(1)-2 Then pZ#(cyc)=blockZ1#(1)-2
   pX#(cyc)=-81;pOldX#(cyc)
  EndIf
 EndIf
 ;clock nowhere
 If pX#(cyc)>pOldX#(cyc)-(pSpeed#(cyc)/4) And pX#(cyc)<pOldX#(cyc)+(pSpeed#(cyc)/4) And pZ#(cyc)>pOldZ#(cyc)-(pSpeed#(cyc)/4) And pZ#(cyc)<pOldZ#(cyc)+(pSpeed#(cyc)/4)
  If pAnim(cyc)=11 Or pAnim(cyc)=12 Then pNowhere(cyc)=pNowhere(cyc)+2
 EndIf
 ;keep at right height
 If pAnim(cyc)<20
  If InsideRing(pX#(cyc),pZ#(cyc),0) Then pY#(cyc)=wStage# Else pY#(cyc)=wGround# 
  If pY#(cyc)=wGround# Then pPlatform(cyc)=0 
 EndIf
End Function

;CREATE TEMPORARY BLOCK
Function CreateBlock(cyc,blockX#,blockZ#,range)
 If pOldX#(cyc)=>(blockX#-range) And pOldX#(cyc)=<(blockX#+range) And pOldZ#(cyc)=>(blockZ#-range) And pOldZ#(cyc)=<(blockZ#+range)
  trapped=1
 Else
  If pX#(cyc)=>(blockX#-range) And pX#(cyc)=<(blockX#+range) And pZ#(cyc)=>(blockZ#-range) And pZ#(cyc)=<(blockZ#+range)
   If pOldX#(cyc)=>(blockX#-range) And pOldX#(cyc)=<(blockX#+range) Then pZ#(cyc)=pOldZ#(cyc)
   If pOldZ#(cyc)=>(blockZ#-range) And pOldZ#(cyc)=<(blockZ#+range) Then pX#(cyc)=pOldX#(cyc)
  EndIf
 EndIf
End Function

;MANAGE ELEVATION
Function FindElevation(cyc)
 ;nothing by default
 target#=0
 ;outside matting
 If arenaMatting>0 And InsideRing(RealX#(cyc),RealZ#(cyc),0)=0 And RealX#(cyc)=>-119 And RealX#(cyc)=<119 And RealZ#(cyc)=>-119 And RealZ#(cyc)=<119
  target#=1.1
 EndIf
 ;pursue target
 If pElevation#(cyc)<target# Then pElevation#(cyc)=pElevation#(cyc)+0.1
 If pElevation#(cyc)>target# Then pElevation#(cyc)=pElevation#(cyc)-0.1
 If pElevation#(cyc)=>target#-0.1 And pElevation#(cyc)=<target#+0.1 Then pElevation#(cyc)=target#
End Function

;AUTOMATICALLY ADJUST ANGLE
Function AdjustAngle(cyc)
 If TurnViable(cyc)>0
  If pDizzyTim(cyc)=0
   ;focus on human
   If pFoc(cyc)>0 And GetPunch(cyc)=0
    PointEntity p(cyc),FindChild(p(pFoc(cyc)),"Hips")
    pTA#(cyc)=CleanAngle#(EntityYaw(p(cyc)))
    RotateEntity p(cyc),0,pA#(cyc),0
   EndIf
   ;manual walking focus
   If pAnim(cyc)=11 And pFoc(cyc)=0 And pControl(cyc)>0 And DirPressed(cyc) Then pTA#(cyc)=RequestAngle#(cyc)
   If (pAnim(cyc)=11 And pFoc(cyc)=0 And pControl(cyc)=0) Or (matchState=1 And matchEnter=cyc And pOutTim(cyc)=<1)
    PositionEntity dummy,pActX#(cyc),pY#(cyc),pActZ#(cyc)
    PointEntity p(cyc),dummy
    pTA#(cyc)=CleanAngle#(EntityYaw(p(cyc)))
    RotateEntity p(cyc),0,pA#(cyc),0
   EndIf
   If pAnim(cyc)<11 And pFoc(cyc)=0 And pControl(cyc)>0 And DirPressed(cyc)=0 Then pTA#(cyc)=pA#(cyc)
   ;running orientation
   If pAnim(cyc)=12 And pControl(cyc)>0 And DirPressed(cyc) Then pTA#(cyc)=RequestAngle#(cyc)
   If pAnim(cyc)=12 And pControl(cyc)=0 
    PositionEntity dummy,pActX#(cyc),pY#(cyc),pActZ#(cyc)
    PointEntity p(cyc),dummy
    pTA#(cyc)=CleanAngle#(EntityYaw(p(cyc)))
    RotateEntity p(cyc),0,pA#(cyc),0
   EndIf
   ;crawling orientation
   If pAnim(cyc)=98 And DirPressed(cyc) Then pTA#(cyc)=RequestAngle#(cyc)
   ;referee dual focus
   If pRole(cyc)=1 And matchState=2 And CountViable(1) And CountViable(2) And pAnim(cyc)<30
    PositionEntity dummy,GetCentre#(RealX#(1),RealX#(2)),pY#(cyc),GetCentre#(RealZ#(1),RealZ#(2))
    PointEntity p(cyc),dummy
    pTA#(cyc)=CleanAngle#(EntityYaw(p(cyc)))
    RotateEntity p(cyc),0,pA#(cyc),0
   EndIf
  EndIf 
  ;dizzy state
  If pDizzyTim(cyc)>0
   If pAnim(cyc)=11 Then pTA#(cyc)=CleanAngle#(RequestAngle#(cyc)+180) Else pTA#(cyc)=pA#(cyc)
  EndIf
  ;sitting angle
  If pAnim(cyc)=34 And cyc=1 Then pTA#(cyc)=225
  If pAnim(cyc)=34 And cyc=2 Then pTA#(cyc)=45
  ;hugging
  If pAnim(cyc)=150
   PointEntity p(cyc),FindChild(p(pHugging(cyc)),"Hips")
   pTA#(cyc)=CleanAngle#(EntityYaw(p(cyc)))
   RotateEntity p(cyc),0,pA#(cyc),0
  EndIf
  ;pursue target
  If pA#(cyc)<>pTA#(cyc)
   If SatisfiedAngle(pA#(cyc),pTA#(cyc),15)=0 And pAnim(cyc)<10 Then ChangeAnim(cyc,10)
   turner#=pSpeed#(cyc)*3
   If pFoc(cyc)=0 Then turner#=turner#+(turner#/2)
   If TurnViable(cyc)=2 Then turner#=pSpeed#(cyc)
   If pAnim(cyc)=34 Then turner#=turner#*2
   If pDizzyTim(cyc)>0 Then turner#=turner#/2
   If TurnViable(cyc)=1 And pAnim(cyc)<>95 And pAnim(cyc)<>97 And pAnim(pFoc(cyc))<>20
    boost#=0
    For count=1 To 18
     If SatisfiedAngle(pA#(cyc),pTA#(cyc),count*10)=0 Then boost#=boost#+(turner#/3)
    Next
    turner#=turner#+boost#
   EndIf
   If camType=>8 And camType=<9 And cyc=camFoc And pFoc(cyc)=0 Then turner#=turner#/2
   pA#(cyc)=pA#(cyc)+ReachAngle#(pA#(cyc),pTA#(cyc),turner#)
   pA#(cyc)=CleanAngle#(pA#(cyc))
   If SatisfiedAngle(pA#(cyc),pTA#(cyc),turner#*2) Then pA#(cyc)=pTA#(cyc)
  EndIf
 EndIf
End Function

;SCAR SPECIFIC LIMB
Function ScarLimb(cyc,limb,chance)
 randy=Rnd(0,chance)
 If randy=0 And pScar(cyc,limb)=<4
  ;add scarring
  pScar(cyc,limb)=pScar(cyc,limb)+1 
  If pScar(cyc,limb)>4 Then pScar(cyc,limb)=4
  If pScar(cyc,limb)=>2 And limb>0 And pLimb(cyc,limb)>0 And MajorLimb(limb)
   vol#=pScar(cyc,limb)*0.15
   ProduceSound(p(cyc),sBleed,22050,vol#)
   limbX#=EntityX(pLimb(cyc,limb),1)
   limbY#=EntityY(pLimb(cyc,limb),1)
   limbZ#=EntityZ(pLimb(cyc,limb),1)
   y#=wGround#
   If InsideRing(limbX#,limbZ#,20) Then y#=wGround#+1.5
   If InsideRing(limbX#,limbZ#,-10) Then y#=wStage#
   ;CreatePool(limbX#,y#,limbZ#,Rnd(1.0,5.0),1,1)
   If optGore>0 Then CreateSpurt(limbX#,limbY#-3,limbZ#,-1,0,pScar(v,1)*5,6)
   ;If pScar(cyc,limb)=>3 Then LoseLimb(cyc,limb,chance)
  EndIf
  ;lose accessories
  If limb=1
   randy=Rnd(0,10)
   If randy=0
    For count=1 To 2
     HideEntity FindChild(p(cyc),"Band0"+count)
    Next
    HideEntity FindChild(p(cyc),"Bandana") 
    HideEntity FindChild(p(cyc),"Cap")
    HideEntity FindChild(p(cyc),"Hat")  
    If charHatStyle(pChar(cyc),pCostume(cyc))>0 
     ApplyHairstyle(cyc,0)
    EndIf
   EndIf
   If randy=1 Then HideEntity FindChild(p(cyc),"Specs")
   If randy=>2 And randy=<3 Then HideEntity FindChild(p(cyc),"Lens01")
   If randy=>4 And randy=<5 Then HideEntity FindChild(p(cyc),"Lens01")  
  EndIf 
 EndIf
End Function

;SCAR WHOLE BODY
Function ScarArea(cyc,x#,y#,z#,chance)
 For limb=0 To 50
  If limb=1 Then risk=chance*2 Else risk=chance
  If x#=0 And y#=0 And z#=0 
   ScarLimb(cyc,limb,risk)
  Else
   If pLimb(cyc,limb)>0
    limbX#=EntityX(pLimb(cyc,limb),1)
    limbY#=EntityY(pLimb(cyc,limb),1)
    limbZ#=EntityZ(pLimb(cyc,limb),1)
    If x#>limbX#-5 And x#<limbX#+5 And z#>limbZ#-5 And z#<limbZ#+5 And y#>limbY#-5 And y#<limbY#+5
     ScarLimb(cyc,limb,chance)
    EndIf
   EndIf
  EndIf
 Next
End Function

;MANAGE SCARS
Function ManageScars(cyc)
 For limb=0 To 50
  If (limb=32 Or limb=34) And pScar(cyc,limb)<pScar(cyc,8) Then pScar(cyc,limb)=pScar(cyc,8)
  If (limb=33 Or limb=35) And pScar(cyc,limb)<pScar(cyc,21) Then pScar(cyc,limb)=pScar(cyc,21) 
  If limb=<4 And pScar(cyc,limb)<pScar(cyc,1) Then pScar(cyc,limb)=pScar(cyc,1)
  If pScar(cyc,limb)=<4 And pLimb(cyc,limb)>0
   ;heal scars
   randy=Rnd(0,10000)
   If randy=0 Then pScar(cyc,limb)=pScar(cyc,limb)-1
   If pScar(cyc,limb)<0 Then pScar(cyc,limb)=0 
   ;prevent gore
   If (optGore=0 Or limb=0) And pScar(cyc,limb)>1 Then pScar(cyc,limb)=1
   ;apply scars (standard)
   If pScar(cyc,limb)<>pOldScar(cyc,limb)
    If limb=<4 Then EntityTexture pLimb(cyc,limb),tFaceScar(pScar(cyc,1)),0,5
    If limb=5 Then EntityTexture pLimb(cyc,limb),tBodyScar(pScar(cyc,limb)),0,5
    If limb=>6 And limb=<31 Then EntityTexture pLimb(cyc,limb),tArmScar(pScar(cyc,limb)),0,5
    If limb=>32 And limb=<35 Then EntityTexture pLimb(cyc,limb),tGloveScar(pScar(cyc,limb)),0,5
    If limb=>36 And limb=<44 Then EntityTexture pLimb(cyc,limb),tLegScar(pScar(cyc,limb)),0,5
   EndIf
   ;store status
   pOldScar(cyc,limb)=pScar(cyc,limb)
  EndIf
 Next 
End Function

;MONITOR STATUS
Function MonitorStatus(cyc) 
 ;dazed state
 If pConcussed(cyc)>0 Then pDizzyTim(cyc)=100000
 pDizzyTim(cyc)=pDizzyTim(cyc)-1
 If pDizzyTim(cyc)>0 And pInjured(cyc,5)>0 Then pDizzyTim(cyc)=pDizzyTim(cyc)+Rnd(0,1)
 If pSpecial(cyc)>0 Or pAnim(cyc)=150 Then pDizzyTim(cyc)=pDizzyTim(cyc)-10
 If pDizzyTim(cyc)=1 And pAnim(cyc)<30 Then ChangeAnim(cyc,140)
 If pDizzyTim(cyc)<0 Then pDizzyTim(cyc)=0
 If pDizzyTim(cyc)>0 And pAnim(cyc)<30
  randy=Rnd(0,200)
  If randy=0 Then ProduceSound(p(cyc),sPain(Rnd(1,8)),GetVoice(cyc),0.5)
  If randy=<5 Then pHP(cyc)=pHP(cyc)-1 : pHeat(cyc)=pHeat(cyc)-Rnd(0,1) : pPunchReceipt(cyc)=0
  chance=(pHP(cyc)*3)*optLength
  If chance<300*optLength Then chance=300*optLength
  If pConcussed(cyc)>0 Then chance=chance/2
  randy=Rnd(0,chance)
  If randy=0 And pRecovered(cyc) Then pHP(cyc)=0
 EndIf
 ;risk leg injury
 If pInjured(cyc,4)=0
  ;If pAnim(cyc)=10 Or pAnim(cyc)=11 Or pAnim(cyc)=42 Or pAnim(cyc)=45 Then RiskInjury(cyc,4,50000)
  If (pAnim(cyc)=>50 And pAnim(cyc)=<69) Or pAnim(cyc)=41 Or pAnim(cyc)=44 Or pAnim(cyc)=200 Then RiskInjury(cyc,4,5000)   
  If pInjured(cyc,4)>0 Then ChangeAnim(cyc,147)
 EndIf
 ;injured state
 If matchState=>2 And matchState=<3
  For count=0 To 5
   permanent=0
   If game=1 And charInjured(pChar(cyc),count)>0 Then permanent=1
   If permanent=0
    pInjured(cyc,count)=pInjured(cyc,count)-1
    If charManager(pChar(cyc))>0 And matchState=3 And pAnim(cyc)=36
     randy=Rnd(0,110-charMedical(charManager(pChar(cyc))))
     If randy=0 Then pInjured(cyc,count)=pInjured(cyc,count)-1
    EndIf
   EndIf
   If pInjured(cyc,count)<0 Then pInjured(cyc,count)=0
  Next
 EndIf
 If (FindInjury(cyc)>0 Or pConcussed(cyc)>0) And Grounded(cyc)=0 And pAnim(cyc)<>150 And pOutTim(cyc)>0
  randy=Rnd(0,pToughness(cyc)*4) 
  If randy=0 Then ProduceSound(p(cyc),sPain(Rnd(1,8)),GetVoice(cyc),Rnd(0.1,0.5))
  If randy=<2 Then pHealth(cyc)=pHealth(cyc)-10 : pHP(cyc)=pHP(cyc)-1
 EndIf
 If pAnim(cyc)<20 And pDizzyTim(cyc)=0 And pSpecial(cyc)=0
  randy=Rnd(0,pToughness(cyc)*30)
  If randy=1 And pInjured(cyc,1)>0 Then ChangeAnim(cyc,Rnd(141,142))
  If randy=2 And pInjured(cyc,2)>0 Then ChangeAnim(cyc,Rnd(143,144))
  ;If randy=3 And pInjured(cyc,3)>0 Then ChangeAnim(cyc,146)
  If randy=4 And pInjured(cyc,4)>0 Then ChangeAnim(cyc,147)
  If randy=5 And pInjured(cyc,5)>0 Then ChangeAnim(cyc,140) : ProduceSound(p(cyc),sPain(Rnd(1,8)),GetVoice(cyc),1)
 EndIf
 ;down time
 pDT(cyc)=pDT(cyc)-1
 If FindInjury(cyc)>0 Or pConcussed(cyc)>0 Then pDT(cyc)=pDT(cyc)+Rnd(0,1)
 If game=1 And pRole(cyc)=0 And pChar(cyc)=gamChar And gamVariable=2 Then pDT(cyc)=pDT(cyc)+Rnd(0,1)
 If game=1 And pRole(cyc)=0 And pChar(cyc)<>gamChar And gamVariable=1 Then pDT(cyc)=pDT(cyc)+Rnd(0,1)
 randy=Rnd(0,3000-(pPopularity(cyc)*20))
 If randy=<2 Or pSpecial(cyc)>0 Or matchState=3 Then pDT(cyc)=pDT(cyc)-(pDT(cyc)/10)
 If randy=>3 And randy=<4 Then pDT(cyc)=pDT(cyc)-(pDT(cyc)/5)
 If randy=5 Then pDT(cyc)=pDT(cyc)/2
 If pDT(cyc)<0 Then pDT(cyc)=0 
 ;If pDT(cyc)>5000 Then pDT(cyc)=5000
 ;health management
 If matchState<>4
  If (FindInjury(cyc)=0 And pDizzyTim(cyc)=0 And pConcussed(cyc)=0) Or pAnim(cyc)=36
   chance=(110-pStamina(cyc))*6
   If charManager(pChar(cyc))>0 And matchState=3 And pAnim(cyc)=36
    chance=((110-pStamina(cyc))*2)+((110-charMedical(charManager(pChar(cyc))))*2)
   EndIf
   If pSpecial(cyc)>0 Then chance=chance/4
   randy=Rnd(0,chance)
   If randy=<10 And pAnim(cyc)<>12
    pHealth(cyc)=pHealth(cyc)+1
    If matchState=3 Then pHealth(cyc)=pHealth(cyc)+1
    If (matchState=3 And pAnim(cyc)=36) Or pAnim(cyc)=150 Then pHealth(cyc)=pHealth(cyc)+2
   EndIf
  EndIf
 EndIf
 If pHealth(cyc)<0 Then pHealth(cyc)=0 
 If pHealth(cyc)>pHealthLimit(cyc) Then pHealth(cyc)=pHealthLimit(cyc)  
 ;HP management
 If (FindInjury(cyc)=0 And pDizzyTim(cyc)=0 And pConcussed(cyc)=0) Or pAnim(cyc)=36
  chance=(110-pStamina(cyc))*3
  If charManager(pChar(cyc))>0 And matchState=3 And pAnim(cyc)=36
   chance=(110-pStamina(cyc))+(110-charMedical(charManager(pChar(cyc))))
  EndIf
  If pSpecial(cyc)>0 Then chance=chance/4
  If matchState=3 Then chance=chance-(chance/2)
  If pAnim(cyc)=36 Or pAnim(cyc)=150 Then chance=chance-(chance/2)
  randy=Rnd(0,chance)
  If randy=<10 And pHP(cyc)>0 And pAnim(cyc)<>12 Then pHP(cyc)=pHP(cyc)+1
 EndIf
 If pHP(cyc)<0 Then pHP(cyc)=0 
 healthChunk=pHealth(cyc)/10
 If healthChunk<10 Then healthChunk=10
 If pHP(cyc)>healthChunk Then pHP(cyc)=healthChunk 
 If KeyDown(207) Then pHP(cyc)=0
 ;meter tracking
 If pShowHP(cyc)<pHP(cyc) Then pShowHP(cyc)=pShowHP(cyc)+10
 If pShowHP(cyc)>pHP(cyc) Then pShowHP(cyc)=pShowHP(cyc)-10
 If pShowHP(cyc)=>pHP(cyc)-10 And pShowHP(cyc)=<pHP(cyc)+10 Then pShowHP(cyc)=pHP(cyc)
 If Grounded(cyc) Then pShowHP(cyc)=0
 ;adrenaline management
 If matchState=>2
  If pHeat(cyc)>50 Or (Grounded(cyc) And Grounded(pRival(cyc))=0) Or (InsideRing(pX#(cyc),pZ#(cyc),-15)=0 And InsideRing(pX#(pRival(cyc)),pZ#(pRival(cyc)),-15) And matchCountOuts>0)
   chance=pPopularity(cyc)*4
   If pManager(cyc)>0 Then chance=(pPopularity(cyc)*3)+(charInspiration(pChar(pManager(cyc)))*3)
   If Grounded(cyc) And Grounded(pRival(cyc))=0 Then chance=chance/2
   If InsideRing(pX#(cyc),pZ#(cyc),-15)=0 And InsideRing(pX#(pRival(cyc)),pZ#(pRival(cyc)),-15) Then chance=chance/4
   If pSpecial(pRival(cyc))>0 Then chance=chance/2
   If matchState=3 Then chance=chance*2
   randy=Rnd(0,chance)
   If randy=<1 Then pHeat(cyc)=pHeat(cyc)-1
  Else
   If pHeat(cyc)=<50 Or (matchState=3 And pAnim(cyc)=36) Or (matchState=3 And pManager(cyc)>0 And InProximity(cyc,pManager(cyc),30))
    chance=(120-pPopularity(cyc))*40
    If pManager(cyc)>0 Then chance=((120-pPopularity(cyc))*15)+((120-charInspiration(pChar(pManager(cyc))))*15) 
    If matchState=3 And (pAnim(cyc)=36 Or (pManager(cyc)>0 And InProximity(cyc,pManager(cyc),30))) Then chance=chance/2
    randy=Rnd(0,chance)
    If randy=<1 Then pHeat(cyc)=pHeat(cyc)+1 
   EndIf 
  EndIf
 EndIf
 If pHeat(cyc)<0 Then pHeat(cyc)=0
 If pHeat(cyc)>100 Then pHeat(cyc)=100
 If pHeat(cyc)=>100 And pSpecial(cyc)=0 And matchState<>3
  If arenaCrowd=0 Then PlaySound sCrowd(0)
  If arenaCrowd>0 Then Pop(cyc,10,1)
  pSpecial(cyc)=pPopularity(cyc)*10
 EndIf
 pSpecial(cyc)=pSpecial(cyc)-1
 If pSpecial(cyc)=1 Then pHeat(cyc)=25
 If pSpecial(cyc)<0 Then pSpecial(cyc)=0 
 ;adrenalin meter
 If pShowHeat(cyc)<pHeat(cyc) Then pShowHeat(cyc)=pShowHeat(cyc)+1
 If pShowHeat(cyc)>pHeat(cyc) Then pShowHeat(cyc)=pShowHeat(cyc)-1
 If pShowHeat(cyc)=>pHeat(cyc)-1 And pShowHeat(cyc)=<pHeat(cyc)+1 Then pShowHeat(cyc)=pHeat(cyc)
 If pSpecial(cyc)>0 Then pShowHeat(cyc)=100
 ;exhaustion
 If optLength=1 Then exhaust=75+(pHealth(cyc)/400)+(pHP(cyc)/40)
 If optLength=2 Then exhaust=75+(pHealth(cyc)/800)+(pHP(cyc)/80)
 If optLength=3 Then exhaust=75+(pHealth(cyc)/1200)+(pHP(cyc)/120) 
 If optLevel=0
  If pControl(cyc)=0 Then exhaust=exhaust-5
  If pControl(cyc)>0 Then exhaust=exhaust+5
 EndIf
 If optLevel=6
  If pControl(cyc)=0 Then exhaust=exhaust+5
  If pControl(cyc)>0 Then exhaust=exhaust-5
 EndIf
 If pSpecial(cyc)>0 Then exhaust=110
 pPopularity(cyc)=charPopularity(pChar(cyc))
 pPower(cyc)=PercentOf#(charPower(pChar(cyc)),exhaust)
 If pPower(cyc)<30 Then pPower(cyc)=30
 If pPower(cyc)>100 Then pPower(cyc)=100
 pReach(cyc)=PercentOf#(charReach(pChar(cyc)),exhaust)
 If pReach(cyc)<30 Then pReach(cyc)=30
 If pReach(cyc)>100 Then pReach(cyc)=100
 pDexterity(cyc)=PercentOf#(charDexterity(pChar(cyc)),exhaust)
 If pDexterity(cyc)<30 Then pDexterity(cyc)=30
 If pDexterity(cyc)>100 Then pDexterity(cyc)=100
 pAgility(cyc)=PercentOf#(charAgility(pChar(cyc)),exhaust)
 If pAgility(cyc)<30 Then pAgility(cyc)=30
 If pAgility(cyc)>100 Then pAgility(cyc)=100
 pStamina(cyc)=charStamina(pChar(cyc))
 pToughness(cyc)=PercentOf#(charToughness(pChar(cyc)),exhaust)
 If pToughness(cyc)<30 Then pToughness(cyc)=30
 If pToughness(cyc)>100 Then pToughness(cyc)=100
 ;movement speed
 pSpeed#(cyc)=0.05+(Float(pAgility(cyc))/250)
 If pSpeed#(cyc)<0.2 Then pSpeed#(cyc)=0.2
 If FindInjury(cyc)>0 And pDizzyTim(cyc)=0 Then pSpeed#(cyc)=pSpeed#(cyc)/2
 If pDizzyTim(cyc)>0 Then pSpeed#(cyc)=pSpeed#(cyc)/3
End Function

;RISK INJURY
Function RiskInjury(cyc,limb,factor)
 factor=factor*optLength
 chance=pToughness(cyc)*factor
 randy=Rnd(0,chance)
 If randy=<1 And pInjured(cyc,limb)=0 And pSpecial(cyc)=0
  ProduceSound(0,sAgony(Rnd(1,3)),GetVoice(cyc),1)
  pHealth(cyc)=pHealth(cyc)-(pHealth(cyc)/4)
  If limb=1 Or limb=2 Then pHP(cyc)=pHP(cyc)-(pHP(cyc)/4) Else pHP(cyc)=pHP(cyc)/2
  pDT(cyc)=pDT(cyc)+(pDT(cyc)/2)
  pHeat(cyc)=pHeat(cyc)/2
  pInjured(cyc,limb)=Rnd(1,1000)
  pInjured(cyc,limb)=pInjured(cyc,limb)*100
  If limb=5 And pScar(cyc,1)<3 Then pScar(cyc,1)=3
  pImmunity(cyc)=20
 EndIf
End Function
 
;FIND INJURY (in player)
Function FindInjury(cyc)
 value=0
 If pSpecial(cyc)=0
  For count=0 To 5
   If pInjured(cyc,count)>0 Then value=1
  Next
 EndIf
 Return value
End Function

;MANAGE ENTRANCE
Function ManageEntrance(cyc)
 If matchEnter=cyc And pRole(cyc)=0 And matchState=>1 And matchTim>100
  ;activate player (and team-mates)
  If pOutTim(cyc)=0
   pOutTim(cyc)=1 : pFoc(cyc)=0
   pAgenda(cyc)=0 : pOldAgenda(cyc)=-1
   If matchState=1 
    camFoc=cyc : camType=11
    If pControl(cyc)>0
     If optEntranceCam=1 Then camType=12 : camA#=CleanAngle#(pA#(camFoc))
     If optEntranceCam=2 Then camType=2 : camOption=1 : camA#=CleanAngle#(pA#(camFoc)+180)
     If optEntranceCam=3 Then camType=11
     If optEntranceCam=4 Then camType=8
    EndIf
    arenaLight=charLight(pChar(cyc))
    PointEntity light(1),p(cyc)
   EndIf
   PlayTheme(pChar(cyc))
   For v=1 To no_plays
    If cyc<>v And pTeam(v)=pTeam(cyc) And pRole(v)<>1 And pRole(v)<>3
     pOutTim(v)=1 : pFoc(v)=0
     pAgenda(v)=0 : pOldAgenda(v)=-1
    EndIf
    If cyc<>v And pOutTim(v)>0 Then pFoc(v)=cyc
   Next
  EndIf
  ;fade out theme & lighting
  If pOutTim(cyc)=>250 And ChannelPlaying(chTheme)
   chThemeVol#=chThemeVol#-0.005
   If chThemeVol#<0 Then chThemeVol#=0
   ChannelVolume chTheme,chThemeVol#
   If chThemeVol#=<0 Or pOutTim(cyc)>500 Then StopChannel chTheme
   If chThemeVol#=<0.3 Or pOutTim(cyc)>450 Then arenaLight=1
  EndIf
  ;satisfy and proceed
  If pOutTim(cyc)>500 And matchState=1
   Repeat  
    matchEnter=matchEnter-1
   Until pOutTim(matchEnter)=0 Or matchEnter=<0
   If matchEnter>0
    ambTR#=50 : ambTG#=50 : ambTB#=50
    lightTR#=10 : lightTG#=10 : lightTB#=10
    camFoc=matchEnter
   Else
    GetCamera(optDefaultCam)
    camFoc=0
   EndIf
   matchTim=0
  EndIf
 EndIf
 ;appear through curtain
 If pZ#(cyc)>-385 And pZ#(cyc)<385 And pOutTim(cyc)<2
  If pRole(cyc)=0
   Pop(cyc,2,1)
   If pAnim(cyc)<30
    If pChampion(cyc)=0 Then ChangeAnim(cyc,Rnd(130,132)) 
    If pChampion(cyc)>0 Then ChangeAnim(cyc,132+charBeltStyle(pChar(cyc)))
   EndIf
  EndIf
  pOutTim(cyc)=2 
 EndIf
 ;clock out-time
 If InsideRing(RealX#(cyc),RealZ#(cyc),0) Or pOutTim(cyc)>200 Then pOutTim(cyc)=pOutTim(cyc)+1
End Function