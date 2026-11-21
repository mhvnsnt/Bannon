;//////////////////////////////////////////////////////////////////////////////
;------------------------------ SURE SHOT: MENUS ------------------------------
;//////////////////////////////////////////////////////////////////////////////

;////////////////////// 1. TITLES /////////////////////////////
Function Titles()
;restore theme pitch
ChannelPitch chTheme,44010
;frame rating
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
game=0 : foc=2 : oldfoc=foc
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
	If k=ticks Then CaptureWorld
	
	;timers
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PORTAL
    gotim=gotim+1
	If gotim>20
	 If KeyDown(1) And gotim>35 Then go=-1
	 If KeyDown(28) Then go=1
	EndIf
	
	;CONFIGURATION
	If keytim=0
	 If KeyDown(200) Then foc=foc-1 : keytim=6 : PlaySound sMenuSelect
	 If KeyDown(208) Then foc=foc+1 : keytim=6 : PlaySound sMenuSelect
	EndIf
	;limits
	If foc>6 Then foc=1
	If foc<1 Then foc=6 
	
 UpdateWorld
 Next
 RenderWorld tween#

 ;DISPLAY
 TileImage gTile
 DrawImage gLogoA,rX#(400),rY#(160)
 DrawImage gMDickie,rX#(120),rY#(535)
 DrawImage gMDickie,rX#(680),rY#(535)
 ;TEXT
 y=320
 DrawMenu(1,rY#(y),"STORY")
 DrawMenu(2,rY#(y+40),"BATTLEFIELD")
 DrawMenu(3,rY#(y+80),"TRAINING")
 DrawMenu(4,rY#(y+120),"OPTIONS")
 DrawMenu(5,rY#(y+160),"CREDITS")
 DrawMenu(6,rY#(550),"<<< QUIT <<<")
 ;version
 SetFont font(1)
 Outline("Version 1.2",600,235,65,90,50,100,120,60)

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then GetShot()

Wend
;proceed
If go=1 Then PlaySound sMenuGo Else PlaySound sMenuBack
If go=1 
 If foc=1 Then screen=6 ;story
 If foc=2 Then screen=5 ;battlefield
 If foc=3 Then no_plays=20 : screen=3 ;training
 If foc=4 Then screen=4 ;options
 If foc=5 Then screen=8 ;credits
 If foc=6 Then screen=9 ;quit
EndIf
If go=-1 Then screen=9
End Function

;////////////////////// 3. TRAINING SETUP /////////////////////////////
Function Training()
;frame rating
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
If gamCompleted=1 Then no_stages=28 Else no_stages=gamProgress
game=0 : foc=1 : oldfoc=foc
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
	If k=ticks Then CaptureWorld
	
	;timers
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PORTAL
    gotim=gotim+1
	If gotim>20
	 If KeyDown(1) And gotim>20 Then go=-1
	 If KeyDown(28)
	  If foc=<7 Then foc=8 : PlaySound sMenuSelect : keytim=10 
	  If foc=8 And keytim=0 Then go=1
	  If foc=9 And keytim=0 Then go=-1
	 EndIf
	EndIf
	
	;CONFIGURATION
	If keytim=0
	 ;selection
	 If KeyDown(200) Then foc=foc-1 : keytim=6 : PlaySound sMenuSelect
	 If KeyDown(208) Then foc=foc+1 : keytim=6 : PlaySound sMenuSelect
	 ;adjustements
	 If KeyDown(203)
	  If foc=1 Then optStage=optStage-1 : keytim=5 : PlaySound sMenuBrowse
	  If foc=2 Then optAtmos=optAtmos-1 : keytim=6 : PlaySound sMenuBrowse
	  If foc=3 Then optStance=optStance-1 : keytim=6 : PlaySound sMenuBrowse
	  If foc=4 Then optRope=optRope-1 : keytim=6 : PlaySound sMenuBrowse
	  If foc=5 Then no_plays=no_plays-1 : keytim=5 : PlaySound sMenuBrowse
	  If foc=6 Then optEnemies=optEnemies-1 : keytim=5 : PlaySound sMenuBrowse
	  If foc=7 Then optSequence=optSequence-1 : keytim=5 : PlaySound sMenuBrowse
	 EndIf 
	 If KeyDown(205)
	  If foc=1 Then optStage=optStage+1 : keytim=5 : PlaySound sMenuBrowse
	  If foc=2 Then optAtmos=optAtmos+1 : keytim=6 : PlaySound sMenuBrowse
	  If foc=3 Then optStance=optStance+1 : keytim=6 : PlaySound sMenuBrowse
	  If foc=4 Then optRope=optRope+1 : keytim=6 : PlaySound sMenuBrowse
	  If foc=5 Then no_plays=no_plays+1 : keytim=5 : PlaySound sMenuBrowse
	  If foc=6 Then optEnemies=optEnemies+1 : keytim=5 : PlaySound sMenuBrowse
	  If foc=7 Then optSequence=optSequence+1 : keytim=5 : PlaySound sMenuBrowse
	 EndIf
	EndIf
	;limits
	If foc>9 Then foc=1
	If foc<1 Then foc=9
	If optStage<0 Then optStage=no_stages
	If optStage>no_stages Then optStage=0
	If optAtmos<0 Then optAtmos=12
	If optAtmos>12 Then optAtmos=0  
	If optStance<0 Then optStance=0
	If optStance>2 Then optStance=2 
	If optRope<0 Then optRope=0
	If optRope>2 Then optRope=2 
	If no_plays<3 Then no_plays=3
	If no_plays>20 Then no_plays=20
	If optEnemies<0 Then optEnemies=no_enemies+gamProgress
	If optEnemies>no_enemies+gamProgress Then optEnemies=0 
	If optSequence<0 Then optSequence=no_seqs
	If optSequence>no_seqs Then optSequence=0    
	;process enemies & sequence
	GetEnemies(optEnemies)
	GetSequence(optSequence)
	
 UpdateWorld
 Next
 RenderWorld tween#

 ;DISPLAY
 TileImage gTile
 DrawImage gStage(optStage),rX#(400),rY#(145) 
 DrawImage gBorder,rX#(400),rY#(145)
 DrawImage gLogoB,rX#(400),rY#(65)
 ;TEXT
 y=200
 DrawOption(1,rY#(y),"STAGE",textStage$(optStage))
 DrawOption(2,rY#(y+40),"ATMOSPHERE",textAtmos$(optAtmos))
 DrawOption(3,rY#(y+90),"STANCE",textStance$(optStance))
 DrawOption(4,rY#(y+130),"LIFELINE",textRope$(optRope))
 DrawOption(5,rY#(y+180),"NO. ENEMIES",no_plays-2)
 DrawOption(6,rY#(y+220),"ENEMY SELECTION",textEnemies$)
 DrawOption(7,rY#(y+260),"ENEMY SEQUENCE",textSequence$)
 DrawMenu(8,rY#(510),">>> PROCEED >>>")
 DrawMenu(9,rY#(550),"<<< EXIT <<<")
 ;warnings
 SetFont font(1)
 If foc=1 And gamCompleted=0 Then Outline("(Complete the game to unlock new stages!)",400,y+15,0,0,0,200,50,50)

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then GetShot()

Wend
;proceed
If go=1 Then PlaySound sMenuGo Else PlaySound sMenuBack
If go=1 Then screen=2 Else screen=1
If go=1 And optStage=0 Then optStage=Rnd(1,no_stages)
End Function

;////////////////////// 4. OPTIONS /////////////////////////////
Function Options()
;frame rating
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
foc=1 : oldfoc=foc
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
	If k=ticks Then CaptureWorld
	
	;timers
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PORTAL
    gotim=gotim+1
	If gotim>20 
	 If KeyDown(1) And gotim>20 Then go=-1
	 If KeyDown(28)
	  If foc=<8 Then foc=9 : PlaySound sMenuSelect : keytim=10 
	  If foc=9 And keytim=0 Then go=1
	 EndIf
	EndIf
	
	;CONFIGURATION
	If keytim=0
	 ;selection
	 If KeyDown(200) Then foc=foc-1 : keytim=6 : PlaySound sMenuSelect
	 If KeyDown(208) Then foc=foc+1 : keytim=6 : PlaySound sMenuSelect
	 ;adjustements
	 If KeyDown(203)
	  If foc=1 Then optRes=optRes-1 : keytim=6 : PlaySound sMenuBrowse
	  If foc=2 Then optDisplay=optDisplay-1 : keytim=6 : PlaySound sMenuBrowse
	  If foc=3 Then optControls=optControls-1 : keytim=6 : PlaySound sMenuBrowse
	  If foc=4 Then optLine=optLine-1 : keytim=6 : PlaySound sMenuBrowse
	  If foc=5 Then optHealth=optHealth-1 : keytim=6 : PlaySound sMenuBrowse
	  If foc=6 Then optTags=optTags-1 : keytim=6 : PlaySound sMenuBrowse
	  If foc=7 Then optBury=optBury-1 : keytim=6 : PlaySound sMenuBrowse
	  If foc=8 Then optBullets=optBullets-1 : keytim=6 : PlaySound sMenuBrowse
	 EndIf 
	 If KeyDown(205)
	  If foc=1 Then optRes=optRes+1 : keytim=6 : PlaySound sMenuBrowse
	  If foc=2 Then optDisplay=optDisplay+1 : keytim=6 : PlaySound sMenuBrowse
	  If foc=3 Then optControls=optControls+1 : keytim=6 : PlaySound sMenuBrowse
	  If foc=4 Then optLine=optLine+1 : keytim=6 : PlaySound sMenuBrowse
	  If foc=5 Then optHealth=optHealth+1 : keytim=6 : PlaySound sMenuBrowse
	  If foc=6 Then optTags=optTags+1 : keytim=6 : PlaySound sMenuBrowse
	  If foc=7 Then optBury=optBury+1 : keytim=6 : PlaySound sMenuBrowse
	  If foc=8 Then optBullets=optBullets+1 : keytim=6 : PlaySound sMenuBrowse
	 EndIf
	EndIf
	;limits
	If foc>9 Then foc=1
	If foc<1 Then foc=9
	If optRes<0 Then optRes=0
	If optRes>3 Then optRes=3 
	If optDisplay<0 Then optDisplay=0
	If optDisplay>2 Then optDisplay=2  
	If optControls<0 Then optControls=1
	If optControls>1 Then optControls=0   
	If optLine<0 Then optLine=0
	If optLine>2 Then optLine=2 
	If optHealth<0 Then optHealth=1
	If optHealth>1 Then optHealth=0  
	If optTags<0 Then optTags=1
	If optTags>1 Then optTags=0 
	If optBury<0 Then optBury=1
	If optBury>1 Then optBury=0 
	If optBullets<0 Then optBullets=3
	If optBullets>3 Then optBullets=0  
	If gamCompleted=0 Then optBullets=0 
	
 UpdateWorld
 Next
 RenderWorld tween#

 ;DISPLAY
 TileImage gTile
 DrawImage gLogoB,rX#(400),rY#(65)
 ;TEXT
 y=150
 DrawOption(1,rY#(y),"RESOLUTION",textRes$(optRes))
 DrawOption(2,rY#(y+40),"GAME DISPLAY",textDisplay$(optDisplay))
 DrawOption(3,rY#(y+80),"CONTROL HELP",textOnOff$(optControls))
 DrawOption(4,rY#(y+130),"LEARNING LINE",textLine$(optLine))
 DrawOption(5,rY#(y+170),"HEALTH METERS",textOnOff$(optHealth))
 DrawOption(6,rY#(y+210),"HOSTAGE HELP",textOnOff$(optTags))
 DrawOption(7,rY#(y+250),"ENEMY REMOVAL",textBury$(optBury))
 DrawOption(8,rY#(y+300),"BULLET TYPE",textBullets$(optBullets))
 DrawMenu(9,rY#(550),"<<< SAVE & EXIT <<<")
 ;warnings
 SetFont font(1)
 If foc=1 And optRes<>2 Then Outline("(Unusual resolutions require extra loading)",400,y+15,0,0,0,200,50,50)
 If foc=8 And gamCompleted=0 Then Outline("(Complete the game to unlock new bullet types!)",400,y+315,0,0,0,200,50,50)

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then GetShot()

Wend
;proceed
If go=1 Then PlaySound sMenuGo Else PlaySound sMenuBack
If go=1 Then SaveOptions()
screen=1
End Function

;////////////////////// 5. ADVENTURE /////////////////////////////
Function Adventure()
Loader("Loading","Hold Your Fire!")
;camera
cam=CreateCamera()
CameraViewport cam,0,0,GraphicsWidth(),GraphicsHeight()
PositionEntity cam,0,22,-36
RotateEntity cam,4,0,0
CameraClsMode cam,0,1
;light
light=CreateLight(1)
PositionEntity light,0,10,-30
AmbientLight 200,200,200
;talking heads
For cyc=1 To 2
 p(cyc)=LoadAnimMesh("Characters/Player"+cyc+"/Player.3ds")
 pSeq(cyc,100)=LoadAnimSeq(p(cyc),"Characters/Sequences/Gunners.3ds")
 If cyc=1 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),0,30,pSeq(cyc,100))
 If cyc=2 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),1370,1400,pSeq(cyc,100))
 ScaleEntity p(cyc),0.3,0.3,0.3 
 If cyc=1 Then PositionEntity p(cyc),-25,0,0 : RotateEntity p(cyc),0,-120,0
 If cyc=2 Then PositionEntity p(cyc),25,0,0 : RotateEntity p(cyc),0,120,0
 Animate p(cyc),1,Rnd(0.1,0.2),pSeq(cyc,1),0
 HideEntity FindChild(p(cyc),"Flame")
 pMouth(cyc)=0
Next
;frame rating
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
If gamCompleted=0 Then gamStage=gamProgress
game=1 : foc=1 : oldfoc=foc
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
	If k=ticks Then CaptureWorld
	
	;timers
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PORTAL
    gotim=gotim+1
	If gotim>20
	 If KeyDown(1) And gotim>20 Then go=-1
	 If KeyDown(28) And foc=1 Then go=1
	 If KeyDown(28) And foc=2 Then go=-1
	EndIf
	
	;CONFIGURATION
	If keytim=0
	 ;option
	 If KeyDown(200) Then foc=foc-1 : keytim=6 : PlaySound sMenuSelect
	 If KeyDown(208) Then foc=foc+1 : keytim=6 : PlaySound sMenuSelect
	 ;stage
	 If gamCompleted=1
	  If KeyDown(203) Then gamStage=gamStage-1 : foc=1 : keytim=5 : PlaySound sMenuSelect
	  If KeyDown(205) Then gamStage=gamStage+1 : foc=1 : keytim=5 : PlaySound sMenuSelect 
	 EndIf
	 ;fiddle atmos!
	 If KeyDown(12) Then gamTime=gamTime-1 : keytim=6 : PlaySound sShuffle
	 If KeyDown(13) Then gamTime=gamTime+1 : keytim=6 : PlaySound sShuffle 
	 ;reset progress
	 If KeyDown(29) And KeyDown(19) 
	  PlaySound sRicochet : keytim=10
	  gamCompleted=0 : gamProgress=1 : gamTime=4
	  For count=1 To 25
	   gamHiScore(count)=0
	  Next
	 EndIf
	 ;completion cheat!
	 If KeyDown(46) And KeyDown(50) 
	  PlaySound sCheer : keytim=10
	  gamCompleted=1 : gamProgress=25
	  For count=1 To 25
	   If gamHiScore(count)=0 Then gamHiScore(count)=1
	  Next
	 EndIf 
	EndIf
	;limits
	If foc>2 Then foc=1
	If foc<1 Then foc=2
	If gamStage<1 Then gamStage=1
	If gamStage>gamProgress Then gamStage=gamProgress
	If gamTime<1 Then gamTime=6
	If gamTime>6 Then gamTime=1
	;get stage info
	GetEnemies(no_enemies+gamStage)
	
	;FACIAL EXPRESSIONS
	For cyc=1 To 2
	 randy=Rnd(0,3)
     If randy=0 Then pMouth(cyc)=Rnd(-3,5)
     If pMouth(cyc)<0 Then pMouth(cyc)=0
     EntityTexture FindChild(p(cyc),"Head"),tMouth(pMouth(cyc)),0,2
	Next
	
 UpdateWorld
 Next
 TileImage gTile
 RenderWorld tween#

 ;STAGE PREVIEW
 DrawImage gStage(gamStage),rX#(400),rY#(170) 
 DrawImage gBorder,rX#(400),rY#(170)
 DrawImage gLogoB,rX#(400),rY#(65)
 ;medals
 If GetMedal(gamHiScore(gamStage))=1 Then DrawImage gMedalA,290,185 : DrawImage gMedalA,510,185
 If GetMedal(gamHiScore(gamStage))=2 Then DrawImage gMedalB,290,185 : DrawImage gMedalB,510,185
 If GetMedal(gamHiScore(gamStage))=3 Then DrawImage gMedalC,290,185 : DrawImage gMedalC,510,185
 ;description
 SetFont fontStencil(6)
 Outline(textStage$(gamStage),rX#(400),rY#(220),30,10,0,90,110,55)
 ;clock
 DrawImage gClock,rX#(700),rY#(65)
 DrawImage gAtmos(gamTime),rX#(700),rY#(65)
 ;AREA LAYOUT
 x1=120 : y1=415
 SetFont fontStencil(4)
 For cyc=1 To 5
  ;display area blocks
  If GetArea()=cyc
   DrawImage gArea(cyc),rX#(x1),rY#(y1)
   DrawImage gHighlighter,rX#(x1),rY#(y1)
   Outline(textArea$(cyc),rX#(x1),rY#(y1-35),50,10,0,190,160,30)
  Else
   DrawImage gArea(cyc+5),rX#(x1),rY#(y1)
   DrawImage gAreaBorder,rX#(x1),rY#(y1)
   Outline(textArea$(cyc),rX#(x1),rY#(y1-35),0,0,0,50,55,45)
  EndIf
  ;display sub-blocks
  x2=x1-46 : y2=y1+45
  For count=1 To 5
   stager=count+((cyc-1)*5)
   If gamHiScore(stager)=0 Then DrawImage gResult(0),rX#(x2),rY#(y2)
   If gamHiScore(stager)>0 Then DrawImage gResult(1),rX#(x2),rY#(y2) 
   medal=GetMedal(gamHiScore(stager))
   If medal>0 Then DrawImage gResult(medal+1),rX#(x2),rY#(y2)
   If stager=gamStage Then DrawImage gResult(5),rX#(x2),rY#(y2)
   x2=x2+23
  Next
  x1=x1+140
 Next 
 ;OPTIONS
 DrawMenu(1,rY#(510),">>> PROCEED >>>")
 DrawMenu(2,rY#(550),"<<< EXIT <<<")
 ;SCRIPTS
 SetFont font(2)
 ;1-5. Woodlands
 If gamStage=1
  OutlineStraight("This is our first time using the Sure Shot tactic!",rX#(175),rY#(252),40,20,0,240,240,130)
  OutlineStraight("Be careful until we get used to it...",rX#(185),rY#(275),40,20,0,240,240,130)
 EndIf
 If gamStage=2
  OutlineStraight("That's about as easy as it's gonna get! Now that we've",rX#(175),rY#(252),40,20,0,240,240,130)
  OutlineStraight("revealed ourselves, things could get nasty...",rX#(185),rY#(275),40,20,0,240,240,130)
 EndIf
 If gamStage=3
  OutlineStraight("Did you see that Armoured Trooper? They're pulling out",rX#(175),rY#(252),40,20,0,240,240,130)
  OutlineStraight("the big guns now! Better keep a low profile...",rX#(185),rY#(275),40,20,0,240,240,130)
 EndIf
 If gamStage=4
  OutlineStraight("It looks like we're not the only ones making a home",rX#(175),rY#(252),40,20,0,240,240,130)
  OutlineStraight("in the Woods! Let's gatecrash this party...",rX#(185),rY#(275),40,20,0,240,240,130)
 EndIf
 If gamStage=5
  OutlineStraight("That Officer must have been organizing a new camp!",rX#(175),rY#(252),40,20,0,240,240,130)
  OutlineStraight("Let's take control of this gate and put an end to it...",rX#(185),rY#(275),40,20,0,240,240,130)
 EndIf
 ;6-10. Plains
 If gamStage=6
  OutlineStraight("Those Knifemen are tougher than they look! They must",rX#(175),rY#(252),40,20,0,240,240,130)
  OutlineStraight("have been honing their skills out in the Plains...",rX#(185),rY#(275),40,20,0,240,240,130)
 EndIf
 If gamStage=7
  OutlineStraight("This might not be the scenic route, but i think we'll",rX#(175),rY#(252),40,20,0,240,240,130)
  OutlineStraight("make good progress out here. Let's keep going...",rX#(185),rY#(275),40,20,0,240,240,130)
 EndIf
 If gamStage=8
  OutlineStraight("These conditions are making me tired! We should keep a",rX#(175),rY#(252),40,20,0,240,240,130)
  OutlineStraight("low profile and let them bring the fight to us...",rX#(185),rY#(275),40,20,0,240,240,130)
 EndIf
 If gamStage=9
  OutlineStraight("Finally some signs of life! They've tried to block this",rX#(175),rY#(252),40,20,0,240,240,130)
  OutlineStraight("road off for some reason? Let's use it to our advantage...",rX#(185),rY#(275),40,20,0,240,240,130)
 EndIf
 If gamStage=10
  OutlineStraight("That was one of OUR guys! We must be approaching the Base.",rX#(175),rY#(252),40,20,0,240,240,130)
  OutlineStraight("Let's follow them in, but take care with the Hostages...",rX#(185),rY#(275),40,20,0,240,240,130)
 EndIf
 ;11-15. Base
 If gamStage=11
  OutlineStraight("We're in! This is either a masterstroke, or the biggest",rX#(175),rY#(252),40,20,0,240,240,130)
  OutlineStraight("mistake we'll ever make! Let's find out which...",rX#(185),rY#(275),40,20,0,240,240,130)
 EndIf
 If gamStage=12
  OutlineStraight("They're turning our own guys against us?! Traitors!",rX#(175),rY#(252),40,20,0,240,240,130)
  OutlineStraight("Let's sneak into their barracks and get them first...",rX#(185),rY#(275),40,20,0,240,240,130)
 EndIf
 If gamStage=13
  OutlineStraight("We're in the heart of the Base, so watch your back!",rX#(175),rY#(252),40,20,0,240,240,130)
  OutlineStraight("These buildings make me feel very vulnerable...",rX#(185),rY#(275),40,20,0,240,240,130)
 EndIf
 If gamStage=14
  OutlineStraight("These offices are where all the big decisions are made!",rX#(175),rY#(252),40,20,0,240,240,130)
  OutlineStraight("Let's give them something to talk about...",rX#(185),rY#(275),40,20,0,240,240,130)
 EndIf
 If gamStage=15
  OutlineStraight("According to their documents, this road leads out to",rX#(175),rY#(252),40,20,0,240,240,130)
  OutlineStraight("the Mountains? Let's take the Hostages and go!",rX#(185),rY#(275),40,20,0,240,240,130)
 EndIf
 ;16-20. Mountains
 If gamStage=16
  OutlineStraight("They're playing mind games now - dressing OUR guys in",rX#(175),rY#(252),40,20,0,240,240,130)
  OutlineStraight("THEIR colours?! We need to concentrate at all times...",rX#(185),rY#(275),40,20,0,240,240,130)
 EndIf
 If gamStage=17
  OutlineStraight("Did you see that Bomber? They must train in these secluded",rX#(175),rY#(252),40,20,0,240,240,130)
  OutlineStraight("areas. We have to be extra careful with those psychos!",rX#(185),rY#(275),40,20,0,240,240,130)
 EndIf
 If gamStage=18
  OutlineStraight("This terrain is exhausting - but it'll be worth it",rX#(175),rY#(252),40,20,0,240,240,130)
  OutlineStraight("once we get to the Coast. Keep going...",rX#(185),rY#(275),40,20,0,240,240,130)
 EndIf
 If gamStage=19
  OutlineStraight("Damn! We're not the only ones tough enough to survive",rX#(175),rY#(252),40,20,0,240,240,130)
  OutlineStraight("out here. This is where Special Troopers thrive...",rX#(185),rY#(275),40,20,0,240,240,130)
 EndIf
 If gamStage=20
  OutlineStraight("Yes! The Coast is near - i can smell it in the air!",rX#(175),rY#(252),40,20,0,240,240,130)
  OutlineStraight("Just one last push and we'll be on our way home...",rX#(185),rY#(275),40,20,0,240,240,130)
 EndIf
 ;21-25. Coast
 If gamStage=21
  OutlineStraight("This is the final push, so keep your eyes peeled.",rX#(175),rY#(252),40,20,0,240,240,130)
  OutlineStraight("They're not going to let us leave without a fight!",rX#(185),rY#(275),40,20,0,240,240,130)
 EndIf
 If gamStage=22
  OutlineStraight("Did you notice that the Hostages weren't calling for us?",rX#(175),rY#(252),40,20,0,240,240,130)
  OutlineStraight("They must have been gagged! Take extra care with them...",rX#(185),rY#(275),40,20,0,240,240,130)
 EndIf
 If gamStage=23
  OutlineStraight("We won't get anywhere on the beaches. Let's duck",rX#(175),rY#(252),40,20,0,240,240,130)
  OutlineStraight("through these caverns and head for the harbour...",rX#(185),rY#(275),40,20,0,240,240,130)
 EndIf
 If gamStage=24
  OutlineStraight("This looks promising! But they know that as much as",rX#(175),rY#(252),40,20,0,240,240,130)
  OutlineStraight("we do... they've brought ALL units back to stop us!",rX#(185),rY#(275),40,20,0,240,240,130)
 EndIf
 If gamStage=25
  OutlineStraight("Every single bullet has been building up to this moment!",rX#(175),rY#(252),40,20,0,240,240,130)
  OutlineStraight("Let's seize control of those choppers and get outta here!",rX#(185),rY#(275),40,20,0,240,240,130)
 EndIf
 ;lifeline explanations
 If gamRope=0
  OutlineStraight("I wasn't able to lay down any Lifelines!",rX#(300),rY#(305),50,0,0,200,0,0)
  OutlineStraight("We'll have to do without...",rX#(315),rY#(328),50,0,0,200,0,0)
 EndIf
 If gamRope=1
  OutlineStraight("I was able to lay down the Rope Bomb!",rX#(300),rY#(305),50,20,10,200,120,30)
  OutlineStraight("Let's spend it wisely...",rX#(315),rY#(328),50,20,10,200,120,30)
 EndIf
 If gamRope=2
  OutlineStraight("I was able to lay down the Electric Cable!",rX#(300),rY#(305),10,40,50,40,140,120)
  OutlineStraight("Let's spend it wisely...",rX#(315),rY#(328),10,40,50,40,140,120)
 EndIf

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then GetShot()

Wend
;free media
FreeEntity cam
FreeEntity light
For cyc=1 To 2
 FreeEntity p(cyc)
Next
;proceed
If go=1 Then PlaySound sMenuGo Else PlaySound sMenuBack
If go=1 Then screen=2 Else screen=1
If go=1 
 optStage=gamStage
 optAtmos=gamAtmos(gamTime)
 optStance=gamStance
 optRope=gamRope
 optEnemies=no_enemies+gamStage
 optSequence=no_seqs+gamStage
 no_plays=gamEnemies
EndIf
End Function

;/////////////////////////////////////////////////////////////////////////////////////
;------------------------------ UTILITY FUNCTIONS ------------------------------------
;/////////////////////////////////////////////////////////////////////////////////////

;LOADING SCREEN
Function Loader(scriptA$,scriptB$)
If screen>0
 Cls
  ;graphics
  TileImage gTile
  DrawImage gLogoA,rX#(400),rY#(245)
  DrawImage gMDickie,rX#(400),rY#(490)
EndIf
  If screen>0 Then y=380 Else y=500
  DrawImage gOptionA,rX#(400),rY#(y)
  ;left text
  Color 80,65,40
  SetFont fontStencil(FindFont(scriptA$))
  If currRes=0 Then x=300
  If currRes=1 Then x=319
  If currRes=2 Then x=335
  If currRes=3 Then x=349
  Text rX#(x),rY#(y+1),scriptA$,1,1
  ;right text
  Color 80,80,80
  SetFont fontStencil(FindFont(scriptB$))
  If currRes=0 Then x=500
  If currRes=1 Then x=481
  If currRes=2 Then x=466
  If currRes=3 Then x=451
  Text rX#(x),rY#(y+1),scriptB$,1,1
 Flip
End Function

;DRAW MENU ITEM
Function DrawMenu(box,y,script$)
 SetFont fontStencil(FindFont(script$))
 If foc=box Or box=-1
  ;active
  DrawImage gMenuA,rX#(400),y
  Color 80,65,40
  Text rX#(400),y+1,script$,1,1
 Else
  ;inactive
  DrawImage gMenuB,rX#(400),y
  Color 50,40,25
  Text rX#(400),y+1,script$,1,1
 EndIf
End Function

;DRAW OPTION ITEM
Function DrawOption(box,y,scriptA$,scriptB$)
 If foc=box Or box=-1
  ;active
  DrawImage gOptionA,rX#(400),y
  Color 80,65,40
  SetFont fontStencil(FindFont(scriptA$))
  Text rX#(335),y+1,scriptA$,1,1
  Color 80,80,80
  SetFont fontStencil(FindFont(scriptB$))
  Text rX#(466),y+1,scriptB$,1,1
 Else
  ;inactive
  DrawImage gOptionB,rX#(400),y
  Color 50,40,25
  SetFont fontStencil(FindFont(scriptA$))
  Text rX#(335),y+1,scriptA$,1,1
  Color 50,50,50
  SetFont fontStencil(FindFont(scriptB$))
  Text rX#(466),y+1,scriptB$,1,1
 EndIf
End Function

;FIND BEST FONT
Function FindFont(script$)
 value=6
 Repeat
  value=value-1
  SetFont fontStencil(value)
 Until StringWidth(script$)<120 Or value=<1
 Return value
End Function

;CALCULATE AREA
Function GetArea()
 value=0
 If gamStage=>1 And gamStage=<5 Then value=1
 If gamStage=>6 And gamStage=<10 Then value=2
 If gamStage=>11 And gamStage=<15 Then value=3
 If gamStage=>16 And gamStage=<20 Then value=4
 If gamStage=>21 And gamStage=<25 Then value=5
 Return value
End Function

;OUTLINE
Function Outline(script$,x,y,r1,g1,b1,r2,g2,b2)
 Color r1,g1,b1
 Text x+1,y,script$,1,1
 Text x-1,y,script$,1,1
 Text x,y+1,script$,1,1
 Text x,y-1,script$,1,1
 Color r2,g2,b2
 Text x,y,script$,1,1
End Function

;OUTLINE STRAIGHT
Function OutlineStraight(script$,x,y,r1,g1,b1,r2,g2,b2)
 Color r1,g1,b1
 Text x+1,y,script$,0,1
 Text x-1,y,script$,0,1
 Text x,y+1,script$,0,1
 Text x,y-1,script$,0,1
 Color r2,g2,b2
 Text x,y,script$,0,1
End Function

;TRANSLATE NUMBER INTO DIGITS
Function Dig$(value,degree)
 digits$=value
 If value<degree Then digits$="0"+digits$
 If value<degree/10 Then digits$="0"+digits$
 If value=0 And degree=10 Then digits$="00"
 If value=0 And degree=100 Then digits$="000"
 Return digits$
End Function

;CHANGE RESOLUTION
Function ChangeRes(task) ;0=for menu, 1=for game
 ;new graphical mode
 Loader("PLEASE WAIT","ADJUSTING RESOLUTION")
 If task=0 
  Graphics3D 800,600,16,1
  currRes=2
 Else
  If optRes=0 Then Graphics3D 320,240,16,1
  If optRes=1 Then Graphics3D 640,480,16,1
  If optRes=2 Then Graphics3D 800,600,16,1
  If optRes=3 Then Graphics3D 1024,768,16,1
  currRes=optRes
 EndIf
 ;restore media
 LoadImages()
 LoadTextures()
End Function

;RESOLUTION X FIX
Function rX#(value#)
 orig#=800.0
 If currRes=0 Then factor#=orig#/320.0
 If currRes=1 Then factor#=orig#/640.0
 If currRes=3 Then factor#=orig#/1024.0
 If currRes=4 Then factor#=orig#/1280.0
 If currRes=2 Then newX#=value# Else newX#=value#/factor#
 Return newX#
End Function

;RESOLUTION Y FIX
Function rY#(value#)
 orig#=600.0
 If currRes=0 Then factor#=orig#/240.0
 If currRes=1 Then factor#=orig#/480.0
 If currRes=3 Then factor#=orig#/768.0
 If currRes=4 Then factor#=orig#/1024.0
 If currRes=2 Then newY#=value# Else newY#=value#/factor#
 Return newY#
End Function

;GET SCREENSHOT
Function GetShot()   
 PlaySound sCamera
 screenshot=CreateImage(GraphicsWidth(),GraphicsHeight())
 GrabImage screenshot,GraphicsWidth()/2,GraphicsHeight()/2
 temp=MilliSecs()/10
 SaveImage(screenshot,"Recon Photos/Screenshot - "+temp+".bmp")
End Function