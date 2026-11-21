;//////////////////////////////////////////////////////////////////////////////
;-------------------------- POPCORN: INTRO & CREDITS --------------------------
;//////////////////////////////////////////////////////////////////////////////

;--------------------------------------------------------------------------
;/////////////////////////// INTRO SEQUENCE ///////////////////////////////
;--------------------------------------------------------------------------
Function Intro()
;intro material
tCrowd=LoadAnimTexture("World/Sprites/Crowders.png",4,512,128,0,4)
;load location
gamSet=7 : gamMovie=1
LoadSet()
;load atmos
optLight=1 : optAtmos=7 : optFog=2
LoadAtmos() 
;adjust camera
camType=99
camX#=120 : camY#=100 : camZ#=130
PositionEntity cam,camX#,camY#,camZ# 
;get screens
tVideo(1)=LoadTexture("Graphics/Intro/Logo.JPG")
;tVideo(10)=tVideo(1)
For count=1 To 7
 tVideo(1+count)=LoadTexture("Graphics/Intro/Game0"+count+".JPG")
Next
EntityTexture FindChild(world,"Screen"),tVideo(1)
;crowd ambience
StopChannel chTheme
LoopSound sCrowd
chAtmos=PlaySound(sCrowd)
ChannelVolume chAtmos,0.3
;frame rating
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
page=1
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
	;If k=ticks Then CaptureWorld
	
	;PORTAL
	If gotim>50
	 If KeyDown(1) Or KeyDown(28) Or MouseDown(1) Then go=1
	EndIf
	
	;SHOW FOOTAGE
	oldPage=page
    gotim=gotim+1
    ;welcome effect
    If page=1 And gotim=50 Then ProduceSound(sWelcome,0,0.5)
    ;adjust scene & react
	If gotim>200 Or (page=>2 And gotim>110)
	 page=page+1 : gotim=1
	 If page=2 Then ProduceSound(sPopReact(4),0,0.5) : ProduceSound(sArtReact(3),0,0.5) ;Fed Booker
	 If page=3 Then ProduceSound(sPopReact(2),0,0.5) : ProduceSound(sArtReact(1),0,0.5) ;MDickie Show
	 If page=4 Then ProduceSound(sPopReact(5),0,0.5) : ProduceSound(sArtReact(4),0,0.5) ;WMPire
	 If page=5 Then ProduceSound(sPopReact(3),0,0.5) : ProduceSound(sArtReact(4),0,0.5) ;Popscene
	 If page=6 Then ProduceSound(sPopReact(1),0,0.5) : ProduceSound(sArtReact(2),0,0.5) ;Sure Shot
	 If page=7 Then ProduceSound(sPopReact(2),0,0.5) : ProduceSound(sArtReact(3),0,0.5) ;Wrecked
	 If page=8 Then ProduceSound(sPopReact(5),0,0.5) : ProduceSound(sArtReact(5),0,0.5) ;Popcorn    
	EndIf
	;update screen
	If page<>oldPage And page=<8
	 EntityTexture FindChild(world,"Screen"),tVideo(page)
	EndIf
	;leaving process 
	If page>9 Then go=1 

    ;ATMOSPHERE
    ManageAtmos()

    ;CAMERA
    camTX#=-50 : camTY#=70 : camTZ#=-52 
    If page=>9 Then camTX#=50 : camTY#=100 : camTZ#=-130
    Camera()
	
 UpdateWorld
 Next
 RenderWorld 1

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;restore sound
;FilmLoader("Please Wait","Loading Game")
StopChannel chAtmos
LoopSound sTheme
chTheme=PlaySound(sTheme)
;remove atmospherics
FreeEntity world
FreeEntity cam
FreeEntity camPivot
FreeEntity light
FreeEntity lightPivot
FreeEntity dummy
;remove screens
For count=1 To 8
 FreeTexture tVideo(count)
Next
;proceed
gamMovie=0
screen=1
End Function

;---------------------------------------------------------------------
;/////////////////////////// 1. TITLES ///////////////////////////////
;---------------------------------------------------------------------
Function Titles()
;restore theme
ChannelVolume chTheme,1.0
ChannelPitch chTheme,44010
;frame rating
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
slot=1 : screenAgenda=0
game=0 : foc=1 : oldfoc=foc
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
	If gotim>30 And keytim=0
	 ;leave
	 If KeyDown(1) And gotim>30 Then go=-1
	 If MouseDown(1) And foc=4 Then go=-1
	 ;proceed
	 If MouseDown(1) And foc=<3 Then go=1
	EndIf
	
 UpdateWorld
 Next
 RenderWorld tween#

 ;DISPLAY
 TileImage gTile
 DrawImage gLogo(1),400,270
 DrawImage gMDickie,400,510
 ;DrawImage gMDickie,680,535
 ;options
 y=180
 SetFont font(1)
 If gotim>25
  If gotim<30 Then foc=1
  DrawOption(1,400,y,"CAREER","",0,0)
 EndIf
 If gotim>20
  If gotim<25 Then foc=2
  DrawOption(2,400,y+40,"EDITOR","",0,0)
 EndIf
 If gotim>15
  If gotim<20 Then foc=3
  DrawOption(3,400,y+80,"CREDITS","",0,0)
 EndIf
 If gotim>10
  If gotim<15 Then foc=4
  DrawOption(4,400,y+130,"<<< QUIT <<<","",0,0)
 EndIf
 ;version
 SetFont font(1)
 Outline("Version 1.2",540,445,150,150,150,210,210,210)
 ;cursor
 If foc<>oldfoc And gotim>30 Then oldfoc=foc : PlaySound sMenuSelect
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;proceed
If go=1 Then PlaySound sMenuGo Else PlaySound sMenuBack
If go=1 
 If foc=1 Then game=1 : screen=13 ;career
 If foc=2 Then screenAgenda=1 : screen=2 ;editor
 If foc=3 Then screen=17 ;credits
EndIf 
If go=-1 Then screen=18
End Function

;---------------------------------------------------------------------
;///////////////////////// 17. CREDITS ///////////////////////////////
;---------------------------------------------------------------------
Function Credits()
;frame rating
period=1000/FPS
time=MilliSecs()-period
PlaySound sPopReact(5)
;MAIN LOOP
go=0 : gotim=0 : keytim=10 : scroll#=0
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
	If gotim>50 
	 If KeyDown(1) Or MouseDown(1) Then go=1
	EndIf
	
	;scroller
	If gotim>25
	 scroll#=scroll#-1
	 If KeyDown(200) Then scroll#=scroll#-9
	 If KeyDown(208) Then scroll#=scroll#+10
	 If scroll#<-2150 Then scroll#=500
	 If scroll#>500 Then scroll#=-2150
	EndIf
	
 UpdateWorld
 Next
 RenderWorld tween#

 ;DISPLAY
 TileImage gTile
 DrawImage gLogo(1),400,270+scroll#
 SetFont font(2)
 Outline("This game was made single-handedly in",400,475+scroll#,120,120,70,255,200,150)
 Outline("a couple of months. Consider that...",400,500+scroll#,120,120,70,255,200,150)
 ;credits
 Outline("CONCEPT",400,560+scroll#,0,0,0,255,255,255)
 Outline("© MDickie 2005",400,580+scroll#,255,255,255,0,0,0)
 Outline("GAME DESIGN",400,620+scroll#,0,0,0,255,255,255)
 Outline("Mat Dickie",400,640+scroll#,255,255,255,0,0,0)
 Outline("PROGRAMMING",400,680+scroll#,0,0,0,255,255,255)
 Outline("Mat Dickie",400,700+scroll#,255,255,255,0,0,0)
 Outline("2D GRAPHICS",400,740+scroll#,0,0,0,255,255,255)
 Outline("Mat Dickie",400,760+scroll#,255,255,255,0,0,0)
 Outline("3D MODELLING",400,800+scroll#,0,0,0,255,255,255)
 Outline("Mat Dickie",400,820+scroll#,255,255,255,0,0,0)
 Outline("ANIMATION",400,860+scroll#,0,0,0,255,255,255)
 Outline("Mat Dickie",400,880+scroll#,255,255,255,0,0,0)
 Outline("TEXTURING",400,920+scroll#,0,0,0,255,255,255)
 Outline("Mat Dickie",400,940+scroll#,255,255,255,0,0,0)
 Outline("SOUND FX",400,980+scroll#,0,0,0,255,255,255)
 Outline("Mat Dickie",400,1000+scroll#,255,255,255,0,0,0)
 Outline("THEME MUSIC",400,1040+scroll#,0,0,0,255,255,255)
 Outline("Mat Dickie",400,1060+scroll#,255,255,255,0,0,0)
 Outline("SCRIPT WRITING",400,1100+scroll#,0,0,0,255,255,255)
 Outline("Mat Dickie",400,1120+scroll#,255,255,255,0,0,0)
 Outline("PUBLISHING",400,1160+scroll#,0,0,0,255,255,255)
 Outline("Mat Dickie",400,1180+scroll#,255,255,255,0,0,0)
 ;extras
 Outline("THANKS",400,1230+scroll#,0,0,0,255,255,255)
 Outline("To all the true fans that supported my",400,1250+scroll#,255,255,255,0,0,0)
 Outline("break from wrestling and gave a guy room",400,1270+scroll#,255,255,255,0,0,0)
 Outline("to breathe. Your reward is coming!",400,1290+scroll#,255,255,255,0,0,0)
 DrawImage gMDickie,403,1380+scroll#
 Outline("ALSO AVAILABLE:",400,1475+scroll#,120,120,70,255,200,150)
 ;game A
 DrawImage gGameA,400,1580+scroll#
 SetFont font(2)
 Outline("Booking MPire",400,1667+scroll#,0,0,0,255,255,255)
 SetFont font(1)
 Outline("(The ultimate wrestling industry simulation)",400,1685+scroll#,255,255,255,0,0,0)
 ;game B
 DrawImage gGameB,400,1790+scroll#
 SetFont font(2)
 Outline("Popscene",400,1877+scroll#,0,0,0,255,255,255)
 SetFont font(1)
 Outline("(The ultimate music industry simulation)",400,1895+scroll#,255,255,255,0,0,0)
 ;game C
 DrawImage gGameC,400,1995+scroll#
 SetFont font(2)
 Outline("Evolution Of The MPire",400,2085+scroll#,0,0,0,255,255,255)
 SetFont font(1)
 Outline("(The best of MDickie 2002-2004)",400,2103+scroll#,255,255,255,0,0,0)

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
PlaySound sMenuGo
screen=1
End Function

;-------------------------------------------------------------------
;///////////////////////// 18. OUTRO ///////////////////////////////
;-------------------------------------------------------------------
Function Outro()
;frame rating
period=1000/FPS
time=MilliSecs()-period
ChannelVolume chTheme,0.3
;MAIN LOOP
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
	
	;PORTAL
    gotim=gotim+1
	If gotim>50 
	 If KeyDown(1) Or MouseDown(1) Or gotim>300 Then go=1
	EndIf
	
 UpdateWorld
 Next
 RenderWorld tween#

 ;DISPLAY
 TileImage gTile
 DrawImage gLogo(1),400,270
 SetFont font(3)
 Outline("THE POWER YOU POSSESS IN THIS GAME DOES",400,470,50,0,0,180,0,0)
 Outline("NOT EXTEND TO THE OUTSIDE WORLD!",400,505,50,0,0,180,0,0)
 SetFont font(2)
 Outline("Do not film your friends and family without their express permission...",400,540,115,100,75,215,200,170)

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;save & leave
SaveProgress()
SaveWorld()
SaveChars() 
screen=0
End Function