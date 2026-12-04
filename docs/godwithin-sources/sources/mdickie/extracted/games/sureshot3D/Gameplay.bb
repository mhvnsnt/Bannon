;-------------------------------------------------------------------------
;///////////////////////////// SURE SHOT 3D //////////////////////////////
;-------------------------------------------------------------------------
;~~~~~~~~~~~~~~~~~~~~~ Copyright © Mat Dickie 2004 ~~~~~~~~~~~~~~~~~~~~~~~
;~~~~~~~~~~ This program may not be re-released under any other ~~~~~~~~~~
;~~~~~~~ identity or sold commercially without express permission. ~~~~~~~
;~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

AppTitle "Sure Shot 3D"
Graphics3D 800,600,16,1
SetBuffer BackBuffer()
HWMultiTex 0
AutoMidHandle True
EnableDirectInput True
SeedRnd(MilliSecs())

;INCLUDES
Include "Values.bb"
Include "Data.bb"
Include "Menus.bb"
Include "World.bb"
Include "Anims.bb"
Include "Credits.bb"
Include "Story.bb"
;intro process
Intro()
LoadOptions()
LoadProgress()
LoadImages()
LoadTextures()

;------------ MAIN LOOP (Destiny Provider) -----------------
SeedRnd(MilliSecs())
screen=1
Repeat
 If screen=1 Then Titles()
 If screen=2 Then Battle()
 If screen=3 Then Training()
 If screen=4 Then Options()
 If screen=5 Then Adventure()
 If screen=6 Then Story()
 If screen=7 Then StoryMaker()
 If screen=8 Then Credits()
 If screen=9 Then Outro()
 If KeyDown(56) And KeyDown(45) Then End
Until screen=0
End 

;////////////////////////// 2. BATTLE GAMEPLAY /////////////////////////////////
Function Battle()
;adjust resolution?
If optRes<>2 Then ChangeRes(1)
Loader("LOADING","HOLD YOUR FIRE!")
;location
LoadLocation()
;atmosphere
LoadAtmos()
;process enemies & sequence
GetEnemies(optEnemies)
GetSequence(optSequence)
;characters
If no_plays<3 Then no_plays=3
LoadPlayers()
;extras
LoadExtras()
;process ambience
StopChannel chTheme
LoopSound sAmbience
chAmbience=PlaySound(sAmbience)
ChannelVolume chAmbience,0.5
If optStage=25 ;choppers!
 LoopSound sChopper
 chChopper=PlaySound(sChopper)
 ChannelVolume chChopper,0.5
EndIf
;frame rating
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
gamState=0 : optPause=0
go=0 : gotim=0 : keytim=10
While go=0

 Cls
 Repeat
  elapsed=MilliSecs()-time 
 Until elapsed
 ticks=elapsed/period
 tween#=Float(elapsed Mod period)/Float(period)
	 
 For k=1 To ticks
	time=time+period
	;If k=ticks Then CaptureWorld
	
	;COUNTERS
	keytim=keytim-1
	If keytim<1 Then keytim=0 
	camTim=camTim-1
	If camTim<1 Then camTim=0  
	
	;ppppppppppppppppppppppp PAUSE LOOP pppppppppppppppppppppppppppppppppppppp
    If (KeyDown(25) And keytim=0) Or (KeyDown(1) And optPause=1)
     keytim=15 : PlaySound sRicochet
     If optPause=1 Then optPause=0 Else optPause=1
    EndIf 
	If optPause=0
	
	;PORTAL
    gotim=gotim+1
	If gotim>20 And keytim=0
	 If KeyDown(1) And gamState=1 Then gamState=3 : PlaySound sExplode : keytim=10 
	 If (KeyDown(1) Or KeyDown(28)) And gamState=>2 And keytim=0 Then go=1
    EndIf

    ;FIDDLES
    If keytim=0
     ;game speed
     If KeyDown(59) Then period=1000/20 : PlaySound sRicochet : keytim=10
     If KeyDown(60) Then period=1000/FPS : PlaySound sRicochet : keytim=10
     If KeyDown(61) Then period=1000/40 : PlaySound sRicochet : keytim=10
     If KeyDown(62) Then period=1000/60 : PlaySound sRicochet : keytim=10
     ;health boost
     If KeyDown(29) And KeyDown(35) 
      PlaySound sMenuGo : keytim=10
      pHealth(1)=20 : pHealth(2)=20
     EndIf
     ;tiny enemies!
     If KeyDown(20) And KeyDown(23) And optStance=<1
      ProduceSound(sPain(3),30000,1) : keytim=10
      For v=3 To no_plays 
       scaler#=Rnd(0.2,0.4)
       ScaleEntity p(v),scaler#,scaler#,scaler#
      Next
     EndIf
     ;giant enemies!
     If KeyDown(34) And KeyDown(23)
      ProduceSound(sPain(3),10000,1) : keytim=10
      For v=3 To no_plays 
       scaler#=Rnd(0.4,0.6)
       ScaleEntity p(v),scaler#,scaler#,scaler#
      Next
     EndIf
    EndIf

    ;ENEMY SCHEDULE
    For count=3 To no_plays
     If gotim=enemyTim(count) And pOut(count)=0
      pOut(count)=1
      ShowEntity p(count)
      ShowEntity pShadow(count)
      If pType(count)=>9 And optTags=1 Then ShowEntity pTag(count)
     EndIf
    Next

    ;STORE OLD POSITIONS
	For cyc=1 To no_plays
	 pOldX#(cyc)=pX#(cyc) : pOldZ#(cyc)=pZ#(cyc) : pOldY#(cyc)=pY#(cyc)
	Next

    ;CHARACTER CONTROL CYCLE
    For cyc=1 To no_plays
     ;check for input
     GetInput(cyc)
     ;player animations
     If pType(cyc)=0
      If gotim=30 Then pAnim(cyc)=2 : pAnimTim(cyc)=0
      If gamState=2 And pAnim(cyc)<>3 And pAnim(cyc)<10 Then pAnim(cyc)=3 : pAnimTim(cyc)=0
      If gamState=3 And pAnim(cyc)<>4 And pAnim(cyc)<10 Then pAnim(cyc)=4 : pAnimTim(cyc)=0
      PlayerAnims(cyc)
     EndIf
     ;enemy animations
     If pType(cyc)>0 Then EnemyAnims(cyc)
     ;gun fire effect
     If pType(cyc)=<5
      If pAnim(cyc)=10 And pAnimTim(cyc)>5
       EntityFX FindChild(p(cyc),"Flame"),1
       EntityAlpha FindChild(p(cyc),"Flame"),Rnd(-0.1,1.0) 
      Else 
       EntityAlpha FindChild(p(cyc),"Flame"),0
      EndIf
     EndIf
     ;collision detection
     EnforceBlocks(cyc)
     ;check limits
     If pHealth(cyc)<0 Then pHealth(cyc)=0
     ;update display
     pA#(cyc)=CleanAngle(pA#(cyc))
     RotateEntity p(cyc),0,pA#(cyc),0
     PositionEntity p(cyc),pX#(cyc),pY#(cyc),pZ#(cyc)
     PositionEntity pShadow(cyc),pX#(cyc),pY#(cyc)+0.2,pZ#(cyc)
     ;health bars
     If pType(cyc)=0 And optHealth=1
      health#=Float(pHealth(cyc))/40
      If cyc=1 Then bar#=-0.5+health# Else bar#=health#
      PositionTexture tHealth(cyc),bar#,0
      If cyc=1 Then x#=pX#(cyc)+3 Else x#=pX#(cyc)-3
      If optStance=0 Then y#=pY#(cyc)+20
      If optStance=1 Then y#=pY#(cyc)+35
      If optStance=2 Then y#=pY#(cyc)+40
      PositionEntity pTag(cyc),x#,y#,pZ#(cyc)
     EndIf
     ;hostage tags
     If pType(cyc)=>9 And optTags=1
      tag=tMessage(1)
      If pAnim(cyc)=20 Then tag=tMessage(2)
      If pAnim(cyc)=21 Or pAnim(cyc)=22 Then tag=tMessage(3)
      If pAnim(cyc)=40 Or gamState=2 Then tag=tMessage(4)
      EntityTexture pTag(cyc),tag
      PositionEntity pTag(cyc),pX#(cyc),pY#(cyc)+40,pZ#(cyc)
      If pOut(cyc)=0 Or (game=1 And optStage=>21) Then HideEntity pTag(cyc)
     EndIf
     ;hiding fiddle!
     If KeyDown(87) Then HideEntity p(cyc) : HideEntity pShadow(cyc)
    Next

    ;BULLET LIFE CYCLES
    BulletCycle()

    ;EXPLOSION LIFE CYCLES
    ExplosionCycle()

    ;ROPE/LINE ISSUES
    RopeCycle()

    ;pppppppppppppppppppppp END OF PAUSE LOOP pppppppppppppppppppppppppppppppp
    EndIf

    ;GAME ANALYSIS
    ;check for victory
    If gamState=1
     If CountEnemies()=0 Then gamState=2 ;: camType=10
    EndIf
    ;restore theme
    If gamState=>2 And ChannelPlaying(chTheme)=0
     LoopSound sTheme
     chTheme=PlaySound(sTheme)
     ChannelPitch chTheme,44010
    EndIf
    If gamState=3 Then ChannelPitch chTheme,30000

    ;ATMOSPHERE
    ;fiddle fog
	If KeyDown(56) And KeyDown(33) And keytim=0
	 lightFogR=Rnd(0,255) : lightFogG=Rnd(0,255) : lightFogB=Rnd(0,255)
	 CameraFogColor cam,lightFogR,lightFogG,lightFogB : keytim=10
	EndIf 
	;lighting
	If optAtmos=5
	 randy=Rnd(0,50)
	 If randy=0 
	  lightTX#=Rnd(wStageX#-100,wStageX#+100)
	  lightTZ#=Rnd(wStageZ#-200,wStageZ#+200)
	 EndIf
	 If lightX#<lightTX# Then lightX#=lightX#+0.5
     If lightX#>lightTX# Then lightX#=lightX#-0.5
 	 If lightZ#<lightTZ# Then lightZ#=lightZ#+0.5
 	 If lightZ#>lightTZ# Then lightZ#=lightZ#-0.5
	Else
	 lightX#=wStageX# : lightZ#=wStageZ#
	EndIf
	PositionEntity lightPivot,lightX#,wGround#+30,lightZ#
	PointEntity light,lightPivot 
	;water flow
	If FindChild(world,"Water")>0 ;optStage=2 Or optStage=8
     wWaterFlow#=wWaterFlow#-0.001
     PositionTexture tWater,wWaterFlow#,0
 	EndIf
    ;animate choppers
    If optStage=25
     TurnEntity FindChild(world,"Wings"),0,-5,0
     TurnEntity FindChild(world,"Wings01"),0,-2,0
     TurnEntity FindChild(world,"Wings02"),0,-10,0 
    EndIf

    ;CAMERA
    If KeyDown(68) ;hide world!
     ClsColor 255,0,255
     CameraClsColor cam,255,0,255
     HideEntity world 
    EndIf
    Camera()
  	
 If optPause=0 Then UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 If optDisplay=2 And optRes>0 Then DrawImage gLogoB,rX#(400),rY#(60)
 If optControls=1 And optRes>0 And gotim>10 And gamState=0 
  DrawImage gControls,rX#(400),rY#(480)
 EndIf
 ;enemies remaining
 enemies=CountEnemies()
 If gamState=1 And optDisplay=>1 And enemies>0
  SetFont fontStencil(6)
  Outline(enemies,rX#(400),rY#(542),40,20,0,240,240,130)
  SetFont fontStencil(3)
  If enemies=1 Then Outline("ENEMY",rX#(400),rY#(564),30,10,0,130,130,65)
  If enemies>1 Then Outline("ENEMIES",rX#(400),rY#(564),30,10,0,130,130,65)
  Outline("REMAINING",rX#(400),rY#(580),30,10,0,130,130,65)
 EndIf
 ;camera dispay
 If camTim>0
  SetFont fontStencil(3)
  OutlineStraight("CAMERA",rX#(50),rY#(45),50,10,0,130,130,65)
  SetFont fontStencil(5)
  OutlineStraight(camName$(camType),rX#(50),rY#(61),40,20,0,240,240,130)
 EndIf
 ;results
 If gamState=2 
  DrawImage gAreaClear,rX#(400),rY#(305)
  If GetMedal(pHealth(1)+pHealth(2))=3 Then DrawImage gMedalC,rX#(400),rY#(450)
  If GetMedal(pHealth(1)+pHealth(2))=2 Then DrawImage gMedalB,rX#(400),rY#(450)
  If GetMedal(pHealth(1)+pHealth(2))=1 Then DrawImage gMedalA,rX#(400),rY#(450) 
 EndIf
 If gamState=3 Then DrawImage gAreaFail,rX#(400),rY#(305)
 If gamState=>2
  SetFont fontStencil(4)
  Outline("(Press ESC to leave)",rX#(400),rY#(560),40,20,0,240,240,130)
 EndIf
 ;paused
 If optPause=1
  SetFont fontStencil(6)
  Outline("PAUSED",rX#(400),rY#(300),30,10,0,130,130,65) 
  SetFont fontStencil(4)
  Outline("(Press 'P' to resume game)",rX#(400),rY#(325),40,20,0,240,240,130) 
 EndIf
 ;diagnostics
 ;SetFont font(1)
 ;Outline("camX:"+camX#,rX#(100),rY#(100),0,0,0,240,240,240)
 ;Outline("camY:"+camY#,rX#(100),rY#(115),0,0,0,240,240,240)
 ;Outline("camZ:"+camZ#,rX#(100),rY#(130),0,0,0,240,240,240) 

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then GetShot()

Wend
;restore music
Loader("LOADING","HOLD YOUR FIRE!")
If go=1 Then PlaySound sMenuGo Else PlaySound sMenuBack
StopChannel chAmbience
FreeSound sAmbience
If optStage=25 Then StopChannel chChopper
;remove entities
FreeEntity world
FreeEntity cam 
FreeEntity camPivot
FreeEntity light
FreeEntity lightPivot
FreeEntity dummy
For cyc=1 To no_plays
 FreeEntity p(cyc)
 FreeEntity pShadow(cyc)
 If pTag(cyc)>0 Then FreeEntity pTag(cyc)
Next
For cyc=1 To no_bullets
 FreeEntity bullet(cyc)
Next
For cyc=1 To no_explodes
 FreeEntity ex(cyc)
Next
If optRope>0 
 FreeEntity rope
 FreeEntity ropeBomb 
EndIf
If optLine>0 Then FreeEntity wLine
;restore resolution?
If optRes<>2 Then ChangeRes(0)
;increment progress
If game=1
 gamTime=gamTime+1
 If gamTime>6 Then gamTime=1
 If gamState=2 And (pHealth(1)+pHealth(2))>gamHiScore(gamStage)
  gamHiScore(gamStage)=pHealth(1)+pHealth(2)
 EndIf
 If gamState=2 And gamProgress=<gamStage Then gamProgress=gamStage+1
 If gamProgress>25 Then gamCompleted=1 : gamProgress=25
 If gamState=2 And gamCompleted=1 Then gamStage=gamStage+1
 If gamStage>25 Then gamStage=25
 SaveProgress()
EndIf
;proceed
If game=1 Then screen=5 Else screen=3
If game=1 And gamState=2 And optStage=25 Then screen=6
End Function

;PRODUCE VARIANT SOUND
Function ProduceSound(sound,pitch,vol#)
 ;vary pitch & volume
 range1=pitch-(pitch/8)
 range2=pitch+(pitch/12)
 If pitch=44000
  If range1<41000 Then range1=41000
  If range2>45500 Then range2=45500
 EndIf
 pitcher=Rnd(range1,range2)
 If vol#=0 Then vol#=Rnd(0.4,1.2)
 ;deliver sound
 If sound>0
  SoundPitch sound,pitcher
  SoundVolume sound,vol#
  PlaySound sound
  ;reset
  SoundPitch sound,pitch
  SoundVolume sound,1
 EndIf
End Function

;CALCULATE MEDAL STATUS
Function GetMedal(score)
 value=0
 If score=>15 And score=<22 Then value=3
 If score=>23 And score=<29 Then value=2
 If score=>30 Then value=1
 Return value
End Function