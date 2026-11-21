;//////////////////////////////////////////////////////////////////////////////
;-------------------------- POPSCENE: INTRO & CREDITS -------------------------
;//////////////////////////////////////////////////////////////////////////////

;////////////////////// INTRO ///////////////////////////////////////
Function Intro()
;intro material
tMDickie=LoadTexture("World/Intro/LogoA.jpg")
tPopscene=LoadTexture("World/Intro/LogoB.jpg")
font(1)=LoadFont("helvetica",15,1,0,0)
gTile=LoadImage("Graphics/Tile.bmp")
gMenuBox(1)=LoadImage("Graphics/Menu Boxes/Menu1A.bmp")
MaskImage gMenuBox(1),255,0,255
gMenuBox(5)=LoadImage("Graphics/Menu Boxes/Menu2A.bmp")
MaskImage gMenuBox(5),255,0,255
sJingle=LoadSound("Sound/Jingle.wav")
sStep=LoadSound("Sound/Step.wav")
sShuffle=LoadSound("Sound/Shuffle.wav")
sImpact=LoadSound("Sound/Impact.wav")
sFall=LoadSound("Sound/Fall.wav")
sPain=LoadSound("Sound/Pain.wav")
;camera
cam=CreateCamera()
CameraViewport cam,0,0,GraphicsWidth(),GraphicsHeight()
PositionEntity cam,0,15,-60
RotateEntity cam,0,0,0
CameraClsMode cam,0,1
;lights
light=CreateLight(1)
PositionEntity light,0,10,-30
AmbientLight 150,150,150
;load sequence
intro=LoadAnimMesh("World/Intro/Intro.3ds")
ScaleEntity intro,0.4,0.4,0.4
Animate intro,3,1.25
PositionEntity intro,0,-1,0
RotateEntity intro,0,180,0
ColorModel(intro,0)
EntityTexture FindChild(intro,"Logo"),tMDickie
PointEntity light,intro
;frame rating
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
PlaySound sJingle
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
	If gotim>50 
	 If KeyDown(1) Or MouseDown(1) Then gotim=380
	EndIf
	
	;SEQUENCE
	If gotim<130
	 stepTim=stepTim+1
	 If stepTim=10 Then PlaySound sShuffle
	 If stepTim>20 Then PlaySound sStep : stepTim=0
	EndIf
	If gotim=130 Then PlaySound sImpact : PlaySound sPain
	If gotim=145 Then PlaySound sPain
	If gotim=160 Then PlaySound sImpact  : PlaySound sArtReact(1)
	If gotim=175 Then PlaySound sFall
	If gotim=195 Then PlaySound sPain 
	If gotim=225 Then PlaySound sFall  
	If gotim=295 Then PlaySound sStep : PlaySound sShuffle
	If gotim=312 Then PlaySound sImpact : EntityTexture FindChild(intro,"Logo"),tPopscene
	If gotim=315 Then PlaySound sPopReact(5)
	If gotim=340 Then PlaySound sStep : PlaySound sShuffle 
	;color fading
	If gotim>250 And fader<255
	 fader=fader+8
	 ColorModel(intro,fader)
	EndIf
	;auto leave
	If gotim=381 Then EntityTexture FindChild(intro,"Logo"),tPopscene
	If gotim>385 Then go=1
	
 UpdateWorld
 Next
 TileImage gTile
 RenderWorld 1

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then GetShot()

Wend
;init theme
Loader("Please Wait","Loading images...")
LoopSound sTheme
chSong=PlaySound(sTheme)
;free material
FreeEntity cam
FreeEntity light
FreeEntity intro
FreeTexture tMDickie
FreeTexture tPopscene
FreeSound sJingle
FreeSound sStep
FreeSound sShuffle
FreeSound sImpact
FreeSound sFall
FreeSound sPain
End Function

;COLOR INTRO CHARACTER
Function ColorModel(model,col)
 If col>255 Then col=255
 EntityColor FindChild(model,"Hat"),col,col,col
 EntityColor FindChild(model,"Hair_Short"),col,col,col
 EntityColor FindChild(model,"Head"),col,col,col
 EntityColor FindChild(model,"Neck"),col,col,col
 EntityColor FindChild(model,"Body"),col,col,col
 EntityColor FindChild(model,"L_Bicep"),col,col,col
 EntityColor FindChild(model,"L_Arm"),col,col,col
 EntityColor FindChild(model,"L_Hand"),col,col,col
 EntityColor FindChild(model,"R_Bicep"),col,col,col
 EntityColor FindChild(model,"R_Arm"),col,col,col
 EntityColor FindChild(model,"R_Hand"),col,col,col
 EntityColor FindChild(model,"Hips"),col,col,col
 EntityColor FindChild(model,"L_Thigh"),col,col,col
 EntityColor FindChild(model,"L_Leg"),col,col,col
 EntityColor FindChild(model,"L_Foot"),col,col,col 
 EntityColor FindChild(model,"R_Thigh"),col,col,col
 EntityColor FindChild(model,"R_Leg"),col,col,col
 EntityColor FindChild(model,"R_Foot"),col,col,col
End Function

;///////////////////////// 21. CREDITS ///////////////////////////////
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
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
    gotim=gotim+1
	If gotim>50 
	 If KeyDown(1) Or MouseDown(1) Then go=1
	EndIf
	;scroller
	If gotim>25
	 scroll#=scroll#-2
	 If KeyDown(200) Then scroll#=scroll#-10
	 If KeyDown(208) Then scroll#=scroll#+12
	 If scroll#<-2200 Then scroll#=565
	 If scroll#>565 Then scroll#=-2200
	EndIf
	
 UpdateWorld
 Next
 RenderWorld tween#

 ;DISPLAY
 TileImage gTile
 DrawImage gLogoA,400,260+scroll#
 SetFont font(2)
 Outline("© MDickie 2004",400,490+scroll#,250,250,250,130,130,130)
 Outline("This game was made single-handedly in",400,533+scroll#,250,250,250,80,80,80)
 Outline("a couple of months. Consider that...",400,553+scroll#,250,250,250,80,80,80)
 ;credits
 Outline("GAME DESIGN",400,600+scroll#,255,255,255,0,50,200)
 Outline("Mat Dickie",400,620+scroll#,255,255,255,0,0,0)
 Outline("PROGRAMMING",400,660+scroll#,255,255,255,0,50,200)
 Outline("Mat Dickie",400,680+scroll#,255,255,255,0,0,0)
 Outline("2D GRAPHICS",400,720+scroll#,255,255,255,0,50,200)
 Outline("Mat Dickie",400,740+scroll#,255,255,255,0,0,0)
 Outline("3D MODELING",400,780+scroll#,255,255,255,0,50,200)
 Outline("Mat Dickie",400,800+scroll#,255,255,255,0,0,0)
 Outline("ANIMATION",400,840+scroll#,255,255,255,0,50,200)
 Outline("Mat Dickie",400,860+scroll#,255,255,255,0,0,0)
 Outline("TEXTURING",400,900+scroll#,255,255,255,0,50,200)
 Outline("Mat Dickie",400,920+scroll#,255,255,255,0,0,0)
 Outline("SOUND FX",400,960+scroll#,255,255,255,0,50,200)
 Outline("Mat Dickie",400,980+scroll#,255,255,255,0,0,0)
 Outline("THEME MUSIC",400,1020+scroll#,255,255,255,0,50,200)
 Outline("Mat Dickie",400,1040+scroll#,255,255,255,0,0,0)
 Outline("MP3 POOLS 01-03",400,1080+scroll#,255,255,255,0,50,200)
 Outline("Mat Dickie",400,1100+scroll#,255,255,255,0,0,0) 
 Outline("MP3 POOLS 04-08",400,1140+scroll#,255,255,255,0,50,200)
 Outline("Various Artists",400,1160+scroll#,255,255,255,0,0,0) 
 Outline("SCRIPT WRITING",400,1200+scroll#,255,255,255,0,50,200)
 Outline("Mat Dickie",400,1220+scroll#,255,255,255,0,0,0)
 Outline("PUBLISHING",400,1260+scroll#,255,255,255,0,50,200)
 Outline("Mat Dickie",400,1280+scroll#,255,255,255,0,0,0)
 ;extras
 Outline("Cheers to everybody that appreciates",400,1330+scroll#,255,255,255,0,0,0)
 Outline("what all of the above means. Jeers",400,1350+scroll#,255,255,255,0,0,0)
 Outline("to those too ignorant to care!",400,1370+scroll#,255,255,255,0,0,0)
 DrawImage gMDickie,403,1460+scroll#
 Outline("ALSO AVAILABLE...",400,1540+scroll#,250,250,250,150,100,150)
 ;game A
 DrawImage gGameA,400,1650+scroll#
 SetFont font(2)
 Outline("Wrestling MPire",400,1735+scroll#,255,255,255,0,50,200)
 SetFont font(1)
 Outline("The ultimate wrestling career simulator...",400,1750+scroll#,255,255,255,0,0,0)
 ;game B
 DrawImage gGameB,400,1855+scroll#
 SetFont font(2)
 Outline("Booking MPire",400,1940+scroll#,255,255,255,0,50,200)
 SetFont font(1)
 Outline("The ultimate wrestling management simulator...",400,1955+scroll#,255,255,255,0,0,0)
 ;game C
 DrawImage gGameC,400,2060+scroll#
 SetFont font(2)
 Outline("Evolution Of The MPire",400,2145+scroll#,255,255,255,0,50,200)
 SetFont font(1)
 Outline("The best of MDickie 2002-2004...",400,2160+scroll#,255,255,255,0,0,0)

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then GetShot()

Wend
PlaySound sMenuGo
screen=1
End Function

;///////////////////////// 22. OUTRO ///////////////////////////////
Function Outro()
;frame rating
period=1000/FPS
time=MilliSecs()-period
ChannelVolume chSong,0.3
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
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
    gotim=gotim+1
	If gotim>50 
	 If KeyDown(1) Or MouseDown(1) Or gotim>300 Then go=1
	EndIf
	
 UpdateWorld
 Next
 RenderWorld tween#

 ;DISPLAY
 TileImage gTile
 DrawImage gLogoA,400,250
 SetFont font(3)
 Outline("THE POWER YOU POSSESS IN THIS GAME DOES",400,490,50,0,0,180,0,0)
 Outline("NOT EXTEND TO THE OUTSIDE WORLD!",400,516,50,0,0,180,0,0)
 SetFont font(2)
 Outline("Do not promote your friends and family as a",400,544,115,100,75,215,200,170)
 Outline("band without their express permission...",400,565,115,100,75,215,200,170)

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then GetShot()

Wend
SaveChars()
SaveWorld() 
SaveProgress()
SaveLegends()
screen=0
End Function