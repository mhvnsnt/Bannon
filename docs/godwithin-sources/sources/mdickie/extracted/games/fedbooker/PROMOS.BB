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
;------------ Promo 1 (Turn on fans) -------------
If script=1
 If actor=actor1 And promotim>2000 And promotim<2300
  If promotim<2200 And play1=0
   Pop(0,5,Float(charCharm(pChar(actor)))/70) : play1=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"I'm out here tonight to make one",1,1
  Text pX#(actor),pZ(actor)-115,"thing clear. I've pandered to",1,1
  Text pX#(actor),pZ(actor)-100,"you people for way too long...",1,1
 EndIf
 If actor=actor1 And promotim>1450 And promotim<1950
  If promotim<1650 And play2=0
   Pop(0,9,Float(charCharm(pChar(actor)))/70) : play2=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=4
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"I come into this ring EVERY",1,1
  Text pX#(actor),pZ(actor)-130,"week and bust my ass trying",1,1
  Text pX#(actor),pZ(actor)-115,"to entertain you - but where",1,1
  Text pX#(actor),pZ(actor)-100,"has that gotten me???",1,1
  Text pX#(actor),pZ(actor)-85, "It's time for a change...",1,1
 EndIf
 If actor=actor1 And promotim>900 And promotim<1400
  If promotim<1350 And play3=0
   Pop(0,3,Float(charCharm(pChar(actor)))/70) : play3=1
   entScore=entScore+(charCharm(pChar(actor))/2) : pHeel(actor)=1
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=5
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"SCREW ALL OF YOU!!!",1,1
  Text pX#(actor),pZ(actor)-130,"Now i fight for me and me",1,1
  Text pX#(actor),pZ(actor)-115,"alone! No more Mr Nice Guy.",1,1
  Text pX#(actor),pZ(actor)-100,"I'm gonna do what i want,",1,1
  Text pX#(actor),pZ(actor)-85, "and to hell with you losers!",1,1
 EndIf
 If actor=actor1 And promotim>350 And promotim<850
  If promotim<650 And play4=0
   Pop(0,3,Float(charCharm(pChar(actor)))/70) : play4=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=4
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Actually, this is nothing",1,1
  Text pX#(actor),pZ(actor)-130,"new. I never really cared",1,1
  Text pX#(actor),pZ(actor)-115,"about the fans anyway. I",1,1
  Text pX#(actor),pZ(actor)-100,"just suckered you in to",1,1
  Text pX#(actor),pZ(actor)-85, "sell my merchandise...",1,1
 EndIf
 If actor=actor1 And promotim>0 And promotim<300
  If promotim<200 And play5=0
   Pop(0,9,Float(charCharm(pChar(actor)))/70) : play5=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Now i hate you all so much that",1,1
  Text pX#(actor),pZ(actor)-115,"i can't even stand your money!",1,1
  Text pX#(actor),pZ(actor)-100,"It's time to look after #1...",1,1
 EndIf
EndIf
;------------ Promo 2 (Return to fans) -------------
If script=2
 If actor=actor1 And promotim>1550 And promotim<1850
  If promotim<1700 And play1=0
   Pop(0,3,Float(charCharm(pChar(actor)))/70) : play1=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"I know there's a lot of people",1,1
  Text pX#(actor),pZ(actor)-115,"in this arena that hate me,",1,1
  Text pX#(actor),pZ(actor)-100,"but please hear me out...",1,1
 EndIf
 If actor=actor1 And promotim>1000 And promotim<1500
  If promotim<1300 And play2=0
   Pop(0,5,Float(charCharm(pChar(actor)))/70) : play2=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"I've come to realise that my",1,1
  Text pX#(actor),pZ(actor)-130,"behaviour in recent times has",1,1
  Text pX#(actor),pZ(actor)-115,"let a lot of people down - not",1,1
  Text pX#(actor),pZ(actor)-100,"least myself. I've said and",1,1
  Text pX#(actor),pZ(actor)-85, "done a lot of bad things...",1,1
 EndIf
 If actor=actor1 And promotim>350 And promotim<950
  If promotim<800 And play3=0
   Pop(0,10,Float(charCharm(pChar(actor)))/70) : play3=1
   entScore=entScore+(charCharm(pChar(actor))/2) : pHeel(actor)=0
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=5
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"But you know, i AM sorry!",1,1
  Text pX#(actor),pZ(actor)-130,"I want all of you great fans",1,1
  Text pX#(actor),pZ(actor)-115,"to get behind me, and help",1,1
  Text pX#(actor),pZ(actor)-100,"me turn over a new leaf!",1,1
  Text pX#(actor),pZ(actor)-85, "You won't regret it...",1,1
 EndIf
 If actor=actor1 And promotim>0 And promotim<300
  If promotim<200 And play5=0
   Pop(0,2,Float(charCharm(pChar(actor)))/70) : play5=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"I know it's a lot to ask, but",1,1
  Text pX#(actor),pZ(actor)-115,"have faith in me and i'll do",1,1
  Text pX#(actor),pZ(actor)-100,"you and this company proud!",1,1
 EndIf
EndIf
;------------ Promo 3 (Turn on partner) -------------
If script=3
 If actor=actor1 And promotim>2150 And promotim<2450
  If promotim<2250 And play1=0
   Pop(0,5,Float(charCharm(pChar(actor)))/70) : play1=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,pName$(actor2)+", you're",1,1
  Text pX#(actor),pZ(actor)-115,"probably wondering why i",1,1
  Text pX#(actor),pZ(actor)-100,"got you out here tonight...",1,1
 EndIf
 If actor=actor1 And promotim>1800 And promotim<2100
  If promotim<1950 And play2=0
   Pop(0,3,Float(charCharm(pChar(actor)))/70) : play2=1
   entScore=entScore+(charCharm(pChar(actor))/2)
   pHeel(actor1)=1 : pHeel(actor2)=0 : BecomeEnemies()
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Well, let me get right to",1,1
  Text pX#(actor),pZ(actor)-115,"the point: I DON'T NEED",1,1
  Text pX#(actor),pZ(actor)-100,"YOUR SORRY ASS ANYMORE!!!",1,1
 EndIf
 If actor=actor2 And promotim>1450 And promotim<1750
  If promotim<1600 And play3=0
   Pop(0,6,Float(charCharm(pChar(actor)))/70) : play3=1
   entScore=entScore+(charCharm(pChar(actor))/2)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"What are you talking about?!",1,1
  Text pX#(actor),pZ(actor)-115,"We're a team, we're buddies!",1,1
  Text pX#(actor),pZ(actor)-100,"You're walking out on me?!",1,1
 EndIf
 If actor=actor1 And promotim>900 And promotim<1400
  If promotim<1250 And play4=0
   Pop(0,3,Float(charCharm(pChar(actor)))/70) : play4=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"You're surprised?! A big star",1,1
  Text pX#(actor),pZ(actor)-130,"like me hooked up with a loser",1,1
  Text pX#(actor),pZ(actor)-115,"like you - and you're surprised",1,1
  Text pX#(actor),pZ(actor)-100,"i want out?! Damn, you're even",1,1
  Text pX#(actor),pZ(actor)-85, "stupider than i thought...",1,1
 EndIf
 If actor=actor1 And promotim>350 And promotim<850
  If promotim<600 And play5=0
   Pop(0,9,Float(charCharm(pChar(actor)))/70) : play5=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Let me make it crystal clear:",1,1
  Text pX#(actor),pZ(actor)-130,"i've been carrying your dead",1,1
  Text pX#(actor),pZ(actor)-115,"ass around for too long now!",1,1
  Text pX#(actor),pZ(actor)-100,"You've been holding me down,",1,1
  Text pX#(actor),pZ(actor)-85, "so now i'm going it alone...",1,1
 EndIf
 If actor=actor1 And promotim>0 And promotim<300
  If promotim<150 And play6=0
   Pop(0,3,Float(charCharm(pChar(actor)))/70) : play6=1
   entScore=entScore+(charCharm(pChar(actor))/2)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=5
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"If you've got a problem with",1,1
  Text pX#(actor),pZ(actor)-115,"that then you can step up and",1,1
  Text pX#(actor),pZ(actor)-100,"be my first victim!!!",1,1
 EndIf
EndIf
;------------ Promo 4 (Team break up on good terms) -------------
If script=4
 If actor=actor1 And promotim>1800 And promotim<2100
  If promotim<1950 And play1=0
   Pop(0,3,Float(charCharm(pChar(actor)))/70) : play1=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,pName$(actor2)+", i've gotta",1,1
  Text pX#(actor),pZ(actor)-115,"tell you something. I want out",1,1
  Text pX#(actor),pZ(actor)-100,"of this team we've got going...",1,1
 EndIf
 If actor=actor1 And promotim>1250 And promotim<1750
  If promotim<1600 And play2=0
   Pop(0,10,Float(charCharm(pChar(actor)))/70) : play2=1
   entScore=entScore+(charCharm(pChar(actor))/3)
   charManager(pChar(actor1))=0 : charManager(pChar(actor2))=0
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"DON'T WORRY! I'm not turning on",1,1
  Text pX#(actor),pZ(actor)-130,"you or anything. I've enjoyed our",1,1
  Text pX#(actor),pZ(actor)-115,"matches and i think your a great",1,1
  Text pX#(actor),pZ(actor)-100,"wrestler. It's just that it's",1,1
  Text pX#(actor),pZ(actor)-85, "time for me to move on...",1,1
 EndIf
 If actor=actor2 And promotim>900 And promotim<1200
  If promotim<1070 And play3=0
   Pop(0,6,Float(charCharm(pChar(actor)))/70) : play3=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"You wanna be a singles wrestler?",1,1
  Text pX#(actor),pZ(actor)-115,"Damn, that's too bad. I thought",1,1
  Text pX#(actor),pZ(actor)-100,"that we made a great team...",1,1
 EndIf
 If actor=actor2 And promotim>350 And promotim<850
  If promotim<650 And play4=0
   Pop(0,10,Float(charCharm(pChar(actor)))/70) : play4=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"I suppose i've just gotta be",1,1
  Text pX#(actor),pZ(actor)-130,"happy for you though. Maybe",1,1
  Text pX#(actor),pZ(actor)-115,"i'll work the singles scene",1,1
  Text pX#(actor),pZ(actor)-100,"too! And hey, i'll always",1,1
  Text pX#(actor),pZ(actor)-85, "have your back, man...",1,1
 EndIf
 If actor=actor1 And promotim>0 And promotim<300
  If promotim<150 And play5=0
   Pop(0,2,Float(charCharm(pChar(actor)))/70) : play5=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Great! I guess this is our last",1,1
  Text pX#(actor),pZ(actor)-115,"match together then... let's",1,1
  Text pX#(actor),pZ(actor)-100,"make it a good one!",1,1
 EndIf
EndIf
;------------ Promo 5 (Team form) -------------
If script=5
 If actor=actor1 And promotim>1400 And promotim<1700
  If promotim<1500 And play1=0
   Pop(0,6,Float(charCharm(pChar(actor)))/70) : play1=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"You people have the honour of",1,1
  Text pX#(actor),pZ(actor)-115,"witnessing the birth of a new",1,1
  Text pX#(actor),pZ(actor)-100,"team, right here tonight!",1,1
 EndIf
 If actor=actor1 And promotim>1050 And promotim<1350
  If promotim<1220 And play2=0
   Pop(actor,2,Float(charCharm(pChar(actor)))/70) : play2=1
   entScore=entScore+(charCharm(pChar(actor))/3) : BecomeFriends()
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,pName$(actor2)+" and i",1,1
  Text pX#(actor),pZ(actor)-115,"have come together to form the",1,1
  Text pX#(actor),pZ(actor)-100,"hottest tandem in wrestling!",1,1
 EndIf
 If actor=actor2 And promotim>700 And promotim<1000
  If promotim<900 And play3=0
   Pop(0,11,Float(charCharm(pChar(actor)))/70) : play3=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"That's right. "+pName$(actor1),1,1
  Text pX#(actor),pZ(actor)-115,"and i are gonna tear through",1,1
  Text pX#(actor),pZ(actor)-100,"all those other teams!",1,1
 EndIf
 If actor=actor2 And promotim>350 And promotim<650
  If promotim<500 And play4=0
   Pop(0,8,Float(charCharm(pChar(actor)))/70) : play4=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"We were good enough on our",1,1
  Text pX#(actor),pZ(actor)-115,"own - but as team?! Damn,",1,1
  Text pX#(actor),pZ(actor)-100,"you better stand back!",1,1
 EndIf
 If actor=actor1 And promotim>0 And promotim<300
  If promotim<170 And play5=0
   Pop(0,7,Float(charCharm(pChar(actor)))/70) : play5=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Can't nobody hold us down!",1,1
  Text pX#(actor),pZ(actor)-115,"Let's show the world what",1,1
  Text pX#(actor),pZ(actor)-100,"we're talking about, man.",1,1
 EndIf
EndIf
;------------ Promo 6 (Team boast) -------------
If script=6
 If actor=actor1 And promotim>800 And promotim<1150
  If promotim<1000 And play1=0
   Pop(actor,2,Float(charCharm(pChar(actor)))/70) : play1=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"The most formidable team in",1,1
  Text pX#(actor),pZ(actor)-115,fedName$(fed),1,1
  Text pX#(actor),pZ(actor)-100,"are here to kick some ass!",1,1
 EndIf
 If actor=actor1 And promotim>400 And promotim<750
  If promotim<550 And play2=0
   Pop(actor,2,Float(charCharm(pChar(actor)))/70) : play2=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Whenever "+pName$(actor),1,1
  Text pX#(actor),pZ(actor)-115,"leads a team into battle,",1,1
  Text pX#(actor),pZ(actor)-100,"victory is guaranteed!",1,1
 EndIf
 If actor=actor2 And promotim>0 And promotim<350
  If promotim<150 And play3=0
   Pop(0,11,Float(charCharm(pChar(actor)))/70) : play3=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"So you poor suckers better",1,1
  Text pX#(actor),pZ(actor)-115,"get in line and decide",1,1
  Text pX#(actor),pZ(actor)-100,"who's going down first!",1,1
 EndIf
EndIf
;------------ Promo 7 (return to action) -------------
If script=7
 If actor=actor1 And promotim>1350 And promotim<1700
  If promotim<1550 And play1=0
   Pop(actor,2,Float(charPop(pChar(actor)))/70) : play1=1
   entScore=entScore+(charPop(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Finally, "+pName$(actor),1,1
  Text pX#(actor),pZ(actor)-115,"has returned to the ring!",1,1
  Text pX#(actor),pZ(actor)-100,"Now listen to me...",1,1
 EndIf
 If actor=actor1 And promotim>800 And promotim<1300
  If promotim<1050 And play2=0
   Pop(0,11,Float(charCharm(pChar(actor)))/70) : play2=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"While i've been away, a lot",1,1
  Text pX#(actor),pZ(actor)-130,"of guys have been strutting",1,1
  Text pX#(actor),pZ(actor)-115,"round like they own the place.",1,1
  Text pX#(actor),pZ(actor)-100,"But their time's up now cos",1,1
  Text pX#(actor),pZ(actor)-85, "i'm back and better than ever!",1,1
 EndIf
 If actor=actor1 And promotim>400 And promotim<750
  If promotim<580 And play3=0
   Pop(actor,2,Float(charCharm(pChar(actor)))/70) : play3=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"And i'm not going anywhere",1,1
  Text pX#(actor),pZ(actor)-115,"soon, so all you guys in the",1,1
  Text pX#(actor),pZ(actor)-100,"back better get used to it!",1,1
 EndIf
 If actor=actor1 And promotim>0 And promotim<350
  If promotim<200 And play5=0
   Pop(0,7,Float(charCharm(pChar(actor)))/70) : play5=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Ring the bell! It's time",1,1
  Text pX#(actor),pZ(actor)-115,"to remind the whole world",1,1
  Text pX#(actor),pZ(actor)-100,"what they've been missing...",1,1
 EndIf
EndIf
;------------ Promo 8 (Farewell speech) -------------
If script=8
 If actor=actor1 And promotim>1750 And promotim<2100
  If promotim<1960 And play1=0
   Pop(0,5,Float(charPop(pChar(actor)))/70) : play1=1
   entScore=entScore+(charPop(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"I've had a good run with",1,1
  Text pX#(actor),pZ(actor)-115,fedName$(fed),1,1
  Text pX#(actor),pZ(actor)-100,"but it's time to say goodbye...",1,1
 EndIf
 If actor=actor1 And promotim>1200 And promotim<1700
  If promotim<1400 And play2=0
   Pop(0,9,Float(charCharm(pChar(actor)))/70) : play2=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"My contract's up and i've",1,1
  Text pX#(actor),pZ(actor)-130,"got plans to move on to",1,1
  Text pX#(actor),pZ(actor)-115,"even bigger and better",1,1
  Text pX#(actor),pZ(actor)-100,"things. I'm afraid this",1,1
  Text pX#(actor),pZ(actor)-85, "might be my last match...",1,1
 EndIf
 If actor=actor1 And promotim>800 And promotim<1150
  If promotim<1000 And play3=0
   Pop(0,10,Float(charCharm(pChar(actor)))/70) : play3=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"I want you fans to know that",1,1
  Text pX#(actor),pZ(actor)-115,"i've enjoyed wrestling for",1,1
  Text pX#(actor),pZ(actor)-100,"you and i'll miss you all...",1,1
 EndIf
 If actor=actor1 And promotim>400 And promotim<750
  If promotim<550 And play4=0
   Pop(0,7,Float(charCharm(pChar(actor)))/70) : play4=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=4
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"But there's only one way a",1,1
  Text pX#(actor),pZ(actor)-115,"wrestler can truly say goodbye:",1,1
  Text pX#(actor),pZ(actor)-100,"with one hell of a match!!!",1,1
 EndIf
 If actor=actor1 And promotim>0 And promotim<350
  If promotim<200 And play5=0
   Pop(0,11,Float(charCharm(pChar(actor)))/70) : play5=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=5
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"So ring the damn bell and",1,1
  Text pX#(actor),pZ(actor)-115,"let me give these fans a",1,1
  Text pX#(actor),pZ(actor)-100,"match they'll never forget...",1,1
 EndIf
EndIf
;------------ Promo 9 (Good riddence!) -------------
If script=9
 If actor=actor1 And promotim>1900 And promotim<2200
  If promotim<2050 And play1=0
   Pop(0,5,Float(charPop(pChar(actor)))/70) : play1=1
   entScore=entScore+(charPop(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"You have no idea how pleased i",1,1
  Text pX#(actor),pZ(actor)-115,"am to say i'm finally leaving",1,1
  Text pX#(actor),pZ(actor)-100,fedName$(fed)+"!!!",1,1
 EndIf
 If actor=actor1 And promotim>1350 And promotim<1850
  If promotim<1550 And play2=0
   Pop(0,9,Float(charCharm(pChar(actor)))/70) : play2=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"I bet all you morons were",1,1
  Text pX#(actor),pZ(actor)-130,"expecting me to 'thank' you",1,1
  Text pX#(actor),pZ(actor)-115,"for the good times - but",1,1
  Text pX#(actor),pZ(actor)-100,"all i'm 'thanking' is God",1,1
  Text pX#(actor),pZ(actor)-85, "that my time here is up!",1,1
 EndIf
 If actor=actor1 And promotim>800 And promotim<1300
  If promotim<1100 And play3=0
   Pop(0,3,Float(charCharm(pChar(actor)))/70) : play3=1
   entScore=entScore+(charCharm(pChar(actor))/3) : pHeel(actor)=1
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,fedShort$(fed)+" fans are without doubt",1,1
  Text pX#(actor),pZ(actor)-130,"the WORST i've ever had to",1,1
  Text pX#(actor),pZ(actor)-115,"wrestle in front of! Damn,",1,1
  Text pX#(actor),pZ(actor)-100,"i can't wait to move on to",1,1
  Text pX#(actor),pZ(actor)-85, "bigger and better things...",1,1
 EndIf
 If actor=actor1 And promotim>400 And promotim<750
  If promotim<550 And play4=0
   Pop(0,8,Float(charCharm(pChar(actor)))/70) : play4=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=4
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"This place and you fans were",1,1
  Text pX#(actor),pZ(actor)-115,"never worthy of a legend like",1,1
  Text pX#(actor),pZ(actor)-100,"me! So i'm leaving you to it...",1,1
 EndIf
 If actor=actor1 And promotim>0 And promotim<350
  If promotim<180 And play5=0
   Pop(0,6,Float(charCharm(pChar(actor)))/70) : play5=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=5
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Ring the bell! Let me get this",1,1
  Text pX#(actor),pZ(actor)-115,"stupid 'farewell match' done",1,1
  Text pX#(actor),pZ(actor)-100,"with so i can get outta here...",1,1
 EndIf
EndIf
;------------ Promo 10 (new world champ) -------------
If script=10
 If actor=actor1 And promotim>1500 And promotim<1850
  If promotim<1650 And play1=0
   Pop(actor,2,Float(charPop(pChar(actor)))/80) : play1=1
   entScore=entScore+(charPop(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=4
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Ladies and gentlemen, you're",1,1
  Text pX#(actor),pZ(actor)-115,"looking at the NEW World",1,1
  Text pX#(actor),pZ(actor)-100,"Champion: "+pName$(actor)+"!",1,1
 EndIf
 If actor=actor1 And promotim>950 And promotim<1450
  If promotim<1200 And play2=0
   Pop(actor,2,Float(charCharm(pChar(actor)))/70) : play2=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"I went into war and walked out",1,1
  Text pX#(actor),pZ(actor)-130,"with the gold around my waist!",1,1
  Text pX#(actor),pZ(actor)-115,"I proved that i am, without a",1,1
  Text pX#(actor),pZ(actor)-100,"shadow of a doubt, the greatest",1,1
  Text pX#(actor),pZ(actor)-85, "wrestler in this company...",1,1
 EndIf
 If actor=actor1 And promotim>400 And promotim<900
  If promotim<650 And play3=0
   Pop(0,11,Float(charCharm(pChar(actor)))/70) : play3=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Now i'm going to prove that i'm",1,1
  Text pX#(actor),pZ(actor)-130,"the greatest champion of all time.",1,1
  Text pX#(actor),pZ(actor)-115,"I'm gonna take on all comers, and",1,1
  Text pX#(actor),pZ(actor)-100,"tear through every single one of",1,1
  Text pX#(actor),pZ(actor)-85, "them! Nobody can take this gold...",1,1
 EndIf
 If actor=actor2 And promotim>0 And promotim<350
  If promotim<150 And play4=0
   Pop(0,7,Float(charCharm(pChar(actor)))/70) : play4=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Yeah? Well we'll see about that.",1,1
  Text pX#(actor),pZ(actor)-115,"I'm gonna bring your reign to",1,1
  Text pX#(actor),pZ(actor)-100,"an end right now! Let's go...",1,1
 EndIf
EndIf
;------------ Promo 11 (new inter champ) -------------
If script=11
 If actor=actor1 And promotim>1500 And promotim<1850
  If promotim<1650 And play1=0
   Pop(actor,2,Float(charPop(pChar(actor)))/80) : play1=1
   entScore=entScore+(charPop(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=4
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Ladies and gentlemen, you're",1,1
  Text pX#(actor),pZ(actor)-115,"looking at the NEW Inter",1,1
  Text pX#(actor),pZ(actor)-100,"Champion: "+pName$(actor)+"!",1,1
 EndIf
 If actor=actor1 And promotim>950 And promotim<1450
  If promotim<1200 And play2=0
   Pop(actor,2,Float(charCharm(pChar(actor)))/70) : play2=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"I marched into this ring and",1,1
  Text pX#(actor),pZ(actor)-130,"proved to the whole world that",1,1
  Text pX#(actor),pZ(actor)-115,"i've got what it takes to be",1,1
  Text pX#(actor),pZ(actor)-100,"a big deal in this business!",1,1
  Text pX#(actor),pZ(actor)-85, "I finally got some respect...",1,1
 EndIf
 If actor=actor1 And promotim>400 And promotim<900
  If promotim<650 And play3=0
   Pop(0,11,Float(charCharm(pChar(actor)))/70) : play3=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Now i'm going to prove that i'm",1,1
  Text pX#(actor),pZ(actor)-130,"the greatest champion of all time.",1,1
  Text pX#(actor),pZ(actor)-115,"I'm gonna take on all comers, and",1,1
  Text pX#(actor),pZ(actor)-100,"tear through every single one of",1,1
  Text pX#(actor),pZ(actor)-85, "them! Nobody can take this gold...",1,1
 EndIf
 If actor=actor2 And promotim>0 And promotim<350
  If promotim<150 And play4=0
   Pop(0,7,Float(charCharm(pChar(actor)))/70) : play4=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Yeah? Well we'll see about that.",1,1
  Text pX#(actor),pZ(actor)-115,"I'm gonna bring your reign to",1,1
  Text pX#(actor),pZ(actor)-100,"an end right now! Let's go...",1,1
 EndIf
EndIf
;------------ Promo 12 (new tag champs) -------------
If script=12
 If actor=actor1 And promotim>1500 And promotim<1850
  If promotim<1650 And play1=0
   Pop(actor,2,Float(charPop(pChar(actor)))/80) : play1=1
   entScore=entScore+(charPop(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=4
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Ladies and gentlemen, you're",1,1
  Text pX#(actor),pZ(actor)-115,"looking at the NEW Tag Champs",1,1
  Text pX#(actor),pZ(actor)-100,"of "+fedName$(1)+"!",1,1
 EndIf
 If actor=actor2 And promotim>950 And promotim<1450
  If promotim<1200 And play2=0
   Pop(actor,2,Float(charCharm(pChar(actor)))/70) : play2=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Whenever you see "+pName$(actor),1,1
  Text pX#(actor),pZ(actor)-130,"and "+pName$(actor1)+" on the",1,1
  Text pX#(actor),pZ(actor)-115,"same team you know your looking",1,1
  Text pX#(actor),pZ(actor)-100,"at the best! By taking this gold,",1,1
  Text pX#(actor),pZ(actor)-85, "we finally made it official...",1,1
 EndIf
 If actor=actor1 And promotim>400 And promotim<900
  If promotim<650 And play3=0
   Pop(0,11,Float(charCharm(pChar(actor)))/70) : play3=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"But this is just the beginning!",1,1
  Text pX#(actor),pZ(actor)-130,"All you other teams can get in",1,1
  Text pX#(actor),pZ(actor)-115,"line to take your best shot -",1,1
  Text pX#(actor),pZ(actor)-100,"but none of you will EVER beat",1,1
  Text pX#(actor),pZ(actor)-85, "us! We're here to stay...",1,1
 EndIf
 If actor=actor2 And promotim>0 And promotim<350
  If promotim<150 And play4=0
   Pop(0,7,Float(charCharm(pChar(actor)))/70) : play4=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Come on, "+pName$(actor1)+".",1,1
  Text pX#(actor),pZ(actor)-115,"Let's remind everybody why",1,1
  Text pX#(actor),pZ(actor)-100,"we're the best team around...",1,1
 EndIf
EndIf
;------------ Promo 13 (vacate world championship) -------------
If script=13
 If actor=actor2 And promotim>1700 And promotim<2050
  If promotim<1860 And play1=0
   Pop(0,9,Float(charCharm(pChar(actor)))/80) : play1=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"In light of recent events, i've",1,1
  Text pX#(actor),pZ(actor)-115,"made an important decision",1,1
  Text pX#(actor),pZ(actor)-100,"about the World championship...",1,1
 EndIf
 If actor=actor2 And promotim>1150 And promotim<1650
  If promotim<1460 And play2=0
   If pHeel(actor1)=0 Then Pop(0,3,Float(charPop(pChar(actor1)))/70)
   If pHeel(actor1)=1 Then Pop(0,2,Float(charPop(pChar(actor1)))/70)
   entScore=entScore+(charPop(pChar(actor1))/2)
   fedChampWorld(fed)=0 : champLine=0 : play2=1
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"I regret to say that as of now,",1,1
  Text pX#(actor),pZ(actor)-130,pName$(actor1)+" is no",1,1
  Text pX#(actor),pZ(actor)-115,"longer the World champion!!!",1,1
  Text pX#(actor),pZ(actor)-100,"I've been left with no choice",1,1
  Text pX#(actor),pZ(actor)-85, "but to strip him of the title...",1,1
 EndIf
 If actor=actor1 And promotim>950 And promotim<1100
  If promotim<1060 And play3=0
   If pHeel(actor)=0 Then Pop(0,6,Float(charCharm(pChar(actor)))/70)
   If pHeel(actor)=1 Then Pop(0,8,Float(charCharm(pChar(actor)))/70)
   entScore=entScore+(charCharm(pChar(actor))/3) : play3=1
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=5
  DrawImage gBubble(3),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-115,"WHAT THE HELLL???!!!",1,1
 EndIf
 If actor=actor2 And promotim>550 And promotim<900
  If promotim<750 And play4=0
   Pop(0,11,Float(charCharm(pChar(actor)))/80) : play4=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"A NEW champion will be crowned,",1,1
  Text pX#(actor),pZ(actor)-115,"in an appropriate fashion, very",1,1
  Text pX#(actor),pZ(actor)-100,"soon. Look out for that...",1,1
 EndIf
 If actor=actor1 And promotim>0 And promotim<500
  If promotim<230 And play5=0
   Pop(actor,2,Float(charCharm(pChar(actor)))/70) : play5=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"THIS SUCKS! But don't worry.",1,1
  Text pX#(actor),pZ(actor)-130,"Whatever contest you've got",1,1
  Text pX#(actor),pZ(actor)-115,"planned, i'm gonna be in it",1,1
  Text pX#(actor),pZ(actor)-100,"and i'm gonna WIN it! That",1,1
  Text pX#(actor),pZ(actor)-85, "belt belongs around MY waist...",1,1
 EndIf
EndIf
;------------ Promo 14 (vacate inter championship) -------------
If script=14
 If actor=actor2 And promotim>1700 And promotim<2050
  If promotim<1860 And play1=0
   Pop(0,9,Float(charCharm(pChar(actor)))/80) : play1=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"In light of recent events, i've",1,1
  Text pX#(actor),pZ(actor)-115,"made an important decision",1,1
  Text pX#(actor),pZ(actor)-100,"about the Inter championship...",1,1
 EndIf
 If actor=actor2 And promotim>1150 And promotim<1650
  If promotim<1460 And play2=0
   If pHeel(actor1)=0 Then Pop(0,3,Float(charPop(pChar(actor1)))/70)
   If pHeel(actor1)=1 Then Pop(0,2,Float(charPop(pChar(actor1)))/70)
   entScore=entScore+(charPop(pChar(actor1))/2)
   fedChampInter(fed)=0 : champLine=0 : play2=1
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"I regret to say that as of now,",1,1
  Text pX#(actor),pZ(actor)-130,pName$(actor1)+" is no",1,1
  Text pX#(actor),pZ(actor)-115,"longer the Inter champion!!!",1,1
  Text pX#(actor),pZ(actor)-100,"I've been left with no choice",1,1
  Text pX#(actor),pZ(actor)-85, "but to strip him of the title...",1,1
 EndIf
 If actor=actor1 And promotim>950 And promotim<1100
  If promotim<1060 And play3=0
   If pHeel(actor)=0 Then Pop(0,6,Float(charCharm(pChar(actor)))/70)
   If pHeel(actor)=1 Then Pop(0,8,Float(charCharm(pChar(actor)))/70)
   entScore=entScore+(charCharm(pChar(actor))/3) : play3=1
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=5
  DrawImage gBubble(3),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-115,"WHAT THE HELLL???!!!",1,1
 EndIf
 If actor=actor2 And promotim>550 And promotim<900
  If promotim<750 And play4=0
   Pop(0,11,Float(charCharm(pChar(actor)))/80) : play4=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"A NEW champion will be crowned,",1,1
  Text pX#(actor),pZ(actor)-115,"in an appropriate fashion, very",1,1
  Text pX#(actor),pZ(actor)-100,"soon. Look out for that...",1,1
 EndIf
 If actor=actor1 And promotim>0 And promotim<500
  If promotim<230 And play5=0
   Pop(actor,2,Float(charCharm(pChar(actor)))/70) : play5=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"THIS SUCKS! But don't worry.",1,1
  Text pX#(actor),pZ(actor)-130,"Whatever contest you've got",1,1
  Text pX#(actor),pZ(actor)-115,"planned, i'm gonna be in it",1,1
  Text pX#(actor),pZ(actor)-100,"and i'm gonna WIN it! That",1,1
  Text pX#(actor),pZ(actor)-85, "belt belongs around MY waist...",1,1
 EndIf
EndIf
;------------ Promo 15 (vacate tag championship) -------------
If script=15
 If actor=actor2 And promotim>1700 And promotim<2050
  If promotim<1860 And play1=0
   Pop(0,9,Float(charCharm(pChar(actor)))/80) : play1=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"In light of recent events, i've",1,1
  Text pX#(actor),pZ(actor)-115,"made an important decision",1,1
  Text pX#(actor),pZ(actor)-100,"about the Tag championships...",1,1
 EndIf
 If actor=actor2 And promotim>1150 And promotim<1650
  If promotim<1460 And play2=0
   If pHeel(actor1)=0 Then Pop(0,3,Float(charPop(pChar(actor1)))/70)
   If pHeel(actor1)=1 Then Pop(0,2,Float(charPop(pChar(actor1)))/70)
   entScore=entScore+(charPop(pChar(actor1))/2)
   play2=1
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"I regret to say that as of now,",1,1
  Text pX#(actor),pZ(actor)-130,charName$(fedChampTag1(fed))+" and",1,1
  Text pX#(actor),pZ(actor)-115,charName$(fedChampTag2(fed))+" have",1,1
  Text pX#(actor),pZ(actor)-100,"been STRIPPED of their titles!",1,1
  Text pX#(actor),pZ(actor)-85, "They are no longer champions...",1,1
 EndIf
 If actor=actor1 And promotim>950 And promotim<1100
  If promotim<1060 And play3=0
   If pHeel(actor)=0 Then Pop(0,6,Float(charCharm(pChar(actor)))/70)
   If pHeel(actor)=1 Then Pop(0,8,Float(charCharm(pChar(actor)))/70)
   entScore=entScore+(charCharm(pChar(actor))/3) : play3=1
   fedChampTag1(fed)=0 : fedChampTag2(fed)=0 : champLine=0
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=5
  DrawImage gBubble(3),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-115,"WHAT THE HELLL???!!!",1,1
 EndIf
 If actor=actor2 And promotim>550 And promotim<900
  If promotim<750 And play4=0
   Pop(0,11,Float(charCharm(pChar(actor)))/80) : play4=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"NEW champions will be crowned,",1,1
  Text pX#(actor),pZ(actor)-115,"in an appropriate fashion, very",1,1
  Text pX#(actor),pZ(actor)-100,"soon. Look out for that...",1,1
 EndIf
 If actor=actor1 And promotim>0 And promotim<500
  If promotim<230 And play5=0
   Pop(actor,2,Float(charCharm(pChar(actor)))/70) : play5=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"THIS SUCKS! But don't worry.",1,1
  Text pX#(actor),pZ(actor)-130,"Whatever contest you've got",1,1
  Text pX#(actor),pZ(actor)-115,"planned, we're gonna be in",1,1
  Text pX#(actor),pZ(actor)-100,"it and we're gonna WIN it!",1,1
  Text pX#(actor),pZ(actor)-85, "Those belts belong to US...",1,1
 EndIf
EndIf
;------------ Promo 16 (world title hunt) -------------
If script=16
 If actor=actor1 And promotim>1000 And promotim<1350
  If promotim<1200 And play1=0
   Pop(actor,11,Float(charCharm(pChar(actor)))/70) : play1=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,charName$(fedChampWorld(fed))+", i",1,1
  Text pX#(actor),pZ(actor)-115,"know your watching this in the",1,1
  Text pX#(actor),pZ(actor)-100,"back. Now listen to me...",1,1
 EndIf
 If actor=actor1 And promotim>450 And promotim<950
  If promotim<650 And play2=0
   Pop(actor,2,Float(charCharm(pChar(actor)))/70) : play2=1
   entScore=entScore+(charCharm(pChar(actor))/3)
   charEnemy(fedChampWorld(fed))=pChar(actor)
   charEnemy(pChar(actor))=fedChampWorld(fed)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Your days as World champion",1,1
  Text pX#(actor),pZ(actor)-130,"are numbered, pal! You've",1,1
  Text pX#(actor),pZ(actor)-115,"been ducking me for a while",1,1
  Text pX#(actor),pZ(actor)-100,"now, like the paper champ you",1,1
  Text pX#(actor),pZ(actor)-85, "are, but i'm coming for you!",1,1
 EndIf
 If actor=actor1 And promotim>150 And promotim<400
  If promotim<250 And play3=0
   Pop(actor,2,Float(charCharm(pChar(actor)))/70) : play3=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"The beating i'm gonna give this",1,1
  Text pX#(actor),pZ(actor)-115,"guy is 'dedicated' to you...",1,1
  Text pX#(actor),pZ(actor)-100,"Take it as a WARNING!!!",1,1
 EndIf
 If actor=actor1 And promotim>0 And promotim<100
  If promotim<65 And play4=0
   Pop(0,7,Float(charCharm(pChar(actor)))/70) : play4=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(3),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-115,"YOU'RE NEXT!!!",1,1
 EndIf
EndIf
;------------ Promo 17 (inter title hunt) -------------
If script=17
 If actor=actor1 And promotim>1000 And promotim<1350
  If promotim<1200 And play1=0
   Pop(actor,11,Float(charCharm(pChar(actor)))/70) : play1=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,charName$(fedChampInter(fed))+", i",1,1
  Text pX#(actor),pZ(actor)-115,"know your watching this in the",1,1
  Text pX#(actor),pZ(actor)-100,"back. Now listen to me...",1,1
 EndIf
 If actor=actor1 And promotim>450 And promotim<950
  If promotim<800 And play2=0
   Pop(actor,2,Float(charCharm(pChar(actor)))/70) : play2=1
   entScore=entScore+(charCharm(pChar(actor))/3)
   charEnemy(fedChampInter(fed))=pChar(actor)
   charEnemy(pChar(actor))=fedChampInter(fed)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"You see that Inter title you're",1,1
  Text pX#(actor),pZ(actor)-130,"holding? KISS IT GOODBYE!!!",1,1
  Text pX#(actor),pZ(actor)-115,"It's over, it's all over. I'm",1,1
  Text pX#(actor),pZ(actor)-100,"coming after you and that belt!",1,1
  Text pX#(actor),pZ(actor)-85, "It's only a matter of time...",1,1
 EndIf
 If actor=actor1 And promotim>150 And promotim<400
  If promotim<250 And play3=0
   Pop(actor,2,Float(charCharm(pChar(actor)))/70) : play3=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"So you keep a real close eye",1,1
  Text pX#(actor),pZ(actor)-115,"on this match, champ. Get a",1,1
  Text pX#(actor),pZ(actor)-100,"glimse of your future...",1,1
 EndIf
 If actor=actor1 And promotim>0 And promotim<100
  If promotim<65 And play4=0
   Pop(0,7,Float(charCharm(pChar(actor)))/70) : play4=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(3),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-115,"Because YOU'RE NEXT!!!",1,1
 EndIf
EndIf
;------------ Promo 18 (tag title hunt) -------------
If script=18
 If actor=actor1 And promotim>1000 And promotim<1350
  If promotim<1200 And play1=0
   Pop(actor,11,Float(charCharm(pChar(actor)))/70) : play1=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,charName$(fedChampTag1(fed))+", we",1,1
  Text pX#(actor),pZ(actor)-115,"know you and your pathetic partner",1,1
  Text pX#(actor),pZ(actor)-100,"are watching this, so listen up...",1,1
 EndIf
 If actor=actor1 And promotim>450 And promotim<950
  If promotim<800 And play2=0
   Pop(actor,2,Float(charCharm(pChar(actor)))/70) : play2=1
   entScore=entScore+(charCharm(pChar(actor))/3)
   charEnemy(fedChampTag1(fed))=pChar(actor)
   charEnemy(pChar(actor))=fedChampTag1(fed)
   charEnemy(fedChampTag2(fed))=pChar(actor2)
   charEnemy(pChar(actor2))=fedChampTag2(fed)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"You're reign as Tag champions",1,1
  Text pX#(actor),pZ(actor)-130,"is coming to an end real soon!",1,1
  Text pX#(actor),pZ(actor)-115,"We've got our sights set on the",1,1
  Text pX#(actor),pZ(actor)-100,"belts and we ALWAYS get what we",1,1
  Text pX#(actor),pZ(actor)-85, "want! We're coming for you...",1,1
 EndIf
 If actor=actor2 And promotim>150 And promotim<400
  If promotim<250 And play3=0
   Pop(actor,2,Float(charCharm(pChar(actor)))/70) : play3=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Yeah, watch your backs boys!",1,1
  Text pX#(actor),pZ(actor)-115,"It's only a matter of time",1,1
  Text pX#(actor),pZ(actor)-100,"before it's YOU in this ring!",1,1
 EndIf
 If actor=actor2 And promotim>0 And promotim<100
  If promotim<65 And play4=0
   Pop(0,7,Float(charCharm(pChar(actor)))/70) : play4=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=4
  DrawImage gBubble(3),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-115,"Get your asses ready...",1,1
 EndIf
EndIf
;------------ Promo 19 (interfering bastard!) -------------
If script=19
 If actor=actor1 And promotim>950 And promotim<1300
  If promotim<1150 And play1=0
   Pop(actor,11,Float(charCharm(pChar(actor)))/70) : play1=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"What the hell were you doing",1,1
  Text pX#(actor),pZ(actor)-115,"interfering in one of MY",1,1
  Text pX#(actor),pZ(actor)-100,"matches, "+pName$(actor2)+"?!",1,1
 EndIf
 If actor=actor1 And promotim>400 And promotim<900
  If promotim<650 And play2=0
   Pop(actor,2,Float(charCharm(pChar(actor)))/70) : play2=1
   entScore=entScore+(charCharm(pChar(actor))/3)
   charEnemy(pChar(actor2))=pChar(actor)
   charEnemy(pChar(actor))=pChar(actor2)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"A guy that messes with my",1,1
  Text pX#(actor),pZ(actor)-130,"career is either mighty brave",1,1
  Text pX#(actor),pZ(actor)-115,"or mighty STUPID! Which are",1,1
  Text pX#(actor),pZ(actor)-100,"you, boy? It doesn't matter:",1,1
  Text pX#(actor),pZ(actor)-85, "you're gonna pay either way!",1,1
 EndIf
 If actor=actor1 And promotim>0 And promotim<350
  If promotim<200 And play3=0
   Pop(0,7,Float(charCharm(pChar(actor)))/70) : play3=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"No cheap shots now - you've got",1,1
  Text pX#(actor),pZ(actor)-115,"me in a WHOLE MATCH right here!",1,1
  Text pX#(actor),pZ(actor)-100,"Let's see how tough you are now...",1,1
 EndIf
EndIf
;------------ Promo 20 (cheating bastard!) -------------
If script=20
 If actor=actor1 And promotim>1750 And promotim<2100
  If promotim<1950 And play1=0
   Pop(0,11,Float(charCharm(pChar(actor)))/70) : play1=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"You've been telling the world",1,1
  Text pX#(actor),pZ(actor)-115,"that you beat me but we both",1,1
  Text pX#(actor),pZ(actor)-100,"know that isn't true...",1,1
 EndIf
 If actor=actor2 And promotim>1350 And promotim<1700
  If promotim<1550 And play2=0
   Pop(0,8,Float(charCharm(pChar(actor)))/70) : play2=1
   entScore=entScore+(charCharm(pChar(actor))/4)
   pHeel(actor1)=0 : pHeel(actor2)=1
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"I DID beat you!!! When that",1,1
  Text pX#(actor),pZ(actor)-115,"bell rang it was MY hand that",1,1
  Text pX#(actor),pZ(actor)-100,"was raised! I won, idiot...",1,1
 EndIf
 If actor=actor1 And promotim>800 And promotim<1300
  If promotim<1000 And play3=0
   Pop(0,10,Float(charCharm(pChar(actor)))/70) : play3=1
   entScore=entScore+(charCharm(pChar(actor))/3)
   charEnemy(pChar(actor2))=pChar(actor)
   charEnemy(pChar(actor))=pChar(actor2)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"You had that match stitched up",1,1
  Text pX#(actor),pZ(actor)-130,"real nice! Interferences left,",1,1
  Text pX#(actor),pZ(actor)-115,"right, and centre. Weapons",1,1
  Text pX#(actor),pZ(actor)-100,"laid out all over the place.",1,1
  Text pX#(actor),pZ(actor)-85, "I'd say you CHEATED to win!",1,1
 EndIf
 If actor=actor2 And promotim>400 And promotim<750
  If promotim<600 And play4=0
   Pop(0,3,Float(charCharm(pChar(actor)))/70) : play4=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"'Cheated'?! That's the mating cry",1,1
  Text pX#(actor),pZ(actor)-115,"of a loser! I did what i had to",1,1
  Text pX#(actor),pZ(actor)-100,"do and the better man won...",1,1
 EndIf
 If actor=actor1 And promotim>0 And promotim<350
  If promotim<150 And play5=0
   Pop(0,7,Float(charCharm(pChar(actor)))/70) : play5=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"The 'better' man won? Well if",1,1
  Text pX#(actor),pZ(actor)-115,"that's true let's see if you",1,1
  Text pX#(actor),pZ(actor)-100,"can 'beat' me again right now!",1,1
 EndIf
EndIf
;------------ Promo 21 (needed weapons) -------------
If script=21
 If actor=actor1 And promotim>1750 And promotim<2100
  If promotim<1900 And play1=0
   Pop(0,9,Float(charCharm(pChar(actor)))/70) : play1=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Congratulations! You beat me.",1,1
  Text pX#(actor),pZ(actor)-115,"You must be very proud...",1,1
  Text pX#(actor),pZ(actor)-100,"only you're not, are you?",1,1
 EndIf
 If actor=actor1 And promotim>1350 And promotim<1700
  If promotim<1550 And play2=0
   Pop(actor,2,Float(charCharm(pChar(actor)))/70) : play2=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"You know as well as i do that",1,1
  Text pX#(actor),pZ(actor)-115,"you could only beat me with",1,1
  Text pX#(actor),pZ(actor)-100,"the help of a few weapons!",1,1
 EndIf
 If actor=actor2 And promotim>950 And promotim<1300
  If promotim<1150 And play3=0
   Pop(0,8,Float(charCharm(pChar(actor)))/70) : play3=1
   entScore=entScore+(charCharm(pChar(actor))/3)
   BecomeEnemies()
   ;pHeel(actor1)=0 : pHeel(actor2)=1
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"So what?! This is WRESTLING -",1,1
  Text pX#(actor),pZ(actor)-115,"not ballet! If you can't stand",1,1
  Text pX#(actor),pZ(actor)-100,"the heat then get outta here!",1,1
 EndIf
 If actor=actor1 And promotim>400 And promotim<900
  If promotim<650 And play4=0
   Pop(0,10,Float(charCharm(pChar(actor)))/70) : play4=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Ha! Is this what wrestling has",1,1
  Text pX#(actor),pZ(actor)-130,"come to? Cheap shots? No, no.",1,1
  Text pX#(actor),pZ(actor)-115,"Real wrestlers, real champions,",1,1
  Text pX#(actor),pZ(actor)-100,"use strength and skill. You",1,1
  Text pX#(actor),pZ(actor)-85, "took the cheap way out...",1,1
 EndIf
 If actor=actor2 And promotim>0 And promotim<350
  If promotim<150 And play5=0
   Pop(0,7,Float(charCharm(pChar(actor)))/70) : play5=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"FINE! If that last beating wasn't",1,1
  Text pX#(actor),pZ(actor)-115,"enough then there's plenty left!",1,1
  Text pX#(actor),pZ(actor)-100,"I'll beat you any which way...",1,1
 EndIf
EndIf
;------------ Promo 22 (bret screwed bret) -------------
If script=22
 If actor=actor1 And promotim>1900 And promotim<2250
  If promotim<2050 And play1=0
   Pop(0,2,Float(charCharm(pChar(actor)))/70) : play1=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"I cannot believe what went",1,1
  Text pX#(actor),pZ(actor)-115,"down in our match! I sure",1,1
  Text pX#(actor),pZ(actor)-100,"as hell wasn't pinned!!!",1,1
 EndIf
 If actor=actor2 And promotim>1500 And promotim<1850
  If promotim<1650 And play2=0
   Pop(0,5,Float(charCharm(pChar(actor)))/70) : play2=1
   entScore=entScore+(charCharm(pChar(actor))/3)
   pHeel(actor1)=0 : pHeel(actor2)=1 : BecomeEnemies()
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Sure you were. The referee",1,1
  Text pX#(actor),pZ(actor)-115,"counted 1-2-3, gave me the",1,1
  Text pX#(actor),pZ(actor)-100,"match, and that was it...",1,1
 EndIf
 If actor=actor1 And promotim>950 And promotim<1450
  If promotim<1200 And play3=0
   Pop(0,10,Float(charCharm(pChar(actor)))/70) : play3=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"I don't know what the hell was",1,1
  Text pX#(actor),pZ(actor)-130,"going on with that ref, but i",1,1
  Text pX#(actor),pZ(actor)-115,"was royally SCREWED!!! You",1,1
  Text pX#(actor),pZ(actor)-100,"know as well as i do that",1,1
  Text pX#(actor),pZ(actor)-85, "match ended on a TWO count!",1,1
 EndIf
 If actor=actor2 And promotim>550 And promotim<900
  If promotim<800 And play4=0
   Pop(0,3,Float(charCharm(pChar(actor)))/70) : play4=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"The ref was doing you a FAVOUR!",1,1
  Text pX#(actor),pZ(actor)-115,"He knew you were struggling and",1,1
  Text pX#(actor),pZ(actor)-100,"put you out of your misery...",1,1
 EndIf
 If actor=actor1 And promotim>0 And promotim<500
  If promotim<200 And play5=0
   Pop(0,11,Float(charCharm(pChar(actor)))/70) : play5=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"So it really was a screw job?!",1,1
  Text pX#(actor),pZ(actor)-130,"What goes around comes around.",1,1
  Text pX#(actor),pZ(actor)-115,"We're gonna meet again and all",1,1
  Text pX#(actor),pZ(actor)-100,"the bent referees in the world",1,1
  Text pX#(actor),pZ(actor)-85, "won't be able to save you...",1,1
 EndIf
EndIf
;------------ Promo 23 (gonna get nasty) -------------
If script=23
 If actor=actor1 And promotim>1350 And promotim<1700
  If promotim<1550 And play1=0
   Pop(0,5,Float(charCharm(pChar(actor)))/70) : play1=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Over the last few months i've",1,1
  Text pX#(actor),pZ(actor)-115,"come to realise that wrestling",1,1
  Text pX#(actor),pZ(actor)-100,"has changed a hell of a lot...",1,1
 EndIf
 If actor=actor1 And promotim>950 And promotim<1300
  If promotim<1100 And play2=0
   Pop(0,11,Float(charCharm(pChar(actor)))/70) : play2=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"It used to be a 'sport' - an",1,1
  Text pX#(actor),pZ(actor)-115,"athletic competition. Now it's",1,1
  Text pX#(actor),pZ(actor)-100,"a brutal, weapons-filled WAR!",1,1
 EndIf
 If actor=actor1 And promotim>400 And promotim<900
  If promotim<600 And play3=0
   Pop(actor,2,Float(charCharm(pChar(actor)))/70) : play3=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"As sad as that is, i'm not one",1,1
  Text pX#(actor),pZ(actor)-130,"to live in the past. If that's",1,1
  Text pX#(actor),pZ(actor)-115,"what the game has become then",1,1
  Text pX#(actor),pZ(actor)-100,"that's what I'LL become! I'm",1,1
  Text pX#(actor),pZ(actor)-85, "gonna start getting rough...",1,1
 EndIf
 If actor=actor1 And promotim>0 And promotim<350
  If promotim<150 And play4=0
   Pop(0,7,Float(charCharm(pChar(actor)))/70) : play4=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"I'm gonna fight fire with fire",1,1
  Text pX#(actor),pZ(actor)-115,"and all you 'hardcore' wrestlers",1,1
  Text pX#(actor),pZ(actor)-100,"are gonna get BURNED!!!",1,1
 EndIf
EndIf
;------------ Promo 24 (gonna clean up) -------------
If script=24
 If actor=actor1 And promotim>1500 And promotim<1850
  If promotim<1650 And play1=0
   Pop(0,5,Float(charCharm(pChar(actor)))/70) : play1=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Just recently i've come under",1,1
  Text pX#(actor),pZ(actor)-115,"fire for being a 'brawler'.",1,1
  Text pX#(actor),pZ(actor)-100,"For being too hardcore...",1,1
 EndIf
 If actor=actor1 And promotim>950 And promotim<1450
  If promotim<1150 And play3=0
   Pop(0,8,Float(charCharm(pChar(actor)))/70) : play3=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"I've been called an 'animal'",1,1
  Text pX#(actor),pZ(actor)-130,"and my wrestling has been called",1,1
  Text pX#(actor),pZ(actor)-115,"'cheap'. Well you know what, i",1,1
  Text pX#(actor),pZ(actor)-100,"wasn't always the rough and",1,1
  Text pX#(actor),pZ(actor)-85, "rugged stud that i am today...",1,1
 EndIf
 If actor=actor1 And promotim>400 And promotim<900
  If promotim<650 And play4=0
   Pop(0,11,Float(charCharm(pChar(actor)))/70) : play4=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"I trained with the best of them!",1,1
  Text pX#(actor),pZ(actor)-130,"I know every wrestling hold there",1,1
  Text pX#(actor),pZ(actor)-115,"is, but maybe it's time i proved",1,1
  Text pX#(actor),pZ(actor)-100,"it! From now on you're gonna see",1,1
  Text pX#(actor),pZ(actor)-85, "a new "+pName$(actor)+"...",1,1
 EndIf
 If actor=actor1 And promotim>0 And promotim<350
  If promotim<150 And play5=0
   Pop(actor,2,Float(charCharm(pChar(actor)))/70) : play5=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"I'm gonna show the whole world",1,1
  Text pX#(actor),pZ(actor)-115,"that i'm the best damn technical",1,1
  Text pX#(actor),pZ(actor)-100,"WRESTLER of all time!!!",1,1
 EndIf
EndIf
;------------ Promo 25 (hardcore is my home) -------------
If script=25
 If actor=actor1 And promotim>1500 And promotim<2000
  If promotim<1650 And play1=0
   Pop(0,5,Float(charCharm(pChar(actor)))/70) : play1=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Ever since you beat me, you've",1,1
  Text pX#(actor),pZ(actor)-130,"been strutting around telling",1,1
  Text pX#(actor),pZ(actor)-115,"everybody that you're a better",1,1
  Text pX#(actor),pZ(actor)-100,"fighter than me! No, no, no.",1,1
  Text pX#(actor),pZ(actor)-85, "You won a WRESTLING match...",1,1
 EndIf
 If actor=actor1 And promotim>950 And promotim<1450
  If promotim<1150 And play3=0
   Pop(actor,2,Float(charCharm(pChar(actor)))/70) : play3=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"The only reason you beat me was",1,1
  Text pX#(actor),pZ(actor)-130,"because of all those stupid rules",1,1
  Text pX#(actor),pZ(actor)-115,"and restrictions. If you had",1,1
  Text pX#(actor),pZ(actor)-100,"a REAL fight with me then it'd",1,1
  Text pX#(actor),pZ(actor)-85, "be a different story! Trust me...",1,1
 EndIf
 If actor=actor1 And promotim>400 And promotim<900
  If promotim<650 And play4=0
   Pop(0,11,Float(charCharm(pChar(actor)))/70) : play4=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=5
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"A fight to the death is MY sport!",1,1
  Text pX#(actor),pZ(actor)-130,"An arena filled with dangerous",1,1
  Text pX#(actor),pZ(actor)-115,"items and weapons is MY home!",1,1
  Text pX#(actor),pZ(actor)-100,"And you wouldn't survive a",1,1
  Text pX#(actor),pZ(actor)-85, "MINUTE with me on home turf!",1,1
 EndIf
 If actor=actor2 And promotim>0 And promotim<350
  If promotim<150 And play5=0
   Pop(0,7,Float(charCharm(pChar(actor)))/70) : play5=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"You want ANOTHER beating?! Fine!",1,1
  Text pX#(actor),pZ(actor)-115,"I fear nobody - especially not",1,1
  Text pX#(actor),pZ(actor)-100,"a talentless animal like you...",1,1
 EndIf
EndIf
;------------ Promo 26 (the next big thing) -------------
If script=26
 If actor=actor1 And promotim>1500 And promotim<1850
  If promotim<1650 And play1=0
   BecomeFriends()
   Pop(actor,2,Float(charCharm(pChar(actor)))/70) : play1=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=3
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Ladies and gentlemen, allow me",1,1
  Text pX#(actor),pZ(actor)-115,"to introduce you to my latest",1,1
  Text pX#(actor),pZ(actor)-100,"protege: "+pName$(actor2)+"!",1,1
 EndIf
 If actor=actor1 And promotim>950 And promotim<1450
  If promotim<1150 And play3=0
   Pop(0,11,Float(charCharm(pChar(actor)))/70) : play3=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"You are looking at the next big",1,1
  Text pX#(actor),pZ(actor)-130,"thing - the man that will tear",1,1
  Text pX#(actor),pZ(actor)-115,"through every wrestler there is",1,1
  Text pX#(actor),pZ(actor)-100,"and change wrestling forever!",1,1
  Text pX#(actor),pZ(actor)-85, "Things will never be the same...",1,1
 EndIf
 If actor=actor2 And promotim>400 And promotim<900
  If promotim<650 And play4=0
   Pop(actor,2,Float(charCharm(pChar(actor)))/70) : play4=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=5
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"With "+pName$(actor1)+" by",1,1
  Text pX#(actor),pZ(actor)-130,"my side, NOBODY can stop me!",1,1
  Text pX#(actor),pZ(actor)-115,"He's the brains and you better",1,1
  Text pX#(actor),pZ(actor)-100,"believe i'm the BRAUN! He's",1,1
  Text pX#(actor),pZ(actor)-85, "gonna take me to the top...",1,1
 EndIf
 If actor=actor1 And promotim>0 And promotim<350
  If promotim<150 And play5=0
   Pop(0,7,Float(charCharm(pChar(actor)))/70) : play5=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=4
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"But enough talking! ACTIONS",1,1
  Text pX#(actor),pZ(actor)-115,"speak louder than words! Show",1,1
  Text pX#(actor),pZ(actor)-100,"them what you're made of...",1,1
 EndIf
EndIf
;------------ Promo 27 (Two Become One) -------------
If script=27
 If actor=actor1 And promotim>1500 And promotim<1850
  If promotim<1650 And play1=0
   Pop(0,5,Float(charCharm(pChar(actor)))/70) : play1=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=3
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,pName$(actor2)+", i know",1,1
  Text pX#(actor),pZ(actor)-115,"we've had our differences but",1,1
  Text pX#(actor),pZ(actor)-100,"i've got a proposal for you...",1,1
 EndIf
 If actor=actor1 And promotim>950 And promotim<1450
  If promotim<1150 And play3=0
   Pop(actor,2,Float(charCharm(pChar(actor)))/70) : play3=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"All this fighting is stupid!",1,1
  Text pX#(actor),pZ(actor)-130,"Why should the 2 best wrestlers",1,1
  Text pX#(actor),pZ(actor)-115,"of all time be at war? Together",1,1
  Text pX#(actor),pZ(actor)-100,"we could become even greater!",1,1
  Text pX#(actor),pZ(actor)-85, "We could rule this whole show...",1,1
 EndIf
 If actor=actor2 And promotim>400 And promotim<900
  If promotim<590 And play4=0
   BecomeFriends()
   Pop(actor,2,Float(charCharm(pChar(actor)))/70) : play4=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=4
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"An interesting prospect indeed.",1,1
  Text pX#(actor),pZ(actor)-130,pName$(actor1)+" and "+pName$(actor2),1,1
  Text pX#(actor),pZ(actor)-115,"reading from the same page???",1,1
  Text pX#(actor),pZ(actor)-100,"Alright, LET'S DO IT! Let's",1,1
  Text pX#(actor),pZ(actor)-85, "join forces and raise hell!",1,1
 EndIf
 If actor=actor1 And promotim>0 And promotim<350
  If promotim<150 And play5=0
   Pop(0,11,Float(charCharm(pChar(actor)))/70) : play5=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Ha, ha! GREAT! We've got 'em",1,1
  Text pX#(actor),pZ(actor)-115,"running scared now! You won't",1,1
  Text pX#(actor),pZ(actor)-100,"regret this, "+pName$(actor2)+"...",1,1
 EndIf
EndIf
;------------ Promo 28 (Out of the Shadows) -------------
If script=28
 If actor=actor1 And promotim>3250 And promotim<3600
  If promotim<3400 And play1=0
   Pop(0,3,Float(charCharm(pChar(actor)))/70) : play1=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,pName$(actor2)+", i'm sure",1,1
  Text pX#(actor),pZ(actor)-115,"you've been wondering why i",1,1
  Text pX#(actor),pZ(actor)-100,"turned on you - so listen up...",1,1
 EndIf
 If actor=actor1 And promotim>2700 And promotim<3200
  If promotim<2950 And play3=0
   Pop(0,9,Float(charCharm(pChar(actor)))/70) : play3=1
   entScore=entScore+(charCharm(pChar(actor))/3)
   BecomeEnemies() : pHeel(actor1)=1 : pHeel(actor2)=0
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Your so self-involved that you",1,1
  Text pX#(actor),pZ(actor)-130,"won't have realised, but i'm",1,1
  Text pX#(actor),pZ(actor)-115,"absolutely SICK of living in",1,1
  Text pX#(actor),pZ(actor)-100,"your shadow! People think of",1,1
  Text pX#(actor),pZ(actor)-85, "me as your little pet dog!",1,1
 EndIf
 If actor=actor1 And promotim>2150 And promotim<2650
  If promotim<2350 And play4=0
   Pop(0,3,Float(charCharm(pChar(actor)))/70) : play4=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"You know as well as i do that",1,1
  Text pX#(actor),pZ(actor)-130,"i'm better than that. In fact,",1,1
  Text pX#(actor),pZ(actor)-115,"i MADE you! It's about time",1,1
  Text pX#(actor),pZ(actor)-100,"people gave me the respect i",1,1
  Text pX#(actor),pZ(actor)-85, "deserve! And your my victim...",1,1
 EndIf
 If actor=actor1 And promotim>1750 And promotim<2100
  If promotim<1900 And play5=0
   Pop(0,3,Float(charCharm(pChar(actor)))/70) : play5=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=5
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"I'm gonna prove to the whole",1,1
  Text pX#(actor),pZ(actor)-115,"world that I'M the real star!",1,1
  Text pX#(actor),pZ(actor)-100,"Even if it's over your dead body...",1,1
 EndIf
 If actor=actor2 And promotim>1200 And promotim<1700
  If promotim<1450 And play2=0
   Pop(0,11,Float(charCharm(pChar(actor)))/70) : play2=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,pName$(actor1)+", this is",1,1
  Text pX#(actor),pZ(actor)-130,"crazy! What's gotten into you?",1,1
  Text pX#(actor),pZ(actor)-115,"You know none of that's true!",1,1
  Text pX#(actor),pZ(actor)-100,"We used to laugh at those",1,1
  Text pX#(actor),pZ(actor)-85, "stupid, vicious rumours...",1,1
 EndIf
 If actor=actor1 And promotim>800 And promotim<1150
  If promotim<1000 And play6=0
   Pop(0,8,Float(charCharm(pChar(actor)))/70) : play6=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"No, YOU laughed and i got mad!",1,1
  Text pX#(actor),pZ(actor)-115,"Nobody took me seriously and",1,1
  Text pX#(actor),pZ(actor)-100,"it's all because of you...",1,1
 EndIf
 If actor=actor2 And promotim>400 And promotim<750
  If promotim<550 And play7=0
   Pop(0,10,Float(charCharm(pChar(actor)))/70) : play7=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Well, i don't know what to tell",1,1
  Text pX#(actor),pZ(actor)-115,"you but there's absolutely NO",1,1
  Text pX#(actor),pZ(actor)-100,"WAY i'm going to fight you...",1,1
 EndIf
 If actor=actor1 And promotim>0 And promotim<350
  If promotim<150 And play8=0
   Pop(0,3,Float(charCharm(pChar(actor)))/70) : play8=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=5
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Fine! Then i'll just have to",1,1
  Text pX#(actor),pZ(actor)-115,"beat on you again and again",1,1
  Text pX#(actor),pZ(actor)-100,"until i get my RESPECT!!!",1,1
 EndIf
EndIf
;------------ Promo 29 (Hot New Signing) -------------
If script=29
 If actor=actor1 And promotim>1650 And promotim<2000
  If promotim<1800 And play1=0
   Pop(0,7,Float(charPop(pChar(actor)))/70) : play1=1
   entScore=entScore+(charPop(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=3
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Well, here we are - who'd have",1,1
  Text pX#(actor),pZ(actor)-115,"thought "+pName$(actor)+" would",1,1
  Text pX#(actor),pZ(actor)-100,"EVER be standing in this ring!",1,1
 EndIf
 If actor=actor1 And promotim>1100 And promotim<1600
  If promotim<1450 And play3=0
   Pop(actor,2,Float(charCharm(pChar(actor)))/70) : play3=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Yes, i've arrived to wrestle for",1,1
  Text pX#(actor),pZ(actor)-130,fedName$(fed)+"!",1,1
  Text pX#(actor),pZ(actor)-115,"You can bet things are gonna",1,1
  Text pX#(actor),pZ(actor)-100,"liven up around here now!",1,1
  Text pX#(actor),pZ(actor)-85, "But what am i going to do?",1,1
 EndIf
 If actor=actor1 And promotim>550 And promotim<1050
  If promotim<800 And play4=0
   Pop(actor,11,Float(charCharm(pChar(actor)))/70) : play4=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=4
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Will i stress out your Inter champ,",1,1
  Text pX#(actor),pZ(actor)-130,"'"+charName$(fedChampInter(fed))+"' or will i",1,1
  Text pX#(actor),pZ(actor)-115,"go right for Mr. Bigshot himself,",1,1
  Text pX#(actor),pZ(actor)-100,"'"+charName$(fedChampWorld(fed))+"'?",1,1
  Text pX#(actor),pZ(actor)-85, "Only time will tell...",1,1
 EndIf
 If actor=actor1 And promotim>0 And promotim<500
  If promotim<200 And play2=0
   Pop(actor,2,Float(charCharm(pChar(actor)))/70) : play2=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"But one thing is for sure -",1,1
  Text pX#(actor),pZ(actor)-130,"NOBODY's safe anymore! Who",1,1
  Text pX#(actor),pZ(actor)-115,"ever steps into the ring with",1,1
  Text pX#(actor),pZ(actor)-100,"me is going down! I came here",1,1
  Text pX#(actor),pZ(actor)-85, "to fight and i mean business...",1,1
 EndIf
EndIf
;------------ Promo 30 (Finisher Boast) -------------
If script=30
 If actor=actor1 And promotim>1350 And promotim<1700
  If promotim<1500 And play1=0
   Pop(0,11,Float(charCharm(pChar(actor)))/70) : play1=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Are you all ready to see",1,1
  Text pX#(actor),pZ(actor)-115,pName$(actor)+" kick",1,1
  Text pX#(actor),pZ(actor)-100,"this punk's ass?!",1,1
 EndIf
 If actor=actor1 And promotim>950 And promotim<1300
  If promotim<1100 And play2=0
   Pop(0,7,Float(charCharm(pChar(actor)))/70) : play2=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=4
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Get your cameras ready cos",1,1
  Text pX#(actor),pZ(actor)-115,"i feel like hitting some",1,1
  Text pX#(actor),pZ(actor)-100,"BIG moves tonight!!!",1,1
 EndIf
 If actor=actor1 And promotim>550 And promotim<900
  If promotim<700 And play3=0
   Pop(actor,2,Float(charCharm(pChar(actor)))/70) : play3=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"And when i hit you with",1,1
  Text pX#(actor),pZ(actor)-115,"the "+movName$(movSpecial(charMovSpec(pChar(actor)))),1,1
  Text pX#(actor),pZ(actor)-100,"it's the end of story!",1,1
 EndIf
 If actor=actor2 And promotim>0 And promotim<500
  If promotim<200 And play4=0
   Pop(actor,2,Float(charCharm(pChar(actor)))/70) : play4=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"The "+movName$(movSpecial(charMovSpec(pChar(actor1))))+"?",1,1
  Text pX#(actor),pZ(actor)-130,"Ha! Watcha gonna do when i",1,1
  Text pX#(actor),pZ(actor)-115,"nail you with a SERIOUS move:",1,1
  Text pX#(actor),pZ(actor)-100,"the "+movName$(movSpecial(charMovSpec(pChar(actor2))))+"?!",1,1
  Text pX#(actor),pZ(actor)-85, "You'll be crawling outta here...",1,1
 EndIf
EndIf
;------------ Promo 31 (Guest Referee) -------------
If script=31
 If actor=actor1 And promotim>1350 And promotim<1700
  If promotim<1500 And play1=0
   Pop(0,5,Float(charPop(pChar(actor)))/70) : play1=1
   entScore=entScore+(charPop(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=4
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"No, you're not seeing things -",1,1
  Text pX#(actor),pZ(actor)-115,"i AM wearing a ref's uniform!",1,1
  Text pX#(actor),pZ(actor)-100,"I'm in charge of this match...",1,1
 EndIf
 If actor=actor1 And promotim>950 And promotim<1300
  If promotim<1100 And play2=0
   Pop(0,10,Float(charCharm(pChar(actor)))/70) : play2=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"It seems you guys have gotten",1,1
  Text pX#(actor),pZ(actor)-115,"out of control and i'm the only",1,1
  Text pX#(actor),pZ(actor)-100,"guy that can keep you in line!",1,1
 EndIf
 If actor=actor1 And promotim>400 And promotim<900
  If promotim<550 And play3=0
   Pop(0,7,Float(charCharm(pChar(actor)))/70) : play3=1
   entScore=entScore+(charCharm(pChar(actor))/2)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"And believe me, i WILL keep you",1,1
  Text pX#(actor),pZ(actor)-130,"in line!!! You punks try any",1,1
  Text pX#(actor),pZ(actor)-115,"funny business with me and",1,1
  Text pX#(actor),pZ(actor)-100,"i'll kick both of your asses",1,1
  Text pX#(actor),pZ(actor)-85, "like i'm in the damn match!",1,1
 EndIf
 If actor=actor1 And promotim>00 And promotim<350
  If promotim<150 And play4=0
   Pop(0,11,Float(charCharm(pChar(actor)))/70) : play4=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=4
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"But other than that i'm gonna",1,1
  Text pX#(actor),pZ(actor)-115,"call it right down the middle,",1,1
  Text pX#(actor),pZ(actor)-100,"so let's get on with the bout...",1,1
 EndIf
EndIf
;------------ Promo 32 (Corrupt Referee) -------------
If script=32
 If actor=actor1 And promotim>1350 And promotim<1700
  If promotim<1550 And play1=0
   Pop(0,9,Float(charCharm(pChar(actor)))/70) : play1=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=4
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,pName$(actor2)+"?! What",1,1
  Text pX#(actor),pZ(actor)-115,"the hell are you doing in",1,1
  Text pX#(actor),pZ(actor)-100,"charge of this match?!",1,1
 EndIf
 If actor=actor2 And promotim>950 And promotim<1300
  If promotim<1100 And play2=0
   Pop(actor,2,Float(charPop(pChar(actor)))/70) : play2=1
   entScore=entScore+(charPop(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Oh, it seems the usual ref had",1,1
  Text pX#(actor),pZ(actor)-115,"a bit of an 'accident' and i",1,1
  Text pX#(actor),pZ(actor)-100,"stepped up to take his place!",1,1
 EndIf
 If actor=actor2 And promotim>400 And promotim<900
  If promotim<550 And play3=0
   Pop(actor,2,Float(charCharm(pChar(actor)))/70) : play3=1
   entScore=entScore+(charCharm(pChar(actor))/2)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"I'm sure you're worried that",1,1
  Text pX#(actor),pZ(actor)-130,"my deep HATRED for you is",1,1
  Text pX#(actor),pZ(actor)-115,"going to affect my judgement...",1,1
  Text pX#(actor),pZ(actor)-100,"and you'd be right!!! I'm",1,1
  Text pX#(actor),pZ(actor)-85, "gonna make your life HELL!",1,1
 EndIf
 If actor=actor1 And promotim>0 And promotim<350
  If promotim<150 And play4=0
   Pop(0,7,Float(charCharm(pChar(actor)))/70) : play4=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=5
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"You wouldn't dare! If you don't",1,1
  Text pX#(actor),pZ(actor)-115,"call this thing down the middle,",1,1
  Text pX#(actor),pZ(actor)-100,"i'll kick BOTH of your asses!",1,1
 EndIf
EndIf
;------------ Promo 33 (Insult Name) -------------
If script=33
 If actor=actor1 And promotim>950 And promotim<1450
  If promotim<1200 And play1=0
   HomoTurn() : BecomeEnemies()
   If pHeel(actor)=0 Then Pop(0,8,Float(charCharm(pChar(actor)))/70) : play1=1
   If pHeel(actor)=1 Then Pop(0,3,Float(charCharm(pChar(actor)))/70) : play1=1
   entScore=entScore+(charCharm(pChar(actor))/2)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,pName$(actor2)+"... what",1,1
  Text pX#(actor),pZ(actor)-130,"the hell kinda name is that?!",1,1
  Text pX#(actor),pZ(actor)-115,"Do you think i got where i",1,1
  Text pX#(actor),pZ(actor)-100,"am today with a stupid name",1,1
  Text pX#(actor),pZ(actor)-85, "like "+pName$(actor2)+"?!",1,1
 EndIf
 If actor=actor1 And promotim>400 And promotim<900
  If promotim<550 And play3=0
   Pop(actor,2,Float(charCharm(pChar(actor)))/70) : play3=1
   entScore=entScore+(charCharm(pChar(actor))/2)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Well, '"+pName$(actor2)+"',",1,1
  Text pX#(actor),pZ(actor)-130,"it doesn't matter what your",1,1
  Text pX#(actor),pZ(actor)-115,"name is because after i'm",1,1
  Text pX#(actor),pZ(actor)-100,"through beating you, you'll",1,1
  Text pX#(actor),pZ(actor)-85, "never wrestle again!!!",1,1
 EndIf
 If actor=actor1 And promotim>0 And promotim<350
  If promotim<150 And play2=0
   Pop(actor,2,Float(charCharm(pChar(actor)))/70) : play2=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Let's face it; you probably",1,1
  Text pX#(actor),pZ(actor)-115,"won't even WALK again! So let's",1,1
  Text pX#(actor),pZ(actor)-100,"put you out of your misery...",1,1
 EndIf
EndIf
;------------ Promo 34 (Insult Talent) -------------
If script=34
 If actor=actor1 And promotim>2050 And promotim<2200
  If promotim<2150 And play1=0
   HomoTurn() : BecomeEnemies()
   Pop(0,9,Float(charCharm(pChar(actor)))/70) : play1=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(3),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-115,"Who the hell are you?!",1,1
 EndIf
 If actor=actor1 And promotim>1500 And promotim<2000
  If promotim<1650 And play2=0
   If pHeel(actor)=0 Then Pop(0,8,Float(charCharm(pChar(actor)))/70) : play2=1
   If pHeel(actor)=1 Then Pop(0,3,Float(charCharm(pChar(actor)))/70) : play2=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"My God, is this what passes",1,1
  Text pX#(actor),pZ(actor)-130,"for a 'wrestler' nowadays?!",1,1
  Text pX#(actor),pZ(actor)-115,"Are times so hard that we're",1,1
  Text pX#(actor),pZ(actor)-100,"bringing in talent from the",1,1
  Text pX#(actor),pZ(actor)-85, "local mental institutions?!",1,1
 EndIf
 If actor=actor1 And promotim>950 And promotim<1450
  If promotim<1200 And play3=0
   If pHeel(actor)=0 Then Pop(0,6,Float(charCharm(pChar(actor)))/70) : play3=1
   If pHeel(actor)=1 Then Pop(0,3,Float(charCharm(pChar(actor)))/70) : play3=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Well, son, i'm sure you're",1,1
  Text pX#(actor),pZ(actor)-130,"tremendously excited about",1,1
  Text pX#(actor),pZ(actor)-115,"being in the ring with me.",1,1
  Text pX#(actor),pZ(actor)-100,"So take a deep breath... let",1,1
  Text pX#(actor),pZ(actor)-85, "it out, and give it your all.",1,1
 EndIf
 If actor=actor1 And promotim>400 And promotim<900
  If promotim<550 And play4=0
   If pHeel(actor)=0 Then Pop(0,8,Float(charCharm(pChar(actor)))/70) : play4=1
   If pHeel(actor)=1 Then Pop(0,11,Float(charCharm(pChar(actor)))/70) : play4=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"And one day, if you keep",1,1
  Text pX#(actor),pZ(actor)-130,"reaching for the stars, you'll",1,1
  Text pX#(actor),pZ(actor)-115,"ALMOST be as good as i was...",1,1
  Text pX#(actor),pZ(actor)-100,"when i was 12! Then you can",1,1
  Text pX#(actor),pZ(actor)-85, "hold your head high for once...",1,1
 EndIf
 If actor=actor1 And promotim>0 And promotim<350
  If promotim<150 And play5=0
   If pHeel(actor)=0 Then Pop(0,7,Float(charCharm(pChar(actor)))/70) : play5=1
   If pHeel(actor)=1 Then Pop(0,3,Float(charCharm(pChar(actor)))/70) : play5=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Enough talking - my hands are",1,1
  Text pX#(actor),pZ(actor)-115,"itching to destroy something!",1,1
  Text pX#(actor),pZ(actor)-100,"Let me break that pencil neck...",1,1
 EndIf
EndIf
;------------ Promo 35 (Insult Costume) -------------
If script=35
 If actor=actor1 And promotim>2150 And promotim<2500
  If promotim<2300 And play1=0
   HomoTurn() : BecomeEnemies()
   If pHeel(actor)=0 Then Pop(0,7,Float(charCharm(pChar(actor)))/70) : play1=1
   If pHeel(actor)=1 Then Pop(0,3,Float(charCharm(pChar(actor)))/70) : play1=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"For the love of God, what",1,1
  Text pX#(actor),pZ(actor)-115,"are you wearing?! You look",1,1
  Text pX#(actor),pZ(actor)-100,"as bad as you wrestle...",1,1
 EndIf
 If actor=actor1 And promotim>1750 And promotim<2100
  If promotim<1900 And play2=0
   If pHeel(actor)=0 Then Pop(0,8,Float(charCharm(pChar(actor)))/70) : play2=1
   If pHeel(actor)=1 Then Pop(0,5,Float(charCharm(pChar(actor)))/70) : play2=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"I know your mother dresses you,",1,1
  Text pX#(actor),pZ(actor)-115,"but even your ring attire?!",1,1
  Text pX#(actor),pZ(actor)-100,"Damn, that's embarrassing...",1,1
 EndIf
 If actor=actor1 And promotim>1200 And promotim<1700
  If promotim<1500 And play3=0
   Pop(actor,2,Float(charCharm(pChar(actor)))/70) : play3=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"I'd like to think i'm a trend",1,1
  Text pX#(actor),pZ(actor)-130,"setter backstage. The least",1,1
  Text pX#(actor),pZ(actor)-115,"you could do is draw inspiration",1,1
  Text pX#(actor),pZ(actor)-100,"from my style! For God's sake,",1,1
  Text pX#(actor),pZ(actor)-85, "man, you're making me laugh...",1,1
 EndIf
 If actor=actor1 And promotim>550 And promotim<1050
  If promotim<800 And play4=0
   If pHeel(actor)=0 Then Pop(0,8,Float(charCharm(pChar(actor)))/70) : play4=1
   If pHeel(actor)=1 Then Pop(0,9,Float(charCharm(pChar(actor)))/70) : play4=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Or is that your strategy?! Dress",1,1
  Text pX#(actor),pZ(actor)-130,"like a stupid son of a bitch so",1,1
  Text pX#(actor),pZ(actor)-115,"that "+pName$(actor)+" loses",1,1
  Text pX#(actor),pZ(actor)-100,"his cool?! You're hitting me",1,1
  Text pX#(actor),pZ(actor)-85, "with the Figure 4 LAUGH-Lock?!",1,1
 EndIf
 If actor=actor2 And promotim>0 And promotim<500
  If promotim<150 And play5=0
   Pop(actor,2,Float(charCharm(pChar(actor)))/70) : play5=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"I'm glad your taking such an",1,1
  Text pX#(actor),pZ(actor)-130,"interest in my costume - cos",1,1
  Text pX#(actor),pZ(actor)-115,"these BOOTS are gonna be in",1,1
  Text pX#(actor),pZ(actor)-100,"your face and up your ass",1,1
  Text pX#(actor),pZ(actor)-85, "as soon as that bell rings!!!",1,1
 EndIf
EndIf
;------------ Promo 36 (beat up my friend!) -------------
If script=36
 If actor=actor1 And promotim>1500 And promotim<1850
  If promotim<1650 And play1=0
   Pop(0,7,Float(charCharm(pChar(actor)))/70) : play1=1
   entScore=entScore+(charCharm(pChar(actor))/3)
   BecomeEnemies()
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,pName$(actor2)+", you went",1,1
  Text pX#(actor),pZ(actor)-115,"after "+charName$(charFriend(pChar(actor)))+" but",1,1
  Text pX#(actor),pZ(actor)-100,"now you've got ME to deal with!",1,1
 EndIf
 If actor=actor1 And promotim>950 And promotim<1450
  If promotim<1200 And play2=0
   Pop(actor,2,Float(charCharm(pChar(actor)))/70) : play2=1
   entScore=entScore+(charCharm(pChar(actor))/3) ;: pHeel(actor)=0
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Nobody attacks MY friends and",1,1
  Text pX#(actor),pZ(actor)-130,"gets away with it! You thought",1,1
  Text pX#(actor),pZ(actor)-115,"it was real funny when you were",1,1
  Text pX#(actor),pZ(actor)-100,"beating on him, but let's see",1,1
  Text pX#(actor),pZ(actor)-85, "how much 'fun' you have with ME!",1,1
 EndIf
 If actor=actor2 And promotim>400 And promotim<900
  If promotim<650 And play4=0
   Pop(actor,2,Float(charCharm(pChar(actor)))/70) : play4=1
   entScore=entScore+(charCharm(pChar(actor))/3) ;: pHeel(actor)=1
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"You idiot, "+pName$(actor1)+"!",1,1
  Text pX#(actor),pZ(actor)-130,charName$(charFriend(pChar(actor1)))+" got what",1,1
  Text pX#(actor),pZ(actor)-115,"was coming to him - do you wanna",1,1
  Text pX#(actor),pZ(actor)-100,"go the same way?! If you side",1,1
  Text pX#(actor),pZ(actor)-85, "with him you'll share his fate!",1,1
 EndIf
 If actor=actor1 And promotim>0 And promotim<350
  If promotim<150 And play3=0
   Pop(0,7,Float(charCharm(pChar(actor)))/70) : play3=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Bring it on! You won't find",1,1
  Text pX#(actor),pZ(actor)-115,pName$(actor)+" such a",1,1
  Text pX#(actor),pZ(actor)-100,"push over! It's payback time...",1,1
 EndIf
EndIf
;------------ Promo 37 (guest partner) -------------
If script=37
 If actor=actor1 And promotim>1350 And promotim<1700
  If promotim<1500 And play1=0
   Pop(actor,2,Float(charPop(pChar(actor)))/70) : play1=1
   entScore=entScore+(charPop(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=3
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Ladies and gentlemen, allow me",1,1
  Text pX#(actor),pZ(actor)-115,"to introduce my partner for",1,1
  Text pX#(actor),pZ(actor)-100,"tonight: "+pName$(2)+"!",1,1
 EndIf
 If actor=actor1 And promotim>950 And promotim<1300
  If promotim<1150 And play3=0
   Pop(0,11,Float(charCharm(pChar(actor)))/70) : play3=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"I needed somebody to help me",1,1
  Text pX#(actor),pZ(actor)-115,"take on these guys - and who'd",1,1
  Text pX#(actor),pZ(actor)-100,"like to kick their asses more?!",1,1
 EndIf
 If actor=actor2 And promotim>400 And promotim<900
  If promotim<650 And play4=0
   Pop(actor,2,Float(charCharm(pChar(actor)))/70) : play4=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Ha! Do you think it actually",1,1
  Text pX#(actor),pZ(actor)-130,"matters who you dragged out",1,1
  Text pX#(actor),pZ(actor)-115,"here with you tonight! It's",1,1
  Text pX#(actor),pZ(actor)-100,"just one more loser that's",1,1
  Text pX#(actor),pZ(actor)-85, "gonna get their ass kicked!",1,1
 EndIf
 If actor=actor2 And promotim>0 And promotim<350
  If promotim<200 And play2=0
   Pop(0,9,Float(charCharm(pChar(actor)))/70) : play2=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,pName$(2)+", you should",1,1
  Text pX#(actor),pZ(actor)-115,"have stayed backstage! You've",1,1
  Text pX#(actor),pZ(actor)-100,"just committed suicide...",1,1
 EndIf
EndIf
;------------ Promo 38 (crippler) -------------
If script=38
 If actor=actor1 And promotim>1750 And promotim<2100
  If promotim<1900 And play1=0
   Pop(0,11,Float(charCharm(pChar(actor)))/70) : play1=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"I am without a shadow of a",1,1
  Text pX#(actor),pZ(actor)-115,"doubt the NASTIEST son of a",1,1
  Text pX#(actor),pZ(actor)-100,"bitch that ever wrestled!",1,1
 EndIf
 If actor=actor1 And promotim>1350 And promotim<1700
  If promotim<1550 And play2=0
   Pop(0,5,Float(charCharm(pChar(actor)))/70) : play2=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"I've marched into this ring",1,1
  Text pX#(actor),pZ(actor)-115,"night after night and crushed",1,1
  Text pX#(actor),pZ(actor)-100,"anybody that stands before me!",1,1
 EndIf
 If actor=actor1 And promotim>950 And promotim<1300
  If promotim<1150 And play3=0
   Pop(0,3,Float(charCharm(pChar(actor)))/70) : play3=1
   entScore=entScore+(charCharm(pChar(actor))/3) : pHeel(actor)=1
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"I've broken backs and necks.",1,1
  Text pX#(actor),pZ(actor)-115,"I've destroyed lives and",1,1
  Text pX#(actor),pZ(actor)-100,"careers... and i LOVE it!",1,1
 EndIf
 If actor=actor1 And promotim>400 And promotim<900
  If promotim<650 And play4=0
   Pop(0,9,Float(charCharm(pChar(actor)))/70) : play4=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"And this is only the beginning.",1,1
  Text pX#(actor),pZ(actor)-130,"I'm gonna keep killing careers",1,1
  Text pX#(actor),pZ(actor)-115,"until somebody KILLS ME!!!",1,1
  Text pX#(actor),pZ(actor)-100,"And we all know that nobody",1,1
  Text pX#(actor),pZ(actor)-85, "here is capable of that...",1,1
 EndIf
 If actor=actor1 And promotim>0 And promotim<350
  If promotim<150 And play5=0
   Pop(0,3,Float(charCharm(pChar(actor)))/70) : play5=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"So say your prayers, son.",1,1
  Text pX#(actor),pZ(actor)-115,"You're about to join the",1,1
  Text pX#(actor),pZ(actor)-100,"long list of casualties!",1,1
 EndIf
EndIf
;------------ Promo 39 (only beat me cos i was ill) -------------
If script=39
 If actor=actor1 And promotim>1900 And promotim<2250
  If promotim<2200 And play1=0
   Pop(0,11,Float(charCharm(pChar(actor)))/70) : play1=1
   entScore=entScore+(charCharm(pChar(actor))/4)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"You look scared, "+pName$(actor2)+".",1,1
  Text pX#(actor),pZ(actor)-115,"What's the matter? You weren't",1,1
  Text pX#(actor),pZ(actor)-100,"scared the last time we met...",1,1
 EndIf
 If actor=actor1 And promotim>1350 And promotim<1850
  If promotim<1600 And play2=0
   Pop(0,8,Float(charCharm(pChar(actor)))/70) : play2=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Oh yeah, because last time i",1,1
  Text pX#(actor),pZ(actor)-130,"was on my last legs! I was",1,1
  Text pX#(actor),pZ(actor)-115,"nursing an injury and feeling",1,1
  Text pX#(actor),pZ(actor)-100,"terrible. Takes a great man",1,1
  Text pX#(actor),pZ(actor)-85, "to beat a guy in that shape...",1,1
 EndIf
 If actor=actor1 And promotim>950 And promotim<1300
  If promotim<1150 And play3=0
   Pop(0,6,Float(charCharm(pChar(actor)))/70) : play3=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"But you DID beat me, and",1,1
  Text pX#(actor),pZ(actor)-115,"you ran around thinking",1,1
  Text pX#(actor),pZ(actor)-100,"you were the greatest...",1,1
 EndIf
 If actor=actor1 And promotim>400 And promotim<900
  If promotim<850 And play4=0
   If pHeel(actor)=0 Then Pop(0,7,Float(charCharm(pChar(actor)))/70) : play4=1
   If pHeel(actor)=1 Then Pop(0,3,Float(charCharm(pChar(actor)))/70) : play4=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Well i'm back now and fighting",1,1
  Text pX#(actor),pZ(actor)-130,"FIT!!! Damn right you should be",1,1
  Text pX#(actor),pZ(actor)-115,"scared, because you know as well",1,1
  Text pX#(actor),pZ(actor)-100,"as i do that you can't beat",1,1
  Text pX#(actor),pZ(actor)-85, "me when i'm on top of my game!",1,1
 EndIf
 If actor=actor2 And promotim>0 And promotim<350
  If promotim<150 And play5=0
   Pop(actor,2,Float(charCharm(pChar(actor)))/70) : play5=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"You want me to put you back",1,1
  Text pX#(actor),pZ(actor)-115,"in that hospital bed?! FINE!",1,1
  Text pX#(actor),pZ(actor)-100,"This time i won't hold back!",1,1
 EndIf
EndIf
;------------ Promo 40 (friends) -------------
If script=40
 If actor=actor1 And promotim>1300 And promotim<1650
  If promotim<1450 And play1=0
   Pop(0,11,Float(charCharm(pChar(actor)))/70) : play1=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,pName$(actor2)+", i know",1,1
  Text pX#(actor),pZ(actor)-115,"we're friends but i've gotta",1,1
  Text pX#(actor),pZ(actor)-100,"take this match seriously...",1,1
 EndIf
 If actor=actor1 And promotim>750 And promotim<1250
  If promotim<1000 And play2=0
   Pop(0,9,Float(charCharm(pChar(actor)))/70) : play2=1
   entScore=entScore+(charCharm(pChar(actor))/2)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"I know it's an awkward situation,",1,1
  Text pX#(actor),pZ(actor)-130,"and i'm sure you feel the same,",1,1
  Text pX#(actor),pZ(actor)-115,"but i'm gonna take it to you",1,1
  Text pX#(actor),pZ(actor)-100,"like anybody else! I won't",1,1
  Text pX#(actor),pZ(actor)-85, "be holding back whatsoever...",1,1
 EndIf
 If actor=actor2 And promotim>200 And promotim<700
  If promotim<600 And play4=0
   Pop(0,10,Float(charCharm(pChar(actor)))/70) : play4=1
   entScore=entScore+(charCharm(pChar(actor))/2)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Good. I don't want you to hold",1,1
  Text pX#(actor),pZ(actor)-130,"back! I want you at your best",1,1
  Text pX#(actor),pZ(actor)-115,"so the match actually means",1,1
  Text pX#(actor),pZ(actor)-100,"something. These fans came to",1,1
  Text pX#(actor),pZ(actor)-85, "see fighters not friends...",1,1
 EndIf
 If actor=actor2 And promotim>0 And promotim<150
  If promotim<75 And play5=0
   Pop(0,7,Float(charCharm(pChar(actor)))/70) : play5=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(3),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-115,"May the best man win!",1,1
 EndIf
EndIf
;------------ Promo 41 (empty arena) -------------
If script=41
 If actor=actor1 And promotim>1700 And promotim<2200
  If promotim<1950 And play1=0 Then entScore=entScore+(charCharm(pChar(actor))/2) : play1=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,pName$(actor2)+", you son",1,1
  Text pX#(actor),pZ(actor)-130,"of a bitch, this feud has",1,1
  Text pX#(actor),pZ(actor)-115,"gone BEYOND the realms of",1,1
  Text pX#(actor),pZ(actor)-100,"a wrestling show! It's not",1,1
  Text pX#(actor),pZ(actor)-85, "about 'entertaining' anymore...",1,1
 EndIf
 If actor=actor1 And promotim>1150 And promotim<1650
  If promotim<1400 And play2=0 Then entScore=entScore+(charCharm(pChar(actor))/2) : play2=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"You made it personal, now i",1,1
  Text pX#(actor),pZ(actor)-130,"want to settle it like men!",1,1
  Text pX#(actor),pZ(actor)-115,"No fans to pander to - just",1,1
  Text pX#(actor),pZ(actor)-100,"you, me, and a referee to",1,1
  Text pX#(actor),pZ(actor)-85, "declare the winner...",1,1
 EndIf
 If actor=actor2 And promotim>600 And promotim<1100
  If promotim<1000 And play3=0 Then entScore=entScore+(charCharm(pChar(actor))/2) : play3=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"You arranged this whole empty",1,1
  Text pX#(actor),pZ(actor)-130,"arena match? Just for me?! I'm",1,1
  Text pX#(actor),pZ(actor)-115,"touched. But it doesn't matter",1,1
  Text pX#(actor),pZ(actor)-100,"where we fight or how - because",1,1
  Text pX#(actor),pZ(actor)-85, "i'll ALWAYS win no matter what!",1,1
 EndIf
 If actor=actor1 And promotim>200 And promotim<550
  If promotim<350 And play4=0 Then entScore=entScore+(charCharm(pChar(actor))/3) : play4=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Save the trash talk for the",1,1
  Text pX#(actor),pZ(actor)-115,"TV show - this is the most",1,1
  Text pX#(actor),pZ(actor)-100,"serious match of your life!",1,1
 EndIf
 If actor=actor1 And promotim>0 And promotim<150
  If promotim<100 And play5=0 Then entScore=entScore+(charCharm(pChar(actor))/3) : play5=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(3),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-115,"RING THE DAMN BELL!!!",1,1
 EndIf
EndIf
;------------ Promo 42 (shoot on enemies) -------------
If script=42
 If actor=actor1 And promotim>2450 And promotim<2800
  If promotim<2650 And play1=0 Then Pop(0,9,Float(charCharm(pChar(actor)))/70) : play1=1
  charEnemy(fedBooker(fed))=pChar(actor)
  charEnemy(pChar(actor))=fedBooker(fed)
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Screw what "+charName$(fedBooker(fed)),1,1
  Text pX#(actor),pZ(actor)-115,"wants me to say - i'm out here",1,1
  Text pX#(actor),pZ(actor)-100,"to tell it like it really is!",1,1
 EndIf
 If actor=actor1 And promotim>1900 And promotim<2400
  If promotim<2200 And play2=0 Then Pop(actor,2,Float(charCharm(pChar(actor)))/70) : play2=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"There are a lot of assholes",1,1
  Text pX#(actor),pZ(actor)-130,"in this business. A guy",1,1
  Text pX#(actor),pZ(actor)-115,"called '"+charName$(charRealEnemy(pChar(actor)))+"'",1,1
  Text pX#(actor),pZ(actor)-100,"is one of the BIGGEST you",1,1
  Text pX#(actor),pZ(actor)-85, "could ever come across!!!",1,1
 EndIf
 If actor=actor1 And promotim>1500 And promotim<1850
  If promotim<1700 And play3=0 Then Pop(0,11,Float(charCharm(pChar(actor)))/70) : play3=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"You may have heard of him.",1,1
  Text pX#(actor),pZ(actor)-115,"He works for that shithole:",1,1
  Text pX#(actor),pZ(actor)-100,"'"+fedName$(charFed(charRealEnemy(pChar(actor))))+"'!",1,1
 EndIf
 If actor=actor1 And promotim>950 And promotim<1450
  If promotim<1300 And play4=0 Then Pop(0,8,Float(charCharm(pChar(actor)))/70) : play4=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Oops! I mentioned a rival",1,1
  Text pX#(actor),pZ(actor)-130,"company on air! I swore too!",1,1
  Text pX#(actor),pZ(actor)-115,"So sue me. The fact is, that",1,1
  Text pX#(actor),pZ(actor)-100,"piece of shit has been going",1,1
  Text pX#(actor),pZ(actor)-85, "out on his show dissing ME!",1,1
 EndIf
 If actor=actor1 And promotim>400 And promotim<900
  If promotim<650 And play5=0 Then Pop(actor,2,Float(charCharm(pChar(actor)))/70) : play5=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Well, "+charName$(charRealEnemy(pChar(actor)))+",",1,1
  Text pX#(actor),pZ(actor)-130,"i know you're watching this",1,1
  Text pX#(actor),pZ(actor)-115,"so listen up. If i EVER",1,1
  Text pX#(actor),pZ(actor)-100,"bump into your sorry ass",1,1
  Text pX#(actor),pZ(actor)-85, "again i'll knock you out!",1,1
 EndIf
 If actor=actor1 And promotim>0 And promotim<350
  If promotim<150 And play6=0 Then Pop(0,7,Float(charCharm(pChar(actor)))/70) : play6=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"We'll have the world's first",1,1
  Text pX#(actor),pZ(actor)-115,"REAL wrestling match! And we",1,1
  Text pX#(actor),pZ(actor)-100,"all know who'd win that...",1,1
 EndIf
EndIf
;------------ Promo 43 (shoot on friend) -------------
If script=43
 If actor=actor1 And promotim>2450 And promotim<2800
  charEnemy(fedBooker(fed))=pChar(actor)
  charEnemy(pChar(actor))=fedBooker(fed)
  If promotim<2650 And play1=0 Then Pop(0,9,Float(charCharm(pChar(actor)))/70) : play1=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Screw what "+charName$(fedBooker(fed)),1,1
  Text pX#(actor),pZ(actor)-115,"wants me to say - i'm out here",1,1
  Text pX#(actor),pZ(actor)-100,"to tell it like it really is!",1,1
 EndIf
 If actor=actor1 And promotim>1900 And promotim<2400
  If promotim<2200 And play2=0 Then Pop(0,10,Float(charCharm(pChar(actor)))/70) : play2=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"This business is very 'cut throat'.",1,1
  Text pX#(actor),pZ(actor)-130,"You don't have many real friends.",1,1
  Text pX#(actor),pZ(actor)-115,charName$(charRealFriend(pChar(actor)))+" is one",1,1
  Text pX#(actor),pZ(actor)-100,"of my greatest friends though!",1,1
  Text pX#(actor),pZ(actor)-85, "I don't care who knows it...",1,1
 EndIf
 If actor=actor1 And promotim>1500 And promotim<1850
  If promotim<1700 And play3=0 Then Pop(0,11,Float(charCharm(pChar(actor)))/70) : play3=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"You may have heard of him.",1,1
  Text pX#(actor),pZ(actor)-115,"He's currently wrestling for",1,1
  Text pX#(actor),pZ(actor)-100,"'"+fedName$(charFed(charRealFriend(pChar(actor))))+"'!",1,1
 EndIf
 If actor=actor1 And promotim>950 And promotim<1450
  If promotim<1300 And play4=0 Then Pop(0,8,Float(charCharm(pChar(actor)))/70) : play4=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Oops! I mentioned a rival",1,1
  Text pX#(actor),pZ(actor)-130,"company on air! I broke keyfabe",1,1
  Text pX#(actor),pZ(actor)-115,"too! So sue me. The fact is,",1,1
  Text pX#(actor),pZ(actor)-100,"that guy is a great worker",1,1
  Text pX#(actor),pZ(actor)-85, "and i want it acknowledged...",1,1
 EndIf
 If actor=actor1 And promotim>400 And promotim<900
  If promotim<650 And play5=0 Then Pop(0,3,Float(charCharm(pChar(actor)))/70) : play5=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,charName$(charRealFriend(pChar(actor)))+" wants",1,1
  Text pX#(actor),pZ(actor)-130,"to come here but his shitty",1,1
  Text pX#(actor),pZ(actor)-115,"bosses won't free him! Worse",1,1
  Text pX#(actor),pZ(actor)-100,"yet, OUR shitty boss won't",1,1
  Text pX#(actor),pZ(actor)-85, "pull out the stops to get him!",1,1
 EndIf
 If actor=actor1 And promotim>0 And promotim<350
  If promotim<150 And play6=0 Then Pop(0,7,Float(charCharm(pChar(actor)))/70) : play6=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,charName$(fedBooker(fed))+", get",1,1
  Text pX#(actor),pZ(actor)-115,"your act together and bring",1,1
  Text pX#(actor),pZ(actor)-100,charName$(charRealFriend(pChar(actor)))+" home!",1,1
 EndIf
EndIf
;//////////////////////////// SPECIALTIES ///////////////////////////////////////////
;------------ Promo (Tribute) -------------
If script=(no_promos-2)
 If actor=actor1 And promotim>1700 And promotim<2050
  If promotim<1850 And play1=0
   Pop(0,10,Float(charCharm(pChar(actor)))/70) : play1=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"This match, and indeed this whole",1,1
  Text pX#(actor),pZ(actor)-115,"show, is dedicated to the memory",1,1
  Text pX#(actor),pZ(actor)-100,"of "+charName$(fedRoster(0,optTribute))+"...",1,1
 EndIf
 If actor=actor1 And promotim>1150 And promotim<1650
  If promotim<1400 And play2=0
   Pop(0,10,Float(charCharm(pChar(actor)))/70) : play2=1
   entScore=entScore+(charCharm(pChar(actor))/2)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,charName$(fedRoster(0,optTribute))+" was",1,1
  Text pX#(actor),pZ(actor)-130,"a great wrestler and, above all",1,1
  Text pX#(actor),pZ(actor)-115,"else, a great man. He lived",1,1
  Text pX#(actor),pZ(actor)-100,"for his wife and children,",1,1
  Text pX#(actor),pZ(actor)-85, "by whom he is survived...",1,1
 EndIf
 If actor=actor1 And promotim>600 And promotim<1100
  If promotim<750 And play3=0
   Pop(0,7,Float(charCharm(pChar(actor)))/70) : play3=1
   entScore=entScore+(charCharm(pChar(actor))/2)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"His contribution to this business",1,1
  Text pX#(actor),pZ(actor)-130,"will never be forgotten. He was",1,1
  Text pX#(actor),pZ(actor)-115,"a fine worker - always helping",1,1
  Text pX#(actor),pZ(actor)-100,"others, always a joy to work",1,1
  Text pX#(actor),pZ(actor)-85, "with, AND a joy to watch!",1,1
 EndIf
 If actor=actor1 And promotim>200 And promotim<550
  If promotim<350 And play4=0
   Pop(0,11,Float(charCharm(pChar(actor)))/70) : play4=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Everybody in this ring hopes that",1,1
  Text pX#(actor),pZ(actor)-115,"tonight's show does your memory",1,1
  Text pX#(actor),pZ(actor)-100,"justice and your family proud...",1,1
 EndIf
 If actor=actor1 And promotim>0 And promotim<150
  If promotim<100 And play5=0
   Pop(0,6,Float(charCharm(pChar(actor)))/70) : play5=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=4
  DrawImage gBubble(3),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-115,"We'll miss you, buddy...",1,1
 EndIf
EndIf
;------------ Promo (Charity) -------------
If script=(no_promos-1)
 If actor=actor1 And promotim>1500 And promotim<1850
  If promotim<1650 And play1=0
   Pop(0,2,Float(charCharm(pChar(actor)))/70) : play1=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"We're out here tonight for a very",1,1
  Text pX#(actor),pZ(actor)-115,"special show and a very special",1,1
  Text pX#(actor),pZ(actor)-100,"reason: raising money for charity!",1,1
 EndIf
 If actor=actor2 And promotim>950 And promotim<1450
  If promotim<1150 And play2=0
   Pop(0,10,Float(charCharm(pChar(actor)))/70) : play2=1
   entScore=entScore+(charCharm(pChar(actor))/2)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"All of you in the crowd already",1,1
  Text pX#(actor),pZ(actor)-130,"did your bit - every penny from",1,1
  Text pX#(actor),pZ(actor)-115,"the ticket sales will be added",1,1
  Text pX#(actor),pZ(actor)-100,"to the kitty! So give yourselves",1,1
  Text pX#(actor),pZ(actor)-85, "a BIG round of applause!!!",1,1
 EndIf
 If actor=actor1 And promotim>400 And promotim<900
  If promotim<650 And play3=0
   Pop(0,8,Float(charCharm(pChar(actor)))/70) : play3=1
   entScore=entScore+(charCharm(pChar(actor))/2)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Now, all of you viewers at home:",1,1
  Text pX#(actor),pZ(actor)-130,"while we're wrestling in this",1,1
  Text pX#(actor),pZ(actor)-115,"ring you've gotta wrestle with",1,1
  Text pX#(actor),pZ(actor)-100,"your WALLETS! Pick up the phone",1,1
  Text pX#(actor),pZ(actor)-85, "and please pledge a donation...",1,1
 EndIf
 If actor=actor2 And promotim>0 And promotim<350
  If promotim<150 And play4=0
   Pop(0,7,Float(charCharm(pChar(actor)))/70) : play4=1
   entScore=entScore+(charCharm(pChar(actor))/3)
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Now let's get on with a great",1,1
  Text pX#(actor),pZ(actor)-115,"show and, hopefully, a great",1,1
  Text pX#(actor),pZ(actor)-100,"contribution to charity!",1,1
 EndIf
EndIf
;------------ Promo (Rules) -------------
If script=no_promos
 If actor=actor1 And promotim>1850 And promotim<2100
  If promotim<1975 And play1=0
   If matchtype>1 Then Pop(0,7,Float(charCharm(pChar(actor)))/70)
   entScore=entScore+(charCharm(pChar(actor))/4) : play1=1
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  If teams>0 Then format$="team" Else format$="wrestler"
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  If matchtype=0 Then Text pX#(actor),pZ(actor)-115,"This is a confrontation...",1,1
  If matchtype=1
   Text pX#(actor),pZ(actor)-122,"The first "+format$+" to score",1,1
   Text pX#(actor),pZ(actor)-108,"a fall will win this match...",1,1
  EndIf
  If matchtype=2
   Text pX#(actor),pZ(actor)-122,"The first "+format$+" to score",1,1
   Text pX#(actor),pZ(actor)-108,"2 falls will win this match!",1,1
  EndIf
  If matchtype=3
   Text pX#(actor),pZ(actor)-122,"The "+format$+" with the most",1,1
   Text pX#(actor),pZ(actor)-108,"falls will win this match!",1,1
  EndIf
  If matchtype=4
   Text pX#(actor),pZ(actor)-122,"The last surviving "+format$,1,1
   Text pX#(actor),pZ(actor)-108,"will win this match!",1,1
  EndIf
  If matchtype=5
   Text pX#(actor),pZ(actor)-122,"The LAST "+format$+" to score",1,1
   Text pX#(actor),pZ(actor)-108,"a fall will win this match!",1,1
  EndIf
 EndIf
 If actor=actor1 And promotim>1300 And promotim<1800
  If promotim<1500 And play2=0
   If kos=1 Or injs=1 Or bleeds=1 Then Pop(0,11,Float(charCharm(pChar(actor)))/70)
   entScore=entScore+(charCharm(pChar(actor))/4) : play2=1
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  If pins=1 Then Color 0,150,0 : Text pX#(actor),pZ(actor)-145,"Pins are acknowledged,",1,1
  If pins=0 Then Color 180,0,0 : Text pX#(actor),pZ(actor)-145,"Pins aren't acknowledged,",1,1
  If subs=1 Then Color 0,150,0 : Text pX#(actor),pZ(actor)-130,"submissions are acknowledged,",1,1
  If subs=0 Then Color 180,0,0 : Text pX#(actor),pZ(actor)-130,"submissions aren't acknowledged,",1,1
  If kos=1 Then Color 0,150,0 : Text pX#(actor),pZ(actor)-115,"KO's are acknowledged,",1,1
  If kos=0 Then Color 180,0,0 : Text pX#(actor),pZ(actor)-115,"KO's aren't acknowledged,",1,1
  If injs=1 Then Color 0,150,0 : Text pX#(actor),pZ(actor)-100,"injuries are acknowledged,",1,1
  If injs=0 Then Color 180,0,0 : Text pX#(actor),pZ(actor)-100,"injuries aren't acknowledged,",1,1
  If bleeds=1 Then Color 0,150,0 : Text pX#(actor),pZ(actor)-85, "and bleeding is acknowledged.",1,1
  If bleeds=0 Then Color 180,0,0 : Text pX#(actor),pZ(actor)-85, "and bleeding isn't acknowledged.",1,1
 EndIf
 If actor=actor1 And promotim>1000 And promotim<1250
  If promotim<1150 And play3=0
   If rules=0 Then Pop(0,2,Float(charCharm(pChar(actor)))/70)
   If rules=2 Then Pop(0,3,Float(charCharm(pChar(actor)))/70)
   entScore=entScore+(charCharm(pChar(actor))/4) : play3=1
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=4
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Color 0,0,0
  If rules=0
   Text pX#(actor),pZ(actor)-122,"Falls count ANYWHERE",1,1
   Text pX#(actor),pZ(actor)-108,"in the arena!",1,1
  EndIf
  If rules=1 Then Text pX#(actor),pZ(actor)-115,"Falls only count INSIDE the ring...",1,1
  If rules=2
   Text pX#(actor),pZ(actor)-122,"Falls only count in the ring",1,1
   Text pX#(actor),pZ(actor)-108,"and weapons are ILLEGAL!",1,1
  EndIf
 EndIf
 If actor=actor1 And promotim>700 And promotim<950
  If promotim<850 And play4=0
   If timelim>0 Then Pop(0,6,Float(charCharm(pChar(actor)))/70)
   entScore=entScore+(charCharm(pChar(actor))/4) : play4=1
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  If timelim=0 Then Text pX#(actor),pZ(actor)-115,"There is NO time limit...",1,1
  If timelim>0
   Text pX#(actor),pZ(actor)-122,"There is a time limit",1,1
   Text pX#(actor),pZ(actor)-108,"of "+timelim+" minutes!",1,1
  EndIf
 EndIf
 If actor=actor1 And promotim>400 And promotim<650
  If promotim<550 And play5=0
   If champLine>0 Then Pop(0,7,Float(charCharm(pChar(actor)))/70)
   entScore=entScore+(charCharm(pChar(actor))/4) : play5=1
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=4
  If teams>0 Then format$="team" Else format$="wrestler"
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  If champLine=0
   Text pX#(actor),pZ(actor)-122,"There are no championships",1,1
   Text pX#(actor),pZ(actor)-108,"or prizes at stake...",1,1
  EndIf
  If champLine=1
   Text pX#(actor),pZ(actor)-122,"The winning wrestler will",1,1
   Text pX#(actor),pZ(actor)-108,"receive the World Title!",1,1
  EndIf
  If champLine=2
   Text pX#(actor),pZ(actor)-122,"The winning wrestler will",1,1
   Text pX#(actor),pZ(actor)-108,"receive the Inter Title!",1,1
  EndIf
  If champLine=3
   Text pX#(actor),pZ(actor)-122,"The winning wrestlers will",1,1
   Text pX#(actor),pZ(actor)-108,"receive the Tag Titles!",1,1
  EndIf
  If champLine=4
   Text pX#(actor),pZ(actor)-130,"The winning wrestler will",1,1
   Text pX#(actor),pZ(actor)-115,"become the new OWNER of",1,1
   Text pX#(actor),pZ(actor)-100,fedName$(fed)+"!",1,1
  EndIf
  If champLine=5
   Text pX#(actor),pZ(actor)-122,"The losing wrestler will",1,1
   Text pX#(actor),pZ(actor)-108,"be forced to RETIRE!!!",1,1
  EndIf
  If champLine=6
   Text pX#(actor),pZ(actor)-122,"The winning "+format$+" will take",1,1
   Text pX#(actor),pZ(actor)-108,"home a purse of $100'000!",1,1
  EndIf
  If champLine=7
   Text pX#(actor),pZ(actor)-122,"The winning "+format$+" will take",1,1
   Text pX#(actor),pZ(actor)-108,"home a purse of $1'000'000!!!",1,1
  EndIf
 EndIf
 If actor=actor1 And promotim>0 And promotim<350
  If promotim<150 And play6=0
   Pop(0,6,Float(charCharm(pChar(actor)))/70)
   entScore=entScore+(charCharm(pChar(actor))/4) : play6=1
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=5
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Ladies and gentlemen, that is",1,1
  Text pX#(actor),pZ(actor)-115,"your match - now lets get it",1,1
  Text pX#(actor),pZ(actor)-100,"underway: RING THE BELL!",1,1
 EndIf
EndIf
;------------ Promo 100 (Inter-promotional match!) -------------
If script=100
 If actor=actor1 And promotim>2150 And promotim<2500
  If promotim<2300 And play1=0
   Pop(0,7,1) : play1=1
   entScore=entScore+15
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Ladies and gentlemen, welcome",1,1
  Text pX#(actor),pZ(actor)-115,"to this special inter-promotional",1,1
  Text pX#(actor),pZ(actor)-100,"bout between "+fedShort$(1)+" and "+fedShort$(interFed)+"!",1,1
 EndIf
 If actor=actor1 And promotim>1700 And promotim<2100
  If promotim<1900 And play2=0
   Pop(0,2,Float(fedPop(1))/70) : play2=1
   entScore=entScore+10
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=4
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-138,"First, representing "+fedShort$(1)+",",1,1
  Text pX#(actor),pZ(actor)-123,"please welcome "+pName$(1)+"!",1,1
  Text pX#(actor),pZ(actor)-107,"Accompanied by his booker,",1,1
  Text pX#(actor),pZ(actor)-92,charName$(fedBooker(1))+"...",1,1
 EndIf
 If actor=actor1 And promotim>1250 And promotim<1650
  If promotim<1500 And play3=0
   Pop(0,2,Float(fedPop(interFed))/70) : play3=1
   entScore=entScore+10
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=3
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-138,"And now to his opponent:",1,1
  Text pX#(actor),pZ(actor)-123,fedShort$(interFed)+"'s "+pName$(2)+"!",1,1
  Text pX#(actor),pZ(actor)-107,"Accompanied by his booker,",1,1
  Text pX#(actor),pZ(actor)-92,charName$(fedBooker(interFed))+"...",1,1
 EndIf
 If actor=actor1 And promotim>700 And promotim<1200
  If promotim<1000 And play4=0
   Pop(0,11,1) : play4=1
   entScore=entScore+15
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"The winner of this bout will take",1,1
  Text pX#(actor),pZ(actor)-130,"a generous purse home to their",1,1
  Text pX#(actor),pZ(actor)-115,"promotion - but more importantly",1,1
  Text pX#(actor),pZ(actor)-100,"they'll seal their place as the",1,1
  Text pX#(actor),pZ(actor)-85, "leading force in wrestling today!",1,1
 EndIf
 If actor=actor1 And promotim>150 And promotim<650
  If promotim<400 And play5=0
   Pop(0,10,1) : play5=1
   entScore=entScore+15
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=4
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"OK, let's begin this historic",1,1
  Text pX#(actor),pZ(actor)-130,"bout. Bookers, i know emotions",1,1
  Text pX#(actor),pZ(actor)-115,"are high, but please stay",1,1
  Text pX#(actor),pZ(actor)-100,"on the sidelines so that",1,1
  Text pX#(actor),pZ(actor)-85, "we can have a fair match...",1,1
 EndIf
 If actor=actor1 And promotim>0 And promotim<100
  If promotim<95 And play6=5
   Pop(0,7,1) : play6=1
   entScore=entScore+15
  EndIf
  If pControl(actor)=0 Then pSpeaking(actor)=4
  DrawImage gBubble(3),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-115,"RING THE BELL!!!",1,1
 EndIf
EndIf
;------------ Promo 101 (new booker) -------------
If script=101
 If actor=actor2 And promotim>4550 And promotim<4900
  If promotim<4750 And play1=0 Then Pop(0,11,1) : play1=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Well, well - look what the cat",1,1
  Text pX#(actor),pZ(actor)-115,"dragged in. You're the new booker",1,1
  Text pX#(actor),pZ(actor)-100,"of my beloved wrestling show?!",1,1
 EndIf
 If actor=actor2 And promotim>4000 And promotim<4500
  If promotim<4200 And play2=0 Then Pop(0,6,1) : play2=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Fair enough. I remember the",1,1
  Text pX#(actor),pZ(actor)-130,"beating you gave me to earn",1,1
  Text pX#(actor),pZ(actor)-115,"this honour, and i'm a man",1,1
  Text pX#(actor),pZ(actor)-100,"of my word, so i won't",1,1
  Text pX#(actor),pZ(actor)-85, "begrudge you this moment...",1,1
 EndIf
 If actor=actor2 And promotim>3800 And promotim<3950
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(3),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-115,"There is ONE thing though...",1,1
 EndIf
 If actor=actor2 And promotim>3250 And promotim<3750
  If promotim<3500 And play3=0 Then Pop(0,9,1) : play3=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"It took a lot of time, money,",1,1
  Text pX#(actor),pZ(actor)-130,"and effort to create this show.",1,1
  Text pX#(actor),pZ(actor)-115,"Do you think i'm just going to",1,1
  Text pX#(actor),pZ(actor)-100,"hand it ALL over to a hotshot",1,1
  Text pX#(actor),pZ(actor)-85, "like you?! I don't think so...",1,1
 EndIf
 If actor=actor2 And promotim>2700 And promotim<3200
  If promotim<3000 And play4=0 Then Pop(0,3,1) : play4=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"You're running this show alright,",1,1
  Text pX#(actor),pZ(actor)-130,"but you're gonna do it all",1,1
  Text pX#(actor),pZ(actor)-115,"FROM SCRATCH!!! When i leave",1,1
  Text pX#(actor),pZ(actor)-100,"here tonight, i'm taking",1,1
  Text pX#(actor),pZ(actor)-85, "everything i worked for...",1,1
 EndIf
 If actor=actor2 And promotim>2150 And promotim<2650
  If promotim<2550 And play5=0 Then Pop(0,9,1) : play5=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"All the items, all the weapons,",1,1
  Text pX#(actor),pZ(actor)-130,"the arena decorations, the",1,1
  Text pX#(actor),pZ(actor)-115,"video screen, the pyro, the",1,1
  Text pX#(actor),pZ(actor)-100,"steel cage... even the paper",1,1
  Text pX#(actor),pZ(actor)-85, "work that keeps things smooth!",1,1
 EndIf
 If actor=actor2 And promotim>1750 And promotim<2100
  If pControl(actor)=0 Then pSpeaking(actor)=5
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"You'll be starting from the very",1,1
  Text pX#(actor),pZ(actor)-115,"bottom, like i did! Then we'll see",1,1
  Text pX#(actor),pZ(actor)-100,"how your 'dream' job works out...",1,1
 EndIf
 If actor=actor1 And promotim>1200 And promotim<1700
  If promotim<1400 And play6=0 Then Pop(0,10,1) : play6=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"That's too bad - ruining your",1,1
  Text pX#(actor),pZ(actor)-130,"own legacy just to spite me!",1,1
  Text pX#(actor),pZ(actor)-115,"But i expected nothing less.",1,1
  Text pX#(actor),pZ(actor)-100,"Do what you want. Nobody",1,1
  Text pX#(actor),pZ(actor)-85, "can stop MY show!!!",1,1
 EndIf
 If actor=actor1 And promotim>800 And promotim<1150
  If promotim<980 And play7=0 Then Pop(0,2,1) : play7=1
  If pControl(actor)=0 Then pSpeaking(actor)=4
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Take all your precious stuff.",1,1
  Text pX#(actor),pZ(actor)-115,"I'll build it all back - and",1,1
  Text pX#(actor),pZ(actor)-100,"it'll be better than ever!!!",1,1
 EndIf
 If actor=actor1 And promotim>400 And promotim<750
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"This TV deal IS going to work",1,1
  Text pX#(actor),pZ(actor)-115,"out. I will make this the",1,1
  Text pX#(actor),pZ(actor)-100,"number one show in the world!",1,1
 EndIf
 If actor=actor1 And promotim>0 And promotim<350
  If promotim<300 And play8=0 Then Pop(0,7,1) : play8=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Now get out of MY ring, and",1,1
  Text pX#(actor),pZ(actor)-115,"let me get on with running MY",1,1
  Text pX#(actor),pZ(actor)-100,"show! It's gonna be great...",1,1
 EndIf
EndIf
;------------ Promo 102 (congratulations) -------------
If script=102
 If actor=actor1 And promotim>3850 And promotim<4200
  If promotim<4050 And play1=0 Then Pop(0,3,1) : play1=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"I've know you've been swanning",1,1
  Text pX#(actor),pZ(actor)-115,"around Hollywood, but i wanted",1,1
  Text pX#(actor),pZ(actor)-100,"to bring you back for this...",1,1
 EndIf
 If actor=actor1 And promotim>3300 And promotim<3800
  If promotim<3550 And play2=0 Then Pop(0,7,1) : play2=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"I've finally done it! This",1,1
  Text pX#(actor),pZ(actor)-130,"is now the GREATEST show",1,1
  Text pX#(actor),pZ(actor)-115,"on Earth - the #1 TV show!",1,1
  Text pX#(actor),pZ(actor)-100,"We all know that's something",1,1
  Text pX#(actor),pZ(actor)-85, "you could never achieve...",1,1
 EndIf
 If actor=actor1 And promotim>2900 And promotim<3250
  If promotim<3100 And play3=0 Then Pop(0,10,1) : play3=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"And i did it all despite your",1,1
  Text pX#(actor),pZ(actor)-115,"petty efforts to sabotage the",1,1
  Text pX#(actor),pZ(actor)-100,"company! That backfired on you...",1,1
 EndIf
 If actor=actor2 And promotim>2350 And promotim<2850
  If promotim<2600 And play4=0 Then Pop(0,9,1) : play4=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"Congratulations. I must admit",1,1
  Text pX#(actor),pZ(actor)-130,"you've done a great job with",1,1
  Text pX#(actor),pZ(actor)-115,"the place. I guess that's it",1,1
  Text pX#(actor),pZ(actor)-100,"now though - there's nowhere",1,1
  Text pX#(actor),pZ(actor)-85, "else to go, right?",1,1
 EndIf
 If actor=actor1 And promotim>1950 And promotim<2300
  If promotim<2100 And play5=0 Then Pop(0,6,1) : play5=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"'That's it'?! You think this",1,1
  Text pX#(actor),pZ(actor)-115,"is the END?! No, no, no. This",1,1
  Text pX#(actor),pZ(actor)-100,"is only the BEGINNING...",1,1
 EndIf
 If actor=actor1 And promotim>1400 And promotim<1900
  If promotim<1650 And play6=0 Then Pop(0,11,1) : play6=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(1),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-145,"I've changed this show, now",1,1
  Text pX#(actor),pZ(actor)-130,"i'm going to change the WORLD!",1,1
  Color Rnd(150,250),0,0 : Text pX#(actor),pZ(actor)-115,"I'm gonna go to the Title Screen,",1,1
  Text pX#(actor),pZ(actor)-100,"hit the 'E' key, and gain",1,1 : Color 0,0,0
  Text pX#(actor),pZ(actor)-85, "access to the entire world!",1,1
 EndIf
 If actor=actor1 And promotim>1000 And promotim<1350
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"The whole wrestling industry",1,1
  Text pX#(actor),pZ(actor)-115,"is in the palm of my hand now!",1,1
  Text pX#(actor),pZ(actor)-100,"Just you see what i do...",1,1
 EndIf
 If actor=actor2 And promotim>600 And promotim<950
  If promotim<720 And play7=0 Then Pop(0,8,1) : play7=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"The 'E' key?! So you're going",1,1
  Text pX#(actor),pZ(actor)-115,"to play God? OK, just one thing:",1,1
  Text pX#(actor),pZ(actor)-100,"PLEASE DON'T DELETE ME!!!",1,1
 EndIf
 If actor=actor1 And promotim>200 And promotim<550
  If promotim<350 And play8=0 Then Pop(0,7,1) : play8=1
  If pControl(actor)=0 Then pSpeaking(actor)=1
  DrawImage gBubble(2),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-130,"Ha, ha! If you don't get out",1,1
  Text pX#(actor),pZ(actor)-115,"of my ring right now, i'll",1,1
  Text pX#(actor),pZ(actor)-100,"'delete' you with this microphone!",1,1
 EndIf
 If actor=actor1 And promotim>0 And promotim<150
  If pControl(actor)=0 Then pSpeaking(actor)=4
  DrawImage gBubble(3),pX#(actor),pZ(actor)-103
  Text pX#(actor),pZ(actor)-115,"Thanks for watching, everybody!",1,1
 EndIf
EndIf
End Function


;BECOME ENEMIES
Function BecomeEnemies()
 charEnemy(pChar(actor1))=pChar(actor2) 
 charEnemy(pChar(actor2))=pChar(actor1) 
 If charFriend(pChar(actor1))=pChar(actor2) Then charFriend(pChar(actor1))=0
 If charManager(pChar(actor1))=pChar(actor2) Then charManager(pChar(actor1))=0
 If charFriend(pChar(actor2))=pChar(actor1) Then charFriend(pChar(actor2))=0
 If charManager(pChar(actor2))=pChar(actor1) Then charManager(pChar(actor2))=0
 pEnemy(actor1)=charEnemy(pChar(actor1))
 pEnemy(actor2)=charEnemy(pChar(actor2))
End Function

;BECOME FRIENDS
Function BecomeFriends()
 pHeel(actor2)=pHeel(actor1)
 charFriend(pChar(actor1))=pChar(actor2) 
 charFriend(pChar(actor2))=pChar(actor1) 
 charManager(pChar(actor1))=pChar(actor2) 
 charManager(pChar(actor2))=pChar(actor1) 
 If charEnemy(pChar(actor1))=pChar(actor2) Then charEnemy(pChar(actor1))=0
 If charEnemy(pChar(actor2))=pChar(actor1) Then charEnemy(pChar(actor2))=0
End Function

;HOMO-TURN? (like on like, tempting loyalty)
Function HomoTurn()
 If pHeel(actor1)=0 And pHeel(actor2)=0 And attPop(actor1)<attPop(actor2) Then pHeel(actor1)=1
 If pHeel(actor1)=1 And pHeel(actor2)=1 And attPop(actor1)<attPop(actor2) Then pHeel(actor2)=0
End Function