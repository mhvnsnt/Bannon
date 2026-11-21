;//////////////////////////////////////////////////////////////////////////////
;------------------------- MUHAMMAD PROJECT: MENU SCREENS ---------------------
;//////////////////////////////////////////////////////////////////////////////

;//////////////////////////////////////////////////////////////////////////////
;------------------------------- 2. OPTIONS -----------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function Options()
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
	  If foc=>8 And foc=<10 Then go=1
	 EndIf
	EndIf
	;manage music
	ManageMusic()  
	
	;CONFIGURATION 
	If gotim>20 And keytim=0
	 ;highlight option
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=5
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=5 
	 ;search left
	 If KeyDown(203) Or JoyXDir()=-1 Or MouseDown(2)
	  If foc=1 Then optGameRes=optGameRes-1 : PlaySound sMenuBrowse : keytim=5
	  If foc=2 Then optPopulation=optPopulation-1 : PlaySound sMenuBrowse : keytim=3
	  If foc=3 Then optFX=optFX-1 : PlaySound sMenuBrowse : keytim=5
	  If foc=4 Then optGore=optGore-1 : PlaySound sMenuBrowse : keytim=5
	  If foc=5 Then optShadows=optShadows-1 : PlaySound sMenuBrowse : keytim=5
	  If foc=6 Then optFog=optFog-1 : PlaySound sMenuBrowse : keytim=5
	  If foc=7 Then optMusicVolume=optMusicVolume-1 : PlaySound sMenuBrowse : keytim=2
	 EndIf
	 ;search right
	 If KeyDown(205) Or JoyXDir()=1 Or MouseDown(1)
	  If foc=1 Then optGameRes=optGameRes+1 : PlaySound sMenuBrowse : keytim=5
	  If foc=2 Then optPopulation=optPopulation+1 : PlaySound sMenuBrowse : keytim=3
	  If foc=3 Then optFX=optFX+1 : PlaySound sMenuBrowse : keytim=5
	  If foc=4 Then optGore=optGore+1 : PlaySound sMenuBrowse : keytim=5
	  If foc=5 Then optShadows=optShadows+1 : PlaySound sMenuBrowse : keytim=5
	  If foc=6 Then optFog=optFog+1 : PlaySound sMenuBrowse : keytim=5
	  If foc=7 Then optMusicVolume=optMusicVolume+1 : PlaySound sMenuBrowse : keytim=2
	 EndIf 
	EndIf  
	;limits
	If foc<1 Then foc=10
	If foc>10 Then foc=1 
	If optGameRes<1 Then optGameRes=1
	If optGameRes>no_resolutions Then optGameRes=no_resolutions
	optMenuRes=optGameRes	
	If optPopulation<5 Then optPopulation=5
	If optPopulation>30 Then optPopulation=30
	If optFX<0 Then optFX=0
	If optFX>2 Then optFX=2
	If optGore<0 Then optGore=0
	If optGore>3 Then optGore=3 
	If optShadows<0 Then optShadows=0
	If optShadows>2 Then optShadows=2 
	If optFog<0 Then optFog=1
	If optFog>1 Then optFog=0  
	If optMusicVolume<0 Then optMusicVolume=0
	If optMusicVolume>100 Then optMusicVolume=100 
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 DrawImage gBackground,rX#(400),rY#(300)
 DrawImage gLogo(3),rX#(400),rY#(70) 
 ;options
 y=150
 DrawOption(1,rX#(400),rY#(y),"Resolution",textResX$(optGameRes)+" x "+textResY$(optGameRes)) : y=y+43
 DrawOption(2,rX#(400),rY#(y),"Population",optPopulation+" per screen") : y=y+43
 DrawOption(3,rX#(400),rY#(y),"Particle FX",textFX$(optFX)) : y=y+43
 DrawOption(4,rX#(400),rY#(y),"Gore",textGore$(optGore)) : y=y+43
 DrawOption(5,rX#(400),rY#(y),"Shadows",textOnOff$(optShadows)) : y=y+43
 DrawOption(6,rX#(400),rY#(y),"Fog Effect",textOnOff$(optFog)) : y=y+43
 If optMusicVolume>0 Then namer$=optMusicVolume+"%" Else namer$="Off"
 DrawOption(7,rX#(400),rY#(y),"In-Game Music",namer$) : y=y+48  
 DrawOption(8,rX#(400),rY#(y),"REDEFINE KEYS","") : y=y+45
 DrawOption(9,rX#(400),rY#(y),"REDEFINE GAMEPAD","") : y=y+45   
 DrawOption(10,rX#(400),rY#(560),"<<< SAVE & EXIT <<<","")  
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
 If foc=8 Then screen=3
 If foc=9 Then screen=4
 If foc=10 Then screen=1
EndIf
If go=-1 Then screen=1
End Function

;//////////////////////////////////////////////////////////////////////////////
;---------------------------- 3. REDEFINE KEYS --------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function RedefineKeys()
;frame rating
timer=CreateTimer(30)
;MAIN LOOP
foc=7 : oldfoc=foc : screenCall=0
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
	  If foc=7 Then go=1
	 EndIf
	EndIf
	;manage music
	ManageMusic()  
	
	;CONFIGURATION 
	If gotim>20 And keytim=0 And screenCall=0
	 ;highlight options
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=5
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=5
	 If foc<1 Then foc=7
	 If foc>7 Then foc=1
	 ;activate
	 If KeyDown(28) Or ButtonPressed() Or MouseDown(1)
	  ;enter new command
	  If foc=<5
	   PlaySound sMenuBrowse : keytim=20
	   callX=MouseX() : callY=MouseY()
	   screenCall=foc
	  EndIf
	  ;restore defaults
	  If foc=6
	   PlaySound sTrash : keytim=20
	   keyAttack=30 : keyManipulate=31
	   keyRun=44 : keyPickUp=45
	   keyMeditate=57
	  EndIf
	 EndIf 
	EndIf   
	
	;INPUT DELAY
    If screenCall>0 And keytim=0
     If screenCall=1 Then keyAttack=AssignKey(keyAttack)
     If screenCall=2 Then keyManipulate=AssignKey(keyManipulate)
     If screenCall=3 Then keyRun=AssignKey(keyRun)
     If screenCall=4 Then keyPickUp=AssignKey(keyPickUp)
     If screenCall=5 Then keyMeditate=AssignKey(keyMeditate)
    EndIf
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 DrawImage gBackground,rX#(400),rY#(300)
 DrawImage gLogo(3),rX#(400),rY#(70) 
 ;lock mouse
 If screenCall>0 Then MoveMouse callX,callY
 ;options
 y=150
 If screenCall=1 Then namer$="Press New Key" Else namer$="'"+Key$(keyAttack)+"' Key"
 DrawOption(1,rX#(400),rY#(y),"Attack",namer$) : y=y+45
 If screenCall=2 Then namer$="Press New Key" Else namer$="'"+Key$(keyManipulate)+"' Key"
 DrawOption(2,rX#(400),rY#(y),"Manipulate",namer$) : y=y+45
 If screenCall=3 Then namer$="Press New Key" Else namer$="'"+Key$(keyRun)+"' Key"
 DrawOption(3,rX#(400),rY#(y),"Run",namer$) : y=y+45
 If screenCall=4 Then namer$="Press New Key" Else namer$="'"+Key$(keyPickUp)+"' Key"
 DrawOption(4,rX#(400),rY#(y),"Pick-Up",namer$) : y=y+45
 If screenCall=5 Then namer$="Press New Key" Else namer$="'"+Key$(keyMeditate)+"' Key"
 DrawOption(5,rX#(400),rY#(y),"Meditate",namer$) : y=y+55
 DrawOption(6,rX#(400),rY#(y),"RESTORE DEFAULTS","")
 DrawOption(7,rX#(400),rY#(560),"<<< BACK <<<","")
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
;--------------------------- 4. REDEFINE GAMEPAD ------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function RedefineGamepad()
;frame rating
timer=CreateTimer(30)
;MAIN LOOP
foc=7 : oldfoc=foc : screenCall=0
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
	  If foc=7 Then go=1
	 EndIf
	EndIf
	;manage music
	ManageMusic()  
	
	;CONFIGURATION 
	If gotim>20 And keytim=0 And screenCall=0
	 ;highlight options
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=5
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=5
	 If foc<1 Then foc=7
	 If foc>7 Then foc=1
	 ;activate
	 If KeyDown(28) Or ButtonPressed() Or MouseDown(1)
	  ;enter new command
	  If foc=<5
	   PlaySound sMenuBrowse : keytim=20
	   callX=MouseX() : callY=MouseY()
	   screenCall=foc
	  EndIf
	  ;restore defaults
	  If foc=6
	   PlaySound sTrash : keytim=20
	   buttAttack=1 : buttManipulate=2
	   buttRun=3 : buttPickUp=4
	   buttMeditate=7
	  EndIf
	 EndIf 
	EndIf   
	
	;INPUT DELAY
    If screenCall>0 And keytim=0
     If screenCall=1 Then buttAttack=AssignButton(buttAttack)
     If screenCall=2 Then buttManipulate=AssignButton(buttManipulate)
     If screenCall=3 Then buttRun=AssignButton(buttRun)
     If screenCall=4 Then buttPickUp=AssignButton(buttPickUp)
     If screenCall=5 Then buttMeditate=AssignButton(buttMeditate)
    EndIf
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 DrawImage gBackground,rX#(400),rY#(300)
 DrawImage gLogo(3),rX#(400),rY#(70) 
 ;lock mouse
 If screenCall>0 Then MoveMouse callX,callY
 ;options
 y=150
 If screenCall=1 Then namer$="Press New Button" Else namer$="Button "+buttAttack
 DrawOption(1,rX#(400),rY#(y),"Attack",namer$) : y=y+45
 If screenCall=2 Then namer$="Press New Button" Else namer$="Button "+buttManipulate
 DrawOption(2,rX#(400),rY#(y),"Manipulate",namer$) : y=y+45
 If screenCall=3 Then namer$="Press New Button" Else namer$="Button "+buttRun
 DrawOption(3,rX#(400),rY#(y),"Run",namer$) : y=y+45
 If screenCall=4 Then namer$="Press New Button" Else namer$="Button "+buttPickUp
 DrawOption(4,rX#(400),rY#(y),"Pick-Up",namer$) : y=y+45
 If screenCall=5 Then namer$="Press New Button" Else namer$="Button "+buttMeditate
 DrawOption(5,rX#(400),rY#(y),"Meditate",namer$) : y=y+55
 DrawOption(6,rX#(400),rY#(y),"RESTORE DEFAULTS","")
 DrawOption(7,rX#(400),rY#(560),"<<< BACK <<<","")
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
;------------------------ 10. SELECT SLOT FOR PLAYING -------------------------
;//////////////////////////////////////////////////////////////////////////////
Function SelectPlaySlot()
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
	  If foc=>1 And foc=<3 Then go=1
	  If foc=4 Then go=-1
	 EndIf
	 ;scene selection 
	 If KeyDown(31) And foc=>1 And foc=<3
	  If slotActive(foc)>0 Then go=2
	 EndIf
	EndIf
	;manage music
	ManageMusic()  
	
	;CONFIGURATION 
	If gotim>20 And keytim=0
	 ;highlight option
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=5
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=5 
	 ;delete records
	 If foc=>1 And foc=<3
	  If KeyDown(14) Or KeyDown(211)
	   If slotActive(foc)>0 Then slotActive(foc)=0 : PlaySound sTrash : keytim=10
	  EndIf
	 EndIf   
	EndIf  
	;limits
	If foc<1 Then foc=4
	If foc>4 Then foc=1 
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 DrawImage gBackground,rX#(400),rY#(300)
 DrawImage gLogo(1),rX#(400),rY#(175)
 DrawImage gMDickie,rX#(675),rY#(535) 
 ;previews
 x=400 : y=345
 If foc=>1 And foc=<3
  If slotActive(foc)>0 And slotPreview(foc)>0
   photoX=rX#(x)-185 : photoY=rY#(y+(50*(foc-1)))
   DrawImage slotPreview(foc),photoX,photoY
   Color 0,0,0 : Rect photoX-101,photoY-76,202,152,0
   Color 250,225,150 : Rect photoX-100,photoY-75,200,150,0
   Color 0,0,0 : Rect photoX-99,photoY-74,198,148,0
  EndIf
 EndIf
 ;options
 For count=1 To 3
  If slotActive(count)>0 Then namer$=Upper$(slotName$(count)) Else namer$="NEW INCARNATION"
  DrawOption(count,rX#(x),rY#(y),namer$,"")
  y=y+50
 Next
 DrawOption(4,rX#(x),rY#(560),"<<< BACK <<<","")  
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
;access slot
If go>0
 If game=1 And slotActive(foc)=0
  targetSlot=foc
  screen=13
 Else
  If slot<>foc Then Loader("Please Wait","Restoring Data")
  SwitchSlot(foc)
  gamLocation=charLocation(charStar)
  gamOldLocation=gamLocation
  If go=2 Then screen=15 Else screen=50
 EndIf
EndIf
End Function

;//////////////////////////////////////////////////////////////////////////////
;-------------------------- 13. CONFIRM UNIVERSE ------------------------------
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
	 ;cancel
	 If KeyDown(1) Then go=-1
	 ;proceed
	 If KeyDown(28) Or ButtonPressed() Or MouseDown(1)
	  If foc=4 Then go=-1 Else go=1
	 EndIf
	EndIf
	;manage music
	ManageMusic()  
	
	;CONFIGURATION 
	If gotim>20 And keytim=0
	 ;highlight option
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : PlaySound sMenuSelect : keytim=6
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : PlaySound sMenuSelect : keytim=6   
	EndIf  
	;limits
	If foc<1 Then foc=4
	If foc>4 Then foc=1     
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 DrawImage gBackground,rX#(400),rY#(300)
 DrawImage gLogo(1),rX#(400),rY#(175)
 DrawImage gMDickie,rX#(675),rY#(535) 
 ;options
 x=400 : y=345
 DrawOption(1,rX#(x),rY#(y),"DEFAULT CHARACTERS","") : y=y+50
 DrawOption(2,rX#(x),rY#(y),"RANDOM CHARACTERS","") : y=y+50 
 DrawOption(3,rX#(x),rY#(y),"INHERIT CHARACTERS","") : y=y+50 
 DrawOption(4,rX#(x),rY#(560),"<<< BACK <<<","")   
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect  
 DrawImage gCursor,MouseX(),MouseY()

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;proceed
If go>0 Then PlaySound sMenuGo Else PlaySound sMenuBack
FreeTimer timer
;re-use slot
If go=1
 Loader("Please Wait","Generating Career")
 If foc=3 And slotUsable(targetSlot)
  SwitchSlot(targetSlot)
  gamInherit=1
 Else
  SwitchSlot(0)
  slot=targetSlot : gamInherit=0
  If foc=2 Then optRandomize=1 Else optRandomize=0
 EndIf
 ResetIncarnation() 
 slotActive(slot)=1
 SaveUniverse()
 SaveProgress(slot)
 SaveChars(slot)
 editChar=charStar
 screen=51
EndIf
;cancel
If go=-1 Then slotActive(slot)=0 : screen=10
End Function

;//////////////////////////////////////////////////////////////////////////////
;------------------------ 11. SELECT SLOT FOR EDITING -------------------------
;//////////////////////////////////////////////////////////////////////////////
Function SelectEditSlot()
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
	  If foc=>0 And foc=<3 Then go=1
	  If foc=4 Then go=-1
	  ;block access
	  If go=1 And foc=>1 And foc=<3
       If slotActive(foc)=0 Then BlockAccess()
      EndIf 
	 EndIf
	EndIf
	;manage music
	ManageMusic() 
	
	;CONFIGURATION 
	If gotim>20 And keytim=0
	 ;highlight option
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=5
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=5 
	 ;delete records
	 If foc=>1 And foc=<3
	  If KeyDown(14) Or KeyDown(211)
	   If slotActive(foc)>0 Then slotActive(foc)=0 : PlaySound sTrash : keytim=10
	  EndIf
	 EndIf  
	 ;resetting process
     If KeyDown(29) And KeyDown(19)
      Loader("Please Wait","Resetting Data")
	  PlaySound sMenuBrowse : keytim=10
	  LoadProgress(-1)
	  LoadChars(-1)
	  SaveProgress(0)
	  SaveChars(0)
	  PlaySound sTrash
     EndIf     
	EndIf  
	;limits
	If foc<0 Then foc=4
	If foc>4 Then foc=0     
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 DrawImage gBackground,rX#(400),rY#(300)
 DrawImage gLogo(1),rX#(400),rY#(175)
 DrawImage gMDickie,rX#(675),rY#(535) 
 ;previews
 x=400 : y=395
 If foc=>1 And foc=<3
  If slotActive(foc)>0 And slotPreview(foc)>0
   photoX=rX#(x)-185 : photoY=rY#(y+(45*(foc-1)))
   DrawImage slotPreview(foc),photoX,photoY
   Color 0,0,0 : Rect photoX-101,photoY-76,202,152,0
   Color 250,225,150 : Rect photoX-100,photoY-75,200,150,0
   Color 0,0,0 : Rect photoX-99,photoY-74,198,148,0
  EndIf
 EndIf
 ;options
 If game=0 Then DrawOption(0,rX#(x),rY#(y-50),"DEFAULT CHARACTERS","")
 For count=1 To 3
  If slotActive(count)>0 Then namer$=Upper$(slotName$(count)) Else namer$="EMPTY"
  DrawOption(count,rX#(x),rY#(y),namer$,"")
  y=y+45
 Next
 DrawOption(4,rX#(x),rY#(560),"<<< BACK <<<","")  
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
;access slot
If go=1
 If slot<>foc Then Loader("Please Wait","Restoring Data")
 SwitchSlot(foc)
 screen=14
EndIf
End Function

;//////////////////////////////////////////////////////////////////////////////
;------------------------- 12. CHARACTER SELECTION ----------------------------
;//////////////////////////////////////////////////////////////////////////////
Function SelectCharacter()
;populate roster
no_boxes=0
For char=1 To no_chars
 If (slot=0 And charHome(char)=editArea) Or (slot>0 And charLocation(char)=editArea)
  no_boxes=no_boxes+1
  editRoster(no_boxes)=char
 EndIf
Next
;frame rating
timer=CreateTimer(30)
;MAIN LOOP
scroll=editScroll
If editFoc=0 Then editFoc=1
foc=editFoc : oldfoc=foc
go=0 : gotim=0 : keytim=10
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
	 ;quit
	 If KeyDown(1) Then go=-1 
	 ;proceed
	 If KeyDown(28) Or ButtonPressed() Or MouseDown(1)
	  If foc=0 Then go=-1
	  If foc=>1 And foc=<no_boxes Then go=1
	 EndIf
	EndIf
	;manage music
	ManageMusic()  

	;CONFIGURATION
	If gotim>20 And keytim=0
	 ;browse up
	 If KeyDown(200) Or JoyYDir()=-1
	  newFoc=foc-4
	  If foc=>1 And foc=<4 Then newFoc=foc
	  If foc=0 Then newFoc=no_boxes
	  foc=newFoc : keytim=5
	 EndIf
	 ;browse down
	 If KeyDown(208) Or JoyYDir()=1
	  newFoc=foc+4
	  If newFoc>no_boxes Then newFoc=no_boxes
	  If FindRow(newFoc,4)=FindRow(foc,4) Then newFoc=0
	  If foc=no_boxes Then newFoc=0
	  If foc=0 Then newFoc=0
      foc=newFoc : keytim=5
	 EndIf
	 ;browse left
	 If (KeyDown(203) Or JoyXDir()=-1) And foc>0
	  newFoc=foc-1
	  For count=1 To 100
	   If foc=((count-1)*4)+1 Then newFoc=foc
	  Next
	  foc=newFoc : keytim=5
	 EndIf
	 ;browse right
	 If (KeyDown(205) Or JoyXDir()=1) And foc>0
	  newFoc=foc+1
	  For count=1 To 100
	   If foc=count*4 Or foc=no_boxes Then newFoc=foc
	  Next
	  foc=newFoc : keytim=5
	 EndIf
	EndIf
	;limits
	If foc<0 Then foc=no_boxes	
    If foc>no_boxes Then foc=0	 
	
	;SCROLLING
	scale=45
	no_displays=(Int((rY#(500)-rY#(150))/scale)+1)*4
	If no_boxes>no_displays
	 If scroll>0 Then scroll=0
	 excess=Int(((no_boxes-no_displays)-1)/4)+1
	 If scroll<-(excess*scale) Then scroll=-(excess*scale)
	 If foc=>1 And foc=<no_boxes And foc<>oldfoc
	  excess=Int(((foc-no_displays)-1)/4)+1
	  If foc>no_displays And scroll>-(excess*scale) Then scroll=-(excess*scale)
	  recess=Int((foc-1)/4)
	  If scroll<-(recess*scale) Then scroll=-(recess*scale) 
	 EndIf
    EndIf 
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 DrawImage gBackground,rX#(400),rY#(300)
 ;DrawImage gLogo(3),rX#(400)-120,rY#(80)
 ;header
 SqueezeFont(areaName$(editArea),300,70)
 Outline(areaName$(editArea),rX#(400),rY#(75),0,0,0,200,190,125)
 ;destiny
 If foc=>1 And foc=<no_boxes
  DescribeDestiny(editRoster(foc),rX#(400),rY#(105))
 EndIf
 ;boxes
 x=rX#(400)-285 : listY=rY#(155)
 For cyc=1 To no_boxes
  char=editRoster(cyc)
  y=listY+scroll
  If y=>rY#(150) And y=<rY#(500)
   If MouseX()=>x-95 And MouseX()=<x+95 And MouseY()=>y-17 And MouseY()=<y+18 Then foc=rank
   DrawOption(cyc,x,y,char+". "+charName$(char),"")
   SetFont fontStory(1)
   If charRole(char)=1 Then Outline("GUARD",x,y+15,0,0,0,200,50,50)
   If charRole(char)=2 Then Outline("MUSLIM",x,y+15,0,0,0,50,200,50)
   If charAge(char)<18 Then Outline("CHILD",x,y+15,0,0,0,50,50,200)
  EndIf
  x=x+192
  If x>rX#(400)+400 Then x=rX#(400)-285 : listY=listY+45
 Next
 ;exit
 DrawOption(0,rX#(400),rY#(560),"<<< BACK <<<","") 
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect
 DrawImage gCursor,MouseX(),MouseY()

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
FreeTimer timer
If go=-1 Then PlaySound sMenuBack Else PlaySound sMenuGo
editFoc=foc : editScroll=scroll
If go=-1 Then screen=14
If go=1 Then editChar=editRoster(foc) : screen=51
End Function

;//////////////////////////////////////////////////////////////////////////////
;--------------------------- 14. AREA SELECTION -------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function SelectArea()
;frame rating
timer=CreateTimer(30)
;MAIN LOOP
no_boxes=32
foc=0 : oldfoc=foc
go=0 : gotim=0 : keytim=10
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
	 ;quit
	 If KeyDown(1) Then go=-1 
	 ;proceed
	 If KeyDown(28) Or ButtonPressed() Or MouseDown(1)
	  If foc=0 Then go=-1
	  If foc=>1 And foc=<no_boxes 
       go=1
       If areaInhabitable(foc)=0 Then BlockAccess()
      EndIf
	 EndIf
	EndIf
	;manage music
	ManageMusic()  

	;CONFIGURATION
	If gotim>20 And keytim=0
	 ;browse up
	 If KeyDown(200) Or JoyYDir()=-1
	  newFoc=foc-4
	  If foc=>1 And foc=<4 Then newFoc=foc
	  If foc=0 Then newFoc=no_boxes
	  foc=newFoc : keytim=5
	 EndIf
	 ;browse down
	 If KeyDown(208) Or JoyYDir()=1
	  newFoc=foc+4
	  If newFoc>no_boxes Then newFoc=no_boxes
	  If FindRow(newFoc,4)=FindRow(foc,4) Then newFoc=0
	  If foc=no_boxes Then newFoc=0
	  If foc=0 Then newFoc=0
      foc=newFoc : keytim=5
	 EndIf
	 ;browse left
	 If (KeyDown(203) Or JoyXDir()=-1) And foc>0
	  newFoc=foc-1
	  For count=1 To 100
	   If foc=((count-1)*4)+1 Then newFoc=foc
	  Next
	  foc=newFoc : keytim=5
	 EndIf
	 ;browse right
	 If (KeyDown(205) Or JoyXDir()=1) And foc>0
	  newFoc=foc+1
	  For count=1 To 100
	   If foc=count*4 Or foc=no_boxes Then newFoc=foc
	  Next
	  foc=newFoc : keytim=5
	 EndIf
	EndIf
	;limits
	If foc<0 Then foc=no_boxes	
    If foc>no_boxes Then foc=0
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 DrawImage gBackground,rX#(400),rY#(300)
 DrawImage gLogo(1),rX#(400),rY#(154)
 ;map
 DrawMap(rX#(400),rY#(475),foc,foc,0)
 ;properties
 x=600 : y=335
 SqueezeFont(areaName$(foc),150,30)
 Outline(areaName$(foc),rX#(x),rY#(y),0,0,0,225,200,125) : y=y+30
 SetFont fontStory(2)
 Outline(CountPopulation(foc,-1)+" Inhabitants",rX#(x),rY#(y),0,0,0,255,255,255) : y=y+20
 Outline(CountGender(foc,1)+" Women",rX#(x),rY#(y),0,0,0,255,255,255) : y=y+20
 Outline(CountKids(foc)+" Children",rX#(x),rY#(y),0,0,0,255,255,255) : y=y+20
 Outline(CountPopulation(foc,1)+" Guards",rX#(x),rY#(y),0,0,0,255,255,255) : y=y+20
 Outline(CountPopulation(foc,2)+" Muslims",rX#(x),rY#(y),0,0,0,255,255,255) : y=y+20
 ;exit
 DrawOption(0,rX#(400),rY#(560),"<<< BACK <<<","") 
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect
 DrawImage gCursor,MouseX(),MouseY()

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
FreeTimer timer
If go=-1 Then PlaySound sMenuBack Else PlaySound sMenuGo
editFoc=foc : editScroll=scroll
If go=-1 Then screen=11
If go=1 Then editArea=foc : screen=12
End Function

;//////////////////////////////////////////////////////////////////////////////
;----------------------------- 15. SELECT SCENE -------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function SelectScene()
;inherit values
optStory=gamStory
optLocation=gamLocation
;frame rating
timer=CreateTimer(30)
;MAIN LOOP
foc=3 : oldfoc=foc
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
	  If foc=3 Then go=1
	  If foc=4 Then go=-1
	 EndIf
	EndIf
	;manage music
	ManageMusic()  
	
	;CONFIGURATION 
	oldStory=optStory
	If gotim>20 And keytim=0
	 ;highlight option
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=5
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=5 
	 ;search left
	 If KeyDown(203) Or JoyXDir()=-1 Or MouseDown(2)
	  If foc=1 Then optStory=optStory-1 : PlaySound sMenuBrowse : keytim=5
	  If foc=2
	   PlaySound sMenuBrowse : keytim=5
	   Repeat
	    optLocation=optLocation-1
	    If optLocation<1 Then optLocation=20
	   Until areaInhabitable(optLocation)>0
	  EndIf
	 EndIf
	 ;search right
	 If KeyDown(205) Or JoyXDir()=1 Or MouseDown(1)
	  If foc=1 Then optStory=optStory+1 : PlaySound sMenuBrowse : keytim=5
	  If foc=2
	   PlaySound sMenuBrowse : keytim=5
	   Repeat
	    optLocation=optLocation+1
	    If optLocation>20 Then optLocation=1
	   Until areaInhabitable(optLocation)>0
	  EndIf
	 EndIf  
	EndIf  
	;limits
	If foc<1 Then foc=4
	If foc>4 Then foc=1 
	If optStory<1 Then optStory=61
	If optStory>61 Then optStory=1
	;update location
	If oldStory<>optStory
	 void$=DescribeScene$(optStory)
	 If optTargetLocation>0 Then optLocation=optTargetLocation
	EndIf
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 DrawImage gBackground,rX#(400),rY#(300)
 DrawImage gLogo(1),rX#(400),rY#(175)
 DrawImage gMDickie,rX#(675),rY#(535) 
 ;previews
 x=425 : y=350
 DrawOption(1,rX#(x),rY#(y),"Scene",DescribeScene$(optStory)) : y=y+50
 DrawOption(2,rX#(x),rY#(y),"Location",areaName$(optLocation)) : y=y+70
 DrawOption(3,rX#(x),rY#(y),">>> PROCEED >>>","") 
 DrawOption(4,rX#(x),rY#(560),"<<< CANCEL <<<","")  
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
If go=-1 Then screen=10
;load scene
If go>0
 gamStory=optStory
 If gamStory=61 Then gamStory=99
 If gamStory=>10 Then powerLearned(1)=1 : powerLearned(15)=1
 If gamStory=>56
  For count=1 To 19
   powerLearned(count)=1
  Next 
 EndIf
 MoveToLocation(charStar,optLocation)
 gamLocation=charLocation(charStar)
 gamOldLocation=gamLocation
 screen=50
EndIf
End Function

;////////////////////////////////////////////////////////////////
;---------------------- RELATED FUNCTIONS -----------------------
;////////////////////////////////////////////////////////////////

;DRAW MENU ITEM
Function DrawOption(box,x,y,scriptA$,scriptB$)
 ;mouse hotspots
 If scriptB$="" Then width=95 Else width=185
 If box=>0 And (editExamine=0 Or screen<>51)
  If MouseX()=>x-width And MouseX()=<x+width And MouseY()=>y-17 And MouseY()=<y+19 Then foc=box
 EndIf
 ;assess highlight
 highlight=0
 If foc=box Or box=-1 Then highlight=1
 ;draw solo box
 If scriptB$=""
  If highlight=1 Then DrawImage gMenu(1),x,y 
  If highlight=0 Then DrawImage gMenu(2),x,y
  r=200 : g=190 : b=170
  If highlight=1 Then r=250 : g=240 : b=220
  SqueezeFont(Upper$(scriptA$),175,20)
  Outline(Upper$(scriptA$),x,y,0,0,0,r,g,b) 
 EndIf
 ;draw twin box
 If scriptB$<>""
  If highlight=1 Then DrawImage gMenu(3),x,y
  If highlight=0 Then DrawImage gMenu(4),x,y
  r=200 : g=190 : b=170
  If highlight=1 Then r=250 : g=240 : b=220
  SqueezeFont(Upper$(scriptA$),175,20)
  Outline(Upper$(scriptA$),x-93,y,0,0,0,r,g,b)
  r=200 : g=200 : b=200
  If highlight=1 Then r=255 : g=255 : b=255
  SqueezeFont(Upper$(scriptB$),175,20)
  Outline(Upper$(scriptB$),x+93,y,0,0,0,r,g,b)
 EndIf
 ;find option advice
 If foc=box Then FindAdvice(x,y)
End Function

;FIND ADVICE RELATED TO BOX
Function FindAdvice(x,y)
 ;editor
 If page=1
  ;If blockData=1 Then warnX=x : warnY=y+13 : warning$="(This value is beyond your control)"
  If foc=3 And oldRole<>charRole(0) Then advice$="(Press ENTER to update costume)" : adviceX=x : adviceY=y+13
  If foc=6 And editModel<>charModel(0) Then advice$="(Press ENTER to update model)" : adviceX=x : adviceY=y+13
 EndIf
End Function

;SQUEEZE MAIN FONT INTO BOX
Function SqueezeFont(script$,width,height)
 f=16
 SetFont font(f)
 While f>0 And (StringWidth(script$)>width Or StringHeight(script$)>height)
  f=f-1
  SetFont font(f)
 Wend
End Function

;SQUEEZE STORY FONT INTO BOX
Function SqueezeStoryFont(script$,width,height)
 f=11
 SetFont fontStory(f)
 While f>0 And (StringWidth(script$)>width Or StringHeight(script$)>height)
  f=f-1
  SetFont fontStory(f)
 Wend
End Function

;FIND ROW WITHIN GRID
Function FindRow(box,columns)
 row=Int((box-1)/4)+1
 Return row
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

;BLOCK ACCESS
Function BlockAccess()
 go=0
 If keytim=0 Then PlaySound sVoid : keytim=10
End Function

;DRAW MAP
Function DrawMap(x,y,oldArea,newArea,progress)
 ;outline
 Color 0,0,0
 Rect (x-98)+3,(y-196)+3,196,245,1
 ;map segments
 mapX=x-74 : mapY=y-172
 mapSourceX=0 : mapSourceY=0
 mapTargetX=0 : mapTargetY=0
 For area=1 To 20
  If screen=14
   If MouseX()=>mapX-22 And MouseX()=<mapX+24 And MouseY()=>mapY-22 And MouseY()=<mapY+24 Then foc=area
  EndIf
  If area=oldArea Or area=newArea Then DrawImage gMapHighlight(area),mapX,mapY Else DrawImage gMapFaded(area),mapX,mapY 
  If screen=50
   If areaWarrant(area)>0 Then DrawImage gWanted,mapX,mapY
   If area=gamTargetLocation Then DrawImage gTarget,mapX,mapY
  Else
   If (slot=0 And area=charHome(charJesus)) Or (slot>0 And area=charLocation(charJesus)) Then DrawImage gTarget,mapX,mapY
   If (slot=0 And area=charHome(charStar)) Or (slot>0 And area=charLocation(charStar)) Then DrawImage gJourney,mapX,mapY
  EndIf
  If area=oldArea Then mapSourceX=mapX : mapSourceY=mapY
  If area=newArea Then mapTargetX=mapX : mapTargetY=mapY
  mapX=mapX+49
  If mapX>x+74 Then mapX=x-74 : mapY=mapY+49
 Next
 ;journey
 If screen=50
  If newArea=oldArea
   DrawImage gJourney,mapTargetX,mapTargetY
  Else
   midX=GetCentre#(mapSourceX,mapTargetX) : midY=GetCentre#(mapSourceY,mapTargetY) 
   If progress=>1 Then DrawImage gJourney,GetCentre#(mapSourceX,midX),GetCentre#(mapSourceY,midY)
   If progress=>2 Then DrawImage gJourney,midX,midY 
   If progress=>3 Then DrawImage gJourney,GetCentre#(midX,mapTargetX),GetCentre#(midY,mapTargetY)
  EndIf
 EndIf
End Function

;MAP LOADING DISPLAY
Function MapLoader(scriptA$,scriptB$,progress)
 Cls
  DrawImage gBackground,rX#(400),rY#(300)
  ;ShowQuote(rX#(400)-115,rY#(300)+105)
  DrawMap(rX#(400),rY#(475),gamOldLocation,gamLocation,progress)
  DrawOption(-1,rX#(400),rY#(560),scriptA$,scriptB$)
  DrawImage gLogo(1),rX#(400),rY#(154)
 Flip
End Function

;STANDARD LOADING DISPLAY
Function Loader(scriptA$,scriptB$)
 Cls
  DrawImage gBackground,rX#(400),rY#(300)
  DrawImage gLogo(1),rX#(400),rY#(240)
  DrawImage gMDickie,rX#(400),rY#(530) 
  DrawOption(-1,rX#(400),rY#(240)+165,scriptA$,scriptB$)
 If screen<>6 Then Flip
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
  Graphics3D width,height,16,1+optWindow
  If task>0 ;restore media
   LoadImages()
   Loader("Please Wait","Restoring Media")
   LoadTextures()
   LoadWeaponData()
   For cyc=1 To 3
    slotPreview(cyc)=LoadImage("Data/Slot0"+cyc+"/Preview.bmp")
    If slotPreview(cyc)>0 Then MaskImage slotPreview(cyc),255,0,255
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
 If screen=50 Then namer$=charName$(charStar)+" - "+temp+".bmp"
 SaveImage(screenshot,"Photo Album/"+namer$)
 FreeImage screenshot
End Function

;MANAGE MUSIC
Function ManageMusic()
 ;request switch
 randy=Rnd(0,10000)
 If randy=<2 And chThemeChange=0
  Repeat
   newbie=Rnd(1,4)
   If newbie<1 Then newbie=1
  Until newbie<>chCurrentTheme
  chThemeChange=newbie
 EndIf
 ;pursue target volume
 chThemeTarget#=1.0 : speeder#=0.01
 If screen=50
  chThemeTarget#=PercentOf#(1.0,optMusicVolume) : speeder#=0.001
  If fadeTarget#=>1.0 Then chThemeTarget#=0 : speeder#=0.0001
 EndIf
 If screen=6 Then chThemeTarget#=0 : speeder#=0.01
 If chThemeChange>0 Then chThemeTarget#=0
 If chThemeVol#<chThemeTarget# Then chThemeVol#=chThemeVol#+speeder#
 If chThemeVol#>chThemeTarget# Then chThemeVol#=chThemeVol#-speeder#
 If chThemeVol#<0 Then chThemeVol#=0
 If chThemeVol#>1.0 Then chThemeVol#=1.0
 ;make switch
 If chThemeVol#=<0.01 And chThemeChange>0
  StopChannel(chTheme)
  LoopSound sTheme(chThemeChange)
  chTheme=PlaySound(sTheme(chThemeChange))
  chCurrentTheme=chThemeChange : chThemeChange=0
 EndIf 
 ChannelVolume chTheme,chThemeVol#
End Function