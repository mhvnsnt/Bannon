;//////////////////////////////////////////////////////////////////////////////
;---------------------------- POPSCENE: MENUS ---------------------------------
;//////////////////////////////////////////////////////////////////////////////

;////////////////////// 1. TITLES /////////////////////////////
Function Titles()
ChannelPitch chSong,44010
;frame rating
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
game=0 : slot=0
screenAgenda=0 : foc=1 : oldfoc=foc
go=0 : gotim=0 : keytim=10 : label=1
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
	
    gotim=gotim+1
	If gotim>35 
	 If KeyDown(1) And gotim>35 Then go=-1
	 If MouseDown(1) Then go=1
	EndIf
	
 UpdateWorld
 Next
 RenderWorld tween#

 ;DISPLAY
 TileImage gTile
 DrawImage gLogoA,400,260
 DrawImage gMDickie,400,540
 ;TEXT
 SetFont font(1)
 y=180
 If gotim>30
  If gotim<35 Then foc=1
  DrawBox(1,400,y,1,0)
  DrawOption(1,400,y,"CAREER","",0)
 EndIf
 If gotim>25
  If gotim<30 Then foc=2
  DrawBox(2,400,y+35,1,0)
  DrawOption(2,400,y+35,"CD PLAYER","",0)
 EndIf
 If gotim>20
  If gotim<25 Then foc=3
  DrawBox(3,400,y+70,1,0)
  DrawOption(3,400,y+70,"EDITOR","",0)
 EndIf
 If gotim>15
  If gotim<20 Then foc=4
  DrawBox(4,400,y+105,1,0)
  DrawOption(4,400,y+105,"CREDITS","",0)
 EndIf
 If gotim>10
  If gotim<15 Then foc=5
  DrawBox(5,400,y+145,1,0)
  DrawOption(5,400,y+145,"<<< QUIT <<<","",0)
 EndIf
 ;inst 
 ;SetFont font(1)
 ;Outline("UP/DOWN=Select option, ENTER=Proceed, ESC=Quit",400,580,130,130,130,255,255,255)
 ;version
 Outline("Version 1.2",590,490,200,200,200,160,165,170)
 ;cursor
 If foc<>oldfoc And gotim>35 Then oldfoc=foc : PlaySound sMenuSelect 
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then GetShot()

Wend
;proceed
If go=1 And foc=<4
 PlaySound sMenuGo
 If foc=1 Then screen=16
 If foc=2 
  gamFormation(slot)=4 : stage=Rnd(0,no_stages)
  screen=7 : screenAgenda=0
 EndIf
 If foc=3 Then screen=7 : screenAgenda=1
 If foc=4 Then screen=21
EndIf
;quit
If go=-1 Or (go=1 And foc=5) Then PlaySound sMenuBack : screen=22
End Function

;////////////////////// 7. LABEL SELECTION /////////////////////////////
Function LabelSelect()
;unlocking issues
If labUnlocked(1)=1 And labUnlocked(2)=1 And labUnlocked(3)=1 And labUnlocked(4)=1
 labUnlocked(5)=1 : labUnlocked(6)=1
EndIf
;frame rating
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
foc=1 : oldfoc=foc : confirmer=0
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
	flashTim=flashTim+1
	If flashTim>70 Then flashTim=0 
	
	;PORTAL
    gotim=gotim+1
	If gotim>20 
	 If KeyDown(1) Or (MouseDown(1) And foc=0) Then go=-1
	 If MouseDown(1) And foc=>1 And foc=<6
	  go=1
	  ;label block
	  If labUnlocked(foc)=0 And screenAgenda=1
	   go=0
	   If keytim=0 Then PlaySound sVoid : keytim=10
	  EndIf
	 EndIf
	EndIf
	
	;RESET WORLD!
	If screenAgenda=1 And MouseDown(1) And foc=7 And keytim=0
	 ;confirm?
	 If confirmer=0 Then confirmer=1 : PlaySound sMenuGo : keytim=10
	 ;CONFIRMED
	 If confirmer=1 And keytim=0
	  ;store current careers
	  Loader("Please Wait","Resetting World")
	  For cyc=1 To 3 
	   If gamStar(cyc)>0 Then gamOrigin(cyc)=charLabel(gamStar(cyc))
	  Next
	  ;reset all data
	  LoadWorld()
	  LoadChars()
	  ;restore careers
	  For cyc=1 To 3  
	   For count=1 To 5
	    If gamStar(cyc)>0 And gamChar(cyc,count)>0
	     If charLabel(gamChar(cyc,count))<>gamOrigin(cyc) Then Trade(gamChar(cyc,count),gamOrigin(cyc),0)
	     charBand(gamChar(cyc,count))=gamStar(cyc)
	    EndIf
	   Next
	  Next
	  ;save changes
	  SaveChars()
      SaveWorld() 
      SaveProgress()
	  ;done
	  PlaySound sTrash : confirmer=0 : keytim=10
	 EndIf
	EndIf
	;reset confirmer
	If foc<>7 Then confirmer=0
	
	;FIDDLES
	;lock reset
	If keytim=0 And KeyDown(29) And KeyDown(19)
	 PlaySound sTrash : keytim=10
	 For count=1 To 6
	  labUnlocked(count)=0
	 Next
	EndIf
	;unlock cheat!
	If keytim=0 And KeyDown(29) And KeyDown(38)
	 PlaySound sPopReact(5) : keytim=10
	 For count=1 To 6
	  labUnlocked(count)=1
	 Next
	EndIf 
	;reset contracts
	If keytim=0 And KeyDown(29) And KeyDown(46)
	 PlaySound sPaper : keytim=10
     For char=1 To no_chars
      ResetOldValues(char)
      If CharBusy(char)=0 Then GetNewContract(char)
      If char=labOwner(charLabel(char)) Then charContract(char)=50
     Next 
	EndIf
	;real names!
	If keytim=0 And KeyDown(29) And KeyDown(49)
	 PlaySound sPopReact(5) : keytim=10
	 labName$(1)="Motown Records"
	 labName$(2)="Virgin Records"
	 labName$(3)="BMG Music Group"
	 labName$(4)="Roc-a-fella Records"
	EndIf 
	
 UpdateWorld
 Next
 RenderWorld tween#

 ;DISPLAY
 TileImage gTile
 DrawImage gLogoB,400,65
 ;If foc>0 Then DrawLabelProfile(foc,170,25,0)
 ;BOXING
 SetFont font(1)
 x=160 : y=260
 For cyc=1 To 6
  If MouseX()=>x-70 And MouseX()<x+70 And MouseY()=>y-80 And MouseY()<y+12 Then foc=cyc
  DrawBox(cyc,x,y,1,0)
  DrawOption(cyc,x,y,labName$(cyc),"",0)
  DrawImage gLabel(cyc),x,y-54
  ;owner
  If labOwner(cyc)>0 And (labUnlocked(cyc)=1 Or screenAgenda<>1)
   DrawImage charPhoto(labOwner(cyc)),x-75,y-68
  EndIf
  ;blocked
  If labUnlocked(cyc)=0 And screenAgenda=1 
   DrawImage gLabel(0),x,y-54
   DrawImage gMenuBox(0),x,y
   If flashTim>20 And cyc=<4
    Outline("UNLOCK BY ATTAINING",x,y-65,50,100,50,175,250,170)
    Outline("A NUMBER ONE RECORD",x,y-40,50,100,50,175,250,170)
   EndIf
   If flashTim>20 And cyc=>5
    Outline("UNLOCK BY UNLOCKING",x,y-65,100,100,50,255,200,150)
    Outline("ALL OTHER ROSTERS",x,y-40,100,100,50,255,200,150)
   EndIf
  EndIf 
  x=x+240
  If x>700 Then y=y+170 : x=160
 Next
 ;proceed
 If screenAgenda=1
  DrawBox(7,400,510,1,0)
  If confirmer=1 Then namer$="ARE YOU SURE?" Else namer$="RESET WORLD"
  DrawOption(7,400,510,namer$,"",0)
 EndIf
 DrawBox(0,400,550,1,0)
 DrawOption(0,400,550,"<<< EXIT <<<","",0)
 ;inst
 Outline("LEFT CLICK to access a roster...",400,580,130,130,130,255,255,255)
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip 
 ;screenshot (F12)
 If KeyHit(88) Then GetShot()

Wend
If foc>0 Then label=foc
If go=-1 Then PlaySound sMenuBack Else PlaySound sMenuGo
If screenAgenda=0 ;playing
 If go=-1 Then screen=1
 If go=1 Then screen=3
EndIf 
If screenAgenda=1 ;editing
 If go=-1 Then screen=1
 If go=1 Then screen=3
EndIf
If screenAgenda=3 ;signing
 If go=-1 Then screen=8
 If go=1 Then screen=3
EndIf
End Function

;////////////////////// 13. STAGE SELECTION /////////////////////////////
Function StageSelect()
;init data
If optAtmos=0 Then wAtmos=0 Else wAtmos=no_atmos
gamAttendance(0)=50000
;frame rating
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
foc=1 : oldfoc=foc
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
	 If KeyDown(1) Or (MouseDown(1) And foc=14) Then go=-1
	 If MouseDown(1) And foc=<11 Then go=1
	EndIf
	
	;CONFIGURE
	If gotim>20 And keytim=0
	 ;atmosphere
	 If foc=12
	  If MouseDown(2) Then wAtmos=wAtmos-1 : PlaySound sMenuBrowse : keytim=6
	  If MouseDown(1) Then wAtmos=wAtmos+1 : PlaySound sMenuBrowse : keytim=6
	 EndIf
	 ;attendance
	 If foc=13
	  range=1000
	  If gamAttendance(0)<5000 Then range=500
	  If gamAttendance(0)<1000 Then range=100 
	  If MouseDown(2) Then gamAttendance(0)=gamAttendance(0)-range : PlaySound sMenuBrowse : keytim=3
	  If MouseDown(1) Then gamAttendance(0)=gamAttendance(0)+range : PlaySound sMenuBrowse : keytim=3
	 EndIf 
	EndIf
	;limits
	If wAtmos>no_atmos Then wAtmos=0
	If wAtmos<0 Then wAtmos=no_atmos
	If gamAttendance(0)<0 Then gamAttendance(0)=0 
	If gamAttendance(0)>100000 Then gamAttendance(0)=100000
	
 UpdateWorld
 Next
 RenderWorld tween#

 ;DISPLAY
 TileImage gTile
 DrawImage gLogoB,400,65
 ;DrawProfile(saver,170,25,0)
 ;boxing
 SetFont font(1)
 x=160 : y=156
 For cyc=0 To 11
  If foc=cyc Then DrawImage gDate(5),x-88,y
  DrawBox(cyc,x,y,1,0)
  DrawOption(cyc,x,y,textStage$(cyc),"",0)
  DrawImage gStage(cyc),x-88,y
  x=x+240
  If x>700 Then y=y+75 : x=160
 Next
 ;options
 DrawBox(12,312,468,1,175)
 DrawOption(12,312,468,"Atmosphere",textAtmos$(wAtmos),175)
 DrawBox(13,312,505,1,175)
 DrawOption(13,312,505,"Attendance",GetFigure$(gamAttendance(0)),175)
 DrawBox(14,400,550,1,0)
 DrawOption(14,400,550,"<<< EXIT <<<","",0)
 ;inst
 Outline("Configure the atmosphere, then LEFT CLICK on a stage to proceed...",400,580,130,130,130,255,255,255)
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip 
 ;screenshot (F12)
 If KeyHit(88) Then GetShot()

Wend
If go=1 Then PlaySound sMenuGo Else PlaySound sMenuBack
;playing avenues
If screenAgenda=0
 If go=-1 Then screen=3
 If go=1 Then stage=foc : screen=4
EndIf
;photo shoot avenues
If screenAgenda=4
 If go=-1 Then screen=11
 If go=1 Then stage=foc : gamAttendance(slot)=gamAttendance(0) : screen=4
EndIf
End Function

;////////////////////// 3. CHARACTER SELECT /////////////////////////////
Function CharSelect()
;frame rating
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
cloner=0 : foc=1 : oldfoc=foc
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
	 If KeyDown(1) And cloner>0 And keytim=0 Then cloner=0 : keytim=10 : PlaySound sMenuBack
	 If KeyDown(1) And cloner=0 And keytim=0 Then go=-1
	 If MouseDown(1) And foc=0 Then go=-1
	 If MouseDown(1) And foc>0 Then go=1
	 ;block access
	 If go=1 And CharBusy(labRoster(label,foc)) And screenAgenda>0
	  go=0
	  If keytim=0 Then PlaySound sVoid : keytim=10
	 EndIf
	EndIf
	
	;assess roster
    no_slots=labSize(label)
    If screenAgenda=1 And labSize(label)<labLimit And no_chars<charLimit
     no_slots=labSize(label)+1
     charName$(no_chars+1)="~~~ NEW ~~~"
     labRoster(label,labSize(label)+1)=no_chars+1
    EndIf
	
	;ROSTER FIDDLES
	If keytim=0 And gotim>20 And foc>0
	 ;move talent
	 If screenAgenda=1
	  If labSize(label)>3 And foc=<labSize(label) And CharBusy(labRoster(label,foc))=0
	   If KeyDown(2) And labSize(1)<labLimit And label<>1 Then PlaySound sSwitch : Trade(labRoster(label,foc),1,1) : keytim=20 
	   If KeyDown(3) And labSize(2)<labLimit And label<>2 Then PlaySound sSwitch : Trade(labRoster(label,foc),2,1) : keytim=20 
	   If KeyDown(4) And labSize(3)<labLimit And label<>3 Then PlaySound sSwitch : Trade(labRoster(label,foc),3,1) : keytim=20 
	   If KeyDown(5) And labSize(4)<labLimit And label<>4 Then PlaySound sSwitch : Trade(labRoster(label,foc),4,1) : keytim=20 
	   If KeyDown(6) And labSize(5)<labLimit And label<>5 Then PlaySound sSwitch : Trade(labRoster(label,foc),5,1) : keytim=20 
	   If KeyDown(7) And labSize(6)<labLimit And label<>6 Then PlaySound sSwitch : Trade(labRoster(label,foc),6,1) : keytim=20 
	  EndIf
	  ;assign new owner
	  If KeyDown(57) And foc=<labSize(label) And CharBusy(labRoster(label,foc))=0
	   labOwner(label)=labRoster(label,foc) : PlaySound sCamera : keytim=10 
	  EndIf
	 EndIf
	 ;CLONING
	 ;initiate
	 If MouseDown(2) And foc=<labSize(label) And cloner=0 Then cloner=foc : PlaySound sMenuGo : keytim=6
	 ;cancel
	 If MouseDown(2) And cloner=foc And keytim=0 Then cloner=0 : PlaySound sMenuBack : keytim=6
	 ;proceed
	 If MouseDown(2) And cloner>0 And cloner<>foc And keytim=0
	  PlaySound sMenuGo : keytim=6
	  If screenAgenda=1 ;cloning
       CopyChar(labRoster(label,cloner),labRoster(label,foc))
       charPhoto(labRoster(label,foc))=CopyImage(charPhoto(labRoster(label,cloner))) 
       SaveImage(charPhoto(labRoster(label,foc)),"Data/Portraits/Photo"+Dig$(labRoster(label,foc),100)+".bmp")
      Else ;switching
       temp=labRoster(label,foc)
       labRoster(label,foc)=labRoster(label,cloner)
       labRoster(label,cloner)=temp
      EndIf
      cloner=0 
      ;increment roster?
      If foc=labSize(label)+1
 	   labSize(label)=foc : no_chars=no_chars+1
       If no_chars>charLimit Then no_chars=charLimit
       labRoster(label,foc)=no_chars
       charLabel(no_chars)=label
	   SaveWorld()
      EndIf
      If screenAgenda=1 Then SaveChars()
	 EndIf
	EndIf
	
 UpdateWorld
 Next
 RenderWorld tween#

 ;DISPLAY
 TileImage gTile
 DrawImage gLabel(label),400,65
 If foc>0 And foc=<labSize(label) Then DrawProfile(labRoster(label,foc),170,25,0)
 ;CHARACTER BOXES
 SetFont font(1)
 x=-70 : y=145
 sourceX=0 : sourceY=0
 targetX=0 : targetY=0
 For cyc=1 To no_slots
  char=labRoster(label,cyc)
  ;locator
  x=x+190
  If x>700 Then y=y+40 : x=120
  ;cloning line
  If cloner=cyc Then sourceX=x : sourceY=y : DrawImage gHighlighter,x,y
  If foc=cyc And cloner>0 Then targetX=x : targetY=y : DrawImage gHighlighter,x,y 
  ;highlight relationships
  If KeyDown(48) And cloner=0 And charBand(char)>0 And charBand(char)=charBand(labRoster(label,foc))
   If charBandSize(charBand(char))>1 Then DrawImage gHighlighter,x,y 
  EndIf
  ;boxing
  DrawBox(cyc,x,y,1,0)
  DrawOption(cyc,x,y,charName$(char),"",0)
  If CharBusy(char) And screenAgenda>0 Then DrawImage gMenuBox(0),x,y
  ;ownership
  If char=labOwner(label) Then DrawImage gOwner,x,y-15
  ;cloning info
  If foc=cyc
   If cloner>0 And cloner<>cyc And screenAgenda=1 Then Outline("RIGHT CLICK TO CLONE",x,y+15,150,150,100,255,200,150)
   If cloner>0 And cloner<>cyc And screenAgenda<>1 Then Outline("RIGHT CLICK TO SWITCH",x,y+15,150,150,100,255,200,150)
   If cloner>0 And cloner=cyc Then Outline("RIGHT CLICK TO CANCEL",x,y+15,150,150,100,255,200,150)
  EndIf
 Next
 ;plot clone line
 If cloner>0 And foc<>cloner And targetY>0
  Color 0,0,0
  Line sourceX-1,sourceY,targetX-1,targetY
  Line sourceX+1,sourceY,targetX+1,targetY
  Line sourceX,sourceY-1,targetX,targetY-1 
  Line sourceX,sourceY+1,targetX,targetY+1
  Color 255,180,0
  Line sourceX,sourceY,targetX,targetY
 EndIf
 ;trading legend
 If screenAgenda=1 And foc>0 And labSize(label)>3 And labSize(label)=<36
  x=75 : y=515
  For cyc=1 To 6
   DrawImage gMenuBox(7),x,y
   SetFont font(2)
   Outline(cyc,x-55,y-8,0,0,0,100,100,255)
   SetFont font(1)
   Outline(labName$(cyc),x,y-1,0,0,0,255,255,255)
   x=x+130
  Next
 EndIf
 ;proceed
 DrawBox(0,400,550,1,0)
 DrawOption(0,400,550,"<<< EXIT <<<","",0)
 ;inst
 Outline("LEFT CLICK=Select, RIGHT CLICK=Clone/Switch, B=Highlight Bandmates, ESC=Exit",400,580,130,130,130,255,255,255)
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip 
 ;screenshot (F12)
 If KeyHit(88) Then GetShot()

Wend
cloner=0
If foc>0 Then saver=labRoster(label,foc)
If go=-1 Then PlaySound sMenuBack Else PlaySound sMenuGo
If screenAgenda=0 ;playing avenues
 If go=-1 Then screen=7
 If go=1 Then screen=13
EndIf
If screenAgenda=1 ;editing avenues
 If go=-1 Then screen=7
 If go=1 Then screen=2
EndIf
If screenAgenda=3 ;buying avenues
 If go=-1 Then screen=7
 If go=1 Then negChar=saver : negTopic=2 : screen=6
EndIf
If screenAgenda=5 ;career init avenues
 If go=-1 Then screen=16
 If go=1 Then screen=2
EndIf
End Function

;////////////////////// 5. FORMATION SETUP /////////////////////////////
Function Formation()
;frame rating
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
cloner=0 : foc=1 : oldfoc=foc
go=0 : gotim=0 : keytim=10 : flashTim=0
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
	If gotim>20 And keytim=0
	 ;proceeds
	 If MouseDown(1) And foc=>1 And foc=<5 
	  If gamChar(slot,foc)>0 Then go=1
	 EndIf
	 If MouseDown(1) And foc=7 Then go=1 
	 ;quits
	 If KeyDown(1) And cloner>0 And keytim=0 Then cloner=0 : keytim=10 : PlaySound sMenuBack
	 If KeyDown(1) And cloner=0 And keytim=0 Then go=-1
	EndIf
	
	;CONFIGURE
	If gotim>20 And keytim=0
	 ;remove member
	 If (KeyDown(14) Or KeyDown(211)) And foc=>1 And foc=<5 
	  If gamChar(slot,foc)>0 And gamChar(slot,foc)<>gamStar(slot)
	   PlaySound sTrash : keytim=10
	   charBand(gamChar(slot,foc))=0
	   charBandSize(gamStar(slot))=charBandSize(gamStar(slot))-1
	   charVariable(gamChar(slot,foc))=1
	   gamChar(slot,foc)=0
	  EndIf
	 EndIf
	 ;formation
	 If foc=6
	  If MouseDown(2) Then gamFormation(slot)=gamFormation(slot)-1 : PlaySound sMenuBrowse : keytim=10 : cloner=0
	  If MouseDown(1) Then gamFormation(slot)=gamFormation(slot)+1 : PlaySound sMenuBrowse : keytim=10 : cloner=0
	 EndIf
	EndIf
	If gamFormation(slot)<0 Then gamFormation(slot)=5
	If gamFormation(slot)>5 Then gamFormation(slot)=0
	
	;CLONING
	If gotim>20 And keytim=0 And foc=>1 And foc=<5 
	 ;initiate
	 If MouseDown(2) And cloner=0 And gamChar(slot,foc)>0 Then cloner=foc : PlaySound sMenuGo : keytim=6
	 ;cancel
	 If MouseDown(2) And cloner=foc And keytim=0 Then cloner=0 : PlaySound sMenuBack : keytim=6
	 ;proceed
	 If MouseDown(2) And cloner>0 And cloner<>foc And keytim=0
	  PlaySound sMenuGo : keytim=10
      temp=gamChar(slot,foc)
      gamChar(slot,foc)=gamChar(slot,cloner)
      gamChar(slot,cloner)=temp
      cloner=0
     EndIf
	EndIf
	
 UpdateWorld
 Next
 RenderWorld tween#

 ;DISPLAY
 TileImage gTile
 DrawImage gLabel(label),400,65
 If foc=>1 And foc=<5 
  If gamChar(slot,foc)>0 Then DrawProfile(gamChar(slot,foc),170,25,0)
 Else
  DrawGamProfile(gamStar(slot),170,25,0)
 EndIf
 ;FORMATIONS
 If gamFormation(slot)=0 ;straight
  pX#(1)=400 : pY#(1)=360
  pX#(2)=275 : pY#(2)=320
  pX#(3)=525 : pY#(3)=320
  pX#(4)=150 : pY#(4)=360
  pX#(5)=650 : pY#(5)=360
 EndIf
 If gamFormation(slot)=1 ;staggered
  pX#(1)=400 : pY#(1)=385
  pX#(2)=275 : pY#(2)=300
  pX#(3)=525 : pY#(3)=300
  pX#(4)=150 : pY#(4)=380
  pX#(5)=650 : pY#(5)=380
 EndIf
 If gamFormation(slot)=2 ;arrow
  pX#(1)=400 : pY#(1)=410
  pX#(2)=260 : pY#(2)=350
  pX#(3)=540 : pY#(3)=350
  pX#(4)=120 : pY#(4)=290
  pX#(5)=680 : pY#(5)=290
 EndIf
 If gamFormation(slot)=3 ;diamond
  pX#(1)=400 : pY#(1)=430
  pX#(2)=180 : pY#(2)=330
  pX#(3)=620 : pY#(3)=330
  pX#(4)=400 : pY#(4)=230
  pX#(5)=400 : pY#(5)=330
 EndIf
 If gamFormation(slot)=4 ;traditional
  pX#(1)=400 : pY#(1)=430
  pX#(2)=150 : pY#(2)=340
  pX#(3)=650 : pY#(3)=340
  pX#(4)=285 : pY#(4)=240
  pX#(5)=515 : pY#(5)=240
 EndIf
 If gamFormation(slot)=5 ;duet
  pX#(1)=300 : pY#(1)=430
  pX#(2)=150 : pY#(2)=335
  pX#(3)=650 : pY#(3)=335
  pX#(4)=400 : pY#(4)=240
  pX#(5)=500 : pY#(5)=430
 EndIf
 ;CHARACTER BOXES
 SetFont font(1)
 sourceX=0 : sourceY=0
 targetX=0 : targetY=0
 For count=0 To 4
  cyc=5-count
  ;cloning line
  If cloner=cyc
   sourceX=pX#(cyc) : sourceY=pY#(cyc)
   DrawImage gHighlighter,pX#(cyc),pY#(cyc)
  EndIf
  If foc=cyc And cloner>0
   targetX=pX#(cyc) : targetY=pY#(cyc)
   DrawImage gHighlighter,pX#(cyc),pY#(cyc) 
  EndIf
  ;boxing
  DrawBox(cyc,pX#(cyc),pY#(cyc),1,0)
  If foc=cyc Then Color 255,255,255 Else Color 170,170,170
  Text pX#(cyc)-75,pY#(cyc),cyc+".",1,1
  If gamChar(slot,cyc)=0 Then DrawOption(cyc,pX#(cyc),pY#(cyc),"EMPTY","",0)
  If gamChar(slot,cyc)>0 
   DrawOption(cyc,pX#(cyc),pY#(cyc),charName$(gamChar(slot,cyc)),"",0)
   DrawImage charPhoto(gamChar(slot,cyc)),pX#(cyc),pY#(cyc)-70
   If charVacant(gamChar(slot,cyc))>0 Then DrawVacancy(gamChar(slot,cyc),pX#(cyc),pY#(cyc)) ;vacancy
   If foc=cyc ;flash advice
    If flashTim>0 And flashTim<30 And cloner=0 Then Outline("LEFT CLICK TO EDIT",pX#(cyc),pY#(cyc)+20,100,150,100,175,250,170)
    If flashTim>35 And flashTim<65 And cloner=0 Then Outline("RIGHT CLICK TO SWITCH",pX#(cyc),pY#(cyc)+20,150,150,100,255,200,150)
    If cloner>0 And cloner<>foc Then Outline("RIGHT CLICK TO SWITCH",pX#(cyc),pY#(cyc)+20,150,150,100,255,200,150)
    If cloner=foc Then Outline("RIGHT CLICK TO CANCEL",pX#(cyc),pY#(cyc)+20,150,150,100,255,200,150)
   EndIf
  EndIf
  ;highlight leader
  ;If gamChar(slot,cyc)=gamStar(slot) Then DrawImage gOwner,pX#(cyc),pY#(cyc)-15
 Next
 ;diamond offset
 If gamFormation(slot)=3 And gamChar(slot,5)>0 And charVacant(gamChar(slot,5))=0
  DrawImage charPhoto(gamChar(slot,5)),pX#(5),pY#(5)-70
 EndIf
 ;plot clone line
 If cloner>0 And foc<>cloner And foc=>1 And foc=<5 And targetY>0
  Color 0,0,0
  Line sourceX-1,sourceY,targetX-1,targetY
  Line sourceX+1,sourceY,targetX+1,targetY
  Line sourceX,sourceY-1,targetX,targetY-1 
  Line sourceX,sourceY+1,targetX,targetY+1
  Color 255,180,0
  Line sourceX,sourceY,targetX,targetY
 EndIf
 ;proceed
 DrawBox(6,312,510,1,175)
 DrawOption(6,312,510,"Formation",textForm$(gamFormation(slot)),175)
 DrawBox(7,400,550,1,0)
 DrawOption(7,400,550,"<<< SAVE & EXIT <<<","",0)
 ;inst
 Outline("LEFT CLICK=Edit character, RIGHT CLICK=Switch positions, ESC=Exit",400,580,130,130,130,255,255,255)
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip 
 ;screenshot (F12)
 If KeyHit(88) Then GetShot()

Wend
If go=-1 Then PlaySound sMenuBack Else PlaySound sMenuGo
If go=-1 Or foc=7 Then screen=8
If go=1 And foc=>1 And foc=<5 Then saver=gamChar(slot,foc) : screen=2
End Function

;////////////////////// 11. PUBLISHING /////////////////////////////
Function Publishing()
;frame rating
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
foc=1 : oldfoc=foc : screenState=0
go=0 : gotim=0 : keytim=10 : confirmer=0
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
	 ;exit
	 If KeyDown(1) Then go=-1
	 ;proceed
	 If MouseDown(1) And screenState=0 
	  If foc=4 Or foc=7 Then go=1
	  If foc=4 And (CountSongs(gamAlbum(slot))=0 Or albumState(slot,gamAlbum(slot))=2)
	   go=0
	   If keytim=0 Then PlaySound sVoid : keytim=10
	  EndIf
	 EndIf
	EndIf
	
	;CONFIGURE
	If gotim>20 And keytim=0
	 ;call albums menu
	 If foc=1 And screenState=0 And MouseDown(1) Then screenState=1 : PlaySound sMenuGo : keytim=10
	 ;call singles menu
	 If foc=6 And screenState=0 And MouseDown(1) Then screenState=2 : PlaySound sMenuGo : keytim=10 
	 ;change music source
	 If foc=3 And screenState=0
	  If MouseDown(1) Then albumSource(slot,gamAlbum(slot))=albumSource(slot,gamAlbum(slot))+1 : PlaySound sMenuBrowse : keytim=6
	  If MouseDown(2) Then albumSource(slot,gamAlbum(slot))=albumSource(slot,gamAlbum(slot))-1 : PlaySound sMenuBrowse : keytim=6
	  If albumSource(slot,gamAlbum(slot))<0 Then albumSource(slot,gamAlbum(slot))=no_pools
	  If albumSource(slot,gamAlbum(slot))>no_pools Then albumSource(slot,gamAlbum(slot))=0
	 EndIf
	 ;release album
	 If foc=5 And screenState=0 And MouseDown(1) 
	  If CountSongs(gamAlbum(slot))=>8 And albumState(slot,gamAlbum(slot))<2
	   If confirmer=0 Then confirmer=1 : PlaySound sMenuGo : keytim=10
	   If confirmer=1 And keytim=0
	    albumProducing(slot,gamAlbum(slot))=0
	    albumRelease(slot,gamAlbum(slot))=15 : PlaySound sProduce : keytim=10
	    gamSales(slot)=0 : albumSales(slot,gamAlbum(slot))=0 : chartPos(slot,1)=0
	    albumValue(slot,gamAlbum(slot))=(GetAlbumScore(gamAlbum(slot),0)*14)+(GetAlbumScore(gamAlbum(slot),1)*6) 
	    BookInStore()
	   EndIf
	  Else
	   PlaySound sVoid : keytim=10
	  EndIf
	 EndIf
	 ;album selection
	 If screenState=1 And keytim=0
	  If MouseDown(1) And foc=>1 And foc=<10 
	   If gamAlbum(slot)<>foc 
	    albumPhoto(slot,foc)=LoadImage("Album Covers/Career0"+slot+"/Album"+Dig$(foc,10)+".jpg")
        MaskImage albumPhoto(slot,foc),255,0,255
	   EndIf
	   gamAlbum(slot)=foc : screenState=0 : PlaySound sProduce : keytim=10
	   If albumState(slot,foc)=0 Then albumState(slot,foc)=1
	   If CountSongs(gamAlbum(slot))=0 Then albumProducing(slot,gamAlbum(slot))=1
	  EndIf
	  If KeyDown(1) Or (MouseDown(1) And foc=0) Then screenState=0 : PlaySound sMenuBack : keytim=10
	 EndIf
	 ;delete album
	 If screenState=1 And keytim=0 And foc>0
	  If (KeyDown(14) Or KeyDown(211)) And albumState(slot,foc)>0 And gamAlbum(slot)<>foc
	   PlaySound sTrash : keytim=20
	   albumProducing(slot,foc)=0
       albumRelease(slot,foc)=0
       albumTitle$(slot,foc)="Album "+album
       albumSource(slot,foc)=0
       albumState(slot,foc)=0
  	   albumValue(slot,foc)=0
  	   albumSales(slot,foc)=0
  	   For count=1 To 15
   	    songTitle$(slot,foc,count)="Track "+count
   		songPop(slot,foc,count)=1
   		songArt(slot,foc,count)=1
   		songStyle(slot,foc,count)=0
   		songTone(slot,foc,count)=3 
   		songState(slot,foc,count)=0
   		songValue(slot,foc,count)=0
   		songSales(slot,foc,count)=0
  	   Next
	  EndIf
	 EndIf
	 ;single selection
	 If screenState=2 And keytim=0
	  If MouseDown(1) And foc=>1 And foc=<14 
	   If songState(slot,gamAlbum(slot),foc)=1 And albumRelease(slot,gamAlbum(slot))<>foc And albumState(slot,gamAlbum(slot))=1 And CountSingles(gamAlbum(slot))<4
	    albumRelease(slot,gamAlbum(slot))=foc : PlaySound sProduce : keytim=10
	    gamSales(slot)=0 : songSales(slot,gamAlbum(slot),foc)=0 : chartPos(slot,1)=0
	    songValue(slot,gamAlbum(slot),foc)=(songPop(slot,gamAlbum(slot),foc)*14)+(songArt(slot,gamAlbum(slot),foc)*6)
	    BookInStore()
	   Else
	    PlaySound sVoid : keytim=10
	   EndIf
	  EndIf
	  If KeyDown(1) Or (MouseDown(1) And foc=0) Then screenState=0 : PlaySound sMenuBack : keytim=10
	 EndIf 
	EndIf
	;remove confirmer
	If foc<>5 Then confirmer=0
	
 UpdateWorld
 Next
 RenderWorld tween#

 ;DISPLAY
 TileImage gTile
 If screenState=0 Then DrawImage gLogoB,400,65 Else DrawImage gLogoB,400,45
 SetFont font(1)
 ;0. MAIN MENU
 If screenState=0
  y=130
  DrawImage gCD,317,y-5
  DrawBox(1,400,y,1,0)
  DrawOption(1,400,y,"CHANGE PROJECT","",0)
  DrawBox(2,312,y+40,1,175)
  DrawOption(2,312,y+40,"Project Name",albumTitle$(slot,gamAlbum(slot)),175)
  DrawBox(3,312,y+75,1,175)
  If albumSource(slot,gamAlbum(slot))=0 Then DrawOption(3,312,y+75,"Music Source","Compact Disc",175) 
  If albumSource(slot,gamAlbum(slot))>0 Then DrawOption(3,312,y+75,"Music Source","MP3 Pool "+Dig$(albumSource(slot,gamAlbum(slot)),10),175) 
  ;album cover
  ;If MouseX()>315 And MouseX()<485 And MouseY()>y+100 And MouseY()<y+265 Then foc=4
  DrawImage albumPhoto(slot,gamAlbum(slot)),400,y+175
  DrawBox(4,400,y+265,1,0)
  DrawOption(4,400,y+265,">>> PHOTO SHOOT >>>","",0)
  ;album issues
  If albumState(slot,gamAlbum(slot))=2 Or albumRelease(slot,gamAlbum(slot))=15
   DrawBox(5,312,y+315,1,175)
   If albumRelease(slot,gamAlbum(slot))=15 Then namer$="Album Released" Else namer$="Album Withdrawn"
   DrawOption(5,312,y+315,namer$,GetFigure$(albumSales(slot,gamAlbum(slot)))+" copies sold",175)
   DrawImage gRoyalsA,400,y+315
  Else
   DrawBox(5,400,y+315,1,0)
   If confirmer=0 Then namer$="RELEASE ALBUM" Else namer$="ARE YOU SURE?"
   DrawOption(5,400,y+315,namer$,"",0)
  EndIf
  ;single issues
  If albumRelease(slot,gamAlbum(slot))=>1 And albumRelease(slot,gamAlbum(slot))=<14 
   DrawBox(6,312,y+350,1,175)
   DrawOption(6,312,y+350,"Single Released",GetFigure$(songSales(slot,gamAlbum(slot),albumRelease(slot,gamAlbum(slot))))+" copies sold",175)
   DrawImage gRoyalsA,400,y+350
  Else
   DrawBox(6,400,y+350,1,0)
   If albumState(slot,gamAlbum(slot))=2 Or albumRelease(slot,gamAlbum(slot))=15 Or CountSingles(gamAlbum(slot))=>4 Then namer$="VIEW SINGLE SALES" Else namer$="RELEASE SINGLE"
   DrawOption(6,400,y+350,namer$,"",0)
  EndIf
  DrawBox(7,400,y+410,1,0)
  DrawOption(7,400,y+410,"<<< SAVE & EXIT <<<","",0)
  ;enter new album name
  If MouseDown(1) And keytim=0 And gotim>10 And foc=2 And albumState(slot,gamAlbum(slot))=<1 
   keytim=10 : FlushKeys()
   DrawImage gMenuBox(5),487,y+40 : Flip
   Locate 408,y+32 : Color 255,255,255
   oldTitle$=albumTitle$(slot,gamAlbum(slot))
   albumTitle$(slot,gamAlbum(slot))=Left$(Input$(""),25) 
   If albumTitle$(slot,gamAlbum(slot))="" Then albumTitle$(slot,gamAlbum(slot))=oldTitle$
  EndIf
  ;warnings
  If foc=1 And albumRelease(slot,gamAlbum(slot))>0 Then Outline("(Still promoting project!)",400,y+13,0,0,0,200,100,100)
  If foc=2 And albumState(slot,gamAlbum(slot))=2 Then Outline("(Too late to change!)",400,y+53,0,0,0,200,100,100)
  If foc=4 And albumState(slot,gamAlbum(slot))=2 Then Outline("(Too late to change!)",400,y+278,0,0,0,200,100,100)
  If foc=4 And CountSongs(gamAlbum(slot))=0 Then Outline("(No material to perform!)",400,y+278,0,0,0,200,100,100)
  If foc=5 And CountSongs(gamAlbum(slot))<8 Then Outline("("+(8-CountSongs(gamAlbum(slot)))+" more tracks needed!)",400,y+328,0,0,0,200,100,100)
  ;inst 
  Outline("LEFT CLICK on an option to configure the project...",400,580,130,130,130,255,255,255)
 EndIf
 ;1. ALBUM SELECTION
 If screenState=1
  x=400 : y=100
  For count=1 To 10
   ;monitor hotspots
   If MouseX()=>x-270 And MouseX()<x+270 And MouseY()=>y-11 And MouseY()<y+11 Then foc=count
   If foc=count Then DrawImage gTracker,x-2,y
   ;highlight name box
   If foc=count
    DrawImage gMenuBox(1),x-185,y
    Color 255,255,255 : Text x-259,y-1,count+".",1,1
    Outline(albumTitle$(slot,count),x-185,y-1,255,255,255,50,50,255)
   Else
    DrawImage gMenuBox(2),x-185,y
    Color 170,170,170 : Text x-259,y-1,count+".",1,1
    Outline(albumTitle$(slot,count),x-185,y-1,120,120,120,0,0,150)
   EndIf
   ;qualities
   DrawImage gStars(GetAlbumScore(count,0)),x-42,y
   DrawImage gHearts(GetAlbumScore(count,1)),x+47,y
   ;highlight style box
   If foc=count
    DrawImage gMenuBox(5),x+180,y : r=255 : g=255 : b=255
   Else
    DrawImage gMenuBox(6),x+180,y : r=180 : g=180 : b=180
   EndIf
   namer$="UNFINISHED"
   If CountSongs(count)=>8 Then namer$="UNRELEASED"
   If albumState(slot,count)=2 Then namer$=GetFigure$(albumSales(slot,count))+" copies sold"
   Outline(namer$,x+180,y-1,0,0,20,r,g,b)
   ;blackout
   If albumState(slot,count)=0 
    DrawImage gBlackout,x-2,y-1 
    If foc=count And gamAlbum(slot)<>count Then Outline(">>> CLICK TO START ON THIS ALBUM <<<",x,y,0,0,0,255,200,0)
   EndIf
   ;increment
   y=y+46
  Next
  DrawBox(0,400,570,1,0)
  DrawOption(0,400,570,"<<< CANCEL <<<","",0)
 EndIf
 ;2. SINGLE SELECTION
 If screenState=2
  x=400 : y=99
  ;run through tracks
  For count=1 To 14
   DrawTrack(count,x,y,2)
   y=y+34
  Next
  ;summarise tracks left
  remainder=4-CountSingles(gamAlbum(slot))
  If albumRelease(slot,gamAlbum(slot))>0 And songState(slot,gamAlbum(slot),albumRelease(slot,gamAlbum(slot)))=1 
   remainder=remainder-1 ;account for current
  EndIf
  If remainder>0 
   x=540
   For count=1 To remainder
    DrawImage gCD,x,45 : x=x+25
   Next
  EndIf
  DrawBox(0,400,580,1,0)
  DrawOption(0,400,580,"<<< EXIT <<<","",0)
 EndIf
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect 
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then GetShot()

Wend
If go=1 Then PlaySound sMenuGo Else PlaySound sMenuBack
;photo shoot
If go=1 And foc=4 Then screen=13 : screenAgenda=4
;save & exit
If go=-1 Or foc=7 Then SaveProgress() : screen=8
End Function

;////////////////////// ??. FINANCES /////////////////////////////
Function Finances(task)
;calculate cast
For count=1 To 5
 pChar(count)=0 : pCut(count)=0 : pPaid(count)=0
Next
pChar(1)=gamStar(slot)
For count=2 To 5
 For cyc=1 To 5
  char=gamChar(slot,cyc)
  If char>0 And char<>pChar(1) And char<>pChar(2) And char<>pChar(3) And char<>pChar(4) And char<>pChar(5)
   pChar(count)=char
  EndIf
 Next
Next
;calculate prices
gamPrice=0
If task=1 And albumRelease(slot,gamAlbum(slot))<15 Then gamPrice=2
If task=1 And albumRelease(slot,gamAlbum(slot))=15 Then gamPrice=CountSongs(gamAlbum(slot))+2
If no_songs<1 Then no_songs=1
If task=2 Then gamPrice=no_songs*5
;calculate income
gamIncome=0 : gamIncomePaid=0
If task=1 And albumRelease(slot,gamAlbum(slot))<15 Then gamIncome=gamSales(slot)*gamPrice ;single sales
If task=1 And albumRelease(slot,gamAlbum(slot))=15 Then gamIncome=gamSales(slot)*gamPrice ;album sales
If task=2 Then gamIncome=gamAttendance(slot)*gamPrice ;ticket sales
If task=3 Then gamIncome=gamEndorsements(slot) ;endorsements
gamIncome=RoundOff(gamIncome,100)
;calculate cuts
If task=1 Then pCut(1)=(gamIncome/100)*charRoyalsA(pChar(1))
If task=2 Then pCut(1)=(gamIncome/100)*charRoyalsB(pChar(1))
If task=3 Then pCut(1)=(gamIncome/100)*charRoyalsC(pChar(1))
For cyc=2 To 5 
 If pChar(cyc)>0
  If task=1 Then pCut(cyc)=(pCut(1)/100)*charRoyalsA(pChar(cyc))
  If task=2 Then pCut(cyc)=(pCut(1)/100)*charRoyalsB(pChar(cyc))
  If task=3 Then pCut(cyc)=(pCut(1)/100)*charRoyalsC(pChar(cyc))
 EndIf
Next
oldBank=gamBank(slot)
;frame rating
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
go=0 : gotim=0 : keytim=10 : foc=0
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
	 If KeyDown(1) Or MouseDown(1) 
	  If foc=7 Then go=-1
     EndIf	
	EndIf
	
	;PROCESS
	;attain default income
	If foc=0 And gotim>20 And keytim=0
	 If gamIncomePaid<gamIncome Then gamIncomePaid=gamIncomePaid+GetRanger(gamIncome) : PlaySound sMenuBrowse : keytim=3
	 If gamIncomePaid=>gamIncome Then gamIncomePaid=gamIncome : foc=foc+1 : PlaySound sCash : keytim=30
	EndIf
	;attain player incomes
	For cyc=1 To 5
	 If foc=cyc And gotim>20 And keytim=0
	  If pPaid(cyc)<pCut(cyc)
	   If cyc=1 Then gamIncomePaid=gamIncomePaid-GetRanger(pCut(cyc))
	   If cyc>1 Then pPaid(1)=pPaid(1)-GetRanger(pCut(cyc))
	   If gamIncomePaid<0 Then gamIncomePaid=0
	   If pPaid(1)<0 Then pPaid(1)=0
	   pPaid(cyc)=pPaid(cyc)+GetRanger(pCut(cyc))
	   PlaySound sMenuBrowse : keytim=3
	  EndIf
	  If pPaid(cyc)=>pCut(cyc) 
	   pPaid(cyc)=pCut(cyc) : foc=foc+1 : keytim=30
	   If pPaid(cyc)>0 Then PlaySound sCash
	  EndIf
	 EndIf
	Next 
	;add to bank
	If foc=6 And gotim>20 And keytim=0
	 If gamBank(slot)<oldBank+pPaid(1) Then gamBank(slot)=gamBank(slot)+GetRanger((oldBank+pPaid(1))-oldBank) : PlaySound sMenuBrowse : keytim=3
	 If gamBank(slot)=>oldBank+pPaid(1) Then gamBank(slot)=oldBank+pPaid(1) : foc=foc+1 : PlaySound sCash : keytim=30
	EndIf 
	;speed up
	If (KeyDown(1) Or MouseDown(1)) And foc<7 And keytim>1 Then keytim=1
	
 UpdateWorld
 Next
 RenderWorld tween#

 ;DISPLAY
 TileImage gTile
 DrawImage gLabel(label),400,65
 SetFont font(1)
 If foc=>1 And foc=<5 And pChar(foc)>0 DrawProfile(pChar(foc),170,25,0)
 If foc=>6 Then DrawGamProfile(gamStar(slot),170,25,0)
 ;ORIGINAL INFO
 ;cd sales
 If task=1
  If albumRelease(slot,gamAlbum(slot))=15 Then header$="Album Sales:" Else header$="Single Sales:"
  seller$=GetFigure$(gamSales(slot))+" x $"+gamPrice
 EndIf
 ;ticket sales
 If task=2
  header$="Ticket Sales:"
  seller$=GetFigure$(gamAttendance(slot))+" x $"+gamPrice
 EndIf
 ;endorsements
 If task=3
  header$="Endorsements:"
  seller$="$"+GetFigure$(gamEndorsements(slot))
 EndIf
 ;display
 y=165
 If foc=<1
  DrawImage gMenuBox(3),338,y : DrawImage gMenuBox(7),462,y
  Outline(header$,338,y-1,255,255,255,50,50,255)
  Outline(seller$,462,y-1,0,0,0,255,255,255)
 Else
  DrawImage gMenuBox(4),338,y : DrawImage gMenuBox(8),462,y
  Outline(header$,338,y-1,120,120,120,0,0,150)
  Outline(seller$,462,y-1,0,0,0,180,180,180)
 EndIf
 ;icons
 If task=1 Then DrawImage gRoyalsA,400,y 
 If task=2 Then DrawImage gRoyalsB,400,y 
 If task=3 Then DrawImage gRoyalsC,400,y 
 ;magic number
 SetFont font(2)
 If foc=<1 
  Outline("$"+GetFigure$(gamIncomePaid),400,y+25,80,80,80,250,200,0)
 Else
  Outline("$"+GetFigure$(gamIncomePaid),400,y+25,130,130,130,250,250,130)
 EndIf
 ;CHARACTER BOXES
 SetFont font(1)
 pX#(1)=400 : pY#(1)=335
 pX#(2)=125 : pY#(2)=430
 pX#(3)=280 : pY#(3)=490
 pX#(4)=520 : pY#(4)=490
 pX#(5)=675 : pY#(5)=430
 For cyc=1 To 5
  ;highlight line
  If cyc=1
   If foc=1 Then DrawLine(400,200,pX#(1),pY#(1))
   If foc>1 And foc=<5 Then DrawLine(pX#(1),pY#(1),pX#(foc),pY#(foc)) 
   If foc=6 Then DrawLine(pX#(1),pY#(1),610,110)
  EndIf
  If foc=cyc Then DrawImage gHighlighter,pX#(cyc),pY#(cyc)
  ;boxing
  If foc=cyc Or (cyc=1 And foc>0) 
   DrawImage gMenuBox(1),pX#(cyc),pY#(cyc)
   r1=255 : g1=255 : b1=255 : r2=50 : g2=50 : b2=255
  Else
   DrawImage gMenuBox(2),pX#(cyc),pY#(cyc)
   r1=120 : g1=120 : b1=120 : r2=0 : g2=0 : b2=150
  EndIf
  If pChar(cyc)=0 Then Outline("EMPTY",pX#(cyc),pY#(cyc),r1,g1,b1,r2,g2,b2)
  If pChar(cyc)>0 
   Outline(charName$(pChar(cyc)),pX#(cyc),pY#(cyc),r1,g1,b1,r2,g2,b2)
   DrawImage charPhoto(pChar(cyc)),pX#(cyc),pY#(cyc)-70
   If charVacant(pChar(cyc))>0 Then DrawVacancy(pChar(cyc),pX#(cyc),pY#(cyc)) ;vacancy
   ;finances
   If cyc=<foc
    If task=1 Then cutter$=charRoyalsA(pChar(cyc))
    If task=2 Then cutter$=charRoyalsB(pChar(cyc))
    If task=3 Then cutter$=charRoyalsC(pChar(cyc))
    If foc=cyc Or (cyc=1 And foc>0) 
     Outline(cutter$+"% =",pX#(cyc)-25,pY#(cyc)+22,100,150,100,175,250,170)
     OutlineStraight("$"+GetFigure$(pPaid(cyc)),pX#(cyc)-5,pY#(cyc)+22,80,80,80,250,200,0)
    Else
     Outline(cutter$+"% =",pX#(cyc)-25,pY#(cyc)+22,180,180,180,80,120,80)
     OutlineStraight("$"+GetFigure$(pPaid(cyc)),pX#(cyc)-5,pY#(cyc)+22,130,130,130,250,250,130)
    EndIf
   EndIf
  EndIf ;if character exists
 Next
 ;inst
 If foc=7 Then Outline(">>> CLICK or ESCAPE to proceed >>>",400,580,130,130,130,255,255,255)
 ;cursor
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip 
 ;screenshot (F12)
 If KeyHit(88) Then GetShot()

Wend
;increment sales
gamIncome=0 : release=albumRelease(slot,gamAlbum(slot))
If task=1 And release<15 Then songSales(slot,gamAlbum(slot),release)=songSales(slot,gamAlbum(slot),release)+gamSales(slot)
If task=1 And release=15 Then albumSales(slot,gamAlbum(slot))=albumSales(slot,gamAlbum(slot))+gamSales(slot)
;proceed
PlaySound sMenuGo
SaveProgress()
End Function

;//////////////////////////////////// FUNCTIONS //////////////////////////////////

;DRAW BAND'S PROFILE
Function DrawGamProfile(char,x,y,scheme)
 ;ascertain colours
 If scheme=0 Then r1=255 : g1=255 : b1=255 : r2=0 : g2=0 : b2=0 ;white background
 If scheme=1 Then r1=0 : g1=0 : b1=0 : r2=255 : g2=255 : b2=255 ;3D background
 ;<<<<<<<<< LEFT HAND SIDE <<<<<<<<<
 ;band preview
 spot=1
 For count=1 To labSize(charLabel(char))
  member=labRoster(charLabel(char),count)
  If charBand(member)=charBand(char) And member<>char And spot<5
   spot=spot+1
   If spot=5 Then DrawImage charPhoto(member),x-90,y+35
   If spot=4 Then DrawImage charPhoto(member),x-140,y+35
   If spot=3 Then DrawImage charPhoto(member),x-100,y+34
   If spot=2 Then DrawImage charPhoto(member),x-130,y+34   
  EndIf
 Next
 ;photo & name
 Color 0,130,250 : Line x-56,y+8,x+66,y+8
 Color 190,190,190 : Line x-58,y+9,x+68,y+9
 Color 0,0,130 : Line x-60,y+10,x+70,y+10
 DrawImage charPhoto(char),x-115,y+36
 SetFont font(2)
 Outline(ArtistName$(char),x+5,y,r1,g1,b1,0,0,180)
 ;headers A
 SetFont font(1)
 OutlineStraight("Popularity:",x-83,y+21,r1,g1,b1,0,0,200)
 OutlineStraight("Reputation:",x-87,y+36,r1,g1,b1,0,0,200)
 OutlineStraight("Attitude:",x-71,y+51,r1,g1,b1,0,0,200)
 OutlineStraight("Happiness:",x-84,y+66,r1,g1,b1,0,0,200)
 ;data A
 Outline(AssessPop(),x-10,y+21,r1,g1,b1,r2,g2,b2)
 Outline(AssessRep(),x-10,y+36,r1,g1,b1,r2,g2,b2)
 Outline(AssessAtt(),x-10,y+51,r1,g1,b1,r2,g2,b2)
 Outline(AssessHap(),x-10,y+66,r1,g1,b1,r2,g2,b2)
 ;headers B
 OutlineStraight("Production:",x+18,y+21,r1,g1,b1,0,0,200)
 OutlineStraight("Writing:",x+38,y+36,r1,g1,b1,0,0,200)
 OutlineStraight("Performance:",x+5,y+51,r1,g1,b1,0,0,200)
 OutlineStraight("Talent:",x+45,y+66,r1,g1,b1,0,0,200)
 ;data B
 Outline(AssessPro(),x+95,y+21,r1,g1,b1,r2,g2,b2)
 Outline(AssessWri(),x+95,y+36,r1,g1,b1,r2,g2,b2)
 Outline(AssessPer(),x+95,y+51,r1,g1,b1,r2,g2,b2)
 Outline(AssessTal(),x+95,y+66,r1,g1,b1,r2,g2,b2)
 ;role
 OutlineStraight("Band:",x-53,y+85,r1,g1,b1,0,0,200)
 If charBandSize(char)>0 Then OutlineStraight(charBandSize(char)+" members",x-17,y+85,r1,g1,b1,r2,g2,b2)
 If charBandSize(char)=0 Then OutlineStraight("Solo Artist",x-17,y+85,r1,g1,b1,r2,g2,b2)
 ;>>>>>>>>>> RIGHT HAND SIDE >>>>>>>>>
 ;bank roll
 Color 0,130,250 : Line x+380,y+23,x+500,y+23
 Color 190,190,190 : Line x+382,y+24,x+502,y+24
 Color 0,0,130 : Line x+384,y+25,x+504,y+25
 SetFont font(2)
 If gamIncome>0 And foc=6 
  Outline("$"+GetFigure$(gamBank(slot)),x+440,y+15,80,80,80,250,200,0)
 Else
  If scheme=0 Then outR=130 : outG=130 : outB=130
  If scheme=1 Then outR=0 : outG=0 : outB=0
  Outline("$"+GetFigure$(gamBank(slot)),x+440,y+15,outR,outG,outB,250,250,130)
 EndIf
 If gamBank(slot)=<0 Then Outline("$"+GetFigure$(gamBank(slot)),x+440,y+15,80,0,0,200,0,0)
 ;royalty icons
 DrawImage gRoyalsA,x+439,y+77
 DrawImage gRoyalsB,x+467,y+77
 DrawImage gRoyalsC,x+496,y+77
 ;headers
 SetFont font(1)
 OutlineStraight("Label:",x+392,y+36,r1,g1,b1,0,0,200)
 OutlineStraight("Contract:",x+372,y+51,r1,g1,b1,0,0,200)
 OutlineStraight("Royalties:",x+369,y+71,r1,g1,b1,0,0,200)
 ;data
 OutlineStraight(labName$(charLabel(char)),x+430,y+36,r1,g1,b1,r2,g2,b2)
 OutlineStraight(charContract(char)+" weeks",x+430,y+51,r1,g1,b1,r2,g2,b2)
 Outline(charRoyalsA(char)+"%",x+441,y+66,r1,g1,b1,130,130,130)
 Outline(charRoyalsB(char)+"%",x+468,y+66,r1,g1,b1,110,110,110)
 Outline(charRoyalsC(char)+"%",x+495,y+66,r1,g1,b1,90,90,90) 
End Function

;DRAW CHARACTER PROFILE
Function DrawProfile(char,x,y,scheme)
 ;ascertain colours
 If scheme=0 Then r1=255 : g1=255 : b1=255 : r2=0 : g2=0 : b2=0 ;white background
 If scheme=1 Then r1=0 : g1=0 : b1=0 : r2=255 : g2=255 : b2=255 ;3D background
 ;<<<<<<<<< LEFT HAND SIDE <<<<<<<<<
 ;photo & name
 Color 0,130,250 : Line x-56,y+8,x+66,y+8
 Color 190,190,190 : Line x-58,y+9,x+68,y+9
 Color 0,0,130 : Line x-60,y+10,x+70,y+10
 If char>0 Then DrawImage charPhoto(char),x-115,y+36
 SetFont font(2)
 Outline(charName$(char),x+5,y,r1,g1,b1,0,0,180)
 ;headers A
 SetFont font(1)
 OutlineStraight("Popularity:",x-83,y+21,r1,g1,b1,0,0,200)
 OutlineStraight("Reputation:",x-87,y+36,r1,g1,b1,0,0,200)
 OutlineStraight("Attitude:",x-71,y+51,r1,g1,b1,0,0,200)
 OutlineStraight("Happiness:",x-84,y+66,r1,g1,b1,0,0,200)
 ;data A
 GetStatColour(charPop(char),charOldPop(char),scheme)
 Outline(charPop(char),x-10,y+21,r1,g1,b1,ColorRed(),ColorGreen(),ColorBlue())
 GetStatColour(charRep(char),charOldRep(char),scheme)
 Outline(charRep(char),x-10,y+36,r1,g1,b1,ColorRed(),ColorGreen(),ColorBlue())
 GetStatColour(charAtt(char),charOldAtt(char),scheme)
 Outline(charAtt(char),x-10,y+51,r1,g1,b1,ColorRed(),ColorGreen(),ColorBlue())
 GetStatColour(charHap(char),charOldHap(char),scheme)
 Outline(charHap(char),x-10,y+66,r1,g1,b1,ColorRed(),ColorGreen(),ColorBlue())
 ;headers B
 OutlineStraight("Production:",x+18,y+21,r1,g1,b1,0,0,200)
 OutlineStraight("Writing:",x+38,y+36,r1,g1,b1,0,0,200)
 OutlineStraight("Performance:",x+5,y+51,r1,g1,b1,0,0,200)
 OutlineStraight("Talent:",x+45,y+66,r1,g1,b1,0,0,200)
 ;data B
 GetStatColour(charPro(char),charOldPro(char),scheme)
 Outline(charPro(char),x+95,y+21,r1,g1,b1,ColorRed(),ColorGreen(),ColorBlue())
 GetStatColour(charWri(char),charOldWri(char),scheme) 
 Outline(charWri(char),x+95,y+36,r1,g1,b1,ColorRed(),ColorGreen(),ColorBlue())
 GetStatColour(charPer(char),charOldPer(char),scheme)
 Outline(charPer(char),x+95,y+51,r1,g1,b1,ColorRed(),ColorGreen(),ColorBlue())
 GetStatColour(charTal(char),charOldTal(char),scheme)
 Outline(charTal(char),x+95,y+66,r1,g1,b1,ColorRed(),ColorGreen(),ColorBlue())
 ;role
 OutlineStraight("Role:",x-49,y+85,r1,g1,b1,0,0,200)
 OutlineStraight(textRole$(charRole(char)),x-17,y+85,r1,g1,b1,r2,g2,b2)
 ;>>>>>>>>>> RIGHT HAND SIDE >>>>>>>>>
 ;band preview
 If charBand(char)>0 And charBandSize(charBand(char))>1
  spot=1
  For count=1 To labSize(charLabel(char))
   member=labRoster(charLabel(char),count)
   If charBand(member)=charBand(char) And member<>charBand(member) And spot<5
    spot=spot+1
    If spot=5 Then DrawImageRect charPhoto(member),555,124,0,0,70,52
    If spot=4 Then DrawImageRect charPhoto(member),515,124,0,0,70,52
    If spot=3 Then DrawImageRect charPhoto(member),525,123,0,0,70,52 
    If spot=2 Then DrawImageRect charPhoto(member),545,123,0,0,70,52    
   EndIf
  Next
  DrawImageRect charPhoto(charBand(char)),535,125,0,0,70,52
 EndIf
 ;royalty icons
 DrawImage gRoyalsA,x+439,y+57
 DrawImage gRoyalsB,x+467,y+57
 DrawImage gRoyalsC,x+496,y+57
 ;headers
 OutlineStraight("Age:",x+401,y+16,r1,g1,b1,0,0,200)
 OutlineStraight("Contract:",x+372,y+31,r1,g1,b1,0,0,200)
 OutlineStraight("Royalties:",x+369,y+51,r1,g1,b1,0,0,200)
 OutlineStraight("Band:",x+394,y+80,r1,g1,b1,0,0,200)
 ;data
 OutlineStraight(charAge(char)+" years",x+430,y+16,r1,g1,b1,r2,g2,b2)
 OutlineStraight(charContract(char)+" weeks",x+430,y+31,r1,g1,b1,r2,g2,b2)
 Outline(charRoyalsA(char)+"%",x+441,y+46,r1,g1,b1,130,130,130)
 Outline(charRoyalsB(char)+"%",x+468,y+46,r1,g1,b1,110,110,110)
 Outline(charRoyalsC(char)+"%",x+495,y+46,r1,g1,b1,90,90,90) 
 If charBand(char)>0 And charBandSize(charBand(char))>1 Then OutlineStraight(charBandName$(charBand(char)),x+430,y+80,r1,g1,b1,r2,g2,b2)
 If charBand(char)=0 Or charBandSize(charBand(char))=<1 Then OutlineStraight("Solo Artist",x+430,y+80,r1,g1,b1,r2,g2,b2)
End Function

;GET STAT COLOUR
Function GetStatColour(current,old,scheme)
 ;default colours
 If scheme=0 Then Color 0,0,0
 If scheme=1 Then Color 255,255,255
 ;higher or lower
 If game=1
  If current>old Then Color 0,180,0
  If current<old Then Color 180,0,0
 EndIf
End Function

;DRAW VACANT BLOCK
Function DrawVacancy(char,x,y)
 DrawImage gAbsent,x,y-60
 SetFont font(5)
 Outline(charVacant(char),x,y-61,100,0,0,220,0,0)
 SetFont font(1)
 Outline("ABSENT",x,y-85,100,50,50,250,170,170)
 If charVacant(char)>1 Then namer$="WEEKS" Else namer$="WEEK"
 Outline(namer$,x,y-35,100,50,50,250,170,170)
End Function

;PLOT BOLD LINE
Function DrawLine(startX,startY,endX,endY)
 Color 0,0,0
 Line startX-1,startY,endX-1,endY
 Line startX+1,startY,endX+1,endY
 Line startX,startY-1,endX,endY-1 
 Line startX,startY+1,endX,endY+1
 Color 255,180,0
 Line startX,startY,endX,endY
End Function

;DRAW LABEL PROFILE
Function DrawLabelProfile(cyc,x,y,scheme)
 ;ascertain colours
 If scheme=0 Then r1=255 : g1=255 : b1=255 : r2=0 : g2=0 : b2=0 ;white background
 If scheme=1 Then r1=0 : g1=0 : b1=0 : r2=255 : g2=255 : b2=255 ;3D background
 ;photo & name
 Color 0,130,250 : Line x-56,y+8,x+66,y+8
 Color 190,190,190 : Line x-58,y+9,x+68,y+9
 Color 0,0,130 : Line x-60,y+10,x+70,y+10
 If labOwner(cyc)>0 Then DrawImage charPhoto(labOwner(cyc)),x-95,y+36
 SetFont font(2)
 Outline(labName$(cyc),x+5,y,r1,g1,b1,0,0,180)
 ;headers
 SetFont font(1)
 OutlineStraight("Bank:",x-33,y+21,r1,g1,b1,0,0,200)
 OutlineStraight("Popularity:",x-63,y+36,r1,g1,b1,0,0,200)
 OutlineStraight("Reputation:",x-67,y+51,r1,g1,b1,0,0,200)
 OutlineStraight("Roster:",x-43,y+66,r1,g1,b1,0,0,200)
 OutlineStraight("Owner:",x-42,y+85,r1,g1,b1,0,0,200) 
 ;data
 OutlineStraight("$"+GetFigure$(labBank(cyc)),x+2,y+21,r1,g1,b1,r2,g2,b2)
 Outline(labPop(cyc),x+10,y+36,r1,g1,b1,r2,g2,b2)
 Outline(labRep(cyc),x+10,y+51,r1,g1,b1,r2,g2,b2)
 OutlineStraight(labSize(cyc)+" artists",x+3,y+66,r1,g1,b1,r2,g2,b2)
 If labOwner(cyc)=0 Then OutlineStraight("Vacant",x+3,y+85,r1,g1,b1,r2,g2,b2)
 If labOwner(cyc)>0 Then OutlineStraight(charName$(labOwner(cyc)),x+3,y+85,r1,g1,b1,r2,g2,b2)
End Function

;DRAW OPTION BOX
Function DrawBox(box,x,y,size,width)
 If size=0 Then extra=2 : hotspot=65
 If size=1 Then extra=0 : hotspot=90
 ;hotspot
 If box=>0 And foc<>99 And MouseX()=>x-hotspot And MouseX()<(x+hotspot)+width And MouseY()=>y-12 And MouseY()<y+12 Then foc=box
 If screen=16 Then slot=foc
 ;left box (red)
 If foc=box Or box=-1 Then DrawImage gMenuBox(1+extra),x,y Else DrawImage gMenuBox(2+extra),x,y
 ;right box (grey)
 If width>0
  x=x+width
  If foc=box Or box=-1 Then DrawImage gMenuBox(5+extra),x,y Else DrawImage gMenuBox(6+extra),x,y
 EndIf
 ;EDITOR WARNINGS
 ;data blocks
 If foc=box And screen=2 And page=1
  If (foc=>2 And foc=<10) Or foc=12 Or foc=13 Or foc=17 
   If blockData=1 Then warnX=x-(width/2) : warnY=y+13 : warning$="(This value is beyond your control)"
  EndIf
  If foc=11 And blockDemean=1 Then warnX=x-(width/2) : warnY=y+13 : warning$="(This value is beyond your control)"
  If foc=14 And blockRole=1 Then warnX=x-(width/2) : warnY=y+13 : warning$="(This value is beyond your control)"
 EndIf
 ;image blocks
 If foc=box And screen=2 And page=2
  If foc=1 Or foc=7 
   If blockImage=1 Then warnX=x-(width/2) : warnY=y+13 : warning$="(This value is beyond your control)"
  EndIf
  If foc=8 Or foc=9 Or foc=10 
   If blockCostume=1 Then warnX=x-(width/2) : warnY=y+13 : warning$="(This value is beyond your control)"
  EndIf
 EndIf
End Function

;DRAW OPTION TEXT
Function DrawOption(box,x,y,scriptA$,scriptB$,width)
 ;left text
 If foc=box Or box=-1
  Outline(scriptA$,x,y-1,255,255,255,50,50,255)
 Else
  Outline(scriptA$,x,y-1,120,120,120,0,0,150)
 EndIf
 ;right text
 If width>0
  If foc=box Or box=-1 Then r=255 : g=255 : b=255 Else r=180 : g=180 : b=180
  Outline(scriptB$,x+width,y-1,0,0,20,r,g,b)
 EndIf
End Function

;LOADING DISPLAY
Function Loader(header$,script$)
 ;intro loader
 If screen=0
  SetFont font(1)
  DrawImage gMenuBox(1),313,430
  Outline(header$,313,429,255,255,255,50,50,255)
  DrawImage gMenuBox(5),487,430
  Outline(script$,487,429,0,0,20,255,255,255)
  Flip
 EndIf 
 ;in-game loader
 If screen>0
  Cls
   TileImage gTile
   DrawImage gLogoA,400,260
   SetFont font(1)
   DrawImage gMenuBox(1),313,495
   Outline(header$,313,494,255,255,255,50,50,255)
   DrawImage gMenuBox(5),487,495
   Outline(script$,487,494,0,0,20,255,255,255)
  Flip
 EndIf
End Function

;RESOLUTION X FIX
Function rX#(value#)
 orig#=800.0
 If currRes=0 Then factor#=orig#/320.0
 If currRes=1 Then factor#=orig#/640.0
 If currRes=3 Then factor#=orig#/1024.0
 If currRes=4 Then factor#=orig#/1280.0
 newX#=value#/factor#
 If currRes=2 Then newX#=value#
 Return newX#
End Function

;RESOLUTION Y FIX
Function rY#(value#)
 orig#=600.0
 If currRes=0 Then factor#=orig#/240.0
 If currRes=1 Then factor#=orig#/480.0
 If currRes=3 Then factor#=orig#/768.0
 If currRes=4 Then factor#=orig#/1024.0
 newY#=value#/factor#
 If currRes=2 Then newY#=value#
 Return newY#
End Function

;GET SCREENSHOT
Function GetShot()   
 PlaySound sCamera
 screenshot=CreateImage(GraphicsWidth(),GraphicsHeight())
 GrabImage screenshot,GraphicsWidth()/2,GraphicsHeight()/2
 temp=MilliSecs()/10
 If game=1 
  SaveImage(screenshot,"Photo Album/"+ArtistName$(gamStar(slot))+" ("+Left$(textMonth(gamMonth(slot)),3)+" "+gamYear(slot)+") - "+temp+".bmp")
 EndIf
 If game=0 
  SaveImage(screenshot,"Photo Album/Screenshot - "+temp+".bmp")
 EndIf
End Function