;//////////////////////////////////////////////////////////////////////////////
;------------------------- WORLD WAR ALPHA: PROMOS ----------------------------
;//////////////////////////////////////////////////////////////////////////////

;----------------------------------------------------------------------------
;//////////////////////////// 51. CUTSCENE //////////////////////////////////
;----------------------------------------------------------------------------
Function Cutscene()
;loader
Loader("Please Wait","Preparing Cutscene")
ChannelVolume chTheme,0.5
;load world
wTerrain=LoadAnimMesh("World/Wrecked/Wrecked.3ds")
EntityTexture FindChild(wTerrain,"Water"),tWater,0,1
EntityAlpha FindChild(wTerrain,"Water"),0.7
;load camera
LoadAtmos()
camType=9
;load characters
If gamStory(slot)=21
 Repeat
  pChar(1)=Rnd(1,no_chars)
 Until charType(pChar(1))=>10 And charDead(pChar(1))=0
Else
 Repeat
  pChar(1)=Rnd(1,no_chars)
 Until charType(pChar(1))<10 And charDead(pChar(1))=0
EndIf
pChar(2)=0
charType(0)=15 : charFace(0)=5
charHairStyle(0)=1 : charHelmet(0)=1
LoadActors()
;introduce atmosphere
LoopSound sAtmos
chAtmos=PlaySound(sAtmos)
ChannelVolume chAtmos,Rnd(0.1,0.4)
;frame rating
timer=CreateTimer(30)
;MAIN LOOP
promoTim=0
go=0 : gotim=-20 : keytim=0
While go=0

 Cls

 frames=WaitTimer(timer)
 For framer=1 To frames
	
	;timers
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PORTAL 
    gotim=gotim+1
    If gotim>0 Then promoTim=promoTim+1 
    ;speed-up's
	If KeyDown(1) Or KeyDown(28) Or ButtonPressed() Or MouseDown(1)
	 If promoTim>50 And promoTim<9950 And keytim=0 Then promoTim=promoTim+100 : keytim=10 ;: PlaySound sMenuBrowse
	EndIf 
	
	;SPEAKING
	For cyc=1 To 2
	 ;animations
	 If pSpeaking(cyc)=0 And pState(cyc)<>1
	  Animate p(cyc),1,Rnd(0.1,0.3),pSeq(cyc,1),10
	  pState(cyc)=1
	 EndIf
	 If pSpeaking(cyc)=1 And pState(cyc)<>2
	  Animate p(cyc),1,Rnd(0.25,0.5),pSeq(cyc,2),10
	  pState(cyc)=2
	 EndIf
	 If cyc=2 And gamStory(slot)=20 Then SetAnimTime p(cyc),30,pSeq(cyc,1)
	 ;expressions
	 FacialExpressions(cyc)
	Next
	
	;CAMERA
	;trigger manual
    If KeyDown(21) And CamConflict(21)=0 Then camType=0
    If KeyDown(23) And CamConflict(23)=0 Then camType=0
    For count=35 To 38
     If KeyDown(count) And CamConflict(count)=0 Then camType=0
    Next
    ;operation 
	Camera()
	
 UpdateWorld
 Next  
 RenderWorld 1

 ;DISPLAY
 ;DrawImage gLogo(2),rX#(400),rY#(65)
 ;reset expressions
 For cyc=1 To 2
  pSpeaking(cyc)=0
 Next
 ;introduce widescreen
 y#=60
 If promoTim=<50 Then y#=PercentOf#(60,promoTim*2) 
 If promoTim=>9950 Then y#=PercentOf#(60,(10000-promoTim)*2) 
 Color 0,0,0 : Rect rX#(0),rY#(0),rX#(800),rY#(y#),1
 y#=480
 If promoTim=<50 Then y#=600-PercentOf#(120,promoTim*2) 
 If promoTim=>9950 Then y#=600-PercentOf#(120,(10000-promoTim)*2) 
 Color 0,0,0 : Rect rX#(0),rY#(y#),rX#(800),rY#(600),1
 ;determine font
 SetFont font(3)
 If GraphicsWidth()=>1024 Then SetFont font(4)
 ;1. CHARIOTS OF FIRE
 If gamStory(slot)=1
  If promoTim=<50 Then camFoc(1)=2
  If promoTim>50 And promoTim<325
   Speak(2,1)
   Outline("You can't do this to ME! I'm not some animal you",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("can chain to a wall! I should be a God to you people...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>350 And promoTim<650
   Speak(2,3)
   Outline("I could be your Messiah! The knowledge i have and the",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("technology i bring could change your lives forever...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>675 And promoTim<975
   Speak(1,1)
   Outline("You descended from heaven in a flaming chariot,",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("but your evil deeds come from the depths of hell!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(1,3)
   Outline("Our wise men say that you are merely one half of a",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("divine whole - for nothing exists without its opposite...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(1,2)
   Outline("So what happened to the man that was the sobering",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Ying to your raging Yang? Where is YOUR saviour?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1625 And promoTim<9500 Then promoTim=9950
 EndIf
 ;2. THE OTHER HALF
 If gamStory(slot)=2
  If promoTim=<50 Then camFoc(1)=2
  If promoTim>50 And promoTim<325
   Speak(2,3)
   Outline("How do you know these things?! Nobody knows what",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("happened to me on that island except Sgt Acer!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>350 And promoTim<650
   Speak(1,1)
   Outline("We know all too well! His screams resonate in the",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("ears of our prophets! His war has only just begun...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>675 And promoTim<975
   Speak(1,2)
   Outline("You may have trampled on the past, but we sense",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("the FUTURE! It's right under your nose...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(1,1)
   Outline("On these very cliffs, the victim of your treachery",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("is living the life of a savage! As are many others...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(1,1)
   Outline("We won't suffer the same fate! Our glorious empires",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("will resist your sordid ideology at every turn...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1625 And promoTim<9500 Then promoTim=9950
 EndIf
 ;3. LIFE AFTER SURE SHOT
 If gamStory(slot)=3
  If promoTim=<50 Then camFoc(1)=2
  If promoTim>50 And promoTim<325
   Speak(2,2)
   Outline("I admit that Sgt Acer helped me execute the Sure Shot",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("tactic and saved my life, but that's where it ends!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>350 And promoTim<650
   Speak(2,3)
   Outline("I couldn't take him with me! He lacked ambition!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("He never would have shared my vision for that army...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>675 And promoTim<975
   Speak(1,1)
   Outline("And what 'vision' was that? The vision of millions",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("being slaughtered that WE are forced to witness?!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(2,1)
   Outline("I went on to great things! I returned a hero, and",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("marched that army all over the world as a GENERAL!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(2,1)
   Outline("My regime became the superpower of the 21st century!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("All nations bowed down to me, and soon yours will too...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1625 And promoTim<9500 Then promoTim=9950
 EndIf
 ;4. HOW DO YOU KNOW THE FUTURE?
 If gamStory(slot)=4
  If promoTim=<50 Then camFoc(1)=2
  If promoTim>50 And promoTim<325
   Speak(2,3)
   Outline("I risked my life across time and space to see the",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("past. How come you can see the future so easily?!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>350 And promoTim<650
   Speak(1,2)
   Outline("There's no such thing as the 'future'! Our teachers",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("say that there is only the eternal moment of NOW...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>675 And promoTim<975
   Speak(1,3)
   Outline("All possibilities resonate from this very moment,",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("like a pebble that strikes the water of time...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(1,1)
   Outline("Our prophets have meditated on your presence,",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("and have tasted the fruits of your evil deeds!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(2,1)
   Outline("So that means there's no such thing as destiny?",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("I thought i was destined to rule the world!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(1,3)
   Outline("Why are you depressed? Don't you see the possibilities?",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Every moment is another chance to CREATE your future!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1950 And promoTim<9500 Then promoTim=9950
 EndIf
 ;5. THE PLOT BEGINS
 If gamStory(slot)=5
  If promoTim=<50 Then camFoc(1)=1
  If promoTim>50 And promoTim<325
   Speak(1,3)
   Outline("You've heard how WE sense the future, so tell us",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("how YOU managed to harness the secrets of time?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>350 And promoTim<650
   Speak(2,2)
   Outline("Well, an ancient network of caves was unearthed",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("after we bombed one of our many conquests...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>675 And promoTim<975
   Speak(2,3)
   Outline("Our finest scientists and archaeologists swarmed",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("all over it and uncovered some fascinating info!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(2,3)
   Outline("Scrawled on the walls were crude images of clocks,",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("space shuttles, and astro-navigational co-ordinates!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(2,3)
   Outline("It checked out too! The only question was how could",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("an astronaut exist thousands of years in the PAST?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(2,3)
   Outline("Time travel! We determined that the numbers must have",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("been the co-ordinates of a wormhole near Earth...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(2,1)
   Outline("But to take advantage of it would require a brave",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("and ambitious man, so it all rested in MY hands...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>2275 And promoTim<9500 Then promoTim=9950
 EndIf
 ;6. THE JOURNEY
 If gamStory(slot)=6
  If promoTim=<50 Then camFoc(1)=2
  If promoTim>50 And promoTim<325
   Speak(2,1)
   Outline("It wasn't hard to get the mission off the ground.",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("After my military successes, i called the shots!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>350 And promoTim<650
   Speak(2,2)
   Outline("I oversaw the construction of a space shuttle,",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("and compelled my loyal soldiers to man it with me...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>675 And promoTim<975
   Speak(2,3)
   Outline("Hundreds of men filed into it like Noah's Ark -",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("hoping to be part of an exciting new world!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(2,2)
   Outline("Upon reaching the location of the wormhole, all i",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("remember was the shuttle exploding into pieces!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(2,2)
   Outline("We then hurtled back down to Earth like a meteor",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("shower consisting of dozens of separate jets...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(2,1)
   Outline("You got a lucky escape! Half of us died during that",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("debacle! But those who did survive were rewarded...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(2,3)
   Outline("We emerged to find a fresh new world for us to",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("conquer, and you might say 'the rest is history'...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>2275 And promoTim<9500 Then promoTim=9950
 EndIf
 ;7. WHY COME BACK?
 If gamStory(slot)=7
  If promoTim=<50 Then camFoc(1)=1
  If promoTim>50 And promoTim<325
   Speak(1,2)
   Outline("But why would you want to go to all that trouble?",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("A man obsessed with the past must hate his present!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>350 And promoTim<650
   Speak(2,2)
   Outline("I guess that's true. Our many wars had ravaged the",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("earth's resources, and the damn thing was worthless!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>675 And promoTim<975
   Speak(2,3)
   Outline("But the past? That was ripe for the picking, so i",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("gambled my entire empire on starting again here!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(2,1)
   Outline("What competition could there possibly be? Your",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("primitive people would be swatted like flies!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(2,1)
   Outline("And that's exactly what's happening. Once you're gone,",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("we'll be ruling the world 1'000 years in advance!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1625 And promoTim<9500 Then promoTim=9950
 EndIf
 ;8. WHY DO YOU WANT TO RULE?
 If gamStory(slot)=8
  If promoTim=<50 Then camFoc(1)=1
  If promoTim>50 And promoTim<325
   Speak(1,2)
   Outline("That's HOW you decided to rule the world, but",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("WHY did you feel the need to rule the world?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>350 And promoTim<650
   Speak(2,1)
   Outline("Hypocrites! You're just as bad! Our history books",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("are stained with the blood of YOUR barbaric wars...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>675 And promoTim<975
   Speak(1,2)
   Outline("But you claim to be 'superior' to us? So how come",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("you haven't even eradicated our very worst quality?!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(1,1)
   Outline("A true king isn't the one with the most subjects,",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("he's the one that leads the most to ROYALTY!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(1,1)
   Outline("Who have YOU led to 'royalty'? How many of OUR lives",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("have you taken?! How many of YOURS have you spent?!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(1,1)
   Outline("You claimed to be our Messiah? You could have been",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("so in LIFE, but now you will be so in DEATH!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(1,2)
   Outline("The time is near when your LAST breath will be",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("the FIRST breath for a new era of civilization...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>2275 And promoTim<9500 Then promoTim=9950
 EndIf
 ;20. ANCIENT VICTORY
 If gamStory(slot)=20
  If promoTim=<50 Then camFoc(1)=1
  If promoTim>50 And promoTim<325
   Speak(1,1)
   Outline("It is accomplished! The final territory has been",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("reclaimed and the beast has drawn its last breath!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>350 And promoTim<500
   Speak(2,0) : pSpeaking(2)=0
   Outline("...",rX#(400),rY#(535),30,30,30,250,250,250)
  EndIf
  If promoTim>525 And promoTim<825
   Speak(1,1)
   Outline("We were incredulous when our masters said that you",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("had divinity in you, and even more so when YOU did!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>850 And promoTim<1150
   Speak(1,3)
   Outline("But it has come to pass! You WERE our saviour!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("You were the wall against whom we shaped ourselves...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1175 And promoTim<1475
   Speak(1,3)
   Outline("You made all nations put aside their differences",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("and unite together to defeat a common enemy!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1500 And promoTim<1800
   Speak(1,2)
   Outline("Above all else, you taught us the mistakes of the",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("future! Your wicked tools brought you no happiness...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1825 And promoTim<2125
   Speak(1,1)
   Outline("Your way of life proved to be so self-destructive",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("that we will never again allow it to scorch the earth!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>2150 And promoTim<2450
   Speak(1,3)
   Outline("Instead, your legacy will remind us to cherish that",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("which was worth travelling time and space to steal...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>2450 And promoTim<9500 Then promoTim=9950
 EndIf
 ;21. MILITARY VICTORY
 If gamStory(slot)=21
  If promoTim=<50 Then camFoc(1)=1
  If promoTim>50 And promoTim<325
   Speak(1,3)
   Outline("The mission has been accomplished, General Paramount!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("All 4 corners of the globe have been civilized...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>350 And promoTim<650
   Speak(2,1)
   Outline("Thank God! I would have killed myself if i had to",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("listen to any more of their religious mumbo jumbo!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>675 And promoTim<975
   Speak(1,1)
   Outline("What happened here, sir? Did those animals torture",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("you? They certainly gave us a hard time out there!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(2,1)
   Outline("They tried to TALK me to death! The hypocrites",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("kept bickering with me about the 'futility of war'...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(2,1)
   Outline("The idiots wouldn't accept me as their saviour!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("I could've led them into a new era of prosperity...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(2,1)
   Outline("Instead, they forced me to unleash hell and",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("trample them back into the history books!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(2,1)
   Outline("Now get me down from this God-forsaken wall!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("The world is mine and i've got big plans for it...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>2275 And promoTim<9500 Then promoTim=9950
 EndIf
 ;leave
 If promoTim>10000 Then go=1
 ;mask shaky start
 If gotim=<0 Then Loader("Please Wait","Preparing Cutscene")

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;restore sound
FreeTimer timer
StopChannel chAtmos
ChannelVolume chTheme,1.0
;free entities
FreeEntity wTerrain
FreeEntity cam(1)
FreeEntity camPivot(1)
FreeEntity light
FreeEntity lightPivot
FreeEntity dummy
;remove characters
For cyc=1 To 2
 FreeEntity p(cyc)
 FreeEntity pShadow(cyc)
Next
;proceed
PlaySound sMenuGo
screen=22
If gamStory(slot)=>20 Then screen=6 : gamControl(slot)=0
End Function

;//////////////////////////////////////////////////////////////////////////////
;------------------------------- PROMO TEXT -----------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function DisplayPromo()
 ;introduce widescreen
 If optSubtitles>0 And gamPromo>0 
  y#=60
  If promoTim=<50 Then y#=PercentOf#(60,promoTim*2) 
  If promoTim=>9950 Then y#=PercentOf#(60,(10000-promoTim)*2) 
  Color 0,0,0 : Rect rX#(0),rY#(0),rX#(800),rY#(y#),1
  y#=480
  If promoTim=<50 Then y#=600-PercentOf#(120,promoTim*2) 
  If promoTim=>9950 Then y#=600-PercentOf#(120,(10000-promoTim)*2) 
  Color 0,0,0 : Rect rX#(0),rY#(y#),rX#(800),rY#(600),1
 EndIf 
 ;determine font
 SetFont font(3)
 If GraphicsWidth()=>1024 Then SetFont font(4)
 ;1. WHERE'S PARAMOUNT?
 If gamPromo=1
  If promoTim=<50 Then camFoc(1)=promoActor(2)
  If promoTim>50 And promoTim<325
   Speak(promoActor(2),1)
   Outline("Stop where you are! We've only been here for a",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("week, and i'm already sick of you filthy animals...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),1)
   Outline("We've only got ONE question, and you've only got",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("ONE chance to answer: where's General Paramount?!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(1),3)
   Outline("The Great Serpent is being examined by our finest",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("minds. He holds the key to the Kingdom Of Heaven!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),1)
   Outline("That 'Great Serpent' is OUR 'Great Leader',",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("and we'll make your lives hell until he's found!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),1)
   Outline("Enough of this religious nonsense! Let's make",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("an example out of these morons and move on...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1625 And promoTim<9950 Then promoTim=9950
 EndIf
 ;2. CIVIL WAR
 If gamPromo=2
  If promoTim=<50 Then camFoc(1)=promoActor(2)
  If promoTim>50 And promoTim<325
   Speak(promoActor(2),1)
   Outline("Where do you think you're going? The only battle",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("you have to fight is here in "+mapName$(mapSource)+"!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),1)
   Outline(unitPlural$(charType(pChar(promoActor(2))))+" have been treated as 2nd class citizens",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("ever since we came to this God-forsaken place!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),1)
   Outline("Well, the oppression ends here! We're taking this",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("territory for ourselves whether you like it or not...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(1),3)
   Outline("Don't you think we've got bigger problems than this?!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Come on, we need to present a united front out there...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),1)
   Outline("We ARE 'united' - with The Blessed Visitors!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("They've promised us a better life under their rule...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),1)
   Outline("And all we have to do is end YOUR worthless",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("lives! The time of purification is at hand...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1950 And promoTim<9950 Then promoTim=9950
 EndIf
 ;3. CREATE ANCIENT TRAITOR
 If gamPromo=3
  If promoTim=<50 Then camFoc(1)=promoActor(1)
  If promoTim>50 And promoTim<325
   Speak(promoActor(1),3)
   Outline("What are you doing, friend? You look like you",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("don't know whether you're coming or going!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),1)
   Outline("I know where i'm going all right! I'm getting with",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("the winning team! I've had it with you animals...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),2)
   Outline("These angels came to SAVE our lives, and you're",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("trying to END theirs?! You've all gone mad...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),1)
   Outline("Well, i'm not going down with you! I'd rather",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("slay you all than harm another one of them...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1300 And promoTim<9950 Then promoTim=9950
 EndIf
 ;4. CREATE MILITARY TRAITOR
 If gamPromo=4
  If promoTim=<50 Then camFoc(1)=promoActor(2)
  If promoTim>50 And promoTim<325
   Speak(promoActor(2),1)
   Outline("Where are you going, soldier? The animals",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("are over there, so go and slaughter them!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(1),1)
   Outline("They're not the 'animals', WE ARE! A civilized",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("nation wouldn't kill people for no reason...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(1),3)
   Outline("Why don't we end this barbaric war and co-operate",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("with them? They could help us create the new world!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),1)
   Outline("You're a coward and a hypocrite! You enjoy our",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("comforts, but you won't fight to protect them?!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),1)
   Outline("There's no place for losers like you in our empire!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Go and die alongside the animals you love so much...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1625 And promoTim<9950 Then promoTim=9950
 EndIf
 ;5. CONFRONT EXISTING ANCIENT TRAITOR
 If gamPromo=5
  If promoTim=<50 Then camFoc(1)=promoActor(1)
  If promoTim>50 And promoTim<325
   Speak(promoActor(1),1)
   Outline("STOP! Take a look around you! Why are you waging",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("war against your own people - your own TIME?!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(1),3)
   Outline("It's not too late to turn back the clock!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Return to us and help us defeat these demons...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),3)
   Outline("Why don't YOU see sense and join ME?!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("The things i've seen would blow your mind!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(1),1)
   Outline("Don't be a fool! They're just trying to seduce you!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("I would never sacrifice my life to these snakes...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),1)
   Outline("Nor would i ever return to YOUR pitiful existence!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("I'll be doing you a favour by slitting your throat...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1625 And promoTim<9950 Then promoTim=9950
 EndIf
 ;6. CONFRONT EXISTING MILITARY TRAITOR
 If gamPromo=6
  If promoTim=<50 Then camFoc(1)=promoActor(2)
  If promoTim>50 And promoTim<325
   Speak(promoActor(2),1)
   Outline("When will you end this futile rebellion",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("and resume your place in OUR empire?!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),3)
   Outline("Aren't you tired of living like an animal?",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Don't you miss all the comforts we can offer?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(1),1)
   Outline("There's no 'comfort' in being ruled by a genecidal",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("maniac! Our lives are as disposable as theirs...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(1),1)
   Outline("Your ill-gotten gains are temporary! It's only a",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("matter of time before you destroy yourselves...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(1),3)
   Outline("These people may be humble, but they have their honour!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Why don't you join me and fight for what's RIGHT?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),1)
   Outline("I'm insulted that you would even ask! You're so far",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("gone that i should just put you out of your misery...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1950 And promoTim<9950 Then promoTim=9950
 EndIf
 ;7. ANCIENTS SURRENDER WEAPONS
 If gamPromo=7
  If promoTim=<50 Then camFoc(1)=promoActor(1)
  If promoTim>50 And promoTim<325
   Speak(promoActor(1),3)
   Outline("We come in peace! Look, we have no weapons!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Lay down your own and help end this futile war...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),3)
   Outline("You dare to face the might of OUR forces with",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("your bare hands? I've never seen such courage!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),1)
   Outline("Nor have i ever witnessed such STUPIDITY!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Our mission is worth far more than your lives...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),1)
   Outline("Peace is not an option on THIS battlefield!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("You either die fighting or you die talking...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(1),1)
   Outline("Then the moral high ground has been surrendered!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("He that would harm the harmless is lost forever...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1625 And promoTim<9950 Then promoTim=9950
 EndIf
 ;8. MINEFIELD
 If gamPromo=8
  If promoTim=<50 Then camFoc(1)=promoActor(2)
  If promoTim>50 And promoTim<325
   Speak(promoActor(2),1)
   Outline("Haha! You're like lambs to the slaughter!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("We can beat you without raising a hand...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),1)
   Outline("While you were busy sharpening your swords,",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("we were busy 'spiking' the battlefield!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),1)
   Outline("Every step you take is another step into hell!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("We just have to sit back and watch you burn...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(1),1)
   Outline("You command the flames of hell? Then you",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("really are devils, and we must cast you out!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1300 And promoTim<9950 Then promoTim=9950
 EndIf
 ;9. ANCIENTS ACCUSE MILITARY OF STEALING WEAPONS
 If gamPromo=9
  If promoTim=<50 Then camFoc(1)=promoActor(1)
  If promoTim>50 And promoTim<325
   Speak(promoActor(1),3)
   Outline("Look! The foul invaders take our weapons!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("They give our craftsmen their seal of approval...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(1),1)
   Outline("If only you were so quick to adopt our peaceful",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("nature! You've still got a lot to learn yet...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),1)
   Outline("Do you think any of this crap impresses us?",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Your weapons are TOYS to our generation!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),1)
   Outline("That's about as useful as they are too!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Guns and explosives are so much more civilized...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(1),1)
   Outline("They're useless in YOUR hands, but not in OURS!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Let's show these philistines how we wage war...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1625 And promoTim<9950 Then promoTim=9950
 EndIf
 ;10. MILITARY ACCUSE ANCIENTS OF STEALING WEAPONS
 If gamPromo=10
  If promoTim=<50 Then camFoc(1)=promoActor(2)
  If promoTim>50 And promoTim<325
   Speak(promoActor(2),1)
   Outline("I see you've discovered the benefits of our",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("technology? Too bad you're too stupid to use it!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(1),1)
   Outline("Your artefacts give us the Power Of Thunder!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("They're too powerful to be in YOUR hands...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),1)
   Outline("And they're too advanced to be in YOUR hands!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("You'll probably kill yourselves with the damn things...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),1)
   Outline("If you don't hand them back, we'll take them by",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("force and show you what they can REALLY do!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1300 And promoTim<9950 Then promoTim=9950
 EndIf
 ;11. ANCIENTS POISONED
 If gamPromo=11
  If promoTim=<50 Then camFoc(1)=promoActor(2)
  If promoTim>50 And promoTim<325
   Speak(promoActor(2),1)
   Outline("Hey, what's the matter? You guys look terrible!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Must have been something you ate... or DRANK!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),1)
   Outline("I guess you haven't discovered chemical warfare yet?",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Poisoning your enemy's water supply is textbook stuff!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),1)
   Outline("When will you learn that we're GODS to you people?!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("You can't even eat or drink without our blessing!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(1),1)
   Outline("Foul creatures! You bring diseases with you?!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Then you really are the scourge of this earth...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1300 And promoTim<9950 Then promoTim=9950
 EndIf
 ;12. MILITARY POISONED
 If gamPromo=12
  If promoTim=<50 Then camFoc(1)=promoActor(2)
  If promoTim>50 And promoTim<325
   Speak(promoActor(2),1)
   Outline("Uurrgh! How the hell do you animals survive on",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("the diseased filth that grows in this land?!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(1),1)
   Outline("Haha! Even our food disagrees with you!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Your stomachs are as weak as your bodies...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),1)
   Outline("No, we're not accustomed to eating CRAP!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Everything from your time tastes like poison...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),1)
   Outline("I'm not even sure this place is worth ruling,",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("but we'll do it whether we're healthy or not!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1300 And promoTim<9950 Then promoTim=9950
 EndIf
 ;13. ANCIENTS BULLY LONER
 If gamPromo=13
  If promoTim=<50 Then camFoc(1)=promoActor(2)
  If promoTim>50 And promoTim<325
   Speak(promoActor(2),3)
   Outline("WAIT! I got lost following my unit here!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("You can't wage war against me alone!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),3)
   Outline("It goes against the conventions of battle!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Show a little humanity and let me out of here...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(1),1)
   Outline("You want us to 'show a little humanity'?!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("That's all we've ever asked of YOUR people!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(1),1)
   Outline("You've used every trick in the book to usurp",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("us! For all we know, this is another ploy...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(1),3)
   Outline("Accept this great punishment on behalf of your",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("brothers, and at least you'll die as a martyr...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1625 And promoTim<9950 Then promoTim=9950
 EndIf
 ;14. MILITARY BULLY LONER
 If gamPromo=14
  If promoTim=<50 Then camFoc(1)=promoActor(2)
  If promoTim>50 And promoTim<325
   Speak(promoActor(2),1)
   Outline("Who the hell do you think you are?! You",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("think you can take us on single-handedly?!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),1)
   Outline("Why didn't you stay with the other animals, so",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("that you at least had a CHANCE of surviving?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(1),1)
   Outline("I don't need anybody's help! The spirits of my",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("fallen brothers have empowered me to slay you all...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),1)
   Outline("If you love your 'fallen brothers' so much,",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("we'd be happy to let you join them in hell!",rX#(400),rY#(555),30,30,30,250,250,250)    
  EndIf
  If promoTim>1300 And promoTim<9950 Then promoTim=9950
 EndIf
 ;15. ANCIENTS ATTACK
 If gamPromo=15
  If promoTim=<50 Then camFoc(1)=promoActor(1)
  If promoTim>50 And promoTim<325
   Speak(promoActor(1),1)
   Outline(mapName$(mapTarget)+" belongs to OUR people, and we",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("won't let you sully its land any longer!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),1)
   Outline("For your information, "+mapName$(mapTarget)+" has been",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("civilized - and you're no longer worthy of it!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),1)
   Outline("Although it was good of you to bring the battle to us",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("for once. Our soldiers could use some target practice!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(1),1)
   Outline("We come armed and ready to die! There's nothing",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("we won't do to drive Satan out of this land...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1300 And promoTim<9950 Then promoTim=9950
 EndIf
 ;16. MILITARY ATTACK
 If gamPromo=16
  If promoTim=<50 Then camFoc(1)=promoActor(2)
  If promoTim>50 And promoTim<325
   Speak(promoActor(2),3)
   Outline("You must all lay down your lives for the greater",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("good. It's time for "+mapName$(mapTarget)+" to be civilized...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(1),1)
   Outline(mapName$(mapTarget)+" already IS civilized! It's YOU",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("that have brought an evil spirit to this land...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(1),1)
   Outline("But you can rest assured that we'll lay down our lives,",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("because there's nothing we won't do to defend our home!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),1)
   Outline("Don't you get it yet?! This isn't a 'disagreement'.",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("It's not even a 'fight'. This is an EXTERMINATION!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1300 And promoTim<9950 Then promoTim=9950
 EndIf
 ;17. ANCIENTS PENULTIMATE BATTLE
 If gamPromo=17
  If promoTim=<50 Then camFoc(1)=promoActor(1)
  If promoTim>50 And promoTim<325
   Speak(promoActor(1),1)
   Outline("It's all over! "+mapName$(mapTarget)+" is all that remains",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("of your pitiful attempt to enslave our world...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(1),3)
   Outline("It's only a matter of time before we take that back",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("too. Give up on your futile war before it's too late!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),1)
   Outline("NEVER! This war hasn't even started yet!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline(mapName$(mapTarget)+" is where the backlash begins...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),1)
   Outline("From this humble outpost, we'll launch a ferocious",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("attack that will resonate around the world!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(1),1)
   Outline("Then this really is the end for you! You leave",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("us no choice but to exterminate you completely...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1625 And promoTim<9950 Then promoTim=9950
 EndIf
 ;18. MILITARY'S PENULTIMATE BATTLE
 If gamPromo=18
  If promoTim=<50 Then camFoc(1)=promoActor(2)
  If promoTim>50 And promoTim<325
   Speak(promoActor(2),1)
   Outline("The time has come! "+mapName$(mapTarget)+" is all that",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("stands between us and world domination...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),3)
   Outline("Submit to us and become part of the future instead of",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("the past! Surely you know there's no way out now?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(1),1)
   Outline("Death before dishonour! We could NEVER surrender",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("to your regime now that we know what you stand for...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(1),1)
   Outline(mapName$(mapTarget)+" may be all we have, but it's all we",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("need to keep the spirit of our empire alive!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),1)
   Outline("Well, it'll only be alive for a few more minutes!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("You're about to be consigned to the history books...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1625 And promoTim<9950 Then promoTim=9950
 EndIf
 ;19. WHERE'S PARAMOUNT (AGAIN)?
 If gamPromo=19
  If promoTim=<50 Then camFoc(1)=promoActor(2)
  If promoTim>50 And promoTim<325
   Speak(promoActor(2),1)
   Outline("Many years have passed since we demanded to know where",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("General Paramount is, and you still haven't co-operated!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),1)
   Outline("We know you dragged him from the wreckage. Don't you",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("realize that you're dealing with your future ruler?!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(1),1)
   Outline("Unlike you, The Great Serpent has learnt his lesson!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("He's no longer the warmonger that you worshipped...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(1),3)
   Outline("His physical frame is deteriorating, and it will",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("soon give way to the butterfly of PEACE!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),1)
   Outline("You better pray we don't find him, because he'll",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("unleash HELL once he takes up his mighty throne!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If promoTim>1625 And promoTim<9950 Then promoTim=9950
 EndIf
 ;restore original camera
 If promoTim>10000
  gamPromoTim(slot,gamPromo)=10
  battleState=0
  camFoc(1)=camOldFoc(1)
  camType=camShortcut(optCamera)
  pControlTim(camFoc(1))=100
 EndIf
End Function

;-----------------------------------------------------------------
;////////////////////// RELATED FUNCTIONS ////////////////////////
;-----------------------------------------------------------------

;PREPARE TO SPEAK
Function Speak(cyc,expression) ;-1=character default, 0=maintain previous
 ;set camera on character
 camFoc(1)=cyc : camType=9
 ;change expression
 pSpeaking(cyc)=1
 If expression>0 Then pEyes(cyc)=expression
End Function

;LOAD ACTORS
Function LoadActors()
 For cyc=1 To 2
  ;model & sequences
  p(cyc)=LoadAnimMesh("Characters/Units/"+unitModel$(charType(pChar(cyc)))+"/"+unitModel$(charType(pChar(cyc)))+".3ds")
  pSeq(cyc,600)=LoadAnimSeq(p(cyc),"Characters/Sequences/Standard.3ds")
  If cyc=1
   pSeq(cyc,1)=ExtractAnimSeq(p(cyc),0,40,pSeq(cyc,600))
   pSeq(cyc,2)=ExtractAnimSeq(p(cyc),5225,5305,pSeq(cyc,600))
  EndIf
  If cyc=2
   pSeq(cyc,1)=ExtractAnimSeq(p(cyc),5315,5375,pSeq(cyc,600))
   pSeq(cyc,2)=ExtractAnimSeq(p(cyc),5315,5375,pSeq(cyc,600))
  EndIf
  ;dress model
  GetLimbs(cyc)
  ApplyHairstyle(cyc,charHairStyle(pChar(cyc)))
  ApplySkin(cyc,pChar(cyc)) 
  ;scar victim
  If cyc=2
   For limb=1 To 40
    If pLimb(cyc,limb)>0
     If limb=<2 Or limb=>37 Then EntityTexture pLimb(cyc,limb),tFaceScar(Rnd(1,3)),0,5
     If limb=3 Then EntityTexture pLimb(cyc,limb),tBodyScar(Rnd(1,4)),0,5
     If limb=>4 And limb=<29 Then EntityTexture pLimb(cyc,limb),tArmScar(Rnd(1,4)),0,5
     If limb=>30 And limb=<36 Then EntityTexture pLimb(cyc,limb),tLegScar(Rnd(1,4)),0,5
    EndIf
   Next
  EndIf
  ;shiny knights
  If charType(pChar(cyc))=2
   For limb=3 To 36
    If pLimb(cyc,limb)>0 
     EntityShininess pLimb(cyc,limb),0.35
    EndIf
    EntityShininess FindChild(p(cyc),"Helmet"),0.35 
   Next
  EndIf
  ;remove weapons
  For v=1 To weapList
   HideEntity FindChild(p(cyc),weapFile$(v))
  Next
  HideEntity FindChild(p(cyc),"Arrow")
  ;position
  If cyc=1 Then pX#(cyc)=-144 : pY#(cyc)=97 : pZ#(cyc)=-746 : pA#(cyc)=105
  If cyc=2 Then pX#(cyc)=-182 : pY#(cyc)=94.25 : pZ#(cyc)=-764 : pA#(cyc)=331
  PositionEntity p(cyc),pX#(cyc),pY#(cyc),pZ#(cyc)
  RotateEntity p(cyc),0,pA#(cyc),0
  If cyc=2 Then scaler#=0.03 Else scaler#=charHeight(pChar(cyc))*0.0025 
  ScaleEntity p(cyc),0.34+scaler#,0.34+scaler#,0.34+scaler#
  Animate p(cyc),1,0.2,pSeq(cyc,1),0
  pEyes(cyc)=2 : pOldEyes(cyc)=-1
  pState(cyc)=0
  ;shadows
  pShadow(cyc)=LoadSprite("World/Sprites/Shadow.png",12)
  ScaleSprite pShadow(cyc),10,10
  RotateEntity pShadow(cyc),90,0,0
  SpriteViewMode pShadow(cyc),2
  EntityAlpha pShadow(cyc),0.2
  If optShadows=0 Then EntityAlpha pShadow(cyc),0
  PositionEntity pShadow(cyc),pX#(cyc),pY#(cyc)+0.2,pZ#(cyc) 
 Next
End Function

;RESET EXPRESSIONS
Function ResetExpressions(cyc) 
 pOldEyes(cyc)=pEyes(cyc)
 If battleState=0 Then pEyes(cyc)=2
 If battleState=1 And battleWinner=pTeam(cyc) Then pEyes(cyc)=3
 If battleState=1 And battleWinner<>pTeam(cyc) Then pEyes(cyc)=1 
 pSpeaking(cyc)=0
End Function

;FACIAL EXPRESSIONS
Function FacialExpressions(cyc)
 ;eye expressions
 If pEyes(cyc)<>pOldEyes(cyc) And pEyes(cyc)>0
  EntityTexture pLimb(cyc,1),tEyes(pEyes(cyc)),0,3
  pOldEyes(cyc)=pEyes(cyc)
 EndIf
 ;mouth expressions
 If pSpeaking(cyc)=1
  randy=Rnd(0,3)
  If randy=0 Then pMouth(cyc)=Rnd(-2,5)
  If pMouth(cyc)<0 Then pMouth(cyc)=0
  EntityTexture pLimb(cyc,1),tMouth(pMouth(cyc)),0,4
 EndIf
 If pSpeaking(cyc)=0 And pMouth(cyc)>0
  pMouth(cyc)=0
  EntityTexture pLimb(cyc,1),tMouth(0),0,4
 EndIf
End Function

;RISK STORY SEGMENT
Function RiskStory()
 ;assess urgency
 urgency=CountAreas(1)
 If CountAreas(2)<CountAreas(1) Then urgency=CountAreas(2)
 pages=8-gamStory(slot)
 ;deliver episode
 randy=Rnd(0,3)  
 If (randy=0 Or urgency=<pages Or gamStory(slot)=0) And optStory(slot)=2
  gamStory(slot)=gamStory(slot)+1
  If gamStory(slot)=>1 And gamStory(slot)=<8 Then screen=51
 EndIf
 ;ending
 If CountAreas(2)=0 Then gamStory(slot)=20 : screen=51
 If CountAreas(1)=0 Then gamStory(slot)=21 : screen=51
End Function