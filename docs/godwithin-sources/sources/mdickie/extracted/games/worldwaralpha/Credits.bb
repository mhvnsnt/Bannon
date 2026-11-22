;//////////////////////////////////////////////////////////////////////////////
;------------------------- WORLD WAR ALPHAS: CREDITS --------------------------
;//////////////////////////////////////////////////////////////////////////////

;//////////////////////////////////////////////////////////////////////////////
;--------------------------------- INTRO --------------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function Intro()
;intro material
font(0)=LoadFont("Verdana",12,0,0,0)
font(1)=LoadFont("Verdana",15,1,0,0)
font(2)=LoadFont("Verdana",20,0,0,0)
font(3)=LoadFont("Verdana",28,0,0,0)
font(4)=LoadFont("Verdana",36,0,0,0)
font(5)=LoadFont("Verdana",36,0,1,0)
font(6)=LoadFont("Verdana",48,0,0,0)
fontTimes(0)=LoadFont("Times New Roman",15,0,0,0)
fontTimes(1)=LoadFont("Times New Roman",20,1,0,0)
fontTimes(2)=LoadFont("Times New Roman",20,1,1,0)
fontTimes(3)=LoadFont("Times New Roman",36,1,0,0) 
gTile=LoadImage("Graphics/Tile.JPG")
gLogo(1)=LoadImage("Graphics/Logo01.png")
MaskImage gLogo(1),255,0,255
For count=1 To 4
 gMenu(count)=LoadImage("Graphics/Menu0"+count+".png")
 MaskImage gMenu(count),255,0,255
Next
;intro model
intro=LoadAnimMesh("World/Intro/Intro.3ds")
EntityShininess FindChild(intro,"Logo"),0.5
colour=55
;camera
cam(1)=CreateCamera()
CameraViewport cam(1),0,0,GraphicsWidth(),GraphicsHeight()
PositionEntity cam(1),0,-10,-750
CameraClsMode cam(1),0,1
;lighting
AmbientLight 200,200,200
light=CreateLight(1)
PositionEntity light,Rnd(-100,100),Rnd(-100,100),-500
;frame rating
LoopSound sAtmos   
chAtmos=PlaySound(sAtmos)
atmosVol#=0.1
ChannelVolume chAtmos,atmosVol#
timer=CreateTimer(30)
;MAIN LOOP
foc=1 : oldfoc=foc
go=0 : gotim=-500 : keytim=20
While go=0

 Cls
 frames=WaitTimer(timer)
 For framer=1 To frames

  ;PORTAL
  gotim=gotim+1
  If KeyDown(1) Or KeyDown(28) Or ButtonPressed() Or MouseDown(1)
   If gotim<0 Then gotim=0
   If gotim>20 Then go=1
  EndIf
  If gotim=>320 Then go=1
  ;monitor atmos
  If gotim<0 And atmosVol#<0.5 Then atmosVol#=atmosVol#+0.005
  If gotim>0 And atmosVol#>0 Then atmosVol#=atmosVol#-0.005
  ChannelVolume chAtmos,atmosVol#
  ;introduce theme
  If gotim=0
   For count=1 To CountChildren(intro)
    EntityColor GetChild(intro,count),255,255,255
   Next
   PlaySound sShuttle
   Animate intro,3,0.78
   LoopSound sTheme 
   chTheme=PlaySound(sTheme)
  EndIf
  If gotim=>319 Then SetAnimTime intro,250
  ;turn globe
  If gotim<320 Then turner#=turner#+0.09
  ;colour globe
  If gotim>0 And colour<254 Then colour=colour+2
  For count=1 To CountChildren(intro)
   EntityColor GetChild(intro,count),colour,colour,colour
  Next
  ;focus camera
  PointEntity cam(1),FindChild(intro,"Earth")
  PointEntity light,FindChild(intro,"Plane")
 
 UpdateWorld
 RotateEntity FindChild(intro,"Earth"),0,turner#,0
 Next
 TileImage gTile
 RenderWorld 1

 ;DISPLAY
 If gotim<0 
  x=400 : y=300
  SetFont fontTimes(1)
  Outline("'That ancient serpent, who is the devil, was seized",rX#(x),rY#(y-85),0,0,0,250,250,250)
  Outline("and bound for a thousand years to keep him from deceiving",rX#(x),rY#(y-65),0,0,0,250,250,250)
  Outline("nations anymore until the thousand years were ended.",rX#(x),rY#(y-45),0,0,0,250,250,250)
  Outline("When the thousand years were over, Satan was released from",rX#(x),rY#(y-20),0,0,0,250,250,250)
  Outline("his prison and went out to deceive the nations in the four",rX#(x),rY#(y),0,0,0,250,250,250)
  Outline("corners of the earth to gather them for battle.",rX#(x),rY#(y+20),0,0,0,250,250,250)
  Outline("They marched across the breadth of the earth",rX#(x),rY#(y+45),0,0,0,250,250,250)
  Outline("and surrounded God's people, but fire came",rX#(x),rY#(y+65),0,0,0,250,250,250)
  Outline("down from heaven and devoured them...'",rX#(x),rY#(y+85),0,0,0,250,250,250)
  SetFont fontTimes(2)
  Outline("- Revelation 20",rX#(x),rY#(y+110),0,0,0,250,250,250)
 EndIf
 ;SetFont fontTimes(1) 
 ;Outline(gotim,rX#(50),rY#(50),0,0,0,250,250,250)

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
Loader("Please Wait","Loading Game")
PlaySound sExplosion
StopChannel chAtmos
FreeTimer timer
FreeEntity intro
FreeEntity cam(1)
FreeEntity light
End Function

;//////////////////////////////////////////////////////////////////////////////
;------------------------------- 6. CREDITS -----------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function Credits()
;frame rating
timer=CreateTimer(30)
;MAIN LOOP
PlaySound sCheer : scroll#=400 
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
	If gotim>50 
	 If KeyDown(1) Then go=-1
	 If KeyDown(28) Or ButtonPressed() Or MouseDown(1) Then go=1
	EndIf
	
	;scroller
	;If gotim>50
	 scroll#=scroll#-1
	 If KeyDown(200) Or JoyY()=-1 Then scroll#=scroll#-5
	 If KeyDown(208) Or JoyY()=1 Then scroll#=scroll#+6
	 If scroll#<-930 Then scroll#=400
	 If scroll#>400 Then scroll#=-930
	;EndIf
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 TileImage gTile
 DrawImage gLogo(1),rX#(240),rY#(240)  
 DrawImage gMDickie,rX#(240),rY#(500)
 ;text
 SetFont fontTimes(1)     
 x=620 : y=240
 Outline("Credit is to be given - not taken.",rX#(x),rY#(y+scroll#),70,45,80,255,240,195) : y=y+22
 Outline("This game was made single-handedly",rX#(x),rY#(y+scroll#),70,45,80,255,240,195) : y=y+22
 Outline("in a couple of months. Figure out",rX#(x),rY#(y+scroll#),70,45,80,255,240,195) : y=y+22
 Outline("how you feel about that...",rX#(x),rY#(y+scroll#),70,45,80,255,240,195) : y=y+35
 Outline("CONCEPT",rX#(x),rY#(y+scroll#),0,0,0,255,250,75) : y=y+20
 Outline("© MDickie 2000-2006",rX#(x),rY#(y+scroll#),0,0,0,250,250,250) : y=y+30
 Outline("GAME DESIGN",rX#(x),rY#(y+scroll#),0,0,0,255,230,50) : y=y+20
 Outline("Mat Dickie",rX#(x),rY#(y+scroll#),0,0,0,250,250,250) : y=y+30
 Outline("PROGRAMMING",rX#(x),rY#(y+scroll#),0,0,0,255,210,10) : y=y+20
 Outline("Mat Dickie",rX#(x),rY#(y+scroll#),0,0,0,250,250,250) : y=y+30
 Outline("2D GRAPHICS",rX#(x),rY#(y+scroll#),0,0,0,255,190,0) : y=y+20
 Outline("Mat Dickie",rX#(x),rY#(y+scroll#),0,0,0,250,250,250) : y=y+30
 Outline("3D MODELLING",rX#(x),rY#(y+scroll#),0,0,0,255,170,0) : y=y+20
 Outline("Mat Dickie",rX#(x),rY#(y+scroll#),0,0,0,250,250,250) : y=y+18
 SetFont fontTimes(0)
 Outline("(Aircraft and guns courtesy of DarkMATTER)",rX#(x),rY#(y+scroll#),0,0,0,250,250,250)
 SetFont fontTimes(1)  : y=y+30     
 Outline("ANIMATION",rX#(x),rY#(y+scroll#),0,0,0,255,150,0) : y=y+20
 Outline("Mat Dickie",rX#(x),rY#(y+scroll#),0,0,0,250,250,250) : y=y+30
 Outline("TEXTURING",rX#(x),rY#(y+scroll#),0,0,0,240,130,0) : y=y+20
 Outline("Mat Dickie",rX#(x),rY#(y+scroll#),0,0,0,250,250,250) : y=y+18  
 SetFont fontTimes(0)
 Outline("(Aircraft and guns courtesy of DarkMATTER)",rX#(x),rY#(y+scroll#),0,0,0,250,250,250)
 SetFont fontTimes(1) : y=y+30
 Outline("SOUND FX",rX#(x),rY#(y+scroll#),0,0,0,230,110,0) : y=y+20
 Outline("Mat Dickie",rX#(x),rY#(y+scroll#),0,0,0,250,250,250) : y=y+30
 Outline("MUSIC",rX#(x),rY#(y+scroll#),0,0,0,220,90,0) : y=y+20
 Outline("Mat Dickie",rX#(x),rY#(y+scroll#),0,0,0,250,250,250) : y=y+30
 Outline("NARRATIVE",rX#(x),rY#(y+scroll#),0,0,0,210,70,0) : y=y+20
 Outline("Mat Dickie",rX#(x),rY#(y+scroll#),0,0,0,250,250,250) : y=y+30
 Outline("PUBLISHING",rX#(x),rY#(y+scroll#),0,0,0,200,40,0) : y=y+20
 Outline("MDickie.com",rX#(x),rY#(y+scroll#),0,0,0,250,250,250)
 ;version ID
 SetFont fontTimes(0) 
 Outline("Version 1."+version,rX#(240),rY#(240)+185,10,0,0,45,45,25)
 ;cursor
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
FreeTimer timer
If go=-1 Then PlaySound sMenuBack Else PlaySound sMenuGo
screen=1
End Function

;//////////////////////////////////////////////////////////////////////////////
;-------------------------------- 7. OUTRO ------------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function Outro()
;frame rating
ChannelVolume chTheme,0.5
timer=CreateTimer(30)
;MAIN LOOP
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
	If gotim>50 
	 If KeyDown(1) Then go=-1
	 If KeyDown(28) Or ButtonPressed() Or MouseDown(1) Or gotim>500 Then go=1
	EndIf  
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 TileImage gTile
 DrawImage gLogo(1),rX#(400),rY#(200)  
 DrawImage gOutro,rX#(400),rY#(300)
 DrawImage gMDickie,rX#(405),rY#(430)
 ;text
 SetFont fontTimes(3)     
 Outline("Complete the Sure Shot saga by checking",rX#(400),rY#(515),70,45,80,255,240,195)
 Outline("out the previous 2 games in the series!",rX#(400),rY#(555),70,45,80,255,240,195)
 ;cursor
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
FreeTimer timer
SaveOptions()
SaveProgress()
screen=0
End Function