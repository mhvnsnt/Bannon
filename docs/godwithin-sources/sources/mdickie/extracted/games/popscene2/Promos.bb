;//////////////////////////////////////////////////////////////////////////////
;----------------------------- POPSCENE 2: PROMOS -----------------------------
;//////////////////////////////////////////////////////////////////////////////

;//////////////////////////////////////////////////////////////////////////////
;------------------------------ DISPLAY PROMO ---------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function DisplayPromo()
 ;introduce widescreen
 factor#=100
 If promoTim=<25 Then factor#=GetPercent#(promoTim,25)
 If promoWithdraw>0 Then factor#=GetPercent#(25-promoWithdraw,25)
 If factor#<0 Then factor#=0
 If factor#>100 Then factor#=100
 Color 0,0,0 : Rect rX#(0),rY#(0),rX#(800),rY#(PercentOf#(60,factor#)),1
 Color 0,0,0 : Rect rX#(0),rY#(600)-rY#(PercentOf#(120,factor#)),rX#(800),rY#(600),1
 ;reset speaking status
 lineA$="" : lineB$=""
 redLineA$="" : redLineB$=""
 greenLineA$="" : greenLineB$=""
 ;get context
 c=GetContext(pChar(gamLeader))
 ;~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ INTROS ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
 If no_performed=0
  promoTopic=1
  If game=1 And gamSchedule(gamDate)=2 Then promoTopic=3
  If game=1 And gamSchedule(gamDate)=3 Then promoTopic=4
  If arenaLocation=4 And (game=0 Or albumRelease(gamAlbum)>0) Then promoTopic=2
  If arenaLocation=1 Then promoTopic=5
  If arenaLocation=3 Then promoTopic=6 
  If arenaAtmos>0 Then dayer$="today" Else dayer$="tonight"
  ;standard A
  If promoTopic=1 And promoIntro=1
   If promoTim>25 And promoTim<275
    Speak(gamLeader,0,3)
    lineA$="Hello everybody! Thanks for coming out "+dayer$+". You could"
    lineB$="have been anywhere in the world, but you're here with "+Lower$(Us$(c))+"..."
    If promoTim>25 And promoReact(1)=0 Then Pop(sWelcome,1) : promoReact(1)=1
   EndIf
   If promoTim>300 And promoTim<550
    Speak(gamLeader,0,3)
    lineA$=We$(c)+" appreciate that, so "+Lower$(Were$(c))+" gonna treat you to some"
    lineB$="tracks from "+Lower$(Our$(c))+" latest record! Hope you enjoy the show..."
    If promoTim>400 And promoReact(2)=0 Then Pop(sPopReact(3),1) : promoReact(2)=1
   EndIf
   If promoTim>550 And promoWithdraw=0 Then promoWithdraw=1
   If promoTim>575 Then screenState=1 : keytim=20
  EndIf
  ;standard B
  If promoTopic=1 And promoIntro=2
   If promoTim>25 And promoTim<275
    Speak(gamLeader,0,3)
    lineA$="Good evening, people. "+Were$(c)+" "+ArtistName$(pChar(gamLeader))+", and"
    lineB$="for the next few hours your asses are "+Lower$(Ours$(c))+"!"
    If promoTim>25 And promoReact(1)=0 Then Pop(sPopReact(5),1) : promoReact(1)=1
   EndIf
   If promoTim>275 And promoWithdraw=0 Then promoWithdraw=1
   If promoTim>300 Then screenState=1 : keytim=20
  EndIf
  ;standard C
  If promoTopic=1 And promoIntro=3
   If promoTim>25 And promoTim<275
    Speak(gamLeader,0,3)
    lineA$="Ladies and gentlemen, we're gathered here today"
    lineB$="to celebrate a little something called music!"
    If promoTim>25 And promoReact(1)=0 Then Pop(sWelcome,1) : promoReact(1)=1
   EndIf
   If promoTim>300 And promoTim<550
    Speak(gamLeader,0,3)
    lineA$=We$(c)+"'ve got enough to get you through the"
    lineB$="day, so sit back and enjoy the show..."
    If promoTim>400 And promoReact(2)=0 Then Pop(sPopReact(3),1) : promoReact(2)=1
   EndIf
   If promoTim>550 And promoWithdraw=0 Then promoWithdraw=1
   If promoTim>575 Then screenState=1 : keytim=20
  EndIf
  ;standard D
  If promoTopic=1 And promoIntro=4
   If promoTim>25 And promoTim<275
    Speak(gamLeader,0,3)
    lineA$="Thanks for coming, you guys. There's nowhere"
    lineB$=Lower$(We$(c))+" like to perform better than a "+Lower$(textLocation$(arenaLocation))+"!"
    If promoTim>25 And promoReact(1)=0 Then Pop(sWelcome,1) : promoReact(1)=1
   EndIf
   If promoTim>300 And promoTim<550
    Speak(gamLeader,0,3)
    lineA$="I'm already getting a good vibe from this place, so"
    lineB$="let's see if we can translate that into some good music..."
    If promoTim>400 And promoReact(2)=0 Then Pop(sPopReact(3),1) : promoReact(2)=1
   EndIf
   If promoTim>550 And promoWithdraw=0 Then promoWithdraw=1
   If promoTim>575 Then screenState=1 : keytim=20
  EndIf
  ;store promotion
  If promoTopic=2
   If promoTim>25 And promoTim<275
    Speak(gamLeader,0,3)
    lineA$="Thanks for coming out today. "+Our$(c)+" latest record hits the"
    lineB$="stores this week and "+Were$(c)+" here to introduce it to the world!"
    If promoTim>25 And promoReact(1)=0 Then Pop(sWelcome,1) : promoReact(1)=1
   EndIf
   If promoTim>300 And promoTim<550
    Speak(gamLeader,0,3)
    lineA$=Were$(c)+" very proud of the new material and "+Lower$(We$(c))+" hope"
    lineB$="you enjoy it too. If you do, please pick up a copy!"
    If promoTim>400 And promoReact(2)=0 Then Pop(sPopReact(3),1) : promoReact(2)=1
   EndIf
   If promoTim>550 And promoWithdraw=0 Then promoWithdraw=1
   If promoTim>575 Then screenState=1 : keytim=20
  EndIf
  ;charity
  If promoTopic=3
   If promoTim>25 And promoTim<275
    Speak(gamLeader,0,3)
    lineA$=Were$(c)+" especially thankful to you for you coming"
    lineB$="here "+dayer$+", because this is no ordinary concert!"
    If promoTim>25 And promoReact(1)=0 Then Pop(sPopReact(4),1) : promoReact(1)=1
   EndIf
   If promoTim>300 And promoTim<550
    Speak(gamLeader,0,3)
    lineA$="All the proceeds from "+dayer$+"'s show will be donated to charity."
    If c=0 Then lineB$="You've already done your bit, so sit back and let me do mine!"
    If c=1 Then lineB$="You've already done your bit, so sit back and let us do ours!"
    If promoTim>400 And promoReact(2)=0 Then Pop(sArtReact(5),1) : promoReact(2)=1
   EndIf
   If promoTim>550 And promoWithdraw=0 Then promoWithdraw=1
   If promoTim>575 Then screenState=1 : keytim=20
  EndIf
  ;tribute
  If promoTopic=4
   g=GetGender(fedRoster(6,fedSize(6)))
   If promoTim>25 And promoTim<275
    Speak(gamLeader,0,3)
    lineA$="We're all here "+dayer$+" to honour the life and work"
    lineB$="of "+charName$(fedRoster(6,fedSize(6)))+" - who was sadly taken from us..."
    If promoTim>25 And promoReact(1)=0 Then Pop(sArtReact(5),1) : promoReact(1)=1
   EndIf
   If promoTim>300 And promoTim<550
    Speak(gamLeader,0,3)
    lineA$=He$(g)+" was a great artist and an inspiration to us all."
    lineB$="This tribute is our way of saying 'Thank You'..."
    If promoTim>400 And promoReact(2)=0 Then Pop(sPopReact(3),1) : promoReact(2)=1
   EndIf
   If promoTim>550 And promoWithdraw=0 Then promoWithdraw=1
   If promoTim>575 Then screenState=1 : keytim=20
  EndIf
  ;office invasion
  If promoTopic=5
   If promoTim>25 And promoTim<275
    Speak(6,gamLeader,1)
    lineA$="What the hell do you think you're doing in MY office?!"
    lineB$="This is a record label - not a shelter for the homeless!"
   EndIf
   If promoTim>300 And promoTim<550
    Speak(gamLeader,6,3)
    lineA$=Were$(c)+" "+ArtistName$(pChar(gamLeader))+". "+Were$(c)+" just looking for a deal"
    lineB$="here at "+fedName$(charFed(pChar(6)))+"! Give "+Lower$(Us$(c))+" a chance, please?"
   EndIf
   If promoTim>575 And promoTim<825
    Speak(6,gamLeader,2)
    lineA$="Alright, I've got to admire your determination!"
    lineB$="Let's see what you've got. This better be good..."
   EndIf
   If promoTim>825 And promoWithdraw=0 Then promoWithdraw=1 : camFoc=gamLeader
   If promoTim>850 Then screenState=1 : keytim=20
  EndIf
  ;radio show
  If promoTopic=6
   If promoTim>25 And promoTim<275
    Speak(6,gamLeader,3)
    lineA$="We're pleased to be joined by '"+ArtistName$(pChar(gamLeader))+"'"
    lineB$="in the studio today! Welcome to the show..."
   EndIf
   If promoTim>300 And promoTim<550 And game=0
    Speak(6,gamLeader,3)
    lineA$="I understand you're going to treat us to some"
    lineB$="tracks from one of your favourite albums?"
   EndIf
   If promoTim>300 And promoTim<550 And game=1
    Speak(6,gamLeader,3)
    lineA$="I understand you're going to treat us to some tracks"
    lineB$="from your latest album, '"+albumTitle$(gamAlbum)+"'?"
   EndIf
   If promoTim>575 And promoTim<825
    Speak(gamLeader,6,3)
    lineA$="That's right. "+We$(c)+"'ve put a lot of effort into it, and"
    lineB$=Lower$(Were$(c))+" very proud of the new material! Check this out..."
   EndIf
   If promoTim>825 And promoWithdraw=0 Then promoWithdraw=1
   If promoTim>850 Then screenState=1 : keytim=20
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ LINK ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
 If no_performed>0 And no_performed<no_songs-1
  If promoTim>25 And promoTim<275
   Speak(gamLeader,0,3)
   lineA$="Thank you! Alright, here's the next song"
   lineB$="that "+Lower$(Were$(c))+" going to perform for you..."
   If promoTim>25 And promoReact(1)=0 Then Pop(sWelcome,1) : promoReact(1)=1
  EndIf
  If promoTim>275 And promoWithdraw=0 Then promoWithdraw=1
  If promoTim>300 Then screenState=1 : keytim=20
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ PENULTIMATE ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
 If no_performed>0 And no_performed=no_songs-1
  If promoTim>25 And promoTim<275
   Speak(gamLeader,0,3)
   lineA$="Thank you! Alright, "+Lower$(Our$(c))+" time is almost up now"
   lineB$="so "+Lower$(Were$(c))+" going to leave you with this track..."
   If promoTim>25 And promoReact(1)=0 Then Pop(sWelcome,1) : promoReact(1)=1
  EndIf
  If promoTim>275 And promoWithdraw=0 Then promoWithdraw=1
  If promoTim>300 Then screenState=1 : keytim=20
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ FAREWELL ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
 If no_performed=no_songs
  ;get topic
  entNightTotal=(GetNightScore(entNightPop)+GetNightScore(entNightArt))/2
  promoTopic=1
  If game=1 And gamSchedule(gamDate)=2 Then promoTopic=3
  If game=1 And gamSchedule(gamDate)=3 Then promoTopic=4
  If arenaLocation=4 And (game=0 Or albumRelease(gamAlbum)>0) Then promoTopic=2
  If arenaLocation=1 Then promoTopic=5
  If arenaLocation=3 Then promoTopic=6 
  ;standard A
  If promoTim>25 And promoTim<275 And promoTopic=1 And promoOutro=1
   Speak(gamLeader,0,3)
   lineA$="OK, that's all from "+Lower$(Us$(c))+"! You've been a great"
   lineB$="audience and "+Lower$(We$(c))+" hope to see you again some time..."
  EndIf
  ;standard B
  If promoTim>25 And promoTim<275 And promoTopic=1 And promoOutro=2
   Speak(gamLeader,0,3)
   lineA$="Well, "+Lower$(Were$(c))+" gonna have to leave you now. This"
   lineB$="was just a party and parties aren't meant to last!"
  EndIf
  ;store promotion
  If promoTim>25 And promoTim<275 And promoTopic=2
   Speak(gamLeader,0,3)
   lineA$="OK, that's all from "+Us$(c)+". If you want more, simply pick"
   lineB$="up a copy of the latest record from this fine store!"
  EndIf 
  ;charity
  If promoTim>25 And promoTim<275 And promoTopic=3
   Speak(gamLeader,0,3)
   lineA$="Thanks for supporting this event, people! Every penny of the"
   lineB$="ticket sales will go towards making the world a better place..."
  EndIf
  ;tribute
  If promoTim>25 And promoTim<275 And promoTopic=4
   Speak(gamLeader,0,3) : g=GetGender(fedRoster(6,fedSize(6)))
   lineA$="Thanks for the memories, "+charName$(fedRoster(6,fedSize(6)))+"! And thanks to"
   lineB$="everybody in attendance for giving "+Him$(g)+" a good send off..."
  EndIf
  ;invasion reactions
  If promoTim>25 And promoTim<275 And promoTopic=5
   If entNightTotal=1
    Speak(6,gamLeader,1)
    lineA$="I can't believe I took time out of my day for that!"
    lineB$="At least I know why you don't have a deal now..."
   EndIf
   If entNightTotal=2
    Speak(6,gamLeader,1)
    lineA$="Well, you didn't exactly rock my world! I admire your guts,"
    lineB$="but that simply wasn't good enough for "+fedName$(charFed(pChar(6)))+"..."
   EndIf
   If entNightTotal=3
    Speak(6,gamLeader,2)
    lineA$="There's a lot of work to do, but I saw some potential there!"
    lineB$="Come back later and we'll talk about getting you started..."
   EndIf
   If entNightTotal=4
    Speak(6,gamLeader,3)
    lineA$="Hey, that was pretty good! I wouldn't mind signing you up"
    lineB$="to see what else you've got. Take a seat and we'll talk..."
   EndIf
   If entNightTotal=5
    Speak(6,gamLeader,3)
    lineA$="That was amazing! You could be HUGE with my help!"
    lineB$="Take a seat and we'll figure out the details..."
   EndIf
  EndIf
  ;radio appearance
  If promoTim>25 And promoTim<275 And promoTopic=6
   Speak(6,gamLeader,3)
   lineA$="You've been listening to '"+ArtistName$(pChar(gamLeader))+"'! Thanks for"
   lineB$="stopping by, and good luck with the latest record..."
  EndIf
  ;leave
  If promoTim>275
   If promoWithdraw=0 Then promoWithdraw=1
   camType=12 : camFoc=gamLeader
  EndIf
  If promoTim>350 Then go=1
  ;night summaries
  If promoTim>50 And promoTim<285  
   If promoReact(9)=0 Then Pop(sPopReact(GetNightScore(entNightPop)),1) : promoReact(9)=1
   DrawImage gPopRating(GetNightScore(entNightPop)),rX#(350),rY#(80)
  EndIf
  If promoTim>60 And promoTim<285  
   If promoReact(10)=0 Then Pop(sArtReact(GetNightScore(entNightArt)),1) : promoReact(10)=1
   DrawImage gArtRating(GetNightScore(entNightArt)),rX#(450),rY#(80)
  EndIf
 EndIf
 ;DISPLAY SUBTITLES
 DisplaySubtitles()
End Function

;DISPLAY PROMO LINES
Function DisplaySubtitles()
 ;set measurements
 width=760 : height=40
 ;white text
 SqueezeNewsFont(lineA$,rX#(width),rY#(height))
 If lineB$="" And greenLineB$="" And redLineB$="" Then y=535 Else y=515
 Outline(lineA$,rX#(400),rY#(y),25,25,25,250,250,250)
 SqueezeNewsFont(lineB$,rX#(width),rY#(height))
 Outline(lineB$,rX#(400),rY#(560),25,25,25,250,250,250)
 ;green text
 SqueezeNewsFont(greenLineA$,rX#(width),rY#(height))
 If lineB$="" And greenLineB$="" And redLineB$="" Then y=535 Else y=515
 Outline(greenLineA$,rX#(400),rY#(y),5,25,5,100,200,100)
 SqueezeNewsFont(greenLineB$,rX#(width),rY#(height))
 Outline(greenLineB$,rX#(400),rY#(560),5,25,5,100,200,100)
 ;red text
 SqueezeNewsFont(redLineA$,rX#(width),rY#(height))
 If lineB$="" And greenLineB$="" And redLineB$="" Then y=535 Else y=515
 Outline(redLineA$,rX#(400),rY#(y),25,5,5,200,100,100)
 SqueezeNewsFont(redLineB$,rX#(width),rY#(height))
 Outline(redLineB$,rX#(400),rY#(560),25,5,5,200,100,100)
End Function

;MAKE CHARACTER SPEAK
Function Speak(cyc,target,expression)
 ;switch focus
 camFoc=cyc : camType=10
 If screen<>55
  If target=>0 And target<>cyc Then pFoc(cyc)=target
  For v=1 To no_plays
   If v<>cyc Then pFoc(v)=cyc 
  Next
 EndIf
 ;expression
 pSpeaking(cyc)=1 : speaker=cyc
 If expression>0 Then pEyes(cyc)=expression
 ;background
 If screen<>50
  Color 0,0,0
  Rect rX#(0),rY#(480),rX#(800),rY#(600),1
 EndIf
End Function

;RESET EXPRESSIONS
Function ResetExpressions(cyc) 
 pOldEyes(cyc)=pEyes(cyc)
 pSpeaking(cyc)=0
End Function

;APPLY FACIAL EXPRESSIONS
Function FacialExpressions(cyc)
 ;eye expressions 
 If pEyes(cyc)<1 Then pEyes(cyc)=1
 If pEyes(cyc)>3 Then pEyes(cyc)=3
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

;GET ARTISTIC CONTEXT
Function GetContext(char) ;0=solo artist, 1=band
 value=0 
 If charBand(char)>0
  If CountVisibles(charBand(char))>1 Then value=1
 EndIf
 Return value
End Function

;CONTEXTULAIZE ARTIST'S NAME
Function ArtistName$(char)
 context=GetContext(char)
 If context>0
  name$=charBandName$(charBand(char))
 Else
  If game=1 And charBand(char)=gamChar
   leader=0
   For count=1 To 5
    member=charRoster(gamChar,count)
    If member>0 And charRole(member)>0 And charVacant(member)=0 Then leader=member
   Next
   If leader=0 Then leader=gamChar
  Else
   leader=char
  EndIf
  name$=charName$(leader)
 EndIf
 Return name$
End Function