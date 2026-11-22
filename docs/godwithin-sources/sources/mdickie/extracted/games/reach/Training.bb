;//////////////////////////////////////////////////////////////////////////////
;-------------------------------- REACH: TRAINING -----------------------------
;//////////////////////////////////////////////////////////////////////////////

;----------------------------------------------------------------------------
;//////////////////////// 54. TRAINING PROCESS //////////////////////////////
;----------------------------------------------------------------------------
Function Training()
;load setting
Loader("Please Wait","Preparing To Train")
chThemeVol#=0.5
ChannelVolume chTheme,chThemeVol#
ResetTextures()
world=LoadAnimMesh("World/Gym/Gym.3ds")
ExtractAnimSeq world,15,100,0 ;1
PrepareScenery()
For count=1 To 2
 EntityAlpha FindChild(world,"Net0"+count),0.5
Next
HideEntity FindChild(world,"Ball")
;camera
cam=CreateCamera()
CameraViewport cam,0,0,GraphicsWidth(),GraphicsHeight()
CameraZoom cam,1.5 
camX#=545 : camY#=50 : camZ#=50 
PositionEntity cam,camX#,camY#,camZ# 
camType=10 : camOption=1
dummy=CreatePivot()
camPivot=CreatePivot()
;atmosphere
AmbientLight 220,210,200
no_lights=1
light(1)=CreateLight(1) 
LightColor light(1),250,230,210
PositionEntity light(1),0,100,0
lightPivot=CreatePivot()
PositionEntity lightPivot,Rnd(-100,100),100,Rnd(-110,110) 
PointEntity light(1),lightPivot
;CHARACTERS
no_plays=1 : pChar(1)=gamChar
If charManager(gamChar)>0 Then no_plays=2 : pChar(2)=charManager(gamChar)
pX#(1)=505 : pY#(1)=6 : pZ#(1)=250 : pA#(1)=135
pX#(2)=pX#(1)-40 : pY#(2)=6 : pZ#(2)=250 : pA#(2)=245
For cyc=1 To no_plays
 ;load model
 pCostume(cyc)=2 : pGloves(cyc)=0 
 p(cyc)=LoadAnimMesh("Characters/Models/Model0"+GetModel(pChar(cyc))+".3ds")
 ApplyCostume(cyc)
 pEyes(cyc)=2 : pOldEyes(cyc)=-1
 ApplyBelt(cyc,0)
 If cyc=2 And charRank(gamChar)=1 And charFed(gamChar)=<3 Then ApplyBelt(cyc,charFed(gamChar))
 HideEntity FindChild(p(cyc),"Barbell")
 HideEntity FindChild(p(cyc),"Trophy") 
 ;load sequences
 pSeq(cyc,601)=LoadAnimSeq(p(cyc),"Characters/Sequences/Standard01.3ds")
 pSeq(cyc,604)=LoadAnimSeq(p(cyc),"Characters/Sequences/Standard04.3ds")
 pSeq(cyc,605)=LoadAnimSeq(p(cyc),"Characters/Sequences/Standard05.3ds")
 pSeq(cyc,606)=LoadAnimSeq(p(cyc),"Characters/Sequences/Standard06.3ds")
 If InjuryStatus(pChar(cyc))>0
  pSeq(cyc,1)=ExtractAnimSeq(p(cyc),70,110,pSeq(cyc,604)) ;injured stance
 Else
  pSeq(cyc,1)=ExtractAnimSeq(p(cyc),2020,2080,pSeq(cyc,604)) ;casual stance
 EndIf 
 pSeq(cyc,2)=ExtractAnimSeq(p(cyc),450,510,pSeq(cyc,605)) ;exhausted
 pSeq(cyc,3)=ExtractAnimSeq(p(cyc),1730,1760,pSeq(cyc,601)) ;prepare (early)
 pSeq(cyc,4)=ExtractAnimSeq(p(cyc),10,40,pSeq(cyc,601)) ;prepare (imminent)
 pSeq(cyc,5)=ExtractAnimSeq(p(cyc),660,700,pSeq(cyc,605)) ;prepare (weightlifting)
 pSeq(cyc,6)=ExtractAnimSeq(p(cyc),10,40,pSeq(cyc,601)) ;trainer encouragement
 pSeq(cyc,11)=ExtractAnimSeq(p(cyc),590,650,pSeq(cyc,605)) ;power exercise
 pSeq(cyc,12)=ExtractAnimSeq(p(cyc),2240,2385,pSeq(cyc,601)) ;reach exercise
 pSeq(cyc,13)=ExtractAnimSeq(p(cyc),520,579,pSeq(cyc,605)) ;dexterity exercise
 pSeq(cyc,14)=ExtractAnimSeq(p(cyc),2110,2230,pSeq(cyc,601)) ;agility exercise
 pSeq(cyc,15)=ExtractAnimSeq(p(cyc),725,785,pSeq(cyc,605)) ;stamina exercise
 pSeq(cyc,16)=ExtractAnimSeq(p(cyc),70,210,pSeq(cyc,606)) ;toughness exercise
 Animate p(cyc),1,Rnd#(0.1,0.3),pSeq(cyc,1),0
 If cyc=1 And charHealth(gamChar)<25 And InjuryStatus(gamChar)=0 Then Animate p(cyc),1,Rnd#(0.1,0.3),pSeq(cyc,2),0
 ;orientation
 PositionEntity p(cyc),pX#(cyc),pY#(cyc),pZ#(cyc)
 RotateEntity p(cyc),0,pA#(cyc),0  
 scaler#=0.055+(GetPercent#(charHeight(pChar(cyc)),24)/10000)
 ScaleEntity p(cyc),scaler#,scaler#,scaler# 
 ;shadows
 LoadShadows(cyc)
Next
;restore textures
RestoreTextures()
;point camera at camfoc
camType=10 : camFoc=no_plays
camPivX#=pX#(camFoc) : camPivY#=pY#(camFoc)+30 : camPivZ#=pZ#(camFoc)
PositionEntity camPivot,camPivX#,camPivY#,camPivZ#
;reset status
trainCourse=0 : trainAnim#=0
trainInput=0 : trainCPU=3 : trainScore=0
matchClock=0 : matchSecs=30
trainStage=1 : trainTim=0 : negTim=0
If no_plays=2 Or charHealth(gamChar)<25 Or InjuryStatus(gamChar)>0 Then trainStage=0
;frame rating
timer=CreateTimer(60)
;MAIN LOOP
foc=8 : oldfoc=foc : charged=0
go=0 : gotim=-20 : keytim=20
While go=0

 Cls
 frames=WaitTimer(timer)
 For framer=1 To frames
	
	;timers
	keytim=keytim-1
	If keytim<1 Then keytim=0 
	flashTim=flashTim+1
	If flashTim>30 Then flashTim=0   
	trainSoundTim=trainSoundTim-1 
	If trainSoundTim<0 Then trainSoundTim=0 
	
    ;MENU
    cyc=1
    gotim=gotim+1
    If gotim>50 Then trainTim=trainTim+1
    If trainStage=1 Then camFoc=0
	If trainStage=1 And trainTim>50 And keytim=0
	 ;highlight option
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : PlaySound sMenuSelect : keytim=6
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : PlaySound sMenuSelect : keytim=6  
	 If foc<1 Then foc=8
	 If foc>8 Then foc=1
	 ;activate session
	 If KeyDown(28) Or ButtonPressed() Or MouseDown(1)
	  If foc=>1 And foc=<6
	   PlaySound sMenuGo : keytim=10
	   If optTrainLevel=0 Then matchSecs=15 Else matchSecs=30
	   trainCourse=foc : trainAnim#=0
	   trainStage=2 : trainTim=0
	   trainScore=0 : trainCPU=Rnd(1,7)
	   PositionEntity p(cyc),pX#(cyc),pY#(cyc),pZ#(cyc)
	   RotateEntity p(cyc),0,pA#(cyc),0 
	   If trainCourse=1
	    ShowEntity FindChild(p(cyc),"Barbell")
	   Else
	    HideEntity FindChild(p(cyc),"Barbell")
	   EndIf
	   If trainCourse=2 
	    ShowEntity FindChild(world,"Bag") : HideEntity FindChild(world,"Ball")
	    PositionEntity FindChild(world,"Bracket"),EntityX(FindChild(world,"Bracket"),1),56,EntityZ(FindChild(world,"Bracket"),1)
	    RotateEntity p(cyc),0,270,0 
	   EndIf
	   If trainCourse=3
	    HideEntity FindChild(world,"Bag") : ShowEntity FindChild(world,"Ball")
	    PositionEntity FindChild(world,"Bracket"),EntityX(FindChild(world,"Bracket"),1),44,EntityZ(FindChild(world,"Bracket"),1)
	    PositionEntity p(cyc),pX#(cyc)+12,pY#(cyc),pZ#(cyc)
	    RotateEntity p(cyc),0,270,0 
	   EndIf
	   If trainCourse=1 Then Animate p(cyc),1,0.2,pSeq(cyc,5),30
	   If trainCourse<>1 Then Animate p(cyc),1,0.1,pSeq(cyc,3),50
	   ResetOldValues(gamChar)
	  EndIf
	  If foc=7 Then PlaySound sMenuGo : keytim=10 : go=2
	  If foc=8 Then PlaySound sMenuBack : keytim=10 : go=-1 
	 EndIf
	 ;leave
	 If KeyDown(1) Then PlaySound sMenuBack : keytim=10 : go=-1
	EndIf

	;TRAINING PROCESS
	If trainStage=2
	 camFoc=1
	 ;preparatory animation 
	 If trainTim=150 And trainCourse<>1 Then Animate p(cyc),1,0.1,pSeq(cyc,4),50
	 If trainTim=230 Then Animate p(cyc),0,0.5,pSeq(cyc,10+trainCourse),20 
	 If trainTim=250
	  PlaySound sWhistle
	  If no_plays=2 Then Animate p(2),1,0.3,pSeq(2,6),20
	 EndIf
	 If trainTim>250
	  ;get input
	  trainOldInput=trainInput
	  If CommandsPressed()=<1
	   If KeyDown(keyUpperLeft) Or JoyDown(buttUpperLeft) Then trainInput=1
       If KeyDown(keyUpperRight) Or JoyDown(buttUpperRight) Then trainInput=2
       If KeyDown(keyLowerLeft) Or JoyDown(buttLowerLeft) Then trainInput=3
       If KeyDown(keyLowerRight) Or JoyDown(buttLowerRight) Then trainInput=4
       If KeyDown(keySwitch) Or JoyDown(buttSwitch) Then trainInput=5
       If KeyDown(keyTaunt) Or JoyDown(buttTaunt) Then trainInput=6
      EndIf
      ;translate input
      If optTrainLevel=<1 Then trainScore=trainScore-7
      If optTrainLevel=2 Then trainScore=trainScore-10
      If optTrainLevel=3 Then trainScore=trainScore-13
      If trainScore>5000 Then trainScore=trainScore-1
	  If trainScore>10000 Then trainScore=trainScore-1
	  If trainScore>15000 Then trainScore=trainScore-1 
	  randy=Rnd(0,20)
	  If randy=0 Then trainCPU=Rnd(1,7)
	  randy=Rnd(0,trainCPU)
      If (optTrainLevel>0 And trainInput<>trainOldInput) Or (randy=0 And optTrainLevel=0)
       trainScore=trainScore+100
       If charManager(gamChar)>0 Then trainScore=trainScore+((charTraining(charManager(gamChar))-25)/4)
       If gamVariable=3 Then trainScore=trainScore+20
      EndIf
      If trainScore<0 Then trainScore=0 
      If trainScore>20000 Then trainScore=20000
	  ;update animation 
	  progress#=GetPercent#(trainScore,trainTim*5)
	  If optTrainLevel=0 Then progress#=GetPercent#(trainScore/2,trainTim)
	  speeder#=0.5+PercentOf#(1.5,progress#) 
	  If speeder#>3.0 Then speeder#=3.0
	  trainGruntTim#=trainGruntTim#+speeder#
	  If trainCourse=1 Then speeder#=speeder#/4
	  If trainCourse=3 Then speeder#=speeder#-(speeder#/4)
	  If trainCourse=5 Then speeder#=speeder#/2
	  If trainCourse=6 Then speeder#=speeder#-(speeder#/4)
	  trainAnim#=trainAnim#+speeder#
	  SetAnimTime p(cyc),trainAnim#,pSeq(cyc,10+trainCourse)
	  ;sound effects
	  If trainSoundTim=0
	   If trainCourse=2
	    If (Int(AnimTime(p(cyc)))=>39 And Int(AnimTime(p(cyc)))=<41) Or (Int(AnimTime(p(cyc)))=>99 And Int(AnimTime(p(cyc)))=<101)
	     ProduceSound(0,sImpact(Rnd(5,8)),22050,0.5)
	     Animate world,3,0.5,1,15
	     trainSoundTim=10
	    EndIf
	   EndIf
	   If trainCourse=3
	    If (Int(AnimTime(p(cyc)))=>17 And Int(AnimTime(p(cyc)))=<19) Or (Int(AnimTime(p(cyc)))=>43 And Int(AnimTime(p(cyc)))=<45)
	     ProduceSound(0,sImpact(Rnd(5,8)),22050,0.3)
	     Animate world,3,1.0,1,5
	     trainSoundTim=10
	    EndIf
	   EndIf
	   If trainCourse=4
	    If (Int(AnimTime(p(cyc)))=>29 And Int(AnimTime(p(cyc)))=<31) Or (Int(AnimTime(p(cyc)))=>89 And Int(AnimTime(p(cyc)))=<91)
	     ProduceSound(0,sStep(Rnd(3,4)),22050,0.5)
	     trainSoundTim=10
	    EndIf
	   EndIf
	   If trainCourse=5
	    If (Int(AnimTime(p(cyc)))=>14 And Int(AnimTime(p(cyc)))=<16) Or (Int(AnimTime(p(cyc)))=>44 And Int(AnimTime(p(cyc)))=<46)
	     ProduceSound(0,sStep(Rnd(3,4)),22050,Rnd(0.25,0.75))
	     trainSoundTim=10
	    EndIf
	   EndIf
	   If trainCourse=6
	    If (Int(AnimTime(p(cyc)))=>19 And Int(AnimTime(p(cyc)))=<21) Or (Int(AnimTime(p(cyc)))=>89 And Int(AnimTime(p(cyc)))=<91)
	     ProduceSound(0,sImpact(Rnd(1,4)),22050,0.3)
	     trainSoundTim=10 : trainGruntTim#=999
	    EndIf
	   EndIf
	  EndIf
	  If trainGruntTim#>300 Then ProduceSound(0,sPain(Rnd(1,8)),GetVoice(cyc),Rnd(0.0,0.5)) : trainGruntTim#=0
	  ;clock
	  matchClock=matchClock-1
      If matchClock<0 Then matchSecs=matchSecs-1 : matchClock=59
      ;end session
      If matchSecs=<0 Or KeyDown(1)
       PlaySound sWhistle 
       matchSecs=0 : matchClock=0
       trainStage=3 : trainTim=0
       foc=1 : keytim=20 : gotim=0
       If KeyDown(1) Then trainScore=0
       If trainCourse=1 Then Animate p(cyc),1,0.2,pSeq(cyc,5),30
       If trainCourse<>1 Then Animate p(cyc),1,Rnd#(0.05,0.2),pSeq(cyc,2),30
       If trainCourse=2 Then RotateEntity p(cyc),0,255,0
       If trainCourse=3 Then RotateEntity p(cyc),0,240,0
       If no_plays=2 Then Animate p(2),1,Rnd#(0.05,0.2),pSeq(2,1),30
       TrainingEffects(gamChar)
       ;If (trainResult>1 And charManager(gamChar)=0) Or trainResult>2
        ;If optTrainLevel<2 Then optTrainLevel=optTrainLevel+1  
       ;EndIf 
      EndIf 
     EndIf
    EndIf

    ;AFTERMATH
    If trainStage=3
     camFoc=1
     ;alter stats
     AlterStats(gamChar)
     ;speed up
	 If gotim>50 And keytim>4 And foc=<8
	  If KeyDown(1) Or KeyDown(28) Or ButtonPressed() Or MouseDown(1) Then keytim=4 
	 EndIf
	 ;proceed
	 If foc=9 
	  FindWeightChanges(gamChar)
	  trainStage=1 : foc=8 : keytim=30 : gotim=0
	  If no_plays=2 Or charHealth(gamChar)<25 Then trainStage=4 : trainTim=0 : negTim=0
	 EndIf
    EndIf

    ;PROMOS
	If trainStage=0 Or trainStage=4
	 If gotim>50 Or trainStage>0 Then negTim=negTim+1
	 ;speed-ups
     If gotim>50 And keytim=0
	  If KeyDown(1) Or KeyDown(28) Or ButtonPressed() Or MouseDown(1) Then negTim=negTim+100 : keytim=10 ;: PlaySound sMenuBrowse
	 EndIf
	EndIf
 	
	;CHARACTER MANAGEMENT
	For cyc=1 To no_plays
	 ;facial expressions
	 If trainStage=2 And trainTim>250
	  pEyes(cyc)=1
	  If trainScore=>5000 Then pEyes(cyc)=2
	  If trainScore=>10000 Then pEyes(cyc)=3
	  pSpeaking(cyc)=1 
	 EndIf
	 FacialExpressions(cyc)
	 ;shadows
	 For limb=1 To 50
      If pShadow(cyc,limb)>0
       RotateEntity pShadow(cyc,limb),90,EntityYaw(pLimb(cyc,limb),1),0
       PositionEntity pShadow(cyc,limb),EntityX(pLimb(cyc,limb),1),pY#(cyc)+0.4,EntityZ(pLimb(cyc,limb),1)
      EndIf
     Next
	Next
	
	;CAMERA
	Camera()
	;theme volume
	targetVol#=0.5
	If trainStage=2 Then targetVol#=0.0
	If chThemeVol#>targetVol# Then chThemeVol#=chThemeVol#-0.001
	If chThemeVol#<targetVol# Then chThemeVol#=chThemeVol#+0.01 
	ChannelVolume chTheme,chThemeVol# 
	
 UpdateWorld
 Next 
 ;look at trainee
 If no_plays=2
  If (trainStage=<1 And trainCourse=0) Or (trainStage=2 And trainTim<250) Then PointHead(1,FindChild(p(2),"Head"))
  If trainCourse=3 And trainStage=2 And trainTim<250 Then PointHead(1,FindChild(world,"Ball"))
  PointHead(2,FindChild(p(1),"Head"))
 EndIf 

 RenderWorld 1

 ;DISPLAY
 DrawImage gLogo(2),rX#(400),rY#(65)
 If trainStage=3 Then HighlightStats(gamChar)
 DrawProfile(gamChar,-1,-1,0)
 ;reset expressions
 For cyc=1 To no_plays
  pSpeaking(cyc)=0
 Next
 ;PRE-EXERCISE PROMOS
 SetFont font(5)
 If GraphicsWidth()=>1024 Then SetFont font(6) 
 If trainStage=0 And no_plays=2
  camFoc=2 : camType=10
  ;too old to train
  If charPeaked(gamChar)>0
   If negTim>50 And negTim<650
    Speak(2,0,3)
    Outline("Sorry, "+charName$(gamChar)+", but you're too old to train!",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("I suspect you'd be wasting your energy for nothing...",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
   If negTim>700 Then trainStage=1 : trainTim=0 : negTim=0 : keytim=30
  EndIf
  ;enough for 3 sessions
  If charHealth(gamChar)>75 And charPeaked(gamChar)=0
   If negTim>50 And negTim<650
    Speak(2,0,3)
    Outline("You're in such good shape we can go nuts today,",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline(charName$(gamChar)+"! What would you like to work on?",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
   If negTim>700 Then trainStage=1 : trainTim=0 : negTim=0 : keytim=30
  EndIf
  ;enough for 2 sessions
  If charHealth(gamChar)=>50 And charHealth(gamChar)=<75 And charPeaked(gamChar)=0
   If negTim>50 And negTim<650
    Speak(2,0,3)
    Outline("You're good for a couple of training sessions,",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline(charName$(gamChar)+". What would you like to work on?",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
   If negTim>700 Then trainStage=1 : trainTim=0 : negTim=0 : keytim=30
  EndIf
  ;enough for 1 session
  If charHealth(gamChar)=>25 And charHealth(gamChar)<50 And charPeaked(gamChar)=0 
   If negTim>50 And negTim<650
    Speak(2,0,2)
    Outline("You can just about manage ONE training session,",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline(charName$(gamChar)+"! What would you like to work on?",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
   If negTim>700 Then trainStage=1 : trainTim=0 : negTim=0 : keytim=30
  EndIf
  ;too tired to train
  If charHealth(gamChar)<25 And InjuryStatus(gamChar)=0 And charPeaked(gamChar)=0
   If negTim>50 And negTim<650
    Speak(2,0,3)
    Outline("Sorry, "+charName$(gamChar)+", but you're too tired",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("to train! Just take it easy for a while...",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
   If negTim>700 Then go=1
  EndIf
  ;can't train when injured
  If InjuryStatus(gamChar)>0 And charPeaked(gamChar)=0
   If negTim>50 And negTim<650
    Speak(2,0,3)
    Outline("Sorry, "+charName$(gamChar)+", but you can't train",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("while injured! Give yourself a chance to heal...",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
   If negTim>700 Then go=1
  EndIf
 EndIf
 ;solo player stops self
 If trainStage=0 And no_plays=1
  camFoc=1 : camType=10
  If negTim>50 And negTim<650 And charHealth(gamChar)<25 And InjuryStatus(gamChar)=0
   Speak(1,0,3)
   Outline("Damn, I'm too tired to do anything today!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("I better take it easy until next week...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>50 And negTim<650 And InjuryStatus(gamChar)>0
   Speak(1,0,3)
   Outline("Damn, I can't do anything while I'm injured!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("I'll have to take it easy until I've recovered...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>700 Then go=1
 EndIf
 ;OPTIONS
 If trainStage=1 And trainTim>50
  x=400 : y=170
  DrawOption(1,rX#(x),rY#(y),"POWER","")
  DrawOption(2,rX#(x),rY#(y+35),"REACH","")
  DrawOption(3,rX#(x),rY#(y+70),"DEXTERITY","")
  DrawOption(4,rX#(x),rY#(y+110),"AGILITY","")
  DrawOption(5,rX#(x),rY#(y+145),"STAMINA","") 
  DrawOption(6,rX#(x),rY#(y+180),"TOUGHNESS","")
  DrawOption(7,rX#(x),rY#(y+220),"SPARRING","")
  DrawOption(8,rX#(x),rY#(550),"<<< EXIT <<<","")  
 EndIf
 ;TRAINING DISPLAY
 If (trainStage=2 And trainTim>20) Or (trainStage=3 And foc=<8)
  ;clock
  DrawImage gClock,rX#(70),rY#(565)
  message=0
  If trainStage=2 And trainTim<250 Then message=1
  If trainStage=2 And trainTim=>250 And trainTim=<325 Then message=2
  If trainStage=3 And gotim=>0 And gotim=<100 Then message=3
  If message=0
   SetFont font(5)
   Outline(Dig$(matchSecs,10),rX#(70)-11,rY#(565)-5,0,0,0,255,255,255)
   SetFont font(2)
   Outline(":"+Dig$(matchClock,10),rX#(70)+16,rY#(565),0,0,0,255,255,255)
  EndIf
  If message=1
   SetFont font(3)
   Outline("GET",rX#(70),rY#(565)-15,0,0,0,255,Rnd(175,250),130)
   Outline("READY...",rX#(70),rY#(565)+5,0,0,0,255,Rnd(175,250),130)
  EndIf
  If message=2
   SetFont font(5)
   Outline("GO!",rX#(70),rY#(565)-5,0,0,0,50,Rnd(175,250),0)
  EndIf
  If message=3
   SetFont font(5)
   Outline("STOP!",rX#(70),rY#(565)-5,0,0,0,Rnd(175,250),0,0)
  EndIf
  ;meter
  x=140 : y=570
  Color 200,0,0 : Rect rX#(x),rY#(y)-15,rX#(600),30,1
  Color 100,0,0 : Rect rX#(x)+1,rY#(y)-14,rX#(600)-2,28,0 
  Color 0,255,0 : Rect rX#(x),rY#(y)-15,rX#(Float#(trainScore)/33.34),30,1
  Color 0,150,0 : Rect rX#(x)+1,rY#(y)-14,rX#(Float#(trainScore)/33.34)-1,28,0  
  Color 0,0,0 : Rect rX#(x),rY#(y)-15,rX#(600),30,0
  ;indicator lines
  SetFont font(2)
  If trainScore=>5000 Then Color 255,250,100 Else Color 200,100,100
  Outline("LEVEL 1",rX#(x+150),rY#(y)-30,0,0,0,ColorRed(),ColorGreen(),ColorBlue())
  Line rX#(x+150),rY#(y)-18,rX#(x+150),rY#(y)+18
  Color 0,0,0 : Rect rX#(x+150)-1,rY#(y)-19,3,38,0
  If trainScore=>10000 Then Color 255,250,100 Else Color 200,100,100 
  Outline("LEVEL 2",rX#(x+300),rY#(y)-30,0,0,0,ColorRed(),ColorGreen(),ColorBlue()) 
  Line rX#(x+300),rY#(y)-18,rX#(x+300),rY#(y)+18 
  Color 0,0,0 : Rect rX#(x+300)-1,rY#(y)-19,3,38,0
  If trainScore=>15000 Then Color 255,250,100 Else Color 200,100,100
  Outline("LEVEL 3",rX#(x+450),rY#(y)-30,0,0,0,ColorRed(),ColorGreen(),ColorBlue())
  Line rX#(x+450),rY#(y)-18,rX#(x+450),rY#(y)+18
  Color 0,0,0 : Rect rX#(x+450)-1,rY#(y)-19,3,38,0
  ;advice
  If message=1 And flashTim=<20
   SetFont font(3)
   If optTrainLevel=0 Then Outline("AUTOMATIC TRAINING MODE! YOUR INPUT WILL NOT COUNT...",rX#(x+300),rY#(y),0,0,50,200,200,255)
   If optTrainLevel>0 Then Outline("PRESS ANY TWO COMMANDS ALTERNATELY TO FILL THE METER!",rX#(x+300),rY#(y),0,0,50,200,200,255)
  EndIf
 EndIf
 ;POST-EXERCISE PROMOS
 SetFont font(5)
 If GraphicsWidth()=>1024 Then SetFont font(6)
 If trainStage=4 And no_plays=2
  camFoc=2 : camType=10
  ;failed
  If trainResult=0
   If negTim>50 And negTim<650 
    Speak(2,0,1)
    Outline("What the hell was that, "+charName$(gamChar)+"?!",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("We haven't made any progress here at all...",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
   If negTim>700 Then trainStage=1 : trainTim=0 : negTim=0 : keytim=30
  EndIf 
  ;progress
  If trainResult>0
   If negTim>50 And negTim<650 
    If trainResult=1 Then intro$="Good job, "+charName$(gamChar)+"." : mood=2
    If trainResult=2 Then intro$="Nice work, "+charName$(gamChar)+"!" : mood=3
    If trainResult=3 Then intro$="Amazing stuff, "+charName$(gamChar)+"!" : mood=3
    Speak(2,0,mood)
    If trainProgress=0
     Outline(intro$+" Unfortunately, it doesn't",rX#(400),rY#(520),50,50,50,250,250,250)
     If trainCourse=1 Then Outline("seem to have had any effect on your punching power...",rX#(400),rY#(560),50,50,50,250,250,250)
     If trainCourse=2 Then Outline("seem to have improved the range of your punches...",rX#(400),rY#(560),50,50,50,250,250,250)
     If trainCourse=3 Then Outline("seem to have had any effect on your hand speed...",rX#(400),rY#(560),50,50,50,250,250,250)
     If trainCourse=4 Then Outline("seem to have increased your movement speed...",rX#(400),rY#(560),50,50,50,250,250,250)
     If trainCourse=5 Then Outline("seem to have improved your level of fitness...",rX#(400),rY#(560),50,50,50,250,250,250)
     If trainCourse=6 Then Outline("seem to have had any effect on your toughness...",rX#(400),rY#(560),50,50,50,250,250,250)
    EndIf
    If trainProgress>0
     Outline(intro$+" We've managed",rX#(400),rY#(520),50,50,50,250,250,250)
     If trainCourse=1 Then Outline("to increase your punching power to "+charPower(gamChar)+"%...",rX#(400),rY#(560),50,50,50,250,250,250)
     If trainCourse=2 Then Outline("to get the range of your punches up to "+charReach(gamChar)+"%...",rX#(400),rY#(560),50,50,50,250,250,250)
     If trainCourse=3 Then Outline("to increase your hand speed to "+charDexterity(gamChar)+"%...",rX#(400),rY#(560),50,50,50,250,250,250)
     If trainCourse=4 Then Outline("to get your movement speed up to "+charAgility(gamChar)+"%...",rX#(400),rY#(560),50,50,50,250,250,250)
     If trainCourse=5 Then Outline("to get your fitness level up to "+charStamina(gamChar)+"%...",rX#(400),rY#(560),50,50,50,250,250,250)
     If trainCourse=6 Then Outline("to increase your toughness to "+charToughness(gamChar)+"%...",rX#(400),rY#(560),50,50,50,250,250,250)
    EndIf
   EndIf
   If negTim>700 Then trainStage=1 : trainTim=0 : negTim=0 : keytim=30
  EndIf
  ;find advice
  If trainStage=<1
   If gamSchedule(gamDate+1)>0 And charHealth(gamChar)=<50 Then trainStage=4 : negTim=0 : trainResult=-3
   If gamSchedule(gamDate)>0 And charHealth(gamChar)=<75 Then trainStage=4 : negTim=0 : trainResult=-2
   If charHealth(gamChar)<25 Then trainStage=4 : negTim=0 : trainResult=-1
  EndIf
  ;warn about forthcoming match
  If trainResult=-3
   If negTim>50 And negTim<650 
    Speak(2,0,3)
    Outline("Remember you've got a fight next week! We should",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("probably wrap this up and preserve your energy...",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
   If negTim>700 Then trainStage=1 : trainTim=0 : negTim=0 : keytim=30
  EndIf
  ;warn about match today!
  If trainResult=-2
   If negTim>50 And negTim<650 
    Speak(2,0,3)
    Outline("Remember you've got a fight today! We should",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("probably wrap this up and preserve your health...",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
   If negTim>700 Then trainStage=1 : trainTim=0 : negTim=0 : keytim=30
  EndIf
  ;advise stopping
  If trainResult=-1
   If negTim>50 And negTim<650 
    Speak(2,0,3)
    Outline("Alright, you're looking pretty tired",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("so I think that's enough for one day...",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
   If negTim>700 Then go=1
  EndIf
 EndIf
 ;solo player stops self
 If trainStage=4 And no_plays=1
  camFoc=1 : camType=10
  If negTim>50 And negTim<650 
   Speak(1,0,3)
   Outline("Damn, I'm exhausted after that!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("I think it's time I called it a day...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>700 Then go=1
 EndIf
 ;cursor
 If foc<>oldfoc And trainStage<>3 Then PlaySound sMenuSelect 
 oldfoc=foc 
 DrawImage gCursor,MouseX(),MouseY()
 ;mask shaky start
 If gotim<0 Then Loader("Please Wait","Preparing To Train")

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;restore sound 
chThemeVol#=1.0
ChannelVolume chTheme,chThemeVol#	
FreeTimer timer
;free entities
FreeEntity world
FreeEntity cam 
FreeEntity camPivot
FreeEntity dummy
FreeEntity light(1)
FreeEntity lightPivot
;remove characters
For cyc=1 To no_plays
 FreeEntity p(cyc)
 For limb=1 To 50
  If pShadow(cyc,limb)>0
   FreeEntity pShadow(cyc,limb)
  EndIf
 Next
Next
;proceed
screen=20
;sparring session
If go=2
 For cyc=1 To optPlayLim
  pChar(cyc)=0
  pControl(cyc)=0
 Next
 no_plays=2+optReferee
 pChar(1)=gamChar : pControl(1)=3
 pChar(2)=charManager(gamChar)
 If pChar(2)=0
  Repeat
   pChar(2)=Rnd(1,no_chars)
  Until charFed(pChar(2))=<3 And pChar(2)<>pChar(1) And InjuryStatus(pChar(2))=0
 EndIf
 If optReferee>0
  Repeat
   pChar(3)=Rnd(1,no_chars)
  Until charFed(pChar(3))=<4 And charFed(pChar(3))<>charFed(gamChar) And pChar(3)<>charManager(pChar(1)) And pChar(3)<>charManager(pChar(2)) And InjuryStatus(pChar(3))=0
 EndIf
 matchPreset=5 : GetMatch() : matchRounds=1
 arenaPreset=1 : arenaAttendance=0
 If optFog>0 Then arenaAtmos=3 Else arenaAtmos=0
 arenaRopes=0 : arenaPads=4
 arenaCanvas=4 : arenaApron=1
 arenaMatting=3
 screen=50 : screenAgenda=10
EndIf
End Function

;--------------------------------------------------------------
;////////////////// RELATED FUNCTIONS /////////////////////////
;--------------------------------------------------------------

;TRAINING EFFECTS
Function TrainingEffects(char)
 ;reset new values
 ResetNewValues(char)
 ;exhaust health
 charNewHealth(char)=charNewHealth(char)-25
 ;translate score
 trainResult=0
 If trainScore=>5000 Then trainResult=1
 If trainScore=>10000 Then trainResult=2
 If trainScore=>15000 Then trainResult=3
 ;negative effect
 If trainResult=0
  If trainCourse=1 Then charNewPower(char)=charNewPower(char)-Rnd(0,1)
  If trainCourse=2 Then charNewReach(char)=charNewReach(char)-Rnd(0,1)
  If trainCourse=3 Then charNewDexterity(char)=charNewDexterity(char)-Rnd(0,1)
  If trainCourse=4 Then charNewAgility(char)=charNewAgility(char)-Rnd(0,1)
  If trainCourse=5 Then charNewStamina(char)=charNewStamina(char)-Rnd(0,1)
  If trainCourse=6 Then charNewToughness(char)=charNewToughness(char)-Rnd(0,1)
 EndIf
 ;positive effect
 If trainResult>0
  trainProgress=Rnd(0,trainResult)
  If trainProgress>0
   If trainCourse=1 ;power
    charNewPower(char)=charNewPower(char)+PursueValue(charPower(char),100,trainProgress)
    randy=Rnd(1,4)
    If randy=1 Then charNewReach(char)=charNewReach(char)-Rnd(0,1)
    If randy=2 Then charNewDexterity(char)=charNewDexterity(char)-Rnd(0,1)
    If randy=3 Then charNewAgility(char)=charNewAgility(char)-Rnd(0,1)
    If randy=4 Then charNewStamina(char)=charNewStamina(char)-Rnd(0,1)
    If charPower(char)=>99 Then trainProgress=0
   EndIf
   If trainCourse=2 ;reach
    charNewReach(char)=charNewReach(char)+PursueValue(charReach(char),100,trainProgress)
    randy=Rnd(1,2)
    If randy=1 Then charNewPower(char)=charNewPower(char)-Rnd(0,1)
    If randy=2 Then charNewDexterity(char)=charNewDexterity(char)-Rnd(0,1)
    If charReach(char)=>99 Then trainProgress=0
   EndIf
   If trainCourse=3 ;dexterity
    charNewDexterity(char)=charNewDexterity(char)+PursueValue(charDexterity(char),100,trainProgress)
    randy=Rnd(1,2)
    If randy=1 Then charNewPower(char)=charNewPower(char)-Rnd(0,1)
    If randy=2 Then charNewReach(char)=charNewReach(char)-Rnd(0,1)
    If charDexterity(char)=>99 Then trainProgress=0
   EndIf
   If trainCourse=4 ;agility
    charNewAgility(char)=charNewAgility(char)+PursueValue(charAgility(char),100,trainProgress)
    randy=Rnd(1,2)
    If randy=1 Then charNewPower(char)=charNewPower(char)-Rnd(0,1)
    If randy=2 Then charNewToughness(char)=charNewToughness(char)-Rnd(0,1)
    If charAgility(char)=>99 Then trainProgress=0
   EndIf
   If trainCourse=5 ;stamina
    charNewStamina(char)=charNewStamina(char)+PursueValue(charStamina(char),100,trainProgress)
    randy=Rnd(1,2)
    If randy=1 Then charNewPower(char)=charNewPower(char)-Rnd(0,1)
    If randy=2 Then charNewToughness(char)=charNewToughness(char)-Rnd(0,1)
    If charStamina(char)=>99 Then trainProgress=0
   EndIf
   If trainCourse=6 ;toughness
    charNewToughness(char)=charNewToughness(char)+PursueValue(charToughness(char),100,trainProgress)
    randy=Rnd(1,2)
    If randy=1 Then charNewAgility(char)=charNewAgility(char)-Rnd(0,1)
    If randy=2 Then charNewStamina(char)=charNewStamina(char)-Rnd(0,1)
    If charToughness(char)=>99 Then trainProgress=0
   EndIf
  EndIf
 EndIf
 ;check changes
 CheckNewValues(char)
End Function

;COUNT COMMANDS PRESSED
Function CommandsPressed()
 value=0
 If KeyDown(keyUpperLeft) Or JoyDown(buttUpperLeft) Then value=value+1
 If KeyDown(keyUpperRight) Or JoyDown(buttUpperRight) Then value=value+1
 If KeyDown(keyLowerLeft) Or JoyDown(buttLowerLeft) Then value=value+1
 If KeyDown(keyLowerRight) Or JoyDown(buttLowerRight) Then value=value+1
 If KeyDown(keySwitch) Or JoyDown(buttSwitch) Then value=value+1
 If KeyDown(keyTaunt) Or JoyDown(buttTaunt) Then value=value+1
 Return value
End Function