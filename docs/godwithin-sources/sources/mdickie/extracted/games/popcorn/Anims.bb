;//////////////////////////////////////////////////////////////////////////////
;---------------------------- POPCORN: ANIMATIONS -----------------------------
;//////////////////////////////////////////////////////////////////////////////

;CALCULATE CAST
Function GetCast()
 ;reset by default
 For cyc=1 To 8 
  pChar(cyc)=0
 Next
 ;insert selections
 no_plays=0
 For cyc=1 To 8 
  If charSelected(gamCrew(slot,cyc))>0
   no_plays=no_plays+1
   pChar(no_plays)=gamCrew(slot,cyc)
  EndIf
 Next
End Function

;-----------------------------------------------------------------
;/////////////////////// LOAD ACTORS /////////////////////////////
;-----------------------------------------------------------------
Function LoadActors() 
 GetCast()
 For cyc=1 To no_plays
  ;model & sequences
  p(cyc)=LoadAnimMesh("Models/Bodies/"+textModel$(charModel(pChar(cyc)))+".3ds")
  LoadSequences(cyc)
  ApplyCostume(cyc,pChar(cyc))
  ;location
  pX#(cyc)=Rnd(-50,50) : pZ#(cyc)=Rnd(-50,50)
  pY#(cyc)=75 : pA#(cyc)=Rnd(0,360)
  pOldX#(cyc)=pX#(cyc) : pOldY#(cyc)=pY#(cyc) : pOldZ#(cyc)=pZ#(cyc)
  PositionEntity p(cyc),pX#(cyc),pY#(cyc),pZ#(cyc)
  RotateEntity p(cyc),0,pA#(cyc),0
  scaler#=charHeight(pChar(cyc))*0.0025
  ScaleEntity p(cyc),0.35+scaler#,0.35+scaler#,0.35+scaler#
  Animate p(cyc),1,0.3,pSeq(cyc,1),0
  ;collision detection
  pPivot(cyc)=CreatePivot()
  EntityType pPivot(cyc),1,0
  EntityRadius pPivot(cyc),8,18
  PositionEntity pPivot(cyc),pX#(cyc),pY#(cyc),pZ#(cyc)
  ;values
  pAnim(cyc)=0 : pAnimTim(cyc)=0
  pEyes(cyc)=charEyes(pChar(cyc)) : pOldEyes(cyc)=-1
  pGravity#(cyc)=-2
  ;starting stance
  pStance(cyc)=1 : pOldStance(cyc)=-1
  randy=Rnd(-2,3)
  If randy=1 And charProp(pChar(cyc))=0 Then pStance(cyc)=12
  If randy=2 And charProp(pChar(cyc))=0 Then pStance(cyc)=13
  If randy=3 And charProp(pChar(cyc))=0 Then pStance(cyc)=15
  ;shadow
  pShadow(cyc)=LoadSprite("World/Sprites/Shadow.bmp",12)
  ScaleSprite pShadow(cyc),10,10
  RotateEntity pShadow(cyc),90,0,0
  SpriteViewMode pShadow(cyc),2
  EntityAlpha pShadow(cyc),0.1
  PositionEntity pShadow(cyc),pX#(cyc),pY#(cyc)+0.4,pZ#(cyc)
 Next
End Function

;-----------------------------------------------------------------
;//////////////// LOAD ANIMATION SEQUENCES ///////////////////////
;-----------------------------------------------------------------
Function LoadSequences(cyc)
 ;source file
 pSeq(cyc,200)=LoadAnimSeq(p(cyc),"Models/Sequences/Standard.3ds")
 ;sequences 
 If charProp(pChar(cyc))=3
  pSeq(cyc,1)=ExtractAnimSeq(p(cyc),450,480,pSeq(cyc,200)) ;machine gun stance
 Else
  pSeq(cyc,1)=ExtractAnimSeq(p(cyc),0,30,pSeq(cyc,200)) ;standing
 EndIf
 pSeq(cyc,2)=ExtractAnimSeq(p(cyc),380,440,pSeq(cyc,200)) ;walking
 pSeq(cyc,3)=ExtractAnimSeq(p(cyc),40,100,pSeq(cyc,200)) ;running
 pSeq(cyc,4)=ExtractAnimSeq(p(cyc),1640,1700,pSeq(cyc,200)) ;zombie walk
 pSeq(cyc,5)=ExtractAnimSeq(p(cyc),2390,2450,pSeq(cyc,200)) ;searching
 pSeq(cyc,6)=ExtractAnimSeq(p(cyc),1780,1810,pSeq(cyc,200)) ;exasperated
 pSeq(cyc,7)=ExtractAnimSeq(p(cyc),2240,2270,pSeq(cyc,200)) ;pointing
 pSeq(cyc,8)=ExtractAnimSeq(p(cyc),1710,1770,pSeq(cyc,200)) ;explaining
 pSeq(cyc,9)=ExtractAnimSeq(p(cyc),1980,2040,pSeq(cyc,200)) ;shocked
 pSeq(cyc,10)=ExtractAnimSeq(p(cyc),2050,2080,pSeq(cyc,200)) ;hands up
 pSeq(cyc,11)=ExtractAnimSeq(p(cyc),2090,2120,pSeq(cyc,200)) ;waving
 pSeq(cyc,12)=ExtractAnimSeq(p(cyc),1860,1890,pSeq(cyc,200)) ;hands on hips
 pSeq(cyc,13)=ExtractAnimSeq(p(cyc),1900,1930,pSeq(cyc,200)) ;clasped hands
 pSeq(cyc,14)=ExtractAnimSeq(p(cyc),1940,1970,pSeq(cyc,200)) ;hands behind back
 pSeq(cyc,15)=ExtractAnimSeq(p(cyc),1820,1850,pSeq(cyc,200)) ;arms folded
 pSeq(cyc,16)=ExtractAnimSeq(p(cyc),2280,2310,pSeq(cyc,200)) ;praying
 pSeq(cyc,17)=ExtractAnimSeq(p(cyc),2130,2160,pSeq(cyc,200)) ;salute
 pSeq(cyc,18)=ExtractAnimSeq(p(cyc),2320,2380,pSeq(cyc,200)) ;celebrating
 pSeq(cyc,19)=ExtractAnimSeq(p(cyc),830,890,pSeq(cyc,200)) ;dancing 
 pSeq(cyc,20)=ExtractAnimSeq(p(cyc),2170,2230,pSeq(cyc,200)) ;microphone speak
 pSeq(cyc,21)=ExtractAnimSeq(p(cyc),190,220,pSeq(cyc,200)) ;item hold
 pSeq(cyc,22)=ExtractAnimSeq(p(cyc),230,290,pSeq(cyc,200)) ;item strike
 pSeq(cyc,23)=ExtractAnimSeq(p(cyc),150,180,pSeq(cyc,200)) ;shooting
 pSeq(cyc,24)=ExtractAnimSeq(p(cyc),490,520,pSeq(cyc,200)) ;machine gun fire
 pSeq(cyc,25)=ExtractAnimSeq(p(cyc),530,560,pSeq(cyc,200)) ;fighting stance
 pSeq(cyc,26)=ExtractAnimSeq(p(cyc),570,700,pSeq(cyc,200)) ;punching 
 pSeq(cyc,27)=ExtractAnimSeq(p(cyc),710,740,pSeq(cyc,200)) ;martial arts stance
 pSeq(cyc,28)=ExtractAnimSeq(p(cyc),750,820,pSeq(cyc,200)) ;martial arts kick
 pSeq(cyc,29)=ExtractAnimSeq(p(cyc),1380,1440,pSeq(cyc,200)) ;hurt (face)
 pSeq(cyc,30)=ExtractAnimSeq(p(cyc),1450,1510,pSeq(cyc,200)) ;hurt (body)
 pSeq(cyc,31)=ExtractAnimSeq(p(cyc),1140,1170,pSeq(cyc,200)) ;shake hands
 pSeq(cyc,32)=ExtractAnimSeq(p(cyc),1180,1210,pSeq(cyc,200)) ;hugging
 pSeq(cyc,33)=ExtractAnimSeq(p(cyc),1220,1250,pSeq(cyc,200)) ;kissing
 pSeq(cyc,34)=ExtractAnimSeq(p(cyc),1260,1290,pSeq(cyc,200)) ;gyrating
 pSeq(cyc,35)=ExtractAnimSeq(p(cyc),1300,1330,pSeq(cyc,200)) ;sex administer
 pSeq(cyc,36)=ExtractAnimSeq(p(cyc),1340,1370,pSeq(cyc,200)) ;sex receive
 pSeq(cyc,37)=ExtractAnimSeq(p(cyc),900,930,pSeq(cyc,200)) ;crouching
 pSeq(cyc,38)=ExtractAnimSeq(p(cyc),1600,1630,pSeq(cyc,200)) ;sitting on floor
 pSeq(cyc,39)=ExtractAnimSeq(p(cyc),1560,1590,pSeq(cyc,200)) ;sitting on seat
 pSeq(cyc,40)=ExtractAnimSeq(p(cyc),1520,1550,pSeq(cyc,200)) ;lying on back
 pSeq(cyc,41)=ExtractAnimSeq(p(cyc),980,1010,pSeq(cyc,200)) ;lying on front
 pSeq(cyc,42)=ExtractAnimSeq(p(cyc),1020,1050,pSeq(cyc,200)) ;knocked out
 pSeq(cyc,43)=ExtractAnimSeq(p(cyc),1060,1090,pSeq(cyc,200)) ;flying
 pSeq(cyc,44)=ExtractAnimSeq(p(cyc),940,970,pSeq(cyc,200)) ;falling
End Function

;------------------------------------------------------------
;///////////////////// ACTOR CYCLE //////////////////////////
;------------------------------------------------------------
Function ActorCycle()
 For cyc=1 To no_plays
  ;honour collision detection
  pGround#(cyc)=EntityY(pShadow(cyc))
  pX#(cyc)=EntityX(pPivot(cyc))
  pY#(cyc)=EntityY(pPivot(cyc))-18
  pZ#(cyc)=EntityZ(pPivot(cyc))
  ;enforce blocks
  EnforceBlocks(cyc)
  ;check for input
  GetInput(cyc)
  ;trigger falling
  If pY#(cyc)>pGround#(cyc)+3 And pGround#(cyc)>-20 And pAnim(cyc)<>3 And pStance(cyc)<>optFlight And gamLeaver=0 
   ChangeAnim(cyc,3)
  EndIf
  ;manage animations
  Animations(cyc)
  ;footsteps
  If pStance(cyc)<>optFlight
   If (pAnim(cyc)=1 And pStepTim(cyc)>18) Or (pAnim(cyc)=2 And pStepTim(cyc)>12)
    ProduceSound(sStep,8000,Rnd(0.2,0.4))
    pStepTim(cyc)=0
   EndIf
  EndIf
  ;gravity
  If pY#(cyc)=pOldY#(cyc) And pGravity#(cyc)<-1.0 Then pGravity#(cyc)=-1.0
  If pGravity#(cyc)>-8.0 Then pGravity#(cyc)=pGravity#(cyc)-0.25
  If gamCollisions=0 Or gamLeaver>0 Then pGravity#(cyc)=0
  If pStance(cyc)<>optFlight Then MoveEntity pPivot(cyc),0,pGravity#(cyc),0 
  If cJump(cyc)=1 Then MoveEntity pPivot(cyc),0,2,0 : pGravity#(cyc)=0 ;elevate
  If cRun(cyc)=1 And pStance(cyc)=optFlight Then MoveEntity pPivot(cyc),0,-2,0 ;fly down
  ;transfer to display
  pA#(cyc)=CleanAngle(pA#(cyc))
  RotateEntity p(cyc),0,pA#(cyc),0
  RotateEntity pPivot(cyc),0,pA#(cyc),0
  PositionEntity p(cyc),pX#(cyc),pY#(cyc),pZ#(cyc)
  ;shadow
  ResetEntity pShadow(cyc)
  PositionEntity pShadow(cyc),pX#(cyc),pY#(cyc)+30,pZ#(cyc)
  EntityType pShadow(cyc),2,0
  EntityRadius pShadow(cyc),3,0.75
  MoveEntity pShadow(cyc),0,0,500
  ;expressions
  pSpeaking(cyc)=0
  If cyc=camTarget Or camTarget=0 Then pSpeaking(cyc)=1
  If gamLeaver=0 Then FacialExpressions(cyc)
  ;buzz lightsabre
  If gamLeaver=0 And charProp(pChar(cyc))=6 Then EntityAlpha FindChild(p(cyc),"Laser"),Rnd(0.5,0.9)
 Next
 ;preserve old positions
 For cyc=1 To no_plays
  pOldX#(cyc)=pX#(cyc)
  pOldY#(cyc)=pY#(cyc)
  pOldZ#(cyc)=pZ#(cyc)
 Next
End Function

;----------------------------------------------------------------
;///////////////////// GET INPUT ////////////////////////////////
;----------------------------------------------------------------
Function GetInput(cyc)
 ;reset commands
 cUp(cyc)=0 : cDown(cyc)=0 : cLeft(cyc)=0 : cRight(cyc)=0
 cRun(cyc)=0 : cJump(cyc)=0
 ;get manual input
 If cyc=page-2 And gamLeaver=0
  If KeyDown(200) Then cUp(cyc)=1
  If KeyDown(208) Then cDown(cyc)=1
  If KeyDown(203) Then cLeft(cyc)=1
  If KeyDown(205) Then cRight(cyc)=1
  If KeyDown(44) Then cRun(cyc)=1
  If KeyDown(30) Then cJump(cyc)=1 
 EndIf
 ;translate input
 If pStance(cyc)<>pOldStance(cyc) Then ChangeAnim(cyc,0) ;stance
 If pAnim(cyc)=0 And DirPressed(cyc)=1 
  If cRun(cyc)=0 Then ChangeAnim(cyc,1) ;walk
  If cRun(cyc)=1 Then ChangeAnim(cyc,2) ;run
 EndIf
End Function

;----------------------------------------------------------------
;////////////////// MANAGE ANIMATIONS ///////////////////////////
;----------------------------------------------------------------
Function Animations(cyc)
 ;stance
 If pAnim(cyc)=0
  speeder#=Rnd(0.1,0.3)
  If pStance(cyc)=2 Then speeder#=1.5 ;walking offset
  If pStance(cyc)=3 Then speeder#=2.0 ;running offset
  If pStance(cyc)=4 Then speeder#=1.0 ;zombie walk offset
  If pStance(cyc)=5 Then speeder#=0.5 ;searching offset
  If pStance(cyc)=7 Then speeder#=0.7 ;pointing offset
  If pStance(cyc)=8 Then speeder#=0.5 ;explaining offset
  If pStance(cyc)=18 Then speeder#=0.7 ;celebrating offset
  If pStance(cyc)=19 Then speeder#=1.2 ;dancing offset
  If pStance(cyc)=22 Then speeder#=1.5 ;swinging offset
  If pStance(cyc)=23 Then speeder#=1.0 ;shooting offset
  If pStance(cyc)=24 Then speeder#=1.0 ;machine gun offset
  If pStance(cyc)=25 Then speeder#=0.7 ;fighting stance offset
  If pStance(cyc)=26 Then speeder#=1.5 ;punching offset
  If pStance(cyc)=27 Then speeder#=0.7 ;martial arts stance offset
  If pStance(cyc)=28 Then speeder#=1.5 ;martial arts kick offset
  If pStance(cyc)=29 Or pStance(cyc)=30 Then speeder#=1.0 ;hurt offset
  If pStance(cyc)=31 Or pStance(cyc)=33 Then speeder#=0.5 ;handshake/kissing offset
  If pStance(cyc)=>34 And pStance(cyc)=<36 Then speeder#=1.0 ;sex offset
  If pStance(cyc)=44 Then speeder#=1.0 ;falling offset
  If pAnimTim(cyc)=0 Then Animate p(cyc),1,speeder#,pSeq(cyc,pStance(cyc)),10
 EndIf
 ;walking
 If pAnim(cyc)=1
  If pAnimTim(cyc)=0
   If pStance(cyc)<>optFlight Then Animate p(cyc),1,2.0,pSeq(cyc,2),5
   If pStance(cyc)=optFlight Then Animate p(cyc),1,1.0,pSeq(cyc,optFlight),5
  EndIf
  ApplyMovement(cyc,1.5)
  If pAnimTim(cyc)>5 And (DirPressed(cyc)=0 Or cRun(cyc)=1) Then ChangeAnim(cyc,0)
  pStepTim(cyc)=pStepTim(cyc)+1
 EndIf
 ;running
 If pAnim(cyc)=2
  If pAnimTim(cyc)=0
   If pStance(cyc)<>optFlight Then Animate p(cyc),1,2.5,pSeq(cyc,3),5
   If pStance(cyc)=optFlight Then Animate p(cyc),1,1.0,pSeq(cyc,optFlight),5
  EndIf
  ApplyMovement(cyc,2.5)
  If pAnimTim(cyc)>5 And (DirPressed(cyc)=0 Or cRun(cyc)=0) Then ChangeAnim(cyc,0)
  pStepTim(cyc)=pStepTim(cyc)+1
 EndIf
 ;fall
 If pAnim(cyc)=3
  If pAnimTim(cyc)=0
   Animate p(cyc),1,1,pSeq(cyc,44),10
   If pOldAnim(cyc)=<2 And pGravity#(cyc)<-1 Then pGravity#(cyc)=-1
  EndIf
  MoveEntity pPivot(cyc),0,0,0.25
  ApplyMovement(cyc,1.25)
  If pY#(cyc)<pGround#(cyc)+2 Then ChangeAnim(cyc,4)
 EndIf
 ;land
 If pAnim(cyc)=4
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1,pSeq(cyc,1),5
  If pAnimTim(cyc)=0 And gotim>0 Then ProduceSound(sLand,22050,0.4)
  If pAnimTim(cyc)=2 Then pGravity#(cyc)=1.0
  If pAnimTim(cyc)=>3 Then ChangeAnim(cyc,0)
 EndIf
 ;increment
 pAnimTim(cyc)=pAnimTim(cyc)+1
End Function

;--------------------------------------------------------------
;////////////////// RELATED FUNCTIONS /////////////////////////
;--------------------------------------------------------------

;CHANGE ANIMATION
Function ChangeAnim(cyc,newAnim)
 pOldStance(cyc)=pStance(cyc)
 pOldAnim(cyc)=pAnim(cyc)
 pAnim(cyc)=newAnim
 If pOldAnim(cyc)>newAnim Then pAnimTim(cyc)=-1 Else pAnimTim(cyc)=0
End Function

;DIRECTIONS PRESSED?
Function DirPressed(cyc)
 value=0
 If cUp(cyc)=1 Or cDown(cyc)=1 Or cLeft(cyc)=1 Or cRight(cyc)=1 Then value=1
 Return value
End Function

;APPLY MOVEMENT
Function ApplyMovement(cyc,speed#)
 ;turn
 If cLeft(cyc)=1 Then pA#(cyc)=pA#(cyc)+(speed#*3)
 If cRight(cyc)=1 Then pA#(cyc)=pA#(cyc)-(speed#*3)
 ;advance
 If cUp(cyc)=1 Then MoveEntity pPivot(cyc),0,0,speed#
 If cDown(cyc)=1 Then MoveEntity pPivot(cyc),0,0,-(speed#/2)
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
 ;ground check
 If pY#(cyc)<-20 And cJump(cyc)=0
  pY#(cyc)=-20
  PositionEntity pPivot(cyc),EntityX(pPivot(cyc)),pY#(cyc),EntityZ(pPivot(cyc)) 
 EndIf
End Function

;ENABLE COLLISIONS
Function EnableCollisions()
 Collisions 1,10,2,3 ;player >>> scenery
 Collisions 2,10,2,3 ;shadows >>> scenery
 Collisions 3,10,2,3 ;camera >>> scenery
 Collisions 3,11,2,3 ;camera >>> superfluous scenery
 gamCollisions=1
End Function