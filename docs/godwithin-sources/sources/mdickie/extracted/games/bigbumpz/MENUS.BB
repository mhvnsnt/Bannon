;--------------------- BIG BUMPZ MENU SCREENS -----------------------------

;RESTORE SAVED DATA
Function RestoreData()
;no chars
filein=ReadFile("data/chars.dat")
no_chars=ReadInt(filein)
CloseFile(filein)
;load characters
For loader=1 To no_chars
 filein=ReadFile("data/player"+ loader +".dat")
 charName$(loader)=ReadString(filein)
 For count=0 To 18
	chartex(loader,count)=ReadInt(filein)
	rchar(loader,count)=ReadInt(filein)
	gchar(loader,count)=ReadInt(filein)
	bchar(loader,count)=ReadInt(filein)
 Next
 charModel(loader)=ReadString(filein)
 charJump1(loader)=ReadString(filein)
 charJump2(loader)=ReadString(filein)
 charJump3(loader)=ReadString(filein) 
 CloseFile(filein)
 ;photo
 charPhoto(loader)=LoadImage("data/photo"+loader+".bmp")
 MaskImage charPhoto(loader),105,0,0 
Next
;restore options
filein=ReadFile("data/config.dat")
	optHotseat=ReadInt(filein)
	optDetail=ReadInt(filein)
	keyJump1=ReadInt(filein)
	keyJump2=ReadInt(filein)
	keyJump3=ReadInt(filein)
	keyTurn=ReadInt(filein)
	buttJump1=ReadInt(filein)
	buttJump2=ReadInt(filein)
	buttJump3=ReadInt(filein)
	buttTurn=ReadInt(filein)
CloseFile(filein)
;restore hi scores
filein=ReadFile("data/hiscores.dat")
 Champ=ReadInt(filein)
 For count=1 To no_stages
  HiScore(count)=ReadInt(filein)
 Next
CloseFile(filein)
;restore story progress
filein=ReadFile("data/story.dat")
 completed=ReadInt(filein)
 For count=1 To 3
  storyChar(count)=ReadInt(filein)
  storyProgress(count)=ReadInt(filein)
  storyHealth(count)=ReadInt(filein)
 Next
CloseFile(filein)
End Function

;////////////////////// 1. TITLES /////////////////////////////
Function Titles()
ChannelPitch chSong,22050
;load characters
LoadChars()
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
	 If KeyDown(1) Then go=-1
	 If KeyDown(28) Or JoyDown(1)
	  go=1
	  If foc=3 And completed=0
	   go=0
	   If keytim=0 Then PlaySound sMenuBack : keytim=6
	  EndIf
	 EndIf
	EndIf
	
	If keytim=0
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=6 : PlaySound sMenuSelect
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=6 : PlaySound sMenuSelect
	 If KeyDown(29) And KeyDown(19)
	  keytim=10 : PlaySound sTrash
	  Champ=7
	  For count=1 To no_stages
	   HiScore(count)=2000
	  Next
      fileout=WriteFile("data/hiscores.dat")
       WriteInt fileout,Champ
       For count=1 To no_stages
	    WriteInt fileout,HiScore(count)
       Next
      CloseFile(fileout)
      completed=0 : SaveProgress()
     EndIf
	EndIf
	If foc>5 Then foc=1
	If foc<1 Then foc=5
	
UpdateWorld
Next
RenderWorld tween#

;DISPLAY
TileImage gBumpzTile
DrawImage gModel1,200,400
DrawImage gModel2,600,400
DrawImage gBumpz1,400,200
DrawImage gMDickie2,100,560
DrawImage gMDickie2,700,560
;BOXES
y=370 : x=400
For box=1 To 5
 If foc=box Then Color 155,0,0 Else Color 100,0,0
 Rect x-90,y-8,180,17,1
 If foc=box Then Color 255,0,0 Else Color 150,0,0
 Rect x-90,y-8,180,17,0
 y=y+30
Next
;TEXT
SetFont font1
If foc=1 Color 255,150,0 Else Color 155,155,155
Text 400,370,"Career",1,1
If foc=2 Color 255,150,0 Else Color 155,155,155
Text 400,400,"Exhibition",1,1
If foc=3 Color 255,150,0 Else Color 155,155,155
Text 400,430,"Editor",1,1
If foc=3 And completed=0
 Color 80,0,0
 Text 355,430,"LOCKED",1,1
 Text 445,430,"LOCKED",1,1
EndIf
If foc=4 Color 255,150,0 Else Color 155,155,155
Text 400,460,"Options",1,1	
If foc=5 Color 255,150,0 Else Color 155,155,155
Text 400,490,"Credits",1,1	
;inst
SetFont font1
Color 85,85,85
Text 400,580,"UP/DOWN=Select option, ENTER=Proceed, ESC=Quit",1,1

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()

Wend
If go=-1 Then screen=0
If go=1
 PlaySound sMenuGo
 If foc=1 Then game=3 : screen=11
 If foc=2 Then screen=7
 If foc=3 Then game=-1 : screen=8
 If foc=4 Then screen=5
 If foc=5 Then screen=12
EndIf
End Function

;////////////////////// 12. CREDITS /////////////////////////////
Function Credits()
;FPS
period=1000/FPS
time=MilliSecs()-period
PlaySound sCheer2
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
	 If KeyDown(1) Then go=-1
	 If KeyDown(28) Or JoyDown(1) Then go=1
	EndIf
	
UpdateWorld
Next
RenderWorld tween#

;DISPLAY
TileImage gBumpzTile
DrawImage gBumpz1,400,150
DrawImage gMDickie2,100,560
DrawImage gMDickie2,700,560
;TEXT
  SetFont font1
  ;Color 255,230,  0 : Text 400,280,"BROUGHT TO YOU BY",1,1
  ;Color 255,255,255 : Text 400,295,"Idigicon Ltd.",1,1
  Color 255,200,  0 : Text 400,300,"CONCEPT",1,1
  Color 255,255,255 : Text 400,315,"Mat Dickie",1,1
  Color 255,170,  0 : Text 400,335,"GAME DESIGN",1,1
  Color 255,255,255 : Text 400,350,"Mat Dickie",1,1
  Color 255,140,  0 : Text 400,370,"PROGRAMMING",1,1
  Color 255,255,255 : Text 400,385,"Mat Dickie",1,1
  Color 255,110,  0 : Text 400,405,"GRAPHICS",1,1
  Color 255,255,255 : Text 400,420,"Mat Dickie",1,1
  Color 255,80,   0 : Text 400,440,"MUSIC",1,1
  Color 255,255,255 : Text 400,455,"Mat Dickie",1,1
  Color 255,50,   0 : Text 400,475,"NARRATIVE",1,1
  Color 255,255,255 : Text 400,490,"Mat Dickie",1,1
  Color 255,20,   0 : Text 400,510,"THANKS",1,1
  Color 255,255,255 : Text 400,525,"To the wrestlers of the world for doing this",1,1
  Color 255,255,255 : Text 400,540,"stuff FOR REAL night after night!",1,1

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()

Wend
PlaySound sMenuGo
screen=1
End Function

;////////////////////// 5. OPTIONS /////////////////////////////
Function Options()
;FPS
period=1000/FPS
time=MilliSecs()-period

;MAIN LOOP
stage=1 : no_plays=2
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
	 If KeyDown(1) Then go=-1
	 If KeyDown(28) Or JoyDown(1) 
	  If foc<>1 And foc<>2 And keytim=0 Then go=1 Else foc=4 : keytim=10
	 EndIf
	EndIf
	
	If keytim=0
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=6 : PlaySound sMenuSelect
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=6 : PlaySound sMenuSelect
	 If foc>4 Then foc=1
	 If foc<1 Then foc=4
	 If KeyDown(203) Or JoyXDir()=-1
	  keytim=10 : PlaySound sMenuBrowse
	  If foc=1 Then optHotseat=optHotseat-1
	  If foc=2 Then optDetail=optDetail-1
	 EndIf
	 If KeyDown(205) Or JoyXDir()=1
	  keytim=10 : PlaySound sMenuBrowse
	  If foc=1 Then optHotseat=optHotseat+1
	  If foc=2 Then optDetail=optDetail+1
	 EndIf
	EndIf
	If optHotseat>3 Then optHotseat=1
	If optHotseat<1 Then optHotseat=3
	If optDetail>1 Then optDetail=0
	If optDetail<0 Then optDetail=1
	
UpdateWorld
Next
RenderWorld tween#

;DISPLAY
TileImage gBumpzTile
DrawImage gBumpz2,400,60
;BOXES
y=200
For box=1 To 4
 If box=4 Then y=300
 ;left boxes
 If box=<2 Then x=300 Else x=400
 If foc=box Then Color 155,0,0 Else Color 100,0,0
 Rect x-90,y-8,190,17,1
 If foc=box Then Color 255,0,0 Else Color 150,0,0
 Rect x-90,y-8,190,17,0
 ;right boxes
 If box=<2
  x=x+200
  If foc=box Then Color 60,60,60 Else Color 20,20,20
  Rect x-90,y-8,190,17,1
  If foc=box Then Color 150,150,150 Else Color 100,100,100
  Rect x-90,y-8,190,17,0
 EndIf
 y=y+30
Next
;TEXT
SetFont font1
If foc=1 Color 255,150,0 Else Color 155,155,155
Text 300,200,"Hotseat Method",1,1
If foc=1 Color 255,255,255 Else Color 155,155,155
If optHotseat=1 Then Text 500,200,"Every jump",1,1
If optHotseat=2 Then Text 500,200,"Every bad jump",1,1
If optHotseat=3 Then Text 500,200,"After health expires",1,1
If foc=2 Color 255,150,0 Else Color 155,155,155
Text 300,230,"Graphic Detail",1,1
If foc=2 Color 255,255,255 Else Color 155,155,155
If optDetail=0 Then Text 500,230,"Reduced",1,1
If optDetail=1 Then Text 500,230,"Normal",1,1
If foc=3 Color 255,150,0 Else Color 155,155,155
Text 400,260,"REDEFINE CONTROLS",1,1
If foc=4 Color 255,150,0 Else Color 155,155,155
Text 400,300,"SAVE & EXIT",1,1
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
 If foc=3 Then screen=6
 If foc=4 ;save and exit
  fileout=WriteFile("data/config.dat")
	WriteInt fileout,optHotseat
	WriteInt fileout,optDetail
	WriteInt fileout,keyJump1
	WriteInt fileout,keyJump2
	WriteInt fileout,keyJump3
	WriteInt fileout,keyTurn
	WriteInt fileout,buttJump1
	WriteInt fileout,buttJump2
	WriteInt fileout,buttJump3
	WriteInt fileout,buttTurn
  CloseFile(fileout)
  screen=1
 EndIf
EndIf
End Function

;////////////////////// 6. REDEFINE CONTROLS /////////////////////////////
Function Redefine()
;FPS
period=1000/FPS
time=MilliSecs()-period

;MAIN LOOP
stage=1 : no_plays=2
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
	 If KeyDown(1) Then go=-1
	 If KeyDown(28) Or JoyDown(1) 
	  If foc=10 And keytim=0 Then go=1 
	 EndIf
	EndIf
	
	If keytim=0
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=6 : PlaySound sMenuSelect
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=6 : PlaySound sMenuSelect
	 If foc>10 Then foc=1
	 If foc<1 Then foc=10
	 If KeyDown(28) ;Or JoyDown(1)
	  If gotim>20 And foc=<8
	   keytim=10
	   TileImage gBumpzTile
	   SetFont font3
       Color 255,100,0
       If foc=<4 Then Text 400,250,"Press new key...",1,1 Else Text 400,250,"Press new button...",1,1 
       Flip
	   If foc=1 ;jump1 key
	    keyJump1=0
	    While keyJump1=0
	     For a=0 To 255
	      If KeyDown(a)=1 And a<>0 And a<>28 And a<>1 Then keyJump1=a
 	     Next
        Wend
	   EndIf
	   If foc=2 ;jump2 key
	    keyJump2=0
	    While keyJump2=0
	     For a=0 To 255
	      If KeyDown(a)=1 And a<>0 And a<>28 And a<>1 Then keyJump2=a
 	     Next
        Wend
	   EndIf
	   If foc=3 ;jump3 key
	    keyJump3=0
	    While keyJump3=0
	     For a=0 To 255
	      If KeyDown(a)=1 And a<>0 And a<>28 And a<>1 Then keyJump3=a
 	     Next
        Wend
	   EndIf
	   If foc=4 ;turn key
	    keyTurn=0
	    While keyTurn=0
	     For a=0 To 255
	      If KeyDown(a)=1 And a<>0 And a<>28 And a<>1 Then keyTurn=a
 	     Next
        Wend
	   EndIf
	   If foc=5 ;jump1 button
	    buttJump1=0
	    While buttJump1=0
	     For a=1 To 8
	      If JoyDown(a)=1 Then buttJump1=a
 	     Next
        Wend
	   EndIf
	   If foc=6 ;jump2 button
	    buttJump2=0
	    While buttJump2=0
	     For a=1 To 8
	      If JoyDown(a)=1 Then buttJump2=a
 	     Next
        Wend
	   EndIf
	   If foc=7 ;jump3 button
	    buttJump3=0
	    While buttJump3=0
	     For a=1 To 8
	      If JoyDown(a)=1 Then buttJump3=a
 	     Next
        Wend
	   EndIf
	   If foc=8 ;turn button
	    buttTurn=0
	    While buttTurn=0
	     For a=1 To 8
	      If JoyDown(a)=1 Then buttTurn=a
 	     Next
        Wend
	   EndIf
	  EndIf ;if conditions allow
	 EndIf
	 ;restore defaults
	 If KeyDown(28) Or JoyDown(1)
	  If foc=9 
	   keytim=10 : PlaySound sTrash
	   keyJump1=44 : keyJump2=45 : keyJump3=46 : keyTurn=57
       buttJump1=1 : buttJump2=2 : buttJump3=3 : buttTurn=4
	  EndIf
	 EndIf
	EndIf ;if keytim=0
	
UpdateWorld
Next
RenderWorld tween#

;DISPLAY
TileImage gBumpzTile
DrawImage gBumpz2,400,60
;BOXES
y=170
For box=1 To 10
 If box=5 Then y=320
 If box=9 Then y=450
 ;left boxes
 If box=<8 Then x=300 Else x=400
 If foc=box Then Color 155,0,0 Else Color 100,0,0
 Rect x-90,y-8,190,17,1
 If foc=box Then Color 255,0,0 Else Color 150,0,0
 Rect x-90,y-8,190,17,0
 ;right boxes
 If box=<8
  x=x+200
  If foc=box Then Color 60,60,60 Else Color 20,20,20
  Rect x-90,y-8,190,17,1
  If foc=box Then Color 150,150,150 Else Color 100,100,100
  Rect x-90,y-8,190,17,0
 EndIf
 y=y+30
Next
;TEXT
SetFont font1
Color 255,255,255
Text 400,140,"KEYBOARD",1,1
If foc=1 Color 255,150,0 Else Color 155,155,155
Text 300,170,"Jump 1",1,1
If foc=1 Color 255,255,255 Else Color 155,155,155
Text 500,170,Key$(keyJump1),1,1
If foc=2 Color 255,150,0 Else Color 155,155,155
Text 300,200,"Jump 2",1,1
If foc=2 Color 255,255,255 Else Color 155,155,155
Text 500,200,Key$(keyJump2),1,1
If foc=3 Color 255,150,0 Else Color 155,155,155
Text 300,230,"Jump 3",1,1
If foc=3 Color 255,255,255 Else Color 155,155,155
Text 500,230,Key$(keyJump3),1,1
If foc=4 Color 255,150,0 Else Color 155,155,155
Text 300,260,"Turn/Pick up",1,1
If foc=4 Color 255,255,255 Else Color 155,155,155
Text 500,260,Key$(keyTurn),1,1
Color 255,255,255
Text 400,290,"GAMEPAD",1,1
If foc=5 Color 255,150,0 Else Color 155,155,155
Text 300,320,"Jump 1",1,1
If foc=5 Color 255,255,255 Else Color 155,155,155
Text 500,320,"Button "+buttJump1,1,1
If foc=6 Color 255,150,0 Else Color 155,155,155
Text 300,350,"Jump 2",1,1
If foc=6 Color 255,255,255 Else Color 155,155,155
Text 500,350,"Button "+buttJump2,1,1
If foc=7 Color 255,150,0 Else Color 155,155,155
Text 300,380,"Jump 3",1,1
If foc=7 Color 255,255,255 Else Color 155,155,155
Text 500,380,"Button "+buttJump3,1,1
If foc=8 Color 255,150,0 Else Color 155,155,155
Text 300,410,"Turn/Pick up",1,1
If foc=8 Color 255,255,255 Else Color 155,155,155
Text 500,410,"Button "+buttTurn,1,1
If foc=9 Color 255,150,0 Else Color 155,155,155
Text 400,450,"RESTORE DEFAULTS",1,1
If foc=10 Color 255,150,0 Else Color 155,155,155
Text 400,480,"SAVE & EXIT",1,1
;inst
SetFont font1
Color 85,85,85
Text 400,580,"UP/DOWN=Select control, ENTER=Change, ESC=Exit",1,1

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()

Wend
PlaySound sMenuGo
screen=5
End Function

;////////////////////// 7. MODE SETUP /////////////////////////////
Function ModeSetup()
;FPS
period=1000/FPS
time=MilliSecs()-period

;MAIN LOOP
promo=0 : secrettim=0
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
	secrettim=secrettim-1
	If secrettim<1 Then secrettim=0
    gotim=gotim+1
	If gotim>20 
	 If KeyDown(1) Then go=-1
	 If KeyDown(28) Or JoyDown(1) 
	  If foc=4 And keytim=0 Then go=1 Else foc=4 : keytim=10
	 EndIf
	EndIf
	
	If keytim=0
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=6 : PlaySound sMenuSelect
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=6 : PlaySound sMenuSelect
	 If foc>4 Then foc=1
	 If foc<1 Then foc=4
	 If KeyDown(203) Or JoyXDir()=-1
	  keytim=10 : PlaySound sMenuBrowse
	  If foc=1 Then game=game-1
	  If foc=2 Then no_plays=no_plays-1 : keytim=6
	  If foc=3 Then no_dummies=no_dummies-1 : keytim=6
	 EndIf
	 If KeyDown(205) Or JoyXDir()=1
	  keytim=10 : PlaySound sMenuBrowse
	  If foc=1 Then game=game+1
	  If foc=2 Then no_plays=no_plays+1 : keytim=6
	  If foc=3 Then no_dummies=no_dummies+1 : keytim=6
	 EndIf
	 ;secret promo select!
	 If KeyDown(51) Then promo=promo-1 : keytim=6 : secrettim=100 : PlaySound sMenuBrowse
	 If KeyDown(52) Then promo=promo+1 : keytim=6 : secrettim=100 : PlaySound sMenuBrowse
	EndIf
	;checks
	If game<0 Then game=2
	If game>2 Then game=0
	If no_plays>4 Then no_plays=4
	If no_plays<1 Then no_plays=1
	If game=2 Then no_plays=4
	If no_dummies>(10-no_plays) Then no_dummies=(10-no_plays)
	If no_dummies<0 Then no_dummies=0
	no_humans=no_plays+no_dummies
	If no_humans>no_chars Then no_humans=no_chars
	If no_humans>10 Then no_humans=10
	If promo<0 Then promo=15
	If promo>15 Then promo=0
	
UpdateWorld
Next
RenderWorld tween#

;DISPLAY
TileImage gBumpzTile
DrawImage gBumpz2,400,60
;BOXES
y=200
For box=1 To 4
 If box=2 Then y=240
 If box=4 Then y=310
 ;left boxes
 If box=4 Then x=400 Else x=300
 If foc=box Then Color 155,0,0 Else Color 100,0,0
 Rect x-90,y-8,190,17,1
 If foc=box Then Color 255,0,0 Else Color 150,0,0
 Rect x-90,y-8,190,17,0
 ;right boxes
 If box=<3
  x=x+200
  If foc=box Then Color 60,60,60 Else Color 20,20,20
  Rect x-90,y-8,190,17,1
  If foc=box Then Color 150,150,150 Else Color 100,100,100
  Rect x-90,y-8,190,17,0
 EndIf
 y=y+30
Next
;TEXT
SetFont font1
If foc=1 Color 255,150,0 Else Color 155,155,155
Text 300,200,"Game Mode",1,1
If foc=1 Color 255,255,255 Else Color 155,155,155
If game=0 Then Text 500,200,"Practice",1,1
If game=1 Then Text 500,200,"Compete",1,1
If game=2 Then Text 500,200,"Tag Team",1,1
If foc=2 Color 255,150,0 Else Color 155,155,155
Text 300,240,"No. Players",1,1
If foc=2 Color 255,255,255 Else Color 155,155,155
Text 500,240,no_plays,1,1
If foc=3 Color 255,150,0 Else Color 155,155,155
Text 300,270,"No. Dummies",1,1
If foc=3 Color 255,255,255 Else Color 155,155,155
Text 500,270,no_dummies,1,1
If foc=4 Color 255,150,0 Else Color 155,155,155
Text 400,310,"PROCEED",1,1
;inst
SetFont font1
Color 85,85,85
Text 400,580,"UP/DOWN=Select option, LEFT/RIGHT=Change value, ENTER=Proceed, ESC=Exit",1,1
;secret
If secrettim>0
 Color 0,0,155 : Rect 210,342,190,17,1
 Color 0,0,255 : Rect 210,342,190,17,0
 Color 60,60,60 : Rect 410,342,190,17,1
 Color 150,150,150 : Rect 410,342,190,17,0
 Color 255,200,0 : Text 300,350,"Promo",1,1
 Color 255,255,255 
 If promo=0 Then Text 500,350,"None",1,1
 If promo>0 Then Text 500,350,textLevel$(promo),1,1
EndIf

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()

Wend
If go=-1 Then screen=1 : PlaySound sMenuBack
If go=1 Then screen=8 : PlaySound sMenuGo
End Function

;////////////////////// 8. CHARACTER SELECT /////////////////////////////
Function CharSelect()
;FPS
period=1000/FPS
time=MilliSecs()-period

;MAIN LOOP
If game=3 Or game=-1 Then no_humans=1 : no_plays=1
chosen=0
For cyc=1 To no_humans
 pChar(cyc)=0
Next
If game=-1 And saver>0 Then foc=saver Else foc=1
If game=3 Then foc=15
charSource=0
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
	 If KeyDown(1) Then go=-1
	 If KeyDown(28) Or JoyDown(1) 
	  If foc=0 And chosen=no_humans Then go=1
	  If no_humans=1 Then go=1
	 EndIf
	EndIf
	
	;checks
	chosen=0
	For cyc=1 To no_humans
 	 If pChar(cyc)>0 Then chosen=chosen+1
	Next
	
	If keytim=0 And gotim>20
	 If KeyDown(203) Or JoyXDir()=-1 Then foc=foc-1 : keytim=6 : PlaySound sMenuSelect
	 If KeyDown(205) Or JoyXDir()=1 Then foc=foc+1 : keytim=6 : PlaySound sMenuSelect
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-7 : keytim=6 : PlaySound sMenuSelect
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+7 : keytim=6 : PlaySound sMenuSelect
	 If KeyDown(57) Or JoyDown(2)
	  keytim=6 : PlaySound sMenuSelect
	  If chosen=no_humans Then foc=0 Else foc=Rnd(1,no_chars)
	 EndIf
	 If game>-1 And game<3
	  If chosen=no_humans
	   If foc>no_chars Then foc=0
	   If foc<0 Then foc=no_chars
	  Else
	   If foc>no_chars Then foc=1
	   If foc<1 Then foc=no_chars
	  EndIf
	 EndIf
	 If game=-1
	  If no_chars=charLimit
	   If foc>no_chars Then foc=1
	   If foc<1 Then foc=no_chars
	  Else
	   If foc>no_chars+1 Then foc=1
	   If foc<1 Then foc=no_chars+1
	  EndIf
	 EndIf
	 If game=3
	   If foc>no_chars Then foc=15
	   If foc<15 Then foc=no_chars
	 EndIf
	 ;select
	 If KeyDown(28) Or JoyDown(1)
	  keytim=10 : PlaySound sMenuBrowse
	  For cyc=1 To no_humans
	   If pChar(cyc)=0 And chosen<no_humans 
	    pChar(cyc)=foc : Exit 
       Else
        If pChar(cyc)=foc Then pChar(cyc)=0 : Exit
	   EndIf 
	  Next
	 EndIf
	 ;cloning
	 If game=-1
	  If KeyDown(54) And foc=<no_chars Then charSource=foc : PlaySound sClick : keytim=6
	  If KeyDown(157) And charSource=foc Then charSource=0 : PlaySound sClick : keytim=6
	  If KeyDown(157) And charSource>0 And charSource<>foc
	    PlaySound sClick : keytim=6
	    ;SetFont font3
        ;Outline("Copying "+charName$(charSource)+" to "+charName$(foc)+"...",400,300,0,0,0,255,100,0)
        ;Flip
	    charName$(foc)=charName$(charSource)
        For count=0 To 18
	     chartex(foc,count)=chartex(charSource,count)
	     rchar(foc,count)=rchar(charSource,count)
	     gchar(foc,count)=gchar(charSource,count)
	     bchar(foc,count)=bchar(charSource,count)
        Next
 		charModel(foc)=charModel(charSource)
 		charJump1(foc)=charJump1(charSource)
 		charJump2(foc)=charJump2(charSource)
 		charJump3(foc)=charJump3(charSource)
        charPhoto(foc)=CopyImage(charPhoto(charSource)) 
        MaskImage charPhoto(foc),105,0,0
        charSource=0 
        ;save
        SaveImage(charPhoto(foc),"data/photo"+foc+".bmp")
        fileout=WriteFile("data/player"+foc+".dat")
         WriteString fileout,charName$(foc)
 		 For count=0 To 18
		  WriteInt fileout,chartex(foc,count)
		  WriteInt fileout,rchar(foc,count)
		  WriteInt fileout,gchar(foc,count)
		  WriteInt fileout,bchar(foc,count)
 		 Next
 		 WriteInt fileout,charModel(foc)
 		 WriteInt fileout,charJump1(foc)
 		 WriteInt fileout,charJump2(foc)
 		 WriteInt fileout,charJump3(foc)
 		CloseFile(fileout)
        ;increment roster?
        If foc=no_chars+1
 	     no_chars=no_chars+1
         If no_chars>charLimit Then no_chars=charLimit
	     fileout=WriteFile("data/chars.dat")
	      WriteInt fileout,no_chars
	     CloseFile(fileout)
        EndIf
        LoadChars()
	  EndIf
	 EndIf
	EndIf ;if keytim=0
	
UpdateWorld
Next
RenderWorld tween#

;DISPLAY
TileImage gBumpzTile
DrawImage gBumpz2,400,60
If foc>0 And foc=<no_chars
 DrawImage charPhoto(foc),100,60
 SetFont font2
 Color 255,100,0
 Text 220,40,charName$(foc),1,1
 SetFont font1
 Outline(textJump$(charJump1(foc)),220,60,0,0,0,200,0,0)
 Outline(textJump$(charJump2(foc)),220,75,0,0,0,200,0,0)
 Outline(textJump$(charJump3(foc)),220,90,0,0,0,200,0,0)
EndIf
;BOXES
x=0 : y=150
sourceX=0 : sourceY=0
targetX=0 : targetY=0
For cyc=1 To no_chars
 x=x+100
 If x>700 Then y=y+100 : x=100
 For count=1 To no_humans
  If count>no_plays And no_humans>1 Then Color 0,0,100 Else Color 0,0,200
  If cyc=pChar(count) And no_humans>1 Then Rect x-45,y-31,90,80,1
 Next
 If charSource=cyc And game=-1
  sourceX=x : sourceY=y 
  Color 255,255,0
  Rect x-45,y-31,90,80,1
 EndIf
 If cyc=foc And game=-1 Then targetX=x : targetY=y 
 DrawImage charPhoto(cyc),x,y
 SetFont font1
 If foc=cyc Then Color 255,Rnd(130,230),0 Else Color 200,200,200
 If game=3 And cyc<15 Then DrawImage gBlackout,x,y : Color 100,100,100
 Text x,y+40,charName$(cyc),1,1
 SetFont font3
 For count=1 To no_humans
  If cyc=pChar(count) And no_humans>1 Then Outline(count,x,y,255,100,0,0,0,0)
 Next
 If foc=cyc Then Color 255,Rnd(130,230),0 Else Color 125,125,125
 Rect x-45,y-31,90,62,0
 Rect x-45,y+31,90,17,0
 If cyc=Champ Then DrawImage gBelt1,x,y+28
Next
;new wrestler slot
If game=-1 And no_chars<charLimit
 x=x+100
 If x>700 Then y=y+100 : x=100
 If foc=no_chars+1 And game=-1 Then targetX=x : targetY=y 
 DrawImage gNew,x,y
 SetFont font1
 If foc=no_chars+1 Then Color 255,Rnd(130,230),0 Else Color 200,200,200
 Text x,y+40,"New Wrestler",1,1
 If foc=no_chars+1 Then Color 255,Rnd(130,230),0 Else Color 125,125,125
 Rect x-45,y-31,90,62,0
 Rect x-45,y+31,90,17,0
EndIf
;plot clone line
If game=-1 And charSource>0 And foc<>charSource
 Color 255,200,0
 Line sourceX,sourceY,targetX,targetY
 Color 255,255,255
 Text 600,60,"Copy "+charName$(charSource)+" to "+charName$(foc)+"?",1,1
 Color 200,200,200
 Text 600,75,"(Press Right CTRL to proceed)",1,1
EndIf
;TEXT
If no_humans>1
 SetFont font1
 If foc=0 Then Color 155,0,0 Else Color 100,0,0
 Rect 310,532,190,17,1
 If foc=0 Then Color 255,0,0 Else Color 150,0,0
 Rect 310,532,190,17,0
 If foc=0 Color 255,150,0 Else Color 155,155,155
 Text 400,540,"PROCEED",1,1
 If chosen=no_humans Then Color 0,200,0 Else Color 255,255,255
 Text 100,540,chosen+"/"+no_humans+" Wrestlers",1,1
EndIf
;inst
SetFont font1
Color 85,85,85
Text 400,580,"CURSORS=Highlight character, SPACE=Randomize, ENTER=Select, ESC=Exit",1,1

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()

Wend
If go=-1 Then PlaySound sMenuBack Else PlaySound sMenuGo
If game=-1 ;editing visit
 If go=-1 Then screen=1
 If go=1 Then saver=pChar(1) : screen=3
EndIf
If game=>0 And game=<2 ;exhibtion visit
 If go=-1 Then screen=7
 If go=1 Then screen=9
EndIf
If game=3 ;story visit
 If go=-1 Then screen=11
 If go=1 Then storyProgress(slot)=1 : storyHealth(slot)=100 : storyChar(slot)=pChar(1) : saver=pChar(1) : screen=3
EndIf
End Function

;////////////////////// 9. ARENA SETUP /////////////////////////////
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
	 If KeyDown(1) Then go=-1
	 If KeyDown(28) Or JoyDown(1) 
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
	  If foc=1 Then stage=stage-1
	  If foc=2 Then optAtmos=optAtmos-1
	  If foc=3 Then no_items=no_items-1 : keytim=6
	  If foc=4 Then itemSelection=itemSelection-1
	  If foc=5 Then itemLayout=itemLayout-1
	 EndIf
	 If KeyDown(205) Or JoyXDir()=1
	  keytim=6 : PlaySound sMenuBrowse
	  If foc=1 Then stage=stage+1
	  If foc=2 Then optAtmos=optAtmos+1
	  If foc=3 Then no_items=no_items+1 : keytim=6
	  If foc=4 Then itemSelection=itemSelection+1
	  If foc=5 Then itemLayout=itemLayout+1
	 EndIf
	 If KeyDown(57) Or JoyDown(2)
	  keytim=6 : PlaySound sMenuBrowse
	  If foc=1 Then stage=Rnd(1,no_stages)
	  If foc=2 Then optAtmos=Rnd(0,2)
	  If foc=3 Then no_items=Rnd(0,20)
	  If foc=4 Then itemSelection=Rnd(-1,items_available)
	  If foc=5 Then itemLayout=Rnd(0,2)
	 EndIf
	EndIf
	;checks
	If stage<1 Then stage=no_stages
	If stage>no_stages Then stage=1
	If optAtmos<0 Then optAtmos=2
	If optAtmos>2 Then optAtmos=0
	If no_items<0 Then no_items=0
	If no_items>20 Then no_items=20
	If itemSelection<-2 Then itemSelection=items_available
	If itemSelection>items_available Then itemSelection=-2
	If itemLayout<0 Then itemLayout=2
	If itemLayout>2 Then itemLayout=0	
	
UpdateWorld
Next
RenderWorld tween#

;DISPLAY
TileImage gBumpzTile
DrawImage gBumpz2,400,60
;BOXES
y=290
For box=1 To 6
 If box=3 Then y=360
 If box=6 Then y=460
 ;left boxes
 If box=<5 Then x=300 Else x=400
 If foc=box Then Color 155,0,0 Else Color 100,0,0
 Rect x-90,y-8,190,17,1
 If foc=box Then Color 255,0,0 Else Color 150,0,0
 Rect x-90,y-8,190,17,0
 ;right boxes
 If box=<5
  x=x+200
  If foc=box Then Color 60,60,60 Else Color 20,20,20
  Rect x-90,y-8,190,17,1
  If foc=box Then Color 150,150,150 Else Color 100,100,100
  Rect x-90,y-8,190,17,0
 EndIf
 y=y+30
Next
;TEXT
DrawImage gStage(stage),400,200
Outline("Hi: "+HiScore(stage),303,140,0,0,0,255,200,0)
SetFont font1
If foc=1 Color 255,150,0 Else Color 155,155,155
Text 300,290,"Stage",1,1
If foc=1 Color 255,255,255 Else Color 155,155,155
Text 500,290,textStage$(stage),1,1
If foc=2 Color 255,150,0 Else Color 155,155,155
Text 300,320,"Atmosphere",1,1
If foc=2 Color 255,255,255 Else Color 155,155,155
If stage=<3 And optAtmos=0 Then Text 500,320,"Empty",1,1
If stage=<3 And optAtmos=1 Then Text 500,320,"Half full",1,1
If stage=<3 And optAtmos=2 Then Text 500,320,"Full",1,1
If stage=>4 And stage=<7 And optAtmos=0 Then Text 500,320,"Daytime",1,1
If stage=>4 And stage=<7 And optAtmos=1 Then Text 500,320,"Dusk",1,1
If stage=>4 And stage=<7 And optAtmos=2 Then Text 500,320,"Nightime",1,1
If stage=>8 And stage=<9 And optAtmos=0 Then Text 500,320,"Light",1,1
If stage=>8 And stage=<9 And optAtmos=1 Then Text 500,320,"Dark",1,1
If stage=>8 And stage=<9 And optAtmos=2 Then Text 500,320,"Disco",1,1
If stage=10 And optAtmos=0 Then Text 500,320,"Light",1,1
If stage=10 And optAtmos=1 Then Text 500,320,"Dark",1,1
If stage=10 And optAtmos=2 Then Text 500,320,"Disco",1,1
If foc=3 Color 255,150,0 Else Color 155,155,155
Text 300,360,"No. Items",1,1
If foc=3 Color 255,255,255 Else Color 155,155,155
Text 500,360,no_items,1,1
If foc=4 Color 255,150,0 Else Color 155,155,155
Text 300,390,"Item Selection",1,1
If foc=4 Color 255,255,255 Else Color 155,155,155
If itemSelection=-2 Then Text 500,390,"One of Each",1,1
If itemSelection=-1 Then Text 500,390,"Random",1,1
If itemSelection=0 Then Text 500,390,"Standard",1,1
If itemSelection=1 Then Text 500,390,"Wooden Tables",1,1
If itemSelection=2 Then Text 500,390,"Announcing Desks",1,1
If itemSelection=3 Then Text 500,390,"Ladders",1,1
If itemSelection=4 Then Text 500,390,"Wire Boxes",1,1
If itemSelection=5 Then Text 500,390,"Wooden Crates",1,1
If itemSelection=6 Then Text 500,390,"TNT",1,1
If itemSelection=7 Then Text 500,390,"Glass Panes",1,1
If itemSelection=8 Then Text 500,390,"Glass Boxes",1,1
If itemSelection=9 Then Text 500,390,"Glass Tables",1,1
If itemSelection=10 Then Text 500,390,"Metal Boxes",1,1
If itemSelection=11 Then Text 500,390,"Metal Tables",1,1
If itemSelection=12 Then Text 500,390,"Steel Chairs",1,1
If itemSelection=13 Then Text 500,390,"Trashcans",1,1
If foc=5 Color 255,150,0 Else Color 155,155,155
Text 300,420,"Item Layout",1,1
If foc=5 Color 255,255,255 Else Color 155,155,155
If itemLayout=0 Then Text 500,420,"Standard",1,1
If itemLayout=1 Then Text 500,420,"Scattered close",1,1
If itemLayout=2 Then Text 500,420,"Scattered far",1,1
If foc=6 Color 255,150,0 Else Color 155,155,155
Text 400,460,"PROCEED",1,1
;inst
SetFont font1
Color 85,85,85
Text 400,580,"UP/DOWN=Select option, LEFT/RIGHT=Change value, SPACE=Randomize, ENTER=Proceed, ESC=Exit",1,1

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()

Wend
If go=-1 Then screen=8 : PlaySound sMenuBack
If go=1 Then screen=4 : PlaySound sMenuGo
End Function

;/////////////// 11. STORY SLOT SELECT /////////////////////////////
Function StorySlot()
;FPS
period=1000/FPS
time=MilliSecs()-period

;MAIN LOOP
keytim=0 : go=0 : gotim=0 : slot=1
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
	 If KeyDown(1) Then go=-1
	 If KeyDown(28) Or JoyDown(1) Then go=1
	EndIf
	
	If keytim=0
	 If KeyDown(200) Or JoyYDir()=-1 Then slot=slot-1 : keytim=6 : PlaySound sMenuSelect
	 If KeyDown(208) Or JoyYDir()=1 Then slot=slot+1 : keytim=6 : PlaySound sMenuSelect
	 If KeyDown(14)
	  PlaySound sTrash : keytim=10
	  storyChar(slot)=0 : storyProgress(slot)=0 : storyHealth(slot)=0
	  SaveProgress()
	 EndIf
	EndIf
	;checks
	If slot<1 Then slot=1
	If slot>3 Then slot=3
	
UpdateWorld
Next
RenderWorld tween#

;DISPLAY
TileImage gBumpzTile
DrawImage gBumpz2,400,60
;TEXT
y=250
For cyc=1 To 3
 If slot=cyc Then Color 155,0,0 Else Color 100,0,0
 Rect 270,y-31,260,62,1
 If slot=cyc Then Color 255,0,0 Else Color 150,0,0
 Rect 270,y-31,260,62,0
 If storyProgress(cyc)>0
  DrawImage charPhoto(storyChar(cyc)),320,y
  SetFont font1
  If cyc=slot Then Color 255,200,0 Else Color 155,100,0
  Text 440,y-15,charName$(storyChar(cyc)),1,1
  If cyc=slot Then Color 255,255,255 Else Color 155,155,155
  If storyProgress(cyc)=<15 Then Text 440,y,"Progress: "+storyProgress(cyc)+"/15",1,1
  If storyProgress(cyc)>15 Then Text 440,y,"Progress: COMPLETED",1,1
  If cyc=slot Then Color 255,100,255 Else Color 155,0,155
  Text 440,y+15,"Health: "+storyHealth(cyc)+"%",1,1
 Else
  SetFont font3
  If cyc=slot Then Color 255,200,0 Else Color 155,155,155
  Text 400,y,"EMPTY",1,1
 EndIf
 y=y+80
Next
;inst
SetFont font1
Color 85,85,85
Text 400,580,"UP/DOWN=Select slot, ENTER=Proceed, ESC=Exit",1,1

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()

Wend
If go=-1 Then screen=1 : PlaySound sMenuBack
If go=1 And storyProgress(slot)>0 Then screen=10 : PlaySound sMenuGo
If go=1 And storyProgress(slot)=0 Then screen=8 : PlaySound sMenuGo
End Function

;////////////////////// 10. STORY MODE /////////////////////////////
Function StoryMode()
SaveProgress()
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
	 If KeyDown(1) Then go=-1
	 If KeyDown(28) Or JoyDown(1) Then go=1
	EndIf
	
	If keytim=0
	 If storyProgress(slot)=>16
	  If KeyDown(203) Or JoyXDir()=-1 Then level=level-1 : keytim=6 : PlaySound sMenuSelect
	  If KeyDown(205) Or JoyXDir()=1 Then level=level+1 : keytim=6 : PlaySound sMenuSelect
	  If KeyDown(200) Or JoyXDir()=-1 Then level=level-5 : keytim=6 : PlaySound sMenuSelect
	  If KeyDown(208) Or JoyXDir()=1 Then level=level+5 : keytim=6 : PlaySound sMenuSelect
	 Else
	  level=storyProgress(slot)
	 EndIf
	 If KeyDown(29) And KeyDown(32) And KeyDown(50)
	  keytim=10 : PlaySound sCheer1
      storyProgress(slot)=16 : completed=1 : SaveProgress()
     EndIf
	EndIf
	;checks
	If level<1 Then level=1
	If level>15 Then level=15
	
UpdateWorld
Next
RenderWorld tween#

;DISPLAY
TileImage gBumpzTile
DrawImage gBumpz2,400,60
DrawImage charPhoto(storyChar(slot)),100,60
SetFont font2
Color 255,100,0
Text 220,50,charName$(storyChar(slot)),1,1
SetFont font3
If storyHealth(slot)=>70 Then Color 0,200,0 Else Color 200,0,0
Text 220,75,storyHealth(slot)+"%",1,1
;BOXES
x=100 : y=185
For box=1 To 15
 If storyProgress(slot)=>box Then DrawImage gLevelA(box),x,y Else DrawImage gLevelB(box),x,y
 If storyProgress(slot)=>box Then Color 150,150,150 Else Color 80,80,80
 If level=box Then Color 255,Rnd(130,200),0
 Rect x-70,y-50,140,100,0
 Rect x-70,y+50,140,17,0
 SetFont font1
 If storyProgress(slot)=>box Then Text x,y+58,box+". "+textLevel$(box),1,1 Else Text x,y+58,box+". ???",1,1
 x=x+145
 If x>700 Then y=y+132 : x=100
Next
;inst
SetFont font1
Color 85,85,85
If storyProgress(slot)=>16 Then Text 400,580,"LEFT/RIGHT=Select level, ENTER=Proceed, ESC=Exit",1,1 Else Text 400,580,"ENTER=Proceed, ESC=Exit",1,1

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()

Wend
If go=-1 Then screen=11 : PlaySound sMenuBack
If go=1 Then GetLevel() : screen=4 : PlaySound sMenuGo
End Function

;SAVE STORY PROGRESS
Function SaveProgress()
 fileout=WriteFile("data/story.dat")
  WriteInt fileout,completed
  For count=1 To 3
	WriteInt fileout,storyChar(count)
	WriteInt fileout,storyProgress(count)
	WriteInt fileout,storyHealth(count)
  Next
 CloseFile(fileout)
End Function

;LOADING GAME SCREEN
Function Loading(cyc)
  Cls
  TileImage gBumpzTile
  DrawImage gStage(stage),400,330
  DrawImage gBumpz1,400,160
  SetFont font3
  Color 255,155,0
  Text 400,480,"Please Wait",1,1
  ;portraits
  If cyc>0
   x=440-(no_plays*40)
   For count=1 To cyc
    If count=<no_plays Then DrawImage charPhoto(pChar(count)),x,400
    If ChampLine=1 And pChar(count)=Champ Then DrawImage gBelt1,x,430
    x=x+80
   Next
  EndIf
End Function

;LOADING MENU SCREEN
Function LoadingMenu()
  Cls
  TileImage gBumpzTile
  DrawImage gBumpz1,400,300
  SetFont font3
  Color 255,155,0
  Text 400,480,"Loading",1,1
  SetFont font1 : Color 255,255,255
  Text 400,500,"Please wait...",1,1
 Flip
End Function

;///////////////////// 2. HOSPITAL SEQUENCE ///////////////////////////////////
Function Hospital()
;loading...
LoadingMenu()
;camera
camPivot=CreatePivot()
cam=CreateCamera()
CameraViewport cam,0,0,GraphicsWidth(),GraphicsHeight()
CameraRange cam,1,1000
;light
AmbientLight 120,120,120
light=CreateLight(1)
lightPivot=CreatePivot()

;arena
arena=LoadAnimMesh("world/hospital/hospital.3ds")
RotateEntity arena,0,0,0
ScaleEntity arena,.4,.4,.4
EntityOrder arena,9
AmbientLight 120,120,120

;PPPPPPP PLAYER PPPPPPPPPPPPPP
pChar(1)=storyChar(slot) : pChar(2)=50 : no_humans=2
For cyc=1 To no_humans
 ;models
 p(cyc)=LoadAnimMesh("model/body"+charModel(pChar(cyc))+".3ds");0
 If cyc=1 Then LoadAnimSeq p(cyc),"model/bedded.3ds";1
 If cyc=2 Then LoadAnimSeq p(cyc),"model/gesture03.3ds";1
 ScaleEntity p(cyc),.4,.4,.4
 Animate p(cyc),1,0.2,1,0
 EntityOrder p(cyc),8
 ;TEXTURING
 limb(cyc,0)=FindChild(p(cyc),"Head")
 limb(cyc,1)=FindChild(p(cyc),"Hair")
 limb(cyc,2)=FindChild(p(cyc),"LongHair")
 limb(cyc,3)=FindChild(p(cyc),"Neck")
 limb(cyc,4)=FindChild(p(cyc),"Body")
 limb(cyc,5)=FindChild(p(cyc),"Back")
 limb(cyc,6)=FindChild(p(cyc),"R_Bicep")
 limb(cyc,7)=FindChild(p(cyc),"L_Bicep")
 limb(cyc,8)=FindChild(p(cyc),"R_Arm")
 limb(cyc,9)=FindChild(p(cyc),"L_Arm")
 limb(cyc,10)=FindChild(p(cyc),"R_Hand")
 limb(cyc,11)=FindChild(p(cyc),"L_Hand")
 limb(cyc,12)=FindChild(p(cyc),"Hips")
 limb(cyc,13)=FindChild(p(cyc),"R_Thigh")
 limb(cyc,14)=FindChild(p(cyc),"L_Thigh")
 limb(cyc,15)=FindChild(p(cyc),"R_Leg")
 limb(cyc,16)=FindChild(p(cyc),"L_Leg")
 limb(cyc,17)=FindChild(p(cyc),"R_Foot")
 limb(cyc,18)=FindChild(p(cyc),"L_Foot")
 For limber=0 To 18
	EntityTexture limb(cyc,limber),tex(chartex(pChar(cyc),limber)),0,1
	EntityColor limb(cyc,limber),rchar(pChar(cyc),limber),gchar(pChar(cyc),limber),bchar(pChar(cyc),limber)
	If chartex(pChar(cyc),limber)=0 Then EntityAlpha limb(cyc,limber),0 Else EntityAlpha limb(cyc,limber),1
	randy=Rnd(1,3)
	If cyc=1 And limber>0 Then EntityTexture limb(cyc,limber),tScar(randy),0,2
	If cyc=1 And limber=0 Then EntityTexture limb(cyc,limber),tBlood(2),0,2
 Next 
Next

;PROMO ISSUES
promo=200 : actor=2 : no_actors=PromoCast(promo)
promotim=PromoLength(promo)
pX#(1)=-81 : pZ#(1)=26 : pY#(1)=14 : pYA#(1)=-90 : pXA#(1)=270
pX#(2)=-80 : pZ#(2)=10 : pY#(2)=0 : pXA#(2)=0
PointEntity p(2),p(1) : pYA#(2)=EntityYaw(p(2))
camx#=pX#(actor)+40 : camy#=pY#(actor)+40 : camz#=pZ#(actor)+40

;STATUS
storyHealth(slot)=Rnd(0,100)
If storyHealth(slot)=<optInjury Then storyHealth(slot)=0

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
	
	;TIMERS
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	If promotim>10 And promotim<PromoLength(promo)-10 And keytim=0
	 If KeyDown(1) Or KeyDown(28) Or KeyDown(keyJump1) Or KeyDown(keyJump2) Or KeyDown(keyJump3) Or KeyDown(keyTurn) Or JoyDown(buttJump1) Or JoyDown(buttJump2) Or JoyDown(buttJump3) Or JoyDown(buttTurn)
	  promotim=promotim-100 : keytim=6 : PlaySound sClick
	  If promotim<10 Then promotim=10
	 EndIf
	EndIf
	promotim=promotim-1
	If promotim<1 Then promotim=0
	
	;cccccccccccccccccccccccccccccccccccc
	For cyc=1 To no_humans
     ;promo issues
     If promotim>0 
      pSpeakTim(cyc)=pSpeakTim(cyc)-1
      If pSpeakTim(cyc)<1 Then pSpeakTim(cyc)=0
      If pSpeaking(cyc)=1
       If pSpeakTim(cyc)=0 Then pSpeak(cyc)=Rnd(0,4) : pSpeakTim(cyc)=Rnd(5,10) 
       If pSpeak(cyc)=0 Then pSpeak(cyc)=1
       EntityTexture limb(cyc,0),tSpeak(pSpeak(cyc)),0,3
      Else
       EntityTexture limb(cyc,0),tSpeak(1),0,3
      EndIf
     EndIf
	 ;Display Player
	 PositionEntity p(cyc),pX#(cyc),pY#(cyc),pZ#(cyc)
	 RotateEntity p(cyc),pXA#(cyc),pYA#(cyc),0	
	;end control cycle
	Next
	;ccccccccccccccccccccccccccccccccccc
	
	;LIGHTING
	LightColor light,255,255,255
    PositionEntity light,0,100,0
	PositionEntity lightPivot,0,25,-200
    PointEntity light,lightPivot

	;CAMERA
 	tcamx#=-71 : tcamy#=30 : tcamz#=15
 	camxa#=0 : camya#=0 : camza#=0 : follow=2  
    ;find  
    camspeed#=0.2
    If camx#<tcamx# Then camx#=camx#+camspeed#
 	If camx#>tcamx# Then camx#=camx#-camspeed#
 	If camy#<tcamy# Then camy#=camy#+camspeed#
 	If camy#>tcamy# Then camy#=camy#-camspeed#
 	If camz#<tcamz# Then camz#=camz#+camspeed#
 	If camz#>tcamz# Then camz#=camz#-camspeed#
    ;position camera
	PositionEntity cam,camx#,camy#,camz#
	RotateEntity cam,camxa#,camya#,camza#
	If follow>0
	 If follow=1 Then PositionEntity camPivot,pX#(camfoc),pY#(camfoc)+20,pZ#(camfoc) : PointEntity cam,camPivot
	 If follow=2 Then PointEntity cam,limb(actor,0)
	EndIf
	
UpdateWorld
Next 
RenderWorld tween#

;promo
If promotim>0 Then GetPromo()

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()

Wend
;free entities
FreeEntity p(1) : FreeEntity p(2)
FreeEntity arena
FreeEntity light
FreeEntity lightPivot
FreeEntity cam
FreeEntity camPivot
If storyHealth(slot)>0
 screen=10
Else
 storyChar(slot)=0 : storyProgress(slot)=0 : storyHealth(slot)=0 : SaveProgress() : screen=1
EndIf
End Function