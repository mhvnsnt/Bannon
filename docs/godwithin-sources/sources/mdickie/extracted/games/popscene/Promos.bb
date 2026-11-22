;-----------------------------------------------------------------------------------------
;////////////////////////////////// POPSCENE: PROMOS /////////////////////////////////////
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

;///////////////////////////// SUBTITLES //////////////////////////////////
Function Subtitles()
 SetFont font(3)
 r1=50 : g1=50 : b1=50
 r2=250 : g2=250 : b2=250
 x=400 : y=505 : s=32
 speaker=0
 ;assess context
 c=GetContext(pChar(gamLeader))
 If no_available=<1 Then c=0
 ;***************************** INTRODUCTIONS **************************
 ;office
 If no_performed=0 And stage=0
  If promoTim>25 And promoTim<325
   Speak(6,0)
   Outline("What the hell do you think you're doing in MY office?!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   Outline("This is a record label - not a shelter for the homeless!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoTim>375 And promoTim<675
   Speak(gamLeader,2)
   Outline(Were$(c)+" "+ArtistName$(pChar(gamLeader))+". "+Were$(c)+" just looking for a deal",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   Outline("here at "+labName$(label)+"! Give "+Lower$(Us$(c))+" a chance, okay?",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoTim>700 And promoTim<1000
   Speak(6,-1)
   Outline("Alright, i suppose i've got to admire your determination!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   Outline("Let's see what you've got. This better be damn good...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoTim>1025 Then camFoc=gamLeader : screenState=1 : keytim=10
 EndIf
 ;radio
 If no_performed=0 And stage=1
  If promoTim>25 And promoTim<325
   Speak(6,2)
   Outline("We're pleased to be joined by '"+ArtistName$(pChar(gamLeader))+"'",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   Outline("in the studio today! Welcome to the show...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoTim>375 And promoTim<675 And game=0
   Speak(6,1)
   Outline("I understand you're going to perform some tracks",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   Outline("from one of your favourite albums?",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoTim>375 And promoTim<675 And game=1
   Speak(6,1)
   Outline("I understand you're going to treat us to some tracks",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   Outline("from your latest album, '"+albumTitle$(slot,gamAlbum(slot))+"'?",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoTim>700 And promoTim<1000
   Speak(gamLeader,-1)
   Outline("That's right! "+We$(c)+"'ve put a lot of effort into it, and",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   Outline(Lower$(Were$(c))+" very proud of the new material. Check this out...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoTim>1025 Then screenState=1 : keytim=10
 EndIf
 ;standard
 If no_performed=0 And stage>1 And stage<>3 And (game=0 Or gamSchedule(slot,GetDate())=1)
  If promoTim>25 And promoTim<325
   Speak(gamLeader,-1)
   dayer$="tonight"
   If (stage=2 Or stage=10 Or stage=11) And wAtmos<>3 Then dayer$="today"
   Outline("Hello everybody! Thanks for coming out "+dayer$+". You could",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   Outline("have been anywhere in the world, but you're here with "+Lower$(Us$(c))+"...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>25 And promoReact(1)=0 Then Pop(sWelcome,1) : promoReact(1)=1
  EndIf
  If promoTim>375 And promoTim<675
   Speak(gamLeader,-1)
   Outline(We$(c)+" appreciate that, so "+Lower$(Were$(c))+" gonna treat you to some tracks",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   Outline("from "+Lower$(Our$(c))+" latest record! Hope you enjoy the show...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>450 And promoReact(2)=0 Then Pop(sPopReact(3),0) : promoReact(2)=1
  EndIf
  If promoTim>700 Then screenState=1 : keytim=10
 EndIf
 ;in-store
 If no_performed=0 And stage=3
  If promoTim>25 And promoTim<325
   Speak(gamLeader,-1)
   Outline("Hi guys. "+Our$(c)+" latest record hits the stores this week,",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   Outline("so "+Lower$(Were$(c))+" here to introduce it to the world!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>25 And promoReact(1)=0 Then Pop(sWelcome,1) : promoReact(1)=1
  EndIf
  If promoTim>375 And promoTim<675
   Speak(gamLeader,-1)
   Outline(Were$(c)+" very proud of the new material, and "+Lower$(We$(c))+" hope",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   Outline("you'll enjoy it too. If you do, please pick up a copy!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>450 And promoReact(2)=0 Then Pop(sArtReact(2),0) : promoReact(2)=1
  EndIf
  If promoTim>700 Then screenState=1 : keytim=10
 EndIf
 ;tribute
 If no_performed=0 And stage>1 And game=1 And gamSchedule(slot,GetDate())=2
  g=GetGender(labRoster(6,labSize(6)))
  If promoTim>25 And promoTim<325
   Speak(gamLeader,2)
   dayer$="tonight"
   If (stage=2 Or stage=10 Or stage=11) And wAtmos<>3 Then dayer$="today"
   Outline("We're all here "+dayer$+" to honour the life of the late, great",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   Outline(charName$(labRoster(6,labSize(6)))+" - who was sadly taken from us...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>25 And promoReact(1)=0 Then Pop(sArtReact(5),1) : promoReact(1)=1
  EndIf
  If promoTim>375 And promoTim<675
   Speak(gamLeader,2)
   Outline(He$(g)+" was a great artist and an inspiration to us all.",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   Outline("This tribute is our way of saying 'Thank You'...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>450 And promoReact(2)=0 Then Pop(sWelcome,0) : promoReact(2)=1
  EndIf
  If promoTim>700 Then screenState=1 : keytim=10
 EndIf
 ;charity
 If no_performed=0 And stage>1 And game=1 And gamSchedule(slot,GetDate())=3
  g=GetGender(labRoster(6,labSize(6)))
  If promoTim>25 And promoTim<325
   Speak(gamLeader,2)
   dayer$="tonight"
   If (stage=2 Or stage=10 Or stage=11) And wAtmos<>3 Then dayer$="today"
   Outline(Were$(c)+" especially thankful for you coming out "+dayer$+",",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   Outline("because this is no ordinary concert!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>25 And promoReact(1)=0 Then Pop(sWelcome,1) : promoReact(1)=1
  EndIf
  If promoTim>375 And promoTim<675
   Speak(gamLeader,2)
   Outline("We're all here to raise money for charity. With your help,",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   Outline("we'll show the world the true power of music!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>450 And promoReact(2)=0 Then Pop(sArtReact(5),0) : promoReact(2)=1
  EndIf
  If promoTim>700 Then screenState=1 : keytim=10
 EndIf
 ;***************************** MIDDLE TRACK **************************
 If no_performed>0 And no_performed<no_songs-1
  If promoTim>25 And promoTim<325
   Speak(gamLeader,-1)
   Outline("Thank you! Alright, here's the next song that",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   Outline(Lower$(Were$(c))+" going to perform for you...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>50 And promoReact(3)=0 Then Pop(sWelcome,0) : promoReact(3)=1
  EndIf
  If promoTim>350 Then screenState=1 : keytim=10
 EndIf
 ;***************************** PENULTIMATE TRACK **************************
 If no_performed=no_songs-1 And no_songs>1
  If promoTim>25 And promoTim<325
   Speak(gamLeader,-1)
   Outline("Thank you! Alright, "+Lower$(Our$(c))+" time is almost up now",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   Outline("so "+Lower$(Were$(c))+" going to leave you with this track...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim>50 And promoReact(3)=0 Then Pop(sPopReact(2),0) : promoReact(3)=1
  EndIf
  If promoTim>350 Then screenState=1 : keytim=10
 EndIf
 ;***************************** GOODBYE **************************
 If no_performed=>no_songs
  revTotal=(GetNightScore(entNightPop)+GetNightScore(entNightArt))/2
  ;invasion reaction 1
  If promoTim>25 And promoTim<325 And stage=0 And revTotal=1
   Speak(6,0)
   Outline("That was one of the most pathetic performances i've ever seen!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   Outline("Now i understand why you don't have a deal - and never will...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  ;invasion reaction 2
  If promoTim>25 And promoTim<325 And stage=0 And revTotal=2
   Speak(6,0)
   Outline("Well, you didn't exactly rock my world! I admire your guts,",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   Outline("but that simply wasn't good enough for "+labName$(label)+"...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  ;invasion reaction 3
  If promoTim>25 And promoTim<325 And stage=0 And revTotal=3
   Speak(6,1)
   Outline("There's a lot of work to do, but i saw some potential there!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   Outline("Come back later and we'll talk about it some more...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  ;invasion reaction 4
  If promoTim>25 And promoTim<325 And stage=0 And revTotal=4
   Speak(6,2)
   Outline("Hey, that was pretty good! I wouldn't mind signing you up",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   Outline("to see what else you've got! Come back later and we'll talk...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  ;invasion reaction 5
  If promoTim>25 And promoTim<325 And stage=0 And revTotal=5
   Speak(6,2)
   Outline("That was amazing! You could be HUGE with my help!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   Outline("Come back in a minute and we'll talk about a deal...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  ;radio
  If promoTim>25 And promoTim<325 And stage=1
   Speak(6,2)
   Outline("'"+ArtistName$(pChar(gamLeader))+"' everybody! That was great!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   Outline("Thanks for coming in, and good luck with the latest record...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  ;standard
  If promoTim>25 And promoTim<325 And stage>1 And stage<>3 And (game=0 Or gamSchedule(slot,GetDate())=1)
   Speak(gamLeader,-1)
   Outline("OK, that's all from "+Us$(c)+"! You've been a great",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   Outline("audience and "+Lower$(We$(c))+" hope to see you again some time...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  ;in-store
  If promoTim>25 And promoTim<325 And stage=3
   Speak(gamLeader,-1)
   Outline("OK, that's all from "+Us$(c)+". If you want more, simply pick",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   Outline("up a copy of the latest record from this fine store!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  ;tribute
  If promoTim>25 And promoTim<325 And stage>1 And game=1 And gamSchedule(slot,GetDate())=2
   Speak(gamLeader,2)
   Outline("Thanks for the memories, "+charName$(labRoster(6,labSize(6)))+"! And thanks to",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   Outline("everybody in attendance for supporting this great cause...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  ;charity
  If promoTim>25 And promoTim<325 And stage>1 And game=1 And gamSchedule(slot,GetDate())=3
   Speak(gamLeader,2)
   Outline("Thanks for supporting this event, people! Every penny of the",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   Outline("ticket sales will go towards making the world a better place...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  ;night summaries
  If promoTim>50 And promoTim<335  
   If promoReact(9)=0 Then Pop(sPopReact(GetNightScore(entNightPop)),-1) : promoReact(9)=1
   DrawImage gStars(GetNightScore(entNightPop)),350,100
  EndIf
  If promoTim>60 And promoTim<335   
   If promoReact(10)=0 Then Pop(sArtReact(GetNightScore(entNightArt)),-1) : promoReact(10)=1
   DrawImage gHearts(GetNightScore(entNightArt)),450,100
  EndIf
  If (promoTim>200 And stage>1) Or (promoTim>250 And stage=1) Then camType=11
  If promoTim>400 Or (promoTim>350 And stage=0) Then go=1
 EndIf
End Function

;SWITCH SPEAKERS
Function Speak(cyc,expression)
 speaker=cyc : camFoc=cyc : camType=1
 pSpeaking(cyc)=1
 ;expression
 If expression=-1 Then pEyes(cyc)=charEyes(pChar(cyc)) Else pEyes(cyc)=expression
 ;subtitle background
 If optSubtitles>0 Then Color 0,0,0 : Rect 0,480,805,125,1
End Function

;FACIAL EXPRESSIONS
Function FacialExpressions(cyc)
 ;mouth expressions
 If pSpeaking(cyc)=1 Or pSpeaking(cyc)=2
  randy=Rnd(0,3)
  If randy=0 And pSpeaking(cyc)=1 Then pSpeaker(cyc)=Rnd(-2,5) ;talk
  randy=Rnd(0,2)
  If randy=0 And pSpeaking(cyc)=2 Then pSpeaker(cyc)=Rnd(-1,5) ;sing
  If pSpeaker(cyc)<0 Then pSpeaker(cyc)=0
  EntityTexture FindChild(p(cyc),"Head"),tMouth(pSpeaker(cyc)),0,4
 EndIf
 If (pSpeaking(cyc)=0 Or pSpeaking(cyc)>2) And pSpeaker(cyc)>0
  pSpeaker(cyc)=0
  EntityTexture FindChild(p(cyc),"Head"),tMouth(0),0,4
 EndIf
 ;eye expressions
 randy=Rnd(0,15)
 If songPlay>0 And songPlay<10 Then randy=0
 If randy=0 And pSpeaking(cyc)=2
  pEyes(cyc)=Rnd(0,2)
  If songTone(slot,gamAlbum(slot),songFoc)=0 Then pEyes(cyc)=Rnd(-3,1)
  If songTone(slot,gamAlbum(slot),songFoc)=2 Then pEyes(cyc)=Rnd(1,5)
 EndIf
 If pSpeaking(cyc)=0 Then pEyes(cyc)=charEyes(pChar(cyc))
 If pEyes(cyc)<0 Then pEyes(cyc)=0
 If pEyes(cyc)>2 Then pEyes(cyc)=2
 EntityTexture FindChild(p(cyc),"Head"),tEyes(pEyes(cyc)),0,5 
End Function

;BECOME ENEMIES
Function BecomeEnemies(char,v)
 charEnemy(char)=v
 charEnemy(v)=char
 If charFriend(char)=v Then charFriend(char)=0
 If charFriend(v)=char Then charFriend(v)=0
End Function

;BECOME FRIENDS
Function BecomeFriends(char,v)
 charFriend(char)=v
 charFriend(v)=char
 If charEnemy(char)=v Then charEnemy(char)=0
 If charEnemy(v)=char Then charEnemy(v)=0
End Function

;GET GENDER
Function GetGender(char) ;0=male, 1=female
 value=0
 If charModel(char)=>9 Then value=1
 Return value
End Function

;GET ARTISTIC CONTEXT
Function GetContext(char) ;0=solo artist, 1=band
 value=0
 If charBand(char)>0 And charBandSize(charBand(char))>1 Then value=1
 ;identify solo artists
 If charBand(char)>0
  visibles=0
  For count=1 To labSize(charLabel(char))
   guy=labRoster(charLabel(char),count)
   If charBand(guy)=charBand(char) And charRole(guy)>0 And charVacant(guy)=0 Then visibles=visibles+1
  Next
  If visibles=1 Then value=0
 EndIf
 Return value
End Function

;CONTEXTULAIZE ARTIST'S NAME
Function ArtistName$(char)
 ;get context
 context=GetContext(char)
 ;find leader
 If game=1 And charBand(char)=gamStar(slot)
  leader=0
  For count=1 To 5
   If gamChar(slot,count)>0 And charRole(gamChar(slot,count))>0 Then leader=gamChar(slot,count)
  Next
  If leader=0 Then leader=gamStar(slot)
 Else
  leader=char
 EndIf
 ;use context
 If context=0 Then namer$=charName$(leader)
 If context=1 Then namer$=charBandName$(charBand(char))
 Return namer$
End Function

;STAGE REFERENCE (for reviews)
Function StageReference$(venue)
 If venue=0 Then namer$="an office"
 If venue=1 Then namer$="a radio station"
 If venue=2 Then namer$="the city centre"
 If venue=3 Then namer$="a record store"
 If venue=4 Then namer$="a bar"
 If venue=5 Then namer$="a nightclub"
 If venue=6 Then namer$="a TV show"
 If venue=7 Then namer$="a concert hall"
 If venue=8 Then namer$="a wrestling arena" 
 If venue=9 Then namer$="a stadium"
 If venue=10 Then namer$="an outdoor venue"
 If venue=11 Then namer$="a seaside resort"
 Return namer$
End Function

;CROWD REFERENCE (for reviews)
Function CrowdReference$()
 namer$="a non-existent crowd"
 If gamAttendance(slot)>0 Then namer$="a small crowd of "+GetFigure$(gamAttendance(slot))
 If gamAttendance(slot)=>1000 Then namer$="a substantial crowd of "+GetFigure$(gamAttendance(slot))
 If gamAttendance(slot)=>10000 Then namer$="a mighty crowd of "+GetFigure$(gamAttendance(slot))
 If gamAttendance(slot)=>50000 Then namer$="an enormous crowd of "+GetFigure$(gamAttendance(slot))
 If stage=1 Then namer$="millions of listeners"
 Return namer$
End Function

;GENERATE SONG NAME
Function GetSongName$()
 randy=Rnd(1,70)
 If randy=1 Then namer$="I Ain't Gonna Front"
 If randy=2 Then namer$="Never Gonna Front"
 If randy=3 Then namer$="Rockstar Ate My Hamster"
 If randy=4 Then namer$="Girls Are Funny"
 If randy=5 Then namer$="Boys Are Stupid"
 If randy=6 Then namer$="Look Who's Talking"
 If randy=7 Then namer$="She Said No More"
 If randy=8 Then namer$="Pimpin' Ain't Easy"
 If randy=9 Then namer$="Figure Of Fun"
 If randy=10 Then namer$="Dirty Little Bastard"
 If randy=11 Then namer$="Wishing For Peace"
 If randy=12 Then namer$="Show Me The Money"
 If randy=13 Then namer$="Wrestling With The Truth"
 If randy=14 Then namer$="Sure Shot"
 If randy=15 Then namer$="Shame About The Face"
 If randy=16 Then namer$="Dancing In The Dark"
 If randy=17 Then namer$="Get Up & Get Out"
 If randy=18 Then namer$="One Night Stand"
 If randy=19 Then namer$="Million Dollar Man"
 If randy=20 Then namer$="Caught Up In The Ropes"
 If randy=21 Then namer$="Let Me Ride"
 If randy=22 Then namer$="Shake That Ass"
 If randy=23 Then namer$="Hall Of Fame"
 If randy=24 Then namer$="That's A Good Look"
 If randy=25 Then namer$="Twelve-Twenty Skive"
 If randy=26 Then namer$="Gimme What's Mine"
 If randy=27 Then namer$="Gimme That Ass"
 If randy=28 Then namer$="Hometown Hero"
 If randy=29 Then namer$="Gonna Be A Great Day"
 If randy=30 Then namer$="Follow The Blueprint"
 If randy=31 Then namer$="Cast The First Stone"
 If randy=32 Then namer$="Dangerous Girl"
 If randy=33 Then namer$="Suicide Kings"
 If randy=34 Then namer$="Under Development"
 If randy=35 Then namer$="Wonder Pussy"
 If randy=36 Then namer$="Let Me In"
 If randy=37 Then namer$="She Meant Nothing"
 If randy=38 Then namer$="Seven Figure Jig"
 If randy=39 Then namer$="Locked Down"
 If randy=40 Then namer$="Having It All"
 If randy=41 Then namer$="Window Pains"
 If randy=42 Then namer$="Nothing Comes Easy"
 If randy=43 Then namer$="Hiding In The Bushes"
 If randy=44 Then namer$="Fly Like A Bird"
 If randy=45 Then namer$="Show Me The Way"
 If randy=46 Then namer$="Snakes And Ladders"
 If randy=47 Then namer$="Kiss And Tell"
 If randy=48 Then namer$="Dazed And Confused"
 If randy=49 Then namer$="Pushed To The Edge"
 If randy=50 Then namer$="Famous For 15 Minutes"
 If randy=51 Then namer$="This Means War"
 If randy=52 Then namer$="Life In The Country"
 If randy=53 Then namer$="Car Bomb"
 If randy=54 Then namer$="Doctor In The House"
 If randy=55 Then namer$="Role Play"
 If randy=56 Then namer$="Dance Until The Dawn"
 If randy=57 Then namer$="Bling Bling"
 If randy=58 Then namer$="Penthouse Party"
 If randy=59 Then namer$="Help The World"
 If randy=60 Then namer$="Stone Cold"
 If randy=61 Then namer$="Eyes Wide Open"
 If randy=62 Then namer$="Risky Business"
 If randy=63 Then namer$="A Few Good Women"
 If randy=64 Then namer$="Family Comes First"
 If randy=65 Then namer$="Temper Temper"
 If randy=66 Then namer$="Seeing Double"
 If randy=67 Then namer$="Under The Sun"
 If randy=68 Then namer$="Born To Do This"
 If randy=69 Then namer$="Who's The Best?"
 If randy=70 Then namer$="Window Stains"
 Return namer$
End Function

;GENERATE BAND NAME
Function GetBandName$()
 randy=Rnd(1,20)
 If randy=1 Then namer$="Kiss & Tell"
 If randy=2 Then namer$="The Truth"
 If randy=3 Then namer$="Power Display"
 If randy=4 Then namer$="The Sonar System"
 If randy=5 Then namer$="Shadow Runners"
 If randy=6 Then namer$="Rainbow"
 If randy=7 Then namer$="Cell Mates"
 If randy=8 Then namer$="Animal Farm"
 If randy=9 Then namer$="The Blueprints"
 If randy=10 Then namer$="Mind Benders"
 If randy=11 Then namer$="Under The Sun"
 If randy=12 Then namer$="Cocktail"
 If randy=13 Then namer$="The Sugar Lumps"
 If randy=14 Then namer$="Fashion Parade"
 If randy=15 Then namer$="Full Of Chic"
 If randy=16 Then namer$="God Squad"
 If randy=17 Then namer$="Unbreakable"
 If randy=18 Then namer$="The Warriors"
 If randy=19 Then namer$="The Heart Beats"
 If randy=20 Then namer$="Ambition Ammunition"
 Return namer$
End Function