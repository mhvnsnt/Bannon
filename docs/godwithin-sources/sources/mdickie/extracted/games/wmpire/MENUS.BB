;--------------------- WRESTLING EMPIRE MENU SCREENS -----------------------------

;LOAD PHOTOS
Function LoadPhotos()
 For loader=1 To no_chars
  charPhoto(loader)=LoadImage("data/portraits/photo"+loader+".bmp")
  MaskImage charPhoto(loader),25,5,5 
 Next 
End Function

;RESTORE OPTIONS
Function RestoreOptions()
 filein=ReadFile("data/config.dat")
  optDiff=ReadInt(filein)
  optHealth=ReadInt(filein)
  optSpeed=ReadInt(filein)
  optRef=ReadInt(filein)
  optManagers=ReadInt(filein)
  optInters=ReadInt(filein)
  optHideElim=ReadInt(filein)
  optTagControl=ReadInt(filein)
  optRes=ReadInt(filein)
  optLimbs=ReadInt(filein)
  optBlood=ReadInt(filein)
  optFX=ReadInt(filein)
  optShadows=ReadInt(filein)
  optMeters=ReadInt(filein)
  optSubtitles=ReadInt(filein)
  optVideo=ReadInt(filein)
  optCrowd=ReadInt(filein)
  optDetail=ReadInt(filein)
  optMoveSet=ReadInt(filein)
  optCrowdMove=ReadInt(filein)
 CloseFile(filein)
End Function

;SAVE OPTIONS
Function SaveOptions()
 fileout=WriteFile("data/config.dat")
  WriteInt fileout,optDiff
  WriteInt fileout,optHealth
  WriteInt fileout,optSpeed
  WriteInt fileout,optRef
  WriteInt fileout,optManagers
  WriteInt fileout,optInters
  WriteInt fileout,optHideElim
  WriteInt fileout,optTagControl
  WriteInt fileout,optRes
  WriteInt fileout,optLimbs
  WriteInt fileout,optBlood
  WriteInt fileout,optFX
  WriteInt fileout,optShadows
  WriteInt fileout,optMeters
  WriteInt fileout,optSubtitles
  WriteInt fileout,optVideo
  WriteInt fileout,optCrowd
  WriteInt fileout,optDetail
  WriteInt fileout,optMoveSet
  WriteInt fileout,optCrowdMove
 CloseFile(fileout)
End Function

;RESTORE CONTROLS
Function RestoreControls()
 filein=ReadFile("data/controls.dat")
  keyRun=ReadInt(filein)
  keyPick=ReadInt(filein)
  keySwitch=ReadInt(filein)
  keyAttack=ReadInt(filein)
  keyGrab=ReadInt(filein)
  keyTaunt=ReadInt(filein)
  optArcade=ReadInt(filein)
  buttRun=ReadInt(filein)
  buttPick=ReadInt(filein)
  buttSwitch=ReadInt(filein)
  buttAttack=ReadInt(filein)
  buttGrab=ReadInt(filein)
  buttTaunt=ReadInt(filein)
 CloseFile(filein)
End Function

;SAVE CONTROLS
Function SaveControls()
 fileout=WriteFile("data/controls.dat")
  WriteInt fileout,keyRun
  WriteInt fileout,keyPick
  WriteInt fileout,keySwitch
  WriteInt fileout,keyAttack
  WriteInt fileout,keyGrab
  WriteInt fileout,keyTaunt
  WriteInt fileout,optArcade
  WriteInt fileout,buttRun
  WriteInt fileout,buttPick
  WriteInt fileout,buttSwitch
  WriteInt fileout,buttAttack
  WriteInt fileout,buttGrab
  WriteInt fileout,buttTaunt
 CloseFile(fileout)
End Function

;SAVE FEDERATIONS
Function SaveFeds()
 fileout=WriteFile("data/feds.dat")
  WriteInt fileout,no_chars
  For cyc=1 To 9
   WriteString fileout,fedName$(cyc)
   WriteString fileout,fedShort$(cyc)
   WriteInt fileout,fedPop(cyc)
   WriteInt fileout,fedRep(cyc)
   WriteInt fileout,fedBank(cyc)
   WriteInt fileout,fedSize(cyc)
   For count=1 To 55
    WriteInt fileout,fedRoster(cyc,count)
   Next 
   WriteInt fileout,fedBooker(cyc)
   WriteInt fileout,fedChampWorld(cyc)
   WriteInt fileout,fedChampInter(cyc)
   WriteInt fileout,fedChampTag1(cyc)
   WriteInt fileout,fedChampTag2(cyc)
   WriteInt fileout,fedUnlocked(cyc)
  Next
 CloseFile(fileout)
End Function

;LOAD FEDERATIONS
Function LoadFeds()
 If screen=4 Then filein=ReadFile("data/backup/feds.dat")
 If screen<>4 Then filein=ReadFile("data/feds.dat")
  no_chars=ReadInt(filein)
  For cyc=1 To 9
   fedName$(cyc)=ReadString(filein)
   fedShort$(cyc)=ReadString(filein)
   fedPop(cyc)=ReadInt(filein)
   fedRep(cyc)=ReadInt(filein)
   fedBank(cyc)=ReadInt(filein)
   fedSize(cyc)=ReadInt(filein)
   For count=1 To 55
    fedRoster(cyc,count)=ReadInt(filein)
   Next 
   fedBooker(cyc)=ReadInt(filein)
   fedChampWorld(cyc)=ReadInt(filein)
   fedChampInter(cyc)=ReadInt(filein)
   fedChampTag1(cyc)=ReadInt(filein)
   fedChampTag2(cyc)=ReadInt(filein)
   If screen=4 Then void=ReadInt(filein) ;don't reset fed locks!
   If screen<>4 Then fedUnlocked(cyc)=ReadInt(filein) ;only at beginning of game
   ;store old values
   fedOldPop(cyc)=fedPop(cyc) 
   fedOldRep(cyc)=fedRep(cyc)
  Next
 CloseFile(filein)
End Function

;RESTORE PROGRESS
Function RestoreProgress()
 filein=ReadFile("data/progress.dat")
  ;career progress
  For cyc=1 To 3
   gamChar(cyc)=ReadInt(filein)
   gamRole(cyc)=ReadInt(filein)
   gamBank(cyc)=ReadInt(filein)
   gamSalary(cyc)=ReadInt(filein)
   gamContract(cyc)=ReadInt(filein)
   gamClauseImage(cyc)=ReadInt(filein)
   gamClauseHealth(cyc)=ReadInt(filein)
   gamClauseTrain(cyc)=ReadInt(filein)
   gamClausePerform(cyc)=ReadInt(filein)
   gamGym(cyc)=ReadInt(filein)
   gamTraining(cyc)=ReadInt(filein)
   gamWeek(cyc)=ReadInt(filein)
   gamMonth(cyc)=ReadInt(filein)
   gamYear(cyc)=ReadInt(filein)
   For count=1 To 48
    gamSchedule(cyc,count)=ReadInt(filein)
    gamOpponent(cyc,count)=ReadInt(filein)
    gamMatch(cyc,count)=ReadInt(filein)
    gamAngle(cyc,count)=ReadInt(filein)
    gamResult(cyc,count)=ReadInt(filein)
   Next
   gamNewContract(cyc)=ReadInt(filein)
   gamMatches(cyc)=ReadInt(filein)
   gamWins(cyc)=ReadInt(filein)
   For count=1 To 7
    gamExperience(cyc,count)=ReadInt(filein)
    gamReigns(cyc,count)=ReadInt(filein)
   Next
  Next
  ;hall of fame
  For count=1 To 10
   hiChar(count)=ReadInt(filein)
   hiSuccess(count)=ReadInt(filein)
   hiExperience(count)=ReadInt(filein)
   hiWealth(count)=ReadInt(filein)
   hiDignity(count)=ReadInt(filein)
   hiTotal(count)=ReadInt(filein)
  Next
  ;additional
  For count=1 To 3
   gamVariable(count)=ReadInt(filein)
  Next
  fedLeader=ReadInt(filein)
  ;promos unlocked
  For count=1 To no_promos
   promoLocked(count)=ReadInt(filein)
  Next
 CloseFile(filein)
End Function

;SAVE PROGRESS
Function SaveProgress()
 fileout=WriteFile("data/progress.dat")
  ;career progress
  For cyc=1 To 3
   WriteInt fileout,gamChar(cyc)
   WriteInt fileout,gamRole(cyc)
   WriteInt fileout,gamBank(cyc)
   WriteInt fileout,gamSalary(cyc)
   WriteInt fileout,gamContract(cyc)
   WriteInt fileout,gamClauseImage(cyc)
   WriteInt fileout,gamClauseHealth(cyc)
   WriteInt fileout,gamClauseTrain(cyc)
   WriteInt fileout,gamClausePerform(cyc)
   WriteInt fileout,gamGym(cyc)
   WriteInt fileout,gamTraining(cyc)
   WriteInt fileout,gamWeek(cyc)
   WriteInt fileout,gamMonth(cyc)
   WriteInt fileout,gamYear(cyc)
   For count=1 To 48
    WriteInt fileout,gamSchedule(cyc,count)
    WriteInt fileout,gamOpponent(cyc,count)
    WriteInt fileout,gamMatch(cyc,count)
    WriteInt fileout,gamAngle(cyc,count)
    WriteInt fileout,gamResult(cyc,count)
   Next
   WriteInt fileout,gamNewContract(cyc)
   WriteInt fileout,gamMatches(cyc)
   WriteInt fileout,gamWins(cyc)
   For count=1 To 7
    WriteInt fileout,gamExperience(cyc,count)
    WriteInt fileout,gamReigns(cyc,count)
   Next
  Next
  ;hall of fame
  For count=1 To 10
   WriteInt fileout,hiChar(count)
   WriteInt fileout,hiSuccess(count)
   WriteInt fileout,hiExperience(count)
   WriteInt fileout,hiWealth(count)
   WriteInt fileout,hiDignity(count)
   WriteInt fileout,hiTotal(count)
  Next
  ;additional
  For count=1 To 3
   WriteInt fileout,gamVariable(count)
  Next 
  WriteInt fileout,fedLeader
  ;promos unlocked
  For count=1 To no_promos
   WriteInt fileout,promoLocked(count)
  Next
 CloseFile(fileout)
End Function

;RESTORE HALL OF FAME NAMES
Function RestoreLegends()
 filein=ReadFile("data/legends.dat")
  For count=1 To 10
   hiName$(count)=ReadString(filein)
   If hiName$(count)="" Then hiName$(count)=charName$(hiChar(count))
  Next
 CloseFile(filein)
End Function

;SAVE HALL OF FAME NAMES
Function SaveLegends()
 fileout=WriteFile("data/legends.dat")
  For count=1 To 10
   WriteString fileout,hiName$(count)
  Next
 CloseFile(fileout)
End Function

;////////////////////// 1. TITLES /////////////////////////////
Function Titles()
;apply arcade option
If optArcade=0 Then keyEscape=1 : keyProceed=28
If optArcade=1 Then keyEscape=3 : keyProceed=2
ChannelVolume chSong,1
;FPS
grate=30
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
keytim=10 : go=0 : gotim=0 : foc=1 : oldfoc=foc : pitcher=44100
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
	 If KeyDown(keyEscape) And gotim>30 Then go=-1
	 If KeyDown(keyProceed) Or JoyDown(1) Or MouseDown(1) Then go=1
	EndIf
	
	If keytim=0
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=6 ;: PlaySound sMenuSelect
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=6 ;: PlaySound sMenuSelect
	 ;reset!
	 If KeyDown(29) And KeyDown(19)
	  keytim=10 : PlaySound sTrash
	  completed=0
	  SaveProgress()
	 EndIf
	EndIf
	If foc>6 Then foc=1
	If foc<1 Then foc=6
	If KeyDown(203) Or JoyXDir()=-1 Then pitcher=pitcher-50
	If KeyDown(205) Or JoyXDir()=1 Then pitcher=pitcher+50
	ChannelPitch chSong,pitcher
	
UpdateWorld
Next
RenderWorld tween#

;DISPLAY
TileImage gTile
DrawImage gLogo1,400,200
DrawImage gMDickie2,100,560
DrawImage gMDickie2,700,560
;TEXT
SetFont font1
y=360
DrawBox(1,400,y,1,0)
DrawOption(1,400,y,"CAREER","",0)
DrawBox(2,400,y+35,1,0)
DrawOption(2,400,y+35,"EXHIBITION","",0)
DrawBox(3,400,y+70,1,0)
DrawOption(3,400,y+70,"EDITOR","",0)
DrawBox(4,400,y+105,1,0)
DrawOption(4,400,y+105,"OPTIONS","",0)
DrawBox(5,400,y+140,1,0)
DrawOption(5,400,y+140,"CREDITS","",0)
DrawBox(6,400,y+180,1,0)
DrawOption(6,400,y+180,"QUIT","",0)
;inst
SetFont font1
Outline("UP/DOWN=Select option, ENTER=Proceed, ESC=Quit",400,580,0,0,0,85,85,85)
;version
Outline("Version 1.85",590,290,0,0,30,10,20,40)
;cursor
If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect 
DrawImage gCursor,MouseX()+10,MouseY()+9

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()

Wend
If go=1 And foc=6 Then go=-1
If go=-1 Then screen=15 : PlaySound sMenuBack
If go=1
 PlaySound sMenuGo
 If foc=1 Then game=1 : screen=16
 If foc=2 Then game=0 : screen=13 : destScreen=9
 If foc=3 Then game=0 : screen=13 : destScreen=7
 If foc=4 Then screen=4
 If foc=5 Then screen=8
EndIf
End Function

;////////////////////// 8. CREDITS /////////////////////////////
Function Credits()
;FPS
period=1000/FPS
time=MilliSecs()-period
PlaySound sCrowd(2)
;MAIN LOOP
keytim=0 : go=0 : gotim=0 : keytim=10 : scroll#=0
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
	;scroller
	If gotim>50
	 scroll#=scroll#-1
	 If KeyDown(200) Or JoyY()=-1 Then scroll#=scroll#-4.5
	 If KeyDown(208) Or JoyY()=1 Then scroll#=scroll#+5
	 If scroll#<-1850 Then scroll#=565
	 If scroll#>565 Then scroll#=-1850
	EndIf
	;If gotim=60 Then PlaySound sIntro
	If KeyDown(57) And keytim=0 Then PlaySound sIntro : keytim=10
	
UpdateWorld
Next
RenderWorld tween#

;DISPLAY
TileImage gTile
DrawImage gLogo1,400,200+scroll#
;DrawImage gMDickie2,100,560
;DrawImage gMDickie2,700,560
;TEXT
SetFont font1
Outline("© Mat Dickie 2003-2004",400,325+scroll#,30,30,40,160,150,140)
SetFont font2
Outline("GAME DESIGN",400,400+scroll#,100,50,0,255,255,100)
Outline("Mat Dickie",400,425+scroll#,60,60,60,250,250,250)
Outline("PROGRAMMING",400,475+scroll#,100,50,0,255,220,0)
Outline("Mat Dickie",400,500+scroll#,60,60,60,250,250,250)
Outline("2D GRAPHICS",400,550+scroll#,100,50,0,255,190,0)
Outline("Mat Dickie",400,575+scroll#,60,60,60,250,250,250)
Outline("3D MODELING",400,625+scroll#,100,50,0,255,165,0)
Outline("Mat Dickie",400,650+scroll#,60,60,60,250,250,250)
Outline("ANIMATION",400,700+scroll#,100,50,0,255,140,0)
Outline("Mat Dickie",400,725+scroll#,60,60,60,250,250,250)
Outline("TEXTURING",400,775+scroll#,100,50,0,255,115,0)
Outline("Mat Dickie",400,800+scroll#,60,60,60,250,250,250)
Outline("SOUND FX",400,850+scroll#,100,50,0,255,90,0)
Outline("Mat Dickie",400,875+scroll#,60,60,60,250,250,250)
Outline("MUSIC",400,925+scroll#,100,40,0,220,65,0)
Outline("Mat Dickie",400,950+scroll#,60,60,60,250,250,250)
Outline("SCRIPT WRITING",400,1000+scroll#,100,20,0,200,40,0)
Outline("Mat Dickie",400,1025+scroll#,60,60,60,250,250,250)
Outline("PUBLISHING",400,1075+scroll#,90,0,0,180,0,0)
Outline("Mat Dickie",400,1100+scroll#,60,60,60,250,250,250)
Outline("SPECIAL THANKS",400,1150+scroll#,60,0,0,150,0,0)
SetFont font1
Outline("To everybody that bought the original series.",400,1170+scroll#,60,60,60,250,250,250)
Outline("You don't just 'buy' one of my games - you fund every",400,1185+scroll#,60,60,60,250,250,250)
Outline("project that comes after it. This game couldn't have",400,1200+scroll#,60,60,60,250,250,250)
Outline("been made without your financial support. Thanks",400,1215+scroll#,60,60,60,250,250,250)
Outline("for having the integrity to appreciate that...",400,1230+scroll#,60,60,60,250,250,250)
SetFont font2
Outline("ALSO AVAILABLE...",400,1315+scroll#,60,60,100,180,180,210)
DrawImage gGameA,400,1410+scroll#
Outline("Federation Booker",400,1490+scroll#,60,60,60,250,250,250)
SetFont font1
Outline("The original 2D booking simulator...",400,1505+scroll#,50,40,40,155,150,150)
SetFont font2
DrawImage gGameB,400,1595+scroll#
Outline("The MDickie Show",400,1675+scroll#,60,60,60,250,250,250)
SetFont font1
Outline("The chat show where guests are ENCOURAGED to fight!",400,1690+scroll#,50,40,40,155,150,150)
SetFont font2
Outline("WEBSITE",400,1740+scroll#,60,60,100,180,180,210)
Outline("http://www.MDickie.com",400,1765+scroll#,60,60,60,250,250,250)
SetFont font1
Outline("Your #1 source for news, previews, secrets, and mods...",400,1780+scroll#,50,40,40,155,150,150)
SetFont font2
Outline("CONTACT",400,1820+scroll#,60,60,100,180,180,210)
Outline("MDickie@lineone.net",400,1845+scroll#,60,60,60,250,250,250)

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()

Wend
oldScreen=screen
PlaySound sMenuGo
screen=1
End Function

;////////////////////// 15. OUTRO /////////////////////////////
Function Outro()
Loader("Please Wait","Preparing to leave...")
ChannelVolume chSong,0.3
gWarning=LoadImage("gfx\warning.jpg")
SaveChars()
SaveFeds()
SaveProgress()
SaveLegends()
;FPS
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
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
	 If KeyDown(keyEscape) Or KeyDown(keyProceed) Or KeyDown(2) Or KeyDown(3) Or JoyDown(1) Or MouseDown(1) Then go=1
	EndIf
	If gotim>300 Then go=1
	
UpdateWorld
Next
RenderWorld tween#

;DISPLAY
TileImage gTile
DrawImage gWarning,400,230
;text
SetFont font3
Outline("All of the wrestlers in the Wrestling MPire",400,455,60,60,70,220,220,225)
Outline("are highly trained 3D models...",400,485,60,60,70,220,220,225)
Outline("DO NOT ATTEMPT TO IMITATE THEIR ACTIONS!",400,520,60,0,0,200,0,0)
SetFont font1
Outline("(Unless you're a highly trained 3D human?)",400,545,30,0,0,100,50,50)

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()

Wend
screen=0
End Function

;////////////////////// 4. OPTIONS /////////////////////////////
Function Options()
;FPS
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
resetter=0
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
	  If foc<9 And MouseDown(1)=0 Then foc=13 : keytim=10 
	  If (foc=9 Or foc=10 Or foc=11 Or foc=13) And keytim=0 Then go=1
	  ;reset!
	  If foc=12 And keytim=0 And resetter=0 Then resetter=1 : keytim=10
	  If foc=12 And keytim=0 And resetter=1
	   keytim=20 : PlaySound sTrash
	   Loader("Please Wait","Restoring original world...")
	   LoadFeds()
	   LoadChars()
	   PlaySound sMenuGo : resetter=0
	  EndIf
	 EndIf
	EndIf
	
	If keytim=0
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=6 ;: PlaySound sMenuSelect
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=6 ;: PlaySound sMenuSelect
	 If foc>13 Then foc=1
	 If foc<1 Then foc=13
	 If KeyDown(203) Or JoyXDir()=-1 Or MouseDown(2)
	  keytim=6 : PlaySound sMenuBrowse
	  If foc=1 Then optDiff=optDiff-1
	  If foc=2 Then optHealth=optHealth-1
	  If foc=3 Then optSpeed=optSpeed-1
	  If foc=4 Then optRef=optRef-1
	  If foc=5 Then optManagers=optManagers-1
	  If foc=6 Then optInters=optInters-1
	  If foc=7 Then optHideElim=optHideElim-1
	  If foc=8 Then optTagControl=optTagControl-1
	 EndIf
	 If KeyDown(205) Or JoyXDir()=1 Or MouseDown(1)
	  keytim=6 : PlaySound sMenuBrowse
	  If foc=1 Then optDiff=optDiff+1
	  If foc=2 Then optHealth=optHealth+1
	  If foc=3 Then optSpeed=optSpeed+1
	  If foc=4 Then optRef=optRef+1
	  If foc=5 Then optManagers=optManagers+1
	  If foc=6 Then optInters=optInters+1
	  If foc=7 Then optHideElim=optHideElim+1
	  If foc=8 Then optTagControl=optTagControl+1
	 EndIf
	EndIf
	;limits
	If optDiff<0 Then optDiff=0 
	If optDiff>5 Then optDiff=5
	If optHealth<0 Then optHealth=0
	If optHealth>2 Then optHealth=2
	If optSpeed<0 Then optSpeed=0
	If optSpeed>4 Then optSpeed=4 
	If optRef<0 Then optRef=1
	If optRef>1 Then optRef=0
	If optManagers<0 Then optManagers=1
	If optManagers>1 Then optManagers=0 
	If optInters<0 Then optInters=0
	If optInters>6 Then optInters=6
	If optHideElim<0 Then optHideElim=1
	If optHideElim>1 Then optHideElim=0 
	If optTagControl<0 Then optTagControl=2
	If optTagControl>2 Then optTagControl=0
	If foc<>12 Or keytim>100 Then resetter=0
	
UpdateWorld
Next
RenderWorld tween#

;DISPLAY
TileImage gTile
DrawImage gLogo2,400,75
;TEXT
SetFont font1
x=310 : y=150
DrawBox(1,x,y,1,185)
DrawOption(1,x,y,"CPU Level",textDiff$(optDiff),185)
DrawBox(2,x,y+30,1,185)
If optHealth=0 Then DrawOption(2,x,y+30,"Match Length","Short",185)
If optHealth=1 Then DrawOption(2,x,y+30,"Match Length","Normal",185)
If optHealth=2 Then DrawOption(2,x,y+30,"Match Length","Long",185)
DrawBox(3,x,y+60,1,185)
If optSpeed=0 Then DrawOption(3,x,y+60,"Game Speed","Slow Motion",185)
If optSpeed=1 Then DrawOption(3,x,y+60,"Game Speed","Normal",185)
If optSpeed=2 Then DrawOption(3,x,y+60,"Game Speed","Spritely",185)
If optSpeed=3 Then DrawOption(3,x,y+60,"Game Speed","Fast",185)
If optSpeed=4 Then DrawOption(3,x,y+60,"Game Speed","Turbo!",185)
DrawBox(4,x,y+95,1,185)
If optRef=0 Then DrawOption(4,x,y+95,"Referees","Automated",185)
If optRef=1 Then DrawOption(4,x,y+95,"Referees","Present",185)
DrawBox(5,x,y+125,1,185)
DrawOption(5,x,y+125,"Managers",textOnOff$(optManagers),185)
DrawBox(6,x,y+155,1,185)
If optInters>1 Then DrawOption(6,x,y+155,"Interferences","Always possibility of "+(optInters-1),185)
If optInters=1 Then DrawOption(6,x,y+155,"Interferences","Only in small matches",185)
If optInters=0 Then DrawOption(6,x,y+155,"Interferences","None",185)
DrawBox(7,x,y+190,1,185)
If optHideElim=0 Then DrawOption(7,x,y+190,"Eliminated Wrestlers","Stay",185)
If optHideElim=1 Then DrawOption(7,x,y+190,"Eliminated Wrestlers","Remove",185)
DrawBox(8,x,y+220,1,185)
If optTagControl=0 Then DrawOption(8,x,y+220,"Tag Control","Always Specific Wrestler",185)
If optTagControl=1 Then DrawOption(8,x,y+220,"Tag Control","Always Whole Team",185)
If optTagControl=2 Then DrawOption(8,x,y+220,"Tag Control","Only Specific In Career",185)
DrawBox(9,400,y+260,1,0)
DrawOption(9,400,y+260,"DISPLAY OPTIONS","",0)
DrawBox(10,400,y+295,1,0)
DrawOption(10,400,y+295,"REDEFINE KEYS","",0)
DrawBox(11,400,y+325,1,0)
DrawOption(11,400,y+325,"REDEFINE GAMEPAD","",0)
DrawBox(12,400,y+355,1,0)
If resetter=0 Then DrawOption(12,400,y+355,"RESET GAME WORLD","",0)
If resetter=1 Then DrawOption(12,400,y+355,"ARE YOU SURE?!","",0)
DrawBox(13,400,y+390,1,0)
DrawOption(13,400,y+390,"SAVE & EXIT","",0)
;inst
SetFont font1
Outline("UP/DOWN=Select option, LEFT/RIGHT=Change value, ENTER=Proceed, ESC=Exit",400,580,0,0,0,85,85,85)
;cursor
If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect 
DrawImage gCursor,MouseX()+10,MouseY()+9

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()

Wend
If go=-1 Then screen=1 : PlaySound sMenuBack
If go=1
 PlaySound sMenuGo
 If foc=9 Then screen=12
 If foc=10 Then screen=5
 If foc=11 Then screen=14
 If foc=13 ;save and exit
  SaveOptions()
  screen=1
 EndIf
EndIf
End Function

;////////////////////// 12. DISPLAY OPTIONS /////////////////////////////
Function GfxOptions()
;FPS
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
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
	  If foc<13 And MouseDown(1)=0 Then foc=13 : keytim=10 
	  If foc=13 And keytim=0 Then go=1
	 EndIf
	EndIf
	
	If keytim=0
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=6 ;: PlaySound sMenuSelect
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=6 ;: PlaySound sMenuSelect
	 If foc>13 Then foc=1
	 If foc<1 Then foc=13
	 If KeyDown(203) Or JoyXDir()=-1 Or MouseDown(2)
	  keytim=6 : PlaySound sMenuBrowse
	  If foc=1 Then optRes=optRes-1
	  If foc=2 Then optLimbs=optLimbs-1
	  If foc=3 Then optBlood=optBlood-1
	  If foc=4 Then optFX=optFX-1
	  If foc=5 Then optShadows=optShadows-1
	  If foc=6 Then optMeters=optMeters-1
	  If foc=7 Then optSubtitles=optSubtitles-1
	  If foc=8 Then optVideo=optVideo-1
	  If foc=9 Then optCrowdMove=optCrowdMove-1
	  If foc=10 Then optCrowd=optCrowd-1
	  If foc=11 Then optDetail=optDetail-1
	  If foc=12 Then optMoveSet=optMoveSet-1 
	 EndIf
	 If KeyDown(205) Or JoyXDir()=1 Or MouseDown(1)
	  keytim=6 : PlaySound sMenuBrowse
	  If foc=1 Then optRes=optRes+1
	  If foc=2 Then optLimbs=optLimbs+1
	  If foc=3 Then optBlood=optBlood+1
	  If foc=4 Then optFX=optFX+1
	  If foc=5 Then optShadows=optShadows+1
	  If foc=6 Then optMeters=optMeters+1
	  If foc=7 Then optSubtitles=optSubtitles+1
	  If foc=8 Then optVideo=optVideo+1
	  If foc=9 Then optCrowdMove=optCrowdMove+1
	  If foc=10 Then optCrowd=optCrowd+1
	  If foc=11 Then optDetail=optDetail+1
	  If foc=12 Then optMoveSet=optMoveSet+1 
	 EndIf
	EndIf
	;limits
    If optRes<0 Then optRes=0
	If optRes>4 Then optRes=4
	If optLimbs<0 Then optLimbs=0
	If optLimbs>2 Then optLimbs=2 
	If optBlood<0 Then optBlood=1
	If optBlood>1 Then optBlood=0
	If optFX<0 Then optFX=0
	If optFX>2 Then optFX=2 
	If optShadows<0 Then optShadows=1
	If optShadows>1 Then optShadows=0
	If optMeters<0 Then optMeters=1
	If optMeters>1 Then optMeters=0
	If optSubtitles<0 Then optSubtitles=1
	If optSubtitles>1 Then optSubtitles=0
	If optVideo<0 Then optVideo=0
	If optVideo>2 Then optVideo=2
	If optCrowdMove<0 Then optCrowdMove=1
	If optCrowdMove>1 Then optCrowdMove=0 
	If optCrowd<0 Then optCrowd=0
	If optCrowd>3 Then optCrowd=3
	If optDetail<0 Then optDetail=0
	If optDetail>2 Then optDetail=2
	If optMoveSet<0 Then optMoveSet=1
	If optMoveSet>1 Then optMoveSet=0 
	
UpdateWorld
Next
RenderWorld tween#

;DISPLAY
TileImage gTile
DrawImage gLogo2,400,75
;TEXT
SetFont font1
x=310 : y=150
DrawBox(1,x,y,1,185)
If optRes=0 Then DrawOption(1,x,y,"Resolution","320 x 240",185)
If optRes=1 Then DrawOption(1,x,y,"Resolution","640 x 480",185)
If optRes=2 Then DrawOption(1,x,y,"Resolution","800 x 600 (Default)",185)
If optRes=3 Then DrawOption(1,x,y,"Resolution","1024 x 768",185)
If optRes=4 Then DrawOption(1,x,y,"Resolution","1280 x 1024",185)
DrawBox(2,x,y+35,1,185)
If optLimbs=0 Then DrawOption(2,x,y+35,"Limb Loss","Impossible",185)
If optLimbs=1 Then DrawOption(2,x,y+35,"Limb Loss","Realistic",185)
If optLimbs=2 Then DrawOption(2,x,y+35,"Limb Loss","Ridiculous!",185)
DrawBox(3,x,y+65,1,185)
DrawOption(3,x,y+65,"Gore",textOnOff$(optBlood),185)
DrawBox(4,x,y+95,1,185)
If optFX=0 Then DrawOption(4,x,y+95,"Particle FX","None",185)
If optFX=1 Then DrawOption(4,x,y+95,"Particle FX","Spurts Only",185)
If optFX=2 Then DrawOption(4,x,y+95,"Particle FX","Spurts & Pools",185)
DrawBox(5,x,y+125,1,185)
DrawOption(5,x,y+125,"Shadows",textOnOff$(optShadows),185)
DrawBox(6,x,y+160,1,185)
DrawOption(6,x,y+160,"Health Meters",textOnOff$(optMeters),185)
DrawBox(7,x,y+195,1,185)
If optSubtitles=0 Then DrawOption(7,x,y+195,"Subtitles","Normal",185)
If optSubtitles=1 Then DrawOption(7,x,y+195,"Subtitles","Cinematic",185)
DrawBox(8,x,y+230,1,185)
If optVideo=0 Then DrawOption(8,x,y+230,"Video Displays","None",185)
If optVideo=1 Then DrawOption(8,x,y+230,"Video Displays","Big Screen Only",185)
If optVideo=2 Then DrawOption(8,x,y+230,"Video Displays","Screen & Monitor's",185)
DrawBox(9,x,y+260,1,185)
If optCrowdMove=0 Then DrawOption(9,x,y+260,"Crowd Display","Static",185)
If optCrowdMove=1 Then DrawOption(9,x,y+260,"Crowd Display","Animated",185)
DrawBox(10,x,y+290,1,185)
If optCrowd=0 Then DrawOption(10,x,y+290,"Crowd Detail","None",185)
If optCrowd=1 Then DrawOption(10,x,y+290,"Crowd Detail","Low",185)
If optCrowd=2 Then DrawOption(10,x,y+290,"Crowd Detail","Average",185)
If optCrowd=3 Then DrawOption(10,x,y+290,"Crowd Detail","Full",185)
DrawBox(11,x,y+320,1,185)
If optDetail=0 Then DrawOption(11,x,y+320,"General Detail","Minimal",185)
If optDetail=1 Then DrawOption(11,x,y+320,"General Detail","Average",185)
If optDetail=2 Then DrawOption(11,x,y+320,"General Detail","Maximum",185)
DrawBox(12,x,y+355,1,185)
If optMoveSet=0 Then DrawOption(12,x,y+355,"Move Selection","Full",185)
If optMoveSet=1 Then DrawOption(12,x,y+355,"Move Selection","Reduced",185)
DrawBox(13,400,y+390,1,0)
DrawOption(13,400,y+390,"SAVE & EXIT","",0)
;inst
SetFont font1
Outline("UP/DOWN=Select option, LEFT/RIGHT=Change value, ENTER=Proceed, ESC=Exit",400,580,0,0,0,85,85,85)
;cursor
If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect 
DrawImage gCursor,MouseX()+10,MouseY()+9

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()

Wend
If go=-1 Then screen=4 : PlaySound sMenuBack
If go=1
 PlaySound sMenuGo
 If foc=13 ;save and exit
  SaveOptions()
  screen=4
 EndIf
EndIf
End Function

;////////////////////// 5. REDEFINE KEYS /////////////////////////////
Function RedefineKeys()
;FPS
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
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
	  If foc=9 And keytim=0 Then go=1 
	 EndIf
	EndIf
	
	If keytim=0
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=6 ;: PlaySound sMenuSelect
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=6 ;: PlaySound sMenuSelect
	 If foc>9 Then foc=1
	 If foc<1 Then foc=9
	 If KeyDown(keyProceed) Or JoyDown(1) Or MouseDown(1)
	  If gotim>20 And foc=<6
	   keytim=10
	   TileImage gTile
	   DrawImage gLogo2,400,90
	   SetFont font3
       Outline("Press new key...",400,250,150,0,0,200,200,200)
       Flip
	   If foc=1 Then keyRun=AssignKey() ;run key
	   If foc=2 Then keyPick=AssignKey() ;pick key
	   If foc=3 Then keySwitch=AssignKey() ;switch key
	   If foc=4 Then keyAttack=AssignKey() ;attack key
	   If foc=5 Then keyGrab=AssignKey() ;grab key
	   If foc=6 Then keyTaunt=AssignKey() ;taunt key	   
	  EndIf
	  ;restore defaults
	  If foc=8
	   keytim=10 : PlaySound sTrash
	   keyRun=44 : keyPick=45 : keySwitch=29
	   keyAttack=30 : keyGrab=31 : keyTaunt=57
	  EndIf
	 EndIf
	 ;arcade board?
	 If foc=7
	  If KeyDown(203) Or JoyXDir()=-1 Then optArcade=optArcade-1 : keytim=6 : PlaySound sMenuSelect
	  If KeyDown(205) Or JoyXDir()=1 Then optArcade=optArcade+1 : keytim=6 : PlaySound sMenuSelect
	  If optArcade<0 Then optArcade=1
	  If optArcade>1 Then optArcade=0
	 EndIf
	EndIf ;if keytim=0
	
UpdateWorld
Next
RenderWorld tween#

;DISPLAY
TileImage gTile
DrawImage gLogo2,400,75
;TEXT
SetFont font1
x=310 : y=160
DrawBox(1,x,y,1,185)
DrawOption(1,x,y,"Run",Key$(keyRun),185)
DrawBox(2,x,y+30,1,185)
DrawOption(2,x,y+30,"Pick Up",Key$(keyPick),185)
DrawBox(3,x,y+60,1,185)
DrawOption(3,x,y+60,"Focus Switch",Key$(keySwitch),185)
DrawBox(4,x,y+95,1,185)
DrawOption(4,x,y+95,"Attack",Key$(keyAttack),185)
DrawBox(5,x,y+125,1,185)
DrawOption(5,x,y+125,"Grapple",Key$(keyGrab),185)
DrawBox(6,x,y+155,1,185)
DrawOption(6,x,y+155,"Taunt/Pin",Key$(keyTaunt),185)
DrawBox(7,x,y+190,1,185)
If optArcade=0 Then DrawOption(7,x,y+190,"Control Board","Standard",185)
If optArcade=1 Then DrawOption(7,x,y+190,"Control Board","Arcade Machine",185)
DrawBox(8,400,y+225,1,0)
DrawOption(8,400,y+225,"RESTORE DEFAULTS","",0)
DrawBox(9,400,y+260,1,0)
DrawOption(9,400,y+260,"SAVE & EXIT","",0)
;inst
SetFont font1
Outline("UP/DOWN=Select action, ENTER=Change command, ESC=Exit",400,580,0,0,0,85,85,85)
;cursor
If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect 
DrawImage gCursor,MouseX()+10,MouseY()+9

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()

Wend
If go=-1 Then PlaySound sMenuBack
If go=1 Then PlaySound sMenuGo : SaveControls()
screen=4
End Function

;ASSIGN KEY FUNCTION
Function AssignKey()
 value=0
 While value=0
  For ky=0 To 255
   If KeyDown(ky)=1 And ky<>0 And ky<>28 And ky<>1 Then value=ky : PlaySound sMenuSelect
  Next
 Wend
 Return value
End Function

;////////////////////// 14. REDEFINE BUTTONS /////////////////////////////
Function RedefinePad()
;FPS
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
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
	  If foc=8 And keytim=0 Then go=1 
	 EndIf
	EndIf
	
	If keytim=0
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=6 ;: PlaySound sMenuSelect
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=6 ;: PlaySound sMenuSelect
	 If foc>8 Then foc=1
	 If foc<1 Then foc=8
	 If KeyDown(keyProceed) Or MouseDown(1)
	  If gotim>20 And foc=<6
	   keytim=10
	   TileImage gTile
	   DrawImage gLogo2,400,90
	   SetFont font3
       Outline("Press new button...",400,250,150,0,0,200,200,200)
       SetFont font1
       Color 255,0,0
       Text 400,350,"If your gamepad has run out of buttons you can",1,1
       Text 400,365,"forfeit this command by pressing BACKSPACE...",1,1
       Flip
	   If foc=1 Then buttRun=AssignButton() ;run key
	   If foc=2 Then buttPick=AssignButton() ;pick key
	   If foc=3 Then buttSwitch=AssignButton() ;switch key
	   If foc=4 Then buttAttack=AssignButton() ;attack key
	   If foc=5 Then buttGrab=AssignButton() ;grab key
	   If foc=6 Then buttTaunt=AssignButton() ;taunt key	   
	  EndIf
	 EndIf
	 ;restore defaults
	 If foc=7 And (KeyDown(keyProceed) Or JoyDown(1))
	   keytim=10 : PlaySound sTrash
	   buttRun=1 : buttPick=2 : buttSwitch=3
       buttAttack=4 : buttGrab=5 : buttTaunt=6
	 EndIf
	EndIf ;if keytim=0
	
UpdateWorld
Next
RenderWorld tween#

;DISPLAY
TileImage gTile
DrawImage gLogo2,400,75
;TEXT
SetFont font1
x=310 : y=160
DrawBox(1,x,y,1,185)
DrawOption(1,x,y,"Run","Button "+buttRun,185)
DrawBox(2,x,y+30,1,185)
DrawOption(2,x,y+30,"Pick Up","Button "+buttPick,185)
DrawBox(3,x,y+60,1,185)
DrawOption(3,x,y+60,"Focus Switch","Button "+buttSwitch,185)
DrawBox(4,x,y+95,1,185)
DrawOption(4,x,y+95,"Attack","Button "+buttAttack,185)
DrawBox(5,x,y+125,1,185)
DrawOption(5,x,y+125,"Grapple","Button "+buttGrab,185)
DrawBox(6,x,y+155,1,185)
DrawOption(6,x,y+155,"Taunt/Pin","Button "+buttTaunt,185)
DrawBox(7,400,y+190,1,0)
DrawOption(7,400,y+190,"RESTORE DEFAULTS","",0)
DrawBox(8,400,y+225,1,0)
DrawOption(8,400,y+225,"SAVE & EXIT","",0)
;inst
SetFont font1
Outline("UP/DOWN=Select action, ENTER=Change command, ESC=Exit",400,580,0,0,0,85,85,85)
;cursor
If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect
DrawImage gCursor,MouseX()+10,MouseY()+9

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()

Wend
If go=-1 Then PlaySound sMenuBack
If go=1 Then PlaySound sMenuGo : SaveControls()
screen=4
End Function

;ASSIGN BUTTON FUNCTION
Function AssignButton()
 value=28
 While value=28
  For ky=1 To 8
   If JoyDown(ky)=1 Then value=ky : PlaySound sMenuSelect
   If KeyDown(14) Then value=0 : PlaySound sMenuBack
  Next
 Wend
 Return value
End Function

;////////////////////// 9. MATCH SETUP /////////////////////////////
Function MatchSetup()
;FPS
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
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
	  If foc<14 And MouseDown(1)=0 Then foc=14 : keytim=10 
	  If foc=14 And keytim=0 Then go=1
	 EndIf
	EndIf
	
	If keytim=0
	 ;foc selection
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=6 ;: PlaySound sMenuSelect
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=6 ;: PlaySound sMenuSelect
	 If foc>14 Then foc=1
	 If foc<1 Then foc=14
	 ;browse left
	 If KeyDown(203) Or JoyXDir()=-1 Or MouseDown(2)
	  keytim=6 : PlaySound sMenuBrowse
	  If foc=1 Then matchPreset=matchPreset-1 : GetMatch()
	  If foc=2 Then no_wrestlers=no_wrestlers-1 : keytim=4
	  If foc=3 Then no_refs=no_refs-1 : keytim=4
	  If foc=4 Then matchType=matchType-1
	  If foc=5 Then matchRules=matchRules-1
	  If foc=6 Then matchTeams=matchTeams-1
      If foc=7 Then matchPins=matchPins-1
      If foc=8 Then matchSubs=matchSubs-1
      If foc=9 Then matchKOs=matchKOs-1
      If foc=10 Then matchInjs=matchInjs-1
      If foc=11 Then matchBlood=matchBlood-1
      If foc=12 Then matchOTT=matchOTT-1
      If foc=13 Then matchTimeLim=matchTimeLim-1 : keytim=4
	 EndIf
	 ;browse Right
	 If KeyDown(205) Or JoyXDir()=1 Or MouseDown(1)
	  keytim=6 : PlaySound sMenuBrowse
	  If foc=1 Then matchPreset=matchPreset+1 : GetMatch()
	  If foc=2 And (no_refs+no_wrestlers)<fedSize(fed) And (no_refs+no_wrestlers)<playLim 
	   no_wrestlers=no_wrestlers+1 : keytim=4
	  EndIf
	  If foc=3 And (no_refs+no_wrestlers)<fedSize(fed) And (no_refs+no_wrestlers)<playLim 
	   no_refs=no_refs+1 : keytim=4
	  EndIf
	  If foc=4 Then matchType=matchType+1
	  If foc=5 Then matchRules=matchRules+1
	  If foc=6 Then matchTeams=matchTeams+1
      If foc=7 Then matchPins=matchPins+1
      If foc=8 Then matchSubs=matchSubs+1
      If foc=9 Then matchKOs=matchKOs+1
      If foc=10 Then matchInjs=matchInjs+1
      If foc=11 Then matchBlood=matchBlood+1
      If foc=12 Then matchOTT=matchOTT+1
      If foc=13 Then matchTimeLim=matchTimeLim+1 : keytim=4
	 EndIf
	EndIf
	;check limits
	If matchPreset>no_matches Then matchPreset=0
	If matchPreset<0 Then matchPreset=no_matches
	If no_wrestlers>playLim Then no_wrestlers=playLim
	If no_wrestlers>fedSize(fed) Then no_wrestlers=fedSize(fed) 
	If no_wrestlers<2 Then no_wrestlers=2
	If matchTeams=2 And no_wrestlers>10 Then no_wrestlers=10
	If no_refs>5 Then no_refs=5
	If no_refs>fedSize(fed)-2 Then no_refs=fedSize(fed)-2 
	If no_refs<0 Then no_refs=0
	If matchType<0 Then matchType=5
	If matchType>5 Then matchType=0
	If matchRules<0 Then matchRules=0
	If matchRules>2 Then matchRules=2
	If matchTeams<-1 Then matchTeams=-1
	If matchTeams>2 Then matchTeams=2
	If no_wrestlers=<2 And matchTeams>0 Then matchTeams=0
	If matchPins<0 Then matchPins=1
	If matchPins>1 Then matchPins=0
	If matchSubs<0 Then matchSubs=1
    If matchSubs>1 Then matchSubs=0	
	If matchKOs<0 Then matchKOs=1
	If matchKOs>1 Then matchKOs=0	
	If matchInjs<0 Then matchInjs=1
	If matchInjs>1 Then matchInjs=0
	If matchBlood<0 Then matchBlood=1
	If matchBlood>1 Then matchBlood=0
	If matchOTT<0 Then matchOTT=1
	If matchOTT>1 Then matchOTT=0
	If matchType<>5 Then matchKOs=0 : matchInjs=0 : matchBlood=0 : matchOTT=0	
	If matchTimeLim<0 Then matchTimeLim=0
	If matchTimeLim>60 Then matchTimeLim=60
	
UpdateWorld
Next
RenderWorld tween#

;DISPLAY
TileImage gTile
;DrawImage gLogo2,400,75
DrawImage gFed(fed),400,75
;TEXT
SetFont font1
x=310 : y=140
DrawBox(1,x,y,1,185)
DrawOption(1,x,y,"Preset",matchName$,185)
DrawBox(2,x,y+35,1,185)
DrawOption(2,x,y+35,"No. Wrestlers",no_wrestlers,185)
DrawBox(3,x,y+65,1,185)
DrawOption(3,x,y+65,"No. Referees",no_refs,185)
DrawBox(4,x,y+95,1,185)
DrawOption(4,x,y+95,"Aim",textAim$(matchType),185)
DrawBox(5,x,y+125,1,185)
DrawOption(5,x,y+125,"Rules",textRules$(matchRules),185)
DrawBox(6,x,y+155,1,185)
If matchTeams=>0 Then DrawOption(6,x,y+155,"Format",textTeams$(matchTeams),185)
If matchTeams=-1 Then DrawOption(6,x,y+155,"Format","Sequential",185)
DrawBox(7,x,y+190,1,185)
DrawOption(7,x,y+190,"Pins",textCount$(matchPins),185)
DrawBox(8,x,y+220,1,185)
DrawOption(8,x,y+220,"Submissions",textCount$(matchSubs),185)
DrawBox(9,x,y+250,1,185)
DrawOption(9,x,y+250,"Knock-Out's",textCount$(matchKOs),185)
DrawBox(10,x,y+280,1,185)
DrawOption(10,x,y+280,"Injuries",textCount$(matchInjs),185)
DrawBox(11,x,y+310,1,185)
DrawOption(11,x,y+310,"Bleeding",textCount$(matchBlood),185)
DrawBox(12,x,y+340,1,185)
DrawOption(12,x,y+340,"Ring-Out's",textCount$(matchOTT),185)
DrawBox(13,x,y+375,1,185)
If matchTimeLim>0 Then DrawOption(13,x,y+375,"Time Limit",matchTimeLim,185)
If matchTimeLim=0 Then DrawOption(13,x,y+375,"Time Limit","None",185)
DrawBox(14,400,y+410,1,0)
DrawOption(14,400,y+410,">>> PROCEED >>>","",0)
;warnings
If foc=9 And matchType<>5 Then Outline("(Only applicable in 'Elimination' conditions)",400,y+265,0,0,0,255,200,0)
If foc=10 And matchType<>5 Then Outline("(Only applicable in 'Elimination' conditions)",400,y+295,0,0,0,255,200,0)
If foc=11 And matchType<>5 Then Outline("(Only applicable in 'Elimination' conditions)",400,y+325,0,0,0,255,200,0)
If foc=12 And matchType<>5 Then Outline("(Only applicable in 'Elimination' conditions)",400,y+355,0,0,0,255,200,0)
;inst
SetFont font1
Outline("UP/DOWN=Select option, LEFT/RIGHT=Change value, ENTER=Proceed, ESC=Exit",400,580,0,0,0,85,85,85)
;cursor
If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect 
DrawImage gCursor,MouseX()+10,MouseY()+9

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()

Wend
If go=-1 Then screen=13 : PlaySound sMenuBack
If go=1 Then screen=10 : PlaySound sMenuGo
End Function

;////////// GET MATCH ////////////////
Function GetMatch()
 matchOfficial=1
 ;detail no_items
 If optDetail=0 Then no_items=6 : no_weaps=6
 If optDetail=1 Then no_items=15 : no_weaps=15
 If optDetail=2 Then no_items=25 : no_weaps=25
 matchChamps=1
 ;reset gimmicks in career mode
 If game=1
  arenaCage=0
  matchBlastTim=0
  arenaRopeType=0
  itemSelection=items_available+3
  weapSelection=weaps_available+2
  itemLayout=0 
 EndIf
 ;exhibition presets
 If game=0 
  If matchPreset>no_matches Then matchPreset=0
  If matchPreset<0 Then matchPreset=no_matches
 EndIf
 If matchPreset=0
  matchName$="Backstage Brawl"
  no_wrestlers=2 : no_refs=0 : matchType=5 : matchRules=0 : matchTeams=0
  matchPins=0 : matchSubs=0 : matchKOs=1 : matchInjs=1 : matchBlood=0 : matchOTT=0
  matchTimeLim=5 : matchOfficial=0
 EndIf
 If matchPreset=1
  matchName$="Confrontation"
  no_wrestlers=2 : no_refs=optRef : matchType=0 : matchRules=0 : matchTeams=0
  matchPins=0 : matchSubs=0 : matchKOs=0 : matchInjs=0 : matchBlood=0 : matchOTT=0
  matchTimeLim=0
 EndIf
 If matchPreset=2
  matchName$="Normal"
  no_wrestlers=2 : no_refs=optRef : matchType=1 : matchRules=1 : matchTeams=0
  matchPins=1 : matchSubs=1 : matchKOs=0 : matchInjs=0 : matchBlood=0 : matchOTT=0
  matchTimeLim=10
 EndIf
 If matchPreset=3
  matchName$="Submission"
  no_wrestlers=2 : no_refs=optRef : matchType=1 : matchRules=2 : matchTeams=0
  matchPins=0 : matchSubs=1 : matchKOs=0 : matchInjs=0 : matchBlood=0 : matchOTT=0
  matchTimeLim=10
 EndIf
 If matchPreset=4
  matchName$="Best of Three"
  no_wrestlers=2 : no_refs=optRef : matchType=2 : matchRules=1 : matchTeams=0
  matchPins=1 : matchSubs=1 : matchKOs=0 : matchInjs=0 : matchBlood=0 : matchOTT=0
  matchTimeLim=15
 EndIf
 If matchPreset=5
  matchName$="Iron Man"
  no_wrestlers=2 : no_refs=optRef : matchType=3 : matchRules=1 : matchTeams=0
  matchPins=1 : matchSubs=1 : matchKOs=0 : matchInjs=0 : matchBlood=0 : matchOTT=0
  matchTimeLim=10
 EndIf
 If matchPreset=6
  matchName$="Last Man Standing"
  no_wrestlers=2 : no_refs=optRef : matchType=5 : matchRules=0 : matchTeams=0
  matchPins=0 : matchSubs=0 : matchKOs=1 : matchInjs=1 : matchBlood=0 : matchOTT=0
  matchTimeLim=0
 EndIf
 If matchPreset=7
  matchName$="First Blood"
  no_wrestlers=2 : no_refs=optRef : matchType=5 : matchRules=0 : matchTeams=0
  matchPins=0 : matchSubs=0 : matchKOs=0 : matchInjs=0 : matchBlood=1 : matchOTT=0
  matchTimeLim=0
 EndIf
 If matchPreset=8
  matchName$="Triple Threat"
  no_wrestlers=3 : no_refs=optRef : matchType=1 : matchRules=1 : matchTeams=0
  matchPins=1 : matchSubs=1 : matchKOs=0 : matchInjs=0 : matchBlood=0 : matchOTT=0
  matchTimeLim=10
 EndIf
 If matchPreset=9
  matchName$="Handicap"
  no_wrestlers=3 : no_refs=optRef : matchType=1 : matchRules=1 : matchTeams=1
  matchPins=1 : matchSubs=1 : matchKOs=0 : matchInjs=0 : matchBlood=0 : matchOTT=0
  matchTimeLim=10
 EndIf
 If matchPreset=10
  matchName$="Tag Team"
  no_wrestlers=4 : no_refs=optRef : matchType=1 : matchRules=1 : matchTeams=2
  matchPins=1 : matchSubs=1 : matchKOs=0 : matchInjs=0 : matchBlood=0 : matchOTT=0
  matchTimeLim=15
 EndIf
 If matchPreset=11
  matchName$="Team Battle"
  no_wrestlers=4 : no_refs=optRef : matchType=5 : matchRules=1 : matchTeams=1
  matchPins=1 : matchSubs=1 : matchKOs=0 : matchInjs=0 : matchBlood=0 : matchOTT=0
  matchTimeLim=0
 EndIf
 If matchPreset=12
  matchName$="Royal Brawl"
  no_wrestlers=4 : no_refs=optRef : matchType=5 : matchRules=1 : matchTeams=0
  matchPins=1 : matchSubs=1 : matchKOs=0 : matchInjs=0 : matchBlood=0 : matchOTT=0
  matchTimeLim=0
 EndIf
 If matchPreset=13
  matchName$="Battle Royal"
  no_wrestlers=4 : no_refs=0 : matchType=5 : matchRules=0 : matchTeams=0
  matchPins=0 : matchSubs=0 : matchKOs=0 : matchInjs=0 : matchBlood=0 : matchOTT=1
  matchTimeLim=0
 EndIf
 If matchPreset=14
  matchName$="Timed Battle Royal"
  no_wrestlers=4 : no_refs=0 : matchType=5 : matchRules=0 : matchTeams=-1
  matchPins=0 : matchSubs=0 : matchKOs=0 : matchInjs=0 : matchBlood=0 : matchOTT=1
  matchTimeLim=0
 EndIf
 If matchPreset=15
  matchName$="24/7 Challenge"
  no_wrestlers=4 : no_refs=optRef : matchType=4 : matchRules=0 : matchTeams=0
  matchPins=1 : matchSubs=1 : matchKOs=0 : matchInjs=0 : matchBlood=0 : matchOTT=0
  matchTimeLim=10
 EndIf
 ;CAREER NOVELTIES
 If game=1
  If matchPreset<0
   no_wrestlers=2 : matchTeams=0 : no_refs=optRef : matchType=1 : matchRules=0
   matchPins=1 : matchSubs=1 : matchKOs=0 : matchInjs=0 : matchBlood=0 : matchOTT=0
   matchTimeLim=10
  EndIf
  If matchPreset=-1 Then matchName$="Hardcore"
  If matchPreset=-2 Then matchName$="Steel Cage" : arenaCage=Rnd(1,2)
  If matchPreset=-3 Then matchName$="Barbed Wire Rope" : arenaRopeType=1 : matchRules=1
  If matchPreset=-4 Then matchName$="Blazing Rope" : arenaRopeType=3 : matchRules=1
  If matchPreset=-5 Then matchName$="Electrified Rope" : arenaRopeType=2 : matchRules=1
  If matchPreset=-6 
   matchName$="Exploding Arena" : matchBlastTim=5
   If optHealth=0 Then matchBlastTim=2
  EndIf
  If matchPreset=-7
   matchName$="Shoot Fight"
   no_wrestlers=2 : no_refs=optRef : matchType=5 : matchRules=2 : matchTeams=0
   matchPins=0 : matchSubs=1 : matchKOs=1 : matchInjs=1 : matchBlood=0 : matchOTT=0
   matchTimeLim=10 : arenaCage=Rnd(1,4)
  EndIf
  If matchPreset=-8 Then matchName$="Hair vs Hair" : matchChamps=5
  If matchPreset=-9 Then matchName$="Loser Leaves Town" : matchChamps=6
  If matchPreset=-8 Or matchPreset=-9 
   no_wrestlers=2 : no_refs=optRef : matchType=1 : matchRules=1 : matchTeams=0
   matchPins=1 : matchSubs=1 : matchKOs=0 : matchInjs=0 : matchBlood=0 : matchOTT=0
   matchTimeLim=0
  EndIf
  If matchRules=0 And arenaCage=0 And matchOTT=0 ;hardcore item layout
   no_items=no_items+5 : no_weaps=no_weaps+5
   itemSelection=0 : weapSelection=0 : itemLayout=1
  EndIf
  ;esnure teamplay
  If gamRole(slot)=2 And matchPreset<>2 And (no_wrestlers=2 Or matchTeams=<0) And matchOfficial=1 
   no_wrestlers=4 : matchTeams=2 
   If matchRules=0 Then matchTeams=1
  EndIf
 EndIf
 ;stagger time limits
 If matchTimeLim>5
  If optHealth=1 Then matchTimeLim=matchTimeLim+5
  If optHealth=2 Then matchTimeLim=matchTimeLim+10
 EndIf
 ;fed specific rules
 If fedRep(fed)=>50 And matchRules=1 And matchPreset>0 Then matchRules=2
 no_plays=no_wrestlers+no_refs
 ;item ban!
 If game=1 And gamVariable(slot)=21 Then no_items=0 : no_weaps=0
End Function

;////////////////////// 10. GIMMICK SETUP /////////////////////////////
Function GimmickSetup()
;FPS
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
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
	  If foc<11 And MouseDown(1)=0 Then foc=11 : keytim=10
	  If foc=11 And keytim=0 Then go=1
	 EndIf
	EndIf
	
	If keytim=0
	 ;foc selection
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=6 ;: PlaySound sMenuSelect
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=6 ;: PlaySound sMenuSelect
	 If foc>11 Then foc=1
	 If foc<1 Then foc=11
	 ;browse left
	 If KeyDown(203) Or JoyXDir()=-1 Or MouseDown(2)
	  keytim=6 : PlaySound sMenuBrowse
	  If foc=1 Then arenaCage=arenaCage-1
	  If foc=2 Then matchBlastTim=matchBlastTim-1 : keytim=4
	  If foc=3 Then arenaRopeType=arenaRopeType-1
	  If foc=4 Then no_items=no_items-1 : keytim=3
	  If foc=5 Then itemSelection=itemSelection-1
	  If foc=6 Then no_weaps=no_weaps-1 : keytim=3
	  If foc=7 Then weapSelection=weapSelection-1
	  If foc=8 Then itemLayout=itemLayout-1
	  If foc=9
	   Repeat  
	    satisfied=1 : matchChamps=matchChamps-1
	    If matchChamps<0 Then matchChamps=6
	    If (matchChamps=2 Or matchChamps=3) And matchTeams>0 Then satisfied=0
	    If matchChamps=4 And matchTeams=<0 Then satisfied=0
	    If matchChamps=4 And (no_wrestlers<3 Or no_wrestlers>4) Then satisfied=0
	    If (fed=7 Or fedSize(7)=>55) And matchChamps=6 Then satisfied=0
	    If matchChamps>1 And fedUnlocked(fed)=0 Then satisfied=0
	   Until satisfied=1
	  EndIf
	  If foc=10 
	   Repeat  
	    matchPromo=matchPromo-1
	    If matchPromo<0 Then matchPromo=no_promos
	   Until promoLocked(matchPromo)=0 Or matchPromo=0
	  EndIf
	 EndIf
	 ;browse right
	 If KeyDown(205) Or JoyXDir()=1 Or MouseDown(1)
	  keytim=6 : PlaySound sMenuBrowse
	  If foc=1 Then arenaCage=arenaCage+1
	  If foc=2 Then matchBlastTim=matchBlastTim+1 : keytim=4
	  If foc=3 Then arenaRopeType=arenaRopeType+1
	  If foc=4 Then no_items=no_items+1 : keytim=3
	  If foc=5 Then itemSelection=itemSelection+1
	  If foc=6 Then no_weaps=no_weaps+1 : keytim=3
	  If foc=7 Then weapSelection=weapSelection+1
	  If foc=8 Then itemLayout=itemLayout+1
	  If foc=9
	   Repeat  
	    satisfied=1 : matchChamps=matchChamps+1
	    If matchChamps>6 Then matchChamps=0
	    If (matchChamps=2 Or matchChamps=3) And matchTeams>0 Then satisfied=0
	    If matchChamps=4 And matchTeams=<0 Then satisfied=0
	    If (fed=7 Or fedSize(7)=>55) And matchChamps=6 Then satisfied=0
	    If matchChamps>1 And fedUnlocked(fed)=0 Then satisfied=0
	   Until satisfied=1
      EndIf
	  If foc=10 
	   Repeat  
	    matchPromo=matchPromo+1
	    If matchPromo>no_promos Then matchPromo=0
	   Until promoLocked(matchPromo)=0 Or matchPromo=0
	  EndIf
	 EndIf
	 ;reset all promos
	 If KeyDown(29) And KeyDown(19) 
	  keytim=10 : PlaySound sTrash
	  For count=1 To no_promos
       promoLocked(count)=1
      Next
      promoLocked(16)=0
	 EndIf
	 ;unlock all promos
	 If KeyDown(29) And KeyDown(207) 
	  keytim=10 : PlaySound sCrowd(6)
	  For count=1 To no_promos
       promoLocked(count)=0
      Next
	 EndIf
	EndIf
	;check limits
	If arenaCage<0 Then arenaCage=0
	If arenaCage>6 Then arenaCage=6
	If matchOTT=1 Then arenaCage=0
	If matchBlastTim<0 Then matchBlastTim=0
	If matchTimeLim>0 And matchBlastTim>matchTimeLim Then matchBlastTim=matchTimeLim
	If matchBlastTim>60 Then matchBlastTim=60
	If arenaRopeType<0 Then arenaRopeType=3
	If arenaRopeType>3 Then arenaRopeType=0
	If no_items<0 Then no_items=0
	If no_items>itemLim Then no_items=itemLim
	If itemSelection<0 Then itemSelection=items_available+3
	If itemSelection>items_available+3 Then itemSelection=0
	If no_weaps<0 Then no_weaps=0
	If no_weaps>weapLim-10 Then no_weaps=weapLim-10
	If weapSelection<0 Then weapSelection=weaps_available+2
	If weapSelection>weaps_available+2 Then weapSelection=0 
	If itemLayout<0 Then itemLayout=5
	If itemLayout>5 Then itemLayout=0 
	If matchChamps<0 Then matchChamps=6
	If matchChamps>6 Then matchChamps=0
	If matchPromo<0 Then matchPromo=no_promos
	If matchPromo>no_promos Then matchPromo=0
	
UpdateWorld
Next
RenderWorld tween#

;DISPLAY
TileImage gTile
;DrawImage gLogo2,400,75
DrawImage gFed(fed),400,75
;TEXT
SetFont font1
x=310 : y=150
DrawBox(1,x,y,1,185)
DrawOption(1,x,y,"Cage",textCage$(arenaCage),185)
DrawBox(2,x,y+30,1,185)
If matchBlastTim>0 Then DrawOption(2,x,y+30,"Blast Time",matchBlastTim+" minutes",185)
If matchBlastTim=0 Then DrawOption(2,x,y+30,"Blast Time","None",185)
DrawBox(3,x,y+60,1,185)
DrawOption(3,x,y+60,"Rope Type",textRopeType$(arenaRopeType),185)
DrawBox(4,x,y+95,1,185)
DrawOption(4,x,y+95,"No. Items",no_items,185)
DrawBox(5,x,y+125,1,185)
DrawOption(5,x,y+125,"Item Selection",textItems$(itemSelection),185)
DrawBox(6,x,y+155,1,185)
DrawOption(6,x,y+155,"No. Weapons",no_weaps,185)
DrawBox(7,x,y+185,1,185)
DrawOption(7,x,y+185,"Weapon Selection",textWeaps$(weapSelection),185)
DrawBox(8,x,y+215,1,185)
DrawOption(8,x,y+215,"Item Layout",textLayout$(itemLayout),185)
DrawBox(9,x,y+250,1,185)
DrawOption(9,x,y+250,"Championships",textChamps$(matchChamps),185)
DrawBox(10,x,y+280,1,185)
DrawOption(10,x,y+280,"Promo",promoTitle$(matchPromo),185)
DrawBox(11,400,y+315,1,0)
DrawOption(11,400,y+315,">>> PROCEED >>>","",0)
;promo description
If matchPromo>0 And foc=10 Then Outline(promoDesc$(matchPromo),400,y+293,0,0,0,250,210,50)
;warnings
If foc=1 And matchOTT=1 Then Outline("(Can't block OTT stipulation!)",400,y+15,0,0,0,255,200,0)
;inst
SetFont font1
Outline("UP/DOWN=Select option, LEFT/RIGHT=Change value, ENTER=Proceed, ESC=Exit",400,580,0,0,0,85,85,85)
;cursor
If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect
DrawImage gCursor,MouseX()+10,MouseY()+9

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()

Wend
If go=-1 Then screen=9 : PlaySound sMenuBack
If go=1 Then screen=11 : PlaySound sMenuGo
End Function

;////////////////////// 11. ARENA SETUP /////////////////////////////
Function ArenaSetup()
;FPS
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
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
	  If foc<8 And MouseDown(1)=0 Then foc=8 : keytim=10
	  If foc=8 And keytim=0 Then go=1
	 EndIf
	EndIf
	
	If keytim=0
	 ;foc selection
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=6 ;: PlaySound sMenuSelect
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=6 ;: PlaySound sMenuSelect
	 If foc>8 Then foc=1
	 If foc<1 Then foc=8
	 ;browse left
	 If KeyDown(203) Or JoyXDir()=-1 Or MouseDown(2)
	  keytim=6 : PlaySound sMenuBrowse
	  If foc=1 Then arenaPreset=arenaPreset-1
	  If foc=2 Then arenaAtmos=arenaAtmos-1
	  If foc=3 Then arenaCrowd=arenaCrowd-1
	  If foc=4 Then arenaApron=arenaApron-1
	  If foc=5 Then arenaCanvas=arenaCanvas-1
	  If foc=6 Then arenaRopes=arenaRopes-1
	  If foc=7 Then arenaMatting=arenaMatting-1
	 EndIf
	 ;browse right
	 If KeyDown(205) Or JoyXDir()=1 Or MouseDown(1)
	  keytim=6 : PlaySound sMenuBrowse
	  If foc=1 Then arenaPreset=arenaPreset+1
	  If foc=2 Then arenaAtmos=arenaAtmos+1
	  If foc=3 Then arenaCrowd=arenaCrowd+1
	  If foc=4 Then arenaApron=arenaApron+1
	  If foc=5 Then arenaCanvas=arenaCanvas+1
	  If foc=6 Then arenaRopes=arenaRopes+1
	  If foc=7 Then arenaMatting=arenaMatting+1
	 EndIf
	EndIf
	;check limits
	If arenaPreset<0 Then arenaPreset=no_arenas 
	If arenaPreset>no_arenas Then arenaPreset=0
	If arenaAtmos<0 Then arenaAtmos=no_atmos
	If arenaAtmos>no_atmos Then arenaAtmos=0
	If arenaCrowd<0 Then arenaCrowd=2
	If arenaCrowd>2 Then arenaCrowd=0
	If arenaApron<0 Then arenaApron=5
	If arenaApron>5 Then arenaApron=0 
	If arenaCanvas<0 Then arenaCanvas=4
	If arenaCanvas>4 Then arenaCanvas=0
	If arenaRopes<0 Then arenaRopes=no_ropes
	If arenaRopes>no_ropes Then arenaRopes=0 
	If arenaMatting<0 Then arenaMatting=4
	If arenaMatting>4 Then arenaMatting=0    
	
UpdateWorld
Next
RenderWorld tween#

;DISPLAY
TileImage gTile
;DrawImage gLogo2,400,75
DrawImage gFed(fed),400,75
;TEXT
SetFont font1
x=310 : y=150
DrawBox(1,x,y,1,185)
DrawOption(1,x,y,"Arena",textArena$(arenaPreset),185)
DrawBox(2,x,y+30,1,185)
DrawOption(2,x,y+30,"Atmosphere",textAtmos$(arenaAtmos),185)
DrawBox(3,x,y+60,1,185)
DrawOption(3,x,y+60,"Attendance",textCrowd$(arenaCrowd),185)
DrawImage gArena(arenaPreset),400,y+160
DrawBox(4,x,y+260,1,185)
DrawOption(4,x,y+260,"Apron",textApron$(arenaApron),185)
DrawBox(5,x,y+290,1,185)
DrawOption(5,x,y+290,"Canvas",textCanvas$(arenaCanvas),185)
DrawBox(6,x,y+320,1,185)
If arenaRopeType=0 Then DrawOption(6,x,y+320,"Ropes",textRopes$(arenaRopes),185)
If arenaRopeType>0 Then DrawOption(6,x,y+320,"Ropes",textRopeType$(arenaRopeType),185)
DrawBox(7,x,y+350,1,185)
DrawOption(7,x,y+350,"Matting",textMatting$(arenaMatting),185)
DrawBox(8,400,y+390,1,0)
DrawOption(8,400,y+390,">>> PROCEED >>>","",0)
;inst
SetFont font1
Outline("UP/DOWN=Select option, LEFT/RIGHT=Change value, ENTER=Proceed, ESC=Exit",400,580,0,0,0,85,85,85)
;cursor
If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect 
DrawImage gCursor,MouseX()+10,MouseY()+9

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()

Wend
If go=-1 Then screen=10 : PlaySound sMenuBack
If go=1 Then screen=6 : PlaySound sMenuGo
End Function

;////////////////////// 6/7. CHARACTER SELECT /////////////////////////////
Function CharSelect(task) ;(0=for play, 1=edit, 2=subject, 3=preview)
;FPS
period=1000/FPS
time=MilliSecs()-period
;ChannelPitch chSong,38000
;MAIN LOOP
no_plays=no_wrestlers+no_refs
needed=no_plays
If task>0 Then no_plays=1 : needed=1
chosen=0
For cyc=1 To no_plays
 pChar(cyc)=0
 pControl(cyc)=0
Next
For cyc=1 To fedSize(fed)
 charSelected(fedRoster(fed,cyc))=-1
Next
If task=1 And charfoc>0 Then foc=charfoc Else foc=1
charSource=0 : legendTim=0
keytim=0 : go=0 : gotim=0 : keytim=10 : oldfoc=foc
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
	legendTim=legendTim-1
	If legendTim<0 Then legendTim=0
	
    gotim=gotim+1
	If gotim>20 
	 If KeyDown(keyEscape) And charSource>0 And keytim=0 Then charSource=0 : keytim=10 : PlaySound sMenuBack
	 If KeyDown(keyEscape) And charSource=0 And keytim=0 Then go=-1
	 If KeyDown(keyProceed) Or JoyDown(1) Or MouseDown(1)
	  If foc=0 And chosen=needed Then go=1
	  If needed=1 Then go=1
	  If task=>1 And CharacterBusy(fedRoster(fed,foc))=1 
	   go=0
	   If keytim=0 Then PlaySound sNoNo : keytim=10
	  EndIf
	 EndIf
	EndIf
	
	;count slots
	no_slots=fedSize(fed)
	If task=1 And fedSize(fed)<55 And no_chars<charLimit 
	 no_slots=no_slots+1 
     charName$(no_chars+1)="New Wrestler"
     fedRoster(fed,fedSize(fed)+1)=no_chars+1 
	EndIf
	;keys and pad gone?
	keysSelected=0 : padSelected=0
	For cyc=1 To fedSize(fed)
	 If charSelected(fedRoster(fed,cyc))=1 Then keysSelected=1
	 If charSelected(fedRoster(fed,cyc))=2 Then padSelected=1
	Next
	
	;CONFIGURE
	If keytim=0 And gotim>20
	 ;FIDDLES
	 If task=1 And foc<fedSize(fed)+1 And CharacterBusy(fedRoster(fed,foc))=0
	  ;move talent
	  If fedSize(fed)>3 
	   If KeyDown(2) And fedSize(1)<55 And fed<>1 Then PlaySound sSwing : Trade(fedRoster(fed,foc),fed,1) : keytim=20 
	   If KeyDown(3) And fedSize(2)<55 And fed<>2 Then PlaySound sSwing : Trade(fedRoster(fed,foc),fed,2) : keytim=20 
	   If KeyDown(4) And fedSize(3)<55 And fed<>3 Then PlaySound sSwing : Trade(fedRoster(fed,foc),fed,3) : keytim=20 
	   If KeyDown(5) And fedSize(4)<55 And fed<>4 Then PlaySound sSwing : Trade(fedRoster(fed,foc),fed,4) : keytim=20 
	   If KeyDown(6) And fedSize(5)<55 And fed<>5 Then PlaySound sSwing : Trade(fedRoster(fed,foc),fed,5) : keytim=20 
	   If KeyDown(7) And fedSize(6)<55 And fed<>6 Then PlaySound sSwing : Trade(fedRoster(fed,foc),fed,6) : keytim=20 
	   If KeyDown(8) And fedSize(7)<55 And fed<>7 Then PlaySound sSwing : Trade(fedRoster(fed,foc),fed,7) : keytim=20 
	   If KeyDown(9) And fedSize(8)<55 And fed<>8 Then PlaySound sSwing : Trade(fedRoster(fed,foc),fed,8) : keytim=20 
	   If KeyDown(10) And fedSize(9)<55 And fed<>9 Then PlaySound sSwing : Trade(fedRoster(fed,foc),fed,9) : keytim=20 
	  EndIf
	  ;change titles
	  If KeyDown(48) Then fedBooker(fed)=fedRoster(fed,foc) : PlaySound sImpact2 : keytim=10
	  If KeyDown(17) And fed=<6 Then fedChampWorld(fed)=fedRoster(fed,foc) : PlaySound sImpact2 : keytim=10
	  If KeyDown(23) And fed=<6 Then fedChampInter(fed)=fedRoster(fed,foc) : PlaySound sImpact2 : keytim=10
	  If KeyDown(20) And fed=<6 Then fedChampTag1(fed)=fedRoster(fed,foc) : PlaySound sImpact2 : keytim=10
	  If KeyDown(21) And fed=<6 Then fedChampTag2(fed)=fedRoster(fed,foc) : PlaySound sImpact2 : keytim=10
	  If KeyDown(14) Then PlaySound sTrash : charHealth(fedRoster(fed,foc))=200 : charInjured(fedRoster(fed,foc))=0 : keytim=10
	 EndIf
	 ;FOC BROWSE
	 If (KeyDown(203) Or JoyXDir()=-1) And FocComplies(1,5,11) Then foc=foc-1 : keytim=6
	 If (KeyDown(205) Or JoyXDir()=1) And FocComplies(2,5,11) Then foc=foc+1 : keytim=6
	 If (KeyDown(200) Or JoyYDir()=-1) And FocComplies(3,5,11) Then foc=foc-5 : keytim=6
	 If (KeyDown(208) Or JoyYDir()=1) And FocComplies(4,5,11) Then foc=foc+5 : keytim=6
	 If task=0 And (KeyDown(57) Or JoyDown(2))
	  keytim=6 ;: PlaySound sMenuSelect
	  If chosen=needed Then foc=0 Else foc=Rnd(1,fedSize(fed))
	 EndIf
     If foc<0 Then foc=no_slots	
     If foc>no_slots Then foc=0
     If foc=0 And chosen<needed Then foc=1	
	 ;select
	 If KeyDown(keyProceed) Or JoyDown(1) Or MouseDown(1)
	  If foc>0
	   keytim=10 : PlaySound sMenuBrowse : legendTim=50
	   For count=1 To needed
	    If pChar(count)=0 And charSelected(fedRoster(fed,foc))=-1 Then pChar(count)=fedRoster(fed,foc) : Exit
	   Next
	   If chosen<needed Or charSelected(fedRoster(fed,foc))>-1
	    charSelected(fedRoster(fed,foc))=charSelected(fedRoster(fed,foc))+1
	    If charSelected(fedRoster(fed,foc))=1 And keysSelected=1 Then charSelected(fedRoster(fed,foc))=2
	    If charSelected(fedRoster(fed,foc))=2 And padSelected=1 Then charSelected(fedRoster(fed,foc))=-1
	   EndIf
	  EndIf
	 EndIf
	 ;cloning
	 If task=1
	  If (KeyDown(57) Or JoyDown(2) Or MouseDown(2)) And foc=<fedSize(fed) And charSource=0 Then charSource=foc : PlaySound sMicImpact : keytim=6
	  If (KeyDown(57) Or JoyDown(2) Or MouseDown(2)) And charSource=foc And keytim=0 Then charSource=0 : PlaySound sMenuBack : keytim=6
	  If (KeyDown(57) Or JoyDown(2) Or MouseDown(2)) And charSource>0 And charSource<>foc And keytim=0 And CharacterBusy(fedRoster(fed,foc))=0
	   PlaySound sMenuGo : keytim=6
	   ;SetFont font3
       ;Outline("Copying "+charName$(charSource)+" to "+charName$(foc)+"...",400,300,0,0,0,255,100,0)
       ;Flip
       CopyChar(fedRoster(fed,charSource),fedRoster(fed,foc))
       charPhoto(fedRoster(fed,foc))=CopyImage(charPhoto(fedRoster(fed,charSource))) 
       SaveImage(charPhoto(fedRoster(fed,foc)),"data/portraits/photo"+fedRoster(fed,foc)+".bmp")
       charSource=0 
       ;increment roster?
       If foc=fedSize(fed)+1
 	    fedSize(fed)=foc : no_chars=no_chars+1
        If no_chars>charLimit Then no_chars=charLimit
        fedRoster(fed,foc)=no_chars
	    SaveFeds()
       EndIf
       SaveChars()
	  EndIf
	 EndIf
	 ;FIDDLER!
	 If task=1 And KeyDown(207) Then fedRoster(fed,foc)=49 : SaveFeds() : keytim=20
	EndIf ;if keytim=0
	
	;CHECKS
	;count selections
	chosen=0
	For cyc=1 To fedSize(fed)
	 If charSelected(fedRoster(fed,cyc))=>0 Then chosen=chosen+1 
	Next
	;cycle control method
	If charSelected(fedRoster(fed,foc))>2 Then charSelected(fedRoster(fed,foc))=-1 
	;deselect character
	For count=1 To needed
	 If charSelected(pChar(count))=-1 Then pChar(count)=0 
	 pControl(count)=charSelected(pChar(count))
	Next
	
UpdateWorld
Next
RenderWorld tween#

;DISPLAY
TileImage gTile
;DrawImage gLogo2,400,65
DrawImage gFed(fed),400,65
;stats
If foc>0 And foc=<fedSize(fed) Then DrawProfile(fedRoster(fed,foc),190,27)
;-------- CHARACTER BOXES ---------------
SetFont font1
x=-20 : y=147
sourceX=0 : sourceY=0
targetX=0 : targetY=0
For cyc=1 To no_slots
 char=fedRoster(fed,cyc)
 ;locator
 x=x+140
 If x>700 Then y=y+34 : x=120
 ;cloning line
 If charSource=cyc And task=1 Then sourceX=x : sourceY=y 
 If foc=cyc And task=1 Then targetX=x : targetY=y 
 ;status indicate
 If foc=cyc Then Color 85,85,85 Else Color 55,55,55
 If charInjured(char)>0 Then Color 65,0,0
 ;If charVacant(char)>0 Then Color 0,65,0
 ;If charTrain(char)>0 Then Color 0,0,65
 If charSelected(char)=0 And needed>1 Then Color 200,0,0
 If charSelected(char)=1 And needed>1 Then Color 0,0,200
 If charSelected(char)=2 And needed>1 Then Color 180,0,180
 If charSource=cyc And task=1 And char>0 Then Color 255,255,0
 Rect x-60,y-10,120,20,1
 ;boxing
 If foc=cyc Then DrawImage gMenuBox(10),x,y+1 Else DrawImage gMenuBox(9),x,y+1
 ;titles
 If char=fedChampTag1(fed) Or char=fedChampTag2(fed) Then DrawImage gBeltIcon(3),x+4,y+8
 If char=fedChampInter(fed) Then DrawImage gBeltIcon(2),x-4,y+4
 If char=fedChampWorld(fed) Then DrawImage gBeltIcon(1),x,y+6
 If char=fedBooker(fed) Then DrawImage gBooker,x,y-10
 ;name tag
 If foc=cyc Then r=255 : g=Rnd(130,230) : b=0 Else r=160 : g=160 : b=160
 Outline(charName$(char),x,y,0,0,0,r,g,b)
 ;mouse hotspot
 If MouseX()>x-65 And MouseX()<x+65 And MouseY()=>y-10 And MouseY()<y+10 Then foc=cyc
Next
;plot clone line
If task=1 And charSource>0 And foc<>charSource And targetY>0
 Color 255,200,0
 Line sourceX,sourceY,targetX,targetY
 Color 255,255,255
 Text 600,60,"Copy "+charName$(fedRoster(fed,charSource))+" to "+charName$(fedRoster(fed,foc))+"?",1,1
 Color 200,200,200
 Text 600,75,"(Press SPACE again to proceed)",1,1
EndIf
;legend
If legendTim>0 And task=0
 Color 255,0,0 : Rect 550,45,100,15,1 : Color 135,0,0 : Rect 550,45,100,15,0
 Color 0,0,255 : Rect 550,65,100,15,1 : Color 0,0,135 : Rect 550,65,100,15,0
 Color 155,0,155 : Rect 550,85,100,15,1 : Color 75,0,75 : Rect 550,85,100,15,0
 Outline("CPU",600,52,145,0,0,165,150,150)
 Outline("Keyboard",600,72,0,0,145,150,150,165)
 Outline("Gamepad",600,92,100,0,100,165,150,165)
EndIf
;TEXT
SetFont font1
If needed>1
 If chosen<no_wrestlers ;Or (chosen=no_wrestlers And no_refs=0) 
  DrawImage gWrestler,330,545
  Outline(chosen+"/"+no_wrestlers+" Wrestlers",400,553,0,0,0,200,200,200)
 EndIf
 If chosen=>no_wrestlers And chosen<no_plays And no_refs>0
  DrawImage gReferee,330,545
  Outline((chosen-no_wrestlers)+"/"+no_refs+" Referees",400,553,0,0,0,200,200,200)
 EndIf
 If chosen=needed
  DrawBox(0,400,553,1,0) 
  DrawOption(0,400,553,"PROCEED","",0)
 EndIf
EndIf
;fed legend
If task=1
 x=50
 For count=1 To no_feds
  Outline(count+". "+fedShort$(count),x,555,100,40,40,170,160,200)
  x=x+87
 Next
EndIf 
;inst
If task=0 Then Outline("CURSORS=Highlight character, SPACE=Randomize, ENTER=Select, ESC=Exit",400,580,0,0,0,85,85,85)
If task=1 Then Outline("CURSORS=Highlight character, SPACE=Clone, ENTER=Select, ESC=Exit",400,580,0,0,0,85,85,85)
If task=>2 Then Outline("CURSORS=Highlight character, ENTER=Proceed, ESC=Exit",400,580,0,0,0,85,85,85)
;cursor
If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect
DrawImage gCursor,MouseX()+10,MouseY()+9

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()

Wend
If go=-1 Then PlaySound sMenuBack Else PlaySound sMenuGo
If task=0 ;play visit
 If go=-1 Then screen=11
 If go=1 Then screen=3
EndIf
If task=1 ;editing visit
 If go=-1 Then screen=13
 If go=1 
  If foc=fedSize(fed)+1 Then saver=no_chars+1
  If foc=<fedSize(fed) Then saver=fedRoster(fed,foc)
  charfoc=foc : screen=2
 EndIf
EndIf
If task=2 ;subject visit
 If go=-1 Then screen=oldScreen
 If go=1 Then saver=fedRoster(fed,foc) : screen=destScreen
EndIf
If task=3 Then screen=17 ;viewing visit
End Function

;DOES FOC COMPLY IN TABLE BROWSING?
Function FocComplies(dir,cols,rows)
 value=1
 ;left browsing
 If dir=1
  If foc=1 Then value=0
  For count=1 To rows-1
   If foc=1+(cols*count) Then value=0
  Next
 EndIf
 ;right browsing
 If dir=2
  For count=1 To rows
   If foc=cols*count Then value=0
  Next
 EndIf
 ;up browsing
 If dir=3
  If foc>0 And foc=<cols Then value=0
 EndIf
 ;down browsing
 If dir=4
  ;If foc=>(cols*(rows-1))+1 And chosen<needed Then value=0
  If foc+cols>no_slots And chosen<needed Then value=0
 EndIf
 Return value
End Function

;IS CHARACTER BUSY WITH CAREER?
Function CharacterBusy(char)
 value=0
 If char=gamChar(1) Or char=gamChar(2) Or char=gamChar(3) Then value=1
 If char=fedBooker(7) And screen=19 Then value=1
 Return value
End Function

;DRAW CHARACTER STATS
Function DrawProfile(char,x,y)
If char>0
 ;photo & health
 ;If game=1
  Color 130,0,0 : Rect x-50,y+6,200/2,5,1
  Color 200,0,0 : Rect x-49,y+7,(200/2)-2,3,1
  Color 0,130,0 : Rect x-50,y+6,charHealth(char)/2,5,1
  Color 0,200,0 : Rect x-49,y+7,(charHealth(char)/2)-2,3,1
  If charInjured(char)>0
   DrawImage gInjury,x-55,y+8
   SetFont font0 : Color 255,100,100
   If (screen<>18 And screen<>25) Or foc=9 Then Text x-70,y+8,charInjured(char),1,1
  EndIf
 ;EndIf
 If charManager(char)>0 And optManagers=1 Then DrawImage charPhoto(charManager(char)),x-142,y+45
 DrawImage charPhoto(char),x-117,y+45
 ;alter highlighter
 If gotim=>20 And (screen=18 Or screen=25)
  Color 255,100,0
  If foc=1 Then Rect x-52,y+4,104,9,0
  If foc=2 Then Rect x-89,y+15,85,15,0
  If foc=3 Then Rect x-89,y+30,85,15,0
  If foc=4 Then Rect x-89,y+45,85,15,0
  If foc=5 Then Rect x-89,y+60,85,15,0
  If foc=6 Then Rect x+1,y+15,87,15,0
  If foc=7 Then Rect x+1,y+30,87,15,0
  If foc=8 Then Rect x+1,y+45,87,15,0
 EndIf
 ;stats
 SetFont font2
 ;If game=0 Then Outline(charName$(char),x,y+3,50,20,0,255,180,0) 
 ;If game=1
  Outline(charName$(char),x,y+1,50,20,0,255,180,0)
  adder=(StringWidth(charName$(char))/2)+2
  SetFont font0
  OutlineStraight("("+charAge(char)+" yrs)",x+adder,y+2,60,30,10,250,200,150) 
 ;EndIf
 SetFont font1
 Color 255,180,0
 OutlineStraight("Popularity:",x-87,y+21,0,0,0,255,180,0)
 OutlineStraight("Strength:",x-79,y+36,0,0,0,255,180,0)
 OutlineStraight("Skill:",x-52,y+51,0,0,0,255,180,0)
 OutlineStraight("Agility:",x-64,y+66,0,0,0,255,180,0)
 OutlineStraight("Finisher:",x-73,y+86,0,0,0,255,180,0)
 OutlineStraight("Stamina:",x+19,y+21,0,0,0,255,180,0)
 OutlineStraight("Toughness:",x+4,y+36,0,0,0,255,180,0)
 OutlineStraight("Reputation:",x+4,y+51,0,0,0,255,180,0)
 GetStatColour(charOldPop(char),charPop(char))
 Outline(charPop(char),x-15,y+21,0,0,0,ColorRed(),ColorGreen(),ColorBlue())
 GetStatColour(charOldStr(char),charStr(char))
 Outline(charStr(char),x-15,y+36,0,0,0,ColorRed(),ColorGreen(),ColorBlue())
 GetStatColour(charOldSkl(char),charSkl(char)) 
 Outline(charSkl(char),x-15,y+51,0,0,0,ColorRed(),ColorGreen(),ColorBlue())
 GetStatColour(charOldAgl(char),charAgl(char))
 Outline(charAgl(char),x-15,y+66,0,0,0,ColorRed(),ColorGreen(),ColorBlue())
 OutlineStraight(movName$(charMovX(char)),x-22,y+86,0,0,0,255,255,255)
 GetStatColour(charOldStam(char),charStam(char))
 Outline(charStam(char),x+80,y+21,0,0,0,ColorRed(),ColorGreen(),ColorBlue())
 GetStatColour(charOldTough(char),charTough(char)) 
 Outline(charTough(char),x+80,y+36,0,0,0,ColorRed(),ColorGreen(),ColorBlue())
 GetStatColour(charOldRep(char),charRep(char))
 Outline(charRep(char),x+80,y+51,0,0,0,ColorRed(),ColorGreen(),ColorBlue())
 ;allegiance
 If charHeel(char)=0 Then OutlineStraight("FACE",x+35,y+68,0,0,0,240,100,210)
 If charHeel(char)=1 Then OutlineStraight("HEEL",x+35,y+68,0,0,0,240,90,20)
 ;business data
 If game=1 And gamChar(slot)=char And screen<>18
  OutlineStraight("Bank:",x+364,y+8,0,0,0,255,180,0)
  OutlineStraight("Salary:",x+356,y+23,0,0,0,255,180,0) 
  OutlineStraight("Contract:",x+342,y+38,0,0,0,255,180,0)
  If gamBank(slot)=>0 Then Color 255,255,255 : OutlineStraight("$"+GetFigure$(gamBank(slot)),x+399,y+8,0,0,0,ColorRed(),ColorGreen(),ColorBlue())
  If gamBank(slot)<0 Then Color 200,100,100 : OutlineStraight("$"+gamBank(slot),x+399,y+8,0,0,0,ColorRed(),ColorGreen(),ColorBlue())
  OutlineStraight("$"+GetFigure$(gamSalary(slot))+" per week",x+399,y+23,0,0,0,255,255,255) 
  OutlineStraight(gamContract(slot)+" weeks",x+400,y+38,0,0,0,255,255,255)
  SetFont font0
  Color 255,180,0
  OutlineStraight("Image Rights:",x+332,y+53,0,0,0,255,180,0)
  OutlineStraight("Perform Clause:",x+322,y+63,0,0,0,255,180,0)
  OutlineStraight("Health Policy:",x+332,y+73,0,0,0,255,180,0)
  OutlineStraight("Training Policy:",x+324,y+83,0,0,0,255,180,0)
  GetClauseColour(gamClauseImage(slot))
  OutlineStraight(textClauseImage$(gamClauseImage(slot)),x+400,y+53,0,0,0,ColorRed(),ColorGreen(),ColorBlue())
  GetClauseColour(gamClausePerform(slot))
  OutlineStraight(textClausePerform$(gamClausePerform(slot)),x+400,y+63,0,0,0,ColorRed(),ColorGreen(),ColorBlue())
  GetClauseColour(gamClauseHealth(slot))
  OutlineStraight(textClauseHealth$(gamClauseHealth(slot)),x+400,y+73,0,0,0,ColorRed(),ColorGreen(),ColorBlue())
  GetClauseColour(gamClauseTrain(slot))
  OutlineStraight(textClauseTrain$(gamClauseTrain(slot)),x+400,y+83,0,0,0,ColorRed(),ColorGreen(),ColorBlue())
 EndIf
 ;titles
 If fedChampTag1(fed)=char Or fedChampTag2(fed)=char Then DrawImage gBeltIcon(3),x-115,y+59
 If fedChampInter(fed)=char Then DrawImage gBeltIcon(2),x-117,y+57
 If fedChampWorld(fed)=char Then DrawImage gBeltIcon(1),x-116,y+55
 SetFont font1
EndIf ;if char>0
End Function

;GET STAT COLOUR
Function GetStatColour(old,current)
 Color 255,255,255
 If game=1 And old<current Then Color 100,220,100
 If game=1 And old>current Then Color 220,100,100
End Function

;GET CLAUSE COLOUR
Function GetClauseColour(clause)
 Color 255,255,255
 If clause=0 Then Color 220,100,100
 If clause=2 Then Color 100,220,100
End Function

;DRAW OPTION BOX
Function DrawBox(box,x,y,size,width)
 If size=0 Then extra=2 : hotspot=65
 If size=1 Then extra=0 : hotspot=90
 ;hotspot
 If box=>0 And foc<>99 And MouseX()=>x-hotspot And MouseX()<(x+hotspot)+width And MouseY()=>y-10 And MouseY()<y+10 Then foc=box
 If screen=16 Then slot=foc
 ;left box (red)
 If foc=box Or box=-1 Then DrawImage gMenuBox(1+extra),x,y Else DrawImage gMenuBox(2+extra),x,y
 ;right box (grey)
 If width>0
  x=x+width
  If foc=box Or box=-1 Then DrawImage gMenuBox(5+extra),x,y Else DrawImage gMenuBox(6+extra),x,y
 EndIf
 ;editor warnings
 If foc=box And screen=2
  If page=1 
   If blockData=1 And foc>1 And (foc<14 Or foc>18) And foc<19 Then warning$="(This value is beyond your control)" : warnX=x-(width/2) : warnY=y+13
   If blockStats=1 And ((foc=>4 And foc=<10) Or foc=12 Or foc=13) Then warning$="(This value is beyond your control)" : warnX=x-(width/2) : warnY=y+13
   If blockImage=1 And (foc=1 Or foc=15 Or foc=16 Or foc=17 Or foc=18) Then warning$="(This value is beyond your control)" : warnX=x-(width/2) : warnY=y+13
   If game=1 And foc=14 And charManager(0)>0 Then warning$="(Managers take 10% of salary)" : warnX=x-(width/2) : warnY=y+13
   If fed=7 And foc=17 Then warning$="(The school has no light equipment)" : warnX=x-(width/2) : warnY=y+13
  EndIf
  If page=>2 And page=<4
   If blockImage=1 And foc<14 Then warning$="(Your image is beyond your control)" : warnX=x-(width/2) : warnY=y+13
   If blockData=1 And foc=2 Then warning$="(This value is beyond your control)" : warnX=x-(width/2) : warnY=y+13
  EndIf
  If page=5
   If blockMoves=1 And foc<32 
    warning$="(Training regime isn't good enough)" : warnX=x-(width/2) : warnY=y+13
    If gamVariable(slot)=20 Then warning$="(Moves are under investigation!)"
   EndIf
  EndIf
 EndIf
End Function

;DRAW OPTION TEXT
Function DrawOption(box,x,y,scriptA$,scriptB$,width)
 ;left text
 If foc=box Or box=-1 Then Color 200,0,0 Else Color 100,0,0
 Text x,y,scriptA$,1,1
 ;right text
 If width>0
  If foc=box Or box=-1 Then Color 75,75,75 Else Color 0,0,0
  Text x+width,y,scriptB$,1,1 
 EndIf
End Function

;CALCULATE 1'000'000 FIGURE
Function GetFigure$(value)
  minus=0
  If value<0 Then minus=1 : value=value-(value*2)
  ;get segments
  hundreds=0 : thousands=0 : millions=0
  millions=value/1000000
  If millions<0 Then millions=0
  thousands=(value-(millions*1000000))/1000
  If thousands<0 Then thousands=0
  hundreds=value-((millions*1000000)+(thousands*1000))
  If hundreds<0 Then hundreds=0
  ;piece together
  hun$=hundreds
  If thousands>0 Then tho$=thousands Else tho$=""
  If millions>0 Then mil$=millions Else mil$=""
  If (thousands>0 Or millions>0) Then hun$="'"+hundreds
  If (thousands>0 Or millions>0) And hundreds<100 Then hun$="'0"+hundreds
  If (thousands>0 Or millions>0) And hundreds<10 Then hun$="'00"+hundreds
  If millions>0 Then tho$="'"+thousands
  If millions>0 And thousands<100 Then tho$="'0"+thousands
  If millions>0 And thousands<10 Then tho$="'00"+thousands
  ;return
  If minus=0 Then figure$=mil$+tho$+hun$ 
  If minus=1 Then figure$="-"+mil$+tho$+hun$
  Return figure$
End Function

;CALCULATE HEIGHT IN FEET & INCHES
Function GetHeight$(value)
 feet=value/12
 inches=value-(feet*12)
 ft$=(feet+5)+"'"
 in$=inches+"''"
 figure$=ft$+in$
 Return figure$
End Function

;LOADING GAME SCREEN
Function Loading(cyc)
  Cls
  TileImage gTile
  DrawImage gLogo1,rX#(400),rY#(225)
  DrawImage gVs,rX#(400),rY#(420)
  SetFont font3
  Outline("Please Wait",rX#(400),rY#(490),90,40,90,230,185,195)
  ;portraits
  If cyc>0
   If no_wrestlers>6 Then spacing=50 Else spacing=100
   If matchTeams=<0 Then x=(400+(spacing/2))-(no_wrestlers*(spacing/2))
   For count=1 To cyc
    If matchTeams>0
     If count=<no_wrestlers/2 Then x=390-(45*count) 
     If count>no_wrestlers/2 Then x=410+(45*(count-(no_wrestlers/2)))
    EndIf
    ;If no_refs>0 And count=no_wrestlers+1 Then DrawImage charPhoto(pChar(count)),rX#(400),rY#(410)
    If count=<no_wrestlers Then DrawImage charPhoto(pChar(count)),rX#(x),rY#(400)
    x=x+spacing
   Next
  EndIf
End Function

;LOADING DISPLAY
Function Loader(header$,script$)
If screen=-1
 Color 0,0,0 : Rect 313,509,165,49,1
 Color 30,30,30 : Rect 313,509,165,49,0
 SetFont font3
 Outline(header$,396,525,90,40,90,230,185,195)
 SetFont font1
 Outline(script$,396,545,60,60,90,240,240,245)
 Flip
Else
 Cls
  TileImage gTile
  DrawImage gLogo1,rX#(400),rY#(275)
  SetFont font3
  Outline(header$,rX#(400),rY#(425),90,40,90,230,185,195)
  SetFont font2
  Outline(script$,rX#(400),rY#(450),60,60,90,240,240,245)
 Flip
EndIf
End Function

;GET SCREENSHOT
Function GetShot()   
 PlaySound sCamera
 screenshot = CreateImage(GraphicsWidth(),GraphicsHeight())
 GrabImage screenshot,GraphicsWidth()/2,GraphicsHeight()/2
 tmp = MilliSecs()/10
 If game=0 And screen<>27 Then SaveImage(screenshot,"Photo Album/Exhibition -" + tmp + ".bmp")
 If game=1 And screen<>27 Then SaveImage(screenshot,"Photo Album/"+charName$(gamChar(slot))+" ("+Left$(textMonth$(gamMonth(slot)),3)+" "+gamYear(slot)+") -"+ tmp + ".bmp")
 If screen=27 Then SaveImage(screenshot,"Photo Album/Hall of Fame -" + tmp + ".bmp")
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