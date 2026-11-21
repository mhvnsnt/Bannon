;//////////////////////////////////////////////////////////////////////////////
;--------------------------- POPCORN: NEGOTIATIONS ----------------------------
;//////////////////////////////////////////////////////////////////////////////

;---------------------------------------------------------
;///////////////// RISK NEGOTIATIONS /////////////////////
;---------------------------------------------------------
Function RiskNegotiations()
 ;STUDIO NEGOTIATIONS
 ;studio renewal
 fed=0
 If charContract(gamCrew(slot,1))=0 And gamStudio(slot)<>5 And fedSize(5)<fedLimit Then fed=gamStudio(slot)
 ;studio offers
 If fed=0 And (CountProjects()>0 Or CountScenes(2)=>5)
  worther=(charPop(gamCrew(slot,1))+charRep(gamCrew(slot,1)))/2
  chance=(100-worther)/3
  If charContract(gamCrew(slot,1))>0 And chance<charContract(gamCrew(slot,1))*5
   chance=charContract(gamCrew(slot,1))*5
  EndIf
  If chance<5 Then chance=5
  If KeyDown(46) Then chance=0 ;cheat!!!
  randy=Rnd(0,chance)
  If randy=<1 ;find ideal label
   its=0
   Repeat
    fed=Rnd(1,4) : satisfied=1
    If fedSize(fed)+CountCrew()=>fedLimit Then satisfied=0
    If fed=gamStudio(slot) Then satisfied=0
    its=its+1
    If its>1000 Then fed=0 : satisfied=1
   Until satisfied=1
  EndIf
 EndIf
 ;proceed
 If fed>0 And fedOwner(fed)>0 Then negTopic=1 : negChar=fedOwner(fed) : screen=22 : Negotiations()
 ;CONTRACT RENEWALS
 fed=gamStudio(slot)
 Repeat
  negTopic=0
  For count=1 To CountCrew()
   negChar=gamCrew(slot,count)
   If charContract(negChar)=0 And negChar<>gamCrew(slot,1) Then negTopic=2 : screen=22 : Negotiations() 
  Next
 Until negTopic=0
 ;COLLABORATION OFFER
 chance=(100-charPop(gamCrew(slot,1)))+(100-charRep(gamCrew(slot,1)))
 chance=chance/3
 If chance<10 Then chance=10
 randy=Rnd(0,chance)
 If randy=0 And CountCrew()<8 And fedSize(gamStudio(slot))<fedLimit And gamStudio(slot)=<4 And gamBank(slot)>100000 And projState(slot,gamProject(slot))=1
  its=0
  Repeat
   negChar=Rnd(1,no_chars) : satisfied=1
   If charStudio(negChar)<>gamStudio(slot) And charContract(negChar)>0 Then satisfied=0
   If CrewMember(negChar,0) Or charStudio(negChar)=>5 Then satisfied=0
   If fedOwner(charStudio(negChar))=negChar Then satisfied=0 
   its=its+1
   If its>1000 Then negChar=0 : satisfied=1
  Until satisfied=1
  If negChar>0 Then negTopic=3 : screen=22 : Negotiations()
 EndIf
End Function

;------------------------------------------------------------------------------
;////////////////////// 22. CONTRACT NEGOTIATIONS /////////////////////////////
;------------------------------------------------------------------------------
Function Negotiations()
;get setting
Loader("Please Wait","Meeting "+charName$(negChar))
ChannelVolume chTheme,0.5
negSetting=1
If negTopic=2 Then camFoc=1 Else camFoc=2
fed=charStudio(negChar)
PrepareMeeting()
;determine worth
If negTopic=1 Then worther=charPop(gamCrew(slot,1))-20
If negTopic=>2 Then worther=GetValue(negChar)-20
If worther<20 Then worther=20
negWorth=(worther*worther)*(worther/10)
If negTopic=1 ;magnified for producer
 negWorth=negWorth*4
 If gamStudio(slot)=<4 And negWorth>gamWorth(slot)+(gamWorth(slot)/3) Then negWorth=gamWorth(slot)+(gamWorth(slot)/4)
EndIf
If fed=5 Or gamStudio(slot)=5 Then negWorth=negWorth/2
negWorth=RoundOff(negWorth,100)
;buy-out?
negBuyout=0
If negTopic=2 And fed<>gamStudio(slot) And charContract(negChar)>0 And fed=<4
 negBuyout=(negWorth*charContract(negChar))*2
 negBuyout=RoundOff(negBuyout,100)
EndIf
;initial contract
negChances=Rnd(0,charAtt(negChar)/8)
negContract=28 : negPayOff=0
negSalary=0 : negRoyals=0
If negTopic=1 ;studio deal
 negChances=negChances-1 
 negPayOff=negWorth*negContract
 If fed<>2 Then negPayOff=negPayOff-(negPayOff/4)
 negPayOff=RoundOff(negPayOff,1000)
 negSalary=negWorth 
 If fed<>3 Then negSalary=negSalary-(negSalary/4)
 If fed=1 Then negRoyals=(charPop(gamCrew(slot,1))-40)/3
EndIf
If negTopic=2 And CrewMember(negChar,slot) ;renewal
 negSalary=charSalary(negChar)
 negPayOff=charSalary(negChar)*negContract 
 negRoyals=charRoyals(negChar)
EndIf
If negTopic=3 ;collaboration
 negContract=8
 negSalary=negWorth+(negWorth/4)
 negPayOff=negWorth*negContract 
 negPayOff=negPayOff+(negPayOff/4)
 negRoyals=(charPop(negChar)-40)/3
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
	
	;PORTAL
    keytim=keytim-1
	If keytim<1 Then keytim=0 
    gotim=gotim+1 : negTim=negTim+1 
    ;speed-ups
	If KeyDown(1) Or MouseDown(1)
	 If negStage<>1 And negStage<>3 And keytim=0 Then negTim=negTim+50 : keytim=5 ;: PlaySound sMenuBrowse
	EndIf
	If negStage=>4 And negTim>350 Then go=1
	
	;CONFIGURE CONTRACT
	If gotim>20 And keytim=0 And (negStage=1 Or negStage=3)
	 ;browse left
	 If MouseDown(2) And foc=<4 And negStage=1
	  PlaySound sMenuBrowse
	  range=GetRanger(negPayOff)
	  If range<1000 Then range=1000
	  If foc=1 Then negPayOff=negPayOff-range : keytim=2
	  range=GetRanger(negSalary)
	  If foc=2 Then negSalary=negSalary-range : keytim=3
	  If foc=3 Then negRoyals=negRoyals-1 : keytim=3
	  If foc=4 Then negContract=negContract-1 : keytim=3
	 EndIf
	 ;browse right
	 If MouseDown(1) And foc=<4 And negStage=1
	  PlaySound sMenuBrowse
	  range=GetRanger(negPayOff)
	  If range<1000 Then range=1000
	  If foc=1 Then negPayOff=negPayOff+range : keytim=2
	  range=GetRanger(negSalary)
	  If foc=2 Then negSalary=negSalary+range : keytim=3
	  If foc=3 Then negRoyals=negRoyals+1 : keytim=3
	  If foc=4 Then negContract=negContract+1 : keytim=3
	 EndIf
	 ;submit proposal
	 If MouseDown(1) And foc=5
	  PlaySound sMenuGo : keytim=10
	  If negStage=1 
	   negStage=2 : negTim=0 : foc=1
	   If negTopic=1 Then GetVerdict(gamCrew(slot,1))
	   If negTopic=>2 Then GetVerdict(negChar)
	  EndIf
	  If negStage=3 Then negStage=4 : negTim=0
	 EndIf
	 ;quit
	 If KeyDown(1) Or (MouseDown(1) And foc=6) 
	  PlaySound sMenuBack : negStage=5 : negTim=0
	 EndIf
	EndIf
	;contract limit
	If negTopic=>2 And negPayOff>gamBank(slot) Then negPayOff=gamBank(slot)
	If negPayOff<0 Then negPayOff=0    
	If negTopic=>2 And negSalary>gamBank(slot) Then negSalary=gamBank(slot)
	If negSalary<0 Then negSalary=0  
	If negRoyals<0 Then negRoyals=0
	limit=100
	If negTopic=>2
	 For count=2 To 8
	  If gamCrew(slot,count)>0 Then limit=limit-charRoyals(gamCrew(slot,count))
	 Next
	EndIf
	If negRoyals>limit Then negRoyals=limit 
	If negContract<1 Then negContract=1
	If negContract>50 Then negContract=50   
	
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
 g=GetGender(negChar)
 ;--------- INTRODUCTIONS -----------------
 ;1A. Offer from new studio
 If negStage=0 And negTopic=1 And gamStudio(slot)<>fed
  If negTim>25 And negTim<325
   Speak(2,3)
   Outline("Hi, "+charName$(gamCrew(slot,1))+". We invited you here today",x,y,50,50,50,250,250,250)
   Outline("to discuss bringing your work to "+fedName$(fed)+"...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negTim>350 And negTim<650
   Speak(2,2)
   Outline("We think you'd be a great asset to the studio, so we're",x,y,50,50,50,250,250,250)
   Outline("prepared to offer you this deal to make it happen:",x,y+35,50,50,50,250,250,250)
  EndIf
  If negTim>675 Then negStage=1 : negTim=0 : keytim=10
 EndIf
 ;1B. Renew with existing studio
 If negStage=0 And negTopic=1 And gamStudio(slot)=fed
  If negTim>25 And negTim<325
   Speak(2,3)
   Outline("Hi, "+charName$(gamCrew(slot,1))+". Your contract with "+fedName$(fed),x,y,50,50,50,250,250,250)
   Outline("has expired, so we need to discuss your future...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negTim>350 And negTim<650
   Speak(2,2)
   Outline("We're prepared to keep you on with this deal:",x,y+17,50,50,50,250,250,250)
  EndIf
  If negTim>675 Then negStage=1 : negTim=0 : keytim=10
 EndIf
 ;2A. Sign up new crew member
 If negStage=0 And negTopic=2 And (CrewMember(negChar,slot)=0 Or charContract(negChar)>1)
  If negTim>25 And negTim<325
   Speak(1,3)
   Outline("Hi, "+charName$(negChar)+". I wanted to meet with you today",x,y,50,50,50,250,250,250)
   Outline("to discuss bringing you on board for my latest movie...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negTim>350 And negTim<650
   Speak(1,2)
   Outline("I think you'd make a great addition to the project, so",x,y,50,50,50,250,250,250)
   Outline("i'm prepared to offer you this deal to make it happen:",x,y+35,50,50,50,250,250,250)
  EndIf
  If negTim>675 Then negStage=1 : negTim=0 : keytim=10
 EndIf
 ;2B. Renew existing crew member
 If negStage=0 And negTopic=2 And CrewMember(negChar,slot) And charContract(negChar)=<1
  If negTim>25 And negTim<325
   Speak(1,3)
   Outline("Hi, "+charName$(negChar)+". Your contract with me has",x,y,50,50,50,250,250,250)
   Outline("expired, so we need to talk about your future...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negTim>350 And negTim<650
   Speak(1,2)
   Outline("I'm prepared to keep you on with this deal:",x,y+17,50,50,50,250,250,250)
  EndIf
  If negTim>675 Then negStage=1 : negTim=0 : keytim=10
 EndIf
 ;3. Collaboration offer
 If negStage=0 And negTopic=3 
  If negTim>25 And negTim<325
   Speak(2,3)
   Outline("Hi, "+charName$(gamCrew(slot,1))+". I've been following your work for",x,y,50,50,50,250,250,250)
   Outline("some time now, and i'm intrigued by your latest project!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negTim>350 And negTim<650
   Speak(2,2)
   Outline("I'd love to come on board and contribute my expertise?",x,y,50,50,50,250,250,250)
   Outline("These little details are all i'd ask in return:",x,y+35,50,50,50,250,250,250)
  EndIf
  If negTim>675 Then negStage=1 : negTim=0 : keytim=10
 EndIf
 ;--------------- CONTRACT SETUP --------------------
 If negStage=1 Or negStage=3
  SetFont font(1)
  x=400 : y=480
  If foc=<4 Then Speak(1,2)
  If foc=5 Then Speak(1,3)
  If foc=6 Then Speak(1,1)
  Color 0,0,0 : Rect 0,y-30,800,300,1
  DrawOption(1,x,y,"Pay-Off","$"+GetFigure$(negPayOff),1,2)
  If negTopic=1 Then namer$="Budget" Else namer$="Salary"
  DrawOption(2,x,y+30,namer$,"$"+GetFigure$(negSalary)+" per week",1,2)
  DrawOption(3,x,y+60,"Royalties",negRoyals+"%",1,2)
  DrawOption(4,x,y+90,"Contract",negContract+" weeks",1,2)
  If negStage=3 Then namer$=">>> CONFIRM >>>" Else namer$=">>> PROPOSE >>>"
  DrawOption(5,x+215,y+45,namer$,"",0,2)
  DrawOption(6,x-215,y+45,"<<< WITHDRAW <<<","",0,2)
  ;stat reminder
  If negTopic=1 Then DrawProfile(gamCrew(slot,1),-1,-1,1)
  If negTopic=>2 Then DrawProfile(negChar,-1,-1,1) 
 EndIf
 ;------------------ 1. STUDIO VERDICTS --------------------------------
 If negTopic=1
  If negStage=2 And negTim>5 Then camFoc=2
  ;acceptances
  If negStage=2 And negVerdict=0
   If negTim>25 And negTim<325
    Speak(2,3)
    Outline("OK, i'm happy to draw up that contract for you!",x,y,0,50,0,150,250,150)
    Outline("Just confirm the details and it's a done deal...",x,y+35,0,50,0,150,250,150)
   EndIf
   If negTim>350 Then negStage=3 : negTim=0 : keytim=10
  EndIf
  ;objections
  If negStage=2 And negVerdict=10
   If negTim>25 And negTim<325
    Speak(2,1) 
    Outline("No, we can't stretch to $"+GetFigure$(negPayOff)+" for "+negContract+" weeks.",x,y,50,0,0,250,150,150)
    Outline("It wouldn't be a sound investment for the studio...",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(1) : negTim=10 : keytim=10
  EndIf
  If negStage=2 And negVerdict=11
   If negTim>25 And negTim<325
    Speak(2,1) 
    Outline("No, we can't stretch to $"+GetFigure$(negSalary)+" per week.",x,y,50,0,0,250,150,150)
    Outline("Your work doesn't warrant that kind of budget...",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(1) : negTim=10 : keytim=10
  EndIf
  If negStage=2 And negVerdict=12
   If negTim>25 And negTim<325
    Speak(2,1) 
    Outline("No, we can't offer you "+negRoyals+"% of the royalties.",x,y,50,0,0,250,150,150)
    Outline("Your input isn't that valuable to the studio...",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(1) : negTim=10 : keytim=10
  EndIf
  If negStage=2 And negVerdict=13
   If negTim>25 And negTim<325
    Speak(2,1) 
    Outline(negContract+" weeks? We can't invest in that little time!",x,y,50,0,0,250,150,150)
    Outline("We wouldn't be able to get anything done...",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(1) : negTim=10 : keytim=10
  EndIf
   If negStage=2 And negVerdict=14
   If negTim>25 And negTim<325
    Speak(2,1) 
    Outline("If it takes you "+negContract+" weeks to deliver a project",x,y,50,0,0,250,150,150)
    Outline("i'm not sure you should be working at this studio!",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(1) : negTim=10 : keytim=10
  EndIf
 EndIf
 ;------------------ 2/3. CHARACTER VERDICTS --------------------------------
 If negTopic=>2
  If negStage=2 And negTim>5
   camFoc=2
   If (negVerdict=1 Or negVerdict=10) And no_plays=3 Then camFoc=3
  EndIf
  ;acceptances
  If negStage=2 And negVerdict=0
   If negTim>25 And negTim<325 And CrewMember(charFriend(negChar),slot)=0
    Speak(2,3)
    Outline("OK, i'm happy to sign up for that deal!",x,y,0,50,0,150,250,150)
    Outline("Give me the contract and i'll sign it right now...",x,y+35,0,50,0,150,250,150)
   EndIf
   If negTim>25 And negTim<325 And CrewMember(charFriend(negChar),slot)
    Speak(2,3)
    If charFriend(negChar)=gamCrew(slot,1) Then Outline("OK, it would be honour to work with you, my friend!",x,y,0,50,0,150,250,150)
    If charFriend(negChar)<>gamCrew(slot,1) Then Outline("OK, if "+charName$(charFriend(negChar))+ " is on board then so am i!",x,y,0,50,0,150,250,150)
    Outline("Give me the contract and i'll sign it right now...",x,y+35,0,50,0,150,250,150)
   EndIf
   If negTim>350 Then negStage=3 : negTim=0 : keytim=10
  EndIf
  ;urgent objections
  If negStage=2 And negVerdict=1
   If negTim>25 And negTim<325
    Speak(3,1)
    Outline("Sorry to ruin your plans, but "+charName$(negChar)+" is DEAD!!!",x,y,50,0,0,250,150,150)
    Outline("I can't believe we dug up "+Lower$(His$(g))+" body for this charade...",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(99) : negTim=10 : keytim=10
  EndIf
  If negStage=2 And negVerdict=2
   If negTim>25 And negTim<325
    Speak(2,2)
    Outline("I'm flattered by your interest, but i'm far too busy",x,y,50,0,0,250,150,150)
    Outline("running "+fedName$(fed)+" to work on your project!",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(99) : negTim=10 : keytim=10
  EndIf
  If negStage=2 And negVerdict=3
   If negTim>25 And negTim<325
    Speak(2,3)
    Outline("I'm flattered that you think i'm worth signing twice,",x,y,50,0,0,250,150,150)
    Outline("but i can assure you that one contract is enough!",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(99) : negTim=10 : keytim=10
  EndIf
  If negStage=2 And negVerdict=4
   If negTim>25 And negTim<325
    Speak(2,2)
    Outline("Thanks for the offer, but i think you'll find",x,y,50,0,0,250,150,150)
    Outline("that i'm already committed to another project!",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(99) : negTim=10 : keytim=10
  EndIf
  If negStage=2 And negVerdict=5
   If negTim>25 And negTim<325
    Speak(2,1)
    Outline("I'm not leaving "+fedName$(fed)+" to slum it",x,y,50,0,0,250,150,150)
    Outline("on the independent circuit! That's behind me now...",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(99) : negTim=10 : keytim=10
  EndIf
  If negStage=2 And negVerdict=6
   If negTim>25 And negTim<325
    Speak(2,3)
    Outline("I can't leave "+fedName$(fed)+" right now.",x,y,50,0,0,250,150,150)
    Outline("I'm one of the few people keeping the company afloat!",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(99) : negTim=10 : keytim=10
  EndIf
  If negStage=2 And negVerdict=7
   If negTim>25 And negTim<325
    Speak(2,1)
    Outline("There's no room for me at "+fedName$(gamStudio(slot))+"!",x,y,50,0,0,250,150,150)
    Outline("Don't go making promises you can't keep...",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(99) : negTim=10 : keytim=10
  EndIf
  If negStage=2 And negVerdict=8
   If negTim>25 And negTim<325
    Speak(2,1)
    Outline("What 'project' are you talking about?! The movie",x,y,50,0,0,250,150,150)
    Outline("you're working on has already been released!",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(99) : negTim=10 : keytim=10
  EndIf
  ;standard objections
  If negStage=2 And negVerdict=10
   If negTim>25 And negTim<325
    Speak(3,1)
    Outline(charName$(negChar)+" is already serving a "+charContract(negChar)+" week contract!",x,y,50,0,0,250,150,150)
    Outline("We'd need $"+GetFigure$(negBuyout)+" to even consider releasing "+Him$(g)+"...",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(1) : negTim=10 : keytim=10
  EndIf
  If negStage=2 And negVerdict=11
   If negTim>25 And negTim<325
    Speak(2,1)
    payer=negWorth*negContract
    payer=payer+(payer/5)
    Outline("That $"+GetFigure$(negBuyout)+" is for "+fedName$(fed)+". I'd need",x,y,50,0,0,250,150,150)
    Outline("$"+GetFigure$(payer)+" on top of that to sign on for "+negContract+" weeks...",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(1) : negTim=10 : keytim=10
  EndIf
  If negStage=2 And negVerdict=12
   If negTim>25 And negTim<325
    Speak(2,1)
    payer=negWorth*negContract
    payer=payer+(payer/5)
    Outline("I'm supposed to sign on for "+negContract+" weeks in blind faith?",x,y,50,0,0,250,150,150)
    Outline("That kind of time is worth $"+GetFigure$(payer)+" in my world!",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(1) : negTim=10 : keytim=10
  EndIf
  If negStage=2 And negVerdict=13
   If negTim>25 And negTim<325
    Speak(2,1)
    payer=negWorth*negContract
    payer=payer+(payer/5)
    Outline("No, i'm not happy with $"+GetFigure$(negPayOff)+" for "+negContract+" weeks.",x,y,50,0,0,250,150,150)
    Outline("I'd need $"+GetFigure$(payer)+" to sign on for that kind of time...",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(1) : negTim=10 : keytim=10
  EndIf
  If negStage=2 And negVerdict=14
   If negTim>25 And negTim<325
    Speak(2,1)
    payer=negWorth+(negWorth/5)
    Outline("I don't get any money to see me through each week?!",x,y,50,0,0,250,150,150)
    Outline("I'd need $"+GetFigure$(payer)+" to cover my expenses...",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(1) : negTim=10 : keytim=10
  EndIf
  If negStage=2 And negVerdict=15
   If negTim>25 And negTim<325
    Speak(2,1)
    payer=negWorth+(negWorth/5)
    Outline("No, i'm not happy with $"+GetFigure$(negSalary)+" per week.",x,y,50,0,0,250,150,150)
    Outline("I'd need $"+GetFigure$(payer)+" to cover my expenses...",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(1) : negTim=10 : keytim=10
  EndIf
  If negStage=2 And negVerdict=16
   If negTim>25 And negTim<325
    Speak(2,1)
    Outline("I'd like to see some of the royalties! Otherwise",x,y,50,0,0,250,150,150)
    Outline("it would be hard to get excited about the project...",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(1) : negTim=10 : keytim=10
  EndIf
  If negStage=2 And negVerdict=17
   If negTim>25 And negTim<325
    Speak(2,1)
    Outline("No, i'm not happy with "+GetFigure$(negRoyals)+"% of the royalties.",x,y,50,0,0,250,150,150)
    Outline("I think i deserve a substantial taste of the profits...",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(1) : negTim=10 : keytim=10
  EndIf
  If negStage=2 And negVerdict=18
   If negTim>25 And negTim<325
    Speak(2,1)
    Outline("I'm not sure it's worth signing on for just "+negContract+" weeks!",x,y,50,0,0,250,150,150)
    Outline("I'd barely have a chance to make an impact...",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(1) : negTim=10 : keytim=10
  EndIf
  If negStage=2 And negVerdict=19
   If negTim>25 And negTim<325
    Speak(2,1)
    Outline("I'm not sure i can commit to your project for "+negContract+" weeks.",x,y,50,0,0,250,150,150)
    Outline("I've got a lot of other business to take care of...",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(1) : negTim=10 : keytim=10
  EndIf
  ;personal objections
  If negStage=2 And negVerdict=30
   If negTim>25 And negTim<325
    Speak(2,1)
    Outline("I've enjoyed stringing you along, but there's no way",x,y,50,0,0,250,150,150)
    Outline("that i could ever work for an asshole like you!",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(99) : negTim=10 : keytim=10
  EndIf
  If negStage=2 And negVerdict=31
   If negTim>25 And negTim<325
    Speak(2,1)
    Outline("That is a tempting offer, but i can't see myself",x,y,50,0,0,250,150,150)
    Outline("working with an asshole like "+charName$(charEnemy(negChar))+"!",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(1) : negTim=10 : keytim=10
  EndIf
  If negStage=2 And negVerdict=32
   If negTim>25 And negTim<325
    Speak(2,1)
    Outline("That is a tempting offer, but i feel i'm too big a",x,y,50,0,0,250,150,150)
    Outline("star to work with a lesser known producer like you...",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(1) : negTim=10 : keytim=10
  EndIf
  If negStage=2 And negVerdict=33
   If negTim>25 And negTim<325
    Speak(2,1)
    Outline("That is a tempting offer, but i fear my reputation",x,y,50,0,0,250,150,150)
    Outline("will suffer in the hands of a producer like you...",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(1) : negTim=10 : keytim=10
  EndIf
  If negStage=2 And negVerdict=50
   If negTim>25 And negTim<325
    Speak(2,1)
    Outline("That is a tempting offer, but i'm not sure the script",x,y,50,0,0,250,150,150)
    Outline("is sophisticated enough for my acting talents...",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(1) : negTim=10 : keytim=10
  EndIf
  If negStage=2 And negVerdict=51
   If negTim>25 And negTim<325
    Speak(2,1)
    Outline("That is a tempting offer, but i don't think the",x,y,50,0,0,250,150,150)
    Outline("script is entertaining enough for me to work with...",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(1) : negTim=10 : keytim=10
  EndIf
  If negStage=2 And negVerdict=52
   If negTim>25 And negTim<325
    Speak(2,3)
    Outline("That is a tempting offer, but i'm happy with my career",x,y,50,0,0,250,150,150)
    Outline("as it is! I'm in no hurry to work on another project...",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(1) : negTim=10 : keytim=10
  EndIf
  If negStage=2 And negVerdict=53
   If negTim>25 And negTim<325
    Speak(2,1)
    Outline("To be honest, i really haven't enjoyed working for you!",x,y,50,0,0,250,150,150)
    Outline("It would take a lot to convince me to stay...",x,y+35,50,0,0,250,150,150)
   EndIf
   If negTim>350 Then PushLuck(1) : negTim=10 : keytim=10
  EndIf
 EndIf
 ;----------------- ENDINGS -----------------------
 If negStage>3 And negTim>5 Then camFoc=2
 ;successful
 If negStage=4 And negTim>25 And negTim<325
  Speak(2,3)
  If charged=0 Then PlaySound sCash : charged=1
  Outline("Good, i'm glad we could come to an arrangement!",x,y,50,50,50,250,250,250)
  Outline("I look forward to the next "+negContract+" weeks...",x,y+35,50,50,50,250,250,250)
 EndIf
 ;standard breakdown
 If negStage=5 And negTim>25 And negTim<325
  Speak(2,1)
  Outline("OK, this meeting isn't going anywhere.",x,y,50,0,0,250,150,150)
  Outline("Let's just forget about it for the time being...",x,y+35,50,0,0,250,150,150)
 EndIf
 ;studio renewal breakdown
 If negStage=5 And negTim>25 And negTim<325 And negTopic=1 And gamStudio(slot)=fed
  Speak(2,1)
  Outline("Look, this isn't going anywhere - so i'm afraid we'll",x,y,50,0,0,250,150,150)
  Outline("have to part ways. Good luck finding work elsewhere...",x,y+35,50,0,0,250,150,150)
 EndIf
 ;member renewal breakdown
 If negStage=5 And negTim>25 And negTim<325 And negTopic=2 And CrewMember(negChar,slot) And charContract(negChar)=0
  Speak(2,1)
  Outline("We're obviously not on the same page in this business.",x,y,50,0,0,250,150,150)
  Outline("Let's just go our separate ways for the time being...",x,y+35,50,0,0,250,150,150)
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
Next
;execute studio transfer
If negTopic=1 And negStage=4 And negVerdict=0
 If gamStudio(slot)<>fed 
  For count=1 To CountCrew()
   If fedSize(fed)<fedLimit Then Trade(gamCrew(slot,count),fed)
   If fedSize(fed)=>fedLimit Then gamCrew(slot,count)=0
  Next
  gamStudio(slot)=fed 
  ResetSchedule(GetDate(),1)  
 EndIf
 gamBank(slot)=gamBank(slot)+negPayOff
 charSalary(gamCrew(slot,1))=negSalary
 charRoyals(gamCrew(slot,1))=negRoyals
 charContract(gamCrew(slot,1))=negContract
 gamWorth(slot)=negWorth
 If charHap(gamCrew(slot,1))<50 Then charHap(gamCrew(slot,1))=50 
 charHap(gamCrew(slot,1))=charHap(gamCrew(slot,1))+PursueValue(charHap(gamCrew(slot,1)),100,0)
 gamDelivered(slot)=0
EndIf 
;dismissed from label
If negTopic=1 And negStage=5 And gamStudio(slot)=fed
 Trade(gamCrew(slot,1),5)
 For count=2 To 8
  gamCrew(slot,count)=0
 Next
 gamStudio(slot)=5
 charSalary(gamCrew(slot,1))=1000
 charRoyals(gamCrew(slot,1))=10
 charContract(gamCrew(slot,1))=0
 charHap(gamCrew(slot,1))=charHap(gamCrew(slot,1))+PursueValue(charHap(gamCrew(slot,1)),0,0)
 ResetSchedule(GetDate(),1)
 gamDelivered(slot)=0 
EndIf
;execute character transfer
If negTopic=>2 And negStage=4 And negVerdict=0
 If charStudio(negChar)<>gamStudio(slot) Then Trade(negChar,gamStudio(slot))
 If CrewMember(negChar,slot)=0
  For count=1 To 8
   If gamCrew(slot,count)=0 Then gamCrew(slot,count)=negChar : Exit
  Next
  charVariable(negChar,slot)=5
  charWorked(negChar)=1
 EndIf
 gamBank(slot)=gamBank(slot)-negPayOff
 charSalary(negChar)=negSalary
 charRoyals(negChar)=negRoyals
 charContract(negChar)=negContract
 If charHap(negChar)<50 Then charHap(negChar)=50
 charHap(negChar)=charHap(negChar)+PursueValue(charHap(negChar),100,0)
EndIf 
;dismiss character
If negTopic=2 And negStage=5 And CrewMember(negChar,slot) And charContract(negChar)=0
 RemoveMember(negChar)
EndIf
;log negotiation
If negTopic=2 And CrewMember(negChar,slot)=0 Then charNegotiated(negChar,slot)=1
;proceed
If negStage=4
 SaveWorld()
 SaveChars()
EndIf
fed=gamStudio(slot)
screen=4
End Function

;-------------------------------------------------------------------
;////////////////// GET CONTRACT VERDICT ///////////////////////////
;-------------------------------------------------------------------
Function GetVerdict(char)
 negVerdict=0
 ;STUDIO VERDICTS
 If negTopic=1
  ;contract objections
  If negPayOff>(negWorth*negContract)/2 And negSalary>negWorth/2
   If negVerdict=0 And negContract=<10 Then negVerdict=13 ;contract too short
   If negVerdict=0 And negContract>40 Then negVerdict=14 ;contract too long?
  EndIf
  If negVerdict=0 And negContract=<4 Then negVerdict=13 ;contract definitely too short!
  ;get fee/salary limitations
  limitFee=negWorth*negContract
  If fed=2 Then limitFee=limitFee+(limitFee/4)
  limitSalary=negWorth
  If fed=3 Then limitSalary=limitSalary+(limitSalary/4)
  ;pay-off objections
  If negVerdict=0 And negPayOff>limitFee And negPayOff+(negSalary*negContract)>limitFee+(limitSalary*negContract)
   negVerdict=10 ;pay-off too big
  EndIf
  ;salary objections
  If negVerdict=0 And negSalary>limitSalary And negPayOff+(negSalary*negContract)>limitFee+(limitSalary*negContract) 
   negVerdict=11 ;salary too big
  EndIf
  ;royalty objections
  limitPoints=(charPop(char)-40)/2
  If fed=1 Then limitPoints=limitPoints+(limitPoints/3)
  If limitPoints<0 Then limitPoints=0
  If negVerdict=0 And negRoyals>limitPoints Then negVerdict=12 ;royalties too high
 EndIf
 ;CREW MEMBER VERDICTS
 If negTopic=>2
  ;compensation bribes
  negBribe=0
  If negPayOff-negBuyout>(negWorth*negContract)*2 And negSalary=>negWorth Then negBribe=2
  If negSalary>negWorth*2 And negPayOff-negBuyout=>negWorth*negContract Then negBribe=2
  If negPayOff-negBuyout>(negWorth*negContract)*3 Then negBribe=2
  If negSalary>negWorth*3 Then negBribe=2
  ;royalty bribing
  pointer=(charPop(char)-60)/2
  If pointer<0 Then pointer=0
  If negRoyals>pointer*2 And negRoyals=>10 And charRoyals(gamCrew(slot,1))=>10 And negContract=>10 
   negBribe=2
  EndIf
  ;friendship bribing
  friend=0 : enemy=0
  For count=1 To 8
   If gamCrew(slot,count)>0 And gamCrew(slot,count)<>char
    If gamCrew(slot,count)=charFriend(char) Then friend=1
    If gamCrew(slot,count)=charEnemy(char) Then enemy=1
   EndIf
  Next
  If negBribe=0 And friend=1 And enemy=0 Then negBribe=1
  ;urgent objections
  If fed=6 And char<>fedOwner(fed) Then negVerdict=1 ;dead!!!
  If negVerdict=0 And char=fedOwner(fed) Then negVerdict=2 ;busy running studio!
  If negVerdict=0 And CrewMember(char,slot) And charContract(char)>1 Then negVerdict=3 ;already signed!
  If negVerdict=0 And CrewMember(char,0) And CrewMember(char,slot)=0 Then negVerdict=4 ;assigned to another game!
  If negVerdict=0 And gamStudio(slot)=5 And charStudio(char)<>5 Then negVerdict=5 ;not to school!
  If negVerdict=0 And fed<>gamStudio(slot) 
   If fedSize(fed)=<3 Then negVerdict=6 ;only guy at studio!
   If fedSize(gamStudio(slot))=>fedLimit Then negVerdict=7 ;not enough room at studio!
  EndIf
  If negVerdict=0 And projState(slot,gamProject(slot))=>2 Then negVerdict=8 ;project is done!
  ;standard objections
  If negVerdict=0 And fed<>gamStudio(slot) And charContract(char)>0 And negPayOff<negBuyout
   negVerdict=10 ;need to buy-out existing contract
  EndIf
  If negVerdict=0 And negPayOff-negBuyout<negWorth*negContract And negSalary<negWorth*2
   If negBuyout>0 Then negVerdict=11 ;pay-off drowned in buy-out
   If negBuyout=0 And negPayOff=0 Then negVerdict=12 ;insulting pay-off
   If negBuyout=0 And negPayOff>0 Then negVerdict=13 ;insufficient pay-off
  EndIf
  If negVerdict=0 And negSalary=0 And negPayOff-negBuyout<(negWorth*negContract)*2 
   negVerdict=14 ;insulting salary
  EndIf
  If negVerdict=0 And negSalary>0 And negSalary<negWorth And negPayOff-negBuyout<(negWorth*negContract)*2 
   negVerdict=15 ;insufficient salary
  EndIf
  If negVerdict=0 And negRoyals=0 And pointer>0 And charRoyals(gamCrew(slot,1))>0 And negContract=>5 And negBribe=<1
   negVerdict=16 ;no royalties
  EndIf
  If negVerdict=0 And negRoyals>0 And negRoyals<pointer And charRoyals(gamCrew(slot,1))>0 And negContract=>5 And negBribe=<1
   negVerdict=17 ;insufficient royalties
  EndIf
  If negVerdict=0 And negContract=<4 And negBribe=0 Then negVerdict=18 ;contract too short
  If negVerdict=0 And charPop(char)=>80 And negContract=>30 And negBribe=0 
   negVerdict=19 ;30 weeks is too long
  EndIf
  ;personal objections
  If negBribe=0 And negTopic=2
   If negVerdict=0 And enemy=1 And charEnemy(char)=gamCrew(slot,1) Then negVerdict=30 ;hates you!
   If negVerdict=0 And enemy=1 And charEnemy(char)<>gamCrew(slot,1) Then negVerdict=31 ;enemy on board
   If negVerdict=0 And charPop(gamCrew(slot,1))<charPop(char)-30 And fed<>5 
    negVerdict=32 ;not popular enough
   EndIf
   If negVerdict=0 And charRep(gamCrew(slot,1))<charRep(char)-30 And fed<>5 
    negVerdict=33 ;not reputable enough
   EndIf
   ;script objections
   floater#=Float(charAct(negChar)-50)/10
   standard=Int(floater#)
   If standard<0 Then standard=0
   If negVerdict=0 And ProjectRating(gamProject(slot),2)<standard And fed<>5 
    negVerdict=50 ;script not artistic enough
   EndIf
   floater#=Float(charPer(negChar)-50)/10
   standard=Int(floater#)
   If standard<0 Then standard=0
   If negVerdict=0 And ProjectRating(gamProject(slot),1)<standard And fed<>5 
    negVerdict=51 ;script not entertaining enough
   EndIf
   ;happiness
   If negVerdict=0 And CrewMember(char,slot)=0 And charHap(char)=>90 Then negVerdict=52 ;happy already
   If negVerdict=0 And CrewMember(char,slot)=1 And charHap(char)=<50 Then negVerdict=53 ;not keen to renew
  EndIf
 EndIf
End Function

;/////////////////////////////////////////////////////////////////////////////////////
;------------------------------ RELATED FUNCTIONS ------------------------------------
;/////////////////////////////////////////////////////////////////////////////////////

;GET BEST VALUE CHANGER
Function GetRanger(amount)
 ;negative values
 If amount<0 Then value=-100
 ;If amount=<-1000 Then value=-250
 If amount=<-10000 Then value=-1000
 If amount=<-100000 Then value=-10000
 If amount=<-1000000 Then value=-50000
 If amount=<-10000000 Then value=-100000
 ;positive values
 If amount=>0 Then value=100
 ;If amount=>1000 Then value=250
 If amount=>10000 Then value=1000
 If amount=>100000 Then value=10000
 If amount=>1000000 Then value=50000
 If amount=>10000000 Then value=100000
 Return value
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
 valPop=valPop*3
 ;reputation
 valRep=charRep(char)-20
 If valRep<0 Then valRep=0
 ;production skills
 valDir=charDir(char)-20
 If valDir<0 Then valDir=0
 valWri=charWri(char)-20
 If valWri<0 Then valWri=0
 ;performance skills
 valPer=charPer(char)-20
 If valPer<0 Then valPer=0
 valAct=charAct(char)-20
 If valAct<0 Then valAct=0
 ;summarize
 value=valPop+valRep+valDir+valWri+valPer+valAct
 value=value/6
 If value>99 Then value=99
 If value<1 Then value=1
 Return value
End Function

;CHECK CHARACTER IS PART OF CREW
Function CrewMember(char,level) ;0=any game, 1-3=specific game
 value=0
 For cyc=1 To 3
  If (cyc=level Or level=0) And gamCrew(cyc,1)>0
   For count=1 To 8
    If gamCrew(cyc,count)>0 And gamCrew(cyc,count)=char Then value=1
   Next
  EndIf
 Next
 Return value
End Function

;REMOVE CHARACTER FROM CREW
Function RemoveMember(char)
 ;remove character
 For count=1 To 8
  If gamCrew(slot,count)=char Then gamCrew(slot,count)=0
 Next
 ;back-up crew
 For count=1 To 8
  gamCrew(0,count)=gamCrew(slot,count)
  gamCrew(slot,count)=0
 Next
 ;rearrange crew
 slotter=0
 For count=1 To 8
  If gamCrew(0,count)>0 
   slotter=slotter+1
   gamCrew(slot,slotter)=gamCrew(0,count)
  EndIf
 Next
 ;record dismissal!
 charVariable(char,slot)=4
End Function

;COUNT CREW MEMBERS
Function CountCrew()
 value=0
 For count=1 To 8
  If gamCrew(slot,count)>0 Then value=value+1
 Next
 Return value
End Function

;COUNT GENDERS IN CREW
Function CountGender(gender) ;0=male, 1=female
 value=0
 For count=1 To 8
  If GetGender(gamCrew(slot,count))=gender Then value=value+1
 Next
 Return value
End Function

;COUNT RACES IN CREW
Function CountRace(race) ;0=white, 1=black
 value=0
 For count=1 To 8
  If GetRace(gamCrew(slot,count))=race Then value=value+1
 Next
 Return value
End Function

;TRADE CHARACTER
Function Trade(char,target)
 source=charStudio(char)
 ;find spot in current roster
 spot=0
 For count=1 To fedSize(source)
  If fedRoster(source,count)=char Then spot=count : Exit
 Next
 ;delete from source roster
 For count=spot To fedSize(source)-1
  fedRoster(source,count)=fedRoster(source,count+1)
 Next
 fedSize(source)=fedSize(source)-1
 ;add to target roster
 fedSize(target)=fedSize(target)+1
 fedRoster(target,fedSize(target))=char
 charStudio(char)=target
 ;vacate ownership
 If game=0 And fedOwner(source)=char Then fedOwner(source)=fedRoster(source,Rnd(1,fedSize(source)))
End Function

;GENERATE NEW CONTRACT
Function GetNewContract(char)
 ;get worth (salary)
 worther=GetValue(char)-20
 If worther<20 Then worther=20
 negWorth=(worther*worther)*(worther/10)
 If fed=5 Then negWorth=negWorth/2
 negWorth=RoundOff(negWorth,100)
 charSalary(char)=negWorth
 If charStudio(char)=3 Then charSalary(char)=charSalary(char)+(charSalary(char)/4)
 ;assign royalties
 charRoyals(char)=(charPop(char)-40)/2
 If charStudio(char)=1 Then charRoyals(char)=charRoyals(char)+(charRoyals(char)/3)
 ;generate contract
 charContract(char)=Rnd(10,40)
 If charStudio(char)=>5 And char<>fedOwner(charStudio(char))
  charSalary(char)=1000
  charRoyals(char)=10  
  charContract(char)=0
 EndIf
End Function

;SWITCH SPEAKERS
Function Speak(cyc,expression)
 ;focus on speaker
 pSpeaking(cyc)=1
 camFoc=cyc : camType=10
 ;change expression
 If expression=>1 Then pEyes(cyc)=expression
 If expression=<0 Then pEyes(cyc)=charEyes(pChar(cyc))
 ;subtitle background
 Color 0,0,0
 Rect 0,480,800,300,1
End Function

;FACIAL EXPRESSIONS
Function FacialExpressions(cyc)
 ;eye expressions
 If pEyes(cyc)<>pOldEyes(cyc) And pEyes(cyc)>0
  EntityTexture FindChild(p(cyc),"Head"),tEyes(pEyes(cyc)),0,3
  pOldEyes(cyc)=pEyes(cyc)
 EndIf
 ;mouth expressions
 If pSpeaking(cyc)=1
  randy=Rnd(0,3)
  If randy=0 Then pMouth(cyc)=Rnd(-2,5)
  If pMouth(cyc)<0 Then pMouth(cyc)=0
  EntityTexture FindChild(p(cyc),"Head"),tMouth(pMouth(cyc)),0,4
 EndIf
 If pSpeaking(cyc)=0 And pMouth(cyc)>0
  pMouth(cyc)=0
  EntityTexture FindChild(p(cyc),"Head"),tMouth(0),0,4
 EndIf
End Function