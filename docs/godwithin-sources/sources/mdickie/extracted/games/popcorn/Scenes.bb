;//////////////////////////////////////////////////////////////////////////////
;------------------------------ POPCORN: SCENES -------------------------------
;//////////////////////////////////////////////////////////////////////////////

;-----------------------------------------------------------------
;//////////////////// 27. PLASTIC SURGERY ////////////////////////
;-----------------------------------------------------------------
Function PlasticSurgery()
;get setting
negChar=4 : fed=gamStudio(slot)
negSetting=5 : camFoc=2
Loader("Please Wait","Consulting Surgeon")
ChannelVolume chTheme,0.5
PrepareMeeting()
;reset situation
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
	If negStage=>4 And negTim>350 Then go=1
	
	;CONFIGURE
	If gotim>20 And keytim=0 And (negStage=1 Or negStage=3)
	 ;browse left
	 If MouseDown(2) And foc=<3 And negStage=1
	  PlaySound sMenuBrowse
	  If foc=1 Then charHeight(0)=charHeight(0)-1 : keytim=3
	  If foc=2 Then charModel(0)=charModel(0)-1 : keytim=6
	  If foc=3 Then charFace(0)=charFace(0)-1 : keytim=5
	 EndIf
	 ;browse right
	 If MouseDown(1) And foc=<3 And negStage=1
	  PlaySound sMenuBrowse
	  If foc=1 Then charHeight(0)=charHeight(0)+1 : keytim=3
	  If foc=2 Then charModel(0)=charModel(0)+1 : keytim=6
	  If foc=3 Then charFace(0)=charFace(0)+1 : keytim=5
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
	ApplyCostume(1,0)  
	;cost gauntlet
	If negStage=<3
	 negPayOff=0
	 If charHeight(0)<>charHeight(saver) Then negPayOff=negPayOff+10000 
	 If ModelType(0)<>ModelType(saver) Then negPayOff=negPayOff+10000 
	 If charFace(0)<>charFace(saver) Then negPayOff=negPayOff+10000   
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
 DrawImage gLogo(2),400,65
 For cyc=1 To no_plays
  pSpeaking(cyc)=0
 Next
 SetFont font(3)
 x=400 : y=520
 ;INTRO
 If negStage=0
  If negTim>25 And negTim<325
   Speak(2,3)
   Outline("Welcome to the surgery, "+charName$(pChar(1))+". Just tell me",x,y,50,50,50,250,250,250)
   Outline("what you're looking for and i'll see what i can do...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negTim>350 Then negStage=1 : negTim=0 : keytim=5
 EndIf
 ;CONFIGURE
 If negStage=1 Or negStage=3
  SetFont font(1)
  x=400 : y=510
  If foc=<3 Then Speak(1,2)
  If foc=4 Then Speak(1,3)
  If foc=5 Then Speak(1,1)
  DrawOption(1,x,y,"Height",GetHeight$(charHeight(0)),1,2)
  DrawOption(2,x,y+30,"Build",textBuild$(charModel(0)),1,2)
  DrawOption(3,x,y+60,"Face",charFace(0),1,2)
  If foc=2 Then Outline("(Press ENTER to apply)",400,y+43,100,100,50,255,200,150)
  ;proceeders
  If negStage=1 Then DrawOption(4,x+215,y+30,">>> PROCEED >>>","",0,2)
  If negStage=3 Then DrawOption(4,x+215,y+30,">>> CONFIRM >>>","",0,2)
  DrawOption(5,x-215,y+30,"<<< WITHDRAW <<<","",0,2)
 EndIf
 ;RESPONSE
 If negStage=2
  If negTim>5 Then camFoc=2
  If negTim>25 And negTim<325
   Speak(2,3)
   Outline("OK, i'd need $"+GetFigure$(negPayOff)+" to perform that operation?",x,y,0,50,0,150,250,150)
   Outline("Just confirm the details and i can get to work...",x,y+35,0,50,0,150,250,150)
  EndIf
  If negTim>350 Then negStage=3 : negTim=0 : keytim=5
 EndIf
 ;ENDINGS
 If negStage=>4 And negTim>5 Then camFoc=2
 If negStage=4 And negTim>25 And negTim<325 And gamBank(slot)=>negPayOff
  Speak(2,3)
  If charged=0 
   ;If saver<>gamCrew(slot,1) And charVacant(saver)=0 Then charVacant(saver)=1
   gamBank(slot)=gamBank(slot)-negPayOff : negPayOff=0
   PlaySound sCash : charged=1
  EndIf
  Outline("OK, just relax while i finalize the work we've done.",x,y,50,50,50,250,250,250)
  Outline("When you wake up you'll feel like a different person!",x,y+35,50,50,50,250,250,250)
 EndIf
 ;short changed!
 If negStage=4 And negTim>25 And negTim<325 And gamBank(slot)<negPayOff
  Speak(2,1)
  Outline("Hang on, you haven't got enough money for this surgery!",x,y,50,0,0,250,150,150)
  Outline("Come back when you've learnt to manage your finances...",x,y+35,50,0,0,250,150,150)
 EndIf
 ;breakdown
 If negStage=5 And negTim>25 And negTim<325
  Speak(2,1)
  Outline("Alright, you're obviously not comfortable about this.",x,y,50,0,0,250,150,150)
  Outline("Give it some thought and come back when you're ready...",x,y+35,50,0,0,250,150,150)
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
Next
;return to editor
If negStage=4 And charged=1 Then CopyChar(0,saver)
screen=21
End Function

;---------------------------------------------------------------
;//////////////////// 28. COURT CASES //////////////////////////
;---------------------------------------------------------------
Function CourtCase()
;get setting
Loader("Please Wait","Preparing Court Case")
negTopic=gamCourtTopic(slot,GetDate())
gamSet=3 : LoadSet()
;camera
cam=CreateCamera()
CameraViewport cam,0,0,GraphicsWidth(),GraphicsHeight()
camX#=70 : camY#=30 : camZ#=-100
PositionEntity cam,camX#,camY#,camZ#
camType=10 : camFoc=5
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
pChar(1)=gamCrew(slot,1) ;player
pChar(2)=gamCourtChar(slot,GetDate()) ;accuser
pChar(3)=fedOwner(gamStudio(slot)) ;player's lawyer
If charStudio(pChar(2))<>gamStudio(slot) And pChar(2)<>fedOwner(charStudio(pChar(2)))
 pChar(4)=fedOwner(charStudio(pChar(2))) ;accuser's lawyer
EndIf
pChar(5)=15 ;judge
;random judge cheat!
If KeyDown(57)
 Repeat
  pChar(5)=Rnd(1,no_chars) 
 Until pChar(5)<>pChar(1) And pChar(5)<>pChar(2) And pChar(5)<>pChar(3) And pChar(5)<>pChar(4)
EndIf
;set locations
pX#(1)=-45 : pY#(1)=2 : pZ#(1)=10 : pA#(1)=-15 : pAnim(1)=2
pX#(2)=50 : pY#(2)=2 : pZ#(2)=10 : pA#(2)=15 : pAnim(2)=2
pX#(3)=-65 : pY#(3)=2 : pZ#(3)=7 : pA#(3)=-40 : pAnim(3)=2
pX#(4)=70 : pY#(4)=2 : pZ#(4)=7 : pA#(4)=40 : pAnim(4)=2
pX#(5)=7 : pY#(5)=20 : pZ#(5)=127 : pA#(5)=180 : pAnim(5)=1
;LOAD MODELS
For cyc=1 To no_plays
 If pChar(cyc)>0
  ;model
  p(cyc)=LoadAnimMesh("Models/Bodies/"+textModel$(charModel(pChar(cyc)))+".3ds")
  pSeq(cyc,200)=LoadAnimSeq(p(cyc),"Models/Sequences/Standard.3ds")
  If pAnim(cyc)=1 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),1100,1130,pSeq(cyc,200)) ;sitting
  If pAnim(cyc)=2
   randy=Rnd(-1,6) 
   If (randy=2 Or randy=3) And cyc=>3 Then randy=0
   If randy=<1 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),0,30,pSeq(cyc,200)) ;standing (still)
   If randy=2 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),1780,1810,pSeq(cyc,200)) ;standing (exasperated)
   If randy=3 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),1710,1770,pSeq(cyc,200)) ;standing (explaining)
   If randy=4 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),1860,1890,pSeq(cyc,200)) ;standing (hands on hips)
   If randy=5 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),1900,1930,pSeq(cyc,200)) ;standing (clasped hands)
   If randy=6 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),1820,1850,pSeq(cyc,200)) ;standing (arms folded)
  EndIf
  ;appearance
  scaler#=0.03
  If pAnim(cyc)=2 Then scaler#=charHeight(pChar(cyc))*0.0025
  ScaleEntity p(cyc),0.35+scaler#,0.35+scaler#,0.35+scaler#
  ApplyCostume(cyc,pChar(cyc))
  pEyes(cyc)=charEyes(pChar(cyc))
  pOldEyes(cyc)=-1
  ;initiation
  PositionEntity p(cyc),pX#(cyc),pY#(cyc),pZ#(cyc)
  RotateEntity p(cyc),0,pA#(cyc),0
  Animate p(cyc),1,Rnd(0.1,0.3),pSeq(cyc,1),0
 EndIf
Next
;point light
PointEntity light,p(5)
;RESET SITUATION
negTim=-100 : negStage=0 : negVerdict=0
For count=1 To 10
 negReact(count)=0
Next
;get pay-off's
negPayOff=0
If negTopic=1 Or negTopic=2 Or negTopic=4 Or negTopic=7
 negPayOff=gamBank(slot)/10 ;standard compensation
 If negPayOff<1000 Then negPayOff=1000
EndIf
If negPayOff>0 Then negPayOff=RoundOff(negPayOff,1000)
;media issues
If negTopic=5 Or negTopic=6
 negVariable=gamCourtProject(slot,GetDate())
 its=0
 Repeat
  gamScene=Rnd(1,5)
  its=its+1
 Until (negTopic=6 And sceneState(slot,negVariable,gamScene)=>2) Or pChar(2)=sceneDirector(slot,negVariable,gamScene) Or pChar(2)=sceneWriter(slot,negVariable,gamScene) Or its>100
EndIf
;stop song & start crowd
StopChannel chTheme
LoopSound sCrowd
chAtmos=PlaySound(sCrowd)
ChannelVolume chAtmos,0.1
;frame ratings
period=1000/FPS  
time=MilliSecs()-period
;MAIN LOOP
foc=1 : oldfoc=foc : charged=0
go=0 : gotim=0 : keytim=0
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
	If KeyDown(1) Or MouseDown(1)
	 If negStage<>1 And keytim=0 Then negTim=negTim+50 : keytim=5 ;: PlaySound sMenuBrowse
	EndIf 
	If negStage=2 And negTim>550 Then go=1
	
	;SPEAKING
	For cyc=1 To no_plays
	 If pChar(cyc)>0 Then FacialExpressions(cyc)
	Next
	
	;CAMERA
	If negStage=2 And negTim>350 Then camType=10 : camFoc=negVerdict
	Camera()
	
 UpdateWorld
 Next  
 RenderWorld 1

 ;DISPLAY
 DrawImage gLogo(2),400,65
 For cyc=1 To no_plays
  pSpeaking(cyc)=0
 Next
 SetFont font(3)
 x=400 : y=520
 ;INTRO
 If negStage=0 And negTim>25 And negTim<325
  Speak(5,2)
  Outline("We're gathered to hear the case of "+charName$(pChar(2))+" versus",x,y,50,50,50,250,250,250)
  Outline(charName$(pChar(1))+". So, "+charName$(pChar(2))+", what's the story?",x,y+35,50,50,50,250,250,250)
  If negTim>50 And negReact(1)=0 Then ProduceSound(sArtReact(2),0,0.2) : negReact(1)=1
 EndIf
 ;1. SEXUAL ABUSE
 If negTopic=1
  ;statements
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,1) : g=GetGender(pChar(1))
   Outline("While i worked for "+charName$(pChar(1))+", "+Lower$(He$(g))+" abused "+Lower$(His$(g))+" position",x,y,50,50,50,250,250,250)
   Outline("by forcing me to take part in sex acts - on and off screen!",x,y+35,50,50,50,250,250,250)
   If negTim>400 And negReact(2)=0 Then ProduceSound(sPopReact(2),0,0.3) : negReact(2)=1
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(1,1) : g=GetGender(pChar(2))
   Outline("That's a complete fabrication! The footage we shot clearly",x,y,50,50,50,250,250,250)
   Outline("shows that "+Lower$(He$(g))+" participated in a tasteful production...",x,y+35,50,50,50,250,250,250)
   If negTim>725 And negReact(3)=0 Then ProduceSound(sPopReact(3),0,0.3) : negReact(3)=1
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : negTim=0
  ;verdicts
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(5,1)
   If charged=0 Then ProduceSound(sPopReact(3),0,0.2) : PlaySound sPaper : charged=1
   Outline(charName$(pChar(2))+", your sordid accusations are laughable!",x,y,50,50,50,250,250,250)
   Outline(charName$(pChar(1))+" will NOT be charged with sexual offences...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=2
   Speak(5,1)
   If charged=0 Then ProduceSound(sPopReact(2),0,0.2) : PlaySound sCash : charged=1
   Outline(charName$(pChar(1))+", i find you GUILTY of abusing your work!",x,y,50,50,50,250,250,250)
   Outline("You are ordered to pay $"+GetFigure$(negPayOff)+" in damages...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf
 ;2. UNFAIR DISMISSAL
 If negTopic=2
  ;statements
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,1) : g=GetGender(pChar(1))
   Outline(charName$(pChar(1))+" tret me like an animal while i worked for",x,y,50,50,50,250,250,250)
   Outline(Him$(g)+", and then discarded me without any compensation!",x,y+35,50,50,50,250,250,250)
   If negTim>400 And negReact(2)=0 Then ProduceSound(sPopReact(2),0,0.3) : negReact(2)=1
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(1,1) : g=GetGender(pChar(2))
   Outline(charName$(pChar(2))+" wasn't 'dismissed' - "+Lower$(He$(g))+" left of "+Lower$(His$(g))+" own accord!",x,y,50,50,50,250,250,250)
   Outline("We simply couldn't agree on a contract, so we parted ways...",x,y+35,50,50,50,250,250,250)
   If negTim>725 And negReact(3)=0 Then ProduceSound(sPopReact(3),0,0.3) : negReact(3)=1
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : negTim=0
  ;verdicts
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(5,1)
   If charged=0 Then ProduceSound(sPopReact(3),0,0.2) : PlaySound sPaper : charged=1
   Outline(charName$(pChar(2))+", it's clear to me that "+charName$(pChar(1)),x,y,50,50,50,250,250,250)
   Outline("no longer owes you a living - and neither does this court!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=2
   Speak(5,1)
   If charged=0 Then ProduceSound(sPopReact(2),0,0.2) : PlaySound sCash : charged=1
   Outline(charName$(pChar(1))+", your ruthless leadership is to blame!",x,y,50,50,50,250,250,250)
   Outline("You are ordered to pay $"+GetFigure$(negPayOff)+" in lost earnings...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf 
 ;3. HELD AGAINST WILL
 If negTopic=3
  ;statements
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,1) : g=GetGender(pChar(1))
   Outline("As a boss, "+charName$(pChar(1))+" is a vicious slave driver",x,y,50,50,50,250,250,250)
   Outline("and refuses to release me from "+Lower$(His$(g))+" monstrous regime!",x,y+35,50,50,50,250,250,250)
   If negTim>400 And negReact(2)=0 Then ProduceSound(sPopReact(2),0,0.3) : negReact(2)=1
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(1,1) : g=GetGender(pChar(2))
   Outline(charName$(pChar(2))+" is simply doing the job that "+Lower$(He$(g))+" was",x,y,50,50,50,250,250,250)
   Outline("contracted to do! "+He$(g)+"'s too lazy to honour the agreement...",x,y+35,50,50,50,250,250,250)
   If negTim>725 And negReact(3)=0 Then ProduceSound(sPopReact(3),0,0.3) : negReact(3)=1
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : negTim=0
  ;verdicts
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(5,1)
   If charged=0 Then ProduceSound(sPopReact(3),0,0.2) : PlaySound sPaper : charged=1
   Outline(charName$(pChar(2))+", you're being paid very well for",x,y,50,50,50,250,250,250)
   Outline("a job that you agreed to do. Now get back to work!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=2
   Speak(5,1)
   If charged=0
    RemoveMember(pChar(2)) : PlaySound sPaper
    ProduceSound(sPopReact(2),0,0.2) : charged=1
   EndIf
   Outline(charName$(pChar(1))+", you're not fit to be an employer!",x,y,50,50,50,250,250,250)
   Outline("I demand that "+charName$(pChar(2))+" be released from your grip...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf  
 ;4. UNPAID ROYALTIES
 If negTopic=4
  ;statements
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,1) : g=GetGender(pChar(1))
   Outline(charName$(pChar(1))+" promised me royalties in my contract,",x,y,50,50,50,250,250,250)
   Outline("but then terminated me before our project was released!",x,y+35,50,50,50,250,250,250)
   If negTim>400 And negReact(2)=0 Then ProduceSound(sPopReact(2),0,0.3) : negReact(2)=1
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(1,1) : g=GetGender(pChar(2))
   Outline("Royalties are only honoured for the duration of a contract!",x,y,50,50,50,250,250,250)
   Outline("They're not guaranteed, and weren't available in this case...",x,y+35,50,50,50,250,250,250)
   If negTim>725 And negReact(3)=0 Then ProduceSound(sPopReact(3),0,0.3) : negReact(3)=1
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : negTim=0
  ;verdicts
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(5,1)
   If charged=0 Then ProduceSound(sPopReact(3),0,0.2) : PlaySound sPaper : charged=1
   Outline(charName$(pChar(2))+", you took a gamble on royalties",x,y,50,50,50,250,250,250)
   Outline("and lost! Be satisfied with the fee that you earned...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=2
   Speak(5,1)
   If charged=0 Then ProduceSound(sPopReact(2),0,0.2) : PlaySound sCash : charged=1
   Outline(charName$(pChar(1))+", you manipulated this entire situation!",x,y,50,50,50,250,250,250)
   Outline("You are ordered to pay $"+GetFigure$(negPayOff)+" in missing royalties...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf 
 ;5. LEGITIMATE RIGHTS TO SCENE
 If negTopic=5
  ;statements
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,1) : g=GetGender(pChar(1))
   Outline("I worked on the "+textCount$(gamScene)+" scene of '"+projTitle$(slot,negVariable)+"',",x,y,50,50,50,250,250,250)
   Outline("and i demand the rights to it since i've been discarded!",x,y+35,50,50,50,250,250,250)
   If negTim>400 And negReact(2)=0 Then ProduceSound(sPopReact(2),0,0.3) : negReact(2)=1
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(1,1) : g=GetGender(pChar(2))
   Outline(charName$(pChar(2))+"'s work was delivered under MY employment!",x,y,50,50,50,250,250,250)
   Outline(He$(g)+" simply did the job that "+Lower$(He$(g))+" was paid to do..",x,y+35,50,50,50,250,250,250)
   If negTim>725 And negReact(3)=0 Then ProduceSound(sPopReact(3),0,0.3) : negReact(3)=1
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : negTim=0
  ;verdicts
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(5,1)
   If charged=0 Then ProduceSound(sPopReact(3),0,0.2) : PlaySound sPaper : charged=1
   Outline(charName$(pChar(2))+", i'm afraid you lost all rights",x,y,50,50,50,250,250,250)
   Outline("to your work when you accepted money for it!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=2
   Speak(5,1)
   If charged=0
    sceneState(slot,negVariable,gamScene)=0
    sceneDir(slot,negVariable,gamScene)=0 : sceneWri(slot,negVariable,gamScene)=0
    scenePer(slot,negVariable,gamScene)=0 : sceneAct(slot,negVariable,gamScene)=0
    ProduceSound(sPopReact(2),0,0.2) : PlaySound sPaper : charged=1
   EndIf
   Outline(charName$(pChar(1))+", you plundered "+charName$(pChar(2))+"'s skills!",x,y,50,50,50,250,250,250)
   Outline("I demand that the offending scene be removed immediately...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf 
 ;6. RANDOM RIGHTS TO SCENE
 If negTopic=6
  ;statements
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,1) : g=GetGender(pChar(1))
   Outline("The idea behind the "+textCount$(gamScene)+" scene of "+charName$(pChar(1))+"'s",x,y,50,50,50,250,250,250)
   Outline("latest project is stolen from a movie that i made!",x,y+35,50,50,50,250,250,250)
   If negTim>400 And negReact(2)=0 Then ProduceSound(sPopReact(2),0,0.3) : negReact(2)=1
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(1,1) : g=GetGender(pChar(2))
   Outline("I'm not even familiar with "+charName$(pChar(2))+"'s films!",x,y,50,50,50,250,250,250)
   Outline("All i know is that '"+projTitle$(slot,negVariable)+"' is my own work..",x,y+35,50,50,50,250,250,250)
   If negTim>725 And negReact(3)=0 Then ProduceSound(sPopReact(3),0,0.3) : negReact(3)=1
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : negTim=0
  ;verdicts
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(5,1)
   If charged=0 Then ProduceSound(sPopReact(3),0,0.2) : PlaySound sPaper : charged=1
   Outline(charName$(pChar(2))+", your movies may be similar in style",x,y,50,50,50,250,250,250)
   Outline("but i'm satisfied that no 'theft' has taken place...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=2
   Speak(5,1)
   If charged=0
    sceneState(slot,negVariable,gamScene)=0
    sceneDir(slot,negVariable,gamScene)=0 : sceneWri(slot,negVariable,gamScene)=0
    scenePer(slot,negVariable,gamScene)=0 : sceneAct(slot,negVariable,gamScene)=0
    ProduceSound(sPopReact(2),0,0.2) : PlaySound sPaper : charged=1
   EndIf
   Outline("'"+projTitle$(slot,negVariable)+"' is almost a tribute to "+charName$(pChar(2))+"!",x,y,50,50,50,250,250,250)
   Outline("I demand that the offending scene be removed immediately...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf 
 ;7. CAREER SUICIDE
 If negTopic=7
  ;statements
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,1) : g=GetGender(pChar(1))
   Outline("Since working for "+charName$(pChar(1))+", my lucrative",x,y,50,50,50,250,250,250)
   Outline("career has gone downhill and i demand compensation!",x,y+35,50,50,50,250,250,250)
   If negTim>400 And negReact(2)=0 Then ProduceSound(sPopReact(2),0,0.3) : negReact(2)=1
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(1,1) : g=GetGender(pChar(2))
   Outline(charName$(pChar(2))+" is responsible for "+Lower$(His$(g))+" own career!",x,y,50,50,50,250,250,250)
   Outline("I gave "+Him$(g)+" every opportunity to prove "+Him$(g)+"self...",x,y+35,50,50,50,250,250,250)
   If negTim>725 And negReact(3)=0 Then ProduceSound(sPopReact(3),0,0.3) : negReact(3)=1
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : negTim=0
  ;verdicts
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(5,1)
   If charged=0 Then ProduceSound(sPopReact(3),0,0.2) : PlaySound sPaper : charged=1
   Outline(charName$(pChar(2))+", you got yourself into this situation!",x,y,50,50,50,250,250,250)
   Outline("If you don't like your career, i suggest you work harder...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=2
   Speak(5,1)
   If charged=0 Then ProduceSound(sPopReact(2),0,0.2) : PlaySound sCash : charged=1
   Outline(charName$(pChar(1))+", you sabotaged "+charName$(pChar(2))+"'s career!",x,y,50,50,50,250,250,250)
   Outline("You're ordered to pay $"+GetFigure$(negPayOff)+" in compensation...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf
 ;INTERRUPT
 If negStage=1
  If negTim>25 And negTim<325
   Speak(5,1)
   Outline("OK, you can both stop bickering! I'll settle this.",x,y,50,50,50,250,250,250)
   Outline("Just give me a minute to think over the facts...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negTim>350 And negTim<650
   Speak(5,2)
   If gamResource(slot,6)>0 Then negVerdict=Rnd(0,4) Else negVerdict=Rnd(1,5)
   If negVerdict=<2 Then negVerdict=1
   If negVerdict=>3 Then negVerdict=2
   Outline("After hearing each of your statements, and reviewing",x,y,50,50,50,250,250,250)
   Outline("the evidence, this court rules in favour of...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negTim>750 And negTim<900
   Speak(negVerdict,3) : SetFont font(4)
   If negVerdict=1 And negReact(5)=0 Then ProduceSound(sPopReact(5),0,0.5) : negReact(5)=1
   If negVerdict=2 And negReact(5)=0 Then ProduceSound(sPopReact(1),0,0.5) : negReact(5)=1
   Outline("..."+charName$(pChar(negVerdict))+"!",x,y+12,50,50,50,250,Rnd(120,200),0)
  EndIf
  If negTim>925 Then negStage=2 : negTim=0 : camFoc=5
 EndIf
 ;cursor
 ;DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;restore theme
;PlaySound sMenuGo
StopChannel chAtmos
LoopSound sTheme
chTheme=PlaySound(sTheme)
ChannelVolume chTheme,1.0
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
 charPop(gamCrew(slot,1))=charPop(gamCrew(slot,1))+PursueValue(charPop(gamCrew(slot,1)),100,1)
 charRep(gamCrew(slot,1))=charRep(gamCrew(slot,1))+PursueValue(charRep(gamCrew(slot,1)),100,1)
 charHap(gamCrew(slot,1))=charHap(gamCrew(slot,1))+PursueValue(charHap(gamCrew(slot,1)),100,1)
EndIf
;effects of loss
If negVerdict=2
 charPop(gamCrew(slot,1))=charPop(gamCrew(slot,1))+PursueValue(charPop(gamCrew(slot,1)),0,1)
 charRep(gamCrew(slot,1))=charRep(gamCrew(slot,1))+PursueValue(charRep(gamCrew(slot,1)),0,0)
 charHap(gamCrew(slot,1))=charHap(gamCrew(slot,1))+PursueValue(charHap(gamCrew(slot,1)),0,0)
 gamBank(slot)=gamBank(slot)-negPayOff
EndIf
;proceed
screen=11
End Function

;**********************************************************************************
;//////////////////////////// 18. AWARD CEREMONY //////////////////////////////////
;**********************************************************************************
Function AwardCeremony(award) ;1=director, 2=writer, 3=actor, 4=film, 5=studio
;load stadium
If award=1 Then Loader("Please Wait","Awarding 'Best Director'")
If award=2 Then Loader("Please Wait","Awarding 'Best Writer'")
If award=3 Then Loader("Please Wait","Awarding 'Best Actor'")
If award=4 Then Loader("Please Wait","Awarding 'Best Film'")
If award=5 Then Loader("Please Wait","Awarding 'Best Studio'")
gamSet=26 : LoadSet()
;load atmos
optLight=4 : optAtmos=2 : optFog=2
LoadAtmos() 
;adjust camera
camType=10
camX#=80 : camY#=80 : camZ#=-50
PositionEntity cam,camX#,camY#,camZ# 
;ATTAIN CHARACTERS
;simulate entrants (from charts)
For cyc=1 To 4
 nomChar(cyc)=0
 If award=<4
  Repeat
   randy=Rnd(1,80)
   char=chartChar(slot,randy)
   namer$=chartTitle$(slot,randy)
  Until CrewMember(char,0)=0 And charStudio(char)=<4 And char<>nomChar(1) And char<>nomChar(2) And char<>nomChar(3) And char<>nomChar(4)
  nomChar(cyc)=char
  nomTitle$(cyc)=namer$
 Else
  nomChar(cyc)=fedOwner(cyc)
 EndIf 
Next
;find project for player
project=0
For count=1 To 10
 If projState(slot,count)=>2 And projState(slot,count)=<4 Then project=count
Next
If projState(slot,gamProject(slot))=>2 And projState(slot,gamProject(slot))=<4 Then project=gamProject(slot)
;nominate player?
If project>0 And gamStudio(slot)=<4 And award=<4
 randy=Rnd(1,4)
 nomTitle$(randy)=projTitle$(slot,project)
 If award=1 Then nomChar(randy)=GetStar(project,1)
 If award=2 Then nomChar(randy)=GetStar(project,2)
 If award=3 Then nomChar(randy)=GetStar(project,3)
 If award=4 Then nomChar(randy)=gamCrew(slot,1)
EndIf
;predetermine winner & speech
nomWinner=Rnd(1,4) : nomSpeech=0
Repeat
 randy=Rnd(1,3)
 If randy=1 Then nomSpeech=1
 If randy=2 And charFriend(nomChar(nomWinner))>0 Then nomSpeech=2
 If randy=3 And charEnemy(nomChar(nomWinner))>0 Then nomSpeech=3
Until nomSpeech>0
;reset characters
no_plays=2
For cyc=1 To no_plays
 pChar(cyc)=0
Next
;assign winner
pChar(1)=nomChar(nomWinner)
;assign host
Repeat
 nomHost=Rnd(1,no_chars)
Until CrewMember(nomHost,0)=0 And charStudio(nomHost)=<4 And nomHost<>nomChar(1) And nomHost<>nomChar(2) And nomHost<>nomChar(3) And nomHost<>nomChar(4)
pChar(2)=nomHost
;LOAD CHARACTERS
For cyc=1 To no_plays
 p(cyc)=LoadAnimMesh("Models/Bodies/"+textModel$(charModel(pChar(cyc)))+".3ds")
 pSeq(cyc,200)=LoadAnimSeq(p(cyc),"Models/Sequences/Standard.3ds")
 If pAnim(cyc)=2
  randy=Rnd(-1,6) 
  If randy=<1 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),1710,1770,pSeq(cyc,200)) ;standing (explaining)
  If randy=2 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),0,30,pSeq(cyc,200)) ;standing (still)
  If randy=3 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),1780,1810,pSeq(cyc,200)) ;standing (exasperated)
  If randy=4 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),1860,1890,pSeq(cyc,200)) ;standing (hands on hips)
  If randy=5 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),1900,1930,pSeq(cyc,200)) ;standing (clasped hands)
  If randy=6 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),1820,1850,pSeq(cyc,200)) ;standing (arms folded)
 EndIf
 pSeq(cyc,2)=ExtractAnimSeq(p(cyc),1860,1890,pSeq(cyc,200)) ;standing by
 scaler#=charHeight(pChar(cyc))*0.0025
 ScaleEntity p(cyc),0.36+scaler#,0.36+scaler#,0.36+scaler#
 ApplyCostume(cyc,pChar(cyc))
 pEyes(cyc)=charEyes(pChar(cyc)) : pOldEyes(cyc)=-1
 pAnim(cyc)=2 : pA#(cyc)=0
 Animate p(cyc),1,0.2,pSeq(cyc,1),0 
Next
;assign scenes
If award=4
 For count=1 To 4
  If nomChar(count)=gamCrew(slot,1)
   randy=Rnd(1,5)
   nomScene(count)=LoadImage("Projects/Career0"+slot+"/Project"+Dig$(project,10)+"/Scene0"+randy+".bmp")
  Else
   randy=Rnd(1,20)
   nomScene(count)=LoadImage("Projects/Generic/Scene"+Dig$(randy,10)+".bmp")
  EndIf
  MaskImage nomScene(count),255,0,255 
 Next 
EndIf
;reset situation
negTim=-50 : negStage=0
For count=1 To 10
 negReact(count)=0
Next
camType=10 : camFoc=2
;stop song & start crowd
If award=1
 StopChannel chTheme
 LoopSound sCrowd
 chCrowd=PlaySound(sCrowd)
 ChannelVolume chCrowd,0.5
EndIf
;frame ratings
period=1000/FPS  
time=MilliSecs()-period
;MAIN LOOP
foc=1 : oldfoc=foc : charged=0
go=0 : gotim=0 : keytim=0 : scanA#=180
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
	;If KeyDown(1) Or MouseDown(1)
	 ;If negStage<>1 And keytim=0 Then negTim=negTim+50 : keytim=5 : PlaySound sMenuBrowse
	;EndIf 
	;leave
	If negStage=2 And negTim>350 Then camType=11
	If negStage=2 And negTim>500 Then go=1
	If KeyDown(1) And gotim>50 Then go=1 
	
	;get character positions
	shower=0
	If (negStage=1 And negTim>20) Or negStage=>2 Then shower=1 : camFoc=1
	If shower=0 Then pX#(2)=-2 : pY#(2)=43 : pZ#(2)=21 : pY#(1)=-100 
	If shower=1 
	 pX#(1)=-2 : pY#(1)=43 : pZ#(1)=21
	 pX#(2)=-20 : pY#(2)=43 : pZ#(2)=10 
	 RotateEntity p(2),EntityPitch(p(2)),-20,EntityRoll(p(2))
	EndIf
	;switch animation
	If negStage=1 And negTim>20 Then Animate p(2),1,Rnd(0.1,0.3),pSeq(2,2),10
	 
	;CHARACTER CYCLE
	For cyc=1 To no_plays
	 PositionEntity p(cyc),pX#(cyc),pY#(cyc),pZ#(cyc)
	 FacialExpressions(cyc)
	Next
	
	;ATMOSPHERE
    ManageAtmos()

	;CAMERA
	Camera()
	;scan crowd
	If negStage=1
	 scanA#=scanA#+5
	 If scanA#>510 Then negStage=2 : negTim=0
	 RotateEntity cam,EntityPitch(cam),scanA#,EntityRoll(cam)
    EndIf
	
 UpdateWorld
 Next  
 RenderWorld 1

 ;DISPLAY
 ;DrawImage gLogoB,400,65
 For cyc=1 To no_plays
  pSpeaking(cyc)=0
 Next
 SetFont font(3)
 x=400 : y=520
 ;BEST DIRECTOR/WRITER/ACTOR AWARD
 If negStage=0 And (award=<3)
  If negTim>25 And negTim<325
   Speak(2,3)
   Outline("Good evening! I'm "+charName$(pChar(2))+" from "+fedName$(charStudio(pChar(2)))+",",x,y,50,50,50,250,250,250)
   If award=1 Then Outline("and i'm here to present the award for 'Best Director'...",x,y+35,50,50,50,250,250,250)
   If award=2 Then Outline("and i'm here to present the award for 'Best Writer'...",x,y+35,50,50,50,250,250,250)
   If award=3 Then Outline("and i'm here to present the award for 'Best Actor'...",x,y+35,50,50,50,250,250,250)
   If negTim>50 And negReact(1)=0 Then PlaySound sWelcome : negReact(1)=1
  EndIf
  If negTim>350 And negTim<450
   Speak(2,2)
   Outline("The nominations are:",x,y+12,50,50,50,250,250,250)
  EndIf
  ;nominations
  For cyc=1 To 4
   timey=350+(cyc*125)
   If negTim>timey And negTim<timey+100
    Speak(2,2) : DrawImage charPhoto(nomChar(cyc)),190,y+15
    OutlineStraight(charName$(nomChar(cyc))+" for '"+nomTitle$(cyc)+"'...",230,y+17,50,50,50,250,250,250)
    If negTim>timey+10 And negReact(cyc+1)=0 Then PlaySound sPopReact(Rnd(1,5)) : PlaySound sArtReact(3) : negReact(cyc+1)=1
   EndIf
  Next 
  ;winner!
  If negTim>975 And negTim<1125
   Speak(2,2)
   Outline("And the winner is...",x,y+12,50,50,50,250,250,250)
   If negTim>1025 And negReact(6)=0 Then PlaySound sArtReact(2) : negReact(6)=1
  EndIf
  If negTim>1175 And negTim<1375
   Speak(2,3) : DrawImage charPhoto(pChar(1)),190,y+15
   OutlineStraight(charName$(pChar(1))+" for '"+nomTitle$(nomWinner)+"'!",230,y+17,50,50,50,250,Rnd(130,200),0)
   If negReact(7)=0 Then PlaySound sPopReact(5) : PlaySound sArtReact(5) : negReact(7)=1
  EndIf
  If negTim>1400 Then negStage=1 : negTim=0
 EndIf
 ;BEST FILM AWARD
 If negStage=0 And award=4
  If negTim>25 And negTim<325
   Speak(2,3)
   Outline("Good evening! I'm "+charName$(pChar(2))+" from "+fedName$(charStudio(pChar(2)))+",",x,y,50,50,50,250,250,250)
   Outline("and i'm here to present the award for 'Best Film'...",x,y+35,50,50,50,250,250,250)
   If negTim>50 And negReact(1)=0 Then PlaySound sWelcome : negReact(1)=1
  EndIf
  If negTim>350 And negTim<450
   Speak(2,2)
   Outline("The nominations are:",x,y+12,50,50,50,250,250,250)
  EndIf
  ;nominations
  For cyc=1 To 4
   timey=350+(cyc*125)
   If negTim>timey And negTim<timey+100
    Speak(2,2) : DrawImage nomScene(cyc),170,y+17
    DrawImage charPhoto(nomChar(cyc)),100,y+7
    OutlineStraight("'"+nomTitle$(cyc)+"' by "+charName$(nomChar(cyc))+"...",250,y+17,50,50,50,250,250,250)
    If negTim>timey+10 And negReact(cyc+1)=0 Then PlaySound sPopReact(Rnd(1,5)) : PlaySound sArtReact(3) : negReact(cyc+1)=1
   EndIf
  Next 
  ;winner!
  If negTim>975 And negTim<1125
   Speak(2,2)
   Outline("And the winner is...",x,y+12,50,50,50,250,250,250)
   If negTim>1025 And negReact(6)=0 Then PlaySound sArtReact(2) : negReact(6)=1
  EndIf
  If negTim>1175 And negTim<1375
   Speak(2,3) : DrawImage nomScene(nomWinner),170,y+17
   DrawImage charPhoto(pChar(1)),100,y+7
   OutlineStraight("'"+nomTitle$(nomWinner)+"' by "+charName$(pChar(1))+"!",250,y+17,50,50,50,250,Rnd(130,200),0)
   If negReact(7)=0 Then PlaySound sPopReact(5) : PlaySound sArtReact(5) : negReact(7)=1
  EndIf
  If negTim>1400 Then negStage=1 : negTim=0
 EndIf
 ;BEST STUDIO AWARD
 If negStage=0 And award=5
  If negTim>25 And negTim<325
   Speak(2,3)
   Outline("Good evening! I'm "+charName$(pChar(2))+" from "+fedName$(charStudio(pChar(2)))+",",x,y,50,50,50,250,250,250)
   Outline("and i'm here to present the award for 'Best Studio'...",x,y+35,50,50,50,250,250,250)
   If negTim>50 And negReact(1)=0 Then PlaySound sWelcome : negReact(1)=1
  EndIf
  If negTim>350 And negTim<450
   Speak(2,2)
   Outline("The nominations are:",x,y+12,50,50,50,250,250,250)
  EndIf
  ;nominations
  For cyc=1 To 4
   timey=350+(cyc*125)
   If negTim>timey And negTim<timey+100
    Speak(2,2) : DrawImage gStudio(cyc),170,y+17
    DrawImage charPhoto(fedOwner(cyc)),95,y+7
    OutlineStraight(charName$(nomChar(cyc))+" for  '"+fedName$(cyc)+"'...",250,y+17,50,50,50,250,250,250)
    If negTim>timey+10 And negReact(cyc+1)=0 Then PlaySound sPopReact(Rnd(1,5)) : PlaySound sArtReact(3) : negReact(cyc+1)=1
   EndIf
  Next 
  ;winner!
  If negTim>975 And negTim<1125
   Speak(2,2)
   Outline("And the winner is...",x,y+12,50,50,50,250,250,250)
   If negTim>1025 And negReact(6)=0 Then PlaySound sArtReact(2) : negReact(6)=1
  EndIf
  If negTim>1175 And negTim<1375
   Speak(2,3) : DrawImage gStudio(nomWinner),170,y+17
   DrawImage charPhoto(pChar(1)),95,y+7
   OutlineStraight(charName$(pChar(1))+" for  '"+fedName$(nomWinner)+"'!",250,y+17,50,50,50,250,Rnd(130,200),0)
   If negReact(7)=0 Then PlaySound sPopReact(5) : PlaySound sArtReact(5) : negReact(7)=1
  EndIf
  If negTim>1400 Then negStage=1 : negTim=0
 EndIf
 ;ACCEPTANCE SPEECHES
 If negStage=2
  ;thank studio
  If nomSpeech=1 And negTim>25 And negTim<325 And award=<4
   Speak(1,3) : fed=charStudio(nomChar(nomWinner))
   Outline("This is a great honour, thank you! I'd like to thank",x,y,50,50,50,250,250,250)
   Outline(charName$(fedOwner(fed))+" and everybody else at "+fedName$(fed)+"...",x,y+35,50,50,50,250,250,250)
   If negTim>50 And negReact(8)=0 Then PlaySound sWelcome : negReact(8)=1
  EndIf
  ;thank employees
  If nomSpeech=1 And negTim>25 And negTim<325 And award=5
   Speak(1,3) : fed=charStudio(nomChar(nomWinner))
   Outline("I'm honoured to receive this award on behalf of the studio!",x,y,50,50,50,250,250,250)
   Outline("Thanks to the talented roster that made it happen...",x,y+35,50,50,50,250,250,250)
   If negTim>50 And negReact(8)=0 Then PlaySound sWelcome : negReact(8)=1
  EndIf
  ;thank friend
  If nomSpeech=2 And negTim>25 And negTim<325
   Speak(1,3) : g=GetGender(charFriend(pChar(1)))
   Outline("This is a great honour, thank you! I'd like to thank my good",x,y,50,50,50,250,250,250)
   Outline("friend, "+charName$(charFriend(pChar(1)))+", for "+Lower$(His$(g))+" inspiration and support...",x,y+35,50,50,50,250,250,250)
   If negTim>50 And negReact(8)=0 Then PlaySound sWelcome : negReact(8)=1
  EndIf
  ;taunt enemy
  If nomSpeech=3 And negTim>25 And negTim<325
   Speak(1,1) : g=GetGender(charEnemy(pChar(1)))
   Outline("Thank you! This award goes out to "+charName$(charEnemy(pChar(1)))+".",x,y,50,50,50,250,250,250)
   Outline("Proving you wrong is my greatest inspiration, bitch!",x,y+35,50,50,50,250,250,250)
   If negTim>50 And negReact(8)=0 Then PlaySound sPopReact(1) : PlaySound sArtReact(1) : negReact(8)=1
  EndIf
 EndIf
 ;cursor 
 ;DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;restore theme
PlaySound sMenuGo
Loader("Please Wait","Clearing The Stage")
If award=5
 StopChannel chCrowd
 LoopSound sTheme
 chTheme=PlaySound(sTheme)
 ChannelVolume chTheme,1.0
EndIf
;free entities	
FreeEntity world
FreeEntity cam 
FreeEntity camPivot
FreeEntity dummy
FreeEntity light
For cyc=1 To no_plays
 FreeEntity p(cyc)
Next
;remove scenes
If award=4
 For count=1 To 4
  FreeImage nomScene(count)
 Next 
EndIf
;winning effects
char=pChar(1)
charPop(char)=charPop(char)+PursueValue(charPop(char),100,0)
charRep(char)=charRep(char)+PursueValue(charRep(char),100,0)
charHap(char)=charHap(char)+PursueValue(charHap(char),100,0)
charAtt(char)=charAtt(char)+Rnd(-5,5)
;studio effects
If award=5
 For count=1 To fedSize(nomWinner)
  char=fedRoster(nomWinner,count)
  If char<>pChar(1)
   charPop(char)=charPop(char)+PursueValue(charPop(char),100,1)
   charRep(char)=charRep(char)+PursueValue(charRep(char),100,1)
   charAtt(char)=charAtt(char)+PursueValue(charAtt(char),100,1)
   charHap(char)=charHap(char)+PursueValue(charHap(char),100,1)
  EndIf
 Next
EndIf
;boost chart performance
For count=1 To 80
 If chartChar(slot,count)=pChar(1) Or (chartChar(slot,count)=gamCrew(slot,1) And CrewMember(pChar(1),slot))
  chartPop(slot,count)=chartPop(slot,count)+10
  chartValue(slot,count)=chartValue(slot,count)+10
 EndIf
Next
;clock award count
If CrewMember(pChar(1),slot) Then gamAwards(slot)=gamAwards(slot)+1
;proceed
If award=5
 SaveProgress()
 SaveChars() 
 screen=11
EndIf
End Function