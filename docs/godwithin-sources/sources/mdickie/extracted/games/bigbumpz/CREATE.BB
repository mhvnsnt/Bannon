;//////////////////// PARK LIFE CREATOR /////////////////////////////////////////////
;ttttttttttttt CHARACTER TEXTURING ttttttttttttttt
Global no_tex=140
Dim tex(no_tex)
tex(0)=LoadTexture("textures/void.bmp",4)
;faces
tex(1)=LoadTexture("textures/face01.bmp",4)
tex(2)=LoadTexture("textures/face02.bmp",4)
tex(3)=LoadTexture("textures/face03.bmp",4)
tex(4)=LoadTexture("textures/face04.bmp",4)
tex(5)=LoadTexture("textures/face05.bmp",4)
tex(6)=LoadTexture("textures/face06.bmp",4)
tex(7)=LoadTexture("textures/face07.bmp",4)
tex(8)=LoadTexture("textures/face08.bmp",4)
tex(9)=LoadTexture("textures/face09.bmp",4)
tex(10)=LoadTexture("textures/face10.bmp",4)
tex(11)=LoadTexture("textures/face11.bmp",4)
tex(12)=LoadTexture("textures/face12.bmp",4)
tex(13)=LoadTexture("textures/face13.bmp",4)
tex(14)=LoadTexture("textures/face14.bmp",4)
tex(15)=LoadTexture("textures/face15.bmp",4)
tex(16)=LoadTexture("textures/face16.bmp",4)
tex(17)=LoadTexture("textures/face17.bmp",4)
tex(18)=LoadTexture("textures/face18.bmp",4)
tex(19)=LoadTexture("textures/face19.bmp",4)
tex(20)=LoadTexture("textures/face20.bmp",4)
tex(21)=LoadTexture("textures/face21.bmp",4)
tex(22)=LoadTexture("textures/face22.bmp",4)
tex(23)=LoadTexture("textures/face23.bmp",4)
tex(24)=LoadTexture("textures/face24.bmp",4)
tex(25)=LoadTexture("textures/face25.bmp",4)
tex(26)=LoadTexture("textures/face26.bmp",4)
tex(27)=LoadTexture("textures/face27.bmp",4)
tex(28)=LoadTexture("textures/face28.bmp",4)
tex(29)=LoadTexture("textures/face29.bmp",4)
tex(30)=LoadTexture("textures/face30.bmp",4)
;tops
tex(31)=LoadTexture("textures/body01.bmp",4)
tex(32)=LoadTexture("textures/body02.bmp",4)
tex(33)=LoadTexture("textures/body03.bmp",4)
tex(34)=LoadTexture("textures/body04.bmp",4)
tex(35)=LoadTexture("textures/body05.bmp",4)
tex(36)=LoadTexture("textures/body06.bmp",4)
tex(37)=LoadTexture("textures/body07.bmp",4)
tex(38)=LoadTexture("textures/body08.bmp",4)
tex(39)=LoadTexture("textures/body09.bmp",4)
tex(40)=LoadTexture("textures/body10.bmp",4)
tex(41)=LoadTexture("textures/body11.bmp",4)
tex(42)=LoadTexture("textures/body12.bmp",4)
tex(43)=LoadTexture("textures/body13.bmp",4)
tex(44)=LoadTexture("textures/body14.bmp",4)
tex(45)=LoadTexture("textures/body15.bmp",4)
tex(46)=LoadTexture("textures/body16.bmp",4)
tex(47)=LoadTexture("textures/body17.bmp",4)
tex(48)=LoadTexture("textures/body18.bmp",4)
tex(49)=LoadTexture("textures/body19.bmp",4)
tex(50)=LoadTexture("textures/body20.bmp",4)
tex(51)=LoadTexture("textures/body21.bmp",4)
tex(52)=LoadTexture("textures/body22.bmp",4)
tex(53)=LoadTexture("textures/body23.bmp",4)
tex(54)=LoadTexture("textures/body24.bmp",4)
tex(55)=LoadTexture("textures/body25.bmp",4)
tex(56)=LoadTexture("textures/body26.bmp",4)
tex(57)=LoadTexture("textures/body27.bmp",4)
tex(58)=LoadTexture("textures/body28.bmp",4)
tex(59)=LoadTexture("textures/body29.bmp",4)
tex(60)=LoadTexture("textures/body30.bmp",4)
;solids
tex(61)=LoadTexture("textures/solid00.bmp",4)
tex(62)=LoadTexture("textures/solid01.bmp",4)
tex(63)=LoadTexture("textures/solid02.bmp",4)
tex(64)=LoadTexture("textures/solid03.bmp",4)
tex(65)=LoadTexture("textures/solid04.bmp",4)
tex(66)=LoadTexture("textures/solid05.bmp",4)
tex(67)=LoadTexture("textures/solid06.bmp",4)
tex(68)=LoadTexture("textures/solid07.bmp",4)
tex(69)=LoadTexture("textures/solid08.bmp",4)
tex(70)=LoadTexture("textures/solid09.bmp",4)
tex(71)=LoadTexture("textures/solid10.bmp",4)
tex(72)=LoadTexture("textures/solid11.bmp",4)
tex(73)=LoadTexture("textures/solid12.bmp",4)
tex(74)=LoadTexture("textures/solid13.bmp",4)
tex(75)=LoadTexture("textures/solid14.bmp",4)
tex(76)=LoadTexture("textures/solid15.bmp",4)
tex(77)=LoadTexture("textures/solid16.bmp",4)
tex(78)=LoadTexture("textures/solid17.bmp",4)
tex(79)=LoadTexture("textures/solid18.bmp",4)
tex(80)=LoadTexture("textures/solid19.bmp",4)
tex(81)=LoadTexture("textures/solid20.bmp",4)
tex(82)=LoadTexture("textures/solid21.bmp",4)
tex(83)=LoadTexture("textures/solid22.bmp",4)
tex(84)=LoadTexture("textures/solid23.bmp",4)
tex(85)=LoadTexture("textures/solid24.bmp",4)
tex(86)=LoadTexture("textures/solid25.bmp",4)
tex(87)=LoadTexture("textures/solid26.bmp",4)
tex(88)=LoadTexture("textures/solid27.bmp",4)
tex(89)=LoadTexture("textures/solid28.bmp",4)
tex(90)=LoadTexture("textures/solid29.bmp",4)
;foreign solids
tex(91)=LoadTexture("items/burner2.bmp",4)
tex(92)=LoadTexture("items/exploder.jpg",4)
tex(93)=LoadTexture("items/ladder.bmp",4)
tex(94)=LoadTexture("items/metal.bmp",4)
tex(95)=LoadTexture("world/backyard/ground02.jpg",4)
tex(96)=LoadTexture("world/backyard/wall02.jpg",4)
tex(97)=LoadTexture("world/backyard/grass.jpg",4)
tex(98)=LoadTexture("world/bar/wood01.jpg",4)
tex(99)=tCage
tex(100)=LoadTexture("world/factory/game02.jpg",4)
;mixes
tex(101)=LoadTexture("textures/mix01.bmp",4)
tex(102)=LoadTexture("textures/mix02.bmp",4)
tex(103)=LoadTexture("textures/mix03.bmp",4)
tex(104)=LoadTexture("textures/mix04.bmp",4)
tex(105)=LoadTexture("textures/mix05.bmp",4)
tex(106)=LoadTexture("textures/mix06.bmp",4)
tex(107)=LoadTexture("textures/mix07.bmp",4)
tex(108)=LoadTexture("textures/mix08.bmp",4)
tex(109)=LoadTexture("textures/mix09.bmp",4)
tex(110)=LoadTexture("textures/mix10.bmp",4)
tex(111)=LoadTexture("textures/mix11.bmp",4)
tex(112)=LoadTexture("textures/mix12.bmp",4)
tex(113)=LoadTexture("textures/mix13.bmp",4)
tex(114)=LoadTexture("textures/mix14.bmp",4)
tex(115)=LoadTexture("textures/mix15.bmp",4)
tex(116)=LoadTexture("textures/mix16.bmp",4)
tex(117)=LoadTexture("textures/mix17.bmp",4)
tex(118)=LoadTexture("textures/mix18.bmp",4)
tex(119)=LoadTexture("textures/mix19.bmp",4)
tex(120)=LoadTexture("textures/mix20.bmp",4)
tex(121)=LoadTexture("textures/mix21.bmp",4)
tex(122)=LoadTexture("textures/mix22.bmp",4)
tex(123)=LoadTexture("textures/mix23.bmp",4)
tex(124)=LoadTexture("textures/mix24.bmp",4)
tex(125)=LoadTexture("textures/mix25.bmp",4)
tex(126)=LoadTexture("textures/mix26.bmp",4)
tex(127)=LoadTexture("textures/mix27.bmp",4)
tex(128)=LoadTexture("textures/mix28.bmp",4)
tex(129)=LoadTexture("textures/mix29.bmp",4)
tex(130)=LoadTexture("textures/mix30.bmp",4)
tex(131)=LoadTexture("textures/mix31.bmp",4)
tex(132)=LoadTexture("textures/mix32.bmp",4)
tex(133)=LoadTexture("textures/mix33.bmp",4)
tex(134)=LoadTexture("textures/mix34.bmp",4)
tex(135)=LoadTexture("textures/mix35.bmp",4)
tex(136)=LoadTexture("textures/mix36.bmp",4)
tex(137)=LoadTexture("textures/mix37.bmp",4)
tex(138)=LoadTexture("textures/mix38.bmp",4)
tex(139)=LoadTexture("textures/mix39.bmp",4)
tex(140)=LoadTexture("textures/mix40.bmp",4)

;////////////////////// 3. CREATE /////////////////////////////
Function Create()
;LOADING
LoadingMenu()
;ENTITIES
wpivot=CreatePivot()
cam=CreateCamera()
CameraViewport cam,0,0,GraphicsWidth(),GraphicsHeight()
PositionEntity cam,0,60,-60
camx#=0 : camy#=21 : camz#=29
camxa#=9 : camya#=180 : camza#=0
camtype=0
CameraClsColor cam,105,0,0

;load existing costume
If saver=<no_chars
 For limber=0 To 18
  texlimb(1,limber)=chartex(saver,limber)
  rlimb(1,limber)=rchar(saver,limber)
  glimb(1,limber)=gchar(saver,limber)
  blimb(1,limber)=bchar(saver,limber)	  
 Next
Else
 ;Initial guy
 texlimb(1,0)=1
 texlimb(1,1)=72
 texlimb(1,2)=0
 texlimb(1,3)=63
 texlimb(1,4)=31
 texlimb(1,5)=63
 texlimb(1,6)=63
 texlimb(1,7)=63
 texlimb(1,8)=63
 texlimb(1,9)=63
 texlimb(1,10)=63
 texlimb(1,11)=63
 texlimb(1,12)=61
 texlimb(1,13)=63
 texlimb(1,14)=63
 texlimb(1,15)=63
 texlimb(1,16)=63
 texlimb(1,17)=63
 texlimb(1,18)=63
 ;colours
 For count=0 To 18
  rlimb(1,count)=255
  glimb(1,count)=255
  blimb(1,count)=255
 Next
 charName$(saver)="New Wrestler" 
 charModel(saver)=2
 charJump1(saver)=1
 charJump2(saver)=2
 charJump3(saver)=3 
EndIf

;PLAYER
p(1)=LoadAnimMesh("model/body"+charModel(saver)+".3ds");0
LoadAnimSeq p(1),"model/stood01.3ds";1
PositionEntity p(1),0,0,0
ScaleEntity p(1),.4,.4,.4
Animate p(1),1,0.1,1,1

;LIMB ID ARRAY
limb(1,0)=FindChild(p(1),"Head")
limb(1,1)=FindChild(p(1),"Hair")
limb(1,2)=FindChild(p(1),"LongHair")
limb(1,3)=FindChild(p(1),"Neck")
limb(1,4)=FindChild(p(1),"Body")
limb(1,5)=FindChild(p(1),"Back")
limb(1,6)=FindChild(p(1),"R_Bicep")
limb(1,7)=FindChild(p(1),"L_Bicep")
limb(1,8)=FindChild(p(1),"R_Arm")
limb(1,9)=FindChild(p(1),"L_Arm")
limb(1,10)=FindChild(p(1),"R_Hand")
limb(1,11)=FindChild(p(1),"L_Hand")
limb(1,12)=FindChild(p(1),"Hips")
limb(1,13)=FindChild(p(1),"R_Thigh")
limb(1,14)=FindChild(p(1),"L_Thigh")
limb(1,15)=FindChild(p(1),"R_Leg")
limb(1,16)=FindChild(p(1),"L_Leg")
limb(1,17)=FindChild(p(1),"R_Foot")
limb(1,18)=FindChild(p(1),"L_Foot")

;light
light=CreateLight(1)
PositionEntity light,-20,10,30
AmbientLight 100,100,100
lX=0
lY=10
lZ=30
lfoc=CreatePivot()

;Sprite
pic=CreateSprite()
ScaleSprite pic,6,6
PositionEntity pic,-18,24,0

;FPS
period=1000/FPS
time=MilliSecs()-period

;MAIN LOOP
go=0 : gotim=0 : foc=-1
While go=0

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
	  If foc=23 And keytim=0 Then go=1
	 EndIf
	EndIf
	
	;CONFIGURING
	If keytim=0
	 ;limb select
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=6 : PlaySound sMenuSelect
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=6 : PlaySound sMenuSelect
	 If foc<-1 Then foc=23
	 If foc>23 Then foc=-1 
	 ;texture
	 If foc=>0 And foc=<18
	  If KeyDown(57) Or JoyDown(2) Then texlimb(1,foc)=Rnd(0,no_tex) : keytim=5 : PlaySound sMenuBrowse
	  If KeyDown(203) Or JoyXDir()=-1 Then texlimb(1,foc)=texlimb(1,foc)-1 : keytim=5 : PlaySound sMenuBrowse
	  If KeyDown(205) Or JoyXDir()=1 Then texlimb(1,foc)=texlimb(1,foc)+1 : keytim=5 : PlaySound sMenuBrowse
	  If texlimb(1,foc)<0 Then texlimb(1,foc)=no_tex
	  If texlimb(1,foc)>no_tex Then texlimb(1,foc)=0
      ;shortcuts
      If KeyDown(2) Then texlimb(1,foc)=1 : keytim=10 : PlaySound sMenuBrowse
      If KeyDown(3) Then texlimb(1,foc)=31 : keytim=10 : PlaySound sMenuBrowse
      If KeyDown(4) Then texlimb(1,foc)=61 : keytim=10 : PlaySound sMenuBrowse
      If KeyDown(5) Then texlimb(1,foc)=91 : keytim=10 : PlaySound sMenuBrowse
      If KeyDown(6) Then texlimb(1,foc)=101 : keytim=10 : PlaySound sMenuBrowse
	  ;colours
	  If KeyDown(14) Then rlimb(1,foc)=255 : glimb(1,foc)=255 : blimb(1,foc)=255 : keytim=10 : PlaySound sMenuBrowse
	  If KeyDown(16) Then rlimb(1,foc)=rlimb(1,foc)+10 : keytim=2
	  If KeyDown(30) Then rlimb(1,foc)=rlimb(1,foc)-10 : keytim=2
	  If KeyDown(17) Then glimb(1,foc)=glimb(1,foc)+10 : keytim=2
	  If KeyDown(31) Then glimb(1,foc)=glimb(1,foc)-10 : keytim=2
	  If KeyDown(18) Then blimb(1,foc)=blimb(1,foc)+10 : keytim=2
	  If KeyDown(32) Then blimb(1,foc)=blimb(1,foc)-10 : keytim=2
	  If KeyDown(19) Then rlimb(1,foc)=rlimb(1,foc)+10 : glimb(1,foc)=glimb(1,foc)+10 : blimb(1,foc)=blimb(1,foc)+10 : keytim=2
	  If KeyDown(33) Then rlimb(1,foc)=rlimb(1,foc)-10 : glimb(1,foc)=glimb(1,foc)-10 : blimb(1,foc)=blimb(1,foc)-10 : keytim=2
      If rlimb(1,foc)<0 Then rlimb(1,foc)=0
	  If rlimb(1,foc)>255 Then rlimb(1,foc)=255
	  If glimb(1,foc)<0 Then glimb(1,foc)=0
	  If glimb(1,foc)>255 Then glimb(1,foc)=255
	  If blimb(1,foc)<0 Then blimb(1,foc)=0
	  If blimb(1,foc)>255 Then blimb(1,foc)=255
	  ;clipboard
	  If KeyDown(54) Or JoyDown(4)
	    PlaySound sClick : keytim=6
		cliptex=texlimb(1,foc)
		clipr=rlimb(1,foc)
		clipg=glimb(1,foc)
		clipb=blimb(1,foc)
	  EndIf
	  If KeyDown(157) Or JoyDown(5)
	    PlaySound sClick : keytim=6
		texlimb(1,foc)=cliptex
		rlimb(1,foc)=clipr
		glimb(1,foc)=clipg
		blimb(1,foc)=clipb
	  EndIf
	  If KeyDown(28) Or JoyDown(1) Then foc=23 : keytim=10
	 EndIf
	 ;model
	 If foc=19
	  If KeyDown(203) Or JoyXDir()=-1 Then charModel(saver)=charModel(saver)-1 : keytim=6 : PlaySound sMenuBrowse
	  If KeyDown(205) Or JoyXDir()=1 Then charModel(saver)=charModel(saver)+1 : keytim=6 : PlaySound sMenuBrowse
	  If KeyDown(57) Or JoyDown(2) Then charModel(saver)=Rnd(1,no_models) : keytim=6 : PlaySound sMenuBrowse
	  If charModel(saver)<1 Then charModel(saver)=no_models
	  If charModel(saver)>no_models Then charModel(saver)=1
	  ;refresh model
	  If KeyDown(28) Or JoyDown(1)
	   keytim=10 : PlaySound sMenuGo
	   SetFont font3
       Outline("Reconstructing "+charName$(saver),400,300,255,100,0,0,0,0)
       Flip
	   FreeEntity p(1)
	   p(1)=LoadAnimMesh("model/body"+charModel(saver)+".3ds");0
	   LoadAnimSeq p(1),"model/stood01.3ds";1
	   PositionEntity p(1),0,0,0
	   ScaleEntity p(1),.4,.4,.4
	   Animate p(1),1,0.1,1,1
	   limb(1,0)=FindChild(p(1),"Head")
	   limb(1,1)=FindChild(p(1),"Hair")
	   limb(1,2)=FindChild(p(1),"LongHair")
	   limb(1,3)=FindChild(p(1),"Neck")
	   limb(1,4)=FindChild(p(1),"Body")
	   limb(1,5)=FindChild(p(1),"Back")
	   limb(1,6)=FindChild(p(1),"R_Bicep")
	   limb(1,7)=FindChild(p(1),"L_Bicep")
	   limb(1,8)=FindChild(p(1),"R_Arm")
	   limb(1,9)=FindChild(p(1),"L_Arm")
	   limb(1,10)=FindChild(p(1),"R_Hand")
	   limb(1,11)=FindChild(p(1),"L_Hand")
 	   limb(1,12)=FindChild(p(1),"Hips")
	   limb(1,13)=FindChild(p(1),"R_Thigh")
	   limb(1,14)=FindChild(p(1),"L_Thigh")
	   limb(1,15)=FindChild(p(1),"R_Leg")
	   limb(1,16)=FindChild(p(1),"L_Leg")
	   limb(1,17)=FindChild(p(1),"R_Foot")
	   limb(1,18)=FindChild(p(1),"L_Foot")
	  EndIf
	 EndIf
	 ;jumps
	 If foc=20
	  If KeyDown(203) Or JoyXDir()=-1 Then charJump1(saver)=charJump1(saver)-1 : keytim=6 : PlaySound sMenuBrowse
	  If KeyDown(205) Or JoyXDir()=1 Then charJump1(saver)=charJump1(saver)+1 : keytim=6 : PlaySound sMenuBrowse
	  If KeyDown(57) Or JoyDown(2) Then charJump1(saver)=Rnd(1,no_moves) : keytim=6 : PlaySound sMenuBrowse
	  If charJump1(saver)<1 Then charJump1(saver)=no_moves
	  If charJump1(saver)>no_moves Then charJump1(saver)=1
	 EndIf
	 If foc=21
	  If KeyDown(203) Or JoyXDir()=-1 Then charJump2(saver)=charJump2(saver)-1 : keytim=6 : PlaySound sMenuBrowse
	  If KeyDown(205) Or JoyXDir()=1 Then charJump2(saver)=charJump2(saver)+1 : keytim=6 : PlaySound sMenuBrowse
	  If KeyDown(57) Or JoyDown(2) Then charJump2(saver)=Rnd(1,no_moves) : keytim=6 : PlaySound sMenuBrowse
	  If charJump2(saver)<1 Then charJump2(saver)=no_moves
	  If charJump2(saver)>no_moves Then charJump2(saver)=1
	 EndIf
	 If foc=22
	  If KeyDown(203) Or JoyXDir()=-1 Then charJump3(saver)=charJump3(saver)-1 : keytim=6 : PlaySound sMenuBrowse
	  If KeyDown(205) Or JoyXDir()=1 Then charJump3(saver)=charJump3(saver)+1 : keytim=6 : PlaySound sMenuBrowse
	  If KeyDown(57) Or JoyDown(2) Then charJump3(saver)=Rnd(1,no_moves) : keytim=6 : PlaySound sMenuBrowse
	  If charJump3(saver)<1 Then charJump3(saver)=no_moves
	  If charJump3(saver)>no_moves Then charJump3(saver)=1
	 EndIf
	EndIf ;if keytim allows
	
	;TURN MODEL
	TurnEntity p(1),0,MouseXSpeed(),0
	If KeyDown(51) Then TurnEntity p(1),0,-1,0
	If KeyDown(52) Then TurnEntity p(1),0,1,0
	
	;TEXTURE MODEL
	For limber=0 To 18
	  EntityTexture limb(1,limber),tex(texlimb(1,limber)),0,1
	  EntityColor limb(1,limber),rlimb(1,limber),glimb(1,limber),blimb(1,limber) 
	  If texlimb(1,limber)=0 Then EntityAlpha limb(1,limber),0 Else EntityAlpha limb(1,limber),1
	Next 
	If foc=>0 And foc=<18
	 EntityTexture pic,tex(texlimb(1,foc)),0,1
     EntityColor pic,rlimb(1,foc),glimb(1,foc),blimb(1,foc)
	Else
	 EntityTexture pic,tex(0),0,1
     EntityColor pic,255,255,255
	EndIf 

	;CAMERA
	PositionEntity light,lX,lY,lZ
	PointEntity light,p(1)
	PointEntity cam,p(1)
	PositionEntity cam,camx#,camy#,camz#
	RotateEntity cam,camxa#,camya#,camza#

UpdateWorld
Next
RenderWorld tween

;DrawImage gBumpz2,400,60
;enter name
If KeyDown(14) And keytim=0 And gotim>10 And foc=-1
 keytim=10
 Color 255,230,0
 charName$(saver)=Left$(Input$("Enter the name of this wrestler: "),16)
EndIf
If foc=-1 Then Color 155,0,0 Else Color 100,0,0
Rect 82,60,140,30,1
If foc=-1 Then Color 255,0,0 Else Color 150,0,0
Rect 82,60,140,30,0
SetFont font2
If foc=-1 Color 255,150,0 Else Color 155,155,155
Text 152,75,charName$(saver),1,1
If foc=-1 Then SetFont font1 : Color 200,200,200 : Text 152,100,"(Hold BACKSPACE to change)",1,1
;color display
x=650 : y=305
DrawImage gColour,x,y
SetFont font1
If foc=>0 And foc=<18
 Color 255,0,0
 Text x-40,y,rlimb(1,foc),1,1
 Color 0,255,0
 Text x,y,glimb(1,foc),1,1
 Color 0,0,255
 Text x+40,y,blimb(1,foc),1,1
Else
 Color 255,0,0
 Text x-40,y,"???",1,1
 Color 0,255,0
 Text x,y,"???",1,1
 Color 0,0,255
 Text x+40,y,"???",1,1
EndIf
;BOXES
y=120
;limbs
For box=0 To 18
 ;left boxes
 x=130
 If foc=box Then Color 155,0,0 Else Color 100,0,0
 Rect x-50,y-8,100,17,1
 If foc=box Then Color 255,0,0 Else Color 150,0,0
 Rect x-50,y-8,100,17,0
 ;right boxes
 x=x+75
 If foc=box Then Color 60,60,60 Else Color 20,20,20
 Rect x-20,y-8,40,17,1
 If foc=box Then Color 150,150,150 Else Color 100,100,100
 Rect x-20,y-8,40,17,0
 y=y+19
Next
;other
y=345
For box=19 To 23
 x=600
 If box=20 Then y=395
 If box=23 Then x=650 : y=463
 ;left boxes
 If foc=box Then Color 155,0,0 Else Color 100,0,0
 Rect x-50,y-8,100,17,1
 If foc=box Then Color 255,0,0 Else Color 150,0,0
 Rect x-50,y-8,100,17,0
 ;right boxes
 If box<23
  x=x+105
  If foc=box Then Color 60,60,60 Else Color 20,20,20
  Rect x-50,y-8,100,17,1
  If foc=box Then Color 150,150,150 Else Color 100,100,100
  Rect x-50,y-8,100,17,0
 EndIf
 y=y+19
Next
;TEXT
SetFont font1
y=120
For count=0 To 18
 x=130
 If foc=count Color 255,150,0 Else Color 155,155,155
 Text x,y,textLimb$(count),1,1
 If foc=count Color 255,255,255 Else Color 155,155,155
 Text x+75,y,texlimb(1,count),1,1
 y=y+19
Next
;stats
x=600 : y=345
If foc=19 Color 255,150,0 Else Color 155,155,155
Text x,y,"Model",1,1
If foc=19 Color 255,255,255 Else Color 155,155,155
Text x+105,y,textModel$(charModel(saver)),1,1
If foc=19 Then Color 200,200,200 : Text x+50,y+20,"(Press ENTER to apply)",1,1
If foc=20 Color 255,150,0 Else Color 155,155,155
Text x,y+50,"Jump 1",1,1
If foc=20 Color 255,255,255 Else Color 155,155,155
Text x+105,y+50,textJump$(charJump1(saver)),1,1
If foc=21 Color 255,150,0 Else Color 155,155,155
Text x,y+69,"Jump 2",1,1
If foc=21 Color 255,255,255 Else Color 155,155,155
Text x+105,y+69,textJump$(charJump2(saver)),1,1
If foc=22 Color 255,150,0 Else Color 155,155,155
Text x,y+88,"Jump 3",1,1
If foc=22 Color 255,255,255 Else Color 155,155,155
Text x+105,y+88,textJump$(charJump3(saver)),1,1
If foc=23 Color 255,150,0 Else Color 155,155,155
Text x+50,y+118,"SAVE",1,1
;inst
Outline("UP/DOWN=Select option, LEFT/RIGHT=Change value, SPACE=Randomize, MOUSE=Rotate model",400,570,0,0,0,150,0,0)
Outline("1-5=Texture shortcuts, BACKSPACE=Default color, ENTER=Proceed, ESC=Exit",400,585,0,0,0,150,0,0)
;story comments
If game=3
 SetFont font1
 If storyProgress(slot)=1
  Outline("The next time "+charName$(storyChar(slot))+" appears it will be as a regular guy.",400,40,0,0,0,255,255,255)
  Outline("Take this opportunity to adjust the character accordingly...",400,60,0,0,0,255,255,255)
 EndIf
 If storyProgress(slot)=6
  Outline("The next time "+charName$(storyChar(slot))+" appears it will be for the Federation Online tryouts.",400,40,0,0,0,255,255,255)
  Outline("Take this opportunity to adjust the character accordingly...",400,60,0,0,0,255,255,255)
 EndIf
 If storyProgress(slot)=8
  Outline("The next time "+charName$(storyChar(slot))+" appears it will be his grand entrance!",400,40,0,0,0,255,255,255)
  Outline("Take this opportunity to adjust the character accordingly...",400,60,0,0,0,255,255,255)
 EndIf
 If storyProgress(slot)=14
  Outline("The next time "+charName$(storyChar(slot))+" appears it will be for the big title match!",400,40,0,0,0,255,255,255)
  Outline("Take this opportunity to adjust the character accordingly...",400,60,0,0,0,255,255,255)
 EndIf
EndIf

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()

Wend
FreeEntity p(1)
FreeEntity light
FreeEntity cam
FreeEntity pic
;proceed to SAVE
If go=1
 SetFont font3
 Outline("Saving "+charName$(saver),400,300,0,0,0,255,100,0)
 Flip
 ;take photo
 photo = CreateImage(150,100)
 GrabImage photo,400,134
 MaskImage photo,105,0,0
 ScaleImage photo,0.6,0.6
 SaveImage(photo,"data/photo" + saver + ".bmp")
 charPhoto(saver)=LoadImage("data/photo"+saver+".bmp") 
 MaskImage charPhoto(saver),105,0,0
 ;save data
 fileout=WriteFile("data/player"+ saver +".dat")
 WriteString fileout,charName$(saver)
 For count=0 To 18
	WriteInt fileout,texlimb(1,count)
	WriteInt fileout,rlimb(1,count)
	WriteInt fileout,glimb(1,count)
	WriteInt fileout,blimb(1,count)
 Next
 WriteInt fileout,charModel(saver)
 WriteInt fileout,charJump1(saver)
 WriteInt fileout,charJump2(saver)
 WriteInt fileout,charJump3(saver)
 CloseFile(fileout)
 ;increment roster
 If saver=no_chars+1
 	no_chars=no_chars+1
    If no_chars>charLimit Then no_chars=charLimit
	fileout=WriteFile("data/chars.dat")
	WriteInt fileout,no_chars
	CloseFile(fileout)
 EndIf
 ;refresh roster
 LoadChars()
 screen=8 : PlaySound sMenuGo
Else
 screen=8 : PlaySound sMenuBack
EndIf
If game=3 Then screen=10
End Function 

;LOAD CHARACTERS
Function LoadChars()
 For loader=1 To no_chars
  filein=ReadFile("data/player"+ loader +".dat")
  charName$(loader)=ReadString(filein)
  For count=0 To 18
	chartex(loader,count)=ReadInt(filein)
	rchar(loader,count)=ReadInt(filein)
	gchar(loader,count)=ReadInt(filein)
	bchar(loader,count)=ReadInt(filein)
  Next
  charModel(loader)=ReadInt(filein)
  charJump1(loader)=ReadInt(filein)
  charJump2(loader)=ReadInt(filein)
  charJump3(loader)=ReadInt(filein) 
  CloseFile(filein)
 Next
 For loader=50 To 49+no_cameos
  filein=ReadFile("data/player"+ loader +".dat")
  charName$(loader)=ReadString(filein)
  For count=0 To 18
	chartex(loader,count)=ReadInt(filein)
	rchar(loader,count)=ReadInt(filein)
	gchar(loader,count)=ReadInt(filein)
	bchar(loader,count)=ReadInt(filein)
  Next
  charModel(loader)=ReadInt(filein)
  charJump1(loader)=ReadInt(filein)
  charJump2(loader)=ReadInt(filein)
  charJump3(loader)=ReadInt(filein) 
  CloseFile(filein)
 Next
End Function