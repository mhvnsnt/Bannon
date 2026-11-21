;//////////////////////////////////////////////////////////////////////////////
;-------------------------- BOOKING ENCORE: CUTSCENES -------------------------
;//////////////////////////////////////////////////////////////////////////////

;---------------------------------------------------------------
;///////////////// LOAD TRAINING SETTING ///////////////////////
;---------------------------------------------------------------
Function PrepareWorkout()
 ;ATMOSPHERE
 ;location
 negSetting=2
 LoadSet()
 ;camera
 cam=CreateCamera()
 CameraViewport cam,0,0,GraphicsWidth(),GraphicsHeight()
 camX#=135 : camY#=27 : camZ#=715
 PositionEntity cam,camX#,camY#,camZ#
 camType=1 : camFoc=1
 camOverride=0 : camTempTim=0
 ;assistants
 camPivot=CreatePivot()
 dummy=CreatePivot()
 ;lighting
 AmbientLight 200,200,200
 light=CreateLight(1) 
 LightColor light,220,200,180
 PositionEntity light,-20,70,-20
 ;CHARACTER
 cyc=1 : no_plays=1
 ;model
 p(cyc)=LoadAnimMesh("Models/Bodies/"+textModel$(charModel(negChar,2))+".3ds") 
 pSeq(cyc,600)=LoadAnimSeq(p(cyc),"Models/Sequences/Gestures.3ds")
 pSeq(cyc,601)=LoadAnimSeq(p(cyc),"Models/Sequences/Movement.3ds") 
 pSeq(cyc,0)=ExtractAnimSeq(p(cyc),3360,3390,pSeq(cyc,600)) ;rest
 pSeq(cyc,1)=ExtractAnimSeq(p(cyc),3400,3440,pSeq(cyc,600)) ;strength exercise
 pSeq(cyc,2)=ExtractAnimSeq(p(cyc),3450,3490,pSeq(cyc,600)) ;skill exercise
 pSeq(cyc,3)=ExtractAnimSeq(p(cyc),  40, 100,pSeq(cyc,601)) ;agility exercise
 pSeq(cyc,4)=ExtractAnimSeq(p(cyc),3500,3540,pSeq(cyc,600)) ;stamina exercise
 pSeq(cyc,5)=ExtractAnimSeq(p(cyc),3900,3960,pSeq(cyc,600)) ;toughness exercise
 pSeq(cyc,6)=ExtractAnimSeq(p(cyc),3400,3540,pSeq(cyc,600)) ;everything exercise
 ;appearance
 scaler#=charHeight(negChar)*0.0025
 ScaleEntity p(cyc),0.35+scaler#,0.35+scaler#,0.35+scaler#
 ApplyCostume(cyc,negChar,2)
 pEyes(cyc)=charEyes(negChar)
 pOldEyes(cyc)=-1
 ;hide weapons
 For v=1 To weapList
  HideEntity FindChild(p(cyc),weapFile$(v))
 Next
 ;initiation
 pX#(cyc)=170 : pY#(cyc)=2 : pZ#(cyc)=750 : pA#(1)=160
 PositionEntity p(cyc),pX#(cyc),pY#(cyc),pZ#(cyc)
 RotateEntity p(cyc),0,pA#(cyc),0
 Animate p(cyc),1,0.2,pSeq(cyc,charTrainCourse(negChar)),0
 ;shadow
 pShadow(cyc)=LoadSprite("World/Sprites/Shadow.bmp",12)
 ScaleSprite pShadow(cyc),10,10
 RotateEntity pShadow(cyc),90,0,0
 SpriteViewMode pShadow(cyc),2
 EntityAlpha pShadow(cyc),0.1
 PositionEntity pShadow(cyc),pX#(cyc),pY#(cyc)+0.4,pZ#(cyc)
End Function

;-----------------------------------------------------------------
;////////////////////// 54. TRAINING /////////////////////////////
;-----------------------------------------------------------------
Function Training()
;load setting
Loader("Please Wait","Preparing To Train")
ChannelVolume chTheme,0.5
PrepareWorkout()
;frame rating
period=1000/FPS  
time=MilliSecs()-period
;MAIN LOOP
oldCourse=-1 : oldLevel=-1
go=0 : gotim=0 : keytim=10 : foc=1
While go=0

	Cls
	Repeat
		elapsed=MilliSecs()-time
	Until elapsed
    ticks=elapsed/period
    tween#=Float(elapsed Mod period)/Float(period)
	
 For k=1 To ticks
	time=time+period
	
	;timers
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PORTAL
    gotim=gotim+1
	If gotim>20 
	 ;leave
	 If KeyDown(1) Then go=-1
	 ;activations
	 If KeyDown(28) Or JoyDown(1) Or MouseDown(1)
	  ;trigger course
	  If foc=<6 And charInjured(negChar)>0 And keytim=0 Then PlaySound sVoid : keytim=10
	  If foc=<6 And charInjured(negChar)=0 And keytim=0 
	   charTrainCourse(negChar)=foc : PlaySound sStep(1) : keytim=10
	   If foc>0 Then PlaySound sPain(2)
	  EndIf
	  ;proceed
	  If foc=8 And charInjured(negChar)>0 And keytim=0 Then PlaySound sVoid : keytim=10
	  If foc=8 And charInjured(negChar)=0 And keytim=0 Then go=2
	  If foc=9 And keytim=0 Then go=1
	 EndIf
	EndIf
	
	;CONFIGURE
	If keytim=0 And gotim>20 
	 ;highlight option
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=6
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=6
	 If foc>9 Then foc=0
	 If foc<0 Then foc=9
	 ;adjust intensity
	 If foc=7 
	  If KeyDown(203) Or JoyXDir()=-1 Or MouseDown(2) 
	   PlaySound sMenuBrowse : keytim=6
	   charTrainLevel(negChar)=charTrainLevel(negChar)-1
	  EndIf
	  If KeyDown(205) Or JoyXDir()=1 Or MouseDown(1)
	   PlaySound sMenuBrowse : keytim=6
	   charTrainLevel(negChar)=charTrainLevel(negChar)+1
	  EndIf
	 EndIf
	EndIf 
	;check limits
	If charTrainLevel(negChar)<1 Then charTrainLevel(negChar)=1
	If charTrainLevel(negChar)>3 Then charTrainLevel(negChar)=3 
	If charInjured(negChar)>0 Then charTrainCourse(negChar)=0
	If charTrainCourse(negChar)=0 Then charTrainLevel(negChar)=0  
	
	;MANAGE ANIMATION   	
	If oldCourse<>charTrainCourse(negChar) Or oldLevel<>charTrainLevel(negChar)
	 ;get initial speed
	 speeder#=1.0
	 If charTrainCourse(negChar)=0 Then speeder#=0.5
	 If charTrainCourse(negChar)=3 Then speeder#=1.5
	 If charTrainCourse(negChar)=5 Then speeder#=1.5 
	 ;intensity variations
	 If charTrainLevel(negChar)=<1 Then speeder#=speeder#-(speeder#/3)
	 If charTrainLevel(negChar)=3 Then speeder#=speeder#+(speeder#/3)  
	 ;deliver animation
	 If charTrainCourse(negChar)=<5 Then Animate p(1),1,speeder#,pSeq(1,charTrainCourse(negChar)),5
	 If charTrainCourse(negChar)=6 Then Animate p(1),2,speeder#,pSeq(1,charTrainCourse(negChar)),5 
    EndIf   
    ;record changes
    oldCourse=charTrainCourse(negChar) 
	oldLevel=charTrainLevel(negChar)

	;SPEAKING
	If charTrainCourse(negChar)>0 Then pSpeaking(1)=1 Else pSpeaking(1)=0 
	FacialExpressions(1)
	
	;CAMERA
	Camera()
	
 UpdateWorld
 Next  
 RenderWorld 1

 ;DISPLAY
 DrawImage gLogo(2),rX#(400),rY#(65)
 ;profile
 DrawProfile(negChar,-1,-1)
 ShowStatProgress(negChar)
 ;options
 x=580 : y=190
 SetFont font(1)
 For count=0 To 6
  DrawOption(count,x,y,Upper$(textTrainCourse$(count)),"",0,0)
  If count=charTrainCourse(negChar) Then DrawImageRect charPhoto(negChar),rX#(x)-70,rY#(y)+20,0,0,70,55
  y=y+30
 Next
 DrawOption(7,x,y+10,"Intensity",textTrainLevel$(charTrainLevel(negChar)),1,2)
 DrawOption(8,x,y+60,"SPARRING SESSION","",0,0) 
 DrawOption(9,x,y+100,"<<< SAVE & EXIT <<<","",0,0) 
 ;intensity preview
 If charTrainLevel(negChar)>0
  Color 130,0,0 : Rect rX#(x)-50,rY#(y+10)+12,100,5,1
  Color 200,0,0 : Rect rX#(x)-49,rY#(y+10)+13,98,3,1
  If charTrainLevel(negChar)=1 Then liner=75
  If charTrainLevel(negChar)=2 Then liner=50
  If charTrainLevel(negChar)=3 Then liner=25
  Color 0,130,0 : Rect rX#(x)-50,rY#(y+10)+12,liner,5,1
  Color 0,200,0 : Rect rX#(x)-49,rY#(y+10)+13,liner-2,3,1  
 EndIf
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect 
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
If go=-1 Then PlaySound sMenuBack Else PlaySound sMenuGo
ChannelVolume chTheme,1	
;free entities
FreeEntity world
FreeEntity cam 
FreeEntity camPivot
FreeEntity dummy
FreeEntity light
;remove trainee
FreeEntity p(1)
FreeEntity pShadow(1)
;proceed
screenAgenda=4
screen=13
;detour to sparring
If go=2
 For cyc=1 To optPlayLim
  pChar(cyc)=0
  pControl(cyc)=0
 Next
 LoadMatch(1) : AddGimmick(0)
 matchPromo=0 : matchChamps=0
 no_plays=no_wrestlers+no_refs
 pChar(1)=negChar : pControl(1)=3
 its=0 
 Repeat
  satisfied=1   
  pChar(2)=fedRoster(fed,Rnd(1,fedSize(fed)))
  If its<100 And charTrainCourse(pChar(2))=0 Then satisfied=0
  If pChar(2)=negChar Then satisfied=0
  If its>1000 Then satisfied=1
  its=its+1
 Until satisfied=1
 arenaPreset=1 : arenaCrowd=0 
 arenaAtmos=Rnd(0,9) : arenaLight=0
 If optAtmos=0 Then arenaAtmos=0
 arenaApron=0 : arenaCanvas=Rnd(1,3) 
 arenaRopes=Rnd(8,9) : arenaMat=Rnd(0,3)
 screenAgenda=10 : screen=50
EndIf
End Function

;-----------------------------------------------------------------
;//////////////////// 55. PLASTIC SURGERY ////////////////////////
;-----------------------------------------------------------------
Function PlasticSurgery()
;get setting
Loader("Please Wait","Consulting Surgeon")
ChannelVolume chTheme,0.5
fed=gamFed(slot)
negSetting=4 : camFoc=2
PrepareMeeting()
;reset situation
fedOldBank(fed)=fedBank(fed)
negTim=0 : negStage=0 : negVerdict=0
;frame ratings
period=1000/FPS  
time=MilliSecs()-period
;MAIN LOOP
foc=1 : oldfoc=foc : charged=0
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
	
	;counters
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PORTAL 
	screenCall=0
    gotim=gotim+1 : negTim=negTim+1 
    ;speed-up's
	If KeyDown(1) Or MouseDown(1)
	 If negStage<>1 And negStage<>3 And negTim<350 And keytim=0 Then negTim=negTim+50 : keytim=5 ;: PlaySound sMenuBrowse
	EndIf 
	;leave
	If negStage=>4 And negTim>350 Then go=1
	
	;CONFIGURE
	If gotim>20 And keytim=0 And (negStage=1 Or negStage=3)
	 ;browse left
	 If MouseDown(2) And foc=<3 And negStage=1
	  PlaySound sMenuBrowse
	  If foc=1 Then charHeight(0)=charHeight(0)-1 : keytim=3
	  If foc=2 Then charModel(0,2)=charModel(0,2)-1 : keytim=6
	  If foc=3 Then charFace(0,2)=charFace(0,2)-1 : keytim=5
	 EndIf
	 ;browse right
	 If MouseDown(1) And foc=<3 And negStage=1
	  PlaySound sMenuBrowse
	  If foc=1 Then charHeight(0)=charHeight(0)+1 : keytim=3
	  If foc=2 Then charModel(0,2)=charModel(0,2)+1 : keytim=6
	  If foc=3 Then charFace(0,2)=charFace(0,2)+1 : keytim=5
	 EndIf
	 ;refresh model
	 If KeyDown(28)
	  screenCall=1 : PlaySound sMenuGo : keytim=10
	 EndIf
	 ;submit proposal
	 If MouseDown(1) And foc=4
	  If negStage=1 And negPayOff=0 Then negStage=5 : negTim=0 : PlaySound sMenuBack : keytim=10
	  If negStage=1 And negPayOff>0 Then negStage=2 : negTim=0 : PlaySound sMenuGo : keytim=10
	  If negStage=3 Then negStage=4 : negTim=0 : PlaySound sMenuGo : keytim=10
	 EndIf
	 ;quit
	 If KeyDown(1) Or (MouseDown(1) And foc=5) 
	  PlaySound sMenuBack : negStage=5 : negTim=0
	 EndIf
	EndIf
	;check limits
	CheckLimits(0)
	
	;UPDATE CHANGES
	;scale model
	scaler#=charHeight(0)*0.0025
	ScaleEntity p(1),0.35+scaler#,0.35+scaler#,0.35+scaler#
	;apply costume
	ApplyCostume(1,0,2)  
	;restore limbs
	If ModelType(0,2)<>ModelType(saver,2)
	 For limb=1 To 40
      If pLimb(1,limb)>0 
       ShowEntity pLimb(1,limb) 
      EndIf
     Next
	EndIf
	;cost gauntlet
	If negStage=<3
	 negPayOff=0
	 If charHeight(0)<>charHeight(saver) Then negPayOff=negPayOff+5000 
	 If ModelType(0,2)<>ModelType(saver,2) Then negPayOff=negPayOff+5000 
	 If charFace(0,2)<>charFace(saver,2) Then negPayOff=negPayOff+5000   
	EndIf
	
	;SPEAKING
	For cyc=1 To no_plays
	 FacialExpressions(cyc)
	Next
	
	;CAMERA
	Camera()
	
 UpdateWorld
 Next  
 RenderWorld 1

 ;DISPLAY
 DrawImage gLogo(2),rX#(400),rY#(65)
 ;reset expressions
 For cyc=1 To no_plays
  pSpeaking(cyc)=0
 Next
 ;initiate font
 SetFont font(3)
 If GraphicsWidth()=>1024 Then SetFont font(4)
 x=400 : y=520
 ;INTRO
 If negStage=0
  If negTim>25 And negTim<325
   Speak(2,0,3)
   Outline("Welcome to the surgery, "+charName$(saver)+". Just tell me",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("what you're looking for and i'll see what i can do...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negTim>350 Then negStage=1 : negTim=0 : keytim=20
 EndIf
 ;CONFIGURE
 If negStage=1 Or negStage=3
  SetFont font(1)
  x=400 : y=510
  If foc=<3 Then Speak(1,0,2)
  If foc=4 Then Speak(1,0,3)
  If foc=5 Then Speak(1,0,1)
  DrawOption(1,x,y,"Height",GetHeight$(charHeight(0)),1,2)
  DrawOption(2,x,y+30,"Build",textBuild$(charModel(0,2)),1,2)
  DrawOption(3,x,y+60,"Face",charFace(0,2),1,2)
  If foc=2 Then Outline("(Press ENTER to apply)",rX#(400),rY#(y+43),50,30,10,255,200,150)
  ;proceeders
  If negStage=3 Then namer$=">>> CONFIRM >>>" Else namer$=">>> PROPOSE >>>"
  DrawOption(4,x+250,y+30,namer$,"",0,0)
  DrawOption(5,x-250,y+30,"<<< WITHDRAW <<<","",0,0)
 EndIf
 ;RESPONSE
 If negStage=2
  If negTim>5 Then camFoc=2
  If negTim>25 And negTim<325
   Speak(2,0,3)
   Outline("OK, i'd need $"+GetFigure$(negPayOff)+" to perform that operation?",rX#(400),rY#(520),0,50,0,150,250,150)
   Outline("Just confirm the details and i can get to work...",rX#(400),rY#(555),0,50,0,150,250,150)
  EndIf
  If negTim>350 Then negStage=3 : negTim=0 : keytim=20
 EndIf
 ;ENDINGS
 If negStage=>4 And negTim>5 Then camFoc=2
 If negStage=4 And negTim>25 And negTim<325 And fedOldBank(fed)=>negPayOff
  Speak(2,0,3)
  If charged=0 
   fedBank(fed)=fedBank(fed)-negPayOff : negPayOff=0
   PlaySound sCash : charged=1
  EndIf
  Outline("OK, just relax while i finalize the work we've done.",rX#(400),rY#(520),50,50,50,250,250,250)
  Outline("When you wake up you'll feel like a different person!",rX#(400),rY#(555),50,50,50,250,250,250)
 EndIf
 ;short changed!
 If negStage=4 And negTim>25 And negTim<325 And fedOldBank(fed)<negPayOff
  Speak(2,0,1)
  Outline("Hang on, you haven't got enough money for this surgery!",rX#(400),rY#(520),50,0,0,250,150,150)
  Outline("Come back when you've learnt to manage your finances...",rX#(400),rY#(555),50,0,0,250,150,150)
 EndIf
 ;breakdown
 If negStage=5 And negTim>25 And negTim<325
  Speak(2,0,1)
  Outline("Alright, you're obviously not comfortable about this.",rX#(400),rY#(520),50,0,0,250,150,150)
  Outline("Give it some thought and come back when you're ready...",rX#(400),rY#(555),50,0,0,250,150,150)
 EndIf
 ;loading calls
 If screenCall=1
  QuickLoader(400,300,"Please Wait","Reconstructing Character")
  FreeEntity p(1)
  LoadMeeter(1,0)
 EndIf
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;restore theme
;PlaySound sMenuGo
ChannelVolume chTheme,1.0
;free entities	
FreeEntity world
FreeEntity cam 
FreeEntity camPivot
FreeEntity dummy
FreeEntity light
For cyc=1 To no_plays
 FreeEntity p(cyc)
 FreeEntity pShadow(cyc)
Next
;save changes
If negStage=4 And charged=1
 If ModelType(0,2)<>ModelType(saver,2) 
  For limb=1 To 40
   charLimb(0,limb)=1
  Next  
 EndIf
 For count=1 To 3
  If ModelType(0,count)<>ModelType(0,2) Then charModel(0,count)=charModel(0,2)
  charFace(0,count)=charFace(0,2)
 Next
 CopyChar(0,saver)
EndIf
;return to editor
screen=51
End Function

;---------------------------------------------------------------
;///////////////////// 58. COURT CASE //////////////////////////
;---------------------------------------------------------------
Function CourtCase()
;get setting
Loader("Please Wait","Preparing Court Case")
negSetting=99
negTopic=gamCourtTopic(slot,GetDate())
world=LoadAnimMesh("World/Courtroom/Courtroom.3ds")
For count=1 To 10
 If tCrowd(0)>0 Then EntityTexture FindChild(world,"Crowd"+Dig$(count,10)),tCrowd(0),Rnd(0,3)
Next
;camera
cam=CreateCamera()
CameraViewport cam,0,0,GraphicsWidth(),GraphicsHeight()
camX#=70 : camY#=30 : camZ#=-100
PositionEntity cam,camX#,camY#,camZ#
camType=1 : camFoc=5
camPivot=CreatePivot()
dummy=CreatePivot()
;lighting
AmbientLight 180,180,180
light=CreateLight(1) 
LightColor light,160,150,120
PositionEntity light,0,100,0
;LOAD CHARACTERS
;calculate cast
no_plays=5
For cyc=1 To no_plays
 pChar(cyc)=0
Next
pChar(1)=gamChar(slot) ;player
pChar(2)=gamCourtChar(slot,GetDate()) ;accuser
pChar(3)=205 ;player's lawyer
pChar(4)=207 ;accuser's lawyer
If charFed(pChar(2))<>gamFed(slot) And pChar(2)<>fedBooker(charFed(pChar(2)))
 pChar(4)=fedBooker(charFed(pChar(2))) ;accuser's booker
EndIf
pChar(5)=206 ;judge
;set locations
pX#(1)=-45 : pY#(1)=2 : pZ#(1)=10 : pA#(1)=-15 : pAnim(1)=11
pX#(2)=50 : pY#(2)=2 : pZ#(2)=10 : pA#(2)=15 : pAnim(2)=11
pX#(3)=-65 : pY#(3)=2 : pZ#(3)=7 : pA#(3)=-40 : pAnim(3)=10
pX#(4)=70 : pY#(4)=2 : pZ#(4)=7 : pA#(4)=40 : pAnim(4)=10
pX#(5)=7 : pY#(5)=19 : pZ#(5)=127 : pA#(5)=180 : pAnim(5)=1
;load models
For cyc=1 To no_plays
 LoadMeeter(cyc,pChar(cyc))
Next
;point light
PointEntity light,p(5)
;RESET SITUATION
negTim=-100 : negStage=0 : negVerdict=0
For count=1 To 10
 promoReact(count)=0
Next
;get pay-off's
negPayOff=0
If negTopic=1 Or negTopic=2 Or negTopic=4 Or negTopic=5
 negPayOff=fedBank(fed)/10 
 If negPayOff<1000 Then negPayOff=1000
 If negPayOff>100000 Then negPayOff=100000
EndIf
If negPayOff>0 Then negPayOff=RoundOff(negPayOff,100)
;get target production
If negTopic=9
 negSubTopic=0
 If CountProductions()>0
  Repeat
   negSubTopic=Rnd(2,15)
  Until gamProd(slot,negSubTopic)>0
 EndIf
EndIf
;stop song & start crowd
StopChannel chTheme
LoopSound sCrowd(1)
chCrowd=PlaySound(sCrowd(1))
ChannelVolume chCrowd,0.1
crowdVolMin#=0.2 : crowdVolMax#=0.3
crowdVol#=crowdVolMax# : arenaCrowd=1
;frame ratings
period=1000/FPS  
time=MilliSecs()-period
;MAIN LOOP
foc=1 : oldfoc=foc : charged=0
go=0 : gotim=-20 : keytim=0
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
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PORTAL 
    gotim=gotim+1 : negTim=negTim+1 
    ;speed-up's
    If gotim>0
	 If KeyDown(1) Or KeyDown(28) Or JoyDown(1) Or MouseDown(1)
	  If negStage<>1 And keytim=0 Then negTim=negTim+50 : keytim=5 ;: PlaySound sMenuBrowse
	 EndIf 
	EndIf
	If negStage=2 And negTim>550 Then go=1
	
	;SPEAKING
	For cyc=1 To no_plays
	 If pChar(cyc)>0 Then FacialExpressions(cyc)
	Next
	
	;CAMERA
	If negStage=2 And negTim>350 Then camType=1 : camFoc=negVerdict
	Camera()
	
 UpdateWorld
 Next  
 RenderWorld 1

 ;DISPLAY
 DrawImage gLogo(2),rX#(400),rY#(65)
 ;reset expressions
 For cyc=1 To no_plays
  pSpeaking(cyc)=0
 Next
 ;determine font
 SetFont font(3)
 If GraphicsWidth()=>1024 Then SetFont font(4)
 ;INTRO
 If negStage=0 And negTim>25 And negTim<325
  Speak(5,0,2)
  Outline("We're gathered to hear the case of "+charName$(pChar(2))+" versus",rX#(400),rY#(520),50,50,50,250,250,250)
  Outline(charName$(pChar(1))+". So, "+charName$(pChar(2))+", what's the story?",rX#(400),rY#(555),50,50,50,250,250,250)
  If negTim>50 And promoReact(1)=0 Then Pop(0,7,1) : promoReact(1)=1
 EndIf
 ;1. SEXUAL ABUSE
 If negTopic=1
  ;statements
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,0,1) : g=GetGender(pChar(1))
   Outline(charName$(pChar(1))+"'s locker room is like a brothel!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("I'm constantly being subjected to sexual abuse...",rX#(400),rY#(555),50,50,50,250,250,250)
   If negTim>400 And promoReact(2)=0 Then Pop(0,5,1) : promoReact(2)=1
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(1,0,1) : g=GetGender(pChar(2))
   Outline(He$(g)+"'s lying to get attention! I've never heard of",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("any such incidents occurring in my locker room...",rX#(400),rY#(555),50,50,50,250,250,250)
   If negTim>725 And promoReact(3)=0 Then Pop(0,4,1) : promoReact(3)=1
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : negTim=0
  ;verdicts
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(5,0,1)
   If charged=0 Then Pop(0,4,1) : PlaySound sPaper : charged=1
   Outline(charName$(pChar(2))+", your sordid accusations are laughable!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline(charName$(pChar(1))+" will NOT be charged with misconduct...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=2
   Speak(5,0,1)
   If charged=0 Then Pop(0,5,1) : PlaySound sCash : charged=1
   Outline(charName$(pChar(1))+", you're a vile sexual predator!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("I order you to pay $"+GetFigure$(negPayOff)+" in damages...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;2. UNFAIR DISMISSAL
 If negTopic=2
  ;statements
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,0,1) : g=GetGender(pChar(1))
   Outline(charName$(pChar(1))+" promised that i had a job for life,",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("and then threw me out of "+fedName$(fed)+"!",rX#(400),rY#(555),50,50,50,250,250,250)
   If negTim>400 And promoReact(2)=0 Then Pop(0,5,1) : promoReact(2)=1
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(1,0,1) : g=GetGender(pChar(2))
   Outline(charName$(pChar(2))+" agreed to leave "+fedName$(fed)+"!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline(His$(g)+" contract couldn't be terminated without consent...",rX#(400),rY#(555),50,50,50,250,250,250)
   If negTim>725 And promoReact(3)=0 Then Pop(0,4,1) : promoReact(3)=1
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : negTim=0
  ;verdicts
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(5,0,1)
   If charged=0 Then Pop(0,4,1) : PlaySound sPaper : charged=1
   Outline(charName$(pChar(2))+", it's clear to me that "+charName$(pChar(1)),rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("no longer owes you a living - and neither does this court!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=2
   Speak(5,0,1)
   If charged=0 Then Pop(0,5,1) : PlaySound sCash : charged=1
   Outline(charName$(pChar(1))+", you're a ruthless businessman!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("I order you to pay $"+GetFigure$(negPayOff)+" in lost earnings...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf 
 ;3. IMPRISONMENT
 If negTopic=3
  ;statements
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,0,1) : g=GetGender(pChar(1))
   Outline(charName$(pChar(1))+" is a vicious slave driver, and",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("refuses to release me from "+Lower$(His$(g))+" monstrous regime!",rX#(400),rY#(555),50,50,50,250,250,250)
   If negTim>400 And promoReact(2)=0 Then Pop(0,5,1) : promoReact(2)=1
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(1,0,1) : g=GetGender(pChar(2))
   Outline("All i ask is that "+charName$(pChar(2))+" does the job",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline(Lower$(He$(g))+" was contracted to do! "+He$(g)+"'s just being lazy...",rX#(400),rY#(555),50,50,50,250,250,250)
   If negTim>725 And promoReact(3)=0 Then Pop(0,4,1) : promoReact(3)=1
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : negTim=0
  ;verdicts
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(5,0,1)
   If charged=0 Then Pop(0,4,1) : PlaySound sPaper : charged=1
   Outline(charName$(pChar(2))+", you're being paid very well for",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("a job that you agreed to do. Now get back to work!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=2
   Speak(5,0,1)
   If charged=0
    Trade(negChar,7)
    GetNewContract(negChar)
    Pop(0,5,1)
    PlaySound sPaper : charged=1
   EndIf
   Outline(charName$(pChar(1))+", you're not fit to be an employer!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("I demand that "+charName$(pChar(2))+" be released from your grip...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf   
 ;4. CAREER SUICIDE
 If negTopic=4
  ;statements
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,0,1) : g=GetGender(pChar(1))
   Outline("Since working for "+charName$(pChar(1))+", my lucrative",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("career has gone downhill and i demand compensation!",rX#(400),rY#(555),50,50,50,250,250,250)
   If negTim>400 And promoReact(2)=0 Then Pop(0,5,1) : promoReact(2)=1
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(1,0,1) : g=GetGender(pChar(2))
   Outline(charName$(pChar(2))+" is responsible for "+Lower$(His$(g))+" own career!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("I've given "+Him$(g)+" every opportunity to prove "+Him$(g)+"self...",rX#(400),rY#(555),50,50,50,250,250,250)
   If negTim>725 And promoReact(3)=0 Then Pop(0,4,1) : promoReact(3)=1
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : negTim=0
  ;verdicts
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(5,0,1)
   If charged=0 Then Pop(0,4,1) : PlaySound sPaper : charged=1
   Outline(charName$(pChar(2))+", you got yourself into this situation!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("If you don't like your career, i suggest you work harder...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=2
   Speak(5,0,1)
   If charged=0 Then Pop(0,5,1) : PlaySound sCash : charged=1
   Outline(charName$(pChar(1))+", you sabotaged "+charName$(pChar(2))+"'s career!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("I order you to pay $"+GetFigure$(negPayOff)+" in compensation...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;5. BODILY HARM
 If negTopic=5
  ;statements
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,0,1) : g=GetGender(pChar(1))
   Outline(charName$(pChar(1))+"'s violent brand of wrestling",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("subjected me to a career threatening injury!",rX#(400),rY#(555),50,50,50,250,250,250)
   If negTim>400 And promoReact(2)=0 Then Pop(0,5,1) : promoReact(2)=1
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(1,0,1) : g=GetGender(pChar(2))
   Outline("Everybody knows the risks involved with wrestling!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline(charName$(pChar(2))+" should have taken more care...",rX#(400),rY#(555),50,50,50,250,250,250)
   If negTim>725 And promoReact(3)=0 Then Pop(0,4,1) : promoReact(3)=1
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : negTim=0
  ;verdicts
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(5,0,1)
   If charged=0 Then Pop(0,4,1) : PlaySound sPaper : charged=1
   Outline(charName$(pChar(2))+", you're responsible for your own body!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("If you can't take the pace, i suggest you find a safer job...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=2
   Speak(5,0,1)
   If charged=0 Then Pop(0,5,1) : PlaySound sCash : charged=1
   Outline(charName$(pChar(1))+", you treat your wrestlers like animals!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("I order you to pay $"+GetFigure$(negPayOff)+" in damages...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;6. DRUG PUSHING
 If negTopic=6
  ;statements
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,0,1) : g=GetGender(pChar(1))
   Outline(charName$(pChar(1))+"'s locker room is like a pharmacy!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline(He$(g)+" forced me to take performance enhancing drugs...",rX#(400),rY#(555),50,50,50,250,250,250)
   If negTim>400 And promoReact(2)=0 Then Pop(0,5,1) : promoReact(2)=1
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(1,0,1) : g=GetGender(pChar(2))
   Outline(charName$(pChar(2))+"'s life is none of my business!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("I would never force a wrestler to take drugs...",rX#(400),rY#(555),50,50,50,250,250,250)
   If negTim>725 And promoReact(3)=0 Then Pop(0,4,1) : promoReact(3)=1
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : negTim=0
  ;verdicts
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(5,0,1)
   If charged=0 Then Pop(0,4,1) : PlaySound sPaper : charged=1
   Outline(charName$(pChar(2))+", you may be a drug user - but",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline(charName$(pChar(1))+" certainly isn't a drug dealer!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=2
   Speak(5,0,1)
   If charged=0 
    Pop(0,5,1) : PlaySound sPaper : charged=1
    gamSchedule(slot,GetDate()+1)=0
   EndIf
   Outline(charName$(pChar(1))+", you're a glorified drug dealer!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("I'm taking your show off the air until it's clean...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;7. BUREAUCRACY
 If negTopic=7
  ;statements
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,0,1) : g=GetGender(pChar(1))
   Outline(charName$(pChar(1))+" has been withholding money",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("from me due to a loophole in my contract!",rX#(400),rY#(555),50,50,50,250,250,250)
   If negTim>400 And promoReact(2)=0 Then Pop(0,5,1) : promoReact(2)=1
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(1,0,1) : g=GetGender(pChar(2))
   Outline(fedName$(fed)+" reserves the right to",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("pay wrestlers according to their status!",rX#(400),rY#(555),50,50,50,250,250,250)
   If negTim>725 And promoReact(3)=0 Then Pop(0,4,1) : promoReact(3)=1
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : negTim=0
  ;verdicts
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(5,0,1)
   If charged=0 Then Pop(0,4,1) : PlaySound sPaper : charged=1
   Outline(charName$(pChar(2))+", you're only entitled to a",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("FULL salary when you work a FULL schedule!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=2
   Speak(5,0,1)
   If charged=0 
    Pop(0,5,1) : PlaySound sPaper : charged=1
    gamProd(slot,2)=0 : gamProd(slot,3)=0 : gamProd(slot,4)=0
   EndIf
   Outline(charName$(pChar(1))+", you're a devious businessman!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("I demand that you stop using contract clauses...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;8. COPYCAT INJURIES
 If negTopic=8
  ;statements
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,0,1) : g=GetGender(pChar(1))
   Outline("My emergency room is filled with kids that have been",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("imitating "+charName$(pChar(1))+"'s violent wrestling show!",rX#(400),rY#(555),50,50,50,250,250,250)
   If negTim>400 And promoReact(2)=0 Then Pop(0,5,1) : promoReact(2)=1
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(1,0,1) : g=GetGender(pChar(2))
   Outline("It's not my show's responsibility to raise children!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("No viewer is encouraged to imitate what they see...",rX#(400),rY#(555),50,50,50,250,250,250)
   If negTim>725 And promoReact(3)=0 Then Pop(0,4,1) : promoReact(3)=1
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : negTim=0
  ;verdicts
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(5,0,1)
   If charged=0 Then Pop(0,4,1) : PlaySound sPaper : charged=1
   Outline(charName$(pChar(2))+", i suggest that you aim your",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("anger at the parents of these moronic children!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=2
   Speak(5,0,1)
   If charged=0 
    Pop(0,5,1) : PlaySound sPaper : charged=1
    gamSchedule(slot,GetDate()+1)=0
   EndIf
   Outline(fedName$(fed)+" is a menace to society!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("I want it taken off the air until further notice...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;9. PRODUCTION IMITATION
 If negTopic=9
  ;statements
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,0,1) : g=GetGender(pChar(1))
   Outline(fedName$(charFed(pChar(2)))+" pioneered the use of '"+prodName$(negSubTopic)+"'",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("in wrestling, and now "+fedName$(fed)+" are copying!",rX#(400),rY#(555),50,50,50,250,250,250)
   If negTim>400 And promoReact(2)=0 Then Pop(0,5,1) : promoReact(2)=1
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(1,0,1) : g=GetGender(pChar(2))
   Outline("'"+prodName$(negSubTopic)+"' isn't exclusive to "+fedName$(charFed(pChar(2)))+"!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Any company should be free to develop that production...",rX#(400),rY#(555),50,50,50,250,250,250)
   If negTim>725 And promoReact(3)=0 Then Pop(0,4,1) : promoReact(3)=1
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : negTim=0
  ;verdicts
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(5,0,1)
   If charged=0 Then Pop(0,4,1) : PlaySound sPaper : charged=1
   Outline(fedName$(charFed(pChar(2)))+" doesn't own '"+prodName$(negSubTopic)+"'!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("It was invented for the whole industry to share...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=2
   Speak(5,0,1)
   If charged=0 
    Pop(0,5,1) : gamVariable(slot)=1 : charged=1
    PlaySound sProduce : gamProd(slot,negSubTopic)=0
   EndIf
   Outline(charName$(pChar(1))+" stole the idea of '"+prodName$(negSubTopic)+"'!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("I demand that the offending production be removed...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;INTERRUPT
 If negStage=1
  If negTim>25 And negTim<325
   Speak(5,0,1)
   Outline("OK, you can both stop bickering! I'll settle this.",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Just give me a minute to think over the facts...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negTim>350 And negTim<650
   Speak(5,0,2)
   If gamProd(slot,3)>0 Then negVerdict=Rnd(0,4) Else negVerdict=Rnd(1,4)
   If negVerdict=<2 Then negVerdict=1
   If negVerdict=>3 Then negVerdict=2
   Outline("After hearing each of your statements, and reviewing",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("the evidence, this court rules in favour of...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negTim>750 And negTim<900
   Speak(negVerdict,0,3) : SetFont font(4)
   If negVerdict=1 And promoReact(5)=0 Then Pop(0,6,1) : promoReact(5)=1
   If negVerdict=2 And promoReact(5)=0 Then Pop(0,3,1) : promoReact(5)=1
   Outline("..."+charName$(pChar(negVerdict))+"!",rX#(400),rY#(535),50,50,50,250,Rnd(150,220),100)
  EndIf
  If negTim>925 Then negStage=2 : negTim=0 : camFoc=5
 EndIf
 ;mask shaky start
 If gotim=<0 Then Loader("Please Wait","Preparing Court Case") 

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;restore theme
;PlaySound sMenuGo
StopChannel chCrowd
RestoreTheme()
;free entities	
FreeEntity world
FreeEntity cam 
FreeEntity camPivot
FreeEntity dummy
FreeEntity light
For cyc=1 To no_plays
 If pChar(cyc)>0 Then FreeEntity p(cyc)
Next
;effects of win
If negVerdict=1
 fedPop(fed)=fedPop(fed)+1
 fedRep(fed)=fedRep(fed)+1;PursueValue(fedRep(fed),100,0)
 charAtt(negChar)=charAtt(negChar)+PursueValue(charAtt(negChar),30,0)
 charHap(negChar)=charHap(negChar)+PursueValue(charHap(negChar),30,0)
EndIf
;effects of loss
If negVerdict=2
 fedPop(fed)=fedPop(fed)-1
 fedRep(fed)=fedRep(fed)+PursueValue(fedRep(fed),30,0)
 charAtt(negChar)=charAtt(negChar)+PursueValue(charAtt(negChar),100,0)
 charHap(negChar)=charHap(negChar)+PursueValue(charHap(negChar),100,0)
 fedBank(fed)=fedBank(fed)-negPayOff
EndIf
;proceed
screen=19
End Function

;--------------------------------------------------------------------------
;/////////////////////////// PREVIEW ARENA ////////////////////////////////
;--------------------------------------------------------------------------
Function PreviewArena()
;initiate crowd
Loader("Please Wait","Loading Arena")
ChannelVolume chTheme,0.3
LoopSound sCrowd(1)
chCrowd=PlaySound(sCrowd(1))
gamAttendance(slot)=GetAttendance()
If arenaCrowd=0 Then ChannelVolume chCrowd,0.05
If arenaCrowd=1 Then ChannelVolume chCrowd,0.5
If arenaCrowd=2 Then ChannelVolume chCrowd,0.75
If arenaCrowd=3 Then ChannelVolume chCrowd,1.0
;load arena
matchCage=0 : matchRopes=0
LoadArena()
;load atmosphere
LoadAtmos()
AmbientLight 200,200,200
If gamVariable(slot)=3 
 AmbientLight 50,50,50
 LightColor light,100,100,100
EndIf
;frame rating
period=frameRate(0)/FPS
time=MilliSecs()-period
SeedRnd(MilliSecs())
;MAIN LOOP
go=0 : gotim=-20 : keytim=10
While go=0

 Cls
 Repeat
  elapsed=MilliSecs()-time 
 Until elapsed
 ticks=elapsed/period
 tween#=Float(elapsed Mod period)/Float(period)
	 
 For k=1 To ticks
	time=time+period
	
	;timers
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PORTAL
    gotim=gotim+1
	If gotim>225 And keytim=0
	 If KeyDown(1) Or KeyDown(28) Or JoyDown(1) Or MouseDown(1) Or gotim=>360 Then go=1
    EndIf 
    ;reaction
    If gotim=180
     attender=gamAttendance(slot)
     If gamSchedule(slot,GetDate())=>2 Then attender=attender/2
     If attender=<500 Then PlaySound sCrowd(8)
     If attender>500 And attender=<1500 Then PlaySound sCrowd(5)
     If attender>1500 And attender=<3000 Then PlaySound sCrowd(4)
     If attender>3000 And attender=<4500 Then PlaySound sCrowd(2)
     If attender>4500 Then PlaySound sCrowd(6) : PlaySound sCrowd(9)
    EndIf

    ;CAMERA
    If gotim=>0
     PositionEntity cam,0,40,0
     RotateEntity cam,-10,gotim,0
    EndIf
    ;animate crowd
    If go=0 And optCrowdAnim=1
     For cyc=1 To 21
      randy=Rnd(0,5)
      If randy=0 Then crowdTY#(cyc)=crowdSource#(cyc)+Rnd(-1.0,1.0)
      If crowdY#(cyc)<crowdTY#(cyc) Then crowdY#(cyc)=crowdY#(cyc)+0.25
      If crowdY#(cyc)>crowdTY#(cyc) Then crowdY#(cyc)=crowdY#(cyc)-0.25
      If crowdY#(cyc)<crowdTY#(cyc)-0.15 Or crowdY#(cyc)>crowdTY#(cyc)+0.15
       limb=FindChild(world,"Crowd"+Dig$(cyc,10))
       PositionEntity limb,EntityX(limb),crowdY#(cyc),EntityZ(limb)
      EndIf
     Next
    EndIf
 	
 UpdateWorld
 Next
 RenderWorld 1
 
 ;DISPLAY
 ;decribe attendance
 If gotim=>100 And gotim=<315
  SetFont font(2)
  Outline("Tonight's show from "+textCity$(fed,arenaPreset),rX#(400),rY#(275),0,0,0,255,200,100)
  Outline("has drawn an audience of...",rX#(400),rY#(300),0,0,0,255,200,100)
  If gotim=>180
   SetFont font(4)
   Outline(GetFigure$(gamAttendance(slot)),rX#(400),rY#(330),0,0,0,255,Rnd(130,230),100)
  EndIf
 EndIf
 ;mask shaky start!
 If gotim=<0 Then Loader("Please Wait","Loading Arena")

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;restore sound
;PlaySound sMenuGo
StopChannel chCrowd
ChannelVolume chTheme,1.0
;remove atmospherics
FreeEntity cam
FreeEntity camPivot
FreeEntity light
FreeEntity lightPivot
FreeEntity dummy
;remove arena
FreeEntity world
For cyc=1 To 12
 FreeEntity rope(cyc)
Next
;remove temporary textures
If tApron>0 Then FreeTexture tApron
If tCanvas>0 Then FreeTexture tCanvas
If tMat>0 Then FreeTexture tMat
If tCurtain>0 Then FreeTexture tCurtain
If tVideo(3)>0 Then FreeTexture tVideo(3)
If tVideo(4)>0 Then FreeTexture tVideo(4)
;save & proceed
gamArenaPreset(slot)=arenaPreset : gamArenaCrowd(slot)=arenaCrowd
gamArenaAtmos(slot)=arenaAtmos : gamArenaLight(slot)=arenaLight
gamArenaRopes(slot)=arenaRopes : gamArenaApron(slot)=arenaApron
gamArenaCanvas(slot)=arenaCanvas : gamArenaMat(slot)=arenaMat
SaveProgress()
screen=15
End Function