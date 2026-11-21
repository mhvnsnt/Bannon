;-----------------------------------------------------------------------------------------
;////////////////////////////////// WRESTLING MPIRE: PROMOS //////////////////////////////////
;-----------------------------------------------------------------------------------------

;OUTLINE
Function Outline(script$,x,y,r1,g1,b1,r2,g2,b2)
 Color r1,g1,b1
 Text x+1,y,script$,1,1
 Text x-1,y,script$,1,1
 Text x,y+1,script$,1,1
 Text x,y-1,script$,1,1
 Color r2,g2,b2
 Text x,y,script$,1,1
End Function

;OUTLINE STRAIGHT
Function OutlineStraight(script$,x,y,r1,g1,b1,r2,g2,b2)
 Color r1,g1,b1
 Text x+1,y,script$,0,1
 Text x-1,y,script$,0,1
 Text x,y+1,script$,0,1
 Text x,y-1,script$,0,1
 Color r2,g2,b2
 Text x,y,script$,0,1
End Function

;OUTLINE w/SHADOW
Function OutlineS(script$,x,y,r1,g1,b1,r2,g2,b2)
 Color r1,g1,b1
 Text x-1,y,script$,1,1
 Text x,y-1,script$,1,1
 Color 0,0,0
 Text x+2,y+2,script$,1,1
 Color r2,g2,b2
 Text x,y,script$,1,1
End Function

;OUTLINE STRAIGHT w/SHADOW
Function OutlineStraightS(script$,x,y,r1,g1,b1,r2,g2,b2)
 Color r1,g1,b1
 Text x-1,y,script$,0,1
 Text x,y-1,script$,0,1
 Color 0,0,0
 Text x+2,y+2,script$,0,1
 Color r2,g2,b2
 Text x,y,script$,0,1
End Function

;INITIATE MARQUE MESSAGE
Function Marque(cyc,topic,colour)
 marX#=900 : marY#=30 : marColour=colour
 If topic=1
  If matchTeams>0 Then affix$="team's total to "+tmFalls(pTeam(cyc))+" falls..." Else affix$="total to "+pFalls(cyc)+" falls..."
  If matchWinStyle=0 Then marScript$=pName$(cyc)+" has scored a DQ, bringing his "+affix$
  If matchWinStyle=1 Then marScript$=pName$(cyc)+" has scored a pinfall, bringing his "+affix$
  If matchWinStyle=2 Then marScript$=pName$(cyc)+" has scored a submission, bringing his "+affix$
 EndIf
 If topic=2 
  If matchWinStyle=0 Then marScript$=pName$(cyc)+" has taken the lead with a DQ..." 
  If matchWinStyle=1 Then marScript$=pName$(cyc)+" has taken the lead with a pinfall..." 
  If matchWinStyle=2 Then marScript$=pName$(cyc)+" has taken the lead with a submission..." 
 EndIf
 If topic=3 
  If matchWinStyle=0 Then marScript$=pName$(cyc)+" has been ELIMINATED by disqualification..."
  If matchWinStyle=1 Then marScript$=pName$(cyc)+" has been ELIMINATED by pinfall..."
  If matchWinStyle=2 Then marScript$=pName$(cyc)+" has been ELIMINATED by submission..."
  If matchWinStyle=3 Then marScript$=pName$(cyc)+" has been ELIMINATED by knock-out..."
  If matchWinStyle=4 Then marScript$=pName$(cyc)+" has been ELIMINATED by injury..."
  If matchWinStyle=5 Then marScript$=pName$(cyc)+" has been ELIMINATED by bloodshed..."
  If matchWinStyle=6 Then marScript$=pName$(cyc)+" has been ELIMINATED by ring-out..."
 EndIf
 If topic=4 Then marScript$=pName$(cyc)+" has entered the match..."
 If topic=10 Then marScript$="1 minute until the BLAST!"
 If topic=11 Then marScript$="5 minutes remaining..."
 If topic=12 Then marScript$="1 minute remaining!"
 If topic=20 Then marScript$="Your use of steroids has induced a mild heart attack!"
 If topic=21 Then marScript$="YOUR USE OF STEROIDS HAS INDUCED A MAJOR HEART ATTACK!!!"
 ;diagnostic!
 If topic=99 Then marScript$=pName$(cyc)+" had trouble focusing! Ended with "+pName$(pFoc(cyc))+"..."
End Function
 
;////////////////////////////// PROMOS /////////////////////////////////////////
Function Subtitles()
 SetFont font3
 If optRes=0 Then SetFont font1
 If optRes=1 Then SetFont font2
 r1=100 : g1=100 : b1=100
 r2=250 : g2=250 : b2=250
 x=rX#(400) : y=rY#(505) : s=rY#(32)
 promoCam=1
 For count=1 To 3
  pSpeaking(actor(count))=0
 Next
 ;Outline("This line is a test. Very much a test. In fact, nothing but a test!",400,y,r1,g1,b1,r2,g2,b2)
 ;***************************** 1. WHY D'YOU INTERFER?! **************************
 If matchPromo=1
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(2),actor(1),1)
   OutlineS("What the hell are you up to, "+pName$(actor(1))+"?!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("Who do you think you are, interfering in MY business?!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<950 And promoReact(1)=0 Then Pop(speaker,9,1) : promoReact(1)=1
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(2),actor(1),1)
   OutlineS("A guy that messes with my career is either mighty brave",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("or mighty STUPID! Which are you, boy?!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,8,1) : promoReact(2)=1
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(1),actor(2),0)
   OutlineS("Hey, i was just evening up the score! You've been throwing",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("your weight around a little too much for my liking...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,6,1) : promoReact(3)=1
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(2),actor(1),1)
   OutlineS("Yeah, i make people's lives a misery alright - and you've",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("just added yourself to the list!!! Watch your back...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(speaker,2,1) : promoReact(4)=1
  EndIf
 EndIf
 ;***************************** 2. GLAD I INTERFERED! **************************
 If matchPromo=2
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(2),actor(1),0)
   OutlineS("Ha, ha - i guess you're wondering why i interfered in",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("your match last week, huh "+pName$(actor(1))+"?",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<950 And promoReact(1)=0 Then Pop(speaker,2,1) : promoReact(1)=1
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(1),actor(2),1)
   OutlineS("No, no. Quite frankly, i don't care what you're up to...",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("All i care about is kicking your ass all over this arena!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,8,1) : promoReact(2)=1
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(2),actor(1),1)
   OutlineS("I bring a bit of class to your match by showing my face -",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("and THAT's the thanks i get?! You ungrateful animal...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,2,1) : promoReact(3)=1
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(2),actor(1),1)
   OutlineS("I guess i didn't make a good enough impression the first time?",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("Well, don't worry because i'm gonna make a BIG impact right now!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(speaker,7,1) : promoReact(4)=1
  EndIf
 EndIf
 ;********************************* 3. TEAM NEWCOMERS ***********************************
 If matchPromo=3
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(1),actor(2),0)
   OutlineS("Who the hell are you two losers?! Some sort of new",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("tag team in town that WE'RE supposed to fear?!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<950 And promoReact(1)=0 Then Pop(speaker,8,1) : promoReact(1)=1
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(2),actor(1),1)
   OutlineS("I'm "+pName$(speaker)+" and that's "+pName$(actor(3))+".",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("Yeah, we ARE the hottest tag team in town!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,2,1) : promoReact(2)=1
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(3),actor(1),1)
   OutlineS("And you SHOULD fear us! You don't know us?! Maybe",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("we'll put ourselves on the map by destroying YOU!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,7,1) : promoReact(3)=1
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(1),actor(3),-1)
   OutlineS("Oh, we'll make your names famous alright... When we're done",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("you'll gone down in history as the WORST team of all time!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(speaker,2,1) : promoReact(4)=1
  EndIf
 EndIf
 ;***************************** 4. THE BEGINNING **************************
 If matchPromo=4
  If promoTim>1125 And promoTim<1375
   PassTheMic(actor(2),actor(1),0)
   OutlineS("So... "+pName$(actor(1))+", you wanna be a wrestler huh?",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("Well, i hope you know it's not an easy business to be in...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(2),actor(1),1)
   OutlineS("Sure, the bigtime is glamorous - but this ain't the 'bigtime'.",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("Hell, you'll be lucky if you EVER see the bright lights!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(2),actor(1),0)
   OutlineS("I've got guys who've been wrestling here for YEARS without",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("a single contract offer. You've gotta realise that...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(2),actor(1),0)
   OutlineS("That said, we're here to put you on the right track. It'll",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("be tough - and you won't make a dime - but stick with it...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(1),actor(2),-1)
   OutlineS("OK, i respect how hard this business is. Enough of the horror",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("stories! Let me show you what i can do in the ring...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
 EndIf
 ;***************************** 5. HOSTILE WELCOME TO THE FED **************************
 If matchPromo=5
  If promoTim>850 And promoTim<1000
   PassTheMic(actor(1),0,-1)
   OutlineS("Finally, "+pName$(speaker)+" has come to...",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS(fedName$(fed)+"!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<910 And promoReact(1)=0 Then Pop(speaker,2,1) : promoReact(1)=1
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(2),actor(1),1)
   OutlineS("Whoa, whoa! It's MY job to introduce your sorry ass",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("to these fans! They're MY people - not yours...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,11,1) : promoReact(2)=1
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(2),actor(1),-1)
   OutlineS("After all, you're not gonna be here very long. This",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("company is too tough for a 3rd rate grappler like you!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,2,1) : promoReact(3)=1
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(2),actor(1),1)
   OutlineS("The bell's gonna ring, i'm gonna tear you up in a matter",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("of seconds - and that'll be the end of your sorry career...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(speaker,7,1) : promoReact(4)=1
  EndIf
 EndIf
 ;***************************** 6. NICE WELCOME TO THE FED **************************
 If matchPromo=6
  If promoTim>850 And promoTim<1050
   PassTheMic(actor(2),actor(1),0)
   OutlineS("Hi, "+pName$(actor(1))+". It's good to have you",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("here at "+fedName$(fed)+"...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<910 And promoReact(1)=0 Then Pop(speaker,10,1) : promoReact(1)=1
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(2),actor(1),0)
   OutlineS("We've all heard a lot about you. Sounds like you've",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("been causing quite a stir in this business?",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,11,1) : promoReact(2)=1
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(2),actor(1),-1)
   OutlineS("I'm honoured to be the one that kicks off your time",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("with us! Let's see what you're really made of...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,7,1) : promoReact(3)=1
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(1),actor(2),-1)
   OutlineS("Thanks, "+pName$(actor(2))+". It's good to be here.",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("I don't think you'll be so happy when i beat you though!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(speaker,2,1) : promoReact(4)=1
  EndIf
 EndIf
 ;***************************** 7. NOBODY WANTS YOU HERE **************************
 If matchPromo=7
  If promoTim>1400 And promoTim<1650
   PassTheMic(actor(2),actor(1),1)
   OutlineS("Why do you keep turning up here week after week?!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("NOBODY wants you here, "+pName$(actor(1))+"!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<1520 And promoReact(1)=0 Then Pop(speaker,6,1) : promoReact(1)=1
  EndIf
  If promoTim>1125 And promoTim<1375
   PassTheMic(actor(2),actor(1),1)
   OutlineS("You drag your carcass into this ring, stink the place up,",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("bore the crowd to tears - and then take home a cheque?!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<1220 And promoReact(2)=0 Then Pop(speaker,2,1) : promoReact(2)=1
  EndIf
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(2),actor(1),1)
   OutlineS("Losers like you shouldn't get ANY money! It should all go",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("to REAL wrestlers like me! Do everyone a favour and leave...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<950 And promoReact(3)=0 Then Pop(speaker,9,1) : promoReact(3)=1
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(1),actor(2),-1)
   OutlineS("What the hell are you talking about, "+pName$(actor(2))+"?!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("I 've got a legitimate contract like everybody else!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(4)=0 Then Pop(speaker,2,1) : promoReact(4)=1
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(1),actor(2),-1)
   OutlineS("I take it you're not happy with YOUR miserable career?!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("Whatever it is - don't take it out on me...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(5)=0 Then Pop(speaker,8,1) : promoReact(5)=1
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(1),actor(2),1)
   OutlineS("And as for 'boring the crowd'? Come over here and i'll",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("give them a massacre that they'll NEVER forget!!!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(6)=0 Then Pop(speaker,7,1) : promoReact(6)=1
  EndIf
 EndIf
 ;***************************** 8. INSULT CLOTHES **************************
 If matchPromo=8
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(2),actor(1),0)
   OutlineS("Yo, "+pName$(actor(1))+", what the hell are you wearing?!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("Ha, ha, ha! Seriously man, you look like crap!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<910 And promoReact(1)=0 Then Pop(speaker,8,1) : promoReact(1)=1
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(2),actor(1),0)
   OutlineS("I like to think i'm a trend-setter backstage...",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("Why didn't you come to ME for some advice, man?!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,11,1) : promoReact(2)=1
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(2),actor(1),-1)
   OutlineS("Oh... is it because cash is running a little low? Your lousy",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("career has driven you to dig clothes out of the garbage?!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,2,1) : promoReact(3)=1
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(1),actor(2),1)
   OutlineS("I'm glad you're taking such an interest in my costume,",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("because these BOOTS are gonna be in your face damn soon!!!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(speaker,7,1) : promoReact(4)=1
  EndIf
 EndIf
 ;***************************** 9. INSULT NAME **************************
 If matchPromo=9
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(2),actor(1),0)
   OutlineS(pName$(actor(1))+"?! What the hell kind of name is that?!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("Ha, ha, ha! Let me ask you something, kid...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<910 And promoReact(1)=0 Then Pop(speaker,8,1) : promoReact(1)=1
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(2),actor(1),0)
   OutlineS("D'you think i got where i am today with a STUPID name like",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS(pName$(actor(1))+"?! You've gotta respect yourself, son...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,9,1) : promoReact(2)=1
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(2),actor(1),1)
   OutlineS("But don't worry - it doesn't matter what YOUR name is...",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("After all, you're gonna be HISTORY after this match!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,2,1) : promoReact(3)=1
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(1),actor(2),1)
   OutlineS("Yeah, my name IS going down in 'history'... as the guy",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("that kicked your ass and tore the house down!!!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(speaker,7,1) : promoReact(4)=1
  EndIf
 EndIf
 ;***************************** 10. TRIBUTE **************************
 If matchPromo=10
  g=GetGender(fedRoster(9,fedSize(9)))
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(1),0,0)
   OutlineS("I'm sure you're all aware of "+charName$(fedRoster(9,fedSize(9)))+"'s death.",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("Well, tonight this entire show is a tribute to "+Him$(g)+"...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<910 And promoReact(1)=0 Then Pop(0,10,1) : promoReact(1)=1
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(1),0,0)
   OutlineS(charName$(fedRoster(9,fedSize(9)))+" was a great wrestler and, more",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("importantly, a great man. One that will be missed by us all...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(0,6,1) : promoReact(2)=1
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(1),0,0)
   OutlineS(He$(g)+" lived for "+Lower$(His$(g))+" family, by whom "+Lower$(He$(g))+" is survived. We",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("hope the money raised tonight gives them some consolation...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(0,10,1) : promoReact(3)=1
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(1),0,0)
   OutlineS("OK, enough talking. "+charName$(fedRoster(9,fedSize(9)))+" is sitting",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("up there waiting for a show! Let's give "+Him$(g)+" one...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(0,8,1) : promoReact(4)=1
  EndIf
 EndIf
 ;***************************** 11. CHARITY **************************
 If matchPromo=11
  If promoTim>1125 And promoTim<1375
   PassTheMic(actor(1),0,-1)
   OutlineS(pName$(actor(2))+" and I are out here tonight",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("for much more than a just another wrestling match...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<1250 And promoReact(1)=0 Then Pop(speaker,6,1) : promoReact(1)=1
  EndIf
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(2),0,0)
   OutlineS("Tonight's show is a special charity event that will raise",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("MILLIONS of dollars for good causes all over the world!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<920 And promoReact(2)=0 Then Pop(0,7,1) : promoReact(2)=1
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(1),0,0)
   OutlineS("All of you in attendance have already done your bit by",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("turning up, so give yourselves a round of applause!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(3)=0 Then Pop(0,10,1) : promoReact(3)=1
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(2),0,1)
   OutlineS("But everybody at home; you need to pick the phone",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("right now and pledge your donation on our hotline!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(4)=0 Then Pop(0,8,1) : promoReact(4)=1
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(1),actor(2),0)
   OutlineS("Enough talking, "+pName$(actor(2))+". Let's give",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("the world a match that's worthy of a BIG donation!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(5)=0 Then Pop(0,7,1) : promoReact(5)=1
  EndIf
 EndIf
 ;***************************** 12. INTER-PROMOTIONAL **************************
 If matchPromo=12
  If promoTim>1125 And promoTim<1375
   PassTheMic(actor(3),0,0)
   OutlineS("Ladies and gentlemen, welcome to this special contest",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("between "+fedName$(charFed(pChar(1)))+" & "+fedName$(charFed(pChar(2)))+"!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<1250 And promoReact(1)=0 Then Pop(0,7,1) : promoReact(1)=1
  EndIf
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(3),1,0)
   OutlineS("Let me first introduce "+fedName$(charFed(pChar(1)))+"'s",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("contestant... '"+pName$(1)+"'!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<950 And promoReact(2)=0 Then Pop(actor(1),2,1) : promoReact(2)=1
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(3),2,0)
   OutlineS("And representing "+fedName$(charFed(pChar(2)))+",",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("please welcome... '"+pName$(2)+"'!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(3)=0 Then Pop(actor(2),2,1) : promoReact(3)=1
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(3),0,0)
   OutlineS("Last but not least; my name is "+pName$(speaker),x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("and i will be the special guest referee for tonight...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(4)=0 Then Pop(0,6,1) : promoReact(4)=1
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(3),1,1)
   OutlineS("OK, let's get this thing underway! I know emotions are",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("running high tonight, but please make it a clean contest...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(5)=0 Then Pop(0,7,1) : promoReact(5)=1
  EndIf
 EndIf
 ;***************************** 13. FAREWELL **************************
 If matchPromo=13
  If promoTim>1675 And promoTim<1925
   PassTheMic(actor(1),0,0)
   OutlineS("If i can be serious for a minute, i've got an",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("important announcement to make about my future...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<1800 And promoReact(1)=0 Then Pop(speaker,5,1) : promoReact(1)=1
  EndIf
  If promoTim>1400 And promoTim<1650
   PassTheMic(actor(1),0,-1)
   OutlineS("You may have heard that my contract with",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS(fedName$(fed)+" expires next week...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<1560 And promoReact(2)=0 Then Pop(speaker,9,1) : promoReact(2)=1
  EndIf
  If promoTim>1125 And promoTim<1375
   PassTheMic(actor(1),0,-1)
   OutlineS("Well, that's true - so this could very well be",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("my last match here at "+fedName$(fed)+"...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<1250 And promoReact(3)=0 Then Pop(speaker,11,1) : promoReact(3)=1
  EndIf
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(1),0,-1)
   OutlineS("If "+charName$(fedBooker(fed))+" and myself can't figure",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("out a new contract next week then i won't be around...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<920 And promoReact(4)=0 Then Pop(speaker,3-pHeel(speaker),1) : promoReact(4)=1
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(1),0,1)
   OutlineS("In case that happens, i just wanted to let you all",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("know that i've truly enjoyed wrestling for you...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(5)=0 Then Pop(speaker,10,1) : promoReact(5)=1
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(1),0,0)
   OutlineS("I'll miss this great crowd - and i'll miss those",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("fantastic wrestlers backstage! I really will...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<430 And promoReact(6)=0 Then Pop(speaker,8,1) : promoReact(6)=1
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(1),actor(2),-1)
   OutlineS("But i'm not out of here yet! There's one final",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("ass to kick - so let's make it a memorable one!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(7)=0 Then Pop(speaker,7,1) : promoReact(7)=1
  EndIf
 EndIf
 ;***************************** 14. 3rd RATE REF **************************
 If matchPromo=14
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(2),actor(1),1)
   OutlineS("What the hell were you doing refereeing one of",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("MY matches?! You were clueless out there...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<910 And promoReact(1)=0 Then Pop(speaker,5,1) : promoReact(1)=1
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(2),actor(1),1)
   OutlineS("Every single one of your calls SUCKED - not least",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("when you raised that retard's hand instead of mine!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,8,1) : promoReact(2)=1
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(1),actor(2),1)
   OutlineS("Hey, i stepped in and called that match right down",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("the middle! Just accept that the better man won...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,2,1) : promoReact(3)=1
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(2),actor(1),1)
   OutlineS("SHUT UP! You're gonna pay for the damage you've done!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("All the referees in the world can't save you now...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(speaker,2,1) : promoReact(4)=1
  EndIf
 EndIf
 ;***************************** 15. CORRUPT REFEREE **************************
 If matchPromo=15
  If promoTim>1125 And promoTim<1375
   PassTheMic(actor(1),actor(2),1)
   OutlineS(pName$(actor(2))+"?! What the hell are you",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("doing in that referee uniform?! Get outta here...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<1220 And promoReact(1)=0 Then Pop(speaker,8,1) : promoReact(1)=1
  EndIf
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(2),actor(1),0)
   OutlineS("Hahaha! What, you didn't know i was booked to ref",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("this match?! I wouldn't miss it for the world...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<910 And promoReact(2)=0 Then Pop(speaker,8,1) : promoReact(2)=1
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(2),actor(1),0)
   OutlineS("What's wrong? Are you afraid my deep HATRED for",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("you is going to affect my judgement?! Hahaha...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(3)=0 Then Pop(speaker,2,1) : promoReact(3)=1
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(2),actor(1),1)
   OutlineS("I'm insulted! You think i can't put my feelings",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("aside and be professional about this match?!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(4)=0 Then Pop(speaker,11,1) : promoReact(4)=1
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(1),actor(2),1)
   OutlineS("Do what you want - but if you screw with me then",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("there'll be TWO people getting their asses kicked!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<150 And promoReact(5)=0 Then Pop(0,7,1) : promoReact(5)=1
  EndIf
 EndIf
 ;***************************** 16. MATCH SUMMARY **************************
 If matchPromo=16
  If matchTeams>0 Then format$="team" Else format$="wrestler"
  If promoTim>1600 And promoTim<1850
   PassTheMic(actor(3),1,-1)
   OutlineS("OK guys, let me run through the rules of this",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("match to make sure we're on the same page...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<1700 And promoReact(1)=0 Then Pop(speaker,9,1) : promoReact(1)=1
  EndIf
  If promoTim>1375 And promoTim<1575
   PassTheMic(actor(3),1,-1)
   If matchType=0 Then OutlineS("It's aimless, so NOBODY",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If matchType=1 Then OutlineS("The first "+format$+" to score a fall",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If matchType=2 Then OutlineS("The first "+format$+" to score 2 falls",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If matchType=3 Then OutlineS("The "+format$+" with the most falls",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If matchType=4 Then OutlineS("The LAST "+format$+" to score a fall",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If matchType=5 Then OutlineS("The last surviving "+format$,x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("will win this match...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoTim>1150 And promoTim<1350
   PassTheMic(actor(3),2,-1)
   If matchPins=0 Then OutlineS("Pins will NOT be counted...",x,(y+s)-(s/2),0,0,0,200,100,100)
   If matchPins=1 Then OutlineS("Pins WILL be counted...",x,(y+s)-(s/2),0,0,0,100,200,100)
   If matchSubs=0 Then OutlineS("Submissions will NOT be counted...",x,(y+s)+(s/2),0,0,0,200,100,100)
   If matchSubs=1 Then OutlineS("Submissions WILL be counted...",x,(y+s)+(s/2),0,0,0,100,200,100)
  EndIf
  If promoTim>925 And promoTim<1125
   PassTheMic(actor(3),2,-1)
   If matchKOs=0 Then OutlineS("Knock-outs will NOT be counted...",x,(y+s)-(s/2),0,0,0,200,100,100)
   If matchKOs=1 Then OutlineS("Knock-outs WILL be counted...",x,(y+s)-(s/2),0,0,0,100,200,100)
   If matchInjs=0 Then OutlineS("Injuries will NOT be counted...",x,(y+s)+(s/2),0,0,0,200,100,100)
   If matchInjs=1 Then OutlineS("Injuries WILL be counted...",x,(y+s)+(s/2),0,0,0,100,200,100)
  EndIf
  If promoTim>700 And promoTim<900
   PassTheMic(actor(3),2,-1)
   If matchBlood=0 Then OutlineS("Bleeding will NOT be counted...",x,(y+s)-(s/2),0,0,0,200,100,100)
   If matchBlood=1 Then OutlineS("Excessive bleeding WILL be counted...",x,(y+s)-(s/2),0,0,0,100,200,100)
   If matchOTT=0 Then OutlineS("Falls to the outside will NOT be counted...",x,(y+s)+(s/2),0,0,0,200,100,100)
   If matchOTT=1 Then OutlineS("Falls to the outside WILL be counted...",x,(y+s)+(s/2),0,0,0,100,200,100)
  EndIf
  If promoTim>475 And promoTim<675
   PassTheMic(actor(3),1,-1)
   If matchRules=0
    OutlineS("Falls count ANYWHERE in the arena, weapons ARE",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
    OutlineS("permitted, and there will be NO rope breaks!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   EndIf
   If matchRules=1
    OutlineS("Falls only count INSIDE the ring, weapons ARE",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
    OutlineS("permitted, but rope breaks WILL be enforced...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   EndIf
   If matchRules=2
    OutlineS("Falls only count INSIDE the ring, weapons will",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
    OutlineS("NOT be tolerated, and rope breaks WILL be enforced!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   EndIf
  EndIf
  If promoTim>250 And promoTim<450
   PassTheMic(actor(3),2,-1)
   OutlineS("In closing, i would like to remind you",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If matchTimeLim=0 Then OutlineS("that there is NO time limit...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If matchTimeLim>0 Then OutlineS("that there's a time limit of "+matchTimeLim+" minutes...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoTim>25 And promoTim<225
   PassTheMic(actor(3),1,-1)
   OutlineS("OK, are we all clear about those stipulations?",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("Good, now let's get this match underway!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<120 And promoReact(2)=0 Then Pop(0,7,1) : promoReact(2)=1
  EndIf
 EndIf
 ;***************************** 17. WORLD TITLE VOW **************************
 If matchPromo=17
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(3),actor(1),0)
   OutlineS("Ladies and gentlemen, please welcome your",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("World Champion... '"+pName$(actor(1))+"'!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<910 And promoReact(1)=0 Then Pop(actor(1),2,1) : promoReact(1)=1
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(2),actor(3),1)
   OutlineS("SHUT THE HELL UP! That son of a bitch ain't no",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("'champion'. I'M the king of "+fedName$(fed)+"!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,2,1) : promoReact(2)=1
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(2),actor(1),1)
   OutlineS("Take that smile of your face, "+pName$(actor(1))+"!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("Tonight, you're gonna kiss that belt goodbye...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,11,1) : promoReact(3)=1
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(1),actor(2),-1)
   OutlineS("Haha, this gold is staying right around MY waist.",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("But come here and i'll let YOU 'kiss it goodbye'!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(speaker,7,1) : promoReact(4)=1
  EndIf
 EndIf
 ;***************************** 18. INTER TITLE VOW **************************
 If matchPromo=18
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(3),actor(1),0)
   OutlineS("Ladies and gentlemen, please welcome your",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("Inter Champion... '"+pName$(actor(1))+"'!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<910 And promoReact(1)=0 Then Pop(actor(1),2,1) : promoReact(1)=1
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(2),actor(3),-1)
   OutlineS("Yeah, and now say hello to your FUTURE",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("Inter Champion: '"+pName$(speaker)+"'!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,2,1) : promoReact(2)=1
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(2),actor(1),1)
   OutlineS(pName$(actor(1))+", you don't deserve to",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("represent the up-and-coming talent here!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,9,1) : promoReact(3)=1
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(2),actor(1),1)
   OutlineS("I'M the hottest thing in "+fedName$(fed)+"!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("And i'm gonna show the whole world right now...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(speaker,7,1) : promoReact(4)=1
  EndIf
 EndIf
 ;***************************** 19. TAG TITLE VOW **************************
 If matchPromo=19
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(2),actor(1),1)
   OutlineS("Hey, "+pName$(1)+" and "+pName$(2)+",",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("get your talentless hands off OUR belts!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<910 And promoReact(1)=0 Then Pop(speaker,2,1) : promoReact(1)=1
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(3),actor(1),1)
   OutlineS("Everyone knows that me and "+pName$(actor(2))+" are",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("the REAL champions of "+fedName$(fed)+"!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,5,1) : promoReact(2)=1
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(1),actor(3),-1)
   OutlineS("Oh really? Well, unfortunately for you two losers,",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("actions speak louder than words in this business!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,7,1) : promoReact(3)=1
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(2),actor(1),1)
   OutlineS("We'll give you ACTION, alright! Come on,",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS(pName$(actor(3))+" - let's take those titles...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<170 And promoReact(4)=0 Then Pop(speaker,2,1) : promoReact(4)=1
  EndIf
 EndIf
 ;***************************** 20. WORLD TITLE BOAST **************************
 If matchPromo=20
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(2),actor(1),1)
   OutlineS("What makes you think you're good enough to",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("stand in the same ring as me, "+pName$(actor(1))+"?!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<910 And promoReact(1)=0 Then Pop(speaker,5,1) : promoReact(1)=1
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(2),actor(1),0)
   OutlineS("I'm the GREATEST "+fedName$(fed),x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("World Champion of all time!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,2,1) : promoReact(2)=1
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(2),actor(1),1)
   OutlineS("I've crushed all-comers - and YOU think",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("you've got what it takes to defeat me?!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,11,1) : promoReact(3)=1
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(2),actor(1),1)
   OutlineS("I'm sick of all you wannabe's! Ring that bell!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("I wanna make an example out of this one...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(speaker,2,1) : promoReact(4)=1
  EndIf
 EndIf
 ;***************************** 21. INTER TITLE BOAST **************************
 If matchPromo=21
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(2),actor(1),1)
   OutlineS("Haha, what's this? Another rookie loser for me",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("to tear up?! Let me tell you something, kid...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<910 And promoReact(1)=0 Then Pop(speaker,8,1) : promoReact(1)=1
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(2),actor(1),0)
   OutlineS("Being the Inter Champion is a great responsibility.",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("I represent the very BEST young talent in "+fedShort$(fed)+"...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,2,1) : promoReact(2)=1
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(2),actor(1),1)
   OutlineS("Do you seriously think that YOU are in",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("the same league as ME?! You're no champion...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,11,1) : promoReact(3)=1
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(1),actor(2),-1)
   OutlineS("Don't try to psyche ME out, "+pName$(actor(2))+"!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("I do my talking in the ring, so ring that bell...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(speaker,7,1) : promoReact(4)=1
  EndIf
 EndIf
 ;***************************** 22. TAG TITLE BOAST **************************
 If matchPromo=22
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(2),actor(3),-1)
   OutlineS("Being the Tag Champions isn't as glamorous as",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("people think, is it "+pName$(actor(3))+"?",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<910 And promoReact(1)=0 Then Pop(speaker,5,1) : promoReact(1)=1
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(2),actor(3),1)
   OutlineS("We're amongst the BEST in this company, yet",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("we always have to face the WORST opponents!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,2,1) : promoReact(2)=1
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(3),actor(1),1)
   OutlineS("Yeah, i'm sick of breathing the same air as",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("losers such as "+pName$(actor(1))+" and his little pal!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,8,1) : promoReact(3)=1
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(1),actor(3),1)
   OutlineS("Don't worry. When we're done knocking you out, you",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("won't be 'breathing' at all! Those titles are ours...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(speaker,7,1) : promoReact(4)=1
  EndIf
 EndIf
 ;***************************** 23. FRIENDSHIP **************************
 If matchPromo=23
  If promoTim>1125 And promoTim<1375
   PassTheMic(actor(2),actor(1),-1)
   OutlineS("Hey, "+pName$(actor(1))+", can you believe",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("we've been booked to wrestle each other?!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<1250 And promoReact(1)=0 Then Pop(speaker,11,1) : promoReact(1)=1
  EndIf
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(1),actor(2),-1)
   OutlineS("Yeah, things could get pretty damn awkward!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("But hey, let's just be professional about it...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<950 And promoReact(2)=0 Then Pop(speaker,6,1) : promoReact(2)=1
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(2),actor(1),1)
   OutlineS("Alright, but i hope you know that i can't",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("go easy on you just because you're a friend...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(3)=0 Then Pop(speaker,9,1) : promoReact(3)=1
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(2),actor(1),1)
   OutlineS("I need to win this match as much as any other -",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("and i'm gonna give it everything i've got...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(4)=0 Then Pop(speaker,2,1) : promoReact(4)=1
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(1),actor(2),0)
   OutlineS("Good, i wouldn't have it any other way!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("Ring the bell - and may the best man win...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(5)=0 Then Pop(speaker,7,1) : promoReact(5)=1
  EndIf
 EndIf
 ;***************************** 24. FRIEND FALL-OUT **************************
 If matchPromo=24
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(2),actor(1),1)
   OutlineS("Hey, i guess you must be some kind of bigshot",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("beating on my friend, "+charName$(charFriend(pChar(actor(2))))+"?!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<950 And promoReact(1)=0 Then Pop(speaker,9,1) : promoReact(1)=1
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(2),actor(1),1)
   OutlineS("Let's make one thing perfectly clear: when",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("you mess with my friends then you mess with ME!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,2,1) : promoReact(2)=1
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(2),actor(1),1)
   OutlineS("So come on, let's see how tough you are now!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("Where's the big man that took out my friend?!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,11,1) : promoReact(3)=1
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(1),actor(2),1)
   OutlineS(charName$(charFriend(pChar(actor(2))))+" got what was coming to him,",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("but don't worry - there's plenty to go around!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(speaker,7,1) : promoReact(4)=1
  EndIf
 EndIf
 ;***************************** 25. TURN FACE **************************
 If matchPromo=25
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(1),0,0)
   OutlineS("Listen up, everybody - there's something i need",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("to get off my chest before we go any further...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<950 And promoReact(1)=0 Then Pop(speaker,9,1) : promoReact(1)=1
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(1),0,0)
   OutlineS("I know i've been a jerk in recent times. I've",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("said and done some things that i'm not proud of...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,6,1) : promoReact(2)=1
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(1),0,0)
   OutlineS("But i want to turn over a new leaf - starting NOW!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("With your help i know i can be a better wrestler!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,2,1) : promoReact(3)=1
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(2),actor(1),1)
   OutlineS("Hey, are we done with the life-changing crap?!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("This isn't The MDickie Show! Let's FIGHT...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(speaker,2,1) : promoReact(4)=1
  EndIf
 EndIf
 ;***************************** 26. TURN HEEL **************************
 If matchPromo=26
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(1),0,1)
   OutlineS("If you screaming kids can be quiet for one",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("second, i've got something to say!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<950 And promoReact(1)=0 Then Pop(0,3,1) : promoReact(1)=1
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(1),0,1)
   OutlineS("I've pandered to you morons for too long - but",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("from now on i'm gonna do what i want, when i want!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,9,1) : promoReact(2)=1
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(1),0,1)
   OutlineS("SCREW THE FANS! What did you losers ever do",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("for me?! From now on i fight only for ME!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,11,1) : promoReact(3)=1
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(2),actor(1),0)
   OutlineS("Er... are you done? It's just that everybody in",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("this arena is waiting for me to kick your ass!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(speaker,7,1) : promoReact(4)=1
  EndIf
 EndIf
 ;***************************** 27. INJURY RETURN **************************
 If matchPromo=27
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(1),0,0)
   OutlineS("It's great to be back in "+fedName$(fed)+"!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("I'm over my injury and better than ever!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<950 And promoReact(1)=0 Then Pop(speaker,2,1) : promoReact(1)=1
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(2),actor(1),1)
   OutlineS("Hahaha! Do you think ANYBODY here actually",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("missed you or even cares that you're back?!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,2,1) : promoReact(2)=1
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(2),actor(1),1)
   OutlineS("I don't know what you're so excited about",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("anyway. Don't get too comfortable, kid...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,9,1) : promoReact(3)=1
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(2),actor(1),1)
   OutlineS("After all, in a few short minutes i'm gonna",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("send you right back to intensive care!!!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(speaker,7,1) : promoReact(4)=1
  EndIf
 EndIf
 ;***************************** 28. GUEST REFEREE **************************
 If matchPromo=28
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(1),1,1)
   OutlineS("It seems things have been getting a little",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("out of hand here at "+fedName$(fed)+"...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<950 And promoReact(1)=0 Then Pop(speaker,6,1) : promoReact(1)=1
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(1),2,1)
   OutlineS("Well not tonight - because "+charName$(fedBooker(fed))+" has",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("called me in especially to set things straight!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,11,1) : promoReact(2)=1
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(1),1,1)
   OutlineS("If you step out of line in MY ring, i'll kick",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("BOTH of your asses as if i'm in the damn match!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,7,1) : promoReact(3)=1
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(1),2,0)
   OutlineS("Are we all clear about that?! Alright then...",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("RING THE BELL! Let's get this thing underway...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(speaker,9,1) : promoReact(4)=1
  EndIf
 EndIf
 ;***************************** 29. BEER ENDORSEMENT **************************
 If matchPromo=29
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(1),0,0)
   OutlineS("Hello everybody. I'd like to talk to you today about",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("'Bullhorn Beer' - the world's leading beverage!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<950 And promoReact(1)=0 Then Pop(0,3,1) : promoReact(1)=1
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(1),0,0)
   OutlineS("Mmmmm.... Bullhorn Beer has that refreshing, crisp",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("taste that can't be beat! Just like me in the ring...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,9,1) : promoReact(2)=1
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(1),0,0)
   OutlineS("Bullhorn Beer gives me the strength and courage",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("to fight to the bitter end - like a raging BULL!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,11,1) : promoReact(3)=1
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(2),actor(1),1)
   OutlineS("You've obviously 'sold-out' - but so has this ARENA!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("And they all want me to kick your money-grabbin' ass...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(0,7,1) : promoReact(4)=1
  EndIf
 EndIf
 ;***************************** 30. SUCCESSFUL MARRIAGE **************************
 If matchPromo=30
  If promoTim>1250 And promoTim<1500
   PassTheMic(actor(3),0,0)
   OutlineS("We're here today to join "+pName$(1),x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("and "+pName$(2)+" in holy matrimony!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<1380 And promoReact(1)=0 Then Pop(0,7,1) : promoReact(1)=1
  EndIf
  If promoTim>975 And promoTim<1225
   PassTheMic(actor(3),actor(1),0)
   OutlineS(pName$(1)+", do you take "+pName$(2),x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("to be your loving wife in and out of the ring?",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<1140 And promoReact(2)=0 Then Pop(speaker,9,1) : promoReact(2)=1
  EndIf
  If promoTim>850 And promoTim<950
   PassTheMic(actor(1),actor(3),0)
   OutlineS("I do...",x,y+s,r1,g1,b1,r2,g2,b2)
   If promoTim<920 And promoReact(3)=0 Then Pop(0,2,1) : promoReact(3)=1
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(3),actor(2),0)
   OutlineS(pName$(2)+", do you take "+pName$(1),x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("to be your husband during injury and in health?",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<725 And promoReact(4)=0 Then Pop(speaker,9,1) : promoReact(4)=1
  EndIf
  If promoTim>450 And promoTim<550
   PassTheMic(actor(2),actor(3),0)
   OutlineS("I do...",x,y+s,r1,g1,b1,r2,g2,b2)
   If promoTim<525 And promoReact(5)=0 Then Pop(0,2,1) : promoReact(5)=1
  EndIf
  If promoTim>300 And promoTim<425
   PassTheMic(actor(3),actor(1),0)
   OutlineS("Then i now pronounce you husband and wife!",x,y+s,r1,g1,b1,r2,g2,b2)
   If promoTim<380 And promoReact(6)=0 Then Pop(speaker,10,1) : promoReact(6)=1
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(3),0,0)
   OutlineS("The happy couple will now express their love in",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("a wrestling match... You may KICK the bride!!!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<170 And promoReact(7)=0 Then Pop(0,7,1) : promoReact(7)=1
  EndIf
 EndIf
 ;********************************* 31. FORCED TEAM ***********************************
 If matchPromo=31
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(2),actor(1),1)
   OutlineS("I can't believe "+charName$(fedBooker(fed))+" lumbered",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("me with YOU as a Tag Team partner!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<950 And promoReact(1)=0 Then Pop(speaker,11,1) : promoReact(1)=1
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(1),actor(2),1)
   OutlineS("It's YOUR fault! If you weren't such a back-stabbing",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("pain in the ass, he never would have set this up...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,6,1) : promoReact(2)=1
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(2),actor(1),1)
   OutlineS("Just shut up and stay over there! I don't need any",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("help from YOU to win this match. Leave it all to me...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,2,1) : promoReact(3)=1
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(3),actor(2),-1)
   OutlineS("Hahaha, you guys are like a married couple! But don't",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("worry - we're gonna 'break you up' right now...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(speaker,8,1) : promoReact(4)=1
  EndIf
 EndIf
 ;********************************* 32. GUEST SPEAKER ***********************************
 If matchPromo=32
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(1),3,0)
   OutlineS("Hi kids, i'm "+pName$(speaker)+" - the",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("World Champion of "+fedName$(charFed(pChar(2)))+"!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(1),1,0)
   OutlineS("I'm sure you've studied my matches on TV - but",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("now you get to study me right here in person!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(1),4,0)
   OutlineS("I came all the way down here to wrestle with you",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("guys and teach you a few tricks of the trade...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(1),1,0)
   OutlineS("Don't worry - i won't go too hard on you!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("Just give me your best and let's see what happens...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
 EndIf
 ;********************************* 33. CONTENDERSHIP MATCH ***********************************
 If matchPromo=33
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(3),1,-1)
   OutlineS("No, you're not seeing things - you ARE in the",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("presence of your World Champion, '"+pName$(speaker)+"'!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<950 And promoReact(1)=0 Then Pop(speaker,11,1) : promoReact(1)=1
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(3),2,-1)
   OutlineS("I've done it all in this business - and, to be",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("perfectly honest, it's getting a little boring...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,5,1) : promoReact(2)=1
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(3),1,1)
   OutlineS("I'm sick and tired of single-handedly destroying",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("every jackass they send my way! I need a challenge...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,2,1) : promoReact(3)=1
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(3),2,-1)
   OutlineS("So tonight i'm gonna find myself a new contender...",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("The winner of this match will face ME next week!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(0,7,1) : promoReact(4)=1
  EndIf
 EndIf 
 ;********************************* 34. PLAY BY THE RULES ***********************************
 If matchPromo=34
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(2),actor(1),1)
   OutlineS("Let me tell you something, "+pName$(1)+"...",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("You're not a 'wrestler' - you're an ANIMAL!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<950 And promoReact(1)=0 Then Pop(speaker,9,1) : promoReact(1)=1
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(2),actor(1),1)
   OutlineS("You can only win matches when you're running around",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("with weapons and crashing through the furniture!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,2,1) : promoReact(2)=1
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(1),actor(2),1)
   OutlineS("Yeah, when i step into the ring it becomes a war",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("zone! I guess that's too much for you to handle...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,2,1) : promoReact(3)=1
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(2),actor(1),1)
   OutlineS("Well tonight's match is too much for YOU to handle!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("You haven't got the skill to play by these rules...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(speaker,7,1) : promoReact(4)=1
  EndIf
 EndIf
 ;********************************* 35. HARDCORE HEAVEN  ***********************************
 If matchPromo=35
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(2),actor(1),1)
   OutlineS("Hey, "+pName$(1)+", you're no fighter!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("The 'rules' in this place are keeping you alive!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<950 And promoReact(1)=0 Then Pop(speaker,9,1) : promoReact(1)=1
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(2),actor(1),1)
   OutlineS("You only ever win when the referee is looking",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("after you! You're like a little spoilt kid...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,2,1) : promoReact(2)=1
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(2),actor(1),1)
   OutlineS("Well NOTHING can save you tonight! We're gonna",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("fight 'no-holds-barred' like REAL men!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,2,1) : promoReact(3)=1
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(1),actor(2),1)
   OutlineS("Suits me fine! When it comes to wrestling, there's",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("not a stipulation around that can hold me down...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(speaker,7,1) : promoReact(4)=1
  EndIf
 EndIf 
 ;********************************* 36. HELL IN A CELL ***********************************
 If matchPromo=36
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(2),actor(1),1)
   OutlineS("Hey, "+pName$(1)+", everybody knows that",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("you're a coward! That's why i asked for this cage...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<950 And promoReact(1)=0 Then Pop(speaker,9,1) : promoReact(1)=1
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(2),actor(1),1)
   OutlineS("There'll be no running away tonight! It's just",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("me and you until i'm done beating your ass...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,2,1) : promoReact(2)=1
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(1),actor(2),-1)
   OutlineS("I'm the coward?! You're the one that needs tons",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("of STEEL to help him get the job done tonight!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,8,1) : promoReact(3)=1
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(2),actor(1),1)
   OutlineS("SHUT UP! The fact that i get to crush your face",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("against these walls is nothing but a 'bonus'...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(speaker,7,1) : promoReact(4)=1
  EndIf
 EndIf 
 ;********************************* 37. INSULT TALENT ***********************************
 If matchPromo=37
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(2),actor(1),0)
   OutlineS("Hey, "+pName$(1)+", it must be a tremendous",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("honour to find yourself in the same ring as ME?!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<950 And promoReact(1)=0 Then Pop(speaker,2,1) : promoReact(1)=1
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(2),actor(1),1)
   OutlineS("After all, i'm a LEGEND - whereas you're just",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("a retarded loser that makes up the numbers!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,2,1) : promoReact(2)=1
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(2),actor(1),1)
   OutlineS("The only reason you got offered a job here was",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("because "+charName$(fedBooker(fed))+" felt sorry for you!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,8,1) : promoReact(3)=1
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(2),actor(1),0)
   OutlineS("But now's your chance. I'm sure you're nervous,",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("so take a deep breath... and give it your best.",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(speaker,11,1) : promoReact(4)=1
  EndIf
 EndIf 
 ;********************************* 38. INSULT MOVES ***********************************
 If matchPromo=38
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(2),actor(1),0)
   OutlineS("Haha! Look out everybody - it's "+pName$(1)+";",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("the master of the '"+movName$(charMovX(pChar(1)))+"' move!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<950 And promoReact(1)=0 Then Pop(speaker,8,1) : promoReact(1)=1
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(2),actor(1),1)
   OutlineS("Do you seriously think that a pathetic move",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("like that worries an experienced pro like ME?!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,2,1) : promoReact(2)=1
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(1),actor(2),1)
   OutlineS("You should be worried - because when i hit the",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS(movName$(charMovX(pChar(1)))+" it's game over for you!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,11,1) : promoReact(3)=1
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(2),actor(1),1)
   OutlineS("Yeah, i'm real scared! I'll show you a REAL move...",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("When i hit the "+movName$(charMovX(pChar(speaker)))+", you'll be DEAD!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(speaker,7,1) : promoReact(4)=1
  EndIf
 EndIf 
 ;***************************** 39. ONLY JUST WON **************************
 If matchPromo=39
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(2),actor(1),1)
   OutlineS("You're a lucky son of a bitch, "+pName$(actor(1))+"!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("You only just scraped a victory from our match...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<950 And promoReact(1)=0 Then Pop(speaker,2,1) : promoReact(1)=1
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(2),actor(1),-1)
   OutlineS("When a match goes down to the wire like that,",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("everybody knows it could've gone either way...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,6,1) : promoReact(2)=1
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(2),actor(1),1)
   OutlineS("However, we both know that the LESSER man won!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("You could NEVER repeat that performance, kid...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,11,1) : promoReact(3)=1
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(1),actor(2),1)
   OutlineS("You wanna rematch? You've got it right here tonight!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("This time i won't leave you ANY room for excuses...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(speaker,7,1) : promoReact(4)=1
  EndIf
 EndIf
 ;***************************** 40. NEW MANAGER **************************
 If matchPromo=40
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(1),actor(2),-1)
   OutlineS("I'm pleased to announce that i will now be wrestling",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("under the watchful eye of "+charName$(charManager(pChar(1)))+"!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<950 And promoReact(1)=0 Then Pop(speaker,2,1) : promoReact(1)=1
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(1),actor(2),1)
   OutlineS("My rookie days are over! It's time to get serious,",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("and i can't imagine a better person to guide me...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,6,1) : promoReact(2)=1
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(1),actor(2),-1)
   OutlineS("The best wrestler in this company just got BETTER!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("With "+charName$(charManager(pChar(1)))+" by my side, i can't lose...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,11,1) : promoReact(3)=1
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(2),actor(1),1)
   OutlineS("Haha! Everybody knows that a 'manager' is the last",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("resort of a FAILING wrestler! This should be easy...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(speaker,7,1) : promoReact(4)=1
  EndIf
 EndIf
 ;********************************* 41. INTER CONTENDERSHIP ***********************************
 If matchPromo=41
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(3),1,-1)
   OutlineS("No, you're not seeing things - you ARE in the",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("presence of your Inter Champion, '"+pName$(speaker)+"'!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<950 And promoReact(1)=0 Then Pop(speaker,11,1) : promoReact(1)=1
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(3),2,1)
   OutlineS("Competition in this division is hard to find,",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("so i'm taking it into my own hands tonight!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,6,1) : promoReact(2)=1
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(3),1,-1)
   OutlineS("You guys have got a lot to learn, but i do see",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("a shred of potential in the matches i've seen...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,10,1) : promoReact(3)=1
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(3),2,-1)
   OutlineS("That's why i'm gonna give an Inter title shot to",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("whoever wins this match! May the best man win...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(0,7,1) : promoReact(4)=1
  EndIf
 EndIf 
 ;***************************** 42. GOOD RIDDENCE **************************
 If matchPromo=42
  If promoTim>1125 And promoTim<1375
   PassTheMic(actor(1),0,1)
   OutlineS("The few people in this arena that can actually read",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("newspapers will know that i may be leaving soon...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<1250 And promoReact(1)=0 Then Pop(0,11,1) : promoReact(1)=1
  EndIf
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(1),0,1)
   OutlineS("My contract with "+fedName$(fed)+" is almost up,",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("so "+charName$(fedBooker(fed))+" and i have things to discuss...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<975 And promoReact(2)=0 Then Pop(0,6,1) : promoReact(2)=1
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(1),0,1)
   OutlineS("As the only decent thing on the show, he will of",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("course beg me to stay - but i couldn't care less!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<700 And promoReact(3)=0 Then Pop(0,3,1) : promoReact(3)=1
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(1),0,1)
   OutlineS("If things don't work out, SCREW YOU! I'll just",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("take my talent elsewhere and entertain a new crowd...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(4)=0 Then Pop(0,9,1) : promoReact(4)=1
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(1),2,1)
   OutlineS("But until that times comes, i guess i'll have to",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("take my frustration out on this poor son of a bitch!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(5)=0 Then Pop(0,7,1) : promoReact(5)=1
  EndIf
 EndIf
 ;********************************* 43. FRIEND THEFT AUTO ***********************************
 If matchPromo=43
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(2),actor(1),1)
   OutlineS("Who the hell do you think you are, trying to",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("muscle in on MY relationships, "+pName$(actor(1))+"?!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<950 And promoReact(1)=0 Then Pop(speaker,6,1) : promoReact(1)=1
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(2),actor(1),1)
   OutlineS(charName$(charFriend(pChar(1)))+" was my friend long before",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("YOU came into the picture, you ignorant asshole!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,2,1) : promoReact(2)=1
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(2),actor(1),1)
   g=GetGender(charFriend(pChar(1)))
   OutlineS("I don't know what "+Lower$(He$(g))+" sees in you anyway! Just Last",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("week we were laughing at low pathetic you are...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,8,1) : promoReact(3)=1
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(1),actor(2),1)
   OutlineS(charName$(charFriend(pChar(1)))+" got with the winning team!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("I suggest you GET over it, before we PUSH you over it!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(0,7,1) : promoReact(4)=1
  EndIf
 EndIf
 ;********************************* 44. THREE'S A CROWD ***********************************
 If matchPromo=44
  g=GetGender(charFriend(pChar(1)))
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(2),actor(1),1)
   OutlineS(pName$(actor(1))+", what the hell are you doing",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("running around with that jerk, '"+charName$(charFriend(pChar(1)))+"'?!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<950 And promoReact(1)=0 Then Pop(speaker,6,1) : promoReact(1)=1
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(2),actor(1),1)
   OutlineS("I thought i was your best friend?! Can't you",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("see that "+Lower$(He$(g))+"'s taking advantage of you?!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,9,1) : promoReact(2)=1
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(1),actor(2),1)
   OutlineS("For God's sake, "+pName$(actor(2))+" - take it easy!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("You can't stop me from working with other people...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,8,1) : promoReact(3)=1
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(2),actor(1),1)
   OutlineS("Wanna bet?! Let's see how many 'friends' you've got",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("after i CRIPPLE you, you treacherous son of a bitch!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(0,7,1) : promoReact(4)=1
  EndIf
 EndIf
 ;********************************* 45. PAPER CHAMPION ***********************************
 If matchPromo=45
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(2),actor(1),1)
   OutlineS("Last week, i marched into the ring and destroyed",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS(pName$(actor(1))+" to become the World champion!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<950 And promoReact(1)=0 Then Pop(speaker,2,1) : promoReact(1)=1
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(2),actor(1),1)
   OutlineS("But apparently that's not enough for you people?!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("All week people have been saying i was 'lucky'?!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,11,1) : promoReact(2)=1
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(1),actor(2),1)
   OutlineS("Being a champion is about consistency, "+pName$(actor(2))+"!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("One lucky victory doesn't mean ANYTHING at this level...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,2,1) : promoReact(3)=1
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(2),actor(1),1)
   OutlineS("FINE! Have it your way! I'll tear through EVERYONE",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("as many times as it takes to get the respect i deserve!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(speaker,7,1) : promoReact(4)=1
  EndIf
 EndIf
 ;********************************* 46. TITLE STEALER ***********************************
 If matchPromo=46
  If promoTim>1125 And promoTim<1375
   PassTheMic(actor(2),actor(1),1)
   OutlineS("OK, "+pName$(actor(1))+", that's enough! Give",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("the World championship back to me right now!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<1250 And promoReact(1)=0 Then Pop(speaker,2,1) : promoReact(1)=1
  EndIf
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(2),actor(1),-1)
   OutlineS("Yes, you stole a victory and had your 15 minutes",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("of fame - but that's where it has to end...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<975 And promoReact(2)=0 Then Pop(speaker,11,1) : promoReact(2)=1
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(2),actor(1),1)
   OutlineS("You can't seriously expect to carry this company",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("through the months ahead?! That's MY job, kid!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<700 And promoReact(3)=0 Then Pop(speaker,6,1) : promoReact(3)=1
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(1),actor(2),1)
   OutlineS("It WAS your job, "+pName$(actor(2))+", but you",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("dropped the ball! There's a NEW king in town...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<425 And promoReact(4)=0 Then Pop(speaker,8,1) : promoReact(4)=1
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(2),actor(1),1)
   OutlineS("FINE! If you won't step down from the throne then",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("i'll just have to DRAG your sorry ass from it!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<170 And promoReact(5)=0 Then Pop(speaker,7,1) : promoReact(5)=1
  EndIf
 EndIf
End Function

;SWITCH SPEAKERS
Function PassTheMic(cyc,target,expression)
 camFoc=cyc : camType=promoCam
 speaker=cyc : pSpeaking(cyc)=1
 If target>0 Then pFoc(cyc)=target
 For count=1 To no_plays
  If pControl(count)=0 And count<>cyc And pTeam(count)<>pTeam(cyc) Then pFoc(count)=cyc 
 Next
 ;expression
 If expression=-1 Then pExpression(cyc)=pHeel(cyc) Else pExpression(cyc)=expression
 ;subtitle background
 If optSubtitles>0 Then Color 0,0,0 : Rect 0,rY#(480),1050,300,1
End Function

;MAKE ENEMIES
Function BecomeEnemies(char,v)
 charEnemy(char)=v
 charEnemy(v)=char
 If charFriend(char)=v Then charFriend(char)=0
 If charFriend(v)=char Then charFriend(v)=0
 If charManager(char)=v Then charManager(char)=0
 If charManager(v)=char Then charManager(v)=0
End Function

;MAKE FRIENDS
Function BecomeFriends(char,v)
 charFriend(char)=v
 charFriend(v)=char
 If charEnemy(char)=v Then charEnemy(char)=0
 If charEnemy(v)=char Then charEnemy(v)=0
End Function

;FORM A TEAM
Function BecomeTeam(char,v)
 BecomeFriends(char,v)
 charManager(char)=v
 charManager(v)=char
End Function

;DIVORCE EXISTING FRIENDSHIPS
Function DivorceFriends(char,v)
 ;lose existing friend
 randy=Rnd(0,1)
 If randy=0 And charFriend(char)>0 And gamAngle(slot,GetDate())=0 
  gamOpponent(slot,GetDate())=charFriend(char)  
  BecomeEnemies(char,charFriend(char))
  gamAngle(slot,GetDate())=44
 EndIf
 ;new friend has baggage
 randy=Rnd(0,1)
 If randy=0 And charFriend(v)>0 And gamAngle(slot,GetDate())=0  
  gamOpponent(slot,GetDate())=charFriend(v) 
  BecomeEnemies(char,charFriend(v))
  gamAngle(slot,GetDate())=43
 EndIf
End Function

;FACIAL EXPRESSIONS
Function FacialExpressions(cyc)
 ;mouth expressions
 If pSpeaking(cyc)=1
  randy=Rnd(0,2)
  If randy=0 Then pSpeak(cyc)=Rnd(-1,3)
  If pSpeak(cyc)<0 Then pSpeak(cyc)=0
  EntityTexture pLimb(cyc,1),tSpeak(pSpeak(cyc)),0,4
 EndIf
 If pSpeaking(cyc)=0 And pSpeak(cyc)>0 Then pSpeak(cyc)=0 : EntityTexture pLimb(cyc,1),tSpeak(0),0,4
 ;eye expressions
 If pSpeaking(cyc)=0 Then pExpression(cyc)=pHeel(cyc)
 EntityTexture pLimb(cyc,1),tHeel(pExpression(cyc)),0,5 
End Function