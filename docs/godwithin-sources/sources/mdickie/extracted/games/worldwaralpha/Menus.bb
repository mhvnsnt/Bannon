;//////////////////////////////////////////////////////////////////////////////
;----------------------- WORLD WAR ALPHAS: MENU SCREENS -----------------------
;//////////////////////////////////////////////////////////////////////////////

;//////////////////////////////////////////////////////////////////////////////
;------------------------------ 1. MAIN MENU ----------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function MainMenu()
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
	 ;leave
	 If KeyDown(1) Then go=-1
	 ;proceed
	 If KeyDown(28) Or ButtonPressed() Or MouseDown(1)
	  If foc=5 Then go=-1 Else go=1
	 EndIf
	EndIf
	
	;CONFIGURATION 
	If gotim>20 And keytim=0
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=6
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=6
	 If foc<1 Then foc=5
	 If foc>5 Then foc=1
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
 x=620 : y=165
 DrawOption(1,rX#(x),rY#(y),"CAMPAIGN","")
 DrawOption(2,rX#(x),rY#(y+55),"DEATHMATCH","")
 DrawOption(3,rX#(x),rY#(y+110),"OPTIONS","")
 DrawOption(4,rX#(x),rY#(y+165),"CREDITS","")
 DrawOption(5,rX#(x),rY#(500),"<<< QUIT <<<","")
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
 If foc=1 Then screen=20
 If foc=2 Then screen=10
 If foc=3 Then screen=2
 If foc=4 Then screen=6
EndIf
If go=-1 Then screen=7
End Function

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
	  If foc<6 And MouseDown(1)=0 Then foc=9 : keytim=10 
	  If foc=>7 And foc=<8 Then go=1
	  If foc=9 And keytim=0 Then go=1
	  If foc=10 Then go=-1 
	 EndIf
	EndIf
	
	;CONFIGURATION 
	If gotim>20 And keytim=0
	 ;highlight options
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=6
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=6
	 If foc<1 Then foc=10
	 If foc>10 Then foc=1
	 ;browse left
	 If KeyDown(203) Or JoyXDir()=-1 Or MouseDown(2)
	  If foc=1 Then optLevel=optLevel-1 : PlaySound sMenuBrowse : keytim=6
	  If foc=2 Then optHealth=optHealth-1 : PlaySound sMenuBrowse : keytim=6
	  If foc=3 Then optSize=optSize-5 : PlaySound sMenuBrowse : keytim=6
	  If foc=4 Then optSpeed=optSpeed-1 : PlaySound sMenuBrowse : keytim=6 
	  If foc=5 Then optCamera=optCamera-1 : PlaySound sMenuBrowse : keytim=6
	  If foc=6 Then optFog=optFog-1 : PlaySound sMenuBrowse : keytim=6
	 EndIf
	 ;browse right
	 If KeyDown(205) Or JoyXDir()=1 Or MouseDown(1)
	  If foc=1 Then optLevel=optLevel+1 : PlaySound sMenuBrowse : keytim=6
	  If foc=2 Then optHealth=optHealth+1 : PlaySound sMenuBrowse : keytim=6
	  If foc=3 Then optSize=optSize+5 : PlaySound sMenuBrowse : keytim=6
	  If foc=4 Then optSpeed=optSpeed+1 : PlaySound sMenuBrowse : keytim=6 
	  If foc=5 Then optCamera=optCamera+1 : PlaySound sMenuBrowse : keytim=6
	  If foc=6 Then optFog=optFog+1 : PlaySound sMenuBrowse : keytim=6
	 EndIf
	EndIf
	;check limits
	If optLevel<1 Then optLevel=1
	If optLevel>6 Then optLevel=6 
	If optHealth<1 Then optHealth=1
	If optHealth>4 Then optHealth=4
	If optSize<10 Then optSize=10
	If optSize>60 Then optSize=60 
	If optSpeed<1 Then optSpeed=1
	If optSpeed>3 Then optSpeed=3 
	If optCamera<1 Then optCamera=8
	If optCamera>8 Then optCamera=1 
	If optFog<0 Then optFog=4
	If optFog>4 Then optFog=0        
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 TileImage gTile
 DrawImage gLogo(1),rX#(240),rY#(240)
 DrawImage gMDickie,rX#(240),rY#(500)
 ;options
 SetFont font(1)
 x=620 : y=95
 DrawOption(1,rX#(x),rY#(y),"CPU Level",textLevel$(optLevel))
 DrawOption(2,rX#(x),rY#(y+45),"Battle Length",textLength$(optHealth))
 DrawOption(3,rX#(x),rY#(y+90),"Battle Limit",optSize+" men")
 DrawOption(4,rX#(x),rY#(y+145),"Game Speed",textSpeed$(optSpeed))
 DrawOption(5,rX#(x),rY#(y+190),"Default Camera",textCamera$(camShortcut(optCamera)))
 DrawOption(6,rX#(x),rY#(y+235),"Fog",textFog$(optFog))
 DrawOption(7,rX#(x),rY#(y+290),"REDEFINE KEYS","")
 DrawOption(8,rX#(x),rY#(y+335),"REDEFINE GAMEPAD","")
 DrawOption(9,rX#(x),rY#(485),">>> DISPLAY >>>","")
 DrawOption(10,rX#(x),rY#(530),"<<< SAVE & EXIT <<<","")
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
 If foc=7 Then screen=4
 If foc=8 Then screen=5
 If foc=9 Then screen=3
 If foc=10 Then screen=1
EndIf
If go=-1 Then SaveOptions() : screen=1
End Function

;//////////////////////////////////////////////////////////////////////////////
;--------------------------- 3. DISPLAY OPTIONS -------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function DisplayOptions()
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
	  If foc<9 And MouseDown(1)=0 Then foc=9 : keytim=10 
	  If foc=9 And keytim=0 Then go=1
	  If foc=10 Then go=-1 
	 EndIf
	EndIf
	
	;CONFIGURATION 
	oldRes=optGameRes
	If gotim>20 And keytim=0
	 ;highlight options
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=6
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=6
	 If foc<1 Then foc=10
	 If foc>10 Then foc=1
	 ;browse left
	 If KeyDown(203) Or JoyXDir()=-1 Or MouseDown(2)
	  If foc=1 Then optGameRes=optGameRes-1 : PlaySound sMenuBrowse : keytim=6
	  If foc=2 Then optMenuRes=optMenuRes-1 : PlaySound sMenuBrowse : keytim=6
	  If foc=3 Then optDetail=optDetail-1 : PlaySound sMenuBrowse : keytim=6
	  If foc=4 Then optDisposal=optDisposal-1 : PlaySound sMenuBrowse : keytim=6
	  If foc=5 Then optGore=optGore-1 : PlaySound sMenuBrowse : keytim=6
	  If foc=6 Then optFX=optFX-1 : PlaySound sMenuBrowse : keytim=6 
	  If foc=7 Then optTags=optTags-1 : PlaySound sMenuBrowse : keytim=6
	  If foc=8 Then optShadows=optShadows-1 : PlaySound sMenuBrowse : keytim=6
	 EndIf
	 ;browse right
	 If KeyDown(205) Or JoyXDir()=1 Or MouseDown(1)
	  If foc=1 Then optGameRes=optGameRes+1 : PlaySound sMenuBrowse : keytim=6
	  If foc=2 Then optMenuRes=optMenuRes+1 : PlaySound sMenuBrowse : keytim=6
	  If foc=3 Then optDetail=optDetail+1 : PlaySound sMenuBrowse : keytim=6
	  If foc=4 Then optDisposal=optDisposal+1 : PlaySound sMenuBrowse : keytim=6
	  If foc=5 Then optGore=optGore+1 : PlaySound sMenuBrowse : keytim=6
	  If foc=6 Then optFX=optFX+1 : PlaySound sMenuBrowse : keytim=6 
	  If foc=7 Then optTags=optTags+1 : PlaySound sMenuBrowse : keytim=6
	  If foc=8 Then optShadows=optShadows+1 : PlaySound sMenuBrowse : keytim=6
	 EndIf
	EndIf
	;check limits
	If optGameRes<1 Then optGameRes=1 
	If optGameRes>5 Then optGameRes=5
	If optGameRes=>2 And optGameRes<>oldRes Then optMenuRes=optGameRes
	If optMenuRes<2 Then optMenuRes=2 
	If optMenuRes>5 Then optMenuRes=5 
	If optDetail<1 Then optDetail=1
	If optDetail>3 Then optDetail=3 
	If optDisposal<0 Then optDisposal=1
	If optDisposal>1 Then optDisposal=0 	
	If optGore<0 Then optGore=0
	If optGore>3 Then optGore=3 
    If optFX<0 Then optFX=0
	If optFX>2 Then optFX=2 
	If optTags<0 Then optTags=0
	If optTags>2 Then optTags=2
    If optShadows<0 Then optShadows=1
	If optShadows>1 Then optShadows=0    
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 TileImage gTile
 DrawImage gLogo(1),rX#(240),rY#(240)
 DrawImage gMDickie,rX#(240),rY#(500)
 ;options
 SetFont font(1)
 x=620 : y=95
 DrawOption(1,rX#(x),rY#(y),"Game Resolution",textResX$(optGameRes)+" x "+textResY$(optGameRes))
 DrawOption(2,rX#(x),rY#(y+45),"Menu Resolution",textResX$(optMenuRes)+" x "+textResY$(optMenuRes))
 DrawOption(3,rX#(x),rY#(y+90),"Terrain Detail",textDetail$(optDetail))
 DrawOption(4,rX#(x),rY#(y+145),"Body Disposal",textOnOff$(optDisposal))
 DrawOption(5,rX#(x),rY#(y+190),"Gore",textGore$(optGore))
 DrawOption(6,rX#(x),rY#(y+235),"Particle FX",textFX$(optFX))
 DrawOption(7,rX#(x),rY#(y+290),"Control Indicators",textTags$(optTags))
 DrawOption(8,rX#(x),rY#(y+335),"Shadows",textOnOff$(optShadows))
 DrawOption(9,rX#(x),rY#(485),">>> PREFERENCES >>>","")
 DrawOption(10,rX#(x),rY#(530),"<<< SAVE & EXIT <<<","")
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
 If foc=9 Then screen=2 Else screen=1
EndIf
If go=-1 Then SaveOptions() : screen=1
End Function

;//////////////////////////////////////////////////////////////////////////////
;---------------------------- 4. REDEFINE KEYS --------------------------------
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
	   keyAttack=30 : keyDefend=44 : keyThrow=31
	   keyPickUp=45 : keyTactic=42 : keyChange=29
	  EndIf
	 EndIf 
	EndIf   
	
	;INPUT DELAY
    If screenCall>0 And keytim=0
     If screenCall=1 Then keyAttack=AssignKey(keyAttack)
     If screenCall=2 Then keyDefend=AssignKey(keyDefend)
     If screenCall=3 Then keyThrow=AssignKey(keyThrow)
     If screenCall=4 Then keyPickUp=AssignKey(keyPickUp)
     If screenCall=5 Then keyTactic=AssignKey(keyTactic)
     If screenCall=6 Then keyChange=AssignKey(keyChange)
    EndIf
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 TileImage gTile
 DrawImage gLogo(1),rX#(240),rY#(240)
 DrawImage gMDickie,rX#(240),rY#(500)
 ;lock mouse
 If screenCall>0 Then MoveMouse callX,callY
 ;options
 SetFont font(1)
 x=620 : y=135
 DrawOption(1,rX#(x),rY#(y),"Attack","'"+Key$(keyAttack)+"' Key")
 DrawOption(2,rX#(x),rY#(y+45),"Defend","'"+Key$(keyDefend)+"' Key")
 DrawOption(3,rX#(x),rY#(y+100),"Throw","'"+Key$(keyThrow)+"' Key")
 DrawOption(4,rX#(x),rY#(y+145),"Pick Up","'"+Key$(keyPickUp)+"' Key")
 DrawOption(5,rX#(x),rY#(y+200),"Tactics","'"+Key$(keyTactic)+"' Key")
 DrawOption(6,rX#(x),rY#(y+245),"Switch","'"+Key$(keyChange)+"' Key")
 DrawOption(7,rX#(x),rY#(y+300),"RESTORE DEFAULTS","")
 DrawOption(8,rX#(x),rY#(530),"<<< SAVE & EXIT <<<","")
 ;new overlay 
 If screenCall=1 Then DrawOption(1,rX#(x),rY#(y),"Attack","Press New Key")
 If screenCall=2 Then DrawOption(2,rX#(x),rY#(y+45),"Defend","Press New Key")
 If screenCall=3 Then DrawOption(3,rX#(x),rY#(y+100),"Throw","Press New Key")
 If screenCall=4 Then DrawOption(4,rX#(x),rY#(y+145),"Pick-Up","Press New Key")
 If screenCall=5 Then DrawOption(5,rX#(x),rY#(y+200),"Tactics","Press New Key")
 If screenCall=6 Then DrawOption(6,rX#(x),rY#(y+245),"Switch","Press New Key")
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
screen=2
End Function

;//////////////////////////////////////////////////////////////////////////////
;--------------------------- 5. REDEFINE GAMEPAD ------------------------------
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
	   buttAttack=4 : buttDefend=1 : buttThrow=5
	   buttPickUp=2 : buttTactic=6 : buttChange=3
	  EndIf
	 EndIf 
	EndIf   
	
	;INPUT DELAY
    If screenCall>0 And keytim=0
     If screenCall=1 Then buttAttack=AssignButton(buttAttack)
     If screenCall=2 Then buttDefend=AssignButton(buttDefend)
     If screenCall=3 Then buttThrow=AssignButton(buttThrow)
     If screenCall=4 Then buttPickUp=AssignButton(buttPickUp)
     If screenCall=5 Then buttTactic=AssignButton(buttTactic)
     If screenCall=6 Then buttChange=AssignButton(buttChange)
    EndIf
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 TileImage gTile
 DrawImage gLogo(1),rX#(240),rY#(240)
 DrawImage gMDickie,rX#(240),rY#(500)
 ;lock mouse
 If screenCall>0 Then MoveMouse callX,callY
 ;options
 SetFont font(1)
 x=620 : y=135
 DrawOption(1,rX#(x),rY#(y),"Attack","Button "+buttAttack)
 DrawOption(2,rX#(x),rY#(y+45),"Defend","Button "+buttDefend)
 DrawOption(3,rX#(x),rY#(y+100),"Throw","Button "+buttThrow)
 DrawOption(4,rX#(x),rY#(y+145),"Pick-Up","Button "+buttPickUp)
 DrawOption(5,rX#(x),rY#(y+200),"Tactics","Button "+buttTactic)
 DrawOption(6,rX#(x),rY#(y+245),"Switch","Button "+buttChange)
 DrawOption(7,rX#(x),rY#(y+300),"RESTORE DEFAULTS","")
 DrawOption(8,rX#(x),rY#(530),"<<< SAVE & EXIT <<<","")
 ;new overlay 
 If screenCall=1 Then DrawOption(1,rX#(x),rY#(y),"Attack","Press New Button")
 If screenCall=2 Then DrawOption(2,rX#(x),rY#(y+45),"Defend","Press New Button")
 If screenCall=3 Then DrawOption(3,rX#(x),rY#(y+100),"Throw","Press New Button")
 If screenCall=4 Then DrawOption(4,rX#(x),rY#(y+145),"Pick-Up","Press New Button")
 If screenCall=5 Then DrawOption(5,rX#(x),rY#(y+200),"Tactics","Press New Button")
 If screenCall=6 Then DrawOption(6,rX#(x),rY#(y+245),"Switch","Press New Button")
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
screen=2
End Function

;//////////////////////////////////////////////////////////////////////////////
;----------------------------- 10. BATTLE SETUP -------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function BattleSetup()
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
	  If foc<9 And MouseDown(1)=0 Then foc=9 : keytim=10 
	  If foc=9 And keytim=0 Then go=1
	  If foc=10 Then go=-1 
	 EndIf
	EndIf
	
	;CONFIGURATION 
	If gotim>20 And keytim=0
	 ;highlight options
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=6
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=6
	 If foc<1 Then foc=10
	 If foc>10 Then foc=1
	 ;browse left
	 If KeyDown(203) Or JoyXDir()=-1 Or MouseDown(2)
	  If foc=1 Then battleControl=battleControl-1 : PlaySound sMenuBrowse : keytim=6
	  For count=2 To 5
	   If foc=count 
	    cyc=count-1
	    PlaySound sMenuBrowse : keytim=6
	    Repeat
	     teamUnits(cyc)=teamUnits(cyc)-1
	     If cyc=<1 Then limit=1 Else limit=0
	     If teamUnits(cyc)<limit Then teamUnits(cyc)=21
	    Until UnitConflict(cyc)=0
	   EndIf
	  Next
	  If foc=6 Then battleSize=battleSize-1 : PlaySound sMenuBrowse : keytim=3
	  If foc=7 Then battleWeapons=battleWeapons-1 : PlaySound sMenuBrowse : keytim=6
	  If foc=8 Then battleLayout=battleLayout-1 : PlaySound sMenuBrowse : keytim=6
	 EndIf
	 ;browse right
	 If KeyDown(205) Or JoyXDir()=1 Or MouseDown(1)
	  If foc=1 Then battleControl=battleControl+1 : PlaySound sMenuBrowse : keytim=6
	  For count=2 To 5
	   If foc=count 
	    cyc=count-1
	    PlaySound sMenuBrowse : keytim=6
	    Repeat
	     teamUnits(cyc)=teamUnits(cyc)+1
	     If cyc=<1 Then limit=1 Else limit=0
	     If teamUnits(cyc)>21 Then teamUnits(cyc)=limit
	    Until UnitConflict(cyc)=0
	   EndIf
	  Next
	  If foc=6 Then battleSize=battleSize+1 : PlaySound sMenuBrowse : keytim=3
	  If foc=7 Then battleWeapons=battleWeapons+1 : PlaySound sMenuBrowse : keytim=6
	  If foc=8 Then battleLayout=battleLayout+1 : PlaySound sMenuBrowse : keytim=6
	 EndIf
	 ;reset command
	 If KeyDown(14) Or KeyDown(211) 
	  For count=2 To 5
	   If foc=count Then teamUnits(count-1)=0 : PlaySound sTrash : keytim=10
	  Next
	 EndIf
	EndIf
	;check limits
	If battleControl<0 Then battleControl=3
	If battleControl>3 Then battleControl=0
	no_teams=0
    For count=1 To 4
     If count=<1 Then limit=1 Else limit=0
     If teamUnits(count)<limit Then teamUnits(count)=21
     If teamUnits(count)>21 Then teamUnits(count)=limit
     If count>1 And teamUnits(count-1)=0 Then teamUnits(count)=0
     If teamUnits(count)<>0 Then no_teams=no_teams+1
    Next
	If battleSize<1 Then battleSize=1
    If (no_teams=1 Or battlePlayers=2) And battleSize<2 Then battleSize=2 
	If battleSize>optSize/no_teams Then battleSize=optSize/no_teams 
	If battleWeapons<0 Then battleWeapons=0
	If battleWeapons>3 Then battleWeapons=3
	If battleLayout<0 Then battleLayout=2
	If battleLayout>2 Then battleLayout=0     
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 TileImage gTile
 DrawImage gLogo(1),rX#(240),rY#(240)
 DrawImage gMDickie,rX#(240),rY#(500)
 ;options
 SetFont font(1)
 x=620 : y=95
 DrawOption(1,rX#(x),rY#(y),"Control",textControl$(battleControl))
 DrawOption(2,rX#(x),rY#(y+55),"Army 1",unitPlural$(teamUnits(1)))
 DrawOption(3,rX#(x),rY#(y+100),"Army 2",unitPlural$(teamUnits(2)))
 DrawOption(4,rX#(x),rY#(y+145),"Army 3",unitPlural$(teamUnits(3)))
 DrawOption(5,rX#(x),rY#(y+190),"Army 4",unitPlural$(teamUnits(4)))
 DrawOption(6,rX#(x),rY#(y+235),"Army Size",battleSize+" men")
 DrawOption(7,rX#(x),rY#(y+290),"Weapons",textWeapons$(battleWeapons))
 DrawOption(8,rX#(x),rY#(y+335),"Distribution",textLayout$(battleLayout))
 DrawOption(9,rX#(x),rY#(485),">>> PROCEED >>>","")
 DrawOption(10,rX#(x),rY#(530),"<<< BACK <<<","")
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
If go=1 Then screen=11
If go=-1 Then screen=1
End Function

;//////////////////////////////////////////////////////////////////////////////
;----------------------------- 11. WORLD SETUP --------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function WorldSetup()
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
	  If foc<7 And MouseDown(1)=0 Then foc=7 : keytim=10 
	  If foc=7 And keytim=0 Then go=1
	  If foc=8 Then go=-1 
	 EndIf
	EndIf
	
	;CONFIGURATION 
	If gotim>20 And keytim=0
	 ;highlight options
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=6
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=6
	 If foc<1 Then foc=8
	 If foc>8 Then foc=1
	 ;browse left
	 If KeyDown(203) Or JoyXDir()=-1 Or MouseDown(2)
	  If foc=1 Then battleMap=battleMap-1 : PlaySound sMenuBrowse : keytim=6
	  If foc=2 Then battleTerrain=battleTerrain-1 : PlaySound sMenuBrowse : keytim=6
	  If foc=3 Then battleContours=battleContours-1 : PlaySound sMenuBrowse : keytim=6
	  If foc=4 Then battleArchitect=battleArchitect-1 : PlaySound sMenuBrowse : keytim=6
	  If foc=5 Then battleSky=battleSky-1 : PlaySound sMenuBrowse : keytim=6
	  If foc=6 Then battleAtmos=battleAtmos-1 : PlaySound sMenuBrowse : keytim=6
	 EndIf
	 ;browse right
	 If KeyDown(205) Or JoyXDir()=1 Or MouseDown(1)
	  If foc=1 Then battleMap=battleMap+1 : PlaySound sMenuBrowse : keytim=6
	  If foc=2 Then battleTerrain=battleTerrain+1 : PlaySound sMenuBrowse : keytim=6
	  If foc=3 Then battleContours=battleContours+1 : PlaySound sMenuBrowse : keytim=6
	  If foc=4 Then battleArchitect=battleArchitect+1 : PlaySound sMenuBrowse : keytim=6
	  If foc=5 Then battleSky=battleSky+1 : PlaySound sMenuBrowse : keytim=6
	  If foc=6 Then battleAtmos=battleAtmos+1 : PlaySound sMenuBrowse : keytim=6
	 EndIf
	EndIf
	;check limits
	If battleMap<1 Then battleMap=no_maps
	If battleMap>no_maps Then battleMap=1
	If battleTerrain<1 Then battleTerrain=no_terrains
	If battleTerrain>no_terrains Then battleTerrain=1
	If battleContours<0 Then battleContours=0
	If battleContours>5 Then battleContours=5
	If battleArchitect<0 Then battleArchitect=no_structures
	If battleArchitect>no_structures Then battleArchitect=0
	If battleSky<1 Then battleSky=4
	If battleSky>4 Then battleSky=1
	If battleAtmos<1 Then battleAtmos=5
	If battleAtmos>5 Then battleAtmos=1  
	;determine team control
	For team=1 To optPlayLim
     teamControl(team)=0
    Next
    If battleControl=>1 And battleControl=<2 Then teamControl(1)=1 : teamControl(2)=0
    If battleControl=3 Then teamControl(1)=1 : teamControl(2)=1  
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 TileImage gTile
 DrawImage gLogo(1),rX#(240),rY#(240)
 DrawImage gMDickie,rX#(240),rY#(500)
 ;options
 SetFont font(1)
 x=620 : y=195
 DrawOption(1,rX#(x),rY#(y),"Map",battleMap+" / "+no_maps)
 DrawOption(2,rX#(x),rY#(y+45),"Texture",battleTerrain+" / "+no_terrains)
 DrawOption(3,rX#(x),rY#(y+90),"Contours",textContours$(battleContours))
 DrawOption(4,rX#(x),rY#(y+145),"Architecture",textArchitect$(battleArchitect))
 DrawOption(5,rX#(x),rY#(y+190),"Background",textSky$(battleSky))
 DrawOption(6,rX#(x),rY#(y+235),"Atmosphere",textAtmos$(battleAtmos))
 DrawOption(7,rX#(x),rY#(485),">>> PROCEED >>>","")
 DrawOption(8,rX#(x),rY#(530),"<<< BACK <<<","")
 ;map previews
 DrawImage gMapPreview(battleMap),rX#(x)-75,rY#(y)-100
 DrawImage gTerrainPreview(battleTerrain),rX#(x)+75,rY#(y)-100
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
If go=1 Then slot=0 : game=0 : mapTurn=1 : screen=50
If go=-1 Then screen=10
End Function

;////////////////////////////////////////////////////////////////
;---------------------- RELATED FUNCTIONS -----------------------
;////////////////////////////////////////////////////////////////

;DRAW MENU ITEM
Function DrawOption(box,x#,y#,scriptA$,scriptB$)
 ;assess hotspots
 If scriptB$="" Then width#=90 Else width#=155
 If box=>0 And box<90 And foc<90
  If MouseX()=>x#-width# And MouseX()<x#+width# And MouseY()>y#-21 And MouseY()<y#+21 Then foc=box
 EndIf
 ;assess highlight
 highlight=0
 If foc=box Or box=-1 Then highlight=1
 ;draw solo box
 If scriptB$=""
  If highlight=1 Then DrawImage gMenu(1),x#,y# 
  If highlight=0 Then DrawImage gMenu(2),x#,y#
  SqueezeFont(scriptA$,170,2)
  r=135 : g=125 : b=65
  If highlight=1 Then r=240 : g=215 : b=65
  Outline(scriptA$,x#,y#-2,0,0,0,r,g,b) 
 EndIf
 ;draw twin box
 If scriptB$<>""
  If highlight=1 Then DrawImage gMenu(3),x#,y# 
  If highlight=0 Then DrawImage gMenu(4),x#,y# 
  If foc=box Then DrawImage gIcon,x#,y#-2
  SqueezeFont(scriptA$,140,2)
  r=135 : g=125 : b=65
  If highlight=1 Then r=240 : g=215 : b=65
  Outline(scriptA$,x#-75,y#-2,0,0,0,r,g,b)
  SqueezeFont(scriptB$,140,2)
  r=130 : g=130 : b=130
  If highlight=1 Then r=190 : g=190 : b=190
  Outline(scriptB$,x#+75,y#-2,0,0,0,r,g,b)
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
  For v=1 To 8
   If JoyDown(v)=1 And keytim=0 Then value=v : screenCall=0 : PlaySound sMenuSelect : gotim=0 : keytim=20
  Next
  If KeyDown(1) And keytim=0 Then value=current : screenCall=0 : PlaySound sMenuBack : go=0 : gotim=0 : keytim=30
 Wend
 Return value
End Function

;UNIT CONFLICT?
Function UnitConflict(cyc)
 conflict=0
 ;ignore missing models
 If teamUnits(cyc)>0 And teamUnits(cyc)<20
  If unitModel$(teamUnits(cyc))="" Then conflict=1
 EndIf
 ;prevent duplicates
 For v=1 To 4
  If cyc<>v And teamUnits(cyc)>0 And teamUnits(v)>0 
   If teamUnits(v)=teamUnits(cyc) Then conflict=1
   If teamUnits(cyc)=20 And teamUnits(v)=<8 Then conflict=1 
   If teamUnits(v)=20 And teamUnits(cyc)=<8 Then conflict=1
   If teamUnits(cyc)=21 And teamUnits(v)=>10 And teamUnits(v)=<19 Then conflict=1 
   If teamUnits(v)=21 And teamUnits(cyc)=>10 And teamUnits(cyc)=<19 Then conflict=1
  EndIf
 Next
 Return conflict
End Function

;STANDARD LOADING DISPLAY
Function Loader(scriptA$,scriptB$)
 If screen>0
  Cls
  TileImage gTile
  DrawImage gLogo(1),rX#(400),rY#(215)
  DrawOption(-1,rX#(400),rY#(530),scriptA$,scriptB$)
  ShowQuote(gamQuote,400,445)
  Flip
 Else
  DrawOption(-1,rX#(400),rY#(530),scriptA$,scriptB$)
  Flip
 EndIf
End Function

;QUICK LOADING DISPLAY
Function QuickLoader(x#,y#,scriptA$,scriptB$)
 SetFont font(1)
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
   LoadWeaponData()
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
 If game=0 Then namer$="Deathmatch - "+temp+".bmp"
 If game=1 Then namer$=mapName$(mapTarget)+" ("+gamYear(slot)+") - "+temp+".bmp"
 SaveImage(screenshot,"Photo Album/"+namer$)
End Function