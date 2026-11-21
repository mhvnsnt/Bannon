;-------------------------------------------------------------------------
;/////////////////////////////// POPSCENE ////////////////////////////////
;-------------------------------------------------------------------------
;~~~~~~~~~~~~~~~~~~~~~ Copyright © Mat Dickie 2004 ~~~~~~~~~~~~~~~~~~~~~~~
;~~~~~~~~~~ This program may not be re-released under any other ~~~~~~~~~~
;~~~~~~~ identity or sold commercially without express permission. ~~~~~~~
;~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

AppTitle "Popscene"
Graphics3D 800,600,16,1
HWMultiTex 0
AutoMidHandle True
SeedRnd(MilliSecs())
SetBuffer BackBuffer()
MoveMouse 500,500

;INCLUDES
Include "Values.bb"
Include "Data.bb"
Include "Menus.bb"
Include "Create.bb"
Include "World.bb"
Include "Promos.bb"
Include "Negotiations.bb"
Include "Booking.bb"
Include "Meetings.bb"
Include "News.bb"
Include "Awards.bb"
Include "Court.bb"
Include "Intro.bb"
;trigger intro
Intro()
;load media
LoadImages()
LoadTextures()
Loader("Please Wait","Loading statistics...")
LoadWorld()
LoadChars()
Loader("Please Wait","Loading portraits...")
LoadPhotos()
Loader("Please Wait","Loading data...")
LoadProgress()
LoadLegends()
;initial album covers
For count=1 To 3
 If gamAlbum(count)>0
  albumPhoto(count,gamAlbum(count))=LoadImage("Album Covers/Career0"+count+"/Album"+Dig$(gamAlbum(count),10)+".jpg")
  MaskImage albumPhoto(count,gamAlbum(count)),255,0,255
 EndIf
Next

;------------ MAIN LOOP (Destiny Provider) -----------------
SeedRnd(MilliSecs())
screen=1
Repeat
 If screen=1 Then Titles()
 If screen=2 Then Create()
 If screen=3 Then CharSelect()
 If screen=4 Then Performance()
 If screen=5 Then Formation()
 If screen=6 Then Negotiations()
 If screen=7 Then LabelSelect()
 If screen=8 Then Calendar()
 If screen=9 Then WeekIntro()
 If screen=10 Then Meeting()
 If screen=11 Then Publishing()
 If screen=12 Then ArrangeVenue()
 If screen=13 Then StageSelect()
 If screen=14 Then WorldNews()
 If screen=15 Then WorldLeaders()
 If screen=16 Then SlotSelect()
 If screen=17 Then Retirement()
 If screen=18 Then CourtCase()
 If screen=19 Then PlasticSurgery()
 If screen=20 Then HallOfFame()
 If screen=21 Then Credits() 
 If screen=22 Then Outro()
 If KeyDown(56) And KeyDown(45) Then End
Until screen=0
End 

;////////////////////////// 4. MAIN PERFORMANCE! /////////////////////////////////////
Function Performance()
;LOAD LOCATION
Loader("Please Wait","Loading world...")
tVideo(7)=LoadTexture("Graphics/Label0"+label+".bmp")
LoadLocation()
;LOAD ATMOSPHERE
Loader("Please Wait","Loading atmosphere...")
LoadAtmos()
;ATTAIN CHARACTERS
no_plays=5
For cyc=1 To no_plays
 If game=1 Then pChar(cyc)=gamChar(slot,cyc) Else pChar(cyc)=0
 If game=1 And charVacant(pChar(cyc))>0 Then pChar(cyc)=0
Next
If game=0
 If charBand(saver)=0 Then pChar(1)=saver
 If charBand(saver)>0 
  pChar(1)=charBand(saver)
  For cyc=2 To 5
   For count=1 To labSize(label)
    char=labRoster(label,count)
    If charBand(char)=charBand(saver) And pChar(cyc)=0 And pChar(1)<>char And pChar(2)<>char And pChar(3)<>char And pChar(4)<>char And pChar(5)<>char
     pChar(cyc)=char
    EndIf
   Next
  Next
 EndIf
EndIf
;avoid an empty stage
no_available=0
For cyc=1 To no_plays
 If charRole(pChar(cyc))>0 Then no_available=no_available+1
Next 
;prepare to find leaders
gamLeader=0 : gamPerformer=0 : gamTalent=0
charPer(0)=0 : charTal(0)=0
;LOAD PERFORMERS
LoadPerformers()
;studio/office extra
cyc=6 : pChar(cyc)=0 : pRole(cyc)=0
If stage=<1
 no_plays=no_plays+1
 If stage=0 Or screenAgenda=2 Or screenAgenda=4 Then pChar(cyc)=labOwner(label) Else pChar(cyc)=73
 Loader("Please Wait","Loading "+charName$(pChar(cyc))+"...")
 p(cyc)=LoadAnimMesh("Models/Bodies/"+textModel$(charModel(pChar(cyc)))+".3ds")
 pSeq(cyc,100)=LoadAnimSeq(p(cyc),"Models/Sequences/Standard.3ds")
 If stage=0 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),330,360,pSeq(cyc,100)) ;boss
 If stage=1 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),370,400,pSeq(cyc,100)) ;producer
 ScaleEntity p(cyc),0.37,0.37,0.37
 ApplyCostume(cyc,pChar(cyc))
 EntityTexture FindChild(p(cyc),"Head"),tEyes(charEyes(pChar(cyc))),0,5 
 If stage=0 Then pX#(cyc)=34 : pY#(cyc)=5 : pZ#(cyc)=2 ;boss
 If stage=1 Then pX#(cyc)=1.75 : pY#(cyc)=3.75 : pZ#(cyc)=-90 ;producer
 PositionEntity p(cyc),pX#(cyc),pY#(cyc),pZ#(cyc)
 RotateEntity p(cyc),0,0,0
 Animate p(cyc),1,0.2,pSeq(cyc,1),0 
EndIf
;LOAD MUSIC
If albumSource(slot,gamAlbum(slot))>no_pools Then albumSource(slot,gamAlbum(slot))=0
If game=0 ;reset album for CD player
 no_songs=14
 albumSource(slot,gamAlbum(slot))=0
 albumTitle$(slot,gamAlbum(slot))="Compact Disc"
EndIf
For count=1 To 15
 If game=0 ;generic songs for CD player
  songTitle$(slot,gamAlbum(slot),count)="Track "+count
  songPop(slot,gamAlbum(slot),count)=5
  songArt(slot,gamAlbum(slot),count)=5 
  songState(slot,gamAlbum(slot),count)=1 
  songStyle(slot,gamAlbum(slot),count)=2
  songTone(slot,gamAlbum(slot),count)=1
 EndIf
 If albumSource(slot,gamAlbum(slot))>0 And songState(slot,gamAlbum(slot),count)>0 And optMusicLoad=1
  Loader("Please Wait","Loading music (Track "+count+")...")
  sSong(count)=LoadSound("Music/MP3 Pool "+Dig$(albumSource(slot,gamAlbum(slot)),10)+"/Track"+Dig$(count,10)+".mp3")
  If sSong(count)=0 Then sSong(count)=LoadSound("Music/MP3 Pool "+Dig$(albumSource(slot,gamAlbum(slot)),10)+"/Track"+Dig$(count,10)+".wav")
  If sSong(count)=0 Then sSong(count)=LoadSound("Music/Last Resorts/Track"+Dig$(count,10)+".wav")
 EndIf
 songPlayed(count)=0
Next
If no_songs>CountSongs(gamAlbum(slot)) Then no_songs=CountSongs(gamAlbum(slot))
no_performed=0
;INIT VALUES
songReactor=550
If albumSource(slot,gamAlbum(slot))=0 Or optMusicLoad=0 Then songReactor=700
entNightPop=0 : entNightArt=0
songTrigger=-1 : songPlay=0 : songVol#=1
promoTim=0 : speaker=0
For count=1 To 10
 promoReact(count)=0
Next
;init cam focus
camFoc=gamLeader
If screenAgenda<>4
 If stage=0 Or (stage=1 And screenAgenda=0) Then camFoc=6
EndIf
;init crowd
If screenAgenda<>2 Then StopChannel chSong
LoopSound sCrowd
chCrowd=PlaySound(sCrowd)
ChannelVolume chCrowd,0
crowdVol#=0 : crowdVolT#=1
crowdPitch#=8000 : crowdPitchT#=8000 
;frame rating
Loader("Please Wait","Preparing to perform...")
UpdateWorld
RenderWorld 1
period=1000/30
time=MilliSecs()-period
;MAIN LOOP
flashTim=0 : photoTim=0
If screenAgenda=4 Then screenState=1 Else screenState=0
go=0 : gotim=0 : foc=0 : oldfoc=foc
While go=0

 Cls
 Repeat
  elapsed=MilliSecs()-time 
 Until elapsed
 ticks=elapsed/period
 tween#=Float(elapsed Mod period)/Float(period)
	
 For k=1 To ticks
	time=time+period
	;If k=ticks Then CaptureWorld
	
	;COUNTERS
	keytim=keytim-1
	If keytim<1 Then keytim=0 
	camTim=camTim-1
	If camTim<1 Then camTim=0
	flashTim=flashTim+1
	If flashTim>40 Then flashTim=0  
	;promo timer
	If screenAgenda=0 And screenState=0
	 promoTim=promoTim+1
	 If (MouseDown(1) Or KeyDown(1)) And keytim=0 And no_performed<no_songs
	  promoTim=promoTim+100 : keytim=5 ;: PlaySound sMenuBrowse
	 EndIf
	EndIf
	
	;PORTAL
    gotim=gotim+1
	If gotim>20 And keytim=0
	 ;mouse proceeds
	 If MouseDown(1) And screenAgenda=2 And screenState=0
	  If foc=1 And keytim=0 Then screenState=1 : keytim=10 : PlaySound sMenuGo
	  If foc=2 And keytim=0 Then screenState=2 : keytim=10 : PlaySound sMenuGo
	  If foc=3 And keytim=0 Then go=1
	 EndIf    
	 ;mouse exits
	 If (MouseDown(1) And foc=0) Or KeyDown(1)
	  If screenAgenda=2 And screenState>0 And keytim=0 Then screenState=0 : keytim=10 : PlaySound sMenuBack
	  If screenAgenda=2 And screenState=0 And songPlay=0 And keytim=0 Then go=-1
	  If screenAgenda=0 And screenState=1 And game=0 And songPlay=0 And keytim=0 ;leave CD player
	   If no_performed<1 Then no_performed=1
	   screenState=0 : no_songs=no_performed : promoTim=0
	   keytim=10 : PlaySound sMenuBack
      EndIf
	 EndIf
    EndIf
    
    ;PHOTO INITIATE
    If gotim>20 And keytim=0
     If KeyDown(28) And screenAgenda=4 And screenState=-1 Then photoTim=1
	EndIf
	If photoTim>0 Then photoTim=photoTim+1
	If photoTim>5 Then go=1
 
    ;CONFIGURE
    If gotim>20 And keytim=0 And foc>0 And ((screenAgenda=2 And screenState=2) Or (game=0 And screenAgenda=0 And screenState=1))
     ;style
     If MouseDown(1) And subfoc=2 And songState(slot,gamAlbum(slot),foc)>0 
      keytim=6 : PlaySound sMenuBrowse
      songStyle(slot,gamAlbum(slot),foc)=songStyle(slot,gamAlbum(slot),foc)+1
     EndIf
     If MouseDown(2) And subfoc=2 And songState(slot,gamAlbum(slot),foc)>0 
      keytim=6 : PlaySound sMenuBrowse
      songStyle(slot,gamAlbum(slot),foc)=songStyle(slot,gamAlbum(slot),foc)-1
     EndIf
     ;tone
     If MouseDown(1) And subfoc=3 And songState(slot,gamAlbum(slot),foc)>0
      keytim=6 : PlaySound sMenuBrowse
      songTone(slot,gamAlbum(slot),foc)=songTone(slot,gamAlbum(slot),foc)+1
     EndIf
     If MouseDown(2) And subfoc=3 And songState(slot,gamAlbum(slot),foc)>0
      keytim=6 : PlaySound sMenuBrowse
      songTone(slot,gamAlbum(slot),foc)=songTone(slot,gamAlbum(slot),foc)-1
     EndIf
     ;select/cancel work-in-progress
     If MouseDown(1) And songState(slot,gamAlbum(slot),foc)=0 And albumState(slot,gamAlbum(slot))<2 And albumRelease(slot,gamAlbum(slot))<>15
      If albumProducing(slot,gamAlbum(slot))<>foc And keytim=0 Then albumProducing(slot,gamAlbum(slot))=foc : PlaySound sProduce : keytim=10
      If albumProducing(slot,gamAlbum(slot))=foc And keytim=0 Then albumProducing(slot,gamAlbum(slot))=0 : PlaySound sMenuBack : keytim=10
     EndIf
    EndIf
    ;check limits
    If songState(slot,gamAlbum(slot),foc)>0
     If songStyle(slot,gamAlbum(slot),foc)<1 Then songStyle(slot,gamAlbum(slot),foc)=no_styles
     If songStyle(slot,gamAlbum(slot),foc)>no_styles Then songStyle(slot,gamAlbum(slot),foc)=1
     If songTone(slot,gamAlbum(slot),foc)<0 Then songTone(slot,gamAlbum(slot),foc)=3
     If songTone(slot,gamAlbum(slot),foc)>3 Then songTone(slot,gamAlbum(slot),foc)=0
    EndIf

    ;MUSIC PLAYER 
    If songTrigger=>0 Then songTrigger=songTrigger+1
    If songPlay<0 Then songPlay=songPlay-1 ;count wind down
    If songPlay>0 Then songPlay=songPlay+1 ;count play time
    If screenAgenda=4 And songPlay>100 Then songPlay=100
    ;trigger song
    If MouseDown(1) And keytim=0 And screenState=1 And foc>0 And songPlay=0 And songState(slot,gamAlbum(slot),foc)>0 And songPlayed(foc)=0
     songTrigger=0 : songFoc=foc
    EndIf
    ;load from trigger
    If songTrigger=1
     StopChannel(chSong)
     If albumSource(slot,gamAlbum(slot))=0 Then chSong=PlayCDTrack(songFoc,1) ;CD track
     If albumSource(slot,gamAlbum(slot))>0 ;online track
      If optMusicLoad=0
       sSong(0)=LoadSound("Music/MP3 Pool "+Dig$(albumSource(slot,gamAlbum(slot)),10)+"/Track"+Dig$(songFoc,10)+".mp3")
   	   If sSong(0)=0 Then sSong(0)=LoadSound("Music/MP3 Pool "+Dig$(albumSource(slot,gamAlbum(slot)),10)+"/Track"+Dig$(songFoc,10)+".wav")
   	   If sSong(0)=0 Then sSong(0)=LoadSound("Music/Last Resorts/Track"+Dig$(songFoc,10)+".wav")
      EndIf
      If optMusicLoad=1 Then sSong(0)=sSong(songFoc)
      LoopSound sSong(0)
      chSong=PlaySound(sSong(0))
      ChannelVolume chSong,1
     EndIf
    EndIf
    ;activate camera & data
    If songTrigger=2
     songVol#=1.1 : songPlay=1 : songTrigger=-1 : songIntro=0 : screenState=-1
     entPopScore=DeliverRating(gamPer,songPop(slot,gamAlbum(slot),songFoc))
     entArtScore=DeliverRating(gamTal,songArt(slot,gamAlbum(slot),songFoc))
     entPopReact=0 : entArtReact=0
     If screenAgenda<>2 Then camType=10;Rnd(1,10)
    EndIf
    ;trigger end
    If songPlay>3000 Then songPlay=-1
    If KeyDown(1) Or MouseDown(1) Or MouseDown(2) 
     If songPlay>200 And (screenAgenda=2 Or game=0) Then songPlay=-1
     If songPlay>songReactor+10 Then songPlay=-1
     If songPlay<-30 Then songPlay=-200
    EndIf
    If songPlay<0 Then songVol#=songVol#-0.0075
    ;confirm end
    If (songVol#<0 Or songPlay<-200) And songPlay<>0
     songVol#=0 : StopChannel(chSong)
     songPlay=0 : screenState=0 : promoTim=0
     no_performed=no_performed+1
     If screenAgenda=0 Then songPlayed(songFoc)=1
     If screenAgenda=2 ;restart theme song in studio
      LoopSound sTheme
      chSong=PlaySound(sTheme)
      ChannelVolume chSong,1
      camType=9
     EndIf
    EndIf
    If songPlay<>0 Then ChannelVolume chSong,songVol#

    ;SCORE REACTION
    If screenAgenda=0
     ;intro pop
     If songPlay>15 And songIntro=0 
      scorer=songPop(slot,gamAlbum(slot),songFoc)
      Pop(sPopReact(scorer),Float(scorer/5)) : songIntro=1
     EndIf
     ;pop grades
     entPopShow=0
     If songPlay>songReactor-45 And entPopScore=>1 Then entPopShow=1 
     If songPlay>songReactor-40 And entPopScore=>2 Then entPopShow=2 
     If songPlay>songReactor-35 And entPopScore=>3 Then entPopShow=3 
     If songPlay>songReactor-30 And entPopScore=>4 Then entPopShow=4 
     If songPlay>songReactor-25 And entPopScore=>5 Then entPopShow=5
     If entPopShow=entPopScore And entPopReact=0
      Pop(sPopReact(entPopScore),-1) : entPopReact=1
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
      Pop(sArtReact(entArtScore),-1) : entArtReact=1
      entNightArt=entNightArt+entArtScore
     EndIf
    EndIf
   
    ;CROWD FX
	If wCrowd=0 Then crowdVolMin#=0 : crowdVolMax#=0.025
	If wCrowd=1 Then crowdVolMin#=0.075 : crowdVolMax#=0.3
	If wCrowd=2 Then crowdVolMin#=0.2 : crowdVolMax#=0.5 
	If wCrowd=3 Then crowdVolMin#=0.4 : crowdVolMax#=0.7
	If wCrowd=4 Then crowdVolMin#=0.6 : crowdVolMax#=1.2
	;volume 
	randy=Rnd(0,400) 
	If randy=0 Then crowdVolT#=Rnd(crowdVolMin#,crowdVolMax#)
	If crowdVol#>crowdVolT# Then crowdVol#=crowdVol#-0.002
	If crowdVol#<crowdVolT# Then crowdVol#=crowdVol#+0.002
	If crowdVol#<crowdVolMin# Then crowdVol#=crowdVolMin# 
	If crowdVol#>crowdVolMax# Then crowdVol#=crowdVolMax# 
	ChannelVolume chCrowd,crowdVol#
	;pitch 
	randy=Rnd(0,300) 
	If randy=0 Then crowdPitchT#=Rnd(6500,9000)
	If crowdPitch#>crowdPitchT# Then crowdPitch#=crowdPitch#-0.5
	If crowdPitch#<crowdPitchT# Then crowdPitch#=crowdPitch#+0.5
	If crowdPitch#>9000 Then crowdPitch#=9000
	If crowdPitch#<6000 Then crowdPitch#=6000
	ChannelPitch chCrowd,crowdPitch#
	 
	;CROWD BUSTLE
    If no_crowders>0
     For count=1 To no_crowders
      mosher#=Rnd(crowdY#(count)-0.6,crowdY#(count)+0.8)
      crowder=FindChild(world,"Crowd"+Dig$(count,10))
      If songPlay=0 Then randy=Rnd(0,10) Else randy=Rnd(0,5);Rnd(0,6-songPop(slot,gamAlbum(slot),songFoc))
      If randy=0 Then PositionEntity crowder,EntityX(crowder),mosher#,EntityZ(crowder)
     Next
    EndIf

    ;CHARACTER CYCLE
    For cyc=1 To no_plays
     If pChar(cyc)>0
	  ;performance triggers
	  If pRole(cyc)=1 Or cyc=gamLeader Then activeTim=10 Else activeTim=0
      If songPlay<0 Or songPlay>activeTim 
       pState(cyc)=20
       If songPlay>50 And songTone(slot,gamAlbum(slot),songFoc)=<2
        If pRole(cyc)=1 Or cyc=gamLeader Then pSpeaking(cyc)=2 Else pSpeaking(cyc)=Rnd(2,5)
       EndIf
      Else 
       pState(cyc)=1 : pSpeaking(cyc)=0
      EndIf
      ;animations
      If speaker>0 And songPlay=0 Then pState(speaker)=10 : pSpeaking(speaker)=1
      If cyc=<5 Then Animations(cyc)
	  ;facial expressions 
      FacialExpressions(cyc)
      ;hiding cheat
      If KeyDown(87) Then HideEntity p(cyc)
      If KeyDown(68) And pShadow(cyc)>0 Then HideEntity pShadow(cyc)
     EndIf ;if character exists
    Next
    
    ;LIGHTING
    ;disco effect
    If stage>1 And wOutdoors=0
     randy=Rnd(0,10)
     If randy=0 Then LightColor light,Rnd(0,255),Rnd(0,255),Rnd(0,255)
    EndIf
    ;random fog
    If wAtmos=12
     randy=Rnd(0,200)
     If randy=0 Then lightFogTR=Rnd(0,255) : lightFogTG=Rnd(0,255) : lightFogTB=Rnd(0,255)
     If lightFogR<lightFogTR Then lightFogR=lightFogR+1
     If lightFogR>lightFogTR Then lightFogR=lightFogR-1
     If lightFogG<lightFogTG Then lightFogG=lightFogG+1
     If lightFogG>lightFogTG Then lightFogG=lightFogG-1
     If lightFogB<lightFogTB Then lightFogB=lightFogB+1
     If lightFogB>lightFogTB Then lightFogB=lightFogB-1
     CameraFogColor cam,lightFogR,lightFogG,lightFogB
    EndIf
    ;fiddle ambience
    If KeyDown(56) And KeyDown(38) And keytim=0
	 lightAmbR=Rnd(0,255) : lightAmbG=Rnd(0,255) : lightAmbB=Rnd(0,255)
	 AmbientLight lightAmbR,lightAmbG,lightAmbB : keytim=10
	EndIf
	;fiddle fog
	If KeyDown(56) And KeyDown(33) And keytim=0
	 lightFogR=Rnd(0,255) : lightFogG=Rnd(0,255) : lightFogB=Rnd(0,255)
	 CameraFogColor cam,lightFogR,lightFogG,lightFogB : keytim=10
	EndIf 
	;fiddle bulb
	If KeyDown(56) And KeyDown(48) And keytim=0
	 PlaySound sMenuGo : keytim=10
	 PositionEntity light,Rnd(wStageX#-100,wStageX#+100),Rnd(wStageY#,wStageY#+50),Rnd(wStageZ#-100,wStageZ#+100)
	EndIf  
	PointEntity light,p(gamLeader)
    
    ;VIDEO SCREEN
    VideoScreen()

    ;CAMERA
    Camera()
    ;hide world cheat!
    If KeyDown(68) Then HideEntity world : CameraClsColor cam,255,255,255 : ClsColor 255,255,255
  	
 UpdateWorld
 Next
 RenderWorld 1
 ;video
 If wVideo>0 And songPlay<>0
  If vid=8 Then CopyRect 270,160,256,256,0,0,0,TextureBuffer(tVideo(8))
  randy=Rnd(0,100)
  If randy=0 Then CopyRect 270,160,256,256,0,0,0,TextureBuffer(tVideo(9))
 EndIf

 ;DISPLAY
If photoTim=0
 SetFont font(1)
 If (songPlay=0 And (camType<>11 Or promoTim<345)) Or screenAgenda=2 
  DrawImage gLogoB,400,45
 EndIf
 ;CAMERA
 If camTim>0 Or (screenAgenda=4 And screenState=-1)
  DrawImage gCamera,55,40
  SetFont font(2)
  OutlineStraight(camName$(camType),95,35,0,0,100,100,100,250)
  SetFont font(1)
  OutlineStraight("Following "+charName$(pChar(camFoc)),100,51,25,25,25,250,250,250) 
 EndIf
 ;PERFORMANCE SEQUENCE
 If screenAgenda=0
  ;track listing
  If screenState=1 And game=0 Then TrackList(3)
  If screenState=1 And game=1 Then TrackList(0)
  ;promo text
  If screenState=0 Then Subtitles()
  ;song scores
  If entPopShow=0 And songPlay>songReactor-65 Then DrawImage gStars(1),Rnd(340,360),Rnd(550,570)
  If entPopShow>0 Then DrawImage gStars(entPopShow),350,560
  If entArtShow=0 And songPlay>songReactor-30 Then DrawImage gHearts(1),Rnd(440,460),Rnd(550,570)
  If entArtShow>0 Then DrawImage gHearts(entArtShow),450,560
  ;exit prompt
  If songPlay>songReactor+100 Then Outline(">>> CLICK or ESCAPE to fade out >>>",400,585,0,0,0,80,70,70)
 EndIf
 ;RECORDING STUDIO MENU
 If screenAgenda=2
  ;main menu
  If screenState=0
   x=400 : y=495
   DrawBox(1,x,y,1,0)
   DrawOption(1,x,y,"REHEARSE PLAYLIST","",0)
   DrawBox(2,x,y+35,1,0)
   DrawOption(2,x,y+35,"EDIT PLAYLIST","",0)
   DrawBox(3,x,y+75,1,0)
   DrawOption(3,x,y+75,"<<< SAVE & EXIT <<<","",0)
  EndIf
  ;track listing
  If screenState=1 Then TrackList(0) ;for playing
  If screenState=2 Then TrackList(1) ;for editing
  ;exit prompt
  If songPlay>10 Then DrawTrack(songFoc,400,550,0)
  If songPlay>200 Then Outline(">>> CLICK or ESCAPE to fade out >>>",400,580,0,0,0,80,70,70)
 EndIf
 ;PHOTO SHOOT MENU
 If screenAgenda=4 
  ;song selection
  If screenState=1 And gotim>20 Then TrackList(0) 
  ;assistance
  If screenState=-1
   SetFont font(1)
   OutlineStraight("- Select camera with KEYS 1-0",550,540,0,0,0,130,130,130)
   OutlineStraight("- Control manually with CURSORS and A/Z",550,555,0,0,0,120,120,120) 
   OutlineStraight("- Change target with +/-",550,570,0,0,0,110,110,110) 
   OutlineStraight("- Zoom to target with BACKSPACE",550,585,0,0,0,100,100,100) 
   DrawImage gCrosshair,400,300
   If flashTim>20
    Outline("PRESS ENTER",400,290,0,0,0,255,255,255) 
    Outline("TO TAKE PHOTO",400,310,0,0,0,255,255,255) 
   EndIf
  EndIf
 EndIf
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect 
 If go=0 And (camType<>11 Or promoTim<390) Then DrawImage gCursor,MouseX()+10,MouseY()+9
EndIf ;if not shooting
 ;PHOTO ARTWORK
 If screenAgenda=4 And photoTim>0
  ;border
  Color 50,50,50
  Rect 0,0,105,600 : Rect 695,0,105,600
  Rect 0,0,800,5 : Rect 0,595,800,5
  ;label & titles
  DrawImage gLabel(label),210,550
  If gamRep<50 Then DrawImage gAdvisory,610,550
  SetFont font(8)
  Outline(ArtistName$(gamStar(slot)),400,36,0,0,0,255,225,205)
  namer$=albumTitle$(slot,gamAlbum(slot))
  If albumRelease(slot,gamAlbum(slot))=>1 And albumRelease(slot,gamAlbum(slot))=<14
   namer$=songTitle$(slot,gamAlbum(slot),albumRelease(slot,gamAlbum(slot)))
  EndIf
  Outline(namer$,400,74,0,0,0,155,155,175)
 EndIf

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then GetShot()
 ;performance photo
 If game=1 And screenAgenda=0 And go=1
  gPhotograph=CreateImage(500,260)
  GrabImage gPhotograph,400,300
 EndIf
 ;artwork photo
 If screenAgenda=4 And go=1
  PlaySound sCamera
  albumPhoto(slot,gamAlbum(slot))=CreateImage(600,600)
  GrabImage albumPhoto(slot,gamAlbum(slot)),400,300
 EndIf

Wend
If go=1 Then PlaySound sMenuGo Else PlaySound sMenuBack
Loader("Please Wait","Preparing to leave...")
;resume theme
If ChannelPlaying(chCrowd) Then StopChannel chCrowd
If screenAgenda<>2
 If ChannelPlaying(chSong) Then StopChannel(chSong)
 LoopSound sTheme
 chSong=PlaySound(sTheme)
 ChannelVolume chSong,1
 ChannelPitch chSong,44050 
EndIf
;free world
Loader("Please Wait","Cleaning up arena...")
FreeEntity world
FreeEntity light
FreeEntity cam 
FreeEntity camPivot
;free players
Loader("Please Wait","Removing characters...")
For cyc=1 To no_plays
 If pChar(cyc)>0
  FreeEntity p(cyc)
  If pShadow(cyc)>0 Then FreeEntity pShadow(cyc)
  If pProp(cyc)>0 Then FreeEntity pProp(cyc)
 EndIf
Next
;free playlist
songPlay=0
For count=0 To 15
 If sSong(count)>0 Then FreeSound sSong(count)
Next
;process performance photo
If game=1 And screenAgenda=0 And gPhotograph>0
 Loader("Please Wait","Processing photo...")
 ResizeImage gPhotograph,250,130
 MaskImage gPhotograph,255,0,255
EndIf
;proceed
screen=1
If game=1 And screenAgenda=0 ;aftermath
 If stage>0 And no_songs>1 Then Reviews(3)
 If gamAttendance(slot)>0 And gamSchedule(slot,GetDate())=1 Then Finances(2)
 screen=9
 If stage=0 And revTotal=>3 ;spontaneous contract!
  negTopic=1 : negChar=labOwner(label)
  screen=6 : Negotiations()
 EndIf
 If stage=0 Then screen=8 ;failed spontaneous offer
EndIf
If screenAgenda=2 Then SaveProgress() : screen=8 ;leave studio
;process artwork photo
If screenAgenda=4
 Loader("Please Wait","Processing photo...")
 ResizeImage albumPhoto(slot,gamAlbum(slot)),150,150
 SaveImage(albumPhoto(slot,gamAlbum(slot)),"Album Covers/Career0"+slot+"/Album"+Dig$(gamAlbum(slot),10)+".jpg")
 MaskImage albumPhoto(slot,gamAlbum(slot)),255,0,255
 screen=11
EndIf
End Function

;DRAW TRACK LIST
Function TrackList(task) ;0=for playing, 1=for editing, 2=for singles, 3=for half-editing
 x=400 : y=99
 If task=0 And game=1 And screenAgenda<>2 Then spacer=35 : y=103 Else spacer=34
 changeX=0 : changeY=0 : subfoc=0
 ;run through tracks
 For count=1 To 14
  DrawTrack(count,x,y,task)
  y=y+spacer
 Next
 ;exit prompt
 If (screenAgenda=0 And game=0) Or screenAgenda=2
  DrawBox(0,400,580,1,0)
  If task=1 Then namer$="<<< SAVE & EXIT <<<" Else namer$="<<< EXIT <<<"
  DrawOption(0,400,580,namer$,"",0)
 EndIf
 ;song count & loading icon
 If screenAgenda=0 And game=1
  x=540 : remainer=no_songs-no_performed
  If remainer>0
   For count=1 To remainer
    DrawImage gCD,x,45
    If songTrigger=0 And count=remainer Then Outline("LOADING...",x+20,45,0,0,200,255,255,255) 
    x=x+25
   Next
  EndIf
 Else
  If songTrigger=0 
   DrawImage gCD,565,45
   Outline("LOADING...",585,45,0,0,200,255,255,255) 
  EndIf
 EndIf
End Function

;DRAW INDIVIDUAL TRACK
Function DrawTrack(count,x,y,task)
  ;monitor hotspots
  If MouseX()=>x-270 And MouseX()<x+270 And MouseY()=>y-12 And MouseY()<y+12 And songPlay=0
   foc=count
   If (task=1 Or task=3) And songState(slot,gamAlbum(slot),count)>0
    If MouseX()<x-90 Then subfoc=1
    If MouseX()>x+100 And MouseX()<x+230 Then subfoc=2
    If MouseX()>x+240 Then subfoc=3
   EndIf
  EndIf
  If foc=count And songPlay=0 Then DrawImage gTracker,x-2,y
  ;single CD
  If task=2 And (songState(slot,gamAlbum(slot),count)=2 Or albumRelease(slot,gamAlbum(slot))=count)
   DrawImage gCD,x-268,y
  EndIf
  ;highlight name box
  If foc=count And (subfoc=1 Or task=0 Or task=3) And songState(slot,gamAlbum(slot),count)>0
   DrawImage gMenuBox(1),x-185,y
   Color 255,255,255 : Text x-259,y-1,count+".",1,1
   Outline(songTitle$(slot,gamAlbum(slot),count),x-185,y-1,255,255,255,50,50,255)
  Else
   DrawImage gMenuBox(2),x-185,y
   Color 170,170,170 : Text x-259,y-1,count+".",1,1
   Outline(songTitle$(slot,gamAlbum(slot),count),x-185,y-1,120,120,120,0,0,150)
  EndIf
  ;qualities
  DrawImage gStars(songPop(slot,gamAlbum(slot),count)),x-42,y
  DrawImage gHearts(songArt(slot,gamAlbum(slot),count)),x+47,y
  ;highlight style box
  If task<>2
   If foc=count And (subfoc=2 Or task=0) And songState(slot,gamAlbum(slot),count)>0
    DrawImage gMenuBox(7),x+170,y
    Outline(textStyle$(songStyle(slot,gamAlbum(slot),count)),x+170,y-1,0,0,20,255,255,255)
   Else
    DrawImage gMenuBox(8),x+170,y
    Outline(textStyle$(songStyle(slot,gamAlbum(slot),count)),x+170,y-1,0,0,20,180,180,180)
   EndIf
   ;highlight tone
   If foc=count And subfoc=3 And songState(slot,gamAlbum(slot),count)>0 Then DrawImage gTone(4),x+255,y
   DrawImage gTone(songTone(slot,gamAlbum(slot),count)),x+255,y
  EndIf
  ;single data
  If task=2
   If foc=count
    DrawImage gMenuBox(5),x+180,y : r=255 : g=255 : b=255
   Else
    DrawImage gMenuBox(6),x+180,y : r=180 : g=180 : b=180
   EndIf
   namer$="UNRELEASED"
   If songState(slot,gamAlbum(slot),count)=2 Or count=albumRelease(slot,gamAlbum(slot))
    namer$=GetFigure$(songSales(slot,gamAlbum(slot),count))+" copies sold"
   EndIf
   Outline(namer$,x+180,y-1,0,0,20,r,g,b)
  EndIf
  ;blackout
  If songState(slot,gamAlbum(slot),count)=0 Or (task=0 And songPlayed(count)=1) Or (task=3 And songPlayed(count)=1)
   DrawImage gBlackout,x-2,y-1 
   If albumState(slot,gamAlbum(slot))<2
    If task=1 And foc=count And albumProducing(slot,gamAlbum(slot))<>count Then Outline(">>> CLICK TO WORK ON THIS TRACK <<<",x,y,0,0,0,255,200,0)
    If albumProducing(slot,gamAlbum(slot))=count Then Outline("CURRENTLY WORKING ON THIS TRACK...",x,y,0,0,0,155,250,150) 
   EndIf
  EndIf
  ;enter new song title
  If MouseDown(1) And keytim=0 And gotim>10 And foc=count And subfoc=1 And task=1 And songState(slot,gamAlbum(slot),foc)=1
   changeX=x : changeY=y : keytim=10
  EndIf
  ;answer to input call
  If changeX>0 And changeY>0 And count=14
   keytim=10 : FlushKeys() : PlaySound sMenuBrowse
   DrawImage gMenuBox(1),changeX-185,changeY : Flip
   Locate changeX-265,changeY-8 : Color 0,0,180
   oldTitle$=songTitle$(slot,gamAlbum(slot),foc)
   songTitle$(slot,gamAlbum(slot),foc)=Left$(Input$(""),25) 
   If songTitle$(slot,gamAlbum(slot),foc)="" Then songTitle$(slot,gamAlbum(slot),foc)=oldTitle$
  EndIf
End Function

;COUNT SONGS
Function CountSongs(album)
 value=0
 For count=1 To 15
  If songState(slot,album,count)>0 Then value=value+1
 Next
 Return value
End Function

;COUNT SINGLES
Function CountSingles(album)
 value=0
 For count=1 To 15
  If songState(slot,album,count)=2 Then value=value+1
 Next
 Return value
End Function

;PRODUCE VARIANT SOUND
Function ProduceSound(sound,pitch,vol#)
 p1=pitch-(pitch/8)
 p2=pitch+(pitch/12)
 If pitch=44000
  If p1<41000 Then p1=41000
  If p2>45500 Then p2=45500
 EndIf
 pitcher=Rnd(p1,p2)
 If vol#=0 Then vol#=Rnd(0.4,1.2)
 If sound>0
  SoundPitch sound,pitcher
  SoundVolume sound,vol#
  PlaySound sound
  ;reset
  SoundPitch sound,pitch
  SoundVolume sound,1
 EndIf
End Function

;CROWD POP SOUND!
Function Pop(sound,vol#)
 If sound>0
  If vol#=0 Then vol#=Rnd(0.4,1.2) ;random
  If vol#>crowdVolMax# Then vol#=crowdVolMax# ;limit
  If vol#=-1 ;guaranteed reaction
   vol#=crowdVolMax#
   If vol#<0.3 Then vol#=0.3
  EndIf
  SoundVolume sound,vol#
  PlaySound sound
  ;reset
  SoundVolume sound,1
 EndIf
End Function

;DIGEST AVERAGE SCORE (for performances)
Function GetNightScore(value)
 floater#=Float(value)/no_songs
 value=Int(floater#)
 If value<1 Then value=1
 If value>5 Then value=5
 Return value
End Function 

;DIGEST AVERAGE SCORE (for albums)
Function GetAlbumScore(album,task) ;0=Pop, 1=Art
 value=0 : divider=CountSongs(album)
 If divider>0
  For count=1 To 15
   If task=0 And songState(slot,album,count)>0 Then value=value+songPop(slot,album,count) 
   If task=1 And songState(slot,album,count)>0 Then value=value+songArt(slot,album,count) 
  Next
  divider=divider-1
  If divider<8 Then divider=8
  floater#=Float(value)/divider
  value=Int(floater#)
 EndIf
 If value<1 Then value=1
 If value>5 Then value=5
 Return value
End Function 

;DIGEST PERFORMANCE SCORE
Function DeliverRating(talent,limit)
 If game=0 Then talent=80
 randy=Rnd(0,talent)
 If randy=<5 Then value=1
 If randy=>6 And randy=<21 Then value=2
 If randy=>22 And randy=<39 Then value=3
 If randy=>40 And randy=<55 Then value=4
 If randy>55 Then value=5
 If value>limit Then value=limit
 Return value
End Function 

;-----------------------------------------------------------------------------------
;///////////////////////////// ANIMATIONS //////////////////////////////////////////
;-----------------------------------------------------------------------------------
Function Animations(cyc)
 If pState(cyc)<>pOldState(cyc)
  ;rest
  If pState(cyc)=1 
   If pRole(cyc)=0 Then speeder#=Rnd(0.1,0.3) Else speeder#=Rnd(0.2,0.5)
   Animate p(cyc),1,speeder#,pSeq(cyc,1),15
  EndIf
  ;talk
  If pState(cyc)=10 Then Animate p(cyc),1,0.25,pSeq(cyc,10),10 
  ;producers
  If pState(cyc)=20 And pRole(cyc)=0 Then Animate p(cyc),1,Rnd(0.1,0.2),pSeq(cyc,20),10
  ;PERFORMANCES
  If pState(cyc)=20 And pRole(cyc)>0 
   ;determine speed
   style=songStyle(slot,gamAlbum(slot),songFoc)
   speeder#=Rnd(0.9,1.2) 
   If pRole(cyc)=2 Then speeder#=1.1 ;dancer
   If pRole(cyc)=2 And style=>10 And style=<12 Then speeder#=speeder#+0.1 ;ballad dance offset 
   If pRole(cyc)=4 ;drummer
    If style=<6 Then speeder#=Rnd(2.2,2.4) Else speeder#=Rnd(1.4,1.6)
   EndIf
   If pRole(cyc)=5 Then speeder#=speeder#+0.1 ;keyboardist
   If pRole(cyc)=6 And style=<12 Then speeder#=speeder#+0.1 ;DJ
   If style=1 Or style=4 Or style=7 Or style=10 Or style=13 Then speeder#=speeder#-0.4 ;slow variation
   If style=3 Or style=6 Or style=9 Or style=12 Or style=15 Then speeder#=speeder#+0.5 ;fast variation
   If speeder#<0.1 Then speeder#=0.1
   ;determine sequence
   If style=>1 And style=<3 Then Animate p(cyc),1,speeder#,pSeq(cyc,20),10 ;generic
   If style=>4 And style=<6 Then Animate p(cyc),1,speeder#,pSeq(cyc,21),10 ;rap
   If style=>7 And style=<9 Then Animate p(cyc),1,speeder#,pSeq(cyc,22),10 ;wild
   If style=>10 And style=<12 Then Animate p(cyc),1,speeder#,pSeq(cyc,23),10 ;ballad
   If style=>13 And style=<15 Then Animate p(cyc),1,speeder#,pSeq(cyc,24),10 ;sexy
  EndIf
  pOldState(cyc)=pState(cyc)
 EndIf
End Function