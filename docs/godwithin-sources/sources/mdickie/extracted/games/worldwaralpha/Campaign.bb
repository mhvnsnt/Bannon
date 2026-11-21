;//////////////////////////////////////////////////////////////////////////////
;----------------------- WORLD WAR ALPHAS: CAMPAIGN MODE ----------------------
;//////////////////////////////////////////////////////////////////////////////

;//////////////////////////////////////////////////////////////////////////////
;----------------------------- 20. SLOT SELECT --------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function SlotSelect()
;frame rating
timer=CreateTimer(30)
;MAIN LOOP
foc=4 : oldfoc=foc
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
	 If KeyDown(28) Or ButtonPressed() Or MouseDown(1)
	  If foc=4 Then go=-1 Else go=1
	 EndIf
	EndIf
	
	;CONFIGURATION 
	If gotim>20 And keytim=0
	 ;highlight options
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=6
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=6
	 If foc<1 Then foc=4
	 If foc>4 Then foc=1
	 ;erase slot 
	 If KeyDown(14) Or KeyDown(211)
	  If foc=>1 And foc=<3
	   If gamControl(foc)>0 Then gamControl(foc)=0 : PlaySound sTrash : keytim=10
	  EndIf
	 EndIf 
	EndIf     
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 TileImage gTile
 DrawImage gLogo(1),rX#(240),rY#(240)
 DrawImage gMDickie,rX#(240),rY#(500)
 ;options
 SetFont font(1)
 x=620 : y=185
 For count=1 To 3
  namer$="START NEW GAME"
  If gamControl(count)>0 Then namer$=textMonth$(gamMonth(count))+" "+gamYear(count);"CONTINUE "+textControl$(gamControl(count))
  DrawOption(count,rX#(x),rY#(y),count+". "+namer$,"")
  y=y+55
 Next
 DrawOption(4,rX#(x),rY#(500),"<<< EXIT <<<","")
 ;version ID
 SetFont fontTimes(0) 
 Outline("Version 1."+version,rX#(240),rY#(240)+185,10,0,0,45,45,25)
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect  
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
FreeTimer timer
If go=1 Then PlaySound sMenuGo Else PlaySound sMenuBack 
If go=1 
 slot=foc
 If gamControl(slot)>0 Then LoadMap() : LoadChars() : screen=22
 If gamControl(slot)=0 Then mapStage=0 : screen=21
EndIf
If go=-1 Then screen=1
End Function

;//////////////////////////////////////////////////////////////////////////////
;----------------------------- 21. SLOT SETUP ---------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function SlotSetup()
;default settings
gamControl(slot)=1 
gamFormat(slot)=0
optStory(slot)=2
optBarbarians(slot)=1 
optRegenerate(slot)=1 
;frame rating
timer=CreateTimer(30)
;MAIN LOOP
foc=6 : oldfoc=foc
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
	 If KeyDown(28) Or ButtonPressed() Or MouseDown(1)
	  If foc=6 Then go=1
	  If foc=7 Then go=-1
	 EndIf
	EndIf
	
	;CONFIGURATION 
	If gotim>20 And keytim=0
	 ;highlight options
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=6
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=6
	 If foc<1 Then foc=7
	 If foc>7 Then foc=1
	 ;browse left
	 If KeyDown(203) Or JoyXDir()=-1 Or MouseDown(2)
	  If foc=1 Then gamControl(slot)=gamControl(slot)-1 : PlaySound sMenuBrowse : keytim=6
	  If foc=2 Then gamFormat(slot)=gamFormat(slot)-1 : PlaySound sMenuBrowse : keytim=6  
	  If foc=3 Then optStory(slot)=optStory(slot)-1 : PlaySound sMenuBrowse : keytim=6
	  If foc=4 Then optBarbarians(slot)=optBarbarians(slot)-1 : PlaySound sMenuBrowse : keytim=6
	  If foc=5 Then optRegenerate(slot)=optRegenerate(slot)-1 : PlaySound sMenuBrowse : keytim=6
	 EndIf
	 ;browse right
	 If KeyDown(205) Or JoyXDir()=1 Or MouseDown(1)
	  If foc=1 Then gamControl(slot)=gamControl(slot)+1 : PlaySound sMenuBrowse : keytim=6
	  If foc=2 Then gamFormat(slot)=gamFormat(slot)+1 : PlaySound sMenuBrowse : keytim=6  
	  If foc=3 Then optStory(slot)=optStory(slot)+1 : PlaySound sMenuBrowse : keytim=6
	  If foc=4 Then optBarbarians(slot)=optBarbarians(slot)+1 : PlaySound sMenuBrowse : keytim=6 
	  If foc=5 Then optRegenerate(slot)=optRegenerate(slot)+1 : PlaySound sMenuBrowse : keytim=6
	 EndIf 
	EndIf  
	;limits   
	If gamControl(slot)<1 Then gamControl(slot)=3
	If gamControl(slot)>3 Then gamControl(slot)=1 
	If gamFormat(slot)<0 Then gamFormat(slot)=1
	If gamFormat(slot)>1 Then gamFormat(slot)=0
	If optStory(slot)<0 Then optStory(slot)=0
	If optStory(slot)>2 Then optStory(slot)=2
	If optBarbarians(slot)<0 Then optBarbarians(slot)=1
	If optBarbarians(slot)>1 Then optBarbarians(slot)=0
	If optRegenerate(slot)<0 Then optRegenerate(slot)=1
	If optRegenerate(slot)>1 Then optRegenerate(slot)=0     
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 TileImage gTile
 DrawImage gLogo(1),rX#(240),rY#(240)
 DrawImage gMDickie,rX#(240),rY#(500)
 ;options
 SetFont font(1)
 x=620 : y=160
 DrawOption(1,rX#(x),rY#(y),"Control",textControl$(gamControl(slot)))
 DrawOption(2,rX#(x),rY#(y+45),"Format",textFormat$(gamFormat(slot)))
 DrawOption(3,rX#(x),rY#(y+100),"Narrative",textStory$(optStory(slot)))
 DrawOption(4,rX#(x),rY#(y+145),"Barbarians",textOnOff$(optBarbarians(slot)))
 DrawOption(5,rX#(x),rY#(y+190),"Reinforcements",textOnOff$(optRegenerate(slot)))
 DrawOption(6,rX#(x),rY#(475),">>> START GAME >>>","")
 DrawOption(7,rX#(x),rY#(520),"<<< BACK <<<","")
 ;version ID
 SetFont fontTimes(0) 
 Outline("Version 1."+version,rX#(240),rY#(240)+185,10,0,0,45,45,25)
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect  
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
FreeTimer timer
If go=1 Then PlaySound sMenuGo Else PlaySound sMenuBack 
If go=1 
 GenerateGame()
 SaveProgress()
 SaveMap()
 SaveChars()
 screen=22
EndIf
If go=-1 Then gamControl(slot)=0 : screen=20
End Function

;//////////////////////////////////////////////////////////////////////////////
;----------------------------- 22. NAVIGATION ---------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function Navigation()
;establish control
no_teams=2
For team=1 To optPlayLim
 teamControl(team)=0
Next
If gamControl(slot)=>1 And gamControl(slot)=<2 
 If gamFormat(slot)=0 Then teamControl(1)=1 : teamControl(2)=0
 If gamFormat(slot)=1 Then teamControl(1)=0 : teamControl(2)=1
EndIf
If gamControl(slot)=3 Then teamControl(1)=1 : teamControl(2)=1
;reset map status
mapLimit=optSize/2
mapSource=0 : mapTarget=0
cpuFoc=0 : cpuProceed=0
cpuSource=0 : cpuTarget=0
cpuConsiderTim=10 : cpuDecideTim=Rnd(50,250)
;assess role of barbarians
mapUnit(5)=8 : mapUnit(21)=8
If optBarbarians(slot)=0 Then mapUnit(5)=9 : mapUnit(21)=9
;frame rating
timer=CreateTimer(60)
;MAIN LOOP
go=0 : gotim=0 : keytim=20
While go=0

 Cls
 frames=WaitTimer(timer)
 For framer=1 To frames
	
	;timers
	gotim=gotim+1
	keytim=keytim-1
	If keytim<1 Then keytim=0 
	
	;ARTIFICIAL INTELLIGENCE
	cpuProceed=0
	If mapStage=>0 And teamControl(mapTurn)=0
	 ;timers
	 cpuConsiderTim=cpuConsiderTim-1
	 If cpuConsiderTim<1 Then cpuConsiderTim=0 
	 cpuDecideTim=cpuDecideTim-1
	 If cpuDecideTim<1 Then cpuDecideTim=0 
	 ;plot move
	 If cpuSource=0 Or cpuTarget=0
	  Repeat
	   satisfied=1
	   area=Rnd(1,21) : route=Rnd(1,8)
	   If mapRoute(area,route)=0 Or mapConquest(area)<>mapTurn Then satisfied=0
	   If mapConquest(mapRoute(area,route))<>mapTurn
	    randy=Rnd(0,10)
	    If randy=<6 And mapSize(mapRoute(area,route))>mapSize(area)/2 And AreaIsolated(area,mapRoute(area,route))=0 Then satisfied=0
	    If randy=<9 And mapSize(mapRoute(area,route))>mapSize(area) Then satisfied=0 
	   EndIf
	   If mapConquest(mapRoute(area,route))=mapTurn
	    randy=Rnd(0,10)
	    If randy=<3 Then satisfied=0
	    If randy=<6 And mapSize(mapRoute(area,route))>mapSize(area)/2 Then satisfied=0
	    If randy=<9 And mapSize(mapRoute(area,route))>mapSize(area) Then satisfied=0 
	    If randy=<9 And AreaIsolated(mapRoute(area,route),0)=1 Then satisfied=0
	    If randy=<9 And mapSize(mapRoute(area,route))+(mapSize(area)/2)>mapLimit Then satisfied=0 
	    If mapSize(area)=<1 Or mapSize(mapRoute(area,route))=>mapLimit Then satisfied=0 
	   EndIf
	   If mapSize(area)=0 Then satisfied=0 
	  Until satisfied=1
	  cpuSource=area
	  cpuTarget=mapRoute(area,route)
	 EndIf
	 ;ponder the source source
	 If mapStage=0
	  If cpuConsiderTim=0
	   Repeat
	    cpuFoc=Rnd(1,21)
	   Until mapConquest(cpuFoc)=mapTurn
	   cpuConsiderTim=Rnd(5,45)
	  EndIf
	  If CountAreas(mapTurn)=<1 And cpuDecideTim>50 Then cpuDecideTim=50 
	  If cpuDecideTim<20 Then cpuFoc=cpuSource
	  If cpuDecideTim=0 Then cpuProceed=1 : cpuDecideTim=Rnd(50,250)
	 EndIf
	 ;ponder the target
	 If mapStage=1
	  If cpuConsiderTim=0
	   Repeat
	    cpuFoc=Rnd(1,21)
	   Until AreaConnected(mapSource,cpuFoc)
	   cpuConsiderTim=Rnd(5,30)
	  EndIf
	  If CountRoutes(mapSource)=<1 And cpuDecideTim>50 Then cpuDecideTim=50  
	  If cpuDecideTim<20 Then cpuFoc=cpuTarget
	  If cpuDecideTim=0 Then cpuProceed=1
	 EndIf 
	 ;honour agenda
	 If foc<>22 Or MouseX()<rX#(400)-90 Or MouseX()>rX#(400)+90 Or MouseY()<rY#(550)-21 Or MouseY()>rY#(550)+21
	  foc=cpuFoc
	 EndIf
	EndIf
	
	;MANUAL SELECTIONS
	If gotim>20 And mapStage=<1 
	 ;save/continue
	 If mapStage=-1
	  If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=6
	  If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=6 
	  If foc<1 Then foc=2
	  If foc>2 Then foc=1
	  If KeyDown(1) Then go=-1
	  If KeyDown(28) Or ButtonPressed() Or MouseDown(1)
	   If foc=1 Then mapStage=0 : gotim=0 : PlaySound sMenuGo
	   If foc=2 Then go=-1
	  EndIf
	 EndIf
	 ;selecting
	 If mapStage=0 And keytim=0
	  If KeyDown(1) Then go=-1
	  If (KeyDown(28) Or ButtonPressed() Or MouseDown(1)) And foc=22 Then go=-1
	  If ((KeyDown(28) Or ButtonPressed() Or MouseDown(1)) And teamControl(mapTurn)>0) Or cpuProceed=1
	   If foc=>1 And foc=<21
	    If mapConquest(foc)=mapTurn And mapSize(foc)>0
	     PlaySound sMenuBrowse : keytim=20
	     mapSource=foc : mapStage=1
	    Else
	     PlaySound sVoid : keytim=20
	    EndIf
	   EndIf
	  EndIf
	 EndIf
	 ;targeting
	 If mapStage=1 And keytim=0
	  If KeyDown(1) And teamControl(mapTurn)>0 Then mapSource=0 : mapStage=0 : PlaySound sMenuBack : keytim=20
	  If ((KeyDown(28) Or ButtonPressed() Or MouseDown(1)) And teamControl(mapTurn)>0) Or cpuProceed=1
	   If foc=mapSource Or foc=0 Then mapSource=0 : mapStage=0 : PlaySound sMenuBack : keytim=20                                                                                                                                       
	   If foc>0 And mapSource>0 And foc<>mapSource
	    If mapConquest(foc)<>mapTurn
	     PlaySound sMenuBrowse : PlaySound sMarch : keytim=3
	     mapTarget=foc : mapStage=2 : gotim=0
	     mapTempX#=mapSourceX# : mapTempY#=mapSourceY#
	     GetMarchSpeeds(30)
	     mapArmy=GetArmy(mapSource,mapTarget)
	    EndIf
	    If mapConquest(foc)=mapTurn 
	     If mapSize(mapSource)>1 And mapSize(foc)<mapLimit
	      PlaySound sMenuBrowse : PlaySound sMarch : keytim=10 
	      mapTarget=foc : mapStage=3 : gotim=0
	      mapFortify=mapSize(mapSource)/2
	      If AreaIsolated(mapSource,0) Then mapFortify=mapSize(mapSource)-1
	      If mapSize(mapTarget)+mapFortify>mapLimit Then mapFortify=mapLimit-mapSize(mapTarget)
	      mapFortTarget=mapSize(mapTarget)+mapFortify
	     Else
	      PlaySound sVoid : keytim=20
	     EndIf
	    EndIf
	   EndIf
	  EndIf
	 EndIf
	EndIf
	;march on target
	If mapStage=2
	 If keytim=0
	  If mapTempX#>mapTargetX# Then mapTempX#=mapTempX#-mapMarchX#
      If mapTempX#<mapTargetX# Then mapTempX#=mapTempX#+mapMarchX#
      If mapTempY#>mapTargetY# Then mapTempY#=mapTempY#-mapMarchY#
      If mapTempY#<mapTargetY# Then mapTempY#=mapTempY#+mapMarchY#
      keytim=3
     EndIf
	 If gotim>80 Then go=1
	EndIf
	;execute fortification
	If mapStage=3
	 If mapSize(mapTarget)=>mapFortTarget And keytim=0
	  PlaySound sMenuGo : keytim=20
      EndTurn()
	 EndIf
	 If mapSize(mapTarget)<mapFortTarget And keytim=0
	  char=mapRoster(mapSource,Rnd(1,mapSize(mapSource)))
	  TradeCharacter(char,mapSource,mapTarget)
	  keytim=(mapLimit-(mapFortTarget-mapSize(mapTarget)))/2
	  If mapSize(mapTarget)=>mapFortTarget Then keytim=10
	 EndIf
	EndIf
	;force end of turn
	If mapStage=>0 And CountPopulation(mapTurn)=0 Then EndTurn() 
	
	;SEGMENT SELECTION
	;clock directions
	cUp(0)=0 : cDown(0)=0 : cLeft(0)=0 : cRight(0)=0
	If KeyDown(200) Or JoyYDir()=-1 Then cUp(0)=1
	If KeyDown(208) Or JoyYDir()=1 Then cDown(0)=1
	If KeyDown(203) Or JoyXDir()=-1 Then cLeft(0)=1
	If KeyDown(205) Or JoyXDir()=1 Then cRight(0)=1 
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 ;map base
 TileImage gSea
 x=400 : y=325
 DrawImage gMap,rX#(x),rY#(y)
 ;timeline
 report=mapStage
 If report<0 Then report=0
 If mapStage=0 And foc=>1 And foc=<21 And mapSize(foc)=<0 Then report=80
 If mapStage=1 And mapSize(mapSource)=<1 Then report=81
 If mapStage=1 And foc>0 And mapSize(foc)=>mapLimit And mapConquest(foc)=mapTurn Then report=82
 DrawTimeline(60,50,report)
 ;mouse hotspots
 If mapStage=>0 And mapStage=<1 And teamControl(mapTurn)>0
  foc=0;MapRequest(mapSource)
  For area=1 To 21
   If MouseX()>(rX#(x)+mapX(area))-(mapWidth(area)/3) And MouseX()<(rX#(x)+mapX(area))+(mapWidth(area)/3) And MouseY()>(rY#(y)+mapY(area))-(mapHeight(area)/3) And MouseY()<(rY#(y)+mapY(area))+(mapHeight(area)/3)
    If mapStage=0 And mapConquest(area)=mapTurn Then foc=area
    If mapStage=1 And AreaConnected(mapSource,area) Then foc=area
   EndIf
  Next
 EndIf
 ;segments
 If mapStage=<1
  mapSourceX#=0 : mapSourceY#=0
  mapTargetX#=0 : mapTargetY#=0
 EndIf
 For area=1 To 21
  DrawImage gArea(area,mapConquest(area),2),rX#(x)+mapX(area),rY#(y)+mapY(area)
  If area=mapSource
   DrawImage gArea(area,mapConquest(area),1),rX#(x)+mapX(area),rY#(y)+mapY(area)
   mapSourceX#=rX#(x)+mapX(area) : mapSourceY#=rY#(y)+mapY(area)
  EndIf
  If mapStage=>0 And foc=area And foc<>mapSource
   DrawImage gArea(area,mapConquest(area),1),rX#(x)+mapX(area),rY#(y)+mapY(area)
   mapTargetX#=rX#(x)+mapX(area) : mapTargetY#=rY#(y)+mapY(area)
  EndIf
 Next
 ;plot movement lines
 If mapStage=2 Then mapSourceX#=mapTempX# : mapSourceY#=mapTempY#
 If mapSourceX#<>0 And mapSourceY#<>0 And mapTargetX#<>0 And mapTargetY#<>0
  DrawLine(mapSourceX#,mapSourceY#,mapTargetX#,mapTargetY#,250,Rnd(180,220),100)
 EndIf
 ;population figures
 For area=1 To 21
  SetFont font(1)
  If mapConquest(area)=1 Then r=115 : g=230 : b=45
  If mapConquest(area)=2 Then r=250 : g=75 : b=50
  If mapStage>0 And ((area=mapSource And mapStage<>2) Or area=foc)
   SetFont font(2)
   r=250 : g=Rnd(180,220) : b=100
  EndIf
  If mapStage=0 And gotim<50 And mapReceive(area)>0 Then SetFont font(2)
  If mapStage=2 And area=mapSource
   Outline(mapSize(area)-mapArmy,rX#(x)+mapX(area),rY#(y)+mapY(area),0,0,0,r,g,b)
  Else
   Outline(mapSize(area),rX#(x)+mapX(area),rY#(y)+mapY(area),0,0,0,r,g,b)
  EndIf
 Next
 ;marching army
 If mapStage=2
  SetFont font(2)
  Outline(mapArmy,mapTempX#,mapTempY#,0,0,0,250,Rnd(180,220),100)
 EndIf
 ;save prompt
 If mapStage=0 Then listing=22 Else listing=-2
 DrawOption(listing,rX#(400),rY#(550),"<<< SAVE & EXIT <<<","")
 If mapStage=-1
  TileImage gBlackout
  DrawOption(1,rX#(400),rY#(275),">>> CONTINUE >>>","")
  DrawOption(2,rX#(400),rY#(325),"<<< SAVE & EXIT <<<","")
 EndIf
 ;diagnostic
 If KeyDown(56) And foc=>1 And foc=<21
  SetFont font(1) : y=300
  For count=1 To mapSize(foc)
   char=mapRoster(foc,count)
   OutlineStraight(count+". "+unitModel$(charType(char))+" ("+charDead(char)+")",50,y,0,0,0,250,250,250)
   y=y+15
  Next
 EndIf
 ;cursor
 If foc<>oldfoc 
  If foc>0 Then PlaySound sMenuSelect 
  oldfoc=foc
 EndIf  
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
FreeTimer timer 
If go=-1 Then PlaySound sMenuBack Else PlaySound sMenuGo
If go=1
 GenerateBattle() 
 game=1 : screen=50
EndIf
If go=-1
 For area=1 To 21
  mapReceive(area)=0
 Next
 SaveProgress()
 SaveMap()
 SaveChars() 
 screen=20
EndIf
End Function

;////////////////////////////////////////////////////////////////
;---------------------- RELATED FUNCTIONS -----------------------
;////////////////////////////////////////////////////////////////

;DRAW TIMELINE
Function DrawTimeline(x,y,report)
 ;logo
 DrawImage gLogo(3),rX#(x),rY#(y)
 ;date
 SetFont fontTimes(1)
 Outline(textMonth$(gamMonth(slot)),rX#(x)+102,rY#(y)-13,0,0,0,250,225,130)
 If GraphicsWidth()=>800 Then SetFont fontTimes(3)
 Outline(gamYear(slot),rX#(x)+102,rY#(y)+10,0,0,0,250,225,130)
 ;messages
 SetFont fontTimes(1)
 If GraphicsWidth()<800 Then SetFont fontTimes(0)
 ;source selection
 If report=0 
  If mapTurn=1 Then OutlineStraight("The Ancients contemplate their next move...",rX#(x)+160,rY#(y),0,0,0,200,250,200)
  If mapTurn=2 Then OutlineStraight("The Invaders contemplate their next move...",rX#(x)+160,rY#(y),0,0,0,250,200,200)
 EndIf
 ;target selection
 If report=1 
  affix$=""
  If GetArmy(mapSource,foc)>0 Then affix$=" ("+GetArmy(mapSource,foc)+" men to spare)"
  If mapTurn=1 Then OutlineStraight("The Ancients hatch a plan in "+mapName$(mapSource)+""+affix$+"...",rX#(x)+160,rY#(y),0,0,0,200,250,200)
  If mapTurn=2 Then OutlineStraight("The Invaders hatch a plan in "+mapName$(mapSource)+""+affix$+"...",rX#(x)+160,rY#(y),0,0,0,250,200,200)
 EndIf
 ;attacking
 If report=2 
  If mapTurn=1 Then OutlineStraight(mapArmy+" warriors advance on "+mapName$(mapTarget)+"...",rX#(x)+160,rY#(y),0,0,0,200,250,200)
  If mapTurn=2 Then OutlineStraight(mapArmy+" soldiers advance on "+mapName$(mapTarget)+"...",rX#(x)+160,rY#(y),0,0,0,250,200,200)
 EndIf
 ;fortifying
 If report=3 
  If mapTurn=1 Then OutlineStraight(mapFortify+" warriors fortify "+mapName$(mapTarget)+"...",rX#(x)+160,rY#(y),0,0,0,200,250,200)
  If mapTurn=2 Then OutlineStraight(mapFortify+" soldiers fortify "+mapName$(mapTarget)+"...",rX#(x)+160,rY#(y),0,0,0,250,200,200)
 EndIf
 ;battle intro
 If report=10 
  If mapTurn=1 Then OutlineStraight(teamMen(1)+" warriors advance on "+mapName$(mapTarget)+"...",rX#(x)+160,rY#(y),0,0,0,250,240,230)
  If mapTurn=2 Then OutlineStraight(teamMen(2)+" soldiers advance on "+mapName$(mapTarget)+"...",rX#(x)+160,rY#(y),0,0,0,250,240,230)
 EndIf
 ;running commentary
 If report=11 
  If mapTurn=1 Then OutlineStraight(teamMen(1)+" warriors wage war against "+teamMen(2)+" soldiers...",rX#(x)+160,rY#(y),0,0,0,250,240,230)
  If mapTurn=2 Then OutlineStraight(teamMen(2)+" soldiers wage war against "+teamMen(1)+" warriors...",rX#(x)+160,rY#(y),0,0,0,250,240,230)
 EndIf
 ;ancient victories
 If report=12 And battleWinner=1 
  If mapTurn=1 And teamMen(2)=0 Then OutlineStraight(teamMen(1)+" warriors seize "+mapName$(mapTarget)+"!",rX#(x)+160,rY#(y),0,0,0,250,240,230)
  If mapTurn=2 And teamMen(2)=0 Then OutlineStraight(teamMen(1)+" warriors defend "+mapName$(mapTarget)+"!",rX#(x)+160,rY#(y),0,0,0,250,240,230)
  If teamMen(2)>0 Then OutlineStraight(teamMen(2)+" soldiers retreat to "+mapName$(teamRetreat(2))+"!",rX#(x)+160,rY#(y),0,0,0,250,240,230)
 EndIf
 ;military victories
 If report=12 And battleWinner=2
  If mapTurn=1 And teamMen(1)=0 Then OutlineStraight(teamMen(2)+" soldiers defend "+mapName$(mapTarget)+"!",rX#(x)+160,rY#(y),0,0,0,250,240,230)
  If mapTurn=2 And teamMen(1)=0 Then OutlineStraight(teamMen(2)+" soldiers seize "+mapName$(mapTarget)+"!",rX#(x)+160,rY#(y),0,0,0,250,240,230)
  If teamMen(1)>0 Then OutlineStraight(teamMen(1)+" warriors retreat to "+mapName$(teamRetreat(1))+"!",rX#(x)+160,rY#(y),0,0,0,250,240,230)
 EndIf
 ;solo deatmatch commentary
 If no_teams=<1
  If report=20 Then OutlineStraight(teamMen(0)+" men remaining...",rX#(x)+160,rY#(y),0,0,0,250,240,230)
  If report=21 Then OutlineStraight("PLAYER "+battleWinner+" WINS!!!",rX#(x)+160,rY#(y),0,0,0,250,240,230)
 EndIf
 ;team deatmatch commentary
 If no_teams>1 
  If report=20
   namer$=""
   For team=1 To no_teams
    unit$=unitPlural$(teamUnits(team))
    If teamUnits(team)=20 Then unit$="Ancients"
    If teamUnits(team)=21 Then unit$="Military" 
    namer$=namer$+teamMen(team)+" "+unit$
    If team<no_teams Then namer$=namer$+" Vs "
    If team=no_teams Then namer$=namer$+"..."
   Next
   OutlineStraight(namer$,rX#(x)+160,rY#(y),0,0,0,250,240,230)
  EndIf
  If report=21 
   unit$=unitPlural$(teamUnits(battleWinner))
   If teamUnits(battleWinner)=20 Then unit$="Ancients"
   If teamUnits(battleWinner)=21 Then unit$="Military"
   OutlineStraight("THE "+Upper$(unit$)+" WIN!!!",rX#(x)+160,rY#(y),0,0,0,250,240,230)
  EndIf
 EndIf
 ;storyline speculation
 If report=30 Then OutlineStraight("Confusion arises in "+mapName$(mapSource)+"...",rX#(x)+160,rY#(y),0,0,0,250,240,230)
 ;warnings
 If report=80 Then OutlineStraight(mapName$(foc)+" isn't being occupied!",rX#(x)+160,rY#(y),0,0,0,250,240,230)
 If report=81 Then OutlineStraight(mapName$(mapSource)+" is too small to fortify!",rX#(x)+160,rY#(y),0,0,0,250,240,230)
 If report=82 Then OutlineStraight(mapName$(foc)+" is too full to fortify!",rX#(x)+160,rY#(y),0,0,0,250,240,230)
 ;paused
 If report=99 Then OutlineStraight("PAUSED (Press 'P' to resume play)",rX#(x)+160,rY#(y),0,0,0,250,240,230)
End Function

;MAP REQUEST
Function MapRequest(area)
 ;standard directions
 value=0
 If cUp(0)=1 Then value=mapRoute(area,1) ;north
 If cRight(0)=1 Then value=mapRoute(area,3) ;east
 If cDown(0)=1 Then value=mapRoute(area,5) ;south
 If cLeft(0)=1 Then value=mapRoute(area,7) ;west
 ;diagonals
 If cUp(0)=1 And cRight(0)=1 Then value=mapRoute(area,2) ;north east
 If cDown(0)=1 And cRight(0)=1 Then value=mapRoute(area,4) ;south east
 If cDown(0)=1 And cLeft(0)=1 Then value=mapRoute(area,6) ;south west
 If cUp(0)=1 And cLeft(0)=1 Then value=mapRoute(area,8) ;north west
 ;stay put if nothing else
 If value=0 Then value=area
 Return value
End Function

;CALCULATE SMOOTH MARCHING SPEEDS
Function GetMarchSpeeds(factor)
 ;calculate differences & identify leader
 diffX#=GetDiff#(mapSourceX#,mapTargetX#)
 lead#=diffX# : coord=1
 diffY#=GetDiff#(mapSourceY#,mapTargetY#) 
 If diffY#>lead# Then lead#=diffY# : coord=2
 ;make anchor speed from leading difference
 anchor#=lead#/factor
 ;calculate respective speeds
 If coord=1 Then mapMarchX#=anchor# Else mapMarchX#=anchor#*(diffX#/lead#)
 If coord=2 Then mapMarchY#=anchor# Else mapMarchY#=anchor#*(diffY#/lead#)
End Function

;COUNT COLLECTIVE POPULATION
Function CountPopulation(team)
 value=0
 For area=1 To 21
  If mapConquest(area)=team Then value=value+mapSize(area)
 Next
 Return value
End Function

;COUNT UNIT TYPES IN AREA
Function AreaUnits(area,unit)
 value=0
 For count=1 To mapSize(area)
  If charType(mapRoster(area,count))=unit Then value=value+1
 Next
 Return value
End Function

;COUNT AREAS
Function CountAreas(team)
 value=0
 For area=1 To 21
  If mapConquest(area)=team Then value=value+1
 Next
 Return value
End Function

;COUNT ROUTES
Function CountRoutes(area)
 value=0
 For route=1 To 8
  If mapRoute(area,route)>0 Then value=value+1
 Next
 Return value
End Function

;CONNECTED AREAS?
Function AreaConnected(cyc,v)
 linked=0
 For route=1 To 8
  If v=mapRoute(cyc,route) Then linked=1
 Next
 Return linked
End Function

;AREA ISOLATED
Function AreaIsolated(area,exclude)
 isolated=1
 For route=1 To 8
  If mapRoute(area,route)>0 And mapRoute(area,route)<>exclude And mapConquest(mapRoute(area,route))<>mapConquest(area)
   isolated=0
  EndIf
 Next
 Return isolated
End Function

;CALCULATE POTENTIAL ARMY
Function GetArmy(cyc,v)
 value=mapSize(cyc)/2 
 If AreaIsolated(cyc,0) Then value=mapSize(cyc)-1
 If v=>1 And v=<21 And cyc<>v
  If AreaIsolated(cyc,v) Then value=mapSize(cyc)-1
 EndIf
 If value<1 Then value=1
 Return value
End Function

;FIND RETREAT AREA
Function FindRetreat(team)
 ;return to source
 If mapTurn=team Then retreat=mapSource
 ;flee home
 If mapTurn<>team
  its=0
  Repeat
   area=Rnd(1,21) : satisfied=1
   If AreaConnected(mapTarget,area)=0 Then satisfied=0
   If mapConquest(area)<>team Then satisfied=0
   If mapSize(area)=>mapLimit Then satisfied=0
   its=its+1
   If its>1000 Then area=0 : satisfied=1
  Until satisfied=1
  retreat=area
 EndIf
 Return retreat
End Function

;END TURN
Function EndTurn()
 ;reset map status
 mapTurn=mapTurn+1
 If mapTurn>2 Then mapTurn=1
 mapStage=0 : gotim=0
 mapSource=0 : mapTarget=0
 If teamControl(mapTurn)=0 Then mapStage=-1 : foc=1
 ;reset AI
 cpuFoc=0 : cpuProceed=0
 cpuSource=0 : cpuTarget=0 
 cpuConsiderTim=10
 cpuDecideTim=Rnd(50,250)
 ;increment time
 gamMonth(slot)=Rnd(1,12)
 gamYear(slot)=gamYear(slot)+1
 ;generate new characters
 If optRegenerate(slot)>0
  AddReinforcements()
 EndIf
End Function

;ADD REINFORCEMENTS
Function AddReinforcements()
 ;reset record
 For area=1 To 21
  mapReceive(area)=0
 Next
 ;ancients
 adder=Rnd(0,mapLimit/5)
 If adder>CountAreas(1) Then adder=CountAreas(1)
 If adder>0
  For count=1 To adder
   its=0
   Repeat  
    area=Rnd(1,21)
    its=its+1
    If its>100 Then area=0
   Until (mapConquest(area)=1 And mapSize(area)<mapLimit) Or area=0
   If area>0 
    newbie=0
    For char=1 To no_chars
     If charDead(char)>0 Then newbie=char : Exit
    Next
    If newbie>0
     Repeat
      If optBarbarians(slot)>0 Then unit=Rnd(1,8) Else unit=Rnd(1,9)
      randy=Rnd(0,2)
      If randy=<1 Then unit=mapUnit(area)
     Until unitModel$(unit)<>""
     GenerateCharacter(newbie,unit,area)
     mapSize(area)=mapSize(area)+1
     mapRoster(area,mapSize(area))=newbie
     mapReceive(area)=newbie
    EndIf
   EndIf
  Next
 EndIf
 ;military
 adder=Rnd(0,mapLimit/5)
 If adder>CountAreas(2) Then adder=CountAreas(2)
 If adder>0
  For count=1 To adder
   its=0
   Repeat  
    area=Rnd(1,21)
    its=its+1
    If its>100 Then area=0
   Until (mapConquest(area)=2 And mapSize(area)<mapLimit) Or area=0
   If area>0 
    newbie=0
    For char=1 To no_chars
     If charDead(char)>0 Then newbie=char : Exit
    Next
    If newbie>0
     Repeat
      unit=Rnd(5,19)
      If unit<10 Then unit=10
     Until unitModel$(unit)<>""
     GenerateCharacter(newbie,unit,area)
     mapSize(area)=mapSize(area)+1
     mapRoster(area,mapSize(area))=newbie
     mapReceive(area)=newbie
    EndIf
   EndIf
  Next
 EndIf
End Function

;GENERATE GAME
Function GenerateGame()
 SeedRnd(MilliSecs())
 ;reset status
 gamMonth(slot)=Rnd(1,12)
 gamYear(slot)=1000
 gamStory(slot)=0
 For count=1 To 20
  gamPromoTim(slot,count)=0
 Next 
 ;initial turn
 mapTurn=Rnd(1,2)
 If gamControl(slot)=<2 And gamFormat(slot)=0 Then mapTurn=1
 If gamControl(slot)=<2 And gamFormat(slot)=1 Then mapTurn=2
 mapStage=0
 ;distribute map
 For area=1 To 21
  mapReceive(area)=0
  mapConquest(area)=0
  mapSize(area)=0
  For count=1 To mapLimit
   mapRoster(area,count)=0
  Next
 Next
 For count=1 To 21
  Repeat
   area=Rnd(1,21)
  Until mapConquest(area)=0
  If count=<10 Then mapConquest(area)=1
  If count=>11 And count=<20 Then mapConquest(area)=2
  If count=21 Then mapConquest(area)=Rnd(1,2) 
 Next
 ;assess role of barbarians
 mapUnit(5)=8 : mapUnit(21)=8
 If optBarbarians(slot)=0 Then mapUnit(5)=9 : mapUnit(21)=9
 ;generate characters
 mapLimit=optSize/2
 no_chars=mapLimit*15
 For char=1 To no_chars/2
  Repeat
   area=Rnd(1,21)
  Until mapConquest(area)=1 And mapSize(area)<mapLimit
  Repeat
   If optBarbarians(slot)>0 Then unit=Rnd(1,8) Else unit=Rnd(1,9)
   randy=Rnd(0,2)
   If randy=<1 Then unit=mapUnit(area)
  Until unitModel$(unit)<>""
  GenerateCharacter(char,unit,area)
  mapSize(area)=mapSize(area)+1
  mapRoster(area,mapSize(area))=char
 Next
 For char=(no_chars/2)+1 To no_chars
  Repeat
   area=Rnd(1,21)
  Until mapConquest(area)=2 And mapSize(area)<mapLimit
  Repeat
   unit=Rnd(5,19)
   If unit<10 Then unit=10
  Until unitModel$(unit)<>""
  GenerateCharacter(char,unit,area)
  mapSize(area)=mapSize(area)+1
  mapRoster(area,mapSize(area))=char
 Next
End Function

;GENERATE CHARACTER
Function GenerateCharacter(char,unit,area)
 ;appearance
 charType(char)=unit
 charHeight(char)=Rnd(6,24) 
 charFace(char)=Rnd(1,no_faces)
 randy=Rnd(0,2)
 If randy=<1
  If area>0 And charType(char)<10
   Repeat
    charFace(char)=Rnd(1,no_faces)
   Until GetRace(char)=mapRace(area)
  Else
   Repeat
    charFace(char)=Rnd(1,no_faces)
   Until GetRace(char)=unitRace(charType(char))
  EndIf
 EndIf
 ;hairstyle
 charHairStyle(char)=Rnd(-1,10)
 randy=Rnd(0,3)
 If randy=0 Or charType(char)<10 Or charType(char)=13 Or charType(char)=14
  charHairStyle(char)=Rnd(-1,31)  
 EndIf
 If charHairStyle(char)<0 Then charHairStyle(char)=Rnd(0,1)
 ;hair colour
 charHair(char)=Rnd(1,no_hairs) 
 randy=Rnd(0,2)
 If randy=<1 Then charHair(char)=Rnd(1,7)
 If GetRace(char)=1 And charHair(char)=>3 And charHair(char)=<7 Then charHair(char)=Rnd(1,2)
 If GetRace(char)=2 And charHair(char)=>2 And charHair(char)=<7 Then charHair(char)=1
 ;equipment
 charHelmet(char)=0
 charWeapon(char)=0
 charShield(char)=0
 If game=0 Then EquipCharacter(char,battleWeapons)
 If game=1 Then EquipCharacter(char,2)
 ;establish speed
 charSpeed#(char)=Rnd(1.75,2.5)
 If unitSpeed(charType(char))=1 Then charSpeed#(char)=Rnd(1.75,2.0)
 If unitSpeed(charType(char))=2 Then charSpeed#(char)=Rnd(2.0,2.25)
 If unitSpeed(charType(char))=3 Then charSpeed#(char)=Rnd(2.25,2.5)
 ;reset status
 charDead(char)=0
 For limb=1 To 40
  charLimb(char,limb)=1
 Next
End Function

;EQUIP CHARACTER
Function EquipCharacter(char,quantity)
 ;helmet
 If charHelmet(char)=0 Then charHelmet(char)=Rnd(0,1)
 ;weapon
 If charWeapon(char)=0 And quantity>0
  randy=Rnd(1,4)
  If randy=<quantity
   Repeat
    charWeapon(char)=Rnd(1,16)
    randy=Rnd(0,2)
    If randy=0 And unitWeapon(charType(char))>0 Then charWeapon(char)=unitWeapon(charType(char))
   Until (weapTech(charWeapon(char))=<0 And charType(char)<10) Or (weapTech(charWeapon(char))=>0 And charType(char)=>10)
  EndIf
 EndIf
 ;shield
 If charShield(char)=0 And quantity>0 And charType(char)<10
  randy=Rnd(1,6)
  If randy=<quantity
   charShield(char)=Rnd(17,20)
   randy=Rnd(0,2)
   If randy=0 And unitShield(charType(char))>0 Then charShield(char)=unitShield(charType(char))
  EndIf
 EndIf
End Function

;TRADE CHARACTER
Function TradeCharacter(char,source,target)
 If source>0
  ;find spot in current roster
  spot=0
  For count=1 To mapSize(source)
   If spot=0 And mapRoster(source,count)=char Then spot=count
  Next
  ;delete from source roster
  For count=spot To mapSize(source)-1
   mapRoster(source,count)=mapRoster(source,count+1)
  Next
  mapSize(source)=mapSize(source)-1
 EndIf
 ;add to target roster
 If target>0
  mapSize(target)=mapSize(target)+1
  If mapSize(target)>mapLimit Then mapSize(target)=mapLimit 
  mapRoster(target,mapSize(target))=char
 EndIf
End Function

;GENERATE BATTLE
Function GenerateBattle()
 ;map
 battleMap=Rnd(1,no_maps)
 battleContours=Rnd(0,5)
 battleTerrain=Rnd(1,no_terrains)
 If mapClimate(mapTarget)=1 Then battleTerrain=Rnd(1,8)
 If mapClimate(mapTarget)=2 Then battleTerrain=Rnd(4,10)
 If mapClimate(mapTarget)=3 Then battleTerrain=Rnd(6,13)
 If mapClimate(mapTarget)=4 Then battleTerrain=Rnd(11,16) 
 randy=Rnd(0,4)
 If randy=0 And mapClimate(mapTarget)=>1 And mapClimate(mapTarget)=<2 Then battleTerrain=Rnd(17,20)
 If randy=0 And mapClimate(mapTarget)=>3 Then battleTerrain=Rnd(17,19)
 ;architecture
 battleArchitect=0
 randy=Rnd(0,2)
 If randy=0 And mapConquest(mapTarget)=2 Then battleArchitect=2
 If randy=1 And mapConquest(mapTarget)=1
  battleArchitect=Rnd(1,no_structures)
  If mapArchitect(mapTarget)=1
   randy=Rnd(1,4)
   If randy=1 Then battleArchitect=1
   If randy=2 Then battleArchitect=4
   If randy=3 Then battleArchitect=7
   If randy=4 Then battleArchitect=8
  EndIf
  If mapArchitect(mapTarget)=2
   randy=Rnd(1,4)
   If randy=1 Then battleArchitect=1
   If randy=2 Then battleArchitect=5
   If randy=3 Then battleArchitect=6
   If randy=4 Then battleArchitect=8
  EndIf
  If mapArchitect(mapTarget)=3
   randy=Rnd(1,4)
   If randy=1 Then battleArchitect=3
   If randy=2 Then battleArchitect=5
   If randy=3 Then battleArchitect=6
   If randy=4 Then battleArchitect=8
  EndIf
  If mapArchitect(mapTarget)=4
   randy=Rnd(1,3)
   If randy=1 Then battleArchitect=5  
   If randy=2 Then battleArchitect=6
   If randy=3 Then battleArchitect=8
  EndIf
 EndIf
 ;atmosphere
 battleSky=1
 randy=Rnd(0,2)
 If randy=<1 Then battleSky=mapSky(mapTarget)
 battleAtmos=Rnd(0,5)
 If battleAtmos=0 Then battleAtmos=2
 ;settings
 battleWeapons=1 : battleLayout=0
 battleControl=gamControl(slot)
 ;story counters
 For count=1 To 30
  gamPromoTim(slot,count)=gamPromoTim(slot,count)-1
  If gamPromoTim(slot,count)<0 Then gamPromoTim(slot,count)=0
 Next
 ;assign storyline
 gamPromo=0 : battleTraitor=0
 promoActor(1)=0 : promoActor(2)=0
 If optStory(slot)=>1 And mapArmy>0 And mapSize(mapTarget)>0 
  randy=Rnd(0,20)
  If mapArmy>1 And mapSize(mapTarget)>1 And mapSize(mapSource)<mapLimit And mapSize(mapTarget)<mapLimit
   If randy=0 And gamPromoTim(slot,3)=0 Then gamPromo=3 ;ancient traitor
   If randy=1 And gamPromoTim(slot,4)=0 Then gamPromo=4 ;military traitor
  EndIf
  If randy=2 And gamPromoTim(slot,7)=0 Then gamPromo=7 ;come in peace
  If randy=3 And gamPromoTim(slot,8)=0 Then gamPromo=8 ;minefield
  If randy=4 And gamPromoTim(slot,11)=0 Then gamPromo=11 ;ancients poisoned
  If randy=5 And gamPromoTim(slot,12)=0 Then gamPromo=12 ;military poisoned
  If randy=6 And mapSize(mapTarget)>1 And gamPromoTim(slot,13)=0 Then gamPromo=13 ;ancients bully loner
  If randy=7 And mapSize(mapTarget)>1 And gamPromoTim(slot,14)=0 Then gamPromo=14 ;military bully loner
  If randy=8 And mapTurn=1 And gamPromoTim(slot,15)=0 Then gamPromo=15 ;ancients attack
  If randy=9 And mapTurn=2 And gamPromoTim(slot,16)=0 Then gamPromo=16 ;military attack
  If CountAreas(2)=<1 And mapTurn=1 And gamPromoTim(slot,17)=0 Then gamPromo=17 ;ancient's penultimate
  If CountAreas(1)=<1 And mapTurn=2 And gamPromoTim(slot,18)=0 Then gamPromo=18 ;military penultimate
  If gamStory(slot)=0 Then gamPromo=1 ;intro
  If gamStory(slot)=8 Then gamPromo=19 : gamStory(slot)=9 ;outro
 EndIf
End Function