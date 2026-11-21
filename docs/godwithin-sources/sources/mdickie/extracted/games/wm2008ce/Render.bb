;-------------------------------------------------------------------
;////////////////////// 60. SPRITE RENDER //////////////////////////
;-------------------------------------------------------------------
Function SpriteRender()
;loading
Loader("Please Wait","Loading Editor")
ResetTextures()
;camera
cam=CreateCamera()
CameraViewport cam,0,0,GraphicsWidth(),GraphicsHeight()
CameraZoom cam,1.5
CameraClsColor cam,255,0,255
PositionEntity cam,0,35,50
camPivot=CreatePivot() 
camPivY#=20
;atmosphere
AmbientLight 200,190,170
light(1)=CreateLight(3)
PositionEntity light(1),70,100,70
RotateEntity light(1),90,0,0
LightRange light(1),500
LightConeAngles light(1),0,135
LightColor light(1),220,200,180
;load model
CopyChar(editChar,0)
cyc=1 : pChar(cyc)=0
p(cyc)=LoadAnimMesh("Characters/Models/Model0"+GetModel(0)+".3ds")
;p(cyc)=LoadAnimMesh("Items/Table.3ds")
StripModel(cyc)
ApplyCostume(cyc)
EntityTexture FindChild(p(cyc),"Head"),tEyes(charEyes(0)),0,3  
;scale
scaler#=0.055+(GetPercent#(charHeight(0),24)/10000)
ScaleEntity p(cyc),scaler#,scaler#,scaler# 
;orientation
pX#(cyc)=0 : pY#(cyc)=0 : pZ#(cyc)=0
PositionEntity p(cyc),pX#(cyc),pY#(cyc),pZ#(cyc) 
RotateEntity p(cyc),0,0,0
;load animations
pSeq(cyc,1000)=LoadAnimSeq(p(cyc),"Characters/Sequences/Standard02.3ds")
pSeq(cyc,1)=ExtractAnimSeq(p(cyc),0,3000,pSeq(cyc,1000))
Animate p(cyc),1,1.0,pSeq(cyc,1),0
pAnimTim(cyc)=10
PointEntity light(1),p(cyc) 
;frame rating
timer=CreateTimer(30)
;MAIN LOOP
go=0 : gotim=0 : keytim=10
While go=0
	
 Cls
 screenCall=0
 frames=WaitTimer(timer)
 For framer=1 To frames
	
	;counters
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PORTAL 
	gotim=gotim+1
	If gotim>20 And keytim=0
	 If KeyDown(1) Then go=-1
	EndIf
	
	;ANIMATION CONTROL
	If gotim>20 And keytim=0 
	 If KeyDown(57) Then speeder=10 Else speeder=1
	 If KeyDown(203) Then pAnimTim(cyc)=pAnimTim(cyc)-speeder
	 If KeyDown(205) Then pAnimTim(cyc)=pAnimTim(cyc)+speeder
	EndIf
	If pAnimTim(cyc)<0 Then pAnimTim(cyc)=3000
	;If pAnimTim(cyc)>3000 Then pAnimTim(cyc)=0
	SetAnimTime p(cyc),pAnimTim(cyc),pSeq(cyc,1) 
	
	;CAMERA
	camMouseX#=MouseXSpeed()/2
    camMouseY#=-(MouseYSpeed()/2)
    MoveMouse rX#(400),rY#(300)  
	If MouseDown(1) Or MouseDown(2)
     MoveEntity cam,camMouseX#,0,camMouseY#
    Else
     MoveEntity cam,camMouseX#,camMouseY#/2,0
    EndIf
    camX#=EntityX(cam) : camY#=EntityY(cam) : camZ#=EntityZ(cam)
    PositionEntity cam,camX#,camY#,camZ#  
    ;focus  
    If KeyDown(200) Then camPivY#=camPivY#+1
	If KeyDown(208) Then camPivY#=camPivY#-1
	If camPivY#<0 Then camPivY#=0
	If camPivY#>40 Then camPivY#=40
    PositionEntity camPivot,0,camPivY#,0
    PointEntity cam,camPivot
    ;light
    If KeyDown(38)
     PositionEntity light(1),camX#,camY#,camZ#  
     PointEntity light(1),p(cyc) 
    EndIf 

 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 ;diagnostics
 SetFont fontNews(2)
 OutlineStraight("CamDistance: "+GetDistance#(camX#,camZ#,0,0),rX#(25),rY#(25),0,0,0,255,255,255)
 OutlineStraight("CamHeight: "+camY#,rX#(25),rY#(45),0,0,0,255,255,255)
 OutlineStraight("CamFocus: "+camPivY#,rX#(25),rY#(65),0,0,0,255,255,255)
 OutlineStraight("AnimTim: "+pAnimTim(1),rX#(25),rY#(95),0,0,0,255,255,255)

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
If go>0 Then PlaySound sMenuGo Else PlaySound sMenuBack
;free entities
FreeTimer timer
FreeEntity cam
FreeEntity camPivot
FreeEntity light(1)
FreeEntity p(cyc)
;restore textures
Loader("Please Wait","Closing Session")
RestoreTextures()
;proceed
screen=12 : fed=editFed
End Function 