;//////////////////////////////////////////////////////////////////////////////
;-------------------------- JESUS PROJECT: PLAYERS ----------------------------
;//////////////////////////////////////////////////////////////////////////////

;-----------------------------------------------------------------
;//////////////////////// LOAD PLAYERS ///////////////////////////
;-----------------------------------------------------------------
Function LoadPlayers()
 rotor=0
 For cyc=1 To no_plays
  MapLoader("Please Wait","Loading Character "+cyc+" of "+no_plays,2) 
  ;load model
  char=pChar(cyc)
  p(cyc)=LoadAnimMesh("Characters/Models/Model"+Dig$(charModel(char),10)+".3ds")
  scaler#=0.035+(Float#(charHeight(char))*0.000416)
  ScaleEntity p(cyc),scaler#,scaler#,scaler# 
  ;apply costume
  ApplyCostume(cyc)
  ;hide weapons
  For v=1 To weapList
   HideEntity FindChild(p(cyc),weapFile$(v))
  Next
  For nail=1 To 3
   EntityShininess FindChild(p(cyc),"Nail0"+nail),0.5
   If charCrucified(char)=0 Then HideEntity FindChild(p(cyc),"Nail0"+nail)
  Next
  ;scarring
  For limb=1 To 50
   pScar(cyc,limb)=charScar(char,limb) : pOldScar(cyc,limb)=-1
   If charScar(char,limb)=>5 And pLimb(cyc,limb)>0
    EntityAlpha pLimb(cyc,limb),0
   EndIf
  Next
  SeverLimbs(cyc)
  ;honour visibility
  ChangeVisibility(cyc,charVisibility#(char))
  ;animations
  LoadAnimations(cyc)
  Animate p(cyc),1,0.5,pSeq(cyc,1),0
  pAnim(cyc)=charAnim(char) : pAnimTim(cyc)=0
  If pAnim(cyc)=21 Or pAnim(cyc)=23 Or pAnim(cyc)=24 Then pSitAgenda(cyc)=50 Else pSitAgenda(cyc)=0
  ;location
  pX#(cyc)=charX#(char) : pZ#(cyc)=charZ#(char)
  pY#(cyc)=charY#(char)+5 : pOldY#(cyc)=pY#(cyc)
  pA#(cyc)=charA#(char) : pTA#(cyc)=pA#(cyc)
  If gamStory=64 And gamLocation=27 And pChar(cyc)<>charStar And pChar(cyc)<>charJesus ;triumphant line-up
   rotor=rotor+1
   If rotor=1 Then pX#(cyc)=-300 : pZ#(cyc)=-40 : pA#(cyc)=0
   If rotor=2 Then pX#(cyc)=-300 : pZ#(cyc)=40 : pA#(cyc)=180
   If rotor=3 Then pX#(cyc)=-270 : pZ#(cyc)=-40 : pA#(cyc)=0
   If rotor=4 Then pX#(cyc)=-270 : pZ#(cyc)=40 : pA#(cyc)=180
   If rotor=5 Then pX#(cyc)=-240 : pZ#(cyc)=-40 : pA#(cyc)=0
   If rotor=6 Then pX#(cyc)=-240 : pZ#(cyc)=40 : pA#(cyc)=180
   If rotor=7 Then pX#(cyc)=-210 : pZ#(cyc)=-40 : pA#(cyc)=0
   If rotor=8 Then pX#(cyc)=-210 : pZ#(cyc)=40 : pA#(cyc)=180
   If rotor=9 Then pX#(cyc)=-180 : pZ#(cyc)=-40 : pA#(cyc)=0
   If rotor=10 Then pX#(cyc)=-180 : pZ#(cyc)=40 : pA#(cyc)=180
   If rotor=11 Then pX#(cyc)=-150 : pZ#(cyc)=-40 : pA#(cyc)=0
   If rotor=12 Then pX#(cyc)=-150 : pZ#(cyc)=40 : pA#(cyc)=180
   If rotor=13 Then pX#(cyc)=-120 : pZ#(cyc)=-40 : pA#(cyc)=0
   If rotor=14 Then pX#(cyc)=-120 : pZ#(cyc)=40 : pA#(cyc)=180
   If rotor=15 Then pX#(cyc)=-90 : pZ#(cyc)=-40 : pA#(cyc)=0
   If rotor=16 Then pX#(cyc)=-90 : pZ#(cyc)=40 : pA#(cyc)=180
   If rotor=17 Then pX#(cyc)=-60 : pZ#(cyc)=-40 : pA#(cyc)=0
   If rotor=18 Then pX#(cyc)=-60 : pZ#(cyc)=40 : pA#(cyc)=180
   If rotor=19 Then pX#(cyc)=-30 : pZ#(cyc)=-40 : pA#(cyc)=0
   If rotor=20 Then pX#(cyc)=-30 : pZ#(cyc)=40 : pA#(cyc)=180
   If rotor=21 Then pX#(cyc)=0 : pZ#(cyc)=-40 : pA#(cyc)=0
   If rotor=22 Then pX#(cyc)=0 : pZ#(cyc)=40 : pA#(cyc)=180
   charX#(char)=pX#(cyc) : charZ#(char)=pZ#(cyc)
  EndIf
  pOldX#(cyc)=pX#(cyc) : pOldZ#(cyc)=pZ#(cyc)
  pTX#(cyc)=pX#(cyc) : pTZ#(cyc)=pZ#(cyc)
  PositionEntity p(cyc),pX#(cyc),pY#(cyc),pZ#(cyc)
  RotateEntity p(cyc),0,pA#(cyc),0 
  ;collision detection
  pPivot(cyc)=CreatePivot()
  EntityType pPivot(cyc),1,0
  EntityRadius pPivot(cyc),6,TranslateHeight#(cyc,36)/2
  PositionEntity pPivot(cyc),pX#(cyc),pY#(cyc)+(TranslateHeight#(cyc,36)/2),pZ#(cyc)
  ;reset values
  pEyes(cyc)=Rnd(1,3) : pOldEyes(cyc)=-1
  pSquint(cyc)=0 : pSquintRevert(cyc)=0
  charShowHealth(char)=charHealth(char)
  charShowMind(char)=charMind(char)
  charShowSoul(char)=charSoul(char)
  pHP(cyc)=charHealth(char) : pDT(cyc)=0
  charAttacker(char)=0
  pDizzyTim(cyc)=charDizzyTim(char) : pBlindTim(cyc)=charBlindTim(char)
  For limb=0 To 5
   pInjured(cyc,limb)=charInjured(char,limb)
  Next
  pStrength(cyc)=charStrength(char) : pAgility(cyc)=charAgility(char)
  pGravity#(cyc)=0 : pWeight#(cyc)=0.3
  pClamberState(cyc)=0 : pClamberTim(cyc)=0
  pPranaX(cyc)=0 : pPranaY(cyc)=0
  pChakra(cyc)=0 : pNadi(cyc)=0  
  pFoc(cyc)=0 : pFocBlock(cyc)=0 : pHolding(cyc)=0
  pAgenda(cyc)=0 : pRelocate(cyc)=0 : pNowhere(cyc)=0
  pSubX#(cyc)=9999 : pSubZ#(cyc)=9999
  If char=charStar Then pControl(cyc)=3 Else pControl(cyc)=0
  ;shadow
  LoadShadow(cyc)  
 Next
End Function

;LOAD SHADOW
Function LoadShadow(cyc)
 pShadow(cyc)=LoadSprite("World/Sprites/Shadow.png",2)
 size#=7.0+(Float#(charHeight(pChar(cyc)))/10)
 ScaleSprite pShadow(cyc),size#,size#
 RotateEntity pShadow(cyc),90,0,0
 SpriteViewMode pShadow(cyc),2
 EntityAlpha pShadow(cyc),0.5
 EntityColor pShadow(cyc),10,10,10
 If optShadows=0 Then EntityAlpha pShadow(cyc),0
End Function

;-----------------------------------------------------------------
;///////////////////////// PLAYER CYCLE //////////////////////////
;-----------------------------------------------------------------
Function PlayerCycle()
 For cyc=1 To no_plays
   ;honour collision detection
   pGround#(cyc)=EntityY(pShadow(cyc))
   pX#(cyc)=EntityX(pPivot(cyc)) 
   If charCrucified(pChar(cyc))>0
    pY#(cyc)=EntityY(pPivot(cyc))-18
   Else
    pY#(cyc)=EntityY(pPivot(cyc))-(TranslateHeight#(cyc,36)/2)
   EndIf
   pZ#(cyc)=EntityZ(pPivot(cyc))
   ;enforce blocks
   EnforceBlocks(cyc)
   ;reset swaying
   pBodyTXA#(cyc)=0 : pBodyTZA#(cyc)=0
   ;counters
   pPensiveTim(cyc)=pPensiveTim(cyc)-1
   If pPensiveTim(cyc)<0 Then pPensiveTim(cyc)=0
   If charMind(pChar(cyc))<0 And pPensiveTim(cyc)<10 Then pPensiveTim(cyc)=10
   pHurtTim(cyc)=pHurtTim(cyc)-1
   If pHurtTim(cyc)<0 Then pHurtTim(cyc)=0
   pImmunity(cyc)=pImmunity(cyc)-1
   If pImmunity(cyc)<0 Then pImmunity(cyc)=0
   ;monitor status
   If gotim>0 
    MonitorStatus(cyc)
    ManageRelationships(cyc)  
   EndIf
   ;trigger reactions
   If pAnim(cyc)=pReaction(cyc) Then pReaction(cyc)=0
   If gotim>0 And pReaction(cyc)>0 And pAnim(cyc)<20 And pAnim(cyc)<>pReaction(cyc) And pDizzyTim(cyc)=0 And pBlindTim(cyc)=0
    If pReaction(cyc)=>111 And pReaction(cyc)=<115 Then pImmunity(cyc)=20
    ChangeAnim(cyc,pReaction(cyc)) : pReaction(cyc)=0
   EndIf
   ;trigger falls
   If pAnim(cyc)<60 Or pAnim(cyc)=>70 Then pHurtDelay(cyc)=0
   If pHP(cyc)=<0 Or charHealth(pChar(cyc))=<0
    If CollapseViable(cyc) And pHurtDelay(cyc)=0 Then TriggerFall(cyc)
   EndIf
   If ((pY#(cyc)>pGround#(cyc)+5 Or pGravity#(cyc)>0) And pWeight#(cyc)>0) Or (pY#(cyc)<wWaterLevel#-1 And pWeight#(cyc)=<0)
    If gotim>0 And charCrucified(pChar(cyc))=0 And pY#(cyc)<>pOldY#(cyc) And pAnim(cyc)<>140 And (pAnim(cyc)<>142 Or pY#(cyc)<pLaunchY#(cyc))
     If (pAnim(cyc)<>23 And pAnim(cyc)<>24) Or (pWeight#(cyc)=<0 And pY#(cyc)<wWaterLevel#) Or pGravity#(cyc)=<-5
      ChangeAnim(cyc,140)
     EndIf
    EndIf
   EndIf
   ;get input
   If gotim>0
    GetInput(cyc)
    TranslateInput(cyc)
   EndIf
   ;manage animations
   Animations(cyc)
   ;adjust angle
   AdjustAngle(cyc)
   If pAnim(cyc)<>11 And pAnim(cyc)<>12 And pAnim(cyc)<>140 And pAnim(cyc)<>142 And pAnim(cyc)<>158
    If pAnim(cyc)<90 Or pAnim(cyc)=>110 Then pFallA#(cyc)=pA#(cyc)
   EndIf
   ;gravity
   If pAnim(cyc)<>142
    If pY#(cyc)=pOldY#(cyc) Or pY#(cyc)<pGround#(cyc)+1.0 Or pY#(cyc)<TerrainY(wTerrain,pX#(cyc),0,pZ#(cyc))+1.0
     If pY#(cyc)>wWaterLevel# And pWeight#(cyc)=<0 
      If pChar(cyc)=charJesus Then pGravity#(cyc)=-0.5 Else pGravity#(cyc)=-0.1
     EndIf
     If pGravity#(cyc)<-0.5 Then pGravity#(cyc)=-0.5
    EndIf
   EndIf
   If pChar(cyc)=charJesus And (gamStory=24 Or wWaterLevel#>0) Then charPower(pChar(cyc))=5 : charPowerTim(pChar(cyc))=1000
   If charPower(pChar(cyc))=5 Then pWeight#(cyc)=0 Else pWeight#(cyc)=pWeight#(cyc)+0.001
   If pWeight#(cyc)>0.3 Then pWeight#(cyc)=0.3
   If pWeight#(cyc)>0 And pAnim(cyc)<>142 Then pGravity#(cyc)=pGravity#(cyc)-pWeight#(cyc)
   If pWeight#(cyc)=<0 And pAnim(cyc)<>142
    If pY#(cyc)<wWaterLevel# And (IdentifyPower(pChakra(cyc),pNadi(cyc))<>7 Or pAnim(cyc)<>23) Then pGravity#(cyc)=0
    If pY#(cyc)<wWaterLevel#-1 Then pGravity#(cyc)=0.5
   EndIf
   If pGravity#(cyc)<-10 Then pGravity#(cyc)=-10
   If charPower(pChar(cyc))=7 And cManipulate(cyc)=1 And (pAnim(cyc)<20 Or pAnim(cyc)=140) ;manual flight
    pGravity#(cyc)=0.5 : pWeight#(cyc)=0.15 : chWordTargetVol#=1.0
    charSoul(pChar(cyc))=charSoul(pChar(cyc))-Rnd(0,1) 
   EndIf
   If charPower(pChar(cyc))=5 Or (charPower(pChar(cyc))=7 And pGravity#(cyc)>0) Or (pAnim(cyc)=23 And pGravity#(cyc)>0)
    If pY#(cyc)>pGround#(cyc)+5 And pChar(cyc)=charStar Then FindConsequences(cyc,0,3) ;flight attention
   EndIf
   If pY#(cyc)<wWaterLevel#+1 And pGravity#(cyc)<0
    MoveEntity pPivot(cyc),0,pGravity#(cyc)/2,0
   Else
    MoveEntity pPivot(cyc),0,pGravity#(cyc),0 
   EndIf
   ;footsteps
   If gotim>0 And pStepTim#(cyc)>30
    vol#=Rnd#(0.1,0.2)
    If pAnim(cyc)=12 Then vol#=vol#*2
    If cyc<>camFoc Then vol#=vol#/2
    ProduceSound(p(cyc),sStep(Rnd(1,4)),22050,vol#)
    pStepTim#(cyc)=0
   EndIf
   ;splash through water
   If gotim>0 And pY#(cyc)<wWaterLevel#+1.0 And pLimbY#(cyc,1)>wWaterLevel#-5 And SplashViable(cyc)
    splashY#=pLimbY#(cyc,1)
    If splashY#>wWaterLevel#-1 Then splashY#=wWaterLevel#-1
    If optFX=<1 Then intensity=1 Else intensity=2
    randy=Rnd(0,8)
    If randy=<intensity Then CreateSpurt(pX#(cyc),splashY#,pZ#(cyc),-1,5,5,8)
    If randy=0 Then ProduceSound(p(cyc),sSplash(Rnd(1,2)),11025,Rnd(0.1,0.3))
   EndIf
   ;fall through water
   If gotim>0 And pWeight#(cyc)>0 And pAnim(cyc)<>10 And pAnim(cyc)<>11 And pAnim(cyc)<>12 And pAnim(cyc)<>158
    If (pY#(cyc)<wWaterLevel# And pOldY#(cyc)>wWaterLevel#) Or (pY#(cyc)>wWaterLevel# And pOldY#(cyc)<wWaterLevel#)
     ProduceSound(p(cyc),sSplash(Rnd(1,2)),11025,0)
     CreateSpurt(pX#(cyc),wWaterLevel#-1,pZ#(cyc),-1,5,5,8)
    EndIf
   EndIf
   ;drowning!
   If gotim>0 And pLimbY#(cyc,1)<wWaterLevel#
    randy=Rnd(0,500)
    If pChar(cyc)<>charStar Then randy=Rnd(0,1000)
    If randy=<50 Then charHealth(pChar(cyc))=charHealth(pChar(cyc))-1
    If randy=<1 And AttackViable(cyc)>0 And charHealth(pChar(cyc))>0
     ProduceSound(p(cyc),sChoke,GetVoice(cyc),0.5)
     ProduceSound(p(cyc),sSplash(Rnd(1,2)),11025,0.5)
     CreateSpurt(pLimbX#(cyc,1),pLimbY#(cyc,1),pLimbZ#(cyc,1),-1,2,5,8)
     If AttackViable(cyc)=>3 Then GroundReaction(cyc) Else ChangeAnim(cyc,Rnd(102,105))
     pHurtTim(cyc)=10 : pHP(cyc)=pHP(cyc)-25
     charHealth(pChar(cyc))=charHealth(pChar(cyc))-Rnd(0,50)
     charMind(pChar(cyc))=charMind(pChar(cyc))-Rnd(0,50)
     charAttacker(pChar(cyc))=0
     pNowhere(cyc)=99
    EndIf
   EndIf
   ;update role based on costume
   If charUpperCostume(pChar(cyc))=>3 And charUpperCostume(pChar(cyc))=<4 And charTopless(pChar(cyc))=0
    charRole(pChar(cyc))=1 
   Else 
    charRole(pChar(cyc))=0
   EndIf
  Next
End Function

;-----------------------------------------------------------------
;/////////////////////// DISPLAY PLAYERS /////////////////////////
;-----------------------------------------------------------------
Function DisplayPlayers()
 For cyc=1 To no_plays  
  ;invisibility wear off
  If charVisibility#(pChar(cyc))<1.0 And charPower(pChar(cyc))<>16 And pChar(cyc)<>charJesus
   ProduceSound(p(cyc),sMiracle,22050,0.5)
   charVisibility#(pChar(cyc))=1.0
   ChangeVisibility(cyc,charVisibility#(pChar(cyc)))
  EndIf
  ;scarring
  ManageScars(cyc)
  ;eyeballs
  chance=200
  If GrimaceViable(cyc) Or charCrucified(pChar(cyc))>0 Or pLimbY#(cyc,1)<wWaterLevel# Then chance=chance/4
  randy=Rnd(0,chance)
  If randy=0   
   pSquintRevert(cyc)=Rnd(-30,45)
   If pSquintRevert(cyc)<0 Then pSquintRevert(cyc)=0
  EndIf 
  If randy=1 Then pBlinkTim(cyc)=Rnd(10,20)
  If pBlindTim(cyc)>0 And pBlinkTim(cyc)=0 Then pBlinkTim(cyc)=10
  If pDizzyTim(cyc)>0 And pBlinkTim(cyc)<10 Then pBlinkTim(cyc)=10
  pBlinkTim(cyc)=pBlinkTim(cyc)-1
  If pBlinkTim(cyc)<0 Then pBlinkTim(cyc)=0
  If pBlinkTim(cyc)>5 Then pSquintTarget(cyc)=100 Else pSquintTarget(cyc)=pSquintRevert(cyc)
  If pBlinkTim(cyc)>0 Then pSquintSpeed(cyc)=15 Else pSquintSpeed(cyc)=3
  If pSquint(cyc)<pSquintTarget(cyc) Then pSquint(cyc)=pSquint(cyc)+pSquintSpeed(cyc)
  If pSquint(cyc)>pSquintTarget(cyc) Then pSquint(cyc)=pSquint(cyc)-pSquintSpeed(cyc)
  scaler#=0.909-PercentOf#(0.18,pSquint(cyc))
  ScaleEntity FindChild(p(cyc),"L_Eye"),scaler#,scaler#,scaler#
  scaler#=0.909-PercentOf#(0.26,pSquint(cyc))
  ScaleEntity FindChild(p(cyc),"R_Eye"),scaler#,scaler#,scaler#
  ;facial expressions
  If GrimaceViable(cyc) Then pSpeaking(cyc)=1 : pEyes(cyc)=1
  FacialExpressions(cyc) 
  ;bind to cross
  If charCrucified(pChar(cyc))>0
   cross=FindChild(wArchitecture,"Cross"+Dig$(charCrucified(pChar(cyc)),10)) 
   PositionEntity pPivot(cyc),EntityX(cross),EntityY(cross),EntityZ(cross)
   RotateEntity pPivot(cyc),EntityPitch(cross),EntityYaw(cross),EntityRoll(cross)
   height#=Float#(charHeight(pChar(cyc)))*0.216
   MoveEntity pPivot(cyc),0,-height#,4
   pA#(cyc)=EntityYaw(cross)
   EntityType pPivot(cyc),0,0
  EndIf
  ;smooth head turning
  v=pFoc(cyc) : focus=0
  If HeadViable(cyc) And v>0 Then focus=1
  If pChar(cyc)=charJesus And gamPromo=74 And promoTim>675 Then focus=2
  If pChar(cyc)=charStar And (gamStory=83 Or (gamPromo=82 And promoTim>2125)) Then focus=3
  If focus>0
   pLookTX#(cyc)=pLimbX#(v,1) : pLookTY#(cyc)=pLimbY#(v,1) : pLookTZ#(cyc)=pLimbZ#(v,1) 
   If focus=2
    pLookTX#(cyc)=0 : pLookTY#(cyc)=200 : pLookTZ#(cyc)=-100
    If promoTim>1000 And promoTim<1300 Then pLookTX#(cyc)=100
    If promoTim>1325 And promoTim<1625 Then pLookTX#(cyc)=-100
   EndIf 
   If focus=3 Then pLookTX#(cyc)=camX# : pLookTY#(cyc)=camY# : pLookTZ#(cyc)=camZ#
   GetSmoothSpeeds(pLookX#(cyc),pLookTX#(cyc),pLookY#(cyc),pLookTY#(cyc),pLookZ#(cyc),pLookTZ#(cyc),30)
   If speedX#<1.0 And speedY#<1.0 And speedZ#<1.0
    speedX#=speedX#*2
    speedY#=speedY#*2
    speedZ#=speedZ#*2 
   EndIf
   If pLookX#(cyc)<pLookTX#(cyc) Then pLookX#(cyc)=pLookX#(cyc)+speedX#
   If pLookX#(cyc)>pLookTX#(cyc) Then pLookX#(cyc)=pLookX#(cyc)-speedX#
   If pLookY#(cyc)<pLookTY#(cyc) Then pLookY#(cyc)=pLookY#(cyc)+speedY#
   If pLookY#(cyc)>pLookTY#(cyc) Then pLookY#(cyc)=pLookY#(cyc)-speedY#
   If pLookZ#(cyc)<pLookTZ#(cyc) Then pLookZ#(cyc)=pLookZ#(cyc)+speedZ#
   If pLookZ#(cyc)>pLookTZ#(cyc) Then pLookZ#(cyc)=pLookZ#(cyc)-speedZ#
  Else 
   ProjectDummy(cyc,0,0,50)
   pLookX#(cyc)=EntityX(dummy)
   pLookY#(cyc)=pLimbY#(cyc,1)
   pLookZ#(cyc)=EntityZ(dummy) 
  EndIf
  ;body swaying
  weaver#=4.0
  If pAnim(cyc)=11 And pBodyZA#(cyc)=>-5 And pBodyZA#(cyc)=<5 Then weaver#=0.25
  If pAnim(cyc)=12 Then weaver#=0.5
  If pBodyXA#(cyc)<pBodyTXA#(cyc) Then pBodyXA#(cyc)=pBodyXA#(cyc)+weaver#
  If pBodyXA#(cyc)>pBodyTXA#(cyc) Then pBodyXA#(cyc)=pBodyXA#(cyc)-weaver#
  If pBodyXA#(cyc)=>pBodyTXA#(cyc)-weaver# And pBodyXA#(cyc)=<pBodyTXA#(cyc)+weaver# Then pBodyXA#(cyc)=pBodyTXA#(cyc)
  If pBodyZA#(cyc)<pBodyTZA#(cyc) Then pBodyZA#(cyc)=pBodyZA#(cyc)+weaver#
  If pBodyZA#(cyc)>pBodyTZA#(cyc) Then pBodyZA#(cyc)=pBodyZA#(cyc)-weaver#
  If pBodyZA#(cyc)=>pBodyTZA#(cyc)-weaver# And pBodyZA#(cyc)=<pBodyTZA#(cyc)+weaver# Then pBodyZA#(cyc)=pBodyTZA#(cyc) 
  ;update display
  pA#(cyc)=CleanAngle(pA#(cyc))
  RotateEntity p(cyc),0,pA#(cyc),0
  RotateEntity pPivot(cyc),0,pA#(cyc),0
  PositionEntity p(cyc),pX#(cyc),pY#(cyc),pZ#(cyc)
  ;shadow
  If charCrucified(pChar(cyc))>0
   ResetEntity pShadow(cyc)
   EntityType pShadow(cyc),0,0
   PositionEntity pShadow(cyc),pX#(cyc),TerrainY(wTerrain,pX#(cyc),0,pZ#(cyc))+0.5,pZ#(cyc)
  Else
   ResetEntity pShadow(cyc)
   PositionEntity pShadow(cyc),pX#(cyc),pLimbY#(cyc,1),pZ#(cyc)
   EntityType pShadow(cyc),2,0
   EntityRadius pShadow(cyc),3,0.75
   MoveEntity pShadow(cyc),0,0,500
  EndIf
 Next
End Function

;-----------------------------------------------------------------
;////////////////////// RELATED FUNCTIONS ////////////////////////
;-----------------------------------------------------------------

;TRANSLATE VALUE IN TERMS OF HEIGHT
Function TranslateHeight#(cyc,height#) 
 factor#=100+((charHeight(pChar(cyc))-60)*0.7083)
 height#=PercentOf#(height#,factor#)
 Return height#
End Function

;ENFORCE BLOCKS
Function EnforceBlocks(cyc)
 ;enemy bumping
 pHumanBlock(cyc)=0
 If charVisibility(pChar(cyc))>0.5 And pAnim(cyc)<>30 And pAnim(cyc)<>31
  For v=1 To no_plays
   If cyc<>v And charVisibility(pChar(v))>0.5 And pAnim(v)<>30 And pAnim(v)<>31
    width#=8
    If pOldX#(cyc)<pX#(v)+width# And pOldX#(cyc)>pX#(v)-width# And pOldZ#(cyc)<pZ#(v)+width# And pOldZ#(cyc)>pZ#(v)-width#
     trapped=1
    Else
     If pLimbY#(cyc,1)>pY#(v) And pY#(cyc)<pLimbY#(v,1)
      If pX#(cyc)<pX#(v)+width# And pX#(cyc)>pX#(v)-width# And pZ#(cyc)<pZ#(v)+width# And pZ#(cyc)>pZ#(v)-width#
       If pOldX#(cyc)<pX#(v)+width# And pOldX#(cyc)>pX#(v)-width# Then pZ#(cyc)=pOldZ#(cyc)
       If pOldZ#(cyc)<pZ#(v)+width# And pOldZ#(cyc)>pZ#(v)-width# Then pX#(cyc)=pOldX#(cyc)
       PositionEntity pPivot(cyc),pX#(cyc),EntityY(pPivot(cyc)),pZ#(cyc)
       If pAnim(cyc)=11 Or pAnim(cyc)=12 Then pNowhere(cyc)=pNowhere(cyc)+2
       pHumanBlock(cyc)=1
      EndIf
     EndIf
    EndIf
   EndIf
  Next
 EndIf
 ;stay above ground
 If pY#(cyc)<TerrainY(wTerrain,pX#(cyc),pY#(cyc),pZ#(cyc))-1
  PositionEntity pPivot(cyc),pX#(cyc),(TerrainY(wTerrain,pX#(cyc),pY#(cyc),pZ#(cyc))+1)+(TranslateHeight#(cyc,36)/2),pZ#(cyc)
 EndIf
 ;clock nowhere
 If pX#(cyc)>pOldX#(cyc)-(pSpeed#(cyc)/4) And pX#(cyc)<pOldX#(cyc)+(pSpeed#(cyc)/4) And pZ#(cyc)>pOldZ#(cyc)-(pSpeed#(cyc)/4) And pZ#(cyc)<pOldZ#(cyc)+(pSpeed#(cyc)/4)
  If pAnim(cyc)=11 Or pAnim(cyc)=12 Then pNowhere(cyc)=pNowhere(cyc)+2
 EndIf
End Function

;AUTOMATICALLY ADJUST ANGLE
Function AdjustAngle(cyc)
 If gotim>0 And TurnViable(cyc)>0
  ;honour directions
  If pAnim(cyc)<>11 And pAnim(cyc)<>12 And pAnim(cyc)<>158 Then pTA#(cyc)=RequestAngle#(cyc)
  ;aim CPU movements
  If (pControl(cyc)=0 Or charMind(pChar(cyc))<0) And pAnim(cyc)=>11 And pAnim(cyc)=<12 And pDizzyTim(cyc)=0 And pBlindTim(cyc)=0
   PositionEntity dummy,pActX#(cyc),pY#(cyc),pActZ#(cyc)
   PointEntity p(cyc),dummy
   pTA#(cyc)=CleanAngle#(EntityYaw(p(cyc)))
   RotateEntity p(cyc),0,pA#(cyc),0
  EndIf
  ;aim CPU attacks
  If (pControl(cyc)=0 Or charMind(pChar(cyc))<0) And pFoc(cyc)>0 And FindActor(cyc)=0 
   If pAnim(cyc)=51 Or (pAnim(cyc)=>60 And pAnim(cyc)=<79) Or (pAgenda(cyc)=1 And charAngerTim(pChar(cyc),pChar(pFoc(cyc)))>0) Or charMind(pChar(cyc))<0
    PointEntity p(cyc),p(pFoc(cyc))
    pTA#(cyc)=CleanAngle#(EntityYaw(p(cyc)))
    RotateEntity p(cyc),0,pA#(cyc),0
   EndIf
  EndIf
  ;make actors face each other
  If gamPromo>0 And pFoc(cyc)>0 And ((FindActor(cyc)>0 And FindActor(pFoc(cyc))>0) Or promoPublic>0)
   If InLine(cyc,p(pFoc(cyc)),45)=0
    PointEntity p(cyc),p(pFoc(cyc))
    pTA#(cyc)=CleanAngle#(EntityYaw(p(cyc)))
    RotateEntity p(cyc),0,pA#(cyc),0
   EndIf
  EndIf
  ;face the fig tree
  If gamLocation=10 And pChar(cyc)=charJesus
   If (gamStory=50 And gamPromo=0 And pAnim(cyc)<20 And pFoc(cyc)=0) Or (gamPromo=50 And promoTim<325)
    If InLine(cyc,FindChild(wArchitecture,"TreeG01"),45)=0
     PointEntity p(cyc),FindChild(wArchitecture,"TreeG01")
     pTA#(cyc)=CleanAngle#(EntityYaw(p(cyc)))
     RotateEntity p(cyc),0,pA#(cyc),0
    EndIf
   EndIf
  EndIf 
  ;pursue target
  If pA#(cyc)<>pTA#(cyc)
   If pAnim(cyc)<10 And SatisfiedAngle(pA#(cyc),pTA#(cyc),25)=0 Then ChangeAnim(cyc,10)
   turner#=pSpeed#(cyc)*2
   If TurnViable(cyc)=2 Then turner#=turner#/2
   If pDizzyTim(cyc)>0 Or pBlindTim(cyc)>0 Then turner#=turner#/2 
   If pAnim(cyc)<>151 And pAnim(cyc)<>153 And pAnim(cyc)<>155 And pAnim(cyc)<>157 And pAnim(cyc)<>158 And (pAnim(cyc)<90 Or pAnim(cyc)=>110)
    turner#=BoostTurn#(pA#(cyc),pTA#(cyc),turner#,3)
   EndIf
   pA#(cyc)=pA#(cyc)+ReachAngle#(pA#(cyc),pTA#(cyc),turner#)
   pA#(cyc)=CleanAngle#(pA#(cyc))
   If SatisfiedAngle(pA#(cyc),pTA#(cyc),turner#*2) Then pA#(cyc)=pTA#(cyc)
  EndIf
 EndIf
End Function

;MAGNIFY TURNING SPEED
Function BoostTurn#(sA#,tA#,speed#,factor)
 turner#=speed#
 For count=1 To 18
  If SatisfiedAngle(sA#,tA#,count*10)=0 Then turner#=turner#+(speed#/3)
 Next
 Return turner#
End Function

;SCAN BODY
Function ScanBody(cyc)
 ;reset by default
 scanner=0
 For count=0 To 6
  pScanX#(cyc,count)=pX#(cyc)
  pScanZ#(cyc,count)=pZ#(cyc)
 Next
 ;find dimensions
 forward=0 : backward=0
 If AttackViable(cyc)=3 Then forward=1 : backward=0
 If AttackViable(cyc)=4 Then forward=1 : backward=1
 If pAnim(cyc)=120 Or pAnim(cyc)=121 Or pAnim(cyc)=122 Or pAnim(cyc)=124 Or pAnim(cyc)=125 Or pAnim(cyc)=129 Or pAnim(cyc)=138 Or pAnim(cyc)=139 Or pAnim(cyc)=143 Then forward=1 : backward=1
 If pAnim(cyc)=127 Or pAnim(cyc)=128 Or pAnim(cyc)=137 Then forward=1 : backward=0
 If GetDistance#(pLimbX#(cyc,36),pLimbZ#(cyc,36),pLimbX#(cyc,1),pLimbZ#(cyc,1))=>10 Then backward=1
 If GetDistance#(pLimbX#(cyc,36),pLimbZ#(cyc,36),pLimbX#(cyc,41),pLimbZ#(cyc,41))=>10 Or GetDistance#(pLimbX#(cyc,36),pLimbZ#(cyc,36),pLimbX#(cyc,44),pLimbZ#(cyc,44))=>10 Then forward=1
 ;forward scan
 If forward>0
  PositionEntity dummy,pX#(cyc),pY#(cyc),pZ#(cyc)
  RotateEntity dummy,0,pA#(cyc),0
  For depth=1 To forward
   MoveEntity dummy,0,0,8
   scanner=scanner+1
   pScanX#(cyc,scanner)=EntityX(dummy)
   pScanZ#(cyc,scanner)=EntityZ(dummy)
  Next
 EndIf
 ;backward scan
 If backward>0
  PositionEntity dummy,pX#(cyc),pY#(cyc),pZ#(cyc)
  RotateEntity dummy,0,pA#(cyc),0
  For depth=1 To backward
   MoveEntity dummy,0,0,-8
   scanner=scanner+1
   pScanX#(cyc,scanner)=EntityX(dummy)
   pScanZ#(cyc,scanner)=EntityZ(dummy)
  Next
 EndIf
End Function

;PROJECT DUMMY (FROM PLAYER)
Function ProjectDummy(cyc,advanceX#,advanceY#,advanceZ#)
 PositionEntity dummy,pX#(cyc),pY#(cyc),pZ#(cyc)
 RotateEntity dummy,0,pA#(cyc),0
 MoveEntity dummy,advanceX#,advanceY#,advanceZ#
End Function

;RISK INJURY
Function RiskInjury(cyc,limb,factor)
 chance=100*factor
 randy=Rnd(0,chance)
 If randy=<1 And pInjured(cyc,limb)=0
  If charHealth(pChar(cyc))>0 Then ProduceSound(p(cyc),sAgony(Rnd(1,3)),GetVoice(cyc),1)
  If limb=1 
   charHealth(pChar(cyc))=charHealth(pChar(cyc))-(charHealth(pChar(cyc))/4)
   If charMind(pChar(cyc))>0 Then charMind(pChar(cyc))=charMind(pChar(cyc))-(charMind(pChar(cyc))/4)
   pHP(cyc)=pHP(cyc)/2
  Else
   charHealth(pChar(cyc))=charHealth(pChar(cyc))/2
   If charMind(pChar(cyc))>0 Then charMind(pChar(cyc))=charMind(pChar(cyc))/2
   pHP(cyc)=0
  EndIf
  pDT(cyc)=pDT(cyc)+(pDT(cyc)/2)
  pInjured(cyc,limb)=Rnd(1,100)
  pInjured(cyc,limb)=pInjured(cyc,limb)*100
  If limb=5 And pScar(cyc,1)<3 Then pScar(cyc,1)=3
  pReaction(cyc)=110+limb
 EndIf
End Function
 
;FIND DEBILITATING INJURY
Function FindInjury(cyc) ;0=none, 1=minor, 2=debilitating
 value=0
 If pInjured(cyc,1)>0 Then value=1
 For count=0 To 5
  If pInjured(cyc,count)>0 And count<>1 Then value=2
 Next
 Return value
End Function

;MONITOR STATUS
Function MonitorStatus(cyc) 
 ;dizzy/blind state
 pDizzyTim(cyc)=pDizzyTim(cyc)-1
 If pDizzyTim(cyc)>0 And pInjured(cyc,5)>0 Then pDizzyTim(cyc)=pDizzyTim(cyc)+Rnd(0,1)
 If pDizzyTim(cyc)=1 And pBlindTim(cyc)=0 And pAnim(cyc)<20 Then ChangeAnim(cyc,110)
 If pDizzyTim(cyc)<0 Then pDizzyTim(cyc)=0
 If charPower(pChar(cyc))=18 Then pDizzyTim(cyc)=0 
 pBlindTim(cyc)=pBlindTim(cyc)-1
 If pBlindTim(cyc)=1 And pDizzyTim(cyc)=0 And pAnim(cyc)<20 Then ChangeAnim(cyc,110)
 If pBlindTim(cyc)<0 Then pBlindTim(cyc)=0
 If charPower(pChar(cyc))=18 Then pBlindTim(cyc)=0
 If pChar(cyc)=charBlind And gamStory=<40 And gamPromo<>40 Then pBlindTim(cyc)=1000 
 If pControl(cyc)=0 And pScar(cyc,45)=>5 And pScar(cyc,46)=>5 And pChar(cyc)<>charJesus Then pBlindTim(cyc)=1000
 If (pDizzyTim(cyc)>0 Or pBlindTim(cyc)>0) And pAnim(cyc)<20
  randy=Rnd(0,200)
  If randy=0 Then ProduceSound(p(cyc),sPain(Rnd(1,8)),GetVoice(cyc),0.5)
  If randy=<20 Then charHealth(pChar(cyc))=charHealth(pChar(cyc))-1
  If randy=>21 And randy=<40 And charMind(pChar(cyc))>0 Then charMind(pChar(cyc))=charMind(pChar(cyc))-1
  chance=pHP(cyc)
  If chance<100 Then chance=100
  randy=Rnd(0,chance)
  If randy=0 Then pHP(cyc)=0 : pHurtA#(cyc)=Rnd(0,360)
  DropWeapon(cyc,100)
 EndIf
 ;injured state
 If FindActor(cyc)=0
  For count=0 To 5
   pInjured(cyc,count)=pInjured(cyc,count)-1
   If pInjured(cyc,count)<0 Then pInjured(cyc,count)=0
   If pChar(cyc)=charLeper And gamStory=<16 And gamPromo<>16 And pInjured(cyc,count)<1000 Then pInjured(cyc,count)=1000
  Next
 EndIf
 If pChar(cyc)=charHandless And gamStory=<36 And gamPromo<>36 And pInjured(cyc,1)<1000 Then pInjured(cyc,1)=1000 
 If pChar(cyc)=charJesus And gamStory=>73 And gamStory=<74 And pInjured(cyc,0)<1000 Then pInjured(cyc,0)=1000 
 If FindInjury(cyc)>0 And AttackViable(cyc)=1 And FindActor(cyc)=0
  randy=Rnd(0,1000) 
  If randy=<1 Then ProduceSound(p(cyc),sPain(Rnd(1,8)),GetVoice(cyc),Rnd(0.1,0.25))
  If randy=<100
   charHealth(pChar(cyc))=charHealth(pChar(cyc))-Rnd(0,1)
   If charMind(pChar(cyc))>0 Then charMind(pChar(cyc))=charMind(pChar(cyc))-Rnd(0,1)
  EndIf
  If randy=<25 And FindInjury(cyc)>1 And AttackViable(cyc)=1 Then pHP(cyc)=pHP(cyc)-10 : pHurtA#(cyc)=RandomFall#(pA#(cyc)+180)
  If randy=0
   For limb=0 To 5
    If pInjured(cyc,limb)>5000
     pHP(cyc)=0 : pHurtA#(cyc)=RandomFall#(pA#(cyc)+180)
     If pDT(cyc)<optLieHP Then pDT(cyc)=pDT(cyc)+Rnd(0,100)
    EndIf
   Next
  EndIf
 EndIf
 If pAnim(cyc)<20 And pDizzyTim(cyc)=0 And pBlindTim(cyc)=0 And FindActor(cyc)=0
  randy=Rnd(0,1000)
  If randy=1 And pInjured(cyc,1)>0 Then ChangeAnim(cyc,111)
  If randy=2 And pInjured(cyc,2)>0 Then ChangeAnim(cyc,112)
  If randy=3 And pInjured(cyc,3)>0 Then ChangeAnim(cyc,113)
  If randy=4 And (pInjured(cyc,4)>0 Or pInjured(cyc,0)>0) Then ChangeAnim(cyc,114)
  If randy=5 And pInjured(cyc,5)>0 Then ChangeAnim(cyc,110) : ProduceSound(p(cyc),sPain(Rnd(1,8)),GetVoice(cyc),0.5)
 EndIf
 ;cross carrying
 If pHolding(cyc)>0 And weapHold(weapType(pHolding(cyc)))=3 And FindActor(cyc)=0
  randy=Rnd(0,20)
  If randy=<1 
   charHealth(pChar(cyc))=charHealth(pChar(cyc))-1 : pHP(cyc)=pHP(cyc)-1
   If charMind(pChar(cyc))>0 Then charMind(pChar(cyc))=charMind(pChar(cyc))-1
  EndIf
  If randy=<3 Then charSoul(pChar(cyc))=charSoul(pChar(cyc))+1
 EndIf
 ;coveting a possession
 If pHolding(cyc)>0 And weapPurpose(weapType(pHolding(cyc)))=<5 And FindActor(cyc)=0
  chance=50
  If weapPurpose(weapType(pHolding(cyc)))=4 Then chance=chance/4
  randy=Rnd(0,chance)
  If randy=<5 And charMind(pChar(cyc))>0 Then charMind(pChar(cyc))=charMind(pChar(cyc))+1
  If randy=0 Then charSoul(pChar(cyc))=charSoul(pChar(cyc))-1
 EndIf
 ;down time
 pDT(cyc)=pDT(cyc)-1
 If FindInjury(cyc)>1 Then pDT(cyc)=pDT(cyc)+Rnd(0,1)
 healthFactor=GetPercent#(charHealth(pChar(cyc)),1000)
 chance=2000-(healthFactor*10)
 randy=Rnd(0,chance)
 If randy=<1 Then pDT(cyc)=pDT(cyc)/2
 If randy=2 Then pDT(cyc)=0
 If pDT(cyc)<0 Then pDT(cyc)=0
 If charPower(pChar(cyc))=18 Then pDT(cyc)=0 
 ;limb logic
 If pScar(cyc,21)=>5 Then DropWeapon(cyc,0)
 If pScar(cyc,40)=>5 And pScar(cyc,43)=>5
  If AttackViable(cyc)=>1 And AttackViable(cyc)=<2
   If pAnim(cyc)<>20 And pAnim(cyc)<>21 And pAnim(cyc)<>23 And pAnim(cyc)<>24 Then pHP(cyc)=0 
  EndIf
 EndIf  
 ;HP management
 If FindInjury(cyc)=<1 And pDizzyTim(cyc)=0 And pBlindTim(cyc)=0
  randy=Rnd(0,100)
  If randy=<10 And pHP(cyc)>0 And pAnim(cyc)<>12 Then pHP(cyc)=pHP(cyc)+1
 EndIf
 If pHP(cyc)<0 Then pHP(cyc)=0 
 healthChunk=charHealth(pChar(cyc))
 If healthChunk<100 Then healthChunk=100
 If pHP(cyc)>healthChunk Then pHP(cyc)=healthChunk 
 ;health management
 If gamPromo=0 And charHealth(pChar(cyc))>0
  If pAnim(cyc)=21 Or pAnim(cyc)=150 Or pAnim(cyc)=152 Or pAnim(cyc)=154 Or pAnim(cyc)=156
   randy=Rnd(0,5)
   If randy=0 Or (randy=<1 And pAnim(cyc)=21) Then charHealth(pChar(cyc))=charHealth(pChar(cyc))+1
  Else 
   chance=50
   If pAnim(cyc)=12 Or (pAnim(cyc)=>60 And pAnim(cyc)=<79) Or pAnim(cyc)=142 Then chance=chance/2
   randy=Rnd(0,chance)
   If randy=<1 Then charHealth(pChar(cyc))=charHealth(pChar(cyc))-1
  EndIf
 EndIf
 If charHealth(pChar(cyc))<0 Then charHealth(pChar(cyc))=0 
 If charHealth(pChar(cyc))>1000 Then charHealth(pChar(cyc))=1000
 If charShowHealth(pChar(cyc))<charHealth(pChar(cyc)) Then charShowHealth(pChar(cyc))=charShowHealth(pChar(cyc))+10
 If charShowHealth(pChar(cyc))>charHealth(pChar(cyc)) Then charShowHealth(pChar(cyc))=charShowHealth(pChar(cyc))-10
 If charShowHealth(pChar(cyc))=>charHealth(pChar(cyc))-10 And charShowHealth(pChar(cyc))=<charHealth(pChar(cyc))+10 Then charShowHealth(pChar(cyc))=charHealth(pChar(cyc))
 ;mind management
 If pChar(cyc)<>charJesus
  If charMind(pChar(cyc))=<0 And charOldMind(pChar(cyc))>0 And FindActor(cyc)=0 And gamTrial=0 Then pReaction(cyc)=164
  If charMind(pChar(cyc))=>0 And charMind(pChar(cyc))<100 And charOldMind(pChar(cyc))<0
   If pAnim(cyc)<>164 And pReaction(cyc)<>164 Then pHP(cyc)=0 : pDizzyTim(cyc)=100 : charMind(pChar(cyc))=500
  EndIf
  charOldMind(pChar(cyc))=charMind(pChar(cyc))
 EndIf
 If gamPromo=0 And pAnim(cyc)<>30 And pAnim(cyc)<>31
  ;If pAnim(cyc)=21
   ;randy=Rnd(0,10)
   ;If randy=<1 And charMind(pChar(cyc))>0 Then charMind(pChar(cyc))=charMind(pChar(cyc))+1
  ;Else
   randy=Rnd(0,25)
   If randy=<1 And charMind(pChar(cyc))>0 Then charMind(pChar(cyc))=charMind(pChar(cyc))-1
  ;EndIf
  If charMind(pChar(cyc))<0 Or pChar(cyc)=charJesus Then charMind(pChar(cyc))=charMind(pChar(cyc))+1
 EndIf
 If charMind(pChar(cyc))<-1000 Then charMind(pChar(cyc))=-1000
 If charMind(pChar(cyc))>1000 Then charMind(pChar(cyc))=1000
 If charShowMind(pChar(cyc))<charMind(pChar(cyc)) Then charShowMind(pChar(cyc))=charShowMind(pChar(cyc))+10
 If charShowMind(pChar(cyc))>charMind(pChar(cyc)) Then charShowMind(pChar(cyc))=charShowMind(pChar(cyc))-10
 If charShowMind(pChar(cyc))=>charMind(pChar(cyc))-10 And charShowMind(pChar(cyc))=<charMind(pChar(cyc))+10 Then charShowMind(pChar(cyc))=charMind(pChar(cyc))
 ;soul management
 If gamPromo=0
  randy=Rnd(0,200)
  If pAnim(cyc)<>23 And pAnim(cyc)<>30 And pAnim(cyc)<>31
   If randy=<1 And charSoul(pChar(cyc))>0 Then charSoul(pChar(cyc))=charSoul(pChar(cyc))-1
  EndIf
  randy=Rnd(0,100)
  If randy=<1 And charSoul(pChar(cyc))<0 Then charSoul(pChar(cyc))=charSoul(pChar(cyc))+1 
  randy=Rnd(0,10)
  If randy=<1 And InProximity(cyc,charPlayer(charJesus),30) Then charSoul(pChar(cyc))=charSoul(pChar(cyc))+1 
  If randy=<1 And InProximity(cyc,charPlayer(charSatan),30) Then charSoul(pChar(cyc))=charSoul(pChar(cyc))-1  
 EndIf
 If charRole(pChar(cyc))=1 And charSoul(pChar(cyc))>250 Then charSoul(pChar(cyc))=charSoul(pChar(cyc))-1  
 If charSoul(pChar(cyc))<-1000 Then charSoul(pChar(cyc))=-1000
 If charSoul(pChar(cyc))>1000 Then charSoul(pChar(cyc))=1000
 If charShowSoul(pChar(cyc))<charSoul(pChar(cyc)) Then charShowSoul(pChar(cyc))=charShowSoul(pChar(cyc))+10
 If charShowSoul(pChar(cyc))>charSoul(pChar(cyc)) Then charShowSoul(pChar(cyc))=charShowSoul(pChar(cyc))-10
 If charShowSoul(pChar(cyc))=>charSoul(pChar(cyc))-10 And charShowSoul(pChar(cyc))=<charSoul(pChar(cyc))+10 Then charShowSoul(pChar(cyc))=charSoul(pChar(cyc))
 ;look after CPUs
 If pControl(cyc)=0 And charCrucified(pChar(cyc))=0 And FindPrison(cyc,1)=0
  randy=Rnd(0,1000)
  If randy=1 And charHealth(pChar(cyc))>0 And charHealth(pChar(cyc))<250 Then charHealth(pChar(cyc))=Rnd(charHealth(pChar(cyc)),1000)
  If randy=2 And charMind(pChar(cyc))>0 And charMind(pChar(cyc))<250 Then charMind(pChar(cyc))=Rnd(charMind(pChar(cyc)),1000)
  If randy=3 Then charSoul(pChar(cyc))=Rnd(-1000,1000)
 EndIf
 If pChar(cyc)=charJesus And charCrucified(pChar(cyc))=0 And gamStory<>47
  ;charHealth(pChar(cyc))=1000
  If gamStory<>17 And gamStory<>18 Then charMind(pChar(cyc))=1000
  charSoul(pChar(cyc))=1000
 EndIf
 ;miraculous powers
 If gamPromo=0 
  charPowerTim(pChar(cyc))=charPowerTim(pChar(cyc))-1
  If charPower(pChar(cyc))=9 And optFrameRate>30 Then charPowerTim(pChar(cyc))=charPowerTim(pChar(cyc))+Rnd(0,1)
  If charPower(pChar(cyc))=9 And optFrameRate<30 Then charPowerTim(pChar(cyc))=charPowerTim(pChar(cyc))-Rnd(0,1)
 EndIf
 If charPowerTim(pChar(cyc))<0 Or (charSoul(pChar(cyc))=<0 And charPower(pChar(cyc))<>20)
  charPower(pChar(cyc))=0 : charPowerTim(pChar(cyc))=0
 EndIf 
 ;enflamed hand!
 If charPower(pChar(cyc))=20 Or (gamPromo=148 And pChar(cyc)=charStar)
  If pAnim(cyc)=24 Or (pAnim(cyc)=25 And pAnimTim(cyc)>5)
   limb=8
   CreateParticle(pLimbX#(cyc,limb),pLimbY#(cyc,limb),pLimbZ#(cyc,limb),-1,9)
   randy=Rnd(0,20)
   If randy=<1 Then CreateParticle(pLimbX#(cyc,limb),pLimbY#(cyc,limb),pLimbZ#(cyc,limb),-1,2)
   If randy=2 Then CreateParticle(pLimbX#(cyc,limb),pLimbY#(cyc,limb),pLimbZ#(cyc,limb),-1,13) 
  EndIf
 EndIf
 ;attribute exhaustion
 exhaust=75+(charHealth(pChar(cyc))/40)
 pStrength(cyc)=PercentOf#(charStrength(pChar(cyc)),exhaust) 
 If charPower(pChar(cyc))=18 Then pStrength(cyc)=200
 pAgility(cyc)=PercentOf#(charAgility(pChar(cyc)),exhaust) 
 If charPower(pChar(cyc))=6 Then pAgility(cyc)=200
 ;movement speed
 defaultSpeed#=0.1+(Float(pAgility(cyc))/100)
 If pY#(cyc)<wWaterLevel# Then submerge=100-(GetDiff#(wWaterLevel#,pY#(cyc))*2) Else submerge=100
 If submerge<25 Then submerge=25
 defaultSpeed#=PercentOf#(defaultSpeed#,submerge) 
 pSpeed#(cyc)=defaultSpeed#
 If pAnim(cyc)<20
  If charHealth(pChar(cyc))=<100 Then pSpeed#(cyc)=defaultSpeed#-(defaultSpeed#/3)
  If pHolding(cyc)>0 And weapHold(weapType(pHolding(cyc)))=3 Then pSpeed#(cyc)=defaultSpeed#/2
  If FindInjury(cyc)>1 Then pSpeed#(cyc)=defaultSpeed#/2
  If pDizzyTim(cyc)>0 Or pBlindTim(cyc)>0 Then pSpeed#(cyc)=defaultSpeed#/2
 EndIf
End Function