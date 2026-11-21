;//////////////////////////////////////////////////////////////////////////////
;------------------------- GRASS ROOTS: MENU SCREENS --------------------------
;//////////////////////////////////////////////////////////////////////////////

;//////////////////////////////////////////////////////////////////////////////
;------------------------------- 2. OPTIONS -----------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function Options()
;frame rating
timer=CreateTimer(60)
;MAIN LOOP
foc=8 : oldfoc=foc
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
	If gotim>30 And keytim=0
	 ;leave
	 If KeyDown(1) Then go=-1
	 ;proceed
	 If KeyDown(28) Or JoyDown(1) Or MouseDown(1)
	  If foc=7 Or foc=8 Then go=1
	  If foc=9 Then go=-1
	 EndIf
	EndIf
	
	;CONFIGURATION 
	If gotim>30 And keytim=0
	 ;browse up
	 If KeyDown(200) Or JoyYDir()=-1 
	  newFoc=foc-1
	  If foc=1 Then newFoc=foc
	  If foc=>8 And foc=<9 Then newFoc=7
	  If newFoc<>foc Then foc=newFoc : keytim=10
	 EndIf
	 ;browse down
	 If KeyDown(208) Or JoyYDir()=1 
	  newFoc=foc+1
	  If foc=>8 And foc=<9 Then newFoc=foc
	  If newFoc<>foc Then foc=newFoc : keytim=10
	 EndIf
	 ;browse left
	 If KeyDown(203) Or JoyXDir()=-1
	  newFoc=foc
	  If foc=8 Then newFoc=9
	  If newFoc<>foc Then foc=newFoc : keytim=10
	 EndIf
	 ;browse right
	 If KeyDown(205) Or JoyXDir()=1 
	  newFoc=foc
	  If foc=9 Then newFoc=8
	  If newFoc<>foc Then foc=newFoc : keytim=10
	 EndIf
	 ;scroll left 
	 If KeyDown(203) Or JoyXDir()=-1 Or MouseDown(2) 
	  If foc=1 Then optLevel=optLevel-1 : PlaySound sMenuBrowse : keytim=10
	  If foc=2 Then optSpeed=optSpeed-1 : PlaySound sMenuBrowse : keytim=10
	  If foc=3 Then optLength=optLength-1 : PlaySound sMenuBrowse : keytim=10
	  If foc=4 Then optShotAssist=optShotAssist-1 : PlaySound sMenuBrowse : keytim=10
	  If foc=5 Then optPassAssist=optPassAssist-1 : PlaySound sMenuBrowse : keytim=10
	  If foc=6 Then optTeamControl=optTeamControl-1 : PlaySound sMenuBrowse : keytim=10
	 EndIf
	 ;scroll right
	 If KeyDown(205) Or JoyXDir()=1 Or MouseDown(1) 
	  If foc=1 Then optLevel=optLevel+1 : PlaySound sMenuBrowse : keytim=10
	  If foc=2 Then optSpeed=optSpeed+1 : PlaySound sMenuBrowse : keytim=10
	  If foc=3 Then optLength=optLength+1 : PlaySound sMenuBrowse : keytim=10
	  If foc=4 Then optShotAssist=optShotAssist+1 : PlaySound sMenuBrowse : keytim=10
	  If foc=5 Then optPassAssist=optPassAssist+1 : PlaySound sMenuBrowse : keytim=10
	  If foc=6 Then optTeamControl=optTeamControl+1 : PlaySound sMenuBrowse : keytim=10
	 EndIf 
	EndIf 
	;limits
	If optLevel<0 Then optLevel=0
	If optLevel>4 Then optLevel=4
	If optSpeed<1 Then optSpeed=1
	If optSpeed>4 Then optSpeed=4
	If optLength<1 Then optLength=1
	If optLength>5 Then optLength=5
	If optShotAssist<0 Then optShotAssist=1
	If optShotAssist>1 Then optShotAssist=0
	If optPassAssist<0 Then optPassAssist=2
	If optPassAssist>2 Then optPassAssist=0
	If optTeamControl<0 Then optTeamControl=1
	If optTeamControl>1 Then optTeamControl=0   
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 TileImage gTile
 DrawImage gLogo(1),rX#(260),rY#(260)
 ;options
 SetFont font(1)
 x=620 : y=115
 DrawOption(1,rX#(x),rY#(y),"CPU Level",textLevel$(optLevel))
 DrawOption(2,rX#(x),rY#(y+45),"Game Speed",textSpeed$(optSpeed))
 DrawOption(3,rX#(x),rY#(y+90),"Match Length","2 x "+optLength+" mins")
 DrawOption(4,rX#(x),rY#(y+145),"Shot Assistance",textShotAssist$(optShotAssist))
 DrawOption(5,rX#(x),rY#(y+190),"Pass Assistance",textPassAssist$(optPassAssist))
 DrawOption(6,rX#(x),rY#(y+235),"Team Control",textTeamControl$(optTeamControl))
 DrawOption(7,rX#(x),rY#(y+290),"REDEFINE CONTROLS","")
 DrawOption(8,rX#(500),rY#(560),">>> GRAPHICS >>>","") 
 DrawOption(9,rX#(300),rY#(560),"<<< SAVE & EXIT <<<","")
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
 If foc=7 Then screen=4 ;redefine keys
 If foc=8 Then screen=3 ;graphics
EndIf
If go=-1 Then screen=1
End Function

;//////////////////////////////////////////////////////////////////////////////
;--------------------------- 3. DISPLAY OPTIONS -------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function DisplayOptions()
;frame rating
timer=CreateTimer(60)
;MAIN LOOP
foc=8 : oldfoc=foc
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
	If gotim>30 And keytim=0
	 ;leave
	 If KeyDown(1) Then go=-1
	 ;proceed
	 If KeyDown(28) Or JoyDown(1) Or MouseDown(1)
	  If foc=8 Then go=1
	  If foc=9 Then go=-1
	 EndIf
	EndIf
	
	;CONFIGURATION 
	oldRes=optGameRes 
	If gotim>30 And keytim=0
	 ;browse up
	 If KeyDown(200) Or JoyYDir()=-1 
	  newFoc=foc-1
	  If foc=1 Then newFoc=foc
	  If foc=>8 And foc=<9 Then newFoc=7
	  If newFoc<>foc Then foc=newFoc : keytim=10
	 EndIf
	 ;browse down
	 If KeyDown(208) Or JoyYDir()=1 
	  newFoc=foc+1
	  If foc=>8 And foc=<9 Then newFoc=foc
	  If newFoc<>foc Then foc=newFoc : keytim=10
	 EndIf
	 ;browse left
	 If KeyDown(203) Or JoyXDir()=-1
	  newFoc=foc
	  If foc=8 Then newFoc=9
	  If newFoc<>foc Then foc=newFoc : keytim=10
	 EndIf
	 ;browse right
	 If KeyDown(205) Or JoyXDir()=1 
	  newFoc=foc
	  If foc=9 Then newFoc=8
	  If newFoc<>foc Then foc=newFoc : keytim=10
	 EndIf
	 ;scroll left 
	 If KeyDown(203) Or JoyXDir()=-1 Or MouseDown(2) 
	  If foc=1 Then optGameRes=optGameRes-1 : PlaySound sMenuBrowse : keytim=10
	  If foc=2 Then optMenuRes=optMenuRes-1 : PlaySound sMenuBrowse : keytim=10
	  If foc=3 Then optCamera=optCamera-1 : PlaySound sMenuBrowse : keytim=10
	  If foc=4 Then optAtmos=optAtmos-1 : PlaySound sMenuBrowse : keytim=10
	  If foc=5 Then optFX=optFX-1 : PlaySound sMenuBrowse : keytim=10
	  If foc=6 Then optTags=optTags-1 : PlaySound sMenuBrowse : keytim=10
	  If foc=7 Then optPointers=optPointers-1 : PlaySound sMenuBrowse : keytim=10
	 EndIf
	 ;scroll right
	 If KeyDown(205) Or JoyXDir()=1 Or MouseDown(1) 
	  If foc=1 Then optGameRes=optGameRes+1 : PlaySound sMenuBrowse : keytim=10
	  If foc=2 Then optMenuRes=optMenuRes+1 : PlaySound sMenuBrowse : keytim=10
	  If foc=3 Then optCamera=optCamera+1 : PlaySound sMenuBrowse : keytim=10
	  If foc=4 Then optAtmos=optAtmos+1 : PlaySound sMenuBrowse : keytim=10
	  If foc=5 Then optFX=optFX+1 : PlaySound sMenuBrowse : keytim=10
	  If foc=6 Then optTags=optTags+1 : PlaySound sMenuBrowse : keytim=10
	  If foc=7 Then optPointers=optPointers+1 : PlaySound sMenuBrowse : keytim=10
	 EndIf 
	EndIf 
	;limits
	If optGameRes<1 Then optGameRes=1 
	If optGameRes>5 Then optGameRes=5
	If optGameRes=>2 And optGameRes<>oldRes Then optMenuRes=optGameRes
	If optMenuRes<2 Then optMenuRes=2 
	If optMenuRes>5 Then optMenuRes=5 
	If optCamera<1 Then optCamera=10
	If optCamera>10 Then optCamera=1
	If optAtmos<0 Then optAtmos=1
	If optAtmos>1 Then optAtmos=0
	If optFX<0 Then optFX=0
	If optFX>2 Then optFX=2
	If optTags<0 Then optTags=0
	If optTags>2 Then optTags=0
	If optPointers<0 Then optPointers=0
	If optPointers>2 Then optPointers=2   
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 TileImage gTile
 DrawImage gLogo(1),rX#(260),rY#(260)
 ;options
 SetFont font(1)
 x=620 : y=115
 DrawOption(1,rX#(x),rY#(y),"Game Resolution",textResX$(optGameRes)+" x "+textResY$(optGameRes))
 DrawOption(2,rX#(x),rY#(y+45),"Menu Resolution",textResX$(optMenuRes)+" x "+textResY$(optMenuRes))
 DrawOption(3,rX#(x),rY#(y+100),"Default Camera",textCamera$(camShortcut(optCamera)))
 DrawOption(4,rX#(x),rY#(y+145),"Fog Effect",textOnOff$(optAtmos))
 DrawOption(5,rX#(x),rY#(y+190),"Particle Effects",textFX$(optFX))
 DrawOption(6,rX#(x),rY#(y+245),"Highlighters",textTags$(optTags))
 DrawOption(7,rX#(x),rY#(y+290),"Ball Indicator",textPointers$(optPointers))
 DrawOption(8,rX#(500),rY#(560),">>> PREFERENCES >>>","") 
 DrawOption(9,rX#(300),rY#(560),"<<< SAVE & EXIT <<<","")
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
If go=1 Then screen=2
If go=-1 Then screen=1
End Function

;//////////////////////////////////////////////////////////////////////////////
;-------------------------- 4. REDEFINE CONTROLS ------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function RedefineControls()
;frame rating
timer=CreateTimer(60)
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
	If gotim>30 And keytim=0 And screenCall=0
	 ;leave
	 If KeyDown(1) Then go=-1
	 ;proceed
	 If KeyDown(28) Or JoyDown(1) Or MouseDown(1)
	  If foc=8 Then go=-1
	 EndIf
	EndIf
	
	;CONFIGURATION 
	If gotim>30 And keytim=0 And screenCall=0
	 ;browse up
	 If KeyDown(200) Or JoyYDir()=-1 
	  newFoc=foc-1
	  If foc=1 Then newFoc=foc
	  If newFoc<>foc Then foc=newFoc : keytim=10
	 EndIf
	 ;browse down
	 If KeyDown(208) Or JoyYDir()=1 
	  newFoc=foc+1
	  If foc=8 Then newFoc=foc
	  If newFoc<>foc Then foc=newFoc : keytim=10
	 EndIf
	 If KeyDown(28) Or JoyDown(1) Or MouseDown(1)
	  ;enter new command
	  If foc=<6 
	   PlaySound sMenuBrowse : keytim=20
	   callX=MouseX() : callY=MouseY()
	   screenCall=foc
	  EndIf
	  ;restore defaults
	  If foc=7
	   PlaySound sTrash : keytim=20
	   keyShoot=44 : keyPass=45 : keyLob=46
       buttShoot=1 : buttPass=2 : buttLob=3
	  EndIf
	 EndIf 
	EndIf   
	
	;INPUT DELAY
    If screenCall>0 And keytim=0
     If screenCall=1 Then keyShoot=AssignKey(keyShoot)
     If screenCall=2 Then keyPass=AssignKey(keyPass)
     If screenCall=3 Then keyLob=AssignKey(keyLob)
     If screenCall=4 Then buttShoot=AssignButton(buttShoot)
     If screenCall=5 Then buttPass=AssignButton(buttPass)
     If screenCall=6 Then buttLob=AssignButton(buttLob)
    EndIf
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 TileImage gTile
 DrawImage gLogo(1),rX#(260),rY#(260)
 ;lock mouse
 If screenCall>0 Then MoveMouse callX,callY
 ;options
 SetFont font(1)
 x=620 : y=115
 DrawOption(1,rX#(x),rY#(y),"Keyboard Shoot","'"+Key$(keyShoot)+"' Key")
 DrawOption(2,rX#(x),rY#(y+45),"Keyboard Pass","'"+Key$(keyPass)+"' Key")
 DrawOption(3,rX#(x),rY#(y+90),"Keyboard Lob","'"+Key$(keyLob)+"' Key")
 DrawOption(4,rX#(x),rY#(y+145),"Gamepad Shoot","Button "+buttShoot)
 DrawOption(5,rX#(x),rY#(y+190),"Gamepad Pass","Button "+buttPass)
 DrawOption(6,rX#(x),rY#(y+235),"Gamepad Lob","Button "+buttLob)
 DrawOption(7,rX#(x),rY#(y+290),"RESTORE DEFAULTS","")
 DrawOption(8,rX#(400),rY#(560),"<<< SAVE & EXIT <<<","")
 ;new overlay 
 If screenCall=1 Then DrawOption(1,rX#(x),rY#(y),"Keyboard Shoot","Press New Key")
 If screenCall=2 Then DrawOption(2,rX#(x),rY#(y+45),"Keyboard Pass","Press New Key")
 If screenCall=3 Then DrawOption(3,rX#(x),rY#(y+90),"Keyboard Lob","Press New Key")
 If screenCall=4 Then DrawOption(4,rX#(x),rY#(y+145),"Gamepad Shoot","Press New Button")
 If screenCall=5 Then DrawOption(5,rX#(x),rY#(y+190),"Gamepad Pass","Press New Button")
 If screenCall=6 Then DrawOption(6,rX#(x),rY#(y+235),"Gamepad Lob","Press New Button")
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
;----------------------------- 10. MATCH SETUP --------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function MatchSetup()
;reset player selections
ResetSelections()
;frame rating
timer=CreateTimer(60)
;MAIN LOOP
foc=8 : oldfoc=foc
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
	If gotim>30 And keytim=0
	 ;leave
	 If KeyDown(1) Then go=-1
	 ;proceed
	 If KeyDown(28) Or JoyDown(1) Or MouseDown(1)
	  If foc<8 And MouseDown(1)=0 Then foc=8 : keytim=15 
	  If foc=8 And keytim=0 Then go=1
	  If foc=9 Then go=-1 
	 EndIf
	EndIf
	
	;CONFIGURATION 
	oldMatch=matchType
	If gotim>30 And keytim=0
	 ;browse up
	 If KeyDown(200) Or JoyYDir()=-1 
	  newFoc=foc-1
	  If foc=1 Then newFoc=foc
	  If foc=8 Or foc=9 Then newFoc=7 
	  If newFoc<>foc Then foc=newFoc : keytim=10
	 EndIf
	 ;browse down
	 If KeyDown(208) Or JoyYDir()=1
      newFoc=foc+1
	  If foc=8 Or foc=9 Then newFoc=foc
	  If newFoc<>foc Then foc=newFoc : keytim=10
     EndIf
     ;browse left
	 If KeyDown(203) Or JoyXDir()=-1 
	  newFoc=foc
	  If foc=8 Then newFoc=9
	  If newFoc<>foc Then foc=newFoc : keytim=10
	 EndIf
	 ;browse right
	 If KeyDown(205) Or JoyXDir()=1 
	  newFoc=foc
	  If foc=9 Then newFoc=8
	  If newFoc<>foc Then foc=newFoc : keytim=10
	 EndIf 
	 ;limits
	 If foc<1 Then foc=1
	 If foc>9 Then foc=9
	 ;browse left
	 If KeyDown(203) Or JoyXDir()=-1 Or MouseDown(2)
	  If foc=1 Then matchType=matchType-1 : PlaySound sMenuBrowse : keytim=10
	  If foc=2 Then matchPlayers=matchPlayers-1 : PlaySound sMenuBrowse : keytim=10
	  If foc=3 Then matchHumans=matchHumans-1 : PlaySound sMenuBrowse : keytim=10
	  If foc=4 Then matchHandicap=matchHandicap-1 : PlaySound sMenuBrowse : keytim=10
	  If foc=5 Then matchRules=matchRules-1 : PlaySound sMenuBrowse : keytim=10
	  If foc=6 Then matchFouls=matchFouls-1 : PlaySound sMenuBrowse : keytim=10
	  If foc=7 Then matchTime=matchTime-1 : PlaySound sMenuBrowse : keytim=10
	 EndIf
	 ;browse right
	 If KeyDown(205) Or JoyXDir()=1 Or MouseDown(1)
	  If foc=1 Then matchType=matchType+1 : PlaySound sMenuBrowse : keytim=10
	  If foc=2 Then matchPlayers=matchPlayers+1 : PlaySound sMenuBrowse : keytim=10
	  If foc=3 Then matchHumans=matchHumans+1 : PlaySound sMenuBrowse : keytim=10
	  If foc=4 Then matchHandicap=matchHandicap+1 : PlaySound sMenuBrowse : keytim=10
	  If foc=5 Then matchRules=matchRules+1 : PlaySound sMenuBrowse : keytim=10
	  If foc=6 Then matchFouls=matchFouls+1 : PlaySound sMenuBrowse : keytim=10
	  If foc=7 Then matchTime=matchTime+1 : PlaySound sMenuBrowse : keytim=10
	 EndIf
	EndIf
	;check limits
	If matchType<1 Then matchType=5
	If matchType>5 Then matchType=1
	If matchType=1
	 If matchPlayers<2 Then matchPlayers=2
	 If matchPlayers>5 Then matchPlayers=5 
	EndIf
	If matchType=2
	 If matchPlayers<1 Then matchPlayers=1
	 If matchPlayers>3 Then matchPlayers=3 
	EndIf
	If matchType=3
	 If matchPlayers<1 Then matchPlayers=1
	 If matchPlayers>5 Then matchPlayers=5 
	EndIf
	If matchType=4
	 If matchPlayers<1 Then matchPlayers=1
	 If matchPlayers>5 Then matchPlayers=5
	EndIf  
	If matchType=5
	 If matchPlayers<1 Then matchPlayers=1
	 If matchPlayers>5 Then matchPlayers=5 
	EndIf     
	If matchHumans<0 Then matchHumans=0
	If matchType=3 And matchHumans>matchPlayers Then matchHumans=matchPlayers 
	If matchHumans>2 Then matchHumans=2
	If matchHandicap<0 Then matchHandicap=0
	If matchHandicap>2 Then matchHandicap=2     
	If matchRules<0 Then matchRules=0
	If matchRules>3 Then matchRules=3
	If matchType=3 Or matchPlayers<2
     If matchRules>1 Then matchRules=1
    EndIf
	If matchFouls<0 Then matchFouls=0
	If matchFouls>2 Then matchFouls=2
	If matchTime<1 Then matchTime=1
	If matchTime>5 Then matchTime=5  
	;refresh match preset
	If matchType<>oldMatch Then LoadMatch()  
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 TileImage gTile
 DrawImage gLogo(1),rX#(260),rY#(260)
 ;options
 SetFont font(1)
 x=620 : y=120
 DrawOption(1,rX#(x),rY#(y),"Format",textMatch$(matchType))
 namer$=matchPlayers+" Vs "+matchPlayers
 If matchType=3 Or matchType=4 Then namer$=matchPlayers+" Vs Keeper"
 DrawOption(2,rX#(x),rY#(y+45),"Participants",namer$)
 DrawOption(3,rX#(x),rY#(y+90),"Control",textControl$(matchHumans))
 DrawOption(4,rX#(x),rY#(y+135),"Handicap",textHandicap$(matchHandicap))
 DrawOption(5,rX#(x),rY#(y+190),"Pitch Rules",textRules$(matchRules))
 DrawOption(6,rX#(x),rY#(y+235),"Foul Rules",textFouls$(matchFouls))
 namer$="2 x "+matchTime+" mins"
 If matchType=5 Then namer$="N/A"
 DrawOption(7,rX#(x),rY#(y+280),"Time Limit",namer$)
 DrawOption(8,rX#(500),rY#(560),">>> NEXT >>>","")
 DrawOption(9,rX#(300),rY#(560),"<<< BACK >>>","")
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
If go=1 Then screen=13
If go=-1 Then screen=1
End Function

;//////////////////////////////////////////////////////////////////////////////
;----------------------------- 13. PITCH SETUP --------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function PitchSetup()
;reset player selections
ResetSelections()
;frame rating
timer=CreateTimer(60)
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
	If gotim>30 And keytim=0
	 ;leave
	 If KeyDown(1) Then go=-1
	 ;proceed
	 If KeyDown(28) Or JoyDown(1) Or MouseDown(1)
	  If foc<5 And MouseDown(1)=0 Then foc=5 : keytim=15 
	  If foc=5 And keytim=0 Then go=1
	  If foc=6 Then go=-1 
	 EndIf
	EndIf
	
	;CONFIGURATION 
	If gotim>30 And keytim=0
	 ;browse up
	 If KeyDown(200) Or JoyYDir()=-1 
	  newFoc=foc-1
	  If foc=1 Then newFoc=foc
	  If foc=5 Or foc=6 Then newFoc=4
	  If newFoc<>foc Then foc=newFoc : keytim=10
	 EndIf
	 ;browse down
	 If KeyDown(208) Or JoyYDir()=1
      newFoc=foc+1
	  If foc=5 Or foc=6 Then newFoc=foc
	  If newFoc<>foc Then foc=newFoc : keytim=10
     EndIf
     ;browse left
	 If KeyDown(203) Or JoyXDir()=-1 
	  newFoc=foc
	  If foc=5 Then newFoc=6
	  If newFoc<>foc Then foc=newFoc : keytim=10
	 EndIf
	 ;browse right
	 If KeyDown(205) Or JoyXDir()=1 
	  newFoc=foc
	  If foc=6 Then newFoc=5
	  If newFoc<>foc Then foc=newFoc : keytim=10
	 EndIf 
	 ;limits
	 If foc<1 Then foc=1
	 If foc>6 Then foc=6
	 ;browse left
	 If KeyDown(203) Or JoyXDir()=-1 Or MouseDown(2)
	  If foc=1 Then matchVenue=matchVenue-1 : PlaySound sMenuBrowse : keytim=10
	  If foc=2 Then matchAtmos=matchAtmos-1 : PlaySound sMenuBrowse : keytim=10
	  If foc=3 Then matchCrowd=matchCrowd-1 : PlaySound sMenuBrowse : keytim=10
	  If foc=4 Then matchBall=matchBall-1 : PlaySound sMenuBrowse : keytim=10
	 EndIf
	 ;browse right
	 If KeyDown(205) Or JoyXDir()=1 Or MouseDown(1)
	  If foc=1 Then matchVenue=matchVenue+1 : PlaySound sMenuBrowse : keytim=10
	  If foc=2 Then matchAtmos=matchAtmos+1 : PlaySound sMenuBrowse : keytim=10
	  If foc=3 Then matchCrowd=matchCrowd+1 : PlaySound sMenuBrowse : keytim=10
	  If foc=4 Then matchBall=matchBall+1 : PlaySound sMenuBrowse : keytim=10 
	 EndIf
	EndIf
	;check limits
	If matchVenue<1 Then matchVenue=no_venues
	If matchVenue>no_venues Then matchVenue=1
	If matchAtmos<1 Then matchAtmos=5
	If matchAtmos>5 Then matchAtmos=1 
	If matchCrowd<0 Then matchCrowd=0
	If matchCrowd>2 Then matchCrowd=2   
	If matchBall<1 Then matchBall=no_balls
	If matchBall>no_balls Then matchBall=1      
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 TileImage gTile
 DrawImage gLogo(1),rX#(260),rY#(260)
 ;options
 SetFont font(1)
 x=620 : y=300
 DrawImage gVenue(matchVenue),rX#(x),rY#(y-100)
 DrawImage gVenue(0),rX#(x),rY#(y-100)
 DrawOption(1,rX#(x),rY#(y),"Venue",textVenue$(matchVenue))
 DrawOption(2,rX#(x),rY#(y+45),"Atmosphere",textAtmos$(matchAtmos))
 DrawOption(3,rX#(x),rY#(y+90),"Attendance",textCrowd$(matchCrowd))
 DrawOption(4,rX#(x),rY#(y+145),"Ball",matchBall+"/"+no_balls)
 If gBallPreview(matchBall)>0
  DrawImage gBallPreview(matchBall),rX#(x),rY#(y+145)-1
 EndIf
 DrawOption(5,rX#(500),rY#(560),">>> NEXT >>>","")
 DrawOption(6,rX#(300),rY#(560),"<<< BACK >>>","")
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
If go=-1 Then screen=10
End Function

;//////////////////////////////////////////////////////////////////////////////
;----------------------------- 11. SELECT TEAM --------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function SelectTeam()
;assess requirements
required=2
If matchType=2 Then required=2
If matchType=3 Or matchType=4 Then required=matchPlayers+1
If screenAgenda<>0 Or screenSource<>0 Then required=1
;frame rating
timer=CreateTimer(60)
;MAIN LOOP
foc=no_squads+1 : oldfoc=foc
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
	If gotim>30 And keytim=0
	 ;leave
	 If KeyDown(1) Then go=-1
	 ;proceed
	 If KeyDown(28) Or JoyDown(1) Or MouseDown(1) 
	  If foc=no_squads+1 And CountSelections()<required Then go=-1 Else go=1
	  If go=1 And foc=>1 And foc=<no_squads
	   If screenAgenda=0 And matchType<>3 And matchType<>4 Then go=0
	   If screenAgenda=1 And squadLocked(foc) Then BlockAccess()
	   If trader>0 And squadSize(foc)=>9 Then BlockAccess()
	  EndIf 
	 EndIf
	EndIf
	
	;CONFIGURATION 
	If gotim>30 And keytim=0
	 ;browse up
	 If KeyDown(200) Or JoyYDir()=-1 
	  newFoc=foc-1
	  If foc=1 Or foc=6 Or foc=14 Then newFoc=foc
	  If foc=no_squads+1 Then newFoc=13 
	  If newFoc<>foc Then foc=newFoc : keytim=10
	 EndIf
	 ;browse down
	 If KeyDown(208) Or JoyYDir()=1
      newFoc=foc+1
	  If foc=5 Or foc=13 Or foc=21 Then newFoc=no_squads+1
	  If foc=no_squads+1 Then newFoc=foc
	  If newFoc<>foc Then foc=newFoc : keytim=10
     EndIf
     ;browse left
	 If KeyDown(203) Or JoyXDir()=-1 
	  newFoc=foc-8
	  If foc=>1 And foc=<8 Then newFoc=foc
	  If newFoc<>foc Then foc=newFoc : keytim=10
	 EndIf
	 ;browse right
	 If KeyDown(205) Or JoyXDir()=1 
	  newFoc=foc+8
	  If foc=>14 And foc=<21 Then newFoc=foc
	  If newFoc<>foc Then foc=newFoc : keytim=10
	 EndIf 
	 ;limits
	 If foc<1 Then foc=1
	 If foc>no_squads+1 Then foc=no_squads+1
	 ;select/deselect
	 If screenAgenda=0 And matchType<>3 And matchType<>4 And foc=>1 And foc=<no_squads
	  If KeyDown(28) Or JoyDown(1) Or MouseDown(1)
	   If squadSize(foc)=<1 Then PlaySound sVoid : keytim=20 
	   If squadSize(foc)=>2 Then PlaySound sMenuBrowse : keytim=20
	   If squadSelected(foc)=0 And squadSize(foc)>1 And CountSelections()<required
	    For count=1 To required
	     If teamSquad(count)=0 And squadSelected(foc)=0 Then teamSquad(count)=foc : squadSelected(foc)=count
	    Next 
	   Else
	    For count=1 To required
	     If teamSquad(count)=foc Then teamSquad(count)=0 : squadSelected(foc)=0
	    Next 
	   EndIf
	  EndIf
	 EndIf
	 ;reset locks
	 If KeyDown(29) And KeyDown(19) 
	  PlaySound sTrash : keytim=20
	  For count=1 To no_squads
	   squadLocked(count)=1
	  Next
	 EndIf
	 ;remove locks
	 If KeyDown(56) And KeyDown(207) 
	  PlaySound sCrowd(6) : keytim=20
	  For count=1 To no_squads
	   squadLocked(count)=0
	  Next
	 EndIf 
	EndIf
	
	;assess final lock
	locks=0
	For count=1 To no_squads
	 If squadLocked(count)=0 Then locks=locks+1
	Next  
	If locks=>20 Then squadLocked(21)=0 Else squadLocked(21)=1
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 TileImage gTile
 DrawImage gLogo(2),rX#(180),rY#(115)
 ;team summary
 ;If foc=>1 And foc=<no_squads Then PreviewSquad(foc,rX#(180),rY#(180))
 ;team boxes
 SetFont font(1)
 x=180 : y=240
 For cyc=1 To no_squads
  DrawOption(cyc,rX#(x),rY#(y),squadName$(cyc),"")
  If screenAgenda=1 And squadLocked(cyc) 
   DrawImage gMenu(0),rX#(x),rY#(y)
  Else
   If foc=cyc
    If KeyDown(31) Then stats=1 Else stats=0
    PreviewSquad(cyc,rX#(x),rY#(y)-40,squadSize(cyc),stats)
   EndIf
  EndIf
  If matchType<>3 And matchType<>4 And required>1 And squadSelected(cyc)>0 Then DrawBallID(squadSelected(cyc),rX#(x),rY#(y))
  If matchType=>3 And matchType=<4 And required>1
   For v=1 To required
    If charSelected(pChar(v))>0 And charSquad(pChar(v))=cyc
     DrawBallID(charSelected(pChar(v)),(rX#(x)-15)+(15*charSelected(pChar(v))),rY#(y))
    EndIf
   Next
  EndIf 
  y=y+60
  If y>500 Then x=x+220 : y=60
 Next
 ;options
 namer$="<<< BACK <<<"
 If screenAgenda=0 And CountSelections()=>required Then namer$=">>> PROCEED >>>"
 DrawOption(no_squads+1,rX#(400),rY#(560),namer$,"") 
 ;advice
 If screenAgenda=0 And required>1
  SetFont font(1)
  If matchType<>3 And matchType<>4 Then Outline(CountSelections()+"/"+required+" Teams Selected",rX#(180),rY#(560),0,0,0,255,255,255)
  If matchType=3 Or matchType=4 Then Outline(CountSelections()+"/"+required+" Players Selected",rX#(180),rY#(560),0,0,0,255,255,255)
 EndIf
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect
 If trader>0 Then DrawImage charPhoto(trader),MouseX()-10,MouseY()-8  
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
FreeTimer timer
If go=1 Then PlaySound sMenuGo Else PlaySound sMenuBack 
If screenAgenda=0 ;playing
 If go=1 And CountSelections()<required Then squad=foc : screen=12
 If go=1 And CountSelections()=>required Then PrepareMatch() : screenSource=1 : screen=15
 If go=-1 Then screen=13
EndIf
If screenAgenda=1 And trader=0 ;editing
 If go=1 Then squad=foc : screen=12
 If go=-1 Then screen=1
EndIf
If screenAgenda=1 And trader>0 ;trading
 If go=1 Then squad=foc : Trade(trader,squad) : screen=12
 If go=-1 Then squad=charSquad(trader) : screen=12
EndIf
;preserve squad data before exhibition
If screen=15 And game=0 Then SaveWorld()
End Function

;//////////////////////////////////////////////////////////////////////////////
;---------------------------- 12. SELECT PLAYER -------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function SelectPlayer()
;assess requirements
required=2
If matchType=2 Then required=3
If matchType=3 Or matchType=4 Then required=matchPlayers+1
If screenAgenda<>0 Or screenSource<>0 Then required=1
;frame rating
timer=CreateTimer(60)
;MAIN LOOP
trader=0
sourceX=0 : sourceY=0
targetX=0 : targetY=0 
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
	If gotim>30 And keytim=0
	 ;leave
	 If KeyDown(1) Then go=-1 
	 ;proceed
	 If KeyDown(28) Or JoyDown(1) Or MouseDown(1) 
	  If foc=no_slots+1 And CountSelections()<required Then go=-1 Else go=1
	  If go=1 And foc=>1 And foc=<no_slots 
	   If screenAgenda=0 Or trader>0 Then go=0
	   If screenSource=>1 And screenSource=<2 And team>matchHumans Then go=0
	   If screenSource=2 Then BlockAccess()
	   If screenAgenda=2
	    char=squadRoster(squad,foc)
	    If char=gamChar Or charVariable(char)=4 Or charVariable(char)=5 Or charOldVariable(char)=5 Then BlockAccess()
	   EndIf
	   If screenAgenda=3 And charInjured(squadRoster(squad,foc))>0 Then BlockAccess()
	  EndIf
	 EndIf
	 ;cancel trades
	 If KeyDown(1) Or KeyDown(28) Or JoyDown(1) Or MouseDown(1) Or KeyDown(57) Or JoyDown(2) Or MouseDown(2)
	  If trader>0 And (foc>no_slots Or KeyDown(1))
	   PlaySound sMenuBack : keytim=20
	   trader=0 : go=0
	  EndIf
	 EndIf
	EndIf
	
	;ASSESS SLOTS
	no_slots=squadSize(squad)
	;new character slot
	If trader=0 And screenAgenda=1 And screenSource=0 And squadSize(squad)<optTeamLim And no_chars<optCharLim
	 no_slots=squadSize(squad)+1
     charName$(no_chars+1)="~ CREATE NEW ~" 
     squadRoster(squad,squadSize(squad)+1)=no_chars+1
    EndIf
    ;trade character slot
	If trader>0 And squadRoster(squad,trader)<>gamChar And screenAgenda=1 And screenSource=0 And squadSize(squad)>1
	 no_slots=squadSize(squad)+1
     charName$(no_chars+1)="~ NEW TEAM ~"
     squadRoster(squad,squadSize(squad)+1)=no_chars+1
    EndIf
    ;training session slot
	If screenAgenda=3 And squadSize(squad)>1
	 no_slots=squadSize(squad)+1
     charName$(no_chars+1)="PASS & SHOOT"
     squadRoster(squad,squadSize(squad)+1)=no_chars+1
    EndIf
    If gotim=<1 Then foc=no_slots+1
	
	;CONFIGURATION 
	If gotim>30 And keytim=0
	 ;highlight options
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=10
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=10
	 ;limits
	 If foc<1 Then foc=1
	 If foc>no_slots+1 Then foc=no_slots+1
	 ;reset status
	 If screenAgenda=1 And game=0 And screenSource=0 And foc=>1 And foc=<squadSize(squad)
	  If KeyDown(14)
	   PlaySound sTrash : keytim=20
	   charHealth(squadRoster(squad,foc))=100
	   charInjured(squadRoster(squad,foc))=0
	  EndIf
	 EndIf
	 ;select/deselect
	 If screenAgenda=0 And foc=>1 And foc=<no_slots And trader=0
	  If KeyDown(28) Or JoyDown(1) Or MouseDown(1)
	   PlaySound sMenuBrowse : keytim=20
	   char=squadRoster(squad,foc)
	   If charSelected(char)=0 And CountSelections()<required
	    For count=1 To required
	     If pChar(count)=0 And charSelected(char)=0 Then pChar(count)=char : charSelected(char)=count
	    Next 
	   Else
	    For count=1 To required
	     If pChar(count)=char Then pChar(count)=0 : charSelected(char)=0
	    Next 
	   EndIf
	  EndIf
	 EndIf  
	 ;switching
	 If (screenAgenda=1 Or screenAgenda=3) And foc=>1 And foc=<no_slots And (team=<matchHumans Or screenSource=0 Or screenAgenda=3)
	  blocked=0
	  If game=1 And squad=gamTeam
	   If charVariable(squadRoster(squad,foc))=2 Or charOldVariable(squadRoster(squad,foc))=2 Then blocked=1
	  EndIf
	  If KeyDown(57) Or JoyDown(2) Or MouseDown(2) Or KeyDown(28) Or JoyDown(1) Or MouseDown(1) 
	   If trader>0 And blocked=0
	    PlaySound sMenuBrowse : keytim=20
        If foc=<squadSize(squad) And trader<>foc
         If screenSource=2
          SwapPositions(FindCharacter(squadRoster(squad,trader)),FindCharacter(squadRoster(squad,foc)))
         EndIf
         temp=squadRoster(squad,foc)
         squadRoster(squad,foc)=squadRoster(squad,trader)
         squadRoster(squad,trader)=temp
         trader=0
        EndIf 
        If trader=foc And blocked=0 Then trader=0
        If blocked=1 Then PlaySound sVoid : keytim=20
	    If foc=squadSize(squad)+1 Then go=1
	   Else
	    If KeyDown(57) Or JoyDown(2) Or MouseDown(2) 
	     If blocked=0 Then trader=foc : PlaySound sMenuBrowse : keytim=20
	     If blocked=1 Then PlaySound sVoid : keytim=20
	    EndIf
	   EndIf
	  EndIf
	 EndIf 
	EndIf 
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 TileImage gTile
 DrawImage gLogo(1),rX#(260),rY#(260)
 ;plot switching lines
 If trader>0 And sourceX<>0 And sourceY<>0
  If targetX=0 And targetY=0 Then targetX=sourceX : targetY=sourceY
  differ=GetDiff#(sourceY,targetY)/2
  If sourceY<targetY Then midY=sourceY+differ Else midY=sourceY-differ
  If sourceY=targetY Then midY=sourceY
  DrawLine(rX#(sourceX)-80,rY#(sourceY),rX#(sourceX)-160,rY#(midY),250,Rnd(180,220),100)
  DrawLine(rX#(sourceX)-160,rY#(midY),rX#(targetX)-80,rY#(targetY),250,Rnd(180,220),100)
  DrawImage gBall,rX#(sourceX)-160,rY#(midY)
 EndIf
 ;character boxes
 SetFont font(1)
 sourceX=0 : sourceY=0 : targetX=0 : targetY=0 
 x=620 : y=290-((no_slots*45)/2)
 If no_slots>0
  For cyc=1 To no_slots
   char=squadRoster(squad,cyc)
   DrawOption(cyc,rX#(x),rY#(y),charName$(char),"")
   If foc=cyc Then statto=1 Else statto=0
   If cyc=<squadSize(squad) Then DrawProfile(char,rX#(x),rY#(y),statto)
   If screenAgenda=0 And charSelected(char)>0 Then DrawBallID(charSelected(char),rX#(x),rY#(y))
   If cyc=trader Then sourceX=x : sourceY=y
   If foc=cyc Then targetX=x : targetY=y
   If screenSource=>1 And screenSource=<2 Then divider=matchPlayers Else divider=5
   If cyc=divider And cyc<no_slots
    DrawImage gDivider,rX#(x),rY#(y+30)
    y=y+60 
   Else 
    y=y+45
   EndIf
  Next
 EndIf
 ;options
 namer$="<<< BACK <<<"
 If screenAgenda=0 And CountSelections()=>required Then namer$=">>> PROCEED >>>"
 DrawOption(no_slots+1,rX#(400),rY#(560),namer$,"") 
 ;advice
 If screenAgenda=0 And required>1
  SetFont font(1)
  If matchType<>3 And matchType<>4 Then Outline(CountSelections()+"/"+required+" Teams Selected",rX#(180),rY#(560),0,0,0,255,255,255)
  If matchType=3 Or matchType=4 Then Outline(CountSelections()+"/"+required+" Players Selected",rX#(180),rY#(560),0,0,0,255,255,255)
 EndIf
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
If screenAgenda=0 ;playing
 If go=1 Then PrepareMatch() : screen=15
 If go=-1 Then screen=11
EndIf
If screenAgenda=1 ;editing
 If go=1 And trader=0 Then saver=squadRoster(squad,foc) : screen=51
 If go=1 And trader>0 Then trader=squadRoster(squad,trader) : screen=11
 If go=-1 And screenSource=0 Then screen=11
 If go=-1 And screenSource=1 Then screen=15
 If go=-1 And screenSource=2 Then screen=15
 If go=-1 And screenSource=3 Then screen=17
EndIf
If screenAgenda=2 ;trading
 If go=1 
  negChar=squadRoster(squad,foc) : screen=52
  If charSquad(negChar)<>gamTeam Then negTopic=1 : negSubTopic=Rnd(0,2)
  If charSquad(negChar)=gamTeam And squadSize(gamTarget)<optTeamLim 
   If charEyes(negChar)=1 Then negTopic=2
   If charEyes(negChar)=2 Then negTopic=Rnd(2,3)
   If charEyes(negChar)=3 Then negTopic=3
  EndIf
  If charSquad(negChar)=gamTeam And squadSize(gamTarget)=>optTeamLim Then negTopic=4
 EndIf
 If go=-1 Then screen=17
EndIf
If screenAgenda=3 ;training
 If go=1 And foc=<squadSize(squad) Then negChar=squadRoster(squad,foc) : screen=54
 If go=1 And foc=squadSize(squad)+1 
  matchVenue=gamVenue : matchAtmos=gamAtmos : matchBall=gamBall
  matchType=4 : LoadMatch() : matchCrowd=0
  If matchVenue=>11 And matchVenue=<13
   If matchRules>2 Then matchRules=2
  EndIf
  matchPlayers=squadSize(squad)-1
  If matchPlayers>4 Then matchPlayers=4
  For count=1 To matchPlayers
   pChar(count)=squadRoster(squad,count+1)
  Next
  pChar(matchPlayers+1)=squadRoster(squad,1)
  PrepareMatch() : screenSource=1 : screen=15
 EndIf
 If go=-1 Then screen=17
EndIf
End Function

;//////////////////////////////////////////////////////////////////////////////
;---------------------------- 14. EDIT TACTICS --------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function EditTactics()
;translate formation
If teamSide(team)=2
 For count=1 To 5
  squadDefendX#(squad,count)=100-squadDefendX#(squad,count)
  squadDefendZ#(squad,count)=100-squadDefendZ#(squad,count)
  squadAttackX#(squad,count)=100-squadAttackX#(squad,count)
  squadAttackZ#(squad,count)=100-squadAttackZ#(squad,count) 
 Next
EndIf
;frame rating
timer=CreateTimer(60)
;MAIN LOOP
no_slots=matchPlayers
If no_slots>squadSize(squad) Then no_slots=squadSize(squad)
foc=no_slots+3 : oldfoc=foc : page=1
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
	If gotim>30 And keytim=0
	 ;leave
	 If KeyDown(1) 
	  go=-1
	  If foc=>90 Then go=0 : foc=foc-88 : PlaySound sMenuBrowse : keytim=15
	 EndIf
	 ;proceed
	 If KeyDown(28) Or JoyDown(1) Or MouseDown(1) 
	  If trader>0 Then go=0
	  If foc=no_slots+3 Then go=-1
	 EndIf
	 ;cancel trades
	 If KeyDown(1) Or KeyDown(28) Or JoyDown(1) Or MouseDown(1) Or KeyDown(57) Or JoyDown(2) Or MouseDown(2)
	  If trader>0 And (foc<3 Or foc>no_slots+2 Or KeyDown(1))
	   PlaySound sMenuBack : keytim=20
	   trader=0 : go=0
	  EndIf
	 EndIf
	EndIf
	
	;CONFIGURATION 
	squadFormation(0,page)=squadFormation(squad,page)
	If gotim>30 And keytim=0
	 ;highlight options
	 If KeyDown(200) Or JoyYDir()=-1 
	  If foc=>2 And foc=<no_slots+3 Then foc=foc-1 : keytim=10
	 EndIf
	 If KeyDown(208) Or JoyYDir()=1 
	  If foc=>1 And foc=<no_slots+2 Then foc=foc+1 : keytim=10
	 EndIf
	 ;browse situations
	 If foc=1
	  If KeyDown(203) Or JoyXDir()=-1 Or MouseDown(2) Then page=page-1 : PlaySound sMenuBrowse : keytim=10
	  If KeyDown(205) Or JoyXDir()=1 Or MouseDown(1) Then page=page+1 : PlaySound sMenuBrowse : keytim=10
	 EndIf
	 If team=<matchHumans Or screenSource=0
	  ;browse formations
	  blocked=0
	  If game=1 And squad=gamTeam And (gamVariable=2 Or gamOldVariable=2) Then blocked=1
	  If foc=2 And blocked=0
	   If KeyDown(203) Or JoyXDir()=-1 Or MouseDown(2) Then squadFormation(squad,page)=squadFormation(squad,page)-1 : PlaySound sMenuBrowse : keytim=10
	   If KeyDown(205) Or JoyXDir()=1 Or MouseDown(1) Then squadFormation(squad,page)=squadFormation(squad,page)+1 : PlaySound sMenuBrowse : keytim=10
	  EndIf
	  ;select/deselect
	  If (KeyDown(28) Or JoyDown(1) Or MouseDown(1))
	   If game=1 And squad=gamTeam And foc=>3 And foc=<no_slots+2 
	    If charVariable(squadRoster(squad,foc-2))=2 Or charOldVariable(squadRoster(squad,foc-2))=2 Then blocked=1
	   EndIf
	   If foc=>3 And foc=<no_slots+2 And keytim=0 
	    If blocked=0 Then foc=foc+88 : PlaySound sMenuBrowse : keytim=20
        If blocked=1 Then PlaySound sVoid : keytim=20
       EndIf 
       If foc=>90 And keytim=0
        If blocked=0 Then foc=foc-88 : PlaySound sMenuBrowse : keytim=20
	    If blocked=1 Then PlaySound sVoid : keytim=20
	   EndIf
	  EndIf  
	  ;adjust defensive positions
	  mouserX=MouseXSpeed() : mouserY=MouseYSpeed() 
	  If foc=>90 And page=1
	   If KeyDown(203) Or JoyXDir()=-1 Or mouserX<0 Then squadDefendX#(squad,foc-90)=squadDefendX#(squad,foc-90)-1 : keytim=2
	   If KeyDown(205) Or JoyXDir()=1 Or mouserX>0 Then squadDefendX#(squad,foc-90)=squadDefendX#(squad,foc-90)+1 : keytim=2 
	   If KeyDown(200) Or JoyYDir()=-1 Or mouserY<0 Then squadDefendZ#(squad,foc-90)=squadDefendZ#(squad,foc-90)+1 : keytim=2
	   If KeyDown(208) Or JoyYDir()=1 Or mouserY>0 Then squadDefendZ#(squad,foc-90)=squadDefendZ#(squad,foc-90)-1 : keytim=2 
	  EndIf
	  ;adjust attacking positions
	  If foc=>90 And page=2
	   If KeyDown(203) Or JoyXDir()=-1 Or mouserX<0 Then squadAttackX#(squad,foc-90)=squadAttackX#(squad,foc-90)-1 : keytim=2
	   If KeyDown(205) Or JoyXDir()=1 Or mouserX>0 Then squadAttackX#(squad,foc-90)=squadAttackX#(squad,foc-90)+1 : keytim=2 
	   If KeyDown(200) Or JoyYDir()=-1 Or mouserY<0 Then squadAttackZ#(squad,foc-90)=squadAttackZ#(squad,foc-90)+1 : keytim=2
	   If KeyDown(208) Or JoyYDir()=1 Or mouserY>0 Then squadAttackZ#(squad,foc-90)=squadAttackZ#(squad,foc-90)-1 : keytim=2 
	  EndIf
	  ;switching
	  If foc=>3 And foc=<no_slots+2
	   blocked=0
	   If game=1 And squad=gamTeam
	    If charVariable(squadRoster(squad,foc-2))=2 Or charOldVariable(squadRoster(squad,foc-2))=2 Then blocked=1
	   EndIf
	   If KeyDown(57) Or JoyDown(2) Or MouseDown(2) Or KeyDown(28) Or JoyDown(1) Or MouseDown(1)
	    If trader>0 And blocked=0
	     PlaySound sMenuBrowse : keytim=20
         If foc-2=<squadSize(squad) And trader<>foc-2
          If screenSource=2
           SwapPositions(FindCharacter(squadRoster(squad,trader)),FindCharacter(squadRoster(squad,foc-2)))
          EndIf
          temp=squadRoster(squad,foc-2)
          squadRoster(squad,foc-2)=squadRoster(squad,trader)
          squadRoster(squad,trader)=temp
          trader=0
         EndIf 
         If trader=foc-2 And blocked=0 Then trader=0
	     If blocked=1 Then PlaySound sVoid : keytim=20
	    Else
	     If KeyDown(57) Or JoyDown(2) Or MouseDown(2) 
	      If blocked=0 Then trader=foc-2 : PlaySound sMenuBrowse : keytim=20
	      If blocked=1 Then PlaySound sVoid : keytim=20
	     EndIf
	    EndIf
	   EndIf
	  EndIf
	 EndIf 
	EndIf 
	;limits
	If page>2 Then page=1
	If page<1 Then page=2
	If squadFormation(squad,page)>no_forms Then squadFormation(squad,page)=1
	If squadFormation(squad,page)<1 Then squadFormation(squad,page)=no_forms 
	For count=1 To 5
	 If squadDefendX#(squad,count)<1 Then squadDefendX#(squad,count)=1
	 If squadDefendX#(squad,count)>100 Then squadDefendX#(squad,count)=100 
	 If squadDefendZ#(squad,count)<1 Then squadDefendZ#(squad,count)=1
	 If squadDefendZ#(squad,count)>100 Then squadDefendZ#(squad,count)=100 
	 If squadAttackX#(squad,count)<1 Then squadAttackX#(squad,count)=1
	 If squadAttackX#(squad,count)>100 Then squadAttackX#(squad,count)=100 
	 If squadAttackZ#(squad,count)<1 Then squadAttackZ#(squad,count)=1
	 If squadAttackZ#(squad,count)>100 Then squadAttackZ#(squad,count)=100 
	Next
	;update formation
	If squadFormation(squad,page)<>squadFormation(0,page)
	 For count=1 To 5
	  If page=1 
	   squadDefendX#(squad,count)=formX#(squadFormation(squad,page),page,count)
	   squadDefendZ#(squad,count)=formZ#(squadFormation(squad,page),page,count) 
	   If teamSide(team)=2
        squadDefendX#(squad,count)=100-squadDefendX#(squad,count)
        squadDefendZ#(squad,count)=100-squadDefendZ#(squad,count)
       EndIf
	  EndIf
	  If page=2
	   squadAttackX#(squad,count)=formX#(squadFormation(squad,page),page,count)
	   squadAttackZ#(squad,count)=formZ#(squadFormation(squad,page),page,count) 
	   If teamSide(team)=2
        squadAttackX#(squad,count)=100-squadAttackX#(squad,count)
        squadAttackZ#(squad,count)=100-squadAttackZ#(squad,count) 
       EndIf
	  EndIf
	 Next
	EndIf	
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 TileImage gTile
 DrawImage gLogo(1),rX#(260),rY#(260)
 ;plot switching lines
 If trader>0 And sourceX<>0 And sourceY<>0
  If targetX=0 And targetY=0 Then targetX=sourceX : targetY=sourceY
  differ=GetDiff#(sourceY,targetY)/2
  If sourceY<targetY Then midY=sourceY+differ Else midY=sourceY-differ
  If sourceY=targetY Then midY=sourceY
  DrawLine(rX#(sourceX)-80,rY#(sourceY),rX#(sourceX)-160,rY#(midY),250,Rnd(180,220),100)
  DrawLine(rX#(sourceX)-160,rY#(midY),rX#(targetX)-80,rY#(targetY),250,Rnd(180,220),100)
  DrawImage gBall,rX#(sourceX)-160,rY#(midY)
 EndIf
 ;formation
 SetFont font(1)
 radarX#=rX#(260) : radarY#=rY#(260)
 DrawImage gFormation,radarX#,radarY#
 For cyc=1 To no_slots
  defX#=radarX#-150 : defY#=radarY#+100
  defX#=defX#+PercentOf#(300,squadDefendX#(squad,cyc))
  defY#=defY#-PercentOf#(200,squadDefendZ#(squad,cyc))
  attX#=radarX#-150 : attY#=radarY#+100
  attX#=attX#+PercentOf#(300,squadAttackX#(squad,cyc))
  attY#=attY#-PercentOf#(200,squadAttackZ#(squad,cyc))
  If page=1 Then blipX#=defX# : blipY#=defY# : r=220 : g=50 : b=0
  If page=2 Then blipX#=attX# : blipY#=attY# : r=50 : g=100 : b=220
  If foc-90=cyc Then DrawImage gHighlight,blipX#,blipY#
  If foc-2=cyc Or foc-90=cyc
   If page=1 Then DrawLine(defX#,defY#,attX#,attY#,220,50,0) : Outline("A",attX#,attY#,0,0,0,220,50,0)
   If page=2 Then DrawLine(defX#,defY#,attX#,attY#,50,100,220) : Outline("D",defX#,defY#,0,0,0,50,100,220)
  EndIf
  DrawImage charPhoto(squadRoster(squad,cyc)),blipX#,blipY#-15
 Next
 ;options
 SetFont font(1)
 x=620 : y=140
 If page=1 Then namer$="Defending" Else namer$="Attacking"
 DrawOption(1,rX#(x),rY#(y),"Situation",namer$)
 DrawOption(2,rX#(x),rY#(y+45),"Formation",formName$(squadFormation(squad,page)))
 ;warnings
 SetFont font(1)
 If foc=2 And game=1 And squad=gamTeam
  If gamVariable=2 Or gamOldVariable=2 Then Outline("(This value is temporarily locked)",rX#(x),rY#(y+45)+16,0,0,0,200,100,100)
 EndIf
 ;character boxes
 x=620 : y=260
 sourceX=0 : sourceY=0 : targetX=0 : targetY=0 
 For cyc=1 To no_slots
  char=squadRoster(squad,cyc)
  DrawOption(cyc+2,rX#(x),rY#(y),charName$(char),"")
  If foc-2=cyc Or foc-90=cyc Then statto=1 Else statto=0
  DrawProfile(char,rX#(x),rY#(y),statto)
  If cyc=trader Then sourceX=x : sourceY=y
  If foc-2=cyc Then targetX=x : targetY=y
  y=y+45
 Next
 ;exit
 DrawOption(no_slots+3,rX#(400),rY#(560),"<<< BACK <<<","")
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
;restore formation
If teamSide(team)=2
 For count=1 To 5
  squadDefendX#(squad,count)=100-squadDefendX#(squad,count)
  squadDefendZ#(squad,count)=100-squadDefendZ#(squad,count)
  squadAttackX#(squad,count)=100-squadAttackX#(squad,count)
  squadAttackZ#(squad,count)=100-squadAttackZ#(squad,count) 
 Next
EndIf
;transfer to game
If screenSource=2 Then UpdateFormations(0)
;proceed
If screenSource=<2 Then screen=15
If screenSource=3 Then screen=17
End Function

;//////////////////////////////////////////////////////////////////////////////
;-------------------------- 15. MATCH PREPARATIONS ----------------------------
;//////////////////////////////////////////////////////////////////////////////
Function PrepareTeams()
;translate game health
If screenSource=2
 TranslateStatus()
EndIf
;assess options
limited=0
If matchType=3 Or matchType=4 Then limited=1
If matchType=5 And screenSource=2 Then limited=1
;frame rating
timer=CreateTimer(60)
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
	If gotim>30 And keytim=0
	 ;leave
	 If KeyDown(1)
	  If game=0 And screenSource<>2 Then go=-1
	  If screenSource=2 Then foc=5 : go=1
	 EndIf
	 ;proceed
	 If KeyDown(28) Or JoyDown(1) Or MouseDown(1) 
	  If foc=6 Then go=-1 Else go=1
	  If matchType<>1 And (foc=2 Or foc=4) Then BlockAccess()
	 EndIf
	EndIf
	;automatic proceed
	If screenSource=<1 And limited=1 Then foc=5 : go=1 
	
	;CONFIGURATION
	If gotim>30 And keytim=0
	 ;browse up
	 If KeyDown(200) Or JoyYDir()=-1 
	  newFoc=foc-1
	  If foc=1 Then newFoc=foc
	  If limited=1 And foc=>5 And foc=<6 Then newFoc=foc
	  If newFoc<>foc Then foc=newFoc : keytim=10
	 EndIf
	 ;browse down
	 If KeyDown(208) Or JoyYDir()=1 
	  newFoc=foc+1
	  If foc=>5 And foc=<6 Then newFoc=foc
	  If newFoc<>foc Then foc=newFoc : keytim=10
	 EndIf
	 ;browse left
	 If KeyDown(203) Or JoyXDir()=-1 
	  newFoc=foc
	  If (game=0 Or screenSource=2) And foc=5 Then newFoc=6
	  If newFoc<>foc Then foc=newFoc : keytim=10
	 EndIf
	 ;browse right
	 If KeyDown(205) Or JoyXDir()=1 
	  newFoc=foc
	  If (game=0 Or screenSource=2) And foc=6 Then newFoc=5
	  If newFoc<>foc Then foc=newFoc : keytim=10
	 EndIf
	EndIf
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
If limited=0 Or screenSource=2
 TileImage gTile
 If limited=1
  DrawImage gLogo(1),rX#(400),rY#(260)
 Else 
  DrawImage gLogo(1),rX#(260),rY#(260)
 EndIf
 ;options
 SetFont font(1)
 x=620 : y=185
 If limited=0
  ;team one
  prefix$="VIEW"
  If matchHumans=>1 Then prefix$="EDIT"
  DrawOption(1,rX#(x),rY#(y),prefix$+" TEAM","")
  PreviewSquad(teamSquad(1),rX#(x),rY#(y)-40,matchPlayers,0)
  DrawBallID(1,rX#(x),rY#(y)) : y=y+45
  DrawOption(2,rX#(x),rY#(y),prefix$+" TACTICS","")
  DrawBallID(1,rX#(x),rY#(y)) : y=y+80
  ;team two
  prefix$="VIEW"
  If matchHumans=>2 Then prefix$="EDIT"
  DrawOption(3,rX#(x),rY#(y),prefix$+" TEAM","")
  PreviewSquad(teamSquad(2),rX#(x),rY#(y)-40,matchPlayers,0)
  DrawBallID(2,rX#(x),rY#(y)) : y=y+45
  DrawOption(4,rX#(x),rY#(y),prefix$+" TACTICS","")
  DrawBallID(2,rX#(x),rY#(y)) : y=y+45
 EndIf
 ;exit
 If (game=0 Or screenSource=2)
  If screenSource=2 Then namer$=">>> RESUME >>>" Else namer$=">>> PLAY >>>"
  DrawOption(5,rX#(500),rY#(560),namer$,"")
  If screenSource=2 Then namer$="<<< QUIT <<<" Else namer$="<<< BACK <<<"
  DrawOption(6,rX#(300),rY#(560),namer$,"")
 EndIf
 If game=1 And screenSource<>2
  If screenSource=2 Then namer$=">>> RESUME >>>" Else namer$=">>> PLAY >>>" 
  DrawOption(5,rX#(400),rY#(560),namer$,"")
 EndIf
 ;warnings
 SetFont font(1)
 x=620 : y=185 
 If matchType<>1 
  If foc=2 Then Outline("(Irrelevant to match type)",rX#(x),rY#(y+45)+16,0,0,0,200,100,100)
  If foc=4 Then Outline("(Irrelevant to match type)",rX#(x),rY#(y+170)+16,0,0,0,200,100,100)
 EndIf
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip
EndIf
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
FreeTimer timer
If limited=0 Or screenSource=2
 If go=1 Then PlaySound sMenuGo Else PlaySound sMenuBack 
EndIf
If go=1 
 If foc=1 Then team=1 : squad=teamSquad(team) : screen=12 : screenAgenda=1 ;edit players 1
 If foc=2 Then team=1 : squad=teamSquad(team) : screen=14 ;edit tactics 1
 If foc=3 Then team=2 : squad=teamSquad(team) : screen=12 : screenAgenda=1 ;edit players 2
 If foc=4 Then team=2 : squad=teamSquad(team) : screen=14 ;edit tactics 2
 If foc=5 
  screen=50 : screenAgenda=0 
  If screenSource<>2 Then matchSubstitute=0 ;start game
  If screenSource=2 And matchSubstitute=0 Then go=0 ;resume game (without subs)
  If screenSource=2 And matchSubstitute=1 Then AutomatedSubs() : go=1 ;reload game (with subs)
 EndIf
EndIf
If go=-1 
 If screenSource=1 Then screenSource=0 : screen=10 : screenAgenda=0 ;exit menu (exhibition)
 If screenSource=2 Then go=-1 : screen=50 : screenAgenda=0 ;exit game
EndIf
;restore original health
If go=-1 And screenSource=1
 For char=1 To no_chars
  charKitPreset(char)=charOldKit(char)
  charHealth(char)=charOldHealth(char)
  charInjured(char)=charOldInjured(char)
 Next
EndIf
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
  ;DrawImage gBall,x#-75,y#-2 : DrawImage gBall,x#+75,y#-2
  SqueezeFont(scriptA$,170,2)
  r=135 : g=235 : b=135
  If highlight=1 Then r=255 : g=255 : b=130
  Outline(scriptA$,x#,y#-2,0,0,0,r,g,b) 
 EndIf
 ;draw twin box
 If scriptB$<>""
  If highlight=1 Then DrawImage gMenu(3),x#,y# 
  If highlight=0 Then DrawImage gMenu(4),x#,y# 
  If foc=box Then DrawImage gBall,x#,y#-2
  SqueezeFont(scriptA$,140,2)
  r=135 : g=235 : b=135
  If highlight=1 Then r=255 : g=255 : b=130
  Outline(scriptA$,x#-75,y#-2,0,0,0,r,g,b)
  SqueezeFont(scriptB$,140,2)
  r=220 : g=180 : b=140
  If highlight=1 Then r=255 : g=255 : b=130
  Outline(scriptB$,x#+75,y#-2,0,0,0,r,g,b)
 EndIf
 ;editor warnings
 EditorWarnings(box,x#,y#)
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

;BLOCK ACCESS
Function BlockAccess()
 go=0
 If keytim=0 Then PlaySound sVoid : keytim=20
End Function

;RESET SELECTIONS
Function ResetSelections()
 ;squad handles
 For count=1 To no_squads
  squadSelected(count)=0
 Next
 ;character handles
 For char=1 To no_chars
  charSelected(char)=0
  charLoaded(char)=0
  charPlayed(char)=0
 Next
 ;game handles
 For count=1 To 10
  pChar(count)=0
  teamSquad(count)=0
 Next
End Function

;COUNT SELECTIONS
Function CountSelections()
 ;count actual selections
 chosen=0
 For count=1 To 10
  If pChar(count)>0 Or teamSquad(count)>0 Then chosen=chosen+1
 Next
 ;assume none outside of match
 If screenAgenda<>0 Or screenSource<>0 Then chosen=0
 Return chosen
End Function

;PREVIEW SQUAD
Function PreviewSquad(cyc,x,y,range,wheel)
 ;line-up
 photoX=(x+10)-((range*20)/2)
 For v=1 To range
  DrawImage charPhoto(squadRoster(cyc,v)),photoX,y
  photoX=photoX+20
 Next
 ;stat wheel 
 If wheel=1
  statX=x+100 : statY=y+40
  DrawImage gStats,statX,statY
  SetFont font(0)
  GetStatColour(0,TeamValue(cyc,1),0)
  Outline(TeamValue(cyc,1),statX-16,statY+4,0,0,0,ColorRed(),ColorGreen(),ColorBlue())
  GetStatColour(0,TeamValue(cyc,2),0)
  Outline(TeamValue(cyc,2),statX-11,statY-14,0,0,0,ColorRed(),ColorGreen(),ColorBlue())
  GetStatColour(0,TeamValue(cyc,4),0)
  Outline(TeamValue(cyc,4),statX+10,statY-14,0,0,0,ColorRed(),ColorGreen(),ColorBlue())
  GetStatColour(0,TeamValue(cyc,5),0)
  Outline(TeamValue(cyc,5),statX+16,statY+4,0,0,0,ColorRed(),ColorGreen(),ColorBlue())
  GetStatColour(0,TeamValue(cyc,3),0)
  Outline(TeamValue(cyc,3),statX,statY+17,0,0,0,ColorRed(),ColorGreen(),ColorBlue())
 EndIf
End Function

;DRAW CHARACTER BOX
Function DrawProfile(char,x,y,style) ;-1=no health, 0=normal, 1=+stats
 ;health meter
 If style=>0
  healthX=x-80 : healthY=y+15
  Color 100,0,0 : Rect healthX,healthY,100,5,1
  Color 200,50,50 : Rect healthX+1,healthY+1,98,3,1
  liner=charHealth(char)
  If charInjured(char)>0 Then liner=0
  If game=0 And screenSource=0 And screenAgenda=0 Then liner=100 
  Color 0,100,0 : Rect healthX,healthY,liner,5,1
  Color 50,200,50 : Rect healthX+1,healthY+1,liner-2,3,1
 EndIf
 ;injury indicator
 shower=1
 If game=0 And screenSource=0 And screenAgenda=0 Then shower=0
 If style=-1 Then shower=0
 If charInjured(char)>0 And shower=1
  DrawImage gInjured,healthX+10,healthY-1
  SetFont font(1)
  OutlineStraight(charInjured(char)+" matches",healthX+22,healthY+1,50,0,0,160,0,0)
 EndIf
 ;portrait
 DrawImage charPhoto(char),x-85,y-8
 ;stat wheel 
 If style<>0
  statX=x+100 : statY=y
  DrawImage gStats,statX,statY
  If game=1 Then DrawImage gMood(charEyes(char)),statX,statY
  SetFont font(0)
  GetStatColour(char,charPower(char),1)
  Outline(charPower(char),statX-16,statY+4,0,0,0,ColorRed(),ColorGreen(),ColorBlue())
  GetStatColour(char,charAccuracy(char),2)
  Outline(charAccuracy(char),statX-11,statY-14,0,0,0,ColorRed(),ColorGreen(),ColorBlue())
  GetStatColour(char,charSpeed(char),4)
  Outline(charSpeed(char),statX+10,statY-14,0,0,0,ColorRed(),ColorGreen(),ColorBlue())
  GetStatColour(char,charStamina(char),5)
  Outline(charStamina(char),statX+16,statY+4,0,0,0,ColorRed(),ColorGreen(),ColorBlue())
  GetStatColour(char,charSkill(char),3)
  Outline(charSkill(char),statX,statY+17,0,0,0,ColorRed(),ColorGreen(),ColorBlue())
 EndIf
End Function

;GET STAT COLOUR
Function GetStatColour(char,stat,id)
 ;standard colours
 Color 250,50,5
 If stat=>60 Then Color 250,130,65
 If stat=>70 Then Color 250,200,70
 If stat=>80 Then Color 250,250,130
 If stat=>90 Then Color 180,250,80
 ;training highlight
 If char>0 And id>0 And game=1 And charSquad(char)=gamTeam
  If charTrainCourse(char)=id Or charTrainCourse(char)=6 Then Color 130,250,250
 EndIf
End Function

;DRAW BALL IDENTIFIER
Function DrawBallID(cyc,x,y)
 ;ball icon
 DrawImage gBall,x-70,y-20
 ;identifier
 SetFont font(1) 
 namer$=cyc
 If matchHumans>0 And cyc=<matchHumans And matchType<>4 Then namer$="P"+cyc
 If matchHumans>0 And cyc=1 And matchType=4 Then namer$="P1"
 If matchType=2 And cyc=3 Then namer$="GK"
 If matchType=>3 And matchType=<4 And cyc=matchPlayers+1 Then namer$="GK"
 If matchHumans=2 And matchType=4 And cyc=matchPlayers+1 Then namer$="P2"
 r=teamR(cyc) : g=teamG(cyc) : b=teamB(cyc)
 If matchType=4 And cyc=<matchPlayers Then r=teamR(1) : g=teamG(1) : b=teamB(1)
 If matchType=4 And cyc>matchPlayers Then r=teamR(2) : g=teamG(2) : b=teamB(2)
 Outline(namer$,x-71,y-21,0,0,0,r,g,b)
End Function

;STANDARD LOADING DISPLAY
Function Loader(scriptA$,scriptB$)
 If screen>0 
  Cls
  TileImage gTile
 EndIf
 DrawImage gLogo(1),rX#(400),rY#(260)
 SetFont font(1)
 If screen=50 And matchSubstitute=1 Then scriptB$="Making Substitutions"
 DrawOption(-1,rX#(400),rY#(550),scriptA$,scriptB$)
 Flip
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
   LoadPhotos()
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
 If game=0 Then namer$="Exhibition - "+temp+".bmp"
 If game=1 Then namer$=charName$(gamChar)+" ("+mapName$(gamTarget)+")"+" - "+temp+".bmp"
 SaveImage(screenshot,"Photo Album/"+namer$)
End Function