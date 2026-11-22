;//////////////////////////////////////////////////////////////////////////////
;--------------------------- BOOKING ENCORE: MEETINGS -------------------------
;//////////////////////////////////////////////////////////////////////////////

;------------------------------------------------------------------------------
;/////////////////////////// RISK BUYING OFFERS ///////////////////////////////
;------------------------------------------------------------------------------
Function RiskOffers()
 ;find buyer
 negTopic=0 : negChar=0
 Repeat
  fed=Rnd(1,6)
 Until fed<>gamFed(slot) And fedSize(fed)<optFedLim And fedBank(fed)=>10000 And fedBooker(fed)>0
 randy=Rnd(0,fedSize(fed)/4)
 If randy=<1 And fedSize(gamFed(slot))>5 Then negTopic=3
 ;find subject
 If negTopic=3
  its=0
  Repeat
   satisfied=1
   negChar=fedRoster(gamFed(slot),Rnd(1,fedSize(gamFed(slot))))
   randy=Rnd(0,2)
   If randy>0 And charPop(negChar)<fedPop(fed)-(fedPop(fed)/4) Then satisfied=0
   randy=Rnd(0,2)
   If randy>0 And charContract(negChar)=>20 Then satisfied=0
   If GetValue(negChar)<fedPop(fed)/2 Then satisfied=0
   If fedBank(fed)<(charContract(negChar)*charWorth(negChar))*2 Then satisfied=0
   If negChar=gamChar(slot) Or charContract(negChar)=0 Or charInjured(negChar)>4 Then satisfied=0
   its=its+1
   If its>1000 Then satisfied=1 : negChar=0
  Until satisfied=1
 EndIf
 ;go into negotiations
 If negTopic=3 And negChar>0 Then screen=57 : SellCharacter()
End Function

;------------------------------------------------------------------------------
;////////////////////// 52. CONTRACT NEGOTIATIONS /////////////////////////////
;------------------------------------------------------------------------------
Function Negotiations()
;establish context
Loader("Please Wait","Meeting "+charName$(negChar))
ChannelVolume chTheme,0.5
fed=gamFed(slot)
negTopic=0
If charFed(negChar)<>gamFed(slot) And charContract(negChar)=0 Then negTopic=1
If charFed(negChar)<>gamFed(slot) And charContract(negChar)>0 Then negTopic=2
negSetting=1 : camFoc=2
PrepareMeeting()
;determine worth
worther=GetValue(negChar)-20
negWorth=worther*worther
If charFed(negChar)=7 Then negWorth=negWorth-(negWorth/3) ;reduction for unemployed
If charFed(negChar)=8 Then negWorth=negWorth+(negWorth/2) ;bonus for stars
If charInjured(negChar)=>4 Then negWorth=negWorth/2 ;injury concerns
If charWorth(negChar)<1000 And negWorth>charWorth(negChar)*2 Then negWorth=charWorth(negChar)*2 ;gradual increase (minor)
If charWorth(negChar)=>1000 And negWorth>charWorth(negChar)+(charWorth(negChar)/2) 
 negWorth=charWorth(negChar)+(charWorth(negChar)/2) ;gradual increase (major)
EndIf
If negTopic=2 And negWorth<charSalary(negChar) Then negWorth=charSalary(negChar) ;must obey existing salary
negWorth=RoundOff(negWorth,100)
;initial contract
negChances=Rnd(1,charAtt(negChar)/12)
If negTopic=0 Then negChances=negChances*2
negBuyOut=0 : negPayOff=0
negSalary=charSalary(negChar)
negContract=20
If charContract(negChar)>0 And charFed(negChar)<>gamFed(slot)
 negBuyOut=charSalary(negChar)*charContract(negChar)
 negPayOff=negBuyOut
EndIf
;reset progress
negTim=0 : negStage=0
negVerdict=0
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
	
	;timers
	keytim=keytim-1
	If keytim<1 Then keytim=0  
	
	;PORTAL
    gotim=gotim+1 : negTim=negTim+1 
    ;speed-ups
	If KeyDown(1) Or KeyDown(28) Or JoyDown(1) Or MouseDown(1)
	 If negStage<>1 And negStage<>3 And keytim=0 Then negTim=negTim+50 : keytim=5 ;: PlaySound sMenuBrowse
	EndIf
	;leave
	If negStage=>4 And negTim>350 Then go=1
	
	;CONFIGURATION
	If gotim>20 And keytim=0 And (negStage=1 Or negStage=3)
	 ;highlight option
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=6
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=6
	 If foc>4 Then foc=0
	 If foc<0 Then foc=4 
	 ;adjust contract
	 If negStage=1 And foc=>1 And foc=<6
	  ;browse left
	  If KeyDown(203) Or JoyXDir()=-1 Or MouseDown(2)
	   PlaySound sMenuBrowse : keytim=4
	   range=GetRanger(negPayOff)
	   If range<1000 Then range=1000
	   If foc=1 Then negPayOff=negPayOff-range
	   range=GetRanger(negSalary)
	   If foc=2 Then negSalary=negSalary-range
	   If foc=3 Then negContract=negContract-1
	  EndIf
	  ;browse right
	  If KeyDown(205) Or JoyXDir()=1 Or MouseDown(1)
	   PlaySound sMenuBrowse : keytim=4
	   range=GetRanger(negPayOff)
	   If range<1000 Then range=1000
	   If foc=1 Then negPayOff=negPayOff+range
	   range=GetRanger(negSalary)
	   If foc=2 Then negSalary=negSalary+range
	   If foc=3 Then negContract=negContract+1
	  EndIf
	 EndIf
	 ;submit proposal
	 If foc=4 Or KeyDown(28)
	  If KeyDown(28) Or JoyDown(1) Or MouseDown(1) 
	   PlaySound sMenuGo : keytim=10
	   If negStage=1 ;propose
	    negStage=2 : negTim=0 : foc=4
	    GetVerdict(negChar)
	   EndIf
	   If negStage=3 ;confirm
	    negStage=4 : negTim=0
	    If charFed(negChar)<>fed And charVacant(negChar)=0 
	     charVacant(negChar)=Rnd(1,3) : charOldVacant(negChar)=1
	     If gamProd(slot,3)>0 Then charVacant(negChar)=Rnd(0,1)
	    EndIf
	   EndIf
	  EndIf
	 EndIf
	 ;cancel
	 If foc=0 Or KeyDown(1)
	  If KeyDown(1) Or KeyDown(28) Or JoyDown(1) Or MouseDown(1) Then PlaySound sMenuBack : negStage=5 : negTim=0
	 EndIf
	EndIf
	
	;CHECK LIMITS
	If negPayOff>fedBank(fed) Then negPayOff=fedBank(fed)
	If negPayOff<0 Then negPayOff=0
	If negSalary<0 Then negSalary=0
	If negSalary>20000 Then negSalary=20000 
	If negContract<1 Then negContract=1
	If negContract>48 Then negContract=48   
	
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
 ;reset speech
 For cyc=1 To no_plays
  pSpeaking(cyc)=0
 Next
 ;initiate font
 SetFont font(3)
 If GraphicsWidth()=>1024 Then SetFont font(4)
 g=GetGender(negChar)
 ;------------- INTRODUCTIONS -----------------
 ;0. renewal
 If negStage=0 And negTopic=0
  If negTim>25 And negTim<325
   Speak(2,0,2)
   Outline("Hi, "+charName$(negChar)+". Your contract with us has",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("expired, so we need to talk about your future...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negTim>350 And negTim<650 And negWorth<charWorth(negChar)
   Speak(2,0,1)
   Outline("It seems your value has deteriorated since we last",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("spoke, so i'd like to make the following adjustments:",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negTim>350 And negTim<650 And negWorth=>charWorth(negChar)
   Speak(2,0,3)
   Outline("It seems you've made progress since we last spoke,",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("and we'd like to reflect that with these adjustments:",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negTim>675 Then negStage=1 : negTim=0 : keytim=10
 EndIf
 ;1. sign free agent 
 If negStage=0 And negTopic=1
  If negTim>25 And negTim<325
   Speak(2,0,3)
   Outline("Nice to meet you, "+charName$(negChar)+". I invited you here",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("today to discuss working for "+fedName$(fed)+"...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negTim>350 And negTim<650 And charFed(negChar)=<6
   Speak(2,0,3)
   Outline("I noticed your contract with "+fedName$(charFed(negChar)),rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("has expired, so we'd like to step in with this deal:",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negTim>350 And negTim<650 And charFed(negChar)=>7
   Speak(2,0,3)
   Outline("I notice you're a free agent at the moment,",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("so we'd like to step in with this deal:",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negTim>675 Then negStage=1 : negTim=0 : keytim=10
 EndIf
 ;2. buy out contract
 If negStage=0 And negTopic=2 And negChar<>fedBooker(charFed(negChar))
  If negTim>25 And negTim<325
   Speak(2,0,3)
   Outline("Nice to meet you, "+charName$(negChar)+". I invited you here",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("today to discuss working for "+fedName$(fed)+"...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negTim>350 And negTim<650
   Speak(3,0,1)
   Outline(charName$(negChar)+" is tied to "+fedName$(charFed(negChar)),rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("with a "+charContract(negChar)+" week contract worth $"+GetFigure$(charSalary(negChar))+" per week!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf 
  If negTim>675 And negTim<975
   Speak(3,0,1)
   Outline("It'll cost at least $"+GetFigure$(negBuyOut)+" to buy "+Him$(g),rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("out of that contract, "+charName$(gamChar(slot))+"...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negTim>1000 And negTim<1300
   Speak(2,0,2)
   Outline("OK, "+charName$(pChar(3))+" - i understand the situation!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("With that in mind, we're prepared to offer this deal:",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negTim>1325 Then negStage=1 : negTim=0 : keytim=10
 EndIf
 ;2. approach booker!
 If negStage=0 And negTopic=2 And negChar=fedBooker(charFed(negChar))
  If negTim>25 And negTim<325
   Speak(2,0,3)
   Outline("Nice to meet you, "+charName$(negChar)+". I invited you here",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("today to discuss working for "+fedName$(fed)+"...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negTim>350 And negTim<650
   Speak(3,0,1)
   Outline("I understand that you're very busy at the moment,",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("but we like you to consider this deal:",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf 
  If negTim>675 Then negStage=1 : negTim=0 : keytim=10
 EndIf
 ;don't listen to offer
 If negStage=1 And charNegotiated(negChar)>0
  If charFed(negChar)=<8 Or negChar=fedBooker(charFed(negChar)) Then negVerdict=1 : negStage=2 : negTim=0 : keytim=10
 EndIf
 ;--------------- CONTRACT SETUP --------------------
 If negStage=1 Or negStage=3
  ;initiate
  SetFont font(1)
  If foc=0 Then Speak(2,0,1)
  If foc=>1 And foc=<3 Then Speak(2,0,2)
  If foc=4 Then Speak(2,0,3)
  ;options
  DrawOption(0,150,540,"<<< WITHDRAW <<<","",0,0)
  DrawOption(1,400,510,"Pay-Off","$"+GetFigure$(negPayOff),1,2)
  DrawOption(2,400,540,"Salary","$"+GetFigure$(negSalary)+" per week",1,2)
  DrawOption(3,400,570,"Contract",negContract+" weeks",1,2)
  If negStage=3 Then namer$=">>> CONFIRM >>>" Else namer$=">>> PROPOSE >>>"
  DrawOption(4,650,540,namer$,"",0,0)
  ;stat reminder
  If KeyDown(57) Or JoyDown(2) ;Or MouseDown(2)
   DrawFedProfile(gamFed(slot),-1,-1)
  Else
   DrawProfile(negChar,-1,-1)
  EndIf
 EndIf
 ;------------------ VERDICTS -----------------------------
 If negStage=2 And negTim>5 Then camFoc=1
 ;acceptances
 friend=0
 If charFed(negChar)<>fed And charRealFriend(negChar)>0 And charFed(charRealFriend(negChar))=fed Then friend=1
 If negStage=2 And negVerdict=0 And friend=0
  If negTim>25 And negTim<325
   Speak(1,0,3)
   Outline("OK, i'm happy to sign up for that contract!",rX#(400),rY#(520),0,50,0,150,250,150)
   Outline("Put it in writing and it's a done deal...",rX#(400),rY#(555),0,50,0,150,250,150)
  EndIf
  If negTim>350 Then negStage=3 : negTim=0 : keytim=10
 EndIf
 If negStage=2 And negVerdict=0 And friend=1
  If negTim>25 And negTim<325
   Speak(1,0,3)
   Outline("OK, it'll be great to work with "+charName$(charRealFriend(negChar))+"!",rX#(400),rY#(520),0,50,0,150,250,150)
   Outline("Give me the contract and i'll sign it right now...",rX#(400),rY#(555),0,50,0,150,250,150)
  EndIf
  If negTim>350 Then negStage=3 : negTim=0 : keytim=10
 EndIf
 ;objections
 If negStage=2 And negVerdict=1
  If negTim>25 And negTim<325
   Speak(1,0,1) 
   Outline("We've already talked about this enough for one day!",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("Come back when you've given it some more thought...",rX#(400),rY#(555),50,0,0,250,150,150)
  EndIf
  If negTim>350 Then negStage=5 : go=1
 EndIf
 If negStage=2 And negVerdict=2
  If negTim>5 Then camFoc=3
  If negTim>25 And negTim<325
   Speak(3,0,1) 
   Outline("Sorry to ruin your plans, but "+charName$(negChar)+" is DEAD!",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("I can't believe we dug "+Lower$(His$(g))+" body up for this charade...",rX#(400),rY#(555),50,0,0,250,150,150)
  EndIf
  If negTim>350 Then negStage=5 : go=1
 EndIf
 If negStage=2 And negVerdict=3
  If negTim>25 And negTim<325
   Speak(1,0,3) 
   Outline("I'm flattered by your interest, but i've got enough",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("on my hands trying to run "+fedName$(charFed(negChar))+"!",rX#(400),rY#(555),50,0,0,250,150,150)
  EndIf
  If negTim>350 Then PushLuck(99) : negTim=10 : keytim=10
 EndIf 
 If negStage=2 And negVerdict=4
  If negTim>25 And negTim<325
   Speak(1,0,1) 
   Outline("This is all irrelevant, because there isn't any",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("room for me at "+fedName$(fed)+" anyway!",rX#(400),rY#(555),50,0,0,250,150,150)
  EndIf
  If negTim>350 Then PushLuck(99) : negTim=10 : keytim=10
 EndIf 
 If negStage=2 And negVerdict=5
  If negTim>25 And negTim<325
   Speak(1,0,3) 
   Outline("Sorry, but i can't leave "+fedName$(charFed(negChar)),rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("while the roster is in such bad shape...",rX#(400),rY#(555),50,0,0,250,150,150)
  EndIf
  If negTim>350 Then PushLuck(99) : negTim=10 : keytim=10
 EndIf
 If negStage=2 And negVerdict=6
  If negTim>25 And negTim<325
   Speak(1,0,1) 
   Outline("In case you haven't noticed, we're in competition!",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("I don't want to hear about "+fedName$(fed)+"...",rX#(400),rY#(555),50,0,0,250,150,150)
  EndIf
  If negTim>350 Then PushLuck(99) : negTim=10 : keytim=10
 EndIf
 If negStage=2 And negVerdict=7
  If negTim>25 And negTim<325
   Speak(1,0,1) 
   Outline("I'm flattered by your interest, but i don't consider",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("myself a wrestler! I've got better things to do...",rX#(400),rY#(555),50,0,0,250,150,150)
  EndIf
  If negTim>350 Then PushLuck(99) : negTim=10 : keytim=10
 EndIf
 If negStage=2 And negVerdict=10
  If negTim>5 Then camFoc=3
  If negTim>25 And negTim<325
   Speak(3,0,1) 
   Outline("These negotiations aren't going anywhere until",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("you pay us $"+GetFigure$(negBuyOut)+" for the existing contract!",rX#(400),rY#(555),50,0,0,250,150,150)
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=10
 EndIf 
 If negStage=2 And negVerdict=11
  If negTim>25 And negTim<325
   Speak(1,0,1) 
   Outline("Don't try to seduce me with talk of $"+GetFigure$(negPayOff)+"!",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("$"+GetFigure$(negBuyOut)+" of that is for "+fedName$(charFed(negChar))+"...",rX#(400),rY#(555),50,0,0,250,150,150)
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=10
 EndIf  
 If negStage=2 And negVerdict=12
  If negTim>25 And negTim<325
   Speak(1,0,1) 
   Outline("You expect me to work for NOTHING?! I didn't",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("get into this business to become a slave...",rX#(400),rY#(555),50,0,0,250,150,150)
  EndIf
  If negTim>350 Then PushLuck(99) : negTim=10 : keytim=10
 EndIf
 If negStage=2 And negVerdict=13
  If negTim>25 And negTim<325
   Speak(1,0,1) 
   Outline("If you want to insult me with that kind of salary,",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("you better make up for it with a better pay-off!",rX#(400),rY#(555),50,0,0,250,150,150)
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=10
 EndIf
 If negStage=2 And negVerdict=20
  If negTim>25 And negTim<325
   Speak(1,0,1) 
   Outline("No, i'm not happy with $"+GetFigure$(negSalary)+" per week!",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("We both know that i'm worth more than that...",rX#(400),rY#(555),50,0,0,250,150,150)
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=10
 EndIf
 If negStage=2 And negVerdict=21
  If negTim>25 And negTim<325
   Speak(1,0,1) 
   Outline("No, i can't stay on $"+GetFigure$(negSalary)+" for "+negContract+" weeks!",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("That kind of commitment deserves a better salary...",rX#(400),rY#(555),50,0,0,250,150,150)
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=10
 EndIf
 If negStage=2 And negVerdict=22
  If negTim>25 And negTim<325
   Speak(1,0,1) 
   Outline("What's the point in signing up for "+negContract+" weeks?!",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("If you won't invest time in me, i'll need more money...",rX#(400),rY#(555),50,0,0,250,150,150)
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=10
 EndIf 
 If negStage=2 And negVerdict=23
  If negTim>25 And negTim<325
   Speak(1,0,1) 
   Outline("I'm too busy to become a wrestler for "+negContract+" weeks!",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("I've got more important things to take care of...",rX#(400),rY#(555),50,0,0,250,150,150)
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=10
 EndIf 
 If negStage=2 And negVerdict=30
  If negTim>25 And negTim<325
   Speak(1,0,1) 
   Outline("Remember i'm a champion of "+fedName$(charFed(negChar))+"!",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("I deserve to be paid more than the average wrestler...",rX#(400),rY#(555),50,0,0,250,150,150)
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=10
 EndIf 
 If negStage=2 And negVerdict=31
  If negTim>25 And negTim<325
   Speak(1,0,1) 
   Outline("Everybody knows that "+fedName$(charFed(negChar))+" is better",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("than "+fedName$(fed)+"! Why would i jump ship?",rX#(400),rY#(555),50,0,0,250,150,150)
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=10
 EndIf 
 If negStage=2 And negVerdict=32
  If negTim>25 And negTim<325
   Speak(1,0,1) 
   Outline("I'm too big a star for "+fedName$(fed)+"!",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("I'd be committing career suicide by staying here...",rX#(400),rY#(555),50,0,0,250,150,150)
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=10
 EndIf 
 If negStage=2 And negVerdict=33
  If negTim>25 And negTim<325
   Speak(1,0,1) 
   Outline("I'm concerned by "+fedName$(fed)+"'s reputation!",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("I'd prefer to be in a more respectable environment...",rX#(400),rY#(555),50,0,0,250,150,150)
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=10
 EndIf 
 If negStage=2 And negVerdict=34
  If negTim>25 And negTim<325
   Speak(1,0,1) 
   Outline("I'm not sure "+fedName$(fed)+" is the place for me!",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("I need to be able to express my wild side...",rX#(400),rY#(555),50,0,0,250,150,150)
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=10
 EndIf
 If negStage=2 And negVerdict=40
  If negTim>25 And negTim<325
   Speak(1,0,3) 
   Outline("That is a tempting offer, but i'm perfectly happy",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("at "+fedName$(charFed(negChar))+"! I have no wish to move...",rX#(400),rY#(555),50,0,0,250,150,150)
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=10
 EndIf 
 If negStage=2 And negVerdict=41
  If negTim>25 And negTim<325
   Speak(1,0,1) 
   Outline("Sorry, but i'm really not happy at "+fedName$(fed)+"!",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("It would take more than that to convince me to stay...",rX#(400),rY#(555),50,0,0,250,150,150)
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=10
 EndIf 
 If negStage=2 And negVerdict=42
  If negTim>25 And negTim<325
   Speak(1,0,1) 
   Outline("Sorry, but there's no way i can work in the same",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("company as that asshole, "+charName$(charRealEnemy(negChar))+"!",rX#(400),rY#(555),50,0,0,250,150,150)
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=10
 EndIf 
 If negStage=2 And negVerdict=43
  If negTim>25 And negTim<325
   Speak(1,0,3) 
   Outline("That is a tempting offer, but i wouldn't be happy",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("about leaving my friend, "+charName$(charRealFriend(negChar))+"...",rX#(400),rY#(555),50,0,0,250,150,150)
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=10
 EndIf 
 If negStage=2 And negVerdict=50
  If negTim>25 And negTim<325
   Speak(1,0,1) 
   Outline("I've enjoyed stringing you along, but i wouldn't work",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("for an asshole like you if my life depended on it!",rX#(400),rY#(555),50,0,0,250,150,150)
  EndIf
  If negTim>350 Then PushLuck(99) : negTim=10 : keytim=10
 EndIf  
 ;----------------- ENDINGS -----------------------
 If negStage>3 And negTim>5 Then camFoc=1
 ;successful renewal
 If negStage=4 And negTopic=0
  If negTim>25 And negTim<325
   Speak(1,0,3)
   If charged=0 Then PlaySound sCash : charged=1
   Outline("Good, i'm glad we could come to an arrangement!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("I look forward to the next "+negContract+" weeks...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;successful trade
 If negStage=4 And negTopic=>1
  If negTim>25 And negTim<325
   Speak(1,0,3)
   If charged=0 Then PlaySound sCash : charged=1
   Outline("Great! Here's to my career at "+fedName$(fed)+"!",rX#(400),rY#(520),50,50,50,250,250,250)
   If charVacant(negChar)=0 Then Outline("I can start working for you right away...",rX#(400),rY#(555),50,50,50,250,250,250)
   If charVacant(negChar)=1 Then Outline("I'll be ready to work for you by next week...",rX#(400),rY#(555),50,50,50,250,250,250)
   If charVacant(negChar)=>2 Then Outline("I'll be ready to work for you in "+charVacant(negChar)+" weeks...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;renewal breakdown
 release=0
 If negStage=5 And negTopic=0 And charContract(negChar)=0 And fedSize(7)<optFedLim
  release=1
  If negTim>25 And negTim<325
   Speak(1,0,1)
   Outline("Well, we're obviously not on the same page anymore.",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("I guess i'll have to take my expertise elsewhere...",rX#(400),rY#(555),50,0,0,250,150,150)
  EndIf
 EndIf
 ;trade breakdown
 If negStage=5 And (negTopic=>1 Or release=0)
  If negTim>25 And negTim<325
   Speak(1,0,1)
   Outline("OK, this meeting isn't going anywhere.",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("Let's just forget about it for the time being...",rX#(400),rY#(555),50,0,0,250,150,150)
  EndIf
 EndIf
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
 FreeEntity pShadow(cyc)
Next
;register new contract
If negStage=4
 If charFed(negChar)<>fed 
  Trade(negChar,fed)
  If charVacant(negChar)>0 Then charArrived(negChar)=0
  If charVacant(negChar)=0 Then charArrived(negChar)=1
  charVariable(negChar)=4
 EndIf
 fedBank(fed)=fedBank(fed)-negPayOff
 charSalary(negChar)=negSalary
 charContract(negChar)=negContract
 charWorth(negChar)=negWorth
 charAtt(negChar)=charAtt(negChar)+PursueValue(charAtt(negChar),100,1)
 charHap(negChar)=charHap(negChar)+PursueValue(charHap(negChar),100,0)
 CheckLimits(negChar)
EndIf
;released to school
If negStage=5 And negTopic=0 And charContract(negChar)=0 And fedSize(7)<optFedLim
 Trade(negChar,7)
 charVariable(negChar)=4 
 charSalary(negChar)=0
 charContract(negChar)=0
 charAtt(negChar)=charAtt(negChar)+PursueValue(charAtt(negChar),30,0)
 charHap(negChar)=charHap(negChar)+PursueValue(charHap(negChar),30,0)
 CheckLimits(negChar)
EndIf
;proceed
charNegotiated(negChar)=1
If negStage=5 And negTopic=0 Then fed=gamFed(slot) : screenAgenda=5 : screen=13
If negStage=5 And negTopic>0 Then fed=charFed(negChar) : screenAgenda=5 : screen=13
If negStage=4 Then screen=15
End Function

;-------------------------------------------------------------------
;////////////////// GET CONTRACT VERDICT ///////////////////////////
;-------------------------------------------------------------------
Function GetVerdict(char)
 negVerdict=0
 ;assess payment allowance
 allowance=(negWorth*negContract)-(negSalary*negContract)
 If allowance<0 Then allowance=0
 ;assess pay-off/salary balance
 balance=1 : receive=negPayOff-negBuyOut
 If receive<0 Then receive=0
 If receive+(negSalary*negContract)<negWorth*negContract Then balance=0
 ;assess salary stretch
 stretch=(negWorth/50)*(20-negContract)
 ;assess bribes
 bribe=0
 If receive+(negSalary*negContract)>(negWorth*negContract)+((negWorth*negContract)/2) Then bribe=1
 If charRealFriend(char)>0 And charFed(charRealFriend(char))=fed And charFed(charRealEnemy(char))<>fed Then bribe=1
 ;urgent objections
 If charFed(char)=9 And char<>fedBooker(9) Then negVerdict=2 ;dead!
 If negVerdict=0 
  If gamSchedule(slot,GetDate())=5 And charFed(char)=gamInterProm(slot,GetDate()) Then negVerdict=6 ;inter-prom rivals!
  If gamSchedule(slot,GetDate())=6 And char=gamCourtChar(slot,GetDate()) Then negVerdict=6 ;court rivals!
 EndIf
 If negVerdict=0 And (char=4 Or char=29 Or (char=>205 And char=<207)) Then negVerdict=7 ;not a wrestler!
 If negVerdict=0 And char=fedBooker(charFed(char)) Then negVerdict=3 ;booker too busy
 If negVerdict=0 And charFed(char)<>fed And fedSize(fed)=>optFedLim Then negVerdict=4 ;no room anyway!
 If negVerdict=0 And charFed(char)<>fed And fedSize(charFed(char))=<5 And charFed(char)=<7 Then negVerdict=5 ;can't leave small roster 
 ;pay-off objections
 If negVerdict=0 And negBuyOut>0 And negPayOff<negBuyOut Then negVerdict=10 ;didn't meet buy-out
 If negVerdict=0 And negBuyOut>0 And negPayOff=>negBuyOut And receive<allowance And negSalary=0 Then negVerdict=11 ;swallowed by buy-out
 If negVerdict=0 And negPayOff=0 And negSalary=0 Then negVerdict=12 ;no payment!
 If negVerdict=0 And receive>0 And negSalary<negWorth+stretch And balance=0 Then negVerdict=13 ;pay-off isn't worthwhile
 ;salary objections
 If negVerdict=0 And negContract=<20 And receive=0 And negSalary<negWorth+stretch Then negVerdict=20 ;salary is too low by any means
 If negVerdict=0 And negContract>20 And receive=0 And negSalary<negWorth+stretch Then negVerdict=21 ;salary isn't worthy of long contract
 If negVerdict=0 And negContract=<4 And charFed(char)<>8 And bribe=0 Then negVerdict=22 ;contract is insignificant
 If negVerdict=0 And negContract>8 And charFed(char)=8 And bribe=0 Then negVerdict=23 ;contract is too long for celebrity
 ;status objections
 If charHap(char)=>60 And bribe=0
  If negVerdict=0 And TitleHolder(char,0)>0 Then negVerdict=30 ;champion leverage
  If negVerdict=0 And charFed(char)<>fed And fedPop(fed)<fedPop(charFed(char))-5 And charContract(char)>0 
   negVerdict=31 ;working somewhere better
  EndIf
  If negVerdict=0 And charFed(char)=fed And fedPop(fed)<charPop(char)-5 Then negVerdict=32 ;too big for fed
  style=(110-charTough(char))+(charAtt(char)/2)
  If negVerdict=0 And charFed(char)=<6 And fedRep(fed)<style And fedRep(fed)<70 And fedRep(fed)<fedRep(charFed(char))-5 
   negVerdict=33 ;fed is too hardcore
  EndIf
  If negVerdict=0 And charFed(char)=<6 And fedRep(fed)>style And fedRep(fed)>80 And fedRep(fed)>fedRep(charFed(char))+5 
   negVerdict=34 ;fed is too boring
  EndIf
 EndIf
 ;personal objections
 If bribe=0
  If negVerdict=0 And charFed(char)<>fed And charHap(char)=>90 Then negVerdict=40 ;blissfully happy
  If negVerdict=0 And charFed(char)=fed And charHap(char)<60 Then negVerdict=41 ;too unhappy to renew
  If negVerdict=0 And charFed(char)<>fed And charRealEnemy(char)>0 And charFed(charRealEnemy(char))=fed And charRealEnemy(char)<>gamChar(slot)
   negVerdict=42 ;reluctant to join enemy
  EndIf
  If negVerdict=0 And charRealFriend(char)>0 And charFed(charRealFriend(char))=charFed(char) And charFed(charRealFriend(char))<>fed
   negVerdict=43 ;reluctant to leave friend
  EndIf
 EndIf
 ;hates you!
 If negVerdict=0 And charRealEnemy(char)=gamChar(slot) Then negVerdict=50
End Function

;////////////////////////////////////////////////////////////////////////////
;-------------------------- 57. SELL CHARACTER ------------------------------
;////////////////////////////////////////////////////////////////////////////
Function SellCharacter()
;establish context
Loader("Please Wait","Visiting "+fedName$(fed))
ChannelVolume chTheme,0.5
If negTopic=2
 If charContract(negChar)=0 Then negTopic=0
 If fed=7 And charContract(negChar)>0 And charSalary(negChar)>0 Then negTopic=1
EndIf
negSetting=1 : camFoc=1
If negTopic=3 Then camFoc=2
PrepareMeeting()
;contract value
negBuyOut=0
earner=charSalary(negChar)
If earner<charWorth(negChar) Then earner=charWorth(negChar)
negBuyOut=charContract(negChar)*earner
negBuyOut=RoundOff(negBuyOut,100)
negPayOff=Rnd(negBuyOut/2,negBuyOut)
If negTopic=1 Or negTopic=3 Then negPayOff=negBuyOut
negPayOff=RoundOff(negPayOff,100)
;interest benefits
negChances=Rnd(1,GetValue(negChar)/16)
If negTopic=3 Then negChances=Rnd(1,GetValue(negChar)/8)
If charPop(negChar)>fedPop(fed) Then negChances=negChances+1
If TitleHolder(negChar,0)>0 Then negChances=negChances+1
;interest killers
If charInjured(negChar)>0 Then negChances=negChances-1
If charInjured(negChar)>4 Then negChances=negChances-1
If charAge(negChar)=>optOldAge Then negChances=negChances-1
If charContract(negChar)=>20 And charSalary(negChar)>0 Then negChances=negChances-1
If charContract(negChar)=>40 And charSalary(negChar)>0 Then negChances=negChances-1
If negPayOff>fedBank(fed)/5 Then negChances=negChances-1
If negChances<0 Then negChances=0
;illogical circumstances
If negPayOff=>fedBank(fed)/2 Then negChances=0
If fedSize(fed)=>optFedLim Then negChances=0
If charInjured(negChar)>8 Then negChances=0
If fed=8 And charPop(negChar)<80 Then negChances=0
If fed=9 Then negChances=0
If negTopic=2 And charNegotiated(fedBooker(fed))>0 Then negChances=0
;guaranteed reaction
If negTopic=3 Or (fed=7 And fedSize(fed)<optFedLim) 
 If negChances<1 Then negChances=1 
EndIf
;reset negotiation status
negVerdict=0 : negTim=0 : negStage=0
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
	;If k=ticks Then CaptureWorld
	
	;timers
	keytim=keytim-1
	If keytim<1 Then keytim=0 
	
	;PORTAL
	gotim=gotim+1 : negTim=negTim+1 
	;speed up's
	If KeyDown(1) Or KeyDown(28) Or JoyDown(1) Or MouseDown(1)
	 If negStage<>2 And keytim=0 Then negTim=negTim+50 : keytim=5 ;: PlaySound sMenuBrowse
	EndIf
	;leave
	If negStage=>4 And negTim>350 Then go=1
	
	;CONFIGURATION
	If negStage=2 And keytim=0 
	 ;select option
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=6
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=6
	 If foc<1 Then foc=1
	 If foc>2 Then foc=2
	 ;confirm
	 If KeyDown(28) Or JoyDown(1) Or MouseDown(1)
	  PlaySound sMenuGo : negTim=0 : keytim=10
	  If foc=1 And negTopic=>2 Then negStage=4
	  If foc=2 And negTopic=>2
	   negStage=1 : negChances=negChances-1
	   randy=Rnd(0,2)
	   If randy=0 Then negChances=negChances-1
	   If negChances<0 Then negChances=0
	   adder=Rnd(negPayOff/10,negPayOff/2)
	   negPayOff=negPayOff+adder
	   negPayOff=RoundOff(negPayOff,100)
	   If negPayOff=>fedBank(fed)/2 Then negChances=0
	   negVerdict=Rnd(1,3)
	  EndIf
	  If foc=1 And negTopic=<1 Then negStage=4
	  If foc=2 And negTopic=<1 Then negStage=5
	 EndIf
	 ;cancel
	 If KeyDown(1) And negTopic=<1 Then PlaySound sMenuBack : negStage=5 : negTim=0 : keytim=10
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
 ;reset speech
 For cyc=1 To no_plays
  pSpeaking(cyc)=0
 Next
 ;initiate font
 SetFont font(3)
 If GraphicsWidth()=>1024 Then SetFont font(4)
 g=GetGender(negChar)
 ;INTRODUCTIONS
 ;0. Standard Release
 If negStage=0 And negTopic=0
  If negTim>25 And negTim<325
   Speak(1,0,2)
   Outline(charName$(negChar)+"'s contract with "+fedName$(charFed(negChar)),rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("has expired, so we're looking to release "+Him$(g)+"...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negTim>350 And negTim<650
   Speak(1,0,3)
   Outline("How would you like to give "+Him$(g)+" a spot on your",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("roster over here at "+fedName$(fed)+"?",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negTim>675 Then negStage=1 : negTim=0 : keytim=10
 EndIf
 ;1. Payed Release
 If negStage=0 And negTopic=1
  If negTim>25 And negTim<325
   Speak(1,0,3)
   Outline("Hi, "+charName$(fedBooker(fed))+". We'd like to talk to you about",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("releasing "+charName$(negChar)+" to the independent circuit...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negTim>350 And negTim<650
   Speak(3,0,1)
   Outline("Hold on, "+charName$(gamChar(slot))+"! I've still got "+charContract(negChar)+" weeks",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("left on my "+fedName$(charFed(negChar))+" contract...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negTim>675 And negTim<975
   Speak(3,0,1)
   Outline("At $"+GetFigure(charSalary(negChar))+" per week, you'd have to pay me",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("$"+GetFigure(negPayOff)+" to terminate that agreement!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negTim>1000 And negTim<1300 And negChances>0
   Speak(2,0,3)
   Outline(He$(g)+"'s right, "+charName$(gamChar(slot))+". We can't take "+Him$(g),rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("off your hands until that paperwork is settled...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negTim>1000 And negTim<1300 And negChances=0
   Speak(2,0,1)
   Outline("This is all irrelevant, because there's no room for",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline(charName$(negChar)+" on the "+fedName$(fed)+" roster!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negTim>1325 And negChances>0 Then negStage=2 : negTim=0 : keytim=10
  If negTim>1325 And negChances=0 Then negStage=5 : negTim=0 : keytim=10
 EndIf
 ;2. Regular Sale
 If negStage=0 And negTopic=2
  If negTim>25 And negTim<325
   Speak(1,0,3)
   Outline("Hi, "+charName$(fedBooker(fed))+". I'd like to talk to you about",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("bringing "+charName$(negChar)+" to "+fedName$(fed)+"...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negTim>350 And negTim<650
   Speak(1,0,2)
   Outline(He$(g)+"'s currently tied to "+fedName$(charFed(negChar)),rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("with a "+charContract(negChar)+" week contract at $"+GetFigure$(charSalary(negChar))+" per week...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negTim>675 And negTim<975
   Speak(1,0,3)
   Outline("That contract is worth $"+GetFigure$(negBuyOut)+", but how much would",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("you pay to secure "+charName$(negChar)+"'s talents?",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negTim>1000 Then negStage=1 : negTim=0 : keytim=10
 EndIf
 ;3. Approach
 If negStage=0 And negTopic=3
  If negTim>25 And negTim<325
   Speak(2,0,3)
   Outline("Hi, "+charName$(gamChar(slot))+". I'd like to talk to you about",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("bringing "+charName$(negChar)+" to "+fedName$(fed)+"...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negTim>350 And negTim<650
   Speak(1,0,1)
   Outline(He$(g)+"'s currently tied to "+fedName$(charFed(negChar)),rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("with a "+charContract(negChar)+" week contract at $"+GetFigure$(charSalary(negChar))+" per week...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negTim>675 And negTim<975
   Speak(1,0,2)
   Outline("That contract is worth $"+GetFigure$(negBuyOut)+", so how much",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("would you offer us to release "+charName$(negChar)+"?",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negTim>1000 Then negStage=1 : negTim=0 : keytim=10
 EndIf
 ;REGULAR RESPONSES
 If negStage=1 And negTim>5 Then camFoc=2
 If negStage=1 And negTopic=>2
  If negTim>25 And negTim<325 And negChances=0 And negVerdict=0 And fed=9
   Speak(2,0,1)
   Outline("Sorry, but we only look after dead wrestlers - and",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("i'm not sure "+charName$(negChar)+" is ready to go yet!",rX#(400),rY#(555),50,0,0,250,150,150)
  EndIf
  If negTim>25 And negTim<325 And negChances=0 And negVerdict=0 And charNegotiated(fedBooker(fed))>0 And fed<>9
   Speak(2,0,1)
   Outline("You've already taken up enough of our time!",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("Get on with your show, and let us do the same...",rX#(400),rY#(555),50,0,0,250,150,150)
  EndIf
  If negTim>25 And negTim<325 And negChances=0 And negVerdict=0 And charNegotiated(fedBooker(fed))=0 And fed<>9
   Speak(2,0,3)
   Outline("Thanks for the offer, "+charName$(gamChar(slot))+", but",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("we're not interested in signing "+charName$(negChar)+"...",rX#(400),rY#(555),50,0,0,250,150,150)
  EndIf
  If negTim>25 And negTim<325 And negChances=0 And negVerdict>0 
   Speak(2,0,1)
   Outline("Alright, forget it! "+charName$(negChar)+" hasn't got what it",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("takes to cut it at "+fedName$(fed)+" anyway...",rX#(400),rY#(555),50,0,0,250,150,150)
  EndIf
  If negTim>25 And negTim<325 And negChances>0 And negChances=<2 And negVerdict=0 And negTopic=2 
   Speak(2,0,2)
   Outline("We're not that interested in "+charName$(negChar)+",",rX#(400),rY#(520),0,50,0,150,250,150)
   Outline("but we could offer you $"+GetFigure$(negPayOff)+" for "+Him$(g)+"?",rX#(400),rY#(555),0,50,0,150,250,150)
  EndIf
  If negTim>25 And negTim<325 And negChances>2 And negVerdict=0 And negTopic=2 
   Speak(2,0,3)
   Outline("Yes, i'm sure "+charName$(negChar)+" would fit in here!",rX#(400),rY#(520),0,50,0,150,250,150)
   Outline("Would you accept $"+GetFigure$(negPayOff)+" for "+Him$(g)+"?",rX#(400),rY#(555),0,50,0,150,250,150)
  EndIf
  If negTim>25 And negTim<325 And negChances>0 And negChances=<2 And negVerdict=0 And negTopic=3 
   Speak(2,0,2)
   Outline(charName$(negChar)+" isn't exactly a priority for us,",rX#(400),rY#(520),0,50,0,150,250,150)
   Outline("but we could offer you $"+GetFigure$(negPayOff)+" for "+Him$(g)+"?",rX#(400),rY#(555),0,50,0,150,250,150)
  EndIf
  If negTim>25 And negTim<325 And negChances>2 And negVerdict=0 And negTopic=3 
   Speak(2,0,3)
   Outline("We're very serious about signing "+charName$(negChar)+",",rX#(400),rY#(520),0,50,0,150,250,150)
   Outline("so we'd be happy to pay $"+GetFigure$(negPayOff)+" for "+Him$(g)+"?",rX#(400),rY#(555),0,50,0,150,250,150)
  EndIf
  If negTim>25 And negTim<200 And negChances>0 And negVerdict>0
   Speak(2,0,2)
   If negVerdict=1 Then Outline("Alright... how about $"+GetFigure$(negPayOff)+"?",rX#(400),rY#(537),0,50,0,150,250,150)
   If negVerdict=2 Then Outline("Well... what would you say to $"+GetFigure$(negPayOff)+"?",rX#(400),rY#(537),0,50,0,150,250,150)
   If negVerdict=3 Then Outline("We could be willing to stretch to $"+GetFigure$(negPayOff)+"?",rX#(400),rY#(537),0,50,0,150,250,150)
  EndIf
  If negChances>0 
   If (negVerdict=0 And negTim>300) Or (negVerdict>0 And negTim>225) Then negStage=2 : negTim=0 : keytim=10
  EndIf
  If negChances=0 
   If (negVerdict=0 And negTim>225) Or (negVerdict>0 And negTim>300) Then negStage=5 : negTim=0 : keytim=10
  EndIf
 EndIf
 ;RELEASE RESPONSES
 If negStage=1 And negTopic=0
  If negTim>25 And negTim<325 And negChances=0 And fed=9
   Speak(2,0,1)
   Outline("Sorry, but we only look after dead wrestlers - and",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline("i'm not sure "+charName$(negChar)+" is ready to go yet!",rX#(400),rY#(555),50,0,0,250,150,150)
  EndIf
  If negTim>25 And negTim<325 And negChances=0 And fed<>9
   Speak(2,0,1)
   Outline("Sorry, but i don't think there's a place for",rX#(400),rY#(520),50,0,0,250,150,150)
   Outline(charName$(negChar)+" on the "+fedName$(fed)+" roster...",rX#(400),rY#(555),50,0,0,250,150,150)
  EndIf
  If negTim>25 And negTim<325 And negChances>0 
   Speak(2,0,3)
   Outline("Sure, we'll take "+charName$(negChar)+" off your hands!",rX#(400),rY#(520),0,50,0,150,250,150)
   Outline("Leave "+Him$(g)+" here and we'll discuss terms later...",rX#(400),rY#(555),0,50,0,150,250,150)
  EndIf
  If negTim>350 And negChances>0 Then negStage=2 : negTim=0 : keytim=10
  If negTim>350 And negChances=0 Then negStage=5 : negTim=0 : keytim=10
 EndIf
 ;CONFIRMATION
 If negStage=2
  ;initiate
  SetFont font(1)
  If foc=1 Then Speak(1,0,3)
  If foc=2 Then Speak(1,0,1)
  ;options
  If negTopic=0 Then headerA$="CONFIRM RELEASE" : headerB$="<<< WITHDRAW <<<"
  If negTopic=1 Then headerA$="PAY $"+GetFigure$(negPayOff) : headerB$="<<< WITHDRAW <<<"
  If negTopic=>2 Then headerA$="ACCEPT $"+GetFigure$(negPayOff) : headerB$="REJECT OFFER"
  DrawOption(1,400,520,headerA$,"",0,0)
  DrawOption(2,400,555,headerB$,"",0,0)
  ;stat reminder
  DrawProfile(negChar,-1,-1) 
 EndIf
 ;ENDINGS
 ;confirm success
 If negStage=4 And negTim>10 
  If negTopic=>2 Then camFoc=2 Else camFoc=3
 EndIf
 If negStage=4 And negTim>25 And negTim<325 And negTopic=0
  Speak(3,0,1) : BecomeRealEnemies(negChar,gamChar(slot),0)
  Outline("It's your loss, "+charName$(gamChar(slot))+"! One day,",rX#(400),rY#(520),50,50,50,250,250,250)
  Outline("you'll be begging me to come back...",rX#(400),rY#(555),50,50,50,250,250,250)
 EndIf
 If negStage=4 And negTim>25 And negTim<325 And negTopic=1
  Speak(3,0,1) : BecomeRealEnemies(negChar,gamChar(slot),0)
  Outline("You paid to get rid of me?! Good! Who wants to",rX#(400),rY#(520),50,50,50,250,250,250)
  Outline("work at "+fedName$(gamFed(slot))+" anyway...",rX#(400),rY#(555),50,50,50,250,250,250)
 EndIf
 If negStage=4 And negTim>25 And negTim<325 And negTopic=>2
  Speak(2,0,3) : charNegotiated(negChar)=1
  Outline("Great! Welcome to the show, "+charName$(negChar)+"!",rX#(400),rY#(520),50,50,50,250,250,250)
  Outline("I'm sure you'll enjoy your time with us...",rX#(400),rY#(555),50,50,50,250,250,250)
 EndIf
 ;exchange money
 If negStage=4 And negTim>35 And charged=0 
  PlaySound sCash : charged=1
  If negTopic=1 Then fedBank(charFed(negChar))=fedBank(charFed(negChar))-negPayOff
  If negTopic=>2 
   fedBank(fed)=fedBank(fed)-negPayOff
   fedBank(charFed(negChar))=fedBank(charFed(negChar))+negPayOff
  EndIf
 EndIf
 ;confirm breakdown
 If negStage=5 And negTim>10 Then camFoc=1
 If negStage=5 And negTim>25 And negTim<325
  Speak(1,0,1)
  Outline("OK, this meeting isn't going anywhere.",rX#(400),rY#(520),50,0,0,250,150,150)
  Outline("Let's just forget about it for the time being...",rX#(400),rY#(555),50,0,0,250,150,150)
 EndIf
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
 FreeEntity pShadow(cyc)
Next
;make transition
If negStage=4
 Trade(negChar,fed)
 GetNewContract(negChar)
 charNegotiated(negChar)=1 
 charAtt(negChar)=charAtt(negChar)+PursueValue(charAtt(negChar),100,1)
 charHap(negChar)=charHap(negChar)+PursueValue(charHap(negChar),100,0)
 CheckLimits(negChar)
EndIf
;clock visit
If negTopic=2 Then charNegotiated(fedBooker(fed))=1
;proceed
fed=gamFed(slot)
If negStage=4 Then screen=15 Else screen=14
End Function

;////////////////////////////////////////////////////////////////////////////
;-------------------------- RELATED FUNCTIONS -------------------------------
;////////////////////////////////////////////////////////////////////////////

;GET BEST VALUE CHANGER
Function GetRanger(amount)
 ;negative values
 If amount<0 Then value=-10
 If amount=<-1000 Then value=-100
 If amount=<-10000 Then value=-1000
 If amount=<-100000 Then value=-10000
 If amount=<-1000000 Then value=-50000
 If amount=<-10000000 Then value=-100000
 ;positive values
 If amount=>0 Then value=10
 If amount=>1000 Then value=100
 If amount=>10000 Then value=1000
 If amount=>100000 Then value=10000
 If amount=>1000000 Then value=50000
 If amount=>10000000 Then value=100000
 Return value
End Function

;LOSE CHANCES
Function PushLuck(degree)
 negChances=negChances-degree
 randy=Rnd(0,5)
 If randy=0 Then negChances=0
 If negChances>0 Then negStage=1 Else negStage=5
End Function

;TRADE CHARACTER
Function Trade(char,target)
 source=charFed(char)
 ;find spot in current roster
 spot=0
 For count=1 To fedSize(source)
  If spot=0 And fedRoster(source,count)=char Then spot=count
 Next
 ;remove relationships
 charFriend(char)=0
 charEnemy(char)=0
 charManager(char)=0
 For count=1 To fedSize(source)
  If charFriend(fedRoster(source,count))=char Then charFriend(fedRoster(source,count))=0
  If charEnemy(fedRoster(source,count))=char Then charEnemy(fedRoster(source,count))=0
  If charManager(fedRoster(source,count))=char Then charManager(fedRoster(source,count))=0
 Next
 ;delete from source roster
 For count=spot To fedSize(source)-1
  fedRoster(source,count)=fedRoster(source,count+1)
 Next
 fedSize(source)=fedSize(source)-1
 ;add to target roster
 fedSize(target)=fedSize(target)+1
 fedRoster(target,fedSize(target))=char
 charFed(char)=target
 ;reassign any title belts
 If fedBooker(source)=char And screen=18 Then fedBooker(source)=0
 If fedBooker(source)=char And screen<>18 Then fedBooker(source)=fedRoster(source,Rnd(1,fedSize(source)))
 If fedChampWorld(source)=char Then fedChampWorld(source)=0;fedRoster(source,Rnd(1,fedSize(source)))
 If fedChampInter(source)=char Then fedChampInter(source)=0;fedRoster(source,Rnd(1,fedSize(source)))
 If fedChampTag(source,1)=char Then fedChampTag(source,1)=0;fedRoster(source,Rnd(1,fedSize(source)))
 If fedChampTag(source,2)=char Then fedChampTag(source,1)=0;fedRoster(source,Rnd(1,fedSize(source)))
 ;update shirts to match new fed
 UpdateShirt(char)
 ;assign gimmick to school leavers
 If source=7 And target<>7 And CharBusy(char)=0
  charTheme(char)=Rnd(1,no_themes)
  charThemePitch(char)=DefaultPitch(charTheme(char))
  charLight(char)=Rnd(5,no_lights)
 EndIf
 ;remove gimmick for unemployed
 If source<>7 And target=7 Then charTheme(char)=0 : charThemePitch(char)=0 : charLight(char)=0
End Function

;UPDATE SHIRT TO MATCH NEW FED
Function UpdateShirt(char)
 If charFed(char)=>1 And charFed(char)=<6
  For coz=1 To 3
   If charBody(char,coz)=>65 And charBody(char,coz)=<70 Then charBody(char,coz)=64+charFed(char)
  Next
 EndIf
End Function

;GENERATE NEW CONTRACT
Function GetNewContract(char)
 ;get worth (salary)
 negWorth=GetWorth(char)
 If TitleHolder(char,1) Or char=fedBooker(charFed(char)) Then negWorth=negWorth+(negWorth/4)
 If TitleHolder(char,2) Or TitleHolder(char,3) Then negWorth=negWorth+(negWorth/6)  
 charSalary(char)=Rnd(negWorth,negWorth+(negWorth/5))
 charSalary(char)=RoundOff(charSalary(char),100)
 charWorth(char)=negWorth
 ;generate contract
 charContract(char)=Rnd(5,40)
 If char=fedBooker(charFed(char)) Then charContract(char)=Rnd(20,50)
 If charFed(char)=8 Then charContract(char)=0
 If (charFed(char)=7 Or charFed(char)=9) And char<>fedBooker(charFed(char))
  charSalary(char)=0
  charContract(char)=0
 EndIf
End Function

;CALCULATE CHARACTER VALUE (out of 700)
Function GetValue(char)
 ;drawing power
 valPop=charPop(char)-25
 If valPop<0 Then valPop=0
 valPop=valPop*5
 ;strength
 valStr=charStr(char)-25
 If valStr<0 Then valStr=0
 ;skill
 valSkl=charSkl(char)-25
 If valSkl<0 Then valSkl=0
 ;agility
 valAgl=charAgl(char)-25
 If valAgl<0 Then valAgl=0
 ;stamina
 valStam=charStam(char)-25
 If valStam<0 Then valStam=0
 ;toughness
 valTough=charTough(char)-25
 If valTough<0 Then valTough=0
 ;summarize
 value=valPop+valStr+valSkl+valAgl+valStam+valTough
 value=value/7
 If value>99 Then value=99
 If value<25 Then value=25
 Return value
End Function

;CALCULATE CHARACTER WORTH
Function GetWorth(char)
 worther=GetValue(char)-20
 value=worther*worther
 If charFed(char)=7 Then value=value-(value/3)
 If charFed(char)=8 Then value=value+(value/2)
 Return value
End Function