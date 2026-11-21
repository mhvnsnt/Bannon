;//////////////////////////////////////////////////////////////////////////////
;------------------------- GRASS ROOTS: CONFRONTATIONS ------------------------
;//////////////////////////////////////////////////////////////////////////////

;----------------------------------------------------------------------------
;/////////////////////// 53. CONFRONTATION PROCESS //////////////////////////
;----------------------------------------------------------------------------
Function Confrontation()
;loader
Loader("Please Wait","Visiting "+mapName$(gamTarget))
ChannelVolume chTheme,0.5
;load setting
negChar=gamHost
camType=99 : camFoc=2 : ballHeld=1
If (gamPromo=>0 And gamPromo=<2) Or (gamPromo=>9 And gamPromo=<11) Or gamPromo=15 Or gamPromo=18 Or gamPromo=21 Or gamPromo=26 Or gamPromo=32 Or gamPromo=33
 camFoc=1
EndIf
If gamPromo=4 Or (gamPromo=>9 And gamPromo=<11) Or gamPromo=19 Or gamPromo=33 Then ballHeld=2
PrepareMeeting()
;reset situation
negTim=-300 : negStage=1
pStepTim(0)=18
;frame rating
timer=CreateTimer(60)
;MAIN LOOP
foc=1 : oldfoc=foc : charged=0
go=0 : gotim=-50 : keytim=0
While go=0

 Cls

 frames=WaitTimer(timer)
 For framer=1 To frames
	
	;timers
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PORTAL 
    gotim=gotim+1 : negTim=negTim+1 
    ;speed-up's
	If KeyDown(1) Or KeyDown(28) Or JoyDown(1) Or MouseDown(1)
	 If negTim>50 And keytim=0 Then negTim=negTim+100 : keytim=10 ;: PlaySound sMenuBrowse
	EndIf 
	
	;MOVEMENT
	For cyc=1 To no_plays
	 ;walk towards
	 If negTim<0 
	  MoveEntity p(cyc),0,0,0.4
	  pX#(cyc)=EntityX(p(cyc)) : pZ#(cyc)=EntityZ(p(cyc))
	 EndIf
	 ;stop and talk
	 If negTim=0 Then Animate p(cyc),1,Rnd(0.025,0.1),pSeq(cyc,2),10
	 ;carry ball
	 If ballHeld=cyc
	  limb=FindChild(p(cyc),"Ball")
	  PositionEntity ball,EntityX(limb,1),EntityY(limb,1),EntityZ(limb,1)
	 EndIf
	 ;shadow
	 PositionEntity pShadow(cyc),pX#(cyc),pY#(cyc)+0.4,pZ#(cyc) 
	 ;facial expressions
	 FacialExpressions(cyc) 
	Next
	;footsteps
	If negTim<0 Then pStepTim(0)=pStepTim(0)+1
	If pStepTim(0)>37
	 ProduceSound(p(1),sStep(Rnd(wStep,wStep+1)),22050,Rnd(0.1,0.3))  
	 pStepTim(0)=0 
    EndIf
	
	;CAMERA
	Camera()
	
 UpdateWorld
 Next  
 RenderWorld 1

 ;DISPLAY
 ;intro date
 If negTim<25
  DrawImage gLogo(3),rX#(55),rY#(550)
  SetFont font(5)
  OutlineStraight(textWeek$(gamWeek)+" of "+textMonth$(gamMonth)+" "+gamYear,rX#(105),rY#(550),0,0,0,250,250,100)
 EndIf
 ;reset expressions
 For cyc=1 To no_plays
  pSpeaking(cyc)=0
 Next
 ;determine font
 SetFont font(3)
 If GraphicsWidth()=>1024 Then SetFont font(4)
 ;////////////////////// INTRODUCTIONS ////////////////////////////
 ;-1. GUARANTEED TERRITORY
 If negStage=1 And gamPromo=-1
  If negTim>50 And negTim<650
   Speak(2,3)
   Outline("This is your territory now, "+charName$(gamChar)+".",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("All we can offer you is a warm welcome...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>675 Then camFoc=1
  If negTim>700 And negTim<1300
   Speak(1,3)
   Outline("Thanks, "+charName$(negChar)+". We'll be staying in",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline(mapName$(gamTarget)+" while we plot our next move...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>1350 Then gamSource=gamTarget : go=1
 EndIf
 ;0. REFUSED ACCESS
 If negStage=1 And gamPromo=0
  If negTim>50 And negTim<650
   Speak(1,3)
   Outline("Hey, "+charName$(negChar)+", we'd like to pass through",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline(mapName$(gamTarget)+". Is there any chance of a game?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>675 Then camFoc=2
  If negTim>700 And negTim<1300
   Speak(2,1)
   Outline("You've already had your chance, "+charName$(gamChar)+"!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Come back when you've got something new to offer...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>1350 Then go=1
 EndIf
 ;1. NEW TERRITORY
 If negStage=1 And gamPromo=1
  If negTim>50 And negTim<650
   Speak(1,3)
   Outline("So this is "+mapName$(gamTarget)+"! Do you know where",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("a guy can get a game of soccer around here?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>675 Then camFoc=2
  If negTim>700 And negTim<1300
   Speak(2,1)
   Outline("If you want to play, you're in the right place.",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("We've always got time to embarrass new opponents!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>1325 Then camFoc=1
  If negTim>1350 And negTim<1950
   Speak(1,1)
   Outline("You've obviously never come up against MY team!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Call up your crew and let's see what you're made of...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>1975 Then camFoc=2
  If negTim>2000 And negTim<2600
   Speak(2,1)
   Outline("I can do better than that. I'll have everyone in",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline(mapName$(gamTarget)+" here to watch us kick your ass!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>2650 Then negStage=2 : negTim=25
 EndIf
 ;2. RETURN TO WON TERRITORY
 If negStage=1 And gamPromo=2
  If negTim>50 And negTim<650
   Speak(1,2)
   Outline("Hey, "+charName$(negChar)+", we need to pass through here.",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Are any games taking place in "+mapName$(gamTarget)+"?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>675 Then camFoc=2
  If negTim>700 And negTim<1300
   Speak(2,1)
   Outline("Of course there's a game to be played - the one",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("where WE take this territory back from YOU!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>1325 Then camFoc=2
  If negTim>1350 And negTim<1950
   Speak(2,1)
   Outline("That last match brought shame to "+mapName$(gamTarget)+",",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("and you owe us the chance to redeem ourselves!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>1975 Then camFoc=1
  If negTim>2000 And negTim<2600
   Speak(1,1)
   Outline("You'll get your match - but you won't get your victory!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Remember we've got a reputation of our own to uphold...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>2650 Then negStage=2 : negTim=25
 EndIf
 ;3. RETURN TO LOST TERRITORY
 If negStage=1 And gamPromo=3
  If negTim>50 And negTim<650
   Speak(2,2)
   Outline("What are you doing back here, "+charName$(gamChar)+"?",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Weren't you humiliated enough the last time?!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>675 Then camFoc=1
  If negTim>700 And negTim<1300
   Speak(1,1)
   Outline("I guess we were so impressed by your play that we",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("simply had to come back and bask in your presence!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>1325 Then camFoc=1
  If negTim>1350 And negTim<1950
   Speak(1,1)
   Outline("Or maybe it's because you were lucky to escape last time,",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("and we've come to settle the score once and for all!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>1975 Then camFoc=2
  If negTim>2000 And negTim<2600
   Speak(2,1)
   Outline("If you want a rematch, you've got it! We've defended",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline(mapName$(gamTarget)+" against better teams than yours...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>2650 Then negStage=2 : negTim=25
 EndIf
 ;4. MEN AT WORK
 If negStage=1 And gamPromo=4
  If negTim>50 And negTim<650
   Speak(2,1)
   Outline("Whose ball is this?! We're trying to work here!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Take your silly little game somewhere else...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>675 Then camFoc=1
  If negTim>700 And negTim<1300
   Speak(1,2)
   Outline("Sorry. We were passing through "+mapName$(gamTarget)+" and got",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("a little lost! We're looking for some teams to play...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>1325 Then camFoc=1
  If negTim>1350 And negTim<1950
   Speak(1,3)
   Outline("Just tell us where the nearest pitch is and we'll be",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("on our way. I'm sure we'll find some action there...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>1975 Then camFoc=2
  If negTim>2000 And negTim<2600
   Speak(2,3)
   Outline("You know what? I think we deserve a coffee break!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Let me tidy up in here and we'll give you a game...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>2650 Then negStage=2 : negTim=25
 EndIf
 ;5. GANG BANGERS
 If negStage=1 And gamPromo=5
  If negTim>50 And negTim<650
   Speak(2,1)
   Outline("You're a long way from home, player! Take your hands",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("off that ball and get them on your damn wallet!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>675 Then camFoc=1
  If negTim>700 And negTim<1300
   Speak(1,1)
   Outline("Hey, we came here to PLAY - not to DIE!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("We're just trying to pass through "+mapName$(gamTarget)+"...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>1325 Then camFoc=2
  If negTim>1350 And negTim<1950
   Speak(2,1)
   Outline("Only one problem, player - "+mapName$(gamTarget)+" is MY",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("territory, and we don't play games in this hood!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>1975 Then camFoc=1
  If negTim>2000 And negTim<2600
   Speak(1,1)
   Outline("Well, maybe you should! If you want my money,",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("why don't you play me for it? Earn it for once!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>2625 Then camFoc=1
  If negTim>2650 And negTim<3250
   Speak(1,2)
   Outline("And if we win, you promise to take that damn gun",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("out of my face? You have to put it down for life!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>3275 Then camFoc=2
  If negTim>3300 And negTim<3900
   Speak(2,1)
   Outline("You think i can't beat you?! Now i really am mad!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Whatever you say! Let me get my crew and it's on...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>3950 Then negStage=2 : negTim=25
 EndIf
 ;6. CONFRONT EX-TEAM-MATE
 If negStage=1 And gamPromo=6
  If negTim>50 And negTim<650
   Speak(2,2)
   Outline(charName$(gamChar)+"? I knew you'd come crawling back!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("I suppose you want me to re-join your team?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>675 Then camFoc=2
  If negTim>700 And negTim<1300
   Speak(2,1)
   Outline("Well, tough luck! I've made quite a name for myself",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("here in "+mapName$(gamTarget)+". I couldn't possibly leave...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>1325 Then camFoc=1
  If negTim>1350 And negTim<1950
   Speak(1,1)
   Outline("Don't flatter yourself! We were just passing through",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("and thought we'd see how things are working out?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>1975 Then camFoc=2
  If negTim>2000 And negTim<2600
   Speak(2,1)
   Outline("Oh, you'll see alright! I can spare a few minutes",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("to show you how well MY "+mapName$(gamTarget)+" performs...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>2650 Then negStage=2 : negTim=25
 EndIf
 ;7. ACCUSED OF STEALING MEMBER
 If negStage=1 And gamPromo=7
  traitor=0
  For count=1 To squadSize(gamTeam)
   If charOldSquad(squadRoster(gamTeam,count))=gamTarget Then traitor=squadRoster(gamTeam,count)
  Next
  g=GetGender(traitor)
  If negTim>50 And negTim<650
   Speak(2,1)
   Outline("Hey, "+charName$(gamChar)+", you've got some balls returning",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("to "+mapName$(gamTarget)+" after stealing OUR players!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>675 Then camFoc=2
  If negTim>700 And negTim<1300
   Speak(2,1)
   Outline("I suppose that traitor, "+charName$(traitor)+", is with you?",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("I'm not sure who i hate more - YOU or "+Upper$(Him$(g))+"!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>1325 Then camFoc=2
  If negTim>1350 And negTim<1950
   Speak(2,2)
   Outline("But i don't suppose it matters. You'll BOTH get",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("your comeuppance if you dare to take us on again?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>1975 Then camFoc=1
  If negTim>2000 And negTim<2600
   Speak(1,1)
   Outline(charName$(traitor)+" is doing just fine, and i'll gladly",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("let "+Him$(g)+" show you what a player "+Lower$(He$(g))+"'s become!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>2650 Then negStage=2 : negTim=25
 EndIf
 ;8. MEET YOUR DESTINY
 If negStage=1 And gamPromo=8
  If negTim>50 And negTim<650
   Speak(2,2)
   Outline("Hey, "+charName$(gamChar)+", why do you keep moving from",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("place to place? Your journey is at an end!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>675 Then camFoc=2
  If negTim>700 And negTim<1300
   Speak(2,1)
   Outline("Your destiny is here in "+mapName$(gamTarget)+" with us!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Disband your little circus act and get professional...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>1325 Then camFoc=2
  If negTim>1350 And negTim<1950
   Speak(2,2)
   Outline("Join us and you'll become more powerful than ever!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Let the players of the world come to YOU for once...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>1975 Then camFoc=1
  If negTim>2000 And negTim<2600
   Speak(1,1)
   Outline("I'm the only one that knows why i came on this journey,",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("and i can assure you that "+mapName$(gamTarget)+" isn't it!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>2625 Then camFoc=1
  If negTim>2650 And negTim<3250
   Speak(1,2)
   Outline("The whole world will know when my mission is complete!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Until then, my loyalties don't lie with any territory...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>3275 Then camFoc=2
  If negTim>3300 And negTim<3900
   Speak(2,1)
   Outline("In that case, you're an ENEMY of "+mapName$(gamTarget)+"!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Gather your team and we'll destroy you as such...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>3950 Then negStage=2 : negTim=25
 EndIf
 ;9. FLAT BALL
 If negStage=1 And gamPromo=9
  If negTim>50 And negTim<650
   Speak(1,2)
   Outline("Hey, why don't you put that ball to use?",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("We came to "+mapName$(gamTarget)+" looking for a game!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>675 Then camFoc=2
  If negTim>700 And negTim<1300
   Speak(2,1)
   Outline("I wish we could, but this damn thing is FLAT!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("It would be like kicking a dead animal...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>1325 Then camFoc=1
  If negTim>1350 And negTim<1950
   Speak(1,3)
   Outline("Do we look like professional players?! As long",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("as that ball gives us some laughs, it's fine...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>1975 Then camFoc=2
  If negTim>2000 And negTim<2600
   Speak(2,3)
   Outline("I never thought of it like that! In that case,",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("you're on! Let's see who can score with this thing...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>2650 Then negStage=2 : negTim=25
 EndIf
 ;10. HUMAN HEAD!
 If negStage=1 And gamPromo=10
  If negTim>50 And negTim<650
   Speak(1,1)
   Outline("What the hell is that under your arm?!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Are you carrying a human head?!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>675 Then camFoc=2
  If negTim>700 And negTim<1300
   Speak(2,1)
   Outline("You're a long way from home, your majesty!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("We can't all live your privileged lifestyle...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>1325 Then camFoc=2
  If negTim>1350 And negTim<1950
   Speak(2,1)
   Outline("A proper ball is hard to find in "+mapName$(gamTarget)+"!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Don't judge us just because we use our heads...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>1975 Then camFoc=2
  If negTim>2000 And negTim<2600
   Speak(2,2)
   Outline("If it's any consolation, he died of natural",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("causes! Alas, poor bastard, i knew him well...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>2625 Then camFoc=1
  If negTim>2650 And negTim<3250
   Speak(1,1)
   Outline("For the love of God, if you want to play that",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("badly we'll get you a ball! Just put it down!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>3275 Then camFoc=2
  If negTim>3300 And negTim<3900
   Speak(2,1)
   Outline("Oh, so our makeshift ball isn't good enough for you?!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Take us on now and we'll show you how well it works...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>3950 Then negStage=2 : negTim=25
 EndIf
 ;11. AMERICAN FOOTBALL
 If negStage=1 And gamPromo=11
  If negTim>50 And negTim<650
   Speak(1,3)
   Outline("Hey, do you know where a guy can get",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("a game of football in "+mapName$(gamTarget)+"?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>675 Then camFoc=2
  If negTim>700 And negTim<1300
   Speak(2,2)
   Outline("What do you think i'm holding under my arm?!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Football is a national pastime out here...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>1325 Then camFoc=1
  If negTim>1350 And negTim<1950
   Speak(1,1)
   Outline("No, i mean REAL football! You know, the sport that",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("actually requires players to use their FEET!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>1975 Then camFoc=2
  If negTim>2000 And negTim<2600
   Speak(2,1)
   Outline("This is a 'real' football! I can kick this",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("thing further than you ever could...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>2625 Then camFoc=2
  If negTim>2650 And negTim<3250
   Speak(2,1)
   Outline("Let's prove it right now by having a match! We can",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("play YOUR precious sport, but we'll use MY ball...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>3300 Then negStage=2 : negTim=25
 EndIf
 ;12. KIT CONFLICT
 If negStage=1 And gamPromo=12
  If negTim>50 And negTim<650
   Speak(2,3)
   Outline("I can see you're huge fans of "+mapName$(gamTarget)+"?",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("You're wearing the local team's colours!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>675 Then camFoc=1
  If negTim>700 And negTim<1300
   Speak(1,1)
   Outline("No, these are OUR colours! We're a nomadic team.",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("We don't have an allegiance to any one territory...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>1325 Then camFoc=2
  If negTim>1350 And negTim<1950
   Speak(2,1)
   Outline("In that case, you bring shame on "+mapName$(gamTarget)+"!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("The people will expect us to teach you a lesson...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>1975 Then camFoc=2
  If negTim>2000 And negTim<2600
   Speak(2,1)
   Outline("We'll dig out some old rags for you to wear, and",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("you can PLAY us for the rights to this kit!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>2650 Then negStage=2 : negTim=25
 EndIf
 ;13. FINAL SHOWDOWN
 If negStage=1 And gamPromo=13
  If negTim>50 And negTim<650
   Speak(2,3)
   Outline("You've come a long way, "+charName$(gamChar)+"!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("You've made your mark in every territory...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>675 Then camFoc=2
  If negTim>700 And negTim<1300
   Speak(2,2)
   Outline("Players all over the world have been asking themselves",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("what it takes to compete with you, and then it hit us...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>1325 Then camFoc=2
  If negTim>1350 And negTim<1950
   Speak(2,2)
   Outline("Standing side-by-side talking about your journey, we",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("realized we had to PLAY side-by-side to beat you!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>1975 Then camFoc=2
  If negTim>2000 And negTim<2600
   Speak(2,3)
   Outline("That was your mission - to visit all nations, sample",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("their differences, and then bring them together!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>2625 Then camFoc=2
  If negTim>2650 And negTim<3250
   Speak(2,3)
   Outline("Well, that's exactly what we've done. An all-star",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("team of the best players in the world awaits you!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>3275 Then camFoc=1
  If negTim>3300 And negTim<3900
   Speak(1,3)
   Outline("I was beginning to think you'd never get the message!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("But now that you have, let's play the ultimate match...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>3950 Then go=1
 EndIf
 ;14. PENULTIMATE MATCH
 If negStage=1 And gamPromo=14
  If negTim>50 And negTim<650
   Speak(2,1)
   Outline("Don't say a word, "+charName$(gamChar)+"! Everybody",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("knows why you've come to "+mapName$(gamTarget)+"...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>675 Then camFoc=2
  If negTim>700 And negTim<1300
   Speak(2,1)
   Outline("You may have conquered all of the other territories,",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("but "+mapName$(gamTarget)+" won't become part of your empire!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>1325 Then camFoc=2
  If negTim>1350 And negTim<1950
   Speak(2,1)
   Outline("The backlash starts here! Your futile mission is over.",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("The stand we make will resonate around the world...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>1975 Then camFoc=1
  If negTim>2000 And negTim<2600
   Speak(1,1)
   Outline("I'm glad you're in a competitive mood, "+charName$(negChar)+",",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("because i've never wanted to win a match so badly!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>2625 Then camFoc=1
  If negTim>2650 And negTim<3250
   Speak(1,1)
   Outline("Let's head for the field and settle this thing!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("My journey will be finished when i say it is...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>3300 Then negStage=2 : negTim=25
 EndIf
 ;15. INTRODUCTORY SEQUENCE
 If negStage=1 And gamPromo=15
  If negTim>50 And negTim<650
   Speak(1,1)
   Outline("Would you mind getting out of the way?",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("I'm already late for school as it is!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>675 Then camFoc=2
  If negTim>700 And negTim<1300
   Speak(2,1)
   Outline("You should have thought of that before you",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("cut class to have a kick-around out here!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>1325 Then camFoc=2
  If negTim>1350 And negTim<1950
   Speak(2,1)
   Outline("This is MY territory, kid - and nobody",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("competes here without MY permission!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>1975 Then camFoc=2
  If negTim>2000 And negTim<2600
   Speak(2,1)
   Outline("But since you're here, you better call back your",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("friends and allow my team to teach you a lesson!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>2625 Then camFoc=1
  If negTim>2650 And negTim<3250
   Speak(1,1)
   Outline("Trust me, we'd love to give you a game - but we've",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("already got enough 'lessons' to be getting on with...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>3275 Then camFoc=2
  If negTim>3300 And negTim<3900
   Speak(2,1)
   Outline("Forget about your damn class! Playtime is over!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("You've enrolled at the university of life now...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>3925 Then camFoc=1
  If negTim>3950 And negTim<4550
   Speak(1,1)
   Outline("Alright, there's nothing for me back there anyway!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Why fail in class when i can succeed out here?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>4575 Then camFoc=2
  If negTim>4600 And negTim<5200
   Speak(2,1)
   Outline("That's the attitude! Now put that ball down and let's",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("see if you've got what it takes to graduate MY class...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>5250 Then matchType=1 : LoadMatch() : matchFouls=0 : go=1
 EndIf 
 ;16. LEADERSHIP CHALLENGE (SOLO)
 If negStage=1 And gamPromo=16
  If negTim>50 And negTim<650
   Speak(2,1) : charEyes(negChar)=1
   Outline("Were you expecting somebody else, "+charName$(gamChar)+"?",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("I'm the only match that awaits you in "+mapName$(gamTarget)+"!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>675 Then camFoc=1
  If negTim>700 And negTim<1300
   Speak(1,1)
   Outline("What are you talking about, "+charName$(negChar)+"?!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Get with the team and let's find some opponents...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>1325 Then camFoc=2
  If negTim>1350 And negTim<1950
   Speak(2,1)
   Outline("I told you, your opponent is right here! I'm not",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("happy with your leadership, so i'm calling you out...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>1975 Then camFoc=2
  If negTim>2000 And negTim<2600
   Speak(2,1)
   Outline("For some reason, you got the throne no questions asked?",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Well, i'm asking questions now! Prove yourself to me...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>2625 Then camFoc=2
  If negTim>2650 And negTim<3250
   Speak(2,1)
   Outline("If you're really worthy of being our leader, you'll",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("beat me one-on-one? Otherwise, the spot goes to me!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>3275 Then camFoc=1
  If negTim>3300 And negTim<3900
   Speak(1,1) : charEyes(gamChar)=1
   Outline("With great power comes great pressure, and i'd",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("be happy to prove that you can't handle it!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>3950 Then matchCrowd=0 : go=1
 EndIf
 ;17. LEADERSHIP CHALLENGE (GROUP)
 If negStage=1 And gamPromo=17
  If negTim>50 And negTim<650
   Speak(2,1)
   For count=1 To squadSize(gamTeam)
    charEyes(squadRoster(gamTeam,count))=1
   Next 
   Outline("Were you expecting somebody else, "+charName$(gamChar)+"?",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("A civil war is all that awaits you in "+mapName$(gamTarget)+"!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>675 Then camFoc=1
  If negTim>700 And negTim<1300
   Speak(1,1)
   Outline("What are you talking about, "+charName$(negChar)+"?!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Get with the team and let's find some opponents...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>1325 Then camFoc=2
  If negTim>1350 And negTim<1950
   Speak(2,1)
   Outline("The 'team' aren't taking orders from YOU anymore!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("We're not convinced that you're the man for the job...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>1975 Then camFoc=2
  If negTim>2000 And negTim<2600
   Speak(2,1)
   Outline("For some reason, you got the throne no questions asked?",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Well, we're asking questions now! Prove yourself to us...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>2625 Then camFoc=2
  If negTim>2650 And negTim<3250
   Speak(2,1)
   Outline("If you're really worthy of being our leader, you'll",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("emerge victorious in an open battle for the title?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>3275 Then camFoc=1
  If negTim>3300 And negTim<3900
   Speak(1,1)
   Outline("If that's what it takes, then so be it! It",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("shouldn't be hard to beat a bunch of traitors...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>3950 Then matchCrowd=0 : go=1
 EndIf
 ;18. FUND-RAISING EVENT
 If negStage=1 And gamPromo=18
  If negTim>50 And negTim<650
   Speak(1,2)
   Outline("Hey, we've got time to kill in "+mapName$(gamTarget)+".",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Do you know if there are any games taking place?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>675 Then camFoc=2
  If negTim>700 And negTim<1300
   Speak(2,1)
   Outline("I'm afraid you won't find anybody playing games around",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("here! We've got more important things to worry about...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>1325 Then camFoc=2
  If negTim>1350 And negTim<1950
   Speak(2,3)
   Outline("Our people go hungry and disease has become rampant.",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Trying to stay alive is the only 'game' we have to play!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>1975 Then camFoc=1
  If negTim>2000 And negTim<2600
   Speak(1,3)
   Outline("That's no reason why we shouldn't play! In fact, it's",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("exactly why we SHOULD! This sport can change lives...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>2625 Then camFoc=1
  If negTim>2650 And negTim<3250
   Speak(1,3)
   Outline("Let everyone in "+mapName$(gamTarget)+" know that a game is",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("taking place later, and we'll charge them to attend!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>3275 Then camFoc=1
  If negTim>3300 And negTim<3900
   Speak(1,3)
   Outline("You can then reinvest that money in the neighbourhood,",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("and bring about the changes that the government won't?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>3925 Then camFoc=2
  If negTim>3950 And negTim<4550
   Speak(2,3)
   Outline("You really think that would work? Then we'll do it!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("We'll take our destiny into our own hands for once...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>4600 Then BecomeFriends(gamChar,negChar,1) : negStage=2 : negTim=25
 EndIf
 ;19. PROFESSIONAL ENVIRONMENT
 If negStage=1 And gamPromo=19
  If negTim>50 And negTim<650
   Speak(2,1)
   Outline("Hey, this is a private training session!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("A bunch of amateurs have no business here...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>675 Then camFoc=1
  If negTim>700 And negTim<1300
   Speak(1,1)
   Outline("If you're so professional, what are you scared of?!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Surely a match against us would be good practice?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>1325 Then camFoc=2
  If negTim>1350 And negTim<1950
   Speak(2,1)
   Outline("You think you've got what it takes to test us?!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("We're the best team "+mapName$(gamTarget)+" has to offer!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>1975 Then camFoc=2
  If negTim>2000 And negTim<2600
   Speak(2,1)
   Outline("Since you're ignorant about that, i guess we",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("should take a few minutes to teach you a lesson!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>2650 Then negStage=2 : negTim=25
 EndIf
 ;20. VICTIM OF SEXISM
 If negStage=1 And gamPromo=20
  If negTim>50 And negTim<650
   Speak(2,1)
   Outline("There's something not right here - you've got a",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("BALL, and yet there's a BITCH in your crew?!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>675 Then camFoc=2
  If negTim>700 And negTim<1300
   Speak(2,1)
   Outline("Everybody knows that bitches can't play sports!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("What kind of operation are you running here?!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>1325 Then camFoc=1
  If negTim>1350 And negTim<1950
   Speak(1,1)
   Outline("You obviously don't have much experience with women!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("But don't worry - we'd be happy to teach you a lesson?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>1975 Then camFoc=2
  If negTim>2000 And negTim<2600
   Speak(2,1)
   Outline("No, no - allow ME to teach YOU a lesson!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("You need reminding that women are useless...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>2650 Then negStage=2 : negTim=25
 EndIf
 ;21. ACCUSED OF SEXISM
 If negStage=1 And gamPromo=21
  If negTim>50 And negTim<650
   Speak(1,3)
   Outline("Oh, sorry - we were hoping to play a game.",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Do you know if there are any men around here?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>675 Then camFoc=2
  If negTim>700 And negTim<1300
   Speak(2,1)
   Outline("What's your obsession with MEN?! Did you come",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("to put that ball to use or to find a gay bar?!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>1325 Then camFoc=2
  If negTim>1350 And negTim<1950
   Speak(2,1)
   Outline("If you want to play, you're in the right place!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("You obviously need to learn what a woman can do...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>1975 Then camFoc=1
  If negTim>2000 And negTim<2600
   Speak(1,1)
   Outline("Hey, i just assumed you wouldn't be interested!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Since you are, let's see what you're made of...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>2650 Then negStage=2 : negTim=25
 EndIf
 ;22-24. VICTIM OF RACISM
 If negStage=1 And gamPromo=>22 And gamPromo=<24
  If gamPromo=22 Then racer$="white"
  If gamPromo=23 Then racer$="asian"
  If gamPromo=24 Then racer$="black" 
  If negTim>50 And negTim<650
   Speak(2,1)
   Outline("You should keep walking! Teams with "+Upper$(racer$),rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("players have no business in "+mapName$(gamTarget)+"...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>675 Then camFoc=2
  If negTim>700 And negTim<1300
   Speak(2,1)
   Outline("It took a long time to make this neighbourhood",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("pure, and we won't let your team ruin it!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>1325 Then camFoc=1
  If negTim>1350 And negTim<1950
   Speak(1,1)
   Outline("I don't think this has anything to do with race!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("You just want teams to drop their best players...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>1975 Then camFoc=2
  If negTim>2000 And negTim<2600
   Speak(2,1)
   Outline("You think we need tricks to beat "+racer$+" people?!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Fine! We'll play whoever you put against us...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>2650 Then negStage=2 : negTim=25
 EndIf
 ;25. ACCUSED OF RACISM
 If negStage=1 And gamPromo=25
  If negTim>50 And negTim<650
   Speak(2,1)
   Outline("Your racist regime has no business here!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline(mapName$(gamTarget)+" is a multi-cultural society...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>675 Then camFoc=1
  If negTim>700 And negTim<1300
   Speak(1,1)
   Outline("What are you talking about?! We came on this",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("journey to meet people of all cultures...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>1325 Then camFoc=2
  If negTim>1350 And negTim<1950
   Speak(2,1)
   Outline("So how come there's not a single person on your",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("team that looks like me? That's discrimination!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>1975 Then camFoc=2
  If negTim>2000 And negTim<2600
   Speak(2,1)
   Outline("You obviously don't think my kind have any talent?",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Well, take me on right now and i'll prove you wrong!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>2625 Then camFoc=1
  If negTim>2650 And negTim<3250
   Speak(1,1)
   Outline("We'll take you on all right - and maybe you'll",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("learn that race doesn't matter on the field!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>3300 Then negStage=2 : negTim=25
 EndIf
 ;26. TIME LIMIT
 If negStage=1 And gamPromo=26
  If negTim>50 And negTim<650
   Speak(1,3)
   Outline("Hey, we've got time to kill in "+mapName$(gamTarget)+".",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Can you spare a few minutes to give us a game?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>675 Then camFoc=2
  If negTim>700 And negTim<1300
   Speak(2,1)
   Outline("No, we can't spare you a 'few minutes'!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Your pathetic team isn't worth our time...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>1325 Then camFoc=2
  If negTim>1350 And negTim<1950
   Speak(2,1)
   Outline("However, we can spare you ONE minute?",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("That's about all you deserve from us!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>1975 Then camFoc=1
  If negTim>2000 And negTim<2600
   Speak(1,1)
   Outline("Whatever you say! It shouldn't take us more",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("than a minute to beat a team of cowards...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>2650 Then matchTime=1 : negStage=2 : negTim=25
 EndIf
 ;27. CROWD CONTROL
 If negStage=1 And gamPromo=27
  If negTim>50 And negTim<650
   Speak(1,2)
   Outline("Get everybody in "+mapName$(gamTarget)+" out here!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("We've come to give the people a show...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>675 Then camFoc=2
  If negTim>700 And negTim<1300
   Speak(2,1)
   Outline("Yes, i'm sure you'd like that! However, we",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("we prefer to play for HONOUR in this town...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>1325 Then camFoc=2
  If negTim>1350 And negTim<1950
   Speak(2,1)
   Outline("Why don't you take us on away from prying eyes?",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("I bet you can't perform without that attention!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>1975 Then camFoc=1
  If negTim>2000 And negTim<2600
   Speak(1,1)
   Outline("Hey, we were just trying to liven this place up!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("We can win matches with or without an audience...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>2650 Then matchCrowd=0 : negStage=2 : negTim=25
 EndIf
 ;28. BEATEN LOCAL
 If negStage=1 And gamPromo=28
  If negTim>50 And negTim<650
   Speak(2,1)
   Outline("Get out of here! Run for your life!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("The people of "+mapName$(gamTarget)+" are brutal...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>675 Then camFoc=2
  If negTim>700 And negTim<1300
   Speak(2,3)
   Outline("Look what they did to me for losing a match!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Imagine what they'd do to an opposing team...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>1325 Then camFoc=1
  If negTim>1350 And negTim<1950
   Speak(1,1)
   Outline("No, we can't let them get away with this!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Tell them we're here and we'll confront them...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>1975 Then camFoc=1
  If negTim>2000 And negTim<2600
   Speak(1,2)
   Outline("If we defeat them on the pitch, it might just",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("remind them that they don't rule this place!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>2625 Then camFoc=2
  If negTim>2650 And negTim<3250
   Speak(2,3)
   Outline("You'd do that for me? I wish i could join the",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("fight, but i'm too weak to play any time soon...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>3275 Then camFoc=1
  If negTim>3300 And negTim<3900
   Speak(1,3)
   Outline("Don't worry - you'll get your chance to play again.",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("We'll take you out of this place when it's all over...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>3950 Then go=1
  If charged=0
   Trade(negChar,gamTeam)
   charHealth(negChar)=0 
   charInjured(negChar)=1
   charged=1
  EndIf
 EndIf
 ;29. FACE TO FACE WITH FRIEND
 If negStage=1 And gamPromo=29
  If negTim>50 And negTim<650
   Speak(2,3)
   Outline("Well, if it isn't my old friend, "+charName$(gamChar)+"!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("It's good to have you back in "+mapName$(gamTarget)+"...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>675 Then camFoc=2
  If negTim>700 And negTim<1300
   Speak(2,2)
   Outline("However, i think we all know why you're back here!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("You want to put another notch on your goalpost?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>1325 Then camFoc=1
  If negTim>1350 And negTim<1950
   Speak(1,3)
   Outline("Yeah, we were just passing through and thought",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("we'd have a reunion match to kill some time!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>1975 Then camFoc=2
  If negTim>2000 And negTim<2600
   Speak(2,2)
   Outline("OK, but i'm afraid we can't go easy on you!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline(mapName$(gamTarget)+" has a proud reputation to uphold...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>2625 Then camFoc=1
  If negTim>2650 And negTim<3250
   Speak(1,2)
   Outline("We wouldn't have it any other way! Just give",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("us your all and the sport will be the winner...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>3300 Then negStage=2 : negTim=25
 EndIf
 ;30. WINNING STREAK
 If negStage=1 And gamPromo=30
  If negTim>50 And negTim<650
   Speak(2,2)
   Outline("You've made quite a name for yourself, "+charName$(gamChar)+"!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline(gamMatches+" matches and not a single defeat?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>675 Then camFoc=2
  If negTim>700 And negTim<1300
   Speak(2,1)
   Outline("Well, that winning streak comes to an end today!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline(mapName$(gamTarget)+" won't become a notch on your goalpost...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>1325 Then camFoc=2
  If negTim>1350 And negTim<1950
   Speak(2,1)
   Outline("We've seen hundreds of wannabe's come and go over",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("the years! No team has ever lived up to the hype...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>1975 Then camFoc=1
  If negTim>2000 And negTim<2600
   Speak(1,1)
   Outline("Well, there's only one way to find out! We've",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("found that actions speak louder than words...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>2650 Then negStage=2 : negTim=25
 EndIf
 ;31. ALL OR NOTHING
 If negStage=1 And gamPromo=31
  If negTim>50 And negTim<650
   Speak(2,1)
   Outline("Not you again?! How many matches have to take",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("place before you give up on this futile mission?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>675 Then camFoc=1
  If negTim>700 And negTim<1300
   Speak(1,1)
   Outline("Hey, there's no time limit on an adventure!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("I've played "+gamMatches+" matches and i can do "+gamMatches+" more...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>1325 Then camFoc=2
  If negTim>1350 And negTim<1950
   Speak(2,1)
   Outline("Well, you'll never play in "+mapName$(gamTarget)+" again!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("We're tired of being a pawn in your petty game...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>1975 Then camFoc=2
  If negTim>2000 And negTim<2600
   Speak(2,2)
   Outline("You want this territory? Fine! We'll let you have",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("it for good if you can beat us one last time?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>2625 Then camFoc=2
  If negTim>2650 And negTim<3250
   Speak(2,1)
   Outline("But if WE win, you're finished! You have to",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("give up on your plans for world domination?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>3275 Then camFoc=1
  If negTim>3300 And negTim<3900
   Speak(1,1)
   Outline("This just got interesting! Whatever you say!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("We'll play even better with so much on the line...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>3950 Then negStage=2 : negTim=25
 EndIf
 ;32. INJURED HOST
 If negStage=1 And gamPromo=32
  If negTim>50 And negTim<650
   Speak(1,3)
   Outline("Oh, sorry - we were hoping to find a game.",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Do you know anybody that's fit enough to play?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>675 Then camFoc=2
  If negTim>700 And negTim<1300
   Speak(2,1)
   Outline("What's wrong with ME?! I may be injured, but",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("i'm not a cripple! I could still beat you...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>1325 Then camFoc=1
  If negTim>1350 And negTim<1950
   Speak(1,1)
   Outline("No, i can't risk making your injury any worse!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("The people of "+mapName$(gamTarget)+" would villify me...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>1975 Then camFoc=2
  If negTim>2000 And negTim<2600
   Speak(2,1)
   Outline("Nonsense! They'd villify me for NOT playing!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("I must go onto the field and battle for pride...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>2650 Then negStage=2 : negTim=25
 EndIf
 ;33. APPEAL FOR REST
 If negStage=1 And gamPromo=33
  If negTim>50 And negTim<650
   Speak(1,3)
   Outline("We're exhausted from playing and need to rest!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Can you offer us any refuge in "+mapName$(gamTarget)+"?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>675 Then camFoc=2
  If negTim>700 And negTim<1300
   Speak(2,1)
   Outline("NO! "+mapName$(gamTarget)+" is a competitive nation!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("You have to earn our respect out on the field...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>1325 Then camFoc=1
  If negTim>1350 And negTim<1950
   Speak(1,1)
   Outline("There's no honour in defeating a weakened team!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Or is that the only way you can squeeze a victory?!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>1975 Then camFoc=1
  If negTim>2000 And negTim<2600
   Speak(1,1)
   Outline("Very well! We'll play by your inhumane rules.",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("It shouldn't be hard to beat a bunch of cowards...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>2650 Then negStage=2 : negTim=25
 EndIf
 ;34. VIOLENT REPUTATION
 If negStage=1 And gamPromo=34
  If negTim>50 And negTim<650
   Speak(2,1)
   Outline("Your reputation precedes you, "+charName$(gamChar)+"!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("We heard the screams in "+mapName$(gamLastTarget)+" from here...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>675 Then camFoc=2
  If negTim>700 And negTim<1300
   Speak(2,1)
   Outline("That kind of violence won't be tolerated in",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline(mapName$(gamTarget)+"! We don't play like animals...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>1325 Then camFoc=2
  If negTim>1350 And negTim<1950
   Speak(2,1)
   Outline("If you want to play us then you'll have to clean",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("up your act! Can you resist the urge to foul?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>1975 Then camFoc=1
  If negTim>2000 And negTim<2600
   Speak(1,1)
   Outline("What happened in "+mapName$(gamLastTarget)+" was an accident!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("If it happens again, it won't be our fault...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>2650 Then negStage=2 : negTim=25
 EndIf
 ;35. RETURN TO SCENE OF CRIME
 If negStage=1 And gamPromo=35
  If negTim>50 And negTim<650
   Speak(2,1)
   Outline("You've got some nerve coming back here after",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("shedding our blood with your foul play!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>675 Then camFoc=2
  If negTim>700 And negTim<1300
   Speak(2,1)
   Outline("The bones may have healed, but the scarring",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("remains! That day brought shame to "+mapName$(gamTarget)+"...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>1325 Then camFoc=2
  If negTim>1350 And negTim<1950
   Speak(2,1)
   Outline("If we had known that was your style, we could have",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("fought back - but you were too cowardly to play fair!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>1975 Then camFoc=2
  If negTim>2000 And negTim<2600
   Speak(2,1)
   Outline("Well, not this time! If you want to take us on,",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("let's make it a bloody brawl from the start?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>2625 Then camFoc=1
  If negTim>2650 And negTim<3250
   Speak(1,1)
   Outline("We didn't mean to injure your players before,",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("but we'll gladly march into battle this time!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>3275 Then camFoc=1
  If negTim>3300 And negTim<3900
   Speak(1,1)
   Outline("We'll knock you from one side of this pitch to",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("the other, and leave you no excuses for losing...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>3950 Then go=1
 EndIf
 ;36. RETURN AFTER CLOSE VICTORY
 If negStage=1 And gamPromo=36
  If negTim>50 And negTim<650
   Speak(2,1)
   Outline("We never expected to see you again, "+charName$(gamChar)+"!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Not since you were lucky to escape last time...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>675 Then camFoc=2
  If negTim>700 And negTim<1300
   Speak(2,2)
   Outline("When a match spills into extra time like that,",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("everybody knows it could've gone either way!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>1325 Then camFoc=2
  If negTim>1350 And negTim<1950
   Speak(2,1)
   Outline("The people of "+mapName$(gamTarget)+" demand a rematch,",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("so that we can prove it was all a fluke!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>1975 Then camFoc=1
  If negTim>2000 And negTim<2600
   Speak(1,1)
   Outline("If you want a rematch, you've got it right now!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("This time, we won't leave any room for excuses...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>2650 Then negStage=2 : negTim=25
 EndIf
 ;37. RETURN AFTER CLOSE LOSS
 If negStage=1 And gamPromo=37
  If negTim>50 And negTim<650
   Speak(1,1)
   Outline("Hey, "+charName$(negChar)+", we're back in "+mapName$(gamTarget),rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("and we're going to finish the job this time!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>675 Then camFoc=1
  If negTim>700 And negTim<1300
   Speak(1,1)
   Outline("Everybody knows you only managed to cling onto this",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("place after scraping a victory during extra time!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>1325 Then camFoc=1
  If negTim>1350 And negTim<1950
   Speak(1,2)
   Outline("It certainly wasn't a convincing performance,",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("so why not settle the score with a rematch?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>1975 Then camFoc=2
  If negTim>2000 And negTim<2600
   Speak(2,1)
   Outline("If it stops the bickering, we'll gladly beat you again!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("The people of "+mapName$(gamTarget)+" have been waiting for it...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>2650 Then negStage=2 : negTim=25
 EndIf
 ;38. DRUG TRAFFICKING
 If negStage=1 And gamPromo=38
  If negTim>50 And negTim<650
   Speak(2,1)
   Outline("You're a long way from home, player! What brings",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("you to the darkest corner of "+mapName$(gamTarget)+"?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>675 Then camFoc=1
  If negTim>700 And negTim<1300
   Speak(1,3)
   Outline("We've just played in "+mapName$(gamSource)+", and thought",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("we'd be able to get a game in "+mapName$(gamTarget)+"?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>1325 Then camFoc=2
  If negTim>1350 And negTim<1950
   Speak(2,2)
   Outline("You're travellers, huh? How would you feel about moving",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("product? We can't get the stuff out of "+mapName$(gamTarget)+"...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>1975 Then camFoc=1
  If negTim>2000 And negTim<2600
   Speak(1,1)
   Outline("Do we look like drug dealers?! We're too fit",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("to waste our lives selling that poison!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>2625 Then camFoc=2
  If negTim>2650 And negTim<3250
   Speak(2,1)
   Outline("You're a damn fool! Do you realize how much money",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("there is to be made from the outside world?!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>3275 Then camFoc=1
  If negTim>3300 And negTim<3900
   Speak(1,2)
   Outline("If money is what you want, why not take us on in",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("a match and charge everybody in town to watch?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>3925 Then camFoc=2
  If negTim>3950 And negTim<4550
   Speak(2,2)
   Outline("I like your style! That could be even better!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("But what's the catch? I suppose you want a cut?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>5125 Then camFoc=1
  If negTim>5150 And negTim<5750
   Speak(1,3)
   Outline("Just take that gun out of my face and make your",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("money the clean way from now on, and we're even?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>5800 Then negStage=2 : negTim=25
 EndIf
 ;////////////////////// RULE DESCRIPTIONS ////////////////////////////
 ;1. STANDARD MATCH
 If negStage=2 And matchPreset=1
  If negTim>25 Then camFoc=2
  If negTim>50 And negTim<650 And squadSize(gamTarget)=>5
   Speak(2,0)
   Outline("As for the rules, a standard match should suffice?",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("We don't need any gimmicks to beat YOUR team!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>50 And negTim<650 And squadSize(gamTarget)<5
   Speak(2,0)
   Outline("It turns out we can't field a full side right now,",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("but other than that we'll try to have a normal match?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>675 Then camFoc=1
  If negTim>700 And negTim<1300 And (squadSize(gamTeam)=>5 Or squadSize(gamTarget)<5)
   Speak(1,0)
   Outline("Whatever you say! We didn't come on this journey to",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("discuss rules. We'll do our talking on the pitch...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>700 And negTim<1300 And squadSize(gamTeam)<5 And squadSize(gamTarget)=>5
   Speak(1,0)
   Outline("Whatever you say! All we ask is that you trim your",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("squad because we won't be able to field a full side...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>1350 Then go=1
 EndIf
 ;2. STANDARD MATCH (STRICT)
 If negStage=2 And matchPreset=2
  If negTim>25 Then camFoc=2
  If negTim>50 And negTim<650 And squadSize(gamTarget)=>5
   Speak(2,0)
   Outline("As for the match, we'll keep it nice and traditional.",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("We'll keep it nice and CLEAN too! No fouls allowed...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>50 And negTim<650 And squadSize(gamTarget)<5
   Speak(2,0)
   Outline("Unfortunately, our team is depleted at the moment -",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("so we'll have to ask that you play safe out there?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>675 Then camFoc=1
  If negTim>700 And negTim<1300 And (squadSize(gamTeam)=>5 Or squadSize(gamTarget)<5)
   Speak(1,0)
   Outline("Hey, i know MY guys can play by the rules!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Just make sure YOUR people take it easy too...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>700 And negTim<1300 And squadSize(gamTeam)<5 And squadSize(gamTarget)=>5
   Speak(1,0)
   Outline("Whatever you say! All we ask is that you trim your",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("squad because we won't be able to field a full side...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>1350 Then go=1
 EndIf
 ;3. STANDARD MATCH (HARDCORE)
 If negStage=2 And matchPreset=3
  If negTim>25 Then camFoc=2
  If negTim>50 And negTim<650 And squadSize(gamTarget)=>5
   Speak(2,0)
   Outline("As for the rules, i say we have a normal match - but",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("without the bitching about 'fouls'! That's for the weak...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>50 And negTim<650 And squadSize(gamTarget)<5
   Speak(2,0)
   Outline("The only problem is we can't field a full side, but",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("let us play hard and you won't notice the difference!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>675 Then camFoc=1
  If negTim>700 And negTim<1300 And (squadSize(gamTeam)=>5 Or squadSize(gamTarget)<5)
   Speak(1,0)
   Outline("As long as we know the rules, we'll play by them.",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Just don't complain when you end up on your ass!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>700 And negTim<1300 And squadSize(gamTeam)<5 And squadSize(gamTarget)=>5
   Speak(1,0)
   Outline("Whatever you say! All we ask is that you trim your",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("squad because we won't be able to field a full side...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>1350 Then go=1
 EndIf
 ;4. 2-ON-2 MATCH
 If negStage=2 And matchPreset=4
  If negTim>25 Then camFoc=2
  If negTim>50 And negTim<650
   Speak(2,0)
   Outline("As for the match, you're not worthy of our team!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("All we can offer you is a 2-on-2 jam in one goal?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>675 Then camFoc=1
  If negTim>700 And negTim<1300
   Speak(1,0)
   Outline("Fine by me! As long as there's a ball and a goal,",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("my team will be putting the two things together...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>1350 Then go=1
 EndIf
 ;5. 2-ON-2 MATCH (STRICT)
 If negStage=2 And matchPreset=5
  If negTim>25 Then camFoc=2
  If negTim>50 And negTim<650
   Speak(2,0)
   Outline("As for the match, we'd prefer to play a 2-on-2 jam?",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("But don't get too casual with it! Keep it clean...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>675 Then camFoc=1
  If negTim>700 And negTim<1300
   Speak(1,0)
   Outline("OK - but if you really want it to be fair, let's",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("ask a neutral keeper to call it down the middle!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>1350 Then go=1
 EndIf
 ;6. 2-ON-2 (HARDCORE)
 If negStage=2 And matchPreset=6
  If negTim>25 Then camFoc=2
  If negTim>50 And negTim<650
   Speak(2,0)
   Outline("As for the rules, let's keep it real urban with a",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("2-on-2 jam? And by 'urban', we mean anything goes!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>675 Then camFoc=1
  If negTim>700 And negTim<1300
   Speak(1,0)
   Outline("As long as we know the rules, we'll play by them.",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Just don't complain when you end up on your ass!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf  
  If negTim>1350 Then go=1
 EndIf
 ;7. 1-ON-1 MATCH
 If negStage=2 And matchPreset=7
  If negTim>25 Then camFoc=2
  If negTim>50 And negTim<650
   Speak(2,0)
   Outline("As for the match, who needs the rest of the team?",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("A truly great player can win matches on their own!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>675 Then camFoc=1
  If negTim>700 And negTim<1300
   Speak(1,0)
   Outline("Fine by me! As long as there's a ball and a goal,",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("i'll be making sure the two things go together...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>1350 Then go=1
 EndIf
 ;8. 1-ON-1 MATCH (STRICT)
 If negStage=2 And matchPreset=8
  If negTim>25 Then camFoc=2
  If negTim>50 And negTim<650
   Speak(2,0)
   Outline("As for the match, why don't we go head-to-head?",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Just keep it clean and we'll see who's the best!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>675 Then camFoc=1
  If negTim>700 And negTim<1300
   Speak(1,0)
   Outline("OK - but if you really want it to be fair, let's",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("ask a neutral keeper to call it down the middle!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>1350 Then go=1
 EndIf
 ;9. 1-ON-1 MATCH (HARDCORE)
 If negStage=2 And matchPreset=9
  If negTim>25 Then camFoc=2
  If negTim>50 And negTim<650
   Speak(2,0)
   Outline("As for the match, this is just between me and you!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("No team-mates to cry to, and no rules to rely on...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>675 Then camFoc=1
  If negTim>700 And negTim<1300
   Speak(1,0)
   Outline("Fine by me! You'll be praying for your team",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("mates to save you when i give you my all...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf  
  If negTim>1350 Then go=1
 EndIf
 ;10. 4-WAY MATCH
 If negStage=2 And matchPreset=10
  If negTim>25 Then camFoc=2
  If negTim>50 And negTim<650
   Speak(2,0)
   Outline("If you don't mind playing on your own, you can",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("join the 4-way championship we had planned?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>675 Then camFoc=1
  If negTim>700 And negTim<1300
   Speak(1,0)
   Outline("Fine by me! As long as there's a ball and a goal,",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("i'll be making sure the two go together...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>1350 Then go=1
 EndIf
 ;11. 4-WAY MATCH (STRICT)
 If negStage=2 And matchPreset=11
  If negTim>25 Then camFoc=2
  If negTim>50 And negTim<650
   Speak(2,0)
   Outline("If you don't mind playing on your own, you can",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("join the 4-way championship we had planned?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>675 Then camFoc=1
  If negTim>700 And negTim<1300
   Speak(1,0)
   Outline("Sounds good to me! But as long as strangers are",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("involved, we better keep it nice and clean...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>1350 Then go=1
 EndIf
 ;12. 4-WAY MATCH (HARDCORE)
 If negStage=2 And matchPreset=12
  If negTim>25 Then camFoc=2
  If negTim>50 And negTim<650
   Speak(2,0)
   Outline("If you don't mind playing on your own, you can",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("join the 4-way championship we had planned?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>675 Then camFoc=1
  If negTim>700 And negTim<1300
   Speak(1,0)
   Outline("Fine by me! Just don't expect me to hold back.",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("A match like this is bound to get a little wild...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf  
  If negTim>1350 Then go=1
 EndIf
 ;13/14. PENALTY SHOOT-OUT
 If negStage=2 And matchPreset=>13 And matchPreset=<14
  If negTim>25 Then camFoc=2
  If negTim>50 And negTim<650
   Speak(2,0)
   Outline("As for the rules, why even bother with a match?",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("A penalty shoot-out will prove who's the best!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>675 Then camFoc=1
  If negTim>700 And negTim<1300
   Speak(1,0)
   Outline("Whatever you say! As long as there's a ball and",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("a goal, we'll be putting the two things together...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf  
  If negTim>1350 Then go=1
 EndIf
 ;15. 3-ON-3 MATCH
 If negStage=2 And matchPreset=15
  If negTim>25 Then camFoc=2
  If negTim>50 And negTim<650
   Speak(2,0)
   Outline("As for the match, you're not worthy of our full team!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("We'd rather keep it casual with a 3-on-3 kick around?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>675 Then camFoc=1
  If negTim>700 And negTim<1300
   Speak(1,0)
   Outline("That suits us fine! The fewer people there are on",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("the pitch, the more my players will be able to shine...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>1350 Then go=1
 EndIf
 ;16. 3-ON-3 MATCH (STRICT)
 If negStage=2 And matchPreset=16
  If negTim>25 Then camFoc=2
  If negTim>50 And negTim<650
   Speak(2,0)
   Outline("As for the match, we'd prefer to play a 3-on-3 jam?",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("But don't get too casual with it! Keep it clean...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>675 Then camFoc=1
  If negTim>700 And negTim<1300
   Speak(1,0)
   Outline("Alright. Just make sure YOUR guys don't get too",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("frustrated when we run them ragged on the pitch!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negTim>1350 Then go=1
 EndIf
 ;17. 3-ON-3 (HARDCORE)
 If negStage=2 And matchPreset=17
  If negTim>25 Then camFoc=2
  If negTim>50 And negTim<650
   Speak(2,0)
   Outline("As for the rules, let's keep it real urban with a",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("3-on-3 jam? And by 'urban', we mean anything goes!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negTim>675 Then camFoc=1
  If negTim>700 And negTim<1300
   Speak(1,0)
   Outline("As long as we know the rules, we'll play by them.",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Just don't complain when you end up on your ass!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf  
  If negTim>1350 Then go=1
 EndIf
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect 
 DrawImage gCursor,MouseX()+10,MouseY()+9
 ;mask shaky start
 If gotim=<0 Then Loader("Please Wait","Visiting "+mapName$(gamTarget))

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend 
;restore sound
FreeTimer timer
If ChannelPlaying(chAtmos) Then StopChannel chAtmos
If sAtmos>0 Then FreeSound sAtmos
ChannelVolume chTheme,1.0
;free entities
FreeEntity world
FreeEntity cam
FreeEntity camPivot
FreeEntity light
FreeEntity lightPivot
FreeEntity dummy
FreeEntity ball
;remove characters
For cyc=1 To no_plays
 FreeEntity p(cyc)
 FreeEntity pShadow(cyc)
Next
;pre-match meetings
If gamPromo>0 And gamPromo<>15 And gamPromo<>16 And gamPromo<>17
 RiskMeeting(0)
EndIf
;proceed
If gamPromo=<0
 screenSource=0 : screen=17
Else 
 gamStory(gamTarget,gamPromo)=1
 AssignTeams() : PrepareMatch()
 screenSource=1 : screen=15
EndIf
End Function