;//////////////////////////////////////////////////////////////////////////////
;--------------------------- BOOKING ENCORE: CHARTS ---------------------------
;//////////////////////////////////////////////////////////////////////////////

;//////////////////////////////////////////////////////////////////////////////
;---------------------------- 24. NIGHT SUMMARY -------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function NightSummary()
;forecast refund
gamRefund=0
If gamSegments(slot)=0 Then gamRefund=1
;fill in gaps
If gamSegments(slot)<6 Then gamSegments(slot)=6
For count=1 To 6
 If gamMatchRating(slot,count)=0
  gamMatchRating(slot,count)=1
  gamMatchContent(slot,count)=5
  gamMatchHardcore(slot,count)=50 
 EndIf
Next 
;calculate night averages
entScore=0 : entHardcore=0
For count=1 To gamSegments(slot)
 entScore=entScore+gamMatchScore(slot,count)
 entHardcore=entHardcore+gamMatchHardcore(slot,count)
Next
entScore=entScore/gamSegments(slot)
entHardcore=entHardcore/gamSegments(slot)
;calculate entertainment rating
dater=GetDate()
gamResult(slot,dater)=1
If entScore=>150 Then gamResult(slot,dater)=2
If entScore=>225 Then gamResult(slot,dater)=3
If entScore=>300 Then gamResult(slot,dater)=4
If entScore=>350 Then gamResult(slot,dater)=5
;calculate hardcore rating
gamResult(0,dater)=1
If entHardcore=>5 Then gamResult(0,dater)=2
If entHardcore=>15 Then gamResult(0,dater)=3
If entHardcore=>30 Then gamResult(0,dater)=4
If entHardcore=>50 Then gamResult(0,dater)=5
;affect popularity
progress=0
fedOldPop(fed)=fedPop(fed)
fedNewPop(fed)=fedPop(fed)
If gamResult(slot,dater)=<1 Then progress=PursueValue(fedPop(fed),50,0)
If gamResult(slot,dater)=2 Then progress=PursueValue(fedPop(fed),60,0)
If gamResult(slot,dater)=3 Then progress=PursueValue(fedPop(fed),75,0)
If gamResult(slot,dater)=4 Then progress=PursueValue(fedPop(fed),85,0)
If gamResult(slot,dater)=5 Then progress=PursueValue(fedPop(fed),100,0)
If progress=>2 And progress=<3 Then progress=2
If progress=>4 Then progress=3
If progress=>-3 And progress=<-2 Then progress=-2
If progress=<-4 Then progress=-3
fedNewPop(fed)=fedNewPop(fed)+progress
;affect reputation
fedOldRep(fed)=fedRep(fed)
fedNewRep(fed)=fedRep(fed)
If gamResult(0,dater)=1 Then fedNewRep(fed)=fedNewRep(fed)+PursueValue(fedRep(fed),100,3)
If gamResult(0,dater)=2 Then fedNewRep(fed)=fedNewRep(fed)+PursueValue(fedRep(fed),80,3)
If gamResult(0,dater)=3 Then fedNewRep(fed)=fedNewRep(fed)+PursueValue(fedRep(fed),65,3)
If gamResult(0,dater)=4 Then fedNewRep(fed)=fedNewRep(fed)+PursueValue(fedRep(fed),50,3)
If gamResult(0,dater)=5 Then fedNewRep(fed)=fedNewRep(fed)+PursueValue(fedRep(fed),30,3)
;PPV bonuses
If gamSchedule(slot,dater)=>2 
 If fedNewPop(fed)=>fedOldPop(fed) Then fedNewPop(fed)=fedNewPop(fed)+1
 If fedNewPop(fed)<fedOldPop(fed) Then fedNewPop(fed)=fedNewPop(fed)-1
 If fedNewRep(fed)>fedOldRep(fed) Then fedNewRep(fed)=fedNewRep(fed)+1
 If fedNewRep(fed)<fedOldRep(fed) Then fedNewRep(fed)=fedNewRep(fed)-1 
EndIf
;charity bonuses
If gamSchedule(slot,dater)=>3 And gamSchedule(slot,dater)=<4
 If fedNewRep(fed)<fedOldRep(fed) Then fedNewRep(fed)=fedOldRep(fed)
 fedNewRep(fed)=fedNewRep(fed)+1 
EndIf
;glass ceiling
If fedNewPop(fed)>fedOldPop(fed) And fedNewPop(fed)>GetPotential(fed)
 If fedOldPop(fed)<GetPotential(fed) Then fedNewPop(fed)=GetPotential(fed)
 If fedOldPop(fed)=>GetPotential(fed) Then fedNewPop(fed)=fedOldPop(fed) 
EndIf
;check limits
CheckFedLimits(cyc)
;frame rating
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
foc=0 : cyc=0
go=0 : gotim=-30 : keytim=10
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
	
	;PROCESS
    gotim=gotim+1
	If gotim>20 And keytim=0
	 ;trigger stats
	 If gotim=((gamSegments(slot)*35)-20)+70 Then PlaySound sMenuBrowse : foc=1
	 ;alter stats
	 AlterFedStats(fed)
	 ;proceed
	 If KeyDown(1) Or KeyDown(28) Or JoyDown(1) Or MouseDown(1) 
	  If foc=>1 And foc=<2 And keytim>1 Then keytim=1
	  If foc=10 And keytim=0 Then go=1
	 EndIf
	EndIf
	
	;REACTIONS
	If gotim=-10 Then PlaySound sPaper
	;matches
	For count=1 To gamSegments(slot)
     If gotim=(count*35)-20
      If gamMatchRating(slot,count)=1 Then PlaySound sCrowd(3)
      If gamMatchRating(slot,count)=2 Then PlaySound sCrowd(5)
      If gamMatchRating(slot,count)=3 Then PlaySound sCrowd(4)
      If gamMatchRating(slot,count)=4 Then PlaySound sCrowd(2)
      If gamMatchRating(slot,count)=5 Then PlaySound sCrowd(6) : PlaySound sCrowd(9)
     EndIf
    Next
    ;night
    If gotim=((gamSegments(slot)*35)-20)+50
     If gamResult(slot,dater)=1 Then PlaySound sCrowd(3)
     If gamResult(slot,dater)=2 Then PlaySound sCrowd(5)
     If gamResult(slot,dater)=3 Then PlaySound sCrowd(4)
     If gamResult(slot,dater)=4 Then PlaySound sCrowd(2)
     If gamResult(slot,dater)=5 Then PlaySound sCrowd(6) : PlaySound sCrowd(9)
    EndIf
	
 UpdateWorld
 Next 
 RenderWorld tween#

 ;DISPLAY
 TileImage gTile
 DrawImage gFed(fed),rX#(400),rY#(65) 
 ;show profile
 HighlightFedStats()
 DrawFedProfile(fed,-1,-1)
 ;magazine mock-up
 If gotim>-10
  ShowRatings(rX#(400),rY#(390),1)
 EndIf
 ;cursor
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
If go=-1 Then PlaySound sMenuBack Else PlaySound sMenuGo
screen=19
End Function

;//////////////////////////////////////////////////////////////////////////////
;--------------------------- 19. FINANCIAL REPORT -----------------------------
;//////////////////////////////////////////////////////////////////////////////
Function FinanceReport()
;reset working figures
For count=1 To 6
 gamFinance(count,0)=0
Next
oldBank=fedBank(fed)
gamFinance(6,0)=fedBank(fed)
;calculate income
If gamSchedule(slot,GetDate())=<0 Or gamSchedule(slot,GetDate())=6 Then gamAttendance(slot)=0
gamTicket=20
;If gamSchedule(slot,GetDate())=>2 Then gamTicket=20
gamFinance(1,1)=gamAttendance(slot)*gamTicket
If gamSchedule(slot,GetDate())=>1 And gamRefund=1 Then gamFinance(1,1)=0 ;refunded!
;calculate merchandise
gamFinance(2,1)=0
If gamProd(slot,15)>0 And gamAttendance(slot)>0 And gamRefund=0
 gamFinance(2,1)=Rnd(gamAttendance(slot)/8,gamAttendance(slot)/4)
 gamFinance(2,1)=gamFinance(2,1)*15
EndIf
;calculate roster costs
gamFinance(3,1)=CountSalaries(fed)
;calculate production costs
gamFinance(4,1)=ProductionCosts()
;calculate profit
gamDonate=0
gamFinance(5,1)=(gamFinance(1,1)+gamFinance(2,1))-(gamFinance(3,1)+gamFinance(4,1))
If gamSchedule(slot,GetDate())=3 Or gamSchedule(slot,GetDate())=4 Then gamFinance(5,1)=0 : gamDonate=1 ;donated!
gamFinance(6,1)=fedBank(fed)+gamFinance(5,1)
;round off values
For count=1 To 6
 gamFinance(count,1)=RoundOff(gamFinance(count,1),100)
Next
;clock earnings
gamEarn(slot)=0
If gamSchedule(slot,GetDate())=1 Or gamSchedule(slot,GetDate())=2
 gamEarn(slot)=gamFinance(1,1)+gamFinance(2,1) 
EndIf
;frame rating
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
foc=0 : fed=charFed(gamChar(slot))
go=0 : gotim=-30 : keytim=10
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
	;paper thud
	If gotim=-10 Then PlaySound sPaper
	;initial subject
	If gotim>10 And foc=0 Then foc=1
	
	;PROCESS
    gotim=gotim+1
	If gotim>20 And keytim=0
	 ;develop figures
	 For cyc=1 To 6
	  If foc=cyc And keytim=0
	   If gamFinance(cyc,0)<>gamFinance(cyc,1) 
	    PlaySound sMenuBrowse : keytim=4
	    gamFinance(cyc,0)=gamFinance(cyc,0)+PursueFigure(gamFinance(cyc,0),gamFinance(cyc,1))
	   EndIf
	   If gamFinance(cyc,0)=gamFinance(cyc,1) 
	    foc=foc+1 : keytim=20
	    If gamFinance(cyc,1)=0 Then PlaySound sMenuSelect Else PlaySound sCash
	    If foc=>7 Then fedBank(fed)=gamFinance(6,1)
	   EndIf
	  EndIf
	 Next
	 ;leave
	 If foc=>7 And keytim=0
	  If KeyDown(1) Or KeyDown(28) Or JoyDown(1) Or MouseDown(1) Then go=1
	 EndIf
	EndIf
	;speed up
	If foc=>1 And foc=<6 And keytim>0
	 If KeyDown(1) Or KeyDown(28) Or JoyDown(1) Or MouseDown(1) Then keytim=keytim/2
	EndIf
	
 UpdateWorld
 Next 
 RenderWorld tween#

 ;DISPLAY
 TileImage gTile
 DrawImage gFed(fed),rX#(400),rY#(65) 
 If gotim>0 Then DrawFedProfile(fed,-1,-1)
 ;REPORT
 If gotim>-10
  x=rX#(400) : y=rY#(390)
  DrawImage gReport,x,y
  ;dateline
  SetFont fontNews(0) : Color 50,50,50
  Text x+116,y-142,"("+textWeek$(gamWeek(slot))+" of "+textMonth$(gamMonth(slot))+" "+gamYear(slot)+")",1,1 
  ;headers
  SetFont fontNews(1)
  Outline("PROMOTION:",x-37,y-90,225,220,215,50,50,50)
  OutlineStraight(fedName$(fed),x+10,y-90,225,220,215,50,50,50)
  ;event descriptions
  namer$="None" 
  If gamSchedule(slot,GetDate())=1 Then namer$="TV Taping"
  If gamSchedule(slot,GetDate())=2 Then namer$="Pay-Per-View Show"
  If gamSchedule(slot,GetDate())=3 Then namer$="Memorial Show"
  If gamSchedule(slot,GetDate())=4 Then namer$="Charity Event"
  If gamSchedule(slot,GetDate())=5 Then namer$="Inter-Promotional Contest"
  Outline("EVENT:",x-18,y-72,225,220,215,50,50,50)
  OutlineStraight(namer$,x+10,y-72,225,220,215,50,50,50)
  ;attendance description
  namer$="N/A" 
  If gamSchedule(slot,GetDate())=>1 And gamSchedule(slot,GetDate())=<5 
   namer$=GetFigure$(gamAttendance(slot))+" @ "+textCity$(fed,arenaPreset)
  EndIf
  Outline("ATTENDANCE:",x-39,y-54,225,220,215,50,50,50)
  OutlineStraight(namer$,x+10,y-54,225,220,215,50,50,50)
  ;income
  spacer=StringWidth(GetFigure$(gamFinance(1,0)))+20
  If foc=1 Then Color 150,150,150 : Rect x-55,y-32,55+spacer,15,0
  Outline("INCOME:",x-23,y-25,225,220,215,50,50,50)
  If gamFinance(1,0)<>0 Then r=0 : g=150 : b=0 Else r=50 : g=50 : b=50
  OutlineStraight("$"+GetFigure$(gamFinance(1,0)),x+10,y-25,225,220,215,r,g,b)
  ;living costs
  spacer=StringWidth(GetFigure$(gamFinance(2,0)))+20
  If foc=2 Then Color 150,150,150 : Rect x-92,y-15,92+spacer,15,0
  Outline("MERCHANDISE:",x-43,y-8,225,220,215,50,50,50)
  If gamFinance(2,0)<>0 Then r=0 : g=150 : b=0 Else r=50 : g=50 : b=50
  OutlineStraight("$"+GetFigure$(gamFinance(2,0)),x+10,y-8,225,220,215,r,g,b)
  ;gimmick changes
  spacer=StringWidth(GetFigure$(gamFinance(3,0)))+20
  If foc=3 Then Color 150,150,150 : Rect x-60,y+16,60+spacer,15,0
  Outline("SALARIES:",x-27,y+23,225,220,215,50,50,50)
  If gamFinance(3,0)<>0 Then r=150 : g=0 : b=0 Else r=50 : g=50 : b=50
  OutlineStraight("$"+GetFigure$(gamFinance(3,0)),x+10,y+23,225,220,215,r,g,b)
  ;management
  spacer=StringWidth(GetFigure$(gamFinance(4,0)))+20
  If foc=4 Then Color 150,150,150 : Rect x-85,y+33,85+spacer,15,0 
  Outline("PRODUCTION:",x-39,y+40,225,220,215,50,50,50)
  If gamFinance(4,0)<>0 Then r=150 : g=0 : b=0 Else r=50 : g=50 : b=50
  OutlineStraight("$"+GetFigure$(gamFinance(4,0)),x+10,y+40,225,220,215,r,g,b)
  ;profit
  spacer=StringWidth(GetFigure$(gamFinance(5,0)))+20
  If foc=5 Then Color 150,150,150 : Rect x-48,y+68,48+spacer,15,0
  Outline("PROFIT:",x-20,y+75,225,220,215,50,50,50)
  r=50 : g=50 : b=50
  If gamFinance(5,0)>0 Then r=0 : g=150 : b=0
  If gamFinance(5,0)<0 Then r=150 : g=0 : b=0
  OutlineStraight("$"+GetFigure$(gamFinance(5,0)),x+10,y+75,225,220,215,r,g,b)
  ;balance
  spacer=StringWidth(GetFigure$(gamFinance(6,0)))+20
  If foc=6 Then Color 150,150,150 : Rect x-92,y+98,92+spacer,15,0
  Outline("NEW BALANCE:",x-42,y+105,225,220,215,50,50,50)
  r=50 : g=50 : b=50
  If gamFinance(6,0)>oldBank Then r=0 : g=150 : b=0
  If gamFinance(6,0)<oldBank Then r=150 : g=0 : b=0
  OutlineStraight("$"+GetFigure$(gamFinance(6,0)),x+10,y+105,225,220,215,r,g,b)
  ;bonus explanations
  If foc>1 And gamSchedule(slot,GetDate())=>1 And gamSchedule(slot,GetDate())=<5
   SetFont font(0)
   spacer=StringWidth(GetFigure$(gamFinance(1,1)))+25
   If gamRefund=1 Then OutlineStraight("(Refunded!)",x+spacer,y-25,225,220,215,150,0,0)
   spacer=StringWidth(GetFigure$(gamFinance(5,1)))+25
   If gamDonate=1 Then OutlineStraight("(Donated!)",x+spacer,y+75,225,220,215,250,120,180)
  EndIf
  ;prompt
  If foc=10 And gotim>50
   SetFont font(1)
   Outline(">>> CLICK or ESCAPE to proceed >>>",x,y+190,120,120,120,250,250,250)
  EndIf
 EndIf
 ;cursor
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
If go=-1 Then PlaySound sMenuBack Else PlaySound sMenuGo
screen=16
End Function

;----------------------------------------------------------------------
;///////////////////////// 25. TV RATINGS /////////////////////////////
;----------------------------------------------------------------------
Function TV_Ratings()
;store old values
For count=1 To 20
 If count=<6 Then showOldPop(count)=fedOldPop(count)
 If count=>7 Then showOldPop(count)=showPop(count)
 showOldRank(count)=showRank(count)
Next
;update ratings
For count=1 To 20
 If count=<6
  showName$(count)=fedName$(count)
  showGenre$(count)="Wrestling"
  showPop(count)=fedPop(count)
 EndIf
 If count=>7 Then showPop(count)=showPop(count)+PursueValue(showPop(count),statLevel(Rnd(2,6)),0)
 If showPop(count)<30 Then showPop(count)=30
 If showPop(count)>99 Then showPop(count)=99
 showRank(count)=0
Next
;find rankings
For count=1 To 20
 hi=0 : leader=0
 For cyc=1 To 20
  If showPop(cyc)>hi And showRank(cyc)=0 Then hi=showPop(cyc) : leader=cyc 
 Next
 showList(count)=leader : showRank(leader)=count
Next
;frame rating
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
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
	showTim=showTim-1
	If showTim<1 Then showTim=0
	
	;PORTAL
    gotim=gotim+1
	If gotim>20 And keytim=0 
	 If KeyDown(1) Or KeyDown(28) Or JoyDown(1) Or MouseDown(1) 
	  If gotim<showTime(1) Then PlaySound sMenuSelect : gotim=gotim+20 : keytim=10
	  If gotim>showTime(1)+20 And keytim=0 Then go=1
	 EndIf
	EndIf
	;reactions
	If gotim=5 Then PlaySound sCrowd(7)
	For count=1 To 10
	 If gotim=showTime(count)
	  PlaySound sMenuBrowse
	  If showList(count)=gamFed(slot) And count=>4 
	   If showRank(gamFed(slot))=<showOldRank(gamFed(slot)) Then PlaySound sCrowd(4)
	   If showRank(gamFed(slot))>showOldRank(gamFed(slot)) Then PlaySound sCrowd(5)
	  EndIf
	  If showRank(showList(count))<showOldRank(showList(count)) And showOldRank(showList(count))>10 Then PlaySound sCrowd(4)
	  If count=3 Then PlaySound sCrowd(4)
	  If count=2 Then PlaySound sCrowd(2)
	  If count=1 Then PlaySound sCrowd(6) : PlaySound sCrowd(9) 
	 EndIf
	Next
	
 UpdateWorld
 Next
 RenderWorld tween#

 ;DISPLAY
 TileImage gTile
 DrawImage gLogo(2),rX#(400),rY#(65)
 ;chart
 x=170 : y=180
 For count=1 To 10
  show=showList(count)
  If gotim>showTime(count)
   If showRank(show)<showOldRank(show) And showOldRank(show)>10 Then DrawImage gChart(0),rX#(x),rY#(y)
   If showRank(show)>showOldRank(show) And showOldRank(show)=<10 Then DrawImage gChart(1),rX#(x),rY#(y)
   If showRank(show)=showOldRank(show) Then DrawImage gChart(2),rX#(x),rY#(y)
   If showRank(show)<showOldRank(show) And showOldRank(show)=<10 Then DrawImage gChart(3),rX#(x),rY#(y) 
   If count=1 Then SetFont font(4) Else SetFont font(3)
   If show=gamFed(slot) Then r=255 : g=Rnd(130,220) : b=100 Else r=255 : g=180 : b=80
   Outline(count+".",rX#(x+35),rY#(y),0,0,0,r,g,b)
   SetFont font(2)
   If show=gamFed(slot) Then r=255 : g=Rnd(130,220) : b=100 Else r=245 : g=245 : b=255
   OutlineStraight(showName$(show),rX#(x+55),rY#(y),0,0,0,r,g,b)
   SetFont font(1) 
   If show=gamFed(slot) Then r=255 : g=Rnd(130,220) : b=100 Else r=100 : g=100 : b=100
   Outline(showGenre$(show),rX#(x+320),rY#(y),50,0,0,r,g,b)
   SetFont font(2)
   If show=gamFed(slot) Then r=255 : g=Rnd(130,220) : b=100 Else r=220 : g=150 : b=255
   Outline(showPop(show)+"%",rX#(x+436),rY#(y),100,50,100,r,g,b)
  EndIf
  y=y+38
 Next 
 ;header
 SetFont font(2)
 Outline("TV Ratings",rX#(400),rY#(132),100,75,50,250,230,110)
 ;prompt
 If gotim>showTime(1)
  SetFont font(1)
  Outline(">>> CLICK or ESCAPE to proceed >>>",rX#(400),rY#(580),0,0,0,85,85,85)
 EndIf
 ;cursor
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
PlaySound sMenuGo
fed=1 : screen=18
End Function

;----------------------------------------------------------------------
;////////////////////// 20. WORLD LEADERS /////////////////////////////
;----------------------------------------------------------------------
Function WorldLeaders()
;initiate list
fed=0
GetRankings(1)
;frame ratings
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
go=0 : gotim=0 : keytim=10 : page=1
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
	
	;counters
	keytim=keytim-1
	If keytim<1 Then keytim=0
	flashTim=flashTim+1
	If flashTim>70 Then flashTim=0 
	
	;PORTAL
    gotim=gotim+1
	If gotim>20 
	 If KeyDown(1) Or KeyDown(28) Then go=-1 
	 If MouseDown(1) And foc=3 Then go=-1
	EndIf
	
	;hotspots
	foc=0 
	If MouseX()>rX#(270) And MouseX()<rX#(530) And MouseY()>rY#(15) And MouseY()<rY#(105) Then foc=1
	If MouseX()>rX#(150) And MouseX()<rX#(650) And MouseY()>rY#(140) And MouseY()<rY#(535) Then foc=2
	
	;CONFIGURE 
	oldPage=page : oldFed=fed
	If gotim>20 And keytim=0
	 ;browse promotions
	 If (foc=1 And MouseDown(2)) Or KeyDown(200) Or JoyYDir()=-1 Then fed=fed-1 : PlaySound sMenuBrowse : keytim=6
	 If (foc=1 And MouseDown(1)) Or KeyDown(208) Or JoyYDir()=1 Then fed=fed+1 : PlaySound sMenuBrowse : keytim=6
	 ;change category
	 If (foc=2 And MouseDown(2)) Or KeyDown(203) Or JoyXDir()=-1 Then page=page-1 : PlaySound sMenuBrowse : keytim=6
	 If (foc=2 And MouseDown(1)) Or KeyDown(205) Or JoyXDir()=1 Then page=page+1 : PlaySound sMenuBrowse : keytim=6  
	EndIf
	;limits
	If fed<0 Then fed=7
	If fed>7 Then fed=0
	If fed=>1 And fed=<6
	 If page<1 Then page=14
	 If page>14 Then page=1 
	Else
	 If page<1 Then page=13
	 If page>13 Then page=1
	EndIf
	
	;UPDATE LIST
	If fed<>oldFed Or page<>oldPage 
	 GetRankings(page)
    EndIf
	
 UpdateWorld
 Next
 RenderWorld tween#

 ;DISPLAY
 TileImage gTile
 If fed=0 Then DrawImage gLogo(2),rX#(400),rY#(65)
 If fed>0 Then DrawImage gFed(fed),rX#(400),rY#(65)
 ;RANKINGS
 x=170 : y=170
 For count=1 To 10
  char=chartChar(count)
  If page=14 Then char=fedHistChar(fed,count)
  ;photo
  If char>0
   If count=1 Then DrawImage charPhoto(char),rX#(x),rY#(y)-40 
   If count>1 Then DrawImageRect charPhoto(char),rX#(x),rY#(y)+24,0,0,70,52
  EndIf
  ;position
  If count=1 Then SetFont font(4) Else SetFont font(3)
  If charFed(char)=gamFed(slot) And fed<>gamFed(slot) Then r=255 : g=Rnd(130,220) : b=100 Else r=255 : g=180 : b=80
  If page=<13 Then Outline(count+".",rX#(x+35),rY#(y),0,0,0,r,g,b)
  If page=14 And char>0 Then Outline(fedHistCount(fed,count)+".",rX#(x+35),rY#(y),0,0,0,r,g,b)
  If page=14 And char=0 Then Outline("-.",rX#(x+35),rY#(y),0,0,0,r,g,b)
  ;character
  SetFont font(2)
  If char>0 Then namer$=charName$(char) Else namer$="-"
  If charFed(char)=gamFed(slot) And fed<>gamFed(slot) Then r=255 : g=Rnd(130,220) : b=100 Else r=245 : g=245 : b=255
  OutlineStraight(namer$,rX#(x+55),rY#(y),0,0,0,r,g,b)
  ;promotion
  SetFont font(1) 
  r=120 : g=120 : b=120 : outR=0 : outG=0 : outB=0
  If charFed(char)=1 Then outR=80 : outG=0 : outB=0
  If charFed(char)=2 Then outR=0 : outG=0 : outB=80
  If charFed(char)=3 Then outR=100 : outG=80 : outB=30
  If charFed(char)=4 Then outR=120 : outG=40 : outB=0
  If charFed(char)=5 Then outR=0 : outG=80 : outB=0
  If charFed(char)=6 Then outR=110 : outG=10 : outB=50
  If charFed(char)=7 Then outR=40 : outG=40 : outB=40
  If charFed(char)=gamFed(slot) And fed<>gamFed(slot) Then r=255 : g=Rnd(130,220) : b=100 : outR=0 : outG=0 : outB=0
  If char>0 Then namer$=fedName$(charFed(char)) Else namer$=""
  Outline(namer$,rX#(x+308),rY#(y),outR,outG,outB,r,g,b)
  ;value
  SetFont font(2)
  If page=1 Then namer$=GetValue(char)+"%" : header$="Best Overall Wrestlers"
  If page=2 Then namer$=charPop(char)+"%" : header$="Most Popular Wrestlers"
  If page=3 Then namer$=charStr(char)+"%" : header$="Strongest Wrestlers"
  If page=4 Then namer$=charSkl(char)+"%" : header$="Most Skillful Wrestlers"
  If page=5 Then namer$=charAgl(char)+"%" : header$="Most Agile Wrestlers"
  If page=6 Then namer$=charStam(char)+"%" : header$="Fittest Wrestlers"
  If page=7 Then namer$=charTough(char)+"%" : header$="Toughest Wrestlers"
  If page=8 Then namer$=charAtt(char)+"%" : header$="Most Reliable Wrestlers"
  If page=9 Then namer$=charHap(char)+"%" : header$="Happiest Wrestlers"
  If page=10 Then namer$=charAge(char)+" years" : header$="Youngest Wrestlers"
  If page=11 Then namer$=charAge(char)+" years" : header$="Oldest Wrestlers"
  If page=12 Then namer$=charContract(char)+" weeks" : header$="Most Committed Wrestlers"
  If page=13 Then namer$="$"+GetFigure$(charSalary(char)) : header$="Highest Paid Wrestlers"
  If page=14 Then namer$=Left$(textMonth$(fedHistMonth(fed,count)),3)+" "+fedHistYear(fed,count) : header$="Title History"
  If char=0 Then namer$="-"
  If charFed(char)=gamFed(slot) And fed<>gamFed(slot) Then r=255 : g=Rnd(130,220) : b=100 Else r=220 : g=150 : b=255
  Outline(namer$,rX#(x+436),rY#(y),100,50,100,r,g,b)
  y=y+37
 Next 
 ;header
 SetFont font(2)
 Outline(header$,rX#(400),rY#(127),100,75,50,250,230,110)
 ;exit button
 SetFont font(1)
 DrawOption(3,400,550,"<<< EXIT <<<","",0,0)
 ;inst
 If foc=1 And flashTim>20
  Outline("CLICK TO BROWSE",rX#(240),rY#(50),0,0,0,85,85,85)
  Outline("ROSTERS",rX#(240),rY#(70),0,0,0,85,85,85) 
  Outline("CLICK TO BROWSE",rX#(560),rY#(50),0,0,0,85,85,85)
  Outline("ROSTERS",rX#(560),rY#(70),0,0,0,85,85,85) 
 EndIf
 If foc=2 And flashTim>20
  Outline("CLICK TO BROWSE",rX#(80),rY#(310),0,0,0,85,85,85)
  Outline("CATEGORIES",rX#(80),rY#(330),0,0,0,85,85,85) 
  Outline("CLICK TO BROWSE",rX#(720),rY#(310),0,0,0,85,85,85)
  Outline("CATEGORIES",rX#(720),rY#(330),0,0,0,85,85,85) 
 EndIf
 Outline("UP/DOWN=Browse rosters, LEFT/RIGHT=Browse categories, ESC=Exit",rX#(400),rY#(580),0,0,0,85,85,85)
 ;cursor 
 If foc>0 And foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect 
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
If go=1 Then PlaySound sMenuGo Else PlaySound sMenuBack
screen=15
End Function

;----------------------------------------------------------------------
;///////////////////// 22. RETIREMENT SUMMARY /////////////////////////
;----------------------------------------------------------------------
Function EndCareer()
;get working values
fed=gamFed(slot)
hiChar(0)=gamChar(slot)
hiName$(0)=charName$(gamChar(slot))
hiFed(0)=fed
hiSuccess(0)=fedPop(fed)
hiBank(0)=fedBank(fed)
hiExperience(0)=gamExperience(slot)
;frame rating
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
go=0 : gotim=-10 : keytim=0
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
	If gotim>100 
	 If KeyDown(1) Or KeyDown(28) Or JoyDown(1) Or MouseDown(1) Then go=1
	EndIf 
	
    ;REACTION
	If gotim=0 
	 PlaySound sPaper
	 If fedPop(fed)<60 Then PlaySound sCrowd(8)
	 If fedPop(fed)=>60 And fedPop(fed)<70 Then PlaySound sCrowd(7)
	 If fedPop(fed)=>70 And fedPop(fed)<80 Then PlaySound sCrowd(4)
	 If fedPop(fed)=>80 And fedPop(fed)<90 Then PlaySound sCrowd(2)
	 If fedPop(fed)=>90 Then PlaySound sCrowd(6) : PlaySound sCrowd(9)
	EndIf
	
 UpdateWorld
 Next 
 RenderWorld tween#

 ;DISPLAY
 TileImage gTile
 DrawImage gFed(fed),rX#(400),rY#(65)  
 ;show profiles
 If gotim>10 Then DrawFedProfile(fed,-1,-1)
 ;get context
 g=GetGender(char)
 ;CONSTRUCT NEWSPAPER
 If gotim>0
  ;images
  x=rX#(400) : y=rY#(370)
  DrawImage gNewspaper,x,y
  DrawImage charPhoto(gamChar(slot)),x+125,y+30
  ;small print
  SetFont font(0) : Color 110,110,110
  Text x-268,y-107,"The Nation's #1 Newspaper",0,1
  Text x+40,y-107,textWeek$(gamWeek(slot))+" of "+textMonth$(gamMonth(slot))+" "+gamYear(slot),1,1
  Text x+235,y-107,"50 Cents",0,1
  ;headline
  SetFont fontNews(3) : Color 0,0,0
  Text x+5,y-65,"GAME OVER",1,1
  ;career summary
  SetFont fontNews(2) : Color 0,0,0
  Text x+5,y+125,"After "+hiExperience(0)+" weeks, "+charName$(gamChar(slot))+" has retired from",1,1
  Text x+5,y+150,fedName$(fed)+" with a fortune of $"+GetFigure$(fedBank(fed))+".",1,1
  Text x+5,y+175,He$(g)+" leaves the promotion with a rating of "+fedPop(fed)+"%...",1,1
  ;prompt
  SetFont font(1)
  If gotim>100 Then Outline(">>> CLICK or ESCAPE to proceed >>>",x,y+210,130,130,130,255,255,255)
 EndIf
 ;cursor
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
PlaySound sMenuGo
;find hall of fame slot
hiInduct=0
For cyc=1 To 10
 If hiChar(cyc)=0 Then hiInduct=cyc
Next
If hiInduct=0
 hi=999999999 : loser=0
 For cyc=1 To 10
  rating=(hiBank(cyc)/5000)+hiExperience(cyc)+hiSuccess(cyc)
  If rating<hi Then hi=rating : loser=cyc
 Next
 hiInduct=loser
EndIf
;transfer details
If hiInduct>0
 hiChar(hiInduct)=hiChar(0)
 hiName$(hiInduct)=hiName$(0)
 hiFed(hiInduct)=hiFed(0)
 hiBank(hiInduct)=hiBank(0)
 hiExperience(hiInduct)=hiExperience(0)
 hiSuccess(hiInduct)=hiSuccess(0)
EndIf
;clear slot
If fedSize(7)<optFedLim Then Trade(gamChar(slot),7)
gamChar(slot)=0
hiChar(0)=0
;proceed
screen=23
End Function

;----------------------------------------------------------------------
;/////////////////////// 23. HALL OF FAME /////////////////////////////
;----------------------------------------------------------------------
Function HallOfFame()
;initiate list
If hiInduct>0 Then PlaySound sCrowd(9)
CareerRankings(1)
;frame ratings
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
go=0 : gotim=0 : keytim=10 : page=1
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
	
	;counters
	keytim=keytim-1
	If keytim<1 Then keytim=0
	flashTim=flashTim+1
	If flashTim>70 Then flashTim=0 
	
	;PORTAL
    gotim=gotim+1
	If gotim>20 
	 If KeyDown(1) Or KeyDown(28) Then go=-1 
	 If MouseDown(1) And foc=3 Then go=-1
	EndIf
	
	;hotspots
	foc=0 
	If MouseX()>rX#(150) And MouseX()<rX#(650) And MouseY()>rY#(140) And MouseY()<rY#(535) Then foc=2
	
	;CONFIGURE 
	oldPage=page : oldFed=fed
	If gotim>20 And keytim=0
	 ;change category
	 If (foc=2 And MouseDown(2)) Or KeyDown(203) Or JoyXDir()=-1 Then page=page-1 : PlaySound sMenuBrowse : keytim=6
	 If (foc=2 And MouseDown(1)) Or KeyDown(205) Or JoyXDir()=1 Then page=page+1 : PlaySound sMenuBrowse : keytim=6  
	 ;reset entries
	 If KeyDown(29) And KeyDown(19)
	  PlaySound sSmashWire : keytim=10 
	  For count=1 To 10
       hiChar(count)=fedBooker(Rnd(1,9))
       hiName$(count)=charName$(hiChar(count))
       hiFed(count)=charFed(hiChar(count))
       hiBank(count)=count*1000
       hiExperience(count)=count
       hiSuccess(count)=count*5
      Next 
	 EndIf
	EndIf
	;limits
	If page<1 Then page=3
	If page>3 Then page=1
	
	;UPDATE LIST
	If fed<>oldFed Or page<>oldPage 
	 CareerRankings(page)
    EndIf
	
 UpdateWorld
 Next
 RenderWorld tween#

 ;DISPLAY
 TileImage gTile
 DrawImage gLogo(2),rX#(400),rY#(65)
 ;RANKINGS
 x=165 : y=170
 For count=1 To 10
  cyc=chartChar(count)
  ;photo
  If hiChar(cyc)>0
   If count=1 Then DrawImage charPhoto(hiChar(cyc)),rX#(x),rY#(y)-40 
   If count>1 Then DrawImageRect charPhoto(hiChar(cyc)),rX#(x),rY#(y)+24,0,0,70,52
  EndIf
  ;position
  If count=1 Then SetFont font(4) Else SetFont font(3)
  If hiInduct>0 And cyc=hiInduct Then r=255 : g=Rnd(130,220) : b=100 Else r=255 : g=180 : b=80
  Outline(count+".",rX#(x+35),rY#(y),0,0,0,r,g,b)
  ;character
  SetFont font(2)
  If hiChar(cyc)>0 Then namer$=hiName$(cyc) Else namer$="-"
  If hiInduct>0 And cyc=hiInduct Then r=255 : g=Rnd(130,220) : b=100 Else r=245 : g=245 : b=255
  OutlineStraight(namer$,rX#(x+55),rY#(y),0,0,0,r,g,b)
  ;promotion
  SetFont font(1) 
  r=120 : g=120 : b=120 : outR=0 : outG=0 : outB=0
  If hiFed(cyc)=1 Then outR=80 : outG=0 : outB=0
  If hiFed(cyc)=2 Then outR=0 : outG=0 : outB=80
  If hiFed(cyc)=3 Then outR=100 : outG=80 : outB=30
  If hiFed(cyc)=4 Then outR=120 : outG=40 : outB=0
  If hiFed(cyc)=5 Then outR=0 : outG=80 : outB=0
  If hiFed(cyc)=6 Then outR=110 : outG=10 : outB=50
  If hiFed(cyc)=>7 Then outR=40 : outG=40 : outB=40
  If hiInduct>0 And cyc=hiInduct Then r=255 : g=Rnd(130,220) : b=100 : outR=0 : outG=0 : outB=0
  If hiChar(cyc)>0 Then namer$=fedName$(hiFed(cyc)) Else namer$="-"
  Outline(namer$,rX#(x+305),rY#(y),outR,outG,outB,r,g,b)
  ;value
  SetFont font(2)
  If page=1 Then namer$="$"+GetFigure$(hiBank(cyc)) : header$="Wealthiest Careers"
  If page=2 Then namer$=hiExperience(cyc)+" weeks" : header$="Longest Careers"
  If page=3 Then namer$=hiSuccess(cyc)+"%" : header$="Most Popular Careers"
  If hiChar(cyc)=0 Then namer$=""
  If hiInduct>0 And cyc=hiInduct Then r=255 : g=Rnd(130,220) : b=100 Else r=220 : g=150 : b=255
  Outline(namer$,rX#(x+430),rY#(y),100,50,100,r,g,b)
  y=y+37
 Next 
 ;header
 SetFont font(2)
 Outline(header$,rX#(400),rY#(127),100,75,50,250,230,110)
 ;exit button
 SetFont font(1)
 DrawOption(3,400,550,"<<< EXIT <<<","",0,0)
 ;inst
 If foc=2 And flashTim>20
  Outline("CLICK TO BROWSE",rX#(80),rY#(310),0,0,0,85,85,85)
  Outline("CATEGORIES",rX#(80),rY#(330),0,0,0,85,85,85) 
  Outline("CLICK TO BROWSE",rX#(720),rY#(310),0,0,0,85,85,85)
  Outline("CATEGORIES",rX#(720),rY#(330),0,0,0,85,85,85) 
 EndIf
 Outline("LEFT/RIGHT=Browse categories, ESC=Exit",rX#(400),rY#(580),0,0,0,85,85,85)
 ;cursor 
 If foc>0 And foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect 
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
If go=1 Then PlaySound sMenuGo Else PlaySound sMenuBack
screen=21
If hiInduct>0 Then screen=6
hiInduct=0
End Function

;-------------------------------------------------------------------
;///////////////////////// RELATED FUNCTIONS ///////////////////////
;-------------------------------------------------------------------

;GET CHARACTER RANKINGS
Function GetRankings(category)
If category=>1 And category=<13
 ;reset checkers
 For count=1 To 10
  chartChar(count)=0
 Next
 For count=1 To no_chars
  charRanked(count)=0
 Next
 ;find top 10
 For finder=1 To 10
  hi=-1 : leader=0
  If category=10 Then hi=999
  If fed>0 Then range=fedSize(fed) Else range=no_chars
  For count=1 To range
   If fed>0 Then char=fedRoster(fed,count) Else char=count
   If fed=0 And charFed(char)=>7 Then included=0 Else included=1
   If charRanked(char)=0 And charFed(char)=<7 And included=1
    If category=1 And GetValue(char)>hi Then hi=GetValue(char) : leader=char
    If category=2 And charPop(char)>hi Then hi=charPop(char) : leader=char
    If category=3 And charStr(char)>hi Then hi=charStr(char) : leader=char
    If category=4 And charSkl(char)>hi Then hi=charSkl(char) : leader=char
    If category=5 And charAgl(char)>hi Then hi=charAgl(char) : leader=char
    If category=6 And charStam(char)>hi Then hi=charStam(char) : leader=char
    If category=7 And charTough(char)>hi Then hi=charTough(char) : leader=char
    If category=8 And charAtt(char)>hi Then hi=charAtt(char) : leader=char
    If category=9 And charHap(char)>hi Then hi=charHap(char) : leader=char
    If category=10 And charAge(char)<hi Then hi=charAge(char) : leader=char
    If category=11 And charAge(char)>hi Then hi=charAge(char) : leader=char
    If category=12 And charContract(char)>hi Then hi=charContract(char) : leader=char
    If category=13 And charSalary(char)>hi Then hi=charSalary(char) : leader=char
   EndIf
  Next
  chartChar(finder)=leader : charRanked(leader)=finder
 Next
EndIf
End Function

;GET CAREER RANKINGS
Function CareerRankings(category)
 ;reset checkers
 For count=1 To 10
  chartChar(count)=0
 Next
 For count=1 To 10
  charRanked(count)=0
 Next
 ;find top 10
 For finder=1 To 10
  hi=-1 : leader=0
  For cyc=1 To 10
   If hiChar(cyc)>0 And charRanked(cyc)=0
    If category=1 And hiBank(cyc)>hi Then hi=hiBank(cyc) : leader=cyc
    If category=2 And hiExperience(cyc)>hi Then hi=hiExperience(cyc) : leader=cyc
    If category=3 And hiSuccess(cyc)>hi Then hi=hiSuccess(cyc) : leader=cyc
   EndIf
  Next
  chartChar(finder)=leader : charRanked(leader)=finder
 Next
End Function

;SHOW RATINGS
Function ShowRatings(x,y,task) ;0=preview, 1=review
 ;image
 DrawImage gMagazine,x,y
 ;smallprint
 SetFont fontNews(0) : Color 100,100,100
 Text x-270,y-205,"Wrestling Review Magazine",0,1
 dateline$=textWeek$(gamWeek(slot))+" of "+textMonth$(gamMonth(slot))+" "+gamYear(slot)
 Text x,y-205,dateline$,1,1 
 Text x+210,y-205,"news@wrestlingreview.com",1,1
 ;ratings
 showX=x-200 : showY=y-55
 For count=1 To gamSegments(slot)
  If task=0 Or (task=1 And gotim>(count*35)-20)
   If gamMatchWinner(slot,count)>0 Then DrawImageRect charPhoto(gamMatchWinner(slot,count)),showX-25,showY+20,0,0,70,60
   DrawImage gStars(gamMatchRating(slot,count)),showX+55,showY-8
   DrawImage gSkulls(gamMatchContent(slot,count)),showX+135,showY-8
   SetFont font(3)
   Outline(count,showX+4,showY+2,0,0,0,0,0,0)
   Outline(count,showX+2,showY,0,0,0,250,250,130)
   SetFont fontNews(1)
   namer$="Winner: None"
   If gamMatchWinner(slot,count)>0 Then namer$="Winner: "+charName$(gamMatchWinner(slot,count))
   Outline(namer$,showX+90,showY+15,0,65,130,0,65,130)
   showX=showX+270
   If showX>x+100 Then showX=x-200 : showY=showY+55
  EndIf
 Next
 ;overall rating
 If task=1
  showY=y+105
  If gamSegments(slot)=>7 Then showY=showY+55
  If gotim>((gamSegments(slot)*35)-20)+50
   DrawImage gStars(gamResult(slot,GetDate())),x-42,showY
   DrawImage gSkulls(gamResult(0,GetDate())),x+42,showY
  EndIf
 EndIf
 ;prompt
 If task=1 And foc=10
  SetFont font(1)
  Outline(">>> CLICK or ESCAPE to proceed >>>",x,y+190,120,120,120,250,250,250)
 EndIf
End Function

;CLOCK NEW WORLD CHAMPION
Function ClockChampion(char)
 If game=1 And char<>fedHistChar(fed,1)
  ;move down priors
  For count=1 To 9
   source=10-count : target=11-count 
   fedHistCount(fed,target)=fedHistCount(fed,source)
   fedHistChar(fed,target)=fedHistChar(fed,source)
   fedHistMonth(fed,target)=fedHistMonth(fed,source)
   fedHistYear(fed,target)=fedHistYear(fed,source)
  Next
  ;enter new champion
  fedHistCount(fed,1)=fedHistCount(fed,2)+1
  fedHistChar(fed,1)=char
  fedHistMonth(fed,1)=gamMonth(slot)
  fedHistYear(fed,1)=gamYear(slot)
 EndIf
End Function