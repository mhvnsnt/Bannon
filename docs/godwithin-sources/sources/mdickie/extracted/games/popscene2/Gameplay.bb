;-------------------------------------------------------------------------
;////////////////////////// POPSCENE: TRACK 2 ////////////////////////////
;-------------------------------------------------------------------------
;~~~~~~~~~~~~~~~~~~~~~ Copyright © Mat Dickie 2008 ~~~~~~~~~~~~~~~~~~~~~~~
;~~~~~~~~~~ This program may not be re-released under any other ~~~~~~~~~~
;~~~~~~~ identity or sold commercially without express permission. ~~~~~~~
;~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

;FILE STRUCTURE
SeedRnd(MilliSecs())
AppTitle "Popscene: Track 2"
Include "Values.bb"
Include "Texts.bb"
Include "Functions.bb"
Include "Data.bb"
Include "Menus.bb"
Include "Credits.bb"
Include "Editor.bb"
Include "World.bb"
Include "Promos.bb"
Include "Career.bb"
Include "Reviews.bb"
Include "News.bb"
Include "Charts.bb"
Include "Meetings.bb"
Include "Negotiations.bb"
Include "Court.bb"

;INITIATE ENGINE 
LoadOptions()
ChangeResolution(optMenuRes,0)
SetBuffer BackBuffer()
AutoMidHandle True
EnableDirectInput True
HidePointer
MoveMouse rX#(650),rY#(500)
SeedRnd(MilliSecs())   

;LOADING PROCESS
;trigger theme
LoopSound sTheme
chTheme=PlaySound(sTheme)
;load media
LoadImages()
LoadTextures()
;default universe
Loader("Please Wait","Restoring Data")
LoadUniverse()
slot=0
LoadProgress(slot)
LoadWorld(slot)
LoadChars(slot)
Loader("Please Wait","Loading Portraits")
LoadPhotos(slot)
LoadAlbumCovers(slot)
;fiddles
;For char=1 To no_chars
 ;charBeard(char)=0
 ;If GetGender(char)=1 Then charHands(char)=2 Else charHands(char)=1
 ;If charArms(char)=4 Then charHands(char)=5
 ;If charArms(char)=5 Or charArms(char)=7 Then charHands(char)=6
 ;If charArms(char)=6 Then charHands(char)=10 
 ;If charArms(char)=17 Then charHands(char)=8
 ;If charArms(char)=39 Then charHands(char)=11  
;Next

;SCREEN MANAGEMENT
SeedRnd(MilliSecs())
screen=1
Repeat
 ;load screen
 If screen>0
  LoadScreen(screen)
 EndIf
 ;get-out clause
 If KeyDown(56) And KeyDown(45) Then End
Until screen=0
End 

;SCREEN ACCESS
Function LoadScreen(request)
 ;main menus
 If request=1 Then MainMenu()
 If request=2 Then Options()
 If request=3 Then Credits()
 If request=4 Then Outro()
 ;setup menus
 If request=10 Then SelectSlot()
 If request=11 Then SelectRoster()
 If request=12 Then SelectCharacter()
 If request=13 Then SelectVenue()
 ;career screens
 If request=20 Then Calendar()
 If request=21 Then Publishing()
 If request=22 Then IntroduceDate() 
 If request=23 Then NewsReports()
 If request=24 Then Formation()
 If request=25 Then Retirement()
 If request=26 Then HallOfFame()
 If request=27 Then ConfirmUniverse()
 If request=28 Then Charts()
 If request=29 Then Database()
 ;review screens
 ;If request=30 Then Finances()
 If request=31 Then Review() ;single
 If request=32 Then Review() ;album
 If request=33 Then Review() ;performance
 ;3D scenes
 If request=50 Then Performance()
 If request=51 Then Editor()
 If request=52 Then NegotiateDeal()
 If request=53 Then Meeting()
 If request=55 Then CourtCase()
 If request=56 Then BookVenue()
 If request=57 Then RecruitMember()
End Function

;DELIBERATE CRASH LOOPHOLE
Function LoopHole()
 LoopHole()
End Function

;--------------------------------------------------------------------------
;////////////////////////// 50. PERFORMANCE ///////////////////////////////
;--------------------------------------------------------------------------
Function Performance()
;adjust resolution
ChangeResolution(optGameRes,1)
ResetTextures()
;eyeballs!!!
;eyes=LoadAnimMesh("Eyeballs/Eyeballs.3ds")
;PositionEntity eyes,0,100,0
;ScaleEntity eyes,0.05,0.05,0.05
;Animate eyes,1,0.5 
;load atmosphere
Loader("Please Wait","Loading Atmosphere")
LoadAtmos()
;load location
Loader("Please Wait","Loading Location")
LoadLocation()
;load performers
gamLeader=0
no_plays=5
For cyc=1 To no_plays
 pChar(cyc)=0 : pRole(cyc)=0
 If cyc=<5
  If charBand(gamChar)>0 Then char=charRoster(charBand(gamChar),cyc) Else char=charRoster(gamChar,cyc)
  If (charRole(char)>0 Or arenaLocation=3) And (charVacant(char)=0 Or game=0) Then pChar(cyc)=char
  If CountVisibles(charBand(gamChar))=0 And char=gamChar Then pChar(cyc)=char
 EndIf
Next
If screenAgenda<>2
 If game=0 Then negVariable=charFed(gamChar)
 If arenaLocation=1
  no_plays=no_plays+1 : pChar(no_plays)=fedBooker(negVariable)
  If screenAgenda=0 Then camFoc=6
 EndIf 
 If arenaLocation=3
  no_plays=no_plays+1 : pChar(no_plays)=146
  If screenAgenda=0 Then camFoc=6 
 EndIf
EndIf
LoadPerformers()
;prepare music
If albumSource(gamAlbum)>no_pools Then albumSource(gamAlbum)=0
If game=0 
 no_songs=14
 albumSource(gamAlbum)=0
 albumTitle$(gamAlbum)="Compact Disc"
EndIf
For count=1 To 15
 If game=0
  songTitle$(gamAlbum,count)="Track "+count
  songPop(gamAlbum,count)=5
  songArt(gamAlbum,count)=5 
  songState(gamAlbum,count)=1 
  songStyle(gamAlbum,count)=Rnd(1,no_styles)
  songTone(gamAlbum,count)=Rnd(1,4)
 EndIf
 If albumSource(gamAlbum)>0 And songState(gamAlbum,count)>0 And optMusicLoad=1
  Loader("Please Wait","Loading Track "+count)
  sSong(count)=LoadSound("Music/MP3 Pool "+Dig$(albumSource(gamAlbum),10)+"/Track"+Dig$(count,10)+".mp3")
  If sSong(count)=0 Then sSong(count)=LoadSound("Music/MP3 Pool "+Dig$(albumSource(gamAlbum),10)+"/Track"+Dig$(count,10)+".wav")
  If sSong(count)=0 Then sSong(count)=LoadSound("Music/MP3 Pool 01/Track"+Dig$(count,10)+".mp3")
  If sSong(count)=0 Then sSong(count)=LoadSound("Music/MP3 Pool 01/Track"+Dig$(count,10)+".wav")
 EndIf
 songPlayed(count)=0
Next
If no_songs>CountSongs(gamAlbum) Then no_songs=CountSongs(gamAlbum)
no_performed=0
;reset values
songReactor=500
;If albumSource(gamAlbum)=0 Or optMusicLoad=0 Then songReactor=700
entNightPop=0 : entNightArt=0
songTrigger=-1 : songPlay=0 : songVol#=1
promoTim=0 : promoWithdraw=0 : speaker=0
promoIntro=Rnd(1,4)
promoOutro=Rnd(1,2)
For count=1 To 10
 promoReact(count)=0
Next
;prepare press photo
If game=1
 x#=rX#(512)
 If x#>700 Then x#=700
 gPressPhoto=CreateImage(x#,rY#(256))
EndIf
;stop theme
Loader("Please Wait","Preparing To Play")
If ChannelPlaying(chTheme) And screenAgenda<>2 Then StopChannel chTheme
;frame rating
timer=CreateTimer(30)
SeedRnd(MilliSecs())
;MAIN LOOP
flashTim=0 : photoTim=0
If screenAgenda=4 Then screenState=1 Else screenState=0
foc=0 : oldfoc=foc
go=0 : gotim=-50 : keytim=20
While go=0

 Cls
 frames=WaitTimer(timer)
 For framer=1 To frames
	
  ;COUNTERS
  keytim=keytim-1
  If keytim<1 Then keytim=0
  flashTim=flashTim+1
  If flashTim>40 Then flashTim=0  
	
  ;PORTAL
  gotim=gotim+1
  If gotim>20 And keytim=0
   ;mouse proceeds
   If MouseDown(1) And screenAgenda=2 And screenState=0
	If foc=1 And keytim=0 Then screenState=1 : PlaySound sMenuGo : keytim=10
	If foc=2 And keytim=0 Then screenState=2 : PlaySound sMenuGo : keytim=10
	If foc=3 And keytim=0 Then PlaySound sMenuBack : go=1
   EndIf    
   ;mouse exits
   If (MouseDown(1) And foc=0) Or KeyDown(1)
	If screenAgenda=2 And screenState>0 And keytim=0 Then screenState=0 : PlaySound sMenuBack : keytim=10
	If screenAgenda=2 And screenState=0 And songPlay=0 And keytim=0 Then PlaySound sMenuBack : go=-1
	If screenAgenda=0 And screenState=1 And game=0 And songPlay=0 And keytim=0 ;leave CD player
	 PlaySound sMenuBack : keytim=10
	 If no_performed<1 Then no_performed=1
	 screenState=0 : no_songs=no_performed
	 promoTim=0 : promoWithdraw=0
    EndIf
   EndIf
  EndIf

  ;PROMO SEQUENCE
  If screenAgenda=0 And screenState=0 And gotim>100
   promoTim=promoTim+1
   If promoWithdraw>0 Then promoWithdraw=promoWithdraw+1
   If (MouseDown(1) Or KeyDown(1)) And keytim=0 And promoWithdraw=0 ;And no_performed<no_songs
	promoTim=promoTim+50 : keytim=5 ;: PlaySound sMenuBrowse
   EndIf
  EndIf
    
  ;PHOTO INITIATE
  If gotim>20 And keytim=0
   If KeyDown(28) And screenAgenda=4 And screenState=-1 Then photoTim=1
  EndIf
  If photoTim>0 Then photoTim=photoTim+1
  If photoTim>5 Then go=1
 
  ;CONFIGURE
  If gotim>20 And keytim=0 And foc>0
   If (screenAgenda=2 And screenState=2) Or (game=0 And screenAgenda=0 And screenState=1)
    ;style
    If subfoc=2 And songState(gamAlbum,foc)>0
     If MouseDown(1) 
      PlaySound sMenuBrowse : keytim=5
      songStyle(gamAlbum,foc)=songStyle(gamAlbum,foc)+1
      If songStyle(gamAlbum,foc)>no_styles Then songStyle(gamAlbum,foc)=1
     EndIf
     If MouseDown(2)
      PlaySound sMenuBrowse : keytim=5
      songStyle(gamAlbum,foc)=songStyle(gamAlbum,foc)-1
      If songStyle(gamAlbum,foc)<1 Then songStyle(gamAlbum,foc)=no_styles
     EndIf
    EndIf
    ;tone
    If subfoc=3 And songState(gamAlbum,foc)>0 And (gamAgreement(1)=0 Or game=0)
     If MouseDown(1)
      PlaySound sMenuBrowse : keytim=5
      songTone(gamAlbum,foc)=songTone(gamAlbum,foc)+1
      If songTone(gamAlbum,foc)>4 Then songTone(gamAlbum,foc)=0
     EndIf
     If MouseDown(2)
      PlaySound sMenuBrowse : keytim=5
      songTone(gamAlbum,foc)=songTone(gamAlbum,foc)-1
      If songTone(gamAlbum,foc)<0 Then songTone(gamAlbum,foc)=4
     EndIf
    EndIf
    ;select/cancel work-in-progress
    If MouseDown(1) And songState(gamAlbum,foc)=0 And albumState(gamAlbum)<2 And albumRelease(gamAlbum)<>99
     If albumProducing(gamAlbum)<>foc And keytim=0 Then albumProducing(gamAlbum)=foc : PlaySound sProduce : keytim=10
     If albumProducing(gamAlbum)=foc And keytim=0 Then albumProducing(gamAlbum)=0 : PlaySound sMenuBack : keytim=10
    EndIf
   EndIf
  EndIf

  ;MUSIC PLAYER 
  If songTrigger=>0 Then songTrigger=songTrigger+1
  If songPlay<0 Then songPlay=songPlay-1 ;count wind down
  If songPlay>0 Then songPlay=songPlay+1 ;count play time
  If screenAgenda=4 And songPlay>100 Then songPlay=100
  ;trigger song
  If MouseDown(1) And keytim=0 And screenState=1 And foc>0 And songPlay=0 And songState(gamAlbum,foc)>0 And songPlayed(foc)=0
   songTrigger=0 : songFoc=foc
  EndIf
  ;load from trigger
  If songTrigger=1
   If ChannelPlaying(chTheme) Then StopChannel(chTheme)
   If ChannelPlaying(chSong) Then StopChannel(chSong)
   If albumSource(gamAlbum)=0 
    chSong=PlayCDTrack(songFoc,1)
    songVol#=0.5
    ChannelVolume chSong,songVol#
   EndIf
   If albumSource(gamAlbum)>0 Or chSong=0
    If optMusicLoad=0
     sSong(0)=LoadSound("Music/MP3 Pool "+Dig$(albumSource(gamAlbum),10)+"/Track"+Dig$(songFoc,10)+".mp3")
   	 If sSong(0)=0 Then sSong(0)=LoadSound("Music/MP3 Pool "+Dig$(albumSource(gamAlbum),10)+"/Track"+Dig$(songFoc,10)+".wav")
   	 If sSong(0)=0 Then sSong(0)=LoadSound("Music/MP3 Pool 01/Track"+Dig$(songFoc,10)+".mp3")
     If sSong(0)=0 Then sSong(0)=LoadSound("Music/MP3 Pool 01/Track"+Dig$(songFoc,10)+".wav")
    EndIf
    If optMusicLoad=1 Then sSong(0)=sSong(songFoc)
    LoopSound sSong(0)
    chSong=PlaySound(sSong(0))
    songVol#=1.0
    ChannelVolume chSong,songVol#
   EndIf
  EndIf
  ;activate camera & data
  If songTrigger=2
   songPlay=1 : songTrigger=-1 : songIntro=0 : screenState=-1
   If game=0 Then entPopScore=Rnd(1,5) Else entPopScore=GetPerformScore(gamChar,songPop(gamAlbum,songFoc))
   If game=0 Then entArtScore=Rnd(1,5) Else entArtScore=GetTalentScore(gamChar,songArt(gamAlbum,songFoc))
   entPopReact=0 : entArtReact=0
   camType=11
   For cyc=1 To no_plays
    pFoc(cyc)=0
   Next
  EndIf
  ;trigger end
  If songPlay>5000 Then songPlay=-1
  If KeyDown(1) Or MouseDown(1) Or MouseDown(2) 
   If songPlay>200 And (screenAgenda=2 Or game=0) Then songPlay=-1
   If songPlay>songReactor+10 Then songPlay=-1
   If songPlay<-30 Then songPlay=-200
  EndIf
  If songPlay<0 Then songVol#=songVol#-0.01
  ;end song
  If (songVol#<0.1 Or songPlay<-200) And songPlay<>0
   ChannelVolume chSong,1.0
   StopChannel(chSong)
   songVol#=0 : songPlay=0 : screenState=0
   promoTim=0 : promoWithdraw=0
   no_performed=no_performed+1
   If screenAgenda=0 Then songPlayed(songFoc)=1
   If screenAgenda=2 And ChannelPlaying(chTheme)=0
    LoopSound sTheme
    chTheme=PlaySound(sTheme)
    ChannelVolume chTheme,1.0
    camType=13
   EndIf
   For cyc=1 To no_plays
    pEyes(cyc)=charEyes(pChar(cyc))
   Next
  EndIf
  If songPlay<>0 Then ChannelVolume chSong,songVol#

  ;SCORE REACTION
  If screenAgenda=0
   ;intro pop
   If songPlay>15 And songIntro=0
    Pop(sPopReact(songPop(gamAlbum,songFoc)),Float#(songPop(gamAlbum,songFoc)/5))
    songIntro=1
   EndIf
   ;pop grades
   entPopShow=0
   If songPlay>songReactor-45 And entPopScore=>1 Then entPopShow=1 
   If songPlay>songReactor-40 And entPopScore=>2 Then entPopShow=2 
   If songPlay>songReactor-35 And entPopScore=>3 Then entPopShow=3 
   If songPlay>songReactor-30 And entPopScore=>4 Then entPopShow=4 
   If songPlay>songReactor-25 And entPopScore=>5 Then entPopShow=5
   If entPopShow=entPopScore And entPopReact=0
    Pop(sPopReact(entPopScore),1) : entPopReact=1
    entNightPop=entNightPop+entPopScore
   EndIf
   ;art grades
   entArtShow=0
   If songPlay>songReactor-20 And entArtScore=>1 Then entArtShow=1 
   If songPlay>songReactor-15 And entArtScore=>2 Then entArtShow=2 
   If songPlay>songReactor-10 And entArtScore=>3 Then entArtShow=3 
   If songPlay>songReactor-5 And entArtScore=>4 Then entArtShow=4 
   If songPlay>songReactor And entArtScore=>5 Then entArtShow=5
   If entArtShow=entArtScore And entArtReact=0
    Pop(sArtReact(entArtScore),1) : entArtReact=1
    entNightArt=entNightArt+entArtScore
   EndIf
  EndIf

  ;CHARACTER CYCLE
  For cyc=1 To no_plays
   If pChar(cyc)>0
	;performance triggers
    If songPlay<>0 And pRole(cyc)>0
     If pState(cyc)<20 Then pState(cyc)=20
     randy=Rnd(0,200)
     If randy=<1
      If pRole(cyc)=1 
       Repeat
        pState(cyc)=Rnd(20,26) : satisfied=1
        If songStyle(gamAlbum,songFoc)=>4 And songStyle(gamAlbum,songFoc)=<6 ;rock filter
         randy=Rnd(0,6)
         If randy=<1 Then pState(cyc)=27
         If randy=2 Then pState(cyc)=26
         If randy=3 Then pState(cyc)=24
         If pState(cyc)=23 Then satisfied=0
        EndIf
        If songStyle(gamAlbum,songFoc)=>7 And songStyle(gamAlbum,songFoc)=<9 ;rap filter
         randy=Rnd(0,8)
         If randy=<1 Then pState(cyc)=27
         If randy=2 Then pState(cyc)=26
         If randy=>3 And randy=<4 Then pState(cyc)=25
        EndIf
       Until satisfied=1
      EndIf
      If pRole(cyc)=2 Then pState(cyc)=Rnd(20,26)
      If pRole(cyc)=3
       If songStyle(gamAlbum,songFoc)=>4 Then pState(cyc)=Rnd(20,23) Else pState(cyc)=Rnd(20,22)
      EndIf
      If pRole(cyc)=4 
       If songStyle(gamAlbum,songFoc)=>4 Then pState(cyc)=Rnd(20,24) Else pState(cyc)=Rnd(20,23)
      EndIf
      If pRole(cyc)=5 Then pState(cyc)=Rnd(20,22)
      If pRole(cyc)=6 Then pState(cyc)=Rnd(20,22)
     EndIf
     If songPlay>50 And songTone(gamAlbum,songFoc)>0 Then pSpeaking(cyc)=1
    Else 
     pState(cyc)=1 : pSpeaking(cyc)=0
    EndIf
    ;animation
    If speaker>0 And songPlay=0
     If pRole(cyc)>0 Then pState(speaker)=10
     pSpeaking(speaker)=1
    EndIf
    If pState(cyc)<>pOldState(cyc)
     If pState(cyc)=1 Then Animate p(cyc),1,Rnd#(0.1,0.3),pSeq(cyc,1),15
     If pState(cyc)=10 Then Animate p(cyc),1,Rnd#(0.2,0.5),pSeq(cyc,10),15
     If pState(cyc)=>20 
      transition=15
      pAnimSpeed#(cyc)=Rnd#(1.0,1.1)
      If pRole(cyc)=1 Then pAnimSpeed#(cyc)=PercentOf#(pAnimSpeed#(cyc),80)
      If pRole(cyc)=2
       If pState(cyc)=20 Then pAnimSpeed#(cyc)=PercentOf#(pAnimSpeed#(cyc),175)
       If pState(cyc)=22 Or pState(cyc)=25 Then pAnimSpeed#(cyc)=PercentOf#(pAnimSpeed#(cyc),110)
      EndIf
      If pRole(cyc)=4 Then pAnimSpeed#(cyc)=PercentOf#(pAnimSpeed#(cyc),120)
      If songStyle(gamAlbum,songFoc)=1 Or songStyle(gamAlbum,songFoc)=4 Or songStyle(gamAlbum,songFoc)=7
       pAnimSpeed#(cyc)=PercentOf#(pAnimSpeed#(cyc),65)
       transition=20
      EndIf
      If songStyle(gamAlbum,songFoc)=3 Or songStyle(gamAlbum,songFoc)=6 Or songStyle(gamAlbum,songFoc)=9
       pAnimSpeed#(cyc)=PercentOf#(pAnimSpeed#(cyc),135)
       transition=10
      EndIf
      Animate p(cyc),1,pAnimSpeed#(cyc),pSeq(cyc,pState(cyc)),transition
     EndIf
     pOldState(cyc)=pState(cyc)
    EndIf
	;facial expressions
	If songPlay<>0
	 randy=Rnd(0,200)
     If randy=<1 Then pEyes(cyc)=Rnd(1,3);charEyes(pChar(cyc)) 
	 If songTone(gamAlbum,songFoc)=>1 And songTone(gamAlbum,songFoc)=<3 Then pEyes(cyc)=songTone(gamAlbum,songFoc)
	EndIf 
    FacialExpressions(cyc)
    ;shadows
    If optShadows>0
     For limb=1 To 50
      If pShadow(cyc,limb)>0
       PositionEntity pShadow(cyc,limb),EntityX(pLimb(cyc,limb),1),pY#(cyc)+0.1,EntityZ(pLimb(cyc,limb),1)
       RotateEntity pShadow(cyc,limb),90,EntityYaw(pLimb(cyc,limb),1),0
       If KeyDown(87) Then HideEntity pShadow(cyc,limb)
      EndIf
     Next
    EndIf
    ;hiding cheat
    ;If KeyDown(87) Then HideEntity p(cyc)
   EndIf
  Next

  ;ATMOSPHERE
  ManageAtmos()
  ;crowd management
  ManageCrowd()
  ;video displays
  VideoScreens()

  ;CAMERA
  Camera()
  ;eyeball override
  ;PointEntity cam,eyes 
  ;hide world fiddle
  If KeyDown(87) Then HideEntity world

 If screenAgenda<>4 Or photoTim=0 Then UpdateWorld
 Next

 ;ANIMATION OVERRIDE
 For cyc=1 To no_plays
  If pChar(cyc)>0 And pFoc(cyc)>0 And pChar(pFoc(cyc))>0
   PointHead(cyc,FindChild(p(pFoc(cyc)),"Head"))
  EndIf
 Next

 ;RENDER SCENE 
 RenderWorld 1
 ;save shots for video
 If gotim>0
  CopyRect rX#(400)-256,rY#(275)-128,512,256,0,0,0,TextureBuffer(tVideo(10)) ;live feed
  randy=Rnd(0,500)
  If (randy=<1 And songPlay>0) Or gotim=1 Or gotim=100
   CopyRect rX#(400)-256,rY#(275)-128,512,256,0,0,0,TextureBuffer(tVideo(11)) ;sporadic feed 1
   If game=1 Then GrabImage gPressPhoto,rX#(400),rY#(275) ;press photo
  EndIf
  If randy=1 Then CopyRect rX#(400)-256,rY#(275)-128,512,256,0,0,0,TextureBuffer(tVideo(12)) ;sporadic feed 2
 EndIf
  
 ;POST-RENDER DETAILS
 For cyc=1 To no_plays
  ;reset expressions
  ResetExpressions(cyc)
 Next

 ;DISPLAY
 ;PERFORMANCE SEQUENCE
 If screenAgenda=0
  ;track listing
  If screenState=1
   DrawImage gLogo(2),rX#(400),rY#(45)
   If game=0 Then TrackList(3)
   If game=1 Then TrackList(0)
  EndIf
  ;promo text
  speaker=0
  If screenState=0 Then DisplayPromo()
  ;song scores
  If entPopShow=0 And songPlay>songReactor-65 Then DrawImage gPopRating(1),rX#(350)+Rnd(-10,10),rY#(560)+Rnd(-10,10)
  If entPopShow>0 Then DrawImage gPopRating(entPopShow),rX#(350),rY#(560)
  If entArtShow=0 And songPlay>songReactor-30 Then DrawImage gArtRating(1),rX#(450)+Rnd(-10,10),rY#(560)+Rnd(-10,10)
  If entArtShow>0 Then DrawImage gArtRating(entArtShow),rX#(450),rY#(560)
  ;exit prompt
  SetFont font(2)
  If songPlay>songReactor+100 Then Outline(">>> CLICK TO FADE OUT >>>",rX#(400),rY#(585),0,0,0,80,70,70)
 EndIf
 ;RECORDING STUDIO MENU
 If screenAgenda=2
  ;main menu
  If screenState=0
   DrawOption(1,rX#(400),rY#(495),"REHEARSE PLAYLIST","")
   DrawOption(2,rX#(400),rY#(530),"EDIT PLAYLIST","")
   DrawOption(3,rX#(400),rY#(570),"<<< EXIT <<<","")
  EndIf
  ;track listing
  If screenState=1 Then TrackList(0) ;for playing
  If screenState=2 Then TrackList(1) ;for editing
  DrawImage gLogo(2),rX#(400),rY#(45)
  ;exit prompt
  If songPlay>10 Then DrawTrack(songFoc,rX#(400),rY#(550),0)
  SetFont font(2)
  If songPlay>200 Then Outline(">>> CLICK TO FADE OUT >>>",rX#(400),rY#(580),0,0,0,80,70,70)
 EndIf
 ;PHOTO SHOOT
 If screenAgenda=4 
  ;song selection
  If screenState=1 And gotim>20
   DrawImage gLogo(2),rX#(400),rY#(45)
   TrackList(0) 
  EndIf
  ;preview
  If screenState=-1
   Color 0,0,0
   Rect 0,0,rX#(400)-rY#(295),rY#(600),1 : Rect rX#(400)+rY#(295),0,rX#(800),rY#(600),1
   Rect 0,0,rX#(800),rY#(5),1 : Rect 0,rY#(595),rX#(800),rY#(5),1
   DrawImage gLabel(charFed(gamChar)),(rX#(400)-rY#(295))+(ImageWidth(gLabel(charFed(gamChar)))/2)+10,rY#(595)-(ImageHeight(gLabel(charFed(gamChar)))/2)-10
   If AverageReputation(gamChar)<70 Then DrawImage gAdvisory,(rX#(400)+rY#(295))-80,rY#(536)
   SqueezeCoverFont(ArtistName$(gamChar),rY#(350),rY#(30))
   Outline(ArtistName$(gamChar),rX#(400),rY#(5)+40,0,0,0,Rnd(50,255),Rnd(50,255),Rnd(50,255))
   namer$=albumTitle$(gamAlbum)
   If albumRelease(gamAlbum)=>1 And albumRelease(gamAlbum)=<14
    namer$=songTitle$(gamAlbum,albumRelease(gamAlbum))
   EndIf
   SqueezeCoverFont(namer$,rY#(350),rY#(40))
   Outline(namer$,rX#(400),rY#(5)+85,0,0,0,Rnd(50,255),Rnd(50,255),Rnd(50,255))
   ;assistance
   If photoTim=0
    DrawImage gCrosshair,rX#(400),rY#(300)
    SetFont font(2)
    If flashTim>20
     Outline("PRESS ENTER",rX#(400),rY#(300)-15,0,0,0,255,255,255) 
     Outline("TO TAKE PHOTO",rX#(400),rY#(300)+15,0,0,0,255,255,255) 
     Outline("USE CURSORS AND A/Z TO POSITION CAMERA",rX#(400),rY#(570),0,0,0,255,255,255)
    EndIf
   EndIf
  EndIf
 EndIf
 ;cursor
 If foc<>oldfoc And gotim>0 Then oldfoc=foc : PlaySound sMenuSelect 
 If go=0 And (screenAgenda<>4 Or photoTim=0) Then DrawImage gCursor,MouseX(),MouseY()
 ;diagnostics
 ;SetFont font(1)
 ;Outline("camX#: "+camX#,rX#(100),rY#(50),0,0,0,255,255,255)
 ;Outline("camY#: "+camY#,rX#(100),rY#(65),0,0,0,255,255,255)
 ;Outline("camZ#: "+camZ#,rX#(100),rY#(80),0,0,0,255,255,255)
 ;Outline("camTX#: "+camTX#,rX#(100),rY#(100),0,0,0,255,255,255)
 ;Outline("camTY#: "+camTY#,rX#(100),rY#(115),0,0,0,255,255,255)
 ;Outline("camTZ#: "+camTZ#,rX#(100),rY#(130),0,0,0,255,255,255) 
 ;Outline("camAccel: "+camAccel,rX#(100),rY#(150),0,0,0,255,255,255)  
 ;mask shaky start
 If gotim=<0 Then Loader("Please Wait","Preparing To Play")

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()
 ;artwork photo
 If screenAgenda=4 And go=1
  PlaySound sCamera
  albumPhoto(gamAlbum)=CreateImage(rY#(600),rY#(600))
  GrabImage albumPhoto(gamAlbum),rX#(400),rY#(300)
 EndIf

Wend
;restore sound
Loader("Please Wait","Restoring Sound")
FreeTimer timer
StopChannel chCrowd
StopChannel chAtmos
FreeSound sAtmos
If ChannelPlaying(chSong)>0 Then StopChannel(chSong)
If screenAgenda<>2
 LoopSound sTheme
 chTheme=PlaySound(sTheme)
EndIf
ChannelPitch chTheme,44010
songPlay=0
;remove camera
Loader("Please Wait","Removing Camera")
FreeEntity cam
FreeEntity camPivot
FreeEntity dummy
;remove world
Loader("Please Wait","Removing Set")
FreeEntity world
FreeEntity light
FreeEntity lightPivot
;remove variable videos
FreeTexture tVideo(6)
;remove players
For cyc=1 To no_plays
 If pChar(cyc)>0
  Loader("Please Wait","Removing "+charName$(pChar(cyc))) 
  FreeEntity p(cyc)
  For limb=1 To 50
   If pShadow(cyc,limb)>0
    FreeEntity pShadow(cyc,limb)
   EndIf 
  Next
 EndIf
Next
;process photo
If game=1 And screenAgenda<>4
 Loader("Please Wait","Processing Photo")
 ResizeImage gPressPhoto,250,130
 SaveImage(gPressPhoto,"Graphics/Articles/Photo.bmp")
 FreeImage gPressPhoto
EndIf
;universal flush
ClearWorld 1,1,0
;restore resolution
ChangeResolution(optMenuRes,1)
;proceed
screen=1
If game=1 
 screen=33
 If screenAgenda=2 Then screen=20
 If arenaLocation=1 And charFed(gamChar)=5
  screen=20
  If entNightTotal=>3 Then negChar=pChar(6) : screen=52
 EndIf
EndIf
;process artwork photo
If game=1 And screenAgenda=4
 Loader("Please Wait","Processing Photo")
 ResizeImage albumPhoto(gamAlbum),150,150
 SaveImage(albumPhoto(gamAlbum),"Data/Slot0"+slot+"/Album Covers/Album"+Dig$(gamAlbum,10)+".JPG")
 MaskImage albumPhoto(gamAlbum),255,0,255
 screen=21
EndIf
End Function

;-----------------------------------------------------------------
;////////////////////// RELATED FUNCTIONS ////////////////////////
;-----------------------------------------------------------------

;CROWD REACTION
Function Pop(sound,vol#)
 ;determine volume
 If vol#=0 Then vol#=Rnd(0.5,1.1) 
 If vol#>crowdVol# Then vol#=crowdVol#
 attendance#=25+arenaAttendance
 If attendance#>100 Then attendance#=100
 If arenaCapacity(arenaLocation)>2000 And arenaCapacity(arenaLocation)<10000 Then attendance#=attendance#-(attendance#/4)
 If arenaCapacity(arenaLocation)=<2000 Then attendance#=attendance#/2 
 If arenaAttendance=0 Then attendance#=0 
 vol#=PercentOf#(vol#,attendance#)
 ;guarantee sound
 If (songPlay<>0 And songIntro>0) Or no_performed=no_songs
  If vol#<0.25 Then vol#=0.25
 EndIf
 ;deliver sound
 If sound>0
  SoundVolume sound,vol#
  PlaySound sound
 EndIf
End Function

;COUNT VISIBLES
Function CountVisibles(band) 
 visibles=0
 If band>0
  For count=1 To 5
   member=charRoster(band,count)
   If member>0 And charRole(member)>0
    If charVacant(member)=0 Or game=0 Then visibles=visibles+1
   EndIf
  Next
 EndIf
 Return visibles
End Function

;LOAD PERFORMERS
Function LoadPerformers()
backSpot=0
For cyc=1 To no_plays
 If pChar(cyc)>0
  ;assess role
  pRole(cyc)=charRole(pChar(cyc))
  If charRole(pChar(cyc))=0
   If arenaLocation<>1 And arenaLocation<>3 Then pRole(cyc)=6
   If CountVisibles(charBand(gamChar))=0 And pChar(cyc)=gamChar Then pRole(cyc)=6
  EndIf
  If cyc>5 Then pRole(cyc)=0
  If pRole(cyc)>0 And gamLeader=0
   gamLeader=cyc
   If camFoc<>6 Then camFoc=cyc
  EndIf
  ;load model
  Loader("Please Wait","Loading "+charName$(pChar(cyc)))
  p(cyc)=LoadAnimMesh("Characters/Models/Model"+Dig$(charBuild(pChar(cyc)),10)+".3ds")
  scaler#=0.055+(GetPercent#(charHeight(pChar(cyc)),24)/10000)
  ScaleEntity p(cyc),scaler#,scaler#,scaler# 
  ApplyCostume(cyc)
  ApplyInstruments(cyc,pRole(cyc))
  ;backstage (standing)
  If cyc=6 Or (backSpot=0 And no_plays=5) Then seated=1 Else seated=0
  If pRole(cyc)=0 And seated=0
   pSeq(cyc,1000)=LoadAnimSeq(p(cyc),"Characters/Animation/Female.3ds")
   pSeq(cyc,1002)=LoadAnimSeq(p(cyc),"Characters/Animation/Dancing.3ds")
   pSeq(cyc,1010)=LoadAnimSeq(p(cyc),"Characters/Animation/Gestures.3ds")
   If GetGender(pChar(cyc))=1
    pSeq(cyc,1)=ExtractAnimSeq(p(cyc),135,175,pSeq(cyc,1000)) ;feminine
   Else
    randy=Rnd(1,4)
    If randy=1 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),490,530,pSeq(cyc,1002)) ;standing straight
    If randy=2 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),2110,2170,pSeq(cyc,1010)) ;standing rubbing chin
    If randy=3 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),160,220,pSeq(cyc,1002)) ;standing hands on hips
    If randy=4 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),2020,2080,pSeq(cyc,1010)) ;standing folded arms
   EndIf
   backSpot=backSpot+1
   If backSpot=1 Then pX#(cyc)=-15 : pY#(cyc)=3 : pZ#(cyc)=-105 : pA#(cyc)=350
   If backSpot=2 Then pX#(cyc)=13 : pY#(cyc)=3 : pZ#(cyc)=-105 : pA#(cyc)=10
   If backSpot=3 Then pX#(cyc)=-30 : pY#(cyc)=3 : pZ#(cyc)=-95 : pA#(cyc)=340
   If backSpot=4 Then pX#(cyc)=28 : pY#(cyc)=3 : pZ#(cyc)=-95 : pA#(cyc)=20
   If backSpot=5 Then pX#(cyc)=-2 : pY#(cyc)=3 : pZ#(cyc)=-115 : pA#(cyc)=0
  EndIf
  ;backstage (seated)
  If pRole(cyc)=0 And seated=1
   pSeq(cyc,1010)=LoadAnimSeq(p(cyc),"Characters/Animation/Gestures.3ds") 
   randy=Rnd(1,9)
   If randy=1 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),1480,1520,pSeq(cyc,1010)) ;sitting at desk (hands spread)
   If randy=2 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),2280,2320,pSeq(cyc,1010)) ;sitting at desk (hands overlapped)
   If randy=3 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),2330,2370,pSeq(cyc,1010)) ;sitting at desk (hands clasped)
   If randy=4 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),2180,2220,pSeq(cyc,1010)) ;sitting rubbing chin
   If randy=5 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),2230,2270,pSeq(cyc,1010)) ;sitting arms folded
   If randy=6 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),2480,2520,pSeq(cyc,1010)) ;sitting relaxed
   If randy=7 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),2430,2470,pSeq(cyc,1010)) ;sitting hands behind head
   If randy=8 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),2380,2420,pSeq(cyc,1010)) ;sitting arms on sides
   If randy=9 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),1530,1570,pSeq(cyc,1010)) ;sitting cross-legged
   backSpot=backSpot+1
   If arenaLocation=1 Then pX#(cyc)=0 : pY#(cyc)=5 : pZ#(cyc)=-67 : pA#(cyc)=0
   If arenaLocation=3 Then pX#(cyc)=-2 : pY#(cyc)=2 : pZ#(cyc)=-94 : pA#(cyc)=0
  EndIf
  ;vocalist animations
  If pRole(cyc)=1
   pSeq(cyc,1000)=LoadAnimSeq(p(cyc),"Characters/Animation/Female.3ds")
   pSeq(cyc,1001)=LoadAnimSeq(p(cyc),"Characters/Animation/Vocals.3ds")
   pSeq(cyc,1002)=LoadAnimSeq(p(cyc),"Characters/Animation/Dancing.3ds")
   If GetGender(pChar(cyc))=1
    pSeq(cyc,1)=ExtractAnimSeq(p(cyc),135,175,pSeq(cyc,1000)) ;rest (female)
   Else
    pSeq(cyc,1)=ExtractAnimSeq(p(cyc),490,530,pSeq(cyc,1002)) ;rest (male)
   EndIf
   pSeq(cyc,10)=ExtractAnimSeq(p(cyc),30,90,pSeq(cyc,1001)) ;speech
   pSeq(cyc,20)=ExtractAnimSeq(p(cyc),360,420,pSeq(cyc,1001)) ;performance [side sway]
   pSeq(cyc,21)=ExtractAnimSeq(p(cyc),30,90,pSeq(cyc,1001)) ;performance [speech]
   pSeq(cyc,22)=ExtractAnimSeq(p(cyc),290,350,pSeq(cyc,1001)) ;performance [hand gesture]
   pSeq(cyc,23)=ExtractAnimSeq(p(cyc),430,550,pSeq(cyc,1001)) ;performance [clasped hands] 
   pSeq(cyc,24)=ExtractAnimSeq(p(cyc),560,620,pSeq(cyc,1001)) ;performance [held high]
   pSeq(cyc,25)=ExtractAnimSeq(p(cyc),790,850,pSeq(cyc,1001)) ;performance [rap]
   pSeq(cyc,26)=ExtractAnimSeq(p(cyc),630,690,pSeq(cyc,1001)) ;performance [lean low] 
   pSeq(cyc,27)=ExtractAnimSeq(p(cyc),700,780,pSeq(cyc,1001)) ;performance [headbanging]
  EndIf
  ;dancer animations
  If pRole(cyc)=2
   pSeq(cyc,1000)=LoadAnimSeq(p(cyc),"Characters/Animation/Female.3ds")
   pSeq(cyc,1001)=LoadAnimSeq(p(cyc),"Characters/Animation/Vocals.3ds")
   pSeq(cyc,1002)=LoadAnimSeq(p(cyc),"Characters/Animation/Dancing.3ds")
   pSeq(cyc,1010)=LoadAnimSeq(p(cyc),"Characters/Animation/Sidestep.3ds")
   If GetGender(pChar(cyc))=1
    pSeq(cyc,1)=ExtractAnimSeq(p(cyc),135,175,pSeq(cyc,1000)) ;rest (female)
   Else
    pSeq(cyc,1)=ExtractAnimSeq(p(cyc),160,220,pSeq(cyc,1002)) ;rest (male)
   EndIf
   pSeq(cyc,10)=ExtractAnimSeq(p(cyc),100,280,pSeq(cyc,1001)) ;speech
   pSeq(cyc,20)=ExtractAnimSeq(p(cyc),750,870,pSeq(cyc,1002)) ;performance [side claps] 
   pSeq(cyc,21)=ExtractAnimSeq(p(cyc),540,610,pSeq(cyc,1002)) ;performance [forward steps]
   pSeq(cyc,22)=ExtractAnimSeq(p(cyc),620,670,pSeq(cyc,1002)) ;performance [hip grind]
   pSeq(cyc,23)=ExtractAnimSeq(p(cyc),680,740,pSeq(cyc,1002)) ;performance [foot tap]
   pSeq(cyc,24)=ExtractAnimSeq(p(cyc),280,340,pSeq(cyc,1010)) ;performance [side steps] 
   pSeq(cyc,25)=ExtractAnimSeq(p(cyc),880,940,pSeq(cyc,1002)) ;performance [knee crosses]
   pSeq(cyc,26)=ExtractAnimSeq(p(cyc),950,1010,pSeq(cyc,1002)) ;performance [side swivels]
  EndIf
  ;guitarist animations
  If pRole(cyc)=3
   pSeq(cyc,1003)=LoadAnimSeq(p(cyc),"Characters/Animation/Guitarist.3ds")
   pSeq(cyc,1)=ExtractAnimSeq(p(cyc),100,140,pSeq(cyc,1003)) ;rest
   pSeq(cyc,10)=ExtractAnimSeq(p(cyc),30,90,pSeq(cyc,1003)) ;speech
   pSeq(cyc,20)=ExtractAnimSeq(p(cyc),150,210,pSeq(cyc,1003)) ;performance [strum backwards]
   pSeq(cyc,21)=ExtractAnimSeq(p(cyc),220,280,pSeq(cyc,1003)) ;performance [strum forwards]
   pSeq(cyc,22)=ExtractAnimSeq(p(cyc),290,350,pSeq(cyc,1003)) ;performance [finger strings]
   pSeq(cyc,23)=ExtractAnimSeq(p(cyc),360,420,pSeq(cyc,1003)) ;performance [headbanging]
  EndIf
  ;drummer animations
  If pRole(cyc)=4
   pSeq(cyc,1004)=LoadAnimSeq(p(cyc),"Characters/Animation/Drummer.3ds")
   pSeq(cyc,1)=ExtractAnimSeq(p(cyc),30,70,pSeq(cyc,1004)) ;rest
   pSeq(cyc,10)=ExtractAnimSeq(p(cyc),30,70,pSeq(cyc,1004)) ;speech
   pSeq(cyc,20)=ExtractAnimSeq(p(cyc),350,410,pSeq(cyc,1004)) ;performance [generic strikes)
   pSeq(cyc,21)=ExtractAnimSeq(p(cyc),80,200,pSeq(cyc,1004)) ;performance [alternate strikes)
   pSeq(cyc,22)=ExtractAnimSeq(p(cyc),210,270,pSeq(cyc,1004)) ;performance [cymbal persistence)
   pSeq(cyc,23)=ExtractAnimSeq(p(cyc),420,480,pSeq(cyc,1004)) ;performance [hihat persistence)
   pSeq(cyc,24)=ExtractAnimSeq(p(cyc),490,550,pSeq(cyc,1004)) ;performance [headbanging)
  EndIf
  ;keyboardist animations
  If pRole(cyc)=5
   pSeq(cyc,1005)=LoadAnimSeq(p(cyc),"Characters/Animation/Keyboards.3ds")
   pSeq(cyc,1)=ExtractAnimSeq(p(cyc),30,70,pSeq(cyc,1005)) ;rest
   pSeq(cyc,10)=ExtractAnimSeq(p(cyc),30,70,pSeq(cyc,1005)) ;speech
   pSeq(cyc,20)=ExtractAnimSeq(p(cyc),80,140,pSeq(cyc,1005)) ;performance [generic chords]
   pSeq(cyc,21)=ExtractAnimSeq(p(cyc),150,210,pSeq(cyc,1005)) ;performance [low and enthusiastic]
   pSeq(cyc,22)=ExtractAnimSeq(p(cyc),220,280,pSeq(cyc,1005)) ;performance [rock back]
  EndIf
  ;DJ animations
  If pRole(cyc)=6
   pSeq(cyc,1006)=LoadAnimSeq(p(cyc),"Characters/Animation/DJ.3ds")
   pSeq(cyc,1)=ExtractAnimSeq(p(cyc),30,70,pSeq(cyc,1006)) ;rest
   pSeq(cyc,10)=ExtractAnimSeq(p(cyc),30,70,pSeq(cyc,1006)) ;speech
   pSeq(cyc,20)=ExtractAnimSeq(p(cyc),80,140,pSeq(cyc,1006)) ;performance [generic spins]
   pSeq(cyc,21)=ExtractAnimSeq(p(cyc),150,210,pSeq(cyc,1006)) ;performance [leaning forward]
   pSeq(cyc,22)=ExtractAnimSeq(p(cyc),220,280,pSeq(cyc,1006)) ;performance [scratching left disc]
  EndIf
  Animate p(cyc),1,0.5,pSeq(cyc,1),0
  ;formations
  If pRole(cyc)>0
   pY#(cyc)=arenaStageY# : pA#(cyc)=180
   If gamFormation=0 ;straight line
    If cyc=1 Then pX#(cyc)=arenaStageX# : pZ#(cyc)=arenaStageZ#+15
    If cyc=2 Then pX#(cyc)=arenaStageX#-25 : pZ#(cyc)=arenaStageZ#+15
    If cyc=3 Then pX#(cyc)=arenaStageX#+25 : pZ#(cyc)=arenaStageZ#+15
    If cyc=4 Then pX#(cyc)=arenaStageX#-50 : pZ#(cyc)=arenaStageZ#+15
    If cyc=5 Then pX#(cyc)=arenaStageX#+50 : pZ#(cyc)=arenaStageZ#+15
   EndIf
   If gamFormation=1 ;staggered line
    If cyc=1 Then pX#(cyc)=arenaStageX# : pZ#(cyc)=arenaStageZ#+5
    If cyc=2 Then pX#(cyc)=arenaStageX#-20 : pZ#(cyc)=arenaStageZ#+20
    If cyc=3 Then pX#(cyc)=arenaStageX#+20 : pZ#(cyc)=arenaStageZ#+20
    If cyc=4 Then pX#(cyc)=arenaStageX#-40 : pZ#(cyc)=arenaStageZ#+5
    If cyc=5 Then pX#(cyc)=arenaStageX#+40 : pZ#(cyc)=arenaStageZ#+5
   EndIf
   If gamFormation=2 ;arrowed line
    If cyc=1 Then pX#(cyc)=arenaStageX# : pZ#(cyc)=arenaStageZ#
    If cyc=2 Then pX#(cyc)=arenaStageX#-20 : pZ#(cyc)=arenaStageZ#+15
    If cyc=3 Then pX#(cyc)=arenaStageX#+20 : pZ#(cyc)=arenaStageZ#+15
    If cyc=4 Then pX#(cyc)=arenaStageX#-40 : pZ#(cyc)=arenaStageZ#+30
    If cyc=5 Then pX#(cyc)=arenaStageX#+40 : pZ#(cyc)=arenaStageZ#+30
   EndIf
   If gamFormation=3 ;diamond
    If cyc=1 Then pX#(cyc)=arenaStageX# : pZ#(cyc)=arenaStageZ#
    If cyc=2 Then pX#(cyc)=arenaStageX#-35 : pZ#(cyc)=arenaStageZ#+30
    If cyc=3 Then pX#(cyc)=arenaStageX#+35 : pZ#(cyc)=arenaStageZ#+30
    If cyc=4 Then pX#(cyc)=arenaStageX# : pZ#(cyc)=arenaStageZ#+60
    If cyc=5 Then pX#(cyc)=arenaStageX# : pZ#(cyc)=arenaStageZ#+30
   EndIf
   If gamFormation=4 ;spear head
    If cyc=1 Then pX#(cyc)=arenaStageX# : pZ#(cyc)=arenaStageZ#
    If cyc=2 Then pX#(cyc)=arenaStageX#-35 : pZ#(cyc)=arenaStageZ#+25
    If cyc=3 Then pX#(cyc)=arenaStageX#+35 : pZ#(cyc)=arenaStageZ#+25
    If cyc=4 Then pX#(cyc)=arenaStageX#-10 : pZ#(cyc)=arenaStageZ#+50
    If cyc=5 Then pX#(cyc)=arenaStageX#+20 : pZ#(cyc)=arenaStageZ#+50
   EndIf
   If gamFormation=5 ;spear butt
    If cyc=1 Then pX#(cyc)=arenaStageX#-10 : pZ#(cyc)=arenaStageZ#
    If cyc=2 Then pX#(cyc)=arenaStageX#-35 : pZ#(cyc)=arenaStageZ#+25
    If cyc=3 Then pX#(cyc)=arenaStageX#+35 : pZ#(cyc)=arenaStageZ#+25
    If cyc=4 Then pX#(cyc)=arenaStageX# : pZ#(cyc)=arenaStageZ#+40
    If cyc=5 Then pX#(cyc)=arenaStageX#+10 : pZ#(cyc)=arenaStageZ#
   EndIf
  EndIf
  PositionEntity p(cyc),pX#(cyc),pY#(cyc),pZ#(cyc)
  RotateEntity p(cyc),0,pA#(cyc),0
  ;values
  pOldEyes(cyc)=-1 : pEyes(cyc)=charEyes(pChar(cyc))
  pSpeaking(cyc)=0 : pFoc(cyc)=0
  If cyc=6 And gamLeader>0 Then pFoc(cyc)=gamLeader
  pAnim(cyc)=0 : pAnimTim(cyc)=0
  pState(cyc)=1 : pOldState(cyc)=-1
  ;shadows
  LoadShadows(cyc)
 EndIf
Next
End Function

;LOAD SHADOWS
Function LoadShadows(cyc)
 For limb=1 To 50
  pShadow(cyc,limb)=0
  If (optShadows>0 And limb=36) Or (optShadows=2 And (limb=1 Or (limb=>6 And limb=<8) Or (limb=>19 And limb=<21) Or limb=40 Or limb=41 Or limb=43 Or limb=44))
   ;load sprite
   pShadow(cyc,limb)=LoadSprite("World/Sprites/Shadow.png",2)
   ScaleSprite pShadow(cyc,limb),13,13
   If limb<>36 Then ScaleSprite pShadow(cyc,limb),10,10
   If limb=8 Or limb=21 Or limb=41 Or limb=44 Then ScaleSprite pShadow(cyc,limb),8,8
   RotateEntity pShadow(cyc,limb),90,0,0
   SpriteViewMode pShadow(cyc,limb),2
   ;set transparency
   EntityAlpha pShadow(cyc,limb),0.1
   If optShadows=2 And (limb=36 Or limb=8 Or limb=21) Then EntityAlpha pShadow(cyc,limb),0.2
   If optShadows=1 Then EntityAlpha pShadow(cyc,limb),0.5
   If optShadows=0 Then EntityAlpha pShadow(cyc,limb),0 
   EntityColor pShadow(cyc,limb),10,10,10
  EndIf
 Next 
End Function

;POINT HEAD
Function PointHead(cyc,entity)
 ;identify limbs involved
 limb=FindChild(p(cyc),"Head")
 source=FindChild(p(cyc),"Body")
 ;stabilize and point
 RotateEntity limb,EntityPitch(source),EntityYaw(source),EntityRoll(source) 
 PointEntity limb,entity
 ;X limitations
 If EntityPitch(limb)<EntityPitch(source)-60 Then RotateEntity limb,EntityPitch(source)-60,EntityYaw(limb),EntityRoll(limb)
 If EntityPitch(limb)>EntityPitch(source)+10 Then RotateEntity limb,EntityPitch(source)+10,EntityYaw(limb),EntityRoll(limb)
 ;Y limitations
 If EntityYaw(limb)<EntityYaw(source)-40 Then RotateEntity limb,EntityPitch(limb),EntityYaw(source)-40,EntityRoll(limb)
 If EntityYaw(limb)>EntityYaw(source)+40 Then RotateEntity limb,EntityPitch(limb),EntityYaw(source)+40,EntityRoll(limb) 
 ;Z limitations
 RotateEntity limb,EntityPitch(limb),EntityYaw(limb),0
 ;preserve long hair
 hair=FindChild(p(cyc),"H_Long")
 pitch=-EntityPitch(limb)
 If pitch<10 Then pitch=pitch+(GetDiff#(pitch,10)/4)
 RotateEntity hair,pitch,-(EntityYaw(limb)/2),0
End Function

;COUNT SONGS
Function CountSongs(album)
 value=0
 For count=1 To 14
  If songState(album,count)>0 Then value=value+1
 Next
 Return value
End Function

;COUNT SINGLES
Function CountSingles(album)
 value=0
 For count=1 To 14
  If songState(album,count)=2 Then value=value+1
 Next
 Return value
End Function

;IDENTIFY HIGHEST RATED SONG
Function BestSong(album,task) ;1=pop, 2=art
 hi=0
 For count=1 To 14
  If songState(album,count)>0
   If task=1 And songPop(album,count)>hi Then hi=songPop(album,count)
   If task=2 And songArt(album,count)>hi Then hi=songArt(album,count)
  EndIf
 Next
 Return hi
End Function

;DIGEST AVERAGE SCORE (for albums)
Function GetAlbumScore(album,task) ;1=Pop, 2=Art
 ;get average
 value=0
 divider=CountSongs(album)
 If divider<8 Then divider=8
 For count=1 To 14
  If task=1 And songState(album,count)>0 Then value=value+songPop(album,count) 
  If task=2 And songState(album,count)>0 Then value=value+songArt(album,count) 
 Next
 average#=Float#(value)/divider
 ;calculate rating
 value=1
 If average#>2.0 Then value=2
 If average#>3.0 Then value=3 
 If average#>3.5 Then value=4
 If average#>4.25 Then value=5
 Return value
End Function

;CALCULATE PRODUCTION RATING
Function GetProduceScore(band)
 value=1
 For count=1 To 5
  char=charRoster(band,count)
  If char>0 And (char=band Or band=gamChar) And (charVacant(char)=0 Or charBand(char)<>gamChar)
   stat=charProduce(char)-25
   If charRole(char)=0 Or charBand(char)<>gamChar Then stat=PercentOf#(stat,110)
   randy=Rnd(0,stat)
   If randy=>10 And value<2 Then value=2
   If randy=>20 And value<3 Then value=3
   If randy=>30 And value<4 Then value=4
   If randy=>40 And value<5 Then value=5
  EndIf
 Next
 Return value
End Function 

;CALCULATE WRITING RATING
Function GetWritingScore(band)
 value=1
 For count=1 To 5
  char=charRoster(band,count)
  If char>0 And (char=band Or band=gamChar) And (charVacant(char)=0 Or charBand(char)<>gamChar)
   stat=charWriting(char)-25
   If charRole(char)=0 Or charBand(char)<>gamChar Then stat=PercentOf#(stat,110)
   randy=Rnd(0,stat)
   If randy=>10 And value<2 Then value=2
   If randy=>20 And value<3 Then value=3
   If randy=>30 And value<4 Then value=4
   If randy=>40 And value<5 Then value=5
  EndIf
 Next
 Return value
End Function 

;CALCULATE PERFORMANCE RATING
Function GetPerformScore(band,limit)
 value=1
 For cyc=1 To 5
  char=pChar(cyc)
  If char>0 And pRole(cyc)>0
   stat=charPerform(char)-25
   If pRole(cyc)=2 Or pRole(cyc)=4 Or pRole(cyc)=6 Then stat=PercentOf#(stat,110)
   randy=Rnd(0,stat)
   If randy=>10 And value<2 Then value=2
   If randy=>20 And value<3 Then value=3
   If randy=>30 And value<4 Then value=4
   If randy=>40 And value<5 Then value=5
  EndIf
 Next
 If limit>0 And value>limit Then value=limit
 Return value
End Function 

;CALCULATE TALENT RATING
Function GetTalentScore(band,limit)
 value=1
 For cyc=1 To 5
  char=pChar(cyc)
  If char>0 And pRole(cyc)>0
   stat=charTalent(char)-25
   If pRole(cyc)=1 Or pRole(cyc)=3 Or pRole(cyc)=5 Then stat=PercentOf#(stat,110)
   randy=Rnd(0,stat)
   If randy=>10 And value<2 Then value=2
   If randy=>20 And value<3 Then value=3
   If randy=>30 And value<4 Then value=4
   If randy=>40 And value<5 Then value=5
  EndIf
 Next
 If limit>0 And value>limit Then value=limit
 Return value
End Function 

;DIGEST AVERAGE SCORE (for performances)
Function GetNightScore(value)
 value=value/no_songs
 If value<1 Then value=1
 If value>5 Then value=5
 Return value
End Function 

;DRAW TRACK LIST
Function TrackList(task) ;0=for playing, 1=for editing, 2=for singles, 3=for half-editing
 x=400 : y=99
 If task=0 And game=1 And screenAgenda<>2 Then spacer=35 : y=103 Else spacer=34
 changeX=0 : changeY=0 : subfoc=0
 ;exit prompt
 If (screenAgenda=0 And game=0) Or screenAgenda=2
  If task=1 Then namer$="<<< BACK <<<" Else namer$="<<< EXIT <<<"
  DrawOption(0,rX#(400),rY#(580),namer$,"")
 EndIf
 ;run through tracks
 For count=1 To 14
  DrawTrack(count,rX#(x),rY#(y),task)
  y=y+spacer
 Next
 ;song count & loading icon
 If screenAgenda=0 And game=1
  x=540 : remainer=no_songs-no_performed
  If remainer>0
   For count=1 To remainer
    DrawImage gDisc,rX#(x),rY#(45)
    If songTrigger=0 And count=remainer
     Outline("LOADING...",rX#(x)+22,rY#(45)+2,0,0,0,0,0,0) 
     Outline("LOADING...",rX#(x)+20,rY#(45),0,0,175,255,255,255) 
    EndIf
    x=x+25
   Next
  EndIf
 Else
  If songTrigger=0 
   DrawImage gDisc,rX#(565),rY#(45)
   Outline("LOADING...",rX#(585)+2,rY#(45)+2,0,0,0,0,20,0)
   Outline("LOADING...",rX#(585),rY#(45),0,0,175,255,255,255) 
  EndIf
 EndIf
End Function

;DRAW INDIVIDUAL TRACK
Function DrawTrack(count,x,y,task)
  ;monitor hotspots
  If MouseX()=>x-270 And MouseX()<x+270 And MouseY()=>y-12 And MouseY()<y+13 And songPlay=0
   foc=count
   If (task=1 Or task=3) And songState(gamAlbum,count)>0
    If MouseX()=<x-95 Then subfoc=1
    If MouseX()=>x+110 And MouseX()=<x+234 Then subfoc=2
    If MouseX()=>x+242 Then subfoc=3
   EndIf
  EndIf
  If foc=count And songPlay=0 Then DrawImage gTrackHighlight,x-2,y
  ;single CD
  If task=2 And (songState(gamAlbum,count)=2 Or albumRelease(gamAlbum)=count)
   DrawImage gDisc,x-268,y
  EndIf
  ;highlight name box
  If foc=count And (subfoc=1 Or task=0 Or task=3) And songState(gamAlbum,count)>0
   DrawImage gMenu(1),x-183,y
   SetFont font(1)
   Color 255,255,255 : Text x-258,y,count+".",1,1
   SqueezeFont(songTitle$(gamAlbum,count),150,18)
   Outline(songTitle$(gamAlbum,count),x-178,y-1,150,150,150,0,0,175)
  Else
   DrawImage gMenu(2),x-183,y
   SetFont font(1)
   Color 175,175,175 : Text x-258,y,count+".",1,1
   SqueezeFont(songTitle$(gamAlbum,count),150,18)
   Outline(songTitle$(gamAlbum,count),x-178,y-1,100,100,100,0,0,75)
  EndIf
  ;qualities
  If songPop(gamAlbum,count)>0 Then DrawImage gPopRating(songPop(gamAlbum,count)),x-38,y-1 Else DrawImage gPopRating(1),x-38,y-1
  If songArt(gamAlbum,count)>0 Then DrawImage gArtRating(songArt(gamAlbum,count)),x+51,y-1 Else DrawImage gArtRating(1),x+51,y-1
  ;highlight style box
  If task<>2
   If foc=count And (subfoc=2 Or task=0) And songState(gamAlbum,count)>0
    DrawImage gMenu(7),x+170,y
    SqueezeFont(textStyle$(songStyle(gamAlbum,count)),115,18)
    Outline(textStyle$(songStyle(gamAlbum,count)),x+168,y-1,0,0,75,255,255,255)
   Else
    DrawImage gMenu(8),x+170,y
    SqueezeFont(textStyle$(songStyle(gamAlbum,count)),115,18)
    Outline(textStyle$(songStyle(gamAlbum,count)),x+168,y-1,0,0,40,150,150,150)
   EndIf
   ;highlight tone
   If foc=count And subfoc=3 And songState(gamAlbum,count)>0 Then DrawImage gToneHighlight,x+253,y
   DrawImage gTone(songTone(gamAlbum,count)),x+253,y
  EndIf
  ;single data
  If task=2
   namer$="UNRELEASED"
   If songState(gamAlbum,count)=2 Or count=albumRelease(gamAlbum) Then namer$=GetFigure$(songSales(gamAlbum,count))+" copies sold"
   SqueezeFont(namer$,165,18)
   If foc=count 
    DrawImage gMenu(5),x+180,y
    Outline(namer$,x+180,y-1,0,0,75,255,255,255)
   Else
    DrawImage gMenu(6),x+180,y
    Outline(namer$,x+180,y-1,0,0,40,150,150,150)
   EndIf
  EndIf
  ;blackout
  If songState(gamAlbum,count)=0 Or (task=0 And songPlayed(count)=1) Or (task=3 And songPlayed(count)=1)
   DrawImage gTrackBlackout,x-2,y-1 
   If albumState(gamAlbum)<2
    SetFont font(4)
    If task=1 And foc=count And albumProducing(gamAlbum)<>count Then Outline(">>> CLICK TO WORK ON THIS TRACK <<<",x,y,0,0,0,255,200,100)
    If game=1 And albumProducing(gamAlbum)=count Then Outline("CURRENTLY WORKING ON THIS TRACK...",x,y,0,0,0,155,250,150) 
   EndIf
  EndIf
  ;enter new song title
  If MouseDown(1) And keytim=0 And gotim>10 And foc=count And subfoc=1 And task=1 And songState(gamAlbum,foc)=1 And gamAgreement(10+foc)=0
   changeX=x : changeY=y : keytim=10
  EndIf
  ;answer to input call
  If changeX>0 And changeY>0 And count=14
   keytim=10 : FlushKeys() : PlaySound sMenuBrowse
   DrawImage gLogo(2),rX#(400),rY#(45)
   DrawImage gMenu(1),changeX-183,changeY : Flip
   Locate changeX-263,changeY-9 : Color 0,0,175
   SetFont font(3)
   oldTitle$=songTitle$(gamAlbum,foc)
   songTitle$(gamAlbum,foc)=Left$(Input$(""),25) 
   If songTitle$(gamAlbum,foc)="" Then songTitle$(gamAlbum,foc)=oldTitle$
  EndIf
End Function