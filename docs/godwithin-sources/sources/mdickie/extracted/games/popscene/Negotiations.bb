;//////////////////////////////////////////////////////////////////////////////
;-------------------------- POPSCENE: NEGOTIATIONS ----------------------------
;//////////////////////////////////////////////////////////////////////////////

;///////////// LOAD MEETING SETTING ///////////////////////////
Function PrepareMeeting()
 ;calculate cast
 no_plays=7
 For count=1 To no_plays
  pChar(count)=0
 Next
 pChar(1)=gamStar(slot)
 If negSetting=0
  For count=2 To 5
   For cyc=1 To 5
    char=gamChar(slot,cyc)
    If char>0 And char<>negChar And char<>labOwner(label) And charVacant(char)=0 And char<>pChar(1) And char<>pChar(2) And char<>pChar(3) And char<>pChar(4) And char<>pChar(5)
     pChar(count)=char
    EndIf
   Next
  Next
 EndIf
 pChar(6)=negChar
 If labOwner(label)>0 And labOwner(label)<>negChar And label<>gamLabel And negSetting=0
  pChar(7)=labOwner(label)
 EndIf
 ;camera
 camPivot=CreatePivot()
 cam=CreateCamera()
 CameraViewport cam,0,0,GraphicsWidth(),GraphicsHeight()
 camX#=-90 : camY#=45 : camZ#=-115
 If camFoc=6 Then camX#=20 : camY#=40 : camZ#=25
 If negSetting=1 Then camX#=45 : camY#=20 : camZ#=-100 
 PositionEntity cam,camX#,camY#,camZ#
 camType=1
 ;lighting
 AmbientLight 150,150,150
 light=CreateLight(1) 
 LightColor light,160,150,120
 PositionEntity light,0,50,-20
 ;location
 tVideo(7)=LoadTexture("Graphics/Label0"+label+".bmp")
 world=LoadAnimMesh("World/Office/Office.3ds")
 RotateEntity world,0,0,0
 EntityOrder world,9
 EntityTexture FindChild(world,"Picture02"),tVideo(7),0,2
 wNorth#=55 : wSouth#=-180
 wEast#=75 : wWest#=-145
 wTop#=70 : wBottom#=3
 wStageX#=0 : wStageY#=2 : wStageZ#=0 
 ;PREPARE COSTUME CHANGE
 If screen=10 And (negTopic=14 Or negTopic=20)
  ;back-up current costume
  If negTopic=14 Then guy=negChar Else guy=gamStar(slot)
  charBody(0)=charBody(guy)
  charArms(0)=charArms(guy)
  charLegs(0)=charLegs(guy)
  ;copy idol
  its=0
  Repeat
   its=its+1 : idol=Rnd(1,no_chars)
  Until (GetRace(idol)=GetRace(guy) And idol<>guy) Or its>1000
  charBody(guy)=charBody(idol)
  charArms(guy)=charArms(idol)
  charLegs(guy)=charLegs(idol)
 EndIf
 ;CHARACTERS
 ;table locations
 If negSetting=0
  pX#(1)=-33 : pY#(1)=5 : pZ#(1)=-85 : pA#(1)=0
  pX#(2)=-4 : pY#(2)=5 : pZ#(2)=-79 : pA#(2)=23
  pX#(3)=-58 : pY#(3)=5 : pZ#(3)=-79 : pA#(3)=-25
  pX#(4)=17 : pY#(4)=5 : pZ#(4)=-68 : pA#(4)=43
  pX#(5)=-79 : pY#(5)=5 : pZ#(5)=-68 : pA#(5)=-43
  pX#(6)=-34 : pY#(6)=5 : pZ#(6)=-3 : pA#(6)=180
  pX#(7)=-60 : pY#(7)=2 : pZ#(7)=7 : pA#(7)=200
 EndIf
 ;casual locations
 If negSetting=1
  pX#(1)=-10 : pY#(1)=2 : pZ#(1)=-150 : pA#(1)=-50
  pX#(6)=15 : pY#(6)=2 : pZ#(6)=-150 : pA#(6)=50
 EndIf
 ;load models
 For cyc=1 To no_plays
  If pChar(cyc)>0
   ;model
   p(cyc)=LoadAnimMesh("Models/Bodies/"+textModel$(charModel(pChar(cyc)))+".3ds")
   pSeq(cyc,100)=LoadAnimSeq(p(cyc),"Models/Sequences/Standard.3ds")
   If negSetting=0 And cyc<>7 
    If charLabel(pChar(cyc))=6 And pChar(cyc)<>labOwner(6) And pChar(cyc)<>73 And pChar(cyc)<>74 And pChar(cyc)<>75
     pSeq(cyc,1)=ExtractAnimSeq(p(cyc),490,491,pSeq(cyc,100)) ;dead!!!
    Else
     pSeq(cyc,1)=ExtractAnimSeq(p(cyc),330,360,pSeq(cyc,100)) ;sitting
    EndIf   
   EndIf
   If negSetting=1 Or cyc=7 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),0,30,pSeq(cyc,100)) ;standing
   ;appearance
   If negSetting=1 Or cyc=7 Then scaler#=charHeight(pChar(cyc))*0.0025 Else scaler#=0
   ScaleEntity p(cyc),0.37+scaler#,0.37+scaler#,0.37+scaler#
   ApplyCostume(cyc,pChar(cyc))
   EntityTexture FindChild(p(cyc),"Head"),tEyes(charEyes(pChar(cyc))),0,5
   ;initiation
   PositionEntity p(cyc),pX#(cyc),pY#(cyc),pZ#(cyc)
   RotateEntity p(cyc),0,pA#(cyc),0
   Animate p(cyc),1,Rnd(0.2,0.4),pSeq(cyc,1),0
  EndIf
 Next
 ;point light
 PointEntity light,p(1)
End Function

;////////////////////// 6. CONTRACT NEGOTIATIONS /////////////////////////////
Function Negotiations()
;get setting
label=charLabel(negChar)
gamLabel=charLabel(gamStar(slot))
negSetting=0
If negTopic=1 Then Loader("Please Wait","Visiting "+labName$(label)+"...")
If negTopic<>1 Then Loader("Please Wait","Meeting "+charName$(negChar)+"...")
ChannelVolume chSong,0.5
;load setting
If negTopic=2 Then camFoc=1 Else camFoc=6
PrepareMeeting()
;initial contract (for labels)
If negTopic=1
 negChances=Rnd(1,gamPop/10)
 ;negChances=negChances*2
 negWorth=GetBandValue()
 If gamLabel=5 Then negWorth=negWorth/2
 current=charRoyalsA(gamStar(slot))+charRoyalsB(gamStar(slot))+charRoyalsC(gamStar(slot))
 If charContract(gamStar(slot))>0 And gamLabel<>5 And negWorth<current Then negWorth=current ;not less than current
 If negWorth>current+10 Then negWorth=current+10 ;not so much more than current
 negContract=36
 negPayOff=(negWorth*negWorth)*(negContract*charBandSize(gamStar(slot)))
 negRoyalsA=negWorth/4 
 negRoyalsB=negWorth/4
 negRoyalsC=negWorth/4
 If label=2 Then negRoyalsA=negRoyalsA+5 : negPayOff=negPayOff/2
 If label=3 Then negRoyalsB=negRoyalsB+5 : negPayOff=negPayOff/2
 If label=4 Then negRoyalsC=negRoyalsC+5 : negPayOff=negPayOff/2
 negPayOff=RoundOff(negPayOff,1000)
EndIf
;initial contract (for band members)
If negTopic=>2
 negChances=Rnd(1,charAtt(negChar)/10)
 ;negChances=negChances*2
 negWorth=GetValue(negChar)
 If charLabel(negChar)=5 ;desperation
  negChances=charAtt(negChar)/12
  negWorth=negWorth/2
 EndIf
 current=charRoyalsA(negChar)+charRoyalsB(negChar)+charRoyalsC(negChar)
 If charContract(negChar)>0 And label<>5 And negWorth<current Then negWorth=current ;not less than current
 If negWorth>current+10 Then negWorth=current+10 ;not so much more than current 
 negPayOff=0 : negContract=36
 negRoyalsA=negWorth/3 
 negRoyalsB=negWorth/3
 negRoyalsC=negWorth/3
 If negTopic=3 ;exagerate for collab's
  negRoyalsA=negRoyalsA+(negRoyalsA/6) 
  negRoyalsB=negRoyalsB+(negRoyalsB/6) 
  negRoyalsC=negRoyalsC+(negRoyalsC/6) 
  worther=GetValue(negChar)-20
  If worther<20 Then worther=20
  negContract=4 : negPayOff=((worther*(worther/2))*(worther/10))*(negContract*2)
  negPayOff=RoundOff(negPayOff,100)
 EndIf
 ;calculate available points
 tempA=0 : tempB=0 : tempC=0
 For count=1 To 5
  If gamChar(slot,count)>0 And gamChar(slot,count)<>gamStar(slot) And gamChar(slot,count)<>negChar
   tempA=tempA+charRoyalsA(gamChar(slot,count))
   tempB=tempB+charRoyalsB(gamChar(slot,count))
   tempC=tempC+charRoyalsC(gamChar(slot,count))
  EndIf
 Next
 negLimitA=100-tempA
 negLimitB=100-tempB
 negLimitC=100-tempC
EndIf
negTim=0 : negStage=0 : negVerdict=0
;frame rating
period=1000/FPS  
time=MilliSecs()-period
;MAIN LOOP
foc=1 : oldfoc=foc : charged=0
keytim=0 : go=0 : gotim=0
While go=0

	Cls
	Repeat
		elapsed=MilliSecs()-time
	Until elapsed
    ticks=elapsed/period
    tween#=Float(elapsed Mod period)/Float(period)
	
 For k=1 To ticks
	time=time+period
	
	;PORTAL
    keytim=keytim-1
	If keytim<1 Then keytim=0 
    gotim=gotim+1 : negTim=negTim+1 
    ;speed-ups
	If KeyDown(1) Or MouseDown(1)
	 If negStage<>1 And negStage<>3 And keytim=0 Then negTim=negTim+50 : keytim=5 ;: PlaySound sMenuBrowse
	EndIf
	If negStage=>4 And negTim>300 Then go=1
	
	;CONFIGURE CONTRACT
	If gotim>20 And keytim=0 And (negStage=1 Or negStage=3)
	 ;browse left
	 If MouseDown(2) And foc=<5 And negStage=1
	  PlaySound sMenuBrowse
	  range=GetRanger(negPayOff)
	  If range<1000 Then range=1000
	  If foc=1 Then negPayOff=negPayOff-range : keytim=2
	  If foc=2 Then negRoyalsA=negRoyalsA-1 : keytim=3
	  If foc=3 Then negRoyalsB=negRoyalsB-1 : keytim=3
	  If foc=4 Then negRoyalsC=negRoyalsC-1 : keytim=3
	  If foc=5 Then negContract=negContract-1 : keytim=3
	 EndIf
	 ;browse right
	 If MouseDown(1) And foc=<5 And negStage=1
	  PlaySound sMenuBrowse
	  range=GetRanger(negPayOff)
	  If range<1000 Then range=1000
	  If foc=1 Then negPayOff=negPayOff+range : keytim=2
	  If foc=2 Then negRoyalsA=negRoyalsA+1 : keytim=3
	  If foc=3 Then negRoyalsB=negRoyalsB+1 : keytim=3
	  If foc=4 Then negRoyalsC=negRoyalsC+1 : keytim=3
	  If foc=5 Then negContract=negContract+1 : keytim=3
	 EndIf
	 ;submit proposal
	 If MouseDown(1) And foc=6
	  PlaySound sMenuGo : keytim=10
	  If negStage=1 
	   negStage=2 : negTim=0 : foc=1
	   If negTopic=1 Then GetVerdict(gamStar(slot))
	   If negTopic=>2 Then GetVerdict(negChar)
	  EndIf
	  If negStage=3 Then negStage=4 : negTim=0
	 EndIf
	 ;quit
	 If KeyDown(1) Or (MouseDown(1) And foc=7) 
	  PlaySound sMenuBack : negStage=5 : negTim=0
	 EndIf
	EndIf
	;contract limits
	If negTopic=>2 
	 If negPayOff>gamBank(slot) Then negPayOff=gamBank(slot) 
	 If negRoyalsA>negLimitA Then negRoyalsA=negLimitA
	 If negRoyalsB>negLimitB Then negRoyalsB=negLimitB
	 If negRoyalsC>negLimitC Then negRoyalsC=negLimitC 
	EndIf 
	If negPayOff>100000000 Then negPayOff=100000000 
	If negPayOff<0 Then negPayOff=0
	If negRoyalsA<0 Then negRoyalsA=0
	If negRoyalsA>100 Then negRoyalsA=100 
	If negRoyalsB<0 Then negRoyalsB=0
	If negRoyalsB>100 Then negRoyalsB=100
	If negRoyalsC<0 Then negRoyalsC=0
	If negRoyalsC>100 Then negRoyalsC=100
	If negContract<1 Then negContract=1
	If negContract>50 Then negContract=50   
	
	;SPEAKING
	For cyc=1 To no_plays
	 If pChar(cyc)>0 Then FacialExpressions(cyc)
	Next
	
	;CAMERA
	Camera()
	
 UpdateWorld
 Next  
 RenderWorld 1

 ;DISPLAY
 DrawImage gLogoB,400,65
 For cyc=1 To no_plays
  pSpeaking(cyc)=0
 Next
 SetFont font(3)
 x=400 : y=520
 a=GetContext(gamStar(slot))
 g=GetGender(negChar)
 ;--------- INTRODUCTIONS -----------------
 ;1. Renew with existing label
 If negStage=0 And negTopic=1 And charLabel(gamStar(slot))=label
  If negTim>25 And negTim<325
   Speak(6,-1)
   Outline("Hi, "+charName$(gamStar(slot))+". Your contract with "+labName$(label),x,y,50,50,50,250,250,250)
   Outline("has expired, so we need to discuss your future...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negTim>350 And negTim<650
   Speak(6,1)
   Outline("We'd like to keep you on with this deal:",x,y+17,50,50,50,250,250,250)
  EndIf
  If negTim>675 Then negStage=1 : negTim=0 : keytim=5
 EndIf
 ;1. Approached by new label
 If negStage=0 And negTopic=1 And charLabel(gamStar(slot))<>label 
  If negTim>25 And negTim<325
   Speak(6,2)
   Outline("Hi, "+charName$(gamStar(slot))+". We invited you here today to",x,y,50,50,50,250,250,250)
   Outline("talk about bringing your act to "+labName$(label)+"...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negTim>350 And negTim<650
   Speak(6,1)
   Outline("We think you'd make a great addition to our roster, so",x,y,50,50,50,250,250,250)
   Outline("we're prepared to offer you this deal to make it happen:",x,y+35,50,50,50,250,250,250)
  EndIf
  If negTim>675 Then negStage=1 : negTim=0 : keytim=5
 EndIf
 ;2. renew existing member
 If negStage=0 And negTopic=2 And charBand(negChar)=gamStar(slot) 
  If negTim>25 And negTim<325
   Speak(1,-1)
   Outline("Hi, "+charName$(negChar)+". Your contract with "+Lower$(Us$(a))+" has expired,",x,y,50,50,50,250,250,250)
   Outline("so we need to draw up a new agreement...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negTim>350 And negTim<650
   Speak(1,1)
   Outline(We$(a)+"'d like to keep you on with this deal:",x,y+17,50,50,50,250,250,250)
  EndIf
  If negTim>675 Then negStage=1 : negTim=0 : keytim=5
 EndIf
 ;2. Sign up new band member
 If negStage=0 And negTopic=2 And charBand(negChar)<>gamStar(slot) 
  If negTim>25 And negTim<325
   Speak(1,-1)
   Outline("Hi, "+charName$(negChar)+". "+We$(a)+" wanted to meet with you today",x,y,50,50,50,250,250,250)
   Outline("to discuss bringing you on board for "+Lower$(Our$(a))+" latest record...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negTim>350 And negTim<650
   Speak(1,1)
   Outline(We$(a)+" think you'd make a great addition to "+Lower$(Our$(a))+" act, so",x,y,50,50,50,250,250,250)
   Outline(Lower$(Were$(a))+" prepared to offer you this deal to make it happen:",x,y+35,50,50,50,250,250,250)
  EndIf
  If negTim>675 Then negStage=1 : negTim=0 : keytim=5
 EndIf
 ;3. Collaberation offer
 If negStage=0 And negTopic=3 
  If negTim>25 And negTim<325
   Speak(6,2)
   Outline("Hi, "+charName$(gamStar(slot))+". I'm a huge fan of your work,",x,y,50,50,50,250,250,250)
   Outline("and i'd love to collaborate with you on your latest record!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negTim>350 And negTim<650
   Speak(6,1)
   Outline("We could get some great things done, don't you think?",x,y,50,50,50,250,250,250)
   Outline("These little details are all i'd ask in return:",x,y+35,50,50,50,250,250,250)
  EndIf
  If negTim>675 Then negStage=1 : negTim=0 : keytim=5
 EndIf
 ;--------------- CONTRACT SETUP --------------------
 If negStage=1 Or negStage=3
  SetFont font(1)
  x=338 : y=450
  If foc=<5 Then Speak(1,1)
  If foc=6 Then Speak(1,2)
  If foc=7 Then Speak(1,0)
  If optSubtitles>0 Then Color 0,0,0 : Rect 0,y-30,800,300,1
  DrawBox(1,x,y,0,125)
  DrawOption(1,x,y,"Pay-Off","$"+GetFigure$(negPayOff),125)
  DrawBox(2,x,y+35,0,125)
  DrawOption(2,x,y+35,"Music Sales",negRoyalsA+"%",125)
  DrawBox(3,x,y+65,0,125)
  DrawOption(3,x,y+65,"Ticket Sales",negRoyalsB+"%",125)
  DrawBox(4,x,y+95,0,125)
  DrawOption(4,x,y+95,"Endorsements",negRoyalsC+"%",125)
  DrawBox(5,x,y+130,0,125)
  DrawOption(5,x,y+130,"Contract",negContract+" weeks",125)
  DrawBox(6,610,y+65,0,0)
  If negStage=1 Then DrawOption(6,610,y+65,">>> PROPOSE >>>","",0)
  If negStage=3 Then DrawOption(6,610,y+65,">>> CONFIRM >>>","",0)
  DrawBox(7,190,y+65,0,0)
  DrawOption(7,190,y+65,"<<< WITHDRAW <<<","",0)
  ;royalty icons
  DrawImage gRoyalsA,424,y+35
  DrawImage gRoyalsB,425,y+65
  DrawImage gRoyalsC,425,y+94
  ;stat reminder
  If negTopic=1 Then DrawGamProfile(gamStar(slot),170,25,1)
  If negTopic=>2 Then DrawProfile(negChar,170,25,1) 
 EndIf
 ;------------------ 1. LABEL VERDICTS --------------------------------
 If negTopic=1
  If negStage=2 And negTim>5 Then camFoc=6 
  If negStage=2 And negVerdict=0
   If negTim>25 And negTim<325
    Speak(6,2)
    Outline("OK, i'm happy to draw up that contract for you!",x,y,0,50,0,150,250,150)
    Outline("Just confirm the details and it's a done deal...",x,y+35,0,50,0,150,250,150)
   EndIf
   If negTim>350 Then negStage=3 : negTim=0
  EndIf
  If negStage=2 And negVerdict=1
   If negTim>25 And negTim<325
    Speak(6,2)
    Outline("Oh, sorry - on second thought, i don't think we've",x,y,50,0,0,250,150,150)
    Outline("got enough room for you here at "+labName$(label)+"!",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(99) : negTim=10
  EndIf
  If negStage=2 And negVerdict=10
   If negTim>25 And negTim<325
    Speak(6,0)
    Outline("Who do you think you are demanding those royalties?!",x,y,50,0,0,250,150,150)
    Outline("The figures we offered you were perfectly reasonable...",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(1) : negTim=10
  EndIf
  If negStage=2 And negVerdict=11
   If negTim>25 And negTim<325
    Speak(6,0)
    Outline(negRoyalsA+"% of the CD royalties? That's the sweetest plum!",x,y,50,0,0,250,150,150)
    Outline("We'd rather not put all of our eggs in one basket...",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(1) : negTim=10
  EndIf
  If negStage=2 And negVerdict=12
   If negTim>25 And negTim<325
    Speak(6,0) 
    Outline("You want $"+GetFigure$(negPayOff)+" for a "+negContract+" week contract?!",x,y,50,0,0,250,150,150)
    Outline("I suggest that you be a little more realistic...",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(1) : negTim=10
  EndIf
  If negStage=2 And negVerdict=13
   If negTim>25 And negTim<325
    Speak(6,0) 
    Outline(negContract+" weeks? We can't invest in that little time!",x,y,50,0,0,250,150,150)
    Outline("We wouldn't be able to get anything done...",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(1) : negTim=10
  EndIf
 EndIf
 ;------------------ 2/3. CHARACTER VERDICTS --------------------------------
 If negTopic=>2
  If negStage=2 And negTim>5 
   If negVerdict=6 Or negVerdict=20 Then camFoc=7 Else camFoc=6 
  EndIf
  ;acceptances
  If negStage=2 And negVerdict=0 And (charFriend(negChar)=0 Or charBand(charFriend(negChar))<>gamStar(slot))
   If negTim>25 And negTim<325
    Speak(6,2)
    Outline("OK, i'm happy to sign up for that deal!",x,y,0,50,0,150,250,150)
    Outline("Give me the contract and i'll sign it right now...",x,y+35,0,50,0,150,250,150)
   EndIf
   If negTim>350 Then negStage=3 : negTim=0
  EndIf
  If negStage=2 And negVerdict=0 And charFriend(negChar)>0 And charBand(charFriend(negChar))=gamStar(slot)
   If negTim>25 And negTim<325
    Speak(6,2)
    If charFriend(negChar)<>gamStar(slot) Then Outline("OK, if "+charName$(charFriend(negChar))+" is on board then so am i!",x,y,0,50,0,150,250,150)
    If charFriend(negChar)=gamStar(slot) Then Outline("OK - it would be an honour to work with you, my friend!",x,y,0,50,0,150,250,150)
    Outline("Give me the contract and i'll sign it right now...",x,y+35,0,50,0,150,250,150)
   EndIf
   If negTim>350 Then negStage=3 : negTim=0
  EndIf
  ;urgent blocks
  If negStage=2 And negVerdict=1
   If negTim>25 And negTim<325
    Speak(6,-1)
    Outline("I'm flattered by your interest, but i'm far too busy",x,y,50,0,0,250,150,150)
    Outline("running "+labName$(label)+" to work as an artist!",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(99) : negTim=10
  EndIf
  If negStage=2 And negVerdict=2
   If negTim>25 And negTim<325
    Speak(6,0)
    Outline("There's no room for anybody else in your group!",x,y,50,0,0,250,150,150)
    Outline("You should be more careful about who you sign...",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(99) : negTim=10
  EndIf
  If negStage=2 And negVerdict=3
   If negTim>25 And negTim<325
    Speak(6,0)
    Outline("There's no room for me at "+labName$(gamLabel)+"!",x,y,50,0,0,250,150,150)
    Outline("Don't go making promises you can't keep...",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(99) : negTim=10
  EndIf
  If negStage=2 And negVerdict=4
   If negTim>25 And negTim<325
    Speak(6,-1)
    Outline("I can't leave "+labName$(label)+" right now.",x,y,50,0,0,250,150,150)
    Outline("I'm one of the few artists keeping the company afloat!",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(99) : negTim=10
  EndIf
  If negStage=2 And negVerdict=5
   If negTim>25 And negTim<325
    Speak(6,-1)
    Outline("I'm not leaving "+labName$(label)+" to slum it",x,y,50,0,0,250,150,150)
    Outline("on the independent circuit! That's behind me now...",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(99) : negTim=10
  EndIf
  If negStage=2 And negVerdict=6
   If negTim>25 And negTim<325
    Speak(7,0)
    Outline("Sorry to ruin your plans, but "+charName$(negChar)+" is DEAD!!!",x,y,50,0,0,250,150,150)
    Outline("I can't believe we dug up "+Lower$(His$(g))+" body for this charade...",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(99) : negTim=10
  EndIf
  If negStage=2 And negVerdict=7
   If negTim>25 And negTim<325
    Speak(6,0)
    Outline("I'm flattered by your interest, but i don't see myself",x,y,50,0,0,250,150,150)
    Outline("as an artist! I'm committed to my work as a radio DJ...",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(1) : negTim=10
  EndIf
 If negStage=2 And negVerdict=8
   If negTim>25 And negTim<325
    Speak(6,0)
    Outline("I'm flattered by your interest, but i don't see myself",x,y,50,0,0,250,150,150)
    Outline("as an artist! I'm committed to my work as a judge...",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(1) : negTim=10
  EndIf
  If negStage=2 And negVerdict=9
   If negTim>25 And negTim<325
    Speak(6,0)
    Outline("I'm flattered by your interest, but i don't see myself",x,y,50,0,0,250,150,150)
    Outline("as an artist! I'm committed to my work as an agent...",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(1) : negTim=10
  EndIf
  If negStage=2 And negVerdict=10
   If negTim>25 And negTim<325
    Speak(6,0)
    Outline("I'm flattered by your interest, but i don't see myself",x,y,50,0,0,250,150,150)
    Outline("as an artist! I'm committed to my work as a surgeon...",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(1) : negTim=10
  EndIf
  ;contract disputes
  If negStage=2 And negVerdict=20
   If negTim>25 And negTim<325
    Speak(7,0)
    Outline(charName$(negChar)+" is tied to "+labName$(label)+" for the",x,y,50,0,0,250,150,150)
    Outline("next "+charContract(negChar)+" weeks! That contract is worth $"+GetFigure$(negLabelBribe+(negLabelBribe/5))+"...",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(1) : negTim=10
  EndIf
  If negStage=2 And negVerdict=21
   If negTim>25 And negTim<325
    Speak(6,0)
    Outline("You expect me to work for NOTHING?! I suppose",x,y,50,0,0,250,150,150)
    Outline("you'd take us on tour in a 'slave ship' too?!",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(99) : negTim=10
  EndIf
  If negStage=2 And negVerdict=22
   If negTim>25 And negTim<325
    Speak(6,0)
    Outline("What's that - about "+negPoints+" points all together?",x,y,50,0,0,250,150,150)
    Outline("Come on! We both know i deserve more than that...",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(1) : negTim=10
  EndIf
  If negStage=2 And negVerdict=23
   If negTim>25 And negTim<325
    Speak(6,0)
    Outline("I'm cool with $"+GetFigure$(negPayOff)+", but where are my points at?",x,y,50,0,0,250,150,150)
    Outline("I still deserve a substantial taste of the profits!",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(1) : negTim=10
  EndIf
  If negStage=2 And negVerdict=24 And negPayOff=0
   If negTim>25 And negTim<325
    Speak(6,0)
    Outline("I'm supposed to sign on for "+negContract+" weeks in blind faith?",x,y,50,0,0,250,150,150)
    Outline("That kind of time is worth $"+GetFigure$(negCharBribe+(negCharBribe/5))+" in my world!",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(1) : negTim=10
  EndIf
  If negStage=2 And negVerdict=24 And negPayOff>0
   If negTim>25 And negTim<325
    Speak(6,0)
    Outline("No, i'm not happy with $"+GetFigure$(negPayOff)+" for "+negContract+" weeks!",x,y,50,0,0,250,150,150)
    Outline("I'd need $"+GetFigure$(negCharBribe+(negCharBribe/5))+" to sign on for that kind of time...",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(1) : negTim=10
  EndIf
  If negStage=2 And negVerdict=25 And negPayOff>0
   If negTim>25 And negTim<325
    Speak(6,0)
    Outline("That $"+GetFigure$(negPayOff)+" is for "+labName$(label)+" - now what about me?!",x,y,50,0,0,250,150,150)
    Outline("To sign on for "+negContract+" weeks, i'd need $"+GetFigure$(negCharBribe)+" on top of that...",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(1) : negTim=10
  EndIf
  If negStage=2 And negVerdict=26
   If negTim>25 And negTim<325
    Speak(6,0)
    Outline("Just "+negContract+" weeks? What's the point in that?!",x,y,50,0,0,250,150,150)
    Outline("I'd barely have time to make an impact...",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(1) : negTim=10
  EndIf
  If negStage=2 And negVerdict=27
   If negTim>25 And negTim<325
    Speak(6,0)
    Outline(negRoyalsA+"% of the CD sales? If only that meant something!",x,y,50,0,0,250,150,150)
    Outline("I know you haven't got any money coming from there...",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(1) : negTim=10
  EndIf
  If negStage=2 And negVerdict=28
   If negTim>25 And negTim<325
    Speak(6,0)
    Outline(negRoyalsB+"% of the ticket sales? If only that meant something!",x,y,50,0,0,250,150,150)
    Outline("I know you haven't got any money coming from there...",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(1) : negTim=10
  EndIf
  If negStage=2 And negVerdict=29
   If negTim>25 And negTim<325
    Speak(6,0)
    Outline(negRoyalsC+"% of the endorsements? If only that meant something!",x,y,50,0,0,250,150,150)
    Outline("I know you haven't got any money coming from there...",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(1) : negTim=10
  EndIf
  If negStage=2 And negVerdict=30
   If negTim>25 And negTim<325
    Speak(6,0)
    Outline("I'm gonna need more CD royalties than that!",x,y,50,0,0,250,150,150)
    Outline("Everybody knows that's where the real money is...",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(1) : negTim=10
  EndIf
  If negStage=2 And negVerdict=31
   If negTim>25 And negTim<325
    Speak(6,0)
    Outline("I deserve at least SOME of the ticket royalties!",x,y,50,0,0,250,150,150)
    Outline("You can't expect me to sit on the sidelines like that...",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(1) : negTim=10
  EndIf
  If negStage=2 And negVerdict=32
   If negTim>25 And negTim<325
    Speak(6,0)
    Outline("I deserve at least SOME of the endorsements!",x,y,50,0,0,250,150,150)
    Outline("You can't expect me to miss out on that completely...",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(1) : negTim=10
  EndIf
  ;personal concerns
  If negStage=2 And negVerdict=40 And charEnemy(negChar)=gamStar(slot)
   If negTim>25 And negTim<325
    Speak(6,0)
    Outline("Haha! I've loved stringing you along, but i wouldn't",x,y,50,0,0,250,150,150)
    Outline("work with your sorry ass if my life depended on it!",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(1) : negTim=10
  EndIf
  If negStage=2 And negVerdict=40 And charEnemy(negChar)<>gamStar(slot)
   If negTim>25 And negTim<325
    Speak(6,0)
    Outline("I'm tempted, but i really can't see myself working",x,y,50,0,0,250,150,150)
    Outline("with an asshole like '"+charName$(charEnemy(negChar))+"'!",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(1) : negTim=10
  EndIf
  If negStage=2 And negVerdict=41
   If negTim>25 And negTim<325
    Speak(6,0)
    Outline("That's tempting, but i'm committed to '"+charBandName$(charBand(negChar))+"'.",x,y,50,0,0,250,150,150)
    Outline("I can't turn my back on the band just like that...",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(1) : negTim=10
  EndIf
  If negStage=2 And negVerdict=42
   If negTim>25 And negTim<325
    Speak(6,0)
    Outline("To be honest, i'd be committing career suicide by",x,y,50,0,0,250,150,150)
    Outline("working with you! I can't enter into this lightly...",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(1) : negTim=10
  EndIf
  If negStage=2 And negVerdict=43
   If negTim>25 And negTim<325
    Speak(6,0)
    Outline("I would normally snap up that deal, but your reputation",x,y,50,0,0,250,150,150)
    Outline("concerns me! I don't want to become part of that world...",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(1) : negTim=10
  EndIf
  If negStage=2 And negVerdict=44
   If negTim>25 And negTim<325
    Speak(6,0)
    Outline("That is a good deal, but i don't think i'd enjoy working",x,y,50,0,0,250,150,150)
    Outline("under your regime! We live very different lifestyles...",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(1) : negTim=10
  EndIf
  If negStage=2 And negVerdict=45
   If negTim>25 And negTim<325
    Speak(6,0)
    Outline("Everybody knows that "+labName$(label)+" are better than",x,y,50,0,0,250,150,150)
    Outline(labName$(gamLabel)+"! Why should i take a step down?",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(1) : negTim=10
  EndIf
  If negStage=2 And negVerdict=46
   If negTim>25 And negTim<325
    Speak(6,0)
    Outline("I can't see myself working for "+labName$(gamLabel)+".",x,y,50,0,0,250,150,150)
    Outline("I'm already working with a more respectable label...",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(1) : negTim=10
  EndIf
  If negStage=2 And negVerdict=47
   If negTim>25 And negTim<325
    Speak(6,0)
    Outline("I don't think i'd fit in over at "+labName$(gamLabel)+".",x,y,50,0,0,250,150,150)
    Outline("I'm already associated with a much cooler label...",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(1) : negTim=10
  EndIf
  If negStage=2 And negVerdict=48
   If negTim>25 And negTim<325
    Speak(6,2)
    Outline("That's a very tempting offer, but to be honest",x,y,50,0,0,250,150,150)
    Outline("i'm happy with my career as it is!",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(1) : negTim=10
  EndIf
  If negStage=2 And negVerdict=49
   If negTim>25 And negTim<325
    Speak(6,0)
    Outline("To be honest, i haven't enjoyed working with you!",x,y,50,0,0,250,150,150)
    Outline("I'm afraid it'd take a lot to convince me to stay...",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(1) : negTim=10
  EndIf
  If negStage=2 And negVerdict=50
   If negTim>25 And negTim<325
    Speak(6,0)
    Outline("I'm flattered by your interest, but i don't see myself",x,y,50,0,0,250,150,150)
    Outline("as an artist! I'm committed to my work as a game developer...",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(1) : negTim=10
  EndIf
 EndIf
 ;----------------- ENDINGS -----------------------
 ;If negStage=4 And negTim>10 Then camFoc=6
 If negStage>3 And negTim>5 Then camFoc=6
 If negStage=4 And negTim>25 And negTim<275
  Speak(6,2)
  If charged=0 Then PlaySound sCash : charged=1
  Outline("Good, i'm glad we could come to an arrangement!",x,y,50,50,50,250,250,250)
  Outline("I look forward to the next "+negContract+" weeks...",x,y+35,50,50,50,250,250,250)
 EndIf
 ;standard breakdown
 If negStage=5 And negTim>25 And negTim<275
  Speak(6,0)
  ;If label=6 Then Speak(7,0)
  Outline("OK, this meeting isn't going anywhere.",x,y,50,0,0,250,150,150)
  Outline("Let's just forget about it for the timebeing...",x,y+35,50,0,0,250,150,150)
 EndIf
 ;label renewal breakdown
 If negStage=5 And negTim>25 And negTim<275 And negTopic=1 And gamLabel=label
  Speak(6,0)
  Outline("Look, this isn't going anywhere - so i'm afraid we'll",x,y,50,0,0,250,150,150)
  Outline("have to part ways. Good luck finding work elsewhere...",x,y+35,50,0,0,250,150,150)
 EndIf
 ;member renewal breakdown
 If negStage=5 And negTim>25 And negTim<275 And negTopic=2 And charBand(negChar)=gamStar(slot)
  Speak(6,0)
  Outline("We're obviously not on the same page in this business.",x,y,50,0,0,250,150,150)
  Outline("Let's just go our separate ways for the timebeing...",x,y+35,50,0,0,250,150,150)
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
FreeEntity world
FreeEntity cam 
FreeEntity camPivot
FreeEntity light
For cyc=1 To no_plays
 If pChar(cyc)>0 Then FreeEntity p(cyc)
Next
;dismissed from label
If negTopic=1 And negStage=5 And gamLabel=label Then LeaveLabel()
;execute label transfer
If negTopic=1 And negStage=4 And negVerdict=0
 If label<>gamLabel 
  For count=1 To 5
   If gamChar(slot,count)>0 Then Trade(gamChar(slot,count),label,0)
  Next
  gamMission(slot)=0
 EndIf
 gamBank(slot)=gamBank(slot)+negPayOff
 charRoyalsA(gamStar(slot))=negRoyalsA
 charRoyalsB(gamStar(slot))=negRoyalsB
 charRoyalsC(gamStar(slot))=negRoyalsC
 charContract(gamStar(slot))=negContract
EndIf 
;dismiss member
If negTopic=2 And negStage=5 And charBand(negChar)=gamStar(slot) Then LeaveBand(negChar)
;execute member transfers
If negTopic=>2 And negStage=4 And negVerdict=0
 If label<>gamLabel Then Trade(negChar,gamLabel,1)
 If charBand(negChar)<>gamStar(slot)
  charBand(negChar)=gamStar(slot)
  For count=1 To 5
   If gamChar(slot,count)=0 Then gamChar(slot,count)=negChar : Exit
  Next
 EndIf
 gamBank(slot)=gamBank(slot)-negPayOff
 charRoyalsA(negChar)=negRoyalsA
 charRoyalsB(negChar)=negRoyalsB
 charRoyalsC(negChar)=negRoyalsC
 charContract(negChar)=negContract
 charHap(negChar)=charHap(negChar)+Rnd(1,10)
 If charHap(negChar)<50 Then charHap(negChar)=50
 If negTopic=3 Then BecomeFriends(gamStar(slot),negChar)
 For count=1 To 50 ;remove from charts
  If chartChar(slot,count)=negChar Then chartValue(slot,count)=0
 Next
EndIf 
;proceed
If negStage=4
 SaveWorld()
 SaveChars()
 SaveProgress()
EndIf
label=charLabel(gamStar(slot))
screen=8
End Function

;///////////// GET CONTRACT VERDICT //////////////
Function GetVerdict(char)
 negVerdict=0
 ;1.------------ LABEL VERDICTS ----------------
 If negTopic=1
  ;reference points
  negCharBribe=(negWorth*negWorth)*(negContract*charBandSize(gamStar(slot)))
  If label=2 Then negPoints=(negRoyalsA-5)+negRoyalsB+negRoyalsC
  If label=3 Then negPoints=negRoyalsA+(negRoyalsB-5)+negRoyalsC
  If label=4 Then negPoints=negRoyalsA+negRoyalsB+(negRoyalsC-5)
  ;verdicts
  If negVerdict=0 And labSize(label)+charBandSize(gamStar(slot))>labLimit 
   negVerdict=1 ;not enough room
  EndIf
  If negVerdict=0 And negPoints>negWorth Then negVerdict=10 ;too many points
  If negVerdict=0 And negRoyalsA>(negWorth/3)+10 Then negVerdict=11 ;too many CD points
  If negVerdict=0 And negPayOff>negCharBribe And label<>1
   negVerdict=12 ;too big a pay-off
  EndIf
  If negVerdict=0 And negPayOff>negCharBribe*2 And label=1
   negVerdict=12 ;too big a pay-off (even for Epic)
  EndIf
  If negVerdict=0 And negContract=<10 And negPoints>negWorth/2 And negPayOff>0
   negVerdict=13 ;contract is too short
  EndIf
 EndIf
 ;1.----------- MEMBER VERDICTS ----------------
 If negTopic=>2 
  ;calculate suggest points
  negPoints=negRoyalsA+negRoyalsB+negRoyalsC
  ;find bribing levels
  negLabelBribe=(negWorth*negWorth)*(charContract(char)*5)
  negLabelBribe=RoundOff(negLabelBribe,100)
  If label=gamLabel Or charContract(char)=0 Then negLabelBribe=0
  worther=GetValue(char)-20
  If worther<20 Then worther=20
  negCharBribe=((worther*(worther/2))*(worther/10))*negContract
  If label=5 Then negCharBribe=negCharBribe/2
  negCharBribe=RoundOff(negCharBribe,100)
  ;bribe met?
  bribed=0
  If negPayOff-negLabelBribe=>negCharBribe*2 Or negPoints=>negWorth+(negWorth/3) Then bribed=1
  ;friendship counts as bribe
  friend=0
  For count=1 To 5
   If gamChar(slot,count)>0 And gamChar(slot,count)=charFriend(char) Then friend=1
  Next
  If friend=1 Then bribed=1
  ;urgent blocks
  If charBand(negChar)<>gamStar(slot)
   If negVerdict=0 And char=labOwner(label) Then negVerdict=1 ;can't buy the boss!
   If negVerdict=0 And charBandSize(gamStar(slot))=>5 Then negVerdict=2 ;no room in band
   If negVerdict=0 And label<>gamLabel And labSize(gamLabel)=>labLimit Then negVerdict=3 ;no room at label
   If negVerdict=0 And label<>gamLabel And labSize(label)=<3 Then negVerdict=4 ;can't abandon label
   If negVerdict=0 And label<>5 And gamLabel=5 Then negVerdict=5 ;refuse to move to indy
   If label=6 And negChar<>labOwner(6) Then negVerdict=6 ;dead!!!
   If char=73 Then negVerdict=7 ;radio DJ
   If char=74 Then negVerdict=8 ;judge
   If char=75 Then negVerdict=9 ;Hollywood agent
   If negVerdict=0 And char=106 Then negVerdict=10 ;doctor
  EndIf
  ;contract disputes
  If negVerdict=0 And label<>gamLabel And charContract(char)>0 And negPayOff<negLabelBribe 
   negVerdict=20 ;label pay-off required
  EndIf
  If negVerdict=0 And negPoints=0 And bribed=0
   negVerdict=21 ;deeply insufficient points!
  EndIf
  If negVerdict=0 And negPoints<negWorth And bribed=0
   negVerdict=22 ;insufficient points
  EndIf
  If negVerdict=0 And negPoints<negWorth/2 And negPayOff=>negCharBribe*2 
   negVerdict=23 ;insufficient points (despite pay-off)
  EndIf
  If negVerdict=0 And negPayOff<negCharBribe
   negVerdict=24 ;insufficient signing on fee
  EndIf
  If negVerdict=0 And label<>gamLabel And charContract(char)>0 And negPayOff-negLabelBribe<negCharBribe
   negVerdict=25 ;insufficient signing on fee (despite buy-out)
  EndIf
  If negVerdict=0 And negContract=<4 And bribed=0
   negVerdict=26 ;contract is too short
  EndIf
  If negVerdict=0 And negRoyalsA>0 And charRoyalsA(gamStar(slot))=<1 And bribed=0
   negVerdict=27 ;CD royalties are worthless!
  EndIf
  If negVerdict=0 And negRoyalsB>0 And charRoyalsB(gamStar(slot))=<1 And bribed=0
   negVerdict=28 ;Ticket royalties are worthless!
  EndIf
  If negVerdict=0 And negRoyalsC>0 And charRoyalsC(gamStar(slot))=<1 And bribed=0
   negVerdict=29 ;Endorsement royalties are worthless!
  EndIf
  If negVerdict=0 And charLabel(gamStar(slot))=5 And negRoyalsA=<negWorth/3 And negRoyalsB=<negWorth/3 And negRoyalsC>negWorth/3 And bribed=0
   negVerdict=29 ;Endorsement royalties hold less weight in underground
  EndIf
  If negVerdict=0 And negRoyalsA<5 And charRoyalsA(gamStar(slot))>1 And bribed=0
   negVerdict=30 ;no CD royalties!
  EndIf
  If negVerdict=0 And negRoyalsB=0 And charRoyalsB(gamStar(slot))>1 And bribed=0
   negVerdict=31 ;no Ticket royalties!
  EndIf
  If negVerdict=0 And negRoyalsC=0 And charRoyalsC(gamStar(slot))>1 And bribed=0
   negVerdict=32 ;no Endorsement royalties!
  EndIf
  ;personal concerns
  If negTopic=2
   enemy=0
   For count=1 To 5
    If gamChar(slot,count)>0 And gamChar(slot,count)=charEnemy(char) Then enemy=1
   Next
   If negVerdict=0 And enemy=1 And bribed=0 Then negVerdict=40 ;enemy on board
   If negVerdict=0 And charBand(char)>0 And charBand(char)<>gamStar(slot) And charBandSize(charBand(char))>1 And charHap(char)=>50 And bribed=0 
    negVerdict=41 ;in a band already
   EndIf
   If negVerdict=0 And charBand(char)<>gamStar(slot) And gamPop<charPop(char)-10 And charPop(char)>60 And charHap(char)=>50 And bribed=0
    negVerdict=42 ;band is not popular enough (to attract)
   EndIf
   If negVerdict=0 And charBand(char)=gamStar(slot) And charPop(gamStar(slot))<charPop(char)-10 And charPop(char)>60 And charHap(char)=>50 And bribed=0
    negVerdict=42 ;you're not popular enough (to renew)
   EndIf
   If negVerdict=0 And gamRep<charRep(char)-15 And charRep(char)>50 And charHap(char)=>50 And bribed=0
    negVerdict=43 ;band is not reputable enough
   EndIf
   If negVerdict=0 And gamRep>charRep(char)+15 And gamRep>50 And charHap(char)=>50 And bribed=0
    negVerdict=44 ;band is too reputable!
   EndIf
   If negVerdict=0 And label<>gamLabel And charContract(char)>0 And labPop(gamLabel)<labPop(label) And labPop(label)>50 And charHap(char)=>50 And bribed=0
    negVerdict=45 ;label is not popular enough
   EndIf
   If negVerdict=0 And label<>gamLabel And charContract(char)>0 And labRep(gamLabel)<labRep(label)-15 And labRep(gamLabel)<charRep(char) And charHap(char)=>50 And bribed=0
    negVerdict=46 ;label is not reputable enough
   EndIf
   If negVerdict=0 And label<>gamLabel And charContract(char)>0 And labRep(gamLabel)>labRep(label)+15 And labRep(gamLabel)>charRep(char) And charHap(char)=>50 And bribed=0
    negVerdict=47 ;label is too reputable!
   EndIf
   If negVerdict=0 And charBand(char)<>gamStar(slot) And charHap(char)=>90 And bribed=0
    negVerdict=48 ;happy already
   EndIf
   If negVerdict=0 And charBand(char)=gamStar(slot) And charHap(char)=<50 And bribed=0
    negVerdict=49 ;not keen to renew
   EndIf
   If negVerdict=0 And char=9 And bribed=0 Then negVerdict=50 ;committed game developer
  EndIf
 EndIf
End Function

;LOSE CHANCES
Function PushLuck(degree)
 negChances=negChances-degree
 If negChances>0 Then negStage=1 Else negStage=5
End Function

;CALCULATE CHARACTER VALUE (out of 640)
Function GetValue(char)
 ;drawing power
 valPop=charPop(char)-20
 If valPop<0 Then valPop=0
 valPop=valPop*4
 ;production skills
 valPro=charPro(char)-20
 If valPro<0 Then valPro=0
 valWri=charWri(char)-20
 If valWri<0 Then valWri=0
 ;performance skills
 valPer=charPer(char)-20
 If valPer<0 Then valPer=0
 valTal=charTal(char)-20
 If valTal<0 Then valTal=0
 ;summarize
 value=valPop+valPro+valWri+valPer+valTal
 value=value/6
 If value>99 Then value=99
 If value<1 Then value=1
 Return value
End Function

;CALCULATE BAND VALUE (out of 640)
Function GetBandValue()
 ;drawing power
 valPop=gamPop-20
 If valPop<0 Then valPop=0
 valPop=valPop*4
 ;production skills
 valPro=gamPro-20
 If valPro<0 Then valPro=0
 valWri=gamWri-20
 If valWri<0 Then valWri=0
 ;performance skills
 valPer=gamPer-20
 If valPer<0 Then valPer=0
 valTal=gamTal-20
 If valTal<0 Then valTal=0
 ;summarize
 value=valPop+valPro+valWri+valPer+valTal
 value=value/6
 If value>99 Then value=99
 If value<1 Then value=1
 Return value
End Function

;TRADE CHARACTER
Function Trade(char,target,disband)
 source=charLabel(char)
 ;disband existing group
 If disband=1
  If charBand(char)=char Then ReconstructBand(char)
  charBand(char)=0
 EndIf
 ;find spot in current roster
 spot=0
 For count=1 To labSize(source)
  If labRoster(source,count)=char Then spot=count : Exit
 Next
 ;delete from source roster
 For count=spot To labSize(source)-1
  labRoster(source,count)=labRoster(source,count+1)
 Next
 labSize(source)=labSize(source)-1
 ;add to target roster
 labSize(target)=labSize(target)+1
 labRoster(target,labSize(target))=char
 charLabel(char)=target
 ;vacate ownership
 If game=0 And labOwner(source)=char Then labOwner(source)=labRoster(source,Rnd(1,labSize(source)))
 SaveWorld()
 SaveChars()
End Function

;DISMISS MEMBER OF BAND
Function LeaveBand(char)
 For count=1 To 5
  If gamChar(slot,count)=char Then gamChar(slot,count)=0
 Next
 charBandSize(gamStar(slot))=charBandSize(gamStar(slot))-1
 charBand(char)=0 : charVariable(char)=1
End Function

;DISMISSED FROM LABEL
Function LeaveLabel()
 charVariable(labOwner(label))=5
 For count=1 To 5
  char=gamChar(slot,count)
  If char>0 Then charHap(char)=charHap(char)-Rnd(1,10) : Trade(char,5,0)
 Next
 charRoyalsA(gamStar(slot))=20
 charRoyalsB(gamStar(slot))=50
 charRoyalsC(gamStar(slot))=100
 charContract(gamStar(slot))=0
 ResetSchedule(GetDate())
 gamMission(slot)=0
End Function