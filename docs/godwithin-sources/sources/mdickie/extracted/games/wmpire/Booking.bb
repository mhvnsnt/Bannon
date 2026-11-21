;///////////////////////////// WRESTLING MPIRE ////////////////////////////
;--------------------------- BOOKING FUNCTIONS ----------------------------

;////////////////////// 13. FEDERATION SELECT /////////////////////////////
Function FedSelect()
;fed locks
If fedUnlocked(1)=1 And fedUnlocked(2)=1 And fedUnlocked(3)=1 And fedUnlocked(4)=1 And fedUnlocked(5)=1 And fedUnlocked(6)=1
 fedUnlocked(7)=1 : fedUnlocked(8)=1 : fedUnlocked(9)=1
EndIf
;FPS
period=1000/FPS
time=MilliSecs()-period
;ChannelPitch chSong,25000
;MAIN LOOP
chosen=0 : needed=1 : no_slots=9
keytim=0 : go=0 : gotim=0 : keytim=10 : foc=1 : oldfoc=foc
While go=0

	Cls
	Repeat
		elapsed=MilliSecs()-time
	Until elapsed

	;how many 'frames' have elapsed	
	ticks=elapsed/period
	
	;fractional remainder
	tween#=Float(elapsed Mod period)/Float(period)
	
For k=1 To ticks
	time=time+period
	If k=ticks Then CaptureWorld
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
    gotim=gotim+1
	If gotim>20 
	 If KeyDown(keyEscape) Then go=-1
	 If KeyDown(keyProceed) Or JoyDown(1) Or MouseDown(1) 
	  go=1
	  If fedUnlocked(foc)=0 And destScreen=7
	   go=0
	   If keytim=0 Then PlaySound sNoNo : keytim=8
	  EndIf
	 EndIf
	EndIf
	
	;CONFIGURE
	If keytim=0
	 If (KeyDown(203) Or JoyXDir()=-1) And FocComplies(1,3,3) Then foc=foc-1 : keytim=6 
	 If (KeyDown(205) Or JoyXDir()=1) And FocComplies(2,3,3) Then foc=foc+1 : keytim=6 
	 If (KeyDown(200) Or JoyYDir()=-1) And FocComplies(3,3,3) Then foc=foc-3 : keytim=6 
	 If (KeyDown(208) Or JoyYDir()=1) And FocComplies(4,3,3) Then foc=foc+3 : keytim=6 
     If foc<1 Then foc=1	
     If foc>9 Then foc=9	
	 ;editor fiddles
	 If destScreen=7 And fedUnlocked(foc)=1
	  If KeyDown(16) Then fedBank(foc)=fedBank(foc)-10000 : keytim=3 : PlaySound sMenuSelect
	  If KeyDown(17) Then fedBank(foc)=fedBank(foc)+10000 : keytim=3 : PlaySound sMenuSelect
	  If KeyDown(30) Then fedPop(foc)=fedPop(foc)-1 : keytim=3 : PlaySound sMenuSelect
	  If KeyDown(31) Then fedPop(foc)=fedPop(foc)+1 : keytim=3 : PlaySound sMenuSelect
	  If KeyDown(44) Then fedRep(foc)=fedRep(foc)-1 : keytim=3 : PlaySound sMenuSelect
	  If KeyDown(45) Then fedRep(foc)=fedRep(foc)+1 : keytim=3 : PlaySound sMenuSelect  
	  ;names
      If KeyDown(14)
       FlushKeys() : Locate 150,530 : Color 240,150,50
       fedName$(foc)=Input$("Enter the LONG name of this promotion: ")
       keytim=20 : gotim=0 : go=0
      EndIf
      If KeyDown(211)
 	   FlushKeys() : Locate 150,530 : Color 240,150,50
 	   fedShort$(foc)=Input$("Enter the SHORT name of this promotion: ")
 	   keytim=20 : gotim=0 : go=0
	  EndIf   
	 EndIf
	 ;reset locks cheat
	 If KeyDown(29) And KeyDown(19)
	  keytim=10 : PlaySound sCrowd(3)
	  For count=1 To 9
	   fedUnlocked(count)=0
	  Next
	 EndIf
	 ;unlock cheat
	 If KeyDown(29) And KeyDown(207)
	  keytim=10 : PlaySound sCrowd(7)
	  For count=1 To 9
	   fedUnlocked(count)=1
	  Next
	 EndIf
	EndIf 
	If fedPop(foc)<1 Then fedPop(foc)=1
	If fedPop(foc)>99 Then fedPop(foc)=99
	If fedRep(foc)<1 Then fedRep(foc)=1
	If fedRep(foc)>99 Then fedRep(foc)=99
	
UpdateWorld
Next
RenderWorld tween#

;DISPLAY
TileImage gTile
DrawImage gLogo2,400,65
DrawFedProfile(foc,200,30)
;fed boxes
SetFont font1
x=0 : y=200
For cyc=1 To 9
 x=x+200
 If x>700 Then y=y+120 : x=200
 DrawImage gFed(cyc),x,y-11
 If fedUnlocked(cyc)=0 And destScreen=7 Then DrawImage gBlackout,x,y-11
 If foc=cyc Then DrawImage gMenuBox(12),x,y Else DrawImage gMenuBox(11),x,y
 If foc=cyc Then r=255 : g=Rnd(130,230) : b=0 Else r=160 : g=160 : b=160
 If destScreen<>7 Then Outline(fedName$(cyc),x,y+40,0,0,0,r,g,b)
 If destScreen=7 Then Outline(fedName$(cyc)+" ("+fedShort$(cyc)+")",x,y+40,0,0,0,r,g,b)
 ;mouse hotspot
 If MouseX()>x-90 And MouseX()<x+90 And MouseY()=>y-55 And MouseY()<y+55 Then foc=cyc
Next
;roster summary
If KeyDown(57) Or JoyDown(2) Or MouseDown(2)
 x=125 : ranger=fedSize(foc)
 If ranger>29 Then ranger=29
 For count=1 To ranger
  DrawImage charPhoto(fedRoster(foc,count)),x,500
  x=x+20 
 Next
EndIf
;inst
SetFont font1
Outline("CURSORS=Highlight federation, SPACE=Preview, ENTER=Select, ESC=Exit",400,580,0,0,0,85,85,85)
;cursor
If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect
DrawImage gCursor,MouseX()+10,MouseY()+9

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()

Wend
If go=-1 Then screen=1 : PlaySound sMenuBack
If go=1 Then fed=foc : screen=destScreen : PlaySound sMenuGo
End Function

;DRAW FED STATS
Function DrawFedProfile(fedder,x,y)
 If fedChampWorld(fedder)>0 Then DrawImage charPhoto(fedChampWorld(fedder)),x-139,y+45
 If fedBooker(fedder)>0 Then DrawImage charPhoto(fedBooker(fedder)),x-113,y+45
 Color 165,80,0 : Rect x-57,y+2,107,4,1
 Color 200,140,80 : Rect x-56,y+3,105,2,1
 SetFont font2
 Outline(fedName$(fedder),x,y-3,0,0,0,255,180,0)
 SetFont font1
 OutlineStraight("Bank:",x-49,y+16,0,0,0,255,180,0)
 OutlineStraight("Popularity:",x-79,y+31,0,0,0,255,180,0)
 OutlineStraight("Reputation:",x-82,y+46,0,0,0,255,180,0)
 OutlineStraight("Booker:",x-61,y+61,0,0,0,255,180,0)
 OutlineStraight("Champion:",x-77,y+76,0,0,0,255,180,0)
 OutlineStraight("Roster:",x-59,y+91,0,0,0,255,180,0)
 OutlineStraight("$"+GetFigure$(fedBank(fedder)),x-16,y+16,0,0,0,255,255,255)
 GetStatColour(fedOldPop(fedder),fedPop(fedder))
 Outline(fedPop(fedder),x-8,y+31,0,0,0,ColorRed(),ColorGreen(),ColorBlue())
 GetStatColour(fedOldRep(fedder),fedRep(fedder))
 Outline(fedRep(fedder),x-8,y+46,0,0,0,ColorRed(),ColorGreen(),ColorBlue())
 If fedBooker(fedder)>0 Then namer$=charName$(fedBooker(fedder)) Else namer$="Vacant"
 OutlineStraight(namer$,x-15,y+61,0,0,0,255,255,255)
 If fedChampWorld(fedder)>0 Then namer$=charName$(fedChampWorld(fedder)) Else namer$="Vacant" 
 OutlineStraight(namer$,x-15,y+76,0,0,0,255,255,255)
 OutlineStraight(fedSize(fedder)+" ("+GetRatio(fedder,0)+" Faces / "+GetRatio(fedder,1)+" Heels)",x-15,y+91,0,0,0,255,255,255) 
End Function

;COUNT FACES/HEELS IN FED
Function GetRatio(fedder,style)
 value=0
 For count=1 To fedSize(fedder)
  If charHeel(fedRoster(fedder,count))=style Then value=value+1
 Next 
 Return value
End Function

;TRADE WRESTLER
Function Trade(char,source,target)
 ;find spot in current roster
 spot=0
 For count=1 To fedSize(source)
  If fedRoster(source,count)=char Then spot=count : Exit
 Next
 ;remove relationships
 charFriend(char)=0
 charEnemy(char)=0
 charManager(char)=0
 For count=1 To fedSize(source)
  If charFriend(fedRoster(source,count))=char Then charFriend(fedRoster(source,count))=0
  If charEnemy(fedRoster(source,count))=char Then charEnemy(fedRoster(source,count))=0
  If charManager(fedRoster(source,count))=char Then charManager(fedRoster(source,count))=0
 Next
 ;delete from source roster
 For count=spot To fedSize(source)-1
  fedRoster(source,count)=fedRoster(source,count+1)
 Next
 fedSize(source)=fedSize(source)-1
 ;add to target roster
 fedSize(target)=fedSize(target)+1
 fedRoster(target,fedSize(target))=char
 charFed(char)=target
 ;reassign any title belts
 randy=Rnd(1,fedSize(source))
 If fedBooker(source)=char Then fedBooker(source)=0;fedRoster(source,randy)
 If fedChampWorld(source)=char Then fedChampWorld(source)=0;fedRoster(source,randy)
 If fedChampInter(source)=char Then fedChampInter(source)=0;fedRoster(source,randy)
 If fedChampTag1(source)=char Then fedChampTag1(source)=0;fedRoster(source,randy)
 If fedChampTag2(source)=char Then fedChampTag2(source)=0;fedRoster(source,randy)
 SaveFeds()
 SaveChars()
End Function

;////////////////////// 16. SLOT SELECT /////////////////////////////
Function SlotSelect()
;FPS
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
If slot>0 Then foc=slot Else foc=1
keytim=0 : go=0 : gotim=0
While go=0

	Cls
	Repeat
		elapsed=MilliSecs()-time
	Until elapsed

	;how many 'frames' have elapsed	
	ticks=elapsed/period
	
	;fractional remainder
	tween#=Float(elapsed Mod period)/Float(period)
	
For k=1 To ticks
	time=time+period
	If k=ticks Then CaptureWorld
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
    gotim=gotim+1
	If gotim>20 
	 If KeyDown(keyEscape) Then go=-1
	 If KeyDown(keyProceed) Or JoyDown(1) Or MouseDown(1) Then go=1
	EndIf
	
	If keytim=0
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=6 ;: PlaySound sMenuSelect
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=6 ;: PlaySound sMenuSelect
	 If foc>4 Then foc=1
	 If foc<1 Then foc=4
	 If KeyDown(14) And foc<4 Then gamChar(foc)=0 : keytim=10 : PlaySound sTrash : SaveProgress()
	EndIf
	If foc=>1 And foc=<3 Then slot=foc 
	
UpdateWorld
Next
RenderWorld tween#

;DISPLAY
TileImage gTile
DrawImage gLogo2,400,75
;If gamChar(slot)>0 Then DrawImage gFed(charFed(gamChar(slot))),400,75 Else DrawImage gLogo2,400,75
;slots
SetFont font1
y=230
For cyc=1 To 3
 DrawBox(cyc,400,y,1,0)
 If gamChar(cyc)>0 Then DrawOption(cyc,400,y,cyc+". "+charName$(gamChar(cyc)),"",0) : DrawImage gTape,320,y-15
 If gamChar(cyc)=0 Then DrawOption(cyc,400,y,cyc+". EMPTY","",0)
 If foc=cyc And gamChar(cyc)>0 Then DrawProfile(gamChar(cyc),190,y-48)
 y=y+90
Next
;fame box
DrawBox(4,400,510,1,0)
DrawOption(4,400,510,"HALL OF FAME","",0)
DrawImage gBooker,400,495
;inst
Outline("UP/DOWN=Select slot, ENTER=Proceed, ESC=Exit",400,580,0,0,0,85,85,85)
;cursor
If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect
DrawImage gCursor,MouseX()+10,MouseY()+9

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()

Wend
If go=-1 Then screen=1 : PlaySound sMenuBack Else PlaySound sMenuGo
If go=1 And foc<4
 screen=17 : fed=charFed(gamChar(slot))
 If gamChar(slot)=0 Then fed=7 : oldScreen=16 : screen=19 : destScreen=2
EndIf
If go=1 And foc=4 Then oldScreen=16 : screen=27
End Function

;INITIALIZE CAREER
Function InitCareer()
 gamChar(slot)=saver : gamRole(slot)=1
 gamBank(slot)=1000 : gamSalary(slot)=0
 gamContract(slot)=0 : gamNewContract(slot)=0
 gamClauseImage(slot)=1 : gamClausePerform(slot)=0
 gamClauseHealth(slot)=0 : gamClauseTrain(slot)=0
 gamGym(slot)=0 : gamTraining(slot)=0 : gamVariable(slot)=0
 charHealth(gamChar(slot))=200 : charInjured(gamChar(slot))=0
 charFed(gamChar(slot))=7
 ;initial schedule
 gamWeek(slot)=1 : gamMonth(slot)=1
 gamYear(slot)=Int(Right$(CurrentDate$(),4))
 For count=1 To 12
  monther$=Mid$(CurrentDate$(),4,3)
  If monther$=Left$(textMonth$(count),3) Then gamMonth(slot)=count
 Next
 ResetSchedule(1)
 For count=1 To 48 ;negate all weeks prior to "real" start
  If count=<(gamMonth(slot)-1)*4 Then gamSchedule(slot,count)=0
 Next
 gamOpponent(slot,GetDate())=GetNewOpponent()
 gamAngle(slot,GetDate())=4
 gamMatches(slot)=0 : gamWins(slot)=0
 For count=1 To 7
  gamExperience(slot,count)=0
  gamReigns(slot,count)=0
 Next
 ResetOldValues(gamChar(slot))
 ResetOldCostume(gamChar(slot))
 SaveProgress()
End Function

;RESET CAREER SCHEDULE
Function ResetSchedule(start)
 dater=gamWeek(slot)-1
 For count=start To 48
  dater=dater+1
  If dater>4 Then dater=1
  If dater=4 Then gamSchedule(slot,count)=2 Else gamSchedule(slot,count)=1
  If charFed(gamChar(slot))=8 Then gamSchedule(slot,count)=0
  gamOpponent(slot,count)=0
  gamMatch(slot,count)=0
  gamAngle(slot,count)=0
  gamResult(slot,count)=-2
 Next
End Function

;GET NEW OPPONENT
Function GetNewOpponent()
 char=0 : its=0
 ;local
 Repeat
  satisfied=1
  char=fedRoster(fed,Rnd(1,fedSize(fed)))
  randy=Rnd(0,2)
  If randy=0 And charEnemy(gamChar(slot))>0 Then char=charEnemy(gamChar(slot)) ;favour enemy
  randy=Rnd(0,8)
  If randy=0 And TitleHolder(gamChar(slot))=0 And gamReigns(slot,fed)=0 And charPop(gamChar(slot))=>50 And gamRole(slot)=1 And matchTeams=0 
   char=fedChampInter(fed) ;inter title shot
  EndIf
  If randy=1 And TitleHolder(gamChar(slot))=0 And gamRole(slot)=1 And matchTeams=0 And (gamReigns(slot,fed)=1 Or charPop(gamChar(slot))=>charPop(fedChampWorld(fed)))
   char=fedChampWorld(fed) ;world title shot
  EndIf
  If gamSchedule(slot,GetDate())=>3 ;foreigners at interprom
   Repeat 
    char=Rnd(1,no_chars) 
   Until charFed(char)=<6
  EndIf
  If char=gamChar(slot) Then satisfied=0 ;not you!
  For count=1 To no_plays
   If char=pChar(count) Then satisfied=0 ;not already booked
  Next
  randy=Rnd(0,2)
  If randy>0 And charHeel(char)=charHeel(gamChar(slot)) And matchTeams=0 And TitleHolder(char)=0
   satisfied=0 ;rarely same allegiance
  EndIf
  If char=charFriend(gamChar(slot)) And matchTeams>0 Then satisfied=0 ;rarely friend in team matches
  dater=GetDate()-1
  If dater<1 Then dater=48
  randy=Rnd(0,1)
  If randy=0 And char=fedBooker(fed) And charEnemy(gamChar(slot))<>char Then satisfied=0 ;rarely booker
  randy=Rnd(0,5)
  If randy>0 And DesignatedRef(char)=1 Then satisfied=0 ;hardly ever ref
  dater=GetDate()-1
  If dater<1 Then dater=48
  randy=Rnd(0,1)
  If randy=0 And gamResult(slot,dater)<1 And charPop(char)>charPop(gamChar(slot)) Then satisfied=0 ;not good if losing
  randy=Rnd(0,4)
  If randy>0 And TitleHolder(char)>0 And gamResult(slot,dater)<1 Then satisfied=0 ;no champs if losing
  randy=Rnd(0,2)
  If randy>0 And fedChampWorld(fed)=char And charPop(gamChar(slot))<charPop(char)-5 Then satisfied=0 ;no title shot if not worthy
  randy=Rnd(0,2)
  If randy>0 And charHealth(char)<150 Then satisfied=0 ;favour healthy
  If charInjured(char)>1 Then satisfied=0 ;not injured
  If charFed(char)=9 Then satisfied=0 ;no dead wrestlers (interpromotional events)
  its=its+1
  If its>1000 Then satisfied=1
 Until satisfied=1
 ;interpromotional counterpart
 If gamSchedule(slot,GetDate())=>5
  fedder=gamSchedule(slot,GetDate())-4
  char=fedRoster(fedder,Rnd(1,fedSize(fedder)))
  If fedChampTag1(fed)=gamChar(slot) Or fedChampTag2(fed)=gamChar(slot) 
   If fedChampTag1(fedder)>0 Then char=fedChampTag1(fedder)
  EndIf
  If fedChampInter(fed)=gamChar(slot) And fedChampInter(fedder)>0 Then char=fedChampInter(fedder)
  If fedChampWorld(fed)=gamChar(slot) And fedChampWorld(fedder)>0 Then char=fedChampWorld(fedder)
 EndIf
 Return char
End Function

;GET NEW REFEREE
Function GetNewRef()
 char=0
 Repeat
  satisfied=1
  char=fedRoster(fed,Rnd(1,fedSize(fed)))
  randy=Rnd(0,5)
  If randy=<2 ;favour official refs
   For count=1 To fedSize(fed)
    If DesignatedRef(fedRoster(fed,count))=1 Then char=fedRoster(fed,count)
   Next
  EndIf
  randy=Rnd(0,10)
  If randy=0 And charEnemy(gamChar(slot))>0 Then char=charEnemy(gamChar(slot)) ;enemy!
  randy=Rnd(0,10)
  If randy=0 And fedChampWorld(fed)<>gamChar(slot) And gamReigns(slot,fed)=0 And charPop(gamChar(slot))=>50 And gamRole(slot)=1 
   char=fedChampWorld(fed) ;World champ contender
  EndIf
  If randy=1 And TitleHolder(gamChar(slot))=0 And gamReigns(slot,fed)=0 And gamRole(slot)=1 
   char=fedChampInter(fed) ;Inter champ contender
  EndIf
  If gamVariable(slot)=1 Then char=charFriend(gamChar(slot)) ;arranged friend!
  If fed=7 And fedBooker(fed)>0 Then char=fedBooker(fed)
  If gamSchedule(slot,GetDate())=>3 Then char=Rnd(1,no_chars) ;foreigners at interprom
  If char=gamChar(slot) Then satisfied=0 ;not you!
  For count=1 To no_plays
   If char=pChar(count) Then satisfied=0 ;not already booked
  Next
  If charInjured(char)>0 Then satisfied=0 ;not injured
  If charFed(char)=9 Then satisfied=0 ;no dead wrestlers
  its=its+1
  If its>1000 Then satisfied=1
 Until satisfied=1
 Return char
End Function

;GET NEW MATCH
Function GetNewMatch()
 If gamRole(slot)=2 Then matchPreset=10 Else matchPreset=2 
 ;chance novelty matches
 If gamSchedule(slot,GetDate())=2 Then randy=Rnd(-4,10) Else randy=Rnd(-4,30)
 If gamSchedule(slot,GetDate())=>5 Then randy=99
 If randy=-1 Then matchPreset=-1 ;harcore
 If randy=-2 And fed=<6 Then matchPreset=Rnd(-6,-3) ;death match
 If randy=<-3 And fed=<6 Then matchPreset=-2 ;cage
 If randy=0 Or randy=1 Then matchPreset=Rnd(3,7)
 If randy=2 And gamRole(slot)=1 Then matchPreset=8
 If randy=3 Or randy=4 
  If gamRole(slot)=1 And fed<>5 Then matchPreset=10 Else matchPreset=2
 EndIf
 If randy=5 And gamRole(slot)=1 Then matchPreset=Rnd(11,15)
 ;fed specialities
 If randy<99 And fed=<6
  randy=Rnd(0,2)
  If randy=0 And fed=5 Then matchPreset=-7 ;MLG: shoot fight
  randy=Rnd(0,4)
  If randy=0 And (fed=1 Or fed=3) Then matchPreset=-1 ;FedOn: hardcore match 
  randy=Rnd(0,8)
  If randy=0 And fed=2 Then matchPreset=-2 ;AAW: steel cage
  If randy=0 And fed=4 Then matchPreset=Rnd(-6,-5) ;RSP: blast/electricity
  If randy=0 And fed=6 Then matchPreset=4 ;SLL: best of 3
 EndIf
 gamMatch(slot,GetDate())=matchPreset
End Function

;CONSTRUCT MATCH
Function ConstructMatch()
 ;construct
 GetMatch()
 If gamSchedule(slot,GetDate())=>5 Then matchType=2 ;force best of 3 at interpromotionals
 pChar(1)=gamChar(slot)
 If matchTeams=<0 ;singles
  pChar(2)=gamOpponent(slot,GetDate())
  If no_wrestlers=>3 Then pChar(3)=GetNewOpponent()
  If no_wrestlers=4 Then pChar(4)=GetNewOpponent()
 EndIf
 If matchTeams>0 ;team 
  pChar(3)=gamOpponent(slot,GetDate())
  If pChar(3)=charFriend(gamChar(slot)) Then pChar(3)=GetNewOpponent()
  If charFriend(pChar(3))>0 Then pChar(4)=charFriend(pChar(3)) Else pChar(4)=GetNewOpponent()
  If charFriend(pChar(1))>0 Then pChar(2)=charFriend(pChar(1)) Else pChar(2)=GetNewOpponent()
  ;ensure fellow champions
  If fedChampTag1(fed)=pChar(3) Then pChar(4)=fedChampTag2(fed) 
  If fedChampTag2(fed)=pChar(3) Then pChar(4)=fedChampTag1(fed)
  If fedChampTag1(fed)=pChar(1) Then pChar(2)=fedChampTag2(fed) 
  If fedChampTag2(fed)=pChar(1) Then pChar(2)=fedChampTag1(fed)
 EndIf
 If matchTeams=-1 Then pChar(1)=pChar(4) : pChar(4)=gamChar(slot) ;make player last in rumbles!
 ;forced team
 If gamVariable(slot)=6 
  pChar(2)=charEnemy(gamChar(slot))
  pChar(3)=GetNewOpponent()
  pChar(4)=GetNewOpponent()
 EndIf
 ;get ref
 pChar(no_wrestlers+1)=GetNewRef()
End Function

;GET NEW ARENA
Function GetNewArena()
 ;location
 If fedPop(fed)=>70 Then arenaPreset=Rnd(-6,12) Else arenaPreset=Rnd(4,11)
 If arenaPreset<0 Then arenaPreset=Rnd(0,3)
 If fed=7 Then arenaPreset=7
 ;atmos
 arenaAtmos=Rnd(-6,no_atmos-1)
 If arenaAtmos<0 Or arenaAtmos=12 Then arenaAtmos=Rnd(-2,4)
 If arenaAtmos<0 Then arenaAtmos=0
 If arenaPreset=9 Or arenaPreset=10 Or arenaPreset=11 Then arenaAtmos=8
 ;attendance
 arenaCrowd=0
 If fedPop(fed)=>25 Then arenaCrowd=Rnd(0,1)
 If fedPop(fed)=>40 Then arenaCrowd=1
 If fedPop(fed)=>65 Then arenaCrowd=Rnd(1,2)
 If fedPop(fed)=>80 Then arenaCrowd=2
 If gamSchedule(slot,GetDate())=>2 Then arenaCrowd=arenaCrowd+1
 If arenaCrowd>1 And fedPop(fed)<50 Then arenaCrowd=1
 If arenaCrowd>2 Then arenaCrowd=2
 If arenaPreset=<3 And arenaCrowd=<1 Then arenaPreset=Rnd(4,9)
 ;ring
 arenaApron=1 : arenaCanvas=Rnd(0,3)
 If gamSchedule(slot,GetDate())=2 And fed=<7 Then arenaApron=2 : arenaCanvas=3 ;PPV
 If gamSchedule(slot,GetDate())=3 Then arenaApron=3 : arenaCanvas=4 ;tribute
 If gamSchedule(slot,GetDate())=4 Then arenaApron=4 : arenaCanvas=4 ;charity
 If gamSchedule(slot,GetDate())=>5 Then arenaApron=5 : arenaCanvas=4 ;international
 arenaMatting=Rnd(0,4)
 randy=Rnd(0,1)
 If randy=0 Then arenaMatting=Rnd(2,3)
 ;specific ropes
 If fed=1 ;FO
  randy=Rnd(0,1) 
  If randy=0 Then arenaRopes=1
  If randy=1 Then arenaRopes=5
 EndIf
 If fed=2 Then arenaRopes=Rnd(0,3) ;AAW
 If fed=3 Then arenaRopes=6 ;UKW
 If fed=4 Then arenaRopes=Rnd(3,5) ;RSP
 If fed=5 ;MLG
  randy=Rnd(0,2) 
  If randy=0 Then arenaRopes=3
  If randy>0 Then arenaRopes=7
 EndIf
 If fed=6 ;SLL
  randy=Rnd(0,3) 
  If randy=0 Then arenaRopes=1
  If randy=1 Then arenaRopes=4
  If randy=>2 Then arenaRopes=8
 EndIf
 If fed=7 Then arenaRopes=Rnd(3,4)
 If fed=8 Then arenaRopes=0
 If fed=9 Then arenaRopes=3
 If gamSchedule(slot,GetDate())=>3 ;international
  randy=Rnd(0,1)
  If randy=0 Then arenaRopes=0
  If randy=1 Then arenaRopes=3
 EndIf
End Function

;////////////////////// 17. CAREER CALENDAR /////////////////////////////
Function Calendar()
fed=charFed(gamChar(slot))
;minimum difficulty
If optDiff<1 Then optDiff=1
;ensure match & opponent
For count=1 To no_plays
 pChar(count)=0
Next
If gamOpponent(slot,GetDate())=0 Or (gamSchedule(slot,GetDate())=>3 And charFed(gamOpponent(slot,GetDate())=charFed(gamChar(slot))))
 gamOpponent(slot,GetDate())=GetNewOpponent()
EndIf
matchPromo=gamAngle(slot,GetDate())
matchPreset=gamMatch(slot,GetDate())
If matchPreset=0 Then GetNewMatch()
ConstructMatch()
;set injured dates
If charInjured(gamChar(slot))>0
 dater=GetDate()
 For count=1 To charInjured(gamChar(slot))
  gamSchedule(slot,dater)=-1
  dater=dater+1
  If dater>48 Then dater=1
 Next
EndIf
If gamVariable(slot)=7 Then gamSchedule(slot,GetDate())=1
;FPS
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
scroller=700-(gamMonth(slot)*230)
keytim=0 : go=0 : gotim=0 : foc=1
While go=0

	Cls
	Repeat
		elapsed=MilliSecs()-time
	Until elapsed

	;how many 'frames' have elapsed	
	ticks=elapsed/period
	
	;fractional remainder
	tween#=Float(elapsed Mod period)/Float(period)
	
For k=1 To ticks
	time=time+period
	If k=ticks Then CaptureWorld
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
    gotim=gotim+1
	If gotim>20 
	 If KeyDown(keyEscape) Then go=-1
	 If KeyDown(keyProceed) Or JoyDown(1) Or MouseDown(1) Then go=1
	EndIf
	
	If keytim=0
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=6
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=6
	 ;cheats!
	 If KeyDown(29) And KeyDown(18) ;force enemy
	  keytim=10 : PlaySound sCrowd(3)
	  charEnemy(gamChar(slot))=fedRoster(fed,Rnd(1,fedSize(fed))) 
	 EndIf
	 If KeyDown(29) And KeyDown(33) ;force friend
	  keytim=10 : PlaySound sCrowd(2)
	  charFriend(gamChar(slot))=fedRoster(fed,Rnd(1,fedSize(fed))) 
	 EndIf
	 If KeyDown(29) And KeyDown(46) ;force title shot
	  keytim=10 : PlaySound sCrowd(7)
	  gamOpponent(slot,GetDate())=fedChampWorld(fed) : pChar(2)=fedChampWorld(fed) 
	 EndIf
	 If KeyDown(29) And KeyDown(20) Then go=5 ;force change of role
	EndIf
	If foc<1 Then foc=7
	If foc>7 Then foc=1
	
	;browse schedule
	If KeyDown(203) Or JoyXDir()=-1 Then scroller=scroller+15 : scrolltim=50
	If KeyDown(205) Or JoyXDir()=1 Then scroller=scroller-15 : scrolltim=50
	;scroller=scroller+MouseXSpeed()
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
	
	;force job offer
	If KeyDown(46) And KeyDown(49) Then PlaySound sCrowd(6) : foc=99 : go=1
	
UpdateWorld
Next
RenderWorld tween#

;DISPLAY
TileImage gTile
If gamSchedule(slot,GetDate())=>3 Then DrawImage gLogo2,400,75 Else DrawImage gFed(charFed(gamChar(slot))),400,75
;wrestler profile
If (KeyDown(57) Or JoyDown(2) Or MouseDown(2)) And gamSchedule(slot,GetDate())>0
 DrawProfile(gamOpponent(slot,GetDate()),190,27) 
Else 
 DrawProfile(gamChar(slot),190,27)
EndIf
;DATE LINE
SetFont font1
x=0 : y=189 : dater=0 : monther=1
For cyc=1 To 48
 dater=dater+1
 If dater>4 Then dater=1 : monther=monther+1
 If dater=1 Then x=x+80 Else x=x+50
 ;highlighter
 If cyc=GetDate()
  Color 255,Rnd(100,200),0
  Oval (x-20)+scroller,y-20,40,40,0
  Oval (x-19)+scroller,y-19,38,38,0
  DrawImageRect charPhoto(gamChar(slot)),x+scroller,y-15,0,0,70,55
 EndIf
 ;result
 If gamSchedule(slot,cyc)=>0 And gamSchedule(slot,cyc)=<4 Then DrawImage gDate(gamSchedule(slot,cyc)),x+scroller,y 
 If gamSchedule(slot,cyc)=>5 Then DrawImage gDate(5),x+scroller,y 
 If gamSchedule(slot,cyc)=-1 Then DrawImage gInjury,x+scroller,y 
 If gamResult(slot,cyc)=1 Then DrawImage gWin,x+scroller,y 
 If gamResult(slot,cyc)=-1 Then DrawImage gLose,x+scroller,y 
 If gamResult(slot,cyc)=0 Then DrawImage gTie,x+scroller,y 
 ;month boxes
 If dater=1 
  If gamMonth(slot)=monther
   DrawImage gMenuBox(5),(x+75)+scroller,y+45
   Color 75,75,75
   Text (x+75)+scroller,y+45,textMonth$(monther),1,1
   Outline(textWeek$(gamWeek(slot))+" of "+textMonth$(gamMonth(slot))+" "+gamYear(slot),(x+75)+scroller,y+70,100,50,0,255,220,200)
  Else
   DrawImage gMenuBox(6),(x+75)+scroller,y+45
   Color 0,0,0
   Text (x+75)+scroller,y+45,textMonth$(monther),1,1
  EndIf
 EndIf
Next
;titles?
If gamSchedule(slot,GetDate())>0
 If matchChamps=1 And matchTeams>0 And (TitleHolder(gamChar(slot))=3 Or TitleHolder(pChar(2))=3 Or TitleHolder(pChar(3))=3)
  DrawImage gBeltIcon(3),400,305
 EndIf
 If matchChamps=1 And (fedChampInter(fed)=gamChar(slot) Or fedChampInter(fed)=gamOpponent(slot,GetDate())) Then DrawImage gBeltIcon(2),400,305
 If matchChamps=1 And (fedChampWorld(fed)=gamChar(slot) Or fedChampWorld(fed)=gamOpponent(slot,GetDate())) Then DrawImage gBeltIcon(1),400,305
EndIf
;match summary
match$=matchName$+" Match"
If matchTeams=<0 
 If no_wrestlers=2 Then opponent$="vs "+charName$(gamOpponent(slot,GetDate()))
 If no_wrestlers=3 Then opponent$="vs "+charName$(gamOpponent(slot,GetDate()))+" vs "+charName$(pChar(3))
 If no_wrestlers=4 Then opponent$="vs "+charName$(gamOpponent(slot,GetDate()))+" vs "+charName$(pChar(3))+" vs "+charName$(pChar(4))
EndIf
If matchTeams>0 Then opponent$="vs "+charName$(gamOpponent(slot,GetDate()))+"'s Team"
If gamSchedule(slot,GetDate())=0 Then match$="No Match" : opponent$="(Nothing booked)"
If gamSchedule(slot,GetDate())=-1 Then match$="No Match" : opponent$="(Injured)"
If gamSchedule(slot,GetDate())=3 Then match$="Tribute "+match$
If gamSchedule(slot,GetDate())=4 Then match$="Charity "+match$
If gamSchedule(slot,GetDate())=>5 Then match$="Inter-Promotional Match"
guy=gamOpponent(slot,GetDate())
If gamSchedule(slot,GetDate())=>3 And charFed(guy)<>fed Then opponent$="vs "+fedShort$(charFed(guy))+"'s "+charName$(guy)
SetFont font2
Outline(match$,400,297,50,0,0,150,0,0)
SetFont font1
Outline(opponent$,400,313,50,50,70,180,180,200)
;options
SetFont font1
y=351
DrawBox(1,400,y,1,0)
If gamSchedule(slot,GetDate())>0 Then DrawOption(1,400,y,"PLAY MATCH","",0)
If gamSchedule(slot,GetDate())=<0 Then DrawOption(1,400,y,"END NIGHT","",0)
DrawBox(2,400,y+32,1,0)
DrawOption(2,400,y+32,"EDIT CHARACTER","",0)
DrawBox(3,400,y+64,1,0)
DrawOption(3,400,y+64,"TRAINING","",0)
DrawBox(4,400,y+96,1,0)
DrawOption(4,400,y+96,"VIEW ROSTER","",0)
DrawBox(5,400,y+128,1,0)
DrawOption(5,400,y+128,"WORLD LEADERS","",0)
DrawBox(6,400,y+165,1,0)
DrawOption(6,400,y+165,"RETIRE!","",0)
DrawBox(7,400,y+197,1,0)
DrawOption(7,400,y+197,"SAVE & EXIT","",0)
If foc=3
 If gamTraining(slot)>0 Then DrawImage gWin,480,y+64 Else DrawImage gLose,480,y+64
EndIf
If foc=4 Then DrawFedProfile(fed,635,402)
;inst
Outline("UP/DOWN=Select option, SPACE=View opponent, ENTER=Proceed, ESC=Exit",400,582,0,0,0,85,85,85)
;cursor
If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect
DrawImage gCursor,MouseX()+10,MouseY()+9

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()

Wend
If go=-1 Then screen=16 : PlaySound sMenuBack
If go=1 
 PlaySound sMenuGo
 If foc=1 ;go to match
  FindTrashTalk() : GetNewArena()
  If gamSchedule(slot,GetDate())=<0 Then screen=21 Else screen=3
 EndIf
 If foc=2 Then saver=gamChar(slot) : screen=2
 If foc=3 Then screen=20
 If foc=4 Then screen=22
 If foc=5 Then screen=29
 If foc=6 Then negTopic=1 : screen=23
 If foc=7 Then SaveProgress() : screen=1
 If foc=99 Then fed=Rnd(1,6) : screen=24 ;offer cheat
EndIf
If go=5 Then negTopic=8+gamRole(slot) : screen=23 ;force change of role
End Function

;CALCULATE WEEK FROM DATE
Function GetDate()
 If game=1 Then value=((gamMonth(slot)-1)*4)+gamWeek(slot) Else value=0
 Return value
End Function

;DRAW OFFICE SCENE
Function DrawOffice(char,y)
 DrawImage gOffice,400,y
 If fedBooker(fed)>0 Then DrawImage charPhoto(fedBooker(fed)),460,y+8
 DrawImage gDesk,450,y+42
 If char>0 And char<>fedBooker(fed) And charFed(char)<>9 Then DrawImage charPhoto(char),330,y+15
End Function

;////////////////////// 20. TRAINING /////////////////////////////
Function Training()
Loader("Please Wait","Preparing to work-out...")
;camera
cam=CreateCamera()
CameraViewport cam,0,0,GraphicsWidth(),GraphicsHeight()
camX#=0 : camY#=21 : camZ#=29
camXA#=10 : camYA#=180 : camZA#=0
PositionEntity cam,camX#,camY#,camZ#
RotateEntity cam,camXA#,camYA#,camZA#
ClsColor 5,5,30
CameraClsMode cam,0,1
light=CreateLight(1)
PositionEntity light,-20,10,30
LightColor light,150,150,150
AmbientLight 150,150,150
;trainee
cyc=1 : pChar(cyc)=gamChar(slot) : pYA#(1)=0
p(cyc)=LoadAnimMesh("model/bodies/body"+charModel(pChar(cyc),2)+".3ds");0
scaler#=charHeight(pChar(cyc))*0.001
ScaleEntity p(cyc),0.08+scaler#,0.08+scaler#,0.08+scaler#
Seq(305)=LoadAnimSeq(p(cyc),"model/sequences/taunts.3ds") ;source
Seq(302)=LoadAnimSeq(p(cyc),"model/sequences/movement.3ds") ;movement
Seq(1)=ExtractAnimSeq(p(cyc),2125,2155,Seq(305)) ;rest
Seq(2)=ExtractAnimSeq(p(cyc),2165,2195,Seq(305)) ;press up
Seq(3)=ExtractAnimSeq(p(cyc),2220,2270,Seq(305)) ;stretching
Seq(4)=ExtractAnimSeq(p(cyc),  0, 80,Seq(302)) ;run
Seq(5)=ExtractAnimSeq(p(cyc),2280,2320,Seq(305)) ;sit up
Seq(6)=ExtractAnimSeq(p(cyc),2340,2390,Seq(305)) ;abuse!
Seq(7)=ExtractAnimSeq(p(cyc),2165,2390,Seq(305)) ;marathon
Animate p(cyc),1,Rnd(0.1,0.4),Seq(1),0
EntityOrder p(cyc),8
GetLimbs(cyc)
ApplyCostume(cyc,pChar(cyc),2)
GetAccessories(cyc,pChar(cyc),2) 
For count=19 To no_weapLimbs
 HideEntity pLimb(cyc,count)
Next
;FPS
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
If gamGym(slot)>0 Then gym=gamGym(slot) Else gym=1
If gamTraining(slot)>0 Then foc=gamTraining(slot) Else foc=0
keytim=10 : go=0 : gotim=0 : oldfoc=foc
While go=0

	Cls
	Repeat
		elapsed=MilliSecs()-time
	Until elapsed

	;how many 'frames' have elapsed	
	ticks=elapsed/period
	
	;fractional remainder
	tween#=Float(elapsed Mod period)/Float(period)
	
For k=1 To ticks
	time=time+period
	If k=ticks Then CaptureWorld
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
    gotim=gotim+1
	If gotim>20 
	 If KeyDown(keyEscape) Then go=-1 
	 If KeyDown(keyProceed) Or JoyDown(1) Or MouseDown(1) Then go=1
	EndIf
	;courses
	If keytim=0
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=6 ;: PlaySound sMenuSelect
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=6 ;: PlaySound sMenuSelect
     If KeyDown(203) Or JoyXDir()=-1 Then gym=gym-1 : keytim=6
	 If KeyDown(205) Or JoyXDir()=1 Then gym=gym+1 : keytim=6
	EndIf
	If gym>5 Then gym=5
	If gym<1 Then gym=1
	If gym=1 Then start=0 Else start=1
	If foc>6 Then foc=6
	If foc<start Then foc=start
	
	;MODEL STATUS
	;get gym
	If gym=1 Then pX#(1)=19 : pY#(1)=18 : pZ#(1)=0 : speeder#=0.5
	If gym=2 Then pX#(1)=9.5 : pY#(1)=18 : pZ#(1)=0 : speeder#=0.9
	If gym=3 Then pX#(1)=0 : pY#(1)=18 : pZ#(1)=0 : speeder#=1.1
	If gym=4 Then pX#(1)=-9.5 : pY#(1)=18 : pZ#(1)=0 : speeder#=1.3
	If gym=5 Then pX#(1)=-19 : pY#(1)=18 : pZ#(1)=0 : speeder#=1.5
	If foc=3 Then speeder#=speeder#*2.5 
	pState(1)=foc+1
	;states
	If pState(1)<>pOldState(1) Or speeder#<>oldspeeder#
	 Animate p(cyc),1,speeder#,Seq(pState(1)),5
     pOldState(1)=pState(1) : oldspeeder#=speeder#
    EndIf  
	;display
	PositionEntity p(1),pX#(1),pY#(1),pZ#(1)
    RotateEntity p(1),0,pYA#(1),0 
    PointEntity light,p(1)
	
UpdateWorld
Next
TileImage gTile
RenderWorld 1;tween#

;DISPLAY
DrawImage gLogo2,400,75
;GYMs
SetFont font1
x=-20 : y=295
For count=1 To 5
 x=x+140
 If MouseX()>x-65 And MouseX()<x+65 And MouseY()>y-95 And MouseY()<y+10 Then gym=count
 If gym=count Then shower=-1 Else shower=-2
 DrawBox(shower,x,y,0,0)
 DrawOption(shower,x,y,"","",0)
 DrawImage gStar(count),x+2,y-2
 If gym=count Then r=255 : g=220 : b=0 Else r=155 : g=120 : b=0 
 If gymCost(count)>0 And gamClauseTrain(slot)<2
  If gamClauseTrain(slot)=1 Then coster=gymCost(count)/2 Else coster=gymCost(count)
  OutlineStraight("$"+GetFigure$(coster)+" per week",x-55,y-20,50,20,0,r,g,b)
 Else
  OutlineStraight("$FREE",x-55,y-20,50,20,0,r,g,b)
 EndIf 
Next
;courses
x=-20+(140*gym) : y=y+30
If gym=1 Then start=0 Else start=1
For count=start To 6
 DrawBox(count,x,y,0,0)
 DrawOption(count,x,y,textCourse$(count),"",0)
 y=y+30
Next
;development
x=190 : y=27 : char=gamChar(slot)
DrawProfile(char,x,y)
SetFont font0
If charOldStr(char)<charStr(char) Then Color 0,255,0 : Text x-7,y+29,"+"+(charStr(char)-charOldStr(char)) 
If charOldStr(char)>charStr(char) Then Color 255,0,0 : Text x-7,y+29,(charStr(char)-charOldStr(char)) 
If charOldSkl(char)<charSkl(char) Then Color 0,255,0 : Text x-7,y+44,"+"+(charSkl(char)-charOldSkl(char)) 
If charOldSkl(char)>charSkl(char) Then Color 255,0,0 : Text x-7,y+44,(charSkl(char)-charOldSkl(char)) 
If charOldAgl(char)<charAgl(char) Then Color 0,255,0 : Text x-7,y+59,"+"+(charAgl(char)-charOldAgl(char)) 
If charOldAgl(char)>charAgl(char) Then Color 255,0,0 : Text x-7,y+59,(charAgl(char)-charOldAgl(char)) 
If charOldStam(char)<charStam(char) Then Color 0,255,0 : Text x+88,y+14,"+"+(charStam(char)-charOldStam(char)) 
If charOldStam(char)>charStam(char) Then Color 255,0,0 : Text x+88,y+14,(charStam(char)-charOldStam(char)) 
If charOldTough(char)<charTough(char) Then Color 0,255,0 : Text x+88,y+29,"+"+(charTough(char)-charOldTough(char)) 
If charOldTough(char)>charTough(char) Then Color 255,0,0 : Text x+88,y+29,(charTough(char)-charOldTough(char)) 
;warnings
SetFont font1
If gym>1 And gamBank(slot)=<0 And gamClauseTrain(slot)<2
 Outline("You can't afford this level of training!",400,540,100,50,0,255,Rnd(150,240),0)
EndIf
If foc>0 And charInjured(gamChar(slot))>0 Then Outline("You can't train whilst injured!",400,550,60,0,0,Rnd(150,240),0,0)
;inst
Outline("LEFT/RIGHT=Select gym, UP/DOWN=Select course, ENTER=Confirm, ESC=Exit",400,580,0,0,0,85,85,85)
;cursor
If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect 
If gym<>oldgym Then oldgym=gym : PlaySound sMenuBrowse 
DrawImage gCursor,MouseX()+10,MouseY()+9

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()

Wend
If (gamBank(slot)=<0 And gamGym(slot)>1 And gamClauseTrain(slot)<2) Or charInjured(gamChar(slot))>0
 PlaySound sNoNo : gym=1
 If charInjured(gamChar(slot))>0 Then foc=0
Else
 PlaySound sMenuGo
EndIf
ClsColor 0,0,0
FreeEntity cam
FreeEntity light
FreeEntity p(1)
If go=1
 gamGym(slot)=gym : gamTraining(slot)=foc
 SaveProgress()
EndIf
screen=17
End Function

;RESET OLD VALUES
Function ResetOldValues(char)
 charOldPop(char)=charPop(char)
 charOldStr(char)=charStr(char)
 charOldSkl(char)=charSkl(char)
 charOldAgl(char)=charAgl(char)
 charOldStam(char)=charStam(char)
 charOldTough(char)=charTough(char)
 charOldRep(char)=charRep(char)
End Function

;RESET OLD COSTUME
Function ResetOldCostume(char)
 charOldTheme(char)=charTheme(char)
 charOldLight(char)=charLight(char)
 charOldWeapon(char)=charWeapon(char)
 For count=1 To 3
  charOldModel(char,count)=charModel(char,count)
  charOldHairStyle(char,count)=charHairStyle(char,count)
  charOldHat(char,count)=charHat(char,count)
  charOldSpecs(char,count)=charSpecs(char,count)
  charOldHair(char,count)=charHair(char,count)
  charOldFace(char,count)=charFace(char,count)
  charOldBody(char,count)=charBody(char,count)
  charOldArms(char,count)=charArms(char,count)
  charOldLegs(char,count)=charLegs(char,count)
 Next
End Function

;CALCULATE COSTUME COSTS
Function AssessCostume(char)
 value=0
 If charTheme(char)>0 And charOldTheme(char)<>charTheme(char) 
  If charTheme(char)=1 Then value=value+300
  If charTheme(char)=>2 And charTheme(char)=<34 Then value=value+100
  If charTheme(char)=>35 And charTheme(char)=<no_themes Then value=value+200
 EndIf
 If charLight(char)>0 And charOldLight(char)<>charLight(char) Then value=value+20
 ;If charWeapon(char)>0 And charOldWeapon(char)<>charWeapon(char) Then value=value+weapCost(charWeapon(char))
 If charWeapon(char)>0 Then value=value+weapCost(charWeapon(char)) 
 If charOldModel(char,1)<>charModel(char,1) 
  If ModelType(charOldModel(char,1))=ModelType(charModel(char,1)) Then value=value+25 Else value=value+1000
 EndIf
 If charOldFace(char,1)<>charFace(char,1) Then value=value+500
 For count=1 To 3
  If charOldHairStyle(char,count)<>charHairStyle(char,count) Then value=value+25
  If charOldHat(char,count)<>charHat(char,count) Then value=value+20
  If charOldSpecs(char,count)<>charSpecs(char,count) Then value=value+20
  If charOldHair(char,count)<>charHair(char,count) Then value=value+20
  If charOldBody(char,count)<>charBody(char,count) Then value=value+25
  If charOldArms(char,count)<>charArms(char,count) Then value=value+15
  If charOldLegs(char,count)<>charLegs(char,count) Then value=value+30
 Next
 Return value
End Function

;CHECK MODEL COMPATIBILITY
Function ModelType(model)
 value=model
 If model=3 Or model=9 Then value=2 ;consistent normal
 If model=8 Then value=7 ;consistent female
 Return value
End Function

;DESIGNATED REFEREE?
Function DesignatedRef(char)
 value=0
 If charBody(char,1)=>18 And charBody(char,1)=<20 Then value=1
 Return value
End Function

;////////////////////// 24. CONTRACT NEGOTIATIONS /////////////////////////////
Function ContractNegotiations()
;get setting
negSetting=0
If fed=charFed(gamChar(slot)) Then negTopic=0 Else negTopic=1
Loader("Please Wait","Visiting "+fedName$(fed)+"...")
PrepareMeeting()
ChannelVolume chSong,0.5
;initial contract
negChances=Rnd(1,GetRating(gamChar(slot))*2)
If negTopic=0 And negChances<GetRating(gamChar(slot)) Then negChances=GetRating(gamChar(slot))
negTim=0 : negStage=0 : negVerdict=0
negPayOff=0 : negContract=Rnd(20,35)
negWorth=GetValue(gamChar(slot))*GetValue(gamChar(slot))
If gamSalary(slot)>0 And negWorth>gamSalary(slot)*2 Then negWorth=gamSalary(slot)*2 ;not x2 more than current
If gamSalary(slot)=0 And gamExperience(slot,1)=0 And gamExperience(slot,2)=0 And gamExperience(slot,3)=0 And gamExperience(slot,4)=0 And gamExperience(slot,5)=0 And gamExperience(slot,6)=0
 negWorth=GetValue(gamChar(slot))*5 ;low first salary
EndIf
If TitleHolder(gamChar(slot))>0 Then negWorth=negWorth+(negWorth/4) ;champ bonus
conflict=0
If fedRep(fed)>charRep(gamChar(slot)) Then conflict=fedRep(fed)-charRep(gamChar(slot))
If fedRep(fed)<charRep(gamChar(slot)) And fedRep(fed)<50 And charRep(gamChar(slot))>50 Then conflict=charRep(gamChar(slot))-fedRep(fed)
reducer=(negWorth/40)*(conflict/5)
negWorth=negWorth-reducer
If gamSalary(slot)=0 Or charInjured(gamChar(slot))>4 Or charEnemy(gamChar(slot))=fedBooker(fed) Or charEnemy(fedBooker(fed))=gamChar(slot)
 negWorth=negWorth/2
EndIf
If negWorth<50 Then negWorth=50
negWorth=RoundOff(negWorth,5) 
negSalary=negWorth
;clauses
If fed=1 Then negClauseImage=1 Else negClauseImage=0
If fed=5 Then negClausePerform=1 Else negClausePerform=0
If fed=4 Then negClauseHealth=1 Else negClauseHealth=0
If fed=2 Then negClauseTrain=1 Else negClauseTrain=0
If fed=3 Then negContract=10
;FPS
period=1000/FPS  
time=MilliSecs()-period
;MAIN LOOP
keytim=0 : go=0 : gotim=0 : foc=1 : charged=0
While go=0

	Cls
	Repeat
		elapsed=MilliSecs()-time
	Until elapsed

	;how many 'frames' have elapsed	
	ticks=elapsed/period
	
	;fractional remainder
	tween#=Float(elapsed Mod period)/Float(period)
	
For k=1 To ticks
	time=time+period
	;If k=ticks Then CaptureWorld
	
	;portal
	If KeyDown(keyEscape) Or KeyDown(keyProceed) Or JoyDown(1) Or MouseDown(1)
	 If negStage<>1 And negStage<>3 And keytim=0 Then negTim=negTim+100 : PlaySound sMenuBrowse : keytim=10
	EndIf
	If negStage=>4 And negTim>300 Then go=1
	keytim=keytim-1
	If keytim<1 Then keytim=0 
	;CONFIRMATION
	If keytim=0 And negStage=3
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=6
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=6
	 If foc<1 Then foc=1
	 If foc>2 Then foc=2
	 If KeyDown(keyProceed) Or JoyDown(1) Or MouseDown(1)
	  PlaySound sMenuGo : negTim=0 : keytim=10
	  If foc=1 Then negStage=4
	  If foc=2 Then negStage=5
	 EndIf
	EndIf
	;CONFIGURE CONTRACT
	If keytim=0 And negStage=1
	 ;browse up/down
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=6
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=6
	 If foc<1 Then foc=8
	 If foc>8 Then foc=1
	 ;browse left
	 If (KeyDown(203) Or JoyXDir()=-1 Or MouseDown(2)) And foc<8
	  PlaySound sMenuBrowse
	  If foc=1 Then negPayOff=negPayOff-100 : keytim=3
	  If foc=2 Then negSalary=negSalary-10 : keytim=3
	  If foc=3 Then negContract=negContract-1 : keytim=5
	  If foc=4 Then negClauseImage=negClauseImage-1 : keytim=8
	  If foc=5 Then negClausePerform=negClausePerform-1 : keytim=8
	  If foc=6 Then negClauseHealth=negClauseHealth-1 : keytim=8
	  If foc=7 Then negClauseTrain=negClauseTrain-1 : keytim=8
	 EndIf
	 ;browse right
	 If (KeyDown(205) Or JoyXDir()=1 Or MouseDown(1)) And foc<8
	  PlaySound sMenuBrowse
	  If foc=1 Then negPayOff=negPayOff+100 : keytim=3
	  If foc=2 Then negSalary=negSalary+10 : keytim=3
	  If foc=3 Then negContract=negContract+1 : keytim=5
	  If foc=4 Then negClauseImage=negClauseImage+1 : keytim=8
	  If foc=5 Then negClausePerform=negClausePerform+1 : keytim=8
	  If foc=6 Then negClauseHealth=negClauseHealth+1 : keytim=8
	  If foc=7 Then negClauseTrain=negClauseTrain+1 : keytim=8
	 EndIf
	 ;submit proposal
	 If KeyDown(keyProceed) Or JoyDown(1) Or MouseDown(1)
	  If foc<8 And MouseDown(1)=0 Then foc=8 : keytim=10
	  If foc=8 And keytim=0
	   PlaySound sMenuGo : negStage=2 : negTim=0 : keytim=10
	   GetVerdict(gamChar(slot))
	  EndIf
	 EndIf
	 ;quit
	 If KeyDown(keyEscape) Then PlaySound sMenuBack : negStage=5 : negTim=10
	EndIf
	;contract limits
	If negPayOff<0 Then negPayOff=0
	If negPayOff>1000000 Then negPayOff=1000000 
	If negSalary<0 Then negSalary=0
	If negSalary>1000000 Then negSalary=1000000
	If negContract<1 Then negContract=1
	If negContract>48 Then negContract=48 
	If negClauseImage<0 Then negClauseImage=0
	If negClauseImage>2 Then negClauseImage=2
	If negClausePerform<0 Then negClausePerform=0
	If negClausePerform>2 Then negClausePerform=2
	If negClauseHealth<0 Then negClauseHealth=0
	If negClauseHealth>2 Then negClauseHealth=2
	If negClauseTrain<0 Then negClauseTrain=0
	If negClauseTrain>2 Then negClauseTrain=2     
	
	;SPEAKING
	negTim=negTim+1
	For cyc=1 To no_plays
	 FacialExpressions(cyc)
	Next
	;CAMERA
	Camera()
	If camZ#<695 Then camZ#=695
	PointEntity light,p(1)
	
UpdateWorld
Next  
RenderWorld 1

;DISPLAY
SetFont font3
r1=100 : g1=100 : b1=100
r2=250 : g2=250 : b2=250
x=400 : y=520 : promoCam=1
pSpeaking(1)=0 : pSpeaking(2)=0
;INTRODUCTIONS
;0. Renewal
If negStage=0 And negTopic=0
 If negTim>25 And negTim<275 And gamContract(slot)>0
  PassTheMic(2,0,0)
  OutlineS("Hi, "+charName$(pChar(1))+". I invited you into",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("my office today to re-negotiate your contract...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>25 And negTim<275 And gamContract(slot)=0
  PassTheMic(2,0,0)
  OutlineS("Hi, "+charName$(pChar(1))+". Your contract with us",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("has expired, so we need to discuss your future...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>300 And negTim<550
  If negSalary=<gamSalary(slot) Then PassTheMic(2,0,1) : OutlineS("I'm sure you'll agree that things haven't worked out so well?",x,y,r1,g1,b1,r2,g2,b2)
  If negSalary>gamSalary(slot) Then PassTheMic(2,0,0) : OutlineS("I must say that i'm delighted with your progress!",x,y,r1,g1,b1,r2,g2,b2)
  If gamContract(slot)>0 Then OutlineS("With that in mind, we'd like to make these adjustments:",x,y+35,r1,g1,b1,r2,g2,b2)
  If gamContract(slot)=0 Then OutlineS("With that in mind, we'd like to keep you on with this deal:",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>570 Then negStage=1 : negTim=0
EndIf
;1. Buy out
If negStage=0 And negTopic=1
 If negTim>25 And negTim<275
  PassTheMic(2,0,0)
  OutlineS("Nice to meet you, "+charName$(pChar(1))+". I invited you here",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("today to discuss working for "+fedName$(fed)+"...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>300 And negTim<550
  PassTheMic(2,0,-1)
  interest=1 : potential=GetValue(gamChar(slot))*GetValue(gamChar(slot))
  If negWorth=<gamSalary(slot) Or negWorth<potential-(potential/4) Then interest=0
  If interest=0 Then PassTheMic(2,0,1) : OutlineS("I must say you're not our preferred style of wrestler.",x,y,r1,g1,b1,r2,g2,b2)
  If interest=1 Then PassTheMic(2,0,0) : OutlineS("I've got to admit that we'd love to bring you to our show!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("With that in mind, we're prepared to offer you this deal:",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>570 Then negStage=1 : negTim=0
EndIf
;CONTRACT SETUP
If negStage=1
 SetFont font1 : x=338 : y=433
 PassTheMic(1,0,-1)
 If optSubtitles>0 Then Color 0,0,0 : Rect 0,410,800,300,1
 DrawBox(1,x,y,0,125)
 DrawOption(1,x,y,"Pay-Off","$"+GetFigure$(negPayOff),125)
 DrawBox(2,x,y+30,0,125)
 DrawOption(2,x,y+30,"Salary","$"+GetFigure$(negSalary)+" per week",125)
 DrawBox(3,x,y+60,0,125)
 DrawOption(3,x,y+60,"Contract",negContract+" weeks",125)
 ;clause hotspots
 If MouseX()>325 And MouseX()<475
  If MouseY()>y+80 And MouseY()<y+90 Then foc=4
  If MouseY()>y+91 And MouseY()<y+101 Then foc=5
  If MouseY()>y+102 And MouseY()<y+112 Then foc=6
  If MouseY()>y+113 And MouseY()<y+123 Then foc=7
 EndIf
 ;small print
 SetFont font0 : x=400
 If foc=4 Then r=230 : g=0 : b=0 : DrawImage gSmallPrint,x-85,y+87 Else r=150 : g=80 : b=80
 OutlineStraight("Image Rights:",x-68,y+85,0,0,0,r,g,b)
 If foc=5 Then r=230 : g=0 : b=0 : DrawImage gSmallPrint,x-85,y+98 Else r=150 : g=80 : b=80
 OutlineStraight("Perform Clause:",x-78,y+96,0,0,0,r,g,b)
 If foc=6 Then r=230 : g=0 : b=0 : DrawImage gSmallPrint,x-85,y+109 Else r=150 : g=80 : b=80
 OutlineStraight("Health Policy:",x-68,y+107,0,0,0,r,g,b)
 If foc=7 Then r=230 : g=0 : b=0 : DrawImage gSmallPrint,x-85,y+120 Else r=150 : g=80 : b=80
 OutlineStraight("Training Policy:",x-76,y+118,0,0,0,r,g,b)
 GetClauseColour(negClauseImage)
 OutlineStraight(textClauseImage$(negClauseImage),x,y+85,0,0,0,ColorRed(),ColorGreen(),ColorBlue())
 GetClauseColour(negClausePerform)
 OutlineStraight(textClausePerform$(negClausePerform),x,y+96,0,0,0,ColorRed(),ColorGreen(),ColorBlue())
 GetClauseColour(negClauseHealth)
 OutlineStraight(textClauseHealth$(negClauseHealth),x,y+107,0,0,0,ColorRed(),ColorGreen(),ColorBlue())
 GetClauseColour(negClauseTrain)
 OutlineStraight(textClauseTrain$(negClauseTrain),x,y+118,0,0,0,ColorRed(),ColorGreen(),ColorBlue())
 SetFont font1
 DrawBox(8,400,y+144,0,0)
 DrawOption(8,400,y+144,"PROCEED","",0)
EndIf
;VERDICTS
If negStage=2 And negTim>5 Then camFoc=2
If negStage=2 Then r1=100 : g1=0 : b1=0 : r2=250 : g2=150 : b2=150
If negStage=2 And negVerdict=0
 If negTim>25 And negTim<275
  PassTheMic(2,0,0)
  r1=0 : g1=100 : b1=0 : r2=150 : g2=250 : b2=150
  OutlineS("OK, i'm happy to draw up that contract for you!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("Just give us your signature and it's a done deal...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>290 Then negStage=3 : negTim=0
EndIf
If negStage=2 And negVerdict=1
 If negTim>25 And negTim<275
  PassTheMic(2,0,1)
  OutlineS("Forget about a 'pay-off'! We're already investing a lot",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("of money in you by buying-out your current contract...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>290 Then PushLuck() : negTim=10
EndIf
If negStage=2 And negVerdict=3
 If negTim>25 And negTim<275
  PassTheMic(2,0,1)
  OutlineS("$"+GetFigure$(negPayOff)+"?! Who do you think you are?!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("We're not giving you any more money than you deserve...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>290 Then PushLuck() : negTim=10
EndIf
If negStage=2 And negVerdict=4
 If negTim>25 And negTim<275
  PassTheMic(2,0,1)
  OutlineS("Come on, i think we both know that you're in no",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("position to demand a salary like that!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>290 Then PushLuck() : negTim=10
EndIf
If negStage=2 And negVerdict=5
 If negTim>25 And negTim<275
  PassTheMic(2,0,1)
  OutlineS("We prefer our wrestlers to sign on for longer than that!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("If you're not committed then you'll have to take a pay cut...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>290 Then PushLuck() : negTim=10
EndIf
If negStage=2 And negVerdict=6
 If negTim>25 And negTim<275
  PassTheMic(2,0,1)
  OutlineS("Sorry, but we have a strict dress code for our wrestlers.",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("We cannot allow you to disrupt the show's style...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>290 Then PushLuck() : negTim=10
EndIf
If negStage=2 And negVerdict=7
 If negTim>25 And negTim<275
  PassTheMic(2,0,1)
  OutlineS("What do YOU know about gimmicks?! We only give creative",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("control to wrestlers that have proven themselves...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>290 Then PushLuck() : negTim=10
EndIf
If negStage=2 And negVerdict=8
 If negTim>25 And negTim<275
  PassTheMic(2,0,1)
  OutlineS("No, we're not paying for your various costumes!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("We're investing enough money in you as it is...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>290 Then PushLuck() : negTim=10
EndIf
If negStage=2 And negVerdict=9
 If negTim>25 And negTim<275
  PassTheMic(2,0,1)
  OutlineS("No, we think it's important that you have a performance",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("incentive until you've proved yourself to us...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>290 Then PushLuck() : negTim=10
EndIf
If negStage=2 And negVerdict=10
 If negTim>25 And negTim<275
  PassTheMic(2,0,1)
  OutlineS("No, we're not prepared to give you unconditional pay!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("Very few people are THAT important to the company...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>290 Then PushLuck() : negTim=10
EndIf
If negStage=2 And negVerdict=11
 If negTim>25 And negTim<275
  PassTheMic(2,0,1)
  OutlineS("No, we're not so keen to pay for YOUR health care!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("We suspect that you're involved in too many 'accidents'...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>290 Then PushLuck() : negTim=10
EndIf
If negStage=2 And negVerdict=12
 If negTim>25 And negTim<275
  PassTheMic(2,0,1)
  OutlineS("No, we can't stretch to FULL health insurance. I think",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("you need a little incentive to take care of yourself...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>290 Then PushLuck() : negTim=10
EndIf

If negStage=2 And negVerdict=13
 If negTim>25 And negTim<275
  PassTheMic(2,0,1)
  OutlineS("Come on, there's no need to invest in YOUR training!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("I think you're as good as you'll ever be...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>290 Then PushLuck() : negTim=10
EndIf
If negStage=2 And negVerdict=14
 If negTim>25 And negTim<275
  PassTheMic(2,0,1)
  OutlineS("Come on, we both know that you're not short of money!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("You can afford to pay for your own training...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>290 Then PushLuck() : negTim=10
EndIf
If negStage=2 And negVerdict=15
 If negTim>25 And negTim<275
  PassTheMic(2,0,1)
  OutlineS("No, we're not paying for ALL of your training.",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("You're body isn't that desperate for help...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>290 Then PushLuck() : negTim=10
EndIf
If negStage=2 And negVerdict=16
 If negTim>25 And negTim<275
  PassTheMic(2,0,1)
  OutlineS("No, you don't need ALL of your training paid for.",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("You can afford to pay for what you need...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTim>290 Then PushLuck() : negTim=10
EndIf
;CONFIRMATION
If negStage=3
 SetFont font1 : x=400 : y=520
 PassTheMic(1,0,-1)
 DrawBox(1,x,y,1,0)
 DrawOption(1,x,y,"CONFIRM DEAL","",0)
 DrawBox(2,x,y+35,1,0)
 DrawOption(2,x,y+35,"BACK OUT","",0)
EndIf
;confirm success
If negStage=4 And negTim>25 And negTim<275 And negTopic=0
 PassTheMic(2,0,0)
 If negTim>27 And charged=0 Then PlaySound sCash : charged=1
 OutlineS("Good, i'm glad we've managed to hang onto you! ",x,y,r1,g1,b1,r2,g2,b2)
 OutlineS("Let's make the next "+negContract+" weeks your best yet...",x,y+35,r1,g1,b1,r2,g2,b2)
EndIf
If negStage=4 And negTim>25 And negTim<275 And negTopic=1
 PassTheMic(2,0,0)
 If negTim>27 And charged=0 Then PlaySound sCash : charged=1
 OutlineS("Great! Welcome to "+fedName$(fed)+"!",x,y,r1,g1,b1,r2,g2,b2)
 OutlineS("I look forward to seeing you on our show...",x,y+35,r1,g1,b1,r2,g2,b2)
EndIf
;confirm breakdown
If negStage=5 And negTim>25 And negTim<275
 PassTheMic(2,0,1)
 r1=100 : g1=0 : b1=0 : r2=250 : g2=150 : b2=150
 OutlineS("OK, this meeting isn't going anywhere...",x,y,r1,g1,b1,r2,g2,b2)
 OutlineS("Let's just forget about it for the timebeing.",x,y+35,r1,g1,b1,r2,g2,b2)
EndIf
;stat reminders
If negTim>5 Or negStage>0
 If camFoc=1 Then DrawProfile(gamChar(slot),190,27)
 If camFoc=2 Then DrawFedProfile(fed,200,30)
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
FreeEntity arena
FreeTexture tPicture
FreeEntity dummy
FreeEntity light
FreeEntity cam 
FreeEntity camPivot
For cyc=1 To no_plays
 FreeEntity p(cyc)
Next
For cyc=1 To 6
 FreeEntity i(cyc)
Next
;make transition
If negStage=4
 If fed<>charFed(gamChar(slot)) 
  fedBank(fed)=fedBank(fed)-(gamContract(slot)*gamSalary(slot))
  fedBank(charFed(gamChar(slot)))=fedBank(charFed(gamChar(slot)))+(gamContract(slot)*gamSalary(slot))
  gamNewContract(slot)=1 : gamRole(slot)=1
  Trade(gamChar(slot),charFed(gamChar(slot)),fed)
  ResetSchedule(GetDate())
  If gamSchedule(slot,GetDate())>0 Then gamSchedule(slot,GetDate())=0
 EndIf
 gamBank(slot)=gamBank(slot)+negPayOff
 gamSalary(slot)=negSalary
 gamContract(slot)=negContract
 gamClauseImage(slot)=negClauseImage
 gamClausePerform(slot)=negClausePerform
 gamClauseHealth(slot)=negClauseHealth
 gamClauseTrain(slot)=negClauseTrain
EndIf
;proceed
fed=charFed(gamChar(slot))
SaveChars()
SaveProgress()
screen=17
End Function

;LOSE CHANCES
Function PushLuck()
 negChances=negChances-1
 If negChances>0 Then negStage=1 Else negStage=5
End Function

;GET CONTRACT VERDICT
Function GetVerdict(char)
 negVerdict=0
 ;pay-off objections
 If negVerdict=0 And negPayOff>0 And gamContract(slot)>0 And TitleHolder(char)=0 And charPop(char)<fedPop(fed) And fedPop(charFed(char))<fedPop(fed) Then negVerdict=1 ;no buy out!
 If negVerdict=0 And negPayOff>0 And (negPayOff>negWorth*5 Or fedBank(fed)=<negPayOff) Then negVerdict=3 ;don't push your luck!
 ;salary/contract objections
 If negVerdict=0 And negContract=>20 And negSalary>negWorth+((negWorth/50)*(negContract-20)) And negSalary>gamSalary(slot) Then negVerdict=4 ;more than worth 
 If negVerdict=0 And fed<>3 And negContract<20 And negSalary>negWorth-((negWorth/100)*(20-negContract)) Then negVerdict=5 ;too short
 ;creative control
 If negVerdict=0 And negClauseImage>0 And charPop(char)<fedPop(fed) And fed=6 Then negVerdict=6 ;SLL like costume control
 If negVerdict=0 And negClauseImage>0 And fed<>1 And charPop(char)<fedPop(fed)-(fedPop(fed)/4) Then negVerdict=7 ;opinion isn't respected
 If negVerdict=0 And negClauseImage=2 And (negSalary=>negWorth Or negPayOff>0 Or fedBank(fed)<500000) Then negVerdict=8 ;can't afford to pay for costumes
 ;performance
 If fed<>5
  If negVerdict=0 And negClausePerform>0 And GetValue(char)<fedPop(fed)/2 Then negVerdict=9 ;need an incentive
  If negVerdict=0 And negClausePerform=2 And (charPop(char)<fedPop(fed) Or charAge(char)=>optOldAge) Then negVerdict=10 ;can't afford unconditional
 EndIf
 ;health
 If fed<>4
  risk=(charTough(char)+charRep(char))/2
  If negVerdict=0 And negClauseHealth>0 And risk<40 And charPop(char)<fedPop(fed) Then negVerdict=11 ;too injury prone for ANY cover
  If negVerdict=0 And negClauseHealth=2 And risk<75 Then negVerdict=12 ;too hardcore for full cover
 EndIf
 ;training
 If fed<>2
  If negVerdict=0 And negClauseTrain>0 And (GetValue(char)=>70 Or charAge(char)=>optOldAge) Then negVerdict=13 ;as good as you'll ever be
  If negVerdict=0 And negClauseTrain>0 And gamBank(slot)>0 And (negSalary=>1000 Or negPayOff>1000 Or fedBank(fed)<10000) Then negVerdict=14 ;don't need ANY financial help 
  If negVerdict=0 And negClauseTrain=2 And GetValue(char)>20 Then negVerdict=15 ;aren't bad enough for free training
  If negVerdict=0 And negClauseTrain=2 And gamBank(slot)>0 And (negSalary>200 Or negPayOff>0 Or fedBank(fed)<500000) Then negVerdict=16 ;aren't poor enough for free 
 EndIf
End Function

;CALCULATE WRESTLER VALUE (out of 840)
Function GetValue(char)
 valPop=charPop(char)-30
 If valPop<0 Then valPop=0
 valPop=valPop*5
 valStr=charStr(char)-30
 If valStr<0 Then valStr=0
 valSkl=charSkl(char)-30
 If valSkl<0 Then valSkl=0
 valAgl=charAgl(char)-30
 If valAgl<0 Then valAgl=0
 valStam=charStam(char)-30
 If valStam<0 Then valStam=0
 valTough=charTough(char)-30
 If valTough<0 Then valTough=0
 value=valPop+valStr+valSkl+valAgl+valStam+valTough
 If charAge(char)<optOldAge Then value=value/6 Else value=value/7
 If value>99 Then value=99
 If value<1 Then value=1
 Return value
End Function

;CALCULATE WRESTLER VALUE RATING (out of 5)
Function GetRating(char)
 value=GetValue(char)
 rating=1
 If value=>25 And value<45 Then rating=2
 If value=>45 And value<60 Then rating=3
 If value=>60 And value<75 Then rating=4
 If value=>75 Then rating=5
 Return rating
End Function

;HOLDING ANY TITLES?
Function TitleHolder(char)
 champ=0
 If fedChampTag1(charFed(char))=char Or fedChampTag2(charFed(char))=char Then champ=3
 If fedChampInter(charFed(char))=char Then champ=2
 If fedChampWorld(charFed(char))=char Then champ=1
 Return champ
End Function

;GET VALUE TO NEAREST ???
Function RoundOff(value,degree)
 floater#=value/degree
 inty=Int(floater#)
 returner=inty*degree
 Return returner
End Function 

;////////////////////// 21. END NIGHT /////////////////////////////
Function EndNight()
;performance income
gamIncome=gamSalary(slot)
If gamSchedule(slot,GetDate())=>0
 If gamSchedule(slot,GetDate())=2 Then gamIncome=gamIncome+(gamIncome/3) ;PPV bonus
 If gamSchedule(slot,GetDate())=>5 Then gamIncome=gamIncome*2 ;interpromotional bonus
 If gamResult(slot,GetDate())=<0 And gamClausePerform(slot)=0 Then gamIncome=0
 If gamResult(slot,GetDate())=<0 And gamClausePerform(slot)=1 Then gamIncome=gamIncome/2
EndIf
If gamSchedule(slot,GetDate())=3 Or gamSchedule(slot,GetDate())=4 Then gamIncome=0 ;donate income
;hustling
If gamVariable(slot)=4 
 If gamResult(slot,GetDate())=1 Then gamIncome=gamIncome+(gamSalary(slot)*5)
 If gamResult(slot,GetDate())=-1 Then gamIncome=gamIncome-(gamSalary(slot)*5)
EndIf
;injury reductions
If gamSchedule(slot,GetDate())=-1
 If charInjured(gamChar(slot))>0 And gamClauseHealth(slot)=0 Then gamIncome=0
 If charInjured(gamChar(slot))>0 And gamClauseHealth(slot)=1 Then gamIncome=gamIncome/2
EndIf
;living expenses
If fed=7 Then costLife=10 Else costLife=0
If gamSalary(slot)>0 Then costLife=gamSalary(slot)/5
If costLife<50 And charAge(gamChar(slot))=>18 Then costLife=50
costTrain=gymCost(gamGym(slot))
If gamClauseTrain(slot)=1 Then costTrain=costTrain/2
If gamClauseTrain(slot)=2 Or charInjured(gamChar(slot))>0 Then costTrain=0
costGimmick=0
If gamClauseImage(slot)=1 And gamVariable(slot)<>5 Then costGimmick=AssessCostume(gamChar(slot))
;managerial expenses
costManager=gamSalary(slot)/10
If costManager<50 Then costManager=50
man=charManager(gamChar(slot))
If man=0 Or charInjured(man)>1 Or optManagers=0 Or gamSchedule(slot,GetDate())=<0 Or (gamRole(slot)=2 And man=charFriend(gamChar(slot))) 
 costManager=0
EndIf
;calculate profit
gamProfit=gamIncome-(costLife+costGimmick+costManager+costTrain)
gamBalance=gamBank(slot)+gamProfit
;FPS
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
keytim=0 : go=0 : gotim=0 : foc=1
While go=0

	Cls
	Repeat
		elapsed=MilliSecs()-time
	Until elapsed

	;how many 'frames' have elapsed	
	ticks=elapsed/period
	
	;fractional remainder
	tween#=Float(elapsed Mod period)/Float(period)
	
For k=1 To ticks
	time=time+period
	If k=ticks Then CaptureWorld
	
    gotim=gotim+1
    If gotim>99 And gamBank(slot)<>gamBalance Then gotim=99
    ;advance
	If KeyDown(keyProceed) Or KeyDown(keyEscape) Or JoyDown(1) Or MouseDown(1)
	 If gotim<100 And gamBank(slot)<>gamBalance Then keytim=keytim-2
	 If gotim>110 Then go=1
	EndIf
	keytim=keytim-1
	If keytim<1 Then keytim=0 
	;clock new balance
	If gotim>50 And keytim=0 And gamBank(slot)<>gamBalance
	 ranger=5
	 If gamProfit>100 Or gamProfit<-100 Then ranger=10
	 If gamProfit>1000 Or gamProfit<-1000 Then ranger=50;ranger=100
	 If gamProfit>10000 Or gamProfit<-10000  Then ranger=500;ranger=1000
	 If gamProfit>100000 Or gamProfit<-100000  Then ranger=5000;ranger=10000
	 If gamBank(slot)<gamBalance Then gamBank(slot)=gamBank(slot)+ranger : PlaySound sMenuBrowse : keytim=5
	 If gamBank(slot)>gamBalance Then gamBank(slot)=gamBank(slot)-ranger : PlaySound sMenuBrowse : keytim=5
	 If gamBank(slot)>gamBalance-(ranger*2) And gamBank(slot)<gamBalance+(ranger*2) 
	  PlaySound sCash : gamBank(slot)=gamBalance
	  gotim=99 : keytim=10
	 EndIf
	EndIf
	
UpdateWorld
Next
RenderWorld tween#

;DISPLAY
TileImage gTile
DrawImage gFed(fed),400,75;DrawImage gLogo2,400,75
;office
DrawProfile(gamChar(slot),190,27)
DrawOffice(gamChar(slot),300)
;date
SetFont font2
Outline(textWeek$(gamWeek(slot))+" of "+textMonth$(gamMonth(slot))+" "+gamYear(slot),400,175,100,50,0,255,240,200)
;breakdown
y=425
SetFont font1
Color 255,180,0
Text 362,y,"Income:"
Text 331,y+20,"Living Costs:"
Text 301,y+35,"Gimmick Changes:"
Text 329,y+50,"Management:"
Text 358,y+65,"Training:"
Text 371,y+85,"Profit:"
Text 330,y+100,"New Balance:"
Color 255,255,255
Text 410,y,"$"+GetFigure$(gamIncome)
Text 410,y+20,"$"+GetFigure$(costLife)
Text 410,y+35,"$"+GetFigure$(costGimmick)
Text 410,y+50,"$"+GetFigure$(costManager)
Text 410,y+65,"$"+GetFigure$(costTrain)
If gamProfit=<0 Then Color 220,100,100 Else Color 100,220,100
Text 410,y+85,"$"+GetFigure$(gamProfit)
If gamBank(slot)=<0 Then Color 220,100,100 Else Color 255,255,255
Text 410,y+100,"$"+GetFigure$(gamBank(slot))
;report bonus
x=445
If gamIncome=>100 Or gamIncome=<-100 Then x=450
If gamIncome=>1000 Or gamIncome=<-1000 Then x=455
If gamIncome=>10000 Or gamIncome=<-10000 Then x=465
If gamIncome>0 And gamSchedule(slot,GetDate())=2 Then Color 180,80,180 : Text x,y,"(PPV Bonus!)"
If gamIncome>0 And gamSchedule(slot,GetDate())=>5 Then Color 180,80,180 : Text x,y,"(Bonus!)"
If gamSchedule(slot,GetDate())=3 Or gamSchedule(slot,GetDate())=4 Then Color 250,110,180 : Text 430,y,"(Donated)"
If gamVariable(slot)=4 Then Color 100,200,100 : Text x,y,"(Hustle!)"
;underlines
Color 255,100,0
Line 325,y+17,450,y+17
Line 325,y+82,450,y+82
;inst
SetFont font1
Outline("ENTER/ESC=Proceed",400,580,0,0,0,85,85,85)
;cursor
If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect
DrawImage gCursor,MouseX()+10,MouseY()+9

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()

Wend
PlaySound sMenuGo
If gamVariable(slot)=>20 Then gamVariable(slot)=0 ;reset news destinies
If gamResult(slot,GetDate())>-2 And charInjured(gamChar(slot))>0 Then charInjured(gamChar(slot))=charInjured(gamChar(slot))+1
SaveProgress()
NewNight()
End Function

;////////////////////// 28. DELAY NEW NIGHT /////////////////////////////
Function NightDelay()
;FPS
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
keytim=0 : go=0 : gotim=0 : x1=0 : x2=800
While go=0

	Cls
	Repeat
		elapsed=MilliSecs()-time
	Until elapsed

	;how many 'frames' have elapsed	
	ticks=elapsed/period
	
	;fractional remainder
	tween#=Float(elapsed Mod period)/Float(period)
	
For k=1 To ticks
	time=time+period
	If k=ticks Then CaptureWorld
	
    gotim=gotim+1
	If KeyDown(keyProceed) Or KeyDown(keyEscape) Or JoyDown(1) Or MouseDown(1)
	 If gotim>15 Then go=1
	EndIf
	If gotim>500 Then go=1 
	If x1<400 Then x1=x1+16
	If x2>400 Then x2=x2-16
	
UpdateWorld
Next
RenderWorld tween#

;DISPLAY
TileImage gTile
DrawImage gLogo1,400,275
;date
SetFont font3
Outline("New Night",x1,425,90,40,90,230,185,195)
SetFont font2
Outline(textWeek$(gamWeek(slot))+" of "+textMonth$(gamMonth(slot))+" "+gamYear(slot),x2,450,60,60,90,240,240,245)
;inst
SetFont font1
Outline("Press ENTER/ESC to proceed...",400,580,0,0,0,85,85,85)
;Outline("Press ENTER to proceed...",400,580,0,0,0,255,Rnd(130,230),0)
;cursor
If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect
DrawImage gCursor,MouseX()+10,MouseY()+9

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()

Wend
PlaySound sMenuGo
fed=1 : screen=25
End Function

;//////////////// NEW NIGHT PROCESS ///////////////////////////
Function NewNight()
 ;advance date
 gamWeek(slot)=gamWeek(slot)+1
 If gamWeek(slot)>4 Then gamMonth(slot)=gamMonth(slot)+1 : gamWeek(slot)=1
 If gamMonth(slot)>12 
  gamYear(slot)=gamYear(slot)+1 : gamMonth(slot)=1
  For char=1 To no_chars ;age characters
   If charFed(char)=<7 And (CharacterBusy(char)=0 Or char=gamChar(slot))
    charAge(char)=charAge(char)+1
   EndIf
  Next
  ResetSchedule(1)
 EndIf
 ;clock contracts
 If gamNewContract(slot)=0 Then gamContract(slot)=gamContract(slot)-1
 If gamContract(slot)<0 Then gamContract(slot)=0
 If charFed(gamChar(slot))=7 Then gamSalary(slot)=0 : gamContract(slot)=0
 If gamContract(slot)=0 Then gamClauseImage(slot)=1 : gamClausePerform(slot)=0 : gamClauseHealth(slot)=0 : gamClauseTrain(slot)=0
 ;reset old values
 ResetOldCostume(gamChar(slot))
 ResetOldValues(gamChar(slot))
 ;implement training
 If charInjured(gamChar(slot))>0 Then gamGym(slot)=1 : gamTraining(slot)=0
 rangeMin=1 : rangeMax=gamGym(slot)
 If gamTraining(slot)=6 Then rangeMin=0
 If charAge(gamChar(slot))=>optOldAge Or charInjured(gamChar(slot))>0 Then rangeMin=0 : rangeMax=0
 randy=0
 If gamTraining(slot)=6 Or charStr(gamChar(slot))=>85 Then randy=Rnd(0,1)
 If randy=0 And (gamTraining(slot)=1 Or gamTraining(slot)=6) Then charStr(gamChar(slot))=charStr(gamChar(slot))+Rnd(rangeMin,rangeMax)
 If gamTraining(slot)=6 Or charSkl(gamChar(slot))=>85 Then randy=Rnd(0,1)
 If randy=0 And (gamTraining(slot)=2 Or gamTraining(slot)=6) Then charSkl(gamChar(slot))=charSkl(gamChar(slot))+Rnd(rangeMin,rangeMax)
 If gamTraining(slot)=6 Or charAgl(gamChar(slot))=>85 Then randy=Rnd(0,1)
 If randy=0 And (gamTraining(slot)=3 Or gamTraining(slot)=6) Then charAgl(gamChar(slot))=charAgl(gamChar(slot))+Rnd(rangeMin,rangeMax)
 If gamTraining(slot)=6 Or charStam(gamChar(slot))=>85 Then randy=Rnd(0,1)
 If randy=0 And (gamTraining(slot)=4 Or gamTraining(slot)=6) Then charStam(gamChar(slot))=charStam(gamChar(slot))+Rnd(rangeMin,rangeMax)
 If gamTraining(slot)=6 Or charTough(gamChar(slot))=>85 Then randy=Rnd(0,1)
 If randy=0 And (gamTraining(slot)=5 Or gamTraining(slot)=6) Then charTough(gamChar(slot))=charTough(gamChar(slot))+Rnd(rangeMin,rangeMax)
 ;hollywood boost
 If charFed(gamChar(slot))=8 Then charPop(gamChar(slot))=charPop(gamChar(slot))+1
 ;UNIVERSAL WRESTLER DEVELOPMENTS
 For char=1 To no_chars
  ;reset old for CPUs
  If CharacterBusy(char)=0 Then ResetOldValues(char)
  ;health issues
  If CharacterBusy(char)=0 Or char=gamChar(slot) ;(only if in current world)
   charOldInjured(char)=charInjured(char)
   charInjured(char)=charInjured(char)-1
   If charInjured(char)<0 Then charInjured(char)=0
   If charInjured(char)=0 Then charHealth(char)=charHealth(char)+Rnd(40,120)
   ;If CharacterBusy(char)=0 Then charHealth(char)=charHealth(char)+Rnd(0,30) ;CPU boost
   If charHealth(char)>200 Then charHealth(char)=200
   If charInjured(char)>2 Then charHealth(char)=0
  EndIf
  If charFed(char)=9 Then charInjured(char)=0
  ;simulate match
  randy=Rnd(0,2)
  If randy=0 And charFed(char)=<7 And charHealth(char)>100 And charInjured(char)=0 And CharacterBusy(char)=0 And char<>gamOpponent(slot,GetDate())
   charHealth(char)=charHealth(char)-Rnd(0,200)
   randy=Rnd(0,1)
   If randy=0 
    charPop(char)=charPop(char)+Rnd(-1,1)
    If TitleHolder(char)=1 Then charPop(char)=charPop(char)+Rnd(0,1)
   EndIf
   If charAge(char)<optOldAge Then range=1 Else range=0
   randy=Rnd(0,2)
   If randy=0 Then charStr(char)=charStr(char)+Rnd(-1,range)
   randy=Rnd(0,2)
   If randy=0 Then charSkl(char)=charSkl(char)+Rnd(-1,range)
   randy=Rnd(0,2)
   If randy=0 Then charAgl(char)=charAgl(char)+Rnd(-1,range)
   randy=Rnd(0,2)
   If randy=0 Then charStam(char)=charStam(char)+Rnd(-1,range)
   randy=Rnd(0,2)
   If randy=0 Then charTough(char)=charTough(char)+Rnd(-1,range)
   randy=Rnd(0,1)
   If randy=0 Then charRep(char)=charRep(char)+Rnd(-1,1)
   randy=Rnd(0,charTough(char)) 
   If randy=<2 And fed<>charFed(gamChar(slot)) ;injury?
    charInjured(char)=Rnd(1,12) : charStr(char)=charStr(char)-Rnd(1,6)
    charSkl(char)=charSkl(char)-Rnd(1,6) : charAgl(char)=charAgl(char)-Rnd(1,6)
    charStam(char)=charStam(char)-Rnd(1,6) : charTough(char)=charTough(char)-Rnd(1,6)
   EndIf 
  EndIf
  ;check
  CheckStatLimits(char)
 Next
 ;FED DEVELOPMENTS
 For fed=1 To 9
  fedOldPop(fed)=fedPop(fed) 
  fedOldRep(fed)=fedRep(fed)
  ;stat fluctuations
  If fed=<6
   randy=Rnd(0,3)
   If randy=0 Then fedPop(fed)=fedPop(fed)+Rnd(-2,2)
   If randy=1 Then fedRep(fed)=fedRep(fed)+Rnd(-2,3) 
   randy=Rnd(0,2)
   If randy=0
    casher=Rnd(-20,50)
    casher=casher*50
    fedBank(fed)=fedBank(fed)+casher
   EndIf
  EndIf
  ;no champs in minors
  If fed=>7 Then fedChampWorld(fed)=0 : fedChampInter(fed)=0 : fedChampTag1(fed)=0 : fedChampTag2(fed)=0
  If charFed(fedChampWorld(fed))<>fed Then fedChampWorld(fed)=0
  If charFed(fedChampInter(fed))<>fed Then fedChampInter(fed)=0
  If charFed(fedChampTag1(fed))<>fed Then fedChampTag1(fed)=0
  If charFed(fedChampTag2(fed))<>fed Then fedChampTag2(fed)=0
  If fedBank(fed)<0 Then fedBank(fed)=0 
 Next
 ;proceed
 SaveChars()
 SaveProgress()
 screen=28
End Function

;---------- FIND MEETINGS ------------------------
Function FindMeetings()
 ;CONTRACT MEETINGS
 fed=0
 ;renewal
 If gamContract(slot)=0 And charFed(gamChar(slot))=<6 Then fed=charFed(gamChar(slot)) 
 ;job offers
 If fed=0
  dater=GetDate()-1
  If dater<1 Then dater=1
  If gamResult(slot,dater)=1 
   If gamContract(slot)>0 Then chance=gamContract(slot) Else chance=22-GetValue(gamChar(slot))
  Else 
   chance=50
  EndIf
  If chance<1 Then chance=1
  randy=Rnd(0,chance)
  If randy=0
   Repeat
    fed=Rnd(1,6) : satisfied=1
    randy=Rnd(0,1) ;popularity risks offer
    If randy=0 And charPop(gamChar(slot))<fedPop(fed)-10 Then satisfied=0
    randy=Rnd(0,1) ;reputation risks offer
    If randy=0 And charRep(gamChar(slot))<fedPop(fed)-20 Or charRep(gamChar(slot))>fedPop(fed)+20 Then satisfied=0
    randy=Rnd(0,1) ;past experience risks offer
    If randy=0 And gamExperience(slot,fed)=1 Then satisfied=0
    ;If fed=charFed(gamChar(slot)) Then satisfied=0
   Until satisfied=1
  EndIf
 EndIf
 ;go to meeting
 If fed>0 And fedBooker(fed)>0 Then ContractNegotiations()
 ;INTERNAL MEETINGS
 negTopic=0 : char=gamChar(slot) : fed=charFed(char)
 ;random
 If charInjured(char)>0 Then randy=Rnd(0,70) Else randy=Rnd(0,33)
 If randy=<1 Then negTopic=2+charHeel(char) ;change allegiance?
 If (randy=2 Or randy=3) And charFriend(char)=0 And gamSchedule(slot,GetDate())>0 And gamBank(slot)>0 
  negTopic=4 ;socialize?
 EndIf
 If (randy=4 Or randy=5) And gamRole(slot)=1 And charFriend(char)>0 And TitleHolder(char)=0 Then negTopic=9 ;form team? [booker]
 If (randy=4 Or randy=5) And gamRole(slot)=2 And TitleHolder(char)<3 Then negTopic=10  ;go solo? [booker]
 If (randy=6 Or randy=7) And gamRole(slot)=1 And charFriend(char)>0 And TitleHolder(char)=0 Then negTopic=11 ;form team? [wrestler]
 If (randy=6 Or randy=7) And gamRole(slot)=2 And TitleHolder(char)<3 Then negTopic=12 ;go solo? [wrestler]
 If randy=8 Or randy=9 Then negTopic=16+charHeel(char) ;one of us!
 If randy=10 And fedBank(fed)<1000000 And gamNewContract(slot)=0 Then negTopic=19 ;become redundant?
 If randy=11 And gamBank(slot)>0 And optRef=1 And gamSchedule(slot,GetDate())>0
  negTopic=20 ;bribe ref?
 EndIf
 If randy=12 And gamBank(slot)>0 And gamOpponent(slot,GetDate())=0 And gamSchedule(slot,GetDate())>0
  negTopic=21 ;bribe opponent?
 EndIf
 If randy=13 And charFriend(char)>0 And gamSchedule(slot,GetDate())>0 And gamOpponent(slot,GetDate())=0  
  negTopic=22 ;fall out with friend
 EndIf
 If randy=14 And gamBank(slot)>0 And gamSalary(slot)>50 And charManager(char)=0 And optManagers=1 
  negTopic=23 ;manager?
 EndIf
 If randy=15 And gamSchedule(slot,GetDate())>0 And gamOpponent(slot,GetDate())=0 And gamSalary(slot)>0  
  negTopic=24 ;hustler!
 EndIf
 If randy=16 And gamSchedule(slot,GetDate())>0 And charPop(char)=>50 And gamClauseImage(slot)=>1
  negTopic=26 ;advertise!
 EndIf
 If randy=17 And gamBank(slot)>0 Then negTopic=28 ;steroid push (booker)
 If randy=18 And gamBank(slot)>0 Then negTopic=29 ;steroid push (wrestler)
 If randy=19 And charPop(char)=>75 And charInjured(char)=0 Then negTopic=30 ;movie role
 If randy=20 And charEnemy(char)>0 And charHairStyle(char,1)=>2 And charHairStyle(charEnemy(char),1)=>2 And charInjured(char)=0
  negTopic=32 ;hair vs hair proposal
 EndIf
 If randy=21 And charEnemy(char)>0 And charInjured(char)=0 Then negTopic=33 ;loser leaves proposal
 If randy=22 And charEnemy(char)>0 Then negTopic=34 ;make up?
 If randy=23 And charFriend(char)>0 Then negTopic=35 ;marriage proposal!
 If randy=24 And charEnemy(char)>0 And gamRole(slot)=1 And gamSchedule(slot,GetDate())>0 And gamOpponent(slot,GetDate())=0 
  negTopic=36 ;forced team
 EndIf
 If randy=25 And char<>fedChampWorld(fed) And gamRole(slot)=1 And gamReigns(slot,fed)=0 And charPop(char)=>50
  dater=GetDate()-1
  If dater<1 Then dater=48
  If gamResult(slot,dater)=1 Then negTopic=39 ;want a push?
 EndIf
 If (randy=26 Or randy=27) And gamSchedule(slot,GetDate())>0 And gamOpponent(slot,GetDate())=0 And TitleHolder(char)=0 And charPop(char)<fedPop(fed) 
  negTopic=40 ;not used in show
 EndIf
 If randy=28 And gamSchedule(slot,GetDate())>0 And gamOpponent(slot,GetDate())=0 Then negTopic=42 ;power failure
 rando=Rnd(0,1)
 If rando=0 And randy=29 And gamSalary(slot)>100 Then negTopic=48 ;piracy cripples economy
 If randy=30 And charPop(char)=>50 And charRep(char)=>40 Then negTopic=46 ;opinion about fellow wrestler
 If randy=31 And charPop(char)=>50 And charRep(char)=>40 And fedSize(fed)=<50 Then negTopic=47 ;opinion about external wrestler
 If randy=32 And gamClauseImage(slot)>0 Then negTopic=49 ;costume proposal
 randy=Rnd(0,10)
 If randy=0 And charInjured(char)>0 Then negTopic=41 ;forced out of injury!
 If fed=>7 Then negTopic=0 ;block events in school
 ;piracy test!
 randy=Rnd(0,15)
 If randy=0 Then negTopic=Rnd(50,59) ;piracy test!
 ;urgent
 randy=Rnd(0,3)
 If randy=<1 And negTopic=0 And charHealth(char)<100 And gamContract(slot)>1 And gamSchedule(slot,GetDate())>0 And charInjured(char)=0 
  If randy=0 Or (randy=1 And gamBank(slot)=<0) Then negTopic=27 ;rest?
  If randy=1 And gamBank(slot)>0 Then negTopic=44 ;pain killers?
 EndIf
 If charInjured(char)=0 And gamSchedule(slot,GetDate())=3 Then negTopic=7 ;wanna pay tribute?
 If charInjured(char)=0 And gamSchedule(slot,GetDate())=4 Then negTopic=8 ;wanna pay charity?
 If gamContract(slot)=0 And fed=<6 Then negTopic=5 ;release
 randy=Rnd(0,4)
 If randy=0 And fed=8 Then negTopic=31 ;released from movie
 If fed=7 And gamBank(slot)=<0 Then negTopic=25 ;ran out of money
 If negTopic>0 And fedBooker(fed)>0 Then Meeting()
 ;proceed
 If screen<>3 And screen<>26 Then screen=17
End Function

;FIND ANGLES BASED ON MATCH RESULT
Function FindAngles()
 ;forecast
 dater=GetDate()+1
 If dater>48 Then dater=1
 If gamOpponent(slot,dater)=0 And gamAngle(slot,dater)=0 And gamMatch(slot,dater)=0 And fed=<6 
  ;----------------------------------------------------------------------------
  ;interference leads to feud
  If matchInvader>0 And pChar(1)=gamChar(slot) And matchOfficial=1 And pTeam(matchInvader)<>pTeam(1)
   If pChar(matchWinner)=gamChar(slot) Then randy=Rnd(0,6) Else randy=Rnd(0,3)
   If randy=2 Or randy=3 Then BecomeEnemies(gamChar(slot),pChar(matchInvader)) 
   If randy=3 Then gamOpponent(slot,dater)=pChar(matchInvader) : gamAngle(slot,dater)=2
  EndIf
  ;YOUR interference leads to feud
  If (pChar(1)<>gamChar(slot) Or matchOfficial=0) And pChar(matchWinner)=pChar(1)
   randy=Rnd(0,3)
   If randy=>2 Then BecomeEnemies(gamChar(slot),pChar(2)) 
   If randy=3 Then gamOpponent(slot,dater)=pChar(2) : gamAngle(slot,dater)=1
  EndIf
  ;annoyed at victory
  If pChar(matchWinner)=gamChar(slot) And matchTeams=<0
   randy=Rnd(0,5)
   If randy=0 Then BecomeEnemies(gamChar(slot),pChar(2))
   If randy=1 And pHealth(1)=<15 And pHealth(2)=<15 ;rematch
    BecomeEnemies(gamChar(slot),pChar(2))
    gamOpponent(slot,dater)=pChar(2) : gamAngle(slot,dater)=39 
   EndIf
   If (randy=2 Or charInjured(pChar(2))>0) And charFriend(pChar(2))>0 And charFriend(pChar(2))<>gamChar(slot)
    gamOpponent(slot,dater)=charFriend(pChar(2)) : gamAngle(slot,dater)=24 ;friend avenges
   EndIf
  EndIf
  ;title win leads to feud
  If oldChampWorld<>gamChar(slot) And fedChampWorld(fed)=gamChar(slot)
   randy=Rnd(0,2)
   If randy=<1 Then BecomeEnemies(gamChar(slot),oldChampWorld)
   If randy=1 Then gamOpponent(slot,dater)=oldChampWorld : gamAngle(slot,dater)=46
  EndIf
  ;title loss leads to rematch
  If oldChampWorld=gamChar(slot) And fedChampWorld(fed)<>gamChar(slot)
   randy=Rnd(0,2)
   If randy=<1 Then BecomeEnemies(gamChar(slot),fedChampWorld(fed))
   If randy=1 Then gamOpponent(slot,dater)=fedChampWorld(fed) : gamAngle(slot,dater)=45
  EndIf 
  ;blame the ref!
  If no_refs>0 And pChar(matchRef)=gamChar(slot) And matchWinner>0
   For cyc=1 To no_wrestlers
    randy=Rnd(0,3)
    If randy=>1 And matchWinner<>cyc Then BecomeEnemies(gamChar(slot),pChar(cyc)) 
    If randy=>2 And matchWinner<>cyc Then gamOpponent(slot,dater)=pChar(cyc) : gamAngle(slot,dater)=14
   Next
  EndIf 
  ;----------------------------------------------------------------------------
 EndIf ;if nothing planned
 ;positive intruder becomes friend
 If matchInvader<0 And pChar(matchWinner)=gamChar(slot) And charFriend(gamChar(slot))=0
  transChar=matchInvader-(matchInvader*2)
  charFriend(gamChar(slot))=pChar(transChar)
 EndIf
 ;blow-off current feud
 randy=Rnd(0,10)
 If (randy=0 And gamOpponent(slot,GetDate())=charEnemy(gamChar(slot))) Or (randy=<4 And gamVariable(slot)=6)
  charEnemy(gamChar(slot))=0
  charEnemy(gamOpponent(slot,GetDate()))=0
 EndIf
 ;#1 contender
 If matchPromo=33 And pChar(matchWinner)=gamChar(slot) And fedChampWorld(fed)<>gamChar(slot)
  gamOpponent(slot,dater)=fedChampWorld(fed) : gamMatch(slot,dater)=2
 EndIf
 If matchPromo=41 And pChar(matchWinner)=gamChar(slot) And fedChampInter(fed)<>gamChar(slot)
  gamOpponent(slot,dater)=fedChampInter(fed) : gamMatch(slot,dater)=2
 EndIf
End Function

;FIND RANDOM TRASH ANGLE
Function FindTrashTalk()
 date=GetDate()
 ;heated words
 If (gamOpponent(slot,date)=charEnemy(gamChar(slot)) Or gamChar(slot)=charEnemy(gamOpponent(slot,date))) And gamAngle(slot,date)=0 And fed=<6
  randy=Rnd(0,4)
  If randy=0 Then matchPromo=7
  If randy=1 Then matchPromo=8
  If randy=2 Then matchPromo=9
  If randy=3 Then matchPromo=37
  If randy=4 Then matchPromo=38
  If (matchRules=2 And matchPreset<>2 And matchPreset<>10) Or matchType=2 Or matchType=3 Then matchPromo=34
  If matchRules=0 Then matchPromo=35
  If arenaCage>0 Then matchPromo=36
 EndIf
 ;corrupt ref
 If no_refs>0 And pChar(no_wrestlers+1)=charEnemy(gamChar(slot)) Then matchPromo=15
 ;championship issues
 If matchPromo=0
  ;title shot
  If matchTeams=0 And gamOpponent(slot,date)=fedChampInter(fed) Then matchPromo=21
  If matchTeams=0 And gamOpponent(slot,date)=fedChampWorld(fed) Then matchPromo=20
  If matchTeams>0 And (gamOpponent(slot,date)=fedChampTag1(fed) Or gamOpponent(slot,date)=fedChampTag2(fed)) 
   matchPromo=22
  EndIf
  ;title defence
  If matchTeams=0 And gamChar(slot)=fedChampInter(fed) Then matchPromo=18
  If matchTeams=0 And gamChar(slot)=fedChampWorld(fed) Then matchPromo=17
  If matchTeams>0 And (gamChar(slot)=fedChampTag1(fed) Or gamChar(slot)=fedChampTag2(fed)) 
   matchPromo=19
  EndIf
 EndIf
 ;match summary
 If no_refs>0 And matchPromo=0 And matchPreset<>2 And matchPreset<>10 And matchPreset<>-2 And matchOfficial=1 
  matchPromo=16
 EndIf
 ;facing friend
 If gamOpponent(slot,date)=charFriend(gamChar(slot)) Or gamOpponent(slot,date)=charManager(gamChar(slot)) 
  If matchPromo=0 Then matchPromo=23
 EndIf
 ;#1 contender for World
 If gamRole(slot)=1 And pChar(no_wrestlers+1)=fedChampWorld(fed) And fedChampWorld(fed)<>gamChar(slot) And gamAngle(slot,date)=0 And matchTeams=0 And charPop(gamChar(slot))=>50
  matchPromo=33
 EndIf 
 ;#1 contender for Inter
 If gamRole(slot)=1 And pChar(no_wrestlers+1)=fedChampInter(fed) And TitleHolder(gamChar(slot))=0 And gamReigns(slot,fed)=0 And gamAngle(slot,date)=0 And matchTeams=0
  matchPromo=41
 EndIf   
 ;farewell
 If gamContract(slot)=1 And matchPromo=0 
  If charHeel(gamChar(slot))=1 Then matchPromo=42 Else matchPromo=13 
 EndIf
 ;welcome to fed
 If fed=<6 And gamExperience(slot,fed)=0
  If charHeel(gamOpponent(slot,date))=1 Then matchPromo=5 Else matchPromo=6
 EndIf
 ;special event
 If gamSchedule(slot,date)=3 Then matchPromo=10
 If gamSchedule(slot,date)=4 Then matchPromo=11
 If gamSchedule(slot,date)=>5 Then matchPromo=12
End Function

;////////////////////// 26. END CAREER /////////////////////////////
Function EndCareer()
Loader("Please Wait","Analysing career...")
;camera
cam=CreateCamera()
CameraViewport cam,0,0,GraphicsWidth(),GraphicsHeight()
camX#=0 : camY#=21 : camZ#=29
camXA#=10 : camYA#=180 : camZA#=0
PositionEntity cam,camX#,camY#,camZ#
RotateEntity cam,camXA#,camYA#,camZA#
CameraClsMode cam,0,1
light=CreateLight(1)
PositionEntity light,-20,10,30
LightColor light,150,150,150
AmbientLight 150,150,150
;construct model
pChar(1)=gamChar(slot) : pChar(2)=fedBooker(fed)
For cyc=1 To 2
 p(cyc)=LoadAnimMesh("model/bodies/body"+charModel(pChar(cyc),cyc)+".3ds");0
 Seq(302)=LoadAnimSeq(p(cyc),"model/sequences/movement.3ds") ;source
 If charInjured(pChar(cyc))>0 Or fed=9
  Seq(1)=ExtractAnimSeq(p(cyc),300,340,Seq(302)) ;hurt stance
 Else
  GetStance(cyc,1,charStance(pChar(cyc))) ;stance
 EndIf
 Animate p(cyc),1,0.1,Seq(1),0
 If cyc=1 Then PositionEntity p(cyc),17,-2,0 : RotateEntity p(cyc),0,50,0  
 If cyc=2 Then PositionEntity p(cyc),-17,-3,0 : RotateEntity p(cyc),0,-45,0  
 scaler#=charHeight(pChar(cyc))*0.002
 ScaleEntity p(cyc),0.3+scaler#,0.3+scaler#,0.3+scaler#
 EntityOrder p(cyc),8
 GetLimbs(cyc)
 ApplyCostume(cyc,pChar(cyc),cyc)
 GetAccessories(cyc,pChar(cyc),cyc) 
 For count=19 To no_weapLimbs
  HideEntity pLimb(cyc,count)
 Next
 EntityTexture pLimb(cyc,1),tHeel(charHeel(pChar(cyc))),0,5 
Next
PointEntity light,p(1)
;reset values
hiChar(0)=gamChar(slot)
char=gamChar(slot) : fed=charFed(char)
tempSuccess=0 : tempExperience=0 
tempWealth=0 : tempDignity=0
;calculate success
If gamMatches(slot)>0
 percy#=Float#(gamWins(slot))/Float#(gamMatches(slot))
 percy#=percy#*100
 hiSuccess(0)=Int(percy#)
Else
 hiSuccess(0)=0
EndIf
If hiSuccess(0)<0 Then hiSuccess(0)=0
;calculate experience
fedRate=0 : titleRate=0
hiExperience(0)=0
For count=1 To 6
 If gamExperience(slot,count)=1 Then hiExperience(0)=hiExperience(0)+5 : fedRate=fedRate+1
 If gamReigns(slot,count)=1 Then hiExperience(0)=hiExperience(0)+10 : titleRate=titleRate+1
Next
If gamReigns(slot,7)=1 Then hiExperience(0)=hiExperience(0)+10
;calculate wealth
percy#=Float#(gamBank(slot))/200000
percy#=percy#*100
hiWealth(0)=Int(percy#)
If hiWealth(0)<0 Then hiWealth(0)=0
If hiWealth(0)>100 Then hiWealth(0)=100
;calculate dignity
value=GetValue(char)-charInjured(char)
hiDignity(0)=(fedPop(fed)+value)/2
If fed=9 Then hiDignity(0)=0
;calculate total
hiTotal(0)=(hiSuccess(0)+hiExperience(0)+hiWealth(0)+hiDignity(0))/4
;FPS
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
PlaySound sCrowd(10)
keytim=0 : go=0 : gotim=-15 : foc=1
While go=0

	Cls
	Repeat
		elapsed=MilliSecs()-time
	Until elapsed

	;how many 'frames' have elapsed	
	ticks=elapsed/period
	
	;fractional remainder
	tween#=Float(elapsed Mod period)/Float(period)
	
For k=1 To ticks
	time=time+period
	If k=ticks Then CaptureWorld
	
    keytim=keytim-1
	If keytim<1 Then keytim=0
	
    gotim=gotim+1
	If gotim>20 
	 ;alter stats
	 If foc=1 And keytim=0
	  If tempSuccess<hiSuccess(0) Then tempSuccess=tempSuccess+1 : keytim=7
	  If tempSuccess>hiSuccess(0) Then tempSuccess=tempSuccess-1 : keytim=7
	  If tempSuccess=hiSuccess(0) And keytim=0 Then foc=foc+1 : keytim=20 : PlaySound sMenuSelect
	 EndIf
	 If foc=2 And keytim=0
	  If tempExperience<hiExperience(0) Then tempExperience=tempExperience+1 : PlaySound sMenuBrowse : keytim=7
	  If tempExperience>hiExperience(0) Then tempExperience=tempExperience-1 : PlaySound sMenuBrowse : keytim=7
	  If tempExperience=hiExperience(0) And keytim=0 Then foc=foc+1 : keytim=20 : PlaySound sMenuSelect
	 EndIf
	 If foc=3 And keytim=0
	  If tempWealth<hiWealth(0) Then tempWealth=tempWealth+1 : PlaySound sMenuBrowse : keytim=7
	  If tempWealth>hiWealth(0) Then tempWealth=tempWealth-1 : PlaySound sMenuBrowse : keytim=7
	  If tempWealth=hiWealth(0) And keytim=0 Then foc=foc+1 : keytim=20 : PlaySound sMenuSelect
	 EndIf
	 If foc=4 And keytim=0
	  If tempDignity<hiDignity(0) Then tempDignity=tempDignity+1 : PlaySound sMenuBrowse : keytim=7
	  If tempDignity>hiDignity(0) Then tempDignity=tempDignity-1 : PlaySound sMenuBrowse : keytim=7
	  If tempDignity=hiDignity(0) And keytim=0 Then foc=foc+1 : keytim=20 : PlaySound sMenuSelect
	 EndIf
	 If foc=5 And keytim=0
	  If tempTotal<hiTotal(0) Then tempTotal=tempTotal+1 : PlaySound sMenuBrowse : keytim=7
	  If tempTotal>hiTotal(0) Then tempTotal=tempTotal-1 : PlaySound sMenuBrowse : keytim=7
	  If tempTotal=hiTotal(0) And keytim=0 Then foc=foc+1 : keytim=30 : PlaySound sMenuSelect
	 EndIf
	 ;proceed
	 If KeyDown(keyProceed) Or JoyDown(1) Or MouseDown(1) Or KeyDown(keyEscape)
	  If foc=6 And keytim=0 
	   go=1 
	  Else 
	   If foc<6 Then keytim=keytim-8
	  EndIf
	 EndIf 
	EndIf
	
UpdateWorld
Next
TileImage gTile
RenderWorld 1;tween#

;DISPLAY
DrawImage gLogo2,400,75
DrawProfile(gamChar(slot),190,27)
;BREAKDOWN
;highlighter
If gotim>15
 Color 255,100,0
 If foc=1 Then Rect 322,205,118,20,0
 If foc=2 Then Rect 300,250,140,20,0
 If foc=3 Then Rect 332,295,108,20,0
 If foc=4 Then Rect 334,340,106,20,0
 If foc=5 Then Rect 346,423,95,24,0
EndIf
;categories
SetFont font2
OutlineStraight("Success:",326,215,80,40,0,255,180,0)
OutlineStraight("Experience:",305,260,80,40,0,255,180,0)
OutlineStraight("Wealth:",337,305,80,40,0,255,180,0)
OutlineStraight("Dignity:",337,350,80,40,0,255,180,0)
OutlineStraight("Total:",353,435,80,40,0,255,180,0)
;percentages
Outline(tempSuccess+"%",420,215,50,50,60,255,255,255)
Outline(tempExperience+"%",420,260,50,50,60,255,255,255)
Outline(tempWealth+"%",420,305,50,50,60,255,255,255)
Outline(tempDignity+"%",420,350,50,50,60,255,255,255)
Outline(tempTotal+"%",420,435,50,50,60,255,255,255)
;descriptions
SetFont font1
Outline("("+gamWins(slot)+" wins out of "+gamMatches(slot)+" matches)",400,232,20,20,50,130,130,250)
If gamReigns(slot,7)=1 Then affix$=", Tag success)" Else affix$=", no Tag success)"
Outline("("+fedRate+" promotions, "+titleRate+" championships"+affix$,400,277,20,20,50,130,130,250)
Outline("($"+GetFigure$(gamBank(slot))+" banked)",400,322,20,20,50,130,130,250)
Outline("(Final destination: "+fedPop(fed)+", Final value: "+GetValue(char)+")",400,367,20,20,50,130,130,250)
;underliner
Color 255,100,0
Line 270,400,530,400
Line 270,401,530,401
;inst
SetFont font1
Outline("ENTER/ESC=Proceed",400,580,0,0,0,85,85,85)
;cursor
If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect
DrawImage gCursor,MouseX()+10,MouseY()+9

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()

Wend
PlaySound sMenuGo
FreeEntity cam
FreeEntity light
FreeEntity p(1)
FreeEntity p(2)
RegisterHi()
;retire to Hollywood
If fed=<7 And fedSize(8)<55 Then Trade(gamChar(slot),fed,8)
oldScreen=26 : screen=27
End Function

;STACK HI SCORE
Function RegisterHi()
 ;find weakest entry
 lowest=0 : lowHi=100
 For count=1 To 10
  If hiTotal(count)<lowHi Then lowHi=hiTotal(count) : lowest=count
 Next
 ;replace with new
 If hiTotal(0)>hiTotal(lowest)
  hiChar(lowest)=hiChar(0)
  hiName$(lowest)=charName$(hiChar(0))
  hiSuccess(lowest)=hiSuccess(0)
  hiExperience(lowest)=hiExperience(0)
  hiWealth(lowest)=hiWealth(0)
  hiDignity(lowest)=hiDignity(0)
  hiTotal(lowest)=hiTotal(0)
  hiInductee=lowest
 EndIf
End Function

;////////////////////// 27. HALL OF FAME /////////////////////////////
Function HallOfFame()
;FPS
period=1000/FPS
time=MilliSecs()-period
PlaySound sCrowd(10)
;MAIN LOOP
keytim=0 : go=0 : gotim=0 : keytim=10 : page=5
While go=0

	Cls
	Repeat
		elapsed=MilliSecs()-time
	Until elapsed

	;how many 'frames' have elapsed	
	ticks=elapsed/period
	
	;fractional remainder
	tween#=Float(elapsed Mod period)/Float(period)
	
For k=1 To ticks
	time=time+period
	If k=ticks Then CaptureWorld
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
    gotim=gotim+1
	If gotim>20 
	 If KeyDown(keyEscape) Then go=-1
	 If KeyDown(keyProceed) Or JoyDown(1) Then go=1
	EndIf
	
	;browse categories
	If keytim=0
	 If KeyDown(203) Or JoyXDir()=-1 Or MouseDown(2) Then page=page-1 : keytim=8 : PlaySound sMenuBrowse
	 If KeyDown(205) Or JoyXDir()=1 Or MouseDown(1) Then page=page+1 : keytim=8 : PlaySound sMenuBrowse
	 ;reset
	 If KeyDown(29) And KeyDown(19)
	  PlaySound sTrash : keytim=10
	  For count=1 To 10
       hiChar(count)=0
       hiName$(count)=""
       hiSuccess(count)=0
 	   hiExperience(count)=0
 	   hiWealth(count)=0
 	   hiDignity(count)=0
 	   hiTotal(count)=0
	  Next
	 EndIf
	EndIf
	If page<1 Then page=5
	If page>5 Then page=1
	GetRankings(page)
	
UpdateWorld
Next
RenderWorld tween#

;DISPLAY
TileImage gTile
DrawImage gLogo2,400,65
;headers
SetFont font2
If page=1 Then Outline("Most Successful Careers",400,130,100,50,0,255,200,120)
If page=2 Then Outline("Most Experienced Careers",400,130,100,50,0,255,200,120)
If page=3 Then Outline("Wealthiest Careers",400,130,100,50,0,255,200,120)
If page=4 Then Outline("Most Dignified Careers",400,130,100,50,0,255,200,120)
If page=5 Then Outline("Hall of Fame",400,130,100,50,0,255,200,120)
;rankings
y=173
For count=1 To 10
 cyc=Rank(count)
 If hiChar(cyc)>0 
  If count=1 Then DrawImage charPhoto(hiChar(cyc)),205,y-35 Else DrawImageRect charPhoto(hiChar(cyc)),205,y+25,0,0,70,52
 EndIf
 SetFont font3
 If oldScreen=26 And cyc=hiInductee Then r=255 : g=Rnd(130,220) : b=0 Else r=255 : g=100 : b=0
 Outline(count+".",241,y+3,100,0,100,r,g,b)
 SetFont font0
 If hiChar(cyc)>0 Then OutlineStraight("Success: "+hiSuccess(cyc)+"%, Experience: "+hiExperience(cyc)+"%, Wealth: "+hiWealth(cyc)+"%, Dignity: "+hiDignity(cyc)+"%",260,y+14,0,0,0,120,120,120)
 SetFont font2
 If hiChar(cyc)>0 Then namer$=hiName$(cyc) Else namer$="-"
 If oldScreen=26 And cyc=hiInductee Then r=255 : g=Rnd(130,220) : b=0 Else r=245 : g=245 : b=255
 OutlineStraight(namer$,260,y,0,0,100,r,g,b)
 If page=1 Then value=hiSuccess(cyc)
 If page=2 Then value=hiExperience(cyc)
 If page=3 Then value=hiWealth(cyc)
 If page=4 Then value=hiDignity(cyc)
 If page=5 Then value=hiTotal(cyc)
 SetFont font3
 If oldScreen=26 And cyc=hiInductee Then r=255 : g=Rnd(130,220) : b=0 Else r=220 : g=150 : b=255
 If hiChar(cyc)>0 Then Outline(value+"%",555,y+3,100,50,100,r,g,b)
 y=y+40
Next
;inst
SetFont font1
Outline("LEFT/RIGHT=Browse categories, ENTER/ESC=Exit",400,580,0,0,0,85,85,85)
;cursor
DrawImage gCursor,MouseX()+10,MouseY()+9

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()

Wend
PlaySound sMenuGo
screen=16
If oldScreen=26 
 gamChar(slot)=0
 SaveProgress()
 SaveLegends()
 screen=8
EndIf
End Function

;GET LEGEND RANKINGS
Function GetRankings(category)
 For count=1 To 10
  Ranked(count)=0
 Next
 For finder=1 To 10
  hi=-1 : leader=0
  For count=1 To 10
   If Ranked(count)=0
    If category=1 And hiSuccess(count)>hi Then hi=hiSuccess(count) : leader=count
    If category=2 And hiExperience(count)>hi Then hi=hiExperience(count) : leader=count
    If category=3 And hiWealth(count)>hi Then hi=hiWealth(count) : leader=count
    If category=4 And hiDignity(count)>hi Then hi=hiDignity(count) : leader=count
    If category=5 And hiTotal(count)>hi Then hi=hiTotal(count) : leader=count
   EndIf
  Next
  Ranked(leader)=1 : Rank(finder)=leader
 Next
End Function

;////////////////////// 29. WORLD LEADERS /////////////////////////////
Function WorldLeaders()
;FPS
period=1000/FPS
time=MilliSecs()-period
;PlaySound sCrowd(10)
;MAIN LOOP
keytim=0 : go=0 : gotim=0 : keytim=10 : page=1 : fed=0
While go=0

	Cls
	Repeat
		elapsed=MilliSecs()-time
	Until elapsed

	;how many 'frames' have elapsed	
	ticks=elapsed/period
	
	;fractional remainder
	tween#=Float(elapsed Mod period)/Float(period)
	
For k=1 To ticks
	time=time+period
	If k=ticks Then CaptureWorld
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
    gotim=gotim+1
	If gotim>20 
	 If KeyDown(keyEscape) Or KeyDown(keyProceed) Or JoyDown(1) Then go=1
	EndIf
	
	;browse categories
	If keytim=0 And gotim>10
	 If MouseX()>325 And MouseX()<475 And MouseY()>30 And MouseY()<100
	  If MouseDown(2) Then fed=fed-1 : keytim=8 : PlaySound sMenuSelect
	  If MouseDown(1) Then fed=fed+1 : keytim=8 : PlaySound sMenuSelect
	 EndIf 
	 If KeyDown(203) Or JoyXDir()=-1 Or (MouseDown(2) And keytim=0) Then page=page-1 : keytim=8 : PlaySound sMenuBrowse
	 If KeyDown(205) Or JoyXDir()=1 Or (MouseDown(1) And keytim=0) Then page=page+1 : keytim=8 : PlaySound sMenuBrowse
	 If KeyDown(200) Or JoyYDir()=-1 Then fed=fed-1 : keytim=8 : PlaySound sMenuSelect
	 If KeyDown(208) Or JoyYDir()=1 Then fed=fed+1 : keytim=8 : PlaySound sMenuSelect
	EndIf
	If fed<0 Then fed=7
	If fed>7 Then fed=0
	If page<1 Then page=11
	If page>11 Then page=1
	GetLeaders(page)
	
UpdateWorld
Next
RenderWorld tween#

;DISPLAY
TileImage gTile
If fed>0 Then DrawImage gFed(fed),400,65 Else DrawImage gLogo2,400,65
;headers
SetFont font2
If page=1 Then Outline("Most Popular Wrestlers",400,130,100,50,0,255,200,120)
If page=2 Then Outline("Strongest Wrestlers",400,130,100,50,0,255,200,120)
If page=3 Then Outline("Most Skillful Wrestlers",400,130,100,50,0,255,200,120)
If page=4 Then Outline("Most Agile Wrestlers",400,130,100,50,0,255,200,120)
If page=5 Then Outline("Fittest Wrestlers",400,130,100,50,0,255,200,120)
If page=6 Then Outline("Toughest Wrestlers",400,130,100,50,0,255,200,120)
If page=7 Then Outline("Most Respectable Wrestlers",400,130,100,50,0,255,200,120)
If page=8 Then Outline("Least Respectable Wrestlers",400,130,100,50,0,255,200,120)
If page=9 Then Outline("Oldest Wrestlers",400,130,100,50,0,255,200,120)
If page=10 Then Outline("Youngest Wrestlers",400,130,100,50,0,255,200,120)
If page=11 Then Outline("Best Overall Wrestlers",400,130,100,50,0,255,200,120)
;rankings
y=173
For count=1 To 10
 char=Rank(count)
 If char>0 
  If count=1 Then DrawImage charPhoto(char),205,y-35 Else DrawImageRect charPhoto(char),205,y+25,0,0,70,52
 EndIf
 SetFont font3
 If char=gamChar(slot) Then r=255 : g=Rnd(130,220) : b=0 Else r=255 : g=100 : b=0
 Outline(count+".",241,y+3,100,0,100,r,g,b)
 SetFont font0
 If char>0 And fed=0 Then OutlineStraight(fedName$(charFed(char)),260,y+14,0,0,0,120,120,120)
 SetFont font2
 If char>0 Then namer$=charName$(char) Else namer$="-"
 If char=gamChar(slot) Then r=255 : g=Rnd(130,220) : b=0 Else r=245 : g=245 : b=255
 If fed>0 Then pusher=3 Else pusher=0
 OutlineStraight(namer$,260,y+pusher,0,0,100,r,g,b)
 If page=1 Then value=charPop(char) : affix$="%"
 If page=2 Then value=charStr(char) : affix$="%"
 If page=3 Then value=charSkl(char) : affix$="%"
 If page=4 Then value=charAgl(char) : affix$="%"
 If page=5 Then value=charStam(char) : affix$="%"
 If page=6 Then value=charTough(char) : affix$="%"
 If page=7 Then value=charRep(char) : affix$="%"
 If page=8 Then value=charRep(char) : affix$="%"
 If page=9 Then value=charAge(char) : affix$=" yrs"
 If page=10 Then value=charAge(char) : affix$=" yrs"
 If page=11 Then value=GetValue(char) : affix$="%" 
 SetFont font3
 If char=gamChar(slot) Then r=255 : g=Rnd(130,220) : b=0 Else r=220 : g=150 : b=255
 If char>0 Then Outline(value+affix$,555,y+3,100,50,100,r,g,b)
 y=y+40
Next
;inst
SetFont font1
Outline("UP/DOWN=Browse promotions, LEFT/RIGHT=Browse categories, ENTER/ESC=Exit",400,580,0,0,0,85,85,85)
;cursor
DrawImage gCursor,MouseX()+10,MouseY()+9

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()

Wend
PlaySound sMenuGo
fed=charFed(gamChar(slot))
screen=17
End Function

;GET RANKINGS
Function GetLeaders(category)
 For count=1 To no_chars
  charRanked(count)=0
 Next
 For finder=1 To 10
  hi=-1 : leader=0
  If category=8 Or category=10 Then hi=999
  If fed>0 Then range=fedSize(fed) Else range=no_chars
  For count=1 To range
   If fed>0 Then char=fedRoster(fed,count) Else char=count
   If charRanked(char)=0 And charFed(char)=<7
    If category=1 And charPop(char)>hi Then hi=charPop(char) : leader=char
    If category=2 And charStr(char)>hi Then hi=charStr(char) : leader=char
    If category=3 And charSkl(char)>hi Then hi=charSkl(char) : leader=char
    If category=4 And charAgl(char)>hi Then hi=charAgl(char) : leader=char
    If category=5 And charStam(char)>hi Then hi=charStam(char) : leader=char
    If category=6 And charTough(char)>hi Then hi=charTough(char) : leader=char
    If category=7 And charRep(char)>hi Then hi=charRep(char) : leader=char
    If category=8 And charRep(char)<hi Then hi=charRep(char) : leader=char
    If category=9 And charAge(char)>hi Then hi=charAge(char) : leader=char
    If category=10 And charAge(char)<hi Then hi=charAge(char) : leader=char
    If category=11 And GetValue(char)>hi Then hi=GetValue(char) : leader=char
   EndIf
  Next
  charRanked(leader)=1 : Rank(finder)=leader
 Next
End Function