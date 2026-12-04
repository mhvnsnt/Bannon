;--------------------- MDICKIE SHOW MENU SCREENS -----------------------------

;RESTORE SAVED DATA
Function RestoreData()
 ;no chars
 filein=ReadFile("data/chars.dat")
  no_chars=ReadInt(filein)
 CloseFile(filein)
 ;boxed game check!!!
 filein=ReadFile("data/worldpivot.dat")
  void=ReadInt(filein)
 CloseFile(filein)
 ;load characters
 LoadChars()
 ;photos
 LoadPhotos()
 ;options
 RestoreOptions()
 RestoreControls()
 ;ratings progress
 RestoreProgress()
End Function

;LOAD PHOTOS
Function LoadPhotos()
 For loader=1 To no_chars
  charPhoto(loader)=LoadImage("data/portraits/photo"+loader+".bmp")
  MaskImage charPhoto(loader),25,5,5 
  charThumbnail(loader)=LoadImage("data/miniatures/photo"+loader+".bmp")
  MaskImage charThumbnail(loader),25,5,5 
 Next 
End Function

;RESTORE OPTIONS
Function RestoreOptions()
 filein=ReadFile("data/config.dat")
  optDiff=ReadInt(filein)
  optHealth=ReadInt(filein)
  optHost=ReadInt(filein)
  optMeters=ReadInt(filein)
  optBlood=ReadInt(filein)
  optLimbs=ReadInt(filein)
  optCensor=ReadInt(filein) : optCensor=1 ;FORCED CENSOR
  optSubtitles=ReadInt(filein)
  optFX=ReadInt(filein)
  optVideo=ReadInt(filein)
  optDetail=ReadInt(filein)
  optRes=ReadInt(filein)
 CloseFile(filein)
End Function

;SAVE OPTIONS
Function SaveOptions()
 fileout=WriteFile("data/config.dat")
  WriteInt fileout,optDiff
  WriteInt fileout,optHealth
  WriteInt fileout,optHost
  WriteInt fileout,optMeters
  WriteInt fileout,optBlood
  WriteInt fileout,optLimbs
  WriteInt fileout,optCensor
  WriteInt fileout,optSubtitles
  WriteInt fileout,optFX
  WriteInt fileout,optVideo
  WriteInt fileout,optDetail
  WriteInt fileout,optRes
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

;RESTORE PROGRESS
Function RestoreProgress()
 filein=ReadFile("data/progress.dat")
  For count=1 To 3
   gamActive(count)=ReadInt(filein)
   gamRating(count)=ReadInt(filein)
   gamLives(count)=ReadInt(filein)
   gamTopic(count)=ReadInt(filein)
   For cyc=1 To 31
    gamPlayed(count,cyc)=ReadInt(filein)
   Next
  Next
  For count=1 To no_promos
   promoUnlocked(count)=ReadInt(filein)
  Next
  completed=ReadInt(filein)
 CloseFile(filein)
End Function

;SAVE PROGRESS
Function SaveProgress()
 fileout=WriteFile("data/progress.dat")
  For count=1 To 3
   WriteInt fileout,gamActive(count)
   WriteInt fileout,gamRating(count)
   WriteInt fileout,gamLives(count)
   WriteInt fileout,gamTopic(count)
   For cyc=1 To 31
    WriteInt fileout,gamPlayed(count,cyc)
   Next
  Next
  For count=1 To no_promos
   WriteInt fileout,promoUnlocked(count)
  Next
  WriteInt fileout,completed
 CloseFile(fileout)
End Function

;////////////////////// 1. TITLES /////////////////////////////
Function Titles()
;apply arcade option
If optArcade=0 Then keyEscape=1 : keyProceed=28
If optArcade=1 Then keyEscape=3 : keyProceed=2
;check promo status
promoUnlocked(0)=1 : promoUnlocked(34)=1
If PromosUnlocked()=>32 Then promoUnlocked(32)=1 : promoUnlocked(33)=1 : promoUnlocked(35)=1
;load characters
LoadChars()
ChannelVolume chSong,1
grate=30
;FPS
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
keytim=0 : go=0 : gotim=0 : foc=1 : pitcher=32000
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
	
	If keytim=0
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=6 : PlaySound sMenuSelect
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=6 : PlaySound sMenuSelect
	 ;reset!
	 If KeyDown(29) And KeyDown(19)
	  keytim=10 : PlaySound sTrash
	  For count=1 To no_promos
	   promoUnlocked(count)=0
	  Next
	  promoUnlocked(0)=1 : promoUnlocked(34)=1 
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
;BOXES
y=370 : x=400
For box=1 To 6
 If box=6 Then y=525
 If foc=box Then Color 155,0,0 Else Color 100,0,0
 Rect x-90,y-8,180,17,1
 If foc=box Then Color 255,0,0 Else Color 150,0,0
 Rect x-90,y-8,180,17,0
 y=y+30
Next
;TEXT
SetFont font1
If foc=1 Color 255,150,0 Else Color 155,155,155
Text 400,370,"SEASON",1,1
If foc=2 Color 255,150,0 Else Color 155,155,155
Text 400,400,"REHEARSAL",1,1
If foc=3 Color 255,150,0 Else Color 155,155,155
Text 400,430,"MAKE-OVER",1,1
If foc=4 Color 255,150,0 Else Color 155,155,155
Text 400,460,"OPTIONS",1,1	
If foc=5 Color 255,150,0 Else Color 155,155,155
Text 400,490,"CREDITS",1,1
If foc=6 Color 255,150,0 Else Color 155,155,155
Text 400,525,"QUIT",1,1	
;version
Outline("Version 1.3",60,25,20,20,50,60,60,70)
;inst
SetFont font1
Color 85,85,85
Text 400,580,"UP/DOWN=Select option, ENTER=Proceed, ESC=Quit",1,1

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()

Wend
If go=1 And foc=6 Then go=-1
If go=-1 Then screen=15 : PlaySound sMenuBack
If go=1
 PlaySound sMenuGo
 If foc=1 Then screen=12 : game=1
 If foc=2 Then screen=9 : game=0
 If foc=3 Then screen=7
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
keytim=0 : go=0 : gotim=0 : scroll#=0 : pitcher#=8000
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
	;call pitch
	;If gotim=25 And completed=1 Then chCalls=PlaySound(sCalls) : ChannelVolume chSong,0.1
	If gotim=25 Then chCalls=PlaySound(sCalls) : ChannelVolume chSong,0.1 
	If gotim>25 And ChannelPlaying(chCalls)>0
     If KeyDown(203) Or JoyX()=-1 Then pitcher#=pitcher#-60
	 If KeyDown(205) Or JoyX()=1 Then pitcher#=pitcher#+60	
	 If KeyDown(57) Or JoyDown(2) Then pitcher#=8000
 	 If pitcher#<5000 Then pitcher#=5000
     ChannelPitch chCalls,pitcher#
    EndIf
	;scroller
	If gotim>50
	 scroll#=scroll#-0.5
	 If KeyDown(200) Or JoyY()=-1 Then scroll#=scroll#-3.5
	 If KeyDown(208) Or JoyY()=1 Then scroll#=scroll#+4
	 If scroll#<-1700 Then scroll#=575
	 If scroll#>575 Then scroll#=-1700
	EndIf
	
UpdateWorld
Next
RenderWorld tween#

;DISPLAY
TileImage gTile
DrawImage gLogo1,400,200+scroll#
;DrawImage gMDickie2,100,560
;DrawImage gMDickie2,700,560
;TEXT
SetFont font2
Outline("CONCEPT",400,400+scroll#,100,50,0,255,255,100)
Outline("© Mat Dickie 2003",400,425+scroll#,60,60,60,250,250,250)
Outline("GAME DESIGN",400,475+scroll#,100,50,0,255,220,0)
Outline("Mat Dickie",400,500+scroll#,60,60,60,250,250,250)
Outline("PROGRAMMING",400,550+scroll#,100,50,0,255,190,0)
Outline("Mat Dickie",400,575+scroll#,60,60,60,250,250,250)
Outline("2D GRAPHICS",400,625+scroll#,100,50,0,255,165,0)
Outline("Mat Dickie",400,650+scroll#,60,60,60,250,250,250)
Outline("3D MODELING",400,700+scroll#,100,50,0,255,140,0)
Outline("Mat Dickie",400,725+scroll#,60,60,60,250,250,250)
Outline("SOUND FX",400,775+scroll#,100,50,0,255,115,0)
Outline("Mat Dickie",400,800+scroll#,60,60,60,250,250,250)
Outline("MUSIC",400,850+scroll#,100,50,0,255,90,0)
Outline("Mat Dickie",400,875+scroll#,60,60,60,250,250,250)
Outline("SCRIPT WRITING",400,925+scroll#,100,40,0,220,65,0)
Outline("Mat Dickie",400,950+scroll#,60,60,60,250,250,250)
Outline("VOICE ACTING",400,1000+scroll#,100,20,0,200,40,0)
Outline("Mat Dickie",400,1025+scroll#,60,60,60,250,250,250)
Outline("PUBLISHING",400,1075+scroll#,90,0,0,180,0,0)
Outline("Mat Dickie",400,1100+scroll#,60,60,60,250,250,250)
Outline("SPECIAL THANKS",400,1150+scroll#,60,0,0,150,0,0)
Outline("To all the haters, critics, and sceptics.",400,1175+scroll#,60,60,60,250,250,250)
Outline("Proving you wrong is my greatest inspiration!",400,1200+scroll#,60,60,60,250,250,250)
Outline("Keep playing your position...",400,1225+scroll#,60,60,60,250,250,250)
Outline("ALSO AVAILABLE",400,1350+scroll#,60,60,100,180,180,210)
Outline("'Federation Booker'",400,1375+scroll#,60,60,60,250,250,250)
SetFont font1
Outline("The world's first EVER graphical wrestling management sim!",400,1392+scroll#,60,60,60,250,250,250)
SetFont font2
Outline("MERCHANDISE",400,1445+scroll#,60,60,100,180,180,210)
Outline("As seen in the games!",400,1470+scroll#,60,60,60,250,250,250)
Outline("Available from the MDickie MPorium:",400,1495+scroll#,60,60,60,250,250,250)
Outline("http://www.cafeshops.com/mdickie",400,1520+scroll#,60,60,60,250,250,250)
Outline("WEBSITE",400,1570+scroll#,60,60,100,180,180,210)
Outline("http://www.MDickie.com",400,1595+scroll#,60,60,60,250,250,250)
SetFont font1
Outline("Your #1 source for news, previews, secrets, and mods...",400,1612+scroll#,60,60,60,250,250,250)
SetFont font2
Outline("CONTACT",400,1665+scroll#,60,60,100,180,180,210)
Outline("Mat@MDickie.com",400,1690+scroll#,60,60,60,250,250,250)

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()

Wend
PlaySound sMenuGo
If ChannelPlaying(chCalls)>0 Then StopChannel chCalls
screen=1
End Function

;////////////////////// 15. OUTRO /////////////////////////////
Function Outro()
Loader()
ChannelVolume chSong,0.3
gWarning=LoadImage("gfx\warning.jpg")
gFinal=LoadImage("gfx\final.bmp")
MaskImage gFinal,255,0,255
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
	 If KeyDown(keyEscape) Or KeyDown(keyProceed) Or KeyDown(2) Or KeyDown(3) Or JoyDown(1) Then go=1
	EndIf
	If gotim>300 Then go=1
	
UpdateWorld
Next
RenderWorld tween#

;DISPLAY
TileImage gTile
DrawImage gWarning,400,230
DrawImage gFinal,120,50
;text
SetFont font3
Outline("All of the guests on The MDickie Show",400,455,60,60,70,220,220,225)
Outline("are deeply disturbed human beings...",400,485,60,60,70,220,220,225)
Outline("DO NOT ATTEMPT TO IMITATE THEIR ACTIONS",400,520,100,0,0,200,0,0)
Outline("AND DO NOT TAKE THEIR VIEWS SERIOUSLY!",400,550,100,0,0,180,0,0)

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
	 If KeyDown(keyProceed) Or JoyDown(1) 
	  If foc=>13 And keytim=0 Then go=1 Else foc=15 : keytim=10
	 EndIf
	EndIf
	
	If keytim=0
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=6 : PlaySound sMenuSelect
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=6 : PlaySound sMenuSelect
	 If foc>15 Then foc=1
	 If foc<1 Then foc=15
	 If KeyDown(203) Or JoyXDir()=-1
	  keytim=6 : PlaySound sMenuBrowse
	  If foc=1 Then optDiff=optDiff-1
	  If foc=2 Then optHealth=optHealth-1
	  If foc=3 Then optHost=optHost-1
	  If foc=4 Then optMeters=optMeters-1
	  If foc=5 Then optBlood=optBlood-1
	  If foc=6 Then optLimbs=optLimbs-1
	  If foc=7 Then optCensor=optCensor-1
	  If foc=8 Then optSubtitles=optSubtitles-1
	  If foc=9 Then optFX=optFX-1
	  If foc=10 Then optVideo=optVideo-1
	  If foc=11 Then optDetail=optDetail-1
	  If foc=12 Then optRes=optRes-1
	 EndIf
	 If KeyDown(205) Or JoyXDir()=1
	  keytim=6 : PlaySound sMenuBrowse
	  If foc=1 Then optDiff=optDiff+1
	  If foc=2 Then optHealth=optHealth+1
	  If foc=3 Then optHost=optHost+1
	  If foc=4 Then optMeters=optMeters+1
	  If foc=5 Then optBlood=optBlood+1
	  If foc=6 Then optLimbs=optLimbs+1
	  If foc=7 Then optCensor=optCensor+1
	  If foc=8 Then optSubtitles=optSubtitles+1
	  If foc=9 Then optFX=optFX+1
	  If foc=10 Then optVideo=optVideo+1
	  If foc=11 Then optDetail=optDetail+1
	  If foc=12 Then optRes=optRes+1
	 EndIf
	EndIf
	;limits
	If optDiff>6 Then optDiff=6
	If optDiff<0 Then optDiff=0
	If optHealth<0 Then optHealth=0
	If optHealth>2 Then optHealth=2
	If optHost<0 Then optHost=1
	If optHost>1 Then optHost=0
	If optMeters<0 Then optMeters=1
	If optMeters>1 Then optMeters=0
	If optBlood<0 Then optBlood=1
	If optBlood>1 Then optBlood=0
	If optLimbs<0 Then optLimbs=1
	If optLimbs>1 Then optLimbs=0
	If optCensor<0 Then optCensor=1
	If optCensor>1 Then optCensor=0
	optCensor=1 
	If optSubtitles<0 Then optSubtitles=3
	If optSubtitles>3 Then optSubtitles=0
	If optFX<0 Then optFX=0
	If optFX>2 Then optFX=2
	If optVideo<0 Then optVideo=0
	If optVideo>2 Then optVideo=2
	If optDetail<0 Then optDetail=0
	If optDetail>2 Then optDetail=2
	If optRes<0 Then optRes=0
	If optRes>4 Then optRes=4
	
UpdateWorld
Next
RenderWorld tween#

;DISPLAY
TileImage gTile
DrawImage gLogo2,400,90
;TEXT
SetFont font1
DrawBox(1,310,160,90,1)
If foc=1 Color 255,150,0 Else Color 155,155,155
Text 310,160,"Difficulty",1,1
If foc=1 Color 255,255,255 Else Color 155,155,155
If optDiff=0 Then Text 495,160,"Very Easy",1,1
If optDiff=1 Then Text 495,160,"Easy",1,1
If optDiff=2 Then Text 495,160,"Average",1,1
If optDiff=3 Then Text 495,160,"Hard",1,1
If optDiff=4 Then Text 495,160,"Very Hard",1,1
If optDiff=5 Then Text 495,160,"Award Winning!",1,1
If optDiff=6 Then Text 495,160,"Handicapped!",1,1
DrawBox(2,310,185,90,1)
If foc=2 Color 255,150,0 Else Color 155,155,155
Text 310,185,"Fight Length",1,1
If foc=2 Color 255,255,255 Else Color 155,155,155
If optHealth=0 Then Text 495,185,"Short",1,1
If optHealth=1 Then Text 495,185,"Normal",1,1
If optHealth=2 Then Text 495,185,"Long",1,1
DrawBox(3,310,210,90,1)
If foc=3 Color 255,150,0 Else Color 155,155,155
Text 310,210,"Host",1,1
If foc=3 Color 255,255,255 Else Color 155,155,155
If optHost=0 Then Text 495,210,"Automatic",1,1
If optHost=1 Then Text 495,210,"Present",1,1
DrawBox(4,310,235,90,1)
If foc=4 Color 255,150,0 Else Color 155,155,155
Text 310,235,"Health Meters",1,1
If foc=4 Color 255,255,255 Else Color 155,155,155
Text 495,235,textOnOff$(optMeters),1,1
DrawBox(5,310,265,90,1)
If foc=5 Color 255,150,0 Else Color 155,155,155
Text 310,265,"Gore",1,1
If foc=5 Color 255,255,255 Else Color 155,155,155
Text 495,265,textOnOff$(optBlood),1,1
DrawBox(6,310,290,90,1)
If foc=6 Color 255,150,0 Else Color 155,155,155
Text 310,290,"Limb Loss",1,1
If foc=6 Color 255,255,255 Else Color 155,155,155
Text 495,290,textOnOff$(optLimbs),1,1
DrawBox(7,310,315,90,1)
If foc=7 Color 255,150,0 Else Color 155,155,155
Text 310,315,"Language",1,1
If foc=7 Color 255,255,255 Else Color 155,155,155
Text 495,315,textCensor$(optCensor),1,1
DrawBox(8,310,340,90,1)
If foc=8 Color 255,150,0 Else Color 155,155,155
Text 310,340,"Subtitles",1,1
If foc=8 Color 255,255,255 Else Color 155,155,155
If optSubtitles=0 Then Text 495,340,"Off",1,1
If optSubtitles=1 Then Text 495,340,"White",1,1
If optSubtitles=2 Then Text 495,340,"Orange",1,1
If optSubtitles=3 Then Text 495,340,"Blue",1,1
DrawBox(9,310,370,90,1)
If foc=9 Color 255,150,0 Else Color 155,155,155
Text 310,370,"Particle FX",1,1
If foc=9 Color 255,255,255 Else Color 155,155,155
If optFX=0 Then Text 495,370,"None",1,1
If optFX=1 Then Text 495,370,"Spurts Only",1,1
If optFX=2 Then Text 495,370,"Spurts & Pools",1,1
DrawBox(10,310,395,90,1)
If foc=10 Color 255,150,0 Else Color 155,155,155
Text 310,395,"Video Displays",1,1
If foc=10 Color 255,255,255 Else Color 155,155,155
If optVideo=0 Then Text 495,395,"None",1,1
If optVideo=1 Then Text 495,395,"Screen Only",1,1
If optVideo=2 Then Text 495,395,"Screen & TV sets",1,1
DrawBox(11,310,420,90,1)
If foc=11 Color 255,150,0 Else Color 155,155,155
Text 310,420,"Detail",1,1
If foc=11 Color 255,255,255 Else Color 155,155,155
If optDetail=0 Then Text 495,420,"Minimal",1,1
If optDetail=1 Then Text 495,420,"Normal",1,1
If optDetail=2 Then Text 495,420,"Maximum",1,1
DrawBox(12,310,445,90,1)
If foc=12 Color 255,150,0 Else Color 155,155,155
Text 310,445,"Resolution",1,1
If foc=12 Color 255,255,255 Else Color 155,155,155
If optRes=0 Then Text 495,445,"320 x 240",1,1
If optRes=1 Then Text 495,445,"640 x 480",1,1
If optRes=2 Then Text 495,445,"800 x 600 (Default)",1,1
If optRes=3 Then Text 495,445,"1028 x 768",1,1
If optRes=4 Then Text 495,445,"1280 x 1024",1,1
DrawBox(13,400,475,90,0)
If foc=13 Color 255,150,0 Else Color 155,155,155
Text 400,475,"REDEFINE KEYBOARD",1,1
DrawBox(14,400,500,90,0)
If foc=14 Color 255,150,0 Else Color 155,155,155
Text 400,500,"REDEFINE GAMEPAD",1,1
DrawBox(15,400,530,90,0)
If foc=15 Color 255,150,0 Else Color 155,155,155
Text 400,530,"SAVE & EXIT",1,1
;inst
SetFont font1
Color 85,85,85
Text 400,580,"UP/DOWN=Select option, LEFT/RIGHT=Change value, ENTER=Proceed, ESC=Exit",1,1

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()

Wend
If go=-1 Then screen=1 : PlaySound sMenuBack
If go=1
 PlaySound sMenuGo
 If foc=13 Then screen=5
 If foc=14 Then screen=14
 If foc=15 ;save and exit
  SaveOptions()
  screen=1
 EndIf
EndIf
End Function

;////////////////////// 5. REDEFINE KEYS /////////////////////////////
Function RedefineKeys()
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
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
    gotim=gotim+1
	If gotim>20 
	 If KeyDown(keyEscape) Then go=-1
	 If KeyDown(keyProceed) Or JoyDown(1) 
	  If foc=9 And keytim=0 Then go=1 
	 EndIf
	EndIf
	
	If keytim=0
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=6 : PlaySound sMenuSelect
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=6 : PlaySound sMenuSelect
	 If foc>9 Then foc=1
	 If foc<1 Then foc=9
	 If KeyDown(keyProceed) Or JoyDown(1)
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
DrawImage gLogo2,400,90
;TEXT
SetFont font1
DrawBox(1,310,180,90,1)
If foc=1 Color 255,150,0 Else Color 155,155,155
Text 310,180,"Run",1,1
If foc=1 Color 255,255,255 Else Color 155,155,155
Text 495,180,Key$(keyRun),1,1
DrawBox(2,310,205,90,1)
If foc=2 Color 255,150,0 Else Color 155,155,155
Text 310,205,"Pick Up",1,1
If foc=2 Color 255,255,255 Else Color 155,155,155
Text 495,205,Key$(keyPick),1,1
DrawBox(3,310,230,90,1)
If foc=3 Color 255,150,0 Else Color 155,155,155
Text 310,230,"Focus Switch",1,1
If foc=3 Color 255,255,255 Else Color 155,155,155
Text 495,230,Key$(keySwitch),1,1
DrawBox(4,310,255,90,1)
If foc=4 Color 255,150,0 Else Color 155,155,155
Text 310,255,"Attack",1,1
If foc=4 Color 255,255,255 Else Color 155,155,155
Text 495,255,Key$(keyAttack),1,1
DrawBox(5,310,280,90,1)
If foc=5 Color 255,150,0 Else Color 155,155,155
Text 310,280,"Grapple",1,1
If foc=5 Color 255,255,255 Else Color 155,155,155
Text 495,280,Key$(keyGrab),1,1
DrawBox(6,310,305,90,1)
If foc=6 Color 255,150,0 Else Color 155,155,155
Text 310,305,"Taunt",1,1
If foc=6 Color 255,255,255 Else Color 155,155,155
Text 495,305,Key$(keyTaunt),1,1
DrawBox(7,310,335,90,1)
If foc=7 Color 255,150,0 Else Color 155,155,155
Text 310,335,"Control Board",1,1
If foc=7 Color 255,255,255 Else Color 155,155,155
If optArcade=0 Then Text 495,335,"Standard",1,1
If optArcade=1 Then Text 495,335,"Arcade Machine",1,1
DrawBox(8,400,365,90,0)
If foc=8 Color 255,150,0 Else Color 155,155,155
Text 400,365,"RESTORE DEFAULTS",1,1
DrawBox(9,400,395,90,0)
If foc=9 Color 255,150,0 Else Color 155,155,155
Text 400,395,"SAVE & EXIT",1,1
;inst
SetFont font1
Color 85,85,85
Text 400,580,"UP/DOWN=Select action, ENTER=Change command, ESC=Exit",1,1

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
	 If KeyDown(keyProceed) Or JoyDown(1) 
	  If foc=8 And keytim=0 Then go=1 
	 EndIf
	EndIf
	
	If keytim=0
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=6 : PlaySound sMenuSelect
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=6 : PlaySound sMenuSelect
	 If foc>8 Then foc=1
	 If foc<1 Then foc=8
	 If KeyDown(keyProceed)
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
DrawImage gLogo2,400,90
;TEXT
SetFont font1
DrawBox(1,310,180,90,1)
If foc=1 Color 255,150,0 Else Color 155,155,155
Text 310,180,"Run",1,1
If foc=1 Color 255,255,255 Else Color 155,155,155
Text 495,180,"Button "+buttRun,1,1
DrawBox(2,310,205,90,1)
If foc=2 Color 255,150,0 Else Color 155,155,155
Text 310,205,"Pick Up",1,1
If foc=2 Color 255,255,255 Else Color 155,155,155
Text 495,205,"Button "+buttPick,1,1
DrawBox(3,310,230,90,1)
If foc=3 Color 255,150,0 Else Color 155,155,155
Text 310,230,"Focus Switch",1,1
If foc=3 Color 255,255,255 Else Color 155,155,155
Text 495,230,"Button "+buttSwitch,1,1
DrawBox(4,310,255,90,1)
If foc=4 Color 255,150,0 Else Color 155,155,155
Text 310,255,"Attack",1,1
If foc=4 Color 255,255,255 Else Color 155,155,155
Text 495,255,"Button "+buttAttack,1,1
DrawBox(5,310,280,90,1)
If foc=5 Color 255,150,0 Else Color 155,155,155
Text 310,280,"Grapple",1,1
If foc=5 Color 255,255,255 Else Color 155,155,155
Text 495,280,"Button "+buttGrab,1,1
DrawBox(6,310,305,90,1)
If foc=6 Color 255,150,0 Else Color 155,155,155
Text 310,305,"Taunt",1,1
If foc=6 Color 255,255,255 Else Color 155,155,155
Text 495,305,"Button "+buttTaunt,1,1
DrawBox(7,400,335,90,0)
If foc=7 Color 255,150,0 Else Color 155,155,155
Text 400,335,"RESTORE DEFAULTS",1,1
DrawBox(8,400,365,90,0)
If foc=8 Color 255,150,0 Else Color 155,155,155
Text 400,365,"SAVE & EXIT",1,1
;inst
SetFont font1
Color 85,85,85
Text 400,580,"UP/DOWN=Select action, ENTER=Change command, ESC=Exit",1,1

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
	 If KeyDown(keyProceed) Or JoyDown(1) 
	  If foc=6 And keytim=0 Then go=1 Else foc=6 : keytim=10
	 EndIf
	EndIf
	
	If keytim=0
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=6 : PlaySound sMenuSelect
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=6 : PlaySound sMenuSelect
	 If foc>6 Then foc=1
	 If foc<1 Then foc=6
	 If KeyDown(203) Or JoyXDir()=-1
	  keytim=6 : PlaySound sMenuBrowse
	  If foc=1 Then no_guests=no_guests-1
	  If foc=2 Then no_inters=no_inters-1
	  If foc=3 Then matchtype=matchtype-1 : keytim=8
	  If foc=4 Then teams=teams-1 : keytim=8
	  If foc=5 
	   keytim=5
	   Repeat
	    promo=promo-1
	    If promo<0 Then promo=no_promos
	   Until promoUnlocked(promo)=1
	  EndIf
	 EndIf
	 If KeyDown(205) Or JoyXDir()=1
	  keytim=6 : PlaySound sMenuBrowse
	  If foc=1 Then no_guests=no_guests+1
	  If foc=2 Then no_inters=no_inters+1
	  If foc=3 Then matchtype=matchtype+1 : keytim=8
	  If foc=4 Then teams=teams+1 : keytim=8
	  If foc=5 
	   keytim=5
	   Repeat
	    promo=promo+1
	    If promo>no_promos Then promo=0
	   Until promoUnlocked(promo)=1
	  EndIf
	 EndIf
	 If KeyDown(57) Or JoyDown(2)
	  keytim=6 : PlaySound sMenuBrowse
	  If foc=1 Then no_guests=Rnd(2,4)
	  If foc=2 Then no_inters=Rnd(0,4)
	  If foc=3 Then matchtype=Rnd(0,3) : keytim=8
	  If foc=4 Then teams=Rnd(0,1) : keytim=8
	  If foc=5 
	   keytim=5
	   Repeat
	    promo=Rnd(0,no_promos)
	   Until promoUnlocked(promo)=1
	  EndIf
	 EndIf
	 If KeyDown(14) And foc=5 Then promo=0 : keytim=5 : PlaySound sMenuSelect
	 ;all promos cheat!
	 If KeyDown(29) And KeyDown(20)
	  keytim=10 : PlaySound sCrowd(7)
	  For count=1 To no_promos
	   promoUnlocked(count)=1
	  Next
	  completed=1
	  SaveProgress()
	 EndIf
	EndIf
	If no_guests>4 Then no_guests=4
	If no_guests<2 Then no_guests=2
	If no_inters>4 Then no_inters=4
	If no_inters<0 Then no_inters=0
	If matchtype<0 Then matchtype=4
	If matchtype>4 Then matchtype=0
	If teams<0 Then teams=1
	If teams>1 Then teams=0
	If no_guests=<2 Then teams=0
	
UpdateWorld
Next
RenderWorld tween#

;DISPLAY
TileImage gTile
DrawImage gLogo2,400,90
;TEXT
SetFont font1
DrawBox(1,310,165,90,1)
If foc=1 Color 255,150,0 Else Color 155,155,155
Text 310,165,"No. Guests",1,1
If foc=1 Color 255,255,255 Else Color 155,155,155
Text 495,165,no_guests,1,1
DrawBox(2,310,190,90,1)
If foc=2 Color 255,150,0 Else Color 155,155,155
Text 310,190,"No. Intruders",1,1
If foc=2 Color 255,255,255 Else Color 155,155,155
Text 495,190,no_inters,1,1
DrawBox(3,310,305,90,1)
If foc=3 Color 255,150,0 Else Color 155,155,155
Text 310,305,"Fight Mode",1,1
If foc=3 Color 255,255,255 Else Color 155,155,155
Text 495,305,textMatch$(matchtype),1,1
DrawBox(4,310,330,90,1)
If foc=4 Color 255,150,0 Else Color 155,155,155
Text 310,330,"Format",1,1
If foc=4 Color 255,255,255 Else Color 155,155,155
Text 495,330,textTeams$(teams),1,1
If promo>0 Then DrawImage gTopic(promo),400,410 : dropper=130 Else dropper=0
DrawBox(5,310,360+dropper,90,1)
If foc=5 Color 255,150,0 Else Color 155,155,155
Text 310,360+dropper,"Topic",1,1
If foc=5 Color 255,255,255 Else Color 155,155,155
Text 495,360+dropper,promoTitle$(promo),1,1
DrawBox(6,400,390+dropper,90,0)
If foc=6 Color 255,150,0 Else Color 155,155,155
Text 400,390+dropper,"PROCEED",1,1
If PromosUnlocked()<no_promos And foc=5 Then Outline((no_promos-PromosUnlocked())+" topics left to UNLOCK!",400,372+dropper,100,50,0,255,Rnd(175,230),0)
;character diagnosis
If teams=0
 If no_guests=2 Then DrawImage gPortrait,350,247 : DrawImage gPortrait,450,247
 If no_guests=3 Then DrawImage gPortrait,300,247 : DrawImage gPortrait,400,247 : DrawImage gPortrait,500,247
 If no_guests=4 Then DrawImage gPortrait,250,247 : DrawImage gPortrait,350,247 : DrawImage gPortrait,450,247 : DrawImage gPortrait,550,247
EndIf
If teams=1
 If no_guests=3 Then DrawImage gPortrait,280,252 : DrawImage gPortrait,350,247 : DrawImage gPortrait,450,247
 If no_guests=4 Then DrawImage gPortrait,280,252 : DrawImage gPortrait,350,247 : DrawImage gPortrait,520,252 : DrawImage gPortrait,450,247
EndIf
;inst
SetFont font1
Color 85,85,85
Text 400,580,"UP/DOWN=Select option, LEFT/RIGHT=Change value, ENTER=Proceed, ESC=Exit",1,1

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()

Wend
If go=-1 Then screen=1 : PlaySound sMenuBack
If go=1 Then screen=10 : PlaySound sMenuGo
End Function

;////////////////////// 10. ARENA SETUP /////////////////////////////
Function ArenaSetup()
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
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
    gotim=gotim+1
	If gotim>20 
	 If KeyDown(keyEscape) Then go=-1
	 If KeyDown(keyProceed) Or JoyDown(1) 
	  If foc=9 And keytim=0 Then go=1 Else foc=9 : keytim=10
	 EndIf
	EndIf
	
	If keytim=0
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=6 : PlaySound sMenuSelect
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=6 : PlaySound sMenuSelect
	 If foc>9 Then foc=1
	 If foc<1 Then foc=9
	 If KeyDown(203) Or JoyXDir()=-1
	  keytim=6 : PlaySound sMenuBrowse
	  If foc=1 Then stage=stage-1
	  If foc=2 Then optAtmos=optAtmos-1
	  If foc=3 Then optCage=optCage-1
	  If foc=4 Then no_items=no_items-1 : keytim=3
	  If foc=5 Then itemSelection=itemSelection-1
	  If foc=6 Then no_weaps=no_weaps-1 : keytim=3
	  If foc=7 Then weapSelection=weapSelection-1
	  If foc=8 Then itemLayout=itemLayout-1
	 EndIf
	 If KeyDown(205) Or JoyXDir()=1
	  keytim=6 : PlaySound sMenuBrowse
	  If foc=1 Then stage=stage+1
	  If foc=2 Then optAtmos=optAtmos+1
	  If foc=3 Then optCage=optCage+1
	  If foc=4 Then no_items=no_items+1 : keytim=3
	  If foc=5 Then itemSelection=itemSelection+1
	  If foc=6 Then no_weaps=no_weaps+1 : keytim=3
	  If foc=7 Then weapSelection=weapSelection+1
	  If foc=8 Then itemLayout=itemLayout+1
	 EndIf
	 If KeyDown(57) Or JoyDown(2)
	  keytim=6 : PlaySound sMenuBrowse
	  If foc=1 Then stage=Rnd(1,no_stages)
	  If foc=2 Then optAtmos=Rnd(0,0)
	  If foc=3 Then optCage=Rnd(0,1)
	  If foc=4 Then no_items=Rnd(0,itemLim) : keytim=3
	  If foc=5 Then itemSelection=Rnd(0,items_available+3)
	  If foc=6 Then no_weaps=Rnd(0,weapLim) : keytim=3
	  If foc=7 Then weapSelection=Rnd(0,weaps_available+2)
	  If foc=8 Then itemLayout=Rnd(0,5)
	 EndIf
	EndIf
	If stage<1 Then stage=no_stages
	If stage>no_stages Then stage=1
	If optAtmos<0 Then optAtmos=9
	If optAtmos>9 Then optAtmos=0
	If optCage<0 Then optCage=1
	If optCage>1 Then optCage=0
	If matchtype=3 Then optCage=0
	If no_items<0 Then no_items=0
	If no_items>itemLim Then no_items=itemLim
	If itemSelection<0 Then itemSelection=items_available+3
	If itemSelection>items_available+3 Then itemSelection=0
	If no_weaps<0 Then no_weaps=0
	If no_weaps>weapLim Then no_weaps=weapLim
	If weapSelection<0 Then weapSelection=weaps_available+2
	If weapSelection>weaps_available+2 Then weapSelection=0 
	If itemLayout<0 Then itemLayout=5
	If itemLayout>5 Then itemLayout=0 
	
UpdateWorld
Next
RenderWorld tween#

;DISPLAY
TileImage gTile
DrawImage gLogo2,400,90
;TEXT
SetFont font1
DrawBox(1,310,165,90,1)
If foc=1 Color 255,150,0 Else Color 155,155,155
Text 310,165,"Arena",1,1
If foc=1 Color 255,255,255 Else Color 155,155,155
Text 495,165,textArena$(stage),1,1
DrawBox(2,310,190,90,1)
If foc=2 Color 255,150,0 Else Color 155,155,155
Text 310,190,"Atmosphere",1,1
If foc=2 Color 255,255,255 Else Color 155,155,155
Text 495,190,textAtmos$(optAtmos),1,1
DrawBox(3,310,215,90,1)
If foc=3 Color 255,150,0 Else Color 155,155,155
Text 310,215,"Cage",1,1
If foc=3 Color 255,255,255 Else Color 155,155,155
Text 495,215,textOnOff$(optCage),1,1
DrawImage gStage(stage),400,302
If optCage=1 Then DrawImage gStage(0),400,302
DrawBox(4,310,390,90,1)
If foc=4 Color 255,150,0 Else Color 155,155,155
Text 310,390,"No. Items",1,1
If foc=4 Color 255,255,255 Else Color 155,155,155
Text 495,390,no_items,1,1
DrawBox(5,310,415,90,1)
If foc=5 Color 255,150,0 Else Color 155,155,155
Text 310,415,"Item Selection",1,1
If foc=5 Color 255,255,255 Else Color 155,155,155
Text 495,415,textItems$(itemSelection),1,1
DrawBox(6,310,440,90,1)
If foc=6 Color 255,150,0 Else Color 155,155,155
Text 310,440,"No. Weapons",1,1
If foc=6 Color 255,255,255 Else Color 155,155,155
Text 495,440,no_weaps,1,1
DrawBox(7,310,465,90,1)
If foc=7 Color 255,150,0 Else Color 155,155,155
Text 310,465,"Weapon Selection",1,1
If foc=7 Color 255,255,255 Else Color 155,155,155
Text 495,465,textWeaps$(weapSelection),1,1
DrawBox(8,310,490,90,1)
If foc=8 Color 255,150,0 Else Color 155,155,155
Text 310,490,"Item Layout",1,1
If foc=8 Color 255,255,255 Else Color 155,155,155
Text 495,490,textLayout$(itemLayout),1,1
DrawBox(9,400,525,90,0)
If foc=9 Color 255,150,0 Else Color 155,155,155
Text 400,525,"PROCEED",1,1
;inst
SetFont font1
Color 85,85,85
Text 400,580,"UP/DOWN=Select option, LEFT/RIGHT=Change value, ENTER=Proceed, ESC=Exit",1,1

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()

Wend
If go=-1 Then screen=9 : PlaySound sMenuBack
If go=1 Then screen=6 : PlaySound sMenuGo
End Function

;////////////////////// 6/7. CHARACTER SELECT /////////////////////////////
Function CharSelect(task) ;(0=for play, 1=edit)
;FPS
period=1000/FPS
time=MilliSecs()-period
ChannelPitch chSong,25000
;MAIN LOOP
no_plays=(no_guests+no_inters)
needed=no_guests
If optHost=1 Then no_plays=no_plays+1 : needed=needed+1
If task=1 Then no_plays=1 : needed=1
chosen=0
For cyc=1 To no_plays
 pChar(cyc)=0
 pControl(cyc)=0
Next
For cyc=1 To no_chars
 charSelected(cyc)=-1
Next
If task=1 And charfoc>0 Then foc=charfoc Else foc=1
charSource=0 : scroller=0 : scrollT=0
keytim=0 : go=0 : gotim=0 : legendTim=0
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
	 If KeyDown(keyProceed) Or JoyDown(1) 
	  If foc=0 And chosen=needed Then go=1
	  If needed=1 Then go=1
	  If needed=1 And foc=<no_defaults And PromosUnlocked()<no_promos Then go=0 ;completion block
	 EndIf
	EndIf
	
	;keys and pad gone?
	keysSelected=0 : padSelected=0
	For cyc=1 To no_chars
	 If charSelected(cyc)=1 Then keysSelected=1
	 If charSelected(cyc)=2 Then padSelected=1
	Next
	
	;configure
	If keytim=0 And gotim>20
	 If KeyDown(203) Or JoyXDir()=-1
	  foc=foc-1
	  If keytim=0 Then keytim=6 : PlaySound sMenuSelect
	 EndIf
	 If KeyDown(205) Or JoyXDir()=1
	  foc=foc+1
	  If keytim=0 Then keytim=6 : PlaySound sMenuSelect
	 EndIf
	 If KeyDown(200) Or JoyYDir()=-1
	  foc=foc-7
	  If keytim=0 Then keytim=6 : PlaySound sMenuSelect
	 EndIf
	 If KeyDown(208) Or JoyYDir()=1
	  foc=foc+7
	  If keytim=0 Then keytim=6 : PlaySound sMenuSelect
	 EndIf
	 If task=0 And (KeyDown(57) Or JoyDown(2))
	  keytim=6 : PlaySound sMenuSelect
	  If chosen=needed Then foc=0 Else foc=Rnd(1,no_chars)
	 EndIf
	 If task=0
	  If chosen=needed
	   If foc>no_chars Then foc=0
	   If foc<0 Then foc=no_chars
	  Else
	   If foc>no_chars Then foc=1
	   If foc<1 Then foc=no_chars
	  EndIf
	 EndIf
	 If task=1
	  If no_chars=charLimit
	   If foc>no_chars Then foc=1
	   If foc<1 Then foc=no_chars
	  Else
	   If foc>no_chars+1 Then foc=1
	   If foc<1 Then foc=no_chars+1
	  EndIf
	 EndIf
	 ;select
	 If KeyDown(keyProceed) Or JoyDown(1)
	  If foc>0
	   keytim=10 : PlaySound sMenuBrowse : legendTim=50
	   For count=1 To needed
	    If pChar(count)=0 And charSelected(foc)=-1 Then pChar(count)=foc : Exit
	   Next
	   If chosen<needed Or charSelected(foc)>-1
	    charSelected(foc)=charSelected(foc)+1
	    If charSelected(foc)=1 And keysSelected=1 Then charSelected(foc)=2
	    If charSelected(foc)=2 And padSelected=1 Then charSelected(foc)=-1
	   EndIf
	  EndIf
	 EndIf
	 ;cloning
	 If task=1
	  If (KeyDown(57) Or JoyDown(2)) And foc=<no_chars And charSource=0 Then charSource=foc : PlaySound sMicImpact : keytim=6
	  If (KeyDown(57) Or JoyDown(2)) And charSource=foc And keytim=0 Then charSource=0 : PlaySound sMenuBack : keytim=6
	  If (KeyDown(57) Or JoyDown(2)) And charSource>0 And charSource<>foc And keytim=0
	    PlaySound sMenuGo : keytim=6
	    ;SetFont font3
        ;Outline("Copying "+charName$(charSource)+" to "+charName$(foc)+"...",400,300,0,0,0,255,100,0)
        ;Flip
        CopyChar(charSource,foc)
        charPhoto(foc)=CopyImage(charPhoto(charSource)) 
        SaveImage(charPhoto(foc),"data/portraits/photo"+foc+".bmp")
        charThumbnail(foc)=CopyImage(charThumbnail(charSource)) 
        SaveImage(charThumbnail(foc),"data/miniatures/photo"+foc+".bmp")
        charSource=0 
        ;increment roster?
        If foc=no_chars+1
 	     no_chars=no_chars+1
         If no_chars>charLimit Then no_chars=charLimit
	     fileout=WriteFile("data/chars.dat")
	      WriteInt fileout,no_chars
	     CloseFile(fileout)
        EndIf
        SaveChars()
	  EndIf
	 EndIf
	 ;reset character count!
	 If KeyDown(29) And KeyDown(19)
	  keytim=10 : PlaySound sTrash
	  no_chars=no_defaults ;REMOVE!!!
	  If no_chars>41 Then no_chars=41
	  fileout=WriteFile("data/chars.dat")
       WriteInt fileout,no_chars
      CloseFile(fileout)
      If foc>no_chars Then foc=no_chars
	 EndIf
	EndIf ;if keytim=0
	;CHECKS
	;count selections
	chosen=0
	For cyc=1 To no_chars
	 If charSelected(cyc)=>0 Then chosen=chosen+1 
	Next
	;cycle control method
	If charSelected(foc)>2 Then charSelected(foc)=-1 
	;deselect character
	For count=1 To needed
	 If charSelected(pChar(count))=-1 Then pChar(count)=0 
	 pControl(count)=charSelected(pChar(count))
	Next
	
	;scroller
	If task=1 Then roster=no_chars+1 Else roster=no_chars
	If roster>charLimit Then roster=charLimit
	If foc<36 Or roster<43 Then scrollT=0
	If foc=>36 And roster=>43 Then scrollT=-67
	If foc=>43 And roster=>50 Then scrollT=-134
	If gotim=<1 Then scroller=scrollT
	If scroller<scrollT Then scroller=scroller+5
	If scroller>scrollT Then scroller=scroller-5
	
UpdateWorld
Next
RenderWorld tween#

TileImage gTile
;BOXES
x=0 : y=150+scroller
sourceX=0 : sourceY=0
targetX=0 : targetY=0
For cyc=1 To no_chars
 x=x+100
 If x>700 Then y=y+67 : x=100
 If charSource=cyc And task=1
  sourceX=x : sourceY=y 
  Color 255,255,0
  Rect x-30,y-21,60,42,1
 EndIf
 If cyc=foc And task=1 Then targetX=x : targetY=y 
 ;screen parameters
 If y=>115 And y=<530
  ;selection indicate
  If charSelected(cyc)=>0 And needed>1
   If charSelected(cyc)=0 Then Color 200,0,0
   If charSelected(cyc)=1 Then Color 0,0,200
   If charSelected(cyc)=2 Then Color 180,0,180
   Rect x-30,y-21,60,42,1
  EndIf
  DrawImage charThumbnail(cyc),x,y
  ;boxing
  Color 40,40,40 : Rect x-45,y-21,15,42,1 : Rect x+30,y-21,15,42,1
  Color 50,50,50 : Rect x-45,y+20,90,15,1
  If foc=cyc Then Color 255,Rnd(130,230),0 Else Color 100,100,100
  Rect x-45,y-21,90,42,0 : Rect x-30,y-21,60,42,0
  Rect x-45,y+20,90,15,0
  ;name tag
  SetFont font1
  If foc=cyc Then Color 255,Rnd(130,230),0 Else Color 180,180,180
  Text x,y+27,charName$(cyc),1,1
  ;icons
  If task=0
   If cyc=pChar(1) Then DrawImage gIconGuest1,x-38,y+12 
   If cyc=pChar(2) Then DrawImage gIconGuest2,x+38,y+12 
   If cyc=pChar(3) And no_guests=>3 Then DrawImage gIconGuest1,x-38,y+12 
   If cyc=pChar(4) And no_guests=4 Then DrawImage gIconGuest2,x+38,y+12 
   If cyc=pChar(no_guests+1) And optHost=1 Then DrawImage gIconHost,x-33,y+15 
   If promo>0 And cyc=promoCharA(promo) Then DrawImage gIconMouth,x-38,y-12 
   If promo>0 And cyc=promoCharB(promo) Then DrawImage gIconMouth,x+38,y-12 
  EndIf
  ;blackout standard chars
  If task=1 And cyc=<no_defaults And PromosUnlocked()<no_promos Then DrawImage gBlackout,x,y+8 
 EndIf
Next
;new wrestler slot
If task=1 And no_chars<charLimit
 x=x+100
 If x>700 Then y=y+67 : x=100
 If foc=no_chars+1 And task=1 Then targetX=x : targetY=y 
 ;screen parameters
 If y=>115 And y=<530
  DrawImage gNew,x,y
  Color 50,50,50 : Rect x-45,y-21,15,42,1 : Rect x+30,y-21,15,42,1
  Rect x-45,y+20,90,15,1
  If foc=no_chars+1 Then Color 255,Rnd(130,230),0 Else Color 100,100,100
  Rect x-45,y-21,90,42,0 : Rect x-30,y-21,60,42,0
  Rect x-45,y+20,90,15,0
  SetFont font1
  If foc=no_chars+1 Then Color 255,Rnd(130,230),0 Else Color 200,200,200
  Text x,y+28,"New Guest",1,1
 EndIf
EndIf
;up/down arrows
If scroller<-10 Then DrawImage gArrowUp,728,105
If (roster=>43 And scroller>-55) Or (roster=>50 And scroller>-125) Then DrawImage gArrowDown,728,540
;plot clone line
If task=1 And charSource>0 And foc<>charSource
 Color 255,200,0
 Line sourceX,sourceY,targetX,targetY
 Color 255,255,255
 Text 600,60,"Copy "+charName$(charSource)+" to "+charName$(foc)+"?",1,1
 Color 200,200,200
 Text 600,75,"(Press SPACE again to proceed)",1,1
EndIf
;DISPLAY
DrawImage gLogo2,400,65
;stats
If foc>0 And foc=<no_chars Then DrawProfile(foc,100,73)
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
If needed>1
 SetFont font1
 If foc=0 Then Color 155,0,0 Else Color 100,0,0
 Rect 310,540,190,17,1
 If foc=0 Then Color 255,0,0 Else Color 150,0,0
 Rect 310,540,190,17,0
 If foc=0 Color 255,150,0 Else Color 155,155,155
 Text 400,548,"PROCEED",1,1
 If chosen=needed Then Color 0,180,0 Else Color 220,220,220
 Text 100,548,chosen+"/"+needed+" Characters",1,1
EndIf
;inst
SetFont font1
Color 85,85,85
If task=0 Then Text 400,580,"CURSORS=Highlight character, SPACE=Randomize, ENTER=Select, ESC=Exit",1,1
If task=1 Then Text 400,580,"CURSORS=Highlight character, SPACE=Clone, ENTER=Select, ESC=Exit",1,1
;restriction warning
If task=1 And charSource=0 And foc=<no_defaults And PromosUnlocked()<no_promos
 Color Rnd(150,240),0,0
 Text 600,60,"You must unlock ALL show topics before",1,1
 Text 600,80,"editing the default characters!",1,1
EndIf

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()

Wend
If go=-1 Then PlaySound sMenuBack Else PlaySound sMenuGo
If task=0 ;play visit
 If go=-1 Then screen=10
 If go=1 Then screen=3
EndIf
If task=1 ;editing visit
 If go=-1 Then screen=1
 If go=1 Then charfoc=foc : saver=foc : screen=2
EndIf
End Function

;DRAW CHARACTER STATS
Function DrawProfile(guy,x,y)
 DrawImage gCharBack,x,y
 DrawImage charPhoto(guy),x,y
 DrawImage gNameBar,x+66,y-45
 SetFont font2
 Outline(charName$(guy),x+66,y-45,50,50,75,190,190,200)
 SetFont font1
 Outline("Power:",x+81,y-26,50,10,0,200,100,0)
 DrawImage gStar(charStr(guy)),x+140,y-27
 Outline("Skill:",x+87,y-9,50,10,0,200,100,0)
 DrawImage gStar(charSkl(guy)),x+140,y-10
 Outline("Agility:",x+81,y+7,50,10,0,200,100,0)
 DrawImage gStar(charAgl(guy)),x+140,y+8
 Outline("Special:",x+78,y+26,50,10,0,200,100,0)
 If screen=13 Then movie$=Left$(movName$(charMovX(guy)),13) Else movie$=movName$(charMovX(guy))
 OutlineStraight(movie$,x+104,y+26,30,30,40,200,200,200)
End Function

;////////////////////// 12. SLOT SELECT /////////////////////////////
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
	 If KeyDown(keyProceed) Or JoyDown(1) Then go=1
	EndIf
	
	If keytim=0
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=6 : PlaySound sMenuSelect
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=6 : PlaySound sMenuSelect
	 If foc>3 Then foc=1
	 If foc<1 Then foc=3
	 If KeyDown(14) And gamActive(foc)=1 Then gamActive(foc)=0 : keytim=10 : PlaySound sTrash
	EndIf
	
UpdateWorld
Next
RenderWorld tween#

;DISPLAY
TileImage gTile
DrawImage gLogo2,400,90
;TEXT
y=230
For cyc=1 To 3
 DrawSizedBox(cyc,400,y,100,20,0)
 SetFont font2
 If foc=cyc Color 220,100,100 Else Color 130,30,30
 Text 310,y,cyc+".",1,1
 If gamActive(cyc)=0
  If foc=cyc Color 255,150,0 Else Color 155,155,155
  Text 400,y,"EMPTY",1,1
 EndIf
 If gamActive(cyc)=1
  progress=gamRating(cyc)*10
  If progress<0 Then progress=0-progress
  SetFont font1
  If foc=cyc Color 100,100,170 Else Color 50,50,100
  Text 362,y-8,"Progress: "+progress+"%",1,1
  If foc=cyc Color 240,70,140 Else Color 135,20,70
  Text 442,y-8,"Lives: "+gamLives(cyc),1,1
  If foc=cyc Color 255,150,0 Else Color 155,155,155
  Text 400,y+8,"'"+promoTitle$(gamTopic(cyc))+"'",1,1
  DrawImage gTape,295,y-22
 EndIf
 y=y+90
Next
If gamActive(foc)=1
 scaleY#=300+(gamRating(foc)*18)
 DrawImage gScale,100,300
 DrawImage gScaler,100,scaleY#;+1
 DrawImage gHalo,100,90
 DrawImage gDevil,100,510
EndIf
;warn of limitations
SetFont font1
Color Rnd(175,230),0,0
If optDiff<2 Then Text 400,540,"CPU Level will be upgraded to 'Average' for this game mode!",1,1
If optHealth<1 Then Text 400,556,"Fight Length will be upgraded to 'Normal' for this game mode!",1,1
;inst
Color 85,85,85
Text 400,580,"UP/DOWN=Select slot, ENTER=Proceed, ESC=Exit",1,1

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()

Wend
slot=foc
If go=-1 Then screen=1 : PlaySound sMenuBack
If go=1
 PlaySound sMenuGo
 If gamActive(slot)=0
  gamActive(slot)=1 : gamRating(slot)=0
  gamLives(slot)=3 : gamTopic(slot)=0
  For count=1 To 31
   gamPlayed(slot,count)=0
  Next
  SaveProgress()
 EndIf
 screen=13
EndIf
End Function

;////////////////////// 13. NEXT UP /////////////////////////////
Function NextUp()
;FPS
period=1000/FPS
time=MilliSecs()-period
;initiate
matchtype=1 : teams=0 : no_guests=2 
If optDetail=0 Then no_inters=0
If optDetail=1 Then no_inters=1
If optDetail=2 Then no_inters=2
no_plays=(no_guests+no_inters)
If optHost=1 Then no_plays=no_plays+1
;arena
stage=Rnd(1,no_stages)
randy=Rnd(0,2)
If randy=<1 Then stage=1
optAtmos=Rnd(-20,8)
If optAtmos<0 Or optAtmos=4 Then optAtmos=0
If optDetail=0 Then no_items=8 : no_weaps=8
If optDetail=1 Then no_items=14 : no_weaps=14
If optDetail=2 Then no_items=21 : no_weaps=21
item_selection=items_available+3
weap_selection=weaps_available+2
itemLayout=5 : optCage=0
randy=Rnd(0,10)
If optDetail=2 And randy=0 Then optCage=1 : itemLayout=2
;limitations
If optDiff<2 Then optDiff=2
If optHealth<1 Then optHealth=1
;init promo
foc=Rnd(1,2)
If gamTopic(slot)>0 Then promo=gamTopic(slot) : gotim=130 Else gotim=0
If gamTopic(slot)=0 And PromosLeft()=<1 Then gotim=80
If (gamRating(slot)=10 Or gamRating(slot)=-10) And gamPlayed(slot,31)=0 Then promo=31 : gotim=130
FindSide()
;MAIN LOOP 
keytim=0 : go=0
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
	If gotim>150 
	 If KeyDown(keyEscape) Then go=-1
	 If KeyDown(keyProceed) Or JoyDown(1) Then go=1
	EndIf
	
	;process
	If gotim<100
     lotto=lotto-1
     If lotto<0 Then lotto=0
	 If lotto=0
	  lotto=3 : PlaySound sMenuBrowse
	  Repeat
	   promo=Rnd(1,30)
	  Until gamPlayed(slot,promo)=0
	 EndIf
	EndIf
	If gotim=100
	 PlaySound sMicImpact
	 foc=1 : FindSide()
	EndIf
	If gotim=130 Then PlaySound sImpact3
	
	;selection
	If keytim=0 And gotim>130
	 If KeyDown(203) Or JoyXDir()=-1 Then foc=1 : keytim=6 : PlaySound sMenuSelect
	 If KeyDown(205) Or JoyXDir()=1 Then foc=2 : keytim=6 : PlaySound sMenuSelect
	 ;change promo cheat!
	 If KeyDown(14)
	  keytim=10 : PlaySound sMenuBrowse
	  Repeat
	   promo=Rnd(1,30)
	  Until gamPlayed(slot,promo)=0
	 EndIf
	EndIf
	
UpdateWorld
Next
RenderWorld tween#

;DISPLAY
TileImage gTile
DrawImage gLogo2,400,90
If promo>0 Then DrawImage gTopic(promo),400,300
If gotim>100 And completed=1
 If promoUnlocked(promo)=0 Then DrawImage gNewTopic,400,235
EndIf
If gotim>130 
 Color 255,Rnd(130,220),0
 If foc=1 Then Rect 24,245,241,100,0 : Rect 25,246,239,98,0
 If foc=2 Then Rect 544,245,241,100,0 : Rect 545,246,239,98,0
 DrawProfile(promoCharA(promo),80,305) : DrawProfile(promoCharB(promo),600,305)
 If promoHeel(promo)=1 Then DrawImage gDevil,145,215 : DrawImage gHalo,670,215
 If promoHeel(promo)=2 Then DrawImage gHalo,145,215 : DrawImage gDevil,670,215
EndIf
DrawImage gChairFrame,400,350
;view progress
If KeyDown(57) Or JoyDown(2)
 scaleY#=300+(gamRating(slot)*18)
 DrawImage gScale,75,300
 DrawImage gScaler,75,scaleY#;+1
 DrawImage gHalo,75,90
 DrawImage gDevil,75,510
EndIf
;text
SetFont font3
Outline("Coming up on today's show...",400,180,60,60,75,220,220,230)
If gotim>160
 SetFont font1
 Color 255,Rnd(150,230),0
 Text 400,430,"<<< Please decide whose side you will take on this issue >>>",1,1
 Color 255,120,0
 If gamRating(slot)>-10 Then Text 400,451,"If you win as the 'Good Guy' you will take a step towards being the NICEST show on TV...",1,1
 If gamRating(slot)=<-10 Then Text 400,451,"If you win as the 'Good Guy' you will become THE nicest show on TV!!!",1,1
 Color 255,70,0
 If gamRating(slot)<10 Then Text 400,472,"If you win as the 'Bad Guy' you will take a step towards being the NASTIEST show on TV...",1,1
 If gamRating(slot)=>10 Then Text 400,472,"If you win as the 'Bad Guy' you will become THE nastiest show on TV!!!",1,1
 Color 220,0,0
 If gamLives(slot)=3 Then Text 400,493,"A loss, under any circumstances, will result in your 1st accusation of 'faking'...",1,1
 If gamLives(slot)=2 Then Text 400,493,"A loss, under any circumstances, will result in your 2nd accusation of 'faking'...",1,1
 If gamLives(slot)=1 Then Color Rnd(150,250),0,0 : Text 400,493,"A loss, under any circumstances, will result in the show being CANCELLED!",1,1
 Color 150,0,0
 If gamRating(slot)<0 Then Text 400,514,"You are currently on the route to GOOD...",1,1
 If gamRating(slot)>0 Then Text 400,514,"You are currently on the route to EVIL...",1,1
EndIf
;inst
SetFont font1
Color 85,85,85
Text 400,580,"LEFT/RIGHT=Select character, SPACE=View progress, ENTER=Play, ESC=Leave",1,1

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()

Wend
gamTopic(slot)=promo
SaveProgress()
pChar(1)=promoCharA(promo)
pChar(2)=promoCharB(promo)
If optHost=1 Then pChar(3)=13
For cyc=1 To no_plays
 pControl(cyc)=0
Next
pControl(foc)=3
If go=-1 Then screen=12 : PlaySound sMenuBack
If go=1 Then screen=3 : PlaySound sMenuGo
End Function

;FIND NATURAL SIDE
Function FindSide()
 If gamRating(slot)<0 And promoHeel(promo)=1 Then foc=2
 If gamRating(slot)>0 And promoHeel(promo)=1 Then foc=1
 If gamRating(slot)<0 And promoHeel(promo)=2 Then foc=1
 If gamRating(slot)>0 And promoHeel(promo)=2 Then foc=2
End Function

;////////////////////// 11. NEWSPAPER /////////////////////////////
Function Newspaper()
;FPS
period=1000/FPS
time=MilliSecs()-period
;reaction
If result=0 Then ChannelPitch chSong,20500 : gamLives(slot)=gamLives(slot)-1 ;lost
If result=-1 Then ChannelPitch chSong,32000 ;advance good
If result=1 Then ChannelPitch chSong,25000 ;advance bad
If gamLives(slot)<0 Then gamLives(slot)=0
;position
newRating=gamRating(slot)+result
If result=0 And gamRating(slot)<0 Then newRating=gamRating(slot)+1
If result=0 And gamRating(slot)>0 Then newRating=gamRating(slot)-1
If result=-1 And gamRating(slot)<0 Then newRating=gamRating(slot)-1
If result=-1 And gamRating(slot)>0 Then newRating=gamRating(slot)-2
If result=1 And gamRating(slot)>0 Then newRating=gamRating(slot)+1
If result=1 And gamRating(slot)<0 Then newRating=gamRating(slot)+2
If newRating>11 Then newRating=10
If newRating<-11 Then newRating=-11
If gamRating(slot)>11 Then gamRating(slot)=11
If gamRating(slot)<-11 Then gamRating(slot)=-11
If gamLives(slot)=0 Then newRating=0 ;lost lives
If KeyDown(207) Then newRating=10 ;cheat
;exhausted shows?
gameover=0
If PromosLeft()=<1 Then gameover=1 : result=1 : newRating=0 : ChannelPitch chSong,20500
;scaling
scaleY#=300+(gamRating(slot)*18)
scaleTY#=300+(newRating*18)
;exhausted shows?
gameover=0
If PromosLeft()=<1 Then gameover=1 : result=1 : ChannelPitch chSong,20500
;article
If newRating=11 Or newRating=-11 Then completed=1 : arty=31 Else arty=promo
gHeadlineA=LoadImage("gfx/articles/article"+arty+"A.jpg")
MaskImage gHeadlineA,255,255,255
gHeadlineB=LoadImage("gfx/articles/article"+arty+"B.jpg")
MaskImage gHeadlineB,255,255,255
If newRating=11 Or newRating=-11 Then gArticleEnd=LoadImage("gfx/article_end.png") : MaskImage gArticleEnd,255,0,255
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
	If gotim>160 
	 If KeyDown(keyEscape) Then go=-1
	 If KeyDown(keyProceed) Or JoyDown(1) Then go=1
	EndIf
	
	;drop paper
	If gotim=15 Then PlaySound sImpact3
	If gotim=17
	 If result=0 Then PlaySound sCrowd(8) ;lost
     If result=-1 Then PlaySound sCrowd(2) ;advance good
     If result=1 Then PlaySound sCrowd(3) ;advance bad
    EndIf
    ;drop scale
    If gameover=0
	 If gotim=90 Then PlaySound sImpact1
	 If gotim>140
	  If scaleY#<scaleTY# Then scaleY#=scaleY#+0.6
	  If scaleY#>scaleTY# Then scaleY#=scaleY#-0.6
	 EndIf
	 If gotim=155
	  scaleY#=scaleTY#
	  If gamRating(slot)<>newRating Then PlaySound sMicImpact
	  If newRating=11 Or newRating=-11 Then PlaySound sCrowd(7) : PlaySound sCrowd(10)
	 EndIf
	EndIf
	
UpdateWorld
Next
RenderWorld tween#

;DISPLAY
TileImage gTile
If gotim>15
 If gArticleEnd>0 Then DrawImage gArticleEnd,450,300 Else DrawImage gArticle,450,300
 If result=0 And gameover=0 Then DrawImage gDisgraced(gamLives(slot)),438,250
 If result=-1 And gameover=0 Then DrawImage gHeadlineA,438,250
 If result=1 And gameover=0 Then DrawImage gHeadlineB,438,250
 If gameover=1 Then DrawImage gDisgraced(3),438,250
EndIf
If gotim>90
 DrawImage gScale,75,300
 DrawImage gHalo,75,90
 DrawImage gDevil,75,510
 DrawImage gScaler,75,scaleY#;+1
EndIf
SetFont font1
;Outline("Lives: "+gamLives(slot)+" | Rating: "+gamRating(slot)+" | Promos: "+PromosLeft(),600,150,100,0,0,255,220,220)

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()

Wend
PlaySound sMenuGo
FreeImage gHeadlineA
FreeImage gHeadlineB
If gArticleEnd>0 Then FreeImage gArticleEnd
gamRating(slot)=newRating
gamTopic(slot)=0
gamPlayed(slot,promo)=1
If gamLives(slot)=<0 Or gameover=1 Or gamRating(slot)=11 Or gamRating(slot)=-11 Then gamActive(slot)=0
SaveProgress()
If gamActive(slot)=0 Then screen=1 Else screen=13
If gamRating(slot)=11 Or gamRating(slot)=-11 Then screen=8
End Function

;CALCULATE PROMOS LEFT TO ->PLAY<-
Function PromosLeft()
 value=0
 For count=1 To 30
  If gamPlayed(slot,count)=0 Then value=value+1
 Next
 Return value
End Function

;CALCULATE PROMOS UNLOCKED
Function PromosUnlocked()
 value=0
 For count=1 To no_promos
  If promoUnlocked(count)=1 Then value=value+1
 Next
 Return value
End Function

;DRAW OPTION BOX
Function DrawBox(slot,x,y,width,style)
  If foc=slot Then Color 155,0,0 Else Color 100,0,0
  Rect x-width,y-8,width*2,17,1
  If foc=slot Then Color 255,0,0 Else Color 150,0,0
  Rect x-width,y-8,width*2,17,0
  If style=1
   x=x+((width*2)+5)
   If foc=slot Then Color 60,60,60 Else Color 20,20,20
   Rect x-width,y-8,width*2,17,1
   If foc=slot Then Color 150,150,150 Else Color 100,100,100
   Rect x-width,y-8,width*2,17,0
  EndIf
End Function

;DRAW SIZEABLE OPTION BOX
Function DrawSizedBox(slot,x,y,width,height,style)
  If foc=slot Then Color 155,0,0 Else Color 100,0,0
  Rect x-width,y-height,width*2,height*2,1
  If foc=slot Then Color 255,0,0 Else Color 150,0,0
  Rect x-width,y-height,width*2,height*2,0
  If style=1
   x=x+((width*2)+5)
   If foc=slot Then Color 60,60,60 Else Color 20,20,20
   Rect x-width,y-height,width*2,height*2,1
   If foc=slot Then Color 150,150,150 Else Color 100,100,100
   Rect x-width,y-height,width*2,height*2,0
  EndIf
End Function

;CALCULATE 1'000'000 FIGURE
Function GetFigure$(value)
 If value>0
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
  figure$=mil$+tho$+hun$
 Else
  figure$=value
 EndIf
 Return figure$
End Function

;LOADING GAME SCREEN
Function Loading(cyc)
  Cls
  TileImage gTile
  DrawImage gLogo2,rX#(400),rY#(90)
  If promo>0 Then DrawImage gTopic(promo),rX#(400),rY#(300) Else DrawImage gStage(stage),rX#(400),rY#(300)
  SetFont font3
  Color 255,155,0
  Text rX#(400),rY#(490),"Please Wait",1,1
  SetFont font3
  Outline("Coming up after the break...",rX#(400),rY#(180),60,60,75,220,220,230)
  ;portraits
  If cyc>0
   x=450-(no_guests*50)
   For count=1 To cyc
    If count=<no_guests Then DrawImage charPhoto(pChar(count)),rX#(x),rY#(425)
    If optHost=1 And count=no_guests+1 Then DrawImage charPhoto(pChar(count)),rX#(400),rY#(440)
    x=x+100
   Next
  EndIf
End Function

;LOADING MENU SCREEN
Function Loader()
 Cls
  TileImage gTile
  DrawImage gLogo1,400,300
  SetFont font3
  Outline("Loading",400,480,100,50,0,255,155,0)
  SetFont font2
  Outline("Please wait...",400,505,70,70,0,240,240,240)
 Flip
End Function

;RESOLUTION X FIX
Function rX#(value#)
 orig#=800.0
 If optRes=0 Then factor#=orig#/320.0
 If optRes=1 Then factor#=orig#/640.0
 If optRes=3 Then factor#=orig#/1024.0
 If optRes=4 Then factor#=orig#/1280.0
 newX#=value#/factor#
 If optRes=2 Then newX#=value#
 Return newX#
End Function

;RESOLUTION Y FIX
Function rY#(value#)
 orig#=600.0
 If optRes=0 Then factor#=orig#/240.0
 If optRes=1 Then factor#=orig#/480.0
 If optRes=3 Then factor#=orig#/768.0
 If optRes=4 Then factor#=orig#/1024.0
 newY#=value#/factor#
 If optRes=2 Then newY#=value#
 Return newY#
End Function