;//////////////////////////////////////////////////////////////////////////////
;------------------------ POPCORN: CHARTS & FINANCES --------------------------
;//////////////////////////////////////////////////////////////////////////////

;---------------------------------------------------------------
;////////////////////// ??. CHARTS /////////////////////////////
;---------------------------------------------------------------
Function Charts(task) ;1=box office, 2=DVD's
;store old positions
If task=1 Then range1=1 : range2=40
If task=2 Then range1=41 : range2=80
For count=range1 To range2
 chartOldPos(slot,count)=chartPos(slot,count)
 chartPos(slot,count)=0
Next
;find rankings
For cyc=1 To 10
 hi=0 : leader=0
 For count=range1 To range2
  If chartChar(slot,count)>0 And chartSales(slot,count)>hi And chartPos(slot,count)=0 
   hi=chartSales(slot,count) : leader=count 
  EndIf
 Next
 chartList(cyc)=leader : chartPos(slot,leader)=cyc
Next
PlaySound sArtReact(3)
;frame ratings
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
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PORTAL
    gotim=gotim+1
	If gotim>20 
	 If KeyDown(1) Or MouseDown(1) 
	  If keytim=0 And gotim<200 Then gotim=gotim+20 : keytim=5 ;: PlaySound sMenuSelect 
	  If gotim>220 And keytim=0 Then go=1
	 EndIf
	EndIf
	
	;reactions
	For count=1 To 10
	 If gotim=220-(count*20) 
	  PlaySound sMenuBrowse
	  If (chartChar(slot,chartList(count))=gamCrew(slot,1) Or chartOldPos(slot,chartList(count))=0) And count>3
	   PlaySound sPopReact(3)
	  EndIf
	  If count=3 Then PlaySound sPopReact(3)
	  If count=2 Then PlaySound sPopReact(4)
	  If count=1 Then PlaySound sPopReact(5)
	 EndIf
	Next
	
 UpdateWorld
 Next
 RenderWorld tween#

 ;DISPLAY
 TileImage gTile
 DrawImage gLogo(2+task),400,75
 ;RANKINGS
 x=160 : y=150
 For count=1 To 10
  cyc=chartList(count)
  If gotim>220-(count*20)
   ;position
   If chartChar(slot,cyc)=gamCrew(slot,1) Then DrawImage gTracker,400,y
   If count=1 Then DrawImage charPhoto(chartChar(slot,cyc)),x,y-40 Else DrawImageRect charPhoto(chartChar(slot,cyc)),x,y+24,0,0,70,52
   If count=1 Then SetFont font(4) Else SetFont font(3)
   If chartChar(slot,cyc)=gamCrew(slot,1) Then r=255 : g=Rnd(130,220) : b=0 Else r=170 : g=170 : b=170
   Outline(count+".",x+35,y,0,0,0,r,g,b)
   ;production
   SetFont font(0)
   OutlineStraight("Produced by "+charName$(chartChar(slot,cyc)),x+55,y+8,255,255,255,85,85,85)
   ;movie
   SetFont font(2)
   OutlineStraight(chartTitle$(slot,cyc),x+55,y-4,200,200,200,0,0,0)
   ;studio
   SetFont font(1) 
   Outline(fedName$(charStudio(chartChar(slot,cyc))),x+305,y,80,0,0,180,90,80)
   ;sales
   SetFont font(1)
   Outline(GetFigure$(chartSales(slot,cyc)),x+430,y-3,50,100,50,130,230,130)
   SetFont font(0)
   If task=1 Then namer$="tickets sold" Else namer$="copies sold"
   Outline(namer$,x+430,y+7,255,255,255,50,100,50)
   ;progress
   If chartOldPos(slot,cyc)=0 Then DrawImage gChartNew,x+485,y
   If chartPos(slot,cyc)=chartOldPos(slot,cyc) And chartOldPos(slot,cyc)>0 Then DrawImage gChartStatic,x+485,y
   If chartPos(slot,cyc)<chartOldPos(slot,cyc) And chartOldPos(slot,cyc)>0 Then DrawImage gChartUp,x+485,y
   If chartPos(slot,cyc)>chartOldPos(slot,cyc) And chartOldPos(slot,cyc)>0 Then DrawImage gChartDown,x+485,y
  EndIf
  y=y+42
 Next 
 ;inst 
 If gotim>220
  SetFont font(1)
  Outline(">>> CLICK or ESCAPE to proceed >>>",400,575,130,130,130,255,255,255)
 EndIf
 ;cursor
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
PlaySound sMenuGo
End Function

;-----------------------------------------------------------------
;////////////////////// ??. FINANCES /////////////////////////////
;-----------------------------------------------------------------
Function Finances(project,task) ;1=box office, 2=DVD sales, 3=bonus, 4=budget, 5=resources
;calculate cast
no_plays=CountCrew()
If task=5 Then no_plays=7
;place characters
pX#(1)=400 : pY#(1)=330
If no_plays=1 Then pX#(1)=400 : pY#(1)=435
If no_plays=2 Then pX#(2)=400 : pY#(2)=510
If no_plays=3 Then pX#(2)=240 : pY#(2)=490 : pX#(3)=560 : pY#(3)=490
If no_plays=4
 pX#(2)=200 : pY#(2)=435 : pX#(3)=400 : pY#(3)=510 : pX#(4)=600 : pY#(4)=435
EndIf
If no_plays=5
 pX#(2)=150 : pY#(2)=435 : pX#(3)=300 : pY#(3)=510 : pX#(4)=500 : pY#(4)=510
 pX#(5)=650 : pY#(5)=435
EndIf
If no_plays=6
 pX#(2)=150 : pY#(2)=410 : pX#(3)=275 : pY#(3)=460 : pX#(4)=400 : pY#(4)=510
 pX#(5)=525 : pY#(5)=460 : pX#(6)=650 : pY#(6)=410
EndIf
If no_plays=7
 pX#(2)=100 : pY#(2)=360 : pX#(3)=200 : pY#(3)=435 : pX#(4)=300 : pY#(4)=510
 pX#(5)=500 : pY#(5)=510 : pX#(6)=600 : pY#(6)=435 : pX#(7)=700 : pY#(7)=360
EndIf
If no_plays=8
 pX#(2)=100 : pY#(2)=360 : pX#(3)=200 : pY#(3)=410 : pX#(4)=300 : pY#(4)=460
 pX#(5)=400 : pY#(5)=510 : pX#(6)=500 : pY#(6)=460 : pX#(7)=600 : pY#(7)=410
 pX#(8)=700 : pY#(8)=360
EndIf
If task=5 Then pX#(1)=400 : pY#(1)=280
;calculate prices
gamPrice=0
If task=1 Then gamPrice=10 ;tickets
If task=2 Then gamPrice=15 ;DVD's
;calculate income
gamIncome=0 : gamIncomePaid=0
If task=1 Then gamIncome=projTicketSales(slot,project)*gamPrice ;ticket sales
If task=2 Then gamIncome=projDvdSales(slot,project)*gamPrice ;DVD sales
If task=3 Then gamIncome=negPayOff ;bonus
If task=4 Then gamIncome=charSalary(gamCrew(slot,1)) ;budget
gamIncome=RoundOff(gamIncome,100)
;calculate cuts
For cyc=1 To no_plays
 pCut(cyc)=0 : pPaid(cyc)=0
 If task=<3 ;royalties
  If cyc=1 And task=<2 Then pCut(cyc)=(gamIncome/100)*charRoyals(gamCrew(slot,cyc))
  If cyc=1 And task=3 Then pCut(cyc)=gamIncome
  If cyc>1 Then pCut(cyc)=(pCut(1)/100)*charRoyals(gamCrew(slot,cyc))
 EndIf
 If task=4;salaries
  pCut(cyc)=charSalary(gamCrew(slot,cyc))
  If cyc>1 And gamResource(slot,6)>0 ;lawyer effects!
   If charVacant(gamCrew(slot,cyc))>0 Or charWorked(gamCrew(slot,cyc))=0 Then pCut(cyc)=0
  EndIf
 EndIf
 If task=5 And cyc>1 And gamResource(slot,cyc-1)>0 ;resources
  pCut(cyc)=resPrice(cyc-1)
  If gamStudio(slot)=4 And cyc=<4 Then pCut(cyc)=0
 EndIf
 pCut(cyc)=RoundOff(pCut(cyc),100) 
Next
oldBank=gamBank(slot)
;frame rating
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
If task=5 Then foc=1 Else foc=0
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
	
	;counters
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PORTAL
    gotim=gotim+1
	If gotim>20 And keytim=0
	 If KeyDown(1) Or KeyDown(28) Or MouseDown(1)
	  If foc=10 Then go=1
     EndIf	
	EndIf
	
	;PROCESS
	;attain default income
	If foc=0 And gotim>20 And keytim=0
	 If gamIncomePaid<gamIncome Then gamIncomePaid=gamIncomePaid+PursueFigure(gamIncomePaid,gamIncome) : PlaySound sMenuBrowse : keytim=2
	 If gamIncomePaid=>gamIncome Then gamIncomePaid=gamIncome : foc=foc+1 : PlaySound sCash : keytim=20
	EndIf
	;attain player incomes
	For cyc=1 To no_plays
	 If foc=cyc And gotim>20 And keytim=0
	  If pPaid(cyc)<pCut(cyc)
	   PlaySound sMenuBrowse : keytim=2
	   changer=PursueFigure(pPaid(cyc),pCut(cyc))
	   pPaid(cyc)=pPaid(cyc)+changer
	   If cyc=1 Then gamIncomePaid=gamIncomePaid-changer
	   If gamIncomePaid<0 Then gamIncomePaid=0
	   If cyc>1 Then pPaid(1)=pPaid(1)-changer
	   If task=<3 And pPaid(1)<0 Then pPaid(1)=0
	  EndIf
	  If pPaid(cyc)=>pCut(cyc) 
	   pPaid(cyc)=pCut(cyc) : foc=foc+1 : keytim=20
	   If pPaid(cyc)>0 Then PlaySound sCash
	   If foc>no_plays Then foc=9 : newBank=gamBank(slot)+pPaid(1)
	  EndIf
	 EndIf
	Next 
	;add to bank
	If foc=9 And gotim>20 And keytim=0
	 changer=PursueFigure(gamBank(slot),newBank)
	 If gamBank(slot)<>newBank Then gamBank(slot)=gamBank(slot)+changer : PlaySound sMenuBrowse : keytim=2
	 satisfied=0
	 If gamBank(slot)=>newBank-100 And gamBank(slot)=<newBank+100 Then satisfied=1
	 ;If changer=>0 And gamBank(slot)=>newBank-100 And gamBank(slot)=<newBank+100 Then satisfied=1
	 ;If changer<0 And gamBank(slot)=<newBank-100 And gamBank(slot)=>newBank+100 Then satisfied=1
	 If satisfied=1 Then gamBank(slot)=newBank : foc=foc+1 : PlaySound sCash : keytim=20
	EndIf 
	;speed up
	If (KeyDown(1) Or MouseDown(1)) And foc=<9 And keytim>1 Then keytim=1
	
 UpdateWorld
 Next
 RenderWorld tween#

 ;DISPLAY
 TileImage gTile
 DrawImage gStudio(gamStudio(slot)),400,65
 ;profile
 SetFont font(1)
 If foc=>1 And foc=<8 And task<>5 Then DrawProfile(gamCrew(slot,foc),-1,-1,0)
 If foc=0 Or foc=>9 Or task=5 Then DrawProfile(gamCrew(slot,1),-1,-1,0)
 ;source
 SetFont font(1)
 If task=>3 Then y=165 Else y=175
 If foc=<1 Then shower=-1 Else shower=99
 If task=1
  DrawOption(shower,400,y-30,"'"+projTitle$(slot,project)+"'","",0,0)
  DrawOption(shower,400,y,"Box Office:",GetFigure$(projTicketSales(slot,project))+" x $"+gamPrice,1,0)
  DrawImage gSpool,330,y-33
 EndIf
 If task=2
  DrawOption(shower,400,y-30,"'"+projTitle$(slot,project)+"'","",0,0)
  DrawOption(shower,400,y,"DVD Sales:",GetFigure$(projDvdSales(slot,project))+" x $"+gamPrice,1,0)
  DrawImage gSpool,330,y-33
 EndIf
 If task=3
  ;DrawOption(shower,400,y-30,"'"+projTitle$(slot,gamProject(slot))+"'","",0,0)
  DrawOption(shower,400,y,"Cash Bonus:","$"+GetFigure$(negPayOff),1,0)
 EndIf
 If task=4
  ;DrawOption(shower,400,y-30,"'"+projTitle$(slot,gamProject(slot))+"'","",0,0)
  DrawOption(shower,400,y,"Studio Budget:","$"+GetFigure$(charSalary(gamCrew(slot,1))),1,0)
  ;DrawImage gSpool,330,y-33
 EndIf
 ;magic number
 SetFont font(2)
 If task<>5 And gamIncomePaid<>0
  If foc=<1 
   Outline("$"+GetFigure$(gamIncomePaid),400,y+25,80,80,80,250,200,0)
  Else
   Outline("$"+GetFigure$(gamIncomePaid),400,y+25,130,130,130,250,250,130)
  EndIf
 EndIf
 ;underlay resource icons
 If task=5
  For cyc=1 To no_plays
   If cyc>1 Then DrawImage gResource(cyc-1),pX#(cyc),pY#(cyc)-54
  Next
 EndIf
 ;character breakdown
 SetFont font(1)
 For cyc=1 To no_plays
  ;highlight line
  If cyc=1
   If foc=1 And task<>5 Then DrawLine(400,y+35,pX#(1),pY#(1))
   If foc=>2 And foc=<8 Then DrawLine(pX#(1),pY#(1),pX#(foc),pY#(foc)) 
   If foc=9 Then DrawLine(pX#(1),pY#(1),600,110)
  EndIf
  If foc=cyc Then DrawImage gMenu(9),pX#(cyc),pY#(cyc)
  ;boxing
  If foc=cyc Or (cyc=1 And foc>0) Then shower=-1 Else shower=99
  If no_plays=<5 Or cyc=1 Then sizer=0 Else sizer=0;2
  If cyc=1 Or task<>5 Then DrawOption(shower,pX#(cyc),pY#(cyc),charName$(gamCrew(slot,cyc)),"",0,sizer)
  If cyc>1 And task=5 Then DrawOption(shower,pX#(cyc),pY#(cyc),resName$(cyc-1),"",0,sizer)
  ;royalties
  If cyc=<foc And task=<3
   If cyc=1 And task=3 Then cut=100 Else cut=charRoyals(gamCrew(slot,cyc))
   If foc=cyc Or (cyc=1 And foc>0)
    Outline(cut+"% =",pX#(cyc)-25,pY#(cyc)+22,100,150,100,175,250,170)
    OutlineStraight("$"+GetFigure$(pPaid(cyc)),pX#(cyc)-5,pY#(cyc)+22,80,80,80,250,200,0)
   Else
    Outline(charRoyals(gamCrew(slot,cyc))+"% =",pX#(cyc)-25,pY#(cyc)+22,180,180,180,80,120,80)
    OutlineStraight("$"+GetFigure$(pPaid(cyc)),pX#(cyc)-5,pY#(cyc)+22,130,130,130,250,250,130)
   EndIf
  EndIf
  ;salary
  If cyc=<foc And task=>4
   r1=130 : g1=130 : b1=130 : r2=250 : g2=250 : b2=130
   If foc=cyc Or (cyc=1 And foc>0) Then r1=80 : g1=80 : b1=80 : r2=250 : g2=200 : b2=0
   If pPaid(cyc)<0 Then r1=170 : g1=170 : b1=170 : r2=200 : g2=0 : b2=0
   namer$="$"+GetFigure$(pPaid(cyc))
   If task=5 And gamStudio(slot)=4 And cyc=>2 And cyc=<4 Then namer$="FREE!"
   If task=4 And cyc>1 And gamResource(slot,6)>0 And (charVacant(gamCrew(slot,cyc))>0 Or charWorked(gamCrew(slot,cyc))=0) 
    r1=170 : g1=170 : b1=170 : r2=200 : g2=0 : b2=0
    namer$="WITHHELD!"
   EndIf
   Outline(namer$,pX#(cyc),pY#(cyc)+22,r1,g1,b1,r2,g2,b2)
  EndIf
 Next
 ;overlap characters
 For cyc=1 To no_plays
  If cyc=1 Or task<>5
   DrawImage charPhoto(gamCrew(slot,cyc)),pX#(cyc),pY#(cyc)-70
   DrawVacancy(gamCrew(slot,cyc),pX#(cyc),pY#(cyc))
  EndIf
 Next
 ;inst 
 If foc=10 Then Outline(">>> CLICK or ESCAPE to proceed >>>",400,575,130,130,130,255,255,255)
 ;cursor
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip 
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;increment sales
If task=1 Then projTicketTakings(slot,project)=projTicketTakings(slot,project)+gamIncome
If task=2 Then projDvdTakings(slot,project)=projDvdTakings(slot,project)+gamIncome
gamIncome=0
;reset resources
If task=5
 For cyc=1 To 6
  If gamResource(slot,cyc)=2 Then gamResource(slot,cyc)=1
 Next
EndIf
;proceed
PlaySound sMenuGo
go=0 : gotim=0 : keytim=10
End Function

;----------------------------------------------------------------------
;////////////////////// 15. WORLD LEADERS /////////////////////////////
;----------------------------------------------------------------------
Function WorldLeaders()
;initiate list
fed=0
GetRankings(1)
;PlaySound sArtReact(3)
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
	 If KeyDown(1) Then go=-1 
	 If MouseDown(1) And foc=3 Then go=-1
	EndIf
	
	;hotspots
	foc=0 
	If MouseX()>270 And MouseX()<530 And MouseY()>15 And MouseY()<105 Then foc=1
	If MouseX()>150 And MouseX()<650 And MouseY()>140 And MouseY()<535 Then foc=2
	
	;CONFIGURE 
	oldPage=page : oldFed=fed
	If gotim>20 And keytim=0
	 ;change label
	 If foc=1
	  If MouseDown(2) Then fed=fed-1 : PlaySound sMenuBrowse : keytim=6
	  If MouseDown(1) Then fed=fed+1 : PlaySound sMenuBrowse : keytim=6
	 EndIf
	 ;change category
	 If foc=2
	  If MouseDown(2) Then page=page-1 : PlaySound sMenuBrowse : keytim=6
	  If MouseDown(1) Then page=page+1 : PlaySound sMenuBrowse : keytim=6
	 EndIf  
	EndIf
	;limits
	If fed<0 Then fed=5
	If fed>5 Then fed=0
	If page<1 Then page=13
	If page>13 Then page=1
	
	;update list
	If fed<>oldFed Or page<>oldPage Then GetRankings(page)
	
 UpdateWorld
 Next
 RenderWorld tween#

 ;DISPLAY
 TileImage gTile
 If fed>0 Then DrawImage gStudio(fed),400,60 Else DrawImage gLogo(2),400,60
 ;RANKINGS
 x=170 : y=160
 For count=1 To 10
  char=chartChar(0,count)
  ;photo
  If char>0
   If count=1 Then DrawImage charPhoto(char),x,y-40 Else DrawImageRect charPhoto(char),x,y+24,0,0,70,52
  EndIf
  ;position
  If count=1 Then SetFont font(4) Else SetFont font(3)
  If CrewMember(char,slot) Then r=255 : g=Rnd(130,220) : b=0 Else r=170 : g=170 : b=170
  Outline(count+".",x+35,y,0,0,0,r,g,b)
  ;character
  SetFont font(2)
  If char>0 Then namer$=charName$(char) Else namer$="-"
  If CrewMember(char,slot) Then out=0 : r=255 : g=Rnd(130,220) : b=0 Else out=200 : r=0 : g=0 : b=0
  OutlineStraight(namer$,x+55,y,out,out,out,r,g,b)
  ;studio
  SetFont font(1) 
  If CrewMember(char,slot) Then r=255 : g=Rnd(130,220) : b=0 Else r=180 : g=90 : b=80
  If char>0 Then namer$=fedName$(charStudio(char)) Else namer$="-"
  Outline(namer$,x+305,y,80,0,0,r,g,b)
  ;value
  SetFont font(2)
  If page=1 Then namer$=GetValue(char)+"%" : header$="Best Overall Characters"
  If page=2 Then namer$=charPop(char)+"%" : header$="Most Popular Characters"
  If page=3 Then namer$=charRep(char)+"%" : header$="Most Reputable Characters"
  If page=4 Then namer$=charAtt(char)+"%" : header$="Most Reliable Characters"
  If page=5 Then namer$=charHap(char)+"%" : header$="Happiest Characters"
  If page=6 Then namer$=charDir(char)+"%" : header$="Best Directors"
  If page=7 Then namer$=charWri(char)+"%" : header$="Best Writers"
  If page=8 Then namer$=charPer(char)+"%" : header$="Best Performers"
  If page=9 Then namer$=charAct(char)+"%" : header$="Best Actors"
  If page=10 Then namer$=charAge(char)+" years" : header$="Youngest Characters"
  If page=11 Then namer$=charAge(char)+" years" : header$="Oldest Characters"
  If page=12 Then namer$=charContract(char)+" weeks" : header$="Most Committed Characters"
  If page=13 Then namer$="$"+GetFigure$(charSalary(char)) : header$="Highest Paid Characters"
  If char=0 Then namer$=""
  If CrewMember(char,slot) Then r=255 : g=Rnd(130,220) : b=0 Else r=130 : g=230 : b=130
  Outline(namer$,x+430,y,50,100,50,r,g,b)
  y=y+40
 Next 
 ;HEADER
 SetFont font(2)
 Outline(header$,400,122,100,100,100,250,230,110)
 ;exit button
 SetFont font(1)
 DrawOption(3,400,570,"<<< EXIT <<<","",0,0)
 ;inst
 If foc=1 And flashTim>20
  Outline("CLICK TO BROWSE",240,50,130,130,130,255,255,255)
  Outline("ROSTERS",240,70,130,130,130,255,255,255) 
  Outline("CLICK TO BROWSE",560,50,130,130,130,255,255,255)
  Outline("ROSTERS",560,70,130,130,130,255,255,255) 
 EndIf
 If foc=2 And flashTim>20
  Outline("CLICK TO BROWSE",80,310,130,130,130,255,255,255)
  Outline("CATEGORIES",80,330,130,130,130,255,255,255) 
  Outline("CLICK TO BROWSE",720,310,130,130,130,255,255,255)
  Outline("CATEGORIES",720,330,130,130,130,255,255,255) 
 EndIf
 ;cursor 
 If foc>0 And foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect 
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
If go=1 Then PlaySound sMenuGo Else PlaySound sMenuBack
screen=9
End Function

;--------------------------------------------------------------------------
;/////////////////////// 16. RETIREMENT SUMMARY ///////////////////////////
;--------------------------------------------------------------------------
Function EndCareer()
;find hall of fame slot
hallInduct=0
For cyc=1 To 10
 If hallChar(cyc)=0 Then hallInduct=cyc
Next
If hallInduct=0
 hi=999999999 : loser=0
 For cyc=1 To 10
  If hallWealth(cyc)<hi Then hi=hallWealth(cyc) : loser=cyc
 Next
 hallInduct=loser
EndIf
;induct into hall of fame
hallName$(hallInduct)=charName$(gamCrew(slot,1))
hallChar(hallInduct)=gamCrew(slot,1)
hallStudio(hallInduct)=gamStudio(slot)
hallWealth(hallInduct)=gamBank(slot)
hallExperience(hallInduct)=gamExperience(slot)
hallAwards(hallInduct)=gamAwards(slot)
hallTalent(hallInduct)=GetValue(gamCrew(slot,1))
;count sales
For project=1 To 10
 If projState(slot,project)=>2 Then hallBoxOffice(hallInduct)=hallBoxOffice(hallInduct)+projTicketTakings(slot,project)
 If projState(slot,project)=>4 Then hallDvdSales(hallInduct)=hallDvdSales(hallInduct)+projDvdTakings(slot,project)
Next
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
	
	;timers
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PORTAL
    gotim=gotim+1
	If gotim>30 
	 If KeyDown(1) Or MouseDown(1) Then go=1
	EndIf 
	
	;PAPER IMPACT
	If gotim=0 
	 PlaySound sPaper  
	 If gamBank(slot)=<250000 Then ProduceSound(sArtReact(1),0,1.0)
	 If gamBank(slot)>250000 And gamBank(slot)=500000 Then ProduceSound(sArtReact(2),0,1.0)
	 If gamBank(slot)>500000 And gamBank(slot)=<1000000 Then ProduceSound(sArtReact(3),0,1.0)
	 If gamBank(slot)>1000000 And gamBank(slot)=<5000000 Then ProduceSound(sArtReact(4),0,1.0)
	 If gamBank(slot)>5000000 Then ProduceSound(sPopReact(5),0,1.0)
	EndIf
	
 UpdateWorld
 Next 
 RenderWorld tween#

 ;DISPLAY
 TileImage gTile
 DrawImage gStudio(gamStudio(slot)),400,65  
 ;show profile
 If gotim>10 Then DrawProfile(gamCrew(slot,1),-1,-1,0)
 ;CONSTRUCT NEWSPAPER
 If gotim>0
  ;get context
  g=GetGender(gamCrew(slot,1))
  ;mock-up
  headline$="GAME OVER"
  DrawImage gNewspaper,400,370
  SetFont font(0) : Color 110,110,110
  Text 132,263,"The Nation's #1 Newspaper",0,1
  Text 440,263,textWeek$(gamWeek(slot))+" of "+textMonth$(gamMonth(slot))+" "+gamYear(slot),1,1
  Text 635,263,"50 Cents",0,1
  ;character display
  DrawImage charPhoto(gamCrew(slot,1)),545,400
  ;headline
  SetFont fontNews(2) : Color 0,0,0
  Text 405,305,"GAME OVER",1,1
  ;story
  SetFont fontNews(1)
  Text 405,508,"After "+gamExperience(slot)+" weeks in the business, "+charName$(gamCrew(slot,1))+" has retired.",1,1
  Text 405,536,He$(g)+" amassed a fortune of $"+GetFigure$(gamBank(slot))+", and received "+gamAwards(slot)+" awards...",1,1
 EndIf
 ;cursor
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;proceed
PlaySound sMenuGo
;delete career
For count=1 To 8
 gamCrew(slot,count)=0
Next
SaveProgress()
SaveWorld()
SaveChars()
screen=15
End Function

;---------------------------------------------------------------------
;////////////////////// 15. HALL OF FAME /////////////////////////////
;---------------------------------------------------------------------
Function HallOfFame()
;initiate list
CareerRankings(1)
PlaySound sArtReact(4)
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
	
	;timers
	keytim=keytim-1
	If keytim<1 Then keytim=0
	flashTim=flashTim+1
	If flashTim>70 Then flashTim=0  
	
	;PORTAL
    gotim=gotim+1
	If gotim>20 
	 If KeyDown(1) Then go=-1 
	 If MouseDown(1) And foc=2 Then go=-1
	EndIf
	
	;hotspots
	foc=0
	If MouseX()>150 And MouseX()<650 And MouseY()>140 And MouseY()<535 Then foc=1
	
	;CONFIGURE 
	oldPage=page
	If gotim>20 And keytim=0
	 ;change category
	 If foc=1
	  If MouseDown(2) Then page=page-1 : PlaySound sMenuBrowse : keytim=6
	  If MouseDown(1) Then page=page+1 : PlaySound sMenuBrowse : keytim=6
	 EndIf  
	 ;reset!
	 If KeyDown(29) And KeyDown(19)
	  PlaySound sTrash : keytim=10 : oldPage=-1
      For count=1 To 10
       hallChar(count)=0
      Next
	 EndIf
	EndIf
	;limits
	If page<1 Then page=6
	If page>6 Then page=1
	
	;update list
	If page<>oldPage Then CareerRankings(page)
	
 UpdateWorld
 Next
 RenderWorld tween#

 ;DISPLAY
 TileImage gTile
 DrawImage gLogo(2),400,60
 ;RANKINGS
 x=170 : y=160
 For count=1 To 10
  cyc=chartChar(0,count)
  ;photo
  If hallChar(cyc)>0
   If count=1 Then DrawImage charPhoto(hallChar(cyc)),x,y-40 Else DrawImageRect charPhoto(hallChar(cyc)),x,y+24,0,0,70,52
  EndIf
  ;position
  If count=1 Then SetFont font(4) Else SetFont font(3)
  If hallChar(cyc)>0 And cyc=hallInduct Then r=255 : g=Rnd(130,220) : b=0 Else r=170 : g=170 : b=170
  Outline(count+".",x+35,y,0,0,0,r,g,b)
  ;character
  SetFont font(2)
  If hallChar(cyc)>0 And cyc=hallInduct Then out=0 : r=255 : g=Rnd(130,220) : b=0 Else out=200 : r=0 : g=0 : b=0
  If hallChar(cyc)>0 Then namer$=hallName$(cyc) Else namer$="-"
  OutlineStraight(namer$,x+55,y,out,out,out,r,g,b)
  ;studio
  SetFont font(1) 
  If hallChar(cyc)>0 And cyc=hallInduct Then r=255 : g=Rnd(130,220) : b=0 Else r=180 : g=90 : b=80
  If hallChar(cyc)>0 Then namer$=fedName$(hallStudio(cyc)) Else namer$=""
  Outline(namer$,x+305,y,80,0,0,r,g,b)
  ;value
  SetFont font(2)
  If page=1 Then namer$="$"+GetFigure$(hallWealth(cyc)) : header$="Wealthiest Careers"
  If page=2 Then namer$="$"+GetFigure$(hallBoxOffice(cyc)) : header$="Box Office Takings"
  If page=3 Then namer$="$"+GetFigure$(hallDvdSales(cyc)) : header$="DVD Sales"
  If page=4 Then namer$=hallExperience(cyc)+" weeks" : header$="Longest Careers" 
  If page=5 Then namer$=hallAwards(cyc)+" awards" : header$="Most Acclaimed Careers"
  If page=6 Then namer$=hallTalent(cyc)+"%" : header$="Most Talented Careers"
  If hallChar(cyc)=0 Then namer$=""
  If hallChar(cyc)>0 And cyc=hallInduct Then r=255 : g=Rnd(130,220) : b=0 Else r=130 : g=230 : b=130
  Outline(namer$,x+430,y,50,100,50,r,g,b)
  y=y+40
 Next 
 ;HEADER
 SetFont font(2)
 Outline(header$,400,119,100,100,100,250,230,110)
 ;exit button
 SetFont font(1)
 DrawOption(2,400,570,"<<< EXIT <<<","",0,0)
 ;inst
 If foc=1 And flashTim>20
  Outline("CLICK TO BROWSE",80,310,130,130,130,255,255,255)
  Outline("CATEGORIES",80,330,130,130,130,255,255,255) 
  Outline("CLICK TO BROWSE",720,310,130,130,130,255,255,255)
  Outline("CATEGORIES",720,330,130,130,130,255,255,255) 
 EndIf
 ;cursor 
 If foc>0 And foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect 
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
If go=1 Then PlaySound sMenuGo Else PlaySound sMenuBack
If hallInduct>0 
 hallInduct=0
 screen=17
Else
 screen=13
EndIf
End Function

;-------------------------------------------------------------------
;///////////////////////// RELATED FUNCTIONS ///////////////////////
;-------------------------------------------------------------------

;GET CHARACTER RANKINGS
Function GetRankings(category)
 ;reset checkers
 For count=1 To 10
  chartChar(0,count)=0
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
   included=1
   If fed=0 And charStudio(char)=5 Then included=0
   If charRanked(char)=0 And charStudio(char)=<5 And included=1
    If category=1 And GetValue(char)>hi Then hi=GetValue(char) : leader=char
    If category=2 And charPop(char)>hi Then hi=charPop(char) : leader=char
    If category=3 And charRep(char)>hi Then hi=charRep(char) : leader=char
    If category=4 And charAtt(char)>hi Then hi=charAtt(char) : leader=char
    If category=5 And charHap(char)>hi Then hi=charHap(char) : leader=char
    If category=6 And charDir(char)>hi Then hi=charDir(char) : leader=char
    If category=7 And charWri(char)>hi Then hi=charWri(char) : leader=char
    If category=8 And charPer(char)>hi Then hi=charPer(char) : leader=char
    If category=9 And charAct(char)>hi Then hi=charAct(char) : leader=char
    If category=10 And charAge(char)<hi Then hi=charAge(char) : leader=char
    If category=11 And charAge(char)>hi Then hi=charAge(char) : leader=char
    If category=12 And charContract(char)>hi Then hi=charContract(char) : leader=char
    If category=13 And charSalary(char)>hi Then hi=charSalary(char) : leader=char
   EndIf
  Next
  chartChar(0,finder)=leader : charRanked(leader)=finder
 Next
End Function

;GET CAREER RANKINGS
Function CareerRankings(category)
 ;reset checkers
 For count=1 To 10
  chartChar(0,count)=0
 Next
 For count=1 To 10
  charRanked(count)=0
 Next
 ;find top 10
 For finder=1 To 10
  hi=-1 : leader=0
  For cyc=1 To 10
   If hallChar(cyc)>0 And charRanked(cyc)=0
    If category=1 And hallWealth(cyc)>hi Then hi=hallWealth(cyc) : leader=cyc
    If category=2 And hallBoxOffice(cyc)>hi Then hi=hallBoxOffice(cyc) : leader=cyc
    If category=3 And hallDvdSales(cyc)>hi Then hi=hallDvdSales(cyc) : leader=cyc
    If category=4 And hallExperience(cyc)>hi Then hi=hallExperience(cyc) : leader=cyc
    If category=5 And hallAwards(cyc)>hi Then hi=hallAwards(cyc) : leader=cyc
    If category=6 And hallTalent(cyc)>hi Then hi=hallTalent(cyc) : leader=cyc
   EndIf
  Next
  chartChar(0,finder)=leader : charRanked(leader)=finder
 Next
End Function

;PURSUE FIGURE
Function PursueFigure(current,target)
 ;working values
 differ=target-current
 value=0
 ;negative values
 If differ<0 Then value=-1
 If differ=<10 Then value=-10
 If differ=<100 Then value=-100
 If differ=<-500 Then value=-100
 If differ=<-5000 Then value=-1000
 If differ=<-50000 Then value=-10000
 If differ=<-500000 Then value=-100000
 If differ=<-5000000 Then value=-1000000
 ;positive values
 If differ>0 Then value=1
 If differ=>10 Then value=10
 If differ=>100 Then value=100
 If differ=>500 Then value=100
 If differ=>5000 Then value=1000
 If differ=>50000 Then value=10000
 If differ=>500000 Then value=100000
 If differ=>5000000 Then value=1000000
 Return value
End Function

;ENTER CHARTS
Function EnterCharts(project,task) ;1=box office, 2=DVD 
 ;find viable spot
 For cyc=1 To 80
  If CrewMember(chartChar(slot,cyc),0)=0 Or chartValue(slot,cyc)=0
   If task=1 And cyc=<40 Then projChart(slot,project)=cyc : Exit
   If task=2 And cyc>40 Then projChart(slot,project)=cyc : Exit
  EndIf
 Next
 ;enter new information
 cyc=projChart(slot,project)
 chartTitle$(slot,cyc)=projTitle$(slot,project)
 chartChar(slot,cyc)=gamCrew(slot,1)
 If projGenre(slot,project)=0 ;mixed genre
  chartPop(slot,cyc)=((GetStarPower(project)*2)+GetRepPower(project))/3
  chartValue(slot,cyc)=(ProjectRating(project,3)*12)+(ProjectRating(project,4)*8)
 EndIf
 If projGenre(slot,project)=1 ;action genre
  chartPop(slot,cyc)=((GetStarPower(project)*4)+GetRepPower(project))/5
  chartValue(slot,cyc)=(ProjectRating(project,3)*16)+(ProjectRating(project,4)*4)
 EndIf
 If projGenre(slot,project)=2 ;drama genre
  chartPop(slot,cyc)=(GetStarPower(project)+(GetRepPower(project)*2))/3
  chartValue(slot,cyc)=(ProjectRating(project,3)*10)+(ProjectRating(project,4)*10) 
 EndIf
 chartDecline(slot,cyc)=ProjectRating(project,4)
 chartSales(slot,cyc)=0
 chartPos(slot,cyc)=0
 ;acknowledge release
 If task=1 Then projState(slot,project)=2 : projTicketTakings(slot,project)=0 : gamDelivered(slot)=1
 If task=2 Then projState(slot,project)=4 : projDvdTakings(slot,project)=0
 ;take schedule to cinema!
 dater=GetDate()+1
 If task=1 And dater=<48 And gamSchedule(slot,dater)<>10 And gamSchedule(slot,dater)<>11 
  gamSchedule(slot,dater)=27
 EndIf
End Function

;GET RANDOM MOVIE TITLE
Function GetMovieTitle$()
 randy=Rnd(1,120)
 If randy=1 Then namer$="The Wonderful Storm"
 If randy=2 Then namer$="Fertile Mind"
 If randy=3 Then namer$="Winning Is Easy"
 If randy=4 Then namer$="The Woman Knows"
 If randy=5 Then namer$="Where's The Body?"
 If randy=6 Then namer$="Don't Be Shy"
 If randy=7 Then namer$="Warrior Wisdom"
 If randy=8 Then namer$="Under Development"
 If randy=9 Then namer$="The Dead Tree"
 If randy=10 Then namer$="World War Alpha"
 If randy=11 Then namer$="That Love Triangle"
 If randy=12 Then namer$="Fat Sow"
 If randy=13 Then namer$="Sure Shot"
 If randy=14 Then namer$="Wrecked"
 If randy=15 Then namer$="The Victim"
 If randy=16 Then namer$="Infinite Trigger"
 If randy=17 Then namer$="Savage Streets"
 If randy=18 Then namer$="Popscene"
 If randy=19 Then namer$="Big Bumps"
 If randy=20 Then namer$="The Pornographer"
 If randy=21 Then namer$="End Of Times"
 If randy=22 Then namer$="The Dark Side"
 If randy=23 Then namer$="Dog With Two Dicks"
 If randy=24 Then namer$="Gang Green"
 If randy=25 Then namer$="Easy Lover"
 If randy=26 Then namer$="We All Wish"
 If randy=27 Then namer$="Flesh Is Grass"
 If randy=28 Then namer$="Cracking Up"
 If randy=29 Then namer$="Half Empty"
 If randy=30 Then namer$="Bladder Chimp"
 If randy=31 Then namer$="The Piston Pecker"
 If randy=32 Then namer$="Trust In Jesus"
 If randy=33 Then namer$="Allah Is Great"
 If randy=34 Then namer$="The Cat Likes Ass"
 If randy=35 Then namer$="Moe's Magic Melons"
 If randy=36 Then namer$="Architect Of Life"
 If randy=37 Then namer$="Punished For Nothing"
 If randy=38 Then namer$="As The World Turns"
 If randy=39 Then namer$="Pinch Me"
 If randy=40 Then namer$="Eyes Wide Open"
 If randy=41 Then namer$="Seven Days"
 If randy=42 Then namer$="Run To The Sun"
 If randy=43 Then namer$="Reasonable Doubt"
 If randy=44 Then namer$="Sticky Green"
 If randy=45 Then namer$="Streets Are Watching"
 If randy=46 Then namer$="The Dead Dance"
 If randy=47 Then namer$="Disco Inferno"
 If randy=48 Then namer$="Dog Collar"
 If randy=49 Then namer$="Who's With Me?"
 If randy=50 Then namer$="The Roman Road"
 If randy=51 Then namer$="Eagles Fly Alone"
 If randy=52 Then namer$="Maverick Mentality"
 If randy=53 Then namer$="Way Of The Fist"
 If randy=54 Then namer$="You Versus Me"
 If randy=55 Then namer$="The Silent Flute"
 If randy=56 Then namer$="Game Of Life"
 If randy=57 Then namer$="Home To Roost"
 If randy=58 Then namer$="The Killing Club"
 If randy=59 Then namer$="Mother Of Invention"
 If randy=60 Then namer$="Window To Truth"
 If randy=61 Then namer$="The Buck Stops Here"
 If randy=62 Then namer$="The Samurai Code"
 If randy=63 Then namer$="Enter The Ninja"
 If randy=64 Then namer$="Fatal Fury"
 If randy=65 Then namer$="Butter Wouldn't Melt"
 If randy=66 Then namer$="The Prototype"
 If randy=67 Then namer$="Computer Love"
 If randy=68 Then namer$="Comic Book Killer"
 If randy=69 Then namer$="Shrew Night"
 If randy=70 Then namer$="Country Club"
 If randy=71 Then namer$="Naked Pistol"
 If randy=72 Then namer$="Days Of Blunder"
 If randy=73 Then namer$="A Few Decent People"
 If randy=74 Then namer$="Punk Friction"
 If randy=75 Then namer$="Antisocial Behaviour"
 If randy=76 Then namer$="Come Like A Fountain"
 If randy=77 Then namer$="How Rude!"
 If randy=78 Then namer$="Listen Carefully"
 If randy=79 Then namer$="The Third Testament"
 If randy=80 Then namer$="All About The Game"
 If randy=81 Then namer$="Paper Chase"
 If randy=82 Then namer$="Ready To Die"
 If randy=83 Then namer$="Cocky Confession"
 If randy=84 Then namer$="The Cocky Bartender"
 If randy=85 Then namer$="Top Fun"
 If randy=86 Then namer$="Number One Gun"
 If randy=87 Then namer$="A River Crossed"
 If randy=88 Then namer$="The Mountain Map"
 If randy=89 Then namer$="Worthless Treasure"
 If randy=90 Then namer$="You Only Live Once"
 If randy=91 Then namer$="The Last Funeral"
 If randy=92 Then namer$="Galactic Menace"
 If randy=93 Then namer$="Phantom Of The Stars"
 If randy=94 Then namer$="L Plates"
 If randy=95 Then namer$="Right On Cue"
 If randy=96 Then namer$="Rick Dangerous"
 If randy=97 Then namer$="Double Dragon"
 If randy=98 Then namer$="Triple Threat"
 If randy=99 Then namer$="Mother Thuggers"
 If randy=100 Then namer$="Curtains Down"
 If randy=101 Then namer$="What She Wants"
 If randy=102 Then namer$="Never Say Never"
 If randy=103 Then namer$="Winter Fuel"
 If randy=104 Then namer$="The Paedophile"
 If randy=105 Then namer$="Pussy Patrol"
 If randy=106 Then namer$="Gold Rush"
 If randy=107 Then namer$="Night And Day"
 If randy=108 Then namer$="Mumma Cunta"
 If randy=109 Then namer$="The Contender"
 If randy=110 Then namer$="Uncle Slasher"
 If randy=111 Then namer$="Trigger Happy"
 If randy=112 Then namer$="Afraid To Ask"
 If randy=113 Then namer$="We Know Nothing"
 If randy=114 Then namer$="Heaven's Door"
 If randy=115 Then namer$="Hell's Kitchen"
 If randy=116 Then namer$="The Golden Egg"
 If randy=117 Then namer$="Ghetto Music"
 If randy=118 Then namer$="Book Of Rhymes"
 If randy=119 Then namer$="The Love Below"
 If randy=120 Then namer$="Rich Bitch"
 Return namer$
End Function