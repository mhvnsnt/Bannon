;//////////////////////////////////////////////////////////////////////////////
;------------------------------ REACH: NEGOTIATIONS ---------------------------
;//////////////////////////////////////////////////////////////////////////////

;------------------------------------------------------------------------------
;////////////////////// 52. CONTRACT NEGOTIATIONS /////////////////////////////
;------------------------------------------------------------------------------
Function Negotiations()
;get setting
Loader("Please Wait","Meeting "+charName$(negChar))
ChannelVolume chTheme,0.5
negSetting=1 : camFoc=negTopic
If negChar=charManager(gamChar) Then camFoc=2
PrepareMeeting()
;determine worth
chunk=GetValue(gamChar)-40
negWorth=Int(PercentOf#(50,GetPercent#(chunk,50)))
If charRank(gamChar)=1 Then negWorth=negWorth+(negWorth/10)
If InjuryStatus(gamChar)=>1 And InjuryStatus(gamChar)=<4 Then negWorth=negWorth-(negWorth/6)
If InjuryStatus(gamChar)>4 Then negWorth=negWorth-(negWorth/3)
negWorth=Int(PercentOf#(negWorth,charBusiness(negChar)))
If negChar=charManager(gamChar)
 If charHappiness(negChar)=>75 Then factor#=charHappiness(negChar)+25
 If charHappiness(negChar)<75 Then factor#=100-((75-charHappiness(negChar))*2)
 negWorth=Int(PercentOf#(negWorth,factor#))
EndIf
curve=50+(charMatches(gamChar)*5) 
If curve>100 Then curve=100
negWorth=Int(PercentOf#(negWorth,curve))
If negWorth<1 Then negWorth=1
If negWorth>40 Then negWorth=40
;initial boxer contract
If negTopic=1
 negInterest=0 : negVerdict=0
 If GetValue(gamChar)>AverageStats(negChar)-(AverageStats(negChar)/3) Then negInterest=negInterest+1
 If GetValue(gamChar)>AverageStats(negChar)-(AverageStats(negChar)/6) Then negInterest=negInterest+1
 If GetValue(gamChar)>AverageStats(negChar) Then negInterest=negInterest+1
 If charRank(gamChar)=1 Then negInterest=negInterest+1
 If CountClients(negChar)=0 Then negInterest=negInterest+1
 ;If CountClients(negChar)>4 Then negInterest=negInterest-1
 If InjuryStatus(gamChar)>0 Then negInterest=negInterest-1 : negVerdict=9
 If InjuryStatus(gamChar)>4 Then negInterest=negInterest-1 : negVerdict=9
 If GetWinRate(gamChar)<50 Then negInterest=negInterest-1 : negVerdict=8 ;pathetic record
 If negInterest<0 Then negInterest=0
 If negInterest>3 Then negInterest=3
 negChances=Rnd(1,charAttitude(negChar)/18) 
 negChances=negChances*negInterest
 If negChances=0 And negVerdict=0 Then negVerdict=1 ;not interested
 If charMatches(gamChar)=0 Then negChances=0 : negVerdict=7 ;too green
 If charRelationship(negChar,gamChar)=-1 Then negChances=0 : negVerdict=2 ;no chance with enemy
 If charRelationship(negChar,gamChar)=1 Then negChances=0 : negVerdict=3 ;already used
 If charManager(gamChar)>0 Then negChances=0 : negVerdict=4 ;already got a manager
 If negChar=fedBooker(4) Then negChances=0 : negVerdict=5 ;busy running empire
 If gamNegotiated(negChar)>0 Then negChances=0 : negVerdict=6 ;already tried
 negContract=24 : negInitialContract=negContract
 negSalary=10 : negInitialSalary=negSalary
 For count=1 To 3
  negClause(count)=0
  negInitialClause(count)=0
 Next
EndIf
;initial manager contract
If negTopic=2
 negChances=Rnd(1,charAttitude(negChar)/9)
 If negChar=charManager(gamChar)
  If charHappiness(negChar)=<50 Or charRelationship(negChar,gamChar)<0 Or negWorth<charWorth(gamChar)/2 Or GetWinRate(gamChar)<50
   negChances=0
  EndIf
 EndIf
 negContract=Rnd(12,36)
 negInitialContract=negContract
 negSalary=ContractFilter(negWorth,negContract)
 negSalary=Int(PercentOf#(negSalary,charAttitude(negChar)))
 If negSalary<1 Then negSalary=1
 If negSalary>40 Then negSalary=40
 For count=1 To 3
  negClause(count)=Rnd(0,ClauseEntitled(gamChar,negChar,count))
  randy=Rnd(0,2)
  If randy=0 And negClause(count)<2 And negSalary>4
   negSalary=negSalary-(negSalary/4)
   negClause(count)=negClause(count)+1
  EndIf
  negInitialClause(count)=negClause(count)
 Next
 negInitialSalary=negSalary
EndIf
;reset progress
negTim=0 : negStage=0
;frame rating
timer=CreateTimer(60)
;MAIN LOOP
foc=1 : oldfoc=foc : charged=0
go=0 : gotim=-20 : keytim=20
While go=0

 Cls
 frames=WaitTimer(timer)
 For framer=1 To frames
	
	;timers
	keytim=keytim-1
	If keytim<1 Then keytim=0  
	
	;PORTAL
    gotim=gotim+1
    If gotim>50 Then negTim=negTim+1 
    ;speed-ups
    If gotim>0 And negStage<>1 And negStage<>3 And keytim=0
	 If KeyDown(1) Or KeyDown(28) Or ButtonPressed() Or MouseDown(1) Then negTim=negTim+100 : keytim=10 ;: PlaySound sMenuBrowse
	EndIf
	
	;CONFIGURATION
	If gotim>20 And keytim=0 And (negStage=1 Or negStage=3)
	 ;highlight option
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=12
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=12
	 If foc>6 Then foc=0
	 If foc<0 Then foc=6 
	 ;adjust contract
	 If negStage=1 And foc=>1 And foc=<6
	  ;browse left
	  If KeyDown(203) Or JoyXDir()=-1 Or MouseDown(2)
	   PlaySound sMenuBrowse : keytim=6
	   If foc=1 Then negContract=negContract-1
	   If foc=2 Then negSalary=negSalary-1  
	   For count=1 To 3
	    If foc=2+count Then negClause(count)=negClause(count)-1 : keytim=10
	   Next
	  EndIf
	  ;browse right
	  If KeyDown(205) Or JoyXDir()=1 Or MouseDown(1)
	   PlaySound sMenuBrowse : keytim=6
	   If foc=1 Then negContract=negContract+1
	   If foc=2 Then negSalary=negSalary+1
	   For count=1 To 3
	    If foc=2+count Then negClause(count)=negClause(count)+1 : keytim=10
	   Next
	  EndIf
	 EndIf
	 ;submit proposal
	 If foc=6 Or KeyDown(28)
	  If KeyDown(28) Or ButtonPressed() Or MouseDown(1) 
	   PlaySound sMenuGo : keytim=20
	   If negStage=1 
	    negStage=2 : negTim=0 : foc=6
	    negVerdict=GetContractVerdict()
	    If negTopic=2 And charManager(gamChar)>0 And negChar<>charManager(gamChar) Then negVerdict=-1
	   EndIf
	   If negStage=3 Or (negTopic=2 And DealChanged()=0) Then negStage=4 : negTim=0
	  EndIf
	 EndIf
	 ;cancel
	 If foc=0 Or KeyDown(1)
	  If KeyDown(1) Or KeyDown(28) Or ButtonPressed() Or MouseDown(1)
	   PlaySound sMenuBack : keytim=20
	   negStage=5 : negTim=0
	  EndIf
	 EndIf
	EndIf
	;check limits
	If negContract<1 Then negContract=1
	If negContract>48 Then negContract=48
	If negSalary<0 Then negSalary=0
	If negSalary>100 Then negSalary=100  
	For count=1 To 3
	 If negClause(count)<0 Then negClause(count)=0
	 If negClause(count)>2 Then negClause(count)=2 
	Next  
	
	;PLAYER CYCLE
	For cyc=1 To no_plays
	 If pChar(cyc)>0
	  ;facial expressions
	  FacialExpressions(cyc)
	  ;shadows
	  For limb=1 To 50
       If pShadow(cyc,limb)>0
        RotateEntity pShadow(cyc,limb),90,EntityYaw(pLimb(cyc,limb),1),0
        PositionEntity pShadow(cyc,limb),EntityX(pLimb(cyc,limb),1),pY#(cyc)+0.4,EntityZ(pLimb(cyc,limb),1)
       EndIf
      Next
     EndIf   
	Next
	
	;CAMERA
	Camera()
	
 UpdateWorld
 Next  
 ;animation override
 If pChar(3)>0 And pSpeaking(3)>0
  PointHead(1,FindChild(p(3),"Head"))
  PointHead(2,FindChild(p(3),"Head"))
  PointHead(3,FindChild(p(1),"Head"))
 EndIf
 
 RenderWorld 1

 ;DISPLAY
 DrawImage gLogo(2),rX#(400),rY#(65)
 ;reset speech
 For cyc=1 To no_plays
  pSpeaking(cyc)=0
 Next
 ;initiate font
 SetFont font(5)
 If GraphicsWidth()=>1024 Then SetFont font(6)
 ;------------- INTRODUCTIONS -----------------
 ;boxer initiates discussion
 If negStage=0 And negTopic=1
  If negTim>50 And negTim<650
   Speak(1,0,3)
   Outline("Thanks for meeting with me, "+charName$(negChar)+". I'd",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("like to talk to you about becoming my manager?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>675 Then camFoc=2
  If negTim>700 And negTim<1300 And negChances>0 And negInterest=1
   Speak(2,0,2)
   Outline("I must admit you're not my ideal client, but I'd",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("consider taking you on if the conditions were right?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>700 And negTim<1300 And negChances>0 And negInterest=2
   Speak(2,0,3)
   Outline("OK, I think we could do some good work together.",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("What kind of deal were you hoping to arrange?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>700 And negTim<1300 And negChances>0 And negInterest=3
   Speak(2,0,3)
   Outline("Sure, I'd love to manage a talent like you! Just",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("tell me what you want and I'll see what I can do...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>700 And negTim<1300 And negChances=0 And negVerdict=1
   Speak(2,0,1)
   Outline("Sorry, but I'm not interested in signing you.",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("Perhaps you should try one of the other managers...",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>700 And negTim<1300 And negChances=0 And negVerdict=2
   Speak(2,0,1)
   Outline("Ha, I wouldn't work with an asshole like you if you",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("were the last boxer alive! Get out of my office...",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>700 And negTim<1300 And negChances=0 And negVerdict=3
   Speak(2,0,1)
   Outline("We've already been down this road, "+charName$(gamChar)+"!",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("If it didn't work before, it won't work for us now...",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>700 And negTim<1300 And negChances=0 And negVerdict=4 And charManager(gamChar)=negChar
   Speak(2,0,1)
   Outline("What are you talking about?! I already am your manager!",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("I think you've taken a few too many shots to the head...",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>700 And negTim<1300 And negChances=0 And negVerdict=4 And charManager(gamChar)<>negChar
   Speak(3,0,1) : v=charManager(gamChar)
   If charged=0 Then charHappiness(v)=charHappiness(v)+PursueValue(charHappiness(v),30,0) : charged=1
   Outline("Hey, you're signed to me for the next "+charContract(gamChar)+" weeks!",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("What are you talking to "+charName$(negChar)+" for?!",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>700 And negTim<1300 And negChances=0 And negVerdict=5
   Speak(2,0,1)
   Outline("In case you haven't noticed, I'm too busy running the",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("Boxing Entertainment Commission to work as a manager!",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>700 And negTim<1300 And negChances=0 And negVerdict=6
   Speak(2,0,1)
   Outline("We've already talked about this enough for one day!",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("Come back when you've given it some more thought...",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>700 And negTim<1300 And negChances=0 And negVerdict=7
   Speak(2,0,1)
   Outline("Who the hell are you?! I'm not wasting my time",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("on some amateur that's still learning the ropes...",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>700 And negTim<1300 And negChances=0 And negVerdict=8
   Speak(2,0,1)
   Outline("Get out of my office with that miserable record! You",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("can't promote a fighter that loses more often than not...",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>700 And negTim<1300 And negChances=0 And negVerdict=9
   Speak(2,0,1)
   Outline("Sorry, but an injured fighter is no good to me!",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("I can't invest my time and money in damaged goods...",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>1300 And negChances>0 Then camFoc=1
  If negTim>1350
   If negChances>0 Then negStage=1 : negTim=0 : keytim=30
   If negChances=0
    If negVerdict=4 And charManager(gamChar)<>negChar
     negStage=5 : negTim=0 : keytim=30
    Else
     go=1
    EndIf
   EndIf
  EndIf
 EndIf
 ;manager initiates discussion
 If negStage=0 And negTopic=2 And negChar<>charManager(gamChar)
  If negTim>50 And negTim<650
   Speak(2,0,3)
   Outline("Nice to meet you, "+charName$(gamChar)+". I invited you",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("here today to discuss boxing under my management?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>700 And negTim<1300
   Speak(2,0,3)
   Outline("I'm sure you'd flourish with my guidance, so take",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("a look at this offer and tell me what you think...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>1300 Then camFoc=1
  If negTim>1350 Then negStage=1 : negTim=0 : keytim=30
 EndIf
 ;renew with existing manager
 If negStage=0 And negTopic=2 And negChar=charManager(gamChar) And negChances>0
  If negTim>50 And negTim<650
   Speak(2,0,3)
   Outline("Hi, "+charName$(gamChar)+". Your contract with me has",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("expired, so we need to discuss your future...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>700 And negTim<1300 And negWorth<charWorth(gamChar) ;And charHappiness(negChar)<75
   Speak(2,0,2)
   Outline("To be honest, things haven't been working out too",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("well and I'd like to reflect that with these changes...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>700 And negTim<1300 And negWorth=>charWorth(gamChar) ;And charHappiness(negChar)=>75
   Speak(2,0,3)
   Outline("I've been pleased with your progress so far,",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("so I'd like to keep you on with this deal...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>1300 Then camFoc=1
  If negTim>1350 Then negStage=1 : negTim=0 : keytim=30
 EndIf
 ;manager doesn't want renewal
 If negStage=0 And negTopic=2 And negChar=charManager(gamChar) And negChances=0
  If negTim>50 And negTim<650
   Speak(2,0,2)
   Outline("Listen, "+charName$(gamChar)+", your contract with me has",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("expired - so we need to discuss your future...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>700 And negTim<1300
   Speak(2,0,1)
   Outline("Unfortunately, it no longer lies with me. I've done",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("all I can for you, so it's time that we parted ways...",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>1350 And negTim<1950
   Speak(2,0,3)
   Outline("Good luck finding representation elsewhere, and",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("perhaps our paths will cross again some time...",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>2000 Then go=1
 EndIf
 ;--------------- CONTRACT SETUP --------------------
 If negStage=1 Or negStage=3
  ;facial expression
  mood=2
  If foc=0 Then mood=1
  If foc=6 Then mood=3
  Speak(1,0,mood)
  ;options
  DrawOption(0,rX#(110),rY#(540),"<<< WITHDRAW <<<","")
  DrawOption(1,rX#(400),rY#(505),"Contract",negContract+" weeks")
  DrawOption(2,rX#(400),rY#(535),"Payment",negSalary+"% of gate") 
  namer$=">>> PROPOSE >>>"
  If negTopic=2 And DealChanged()=0 Then namer$=">>> ACCEPT >>>"
  If negStage=3 Then namer$=">>> CONFIRM >>>"
  DrawOption(6,rX#(690),rY#(540),namer$,"")
  ;smallprint hotspots
  y=557
  If MouseX()=>rX#(400)-90 And MouseX()=<rX#(400)+110
   For count=1 To 3
    If MouseY()=>rY#(y+((count-1)*14))-3 And MouseY()=<rY#(y+((count-1)*14))+7 Then foc=count+2
   Next
  EndIf
  ;smallprint options
  SetFont font(0)
  r=180 : g=180 : b=90
  If foc=3 Then DrawImage gSmallPrint,rX#(400)-84,rY#(557)+5 : r=255 : g=255 : b=130
  OutlineStraight("Creative Control:",rX#(400)-74,rY#(557),0,0,0,r,g,b)
  r=180 : g=180 : b=90
  If foc=4 Then DrawImage gSmallPrint,rX#(400)-95,rY#(571)+5 : r=255 : g=255 : b=130
  OutlineStraight("Performance Clause:",rX#(400)-85,rY#(571),0,0,0,r,g,b)
  r=180 : g=180 : b=90
  If foc=5 Then DrawImage gSmallPrint,rX#(400)-70,rY#(585)+5 : r=255 : g=255 : b=130
  OutlineStraight("Health Policy:",rX#(400)-59,rY#(585),0,0,0,r,g,b)
  For count=1 To 3
   GetStatColour(negClause(count),1)
   r=ColorRed() : g=ColorGreen() : b=ColorBlue()
   If foc<>2+count Then r=r-(r/4) : g=g-(g/4) : b=b-(b/4)
   OutlineStraight(textClause$(count,negClause(count)),rX#(400)+4,rY#(y+((count-1)*14)),0,0,0,r,g,b)
  Next
  ;stat reminder
  DrawProfile(negChar,-1,-1,0)
 EndIf
 ;------------------ VERDICTS -----------------------------
 If negStage=2 And negTim>10 And negVerdict=>0 Then camFoc=2
 ;manager interjections
 If negStage=2 And negVerdict=-1
  If negTim>50 And negTim<650
   Speak(3,0,1) : g=GetGender(negChar)
   Outline("Don't listen to "+Him$(g)+", "+charName$(negChar)+"! You're still",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("under contract to me for the next "+charContract(gamChar)+" weeks...",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>700 Then negStage=5 : negTim=10 : keytim=30
 EndIf
 ;acceptances
 If negStage=2 And negVerdict=0
  If negTim>50 And negTim<650
   Speak(2,0,3)
   Outline("OK, I'm happy to draw up that contract for you!",rX#(400),rY#(520),0,50,0,150,250,150)
   Outline("Just confirm the details and it's a done deal...",rX#(400),rY#(560),0,50,0,150,250,150)
  EndIf
  If negTim>700 Then negStage=3 : negTim=0 : keytim=30
 EndIf
 ;objections
 If negStage=2 And negVerdict=1
  If negTim>50 And negTim<650
   Speak(2,0,1) 
   Outline("There isn't that much of the gate up for grabs!",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("We've only got 50% to share between both of us...",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>700 Then PushLuck(1) : negTim=10 : keytim=30
 EndIf
 If negStage=2 And negVerdict=2
  If negTim>50 And negTim<650
   Speak(2,0,1) 
   namer$=negContract+" weeks"
   If negContract=1 Then namer$=negContract+" week"
   Outline("What's the point in signing up for "+namer$+"?!",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("We won't have time to get anything done...",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>700 Then PushLuck(1) : negTim=10 : keytim=30
 EndIf
 If negStage=2 And negVerdict=10
  If negTim>50 And negTim<650
   Speak(2,0,1) 
   Outline("No, I can't invest "+negSalary+"% in you if you're",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("only willing to commit to "+negContract+" weeks...",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>700 Then PushLuck(1) : negTim=10 : keytim=30
 EndIf
 If negStage=2 And negVerdict=11
  If negTim>50 And negTim<650
   Speak(2,0,1) 
   Outline("No, even a "+negContract+"-week contract doesn't",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("warrant an investment of "+negSalary+"% of the gate...",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>700 Then PushLuck(1) : negTim=10 : keytim=30
 EndIf
 If negStage=2 And negVerdict=12
  If negTim>50 And negTim<650 And negSalary>5
   Speak(2,0,1) 
   Outline("Sorry, but you're simply not worth "+negSalary+"%!",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("That figure is going to have to come down...",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>50 And negTim<650 And negSalary=<5
   Speak(2,0,1) 
   Outline("I'd be doing you a favour by taking you on,",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("so you should forget about your earnings!",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>700 Then PushLuck(1) : negTim=10 : keytim=30
 EndIf
 If negStage=2 And negVerdict=13
  If negTim>50 And negTim<650
   Speak(2,0,1) 
   Outline("You want "+negSalary+"% of the gate AND a cushy contract?!",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("I gave you those sweeteners to cut down the price...",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>700 Then PushLuck(1) : negTim=10 : keytim=30
 EndIf
 If negStage=2 And negVerdict=20
  If negTim>50 And negTim<650
   Speak(2,0,3) 
   Outline("Sorry, but I can't allow you to interfere with the",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("creative process. Just concentrate on boxing for now...",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>700 Then PushLuck(1) : negTim=10 : keytim=30
 EndIf
 If negStage=2 And negVerdict=21
  If negTim>50 And negTim<650
   Speak(2,0,1) 
   Outline("If you could guide your own career you wouldn't be",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("talking to me! You've still got a lot to learn...",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>700 Then PushLuck(1) : negTim=10 : keytim=30
 EndIf
 If negStage=2 And negVerdict=22
  If negTim>50 And negTim<650
   Speak(2,0,3) 
   Outline("Sorry, but your record doesn't exactly fill me with",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("confidence! You need an incentive to win matches...",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>700 Then PushLuck(1) : negTim=10 : keytim=30
 EndIf
 If negStage=2 And negVerdict=23
  If negTim>50 And negTim<650
   Speak(2,0,3) 
   Outline("Sorry, but I don't know enough about the financial",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("side of things to negotiate fancy payment rules!",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>700 Then PushLuck(1) : negTim=10 : keytim=30
 EndIf
 If negStage=2 And negVerdict=24
  If negTim>50 And negTim<650
   Speak(2,0,1) 
   Outline("Sorry, but you're not a big enough star to warrant",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("unconditional pay! We still need you to perform...",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>700 Then PushLuck(1) : negTim=10 : keytim=30
 EndIf
 If negStage=2 And negVerdict=25
  If negTim>50 And negTim<650
   Speak(2,0,3) 
   Outline("Sorry, but I don't know enough about the financial",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("side of things to make them pay you no matter what!",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>700 Then PushLuck(1) : negTim=10 : keytim=30
 EndIf
 If negStage=2 And negVerdict=26
  If negTim>50 And negTim<650
   Speak(2,0,3) 
   Outline("No, you're not an ideal candidate for health insurance!",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("I think you need an incentive to take care of yourself...",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>700 Then PushLuck(1) : negTim=10 : keytim=30
 EndIf
 If negStage=2 And negVerdict=27
  If negTim>50 And negTim<650
   Speak(2,0,3) 
   Outline("Sorry, but I'm not too good with the medical side of",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("things so I'll need you to take care of yourself!",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>700 Then PushLuck(1) : negTim=10 : keytim=30
 EndIf
 If negStage=2 And negVerdict=28
  If negTim>50 And negTim<650
   Speak(2,0,1) 
   Outline("No, I can't let you profit from being injured!",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("You still need an incentive to look after yourself...",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>700 Then PushLuck(1) : negTim=10 : keytim=30
 EndIf
 If negStage=2 And negVerdict=29
  If negTim>50 And negTim<650
   Speak(2,0,3) 
   Outline("Sorry, but I don't know enough about the medical",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("side of things to arrange full health insurance...",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>700 Then PushLuck(1) : negTim=10 : keytim=30
 EndIf
 ;----------------- ENDINGS -----------------------
 If negStage=>4 And negTim>10 Then camFoc=2
 ;successful deal
 If negStage=4
  If negTim>50 And negTim<650
   Speak(2,0,3)
   If charged=0 Then PlaySound sCash : charged=1
   Outline("Great, I'm glad we could come to an agreement!",rX#(400),rY#(520),50,50,50,250,250,250)
   If negChar<>charManager(gamChar) Then Outline("This could be the start of something special...",rX#(400),rY#(560),50,50,50,250,250,250)
   If negChar=charManager(gamChar) And charHappiness(negChar)=>75 Then Outline("Let's make the next "+negContract+" weeks our best yet...",rX#(400),rY#(560),50,50,50,250,250,250)
   If negChar=charManager(gamChar) And charHappiness(negChar)<75 Then Outline("Things should work out a lot better this way...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>700 Then go=1
 EndIf
 ;deal breakdown
 If negStage=5 And negChar<>charManager(gamChar)
  If negTim>50 And negTim<650
   Speak(2,0,1)
   Outline("Alright, this meeting isn't going anywhere.",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("Let's just forget about it for the time being...",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>700 Then go=1
 EndIf
 ;renewal breakdown
 If negStage=5 And negChar=charManager(gamChar)
  If negTim>50 And negTim<650
   Speak(2,0,2)
   Outline("Well, we're obviously not on the same page anymore",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("so good luck finding representation elsewhere...",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>700 Then go=1
 EndIf
 ;diagnostics
 ;SetFont font(2)
 ;OutlineStraight("Verdict: "+GetVerdict(),rX#(50),rY#(300),0,0,0,255,100,255)
 ;OutlineStraight("Bribes: "+negBribes,rX#(50),rY#(320),0,0,0,255,100,255)
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect 
 DrawImage gCursor,MouseX(),MouseY()
 ;mask shaky start
 If gotim=<0 Then Loader("Please Wait","Meeting "+charName$(negChar))

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;restore sound
ChannelVolume chTheme,1.0	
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
 If pChar(cyc)>0
  FreeEntity p(cyc)
  For limb=1 To 50
   If pShadow(cyc,limb)>0
    FreeEntity pShadow(cyc,limb)
   EndIf
  Next
 EndIf
Next
;lose existing deal
If negChar=charManager(gamChar) And negStage<>4
 charManager(gamChar)=0
 charContract(gamChar)=0
 charSalary(gamChar)=5
 charClause(gamChar,1)=2
 charClause(gamChar,2)=0
 charClause(gamChar,3)=0
EndIf
;sign new deal
If negStage=4
 charManager(gamChar)=negChar
 ChangeRelationship(gamChar,negChar,1)
 If charHappiness(negChar)<75 Then charHappiness(negChar)=75
 charWorth(gamChar)=negWorth
 charContract(gamChar)=negContract
 charSalary(gamChar)=negSalary
 For count=1 To 3
  charClause(gamChar,count)=negClause(count)
 Next
EndIf
;proceed
gamNegotiated(negChar)=1
screen=20
End Function

;------------------------------------------------------------------------------
;///////////////////////// 56. MATCH ARRANGEMENT //////////////////////////////
;------------------------------------------------------------------------------
Function ArrangeMatch()
;get setting
Loader("Please Wait","Meeting "+charName$(negChar))
ChannelVolume chTheme,0.5
negSetting=1
If negTopic=1 Then camFoc=1 Else camFoc=2
PrepareMeeting()
;simulate CPU preferences
For count=1 To 48
 randy=Rnd(0,4)
 If randy=0 Then negDatePrefer(count)=0 Else negDatePrefer(count)=1
Next
For count=1 To 6
 randy=Rnd(0,1)
 If randy=0 Then negMatchPrefer(count)=0 Else negMatchPrefer(count)=1
Next
negMatchPrefer(Rnd(1,6))=1
negRoundPrefer(1)=Rnd(3,8)
negRoundPrefer(2)=negRoundPrefer(1)*2
For count=1 To no_arenas
 randy=Rnd(0,2)
 If randy=0 Or count=<10 Then negVenuePrefer(count)=0 Else negVenuePrefer(count)=1
Next
negVenuePrefer(Rnd(11,no_arenas))=1
;initial player arrangement
If negTopic=1
 negDate=0
 For count=gamDate To 48
  If negDate=0 And gamSchedule(count)=0 And InjuryDate(count)=0 Then negDate=count
 Next
 negMatch=5 : negRounds=12
 negVenue=Rnd(11,no_arenas)
 negInterest=0 : negVerdict=0
 If GetValue(gamChar)>GetValue(negChar)-(GetValue(negChar)/4) Then negInterest=negInterest+1
 If GetValue(gamChar)>GetValue(negChar)-(GetValue(negChar)/8) Then negInterest=negInterest+1
 If GetValue(gamChar)>GetValue(negChar) Then negInterest=negInterest+1
 If charManager(gamChar)=0 Then negInterest=negInterest-1 : negVerdict=13 
 If AverageStats(gamChar)>AverageStats(negChar) Then negInterest=negInterest-1 : negVerdict=10
 If (charFed(gamChar)=charFed(negChar) And charRank(gamChar)<charRank(negChar)) Or charFed(gamChar)>charFed(negChar) Then negInterest=negInterest+1
 If (charFed(gamChar)=charFed(negChar) And charRank(gamChar)>charRank(negChar)) Or charFed(gamChar)<charFed(negChar) Then negInterest=negInterest-1 : negVerdict=11
 If charRank(gamChar)=1 Then negInterest=negInterest+1
 If charRank(negChar)=1 Then negInterest=negInterest-1 : negVerdict=12
 priorMatch=0 : futureMatch=0
 For count=1 To 4
  If gamDate-count>0
   If gamSchedule(gamDate-count)>0 And gamOpponent(gamDate-count)=negChar Then priorMatch=1
  EndIf
  If gamSchedule((gamDate+count)-1)>0 And gamOpponent((gamDate+count)-1)=negChar Then futureMatch=1
 Next
 If priorMatch=1 Then negInterest=negInterest-1 : negVerdict=5 ;fought recently
 If futureMatch=1 Then negInterest=negInterest-1 : negVerdict=6 ;fighting soon
 If negInterest<0 Then negInterest=0
 If negInterest>3 Then negInterest=3
 negChances=Rnd(1,3) 
 negChances=negChances*negInterest 
 If negChances=0 And negVerdict=0 Then negVerdict=1 ;not interested
 If charMatches(gamChar)=0 Then negChances=0 : negVerdict=9 ;too green
 If negDate=0 Then negChances=0 : negVerdict=3 ;no dates
 If InjuryStatus(negChar)>0 Then negChances=0 : negVerdict=2 ;injured
 If charFed(negChar)=4 Then negChances=0 : negVerdict=4 ;managers not viable
 If TournamentStatus(negChar)>0 Then negChances=0 : negVerdict=7 ;focusing on tournament 
 If gamNegotiated(negChar)>0 Then negChances=0 : negVerdict=8 ;already tried
 If charFed(negChar)=5 Then negChances=0 : negVerdict=99 ;dead characters not viable! 
EndIf
;initial CPU arrangement
If negTopic=>2
 negChances=Rnd(1,5)
 its=0
 Repeat
  negDate=Rnd(1,48) : its=its+1
 Until (negDate=>gamDate And negDate=<gamDate+7 And gamSchedule(negDate)=0 And InjuryDate(negDate)=0) Or its>1000
 If negDate<gamDate Then negDate=gamDate
 negDatePrefer(negDate)=1
 its=0
 Repeat
  negMatch=Rnd(1,no_matches) : its=its+1
  randy=Rnd(0,1)
  If randy=0 Then negMatch=5
 Until negMatchPrefer(negMatch)=1 Or its>1000
 negRounds=Rnd(negRoundPrefer(1),negRoundPrefer(2))
 If negRounds>12 Then negRounds=12
 If negMatch<>2 And negMatch<>5 Then negRounds=0
 its=0
 Repeat
  negVenue=Rnd(11,no_arenas) : its=its+1
 Until negVenuePrefer(negVenue)=1 Or its>1000
EndIf
;reset status 
negInitialDate=negDate
negInitialMatch=negMatch
negInitialRounds=negRounds
negInitialVenue=negVenue 
negTim=0 : negStage=0
;frame rating
timer=CreateTimer(60)
;MAIN LOOP
foc=1 : oldfoc=foc : charged=0
go=0 : gotim=-20 : keytim=20
While go=0

 Cls
 frames=WaitTimer(timer)
 For framer=1 To frames
	
	;timers
	keytim=keytim-1
	If keytim<1 Then keytim=0   
	flashTim=flashTim+1
	If flashTim>40 Then flashTim=0  
	
	;PORTAL
    gotim=gotim+1
    If gotim>50 Then negTim=negTim+1 
    ;speed-ups
    If gotim>0 And negStage<>1 And negStage<>3 And keytim=0
	 If KeyDown(1) Or KeyDown(28) Or ButtonPressed() Or MouseDown(1) Then negTim=negTim+100 : keytim=10 ;: PlaySound sMenuBrowse
	EndIf
	
	;CONFIGURATION
	If gotim>20 And keytim=0 And (negStage=1 Or negStage=3)
	 ;highlight option
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=12
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=12
	 If foc>5 Then foc=0
	 If foc<0 Then foc=5 
	 ;adjust contract
	 If negStage=1 And foc=>1 And foc=<6
	  ;browse left
	  If KeyDown(203) Or JoyXDir()=-1 Or MouseDown(2)
	   PlaySound sMenuBrowse : keytim=8
	   If foc=1 
	    newbie=negDate
	    For count=1 To 48
	     newbie=newbie-1
	     If newbie<gamDate Then newbie=gamDate
	     If gamSchedule(newbie)=0 Then negDate=newbie : Exit
	    Next
	   EndIf
	   If foc=2 Then negMatch=negMatch-1  
       If foc=3 Then negRounds=negRounds-1 : keytim=6
	   If foc=4 Then negVenue=negVenue-1 : keytim=6
	  EndIf
	  ;browse right
	  If KeyDown(205) Or JoyXDir()=1 Or MouseDown(1)
	   PlaySound sMenuBrowse : keytim=8
	   If foc=1
        newbie=negDate
	    For count=1 To 48
	     newbie=newbie+1
	     If newbie>48 Then newbie=48
	     If gamSchedule(newbie)=0 Then negDate=newbie : Exit
	    Next
	   EndIf
	   If foc=2 Then negMatch=negMatch+1  
       If foc=3 Then negRounds=negRounds+1 : keytim=6
	   If foc=4 Then negVenue=negVenue+1 : keytim=6
	  EndIf
	  ;request explanation
	  If KeyDown(18)
	   PlaySound sMenuBrowse : keytim=10
	   negStage=99 : negTim=0 : keytim=20
 	  EndIf
	 EndIf
	 ;submit proposal
	 If foc=5 Or KeyDown(28)
	  If KeyDown(28) Or ButtonPressed() Or MouseDown(1) 
	   PlaySound sMenuGo : keytim=20
	   If negStage=1 
	    negStage=2 : negTim=0 : foc=6
	    negVerdict=GetMatchVerdict()
	   EndIf
	   If negStage=3 Or (negTopic=>2 And DealChanged()=0) Then negStage=4 : negTim=0
	   If negTopic=3 And DealChanged() And charClause(gamChar,1)=0 Then negStage=6
	  EndIf
	 EndIf
	 ;cancel
	 If foc=0 Or KeyDown(1)
	  If KeyDown(1) Or KeyDown(28) Or ButtonPressed() Or MouseDown(1)
	   PlaySound sMenuBack : keytim=20
	   negStage=5 : negTim=0
	   If DealChanged() And negTopic=3 And charClause(gamChar,1)=0 Then negStage=6 ;overruled
	  EndIf
	 EndIf
	EndIf
	;check limits
	If negMatch<1 Then negMatch=no_matches
	If negMatch>no_matches Then negMatch=1
	If negRounds<0 Then negRounds=0
	If negRounds>16 Then negRounds=16  
	If negVenue<1 Then negVenue=no_arenas
	If negVenue>no_arenas Then negVenue=1
	;logic
	;If negMatch=1 Then negRounds=0
	
	;PLAYER CYCLE
	For cyc=1 To no_plays
	 If pChar(cyc)>0
	  ;facial expressions
	  FacialExpressions(cyc)
	  ;shadows
	  For limb=1 To 50
       If pShadow(cyc,limb)>0
        RotateEntity pShadow(cyc,limb),90,EntityYaw(pLimb(cyc,limb),1),0
        PositionEntity pShadow(cyc,limb),EntityX(pLimb(cyc,limb),1),pY#(cyc)+0.4,EntityZ(pLimb(cyc,limb),1)
       EndIf
      Next
     EndIf   
	Next
	
	;CAMERA
	Camera()
	
 UpdateWorld
 Next 
 ;animation override
 If pChar(3)>0 And pSpeaking(3)>0
  PointHead(1,FindChild(p(3),"Head"))
  PointHead(2,FindChild(p(3),"Head"))
 EndIf 
 
 RenderWorld 1

 ;DISPLAY
 DrawImage gLogo(2),rX#(400),rY#(65)
 ;reset speech
 For cyc=1 To no_plays
  pSpeaking(cyc)=0
 Next
 ;initiate font
 SetFont font(5)
 If GraphicsWidth()=>1024 Then SetFont font(6)
 ;------------- INTRODUCTIONS -----------------
 ;1. player initiates match
 If negStage=0 And negTopic=1
  If negTim>50 And negTim<650
   Speak(1,0,3)
   Outline("Hi, "+charName$(negChar)+". I'd like to talk to you about",rX#(400),rY#(520),50,50,50,250,250,250)
   If charRank(negOpponent)=1 And charFed(negOpponent)=<3
    Outline("getting a shot at your "+textClass$(charFed(negOpponent))+" title?",rX#(400),rY#(560),50,50,50,250,250,250)
   Else
    If charRank(gamChar)=1 Then Outline("giving you a shot at my "+textClass$(charFed(negOpponent))+" title?",rX#(400),rY#(560),50,50,50,250,250,250)
    If charRank(gamChar)>1 Then Outline("stepping into the ring with me for a PPV bout?",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
  EndIf
  If negTim>675 Then camFoc=2
  If negTim>700 And negTim<1300 And negChances>0 And negInterest=1
   Speak(2,0,1)
   Outline("I'm not thrilled with the idea of fighting you,",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("but tell me what you're thinking and we'll see...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>700 And negTim<1300 And negChances>0 And negInterest=2
   Speak(2,0,2)
   Outline("Yeah, I suppose we could promote a decent match.",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("What kind of arrangement did you have in mind?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>700 And negTim<1300 And negChances>0 And negInterest=3
   Speak(2,0,3)
   Outline("Sure, I'd love to step into the ring against you!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("What kind of arrangement did you have in mind?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>700 And negTim<1300 And negChances=0 And negVerdict=1
   Speak(2,0,1)
   Outline("No, I'm not interested in fighting you.",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("I don't think that would help my career...",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>700 And negTim<1300 And negChances=0 And negVerdict=2
   Speak(2,0,3)
   Outline("Sorry, but I'm still recovering from an injury.",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("I'd rather not make any plans until I'm fit...",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>700 And negTim<1300 And negChances=0 And negVerdict=3
   Speak(2,0,3)
   Outline("Sorry, but I'm already booked up for the rest of",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("the year. Let's talk about this some other time...",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>700 And negTim<1300 And negChances=0 And negVerdict=4
   Speak(2,0,3)
   Outline("Hey, I just manage fighters - I don't step into the",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("ring with them! You should be talking to my clients...",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>700 And negTim<1300 And negChances=0 And negVerdict=5
   Speak(2,0,1)
   Outline("I've already fought you recently! The beating",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("I gave you must have screwed up your memory...",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf 
  If negTim>700 And negTim<1300 And negChances=0 And negVerdict=6
   Speak(2,0,1)
   Outline("I'm already booked to fight against you!",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("Trust me, one ass-kicking will be enough...",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>700 And negTim<1300 And negChances=0 And negVerdict=7
   Speak(2,0,3)
   Outline("Sorry, but I've got a tournament to concentrate on.",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("I won't be able to make any plans until it's over...",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>700 And negTim<1300 And negChances=0 And negVerdict=8
   Speak(2,0,1)
   Outline("We've already talked about this enough for one day!",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("Come back when you've given it some more thought...",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>700 And negTim<1300 And negChances=0 And negVerdict=9
   Speak(2,0,1)
   Outline("Who the hell are you?! I'm not wasting my time",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("on some amateur that's still learning the ropes...",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>700 And negTim<1300 And negChances=0 And negVerdict=10
   Speak(2,0,1)
   Outline("Sorry, but I don't think we'd be a good match.",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("You're not the kind of opponent I excel against...",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>700 And negTim<1300 And negChances=0 And negVerdict=11
   Speak(2,0,1)
   Outline("Why would I want to fight the #"+charRank(gamChar)+" "+textClass$(charFed(gamChar))+"?",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("I'd have everything to lose and nothing to gain!",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>700 And negTim<1300 And negChances=0 And negVerdict=12
   Speak(2,0,1)
   Outline("Sorry, but you're not worthy of a title shot!",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("I've got too many other offers to consider...",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>700 And negTim<1300 And negChances=0 And negVerdict=13
   Speak(2,0,1)
   Outline("I can't work with a boxer that doesn't have a manager!",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("It's like being invited to dinner by a homeless guy...",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negChances=0 And negVerdict=99
   If negTim>700 And negTim<1000 Then camFoc=2
   If negTim>1000Then camFoc=1
   If negTim>1050 And negTim<1650
    Speak(1,0,1)
    Outline("Alright, I can see that you're not interested!",rX#(400),rY#(520),50,0,0,250,150,150)
    Outline("I can't believe I dug up your corpse for this...",rX#(400),rY#(560),50,0,0,250,150,150)
   EndIf
  EndIf
  If negTim>1300 And negChances>0 Then camFoc=1
  If negTim>1350 And negChances>0
   negStage=1 : negTim=0 : keytim=30
   If charClause(gamChar,1)<2 Then negStage=2 : negVerdict=-1
  EndIf
  If negTim>1350 And negChances=0 And negVerdict<>99 Then go=1
  If negTim>1650 And negChances=0 And negVerdict=99 Then go=1
 EndIf
 ;2. opponent initiates match
 If negStage=0 And negTopic=2
  If negTim>50 And negTim<650
   Speak(2,0,3)
   Outline("Hi, "+charName$(gamChar)+". How would you feel about",rX#(400),rY#(520),50,50,50,250,250,250)
   If charRank(gamChar)=1
    Outline("giving me a shot at your "+textClass$(charFed(gamChar))+" title?",rX#(400),rY#(560),50,50,50,250,250,250)
   Else
    If charRank(negOpponent)=1 Then Outline("taking me on for the "+textClass$(charFed(negOpponent))+" Championship?",rX#(400),rY#(560),50,50,50,250,250,250)
    If charRank(negOpponent)>1 Then Outline("stepping into the ring with me for a PPV bout?",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
  EndIf
  If negTim>700 And negTim<1300
   Speak(2,0,2)
   Outline("I've got a window on the "+DescribeDate$(negDate,0)+",",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("so this is what I'd like to propose...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>1300 Then camFoc=1
  If negTim>1350 Then negStage=1 : negTim=0 : keytim=30
 EndIf
 ;3. manager initiates match
 If negStage=0 And negTopic=3
  If negTim>50 And negTim<650
   Speak(2,0,3)
   Outline("Listen, I've been talking to "+charName$(negOpponent)+"'s",rX#(400),rY#(520),50,50,50,250,250,250)
   If charRank(gamChar)=1
    Outline("people and they want a shot at your title!",rX#(400),rY#(560),50,50,50,250,250,250)
   Else
    If charRank(negOpponent)=1 Then Outline("people and they want to give you a title shot!",rX#(400),rY#(560),50,50,50,250,250,250)
    If charRank(negOpponent)>1 Then Outline("people and they want you to fight "+Him$(GetGender(negOpponent))+" on PPV!",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
  EndIf
  If negTim>700 And negTim<1300
   Speak(2,0,2)
   Outline("Here's what I managed to arrange with them.",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Take a look and let me know what you think...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>1300 Then camFoc=1
  If negTim>1350 Then negStage=1 : negTim=0 : keytim=30
 EndIf 
 ;--------------- CONTRACT SETUP --------------------
 If negStage=1 Or negStage=3
  ;facial expression
  mood=2
  If foc=0 Then mood=1
  If foc=5 Then mood=3
  Speak(1,0,mood)
  ;options
  DrawOption(0,rX#(110),rY#(540),"<<< WITHDRAW <<<","")
  y=500
  DrawOption(1,rX#(400),rY#(y),"Date",DescribeDate$(negDate,0)) : y=y+27
  DrawOption(2,rX#(400),rY#(y),"Match",textMatch$(negMatch)) : y=y+27
  If negRounds=0 Then namer$="None" Else namer$=negRounds
  DrawOption(3,rX#(400),rY#(y),"Rounds",namer$) : y=y+27
  DrawOption(4,rX#(400),rY#(y),"Venue",textArena$(negVenue)) 
  namer$=">>> PROPOSE >>>"
  If negTopic=>2 And DealChanged()=0 Then namer$=">>> ACCEPT >>>"
  If negStage=3 Then namer$=">>> CONFIRM >>>"
  DrawOption(5,rX#(690),rY#(540),namer$,"")
  ;warning text
  If negStage=1 And foc=2 And flashTim=<30 
   SetFont font(1)
   Outline("(Press 'E' to explain rules!)",rX#(400),rY#(527)+12,0,0,0,200,100,100)
  EndIf
  ;arena preview
  If foc=4 And gArena(negVenue)>0
   DrawImage gArena(negVenue),rX#(400),rY#(480)-50
   Color 0,0,0 : Rect rX#(400)-100,rY#(480)-100,200,100,0
  EndIf
  ;stat reminder
  DrawProfile(negOpponent,-1,-1,0)
 EndIf
 ;------------------ VERDICTS -----------------------------
 If negStage=2 And negTim>10 And negVerdict=>0 Then camFoc=2
 ;manager interjections
 If negStage=2 And negVerdict=-1
  If negTim>50 And negTim<650
   Speak(3,0,1) : g=GetGender(gamChar)
   Outline("I'm afraid "+charName$(gamChar)+" is wasting your time!",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline(He$(g)+"'s not allowed to arrange "+Lower$(His$(g))+" own matches...",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>700 Then negStage=5 : negTim=10 : keytim=30
 EndIf
 ;acceptance
 If negStage=2 And negVerdict=0
  If negTim>50 And negTim<650 And negChar=negOpponent
   Speak(2,0,3)
   Outline("OK, I'm happy to sign up for that match!",rX#(400),rY#(520),0,50,0,150,250,150)
   Outline("Just confirm the details and it's a done deal...",rX#(400),rY#(560),0,50,0,150,250,150)
  EndIf
  If negTim>50 And negTim<650 And negChar<>negOpponent
   Speak(2,0,3)
   Outline("OK, I'm happy to schedule that match!",rX#(400),rY#(520),0,50,0,150,250,150)
   Outline("Just confirm the details and it's a done deal...",rX#(400),rY#(560),0,50,0,150,250,150)
  EndIf
  If negTim>700 Then negStage=3 : negTim=0 : keytim=30
 EndIf
 ;too far away
 If negStage=2 And negVerdict=1
  If negTim>50 And negTim<650
   Speak(2,0,1) 
   Outline("The "+DescribeDate$(negDate,0)+" is "+(negDate-gamDate)+" weeks away!",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("Anything could happen between now and then...",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>700 Then PushLuck(1) : negTim=10 : keytim=30
 EndIf
 ;follows existing match
 If negStage=2 And negVerdict=2
  If negTim>50 And negTim<650 And negTopic=<2
   Speak(2,0,1) 
   Outline("No, I've got a match on the "+DescribeDate$(negDate-1,0)+"!",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("I won't be ready to fight by the following week...",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>50 And negTim<650 And negTopic=3
   Speak(2,0,3) 
   Outline("No, you've got a match on the "+DescribeDate$(negDate-1,0)+"!",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("It would be suicide to fight the following week...",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>700 Then PushLuck(1) : negTim=10 : keytim=30
 EndIf
 ;precedes existing match
 If negStage=2 And negVerdict=3
  If negTim>50 And negTim<650 And negTopic=<2
   Speak(2,0,1) 
   Outline("No, I've got a match on the "+DescribeDate$(negDate+1,0)+"!",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("I won't be able to fight the week before that...",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>50 And negTim<650 And negTopic=3
   Speak(2,0,3) 
   Outline("No, you've got a match on the "+DescribeDate$(negDate+1,0)+"!",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("You don't want to tire yourself out before that...",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>700 Then PushLuck(1) : negTim=10 : keytim=30
 EndIf
 ;too tired to fight soon
 If negStage=2 And negVerdict=4
  If negTim>50 And negTim<650 And negTopic=<2
   Speak(2,0,3) 
   Outline("Sorry, but I'm too tired to fight anytime soon.",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("I'll need at least a couple of weeks to rest up...",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>50 And negTim<650 And negTopic=3
   Speak(2,0,3) 
   Outline("No, you're too tired to fight anytime soon.",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("You need to rest up for a couple of weeks...",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>700 Then PushLuck(1) : negTim=10 : keytim=30
 EndIf
 ;too tired to fight today!
 If negStage=2 And negVerdict=5
  If negTim>50 And negTim<650 And negTopic=<2
   Speak(2,0,1) 
   Outline("No, I'm not exactly ready to fight right now!",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("You need to give me a week or two to get ready...",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>50 And negTim<650 And negTopic=3
   Speak(2,0,1) 
   Outline("No, you shouldn't dive into a fight right now!",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("You need at least a week or two to get ready...",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>700 Then PushLuck(1) : negTim=10 : keytim=30
 EndIf
 ;date not ideal
 If negStage=2 And negVerdict=6
  If negTim>50 And negTim<650 And negTopic=<2
   Speak(2,0,3) 
   Outline("Sorry, I'm busy on the "+DescribeDate$(negDate,0)+".",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("It'll have to take place on another date...",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>50 And negTim<650 And negTopic=3
   Speak(2,0,3) : g=GetGender(negOpponent)
   Outline("They can't make the "+DescribeDate$(negDate,0)+".",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("It'll have to take place on another date...",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>700 Then PushLuck(1) : negTim=10 : keytim=30
 EndIf
 ;injured on date
 If negStage=2 And negVerdict=7
  If negTim>50 And negTim<650 And negTopic=<2
   Speak(2,0,1) 
   Outline("You won't have recovered by the "+DescribeDate$(negDate,0)+"!",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("I'm not getting into the ring with a cripple...",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>50 And negTim<650 And negTopic=3
   Speak(2,0,1) 
   Outline("You'll still be injured on the "+DescribeDate$(negDate,0)+"!",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("You need to give yourself more time to recover...",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>700 Then PushLuck(1) : negTim=10 : keytim=30
 EndIf
 ;match doesn't appeal
 If negStage=2 And negVerdict=10
  If negTim>50 And negTim<650
   Speak(2,0,1)
   Outline("No, I'm not interested in a '"+textMatch$(negMatch)+"'.",rX#(400),rY#(520),50,0,0,250,150,150)
   If negMatch=1 Then Outline("Nobody's gonna turn up to see us do that!",rX#(400),rY#(560),50,0,0,250,150,150)
   If negMatch=2 Then Outline("I'm a boxer - not a martial artist!",rX#(400),rY#(560),50,0,0,250,150,150)
   If negMatch=3 Then Outline("I'm too civilized to act like an animal!",rX#(400),rY#(560),50,0,0,250,150,150)
   If negMatch=4 Then Outline("Nobody's gonna turn up to see that!",rX#(400),rY#(560),50,0,0,250,150,150)
   If negMatch=5 Then Outline("We can have one of those any time!",rX#(400),rY#(560),50,0,0,250,150,150)
   If negMatch=6 Then Outline("They always end badly - even if you win!",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>700 Then PushLuck(1) : negTim=10 : keytim=30
 EndIf 
 ;gimmick match too risky for champion
 If negStage=2 And negVerdict=11
  If negTim>50 And negTim<650 And negTopic=<2
   Speak(2,0,1) 
   Outline("No, I'm not putting my title on the line in",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("a '"+textMatch$(negMatch)+"'! That would be suicide...",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>50 And negTim<650 And negTopic=3
   Speak(2,0,1) : g=GetGender(negOpponent)
   Outline(charName$(negOpponent)+" won't put "+Lower$(His$(g))+" title on the line",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("in a '"+textMatch$(negMatch)+"'! That would be stupid...",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>700 Then PushLuck(1) : negTim=10 : keytim=30
 EndIf
 ;gimmick match too risky for your title
 If negStage=2 And negVerdict=12
  If negTim>50 And negTim<650
   Speak(2,0,1) 
   Outline("No, you can't put your title on the line in",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("a '"+textMatch$(negMatch)+"'! That would be suicide...",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>700 Then PushLuck(1) : negTim=10 : keytim=30
 EndIf
 ;not popular enough for gimmick match
 If negStage=2 And negVerdict=13
  If negTim>50 And negTim<650
   Speak(2,0,3) 
   Outline("No, you're not popular enough to tackle",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline(charName$(negOpponent)+" in a '"+textMatch$(negMatch)+"'!",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>700 Then PushLuck(1) : negTim=10 : keytim=30
 EndIf
 ;not tough enough for hardcore match
 If negStage=2 And negVerdict=14
  If negTim>50 And negTim<650
   Speak(2,0,3) 
   Outline("No, you're not tough enough to tackle",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline(charName$(negOpponent)+" in a '"+textMatch$(negMatch)+"'!",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>700 Then PushLuck(1) : negTim=10 : keytim=30
 EndIf
 ;not fit enough for endurance match
 If negStage=2 And negVerdict=15
  If negTim>50 And negTim<650
   Speak(2,0,3) 
   Outline("No, you're not fit enough to tackle",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline(charName$(negOpponent)+" in a '"+textMatch$(negMatch)+"'!",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>700 Then PushLuck(1) : negTim=10 : keytim=30
 EndIf
 ;rounds are pointless
 If negStage=2 And negVerdict=20
  If negTim>50 And negTim<650
   Speak(2,0,1) 
   Outline("What's the point in having rounds in a",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("'"+textMatch$(negMatch)+"'? It doesn't make sense!",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>700 Then PushLuck(1) : negTim=10 : keytim=30
 EndIf
 ;too few rounds for title match
 If negStage=2 And negVerdict=21
  If negTim>50 And negTim<650
   Speak(2,0,1) 
   Outline("You can't have "+negRounds+" rounds in a title match!",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("It's not long enough to figure out who deserves it...",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>700 Then PushLuck(1) : negTim=10 : keytim=30
 EndIf
 ;too many rounds
 If negStage=2 And negVerdict=22
  If negTim>50 And negTim<650 And negTopic=<2
   Speak(2,0,1) 
   Outline("No, I'd rather not go more than "+negRoundPrefer(2)+" rounds.",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("I'm not spending all of my energy on you!",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>50 And negTim<650 And negTopic=3
   Speak(2,0,3) : g=GetGender(negOpponent)
   Outline("No, you shouldn't go more than "+negRounds+" rounds with",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline(charName$(negOpponent)+"! That could work in "+Lower$(His$(g))+" favour...",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>700 Then PushLuck(1) : negTim=10 : keytim=30
 EndIf
 ;too few rounds
 If negStage=2 And negVerdict=23
  If negTim>50 And negTim<650 And negTopic=<2
   Speak(2,0,3) 
   Outline("No, we need to fight at least "+negRoundPrefer(1)+" rounds",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("otherwise there's no point in turning up!",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>50 And negTim<650 And negTopic=3
   Speak(2,0,1) 
   Outline("No, you have to fight more than "+negRounds+" rounds",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("otherwise the fans won't get their money's worth!",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>700 Then PushLuck(1) : negTim=10 : keytim=30
 EndIf
 ;venue too small for PPV
 If negStage=2 And negVerdict=30
  If negTim>50 And negTim<650
   Speak(2,0,1) 
   Outline("What's the point in holding a pay-per-view event",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("at a small venue? We'll hardly make any money!",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>700 Then PushLuck(1) : negTim=10 : keytim=30
 EndIf
 ;venue doesn't appeal
 If negStage=2 And negVerdict=31
  If negTim>50 And negTim<650 And negTopic=<2
   Speak(2,0,1) 
   Outline("No, I'm not interested in staging the match at",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("the '"+textArena$(negVenue)+"'. I don't like it there...",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>50 And negTim<650 And negTopic=3
   Speak(2,0,3) 
   Outline("Sorry, but we can't stage the match at the",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("'"+textArena$(negVenue)+"'. It's already taken...",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>700 Then PushLuck(1) : negTim=10 : keytim=30
 EndIf
 ;----------------- ENDINGS -----------------------
 If negStage=>4 And negTim>10 Then camFoc=2
 ;successful deal 
 If negStage=4
  If negTim>50 And negTim<650 And negChar=negOpponent
   Speak(2,0,3)
   If charged=0 Then PlaySound sPaper : charged=1
   Outline("Great, I'm glad we could come to an arrangement!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("I'll see you on the "+DescribeDate$(negDate,0)+"...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>50 And negTim<650 And negChar<>negOpponent
   Speak(2,0,3)
   If charged=0 Then PlaySound sPaper : charged=1
   timing$=(negDate-gamDate)+" weeks"
   If negDate-gamDate=<0 Then timing$="today"
   If negDate-gamDate=1 Then timing$="a week"
   Outline("Great, this could be a big night for us!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("We've got "+timing$+" to get ready for it...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>700 Then go=1
 EndIf
 ;deal breakdown
 If negStage=5
  If negTim>50 And negTim<650
   Speak(2,0,1)
   If negTopic=3 And charged=0 Then charHappiness(charManager(gamChar))=charHappiness(charManager(gamChar))-1 : charged=1
   Outline("Alright, this obviously isn't going to happen.",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("Let's just forget about it for the time being...",rX#(400),rY#(560),50,0,0,250,150,150)
  EndIf
  If negTim>700 Then go=1
 EndIf
 ;forced deal
 If negStage=6
  If negTim>50 And negTim<650
   Speak(2,0,1)
   If charged=0 Then charHappiness(charManager(gamChar))=charHappiness(charManager(gamChar))-1 : charged=1
   Outline("I was being polite when I asked for your opinion.",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("I don't actually need it! You'll do as I say...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>700 And negTim<1300
   Speak(2,0,2)
   Outline("The fight is going ahead on the "+DescribeDate$(negDate,0)+".",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("All you have to worry about is getting ready...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>1350 Then go=1
 EndIf
 ;----------------- EXPLANATIONS -----------------------
 If negStage=99 And negTim>10 Then camFoc=2
 If negStage=99
  If negTim>50 And negTim<650 And negMatch=1
   Speak(2,0,3) : g=GetGender(gamChar)
   Outline("A 'Backstage Brawl' is a casual confrontation",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("that ends once you put your opponent on "+Lower$(His$(g))+" ass!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>50 And negTim<650 And negMatch=2
   Speak(2,0,3)
   Outline("A 'Bare-Knuckle Fight' is a regular match that",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("takes place inside the ring - but without gloves!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>50 And negTim<650 And negMatch=3
   Speak(2,0,3)
   Outline("A 'Street Fight' is a bare-knuckle fight that",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("only ends when you knock your opponent out!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>50 And negTim<650 And negMatch=4
   Speak(2,0,3) : g=GetGender(gamChar)
   Outline("A 'First Down Match' is a regular match that",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("ends as soon as one participant takes a fall!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>50 And negTim<650 And negMatch=5
   Speak(2,0,3)
   Outline("A 'Traditional Match' is the usual cocktail of",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("rounds and rules that keep things civilized!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>50 And negTim<650 And negMatch=6
   Speak(2,0,3)
   Outline("A 'Fight To The Death' is a regular match that",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("only ends when you knock your opponent out!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>700 Then negStage=1 : negTim=0 : keytim=30
 EndIf
 ;diagnostics
 ;SetFont font(2)
 ;Outline("negChances: "+negChances,rX#(100),rY#(300),50,50,50,250,250,250)
 ;Outline("negVerdict: "+negVerdict,rX#(100),rY#(315),50,50,50,250,250,250)
 ;Outline("charFed: "+charFed(negChar),rX#(100),rY#(330),50,50,50,250,250,250)
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect 
 DrawImage gCursor,MouseX(),MouseY()
 ;mask shaky start
 If gotim=<0 Then Loader("Please Wait","Meeting "+charName$(negChar))

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;restore sound
ChannelVolume chTheme,1.0	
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
 If pChar(cyc)>0
  FreeEntity p(cyc)
  For limb=1 To 50
   If pShadow(cyc,limb)>0
    FreeEntity pShadow(cyc,limb)
   EndIf
  Next
 EndIf
Next
;confirm details
If negStage=4 Or negStage=6
 gamSchedule(negDate)=3
 gamOpponent(negDate)=negOpponent
 gamMatch(negDate)=negMatch
 gamRounds(negDate)=negRounds
 gamVenue(negDate)=negVenue
EndIf
;proceed
gamNegotiated(negChar)=1
screen=20
End Function

;////////////////////////////////////////////////////////////////////////////
;-------------------------- RELATED FUNCTIONS -------------------------------
;////////////////////////////////////////////////////////////////////////////

;CALCULATE MARKET VALUE
Function GetValue(char)
 value=Int(GetPercent#((fedSize(charFed(char))-charRank(char))+1,fedSize(charFed(char))))*2
 value=value+(charPopularity(char)*charFed(char));2)
 value=value+charPower(char)+charReach(char)+charDexterity(char)+charAgility(char)+charStamina(char)+charToughness(char)
 value=value/10
 If charPeaked(char)>0 Then value=value-(value/5)
 If value>99 Then value=99 
 Return value
End Function

;GENERATE CPU CONTRACT
Function GenerateContract(char)
 If charManager(char)>0 And charFed(char)<>4
  ;determine worth
  chunk=GetValue(char)-40
  negWorth=Int(PercentOf#(50,GetPercent#(chunk,50)))
  If charRank(gamChar)=1 Then negWorth=negWorth+(negWorth/10)
  negWorth=Int(PercentOf#(negWorth,charBusiness(charManager(char))))
  If negWorth<5 Then negWorth=5
  If negWorth>40 Then negWorth=40
  charWorth(char)=negWorth
  ;distribute assets
  charContract(char)=Rnd(8,48)
  charSalary(char)=ContractFilter(negWorth,charContract(char))
  charSalary(char)=Int(PercentOf#(charSalary(char),charAttitude(charManager(char))))
  If charSalary(char)<1 Then charSalary(char)=1
  If charSalary(char)>40 Then charSalary(char)=40
  For count=1 To 3
   charClause(char,count)=Rnd(0,ClauseEntitled(char,charManager(char),count))
   randy=Rnd(0,5)
   If randy=0 And charClause(char,count)<2 And charSalary(char)>4
    charSalary(char)=charSalary(char)-(charSalary(char)/4)
    charClause(char,count)=charClause(char,count)+1
   EndIf
  Next
 Else
  ;independent status
  charContract(char)=0
  charSalary(char)=5
  charClause(char,1)=2
  charClause(char,2)=0
  charClause(char,3)=0
 EndIf
End Function

;FILTER VALUE THROUGH CONTRACT
Function ContractFilter(value,contract)
 ;negative swing
 If contract<24
  ;swing#=PercentOf#(8.0,GetPercent#(charAttitude(negChar)-45,45))
  ;If swing#<2.0 Then swing#=2.0
  ;factor#=GetPercent#((24-(24/swing#))+(Float#(contract)/swing#),24)
  factor#=GetPercent#(24-(Float#(24-contract)/3.0),24)
 EndIf
 ;positive swing
 If contract=>24
  ;swing#=Float#(110-charAttitude(negChar))/5
  ;If swing#<3.0 Then swing#=3.0
  ;factor#=GetPercent#((24-(24/swing#))+(Float#(contract)/swing#),24)
  factor#=GetPercent#(24+(Float#(contract-24)/4.0),24)
 EndIf
 ;translate
 value=Int(PercentOf#(value,factor#))
 Return value
End Function

;FIND CLAUSE ENTITLEMENT
Function ClauseEntitled(char,manager,clause)
 value=0
 ;creative control
 If clause=1
  entitlement=((charPopularity(char)*2)+charInspiration(manager)+charAttitude(manager))/4
  If charRank(char)=1 Then entitlement=entitlement+(entitlement/4)
  If entitlement>65 Then value=1
  If entitlement>80 Then value=2
 EndIf
 ;performance clause
 If clause=2
  winRate=Int(GetPercent#(charWins(char),charMatches(char)))
  If charMatches(char)<4 Then winRate=winRate/2
  entitlement=(GetValue(char)+winRate+charBusiness(manager)+charAttitude(manager))/4
  If charRank(char)=1 Then entitlement=entitlement+(entitlement/4)
  If entitlement>70 Then value=1
  If entitlement>90 Then value=2
 EndIf
 ;health policy
 If clause=3
  entitlement=(charPopularity(char)+charStamina(char)+charToughness(char)+charMedical(manager)+charAttitude(manager))/5
  If charRank(char)=1 Then entitlement=entitlement+(entitlement/4)
  If entitlement>65 Then value=1
  If entitlement>80 Then value=2
  If InjuryStatus(char)>0 And value>0 Then value=value-1
 EndIf
 Return value
End Function

;GET CONTRACT VERDICT
Function GetContractVerdict()
 ;intiial values
 verdict=0
 negBribes=0
 negContractWorth=ContractFilter(negWorth,negContract)
 ;health policy 
 entitled=ClauseEntitled(gamChar,negChar,3)
 If negClause(3)=>1 And entitled<1 And negSalary<negContractWorth-((negContractWorth/4)*(negBribes+1)) Then entitled=1 : negBribes=negBribes+1
 If negClause(3)=2 And entitled<2 And negSalary<negContractWorth-((negContractWorth/4)*(negBribes+1)) Then entitled=2 : negBribes=negBribes+1
 If negClause(3)=2 And negClause(3)>negInitialClause(3) And entitled<2
  If charToughness(gamChar)<charMedical(negChar) Then verdict=28 Else verdict=29 ;not 100% control
 EndIf
 If negClause(3)=>1 And negClause(3)>negInitialClause(3) And entitled<1
  If charToughness(gamChar)<charMedical(negChar) Then verdict=26 Else verdict=27 ;no rights
 EndIf 
 ;performance clause
 entitled=ClauseEntitled(gamChar,negChar,2)
 If negClause(2)=>1 And entitled<1 And negSalary<negContractWorth-((negContractWorth/4)*(negBribes+1)) Then entitled=1 : negBribes=negBribes+1
 If negClause(2)=2 And entitled<2 And negSalary<negContractWorth-((negContractWorth/4)*(negBribes+1)) Then entitled=2 : negBribes=negBribes+1
 If negClause(2)=2 And negClause(2)>negInitialClause(2) And entitled<2
  If winRate<charBusiness(negChar) Then verdict=24 Else verdict=25 ;not unconditional pay
 EndIf
 If negClause(2)=>1 And negClause(2)>negInitialClause(2) And entitled<1
  If winRate<charBusiness(negChar) Then verdict=22 Else verdict=23 ;no payment for losses
 EndIf
 ;creative control
 entitled=ClauseEntitled(gamChar,negChar,1)
 If negClause(1)=>1 And entitled<1 And negSalary<negContractWorth-((negContractWorth/4)*(negBribes+1)) Then entitled=1 : negBribes=negBribes+1
 If negClause(1)=2 And entitled<2 And negSalary<negContractWorth-((negContractWorth/4)*(negBribes+1)) Then entitled=2 : negBribes=negBribes+1
 If negClause(1)=2 And negClause(1)>negInitialClause(1) And entitled<2 Then verdict=21 ;not 100% control
 If negClause(1)=>1 And negClause(1)>negInitialClause(1) And entitled<1 Then verdict=20 ;no rights 
 ;clause generosity ignored
 no_clauses=0
 For count=1 To 3
  If negClause(count)=>negInitialClause(count) And negInitialClause(count)>ClauseEntitled(gamChar,negChar,count)
   no_clauses=no_clauses+(negInitialClause(count)-ClauseEntitled(gamChar,negChar,count))
  EndIf
 Next
 If no_clauses>0 And negSalary>negContractWorth-((negContractWorth/4)*no_clauses) Then verdict=13
 ;10-20. contract discrepancies
 If negSalary>negContractWorth
  If negContract<negInitialContract Then verdict=10 ;too much for shorter contract
  If negContract>negInitialContract Then verdict=11 ;too much even for contract rise
  If negContract=negInitialContract Or negSalary>negContractWorth+(negContractWorth/2) Then verdict=12 ;too much period
 EndIf
 ;1-10. urgent objections
 If (negContract<4 And negSalary>negContractWorth/2) Or negContract=<1 Then verdict=2 ;contract too short
 If negSalary>40 Then verdict=1 ;salary obscenely high!
 Return verdict
End Function

;GET MATCH VERDICT
Function GetMatchVerdict()
 verdict=0
 ;1-10. date objections
 If negDate<>negInitialDate Or negTopic=1
  If negDatePrefer(negDate)=0 Then verdict=6 ;busy on date
  If negTopic=<2 And charHealth(negOpponent)<100 And negDate=gamDate Then verdict=5 ;not fit to fight today! (boxer)
  If negTopic=3 And charHealth(gamChar)<100 And negDate=gamDate Then verdict=5 ;not fit to fight today! (manager)
  If negTopic=<2 And charHealth(negOpponent)<50 And negDate=<gamDate+1 Then verdict=4 ;not enough time to prepare (boxer)
  If negTopic=3 And charHealth(gamChar)<50 And negDate=<gamDate+1 Then verdict=4 ;not enough time to prepare (manager)
  If negTopic=<2 And gamSchedule(negDate+1)=>1 And gamSchedule(negDate+1)=<2 And charStamina(negOpponent)<80 Then verdict=3 ;precedes a match (boxer)
  If negTopic=3 And gamSchedule(negDate+1)>0 Then verdict=3 ;precedes a match (manager)
  If negTopic=<2 And gamSchedule(negDate-1)=>1 And gamSchedule(negDate-1)=<2 And charStamina(negOpponent)<80 Then verdict=2 ;follows a match (boxer)
  If negTopic=3 And gamSchedule(negDate-1)>0 Then verdict=2 ;follows a match (manager)
  If InjuryDate(negDate) Then verdict=7 ;injured on date!
  If negDate=>gamDate+8 Then verdict=1 ;too far away
 EndIf 
 ;30-40. arena objections
 If negVenue<>negInitialVenue Or negTopic=1 
  If negVenuePrefer(negVenue)=0 Then verdict=31 ;doesn't appeal
  If negVenue=<10 Then verdict=30 ;too small for PPV!
 EndIf
 ;20-30. round objections
 If negRounds<>negInitialRounds Or negTopic=1
  If negMatch=2 Or negMatch=5
   If negTopic=3 And negRounds<4 Then verdict=23 ;too few rounds (manager)
   If negTopic=<2 And negRounds<negRoundPrefer(1) Then verdict=23 ;too few rounds (boxer)
   If negTopic=3 And negRounds>4 And negRounds>PercentOf#(16,charStamina(gamChar)) Then verdict=22 ;too many rounds (manager)
   If negTopic=<2 And negRounds>negRoundPrefer(2) Then verdict=22 ;too many rounds (boxer)
  Else
   If negRounds>0 Then verdict=20 ;rounds are pointless
  EndIf
  If charRank(gamChar)=1 Or charRank(negOpponent)=1
   If negRounds>0 And negRounds<6 Then verdict=21 ;too few rounds for title match
  EndIf
 EndIf
 ;10-20. match objections
 If negMatch<>negInitialMatch Or negTopic=1
  If negTopic=3
   If (negMatch=3 Or negMatch=6) And charStamina(gamChar)<charStamina(negOpponent)-5 Then verdict=15 ;not fit enough for to the death
   If negMatch=<3 And charToughness(gamChar)<charToughness(negOpponent)-5 Then verdict=14 ;not tough enough for hardcore match
   If negMatch=1 Or negMatch=4
    If charPopularity(gamChar)+charPopularity(negOpponent)<140 Then verdict=13 ;not popular enough for quick match
    If charRank(gamChar)=1 Then verdict=12 ;gimmick match too risky for title (manager)
   EndIf 
  EndIf
  If negTopic=<2 And negMatchPrefer(negMatch)=0 Then verdict=10 ;match type doesn't appeal
  If (negMatch=1 Or negMatch=4) And charRank(negOpponent)=1 Then verdict=11 ;gimmick match too risky for title (boxer)
 EndIf
 ;override managers
 If negTopic=3 And charClause(gamChar,1)=2 And verdict>0 And verdict<>7 And verdict<30 Then verdict=0
 Return verdict
End Function

;LOSE CHANCES
Function PushLuck(degree)
 negChances=negChances-degree
 If negChances>0 Then negStage=1 Else negStage=5
End Function

;DEAL CHANGED?
Function DealChanged()
 value=0
 ;contract negotiations
 If screen=52
  If negContract<>negInitialContract Or negSalary<>negInitialSalary Then value=1
  For count=1 To 3
   If negClause(count)<>negInitialClause(count) Then value=1
  Next
 EndIf
 ;match arrangement
 If screen=56
  If negDate<>negInitialDate Or negMatch<>negInitialMatch Or negRounds<>negInitialRounds Or negVenue<>negInitialVenue Then value=1
 EndIf
 Return value
End Function