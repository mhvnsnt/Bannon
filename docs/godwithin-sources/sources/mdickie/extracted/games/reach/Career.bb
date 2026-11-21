;//////////////////////////////////////////////////////////////////////////////
;---------------------------- REACH: CAREER ISSUES ----------------------------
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
	 ;proceed
	 If KeyDown(28) Or ButtonPressed() Or MouseDown(1) Then go=1
	EndIf
	
	;CONFIGURATION 
	If gotim>20 And keytim=0
	 ;highlight option
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : PlaySound sMenuSelect : keytim=6
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : PlaySound sMenuSelect : keytim=6   
	EndIf  
	;limits
	If foc<1 Then foc=2
	If foc>2 Then foc=1     
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 DrawImage gBackground,rX#(400),rY#(300)
 DrawImage gLogo(1),rX#(400),rY#(135)
 DrawImage gMDickie,rX#(400),rY#(530) 
 ;message
 SetFont font(4)
 y=rY#(295)
 Outline("This folder already has a universe on file.",rX#(400),y-30,0,0,0,255,255,255)
 Outline("Would you like to insert a new character",rX#(400),y,0,0,0,255,255,255)
 Outline("into that one or start from scratch?",rX#(400),y+30,0,0,0,255,255,255) 
 ;options
 DrawOption(1,rX#(400),rY#(390),"INHERIT UNIVERSE","")  
 DrawOption(2,rX#(400),rY#(430),"REPLACE UNIVERSE","")  
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect  
 DrawImage gCursor,MouseX(),MouseY()

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;proceed
Loader("Please Wait","Generating Career")
PlaySound sMenuGo 
FreeTimer timer
;re-use slot
If foc=1
 SwitchSlot(targetSlot)
 cupSlot=3+slot
 GenerateCareer() 
 slotActive(slot)=1
 SaveUniverse()
 SaveProgress(slot)
 SaveWorld(slot)
 SaveChars(slot)
 SavePhotos(slot) 
 editChar=gamChar
 screen=51 : screenAgenda=5
EndIf
;reset slot
If foc=2
 Loader("Please Wait","Generating Career")
 SwitchSlot(0)
 slot=targetSlot
 cupSlot=3+slot 
 GenerateCareer()  
 gamFatality=0
 slotActive(slot)=1
 SaveUniverse()
 SaveProgress(slot)
 SaveWorld(slot)
 SaveChars(slot)
 SavePhotos(slot)  
 editChar=gamChar
 screen=51 : screenAgenda=5
EndIf
End Function

;//////////////////////////////////////////////////////////////////////////////
;------------------------------ 20. CALENDAR ----------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function Calendar()
;force tournament date if not resolved
If gamSchedule(gamDate-1)=4 And TournamentStatus(gamChar)>0 Then gamSchedule(gamDate)=4
;monitor schedule
fed=charFed(gamChar)
For count=gamDate To 48
 If gamSchedule(count)=>1 And gamSchedule(count)=<3 And charFed(gamOpponent(count))=>4 Then gamSchedule(count)=0
 If gamSchedule(count)=>1 And gamSchedule(count)=<2
  If gamSchedule(count)=1 And charRank(gamChar)<fedSize(fed) Then gamOpponent(count)=FindRanked(fed,charRank(gamChar)+1)
  If gamSchedule(count)=1 And charRank(gamChar)=fedSize(fed) Then gamOpponent(count)=FindRanked(fed,charRank(gamChar)-1)
  If gamSchedule(count)=2 And charRank(gamChar)>1 Then gamOpponent(count)=FindRanked(fed,charRank(gamChar)-1)
  If gamSchedule(count)=2 And charRank(gamChar)=1 Then gamOpponent(count)=FindRanked(fed,charRank(gamChar)+1) 
  gamMatch(count)=5 : gamRounds(count)=6
  gamVenue(count)=Rnd(1,10)
 EndIf
 If gamSchedule(count)=4
  gamOpponent(count)=0
  gamMatch(count)=5 : gamRounds(count)=0
  For b=1 To 32
   If cupBracket(cupSlot,b,1)=gamChar And cupResult(cupSlot,b)>0 And cupResult(cupSlot,b)<>1 Then gamSchedule(count)=0
   If cupBracket(cupSlot,b,2)=gamChar And cupResult(cupSlot,b)>0 And cupResult(cupSlot,b)<>2 Then gamSchedule(count)=0
  Next
 EndIf
Next
;confirm tournament details
If gamSchedule(gamDate)=4
 For b=1 To 32
  If cupResult(cupSlot,b)=0
   If cupBracket(cupSlot,b,1)=gamChar Then gamOpponent(gamDate)=cupBracket(cupSlot,b,2) : cupFoc(cupSlot)=b
   If cupBracket(cupSlot,b,2)=gamChar Then gamOpponent(gamDate)=cupBracket(cupSlot,b,1) : cupFoc(cupSlot)=b
  EndIf
 Next
 If CupStage(cupFoc(cupSlot))=1 Then gamRounds(gamDate)=12
 If CupStage(cupFoc(cupSlot))=2 Then gamRounds(gamDate)=10
 If CupStage(cupFoc(cupSlot))=3 Then gamRounds(gamDate)=8
 If CupStage(cupFoc(cupSlot))=4 Then gamRounds(gamDate)=6
 If CupStage(cupFoc(cupSlot))=5 Then gamRounds(gamDate)=4
EndIf
;frame rating
timer=CreateTimer(30)
;MAIN LOOP
scroll=gamScroll : scrollTim=0 : scrollSpeed=5
foc=7 : oldfoc=foc : subfoc=0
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
	 ;leave
	 If KeyDown(1) Then go=-1
	 ;proceed
	 If KeyDown(28) Or ButtonPressed() Or (MouseDown(1) And MouseY()>rY#(300))
	  If foc=8 Then go=-1 Else go=1
	 EndIf
	EndIf
	
	;CONFIGURATION 
	If gotim>20 And keytim=0
	 ;highlight option
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=6
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=6 
	 ;create cup
	 If KeyDown(29) And KeyDown(20) And cupSize(cupSlot)=0
	  PlaySound sCrowd(6) : keytim=10
	  GenerateTournament(32,4,gamDate+1)
	 EndIf 
	 ;create opponent
	 If KeyDown(29) And KeyDown(50) And gamSchedule(gamDate)=<3
	  PlaySound sCrowd(2) : keytim=10
	  gamSchedule(gamDate)=3
	  Repeat
       gamOpponent(gamDate)=Rnd(1,no_chars)
      Until charFed(gamOpponent(gamDate))=<3 And gamOpponent(gamDate)<>gamChar
      gamMatch(gamDate)=5 : gamRounds(gamDate)=12
      gamVenue(gamDate)=Rnd(11,26)
     EndIf
     ;create injury
     If KeyDown(29) And KeyDown(23) 
      If InjuryStatus(gamChar)>0
       PlaySound sTrash : keytim=10
       For count=0 To 5
        charInjured(gamChar,count)=0
       Next
       charHealth(gamChar)=100
      Else
       PlaySound sAgony(Rnd(1,3)) : keytim=10
       charInjured(gamChar,0)=Rnd(1,8)
       charHealth(gamChar)=0
      EndIf
     EndIf
     ;change bank balance
     If KeyDown(56) And KeyDown(12) Then PlaySound sCash : charBank(gamChar)=charBank(gamChar)-1000 : keytim=5
     If KeyDown(56) And KeyDown(13) Then PlaySound sCash : charBank(gamChar)=charBank(gamChar)+1000 : keytim=5 
	EndIf  
	;limits
	If foc<1 Then foc=8
	If foc>8 Then foc=1 
	
	;SCROLLING
	;aim for current
	scrollTim=scrollTim-1
	If scrollTim<0 Then scrollTim=0
	If scrollTim=0 Then scrollTarget=-((GetMonth(gamDate)-1)*255)
	If MouseDown(1)=0 Then scrollSpeed=scrollSpeed+1  
	If scrollSpeed>100 Then scrollSpeed=100
	;override with browsing
	If KeyDown(203)
	 If scrollSpeed<5 Then scrollSpeed=5
	 scrollTarget=scrollTarget+scrollSpeed : scrollTim=100 
	EndIf
	If KeyDown(205)
	 If scrollSpeed<5 Then scrollSpeed=5
	 scrollTarget=scrollTarget-scrollSpeed : scrollTim=100
	EndIf
	If MouseY()>rY#(185)-45 And MouseY()<rY#(185)+45 And MouseDown(1)
	 If scrollTim<99 Then void=MouseXSpeed()
	 scroll=scroll+MouseXSpeed()
	 scrollSpeed=0 : scrollTim=100 
	EndIf
	If scrollTim>0 And scrollTim<100 Then scrollSpeed=0
	;pursue target  
	If scrollTarget>0 Then scrollTarget=0
	If scrollTarget<-(11*255) Then scrollTarget=-(11*255)  
	If scroll<scrollTarget Then scroll=scroll+scrollSpeed
	If scroll>scrollTarget Then scroll=scroll-scrollSpeed 
	If scroll=>scrollTarget-scrollSpeed And scroll=<scrollTarget+scrollSpeed Then scroll=scrollTarget  
	;limits
	If scroll>0 Then scroll=0
	If scroll<-(11*255) Then scroll=-(11*255)  
	If scroll=scrollTarget And scrollTim<100 Then scrollSpeed=0
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 DrawImage gBackground,rX#(400),rY#(300)
 DrawImage gLogo(2),rX#(400),rY#(65)
 ;profile
 char=gamChar
 ;If foc=4 And charManager(gamChar)>0 Then char=charManager(gamChar)
 If subFoc>0 And gamSchedule(subFoc)>0 And gamOpponent(subFoc)>0 And InjuryDate(subFoc)=0 Then char=gamOpponent(subFoc)
 DrawProfile(char,-1,-1,0)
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
   If scrollTim<100 And MouseX()=>dateX-21 And MouseX()=<dateX+28 And MouseY()=>y-37 And MouseY()=<y+20
    subFoc=GetDate(month,week)
   EndIf
   If (GetMonth(gamDate)=month And GetWeek(gamDate)=week) Or GetDate(month,week)=subFoc
    DrawImage gDateHighlight,dateX,y-13
    Color 255,240,100 : Rect dateX-25,y-38,51,51,0
   EndIf
   If InjuryDate(GetDate(month,week))=0
    showEvent=gamSchedule(GetDate(month,week))
    If gamSchedule(GetDate(month,week))=1 And (charRank(gamChar)<fedSize(charFed(gamChar)) Or GetDate(month,week)<gamDate) Then showEvent=1
    If gamSchedule(GetDate(month,week))=1 And charRank(gamChar)=fedSize(charFed(gamChar)) And GetDate(month,week)=>gamDate Then showEvent=2 
    If gamSchedule(GetDate(month,week))=2 And (charRank(gamChar)>1 Or GetDate(month,week)<gamDate) Then showEvent=2
    If gamSchedule(GetDate(month,week))=2 And charRank(gamChar)=1 And GetDate(month,week)=>gamDate Then showEvent=1
    DrawImage gEvent(showEvent),dateX,y-13
   EndIf
   If InjuryDate(GetDate(month,week)) Then DrawImage gInjuryDate,dateX,y-13
   If GetDate(month,week)<gamDate
    DrawImage gHistory(0),dateX,y-13
    If gamSchedule(GetDate(month,week))>0 And gamResult(GetDate(month,week))=-1 Then DrawImage gHistory(1),dateX,y-13
    If gamSchedule(GetDate(month,week))>0 And gamResult(GetDate(month,week))=2 Then DrawImage gHistory(2),dateX,y-13
   EndIf
   Color 0,0,0 : Rect dateX-23,y-37,7,10,1
   Color 155,155,155 : Rect dateX-26,y-39,8,11,1
   If (GetMonth(gamDate)=month And GetWeek(gamDate)=week) Or GetDate(month,week)=subFoc
    Color 255,255,255 : Rect dateX-26,y-39,8,11,1
   EndIf
   Color 0,0,0 : Rect dateX-26,y-39,8,11,0
   SetFont font(0)
   Outline(week,dateX-22,y-34,0,0,0,0,0,0)
   If gamMission>0 And GetDate(month,week)=gamDeadline Then DrawImage charPhoto(fedBooker(4)),dateX-25,y-28
   dateX=dateX+50
  Next
  x=x+255
 Next
 ;DESCRIPTION
 ;establish which details to show
 If subFoc>0 Then showDate=subFoc Else showDate=gamDate
 showEvent=0
 If gamSchedule(showDate)=1 And (charRank(gamChar)<fedSize(charFed(gamChar)) Or showDate<gamDate) Then showEvent=1
 If gamSchedule(showDate)=1 And charRank(gamChar)=fedSize(charFed(gamChar)) And showDate=>gamDate Then showEvent=2 
 If gamSchedule(showDate)=2 And (charRank(gamChar)>1 Or showDate<gamDate) Then showEvent=2
 If gamSchedule(showDate)=2 And charRank(gamChar)=1 And showDate=>gamDate Then showEvent=1 
 If gamSchedule(showDate)=3 Then showEvent=3
 If gamSchedule(showDate)=4 Then showEvent=4 
 If InjuryDate(showDate) Then showEvent=-1 
 ;event type
 y=rY#(265)
 SetFont font(3)
 If showEvent=-1 Then Outline("INJURED",rX#(400),y-11,0,0,0,200,50,50)
 If showEvent=0 Then Outline("EMPTY",rX#(400),y-11,0,0,0,150,150,150)
 If showEvent=1 Then Outline("RANK DEFEND",rX#(400),y-21,0,0,0,90,160,200)
 If showEvent=2 Then Outline("RANK ATTACK",rX#(400),y-21,0,0,0,100,220,80)
 If showEvent=3 Then Outline("PAY-PER-VIEW",rX#(400),y-21,0,0,0,200,100,230)
 If showEvent=4 Then Outline("TOURNAMENT",rX#(400),y-21,0,0,0,250,200,100)
 ;opponent line
 SetFont font(3)
 v=gamOpponent(showDate)
 If showEvent=-1 And gamSchedule(showDate)=-1 Then Outline("Unable to fight...",rX#(400),y+10,0,0,0,255,255,255)
 If showEvent=-1 And gamSchedule(showDate)>-1
  If InjuryStatus(gamChar)=<1 Then Outline("Unable to fight until next week...",rX#(400),y+10,0,0,0,255,255,255)
  If InjuryStatus(gamChar)>1 Then Outline("Unable to fight for the next "+InjuryStatus(gamChar)+" weeks...",rX#(400),y+10,0,0,0,255,255,255)
 EndIf
 If showEvent=0 Then Outline("Nothing scheduled...",rX#(400),y+10,0,0,0,255,255,255)
 If showEvent>0
  If showDate<gamDate
   If gamResult(showDate)=-1 Then Outline("Lost to "+charName$(v),rX#(400),y,0,0,0,255,255,255)
   If gamResult(showDate)=1 Then Outline("Tied with "+charName$(v),rX#(400),y,0,0,0,255,255,255)
   If gamResult(showDate)=2 Then Outline("Defeated "+charName$(v),rX#(400),y,0,0,0,255,255,255)
  Else
   If showEvent=>1 And showEvent=<2 Then Outline("Vs #"+charRank(v)+": "+charName$(v),rX#(400),y,0,0,0,255,255,255)
   If showEvent=>3 And v>0 Then Outline("Vs "+charName$(v),rX#(400),y,0,0,0,255,255,255)
   If showEvent=>3 And v=0 Then Outline("Vs ???",rX#(400),y,0,0,0,255,255,255)
  EndIf
 EndIf
 ;context info
 If showEvent>0
  SetFont font(1)
  If gamRounds(showDate)>0 Then prefix$=gamRounds(showDate)+"-Round " Else prefix$=""
  Outline(prefix$+""+textMatch$(gamMatch(showDate)),rX#(400),y+20,0,0,0,200,200,200)
  ;Outline(prefix$+""+textMatch$(gamMatch(showDate))+" @ "+textArena$(gamVenue(showDate)),rX#(400),y+20,0,0,0,200,200,200)
 EndIf
 ;OPTIONS
 y=321
 DrawOption(1,rX#(400),rY#(y),"RANKINGS","")
 DrawOption(2,rX#(400),rY#(y+32),"EDIT CHARACTER","")
 DrawOption(3,rX#(400),rY#(y+64),"TRAINING","")
 DrawOption(4,rX#(400),rY#(y+98),"HIRE MANAGER","")
 If foc=4 And charManager(gamChar)>0 Then DrawProfile(charManager(gamChar),rX#(400)-190,rY#(y+98)-50,0) 
 DrawOption(5,rX#(400),rY#(y+130),"ARRANGE FIGHT","")
 DrawOption(6,rX#(400),rY#(y+162),"RETIRE!","")
 DrawOption(7,rX#(400),rY#(523),">>> PROCEED >>>","") 
 DrawOption(8,rX#(400),rY#(555),"<<< SAVE & EXIT <<<","")  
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
 If foc=1 Then screen=11 : screenAgenda=2 ;study rosters
 If foc=2 Then editChar=gamChar : screen=51 : screenAgenda=1 ;edit character
 If foc=3 Then screen=54 ;training
 If foc=4 Then fed=foc : screen=12 : screenAgenda=3 ;hire manager
 If foc=5 Then screen=11 : screenAgenda=4 ;arrange match
 If foc=6 ;retire
  If charManager(gamChar)>0 Then negChar=charManager(gamChar) Else negChar=fedBooker(4)
  negTopic=1 : negSetting=1
  screen=53 
 EndIf
EndIf
;proceed
If go=1 And foc=7
 If gamSchedule(gamDate)=1 And charRank(gamChar)=fedSize(charFed(gamChar)) Then gamSchedule(gamDate)=2
 If gamSchedule(gamDate)=2 And charRank(gamChar)=1 Then gamSchedule(gamDate)=1 
 If gamSchedule(gamDate)>0 And InjuryStatus(gamChar)=0
  For cyc=1 To optPlayLim
   pChar(cyc)=0
   pControl(cyc)=0
  Next
  no_plays=2+optReferee
  If TranslateRank(gamChar,0)<TranslateRank(gamOpponent(gamDate),0)
   pChar(1)=gamChar : pControl(1)=3
   pChar(2)=gamOpponent(gamDate)
  Else
   pChar(1)=gamOpponent(gamDate)
   pChar(2)=gamChar : pControl(2)=3
  EndIf
  If optReferee>0
   Repeat
    randy=Rnd(0,1)
    If randy=0 Then pChar(3)=Rnd(1,no_chars)
    If randy=1 Then pChar(3)=fedRoster(4,Rnd(1,fedSize(4)))
   Until charFed(pChar(3))=<4 And charFed(pChar(3))<>charFed(gamChar) And pChar(3)<>charManager(pChar(1)) And pChar(3)<>charManager(pChar(2)) And InjuryStatus(pChar(3))=0
  EndIf
  matchPreset=gamMatch(gamDate)
  GetMatch() : matchRounds=gamRounds(gamDate)
  GenerateArena(gamSchedule(gamDate))
  screen=55 : screenAgenda=0
  If gamSchedule(gamDate)=4 Then screen=15 : screenAgenda=11
 Else
  If gamSchedule(gamDate)=4
   For count=gamDate To 48
    If gamSchedule(count)=4 Then gamSchedule(count)=0 
   Next
   For b=1 To 32
    For count=1 To 2
     If cupBracket(cupSlot,b,count)=gamChar
      Repeat
       cupBracket(cupSlot,b,count)=Rnd(1,no_chars)
      Until charFed(cupBracket(cupSlot,b,count))=charFed(gamChar) And cupBracket(cupSlot,b,count)<>gamChar
     EndIf
    Next
   Next
  EndIf
  If InjuryStatus(gamChar)>0 Then gamSchedule(gamDate)=-1
  gamAttendance(gamDate)=0
  screen=24
 EndIf
EndIf
;save & exit
If go=-1
 Loader("Please Wait","Saving Career")
 GrabImage slotPreview(slot),rX#(165)-23,rY#(30)+38
 SaveImage(slotPreview(slot),"Data/Previews/Preview0"+slot+".bmp")
 SaveUniverse()
 SaveProgress(slot)
 SaveWorld(slot)
 SaveChars(slot)
 screen=10
EndIf
End Function

;//////////////////////////////////////////////////////////////////////////////
;--------------------------- 24. FINANCIAL REPORT -----------------------------
;//////////////////////////////////////////////////////////////////////////////
Function FinanceReport()
;reset working figures
For count=1 To 5
 gamFinances(count,0)=0
 gamFinances(count,1)=0
Next
;calculate income
gamTicket=0
If gamSchedule(gamDate)=>1 And gamSchedule(gamDate)=<2 Then gamTicket=15
If gamSchedule(gamDate)=3 Then gamTicket=20
If gamSchedule(gamDate)=4
 If arenaPreset=>11 Then gamTicket=20 Else gamTicket=15
EndIf
gamFinances(1,1)=gamAttendance(gamDate)*gamTicket
gamFinances(2,1)=Int(PercentOf#(gamFinances(1,1),charSalary(gamChar)))
If gamSchedule(gamDate)>0 And gamResult(gamDate)<>2
 If charClause(gamChar,2)=0 Then gamFinances(2,1)=0
 If charClause(gamChar,2)=1 Then gamFinances(2,1)=gamFinances(2,1)/2
EndIf
;calculate living costs
gamFinances(3,1)=charBank(gamChar)/25
If gamFinances(3,1)<100 Then gamFinances(3,1)=100
If gamFinances(3,1)>10000 Then gamFinances(3,1)=10000
;factor in health cover
If gamSchedule(gamDate)=-1 
 If charClause(gamChar,3)=1 Then gamFinances(2,1)=gamFinances(3,1)
 If charClause(gamChar,3)=2 Then gamFinances(2,1)=gamFinances(3,1)*2
EndIf
;calculate profit
gamFinances(4,1)=gamFinances(2,1)-gamFinances(3,1)
oldBank=charBank(gamChar)
gamFinances(5,0)=charBank(gamChar)
gamFinances(5,1)=charBank(gamChar)+gamFinances(4,1)
;frame rating
timer=CreateTimer(30)
;MAIN LOOP
foc=0
go=0 : gotim=-20 : keytim=10
While go=0

 Cls
 frames=WaitTimer(timer)
 For framer=1 To frames
	
	;timers
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PROCESS
    gotim=gotim+1
	;initial subject
	If gotim>20 And foc=0 Then PlaySound sMenuSelect : foc=1
	If gotim>30 And keytim=0
	 ;develop figures
	 For cyc=1 To 5
	  If foc=cyc And keytim=0
	   If gamFinances(cyc,0)<>gamFinances(cyc,1) 
	    PlaySound sMenuBrowse : keytim=2
	    gamFinances(cyc,0)=gamFinances(cyc,0)+PursueFigure(gamFinances(cyc,0),gamFinances(cyc,1))
	   EndIf
	   If gamFinances(cyc,0)=gamFinances(cyc,1) 
	    foc=foc+1 : keytim=20
	    If gamFinances(cyc,1)=0 Then PlaySound sMenuSelect Else PlaySound sCash
	    If foc>5 Then charBank(gamChar)=gamFinances(5,1)
	   EndIf
	  EndIf
	 Next
	 ;leave
	 If foc>5 And keytim=0
	  If KeyDown(1) Or KeyDown(28) Or ButtonPressed() Or MouseDown(1) Then go=1
	 EndIf
	EndIf
	;speed up
	If foc=>1 And foc=<5 And keytim>0
	 If KeyDown(1) Or KeyDown(28) Or JoyDown(1) Or MouseDown(1) Then keytim=keytim/2
	EndIf
	;paper thud
	If gotim=0 Then PlaySound sPaper 
	
 UpdateWorld
 Next 
 RenderWorld 1

 ;DISPLAY
 DrawImage gBackground,rX#(400),rY#(300)
 DrawImage gLogo(2),rX#(400),rY#(65)
 ;stat reminder
 If gotim>10 Then DrawProfile(gamChar,-1,-1,0)
 ;REPORT
 If gotim>0
  x=rX#(400) : y=rY#(390)
  DrawImage gReport,x,y
  ;dateline
  SetFont font(1)
  Outline(DescribeDate$(gamDate,gamYear),x+105,y-153,225,220,215,100,100,100)
  ;items
  For count=-1 To 5
   ;positioning
   showX=x+15
   If count=-1 Then showY=y-85
   If count=0 Then showY=y-65
   If count=1 Then showY=y-45
   If count=2 Then showY=y-5
   If count=3 Then showY=y+15
   If count=4 Then showY=y+35
   If count=5 Then showY=y+75
   ;titles
   If count=-1 
    header$="EVENT:" : sum$="None"
    If gamSchedule(gamDate)=>1 And gamSchedule(gamDate)=<2 Then sum$=textClass$(charFed(gamChar))+" Contest"
    If gamSchedule(gamDate)=3 Then sum$="Pay-Per-View" 
    If gamSchedule(gamDate)=4 Then sum$="Tournament"
   EndIf
   If count=0
    header$="ATTENDANCE:" : sum$="N/A"
    If gamSchedule(gamDate)>0 Then sum$=GetFigure$(gamAttendance(gamDate))+" x $"+gamTicket
   EndIf
   If count>0
    sum$="$"+GetFigure$(gamFinances(count,0))
    If count=1 Then header$="REVENUE:"
    If count=2 And gamSchedule(gamDate)=>0 Then header$="EARNINGS:"
    If count=2 And gamSchedule(gamDate)=-1 Then header$="COMPENSATION:"
    If count=3 Then header$="EXPENSES:"
    If count=4 Then header$="PROFIT:"
    If count=5 Then header$="BANK BALANCE:"
   EndIf
   ;highlighter
   SetFont font(2)
   If foc>0 And foc=count
    Color 150,150,150
    Rect (showX-5)-StringWidth(header$),showY-7,(StringWidth(header$)+5)+(StringWidth(sum$)+5),16,0
    Color 0,0,0
    Rect (showX-7)-StringWidth(header$),showY-9,(StringWidth(header$)+5)+(StringWidth(sum$)+9),20,0
   EndIf
   Color 175,175,175
   Line showX-110,y-25,showX+90,y-25
   Line showX-110,y+55,showX+90,y+55
   ;display text
   OutlineStraight(header$,(showX-3)-StringWidth(header$),showY,225,220,215,50,50,50)
   r=50 : g=50 : b=50
   If count>0
    If gamFinances(count,0)>0 Then r=0 : g=150 : b=0
    If gamFinances(count,0)<0 Or (count=3 And gamFinances(count,0)>0) Then r=150 : g=0 : b=0
    If count=5
     r=50 : g=50 : b=50
     If gamFinances(count,0)>oldBank Then r=0 : g=150 : b=0
     If gamFinances(count,0)<oldBank Then r=150 : g=0 : b=0
    EndIf
   EndIf
   OutlineStraight(sum$,showX+3,showY,225,220,215,r,g,b)
   ;explanations
   If count=2 And foc>count
    explain$="" 
    If gamSchedule(gamDate)=-1
     If charClause(gamChar,3)=0 Then explain$="(No cover)" 
     If charClause(gamChar,3)=1 Then explain$="(Basic cover)" 
     If charClause(gamChar,3)=2 Then explain$="(Full cover)" 
    EndIf
    If gamSchedule(gamDate)>0 And gamResult(gamDate)<>2
     explain$="("+textClause$(2,charClause(gamChar,2))+")"
    EndIf
    stringer=StringWidth(sum$)
    SetFont font(0) 
    OutlineStraight(explain$,(showX+3)+(stringer+5),showY,225,220,215,100,100,100)
   EndIf
  Next
  ;prompt
  If foc>5 And gotim>50
   SetFont font(1)
   Outline(">>> PRESS ANY COMMAND TO PROCEED >>>",x+10,y+190,120,120,120,250,250,250)
  EndIf
 EndIf
 ;cursor
 DrawImage gCursor,MouseX(),MouseY()

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
If go=-1 Then PlaySound sMenuBack Else PlaySound sMenuGo
FreeTimer timer
screen=22
End Function

;----------------------------------------------------------------------
;///////////////////// 25. RETIREMENT SUMMARY /////////////////////////
;----------------------------------------------------------------------
Function Retirement()
;get working values
hiWealth(0)=charBank(gamChar)
hiTitles(0)=gamTitles
hiSuccess(0)=GetWinRate(gamChar)
hiTalent(0)=AverageStats(gamChar)
hiExperience(0)=gamExperience
;newpaper identity
eNewspaper(no_events)=Rnd(1,1)
eBackground(no_events)=Rnd(1,12)
eAdvert(no_events,1)=Rnd(1,9)
Repeat
 eAdvert(no_events,2)=Rnd(1,9)
Until eAdvert(no_events,2)<>eAdvert(no_events,1)
;frame rating
timer=CreateTimer(30)
;MAIN LOOP
go=0 : gotim=-10 : keytim=0
While go=0
 
 Cls
 frames=WaitTimer(timer)
 For framer=1 To frames
	
	;PORTAL
    gotim=gotim+1
	If gotim>100 
	 If KeyDown(1) Or KeyDown(28) Or ButtonPressed() Or MouseDown(1) Then go=1
	EndIf 
	;reaction
	If gotim=0 
	 PlaySound sPaper
	 If hiWealth(0)=<1000 Then PlaySound sCrowd(8)
	 If hiWealth(0)>1000 And hiWealth(0)=<10000 Then PlaySound sCrowd(7)
	 If hiWealth(0)>10000 And hiWealth(0)=<100000 Then PlaySound sCrowd(4)
	 If hiWealth(0)>100000 And hiWealth(0)=<250000 Then PlaySound sCrowd(2)
	 If hiWealth(0)>250000 Then PlaySound sCrowd(6) : PlaySound sCrowd(9)
	EndIf
	
 UpdateWorld
 Next 
 RenderWorld 1

 ;DISPLAY
 DrawImage gBackground,rX#(400),rY#(300)  
 DrawImage gLogo(2),rX#(400),rY#(65)  
 ;show profiles
 If gotim>10 Then DrawProfile(gamChar,-1,-1,0)
 ;CONSTRUCT NEWSPAPER
 If gotim>0
  ;images
  x=rX#(400) : y=rY#(370)
  DrawImage gNewspaper,x,y
  DrawImage gNewsIdentity(1),x-158,y-165
  DrawImage gNewsAdvert(1),x+42,y-165
  DrawImage gNewsAdvert(2),x+201,y-165
  DrawImage gNewsScene(1),x+146,y+40 
  DrawImage charPhoto(gamChar),x+145,y+34
  ;small print
  SetFont font(0) : Color 110,110,110
  Text x-268,y-107,"The Nation's #1 Newspaper",0,1
  Text x+40,y-107,DescribeDate$(gamDate,gamYear),1,1
  Text x+235,y-107,"50 Cents",0,1
  ;headline
  SetFont font(6) : Color 0,0,0
  Text x+5,y-63,"GAME OVER",1,1
  ;career summary
  g=GetGender(gamChar)
  SetFont font(3) : Color 0,0,0
  If charFed(gamChar)=5
   Text x+5,y+125,"After "+hiExperience(0)+" weeks in the boxing business, "+charName$(gamChar),1,1
   Text x+5,y+150,"has died at the age of "+charAge(gamChar)+" - leaving a fortune of $"+GetFigure$(hiWealth(0))+".",1,1
   Text x+5,y+175,He$(g)+" won "+hiSuccess(0)+"% of "+Lower$(His$(g))+" matches and held "+hiTitles(0)+" titles...",1,1
  Else
   Text x+5,y+125,"After "+hiExperience(0)+" weeks, "+charName$(gamChar)+" has retired from",1,1
   Text x+5,y+150,textClass$(charFed(gamChar))+" boxing with a fortune of $"+GetFigure$(hiWealth(0))+".",1,1
   Text x+5,y+175,He$(g)+" won "+hiSuccess(0)+"% of "+Lower$(His$(g))+" matches and held "+hiTitles(0)+" titles...",1,1
  EndIf
  ;prompt
  If gotim>100
   SetFont font(1)
   Outline(">>> PRESS ANY COMMAND TO PROCEED >>>",x,y+210,130,130,130,255,255,255)
  EndIf
 EndIf
 ;cursor
 DrawImage gCursor,MouseX(),MouseY()

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
Loader("Please Wait","Saving Career")
PlaySound sMenuGo
FreeTimer timer
;find hall of fame slot
hiInduct=0
For cyc=1 To 10
 If hiChar(cyc)=0 Then hiInduct=cyc
Next
If hiInduct=0
 hi=999999999 : loser=0
 For cyc=1 To 10
  If hiWealth(cyc)<hi Then hi=hiWealth(cyc) : loser=cyc
 Next
 hiInduct=loser
EndIf
;transfer details
If hiInduct>0
 hiChar(hiInduct)=gamChar
 hiName$(hiInduct)=charName$(gamChar)
 hiPhoto(hiInduct)=charPhoto(gamChar)
 hiPhotoHeight#(hiInduct)=PortraitHead#(gamChar)
 hiPhotoR(hiInduct)=charPhotoR(gamChar)
 hiPhotoG(hiInduct)=charPhotoG(gamChar)
 hiPhotoB(hiInduct)=charPhotoB(gamChar)
 MaskImage hiPhoto(hiInduct),hiPhotoR(hiInduct),hiPhotoG(hiInduct),hiPhotoB(hiInduct)
 SaveImage(hiPhoto(hiInduct),"Data/Hall Of Fame/Photo"+Dig$(hiInduct,10)+".bmp")
 hiWealth(hiInduct)=hiWealth(0)
 hiTitles(hiInduct)=hiTitles(0)
 hiSuccess(hiInduct)=hiSuccess(0)
 hiTalent(hiInduct)=hiTalent(0)
 hiExperience(hiInduct)=hiExperience(0)
 hiFed(hiInduct)=charFed(gamChar) 
EndIf
;move to manager ppool
If charFed(gamChar)=<4 Then MoveChar(gamChar,4)
slotActive(slot)=0
hiChar(0)=0
SaveUniverse()
;proceed
screen=26
End Function

;----------------------------------------------------------------------
;/////////////////////// 26. HALL OF FAME /////////////////////////////
;----------------------------------------------------------------------
Function HallOfFame()
;initiate list
If hiInduct>0 Then PlaySound sCrowd(9)
CareerRankings(1)
;frame rating
timer=CreateTimer(30)
;MAIN LOOP
foc=1 : oldfoc=foc : page=1
go=0 : gotim=0 : keytim=10
While go=0

 Cls
 frames=WaitTimer(timer)
 For framer=1 To frames
	
	;counters
	keytim=keytim-1
	If keytim<1 Then keytim=0
	flashTim=flashTim+1
	If flashTim>30 Then flashTim=0 
	
	;PORTAL
    gotim=gotim+1
	If gotim>20 
	 ;quit
	 If KeyDown(1) Then go=-1 
	 ;proceed
	 If KeyDown(28) Or ButtonPressed() Or (MouseDown(1) And foc=1) Then go=1
	EndIf
	
	;CONFIGURE 
	oldPage=page
	If gotim>20 And keytim=0
	 ;change category
	 If (MouseDown(1) And foc=2) Or KeyDown(203) Or JoyXDir()=-1
	  PlaySound sMenuBrowse : keytim=6 
	  page=page-1
	 EndIf
	 If (MouseDown(1) And foc=3) Or KeyDown(205) Or JoyXDir()=1
	  PlaySound sMenuBrowse : keytim=6  
	  page=page+1
	 EndIf
	 ;reset entries
	 If KeyDown(29) And KeyDown(19)
	  Loader("Please Wait","Populating List")
	  PlaySound sTrash : keytim=10 
	  For count=1 To 10
       hiChar(count)=Rnd(1,no_chars)
       hiName$(count)=charName$(hiChar(count))
       hiPhoto(count)=charPhoto(hiChar(count))
 	   hiPhotoHeight#(count)=PortraitHead#(hiChar(count))
 	   hiPhotoR(count)=charPhotoR(hiChar(count))
 	   hiPhotoG(count)=charPhotoG(hiChar(count))
 	   hiPhotoB(count)=charPhotoB(hiChar(count))
 	   MaskImage hiPhoto(count),hiPhotoR(count),hiPhotoG(count),hiPhotoB(count)
 	   SaveImage(hiPhoto(count),"Data/Hall Of Fame/Photo"+Dig$(count,10)+".bmp")     
       hiWealth(count)=count*100
       hiTitles(count)=0
       hiSuccess(count)=count     
       hiTalent(count)=count*5
       hiExperience(count)=count
       hiFed(count)=charFed(hiChar(count))
      Next 
      CareerRankings(page)
	 EndIf
	EndIf
	;limits
	If page<1 Then page=5
	If page>5 Then page=1
    ;update list
	If page<>oldPage 
	 CareerRankings(page)
    EndIf
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 DrawImage gBackground,rX#(400),rY#(300)
 DrawImage gLogo(2),rX#(400),rY#(65)
 ;RANKINGS
 x=165 : y=170
 For count=1 To 10
  cyc=hiRank(count)
  ;photo
  If hiPhoto(cyc)>0
   If count=1
    DrawImage hiPhoto(cyc),rX#(x),rY#(y)-40 
   Else
    reveal=(64-hiPhotoHeight#(cyc))+10
    DrawImageRect hiPhoto(cyc),rX#(x),(rY#(y)+10)+(64-reveal),0,0,76,reveal
   EndIf
  EndIf
  ;position
  If count=1 Then SetFont font(5) Else SetFont font(4)
  r=255 : g=230 : b=110
  If hiInduct>0 And cyc=hiInduct Then r=255 : g=Rnd(150,250) : b=130
  Outline(count+".",rX#(x+35),rY#(y),0,0,0,r,g,b)
  ;name
  SetFont font(3)
  r=255 : g=255 : b=255
  If hiInduct>0 And cyc=hiInduct Then r=255 : g=Rnd(150,250) : b=130
  If hiChar(cyc)>0 Then namer$=hiName$(cyc) Else namer$="-"
  OutlineStraight(namer$,rX#(x+55),rY#(y),0,0,0,r,g,b)
  ;weight class
  SetFont font(1) 
  r=175 : g=175 : b=175
  If hiInduct>0 And cyc=hiInduct Then r=255 : g=Rnd(150,250) : b=130
  If hiChar(cyc)>0 Then namer$=textClass$(hiFed(cyc)) Else namer$="-"
  Outline(namer$,rX#(x+295),rY#(y),0,0,0,r,g,b)
  ;value
  SetFont font(3)
  If page=1 Then namer$="$"+GetFigure$(hiWealth(cyc)) : header$="Wealthiest Careers"
  If page=2 Then namer$=hiTitles(cyc)+" Titles" : header$="Most Decorated Careers"
  If page=3 Then namer$=hiSuccess(cyc)+"% Wins" : header$="Most Successful Careers"
  If page=4 Then namer$=hiTalent(cyc)+"% Overall" : header$="Most Talented Careers"
  If page=5 Then namer$=hiExperience(cyc)+" Weeks" : header$="Longest Careers"
  If hiChar(cyc)=0 Then namer$=""
  r=100 : g=200 : b=100 
  If hiInduct>0 And cyc=hiInduct Then r=255 : g=Rnd(150,250) : b=130
  Outline(namer$,rX#(x+430),rY#(y),0,0,0,r,g,b)
  y=y+37
 Next 
 ;header
 SetFont font(4)
 Outline(header$,rX#(400),rY#(127),50,35,20,250,230,110)
 ;options
 DrawOption(1,rX#(400),rY#(555),"<<< EXIT <<<","")
 DrawOption(2,rX#(220),rY#(555),"PREVIOUS CATEGORY","")
 DrawOption(3,rX#(580),rY#(555),"NEXT CATEGORY","")
 ;cursor 
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect 
 DrawImage gCursor,MouseX(),MouseY()

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
If go=1 Then PlaySound sMenuGo Else PlaySound sMenuBack
FreeTimer timer
screen=10
If hiInduct>0 Then screen=7
hiInduct=0
End Function

;/////////////////////////////////////////////////////////////////
;---------------------- RELATED FUNCTIONS ------------------------
;/////////////////////////////////////////////////////////////////

;GENERATE CAREER
Function GenerateCareer()
 ;get character slot
 fed=Rnd(1,3) : GetRankings(0)
 gamChar=fedRank(fed,fedSize(fed))
 ;reset schedule
 GetRealDate()
 ResetSchedule()
 cupSize(cupSlot)=0
 ;reset career status
 gamExperience=0 : gamTitles=0 ;: gamFatality=0
 gamMission=0 : gamTarget=0 : gamDeadline=0
 For count=1 To 20
  gamAgreement(count)=0
 Next
 ;reset character status
 charPopularity(gamChar)=50
 charPower(gamChar)=50
 charReach(gamChar)=50
 charDexterity(gamChar)=50
 charAgility(gamChar)=50
 charStamina(gamChar)=50
 charToughness(gamChar)=50
 charHealth(gamChar)=100
 For count=0 To 5
  charInjured(gamChar,count)=0
 Next
 charBank(gamChar)=10000
 charManager(gamChar)=0
 GenerateContract(gamChar)
 charMatches(gamChar)=0
 charWins(gamChar)=0
 ;reset character history
 For char=1 To no_chars
  GenerateContract(char)
  gamNegotiated(char)=0
  charRelationship(gamChar,char)=0
  charRelationship(char,gamChar)=0
  charHistory(gamChar,char)=0
  charHistory(char,gamChar)=0
  charWeightChange(char)=0
 Next
End Function

;RESET SCHEDULE
Function ResetSchedule()
 rotor=Rnd(0,1) : mainWeek=Rnd(1,4)
 For count=1 To 48
  gamSchedule(count)=0
  If GetWeek(count)=mainWeek And count=>gamDate
   rotor=rotor+1
   If rotor>2 Then rotor=1
   gamSchedule(count)=rotor
  EndIf
  gamOpponent(count)=0
  gamVenue(count)=Rnd(1,no_arenas)
  gamAttendance(count)=0
  gamMatch(count)=5
  gamRounds(count)=0
  gamResult(count)=0
 Next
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

;FIND NEXT OPPONENT
Function NextOpponent()
 value=0
 For date=gamDate To 48
  If gamSchedule(date)>0 And gamOpponent(date)>0 And value=0 Then value=gamOpponent(date)
 Next
 Return value
End Function

;FIND LAST OPPONENT
Function LastOpponent()
 value=0
 For count=1 To 48
  date=gamDate-count
  If date>0
   If gamSchedule(date)>0 And gamOpponent(date)>0 And value=0 Then value=gamOpponent(date)
  EndIf
 Next
 Return value
End Function

;ALREADY BOOKED TO FACE OPPONENT?
Function OpponentBooked(char)
 value=0
 For date=gamDate To 48
  If gamSchedule(date)=3 And gamOpponent(date)=char Then value=1
 Next
 Return value
End Function

;COUNT CLIENTS
Function CountClients(char)
 value=0
 For v=1 To no_chars
  If charFed(v)=<3 And charManager(v)=char Then value=value+1
 Next
 Return value
End Function

;ASSESS TOTAL INJURY TIME (of character)
Function InjuryStatus(char)
 value=0
 For count=0 To 5
  If charInjured(char,count)>value Then value=charInjured(char,count)
 Next
 Return value
End Function

;ASSESS OLD INJURY STATUS
Function OldInjuryStatus(char)
 value=0
 For count=0 To 5
  If charOldInjured(char,count)>value Then value=charOldInjured(char,count)
 Next
 Return value
End Function

;IDENTIFY INJURY TYPE
Function IdentifyInjury(char)
 value=0
 For count=0 To 5
  If charInjured(char,count)>0 Then value=count
 Next
 Return value
End Function

;INJURED ON DATE?
Function InjuryDate(date)
 value=0
 If InjuryStatus(gamChar)>0
  If date=>gamDate And date=<gamDate+(InjuryStatus(gamChar)-1) Then value=1
 EndIf
 If gamSchedule(date)=-1 Then value=1
 Return value
End Function

;FIND CHARACTER AT RANK
Function FindRanked(roster,rank)
 value=0
 For count=1 To fedSize(roster)
  char=fedRoster(roster,count)
  If charRank(char)=rank Then value=char
 Next
 Return value
End Function

;SUPERIOR RANK?
Function SuperiorRank(char,v,criteria) ;0=current rank, 1=stored rank
 value=0
 If charFed(char)=charFed(v)
  If criteria=0 And charRank(char)<charRank(v) Then value=1
  If criteria=1 And charOldRank(char)<charOldRank(v) Then value=1
 EndIf
 If charFed(char)=<3 And charFed(char)>charFed(v) Then value=1
 Return value
End Function

;SWITCH RANK
Function SwitchRank(char,target)
 If target=>1 And target=<fedSize(charFed(char)) And charRank(char)<>target
  oldRank=charRank(char)
  replaced=FindRanked(charFed(char),target)
  charRank(char)=target
  charRank(replaced)=oldRank
 EndIf
End Function

;JUMP TO RANK
Function JumpToRank(char,target)
 If target=>1 And target=<fedSize(charFed(char))
  ;upward move
  If charRank(char)>target
   range=charRank(char)-target
   For count=1 To range
    ranker=FindRanked(charFed(char),charRank(char)-count)
    charRank(ranker)=charRank(ranker)+1
   Next 
   charRank(char)=target
  EndIf
  ;downward move
  If charRank(char)<target
   range=target-charRank(char)
   For count=1 To range
    ranker=FindRanked(charFed(char),charRank(char)+count)
    charRank(ranker)=charRank(ranker)-1
   Next 
   charRank(char)=target
  EndIf
 EndIf
End Function

;CALCULATE WIN RATE
Function GetWinRate(char)
 value=Int(GetPercent#(charWins(char),charMatches(char)))
 Return value
End Function

;GET CAREER RANKINGS
Function CareerRankings(category)
 ;reset checkers
 For count=1 To 10
  hiRank(count)=0
 Next
 For count=1 To 10
  charRanked(count)=0
 Next
 ;find top 10
 For finder=1 To 10
  hi=-1 : leader=0
  For cyc=1 To 10
   If hiChar(cyc)>0 And charRanked(cyc)=0
    If category=1 And hiWealth(cyc)>hi Then hi=hiWealth(cyc) : leader=cyc
    If category=2 And hiTitles(cyc)>hi Then hi=hiTitles(cyc) : leader=cyc 
    If category=3 And hiSuccess(cyc)>hi Then hi=hiSuccess(cyc) : leader=cyc
    If category=4 And hiTalent(cyc)>hi Then hi=hiTalent(cyc) : leader=cyc
    If category=5 And hiExperience(cyc)>hi Then hi=hiExperience(cyc) : leader=cyc
   EndIf
  Next
  hiRank(finder)=leader : charRanked(leader)=finder
 Next
End Function