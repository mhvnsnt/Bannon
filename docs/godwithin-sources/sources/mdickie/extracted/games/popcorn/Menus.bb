;//////////////////////////////////////////////////////////////////////////////
;--------------------------- POPCORN: MENU SCREENS ----------------------------
;//////////////////////////////////////////////////////////////////////////////

;------------------------------------------------------------------------
;////////////////////// 2. STUDIO SELECTION /////////////////////////////
;------------------------------------------------------------------------
Function SelectStudio()
;unlocking issues
If fedUnlocked(1)=1 And fedUnlocked(2)=1 And fedUnlocked(3)=1 And fedUnlocked(4)=1
 fedUnlocked(5)=1 : fedUnlocked(6)=1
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
	
	;timers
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
	  ;studio block
	  If fedUnlocked(foc)=0 And screenAgenda=1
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
	  ;restore default data
	  Loader("Please Wait","Resetting World")
	  LoadWorld()
	  LoadChars()
	  ;preserve careers
	  For cyc=1 To 3  
	   For count=1 To 8
	    If gamCrew(cyc,count)>0 And charStudio(gamCrew(cyc,count))<>gamStudio(cyc) 
	     If fedSize(gamStudio(cyc))<fedLimit Then Trade(gamCrew(cyc,count),gamStudio(cyc))
	     If fedSize(gamStudio(cyc))=>fedLimit Then Trade(gamCrew(cyc,count),6)
	    EndIf
	   Next
	  Next
	  ;save changes
	  SaveWorld()
	  SaveChars()
	  PlaySound sTrash : confirmer=0 : keytim=10
	 EndIf
	EndIf
	;reset confirmer
	If foc<>7 Then confirmer=0
	
	;FIDDLES
	If keytim=0
	 ;lock reset
	 If KeyDown(29) And KeyDown(19)
	  PlaySound sTrash : keytim=10
	  For count=1 To 6
	   fedUnlocked(count)=0
	  Next
	 EndIf
	 ;unlock cheat!
	 If KeyDown(24) And KeyDown(25) And KeyDown(46)
	  PlaySound sPopReact(5) : keytim=10
	  For count=1 To 6
	   fedUnlocked(count)=1
	  Next
	 EndIf 
	 ;reset contracts
	 If KeyDown(29) And KeyDown(46)
	  PlaySound sPaper : keytim=10
      For char=1 To no_chars
       ResetOldValues(char)
       If CrewMember(char,0)=0 Then GetNewContract(char)
       If char=fedOwner(charStudio(char)) Then charContract(char)=50
      Next 
	 EndIf
	EndIf
	
 UpdateWorld
 Next
 RenderWorld tween#

 ;DISPLAY
 TileImage gTile
 DrawImage gLogo(2),400,65
 ;BOXING
 SetFont font(1)
 x=160 : y=260
 For cyc=1 To 6
  If MouseX()=>x-70 And MouseX()<x+70 And MouseY()=>y-80 And MouseY()<y+12 Then foc=cyc
  DrawImage gStudio(cyc),x,y-54
  DrawOption(cyc,x,y,fedName$(cyc),"",0,0)
  ;owner
  If fedOwner(cyc)>0 And (fedUnlocked(cyc)=1 Or screenAgenda<>1)
   DrawImage charPhoto(fedOwner(cyc)),x-75,y-68
  EndIf
  ;blocked
  If fedUnlocked(cyc)=0 And screenAgenda=1 
   DrawImage gStudio(0),x,y-54
   DrawImage gMenu(0),x,y
   If flashTim>20 And cyc=<4
    Outline("UNLOCK BY ATTAINING",x,y-65,50,100,50,175,250,170)
    Outline("A NUMBER ONE MOVIE",x,y-40,50,100,50,175,250,170)
   EndIf
   If flashTim>20 And cyc=>5
    Outline("UNLOCK BY UNLOCKING",x,y-65,100,100,50,255,200,150)
    Outline("ALL OTHER ROSTERS",x,y-40,100,100,50,255,200,150)
   EndIf
  EndIf 
  ;preserve location
  If foc=cyc Then focX=x : focY=y
  x=x+240
  If x>700 Then y=y+170 : x=160
 Next
 ;proceed
 If screenAgenda=1
  If confirmer=1 Then namer$="ARE YOU SURE?" Else namer$="RESET WORLD"
  DrawOption(7,400,510,namer$,"",0,0)
 EndIf
 DrawOption(0,400,550,"<<< EXIT <<<","",0,0)
 ;inst
 ;Outline("Please select a studio to access their roster...",400,580,130,130,130,255,255,255)
 ;enter new name
 If KeyDown(14) Or KeyDown(211) 
  If screenAgenda=1 And foc=>1 And foc=<6 And keytim=0 And gotim>10
   keytim=10 : FlushKeys()
   DrawImage gMenu(1),focX,focY : Flip
   Locate focX-78,focY-8 : Color 0,0,0
   oldTitle$=fedName$(foc)
   fedName$(foc)=Left$(Input$(""),20) 
   If fedName$(foc)="" Then fedName$(foc)=oldTitle$
  EndIf
 EndIf
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip 
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
If foc>0 Then fed=foc
If go=-1 Then PlaySound sMenuBack Else PlaySound sMenuGo
If screenAgenda=1 ;editing
 If go=-1 Then screen=1
 If go=1 Then screen=3
EndIf
If screenAgenda=2 ;buying
 If go=-1 Then screen=4
 If go=1 Then screen=3
EndIf
End Function

;------------------------------------------------------------------------
;////////////////////// 3. SELECT CHARACTER /////////////////////////////
;------------------------------------------------------------------------
Function SelectCharacter()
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
	
	;timers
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
	 If go=1 And CharAvailable(fedRoster(fed,foc))=0
	  If keytim=0 Then PlaySound sVoid : keytim=10
	  go=0
	 EndIf 
	EndIf
	
	;assess roster
    no_slots=fedSize(fed)
    If screenAgenda=1 And fedSize(fed)<fedLimit And no_chars<charLimit
     no_slots=fedSize(fed)+1
     charName$(no_chars+1)="~~~ NEW ~~~"
     fedRoster(fed,fedSize(fed)+1)=no_chars+1
    EndIf
	
	;ROSTER FIDDLES
	If keytim=0 And gotim>20 And foc>0
	 ;move talent
	 If screenAgenda=1
	  If fedSize(fed)>3 And foc=<fedSize(fed) And CrewMember(fedRoster(fed,foc),0)=0
	   For count=1 To 6
	    If KeyDown(count+1) And fedSize(count)<fedLimit And fed<>count 
	     PlaySound sSwitch : keytim=20
	     Trade(fedRoster(fed,foc),count)
	    EndIf
	   Next 
	  EndIf
	  ;assign new owner
	  If KeyDown(57) And foc=<fedSize(fed) And CrewMember(fedRoster(fed,foc),0)=0
	   fedOwner(fed)=fedRoster(fed,foc) : PlaySound sMenuGo : keytim=10 
	  EndIf
	 EndIf
	 ;CLONING
	 ;initiate
	 If MouseDown(2) And foc=<fedSize(fed) And cloner=0 ;And CrewMember(fedRoster(fed,foc),0)=0
	  cloner=foc : PlaySound sMenuGo : keytim=6
	 EndIf
	 ;cancel
	 If MouseDown(2) And cloner=foc And keytim=0 Then cloner=0 : PlaySound sMenuBack : keytim=6
	 ;proceed
	 If MouseDown(2) And cloner>0 And cloner<>foc And keytim=0 And CrewMember(fedRoster(fed,foc),0)=0
	  PlaySound sMenuGo : keytim=6
	  If screenAgenda=1 ;cloning
       CopyChar(fedRoster(fed,cloner),fedRoster(fed,foc))
       charPhoto(fedRoster(fed,foc))=CopyImage(charPhoto(fedRoster(fed,cloner))) 
       SaveImage(charPhoto(fedRoster(fed,foc)),"Data/Portraits/Photo"+Dig$(fedRoster(fed,foc),100)+".bmp")
      Else ;switching
       temp=fedRoster(fed,foc)
       fedRoster(fed,foc)=fedRoster(fed,cloner)
       fedRoster(fed,cloner)=temp
      EndIf
      cloner=0 
      ;increment roster?
      If foc=fedSize(fed)+1
 	   fedSize(fed)=foc : no_chars=no_chars+1
       If no_chars>charLimit Then no_chars=charLimit
       fedRoster(fed,foc)=no_chars
       charStudio(no_chars)=fed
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
 DrawImage gStudio(fed),400,65
 If foc>0 And foc=<fedSize(fed) Then DrawProfile(fedRoster(fed,foc),-1,-1,0)
 ;character boxes
 SetFont font(1)
 x=120 : y=145
 sourceX=0 : sourceY=0
 targetX=0 : targetY=0
 For cyc=1 To no_slots
  char=fedRoster(fed,cyc)
  If cloner=cyc Then sourceX=x : sourceY=y : DrawImage gMenu(9),x,y
  If foc=cyc And cloner>0 Then targetX=x : targetY=y : DrawImage gMenu(9),x,y 
  DrawOption(cyc,x,y,charName$(char),"",0,0)
  If CharAvailable(char)=0 Then DrawImage gMenu(0),x,y
  If char=fedOwner(fed) Then DrawImage gOwner,x,y-15
  If foc=cyc ;cloning info
   If cloner>0 And cloner<>cyc And screenAgenda=1 Then Outline("RIGHT CLICK TO CLONE",x,y+15,150,150,100,255,200,150)
   If cloner>0 And cloner<>cyc And screenAgenda<>1 Then Outline("RIGHT CLICK TO SWITCH",x,y+15,150,150,100,255,200,150)
   If cloner>0 And cloner=cyc Then Outline("RIGHT CLICK TO CANCEL",x,y+15,150,150,100,255,200,150)
  EndIf
  x=x+190
  If x>700 Then y=y+40 : x=120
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
 If screenAgenda=1 And foc>0 And fedSize(fed)>3 And fedSize(fed)=<36
  x=75 : y=515
  For cyc=1 To 6
   DrawImage gMenu(7),x,y
   SetFont font(2)
   Outline(cyc,x-55,y-8,50,50,10,255,200,150)
   SetFont font(1)
   Outline(fedName$(cyc),x,y-1,0,0,0,255,255,255)
   x=x+130
  Next
 EndIf
 ;proceed
 DrawOption(0,400,550,"<<< EXIT <<<","",0,0)
 ;inst
 If screenAgenda=1 Then Outline("You may CLONE an existing character with RIGHT CLICK...",400,580,130,130,130,255,255,255)
 If screenAgenda=2 Then Outline("Please select the character that you wish to approach...",400,580,130,130,130,255,255,255)
 If screenAgenda=5 Then Outline("Please select a character to form the basis of your career...",400,580,130,130,130,255,255,255)
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip 
 ;screenshot (F12)
 If KeyHit(88) Then ScreenShot()

Wend
If go=-1 Then PlaySound sMenuBack Else PlaySound sMenuGo
If screenAgenda=1 ;editing
 If go=-1 Then screen=2
 If go=1 Then saver=fedRoster(fed,foc) : screen=21
EndIf
If screenAgenda=2 ;buying
 If go=-1 Then screen=2
 If go=1 Then negChar=fedRoster(fed,foc) : negTopic=2 : screen=22
EndIf
If screenAgenda=5 ;initiating
 If go=-1 Then screen=13
 If go=1 Then saver=fedRoster(fed,foc) : screen=21
EndIf
End Function

;------------------------------------------------------------------------
;///////////////////////// 4. MANAGE CREW ///////////////////////////////
;------------------------------------------------------------------------
Function ManageCrew()
;frame rating
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
fed=gamStudio(slot)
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
	
	;timers
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PORTAL
    gotim=gotim+1
	If gotim>20 And keytim=0
	 If KeyDown(1) Then go=-1
	 If MouseDown(1) And foc=9 Then go=-1
	 If MouseDown(1) And foc=>1 And foc=<8 
	  go=1
	  If charVacant(gamCrew(slot,foc))>0
	   If keytim=0 Then PlaySound sVoid : keytim=10
	   go=0
	  EndIf 
	 EndIf
	EndIf
	
 UpdateWorld
 Next
 RenderWorld tween#

 ;DISPLAY
 TileImage gTile
 DrawImage gLogo(2),400,65
 If foc=<8 
  If gamCrew(slot,foc)>0 Then DrawProfile(gamCrew(slot,foc),-1,-1,0)
 EndIf
 ;character boxes
 SetFont font(1)
 x=120 : y=275
 For cyc=1 To 8
  char=gamCrew(slot,cyc)
  If char>0 Then namer$=charName$(char) Else namer$="~ SIGN NEW TALENT ~"
  DrawOption(cyc,x,y,namer$,"",0,0)
  DrawImage charPhoto(char),x,y-70
  DrawVacancy(char,x,y)
  x=x+190
  If x>700 Then y=y+150 : x=120
 Next
 ;proceed
 DrawOption(9,400,550,"<<< EXIT <<<","",0,0)
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip 
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
If go=-1 Then PlaySound sMenuBack Else PlaySound sMenuGo
If go=-1 Then screen=9
If go=1
 saver=gamCrew(slot,foc)
 If saver=0 Then screenAgenda=2 : screen=2 ;sign new
 If saver>0 Then screen=21 ;edit existing
EndIf
End Function

;------------------------------------------------------------------------
;///////////////////////// 6. SELECT CREW ///////////////////////////////
;------------------------------------------------------------------------
Function SelectCrew()
;reset selections
For char=1 To no_chars
 charSelected(char)=0
Next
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
	
	;timers
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PORTAL
    gotim=gotim+1
	If gotim>20
	 If KeyDown(1) Then go=-1
	 If MouseDown(1) And foc=10 Then go=-1
	 If MouseDown(1) And foc=9 Then go=1
	EndIf
	
	;CONFIGURATION
	If MouseDown(1) And foc=>1 And foc=<8 And keytim=0 
	 ;toggle activity
	 logical=1
	 If no_plays=>2 And screenAgenda=3 And charSelected(gamCrew(slot,foc))=0 Then logical=0
	 If no_plays=>4 And screenAgenda=4 And charSelected(gamCrew(slot,foc))=0 Then logical=0 
	 If charVacant(gamCrew(slot,foc))=0 And charWorked(gamCrew(slot,foc))=0 And logical=1
	  PlaySound sMenuBrowse : keytim=10
	  If charSelected(gamCrew(slot,foc))=0
	   charSelected(gamCrew(slot,foc))=1
	  Else
	   charSelected(gamCrew(slot,foc))=0
	  EndIf
	 Else
	  ;unavailable
	  PlaySound sVoid : keytim=10
	 EndIf
	EndIf
	
 UpdateWorld
 Next
 RenderWorld tween#

 ;DISPLAY
 TileImage gTile
 DrawImage gLogo(2),400,65
 If foc=<8 
  If gamCrew(slot,foc)>0 Then DrawProfile(gamCrew(slot,foc),-1,-1,0)
 EndIf
 ;character boxes
 no_plays=0
 SetFont font(1)
 x=120 : y=275
 For cyc=1 To 8
  char=gamCrew(slot,cyc)
  If char>0
   If charSelected(char)>0 Then DrawImage gMenu(9),x,y : no_plays=no_plays+1
   DrawOption(cyc,x,y,charName$(char),"",0,0)
   ;If charWorked(char)>0 Then DrawImage gMenu(0),x,y
   DrawImage charPhoto(char),x,y-70
   DrawVacancy(char,x,y)
  EndIf
  x=x+190
  If x>700 Then y=y+150 : x=120
 Next
 ;proceed
 If no_plays=0 Then Outline("Please select the characters involved with this scene...",400,515,130,130,130,255,255,255)
 If no_plays>0 Then DrawOption(9,400,515,">>> PROCEED >>>","",0,0)
 DrawOption(10,400,550,"<<< EXIT <<<","",0,0)
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip 
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
If go=-1 Then PlaySound sMenuBack Else PlaySound sMenuGo
If go=-1 Then gamScene=0 : screen=5
If go=1 And screenAgenda=3 Then screen=23 ;writing
If go=1 And screenAgenda=4 Then screen=20 ;shooting
End Function

;----------------------------------------------------------------------
;////////////////////// 7. MANAGE PROJECT /////////////////////////////
;----------------------------------------------------------------------
Function ManageProject()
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
	
	;counters
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PORTAL
    gotim=gotim+1
	If gotim>20 And keytim=0
	 ;exit
	 If KeyDown(1) Then go=-1
	 If MouseDown(1) And foc=7 Then go=-1
	 ;proceed
	 If MouseDown(1) And foc=1 Then go=1
	 If MouseDown(1) And foc=6 
	  If projState(slot,gamProject(slot))=>2 And projTicketTakings(slot,gamProject(slot))>0 
	   PlaySound sMenuGo : ShowMovie(gamProject(slot)) ;go to movie
	  Else
	   PlaySound sVoid : keytim=10 ;too early!
	  EndIf
	 EndIf
	EndIf
	
	;CONFIGURE
	If gotim>20 And keytim=0
	 ;change name block
	 If foc=2 And MouseDown(1) And (projState(slot,gamProject(slot))>1 Or projNamed(slot,gamProject(slot))=1) 
	  PlaySound sVoid : keytim=10
	 EndIf
	 ;change genre
	 If foc=3 And (MouseDown(1) Or MouseDown(2))
	  If CountScenes(1)=<2
	   If MouseDown(1) Then projGenre(slot,gamProject(slot))=projGenre(slot,gamProject(slot))+1 : PlaySound sMenuBrowse : keytim=6
	   If MouseDown(2) Then projGenre(slot,gamProject(slot))=projGenre(slot,gamProject(slot))-1 : PlaySound sMenuBrowse : keytim=6
	  Else
	   PlaySound sVoid : keytim=10
	  EndIf
	 EndIf
	 ;release in theatres
	 If foc=4 And MouseDown(1) And projState(slot,gamProject(slot))=1
	  If CountScenes(2)=>5	   
	   If confirmerA=1 Then EnterCharts(gamProject(slot),1) : PlaySound sProduce : keytim=10
	   If confirmerA=0 Then confirmerA=1 : PlaySound sMenuGo : keytim=10
	  Else
	   PlaySound sVoid : keytim=10
	  EndIf
	 EndIf
	 ;release on DVD
	 If foc=5 And MouseDown(1) And projState(slot,gamProject(slot))=<3
	  If CountScenes(2)=>5 And projState(slot,gamProject(slot))=3    
	   If confirmerB=1 Then EnterCharts(gamProject(slot),2) : PlaySound sProduce : keytim=10
	   If confirmerB=0 Then confirmerB=1 : PlaySound sMenuGo : keytim=10
	  Else
	   PlaySound sVoid : keytim=10
	  EndIf
	 EndIf
	EndIf
	;limits
	If projGenre(slot,gamProject(slot))<0 Then projGenre(slot,gamProject(slot))=2
	If projGenre(slot,gamProject(slot))>2 Then projGenre(slot,gamProject(slot))=0 
	;manage confirmers
	If foc<>4 Then confirmerA=0
	If foc<>5 Then confirmerB=0 
	
 UpdateWorld
 Next
 RenderWorld tween#

 ;DISPLAY
 TileImage gTile
 DrawImage gLogo(2),400,65
 ;summarize project
 y=305
 For count=1 To 5
  If count=<2 Then cyc=count
  If count=3 Then cyc=5
  If count=4 Then cyc=4
  If count=5 Then cyc=3
  x=175+(cyc*75)
  DrawImage gScreen(cyc),x,y
  If sceneState(slot,gamProject(slot),cyc)=>2
   DrawImage sceneShot(cyc),x,y
   Color 0,0,0 : Rect x-75,y-50,150,100,0
  EndIf
 Next
 DrawImage gStars(ProjectRating(gamProject(slot),3)),350,y
 DrawImage gHearts(ProjectRating(gamProject(slot),4)),450,y 
 ;options
 SetFont font(1)
 y=145
 DrawOption(1,400,y,"CHANGE PROJECT","",0,0)
 DrawOption(2,400,y+40,"Project Title","'"+projTitle$(slot,gamProject(slot))+"'",1,0)
 DrawOption(3,400,y+75,"Project Genre",textGenre$(projGenre(slot,gamProject(slot))),1,0)
 If projState(slot,gamProject(slot))=>2
  DrawOption(4,400,y+245,"Box Office Takings","$"+GetFigure$(projTicketTakings(slot,gamProject(slot))),1,0)
 Else
  If confirmerA=1 Then namer$="ARE YOU SURE?" Else namer$="RELEASE IN THEATRES"
  DrawOption(4,400,y+245,namer$,"",0,0)
 EndIf
 If projState(slot,gamProject(slot))=>4
  DrawOption(5,400,y+285,"DVD Sales","$"+GetFigure$(projDvdTakings(slot,gamProject(slot))),1,0)
 Else
  If confirmerB=1 Then namer$="ARE YOU SURE?" Else namer$="RELEASE ON DVD"
  DrawOption(5,400,y+285,namer$,"",0,0)
 EndIf
 DrawOption(6,400,y+330,"WATCH MOVIE","",0,0)
 DrawOption(7,400,550,"<<< EXIT <<<","",0,0)
 ;spool overlay
 DrawImage gSpool,330,y
 ;enter new project name
 If MouseDown(1) And keytim=0 And gotim>10 And foc=2 And projState(slot,gamProject(slot))=<1 And projNamed(slot,gamProject(slot))=0 
  keytim=10 : FlushKeys()
  DrawImage gMenu(5),487,y+40 : Flip
  Locate 408,y+32 : Color 255,255,255
  oldTitle$=projTitle$(slot,gamProject(slot))
  projTitle$(slot,gamProject(slot))=Left$(Input$(""),25) 
  If projTitle$(slot,gamProject(slot))="" Then projTitle$(slot,gamProject(slot))=oldTitle$
 EndIf
 ;warnings
 If foc=2 And (projState(slot,gamProject(slot))=>2 Or projNamed(slot,gamProject(slot))=1)
  Outline("(Too late to change!)",400,y+53,0,0,0,200,100,100)
 EndIf
 If foc=3 And CountScenes(1)>2 Then Outline("(Too late to change!)",400,y+88,0,0,0,200,100,100)
 If foc=4 And CountScenes(2)<5 Then Outline("("+(5-CountScenes(2))+" scenes remaining!)",400,y+258,0,0,0,200,100,100)
 If foc=5 And projState(slot,gamProject(slot))=1 Then Outline("(Must release in theatres first!)",400,y+298,0,0,0,200,100,100) 
 If foc=5 And projState(slot,gamProject(slot))=2 Then Outline("(Still showing in theatres!)",400,y+298,0,0,0,200,100,100)
 If foc=6 And (projState(slot,gamProject(slot))=<1 Or projTicketTakings(slot,gamProject(slot))=0)
  Outline("(Must release in theatres first!)",400,y+343,0,0,0,200,100,100)
 EndIf
 ;diagnostics
 If KeyDown(56)
  SetFont font(2) 
  Outline(GetStarPower(gamProject(slot))+"%",400,295,0,0,0,255,200,0)
  Outline(GetRepPower(gamProject(slot))+"%",400,315,0,0,0,200,100,0)
 EndIf
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect 
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
If go=1 Then PlaySound sMenuGo Else PlaySound sMenuBack
If go=-1 Then screen=9
If go=1 Then screen=8
End Function

;----------------------------------------------------------------------
;////////////////////// 8. SELECT PROJECT /////////////////////////////
;----------------------------------------------------------------------
Function SelectProject()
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
	
	;counters
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PORTAL
	screenCall=0 
    gotim=gotim+1
	If gotim>20 And keytim=0
	 ;exit
	 If KeyDown(1) Then go=-1
	 If MouseDown(1) And foc=11 Then go=-1
	 ;start new project
	 If MouseDown(1) And foc=>1 And foc=<10
	  If gamProject(slot)<>foc
	   screenCall=1 : PlaySound sProduce
	   gamProject(slot)=foc
	   If projState(slot,gamProject(slot))=0 
	    screenCall=2
	    projTitle$(slot,gamProject(slot))="New Project"
	    projNamed(slot,gamProject(slot))=0
	    projGenre(slot,gamProject(slot))=0
	    projState(slot,gamProject(slot))=1
	    For count=1 To 4
         projSold(slot,gamProject(slot),count)=0
        Next
	    For count=1 To 5
	     sceneState(slot,gamProject(slot),count)=0
	     sceneDir(slot,gamProject(slot),count)=0
	     sceneWri(slot,gamProject(slot),count)=0
	     scenePer(slot,gamProject(slot),count)=0
	     sceneAct(slot,gamProject(slot),count)=0
	     If count=1 Then star=gamCrew(slot,1) Else star=0
	     sceneStar(slot,gamProject(slot),count)=star
	     sceneDirector(slot,gamProject(slot),count)=star
		 sceneWriter(slot,gamProject(slot),count)=star
		 sceneMusic(slot,gamProject(slot),count)=0
	    Next
	   EndIf
	  EndIf
	  go=1
	 EndIf
	 ;delete project!
	 If (KeyDown(14) Or KeyDown(211)) And foc=>1 And foc=<10 
	  If foc<>gamProject(slot)
	   PlaySound sTrash : keytim=10
	   If projState(slot,foc)=2 Or projState(slot,foc)=4 Then chartChar(slot,projChart(slot,foc))=0
	   projState(slot,foc)=0
	  Else
	   PlaySound sVoid : keytim=10
	  EndIf 
	 EndIf
	EndIf
	
 UpdateWorld
 Next
 RenderWorld tween#

 ;DISPLAY
 TileImage gTile
 DrawImage gLogo(2),400,65
 ;project list
 SetFont font(1)
 y=130 : spoolY=0
 For cyc=1 To 10
  If MouseX()>40 And MouseX()<760 And MouseY()>y-13 And MouseY()<y+13 Then foc=cyc
  If foc=cyc ;active
   DrawImage gMenu(1),150,y
   Color 255,255,255 : Text 75,y-1,cyc+".",1,1
   If projState(slot,cyc)>0 Then namer$=projTitle$(slot,cyc) Else namer$="~~~ EMPTY ~~~"
   Outline(namer$,150,y-1,255,255,255,0,0,0)
   DrawImage gMenu(7),310,y
   If projState(slot,cyc)>0 Then namer$=textGenre$(projGenre(slot,cyc)) Else namer$="N/A"
   Outline(namer$,310,y-1,0,0,0,255,255,255)
   DrawImage gMenu(1),650,y
   Outline(textProject$(projState(slot,cyc)),650,y-1,255,255,255,0,0,0)
  Else ;inactive
   DrawImage gMenu(2),150,y
   Color 170,170,170 : Text 75,y-1,cyc+".",1,1
   If projState(slot,cyc)>0 Then namer$=projTitle$(slot,cyc) Else namer$="~~~ EMPTY ~~~"
   Outline(namer$,150,y-1,130,130,130,70,70,70)
   DrawImage gMenu(8),310,y
   If projState(slot,cyc)>0 Then namer$=textGenre$(projGenre(slot,cyc)) Else namer$="N/A"
   Outline(namer$,310,y-1,0,0,0,180,180,180)
   DrawImage gMenu(2),650,y
   Outline(textProject$(projState(slot,cyc)),650,y-1,130,130,130,70,70,70)
  EndIf
  DrawImage gStars(ProjectRating(cyc,3)),425,y
  DrawImage gHearts(ProjectRating(cyc,4)),510,y 
  If cyc=gamProject(slot) Then spoolY=y
  y=y+40
 Next
 ;spool overlay
 DrawImage gSpool,80,spoolY
 ;options
 DrawOption(11,400,550,"<<< EXIT <<<","",0,0)
 ;inst
 Outline("Press DELETE or BACKSPACE to clear a space in your catalogue...",400,580,130,130,130,255,255,255)
 ;loading calls
 If screenCall>0
  QuickLoader(400,spoolY,"Please Wait","Restoring Footage")
  If screenCall=1 Then LoadScenes(gamProject(slot))
  If screenCall=2 Then LoadScenes(0)
 EndIf
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect 
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
If go=1 Then PlaySound sMenuGo Else PlaySound sMenuBack
screen=7
End Function

;------------------------------------------------------------------------
;///////////////////////// 5. MANAGE SCENES ///////////////////////////////
;------------------------------------------------------------------------
Function ManageScenes()
;get specified location
gamSet=gamSchedule(slot,GetDate())-20
If gamSet<1 Then gamSet=1
If gamSchedule(slot,GetDate())=10 Then gamSet=26
If gamSchedule(slot,GetDate())=11 Then gamSet=3
;frame rating
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
If gamScene>0 Then page=gamScene Else page=1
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
	
	;timers
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PORTAL
    gotim=gotim+1
	If gotim>20 And keytim=0
	 ;leave
	 If KeyDown(1) Then go=-1
	 If MouseDown(1) And foc=4 Then go=-1
	 ;proceeds
	 If MouseDown(1) And foc=>1 And foc=<3 Then go=1
	 ;fiddle set!
	 For count=1 To 9
	  If KeyDown(count+1) Then gamSet=count : PlaySound sMenuGo : keytim=10
	 Next
	EndIf
	
 UpdateWorld
 Next
 RenderWorld tween#

 ;DISPLAY
 TileImage gTile
 DrawImage gLogo(2),400,65
 ;boxes
 foc=0 : page=0
 SetFont font(1)
 x=90 : y=300
 For cyc=1 To 5
  ;reels
  DrawImage gScript,x,y-110
  DrawImage gScreen(cyc),x,y
  If sceneState(slot,gamProject(slot),cyc)=>2
   DrawImage sceneShot(cyc),x,y
   Color 0,0,0 : Rect x-75,y-50,150,100,0
  EndIf
  DrawImage gReel,x,y+105
  ;ratings
  If sceneState(slot,gamProject(slot),cyc)=>1
   DrawImage gStars(sceneDir(slot,gamProject(slot),cyc)),x,y-120
   DrawImage gHearts(sceneWri(slot,gamProject(slot),cyc)),x,y-90
   music=sceneMusic(slot,gamProject(slot),cyc)
   If music=>1 And music=<5 Then DrawImage gMusic,x-50,y+95
   If music=>6 And music=<10 Then DrawImage gMusic,x-50,y+125
  EndIf
  If sceneState(slot,gamProject(slot),cyc)=>2
   DrawImage gStars(scenePer(slot,gamProject(slot),cyc)),x,y+90
   DrawImage gHearts(sceneAct(slot,gamProject(slot),cyc)),x,y+120
  EndIf
  ;hotspots
  If gamScene=cyc And gotim=1 Then MoveMouse x,y
  If MouseX()=>x-75 And MouseX()<x+75 And MouseY()=>y-170 And MouseY()<y+170 Then page=cyc
  x=x+155
 Next
 ;OPTIONS
 If page>0 And projState(slot,gamProject(slot))=<1
  ;write
  x=90+(155*(page-1))
  If sceneState(slot,gamProject(slot),page)=>1 Then namer$="RE-WRITE" Else namer$="WRITE"
  DrawOption(1,x,y-105,namer$,"",0,2)
  ;music
  If sceneMusic(slot,gamProject(slot),page)>0 Then namer$="CHANGE MUSIC" Else namer$="BUY MUSIC"
  If sceneState(slot,gamProject(slot),page)=>1 Then DrawOption(3,x,y,namer$,"",0,2)
  ;shoot
  If sceneState(slot,gamProject(slot),page)=>2 Then namer$="RE-SHOOT" Else namer$="SHOOT"
  If sceneState(slot,gamProject(slot),page)=>1 And gamSchedule(slot,GetDate())>0
   DrawOption(2,x,y+105,namer$,"",0,2)
  EndIf
 EndIf
 DrawOption(4,400,550,"<<< EXIT <<<","",0,0)
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip 
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
If go=-1 Then PlaySound sMenuBack Else PlaySound sMenuGo
If go=-1 Then gamScene=0 : screen=9
If go=1 
 If foc=1 Then gamScene=page : screenAgenda=3 : screen=6
 If foc=2 Then gamScene=page : screenAgenda=4 : screen=6
 If foc=3 Then gamScene=page : screen=26
EndIf
End Function

;------------------------------------------------------------------------
;////////////////////// 12. MANAGE RESOURCES ////////////////////////////
;------------------------------------------------------------------------
Function ManageResources()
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
	
	;timers
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PORTAL
    gotim=gotim+1
	If gotim>20 And keytim=0
	 ;exit
	 If KeyDown(1) Then go=-1
	 If MouseDown(1) And foc=0 Then go=-1 
	 ;assign resource
	 If MouseDown(1) And foc=>1 And foc=<6 And (gamStudio(slot)<>4 Or foc>3)
	  If gamResource(slot,foc)=<1 And (gamBank(slot)>resPrice(foc) Or gamResource(slot,foc)=1)
	   PlaySound sProduce : keytim=10
	   If gamResource(slot,foc)=0 Then gamResource(slot,foc)=1 Else gamResource(slot,foc)=0
	  Else
	   PlaySound sVoid : keytim=10
	  EndIf
	 EndIf
	EndIf
	
 UpdateWorld
 Next
 RenderWorld tween#

 ;DISPLAY
 TileImage gTile
 DrawImage gLogo(2),400,65
 ;boxing
 SetFont font(1)
 x=160 : y=260
 For cyc=1 To 6
  If MouseX()=>x-70 And MouseX()<x+70 And MouseY()=>y-80 And MouseY()<y+12 Then foc=cyc
  DrawImage gResource(cyc),x,y-54
  SetFont font(1)
  If gamResource(slot,cyc)=>1 Then DrawImage gMenu(9),x,y
  DrawOption(cyc,x,y,resName$(cyc),"",0,0)
  If gamResource(slot,cyc)=0 Then DrawImage gStudio(0),x,y-54
  If gamStudio(slot)=4 And cyc=<3 Then pricer$="$FREE!" Else pricer$="$"+GetFigure$(resPrice(cyc))
  If gamResource(slot,cyc)=0 
   SetFont font(2)
   Outline(pricer$,x,y-62,80,80,80,250,200,0)
   SetFont font(1)
   Outline("per week",x,y-46,80,80,80,250,200,0)
  EndIf
  If gamResource(slot,cyc)>0 Then Outline(pricer$+" per week",x,y+16,80,80,80,250,200,0) 
  x=x+240
  If x>700 Then y=y+175 : x=160
 Next
 ;advice
 SetFont font(1)
 If foc=>1 And foc=<6 Then Outline(resDesc$(foc),400,310,130,130,130,255,255,255)
 ;options
 DrawOption(0,400,550,"<<< EXIT <<<","",0,0)
 ;inst
 ;Outline("LEFT CLICK to activate or de-activate a resource...",400,580,130,130,130,255,255,255)
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip 
 ;screenshot (F12)
 If KeyHit(88) Then ScreenShot()

Wend
If go=-1 Then PlaySound sMenuBack Else PlaySound sMenuGo
screen=9
End Function

;/////////////////////////////////////////////////////////////////////////////////////
;------------------------------ RELATED FUNCTIONS ------------------------------------
;/////////////////////////////////////////////////////////////////////////////////////

;CHARACTER AVAILBLE? (for selection)
Function CharAvailable(char)
 value=1
 If screenAgenda=2 And CrewMember(char,0) Then value=0 ;can't buy taken characters
 If screenAgenda=2 And charNegotiated(char,slot)>0 Then value=0 ;can't negotiate twice
 If screenAgenda=5 And CrewMember(char,0) Then value=0 ;can't start as taken character
 If screenAgenda=5 And char=fedOwner(charStudio(char)) Then value=0 ;can't start as boss
 Return value
End Function

;DRAW MENU ITEM
Function DrawOption(box,x,y,scriptA$,scriptB$,style,size) ;0=solo,1=duel / 0=normal,2=reduced
 ;assess hotspots
 If size=0 Then ranger=87 Else ranger=62
 If style=0 Then width=ranger Else width=ranger*2
 If box=>0 And box<>99 And foc<>99 And gamIncome=0
  If MouseX()=>x-width And MouseX()<(x+hotspot)+width And MouseY()=>y-12 And MouseY()<y+12 Then foc=box
 EndIf
 If style=0 Then ranger=0
 ;draw boxes
 If foc=box Or box=-1
  ;active
  DrawImage gMenu(1+size),x-ranger,y
  Outline(scriptA$,x-ranger,y-1,255,255,255,0,0,0)
  If style=1
   DrawImage gMenu(5+size),x+ranger,y
   Outline(scriptB$,x+ranger,y-1,0,0,0,255,255,255)
  EndIf
 Else
  ;inactive
  DrawImage gMenu(2+size),x-ranger,y
  Outline(scriptA$,x-ranger,y-1,130,130,130,70,70,70)
  If style=1
   DrawImage gMenu(6+size),x+ranger,y
   Outline(scriptB$,x+ranger,y-1,0,0,0,180,180,180)
  EndIf
 EndIf
 ;EDITOR WARNINGS
 ;data blocks
 If foc=box And screen=21 And page=1
  If (foc=>2 And foc=<10) Or foc=12 Or foc=13 
   If blockData=1 Then warnX=x : warnY=y+12 : warning$="(This value is beyond your control)"
  EndIf
  If (foc=>3 And foc=<6) Or (foc=>12 And foc=<15)
   If screenAgenda=5 Then warnX=x : warnY=y+12 : warning$="(This value is beyond your control)"
  EndIf
  If foc=11 And blockEyes=1 Then warnX=x : warnY=y+12 : warning$="(This value is beyond your control)"
  If foc=14 And blockProps=1 Then warnX=x : warnY=y+12 : warning$="(This value is beyond your control)"
  If foc=15 And blockImage=1 Then warnX=x : warnY=y+12 : warning$="(This value is beyond your control)"
 EndIf
 ;image blocks
 If foc=box And screen=21 And page=2
  If foc=1 Or foc=7 
   If blockModel=1 Then warnX=x : warnY=y+12 : warning$="(This value is beyond your control)"
  EndIf
  If (foc=>2 And foc=<6) Or (foc=>8 And foc=<10)
   If blockImage=1 Then warnX=x : warnY=y+12 : warning$="(This value is beyond your control)"
  EndIf
 EndIf
End Function

;DRAW CHARACTER PROFILE
Function DrawProfile(char,x,y,scheme)
 ;default location
 If x<0 Then x=170
 If y<0 Then y=30
 ;ascertain colours
 outR=255 : outG=255 : outB=255 ;white background
 If scheme=1 Then outR=0 : outG=0 : outB=0 ;3D background
 ;<<<<<<<<< LEFT HAND SIDE <<<<<<<<<
 ;top frame lines
 Color 140,140,140 : Line x-56,y+8,x+66,y+8
 Color 180,180,180 : Line x-58,y+9,x+68,y+9
 Color 80,80,80 : Line x-60,y+10,x+70,y+10
 ;bottom frame lines
 ;Color 80,80,80 : Line x-80,y+78,x+94,y+78
 ;Color 180,180,180 : Line x-78,y+79,x+92,y+79
 ;Color 140,140,140 : Line x-76,y+80,x+90,y+80
 ;photo & name
 If char>0 Then DrawImage charPhoto(char),x-112,y+25
 SetFont font(2)
 Outline(charName$(char),x+5,y,outR,outG,outB,0,0,0)
 ;headers A
 SetFont font(1)
 OutlineStraight("Popularity:",x-80,y+21,0,0,0,255,255,255)
 OutlineStraight("Reputation:",x-84,y+36,0,0,0,255,255,255)
 OutlineStraight("Attitude:",x-68,y+51,0,0,0,255,255,255)
 OutlineStraight("Happiness:",x-81,y+66,0,0,0,255,255,255)
 ;data A
 GetStatColour(charPop(char),charOldPop(char))
 Outline(charPop(char),x-7,y+21,outR,outG,outB,ColorRed(),ColorGreen(),ColorBlue())
 GetStatColour(charRep(char),charOldRep(char))
 Outline(charRep(char),x-7,y+36,outR,outG,outB,ColorRed(),ColorGreen(),ColorBlue())
 GetStatColour(charAtt(char),charOldAtt(char))
 Outline(charAtt(char),x-7,y+51,outR,outG,outB,ColorRed(),ColorGreen(),ColorBlue())
 GetStatColour(charHap(char),charOldHap(char))
 Outline(charHap(char),x-7,y+66,outR,outG,outB,ColorRed(),ColorGreen(),ColorBlue())
 ;headers B
 OutlineStraight("Directing:",x+26,y+21,0,0,0,255,255,255)
 OutlineStraight("Writing:",x+35,y+36,0,0,0,255,255,255)
 OutlineStraight("Performing:",x+13,y+51,0,0,0,255,255,255)
 OutlineStraight("Acting:",x+41,y+66,0,0,0,255,255,255)
 ;data B
 GetStatColour(charDir(char),charOldDir(char))
 Outline(charDir(char),x+92,y+21,outR,outG,outB,ColorRed(),ColorGreen(),ColorBlue())
 GetStatColour(charWri(char),charOldWri(char)) 
 Outline(charWri(char),x+92,y+36,outR,outG,outB,ColorRed(),ColorGreen(),ColorBlue())
 GetStatColour(charPer(char),charOldPer(char))
 Outline(charPer(char),x+92,y+51,outR,outG,outB,ColorRed(),ColorGreen(),ColorBlue())
 GetStatColour(charAct(char),charOldAct(char))
 Outline(charAct(char),x+92,y+66,outR,outG,outB,ColorRed(),ColorGreen(),ColorBlue())
 ;>>>>>>>>>> RIGHT HAND SIDE >>>>>>>>>
 ;headers
 ;OutlineStraight("Status:",x+401,y+6,0,0,0,255,255,255)
 OutlineStraight("Age:",x+401,y+21,0,0,0,255,255,255)
 OutlineStraight("Salary:",x+386,y+36,0,0,0,255,255,255)
 OutlineStraight("Royalties:",x+369,y+51,0,0,0,255,255,255)
 OutlineStraight("Contract:",x+372,y+66,0,0,0,255,255,255)
 ;data
 ;namer$="Available"
 ;If charWorked(char)>0 Then namer$="Worked"
 ;If charVacant(char)>0 Then namer$="Absent ("+charVacant(char)+" weeks)"
 ;If char=fedOwner(charStudio(char)) Then namer$="Studio Boss"  
 ;OutlineStraight(namer$,x+430,y+6,outR,outG,outB,0,0,0)
 OutlineStraight(charAge(char)+" years",x+430,y+21,outR,outG,outB,0,0,0)
 OutlineStraight("$"+GetFigure$(charSalary(char))+" per week",x+430,y+36,outR,outG,outB,0,0,0)
 OutlineStraight(charRoyals(char)+"%",x+430,y+51,outR,outG,outB,0,0,0)
 OutlineStraight(charContract(char)+" weeks",x+430,y+66,outR,outG,outB,0,0,0)
 ;bank details
 If game=1 And char=gamCrew(slot,1)
  Color 140,140,140 : Line x+380,y+8,x+500,y+8
  Color 180,180,180 : Line x+382,y+9,x+502,y+9
  Color 80,80,80 : Line x+384,y+10,x+504,y+10
  SetFont font(2)
  r1=130 : g1=130 : b1=130 : r2=250 : g2=250 : b2=130
  If gamIncome>0 And foc=9 Then r1=80 : g1=80 : b1=80 : r2=250 : g2=200 : b2=0
  If gamBank(slot)=<0 Then r1=80 : g1=0 : b1=0 : r2=200 : g2=0 : b2=0
  Outline("$"+GetFigure$(gamBank(slot)),x+440,y,r1,g1,b1,r2,g2,b2)
 EndIf
 ;prop effects
 If game=1 And CrewMember(char,slot)
  performer=0 : acter=0
  If gamResource(slot,1)>0 And charMakeUp(char)>0 Then performer=performer+5 : acter=acter-5
  If gamResource(slot,2)>0 And charProp(char)>0 Then performer=performer+5 : acter=acter-5
  SetFont font(0)
  If performer<>0 Then Color 0,180,0 : Text x+100,y+51,"+"+performer,0,1
  If acter<>0 Then Color 180,0,0 : Text x+102,y+66,acter,0,1
 EndIf
End Function

;GET STAT COLOUR
Function GetStatColour(current,old)
 ;default colours
 Color 0,0,0
 ;higher or lower
 If game=1
  If current>old Then Color 0,180,0
  If current<old Then Color 180,0,0
 EndIf
End Function

;DRAW VACANT BLOCK
Function DrawVacancy(char,x,y)
 ;proper vacancy
 If charVacant(char)>0
  DrawImage gVacant,x,y-60
  SetFont font(6)
  Outline(charVacant(char),x,y-61,100,0,0,220,0,0)
  SetFont font(1)
  Outline("ABSENT",x,y-85,100,50,50,250,170,170)
  If charVacant(char)>1 Then namer$="WEEKS" Else namer$="WEEK"
  Outline(namer$,x,y-35,100,50,50,250,170,170)
 Else
  ;working vacancy
  If charWorked(char)>0 And (screen=4 Or screen=6)
   DrawImage gVacant,x,y-60
   SetFont font(1)
   Outline("WORKED",x,y-61,100,0,0,220,0,0)
  EndIf
 EndIf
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

;STANDARD LOADING DISPLAY
Function Loader(scriptA$,scriptB$)
 Cls
  ;graphics
  TileImage gTile
  DrawImage gLogo(1),400,270
  ;message
  SetFont font(1)
  DrawOption(-1,400,465,scriptA$,scriptB$,1,0)
 Flip
End Function

;QUICK LOADING DISPLAY
Function QuickLoader(x,y,scriptA$,scriptB$)
 SetFont font(1)
 DrawImage gMenu(9),x-87,y
 DrawImage gMenu(9),x+87,y
 DrawOption(-1,x,y,scriptA$,scriptB$,1,0)
 Flip
End Function

;FILMIC LOADING DISPLAY
Function FilmLoader(scriptA$,scriptB$)
 Cls
  Color 0,0,0
  Rect 0,0,800,600,1
  ;logos
  DrawImage gLogo(2),130,55
  DrawImage gSignature,160,516
  DrawImage gMDickie,670,530
  ;lines
  Color 190,190,190
  Line 40,255,600,255
  Line 50,545,280,545
  Rect 40,315,455,70,0
  ;date
  SetFont font(0)
  Color 190,190,190
  If game=0 Then slot=0 : GetRealDate()
  dateline$=textWeek$(gamWeek(slot))+" of "+textMonth$(gamMonth(slot))+" "+gamYear(slot)
  Text 160,555,"("+dateline$+")",1,1
  ;big text
  Color 255,255,255
  SetFont font(5)
  Text 275,55,"Board Of Film Classification",0,1
  SetFont font(6)
  If game=1 Then namer$=projTitle$(slot,gamProject(slot)) Else namer$="Popcorn"
  Text 40,219,namer$,0,1
  ;small text
  Color 190,190,190
  SetFont font(1)
  Text 40,175,"This is to certify that:",0,1
  Text 40,270,"is suitable for distribution within the MDickie MPire.",0,1
  Text 55,334,"Directed by",0,1 
  Text 295,334,"Written by",0,1
  Text 55,364,"Produced by",0,1 
  Text 295,364,"Starring",0,1
  ;collaborators
  Color 255,255,255
  If game=1 Then namer$=charName$(GetStar(gamProject(slot),1)) Else namer$="Mat Dickie"
  Text 129,334,namer$,0,1 
  If game=1 Then namer$=charName$(GetStar(gamProject(slot),2)) Else namer$="Mat Dickie"
  Text 364,334,namer$,0,1
  If game=1 Then namer$=charName$(gamCrew(slot,1)) Else namer$="Mat Dickie"
  Text 135,364,namer$,0,1 
  If game=1 Then namer$=charName$(GetStar(gamProject(slot),3)) Else namer$="???"
  Text 349,364,namer$,0,1
  ;loading message
  DrawImage gMenu(1),430,515
  Outline(scriptA$,430,514,255,255,255,0,0,0)
  DrawImage gMenu(5),430,540
  Outline(scriptB$,430,539,0,0,0,255,255,255)
 Flip
End Function

;GET SCREENSHOT
Function Screenshot()   
 ;obtain image
 PlaySound sCamera
 screenshot=CreateImage(GraphicsWidth(),GraphicsHeight())
 GrabImage screenshot,GraphicsWidth()/2,GraphicsHeight()/2
 ;title & save
 temp=MilliSecs()/10
 namer$="Screenshot - "+temp+".bmp"
 If game=1 
  If screen=20 Then namer$=projTitle$(slot,gamProject(slot))+" ("+Left$(textMonth(gamMonth(slot)),3)+" "+gamYear(slot)+") - "+temp+".bmp"
  If screen<>20 Then namer$=charName$(gamCrew(slot,1))+" ("+Left$(textMonth(gamMonth(slot)),3)+" "+gamYear(slot)+") - "+temp+".bmp"
 EndIf
 SaveImage(screenshot,"Photo Album/"+namer$)
End Function