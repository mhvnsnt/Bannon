;-----------------------------------------------------------------------------------------
;////////////////////////////////// MDICKIE SHOW: PROMOS //////////////////////////////////
;-----------------------------------------------------------------------------------------

;TRIGGER LINES
Function Converse()
 ;run through lines 
 For count=1 To 4
  If promoDelay=0 And promoStage=count
   If count=1 Or count=3 Then actor=1 Else actor=2
   If played(count)=0
    chLine(count)=PlaySound(sLine(count)) : ChannelPitch chLine(count),pVoice(actor)
    promoTim=0 : promoDuration=RealTime(promoLineTim(promo,promoStage),pVoice(actor))
    camFoc=actor : camType=17 : played(count)=1
    pHeat(actor)=pHeat(actor)+Rnd(5,15)
   EndIf
   If actor=1 Then ChannelPan chLine(count),0.75
   If actor=2 Then ChannelPan chLine(count),-0.75
   promoTim=promoTim+1
   pSpeaking(actor)=1
   If promoStage=<2 Then pGesture(actor)=51 Else pGesture(actor)=52
   If ChannelPlaying(chLine(count))=0
    pSpeaking(actor)=0 : pSpeak(actor)=1 : pGesture(actor)=50
    If reacted(promoStage)=0 Then Pop(0,Rnd(5,6),0.5) : reacted(promoStage)=1
    promoStage=promoStage+1 : promoDelay=10
   EndIf
  EndIf
 Next
End Function

;CALCULATE ALTERED TIME
Function RealTime(timmer,voicer)
 value=0
 If voicer<22050
  freqDiff#=22050-voicer
  adder#=freqDiff#/(voicer/975.6)
  value=timmer+adder#
 EndIf  
 If voicer>22050
  freqDiff#=voicer-22050
  adder#=freqDiff#/(voicer/975.6)
  value=timmer-adder#
 EndIf  
 If voicer=22050 Then value=timmer
 Return value
End Function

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
 
;SUBTITLES
Function Subtitles()
 SetFont font3
 If optRes=0 Then SetFont font1
 If optRes=1 Then SetFont font2
 If optSubtitles=1 ;white
  r1=100 : g1=100 : b1=100
  r2=250 : g2=250 : b2=250
 EndIf
 If optSubtitles=2 ;orange
  r1=140 : g1=30 : b1=0
  r2=240 : g2=100 : b2=0
 EndIf
 If optSubtitles=3 ;blue
  r1=0 : g1=0 : b1=155
  r2=170 : g2=170 : b2=245
 EndIf
 x=rX#(400) : y=rY#(505) : s=rY#(32)
 c=optCensor : sub=optSubtitles
 ;Outline("This line is a test. Very much a test. In fact, nothing but a test!",400,y,r1,g1,b1,r2,g2,b2)
 ;////////////////////// 1. ROBBERY /////////////////////////////////////////////
 If promo=1 And promoDelay=0
  ;ConvA
  cutter=promoDuration/3
  If promoStage=1 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("The reason i'm on today's show is because i was ROYALLY SCREWED",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("by the police department. Earlier this week i was robbed - i was",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("robbed blind - and when i rang them up to report it they told me",x,y+(s*2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=1 And promoTim>cutter+10 And promoTim<cutter*2
   If sub>0 Then OutlineS("to shove it up my "+cenAss$(c)+"! Now, i wanna know what the world's",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("coming to. I'm not a laywer, i'm not a judge, i'm not a police",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("officer - but i'm pretty sure that the standard procedure when",x,y+(s*2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=1 And promoTim>(cutter*2)+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("a guy gets robbed is not to tell him 'shove it up his "+cenAss$(c)+"'!",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("And that's exactly what they did and i wanna know why. I wanna",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("know what the thinking is behind treating me so badly...",x,y+(s*2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(1)=0 Then Pop(0,5,0.5) : reacted(1)=1
  EndIf
  ;ConvB
  cutter=promoDuration/3
  If promoStage=2 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("You wanna know why we tret you so badly? Well, i tell you what:",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("everyone in the office wants to know how YOU dealt with the",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("situation so badly. You know, an inspector went round and she",x,y+(s*2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=2 And promoTim>cutter+10 And promoTim<cutter*2
   If sub>0 Then OutlineS("said she find you cowering in your bedroom, having "+Upper$(cenPiss$(c))+"ED",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("your pants, hiding under the bed! You know, that is not the",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("right way to deal with the situation either...",x,y+(s*2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=2 And promoTim>(cutter*2)+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("Is it too much to ask that you deal with",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("these situations yourself?!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(2)=0 Then Pop(0,3,0.5) : reacted(2)=1
  EndIf
  ;ConvC
  cutter=promoDuration/3
  If promoStage=3 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("Now look, come on, i did NOT "+cenPiss$(c)+" my pants!",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("That is a fallacy, that is a fabrication made up by the police",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("department to try and make me out to be the bad guy here...",x,y+(s*2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=3 And promoTim>cutter+10 And promoTim<cutter*2
   If sub>0 Then OutlineS("I DID stand up for myself - i 'stood' there and watched the son",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("of a "+cenBitch$(c)+" take my TV away! Well, let me tell you",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("something: as for standing up for myself, it's not my JOB",x,y+(s*2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=3 And promoTim>(cutter*2)+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("to stand up for myself. I don't pay my taxes to stand",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("up for myself - that's YOUR job...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(3)=0 Then Pop(0,10,0.5) : reacted(3)=1
  EndIf
  ;ConvD
  cutter=promoDuration/2
  If promoStage=4 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("Oh, it's not your job to stand up for yourself? Well you",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("better learn, you stupid son of a "+cenBitch$(c)+", you better",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("learn quick cos i'm gonna kick your "+cenAss$(c)+" right now!",x,y+(s*2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=4 And promoTim>cutter+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("And if you don't stand up for yourself THIS time... well",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("you're gonna "+cenPiss$(c)+" yourself again - but this time in",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("front of MILLIONS and MILLIONS of viewers!",x,y+(s*2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(4)=0 Then Pop(0,8,0.5) : reacted(4)=1
  EndIf
 EndIf
 ;////////////////////// 2. HORSE FUCKER /////////////////////////////////////////////
 If promo=2 And promoDelay=0
  ;ConvA
  cutter=promoDuration/2
  If promoStage=1 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("I'm sorry to say that the reason i'm on today's show is that my",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("husband is "+cenFuck$(c)+"ing a horse! We've got a horse back",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("on the ranch, called 'Peach Pip', and i found out that for the past",x,y+(s*2),r1,g1,b1,r2,g2,b2)
   If promoTim>cutter-5 And reacted(1)=0 Then Pop(0,9,0.25) : reacted(1)=1
  EndIf
  If promoStage=1 And promoTim>cutter+10 And promoTim<promoTim<promoDuration
   If sub>0 Then OutlineS("couple of years he's been having sexual relations with this horse...",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("Yep, i'm just as disgusted as everybody in the audience is! That's",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("why i brought him on the show today - to confront him about it...",x,y+(s*2),r1,g1,b1,r2,g2,b2)
  EndIf
  ;ConvB
  cutter=promoDuration/3
  If promoStage=2 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("Oh, that's just typical - '"+cenFuck$(c)+"ing' is a vulgar term",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("to describe the loving relationship i have with Peach Pip. You",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("talk about a beautiful horse - that's a dandy right there!",x,y+(s*2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=2 And promoTim>cutter+10 And promoTim<cutter*2
   If sub>0 Then OutlineS("In fact, so beautiful is she that i resent you calling her a",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("horse. She's a LADY - i want you to call her that. That's",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("exactly what she is to me... ",x,y+(s*2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=2 And promoTim>(cutter*2)+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("And on top of that, i especially don't like you using such",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("vulgar language to describe the LOVE i have for that animal...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(2)=0 Then Pop(0,8,0.5) : reacted(2)=1
  EndIf
  ;ConvC
  cutter=promoDuration/2
  If promoStage=3 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("Vulgar?! You're "+cenFuck$(c)+"ing a horse and it's ME that's",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("vulgar?! Jesus Christ, i really don't understand you no more. You",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("know, what really hurts is that you can't help but feel a little",x,y+(s*2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=3 And promoTim>cutter+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("bit rejected. You know, for 2 years your husband's been having",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("penetrative sex with a HORSE. And at some point, you gotta ask",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("yourself: what's that animal got that i don't???",x,y+(s*2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(3)=0 Then Pop(0,10,0.5) : reacted(3)=1
  EndIf
  ;ConvD
  cutter=promoDuration/3
  If promoStage=4 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("Come on, why does it have to be a competition? You know, i've",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("suggested a threesome on numerous occassions - and every time",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("i've been shot down like you wouldn't believe!",x,y+(s*2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=4 And promoTim>cutter+10 And promoTim<cutter*2
   If sub>0 Then OutlineS("That did not got down well at all and, well, i'm getting angry",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("now. I mean have i gotta choose between Peach Pip and YOU?!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=4 And promoTim>(cutter*2)+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("Well, Peach Pip might be the horse but YOU'RE",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("the one that's gonna get a whippin'!!!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(4)=0 Then Pop(0,5,0.5) : reacted(4)=1
  EndIf
 EndIf
 ;////////////////////// 3. HOMOPHOBIA /////////////////////////////////////////////
 If promo=3 And promoDelay=0
  ;ConvA
  cutter=promoDuration/2
  If promoStage=1 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("Hello, i'm on today's show because this young man next to me",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("tried to burn my house down! I should say that he did this",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("when he found out that i'm a practising homosexual, yes...",x,y+(s*2),r1,g1,b1,r2,g2,b2)
   If promoTim>cutter-5 And reacted(1)=0 Then Pop(0,5,0.5) : reacted(1)=1
  EndIf
  If promoStage=1 And promoTim>cutter+10 And promoTim<promoTim<promoDuration
   If sub>0 Then OutlineS("But that's no excuse, and the reason i brought him onto today's",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("show is to reform him - and try to turn him back into a nice",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("young gentleman like me!",x,y+(s*2),r1,g1,b1,r2,g2,b2)
  EndIf
  ;ConvB
  cutter=promoDuration/2
  If promoStage=2 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("Gentleman?! I might be a man, you stupid son of a "+cenBitch$(c)+", but",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("i sure as hell ain't GENTLE! Now, did i burn your house down?",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("You're damn right, and i'd do it again. You know why?",x,y+(s*2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=2 And promoTim>cutter+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("Cos you're a "+cenFuck$(c)+"ing "+cenFaggot$(c)+" - and there's",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("no place for "+cenFaggot$(c)+"s in MY neighbourhood!",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("And that's all i gotta say about that...",x,y+(s*2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(2)=0 Then Pop(0,3,0.5) : reacted(2)=1
  EndIf
  ;ConvC
  cutter=promoDuration/2
  If promoStage=3 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("Oh, come on! No, no, no - that's wrong, that's very wrong.",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("You see, violence doesn't solve anything. You should be more",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("open, more loving, more tolerant...",x,y+(s*2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=3 And promoTim>cutter+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("VIOLENCE DOESN'T SOLVE ANYTHING!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("I wish you'd appreciate that...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(3)=0 Then Pop(0,10,0.5) : reacted(3)=1
  EndIf
  ;ConvD
  cutter=promoDuration/3
  If promoStage=4 And promoTim>0 And promoTim<cutter
   If promoTim=200 Then Pop(cyc,8,0.5)
   If sub>0 Then OutlineS("'Violence doesn't solve anything'?! I'll think you'll find",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("you're on the wrong show, you stupid son of a "+cenBitch$(c)+"! If you",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("turn your queer little head round, take a nice long look at",x,y+(s*2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=4 And promoTim>cutter+10 And promoTim<cutter*2
   If sub>0 Then OutlineS("that video screen, you'll find that violence solves EVERYTHING",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("on this show! Now, did violence 'solve everything' when i burnt",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("your house down? Not quite - you're still here, you stupid",x,y+(s*2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=4 And promoTim>(cutter*2)+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("little "+cenFaggot$(c)+"! So now maybe i gotta burn your LIFE down...",x,y+s,r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(4)=0 Then Pop(0,3,0.5) : reacted(4)=1
  EndIf 
 EndIf
 ;////////////////////// 4. CLOSET GAY /////////////////////////////////////////////
 If promo=4 And promoDelay=0
  ;ConvA
  cutter=promoDuration/2
  If promoStage=1 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("Hi, it's me again. I simply had to come back on the show",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("because i've realised something very important. You see,",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("the last time we were here this guy lashed out at me:",x,y+(s*2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=1 And promoTim>cutter+10 And promoTim<promoTim<promoDuration
   If sub>0 Then OutlineS("because of SUPRESSED HOMOSEXUAL EMOTIONS in him!",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("You see, he didn't wanna 'kick' my "+cenAss$(c)+", he",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("wanted to KISS my "+cenAss$(c)+"!!!",x,y+(s*2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(1)=0 Then Pop(0,7,0.5) : reacted(1)=1
  EndIf
  ;ConvB
  cutter=promoDuration/2
  If promoStage=2 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("Kiss your "+cenAss$(c)+"?! I think you'll find there's only",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("one "+cenFaggot$(c)+" in this studio - and it sure as hell ain't ME!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=2 And promoTim>cutter+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("You see, my idea of a good time is sitting around drinking beer -",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("NOT mincing around like some sort of "+cenFaggot$(c)+"!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(2)=0 Then Pop(0,3,0.5) : reacted(2)=1
  EndIf
  ;ConvC
  cutter=promoDuration
  If promoStage=3 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("Yes, your idea of a good time is 'drinking beer' - with",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("all your big masculine friends, getting all drunk and",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("friendly... it's so SWEET!!!",x,y+(s*2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(3)=0 Then Pop(0,8,0.5) : reacted(3)=1
  EndIf
  ;ConvD
  cutter=promoDuration/2
  If promoStage=4 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("I can assure you there's nothing 'sweet' about what i do in my",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("spare time! Now you're pulling me up for male bonding?!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=4 And promoTim>cutter+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("I'll give you 'male bonding', you little "+cenBastard$(c)+"!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("How about if i bond my FIST to your "+cenFaggot$(c)+" face?!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(4)=0 Then Pop(0,5,0.5) : reacted(4)=1
  EndIf
 EndIf
 ;////////////////////// 5. GANGSTERS /////////////////////////////////////////////
 If promo=5 And promoDelay=0
  ;ConvA
  cutter=promoDuration/2
  If promoStage=1 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS(Upper$(cenFuck$(c))+" all this chat show "+cenShit$(c)+"! I came",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("on this show for one reason: to get my "+cenFuck$(c)+"ing money",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("back, you mother"+cenFuck$(c)+"er you!",x,y+(s*2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=1 And promoTim>cutter+10 And promoTim<promoTim<promoDuration
   If sub>0 Then OutlineS("This "+cenFuck$(c)+"ing thief stole my money - now you better",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("gimme it back right now, you mother"+cenFuck$(c)+"ing "+cenPrick$(c)+",",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("or i'll bury your "+cenAss$(c)+" right here, you Jew mother"+cenFuck$(c)+"er you!",x,y+(s*2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(1)=0 Then Pop(0,9,0.25) : reacted(1)=1
  EndIf
  ;ConvB
  cutter=promoDuration/2
  If promoStage=2 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("Oooohh! You blow your father with that mouth?! Listen,",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("i'm sorry, the money didn't "+cenFuck$(c)+"ing get there.",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("What do you want from me???",x,y+(s*2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=2 And promoTim>cutter+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("I sent it, it didn't reach its destination...",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("Jesus Christ, i'm still sick over it! But what",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("d'ya want me to do - suck your "+cenFuck$(c)+"ing "+cenDick$(c)+"?!",x,y+(s*2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(2)=0 Then Pop(0,8,0.5) : reacted(2)=1
  EndIf
  ;ConvC
  cutter=promoDuration/2
  If promoStage=3 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("You know damn well the "+cenFuck$(c)+"ing money didn't get",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("to me - you never DESPATCHED it, you mother"+cenFuck$(c)+"er you!",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("You greedy "+cenCock$(c)+"sucker you!",x,y+(s*2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=3 And promoTim>cutter+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("Now you better gimme my "+cenFuck$(c)+"ing money, you Jew",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("mother"+cenFuck$(c)+"er, or i'll "+cenFuck$(c)+"ing bury",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("you in front of these "+cenFuck$(c)+"ing people right here!",x,y+(s*2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(3)=0 Then Pop(0,7,0.5) : reacted(3)=1
  EndIf
  ;ConvD
  cutter=promoDuration/2
  If promoStage=4 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("Ooohh! Again with the language! Jesus Christ, you make me look",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("like the "+cenFuck$(c)+"ing Pope! It doesn't matter...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=4 And promoTim>cutter+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("You see, you ain't gettin' "+cenShit$(c)+". Now, you gonna",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("bark all day little doggy or are you actually gonna BITE?",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(4)=0 Then Pop(0,5,0.5) : reacted(4)=1
  EndIf 
 EndIf
 ;////////////////////// 6. GET A LIFE /////////////////////////////////////////////
 If promo=6 And promoDelay=0
  ;ConvA
  cutter=promoDuration/3
  If promoStage=1 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("I've brought by housemate on today's show cos he's a "+cenFuck$(c)+"ing",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("boring "+cenBastard$(c)+"! He never goes out - never goes out... and",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("he hasn't got a "+cenFuck$(c)+"ing life! He just sits around at home",x,y+(s*2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=1 And promoTim>cutter+10 And promoTim<cutter*2
   If sub>0 Then OutlineS("in his tweed slippers, lying around in all the money that he's",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("saved from not going out and not doing owt. He's just "+cenFuck$(c)+"ing",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("boring and i think he needs to get a life!",x,y+(s*2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=1 And promoTim>(cutter*2)+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("And that's why i brought him onto today's show: to show him",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("up for the "+cenFuck$(c)+"ing boring "+cenBastard$(c)+" that he is...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(1)=0 Then Pop(0,5,0.5) : reacted(1)=1
  EndIf
  ;ConvB
  cutter=promoDuration/2
  If promoStage=2 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("I don't WANT to go out! What's so good about 'going out'?!",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("You go out every night, you come home drunk and you make a",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("fool of yourself... What's so good about that?!",x,y+(s*2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=2 And promoTim>cutter+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("You're a "+cenFuck$(c)+"ing hypocrit! You say i haven't got a",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("life but you're wasting yours - you're ruining your own life",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("Anyway, i don't wear tweed slippers you lying "+cenBastard$(c)+"!",x,y+(s*2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(2)=0 Then Pop(0,8,0.5) : reacted(2)=1
  EndIf
  ;ConvC
  cutter=promoDuration/3
  If promoStage=3 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("No, you're a "+cenFuck$(c)+"ing boring "+cenBastard$(c)+"! You never",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("do anything interesting. You never go out, you never pull the",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("birds - you haven't got a "+cenFuck$(c)+"ing girlfriend...",x,y+(s*2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=3 And promoTim>cutter+10 And promoTim<cutter*2
   If sub>0 Then OutlineS("You never "+cenFuck$(c)+"ing get drunk, you never "+cenFuck$(c)+"ing",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("get into a fight... Alright, i'm a "+cenPiss$(c)+"head and i get",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS(cenFuck$(c)+"ing drunk all the time - and make a "+cenDick(c)+" of myself...",x,y+(s*2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=3 And promoTim>(cutter*2)+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("but at least i have fun. I have fun, and it's "+cenFuck$(c)+"ing",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("brilliant - but YOUR life is "+cenFuck$(c)+"ing "+cenShit$(c)+"!",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("I feel sorry for ya cos you never do anything interesting...",x,y+(s*2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(3)=0 Then Pop(0,3,0.5) : reacted(3)=1
  EndIf
  ;ConvD
  If promoStage=4 And promoTim>0 And promoTim<promoDuration
   If sub>0 Then OutlineS("`Never do anything interesting'?! Take an 'interest'",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("in THIS, you cheeky "+cenFuck$(c)+"ing idiot!!!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(4)=0 Then Pop(0,6,0.5) : reacted(4)=1
  EndIf
 EndIf
 ;////////////////////// 7. HIT & RUN FATHERS /////////////////////////////////////////////
 If promo=7 And promoDelay=0
  ;ConvA
  cutter=promoDuration/2
  If promoStage=1 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("The reason i'm on today's show is cos this mother"+cenFuck$(c)+"er",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("got me PREGNANT - and then ran away!!!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=1 And promoTim>cutter+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("He's a 'hit and run' mother"+cenFuck$(c)+"er and",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("i wanna bring him to justice today...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(1)=0 Then Pop(0,7,0.5) : reacted(1)=1
  EndIf
  ;ConvB
  cutter=promoDuration/2
  If promoStage=2 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS(Upper$(cenShit$(c))+"... How about being a woman and telling everybody",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("the TRUTH - that your a "+cenFuck$(c)+"ing HO! Tell the kid:",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=2 And promoTim>cutter+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("'Mamma was a ho, i was weekend "+cenPussy$(c)+", i had you to keep",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("a brother - it didn't work out - that's why he ain't here...'",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(2)=0 Then Pop(0,3,0.5) : reacted(2)=1
  EndIf
  ;ConvC
  cutter=promoDuration/2
  If promoStage=3 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("WHAT?! Brother, please! You think i wanted your shady-"+cenAss$(c)+" kid?!",x,y+s,r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=3 And promoTim>cutter+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("If you kept yo "+cenDick$(c)+" in yo pants,",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("none of this "+cenShit$(c)+" woulda happened!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-11 And reacted(3)=0 Then Pop(0,10,0.5) : reacted(3)=1
  EndIf
  ;ConvD
  cutter=promoDuration/2
  If promoStage=4 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("Yeah, you wanted my kid - "+cenBitch$(c)+"es ain't got no sense;",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("always tryin' to lock a brother down with a baby!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=4 And promoTim>cutter+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("Seems you don't know the meaning of the word 'contraception'...",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("Maybe i'll KNOCK some sense into you, "+cenBitch$(c)+"!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(4)=0 Then Pop(0,3,0.5) : reacted(4)=1
  EndIf
 EndIf
 ;////////////////////// 8. The kid is not my son! /////////////////////////////////////////////
 If promo=8 And promoDelay=0
  ;ConvA
  cutter=promoDuration/2
  If promoStage=1 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("Last year a baby was born and i was the happiest man in the",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("world... until a couple of weeks ago, when i found out that",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=1 And promoTim>cutter+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("my wife has been "+cenShag$(c)+"ging this gentlemen here! And now",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("i suspect that the baby isn't mine at all - it's his...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(1)=0 Then Pop(0,9,0.25) : reacted(1)=1
  EndIf
  ;ConvB
  If promoStage=2 And promoTim>0 And promoTim<promoDuration
   If sub>0 Then OutlineS("MY kid? Brother, please - your wife's a HO! Yeah, i had her",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("but so did EVERYBODY else! That kid could be anybody's...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(2)=0 Then Pop(0,3,0.5) : reacted(2)=1
  EndIf
  ;ConvC
  cutter=promoDuration/3
  If promoStage=3 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("It wouldn't surprise me if she's "+cenShag$(c)+"ged everybody",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("in the audience - but the baby's yours because it came",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=3 And promoTim>cutter+10 And promoTim<cutter*2
   If sub>0 Then OutlineS("out lovely and golden BROWN! At first, i thought it was",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("a miracle. I thought it was God's way of telling me that",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=3 And promoTim>(cutter*2)+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("i've got a special baby - but, in actuality, it was God's",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("way of telling me that the baby is somebody elses!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-11 And reacted(3)=0 Then Pop(0,8,0.5) : reacted(3)=1
  EndIf
  ;ConvD
  cutter=promoDuration/2
  If promoStage=4 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS(Upper$(cenShit$(c))+"... maybe the baby IS mine! Don't none of these "+cenBitch$(c)+"es",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("use contraception?! Damn. Alright, i've already given you",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=4 And promoTim>cutter+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("a BABY that you don't want, now i'm gonna give you an",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS(cenAss$(c)+"-whoopin' that you DEFINITELY don't want!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(4)=0 Then Pop(0,3,0.5) : reacted(4)=1
  EndIf
 EndIf
 ;////////////////////// 9. Politics /////////////////////////////////////////////
 If promo=9 And promoDelay=0
  ;ConvA
  cutter=promoDuration/2
  If promoStage=1 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("The reason i'm on today's show is cos i wanna go to war again.",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("Some place NEW, some place EXCITING! But he doesn't",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=1 And promoTim>cutter+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("wanna come with me this time - and i wanna know why. See, i",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("really enjoyified the last time we went to war - it was funny!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(1)=0 Then Pop(0,5,0.5) : reacted(1)=1
  EndIf
  ;ConvB
  cutter=promoDuration/2
  If promoStage=2 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("Er... you can't go to war on a whim! You've go to put a",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("lot of thought into it. You know, people die...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=2 And promoTim>cutter+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("Things get destroyed. It costs an awful lot - in terms of",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("both time and money... We can't go to war on a whim...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(2)=0 Then Pop(0,10,0.5) : reacted(2)=1
  EndIf
  ;ConvC
  cutter=promoDuration/4
  If promoStage=3 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("Oh, i see - it's like that is it? Well, you know what, you've",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("changed! When we first met you'd be up for anything - we",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=3 And promoTim>cutter+10 And promoTim<cutter*2
   If sub>0 Then OutlineS("used to have fun all the time! We used to play together all",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("the time. But now you're getting all boring - you're getting",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=3 And promoTim>(cutter*2)+10 And promoTim<cutter*3
   If sub>0 Then OutlineS("too far involved with the business. Well let me tell you",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("something... i'll make it real easy for ya...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=3 And promoTim>(cutter*3)+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("If you don't come to war WITH me, i'll go to war",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("AGAINST you - how do you like that?!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(3)=0 Then Pop(0,3,0.5) : reacted(3)=1
  EndIf
  ;ConvD
  cutter=promoDuration/2
  If promoStage=4 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("Yeah, well, er... How can you go to war with me?! You know,",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("i'm not a country! Oh, you mean you're going to beat me up?",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("Well, if that's what it has to be then so be it...",x,y+(s*2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=4 And promoTim>cutter+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("But you're going to be unpleasantly surprised to find that",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("i have 'weapons of mass destruction' of my own!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(4)=0 Then Pop(0,8,0.5) : reacted(4)=1
  EndIf
 EndIf
 ;////////////////////// 10. teaching /////////////////////////////////////////////
 If promo=10 And promoDelay=0
  ;ConvA
  cutter=promoDuration/2
  If promoStage=1 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("Hello, i'm a substitute teacher from Britain - over in America",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("at the moment - and well, everybody knows that the British",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("education system is the BEST IN THE WORLD...",x,y+(s*2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=1 And promoTim>cutter+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("And i'm trying to bring that over to the American students,",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("trying to enlighten them, but they won't have it! They've",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("all become so lazy and insolent - and it's disgusting...",x,y+(s*2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(1)=0 Then Pop(0,10,0.5) : reacted(1)=1
  EndIf
  ;ConvB
  cutter=promoDuration/2
  If promoStage=2 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("You know what, i don't really give a damn. You know...",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("I'm 16 years old - i don't care! I just wanna sit home",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("all day playing MDickie games...",x,y+(s*2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=2 And promoTim>cutter+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("I just got Federation Booker, i'm "+cenFuck$(c)+"ing ADDICTED",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("to it! I just wanna play that - you can shove your",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("homework up your "+cenAss$(c)+"! I don't give a damn...",x,y+(s*2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(2)=0 Then Pop(0,8,0.5) : reacted(2)=1
  EndIf
  ;ConvC
  cutter=promoDuration/3
  If promoStage=3 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("Well, i was saying, in Britain we have the best education",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("system in the world - and one of the BEAUTIES of that",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("system is a little something i call 'spanking'!",x,y+(s*2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=3 And promoTim>cutter+10 And promoTim<cutter*2
   If sub>0 Then OutlineS("It's when we take our hands to ungrateful students, to",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("insolent students... and teach them a lesson or two!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=3 And promoTim>(cutter*2)+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("And i'd be more than happy to give you a lesson, and",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("a preview of it, right here on The MDickie Show!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(3)=0 Then Pop(0,5,0.5) : reacted(3)=1
  EndIf
  ;ConvD
  cutter=promoDuration/3
  If promoStage=4 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("Oh, you're gonna kick MY "+cenAss$(c)+"?! I'd like to see you try,",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("old man! Why do you think we're here? We're here because i",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("kicked YOUR ass! In Math, last Tuesday, you spouting all",x,y+(s*2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=4 And promoTim>cutter+10 And promoTim<cutter*2
   If sub>0 Then OutlineS("this British bull"+cenShit$(c)+" again - and i kicked your "+cenAss$(c),x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("with that damn cane. I'm gonna do it again - i'm spoilt for",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=4 And promoTim>(cutter*2)+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("choice for weapons right here, old dude! I'm gonna your",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS(cenAss$(c)+" - just like on those wrestling TV shows...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(4)=0 Then Pop(0,9,0.25) : reacted(4)=1
  EndIf
 EndIf
 ;////////////////////// 11. Super Villain /////////////////////////////////////////////
 If promo=11 And promoDelay=0
  ;ConvA
  If promoStage=1 And promoTim>0 And promoTim<promoDuration
   If sub>0 Then OutlineS("Okay, what's going on? Why have you brought me out",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("here onto this television chat show?",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  ;ConvB
  cutter=promoDuration/2
  If promoStage=2 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("Ha ha... I brought you here to DIE, my friend! This is my",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("latest maniacal scheme - not only are you going to die",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=2 And promoTim>cutter+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("but your going to do it in front of the WHOLE WORLD!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("Are you scared?",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(2)=0 Then Pop(0,9,0.25) : reacted(2)=1
  EndIf
  ;ConvC
  cutter=promoDuration/2
  If promoStage=3 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("I'm shaken - not scared. It'll never work! What are you",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("gonna do, take down everybody in the audience as well?",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=3 And promoTim>cutter+10 And promoTim<cutter*2
   If sub>0 Then OutlineS("Even YOU are not capable of THAT...",x,y+s,r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(3)=0 Then Pop(0,6,0.5) : reacted(3)=1
  EndIf
  ;ConvD
  cutter=promoDuration/2
  If promoStage=4 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("Ho ho... Oh, i'm afraid i am quite, quite mad my friend.",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("I am capable of the most EXTREMELY irrational behaviour!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=4 And promoTim>cutter+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("And all that's left, it seems, is to PROVE IT...",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("in front of the WHOLE WORLD!!!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(4)=0 Then Pop(0,9,0.5) : reacted(4)=1
  EndIf
 EndIf
 ;////////////////////// 12. CHILD ABUSE /////////////////////////////////////////////
 If promo=12 And promoDelay=0
  ;ConvA
  cutter=promoDuration/4
  If promoStage=1 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("Hey yo, the reason i'm on today's show is that when i was little",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("- just a little kid - my father, he used to beat me up. All",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("the time, you know every day he'd whip me or punch me in",x,y+(s*2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=1 And promoTim>cutter+10 And promoTim<cutter*2
   If sub>0 Then OutlineS("the face... a couple of times he hit me with a BASEBALL BAT!",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("This is a real tough son of "+cenBitch$(c)+"! And you know, the",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("reason i talk like this... i ain't 'stupid' or nothing...",x,y+(s*2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=1 And promoTim>(cutter*2)+10 And promoTim<cutter*3
   If sub>0 Then OutlineS("He just broke my jaw so many times... you know, every other",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("week he'd break my face up! But, you know, the worst thing",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("about this is that for 10 years i've been keeping it a",x,y+(s*2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=1 And promoTim>(cutter*3)+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("secret - even my WIFE, she don't know nothing about this!",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("And that's why i brought him on the show today - to try",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("and make it public and get it over with, you know?",x,y+(s*2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(1)=0 Then Pop(0,5,0.5) : reacted(1)=1
  EndIf
  ;ConvB
  cutter=promoDuration/2
  If promoStage=2 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("I can't believe this! You know, i put a ROOF over your head.",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("I put FOOD on your table. I put CLOTHES on your back...",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("And this is the thanks i get, huh?!",x,y+(s*2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=2 And promoTim>cutter+10 And promoTim<promoTim<promoDuration
   If sub>0 Then OutlineS("You bring me on TV like some sort of "+cenAss$(c)+"hole, huh?!",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("Well let me tell you something: i OWN your life! I owned it",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("then and i own it now. You're an ungrateful little "+cenShit$(c)+"!",x,y+(s*2),r1,g1,b1,r2,g2,b2)
  EndIf
  ;ConvC
  cutter=promoDuration/3
  If promoStage=3 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("Yeah, you owned my life THEN - but you don't own it",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("NOW! You know what he says to me? He says 'you ain't",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("got no brains so you better work on your body'...",x,y+(s*2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=3 And promoTim>cutter+10 And promoTim<cutter*2
   If sub>0 Then OutlineS("Well be careful what you wish for, you might just get",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("it! That's exactly what i did - I worked on my body...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=3 And promoTim>(cutter*2)+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("I'm real great fighter, i'm a real strong guy now, and",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("there's no way you can push me around like you used to!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(3)=0 Then Pop(0,10,0.5) : reacted(3)=1
  EndIf
  ;ConvD
  cutter=promoDuration/2
  If promoStage=4 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("Ha! You know what, you're the same little pathetic",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS(Upper$(cenBastard$(c))+" that you were when you was a little "+cenBitch$(c),x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("kid! You're the same little RUNT that you always was!",x,y+(s*2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=4 And promoTim>cutter+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("And i'm gonna slap you as silly NOW as i always did",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("back then. But this time i'm gonna finish the job!",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("I'm gonna end your life once and for all!",x,y+(s*2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(4)=0 Then Pop(0,3,0.5) : reacted(4)=1
  EndIf
 EndIf
 ;////////////////////// 13. Fired! /////////////////////////////////////////////
 If promo=13 And promoDelay=0
  ;ConvA
  cutter=promoDuration/3
  If promoStage=1 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("I know you've been sat backstage, wondering exactly why",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("i've brought you onto today's show. Well let me put you",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=1 And promoTim>cutter+10 And promoTim<cutter*2
   If sub>0 Then OutlineS("out of your misery and reveal to the WHOLE WORLD",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("the reason i brought you on today's show...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=1 And promoTim>(cutter*2)+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("You see, i'll make it real easy for ya:",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("YOU'RE FIRED! You're fired, you little jack"+cenAss$(c)+"!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(1)=0 Then Pop(0,3,0.5) : reacted(1)=1
  EndIf
  ;ConvB
  cutter=promoDuration/3
  If promoStage=2 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("What?! I can't believe it - you brought me on the show to",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("say that?! All this morning you were smiles:",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=2 And promoTim>cutter+10 And promoTim<cutter*2
   If sub>0 Then OutlineS("'Hey, come on The MDickie Show - i've got something great to",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("tell ya, i've something great to share with the whole world...'",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=2 And promoTim>(cutter*2)+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("Turns out you're gonna let me go?! Well you're just a no-good,",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("two-faced, lying chicken "+cenShit$(c)+"! What's your problem?",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(2)=0 Then Pop(0,2,0.5) : reacted(2)=1
  EndIf
  ;ConvC
  cutter=promoDuration/4
  If promoStage=3 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("What's my problem?! I'll tell you my 'problem' - my problem",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("is that i found out that you've been fraternizing with the",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=3 And promoTim>cutter+10 And promoTim<cutter*2
   If sub>0 Then OutlineS("enemy. I found out that you've been making deals on the sly with",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("other companies - and, quite frankly, i don't appreciate it...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=3 And promoTim>(cutter*2)+10 And promoTim<cutter*3
   If sub>0 Then OutlineS("But my biggest problem is one of my star employees not doing",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("the right thing for the business that made him! Not doing",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=3 And promoTim>(cutter*3)+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("the right thing, quite frankly, for the employees and",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("the management that got him where he is today...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(3)=0 Then Pop(0,9,0.25) : reacted(3)=1
  EndIf
  ;ConvD
  cutter=promoDuration/5
  If promoStage=4 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("You're a cold, bitter piece of "+cenShit$(c)+" - you know that?!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("If you can't have me then nobody can - is that your deal?!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=4 And promoTim>cutter+10 And promoTim<cutter*2
   If sub>0 Then OutlineS("Well, i see you've brought me out on TV - hoping that i",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("wouldn't make a big deal, hoping that wouldn't make a scene.",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=4 And promoTim>(cutter*2)+10 And promoTim<cutter*3
   If sub>0 Then OutlineS("Well you chose the wrong show for that! You see,",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("The MDickie Show is all about 'making a scene'!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=4 And promoTim>(cutter*3)+10 And promoTim<cutter*4
   If sub>0 Then OutlineS("It's all about justice and getting what's coming to you.",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("That's exactly what's gonna happen right now...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=4 And promoTim>(cutter*4)+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("You wanna fight? I'll give you a fight... ",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("You wanna take my job, i'll take your LIFE!!!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(4)=0 Then Pop(0,6,0.5) : reacted(4)=1
  EndIf
 EndIf
 ;////////////////////// 14. Transvestite /////////////////////////////////////////////
 If promo=14 And promoDelay=0
  ;ConvA
  cutter=promoDuration/3
  If promoStage=1 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("I've brought what used to be my 'friend' on today's show",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("because he thinks he's a WOMAN! You know, he's really",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=1 And promoTim>cutter+10 And promoTim<cutter*2
   If sub>0 Then OutlineS("scaring me: he's mincing around like some sort of transvestite!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("At first i thought it was funny - i thought he was having",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=1 And promoTim>(cutter*2)+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("a laugh. But it turns out he's taking it real serious,",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("and that's kinda disturbing. And i want us to knock",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("some sense into him before it goes too far...",x,y+(s*2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(1)=0 Then Pop(0,5,0.5) : reacted(1)=1
  EndIf
  ;ConvB
  cutter=promoDuration/4
  If promoStage=2 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("'Think' i'm a woman? For all intents and purposes, i AM a",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("damn woman! I've had the operation - i've had my genetalia",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=2 And promoTim>cutter+10 And promoTim<cutter*2
   If sub>0 Then OutlineS("cut off! And in fact, all that remains - as you may have",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("noticed - is the voice. We need to get some hormone",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=2 And promoTim>(cutter*2)+10 And promoTim<cutter*3
   If sub>0 Then OutlineS("therapy to kinda not only develop the anatomy of a",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("woman but also the demeanour of a woman...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=2 And promoTim>(cutter*3)+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("And then the journey's complete, and i can't wait!",x,y+s,r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(2)=0 Then Pop(0,10,0.5) : reacted(2)=1
  EndIf
  ;ConvC
  cutter=promoDuration/3
  If promoStage=3 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("What?! You've had your 'ding dong' cut off as well?! Jesus",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("Christ, it's even worse than i thought! At first i thought",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=3 And promoTim>cutter+10 And promoTim<cutter*2
   If sub>0 Then OutlineS("you were just some sort of "+cenFaggot$(c)+" - mincing around in",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("your wife's underwear, getting off like a lot of us do!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=3 And promoTim>(cutter*2)+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("But it turns out you're a real sick "+cenBastard$(c)+"!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("A genuine piece of "+cenShit$(c)+"!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(3)=0 Then Pop(0,3,0.5) : reacted(3)=1
  EndIf
  ;ConvD
  cutter=promoDuration/4
  If promoStage=4 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("Where do you get off, calling me a 'sick "+cenBastard$(c)+"'?!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("Calling me a 'piece of "+cenShit$(c)+"'?!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=4 And promoTim>cutter+10 And promoTim<cutter*2
   If sub>0 Then OutlineS("That is disgraceful behaviour. You know, we used to be great",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("friends - great buddies - but if you're gonna treat me",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=4 And promoTim>(cutter*2)+10 And promoTim<cutter*3
   If sub>0 Then OutlineS("like this, i'm gonna have to kick your "+cenAss$(c)+"!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("And don't think i can't still do it...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=4 And promoTim>(cutter*3)+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("You know, i might have lost my BALLS - but i haven't lost",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("my BOTTLE! You're gonna get your "+cenAss$(c)+" whooped!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(4)=0 Then Pop(0,6,0.5) : reacted(4)=1
  EndIf
 EndIf
 ;////////////////////// 15. Machowoman /////////////////////////////////////////////
 If promo=15 And promoDelay=0
  ;ConvA
  cutter=promoDuration/2
  If promoStage=1 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("I don't really know why i'm on today's show.",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("I'm certainly not the one with the problem, no...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=1 And promoTim>cutter+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("So why don't you go ahead and ask this guy right",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("here just what his problem is...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(1)=0 Then Pop(0,6,0.35) : reacted(1)=1
  EndIf
  ;ConvB
  cutter=promoDuration/3
  If promoStage=2 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("You're not the one with the problem?! You used to be a",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("WOMAN, God damn it! You're meant to be my WIFE!!!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=2 And promoTim>cutter+10 And promoTim<cutter*2
   If sub>0 Then OutlineS("But all of a sudden you have this surgery - this 'hormone",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("therapy' - in some sort of sickening bid to become a man.",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=2 And promoTim>(cutter*2)+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("Well, i think it's fair to say you're not the woman i",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("married - and, quite frankly, i don't appreciate it!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(2)=0 Then Pop(0,8,0.5) : reacted(2)=1
  EndIf
  ;ConvC
  cutter=promoDuration/3
  If promoStage=3 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("Come on, you make it sound so seedy and unnatural!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("You see, God made a little bit of a mistake at conception.",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=3 And promoTim>cutter+10 And promoTim<cutter*2
   If sub>0 Then OutlineS("I was never MEANT to be a woman - and i was never HAPPY",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("as a woman! See, the only thing about this is that",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=3 And promoTim>(cutter*2)+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("you're a little bit intimidated because you're not the",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("ONLY one that wears the trousers in the house anymore!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(3)=0 Then Pop(0,10,0.5) : reacted(3)=1
  EndIf
  ;ConvD
  cutter=promoDuration/2
  If promoStage=4 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("Well, i never thought i'd say this to my WIFE...",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("but if you wanna ACT like a man then you'll",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=4 And promoTim>cutter+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("get SLAPPED like a man, God damn it!!!",x,y+s,r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(4)=0 Then Pop(0,3,0.5) : reacted(4)=1
  EndIf
 EndIf
 ;////////////////////// 16. STALKING /////////////////////////////////////////////
 If promo=16 And promoDelay=0
  ;ConvA
  cutter=promoDuration/3
  If promoStage=1 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("I'm sorry to say that the reason i'm on today's show is that",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("this man has been stalking me and my family. He follows us",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=1 And promoTim>cutter+10 And promoTim<cutter*2
   If sub>0 Then OutlineS("around persistently and we don't even know him!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("He's of no relation to any of us",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=1 And promoTim>(cutter*2)+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("And, quite frankly, it's becoming rather frightening",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("and i'd like to put an end to it tonight...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(1)=0 Then Pop(0,6,0.5) : reacted(1)=1
  EndIf
  ;ConvB
  If promoStage=2 And promoTim>0 And promoTim<promoDuration
   If sub>0 Then OutlineS("HA HA! Come on, buddy - we're FRIENDS!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("I just wanna hang out with ya...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(2)=0 Then Pop(0,8,0.5) : reacted(2)=1
  EndIf
  ;ConvC
  cutter=promoDuration/3
  If promoStage=3 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("Oh, for God's sake! Don't be fooled by this manic persona.",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("He's not playful, he's not friendly - he's vicious",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=3 And promoTim>cutter+10 And promoTim<cutter*2
   If sub>0 Then OutlineS("and unpredictable. And it goes without saying that he's",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("no friend of mine or my wife's! He's just a nuisance...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=3 And promoTim>(cutter*2)+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("He's a stalker, he's frightening, he's dangerous...",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("and i want him out of my life FOR GOOD!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(3)=0 Then Pop(0,10,0.5) : reacted(3)=1
  EndIf
  ;ConvD
  If promoStage=4 And promoTim>0 And promoTim<promoDuration
   If sub>0 Then OutlineS("HA HA! I can either be your BEST FRIEND or your WORST ENEMY.",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("You seem to prefer the latter - in which case you're going to DIE!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(4)=0 Then Pop(0,3,0.5) : reacted(4)=1
  EndIf
 EndIf
 ;////////////////////// 17. Descrimination /////////////////////////////////////////////
 If promo=17 And promoDelay=0
  ;ConvA
  cutter=promoDuration/2
  If promoStage=1 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("Hello, i'm here today because i applied for a job",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("with this man and he laughed at me!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=1 And promoTim>cutter+10 And promoTim<cutter*2
   If sub>0 Then OutlineS("He didn't give me the time of day and i think that's disgraceful...",x,y+s,r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(1)=0 Then Pop(0,5,0.5) : reacted(1)=1
  EndIf
  ;ConvB
  cutter=promoDuration/4
  If promoStage=2 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("Oh, hang on, right - before you get too sympathetic with him,",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("bear in mind i own a night club, right? I puts an advert",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=2 And promoTim>cutter+10 And promoTim<cutter*2
   If sub>0 Then OutlineS("in the paper for a new BOUNCER - and what should come through",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("the door but this little retard! I can't have him on the door",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=2 And promoTim>(cutter*2)+10 And promoTim<cutter*3
   If sub>0 Then OutlineS("of me club can i?! The punter's would have a right laugh!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("So i can't give you the job, mate...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=2 And promoTim>(cutter*3)+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("I'm sorry, but that's just the way it is.",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("You can't handle yourself...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(2)=0 Then Pop(0,3,0.5) : reacted(2)=1
  EndIf
  ;ConvC
  If promoStage=3 And promoTim>0 And promoTim<promoDuration
   If sub>0 Then OutlineS(Upper$(cenFuck$(c))+" YOU! I am a hard "+cenBastard$(c)+"!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("I may sound like a robot but i fight like a MAN!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(3)=0 Then Pop(0,10,0.5) : reacted(3)=1
  EndIf
  ;ConvD
  cutter=promoDuration/3
  If promoStage=4 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("Oh, come on - you're having a laugh ain't ya?!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("I don't reckon you could take me on, sunshine!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=4 And promoTim>cutter+10 And promoTim<cutter*2
   If sub>0 Then OutlineS("Alright, i'll make you a deal: if you can knock me",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("out right here now, i'll give you the job...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=4 And promoTim>(cutter*2)+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("But i don't reckon that's gonna happen, sunshine...",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("I'm gonna ruin what's left of your retarded little life!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(4)=0 Then Pop(0,3,0.5) : reacted(4)=1
  EndIf
 EndIf
 ;////////////////////// 18. Rise of the Robots /////////////////////////////////////////////
 If promo=18 And promoDelay=0
  ;ConvA
  cutter=promoDuration/4
  If promoStage=1 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("Oh, you're gonna love this! Right, the reason i'm on today's",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("show is that i think my neighbour - one of my neighbours -",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=1 And promoTim>cutter+10 And promoTim<cutter*2
   If sub>0 Then OutlineS("is some sort of ROBOT! You know, i go to bed at night and",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("all i can hear is the clanging of metal - and this stupid",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=1 And promoTim>(cutter*2)+10 And promoTim<cutter*3
   If sub>0 Then OutlineS("robotic voice! It's really scaring me - it sounds like he's",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("planning some sort of 'robot uprising'. It's like he's",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=1 And promoTim>(cutter*3)+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("trying to take over the world! And i brought him on",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("today's show to find out exactly what he's up to...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(1)=0 Then Pop(0,5,0.5) : reacted(1)=1
  EndIf
  ;ConvB
  If promoStage=2 And promoTim>0 And promoTim<promoDuration
   If sub>0 Then OutlineS("What the "+cenFuck$(c)+" are you talking about?! I am not up to anything!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("I am not a ROBOT! I am just a cripple with a voice box...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(2)=0 Then Pop(0,8,0.5) : reacted(2)=1
  EndIf
  ;ConvC
  cutter=promoDuration/4
  If promoStage=3 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("Oh, that's what they all say! They all put on this harmless,",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("pathetic front - hoping that we won't take 'em seriously...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=3 And promoTim>cutter+10 And promoTim<cutter*2
   If sub>0 Then OutlineS("But if you ask me, behind closed doors they're plotting something",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("quite NASTY! Him and his robot friends - God only knows what",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=3 And promoTim>(cutter*2)+10 And promoTim<cutter*3
   If sub>0 Then OutlineS("they're planning! They might even take over the world one day",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("- and we're sitting here with our thumbs up our "+cenAss$(c)+"es!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=3 And promoTim>(cutter*3)+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("But if you ask me, i think we SHOULD take 'em serious and we",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("should beat 'em up serious - destroy 'em while we got the chance!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(3)=0 Then Pop(0,3,0.5) : reacted(3)=1
  EndIf
  ;ConvD
  cutter=promoDuration/2
  If promoStage=4 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("You are "+cenFuck$(c)+"ing crazy! I cannot believe my ears!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS(Upper$(cenFuck$(c))+" YOU, anyway...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=4 And promoTim>cutter+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("I would like to see you try to 'destroy' me!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("I will kick your stupid "+cenAss$(c)+"...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(4)=0 Then Pop(0,2,0.5) : reacted(4)=1
  EndIf
 EndIf
 ;////////////////////// 19. computer love /////////////////////////////////////////////
 If promo=19 And promoDelay=0
  ;ConvA
  cutter=promoDuration/4
  If promoStage=1 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("Hey yo, you know i've been on the show before - you know i get",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("MY "+cenPussy$(c)+"! But this guy here, he takes the biscuit...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=1 And promoTim>cutter+10 And promoTim<cutter*2
   If sub>0 Then OutlineS("Man, he be knockin' "+cenPussy$(c)+" left, right, and centre!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("He be gettin' it ALL NIGHT LONG! And you know what,",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=1 And promoTim>(cutter*2)+10 And promoTim<cutter*3
   If sub>0 Then OutlineS("i don't appreciate it - because when he be all at those",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS(cenBitch$(c)+"es, he be at MY "+cenBitch$(c)+"es too!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=1 And promoTim>(cutter*3)+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("He all over my ho's, and i wanna know what his game is...",x,y+s,r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(1)=0 Then Pop(0,5,0.5) : reacted(1)=1
  EndIf
  ;ConvB
  cutter=promoDuration/2
  If promoStage=2 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("Damn right, i get my "+cenPussy$(c)+"! The ladies love me.",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("Especially YOUR ladies - they're the best...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=2 And promoTim>cutter+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("I especially liked "+cenFuck$(c)+"ing your fat mamma!",x,y+s,r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(2)=0 Then Pop(0,7,0.5) : reacted(2)=1
  EndIf
  ;ConvC
  cutter=promoDuration/2
  If promoStage=3 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("Brother, please! None of those "+cenBitch$(c)+"es LOVE you!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("They only after 2 things: 1) Your science-ass MONEY...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=3 And promoTim>cutter+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("and 2) That 'go-go-gadget' "+cenDick$(c)+" that you",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("ROBOTS always got in yo pants!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(3)=0 Then Pop(0,3,0.5) : reacted(3)=1
  EndIf
  ;ConvD
  cutter=promoDuration/2
  If promoStage=4 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("You JEALOUS "+cenCock$(c)+" sucker! I would like to",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("see you stop me from hitting your "+cenBitch$(c)+"es!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=4 And promoTim>cutter+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("I will knock you out with the 'go-go-gadget'",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS(cenDick(c)+" that they love so much!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(4)=0 Then Pop(0,2,0.5) : reacted(4)=1
  EndIf
 EndIf
 ;////////////////////// 20. UFO's Uncovered /////////////////////////////////////////////
 If promo=20 And promoDelay=0
  ;ConvA
  cutter=promoDuration/4
  If promoStage=1 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("HELP! The U.S. government are holding me against my will!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("I was hoping to take my family to see Mars, but the kids",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=1 And promoTim>cutter+10 And promoTim<cutter*2
   If sub>0 Then OutlineS("insisted on a little detour to check out what Earth is like!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("When the humans found us, we were dragged to a secret laboratory...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=1 And promoTim>(cutter*2)+10 And promoTim<cutter*3
   If sub>0 Then OutlineS("The clumsy "+cenBastard$(c)+"s killed my family whilst running tests on us!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("I'm next - that's why i ran away to this TV studio!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=1 And promoTim>(cutter*3)+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("Last time i come to this "+cenFuck$(c)+"ing planet...",x,y+s,r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(1)=0 Then Pop(0,5,0.5) : reacted(1)=1
  EndIf
  ;ConvB
  cutter=promoDuration/2
  If promoStage=2 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("Oh, what are you doing?! You're meant to be hiding behind",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("closed doors! What did we say would happen if you got out",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=2 And promoTim>cutter+10 And promoTim<cutter*2
   If sub>0 Then OutlineS("into the public domain? You'd cause a world-wide panic;",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("and that's exactly what you've done! Look at the crowd...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=2 And promoTim>(cutter*2)+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("They're all scared, they're terrified - and so am i...",x,y+s,r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(2)=0 Then Pop(0,9,0.25) : reacted(2)=1
  EndIf
  ;ConvC
  cutter=promoDuration/2
  If promoStage=3 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("I couldn't bare another day of their torture!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("They've been sticking probes up my "+cenAss$(c)+" all week!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=3 And promoTim>cutter+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("Now it's MY turn! This humanoid "+cenBastard$(c)+" is gonna",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("get a taste of what torture is like on MY planet...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(3)=0 Then Pop(0,5,0.5) : reacted(3)=1
  EndIf
  ;ConvD
  cutter=promoDuration/2
  If promoStage=4 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("Didn't we warn you what would happen if you ran away?!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("Didn't we warn you what we'd do if we found you out in public?!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=4 And promoTim>cutter+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("We said we'd kill you and we weren't lying! Hell, i've sent my",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("own people to death - think i'm gonna hesitate to kill YOU?!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(4)=0 Then Pop(0,3,0.5) : reacted(4)=1
  EndIf
 EndIf
 ;////////////////////// 21. Public Proposal /////////////////////////////////////////////
 If promo=21 And promoDelay=0
  ;ConvA
  cutter=promoDuration/2
  If promoStage=1 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("I must say i'm tremendously excited by all this! You see,",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("i love this woman. I love with all my heart, and all my",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=1 And promoTim>cutter+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("soul, and all my... you know. In fact, i love her like a",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("fat kid loves cake! So here goes: WILL YOU MARRY ME?",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(1)=0 Then Pop(0,7,0.5) : reacted(1)=1
  EndIf
  ;ConvB
  cutter=promoDuration/2
  If promoStage=2 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("Ooh, i'm flattered that you love me... like a",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("'fat kid loves cake'... that's BEAUTIFUL!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=2 And promoTim>cutter+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("But i can't marry YOU - i'm sorry, i don't love you...",x,y+s,r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(2)=0 Then Pop(0,9,0.35) : reacted(2)=1
  EndIf
  ;ConvC
  cutter=promoDuration/3
  If promoStage=3 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("Well, it's actually very rude of you to say that. I've brought",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("you out on national television - the least you could do is",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=3 And promoTim>cutter+10 And promoTim<cutter*2
   If sub>0 Then OutlineS("humour me! But it doesn't matter. You see, i don't love you",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("anymore - that ship has sailed! In fact, i don't even like you...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=3 And promoTim>(cutter*2)+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("I'd even go so far as to say i HATE you...",x,y+s,r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(3)=0 Then Pop(0,3,0.5) : reacted(3)=1
  EndIf
  ;ConvD
  cutter=promoDuration/2
  If promoStage=4 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("Oh my God, i'm sorry! I didn't realise it meant that much",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("to you. But since it does, i will take that ring afterall...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=4 And promoTim>cutter+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("And i'll shove it up your "+Upper$(cenAss$(c))+", you freaky LOSER!",x,y+s,r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(4)=0 Then Pop(0,10,0.5) : reacted(4)=1
  EndIf
 EndIf
 ;////////////////////// 22. Desperate Brides /////////////////////////////////////////////
 If promo=22 And promoDelay=0
  ;ConvA
  If promoStage=1 And promoTim>0 ;And promoTim<promoDuration
   If sub>0 Then OutlineS("Er, hi, I don't really know why i'm here! Why am i on a show",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("about 'marriages'? Are my parents splitting up or something?!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(1)=0 Then Pop(0,8,0.5) : reacted(1)=1
  EndIf
  ;ConvB
  cutter=promoDuration/2
  If promoStage=2 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("NO! Don't worry, I brought you here. I know this isn't normally",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("the woman's place - and i know we've only been going out for a",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=2 And promoTim>cutter+10 ;And promoTim<promoDuration
   If sub>0 Then OutlineS("little while - but this is the 21st century, and i brought",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("you here to ask you: WILL YOU MARRY ME???",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(2)=0 Then Pop(0,7,0.5) : reacted(2)=1
  EndIf
  ;ConvC
  cutter=promoDuration/2
  If promoStage=3 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("'Marry me'?! We've only been going out for a couple of WEEKS!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("I've got a bottle of MILK in my fridge that i've had a longer",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=3 And promoTim>cutter+10 ;And promoTim<promoDuration
   If sub>0 Then OutlineS("relationship with! Er, i'm not gonna marry YOU...",x,y+s,r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(3)=0 Then Pop(0,8,0.5) : reacted(3)=1
  EndIf
  ;ConvD
  cutter=promoDuration/2
  If promoStage=4 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("Well, i wasn't prepared for THAT! If you don't wanna marry me",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("then SCREW YOU! Right? If i can't have you, NOBODY can...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=4 And promoTim>cutter+10 ;And promoTim<promoDuration
   If sub>0 Then OutlineS("I'll teach you what 'til death do us part' REALLY MEANS!!!",x,y+s,r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(4)=0 Then Pop(0,3,0.5) : reacted(4)=1
  EndIf
 EndIf
 ;////////////////////// 23. THUG LIFE /////////////////////////////////////////////
 If promo=23 And promoDelay=0
  ;ConvA
  cutter=promoDuration/4
  If promoStage=1 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("Hey yo, me and my man here, we from the Projects - we ain't got",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS(Upper$(cenShit$(c))+"! But you know, there's 2 ways to deal with that",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=1 And promoTim>cutter+10 And promoTim<cutter*2
   If sub>0 Then OutlineS("situation. You either take it on the chest like a man, or you kinda",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("take the easy way out - and you all slingin' the crack rock, and",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=1 And promoTim>(cutter*2)+10 And promoTim<cutter*3
   If sub>0 Then OutlineS("robbin' mother"+cenFuck$(c)+"ers, snatching chains 'n' "+cenShit$(c)+"...",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("And that's what my man be doing - and i think he better than that.",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=1 And promoTim>(cutter*3)+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("You know, man, that ain't nothin' but trouble!",x,y+s,r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(1)=0 Then Pop(0,6,0.5) : reacted(1)=1
  EndIf
  ;ConvB
  cutter=promoDuration/3
  If promoStage=2 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("Mother"+cenFuck$(c)+"er, please! You said yourself there ain't "+cenShit$(c)+" else!",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("Man, you either slingin' crack rock or you got a wicked jumpshot.",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("Mother"+cenFuck$(c)+"er, i ain't got neither! Now, "+cenShit$(c)+"...",x,y+(s*2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=2 And promoTim>cutter+10 And promoTim<cutter*2
   If sub>0 Then OutlineS("You're dissin' me cos i'm tryin' to make a living?! Mother"+cenFuck$(c)+"er, is you",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("dead broke?! Is you dead broke?! I ain't got "+cenShit$(c)+"! I ain't got "+cenShit$(c)+",",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("man, that's why i be out there - you know - snatchin' chains...",x,y+(s*2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=2 And promoTim>(cutter*2)+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("If i see a mother"+cenFuck$(c)+"er with chains, i'm gonna rob a mother"+cenFuck$(c)+"er!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("I GOTTA EAT! I GOTTA EAT! Mother"+cenFuck$(c)+"er, i ain't got "+cenShit$(c)+"...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(2)=0 Then Pop(0,5,0.5) : reacted(2)=1
  EndIf
  ;ConvC
  cutter=promoDuration/2
  If promoStage=3 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("You ain't got "+cenShit$(c)+"?! Man, you got a DAUGHTER! You got a",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("baby kid, man - you gotta look after that "+cenShit$(c)+"! You see,",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=3 And promoTim>cutter+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("what good is you to her if you is DEAD or in JAIL???",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("Man, you gotta WISEN UP and STRAIGHTEN UP!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(3)=0 Then Pop(0,10,0.5) : reacted(3)=1
  EndIf
  ;ConvD
  cutter=promoDuration/3
  If promoStage=4 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("Damn right, mother"+cenFuck$(c)+"er, i got mouthes to FEED! That's",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("why i be snatchin' this "+cenShit$(c)+", that's why i be dealin' this "+cenShit$(c)+"!",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("Mother"+cenFuck$(c)+"ers be cryin' all day long, asking for some food in that",x,y+(s*2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=4 And promoTim>cutter+10 And promoTim<cutter*2
   If sub>0 Then OutlineS("mouth - i'm gonna put it there! It don't matter how i do it! Who",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("the "+cenFuck$(c)+" is you to be tellin' me what to do anyway, mother"+cenFuck$(c)+"er?!",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("You look like you got some good chains on you. Maybe i'll snatch them!",x,y+(s*2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=4 And promoTim>(cutter*2)+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("And this mother"+cenFuck$(c)+"ing host right here, he look like he got - ooh -",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("a BIG expensive-ass microphone! Gimme that "+cenShit$(c)+"! I'll take that! And all",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("these mother"+cenFuck$(c)+"ers in the studio - i'll rob every single one of you!",x,y+(s*2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(4)=0 Then Pop(0,3,0.5) : reacted(4)=1
  EndIf
 EndIf
 ;////////////////////// 24. PRIVACY /////////////////////////////////////////////
 If promo=24 And promoDelay=0
  ;ConvA
  cutter=promoDuration/3
  If promoStage=1 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("I'm getting so fed up with journalists - and people intruding on",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("my life - that i've had to bring 'em on the show today to make",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=1 And promoTim>cutter+10 And promoTim<cutter*2
   If sub>0 Then OutlineS("it public and to get it over with. You see, this isn't acceptable",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("anymore! I've got kids - and even my kids, they get their lives",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=1 And promoTim>(cutter*2)+10 And promoTim<cutter*3
   If sub>0 Then OutlineS("intruded upon! It's VERY wrong, it's very wrong...",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("And i think they should respect my privacy...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(1)=0 Then Pop(0,5,0.5) : reacted(1)=1
  EndIf
  ;ConvB
  cutter=promoDuration/3
  If promoStage=2 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("Oh, hang on! Right, lets get the violins out, eh? Lets all",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("feel sorry for the MILLIONAIRE - just cos he's got a little",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=2 And promoTim>cutter+10 And promoTim<cutter*2
   If sub>0 Then OutlineS("bit of a privacy problem, eh? Oh, you're havin' a laugh, ain't",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("ya?! Now, celebrities - they forfeit their right to privacy",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=2 And promoTim>(cutter*2)+10 And promoTim<cutter*3
   If sub>0 Then OutlineS("when they go swanning around in the limelight!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("You should EXPECT it and you should ACCEPT it...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(2)=0 Then Pop(0,3,0.5) : reacted(2)=1
  EndIf
  ;ConvC
  cutter=promoDuration/5
  If promoStage=3 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("No, no, no - that's very wrong! Just because you're in the public",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("eye, it doesn't mean you have to be tret like an ANIMAL!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=3 And promoTim>cutter+10 And promoTim<cutter*2
   If sub>0 Then OutlineS("You know, they treat us like we're animals in a ZOO! They",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("just come and take photos of us, and intrude upon our lives,",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=3 And promoTim>(cutter*2)+10 And promoTim<cutter*3
   If sub>0 Then OutlineS("without giving it a second thought - and it's very wrong.",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("They intrude upon my life and my home, and my children...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=3 And promoTim>(cutter*3)+10 And promoTim<cutter*4
   If sub>0 Then OutlineS("You see, they don't know what's going on and it's harming them!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("And i just don't think you should take any more photos, or",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=3 And promoTim>(cutter*4)+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("run any more stories about me, without my permission...",x,y+s,r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(3)=0 Then Pop(0,10,0.5) : reacted(3)=1
  EndIf
  ;ConvD
  cutter=promoDuration/3
  If promoStage=4 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("Oh, "+cenBloody$(c)+" hell! Alright, you've got a deal, mate:",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("I'll only take ONE more picture of you, just ONE more!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=4 And promoTim>cutter+10 And promoTim<cutter*2
   If sub>0 Then OutlineS("D'you know what it's gonna be of? YOU lying face down,",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("in a pool of your own blood, KNOCKED-OUT in front of",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=4 And promoTim>(cutter*2)+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("this studio audience! How do you like that, eh?!",x,y+s,r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(4)=0 Then Pop(0,9,0.35) : reacted(4)=1
  EndIf
 EndIf
 ;////////////////////// 25. SIBLING RIVALRY /////////////////////////////////////////////
 If promo=25 And promoDelay=0
  ;ConvA
  cutter=promoDuration/3
  If promoStage=1 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("I've brought my brother on the show today cos i'm damn sick",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("and tired of everybody saying that we're the SAME! We're not",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=1 And promoTim>cutter+10 And promoTim<cutter*2
   If sub>0 Then OutlineS("the same. We might be identical twin brother, but i'm stronger,",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("i'm faster - and damn it, i'm better looking!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=1 And promoTim>(cutter*2)+10 And promoTim<cutter*3
   If sub>0 Then OutlineS("And i brought him on The MDickie Show today",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("to PROVE IT once and for all...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-12 And reacted(1)=0 Then Pop(0,5,0.5) : reacted(1)=1
  EndIf
  ;ConvB
  cutter=promoDuration/4
  If promoStage=2 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("Oh, for God's sake! Just accept it - we ARE the same! You know,",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("we've been all over the world trying to prove which one's",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=2 And promoTim>cutter+10 And promoTim<cutter*2
   If sub>0 Then OutlineS("better - and it's been a TIE every time! We played street hockey:",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("tie. We played tennis: tie. We played basketball - one on one -",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=2 And promoTim>(cutter*2)+10 And promoTim<cutter*3
   If sub>0 Then OutlineS("tie. We got more ties than a tie-rack! You know what, we even",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("did the New York marathon - guess what? TIE! Photo finish...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=2 And promoTim>(cutter*3)+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("The judge said he'd never seen anything like it! Just accept",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("it - we are the same, whether you like it or not...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If reacted(2)=0 Then Pop(0,8,0.5) : reacted(2)=1
  EndIf
  ;ConvC
  cutter=promoDuration/3
  If promoStage=3 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("Yeah, well we're not gonna tie TONIGHT - because there are no",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("'ties' on The MDickie Show! Everybody knows their place...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=3 And promoTim>cutter+10 And promoTim<cutter*2
   If sub>0 Then OutlineS("There's a winner and there's a loser - EVERY SINGLE TIME!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("And that's exactly what's gonna happen tonight: i'm gonna",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=3 And promoTim>(cutter*2)+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("beat you from one side of this studio to the other until",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("everybody in the world accepts that i AM that 'winner'!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-12 And reacted(3)=0 Then Pop(0,3,0.5) : reacted(3)=1
  EndIf
  ;ConvD
  cutter=promoDuration/2
  If promoStage=4 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("Oh, for God's sake! This is what it's come to, right? You're so",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("hung-up on us being the same that you really wanna BEAT the",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=4 And promoTim>cutter+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("difference out?! Well, if you wanna fight - i'll give you a fight.",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("I'll beat you up so bad that you'll never be the SAME again!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(4)=0 Then Pop(0,2,0.5) : reacted(4)=1
  EndIf
 EndIf
 ;////////////////////// 26. ASYLUM /////////////////////////////////////////////
 If promo=26 And promoDelay=0
  ;ConvA
  cutter=promoDuration/2
  If promoStage=1 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("I'm fed up of asylum seekers, right? They come over here, they",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("get: a FREE HOUSE, a FREE CAR, they... claim BENEFITS left,",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=1 And promoTim>cutter+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("right and centre! Whereas ME - i've lived here me whole life,",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("and i've WORKED here me whole life: i don't get "+Upper$(cenFuck$(c))+" ALL!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(1)=0 Then Pop(0,6,0.5) : reacted(1)=1
  EndIf
  ;ConvB
  cutter=promoDuration/2
  If promoStage=2 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("I'm sorry, i do not speak English - i don't understand",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("a word you are saying! My English is, how do you say,",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=2 And promoTim>cutter+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("'inelegant'?! I have no comprehension of what you",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("are trying to communicate to me...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(2)=0 Then Pop(0,9,0.35) : reacted(2)=1
  EndIf
  ;ConvC
  cutter=promoDuration/4
  If promoStage=3 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("'Can't speak English'?! You just "+cenBloody$(c)+" did, mate!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("This is what gets me so mad - they play the innocent card...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=3 And promoTim>cutter+10 And promoTim<cutter*2
   If sub>0 Then OutlineS("Like: 'Oh, we can't speak English! Please don't deport us!'.",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("They're havin' a laugh! They're taking the "+cenPiss$(c)+" - and we're",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=3 And promoTim>(cutter*2)+10 And promoTim<cutter*3
   If sub>0 Then OutlineS("allowing 'em to! We let 'em come in this country and just demand",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("what they want - and we give it to 'em, like stupid sods!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=3 And promoTim>(cutter*3)+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("We should DEPORT 'em, and we should kick 'em OUT!",x,y+s,r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(3)=0 Then Pop(0,10,0.5) : reacted(3)=1
  EndIf
  ;ConvD
  cutter=promoDuration/2
  If promoStage=4 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("You English, all you do is MOAN, MOAN, MOAN, MOAN!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("If you want me out so badly, why don't you KICK me out?!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=4 And promoTim>cutter+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("I'd like to see you do that! I'll beat you to death",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("with all the money your STUPID government gave me!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(4)=0 Then Pop(0,3,0.5) : reacted(4)=1
  EndIf
 EndIf
 ;////////////////////// 27. FIGHT CLUB /////////////////////////////////////////////
 If promo=27 And promoDelay=0
  ;ConvA
  cutter=promoDuration/3
  If promoStage=1 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("I LOVE this show! Where else can you can out on national",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("television, have a little bit of an argument with someone for",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=1 And promoTim>cutter+10 And promoTim<cutter*2
   If sub>0 Then OutlineS("some two-cent reason, and then kick their "+cenAss$(c)+" all over the",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("studio - without the cops doing a damn thing about it! I love it...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=1 And promoTim>(cutter*2)+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("And that's exactly why i'm here tonight: i just wanna fight!",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("I just wanna kick somebody's "+cenAss$(c)+", and i don't",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("care who it is so long as i got an opponent...",x,y+(s*2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(1)=0 Then Pop(0,6,0.5) : reacted(1)=1
  EndIf
  ;ConvB
  cutter=promoDuration/2
  If promoStage=2 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("Absolutely - you hit the nail on the head right there: thank",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("heavens for The MDickie Show! Where else can 2 consenting",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=2 And promoTim>cutter+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("adults come out on national television and kick the living",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("CRAP out of each other?! I LOVE IT!!!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(2)=0 Then Pop(0,2,0.35) : reacted(2)=1
  EndIf
  ;ConvC
  cutter=promoDuration/2
  If promoStage=3 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("'Thank heavens for The MDickie Show'?! 'Consenting adults'?!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("Oh God, i'm gonna love kicking YOUR sentimental little "+cenAss$(c)+",",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=3 And promoTim>cutter+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("you "+Upper$(cenFaggot$(c))+"! I gotta laugh, Mat, I bet he takes BUBBLE BATHES!",x,y+s,r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(3)=0 Then Pop(0,8,0.5) : reacted(3)=1
  EndIf
  ;ConvD
  cutter=promoDuration/2
  If promoStage=4 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("'BUBBLE BATH'?! I'll give you a bubble bath! No... i",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("don't mean i'll GIVE you a bubble bath... I don't know",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=4 And promoTim>cutter+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("what i mean you've got me so mad! At first i was here for a",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("little friendly tussle but now i'm gonna tear your HEAD OFF!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(4)=0 Then Pop(0,2,0.5) : reacted(4)=1
  EndIf
 EndIf
 ;////////////////////// 28. CULTURE SHOCK /////////////////////////////////////////////
 If promo=28 And promoDelay=0
  ;ConvA
  cutter=promoDuration/2
  If promoStage=1 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("I had to come on today's show because i'm deeply disturbed",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("by the state of modern-day entertainment! You know...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=1 And promoTim>cutter+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("Rap music, violent computer games, wrestling TV shows -",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("even this television show is absolutely DISPICABLE!",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("They promote violence, and it's absolutely disgraceful...",x,y+(s*2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(1)=0 Then Pop(0,5,0.5) : reacted(1)=1
  EndIf
  ;ConvB
  cutter=promoDuration/2
  If promoStage=2 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("WHOA! It's just entertainment, dude! NOBODY takes these",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("things seriously! Everybody knows where the line is,",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=2 And promoTim>cutter+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("and nobody crosses it. Take it easy, dude...",x,y+s,r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(2)=0 Then Pop(0,8,0.5) : reacted(2)=1
  EndIf
  ;ConvC
  cutter=promoDuration/4
  If promoStage=3 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("That's rubbish! That's ALWAYS the excuse, and it's rubbish - it",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("doesn't wash anymore. It's not 'entertainment', it's VILE!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=3 And promoTim>cutter+10 And promoTim<cutter*2
   If sub>0 Then OutlineS("Look at the studio audience today! Look at them! They've all",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("got that blood-thirsty look in their eye! They're not being",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=3 And promoTim>(cutter*2)+10 And promoTim<cutter*3
   If sub>0 Then OutlineS("'entertained' - they're being thrilled, they're being",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("titilated, and it's shows like this that promote it...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=3 And promoTim>(cutter*3)+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("It's rap music, and violent games, that promote this kind",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("of violence that's DESTROYING our society...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If reacted(3)=0 Then Pop(0,9,0.3) : reacted(3)=1
  EndIf
  ;ConvD
  cutter=promoDuration/2
  If promoStage=4 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("I SAID: they don't make us angry, dude! What are you - some",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("sort of "+Upper$(cenFuck$(c))+"ING RETARD?! I told you they don't",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=4 And promoTim>cutter+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("make us angry! I'm gonna "+cenFuck$(c)+"ing bury you if you",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("keep persisting with this BULL"+Upper$(cenShit$(c))+" thoery of yours!",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("I'm gonna "+Upper$(cenFuck$(c))+"ING BURY YOU!!!",x,y+(s*2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(4)=0 Then Pop(0,3,0.6) : reacted(4)=1
  EndIf
 EndIf
 ;////////////////////// 29. KING OF THE RING /////////////////////////////////////////////
 If promo=29 And promoDelay=0
  ;ConvA
  cutter=promoDuration/3
  If promoStage=1 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("Hey, you know what - i'm a boxer, and i'm damn sick and",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("tired of all these WRESTLERS! You know, coming out on TV",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=1 And promoTim>cutter+10 And promoTim<cutter*2
   If sub>0 Then OutlineS("saying that they're real strong guys and that they real",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("fighters. They ain't real 'fighters'! Everyone knows",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=1 And promoTim>(cutter*2)+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("wrestling's FAKE! Everyone knows it's as choreographed as",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("any BALLET! They ain't fighters. Where do they get their balls,",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("claiming to be in the same league as people like ME?!",x,y+(s*2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(1)=0 Then Pop(0,5,0.5) : reacted(1)=1
  EndIf
  ;ConvB
  cutter=promoDuration/3
  If promoStage=2 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("Well you know something, brother - you sit there saying",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("that wrestling's 'fake', wrestling's not real?! Well",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=2 And promoTim>cutter+10 And promoTim<cutter*2
   If sub>0 Then OutlineS("let me tell you something, brother: the pain IS real, the",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("fear IS real, the broken bones - they're very, very real",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=2 And promoTim>(cutter*2)+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("brother! It's you boxers that have got it easy! All ya do",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("is stagger around the ring throwing PUNCHES! Punch, after",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("punch, after punch - that ain't fighting, brother!",x,y+(s*2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(2)=0 Then Pop(0,7,0.5) : reacted(2)=1
  EndIf
  ;ConvC
  cutter=promoDuration/3
  If promoStage=3 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("Yeah, you wrestlers fly around the ring like ballerinas.",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("So what?! That ain't fighting - that's DANCING! You're",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=3 And promoTim>cutter+10 And promoTim<cutter*2
   If sub>0 Then OutlineS("a DANCER! You wanna talk about fighting? Yeah, boxers,",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("all they do is 'punch' all the time - but they're REAL",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=3 And promoTim>(cutter*2)+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("punches. They HIT real, and they HURT real! You ain't no",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("kind of real fighter - one punch from me and you'd be DEAD!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(3)=0 Then Pop(0,3,0.5) : reacted(3)=1
  EndIf
  ;ConvD
  cutter=promoDuration/3
  If promoStage=4 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("Well there's only one way to find out, brother! Why don't",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("we go head-to-head right now and prove to the WHOLE WORLD",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=4 And promoTim>cutter+10 And promoTim<cutter*2
   If sub>0 Then OutlineS("who the better fighter is?! But you know what? You're not",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("gonna get a chance to knock ME out! Sure, one punch could",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=4 And promoTim>(cutter*2)+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("kill me - but you're not gonna get a CHANCE to punch a wrestler!",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("A wrestler can pick you up and snap you like a twig before you",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("get a chance, brother! It's gonna be 'lights out', meatball!",x,y+(s*2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(4)=0 Then Pop(0,2,0.5) : reacted(4)=1
  EndIf
 EndIf
 ;////////////////////// 30. NUDIST /////////////////////////////////////////////
 If promo=30 And promoDelay=0
  ;ConvA
  cutter=promoDuration/5
  If promoStage=1 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("Lets get straight to the point. The reason i'm on today's",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("show is that one of my neighbours is a NUDIST! You know",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=1 And promoTim>cutter+10 And promoTim<cutter*2
   If sub>0 Then OutlineS("what a 'nudist' is, don't ya? It's some sort of "+cenFaggot$(c),x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("that minces around with no clothes on! And to be",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=1 And promoTim>(cutter*2)+10 And promoTim<cutter*3
   If sub>0 Then OutlineS("honest, it's becoming a bit of an embarrassment. You know",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("what, i had a business meeting over at my house the other",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=1 And promoTim>(cutter*3)+10 And promoTim<cutter*4
   If sub>0 Then OutlineS("week. You know, my BOSS came round for dinner! I took him",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("out into the garden to see the view - what should we see",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=1 And promoTim>(cutter*4)+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("on the left-hand side but my neighbour playing VOLLEY BALL",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("in the NUDE! Now there's a time and a place for being naked,",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("and it aint in public - and it ain't when i've got company!",x,y+(s*2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(1)=0 Then Pop(0,8,0.5) : reacted(1)=1
  EndIf
  ;ConvB
  cutter=promoDuration/5
  If promoStage=2 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("Oh, i can't believe this! You know, he's come out on the",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("show trying to make me out to be the bad guy here...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=2 And promoTim>cutter+10 And promoTim<cutter*2
   If sub>0 Then OutlineS("But the fact of the matter is he's a PSYCHO! Last week,",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("i was sunbathing - yes, in the nude, which is my RIGHT...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=2 And promoTim>(cutter*2)+10 And promoTim<cutter*3
   If sub>0 Then OutlineS("And he burst into my house, and he started chasing me around",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("the yard, with a CROSSBOW - firing off shots, saying: 'it's",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=2 And promoTim>(cutter*3)+10 And promoTim<cutter*4
   If sub>0 Then OutlineS("time to go SNAKE HUNTING'! And, it just baffles me what the",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("problem is. You know, it's my RIGHT to be nude. It's not",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=2 And promoTim>(cutter*4)+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("against the law - as long as it's on your own property. And",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("at the end of the day it's just a celebration of God's glory...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(2)=0 Then Pop(0,10,0.5) : reacted(2)=1
  EndIf
  ;ConvC
  cutter=promoDuration/2
  If promoStage=3 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("I wouldn't mind, but 'God's glory' isn't even that GLORIOUS!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("Yeah, i went huntin' for snakes - but i didn't find any!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=3 And promoTim>cutter+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("All i was doing was diggin' up WORMS! If i was you",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("i'd keep that WEINER under wraps, you stupid "+cenBastard$(c)+"!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(3)=0 Then Pop(0,3,0.5) : reacted(3)=1
  EndIf
  ;ConvD
  cutter=promoDuration/2
  If promoStage=4 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("Not well hung?! You don't wanna see me when i'm ANGRY!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("It might not turn green, but grows to the size",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=4 And promoTim>cutter+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("of a BASEBALL BAT - just big enough to knock YOU out,",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("you lousy son of a "+cenBitch$(c)+"!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(4)=0 Then Pop(0,8,0.5) : reacted(4)=1
  EndIf
 EndIf
 ;////////////////////// 31. HEAVEN /////////////////////////////////////////////
 If promo=31 And promoDelay=0
  ;ConvA
  cutter=promoDuration/3
  If promoStage=1 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("Don't be alarmed, but this is GOD! In the 20th century i",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("gave you the gift of television - a means of communication",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=1 And promoTim>cutter+10 And promoTim<cutter*2
   If sub>0 Then OutlineS("by which my message could be spread to the WHOLE WORLD!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("Now, in the 21st century, i give you the gift of this show.",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=1 And promoTim>(cutter*2)+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("A forum in which ALL conflicts are settled - publicly and",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("PERMANENTLY! But of course there is ONE conflict left",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("outstanding: that simply of Heaven versus Hell...",x,y+(s*2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(1)=0 Then Pop(0,6,0.5) : reacted(1)=1
  EndIf
  ;ConvB
  cutter=promoDuration/5
  If promoStage=2 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("'I gave you the gift of television'?! 'I gave you the",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("gift of this show'?! I can't believe you idiots are",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=2 And promoTim>cutter+10 And promoTim<cutter*2
   If sub>0 Then OutlineS("still falling for this high and mighty BULL"+Upper$(cenShit$(c))+"!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("You know, this is the biggest CON in the history of the",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=2 And promoTim>(cutter*2)+10 And promoTim<cutter*3
   If sub>0 Then OutlineS("Universe! 'Look but don't touch. Touch but don't taste.",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("Taste but don't SWALLOW!'. You know, he's got all these",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=2 And promoTim>(cutter*3)+10 And promoTim<cutter*4
   If sub>0 Then OutlineS("rules on ya! He's got you hopping from one foot to the other,",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("trying to please him - and all the time he's laughing his",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=2 And promoTim>(cutter*4)+10 And promoTim<promoDuration
   If sub>0 Then OutlineS(Upper$(cenAss$(c))+" OFF upstairs! But me? I give you the FREEDOM",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("to indulge ALL of your God-given desires...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(2)=0 Then Pop(0,9,0.3) : reacted(2)=1
  EndIf
  ;ConvC
  cutter=promoDuration/3
  If promoStage=3 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("Ha, ha, ha! It's better to reign in Hell than to serve in",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("Heaven - is that STILL your line?! Come, you need all of",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=3 And promoTim>cutter+10 And promoTim<cutter*2
   If sub>0 Then OutlineS("these self-gratifying distractions to make it worthwhile!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("You need all of these indulgences to make Hell bearable...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=3 And promoTim>(cutter*2)+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("Whereas Heaven is its own reward - you can gorge yourself,",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("fit to burst, on spirituality and enlightenment!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(3)=0 Then Pop(0,10,0.5) : reacted(3)=1
  EndIf
  ;ConvD
  cutter=promoDuration/3
  If promoStage=4 And promoTim>0 And promoTim<cutter
   If sub>0 Then OutlineS("Ha-ha, ha-ha! Oh, yeah - your work's real 'nice', huh?!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("You made this TV show, where people come out and beat",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=4 And promoTim>cutter+10 And promoTim<cutter*2
   If sub>0 Then OutlineS("each other within an inch of their LIVES over every",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("little thing! And for what?! Entertainment?! Enlightenment?!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoStage=4 And promoTim>(cutter*2)+10 And promoTim<promoDuration
   If sub>0 Then OutlineS("JUSTICE?! Ha, you're no better than me, you "+cenFuck$(c)+"ing",x,y,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("hypocrite! But who am i to fight it?! I LOVE this show!",x,y+s,r1,g1,b1,r2,g2,b2)
   If sub>0 Then OutlineS("So what better place to destroy you once and for all?!",x,y+(s*2),r1,g1,b1,r2,g2,b2)
   If promoTim>promoDuration-10 And reacted(4)=0 Then Pop(0,3,0.5) : reacted(4)=1
  EndIf
 EndIf
End Function