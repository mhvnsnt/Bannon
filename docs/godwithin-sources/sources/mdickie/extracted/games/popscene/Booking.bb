;//////////////////////////////////////////////////////////////////////////////
;---------------------------- POPSCENE: BOOKINGS ------------------------------
;//////////////////////////////////////////////////////////////////////////////

;////////////////////// 16. SLOT SELECTION /////////////////////////////
Function SlotSelect()
;frame rating
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
game=1 : foc=1 : oldfoc=foc
go=0 : gotim=0 : keytim=10
While go=0

 Cls
 Repeat
  elapsed=MilliSecs()-time
 Until elapsed
 ticks=elapsed/period
 tween#=Float(elapsed Mod period)/Float(period)
	
 For k=1 To ticks
	time=time+period
	If k=ticks Then CaptureWorld
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PORTAL
    gotim=gotim+1
	If gotim>20 
	 If KeyDown(1) Then go=-1
	 If MouseDown(1) Then go=1
	EndIf
	
	;RESET
	If KeyDown(14) And foc=>1 And foc=<3 And gotim>20 And keytim=0
	 If gamStar(foc)>0
	  gamStar(foc)=0 : PlaySound sTrash : keytim=10
	  For count=1 To 5
	   gamChar(foc,count)=0
	  Next
	 EndIf
	EndIf
	
 UpdateWorld
 Next
 RenderWorld tween#

 ;DISPLAY
 TileImage gTile
 DrawImage gLogoB,400,65
 ;SLOTS
 y=200
 For cyc=1 To 3
  DrawBox(cyc,400,y,1,0)
  SetFont font(2)
  If foc=cyc Then Color 255,255,255 Else Color 170,170,170
  Text 329,y,cyc+".",1,1
  SetFont font(1)
  If gamStar(cyc)=0 Then DrawOption(cyc,400,y,"~ NEW CAREER ~","",0)
  If gamStar(cyc)>0 
   DrawOption(cyc,400,y,charName$(gamStar(cyc)),"",0)
   If foc=cyc Then DrawGamProfile(gamStar(cyc),170,y-40,0)
   DrawImage gTape,325,y-15
  EndIf
  y=y+80
 Next
 ;extras
 SetFont font(1)
 DrawBox(4,400,500,1,0)
 DrawOption(4,400,500,"HALL OF FAME","",0)
 DrawImage gOwner,400,485
 DrawBox(0,400,550,1,0)
 DrawOption(0,400,550,"<<< EXIT <<<","",0)
 ;inst 
 SetFont font(1)
 Outline("LEFT CLICK to choose a slot to work from, BACKSPACE to erase...",400,580,130,130,130,255,255,255)
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect 
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then GetShot()

Wend
slot=foc
If go=1 PlaySound sMenuGo Else PlaySound sMenuBack
If foc=0 Or go=-1 Then screen=1
;proceed to career
If foc=>1 And foc=<3 And go=1 
 screen=8
 If gamStar(slot)=0 Then label=5 : screen=3 : screenAgenda=5 ;start new
EndIf
;hall of fame
If foc=4 And go=1 Then screen=20
End Function

;////////////////////// 8. CAREER CALENDAR /////////////////////////////
Function Calendar()
;attain data
gamLabel=charLabel(gamStar(slot))
label=gamLabel
UpdateBandValues()
;translate schedule
stage=gamLocation(slot,GetDate())
no_songs=gamCommitment(slot,GetDate())
If no_songs<1 Then no_songs=1
If no_songs>CountSongs(gamAlbum(slot)) Then no_songs=CountSongs(gamAlbum(slot))
;frame rating
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
scroller=700-(gamMonth(slot)*230)
foc=1 : oldfoc=foc : screenAgenda=0
go=0 : gotim=0 : keytim=0 : flashTim=0
While go=0

	Cls
	Repeat
	 elapsed=MilliSecs()-time
	Until elapsed
    ticks=elapsed/period
	tween#=Float(elapsed Mod period)/Float(period)
	
 For k=1 To ticks
	time=time+period
	If k=ticks Then CaptureWorld
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	flashTim=flashTim+1
	If flashTim>40 Then flashTim=0 
	
	;PORTAL
    gotim=gotim+1
	If gotim>20 
	 If KeyDown(1) Then go=-1
	 If MouseDown(1) Then go=1
	EndIf
	
	;browse schedule
	If KeyDown(203) Then scroller=scroller+15 : scrolltim=50
	If KeyDown(205) Then scroller=scroller-15 : scrolltim=50
	;If MouseDown(2) Then scroller=scroller+MouseXSpeed()
	;auto scrolling
	scrolltim=scrolltim-1
	If scrolltim<1 Then scrolltim=0
	If scrolltim=0 
	 scrollT=470-(gamMonth(slot)*230) 
	 If scroller<scrollT Then scroller=scroller+10
	 If scroller>scrollT Then scroller=scroller-10
	EndIf
	If scroller>240 Then scroller=240
	If scroller<-2290 Then scroller=-2290
	
	;MISSION FIDDLE!
	If keytim=0
	 If KeyDown(29) And KeyDown(50) Then gamMission(slot)=0 : PlaySound sTrash : keytim=10
	EndIf
	
 UpdateWorld
 Next
 RenderWorld tween#

 ;DISPLAY
 TileImage gTile
 DrawImage gLabel(label),400,65
 DrawGamProfile(gamStar(slot),170,25,0)
 ;DATE LINE
 SetFont font(1)
 x=0 : y=184 : dater=0 : monther=1
 For cyc=1 To 48
  dater=dater+1
  If dater>4 Then dater=1 : monther=monther+1
  If dater=1 Then x=x+80 Else x=x+50
  ;highlighter
  If cyc=GetDate()
   DrawImage gDate(5),x+scroller,y
   DrawImageRect charPhoto(gamStar(slot)),x+scroller,y-15,0,0,70,55
  EndIf
  ;schedule icons
  If gamSchedule(slot,cyc)=0 Then DrawImage gDate(0),x+scroller,y ;empty
  If gamLocation(slot,cyc)>0 And gamSchedule(slot,cyc)>0
   DrawImage gStage(gamLocation(slot,cyc)),x+scroller,y ;stage
  EndIf
  If gamSchedule(slot,cyc)=2 Then DrawImage gDate(2),(x+scroller)-10,y-10 ;tribute
  If gamSchedule(slot,cyc)=3 Then DrawImage gDate(3),(x+scroller)-10,y-10 ;charity
  If gamSchedule(slot,cyc)=4 Then DrawImage gDate(4),x+scroller,y ;awards
  If gamSchedule(slot,cyc)=5 Then DrawImage gStage(0),x+scroller,y ;court case
  If cyc<GetDate() Then DrawImage gDate(1),x+scroller,y ;blackout
  ;deadline
  If gamMission(slot)>0 And cyc=gamDeadline(slot) Then DrawImage charPhoto(labOwner(label)),x+scroller,y-15
  ;month boxes
  If dater=1 
   If gamMonth(slot)=monther
    DrawImage gMenuBox(5),(x+75)+scroller,y+46
    Outline(textMonth$(monther),(x+75)+scroller,y+45,0,0,20,255,255,255)
    Outline(textWeek$(gamWeek(slot))+" of "+textMonth$(gamMonth(slot))+" "+gamYear(slot),(x+75)+scroller,y+70,130,130,130,200,205,215)
   Else
    DrawImage gMenuBox(6),(x+75)+scroller,y+46
    Outline(textMonth$(monther),(x+75)+scroller,y+45,0,0,20,180,180,180)
   EndIf
  EndIf
 Next
 ;date summary
 If gamSchedule(slot,GetDate())=0
  header$="Empty" 
  script$="Nothing scheduled..."
 EndIf
 If gamSchedule(slot,GetDate())=1 And no_songs=0
  header$="Performance"
  script$="Cancelled if no material to perform!"
 EndIf
 If gamSchedule(slot,GetDate())=1 And no_songs>0
  header$="Performance"
  script$=no_songs+" songs at "+StageReference$(stage)+"..."
 EndIf
 If gamSchedule(slot,GetDate())=2
  header$="Tribute Concert"
  script$="A non-profit show in honour of "+charName$(labRoster(6,labSize(6)))+"..."
 EndIf
 If gamSchedule(slot,GetDate())=3
  header$="Charity Concert"
  script$="A non-profit show to raise money for good causes..."
 EndIf
 If gamSchedule(slot,GetDate())=4
  header$="The MDickie Awards "+gamYear(slot)
  script$="A ceremony to honour the industry's finest!"
 EndIf
 If gamSchedule(slot,GetDate())=5
  header$="Court Case"
  script$="A matter is to be settled in court..."
 EndIf
 SetFont font(2)
 Outline(header$,400,293,30,70,30,75,170,105)
 SetFont font(1)
 Outline(script$,400,310,255,255,255,0,0,0)
 ;options
 SetFont font(1)
 y=360
 DrawBox(1,308,y,1,0)
 DrawOption(1,308,y,"PUBLISHING","",0)
 If gamProduced=1 And flashTim>20 Then DrawImage gHighlighter,308,y+35
 DrawBox(2,308,y+35,1,0)
 DrawOption(2,308,y+35,"RECORDING STUDIO","",0)
 DrawBox(3,308,y+70,1,0)
 DrawOption(3,308,y+70,"BOOK PERFORMANCE","",0)
 DrawBox(4,492,y,1,0)
 DrawOption(4,492,y,"SIGN TALENT","",0)
 DrawBox(5,492,y+35,1,0)
 DrawOption(5,492,y+35,"FORMATION","",0)
 DrawBox(6,492,y+70,1,0)
 DrawOption(6,492,y+70,"DATABASE","",0)
 DrawBox(7,400,y+115,1,0)
 DrawOption(7,400,y+115,">>> PROCEED >>>","",0)
 DrawBox(8,400,y+155,1,0)
 DrawOption(8,400,y+155,"RETIRE!","",0)
 DrawBox(9,400,y+190,1,0)
 DrawOption(9,400,y+190,"<<< SAVE & EXIT <<<","",0)
 ;inst
 Outline("CURSORS=Browse schedule, LEFT CLICK=Proceed, ESC=Exit",400,580,130,130,130,255,255,255)
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then GetShot()

Wend
If go=-1 Then screen=1 : PlaySound sMenuBack
If go=1 
 PlaySound sMenuGo
 If foc=1 Then screen=11 ;publishing
 If foc=2 Then gamProduced=0 : stage=1 : screen=4 : screenAgenda=2 ;studio
 If foc=3 Then screen=12 ;book gig
 If foc=4 Then screen=7 : screenAgenda=3 ;sign talent
 If foc=5 Then screen=5 ;formation
 If foc=6 Then screen=15 ;database 
 If foc=8 Then negTopic=-1 : negSetting=0 : negChar=labOwner(label) : screen=10 ;retire
 If foc=9 Then SaveProgress() : screen=1 ;save & exit
 ;>>> proceeds >>>
 If foc=7 
  For count=1 To 5
   If gamChar(slot,count) Then ResetOldValues(gamChar(slot,count)) ;reset your stats
  Next
  If gamSchedule(slot,GetDate())=0 Or no_songs=0 Then screen=9 ;next night
  If gamSchedule(slot,GetDate())>0 And no_songs>0 Then screen=4 ;perform
  If gamSchedule(slot,GetDate())=4 ;award ceremonies 
   For count=1 To 3
    AwardCeremony(count)
   Next
  EndIf
  If gamSchedule(slot,GetDate())=5 Then screen=18 ;court case
 EndIf 
EndIf
End Function

;////////////////////// 9. DELAY NEW NIGHT /////////////////////////////
Function WeekIntro()
;advance date
NewWeek()
;frame rating
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
x1=0 : x2=800
go=0 : gotim=0 : keytim=0
While go=0

	Cls
	Repeat
		elapsed=MilliSecs()-time
	Until elapsed
    ticks=elapsed/period
    tween#=Float(elapsed Mod period)/Float(period)
	
 For k=1 To ticks
	time=time+period
	If k=ticks Then CaptureWorld
	
    ;PORTAL
    gotim=gotim+1
	If gotim>15
	 If KeyDown(1) Or KeyDown(28) Or MouseDown(1) Or MouseDown(2) Then go=1
	EndIf
	If gotim>500 Then go=1 
	;swing in boxes
	x1=x1+16
	If x1>313 Then x1=313
	x2=x2-16
	If x2<487 Then x2=487
	
 UpdateWorld
 Next
 RenderWorld tween#

 ;DISPLAY
 TileImage gTile
 DrawImage gLogoA,400,260
 ;date
 SetFont font(1)
 DrawImage gMenuBox(1),x1,495
 Outline("New Week",x1,494,255,255,255,50,50,255)
 DrawImage gMenuBox(5),x2,495
 Outline(textWeek$(gamWeek(slot))+" of "+textMonth$(gamMonth(slot)),x2,494,0,0,20,255,255,255)
 ;cursor
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then GetShot()

Wend
;new night itinerary
PlaySound sMenuGo
If albumRelease(slot,gamAlbum(slot))=>1 And albumRelease(slot,gamAlbum(slot))=<14 And songState(slot,gamAlbum(slot),albumRelease(slot,gamAlbum(slot)))<2
 Reviews(1)
EndIf
If albumRelease(slot,gamAlbum(slot))=15 And albumState(slot,gamAlbum(slot))<2 Then Reviews(2)
Charts()
;proceed to news
label=1 : screen=14
End Function

;//////////////// NEW NIGHT PROCESS ///////////////////////////
Function NewWeek()
 ;inspire new destinies
 SeedRnd(MilliSecs())
 ;advance date
 gamExperience(slot)=gamExperience(slot)+1
 gamWeek(slot)=gamWeek(slot)+1
 If gamWeek(slot)>4 Then gamMonth(slot)=gamMonth(slot)+1 : gamWeek(slot)=1
 If gamMonth(slot)>12 
  gamYear(slot)=gamYear(slot)+1 : gamMonth(slot)=1
  For char=1 To no_chars ;age characters
   If charLabel(char)=<5 Then charAge(char)=charAge(char)+1
  Next
  ResetSchedule(1)
 EndIf
 ;reset data
 gamProduced=0 : gamFatality=0
 gamSales(slot)=0
 gamAttendance(slot)=0
 gamEndorsements(slot)=0
 ;ADJUST CHARACTERISTICS
 For char=1 To no_chars
  ;status
  charOldVacant(char)=charVacant(char)
  charVacant(char)=charVacant(char)-1
  If charVacant(char)<0 Or char=gamStar(slot) Or charBand(char)<>gamStar(slot) Then charVacant(char)=0
  charContract(char)=charContract(char)-1
  If charContract(char)<0 Then charContract(char)=0
  ;spontaneous developments
  If CharBusy(char)=0
   ResetOldValues(char)
   range1=-1 : range2=1
   randy=Rnd(0,2)
   If randy=0 And charAge(char)<30 Then range1=0
   If charAge(char)=<21 Then range1=0
   If charAge(char)=>optOldAge Then range2=0
   randy=Rnd(0,10)
   If randy=0 Then charPop(char)=charPop(char)+Rnd(-1,1)
   If randy=1 And charLabel(char)=<4 And charAge(char)<30 Then charPop(char)=charPop(char)+Rnd(0,1)
   randy=Rnd(0,10)
   If randy=0 Then charRep(char)=charRep(char)+Rnd(-1,1)
   randy=Rnd(0,10)
   If randy=0 Then charAtt(char)=charAtt(char)+Rnd(-1,1)
   randy=Rnd(0,10)
   If randy=0 Then charHap(char)=charHap(char)+Rnd(-2,1)
   randy=Rnd(0,10)
   If randy=0 Then charPro(char)=charPro(char)+Rnd(range1,range2)
   randy=Rnd(0,10)
   If randy=0 Then charWri(char)=charWri(char)+Rnd(range1,range2) 
   randy=Rnd(0,10)
   If randy=0 Then charPer(char)=charPer(char)+Rnd(range1,range2)
   randy=Rnd(0,10)
   If randy=0 Then charTal(char)=charTal(char)+Rnd(range1,range2)
  EndIf
 Next
 ;UPDATE RECORD SALES
 For album=1 To 10
  ;single sales
  If albumRelease(slot,album)=>1 And albumRelease(slot,album)=<14
   value=songValue(slot,album,albumRelease(slot,album))
   If album=gamAlbum(slot)
    gamSales(slot)=value*value*value
    floater#=10-(Float(gamPop)/10)
    If floater#<1 Then floater#=1
    result#=Float(gamSales(slot))/floater#
    gamSales(slot)=Int(result#)
    If charLabel(gamStar(slot))=5 Then gamSales(slot)=gamSales(slot)/4
   EndIf
   faller=7-songArt(slot,album,albumRelease(slot,album))
   songValue(slot,album,albumRelease(slot,album))=value-Rnd(faller,faller*2)
  EndIf
  ;album sales
  If albumRelease(slot,album)=15
   value=albumValue(slot,album)
   If album=gamAlbum(slot)
    gamSales(slot)=value*value*value
    floater#=10-(Float(gamPop)/10)
    If floater#<1 Then floater#=1
    result#=Float(gamSales(slot))/floater#
    gamSales(slot)=Int(result#)
    If charLabel(gamStar(slot))=5 Then gamSales(slot)=gamSales(slot)/4
   EndIf
   faller=7-GetAlbumScore(album,1)
   albumValue(slot,album)=value-Rnd(faller,faller*2)
  EndIf
 Next
 ;UPDATE CHARTS
 For count=2 To 50
  ;wear down existing entries
  chartValue(slot,count)=chartValue(slot,count)-Rnd(2,10)
  ;replace redundant entries
  If chartValue(slot,count)<10
   Repeat
    newbie=Rnd(1,no_chars)
   Until CharBusy(newbie)=0 And (charBand(newbie)=0 Or charBand(newbie)=newbie) And newbie<>73 And newbie<>74 And newbie<>75 And newbie<>106
   chartChar(slot,count)=newbie
   chartSong$(slot,count)=GetSongName$()
   chartValue(slot,count)=Rnd(20,100)
   chartPos(slot,count)=0
  EndIf
  ;calculate sales
  chartSales(slot,count)=chartValue(slot,count)*chartValue(slot,count)*chartValue(slot,count)
  floater#=10-(Float(charPop(chartChar(slot,count)))/10)
  If floater#<1 Then floater#=1 
  result#=Float(chartSales(slot,count))/floater#
  chartSales(slot,count)=Int(result#)
  If charLabel(chartChar(slot,count))=5 Then chartSales(slot,count)=chartSales(slot,count)/4
 Next 
 ;bind to players
 chartChar(slot,1)=gamStar(slot)
 If albumRelease(slot,gamAlbum(slot))=15
  chartSong$(slot,1)=albumTitle$(slot,gamAlbum(slot))
 Else 
  chartSong$(slot,1)=songTitle$(slot,gamAlbum(slot),albumRelease(slot,gamAlbum(slot)))
 EndIf
 chartSales(slot,1)=gamSales(slot)
 ;SAVE & PROCEED
 SaveChars()
 SaveWorld()
 SaveProgress()
 screen=8
End Function

;RESET CAREER SCHEDULE
Function ResetSchedule(start)
 For count=start To 48
  gamSchedule(slot,count)=0
  gamLocation(slot,count)=0
  gamCommitment(slot,count)=0
 Next
End Function

;CALCULATE DATE FROM WEEK & MONTH
Function GetDate()
 value=0
 If game=1 
  value=((gamMonth(slot)-1)*4)+gamWeek(slot)
 EndIf
 Return value
End Function

;CALCULATE NEAREST FREE DATE
Function GetNextDate()
 negWeek=gamWeek(slot)
 negMonth=gamMonth(slot)
 negDate=GetDate()
 Repeat
  negWeek=negWeek+1
  If negWeek>4 Then negWeek=1 : negMonth=negMonth+1
  If negMonth>12 Then negMonth=0 : negWeek=0
  negDate=((negMonth-1)*4)+negWeek
  If negDate<0 Then negDate=0
 Until gamSchedule(slot,negDate)=0 Or negDate=0
End Function

;BOOK IN-STORE PERFORMANCE
Function BookInStore()
 If charLabel(gamStar(slot))=<4
  negDate=GetDate()+1 
  If negDate>48 Then negDate=48
  If gamSchedule(slot,negDate)=<1
   gamSchedule(slot,negDate)=1
   gamLocation(slot,negDate)=3
   gamCommitment(slot,negDate)=2
  EndIf
 EndIf
End Function

;////////////////////// 12. ARRANGE VENUE /////////////////////////////
Function ArrangeVenue()
;get setting
negTopic=1 ;1=instigated, 2=offered
label=charLabel(gamStar(slot))
negChar=labOwner(label)
negSetting=0 : camFoc=6
Loader("Please Wait","Meeting "+charName$(negChar)+"...")
ChannelVolume chSong,0.5
PrepareMeeting()
;initial suggestion
its=0 : negTim=0 : negStage=0 : negSongs=3
Repeat
 its=its+1 : negVenue=Rnd(1,no_stages)
 GetVenueVerdict()
Until negVerdict=0 Or its>1000
If negSongs>CountSongs(gamAlbum(slot)) Then negSongs=CountSongs(gamAlbum(slot))
negVerdict=0 : negChances=Rnd(2,10)
;find working date
GetNextDate()
;nullify if too far into the future
If negMonth>gamMonth(slot)+1 Then negDate=0
;frame rating
period=1000/FPS  
time=MilliSecs()-period
;MAIN LOOP
foc=1 : oldfoc=foc : charged=0
keytim=0 : go=0 : gotim=0
While go=0

	Cls
	Repeat
		elapsed=MilliSecs()-time
	Until elapsed
    ticks=elapsed/period
    tween#=Float(elapsed Mod period)/Float(period)
	
 For k=1 To ticks
	time=time+period
	
	;PORTAL
    keytim=keytim-1
	If keytim<1 Then keytim=0 
    gotim=gotim+1 : negTim=negTim+1 
    ;speed-ups
	If KeyDown(1) Or MouseDown(1)
	 If negStage<>1 And negStage<>3 And keytim=0 Then negTim=negTim+50 : keytim=5 ;: PlaySound sMenuBrowse
	EndIf
	If negStage=>4 And negTim>300 Then go=1
	
	;CONFIGURE CONTRACT
	If gotim>20 And keytim=0 And (negStage=1 Or negStage=3)
	 ;browse left
	 If MouseDown(2) And foc=<2 And negStage=1
	  PlaySound sMenuBrowse
	  If foc=1 Then negVenue=negVenue-1 : keytim=8
	  If foc=2 Then negSongs=negSongs-1 : keytim=8
	 EndIf
	 ;browse right
	 If MouseDown(1) And foc=<2 And negStage=1
	  PlaySound sMenuBrowse
	  If foc=1 Then negVenue=negVenue+1 : keytim=8
	  If foc=2 Then negSongs=negSongs+1 : keytim=8
	 EndIf
	 ;submit proposal
	 If MouseDown(1) And foc=3
	  PlaySound sMenuGo : keytim=10
	  If negStage=1 Then negStage=2 : negTim=0 : foc=1 : GetVenueVerdict()
	  If negStage=3 Then negStage=4 : negTim=0
	 EndIf
	 ;quit
	 If KeyDown(1) Or (MouseDown(1) And foc=4) 
	  PlaySound sMenuBack : negStage=5 : negTim=0
	 EndIf
	EndIf
	;check limits
	If negVenue<0 Then negVenue=0
	If negVenue>no_stages Then negVenue=no_stages 
	If negSongs<0 Then negSongs=0
	If negSongs>6 Then negSongs=6  
	
	;SPEAKING
	For cyc=1 To no_plays
	 If pChar(cyc)>0 Then FacialExpressions(cyc)
	Next
	
	;CAMERA
	Camera()
	
 UpdateWorld
 Next  
 RenderWorld 1

 ;DISPLAY
 DrawImage gLogoB,400,65
 SetFont font(3)
 x=400 : y=520
 For count=1 To no_plays
  pSpeaking(count)=0
 Next
 a=GetContext(gamStar(slot))
 g=GetGender(gamStar(slot))
 ;--------- INTRODUCTIONS -----------------
 ;1. Instigated
 If negStage=0 And negTopic=1
  If negTim>25 And negTim<325
   Speak(6,-1)
   Outline("Hi, "+charName$(gamStar(slot))+". As you asked, i've been making",x,y,50,50,50,250,250,250)
   Outline("some calls to try and secure your next performance...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negTim>350 And negTim<650 And negDate>0 And negSongs>0
   Speak(6,2)
   Outline("You've got a window on the "+textWeek$(negWeek)+" of "+textMonth$(negMonth)+".",x,y,50,50,50,250,250,250)
   Outline("I think we should fill it with this assignment:",x,y+35,50,50,50,250,250,250)
  EndIf
  If negTim>350 And negTim<650 And negDate=0 And negSongs>0
   Speak(6,0)
   Outline("However, i think we're already pretty busy at the moment!",x,y,50,50,50,250,250,250)
   Outline("Let's just concentrate on the current schedule...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negTim>350 And negTim<650 And negSongs=0
   Speak(6,0)
   Outline("However, the fact that you haven't got ANY songs proved",x,y,50,50,50,250,250,250)
   Outline("to be a problem! Concentrate on your material first...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negTim>675 
   If negDate>0 And negSongs>0 Then negStage=1 : negTim=0 : keytim=5 Else go=1
  EndIf
 EndIf
 ;--------------- CONTRACT SETUP --------------------
 If negStage=1 Or negStage=3
  SetFont font(1)
  x=338 : y=520
  If foc=<2 Then Speak(1,1)
  If foc=3 Then Speak(1,2)
  If foc=4 Then Speak(1,0)
  DrawBox(1,x,y,0,125)
  DrawOption(1,x,y,"Venue",textStage$(negVenue),125)
  DrawBox(2,x,y+35,0,125)
  If negSongs=1 Then DrawOption(2,x,y+35,"Performance","1 song",125)
  If negSongs<>1 Then DrawOption(2,x,y+35,"Performance",negSongs+" songs",125)
  DrawBox(3,610,y+17,0,0)
  If negStage=1 Then DrawOption(3,610,y+17,">>> PROPOSE >>>","",0)
  If negStage=3 Then DrawOption(3,610,y+17,">>> CONFIRM >>>","",0)
  DrawBox(4,190,y+17,0,0)
  DrawOption(4,190,y+17,"<<< WITHDRAW <<<","",0)
  ;stat reminder
  DrawGamProfile(gamStar(slot),170,25,1)
  DrawImage gStage(negVenue),400,y-12
 EndIf
 ;------------------ VERDICTS --------------------------------
 If negStage=2 And negTim>5 Then camFoc=6 
 If negStage=2 And negVerdict=0
  If negTim>25 And negTim<325
   Speak(6,2)
   Outline("OK, i'm sure i can arrange that for you!",x,y,0,50,0,150,250,150)
   Outline("Just confirm the details and it's a done deal...",x,y+35,0,50,0,150,250,150)
  EndIf
  If negTim>350 Then negStage=3 : negTim=0
 EndIf
 ;venue concerns
 If negStage=2 And negVerdict=1
  If negTim>25 And negTim<325
   Speak(6,0)
   Outline("You want to peform in my office? I don't know whether to be",x,y,50,0,0,250,150,150)
   Outline("flattered or insulted! Save that for the Christmas party...",x,y+35,50,0,0,250,150,150)
  EndIf
  If negTim>350 Then PushLuck(99) : negTim=10
 EndIf
 If negStage=2 And negVerdict=2
  If negTim>25 And negTim<325
   Speak(6,0)
   Outline("No, we can't just barge into that kind of venue!",x,y,50,0,0,250,150,150)
   Outline("It's best to wait until you're invited to perform...",x,y+35,50,0,0,250,150,150)
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10
 EndIf
 If negStage=2 And negVerdict=3
  If negTim>25 And negTim<325
   Speak(6,0)
   Outline("To be honest, i'm really not confident about filling",x,y,50,0,0,250,150,150)
   Outline("that venue. Wait until we've got a stronger fanbase...",x,y+35,50,0,0,250,150,150)
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10
 EndIf
 If negStage=2 And negVerdict=4
  If negTim>25 And negTim<325
   Speak(6,0)
   Outline("You want to perform at an outdoor venue in "+textMonth$(negMonth)+"?!",x,y,50,0,0,250,150,150)
   Outline("I don't think the public will share your enthusiasm!",x,y+35,50,0,0,250,150,150)
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10
 EndIf
 If negStage=2 And negVerdict=5
  If negTim>25 And negTim<325
   Speak(6,0)
   Outline("No, we've already scheduled a peformance like that.",x,y,50,0,0,250,150,150)
   Outline("Novelty venues lose their appeal if you overdo it...",x,y+35,50,0,0,250,150,150)
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10
 EndIf
 If negStage=2 And negVerdict=6
  If negTim>25 And negTim<325
   Speak(6,0)
   Outline("We've already scheduled several shows at that venue.",x,y,50,0,0,250,150,150)
   Outline("You need to mix it up a little to find new audiences...",x,y+35,50,0,0,250,150,150)
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10
 EndIf
 If negStage=2 And negVerdict=7
  If negTim>25 And negTim<325
   Speak(6,0)
   Outline("Sorry, but i haven't got the power to arrange that.",x,y,50,0,0,250,150,150)
   Outline("You need to have the backing of a major label...",x,y+35,50,0,0,250,150,150)
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10
 EndIf
 ;performance concerns
 If negStage=2 And negVerdict=10
  If negTim>25 And negTim<325
   Speak(6,0)
   Outline("You don't want to perform ANY songs?!",x,y,50,0,0,250,150,150)
   Outline("I think you should reconsider your choice of career...",x,y+35,50,0,0,250,150,150)
  EndIf
  If negTim>350 Then PushLuck(99) : negTim=10
 EndIf
 If negStage=2 And negVerdict=11
  If negTim>25 And negTim<325
   Speak(6,0)
   Outline("You haven't even got that many songs in your arsenal!",x,y,50,0,0,250,150,150)
   Outline("You need to hit the studio and produce more tracks...",x,y+35,50,0,0,250,150,150)
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10
 EndIf
 If negStage=2 And negVerdict=12
  If negTim>25 And negTim<325
   Speak(6,0)
   Outline("A big stage like that demands a BIG performance!",x,y,50,0,0,250,150,150)
   Outline("You need to go out there with a decent set...",x,y+35,50,0,0,250,150,150)
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10
 EndIf
 If negStage=2 And negVerdict=13
  If negTim>25 And negTim<325
   Speak(6,0)
   Outline("Venues like that aren't really the place for a long set.",x,y,50,0,0,250,150,150)
   Outline("Their audiences have got a short attention span...",x,y+35,50,0,0,250,150,150)
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10
 EndIf
 If negStage=2 And negVerdict=14
  If negTim>25 And negTim<325
   Speak(6,0)
   Outline("To be honest, your act isn't strong enough to warrant a",x,y,50,0,0,250,150,150)
   Outline("headline set. You should keep it short and sweet...",x,y+35,50,0,0,250,150,150)
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10
 EndIf
 ;----------------- ENDINGS -----------------------
 If negStage=>4 And negTim>5 Then camFoc=6
 If negStage=4 And negTim>25 And negTim<275
  Speak(6,2)
  If charged=0 Then PlaySound sPaper : charged=1
  Outline("OK, i'll pencil that into your schedule right away!",x,y,50,50,50,250,250,250)
  Outline("Make sure you're ready by the "+textWeek$(negWeek)+" of "+textMonth$(negMonth)+"...",x,y+35,50,50,50,250,250,250)
 EndIf
 ;breakdown
 If negStage=5 And negTim>25 And negTim<275
  Speak(6,0)
  Outline("Alright, there's obviously nothing for you right now.",x,y,50,0,0,250,150,150)
  Outline("Let's concentrate on other matters for the timebeing...",x,y+35,50,0,0,250,150,150)
 EndIf
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect 
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then GetShot()

Wend
;free entities
ChannelVolume chSong,1	
FreeEntity world
FreeEntity cam 
FreeEntity camPivot
FreeEntity light
For cyc=1 To no_plays
 If pChar(cyc)>0 Then FreeEntity p(cyc)
Next
;honour agreement
If negStage=4
 gamSchedule(slot,negDate)=1
 gamLocation(slot,negDate)=negVenue
 gamCommitment(slot,negDate)=negSongs
 SaveProgress()
EndIf
screen=8
End Function

;///////////// GET VENUE VERDICT //////////////
Function GetVenueVerdict()
 negVerdict=0
 ;venue concerns
 If negVerdict=0 And negVenue=0 Then negVerdict=1 ;not in office!
 If negVerdict=0 And negVenue=1 And gamPop<80 Then negVerdict=2 ;can't do radio uninvited!
 If negVerdict=0 And negVenue=3 And gamPop<80 Then negVerdict=2 ;can't go to stores uninvited!
 If negVerdict=0 And (negVenue=4 Or negVenue=5) And gamPop<50 Then negVerdict=3 ;too unpopular for bar/club
 If negVerdict=0 And negVenue=6 And gamPop<80 Then negVerdict=2 ;can't do TV uninvited!
 If negVerdict=0 And negVenue=7 And gamPop<60 Then negVerdict=3 ;too unpopular for hall
 If negVerdict=0 And negVenue=8 And gamPop<80 Then negVerdict=2 ;can't do wrestling uninvited!
 If negVerdict=0 And negVenue=9 And gamPop<70 Then negVerdict=3 ;too unpopular for stadium
 If negVerdict=0 And negVenue=>10 And gamPop<80 Then negVerdict=3 ;too unpopular for outdoors
 If negVerdict=0 And negVenue=>10 And (negMonth=>10 Or negMonth=<2) Then negVerdict=4 ;too cold for outdoors!
 ;over-exposure test
 If GetDate()<45 
  exposures=0
  For count=GetDate() To 48
   If gamLocation(slot,count)=negVenue And gamSchedule(slot,count)=1 Then exposures=exposures+1
  Next
  If negVerdict=0 And exposures=>1 And (negVenue=1 Or negVenue=3 Or negVenue=6 Or negVenue=8 Or negVenue=10 Or negVenue=11)
   negVerdict=5 ;too repetitive for novelties
  EndIf
  If negVerdict=0 And exposures=>2 And negVenue<>2 Then negVerdict=6 ;too many of any kind
 EndIf
 If negVerdict=0 And label=5 And negVenue=>7 Then negVerdict=7 ;no big venues in underground
 ;performance concerns
 If negStage>0
  If negVerdict=0 And negSongs=0 Then negVerdict=10 ;no songs?!
  If negVerdict=0 And negSongs>CountSongs(gamAlbum(slot)) Then negVerdict=11 ;not enough material
  If negVerdict=0 And negVenue=>7 And negVenue<>8 And negSongs<3 Then negVerdict=12 ;too few songs
  If negVerdict=0 And (negVenue=<6 Or negVenue=8) And negSongs>3 Then negVerdict=13 ;too many songs
  If negVerdict=0 And negSongs>3 And gamPop<80 And negVenue<>7 Then negVerdict=14 ;too unpopular for big set
  If negVerdict=0 And negSongs>3 And gamPop<70 And negVenue=7 Then negVerdict=14 ;can't even headline hall
 EndIf
End Function