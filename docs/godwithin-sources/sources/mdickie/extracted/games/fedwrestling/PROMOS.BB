;------------------------ FEDERATION ONLINE PROMO MATERIAL ------------------------------
;SPEECH BUBBLES
Function Speech(actor,script)
 ;init
 If promotim<promoLength(promo)
  If wX#(actor1)<wX#(actor2) And pControl(actor1)=0 Then pDir(actor1)=0
  If wX#(actor1)>wX#(actor2) And pControl(actor1)=0 Then pDir(actor1)=1
  If wX#(actor2)<wX#(actor1) And pControl(actor2)=0 Then pDir(actor2)=0
  If wX#(actor2)>wX#(actor1) And pControl(actor2)=0 Then pDir(actor2)=1
 EndIf
 pSpeaking(actor)=0
 SetFont font1
 Color 0,0,0
;------------ Promo 1 (Introducing Federation Online) -------------
If script=1 
 If actor=actor1 And promotim>3000 And promotim<3300
  If promotim<3250 And play1=0 Then Pop(0,2,1) : play1=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Welcome to the first EVER night",1,1
  Text pX#(actor),pZ(actor)-115,"of Federation Online - the show",1,1
  Text pX#(actor),pZ(actor)-100,"that will revolutionize wrestling!",1,1
 EndIf
 If actor=actor1 And promotim>2450 And promotim<2950
  If promotim<2800 And play2=0 Then Pop(0,3,1) : play2=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Starting up a new wrestling show",1,1
  Text pX#(actor),pZ(actor)-130,"has never been easy. It's almost",1,1
  Text pX#(actor),pZ(actor)-115,"impossible to get a TV deal. But",1,1
  Text pX#(actor),pZ(actor)-100,"don't worry because this is no",1,1
  Text pX#(actor),pZ(actor)-85, "ordinary wrestling promotion...",1,1
 EndIf
 If actor=actor1 And promotim>1900 And promotim<2400
  If promotim<2200 And play3=0 Then Pop(0,2,1) : play3=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Not only will this show travel",1,1
  Text pX#(actor),pZ(actor)-130,"to arenas all over the world, but",1,1
  Text pX#(actor),pZ(actor)-115,"we'll also be transmitting to",1,1
  Text pX#(actor),pZ(actor)-100,"millions of homes via live",1,1
  Text pX#(actor),pZ(actor)-85, "WEBCASTS every week!!!",1,1
 EndIf
 If actor=actor1 And promotim>1650 And promotim<1850
  If promotim<1800 And play4=0 Then Pop(0,6,1) : play4=1
  If pControl(actor)=0 Then pSpeaking(actor)=2
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-123,"In fact, we're broadcasting NOW!",1,1
  Text pX#(actor),pZ(actor)-103,"Say hello to the world, people!",1,1
 EndIf
 If actor=actor1 And promotim>1100 And promotim<1600
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"OK. A little less conversation,",1,1
  Text pX#(actor),pZ(actor)-130,"a little more ACTION! We've got",1,1
  Text pX#(actor),pZ(actor)-115,"a very special opening match",1,1
  Text pX#(actor),pZ(actor)-100,"for you tonight. Many wrestlers",1,1
  Text pX#(actor),pZ(actor)-85, "wanted to join Federation Online...",1,1
 EndIf
 If actor=actor1 And promotim>550 And promotim<1050
  If pControl(actor)=0 Then pSpeaking(actor)=1
  If promotim<750 And play5=0 Then Pop(0,5,1) : play5=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"100's of hopefuls camped out all",1,1
  Text pX#(actor),pZ(actor)-130,"night for a try out. 4 such guys",1,1
  Text pX#(actor),pZ(actor)-115,"are here now. However, only 1",1,1
  Text pX#(actor),pZ(actor)-100,"man can be signed to a lucrative",1,1
  Text pX#(actor),pZ(actor)-85, "12 MONTH CONTRACT...",1,1
 EndIf
 If actor=actor1 And promotim>0 And promotim<500
  If pControl(actor)=0 Then pSpeaking(actor)=4
  If promotim<100 And play6=0 Then Pop(0,2,1) : play6=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"The surivor of this 4-way hardcore",1,1
  Text pX#(actor),pZ(actor)-130,"brawl will get that contract.",1,1
  Text pX#(actor),pZ(actor)-115,"Let's see who wants it most. Good",1,1
  Text pX#(actor),pZ(actor)-100,"luck to our contestants, and please",1,1
  Text pX#(actor),pZ(actor)-85, "enjoy the show! Ring that bell...",1,1
 EndIf
EndIf
;------------ Promo 2 (Introducing A NEW STAR) -------------
If script=2
 If actor=actor2 And promotim>1350 And promotim<1700
  If promotim<1450 And play1=0 Then Pop(0,2,1) : play1=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"I've got the honour of breaking",1,1
  Text pX#(actor),pZ(actor)-115,"you in, son. Your first pro",1,1
  Text pX#(actor),pZ(actor)-100,"match is against me!",1,1
 EndIf
 If actor=actor2 And promotim>1170 And promotim<1300
  If pControl(actor)=0 Then pSpeaking(actor)=3
  DrawImage gBubble(3),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-115,"What's your name, son?",1,1
 EndIf
 If actor=actor1 And promotim>1020 And promotim<1120
  If promotim<1070 And play3=0 Then Pop(0,5,1) : play3=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(3),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-115,pName$(actor)+"!",1,1
 EndIf
 If actor=actor2 And promotim>550 And promotim<1000
  If promotim<700 And play4=0 Then Pop(0,2,1) : play4=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,pName$(actor1)+"?!",1,1
  Text pX#(actor),pZ(actor)-130,"Are you kidding me?! I didn't",1,1
  Text pX#(actor),pZ(actor)-115,"get where i am today with a",1,1
  Text pX#(actor),pZ(actor)-100,"stupid name like that! Oh, it",1,1
  Text pX#(actor),pZ(actor)-85, "doesn't matter anyway...",1,1
 EndIf
 If actor=actor2 And promotim>0 And promotim<500
  If promotim<400 And play5=0 Then Pop(0,6,1) : play5=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"You look strictly smalltime to",1,1
  Text pX#(actor),pZ(actor)-130,"me and these fans. You're name",1,1
  Text pX#(actor),pZ(actor)-115,"ain't gonna change that. Once a",1,1
  Text pX#(actor),pZ(actor)-100,"loser always a loser. OK, lets",1,1
  Text pX#(actor),pZ(actor)-85, "get your career off to BAD start!",1,1
 EndIf
EndIf
;------------ Promo 3 (We don't like you!) -------------
If script=3
 If actor=actor2 And promotim>1500 And promotim<2050
  If promotim<1800 And play1=0 Then Pop(0,3,1) : play1=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Poor Bob. You had to beat on him",1,1
  Text pX#(actor),pZ(actor)-130,"didn't you! You had to show off",1,1
  Text pX#(actor),pZ(actor)-115,"to all these fans, like the rookie",1,1
  Text pX#(actor),pZ(actor)-100,"you are, and ruin a good wrestler's",1,1
  Text pX#(actor),pZ(actor)-85, "track record in the process...",1,1
 EndIf
 If actor=actor2 And promotim>950 And promotim<1450
  If promotim<1100 And play2=0 Then Pop(0,5,1) : play2=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Let's make one thing clear. Nobody",1,1
  Text pX#(actor),pZ(actor)-130,"in the back likes you. You had",1,1
  Text pX#(actor),pZ(actor)-115,"your little 'contract match' and",1,1
  Text pX#(actor),pZ(actor)-100,"got yourself a career. We all had",1,1
  Text pX#(actor),pZ(actor)-85, "to spend years earning our places!",1,1
 EndIf
 If actor=actor2 And promotim>400 And promotim<900
  If promotim<600 And play3=0 Then Pop(0,2,1) : play3=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"When Bob feels better we're going",1,1
  Text pX#(actor),pZ(actor)-130,"to teach you some respect. Next",1,1
  Text pX#(actor),pZ(actor)-115,"week, at Big BumpZ, there'll be a",1,1
  Text pX#(actor),pZ(actor)-100,"tag match! Me and Bob against you",1,1
  Text pX#(actor),pZ(actor)-85, "and... whoever else will help you.",1,1
 EndIf
 If actor=actor2 And promotim>0 And promotim<350
  If pControl(actor)=0 Then pSpeaking(actor)=4
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Until then i guess i'll have to",1,1
  Text pX#(actor),pZ(actor)-115,"settle for this singles match.",1,1
  Text pX#(actor),pZ(actor)-100,"Ring the bell! Let me at him...",1,1
 EndIf
EndIf
;------------ Promo 4 (I'll be your partner) -------------
If script=4
 If actor=actor1 And promotim>1150 And promotim<1700
  If promotim<1250 And play1=0 Then Pop(0,5,1) : play1=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"What you two said last week is",1,1
  Text pX#(actor),pZ(actor)-130,"true. A lot of the guys backstage",1,1
  Text pX#(actor),pZ(actor)-115,"resent the fact that this new guy",1,1
  Text pX#(actor),pZ(actor)-100,"got his big break with one match.",1,1
  Text pX#(actor),pZ(actor)-85, "Personally, i'm not bothered...",1,1
 EndIf
 If actor=actor1 And promotim>600 And promotim<1100
  If promotim<800 And play2=0 Then Pop(0,3,1) : play2=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"What bothers me is that you guys",1,1
  Text pX#(actor),pZ(actor)-130,"arranged this tag match hoping",1,1
  Text pX#(actor),pZ(actor)-115,"that nobody would step up. Hoping",1,1
  Text pX#(actor),pZ(actor)-100,"that it would turn into an ugly",1,1
  Text pX#(actor),pZ(actor)-85, "handicap match. Well, sorry guys.",1,1
 EndIf
 If actor=actor1 And promotim>400 And promotim<550
  If promotim<500 And play3=0 Then Pop(0,2,1) : play3=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(3),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-115,"I'M going to be his tag partner!",1,1
 EndIf
 If actor=actor2 And promotim>0 And promotim<350
  If promotim<300 And play4=0 Then Pop(0,3,1) : play4=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Ha! You're a pathetic woman!",1,1
  Text pX#(actor),pZ(actor)-115,"As far as talent goes, it's still",1,1
  Text pX#(actor),pZ(actor)-100,"a handicap match! Let's go...",1,1
 EndIf
EndIf
;------------ Promo 5 (Let the Inter tournament begin!) -------------
If script=5
 If actor=actor1 And promotim>1750 And promotim<2200
  If promotim<1900 And play2=0 Then Pop(0,2,1) : play2=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"I've decided to introduce a new",1,1
  Text pX#(actor),pZ(actor)-130,"championship to Federation Online.",1,1
  Text pX#(actor),pZ(actor)-115,"We already have a World champ",1,1
  Text pX#(actor),pZ(actor)-100,"and Tag champs, but soon we",1,1
  Text pX#(actor),pZ(actor)-85, "will also have an 'Inter' champ!",1,1
 EndIf
 If actor=actor1 And promotim>1450 And promotim<1700
  If promotim<1550 And play3=0 Then Pop(0,5,1) : play3=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"A secondary belt that honours the",1,1
  Text pX#(actor),pZ(actor)-115,"best of the young guys. A solid",1,1
  Text pX#(actor),pZ(actor)-100,"stepping stone to greater things.",1,1
 EndIf
 If actor=actor1 And promotim>1150 And promotim<1400
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-123,"The first Inter champion will be",1,1
  Text pX#(actor),pZ(actor)-103,"decided by an 8-man tournament!",1,1
 EndIf
 If actor=actor1 And promotim>750 And promotim<1100
  If promotim<850 And play4=0 Then Pop(0,5,1) : play4=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"The first round will take place",1,1
  Text pX#(actor),pZ(actor)-130,"tonight in this very ring! The",1,1
  Text pX#(actor),pZ(actor)-115,"next rounds will take place in",1,1
  Text pX#(actor),pZ(actor)-100,"the coming weeks, culminating in",1,1
  Text pX#(actor),pZ(actor)-85, "the final at The Idigicon Centre!",1,1
 EndIf
 If actor=actor1 And promotim>200 And promotim<700
  If promotim<400 And play5=0 Then Pop(0,3,1) : play5=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"I want this tournament to be clean.",1,1
  Text pX#(actor),pZ(actor)-130,"The first Inter champ will be the",1,1
  Text pX#(actor),pZ(actor)-115,"greatest wrestler - not a brawler.",1,1
  Text pX#(actor),pZ(actor)-100,"The refs are under strict orders",1,1
  Text pX#(actor),pZ(actor)-85, "to DISQUALIFY any dirty players!",1,1
 EndIf
 If actor=actor1 And promotim>0 And promotim<150
  If promotim<80 And play6=0 Then Pop(0,2,1) : play6=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-123,"You 2 bear that in mind...",1,1
  Text pX#(actor),pZ(actor)-103,"Let the tournament begin!!!",1,1
 EndIf
EndIf
;------------ Promo 6 (The Final!) -------------
If script=6
 If actor=actor1 And promotim>1250 And promotim<1450
  If promotim<1300 And play1=0 Then Pop(0,5,1) : play1=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-123,"You made it to the final as well?",1,1
  Text pX#(actor),pZ(actor)-103,"This could be awkward...",1,1
 EndIf
 If actor=actor2 And promotim>900 And promotim<1200
  If promotim<1100 And play2=0 Then Pop(0,2,1) : play2=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"I guess we're the 2 best wrestlers",1,1
  Text pX#(actor),pZ(actor)-115,"at this level! Hey, we proved that",1,1
  Text pX#(actor),pZ(actor)-100,"when we tagged at Big BumpZ...",1,1
 EndIf
 If actor=actor1 And promotim>550 And promotim<850
  If promotim<700 And play3=0 Then Pop(0,3,1) : play3=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"I'm sorry but i really need to win",1,1
  Text pX#(actor),pZ(actor)-115,"this final and take that Inter title.",1,1
  Text pX#(actor),pZ(actor)-100,"I'm not going to go easy on you...",1,1
 EndIf
 If actor=actor2 And promotim>0 And promotim<500
  If promotim<100 And play5=0 Then Pop(0,5,1) : play5=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Me neither! As a woman, it would",1,1
  Text pX#(actor),pZ(actor)-130,"mean so much for me to win a",1,1
  Text pX#(actor),pZ(actor)-115,"man's championship. At least",1,1
  Text pX#(actor),pZ(actor)-100,"it's a clean match-up. We don't",1,1
  Text pX#(actor),pZ(actor)-85, "have to brutalize each other...",1,1
 EndIf
EndIf
;------------ Promo 7 (The Inter Champion!) -------------
If script=7
 If actor=actor1 And promotim>1450 And promotim<1750
  If promotim<1550 And play2=0 Then Pop(0,2,1) : play2=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Ladies and gentlemen, you're in",1,1
  Text pX#(actor),pZ(actor)-115,"the presence of the first ever",1,1
  Text pX#(actor),pZ(actor)-100,"Inter champ, "+pName$(actor1)+"!",1,1
 EndIf
 If actor=actor1 And promotim>900 And promotim<1400
  If promotim<1100 And play5=0 Then Pop(0,6,1) : play5=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Last night, i electrified The",1,1
  Text pX#(actor),pZ(actor)-130,"Idigicon Centre by crushing my",1,1
  Text pX#(actor),pZ(actor)-115,"opponent. To show there's no",1,1
  Text pX#(actor),pZ(actor)-100,"hard feelings, i'm letting her",1,1
  Text pX#(actor),pZ(actor)-85, "her tag with me here tonight!",1,1
 EndIf
 If actor=actor2 And promotim>550 And promotim<850
  If promotim<700 And play3=0 Then Pop(0,5,1) : play3=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Letting me?! You only just beat me.",1,1
  Text pX#(actor),pZ(actor)-115,"Don't let the success go to your",1,1
  Text pX#(actor),pZ(actor)-100,"head! On another night...",1,1
 EndIf
 If actor=actor1 And promotim>0 And promotim<540
  If promotim<200 And play6=0 Then Pop(0,3,1) : play6=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"On another night what? You would",1,1
  Text pX#(actor),pZ(actor)-130,"have beaten me? Forget about it!",1,1
  Text pX#(actor),pZ(actor)-115,"Nobody here can beat me! I'm the",1,1
  Text pX#(actor),pZ(actor)-100,"king of the Intermediate level!",1,1
  Text pX#(actor),pZ(actor)-85, "Shut up and lets win this match.",1,1
 EndIf
EndIf
;------------ Promo 8 (Bull asks for a shot) -------------
If script=8
 If actor=actor1 And promotim>1350 And promotim<1750
  If promotim<1550 And play2=0 Then Pop(0,2,1) : play2=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Tonight is my first Inter title",1,1
  Text pX#(actor),pZ(actor)-115,"defence! I'm going to prove that",1,1
  Text pX#(actor),pZ(actor)-100,"i deserve this championship!",1,1
 EndIf
 If actor=actor2 And promotim>800 And promotim<1300
  If promotim<1050 And play5=0 Then Pop(0,5,1) : play5=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Well if that's the case then i'm",1,1
  Text pX#(actor),pZ(actor)-130,"going to be wrestling you at the",1,1
  Text pX#(actor),pZ(actor)-115,"History pay-per-view! I'm booked",1,1
  Text pX#(actor),pZ(actor)-100,"to face the winner of this match",1,1
  Text pX#(actor),pZ(actor)-85, "at the end of the month...",1,1
 EndIf
 If actor=actor1 And promotim>550 And promotim<750
  If promotim<700 And play3=0 Then Pop(0,3,1) : play3=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-123,"You're too old! This title is for",1,1
  Text pX#(actor),pZ(actor)-103,"the hottest new wrestling talent...",1,1
 EndIf
 If actor=actor2 And promotim>0 And promotim<500
  If promotim<200 And play6=0 Then Pop(0,2,1) : play6=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Yeah? Well to prove that you are",1,1
  Text pX#(actor),pZ(actor)-130,"the 'hottest new talent' you have",1,1
  Text pX#(actor),pZ(actor)-115,"to test yourself against a great",1,1
  Text pX#(actor),pZ(actor)-100,"veteran like me! Now let's see",1,1
  Text pX#(actor),pZ(actor)-85, "who's going to History...",1,1
 EndIf
EndIf
;------------ Promo 9 (Monica turns) -------------
If script=9
 If actor=actor2 And promotim>1800 And promotim<2000
  If promotim<1900 And play2=0 Then Pop(0,5,1) : play2=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-123,"I'm so glad you 'let' me tag with",1,1
  Text pX#(actor),pZ(actor)-103,"you again. It's such an honour...",1,1
 EndIf
 If actor=actor2 And promotim>1250 And promotim<1750
  If promotim<1450 And play5=0 Then Pop(0,3,1) : play5=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"But you know what, since you're",1,1
  Text pX#(actor),pZ(actor)-130,"the 'king of the Inter division'",1,1
  Text pX#(actor),pZ(actor)-115,"i don't think you need me. I",1,1
  Text pX#(actor),pZ(actor)-100,"think i'll join their side and",1,1
  Text pX#(actor),pZ(actor)-85, "make this a 3 on 1 handicap!",1,1
 EndIf
 If actor=actor1 And promotim>900 And promotim<1200
  If promotim<1100 And play1=0 Then Pop(0,6,1) : play1=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"What?! You can't do that! I've got",1,1
  Text pX#(actor),pZ(actor)-115,"a big match next week! I can't",1,1
  Text pX#(actor),pZ(actor)-100,"take a 3 on 1 beating!!!",1,1
 EndIf
 If actor=actor2 And promotim>350 And promotim<850
  If promotim<500 And play3=0 Then Pop(0,2,1) : play3=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"You're right, you have got a",1,1
  Text pX#(actor),pZ(actor)-130,"BIG match next week - and it",1,1
  Text pX#(actor),pZ(actor)-115,"just got bigger because i will",1,1
  Text pX#(actor),pZ(actor)-100,"be competing as well! It'll be",1,1
  Text pX#(actor),pZ(actor)-85, "a three-way title match!",1,1
 EndIf
 If actor=actor2 And promotim>0 And promotim<300
  If promotim<200 And play4=0 Then Pop(0,6,1) : play4=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"And unlike our last bout it'll be",1,1
  Text pX#(actor),pZ(actor)-115,"HARDCORE rules! Nothing will stop",1,1
  Text pX#(actor),pZ(actor)-100,"me and Bull from crushing you!!!",1,1
 EndIf
EndIf
;------------ Promo 10 (Bull wants to tag) -------------
If script=10
 If actor=actor2 And promotim>950 And promotim<1450
  If promotim<1300 And play5=0 Then Pop(0,5,1) : play5=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"You can really wrestle! I guess",1,1
  Text pX#(actor),pZ(actor)-130,"you do deserve that Inter title.",1,1
  Text pX#(actor),pZ(actor)-115,"But why stop there? Tag with me!",1,1
  Text pX#(actor),pZ(actor)-100,"We could get a tag belt around",1,1
  Text pX#(actor),pZ(actor)-85, "your waist as well...",1,1
 EndIf
 If actor=actor2 And promotim>600 And promotim<900
  If promotim<800 And play1=0 Then Pop(0,6,1) : play1=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Federation Online begins a UK",1,1
  Text pX#(actor),pZ(actor)-115,"tour next week. Let's put our",1,1
  Text pX#(actor),pZ(actor)-100,"names down for a tag match!",1,1
 EndIf
 If actor=actor1 And promotim>0 And promotim<500
  If promotim<200 And play3=0 Then Pop(0,2,1) : play3=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"OK. I could use some experience",1,1
  Text pX#(actor),pZ(actor)-130,"on the tag circuit - and the UK",1,1
  Text pX#(actor),pZ(actor)-115,"tour would be the ideal time.",1,1
  Text pX#(actor),pZ(actor)-100,"Let's see if we can do it! I've",1,1
  Text pX#(actor),pZ(actor)-85, "got this Inter match now though.",1,1
 EndIf
EndIf
;------------ Promo 11 (Bull got tag contendership) -------------
If script=11
 If actor=actor1 And promotim>350 And promotim<850
  If promotim<550 And play5=0 Then Pop(0,2,1) : play5=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Alright! I pulled a few strings",1,1
  Text pX#(actor),pZ(actor)-130,"and got us this tag contendership",1,1
  Text pX#(actor),pZ(actor)-115,"match. The winners of this bout",1,1
  Text pX#(actor),pZ(actor)-100,"get to face the champs at the",1,1
  Text pX#(actor),pZ(actor)-85, "UK tour's finale in 2 weeks!",1,1
 EndIf
 If actor=actor2 And promotim>0 And promotim<300
  If promotim<120 And play1=0 Then Pop(0,3,1) : play1=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Don't get too excited, boys.",1,1
  Text pX#(actor),pZ(actor)-115,"Everybody knows that WE are",1,1
  Text pX#(actor),pZ(actor)-100,"the number 1 tag team here...",1,1
 EndIf
EndIf
;------------ Promo 12 (Inter means international) -------------
If script=12
 If actor=actor2 And promotim>350 And promotim<850
  If promotim<550 And play5=0 Then Pop(0,2,1) : play5=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"You shouldn't have brought that",1,1
  Text pX#(actor),pZ(actor)-130,"Inter title to my country, mate!",1,1
  Text pX#(actor),pZ(actor)-115,"When you're here that title",1,1
  Text pX#(actor),pZ(actor)-100,"doesn't stand for intermediate,",1,1
  Text pX#(actor),pZ(actor)-85, "it stands for INTERNATIONAL!",1,1
 EndIf
 If actor=actor2 And promotim>0 And promotim<300
  If promotim<120 And play1=0 Then Pop(0,6,1) : play1=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"And you're no international",1,1
  Text pX#(actor),pZ(actor)-115,"wrestler. That belt belongs",1,1
  Text pX#(actor),pZ(actor)-100,"to a wrestler like me...",1,1
 EndIf
EndIf
;------------ Promo 13 (Tag Championship) -------------
If script=13
 If actor=actor1 And promotim>550 And promotim<850
  If promotim<700 And play1=0 Then Pop(0,3,1) : play1=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"You've gotta laugh! They gave us",1,1
  Text pX#(actor),pZ(actor)-115,"a has-been and a never-will-be!",1,1
  Text pX#(actor),pZ(actor)-100,"What a pathetic odd couple...",1,1
 EndIf
 If actor=actor1 And promotim>0 And promotim<500
  If promotim<200 And play2=0 Then Pop(0,3,1) : play2=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"We're a professional team - and",1,1
  Text pX#(actor),pZ(actor)-130,"champions to boot. A couple of",1,1
  Text pX#(actor),pZ(actor)-115,"3rd rate singles wrestlers can't",1,1
  Text pX#(actor),pZ(actor)-100,"beat us! Man, this tour is",1,1
  Text pX#(actor),pZ(actor)-85, "turning out to be a vacation!",1,1
 EndIf
EndIf
;------------ Promo 14 (Introducing the Cons) -------------
If script=14
 If actor=actor1 And promotim>1800 And promotim<2100
  If promotim<1950 And play1=0 Then Pop(0,5,1) : play1=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Oh man, is this what the talent",1,1
  Text pX#(actor),pZ(actor)-115,"is like on the tag scene?",1,1
  Text pX#(actor),pZ(actor)-100,"Look at these guys...",1,1
 EndIf
 If actor=actor2 And promotim>1250 And promotim<1750
  If promotim<1550 And play2=0 Then Pop(0,3,1) : play2=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"I'll level with ya. We're from",1,1
  Text pX#(actor),pZ(actor)-130,"the state penn. We're serious",1,1
  Text pX#(actor),pZ(actor)-115,"thugs! We've been signed as",1,1
  Text pX#(actor),pZ(actor)-100,"free talent. We get to fight",1,1
  Text pX#(actor),pZ(actor)-85, "here a couple of times a week.",1,1
 EndIf
 If actor=actor1 And promotim>900 And promotim<1200
  If promotim<1050 And play3=0 Then Pop(0,5,1) : play3=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Times must be hard. Mat Dickie",1,1
  Text pX#(actor),pZ(actor)-115,"is signing convicted criminals",1,1
  Text pX#(actor),pZ(actor)-100,"now? I don't like this...",1,1
 EndIf
 If actor=actor2 And promotim>350 And promotim<850
  If promotim<500 And play4=0 Then Pop(0,3,1) : play4=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"It's a sweet deal. Gets us out",1,1
  Text pX#(actor),pZ(actor)-130,"of our cells. What would make",1,1
  Text pX#(actor),pZ(actor)-115,"it sweeter is that gold of",1,1
  Text pX#(actor),pZ(actor)-100,"yours. If we're the champs, we",1,1
  Text pX#(actor),pZ(actor)-85, "spend more time out of prison!",1,1
 EndIf
 If actor=actor2 And promotim>0 And promotim<300
  If promotim<150 And play5=0 Then Pop(0,3,1) : play5=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"That's all we care about. We're",1,1
  Text pX#(actor),pZ(actor)-115,"gonna beat on you until you",1,1
  Text pX#(actor),pZ(actor)-100,"give up that gold...",1,1
 EndIf
EndIf
;------------ Promo 15 (Menace sets up Lockdown) -------------
If script=15
 If actor=actor1 And promotim>1300 And promotim<1600
  If promotim<1400 And play1=0 Then Pop(0,5,1) : play1=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Me and Shank ain't 'wrestlers'...",1,1
  Text pX#(actor),pZ(actor)-115,"We're fighters! Dangerous thugs!",1,1
  Text pX#(actor),pZ(actor)-100,"That's why we lost lost week...",1,1
 EndIf
 If actor=actor1 And promotim>750 And promotim<1250
  If promotim<950 And play2=0 Then Pop(0,3,1) : play2=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"We don't care 'bout no rules!",1,1
  Text pX#(actor),pZ(actor)-130,"Things are gonna change around",1,1
  Text pX#(actor),pZ(actor)-115,"here though. Mat Dickie agreed",1,1
  Text pX#(actor),pZ(actor)-100,"to make all of our matches",1,1
  Text pX#(actor),pZ(actor)-85, "HARDCORE! Just like home...",1,1
 EndIf
 If actor=actor1 And promotim>200 And promotim<700
  If promotim<450 And play3=0 Then Pop(0,2,1) : play3=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"He's letting us at that Inter belt",1,1
  Text pX#(actor),pZ(actor)-130,"as well! Me now, Shank at the",1,1
  Text pX#(actor),pZ(actor)-115,"Lockdown PPV. You'll face him",1,1
  Text pX#(actor),pZ(actor)-100,"inside a steel cage! I have to",1,1
  Text pX#(actor),pZ(actor)-85, "settle for this simple brawl...",1,1
 EndIf
 If actor=actor1 And promotim>0 And promotim<150
  If promotim<100 And play4=0 Then Pop(0,6,1) : play4=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-123,"ROUGH, RUGGED 'N' RAW",1,1
  Text pX#(actor),pZ(actor)-103,"OUTLAW!!! Hahahah...",1,1
 EndIf
EndIf
;------------ Promo 16 (Give up the inter!) -------------
If script=16
 If actor=actor2 And promotim>1550 And promotim<2050
  If promotim<1950 And play1=0 Then Pop(0,2,1) : play1=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Here we are, tag team champions",1,1
  Text pX#(actor),pZ(actor)-130,"of the world! But something's",1,1
  Text pX#(actor),pZ(actor)-115,"bothering me. That Inter title",1,1
  Text pX#(actor),pZ(actor)-100,"is burning you out. You have to",1,1
  Text pX#(actor),pZ(actor)-85, "defend it every other week...",1,1
 EndIf
 If actor=actor2 And promotim>1000 And promotim<1500
  If promotim<1300 And play2=0 Then Pop(0,3,1) : play2=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"I've gotta give you an ultimatum.",1,1
  Text pX#(actor),pZ(actor)-130,"Either you give up that title",1,1
  Text pX#(actor),pZ(actor)-115,"or i'm gonna find a new partner.",1,1
  Text pX#(actor),pZ(actor)-100,"I need somebody who's committed",1,1
  Text pX#(actor),pZ(actor)-85, "to this gold right here...",1,1
 EndIf
 If actor=actor1 And promotim>450 And promotim<950
  If promotim<650 And play3=0 Then Pop(0,3,1) : play3=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"That's big! C'mon i worked hard",1,1
  Text pX#(actor),pZ(actor)-130,"for this! But... alright. Next",1,1
  Text pX#(actor),pZ(actor)-115,"week when i step into that steel",1,1
  Text pX#(actor),pZ(actor)-100,"cage against Shank... it'll be",1,1
  Text pX#(actor),pZ(actor)-85, "my last match as Inter champ...",1,1
 EndIf
 If actor=actor1 And promotim>250 And promotim<400
  If promotim<310 And play4=0 Then Pop(0,5,1) : play4=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-123,"Whatever happens, win or lose,",1,1
  Text pX#(actor),pZ(actor)-103,"i'll vacate the title...",1,1
 EndIf
 If actor=actor2 And promotim>0 And promotim<200
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-123,"That's great!!! You won't regret it.",1,1
  Text pX#(actor),pZ(actor)-103,"Now lets defend these tag titles...",1,1
 EndIf
EndIf
;------------ Promo 17 (Just like home!) -------------
If script=17
 If actor=actor1 And promotim>200 And promotim<700
  If promotim<500 And play1=0 Then Pop(0,3,1) : play1=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Yeah! A steel cage! My kind of",1,1
  Text pX#(actor),pZ(actor)-130,"match. Reminds me of home...",1,1
  Text pX#(actor),pZ(actor)-115,"Now you're gonna find out what",1,1
  Text pX#(actor),pZ(actor)-100,"it's like when there's no way",1,1
  Text pX#(actor),pZ(actor)-85, "out! You're going to suffer!",1,1
 EndIf
 If actor=actor1 And promotim>0 And promotim<150
  If promotim<100 And play4=0 Then Pop(0,6,1) : play4=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-123,"ROUGH, RUGGED 'N' RAW",1,1
  Text pX#(actor),pZ(actor)-103,"OUTLAW!!! Hahahah...",1,1
 EndIf
EndIf
;------------ Promo 18 (Things will be great now) -------------
If script=18
 If actor=actor2 And promotim>1150 And promotim<1450
  If promotim<1300 And play1=0 Then Pop(0,2,1) : play1=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Things will be great now! We can",1,1
  Text pX#(actor),pZ(actor)-115,"concentrate on being the best",1,1
  Text pX#(actor),pZ(actor)-100,"tag team in the world, right?",1,1
 EndIf
 If actor=actor1 And promotim>600 And promotim<1100
  If promotim<900 And play4=0 Then Pop(0,3,1) : play4=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Well i'm not the Inter champion",1,1
  Text pX#(actor),pZ(actor)-130,"anymore. Mat Dickie's going to",1,1
  Text pX#(actor),pZ(actor)-115,"crown a new champion on next",1,1
  Text pX#(actor),pZ(actor)-100,"week's show. But that's",1,1
  Text pX#(actor),pZ(actor)-85, "none of my business now...",1,1
 EndIf
 If actor=actor2 And promotim>250 And promotim<550
  If promotim<310 And play2=0 Then Pop(0,5,1) : play2=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"What, some sort of tournament",1,1
  Text pX#(actor),pZ(actor)-115,"next weeK? Hmmm.... well...",1,1
  Text pX#(actor),pZ(actor)-100,"may the best man win!",1,1
 EndIf
 If actor=actor1 And promotim>0 And promotim<200
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-123,"Forget about it. We've gotta",1,1
  Text pX#(actor),pZ(actor)-103,"deal with these guys now...",1,1
 EndIf
EndIf
;------------ Promo 19 (Bull fucked you!) -------------
If script=19
 If actor=actor1 And promotim>1450 And promotim<1950
  If promotim<1750 And play1=0 Then Pop(0,3,1) : play1=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Ladies & gentlemen i have been",1,1
  Text pX#(actor),pZ(actor)-130,"asked to inform you that Baby",1,1
  Text pX#(actor),pZ(actor)-115,"Bull will not be participating",1,1
  Text pX#(actor),pZ(actor)-100,"in this match. He has chosen",1,1
  Text pX#(actor),pZ(actor)-85, "to enter the Inter title race.",1,1
 EndIf
 If actor=actor1 And promotim>1100 And promotim<1400
  If promotim<1250 And play2=0 Then Pop(0,5,1) : play2=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Rest assured this tag match",1,1
  Text pX#(actor),pZ(actor)-115,"will go ahead as planned,",1,1
  Text pX#(actor),pZ(actor)-100,"albeit as a 2-on-1 bout.",1,1
 EndIf
 If actor=actor2 And promotim>550 And promotim<1050
  If promotim<800 And play4=0 Then Pop(0,3,1) : play4=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Hahaha! Don't forget about",1,1
  Text pX#(actor),pZ(actor)-130,"those hardcore rules as well!",1,1
  Text pX#(actor),pZ(actor)-115,"Oh man, you gotta learn to",1,1
  Text pX#(actor),pZ(actor)-100,"watch your homeboy because",1,1
  Text pX#(actor),pZ(actor)-85, "you never know! Hahaha...",1,1
 EndIf
 If actor=actor2 And promotim>0 And promotim<500
  If promotim<200 And play5=0 Then Pop(0,3,1) : play5=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Looks like he knows what he",1,1
  Text pX#(actor),pZ(actor)-130,"wants from his career and it",1,1
  Text pX#(actor),pZ(actor)-115,"ain't those tag titles! So",1,1
  Text pX#(actor),pZ(actor)-100,"give 'em up. You're team is",1,1
  Text pX#(actor),pZ(actor)-85, "through. Let us take over!",1,1
 EndIf
EndIf
;------------ Promo 20 (I stand defeated) -------------
If script=20
 If actor=actor1 And promotim>950 And promotim<1450
  If promotim<1300 And play1=0 Then Pop(0,3,1) : play1=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"I stand before you today as a",1,1
  Text pX#(actor),pZ(actor)-130,"defeated man. I am no longer",1,1
  Text pX#(actor),pZ(actor)-115,"the Inter champion. No longer",1,1
  Text pX#(actor),pZ(actor)-100,"a tag champion. I no longer",1,1
  Text pX#(actor),pZ(actor)-85, "even have a tag PARTNER!!!",1,1
 EndIf
 If actor=actor1 And promotim>700 And promotim<900
  If promotim<800 And play4=0 Then Pop(0,5,1) : play4=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-123,"My career is in crisis, but",1,1
  Text pX#(actor),pZ(actor)-103,"you people can change that...",1,1
 EndIf
 If actor=actor1 And promotim>150 And promotim<650
  If promotim<350 And play5=0 Then Pop(0,2,1) : play5=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Next week is the 'Most Wanted'",1,1
  Text pX#(actor),pZ(actor)-130,"pay-per-view. I implore you",1,1
  Text pX#(actor),pZ(actor)-115,"to vote for me to get some",1,1
  Text pX#(actor),pZ(actor)-100,"revenge on Baby 'Snake'! Vote",1,1
  Text pX#(actor),pZ(actor)-85, "for a vicious match as well!",1,1
 EndIf
 If actor=actor1 And promotim>0 And promotim<100
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(3),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-115,"I won't disappoint you...",1,1
 EndIf
EndIf
;------------ Promo 21 (Most wanted) -------------
If script=21
 If actor=actor1 And promotim>1350 And promotim<1650
  If promotim<1500 And play1=0 Then Pop(0,7,1) : play1=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"All this week Federation Online",1,1
  Text pX#(actor),pZ(actor)-115,"viewers have been casting their",1,1
  Text pX#(actor),pZ(actor)-100,"votes for 'Most Wanted'...",1,1
 EndIf
 If actor=actor1 And promotim>800 And promotim<1300
  If promotim<1000 And play4=0 Then Pop(0,2,1) : play4=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Thousands of people voted that",1,1
  Text pX#(actor),pZ(actor)-130,pName$(1)+" should face his old",1,1
  Text pX#(actor),pZ(actor)-115,"tag partner, Baby Bull! They",1,1
  Text pX#(actor),pZ(actor)-100,"went on to vote that the match",1,1
  Text pX#(actor),pZ(actor)-85, "should be a STREET FIGHT!!!",1,1
 EndIf
 If actor=actor2 And promotim>550 And promotim<750
  If promotim<650 And play5=0 Then Pop(0,3,1) : play5=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-123,"A fight to the knockout?! You",1,1
  Text pX#(actor),pZ(actor)-103,"idiots are sick! This is crazy!",1,1
 EndIf
 If actor=actor2 And promotim>0 And promotim<500
  If promotim<200 And play2=0 Then Pop(0,6,1) : play2=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Just because i wanted to try",1,1
  Text pX#(actor),pZ(actor)-130,"for the Inter title like he",1,1
  Text pX#(actor),pZ(actor)-115,"did? C'mon! It's not like i",1,1
  Text pX#(actor),pZ(actor)-100,"won anyway! Let's get our",1,1
  Text pX#(actor),pZ(actor)-85, "tag team back together!!!",1,1
 EndIf
EndIf
;------------ Promo 22 (You could be a star!) -------------
If script=22
 If actor=actor1 And promotim>2000 And promotim<2300
  If promotim<2100 And play1=0 Then Pop(0,5,1) : play1=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"I'll be honest with you. Up",1,1
  Text pX#(actor),pZ(actor)-115,"until now you've been boring",1,1
  Text pX#(actor),pZ(actor)-100,"me and these fans senseless...",1,1
 EndIf
 If actor=actor1 And promotim>1450 And promotim<1950
  If promotim<1650 And play3=0 Then Pop(0,3,1) : play3=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"No offence, but when i put you",1,1
  Text pX#(actor),pZ(actor)-130,"against those cons a couple of",1,1
  Text pX#(actor),pZ(actor)-115,"months ago i was kinda hoping",1,1
  Text pX#(actor),pZ(actor)-100,"that they'd cripple you and",1,1
  Text pX#(actor),pZ(actor)-85,"end your miserable career...",1,1
 EndIf
 If actor=actor1 And promotim>900 And promotim<1400
  If promotim<1150 And play4=0 Then Pop(0,2,1) : play4=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"However, your match last week",1,1
  Text pX#(actor),pZ(actor)-130,"at Most Wanted was amazing!",1,1
  Text pX#(actor),pZ(actor)-115,"You received more fan votes",1,1
  Text pX#(actor),pZ(actor)-100,"than anybody else! I think",1,1
  Text pX#(actor),pZ(actor)-85, "you're ready for the bigtime.",1,1
 EndIf
 If actor=actor1 And promotim>350 And promotim<850
  If promotim<600 And play2=0 Then Pop(0,6,1) : play2=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"At the end of the month it's",1,1
  Text pX#(actor),pZ(actor)-130,"the Million Dollar Brawl. All",1,1
  Text pX#(actor),pZ(actor)-115,"of the big guns are gonna be",1,1
  Text pX#(actor),pZ(actor)-100,"fighting for that prize. I'd",1,1
  Text pX#(actor),pZ(actor)-85, "like you to be amongst them.",1,1
 EndIf
 If actor=actor1 And promotim>0 And promotim<300
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Make this your best month yet.",1,1
  Text pX#(actor),pZ(actor)-115,"Prove yourself against better",1,1
  Text pX#(actor),pZ(actor)-100,"talent and you should make it.",1,1
 EndIf
EndIf
;------------ Promo 23 (Ruthless aggression!) -------------
If script=23
 If actor=actor1 And promotim>1400 And promotim<1700
  If promotim<1550 And play1=0 Then Pop(0,2,1) : play1=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"You're lacking something that",1,1
  Text pX#(actor),pZ(actor)-115,"every bigtime wrestler needs:",1,1
  Text pX#(actor),pZ(actor)-100,"a KILLER INSTINCT!!!",1,1
 EndIf
 If actor=actor1 And promotim>1250 And promotim<1350
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(3),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-115,"I've got a little test for you...",1,1
 EndIf
 If actor=actor1 And promotim>900 And promotim<1200
  If promotim<1050 And play3=0 Then Pop(0,2,1) : play3=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"This is your biggest fan. He's",1,1
  Text pX#(actor),pZ(actor)-115,"been to all of your matches.",1,1
  Text pX#(actor),pZ(actor)-100,"He absolutely loves you...",1,1
 EndIf
 If actor=actor1 And promotim>350 And promotim<850
  If promotim<550 And play4=0 Then Pop(0,3,1) : play4=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"I want you to DESTROY him!!!",1,1
  Text pX#(actor),pZ(actor)-130,"You wanna be a star? Prove",1,1
  Text pX#(actor),pZ(actor)-115,"how much you want it! Bust",1,1
  Text pX#(actor),pZ(actor)-100,"this guy up, spill his blood!",1,1
  Text pX#(actor),pZ(actor)-85, "I want to see a knockout!",1,1
 EndIf
 If actor=actor2 And promotim>0 And promotim<300
  If promotim<150 And play5=0 Then Pop(0,6,1) : play5=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Don't worry about it, man. It",1,1
  Text pX#(actor),pZ(actor)-115,"would be an honour to get",1,1
  Text pX#(actor),pZ(actor)-100,"beaten up by you...",1,1
 EndIf
EndIf
;------------ Promo 24 (Marry me!) -------------
If script=24
 If actor=actor2 And promotim>1450 And promotim<1750
  If promotim<1600 And play1=0 Then Pop(0,2,1) : play1=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"I know this might sound crazy",1,1
  Text pX#(actor),pZ(actor)-115,"but I LOVE YOU! I love you",1,1
  Text pX#(actor),pZ(actor)-100,"with all my heart! I do!",1,1
 EndIf
 If actor=actor2 And promotim>900 And promotim<1400
  If promotim<1250 And play3=0 Then Pop(0,7,1) : play3=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"In fact... will you marry me?",1,1
  Text pX#(actor),pZ(actor)-130,"After the Million Dollar",1,1
  Text pX#(actor),pZ(actor)-115,"Brawl next week we'll get",1,1
  Text pX#(actor),pZ(actor)-100,"married!!! You will win",1,1
  Text pX#(actor),pZ(actor)-85, "that prize money, right?",1,1
 EndIf
 If actor=actor1 And promotim>350 And promotim<850
  If promotim<550 And play4=0 Then Pop(0,2,1) : play4=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Oh please! I know your game.",1,1
  Text pX#(actor),pZ(actor)-130,"You're legendary - a master",1,1
  Text pX#(actor),pZ(actor)-115,"manipulator of all the male",1,1
  Text pX#(actor),pZ(actor)-100,"wrestlers. I might win that",1,1
  Text pX#(actor),pZ(actor)-85, "money but you won't see it!",1,1
 EndIf
 If actor=actor2 And promotim>0 And promotim<300
  If promotim<150 And play5=0 Then Pop(0,3,1) : play5=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"You had your chance! I can",1,1
  Text pX#(actor),pZ(actor)-115,"either be very, very nice or",1,1
  Text pX#(actor),pZ(actor)-100,"very, very bad. I'll kill you!",1,1
 EndIf
EndIf
;------------ Promo 25 (Millionaire!) -------------
If script=25
 If actor=actor1 And promotim>350 And promotim<650
  If promotim<500 And play1=0 Then Pop(0,2,1) : play1=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"OK, this is it! It's boiled down",1,1
  Text pX#(actor),pZ(actor)-115,"to you 4. The sole survivor",1,1
  Text pX#(actor),pZ(actor)-100,"will become a millionaire!",1,1
 EndIf
 If actor=actor1 And promotim>0 And promotim<300
  If promotim<150 And play3=0 Then Pop(0,7,1) : play3=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Good luck to our contestants,",1,1
  Text pX#(actor),pZ(actor)-115,"goodbye to our bank balance!",1,1
  Text pX#(actor),pZ(actor)-100,"Who wants to be a millionaire?",1,1
 EndIf
EndIf
;------------ Promo 26 (I feel ill!) -------------
If script=26
 If actor=actor2 And promotim>2120 And promotim<2420
  If promotim<2300 And play1=0 Then Pop(0,3,1) : play1=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"You are gonna love this! Er...",1,1
  Text pX#(actor),pZ(actor)-115,"we can't actually afford that",1,1
  Text pX#(actor),pZ(actor)-100,"$1'000'000 prize money. Ahem...",1,1
 EndIf
 If actor=actor2 And promotim>1770 And promotim<2070
  If promotim<1900 And play3=0 Then Pop(0,6,1) : play3=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"But what i can give you is even",1,1
  Text pX#(actor),pZ(actor)-115,"better! A shot at the World title",1,1
  Text pX#(actor),pZ(actor)-100,"on PPV, when we visit The MDome!",1,1
 EndIf
 If actor=actor1 And promotim>1220 And promotim<1720
  If promotim<1450 And play2=0 Then Pop(0,5,1) : play2=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Oooh... no money? Uuurgh... but",1,1
  Text pX#(actor),pZ(actor)-130,"a WORLD title shot? Oooohhh...",1,1
  Text pX#(actor),pZ(actor)-115,"Yes, yes, OK... uurgghh... i",1,1
  Text pX#(actor),pZ(actor)-100,"feel really terrible! Oh man,",1,1
  Text pX#(actor),pZ(actor)-85, "what's wrong with me???!!!",1,1
 EndIf
 If actor=actor2 And promotim>1000 And promotim<1200
  If promotim<1100 And play4=0 Then Pop(0,2,1) : play4=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-123,"You're stupid, you're boring,",1,1
  Text pX#(actor),pZ(actor)-103,"you're difficult to work with...",1,1
 EndIf
 If actor=actor1 And promotim>800 And promotim<1000
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-123,"No! I'm serious! I feel like",1,1
  Text pX#(actor),pZ(actor)-103,"i'm gonna die or something...",1,1
 EndIf
 If actor=actor2 And promotim>250 And promotim<750
  If promotim<500 And play6=0 Then Pop(0,3,1) : play6=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"You're really ill? Oh dear,",1,1
  Text pX#(actor),pZ(actor)-130,"how could that have happened?",1,1
  Text pX#(actor),pZ(actor)-115,"That's terrible. Maybe you",1,1
  Text pX#(actor),pZ(actor)-100,"should go home, or perhaps",1,1
  Text pX#(actor),pZ(actor)-85, "even quit your contract...",1,1
 EndIf
 If actor=actor1 And promotim>0 And promotim<200
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-123,"No, i'll keep going. Ooohh...",1,1
  Text pX#(actor),pZ(actor)-103,"Gotta make it to The MDome...",1,1
 EndIf
EndIf
;------------ Promo 27 (Get the doctor in!) -------------
If script=27
 If actor=actor1 And promotim>2250 And promotim<2550
  If promotim<2350 And play1=0 Then Pop(0,5,1) : play1=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,pName$(1)+", since you were",1,1
  Text pX#(actor),pZ(actor)-115,"so worried about your health",1,1
  Text pX#(actor),pZ(actor)-100,"i've brought in Dr. Stainton.",1,1
 EndIf
 If actor=actor1 And promotim>2100 And promotim<2200
  If pControl(actor)=0 Then pSpeaking(actor)=3
  DrawImage gBubble(3),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-115,"What's the verdict, doctor?",1,1
 EndIf
 If actor=actor2 And promotim>1550 And promotim<2050
  If promotim<1750 And play2=0 Then Pop(0,5,1) : play2=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Well, watching your match last",1,1
  Text pX#(actor),pZ(actor)-130,"week i can safely say that you",1,1
  Text pX#(actor),pZ(actor)-115,"have 'viralistic spasmosis'...",1,1
  Text pX#(actor),pZ(actor)-100,"And i'm afraid that IS as bad",1,1
  Text pX#(actor),pZ(actor)-85, "as it sounds, my boy...",1,1
 EndIf
 If actor=actor1 And promotim>1200 And promotim<1500
  If pControl(actor)=0 Then pSpeaking(actor)=2
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Viralistic spasmosis? Oh dear.",1,1
  Text pX#(actor),pZ(actor)-115,"So, as a respected doctor, what",1,1
  Text pX#(actor),pZ(actor)-100,"is your advice to "+pName$(1),1,1
 EndIf
 If actor=actor2 And promotim>650 And promotim<1150
  If promotim<800 And play3=0 Then Pop(0,3,1) : play3=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Well, i'm afraid your virals are",1,1
  Text pX#(actor),pZ(actor)-130,"spasming so wildly that your",1,1
  Text pX#(actor),pZ(actor)-115,"only hope is to tear up that",1,1
  Text pX#(actor),pZ(actor)-100,"12 month contract and leave",1,1
  Text pX#(actor),pZ(actor)-85, "Federation Online for good...",1,1
 EndIf
 If actor=actor1 And promotim>300 And promotim<600
  If promotim<500 And play1=0 Then Pop(0,6,1) : play1=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"I can't believe it! But you",1,1
  Text pX#(actor),pZ(actor)-115,"can't argue with that advice.",1,1
  Text pX#(actor),pZ(actor)-100,"I guess this is your last month.",1,1
 EndIf
 If actor=actor1 And promotim>0 And promotim<250
  If promotim<100 And play1=0 Then Pop(0,3,1) : play1=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"To help you through it, allow",1,1
  Text pX#(actor),pZ(actor)-115,"me to treat your 'virals'...",1,1
  Text pX#(actor),pZ(actor)-100,"with this microphone!!!",1,1
 EndIf
EndIf
;------------ Promo 28 (It's all a ruse!) -------------
If script=28
 If actor=actor2 And promotim>2000 And promotim<2500
  If promotim<2200 And play1=0 Then Pop(0,3,1) : play1=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"In case you haven't figured it",1,1
  Text pX#(actor),pZ(actor)-130,"out yet, MDickie doesn't want",1,1
  Text pX#(actor),pZ(actor)-115,"you in Federation Online any",1,1
  Text pX#(actor),pZ(actor)-100,"longer. Business is down and",1,1
  Text pX#(actor),pZ(actor)-85, "he can't afford to keep you.",1,1
 EndIf
 If actor=actor2 And promotim>1450 And promotim<1950
  If promotim<1650 And play2=0 Then Pop(0,3,1) : play2=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Trouble is he gave you that 12",1,1
  Text pX#(actor),pZ(actor)-130,"month contract and can't break",1,1
  Text pX#(actor),pZ(actor)-115,"it himself. He's trying to make",1,1
  Text pX#(actor),pZ(actor)-100,"you leave on your own accord.",1,1
  Text pX#(actor),pZ(actor)-85, "I advise you to do it...",1,1
 EndIf
 If actor=actor2 And promotim>900 And promotim<1400
  If promotim<1100 And play3=0 Then Pop(0,5,1) : play3=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"He'll stop at nothing to force",1,1
  Text pX#(actor),pZ(actor)-130,"you out. Why d'you think you're",1,1
  Text pX#(actor),pZ(actor)-115,"sick? He poisoned your drink",1,1
  Text pX#(actor),pZ(actor)-100,"after The Million Dollar Brawl!",1,1
  Text pX#(actor),pZ(actor)-85, "Then there was that doctor...",1,1
 EndIf
 If actor=actor2 And promotim>550 And promotim<850
  If promotim<700 And play5=0 Then Pop(0,6,1) : play5=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"'Viral spasmosis'? They made that",1,1
  Text pX#(actor),pZ(actor)-115,"up! Take the hint. Put it down to",1,1
  Text pX#(actor),pZ(actor)-100,"experience and leave this show...",1,1
 EndIf
 If actor=actor1 And promotim>0 And promotim<500
  If promotim<200 And play6=0 Then Pop(0,2,1) : play6=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"I'm not going anywhere! I earnt",1,1
  Text pX#(actor),pZ(actor)-130,"that contract and i deserve to",1,1
  Text pX#(actor),pZ(actor)-115,"see it out! Plus, i've got a",1,1
  Text pX#(actor),pZ(actor)-100,"shot at the World title next",1,1
  Text pX#(actor),pZ(actor)-85, "week. I intend to take it...",1,1
 EndIf
EndIf
;------------ Promo 29 (World title shot!) -------------
If script=29
 If actor=actor1 And promotim>2750 And promotim<3250
  If promotim<3000 And play1=0 Then Pop(0,2,1) : play1=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"I know what you're up to, and",1,1
  Text pX#(actor),pZ(actor)-130,"just so you know - you ain't",1,1
  Text pX#(actor),pZ(actor)-115,"NEVER getting rid of me! I'm",1,1
  Text pX#(actor),pZ(actor)-100,"gonna become your World champ",1,1
  Text pX#(actor),pZ(actor)-85, "tonight! I'll be untouchable...",1,1
 EndIf
 If actor=actor2 And promotim>2200 And promotim<2700
  If promotim<2450 And play6=0 Then Pop(0,3,1) : play6=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"I asked you to do the right",1,1
  Text pX#(actor),pZ(actor)-130,"thing. Your career needs to",1,1
  Text pX#(actor),pZ(actor)-115,"come to an end so that this",1,1
  Text pX#(actor),pZ(actor)-100,"company can continue. But",1,1
  Text pX#(actor),pZ(actor)-85, "you just won't leave...",1,1
 EndIf
 If actor=actor2 And promotim>1650 And promotim<2150
  If promotim<1900 And play2=0 Then Pop(0,6,1) : play2=1
  If pControl(actor)=0 Then pSpeaking(actor)=4
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Ladies & gentlemen this man",1,1
  Text pX#(actor),pZ(actor)-130,"would see Federation Online go",1,1
  Text pX#(actor),pZ(actor)-115,"under, just so that HE can",1,1
  Text pX#(actor),pZ(actor)-100,"further his career! He is the",1,1
  Text pX#(actor),pZ(actor)-85, "most selfish wrestler around...",1,1
 EndIf
 If actor=actor1 And promotim>1300 And promotim<1600
  If promotim<1450 And play3=0 Then Pop(0,5,1) : play3=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"If money is so short, why don't",1,1
  Text pX#(actor),pZ(actor)-115,"you sell this building! It's",1,1
  Text pX#(actor),pZ(actor)-100,"worth more than my contract!",1,1
 EndIf
 If actor=actor2 And promotim>1150 And promotim<1250
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(3),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-115,"I'm not selling The MDome!",1,1
 EndIf
 If actor=actor1 And promotim>1070 And promotim<1100
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(3),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-115,"But...",1,1
 EndIf
 If actor=actor2 And promotim>770 And promotim<1070
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"No! I'll just talk over you.",1,1
  Text pX#(actor),pZ(actor)-115,"Go on, finish your sentence",1,1
  Text pX#(actor),pZ(actor)-100,"and see what i do...",1,1
 EndIf
 If actor=actor1 And promotim>650 And promotim<720
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(3),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-115,"If you...",1,1
 EndIf
 If actor=actor2 And promotim>350 And promotim<650
  If promotim<645 And play4=0 Then Pop(0,2,1) : play4=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"I'M NOT SELLING THE MDOME,",1,1
  Text pX#(actor),pZ(actor)-115,"I'M NOT SELLING THE MDOME,",1,1
  Text pX#(actor),pZ(actor)-100,"I'M NOT SELLING THE MDOME!",1,1
 EndIf
 If actor=actor1 And promotim>0 And promotim<300
  If promotim<150 And play5=0 Then Pop(0,2,1) : play5=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"OK, forget it. You're worst",1,1
  Text pX#(actor),pZ(actor)-115,"nightmare will come true. I",1,1
  Text pX#(actor),pZ(actor)-100,"will become the World champ!",1,1
 EndIf
EndIf
;------------ Promo 30 (I saved you!) -------------
If script=30
 If actor=actor1 And promotim>1450 And promotim<1750
  If promotim<1600 And play1=0 Then Pop(0,2,1) : play1=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Last week i walked out of The",1,1
  Text pX#(actor),pZ(actor)-115,"MDome as the World champion,",1,1
  Text pX#(actor),pZ(actor)-100,"and secured my career!",1,1
 EndIf
 If actor=actor2 And promotim>900 And promotim<1400
  If promotim<1300 And play3=0 Then Pop(0,6,1) : play3=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Congratulations. But remember",1,1
  Text pX#(actor),pZ(actor)-130,"that i risked MY career by",1,1
  Text pX#(actor),pZ(actor)-115,"telling you about MDickie's",1,1
  Text pX#(actor),pZ(actor)-100,"ruse to get you out of this",1,1
  Text pX#(actor),pZ(actor)-85, "company! You owe me...",1,1
 EndIf
 If actor=actor1 And promotim>550 And promotim<850
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Yeah, thanks. That's why i",1,1
  Text pX#(actor),pZ(actor)-115,"asked for you to be my",1,1
  Text pX#(actor),pZ(actor)-100,"tag partner tonight...",1,1
 EndIf
 If actor=actor2 And promotim>0 And promotim<500
  If promotim<100 And play5=0 Then Pop(0,5,1) : play5=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"No, that doesn't cut it.",1,1
  Text pX#(actor),pZ(actor)-130,"Arrive at the arena an hour",1,1
  Text pX#(actor),pZ(actor)-115,"early for next week's show,",1,1
  Text pX#(actor),pZ(actor)-100,"and then i'll tell you what",1,1
  Text pX#(actor),pZ(actor)-85, "i want from you, 'champ'...",1,1
 EndIf
EndIf
;------------ Promo 31 (Off the record) -------------
If script=31
 If actor=actor2 And promotim>1050 And promotim<1550
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Thanks for turning up, man.",1,1
  Text pX#(actor),pZ(actor)-130,"What i want is a shot at that",1,1
  Text pX#(actor),pZ(actor)-115,"title. No fans, no cameras.",1,1
  Text pX#(actor),pZ(actor)-100,"Just me, you, and a referee.",1,1
  Text pX#(actor),pZ(actor)-85, "I have to know if i can cut it.",1,1
 EndIf
 If actor=actor2 And promotim>500 And promotim<1000
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"My brother, Whack Oz, has",1,1
  Text pX#(actor),pZ(actor)-130,"always been a big player in",1,1
  Text pX#(actor),pZ(actor)-115,"this company. He's always",1,1
  Text pX#(actor),pZ(actor)-100,"held that gold. I want to",1,1
  Text pX#(actor),pZ(actor)-85, "see if i'm just as good...",1,1
 EndIf
 If actor=actor1 And promotim>150 And promotim<450
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Fine. I guess if i can't",1,1
  Text pX#(actor),pZ(actor)-115,"beat you i don't deserve",1,1
  Text pX#(actor),pZ(actor)-100,"the title anyway...",1,1
 EndIf
 If actor=actor1 And promotim>0 And promotim<100
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(3),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-115,"Let's see what you've got.",1,1
 EndIf
EndIf
;------------ Promo 32 (The Lethal Draw) -------------
If script=32
 If actor=actor2 And promotim>2200 And promotim<2700
  If promotim<2400 And play1=0 Then Pop(0,3,1) : play1=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"You might think your career is",1,1
  Text pX#(actor),pZ(actor)-130,"safe now that you're the champ,",1,1
  Text pX#(actor),pZ(actor)-115,"but rest assured that i'll be",1,1
  Text pX#(actor),pZ(actor)-100,"there to RUIN you the minute",1,1
  Text pX#(actor),pZ(actor)-85, "you drop the ball!!!",1,1
 EndIf
 If actor=actor2 And promotim>1650 And promotim<2150
  If promotim<1850 And play2=0 Then Pop(0,2,1) : play2=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"But we're not here to talk",1,1
  Text pX#(actor),pZ(actor)-130,"about that. Next week is the",1,1
  Text pX#(actor),pZ(actor)-115,"Lethal Lottery PPV - where",1,1
  Text pX#(actor),pZ(actor)-100,"tag teams are born via a",1,1
  Text pX#(actor),pZ(actor)-85, "completely random draw!",1,1
 EndIf
 If actor=actor2 And promotim>1300 And promotim<1600
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Please tell the viewers",1,1
  Text pX#(actor),pZ(actor)-115,"who you have drawn to be",1,1
  Text pX#(actor),pZ(actor)-100,"your tag team partner...",1,1
 EndIf
 If actor=actor1 And promotim>1100 And promotim<1250
  If promotim<1180 And play3=0 Then Pop(0,3,1) : play3=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-123,"It is... my number one fan?!!!",1,1
  Text pX#(actor),pZ(actor)-103,"He's not a wrestler!!!",1,1
 EndIf
 If actor=actor2 And promotim>550 And promotim<1050
  If promotim<700 And play4=0 Then Pop(0,6,1) : play4=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Oh dear - how could that have",1,1
  Text pX#(actor),pZ(actor)-130,"happened? I can reveal that",1,1
  Text pX#(actor),pZ(actor)-115,"your opponents are the former",1,1
  Text pX#(actor),pZ(actor)-100,"(and superior) champ, Whack Oz.",1,1
  Text pX#(actor),pZ(actor)-85, "And... ME?! How'd i get in there?",1,1
 EndIf
 If actor=actor1 And promotim>0 And promotim<500
  If promotim<100 And play5=0 Then Pop(0,2,1) : play5=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Haha. I think you better honour",1,1
  Text pX#(actor),pZ(actor)-130,"that draw. You don't wont to",1,1
  Text pX#(actor),pZ(actor)-115,"look unprofessional now do you?",1,1
  Text pX#(actor),pZ(actor)-100,"There'll be a loser on each side!",1,1
  Text pX#(actor),pZ(actor)-85, "I guess it will be fair afterall!",1,1
 EndIf
EndIf
;------------ Promo 33 (The Lethal Lottery) -------------
If script=33
 If actor=actor1 And promotim>550 And promotim<950
  If promotim<700 And play1=0 Then Pop(0,5,1) : play1=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-138,"That was a nice little stunt",1,1
  Text pX#(actor),pZ(actor)-123,"you pulled at the Lethal Draw,",1,1
  Text pX#(actor),pZ(actor)-107,"getting me into this match.",1,1
  Text pX#(actor),pZ(actor)-92,"But i can pull stunts too...",1,1
 EndIf
 If actor=actor1 And promotim>0 And promotim<500
  If promotim<350 And play2=0 Then Pop(0,3,1) : play2=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"If you lose this match then",1,1
  Text pX#(actor),pZ(actor)-130,"you'll lose the World title!",1,1
  Text pX#(actor),pZ(actor)-115,"Don't worry. Your partner is",1,1
  Text pX#(actor),pZ(actor)-100,"a fine athelete! I'm sure he",1,1
  Text pX#(actor),pZ(actor)-85, "won't lose you the match...",1,1
 EndIf
EndIf
;------------ Promo 34 (Don't underestimate me!) -------------
If script=34
 If actor=actor2 And promotim>1450 And promotim<1950
  If promotim<1650 And play1=0 Then Pop(0,5,1) : play1=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"This must be a dream come true",1,1
  Text pX#(actor),pZ(actor)-130,"for you - sitting on top of",1,1
  Text pX#(actor),pZ(actor)-115,"Federation Online as the World",1,1
  Text pX#(actor),pZ(actor)-100,"champion. But i'm gonna make you",1,1
  Text pX#(actor),pZ(actor)-85, "wish you never won that belt!",1,1
 EndIf
 If actor=actor2 And promotim>900 And promotim<1400
  If promotim<1100 And play2=0 Then Pop(0,3,1) : play2=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Don't underestimate me. I have",1,1
  Text pX#(actor),pZ(actor)-130,"a way with words. I can make",1,1
  Text pX#(actor),pZ(actor)-115,"every wrestler in this company,",1,1
  Text pX#(actor),pZ(actor)-100,"and every fan in this arena,",1,1
  Text pX#(actor),pZ(actor)-85, "DESPISE you! I can raise hell!",1,1
 EndIf
 If actor=actor2 And promotim>350 And promotim<850
  If promotim<700 And play3=0 Then Pop(0,6,1) : play3=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"You know that. That's why you're",1,1
  Text pX#(actor),pZ(actor)-130,"gonna drop the belt to Whack Oz",1,1
  Text pX#(actor),pZ(actor)-115,"right now, and leave for good.",1,1
  Text pX#(actor),pZ(actor)-100,"If you don't then there's going",1,1
  Text pX#(actor),pZ(actor)-85, "to be trouble next week...",1,1
 EndIf
 If actor=actor1 And promotim>0 And promotim<300
  If promotim<100 And play4=0 Then Pop(0,2,1) : play4=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"I'm gonna defend the title here",1,1
  Text pX#(actor),pZ(actor)-115,"tonight AND next week! Whatever",1,1
  Text pX#(actor),pZ(actor)-100,"you've got planned, bring it on...",1,1
 EndIf
EndIf
;------------ Promo 35 (Get Out!) -------------
If script=35
 If actor=actor2 And promotim>1400 And promotim<1900
  If promotim<1800 And play1=0 Then Pop(0,7,1) : play1=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Why don't you just leave? Every",1,1
  Text pX#(actor),pZ(actor)-130,"week you're here you're draining",1,1
  Text pX#(actor),pZ(actor)-115,"money from this company, running",1,1
  Text pX#(actor),pZ(actor)-100,"it into the ground - taking our",1,1
  Text pX#(actor),pZ(actor)-85, "careers with it! Get outta here!",1,1
 EndIf
 If actor=actor1 And promotim>850 And promotim<1350
  If promotim<1100 And play2=0 Then Pop(0,3,1) : play2=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"I deserve to be here! I earnt a",1,1
  Text pX#(actor),pZ(actor)-130,"12 month contract. MDickie has",1,1
  Text pX#(actor),pZ(actor)-115,"to honour that no matter what!",1,1
  Text pX#(actor),pZ(actor)-100,"I'm just a scapegoat for HIS",1,1
  Text pX#(actor),pZ(actor)-85, "failure! Can't you see that?",1,1
 EndIf
 If actor=actor2 And promotim>300 And promotim<800
  If promotim<600 And play3=0 Then Pop(0,6,1) : play3=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"You're the reason my pay checks",1,1
  Text pX#(actor),pZ(actor)-130,"are bouncing! It's you that won't",1,1
  Text pX#(actor),pZ(actor)-115,"give up on that stupid contract!",1,1
  Text pX#(actor),pZ(actor)-100,"Get over it and walk. Otherwise",1,1
  Text pX#(actor),pZ(actor)-85, "we're gonna kick you out...",1,1
 EndIf
 If actor=actor1 And promotim>150 And promotim<250
  If promotim<230 And play4=0 Then Pop(0,3,1) : play4=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(3),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-115,"I'm not going anywhere...",1,1
 EndIf
 If actor=actor2 And promotim>0 And promotim<100
  If promotim<80 And play5=0 Then Pop(0,2,1) : play5=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(3),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-115,"Then we must remove you...",1,1
 EndIf
EndIf
;------------ Promo 36 (Hate not this man!) -------------
If script=36
 If actor=actor1 And promotim>1100 And promotim<1600
  If promotim<1500 And play1=0 Then Pop(0,6,1) : play1=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Why do you blame this man for the",1,1
  Text pX#(actor),pZ(actor)-130,"state of Federation Online? All he",1,1
  Text pX#(actor),pZ(actor)-115,"did was win the opprtunity of a",1,1
  Text pX#(actor),pZ(actor)-100,"lifetime! Who wouldn't want to",1,1
  Text pX#(actor),pZ(actor)-85, "hold onto it? He is not to blame.",1,1
 EndIf
 If actor=actor1 And promotim>550 And promotim<1050
  If promotim<700 And play2=0 Then Pop(0,5,1) : play2=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Last week i saw him beaten. He",1,1
  Text pX#(actor),pZ(actor)-130,"payed the price for OUR anger!",1,1
  Text pX#(actor),pZ(actor)-115,"The man you should be confronting",1,1
  Text pX#(actor),pZ(actor)-100,"is MDickie. You daren't do that",1,1
  Text pX#(actor),pZ(actor)-85, "because he has power over you...",1,1
 EndIf
 If actor=actor2 And promotim>0 And promotim<500
  If promotim<400 And play3=0 Then Pop(0,3,1) : play3=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"You dare to sympathize with this",1,1
  Text pX#(actor),pZ(actor)-130,"selfish man?! The man that has",1,1
  Text pX#(actor),pZ(actor)-115,"been STEALING money from us",1,1
  Text pX#(actor),pZ(actor)-100,"and these fans every week?!",1,1
  Text pX#(actor),pZ(actor)-85, "Then you must perish also...",1,1
 EndIf
EndIf
;------------ Promo 37 (You will die together!) -------------
If script=37
 If actor=actor2 And promotim>900 And promotim<1400
  If promotim<1100 And play1=0 Then Pop(0,3,1) : play1=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"I could not believe what i saw on",1,1
  Text pX#(actor),pZ(actor)-130,"last week's show! You came to the",1,1
  Text pX#(actor),pZ(actor)-115,"aid of this man?! So be it. You",1,1
  Text pX#(actor),pZ(actor)-100,"have made it clear where your",1,1
  Text pX#(actor),pZ(actor)-85, "loyalties lie, you fool...",1,1
 EndIf
 If actor=actor2 And promotim>350 And promotim<850
  If promotim<700 And play2=0 Then Pop(0,6,1) : play2=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"If you share his views then you",1,1
  Text pX#(actor),pZ(actor)-130,"will share his FATE! You will",1,1
  Text pX#(actor),pZ(actor)-115,"fight each other inside this",1,1
  Text pX#(actor),pZ(actor)-100,"vile steel cage structure!!!",1,1
  Text pX#(actor),pZ(actor)-85, "Your bond will be destroyed!",1,1
 EndIf
 If actor=actor2 And promotim>0 And promotim<300
  If promotim<150 And play3=0 Then Pop(0,2,1) : play3=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"And since this is Thriller",1,1
  Text pX#(actor),pZ(actor)-115,"Night, i've made it a Gas",1,1
  Text pX#(actor),pZ(actor)-100,"Chamber match! Happy choking...",1,1
 EndIf
EndIf
;------------ Promo 38 (A TV crew'll be in) -------------
If script=38
 If actor=actor2 And promotim>1250 And promotim<1750
  If promotim<1600 And play1=0 Then Pop(0,2,1) : play1=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"I'm pleased to announce that Fed",1,1
  Text pX#(actor),pZ(actor)-130,"Online has caught the attention",1,1
  Text pX#(actor),pZ(actor)-115,"of the media! A TV crew will be",1,1
  Text pX#(actor),pZ(actor)-100,"here next week to shoot a",1,1
  Text pX#(actor),pZ(actor)-85, "documentary about the company!",1,1
 EndIf
 If actor=actor2 And promotim>700 And promotim<1200
  If promotim<900 And play2=0 Then Pop(0,5,1) : play2=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"They'll want to interview our",1,1
  Text pX#(actor),pZ(actor)-130,"biggest stars - and unfortunately",1,1
  Text pX#(actor),pZ(actor)-115,"that includes you, our pathetic",1,1
  Text pX#(actor),pZ(actor)-100,"World champ. You better not",1,1
  Text pX#(actor),pZ(actor)-85, "mess up this opportunity!",1,1
 EndIf
 If actor=actor2 And promotim>350 And promotim<650
  If promotim<500 And play3=0 Then Pop(0,6,1) : play3=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Who knows, if you come through",1,1
  Text pX#(actor),pZ(actor)-115,"you might get on my good side.",1,1
  Text pX#(actor),pZ(actor)-100,"I might stop trying to kill you.",1,1
 EndIf
 If actor=actor1 And promotim>0 And promotim<300
  If promotim<100 And play4=0 Then Pop(0,2,1) : play4=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"I'm looking forward to it. I'd",1,1
  Text pX#(actor),pZ(actor)-115,"like to talk to them about the",1,1
  Text pX#(actor),pZ(actor)-100,"way contracts work around here!",1,1
 EndIf
EndIf
;------------ Promo 39 (the interview) -------------
If script=39
 If actor=actor2 And promotim>2900 And promotim<3400
  If promotim<3150 And play1=0 Then Pop(0,6,1) : play1=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Hi. We're doing a documentary on",1,1
  Text pX#(actor),pZ(actor)-130,"Fed Online and the wrestling",1,1
  Text pX#(actor),pZ(actor)-115,"business in general. Since you're",1,1
  Text pX#(actor),pZ(actor)-100,"the World champion we'd love to",1,1
  Text pX#(actor),pZ(actor)-85, "ask you a few questions...",1,1
 EndIf
 If actor=actor1 And promotim>2750 And promotim<2850
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(3),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-115,"That's fine. Go ahead...",1,1
 EndIf
 If actor=actor2 And promotim>2400 And promotim<2700
  If promotim<2500 And play2=0 Then Pop(0,3,1) : play2=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Great! Let's get straight to the",1,1
  Text pX#(actor),pZ(actor)-115,"point. Don't you think wrestling",1,1
  Text pX#(actor),pZ(actor)-100,"is just a bit... stupid?",1,1
 EndIf
 If actor=actor1 And promotim>2300 And promotim<2400
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(3),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-115,"Hang on...",1,1
 EndIf
 If actor=actor2 And promotim>1800 And promotim<2300
  If promotim<2000 And play3=0 Then Pop(0,3,1) : play3=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"I mean it's not like you're legit",1,1
  Text pX#(actor),pZ(actor)-130,"'fighters' are you? You're just",1,1
  Text pX#(actor),pZ(actor)-115,"overgrown men in tights, wouldn't",1,1
  Text pX#(actor),pZ(actor)-100,"you say? Even you, the champ, are",1,1
  Text pX#(actor),pZ(actor)-85, "a pathetic excuse for a 'fighter'!",1,1
 EndIf
 If actor=actor1 And promotim>1250 And promotim<1750
  If promotim<1650 And play4=0 Then Pop(0,7,1) : play4=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Oh, it's THAT kind of documentary",1,1
  Text pX#(actor),pZ(actor)-130,"is it? You don't think we're real",1,1
  Text pX#(actor),pZ(actor)-115,"fighters? Ha! Our wrestlers are",1,1
  Text pX#(actor),pZ(actor)-100,"amongst the strongest athletes",1,1
  Text pX#(actor),pZ(actor)-85, "in the world! Watch what you say.",1,1
 EndIf
 If actor=actor2 And promotim>900 And promotim<1200
  If promotim<1050 And play5=0 Then Pop(0,3,1) : play5=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"C'mon! I know about tough guys. I",1,1
  Text pX#(actor),pZ(actor)-115,"was a Marine! I bet i could crush",1,1
  Text pX#(actor),pZ(actor)-100,"any one of your guys in a fight!",1,1
 EndIf
 If actor=actor1 And promotim>350 And promotim<850
  If promotim<600 And play6=0 Then Pop(0,2,1) : play6=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Alright, prove it! Bring your crew",1,1
  Text pX#(actor),pZ(actor)-130,"back to next week's show and i'll",1,1
  Text pX#(actor),pZ(actor)-115,"take you all on single-handedly!",1,1
  Text pX#(actor),pZ(actor)-100,"Just one lowly wrestler against",1,1
  Text pX#(actor),pZ(actor)-85, "a couple of your 'tough guys'...",1,1
 EndIf
 If actor=actor2 And promotim>0 And promotim<300
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Fine! But let's make it a REAL",1,1
  Text pX#(actor),pZ(actor)-115,"fight - a street fight! To a KO!",1,1
  Text pX#(actor),pZ(actor)-100,"Can you handle that, Princess?",1,1
 EndIf
EndIf
;------------ Promo 40 (You ruined everything!) -------------
If script=40
 If actor=actor2 And promotim>1850 And promotim<2200
  If promotim<1950 And play1=0 Then Pop(0,7,1) : play1=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(3),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-115,"What the hell is going on here?!",1,1
 EndIf
 If actor=actor1 And promotim>1600 And promotim<1800
  If promotim<1810 And play2=0 Then Pop(0,2,1) : play2=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-123,"I'm gonna give these guys their",1,1
  Text pX#(actor),pZ(actor)-103,"first wrestling lesson!!!",1,1
 EndIf
 If actor=actor2 And promotim>1250 And promotim<1550
  If promotim<1400 And play3=0 Then Pop(0,3,1) : play3=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"You idiot! We need good exposure",1,1
  Text pX#(actor),pZ(actor)-115,"from these people! You're going",1,1
  Text pX#(actor),pZ(actor)-100,"to ruin everything!!!",1,1
 EndIf
 If actor=actor1 And promotim>900 And promotim<1200
  If promotim<1050 And play4=0 Then Pop(0,5,1) : play4=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"They came out here, mocking us",1,1
  Text pX#(actor),pZ(actor)-115,"and our profession. Somebody",1,1
  Text pX#(actor),pZ(actor)-100,"needs to defend our honour...",1,1
 EndIf
 If actor=actor2 And promotim>350 And promotim<850
  If promotim<500 And play6=0 Then Pop(0,3,1) : play6=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Just when i think you can't get",1,1
  Text pX#(actor),pZ(actor)-130,"any worse...! Next week at the",1,1
  Text pX#(actor),pZ(actor)-115,"Xplosive PPV, i'm going to pull",1,1
  Text pX#(actor),pZ(actor)-100,"out all the stops to get rid",1,1
  Text pX#(actor),pZ(actor)-85, "of you once and for all!",1,1
 EndIf
 If actor=actor2 And promotim>0 And promotim<300
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"In the meantime, if this fight",1,1
  Text pX#(actor),pZ(actor)-115,"is going to take place i might",1,1
  Text pX#(actor),pZ(actor)-100,"as well referee it...",1,1
 EndIf
EndIf
;------------ Promo 41 (What do you do?!) -------------
If script=41
 If actor=actor2 And promotim>1600 And promotim<1900
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"You've finally done it! You're",1,1
  Text pX#(actor),pZ(actor)-115,"antics have finally driven",1,1
  Text pX#(actor),pZ(actor)-100,"me to INSANITY!!! Hahaha...",1,1
 EndIf
 If actor=actor2 And promotim>1050 And promotim<1550
  If promotim<1200 And play2=0 Then Pop(0,5,1) : play2=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"This very ring is wired with",1,1
  Text pX#(actor),pZ(actor)-130,"powerful explosives! If you",1,1
  Text pX#(actor),pZ(actor)-115,"dare to defend that title...",1,1
  Text pX#(actor),pZ(actor)-100,"Well, the minute you look",1,1
  Text pX#(actor),pZ(actor)-85, "like winning... BOOM!!!",1,1
 EndIf
 If actor=actor2 And promotim>700 And promotim<1000
  If promotim<850 And play3=0 Then Pop(0,3,1) : play3=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Everyone and everything is this",1,1
  Text pX#(actor),pZ(actor)-115,"arena will be destroyed! Do you",1,1
  Text pX#(actor),pZ(actor)-100,"want that on your conscience?",1,1
 EndIf
 If actor=actor1 And promotim>350 And promotim<650
  If promotim<500 And play4=0 Then Pop(0,6,1) : play4=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"I'm gonna win this match. What",1,1
  Text pX#(actor),pZ(actor)-115,"ever happens in the process will",1,1
  Text pX#(actor),pZ(actor)-100,"be on YOUR conscience!!!",1,1
 EndIf
 If actor=actor2 And promotim>0 And promotim<300
  If promotim<150 And play5=0 Then Pop(0,5,1) : play5=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"I'm not bluffing! Lose this match",1,1
  Text pX#(actor),pZ(actor)-115,"or we will all perish! I'm sure",1,1
  Text pX#(actor),pZ(actor)-100,"you'll do the right thing...",1,1
 EndIf
EndIf
;------------ Promo 42 (That contract didn't say you're a wrestler!) -------------
If script=42
 If actor=actor2 And promotim>1400 And promotim<1700
  If promotim<1550 And play1=0 Then Pop(0,6,1) : play1=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Contract... I'll curse that",1,1
  Text pX#(actor),pZ(actor)-115,"word for as long as i'm in",1,1
  Text pX#(actor),pZ(actor)-100,"this business!",1,1
 EndIf
 If actor=actor2 And promotim>850 And promotim<1350
  If promotim<1000 And play2=0 Then Pop(0,5,1) : play2=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"But i just realised something",1,1
  Text pX#(actor),pZ(actor)-130,"about yours. That contract",1,1
  Text pX#(actor),pZ(actor)-115,"says you're entitled to work",1,1
  Text pX#(actor),pZ(actor)-100,"in Federation Online for",1,1
  Text pX#(actor),pZ(actor)-85, "12 months. But as what?",1,1
 EndIf
 If actor=actor2 And promotim>500 And promotim<800
  If promotim<650 And play3=0 Then Pop(0,3,1) : play3=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"It doesn't specify that you have",1,1
  Text pX#(actor),pZ(actor)-115,"to be a WRESTLER, so enjoy your",1,1
  Text pX#(actor),pZ(actor)-100,"new career as a REFEREE!!!",1,1
 EndIf
 If actor=actor1 And promotim>150 And promotim<450
  If promotim<300 And play4=0 Then Pop(0,2,1) : play4=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"You want me to ref this match?",1,1
  Text pX#(actor),pZ(actor)-115,"That's fine. I'm still earning",1,1
  Text pX#(actor),pZ(actor)-100,"and i'm still the World champ!",1,1
 EndIf
 If actor=actor2 And promotim>0 And promotim<100
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(3),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-115,"Just do your job, referee...",1,1
 EndIf
EndIf
;------------ Promo 43 (I'll put it all on the line!) -------------
If script=43
 If actor=actor2 And promotim>3100 And promotim<3600
  If promotim<3250 And play1=0 Then Pop(0,5,1) : play1=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Your contract is finally reaching",1,1
  Text pX#(actor),pZ(actor)-130,"it's end. I can finally get rid of",1,1
  Text pX#(actor),pZ(actor)-115,"you! But now there's a different",1,1
  Text pX#(actor),pZ(actor)-100,"problem - you've still got the",1,1
  Text pX#(actor),pZ(actor)-85, "World championship in your hands.",1,1
 EndIf
 If actor=actor2 And promotim>2750 And promotim<3050
  If promotim<2900 And play2=0 Then Pop(0,6,1) : play2=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"I can't afford to have you walk",1,1
  Text pX#(actor),pZ(actor)-115,"out of here with that gold. I",1,1
  Text pX#(actor),pZ(actor)-100,"don't trust you with it...",1,1
 EndIf
 If actor=actor2 And promotim>2220 And promotim<2700
  If promotim<2450 And play3=0 Then Pop(0,3,1) : play3=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"God knows i've tried EVERYTHING",1,1
  Text pX#(actor),pZ(actor)-130,"to take it from you! I poisoned you,",1,1
  Text pX#(actor),pZ(actor)-115,"had you beaten, gassed you, and",1,1
  Text pX#(actor),pZ(actor)-100,"even blew you up! Just recently",1,1
  Text pX#(actor),pZ(actor)-85, "i even reduced you to a referee!",1,1
 EndIf
 If actor=actor1 And promotim>2100 And promotim<2200
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(3),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-115,"And none of it worked!",1,1
 EndIf
 If actor=actor2 And promotim>1600 And promotim<2080
  If promotim<1800 And play4=0 Then Pop(0,2,1) : play4=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Indeed. But now i'm prepared to",1,1
  Text pX#(actor),pZ(actor)-130,"pull out the very last resort. I'm",1,1
  Text pX#(actor),pZ(actor)-115,"prepared to put Federation Online",1,1
  Text pX#(actor),pZ(actor)-100,"ON THE LINE!!! One match at the",1,1
  Text pX#(actor),pZ(actor)-85, "end of the year - winner take all!",1,1
 EndIf
 If actor=actor2 And promotim>1050 And promotim<1550
  If promotim<1150 And play5=0 Then Pop(0,7,1) : play5=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"If i win, i take back the gold and",1,1
  Text pX#(actor),pZ(actor)-130,"kick you out forever. If you win,",1,1
  Text pX#(actor),pZ(actor)-115,"you become the sole owner of this",1,1
  Text pX#(actor),pZ(actor)-100,"very company!!! Either way, we",1,1
  Text pX#(actor),pZ(actor)-85, "never work with each other again!",1,1
 EndIf
 If actor=actor1 And promotim>900 And promotim<1000
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(3),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-115,"You'd really do that?!",1,1
 EndIf
 If actor=actor2 And promotim>350 And promotim<850
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"What've i got to lose? Federation",1,1
  Text pX#(actor),pZ(actor)-130,"Online goes down if i don't get",1,1
  Text pX#(actor),pZ(actor)-115,"rid of you anyway! Just one match.",1,1
  Text pX#(actor),pZ(actor)-100,"Me against you. The winner takes",1,1
  Text pX#(actor),pZ(actor)-85, "the show, the loser leaves town.",1,1
 EndIf
 If actor=actor1 And promotim>0 And promotim<300
  If promotim<300 And play6=0 Then Pop(0,2,1) : play6=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"I ACCEPT!!! But one last thing...",1,1
  Text pX#(actor),pZ(actor)-115,"Can we get this in writing - like",1,1
  Text pX#(actor),pZ(actor)-100,"some sort of... CONTRACT!",1,1
 EndIf
EndIf
;------------ Promo 44 (the last request) -------------
If script=44
 If actor=actor1 And promotim>1450 And promotim<1950
  If promotim<1500 And play1=0 Then Pop(0,5,1) : play1=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"This could be my last normal",1,1
  Text pX#(actor),pZ(actor)-130,"match here at Federation Online",1,1
  Text pX#(actor),pZ(actor)-115,"so i've been granted a 'last",1,1
  Text pX#(actor),pZ(actor)-100,"request'. That request involves",1,1
  Text pX#(actor),pZ(actor)-85, "you two, the brothers Whack...",1,1
 EndIf
 If actor=actor1 And promotim>900 And promotim<1400
  If promotim<900 And play2=0 Then Pop(0,2,1) : play2=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Ax, you said you always wanted",1,1
  Text pX#(actor),pZ(actor)-130,"to be up there with MDickie's",1,1
  Text pX#(actor),pZ(actor)-115,"pet champion, Oz. Well under",1,1
  Text pX#(actor),pZ(actor)-100,"MY regime that's possible...",1,1
  Text pX#(actor),pZ(actor)-85, "Tonight we have a 3-way match!",1,1
 EndIf
 If actor=actor2 And promotim>550 And promotim<850
  If promotim<500 And play3=0 Then Pop(0,3,1) : play3=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"That's great, but for the gold?",1,1
  Text pX#(actor),pZ(actor)-115,"Man, if you lose the title then",1,1
  Text pX#(actor),pZ(actor)-100,"your match next week is history!",1,1
 EndIf
 If actor=actor1 And promotim>0 And promotim<500
  If promotim<400 And play4=0 Then Pop(0,7,1) : play4=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Next week's match is set. Don't",1,1
  Text pX#(actor),pZ(actor)-130,"worry about it. Just enjoy this",1,1
  Text pX#(actor),pZ(actor)-115,"opportunity to prove yourself",1,1
  Text pX#(actor),pZ(actor)-100,"as a main event talent! Ring the",1,1
  Text pX#(actor),pZ(actor)-85, "bell - let's see who's the best!",1,1
 EndIf
EndIf
;------------ Promo 45 (the last night) -------------
If script=45
 If actor=actor2 And promotim>2300 And promotim<2800
  If promotim<2450 And play1=0 Then Pop(0,3,1) : play1=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"This is it! It's all going to be",1,1
  Text pX#(actor),pZ(actor)-130,"decided tonight, and what better",1,1
  Text pX#(actor),pZ(actor)-115,"way to see in the New Year! My",1,1
  Text pX#(actor),pZ(actor)-100,"new year's resolution will be",1,1
  Text pX#(actor),pZ(actor)-85, "to never work with YOU again!",1,1
 EndIf
 If actor=actor1 And promotim>1950 And promotim<2250
  If promotim<2100 And play2=0 Then Pop(0,2,1) : play2=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"My new year's resolution is to do",1,1
  Text pX#(actor),pZ(actor)-115,"a better job of booking this show",1,1
  Text pX#(actor),pZ(actor)-100,"than your sorry ass ever did!!!",1,1
 EndIf
 If actor=actor2 And promotim>1400 And promotim<1900
  If promotim<1600 And play3=0 Then Pop(0,6,1) : play3=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"OK, that's enough! Back to the",1,1
  Text pX#(actor),pZ(actor)-130,"match. Your touching family",1,1
  Text pX#(actor),pZ(actor)-115,"reunion last week gave me an",1,1
  Text pX#(actor),pZ(actor)-100,"idea. The brothers Whack will",1,1
  Text pX#(actor),pZ(actor)-85, "BOTH referee this match!",1,1
 EndIf
 If actor=actor2 And promotim>850 And promotim<1350
  If promotim<1000 And play4=0 Then Pop(0,5,1) : play4=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Just to make sure there's no",1,1
  Text pX#(actor),pZ(actor)-130,"funny business from you. Further",1,1
  Text pX#(actor),pZ(actor)-115,"more, this will be an Iron Man",1,1
  Text pX#(actor),pZ(actor)-100,"match: whoever scores the most",1,1
  Text pX#(actor),pZ(actor)-85, "falls in 15 minutes will win!",1,1
 EndIf
 If actor=actor1 And promotim>500 And promotim<800
  If promotim<700 And play5=0 Then Pop(0,7,1) : play5=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Enough talking. I can't wait to",1,1
  Text pX#(actor),pZ(actor)-115,"get my hands on this business!",1,1
  Text pX#(actor),pZ(actor)-100,"RING THAT BELL!!! LET'S GO!!!",1,1
 EndIf
 If actor=actor2 And promotim>300 And promotim<450
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-123,"Me neither!...",1,1
  Text pX#(actor),pZ(actor)-103,"Whack Oz, remember our deal...",1,1
 EndIf
 If actor=actor1 And promotim>200 And promotim<300
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-115,"What did you just say???!!!",1,1
 EndIf
 If actor=actor2 And promotim>0 And promotim<200
  If promotim<100 And play6=0 Then Pop(0,3,1) : play6=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-123,"Hmmm? ... I said: Oh,",1,1
  Text pX#(actor),pZ(actor)-103,"i'm sorry that's how you feel.",1,1
 EndIf
EndIf
End Function

;//////////////////////////// CAREER MATCHES /////////////////////////////////
.Stages
Function GetStage()
 ;---------------------------- JANUARY ------------------------------------
 ;1. OPENING NIGHT BRAWL
 If stage(playslot)=1
  promo=1 : destiny=0 : optDifficulty=0
  If route(playslot)=1 Then champInter=0 : champWorld=1 : champTag1=8 : champTag2=9
  ;match
  no_wrestlers=4 : no_refs=1 : matchtype=4 : rules=0 : teams=0
  pins=1 : subs=1 : kos=0 : injs=0 : bleeds=0
  optCage=0 : blasttim=0 : gastim=0 : optChamps=0 : timelim=0
  ;arena
  optBG=1 : optGround=1 : optRing=1 : optApron=2
  optEntrances=1 : optRailings=1 : optCrowd=4 : optSigns=1 : optVideo=2
  no_items=4 : optItems=0 : no_weaps=4 : optWeaps=0 : optItemLoc=0
  ;cast
  no_plays=no_wrestlers+no_refs
  pChar(1)=player(playslot) : pChar(2)=37 : pChar(3)=38 
  Repeat
   pChar(4)=Rnd(37,40)
  Until pChar(4)<>pChar(1) And pChar(4)<>pChar(2) And pChar(4)<>pChar(3)
  pChar(5)=20
  For cyc=1 To no_plays
   pControl(cyc)=0
  Next
  pControl(1)=3
 EndIf
 ;2. PRO DEBUT
 If stage(playslot)=2
  promo=2 : destiny=0 : optDifficulty=1
  If route(playslot)=1 Then champInter=0 : champWorld=1 : champTag1=8 : champTag2=9
  ;match
  no_wrestlers=2 : no_refs=1 : matchtype=1 : rules=1 : teams=0
  pins=1 : subs=1 : kos=0 : injs=0 : bleeds=0
  optCage=0 : blasttim=0 : gastim=0 : optChamps=0 : timelim=15
  ;arena
  optBG=1 : optGround=1 : optRing=1 : optApron=2
  optEntrances=1 : optRailings=1 : optCrowd=2 : optSigns=1 : optVideo=0
  no_items=2 : optItems=no_itemOpts : no_weaps=2 : optWeaps=no_weapOpts : optItemLoc=1
  ;cast
  no_plays=no_wrestlers+no_refs
  pChar(1)=player(playslot) : pChar(2)=19
  pChar(3)=Rnd(31,36)
  For cyc=1 To no_plays
   pControl(cyc)=0
  Next
  pControl(1)=3
 EndIf
 ;3. WOODROW AND BOB CONFRONT
 If stage(playslot)=3
  promo=3 : destiny=1 : optDifficulty=1
  If route(playslot)=1 Then champInter=0 : champWorld=1 : champTag1=8 : champTag2=9
  ;match
  no_wrestlers=2 : no_refs=1 : matchtype=1 : rules=1 : teams=0
  pins=1 : subs=1 : kos=0 : injs=0 : bleeds=0
  optCage=0 : blasttim=0 : gastim=0 : optChamps=0 : timelim=15
  ;arena
  optBG=1 : optGround=1 : optRing=1 : optApron=2
  optEntrances=1 : optRailings=1 : optCrowd=2 : optSigns=1 : optVideo=0
  no_items=2 : optItems=no_itemOpts : no_weaps=2 : optWeaps=no_weapOpts : optItemLoc=1
  ;cast
  no_plays=no_wrestlers+no_refs
  pChar(1)=player(playslot) : pChar(2)=13
  pChar(3)=Rnd(31,36)
  For cyc=1 To no_plays
   pControl(cyc)=0
  Next
  pControl(1)=3
 EndIf
 ;4. BIG BUMPZ PPV
 If stage(playslot)=4
  promo=4 : destiny=0 : optDifficulty=1
  If route(playslot)=1 Then champInter=0 : champWorld=1 : champTag1=8 : champTag2=9
  ;match
  no_wrestlers=4 : no_refs=1 : matchtype=1 : rules=1 : teams=2
  pins=1 : subs=1 : kos=0 : injs=0 : bleeds=0
  optCage=0 : blasttim=0 : gastim=0 : optChamps=0 : timelim=20
  ;arena
  optBG=1 : optGround=4 : optRing=4 : optApron=3
  optEntrances=1 : optRailings=1 : optCrowd=4 : optSigns=1 : optVideo=2
  no_items=2 : optItems=no_itemOpts : no_weaps=2 : optWeaps=no_weapOpts : optItemLoc=1
  ;cast
  no_plays=no_wrestlers+no_refs
  pChar(1)=player(playslot) : pChar(2)=26 : pChar(3)=19 : pChar(4)=13
  pChar(5)=Rnd(31,36)
  pTeam(1)=1 : pTeam(2)=1 : pTeam(3)=2 : pTeam(4)=2
  guy1=1 : guy2=3 : guysleft1=2 : guysleft2=2
  For cyc=1 To no_plays
   pControl(cyc)=0
  Next
  pControl(1)=3
 EndIf
 ;---------------------------- FEBRUARY ------------------------------------
 ;5. INTER TOURNAMENT 1st Round
 If stage(playslot)=5
  promo=5 : destiny=0 : optDifficulty=1
  If route(playslot)=1 Then champInter=0 : champWorld=1 : champTag1=8 : champTag2=9
  ;match
  no_wrestlers=2 : no_refs=1 : matchtype=1 : rules=2 : teams=0
  pins=1 : subs=1 : kos=0 : injs=0 : bleeds=0
  optCage=0 : blasttim=0 : gastim=0 : optChamps=0 : timelim=15
  ;arena
  optBG=1 : optGround=1 : optRing=1 : optApron=2
  optEntrances=1 : optRailings=1 : optCrowd=2 : optSigns=1 : optVideo=0
  no_items=2 : optItems=no_itemOpts : no_weaps=2 : optWeaps=no_weapOpts : optItemLoc=1
  ;cast
  no_plays=no_wrestlers+no_refs
  pChar(1)=player(playslot) : pChar(2)=18
  pChar(3)=Rnd(31,36)
  For cyc=1 To no_plays
   pControl(cyc)=0
  Next
  pControl(1)=3
 EndIf
 ;6. INTER TOURNAMENT 2nd Round
 If stage(playslot)=6
  promo=0 : destiny=0 : optDifficulty=1
  If route(playslot)=1 Then champInter=0 : champWorld=1 : champTag1=8 : champTag2=9
  ;match
  no_wrestlers=2 : no_refs=1 : matchtype=1 : rules=2 : teams=0
  pins=1 : subs=1 : kos=0 : injs=0 : bleeds=0
  optCage=0 : blasttim=0 : gastim=0 : optChamps=0 : timelim=15
  ;arena
  optBG=1 : optGround=1 : optRing=1 : optApron=2
  optEntrances=1 : optRailings=1 : optCrowd=2 : optSigns=1 : optVideo=0
  no_items=2 : optItems=no_itemOpts : no_weaps=2 : optWeaps=no_weapOpts : optItemLoc=1
  ;cast
  no_plays=no_wrestlers+no_refs
  pChar(1)=player(playslot) : pChar(2)=11
  pChar(3)=Rnd(31,36)
  For cyc=1 To no_plays
   pControl(cyc)=0
  Next
  pControl(1)=3
 EndIf
 ;7. INTER TOURNAMENT 3rd Round
 If stage(playslot)=7
  promo=0 : destiny=0 : optDifficulty=1
  If route(playslot)=1 Then champInter=0 : champWorld=1 : champTag1=8 : champTag2=9
  ;match
  no_wrestlers=2 : no_refs=1 : matchtype=1 : rules=2 : teams=0
  pins=1 : subs=1 : kos=0 : injs=0 : bleeds=0
  optCage=0 : blasttim=0 : gastim=0 : optChamps=0 : timelim=15
  ;arena
  optBG=1 : optGround=1 : optRing=1 : optApron=2
  optEntrances=1 : optRailings=1 : optCrowd=3 : optSigns=1 : optVideo=0
  no_items=2 : optItems=no_itemOpts : no_weaps=2 : optWeaps=no_weapOpts : optItemLoc=1
  ;cast
  no_plays=no_wrestlers+no_refs
  pChar(1)=player(playslot) : pChar(2)=16
  pChar(3)=Rnd(31,36)
  For cyc=1 To no_plays
   pControl(cyc)=0
  Next
  pControl(1)=3
 EndIf
 ;8. INTER TOURNAMENT FINAL
 If stage(playslot)=8
  promo=6 : destiny=0 : optDifficulty=2
  If route(playslot)=1 Then champInter=0 : champWorld=1 : champTag1=8 : champTag2=9
  ;match
  no_wrestlers=2 : no_refs=1 : matchtype=1 : rules=2 : teams=0
  pins=1 : subs=1 : kos=0 : injs=0 : bleeds=0
  optCage=0 : blasttim=0 : gastim=0 : optChamps=3 : timelim=0
  ;arena
  optBG=6 : optGround=1 : optRing=2 : optApron=9
  optEntrances=1 : optRailings=1 : optCrowd=4 : optSigns=1 : optVideo=2
  no_items=2 : optItems=no_itemOpts : no_weaps=2 : optWeaps=no_weapOpts : optItemLoc=1
  ;cast
  no_plays=no_wrestlers+no_refs
  pChar(1)=player(playslot) : pChar(2)=26
  pChar(3)=20
  For cyc=1 To no_plays
   pControl(cyc)=0
  Next
  pControl(1)=3
 EndIf
 ;---------------------------- MARCH ------------------------------------
 ;9. First Night As Champ
 If stage(playslot)=9
  promo=7 : destiny=0 : optDifficulty=2
  If route(playslot)=1 Then champInter=player(playslot) : champWorld=1 : champTag1=8 : champTag2=9
  ;match
  no_wrestlers=4 : no_refs=1 : matchtype=1 : rules=1 : teams=2
  pins=1 : subs=1 : kos=0 : injs=0 : bleeds=0
  optCage=0 : blasttim=0 : gastim=0 : optChamps=1 : timelim=20
  ;arena
  optBG=1 : optGround=3 : optRing=1 : optApron=2
  optEntrances=1 : optRailings=1 : optCrowd=3 : optSigns=1 : optVideo=0
  no_items=2 : optItems=no_itemOpts : no_weaps=2 : optWeaps=no_weapOpts : optItemLoc=1
  ;cast
  no_plays=no_wrestlers+no_refs
  pChar(1)=player(playslot) : pChar(2)=26 : pChar(3)=15 : pChar(4)=27
  pChar(5)=Rnd(31,36)
  pTeam(1)=1 : pTeam(2)=1 : pTeam(3)=2 : pTeam(4)=2
  guy1=1 : guy2=3 : guysleft1=2 : guysleft2=2
  For cyc=1 To no_plays
   pControl(cyc)=0
  Next
  pControl(1)=3
 EndIf
 ;10. BULL asks for a shot
 If stage(playslot)=10
  promo=8 : destiny=0 : optDifficulty=2
  If route(playslot)=1 Then champInter=player(playslot) : champWorld=1 : champTag1=8 : champTag2=9
  ;match
  no_wrestlers=2 : no_refs=1 : matchtype=1 : rules=1 : teams=0
  pins=1 : subs=1 : kos=0 : injs=0 : bleeds=0
  optCage=0 : blasttim=0 : gastim=0 : optChamps=1 : timelim=15
  ;arena
  optBG=1 : optGround=1 : optRing=1 : optApron=2
  optEntrances=1 : optRailings=1 : optCrowd=2 : optSigns=1 : optVideo=0
  no_items=2 : optItems=no_itemOpts : no_weaps=2 : optWeaps=no_weapOpts : optItemLoc=1
  ;cast
  no_plays=no_wrestlers+no_refs
  pChar(1)=player(playslot) : pChar(2)=21
  pChar(3)=12
  For cyc=1 To no_plays
   pControl(cyc)=0
  Next
  pControl(1)=3
 EndIf
 ;11. MONICA Turns
 If stage(playslot)=11
  promo=9 : destiny=1 : optDifficulty=2
  If route(playslot)=1 Then champInter=player(playslot) : champWorld=1 : champTag1=8 : champTag2=9
  ;match
  no_wrestlers=4 : no_refs=1 : matchtype=1 : rules=1 : teams=2
  pins=1 : subs=1 : kos=0 : injs=0 : bleeds=0
  optCage=0 : blasttim=0 : gastim=0 : optChamps=1 : timelim=20
  ;arena
  optBG=1 : optGround=1 : optRing=1 : optApron=2
  optEntrances=1 : optRailings=1 : optCrowd=2 : optSigns=1 : optVideo=0
  no_items=2 : optItems=no_itemOpts : no_weaps=2 : optWeaps=no_weapOpts : optItemLoc=1
  ;cast
  no_plays=no_wrestlers+no_refs
  pChar(1)=player(playslot) : pChar(2)=26 : pChar(3)=12 : pChar(4)=21
  pChar(5)=Rnd(31,36)
  pTeam(1)=1 : pTeam(2)=2 : pTeam(3)=2 : pTeam(4)=2
  guy1=1 : guy2=3 : guysleft1=1 : guysleft2=3
  For cyc=1 To no_plays
   pControl(cyc)=0
  Next
  pControl(1)=3
 EndIf
 ;12. HISTORY Triple Threat
 If stage(playslot)=12
  promo=0 : destiny=0 : optDifficulty=2
  If route(playslot)=1 Then champInter=player(playslot) : champWorld=1 : champTag1=8 : champTag2=9
  ;match
  no_wrestlers=3 : no_refs=1 : matchtype=1 : rules=0 : teams=0
  pins=1 : subs=1 : kos=0 : injs=0 : bleeds=0
  optCage=0 : blasttim=0 : gastim=0 : optChamps=1 : timelim=15
  ;arena
  optBG=5 : optGround=4 : optRing=1 : optApron=7
  optEntrances=1 : optRailings=1 : optCrowd=4 : optSigns=1 : optVideo=2
  no_items=5 : optItems=0 : no_weaps=5 : optWeaps=0 : optItemLoc=0
  ;cast
  no_plays=no_wrestlers+no_refs
  pChar(1)=player(playslot) : pChar(2)=26 : pChar(3)=12
  pChar(4)=Rnd(31,36)
  For cyc=1 To no_plays
   pControl(cyc)=0
  Next
  pControl(1)=3
 EndIf
 ;------------------------ APRIL ---------------------------------------
 ;13. BULL asks for tag partner
 If stage(playslot)=13
  promo=10 : destiny=0 : optDifficulty=2
  If route(playslot)=1 Then champInter=player(playslot) : champWorld=1 : champTag1=8 : champTag2=9
  ;match
  no_wrestlers=2 : no_refs=1 : matchtype=1 : rules=1 : teams=0
  pins=1 : subs=1 : kos=0 : injs=0 : bleeds=0
  optCage=0 : blasttim=0 : gastim=0 : optChamps=1 : timelim=15
  ;arena
  optBG=1 : optGround=1 : optRing=1 : optApron=2
  optEntrances=1 : optRailings=1 : optCrowd=2 : optSigns=1 : optVideo=0
  no_items=2 : optItems=no_itemOpts : no_weaps=2 : optWeaps=no_weapOpts : optItemLoc=1
  ;cast
  no_plays=no_wrestlers+no_refs
  pChar(1)=player(playslot) : pChar(2)=6
  pChar(3)=Rnd(31,36)
  For cyc=1 To no_plays
   pControl(cyc)=0
  Next
  pControl(1)=3
 EndIf
 ;14. TAG contendership
 If stage(playslot)=14
  promo=11 : destiny=0 : optDifficulty=2
  If route(playslot)=1 Then champInter=player(playslot) : champWorld=1 : champTag1=8 : champTag2=9
  ;match
  no_wrestlers=4 : no_refs=1 : matchtype=1 : rules=1 : teams=2
  pins=1 : subs=1 : kos=0 : injs=0 : bleeds=0
  optCage=0 : blasttim=0 : gastim=0 : optChamps=1 : timelim=20
  ;arena
  optBG=7 : optGround=3 : optRing=2 : optApron=10
  optEntrances=1 : optRailings=1 : optCrowd=1 : optSigns=1 : optVideo=1
  no_items=2 : optItems=no_itemOpts : no_weaps=2 : optWeaps=no_weapOpts : optItemLoc=1
  ;cast
  no_plays=no_wrestlers+no_refs
  pChar(1)=player(playslot) : pChar(2)=12 : pChar(3)=14 : pChar(4)=15
  pChar(5)=Rnd(31,36)
  pTeam(1)=1 : pTeam(2)=1 : pTeam(3)=2 : pTeam(4)=2
  guy1=1 : guy2=3 : guysleft1=2 : guysleft2=2
  For cyc=1 To no_plays
   pControl(cyc)=0
  Next
  pControl(1)=3
 EndIf
 ;15. UK Title defence
 If stage(playslot)=15
  promo=12 : destiny=0 : optDifficulty=2
  If route(playslot)=1 Then champInter=player(playslot) : champWorld=1 : champTag1=8 : champTag2=9
  ;match
  no_wrestlers=2 : no_refs=1 : matchtype=1 : rules=1 : teams=0
  pins=1 : subs=1 : kos=0 : injs=0 : bleeds=0
  optCage=0 : blasttim=0 : gastim=0 : optChamps=1 : timelim=15
  ;arena
  optBG=2 : optGround=2 : optRing=2 : optApron=10
  optEntrances=1 : optRailings=1 : optCrowd=1 : optSigns=1 : optVideo=1
  no_items=2 : optItems=no_itemOpts : no_weaps=2 : optWeaps=no_weapOpts : optItemLoc=1
  ;cast
  no_plays=no_wrestlers+no_refs
  pChar(1)=player(playslot) : pChar(2)=5
  pChar(3)=Rnd(31,36)
  For cyc=1 To no_plays
   pControl(cyc)=0
  Next
  pControl(1)=3
 EndIf
 ;16. TAG championship
 If stage(playslot)=16
  promo=13 : destiny=0 : optDifficulty=2
  If route(playslot)=1 Then champInter=player(playslot) : champWorld=1 : champTag1=8 : champTag2=9
  ;match
  no_wrestlers=4 : no_refs=1 : matchtype=1 : rules=1 : teams=2
  pins=1 : subs=1 : kos=0 : injs=0 : bleeds=0
  optCage=0 : blasttim=0 : gastim=0 : optChamps=1 : timelim=20
  ;arena
  optBG=8 : optGround=4 : optRing=2 : optApron=10
  optEntrances=1 : optRailings=1 : optCrowd=4 : optSigns=1 : optVideo=1
  no_items=2 : optItems=no_itemOpts : no_weaps=2 : optWeaps=no_weapOpts : optItemLoc=1
  ;cast
  no_plays=no_wrestlers+no_refs
  pChar(1)=player(playslot) : pChar(2)=12 : pChar(3)=8 : pChar(4)=9
  pChar(5)=Rnd(31,36)
  pTeam(1)=1 : pTeam(2)=1 : pTeam(3)=2 : pTeam(4)=2
  guy1=1 : guy2=3 : guysleft1=2 : guysleft2=2
  For cyc=1 To no_plays
   pControl(cyc)=0
  Next
  pControl(1)=3
 EndIf
 ;-------------------------- MAY -----------------------------------------
 ;17. introducing the cons
 If stage(playslot)=17
  promo=14 : destiny=0 : optDifficulty=2
  If route(playslot)=1 Then champInter=player(playslot) : champWorld=1 : champTag1=player(playslot) : champTag2=12
  ;match
  no_wrestlers=4 : no_refs=1 : matchtype=1 : rules=1 : teams=2
  pins=1 : subs=1 : kos=0 : injs=0 : bleeds=0
  optCage=0 : blasttim=0 : gastim=0 : optChamps=1 : timelim=20
  ;arena
  optBG=1 : optGround=1 : optRing=1 : optApron=2
  optEntrances=1 : optRailings=1 : optCrowd=2 : optSigns=1 : optVideo=1
  no_items=2 : optItems=no_itemOpts : no_weaps=2 : optWeaps=no_weapOpts : optItemLoc=1
  ;cast
  no_plays=no_wrestlers+no_refs
  pChar(1)=player(playslot) : pChar(2)=12 : pChar(3)=29 : pChar(4)=30
  pChar(5)=Rnd(31,36)
  pTeam(1)=1 : pTeam(2)=1 : pTeam(3)=2 : pTeam(4)=2
  guy1=1 : guy2=3 : guysleft1=2 : guysleft2=2
  For cyc=1 To no_plays
   pControl(cyc)=0
  Next
  pControl(1)=3
 EndIf
 ;18. Con Inter Title defence
 If stage(playslot)=18
  promo=15 : destiny=0 : optDifficulty=2
  If route(playslot)=1 Then champInter=player(playslot) : champWorld=1 : champTag1=player(playslot) : champTag2=12
  ;match
  no_wrestlers=2 : no_refs=1 : matchtype=1 : rules=0 : teams=0
  pins=1 : subs=1 : kos=0 : injs=0 : bleeds=0
  optCage=0 : blasttim=0 : gastim=0 : optChamps=1 : timelim=15
  ;arena
  optBG=1 : optGround=1 : optRing=1 : optApron=2
  optEntrances=1 : optRailings=1 : optCrowd=1 : optSigns=1 : optVideo=0
  no_items=5 : optItems=0 : no_weaps=5 : optWeaps=0 : optItemLoc=0
  ;cast
  no_plays=no_wrestlers+no_refs
  pChar(1)=player(playslot) : pChar(2)=29
  pChar(3)=Rnd(31,36)
  For cyc=1 To no_plays
   pControl(cyc)=0
  Next
  pControl(1)=3
 EndIf
 ;19. give up the inter!
 If stage(playslot)=19
  promo=16 : destiny=0 : optDifficulty=2
  If route(playslot)=1 Then champInter=player(playslot) : champWorld=1 : champTag1=player(playslot) : champTag2=12
  ;match
  no_wrestlers=4 : no_refs=1 : matchtype=1 : rules=1 : teams=2
  pins=1 : subs=1 : kos=0 : injs=0 : bleeds=0
  optCage=0 : blasttim=0 : gastim=0 : optChamps=1 : timelim=20
  ;arena
  optBG=1 : optGround=1 : optRing=1 : optApron=2
  optEntrances=1 : optRailings=1 : optCrowd=2 : optSigns=1 : optVideo=1
  no_items=2 : optItems=no_itemOpts : no_weaps=2 : optWeaps=no_weapOpts : optItemLoc=1
  ;cast
  no_plays=no_wrestlers+no_refs
  pChar(1)=player(playslot) : pChar(2)=12 : pChar(3)=13 : pChar(4)=19
  pChar(5)=Rnd(31,36)
  pTeam(1)=1 : pTeam(2)=1 : pTeam(3)=2 : pTeam(4)=2
  guy1=1 : guy2=3 : guysleft1=2 : guysleft2=2
  For cyc=1 To no_plays
   pControl(cyc)=0
  Next
  pControl(1)=3
 EndIf
 ;20. LOCKDOWN!
 If stage(playslot)=20
  promo=17 : destiny=1 : optDifficulty=3
  If route(playslot)=1 Then champInter=player(playslot) : champWorld=1 : champTag1=player(playslot) : champTag2=12
  ;match
  no_wrestlers=2 : no_refs=1 : matchtype=1 : rules=0 : teams=0
  pins=1 : subs=1 : kos=0 : injs=0 : bleeds=0
  optCage=1 : blasttim=0 : gastim=0 : optChamps=1 : timelim=0
  ;arena
  optBG=6 : optGround=1 : optRing=5 : optApron=4
  optEntrances=1 : optRailings=0 : optCrowd=4 : optSigns=1 : optVideo=2
  no_items=0 : optItems=0 : no_weaps=0 : optWeaps=0 : optItemLoc=1
  ;cast
  no_plays=no_wrestlers+no_refs
  pChar(1)=player(playslot) : pChar(2)=30
  pChar(3)=Rnd(31,36)
  For cyc=1 To no_plays
   pControl(cyc)=0
  Next
  pControl(1)=3
 EndIf
 ;--------------------------------- JUNE -----------------------------------
 ;21. Bull learns about the vacant inter title
 If stage(playslot)=21
  promo=18 : destiny=0 : optDifficulty=2
  If route(playslot)=1 Then champInter=0 : champWorld=1 : champTag1=player(playslot) : champTag2=12
  ;match
  no_wrestlers=4 : no_refs=1 : matchtype=1 : rules=1 : teams=2
  pins=1 : subs=1 : kos=0 : injs=0 : bleeds=0
  optCage=0 : blasttim=0 : gastim=0 : optChamps=1 : timelim=20
  ;arena
  optBG=1 : optGround=1 : optRing=1 : optApron=2
  optEntrances=1 : optRailings=1 : optCrowd=2 : optSigns=1 : optVideo=0
  no_items=2 : optItems=no_itemOpts : no_weaps=2 : optWeaps=no_weapOpts : optItemLoc=1
  ;cast
  no_plays=no_wrestlers+no_refs
  pChar(1)=player(playslot) : pChar(2)=12 : pChar(3)=8 : pChar(4)=9
  pChar(5)=Rnd(31,36)
  pTeam(1)=1 : pTeam(2)=1 : pTeam(3)=2 : pTeam(4)=2
  guy1=1 : guy2=3 : guysleft1=2 : guysleft2=2
  For cyc=1 To no_plays
   pControl(cyc)=0
  Next
  pControl(1)=3
 EndIf
 ;22. Bull leaves you!
 If stage(playslot)=22
  promo=19 : destiny=1 : optDifficulty=3
  If route(playslot)=1 Then champInter=0 : champWorld=1 : champTag1=player(playslot) : champTag2=12
  ;match
  no_wrestlers=3 : no_refs=1 : matchtype=1 : rules=0 : teams=1
  pins=1 : subs=1 : kos=0 : injs=0 : bleeds=0
  optCage=0 : blasttim=0 : gastim=0 : optChamps=1 : timelim=20
  ;arena
  optBG=1 : optGround=4 : optRing=1 : optApron=2
  optEntrances=1 : optRailings=1 : optCrowd=2 : optSigns=1 : optVideo=0
  no_items=5 : optItems=0 : no_weaps=5 : optWeaps=0 : optItemLoc=0
  ;cast
  no_plays=no_wrestlers+no_refs
  pChar(1)=player(playslot) : pChar(2)=29 : pChar(3)=30
  pChar(4)=Rnd(31,36)
  pTeam(1)=1 : pTeam(2)=2 : pTeam(3)=2
  guy1=1 : guy2=3 : guysleft1=1 : guysleft2=2
  For cyc=1 To no_plays
   pControl(cyc)=0
  Next
  pControl(1)=3
 EndIf
 ;23. Back to normal
 If stage(playslot)=23
  promo=20 : destiny=0 : optDifficulty=2
  If route(playslot)=1 Then champInter=5 : champWorld=1 : champTag1=29 : champTag2=30
  ;match
  no_wrestlers=2 : no_refs=1 : matchtype=1 : rules=1 : teams=0
  pins=1 : subs=1 : kos=0 : injs=0 : bleeds=0
  optCage=0 : blasttim=0 : gastim=0 : optChamps=0 : timelim=15
  ;arena
  optBG=1 : optGround=1 : optRing=1 : optApron=2
  optEntrances=1 : optRailings=1 : optCrowd=2 : optSigns=1 : optVideo=0
  no_items=2 : optItems=no_itemOpts : no_weaps=2 : optWeaps=no_weapOpts : optItemLoc=1
  ;cast
  no_plays=no_wrestlers+no_refs
  pChar(1)=player(playslot) : pChar(2)=14
  pChar(3)=Rnd(31,36)
  For cyc=1 To no_plays
   pControl(cyc)=0
  Next
  pControl(1)=3
 EndIf
 ;24. MOST WANTED
 If stage(playslot)=24
  promo=21 : destiny=0 : optDifficulty=2
  If route(playslot)=1 Then champInter=5 : champWorld=1 : champTag1=29 : champTag2=30
  ;match
  no_wrestlers=2 : no_refs=1 : matchtype=4 : rules=0 : teams=0
  pins=0 : subs=0 : kos=1 : injs=1 : bleeds=0
  optCage=0 : blasttim=0 : gastim=0 : optChamps=0 : timelim=0
  ;arena
  optBG=1 : optGround=4 : optRing=3 : optApron=5
  optEntrances=1 : optRailings=1 : optCrowd=4 : optSigns=1 : optVideo=2
  no_items=5 : optItems=0 : no_weaps=5 : optWeaps=0 : optItemLoc=0
  ;cast
  no_plays=no_wrestlers+no_refs
  pChar(1)=player(playslot) : pChar(2)=12
  pChar(3)=Rnd(31,36)
  For cyc=1 To no_plays
   pControl(cyc)=0
  Next
  pControl(1)=3
 EndIf
 ;---------------------------- JULY -----------------------------------
 ;25. You could be a star!
 If stage(playslot)=25
  promo=22 : destiny=0 : optDifficulty=2
  If route(playslot)=1 Then champInter=5 : champWorld=1 : champTag1=29 : champTag2=30
  ;match
  no_wrestlers=2 : no_refs=1 : matchtype=1 : rules=1 : teams=0
  pins=1 : subs=1 : kos=0 : injs=0 : bleeds=0
  optCage=0 : blasttim=0 : gastim=0 : optChamps=0 : timelim=15
  ;arena
  optBG=1 : optGround=2 : optRing=1 : optApron=2
  optEntrances=1 : optRailings=1 : optCrowd=3 : optSigns=1 : optVideo=0
  no_items=2 : optItems=no_itemOpts : no_weaps=2 : optWeaps=no_weapOpts : optItemLoc=1
  ;cast
  no_plays=no_wrestlers+no_refs
  pChar(1)=player(playslot) : pChar(2)=16
  pChar(3)=Rnd(31,36)
  For cyc=1 To no_plays
   pControl(cyc)=0
  Next
  pControl(1)=3
 EndIf
 ;26. Ruthless Aggression
 If stage(playslot)=26
  promo=23 : destiny=0 : optDifficulty=0
  If route(playslot)=1 Then champInter=5 : champWorld=1 : champTag1=29 : champTag2=30
  ;match
  no_wrestlers=2 : no_refs=1 : matchtype=4 : rules=0 : teams=0
  pins=0 : subs=0 : kos=1 : injs=1 : bleeds=1
  optCage=0 : blasttim=0 : gastim=0 : optChamps=0 : timelim=0
  ;arena
  optBG=1 : optGround=1 : optRing=1 : optApron=2
  optEntrances=1 : optRailings=1 : optCrowd=2 : optSigns=1 : optVideo=0
  no_items=4 : optItems=0 : no_weaps=4 : optWeaps=0 : optItemLoc=1
  ;cast
  no_plays=no_wrestlers+no_refs
  pChar(1)=player(playslot) : pChar(2)=31
  pChar(3)=20
  For cyc=1 To no_plays
   pControl(cyc)=0
  Next
  pControl(1)=3
 EndIf
 ;27. Marry me!
 If stage(playslot)=27
  promo=24 : destiny=0 : optDifficulty=2
  If route(playslot)=1 Then champInter=5 : champWorld=1 : champTag1=29 : champTag2=30
  ;match
  no_wrestlers=2 : no_refs=1 : matchtype=1 : rules=1 : teams=0
  pins=1 : subs=1 : kos=0 : injs=0 : bleeds=0
  optCage=0 : blasttim=0 : gastim=0 : optChamps=0 : timelim=15
  ;arena
  optBG=1 : optGround=1 : optRing=1 : optApron=2
  optEntrances=1 : optRailings=1 : optCrowd=3 : optSigns=1 : optVideo=0
  no_items=2 : optItems=no_itemOpts : no_weaps=2 : optWeaps=no_weapOpts : optItemLoc=1
  ;cast
  no_plays=no_wrestlers+no_refs
  pChar(1)=player(playslot) : pChar(2)=25
  pChar(3)=Rnd(31,36)
  For cyc=1 To no_plays
   pControl(cyc)=0
  Next
  pControl(1)=3
 EndIf
 ;28. DOLLAR BRAWL
 If stage(playslot)=28
  promo=25 : destiny=0 : optDifficulty=2
  If route(playslot)=1 Then champInter=5 : champWorld=3 : champTag1=29 : champTag2=30
  ;match
  no_wrestlers=4 : no_refs=1 : matchtype=4 : rules=0 : teams=0
  pins=1 : subs=1 : kos=0 : injs=0 : bleeds=0
  optCage=0 : blasttim=0 : gastim=0 : optChamps=0 : timelim=0
  ;arena
  optBG=5 : optGround=1 : optRing=3 : optApron=11
  optEntrances=1 : optRailings=1 : optCrowd=4 : optSigns=1 : optVideo=2
  no_items=5 : optItems=0 : no_weaps=5 : optWeaps=0 : optItemLoc=0
  ;cast
  no_plays=no_wrestlers+no_refs
  pChar(1)=player(playslot) : pChar(2)=25 : pChar(3)=4 : pChar(4)=10
  pChar(5)=20
  For cyc=1 To no_plays
   pControl(cyc)=0
  Next
  pControl(1)=3
 EndIf
 ;------------------------- AUGUST ---------------------------------
 ;29. I'm ill!
 If stage(playslot)=29
  promo=26 : destiny=1 : optDifficulty=2
  If route(playslot)=1 Then champInter=5 : champWorld=1 : champTag1=29 : champTag2=30
  ;match
  no_wrestlers=2 : no_refs=1 : matchtype=1 : rules=1 : teams=0
  pins=1 : subs=1 : kos=0 : injs=0 : bleeds=0
  optCage=0 : blasttim=0 : gastim=0 : optChamps=0 : timelim=15
  ;arena
  optBG=1 : optGround=1 : optRing=1 : optApron=2
  optEntrances=1 : optRailings=1 : optCrowd=1 : optSigns=1 : optVideo=0
  no_items=2 : optItems=no_itemOpts : no_weaps=2 : optWeaps=no_weapOpts : optItemLoc=1
  ;cast
  no_plays=no_wrestlers+no_refs
  pChar(1)=player(playslot) : pChar(2)=11
  pChar(3)=Rnd(31,36)
  For cyc=1 To no_plays
   pControl(cyc)=0
  Next
  pControl(1)=3
 EndIf
 ;30. Doctor's opinion!
 If stage(playslot)=30
  promo=27 : destiny=1 : optDifficulty=3
  If route(playslot)=1 Then champInter=5 : champWorld=3 : champTag1=29 : champTag2=30
  ;match
  no_wrestlers=3 : no_refs=1 : matchtype=0 : rules=0 : teams=1
  pins=0 : subs=0 : kos=0 : injs=0 : bleeds=0
  optCage=0 : blasttim=0 : gastim=0 : optChamps=0 : timelim=1
  ;arena
  optBG=1 : optGround=1 : optRing=1 : optApron=12
  optEntrances=1 : optRailings=1 : optCrowd=2 : optSigns=1 : optVideo=0
  no_items=2 : optItems=no_itemOpts : no_weaps=2 : optWeaps=no_weapOpts : optItemLoc=1
  ;cast
  no_plays=no_wrestlers+no_refs
  pChar(1)=player(playslot) : pChar(2)=20 : pChar(3)=32
  pChar(4)=Rnd(31,36)
  pTeam(1)=1 : pTeam(2)=2 : pTeam(3)=2
  guy1=1 : guy2=3 : guysleft1=1 : guysleft2=2
  For cyc=1 To no_plays
   pControl(cyc)=0
  Next
  pControl(1)=3
 EndIf
 ;31. It's a ruse!
 If stage(playslot)=31
  promo=28 : destiny=0 : optDifficulty=2
  If route(playslot)=1 Then champInter=5 : champWorld=3 : champTag1=29 : champTag2=30
  ;match
  no_wrestlers=2 : no_refs=1 : matchtype=1 : rules=1 : teams=0
  pins=1 : subs=1 : kos=0 : injs=0 : bleeds=0
  optCage=0 : blasttim=0 : gastim=0 : optChamps=0 : timelim=15
  ;arena
  optBG=1 : optGround=4 : optRing=1 : optApron=2
  optEntrances=1 : optRailings=1 : optCrowd=3 : optSigns=1 : optVideo=0
  no_items=2 : optItems=no_itemOpts : no_weaps=2 : optWeaps=no_weapOpts : optItemLoc=1
  ;cast
  no_plays=no_wrestlers+no_refs
  pChar(1)=player(playslot) : pChar(2)=1
  pChar(3)=Rnd(31,36)
  For cyc=1 To no_plays
   pControl(cyc)=0
  Next
  pControl(1)=3
 EndIf
 ;32. World title shot at The MDome!
 If stage(playslot)=32
  promo=29 : destiny=0 : optDifficulty=3
  If route(playslot)=1 Then champInter=5 : champWorld=3 : champTag1=29 : champTag2=30
  ;match
  no_wrestlers=2 : no_refs=1 : matchtype=1 : rules=1 : teams=0
  pins=1 : subs=1 : kos=0 : injs=0 : bleeds=0
  optCage=0 : blasttim=0 : gastim=0 : optChamps=1 : timelim=0
  ;arena
  optBG=4 : optGround=2 : optRing=4 : optApron=8
  optEntrances=1 : optRailings=1 : optCrowd=3 : optSigns=1 : optVideo=2
  no_items=2 : optItems=no_itemOpts : no_weaps=2 : optWeaps=no_weapOpts : optItemLoc=1
  ;cast
  no_plays=no_wrestlers+no_refs
  pChar(1)=player(playslot) : pChar(2)=3
  pChar(3)=Rnd(31,36)
  For cyc=1 To no_plays
   pControl(cyc)=0
  Next
  pControl(1)=3
 EndIf
 ;-------------------------------- SEPTEMBER ------------------------------
 ;33. i helped you!
 If stage(playslot)=33
  promo=30 : destiny=0 : optDifficulty=2
  If route(playslot)=1 Then champInter=5 : champWorld=player(playslot) : champTag1=29 : champTag2=30
  ;match
  no_wrestlers=4 : no_refs=1 : matchtype=1 : rules=1 : teams=2
  pins=1 : subs=1 : kos=0 : injs=0 : bleeds=0
  optCage=0 : blasttim=0 : gastim=0 : optChamps=1 : timelim=20
  ;arena
  optBG=1 : optGround=1 : optRing=1 : optApron=2
  optEntrances=1 : optRailings=1 : optCrowd=2 : optSigns=1 : optVideo=1
  no_items=2 : optItems=no_itemOpts : no_weaps=2 : optWeaps=no_weapOpts : optItemLoc=1
  ;cast
  no_plays=no_wrestlers+no_refs
  pChar(1)=player(playslot) : pChar(2)=1 : pChar(3)=2 : pChar(4)=18
  pChar(5)=Rnd(31,36)
  pTeam(1)=1 : pTeam(2)=1 : pTeam(3)=2 : pTeam(4)=2
  guy1=1 : guy2=3 : guysleft1=2 : guysleft2=2
  For cyc=1 To no_plays
   pControl(cyc)=0
  Next
  pControl(1)=3
 EndIf
 ;34. off the record
 If stage(playslot)=34
  promo=31 : destiny=0 : optDifficulty=2
  If route(playslot)=1 Then champInter=5 : champWorld=player(playslot) : champTag1=29 : champTag2=30
  ;match
  no_wrestlers=2 : no_refs=1 : matchtype=1 : rules=1 : teams=0
  pins=1 : subs=1 : kos=0 : injs=0 : bleeds=0
  optCage=0 : blasttim=0 : gastim=0 : optChamps=1 : timelim=0
  ;arena
  optBG=1 : optGround=1 : optRing=0 : optApron=1
  optEntrances=1 : optRailings=0 : optCrowd=0 : optSigns=0 : optVideo=0
  no_items=0 : optItems=no_itemOpts : no_weaps=0 : optWeaps=no_weapOpts : optItemLoc=1
  ;cast
  no_plays=no_wrestlers+no_refs
  pChar(1)=player(playslot) : pChar(2)=1
  pChar(3)=Rnd(31,36)
  For cyc=1 To no_plays
   pControl(cyc)=0
  Next
  pControl(1)=3
 EndIf
 ;35. Lethal Draw
 If stage(playslot)=35
  promo=32 : destiny=1 : optDifficulty=3
  If route(playslot)=1 Then champInter=5 : champWorld=player(playslot) : champTag1=29 : champTag2=30
  ;match
  no_wrestlers=4 : no_refs=1 : matchtype=0 : rules=0 : teams=1
  pins=0 : subs=0 : kos=0 : injs=0 : bleeds=0
  optCage=0 : blasttim=0 : gastim=0 : optChamps=1 : timelim=1
  ;arena
  optBG=1 : optGround=1 : optRing=3 : optApron=12
  optEntrances=1 : optRailings=1 : optCrowd=3 : optSigns=1 : optVideo=0
  no_items=2 : optItems=no_itemOpts : no_weaps=2 : optWeaps=no_weapOpts : optItemLoc=1
  ;cast
  no_plays=no_wrestlers+no_refs
  pChar(1)=player(playslot) : pChar(2)=31 : pChar(3)=3 : pChar(4)=20
  pChar(5)=Rnd(31,36)
  pTeam(1)=1 : pTeam(2)=1 : pTeam(3)=2 : pTeam(4)=2
  guy1=1 : guy2=3 : guysleft1=2 : guysleft2=2
  For cyc=1 To no_plays
   pControl(cyc)=0
  Next
  pControl(1)=3
 EndIf
 ;36. Lethal Lottery
 If stage(playslot)=36
  promo=33 : destiny=0 : optDifficulty=3
  If route(playslot)=1 Then champInter=5 : champWorld=player(playslot) : champTag1=29 : champTag2=30
  ;match
  no_wrestlers=4 : no_refs=1 : matchtype=1 : rules=1 : teams=2
  pins=1 : subs=1 : kos=0 : injs=0 : bleeds=0
  optCage=0 : blasttim=0 : gastim=0 : optChamps=1 : timelim=20
  ;arena
  optBG=4 : optGround=3 : optRing=5 : optApron=13
  optEntrances=1 : optRailings=1 : optCrowd=4 : optSigns=1 : optVideo=2
  no_items=3 : optItems=0 : no_weaps=3 : optWeaps=0 : optItemLoc=1
  ;cast
  no_plays=no_wrestlers+no_refs
  pChar(1)=player(playslot) : pChar(2)=31 : pChar(3)=3 : pChar(4)=20
  pChar(5)=Rnd(31,36)
  pTeam(1)=1 : pTeam(2)=1 : pTeam(3)=2 : pTeam(4)=2
  guy1=1 : guy2=3 : guysleft1=2 : guysleft2=2
  For cyc=1 To no_plays
   pControl(cyc)=0
  Next
  pControl(1)=3
 EndIf
 ;------------------------------ OCTOBER ---------------------------------
 ;37. don't underestimate me!
 If stage(playslot)=37
  promo=34 : destiny=0 : optDifficulty=2
  If route(playslot)=1 Then champInter=5 : champWorld=player(playslot) : champTag1=29 : champTag2=30
  ;match
  no_wrestlers=2 : no_refs=1 : matchtype=1 : rules=1 : teams=0
  pins=1 : subs=1 : kos=0 : injs=0 : bleeds=0
  optCage=0 : blasttim=0 : gastim=0 : optChamps=1 : timelim=15
  ;arena
  optBG=1 : optGround=1 : optRing=1 : optApron=2
  optEntrances=1 : optRailings=1 : optCrowd=2 : optSigns=1 : optVideo=0
  no_items=2 : optItems=no_itemOpts : no_weaps=2 : optWeaps=no_weapOpts : optItemLoc=1
  ;cast
  no_plays=no_wrestlers+no_refs
  pChar(1)=player(playslot) : pChar(2)=3
  pChar(3)=Rnd(31,36)
  For cyc=1 To no_plays
   pControl(cyc)=0
  Next
  pControl(1)=3
 EndIf
 ;38. we must remove you!
 If stage(playslot)=38
  promo=35 : destiny=1 : optDifficulty=3
  If route(playslot)=1 Then champInter=5 : champWorld=player(playslot) : champTag1=29 : champTag2=30
  ;match
  no_wrestlers=4 : no_refs=1 : matchtype=0 : rules=0 : teams=1
  pins=0 : subs=0 : kos=0 : injs=0 : bleeds=0
  optCage=0 : blasttim=0 : gastim=0 : optChamps=1 : timelim=2
  ;arena
  optBG=1 : optGround=1 : optRing=2 : optApron=12
  optEntrances=1 : optRailings=1 : optCrowd=2 : optSigns=1 : optVideo=0
  no_items=3 : optItems=0 : no_weaps=3 : optWeaps=0 : optItemLoc=1
  ;cast
  no_plays=no_wrestlers+no_refs
  pChar(1)=player(playslot) : pChar(2)=19 : pChar(3)=22 : pChar(4)=11
  pChar(5)=Rnd(31,36)
  pTeam(1)=1 : pTeam(2)=2 : pTeam(3)=2 : pTeam(4)=2
  guy1=1 : guy2=3 : guysleft1=1 : guysleft2=3
  For cyc=1 To no_plays
   pControl(cyc)=0
  Next
  pControl(1)=3
 EndIf
 ;39. he is not to blame!
 If stage(playslot)=39
  promo=36 : destiny=0 : optDifficulty=2
  If route(playslot)=1 Then champInter=5 : champWorld=player(playslot) : champTag1=29 : champTag2=30
  ;match
  no_wrestlers=4 : no_refs=1 : matchtype=1 : rules=1 : teams=2
  pins=1 : subs=1 : kos=0 : injs=0 : bleeds=0
  optCage=0 : blasttim=0 : gastim=0 : optChamps=1 : timelim=20
  ;arena
  optBG=1 : optGround=1 : optRing=1 : optApron=2
  optEntrances=1 : optRailings=1 : optCrowd=1 : optSigns=1 : optVideo=1
  no_items=2 : optItems=no_itemOpts : no_weaps=2 : optWeaps=no_weapOpts : optItemLoc=1
  ;cast
  no_plays=no_wrestlers+no_refs
  pChar(1)=player(playslot) : pChar(2)=17 : pChar(3)=22 : pChar(4)=11
  pChar(5)=Rnd(31,36)
  pTeam(1)=1 : pTeam(2)=1 : pTeam(3)=2 : pTeam(4)=2
  guy1=2 : guy2=3 : guysleft1=2 : guysleft2=2
  For cyc=1 To no_plays
   pControl(cyc)=0
  Next
  pControl(1)=3
 EndIf
 ;40. THRILLER!
 If stage(playslot)=40
  promo=37 : destiny=0 : optDifficulty=3
  If route(playslot)=1 Then champInter=5 : champWorld=player(playslot) : champTag1=29 : champTag2=30
  ;match
  no_wrestlers=2 : no_refs=1 : matchtype=1 : rules=1 : teams=0
  pins=1 : subs=1 : kos=0 : injs=0 : bleeds=0
  optCage=1 : blasttim=0 : gastim=1 : optChamps=1 : timelim=0
  ;arena
  optBG=3 : optGround=4 : optRing=5 : optApron=6
  optEntrances=1 : optRailings=0 : optCrowd=4 : optSigns=1 : optVideo=2
  no_items=0 : optItems=0 : no_weaps=0 : optWeaps=0 : optItemLoc=1
  ;cast
  no_plays=no_wrestlers+no_refs
  pChar(1)=player(playslot) : pChar(2)=17
  pChar(3)=Rnd(31,36)
  For cyc=1 To no_plays
   pControl(cyc)=0
  Next
  pControl(1)=3
 EndIf
 ;----------------------------- NOVEMBER ------------------------------------
 ;41. TV crew are coming
 If stage(playslot)=41
  promo=38 : destiny=0 : optDifficulty=2
  If route(playslot)=1 Then champInter=5 : champWorld=player(playslot) : champTag1=29 : champTag2=30
  ;match
  no_wrestlers=2 : no_refs=1 : matchtype=1 : rules=1 : teams=0
  pins=1 : subs=1 : kos=0 : injs=0 : bleeds=0
  optCage=0 : blasttim=0 : gastim=0 : optChamps=1 : timelim=15
  ;arena
  optBG=1 : optGround=1 : optRing=1 : optApron=2
  optEntrances=1 : optRailings=1 : optCrowd=2 : optSigns=1 : optVideo=0
  no_items=2 : optItems=no_itemOpts : no_weaps=2 : optWeaps=no_weapOpts : optItemLoc=1
  ;cast
  no_plays=no_wrestlers+no_refs
  pChar(1)=player(playslot) : pChar(2)=2
  pChar(3)=Rnd(31,36)
  For cyc=1 To no_plays
   pControl(cyc)=0
  Next
  pControl(1)=3
 EndIf
 ;42. the interview
 If stage(playslot)=42
  promo=39 : destiny=1 : optDifficulty=1
  If route(playslot)=1 Then champInter=5 : champWorld=player(playslot) : champTag1=29 : champTag2=30
  ;match
  no_wrestlers=2 : no_refs=1 : matchtype=0 : rules=0 : teams=0
  pins=0 : subs=0 : kos=0 : injs=0 : bleeds=0
  optCage=0 : blasttim=0 : gastim=0 : optChamps=1 : timelim=1
  ;arena
  optBG=1 : optGround=1 : optRing=4 : optApron=12
  optEntrances=1 : optRailings=1 : optCrowd=4 : optSigns=1 : optVideo=2
  no_items=3 : optItems=no_itemOpts : no_weaps=3 : optWeaps=no_weapOpts : optItemLoc=1
  ;cast
  no_plays=no_wrestlers+no_refs
  pChar(1)=player(playslot) : pChar(2)=33
  pChar(3)=Rnd(31,36)
  For cyc=1 To no_plays
   pControl(cyc)=0
  Next
  pControl(1)=3
 EndIf
 ;43. The skeptic showdown
 If stage(playslot)=43
  promo=40 : destiny=1 : optDifficulty=0
  If route(playslot)=1 Then champInter=5 : champWorld=player(playslot) : champTag1=29 : champTag2=30
  ;match
  no_wrestlers=3 : no_refs=1 : matchtype=4 : rules=0 : teams=1
  pins=0 : subs=0 : kos=1 : injs=1 : bleeds=0
  optCage=0 : blasttim=0 : gastim=0 : optChamps=1 : timelim=0
  ;arena
  optBG=1 : optGround=1 : optRing=1 : optApron=2
  optEntrances=1 : optRailings=1 : optCrowd=3 : optSigns=1 : optVideo=0
  no_items=5 : optItems=0 : no_weaps=5 : optWeaps=0 : optItemLoc=0
  ;cast
  no_plays=no_wrestlers+no_refs
  pChar(1)=player(playslot) : pChar(2)=33 : pChar(3)=34
  pChar(4)=20
  pTeam(1)=1 : pTeam(2)=2 : pTeam(3)=2
  guy1=1 : guy2=3 : guysleft1=1 : guysleft2=2
  For cyc=1 To no_plays
   pControl(cyc)=0
  Next
  pControl(1)=3
 EndIf
 ;44. Xplosive
 If stage(playslot)=44
  promo=41 : destiny=0 : optDifficulty=3
  If route(playslot)=1 Then champInter=5 : champWorld=player(playslot) : champTag1=29 : champTag2=30
  ;match
  no_wrestlers=2 : no_refs=1 : matchtype=1 : rules=1 : teams=0
  pins=1 : subs=1 : kos=0 : injs=0 : bleeds=0
  optCage=0 : blasttim=5 : gastim=0 : optChamps=1 : timelim=15
  ;arena
  optBG=4 : optGround=2 : optRing=4 : optApron=14
  optEntrances=1 : optRailings=1 : optCrowd=4 : optSigns=1 : optVideo=2
  no_items=3 : optItems=0 : no_weaps=3 : optWeaps=0 : optItemLoc=1
  ;cast
  no_plays=no_wrestlers+no_refs
  pChar(1)=player(playslot) : pChar(2)=7
  pChar(3)=Rnd(31,36)
  For cyc=1 To no_plays
   pControl(cyc)=0
  Next
  pControl(1)=3
 EndIf
 ;--------------------- DECEMBER ----------------------------------------
 ;45. You're a ref!
 If stage(playslot)=45
  promo=42 : destiny=1 : optDifficulty=4
  If route(playslot)=1 Then champInter=5 : champWorld=player(playslot) : champTag1=29 : champTag2=30
  ;match
  no_wrestlers=2 : no_refs=1 : matchtype=1 : rules=1 : teams=0
  pins=1 : subs=1 : kos=0 : injs=0 : bleeds=0
  optCage=0 : blasttim=0 : gastim=0 : optChamps=1 : timelim=15
  ;arena
  optBG=1 : optGround=1 : optRing=1 : optApron=2
  optEntrances=1 : optRailings=1 : optCrowd=2 : optSigns=1 : optVideo=0
  no_items=2 : optItems=no_itemOpts : no_weaps=2 : optWeaps=no_weapOpts : optItemLoc=1
  ;cast
  no_plays=no_wrestlers+no_refs
  pChar(1)=26 : pChar(2)=5
  pChar(3)=player(playslot)
  For cyc=1 To no_plays
   pControl(cyc)=0
  Next
  pControl(3)=3
 EndIf
 ;46. i'll put it all on the line!
 If stage(playslot)=46
  promo=43 : destiny=1 : optDifficulty=3
  If route(playslot)=1 Then champInter=5 : champWorld=player(playslot) : champTag1=29 : champTag2=30
  ;match
  no_wrestlers=2 : no_refs=1 : matchtype=0 : rules=0 : teams=0
  pins=0 : subs=0 : kos=0 : injs=0 : bleeds=0
  optCage=0 : blasttim=0 : gastim=0 : optChamps=1 : timelim=1
  ;arena
  optBG=1 : optGround=1 : optRing=1 : optApron=12
  optEntrances=1 : optRailings=1 : optCrowd=3 : optSigns=1 : optVideo=0
  no_items=2 : optItems=no_itemOpts : no_weaps=2 : optWeaps=no_weapOpts : optItemLoc=1
  ;cast
  no_plays=no_wrestlers+no_refs
  pChar(1)=player(playslot) : pChar(2)=20
  pChar(3)=Rnd(31,36)
  For cyc=1 To no_plays
   pControl(cyc)=0
  Next
  pControl(1)=3
 EndIf
 ;47. last request
 If stage(playslot)=47
  promo=44 : destiny=0 : optDifficulty=2
  If route(playslot)=1 Then champInter=5 : champWorld=player(playslot) : champTag1=29 : champTag2=30
  ;match
  no_wrestlers=3 : no_refs=1 : matchtype=1 : rules=1 : teams=0
  pins=1 : subs=1 : kos=0 : injs=0 : bleeds=0
  optCage=0 : blasttim=0 : gastim=0 : optChamps=1 : timelim=0
  ;arena
  optBG=1 : optGround=4 : optRing=1 : optApron=2
  optEntrances=1 : optRailings=1 : optCrowd=2 : optSigns=1 : optVideo=0
  no_items=3 : optItems=no_itemOpts : no_weaps=3 : optWeaps=no_weapOpts : optItemLoc=1
  ;cast
  no_plays=no_wrestlers+no_refs
  pChar(1)=player(playslot) : pChar(2)=1 : pChar(3)=3
  pChar(4)=Rnd(31,36)
  For cyc=1 To no_plays
   pControl(cyc)=0
  Next
  pControl(1)=3
 EndIf
 ;48. AULD SLAM SYNE!!!!
 If stage(playslot)=48
  promo=45 : destiny=0 : optDifficulty=3
  If route(playslot)=1 Then champInter=5 : champWorld=player(playslot) : champTag1=29 : champTag2=30
  ;match
  no_wrestlers=2 : no_refs=2 : matchtype=3 : rules=0 : teams=0
  pins=1 : subs=1 : kos=0 : injs=0 : bleeds=0
  optCage=0 : blasttim=0 : gastim=0 : optChamps=1 : timelim=15
  ;arena
  optBG=6 : optGround=2 : optRing=4 : optApron=15
  optEntrances=1 : optRailings=1 : optCrowd=4 : optSigns=1 : optVideo=2
  no_items=5 : optItems=0 : no_weaps=5 : optWeaps=0 : optItemLoc=1
  ;cast
  no_plays=no_wrestlers+no_refs
  pChar(1)=player(playslot) : pChar(2)=20
  pChar(3)=1 : pChar(4)=3
  For cyc=1 To no_plays
   pControl(cyc)=0
  Next
  pControl(1)=3
 EndIf
 ;---------------------------- GENERIC ------------------------------------
 ;DULL LIFE
 If route(playslot)=0 And stage(playslot)<48
  promo=0 : destiny=0 : optDifficulty=0
  If stage(playslot)>10 Then optDifficulty=1
  If stage(playslot)>30 Then optDifficulty=2
  ;match
  no_wrestlers=2 : no_refs=1 : matchtype=1 : rules=1 : teams=0
  pins=1 : subs=1 : kos=0 : injs=0 : bleeds=0
  optCage=0 : blasttim=0 : gastim=0 : optChamps=0 : timelim=15
  ;arena
  optBG=1 : optGround=1 : optRing=2 : optApron=2
  optEntrances=1 : optRailings=1 : optCrowd=2 : optSigns=1 : optVideo=0
  no_items=2 : optItems=no_itemOpts : no_weaps=2 : optWeaps=no_weapOpts : optItemLoc=1
  ;cast
  no_plays=no_wrestlers+no_refs
  pChar(1)=player(playslot) : pChar(2)=Rnd(1,30)
  pChar(3)=Rnd(31,36)
  For cyc=1 To no_plays
   pControl(cyc)=0
  Next
  pControl(1)=3
  ;destinies
  If stage(playslot)=5 Then destiny=-1
  If stage(playslot)=6 Then destiny=-1
  If stage(playslot)=7 Then destiny=-1
  If stage(playslot)=8 Then destiny=-1
  ;champ logic
  If stage(playslot)=>9 And stage(playslot)=<18 Then pChar(2)=champInter : optChamps=1
  If stage(playslot)=>29 And stage(playslot)=<48 Then pChar(2)=champWorld : optChamps=1
  ;tag champing
  If stage(playslot)=>16 And stage(playslot)=<21
   no_wrestlers=4 : no_refs=1 : matchtype=1 : rules=1 : teams=2
   pins=1 : subs=1 : kos=0 : injs=0 : bleeds=0
   optCage=0 : blasttim=0 : gastim=0 : optChamps=1 : timelim=15
   no_plays=no_wrestlers+no_refs
   pChar(1)=player(playslot) : pChar(2)=12 : pChar(3)=champTag1 : pChar(4)=champTag2
   pChar(5)=Rnd(31,36)
   For cyc=1 To no_plays
    pControl(cyc)=0
   Next
   pControl(1)=3
  EndIf
 EndIf
 ;EXPERT MODE!
 If expert=1 Then optDifficulty=4
End Function