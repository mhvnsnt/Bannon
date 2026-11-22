;//////////////////////////////////////////////////////////////////////////////
;------------------------------ POPSCENE 2: REVIEWS ---------------------------
;//////////////////////////////////////////////////////////////////////////////

;------------------------------------------------------------------------------
;//////////////////////////// 31-33. REVIEWS //////////////////////////////////
;------------------------------------------------------------------------------
Function Review() ;31=single, 32=album, 33=performance
;reload press photo
If screen=33
 gPressPhoto=LoadImage("Graphics/Articles/Photo.bmp")
 MaskImage gPressPhoto,255,0,255
EndIf
;calculate score
If screen=31 ;singles
 revPop=songPop(gamAlbum,albumRelease(gamAlbum))
 revArt=songArt(gamAlbum,albumRelease(gamAlbum))
EndIf
If screen=32 ;albums
 revPop=GetAlbumScore(gamAlbum,1)
 revArt=GetAlbumScore(gamAlbum,2)
EndIf
If screen=33 ;performances
 revPop=GetNightScore(entNightPop)
 revArt=GetNightScore(entNightArt)
EndIf
;combine scores
revTotal=revPop+(revArt*2)
If screen=31 Then revTotal=Floor(Float#(revTotal)/2.8)
If screen=>32 Then revTotal=Floor(Float#(revTotal)/2.6)
If revTotal<1 Then revTotal=1
If revTotal>5 Then revTotal=5
;get reviewer!
randy=Rnd(1,10)
If randy=1 Then reviewer$="John Osborne"
If randy=2 Then reviewer$="Dan Walker"
If randy=3 Then reviewer$="Gareth May"
If randy=4 Then reviewer$="Paul Epton"
If randy=5 Then reviewer$="Stewart Dearden"
If randy=6 Then reviewer$="Leon O'Mahoney"
If randy=7 Then reviewer$="Gordan Chan"
If randy=8 Then reviewer$="Kevin Vessey"
If randy=9 Then reviewer$="Rachel Cox"
If randy=10 Then reviewer$="Duncan Heath"
;vary text choices
revRouteA=Rnd(0,2)
revRouteB=Rnd(0,2)
revRouteC=Rnd(0,2)
;affect sales
If screen=33 And albumRelease(gamAlbum)>0 ;And arenaLocation=4
 If albumRelease(gamAlbum)=>1 And albumRelease(gamAlbum)=<14 And songPlayed(albumRelease(gamAlbum))>0 ;single sales
  n=albumRelease(gamAlbum)
  If revPop=1 Then songPopValue(gamAlbum,n)=songPopValue(gamAlbum,n)-2
  If revPop=2 Then songPopValue(gamAlbum,n)=songPopValue(gamAlbum,n)-1 
  If revPop=4 Then songPopValue(gamAlbum,n)=songPopValue(gamAlbum,n)+1 
  If revPop=5 Then songPopValue(gamAlbum,n)=songPopValue(gamAlbum,n)+2 
  If revArt=1 Then songArtValue(gamAlbum,n)=songArtValue(gamAlbum,n)-2
  If revArt=2 Then songArtValue(gamAlbum,n)=songArtValue(gamAlbum,n)-1 
  If revArt=4 Then songArtValue(gamAlbum,n)=songArtValue(gamAlbum,n)+1 
  If revArt=5 Then songArtValue(gamAlbum,n)=songArtValue(gamAlbum,n)+2
  If arenaLocation=3 Or arenaLocation=4 Or arenaLocation=14
   songPopValue(gamAlbum,n)=songPopValue(gamAlbum,n)+1 
   songArtValue(gamAlbum,n)=songArtValue(gamAlbum,n)+1
  EndIf
 EndIf 
 If albumRelease(gamAlbum)=99 ;album sales
  If revPop=1 Then albumPopValue(gamAlbum)=albumPopValue(gamAlbum)-2
  If revPop=2 Then albumPopValue(gamAlbum)=albumPopValue(gamAlbum)-1
  If revPop=4 Then albumPopValue(gamAlbum)=albumPopValue(gamAlbum)+1
  If revPop=5 Then albumPopValue(gamAlbum)=albumPopValue(gamAlbum)+2
  If revArt=1 Then albumArtValue(gamAlbum)=albumArtValue(gamAlbum)-2
  If revArt=2 Then albumArtValue(gamAlbum)=albumArtValue(gamAlbum)-1
  If revArt=4 Then albumArtValue(gamAlbum)=albumArtValue(gamAlbum)+1
  If revArt=5 Then albumArtValue(gamAlbum)=albumArtValue(gamAlbum)+2 
  If arenaLocation=3 Or arenaLocation=4 Or arenaLocation=14
   albumPopValue(gamAlbum)=albumPopValue(gamAlbum)+1 
   albumArtValue(gamAlbum)=albumArtValue(gamAlbum)+1
  EndIf
 EndIf
EndIf
;CHARACTER CHANGES
For cyc=1 To 5
 char=charRoster(gamChar,cyc)
 If char>0
  ;reset values
  ResetOldValues(char)
  ResetNewValues(char)
  ;entertainment effects
  If (pRole(cyc)>0 And charVacant(char)=0) Or screen<>33
   If screen=33 Then limit=1 Else limit=0
   If revPop=1 Then charNewPopularity(char)=charNewPopularity(char)+PursueValue(charPopularity(char),50,limit) 
   If revPop=2 Then charNewPopularity(char)=charNewPopularity(char)+PursueValue(charPopularity(char),65,limit)
   If revPop=3 Then charNewPopularity(char)=charNewPopularity(char)+PursueValue(charPopularity(char),75,limit)
   If revPop=4 Then charNewPopularity(char)=charNewPopularity(char)+PursueValue(charPopularity(char),85,limit)
   If revPop=5 Then charNewPopularity(char)=charNewPopularity(char)+PursueValue(charPopularity(char),100,limit)
   ;artistic effects
   If revArt=1 Then charNewReputation(char)=charNewReputation(char)+PursueValue(charReputation(char),50,limit) 
   If revArt=2 Then charNewReputation(char)=charNewReputation(char)+PursueValue(charReputation(char),65,limit)
   If revArt=3 Then charNewReputation(char)=charNewReputation(char)+PursueValue(charReputation(char),75,limit)
   If revArt=4 Then charNewReputation(char)=charNewReputation(char)+PursueValue(charReputation(char),85,limit)
   If revArt=5 Then charNewReputation(char)=charNewReputation(char)+PursueValue(charReputation(char),100,limit)
   ;psychological effects
   If charNewPopularity(char)>charOldPopularity(char) Then charNewHappiness(char)=charNewHappiness(char)+1
   If charNewPopularity(char)<charOldPopularity(char) Then charNewHappiness(char)=charNewHappiness(char)-1
   If charNewReputation(char)>charOldReputation(char) Then charNewAttitude(char)=charNewAttitude(char)+1
   If charNewReputation(char)<charOldReputation(char) Then charNewAttitude(char)=charNewAttitude(char)-1
   ;high profile effects
   If screen=33 And (arenaLocation=3 Or arenaLocation=4 Or arenaLocation=14 Or arenaLocation=18) 
    If charNewPopularity(char)<charOldPopularity(char) Then charNewPopularity(char)=charNewPopularity(char)-1 
    If charNewPopularity(char)>charOldPopularity(char) Then charNewPopularity(char)=charNewPopularity(char)+1
    If charNewReputation(char)<charOldReputation(char) Then charNewReputation(char)=charNewReputation(char)-1
    If charNewReputation(char)>charOldReputation(char) Then charNewReputation(char)=charNewReputation(char)+1
    charNewHappiness(char)=charNewHappiness(char)+1
   EndIf 
   ;charity bonus
   If screen=33 And (gamSchedule(gamDate)=2 Or gamSchedule(gamDate)=3)
    charNewPopularity(char)=charNewPopularity(char)+1
    charNewReputation(char)=charNewReputation(char)+1
    charNewAttitude(char)=charNewAttitude(char)+1
    charNewHappiness(char)=charNewHappiness(char)+1
   EndIf
   ;clock sabotage
   If charNewPopularity(char)<charOldPopularity(char) And charNewReputation(char)<charOldReputation(char) And charNewPopularity(char)<90 And charNewReputation(char)<90
    charAgreement(char,6)=1
   EndIf
   ;stage skill developments
   If screen=33
    charNewPerform(char)=charNewPerform(char)+Rnd(-1,1)
    charNewTalent(char)=charNewTalent(char)+Rnd(-1,1)
   EndIf
  EndIf 
  ;backstage skill developments
  If screen<>33
   charNewProduce(char)=charNewProduce(char)+Rnd(-1,1)
   charNewWriting(char)=charNewWriting(char)+Rnd(-1,1) 
  EndIf
  ;limit changes
  CheckNewValues(char)
 EndIf
Next
;frame rating
timer=CreateTimer(30)
;MAIN LOOP
foc=9 : cyc=0
go=0 : gotim=-30 : keytim=0
While go=0

 Cls
 frames=WaitTimer(timer)
 For framer=1 To frames
	
	;timers
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PROCESS
    gotim=gotim+1
	If gotim>20 And keytim=0
	 ;find next subject
	 If (foc=9 Or charRoster(gamChar,cyc)=0) And cyc=<5 
	  Repeat 
	   cyc=cyc+1
	  Until charRoster(gamChar,cyc)>0 Or cyc>5
	  PlaySound sMenuSelect : foc=1 : keytim=30 : gotim=0
	 EndIf
	 ;administer changes
	 If cyc=>1 And cyc=<5 
	  AlterStats(charRoster(gamChar,cyc))
	  If keytim>2 And foc=<8
	   If KeyDown(1) Or MouseDown(1) Then keytim=2 ;speed up
	  EndIf
	 EndIf
	 ;leave
	 If cyc=6 And keytim=0
	  If KeyDown(1) Or MouseDown(1) Then go=1
	 EndIf
	EndIf
	;reaction
	If gotim=-10 Then PlaySound sPaper
	If gotim=-5 
	 ProduceSound(0,sPopReact(revPop),0,0.5)
	 ProduceSound(0,sArtReact(revArt),0,0.5)  
    EndIf
	
 UpdateWorld
 Next 
 RenderWorld 1

 ;DISPLAY
 DrawImage gBackground,rX#(400),rY#(300) 
 DrawImage gLogo(2),rX#(400),rY#(65) 
 ;show profiles
 If cyc=>1 And cyc=<5 
  DrawProfile(charRoster(gamChar,cyc))
  If gotim>10 Then HighlightStats(charRoster(gamChar,cyc))
 EndIf
 If cyc=6 Then DrawBandProfile(gamChar)
 ;--------- REVIEWS ----------------
 ;get context
 c=GetContext(gamChar)
 g=-1
 For count=1 To 5
  char=charRoster(gamChar,count)
  If charRole(char)>0 And charVacant(char)=0 Then g=GetGender(char)
 Next
 If g=-1 Then g=GetGender(gamChar)
 If c=1 Then g=2
 ;SHOW MAGAZINE
 If gotim>-10
  ;standard material
  x=rX#(400) : y=rY#(380)
  DrawImage gMagazine,x,y
  SetFont fontNews(0) : Color 100,100,100
  Text x-270,y-205,"Popscene Magascene",0,1
  Text x,y-205,DescribeDate$(gamDate,gamYear),1,1 
  Color 50,50,50 : Rect x-247,y-135,255,2,1
  Color 150,150,150 : Rect x-247,y-131,260,1,1 
  ;31. SINGLE REVIEW
  If screen=31
   ;page header
   SetFont fontNews(0) : Color 100,100,100
   Text 625,y-205,"reviews@popscene.com",1,1
   SetFont fontNews(10) : Color 100,10,10
   Text x-248,y-156,"Single Reviews",0,1
   ;article header
   DrawImage albumPhoto(gamAlbum),x+145,y-45
   Color 0,0,0 : Rect x+70,y-120,150,150,0
   Color 100,100,100 : Rect x+68,y-122,154,154,0
   SetFont fontNews(1) : Color 50,50,50
   Text x-235,y-97,reviewer$+" takes a look at the",0,1
   Text x-235,y-82,"latest single releases:",0,1
   SetFont fontNews(5) : Color 0,0,0
   Text x-235,y-57,ArtistName$(gamChar),0,1
   SetFont fontNews(3) : Color 130,0,0
   Text x-234,y-36,songTitle$(gamAlbum,albumRelease(gamAlbum)),0,1
   SetFont fontNews(1) : Color 100,100,100
   Text x-233,y-19,fedName$(charFed(gamChar)),0,1
   DrawImage gPopRating(revTotal),x-190,y+4
   ;intro comments
   SetFont fontNews(2) : Color 0,0,0
   Text x+5,y+55,"'"+songTitle$(gamAlbum,albumRelease(gamAlbum))+"' is the latest single from "+ArtistName$(gamChar)+"'s",1,1
   Text x+5,y+77,"forthcoming album, '"+albumTitle$(gamAlbum)+"'...",1,1
   ;review thread 1
   If revPop=1 And revArt=1
    Text x+5,y+106,"Hopefully it'll be the last! This is a deeply tedious piece of music.",1,1
    Text x+5,y+128,"It's totally devoid of musical talent and brings shame on the art form.",1,1
    Text x+5,y+150,"If "+Lower$(He$(g))+" didn't have a 'criminal record' before, "+Lower$(He$(g))+" certainly "+Lower$(Have$(c))+" one now!",1,1
   EndIf
   If revPop=1 And revArt=2
    Text x+5,y+106,"This is a thoroughly lifeless song that's painful to listen to,",1,1
    Text x+5,y+128,"and there's barely enough substance to drag it out of the gutter.",1,1
    Text x+5,y+150,"Even diehard fans are advised to steer well clear of this mess.",1,1
   EndIf
   If revPop=1 And revArt=3
    Text x+5,y+106,"A classic case of a half-decent idea being torn to shreds by a",1,1
    Text x+5,y+128,"distinct lack of effort! It's as though they WANT to bore us.",1,1
    Text x+5,y+150,"Be careful what you wish for, because you may just get it.",1,1
   EndIf
   If revPop=1 And revArt=4
    Text x+5,y+106,"This song has actually got a lot of heart. How galling, then,",1,1
    Text x+5,y+128,"that you can barely hear it beating due to the lack of life!",1,1
    Text x+5,y+150,"As it is, all we're left with is some pretentious nonsense.",1,1
   EndIf
   If revPop=1 And revArt=5
    Text x+5,y+106,"You can't fault the artistry in this masterfully composed song!",1,1
    Text x+5,y+128,"Unfortunately, you can't advise anybody to listen to it either.",1,1
    Text x+5,y+150,"It's so incredibly dour that its qualities are doomed to be ignored.",1,1
   EndIf
   ;review thread 2
   If revPop=2 And revArt=1
    Text x+5,y+106,"The music industry could do without mindless nonsense like this.",1,1
    Text x+5,y+128,"Especially when it's so humourless that it can't even be taken as",1,1
    Text x+5,y+150,"a 'joke'! All we can do is ignore it and hope that it goes away.",1,1
   EndIf
   If revPop=2 And revArt=2
    Text x+5,y+106,"This single isn't a total disaster, but nor does it have anything",1,1
    Text x+5,y+128,"to recommend it. It's not fun to listen to and has very little to say.",1,1
    Text x+5,y+150,He$(g)+" shouldn't have bothered recording it - let alone releasing it!",1,1
   EndIf
   If revPop=2 And revArt=3
    Text x+5,y+106,"This is one of those frustrating songs that threatens to be",1,1
    Text x+5,y+128,"half-decent and then falls down at the last hurdle. It's not",1,1
    Text x+5,y+150,"bad, but nor is it good enough to warrant your attention.",1,1
   EndIf
   If revPop=2 And revArt=4
    Text x+5,y+106,"There's a definite quality to this song, but it's one of those",1,1
    Text x+5,y+128,"awkward releases that doesn't fight hard enough to be heard.",1,1
    Text x+5,y+150,"As it is, I'm afraid to say it sails too close to being 'boring'.",1,1
   EndIf
   If revPop=2 And revArt=5
    Text x+5,y+106,"This is an absolutely beautiful piece of music that has a lot",1,1
    Text x+5,y+128,"to say. Unfortunately, it's so lifeless that few will stick around",1,1
    Text x+5,y+150,"to listen! It's just too elitist to be considered truly great.",1,1
   EndIf
   ;review thread 3
   If revPop=3 And revArt=1
    Text x+5,y+106,"It's trash like this that's ruining the music industry,",1,1
    Text x+5,y+128,"Yes, it's somewhat amusing - but it's so incredibly childish!",1,1
    Text x+5,y+150,"Tap your foot to it, and then stamp on the damn thing.",1,1
   EndIf
   If revPop=3 And revArt=2
    Text x+5,y+106,"It's this kind of predictable nonsense that makes my job a chore!",1,1
    Text x+5,y+128,"The same old story of a fairly entertaining track with very little",1,1
    Text x+5,y+150,"to say. It belongs on the radio - not in your record collection.",1,1
   EndIf
   If revPop=3 And revArt=3
    Text x+5,y+106,"This is a good track and would make a welcome addition to most",1,1
    Text x+5,y+128,"albums. But would you really pick this song to represent you?",1,1
    Text x+5,y+150,"If this is the best they can do then the future looks bleak.",1,1
   EndIf
   If revPop=3 And revArt=4
    Text x+5,y+106,"This is an agreeable song that's noticeably well-made",1,1
    Text x+5,y+128,"and has enough pep to appeal to the public at large.",1,1
    Text x+5,y+150,"It deserves to succeed and, with a bit of luck, it will.",1,1
   EndIf
   If revPop=3 And revArt=5
    Text x+5,y+106,"The inspirational content of this song promises greatness,",1,1
    Text x+5,y+128,"but there's no quite enough energy to bring it out of the shadows.",1,1
    Text x+5,y+150,"It may not be a hit, but you'll be hearing it for a long time.",1,1
   EndIf
   ;review thread 4
   If revPop=4 And revArt=1
    Text x+5,y+106,"A brainless song like this deserves to fail, but one",1,1
    Text x+5,y+128,"suspects that catchy tune will grip us all soon enough!",1,1
    Text x+5,y+150,"Let it wash over you. It won't be around for long.",1,1
   EndIf
   If revPop=4 And revArt=2
    Text x+5,y+106,"This is a very enjoyable track, and doesn't fall into the",1,1
    Text x+5,y+128,"trap of being completely devoid of substance. It's no work",1,1
    Text x+5,y+150,"of genius though, and may not be around long enough to matter.",1,1
   EndIf
   If revPop=4 And revArt=3
    Text x+5,y+106,"This is a perfectly entertaining piece of music, and there's",1,1
    Text x+5,y+128,"just enough content to ensure you're not ashamed to like it!",1,1
    Text x+5,y+150,"It deserves to make an impact and one suspects it will.",1,1
   EndIf
   If revPop=4 And revArt=4
    Text x+5,y+106,"What a relief to find a well-made piece of music that doesn't",1,1
    Text x+5,y+128,"forget to keep us entertained! This is good stuff and gives",1,1
    Text x+5,y+150,"you plenty of reasons to listen. I'm sure a lot of people will.",1,1
   EndIf
   If revPop=4 And revArt=5
    Text x+5,y+106,"This is an absolutely fantastic composition that stirs the soul!",1,1
    Text x+5,y+128,"Fortunately, its message is kept alive by a decent energy level too.",1,1
    Text x+5,y+150,"It's gonna be around for a long time and you'll enjoy every second.",1,1
   EndIf
   ;review thread 5
   If revPop=5 And revArt=1
    Text x+5,y+106,"Resistance is futile! Yes, this is a musical shambles - but",1,1
    Text x+5,y+128,"you can't argue with that mesmerizing melody. Enjoy it while",1,1
    Text x+5,y+150,"it lasts. The joke will wear thin sooner rather than later.",1,1
   EndIf
   If revPop=5 And revArt=2
    Text x+5,y+106,"This is a lively piece of music that grabs your attention.",1,1
    Text x+5,y+128,"Unfortunately, it doesn't offer a lot once it has it and you're",1,1
    Text x+5,y+150,"left feeling disappointed. Great fun, but nothing more.",1,1
   EndIf
   If revPop=5 And revArt=3
    Text x+5,y+106,"This song won't exactly change your life, but it does deserve",1,1
    Text x+5,y+128,"a place in any record collection. That spine-tingling energy",1,1
    Text x+5,y+150,"is what music is all about, so just dive in and enjoy!",1,1
   EndIf
   If revPop=5 And revArt=4
    Text x+5,y+106,"It's not often that an irresistable tune is backed up by a",1,1
    Text x+5,y+128,"fine sense of artistry, but that's exactly what we have here",1,1
    Text x+5,y+150,"with this impressive track! It deserves to be a major hit.",1,1
   EndIf
   If revPop=5 And revArt=5
    Text x+5,y+106,"This is an absolute classic that we'll be listening to years",1,1
    Text x+5,y+128,"from now! Even the most miserable cynic will be caught up in",1,1
    Text x+5,y+150,"its spell. Songs like this are what music was invented for.",1,1
   EndIf
  EndIf
  ;32. ALBUM REVIEW
  If screen=32
   ;page header
   SetFont fontNews(0) : Color 100,100,100
   Text x+225,y-205,"reviews@popscene.com",1,1
   SetFont fontNews(10) : Color 100,10,100
   Text x-248,y-156,"Album Reviews",0,1
   ;article header
   DrawImage albumPhoto(gamAlbum),x+145,y-45
   Color 0,0,0 : Rect x+70,y-120,150,150,0
   Color 100,100,100 : Rect x+68,y-122,154,154,0
   SetFont fontNews(1) : Color 50,50,50
   Text x-235,y-97,reviewer$+" takes a look at the",0,1
   Text x-235,y-82,"latest albums on the market:",0,1
   SetFont fontNews(5) : Color 0,0,0
   Text x-235,y-57,ArtistName$(gamChar),0,1
   SetFont fontNews(3) : Color 130,0,0
   Text x-234,y-36,albumTitle$(gamAlbum),0,1
   SetFont fontNews(1) : Color 100,100,100
   Text x-233,y-19,fedName$(charFed(gamChar)),0,1
   DrawImage gPopRating(revTotal),x-190,y+4
   ;intro comments
   SetFont fontNews(2) : Color 0,0,0
   Text x+5,y+55,ArtistName$(gamChar)+" "+Are$(c)+" finally out of the studio and into",1,1
   Text x+5,y+77,"the stores with "+Lower$(His$(g))+" new album, '"+albumTitle$(gamAlbum)+"'...",1,1
   ;review thread 1
   If revPop=1 And revArt=1
    Text x+5,y+106,"It could be "+Lower$(His$(g))+" last! There's not a single hit to be found here.",1,1
    Text x+5,y+128,"It's like the opposite of a 'Greatest Hits' package, whereby",1,1
    Text x+5,y+150,"every track has been hand-picked for its sheer awfulness.",1,1
   EndIf
   If revPop=1 And revArt=2
    Text x+5,y+106,"This is a pitiful collection of songs - none of which offer",1,1
    Text x+5,y+128,"any entertainment. One or two tracks have the potential to",1,1
    Text x+5,y+150,"mean something, but even those are drowned out by the dross.",1,1
   EndIf
   If revPop=1 And revArt=3
    Text x+5,y+106,"This album has some nice ideas and tries to be different,",1,1
    Text x+5,y+128,"but it ultimately falls down at the complete lack of fun.",1,1
    Text x+5,y+150,"An album needs stand-out tracks, and this simply has none.",1,1
   EndIf
   If revPop=1 And revArt=4
    Text x+5,y+106,"The music industry could do without this pretentious nonsense.",1,1
    Text x+5,y+128,"Yes, it's all very well written and composed - but it comes in",1,1
    Text x+5,y+150,"such a lifeless package that listening to it is torture.",1,1
   EndIf
   If revPop=1 And revArt=5
    Text x+5,y+106,"This is a potential masterpiece, with plenty of interesting ideas",1,1
    Text x+5,y+128,"vying to be heard. Unfortunately, very few people will bother because",1,1
    Text x+5,y+150,"the dour music fails to grab your attention in the first place.",1,1
   EndIf
   ;review thread 2
   If revPop=2 And revArt=1
    Text x+5,y+106,"Here we have yet another trashy album, devoid of sentiment.",1,1
    Text x+5,y+128,"It's not without the odd interesting track, but even diehard",1,1
    Text x+5,y+150,"will struggle to listen all the way through to the end.",1,1
   EndIf
   If revPop=2 And revArt=2
    Text x+5,y+106,"It's hard to recommend an album when it doesn't hold together",1,1
    Text x+5,y+128,"as an overall experience, and that's exactly the problem here.",1,1
    Text x+5,y+150,"There are no highs, no lows - and no reason to listen.",1,1
   EndIf
   If revPop=2 And revArt=3
    Text x+5,y+106,"A lot of thought has gone into this collection of songs,",1,1
    Text x+5,y+128,"but it's let down by a half-hearted attempt to entertain.",1,1
    Text x+5,y+150,"That being the case, very few people will give it a chance.",1,1
   EndIf
   If revPop=2 And revArt=4
    Text x+5,y+106,"This is a complex album with plenty of food for thought.",1,1
    Text x+5,y+128,"Unfortunately, the spark isn't quite there and listening",1,1
    Text x+5,y+150,"soon becomes a chore. It won't convert many new fans.",1,1
   EndIf
   If revPop=2 And revArt=5
    Text x+5,y+106,"Artistically speaking, this is a masterful album that tries",1,1
    Text x+5,y+128,"new things and does it well. However, it comes at the expense",1,1
    Text x+5,y+150,"of fun - very little of which can be found in these songs.",1,1
   EndIf
   ;review thread 3
   If revPop=3 And revArt=1
    Text x+5,y+106,"Gibberish like this sums up everything people hate about the",1,1
    Text x+5,y+128,"music industry. A talentless act throwing together enough",1,1
    Text x+5,y+150,"'popular' songs to shift units. Let's hope it's not too many.",1,1
   EndIf
   If revPop=3 And revArt=2
    Text x+5,y+106,"This is a fairly enjoyable album that throws up the odd hit.",1,1
    Text x+5,y+128,"Unfortunately, the musical side of things is somewhat lacking.",1,1
    Text x+5,y+150,"It's good while it lasts, but you definitely won't treasure it.",1,1
   EndIf
   If revPop=3 And revArt=3
    Text x+5,y+106,"This is a perfectly fine album that works hard to tick all the",1,1
    Text x+5,y+128,"boxes and please every music fan. That's also its downfall as",1,1
    Text x+5,y+150,"the lack of focus prevents anything special shining through.",1,1
   EndIf
   If revPop=3 And revArt=4
    Text x+5,y+106,"Here we have a collection of songs that give you something",1,1
    Text x+5,y+128,"to think about without neglecting your thirst for music!",1,1
    Text x+5,y+150,"There are just enough hits to ensure the message gets heard.",1,1
   EndIf
   If revPop=3 And revArt=5
    Text x+5,y+106,"The is an absolutely inspirational album that's overflowing with",1,1
    Text x+5,y+128,"carefully crafted masterpieces! The sense fun pales by comparison",1,1
    Text x+5,y+150,"though, which may prevent it from tasting the success is deserves.",1,1
   EndIf
   ;review thread 4
   If revPop=4 And revArt=1
    Text x+5,y+106,"This brainless cocktail of songs doesn't deserve your respect,",1,1
    Text x+5,y+128,"but there are enough hits to arouse a little bit of curiosity.",1,1
    Text x+5,y+150,"You won't admit to liking it, but secretly you will!",1,1
   EndIf
   If revPop=4 And revArt=2
    Text x+5,y+106,"This is a lively album that sucks you in from the start,",1,1
    Text x+5,y+128,"but the lack of substance is jarring and doesn't quite hold",1,1
    Text x+5,y+150,"things together. It's just not as good as it could've been.",1,1
   EndIf
   If revPop=4 And revArt=3
    Text x+5,y+106,"This is a spirited collection of songs that keep you",1,1
    Text x+5,y+128,"entertained without neglecting the musical side of things.",1,1
    Text x+5,y+150,"There are patchy moments, but it holds together nicely.",1,1
   EndIf
   If revPop=4 And revArt=4
    Text x+5,y+106,"This is a perfectly consistent album that doesn't let you",1,1
    Text x+5,y+128,"down once. Not all of the songs are masterpieces, but they",1,1
    Text x+5,y+150,"are all worthy of your time - and ultimately, your money.",1,1
   EndIf
   If revPop=4 And revArt=5
    Text x+5,y+106,"This is an exquisite collection of deeply meaningful songs!",1,1
    Text x+5,y+128,"There are more than enough hits to ensure it goes down well",1,1
    Text x+5,y+150,"with the general public too. Success is assured - and deserved.",1,1
   EndIf
   ;review thread 5
   If revPop=5 And revArt=1
    Text x+5,y+106,"There's not a single track on this album that can claim to",1,1
    Text x+5,y+128,"be remotely sophisticated - but nor does there need to be!",1,1
    Text x+5,y+150,"The hit rate is so incredibly high that you can't resist it.",1,1
   EndIf
   If revPop=5 And revArt=2
    Text x+5,y+106,"Every single track on this album demands to be heard,",1,1
    Text x+5,y+128,"but very few of them say much once you're listening!",1,1
    Text x+5,y+150,"Entertaining stuff, but true success requires more.",1,1
   EndIf
   If revPop=5 And revArt=3
    Text x+5,y+106,"An album like this won't change your life, but as a slice",1,1
    Text x+5,y+128,"of entertainment it simply has to be in your record collection!",1,1
    Text x+5,y+150,"Overlook its flaws and simply let the music wash over you.",1,1
   EndIf
   If revPop=5 And revArt=4
    Text x+5,y+106,"It's not often that an album sounds this good AND gives",1,1
    Text x+5,y+128,"you plenty to appreciate too! It's full of toe-tapping hits",1,1
    Text x+5,y+150,"and yet they're all nicely crafted. You simply must own it.",1,1
   EndIf
   If revPop=5 And revArt=5
    Text x+5,y+106,"This incredible collection of songs will go down as a classic!",1,1
    Text x+5,y+128,"There are so many stand-out tracks that you'd be forgiven for",1,1
    Text x+5,y+150,"thinking that you've picked up the 'Greatest Hits' package.",1,1
   EndIf
  EndIf
  ;33. PERFORMANCE REVIEW
  If screen=33
   ;page header
   SetFont fontNews(0) : Color 100,100,100
   Text x+210,y-205,"performances@popscene.com",1,1
   SetFont fontNews(10) : Color 20,100,20
   Text x-248,y-156,"Performances",0,1
   ;article header
   If gPressPhoto>0 Then DrawImage gPressPhoto,x-114,y-42
   Color 0,0,0 : Rect x-239,y-107,250,130,0
   Color 100,100,100 : Rect x-241,y-109,254,134,0
   SetFont fontNews(1) : Color 50,50,50
   Text x+26,y-95,reviewer$+" presides over the",0,1
   Text x+26,y-80,"latest in live music:",0,1
   SetFont fontNews(5) : Color 0,0,0
   Text x+26,y-55,ArtistName$(gamChar),0,1
   SetFont fontNews(2) : Color 130,0,0
   Text x+27,y-34,"Live from a "+Lower$(textLocation$(arenaLocation)),0,1
   SetFont fontNews(1) : Color 100,100,100
   Text x+28,y-17,fedName$(charFed(gamChar)),0,1
   DrawImage gPopRating(revTotal),x+70,y+6
   ;intro comments
   SetFont fontNews(2) : Color 0,0,0
   Text x+5,y+55,"On the "+DescribeDate$(gamDate,0)+", "+ArtistName$(gamChar)+" performed",1,1
   Text x+5,y+77,"before "+GetFigure$(gamAttendance(gamDate))+" fans at a "+Lower$(textLocation$(arenaLocation))+"...",1,1
   ;review thread 1
   If revPop=1 And revArt=1
    Text x+5,y+106,"Never have I witnessed such a miserable excuse for entertainment!",1,1
    Text x+5,y+128,"It was thoroughly tedious and totally bereft of meaningful content.",1,1
    Text x+5,y+150,"We can only hope that this disastrous performance spells the end.",1,1
   EndIf
   If revPop=1 And revArt=2
    Text x+5,y+106,"As a piece of entertainment, this lifeless outing failed miserably.",1,1
    Text x+5,y+128,"The clumsy delivery wasn't much better, which leaves little to recommend.",1,1
    Text x+5,y+150,"Even diehard fans will have to concede that this was a feeble effort.",1,1
   EndIf
   If revPop=1 And revArt=3
    Text x+5,y+106,"It's so frustrating when an act forgets what business they're in!",1,1
    Text x+5,y+128,"A little entertainment was required here, but none was to be found.",1,1
    Text x+5,y+150,His$(g)+" artistic ambitions will take "+Lower$(Him$(g))+" nowhere at this rate.",1,1
   EndIf
   If revPop=1 And revArt=4
    Text x+5,y+106,"This performance can boast a solid musical backbone.",1,1
    Text x+5,y+128,"It's just a shame that there was no meat attached to it!",1,1
    Text x+5,y+150,"All we're left with is a rotten corpse that you'd rather avoid.",1,1
   EndIf
   If revPop=1 And revArt=5
    Text x+5,y+106,"Never has such genius been packaged so poorly! The artistic",1,1
    Text x+5,y+128,"flair of this performance was mesmerizing, but there was absolutely",1,1
    Text x+5,y+150,"no effort to entertain. Unfortunately, that's all people will remember.",1,1
   EndIf
   ;review thread 2
   If revPop=2 And revArt=1
    Text x+5,y+106,"The music industry could do without mindless nonsense like this.",1,1
    Text x+5,y+128,"Especially when there's barely any entertainment to wash it down!",1,1
    Text x+5,y+150,"An act capable of performances like this shouldn't be working.",1,1
   EndIf
   If revPop=2 And revArt=2
    Text x+5,y+106,"This was another one of those awkward performances that can't be",1,1
    Text x+5,y+128,"described as a total disaster but has very little to recommend it.",1,1
    Text x+5,y+150,"It wasn't fun and didn't mean anything. In that case, why bother?",1,1
   EndIf
   If revPop=2 And revArt=3
    Text x+5,y+106,"This performance was on the brink of being something worthwhile,",1,1
    Text x+5,y+128,"but I couldn't quite bring myself to hang around to find out.",1,1
    Text x+5,y+150,"A little more excitement would help to sell the package.",1,1
   EndIf
   If revPop=2 And revArt=4
    Text x+5,y+106,"It's always a shame when talented acts feel it's beneath them",1,1
    Text x+5,y+128,"to entertain a crowd! "+He$(g)+" practically challenged the audience to",1,1
    Text x+5,y+150,"find it interesting, and succeeded in alienating most people.",1,1
   EndIf
   If revPop=2 And revArt=5
    Text x+5,y+106,"This was a superb masterclass in musical flair! What a crying",1,1
    Text x+5,y+128,"shame, then, that more effort didn't go into the spectacle.",1,1
    Text x+5,y+150,"As it is, I have to describe a potentially great show as 'boring'.",1,1
   EndIf
   ;review thread 3
   If revPop=3 And revArt=1
    Text x+5,y+106,"Yet another talentless act, incapable of independent thought.",1,1
    Text x+5,y+128,"Although to be fair, this debacle did provide some amusement.",1,1
    Text x+5,y+150,"The question is: how long before the joke stops being funny?",1,1
   EndIf
   If revPop=3 And revArt=2
    Text x+5,y+106,"It wasn't exactly a life-changing experience, but the show",1,1
    Text x+5,y+128,"can at least claim to have been worth leaving the house for.",1,1
    Text x+5,y+150,"It's not what they got into the business for though.",1,1
   EndIf
   If revPop=3 And revArt=3
    Text x+5,y+106,"What can be said about a performance that didn't do anything",1,1
    Text x+5,y+128,"'wrong' nor anything especially 'right'? As long as this isn't",1,1
    Text x+5,y+150,"as good as it gets, there is at least something to build on.",1,1
   EndIf
   If revPop=3 And revArt=4
    Text x+5,y+106,"It's not often that a worthy performance delivers on the",1,1
    Text x+5,y+128,"entertainment front, but this won't be dismissed as 'boring'.",1,1
    Text x+5,y+150,"A little more energy is required to remove all doubt though.",1,1
   EndIf
   If revPop=3 And revArt=5
    Text x+5,y+106,"It's not often that a perfectly entertaining show is cause for",1,1
    Text x+5,y+128,"concern, but this could have been so much more! The inspirational",1,1
    Text x+5,y+150,"content deserved better than the mediocrity that backed it up.",1,1
   EndIf
   ;review thread 4
   If revPop=4 And revArt=1
    Text x+5,y+106,"I should be condemning this pitiful excuse for music,",1,1
    Text x+5,y+128,"and yet I'd be lying if I said I wasn't entertained by it!",1,1
    Text x+5,y+150,"It was certainly fun, but there needs to be more substance.",1,1
   EndIf
   If revPop=4 And revArt=2
    Text x+5,y+106,"It was a very enjoyable show that brought the music to life.",1,1
    Text x+5,y+128,"Unfortunately, there's not much else to recommend it. A little",1,1
    Text x+5,y+150,"more content would make it 'memorable' rather than 'forgettable'.",1,1
   EndIf
   If revPop=4 And revArt=3
    Text x+5,y+106,"The show's lively, action-packed nature provided a lot to enjoy.",1,1
    Text x+5,y+128,"It won't change your life, but there is at least a heart in there.",1,1
    Text x+5,y+150,"Good stuff, but lasting success might require a little more.",1,1
   EndIf
   If revPop=4 And revArt=4
    Text x+5,y+106,"You can't complain when good music is giving you a good time!",1,1
    Text x+5,y+128,"This show gave a lot to enjoy and appreciate in equal measure.",1,1
    Text x+5,y+150,"The most exciting thing is that there's room for improvement.",1,1
   EndIf
   If revPop=4 And revArt=5
    Text x+5,y+106,"It's always a relief when a truly special performance has",1,1
    Text x+5,y+128,"the good fortune to be appreciated by a crowd! This show",1,1
    Text x+5,y+150,"had a lot to say and gave the audience a reason to hear it.",1,1
   EndIf
   ;review thread 5
   If revPop=5 And revArt=1
    Text x+5,y+106,"How can such a ridiculous performance be so utterly entertaining",1,1
    Text x+5,y+128,"at the same time?! Any doubts the audience had were washed away",1,1
    Text x+5,y+150,"by sheer pleasure. Don't expect the party to last though.",1,1
   EndIf
   If revPop=5 And revArt=2
    Text x+5,y+106,"This exuberant show was thoroughly entertaining from start to",1,1
    Text x+5,y+128,"finish. It's just a shame that it grabs your attention and then",1,1
    Text x+5,y+150,"does nothing with it! A little more substance would go a long way.",1,1
   EndIf
   If revPop=5 And revArt=3
    Text x+5,y+106,"It wasn't a life-changing experience, but it's hard to fault",1,1
    Text x+5,y+128,"a show that kept everyone in attendance thoroughly entertained!",1,1
    Text x+5,y+150,"Let's just hope that the energy level can be sustained.",1,1
   EndIf
   If revPop=5 And revArt=4
    Text x+5,y+106,"It's not often that a spectacular show such as this can also",1,1
    Text x+5,y+128,"find time to give us something to think about, but the content",1,1
    Text x+5,y+150,"here was almost as breathtaking as the performance itself!",1,1
   EndIf
   If revPop=5 And revArt=5
    Text x+5,y+106,"An absolute triumph of a show that grabbed every single member",1,1
    Text x+5,y+128,"of the audience and refused to let go until the very end!",1,1
    Text x+5,y+150,"Performances like this remind us why we love this business.",1,1
   EndIf
  EndIf
  ;prompt
  If cyc=>6
   SetFont fontNews(2)
   Outline(">>> CLICK TO PROCEED >>>",x,y+190,100,100,100,250,250,250)
  EndIf
 EndIf
 ;cursor
 DrawImage gCursor,MouseX(),MouseY()

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
PlaySound sMenuGo
FreeTimer timer
;confirm CD release
If screen=31 Or screen=32
 If albumRelease(gamAlbum)=>1 And albumRelease(gamAlbum)=<14 
  songState(gamAlbum,albumRelease(gamAlbum))=2
 EndIf
 If albumRelease(gamAlbum)=99 Then albumState(gamAlbum)=2
EndIf
;record result
If screen=33
 gamPopResult(gamDate)=revPop
 gamArtResult(gamDate)=revArt
 gamResult(gamDate)=revTotal
EndIf
;proceed
If screen=33 And gamSchedule(gamDate)=>1 And gamSchedule(gamDate)=<3
 screen=30 : Finances(2)
 screen=22
Else 
 screen=28
EndIf
End Function

;/////////////////////////////////////////////////////////////////////////////////////
;------------------------------ RELATED FUNCTIONS ------------------------------------
;/////////////////////////////////////////////////////////////////////////////////////

;PURSUE NEW STATISTIC
Function PursueValue(current,target,limit)
 value=0
 ;climb level 1
 If current<target Then value=1
 If current>target Then value=-1
 ;climb level 2
 If current<target-10 Then value=Rnd(2,4)
 If current>target+10 Then value=-Rnd(2,4)
 ;climb level 3
 If current<target-20 Then value=Rnd(3,7)
 If current>target+20 Then value=-Rnd(3,7)
 ;climb level 4
 If current<target-40 Then value=Rnd(4,10)
 If current>target+40 Then value=-Rnd(4,10)
 ;limit values
 If limit>0
  If value>limit Then value=limit
  If value<-limit Then value=-limit
 EndIf
 Return value
End Function

;CHECK ALTERED VALUES
Function CheckNewValues(char)
 If charNewPopularity(char)<30 Then charNewPopularity(char)=30
 If charNewPopularity(char)>99 Then charNewPopularity(char)=99
 If charNewReputation(char)<30 Then charNewReputation(char)=30
 If charNewReputation(char)>99 Then charNewReputation(char)=99
 If charNewAttitude(char)<30 Then charNewAttitude(char)=30
 If charNewAttitude(char)>99 Then charNewAttitude(char)=99
 If charNewHappiness(char)<30 Then charNewHappiness(char)=30
 If charNewHappiness(char)>99 Then charNewHappiness(char)=99 
 If charNewProduce(char)<30 Then charNewProduce(char)=30
 If charNewProduce(char)>99 Then charNewProduce(char)=99
 If charNewWriting(char)<30 Then charNewWriting(char)=30
 If charNewWriting(char)>99 Then charNewWriting(char)=99 
 If charNewPerform(char)<30 Then charNewPerform(char)=30
 If charNewPerform(char)>99 Then charNewPerform(char)=99 
 If charNewTalent(char)<30 Then charNewTalent(char)=30
 If charNewTalent(char)>99 Then charNewTalent(char)=99
End Function

;RESET OLD VALUES
Function ResetOldValues(char)
 charOldPopularity(char)=charPopularity(char)
 charOldReputation(char)=charReputation(char)
 charOldAttitude(char)=charAttitude(char)
 charOldHappiness(char)=charHappiness(char)
 charOldProduce(char)=charProduce(char)
 charOldWriting(char)=charWriting(char)
 charOldPerform(char)=charPerform(char)
 charOldTalent(char)=charTalent(char)
End Function

;RESET NEW VALUES
Function ResetNewValues(char)
 charNewPopularity(char)=charPopularity(char)
 charNewReputation(char)=charReputation(char)
 charNewAttitude(char)=charAttitude(char)
 charNewHappiness(char)=charHappiness(char)
 charNewProduce(char)=charProduce(char)
 charNewWriting(char)=charWriting(char)
 charNewPerform(char)=charPerform(char)
 charNewTalent(char)=charTalent(char)
End Function

;CHECK ROSTER STAT LIMITS
Function CheckFedLimits(cyc)
 ;standard limits
 If fedPopularity(cyc)<30 Then fedPopularity(cyc)=30 
 If fedPopularity(cyc)>99 Then fedPopularity(cyc)=99
 If fedReputation(cyc)<30 Then fedReputation(cyc)=30
 If fedReputation(cyc)>99 Then fedReputation(cyc)=99
 ;new limits
 If fedNewPopularity(cyc)>99 Then fedNewPopularity(cyc)=99
 If fedNewPopularity(cyc)<30 Then fedNewPopularity(cyc)=30
 If fedNewReputation(cyc)>99 Then fedNewReputation(cyc)=99
 If fedNewReputation(cyc)<30 Then fedNewReputation(cyc)=30
End Function

;HIGHLIGHT STAT CHANGES
Function HighlightStats(char)
 x=rX#(400)-225 : y=rY#(26)
 If foc=1 Then HighlightStat(x-92,y+14,101,16)
 If foc=2 Then HighlightStat(x-94,y+31,105,16)
 If foc=3 Then HighlightStat(x-76,y+48,89,16)
 If foc=4 Then HighlightStat(x-88,y+65,103,16)
 If foc=5 Then HighlightStat(x+9,y+14,105,16)
 If foc=6 Then HighlightStat(x+26,y+31,86,16)
 If foc=7 Then HighlightStat(x+20,y+48,90,16)
 If foc=8 Then HighlightStat(x+31,y+65,77,16)
End Function

;HIGHLIGHT FED STAT CHANGES
Function HighlightLabelStats(label)
 x=rX#(400)-225 : y=rY#(26)
 If foc=2 Then HighlightStat(x-63,y+14,104,16)
 If foc=3 Then HighlightStat(x-69,y+29,108,16)
End Function

;HIGHLIGHT STAT CALL
Function HighlightStat(startX,startY,width,height)
 Color 110,40,110
 Rect startX,startY,width,height,0
End Function

;ALTER STATS PROCESS
Function AlterStats(char)
 ;change stats
 If foc=1 Then charPopularity(char)=AlterStat(charPopularity(char),charNewPopularity(char))
 If foc=2 Then charReputation(char)=AlterStat(charReputation(char),charNewReputation(char))
 If foc=3 Then charAttitude(char)=AlterStat(charAttitude(char),charNewAttitude(char))
 If foc=4 Then charHappiness(char)=AlterStat(charHappiness(char),charNewHappiness(char))
 If foc=5 Then charProduce(char)=AlterStat(charProduce(char),charNewProduce(char))
 If foc=6 Then charWriting(char)=AlterStat(charWriting(char),charNewWriting(char))
 If foc=7 Then charPerform(char)=AlterStat(charPerform(char),charNewPerform(char))
 If foc=8 Then charTalent(char)=AlterStat(charTalent(char),charNewTalent(char))
End Function

;ALTER SPECIFIC STAT
Function AlterStat(value,newStat)
 If keytim=0
  If newStat<value-20 Or newStat>value+20 Then range=5 Else range=1
  If value<newStat Then value=value+range : PlaySound sMenuBrowse : keytim=8
  If value>newStat Then value=value-range : PlaySound sMenuBrowse : keytim=8
  If value=newStat And keytim=0
   PlaySound sMenuSelect : keytim=15
   foc=foc+1 
   If foc=>9 Then charUpdated(char)=1
  EndIf
 EndIf 
 Return value
End Function

;ALTER LABEL STATS
Function AlterLabelStats(label)
 If foc=1 And keytim=0 Then foc=foc+1 : keytim=20 : PlaySound sMenuSelect
 If foc=2 Then fedPopularity(label)=AlterStat(fedPopularity(label),fedNewPopularity(label)) 
 If foc=3 Then fedReputation(label)=AlterStat(fedReputation(label),fedNewReputation(label)) 
 If foc>3 Then foc=9
End Function

;CALCULATE INDIVIDUAL'S AVERAGE STATS
Function AverageStats(char)
 value=charPopularity(char)+charReputation(char)+charAttitude(char)
 value=value+charProduce(char)+charWriting(char)+charPerform(char)+charTalent(char)
 value=value/7
 If value>99 Then value=99 
 Return value
End Function

;FIND AVERAGE POPULARITY OF BAND
Function AveragePopularity(band)
 value=0 : divider=0
 For count=1 To 5
  char=charRoster(band,count)
  If char>0 And charRole(char)>0 And charVacant(char)=0 Then value=value+charPopularity(char) : divider=divider+1
 Next
 value=value+BestPopularity(band) : divider=divider+1
 If divider>0 Then value=value/divider
 Return value
End Function

;FIND HIGHEST POPULARITY IN BAND
Function BestPopularity(band)
 value=0
 For count=1 To 5
  char=charRoster(band,count)
  If char>0 And charRole(char)>0 And charVacant(char)=0 And charPopularity(char)>value Then value=charPopularity(char)
 Next
 Return value
End Function

;FIND AVERAGE REPUTATION OF BAND
Function AverageReputation(band)
 value=0 : divider=0
 For count=1 To 5
  char=charRoster(band,count)
  If char>0 And charRole(char)>0 And charVacant(char)=0 Then value=value+charReputation(char) : divider=divider+1
 Next
 value=value+BestReputation(band) : divider=divider+1
 If divider>0 Then value=value/divider
 Return value
End Function

;FIND HIGHEST REPUTATION IN BAND
Function BestReputation(band)
 value=0
 For count=1 To 5
  char=charRoster(band,count)
  If char>0 And charRole(char)>0 And charVacant(char)=0 And charReputation(char)>value Then value=charReputation(char)
 Next
 Return value
End Function

;FIND AVERAGE ATTITUDE OF BAND
Function AverageAttitude(band)
 value=0 : divider=0
 For count=1 To 5
  char=charRoster(band,count)
  If char>0 And charVacant(char)=0 Then value=value+charAttitude(char) : divider=divider+1
 Next
 value=value+BestAttitude(band) : divider=divider+1
 If divider>0 Then value=value/divider
 Return value
End Function

;FIND HIGHEST ATTITUDE IN BAND
Function BestAttitude(band)
 value=0
 For count=1 To 5
  char=charRoster(band,count)
  If char>0 And charVacant(char)=0 And charAttitude(char)>value Then value=charAttitude(char)
 Next
 Return value
End Function

;FIND AVERAGE HAPPINESS OF BAND
Function AverageHappiness(band)
 value=0 : divider=0
 For count=1 To 5
  char=charRoster(band,count)
  If char>0 And charVacant(char)=0 Then value=value+charHappiness(char) : divider=divider+1
 Next
 value=value+BestHappiness(band) : divider=divider+1
 If divider>0 Then value=value/divider
 Return value
End Function

;FIND HIGHEST HAPPINESS IN BAND
Function BestHappiness(band)
 value=0
 For count=1 To 5
  char=charRoster(band,count)
  If char>0 And charVacant(char)=0 And charHappiness(char)>value Then value=charHappiness(char)
 Next
 Return value
End Function

;FIND AVERAGE PRODUCTION OF BAND
Function AverageProduce(band)
 value=0 : divider=0
 For count=1 To 5
  char=charRoster(band,count)
  If char>0 And charVacant(char)=0 Then value=value+charProduce(char) : divider=divider+1
 Next
 value=value+BestProduce(band) : divider=divider+1
 If divider>0 Then value=value/divider
 Return value
End Function

;FIND HIGHEST PRODUCTION IN BAND
Function BestProduce(band)
 value=0
 For count=1 To 5
  char=charRoster(band,count)
  If char>0 And charVacant(char)=0 And charProduce(char)>value Then value=charProduce(char)
 Next
 Return value
End Function

;FIND AVERAGE WRITING OF BAND
Function AverageWriting(band)
 value=0 : divider=0
 For count=1 To 5
  char=charRoster(band,count)
  If char>0 And charVacant(char)=0 Then value=value+charWriting(char) : divider=divider+1
 Next
 value=value+BestWriting(band) : divider=divider+1
 If divider>0 Then value=value/divider
 Return value
End Function

;FIND HIGHEST WRITING IN BAND
Function BestWriting(band)
 value=0
 For count=1 To 5
  char=charRoster(band,count)
  If char>0 And charVacant(char)=0 And charWriting(char)>value Then value=charWriting(char)
 Next
 Return value
End Function

;FIND AVERAGE PERFORMANCE OF BAND
Function AveragePerform(band)
 value=0 : divider=0
 For count=1 To 5
  char=charRoster(band,count)
  If char>0 And charRole(char)>0 And charVacant(char)=0 Then value=value+charPerform(char) : divider=divider+1
 Next
 value=value+BestPerform(band) : divider=divider+1
 If divider>0 Then value=value/divider
 Return value
End Function

;FIND HIGHEST PERFORMANCE IN BAND
Function BestPerform(band)
 value=0
 For count=1 To 5
  char=charRoster(band,count)
  If char>0 And charRole(char)>0 And charVacant(char)=0 And charPerform(char)>value Then value=charPerform(char)
 Next
 Return value
End Function

;FIND AVERAGE TALENT OF BAND
Function AverageTalent(band)
 value=0 : divider=0
 For count=1 To 5
  char=charRoster(band,count)
  If char>0 And charRole(char)>0 And charVacant(char)=0 Then value=value+charTalent(char) : divider=divider+1
 Next
 value=value+BestTalent(band) : divider=divider+1
 If divider>0 Then value=value/divider
 Return value
End Function

;FIND HIGHEST TALENT IN BAND
Function BestTalent(band)
 value=0
 For count=1 To 5
  char=charRoster(band,count)
  If char>0 And charRole(char)>0 And charVacant(char)=0 And charTalent(char)>value Then value=charTalent(char)
 Next
 Return value
End Function