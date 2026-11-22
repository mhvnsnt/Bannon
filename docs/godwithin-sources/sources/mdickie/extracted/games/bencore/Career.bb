;//////////////////////////////////////////////////////////////////////////////
;--------------------------- BOOKING ENCORE: CAREER ---------------------------
;//////////////////////////////////////////////////////////////////////////////

;//////////////////////////////////////////////////////////////////////////////
;---------------------------- INITIATE CAREER ---------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function BeginCareer(char)
 ;status
 gamEarn(slot)=0
 gamBuild(slot)=0
 For count=2 To 15
  gamProd(slot,count)=1
 Next
 gamVariable(slot)=0
 gamOldVariable(slot)=0
 ;schedule
 GetRealDate()
 ResetSchedule(1,0)
 For count=1 To GetDate()
  gamSchedule(slot,count)=0
 Next
 gamSchedule(slot,GetDate())=1
 ;missions
 gamMission(slot)=0
 gamTarget(slot)=0
 gamDeadline(slot)=0
 gamComplete(slot)=0
 ;record
 gamExperience(slot)=0
 gamSegments(slot)=0
 For count=1 To 8
  gamMatchScore(slot,count)=0
  gamMatchHardcore(slot,count)=0
  gamMatchRating(slot,count)=0
  gamMatchContent(slot,count)=0
  gamMatchWinner(slot,count)=0
 Next  
 ;reset character
 charHealth(char)=100
 charInjured(char)=0
 charOldInjured(char)=0
 charVacant(char)=0
 charTrainCourse(char)=0
 charTrainLevel(char)=0
 ResetOldValues(char)
 ;remove past relationships
 For v=1 To no_chars
  If charRealFriend(v)=char Then charRealFriend(v)=0
  If charRealEnemy(v)=char Then charRealEnemy(v)=0
 Next
 ;prepare initial venue
 GenerateArena()
 gamArenaPreset(slot)=arenaPreset : gamArenaCrowd(slot)=arenaCrowd
 gamArenaAtmos(slot)=arenaAtmos : gamArenaLight(slot)=arenaLight
 gamArenaRopes(slot)=arenaRopes : gamArenaApron(slot)=arenaApron
 gamArenaCanvas(slot)=arenaCanvas : gamArenaMat(slot)=arenaMat
 gamAttendance(slot)=GetAttendance()
 ;reset promotion
 gamFed(slot)=fed
 If fed<>charFed(char)
  If fedSize(fed)=>optFedLim Then Trade(fedRoster(fed,fedSize(fed)),9)
  Trade(char,fed)
 EndIf
 fedPop(fed)=60
 fedBooker(fed)=char
End Function

;//////////////////////////////////////////////////////////////////////////////
;--------------------------- 21. SLOT SELECTION -------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function SelectSlot()
;frame rating
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
slot=1 : foc=slot : oldfoc=foc
keytim=10 : go=0 : gotim=0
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
	
	;timers
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PORTAL
    gotim=gotim+1
	If gotim>20 And keytim=0 
	 ;leave
	 If KeyDown(1) Then go=-1
	 ;proceed
	 If KeyDown(28) Or JoyDown(1) Or MouseDown(1) 
	  If foc=4 Then go=-1 Else go=1
	  If foc=2 And gamChar(slot)>0 And confirmer=0 Then go=0 : confirmer=1 : PlaySound sMenuGo : keytim=10
	 EndIf
	EndIf
	
	;CONFIGURATION
	If gotim>20 And keytim=0
	 ;browse slots
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=6
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=6
	 ;limits
	 If gamChar(slot)=0
	  If foc>4 Then foc=2
	  If foc<2 Then foc=4
	 EndIf
	 If gamChar(slot)>0
	  If foc>4 Then foc=1
	  If foc<1 Then foc=4
	 EndIf 
	 ;reset
	 If KeyDown(14)
	  PlaySound sSmashWire : keytim=10 
	  gamChar(slot)=0 : SaveProgress()
	 EndIf
	EndIf
	;reset confirmer
	If foc<>2 Or gamChar(slot)=0 Then confirmer=0
	
 UpdateWorld
 Next
 RenderWorld tween#

 ;DISPLAY
 TileImage gTile
 DrawImage gLogo(1),rX#(400),rY#(200)
 ;status
 SetFont font(1)
 If gamChar(slot)>0
  DrawOption(1,400,375,"CONTINUE CAREER","",0,0)
  If confirmer=1 Then namer$="ARE YOU SURE?" Else namer$="RETIRE CAREER"
  DrawOption(2,400,415,namer$,"",0,0)
  DrawImage gTape,rX#(400)-80,rY#(360)
  If gotim>5 Then DrawFedProfile(gamFed(slot),-1,355)
 EndIf
 ;options
 If gamChar(slot)=0 Then DrawOption(2,400,395,"START CAREER","",0,0)
 DrawOption(3,400,510,"HALL OF FAME","",0,0)
 DrawImage gBelt(0),rX#(400),rY#(510)-14
 DrawOption(4,400,550,"<<< EXIT <<<","",0,0)
 ;inst
 Outline("UP/DOWN=Highlight option, BACKSPACE=Erase career, ENTER=Proceed, ESC=Exit",rX#(400),rY#(580),0,0,0,85,85,85)
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
If go=-1 Then PlaySound sMenuBack Else PlaySound sMenuGo
If go=-1 Then screen=1
If go=1 
 If foc=1 Then fed=gamFed(slot) : screen=15
 If foc=2 And gamChar(slot)>0 Then fed=gamFed(slot) : screen=22
 If foc=2 And gamChar(slot)=0 Then fed=7 : screenAgenda=3 : screen=13
 If foc=3 Then screen=23
EndIf
End Function

;//////////////////////////////////////////////////////////////////////////////
;---------------------------- 15. CALENDAR HUB --------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function Calendar()
;identify fed
gamFed(slot)=charFed(gamChar(slot))
fed=gamFed(slot)
ConstructInterMatch()
;restore arena
arenaPreset=gamArenaPreset(slot) : arenaCrowd=gamArenaCrowd(slot)
arenaAtmos=gamArenaAtmos(slot) : arenaLight=gamArenaLight(slot)
arenaRopes=gamArenaRopes(slot) : arenaApron=gamArenaApron(slot)
arenaCanvas=gamArenaCanvas(slot) : arenaMat=gamArenaMat(slot)
If optAtmos=0 Then arenaAtmos=0
;frame rating
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
scroller=700-(gamMonth(slot)*230)
foc=1 : oldfoc=foc : screenAgenda=0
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
	
	;timers
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PORTAL
    gotim=gotim+1
	If gotim>20 And keytim=0
	 ;leave
	 If KeyDown(1) Then go=-1
	 ;proceed
	 If KeyDown(28) Or JoyDown(1) Or (MouseDown(1) And MouseY()>rY#(250) And foc<>99) 
	  If foc=10 Then go=-1 Else go=1
	 EndIf
	 ;block matches
	 If go=1 And foc=1
	  If gamSegments(slot)=>optSegmentLim Or gamSchedule(slot,GetDate())=<0 Or gamSchedule(slot,GetDate())=>5
	   go=0
	   If keytim=0 Then PlaySound sVoid : keytim=10
	  EndIf
	 EndIf
	EndIf
	
	;CONFIGURATION
	If gotim>20 And keytim=0
	 If KeyDown(200) Or JoyYDir()=-1
	  If foc<>1 And foc<>5 Then foc=foc-1 : keytim=6
	 EndIf
	 If KeyDown(208) Or JoyYDir()=1 
	  keytim=6
	  If foc=4 Then foc=9 Else foc=foc+1
	 EndIf
	 If KeyDown(203) Or JoyXDir()=-1
	  If foc=>5 And foc=<8 Then foc=foc-4 : keytim=6
	 EndIf
	 If KeyDown(205) Or JoyXDir()=1
	  If foc=>1 And foc=<4 Then foc=foc+4 : keytim=6
	 EndIf
	EndIf
	If foc<1 Then foc=1
	If foc>10 Then foc=10
	;prepare to examine schedule
	If oldfoc=99 Then foc=1
	If MouseY()>rY#(135) And MouseY()<rY#(235) 
	 If MouseDown(1) Then foc=99
	 If foc=99 And oldfoc<>99 Then void=MouseXSpeed()
	EndIf
	If MouseDown(1) And oldfoc=99 Then foc=99   
	
	;SCROLLING
	;browse with keys
	If foc=>9 And foc=<10
	 If KeyDown(203) Or JoyXDir()=-1 Then scroller=scroller+15 : scrollTim=50
	 If KeyDown(205) Or JoyXDir()=1 Then scroller=scroller-15 : scrollTim=50
	EndIf
	;browse with mouse
	If foc=99 And MouseDown(1) Then scroller=scroller+MouseXSpeed() : scrollTim=50
	;auto scrolling
	scrollTim=scrollTim-1
	If scrollTim<1 Then scrollTim=0
	If scrollTim=0 
	 scrollT=rX#(470)-(gamMonth(slot)*230) 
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
 DrawImage gFed(fed),rX#(400),rY#(65)
 DrawFedProfile(fed,-1,-1)
 ;DATE LINE
 SetFont font(1)
 x=0 : y=rY#(184)
 plotOldX=0 : plotOldY=0
 dater=0 : monther=1
 For cyc=1 To 48
  dater=dater+1
  If dater>4 Then dater=1 : monther=monther+1
  If dater=1 Then x=x+80 Else x=x+50
  ;highlighter
  If cyc=GetDate()
   DrawImage gDate(11),x+scroller,y
   DrawImageRect charPhoto(gamChar(slot)),x+scroller,y-15,0,0,70,55
  EndIf
  ;schedule icons
  If gamSchedule(slot,cyc)=-1 Then DrawImage gInjury,x+scroller,y ;injured
  If gamSchedule(slot,cyc)=>0 And gamSchedule(slot,cyc)=<6 Then DrawImage gDate(gamSchedule(slot,cyc)),x+scroller,y ;event
  ;history
  If cyc<GetDate() 
   DrawImage gDate(10),x+scroller,y 
   If gamResult(slot,cyc)>0 And gamSchedule(slot,cyc)=>1 And gamSchedule(slot,cyc)=<4 
    If gamResult(slot,cyc)=<1 Then plotY=y+17 : Color 200,15,250
    If gamResult(slot,cyc)=2 Then plotY=y+11 : Color 250,15,55
    If gamResult(slot,cyc)=3 Then plotY=y+5 : Color 250,100,10
    If gamResult(slot,cyc)=4 Then plotY=y-6 : Color 250,150,10
    If gamResult(slot,cyc)=5 Then plotY=y-15 : Color 250,190,10
    If plotOldX>0 And plotOldY>0 Then Line plotOldX,plotOldY,x+scroller,plotY
    plotOldX=x+scroller : plotOldY=plotY
    DrawImage gResult(gamResult(slot,cyc)),x+scroller,y
   EndIf
  EndIf
  ;month boxes
  If dater=1 
   If gamMonth(slot)=monther
    DrawImage gMenu(5),(x+75)+scroller,y+46
    Outline(textMonth$(monther),(x+75)+scroller,y+45,190,190,190,75,75,75)
    Outline(textWeek$(gamWeek(slot))+" of "+textMonth$(gamMonth(slot))+" "+gamYear(slot),(x+75)+scroller,y+70,70,60,50,255,240,220)
   Else
    DrawImage gMenu(6),(x+75)+scroller,y+46
    Outline(textMonth$(monther),(x+75)+scroller,y+45,120,120,120,0,0,0)
   EndIf
  EndIf
  ;mission reminder
  If gamMission(slot)>0 And cyc=gamDeadline(slot) Then DrawImage charPhoto(205),x+scroller,y-15 ;deadline
 Next 
 ;city reference
 ;y=290 
 ;SetFont font(0)
 ;If gamSchedule(slot,GetDate())=>1 And gamSchedule(slot,GetDate())=<5
  ;Outline("Live From "+textCity$(fed,arenaPreset)+":",rX#(400),rY#(y-15),50,0,0,200,0,0)
 ;EndIf
 ;event summary
 y=290
 SetFont font(2)
 If gamSchedule(slot,GetDate())=0 Then namer$="Empty" 
 If gamSchedule(slot,GetDate())=1 Then namer$="TV Taping"
 If gamSchedule(slot,GetDate())=2 Then namer$="Pay-Per-View Show"
 If gamSchedule(slot,GetDate())=3 Then namer$="Memorial Show"
 If gamSchedule(slot,GetDate())=4 Then namer$="Charity Event"
 If gamSchedule(slot,GetDate())=5 Then namer$="Inter-Promotional Contest"
 If gamSchedule(slot,GetDate())=6 Then namer$="Court Case"
 Outline(namer$,rX#(400),rY#(y),50,0,0,200,0,0)
 ;additonal info
 SetFont font(1) 
 If gamSchedule(slot,GetDate())=0 Then namer$="No segments required..."
 If gamSchedule(slot,GetDate())=>1 And gamSchedule(slot,GetDate())=<4
  namer$=gamSegments(slot)+"/"+optSegmentLim+" segments delivered..."
  If gamSegments(slot)=>optSegmentLim Then namer$="No segments remaining!"
 EndIf
 If gamSchedule(slot,GetDate())=5 Then namer$=fedName$(fed)+" Vs "+fedName$(gamInterProm(slot,GetDate())) 
 If gamSchedule(slot,GetDate())=6 Then namer$=charName$(gamCourtChar(slot,GetDate()))+" Vs "+charName$(gamChar(slot)) 
 Outline(namer$,rX#(400),rY#(y+20),30,30,30,150,150,150)
 ;options
 SetFont font(1)
 x=GraphicsWidth()/2 : y=355
 StaticOption(1,x-100,rY#(y),"BOOK MATCH","",0,0)
 StaticOption(2,x-100,rY#(y+35),"EDIT ROSTER","",0,0)
 StaticOption(3,x-100,rY#(y+70),"TRAINING","",0,0)
 StaticOption(4,x-100,rY#(y+105),"PRODUCTION","",0,0)
 StaticOption(5,x+100,rY#(y),"STUDY ROSTERS","",0,0)
 StaticOption(6,x+100,rY#(y+35),"STUDY DATABASE","",0,0)
 StaticOption(7,x+100,rY#(y+70),"BUY TALENT","",0,0)
 StaticOption(8,x+100,rY#(y+105),"SELL TALENT","",0,0)
 namer$=">>> END NIGHT >>>"
 If gamSchedule(slot,GetDate())=5 And gamSegments(slot)=0 Then namer$=">>> ROUND ONE >>>"
 If gamSchedule(slot,GetDate())=5 And gamSegments(slot)=1 Then namer$=">>> ROUND TWO >>>"
 If gamSchedule(slot,GetDate())=5 And gamSegments(slot)=2 Then namer$=">>> ROUND THREE >>>"
 If gamSchedule(slot,GetDate())=6 Then namer$=">> ATTEND HEARING >>"
 DrawOption(9,400,510,namer$,"",0,0)
 DrawOption(10,400,550,"<<< SAVE & EXIT <<<","",0,0) 
 ;inst
 SetFont font(1)
 Outline("CURSORS=Highlight option, SPACE=Preview ratings, ENTER=Proceed, ESC=Quit",rX#(400),rY#(580),0,0,0,85,85,85)
 ;preview ratings
 If KeyDown(57) Or JoyDown(2) Or MouseDown(2)
  If gamSegments(slot)>0 Then ShowRatings(rX#(400),rY#(445),0)
 EndIf
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
If go=-1 Then PlaySound sMenuBack Else PlaySound sMenuGo
If go=-1 Then screen=21
If go=1
 If foc=1 ;arrange match
  matchPreset=2 : LoadMatch(2) : AddGimmick(0)
  screenAgenda=1 : screen=10 
 EndIf
 If foc=2 Then screenAgenda=0 : screen=13 ;edit
 If foc=3 Then screenAgenda=4 : screen=13 ;training
 If foc=4 Then screen=26 ;production
 If foc=5 Then screenAgenda=2 : screen=14 ;study rosters
 If foc=6 Then screen=20 ;database
 If foc=7 Then screenAgenda=5 : screen=14 ;buy
 If foc=8 Then screenAgenda=6 : screen=13 ;sell
 If foc=9
  If gamSchedule(slot,GetDate())=<0 Or gamSchedule(slot,GetDate())=5 Then screen=19 ;end to finances
  If gamSchedule(slot,GetDate())=>1 And gamSchedule(slot,GetDate())=<4 Then screen=24 ;end to review
  If gamSchedule(slot,GetDate())=6 Then screen=58 ;proceed to court case
 EndIf
EndIf
;detour to interpromotional
If go=1 And foc=9 And gamSchedule(slot,GetDate())=5 And gamSegments(slot)=<2
 ConstructInterMatch()
 screenAgenda=1 : screen=50
EndIf
End Function

;/////////////////////////////////////////////////////////////////////////////////////
;------------------------------ 26. PRODUCTION ------------------------------------
;/////////////////////////////////////////////////////////////////////////////////////
Function Production()
;calculate policy costs
prodCost(2)=fedSize(fed)*100
prodCost(3)=fedSize(fed)*100
prodCost(4)=fedSize(fed)*100
;frame rating
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
If gamBuild(slot)<1 Then gamBuild(slot)=1
foc=gamBuild(slot) : oldfoc=foc
keytim=10 : go=0 : gotim=0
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
	
	;timers
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PORTAL
    gotim=gotim+1
	If gotim>20 And keytim=0
	 If KeyDown(1) Then go=-1
	 If KeyDown(28) Or JoyDown(1) Or MouseDown(1) 
	  If foc=0 Then go=-1
	 EndIf
	EndIf
	
	;CONFIGURE
	If gotim>20 And keytim=0
	 ;browse options
	 If (KeyDown(203) Or JoyXDir()=-1) And FocComplies(1,5,3) Then foc=foc-1 : keytim=6 
	 If (KeyDown(205) Or JoyXDir()=1) And FocComplies(2,5,3) Then foc=foc+1 : keytim=6 
	 If (KeyDown(200) Or JoyYDir()=-1) And FocComplies(3,5,3) Then foc=foc-5 : keytim=6 
	 If (KeyDown(208) Or JoyYDir()=1) And FocComplies(4,5,3) Then foc=foc+5 : keytim=6 
     If foc<0 Then foc=15	
     If foc>15 Then foc=0
     ;trigger work
     If KeyDown(28) Or JoyDown(1) Or MouseDown(1) 
	  If foc>0 And foc<>gamBuild(slot) And gamProd(slot,foc)=0 
	   If gamVariable(slot)<>1 Then gamBuild(slot)=foc : PlaySound sProduce : keytim=10
	   If gamVariable(slot)=1 Then PlaySound sVoid : keytim=10 
	  EndIf
	 EndIf
     ;reset
     If KeyDown(14) And foc>1 And gamProd(slot,foc)>0
      PlaySound sSmashWire : keytim=10
      gamProd(slot,foc)=0
     EndIf 
     ;activate cheat!
     If KeyDown(29) And KeyDown(25) And foc>1 And gamProd(slot,foc)=0
      PlaySound sProduce : keytim=10
      gamProd(slot,foc)=1
	 EndIf
	EndIf 
	
 UpdateWorld
 Next
 RenderWorld tween#

 ;DISPLAY
 TileImage gTile
 DrawImage gFed(fed),rX#(400),rY#(65)
 DrawFedProfile(fed,-1,-1)
 ;boxes
 x=100 : y=175
 For cyc=1 To 15
  SetFont font(1)
  Color 0,0,0
  Rect rX#(x)-53,rY#(y)-33,106,66,0
  Rect rX#(x)-55,rY#(y)-35,110,70,0 
  If cyc>1 And gamProd(slot,cyc)=0 Then Color 130,0,0 : Rect rX#(x)-54,rY#(y)-34,108,68,0
  If cyc>1 And gamProd(slot,cyc)>0 Then Color 0,130,0 : Rect rX#(x)-54,rY#(y)-34,108,68,0
  DrawImage gProd(cyc),rX#(x),rY#(y) 
  If cyc>1 And gamProd(slot,cyc)=0 Then DrawImage gProd(0),rX#(x),rY#(y) 
  StaticOption(cyc,rX#(x),rY#(y)+44,prodName$(cyc),"",0,2)
  If cyc=>2 
   namerA$="$"+GetFigure$(prodCost(cyc)) : namerB$="per week"
   If cyc=2 Then namerA$="$100 per" : namerB$="employee"
   If cyc=3 Then namerA$="$100 per" : namerB$="employee"
   If cyc=4 Then namerA$="$100 per" : namerB$="employee"
   SetFont font(0)
   If foc=cyc Then r=250 : g=200 : b=100 Else r=170 : g=130 : b=60
   Outline(namerA$+" "+namerB$,rX#(x),rY#(y)+57,0,0,0,r,g,b)
   ;Outline(namerA$,rX#(x),rY#(y)-8,0,0,0,r,g,b)
   ;Outline(namerB$,rX#(x),rY#(y)+8,0,0,0,r,g,b)
  EndIf
  If cyc=gamBuild(slot)
   SetFont font(1)
   If cyc=>2 Then Outline("WORKING",rX#(x),rY#(y),0,0,0,100,200,100)
   DrawImage gCrew,rX#(x),rY#(y)+4
  EndIf
  If MouseX()>rX#(x)-60 And MouseX()<rX#(x)+60 And MouseY()=>rY#(y)-31 And MouseY()<rY#(y)+31 Then foc=cyc
  x=x+150
  If x>700 Then y=y+125 : x=100
 Next
 ;explanation
 SetFont font(1) 
 If foc=>1 Then Outline(Upper$(prodName$(foc))+": "+prodDesc$(foc),rX#(400),rY#(507),100,0,0,200,180,180)
 ;proceed
 DrawOption(0,400,550,"<<< EXIT <<<","",0,0)
 ;inst
 Outline("CURSORS=Highlight option, BACKSPACE=Terminate, ENTER=Produce, ESC=Exit",rX#(400),rY#(580),0,0,0,85,85,85)
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect 
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
If go=1 Then PlaySound sMenuGo Else PlaySound sMenuBack
screen=15
End Function

;/////////////////////////////////////////////////////////////////////////////////////
;------------------------------ RELATED FUNCTIONS ------------------------------------
;/////////////////////////////////////////////////////////////////////////////////////

;IDENTIFY CAREER CHARACTERS
Function CharBusy(char)
 value=0
 For count=1 To 3
  If char=gamChar(count) Then value=count
 Next
 Return value
End Function

;CALCULATE DATE FROM WEEK & MONTH
Function GetDate()
 value=0
 If gamWeek(slot)>0 And gamMonth(slot)>0
  value=((gamMonth(slot)-1)*4)+gamWeek(slot)
 EndIf
 Return value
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

;RESET CAREER SCHEDULE
Function ResetSchedule(start,task) ;0=total, 1=shows only
 For count=start To 48
  ;reset contents
  If gamSchedule(slot,count)=<5 Or task=0 
   gamSchedule(slot,count)=0
   gamInterProm(slot,count)=0
   gamResult(slot,count)=0
   gamCourtChar(slot,count)=0
   gamCourtTopic(slot,count)=0
  EndIf
  ;TV schedule
  gamSchedule(slot,count)=1
  For month=1 To 12
   If count=month*4 Then gamSchedule(slot,count)=2
  Next
 Next
 ;remove missions
 gamMission(slot)=0
End Function

;HOLDING ANY TITLES?
Function TitleHolder(char,title) ;0=return most prestigious, 1=find world, 2=find inter, 3=find tags 
 value=0
 ;find matches
 If title=1 And fedChampWorld(charFed(char))=char Then value=1
 If title=2 And fedChampInter(charFed(char))=char Then value=1
 If title=3 
  If fedChampTag(charFed(char),1)=char Or fedChampTag(charFed(char),2)=char Then value=1
 EndIf
 ;return most prestigious
 If title=0
  If fedChampTag(charFed(char),1)=char Or fedChampTag(charFed(char),2)=char Then value=3
  If fedChampInter(charFed(char))=char Then value=2
  If fedChampWorld(charFed(char))=char Then value=1
 EndIf
 Return value
End Function

;LOAD MATCH PROPERTIES
Function LoadMatch(match)
 ;backstage brawl
 If match=0
  no_wrestlers=2 : no_refs=0 : matchType=5 : matchRules=0 : matchTeams=0
  matchPins=0 : matchSubs=0 : matchKOs=1 : matchBlood=0 : matchOTT=0
  matchTimeLim=0 : matchOfficial=0
 EndIf
 ;confrontation
 If match=1
  no_wrestlers=2 : no_refs=0 : matchType=0 : matchRules=0 : matchTeams=0
  matchPins=0 : matchSubs=0 : matchKOs=0 : matchBlood=0 : matchOTT=0
  matchTimeLim=1 : matchOfficial=1
 EndIf
 ;normal
 If match=2
  no_wrestlers=2 : no_refs=1 : matchType=1 : matchRules=2 : matchTeams=0
  matchPins=1 : matchSubs=1 : matchKOs=0 : matchBlood=0 : matchOTT=0
  matchTimeLim=10 : matchOfficial=1
 EndIf
 ;best of three
 If match=3
  no_wrestlers=2 : no_refs=1 : matchType=2 : matchRules=2 : matchTeams=0
  matchPins=1 : matchSubs=1 : matchKOs=0 : matchBlood=0 : matchOTT=0
  matchTimeLim=15 : matchOfficial=1
 EndIf
 ;iron man
 If match=4
  no_wrestlers=2 : no_refs=1 : matchType=3 : matchRules=2 : matchTeams=0
  matchPins=1 : matchSubs=1 : matchKOs=0 : matchBlood=0 : matchOTT=0
  matchTimeLim=10 : matchOfficial=1
 EndIf
 ;24/7 challenge
 If match=5
  no_wrestlers=2 : no_refs=1 : matchType=4 : matchRules=2 : matchTeams=0
  matchPins=1 : matchSubs=1 : matchKOs=0 : matchBlood=0 : matchOTT=0
  matchTimeLim=10 : matchOfficial=1
 EndIf
 ;submission
 If match=6
  no_wrestlers=2 : no_refs=1 : matchType=1 : matchRules=2 : matchTeams=0
  matchPins=0 : matchSubs=1 : matchKOs=0 : matchBlood=0 : matchOTT=0
  matchTimeLim=10 : matchOfficial=1
 EndIf
 ;shoot fight
 If match=7
  no_wrestlers=2 : no_refs=1 : matchType=5 : matchRules=2 : matchTeams=0
  matchPins=0 : matchSubs=0 : matchKOs=1 : matchBlood=0 : matchOTT=0
  matchTimeLim=10 : matchOfficial=1
 EndIf 
 ;last man standing
 If match=8
  no_wrestlers=2 : no_refs=1 : matchType=5 : matchRules=0 : matchTeams=0
  matchPins=0 : matchSubs=0 : matchKOs=1 : matchBlood=0 : matchOTT=0
  matchTimeLim=0 : matchOfficial=1
 EndIf
 ;first blood
 If match=9
  no_wrestlers=2 : no_refs=1 : matchType=5 : matchRules=0 : matchTeams=0
  matchPins=0 : matchSubs=0 : matchKOs=0 : matchBlood=1 : matchOTT=0
  matchTimeLim=0 : matchOfficial=1
 EndIf
 ;triple threat
 If match=10
  no_wrestlers=3 : no_refs=1 : matchType=1 : matchRules=2 : matchTeams=0
  matchPins=1 : matchSubs=1 : matchKOs=0 : matchBlood=0 : matchOTT=0
  matchTimeLim=10 : matchOfficial=1
 EndIf
 ;handicap
 If match=11
  no_wrestlers=3 : no_refs=1 : matchType=1 : matchRules=2 : matchTeams=1
  matchPins=1 : matchSubs=1 : matchKOs=0 : matchBlood=0 : matchOTT=0
  matchTimeLim=10 : matchOfficial=1
 EndIf
 ;tag team
 If match=12
  no_wrestlers=4 : no_refs=1 : matchType=1 : matchRules=2 : matchTeams=2
  matchPins=1 : matchSubs=1 : matchKOs=0 : matchBlood=0 : matchOTT=0
  matchTimeLim=15 : matchOfficial=1
 EndIf
 ;team battle
 If match=13
  no_wrestlers=4 : no_refs=1 : matchType=5 : matchRules=2 : matchTeams=1
  matchPins=1 : matchSubs=1 : matchKOs=0 : matchBlood=0 : matchOTT=0
  matchTimeLim=0 : matchOfficial=1
 EndIf
 ;royal brawl
 If match=14
  no_wrestlers=4 : no_refs=1 : matchType=5 : matchRules=2 : matchTeams=0
  matchPins=1 : matchSubs=1 : matchKOs=0 : matchBlood=0 : matchOTT=0
  matchTimeLim=0 : matchOfficial=1
 EndIf
 ;battle royal
 If match=15
  no_wrestlers=4 : no_refs=0 : matchType=5 : matchRules=0 : matchTeams=0
  matchPins=0 : matchSubs=0 : matchKOs=0 : matchBlood=0 : matchOTT=1
  matchTimeLim=0 : matchOfficial=1
 EndIf
 ;timed battle royal
 If match=16
  no_wrestlers=10 : no_refs=0 : matchType=5 : matchRules=0 : matchTeams=-1
  matchPins=0 : matchSubs=0 : matchKOs=0 : matchBlood=0 : matchOTT=1
  matchTimeLim=0 : matchOfficial=1
 EndIf
 ;cage escape
 If match=17
  no_wrestlers=2 : no_refs=0 : matchType=5 : matchRules=0 : matchTeams=0
  matchPins=0 : matchSubs=0 : matchKOs=0 : matchBlood=0 : matchOTT=1
  matchTimeLim=0 : matchOfficial=1
 EndIf
 ;time limit filter
 If matchTimeLim>0 And optHealth=2 Then matchTimeLim=matchTimeLim+5
 ;reputation filter
 ;If game=1 
  ;If fedRep(fed)<60 And matchRules>1 Then matchRules=1
 ;EndIf
 ;referee filter
 If optRef=0 Then no_refs=0
 If optRef=1 And no_wrestlers=>4 Then no_refs=0
End Function

;ADD GIMMICK TO CAREER MATCH
Function AddGimmick(gimmick)
 ;reset by default
 matchCage=0 : matchRopes=0 : matchBlastTim=0
 no_items=15 : itemSelection=1 : itemLayout=1 
 no_weaps=15 : weapSelection=1 : weapLayout=1 
 matchChamps=1 : matchPromo=0 : promoFoc=0
End Function

;CONSTRUCT INTER-PROMOTIONAL MATCH
Function ConstructInterMatch()
 ;reset cast
 For cyc=1 To optPlayLim
  pChar(cyc)=0
  pControl(cyc)=0
 Next
 ;reset match
 matchPreset=2 : LoadMatch(matchPreset)
 AddGimmick(0) : matchChamps=0
 rival=gamInterProm(slot,GetDate())
 ;1. inter match
 If gamSegments(slot)=0 
  no_wrestlers=2 : matchTeams=0 : matchPromo=12
  pChar(1)=fedChampInter(fed) : pChar(2)=fedChampInter(rival)
 EndIf
 ;2. tag match
 If gamSegments(slot)=1
  no_wrestlers=4 : matchTeams=2 : matchPromo=53
  matchTimeLim=matchTimeLim+5
  pChar(1)=fedChampTag(fed,1) : pChar(2)=fedChampTag(fed,2)
  pChar(3)=fedChampTag(rival,1) : pChar(4)=fedChampTag(rival,2)
 EndIf
 ;3. world match
 If gamSegments(slot)=2 
  no_wrestlers=2 : matchTeams=0 : matchPromo=12
  pChar(1)=fedChampWorld(fed) : pChar(2)=fedChampWorld(rival)
 EndIf
 ;4. 4-man war
 If gamSegments(slot)=3 
  no_wrestlers=8 : matchTeams=2 : matchType=5 : matchPromo=53
  matchTimeLim=matchTimeLim+10
  If optRef=<1 Then no_refs=0
  pChar(1)=fedChampWorld(fed) : pChar(2)=fedChampInter(fed)
  pChar(3)=fedChampTag(fed,1) : pChar(4)=fedChampTag(fed,2)
  pChar(5)=fedChampWorld(rival) : pChar(6)=fedChampInter(rival)
  pChar(7)=fedChampTag(rival,1) : pChar(8)=fedChampTag(rival,2)
 EndIf
 ;fill in gaps
 For count=1 To no_wrestlers
  If pChar(count)=0
   If count=<no_wrestlers/2 Then newbie=fedRoster(fed,Rnd(1,fedSize(fed)))
   If count>no_wrestlers/2 Then newbie=fedRoster(rival,Rnd(1,fedSize(rival)))
   pChar(count)=newbie
  EndIf
 Next
 ;assign referee
 If no_refs>0
  Repeat
   newbie=Rnd(1,no_chars)
  Until charFed(newbie)<>fed And charFed(newbie)<>rival And charFed(newbie)=<6
  pChar(no_wrestlers+1)=newbie
 EndIf
 no_plays=no_wrestlers+no_refs
End Function

;CONSTRUCT CONFRONTATION
Function ConstructConfrontation(angle) ;50=initiation, 51=sacked, 52=congratulated
 ;reset control
 For cyc=1 To optPlayLim
  pChar(cyc)=0
  pControl(cyc)=0
 Next
 pControl(1)=3
 ;load setting
 matchPreset=1 : LoadMatch(matchPreset)
 AddGimmick(0) : matchTimeLim=1 : matchPromo=angle
 no_wrestlers=2 : no_plays=2 : matchChamps=0
 If angle=50 Then pChar(1)=gamChar(slot) : pChar(2)=fedBooker(fed)
 If angle=51 Or angle=52 Then pChar(1)=gamChar(slot) : pChar(2)=205
End Function

;GENERATE ARENA
Function GenerateArena()
 ;venue
 arenaPreset=Rnd(1,9)
 If gamSchedule(slot,GetDate())=>2 Then arenaPreset=Rnd(10,no_arenas-2)
 randy=Rnd(0,30)
 If gamSchedule(slot,GetDate())=>2 Then randy=Rnd(0,15)
 If randy=0 Then arenaPreset=10
 If randy=1 Then arenaPreset=13
 If randy=2 Then arenaPreset=14 
 If fed=7 Then arenaPreset=1
 ;atmosphere
 arenaAtmos=Rnd(0,9) 
 If arenaPreset=1 Then arenaAtmos=3
 If arenaPreset=>15 Then arenaAtmos=4
 If optAtmos=0 Then arenaAtmos=0
 arenaLight=0
 ;apron
 arenaApron=0
 If gamSchedule(slot,GetDate())=>1 And gamSchedule(slot,GetDate())=<5 Then arenaApron=gamSchedule(slot,GetDate())
 ;canvas
 arenaCanvas=Rnd(1,4)
 If gamSchedule(slot,GetDate())=>3 And gamSchedule(slot,GetDate())=<5 Then arenaCanvas=5
 ;ropes
 If fed=1
  randy=Rnd(0,3)
  If randy=<1 Then arenaRopes=1 
  If randy=2 Then arenaRopes=6
  If randy=3 Then arenaRopes=8
 EndIf
 If fed=2
  randy=Rnd(1,2)
  If randy=1 Then arenaRopes=1 
  If randy=2 Then arenaRopes=Rnd(6,8)
 EndIf
 If fed=3
  randy=Rnd(1,2)
  If randy=1 Then arenaRopes=2 
  If randy=2 Then arenaRopes=Rnd(8,9)
 EndIf
 If fed=4
  randy=Rnd(1,2)
  If randy=1 Then arenaRopes=3 
  If randy=2 Then arenaRopes=Rnd(8,9)
 EndIf
 If fed=5
  randy=Rnd(1,2)
  If randy=1 Then arenaRopes=4 
  If randy=2 Then arenaRopes=Rnd(8,9)
 EndIf
 If fed=6
  randy=Rnd(0,5)
  If randy=<2 Then arenaRopes=5
  If randy=3 Then arenaRopes=3
  If randy=4 Then arenaRopes=6
  If randy=5 Then arenaRopes=Rnd(8,9)
 EndIf
 If fed=>7 Then arenaRopes=Rnd(8,9)
 If gamSchedule(slot,GetDate())=>3 And gamSchedule(slot,GetDate())=<5 Then arenaRopes=1
 ;matting
 randy=Rnd(0,5)
 If randy=0 Then arenaMat=0
 If randy=>1 And randy=<2 Then arenaMat=1
 If randy=3 Then arenaMat=2
 If randy=>4 And randy=<5 Then arenaMat=3
End Function

;GET ATTENDANCE
Function GetAttendance()
 value=0
 ;get fed popularity factor
 popper=fedPop(fed)-40
 If popper<5 Then popper=5
 popper=popper*2
 ;get roster popularity factor
 champer=0
 If fedChampWorld(fed)>0 Then champer=charPop(fedChampWorld(fed))-30
 If champer<fedPop(fed)/2 Then champer=fedPop(fed)/2
 ;combine
 factor=popper*champer
 range1=factor-(factor/4)
 range2=factor+(factor/4)
 value=Rnd(range1,range2)
 ;special night bonus
 If gamSchedule(slot,GetDate())=>2 Then value=value*2
 ;limits
 If arenaPreset=>1 And arenaPreset=<9 And value>6000 Then value=6000
 If value>20000 Then value=20000
 ;force no crowd
 If fed=gamFed(slot) 
  If gamVariable(slot)=5 Then value=0
  If gamSchedule(slot,GetDate())=0 Or gamSchedule(slot,GetDate())=6 Then value=0
 EndIf
 ;translate to hall crowd
 If arenaPreset=>1 And arenaPreset=<9
  arenaCrowd=0
  If value=>100 And value<1000 Then arenaCrowd=1
  If value=>1000 And value<3000 Then arenaCrowd=2
  If value=>3000 Then arenaCrowd=3
 EndIf
 ;translate to stadium crowd
 If arenaPreset=>10
  arenaCrowd=0
  If value=>100 And value=<5000 Then arenaCrowd=1
  If value>5000 And value=<10000 Then arenaCrowd=2
  If value>10000 Then arenaCrowd=3
 EndIf
 Return value
End Function

;COUNT FACES/HEELS IN FED
Function GetRatio(cyc,style)
 value=0
 For count=1 To fedSize(cyc)
  char=fedRoster(cyc,count)
  If DesignatedRef(char)=0 And charHeel(char)=style Then value=value+1
 Next 
 Return value
End Function

;CALCULATE ROSTER SALARIES
Function CountSalaries(cyc)
 value=0
 For count=1 To fedSize(cyc)
  char=fedRoster(cyc,count)
  If char<>fedBooker(cyc) And charArrived(char)>0
   earner=charSalary(char)
   If gamProd(slot,2)>0 And charInjured(char)>0 And charWorked(char)=0 Then earner=charSalary(char)/2 ;injury penalty
   If gamProd(slot,3)>0 And charVacant(char)>0 Then earner=charSalary(char)/2 ;vacancy penalty
   If gamProd(slot,4)>0 And charTrainCourse(char)>0 And charWorked(char)=0 Then earner=charSalary(char)/2 ;training penalty
   ;If charInjured(char)=0 And charVacant(char)=0 And charTrainCourse(char)=0
    ;If gamProd(slot,3)>0 And charWorked(char)=0 And screen=19 Then earner=charSalary(char)/2 ;unused penalty
   ;EndIf
   If gamProd(slot,3)>0 And screen=19 
    If gamSchedule(slot,GetDate())=0 Or gamSchedule(slot,GetDate())=6 Then earner=charSalary(char)/2 ;no-show penalty
   EndIf
   value=value+earner
  EndIf
 Next
 Return value
End Function

;COUNT PRODUCTIONS
Function CountProductions()
 value=0
 For count=2 To 15
  If gamProd(slot,count)=1 Then value=value+1
 Next
 Return value
End Function

;CALCULATE MAINTENANCE COSTS
Function ProductionCosts()
 value=0
 For count=2 To 15
  If gamProd(slot,count)=1 Then value=value+prodCost(count)
 Next
 Return value
End Function

;CALCULATE FED POTENTIAL
Function GetPotential(cyc)
 value=65
 If cyc=gamFed(slot)
  If gamProd(slot,6)=1 Then value=value+5
  If gamProd(slot,7)=1 Then value=value+5
  If gamProd(slot,8)=1 Then value=value+5
  If gamProd(slot,9)=1 Then value=value+5
  If gamProd(slot,10)=1 Then value=value+5
  If gamProd(slot,15)=1 Then value=value+5
 EndIf
 If value=>95 Then value=100
 If cyc<>gamFed(slot) Then value=100
 Return value
End Function