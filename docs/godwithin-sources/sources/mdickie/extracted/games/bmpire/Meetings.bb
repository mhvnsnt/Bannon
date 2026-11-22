;///////////////////////////// BOOKING MPIRE /////////////////////////////
;---------------------- MEETINGS & NEGOTIATIONS --------------------------

;////////////// FIND OPENING NIGHT MEETINGS //////////////////////
Function FindMeetings()
 ;----- PURCHASE OFFERS ----------
 negTopic=0 : negChar=0 : fed=Rnd(1,6)
 randy=Rnd(0,fedSize(fed))
 If randy=<5 And fed<>gamFed And fedSize(fed)<50 And fedBank(fed)>0 And fedSize(gamFed)>5 And fedBooker(fed)>0
  negTopic=2
 EndIf
 ;find subject
 If negTopic=2
  its=0
  Repeat
   satisfied=1
   negChar=fedRoster(gamFed,Rnd(1,fedSize(gamFed)))
   randy=Rnd(0,1)
   If randy=0 And charPop(negChar)<fedPop(fed)-(fedPop(fed)/3) Then satisfied=0
   randy=Rnd(0,1)
   If randy=0 And charContract(negChar)>10 Then satisfied=0
   If negChar=gamChar Or charContract(negChar)=0 Or charInjured(negChar)>4 Then satisfied=0
   its=its+1
   If its>1000 Then satisfied=1 : negChar=0
  Until satisfied=1
 EndIf
 ;go into negotiations
 If negTopic=2 And negChar>0 Then screen=22 : ContractSale()
 ;------- EXTERNAL MEETINGS -----------
 negTopic=0 : fed=gamFed : negChar=62
 ;find an event
 randy=Rnd(0,18)
 If randy=<1 And gamSchedule(GetDate())=<45 And gamProduce(5)=1 Then negChar=62 : negTopic=3 ;stage charity?
 If randy=2 And gamSchedule(GetDate())=<45 And gamProduce(5)=1
  negChar=62 : negTopic=4 ;stage inter-promotional?
  Repeat
   negChar=fedBooker(Rnd(1,6))
  Until negChar>0 And negChar<>gamChar
 EndIf
 randy=Rnd(0,60)
 If randy=0 Then negChar=62 : negTopic=34 ;power failure!
 If randy=1 Then negChar=62 : negTopic=66 ;ticket mix-up!
 randy=Rnd(0,100)
 If randy=0 And fedBank(fed)>50000 Then negChar=13 : negTopic=61 ;want a game?
 randy=Rnd(0,fedRep(fed))
 If randy=0 And fedBank(fed)>0 Then negChar=62 : negTopic=67 ;copycat scandal!
 randy=Rnd(0,20)
 If randy=0 And fedBank(fed)>0 Then negChar=213 : negTopic=68 ;gangster shake down!
 randy=Rnd(0,4)
 If randy=0 And GetDate()=<45
  negChar=62 : negTopic=Rnd(71,79) ;piracy checks
 EndIf
 ;>>>missions!<<<
 If gamMission=0 And GetDate()=<38
  randy=Rnd(0,50)
  If randy=0 And fedPop(fed)<95 Then negChar=62 : negTopic=37 ;popularity challenge 
  If randy=1 And fedRep(fed)<80 Then negChar=62 : negTopic=38 ;reputation challenge 
  If randy=2 And fedSize(fed)=<40 Then negChar=62 : negTopic=39 ;roster challenge
  If randy=3 
   negChar=62 : negTopic=40 ;find certain character
   Repeat
    gamMissValue=Rnd(1,no_chars)
   Until charFed(gamMissValue)<>gamFed And charFed(gamMissValue)<9
  EndIf
  If randy=4 
   negChar=62 : negTopic=41 ;get rid of certain character
   Repeat
    gamMissValue=fedRoster(fed,Rnd(1,fedSize(fed)))
   Until gamMissValue<>gamChar
  EndIf
  If randy=5 And CountProduce()=<9 Then negChar=62 : negTopic=42 ;attain productions
  randy=Rnd(0,1)
  If randy=0 And gamSuccess=-1 Then negChar=62 : negTopic=81 ;cut a profit!
  If fedPop(fed)=<45 Then negChar=62 : negTopic=37 ;compulsary popularity threat 
  If fedBank(fed)<0 Then negChar=62 : negTopic=43 ;get out of debt!
  If showRank(fed)>1 And showOldRank(fed)=1 Then negChar=62 : negTopic=44 ;regain top spot! 
 EndIf
 ;**>urgent<**
 If gamSchedule(GetDate())=3 And gamProduce(5)=1 Then negChar=62 : negTopic=2 ;stage tribute?
 ;mission resolves!
 If gamMission=1 And fedPop(fed)=>gamMissValue Then negChar=62 : negTopic=45
 If gamMission=2 And fedRep(fed)=>gamMissValue Then negChar=62 : negTopic=45 
 If gamMission=3 And fedSize(fed)=>gamMissValue Then negChar=62 : negTopic=45
 If gamMission=4 And charFed(gamMissValue)=gamFed Then negChar=62 : negTopic=45 
 If gamMission=5 And charFed(gamMissValue)<>gamFed Then negChar=62 : negTopic=45
 If gamMission=6 And CountProduce()=>gamMissValue Then negChar=62 : negTopic=45 
 If gamMission=7 And fedBank(fed)=>gamMissValue Then negChar=62 : negTopic=45 
 If gamMission=8 And showRank(fed)=1 Then negChar=62 : negTopic=45 
 If gamMission=9 And gamSuccess=1 Then negChar=62 : negTopic=45 
 If negTopic>0 Then screen=23 : Meeting()
 ;------- INTERNAL MEETINGS -----------
 ;wrestler suggestions
 RiskMeeting(1)
 ;------- DONE --------
 If gamSchedule(GetDate())>0 Then screen=11 Else screen=17
End Function

;//////////// RISK SPONTANEOUS MEETINGS //////////////////////////
Function RiskMeeting(chance)
 negTopic=0 : fed=gamFed
 Repeat
  negChar=fedRoster(fed,Rnd(1,fedSize(fed)))
 Until negChar<>gamChar
 ;find an event
 randy=Rnd(0,16*chance)
 If randy=0 And charHeel(negChar)=0 Then negTopic=-1 ;heel turn
 If randy=0 And charHeel(negChar)=1 Then negTopic=1 ;face turn
 If randy=1 And TitleHolder(negChar)=0 And fedChampWorld(fed)>0
  rando=Rnd(1,10) : champ=fedChampWorld(fed) 
  If rando=1 And charPop(negChar)>charPop(champ) Then negTopic=5 ;champion criticisms
  If rando=2 And charStr(negChar)>charStr(champ) Then negTopic=6 ;champion criticisms
  If rando=3 And charSkl(negChar)>charSkl(champ) Then negTopic=7 ;champion criticisms 
  If rando=4 And charAgl(negChar)>charAgl(champ) Then negTopic=8 ;champion criticisms
  If rando=5 And charStam(negChar)>charStam(champ) Then negTopic=9 ;champion criticisms
  If rando=6 And charCharm(negChar)>charCharm(champ) Then negTopic=10 ;champion criticisms
  If rando=7 And charTough(negChar)>charTough(champ) Then negTopic=11 ;champion criticisms
  If rando=8 And charRep(negChar)>charRep(champ) Then negTopic=12 ;champion criticisms
  If rando=9 And charAge(negChar)<charAge(champ) Then negTopic=13 ;champion criticisms
  If rando=10 And charAge(negChar)>charAge(champ) Then negTopic=14 ;champion criticisms
 EndIf
 If randy=2 And TitleHolder(negChar)=0 And fedChampInter(fed)>0 Then negTopic=15 ;inter shot
 If randy=3 And TitleHolder(negChar)=0 And fedChampTag1(fed)>0 And fedChampTag2(fed)>0 And charFriend(negChar)>0
  negTopic=16 ;tag title shot
 EndIf
 If randy=4 And TitleHolder(negChar)=0 And charFriend(negChar)=0
  negTopic=17 ;form tag team
  Repeat
   satisfied=1 : pChar(4)=fedRoster(fed,Rnd(1,fedSize(fed)))
   rando=Rnd(0,1)
   If rando=0 And charHeel(pChar(4))<>charHeel(negChar) Then satisfied=0
   If pChar(4)=negChar Or pChar(4)=gamChar Then satisfied=0
  Until satisfied=1
 EndIf
 If randy=5 And CountProduce()<14 
  Repeat
   negTopic=Rnd(20,33)
  Until gamProduce(negTopic-18)=0
 EndIf
 If randy=6 And fedBank(fed)>1000 And charStr(negChar)<80 Then negTopic=35 ;steroid request
 If randy=7 And fedBank(fed)>1000 And charHealth(negChar)<100 Then negTopic=36 ;pain killer request
 If randy=8 Then negTopic=Rnd(46,49) ;change move set
 If randy=9 And gamProduce(8)=1 Then negTopic=51 ;change music
 If randy=10 Then negTopic=50 ;change costume
 If randy=11 And charRealFriend(negChar)>0 And charFed(charRealFriend(negChar))<>gamFed And charFed(charRealFriend(negChar))<9 
  negTopic=57 ;hire ???
 EndIf
 If randy=12 And charRealEnemy(negChar)>0 And charFed(charRealEnemy(negChar))=gamFed
  negTopic=58 ;get rid of ???
 EndIf
 If randy=13 And CharPresent(negChar)=1 Then negTopic=59 ;take a vacation?
 If randy=14 And CharPresent(negChar)=1 And charCharm(negChar)=>70 Then negTopic=60 ;shoot a movie?
 If randy=15 And charHeel(negChar)=1 And charPop(negChar)=>70 And charCharm(negChar)=>50 And charRep(negChar)=<50 And fedBank(fed)>0
  negTopic=62 ;mutiny threat!
 EndIf
 If randy=15 And charHeel(negChar)=0 And charPop(negChar)=>70 And charCharm(negChar)=>50 And charRep(negChar)=>60 And fedBank(fed)>0 
  negTopic=63 ;locker room leader
 EndIf
 If randy=16 And charSalary(negChar)>0 And charRep(negChar)=>60 And fedBank(fed)=<10000
  negTopic=64 ;pay-cut offer
 EndIf
 ;proceed to meeting
 If negTopic<>0 Then screen=23 : Meeting()
End Function

;//////////////////// SET UP 3D OFFICE /////////////////////////////////////
Function PrepareMeeting()
 ;fool proof
 If fed<1 Then fed=1 
 If fed>9 Then fed=9
 ;camera & atmos
 dummy=CreatePivot()
 camPivot=CreatePivot()
 cam=CreateCamera()
 CameraViewport cam,0,0,GraphicsWidth(),GraphicsHeight()
 If camFoc=1 Then camX#=-75 : camZ#=672 : camY#=30
 If camFoc=2 Then camX#=-135 : camZ#=770 : camY#=40
 camType=1 : camSpeed#=0.5
 PositionEntity cam,camX#,camY#,camZ#
 camTemper=0 : camTempFoc=0
 AmbientLight 210,200,180
 light=CreateLight(1) 
 PositionEntity light,-95,45,700
 LightColor light,180,180,180
 If negSetting=1 Then camX#=325 : camZ#=805 : camY#=45
 camOldX#=camX# : camOldZ#=camZ# : camOldY#=camY#
 ;arena
 arena=LoadAnimMesh("world/arena/arena.3ds")
 RotateEntity arena,0,270,0
 EntityOrder arena,9
 tPicture1=LoadTexture("gfx/fed"+fed+".bmp") 
 EntityTexture FindChild(arena,"Picture01"),tPicture1 
 EntityTexture FindChild(arena,"Picture02"),tVideo(1)
 EntityTexture FindChild(arena,"Picture03"),tVideo(2)
 ;props
 iType(1)=1 : iType(2)=5 : iType(3)=5
 iType(4)=7 : iType(5)=7 : iType(6)=18
 If negSetting=1 Then iType(1)=17
 For cyc=1 To 6
  i(cyc)=LoadAnimMesh(iDir$(iType(cyc))+".3ds")
  If iType(cyc)=5 Then ScaleEntity i(cyc),0.35,0.35,0.35 Else ScaleEntity i(cyc),0.4,0.4,0.4
  If iType(cyc)=17 ;metal table
   EntityTexture FindChild(i(cyc),"Table01"),tMetal1
   EntityTexture FindChild(i(cyc),"Table02"),tMetal1
  EndIf
 Next
 PositionEntity i(1),-95,2.2,720 : RotateEntity i(1),0,0,0 
 PositionEntity i(2),-95,1.4,740 : RotateEntity i(2),0,0,0 
 PositionEntity i(3),-103,1.4,689 : RotateEntity i(3),0,170,0 
 PositionEntity i(4),-143,2.2,805 : RotateEntity i(4),0,180,0 
 PositionEntity i(5),-58,2.2,805 : RotateEntity i(5),0,180,0 
 PositionEntity i(6),-58,2.2,575 : RotateEntity i(6),0,0,0 
 If negSetting=1
  PositionEntity i(1),260,2.2,720 : RotateEntity i(1),0,0,0 
  PositionEntity i(2),265,1.4,702 : RotateEntity i(2),0,190,0 
 EndIf
 ;get actors
 no_plays=2 : matchRef=2
 If screen=23 ;meeting
  pChar(1)=negChar : pChar(2)=gamChar 
  If charManager(negChar)>0 Then no_plays=3 : pChar(3)=charManager(negChar)
  If negChar=fedBooker(charFed(negChar)) And fedChampWorld(charFed(negChar))>0 Then no_plays=3 : pChar(3)=fedChampWorld(charFed(negChar))
 EndIf
 If screen=24 ;buy wrestler
  pChar(1)=negChar : pChar(2)=gamChar
  If charFed(negChar)<>fed Then no_plays=3 : pChar(3)=fedBooker(charFed(negChar))
 EndIf
 If screen=22 ;sell wrestler
  pChar(1)=gamChar : pChar(2)=fedBooker(fed)
  no_plays=3 : pChar(3)=negChar
 EndIf
 pX#(1)=-102 : pY#(1)=2.25 : pZ#(1)=694 : pYA#(1)=-10
 pX#(2)=-95 : pY#(2)=2.25 : pZ#(2)=735 : pYA#(2)=170
 pX#(3)=-115 : pY#(3)=2.2 : pZ#(3)=685 : pYA#(3)=-30
 If negSetting=1
  pX#(1)=265 : pY#(1)=2.2 : pZ#(1)=777 : pYA#(1)=235
  pX#(2)=280 : pY#(2)=2.2 : pZ#(2)=781 : pYA#(2)=125 
 EndIf
 ;PREPARE COSTUME CHANGE
 If screen=23 And negTopic=50
  ;back-up current costume
  charHairStyle(0,1)=charHairStyle(negChar,1)
  charHat(0,1)=charHat(negChar,1)
  charSpecs(0,1)=charSpecs(negChar,1)
  charHair(0,1)=charHair(negChar,1)
  charFace(0,1)=charFace(negChar,1)
  charBody(0,1)=charBody(negChar,1)
  charArms(0,1)=charArms(negChar,1)
  charLegs(0,1)=charLegs(negChar,1)
  ;copy idol
  randy=Rnd(0,5)
  If randy=0 Then charHairStyle(negChar,1)=Rnd(0,no_hstyles)
  ;randy=Rnd(0,8)
  ;If randy=0 Then charFace(negChar,1)=Rnd(26,34)
  Repeat
   idol=Rnd(1,no_chars)
  Until GetRace(idol)=GetRace(negChar) And idol<>negChar
  charBody(negChar,1)=charBody(idol,1)
  charArms(negChar,1)=charArms(idol,1)
  charLegs(negChar,1)=charLegs(idol,1)
  charHat(negChar,1)=0 : charSpecs(negChar,1)=0
 EndIf
 ;LOAD MODELS
 For cyc=1 To no_plays
  If pChar(cyc)=0 Then pChar(cyc)=Rnd(1,no_chars)
  If screen=23 And negTopic=50 And pChar(cyc)=negChar Then coz=1 Else coz=2
  p(cyc)=LoadAnimMesh("model/bodies/body"+charModel(pChar(cyc),coz)+".3ds");0
  scaler#=charHeight(pChar(cyc))*0.0025
  ScaleEntity p(cyc),0.37+scaler#,0.37+scaler#,0.37+scaler#
  Seq(305)=LoadAnimSeq(p(cyc),"model/sequences/taunts.3ds") ;source
  If negSetting=0 And cyc=1 Then Seq(1)=ExtractAnimSeq(p(cyc),2085,2115,Seq(305)) ;sitting still
  If negSetting=0 And cyc=2 Then Seq(1)=ExtractAnimSeq(p(cyc),4490,4520,Seq(305)) ;hands on desk
  If negSetting=1 And cyc<>3 Then Seq(1)=ExtractAnimSeq(p(cyc),2400,2460,Seq(305)) ;standing speech
  If cyc=3 Then Seq(1)=ExtractAnimSeq(p(cyc),375,470,Seq(305)) ;hands on hips
  Animate p(cyc),1,Rnd(0.1,0.3),Seq(1),0
  If cyc=3 Then Animate p(cyc),1,0.15,Seq(1),0
  EntityOrder p(cyc),8
  GetLimbs(cyc)
  ApplyCostume(cyc,pChar(cyc),coz)
  GetAccessories(cyc,pChar(cyc),coz) 
  For count=19 To no_weapLimbs
   HideEntity pLimb(cyc,count)
  Next
  PositionEntity p(cyc),pX#(cyc),pY#(cyc),pZ#(cyc)
  RotateEntity p(cyc),0,pYA#(cyc),0
  pHeel(cyc)=charHeel(pChar(cyc))
  pProjection(cyc)=0
 Next
End Function

;//////////////////////// 23. MEETING PROCESS ///////////////////////////////
Function Meeting()
;get setting
negSetting=0 ;(0=office,1=lockers)
If negTopic=18 Or negTopic=19 Or negTopic=35 Or negTopic=36 Then negSetting=1
If negTopic=>46 And negTopic=<56 Then negSetting=1
If negTopic=65 Or negTopic=70 Then negSetting=1
If negSetting=0 Then Loader("Please Wait","Entering booker's office...")
If negSetting=1 Then Loader("Please Wait","Entering locker room...")
camFoc=1
PrepareMeeting()
ChannelVolume chSong,0.5
;meeting potential
negPayOff=1000
If negTopic=60 Or negTopic=61 Then negPayOff=50000
If negTopic=67 Then negPayOff=100000
If negTopic=62 Or negTopic=63 
 negPayOff=charSalary(negChar)*10
 If negPayOff<1000 Then negPayOff=1000
EndIf
If negTopic=68 Then negPayOff=fedBank(fed)/5
If negTopic=69 Then negPayOff=entHardTotal*100
negPayOff=RoundOff(negPayOff,10)
If negPayOff<1000 Then negPayOff=1000
gamIncome=fedBank(fed)
;idol character
If negTopic=>46 And negTopic=<51
 Repeat
  pChar(4)=Rnd(1,no_chars)
 Until pChar(4)<>negChar 
EndIf
;FPS
period=1000/FPS  
time=MilliSecs()-period
;MAIN LOOP
negTim=0 : negStage=0 : negVerdict=0 : negGangster=0
keytim=0 : go=0 : gotim=0 : foc=1 : charged=0 : charged2=0
While go=0

	Cls
	Repeat
		elapsed=MilliSecs()-time
	Until elapsed

	;how many 'frames' have elapsed	
	ticks=elapsed/period
	
	;fractional remainder
	tween#=Float(elapsed Mod period)/Float(period)
	
For k=1 To ticks
	time=time+period
	;If k=ticks Then CaptureWorld
	
	;portal
	If KeyDown(keyEscape) Or KeyDown(keyProceed) Or JoyDown(1) Or MouseDown(1)
	 If negStage<>1 And keytim=0 Then negTim=negTim+100 : PlaySound sMenuBrowse : keytim=10
	EndIf 
	If negStage=2 And negTim>300 Then go=1
	;CHOICE
	keytim=keytim-1
	If keytim<1 Then keytim=0 
	If keytim=0 And negStage=1
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=6
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=6
	 If foc<1 Then foc=1
	 If foc>2 Then foc=2
	 If KeyDown(keyProceed) Or JoyDown(1) Or MouseDown(1)
	  PlaySound sMenuGo : negStage=2 : negTim=10 : keytim=10
	  If foc=1 Then negVerdict=1
	  If foc=2 Then negVerdict=-1
	 EndIf
	EndIf
	
	;SPEAKING
	negTim=negTim+1
	For cyc=1 To no_plays
	 FacialExpressions(cyc)
	Next
	;CAMERA
	Camera()
	;If negSetting=0 And camZ#<705 Then camZ#=705
	PointEntity light,p(1)
	
UpdateWorld
Next  
RenderWorld 1

;DISPLAY
SetFont font3
r1=100 : g1=100 : b1=100
r2=250 : g2=250 : b2=250
x=400 : y=520 : promoCam=1
pSpeaking(1)=0 : pSpeaking(2)=0 : pSpeaking(3)=0
;TOPICS
;1. Turn Heel?
If negTopic=-1
 optionA$="Yes, turn Heel!" : optionB$="No, stay Face..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(1,0,0)
  OutlineS("Hi, "+charName$(gamChar)+". Sorry to bother you, but",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("i'd like to discuss my character's direction...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(1,0,1)
  OutlineS("Would it be possible to start booking me as a Heel?",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("I think i'd be much more effective in that role!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(1,0,0) : charHeel(negChar)=1
  OutlineS("Alright! Don't worry about the fans accepting me.",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("I've already been sewing the seeds for a turn...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(1,0,1)
  OutlineS("Oh... well that's too bad. I guess i'll just",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("have to make the most of my current role...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
EndIf
;1. Turn Face?
If negTopic=1
 optionA$="Yes, turn Face!" : optionB$="No, stay Heel..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(1,0,0)
  OutlineS("Hi, "+charName$(gamChar)+". Sorry to bother you, but",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("i'd like to discuss my character's direction...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(1,0,0)
  OutlineS("Would it be possible to start booking me as a Face?",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("I think i'd be much more effective in that role!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(1,0,0) : charHeel(negChar)=0
  OutlineS("Alright! Don't worry about the fans accepting me.",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("I've already been sewing the seeds for a turn...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(1,0,1)
  OutlineS("Oh... well that's too bad. I guess i'll just",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("have to make the most of my current role...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
EndIf
;2. Stage Tribute?
If negTopic=2
 g=GetGender(fedRoster(9,fedSize(9)))
 optionA$="Yes, pay tribute..." : optionB$="No, forget it!"
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(1,0,1)
  OutlineS("Hello, "+charName$(gamChar)+". I'm sure you heard about",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("the tragic death of "+charName$(fedRoster(9,fedSize(9)))+"?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(1,0,0)
  OutlineS("Well, we at the TV Network would like you to stage",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("a special tribute show in "+Lower$(His$(g))+" honour!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(1,0,0)
  OutlineS("You wouldn't earn a dime, since it's all for the memorial",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("fund, but i'm sure you'd like to pay your respects?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(1,0,0)
  OutlineS("Excellent! That's very gracious of you. Now let's",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("make sure the show does "+charName$(fedRoster(9,fedSize(9)))+" proud...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(1,0,1)
  If charged=0
   gamSchedule(GetDate())=1 : PlaySound sCrowd(3)
   fedPop(fed)=fedPop(fed)-1 : fedRep(fed)=fedRep(fed)-Rnd(1,5)
   charged=1
  EndIf
  OutlineS("WHAT?! You care more about 'money' than paying respect",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("to a fellow wrestler?! This is going to look bad...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
EndIf
;3. Stage Charity Event?
If negTopic=3
 optionA$="Yes, book the event..." : optionB$="No, forget it!"
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(1,0,0)
  OutlineS("Hello, "+charName$(gamChar)+". I'd like to talk to",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("you about staging a special charity event...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(1,0,0)
  OutlineS("It's something that the Wrestling MPire encourages,",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("and we at the TV Network are happy to support it!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(1,0,0)
  OutlineS("You wouldn't earn a dime, since it's all for the charity",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("fund, but i'm sure you'd like to participate?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(1,0,0)
  If charged=0 Then gamSchedule(GetDate()+3)=4 : charged=1
  OutlineS("Good, this is what wrestling is really about!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("Prepare to stage the show in a few weeks time...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(1,0,1)
  If charged=0 
   PlaySound sCrowd(3) : fedPop(fed)=fedPop(fed)-1
   fedRep(fed)=fedRep(fed)-Rnd(1,5) : charged=1
  EndIf
  OutlineS("WHAT?! You can't spare a single week's profit to make",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("the world a better place?! This is going to look bad...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
EndIf
;4. Stage Inter-Promotional Event?
If negTopic=4
 optionA$="Yes, book the event!" : optionB$="No, forget it..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(1,0,1)
  OutlineS("Hey, "+charName$(gamChar)+", we at "+fedName$(charFed(negChar)),x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("challenge YOU to an inter-promotional contest!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(1,0,1)
  OutlineS("If you've got the guts, you'll place YOUR best guys",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("against MINE in a series of mind-blowing matches!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(1,0,1)
  OutlineS("One by one, we'll tear your pathetic champions up -",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("and the whole world will know that we're the best!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 And negTim<1100
  PassTheMic(1,0,1)
  OutlineS("So what d'you say? Will you accept our challenge, or",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("are you gonna chicken out like the bitches you are?!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>1125 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(1,0,1)
  If charged=0 Then PlaySound sCrowd(7) : gamSchedule(GetDate()+3)=4+charFed(negChar) : charged=1
  OutlineS("Excellent! In just a few weeks time, we're gonna",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("march into war and destroy "+fedName$(fed)+"!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(1,0,1)
  If charged=0 
   PlaySound sCrowd(8) : fedPop(fed)=fedPop(fed)-1
   fedRep(fed)=fedRep(fed)-1 : charged=1
  EndIf
  OutlineS("Hahaha! You're shaking at the very idea of a battle!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("I guess you weren't a worthy opponent afterall...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
EndIf
;5-14. Title Requests
If negTopic=>5 And negTopic=<14
 g=GetGender(fedChampWorld(fed))
 optionA$="Yes, push the angle!" : optionB$="No, forget it..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(1,0,0)
  OutlineS("Hi, "+charName$(gamChar)+". Sorry to bother you,",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("but i'd like to make some suggestions...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550 And negTopic=5
  PassTheMic(1,0,1)
  OutlineS("I think that "+charName$(fedChampWorld(fed))+" is too unpopular",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("to be the World champion! Can't i get a shot?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550 And negTopic=6
  PassTheMic(1,0,1)
  OutlineS("I don't think "+charName$(fedChampWorld(fed))+" is strong enough",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("to be the World champion! Can't i get a shot?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550 And negTopic=7
  PassTheMic(1,0,1)
  OutlineS("I don't think "+charName$(fedChampWorld(fed))+" is talented enough",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("to be the World champion! Can't i get a shot?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550 And negTopic=8
  PassTheMic(1,0,1)
  OutlineS("I don't think "+charName$(fedChampWorld(fed))+" is agile enough",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("to be the World champion! Can't i get a shot?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550 And negTopic=9
  PassTheMic(1,0,1)
  OutlineS("I don't think "+charName$(fedChampWorld(fed))+" is fit enough",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("to be the World champion! Can't i get a shot?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550 And negTopic=10
  PassTheMic(1,0,1)
  OutlineS("I don't think "+charName$(fedChampWorld(fed))+" is charismatic enough",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("to be the World champion! Can't i get a shot?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550 And negTopic=11
  PassTheMic(1,0,1)
  OutlineS("I don't think "+charName$(fedChampWorld(fed))+" is tough enough",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("to be the World champion! Can't i get a shot?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550 And negTopic=12
  PassTheMic(1,0,1)
  OutlineS("I think that "+charName$(fedChampWorld(fed))+" is too unreliable",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("to be the World champion! Can't i get a shot?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550 And negTopic=13
  PassTheMic(1,0,1)
  OutlineS("I think that "+charName$(fedChampWorld(fed))+" is too old",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("to be the World champion! Can't i get a shot?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550 And negTopic=14
  PassTheMic(1,0,1)
  OutlineS("I don't think "+charName$(fedChampWorld(fed))+" is old enough",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("to be the World champion! Can't i get a shot?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(1,0,0)
  OutlineS("Even if i don't get a run with the title, we could",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("hide "+Lower$(His$(g))+" weaknesses by placing me in the picture...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(1,0,0) : BecomeEnemies(negChar,fedChampWorld(fed))
  OutlineS("Fantastic! Let's take it into the ring as soon as",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("possible! We've got some great matches ahead...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(1,0,1)
  OutlineS("NO?! Well, good luck with the current champion!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS(He$(g)+"'s doing more harm to the company than good...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
EndIf
;15. Inter Title Shot
If negTopic=15
 g=GetGender(fedChampInter(fed))
 optionA$="Yes, push the angle!" : optionB$="No, forget it..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(1,0,0)
  OutlineS("Hi, "+charName$(gamChar)+". Sorry to bother you,",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("but i'd like to make some suggestions...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(1,0,1)
  OutlineS("I think that "+charName$(fedChampInter(fed))+" makes a pathetic",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("Inter champion! Everybody knows i would be better...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(1,0,0)
  OutlineS("Book me in an angle for the championship, and i'll",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("bring the division to life! What d'you say?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(1,0,0) : BecomeEnemies(negChar,fedChampInter(fed))
  OutlineS("Fantastic! Let's take it into the ring as soon as",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("possible! We've got some great matches ahead...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(1,0,1)
  OutlineS("NO?! Well, good luck with the current champion!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS(He$(g)+"'s making the Inter title a laughing stock...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
EndIf 
;16. Tag Title Shot
If negTopic=16
 optionA$="Yes, push the angle!" : optionB$="No, forget it..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(1,0,0)
  OutlineS("Hi, "+charName$(gamChar)+". Sorry to bother you,",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("but i'd like to make some suggestions...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(1,0,1)
  OutlineS(charName$(fedChampTag1(fed))+"'s team aren't worthy to hold",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("the Tag championships! We need some new blood...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(1,0,0)
  OutlineS("Me and "+charName$(charFriend(negChar))+" have been working",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("well together! Can't we get a shot at the titles?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(1,0,0) : BecomeTeam(negChar,charFriend(negChar))
  BecomeEnemies(negChar,fedChampTag1(fed))
  BecomeEnemies(charFriend(negChar),fedChampTag2(fed))
  OutlineS("Cool! I can't wait to tell "+charName$(charFriend(negChar))+"!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("We're gonna make Tag Team wrestling great again...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(1,0,1)
  OutlineS("NO?! Well, good luck with the current champions!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("They're giving the Tag Team division a bad name...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
EndIf
;17. Tag Team Formation
If negTopic=17
 g=GetGender(pChar(4))
 optionA$="Yes, form the team!" : optionB$="No, forget it..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(1,0,0)
  OutlineS("Hi, "+charName$(gamChar)+". Sorry to bother you,",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("but i'd like to make some suggestions...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(1,0,0)
  OutlineS("I've been enjoying "+charName$(pChar(4))+"'s matches,",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("and i'd love to work with "+Him$(g)+" some time soon!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(1,0,0)
  OutlineS("I know we'd make a great Tag Team! Do you think",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("you could start booking us together on the show?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(1,0,0) : BecomeTeam(negChar,pChar(4))
  OutlineS("Great! I'm sure "+charName$(pChar(4))+" will be excited too!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("We'll both benefit from the team - and so will the fans...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(1,0,1)
  OutlineS("You don't think we'd work well together? Alright,",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("maybe we'll work AGAINST each other instead!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
EndIf
;18. Feud from interference
If negTopic=18
 optionA$="Yes, start a feud!" : optionB$="No, forget it..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(1,0,0)
  OutlineS("Hey, "+charName$(gamChar)+", that interference from",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS(charName$(pChar(4))+" was pretty cool, huh?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(1,0,1)
  OutlineS("So what d'you say we start an angle based on it?!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("I figure i should be pretty mad at "+charName$(pChar(4))+"!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(1,0,0) : BecomeEnemies(negChar,pChar(4))
  If charHeel(negChar)=1 And charHeel(pChar(4))=1 Then charHeel(negChar)=0
  If charHeel(negChar)=0 And charHeel(pChar(4))=0 Then charHeel(pChar(4))=1
  OutlineS("Cool! I'll talk to "+charName$(pChar(4))+" about the idea.",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("There's gonna be a lot of heat on our next match!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(1,0,1)
  OutlineS("Come on! We're supposed to waste all of that heat?!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("OK, but i hope you know what you're doing...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
EndIf 
;19. Team from interference
If negTopic=19
 g=GetGender(pChar(4))
 optionA$="Yes, become friends!" : optionB$="No, forget it..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(1,0,0)
  OutlineS("Hey, "+charName$(gamChar)+", that interference from",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS(charName$(pChar(4))+" was pretty cool, huh?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(1,0,0)
  OutlineS(He$(g)+" helped me win the match, so i figure the two of",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("us should be friends now! What d'you think?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(1,0,0) : BecomeFriends(negChar,pChar(4)) : charHeel(negChar)=charHeel(pChar(4))
  OutlineS("Cool! I'll talk to "+charName$(pChar(4))+" about the idea.",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("The fans will go crazy for our little alliance!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(1,0,1)
  OutlineS("Come on! We're supposed to waste that opportunity?!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("The fans will be disappointed to see it go nowhere...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
EndIf
;20. Suggest Production
If negTopic=>20 And negTopic=<33
 optionA$="Yes, produce it!" : optionB$="No, forget it..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(1,0,0)
  OutlineS("Hi, "+charName$(gamChar)+". Sorry to bother you,",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("but i've got a suggestion for the company...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(1,0,1)
  OutlineS("I can't believe that "+fedName$(fed),x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("hasn't developed '"+prodName$(negTopic-18)+"' yet!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(1,0,1)
  OutlineS(prodDesc$(negTopic-18)+"...",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("What kind of promotion doesn't want that?!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 And negTim<1100
  PassTheMic(1,0,0)
  OutlineS("Just say the word, "+charName$(gamChar)+", and i'll",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("get the production crew to look into it...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>1125 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(1,0,0)
  If charged=0 Then gamProducer=negTopic-18 : PlaySound sProduce : charged=1
  OutlineS("I'm glad you agree! Production is the difference",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("between a good company and a GREAT company!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(1,0,1)
  OutlineS("NO?! You don't wanna bring this place up-to-date?!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("Fine, let's carry on living in the Dark Ages...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
EndIf 
;34. Power Failure!
If negTopic=34
 optionA$="Yes, cancel the show..." : optionB$="No, work through it!"
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(1,0,1)
  OutlineS("Hello, "+charName$(gamChar)+". I'm afraid i've got",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("some bad news about tonight's show...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(1,0,1)
  OutlineS("The city is suffering from a power failure at the",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("moment, so we won't be able to light the arena!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(1,0,1)
  OutlineS("Do you feel like working through the problem, or",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("would you rather we cancelled the entire show?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(1,0,0) : gamVariable=1 : gamSchedule(GetDate())=0
  OutlineS("Yes, i'm afraid that's the only sensible option.",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("Take the opportunity to prepare for next week's show...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(1,0,1) : gamVariable=1
  OutlineS("Seriously?! OK, it's your show - but i don't want",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("any horror stories coming out of the darkness...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
EndIf
;35. Steroid Request
If negTopic=35
 optionA$="Yes, prescribe steroids!" : optionB$="No, stay natural..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(1,0,1)
  OutlineS("Hey, "+charName$(gamChar)+", i'm feeling really",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("insecure about my physique these days...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(1,0,1)
  OutlineS("I just can't seem to make any progress at the gym!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("Do you think you could prescribe me some steroids?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(1,0,0)
  OutlineS("It would only cost the company $"+GetFigure$(negPayOff)+" - but the benefits",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("of making me a better athlete would be priceless!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(1,0,0) : charVariable(negChar)=2
  If charged=0 
   PlaySound sCash : fedBank(fed)=fedBank(fed)-negPayOff : charged=1
   charStr(negChar)=charStr(negChar)+Rnd(1,10) : charSkl(negChar)=charSkl(negChar)+Rnd(1,10)
   charAgl(negChar)=charAgl(negChar)+Rnd(1,10) : charStam(negChar)=charStam(negChar)+Rnd(1,10)
   charTough(negChar)=charTough(negChar)+Rnd(1,10) : charRep(negChar)=charRep(negChar)-Rnd(1,5)
   CheckStatLimits(negChar)
  EndIf
  If negTim>35 And charged2=0 Then PlaySound sImpact4 : charged2=1
  OutlineS("Great! Give me the shot right now! Haha, i'm gonna",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("become a true 'heavyweight' in this business!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(1,0,1)
  OutlineS("That's not fair! It's not my fault that i wasn't",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("born perfect! All i needed was that little boost...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=>1 Then ShowBank()
EndIf
;36. Pain Killer Request
If negTopic=36
 optionA$="Yes, use pain killers!" : optionB$="No, stay natural..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(1,0,1)
  OutlineS("Hey, "+charName$(gamChar)+", i've got to tell you",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("that my body isn't holding up too well these days...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(1,0,1)
  OutlineS("I feel terrible, and i'm aching 24 hours a day!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("Can't you prescribe some pain killers for me?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(1,0,0)
  OutlineS("It would only cost the company $"+GetFigure$(negPayOff)+" - but the boost",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("would give me enough energy to carry on wrestling!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(1,0,0) : charVariable(negChar)=1
  If charged=0 
   PlaySound sCash : fedBank(fed)=fedBank(fed)-negPayOff 
   charHealth(negChar)=200 : charged=1
  EndIf
  If negTim>35 And charged2=0 Then PlaySound sImpact4 : charged2=1
  OutlineS("Thank you! You may have saved my life! Aaahhh, i can",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("feel them working already! I feel much better...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(1,0,1)
  OutlineS("Come on! I can barely walk - let alone wrestle!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("I need those damn drugs to get through the day...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=>1 Then ShowBank()
EndIf
;37. MISSION: Attain Popularity
If negTopic=37
 optionA$="Yes, accept challenge..." : optionB$="No, leave me alone!"
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(1,0,1)
  OutlineS("Listen, "+charName$(gamChar)+". It seems you've been",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("getting a little too complacent for our liking...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(1,0,1)
  OutlineS("In the fickle world of television, you must push",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("yourself further at all times to stay ahead!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(1,0,1)
  OutlineS("We've decided to intervene by giving you an ultimatum:",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("Raise the popularity of this show by 5% - or you're out!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(1,0,0) : gamMission=1 : gamMissValue=fedPop(fed)+5 : gamMissTime=GetDate()+10
  OutlineS("I'm glad we share the same goals! We'll be keeping a",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("close eye on your progress over the next few months...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(1,0,1) : gamSchedule(GetDate())=0 : gamSchedule(GetDate()+1)=0
  gamSchedule(GetDate()+2)=0 : gamSchedule(GetDate()+3)=0
  OutlineS("You dare to disobey the Network?! FINE! We'll just pull",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("your show off the air until you learn some respect...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
EndIf
;38. MISSION: Attain Reputation
If negTopic=38
 optionA$="Yes, accept challenge..." : optionB$="No, leave me alone!"
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(1,0,1)
  OutlineS("Listen, "+charName$(gamChar)+". We at the TV Network",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("feel that you've been letting your standards slide...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(1,0,1)
  OutlineS("We were expecting "+fedName$(fed)+" to be a",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("much more 'respectable' kind of wrestling show!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(1,0,1)
  OutlineS("To wake you up, we're giving you an ultimatum:",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("Raise the show's reputation by 10% - or you're out!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(1,0,0) : gamMission=2 : gamMissValue=fedRep(fed)+10 : gamMissTime=GetDate()+10
  OutlineS("I'm glad we share the same goals! We'll be keeping a",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("close eye on your progress over the next few months...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(1,0,1) : gamSchedule(GetDate())=0 : gamSchedule(GetDate()+1)=0
  gamSchedule(GetDate()+2)=0 : gamSchedule(GetDate()+3)=0
  OutlineS("You dare to disobey the Network?! FINE! We'll just pull",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("your show off the air until you learn some respect...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
EndIf
;39. MISSION: Attain Roster Size
If negTopic=39
 optionA$="Yes, accept challenge..." : optionB$="No, leave me alone!"
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(1,0,0)
  OutlineS("Hello, "+charName$(gamChar)+". We're not exactly wrestling",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("fans over at the TV Network, but we do have some ideas...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(1,0,0)
  OutlineS("We feel that "+fedName$(fed)+" should be the",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("BIGGEST wrestling show in the whole world!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(1,0,1)
  OutlineS("We want you to sign at least 5 more wrestlers!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("Oh, and if you don't, we'll find someone who will...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(1,0,0) : gamMission=3 : gamMissValue=fedSize(fed)+5 : gamMissTime=GetDate()+5
  OutlineS("I'm glad we share the same goals! We'll be keeping a",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("close eye on your progress over the next few months...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(1,0,1) : gamSchedule(GetDate())=0 : gamSchedule(GetDate()+1)=0
  gamSchedule(GetDate()+2)=0 : gamSchedule(GetDate()+3)=0
  OutlineS("You dare to disobey the Network?! FINE! We'll just pull",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("your show off the air until you learn some respect...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
EndIf
;40. MISSION: Attain Certain Character
If negTopic=40
 g=GetGender(gamMissValue)
 optionA$="Yes, accept challenge..." : optionB$="No, leave me alone!"
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(1,0,1)
  OutlineS("Listen, "+charName$(gamChar)+". We're not happy with",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("your pathetic selection of characters!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(1,0,0)
  OutlineS("We've heard great things about someone called,",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("'"+charName$(gamMissValue)+"' - and we want "+Him$(g)+" here!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(1,0,1)
  OutlineS("I'm no wrestling fan, so i can't tell you any more.",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("Just find "+Him$(g)+" and sign "+Him$(g)+" - otherwise you're fired!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(1,0,0) : gamMission=4 : gamMissTime=GetDate()+5
  OutlineS("I'm glad we share the same goals! We'll be keeping a",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("close eye on your progress over the next few weeks...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(1,0,1) : gamSchedule(GetDate())=0 : gamSchedule(GetDate()+1)=0
  gamSchedule(GetDate()+2)=0 : gamSchedule(GetDate()+3)=0
  OutlineS("You dare to disobey the Network?! FINE! We'll just pull",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("your show off the air until you learn some respect...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
EndIf
;41. MISSION: Remove Certain Character
If negTopic=41
 g=GetGender(gamMissValue)
 optionA$="Yes, accept challenge..." : optionB$="No, leave me alone!"
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(1,0,1)
  OutlineS("Listen, "+charName$(gamChar)+". A good friend of mine",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("recently had a run in with one of your animals!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(1,0,1)
  OutlineS("Some neanderthal called '"+charName$(gamMissValue)+"' was",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("bullying him at a TV meeting that we attended!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(1,0,1)
  OutlineS("I don't care who "+Lower$(He$(g))+" is - just get rid of "+Him$(g)+"!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("Otherwise, i'll have no choice but to get rid of you...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(1,0,0) : gamMission=5 : gamMissTime=GetDate()+4
  OutlineS("I'm glad we share the same goals! We'll be keeping a",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("close eye on your progress over the next few weeks...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(1,0,1) : gamSchedule(GetDate())=0 : gamSchedule(GetDate()+1)=0
  gamSchedule(GetDate()+2)=0 : gamSchedule(GetDate()+3)=0
  OutlineS("You dare to disobey the Network?! FINE! We'll just pull",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("your show off the air until you learn some respect...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
EndIf
;42. MISSION: Attain Productions
If negTopic=42
 optionA$="Yes, accept challenge..." : optionB$="No, leave me alone!"
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(1,0,1)
  OutlineS("Listen, "+charName$(gamChar)+". When i watch your show,",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("i can't help cringing at how cheap it all looks!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(1,0,1)
  OutlineS("We can't be proud of a show that's so far behind",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("the competition, so things need to improve...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(1,0,1)
  OutlineS("To wake you up, we're giving you an ultimatum:",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("Produce 5 new improvements - or you're fired!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(1,0,0) : gamMission=6 : gamMissValue=CountProduce()+5 : gamMissTime=GetDate()+10
  OutlineS("I'm glad we share the same goals! We'll be keeping a",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("close eye on your progress over the next few months...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(1,0,1) : gamSchedule(GetDate())=0 : gamSchedule(GetDate()+1)=0
  gamSchedule(GetDate()+2)=0 : gamSchedule(GetDate()+3)=0
  OutlineS("You dare to disobey the Network?! FINE! We'll just pull",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("your show off the air until you learn some respect...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
EndIf
;43. MISSION: Get Out Of Debt!
If negTopic=43
 optionA$="Yes, accept challenge..." : optionB$="No, leave me alone!"
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(1,0,1)
  OutlineS("For God's sake, "+charName$(gamChar)+"! How have you",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("managed to plunge the show into MINUS figures?!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(1,0,1)
  OutlineS("We can't be proud of a show that's struggling to",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("survive! All of our other shows make millions...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(1,0,1)
  OutlineS("I'm afraid we've got to give you a serious ultimatum:",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("Get this company out of debt - or we're dropping it!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(1,0,0) : gamMission=7 : gamMissValue=1 : gamMissTime=GetDate()+10
  OutlineS("I'm glad we share the same goals! We'll be keeping a",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("close eye on your progress over the next few months...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(1,0,1) : gamSchedule(GetDate())=0 : gamSchedule(GetDate()+1)=0
  gamSchedule(GetDate()+2)=0 : gamSchedule(GetDate()+3)=0
  OutlineS("You dare to disobey the Network?! FINE! We'll just pull",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("your show off the air until you learn some respect...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
EndIf
;44. MISSION: Become Number One
If negTopic=44
 optionA$="Yes, accept challenge..." : optionB$="No, leave me alone!"
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(1,0,1)
  OutlineS("Hey, "+charName$(gamChar)+", why has "+fedName$(fed),x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("fallen from the top spot in the TV ratings?!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(1,0,1)
  OutlineS("Once you become 'Number One' you have to STAY there!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("Otherwise everybody knows that you're losing it...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(1,0,1)
  OutlineS("We're beginning to think that the show has lost its",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("appeal! Prove us wrong - or you're out...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(1,0,0) : gamMission=8 : gamMissTime=GetDate()+5
  OutlineS("I'm glad we share the same goals! We'll be keeping a",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("close eye on your progress over the next few weeks...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(1,0,1) : gamSchedule(GetDate())=0 : gamSchedule(GetDate()+1)=0
  gamSchedule(GetDate()+2)=0 : gamSchedule(GetDate()+3)=0
  OutlineS("You dare to disobey the Network?! FINE! We'll just pull",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("your show off the air until you learn some respect...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
EndIf
;45. MISSION: Accomplished!
If negTopic=45
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(1,0,0)
  OutlineS("Well done, "+charName$(gamChar)+"! You did what we",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("asked of you - and made the show better than ever...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(1,0,0)
  OutlineS("I'm sorry things had to get so heavy, but there's",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("nothing like an 'ultimatum' to get you going!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(1,0,1)
  OutlineS("Now get back to running the show - and don't let things",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("slip this time. We'll be keeping a close eye on you...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>875 Then gamMission=0 : go=1
EndIf
;46. Change Attacks?
If negTopic=46
 optionA$="Yes, change attacks!" : optionB$="No, forget it..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(1,0,0)
  OutlineS("Hi, "+charName$(gamChar)+". Sorry to bother you, but",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("i've got some suggestions for my character...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(1,0,0)
  OutlineS("I've been thinking of changing my range of attacks!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("Have i got your blessing to use them?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(1,0,0)
  charPunch(negChar)=charPunch(pChar(4))
  charKick(negChar)=charKick(pChar(4))
  charBigAttack(negChar)=charBigAttack(pChar(4))
  charRunAttack(negChar)=charRunAttack(pChar(4))
  charFlyAttack(negChar)=charFlyAttack(pChar(4))
  charStomp(negChar)=charStomp(pChar(4))
  charCrush(negChar)=charCrush(pChar(4))
  charRunCrush(negChar)=charRunCrush(pChar(4))
  charFlyCrush(negChar)=charFlyCrush(pChar(4))
  OutlineS("Excellent! Get me out into that ring and i'll",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("show you a few things that i've been working on...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(1,0,1)
  OutlineS("Oh... well that's too bad. I guess i'll just",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("have to make the most of my current style...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
EndIf
;47. Change Style?
If negTopic=47
 optionA$="Yes, change style!" : optionB$="No, forget it..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(1,0,0)
  OutlineS("Hi, "+charName$(gamChar)+". Sorry to bother you, but",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("i've got some suggestions for my character...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(1,0,0)
  OutlineS("I've been thinking of changing the way i act during",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("matches. Can i use some new taunts and stances?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(1,0,0)
  charStance(negChar)=Rnd(1,no_stances)
  charTaunt(negChar)=Rnd(1,no_taunts)
  charTauntX(negChar)=Rnd(1,no_taunts)
  OutlineS("Excellent! Get me out into that ring and i'll",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("show you what i've been thinking of...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(1,0,1)
  OutlineS("Oh... well that's too bad. I guess i'll just",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("have to make the most of my current gimmick...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
EndIf
;48. Change Holds?
If negTopic=48
 optionA$="Yes, change holds!" : optionB$="No, forget it..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(1,0,0)
  OutlineS("Hi, "+charName$(gamChar)+". Sorry to bother you, but",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("i've got some suggestions for my character...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(1,0,0)
  OutlineS("I've been thinking of changing my range of submission",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("holds! Have i got your blessing to give it a try?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(1,0,0)
  charHeadSubA(negChar)=charHeadSubA(pChar(4))
  charHeadSubB(negChar)=charHeadSubB(pChar(4))
  charLegSubA(negChar)=charLegSubA(pChar(4))
  charLegSubB(negChar)=charLegSubB(pChar(4))
  OutlineS("Excellent! Get me out into that ring and i'll",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("show you a few things that i've been working on...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(1,0,1)
  OutlineS("Oh... well that's too bad. I guess i'll just",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("have to make the most of my current moves...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
EndIf
;49. Change Moves?
If negTopic=49
 optionA$="Yes, change moves!" : optionB$="No, forget it..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(1,0,0)
  OutlineS("Hi, "+charName$(gamChar)+". Sorry to bother you, but",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("i've got some suggestions for my character...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(1,0,0)
  OutlineS("I've been thinking of changing my range of moves!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("Have i got your blessing to use them?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(1,0,0)
  charMovA(negChar)=charMovA(pChar(4))
  charMovAUp(negChar)=charMovAUp(pChar(4))
  charMovADown(negChar)=charMovADown(pChar(4))
  charMovASide(negChar)=charMovASide(pChar(4))
  charMovB(negChar)=charMovB(pChar(4))
  charMovBUp(negChar)=charMovBUp(pChar(4))
  charMovBDown(negChar)=charMovBDown(pChar(4))
  charMovBSide(negChar)=charMovBSide(pChar(4))
  charMovC(negChar)=charMovC(pChar(4))
  charMovCUp(negChar)=charMovCUp(pChar(4))
  charMovCDown(negChar)=charMovCDown(pChar(4))
  charMovCSide(negChar)=charMovCSide(pChar(4))
  charMovWhip(negChar)=charMovWhip(pChar(4))
  charMovX(negChar)=charMovX(pChar(4))
  OutlineS("Excellent! Get me out into that ring and i'll",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("show you a few things that i've been working on...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(1,0,1)
  OutlineS("Oh... well that's too bad. I guess i'll just",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("have to make the most of my current moves...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
EndIf
;50. Change Costume?
If negTopic=50
 optionA$="Yes, change costume!" : optionB$="No, forget it..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(1,0,0)
  OutlineS("Hi, "+charName$(gamChar)+". Sorry to bother you, but",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("i've got some suggestions for my character...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(1,0,0)
  OutlineS("How do you like this new costume that i made?",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("I think it's great! Can i use it in my matches?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(1,0,0)
  OutlineS("Thanks! This change of image should do wonders for",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("my character! Let's see what the fans think...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(1,0,1)
  charHairStyle(negChar,1)=charHairStyle(0,1)
  charHat(negChar,1)=charHat(0,1)
  charSpecs(negChar,1)=charSpecs(0,1)
  charHair(negChar,1)=charHair(0,1)
  charFace(negChar,1)=charFace(0,1)
  charBody(negChar,1)=charBody(0,1)
  charArms(negChar,1)=charArms(0,1)
  charLegs(negChar,1)=charLegs(0,1)
  OutlineS("Oh... well that's too bad. I guess i'll just",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("have to make the most of my current image...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
EndIf
;51. Change Entrance?
If negTopic=51
 optionA$="Yes, change theme!" : optionB$="No, forget it..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(1,0,0)
  OutlineS("Hi, "+charName$(gamChar)+". Sorry to bother you, but",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("i've got some suggestions for my character...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(1,0,0)
  OutlineS("I've found a great new track for my entrance music!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("Have i got your blessing to make the change?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(1,0,0)
  charTheme(negChar)=Rnd(1,no_themes)
  FindFrequency(negChar)
  charLight(negChar)=Rnd(0,no_lights)
  OutlineS("Thanks! This should make my character cooler than",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("ever! I can't wait to see how the fans react...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(1,0,1)
  OutlineS("Oh... well that's too bad. I guess i'll just",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("have to make the most of my current image...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
EndIf
;52. Build on close match
If negTopic=52
 optionA$="Yes, start a feud!" : optionB$="No, forget it..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(1,0,0)
  OutlineS("Hey, "+charName$(gamChar)+", that match between me",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("and "+charName$(pChar(4))+" was pretty tense, huh?!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(1,0,0)
  OutlineS("What d'you say we base an angle on how close it was?",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("I figure the fans would love to see a rematch!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(1,0,0) : BecomeEnemies(negChar,pChar(4))
  OutlineS("Cool! I'll talk to "+charName$(pChar(4))+" about the idea.",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("There's gonna be a lot of heat on our next match!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(1,0,1)
  OutlineS("Come on! We're supposed to waste all of that heat?!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("OK, but i hope you know what you're doing...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
EndIf 
;53. Feud with referee
If negTopic=53
 optionA$="Yes, start a feud!" : optionB$="No, forget it..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(1,0,1)
  OutlineS("Hey, "+charName$(gamChar)+", aftering losing that match",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("i figure i should take it out on the referee!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(1,0,1)
  OutlineS("I could blame him for screwing me over or something,",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("and there'd be a ton of heat on our next meeting!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(1,0,0) : BecomeEnemies(negChar,pChar(4))
  OutlineS("Cool! I'll talk to "+charName$(pChar(4))+" about the idea.",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("You just make sure that we meet inside the ring...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(1,0,1)
  OutlineS("Come on! We're supposed to waste all of that heat?!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("OK, but i hope you know what you're doing...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
EndIf
;54. Feud with team-mate
If negTopic=54
 optionA$="Yes, break up!" : optionB$="No, stay together..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(1,0,0)
  OutlineS("Hey, "+charName$(gamChar)+", i've got a great idea",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("for following up on that Tag Team match...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(1,0,1)
  OutlineS("I figure i should blame "+charName$(pChar(4))+" for",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("dropping the ball, and tear our team apart!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(1,0,0) : BecomeEnemies(negChar,pChar(4))
  charHeel(negChar)=1 : charHeel(pChar(4))=0
  OutlineS("Great! I'll talk to "+charName$(pChar(4))+" about the idea.",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("The fans will be interested to see us explode!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(1,0,1)
  OutlineS("Come on! We're supposed to waste that opening?!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("It was the perfect opportunity to split up...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
EndIf 
;55. Turn Heel from violence
If negTopic=55
 optionA$="Yes, turn Heel!" : optionB$="No, stay Face..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(1,0,0)
  OutlineS("Hey, "+charName$(gamChar)+", working that match",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("got me thinking about my character...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(1,0,1)
  OutlineS("Things got pretty nasty out there, so maybe i",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("should turn into a violent bad guy?!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(1,0,0) : charHeel(negChar)=1
  OutlineS("Alright! The fans should have no trouble accepting",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("it either, after all the mad stuff they just saw!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(1,0,1)
  OutlineS("Oh... well that's too bad. I guess i'll just",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("have to make the most of my current role...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
EndIf
;56. Turn Face from clean match
If negTopic=56
 optionA$="Yes, turn Face!" : optionB$="No, stay Heel..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(1,0,0)
  OutlineS("Hey, "+charName$(gamChar)+", working that match",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("got me thinking about my character...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(1,0,0)
  OutlineS("It was pretty clean by my standards, so maybe i",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("should vow to become a more respectable wrestler?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(1,0,0) : charHeel(negChar)=0
  OutlineS("Alright! It sounds boring, but the fans should",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("respect me more if i become a serious athlete!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(1,0,1)
  OutlineS("Oh... well that's too bad. I guess i'll just",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("have to make the most of my current role...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
EndIf
;57. Hire XXX
If negTopic=57
 char=charRealFriend(negChar)
 g=GetGender(char)
 optionA$="Yes, hire "+Him$(g)+"!" : optionB$="No, forget it..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(1,0,0)
  OutlineS("Hi, "+charName$(gamChar)+". Sorry to bother you,",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("but i need to ask you a BIG favour...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(1,0,0)
  OutlineS("My friend, "+charName$(char)+", is wasting away at",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS(fedName$(charFed(char))+" - but "+Lower$(He$(g))+"'d love to come here!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(1,0,0)
  OutlineS("Do you think you could find a spot for "+Him$(g)+" on the roster?",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS(He$(g)+"'d only want $"+GetFigure$(charSalary(negChar))+" per week like me...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(1,0,0) 
  If charged=0 
   Trade(char,charFed(char),gamFed) : charged=1
   charSalary(char)=charSalary(negChar) : charContract(char)=1
  EndIf
  OutlineS("Fantastic! "+He$(g)+"'s gonna love it here - and you're",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("gonna love "+Lower$(His$(g))+" work! I can't wait to tell "+Him$(g)+"...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(1,0,1)
  OutlineS("Damn, "+Lower$(He$(g))+"'s gonna be crushed! I said i'd be able",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("to figure something out! Thanks for nothing, man...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
EndIf 
;58. Get rid of XXX
If negTopic=58
 char=charRealEnemy(negChar)
 g=GetGender(char)
 optionA$="Yes, get rid of "+Him$(g)+"!" : optionB$="No, forget it..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(1,0,0)
  OutlineS("Hi, "+charName$(gamChar)+". Sorry to bother you,",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("but i've got an interesting proposition..",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(1,0,1)
  OutlineS(charName$(char)+" is ruining "+fedName$(fed),x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("in my opinion! Can't we get rid of "+Him$(g)+"?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(1,0,1)
  OutlineS("You don't even have to pay "+Him$(g)+" off. Just say",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("the word and i'll make "+Him$(g)+" RUN out of here!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(1,0,0)
  If charged=0 Then Trade(char,gamFed,7) : GetNewContract(char) : charged=1
  OutlineS("Haha, good move! Just give me 5 minutes to talk to "+Him$(g),x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("and then '"+charName$(char)+"' will be history...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(1,0,1)
  OutlineS("WHAT?! You seriously want that little runt on the",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("roster?! Maybe we should be getting rid of YOU!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
EndIf 
;59. Can i have vacation?
If negTopic=59
 optionA$="Yes, take a break..." : optionB$="No, forget it!"
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(1,0,1)
  OutlineS("Hi, "+charName$(gamChar)+". Sorry to bother you, but",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("i need to talk to you about some personal problems...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(1,0,1)
  OutlineS("I've got a lot going on at home right now, and",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("it seems to be affecting my work in the ring...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(1,0,0)
  OutlineS("Can i take a couple of weeks off to straighten",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("things out? Then i'll be back, better than ever!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(1,0,0) : charVacant(negChar)=2
  If charged=0 
   charHap(negChar)=charHap(negChar)+Rnd(1,10)
   charRep(negChar)=charRep(negChar)+Rnd(1,10)
   charged=1
  EndIf
  OutlineS("That's great, thanks! You saved my life, man!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("Sorry to miss work, but it is for the best...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(1,0,1)
  If charged=0 
   charHap(negChar)=charHap(negChar)-Rnd(1,10)
   charRep(negChar)=charRep(negChar)-Rnd(1,10)
   charged=1
  EndIf
  OutlineS("Damn! I know i'm contracted to work for you, but",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("i seriously needed a break! This isn't right...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
EndIf
;60. Can i shoot a movie?
If negTopic=60
 optionA$="Yes, shoot the movie!" : optionB$="No, forget it..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(1,0,0)
  OutlineS("Hi, "+charName$(gamChar)+". I've got some INCREDIBLE",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("news for you! You're not gonna believe this...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(1,0,0)
  OutlineS("I've been offered a part in a movie that's shooting",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("right now! It's a great opportunity for me...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(1,0,0)
  OutlineS("It could put my profile through the roof - plus",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("you'd get a juicy $"+GetFigure$(negPayOff)+" pay-off for producing!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 And negTim<1100
  PassTheMic(1,0,0)
  OutlineS("The only downside is that i'd need to take a whole",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("month off to shoot my scenes - but that's OK, right?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>1125 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(1,0,0) : charVacant(negChar)=4
  If charged=0 
   PlaySound sCash : fedBank(fed)=fedBank(fed)+negPayOff : charged=1
   charPop(negChar)=charPop(negChar)+Rnd(1,10)
   charHap(negChar)=charHap(negChar)+Rnd(1,10)
   charRep(negChar)=charRep(negChar)-Rnd(1,5)
  EndIf
  OutlineS("Fantastic! This movie is gonna be HUGE! When i",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("come back, i'll be the hottest star on the show!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(1,0,1)
  If charged=0 Then charHap(negChar)=charHap(negChar)-Rnd(1,10) : charged=1
  OutlineS("Are you joking?! You can't spare me for a few weeks,",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("when all that money and success is on the table?!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=>1 Then ShowBank()
EndIf
;61. Want a game?
If negTopic=61
 optionA$="Yes, develop a game!" : optionB$="No thanks..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(1,0,0)
  OutlineS("Hello, "+charName$(gamChar)+". I've been enjoying",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("your show, and i think you're worthy of a game!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(1,0,0)
  OutlineS("There's nothing better than a game from MDickie",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("to raise your profile! It boosts morale too...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(1,0,0)
  OutlineS("All i'd need is a $"+GetFigure$(negPayOff)+" pay-off to fund the project,",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("and you'll be enjoying the benefits right away...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(1,0,0)
  If charged=0 
   PlaySound sCash : fedBank(fed)=fedBank(fed)-negPayOff
   fedPop(fed)=fedPop(fed)+Rnd(1,5) : charged=1
   For count=1 To fedSize(fed)
    char=fedRoster(fed,count)
    charPop(char)=charPop(char)+Rnd(0,1)
    charHap(char)=charHap(char)+Rnd(0,1) 
   Next
  EndIf
  OutlineS("Congratulations, you've just made "+fedName$(fed),x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("one of the greatest wrestling shows of all time!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(1,0,1)
  OutlineS("Excuse me?! Don't you realise how important i am to",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("popular culture?! You morons don't deserve success...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=>1 Then ShowBank()
EndIf
;62. Mutiny Threat!
If negTopic=62
 optionA$="Yes, pay $"+GetFigure$(negPayOff)+"..." : optionB$="No, do your worst!"
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(1,0,1)
  OutlineS("Hey, "+charName$(gamChar)+", i'm a popular guy here",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("so you better listen to what i've got to say!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(1,0,1)
  OutlineS("All i have to do is say the word, and every Heel",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("in this company will make your life hell...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(1,0,1)
  OutlineS("They respect me more than they'll ever respect you,",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("so you better believe that i'm powerful!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 And negTim<1100
  PassTheMic(1,0,1)
  OutlineS("I'm not an unreasonable man though. Just give me",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("$"+GetFigure$(negPayOff)+" and i'll keep my mouth shut...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>1125 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(1,0,0)
  If charged=0 Then PlaySound sCash : fedBank(fed)=fedBank(fed)-negPayOff : charged=1
  OutlineS("Congratulations, you've just saved "+fedName$(fed)+"!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("You'll never know how close you were to anarchy...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(1,0,1) : BecomeRealEnemies(gamChar,negChar)
  If charged=0 
   charged=1
   For count=1 To fedSize(fed)
    char=fedRoster(fed,count)
    If charHeel(char)=1 And char<>gamChar Then charRep(char)=charRep(char)/2 : charHap(char)=charHap(char)/2 
   Next
  EndIf
  OutlineS("You think i'm bluffing?! SCREW YOU! Within minutes of",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("me leaving this office, every Heel will despise you...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=>1 Then ShowBank()
EndIf
;63. Locker Room Leader
If negTopic=63
 optionA$="Yes, pay $"+GetFigure$(negPayOff)+"!" : optionB$="No thanks..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(1,0,0)
  OutlineS("Hey, "+charName$(gamChar)+", i'm a popular guy here",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("so i hope you listen to what i've got to say...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(1,0,0)
  OutlineS("I think the locker room needs a leader - somebody",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("to inspire the troops and boost their morale!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(1,0,0)
  OutlineS("I think i could be that guy. I could certainly",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("make my fellow Faces improve their attitudes...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 And negTim<1100
  PassTheMic(1,0,0)
  OutlineS("All i ask is that you give me $"+GetFigure$(negPayOff)+" for",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("putting my neck on the line. Surely it's worth it?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>1125 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(1,0,0) : BecomeRealFriends(gamChar,negChar)
  If charged=0 
   PlaySound sCash : fedBank(fed)=fedBank(fed)-negPayOff : charged=1
   For count=1 To fedSize(fed)
    char=fedRoster(fed,count)
    If charHeel(char)=0 Then charRep(char)=charRep(char)+Rnd(1,15) : charHap(char)=charHap(char)+Rnd(1,15) 
   Next
  EndIf
  OutlineS("Congratulations, you've just saved "+fedName$(fed)+"!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("I'll have those guys working harder than ever...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(1,0,1)
  OutlineS("OK, it was only a suggestion. I just hope that you've",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("got some plans of your own for improving this place...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=>1 Then ShowBank()
EndIf
;64. Volountary pay cut
If negTopic=64
 optionA$="Yes, take a pay cut!" : optionB$="No thanks..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(1,0,1)
  OutlineS("Hey, "+charName$(gamChar)+", i just wanted to say",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("that i'm sorry about the company's situation...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(1,0,0)
  OutlineS("As one of your wrestlers, i can't help but feel",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("partly responsible! But i'd like to make ammends...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(1,0,0)
  OutlineS("How would you feel if i took a pay cut? I'd be",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("happy to halve my salary if it'll help business!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(1,0,0) : BecomeRealFriends(gamChar,negChar)
  If charged=0 
   PlaySound sCash : charSalary(negChar)=charSalary(negChar)/2
   charRep(negChar)=charRep(negChar)/2 : charged=1
  EndIf
  OutlineS("Sure, don't worry. Working here is payment enough!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("Afterall, i don't have to put in as much effort now...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(1,0,0)
  OutlineS("Really?! OK, i guess you're too proud for charity!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("I just wanted to do my bit for the company...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
EndIf
;65. Sabotage warning
If negTopic=65
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(1,0,1)
  OutlineS("Hey, "+charName$(gamChar)+", a couple of guys from",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS(fedName$(charFed(pChar(4)))+" have turned up here!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(1,0,1)
  OutlineS("They mean business! They're screaming their heads",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("off, threatening to ruin tonight's show!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(1,0,1)
  OutlineS("Come on, let's get out there and kick their asses",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("before they get a chance to do anything!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 Then go=1
EndIf
;66. Ticket Mix-up!
If negTopic=66
 optionA$="Yes, cancel the show..." : optionB$="No, do it anyway!"
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(1,0,1)
  OutlineS("Hello, "+charName$(gamChar)+". I'm afraid i've got",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("some bad news about tonight's show...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(1,0,1)
  OutlineS("There was a mix-up with the tickets... we printed",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("the WRONG DATE! All the fans will still be at home!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(1,0,1)
  OutlineS("An empty arena is going to look bad on television,",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("so do you want to cancel the entire show?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(1,0,0) : gamVariable=3 : gamSchedule(GetDate())=0
  OutlineS("Yes, i'm afraid that's the only sensible option.",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("Take the opportunity to prepare for next week's show...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(1,0,1) : gamVariable=3
  OutlineS("Seriously?! You want to perform to an empty arena?!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("OK, it's your show. This should be interesting...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
EndIf
;67. Scandal Threat
If negTopic=67
 optionA$="Yes, pay them off..." : optionB$="No, forget it!"
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(1,0,1)
  OutlineS("Listen, "+charName$(gamChar)+", i'm afraid i've",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("got some terrible news about your show...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(1,0,1)
  OutlineS("Some kid broke his neck trying to imitate the",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("stunts he saw in a "+fedName$(fed)+" match!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(1,0,1)
  OutlineS("The parents are threatening to go public - and",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("they've got a pretty good case against us...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 And negTim<1100
  PassTheMic(1,0,1)
  OutlineS("I strongly advise you to pay them off! Give them a",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("settlement of $"+GetFigure$(negPayOff)+" to save our reputation...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>1125 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(1,0,0)
  If charged=0 Then PlaySound sCash : fedBank(fed)=fedBank(fed)-negPayOff : charged=1
  OutlineS("Good move. I know it's a blow to our finances, but",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("it would be even worse if they went public!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(1,0,1)
  If charged=0 
   fedPop(fed)=fedPop(fed)-Rnd(1,5) : fedRep(fed)=fedRep(fed)/2
   For count=1 To fedSize(fed)
    char=fedRoster(fed,count)
    charPop(char)=charPop(char)-Rnd(0,1)
    charHap(char)=charHap(char)-Rnd(0,1) 
   Next
   charged=1
  EndIf
  OutlineS("Are you insane?! This could ruin the reputation of",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("everybody associated with "+fedName$(fed)+"!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=>1 Then ShowBank()
EndIf
;68. Mob Threat
If negTopic=68
 optionA$="Yes, pay $"+GetFigure$(negPayOff)+"..." : optionB$="No, do your worst!"
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(1,0,0)
  OutlineS("How you doin', "+charName$(gamChar)+"? I must say",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("i've enjoyed watching your little show...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(1,0,1)
  OutlineS("It would be a shame if anything was to happen",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("to it... or its wrestlers... or... YOU!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(1,0,0)
  OutlineS("But i don't think that's gonna happen, because",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("you're smart! You know how to do business...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 And negTim<1100
  PassTheMic(1,0,1)
  OutlineS("You know that i deserve 25% of this operation!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("Things could get awfully nasty if we disagree...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>1125 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(1,0,0)
  If charged=0 Then PlaySound sCash : fedBank(fed)=fedBank(fed)-negPayOff : charged=1
  OutlineS("You're a good kid! Don't feel bad about being shaken",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("down - that means i like you! I'll see ya later...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 ;gangster activity!
 If negGangster=0 
  negGangster=Rnd(1,5)
  If negGangster=3 And CountProduce()=0 Then negGangster=2
  If negGangster=5 And gamSchedule(GetDate())=0 Then negGangster=2
 EndIf
 If negStage=2 And negTim>25 And negVerdict=-1 And negGangster=1
  PassTheMic(1,0,1) : gamVariable=1
  OutlineS("You're right! Who am i to demand money from you?",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("Have a good night. I hope you 'light' the place up...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=-1 And negGangster=2
  PassTheMic(1,0,1) : gamVariable=2
  OutlineS("You're right! Who am i to demand money from you?",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("Have a good night. I hope it goes off with a 'bang'...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=-1 And negGangster=3
  PassTheMic(1,0,1)
  If charged=0
   Repeat
    prodSabotage=Rnd(2,15)
   Until gamProduce(prodSabotage)=1
   gamProduce(prodSabotage)=0
   charged=1
  EndIf
  OutlineS("You're right! Who am i to demand money from you?",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("I can't interfere with such a fine 'production'...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=-1 And negGangster=4
  PassTheMic(1,0,1)
  If charged=0
   For count=1 To fedSize(fed)
    guy=fedRoster(fed,count)
    If charVacant(guy)=0 And charInjured(guy)=0 
     charHealth(guy)=0 
     randy=Rnd(0,2)
     If randy=0 Then charInjured(guy)=1 
    EndIf
   Next
   charged=1
  EndIf
  OutlineS("You're right! Who am i to demand money from you?",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("I just hope your wrestlers don't get too 'hurt'...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=-1 And negGangster=5
  PassTheMic(1,0,1) : gamVariable=3 : gamAttendance=0
  OutlineS("You're right! Who am i to demand money from you?",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("I just hope your 'fans' make it to the arena tonight...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=>1 Then ShowBank()
EndIf
;69. Network Censorship
If negTopic=69
 optionA$="Yes, pay $"+GetFigure$(negPayOff)+"..." : optionB$="No, leave me alone!"
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(1,0,1)
  OutlineS("For the love of God, "+charName$(gamChar)+"! Your",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("animals tore up the arena in that last match...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(1,0,1)
  OutlineS("You might own the show, but you don't own the",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("damn arena! You don't own the TV Network either...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(1,0,1)
  OutlineS("I've got a lot of explaining to do, but i figure",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("we can put this mess behind us for $"+GetFigure$(negPayOff)+"?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(1,0,0)
  If charged=0 Then PlaySound sCash : fedBank(fed)=fedBank(fed)-negPayOff : charged=1
  OutlineS("Thank you. This should cheer up the owner of the",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("arena - but please show more respect in future...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(1,0,1) : gamProduce(13)=0 : gamProduce(14)=0
  dater=GetDate()+1
  If dater>48 Then dater=1
  gamSchedule(GetDate())=0
  OutlineS("FINE! I'll just have to cancel next week's show!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("Oh, and you can kiss those weapons goodbye too...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=>1 Then ShowBank()
EndIf
;70. Inter-promotional Option
If negTopic=70
 optionA$="Yes, one more round!" : optionB$="No, we're done..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(1,0,1)
  OutlineS("Hey, "+charName$(gamChar)+", where do you think",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("you're going?! This contest isn't over yet...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(1,0,1)
  OutlineS("How about one final battle to cap the night off?",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("All of my champions versus all of yours!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(1,0,1)
  OutlineS("That's the only way to prove which promotion is",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("is really the best! Unless you're not up to it?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(1,0,1)
  If charged=0 Then PlaySound sCrowd(7) : charged=1
  OutlineS("Excellent! My "+fedName$(charFed(negChar))+" boys are gonna",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("crush "+fedName$(fed)+" once and for all!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(1,0,1)
  If charged=0 Then PlaySound sCrowd(3) : charged=1
  OutlineS("Haha! What's wrong - can't "+fedName$(fed),x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("handle BIG matches?! I knew you were small-time...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
EndIf
;81. MISSION: Make A Profit
If negTopic=81
 optionA$="Yes, accept challenge..." : optionB$="No, leave me alone!"
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(1,0,1)
  OutlineS("Listen, "+charName$(gamChar)+", everybody at the",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("TV Network is concerned about the show's finances...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(1,0,1)
  OutlineS("The losses you're making don't just damage YOUR",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("wallet - it taints OUR reputation too!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(1,0,1)
  OutlineS("We can't be associated with a show that's struggling!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("Start making a profit, or we'll find someone who can...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(1,0,0) : gamMission=9 : gamMissTime=GetDate()+8
  OutlineS("I'm glad we share the same goals! We'll be keeping a",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("close eye on your progress over the next few months...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(1,0,1) : gamSchedule(GetDate())=0 : gamSchedule(GetDate()+1)=0
  gamSchedule(GetDate()+2)=0 : gamSchedule(GetDate()+3)=0
  OutlineS("You dare to disobey the Network?! FINE! We'll just pull",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("your show off the air until you learn some respect...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
EndIf
;71+ !!!!!!!!!!!!!!!!! PIRACY TESTS !!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!! 
If negTopic=>71 And negTopic=<80
 If negTopic=71 Then optionA$="Keeping the box" : optionB$="System requirements" : correct=1
 If negTopic=72 Then optionA$="Yes" : optionB$="No" : correct=-1
 If negTopic=73 Then optionA$="The controls" : optionB$="Booking tips" : correct=1 
 If negTopic=74 Then optionA$="'forever!'" : optionB$="'that...'" : correct=-1
 If negTopic=75 Then optionA$="5 lines" : optionB$="2 lines" : correct=1
 If negTopic=76 Then optionA$="DirectX 9.0" : optionB$="DirectX 7.0" : correct=-1
 If negTopic=77 Then optionA$="2 logos" : optionB$="1 logo" : correct=1
 If negTopic=78 Then optionA$="An office" : optionB$="The globe" : correct=-1
 If negTopic=79 Then optionA$="Yellow" : optionB$="Red" : correct=1
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(1,0,1)
  OutlineS("Listen, "+charName$(gamChar)+". I'm afraid i'm here",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("today to discuss something very serious...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(1,0,1)
  OutlineS("We at the TV Network have heard that you didn't",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("go through the right channels to get this job!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(1,0,1)
  OutlineS("Apparently, you got this far without the backing",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("of MDickie and the Wrestling MPire?!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 And negTim<1100
  PassTheMic(1,0,1)
  OutlineS("To put our minds at rest, we'd appreciate it if",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("you could prove that you own the official CD?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 ;questions
 If negTopic=71 And negStage=0 And negTim>1125 And negTim<1400
  PassTheMic(1,0,1)
  OutlineS("Fetch it from your locker now, and remind us what",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("the STAR on the back of the box warns you about?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTopic=72 And negStage=0 And negTim>1125 And negTim<1400
  PassTheMic(1,0,1)
  OutlineS("Fetch it now, and tell us whether the description",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("on the back of the box mentions 'Wrestling MPire'?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTopic=73 And negStage=0 And negTim>1125 And negTim<1400
  PassTheMic(1,0,1)
  OutlineS("Fetch it from your locker now, and tell us what",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("is explained inside the pull-out sleeve?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTopic=74 And negStage=0 And negTim>1125 And negTim<1400
  PassTheMic(1,0,1)
  OutlineS("Fetch it from your locker now, and tell us what",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("the LAST word in the 'Thanks' credits is?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTopic=75 And negStage=0 And negTim>1125 And negTim<1400
  PassTheMic(1,0,1)
  OutlineS("Fetch it from your locker now, and tell us how",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("many LINES the 'Thanks' message takes up?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTopic=76 And negStage=0 And negTim>1125 And negTim<1400
  PassTheMic(1,0,1)
  OutlineS("Fetch it now, and tell us what version of",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("DirectX is advised in the System Requirements?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTopic=77 And negStage=0 And negTim>1125 And negTim<1400
  PassTheMic(1,0,1)
  OutlineS("Fetch it from your locker now, and remind us how",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("many MDickie logos are on the spine of the box?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTopic=78 And negStage=0 And negTim>1125 And negTim<1400
  PassTheMic(1,0,1)
  OutlineS("Fetch it from your locker now, and tell us what",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("image is shown underneath the disc?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTopic=79 And negStage=0 And negTim>1125 And negTim<1400
  PassTheMic(1,0,1)
  OutlineS("Fetch it now, and tell us what colour the",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("'Check www.MDickie.com' text is on the CD?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 ;results
 If negStage=0 And negTim>1425 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=correct
  PassTheMic(1,0,0)
  OutlineS("Yes, that's correct! Thanks for co-operating with us.",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("I hope you understand why we were concerned...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict<>correct
  PassTheMic(1,0,1)
  If charged=0 
   PlaySound sCrowd(3) : PlaySound sCash : fedBank(gamFed)=fedBank(gamFed)/2
   fedPop(gamFed)=fedPop(gamFed)-Rnd(1,10) : fedRep(gamFed)=fedRep(gamFed)/2
   gamSchedule(GetDate())=0 : gamSchedule(GetDate()+1)=0
   gamSchedule(GetDate()+2)=0 : gamSchedule(GetDate()+3)=0
   ChannelPitch chSong,40000 : charged=1
  EndIf
  OutlineS("So you did cheat your way into this world?!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("You've brought shame on yourself and the show...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
EndIf 
;OPTION BOX
If negStage=1 And negVerdict=0
 SetFont font1
 PassTheMic(2,0,foc-1)
 DrawBox(1,x,y,1,0)
 DrawOption(1,x,y,optionA$,"",0)
 DrawBox(2,x,y+35,1,0)
 DrawOption(2,x,y+35,optionB$,"",0)
 If negTopic=50 Then DrawImage charPhoto(negChar),300,y+10
EndIf
;cursor
If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect 
DrawImage gCursor,MouseX()+10,MouseY()+9

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()

Wend
;free entities
ChannelVolume chSong,1	
FreeEntity arena
FreeTexture tPicture1
FreeEntity dummy
FreeEntity light
FreeEntity cam 
FreeEntity camPivot
For cyc=1 To no_plays
 FreeEntity p(cyc)
Next
For cyc=1 To 6
 FreeEntity i(cyc)
Next
;effects
charHap(negChar)=charHap(negChar)+negVerdict
CheckStatLimits(negChar)
CheckFedLimits(gamFed)
;proceed
screen=17
SaveChars()
SaveProgress()
;construct impromptu brawl
If negTopic=65
 matchPreset=0 : GetMatch() : arenaCrowd=0 : matchPromo=56
 no_wrestlers=4 : no_plays=no_wrestlers+no_refs : matchTeams=1
 pChar(1)=gamChar : pChar(2)=negChar
 Repeat
  f=charFed(pChar(4))
  pChar(3)=fedRoster(f,Rnd(1,fedSize(f)))
 Until pChar(3)<>pChar(4)
 For count=1 To playLim
  pControl(count)=0
 Next
 pControl(1)=3
 If no_items<21 Then no_items=21
 itemSelection=items_available+3
 itemLayout=0 
 screen=3
EndIf
;final interpromotional battle! 
If negTopic=70 And negVerdict=1
 fedder=gamSchedule(GetDate())-4
 matchPreset=10 : GetMatch() : matchPromo=53 : matchTimeLim=0
 no_wrestlers=8 : no_plays=no_wrestlers+no_refs : matchType=5
 pChar(1)=fedChampWorld(fed) : pChar(2)=fedChampInter(fed) : pChar(3)=fedChampTag1(fed) : pChar(4)=fedChampTag2(fed)
 pChar(5)=fedChampWorld(fedder) : pChar(6)=fedChampInter(fedder) : pChar(7)=fedChampTag1(fedder) : pChar(8)=fedChampTag2(fedder)
 Repeat ;get ref
  newbie=Rnd(1,no_chars)
 Until charFed(newbie)<>gamFed And charFed(newbie)<>fedder
 pChar(no_wrestlers+1)=newbie
 For count=1 To playLim ;reset controls
  pControl(count)=0
 Next
 pControl(1)=3
 screen=3
EndIf
If negTopic=70 And negVerdict=-1 Then screen=21
End Function

;SHOW BANK BALANCE
Function ShowBank()
 SetFont font2
 Outline("Bank Balance:",700,45,80,20,0,255,180,0)
 SetFont font3
 r=250 : g=250 : b=250
 If fedBank(gamFed)>gamIncome Then r=100 : g=200 : b=100
 If fedBank(gamFed)<gamIncome Or fedBank(gamFed)<0 Then r=200 : g=100 : b=100
 Outline("$"+GetFigure$(fedBank(gamFed)),695,65,0,0,0,r,g,b)
End Function


;////////////////////// 24. CONTRACT NEGOTIATIONS /////////////////////////////
Function ContractNegotiations()
;get setting
negSetting=0 : camFoc=2
If fed=charFed(negChar) Then negTopic=0 Else negTopic=1
Loader("Please Wait","Meeting with "+charName$(negChar)+"...")
PrepareMeeting()
ChannelVolume chSong,0.5
;initial contract
chancer=(fedPop(gamFed)/20)+(charRep(negChar)/20)
negChances=Rnd(1,chancer)
If negTopic=0 And negChances<charRep(negChar)/18 Then negChances=charRep(negChar)/18
If negChances<1 Then negChances=1
negTim=0 : negStage=0 : negVerdict=0
negContract=20
negWorth=GetValue(negChar)*GetValue(negChar)
If charContract(negChar)>0 And negWorth<charSalary(negChar) And charFed(negChar)<>gamFed 
 negWorth=charSalary(negChar) ;shouldn't buy out for less than current
EndIf
If charSalary(negChar)>0 And negWorth>charSalary(negChar)+(charSalary(negChar)/4) 
 negWorth=charSalary(negChar)+(charSalary(negChar)/4) ;glass ceiling on pay rises
EndIf
If charSalary(negChar)=0 Or charInjured(negChar)>4 Or charVacant(negChar)>4 
 negWorth=negWorth/2 ;damaged goods
EndIf
If negWorth<50 Then negWorth=50
negWorth=RoundOff(negWorth,10)
If charSalary(negChar)>0 Then negSalary=charSalary(negChar) Else negSalary=negWorth
;buy-out
negBuyOut=0
If charContract(negChar)>0 And charFed(negChar)<>fed Then negBuyOut=charContract(negChar)*charSalary(negChar)
negBuyOut=RoundOff(negBuyOut,100)
negPayOff=negBuyOut
;FPS
period=1000/FPS  
time=MilliSecs()-period
;MAIN LOOP
keytim=0 : go=0 : gotim=0 : foc=1 : charged=0
While go=0

	Cls
	Repeat
		elapsed=MilliSecs()-time
	Until elapsed

	;how many 'frames' have elapsed	
	ticks=elapsed/period
	
	;fractional remainder
	tween#=Float(elapsed Mod period)/Float(period)
	
For k=1 To ticks
	time=time+period
	;If k=ticks Then CaptureWorld
	
	;portal
	If KeyDown(keyEscape) Or KeyDown(keyProceed) Or JoyDown(1) Or MouseDown(1)
	 If negStage<>1 And negStage<>3 And keytim=0 Then negTim=negTim+100 : PlaySound sMenuBrowse : keytim=10
	EndIf
	If negStage=>4 And negTim>300 Then go=1
	keytim=keytim-1
	If keytim<1 Then keytim=0 
	;CONFIRMATION
	If keytim=0 And negStage=3
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=6
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=6
	 If foc<1 Then foc=1
	 If foc>2 Then foc=2
	 If KeyDown(keyProceed) Or JoyDown(1) Or MouseDown(1)
	  PlaySound sMenuGo : negTim=0 : keytim=10
	  If foc=1 
	   negStage=4
	   If negTopic=1 And charVacant(negChar)=0 Then charVacant(negChar)=Rnd(0,4) : charOldVacant(negChar)=1
	  EndIf
	  If foc=2 Then negStage=5
	 EndIf
	EndIf
	;CONFIGURE CONTRACT
	If keytim=0 And negStage=1
	 ;browse up/down
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=6
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=6
	 If foc<1 Then foc=4
	 If foc>4 Then foc=1
	 ;browse range
	 range=100
	 If negPayOff=>10000 Then range=1000
	 ;browse left
	 If (KeyDown(203) Or JoyXDir()=-1 Or MouseDown(2)) And foc<8
	  PlaySound sMenuBrowse
	  If foc=1 Then negPayOff=negPayOff-range : keytim=2
	  If foc=2 Then negSalary=negSalary-10 : keytim=2
	  If foc=3 Then negContract=negContract-1 : keytim=5
	 EndIf
	 ;browse right
	 If (KeyDown(205) Or JoyXDir()=1 Or MouseDown(1)) And foc<8
	  PlaySound sMenuBrowse
	  If foc=1 Then negPayOff=negPayOff+range : keytim=2
	  If foc=2 Then negSalary=negSalary+10 : keytim=2
	  If foc=3 Then negContract=negContract+1 : keytim=5
	 EndIf
	 ;submit proposal
	 If KeyDown(keyProceed) Or JoyDown(1) Or MouseDown(1)
	  If foc<4 And MouseDown(1)=0 Then foc=4 : keytim=10
	  If foc=4 And keytim=0
	   PlaySound sMenuGo : negStage=2 : negTim=0 : keytim=10
	   GetVerdict(negChar)
	  EndIf
	 EndIf
	 ;quit
	 If KeyDown(keyEscape) Then PlaySound sMenuBack : negStage=5 : negTim=10
	EndIf
	;contract limit
	If negPayOff>1000000 Then negPayOff=1000000 
	If negPayOff>fedBank(fed) Then negPayOff=fedBank(fed) 
	If negPayOff<0 Then negPayOff=0
	If negSalary<0 Then negSalary=0
	If negSalary>1000000 Then negSalary=1000000
	If negContract<1 Then negContract=1
	If negContract>52 Then negContract=52    
	
	;SPEAKING
	negTim=negTim+1
	For cyc=1 To no_plays
	 FacialExpressions(cyc)
	Next
	;CAMERA
	Camera()
	;If camZ#<705 Then camZ#=705
	PointEntity light,p(1)
	
UpdateWorld
Next  
RenderWorld 1

;DISPLAY
SetFont font3
r1=100 : g1=100 : b1=100
r2=250 : g2=250 : b2=250
x=400 : y=520 : promoCam=1
pSpeaking(1)=0 : pSpeaking(2)=0 : pSpeaking(3)=0
g=GetGender(negChar)
;INTRODUCTIONS
;0. Renewal
If negStage=0 And negTopic=0
 If negTim>25 And negTim<275
  PassTheMic(2,0,0)
  OutlineS("Hi, "+charName$(negChar)+". Your contract with us",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("has expired, so we need to discuss your future...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>300 And negTim<550 And negWorth<charSalary(negChar)
  PassTheMic(2,0,1)
  OutlineS("I'm sure you agree that things aren't working out?",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("With that in mind, we'd like to make these adjustments:",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>300 And negTim<550 And negWorth=>charSalary(negChar)
  PassTheMic(2,0,0)
  OutlineS("I must say that i'm delighted with your progress!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("With that in mind, we'd like to keep you on with this deal:",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>570 Then negStage=1 : negTim=0
EndIf
;1. Buy out (contracted)
If negStage=0 And negTopic=1 And charContract(negChar)>0
 If negTim>25 And negTim<275
  PassTheMic(2,0,0)
  OutlineS("Nice to meet you, "+charName$(negChar)+". I invited you here",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("today to discuss working for "+fedName$(fed)+"...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>300 And negTim<550
  PassTheMic(3,0,1)
  OutlineS(charName$(negChar)+" is tied to "+fedName$(charFed(negChar)),x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("with a "+charContract(negChar)+" week contract, worth $"+GetFigure$(charSalary(negChar))+" per week...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>575 And negTim<825
  PassTheMic(3,0,1)
  OutlineS("It'll cost at least $"+GetFigure$(negBuyOut)+" to buy "+Him$(g),x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("out of that contract, "+charName$(gamChar)+"...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>850 And negTim<1100
  PassTheMic(2,0,-1)
  OutlineS("OK, "+charName$(pChar(3))+" - i understand the situation!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("With that in mind, we're prepared to offer you this deal:",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>1125 Then negStage=1 : negTim=0
EndIf
;1. Buy out (free agent)
If negStage=0 And negTopic=1 And charContract(negChar)=0
 If negTim>25 And negTim<275
  PassTheMic(2,0,0)
  OutlineS("Nice to meet you, "+charName$(negChar)+". I invited you here",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("today to discuss working for "+fedName$(fed)+"...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>300 And negTim<550
  PassTheMic(3,0,0)
  OutlineS(charName$(negChar)+" isn't tied to "+fedName$(charFed(negChar))+".",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("These negotiations can go ahead without my consent...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>575 And negTim<825
  PassTheMic(2,0,-1)
  OutlineS("That's OK, "+charName$(pChar(3))+" - i intended to anyway!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS(charName$(negChar)+", we're prepared to offer you this deal:",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>850 Then negStage=1 : negTim=0
EndIf
;CONTRACT SETUP
If negStage=1
 SetFont font1 : x=338 : y=485
 PassTheMic(2,0,-1)
 If optSubtitles>0 Then Color 0,0,0 : Rect 0,y-25,800,300,1
 DrawBox(1,x,y,0,125)
 DrawOption(1,x,y,"Pay-Off","$"+GetFigure$(negPayOff),125)
 DrawBox(2,x,y+30,0,125)
 DrawOption(2,x,y+30,"Salary","$"+GetFigure$(negSalary)+" per week",125)
 DrawBox(3,x,y+60,0,125)
 DrawOption(3,x,y+60,"Contract",negContract+" weeks",125)
 SetFont font1
 DrawBox(4,400,y+95,0,0)
 DrawOption(4,400,y+95,"PROCEED","",0)
EndIf
;VERDICTS
If negStage=2 And negTim>5
 If negVerdict=>1 And negVerdict=<5 Then camFoc=3 Else camFoc=1
EndIf
If negStage=2 Then r1=100 : g1=0 : b1=0 : r2=250 : g2=150 : b2=150
If negStage=2 And negVerdict=0
 If negTim>25 And negTim<275
  PassTheMic(1,0,0)
  r1=0 : g1=100 : b1=0 : r2=150 : g2=250 : b2=150
  OutlineS("OK, i'm happy to sign up for that deal!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("Give me the contract and i'll sign it right now...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>290 Then negStage=3 : negTim=0
EndIf
If negStage=2 And negVerdict=1
 If negTim>25 And negTim<275
  PassTheMic(3,0,1)
  OutlineS("Are you deaf?! I told you, we need $"+GetFigure$(negBuyOut)+" before",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("we even CONSIDER releasing "+charName$(negChar)+"!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>290 Then PushLuck() : negTim=10
EndIf
If negStage=2 And negVerdict=2
 If negTim>25 And negTim<275
  PassTheMic(3,0,1)
  OutlineS("That's it? You expect us to release "+charName$(negChar)+" for",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("the asking price?! How about a little compensation?!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>290 Then PushLuck() : negTim=10
EndIf
If negStage=2 And negVerdict=3
 If negTim>25 And negTim<275
  PassTheMic(3,0,1)
  OutlineS(charName$(negChar)+" is a "+fedName$(charFed(negChar))+" title holder!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("We'd need some serious compensation to let "+Him$(g)+" go...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>290 Then PushLuck() : negTim=10
EndIf
If negStage=2 And negVerdict=4
 If negTim>25 And negTim<275
  PassTheMic(3,0,1)
  OutlineS("Listen, "+charName$(negChar)+" is one of just "+fedSize(charFed(negChar))+" wrestlers still",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("working at "+fedName$(charFed(negChar))+"! We can't let "+Him$(g)+" go...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>290 Then PushLuck() : negTim=10
EndIf
If negStage=2 And negVerdict=5
 If negTim>25 And negTim<275
  PassTheMic(3,0,1)
  OutlineS("Hang on, there isn't any room for "+charName$(negChar),x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("on your roster! Stop wasting our time, you idiot!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>290 Then negChances=0 : PushLuck() : negTim=10
EndIf
If negStage=2 And negVerdict=6
 If negTim>25 And negTim<275
  PassTheMic(1,0,1)
  OutlineS("$"+GetFigure$(negSalary)+" per week?! I'm already earning more",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("than that with "+fedName$(charFed(negChar))+"!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>290 Then PushLuck() : negTim=10
EndIf
If negStage=2 And negVerdict=7
 If negTim>25 And negTim<275
  PassTheMic(1,0,1)
  OutlineS("No, i'm not happy with $"+GetFigure$(negSalary)+" per week.",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("We both know that i'm worth more than that!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>290 Then PushLuck() : negTim=10
EndIf
If negStage=2 And negVerdict=8
 If negTim>25 And negTim<275
  PassTheMic(1,0,1)
  OutlineS(negContract+" weeks? If i'm going to make that sort of",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("commitment i deserve an increase in pay!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>290 Then PushLuck() : negTim=10
EndIf
If negStage=2 And negVerdict=9
 If negTim>25 And negTim<275
  PassTheMic(1,0,1)
  OutlineS("Everybody knows that "+fedName$(charFed(negChar))+" is better than",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS(fedName$(fed)+"! Why should i take a step down?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>290 Then PushLuck() : negTim=10
EndIf
If negStage=2 And negVerdict=10
 If negTim>25 And negTim<275
  PassTheMic(1,0,1)
  OutlineS("To be honest, i'm too big for "+fedName$(fed)+"!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("I'd be committing career suicide by working here...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>290 Then PushLuck() : negTim=10
EndIf
If negStage=2 And negVerdict=11
 If negTim>25 And negTim<275
  PassTheMic(1,0,1)
  OutlineS("I'm one of "+fedName$(charFed(negChar))+"'s CHAMPIONS!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("Surely i deserve a champion's salary?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>290 Then PushLuck() : negTim=10
EndIf
If negStage=2 And negVerdict=12
 If negTim>25 And negTim<275
  PassTheMic(1,0,1)
  OutlineS(fedName$(fed)+"'s reputation concerns me.",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("I can't be seen working for a place like this!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>290 Then PushLuck() : negTim=10
EndIf
If negStage=2 And negVerdict=13
 If negTim>25 And negTim<275
  PassTheMic(1,0,1)
  OutlineS(fedName$(fed)+" is too boring for me!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("I prefer to wrestle a more violent style...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>290 Then PushLuck() : negTim=10
EndIf
If negStage=2 And negVerdict=14
 If negTim>25 And negTim<275
  PassTheMic(1,0,1)
  OutlineS("I'm very happy at "+fedName$(charFed(negChar))+"!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("It'll take more than that to make me jump ship...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>290 Then PushLuck() : negTim=10
EndIf
If negStage=2 And negVerdict=15
 If negTim>25 And negTim<275
  PassTheMic(1,0,1)
  OutlineS("I don't like working for "+fedName$(fed)+"!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("It'll take more than that to keep me here...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>290 Then PushLuck() : negTim=10
EndIf
If negStage=2 And negVerdict=16 And charRealEnemy(negChar)<>gamChar
 If negTim>25 And negTim<275
  PassTheMic(1,0,1)
  OutlineS(charName$(charRealEnemy(negChar))+" works for "+fedName$(fed)+"!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("I don't want to be anywhere near that jerk...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>290 Then PushLuck() : negTim=10
EndIf
If negStage=2 And negVerdict=16 And charRealEnemy(negChar)=gamChar
 If negTim>25 And negTim<275
  PassTheMic(1,0,1)
  OutlineS("Screw you, "+charName$(gamChar)+"! I wouldn't work for",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("you if you were the last booker on Earth!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>290 Then negChances=0 : PushLuck() : negTim=10
EndIf
If negStage=2 And negVerdict=17
 If negTim>25 And negTim<275
  PassTheMic(1,0,1)
  OutlineS("I can't stand working for "+fedName$(fed),x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("while that jerk '"+charName$(charRealEnemy(negChar))+"' is around!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>290 Then PushLuck() : negTim=10
EndIf
If negStage=2 And negVerdict=18
 If negTim>25 And negTim<275
  PassTheMic(1,0,1)
  OutlineS("I've made some good friends at "+fedName$(charFed(negChar))+"!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("I can't leave my buddy, "+charName$(charRealFriend(negChar))+"...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>290 Then PushLuck() : negTim=10
EndIf
;CONFIRMATION
If negStage=3
 SetFont font1 : x=400 : y=520
 PassTheMic(2,0,-1)
 DrawBox(1,x,y,1,0)
 DrawOption(1,x,y,"CONFIRM DEAL","",0)
 DrawBox(2,x,y+35,1,0)
 DrawOption(2,x,y+35,"BACK OUT","",0)
EndIf
;confirm success
If negStage=4 And negTim>10 Then camFoc=1
If negStage=4 And negTim>25 And negTim<275 And negTopic=0
 PassTheMic(1,0,0)
 OutlineS("Good, i'm glad we could agree on an extension!",x,y,r1,g1,b1,r2,g2,b2)
 OutlineS("I look forward to the next "+negContract+" weeks...",x,y+35,r1,g1,b1,r2,g2,b2)
EndIf
If negStage=4 And negTim>25 And negTim<275 And negTopic=1
 PassTheMic(1,0,0)
 OutlineS("Great! Here's to my career at "+fedName$(fed)+"!",x,y,r1,g1,b1,r2,g2,b2)
 If charVacant(negChar)=0 Then OutlineS("I can start working for you right away!",x,y+35,r1,g1,b1,r2,g2,b2)
 If charVacant(negChar)=1 Then OutlineS("I'll be ready to work for you next week...",x,y+35,r1,g1,b1,r2,g2,b2)
 If charVacant(negChar)>1 Then OutlineS("I'll be ready to work for you in "+charVacant(negChar)+" weeks...",x,y+35,r1,g1,b1,r2,g2,b2)
EndIf
;exchange money
If negStage=4 And charged=0 And negTim>27 
 PlaySound sCash : charged=1
 fedBank(fed)=fedBank(fed)-negPayOff
 If fed<>charFed(negChar) Then fedBank(charFed(negChar))=fedBank(charFed(negChar))+negPayOff
EndIf
;confirm breakdown
If negStage=5 And negTim>25 And negTim<275
 PassTheMic(1,0,1)
 r1=100 : g1=0 : b1=0 : r2=250 : g2=150 : b2=150
 OutlineS("OK, this meeting isn't going anywhere...",x,y,r1,g1,b1,r2,g2,b2)
 OutlineS("Let's just forget about it for the timebeing.",x,y+35,r1,g1,b1,r2,g2,b2)
EndIf
;stat reminders
If negTim>5 Or negStage>0
 If camFoc=1 Then DrawProfile(negChar,190,27)
 If camFoc=2 Then DrawFedProfile(fed,200,30)
 If camFoc=3 Then DrawFedProfile(charFed(negChar),200,30)
EndIf
;cursor
If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect 
DrawImage gCursor,MouseX()+10,MouseY()+9

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()

Wend
;free entities
ChannelVolume chSong,1	
FreeEntity arena
FreeTexture tPicture1
FreeEntity dummy
FreeEntity light
FreeEntity cam 
FreeEntity camPivot
For cyc=1 To no_plays
 FreeEntity p(cyc)
Next
For cyc=1 To 6
 FreeEntity i(cyc)
Next
;make transition
If negStage=4
 If fed<>charFed(negChar) Then Trade(negChar,charFed(negChar),fed)
 charSalary(negChar)=negSalary
 charContract(negChar)=negContract
 If charHap(negChar)<50 Then charHap(negChar)=50 
 charHap(negChar)=charHap(negChar)+Rnd(1,15)
 If charHap(negChar)>99 Then charHap(negChar)=99
 SaveChars()
 SaveFeds()
 SaveProgress()
EndIf
;proceed
fed=gamFed
screen=17
End Function

;LOSE CHANCES
Function PushLuck()
 negChances=negChances-1
 If negChances>0 Then negStage=1 Else negStage=5
End Function

;GET CONTRACT VERDICT
Function GetVerdict(char)
 negVerdict=0
 ;pay-off objections
 If negVerdict=0 And negBuyOut>0 And negPayOff<negBuyOut Then negVerdict=1 ;can't meet buy-out
 If negVerdict=0 And negBuyOut>0 And negPayOff<negBuyOut+(negBuyOut/10) Then negVerdict=2 ;nothing extra?!
 If negVerdict=0 And negBuyOut>0 And negPayOff<negBuyOut+(negBuyOut/4) And TitleHolder(char)>0 Then negVerdict=3 ;valuable bonus!
 If charFed(char)<>fed And fedSize(charFed(char))=<5
  If negBuyOut>0 And negPayOff<negBuyOut*2 Then negVerdict=4 ;roster too small
 EndIf
 If charFed(char)<>fed And fedSize(fed)=>55 Then negVerdict=5 ;no room!
 ;salary/contract objections
 If negVerdict=0 And negSalary<charSalary(char) And charContract(char)>0 And charFed(char)<>fed ;And negContract=>20 
  negVerdict=6 ;earning more than that already!
 EndIf
 If negVerdict=0 And negContract=<20 And negSalary<negWorth-((negWorth/50)*(20-negContract)) Then negVerdict=7 ;less than worth!
 If negVerdict=0 And negContract>20 And negSalary<negWorth+((negWorth/50)*(negContract-20)) Then negVerdict=8 ;more money for long contract
 ;consider bribes
 bribe=0
 If (charFed(negChar)=fed Or charFed(negChar)=>7) And negPayOff=>(negWorth*5) Then bribe=1
 ;get new worth based on contract
 If negContract=<20 Then negProjWorth=negWorth-((negWorth/50)*(20-negContract))
 If negContract>20 Then negProjWorth=negWorth+((negWorth/50)*(negContract-20))
 ;status objection
 If charHap(char)=>50
  If negVerdict=0 And negSalary<negProjWorth+(negProjWorth/4) And bribe=0 And TitleHolder(char)>0
   negVerdict=11 ;champion where he is
  EndIf
  If negVerdict=0 And negSalary<negProjWorth+(negProjWorth/5) And bribe=0 And fedPop(fed)<fedPop(charFed(char))
   negVerdict=9 ;already working somewhere better
  EndIf
  If negVerdict=0 And negSalary<negProjWorth+(negProjWorth/4) And bribe=0 And fedPop(fed)<charPop(char) And (fedPop(fed)<fedPop(charFed(char)) Or fed=charFed(char))
   negVerdict=10 ;too big for fed
  EndIf
  If negVerdict=0 And negSalary<negProjWorth+(negProjWorth/5) And bribe=0 And GetStyle(char)=>50 And fedRep(fed)=<50 And fedRep(fed)<fedRep(charFed(char))
   negVerdict=12 ;fed is too hardcore
  EndIf
  If negVerdict=0 And negSalary<negProjWorth+(negProjWorth/5) And bribe=0 And GetStyle(char)=<35 And fedRep(fed)>50 And fedRep(fed)>fedRep(charFed(char))
   negVerdict=13 ;fed is too boring
  EndIf
 EndIf
 ;personal objections
 If negVerdict=0 And negSalary<negProjWorth+(negProjWorth/5) And bribe=0 And charHap(char)=>85 And charFed(char)<>fed
  negVerdict=14 ;blissfully happy
 EndIf
 If negVerdict=0 And negSalary<negProjWorth+(negProjWorth/4) And bribe=0 And charFed(char)=fed And (charHap(char)<50 Or charRealEnemy(char)=fedBooker(fed))
  negVerdict=15 ;too unhappy to renew
 EndIf
 enemy=0
 For count=1 To fedSize(fed)
  If fedRoster(fed,count)=charRealEnemy(char) Then enemy=1
 Next
 If negVerdict=0 And negSalary<negProjWorth+(negProjWorth/2) And bribe=0 And enemy=1 And charFed(char)<>fed
  negVerdict=16 ;reluctant to join enemy
 EndIf
 If negVerdict=0 And negSalary<negProjWorth+(negProjWorth/2) And bribe=0 And enemy=1 And charFed(char)=fed
  negVerdict=17 ;reluctant to stay with enemy
 EndIf
 friend=0
 For count=1 To fedSize(charFed(char))
  If fedRoster(charFed(char),count)=charRealFriend(char) Then friend=1
 Next
 If negVerdict=0 And negSalary<negProjWorth+(negProjWorth/4) And bribe=0 And friend=1 And charFed(char)<>fed
  negVerdict=18 ;reluctant to leave friend
 EndIf
End Function

;CALCULATE WRESTLER VALUE (out of 840)
Function GetValue(char)
 valPop=charPop(char)-30
 If valPop<0 Then valPop=0
 valPop=valPop*5
 valStr=charStr(char)-30
 If valStr<0 Then valStr=0
 valSkl=charSkl(char)-30
 If valSkl<0 Then valSkl=0
 valAgl=charAgl(char)-30
 If valAgl<0 Then valAgl=0
 valStam=charStam(char)-30
 If valStam<0 Then valStam=0
 valCharm=charCharm(char)-30
 If valCharm<0 Then valCharm=0
 valTough=charTough(char)-30
 If valTough<0 Then valTough=0
 value=valPop+valStr+valSkl+valAgl+valStam+valTough+valCharm
 If charAge(char)<optOldAge Then value=value/7 Else value=value/8
 If value>99 Then value=99
 If value<1 Then value=1
 Return value
End Function

;CALCULATE WRESTLER VALUE RATING (out of 5)
Function GetRating(char)
 value=GetValue(char)
 rating=1
 If value=>25 And value<45 Then rating=2
 If value=>45 And value<60 Then rating=3
 If value=>60 And value<75 Then rating=4
 If value=>75 Then rating=5
 Return rating
End Function

;CALCULATE HARDCORE PREFERENCE
Function GetStyle(char)
 value=(100-charTough(char))+charRep(char)
 value=value/2
 Return value
End Function

;GET VALUE TO NEAREST ???
Function RoundOff(value,degree)
 floater#=value/degree
 inty=Int(floater#)
 returner=inty*degree
 Return returner
End Function 

;////////////////////// 22. CONTRACT SALE /////////////////////////////
Function ContractSale()
;get setting
negSetting=0
If negTopic=1 ;-1=payed release, 0=regular release, 1=sell contract, 2=approached
 If charContract(negChar)>0 And fed=7 Then negTopic=-1
 If charContract(negChar)=0 Then negTopic=0
EndIf
If negTopic=2 Then camFoc=2 Else camFoc=1
Loader("Please Wait","Visiting "+fedName$(fed)+"...")
PrepareMeeting()
ChannelVolume chSong,0.5
;contract value
negBuyOut=0 : negVerdict=0
negBuyOut=charContract(negChar)*charSalary(negChar)
negBuyOut=RoundOff(negBuyOut,100)
negPayOff=Rnd(negBuyOut/2,negBuyOut)
If negTopic=-1 Or negTopic=2 Then negPayOff=negBuyOut
negPayOff=RoundOff(negPayOff,100)
;interest guantlet
negChances=Rnd(1,GetRating(negChar))
If negTopic=2 Then negChances=Rnd(1,GetRating(negChar)*2)
If charPop(negChar)>fedPop(fed) Then negChances=negChances+1
If TitleHolder(negChar)>0 Then negChances=negChances+1
If charInjured(negChar)>0 Then negChances=negChances-1
If charInjured(negChar)>4 Then negChances=negChances-1
If charAge(negChar)=>optOldAge Then negChances=negChances-1
If charContract(negChar)=>10 Then negChances=negChances-1
If charContract(negChar)=>20 Then negChances=negChances-1
If charContract(negChar)=>30 Then negChances=negChances-1
If negPayOff>fedBank(fed)/2 Then negChances=negChances-1
If fed=8 And (charPop(negChar)<80 Or charCharm(negChar)<80) Then negChances=0
If negPayOff=>fedBank(fed) Then negChances=0
If fedSize(fed)=55 Then negChances=0
If charInjured(negChar)>10 Then negChances=0
If negChances<0 Then negChances=0
If negTopic=2 Or (fed=7 And fedSize(fed)<55) Then negChances=negChances+1 ;guaranteed reaction
;FPS
period=1000/FPS  
time=MilliSecs()-period
;MAIN LOOP
negTim=0 : negStage=0 : camFoc=1
If negTopic=2 Then camFoc=2
keytim=0 : go=0 : gotim=0 : foc=1 : charged=0
While go=0

	Cls
	Repeat
		elapsed=MilliSecs()-time
	Until elapsed

	;how many 'frames' have elapsed	
	ticks=elapsed/period
	
	;fractional remainder
	tween#=Float(elapsed Mod period)/Float(period)
	
For k=1 To ticks
	time=time+period
	;If k=ticks Then CaptureWorld
	
	;portal
	If KeyDown(keyEscape) Or KeyDown(keyProceed) Or JoyDown(1) Or MouseDown(1)
	 If negStage<>2 And keytim=0 Then negTim=negTim+100 : PlaySound sMenuBrowse : keytim=10
	EndIf
	If negStage=>4 And negTim>300 Then go=1
	keytim=keytim-1
	If keytim<1 Then keytim=0 
	;CONFIRMATION
	If keytim=0 And negStage=2
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=6
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=6
	 If foc<1 Then foc=1
	 If foc>2 Then foc=2
	 If KeyDown(keyProceed) Or JoyDown(1) Or MouseDown(1)
	  PlaySound sMenuGo : negTim=0 : keytim=10
	  If foc=1 And negTopic>0 Then negStage=4
	  If foc=2 And negTopic>0 ;raising the stakes
	   negStage=1 : negChances=negChances-1
	   If negChances<0 Then negChances=0
	   adder=Rnd(negPayOff/10,negPayOff/2)
	   negPayOff=negPayOff+adder
	   negPayOff=RoundOff(negPayOff,100)
	   If negPayOff=>fedBank(fed) Then negChances=0
	   randy=Rnd(0,3)
	   If randy=0 Then negChances=0
	   negVerdict=Rnd(1,3)
	  EndIf
	  If foc=1 And negTopic=<0 Then negStage=4
	  If foc=2 And negTopic=<0 Then negStage=5
	 EndIf
	EndIf 
	;limit
	If negPayOff>fedBank(fed) And negTopic=>0 Then negPayOff=fedBank(fed)  
	If negPayOff<0 Then negPayOff=0
	
	;SPEAKING
	negTim=negTim+1
	For cyc=1 To no_plays
	 FacialExpressions(cyc)
	Next
	;CAMERA
	Camera()
	;If camZ#<705 Then camZ#=705
	PointEntity light,p(1)
	
UpdateWorld
Next  
RenderWorld 1

;DISPLAY
SetFont font3
r1=100 : g1=100 : b1=100
r2=250 : g2=250 : b2=250
x=400 : y=520 : promoCam=1
pSpeaking(1)=0 : pSpeaking(2)=0 : pSpeaking(3)=0
g=GetGender(negChar)
;INTRODUCTIONS
;-1. Payed Release
If negStage=0 And negTopic=-1
 If negTim>25 And negTim<275
  PassTheMic(1,0,0)
  OutlineS("Hi, "+charName$(pChar(2))+". We need to release "+charName$(negChar),x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("from "+Lower$(His$(g))+" "+fedName$(charFed(negChar))+" contract...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>300 And negTim<550
  PassTheMic(3,0,1)
  OutlineS("Hold on, "+charName$(gamChar)+"! I've still got "+charContract(negChar)+" weeks",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("left on my "+fedName$(charFed(negChar))+" contract...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>575 And negTim<825
  PassTheMic(3,0,1)
  OutlineS("At $"+GetFigure(charSalary(negChar))+" per week, you'd have to pay me",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("$"+GetFigure(negPayOff)+" to terminate that agreement...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>850 And negTim<1100 And negChances>0
  PassTheMic(2,0,1)
  OutlineS(He$(g)+"'s right, "+charName$(gamChar)+". We can't take "+Him$(g),x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("off your hands until all this paperwork is settled...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>850 And negTim<1100 And negChances=0
  PassTheMic(2,0,1)
  OutlineS("This is all irrelevant because there's no room for",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS(charName$(negChar)+" on the "+fedName$(fed)+" roster!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>1125 And negChances>0 Then negStage=2 : negTim=0
 If negTim>1125 And negChances=0 Then negStage=5 : negTim=0
EndIf
;0. Release
If negStage=0 And negTopic=0
 If negTim>25 And negTim<275
  PassTheMic(1,0,0)
  OutlineS(charName$(negChar)+"'s contract with "+fedName$(charFed(negChar)),x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("has expired - so we're looking to release "+Him$(g)+"...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>300 And negTim<550
  PassTheMic(1,0,0)
  OutlineS("How would you like to give "+Him$(g)+" a spot on YOUR",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("roster, over here at "+fedName$(fed)+"?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>575 Then negStage=1 : negTim=0
EndIf
;1. Regular Sale
If negStage=0 And negTopic=1
 If negTim>25 And negTim<275
  PassTheMic(1,0,0)
  OutlineS("Hi, "+charName$(pChar(2))+". I'd like to talk to you about",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("bringing "+charName$(negChar)+" to "+fedName$(fed)+"...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>300 And negTim<550
  PassTheMic(1,0,0)
  OutlineS(He$(g)+"'s currently tied to "+fedName$(charFed(negChar)),x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("with a "+charContract(negChar)+" week contract, worth $"+GetFigure$(charSalary(negChar))+" per week...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>575 And negTim<825
  PassTheMic(1,0,-1)
  OutlineS("That contract is worth $"+GetFigure$(negBuyOut)+", but how much would",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("you pay to secure "+charName$(negChar)+"'s talents?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>850 Then negStage=1 : negTim=0
EndIf
;2. Approach
If negStage=0 And negTopic=2
 If negTim>25 And negTim<275
  PassTheMic(2,0,0)
  OutlineS("Hi, "+charName$(gamChar)+". I'd like to talk to you about",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("bringing "+charName$(negChar)+" to "+fedName$(fed)+"...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>300 And negTim<550
  PassTheMic(1,0,1)
  OutlineS(He$(g)+"'s currently tied to "+fedName$(charFed(negChar)),x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("with a "+charContract(negChar)+" week contract, worth $"+GetFigure$(charSalary(negChar))+" per week...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>575 And negTim<825
  PassTheMic(1,0,1)
  OutlineS("That contract is worth $"+GetFigure$(negBuyOut)+", so how much",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("would you offer us to release "+charName$(negChar)+"?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>850 Then negStage=1 : negTim=0
EndIf
;REGULAR RESPONSES
If negStage=1 And negTim>5 Then camFoc=2
If negStage=1 And negTopic=>1
 If negTim>25 And negTim<175 And negChances=0 And negVerdict=0
  PassTheMic(2,0,1)
  OutlineS("Sorry, but we're not interested in signing "+charName$(negChar)+"...",x,y+17,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>25 And negTim<275 And negChances=0 And negVerdict>0 
  PassTheMic(2,0,1)
  OutlineS("Alright, forget it! "+charName$(negChar)+" hasn't got what it",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("takes to cut it at "+fedName$(fed)+" anyway...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>25 And negTim<275 And negChances>0 And negChances=<2 And negVerdict=0 
  PassTheMic(2,0,-1)
  OutlineS("We're not that interested in "+charName$(negChar)+",",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("but i could offer you $"+GetFigure$(negPayOff)+" for "+Him$(g)+"?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>25 And negTim<275 And negChances>2 And negVerdict=0 
  PassTheMic(2,0,0)
  OutlineS("We'd like to bring "+charName$(negChar)+" to "+fedName$(fed)+".",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("Would you accept $"+GetFigure$(negPayOff)+" for "+Him$(g)+"?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>25 And negTim<175 And negChances>0 And negVerdict>0
  PassTheMic(2,0,-1)
  If negVerdict=1 Then OutlineS("Alright... how about $"+GetFigure$(negPayOff)+"?",x,y+17,r1,g1,b1,r2,g2,b2)
  If negVerdict=2 Then OutlineS("Well... what would you say to $"+GetFigure$(negPayOff)+"?",x,y+17,r1,g1,b1,r2,g2,b2)
  If negVerdict=3 Then OutlineS("We could be willing to stretch to $"+GetFigure$(negPayOff)+"?",x,y+17,r1,g1,b1,r2,g2,b2)
 EndIf
 If negChances>0 
  If (negVerdict=0 And negTim>300) Or (negVerdict>0 And negTim>200) Then negStage=2 : negTim=0
 EndIf
 If negChances=0 
  If (negVerdict=0 And negTim>200) Or (negVerdict>0 And negTim>300) Then negStage=5 : negTim=0
 EndIf
EndIf
;RELEASE RESPONSES
If negStage=1 And negTopic=0
 If negTim>25 And negTim<275 And negChances=0
  PassTheMic(2,0,1)
  OutlineS("Sorry, but i don't think there's a place for",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS(charName$(negChar)+" on the "+fedName$(fed)+" roster...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>25 And negTim<275 And negChances>0 
  PassTheMic(2,0,0)
  OutlineS("Sure, we'll take "+charName$(negChar)+" off your hands!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("Leave "+Him$(g)+" here and we'll discuss terms later...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>300 And negChances>0 Then negStage=2 : negTim=0
 If negTim>300 And negChances=0 Then negStage=5 : negTim=0
EndIf
;CONFIRMATION
If negStage=2
 SetFont font1 : x=400 : y=520
 PassTheMic(1,0,-1)
 If negTopic=>1 
  DrawBox(1,x,y,1,0) : DrawOption(1,x,y,"ACCEPT $"+GetFigure$(negPayOff),"",0)
  DrawBox(2,x,y+35,1,0) : DrawOption(2,x,y+35,"REJECT OFFER","",0)
 EndIf
 If negTopic=0 
  DrawBox(1,x,y,1,0) : DrawOption(1,x,y,"CONFIRM RELEASE","",0)
  DrawBox(2,x,y+35,1,0) : DrawOption(2,x,y+35,"BACK OUT","",0)
 EndIf
 If negTopic=-1 
  DrawBox(1,x,y,1,0) : DrawOption(1,x,y,"PAY $"+GetFigure$(negPayOff),"",0)
  DrawBox(2,x,y+35,1,0) : DrawOption(2,x,y+35,"BACK OUT","",0)
 EndIf
EndIf
;ENDING
;confirm success
If negStage=4 And negTim>10 
 If negTopic>0 Then camFoc=2 Else camFoc=3
EndIf
If negStage=4 And negTim>25 And negTim<275 And negTopic>0
 PassTheMic(2,0,0) : r1=0 : g1=100 : b1=0 : r2=150 : g2=250 : b2=150
 OutlineS("Great! Welcome to the show, "+charName$(negChar)+"!",x,y,r1,g1,b1,r2,g2,b2)
 OutlineS("I hope you enjoy your time with us...",x,y+35,r1,g1,b1,r2,g2,b2)
EndIf
If negStage=4 And negTim>25 And negTim<275 And negTopic=0
 PassTheMic(3,0,1) : charRealEnemy(negChar)=gamChar
 OutlineS("It's your loss, "+charName$(gamChar)+"! In a few months",x,y,r1,g1,b1,r2,g2,b2)
 OutlineS("you'll be begging me to come back...",x,y+35,r1,g1,b1,r2,g2,b2)
EndIf
If negStage=4 And negTim>25 And negTim<275 And negTopic=-1
 PassTheMic(3,0,1) : charRealEnemy(negChar)=gamChar
 OutlineS("You paid to get rid of me?! Good! Who wants to",x,y,r1,g1,b1,r2,g2,b2)
 OutlineS("work at "+fedName$(gamFed)+" anyway...",x,y+35,r1,g1,b1,r2,g2,b2)
EndIf
;exchange money
If negStage=4 And charged=0 And negTim>27 
 PlaySound sCash : charged=1
 If negTopic=>1 Then fedBank(fed)=fedBank(fed)-negPayOff
 If negTopic=>1 Then fedBank(charFed(negChar))=fedBank(charFed(negChar))+negPayOff
 If negTopic=-1 Then fedBank(charFed(negChar))=fedBank(charFed(negChar))-negPayOff
EndIf
;confirm breakdown
If negStage=5 And negTim>10 Then camFoc=1
If negStage=5 And negTim>25 And negTim<275
 PassTheMic(1,0,1) : r1=100 : g1=0 : b1=0 : r2=250 : g2=150 : b2=150
 OutlineS("OK, this meeting isn't going anywhere...",x,y,r1,g1,b1,r2,g2,b2)
 OutlineS("Let's just forget about it for the timebeing.",x,y+35,r1,g1,b1,r2,g2,b2)
EndIf
;stat reminders
If negTim>5 Or negStage>0
 If camFoc=1 Then DrawFedProfile(gamFed,200,30)
 If camFoc=2 Then DrawFedProfile(fed,200,30)
 If camFoc=3 Then DrawProfile(negChar,190,27)
EndIf
;cursor
If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect 
DrawImage gCursor,MouseX()+10,MouseY()+9

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()

Wend
;free entities
ChannelVolume chSong,1	
FreeEntity arena
FreeTexture tPicture1
FreeEntity dummy
FreeEntity light
FreeEntity cam 
FreeEntity camPivot
For cyc=1 To no_plays
 FreeEntity p(cyc)
Next
For cyc=1 To 6
 FreeEntity i(cyc)
Next
;make transition
If negStage=4
 Trade(negChar,charFed(negChar),fed)
 ;formulate new contract
 GetNewContract(negChar)
 SaveChars()
 SaveFeds()
 SaveProgress()
EndIf
;proceed
fed=gamFed
If negStage=4 Then screen=17 Else screen=13
End Function

;FORMULATE A NEW CONTRACT
Function GetNewContract(char)
 negWorth=GetValue(char)*GetValue(char)
 ;charSalary(char)=Rnd(negWorth/2,negWorth)
 charSalary(char)=negWorth
 charContract(char)=Rnd(4,40)
 If charFed(char)=7
  charSalary(char)=0 : charContract(char)=0
  charHap(char)=charHap(char)/2
 Else
  If charHap(char)<50 Then charHap(char)=50 
  charHap(char)=charHap(char)+Rnd(1,15)
  If charHap(char)>99 Then charHap(char)=99
 EndIf
 If charFed(char)=8 Then charSalary(char)=charSalary(char)*2
 charSalary(char)=RoundOff(charSalary(char),10)
End Function

;////////////////////// 20. TRAINING /////////////////////////////
Function Training()
Loader("Please Wait","Preparing to work out...")
;camera & atmos
camPivot=CreatePivot()
cam=CreateCamera()
CameraViewport cam,0,0,GraphicsWidth(),GraphicsHeight()
camX#=230 : camZ#=730 : camY#=5
camType=1 : camFoc=1 : camSpeed#=0.5
PositionEntity cam,camX#,camY#,camZ#
camTemper=0 : camTempFoc=0
AmbientLight 210,200,180
light=CreateLight(1) 
PositionEntity light,-95,45,700
LightColor light,180,180,180
camOldX#=camX# : camOldZ#=camZ# : camOldY#=camY#
;locker room
arena=LoadAnimMesh("world/arena/arena.3ds")
RotateEntity arena,0,270,0
EntityOrder arena,9
;trainee
cyc=1 : no_plays=1
p(cyc)=LoadAnimMesh("model/bodies/body"+charModel(negChar,2)+".3ds");0
scaler#=charHeight(negChar)*0.0025
ScaleEntity p(cyc),0.37+scaler#,0.37+scaler#,0.37+scaler#
Seq(305)=LoadAnimSeq(p(cyc),"model/sequences/taunts.3ds") ;source
Seq(302)=LoadAnimSeq(p(cyc),"model/sequences/movement.3ds") ;movement
Seq(0)=ExtractAnimSeq(p(cyc),2125,2155,Seq(305)) ;rest
Seq(1)=ExtractAnimSeq(p(cyc),2165,2195,Seq(305)) ;press up
Seq(2)=ExtractAnimSeq(p(cyc),2220,2270,Seq(305)) ;stretching
Seq(3)=ExtractAnimSeq(p(cyc),   0,  80,Seq(302)) ;run
Seq(4)=ExtractAnimSeq(p(cyc),2280,2320,Seq(305)) ;sit up
Seq(5)=ExtractAnimSeq(p(cyc),1495,1535,Seq(305)) ;speech
Seq(6)=ExtractAnimSeq(p(cyc),2340,2390,Seq(305)) ;abuse!
Seq(7)=ExtractAnimSeq(p(cyc),2165,2390,Seq(305)) ;marathon
Animate p(cyc),1,Rnd(0.1,0.4),Seq(0),0
EntityOrder p(cyc),8
GetLimbs(cyc)
ApplyCostume(cyc,negChar,2)
GetAccessories(cyc,negChar,2) 
For count=19 To no_weapLimbs
 HideEntity pLimb(cyc,count)
Next
pX#(cyc)=280 : pY#(cyc)=2.2 : pZ#(cyc)=781
PositionEntity p(cyc),pX#(cyc),pY#(cyc),pZ#(cyc)
RotateEntity p(cyc),0,130,0
pHeel(cyc)=charHeel(negChar)
pProjection(cyc)=0
pOldState(cyc)=-1
;shadow
If optShadows=1
 pShadow(cyc)=LoadSprite("world/sprites/shadow.bmp",12)
 ScaleSprite pShadow(cyc),9,9
 RotateEntity pShadow(cyc),90,0,0
 SpriteViewMode pShadow(cyc),2 
 EntityAlpha pShadow(cyc),0.2
 EntityColor pShadow(cyc),200,200,200
 PositionEntity pShadow(cyc),pX#(cyc),pY#(cyc)+0.1,pZ#(cyc)
EndIf
;camera dummy
dummy=CreatePivot()
PositionEntity dummy,pX#(1)+8,20,pZ#(1)-3
;FPS
ChannelVolume chSong,0.5
period=1000/FPS  
time=MilliSecs()-period
;MAIN LOOP
negTim=0 : camFoc=1
keytim=0 : go=0 : gotim=0 : foc=1 : charged=0
While go=0

	Cls
	Repeat
		elapsed=MilliSecs()-time
	Until elapsed

	;how many 'frames' have elapsed	
	ticks=elapsed/period
	
	;fractional remainder
	tween#=Float(elapsed Mod period)/Float(period)
	
For k=1 To ticks
	time=time+period
	;If k=ticks Then CaptureWorld
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;portal
    gotim=gotim+1
	If gotim>20 
	 If KeyDown(keyEscape) Then go=-1
	 If KeyDown(keyProceed) Or JoyDown(1) Or MouseDown(1)
	  If foc=<7 And keytim=0 
	   charTraining(negChar)=foc : keytim=10
	   PlaySound sPain(2) : PlaySound sShuffle
	  EndIf
	  If foc=8 And keytim=0 Then go=2
	  If foc=9 And keytim=0 Then go=1
	 EndIf
	EndIf
	
	;CONFIGURE
	If keytim=0 And gotim>20 
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=6 ;: PlaySound sMenuSelect
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=6 ;: PlaySound sMenuSelect
	 If foc>9 Then foc=0
	 If foc<0 Then foc=9
	EndIf  
	
	;SEQUENCE
	speeder#=1.2
	If charTraining(negChar)=0 Then speeder#=0.2
	If charTraining(negChar)=3 Then speeder#=2.5
	If charTraining(negChar)=5 Then speeder#=0.5    	
	pState(1)=charTraining(negChar)
	If pState(1)<>pOldState(1)
	 If pState(1)<>7 Then Animate p(1),1,speeder#,Seq(pState(1)),5
	 If pState(1)=7 Then Animate p(1),2,speeder#,Seq(pState(1)),5
     pOldState(1)=pState(1)
    EndIf   
	;SPEAKING
	If charTraining(negChar)>0 Then pSpeaking(1)=1 Else pSpeaking(1)=0 
	FacialExpressions(1)
	;CAMERA
	Camera()
	PointEntity light,p(1)
	
UpdateWorld
Next  
RenderWorld 1

;DISPLAY
If gotim>20 
 ;options
 x=600 : y=190
 SetFont font1
 DrawBox(0,x,y,1,0) : DrawOption(0,x,y,"NOTHING","",0) 
 DrawBox(1,x,y+30,1,0) : DrawOption(1,x,y+30,"STRENGTH","",0) 
 DrawBox(2,x,y+60,1,0) : DrawOption(2,x,y+60,"SKILL","",0) 
 DrawBox(3,x,y+90,1,0) : DrawOption(3,x,y+90,"AGILITY","",0) 
 DrawBox(4,x,y+120,1,0) : DrawOption(4,x,y+120,"STAMINA","",0) 
 DrawBox(5,x,y+150,1,0) : DrawOption(5,x,y+150,"CHARISMA","",0) 
 DrawBox(6,x,y+180,1,0) : DrawOption(6,x,y+180,"TOUGHNESS","",0) 
 DrawBox(7,x,y+210,1,0) : DrawOption(7,x,y+210,"EVERYTHING","",0) 
 DrawBox(8,x,y+250,1,0) : DrawOption(8,x,y+250,"SPARRING SESSION","",0) 
 DrawBox(9,x,y+285,1,0) : DrawOption(9,x,y+285,"SAVE & EXIT","",0) 
 ;highlighter
 y=y+20
 DrawImageRect charPhoto(negChar),x-70,y+(30*charTraining(negChar)),0,0,70,55
 DrawImageRect charPhoto(negChar),x+70,y+(30*charTraining(negChar)),0,0,70,55
 ;effects
 x=195 : y=22 : char=negChar
 DrawProfile(char,x,y)
 SetFont font0
 StatProgress(x-7,y+14,charOldPop(char),charPop(char))
 StatProgress(x-7,y+29,charOldStr(char),charStr(char))
 StatProgress(x-7,y+44,charOldSkl(char),charSkl(char))
 StatProgress(x-7,y+59,charOldAgl(char),charAgl(char))
 StatProgress(x-7,y+74,charOldStam(char),charStam(char)) 
 StatProgress(x+88,y+14,charOldCharm(char),charCharm(char))
 StatProgress(x+88,y+29,charOldTough(char),charTough(char))
 StatProgress(x+88,y+44,charOldHap(char),charHap(char))
 StatProgress(x+88,y+59,charOldRep(char),charRep(char))
EndIf
;cursor
If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect 
DrawImage gCursor,MouseX()+10,MouseY()+9

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()

Wend
;free entities
PlaySound sMenuGo
ChannelVolume chSong,1	
FreeEntity arena
FreeEntity dummy
FreeEntity light
FreeEntity cam 
FreeEntity camPivot
FreeEntity p(1)
If optShadows=1 Then FreeEntity pShadow(cyc)
;proceed
screen=19
;sparring
If go=2
 matchPreset=2 : GetMatch() : matchPromo=0
 pChar(1)=negChar : pChar(2)=0 : pChar(3)=0
 pChar(2)=GetTrainee() : pChar(3)=GetTrainee()
 pControl(1)=3 : pControl(2)=0 : pControl(3)=0
 arenaPreset=7 : arenaAtmos=Rnd(0,4) : arenaCrowd=0
 arenaApron=0 : arenaCanvas=0 : arenaRopes=4 : arenaMatting=2
 screen=3
EndIf
End Function

;GET TRAINEE
Function GetTrainee()
 trainee=0
 For count=1 To fedSize(fed)
  char=fedRoster(fed,count)
  If trainee=0 Then randy=0 Else randy=Rnd(0,3)
  If randy=0 And charTraining(char)>0 And char<>pChar(1) And char<>pChar(2) And char<>pChar(3)
   trainee=char
  EndIf
 Next
 While trainee=0 
  char=fedRoster(fed,Rnd(1,fedSize(fed)))
  trainee=char
  If char=pChar(1) Or char=pChar(2) Or char=pChar(3) Then trainee=0
 Wend
 Return trainee
End Function

;HIGHLIGHT TRAINING PROGRESS
Function StatProgress(x,y,oldValue,newValue)
 If oldValue<newValue Then OutlineStraight("+"+(newValue-oldValue),x,y,0,0,0,0,225,0)
 If oldValue>newValue Then OutlineStraight((newValue-oldValue),x,y,0,0,0,225,0,0) 
End Function
 