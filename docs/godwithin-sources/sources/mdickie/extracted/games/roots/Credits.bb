;//////////////////////////////////////////////////////////////////////////////
;--------------------------- GRASS ROOTS: CREDITS -----------------------------
;//////////////////////////////////////////////////////////////////////////////

;//////////////////////////////////////////////////////////////////////////////
;----------------------------- INTRO SEQUENCE ---------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function Intro()
;initiate crowd
LoopSound sCrowd(1)
chCrowd=PlaySound(sCrowd(1))
ChannelVolume chCrowd,0.1
;required images
font(0)=LoadFont("Verdana",12,0,0,0)
font(1)=LoadFont("Verdana",15,1,0,0)
font(2)=LoadFont("Verdana",20,0,0,0)
gLogo(1)=LoadImage("Graphics/Logo01.png")
MaskImage gLogo(1),255,0,255
For count=1 To 4
 gMenu(count)=LoadImage("Graphics/Menu Boxes/Menu0"+count+".png")
 MaskImage gMenu(count),255,0,255
Next
gBall=LoadImage("Graphics/Ball.png") 
MaskImage gBall,255,0,255
gSmash=LoadImage("Graphics/Smash.png") 
MaskImage gSmash,255,0,255
;location
world=LoadAnimMesh("World/Stadium/Stadium.3ds")
EntityAlpha FindChild(world,"Block"),0
tNet(1)=LoadTexture("World/Sprites/Net01.png",4) 
For count=1 To 2
 EntityTexture FindChild(world,"Net0"+count),tNet(1)
Next
tCrowd(0)=LoadAnimTexture("World/Sprites/Crowders.png",4,512,128,0,4)
For count=1 To 50
 If FindChild(world,"Crowd"+Dig$(count,10))>0
  EntityTexture FindChild(world,"Crowd"+Dig$(count,10)),tCrowd(0),Rnd(0,3)
 EndIf
Next
tSeating(2)=LoadTexture("World/Sprites/Seating02.JPG")
EntityTexture FindChild(world,"Seating"),tSeating(2)
;camera
cam=CreateCamera()
CameraViewport cam,0,0,GraphicsWidth(),GraphicsHeight()
CameraRange cam,1,2500
PositionEntity cam,-100,25,-200
camListener=CreateListener(cam,0.005,0.005,0.005)
;atmosphere
AmbientLight 200,200,200
light=CreateLight(1) 
PositionEntity light,0,100,-200
;character
cyc=1 : char=Rnd(1,no_chars)
p(cyc)=LoadAnimMesh("Models/Bodies/"+textModel$(charModel(char))+".3ds")
pSeq(cyc,600)=LoadAnimSeq(p(cyc),"Models/Sequences/Gestures.3ds")
pSeq(cyc,601)=LoadAnimSeq(p(cyc),"Models/Sequences/Standard.3ds")
pSeq(cyc,1)=ExtractAnimSeq(p(cyc),5530,5570,pSeq(cyc,600)) ;standing
pSeq(cyc,2)=ExtractAnimSeq(p(cyc),4080,4190,pSeq(cyc,600)) ;gesturing
pSeq(cyc,3)=ExtractAnimSeq(p(cyc),2040,2145,pSeq(cyc,601)) ;kick
pSeq(cyc,4)=ExtractAnimSeq(p(cyc),5830,5940,pSeq(cyc,600)) ;dismay
scaler#=charHeight(char)*0.0025
ScaleEntity p(cyc),0.35+scaler#,0.35+scaler#,0.35+scaler#
PositionEntity p(cyc),200,5.7,100
RotateEntity p(cyc),0,120,0
Animate p(cyc),1,0.1,pSeq(cyc,1),0
;dress character
tVoid=LoadTexture("Costumes/Void.JPG")
tShaved=LoadTexture("Costumes/Hair/Shaved.JPG")
tHatBlack=LoadTexture("Costumes/Hats/Hat_Black.JPG")
tHatWhite=LoadTexture("Costumes/Hats/Hat_White.JPG")
tCapBlack=LoadTexture("Costumes/Hats/Cap_Black.JPG")
tCapWhite=LoadTexture("Costumes/Hats/Cap_White.JPG")
tEyes(2)=LoadTexture("Costumes/Expressions/Eyes02.JPG")
tHair(charHair(char))=LoadTexture("Costumes/Hair/Hair"+Dig$(charHair(char),10)+".JPG")
tFace(charFace(char))=LoadTexture("Costumes/Faces/Face"+Dig$(charFace(char),10)+".JPG")
tLegs(charLegs(char))=LoadTexture("Costumes/Legs/Legs"+Dig$(charLegs(char),10)+".JPG")
For count=1 To 4
 tBody(0,count)=LoadTexture("Costumes/Kits/Kit00/Body"+Dig$(count,10)+".JPG")
 If count=<2 Then tArm(0,count)=LoadTexture("Costumes/Kits/Kit00/Arm"+Dig$(count,10)+".JPG")
Next
For count=1 To 3
 tBody(charKitPreset(char),count)=LoadTexture("Costumes/Kits/Kit"+Dig$(charKitPreset(char),10)+"/Body"+Dig$(count,10)+".JPG")
 If count=<2 Then tArm(charKitPreset(char),count)=LoadTexture("Costumes/Kits/Kit"+Dig$(charKitPreset(char),10)+"/Arm"+Dig$(count,10)+".JPG")
Next
For count=1 To 6
 tBodyShade(count)=LoadTexture("Costumes/Shades/Body0"+count+".png")  
Next
For count=1 To 8
 tArmShade(count)=LoadTexture("Costumes/Shades/Arm0"+count+".png")  
Next
For count=1 To 4
 tLegsShade(count)=LoadTexture("Costumes/Shades/Legs0"+count+".png")  
Next
tMouth(0)=LoadTexture("Costumes/Expressions/Mouth00.JPG")
tFaceScar(0)=LoadTexture("Costumes/Scarring/Face00.JPG") 
tBodyScar(0)=LoadTexture("Costumes/Scarring/Body00.JPG") 
tArmScar(0)=LoadTexture("Costumes/Scarring/Arm00.JPG") 
tLegScar(0)=LoadTexture("Costumes/Scarring/Legs00.JPG") 
ApplyCostume(cyc,char)
EntityTexture pLimb(cyc,1),tEyes(2),0,3
EntityAlpha FindChild(p(cyc),"Ball"),0 
HideEntity FindChild(p(cyc),"Gun") 
;shadow
ChannelVolume chCrowd,0.35
pShadow(cyc)=LoadSprite("World/Sprites/Shadow.png",12)
ScaleSprite pShadow(cyc),10,10
RotateEntity pShadow(cyc),90,0,0
SpriteViewMode pShadow(cyc),2
EntityAlpha pShadow(cyc),0.15
PointEntity light,p(1)
;ball
ball=LoadAnimMesh("Balls/Ball"+Dig$(Rnd(1,no_balls),10)+"/Ball.3ds")
PositionEntity ball,193,8.0,95
ScaleEntity ball,0.31,0.31,0.31
ballXA#=Rnd(0,360) : ballYA#=Rnd(0,360) : ballZA#=Rnd(0,360)
RotateEntity ball,ballXA#,ballYA#,ballZA#
ballShadow=LoadSprite("World/Sprites/Shadow.png",12)
ScaleSprite ballShadow,4,4
SpriteViewMode ballShadow,2
EntityAlpha ballShadow,0.125
;frame rating
timer=CreateTimer(60)
;MAIN LOOP
;PlaySound sJingle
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
	If gotim>50 And keytim=0
	 If KeyDown(1) Or KeyDown(28) Or JoyDown(1) Or MouseDown(1) Or gotim>500 Then go=1
	EndIf
	
	;SEQUENCE
	;animation
	cyc=1
	If gotim=10 Then PlaySound sCrowd(10)
	If gotim=100 Then Animate p(cyc),3,0.9,pSeq(cyc,2),20
	If gotim=222 Then Animate p(cyc),1,0.1,pSeq(cyc,1),20
	If gotim=300 Then Animate p(cyc),3,1.75,pSeq(cyc,3),10
	If gotim=360 Then Animate p(cyc),1,0.1,pSeq(cyc,1),20 
	If gotim=400 Then Animate p(cyc),3,0.5,pSeq(cyc,4),10
	If gotim=620 Then Animate p(cyc),1,0.1,pSeq(cyc,1),20 
	;kick  
	If gotim=325
	 PlaySound sCrowd(4)
     ballSpeed#=6.1 : ballGravity#=4.0
     ProduceSound(p(cyc),sImpact(Rnd(1,6)),optBallPitch,1)
     ballA#=EntityYaw(p(cyc)) : ballCurl#=0.66
     SpinBall(ballSpeed#*2)
     ;ballRollX#=5.0 : ballRollY#=2.5 : ballRollZ#=2.5
    EndIf
    ;ball speed
    ballSpeed#=ballSpeed#-0.015
    If ballSpeed#<0 Then ballSpeed#=0
    If ballSpeed#>0 
     RotateEntity ball,0,ballA#,0
     If ballCurl#>0 Then ballCurl#=ballCurl#-0.01
     If ballCurl#<0 Then ballCurl#=ballCurl#+0.01
     If ballCurl#<>0 Then TurnEntity ball,0,ballCurl#,0 : ballA#=EntityYaw(ball)
     MoveEntity ball,0,0,ballSpeed#
    EndIf
    ;ball gravity
    ballX#=EntityX(ball)
    ballY#=EntityY(ball)
    ballZ#=EntityZ(ball)
    If ballY#>8.0 And ballGravity#>-8.0 Then ballGravity#=ballGravity#-0.1
    RotateEntity ball,0,ballA#,0
    MoveEntity ball,0,ballGravity#,0
    If ballY#<8.0 Then ballY#=8.0 : ballGravity#=0 : PositionEntity ball,ballX#,ballY#,ballZ#
    ;ball roll
    If ballSpeed#>0 
     stopper#=0.005
     If ballRollX#>0 Then ballRollX#=ballRollX#-stopper#
     If ballRollX#<0 Then ballRollX#=ballRollX#+stopper#
     If ballRollY#>0 Then ballRollY#=ballRollY#-stopper#
     If ballRollY#<0 Then ballRollY#=ballRollY#+stopper#
     If ballRollZ#>0 Then ballRollZ#=ballRollZ#-stopper#
     If ballRollZ#<0 Then ballRollZ#=ballRollZ#+stopper#
     ballXA#=ballXA#+ballRollX#
     ballYA#=ballYA#+ballRollY#
     ballZA#=ballZA#+ballRollZ#
     RotateEntity ball,ballXA#,ballYA#,ballZA#
    EndIf
    ;ball bounce
    If ballY#<10.0 And ballGravity#<-0.5
     If ballGravity#<-1.5
      ballSpeed#=ballSpeed#-(ballSpeed#/10)
      If ballSpeed#<1.0 Then ballSpeed#=1.0
     EndIf
     ballGravity#=MakePositive#(ballGravity#)
     ProduceSound(ball,sImpact(Rnd(1,6)),optBallPitch,ballGravity#/8)
     ballGravity#=ballGravity#-(ballGravity#/3)
    EndIf
	;camera
	If gotim<390 Then PointEntity cam,ball
	If gotim=402
	 PlaySound sSmash : PlaySound sCrowd(2) : PlaySound sCrowd(8)
	 RotateEntity cam,EntityPitch(cam)+Rnd(-10,20),EntityYaw(cam)+Rnd(-15,15),EntityRoll(cam)+Rnd(-15,15) 
	 ProduceSound(ball,sImpact(Rnd(1,6)),optBallPitch,ballSpeed#/8)
     ballSpeed#=ballSpeed#-(ballSpeed#/5)
     ballGravity#=MakePositive#(ballGravity#)
     ballGravity#=ballGravity#-(ballGravity#/4)
     ballA#=ballA#+Rnd(160,200) 
	EndIf
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 If gotim=>402 Then DrawImage gSmash,rX#(400),rY#(300)
 ;SetFont font(1)
 ;Outline("ballX#: "+ballX#,100,50,0,0,0,255,255,255)
 ;Outline("ballY#: "+ballY#,100,65,0,0,0,255,255,255)
 ;Outline("ballZ#: "+ballZ#,100,80,0,0,0,255,255,255)
 ;Outline("gotim: "+gotim,100,120,0,0,0,255,255,255)

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;loading message
Loader("Please Wait","Loading Game")
FreeEntity camListener
StopChannel chCrowd
LoopSound sTheme
chTheme=PlaySound(sTheme)
;free entities
FreeTimer timer
FreeEntity world
FreeEntity cam
FreeEntity light
FreeEntity p(1)
FreeEntity ball
FreeEntity ballShadow
FreeImage gSmash
End Function


;//////////////////////////////////////////////////////////////////////////////
;------------------------------ 1. MAIN MENU ----------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function MainMenu()
;reset player selections
ResetSelections()
;frame rating
timer=CreateTimer(60)
;MAIN LOOP
screenAgenda=0 : screenSource=0
foc=1 : oldfoc=foc : game=0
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
	  If foc=6 Then go=-1 Else go=1
	 EndIf
	EndIf
	
	;CONFIGURATION 
	If gotim>30 And keytim=0
	 ;highlight options
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=10
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=10
	 ;limits
	 If foc<1 Then foc=1
	 If foc>6 Then foc=6
	EndIf 
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 TileImage gTile
 DrawImage gLogo(1),rX#(260),rY#(260)
 DrawImage gMDickie,rX#(665),rY#(535)
 ;options
 SetFont font(1)
 x=620 : y=160
 DrawOption(1,rX#(x),rY#(y),"CAMPAIGN","")
 DrawOption(2,rX#(x),rY#(y+45),"EXHIBITION","")
 DrawOption(3,rX#(x),rY#(y+100),"EDITOR","")
 DrawOption(4,rX#(x),rY#(y+155),"OPTIONS","")
 DrawOption(5,rX#(x),rY#(y+200),"CREDITS","")
 DrawOption(6,rX#(400),rY#(560),"<<< QUIT <<<","")
 ;version id
 SetFont font(0)
 Color 0,60,0
 Text rX#(260)-105,rY#(260)+195,"Version 1.3",1,1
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
 If foc=1 Then screen=19 ;career
 If foc=2 Then screen=10 : screenAgenda=0 ;exhibition
 If foc=3 Then screen=11 : screenAgenda=1 ;editor
 If foc=4 Then screen=2 ;options
 If foc=5 Then screen=5 ;credits
EndIf
If go=-1 Then screen=6
End Function

;//////////////////////////////////////////////////////////////////////////////
;------------------------------- 5. CREDITS -----------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function Credits()
;frame rating
timer=CreateTimer(60)
;MAIN LOOP
PlaySound sCrowd(2)
go=0 : gotim=0 : keytim=20 : scroll#=0
While go=0
 
 Cls
 frames=WaitTimer(timer)
 For framer=1 To frames
	
	;timers
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PORTAL
    gotim=gotim+1
	If gotim>20 
	 If KeyDown(1) Then go=-1
	 If KeyDown(28) Or JoyDown(1) Or MouseDown(1) Then go=1
	EndIf
	
	;scroller
	If gotim>50
	 scroll#=scroll#-0.5
	 If KeyDown(200) Or JoyY()=-1 Then scroll#=scroll#-2.5
	 If KeyDown(208) Or JoyY()=1 Then scroll#=scroll#+3
	 If scroll#<-1785 Then scroll#=560
	 If scroll#>560 Then scroll#=-1785
	EndIf
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 TileImage gTile
 DrawImage gLogo(1),rX#(400),rY#(260+scroll#)
 ;text
 SetFont font(3)
 y=560
 Outline("CONCEPT",rX#(400),rY#(y+scroll#),0,0,0,255,250,75) : y=y+35
 Outline("© MDickie 2006",rX#(400),rY#(y+scroll#),0,0,0,250,250,250) : y=y+60
 Outline("GAME DESIGN",rX#(400),rY#(y+scroll#),0,0,0,255,230,50) : y=y+35
 Outline("Mat Dickie",rX#(400),rY#(y+scroll#),0,0,0,250,250,250) : y=y+60
 Outline("PROGRAMMING",rX#(400),rY#(y+scroll#),0,0,0,255,210,10) : y=y+35
 Outline("Mat Dickie",rX#(400),rY#(y+scroll#),0,0,0,250,250,250) : y=y+60
 Outline("2D GRAPHICS",rX#(400),rY#(y+scroll#),0,0,0,255,190,0) : y=y+35
 Outline("Mat Dickie",rX#(400),rY#(y+scroll#),0,0,0,250,250,250) : y=y+60
 Outline("3D MODELLING",rX#(400),rY#(y+scroll#),0,0,0,255,170,0) : y=y+35
 Outline("Mat Dickie",rX#(400),rY#(y+scroll#),0,0,0,250,250,250) : y=y+60
 Outline("ANIMATION",rX#(400),rY#(y+scroll#),0,0,0,255,150,0) : y=y+35
 Outline("Mat Dickie",rX#(400),rY#(y+scroll#),0,0,0,250,250,250) : y=y+60
 Outline("TEXTURING",rX#(400),rY#(y+scroll#),0,0,0,240,130,0) : y=y+35
 Outline("Mat Dickie",rX#(400),rY#(y+scroll#),0,0,0,250,250,250) : y=y+60
 Outline("SOUND FX",rX#(400),rY#(y+scroll#),0,0,0,230,110,0) : y=y+35
 Outline("Mat Dickie",rX#(400),rY#(y+scroll#),0,0,0,250,250,250) : y=y+60
 Outline("MUSIC",rX#(400),rY#(y+scroll#),0,0,0,220,90,0) : y=y+35
 Outline("Mat Dickie",rX#(400),rY#(y+scroll#),0,0,0,250,250,250) : y=y+60
 Outline("NARRATIVE",rX#(400),rY#(y+scroll#),0,0,0,210,70,0) : y=y+35
 Outline("Mat Dickie",rX#(400),rY#(y+scroll#),0,0,0,250,250,250) : y=y+60
 Outline("PUBLISHING",rX#(400),rY#(y+scroll#),0,0,0,200,40,0) : y=y+35
 Outline("MDickie.com",rX#(400),rY#(y+scroll#),0,0,0,250,250,250) : y=y+120
 DrawImage gMDickie,rX#(400),rY#(y+scroll#) 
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

;-------------------------------------------------------------------
;////////////////////////// 6. OUTRO ///////////////////////////////
;-------------------------------------------------------------------
Function Outro()
;frame rating
timer=CreateTimer(60)
;MAIN LOOP
go=0 : gotim=0 : keytim=20
While go=0

 Cls
 frames=WaitTimer(timer)
 For framer=1 To frames
	
	;PORTAL
    gotim=gotim+1
	If gotim>50 
	 If KeyDown(1) Or KeyDown(28) Or JoyDown(1) Or MouseDown(1) Or gotim>600 Then go=1
	EndIf
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 y=305
 TileImage gTile
 DrawImage gOutro,rX#(400),rY#(y)
 DrawImage gLogo(2),rX#(400),rY#(y)-210
 DrawImage gMDickie,rX#(400),rY#(y)+220
 ;text
 SetFont font(4)
 Outline("Keep your adventure",rX#(400),rY#(y)-75,0,0,0,250,250,250)
 Outline("alive with all the latest",rX#(400),rY#(y)-35,0,0,0,250,250,250)
 Outline("downloads and behind",rX#(400),rY#(y)+5,0,0,0,250,250,250)
 Outline("the scenes info from",rX#(400),rY#(y)+45,0,0,0,250,250,250)  
 Outline("www.MDickie.com!",rX#(400),rY#(y)+85,0,0,0,250,250,250)  

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;save & leave
FreeTimer timer
SaveOptions()
SaveProgress()
SaveWorld()
SaveChars() 
screen=0
End Function