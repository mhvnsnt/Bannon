;//////////////////////////////////////////////////////////////////////////////
;----------------------------- POPCORN: MEETINGS ------------------------------
;//////////////////////////////////////////////////////////////////////////////

;---------------------------------------------------------
;///////////////// RISK MEETINGS /////////////////////////
;---------------------------------------------------------
Function RiskMeetings()
 ;<<<<<<<<<<<<<<< OFFICIAL MEETINGS <<<<<<<<<<<<<<<<<<<<
 negTopic=0 : negChar=0
 ;sell character?
 For fed=1 To 4
  randy=Rnd(0,20)
  If randy=0 And CountCrew()>1 And fed<>gamStudio(slot) And fedSize(fed)<fedLimit And gamStudio(slot)=<4
   negVariable=Rnd(2,CountCrew())
   If charContract(gamCrew(slot,negVariable))>0 Then negTopic=31 : negChar=fedOwner(fed)
  EndIf
 Next
 ;standard meeting destiny
 randy=Rnd(0,20)
 ;sell sountrack?
 viable=0
 For count=1 To 10
  If projState(slot,count)=>2 And CountSongs(count)>0 And projSold(slot,count,1)=0 Then viable=1
 Next
 If randy=1 And viable=1 And gamStudio(slot)=<4 Then negTopic=32 : negChar=31
 ;sell game rights?
 viable=0
 For count=1 To 10
  If projState(slot,count)=>2 And projSold(slot,count,2)=0 Then viable=1
 Next
 If randy=2 And viable=1 And gamStudio(slot)=<4 Then negTopic=33 : negChar=112
 ;sell TV rights?
 viable=0
 For count=1 To 10
  If projState(slot,count)=>5 And projSold(slot,count,3)=0 Then viable=1
 Next
 If randy=3 And viable=1 And gamStudio(slot)=<4 Then negTopic=34 : negChar=31
 ;sell remake rights?
 viable=0
 For count=1 To 10
  If projState(slot,count)=>5 And projSold(slot,count,4)=0 Then viable=1
 Next
 If randy=4 And viable=1 And gamStudio(slot)=<4 Then negTopic=35 : negChar=GetRandomChar() 
 ;participate in interview?
 If randy=5 And gamStudio(slot)=<4 Then negTopic=36 : negChar=111
 ;script offers
 If projState(slot,gamProject(slot))=1 And gamBank(slot)>100000 And gamStudio(slot)=<4
  randy=Rnd(0,30)
  If randy=<1 Then negTopic=37 : negChar=GetRandomChar() ;buy scene
  If randy=2 Then negTopic=38 : negChar=GetRandomChar() ;buy script
 EndIf
 ;mission assignments
 fed=gamStudio(slot)
 If gamMission(slot)=0 And gamStudio(slot)=<4 And GetDate()=<42 And charContract(gamCrew(slot,1))>6 And projState(slot,gamProject(slot))=1
  randy=Rnd(0,30)
  If CountCrew()<8
   If randy=0 And charPop(FindTalent(1))<80 Then negTopic=60 ;get popular
   If randy=1 And charRep(FindTalent(2))<80 Then negTopic=61 ;get reputable
   If randy=2 And charDir(FindTalent(5))<80 Then negTopic=62 ;get director
   If randy=3 And charWri(FindTalent(6))<80 Then negTopic=63 ;get writer
   If randy=4 And charPer(FindTalent(7))<80 Then negTopic=64 ;get performer
   If randy=5 And charAct(FindTalent(8))<80 Then negTopic=65 ;get actor
   If randy=6 And CountGender(1)=0 Then negTopic=76 ;get female character
   If randy=7 And CountRace(1)=0 Then negTopic=77 ;get black character
  EndIf
  If (randy=8 Or randy=9) And CountCrew()>2
   gamTarget(slot)=0
   For count=2 To 8
    If charContract(gamCrew(slot,count))<4 Then gamTarget(slot)=gamCrew(slot,count)
   Next 
   If gamTarget(slot)>0 Then negTopic=66 ;remove character
  EndIf
  If (randy=10 Or randy=11) And CountCrew()=<6 Then negTopic=67 ;complete crew
  If randy=12 And FindScene(gamProject(slot),1)<4 Then negTopic=68 ;well-directed script
  If randy=13 And FindScene(gamProject(slot),2)<4 Then negTopic=69 ;well-written script
  If CountScenes(1)=>5
   If randy=14 And FindScene(gamProject(slot),3)<4 Then negTopic=70 ;entertaining scene
   If randy=15 And FindScene(gamProject(slot),4)<4 Then negTopic=71 ;well-acted scene
  EndIf 
  If randy=16 Or randy=17 
   If CountScenes(2)=>5 And gamDelivered(slot)=0 Then negTopic=75 ;release early
  EndIf
 EndIf
 ;get out of debt!
 If gamMission(slot)=0 And GetDate()=<42
  If gamBank(slot)=<0 Then negTopic=72 
 EndIf
 ;deliver project!
 If gamMission(slot)<>14 And gamMission(slot)<>16 And gamDelivered(slot)=0 And gamStudio(slot)=<4 And GetDate()=<40
  If charContract(gamCrew(slot,1))=<6 And projState(slot,gamProject(slot))=1 Then negTopic=73
 EndIf
 ;get a deal
 If gamMission(slot)=0 And GetDate()=<42 And gamStudio(slot)=5
  randy=Rnd(0,3)
  If randy=0 And gamExperience(slot)=>20 Then negTopic=74
 EndIf
 ;mission completions!
 If gamMission(slot)=1 And charPop(FindTalent(1))=>80 Then negTopic=80 ;got popular
 If gamMission(slot)=2 And charRep(FindTalent(2))=>80 Then negTopic=80 ;got reputable
 If gamMission(slot)=3 And charDir(FindTalent(5))=>80 Then negTopic=80 ;got director
 If gamMission(slot)=4 And charWri(FindTalent(6))=>80 Then negTopic=80 ;got writer
 If gamMission(slot)=5 And charPer(FindTalent(7))=>80 Then negTopic=80 ;got performer
 If gamMission(slot)=6 And charAct(FindTalent(8))=>80 Then negTopic=80 ;got actor
 If gamMission(slot)=7 And CrewMember(gamTarget(slot),slot)=0 Then negTopic=80 ;removed character 
 If gamMission(slot)=8 And CountCrew()=>8 Then negTopic=80 ;completed crew
 If gamMission(slot)=9 And FindScene(gamTarget(slot),1)=>4 Then negTopic=80 ;script direction
 If gamMission(slot)=10 And FindScene(gamTarget(slot),2)=>4 Then negTopic=80 ;script writing
 If gamMission(slot)=11 And FindScene(gamTarget(slot),3)=>4 Then negTopic=80 ;scene entertain
 If gamMission(slot)=12 And FindScene(gamTarget(slot),4)=>4 Then negTopic=80 ;scene acting 
 If gamMission(slot)=13 And gamBank(slot)>0 Then negTopic=80 ;got out of debt
 If gamMission(slot)=14 Or gamMission(slot)=16 
  If projState(slot,gamTarget(slot))=>2 Then negTopic=80 ;delivered project   
 EndIf
 If gamMission(slot)=17 And CountGender(1)>0 Then negTopic=80 ;got female character
 If gamMission(slot)=18 And CountRace(1)>0 Then negTopic=80 ;got black character 
 ;mission failures!
 If gamMission(slot)>0 And GetDate()=>gamDeadline(slot) And negTopic<>80
  If gamStudio(slot)=5 Then negTopic=82 Else negTopic=81 
 EndIf
 ;proceed
 If negTopic=>60 Then negChar=fedOwner(fed)
 If negTopic>0 And negChar>0 Then screen=24 : Meeting() 
 ;>>>>>>>>>>>>>>>> CREW MEETINGS >>>>>>>>>>>>>>>>>>>>>>>
 For count=1 To 8
  negTopic=0 : negChar=gamCrew(slot,count) : GetNextDate()
  If negChar>0 And negChar<>gamCrew(slot,1) And charVacant(negChar)=0
   ;project suggestions
   If projState(slot,gamProject(slot))=1
    randy=Rnd(0,50)
    If randy=1 And charEyes(negChar)=>2 Then negTopic=1 ;change to angry? 
    If randy=2 And charEyes(negChar)=<2 Then negTopic=2 ;change to docile? 
    If randy=3 Then negTopic=3 ;change costume? 
    If randy=4 Then negTopic=4 ;change genre? 
    If randy=5 Then negTopic=5 ;change title? 
    If randy=6 Then negTopic=6 ;re-write scene? 
    If randy=7 And gamResource(slot,2)>0 And charProp(negChar)=0 Then negTopic=7 ;change prop? 
    guy=charFriend(negChar)
    If randy=8 And CountCrew()<8 And guy>0 And CrewMember(guy,0)=0 And charStudio(guy)<>6 And guy<>fedOwner(charStudio(guy)) And gamStudio(slot)=<4
     negTopic=8 ;hire friend?
    EndIf
    guy=charEnemy(negChar)
    If randy=9 And guy>0 And CrewMember(guy,slot) And charVacant(guy)=0 Then negTopic=9 ;send enemy home?
    If randy=10 And gamBank(slot)>100000 And CountSongs(gamProject(slot))=<4 
     negTopic=Rnd(10,11) ;found music?
    EndIf
    If randy=11 Then negTopic=12 ;take a break?
    If randy=12 And CountResources()<6 And gamStudio(slot)<>4 And gamBank(slot)>10000
     negTopic=13 ;hire resource?
    EndIf
    If randy=13 And negDate>0 Then negTopic=14 ;use set?
   EndIf
   ;proceed
   If negTopic>0 And screen<>16 Then screen=24 : Meeting()
  EndIf
 Next
End Function

;---------------------------------------------------------------
;//////////////// LOAD MEETING SETTING /////////////////////////
;---------------------------------------------------------------
Function PrepareMeeting()
 ;calculate cast
 For count=1 To 8
  pChar(count)=0
 Next
 no_plays=2
 pChar(1)=gamCrew(slot,1)
 pChar(2)=negChar
 ;bosses in negotiations
 If screen=22 Or (screen=24 And fed=gamStudio(slot))
  If negSetting=1 And fedOwner(fed)>0 And fedOwner(fed)<>negChar And CrewMember(fedOwner(fed),slot)=0
   no_plays=no_plays+1
   pChar(no_plays)=fedOwner(fed)
  EndIf
 EndIf
 ;override for producers
 If negSetting=3 And screen=23
  GetCast()
  writer=0 : hi=0
  For count=1 To no_plays
   If charWri(pChar(count))>hi Then hi=charWri(pChar(count)) : writer=pChar(count)
  Next 
  If writer=pChar(2) ;switch
   temp=pChar(1)
   pChar(1)=pChar(2)
   pChar(2)=temp
  EndIf
 EndIf
 ;override for surgery
 If negSetting=5
  pChar(1)=saver
  pChar(2)=negChar ;<<< CHANGE TO DOCTOR!
 EndIf
 ;CAMERA
 cam=CreateCamera()
 CameraViewport cam,0,0,GraphicsWidth(),GraphicsHeight()
 camX#=-90 : camY#=45 : camZ#=-150
 If camFoc=2 Then camX#=20 : camY#=40 : camZ#=25
 If negSetting=2 Then camX#=0 : camY#=25 : camZ#=-65 ;standing offset
 If negSetting=3 And screen<>23 Then camX#=0 : camY#=25 : camZ#=65 ;computer offset
 If negSetting=3 And screen=23 Then camX#=85 : camY#=50 : camZ#=25 ;writing offset
 If negSetting=4 Then camX#=-90 : camY#=50 : camZ#=-130 ;studio offset
 If negSetting=5 Then camX#=-55 : camY#=40 : camZ#=-25 ;hospital offset
 PositionEntity cam,camX#,camY#,camZ#
 camType=10
 ;assistants
 camPivot=CreatePivot()
 dummy=CreatePivot()
 ;lighting
 AmbientLight 180,180,180
 If negSetting=3 Then AmbientLight 160,160,160
 light=CreateLight(1) 
 LightColor light,200,180,160
 PositionEntity light,-20,70,-20
 If negSetting=3 Or negSetting=4 Then PositionEntity light,15,70,-130
 ;location
 If negSetting=1 Then gamSet=2 ;boardroom
 If negSetting=2 Then gamSet=1 ;office (standing)
 If negSetting=3 Then gamSet=1 ;office (working)
 If negSetting=4 Then gamSet=5 ;studio
 If negSetting=5 Then gamSet=4 ;hospital
 LoadSet()
 ;PREPARE COSTUME CHANGE
 If screen=24 And negTopic=3
  ;back-up current costume
  guy=negChar
  charBody(0)=charBody(guy)
  charArms(0)=charArms(guy)
  charLegs(0)=charLegs(guy)
  ;copy idol
  its=0
  Repeat
   its=its+1 : idol=Rnd(1,no_chars)
  Until (GetRace(idol)=GetRace(guy) And idol<>guy) Or its>100
  charBody(guy)=charBody(idol)
  charArms(guy)=charArms(idol)
  charLegs(guy)=charLegs(idol)
 EndIf
 ;prop change
 If screen=24 And negTopic=7 Then charProp(negChar)=Rnd(1,no_props)
 ;CHARACTERS
 ;table positions
 If negSetting=1
  pX#(1)=-33 : pY#(1)=4 : pZ#(1)=-85 : pA#(1)=0 : pAnim(1)=1
  pX#(2)=-34 : pY#(2)=4 : pZ#(2)=-3 : pA#(2)=180 : pAnim(2)=1
  pX#(3)=-50 : pY#(3)=2 : pZ#(3)=7 : pA#(3)=200 : pAnim(3)=2
  If screen=22 And fed=6 And negChar<>fedOwner(fed) Then pAnim(2)=4
 EndIf
 ;standing positions
 If negSetting=2
  ;pX#(1)=-10 : pY#(1)=2 : pZ#(1)=-150 : pA#(1)=-50 : pAnim(1)=2
  ;pX#(2)=15 : pY#(2)=2 : pZ#(2)=-150 : pA#(2)=50 : pAnim(2)=2
  pX#(1)=16 : pY#(1)=2 : pZ#(1)=10 : pA#(1)=210 : pAnim(1)=2
  pX#(2)=16 : pY#(2)=2 : pZ#(2)=-10 : pA#(2)=330 : pAnim(2)=2
 EndIf
 ;computing positions
 If negSetting=3
  pX#(1)=-43 : pY#(1)=4 : pZ#(1)=-11 : pA#(1)=290 : pAnim(1)=3
  pX#(2)=-50 : pY#(2)=2 : pZ#(2)=10 : pA#(2)=250 : pAnim(2)=2
 EndIf
 ;studio positions
 If negSetting=4
  pX#(1)=31 : pY#(1)=4 : pZ#(1)=-94 : pA#(1)=65 : pAnim(1)=5
  pX#(2)=-2 : pY#(2)=4 : pZ#(2)=-96 : pA#(2)=295 : pAnim(2)=5
 EndIf
 ;hospital positions
 If negSetting=5
  pX#(1)=31 : pY#(1)=18 : pZ#(1)=116 : pA#(1)=180 : pAnim(1)=6
  pX#(2)=10 : pY#(2)=2 : pZ#(2)=130 : pA#(2)=240 : pAnim(2)=2
 EndIf
 ;load models
 For cyc=1 To no_plays
  LoadMeeter(cyc,pChar(cyc))
 Next
 ;point light
 PointEntity light,p(1)
End Function

;---------------------------------------------------------------
;//////////////// LOAD MEETING CHARACTER ///////////////////////
;---------------------------------------------------------------
Function LoadMeeter(cyc,char)
 ;model
 p(cyc)=LoadAnimMesh("Models/Bodies/"+textModel$(charModel(char))+".3ds")
 pSeq(cyc,200)=LoadAnimSeq(p(cyc),"Models/Sequences/Standard.3ds")
 If pAnim(cyc)=1 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),110,140,pSeq(cyc,200)) ;sitting
 If pAnim(cyc)=2
  randy=Rnd(-1,6) 
  If randy=2 And cyc=>3 Then randy=0
  If randy=3 And (cyc=1 Or cyc=>3) Then randy=0
  If screen=24 And negTopic=7 And cyc=2 Then randy=2 ;force prop
  If randy=<1 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),0,30,pSeq(cyc,200)) ;standing (still)
  If randy=2 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),1780,1810,pSeq(cyc,200)) ;standing (exasperated)
  If randy=3 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),1710,1770,pSeq(cyc,200)) ;standing (explaining)
  If randy=4 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),1860,1890,pSeq(cyc,200)) ;standing (hands on hips)
  If randy=5 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),1900,1930,pSeq(cyc,200)) ;standing (clasped hands)
  If randy=6 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),1820,1850,pSeq(cyc,200)) ;standing (arms folded)
 EndIf
 If pAnim(cyc)=3 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),300,330,pSeq(cyc,200)) ;typing
 If pAnim(cyc)=4 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),340,370,pSeq(cyc,200)) ;dead!
 If pAnim(cyc)=5 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),1100,1130,pSeq(cyc,200)) ;studio slouch
 If pAnim(cyc)=6 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),1520,1550,pSeq(cyc,200)) ;lying down
 ;appearance
 scaler#=0.03
 If pAnim(cyc)=2 Then scaler#=charHeight(char)*0.0025
 ScaleEntity p(cyc),0.35+scaler#,0.35+scaler#,0.35+scaler#
 ApplyCostume(cyc,char)
 pEyes(cyc)=charEyes(char)
 pOldEyes(cyc)=-1
 ;initiation
 PositionEntity p(cyc),pX#(cyc),pY#(cyc),pZ#(cyc)
 RotateEntity p(cyc),0,pA#(cyc),0
 speeder#=Rnd(0.1,0.3)
 If pAnim(cyc)=2 Or pAnim(cyc)=5 Or pAnim(cyc)=6 Then speeder#=Rnd(0.05,0.2)
 If pAnim(cyc)=3 Then speeder#=Rnd(0.3,0.5)
 If pAnim(cyc)=4 Then speeder#=0.01
 Animate p(cyc),1,speeder#,pSeq(cyc,1),0
End Function

;----------------------------------------------------------------------------
;//////////////////////// 24. MEETING PROCESS ///////////////////////////////
;----------------------------------------------------------------------------
Function Meeting()
;loader
Loader("Please Wait","Meeting "+charName$(negChar))
ChannelVolume chTheme,0.5
;load setting
If negTopic=>1 And negTopic<30 Then negSetting=3 ;crew meetings (computer)
If negTopic=3 Or negTopic=7 Or negTopic=8 Or negTopic=9 Or negTopic=14
 negSetting=2 ;standing variations
EndIf
If negTopic=>30 Then negSetting=1 ;official meetings
If negTopic<30 Then fed=gamStudio(slot) Else fed=charStudio(negChar)
camFoc=2
PrepareMeeting()
;consider misc variables
If negTopic=4 ;genre change
 Repeat
  negVariable=Rnd(0,2) 
 Until negVariable<>projGenre(slot,gamProject(slot))
EndIf
If negTopic=5 Then negNamer$=GetMovieTitle$() ;title change
If negTopic=6 Then negVariable=Rnd(1,5) ;scene to rewrite
If negTopic=10 Or negTopic=11 ;scene for music
 Repeat 
  negVariable=Rnd(1,5) 
 Until sceneMusic(slot,gamProject(slot),negVariable)=0
EndIf
If negTopic=13 ;resource to hire
 Repeat 
  negVariable=Rnd(1,6)
 Until gamResource(slot,negVariable)=0
EndIf
If negTopic=14 Then negVariable=Rnd(3,no_sets) ;set to book
If negTopic=32 ;soundtrack to sell
 Repeat
  negVariable=Rnd(1,10)
 Until projState(slot,negVariable)=>2 And CountSongs(negVariable)>0 And projSold(slot,negVariable,1)=0
EndIf
If negTopic=33 ;movie to sell for game
 Repeat
  negVariable=Rnd(1,10)
 Until projState(slot,negVariable)=>2 And projSold(slot,negVariable,2)=0
EndIf
If negTopic=34 ;movie to sell to TV
 Repeat
  negVariable=Rnd(1,10)
 Until projState(slot,negVariable)=>5 And projSold(slot,negVariable,3)=0
EndIf 
If negTopic=35 ;movie to sell to remake
 Repeat
  negVariable=Rnd(1,10)
 Until projState(slot,negVariable)=>5 And projSold(slot,negVariable,4)=0
EndIf 
If negTopic=37 Then negVariable=Rnd(1,5) ;scene to buy
;get pay-off's
negPayOff=0
If negTopic=10 Or negTopic=11 Then negPayOff=50000 ;music suggestion
If negTopic=31 ;character worth
 negPayOff=charSalary(gamCrew(slot,negVariable))*charContract(gamCrew(slot,negVariable)) 
EndIf
If negTopic=32 Then negPayOff=CountSongs(negVariable)*50000 ;soundtrack value
If negTopic=33 ;game value
 negPayOff=((ProjectRating(negVariable,3)*100)*(ProjectRating(negVariable,3)*100))*2
EndIf
If negTopic=34 ;TV value
 negPayOff=((ProjectRating(negVariable,3)*100)*(ProjectRating(negVariable,4)*100))*2
EndIf
If negTopic=35 ;remake value
 negPayOff=((ProjectRating(negVariable,3)*100)*(ProjectRating(negVariable,4)*100))*ProjectRating(negVariable,3)
EndIf
If negTopic=36 ;interview value
 factor=charPop(gamCrew(slot,1))
 negPayOff=((factor*factor)*(factor/3))
EndIf
If negTopic=37 Or negTopic=38 ;script value
 negPayOff=(charDir(negChar)*charWri(negChar))*(charPop(negChar)/10)
 If negTopic=38 Then negPayOff=negPayOff*5
EndIf
If negTopic=80 Then negPayOff=100000 ;mission bonus
If negPayOff>0 Then negPayOff=RoundOff(negPayOff,1000)
;chance-based meetings
negChances=0
If negTopic=>31 And negTopic=<36 Then negChances=Rnd(0,5)
;reset situation
negTim=0 : negVerdict=0
negStage=0 : negSubStage=0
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
	If negStage=2 And negTim>350 Then go=1
	
	;CHOICE CONFIRMATION
	If keytim=0 And negStage=1 And MouseDown(1)
	 PlaySound sMenuGo : negStage=2
	 negTim=0 : keytim=10
	 If foc=1 Then negVerdict=1
	 If foc=2 Then negVerdict=-1
	 ;sales detour
	 If negVerdict=-1 And negTopic=>31 And negTopic=<36
	  randy=Rnd(3,5)
	  negPayOff=negPayOff+(negPayOff/randy)
	  negChances=negChances-1
	  If negChances>0 Then negTim=325 : negStage=0 : negSubStage=1 : negVerdict=0
	 EndIf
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
  ;pEyes(cyc)=charEyes(pChar(cyc))
  pSpeaking(cyc)=0
 Next
 SetFont font(3)
 x=400 : y=520
 ;---------------------------- CREW TOPICS ----------------------------------
 ;1. CHANGE DEMEANOUR (to angry)?
 If negTopic=1
  optionA$="Yes, play it angry!" : optionB$="No, stay the same..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(2,2)
   Outline("Hi, "+charName$(gamCrew(slot,1))+". I've been thinking about my",x,y,50,50,50,250,250,250)
   Outline("character and i'd like to suggest a few changes...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,1)
   Outline("I figure the role demands a more hostile demeanour.",x,y,50,50,50,250,250,250)
   Outline("Don't you think i should play it more aggressively?",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then negStage=1 : keytim=10
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(2,3)
   If charged=0 
    charEyes(negChar)=1 : charVariable(negChar,slot)=1
    AffectAttitude(negChar,5) : charged=1
   EndIf
   Outline("Great! I'm glad you like the idea. I'm sure you'll",x,y,50,50,50,250,250,250)
   Outline("see the benefits once we get the look on film...",x,y+35,50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(2,1)
   If charged=0 Then AffectAttitude(negChar,-5) : charged=1 
   Outline("Alright, it was only a suggestion! Let's keep",x,y,50,50,50,250,250,250)
   Outline("portraying the character with no personality...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf
 ;2. CHANGE DEMEANOUR (to docile)?
 If negTopic=2
  optionA$="Yes, play it docile!" : optionB$="No, stay the same..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(2,2)
   Outline("Hi, "+charName$(gamCrew(slot,1))+". I've been thinking about my",x,y,50,50,50,250,250,250)
   Outline("character and i'd like to suggest a few changes...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,3)
   Outline("I figure the role could use a more docile manner.",x,y,50,50,50,250,250,250)
   Outline("Do you think i should play it with more compassion?",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then negStage=1 : keytim=10
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(2,3)
   If charged=0 
    charEyes(negChar)=3 : charVariable(negChar,slot)=1
    AffectAttitude(negChar,5) : charged=1
   EndIf
   Outline("Great! I'm glad you like the idea. It should lend",x,y,50,50,50,250,250,250)
   Outline("a lot more depth to the character on screen too...",x,y+35,50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(2,1)
   If charged=0 Then AffectAttitude(negChar,-5) : charged=1 
   Outline("Alright, it was only a suggestion! Let's keep",x,y,50,50,50,250,250,250)
   Outline("portraying the character as a cardboard cut-out...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf 
 ;3. CHANGE COSTUME?
 If negTopic=3
  optionA$="Yes, keep the costume..." : optionB$="No, take it off!"
  If negStage=0 And negTim>25 And negTim<325
   Speak(2,2)
   Outline("Hi, "+charName$(gamCrew(slot,1))+". I've been thinking about my",x,y,50,50,50,250,250,250)
   Outline("character and i'd like to suggest a few changes...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,3)
   Outline("I figure the role would benefit from a costume like this.",x,y,50,50,50,250,250,250)
   Outline("I put it together myself! Can i wear it in my scenes?",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then negStage=1 : keytim=10
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(2,3)
   If charged=0 Then charVariable(negChar,slot)=2 : AffectAttitude(negChar,5) : charged=1
   Outline("Great! I'm glad you like the costume. It should",x,y,50,50,50,250,250,250)
   Outline("look even better once we get it on camera...",x,y+35,50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(2,1)
   If charged=0 
    charBody(negChar)=charBody(0)
    charArms(negChar)=charArms(0)
    charLegs(negChar)=charLegs(0)
    AffectAttitude(negChar,-5) : charged=1 
   EndIf
   Outline("Hey, i spent hours putting this costume together!",x,y,50,50,50,250,250,250)
   Outline("It's better than the crap YOU make us wear...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf 
 ;4. CHANGE GENRE?
 If negTopic=4
  optionA$="Yes, change the genre!" : optionB$="No, forget it..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(2,2)
   Outline("Hi, "+charName$(gamCrew(slot,1))+". I've been thinking about",x,y,50,50,50,250,250,250)
   Outline("the project and i'd like to suggest a few changes...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,3)
   Outline("Don't you think we'd be better off marketing it as",x,y,50,50,50,250,250,250)
   If negVariable=0 Then Outline("a mixture of genres? That would cover all bases...",x,y+35,50,50,50,250,250,250)
   If negVariable=1 Then Outline("an action movie? It might play better that way...",x,y+35,50,50,50,250,250,250)
   If negVariable=2 Then Outline("a drama? That would give us more credibility...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then negStage=1 : keytim=10
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(2,3)
   If charged=0 Then projGenre(slot,gamProject(slot))=negVariable : AffectAttitude(negChar,5) : charged=1
   Outline("Good call! I know it's a little late to be changing",x,y,50,50,50,250,250,250)
   Outline("things like that, but i'm sure it'll benefit the project...",x,y+35,50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(2,1)
   If charged=0 Then AffectAttitude(negChar,-5) : charged=1 
   Outline("I suppose it is a little late to be changing the genre,",x,y,50,50,50,250,250,250)
   Outline("but i can't help feeling that we're making a mistake...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf 
 ;5. CHANGE TITLE?
 If negTopic=5
  optionA$="Yes, change the title!" : optionB$="No, forget it..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(2,2)
   Outline("Hi, "+charName$(gamCrew(slot,1))+". I've been thinking about",x,y,50,50,50,250,250,250)
   Outline("the project and i'd like to suggest a few changes...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,3)
   Outline("I'm not sure the title '"+projTitle$(slot,gamProject(slot))+"' does it",x,y,50,50,50,250,250,250)
   Outline("justice. How about if we call it '"+negNamer$+"'?",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then negStage=1 : keytim=10
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(2,3)
   If charged=0 
    projTitle$(slot,gamProject(slot))=negNamer$
    projNamed(slot,gamProject(slot))=1
    AffectAttitude(negChar,5) : charged=1
   EndIf
   Outline("Excellent! I'm glad you like the title. I know it's a",x,y,50,50,50,250,250,250)
   Outline("pain to change, but i'm sure it'll benefit the project...",x,y+35,50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(2,1)
   If charged=0 Then AffectAttitude(negChar,-5) : charged=1 
   Outline("I suppose it is a little late to be changing the name.",x,y,50,50,50,250,250,250)
   Outline("I just thought my suggestion was worth considering...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf 
 ;6. RE-WRITE SCENE?
 If negTopic=6
  optionA$="Yes, re-write the scene!" : optionB$="No, forget it..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(2,2)
   Outline("Hi, "+charName$(gamCrew(slot,1))+". I've been thinking about",x,y,50,50,50,250,250,250)
   Outline("the project and i'd like to suggest a few changes...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,3)
   Outline("I've had a great idea for the "+textCount$(negVariable)+" scene of the movie!",x,y,50,50,50,250,250,250)
   Outline("Do you mind if we sit down and re-write that part?",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then negStage=1 : keytim=10
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(2,3)
   If charged=0 Then AffectAttitude(negChar,5) : charged=1
   Outline("Fantastic! That scene always felt a little weak to me,",x,y,50,50,50,250,250,250)
   Outline("but we'll fix it up right now with some of my ideas...",x,y+35,50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(2,1)
   If charged=0 Then AffectAttitude(negChar,-5) : charged=1 
   Outline("Hey, it can't be any worse that the current script!",x,y,50,50,50,250,250,250)
   Outline("You can type this shit, but you can't say it...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf 
 ;7. CHANGE PROP?
 If negTopic=7
  optionA$="Yes, use the prop..." : optionB$="No, put it away!"
  If negStage=0 And negTim>25 And negTim<325
   Speak(2,2)
   Outline("Hi, "+charName$(gamCrew(slot,1))+". I've been thinking about my",x,y,50,50,50,250,250,250)
   Outline("character and i'd like to suggest a few changes...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,3)
   If charProp(negChar)<13 Then Outline("I figure the character should use a '"+textProp$(charProp(negChar))+"' like this?",x,y,50,50,50,250,250,250)
   If charProp(negChar)=13 Then Outline("I figure the character should use '"+textProp$(charProp(negChar))+"' like these?",x,y,50,50,50,250,250,250)
   Outline("It would give the role much more impact on screen...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then negStage=1 : keytim=10
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(2,3)
   If charged=0 Then charVariable(negChar,slot)=3 : AffectAttitude(negChar,5) : charged=1
   Outline("Great! I'm glad you like the idea. I can't wait",x,y,50,50,50,250,250,250)
   Outline("to see how it affects my character's scenes...",x,y+35,50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(2,1)
   If charged=0 Then charProp(negChar)=0 : AffectAttitude(negChar,-5) : charged=1 
   Outline("What's wrong with a few props?! There's more to",x,y,50,50,50,250,250,250)
   Outline("movies than pointing a camera at a few actors...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf 
 ;8. BRING IN FRIEND?
 If negTopic=8
  g=GetGender(charFriend(negChar))
  optionA$="Yes, hire "+Him$(g)+"!" : optionB$="No, forget it..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(2,2)
   Outline("Hi, "+charName$(gamCrew(slot,1))+". I've been talking to a",x,y,50,50,50,250,250,250)
   Outline("friend of mine who's very interested in our project...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,3)
   Outline("Have you heard of '"+charName$(charFriend(negChar))+"' from "+fedName$(charStudio(charFriend(negChar)))+"?",x,y,50,50,50,250,250,250)
   Outline("Well, "+Lower$(He$(g))+"'s heard of you and would to join the crew!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(2,3)
   Outline("Do you think we could bring "+Him$(g)+" in on a trial basis?",x,y,50,50,50,250,250,250)
   Outline("I'm sure "+Lower$(He$(g))+"'d be happy with the same salary as me...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : keytim=10
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(2,3)
   If charged=0 
    If charStudio(charFriend(negChar))<>gamStudio(slot) Then Trade(charFriend(negChar),gamStudio(slot))
    If CrewMember(charFriend(negChar),slot)=0
     For count=1 To 8
      If gamCrew(slot,count)=0 Then gamCrew(slot,count)=charFriend(negChar) : Exit
     Next
    EndIf
    charSalary(charFriend(negChar))=charSalary(negChar)
    charRoyals(charFriend(negChar))=0
    charContract(charFriend(negChar))=4
    If charHap(charFriend(negChar))<50 Then charHap(charFriend(negChar))=50
    AffectAttitude(negChar,5) : charged=1
   EndIf
   Outline("Fantastic! I promise you won't regret this.",x,y,50,50,50,250,250,250)
   Outline(He$(g)+"'ll be an incredible asset to the production...",x,y+35,50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(2,1)
   If charged=0 Then AffectAttitude(negChar,-5) : charged=1 
   Outline("Damn, i told "+Him$(g)+" we could work something out!",x,y,50,50,50,250,250,250)
   Outline(He$(g)+" would have been a great asset to the project...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf 
 ;9. SEND ENEMY HOME?
 If negTopic=9
  g=GetGender(charEnemy(negChar))
  optionA$="Yes, send "+Him$(g)+" home..." : optionB$="No, get over it!"
  If negStage=0 And negTim>25 And negTim<325
   Speak(2,1)
   Outline("Hi, "+charName$(gamCrew(slot,1))+". I'm sorry, but i can't",x,y,50,50,50,250,250,250)
   Outline("stand being in the same room as "+charName$(charEnemy(negChar))+"!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,1)
   Outline(His$(g)+" snide remarks are affecting my ability to work!",x,y,50,50,50,250,250,250)
   Outline("Can i ask that you send "+Him$(g)+" home for a little while?",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then negStage=1 : keytim=10
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(2,2)
   If charged=0 Then charVacant(charEnemy(negChar))=1 : AffectAttitude(negChar,5) : charged=1
   Outline("Thank you. I know personal matters shouldn't affect",x,y,50,50,50,250,250,250)
   Outline("the project, but things were reaching boiling point!",x,y+35,50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(2,1)
   If charged=0 Then charVacant(negChar)=1 : charVariable(negChar,slot)=6 : AffectAttitude(negChar,-5) : charged=1 
   Outline("Fine! If "+charName$(charEnemy(negChar))+" stays then i'm going home!",x,y,50,50,50,250,250,250)
   Outline("Let's see how well YOU get on with that asshole...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf
 ;10/11. MUSIC FOR SCENE?
 If negTopic=10 Or negTopic=11
  optionA$="Yes, use the music!" : optionB$="No thanks..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(2,3)
   Outline("Hi, "+charName$(gamCrew(slot,1))+". I think i've found a great",x,y,50,50,50,250,250,250)
   Outline("piece of music for the "+textCount$(negVariable)+" scene of the movie!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,3)
   If negTopic=10 Then Outline("It's an upbeat number that'll bring the scene to life.",x,y,50,50,50,250,250,250)
   If negTopic=11 Then Outline("It's a moving song that should add a bit of atmosphere.",x,y,50,50,50,250,250,250)
   Outline("I'm sure i could secure the rights for just $"+GetFigure$(negPayOff)+"?",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then negStage=1 : keytim=10
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(2,3)
   If charged=0 
    If negTopic=10 Then sceneMusic(slot,gamProject(slot),negVariable)=Rnd(1,5)
    If negTopic=11 Then sceneMusic(slot,gamProject(slot),negVariable)=Rnd(6,10)
    gamBank(slot)=gamBank(slot)-negPayOff : PlaySound sCash
    AffectAttitude(negChar,5) : charged=1
   EndIf
   Outline("Excellent! I know you haven't heard the song yet,",x,y,50,50,50,250,250,250)
   Outline("but i'm sure you'll love it once it's on film...",x,y+35,50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(2,1)
   If charged=0 Then AffectAttitude(negChar,-5) : charged=1 
   Outline("Come on, $"+GetFigure$(negPayOff)+" is a great price for ANY music!",x,y,50,50,50,250,250,250)
   Outline("It would have brought a lot to the scene too...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf 
 ;12. TAKE A BREAK?
 If negTopic=12
  optionA$="Yes, take a break..." : optionB$="No, get to work!"
  If negStage=0 And negTim>25 And negTim<325
   Speak(2,2)
   Outline("Listen, "+charName$(gamCrew(slot,1))+". We've all been working",x,y,50,50,50,250,250,250)
   Outline("hard on the project, and i for one need a break...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,2)
   Outline("Do you mind if i take a couple of weeks off to",x,y,50,50,50,250,250,250)
   Outline("recuperate? Otherwise my work will suffer...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then negStage=1 : keytim=10
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(2,3)
   If charged=0 Then charVacant(negChar)=2 : AffectAttitude(negChar,10) : charged=1
   Outline("Thank you! I know it's a lot to ask, but at least",x,y,50,50,50,250,250,250)
   Outline("i'll return to the project with more enthusiasm...",x,y+35,50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(2,1)
   If charged=0 Then charVariable(negChar,slot)=6 : AffectAttitude(negChar,-10) : charged=1 
   Outline("You want us all to work until we collapse?!",x,y,50,50,50,250,250,250)
   Outline("That's no way to nurture creativity...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf
 ;13. CAN WE USE RESOURCE?
 If negTopic=13
  optionA$="Yes, use the resource!" : optionB$="No, forget it..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(2,2)
   Outline("Hi, "+charName$(gamCrew(slot,1))+". I've been thinking about",x,y,50,50,50,250,250,250)
   Outline("the production and i'd like to make a suggestion...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,3)
   Outline("Shouldn't we commission the '"+resName$(negVariable)+"' resource?",x,y,50,50,50,250,250,250)
   Outline(resDesc$(negVariable),x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then negStage=1 : keytim=10
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(2,3)
   If charged=0 
    gamResource(slot,negVariable)=2 : PlaySound sProduce
    AffectAttitude(negChar,5) : charged=1
   EndIf
   Outline("Good call! I'll tell the studio to make it happen",x,y,50,50,50,250,250,250)
   Outline("right away. It should really benefit the project...",x,y+35,50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(2,1)
   If charged=0 Then AffectAttitude(negChar,-5) : charged=1 
   Outline("Fine, let's carry on living in the Dark Ages!",x,y,50,50,50,250,250,250)
   Outline("There's more to this business than talent, you know...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf
 ;14. CAN WE USE LOCATION?
 If negTopic=14
  optionA$="Yes, book the set!" : optionB$="No, forget it..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(2,3)
   Outline("Hey, "+charName$(gamCrew(slot,1))+". While i was out this weekend,",x,y,50,50,50,250,250,250)
   Outline("i stumbled across a great '"+setName$(negVariable)+"' set...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,3)
   Outline("I spoke to the owner and he was happy for us to use it!",x,y,50,50,50,250,250,250)
   Outline("Should we schedule it for the "+textWeek$(negWeek)+" of "+textMonth$(negMonth)+"?",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then negStage=1 : keytim=10
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(2,3)
   If charged=0 
    gamSchedule(slot,negDate)=negVariable+20
    AffectAttitude(negChar,5) : PlaySound sPaper : charged=1
   EndIf
   Outline("Cool! I'll give the guy a call and ask him to reserve",x,y,50,50,50,250,250,250)
   Outline("the location for us. It should look great on film...",x,y+35,50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(2,1)
   If charged=0 Then AffectAttitude(negChar,-5) : charged=1 
   Outline("Why waste the opportunity?! We'd normally have to pay",x,y,50,50,50,250,250,250)
   Outline("thousands of dollars for a location like that...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf
 ;---------------------------- OFFICIAL TOPICS ---------------------------------
 ;30. RETIREMENT?!
 If negTopic=30
  optionA$="Yes, retire..." : optionB$="No, keep working!"
  If negStage=0 And negTim>25 And negTim<325
   Speak(2,1)
   Outline("Hey, "+charName$(gamCrew(slot,1))+", what's all this i hear about",x,y,50,50,50,250,250,250)
   Outline("retirement?! Are you sure you want to call it a day?",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 Then negStage=1 : keytim=10
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(2,1)
   Outline("OK, if that's what you want then there's nothing i can say.",x,y,50,50,50,250,250,250)
   Outline("Some people just haven't got what it takes to become great...",x,y+35,50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(2,2)
   Outline("Good! I hate to see people throwing away this opportunity.",x,y,50,50,50,250,250,250)
   Outline("Remember, you've only ever failed when you give up...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf 
 ;31. SELL CHARACTER?
 If negTopic=31
  optionA$="Yes, accept $"+GetFigure$(negPayOff)+"!" : optionB$="No thanks..."
  g=GetGender(gamCrew(slot,negVariable))
  If negStage=0 And negTim>25 And negTim<325
   Speak(2,2)
   Outline("Hello, "+charName$(gamCrew(slot,1))+". I represent "+fedName$(charStudio(negChar)),x,y,50,50,50,250,250,250)
   Outline("and we're interested in signing "+charName$(gamCrew(slot,negVariable))+"...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,3-negSubStage)
   If negSubStage=0 Then Outline("Would you be willing to release "+Him$(g)+" for $"+GetFigure$(negPayOff)+"?",x,y+17,50,50,50,250,250,250)
   If negSubStage=1 Then Outline("Alright, i suppose we could stretch to $"+GetFigure$(negPayOff)+"?",x,y+17,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then negStage=1 : keytim=10
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(2,3)
   If charged=0 Then gamBank(slot)=gamBank(slot)+negPayOff : PlaySound sCash : charged=1
   Outline("Excellent! I'm glad we could come to an arrangement.",x,y,50,50,50,250,250,250)
   Outline("I'm sure "+charName$(gamCrew(slot,negVariable))+" will enjoy working for us...",x,y+35,50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(2,1)
   Outline("OK, forget it! You obviously don't know a good deal when",x,y,50,50,50,250,250,250)
   Outline("you see one. We didn't want "+Him$(g)+" that much anyway...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf
 ;32. SELL SOUNDTRACK?
 If negTopic=32
  optionA$="Yes, accept $"+GetFigure$(negPayOff)+"!" : optionB$="No thanks..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(2,3)
   Outline("Hello, "+charName$(gamCrew(slot,1))+". I represent a record company that",x,y,50,50,50,250,250,250)
   Outline("would like to distribute the '"+projTitle$(slot,negVariable)+"' soundtrack!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,3-negSubStage)
   If negSubStage=0 Then Outline("Would you be willing to sell the rights for $"+GetFigure$(negPayOff)+"?",x,y+17,50,50,50,250,250,250)
   If negSubStage=1 Then Outline("Alright, i suppose we could stretch to $"+GetFigure$(negPayOff)+"?",x,y+17,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then negStage=1 : keytim=10
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(2,3)
   If charged=0 Then projSold(slot,negVariable,1)=1 : PlaySound sCash : charged=1
   Outline("Good! I'm glad we could come to an arrangement.",x,y,50,50,50,250,250,250)
   Outline("I'm sure the fans will love to own this soundtrack!",x,y+35,50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(2,1)
   Outline("OK, forget it! You obviously don't know a good deal when",x,y,50,50,50,250,250,250)
   Outline("you see one. The soundtrack isn't that good anyway...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf
 ;33. SELL RIGHTS TO GAME
 If negTopic=33
  optionA$="Yes, accept $"+GetFigure$(negPayOff)+"!" : optionB$="No thanks..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(2,3)
   Outline("Hello, "+charName$(gamCrew(slot,1))+". I represent a videogame company",x,y,50,50,50,250,250,250)
   Outline("that would love to make a game about '"+projTitle$(slot,negVariable)+"'!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,3-negSubStage)
   If negSubStage=0 Then Outline("Would you be willing to sell the rights for $"+GetFigure$(negPayOff)+"?",x,y+17,50,50,50,250,250,250)
   If negSubStage=1 Then Outline("Alright, i suppose we could stretch to $"+GetFigure$(negPayOff)+"?",x,y+17,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then negStage=1 : keytim=10
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(2,3)
   If charged=0 Then projSold(slot,negVariable,2)=1 : PlaySound sCash : charged=1
   Outline("Great! I'm glad we could come to an arrangement.",x,y,50,50,50,250,250,250)
   Outline("The game should be just as entertaining as the movie!",x,y+35,50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(2,1)
   Outline("OK, forget it! You obviously don't know a good deal when",x,y,50,50,50,250,250,250)
   Outline("you see one. The story is too boring for a game anyway...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf
 ;34. SELL RIGHTS TO TV
 If negTopic=34
  optionA$="Yes, accept $"+GetFigure$(negPayOff)+"!" : optionB$="No thanks..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(2,3)
   Outline("Hello, "+charName$(gamCrew(slot,1))+". I represent a TV network that",x,y,50,50,50,250,250,250)
   Outline("would like to bring '"+projTitle$(slot,negVariable)+"' to the small screen!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,3-negSubStage)
   If negSubStage=0 Then Outline("Would you be willing to sell the rights for $"+GetFigure$(negPayOff)+"?",x,y+17,50,50,50,250,250,250)
   If negSubStage=1 Then Outline("Alright, i suppose we could stretch to $"+GetFigure$(negPayOff)+"?",x,y+17,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then negStage=1 : keytim=10
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(2,3)
   If charged=0 Then projSold(slot,negVariable,3)=1 : PlaySound sCash : charged=1
   Outline("Great! I'm glad we could come to an arrangement.",x,y,50,50,50,250,250,250)
   Outline("The movie should reach an even bigger audience on TV!",x,y+35,50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(2,1)
   Outline("OK, forget it! You obviously don't know a good deal when",x,y,50,50,50,250,250,250)
   Outline("you see one. The movie isn't worth watching again anyway...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf
 ;35. SELL RIGHTS TO REMAKE
 If negTopic=35
  optionA$="Yes, accept $"+GetFigure$(negPayOff)+"!" : optionB$="No thanks..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(2,3)
   Outline("Hello, "+charName$(gamCrew(slot,1))+". I'm in the movie business too,",x,y,50,50,50,250,250,250)
   Outline("and i'd love to make my own version of '"+projTitle$(slot,negVariable)+"'!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,3-negSubStage)
   If negSubStage=0 Then Outline("Would you be willing to sell the rights for $"+GetFigure$(negPayOff)+"?",x,y+17,50,50,50,250,250,250)
   If negSubStage=1 Then Outline("Alright, i suppose we could stretch to $"+GetFigure$(negPayOff)+"?",x,y+17,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then negStage=1 : keytim=10
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(2,3)
   If charged=0 
    For cyc=1 To 80
     If (CrewMember(chartChar(slot,cyc),0)=0 Or chartValue(slot,cyc)=0) And charged=0
      chartTitle$(slot,cyc)=projTitle$(slot,negVariable)
      chartChar(slot,cyc)=negChar
      chartPop(slot,cyc)=charPop(negChar)
      chartValue(slot,cyc)=GetValue(negChar)
      chartDecline(slot,cyc)=Rnd(1,5)
      chartSales(slot,cyc)=0
      chartPos(slot,cyc)=0
      charged=1
     EndIf
    Next
    projSold(slot,negVariable,4)=1 : PlaySound sCash
   EndIf
   Outline("Cool! I'm glad we could come to an arrangement.",x,y,50,50,50,250,250,250)
   Outline("My interpretation of the idea should be even better!",x,y+35,50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(2,1)
   Outline("OK, forget it! You obviously don't know a good deal when",x,y,50,50,50,250,250,250)
   Outline("you see one. The concept isn't that original anyway...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf
 ;36. PARTICIPATE IN INTERVIEW
 If negTopic=36
  optionA$="Yes, accept $"+GetFigure$(negPayOff)+"!" : optionB$="No thanks..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(2,3)
   Outline("Hello, "+charName$(gamCrew(slot,1))+". I represent a movie magazine,",x,y,50,50,50,250,250,250)
   Outline("and we'd love to run a piece about your work!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,3-negSubStage)
   If negSubStage=0 Then Outline("Would you accept $"+GetFigure$(negPayOff)+" to spend the day with us?",x,y+17,50,50,50,250,250,250)
   If negSubStage=1 Then Outline("Alright, i suppose we could stretch to $"+GetFigure$(negPayOff)+"?",x,y+17,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then negStage=1 : keytim=10
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(2,3)
   If charged=0
    For count=1 To 8
     If charVacant(gamCrew(slot,count))=0
      If charPop(gamCrew(slot,count))<99 Then charPop(gamCrew(slot,count))=charPop(gamCrew(slot,count))+1
      If charRep(gamCrew(slot,count))<99 Then charRep(gamCrew(slot,count))=charRep(gamCrew(slot,count))+1
      If charHap(gamCrew(slot,count))<99 Then charHap(gamCrew(slot,count))=charHap(gamCrew(slot,count))+1
      charWorked(gamCrew(slot,count))=1
     EndIf
    Next 
    PlaySound sCash : charged=1
   EndIf
   Outline("Fantastic! Sorry to interrupt your schedule, but i'm",x,y,50,50,50,250,250,250)
   Outline("sure the readers will love to hear about your work...",x,y+35,50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(2,1)
   Outline("OK, forget it! You obviously don't know a good deal when",x,y,50,50,50,250,250,250)
   Outline("you see one. Your work isn't that interesting anyway...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf
 ;37. BUY SCENE?
 If negTopic=37
  optionA$="Yes, pay $"+GetFigure$(negPayOff)+"!" : optionB$="No thanks..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(2,2)
   Outline("Hello, "+charName$(gamCrew(slot,1))+". I'm "+charName$(negChar)+" from",x,y,50,50,50,250,250,250)
   Outline(fedName$(charStudio(negChar))+", and i've got a proposal for you...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,3)
   Outline("I've written a script that would be perfect for the",x,y,50,50,50,250,250,250)
   Outline(textCount$(negVariable)+" scene of your latest project, '"+projTitle$(slot,gamProject(slot))+"'!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(2,3)
   Outline("I was going to use it for a movie of my own, but",x,y,50,50,50,250,250,250)
   Outline("i'd be happy to sell it to you for $"+GetFigure$(negPayOff)+"?",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : keytim=10
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(2,3)
   If charged=0
    ImportScene(negChar,negVariable)
    gamBank(slot)=gamBank(slot)-negPayOff
    PlaySound sCash : charged=1
   EndIf
   Outline("Great! I'm glad i could contribute to the project.",x,y,50,50,50,250,250,250)
   Outline("I'm sure you'll have a lot of success with that script...",x,y+35,50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(2,1)
   Outline("Fine, i'll keep the idea for myself! An amateur",x,y,50,50,50,250,250,250)
   Outline("like you probably would have ruined it anyway...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf
 ;38. BUY ENTIRE SCRIPT?
 If negTopic=38
  optionA$="Yes, pay $"+GetFigure$(negPayOff)+"!" : optionB$="No thanks..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(2,2)
   Outline("Hello, "+charName$(gamCrew(slot,1))+". I'm "+charName$(negChar)+" from",x,y,50,50,50,250,250,250)
   Outline(fedName$(charStudio(negChar))+", and i've got a proposal for you...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,3)
   Outline("I've written a complete script for a movie,",x,y,50,50,50,250,250,250)
   Outline("and i think it would be fantastic in your hands!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(2,3)
   Outline("I'm not interested in making it myself, but",x,y,50,50,50,250,250,250)
   Outline("i'd be happy to sell it to you for $"+GetFigure$(negPayOff)+"?",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : keytim=10
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(2,3)
   If charged=0
    For count=1 To 5
     ImportScene(negChar,count)
    Next
    projGenre(slot,gamProject(slot))=Rnd(0,2)
    gamBank(slot)=gamBank(slot)-negPayOff
    PlaySound sCash : charged=1
   EndIf
   Outline("Great! I'm glad the script is in safe hands now.",x,y,50,50,50,250,250,250)
   Outline("I'm sure you'll have a lot of success with it...",x,y+35,50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(2,1)
   Outline("Fine, i'll just have to find someone else to make it!",x,y,50,50,50,250,250,250)
   Outline("An amateur like you would have ruined it anyway...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf
 ;-------------------------- MISSION ASSIGNMENTS ---------------------------------
 ;STANDARD INTRO
 If negTopic=>60 And negTopic=<79
  If negStage=0 And negTim>25 And negTim<325
   Speak(2,1)
   Outline("Listen, "+charName$(gamCrew(slot,1))+", i've been keeping a close eye",x,y,50,50,50,250,250,250)
   Outline("on your progress and i think changes need to be made...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf
 ;60. MISSION 1: ATTAIN POPULAR CHARACTER
 If negTopic=60
  If negTim>350 And negTim<650
   Speak(2,1)
   Outline("Without star power, your project will be hard to market.",x,y,50,50,50,250,250,250)
   Outline("Attach a major name to it soon or it's finished!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negTim>700 Then gamMission(slot)=1 : gamDeadline(slot)=GetDate()+4 : go=1
 EndIf
 ;61. MISSION 2: ATTAIN CREDIBLE CHARACTER
 If negTopic=61
  If negTim>350 And negTim<650
   Speak(2,1)
   Outline("Your crew lacks credibility - and so does the project!",x,y,50,50,50,250,250,250)
   Outline("Attach a reputable star to it soon or kiss it goodbye...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negTim>700 Then gamMission(slot)=2 : gamDeadline(slot)=GetDate()+4 : go=1
 EndIf
 ;62. MISSION 3: ATTAIN GOOD DIRECTOR
 If negTopic=62
  If negTim>350 And negTim<650
   Speak(2,1)
   Outline("The production seems to be lacking a decent director.",x,y,50,50,50,250,250,250)
   Outline("Sign one soon or i'll 'direct' you back to Film School!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negTim>700 Then gamMission(slot)=3 : gamDeadline(slot)=GetDate()+4 : go=1
 EndIf
 ;63. MISSION 4: ATTAIN GOOD WRITER
 If negTopic=63
  If negTim>350 And negTim<650
   Speak(2,1)
   Outline("The production seems to be lacking a decent writer.",x,y,50,50,50,250,250,250)
   Outline("Hire one soon or i'll find somebody that can!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negTim>700 Then gamMission(slot)=4 : gamDeadline(slot)=GetDate()+4 : go=1
 EndIf
 ;64. MISSION 5: ATTAIN GOOD PERFORMER
 If negTopic=64
  If negTim>350 And negTim<650
   Speak(2,1)
   Outline("There isn't a shred of vitality in your crew!",x,y,50,50,50,250,250,250)
   Outline("Sign a dynamic performer soon or i'll lose interest...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negTim>700 Then gamMission(slot)=5 : gamDeadline(slot)=GetDate()+4 : go=1
 EndIf
 ;65. MISSION 6: ATTAIN GOOD ACTOR
 If negTopic=65
  If negTim>350 And negTim<650
   Speak(2,1)
   Outline("The animals you've hired can barely even talk properly!",x,y,50,50,50,250,250,250)
   Outline("Sign a talented actor soon or the project is doomed...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negTim>700 Then gamMission(slot)=6 : gamDeadline(slot)=GetDate()+4 : go=1
 EndIf
 ;66. MISSION 7: REMOVE CREW MEMBER
 If negTopic=66
  If negTim>350 And negTim<650
   Speak(2,1) : g=GetGender(gamTarget(slot))
   Outline(charName$(gamTarget(slot))+" is the weak link and needs to go.",x,y,50,50,50,250,250,250)
   Outline("Get rid of "+Him$(g)+" when the time comes - or i'll get rid of YOU!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negTim>700 Then gamMission(slot)=7 : gamDeadline(slot)=GetDate()+4 : go=1
 EndIf  
 ;67. MISSION 8: COMPLETE CREW
 If negTopic=67
  If negTim>350 And negTim<650
   Speak(2,1)
   Outline("What are you trying to achieve with such a small crew?",x,y,50,50,50,250,250,250)
   Outline("Assemble a full team or i'll break up your little gang!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negTim>700 Then gamMission(slot)=8 : gamDeadline(slot)=GetDate()+4 : go=1
 EndIf  
 ;68. MISSION 9: ATTAIN GOOD DIRECTION
 If negTopic=68
  If negTim>350 And negTim<650
   Speak(2,1)
   Outline("The script doesn't feature a single entertaining scene!",x,y,50,50,50,250,250,250)
   Outline("Get a director to spice it up or i'll lose patience...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negTim>700 Then gamMission(slot)=9 : gamTarget(slot)=gamProject(slot) : gamDeadline(slot)=GetDate()+6 : go=1
 EndIf
 ;69. MISSION 10: ATTAIN GOOD WRITING
 If negTopic=69
  If negTim>350 And negTim<650
   Speak(2,1)
   Outline("The script doesn't feature any well written scenes!",x,y,50,50,50,250,250,250)
   Outline("Get a writer to churn one out or the project is doomed...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negTim>700 Then gamMission(slot)=10 : gamTarget(slot)=gamProject(slot) : gamDeadline(slot)=GetDate()+6 : go=1
 EndIf
 ;70. MISSION 11: ATTAIN GOOD PERFORMANCE
 If negTopic=70
  If negTim>350 And negTim<650
   Speak(2,1)
   Outline("You haven't got any entertaining scenes on film!",x,y,50,50,50,250,250,250)
   Outline("Make that cast perform or i'll get rid of you all...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negTim>700 Then gamMission(slot)=11 : gamTarget(slot)=gamProject(slot) : gamDeadline(slot)=GetDate()+6 : go=1
 EndIf
 ;71. MISSION 12: ATTAIN GOOD ACTING
 If negTopic=71
  If negTim>350 And negTim<650
   Speak(2,1)
   Outline("You haven't got any sophisticated scenes on film!",x,y,50,50,50,250,250,250)
   Outline("Teach that cast to act before it's too late...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negTim>700 Then gamMission(slot)=12 : gamTarget(slot)=gamProject(slot) : gamDeadline(slot)=GetDate()+6 : go=1
 EndIf
 ;72. MISSION 13: GET OUT OF DEBT!
 If negTopic=72
  If negTim>350 And negTim<650
   Speak(2,1)
   Outline("Your bank balance is bringing shame on this studio!",x,y,50,50,50,250,250,250)
   Outline("Get out of debt soon or we'll have to disown you...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negTim>700 Then gamMission(slot)=13 : gamDeadline(slot)=GetDate()+6 : go=1
 EndIf
 ;73. MISSION 14: COMPLETE PROJECT (before contract expires)!
 If negTopic=73
  If negTim>350 And negTim<650
   Speak(2,1)
   Outline("Your contract expires soon and we haven't received a",x,y,50,50,50,250,250,250)
   Outline("project yet! Deliver it on time or we won't promote it...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negTim>700 
   gamMission(slot)=14 : gamTarget(slot)=gamProject(slot)
   gamDeadline(slot)=GetDate()+(charContract(gamCrew(slot,1))-1)
   go=1
  EndIf
 EndIf
 ;74. MISSION 15: GET A DEAL!
 If negTopic=74
  If negTim>350 And negTim<650
   Speak(2,1)
   Outline("We can't support you forever! If you don't sign with",x,y,50,50,50,250,250,250)
   Outline("a major studio soon then we'll have to let you go...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negTim>700 Then gamMission(slot)=15 : gamDeadline(slot)=GetDate()+6 : go=1
 EndIf
 ;75. MISSION 16: COMPLETE PROJECT (early)!
 If negTopic=75
  If negTim>350 And negTim<650
   Speak(2,1)
   Outline("From what i can gather, '"+projTitle$(slot,gamProject(slot))+"' is finished?",x,y,50,50,50,250,250,250)
   Outline("Release the damn project soon or i'll release YOU!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negTim>700 
   gamMission(slot)=16 : gamTarget(slot)=gamProject(slot)
   gamDeadline(slot)=GetDate()+4 : go=1
  EndIf
 EndIf
 ;76. MISSION 17: ATTAIN FEMALE CHARACTER
 If negTopic=76
  If negTim>350 And negTim<650
   Speak(2,1)
   Outline("Your sexist regime is excluding the female market!",x,y,50,50,50,250,250,250)
   Outline("Balance the crew out soon or i'll get rid of you all...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negTim>700 Then gamMission(slot)=17 : gamDeadline(slot)=GetDate()+4 : go=1
 EndIf
 ;77. MISSION 18: ATTAIN BLACK CHARACTER
 If negTopic=77
  If negTim>350 And negTim<650
   Speak(2,1)
   Outline("Your racist regime is excluding the ethnic market!",x,y,50,50,50,250,250,250)
   Outline("Sign a black face soon or i'll get rid of you all...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negTim>700 Then gamMission(slot)=18 : gamDeadline(slot)=GetDate()+4 : go=1
 EndIf 
 ;-------------------------- MISSION REACTIONS ---------------------------------
 ;80. MISSION ACCOMPLISHED!
 If negTopic=80
  If negTim>25 And negTim<325
   Speak(2,3)
   Outline("Congratulations, "+charName$(gamCrew(slot,1))+"! You followed my",x,y,50,50,50,250,250,250)
   Outline("advice and made the production better than ever...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negTim>350 And negTim<650
   Speak(2,3)
   Outline("As a reward for your struggle, here's a $"+GetFigure$(negPayOff)+" bonus!",x,y,50,50,50,250,250,250)
   Outline("I'll still be watching you though, so don't let things slip...",x,y+35,50,50,50,250,250,250)
   If charged=0 Then PlaySound sCash : charged=1
  EndIf
  If negTim>700 Then gamMission(slot)=0 : go=1
 EndIf
 ;81. MISSION FAILED! (LABEL)
 If negTopic=81
  If negTim>25 And negTim<325
   Speak(2,1)
   Outline("Well, "+charName$(gamCrew(slot,1))+", your time is up and",x,y,50,50,50,250,250,250)
   Outline("you've blatantly failed to follow my advice!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negTim>350 And negTim<650
   Speak(2,1) : ChannelPitch chTheme,40000
   Outline("Unfortunately for you, i wasn't bluffing: YOU'RE FIRED!",x,y,50,50,50,250,250,250)
   Outline("We only deal with producers that can deliver the goods...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negTim>700 Then gamMission(slot)=0 : go=1
 EndIf 
 ;82. MISSION FAILED! (UNDERGROUND)
 If negTopic=82
  If negTim>25 And negTim<325
   Speak(2,1)
   Outline("Well, "+charName$(gamCrew(slot,1))+", your time is up and it",x,y,50,50,50,250,250,250)
   Outline("looks like you've failed to deliver the goods...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negTim>350 And negTim<650
   Speak(2,1) : ChannelPitch chTheme,40000
   Outline("Unfortunately, this is the end of the road for you.",x,y,50,50,50,250,250,250)
   Outline("There's nothing else i can do for your career...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negTim>700 Then gamMission(slot)=0 : go=1
 EndIf  
 ;---------- OPTION BOX ---------------
 If negStage=1 And negVerdict=0
  SetFont font(1)
  If foc=1 Then Speak(1,3)
  If foc=2 Then Speak(1,1)
  DrawOption(1,x,y,optionA$,"",0,0)
  DrawOption(2,x,y+35,optionB$,"",0,0)
  ;stat reminders
  If negTopic=31 Then DrawProfile(gamCrew(slot,negVariable),-1,-1,1)
  If negTopic<>31
   If (negPayOff>0 Or negChar=fedOwner(fed)) And negTopic<>37 And negTopic<>38
    DrawProfile(gamCrew(slot,1),-1,-1,1)
   Else
    DrawProfile(negChar,-1,-1,1)
   EndIf
  EndIf
  ;scene reminder
  If negTopic=6 Or negTopic=10 Or negTopic=11 Or negTopic=37
   If sceneState(slot,gamProject(slot),negVariable)>0
    DrawImage gScript,x-210,y+22
    DrawImage gStars(sceneDir(slot,gamProject(slot),negVariable)),x-210,y+7
    DrawImage gHearts(sceneWri(slot,gamProject(slot),negVariable)),x-210,y+37
    DrawImage sceneShot(negVariable),x+215,y+17
   EndIf
  EndIf
 EndIf
 ;offset camera
 If negStage<>1 And negTim>10 And negSubStage=0 Then camFoc=2
 If negStage<>1 And negTim>335 And negSubStage=1 Then camFoc=2
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect 
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;free entities
ChannelVolume chTheme,1.0
FreeEntity world
FreeEntity cam 
FreeEntity camPivot
FreeEntity dummy
FreeEntity light
For cyc=1 To no_plays
 FreeEntity p(cyc)
Next
;risk tantrum if denied
If negTopic<30 And negVerdict=-1 And charVariable(negChar,slot)=0
 If charHap(negChar)+charAtt(negChar)<120 Then charVariable(negChar,slot)=6
EndIf
;execute character sale
If negTopic=31 And negVerdict=1
 Trade(gamCrew(slot,negVariable),fed)
 GetNewContract(gamCrew(slot,negVariable))
 RemoveMember(gamCrew(slot,negVariable))
 negPayOff=0
EndIf
;pay in bonus
If negPayOff>0 And negVerdict=1 And negTopic=>31 And negTopic=<36 Then Finances(0,3)
If negPayOff>0 And negTopic=80 Then Finances(0,3)
;dismissed from label
If negTopic=81
 For count=1 To CountCrew()
  If fedSize(5)<fedLimit Then Trade(gamCrew(slot,count),5)
  If fedSize(5)=>fedLimit Then gamCrew(slot,count)=0
 Next
 gamStudio(slot)=5
 charSalary(gamCrew(slot,1))=1000
 charRoyals(gamCrew(slot,1))=20
 charContract(gamCrew(slot,1))=0
 ResetSchedule(GetDate(),1) 
EndIf
;proceed
screen=9
;detour to re-write
If negTopic=6 And negVerdict=1
 For char=1 To no_chars
  charSelected(char)=0
  If char=gamCrew(slot,1) Or char=negChar Then charSelected(char)=1
 Next
 gamScene=negVariable
 screen=23 : WriteScene()
 charWorked(pChar(1))=0
 charWorked(pChar(2))=0
EndIf
;detour to retirement!
If (negTopic=30 And negVerdict=1) Or negTopic=82 Then screen=16
End Function

;AFFECT ATTITUDE 
Function AffectAttitude(char,range)
 If range>0
  If charAtt(char)<99 Then charAtt(char)=charAtt(char)+Rnd(0,range/2)
  If charHap(char)<99 Then charHap(char)=charHap(char)+Rnd(1,range)
 Else
  charAtt(char)=charAtt(char)+Rnd(range/2,0)
  charHap(char)=charHap(char)+Rnd(range,-1)
 EndIf
End Function

;IMPORT SCENE
Function ImportScene(char,scene)
 ;activate scene
 If sceneState(slot,gamProject(slot),scene)<1 Then sceneState(slot,gamProject(slot),scene)=1
 ;get entertainment
 ranger=charDir(char)/20
 If ranger<1 Then ranger=1
 value=Rnd(ranger,5)
 sceneDir(slot,gamProject(slot),scene)=value
 sceneDirector(slot,gamProject(slot),scene)=char
 ;get artistry
 ranger=charWri(char)/20
 If ranger<1 Then ranger=1 
 value=Rnd(ranger,5)
 sceneWri(slot,gamProject(slot),scene)=value
 sceneWriter(slot,gamProject(slot),scene)=char
End Function

;GET RANDOM CHARACTER
Function GetRandomChar()
 Repeat
  char=Rnd(1,no_chars)
 Until CrewMember(char,0)=0 And charStudio(char)=<4
 Return char
End Function