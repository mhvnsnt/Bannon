;//////////////////////////////////////////////////////////////////////////////
;---------------------------- GRASS ROOTS: PLAYERS ----------------------------
;//////////////////////////////////////////////////////////////////////////////

;-----------------------------------------------------------------
;//////////////////////// LOAD PLAYERS ///////////////////////////
;-----------------------------------------------------------------
Function LoadPlayers()
 For cyc=1 To no_plays
  ;establish teams
  If matchSubstitute=0 Then pControl(cyc)=0
  teamCount(pTeam(cyc))=teamCount(pTeam(cyc))+1
  pPosition(cyc)=teamCount(pTeam(cyc))
  teamChar(pTeam(cyc),pPosition(cyc))=cyc
  If matchType<>3 And matchType<>4 Then pChar(cyc)=squadRoster(teamSquad(pTeam(cyc)),pPosition(cyc))
  If teamKeeper(pTeam(cyc))=0 Then teamKeeper(pTeam(cyc))=cyc
  If cyc<no_plays And matchType=>2 And matchType=<4 Then teamKeeper(pTeam(cyc))=0
  teamNearest(pTeam(cyc))=cyc
  ;generate model
  Loader("Please Wait","Loading "+charName$(pChar(cyc)))
  p(cyc)=LoadAnimMesh("Models/Bodies/"+textModel$(charModel(pChar(cyc)))+".3ds")
  LoadSequences(cyc)
  ApplyCostume(cyc,pChar(cyc))
  ;shirt number
  If charKitPreset(pChar(cyc))>0 And charKitStyle(pChar(cyc))=>3
   If matchType<>3 Or cyc=teamKeeper(pTeam(cyc)) Then EntityTexture pLimb(cyc,3),tNumber(pPosition(cyc)),0,4
   If matchType=3 And cyc<>teamKeeper(pTeam(cyc)) Then EntityTexture pLimb(cyc,3),tNumber(cyc),0,4
  EndIf
  ;apply eyes
  pEyes(cyc)=charEyes(pChar(cyc)) : pOldEyes(cyc)=-1
  If tEyes(pEyes(cyc))>0 Then EntityTexture pLimb(cyc,1),tEyes(pEyes(cyc)),0,3
  ;no scars by default
  For limb=1 To 40
   If charLoaded(pChar(cyc))=0 Then pScar(cyc,limb)=0
  Next
  ;hide ball
  EntityAlpha FindChild(p(cyc),"Ball"),0
  HideEntity FindChild(p(cyc),"Gun")
  If game=1 And pTeam(cyc)=2 And (gamPromo=5 Or gamPromo=38) Then ShowEntity FindChild(p(cyc),"Gun")
  ;location
  If charLoaded(pChar(cyc))=0
   If teamSide(pTeam(cyc))=1 Then pX#(cyc)=wPitchX1# : pZ#(cyc)=Rnd(wPitchZ1#,wGoalZ#-80)
   If teamSide(pTeam(cyc))=2 Then pX#(cyc)=wPitchX2# : pZ#(cyc)=Rnd(wGoalZ#+80,wPitchZ2#)
   If matchType=>2 And matchType=<4 And cyc<no_plays Then pX#(cyc)=wGoalX#+Rnd(0,100) : pZ#(cyc)=wGoalZ#+Rnd(-200,200)
   If matchType=>2 And matchType=<4 And cyc=no_plays Then pX#(cyc)=wPitchX2#-100 : pZ#(cyc)=wGoalZ#+Rnd(-200,200) 
   pOldX#(cyc)=pX#(cyc) : pOldZ#(cyc)=pZ#(cyc)
   pTX#(cyc)=wPitchX1#+((wPitchLength#/100)*teamDefendX#(pTeam(cyc),pPosition(cyc)))
   pTZ#(cyc)=wPitchZ1#+((wPitchWidth#/100)*teamDefendZ#(pTeam(cyc),pPosition(cyc)))
   pSubX#(cyc)=9999 : pSubZ#(cyc)=9999
   pA#(cyc)=Rnd(0,360) : pTA#(cyc)=pA#(cyc)
  EndIf
  pY#(cyc)=wGoalY#+40 : pGravity#(cyc)=0
  PositionEntity p(cyc),pX#(cyc),pY#(cyc),pZ#(cyc)
  RotateEntity p(cyc),0,pA#(cyc),0
  scaler#=charHeight(pChar(cyc))*0.0025
  ScaleEntity p(cyc),0.34+scaler#,0.34+scaler#,0.34+scaler#
  Animate p(cyc),1,0.3,pSeq(cyc,1),0
  ;collision detection
  pPivot(cyc)=CreatePivot()
  EntityType pPivot(cyc),1,0
  EntityRadius pPivot(cyc),8,18
  PositionEntity pPivot(cyc),pX#(cyc),pY#(cyc),pZ#(cyc)
  ;reset values
  pAnim(cyc)=0 : pAnimTim(cyc)=0
  If charLoaded(pChar(cyc))=0
   pAgenda(cyc)=1 : pNowhere(cyc)=99
   pScore(cyc)=0
  EndIf
  ;health issues
  pHealth(cyc)=charHealth(pChar(cyc))
  If game=0 Then pHealthLimit(cyc)=100
  If game=1 Then pHealthLimit(cyc)=charOldHealth(pChar(cyc))
  If charInjured(pChar(cyc))>0 Then pInjured(cyc)=1 Else pInjured(cyc)=0
  ;status
  If charLoaded(pChar(cyc))=0
   offset=0 
   If matchHandicap=1 ;assist player
    If pTeam(cyc)=1 Then offset=5
    If pTeam(cyc)<>1 Then offset=-5
   EndIf
   If matchHandicap=2 ;assist opposition
    If pTeam(cyc)=1 Then offset=-5
    If pTeam(cyc)<>1 Then offset=5
   EndIf
   charPower(pChar(cyc))=charPower(pChar(cyc))+offset
   charAccuracy(pChar(cyc))=charAccuracy(pChar(cyc))+offset
   charSkill(pChar(cyc))=charSkill(pChar(cyc))+offset
   charSpeed(pChar(cyc))=charSpeed(pChar(cyc))+offset
   charStamina(pChar(cyc))=charStamina(pChar(cyc))+offset
  EndIf
  pDefSpeed#(cyc)=0.25+(Float(charSpeed(pChar(cyc)))/150)
  pSpeed#(cyc)=pDefSpeed#(cyc)
  ;shadow
  pShadow(cyc)=LoadSprite("World/Sprites/Shadow.png",12)
  ScaleSprite pShadow(cyc),10,10
  RotateEntity pShadow(cyc),90,0,0
  SpriteViewMode pShadow(cyc),2
  EntityAlpha pShadow(cyc),0.125
  ;highlighter
  pHighlight(cyc)=LoadSprite("World/Sprites/Highlight.png",12)
  ScaleSprite pHighlight(cyc),12,12
  RotateEntity pHighlight(cyc),90,0,0
  SpriteViewMode pHighlight(cyc),2
  EntityAlpha pHighlight(cyc),0.8
  ;tags
  If optTags>0
   pTag(cyc)=CreateSprite()
   SpriteViewMode pTag(cyc),1
   EntityFX pTag(cyc),1
   EntityAlpha pTag(cyc),0.7
   HideEntity pTag(cyc)
  EndIf
  ;clock loading
  If game=1 And matchType<>4 And charPlayed(pChar(cyc))=0
   If charSquad(pChar(cyc))=gamTeam Then charMatches(pChar(cyc))=charMatches(pChar(cyc))+1 
   charPlayed(pChar(cyc))=1
  EndIf
  charLoaded(pChar(cyc))=1
 Next
End Function

;------------------------------------------------------------
;///////////////////// PLAYER CYCLE /////////////////////////
;------------------------------------------------------------
Function PlayerCycle()
 For cyc=1 To no_plays
  ;honour collision detection
  pGround#(cyc)=EntityY(pShadow(cyc))
  pX#(cyc)=EntityX(pPivot(cyc))
  pY#(cyc)=EntityY(pPivot(cyc))-18
  pZ#(cyc)=EntityZ(pPivot(cyc))
  ;enforce blocks
  EnforceBlocks(cyc)
  ;find possession
  If LegalMan(cyc) And BallProximity(cyc,12,1) And pAnim(cyc)=<2 And ballHeld=0 And ballKickTim=0 And ballSpeed#<pSpeed#(cyc)*8
   ballPossess=cyc
   If cyc<>ballLastPossess
    If ballSpeed#>pSpeed#(cyc)*3 Or DirPressed(cyc)=0 Then ChangeAnim(cyc,70)
    If ballSpeed#>pSpeed#(cyc) And ballY#>pY#(cyc)+10 And ballY#<pY#(cyc)+20 Then ChangeAnim(cyc,70)
    If ballSpeed#>pSpeed#(cyc) And ballY#=>pY#(cyc)+20 And ballY#<pY#(cyc)+30 Then ChangeAnim(cyc,71)
   EndIf
   If ballGravity#>1.0 Then ballGravity#=0
   If ballSpeed#>pSpeed#(cyc)*3 Then ballSpeed#=pSpeed#(cyc)*2.0
   If ballFollowTim=0 Then ballA#=pTA#(cyc)
   If DirPressed(cyc)=0 And ballSpeed#>pSpeed#(cyc) Then ballSpeed#=Rnd(pSpeed#(cyc)/4,pSpeed#(cyc))
   If DirPressed(cyc)=1 And BallProximity(cyc,5,1) And ballSpot=0
    stray#=PercentOf#(1.90,130-charSkill(pChar(cyc)))
    ballSpeed#=Rnd(pSpeed#(cyc)*1.75,pSpeed#(cyc)*(1.75+stray#))
    If ballDribbleTim=0
     ProduceSound(p(cyc),sImpact(Rnd(1,6)),optBallPitch,ballSpeed#/12) 
     randy=Rnd(0,3)
     If randy=0 And ballGravity#=<0 And ballY#=<ballGround# Then ballGravity#=Rnd(0.0,0.75)
     SpinBall(ballSpeed#*4)
     ballDribbleTim=Rnd(10,30)
    EndIf 
   EndIf  
  EndIf
  ;holding guarantees possession
  If ballHeld=cyc 
   ballPossess=cyc
   If pAnim(cyc)=<2 And LimbProximity(FindChild(p(cyc),"R_Palm"),10)=0 Then DropBall(cyc,0)
  EndIf
  ;check for input
  GetInput(cyc)
  ;translate input
  TranslateInput(cyc)
  ;monitor health
  MonitorStatus(cyc)
  ;manage animations
  Animations(cyc)
  ;adjust angle
  AdjustAngle(cyc)
  ;footsteps
  speeder#=1.0-pSpeed#(cyc)
  If speeder#<0.1 Then speeder#=0.1
  If pStepTim(cyc)>speeder#*60 
   If cyc=NearestToBall(1) Or cyc=NearestToBall(2)
    ProduceSound(p(cyc),sStep(Rnd(wStep,wStep+1)),22050,Rnd(0.1,0.3)) 
   EndIf
   If pY#(cyc)<0 
    CreateSpurt(pX#(cyc),0,pZ#(cyc),5,6)
    If ballOldPossess=cyc And ballY#>-5 Then CreateSpurt(ballX#,0,ballZ#,5,6)
    randy=Rnd(0,1)
    If randy=0 Then ProduceSound(p(cyc),sSplash,11025,Rnd(0.1,0.3))
   EndIf
   pStepTim(cyc)=0
  EndIf
  ;gravity
  If pY#(cyc)=pOldY#(cyc) And pGravity#(cyc)<-0.5 Then pGravity#(cyc)=-0.5
  If pGravity#(cyc)>-8.0 Then pGravity#(cyc)=pGravity#(cyc)-0.125
  MoveEntity pPivot(cyc),0,pGravity#(cyc),0 
 Next
End Function

;--------------------------------------------------------------
;////////////////// RELATED FUNCTIONS /////////////////////////
;--------------------------------------------------------------

;PRESERVE OLD POSITIONS
Function PreserveOldPositions()
 For cyc=1 To no_plays
  pOldX#(cyc)=pX#(cyc)
  pOldY#(cyc)=pY#(cyc)
  pOldZ#(cyc)=pZ#(cyc)
 Next
End Function

;DISPLAY PLAYERS
Function DisplayPlayers()
 For cyc=1 To no_plays
  ;paint scars
  If optGore>0
   ManageScars(cyc)
  EndIf
  ;facial expressions
  If pAnim(cyc)=>10
   pSpeaking(cyc)=1
   pEyes(cyc)=charEyes(pChar(cyc))-1
   If pAnim(cyc)=10 Or pAnim(cyc)=11 Then pEyes(cyc)=charEyes(pChar(cyc))+1
   If pEyes(cyc)<1 Then pEyes(cyc)=1
   If pEyes(cyc)>3 Then pEyes(cyc)=3
  EndIf
  FacialExpressions(cyc) 
  ;update display
  pA#(cyc)=CleanAngle(pA#(cyc))
  RotateEntity p(cyc),0,pA#(cyc),0
  RotateEntity pPivot(cyc),0,pA#(cyc),0
  PositionEntity p(cyc),pX#(cyc),pY#(cyc),pZ#(cyc)
  If KeyDown(87) Then HideEntity p(cyc)
  ;shadow
  ResetEntity pShadow(cyc)
  PositionEntity pShadow(cyc),pX#(cyc),pY#(cyc)+30,pZ#(cyc)
  EntityType pShadow(cyc),2,0
  EntityRadius pShadow(cyc),3,0.75
  MoveEntity pShadow(cyc),0,0,500
  If KeyDown(87) Then HideEntity pShadow(cyc)
  ;display tags
  DisplayTags(cyc)
 Next
End Function

;DISPLAY TAGS
Function DisplayTags(cyc)
 ;underfoot highlights
 HideEntity pHighlight(cyc)
 target=0
 If ballPossess=teamPlayer(pTeam(cyc)) And optPassAssist>0
  If cyc=NearestPlayer(teamPlayer(pTeam(cyc))) And FindOverride(teamPlayer(pTeam(cyc)))=0 Then target=1
 EndIf
 If (pControl(cyc)>0 And FindOverride(cyc)=0) Or (optTags=>2 And target=1)
  ShowEntity pHighlight(cyc)
  PositionEntity pHighlight(cyc),pX#(cyc),pGround#(cyc)+0.1,pZ#(cyc)
  If pTeam(cyc)=1 Then r=100 : g=100 : b=200
  If pTeam(cyc)=2 Then r=200 : g=50 : b=50
  EntityColor pHighlight(cyc),r,g,b
  r=r+50 : g=g+50 : b=b+50
  If ballPossess=cyc Then EntityColor pHighlight(cyc),r,g,b
  If KeyDown(87) Then HideEntity pHighlight(cyc)
 EndIf
 ;overhead tags
 If optTags>0
  HideEntity pTag(cyc)
  tag=0
  If optTags=>2 And target=1 Then tag=tagTarget ;target
  If pControl(cyc)>0 And FindOverride(cyc)=0 Then tag=tagControl(pTeam(cyc)) ;control
  If tag>0
   ShowEntity pTag(cyc)
   EntityTexture pTag(cyc),tag 
   ScaleSprite pTag(cyc),12,5
   EntityColor pTag(cyc),255,255,255
   If tag=tagTarget And pTeam(cyc)=1 Then EntityColor pTag(cyc),150,150,250 
   If tag=tagTarget And pTeam(cyc)=2 Then EntityColor pTag(cyc),250,100,100 
   If tag=tagControl(1) Or tag=tagControl(2) Then ScaleSprite pTag(cyc),10,4 
   If tag=tagTarget Then ScaleSprite pTag(cyc),16,4  
   PositionEntity pTag(cyc),pX#(cyc),pY#(cyc)+40,pZ#(cyc)
   If KeyDown(87) Then HideEntity pTag(cyc)
  EndIf
 EndIf
End Function

;FACIAL EXPRESSIONS
Function FacialExpressions(cyc)
 ;eye expressions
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

;RESET EXPRESSIONS
Function ResetExpressions(cyc) 
 pOldEyes(cyc)=pEyes(cyc)
 pEyes(cyc)=charEyes(pChar(cyc))
 pSpeaking(cyc)=0
End Function

;FIND DESIRED ANGLE
Function RequestAngle#(cyc)
 ;standard directions
 angle#=0
 If cLeft(cyc)=1 Then angle#=90
 If cRight(cyc)=1 Then angle#=270
 If cUp(cyc)=1 Then angle#=0
 If cDown(cyc)=1 Then angle#=180
 ;;diagonal angles
 If cLeft(cyc)=1 And cUp(cyc)=1 Then angle#=45
 If cLeft(cyc)=1 And cDown(cyc)=1 Then angle#=135
 If cRight(cyc)=1 And cUp(cyc)=1 Then angle#=315
 If cRight(cyc)=1 And cDown(cyc)=1 Then angle#=225
 Return angle#
End Function

;FIND DESIRED THROW-IN ANGLE
Function ThrowAngle#(cyc)
 ;top side
 angle#=pA#(cyc)
 If pZ#(cyc)>wGoalZ#
  If cLeft(cyc)=1 Then angle#=105
  If cDown(cyc)=1 Then angle#=180 
  If cRight(cyc)=1 Then angle#=255
  If cRight(cyc)=1 And cDown(cyc)=1 Then angle#=220
  If cLeft(cyc)=1 And cDown(cyc)=1 Then angle#=140 
 EndIf
 ;bottom side
 If pZ#(cyc)<wGoalZ#
  If cLeft(cyc)=1 Then angle#=75
  If cUp(cyc)=1 Then angle#=0  
  If cRight(cyc)=1 Then angle#=285
  If cLeft(cyc)=1 And cUp(cyc)=1 Then angle#=40
  If cRight(cyc)=1 And cUp(cyc)=1 Then angle#=320
 EndIf
 Return angle#
End Function

;READY TO THROW BALL?
Function ThrowViable(cyc)
 angled=0
 If ballZ#<wGoalZ# And SatisfiedAngle(pA#(cyc),0,80) Then angled=1
 If ballZ#>wGoalZ# And SatisfiedAngle(pA#(cyc),180,80) Then angled=1 
 Return angled
End Function

;ADJUST ANGLE
Function AdjustAngle(cyc)
 If pAnim(cyc)=<2
  ;look at ball
  If pAnim(cyc)=<1 And (ballPossess<>cyc Or ballSpot=cyc) And ballHeld<>cyc
   PointEntity p(cyc),ball
   pTA#(cyc)=CleanAngle#(EntityYaw(p(cyc)))
  EndIf
  ;keepers look forward
  If cyc=teamKeeper(pTeam(cyc)) And ballHeld=cyc And pControl(cyc)=0 And pAnim(cyc)=<1
   If teamSide(pTeam(cyc))=1 Then pTA#(cyc)=270
   If teamSide(pTeam(cyc))=2 Then pTA#(cyc)=90
  EndIf
  ;throw in 
  thrower=0
  If ballHeld=cyc And matchState=4 And SpotProximity(pX#(cyc),pZ#(cyc),10)
   PointEntity p(cyc),p(NearestPlayer(cyc))
   pTA#(cyc)=CleanAngle#(EntityYaw(p(cyc)))
   If pControl(cyc)>0 And DirPressed(cyc) Then pTA#(cyc)=ThrowAngle#(cyc)
   If pZ#(cyc)>wGoalZ# Then workA#=180 Else workA#=0
   While SatisfiedAngle(pTA#(cyc),workA#,75)=0
    pTA#(cyc)=pTA#(cyc)+ReachAngle#(pTA#(cyc),workA#,1)
   Wend
   thrower=1
  EndIf
  ;pursue target angle
  excused=0
  If excused=0 And pA#(cyc)<>pTA#(cyc)
   If pAnim(cyc)=0
    If thrower=0 And SatisfiedAngle(pA#(cyc),pTA#(cyc),10)=0 Then ChangeAnim(cyc,1)
    If thrower=1 And ThrowViable(cyc)=0 Then ChangeAnim(cyc,1)
   EndIf
   turner#=pSpeed#(cyc)*10
   If TurnAssist(cyc) Then turner#=pSpeed#(cyc)*5
   If thrower=1 And ThrowViable(cyc) Then turner#=pSpeed#(cyc)*5
   pA#(cyc)=pA#(cyc)+ReachAngle#(pA#(cyc),pTA#(cyc),turner#)
   If SatisfiedAngle(pA#(cyc),pTA#(cyc),turner#+2) Then pA#(cyc)=pTA#(cyc)
  EndIf
 EndIf
End Function

;REQUIRE TURN ASSISTANCE?
Function TurnAssist(cyc)
 ;check for edges
 edger=0
 If x#<wPitchX1#+10 Or x#>wPitchX2#-10 Or z#<wPitchZ1#+10 Or z#>wPitchZ2#-10 Then edger=1
 ;offer assistance
 value=0
 If edger=0 And ballPossess=cyc And ballHeld=0 And ballSpot=0 And pControl(cyc)=0 
  If SatisfiedAngle(pA#(cyc),pTA#(cyc),135)=0 Then value=1
 EndIf
 Return value
End Function

;ENFORCE BLOCKS
Function EnforceBlocks(cyc)
 ;enemy bumping
 For v=1 To no_plays
  If cyc<>v
   width=8 : height=35
   If pOldX#(cyc)<pX#(v)+width And pOldX#(cyc)>pX#(v)-width And pOldZ#(cyc)<pZ#(v)+width And pOldZ#(cyc)>pZ#(v)-width
    trapped=1
   Else
    If pX#(cyc)<pX#(v)+width And pX#(cyc)>pX#(v)-width And pZ#(cyc)<pZ#(v)+width And pZ#(cyc)>pZ#(v)-width And pY#(cyc)>pY#(v)-height And pY#(cyc)<pY#(v)+height
     If pOldX#(cyc)<pX#(v)+width And pOldX#(cyc)>pX#(v)-width Then pZ#(cyc)=pOldZ#(cyc)
     If pOldZ#(cyc)<pZ#(v)+width And pOldZ#(cyc)>pZ#(v)-width Then pX#(cyc)=pOldX#(cyc)
     PositionEntity pPivot(cyc),pX#(cyc),EntityY(pPivot(cyc)),pZ#(cyc)
    EndIf
   EndIf
  EndIf
 Next
 ;clock nowhere
 ranger#=pSpeed#(cyc)
 If pX#(cyc)>pOldX#(cyc)-ranger# And pX#(cyc)<pOldX#(cyc)+ranger# And pZ#(cyc)>pOldZ#(cyc)-ranger# And pZ#(cyc)<pOldZ#(cyc)+ranger#
  If pAnim(cyc)=2 Then pNowhere(cyc)=pNowhere(cyc)+2
 EndIf 
End Function

;MONITOR HEALTH & STATUS
Function MonitorStatus(cyc)
 ;regain health
 If pInjured(cyc)=0
  chance=(200-charStamina(pChar(cyc)))*(matchTime*3)
  randy=Rnd(0,chance)
  If randy=<1 Then pHealth(cyc)=pHealth(cyc)+1
  If randy=2 And pAnim(cyc)<>2 And cyc<>teamKeeper(pTeam(cyc)) Then pHealth(cyc)=pHealth(cyc)+1
 EndIf
 ;lose health
 If pAnim(cyc)=2
  chance=charStamina(pChar(cyc))*(matchTime*2)
  randy=Rnd(0,chance)
  If randy=<1 Then pHealth(cyc)=pHealth(cyc)-1
 EndIf
 ;health limits
 If pHealth(cyc)<0 Then pHealth(cyc)=0
 If pHealth(cyc)>pHealthLimit(cyc) Then pHealth(cyc)=pHealthLimit(cyc) 
 ;determine speed
 pSpeed#(cyc)=pDefSpeed#(cyc)-(pDefSpeed#(cyc)/4)
 boost#=(pDefSpeed#(cyc)/400)*pHealth(cyc)
 pSpeed#(cyc)=pSpeed#(cyc)+boost#
 If pInjured(cyc)>0 Then pSpeed#(cyc)=pDefSpeed#(cyc)/2
 If ballHeld=cyc And pInjured(cyc)=0 And WalkViable(cyc) Then pSpeed#(cyc)=pSpeed#(cyc)-(pSpeed#(cyc)/3)
End Function

;RESET OLD VALUES
Function ResetOldValues(char)
 charOldPower(char)=charPower(char)
 charOldAccuracy(char)=charAccuracy(char)
 charOldSkill(char)=charSkill(char)
 charOldSpeed(char)=charSpeed(char)
 charOldStamina(char)=charStamina(char)
End Function

;RESTORE OLD VALUES
Function RestoreOldValues(char)
 charPower(char)=charOldPower(char)
 charAccuracy(char)=charOldAccuracy(char)
 charSkill(char)=charOldSkill(char)
 charSpeed(char)=charOldSpeed(char)
 charStamina(char)=charOldStamina(char)
End Function