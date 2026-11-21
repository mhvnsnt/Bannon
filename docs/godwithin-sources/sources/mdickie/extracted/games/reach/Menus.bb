;//////////////////////////////////////////////////////////////////////////////
;---------------------------- REACH: MENU SCREENS -----------------------------
;//////////////////////////////////////////////////////////////////////////////

;//////////////////////////////////////////////////////////////////////////////
;------------------------------- 2. OPTIONS -----------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function Options()
;frame rating
timer=CreateTimer(30)
;MAIN LOOP
foc=9 : oldfoc=foc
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
	  If foc=>6 And foc=<8 Then go=1
	  If foc=9 Then go=-1
	 EndIf
	EndIf
	
	;CONFIGURATION 
	If gotim>20 And keytim=0
	 ;highlight option
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=6
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=6 
	 ;search left
	 If KeyDown(203) Or JoyXDir()=-1 Or MouseDown(2)
	  If foc=1 Then optLevel=optLevel-1 : PlaySound sMenuBrowse : keytim=6
	  If foc=2 Then optTrainLevel=optTrainLevel-1 : PlaySound sMenuBrowse : keytim=6
	  If foc=3 Then optLength=optLength-1 : PlaySound sMenuBrowse : keytim=6
	  If foc=4 Then optReferee=optReferee-1 : PlaySound sMenuBrowse : keytim=6
	  If foc=5 Then optManagers=optManagers-1 : PlaySound sMenuBrowse : keytim=6
	 EndIf
	 ;search right
	 If KeyDown(205) Or JoyXDir()=1 Or MouseDown(1)
	  If foc=1 Then optLevel=optLevel+1 : PlaySound sMenuBrowse : keytim=6
	  If foc=2 Then optTrainLevel=optTrainLevel+1 : PlaySound sMenuBrowse : keytim=6
	  If foc=3 Then optLength=optLength+1 : PlaySound sMenuBrowse : keytim=6
	  If foc=4 Then optReferee=optReferee+1 : PlaySound sMenuBrowse : keytim=6
	  If foc=5 Then optManagers=optManagers+1 : PlaySound sMenuBrowse : keytim=6
	 EndIf 
	EndIf  
	;limits
	If foc<1 Then foc=9
	If foc>9 Then foc=1 
	If optLevel<0 Then optLevel=0
	If optLevel>6 Then optLevel=6
	If optTrainLevel<0 Then optTrainLevel=3
	If optTrainLevel>3 Then optTrainLevel=0 
	If optLength<1 Then optLength=1
	If optLength>3 Then optLength=3
	If optReferee<0 Then optReferee=1
	If optReferee>1 Then optReferee=0 
	If optManagers<0 Then optManagers=1
	If optManagers>1 Then optManagers=0   
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 DrawImage gBackground,rX#(400),rY#(300)
 DrawImage gLogo(2),rX#(400),rY#(65) 
 ;options
 y=150
 DrawOption(1,rX#(400),rY#(y),"CPU Level",textLevel$(optLevel)) : y=y+34
 DrawOption(2,rX#(400),rY#(y),"Training System",textTrainLevel$(optTrainLevel)) : y=y+34
 DrawOption(3,rX#(400),rY#(y),"Match Length",textLength$(optLength)) : y=y+40
 DrawOption(4,rX#(400),rY#(y),"Referees",textReferee$(optReferee)) : y=y+34
 DrawOption(5,rX#(400),rY#(y),"Managers",textManagers$(optManagers)) : y=y+45 
 DrawOption(6,rX#(400),rY#(y),"REDEFINE KEYS","") : y=y+35  
 DrawOption(7,rX#(400),rY#(y),"REDEFINE GAMEPAD","") : y=y+45  
 DrawOption(8,rX#(400),rY#(515),">>> DISPLAY >>>","")  
 DrawOption(9,rX#(400),rY#(550),"<<< SAVE & EXIT <<<","")  
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect  
 DrawImage gCursor,MouseX(),MouseY()

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
FreeTimer timer
If go=1 Then PlaySound sMenuGo Else PlaySound sMenuBack 
SaveOptions()
If go=1
 If foc=6 Then screen=4
 If foc=7 Then screen=5
 If foc=8 Then screen=3
EndIf
If go=-1 Then screen=1
End Function

;//////////////////////////////////////////////////////////////////////////////
;--------------------------- 3. DISPLAY OPTIONS -------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function DisplayOptions()
;frame rating
timer=CreateTimer(30)
;MAIN LOOP
foc=10 : oldfoc=foc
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
	  If foc=9 Then go=1
	  If foc=10 Then go=-1
	 EndIf
	EndIf
	
	;CONFIGURATION 
	oldRes=optGameRes
	If gotim>20 And keytim=0
	 ;highlight option
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=6
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=6 
	 ;search left
	 If KeyDown(203) Or JoyXDir()=-1 Or MouseDown(2)
	  If foc=1 Then optGameRes=optGameRes-1 : PlaySound sMenuBrowse : keytim=6
	  If foc=2 Then optMenuRes=optMenuRes-1 : PlaySound sMenuBrowse : keytim=6
	  If foc=3 Then optDefaultCam=optDefaultCam-1 : PlaySound sMenuBrowse : keytim=3
	  If foc=4 Then optFog=optFog-1 : PlaySound sMenuBrowse : keytim=6
	  If foc=5 Then optDetail=optDetail-1 : PlaySound sMenuBrowse : keytim=6
	  If foc=6 Then optShadows=optShadows-1 : PlaySound sMenuBrowse : keytim=6
	  If foc=7 Then optFX=optFX-1 : PlaySound sMenuBrowse : keytim=6
	  If foc=8 Then optGore=optGore-1 : PlaySound sMenuBrowse : keytim=6 
	 EndIf
	 ;search right
	 If KeyDown(205) Or JoyXDir()=1 Or MouseDown(1)
	  If foc=1 Then optGameRes=optGameRes+1 : PlaySound sMenuBrowse : keytim=6
	  If foc=2 Then optMenuRes=optMenuRes+1 : PlaySound sMenuBrowse : keytim=6
	  If foc=3 Then optDefaultCam=optDefaultCam+1 : PlaySound sMenuBrowse : keytim=3
	  If foc=4 Then optFog=optFog+1 : PlaySound sMenuBrowse : keytim=6
	  If foc=5 Then optDetail=optDetail+1 : PlaySound sMenuBrowse : keytim=6
	  If foc=6 Then optShadows=optShadows+1 : PlaySound sMenuBrowse : keytim=6
	  If foc=7 Then optFX=optFX+1 : PlaySound sMenuBrowse : keytim=6
	  If foc=8 Then optGore=optGore+1 : PlaySound sMenuBrowse : keytim=6 
	 EndIf 
	EndIf  
	;limits
	If foc<1 Then foc=10
	If foc>10 Then foc=1 
	If optGameRes<1 Then optGameRes=1
	If optGameRes>5 Then optGameRes=5
	If oldRes<>optGameRes Then optMenuRes=optGameRes
	If optMenuRes<2 Then optMenuRes=2
	If optMenuRes>5 Then optMenuRes=5 
	If optDefaultCam<1 Then optDefaultCam=34
	If optDefaultCam>34 Then optDefaultCam=1 
	If optFog<0 Then optFog=1
	If optFog>1 Then optFog=0
	If optDetail<0 Then optDetail=0
	If optDetail>2 Then optDetail=2 
	If optShadows<0 Then optShadows=0
	If optShadows>2 Then optShadows=2 
	If optFX<0 Then optFX=0
	If optFX>2 Then optFX=2
	If optGore<0 Then optGore=0
	If optGore>2 Then optGore=2    
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 DrawImage gBackground,rX#(400),rY#(300)
 DrawImage gLogo(2),rX#(400),rY#(65) 
 ;options
 y=150
 DrawOption(1,rX#(400),rY#(y),"Game Resolution",textResX$(optGameRes)+" x "+textResY$(optGameRes)) : y=y+34
 DrawOption(2,rX#(400),rY#(y),"Menu Resolution",textResX$(optMenuRes)+" x "+textResY$(optMenuRes)) : y=y+40
 GetCamera(optDefaultCam)
 namer$=camName$(camType,0)
 If camName$(camType,camOption)<>"" Then namer$=namer$+" "+camName$(camType,camOption)
 DrawOption(3,rX#(400),rY#(y),"Default Camera",namer$) : y=y+34
 DrawOption(4,rX#(400),rY#(y),"Fog Effect",textOnOff$(optFog)) : y=y+34
 DrawOption(5,rX#(400),rY#(y),"Arena Detail",textDetail$(optDetail)) : y=y+40 
 DrawOption(6,rX#(400),rY#(y),"Shadows",textShadows$(optShadows)) : y=y+34  
 DrawOption(7,rX#(400),rY#(y),"Particle FX",textFX$(optFX)) : y=y+34 
 DrawOption(8,rX#(400),rY#(y),"Gore",textGore$(optGore)) : y=y+40  
 DrawOption(9,rX#(400),rY#(515),">>> PREFERENCES >>>","")  
 DrawOption(10,rX#(400),rY#(550),"<<< SAVE & EXIT <<<","")  
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect  
 DrawImage gCursor,MouseX(),MouseY()

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
FreeTimer timer
If go=1 Then PlaySound sMenuGo Else PlaySound sMenuBack 
SaveOptions()
If go=1 Then screen=2
If go=-1 Then screen=1
End Function

;//////////////////////////////////////////////////////////////////////////////
;---------------------------- 4. REDEFINE KEYS --------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function RedefineKeys()
;frame rating
timer=CreateTimer(30)
;MAIN LOOP
foc=8 : oldfoc=foc : screenCall=0
go=0 : gotim=0 : keytim=20
While go=0

 If screenCall=0 Then Cls

 frames=WaitTimer(timer)
 For framer=1 To frames
	
	;timers
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PORTAL
    gotim=gotim+1
	If gotim>20 And keytim=0 And screenCall=0
	 ;leave
	 If KeyDown(1) Then go=-1
	 ;proceed
	 If KeyDown(28) Or ButtonPressed() Or MouseDown(1)
	  If foc=8 Then go=-1
	 EndIf
	EndIf
	
	;CONFIGURATION 
	If gotim>20 And keytim=0 And screenCall=0
	 ;highlight options
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=6
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=6
	 If foc<1 Then foc=8
	 If foc>8 Then foc=1
	 ;activate
	 If KeyDown(28) Or ButtonPressed() Or MouseDown(1)
	  ;enter new command
	  If foc=<6
	   PlaySound sMenuBrowse : keytim=20
	   callX=MouseX() : callY=MouseY()
	   screenCall=foc
	  EndIf
	  ;restore defaults
	  If foc=7
	   PlaySound sTrash : keytim=20
	   keyUpperLeft=30 : keyUpperRight=31
	   keyLowerLeft=44 : keyLowerRight=45
	   keySwitch=29 : keyTaunt=57
	  EndIf
	 EndIf 
	EndIf   
	
	;INPUT DELAY
    If screenCall>0 And keytim=0
     If screenCall=1 Then keyUpperLeft=AssignKey(keyUpperLeft)
     If screenCall=2 Then keyUpperRight=AssignKey(keyUpperRight)
     If screenCall=3 Then keyLowerLeft=AssignKey(keyLowerLeft)
     If screenCall=4 Then keyLowerRight=AssignKey(keyLowerRight)
     If screenCall=5 Then keySwitch=AssignKey(keySwitch)
     If screenCall=6 Then keyTaunt=AssignKey(keyTaunt)
    EndIf
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 DrawImage gBackground,rX#(400),rY#(300)
 DrawImage gLogo(2),rX#(400),rY#(65) 
 ;lock mouse
 If screenCall>0 Then MoveMouse callX,callY
 ;options
 SetFont font(1)
 y=150
 If screenCall=1 Then namer$="Press New Key" Else namer$="'"+Key$(keyUpperLeft)+"' Key"
 DrawOption(1,rX#(400),rY#(y),"Upper Left Punch",namer$) : y=y+34
 If screenCall=2 Then namer$="Press New Key" Else namer$="'"+Key$(keyUpperRight)+"' Key"
 DrawOption(2,rX#(400),rY#(y),"Upper Right Punch",namer$) : y=y+38
 If screenCall=3 Then namer$="Press New Key" Else namer$="'"+Key$(keyLowerLeft)+"' Key"
 DrawOption(3,rX#(400),rY#(y),"Lower Left Punch",namer$) : y=y+32
 If screenCall=4 Then namer$="Press New Key" Else namer$="'"+Key$(keyLowerRight)+"' Key"
 DrawOption(4,rX#(400),rY#(y),"Lower Right Punch",namer$) : y=y+38
 If screenCall=5 Then namer$="Press New Key" Else namer$="'"+Key$(keySwitch)+"' Key"
 DrawOption(5,rX#(400),rY#(y),"Switch Focus",namer$) : y=y+32
 If screenCall=6 Then namer$="Press New Key" Else namer$="'"+Key$(keyTaunt)+"' Key"
 DrawOption(6,rX#(400),rY#(y),"Taunt",namer$) : y=y+45
 DrawOption(7,rX#(400),rY#(y),"RESTORE DEFAULTS","")
 DrawOption(8,rX#(400),rY#(550),"<<< BACK <<<","")
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect  
 DrawImage gCursor,MouseX(),MouseY()

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
FreeTimer timer
If go=1 Then PlaySound sMenuGo Else PlaySound sMenuBack 
screen=2
End Function

;//////////////////////////////////////////////////////////////////////////////
;--------------------------- 5. REDEFINE GAMEPAD ------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function RedefineGamepad()
;frame rating
timer=CreateTimer(30)
;MAIN LOOP
foc=8 : oldfoc=foc : screenCall=0
go=0 : gotim=0 : keytim=20
While go=0

 If screenCall=0 Then Cls

 frames=WaitTimer(timer)
 For framer=1 To frames
	
	;timers
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PORTAL
    gotim=gotim+1
	If gotim>20 And keytim=0 And screenCall=0
	 ;leave
	 If KeyDown(1) Then go=-1
	 ;proceed
	 If KeyDown(28) Or ButtonPressed() Or MouseDown(1)
	  If foc=8 Then go=-1
	 EndIf
	EndIf
	
	;CONFIGURATION 
	If gotim>20 And keytim=0 And screenCall=0
	 ;highlight options
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=6
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=6
	 If foc<1 Then foc=8
	 If foc>8 Then foc=1
	 ;activate
	 If KeyDown(28) Or ButtonPressed() Or MouseDown(1)
	  ;enter new command
	  If foc=<6
	   PlaySound sMenuBrowse : keytim=20
	   callX=MouseX() : callY=MouseY()
	   screenCall=foc
	  EndIf
	  ;restore defaults
	  If foc=7
	   PlaySound sTrash : keytim=20
	   buttUpperLeft=1 : buttUpperRight=2
	   buttLowerLeft=3 : buttLowerRight=4
	   buttSwitch=5 : buttTaunt=7
	  EndIf
	 EndIf 
	EndIf   
	
	;INPUT DELAY
    If screenCall>0 And keytim=0
     If screenCall=1 Then buttUpperLeft=AssignButton(buttUpperLeft)
     If screenCall=2 Then buttUpperRight=AssignButton(buttUpperRight)
     If screenCall=3 Then buttLowerLeft=AssignButton(buttLowerLeft)
     If screenCall=4 Then buttLowerRight=AssignButton(buttLowerRight)
     If screenCall=5 Then buttSwitch=AssignButton(buttSwitch)
     If screenCall=6 Then buttTaunt=AssignButton(buttTaunt)
    EndIf
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 DrawImage gBackground,rX#(400),rY#(300)
 DrawImage gLogo(2),rX#(400),rY#(65) 
 ;lock mouse
 If screenCall>0 Then MoveMouse callX,callY
 ;options
 y=150
 If screenCall=1 Then namer$="Press New Button" Else namer$="Button "+buttUpperLeft
 DrawOption(1,rX#(400),rY#(y),"Upper Left Punch",namer$) : y=y+34
 If screenCall=2 Then namer$="Press New Button" Else namer$="Button "+buttUpperRight
 DrawOption(2,rX#(400),rY#(y),"Upper Right Punch",namer$) : y=y+38
 If screenCall=3 Then namer$="Press New Button" Else namer$="Button "+buttLowerLeft
 DrawOption(3,rX#(400),rY#(y),"Lower Left Punch",namer$) : y=y+32
 If screenCall=4 Then namer$="Press New Button" Else namer$="Button "+buttLowerRight
 DrawOption(4,rX#(400),rY#(y),"Lower Right Punch",namer$) : y=y+38
 If screenCall=5 Then namer$="Press New Button" Else namer$="Button "+buttSwitch
 DrawOption(5,rX#(400),rY#(y),"Switch Focus",namer$) : y=y+32
 If screenCall=6 Then namer$="Press New Button" Else namer$="Button "+buttTaunt
 DrawOption(6,rX#(400),rY#(y),"Taunt",namer$) : y=y+45
 DrawOption(7,rX#(400),rY#(y),"RESTORE DEFAULTS","")
 DrawOption(8,rX#(400),rY#(550),"<<< BACK <<<","")
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect  
 DrawImage gCursor,MouseX(),MouseY()

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
FreeTimer timer
If go=1 Then PlaySound sMenuGo Else PlaySound sMenuBack 
screen=2
End Function

;//////////////////////////////////////////////////////////////////////////////
;--------------------------- 10. SLOT SELECTION -------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function SelectSlot()
;frame rating
timer=CreateTimer(30)
;MAIN LOOP
foc=5 : oldfoc=foc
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
	  If foc=>0 And foc=<3 Then go=1
	  If foc=4 And game=1 Then go=1
	  If foc=5 Then go=-1
	  ;block access
	  If go=1 And game=0 And foc=>1 And foc=<3
       If slotActive(foc)=0 Then BlockAccess()
      EndIf 
      ;resetting process
      If foc=4 And game=0
       If confirmer=0 Then confirmer=1 : PlaySound sMenuGo : keytim=10
	   If confirmer=1 And keytim=0
	    Loader("Please Wait","Restoring Backup Universe")
	    PlaySound sMenuBrowse : keytim=10
	    LoadWorld(-1)
	    LoadChars(-1)
	    LoadPhotos(-1)
	    Loader("Please Wait","Replacing Current Universe")
	    SaveWorld(0)
	    SaveChars(0)
	    SavePhotos(0)
	    PlaySound sTrash : confirmer=0
       EndIf
      EndIf
	 EndIf
	EndIf
	
	;CONFIGURATION 
	If gotim>20 And keytim=0
	 ;highlight option
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=6
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=6 
	 ;delete records
	 If (KeyDown(14) Or KeyDown(211)) And foc=>1 And foc=<3
	  If slotActive(foc)>0
	   PlaySound sTrash : keytim=10
	   slotActive(foc)=0
	  EndIf
	 EndIf   
	EndIf  
	;limits
	If game=0 And screenAgenda<>1
	 If foc=4 And oldfoc>4 Then foc=3
	 If foc=4 And oldfoc<4 Then foc=5 
	EndIf
	If game=1
	 If foc<1 Then foc=5
	 If foc>5 Then foc=1 
	Else
	 If foc<0 Then foc=5
	 If foc>5 Then foc=0     
    EndIf
    ;reset confirmer
	If foc<>4 Then confirmer=0
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 DrawImage gBackground,rX#(400),rY#(300)
 DrawImage gLogo(1),rX#(400),rY#(135)
 DrawImage gMDickie,rX#(400),rY#(530) 
 ;previews
 If game=1 Then y=260 Else y=290
 If foc=>1 And foc=<3
  If slotActive(foc)>0 And slotPreview(foc)>0
   photoX=rX#(400)-190 : photoY=rY#(y+(35*(foc-1)))
   DrawImage slotPreview(foc),photoX,photoY
   Color 0,0,0 : Rect photoX-116,photoY-58,232,117,0
   Color 225,0,0 : Rect photoX-115,photoY-57,230,115,0
   Color 0,0,0 : Rect photoX-114,photoY-56,228,113,0
  EndIf
 EndIf
 ;options
 If game=1 Then y=260 Else y=290
 If game=0 Then DrawOption(0,rX#(400),rY#(y)-40,"DEFAULT UNIVERSE","")
 For count=1 To 3
  If game=0
   If slotActive(count)>0 Then namer$="CAREER "+count+"'S UNIVERSE" Else namer$="EMPTY"
  EndIf
  If game=1
   If slotActive(count)>0 Then namer$="RESUME CAREER "+count Else namer$="NEW CAREER"
  EndIf
  DrawOption(count,rX#(400),rY#(y),namer$,"")
  If slotActive(count)=0 And game=0 Then DrawImage gMenu(0),rX#(400),rY#(y)
  y=y+35
 Next
 If game=0 And screenAgenda=1
  If confirmer=1 Then namer$="ARE YOU SURE?" Else namer$="RESET UNIVERSE"
  DrawOption(4,rX#(400),rY#(y+5),namer$,"")
 EndIf 
 If game=1 
  DrawOption(4,rX#(400),rY#(y+10),"HALL OF FAME","")
  DrawImage gCrown,rX#(400),rY#(y+10)-15
 EndIf
 DrawOption(5,rX#(400),rY#(445),"<<< BACK <<<","")  
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect  
 DrawImage gCursor,MouseX(),MouseY()

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
FreeTimer timer
If go=1 Then PlaySound sMenuGo Else PlaySound sMenuBack 
If go=-1 Then screen=1
If go=1 And foc=4 Then screen=26
;access slot
If go=1 And foc=>0 And foc=<3
 If game=1 And slotActive(foc)=0
  If SlotUsable(foc)
   targetSlot=foc
   screen=27
  Else
   Loader("Please Wait","Generating Career")
   SwitchSlot(0)
   slot=foc 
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
 Else
  If slot<>foc Then Loader("Please Wait","Restoring Data")
  SwitchSlot(foc)
  screen=11
  If screenAgenda=11 Then cupSlot=foc : screen=16 
  If game=1 Then cupSlot=3+slot : gamScroll=-((GetMonth(gamDate)-1)*125) : screen=20
 EndIf
EndIf
End Function

;//////////////////////////////////////////////////////////////////////////////
;-------------------------- 11. ROSTER SELECTION ------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function SelectRoster()
;editor locks
If fedLocked(1)=0 And fedLocked(2)=0 And fedLocked(3)=0
 fedLocked(4)=0
 fedLocked(5)=0
EndIf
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
	flashTim=flashTim+1
	If flashTim>20 Then flashTim=0  
	
	;PORTAL
    gotim=gotim+1
	If gotim>20 And keytim=0
	 ;leave
	 If KeyDown(1) Then go=-1
	 ;proceed
	 If KeyDown(28) Or ButtonPressed() Or MouseDown(1)
	  If foc=6 Then go=-1 Else go=1
	  ;block access
	  If go=1 And screenAgenda=1 And foc=>1 And foc=<5
       If fedLocked(foc) Then BlockAccess()
      EndIf  
	 EndIf
	EndIf
	
	;CONFIGURATION 
	If gotim>20 And keytim=0
	 ;highlight option
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=6
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=6 
	 ;unlock cheat
	 If screenAgenda=1 And KeyDown(207) And KeyDown(38)
	  PlaySound sCrowd(6) : keytim=10
	  For count=1 To 5
	   fedLocked(count)=0
	  Next
	 EndIf 
	 ;reset locks cheat
	 If screenAgenda=1 And KeyDown(29) And KeyDown(19)
	  PlaySound sTrash : keytim=10
	  For count=1 To 5
	   fedLocked(count)=1
	  Next
	 EndIf     
	EndIf  
	;limits
	If foc<0 Then foc=6
	If foc>6 Then foc=0    
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 DrawImage gBackground,rX#(400),rY#(300)
 DrawImage gLogo(1),rX#(400),rY#(135)
 DrawImage gMDickie,rX#(400),rY#(530) 
 ;options
 y=235
 DrawOption(0,rX#(400),rY#(y),"Show All","")
 For count=1 To 5
  showX=rX#(400)
  If count=1 Then showY=rY#(y+36)
  If count=2 Then showY=rY#(y+68)
  If count=3 Then showY=rY#(y+100)
  If count=4 Then showY=rY#(y+136)
  If count=5 Then showY=rY#(y+168)
  If MouseX()=>showX-90 And MouseX()<showX+90 And MouseY()>showY-12 And MouseY()<showY+15 Then foc=count
  If foc=count Then DrawImage gMenu(1),showX,showY
  If foc<>count Then DrawImage gMenu(2),showX,showY
  If count=<3 Then DrawImage gBelt(count),showX,showY+5
  ;If count=>4 Then DrawImage gCrown,showX,showY-10
  SqueezeFont(fedName$(count),155,3)
  r=180 : g=180 : b=90
  If foc=count Then r=255 : g=255 : b=130
  Outline(fedName$(count),showX,showY-1,0,0,0,r,g,b) 
  If screenAgenda=1 And fedLocked(count) 
   DrawImage gMenu(0),showX,showY
   If foc=count And flashTim=<14
    SetFont font(3)
    If count=<3 Then namer$="Win The Title!"
    If count=>4 Then namer$="Win All Titles!"
    ;SqueezeFont(namer$,155,3)
    Outline(namer$,showX,showY,0,0,0,220,150,250)
   EndIf
  EndIf 
 Next
 DrawOption(6,rX#(400),rY#(445),"<<< BACK <<<","")  
 ;indicate career location
 If game=1 Or (screenAgenda=1 And slot>0)
  If charFed(gamChar)=1 Then DrawImage gControl(2),rX#(400)-70,rY#(y+36)
  If charFed(gamChar)=2 Then DrawImage gControl(2),rX#(400)-70,rY#(y+68)
  If charFed(gamChar)=3 Then DrawImage gControl(2),rX#(400)-70,rY#(y+100)
 EndIf
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect  
 DrawImage gCursor,MouseX(),MouseY()

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
FreeTimer timer
If go=1 Then PlaySound sMenuGo Else PlaySound sMenuBack 
editFoc=0 : editScroll=0 : editFilter=0
If screenAgenda=<1 ;editing/playing
 If go=-1 Then screen=1
 If go=1 Then fed=foc : screen=12 
EndIf
If screenAgenda=2 ;studying in career
 If go=-1 Then screen=20
 If go=1 Then fed=foc : screen=12
EndIf
If screenAgenda=4 ;arrange match
 If go=-1 Then screen=20
 If go=1 Then fed=foc : screen=12
EndIf
If screenAgenda=11 ;tournament setup
 If go=-1 Then screen=16
 If go=1 Then fed=foc : screen=12
EndIf
End Function

;//////////////////////////////////////////////////////////////////////////////
;------------------------- 12. CHARACTER SELECTION ----------------------------
;//////////////////////////////////////////////////////////////////////////////
Function SelectCharacter()
;assess player count
no_plays=2;+optReferee
If screenAgenda>0 Then no_plays=1
If screenAgenda=11 Then no_plays=optCupSize
;rank managers automatically
If fed=4
 If fedBooker(4)=0 Or charFed(fedBooker(4))<>4
  Repeat
   fedBooker(4)=Rnd(1,no_chars)
  Until charFed(fedBooker(4))=4
 EndIf
 GetRankings(8)
 RankRoster() 
 JumpToRank(fedBooker(4),1)
EndIf
;pre-empt translated ranks
If fed=0
 For char=1 To no_chars
  charTranslatedRank(char)=TranslateRank(char,0);TranslateRank(char,1)
 Next
EndIf
GetRankings(editFilter)
;reset selection status
For cyc=1 To optPlayLim
 pChar(cyc)=0
 pControl(cyc)=0
Next
For char=1 To no_chars
 charSelected(char)=-1
Next
;frame rating
timer=CreateTimer(30)
;MAIN LOOP
cloner=0 : scroll=editScroll
foc=editFoc : oldfoc=foc
go=0 : gotim=0 : keytim=10
While go=0

 Cls
 frames=WaitTimer(timer)
 For framer=1 To frames
	
	;timers
	keytim=keytim-1
	If keytim<1 Then keytim=0
	flashTim=flashTim+1
	If flashTim>20 Then flashTim=0   
	
	;PORTAL
	chosen=CountSelected()
    gotim=gotim+1
	If gotim>20 And keytim=0
	 ;leave (break cloning)
	 If KeyDown(1) And cloner=0 Then go=-1 
	 If (KeyDown(1) Or MouseDown(1)) And cloner>0 Then cloner=0 : PlaySound sMenuBack : keytim=10
	 ;proceed
	 If KeyDown(28) Or ButtonPressed() Or (MouseDown(1) And MouseX()=>rX#(400)-325 And MouseX()=<rX#(400)+325)
	  If foc=0 
	   If no_plays>1 And chosen=no_plays Then go=1 
	   If no_plays=1 Or (no_plays>1 And chosen<no_plays) Then go=-1
	  EndIf
	  If foc=>1 And foc=<no_boxes And no_plays=1 And subFoc=-1 And screenAgenda<>2 Then go=1
	  If game=1 And screenAgenda=4 And fedRank(fed,foc)=gamChar Then BlockAccess()
	 EndIf
	EndIf
	
	;ASSESS ROSTER
	;count character slots
	no_boxes=0 
    For count=1 To no_chars
     If fedRank(fed,count)>0 Then no_boxes=no_boxes+1
    Next
    ;add one for editing
    If screenAgenda=1 And fed>0 And no_chars<optCharLim And fedSize(fed)<optRosterLim
     no_boxes=fedSize(fed)+1
     charName$(no_chars+1)="~ NEW CHARACTER ~"
     fedRoster(fed,no_boxes)=no_chars+1
     fedRank(fed,no_boxes)=no_chars+1
     charPhoto(no_chars+1)=charPhoto(0)
    EndIf
    ;identify career player
    If game=1 And gotim=1
     For cyc=1 To no_boxes
      If fedRank(fed,cyc)=gamChar Then foc=cyc
     Next
    EndIf

	;CONFIGURATION
	If gotim>20 And keytim=0
	 ;FIDDLES
	 If screenAgenda=1 And foc=>1 And foc=<fedSize(fed)
	  ;switch divisions
	  If fed>0 And (fedSize(fed)>3 Or fed=5)
	   For count=1 To 5
	    If KeyDown(count+1) And fedSize(count)<optRosterLim And fed<>count
	     If count=<3 Or fedRank(fed,foc)<>gamChar Or slot=0
	      PlaySound sSwing : keytim=20
	      MoveChar(fedRank(fed,foc),count)
	      editFilter=0 
	      GetRankings(editFilter)
	     EndIf
	    EndIf
	   Next 
	  EndIf
	  ;invent history
	  If KeyDown(29) And KeyDown(35)
	   PlaySound sPaper : keytim=20
	   char=fedRank(fed,foc)
	   If charAge(char)>40 Then charPeaked(char)=charAge(char) Else charPeaked(char)=0
       charMatches(char)=charAge(char)-16
       If charMatches(char)<1 Then charMatches(char)=1
       charMatches(char)=Rnd(charMatches(char),charMatches(char)*4)
       charWins(char)=Int(PercentOf#(charMatches(char),AverageStats(char)))
       charWins(char)=Rnd(charWins(char),charMatches(char))
       If charWins(char)>charMatches(char) Then charWins(char)=charMatches(char)
       GenerateContract(char)
      EndIf
	 EndIf
	 ;SELECTION
	 ;browse slots
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=4
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=4
     If foc<0 Then foc=no_boxes	
     If foc>no_boxes Then foc=0	
	 ;select or toggle control
	 If KeyDown(28) Or ButtonPressed() Or (MouseDown(1) And MouseX()=>rX#(400)-325 And MouseX()=<rX#(400)+325)
	  If no_plays>1 And foc>0 And fedRank(fed,foc)<>no_chars+1 And subFoc=-1
	   char=fedRank(fed,foc)
	   For cyc=1 To no_plays
	    If pChar(cyc)=0 And charSelected(char)=-1 Then pChar(cyc)=char : Exit
	   Next
	   If no_plays>1 And (CountSelected()<no_plays Or charSelected(char)=>0)
	    PlaySound sMenuBrowse : keytim=10
	    charSelected(char)=charSelected(char)+1
	    If charSelected(char)=1 And ControlUsed(char,1) Then charSelected(char)=charSelected(char)+1
	    If charSelected(char)=2 And ControlUsed(char,2) Then charSelected(char)=charSelected(char)+1
	    If charSelected(char)>2 Then charSelected(char)=-1
	   EndIf
	  EndIf
	 EndIf
	 ;change rank criteria
	 If MouseDown(1) And subFoc=>0 And subFoc=<11
	  PlaySound sMenuGo : keytim=10
	  editFilter=subFoc : scroll=0 
	  GetRankings(editFilter)
	 EndIf 
	 ;CLONING/SWITCHING
	 If screenAgenda=1 
	  If KeyDown(57) Or (MouseDown(2) And MouseX()=>rX#(400)-325 And MouseX()=<rX#(400)+325)
	   ;initiate
	   If foc>0 And fedRank(fed,foc)<>no_chars+1 And cloner=0 Then cloner=foc : PlaySound sMenuGo : keytim=10
	   ;cancel
	   If cloner>0 And cloner=foc And keytim=0 Then cloner=0 : PlaySound sMenuBack : keytim=10
	   ;execute
	   If cloner>0 And cloner<>foc And keytim=0
	    PlaySound sMenuGo : keytim=10
	    ;If screenAgenda=1 ;cloning
         ;CopyChar(fedRank(fed,cloner),fedRank(fed,foc))
         ;charPhoto(fedRank(fed,foc))=CopyImage(charPhoto(fedRank(fed,cloner))) 
         ;SaveImage(charPhoto(fedRank(fed,foc)),"Data/Slot0"+slot+"/Portraits/Photo"+Dig$(fedRank(fed,foc),100)+".bmp")
        ;Else ;switching
         oldSlot=fedRank(fed,foc)
         fedRank(fed,foc)=fedRank(fed,cloner)
         fedRank(fed,cloner)=oldSlot
         If charFed(fedRank(fed,foc))=charFed(fedRank(fed,cloner))
          oldRank=charRank(fedRank(fed,foc))
          charRank(fedRank(fed,foc))=charRank(fedRank(fed,cloner))
          charRank(fedRank(fed,cloner))=oldRank
         EndIf
         oldBooker=fedBooker(fed)
         If fedRank(fed,foc)=oldBooker Then fedBooker(fed)=fedRank(fed,cloner)
         If fedRank(fed,cloner)=oldBooker Then fedBooker(fed)=fedRank(fed,foc)
        ;EndIf
        cloner=0 
        ;increment roster?
        If foc=fedSize(fed)+1
 	     fedSize(fed)=foc : no_chars=no_chars+1
         If no_chars>optCharLim Then no_chars=optCharLim
         fedRoster(fed,foc)=no_chars
         charFed(no_chars)=fed
        EndIf
	   EndIf
	  EndIf
	 EndIf
	EndIf
	;bind controls to player (or remove)
	For cyc=1 To no_plays
	 pControl(cyc)=0
	 If charSelected(pChar(cyc))=-1 Then pChar(cyc)=0 
	 If charSelected(pChar(cyc))>0 Then pControl(cyc)=charSelected(pChar(cyc))
	Next
	
	;SCROLLING
	no_displays=((rY#(510)-rY#(150))/32)+1
	If no_boxes>no_displays
	 If MouseDown(1) And keytim=0 
	  If fed=0 Then scrollSpeed=2 Else scrollSpeed=4
	  If subFoc=20 Then scroll=scroll+32 : PlaySound sMenuBrowse : keytim=scrollSpeed
	  If subFoc=21 Then scroll=scroll-32 : PlaySound sMenuBrowse : keytim=scrollSpeed
	 EndIf
	 If scroll>0 Then scroll=0
	 If scroll<-((no_boxes-no_displays)*32) Then scroll=-((no_boxes-no_displays)*32)
	 If foc=>1 And foc=<no_boxes And foc<>oldfoc
	  If foc>no_displays And scroll>-((foc-no_displays)*32) Then scroll=-((foc-no_displays)*32)
	  If scroll<-((foc-1)*32) Then scroll=-((foc-1)*32) 
	 EndIf
    EndIf
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 DrawImage gBackground,rX#(400),rY#(300)
 DrawImage gLogo(2),rX#(400),rY#(65)
 ;profile
 If foc=>1 And foc=<no_boxes And fedRank(fed,foc)=<no_chars
  DrawProfile(fedRank(fed,foc),-1,-1,0)
 EndIf
 ;CHARACTER BOXES
 subFoc=-1
 x=rX#(400)-170 : listY=rY#(150)
 sourceX=0 : sourceY=0
 targetX=0 : targetY=0
 For rank=1 To no_boxes
  char=fedRank(fed,rank)
  y=listY+scroll
  If char>0 And y=>rY#(150) And y=<rY#(510)
   ;mouse hotspots
   If MouseX()>x-155 And MouseX()<x+495 And MouseY()>y-14 And MouseY()<y+16
    foc=rank
    If MouseX()=<x-100 Then subFoc=0
    statX=x+103
    For count=1 To 10
     If MouseX()=>statX-7 And MouseX()=<statX+22 Then subFoc=count
     statX=statX+30
    Next
    If MouseX()=>x+396 Then subFoc=11
   EndIf
   ;rank
   If char=<no_chars
    ;GetStatColour(charRank(char),charOldRank(char))
    ;r=ColorRed() : g=ColorGreen() : b=ColorBlue()
    ;If charFed(char)=>4 Then r=255 : g=255 : b=255
    r=255 : g=255 : b=255
    If foc<>rank Then r=r-(r/4) : g=g-(g/4) : b=b-(b/4)
    If foc=rank And subFoc=0 Then r=255 : g=240 : b=100
    namer$="#"+charRank(char)
    If fed=0 Then namer$="#"+charTranslatedRank(char)
    SqueezeFont(namer$,55,5)
    OutlineStraight(namer$,(x-106)-StringWidth(namer$),y,0,0,0,r,g,b)
   EndIf
   ;name box
   If foc=rank
    DrawImage gMenu(1),x,y
    DrawImage gMenuPortrait,x-87,y 
    Color 200,200,200 : Rect x-100,y-13,27,25,0
   Else
    DrawImage gMenu(2),x,y
    DrawImage gMenuPortrait,x-87,y
    Color 100,100,100 : Rect x-100,y-13,27,25,0
   EndIf
   DrawImageRect charPhoto(char),x-60,(y+64)-11,27,(64-PortraitHead(char))-10,23,21
   If charSelected(char)=>0 And no_plays>1
    DrawImage gControl(charSelected(char)),x-72,y
    If screenAgenda=11
     For v=1 To optCupSize
      If char=pChar(v) Then SetFont font(4) : Outline(v,x-87,y,0,0,0,200,100,200)
     Next
    Else
     If char=pChar(1) Then SetFont font(4) : Outline("1",x-87,y,0,0,0,225,50,50)
     If char=pChar(2) Then SetFont font(4) : Outline("2",x-87,y,0,0,0,100,100,250)
    EndIf
   EndIf
   If game=1 Or (screenAgenda=1 And slot>0)
    If char=gamChar Then DrawImage gControl(2),x-72,y
   EndIf
   If charFed(char)=<3 And charRank(char)=1 Then DrawImage gBelt(charFed(char)),x,y+5
   If charFed(char)=4 And char=fedBooker(charFed(char)) Then DrawImage gCrown,x,y-15
   SqueezeFont(charName$(char),145,3)
   r=180 : g=180 : b=90
   If foc=rank Then r=255 : g=255 : b=130
   Outline(charName$(char),x,y-1,0,0,0,r,g,b)
   ;SetFont font(0)
   ;If charPunch(char,3)=23 Or charPunch(char,3)=24 Or charPunch(char,4)=33 Or charPunch(char,4)=34 Or (charPunch(char,9)=>83 And charPunch(char,9)=<86) Or (charPunch(char,10)=>93 And charPunch(char,10)=<96)
    ;Outline("CHECK PUNCHES",x+50,y-7,0,0,0,250,0,0)
   ;EndIf
   ;If (charTaunt(char,1)=>10 And charTaunt(char,1)=<14) Or (charTaunt(char,2)=>10 And charTaunt(char,2)=<14) Or (charTaunt(char,3)=>10 And charTaunt(char,3)=<14)
    ;Outline("CHECK TAUNTS",x+50,y+7,0,0,0,0,250,0)
   ;EndIf
   ;statistics
   If char=<no_chars
    statX=x+103
    For count=1 To 10
     DrawStatBox(rank,char,count,statX,y)
     statX=statX+30
    Next
   EndIf
   ;health meter
   If char=<no_chars
    Color 0,0,0 : Rect x+393,y-4,100,10,1
    Color 200,0,0 : Rect x+392,y-5,100,10,1
    Color 130,0,0 : Rect x+392,y-5,100,10,0
    If game=0 And screenAgenda=0 Then meter=100 Else meter=charHealth(char)
    Color 0,200,0 : Rect x+392,y-5,meter,10,1
    Color 0,130,0 : Rect x+392,y-5,meter,10,0
    If foc=rank And subFoc=11
     Color 0,0,0 : Rect x+391,y-6,102,12,0
     Color 255,240,100 : Rect x+390,y-7,104,14,0
     Color 0,0,0 : Rect x+389,y-8,106,16,0
    EndIf
    If (game=1 Or screenAgenda<>0) And InjuryStatus(char)>0
     DrawImage gInjury,x+400,y
     SetFont font(1)
     OutlineStraight(InjuryStatus(char),x+412,y-1,0,0,0,250,150,150)
     OutlineStraight(" weeks",(x+412)+StringWidth(Str(InjuryStatus(char))),y-2,0,0,0,250,150,150)
    EndIf
   EndIf
   ;cloning data
   If cloner=rank Then sourceX=x : sourceY=y 
   If foc=rank 
    targetX=x : targetY=y 
    SetFont font(1)
    ;If cloner>0 And cloner<>rank And screenAgenda=1 Then Outline("RIGHT CLICK TO CLONE",x,y+12,0,0,0,255,240,100)
    If cloner>0 And cloner<>rank Then Outline("RIGHT CLICK TO SWITCH",x,y+12,0,0,0,255,240,100)
    If cloner>0 And cloner=rank Then Outline("RIGHT CLICK TO CANCEL",x,y+12,0,0,0,255,240,100)
   EndIf
  EndIf
  ;increment
  listY=listY+32
 Next
 ;plot clone line
 If cloner>0 And foc<>cloner And targetY>0 
  DrawLine(sourceX,sourceY,sourceX-87,GetCentre#(sourceY,targetY),255,240,100)
  DrawLine(sourceX-87,GetCentre#(sourceY,targetY),targetX,targetY,255,240,100)
 EndIf
 ;stat headers
 If no_boxes>0
  x=rX#(400)-67 : y=rY#(150)
  For count=1 To 10
   stat=count
   If count=>2 And count=<7
    If fed=4 Or (charFed(fedRank(fed,foc))=4) Then stat=count+9
   EndIf 
   DrawImage gStat(stat),(x-5)+(ImageWidth(gStat(stat))/2),(y-15)-(ImageHeight(gStat(stat))/2) 
   x=x+30
  Next
 EndIf
 ;list browsers
 If no_boxes>no_displays 
  If scroll<0
   DrawImage gList(1),rX#(400)-360,rY#(150)
   DrawImage gList(1),rX#(400)+360,rY#(150)
   If MouseY()>rY#(150)-20 And MouseY()<rY#(150)+20
    If MouseX()>rX#(400)-375 And MouseX()<rX#(400)-340 Then subFoc=20
    If MouseX()>rX#(400)+345 And MouseX()<rX#(400)+380 Then subFoc=20
   EndIf
   If subFoc=20
    DrawImage gList(3),rX#(400)-360,rY#(150)
    DrawImage gList(3),rX#(400)+360,rY#(150)
   EndIf
  EndIf
  If scroll>-((no_boxes-no_displays)*32)
   DrawImage gList(2),rX#(400)-360,rY#(505)
   DrawImage gList(2),rX#(400)+360,rY#(505)
   If MouseY()>rY#(505)-20 And MouseY()<rY#(505)+20
    If MouseX()>rX#(400)-375 And MouseX()<rX#(400)-340 Then subFoc=21
    If MouseX()>rX#(400)+345 And MouseX()<rX#(400)+380 Then subFoc=21
   EndIf
   If subFoc=21
    DrawImage gList(4),rX#(400)-360,rY#(505)
    DrawImage gList(4),rX#(400)+360,rY#(505)
   EndIf
  EndIf
 EndIf
 ;empty message
 If no_boxes=0
  SetFont font(3)
  Outline("This pool has no characters to offer!",rX#(400),rY#(285),0,0,0,255,255,255)
  Outline("Please exit and choose another...",rX#(400),rY#(315),0,0,0,255,255,255)
 EndIf
 ;options
 namer$="<<< BACK <<<"
 If no_plays>1 And pChar(1)>0 And pChar(2)>0 Then namer$=">>> PROCEED >>>"
 DrawOption(0,rX#(400),rY#(555),namer$,"")
 ;instructions
 If no_boxes>0 And no_plays>1 And flashTim=<14
  SetFont font(1)
  display=0
  If no_plays=2
   If pChar(2)=0 Then display=2
   If pChar(1)=0 Then display=1
   If pChar(2)>0 And fedRank(fed,foc)=pChar(2) Then display=4
   If pChar(1)>0 And fedRank(fed,foc)=pChar(1) Then display=3
  EndIf
  If no_plays>2 And chosen<no_plays Then display=5
  If display=1 Then Outline("Please Select 1st Boxer",rX#(400)-180,rY#(555),0,0,0,255,255,255)
  If display=2 Then Outline("Please Select 2nd Boxer",rX#(400)-180,rY#(555),0,0,0,255,255,255)
  If display=3 Then Outline("Press To Toggle Control",rX#(400)-180,rY#(555),0,0,0,255,255,255)
  If display=4 Then Outline("Press To Toggle Control",rX#(400)-180,rY#(555),0,0,0,255,255,255)
  If display=5 Then Outline(chosen+"/"+no_plays+" Characters Selected",rX#(400)-180,rY#(555),0,0,0,255,255,255)
 EndIf 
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
If go=-1 Then PlaySound sMenuBack Else PlaySound sMenuGo
editFoc=foc : editScroll=scroll
If screenAgenda=0 ;playing
 If go=-1 Then screen=11
 If go=1 Then screen=14
EndIf
If screenAgenda=1 ;editing
 If go=-1 Then screen=11
 If go=1 Then editChar=fedRank(fed,foc) : screen=51
EndIf
If screenAgenda=2 ;studying
 If go=-1 Then screen=11
 If go=1 Then screen=11
EndIf
If screenAgenda=3 ;hire manager
 If go=-1 Then screen=20
 If go=1 Then negTopic=1 : negChar=fedRank(fed,foc) : screen=52
EndIf
If screenAgenda=4 ;arrange match
 If go=-1 Then screen=11
 If go=1 Then negTopic=1 : negChar=fedRank(fed,foc) : negOpponent=negChar : screen=56
EndIf
;tournament setup
If screenAgenda=11
 If go=-1 Then screen=11
 If go=1
  For cyc=1 To optCupSize
   cupChar(cupSlot,cyc)=pChar(cyc)
   cupCharControl(cupSlot,pChar(cyc))=charSelected(pChar(cyc))
  Next 
  GenerateTournament(optCupSize,optCupSelect,0)
  screen=15
 EndIf
EndIf
End Function

;//////////////////////////////////////////////////////////////////////////////
;----------------------------- 13. ARENA SETUP --------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function ArenaSetup()
;initial atmos
If optFog=0 Then arenaAtmos=0
;frame rating
timer=CreateTimer(30)
;MAIN LOOP
foc=9 : oldfoc=foc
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
	  If foc=9 Then go=1
	  If foc=10 Then go=-1
	 EndIf
	EndIf
	
	;CONFIGURATION 
	If gotim>20 And keytim=0
	 ;highlight option
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=6
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=6 
	 ;search left
	 If KeyDown(203) Or JoyXDir()=-1 Or MouseDown(2)
	  If foc=1 Then arenaPreset=arenaPreset-1 : PlaySound sMenuBrowse : keytim=4
	  If foc=2 Then arenaAtmos=arenaAtmos-1 : PlaySound sMenuBrowse : keytim=4
	  If foc=3 Then arenaAttendance=arenaAttendance-10 : PlaySound sMenuBrowse : keytim=3
	  If foc=4 Then arenaRopes=arenaRopes-1 : PlaySound sMenuBrowse : keytim=4
	  If foc=5 Then arenaPads=arenaPads-1 : PlaySound sMenuBrowse : keytim=6
	  If foc=6 Then arenaCanvas=arenaCanvas-1 : PlaySound sMenuBrowse : keytim=4
	  If foc=7 Then arenaApron=arenaApron-1 : PlaySound sMenuBrowse : keytim=4
	  If foc=8 Then arenaMatting=arenaMatting-1 : PlaySound sMenuBrowse : keytim=6
	 EndIf
	 ;search right
	 If KeyDown(205) Or JoyXDir()=1 Or MouseDown(1)
	  If foc=1 Then arenaPreset=arenaPreset+1 : PlaySound sMenuBrowse : keytim=4
	  If foc=2 Then arenaAtmos=arenaAtmos+1 : PlaySound sMenuBrowse : keytim=4
	  If foc=3 Then arenaAttendance=arenaAttendance+10 : PlaySound sMenuBrowse : keytim=3
	  If foc=4 Then arenaRopes=arenaRopes+1 : PlaySound sMenuBrowse : keytim=4
	  If foc=5 Then arenaPads=arenaPads+1 : PlaySound sMenuBrowse : keytim=6
	  If foc=6 Then arenaCanvas=arenaCanvas+1 : PlaySound sMenuBrowse : keytim=4
	  If foc=7 Then arenaApron=arenaApron+1 : PlaySound sMenuBrowse : keytim=4
	  If foc=8 Then arenaMatting=arenaMatting+1 : PlaySound sMenuBrowse : keytim=6
	 EndIf 
	 ;randomize
	 If KeyDown(57)
	  PlaySound sMenuBrowse : keytim=4 
	  If foc=1 Then arenaPreset=Rnd(1,no_arenas)
	  If foc=2 Then arenaAtmos=Rnd(0,no_atmos)
	  If foc=3 Then arenaAttendance=Rnd(0,10) : arenaAttendance=arenaAttendance*10
	  If foc=4 Then arenaRopes=Rnd(0,no_ropes)
	  If foc=5 Then arenaPads=Rnd(1,4)
	  If foc=6 Then arenaCanvas=Rnd(1,no_canvases)
	  If foc=7 Then arenaApron=Rnd(1,no_aprons)
	  If foc=8 Then arenaMatting=Rnd(0,3)
	 EndIf  
	EndIf  
	;limits
	If foc<1 Then foc=10
	If foc>10 Then foc=1 
	If arenaPreset<1 Then arenaPreset=no_arenas
	If arenaPreset>no_arenas Then arenaPreset=1 
	If arenaAtmos<0 Then arenaAtmos=no_atmos
	If arenaAtmos>no_atmos Then arenaAtmos=0 
	If arenaAttendance<0 Then arenaAttendance=0
	If arenaAttendance>100 Then arenaAttendance=100 
	If arenaRopes<0 Then arenaRopes=no_ropes
	If arenaRopes>no_ropes Then arenaRopes=0	
	If arenaPads<1 Then arenaPads=4
	If arenaPads>4 Then arenaPads=1
	If arenaCanvas<1 Then arenaCanvas=no_canvases
	If arenaCanvas>no_canvases Then arenaCanvas=1
	If arenaApron<1 Then arenaApron=no_aprons
	If arenaApron>no_aprons Then arenaApron=1
	If arenaMatting<0 Then arenaMatting=3
	If arenaMatting>3 Then arenaMatting=0        
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 DrawImage gBackground,rX#(400),rY#(300)
 DrawImage gLogo(2),rX#(400),rY#(65) 
 ;arena previw
 If gArena(arenaPreset)>0
  DrawImage gArena(arenaPreset),rX#(400),rY#(271)
  Color 0,0,0 : Rect rX#(400)-100,rY#(271)-50,200,100,0
 EndIf
 ;options
 y=128
 DrawOption(1,rX#(400),rY#(y),"Arena",textArena$(arenaPreset)) : y=y+33
 DrawOption(2,rX#(400),rY#(y),"Atmosphere",textAtmos$(arenaAtmos)) : y=y+33
 DrawOption(3,rX#(400),rY#(y),"Attendance",arenaAttendance+"%") : y=345
 DrawOption(4,rX#(400),rY#(y),"Ropes",textRopes$(arenaRopes)) : y=y+33
 DrawOption(5,rX#(400),rY#(y),"Corner Pads",textPads$(arenaPads)) : y=y+33 
 DrawOption(6,rX#(400),rY#(y),"Canvas",textCanvas$(arenaCanvas)) : y=y+33
 DrawOption(7,rX#(400),rY#(y),"Apron",textApron$(arenaApron)) : y=y+33
 DrawOption(8,rX#(400),rY#(y),"Matting",textMatting$(arenaMatting)) : y=y+33 
 DrawOption(9,rX#(400),rY#(517),">>> PROCEED >>>","")  
 DrawOption(10,rX#(400),rY#(550),"<<< BACK <<<","")  
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect  
 DrawImage gCursor,MouseX(),MouseY()

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
FreeTimer timer
If go=1 Then PlaySound sMenuGo Else PlaySound sMenuBack 
If go=1 Then screen=50
If go=-1 Then screen=14
End Function

;//////////////////////////////////////////////////////////////////////////////
;----------------------------- 14. MATCH SETUP --------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function MatchSetup()
;flip opponent's image
gOpponent=CopyImage(charPhoto(pChar(2)))
ScaleImage gOpponent,-1,1
MaskImage gOpponent,charPhotoR(pChar(2)),charPhotoG(pChar(2)),charPhotoB(pChar(2))
;frame rating
timer=CreateTimer(30)
;MAIN LOOP
foc=7 : oldfoc=foc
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
	  If foc=7 Then go=1
	  If foc=8 Then go=-1
	 EndIf
	EndIf
	
	;CONFIGURATION 
	oldMatch=matchPreset
	If gotim>20 And keytim=0
	 ;highlight option
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=6
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=6 
	 ;search left
	 If KeyDown(203) Or JoyXDir()=-1 Or MouseDown(2)
	  If foc=1 Then matchPreset=matchPreset-1 : PlaySound sMenuBrowse : keytim=6
	  If foc=2 Then matchRounds=matchRounds-1 : PlaySound sMenuBrowse : keytim=6
	  If foc=3 Then matchCriteria=matchCriteria-1 : PlaySound sMenuBrowse : keytim=6
	  If foc=4 Then matchCountOuts=matchCountOuts-1 : PlaySound sMenuBrowse : keytim=6
	  If foc=5 Then matchGloves=matchGloves-1 : PlaySound sMenuBrowse : keytim=6
	  If foc=6 Then matchLocation=matchLocation-1 : PlaySound sMenuBrowse : keytim=6
	 EndIf
	 ;search right
	 If KeyDown(205) Or JoyXDir()=1 Or MouseDown(1)
	  If foc=1 Then matchPreset=matchPreset+1 : PlaySound sMenuBrowse : keytim=6
	  If foc=2 Then matchRounds=matchRounds+1 : PlaySound sMenuBrowse : keytim=6
	  If foc=3 Then matchCriteria=matchCriteria+1 : PlaySound sMenuBrowse : keytim=6
	  If foc=4 Then matchCountOuts=matchCountOuts+1 : PlaySound sMenuBrowse : keytim=6
	  If foc=5 Then matchGloves=matchGloves+1 : PlaySound sMenuBrowse : keytim=6
	  If foc=6 Then matchLocation=matchLocation+1 : PlaySound sMenuBrowse : keytim=6
	 EndIf 
	EndIf  
	;limits
	If foc<1 Then foc=8
	If foc>8 Then foc=1 
	If matchPreset<1 Then matchPreset=no_matches
	If matchPreset>no_matches Then matchPreset=1 
    If matchRounds<0 Then matchRounds=0
	If matchRounds>16 Then matchRounds=16 
	If matchCriteria<0 Then matchCriteria=2
	If matchCriteria>2 Then matchCriteria=0
	If matchCountOuts<0 Then matchCountOuts=1
	If matchCountOuts>1 Then matchCountOuts=0 
	If matchGloves<0 Then matchGloves=1
	If matchGloves>1 Then matchGloves=0 
	If matchLocation<0 Then matchLocation=2
	If matchLocation>2 Then matchLocation=0  
	;logic
	If matchLocation>0 Then matchRounds=0 : matchCountOuts=0 
	;update changes
	If matchPreset<>oldMatch Then GetMatch()  
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 DrawImage gBackground,rX#(400),rY#(300)
 DrawImage gLogo(2),rX#(400),rY#(65) 
 ;versus display
 DrawOption(1,rX#(400),rY#(145),"Preset",textMatch$(matchPreset)) : y=y+33
 DrawImage gVersus,rX#(400),rY#(235) 
 DrawImage charPhoto(pChar(1)),rX#(400)-80,rY#(225) 
 DrawImage gOpponent,rX#(400)+80,rY#(225) 
 ;options
 y=315
 If matchRounds=0 Then namer$="None" Else namer$=matchRounds+" x "+optLength+"mins"
 DrawOption(2,rX#(400),rY#(y),"Rounds",namer$) : y=y+35
 DrawOption(3,rX#(400),rY#(y),"Win Criteria",textMatchCriteria$(matchCriteria)) : y=y+35
 DrawOption(4,rX#(400),rY#(y),"Count-Out's",textOnOff$(matchCountOuts)) : y=y+35
 DrawOption(5,rX#(400),rY#(y),"Gloves",textOnOff$(matchGloves)) : y=y+35
 DrawOption(6,rX#(400),rY#(y),"Location",textMatchLocation$(matchLocation)) : y=y+35
 DrawOption(7,rX#(400),rY#(517),">>> PROCEED >>>","")  
 DrawOption(8,rX#(400),rY#(550),"<<< BACK <<<","")  
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect  
 DrawImage gCursor,MouseX(),MouseY()

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
FreeTimer timer
FreeImage gOpponent
If go=1 Then PlaySound sMenuGo Else PlaySound sMenuBack 
If go=1 Then screen=13
If go=-1 Then screen=12
End Function

;////////////////////////////////////////////////////////////////
;---------------------- RELATED FUNCTIONS -----------------------
;////////////////////////////////////////////////////////////////

;DRAW MENU ITEM
Function DrawOption(box,x,y,scriptA$,scriptB$)
 ;mouse hotspots
 If scriptB$="" Then width=90 Else width=165
 If box=>0 And (editExamine=0 Or screen<>51)
  If MouseX()=>x-width And MouseX()<x+width And MouseY()>y-12 And MouseY()<y+15 Then foc=box
 EndIf
 ;assess highlight
 highlight=0
 If foc=box Or box=-1 Then highlight=1
 ;draw solo box
 If scriptB$=""
  If highlight=1 Then DrawImage gMenu(1),x,y 
  If highlight=0 Then DrawImage gMenu(2),x,y
  SqueezeFont(scriptA$,155,3)
  r=180 : g=180 : b=90
  If highlight=1 Then r=255 : g=255 : b=130
  Outline(scriptA$,x,y-1,0,0,0,r,g,b) 
 EndIf
 ;draw twin box
 If scriptB$<>""
  If highlight=1 Then DrawImage gMenu(3),x,y : DrawImage gMenu(5),x,y 
  If highlight=0 Then DrawImage gMenu(4),x,y : DrawImage gMenu(6),x,y  
  SqueezeFont(scriptA$,155,3)
  r=180 : g=180 : b=90
  If highlight=1 Then r=255 : g=255 : b=130
  Outline(scriptA$,x-80,y-1,0,0,0,r,g,b)
  SqueezeFont(scriptB$,155,3)
  r=150 : g=150 : b=150
  If highlight=1 Then r=255 : g=255 : b=255
  Outline(scriptB$,x+80,y-1,0,0,0,r,g,b)
 EndIf
 ;editor warnings
 If screen=51 And foc=box
  EditingAdvice(x,y)
 EndIf
End Function

;SQUEEZE FONT INTO BOX
Function SqueezeFont(script$,width,start)
 f=start
 SetFont font(f)
 While f>0 And StringWidth(script$)>width
  f=f-1
  SetFont font(f)
 Wend
End Function

;BUTTON PRESSED?
Function ButtonPressed()
 value=0
 For count=1 To 12
  If JoyDown(count) Then value=1
 Next
 Return value
End Function

;ATTEMPTING TO ENTER NAME?
Function EnterName()
 value=0
 For count=2 To 52
  If KeyDown(count) And count<>28 Then value=1
 Next
 Return value
End Function

;ASSIGN KEY PROCESS
Function AssignKey(current)
 value=0
 While value=0
  For v=0 To 255
   If KeyDown(v)=1 And keytim=0 
    If v<>0 And v<>1 And v<>28 And v<>25 Then value=v : screenCall=0 : PlaySound sMenuSelect : gotim=0 : keytim=20
   EndIf
  Next
  If KeyDown(1) And keytim=0 Then value=current : screenCall=0 : PlaySound sMenuBack : go=0 : gotim=0 : keytim=30
 Wend
 Return value
End Function

;ASSIGN BUTTON PROCESS
Function AssignButton(current)
 value=28
 While value=28
  For v=1 To 12
   If JoyDown(v)=1 And keytim=0 Then value=v : screenCall=0 : PlaySound sMenuSelect : gotim=0 : keytim=20
  Next
  If KeyDown(1) And keytim=0 Then value=current : screenCall=0 : PlaySound sMenuBack : go=0 : gotim=0 : keytim=30
 Wend
 Return value
End Function

;COUNT SELECTED CHARACTERS
Function CountSelected()
 value=0
 For char=1 To no_chars
  If charSelected(char)=>0 Then value=value+1
 Next
 Return value
End Function

;CONTROL USED?
Function ControlUsed(char,control)
 value=0
 For v=1 To no_chars
  If v<>char And charSelected(v)=control Then value=1
 Next
 Return value
End Function

;BLOCK ACCESS
Function BlockAccess()
 go=0
 If keytim=0 Then PlaySound sVoid : keytim=10
End Function

;GET CHARACTER RANKINGS
Function GetRankings(category)
 ;reset records
 For char=1 To no_chars
  charRanked(char)=0
  fedRank(fed,char)=0
 Next
 ;rank according to category
 For finder=1 To no_chars
  leader=0
  If category=0 Then hi=9999 Else hi=-1
  For char=1 To no_chars
   excluded=0
   If fed>0 And charFed(char)<>fed Then excluded=1
   If screenAgenda=1 And fedLocked(charFed(char)) Then excluded=1
   If game=1 And fed=0 And charFed(char)=>4 And screen<>23 Then excluded=1 
   If excluded=0 And charRanked(char)=0
    If category=0
     If fed=0 And charTranslatedRank(char)<hi Then hi=charTranslatedRank(char) : leader=char 
     If fed>0 And charRank(char)<hi Then hi=charRank(char) : leader=char 
    EndIf
    If category=1 And charPopularity(char)>hi Then hi=charPopularity(char) : leader=char
    If charFed(char)=4
     If category=2 And charTraining(char)>hi Then hi=charTraining(char) : leader=char
     If category=3 And charMedical(char)>hi Then hi=charMedical(char) : leader=char
     If category=4 And charBusiness(char)>hi Then hi=charBusiness(char) : leader=char
     If category=5 And charInspiration(char)>hi Then hi=charInspiration(char) : leader=char
     If category=6 And charAttitude(char)>hi Then hi=charAttitude(char) : leader=char
     If category=7 And charHappiness(char)>hi Then hi=charHappiness(char) : leader=char
    Else
     If category=2 And charPower(char)>hi Then hi=charPower(char) : leader=char
     If category=3 And charReach(char)>hi Then hi=charReach(char) : leader=char
     If category=4 And charDexterity(char)>hi Then hi=charDexterity(char) : leader=char
     If category=5 And charAgility(char)>hi Then hi=charAgility(char) : leader=char
     If category=6 And charStamina(char)>hi Then hi=charStamina(char) : leader=char
     If category=7 And charToughness(char)>hi Then hi=charToughness(char) : leader=char
    EndIf
    If category=8 And AverageStats(char)>hi Then hi=AverageStats(char) : leader=char 
    If category=9 And charMatches(char)>hi Then hi=charMatches(char) : leader=char
    If category=10 And GetWinRate(char)>hi Then hi=GetWinRate(char) : leader=char
    If category=11 And charHealth(char)>hi Then hi=charHealth(char) : leader=char
   EndIf
  Next
  fedRank(fed,finder)=leader : charRanked(leader)=finder
 Next
End Function

;RE-RANK ACCORDING TO LAST LIST
Function RankRoster()
 For count=1 To no_chars
  If fedRank(fed,count)>0
   charRank(fedRank(fed,count))=count
  EndIf
 Next
End Function

;DRAW STAT BOX
Function DrawStatBox(rank,char,category,x,y)
 ;box base
 If foc=rank
  If category=<8 Then Color 150,150,185 Else Color 100,100,100
 Else
  If category=<8 Then Color 115,115,135 Else Color 50,50,50
 EndIf
 Rect x-13,y-13,26,26,1
 ;box border
 If foc=rank
  If category=<8 Then Color 230,90,85 Else Color 230,230,230
 Else
  If category=<8 Then Color 170,70,55 Else Color 180,180,180
 EndIf
 If foc=rank And subFoc=category Then Color 255,240,100
 Rect x-12,y-12,24,24,0
 ;black outlines
 Color 0,0,0
 Rect x-13,y-13,26,26,0
 Color 0,0,0
 Rect x-11,y-11,22,22,0
 ;get figure
 stat=0
 If category=1 Then stat=charPopularity(char) : GetStatColour(charPopularity(char),charOldPopularity(char))
 If charFed(char)=4
  If category=2 Then stat=charTraining(char) : GetStatColour(charTraining(char),charOldTraining(char))
  If category=3 Then stat=charMedical(char) : GetStatColour(charMedical(char),charOldMedical(char))
  If category=4 Then stat=charBusiness(char) : GetStatColour(charBusiness(char),charOldBusiness(char))
  If category=5 Then stat=charInspiration(char) : GetStatColour(charInspiration(char),charOldInspiration(char))
  If category=6 Then stat=charAttitude(char) : GetStatColour(charAttitude(char),charOldAttitude(char))
  If category=7 Then stat=charHappiness(char) : GetStatColour(charHappiness(char),charOldHappiness(char))
 Else
  If category=2 Then stat=charPower(char) : GetStatColour(charPower(char),charOldPower(char))
  If category=3 Then stat=charReach(char) : GetStatColour(charReach(char),charOldReach(char))
  If category=4 Then stat=charDexterity(char) : GetStatColour(charDexterity(char),charOldDexterity(char))
  If category=5 Then stat=charAgility(char) : GetStatColour(charAgility(char),charOldAgility(char))
  If category=6 Then stat=charStamina(char) : GetStatColour(charStamina(char),charOldStamina(char))
  If category=7 Then stat=charToughness(char) : GetStatColour(charToughness(char),charOldToughness(char))
 EndIf
 If category=8 Then stat=AverageStats(char) : Color 255,255,255
 If category=9 Then stat=charMatches(char) : Color 255,255,255
 If category=10 Then stat=Int(GetPercent#(charWins(char),charMatches(char))) : Color 255,255,255
 ;display text
 r=ColorRed() : g=ColorGreen() : b=ColorBlue()
 If category=<8 And b>200 Then r=255 : g=255 : b=130
 If foc<>rank Then r=r-(r/4) : g=g-(g/4) : b=b-(b/4)
 SqueezeFont(Str$(stat),22,2)
 Outline(stat,x,y-1,0,0,0,r,g,b)
End Function

;DRAW CHARACTER PROFILE
Function DrawProfile(char,x,y,display) ;-1=stats only, 0=normal, 1=left side only
 ;default location
 If x<0 Then x=rX#(165)
 If y<0 Then y=rY#(25)
 ;colour scheme
 r=255 : g=240 : b=100
 ;<<<<<<<<< LEFT HAND SIDE <<<<<<<<<
 ;photo
 If display=>0
  ;If display=1 And charManager(char)>0 Then DrawImage charPhoto(charManager(char)),x-122,y+35
  If charManager(char)>0 Then DrawImage charPhoto(charManager(char)),x-122,y+35
  DrawImage charPhoto(char),x-102,y+37
  If charRank(char)=1 And charFed(char)=<3 Then DrawImage gBelt(charFed(char)),x-102,(y+48)-(charHeight(char)/2)
 EndIf
 ;health meter
 Color 0,0,0 : Rect x-49,y+7,100,6,1
 Color 200,0,0 : Rect x-50,y+6,100,6,1
 Color 130,0,0 : Rect x-50,y+6,100,6,0
 meter=charHealth(char)
 If game=0 And screenAgenda=0 Then meter=100
 If game=0 And screenAgenda=11 Then meter=cupCharHealth(cupSlot,char)
 Color 0,200,0 : Rect x-50,y+6,meter,6,1
 Color 0,130,0 : Rect x-50,y+6,meter,6,0
 ;injury indication
 If (game=1 Or screenAgenda<>0) And InjuryStatus(char)>0
  DrawImage gInjury,x-50,y+9
  If ((screen<>21 And screen<>23) Or foc=9) And screen<>24
   SetFont font(1)
   If display=>0 Then Outline(InjuryStatus(char),x-50,y+9,0,0,0,255,150,150)
  EndIf
 EndIf 
 ;name line
 SqueezeFont(charName$(char),150,3) 
 Outline(charName$(char),x,y,0,0,0,r,g,b)
 ;statistics
 SetFont font(1)
 Outline("Build:",x-47,y+23,0,0,0,r,g,b)
 OutlineStraight(charAge(char)+"yrs, "+GetHeight$(charHeight(char))+", "+TranslateWeight(char)+"lbs",x-27,y+23,0,0,0,255,255,255)
 If charFed(char)=4 And screen<>50 And screen<>21
  Outline("Training:",x-60,y+39,0,0,0,r,g,b)
  GetStatColour(charTraining(char),charOldTraining(char))
  Outline(charTraining(char)+"%",x-20,y+39,0,0,0,ColorRed(),ColorGreen(),ColorBlue())
  Outline("Medical:",x-57,y+54,0,0,0,r,g,b)
  GetStatColour(charMedical(char),charOldMedical(char))
  Outline(charMedical(char)+"%",x-20,y+54,0,0,0,ColorRed(),ColorGreen(),ColorBlue())
  Outline("Business:",x-60,y+69,0,0,0,r,g,b)
  GetStatColour(charBusiness(char),charOldBusiness(char))
  Outline(charBusiness(char)+"%",x-20,y+69,0,0,0,ColorRed(),ColorGreen(),ColorBlue())
  Outline("Inspiration:",x+28,y+39,0,0,0,r,g,b)
  GetStatColour(charInspiration(char),charOldInspiration(char))
  Outline(charInspiration(char)+"%",x+74,y+39,0,0,0,ColorRed(),ColorGreen(),ColorBlue())
  Outline("Attitude:",x+36,y+54,0,0,0,r,g,b)
  GetStatColour(charAttitude(char),charOldAttitude(char))
  Outline(charAttitude(char)+"%",x+74,y+54,0,0,0,ColorRed(),ColorGreen(),ColorBlue())
  Outline("Happiness:",x+30,y+69,0,0,0,r,g,b)
  GetStatColour(charHappiness(char),charOldHappiness(char))
  Outline(charHappiness(char)+"%",x+74,y+69,0,0,0,ColorRed(),ColorGreen(),ColorBlue())
  Outline("Popularity:",x-36,y+85,0,0,0,r,g,b)
  GetStatColour(charPopularity(char),charOldPopularity(char))
  Outline(charPopularity(char)+"%",x+8,y+85,0,0,0,ColorRed(),ColorGreen(),ColorBlue())
  SetFont font(0)
  OutlineStraight("("+CountClients(char)+" clients)",x+24,y+85,0,0,0,255,255,255)
 Else
  Outline("Power:",x-55,y+39,0,0,0,r,g,b)
  GetStatColour(charPower(char),charOldPower(char))
  Outline(charPower(char)+"%",x-22,y+39,0,0,0,ColorRed(),ColorGreen(),ColorBlue())
  Outline("Reach:",x-54,y+54,0,0,0,r,g,b)
  GetStatColour(charReach(char),charOldReach(char))
  Outline(charReach(char)+"%",x-22,y+54,0,0,0,ColorRed(),ColorGreen(),ColorBlue())
  Outline("Dexterity:",x-63,y+69,0,0,0,r,g,b)
  GetStatColour(charDexterity(char),charOldDexterity(char))
  Outline(charDexterity(char)+"%",x-22,y+69,0,0,0,ColorRed(),ColorGreen(),ColorBlue())
  Outline("Agility:",x+36,y+39,0,0,0,r,g,b)
  GetStatColour(charAgility(char),charOldAgility(char))
  Outline(charAgility(char)+"%",x+70,y+39,0,0,0,ColorRed(),ColorGreen(),ColorBlue())
  Outline("Stamina:",x+31,y+54,0,0,0,r,g,b)
  GetStatColour(charStamina(char),charOldStamina(char))
  Outline(charStamina(char)+"%",x+70,y+54,0,0,0,ColorRed(),ColorGreen(),ColorBlue())
  Outline("Toughness:",x+25,y+69,0,0,0,r,g,b)
  GetStatColour(charToughness(char),charOldToughness(char))
  Outline(charToughness(char)+"%",x+70,y+69,0,0,0,ColorRed(),ColorGreen(),ColorBlue())
  Outline("Popularity:",x-58,y+85,0,0,0,r,g,b)
  GetStatColour(charPopularity(char),charOldPopularity(char))
  Outline(charPopularity(char)+"%",x-14,y+85,0,0,0,ColorRed(),ColorGreen(),ColorBlue())
  SetFont font(0)
  OutlineStraight("(#"+charRank(char)+" "+textClass$(charFed(char))+")",x+2,y+85,0,0,0,255,255,255)
 EndIf
 ;>>>>>>>>>> RIGHT HAND SIDE >>>>>>>>>
 If display=0 And charFed(char)<>4
  x=rX#(677)
  ;manager portrait
  If charManager(char)>0 And charContract(char)>0 Then DrawImage charPhoto(charManager(char)),x-102,y+37
  ;bank account
  Color 200,150,50 : Rect x-50,y+5,100,5,1
  Color 0,0,0 : Rect x-50,y+5,100,5,0
  ;name line
  namer$="$UNDISCLOSED"
  If game=1 And char=gamChar Then namer$="$"+GetFigure$(charBank(char))
  SqueezeFont(namer$,100,3)
  If game=1 And char=gamChar And charBank(char)<0
   Outline(namer$,x,y-1,0,0,0,200,50,50)
  Else
   Outline(namer$,x,y-1,0,0,0,r,g,b)
  EndIf
  ;info
  SetFont font(1)
  Outline("Record:",x-53,y+20,0,0,0,r,g,b)
  OutlineStraight(charMatches(char)+" fights ("+GetWinRate(char)+"% wins)",x-30,y+20,0,0,0,255,255,255)
  Outline("Contract:",x-58,y+35,0,0,0,r,g,b)
  If charManager(char)>0 And charContract(char)>0 Then namer$=charContract(char)+" weeks" Else namer$="None"
  OutlineStraight(namer$,x-30,y+35,0,0,0,255,255,255) 
  Outline("Payment:",x-58,y+50,0,0,0,r,g,b)
  If charSalary(char)>0 Then namer$=charSalary(char)+"% of gate" Else namer$="None" 
  OutlineStraight(namer$,x-30,y+50,0,0,0,255,255,255)
  ;smallprint
  SetFont font(0)
  If charManager(char)>0 And charContract(char)>0
   If charContract(char)<10 Then OutlineStraight("(w/ "+charName$(charManager(char))+")",x+15,y+35,0,0,0,255,255,255)
   If charContract(char)=>10 Then OutlineStraight("(w/ "+charName$(charManager(char))+")",x+20,y+35,0,0,0,255,255,255)
  EndIf
  Outline("Creative Control:",x-70,y+65,0,0,0,r,g,b)
  Outline("Perform Clause:",x-66,y+76,0,0,0,r,g,b)
  Outline("Health Policy:",x-63,y+87,0,0,0,r,g,b)
  For count=1 To 3
   namer$="Undisclosed" : Color 255,255,255
   namer$=textClause$(count,charClause(char,count))
   GetStatColour(charClause(char,count),1)
   OutlineStraight(namer$,x-30,y+(54+(count*11)),0,0,0,ColorRed(),ColorGreen(),ColorBlue())
  Next
 EndIf
End Function

;GET STAT COLOUR
Function GetStatColour(current,old)
 Color 255,255,255
 If current>old Then Color 100,220,100
 If current<old Then Color 220,100,100
End Function

;GET MATCH
Function GetMatch()
 ;backstage brawl
 If matchPreset=1
  matchRounds=0
  matchCriteria=0 : matchCountOuts=0 
  matchGloves=0 : matchLocation=Rnd(1,2)
 EndIf
 ;bare-fist fight
 If matchPreset=2
  matchRounds=8
  matchCriteria=2 : matchCountOuts=1 
  matchGloves=0 : matchLocation=0
 EndIf
 ;street fight
 If matchPreset=3
  matchRounds=0
  matchCriteria=1 : matchCountOuts=0 
  matchGloves=0 : matchLocation=0
 EndIf
 ;first down
 If matchPreset=4
  matchRounds=0
  matchCriteria=0 : matchCountOuts=1 
  matchGloves=1 : matchLocation=0
 EndIf
 ;traditional
 If matchPreset=5
  matchRounds=8
  matchCriteria=2 : matchCountOuts=1 
  matchGloves=1 : matchLocation=0
 EndIf
 ;to the death
 If matchPreset=6
  matchRounds=0
  matchCriteria=1 : matchCountOuts=1 
  matchGloves=1 : matchLocation=0
 EndIf
End Function

;STANDARD LOADING DISPLAY
Function Loader(scriptA$,scriptB$)
 If screen>0
  Cls
  DrawImage gBackground,rX#(400),rY#(300)
  DrawImage gLogo(1),rX#(400),rY#(300)
  DrawImage gMDickie,rX#(400),rY#(530) 
  DrawOption(-1,rX#(400),rY#(425),scriptA$,scriptB$)
  Flip
 Else
  DrawOption(-1,rX#(400),rY#(530),scriptA$,scriptB$)
  Flip
 EndIf
End Function

;MATCH LOADING DISPLAY
Function MatchLoader(scriptA$,scriptB$)
 Cls
  ;background
  DrawImage gBackground,rX#(400),rY#(300)
  DrawImage gLogo(1),rX#(400),rY#(158)
  DrawImage gMDickie,rX#(400),rY#(530) 
  ;versus display
  x=rX#(400) : y=rY#(332)
  DrawProfile(pChar(1),x-195,y-45,-1)
  DrawProfile(pChar(2),x+195,y-45,-1)
  DrawImage gVersus,x-1,y
  DrawImage charPhoto(pChar(1)),x-70,y-10
  DrawImage gOpponent,x+70,y-10
  ;message
  DrawOption(-1,rX#(400),rY#(435),scriptA$,scriptB$)
 Flip
End Function

;QUICK LOADING DISPLAY
Function QuickLoader(x#,y#,scriptA$,scriptB$)
 DrawOption(-1,x#,y#,scriptA$,scriptB$)
 Flip
End Function

;CHANGE RESOLUTION
Function ChangeResolution(resolution,task) ;0=pre-game, 1=during game
 ;assess preferences
 width=Int(textResX$(resolution))
 height=Int(textResY$(resolution))
 If GfxMode3DExists(width,height,16)=0 Then width=800 : height=600 : optGameRes=2 : optMenuRes=2
 ;make transition?
 If width<>GraphicsWidth() Or height<>GraphicsHeight()
  If task>0 Then Loader("Please Wait","Adjusting Resolution")
  Graphics3D width,height,16,1
  If task>0 ;restore media
   LoadImages()
   Loader("Please Wait","Restoring Media")
   LoadTextures()
   LoadPhotos(slot)
   For cyc=1 To 3
    slotPreview(cyc)=LoadImage("Data/Previews/Preview0"+cyc+".bmp")
    MaskImage slotPreview(cyc),255,0,255
   Next
   For cyc=1 To 10
    hiPhoto(cyc)=LoadImage("Data/Hall Of Fame/Photo"+Dig$(cyc,10)+".bmp")
    MaskImage hiPhoto(cyc),hiPhotoR(cyc),hiPhotoG(cyc),hiPhotoB(cyc) 
   Next
  EndIf
 EndIf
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
 If game=1 And slot>0
  namer$=charName$(gamChar)+" ("+Left$(textMonth$(GetMonth(gamDate)),3)+" "+gamYear+") - "+temp+".bmp"
 EndIf
 SaveImage(screenshot,"Photo Album/"+namer$)
 FreeImage screenshot
End Function