;//////////////////////////////////////////////////////////////////////////////
;----------------------------- SURE SHOT: CREDITS -----------------------------
;//////////////////////////////////////////////////////////////////////////////

;////////////////////////// INTRO /////////////////////////////////
Function Intro()
;INITIAL MEDIA
;stencil fonts
fontStencil(0)=LoadFont("Stencil.ttf",12,0,0,0)
fontStencil(1)=LoadFont("Stencil.ttf",14,0,0,0)
fontStencil(2)=LoadFont("Stencil.ttf",16,0,0,0)
fontStencil(3)=LoadFont("Stencil.ttf",18,0,0,0)
fontStencil(4)=LoadFont("Stencil.ttf",20,0,0,0) 
fontStencil(5)=LoadFont("Stencil.ttf",22,0,0,0)
fontStencil(6)=LoadFont("Stencil.ttf",36,0,0,0)
;graphics
gTile=LoadImage("Graphics/Tile.JPG")
MaskImage gTile,0,100,0
gLogoA=LoadImage("Graphics/LogoA.png")
MaskImage gLogoA,0,100,0
gMDickie=LoadImage("Graphics/MDickie.bmp")
MaskImage gMDickie,255,0,255
gOptionA=LoadImage("Graphics/OptionA.bmp")
MaskImage gOptionA,0,100,0
gOptionB=LoadImage("Graphics/OptionB.bmp")
MaskImage gOptionB,0,100,0
;Loader("LOADING","HOLD YOUR FIRE!")
;location
optStage=1
tTree(1)=LoadTexture("World/Props/Tree01.bmp",4) 
LoadLocation()
;atmosphere
optAtmos=2
LoadAtmos()
CameraFogRange cam,200,700
;characters
no_plays=2 : optStance=1
LoadPlayers()
;logos
p(3)=LoadAnimMesh("World/Props/MTendo.3ds")
p(4)=LoadAnimMesh("World/Props/MDega.3ds")
p(5)=LoadAnimMesh("World/Props/MDickie.3ds")
For cyc=3 To 5
 PositionEntity p(cyc),wStageX#,wGround#+5,wStageZ#
 If cyc=<4 Then ScaleEntity p(cyc),0.15,0.15,0.15
 If cyc=5 Then ScaleEntity p(cyc),0.2,0.2,0.2
 pShadow(cyc)=LoadSprite("World/Sprites/Shadow.bmp",12)
 ScaleSprite pShadow(cyc),30,10
 RotateEntity pShadow(cyc),90,0,0
 SpriteViewMode pShadow(cyc),2
 EntityAlpha pShadow(cyc),0.2
 PositionEntity pShadow(cyc),wStageX#,wGround#+2.2,wStageZ#
 HideEntity p(cyc)
 HideEntity pShadow(cyc)
Next
;ammo
bulletCount=0
For cyc=1 To no_bullets
 bullet(cyc)=LoadMesh("World/Props/Bullet.3ds")
 ScaleEntity bullet(cyc),0.7,0.7,0.9
 HideEntity bullet(cyc)
 bulletState(cyc)=0
Next
;explosions
exCount=0
For cyc=1 To no_explodes
 ex(cyc)=LoadAnimMesh("World/Props/Explosion.3ds") 
 EntityFX FindChild(ex(cyc),"Burst"),1 
 HideEntity ex(cyc)
 exState(cyc)=0
Next
;process ambience
LoopSound sAmbience
chAmbience=PlaySound(sAmbience)
ChannelVolume chAmbience,0.5
PlaySound sJingle
;frame rating
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
gamState=1
go=0 : gotim=-50 : keytim=10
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
    gotim=gotim+1
	If gotim>50
	 If KeyDown(1) Or KeyDown(28) Then go=1
    EndIf

    ;CHARACTER ACTIONS
    For cyc=1 To 2
     ;get input
     cFire(1)=0 : cFire(2)=0
     If gotim=>100 And gotim=<200 Then cFire(1)=1 : cFire(2)=1
     If gotim=>300 And gotim=<400 Then cFire(1)=1 : cFire(2)=1
     If gotim=>500 And gotim=<600 Then cFire(1)=1 : cFire(2)=1
     If pAnim(cyc)=0 And cFire(cyc)=1 Then ChangeAnim(cyc,10) : pFireTim(cyc)=0
     ;animations
     If gotim=-20 Then pAnim(cyc)=1 : pAnimTim(cyc)=0
     If gotim>620 And pAnim(cyc)<>3 Then pAnim(cyc)=3 : pAnimTim(cyc)=0
     PlayerAnims(cyc)
     pHealth(cyc)=20
     ;gun fire effect
     If pType(cyc)=<5
      If pAnim(cyc)=10 And pAnimTim(cyc)>5
       EntityFX FindChild(p(cyc),"Flame"),1
       EntityAlpha FindChild(p(cyc),"Flame"),Rnd(-0.1,1.0) 
      Else 
       EntityAlpha FindChild(p(cyc),"Flame"),0
      EndIf
     EndIf
     ;update display
     RotateEntity p(cyc),0,pA#(cyc),0
     PositionEntity p(cyc),pX#(cyc),pY#(cyc),pZ#(cyc)
     PositionEntity pShadow(cyc),pX#(cyc),pY#(cyc)+0.2,pZ#(cyc)
    Next

    ;LOGO SEQUENCE
    ;mtendo
    If gotim=50 Then PlaySound sIntro : ShowEntity p(3) : ShowEntity pShadow(3)
    If gotim=110 Then Animate p(3),1,2,0
    If gotim=210 
     PlaySound sSwing : HideEntity p(3) : HideEntity pShadow(3) 
     ImpactEffect(wStageX#,wGround#+20,wStageZ#,0)
    EndIf
    ;mdega
    If gotim=250 Then PlaySound sIntro : ShowEntity p(4) : ShowEntity pShadow(4)
    If gotim=310 Then Animate p(4),1,2,0
    If gotim=410
     PlaySound sSwing : HideEntity p(4) : HideEntity pShadow(4)
     ImpactEffect(wStageX#,wGround#+20,wStageZ#,0)
    EndIf
    ;mdickie
    If gotim=450 Then PlaySound sIntro : ShowEntity p(5) : ShowEntity pShadow(5)
    If gotim=510 Then Animate p(5),1,3,0
    If gotim=600 Then PlaySound sRicochet : Animate p(5),3,5,0,5
    If gotim=630 Then PlaySound sCheer
    If gotim>700 Then go=1

    ;BULLET LIFE CYCLES
    BulletCycle()

    ;EXPLOSION LIFE CYCLES
    ExplosionCycle()
  	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then GetShot()

Wend
;initiate music
Loader("LOADING","HOLD YOUR FIRE!")
LoopSound sTheme
chTheme=PlaySound(sTheme)
StopChannel chAmbience
FreeSound sAmbience
;remove entities
FreeEntity world
FreeEntity cam 
FreeEntity camPivot
FreeEntity light
FreeEntity lightPivot
FreeEntity dummy
For cyc=1 To 5
 FreeEntity p(cyc)
 FreeEntity pShadow(cyc)
Next
For cyc=1 To no_bullets
 FreeEntity bullet(cyc)
Next
For cyc=1 To no_explodes
 FreeEntity ex(cyc)
Next
;proceed
screen=1
End Function

;///////////////////////// 8. CREDITS ///////////////////////////////
Function Credits()
;frame rating
period=1000/FPS
time=MilliSecs()-period
PlaySound sCheer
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
	
	;COUNTERS
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PORTAL
    gotim=gotim+1
	If gotim>50 
	 If KeyDown(1) Or KeyDown(28) Then go=1
	EndIf
	
	;SCROLLER
	If gotim>50
	 scroll#=scroll#-1
	 If KeyDown(200) Then scroll#=scroll#-10
	 If KeyDown(208) Then scroll#=scroll#+12
	 If scroll#<-1300 Then scroll#=565
	 If scroll#>565 Then scroll#=-1300
	EndIf
	
 UpdateWorld
 Next
 RenderWorld tween#

 ;DISPLAY
 TileImage gTile
 DrawImage gLogoA,400,160+scroll#
 SetFont fontStencil(5)
 Outline("This game was made single-handedly",400,318+scroll#,30,10,0,130,130,65)
 Outline("in a month. Consider that...",400,342+scroll#,30,10,0,130,130,65)
 ;credits
 Outline("CONCEPT",400,400+scroll#,30,10,0,130,130,65)
 Outline("© MDickie 2000-2004",400,420+scroll#,40,20,0,240,240,130)
 Outline("GAME DESIGN",400,460+scroll#,30,10,0,130,130,65)
 Outline("Mat Dickie",400,480+scroll#,40,20,0,240,240,130)
 Outline("PROGRAMMING",400,520+scroll#,30,10,0,130,130,65)
 Outline("Mat Dickie",400,540+scroll#,40,20,0,240,240,130)
 Outline("2D GRAPHICS",400,580+scroll#,30,10,0,130,130,65)
 Outline("Mat Dickie",400,600+scroll#,40,20,0,240,240,130)
 Outline("3D MODELING",400,640+scroll#,30,10,0,130,130,65)
 Outline("Mat Dickie",400,660+scroll#,40,20,0,240,240,130)
 Outline("ANIMATION",400,700+scroll#,30,10,0,130,130,65)
 Outline("Mat Dickie",400,720+scroll#,40,20,0,240,240,130)
 Outline("TEXTURING",400,760+scroll#,30,10,0,130,130,65)
 Outline("Mat Dickie",400,780+scroll#,40,20,0,240,240,130)
 Outline("SOUND FX",400,820+scroll#,30,10,0,130,130,65)
 Outline("Mat Dickie",400,840+scroll#,40,20,0,240,240,130)
 Outline("THEME MUSIC",400,880+scroll#,30,10,0,130,130,65)
 Outline("Mat Dickie",400,900+scroll#,40,20,0,240,240,130)
 Outline("NARRATIVE",400,940+scroll#,30,10,0,130,130,65)
 Outline("Mat Dickie",400,960+scroll#,40,20,0,240,240,130)
 Outline("PUBLISHING",400,1000+scroll#,30,10,0,130,130,65)
 Outline("Mat Dickie",400,1020+scroll#,40,20,0,240,240,130)
 ;extras
 Outline("THANKS",400,1070+scroll#,30,10,0,130,130,65)
 Outline("To all of my fellow game designers.",400,1090+scroll#,40,20,0,240,240,130)
 Outline("If you weren't so incompetent, i wouldn't",400,1112+scroll#,40,20,0,240,240,130)
 Outline("have the motivation to innovate!",400,1134+scroll#,40,20,0,240,240,130)
 Outline("Keep dropping the ball so",400,1156+scroll#,40,20,0,240,240,130)
 Outline("that i can run with it...",400,1178+scroll#,40,20,0,240,240,130)
 DrawImage gMDickie,400,1270+scroll#

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then GetShot()

Wend
PlaySound sMenuGo
screen=1
End Function

;////////////////////// 9. OUTRO /////////////////////////////
Function Outro()
Loader("Loading","Hold Your Fire!")
;camera
cam=CreateCamera()
CameraViewport cam,0,0,GraphicsWidth(),GraphicsHeight()
PositionEntity cam,0,20,-36
RotateEntity cam,5,0,0
CameraClsMode cam,0,1
;ClsColor 255,0,255
;CameraClsColor cam,255,0,255
;light
light=CreateLight(1)
PositionEntity light,0,10,-30
AmbientLight 200,200,200
;CHARACTERS
;player1
cyc=1
p(cyc)=LoadAnimMesh("Characters/Player1/Player.3ds")
pSeq(cyc,100)=LoadAnimSeq(p(cyc),"Characters/Sequences/Hand2Hand.3ds")
pSeq(cyc,1)=ExtractAnimSeq(p(cyc),910,940,pSeq(cyc,100))
PositionEntity p(cyc),-9,0,-1
RotateEntity p(cyc),0,210,0
;player2
cyc=2
p(cyc)=LoadAnimMesh("Characters/Player2/Player.3ds")
pSeq(cyc,100)=LoadAnimSeq(p(cyc),"Characters/Sequences/Hand2Hand.3ds")
pSeq(cyc,1)=ExtractAnimSeq(p(cyc),950,980,pSeq(cyc,100))
PositionEntity p(cyc),9,0,-1
RotateEntity p(cyc),0,150,0
;player1
cyc=3
p(cyc)=LoadAnimMesh("Characters/Trooper/Trooper.3ds")
pSeq(cyc,100)=LoadAnimSeq(p(cyc),"Characters/Sequences/Hand2Hand.3ds")
pSeq(cyc,1)=ExtractAnimSeq(p(cyc),990,1020,pSeq(cyc,100))
PositionEntity p(cyc),0,0,0
RotateEntity p(cyc),0,180,0
;common traits
For cyc=1 To 3
 ScaleEntity p(cyc),0.3,0.3,0.3 
 Animate p(cyc),1,Rnd(0.05,0.1),pSeq(cyc,1),0
 HideEntity FindChild(p(cyc),"Gun")
 HideEntity FindChild(p(cyc),"Flame")
Next
Animate p(3),1,Rnd(0.3,0.5),pSeq(3,1),0
;frame rating
period=1000/FPS
time=MilliSecs()-period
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
	If gotim>20
	 If KeyDown(1) Or KeyDown(28) Or gotim>500 Then go=1
	EndIf
	
 UpdateWorld
 Next
 TileImage gTile
 DrawImage gLogoA,rX#(400),rY#(150)
 RenderWorld tween#

 ;DISPLAY
 SetFont fontStencil(5)
 Outline("Nobody was harmed in the making of this game.",400,490,40,20,0,240,240,130)
 Outline("All of the characters in Sure Shot are portrayed",400,515,40,20,0,240,240,130)
 Outline("by highly trained stunt actors. They don't hate",400,540,40,20,0,240,240,130)
 Outline("each other. In fact, they LOVE each other!",400,565,40,20,0,240,240,130)
 SetFont font(1)
 Outline("(in a manly way)",465,580,65,90,50,100,120,60)

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then GetShot()

Wend
;leave
SaveOptions()
SaveProgress()
screen=0
End Function