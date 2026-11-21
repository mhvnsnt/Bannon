;//////////////////////////////////////////////////////////////////////////////
;---------------------------- JESUS PROJECT: CREDITS --------------------------
;//////////////////////////////////////////////////////////////////////////////

;//////////////////////////////////////////////////////////////////////////////
;--------------------------------- INTRO --------------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function Intro()
;intro material
size=8
For count=0 To 16
 font(count)=LoadFont("Kelt Caps Freehand.ttf",size,0,0,0)
 size=size+2
Next 
gBackground=LoadImage("Graphics/Background.JPG")
MaskImage gBackground,255,0,255
ResizeImage gBackground,GraphicsWidth(),GraphicsHeight()
gMDickie=LoadImage("Graphics/MDickie.png")
MaskImage gMDickie,255,0,255
For count=1 To 3
 gLogo(count)=LoadImage("Graphics/Logo0"+count+".png")
 MaskImage gLogo(count),255,0,255
Next
For count=1 To 4
 gMenu(count)=LoadImage("Graphics/Menus/Menu0"+count+".png")
 MaskImage gMenu(count),255,0,255
Next
;camera for fading
cam=CreateCamera()
CameraViewport cam,0,0,GraphicsWidth(),GraphicsHeight()
CameraClsMode cam,0,1
;sprite For fading
fader=CreateSprite()
ScaleSprite fader,30,30
SpriteViewMode fader,1
PositionEntity fader,0,20,-5
PointEntity cam,fader
fadeAlpha#=1.0
EntityAlpha fader,fadeAlpha# 
EntityColor fader,255,255,255
;initiate theme
LoopSound sTheme(1)
chTheme=PlaySound(sTheme(1))
chCurrentTheme=1 : chThemeVol#=1.0
ChannelVolume chTheme,chThemeVol#
;frame rating
timer=CreateTimer(30)
;MAIN LOOP
r=255 : g=255 : b=255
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
	 If KeyDown(1) Or KeyDown(28) Or ButtonPressed() Or MouseDown(1) Then fadeAlpha#=0 : go=1
	EndIf
	;text fade in
	r=r-2
	If r<0 Then r=0
	g=g-2
	If g<0 Then g=0
	b=b-2
	If b<0 Then b=0  
	;logo fade in
	If gotim>200 Then fadeAlpha#=fadeAlpha#-0.025
 	If fadeAlpha#=<0 Then fadeAlpha#=0 : go=1
	EntityAlpha fader,fadeAlpha#  
	
 UpdateWorld
 Next

 ;DISPLAY
 DrawImage gBackground,rX#(400),rY#(300)
 DrawImage gLogo(1),rX#(400),rY#(275)
 DrawImage gMDickie,rX#(400),rY#(530) 
 ;fade overlay
 RenderWorld 1
 ;quote
 If gotim<202
  SetFont font(14)
  y=300
  Outline("i hear and i forget.",rX#(400),rY#(y)-57,r,g,b,r,g,b)
  Outline("i see and i remember.",rX#(400),rY#(y)-20,r,g,b,r,g,b)
  Outline("i do and i understand.",rX#(400),rY#(y)+17,r,g,b,r,g,b) 
  Outline("- Confucius",rX#(400),rY#(y)+65,r,g,b,r,g,b) 
 EndIf
 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
Loader("Please Wait","Loading Game")
FreeTimer timer
FreeEntity cam
FreeEntity fader 
screen=1
End Function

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
	;manage music
	ManageMusic()  
	
	;CONFIGURATION 
	If gotim>20 And keytim=0
	 ;highlight option
	 If KeyDown(200) Or JoyYDir()=-1
      If gamCompleted=0 And foc=3 Then foc=1 Else foc=foc-1
      keytim=6
	 EndIf 
	 If KeyDown(208) Or JoyYDir()=1
	  If gamCompleted=0 And foc=1 Then foc=3 Else foc=foc+1
	  keytim=6
	 EndIf  
	 ;unlock cheat!
	 If KeyDown(29) And KeyDown(19) Then gamCompleted=0 : PlaySound sTrash : keytim=10 
	 If KeyDown(29) And KeyDown(21) Then gamCompleted=1 : PlaySound sMiracle : keytim=10 
	EndIf  
	;limits
	If foc<1 Then foc=5
	If foc>5 Then foc=1     
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 DrawImage gBackground,rX#(400),rY#(300)
 DrawImage gLogo(1),rX#(400),rY#(195)
 ;DrawImage gMDickie,rX#(125),rY#(535)
 DrawImage gMDickie,rX#(675),rY#(535) 
 ;options
 x=425 : y=345
 If gamCompleted=1 Then spacing=47 Else spacing=50
 DrawOption(1,rX#(x),rY#(y),"PLAY","") : y=y+spacing
 If gamCompleted=1 Then DrawOption(2,rX#(x),rY#(y),"EDITOR","") : y=y+spacing
 DrawOption(3,rX#(x),rY#(y),"OPTIONS","") : y=y+spacing
 DrawOption(4,rX#(x),rY#(y),"CREDITS","") : y=y+spacing
 DrawOption(5,rX#(x),rY#(560),"<<< EXIT <<<","")  
 ;version ID
 SetFont font(2) 
 Outline("VERSION 1.3",rX#(400)+257,rY#(195)+111,40,35,30,220,210,200)
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect  
 DrawImage gCursor,MouseX(),MouseY()

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;proceed
FreeTimer timer
If go=1 Then PlaySound sMenuGo Else PlaySound sMenuBack 
If go=1
 If foc=1 Then game=1 : screen=10 ;play
 If foc=2 Then game=0 : screen=11 ;editor
 If foc=3 Then game=0 : screen=2 ;options
 If foc=4 Then game=0 : screen=5 ;credits
EndIf
;exit
If go=-1 Then screen=6
End Function

;//////////////////////////////////////////////////////////////////////////////
;------------------------------- 5. CREDITS -----------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function Credits()
;camera for fading
cam=CreateCamera()
CameraViewport cam,0,0,GraphicsWidth(),GraphicsHeight()
CameraClsMode cam,0,1
;sprite For fading
fader=CreateSprite()
ScaleSprite fader,30,30
SpriteViewMode fader,1
PositionEntity fader,0,20,-5
PointEntity cam,fader
;If game=1 Then fadeAlpha#=1.0 Else fadeAlpha#=0
fadeAlpha#=1.0
EntityAlpha fader,fadeAlpha# 
EntityColor fader,255,255,255
;frame rating
timer=CreateTimer(30)
;MAIN LOOP
scroll#=0
go=0 : gotim=0 : keytim=20
While go=0

 Cls
 frames=WaitTimer(timer)
 For framer=1 To frames
	
	;timers
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PORTAL
    If fadeAlpha#<0.5 Then gotim=gotim+1
	If gotim>20 And keytim=0
	 If KeyDown(1) Or KeyDown(28) Or ButtonPressed() Or MouseDown(1)
	  If game=1 Then scroll#=scroll#-20 Else go=1
	 EndIf
	EndIf
	;manage music
	ManageMusic()  
	;fade in
    fadeAlpha#=fadeAlpha#-0.01
 	If fadeAlpha#=<0 Then fadeAlpha#=0
    EntityAlpha fader,fadeAlpha# 
	;scroller
	If gotim>20
	 scroll#=scroll#-2
	 If KeyDown(200) Or JoyY()=-1 Then scroll#=scroll#-10
	 If KeyDown(208) Or JoyY()=1 Then scroll#=scroll#+12
	 If scroll#<-3180 
	  If game=1 Then go=1 Else scroll#=700
	 EndIf
	 If scroll#>700 Then scroll#=-3180     
    EndIf
	
 UpdateWorld
 Next

 ;DISPLAY
 DrawImage gBackground,rX#(400),rY#(300)
 DrawImage gLogo(1),rX#(400),rY#(195+scroll#)
 ;copyright
 SetFont fontStory(6)
 OutlineStraight("Copyright © MDickie 2008",rX#(400)-72,rY#(195+scroll#)+130,0,0,0,255,255,255)
 ;opening comment
 SetFont font(14)
 y=430
 Outline("This game was made single-handedly in",rX#(400),rY#(y+scroll#),0,0,0,255,255,255) : y=y+40
 Outline("3 months, but it brings together components",rX#(400),rY#(y+scroll#),0,0,0,255,255,255) : y=y+40
 Outline("from every project over the past 8 years:",rX#(400),rY#(y+scroll#),0,0,0,255,255,255)
 ;boxes
 SetFont font(10)
 y=y+255 : DrawImage gGameBox(1),rX#(400),rY#(y+scroll#)-97
 Outline("The wrestling games gave us the combat...",rX#(400),rY#(y+scroll#),0,0,0,255,255,255)
 y=y+235 : DrawImage gGameBox(2),rX#(400),rY#(y+scroll#)-97
 Outline("The industry sims gave us the conversations...",rX#(400),rY#(y+scroll#),0,0,0,255,255,255)
 y=y+225 : DrawImage gGameBox(3),rX#(400),rY#(y+scroll#)-95
 Outline("Reach gave us the physical exhaustion...",rX#(400),rY#(y+scroll#),0,0,0,255,255,255)
 y=y+225 : DrawImage gGameBox(4),rX#(400),rY#(y+scroll#)-95
 Outline("Hard Time gave us the law enforcement...",rX#(400),rY#(y+scroll#),0,0,0,255,255,255) 
 y=y+225 : DrawImage gGameBox(5),rX#(400),rY#(y+scroll#)-95
 Outline("World War Alpha gave us the scenery...",rX#(400),rY#(y+scroll#),0,0,0,255,255,255)
 y=y+225 : DrawImage gGameBox(6),rX#(400),rY#(y+scroll#)-95
 Outline("Grass Roots gave us the artificial intelligence...",rX#(400),rY#(y+scroll#),0,0,0,255,255,255)
 y=y+225 : DrawImage gGameBox(7),rX#(400),rY#(y+scroll#)-95
 Outline("Wrecked gave us the fight for survival...",rX#(400),rY#(y+scroll#),0,0,0,255,255,255)
 y=y+225 : DrawImage gGameBox(8),rX#(400),rY#(y+scroll#)-95
 Outline("Sure Shot gave us the storytelling...",rX#(400),rY#(y+scroll#),0,0,0,255,255,255)  
 y=y+225 : DrawImage gGameBox(9),rX#(400),rY#(y+scroll#)-95
 Outline("The MDickie Show gave us the morality...",rX#(400),rY#(y+scroll#),0,0,0,255,255,255)
 y=y+235 : DrawImage gGameBox(10),rX#(400),rY#(y+scroll#)-97
 Outline("Big BumpZ gave us the damaged human body...",rX#(400),rY#(y+scroll#),0,0,0,255,255,255)  
 ;final logo
 SetFont font(14)
 y=y+85
 Outline("No creative endeavour",rX#(400),rY#(y+scroll#),0,0,0,255,255,255) : y=y+40
 Outline("begins or ends in vain!",rX#(400),rY#(y+scroll#),0,0,0,255,255,255) : y=y+110
 DrawImage gMDickie,rX#(400),rY#(y+scroll#) : y=y+105
 Outline("It is accomplished.",rX#(400),rY#(y+scroll#),0,0,0,255,255,255)
 ;cursor
 DrawImage gCursor,MouseX(),MouseY()

 RenderWorld 1
 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
If go=1 Then PlaySound sMenuGo Else PlaySound sMenuBack
FreeTimer timer
FreeEntity cam
FreeEntity fader 
screen=1
End Function

;//////////////////////////////////////////////////////////////////////////////
;-------------------------------- 6. OUTRO ------------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function Outro()
;camera for fading
cam=CreateCamera()
CameraViewport cam,0,0,GraphicsWidth(),GraphicsHeight()
CameraClsMode cam,0,1
;sprite For fading
fader=CreateSprite()
ScaleSprite fader,30,30
SpriteViewMode fader,1
PositionEntity fader,0,20,-5
PointEntity cam,fader
fadeAlpha#=0
EntityAlpha fader,fadeAlpha# 
EntityColor fader,255,255,255
;frame rating
timer=CreateTimer(30)
;MAIN LOOP
textR=255 : textG=255 : textB=255
go=0 : gotim=0 : keytim=20
While go=0

 Cls
 frames=WaitTimer(timer)
 For framer=1 To frames
	
	;fade in
    fadeAlpha#=fadeAlpha#+0.05
 	If fadeAlpha#=<0 Then fadeAlpha#=0
    If fadeAlpha#=>1.0 Then fadeAlpha#=1.0
    EntityAlpha fader,fadeAlpha# 
    ;text fade in
    If fadeAlpha#>0.8
	 textR=textR-3
	 If textR<0 Then textR=0
	 textG=textG-3
	 If textG<0 Then textG=0
	 textB=textB-3
	 If textB<0 Then textB=0 
	EndIf
	;manage music
	ManageMusic()
	;exit
	gotim=gotim+1
	If gotim>150 And fadeAlpha#=>1.0 Then go=1 
	
 UpdateWorld
 Next

 ;DISPLAY
 Loader("Please Wait","Closing Game")
 ;3D overlay
 RenderWorld 1
 ;quote
 If fadeAlpha#>0.8
  SetFont font(14)
  y=300
  Outline("The old order has passed away.",rX#(400),rY#(y)-37,textR,textG,textB,textR,textG,textB)
  Outline("Behold, i make all things new!",rX#(400),rY#(y),textR,textG,textB,textR,textG,textB) 
  Outline("- Revelation 21:5",rX#(400),rY#(y)+48,textR,textG,textB,textR,textG,textB) 
 EndIf
 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
FreeTimer timer
FreeEntity cam
FreeEntity fader 
SaveOptions()
SaveUniverse()
SaveProgress(slot)
SaveChars(slot)
StopChannel chTheme
If KeyDown(56) And KeyDown(45) Then LoopHole() ;CRASH EXIT!!!
screen=0
End Function