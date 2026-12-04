;//////////////////////////////////////////////////////////////////////////////
;--------------------------- POPSCENE 2: CAREER ISSUES ------------------------
;//////////////////////////////////////////////////////////////////////////////

;//////////////////////////////////////////////////////////////////////////////
;-------------------------- 27. CONFIRM UNIVERSE ------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function ConfirmUniverse()
;frame rating
timer=CreateTimer(30)
;MAIN LOOP
foc=1 : oldfoc=foc
go=0 : gotim=0 : keytim=20
While go=0

 Cls
 frames=WaitTimer(timer)
 For framer=1 To frames
	
	;timers
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PORTAL
    gotim=gotim+1
	If gotim>20 And keytim=0
	 ;cancel
	 If KeyDown(1) Then go=-1
	 ;proceed
	 If MouseDown(1)
	  If foc=3 Then go=-1 Else go=1
	 EndIf
	EndIf  
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 DrawImage gBackground,rX#(400),rY#(300)
 DrawImage gLogo(2),rX#(400),rY#(60)
 ;DrawImage gMDickie,rX#(400),rY#(530) 
 ;message
 SetFont font(10)
 Outline("This folder already has a universe on file.",rX#(400),rY#(210),0,0,0,255,255,255)
 Outline("Would you like to insert a new character",rX#(400),rY#(250),0,0,0,255,255,255)
 Outline("into that one or start from scratch?",rX#(400),rY#(290),0,0,0,255,255,255) 
 ;options
 DrawOption(1,rX#(400),rY#(385),"INHERIT UNIVERSE","")  
 DrawOption(2,rX#(400),rY#(435),"REPLACE UNIVERSE","") 
 DrawOption(3,rX#(400),rY#(560),"<<< CANCEL <<<","")   
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect  
 DrawImage gCursor,MouseX(),MouseY()

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;proceed
If go>0 Then PlaySound sMenuGo Else PlaySound sMenuBack
FreeTimer timer
;re-use slot
If go=1 And foc=1
 Loader("Please Wait","Generating Career")
 SwitchSlot(targetSlot)
 gamInherit=1
 GenerateCareer() 
 slotActive(slot)=1
 SaveUniverse()
 SaveProgress(slot)
 SaveWorld(slot)
 SaveChars(slot)
 SavePhotos(slot) 
 SaveAlbumCovers(slot) 
 editChar=gamChar
 screen=51 : screenAgenda=5
EndIf
;reset slot
If go=1 And foc=2
 Loader("Please Wait","Generating Career")
 SwitchSlot(0)
 slot=targetSlot
 gamInherit=0
 GenerateCareer()  
 slotActive(slot)=1
 SaveUniverse()
 SaveProgress(slot)
 SaveWorld(slot)
 SaveChars(slot)
 SavePhotos(slot) 
 SaveAlbumCovers(slot)  
 editChar=gamChar
 screen=51 : screenAgenda=5
EndIf
;cancel
If go=-1 Then slotActive(slot)=0 : screen=10
End Function

;//////////////////////////////////////////////////////////////////////////////
;------------------------------ 20. CALENDAR ----------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function Calendar()
;frame rating
timer=CreateTimer(30)
;MAIN LOOP
scroll=gamScroll : scrollTim=0 : scrollSpeed=5
foc=9 : oldfoc=foc : subfoc=0
go=0 : gotim=0 : keytim=20
While go=0

 Cls
 frames=WaitTimer(timer)
 For framer=1 To frames
	
	;timers
	keytim=keytim-1
	If keytim<1 Then keytim=0
	flashTim=flashTim+1
	If flashTim>40 Then flashTim=0   
	
	;PORTAL
    gotim=gotim+1
	If gotim>20 And keytim=0
	 ;leave
	 If KeyDown(1) Then go=-1
	 ;proceed
	 If MouseDown(1) And MouseY()>rY#(300)
	  If foc=9 Then go=-1 Else go=1
	 EndIf
	EndIf
	
	;CONFIGURATION 
	If gotim>20 And keytim=0
     ;change bank balance
     If KeyDown(50) And KeyDown(12) Then PlaySound sCash : gamBank=gamBank-10000 : keytim=2
     If KeyDown(50) And KeyDown(13) Then PlaySound sCash : gamBank=gamBank+10000 : keytim=2
     ;negate missions
     If KeyDown(56) And KeyDown(50) Then gamMission=0
	EndIf  
	
	;SCROLLING
	;aim for current
	scrollDelay=50
	If MouseY()<rY#(185)-45 Or MouseY()>rY#(185)+45 Or scrollTim>scrollDelay/2 Then scrollTim=scrollTim-1
	If scrollTim<0 Then scrollTim=0
	If scrollTim=0 Then scrollTarget=-((GetMonth(gamDate)-1)*255)
	If MouseDown(1)=0 Then scrollSpeed=scrollSpeed+1  
	If scrollSpeed>100 Then scrollSpeed=100
	;override with browsing
	If MouseY()>rY#(185)-45 And MouseY()<rY#(185)+45 And MouseDown(1)
	 If scrollTim<scrollDelay-1 Then void=MouseXSpeed()
	 scroll=scroll+MouseXSpeed()
	 scrollSpeed=0 : scrollTim=scrollDelay 
	EndIf
	If scrollTim>0 And scrollTim<scrollDelay Then scrollSpeed=0
	;pursue target  
	If scrollTarget>0 Then scrollTarget=0
	If scrollTarget<-(11*255) Then scrollTarget=-(11*255)  
	If scroll<scrollTarget Then scroll=scroll+scrollSpeed
	If scroll>scrollTarget Then scroll=scroll-scrollSpeed 
	If scroll=>scrollTarget-scrollSpeed And scroll=<scrollTarget+scrollSpeed Then scroll=scrollTarget  
	;limits
	If scroll>0 Then scroll=0
	If scroll<-(11*255) Then scroll=-(11*255)  
	If scroll=scrollTarget And scrollTim<scrollDelay Then scrollSpeed=0
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 DrawImage gBackground,rX#(400),rY#(300)
 DrawImage gLabel(charFed(gamChar)),rX#(400),rY#(60)
 ;profile
 DrawBandProfile(gamChar)
 ;SCHEDULE
 subFoc=0
 x=rX#(400)+scroll : y=rY#(185)
 For month=1 To 12
  ;month boxes
  SetFont font(3)
  If month=GetMonth(gamDate)
   DrawImage gMonth(2),x,y
   Outline(textMonth$(month)+" "+gamYear,x,y+25,0,0,0,255,255,255)
  Else
   DrawImage gMonth(1),x,y
   Outline(textMonth$(month)+" "+gamYear,x,y+25,0,0,0,155,155,155)
  EndIf
  ;week boxes
  dateX=x-75
  For week=1 To 4
   If scrollTim<scrollDelay And MouseX()=>dateX-23 And MouseX()=<dateX+26 And MouseY()=>y-37 And MouseY()=<y+20
    subFoc=GetDate(month,week)
   EndIf
   If (GetMonth(gamDate)=month And GetWeek(gamDate)=week) Or GetDate(month,week)=subFoc
    DrawImage gDateHighlight,dateX,y-13
    Color 255,240,100 : Rect dateX-25,y-38,51,51,0
   EndIf
   If gamSchedule(GetDate(month,week))=>1 And gamSchedule(GetDate(month,week))=<3
    DrawImage gVenue(gamVenue(GetDate(month,week))),dateX,y-13
   EndIf
   DrawImage gEvent(gamSchedule(GetDate(month,week))),dateX,y-13
   If GetDate(month,week)<gamDate Then DrawImage gHistory,dateX,y-13
   Color 0,0,0 : Rect dateX-24,y-37,8,11,1
   Color 155,155,155 : Rect dateX-26,y-39,9,12,1
   If (GetMonth(gamDate)=month And GetWeek(gamDate)=week) Or GetDate(month,week)=subFoc
    Color 255,255,255 : Rect dateX-26,y-39,9,12,1
   EndIf
   Color 0,0,0 : Rect dateX-26,y-39,9,12,0
   SetFont fontStat(0)
   Outline(week,dateX-21,y-34,0,0,0,0,0,0)
   If gamMission>0 And GetDate(month,week)=gamDeadline 
    DrawImage charPhoto(fedBooker(charFed(gamChar))),dateX-25,y-28
   EndIf
   dateX=dateX+50
  Next
  x=x+255
 Next
 ;DESCRIPTION
 ;establish which details to show
 If subFoc>0 Then showDate=subFoc Else showDate=gamDate
 showEvent=gamSchedule(showDate)
 ;show result
 y=rY#(270)
 If showEvent=>1 And showEvent=<3 And showDate<gamDate
  SetFont font(6) 
  If showEvent=1 Then Outline(Upper$(textLocation$(gamVenue(showDate))),rX#(400),y-18,0,0,0,100,220,80)
  If showEvent=2 Then Outline("CHARITY EVENT",rX#(400),y-18,0,0,0,225,75,105)
  If showEvent=3 Then Outline(Upper$(charName$(fedRoster(6,fedSize(6))))+" TRIBUTE",rX#(400),y-18,0,0,0,150,100,100)
  SetFont font(2)
  Outline(gamSet(showDate)+" songs, "+GetFigure$(gamAttendance(showDate))+" fans",rX#(400),y+20,0,0,0,200,200,200)
  DrawImage gPopRating(gamPopResult(showDate)),rX#(400)-45,rY#(y)
  DrawImage gArtRating(gamArtResult(showDate)),rX#(400)+45,rY#(y)
 Else
  ;header
  spacer=10
  SetFont font(6)
  If showEvent=0 Then Outline("EMPTY",rX#(400),y-spacer,0,0,0,150,150,150)
  If showEvent=1 Then Outline(Upper$(textLocation$(gamVenue(showDate))),rX#(400),y-spacer,0,0,0,100,220,80)
  If showEvent=2 Then Outline("CHARITY EVENT",rX#(400),y-spacer,0,0,0,225,75,105)
  If showEvent=3 Then Outline(Upper$(charName$(fedRoster(6,fedSize(6))))+" TRIBUTE",rX#(400),y-spacer,0,0,0,150,100,100)
  If showEvent=4 Then Outline("AWARD CEREMONY",rX#(400),y-spacer,0,0,0,100,220,80)
  If showEvent=5 Then Outline("COURT CASE",rX#(400),y-spacer,0,0,0,150,100,50) 
  ;description
  SetFont font(4)
  If showEvent=0 Then Outline("Nothing scheduled...",rX#(400),y+spacer,0,0,0,255,255,255)
  If showEvent=>1 And showEvent=<3
   If gamSet(showDate)=1 Then Outline("Booked to perform 1 song...",rX#(400),y+spacer,0,0,0,255,255,255)
   If gamSet(showDate)<>1 Then Outline("Booked to perform "+gamSet(showDate)+" songs...",rX#(400),y+spacer,0,0,0,255,255,255)
  EndIf
  If showEvent=5
   If showDate<gamDate
    If gamResult(showDate)=1 Then Outline("Convicted of '"+textCourtCase$(gamCourtTopic(showDate))+"'...",rX#(400),y+spacer,0,0,0,255,255,255)
    If gamResult(showDate)=5 Then Outline("Cleared of '"+textCourtCase$(gamCourtTopic(showDate))+"'...",rX#(400),y+spacer,0,0,0,255,255,255)
   EndIf
   If showDate=>gamDate Then Outline("Accused of '"+textCourtCase$(gamCourtTopic(showDate))+"'...",rX#(400),y+spacer,0,0,0,255,255,255)
  EndIf
 EndIf
 ;OPTIONS
 y=335
 DrawOption(1,rX#(400)-93,rY#(y),"PUBLISHING","")
 If albumProduced(gamAlbum)>0 And flashTim>20 Then DrawImage gMenuHighlight,rX#(400)-93,rY#(y+36) 
 DrawOption(2,rX#(400)-93,rY#(y+36),"RECORDING STUDIO","")
 DrawOption(3,rX#(400)-93,rY#(y+72),"BOOK PERFORMANCE","")
 DrawOption(4,rX#(400)+93,rY#(y),"SIGN TALENT","")
 DrawOption(5,rX#(400)+93,rY#(y+36),"FORMATION","")
 DrawOption(6,rX#(400)+93,rY#(y+72),"DATABASE","")
 DrawOption(7,rX#(400),rY#(y+120),"RETIRE!","")
 DrawOption(8,rX#(400),rY#(524),">>> PROCEED >>>","") 
 DrawOption(9,rX#(400),rY#(560),"<<< SAVE & EXIT <<<","")  
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect 
 If subFoc<>oldSubFoc Then oldSubFoc=subFoc : PlaySound sMenuSelect 
 DrawImage gCursor,MouseX(),MouseY()

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
FreeTimer timer
If go=1 Then PlaySound sMenuGo Else PlaySound sMenuBack 
editFoc=0 : editScroll=0 : editFilter=0
gamScroll=scroll
;access option
If go=1 
 If foc=1 Then screen=21 : screenAgenda=0 ;publishing
 If foc=2 Then albumProduced(gamAlbum)=0 : arenaLocation=3 : screen=50 : screenAgenda=2 ;studio
 If foc=3 Then negTopic=1 : negChar=fedBooker(charFed(gamChar)) : screen=56 ;book performance
 If foc=4 Then screen=11 : screenAgenda=3 ;sign talent
 If foc=5 Then screen=24 : screenAgenda=0 ;formation
 If foc=6 Then screen=29 ;database
 If foc=7 Then negChar=fedBooker(charFed(gamChar)) : negTopic=1 : negSetting=1 : screen=53  ;retire
EndIf
;proceed
If go=1 And foc=8
 no_songs=gamSet(gamDate)
 If no_songs>CountSongs(gamAlbum) Then no_songs=CountSongs(gamAlbum)
 If gamSchedule(gamDate)=>1 And gamSchedule(gamDate)=<3 And no_songs>0
  arenaLocation=gamVenue(gamDate)
  gamAttendance(gamDate)=GenerateAttendance(gamChar,gamVenue(gamDate))
  arenaAttendance=Int(GetPercent#(gamAttendance(gamDate),arenaCapacity(arenaLocation)))
  screen=50 : screenAgenda=0
 Else
  If gamSchedule(gamDate)=>1 And gamSchedule(gamDate)=<3 Then gamSchedule(gamDate)=0
  If gamSchedule(gamDate)=5 Then screen=55 Else screen=22
 EndIf
EndIf
;save & exit
If go=-1
 Loader("Please Wait","Saving Career")
 GrabImage slotPreview(slot),(rX#(400)-225)-10,rY#(26)+37
 SaveImage(slotPreview(slot),"Data/Previews/Preview0"+slot+".bmp")
 SaveUniverse()
 SaveProgress(slot)
 SaveWorld(slot)
 SaveChars(slot)
 screen=10
EndIf
End Function

;//////////////////////////////////////////////////////////////////////////////
;------------------------------- 21. PUBLISHING -------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function Publishing()
;frame rating
timer=CreateTimer(30)
;MAIN LOOP
foc=1 : oldfoc=foc : screenState=0
go=0 : gotim=0 : keytim=10 : confirmer=0
While go=0

 Cls
 frames=WaitTimer(timer)
 For framer=1 To frames
	
	;timers
	keytim=keytim-1
	If keytim<1 Then keytim=0
	flashTim=flashTim+1
	If flashTim>30 Then flashTim=0 
	
	;PORTAL
    gotim=gotim+1
	If gotim>20 And keytim=0
	 ;exit
	 If KeyDown(1) Then go=-1
	 ;proceed
	 If MouseDown(1) And screenState=0 
	  If foc=4 Then go=1
	  If foc=7 Then go=-1 
	  If foc=4 And (CountSongs(gamAlbum)=0 Or albumState(gamAlbum)=2) Then BlockAccess()
	 EndIf
	EndIf
	
	;CONFIGURE
	If gotim>20 And keytim=0
	 ;call albums menu
	 If foc=1 And screenState=0 And MouseDown(1)
	  If gamSchedule(gamDate)=5 And gamCourtTopic(gamDate)=>6 And gamCourtTopic(gamDate)=<8
	   PlaySound sVoid : keytim=10
	  Else 
	   PlaySound sMenuGo : keytim=10
	   screenState=1
	  EndIf
	 EndIf
	 ;call singles menu
	 If foc=6 And screenState=0 And MouseDown(1) Then screenState=2 : PlaySound sMenuGo : keytim=10 
	 ;change music source
	 If foc=3 And screenState=0
	  If MouseDown(1) Then albumSource(gamAlbum)=albumSource(gamAlbum)+1 : PlaySound sMenuBrowse : keytim=6
	  If MouseDown(2) Then albumSource(gamAlbum)=albumSource(gamAlbum)-1 : PlaySound sMenuBrowse : keytim=6
	  If albumSource(gamAlbum)<0 Then albumSource(gamAlbum)=no_pools
	  If albumSource(gamAlbum)>no_pools Then albumSource(gamAlbum)=0
	 EndIf
	 ;release album
	 If foc=5 And screenState=0 And MouseDown(1) 
	  If CountSongs(gamAlbum)=>8 And albumState(gamAlbum)<2 And albumRelease(gamAlbum)<>99
	   If confirmer=0 Then confirmer=1 : PlaySound sMenuGo : keytim=10
	   If confirmer=1 And keytim=0
	    PlaySound sProduce : keytim=10
	    albumProducing(gamAlbum)=0 : albumProduced(gamAlbum)=0
	    albumRelease(gamAlbum)=99 : chartRank(1)=0
	    gamSales=0 : albumSales(gamAlbum)=0
	    albumPopValue(gamAlbum)=GetAlbumScore(gamAlbum,1)*20  
	    albumArtValue(gamAlbum)=GetAlbumScore(gamAlbum,2)*20 
	    BookInStore()
	   EndIf
	  Else
	   PlaySound sVoid : keytim=10
	  EndIf
	 EndIf
	 ;album selection
	 If screenState=1 And keytim=0
	  If MouseDown(1) And foc=>1 And foc=<10 
	   PlaySound sProduce : keytim=10
	   gamAlbum=foc : screenState=0
	   If albumState(gamAlbum)=0 Then albumState(gamAlbum)=1
	   If CountSongs(gamAlbum)=0 Then albumProducing(gamAlbum)=1 : albumProduced(gamAlbum)=0
	  EndIf
	  If KeyDown(1) Or (MouseDown(1) And foc=0)
	   PlaySound sMenuBack : keytim=10
	   screenState=0 
	  EndIf
	 EndIf
	 ;delete album
	 If screenState=1 And keytim=0 And foc>0
	  If (KeyDown(14) Or KeyDown(211)) And albumState(foc)>0 And gamAlbum<>foc
	   PlaySound sTrash : keytim=20
	   albumProducing(foc)=0
	   albumProduced(foc)=0
       albumRelease(foc)=0
       albumTitle$(foc)="Album "+album
       albumSource(foc)=0
       albumState(foc)=0
  	   albumPopValue(foc)=0
       albumArtValue(foc)=0
  	   albumSales(foc)=0
  	   For count=1 To 15
   	    songTitle$(foc,count)="Track "+count
   		songPop(foc,count)=1
   		songArt(foc,count)=1
   		songStyle(foc,count)=0
   		songTone(foc,count)=3 
   		songState(foc,count)=0
   		songPopValue(foc,count)=0
        songArtValue(foc,count)=0
   		songSales(foc,count)=0
  	   Next
	  EndIf
	 EndIf
	 ;single selection
	 If screenState=2 And keytim=0
	  If MouseDown(1) And foc=>1 And foc=<14 
	   If songState(gamAlbum,foc)=1 And albumRelease(gamAlbum)<>foc And albumState(gamAlbum)=1 And CountSingles(gamAlbum)<2
	    PlaySound sProduce : keytim=10
	    albumRelease(gamAlbum)=foc : chartRank(1)=0
	    gamSales=0 : songSales(gamAlbum,foc)=0
	    songPopValue(gamAlbum,foc)=songPop(gamAlbum,foc)*20
	    songArtValue(gamAlbum,foc)=songArt(gamAlbum,foc)*20
	    BookInStore()
	   Else
	    PlaySound sVoid : keytim=10
	   EndIf
	  EndIf
	  If KeyDown(1) Or (MouseDown(1) And foc=0) 
	   PlaySound sMenuBack : keytim=10
	   screenState=0
	  EndIf
	 EndIf  
	EndIf
	;remove confirmer
	If foc<>5 Then confirmer=0
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 DrawImage gBackground,rX#(400),rY#(300)
 If screenState=0 Then DrawImage gLogo(2),rX#(400),rY#(60) Else DrawImage gLogo(2),rX#(400),rY#(45)
 ;reset warnings
 advice$="" : adviceX=0 : adviceY=0
 warning$="" : warnX=0 : warnY=0 
 ;0. MAIN MENU
 If screenState=0
  x=400 : y=130
  DrawImage gDisc,rX#(x)-83,rY#(y)-5
  DrawOption(1,rX#(x),rY#(y),"CHANGE PROJECT","")
  DrawOption(2,rX#(x),rY#(y+40),"Project Title",albumTitle$(gamAlbum))
  If albumSource(gamAlbum)=0 Then DrawOption(3,rX#(x),rY#(y+75),"Music Source","Compact Disc") 
  If albumSource(gamAlbum)>0 Then DrawOption(3,rX#(x),rY#(y+75),"Music Source","MP3 Pool "+Dig$(albumSource(gamAlbum),10)) 
  ;album cover
  ;If MouseX()=>rX#(x)-85 And MouseX()=<rX#(x)+85 And MouseY()=>rY#(y+105) And MouseY()=<rY#(y+265) Then foc=4
  DrawImage albumPhoto(gamAlbum),rX#(x),rY#(y+175)
  DrawOption(4,rX#(x),rY#(y+265),"PHOTO SHOOT","")
  ;album issues
  If albumState(gamAlbum)=2 Or albumRelease(gamAlbum)=99
   If albumRelease(gamAlbum)=99 Then namer$="Album Released" Else namer$="Album Withdrawn"
   DrawOption(5,rX#(x),rY#(y+315),namer$,GetFigure$(albumSales(gamAlbum))+" copies sold")
   DrawImage gRoyalties(1),rX#(x),rY#(y+315)
  Else
   If confirmer=0 Then namer$="RELEASE ALBUM" Else namer$="ARE YOU SURE?"
   DrawOption(5,rX#(x),rY#(y+315),namer$,"")
  EndIf
  ;single issues
  If albumRelease(gamAlbum)=>1 And albumRelease(gamAlbum)=<14 
   DrawOption(6,rX#(x),rY#(y+350),"Single Released",GetFigure$(songSales(gamAlbum,albumRelease(gamAlbum)))+" copies sold")
   DrawImage gRoyalties(1),rX#(x),rY#(y+350)
  Else
   If albumState(gamAlbum)=2 Or albumRelease(gamAlbum)=99 Or CountSingles(gamAlbum)=>2 Then namer$="VIEW SINGLE SALES" Else namer$="RELEASE SINGLE"
   DrawOption(6,rX#(x),rY#(y+350),namer$,"")
  EndIf
  DrawOption(7,rX#(x),rY#(560),"<<< EXIT <<<","")
  ;enter new album name
  If MouseDown(1) And keytim=0 And gotim>10 And foc=2 And albumState(gamAlbum)=<1 And gamAgreement(3)=0 
   keytim=10 : FlushKeys()
   DrawOption(1,rX#(x),rY#(y+40),"Project Title","     ") : Flip
   Locate rX#(x)+10,rY#(y+40)-10 : Color 255,255,255
   SetFont font(4)
   oldTitle$=albumTitle$(gamAlbum)
   albumTitle$(gamAlbum)=Left$(Input$(""),30) 
   If albumTitle$(gamAlbum)="" Then albumTitle$(gamAlbum)=oldTitle$
  EndIf
  ;advice & warnings
  If warnX>0 And warnY>0
   SetFont font(2)
   If page=0 Then SqueezeFont(warning$,210,15)
   If flashTim=<20 Then Outline(warning$,rX#(warnX),rY#(warnY),0,0,0,255,50,50)
  Else
   SetFont font(2)
   If page=0 Then SqueezeFont(advice$,210,15)
   If adviceX>0 And adviceY>0 And flashTim=<20 Then Outline(advice$,rX#(adviceX),rY#(adviceY),0,0,0,100,200,100)
  EndIf
 EndIf
 ;1. ALBUM SELECTION
 If screenState=1
  x=400 : y=100
  For count=1 To 10
   ;monitor hotspots
   If MouseX()=>rX#(x)-270 And MouseX()=<rX#(x)+270 And MouseY()=>rY#(y)-12 And MouseY()=<rY#(y)+13 Then foc=count
   If foc=count Then DrawImage gTrackHighlight,x-2,y
   ;highlight name box
   If foc=count
    DrawImage gMenu(1),rX#(x)-183,rY#(y)
    SetFont font(1)
    Color 255,255,255 : Text rX#(x)-258,rY#(y),count+".",1,1
    SqueezeFont(albumTitle$(count),150,18)
    Outline(albumTitle$(count),rX#(x)-183,rY#(y)-1,150,150,150,0,0,175)
   Else
    DrawImage gMenu(2),rX#(x)-183,rY#(y)
    SetFont font(1)
    Color 170,170,170 : Text rX#(x)-258,rY#(y),count+".",1,1
    SqueezeFont(albumTitle$(count),150,18)
    Outline(albumTitle$(count),rX#(x)-183,rY#(y)-1,100,100,100,0,0,75)
   EndIf
   ;qualities
   DrawImage gPopRating(GetAlbumScore(count,1)),rX#(x)-42,rY#(y)-1
   DrawImage gArtRating(GetAlbumScore(count,2)),rX#(x)+47,rY#(y)-1
   ;highlight style box
   namer$="UNFINISHED"
   If CountSongs(count)=>8 Then namer$="UNRELEASED"
   If albumState(count)=2 Then namer$=GetFigure$(albumSales(count))+" copies sold"
   SqueezeFont(namer$,165,18)
   If foc=count
    DrawImage gMenu(5),rX#(x)+180,rY#(y)
    Outline(namer$,rX#(x)+179,rY#(y)-1,0,0,75,255,255,255)
   Else
    DrawImage gMenu(6),rX#(x)+180,rY#(y)
    Outline(namer$,rX#(x)+179,rY#(y)-1,0,0,40,150,150,150)
   EndIf
   ;blackout
   If albumState(count)=0 
    DrawImage gTrackBlackout,x-2,y-1 
    SetFont font(4)
    If foc=count And gamAlbum<>count Then Outline(">>> CLICK TO START ON THIS ALBUM <<<",x,y,0,0,0,255,200,100)
   EndIf
   ;increment
   y=y+46
  Next
  DrawOption(0,rX#(400),rY#(570),"<<< CANCEL <<<","")
 EndIf
 ;2. SINGLE SELECTION
 If screenState=2
  x=400 : y=99
  ;run through tracks
  For count=1 To 14
   DrawTrack(count,rX#(x),rY#(y),2)
   y=y+34
  Next
  ;summarise tracks left
  remainder=2-CountSingles(gamAlbum)
  If albumRelease(gamAlbum)>0 And songState(gamAlbum,albumRelease(gamAlbum))=1 Then remainder=remainder-1 ;account for current
  If remainder>0 
   x=rX#(400)+140
   For count=1 To remainder
    DrawImage gDisc,x,rY#(45)
    x=x+30
   Next
  EndIf
  DrawOption(0,rX#(400),rY#(580),"<<< BACK <<<","")
 EndIf
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect 
 DrawImage gCursor,MouseX(),MouseY()

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then ScreenShot()

Wend
;leave
If go=1 Then PlaySound sMenuGo Else PlaySound sMenuBack
FreeTimer timer
;photo shoot
If go=1 And foc=4 Then arenaAttendance=0 : screen=13 : screenAgenda=4
;save & exit
If go=-1 Or foc=7
 SaveProgress(slot)
 screen=20
EndIf
End Function

;//////////////////////////////////////////////////////////////////////////////
;------------------------------- 24. FORMATION --------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function Formation()
;frame rating
timer=CreateTimer(30)
;MAIN LOOP
cloner=0 : foc=1 : oldfoc=foc
go=0 : gotim=0 : keytim=10 : flashTim=0
While go=0

 Cls
 frames=WaitTimer(timer)
 For framer=1 To frames
	
	;counters
	keytim=keytim-1
	If keytim<1 Then keytim=0
	flashTim=flashTim+1
	If flashTim>70 Then flashTim=0
	
	;PORTAL
    gotim=gotim+1
	If gotim>20 And keytim=0
	 ;proceeds
	 If MouseDown(1) And foc=>1 And foc=<5 
	  If charRoster(gamChar,foc)>0 Then go=1
	  If go=1 And charVacant(charRoster(gamChar,foc))>0 Then BlockAccess()
	 EndIf
	 If MouseDown(1) And foc=7 Then go=-1 
	 ;quits
	 If KeyDown(1) And cloner>0 And keytim=0 Then cloner=0 : keytim=10 : PlaySound sMenuBack
	 If KeyDown(1) And cloner=0 And keytim=0 Then go=-1
	EndIf
	
	;CONFIGURE
	If gotim>20 And keytim=0
	 ;formation
	 If foc=6 And gamAgreement(4)=0
	  If MouseDown(2) Then gamFormation=gamFormation-1 : PlaySound sMenuBrowse : keytim=10 : cloner=0
	  If MouseDown(1) Then gamFormation=gamFormation+1 : PlaySound sMenuBrowse : keytim=10 : cloner=0
	  If gamFormation<0 Then gamFormation=no_formations
	  If gamFormation>no_formations Then gamFormation=0
	 EndIf
	 ;test level-based stat development
	 ;If KeyDown(31)
	  ;PlaySound sMenuGo : keytim=10
	  ;For count=1 To 1000
	   ;char=gamChar
	   ;charPopularity(char)=charPopularity(char)+PursueValue(charPopularity(char),statLevel(Rnd(1,6)),1)
       ;charReputation(char)=charReputation(char)+PursueValue(charReputation(char),statLevel(Rnd(1,6)),1)
       ;charAttitude(char)=charAttitude(char)+PursueValue(charAttitude(char),statLevel(Rnd(1,6)),1)
       ;charHappiness(char)=charHappiness(char)+PursueValue(charHappiness(char),statLevel(Rnd(1,6)),1)
       ;charProduce(char)=charProduce(char)+PursueValue(charProduce(char),statLevel(Rnd(1,6)),1)
       ;charWriting(char)=charWriting(char)+PursueValue(charWriting(char),statLevel(Rnd(1,6)),1)
       ;charPerform(char)=charPerform(char)+PursueValue(charPerform(char),statLevel(Rnd(1,6)),1)
       ;charTalent(char)=charTalent(char)+PursueValue(charTalent(char),statLevel(Rnd(1,6)),1)
	  ;Next
	 ;EndIf
	 ;test random stat development
	 ;If KeyDown(19)
	  ;PlaySound sMenuGo : keytim=10
	  ;For count=1 To 1000
	   ;char=gamChar
	   ;charPopularity(char)=charPopularity(char)+Rnd(-1,1)
       ;charReputation(char)=charReputation(char)+Rnd(-1,1)
       ;charAttitude(char)=charAttitude(char)+Rnd(-1,1)
       ;charHappiness(char)=charHappiness(char)+Rnd(-1,1)
       ;charProduce(char)=charProduce(char)+Rnd(-1,1)
       ;charWriting(char)=charWriting(char)+Rnd(-1,1)
       ;charPerform(char)=charPerform(char)+Rnd(-1,1)
       ;charTalent(char)=charTalent(char)+Rnd(-1,1)
	  ;Next
	 ;EndIf 
	EndIf
	
	;SWITCHING
	If gotim>20 And keytim=0 And foc=>1 And foc=<5 
	 ;initiate
	 If MouseDown(2) And cloner=0 And charRoster(gamChar,foc)>0
	  If charAgreement(charRoster(gamChar,foc),8)=0
	   PlaySound sMenuGo : keytim=6
	   cloner=foc
	  Else
	   PlaySound sVoid : keytim=10
	  EndIf
	 EndIf
	 ;cancel
	 If MouseDown(2) And cloner=foc And keytim=0 Then cloner=0 : PlaySound sMenuBack : keytim=6
	 ;execute
	 If MouseDown(2) And cloner>0 And cloner<>foc And keytim=0
	  If charAgreement(charRoster(gamChar,foc),8)=0
	   PlaySound sMenuGo : keytim=10
       temp=charRoster(gamChar,foc)
       charRoster(gamChar,foc)=charRoster(gamChar,cloner)
       charRoster(gamChar,cloner)=temp
       cloner=0
      Else
       PlaySound sVoid : keytim=10
      EndIf
     EndIf
	EndIf
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 DrawImage gBackground,rX#(400),rY#(300)
 DrawImage gLabel(charFed(gamChar)),rX#(400),rY#(60)
 If foc=>1 And foc=<5 
  If charRoster(gamChar,foc)>0 Then DrawProfile(charRoster(gamChar,foc))
 Else
  DrawBandProfile(gamChar)
 EndIf
 ;FORMATIONS
 If gamFormation=0 ;straight
  pX#(1)=rX#(400) : pY#(1)=rY#(360)
  pX#(2)=rX#(275) : pY#(2)=rY#(320)
  pX#(3)=rX#(525) : pY#(3)=rY#(320)
  pX#(4)=rX#(150) : pY#(4)=rY#(360)
  pX#(5)=rX#(650) : pY#(5)=rY#(360)
 EndIf
 If gamFormation=1 ;staggered
  pX#(1)=rX#(400) : pY#(1)=rY#(385)
  pX#(2)=rX#(275) : pY#(2)=rY#(300)
  pX#(3)=rX#(525) : pY#(3)=rY#(300)
  pX#(4)=rX#(150) : pY#(4)=rY#(380)
  pX#(5)=rX#(650) : pY#(5)=rY#(380)
 EndIf
 If gamFormation=2 ;arrow
  pX#(1)=rX#(400) : pY#(1)=rY#(410)
  pX#(2)=rX#(260) : pY#(2)=rY#(350)
  pX#(3)=rX#(540) : pY#(3)=rY#(350)
  pX#(4)=rX#(120) : pY#(4)=rY#(290)
  pX#(5)=rX#(680) : pY#(5)=rY#(290)
 EndIf
 If gamFormation=3 ;diamond
  pX#(1)=rX#(400) : pY#(1)=rY#(430)
  pX#(2)=rX#(180) : pY#(2)=rY#(330)
  pX#(3)=rX#(620) : pY#(3)=rY#(330)
  pX#(4)=rX#(400) : pY#(4)=rY#(230)
  pX#(5)=rX#(400) : pY#(5)=rY#(330)
 EndIf
 If gamFormation=4 ;traditional
  pX#(1)=rX#(400) : pY#(1)=rY#(430)
  pX#(2)=rX#(150) : pY#(2)=rY#(340)
  pX#(3)=rX#(650) : pY#(3)=rY#(340)
  pX#(4)=rX#(285) : pY#(4)=rY#(240)
  pX#(5)=rX#(515) : pY#(5)=rY#(240)
 EndIf
 If gamFormation=5 ;duet
  pX#(1)=rX#(300) : pY#(1)=rY#(430)
  pX#(2)=rX#(150) : pY#(2)=rY#(335)
  pX#(3)=rX#(650) : pY#(3)=rY#(335)
  pX#(4)=rX#(400) : pY#(4)=rY#(240)
  pX#(5)=rX#(500) : pY#(5)=rY#(430)
 EndIf
 ;CHARACTER BOXES
 SetFont font(1)
 sourceX=0 : sourceY=0
 targetX=0 : targetY=0
 For count=0 To 4
  cyc=5-count
  ;mouse hot spot
  If MouseX()=>pX#(cyc)-87 And MouseX()=<pX#(cyc)+87 And MouseY()=>pY#(cyc)-12 And MouseY()=<pY#(cyc)+13 Then foc=cyc
  ;cloning line
  If cloner=cyc
   sourceX=pX#(cyc) : sourceY=pY#(cyc)
   DrawImage gMenuHighlight,pX#(cyc),pY#(cyc)
  EndIf
  If foc=cyc And cloner>0
   targetX=pX#(cyc) : targetY=pY#(cyc)
   DrawImage gMenuHighlight,pX#(cyc),pY#(cyc) 
  EndIf
  ;name box
  If foc=cyc Then DrawImage gMenu(1),pX#(cyc),pY#(cyc) Else DrawImage gMenu(2),pX#(cyc),pY#(cyc)
  SetFont font(1)
  If foc=cyc Then Color 255,255,255 Else Color 175,175,175
  Text pX#(cyc)-75,pY#(cyc),cyc+".",1,1
  If charRoster(gamChar,cyc)>0 
   SqueezeFont(charName$(charRoster(gamChar,cyc)),160,18)
   If foc=cyc Then Outline(charName$(charRoster(gamChar,cyc)),pX#(cyc)+5,pY#(cyc)-1,150,150,150,0,0,175)
   If foc<>cyc Then Outline(charName$(charRoster(gamChar,cyc)),pX#(cyc)+5,pY#(cyc)-1,100,100,100,0,0,75)
   DrawImage charPhoto(charRoster(gamChar,cyc)),pX#(cyc),pY#(cyc)-70
   If charVacant(charRoster(gamChar,cyc))>0 Then DisplayVacancy(charRoster(gamChar,cyc),pX#(cyc),pY#(cyc)) ;vacancy
   If foc=cyc ;flash advice
    SetFont font(2)
    If flashTim>0 And flashTim<30 And cloner=0 Then Outline("LEFT CLICK TO EDIT",pX#(cyc),pY#(cyc)+20,50,100,50,150,225,150)
    If flashTim>35 And flashTim<65 And cloner=0 Then Outline("RIGHT CLICK TO SWITCH",pX#(cyc),pY#(cyc)+20,120,95,35,250,235,115)
    If cloner>0 And cloner<>foc Then Outline("RIGHT CLICK TO SWITCH",pX#(cyc),pY#(cyc)+22,120,95,35,250,235,115)
    If cloner=foc Then Outline("RIGHT CLICK TO CANCEL",pX#(cyc),pY#(cyc)+22,120,95,35,250,235,115)
   EndIf
  Else
   SqueezeFont("EMPTY",160,18)
   If foc=cyc Then Outline("EMPTY",pX#(cyc)+5,pY#(cyc)-1,150,150,150,0,0,175)
   If foc<>cyc Then Outline("EMPTY",pX#(cyc)+5,pY#(cyc)-1,100,100,100,0,0,75)
  EndIf
 Next
 ;diamond offset
 If gamFormation=3 And charRoster(gamChar,5)>0 And charVacant(charRoster(gamChar,5))=0
  DrawImage charPhoto(charRoster(gamChar,5)),pX#(5),pY#(5)-70
 EndIf
 ;plot clone line
 If cloner>0 And foc<>cloner And foc=>1 And foc=<5 And targetY>0
  DrawLine(sourceX,sourceY,targetX,targetY,255,200,100)
 EndIf
 ;proceed
 DrawOption(6,rX#(400),rY#(510),"Formation",textFormation$(gamFormation))
 DrawOption(7,rX#(400),rY#(560),"<<< EXIT <<<","")
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect
 DrawImage gCursor,MouseX(),MouseY()

 Flip 
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
If go=-1 Then PlaySound sMenuBack Else PlaySound sMenuGo
FreeTimer timer
If go=-1 Or foc=7 Then screen=20
If go=1 And foc=>1 And foc=<5
 editChar=charRoster(gamChar,foc)
 screen=51 : screenAgenda=0
EndIf
End Function

;/////////////////////////////////////////////////////////////////
;---------------------- RELATED FUNCTIONS ------------------------
;/////////////////////////////////////////////////////////////////

;GENERATE CAREER
Function GenerateCareer()
 ;get character slot
 Repeat
  gamChar=Rnd(1,no_chars)
 Until charFed(gamChar)=5 And gamChar<>fedBooker(charFed(gamChar))
 charPopularity(gamChar)=50
 charReputation(gamChar)=50
 charAttitude(gamChar)=75
 charHappiness(gamChar)=75
 charProduce(gamChar)=50
 charWriting(gamChar)=50
 charPerform(gamChar)=50
 charTalent(gamChar)=50
 ;reset schedule
 If gamInherit=0 Then GetRealDate()
 ResetSchedule(1)
 ;reset status
 gamBank=100000
 gamSales=0
 gamMillionaire=0
 gamAwards=0
 For count=1 To 50
  gamAgreement(count)=0
 Next
 ;reset library
 For album=1 To 10
  albumTitle$(album)="Album "+album
  albumProducing(album)=0 
  albumProduced(album)=0
  albumRelease(album)=0
  albumSource(album)=1
  albumState(album)=0
  albumPopValue(album)=0
  albumArtValue(album)=0
  albumSales(album)=0
  For count=1 To 14
   songTitle$(album,count)="Track "+count
   songPop(album,count)=1
   songArt(album,count)=1
   songStyle(album,count)=2
   songTone(album,count)=0
   songState(album,count)=0
   songPopValue(album,count)=0
   songArtValue(album,count)=0
   songSales(album,count)=0
  Next
 Next
 gamAlbum=1
 albumState(gamAlbum)=1
 albumProducing(gamAlbum)=1
 ;headstart!!!
 ;For count=1 To 14
  ;songPop(gamAlbum,count)=Rnd(1,5)
  ;songArt(gamAlbum,count)=Rnd(1,5)
  ;songState(gamAlbum,count)=Rnd(0,1)
 ;Next
 ;reset roster
 For count=1 To 5
  charRoster(gamChar,count)=0
 Next
 charBand(gamChar)=gamChar
 charRoster(gamChar,1)=gamChar
 ;reset characters
 For char=1 To no_chars
  If char<>gamChar And charBand(char)=gamChar Then charBand(char)=0
  ChangeRelationship(char,gamChar,0)
  gamNegotiated(char)=0
  If gamInherit=0
   GenerateContract(char)
   If charContract(char)>0 Then charContract(char)=Rnd(0,48)
  EndIf
  For label=0 To 6
   charExperience(char,label)=0
  Next
  If charExperience(char,charFed(char))<1 Then charExperience(char,charFed(char))=1
  For count=1 To 50
   charAgreement(char,count)=0
  Next
  ResetOldValues(char)
 Next
 ;reset labels
 For label=1 To 6
  fedOldPopularity(label)=fedPopularity(label)
  fedOldReputation(label)=fedReputation(label)
 Next
 ;default charts 
 For count=1 To 50
  If gamInherit=0
   Repeat
    newbie=Rnd(1,no_chars)
   Until newbie<>gamChar And (charBand(newbie)=0 Or charBand(newbie)=newbie)
   chartChar(count)=newbie
   chartTitle$(count)=textSongTitle$(Rnd(1,no_songtitles))
   chartPopValue(count)=Rnd(20,100)
   chartArtValue(count)=Rnd(20,100)
   chartRank(count)=Rnd(-5,20) 
   If chartRank(count)<0 Then chartRank(count)=0
  Else
   If chartChar(count)=gamChar Then chartPopValue(count)=0 : chartArtValue(count)=0
  EndIf
 Next
End Function

;RESET SCHEDULE
Function ResetSchedule(start)
 ;reset dates
 For date=start To 48
  gamSchedule(date)=0;1
  gamVenue(date)=0;Rnd(1,20)
  gamAttendance(date)=0
  gamSet(date)=0;Rnd(1,5)
  For count=1 To 20
   negVenueAvailable(count,date)=Rnd(0,1)
  Next
 Next
 ;negate missions
 gamMission=0 : gamMissionAlbum=0
 gamTarget=0 : gamDeadline=0
End Function

;CALCULATE REAL DATE!
Function GetRealDate()
 ;identify week
 weeker=Int(Left$(CurrentDate$(),2))
 If weeker=<7 Then week=1
 If weeker=>8 And weeker=<15 Then week=2
 If weeker=>16 And weeker=<23 Then week=3
 If weeker>23 Then week=4
 ;identify month
 For count=1 To 12
  monther$=Mid$(CurrentDate$(),4,3)
  If monther$=Left$(textMonth$(count),3) Then month=count
 Next
 ;translate to game
 gamDate=GetDate(month,week)
 gamYear=Int(Right$(CurrentDate$(),4))
End Function

;CALCULATE DATE FROM WEEK & MONTH
Function GetDate(month,week)
 value=((month-1)*4)+week
 Return value
End Function

;EXTRACT MONTH FROM DATE
Function GetMonth(date)
 value=1
 While date>0
  date=date-4
  If date>0 Then value=value+1
 Wend
 Return value
End Function

;EXTRACT WEEK FROM DATE
Function GetWeek(date)
 value=date-((GetMonth(date)-1)*4)
 Return value
End Function

;DESCRIBE DATE
Function DescribeDate$(date,year)
 dateline$=textWeek$(GetWeek(date))+" of "+textMonth$(GetMonth(date))
 If year>0 Then dateline$=dateline$+" "+year
 Return dateline$
End Function

;FIND NEXT FREE DATE
Function NextDate()
 value=0
 For date=gamDate To 48
  If date>gamDate And gamSchedule(date)=0 Then value=date : Exit
 Next
 Return value
End Function

;FIND NEAREST BOOKING (for charity/tribute suggestion)
Function NearestBooking()
 value=0
 For date=gamDate To 48
  If gamSchedule(date)=1 And arenaCapacity(gamVenue(date))>0 Then value=date : Exit
 Next
 Return value
End Function

;COUNT CAREER EXPERIENCE
Function CountExperience(char,label)
 value=0
 If label>0
  value=charExperience(char,label)
 Else
  For count=1 To 6
   value=value+charExperience(char,count)
  Next
 EndIf
 Return value
End Function

;COUNT RELATIONSHIPS
Function CountRelationships(char,task) ;-1=enemies, 1=friends
 value=0
 For v=1 To no_chars
  If char<>v And charFed(v)=<5
   If task>0 And charRelationship(char,v)>0 Then value=value+1
   If task<0 And charRelationship(char,v)<0 Then value=value+1
  EndIf
 Next 
 Return value
End Function

;DISPLAY VACANT BLOCK
Function DisplayVacancy(char,x,y)
 DrawImage gAbsent,x,y-60
 SetFont fontNews(10)
 Outline(charVacant(char),x,y-61,100,0,0,220,0,0)
 SetFont font(2)
 Outline("ABSENT",x,y-85,50,25,25,250,170,170)
 If charVacant(char)>1 Then namer$="WEEKS" Else namer$="WEEK"
 Outline(namer$,x,y-35,50,25,25,250,170,170)
End Function

;BOOK IN-STORE PERFORMANCE
Function BookInStore()
 If charFed(gamChar)=<4
  negDate=gamDate+1 
  If negDate>48 Then negDate=48
  If gamSchedule(negDate)=<1
   gamSchedule(negDate)=1
   gamVenue(negDate)=4
   gamSet(negDate)=2
  EndIf
 EndIf
End Function