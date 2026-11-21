;//////////////////////////////////////////////////////////////////////////////
;------------------------- POPCORN: CALENDAR & BOOKINGS -----------------------
;//////////////////////////////////////////////////////////////////////////////

;-----------------------------------------------------------------------
;////////////////////// 13. SLOT SELECTION /////////////////////////////
;-----------------------------------------------------------------------
Function SelectSlot()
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
	 If KeyDown(1) Or (MouseDown(1) And foc=0) Then go=-1
	 If MouseDown(1) And foc>0 Then go=1
	EndIf
	
	;RESET!
	If gotim>20 And keytim=0
	 If (KeyDown(14) Or KeyDown(211)) And foc=>1 And foc=<3
	  If gamCrew(foc,1)>0
	   PlaySound sTrash : keytim=10
	   For count=1 To 8
	    gamCrew(foc,count)=0
	   Next
	  EndIf
	 EndIf
	EndIf
	
 UpdateWorld
 Next
 RenderWorld tween#

 ;DISPLAY
 TileImage gTile
 DrawImage gLogo(2),400,65
 ;slots
 y=200
 For cyc=1 To 3 
  SetFont font(1)
  If gamCrew(cyc,1)=0 Then DrawOption(cyc,400,y,"~ NEW CAREER ~","",0,0)
  If gamCrew(cyc,1)>0 
   DrawOption(cyc,400,y,charName$(gamCrew(cyc,1)),"",0,0)
   If foc=cyc Then DrawProfile(gamCrew(cyc,1),-1,y-40,0)
   DrawImage gTape,325,y-15
  EndIf
  SetFont font(2)
  If foc=cyc Then Color 255,255,255 Else Color 170,170,170
  Text 329,y,cyc+".",1,1
  y=y+80
 Next
 ;extras
 SetFont font(1)
 DrawOption(4,400,500,"HALL OF FAME","",0,0)
 DrawImage gOwner,400,485
 DrawOption(0,400,550,"<<< EXIT <<<","",0,0)
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect 
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;proceed
If go=1 PlaySound sMenuGo Else PlaySound sMenuBack
If go=-1 Then screen=1
If go=1
 If foc=>1 And foc=<3 
  slot=foc
  If gamCrew(slot,1)>0 Then LoadScenes(gamProject(slot)) : screen=9 ;restore existing
  If gamCrew(slot,1)=0 Then fed=5 : screen=3 : screenAgenda=5 ;start new
 EndIf
 If foc=4 Then screen=15 ;hall of fame
EndIf
End Function

;-----------------------------------------------------------------------
;////////////////////// 9. CAREER CALENDAR /////////////////////////////
;-----------------------------------------------------------------------
Function Calendar()
;get specified location
gamSet=gamSchedule(slot,GetDate())-20
If gamSet<1 Then gamSet=1
;activate free resources!
If gamStudio(slot)=4
 For count=1 To 3
  gamResource(slot,count)=1
 Next
EndIf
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
	
	;PORTAL
    gotim=gotim+1
	If gotim>20 And keytim=0
	 If KeyDown(1) Then go=-1
	 If MouseDown(1) Then go=1
	 ;negotiation testing
	 For count=2 To 7
	  If KeyDown(count) 
	   negTopic=1 : negChar=fedOwner(count-1)
	   screen=22
	   Negotiations()
	  EndIf
	 Next
	 ;bank cheat!
	 If KeyDown(56) And KeyDown(12) Then gamBank(slot)=gamBank(slot)-50000 : PlaySound sCash : keytim=8
	 If KeyDown(56) And KeyDown(13) Then gamBank(slot)=gamBank(slot)+50000 : PlaySound sCash : keytim=8
	 ;review cheat!
	 If KeyDown(29) And KeyDown(19) Then game=1 : ReviewProject(gamProject(slot))
	 ;reset work status
	 If KeyDown(17)
	  PlaySound sTrash : keytim=10
	  For count=1 To 8
	   charWorked(gamCrew(slot,count))=0
	  Next 
	 EndIf 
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
	
 UpdateWorld
 Next
 RenderWorld tween#

 ;DISPLAY
 TileImage gTile
 DrawImage gStudio(gamStudio(slot)),400,65
 DrawProfile(gamCrew(slot,1),-1,-1,0)
 ;DATE LINE
 SetFont font(1)
 x=0 : y=184 : dater=0 : monther=1
 For cyc=1 To 48
  dater=dater+1
  If dater>4 Then dater=1 : monther=monther+1
  If dater=1 Then x=x+80 Else x=x+50
  ;highlighter
  If cyc=GetDate()
   DrawImage gSchedule(2),x+scroller,y
   DrawImageRect charPhoto(gamCrew(slot,1)),x+scroller,y-15,0,0,70,55
  EndIf
  ;schedule icons
  If gamSchedule(slot,cyc)=0 Then DrawImage gSchedule(0),x+scroller,y ;empty
  If gamSchedule(slot,cyc)=>20 
   DrawImage gSchedule(gamSchedule(slot,cyc)),x+scroller,y ;booked set
   If gamExtras(slot,cyc)>0 Then DrawImage gSchedule(3),x+scroller,y ;extras
  EndIf
  If gamSchedule(slot,cyc)=10 Then DrawImage gSchedule(10),x+scroller,y ;award ceremony
  If gamSchedule(slot,cyc)=11 Then DrawImage gSchedule(11),x+scroller,y ;courtcase
  If cyc<GetDate() Then DrawImage gSchedule(1),x+scroller,y ;blackout
  ;deadline
  If gamMission(slot)>0 And cyc=gamDeadline(slot) Then DrawImage charPhoto(fedOwner(gamStudio(slot))),x+scroller,y-15
  ;month boxes
  If dater=1 
   If gamMonth(slot)=monther
    DrawImage gMenu(5),(x+75)+scroller,y+46
    Outline(textMonth$(monther),(x+75)+scroller,y+45,0,0,20,255,255,255)
    Outline(textWeek$(gamWeek(slot))+" of "+textMonth$(gamMonth(slot))+" "+gamYear(slot),(x+75)+scroller,y+70,130,130,130,255,255,255)
   Else
    DrawImage gMenu(6),(x+75)+scroller,y+46
    Outline(textMonth$(monther),(x+75)+scroller,y+45,0,0,20,180,180,180)
   EndIf
  EndIf
 Next
 ;schedule summaries
 SetFont font(2)
 If gamSchedule(slot,GetDate())=0 Then Outline("Empty",400,293,50,0,0,200,0,0)
 If gamSchedule(slot,GetDate())=>20 Then Outline("On Location",400,293,30,70,30,75,170,105)
 If gamSchedule(slot,GetDate())=10 Then Outline("The MDickie Awards "+gamYear(slot),400,293,65,45,25,250,180,10)
 If gamSchedule(slot,GetDate())=11 Then Outline("Court Case",400,293,65,45,25,140,100,50) 
 SetFont font(1) 
 If gamSchedule(slot,GetDate())=0 Then Outline("Nothing scheduled...",400,310,255,255,255,0,0,0)
 If gamSchedule(slot,GetDate())=>20 
  If gamExtras(slot,GetDate())=0 Then Outline("Ready to film at the '"+setName$(gamSet)+"' set...",400,310,255,255,255,0,0,0)
  If gamExtras(slot,GetDate())>0 Then Outline("Ready to film at the '"+setName$(gamSet)+"' set (with extras)...",400,310,255,255,255,0,0,0) 
 EndIf
 If gamSchedule(slot,GetDate())=10 Then Outline("A ceremony to honour the industry's finest!",400,310,255,255,255,0,0,0)
 If gamSchedule(slot,GetDate())=11 Then Outline("A matter is to be settled in court...",400,310,255,255,255,0,0,0)
 ;options
 SetFont font(1)
 y=360
 DrawOption(1,303,y,"MANAGE PROJECT","",0,0)
 DrawOption(2,303,y+35,"MANAGE SCENES","",0,0)
 DrawOption(3,303,y+70,"BOOK LOCATION","",0,0)
 DrawOption(4,497,y,"MANAGE CREW","",0,0)
 DrawOption(5,497,y+35,"MANAGE RESOURCES","",0,0)
 DrawOption(6,497,y+70,"STUDY DATABASE","",0,0)
 DrawOption(7,400,y+115,">>> PROCEED >>>","",0,0)
 DrawOption(8,400,y+155,"RETIRE!","",0,0)
 DrawOption(9,400,550,"<<< SAVE & EXIT <<<","",0,0)
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
If go=-1 Then screen=13 : PlaySound sMenuBack
If go=1 
 PlaySound sMenuGo
 If foc=1 Then screen=7 ;project
 If foc=2 Then screen=5 ;scenes
 If foc=3 Then screen=25 ;bookings
 If foc=4 Then screen=4 ;crew
 If foc=5 Then screen=12 ;resources
 If foc=6 Then screen=14 ;database 
 If foc=8 Then negTopic=30 : negChar=fedOwner(gamStudio(slot)) : screen=24 ;retire?
 If foc=9 Then screen=13 ;save & exit
 ;proceeds
 If foc=7 
  screen=11
  If gamSchedule(slot,GetDate())=10 Then screen=29 ;awards
  If gamSchedule(slot,GetDate())=>11 And gamSchedule(slot,GetDate())=<20 Then screen=28 ;court case
 EndIf
EndIf
End Function

;------------------------------------------------------------------------
;//////////////////// 11. INTRODUCE NEW NIGHT ///////////////////////////
;------------------------------------------------------------------------
Function IntroduceWeek()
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
 DrawImage gLogo(1),400,270
 ;date
 SetFont font(1)
 DrawImage gMenu(1),x1,465
 Outline("New Week",x1,464,255,255,255,0,0,0)
 DrawImage gMenu(5),x2,465
 Outline(textWeek$(gamWeek(slot))+" of "+textMonth$(gamMonth(slot)),x2,464,0,0,0,255,255,255)
 ;cursor
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;box office releases
PlaySound sMenuGo
For project=1 To 10
 If projState(slot,project)=2 And projTicketTakings(slot,project)=0
  ShowMovie(project) 
  ReviewProject(project)
 EndIf
Next
Charts(1)
For project=1 To 10
 If projState(slot,project)=2 And projTicketSales(slot,project)>0 Then Finances(project,1)
Next
;DVD releases
;For project=1 To 10
 ;If projState(slot,project)=4 And projDvdTakings(slot,project)=0 Then ReviewProject(project)
;Next
Charts(2)
For project=1 To 10
 If projState(slot,project)=4 And projDvdSales(slot,project)>0 Then Finances(project,2)
Next
;budget & resources
Finances(gamProject(slot),4)
resources=0
For count=1 To 6
 If gamResource(slot,count)>0 Then resources=resources+1
Next
If gamStudio(slot)=4 Then resources=resources-3
If resources>0 Then Finances(gamProject(slot),5) 
;proceed to news
fed=1 : screen=10
End Function

;--------------------------------------------------------------
;/////////////////// NEW WEEK PROCESS /////////////////////////
;--------------------------------------------------------------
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
   If charStudio(char)=<5 And (CrewMember(char,0)=0 Or CrewMember(char,slot))
    charAge(char)=charAge(char)+1
   EndIf
  Next
  ResetSchedule(1,0)
 EndIf
 ;ADJUST CHARACTERISTICS
 For char=1 To no_chars
  ;status
  charOldVacant(char)=charVacant(char)
  If CrewMember(char,0)=0 Or CrewMember(char,slot) Then charVacant(char)=charVacant(char)-1
  If charVacant(char)<0 Or char=gamCrew(slot,1) Or CrewMember(char,0)=0 Then charVacant(char)=0
  If CrewMember(char,0)=0 Or CrewMember(char,slot) Then charContract(char)=charContract(char)-1
  If charStudio(char)=>5 And CrewMember(char,0)=0 Then charContract(char)=0
  If charContract(char)<0 Then charContract(char)=0
  charNegotiated(char,slot)=0
  ;spontaneous developments
  ResetOldValues(char)
  If CrewMember(char,0)=0 And charStudio(char)=<5
   ;popularity
   randy=Rnd(0,5) : level=Rnd(1,6)
   If charStudio(char)=5 And level>3 Then level=3 
   If randy=0 Then charPop(char)=charPop(char)+PursueValue(charPop(char),statLevel(level),1)
   ;reputation
   randy=Rnd(0,5) : level=Rnd(1,6)
   If charStudio(char)=5 And level>3 Then level=3 
   If randy=0 Then charRep(char)=charRep(char)+PursueValue(charRep(char),statLevel(level),1)
   ;attitude
   randy=Rnd(0,5) : level=Rnd(1,5)
   If randy=0 Then charAtt(char)=charAtt(char)+PursueValue(charAtt(char),statLevel(level),1)
   ;happiness
   randy=Rnd(0,5) : level=Rnd(1,5)
   If charStudio(char)=5 And level>3 Then level=3 
   If randy=0 Then charHap(char)=charHap(char)+PursueValue(charHap(char),statLevel(level),1)
   ;directing
   randy=Rnd(0,5) : level=Rnd(1,6)
   If randy=0 Then charDir(char)=charDir(char)+PursueValue(charDir(char),statLevel(level),1)
   ;writing
   randy=Rnd(0,5) : level=Rnd(1,6)
   If randy=0 Then charWri(char)=charWri(char)+PursueValue(charWri(char),statLevel(level),1)
   ;performing
   randy=Rnd(0,5) : level=Rnd(1,6)
   If charAge(char)=>optOldAge And level>3 Then level=3 
   If randy=0 Then charPer(char)=charPer(char)+PursueValue(charPer(char),statLevel(level),1)
   ;acting
   randy=Rnd(0,5) : level=Rnd(1,6)
   If charAge(char)=>optOldAge And level>3 Then level=3
   If randy=0 Then charAct(char)=charAct(char)+PursueValue(charAct(char),statLevel(level),1)
  EndIf
 Next
 ;MANAGE CHARTS
 For cyc=1 To 80
  ;wear down existing entries
  faller=7-chartDecline(slot,cyc)
  chartValue(slot,cyc)=chartValue(slot,cyc)-Rnd(faller,faller*2)
  If chartChar(slot,cyc)=0 Then chartValue(slot,cyc)=0
  ;replace redundant entries
  If chartValue(slot,cyc)=<10 And CrewMember(chartChar(slot,cyc),0)=0 
   Repeat
    newbie=Rnd(1,no_chars)
   Until CrewMember(newbie,0)=0 And charStudio(newbie)=<5
   chartTitle$(slot,cyc)=GetMovieTitle$()
   chartChar(slot,cyc)=newbie
   chartPop(slot,cyc)=charPop(newbie)
   chartValue(slot,cyc)=Rnd(0,100)
   chartDecline(slot,cyc)=Rnd(0,5)
   chartPos(slot,cyc)=0
  EndIf
  ;calculate sales
  worther=chartValue(slot,cyc)
  chartSales(slot,cyc)=(worther*(worther/2))*(worther/2)
  floater#=Float(chartPop(slot,cyc))/10
  If floater#<1.0 Then floater#=1.0
  result#=Float(chartSales(slot,cyc))*floater#
  chartSales(slot,cyc)=Int(result#)
  chartSales(slot,cyc)=chartSales(slot,cyc)*2 ;bolster sales
  If cyc>40 Then chartSales(slot,cyc)=chartSales(slot,cyc)/4 ;DVD reduction
  If charStudio(chartChar(slot,cyc))=5 Then chartSales(slot,cyc)=chartSales(slot,cyc)/4 ;indy reduction
 Next 
 ;bind to players
 For project=1 To 10
  If projState(slot,project)=2 Then projTicketSales(slot,project)=chartSales(slot,projChart(slot,project))
  If projState(slot,project)=4 Then projDvdSales(slot,project)=chartSales(slot,projChart(slot,project))
 Next
End Function

;----------------------------------------------------------------------
;////////////////////// 25. ARRANGE LOCATION //////////////////////////
;----------------------------------------------------------------------
Function BookLocation()
;get setting
fed=gamStudio(slot)
negChar=fedOwner(fed)
negSetting=1 : camFoc=2
Loader("Please Wait","Meeting "+charName$(negChar))
ChannelVolume chTheme,0.5
PrepareMeeting()
;reset data
negTim=0 : negStage=0 : negVerdict=0
negLocation=1 : negExtras=0
negChances=Rnd(2,5)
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
	If negStage=>4 And negTim>350 Then go=1
	
	;CONFIGURE CONTRACT
	If gotim>20 And keytim=0 And (negStage=1 Or negStage=3)
	 ;browse left
	 If MouseDown(2) And foc=<2 And negStage=1
	  If foc=1 Then negLocation=negLocation-1 : PlaySound sMenuBrowse : keytim=5
	  If foc=2 Then negExtras=negExtras-1 : PlaySound sMenuBrowse : keytim=8
	 EndIf
	 ;browse right
	 If MouseDown(1) And foc=<2 And negStage=1
	  If foc=1 Then negLocation=negLocation+1 : PlaySound sMenuBrowse : keytim=5
	  If foc=2 Then negExtras=negExtras+1 : PlaySound sMenuBrowse : keytim=8
	 EndIf
	 ;submit proposal
	 If MouseDown(1) And foc=3
	  PlaySound sMenuGo : keytim=10
	  If negStage=1 
	   negStage=2 : negTim=0 : foc=1 : negVerdict=0
       If GetSetPrice()>0 And GetSetPrice()>gamBank(slot) Then negVerdict=1 ;can't afford!
       If negVerdict=0
        checker=0
        For count=GetDate() To 48
         If gamSchedule(slot,count)=negLocation+20 Then checker=checker+1
        Next
        If checker=>3 Then negVerdict=2 ;too repetitive!
       EndIf
	  EndIf
	  If negStage=3 Then negStage=4 : negTim=0 ;withdrawal
	 EndIf
	 ;quit
	 If KeyDown(1) Or (MouseDown(1) And foc=4) 
	  PlaySound sMenuBack : keytim=10
	  If negStage=3 Then negStage=1 : negTim=10 Else negStage=5 : negTim=0
	 EndIf
	EndIf
	;check limits
	If negLocation<1 Then negLocation=no_sets
	If negLocation>no_sets Then negLocation=1 
	If negExtras<0 Then negExtras=1
	If negExtras>1 Then negExtras=0  
	
	;SPEAKING
	For cyc=1 To no_plays
	 FacialExpressions(cyc)
	Next
	
	;CAMERA
	Camera()
	
 UpdateWorld
 Next  
 RenderWorld 1

 ;DISPLAY
 DrawImage gLogo(2),400,65
 SetFont font(3)
 x=400 : y=520
 For cyc=1 To no_plays
  ;pEyes(cyc)=charEyes(pChar(cyc))
  pSpeaking(cyc)=0
 Next
 ;--------- INTRODUCTIONS -----------------
 If negStage=0
  ;logical
  If projState(slot,gamProject(slot))=<1
   If negTim>25 And negTim<325
    Speak(2,2)
    If gamStudio(slot)=5 Then namer$="school" Else namer$="studio"
    Outline("Hi, "+charName$(gamCrew(slot,1))+". I hear you need the "+namer$,x,y,50,50,50,250,250,250)
    Outline("to schedule a location for your latest project?",x,y+35,50,50,50,250,250,250)
   EndIf
   If negTim>350 And negTim<650 And negDate>0 And projState(slot,gamProject(slot))=<1
    Speak(2,2)
    Outline("You've got a window on the "+textWeek$(negWeek)+" of "+textMonth$(negMonth)+".",x,y,50,50,50,250,250,250)
    Outline("Which location would you like to use on that date?",x,y+35,50,50,50,250,250,250)
   EndIf
   If negTim>350 And negTim<650 And negDate=0 And projState(slot,gamProject(slot))=<1
    Speak(2,1)
    Outline("However, i think you've already got enough on your plate!",x,y,50,50,50,250,250,250)
    Outline("Let's just concentrate on your current schedule...",x,y+35,50,50,50,250,250,250)
   EndIf
  EndIf
  ;illogical
  If projState(slot,gamProject(slot))=>2
   If negTim>25 And negTim<325
    Speak(2,1)
    Outline(charName$(gamCrew(slot,1))+", the project you're working on has",x,y,50,50,50,250,250,250)
    Outline("already been released - so why are you requesting sets?!",x,y+35,50,50,50,250,250,250)
   EndIf
   If negTim>350 And negTim<650
    Speak(2,1)
    Outline("There are plenty of other projects striving to meet",x,y,50,50,50,250,250,250)
    Outline("deadlines, so please leave the filming to them...",x,y+35,50,50,50,250,250,250)
   EndIf
  EndIf
  ;universal ending
  If negTim>675 
   If negDate>0 And projState(slot,gamProject(slot))=1 Then negStage=1 : negTim=0 : keytim=10 Else go=1
  EndIf
 EndIf
 ;--------------- CONTRACT SETUP --------------------
 If negStage=1 Or negStage=3
  ;options
  SetFont font(1)
  x=400 : y=520
  If foc=<2 Then Speak(1,2)
  If foc=3 Then Speak(1,3)
  If foc=4 Then Speak(1,1)
  DrawOption(1,x,y,"Location",setName$(negLocation),1,2)
  DrawOption(2,x,y+35,"Extras",textExtras$(negExtras),1,2)
  If negStage=1 Then namer$=">>> PROPOSE >>>" Else namer$=">>> CONFIRM >>>"
  DrawOption(3,x+215,y+17,namer$,"",0,2)
  If negStage=1 Then namer$="<<< WITHDRAW <<<" Else namer$="<<< CANCEL <<<"
  DrawOption(4,x-215,y+17,namer$,"",0,2)
  ;icons
  DrawImage gSchedule(20+negLocation),x,y+17
  If negExtras>0 Then DrawImage gSchedule(3),x,y+17
  ;stat reminder
  DrawProfile(gamCrew(slot,1),-1,-1,1)
 EndIf
 ;------------------ VERDICTS --------------------------------
 If negStage=2 And negTim>5 Then camFoc=2 
 ;positive
 If negStage=2 And negVerdict=0 And GetSetPrice()=0 And gamStudio(slot)<>4
  If negTim>25 And negTim<325
   Speak(2,3)
   Outline("Well, it shouldn't be too hard to set that up!",x,y,0,50,0,150,250,150)
   Outline("Just confirm the details and it's done...",x,y+35,0,50,0,150,250,150)
  EndIf
  If negTim>350 Then negStage=3 : negTim=0 : keytim=10
 EndIf
 If negStage=2 And negVerdict=0 And GetSetPrice()=0 And gamStudio(slot)=4
  If negTim>25 And negTim<325
   Speak(2,3)
   Outline("Sets are free here at "+fedName$(gamStudio(slot))+", so that shouldn't",x,y,0,50,0,150,250,150)
   Outline("be too hard to arrange! Simply confirm your choice...",x,y+35,0,50,0,150,250,150)
  EndIf
  If negTim>350 Then negStage=3 : negTim=0 : keytim=10
 EndIf 
 If negStage=2 And negVerdict=0 And GetSetPrice()>0
  If negTim>25 And negTim<325
   Speak(2,2)
   If negExtras=0 Then Outline("Without extras, it would only cost $"+GetFigure$(GetSetPrice())+" to set that up?",x,y,0,50,0,150,250,150)
   If negExtras=1 Then Outline("With extras, it would cost about $"+GetFigure$(GetSetPrice())+" to set that up?",x,y,0,50,0,150,250,150)
   Outline("Just confirm the details and it's a done deal...",x,y+35,0,50,0,150,250,150)
  EndIf
  If negTim>350 Then negStage=3 : negTim=0 : keytim=10
 EndIf
 ;negative
 If negStage=2 And negVerdict=1
  If negTim>25 And negTim<325
   Speak(2,1)
   If negExtras=0 Then Outline("Even without extras, it would cost at least $"+GetFigure$(GetSetPrice()),x,y,50,0,0,250,150,150)
   If negExtras=1 Then Outline("With extras, it would end up costing around $"+GetFigure$(GetSetPrice()),x,y,50,0,0,250,150,150)
   Outline("to set that up - and i'm not sure you can afford it!",x,y+35,50,0,0,250,150,150)
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=10
 EndIf
 If negStage=2 And negVerdict=2
  If negTim>25 And negTim<325
   Speak(2,1)
   Outline("You've already scheduled plenty of dates at that location!",x,y,50,0,0,250,150,150)
   Outline("We need to keep it open for the studio's other projects...",x,y+35,50,0,0,250,150,150)
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=10
 EndIf
 ;----------------- ENDINGS -----------------------
 If negStage=>4 And negTim>5 Then camFoc=2
 If negStage=4 And negTim>25 And negTim<325
  Speak(2,3)
  If charged=0 
   If GetSetPrice()>0 Then PlaySound sCash Else PlaySound sPaper
   gamBank(slot)=gamBank(slot)-GetSetPrice()
   charged=1
  EndIf
  Outline("OK, i'll pencil that into your schedule right away!",x,y,50,50,50,250,250,250)
  Outline("Make sure you're ready by the "+textWeek$(negWeek)+" of "+textMonth$(negMonth)+"...",x,y+35,50,50,50,250,250,250)
 EndIf
 ;breakdown
 If negStage=5 And negTim>25 And negTim<325
  Speak(2,1)
  Outline("Alright, you obviously haven't thought this through.",x,y,50,0,0,250,150,150)
  Outline("Come back when you know what you want...",x,y+35,50,0,0,250,150,150)
 EndIf
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect 
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;restore sound
ChannelVolume chTheme,1.0
;free entities	
FreeEntity world
FreeEntity cam 
FreeEntity camPivot
FreeEntity dummy
FreeEntity light
For cyc=1 To no_plays
 FreeEntity p(cyc)
Next
;honour agreement
If negStage=4
 gamSchedule(slot,negDate)=negLocation+20
 gamExtras(slot,negDate)=negExtras
EndIf
screen=9
End Function

;----------------------------------------------------------------------
;//////////////////////// 26. ARRANGE MUSIC ///////////////////////////
;----------------------------------------------------------------------
Function BookMusic()
;get setting
fed=gamStudio(slot)
negChar=fedOwner(fed)
negSetting=4 : camFoc=2
Loader("Please Wait","Meeting "+charName$(negChar))
ChannelVolume chTheme,0.5
PrepareMeeting()
;reset data
negTim=0 : negStage=0
negVerdict=0 : negChances=3
negVariable=0 : oldMusic=negVariable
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
	If negStage=>4 And negTim>350 Then go=1
	
	;CONFIGURE CONTRACT
	If gotim>20 And keytim=0 And (negStage=1 Or negStage=3)
	 ;browse options
	 If foc=1 And negStage=1
	  If MouseDown(2) Then negVariable=negVariable-1 : PlaySound sMenuBrowse : keytim=10
	  If MouseDown(1) Then negVariable=negVariable+1 : PlaySound sMenuBrowse : keytim=10 
	 EndIf
	 ;submit proposal
	 If MouseDown(1) And foc=3
	  PlaySound sMenuGo : keytim=10
	  If negStage=1 
	   negStage=2 : negTim=0 : foc=1 : negVerdict=0
	   music=sceneMusic(slot,gamProject(slot),gamScene)
	   If negVerdict=0 And negVariable=music Then negVerdict=1 ;no difference!
       If negVerdict=0 And negVariable>0 And (gamBank(slot)<50000 Or (gamBank(slot)<100000 And music=0))
        negVerdict=2 ;can't afford!
	   EndIf
	  EndIf
	  If negStage=3 Then negStage=4 : negTim=0
	 EndIf
	 ;quit
	 If KeyDown(1) Or (MouseDown(1) And foc=4) 
	  PlaySound sMenuBack : negStage=5 : negTim=0
	 EndIf
	EndIf
	;check limits
	If negVariable<0 Then negVariable=10
	If negVariable>10 Then negVariable=0 
	
	;MANAGE MUSIC
	If negVariable<>oldMusic
	 If ChannelPlaying(chTheme) Then StopChannel chTheme
	 If negVariable>0
 	  LoopSound sMusic(negVariable)
 	  chTheme=PlaySound(sMusic(negVariable))
     Else
      LoopSound sTheme
 	  chTheme=PlaySound(sTheme)
	 EndIf
	 oldMusic=negVariable
	EndIf
	
	;SPEAKING
	For cyc=1 To no_plays
	 FacialExpressions(cyc)
	Next
	
	;CAMERA
	Camera()
	
 UpdateWorld
 Next  
 RenderWorld 1

 ;DISPLAY
 DrawImage gLogo(2),400,65
 SetFont font(3)
 x=400 : y=520
 For cyc=1 To no_plays
  ;pEyes(cyc)=charEyes(pChar(cyc))
  pSpeaking(cyc)=0
 Next
 ;--------- INTRODUCTIONS -----------------
 If negStage=0
  If negTim>25 And negTim<325
   Speak(2,2)
   Outline("Hi, "+charName$(gamCrew(slot,1))+". I understand you're looking",x,y,50,50,50,250,250,250)
   Outline("for some music for the "+textCount$(gamScene)+" scene of your project?",x,y+35,50,50,50,250,250,250)
  EndIf
  If negTim>350 And negTim<650
   Speak(2,3)
   Outline("We've got plenty to choose from at this very studio!",x,y,50,50,50,250,250,250)
   Outline("What kind of music did you have in mind?",x,y+35,50,50,50,250,250,250)
  EndIf
  If negTim>675 Then negStage=1 : negTim=0 : keytim=10
 EndIf
 ;--------------- CONTRACT SETUP --------------------
 If negStage=1 Or negStage=3
  ;options
  SetFont font(1)
  x=400 : y=520
  If foc=<2 Then Speak(1,2)
  If foc=3 Then Speak(1,3)
  If foc=4 Then Speak(1,1)
  DrawOption(1,x,y,"Soundtrack",textMusic$(negVariable),1,2)
  DrawOption(2,x,y+35,"Qualities","",1,2)
  If negStage=1 Then DrawOption(3,x+215,y+17,">>> REQUEST >>>","",0,2)
  If negStage=3 Then DrawOption(3,x+215,y+17,">>> CONFIRM >>>","",0,2)
  DrawOption(4,x-215,y+17,"<<< WITHDRAW <<<","",0,2)
  ;icons
  If negVariable=0 Then DrawImage gStars(1),x+62,y+33
  If negVariable=>1 And negVariable=<5 Then DrawImage gStars(5),x+62,y+33
  If negVariable=>6 And negVariable=<10 Then DrawImage gHearts(5),x+62,y+33
  ;stat reminder
  DrawProfile(gamCrew(slot,1),-1,-1,1)
 EndIf
 ;------------------ VERDICTS --------------------------------
 music=sceneMusic(slot,gamProject(slot),gamScene)
 If negStage=2 And negTim>5 Then camFoc=2 
 ;positive
 If negStage=2 And negVerdict=0 And negVariable=0
  If negTim>25 And negTim<325
   Speak(2,3)
   Outline("OK, it won't cost anything to dub the footage.",x,y,0,50,0,150,250,150)
   Outline("Are you sure you want to go ahead with it?",x,y+35,0,50,0,150,250,150)
  EndIf
  If negTim>350 Then negStage=3 : negTim=0 : keytim=10
 EndIf
 If negStage=2 And negVerdict=0 And negVariable>0
  If negTim>25 And negTim<325
   Speak(2,3)
   If music=0 Then Outline("Alright, it'll cost $100'000 to use that track?",x,y,0,50,0,150,250,150)
   If music>0 Then Outline("OK, it'll only cost $50'000 to make that switch.",x,y,0,50,0,150,250,150)
   Outline("Just confirm the details and it's a done deal...",x,y+35,0,50,0,150,250,150)
  EndIf
  If negTim>350 Then negStage=3 : negTim=0 : keytim=10
 EndIf
 ;negative
 If negStage=2 And negVerdict=1
  If negTim>25 And negTim<325
   Speak(2,1)
   Outline("I don't understand what you're getting at?",x,y,50,0,0,250,150,150)
   If negVariable=0 Then Outline("The scene doesn't have any music as it is!",x,y+35,50,0,0,250,150,150)
   If negVariable>0 Then Outline("You're already using that music in the scene!",x,y+35,50,0,0,250,150,150)
  EndIf
  If negTim>350 Then PushLuck(99) : negTim=10 : keytim=10
 EndIf
 If negStage=2 And negVerdict=2
  If negTim>25 And negTim<325
   Speak(2,1)
   Outline("Hey, i've seen your finances and i know damn well",x,y,50,0,0,250,150,150)
   Outline("that you can't afford to pay for that soundtrack!",x,y+35,50,0,0,250,150,150)
  EndIf
  If negTim>350 Then PushLuck(99) : negTim=10 : keytim=10
 EndIf
 ;----------------- ENDINGS -----------------------
 If negStage=>4 And negTim>5 Then camFoc=2
 If negStage=4 And negTim>25 And negTim<325
  Speak(2,3)
  If charged=0  
   If negVariable>0 And music=0 Then PlaySound sCash : gamBank(slot)=gamBank(slot)-100000
   If negVariable>0 And music>0 Then PlaySound sCash : gamBank(slot)=gamBank(slot)-50000
   charged=1
  EndIf
  Outline("OK, i'll get the technicians onto that right away.",x,y,50,50,50,250,250,250)
  Outline("I look forward to seeing the finished footage!",x,y+35,50,50,50,250,250,250)
 EndIf
 ;breakdown
 If negStage=5 And negTim>25 And negTim<325
  Speak(2,1)
  Outline("Alright, you obviously haven't thought this through.",x,y,50,0,0,250,150,150)
  Outline("Come back when you know what you want...",x,y+35,50,0,0,250,150,150)
 EndIf
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect 
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;restore sound
If negVariable>0 And ChannelPlaying(chTheme) 
 StopChannel chTheme
 LoopSound sTheme
 chTheme=PlaySound(sTheme)
EndIf
ChannelVolume chTheme,1.0
;free entities	
FreeEntity world
FreeEntity cam 
FreeEntity camPivot
FreeEntity dummy
FreeEntity light
For cyc=1 To no_plays
 FreeEntity p(cyc)
Next
;acknowledge changes
If negStage=4 Then sceneMusic(slot,gamProject(slot),gamScene)=negVariable
;proceed
screen=5
End Function

;/////////////////////////////////////////////////////////////////////////////////////
;------------------------------ RELATED FUNCTIONS ------------------------------------
;/////////////////////////////////////////////////////////////////////////////////////

;RESET CAREER SCHEDULE
Function ResetSchedule(start,task) ;0=total, 1=shows only
 ;cancel commitments
 For count=start To 48
  If gamSchedule(slot,count)=>20 Or task=0 
   gamSchedule(slot,count)=0
  EndIf
  gamExtras(slot,count)=0
 Next
 ;remove missions
 gamMission(slot)=0
End Function

;CALCULATE DATE FROM WEEK & MONTH
Function GetDate()
 value=((gamMonth(slot)-1)*4)+gamWeek(slot)
 If screen=0 Then value=0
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

;CALCULATE REAL DATE!
Function GetRealDate()
 gamWeek(slot)=1 : gamMonth(slot)=1
 weeker=Int(Left$(CurrentDate$(),2))
 If weeker=<7 Then gamWeek(slot)=1
 If weeker=>8 And weeker=<15 Then gamWeek(slot)=2
 If weeker=>16 And weeker=<23 Then gamWeek(slot)=3
 If weeker>23 Then gamWeek(slot)=4
 For count=1 To 12
  monther$=Mid$(CurrentDate$(),4,3)
  If monther$=Left$(textMonth$(count),3) Then gamMonth(slot)=count
 Next
 gamYear(slot)=Int(Right$(CurrentDate$(),4))
End Function

;CALCULATE SET PRICE
Function GetSetPrice()
 ;core price
 value=setPrice(negLocation)
 If gamStudio(slot)=4 Then value=0
 ;add extras?
 If negExtras>0
  extras=setPrice(negLocation)
  If extras<1000 Then extras=1000
  value=value+extras
 EndIf
 Return value
End Function