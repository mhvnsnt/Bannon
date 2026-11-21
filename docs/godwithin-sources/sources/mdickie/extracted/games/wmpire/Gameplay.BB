;-------------------------------------------------------------------------
;//////////////////////////// WRESTLING MPIRE ////////////////////////////
;-------------------------------------------------------------------------
;~~~~~~~~~~~~~~~~~~~~~ Copyright © Mat Dickie 2004 ~~~~~~~~~~~~~~~~~~~~~~~
;~~~~~~~~~~ This program may not be re-released under any other ~~~~~~~~~~
;~~~~~~~ identity or sold commercially without express permission. ~~~~~~~
;~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

AppTitle "MDickie's Wrestling MPire"
Graphics3D 800,600,16,1
;HWMultiTex 0
AutoMidHandle True
SeedRnd(MilliSecs()) 
SetBuffer BackBuffer() 
MoveMouse 800,600                  
Global chSong
Global sSong=LoadSound("music/theme01.wav")
Global sIntro=LoadSound("sfx/intro.wav")

;FONTS
Global font0=LoadFont("helvetica",11,1,0,0)
Global font1=LoadFont("helvetica",15,1,0,0)
Global font2=LoadFont("helvetica",20,1,0,0)
Global font2b=LoadFont("helvetica",25,1,0,0)
Global font3=LoadFont("helvetica",28,1,0,0)
Global font4=LoadFont("helvetica",36,1,0,0)
;menu FX
Global sMenuBrowse=LoadSound("sfx/menu1.wav")
Global sMenuSelect=LoadSound("sfx/menu2.wav")
Global sMenuGo=LoadSound("sfx/menu3.wav")
Global sMenuBack=LoadSound("sfx/menu4.wav")
;initial includes
Color 30,30,30
Cls : Text 50,50,"Loading values..." : Flip
Include "values.bb"
Include "create.bb"
no_chars=13
LoadChars()
gTile=LoadImage("gfx/tile.bmp")
gLogo1=LoadImage("gfx/logo01.bmp")
Cls : Text 50,50,"Loading intro..." : Flip

;////////////////////////// INTRO /////////////////////////////////////
Intro()
Function Intro()
;temp material
tempVideo1=LoadTexture("gfx/video.jpg")
tempVideo2=LoadTexture("gfx/logo01.bmp")
tempCrowd=LoadTexture("world/crowd/crowder2.bmp",4)
tHair(0)=LoadTexture("costumes/hair/hair02.jpg")
tFace(0)=LoadTexture("costumes/faces/face10.jpg")
tBody(0)=LoadTexture("costumes/bodies/body57.jpg")
tArms(0)=LoadTexture("costumes/arms/arm08.jpg")
tLegs(0)=LoadTexture("costumes/legs/legs23.jpg")
tempExpression=LoadTexture("costumes/speech/eyes_face.jpg")
tempScream=LoadTexture("costumes/speech/speak03.jpg")
;sounds
sCrowd(1)=LoadSound("sfx/crowd_loop.wav")
sCrowd(2)=LoadSound("sfx/crowd_cheer.wav")
sCrowd(5)=LoadSound("sfx/crowd_oh.wav")
sCrowd(8)=LoadSound("sfx/crowd_laugh.wav")
sCrowd(11)=LoadSound("sfx/crowd_chant.wav")
sFall=LoadSound("sfx/fall.wav")
sImpact3=LoadSound("sfx/impact_generic3.wav")
sStep1=LoadSound("sfx/step01.wav")
sShuffle=LoadSound("sfx/shuffle.wav") 
sPain(3)=LoadSound("sfx/pain3.wav")
sPain(4)=LoadSound("sfx/pain4.wav")
LoopSound sCrowd(1)
chCrowd=PlaySound(sCrowd(1))
ChannelVolume chCrowd,0.4
;camera & atmos
dummy=CreatePivot()
camPivot=CreatePivot()
cam=CreateCamera()
CameraViewport cam,0,0,GraphicsWidth(),GraphicsHeight()
;camX#=75 : camZ#=50 : camY#=30
camX#=-10 : camZ#=75 : camY#=50
camTX#=camX# : camTZ#=camZ# : camTY#=camY#
camType=8 : camFoc=1 : camSpeed#=0.5
PositionEntity cam,camX#,camY#,camZ#
AmbientLight 210,200,195
light=CreateLight(1) 
LightColor light,180,180,180
PositionEntity light,0,100,0
;arena
arena=LoadAnimMesh("world/arena/arena.3ds")
RotateEntity arena,0,270,0
EntityOrder arena,9
EntityAlpha FindChild(arena,"Curtain"),0.85
EntityTexture FindChild(arena,"Screen"),tempVideo1
For count=1 To 21
 If count<10 Then affix$="Crowder0" Else affix$="Crowder"
 EntityTexture FindChild(arena,affix$+""+count),tempCrowd
Next
wGround#=2.2 : wStage#=26
wNorth#=825 : wSouth#=-504
wEast#=542 : wWest#=-392
;ropes
For cyc=1 To 12
 rope(cyc)=LoadAnimMesh("world/ropes/ropes.3ds")
 If cyc=<4 Then r=160 : g=0 : b=0
 If cyc=>5 And cyc=<8 Then r=255 : g=255 : b=255
 If cyc=>9 Then r=0 : g=0 : b=180
 EntityColor FindChild(rope(cyc),"RopeA"),r,g,b
 EntityColor FindChild(rope(cyc),"RopeB"),r,g,b
 EntityColor FindChild(rope(cyc),"RopeC"),r,g,b
Next
PlaceRopes(1,46.75)
PlaceRopes(5,39.2)
PlaceRopes(9,32)
;character
CopyChar(13,0)
charHair(0,2)=0
charFace(0,2)=0
charBody(0,2)=0
charArms(0,2)=0
charLegs(0,2)=0
cyc=1 : pChar(cyc)=0
p(cyc)=LoadAnimMesh("model/bodies/body"+charModel(pChar(cyc),2)+".3ds");0
scaler#=charHeight(pChar(cyc))*0.0025
ScaleEntity p(cyc),0.37+scaler#,0.37+scaler#,0.37+scaler#
EntityOrder p(cyc),8
GetLimbs(cyc)
ApplyCostume(cyc,pChar(cyc),2)
GetAccessories(cyc,pChar(cyc),2) 
For count=19 To no_weapLimbs
 HideEntity pLimb(cyc,count)
Next
EntityTexture pLimb(cyc,1),tempExpression,0,5 
;routines
Seq(302)=LoadAnimSeq(p(cyc),"model/sequences/movement.3ds")
Seq(308)=LoadAnimSeq(p(cyc),"model/sequences/climbing.3ds")
Seq(1)=ExtractAnimSeq(p(cyc),170,210,Seq(302)) ;stand
Seq(102)=ExtractAnimSeq(p(cyc),360,500,Seq(308)) ;climb onto turnbuckle
Seq(103)=ExtractAnimSeq(p(cyc),510,550,Seq(308)) ;perch on turnbuckle
Seq(56)=ExtractAnimSeq(p(cyc),1210,1310,Seq(308)) ;fall onto front
Seq(14)=ExtractAnimSeq(p(cyc),840,870,Seq(308)) ;lying on front
pX#(cyc)=15 : pY#(cyc)=26 : pZ#(cyc)=55 : pYA#(cyc)=45
pAnimTim(cyc)=0 : pAnim(cyc)=0
Animate p(cyc),1,1,Seq(1),0
;shadow
pShadow(1)=LoadSprite("world/sprites/shadow.bmp",12)
ScaleSprite pShadow(1),9,9
RotateEntity pShadow(1),90,0,0
SpriteViewMode pShadow(1),2
EntityAlpha pShadow(1),0.2
;frame rating
UpdateWorld
RenderWorld 1
period=1000/30
time=MilliSecs()-period
go=0 : gotim=0 : screen=-1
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
	;If k=ticks Then CaptureWorld
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	;portal
    gotim=gotim+1
	If gotim>20 And keytim=0
	 If KeyDown(1) Or KeyDown(28) Or KeyDown(2) Or KeyDown(3) Or JoyDown(1) Or MouseDown(1) 
	  camX#=69 : camZ#=375 : camY#=28 : pAnimTim(1)=352
	 EndIf
    EndIf

    ;ANIMATIONS
    ;init
    If pAnim(cyc)=0
     If pAnimTim(cyc)>35 Then pAnim(cyc)=10 : pAnimTim(cyc)=0
    EndIf
    ;climb turnbuckle
    If pAnim(cyc)=10
     If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.3,Seq(102),5 : PlaySound sCrowd(2)
     If pAnimTim(cyc)=20 Or pAnimTim(cyc)=32 Or pAnimTim(cyc)=52 Or pAnimTim(cyc)=90 Then ProduceSound(sShuffle,22050,0)
     If pAnimTim(cyc)=23 Or pAnimTim(cyc)=45 Or pAnimTim(cyc)=65 Or pAnimTim(cyc)=75 Then PlaySound sStep1
     If pAnimTim(cyc)=97
      pX#(cyc)=7 : pY#(cyc)=46 : pZ#(cyc)=63
      PositionEntity p(1),pX#(1),pY#(1),pZ#(1)
      pYA#(cyc)=225 : Animate p(cyc),3,0.5,Seq(103),0
      pAnim(cyc)=11 : pAnimTim(cyc)=0 : PlaySound sShuffle
     EndIf
    EndIf
    ;turn
    If pAnim(cyc)=11
     If pYA#(cyc)>45 Then pYA#(cyc)=pYA#(cyc)-35
     If pYA#(cyc)<50 Then pAnim(cyc)=20 : pAnimTim(cyc)=0 : EntityTexture pLimb(cyc,1),tempScream,0,4 
    EndIf
    ;fall
    If pAnim(cyc)=20
     If pAnimTim(cyc)=0 Then pYA#(cyc)=45 : Animate p(cyc),3,1.1,Seq(56),5 : PlaySound sCrowd(5)
     If pAnimTim(cyc)=3 Then PlaySound sPain(4)
     If pAnimTim(cyc)>5 And pAnimTim(cyc)<60 Then MoveEntity p(cyc),0,0,-1
     pX#(cyc)=EntityX(p(cyc)) : pZ#(cyc)=EntityZ(p(cyc))
     If pAnimTim(cyc)<10 Then pY#(cyc)=pY#(cyc)+1.2
     If pAnimTim(cyc)>10 And pY#(cyc)>26 Then pY#(cyc)=pY#(cyc)-0.7
     If pAnimTim(cyc)=51
      PlaySound sImpact3 : PlaySound sFall : PlaySound sPain(3) : PlaySound sCrowd(8)
     EndIf
     If pAnimTim(cyc)=90 Then Animate p(cyc),1,0.2,Seq(14),5 : camType=3
    EndIf
    pAnimTim(cyc)=pAnimTim(cyc)+1
    ;update display
    PositionEntity p(1),pX#(1),pY#(1),pZ#(1)
	RotateEntity p(1),0,pYA#(1),0 
    PositionEntity pShadow(1),pX#(1),26.1,pZ#(1)
    PointEntity light,p(1)
    Camera()
    If pAnimTim(cyc)=120 Then PlaySound sIntro
    If pAnimTim(cyc)=230 Then PlaySound sCrowd(11)
    If pAnimTim(cyc)>255 Then PointEntity cam,FindChild(arena,"Screen") : pAnim(1)=99
    If pAnimTim(cyc)>352 Then EntityTexture FindChild(arena,"Screen"),tempVideo2 ;: camX#=69 : camZ#=375 : camY#=28
    If pAnimTim(cyc)>355 Then go=1
	
UpdateWorld
Next
RenderWorld 1

If go=1 Then Loader("Please Wait","Loading game...")

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()

Wend
PlaySound sMenuGo
LoopSound sSong
chSong=PlaySound(sSong)
FreeEntity arena
For cyc=1 To 12
 FreeEntity rope(cyc)
Next
FreeEntity dummy
FreeEntity light
FreeEntity cam 
FreeEntity camPivot
FreeEntity p(1)
FreeEntity pShadow(1)
FreeTexture tempCrowd
FreeTexture tempVideo1
FreeTexture tempVideo2
FreeTexture tempExpression
FreeTexture tempScream
FreeTexture tHair(0)
FreeTexture tFace(0)
FreeTexture tBody(0)
FreeTexture tArms(0)
FreeTexture tLegs(0)
FreeSound sImpact3
FreeSound sFall
FreeSound sStep1
FreeSound sShuffle
FreeSound sPain(3)
FreeSound sPain(4)
FreeSound sCrowd(1)
FreeSound sCrowd(2)
FreeSound sCrowd(5)
FreeSound sCrowd(8)
FreeSound sCrowd(11)
End Function

;INCLUDES
Include "menus.bb"
Loader("Please Wait","Loading data...")
Include "AI.bb"
Include "booking.bb"
Include "news.bb"
Include "anims.bb"
Include "promos.bb"
Include "moves.bb"
Include "subs.bb"
Include "props.bb"
Loader("Please Wait","Loading images...")
LoadImages()
Loader("Please Wait","Loading textures...")
LoadTextures()
LoadSounds()
Loader("Please Wait","Loading statistics...")
LoadItems()
LoadWeapons()
;READ SAVED DATA
LoadFeds()
LoadChars()
LoadPhotos()
Loader("Please Wait","Loading world data...")
RestoreOptions()
RestoreControls()
RestoreProgress()
RestoreLegends()
GetMatch()

;------------ MAIN LOOP (Destiny Provider) -----------------
screen=1
Repeat
 If screen=1 Then Titles()
 If screen=2 Then Create()
 If screen=3 Then Main()
 If screen=4 Then Options()
 If screen=5 Then RedefineKeys()
 If screen=6 Then CharSelect(0) ;for play
 If screen=7 Then CharSelect(1) ;for editing
 If screen=8 Then Credits()
 If screen=9 Then MatchSetup()
 If screen=10 Then GimmickSetup()
 If screen=11 Then ArenaSetup()
 If screen=12 Then GfxOptions()
 If screen=13 Then FedSelect()
 If screen=14 Then RedefinePad()
 If screen=15 Then Outro()
 If screen=16 Then SlotSelect()
 If screen=17 Then Calendar()
 If screen=18 Then Aftermath()
 If screen=19 Then CharSelect(2) ;for getting subject
 If screen=20 Then Training()
 If screen=21 Then EndNight()
 If screen=22 Then CharSelect(3) ;for preview
 If screen=23 Then Meeting()
 If screen=24 Then ContractNegotiations()
 If screen=25 Then WorldNews()
 If screen=26 Then EndCareer()
 If screen=27 Then HallOfFame()
 If screen=28 Then NightDelay()
 If screen=29 Then WorldLeaders()
 If KeyDown(56) And KeyDown(45) Then End
Until screen=0
End 

;////////////////////// 3. MAIN /////////////////////////////
Function Main()
;LOADING
If optRes<>2
 Loader("Please Wait","Changing resolution...")
 ;ChannelVolume chSong,0.3
 ;PlaySound sWarning
 If optRes=0 Then Graphics3D 320,240,16,1
 If optRes=1 Then Graphics3D 640,480,16,1
 If optRes=3 Then Graphics3D 1024,768,16,1
 If optRes=4 Then Graphics3D 1280,1024,16,1
 currRes=optRes
 LoadImages()
 Loader("Please Wait","Adjusting game media...")
 LoadTextures()
 LoadPhotos()
 LoadWeapons()
EndIf
Loading(0)
SetFont font1 : Color 255,255,255
Text rX#(400),rY#(510),"Loading arena...",1,15
Flip
;init crowd
;ChannelVolume chSong,1
LoopSound sCrowd(1)
chCrowd=PlaySound(sCrowd(1))
ChannelVolume chCrowd,0.3
crowdVol#=1.0 : crowdVolT#=0.5 
crowdPitch#=8000 : crowdPitchT#=7000 

;CAMERAS & ATMOSPHERE
dummy=CreatePivot()
camPivot=CreatePivot()
cam=CreateCamera()
CameraViewport cam,0,0,GraphicsWidth(),GraphicsHeight()
camX#=75 : camZ#=160 : camY#=35
camType=3 : camFoc=1 : camSpeed#=1
PositionEntity cam,camX#,camY#,camZ#
camTemper=0 : camTempFoc=0 : camPause=0
;get atmosphere
lightAmbR=210 : lightAmbG=200 : lightAmbB=195
If game=1 And gamVariable(slot)=8 Then arenaAtmos=12 ;power failure!
If arenaAtmos>0 Then CameraFogMode cam,1
If arenaAtmos=1 Then CameraFogColor cam,0,0,0 ;dark horizon 
If arenaAtmos=2 Then CameraFogColor cam,200,200,210 ;light horizon
If arenaAtmos=3 Then CameraFogColor cam,190,130,100 ;dusty horizon
If arenaAtmos=4 Then CameraFogColor cam,255,210,150 ;cream horizon
If arenaAtmos=5 Then CameraFogColor cam,255,100,0 ;orange horizon
If arenaAtmos=6 Then CameraFogColor cam,120,40,10 ;cola horizon
If arenaAtmos=7 Then CameraFogColor cam,180,100,220 ;purple horizon
If arenaAtmos=8 Then CameraFogColor cam,200,200,250 ;sky blue horizon
If arenaAtmos=9 Then CameraFogColor cam,70,50,60 ;dark haze
If arenaAtmos=10 Then CameraFogColor cam,180,150,120 ;thick fog
If arenaAtmos=11 Then CameraFogColor cam,30,30,70 : lightAmbR=90 : lightAmbG=80 : lightAmbB=110 ;dim
If arenaAtmos=12 Then CameraFogColor cam,0,0,0 : lightAmbR=30 : lightAmbG=20 : lightAmbB=40 ;dark
If arenaAtmos=13 Then CameraFogColor cam,190,50,50 : lightAmbR=220 : lightAmbG=150 : lightAmbB=150 ;red
If arenaAtmos=14 Then CameraFogColor cam,100,200,100 : lightAmbR=180 : lightAmbG=220 : lightAmbB=180 ;greens
If arenaAtmos=15 Then CameraFogColor cam,150,50,180 : lightAmbR=180 : lightAmbG=180 : lightAmbB=220 ;blue
If arenaAtmos=no_atmos Then CameraFogColor cam,Rnd(20,255),Rnd(20,255),Rnd(20,255) : lightAmbR=Rnd(20,255) : lightAmbG=Rnd(20,255) : lightAmbB=Rnd(20,255) : arenaOutside=0 ;random!
;apply atmosphere
If arenaAtmos=10 Then CameraFogRange cam,30,170 Else CameraFogRange cam,200,550
AmbientLight lightAmbR,lightAmbG,lightAmbB
arenaLighting=0
light=CreateLight(1)
lightPivot=CreatePivot()
PositionEntity light,0,100,0
If arenaAtmos=>no_atmos-5 
 LightColor light,120,120,120 : PositionEntity lightPivot,0,15,0 
Else 
 LightColor light,200,200,200 : PositionEntity lightPivot,0,25,-200
EndIf
If arenaAtmos=12 Then LightColor light,20,20,50
PointEntity light,lightPivot

;wwwwwwwwwwwwwwwwwwwwww WORLD wwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwww
;load model
arena=LoadAnimMesh("world/arena/arena.3ds")
RotateEntity arena,0,270,0
EntityOrder arena,9
;GET ARENA COMPONENTS
tBackWall=0 : tBackGround=0 : tArenaWall=0 : tArenaRoof=0 : tArenaGround=0
If arenaPreset=1 Then tBackWall=5 : tBackGround=0 : tArenaWall=0 : tArenaRoof=0 : tArenaGround=1 : arenaRailings=1 ;dirty stadium
If arenaPreset=2 Then tBackWall=1 : tBackGround=11 : tArenaWall=0 : tArenaRoof=0 : tArenaGround=2 : arenaRailings=2 ;dark stadium
If arenaPreset=3 Then tBackWall=0 : tBackGround=2 : tArenaWall=0 : tArenaRoof=0 : tArenaGround=3 : arenaRailings=0 ;wooden stadium
If arenaPreset=4 Then tBackWall=5 : tBackGround=1 : tArenaWall=6 : tArenaRoof=6 : tArenaGround=0 : arenaRailings=2 ;red hall
If arenaPreset=5 Then tBackWall=0 : tBackGround=11 : tArenaWall=14 : tArenaRoof=14 : tArenaGround=13 : arenaRailings=1 ;concrete hall
If arenaPreset=6 Then tBackWall=1 : tBackGround=0 : tArenaWall=7 : tArenaRoof=7 : tArenaGround=2 : arenaRailings=2 ;dark hall
If arenaPreset=7 Then tBackWall=2 : tBackGround=1 : tArenaWall=8 : tArenaRoof=8 : tArenaGround=3 : arenaRailings=0 ;wooden hall
If arenaPreset=8 Then tBackWall=4 : tBackGround=3 : tArenaWall=8 : tArenaRoof=8 : tArenaGround=12 : arenaRailings=1 ;leisure centre
If arenaPreset=9 Then tBackWall=4 : tBackGround=1 : tArenaWall=4 : tArenaRoof=4 : tArenaGround=1 : arenaRailings=3 ;desert hall
If arenaPreset=10 Then tBackWall=5 : tBackGround=2 : tArenaWall=9 : tArenaRoof=10 : tArenaGround=1 : arenaRailings=2 ;road wild
If arenaPreset=11 Then tBackWall=3 : tBackGround=11 : tArenaWall=9 : tArenaRoof=10 : tArenaGround=15 : arenaRailings=3 ;backyard
If arenaPreset=12 Then tBackWall=3 : tBackGround=4 : tArenaWall=9 : tArenaRoof=10 : tArenaGround=4 : arenaRailings=0 ;beach
;random!
If arenaPreset=13 Then tBackWall=Rnd(0,13) : tBackGround=Rnd(0,13) : tArenaWall=Rnd(0,13) : tArenaRoof=Rnd(0,13) : tArenaGround=Rnd(0,13) : arenaRailings=Rnd(0,3)
;APPLY ARENA COMPONENTS
If tBackWall>0 
 tBackWall=LoadTexture("world/arena/variations/material"+tBackWall+".jpg")
 For count=5 To 9
  EntityTexture FindChild(arena,"Wall0"+count),tBackWall
 Next
 EntityTexture FindChild(arena,"Wall10"),tBackWall
 EntityTexture FindChild(arena,"BackRoof"),tBackWall
EndIf
If tBackGround>0 
 tBackGround=LoadTexture("world/arena/variations/material"+tBackGround+".jpg")
 EntityTexture FindChild(arena,"BackFloor"),tBackGround
EndIf
If tArenaWall>0 
 tArenaWall=LoadTexture("world/arena/variations/material"+tArenaWall+".jpg")
 For count=1 To 4
  EntityTexture FindChild(arena,"Wall0"+count),tArenaWall
 Next
EndIf
If tArenaRoof>0 
 tArenaRoof=LoadTexture("world/arena/variations/material"+tArenaRoof+".jpg")
 EntityTexture FindChild(arena,"Ceiling"),tArenaRoof
 EntityColor FindChild(arena,"Ceiling"),180,180,180
EndIf
If tArenaGround>0 
 tArenaGround=LoadTexture("world/arena/variations/material"+tArenaGround+".jpg")
 EntityTexture FindChild(arena,"Ground"),tArenaGround
EndIf
If arenaRailings>0
 If arenaRailings=1 Then r=160 : g=160 : b=160 ;grey
 If arenaRailings=2 Then r=80 : g=80 : b=80 ;dark
 If arenaRailings=3 Then r=140 : g=100 : b=50 ;brown
 EntityColor FindChild(arena,"Rail_North"),r,g,b
 EntityColor FindChild(arena,"Rail_South"),r,g,b
 EntityColor FindChild(arena,"Rail_East"),r,g,b
EndIf
;apron
tArenaApron=0
If (arenaApron=1 Or arenaApron=2) And fed=>8 Then arenaApron=0
If arenaApron>0
 If arenaApron=1 Then tArenaApron=LoadTexture("world/aprons/TV/fed"+fed+".jpg")
 If arenaApron=2 Then tArenaApron=LoadTexture("world/aprons/PPVs/fed"+fed+".jpg")
 If arenaApron=3 Then tArenaApron=LoadTexture("world/aprons/Tribute.jpg")
 If arenaApron=4 Then tArenaApron=LoadTexture("world/aprons/Charity.jpg")
 If arenaApron=5 Then tArenaApron=LoadTexture("world/aprons/International.jpg")
 EntityTexture FindChild(arena,"Apron"),tArenaApron
EndIf
;canvas
tArenaCanvas=0
If arenaCanvas=3 And fed=>7 Then arenaCanvas=0
If arenaCanvas=1 Then EntityColor FindChild(arena,"Canvas"),200,200,250
If arenaCanvas=2 Then EntityColor FindChild(arena,"Canvas"),255,210,150
If arenaCanvas=3 Or arenaCanvas=4
 If arenaCanvas=3 Then tArenaCanvas=LoadTexture("world/aprons/canvases/fed"+fed+".jpg")
 If arenaCanvas=4 Then tArenaCanvas=LoadTexture("world/aprons/canvases/MPire.jpg")
 EntityTexture FindChild(arena,"Canvas"),tArenaCanvas
EndIf
;matting
If arenaMatting=0 Then HideEntity FindChild(arena,"Matting")
If arenaMatting=2 Then EntityColor FindChild(arena,"Matting"),50,50,50
If arenaMatting=3 Then EntityColor FindChild(arena,"Matting"),70,100,200
If arenaMatting=4 Then EntityColor FindChild(arena,"Matting"),120,90,50
;misc
EntityAlpha FindChild(arena,"Curtain"),0.85
EntityColor FindChild(arena,"BackRoof"),180,180,180
;EntityColor FindChild(arena,"Canvas"),200,230,255;Rnd(0,255),Rnd(0,255),Rnd(0,255)
;VIDEO SCREEN
tVideo(3)=LoadTexture("gfx/fed"+fed+".bmp")
If arenaApron=3
 tVideo(4)=LoadTexture("data/portraits/photo"+fedRoster(9,fedSize(9))+".bmp")
 ScaleTexture tVideo(4),1,2
 PositionTexture tVideo(4),1,0.85 
Else
 tVideo(4)=LoadTexture("world/shots/stage"+arenaPreset+".jpg")
EndIf
vid=3 : oldVid=0
If arenaApron=3 Then vid=4
EntityTexture FindChild(arena,"Screen"),tVideo(vid)
If fed=7 Then EntityTexture FindChild(arena,"Screen"),tCrate
EntityFX FindChild(arena,"Screen"),1
EntityTexture FindChild(arena,"Picture"),tVideo(3)
;CROWD
tCrowd=Rnd(1,4)
For count=1 To 21
 If count<10 Then affix$="Crowder0" Else affix$="Crowder"
 If optCrowd=3 Then tCrowd=Rnd(1,4) ;full detail
 EntityTexture FindChild(arena,affix$+""+count),tCrowder(tCrowd)
 If optCrowd=1 And (count=<7 Or count>14) Then HideEntity FindChild(arena,affix$+""+count)
 If arenaCrowd=0 Or optCrowd=0 Then HideEntity FindChild(arena,affix$+""+count)
Next
For count=1 To 5
 EntityColor FindChild(arena,"Crowd0"+count),220,220,220
 If arenaCrowd=<1 Then HideEntity FindChild(arena,"Crowd0"+count)
Next

;ROPES
For cyc=1 To 12
 rope(cyc)=LoadAnimMesh("world/ropes/ropes.3ds")
 ExtractAnimSeq(rope(cyc),  0, 50,0);1
 ExtractAnimSeq(rope(cyc), 60,155,0);2
 ropAnim(cyc)=0 : ropAnimTim(cyc)=0 : ropBurning(cyc)=0
 ;get colours
 If arenaRopes=0 ;red,white,and blue
  If cyc=<4 Then r=160 : g=0 : b=0
  If cyc=>5 And cyc=<8 Then r=255 : g=255 : b=255
  If cyc=>9 Then r=0 : g=0 : b=180
 EndIf
 If arenaRopes=1 Then r=160 : g=0 : b=0 ;all red
 If arenaRopes=2 Then r=0 : g=130 : b=250 ;all blue
 If arenaRopes=3 Then r=0 : g=0 : b=0 ;all black
 If arenaRopes=4 Then r=255 : g=255 : b=255 ;all white
 If arenaRopes=5 ;mdickie
  If cyc=<4 Then r=255 : g=200 : b=0
  If cyc=>5 And cyc=<8 Then r=220 : g=90 : b=0
  If cyc=>9 Then r=120 : g=0 : b=0
 EndIf
 If arenaRopes=6 ;black,white,yellow
  If cyc=<4 Then r=0 : g=0 : b=0
  If cyc=>5 And cyc=<8 Then r=255 : g=255 : b=255
  If cyc=>9 Then r=255 : g=200 : b=0
 EndIf
 If arenaRopes=7 ;green,white,brown
  If cyc=<4 Then r=0 : g=120 : b=0
  If cyc=>5 And cyc=<8 Then r=220 : g=220 : b=220
  If cyc=>9 Then r=110 : g=50 : b=0
 EndIf
 If arenaRopes=8 ;mexican
  If cyc=<4 Then r=180 : g=40 : b=0
  If cyc=>5 And cyc=<8 Then r=255 : g=255 : b=255
  If cyc=>9 Then r=0 : g=150 : b=0
 EndIf
 If arenaRopeType>0 Then r=255 : g=255 : b=255
 ;novelty type
 ropTex=0 : ropFX=0
 If arenaRopeType=1 Then ropTex=tBarbs : ropFX=0
 If arenaRopeType=2 Then ropTex=tElectric : ropFX=1
 If arenaRopeType=3 Then ropTex=tFlames(1) : ropFX=1
 If r=0 And g=0 And b=0 Then ropTex=tFlames(0)
 If ropTex>0
  r=255 : g=255 : b=255
  EntityTexture FindChild(rope(cyc),"RopeA"),ropTex : EntityFX FindChild(rope(cyc),"RopeA"),ropFX
  EntityTexture FindChild(rope(cyc),"RopeB"),ropTex : EntityFX FindChild(rope(cyc),"RopeB"),ropFX
  EntityTexture FindChild(rope(cyc),"RopeC"),ropTex : EntityFX FindChild(rope(cyc),"RopeC"),ropFX
 EndIf
 ;apply colour
 EntityColor FindChild(rope(cyc),"RopeA"),r,g,b
 EntityColor FindChild(rope(cyc),"RopeB"),r,g,b
 EntityColor FindChild(rope(cyc),"RopeC"),r,g,b
Next
;placing
PlaceRopes(1,46.75)
PlaceRopes(5,39.2)
PlaceRopes(9,32)
ropTexPos#=1

;CAGE
If arenaCage>0
 cage=LoadAnimMesh("world/cage/cage.3ds")
 RotateEntity cage,0,270,0
 cageX#=0 : cageY#=0 : cageZ#=0 : cagetim=100
 ;mesh or bars?
 For count=1 To 5
  If arenaCage=1 Then EntityTexture FindChild(cage,"Cage0"+count),tCage1
  If arenaCage=>2 And arenaCage=<5 Then EntityTexture FindChild(cage,"Cage0"+count),tCage2
  If arenaCage=6 Then EntityTexture FindChild(cage,"Cage0"+count),tGlass : EntityAlpha FindChild(cage,"Cage0"+count),0.4
 Next
 ;topless
 If arenaCage=>2 And arenaCage=<5 Then HideEntity FindChild(cage,"Cage05")
 ;coloured versions
 If arenaCage=>3 And arenaCage=<5
  If arenaCage=3 Then r=50 : g=50 : b=50
  If arenaCage=4 Then r=20 : g=50 : b=210
  If arenaCage=5 Then r=Rnd(50,255) : g=Rnd(50,255) : b=Rnd(50,255)
  For count=1 To CountChildren(cage)
   EntityColor GetChild(cage,count),r,g,b
  Next
 EndIf
EndIf
;get world blocks
SetWorldBlocks()
;reset ghosting
For count=0 To 10
 Ghosted(count)=0
Next

;iiiiiiiiiiiiiii ITEMS iiiiiiiiiiiiiiiiiiiiiiiiii
rotor=-1
If no_items>0
For cyc=1 To no_items
 Loading(0)
 SetFont font1 : Color 255,255,255
 Text rX#(400),rY#(510),"Loading items...",1,1
 Flip
 ;SELECTION
 If itemSelection=0 Or itemSelection=items_available+3 Then iType(cyc)=Rnd(0,items_available) Else iType(cyc)=itemSelection
 If itemSelection=items_available+1 Then iType(cyc)=0
 If itemSelection=items_available+2 ;one of each
  rotor=rotor+1
  If rotor>items_available Then rotor=0
  iType(cyc)=rotor
 EndIf
 randy=Rnd(0,1)
 If randy=0 And itemSelection=items_available+3 And iStandard(iType(cyc))=0
  Repeat 
   iType(cyc)=Rnd(0,items_available)
  Until iStandard(iType(cyc))=1
 EndIf
 ;standard list
 If itemSelection=items_available+3
  If cyc=1 Then iType(cyc)=21
  If cyc=2 Then iType(cyc)=1
  If cyc=3 Then iType(cyc)=1
  If cyc=4 Then iType(cyc)=21
  randy=Rnd(0,2)
  If randy=0 And cyc=5 Then iType(cyc)=3
  If cyc=6 Then iType(cyc)=11
  If cyc=7 Then iType(cyc)=11
  If cyc=8 Then iType(cyc)=5
  If cyc=9 Then iType(cyc)=5
  If cyc=10 Then iType(cyc)=10
  If cyc=11 Then iType(cyc)=10
  ;--- backstage
  If cyc=12 Then iType(cyc)=6
  If cyc=13 Then iType(cyc)=4
  If cyc=14 Then iType(cyc)=20
  If cyc=15 Then iType(cyc)=18
  If cyc=16 Then iType(cyc)=7
  If cyc=17 Then iType(cyc)=1;8
  If cyc=18 Then iType(cyc)=2
  If cyc=19 Then iType(cyc)=17
  If cyc=20 Then iType(cyc)=5
  If cyc=21 Then iType(cyc)=16
  If cyc=22 Then iType(cyc)=12
 EndIf
 ;GENERATE
 i(cyc)=LoadAnimMesh(iDir$(iType(cyc))+".3ds")
 LoadAnimSeq i(cyc),iDir$(iType(cyc))+"_debris.3ds"
 If iType(cyc)>0 Then ScaleEntity i(cyc),0.4,0.4,0.4
 ;special texturing
 If iType(cyc)=2 ;armchair
  r=210 : g=200 : b=150
  For count=1 To CountChildren(i(cyc))
   EntityColor GetChild(i(cyc),count),r,g,b
  Next
  EntityColor FindChild(i(cyc),"ChamferBox"),r+10,g+10,b+10
 EndIf
 If iType(cyc)=3 Or iType(cyc)=9 ;ladders
  For count=1 To CountChildren(i(cyc))
   If iType(cyc)=3 Then EntityTexture GetChild(i(cyc),count),tMetal1
   If iType(cyc)=9 Then EntityTexture GetChild(i(cyc),count),tWood
  Next
  EntityColor FindChild(i(cyc),"Top"),120,120,120
  EntityColor FindChild(i(cyc),"Support01"),150,150,150 
  EntityColor FindChild(i(cyc),"Support02"),150,150,150
 EndIf
 If iType(cyc)=13 Then EntityAlpha FindChild(i(cyc),"Glass"),0.3 ;glass pane
 If iType(cyc)=14 ;glass box
  For count=1 To 6
   EntityTexture FindChild(i(cyc),"Face"+count),tGlass
   EntityAlpha FindChild(i(cyc),"Face"+count),0.3
  Next
 EndIf
 If iType(cyc)=15 ;wire box
  For count=1 To 6
   EntityTexture FindChild(i(cyc),"Face"+count),tCage3
  Next
  For count=1 To 12
   If count<10 Then EntityTexture FindChild(i(cyc),"Support0"+count),tMetal2 Else EntityTexture FindChild(i(cyc),"Support"+count),tMetal2
  Next
 EndIf
 If iType(cyc)=16 ;glass cabinet
  EntityTexture FindChild(i(cyc),"Box09"),tGlass
  EntityAlpha FindChild(i(cyc),"Box09"),0.3
  EntityTexture FindChild(i(cyc),"Box10"),tGlass
  EntityAlpha FindChild(i(cyc),"Box10"),0.3
 EndIf
 If iType(cyc)=17 ;metal table
  For count=1 To 2
   EntityTexture FindChild(i(cyc),"Table0"+count),tMetal1
  Next
 EndIf
 If iType(cyc)=18 Then EntityAlpha FindChild(i(cyc),"Bulb"),0.5 ;lamp
 If iType(cyc)=19 ;wooden frame
  For count=1 To 6
   HideEntity FindChild(i(cyc),"Face"+count)
  Next
 EndIf
 ;FIND LOCATION
 iteration=0
 Repeat
  conflict=0 : iA#(cyc)=Rnd(0,360) : randy=Rnd(0,6)
  ;in ring
  If itemLayout=2 Or (itemLayout=1 And randy=3)
   iX#(cyc)=Rnd(wBlockX2#(2),wBlockX1#(3)) : iZ#(cyc)=Rnd(wBlockZ2#(5),wBlockZ1#(4))
   randy=Rnd(0,2)
   If randy=0 And itemLayout=1 Then conflict=1 
  EndIf
  ;outside of ring
  If itemLayout=3 Or (itemLayout=<1 And randy=<2)
   Repeat
    iX#(cyc)=Rnd(-56,203) : iZ#(cyc)=Rnd(-157,139)
    rando=Rnd(0,2)
    If rando=0 And arenaCrowd=0 Then iX#(cyc)=Rnd(wWest#,wEast#) : iZ#(cyc)=Rnd(wSouth#,450)
   Until InConfines(iX#(cyc),iZ#(cyc),5)=0
  EndIf
  ;aisle way
  If itemLayout=4 Then iX#(cyc)=Rnd(49,89) : iZ#(cyc)=Rnd(140,561)
  ;backstage
  If itemLayout=5 Or (itemLayout=<1 And randy=>4) Then iX#(cyc)=Rnd(-154,323) : iZ#(cyc)=Rnd(562,844)
  ;check for blocks
  For v=2 To no_blocks
	If iX#(cyc)<wBlockX2#(v)+5 And iX#(cyc)>wBlockX1#(v)-5 And iZ#(cyc)<wBlockZ2#(v)+5 And iZ#(cyc)>wBlockZ1#(v)-5 Then conflict=1
  Next
  For v=1 To cyc
   If iX#(cyc)<iX#(v)+(iDimX#(iType(v))+5) And iX#(cyc)>iX#(v)-(iDimX#(iType(v))+5) And iZ#(cyc)<iZ#(v)+(iDimZ#(iType(v))+5) And iZ#(cyc)>iZ#(v)-(iDimZ#(iType(v))+5) And cyc<>v Then conflict=1
  Next
  iteration=iteration+1
  If iteration>5000 Then conflict=0
 Until conflict=0
 ;STANDARD LOCATION
 If itemLayout=0
  If cyc=1 Then iX#(cyc)=-25 : iZ#(cyc)=125 : iA#(cyc)=180 ;announce upper left railing
  If cyc=2 Then iX#(cyc)=175 : iZ#(cyc)=124 : iA#(cyc)=180 ;table at upper right railing
  If cyc=3 Then iX#(cyc)=-25 : iZ#(cyc)=-140 : iA#(cyc)=0 ;table at lower left railing
  If cyc=4 Then iX#(cyc)=175 : iZ#(cyc)=-140 : iA#(cyc)=0 ;announce at lower right railing
  If cyc=5 Then iX#(cyc)=69 : iZ#(cyc)=-140 : iA#(cyc)=0 ;ladder at bottom of ring
  If cyc=6 Then iX#(cyc)=-45 : iZ#(cyc)=0 : iA#(cyc)=270 ;camera left of ring
  If cyc=7 Then iX#(cyc)=190 : iZ#(cyc)=0 : iA#(cyc)=90 ;camera right of ring
  If cyc=8 Then iX#(cyc)=175 : iZ#(cyc)=135 : iA#(cyc)=0 ;chair at top right table
  If cyc=9 Then iX#(cyc)=-25 : iZ#(cyc)=-150 : iA#(cyc)=180 ;chair at lower left table
  If cyc=10 Then iX#(cyc)=-47 : iZ#(cyc)=110 : iA#(cyc)=225 ;monitor at top left table
  If cyc=11 Then iX#(cyc)=145 : iZ#(cyc)=-144 : iA#(cyc)=45 ;monitor at lower right table
  ;--backstage
  If cyc=12 Then iX#(cyc)=-12 : iZ#(cyc)=805 : iA#(cyc)=180 ;top left of hall
  If cyc=13 Then iX#(cyc)=120 : iZ#(cyc)=805 : iA#(cyc)=180 ;top right of hall
  If cyc=14 Then iX#(cyc)=69 : iZ#(cyc)=805 : iA#(cyc)=180 ;top centre of hall
  If cyc=15 Then iX#(cyc)=-140 : iZ#(cyc)=805 : iA#(cyc)=180 ;top left of office
  If cyc=16 Then iX#(cyc)=-55 : iZ#(cyc)=805 : iA#(cyc)=180 ;top right of office
  If cyc=17 Then iX#(cyc)=-90 : iZ#(cyc)=685 : iA#(cyc)=270 ;centre of office
  If cyc=18 Then iX#(cyc)=-125 : iZ#(cyc)=685 : iA#(cyc)=270 ;chair in office
  If cyc=19 Then iX#(cyc)=220 : iZ#(cyc)=690 : iA#(cyc)=0 ;centre of locker
  If cyc=20 Then iX#(cyc)=222 : iZ#(cyc)=678 : iA#(cyc)=180 ;chair in locker
  If cyc=21 Then iX#(cyc)=-94 : iZ#(cyc)=805 : iA#(cyc)=0 ;top centre of office
  If cyc=22 Then iX#(cyc)=-20 : iZ#(cyc)=620 : iA#(cyc)=90 ;outside of office
 EndIf
 ;set data
 If InConfines(iX#(cyc),iZ#(cyc),-5) Then iY#(cyc)=wStage# Else iY#(cyc)=wGround#
 iState(cyc)=0 : iCarrier(cyc)=0 : iBurning(cyc)=0
Next
EndIf

;xxxxxxxxx EXPLOSIVES xxxxxxxxxxx
exploder=0
For cyc=1 To no_explodes
 Loading(0)
 SetFont font1 : Color 255,255,255
 Text rX#(400),rY#(510),"Loading pyrotechnics...",1,1
 Flip
 ex(cyc)=LoadAnimMesh("items/explosion.3ds")
 ScaleEntity ex(cyc),0.35,0.35,0.35
 HideEntity ex(cyc)
 exX#(cyc)=0 : exY#(cyc)=-20 : exZ#(cyc)=0 : exA#(cyc)=0
 exOut(cyc)=0 : exTim(cyc)=0
Next
;blood
spurter=0
If optFX=>1
 For cyc=1 To no_parts
  randy=Rnd(1,2)
  part(cyc)=LoadSprite("world/sprites/particle0"+randy+".bmp",4)
  partTim(cyc)=200 : HideEntity part(cyc)
  partX#(cyc)=999 : partY#(cyc)=999 : partZ#(cyc)=999
  SpriteViewMode part(cyc),1
 Next
EndIf
;pools
pooler=0
If optFX=2 And optBlood=1
 For cyc=1 To no_pools
  randy=Rnd(1,3)
  pool(cyc)=LoadSprite("world/sprites/particle0"+randy+".bmp",4)
  HideEntity pool(cyc)
  poolX#(cyc)=999 : poolY#(cyc)=999 : poolZ#(cyc)=999
  SpriteViewMode pool(cyc),2
 Next
EndIf

;FIND & MAKE ROOM FOR MANAGERS
For cyc=1 To no_wrestlers
 pManager(cyc)=charManager(pChar(cyc))
 If game=1 And gamSchedule(slot,GetDate())=>5 Then pManager(cyc)=fedBooker(charFed(pChar(cyc)))
 For count=1 To no_plays
  If pChar(count)=pManager(cyc) Then pManager(cyc)=0
 Next
 If optManagers=1 And no_wrestlers<10 And pManager(cyc)>0 And no_plays<playLim And charInjured(pManager(cyc))=<1
  no_plays=no_plays+1
  pChar(no_plays)=pManager(cyc) : pManaging(no_plays)=cyc
  pControl(no_plays)=0 : pJob(no_plays)=3
 Else
  pManager(cyc)=0
 EndIf
Next
;ASSIGN & MAKE ROOM FOR INTRUDERS
no_inters=optInters-1
If no_inters<0 Then no_inters=0
If optInters=1 And no_wrestlers=2 Then no_inters=1 
If no_wrestlers=>10 And optInters=<2 Then no_inters=0
If no_wrestlers=>10 And optInters>2 Then no_inters=optInters-2
If no_wrestlers=>20 Then no_inters=0
If no_inters>0
 For cyc=1 To no_inters
  If no_plays<playLim And no_plays<fedSize(fed)
   its=0 : no_plays=no_plays+1
   Repeat
    satisfied=1 : randy=Rnd(0,5)
    pChar(no_plays)=fedRoster(fed,Rnd(1,fedSize(fed))) ;local intruder
    If randy=0 Then pChar(no_plays)=Rnd(1,no_chars) ;foreign intruder!
    If randy=1 Or randy=2 ;find a friend or enemy
     For count=1 To no_wrestlers
      If randy=1 And charFriend(pChar(count))>0 Then pChar(no_plays)=charFriend(pChar(count))
      If randy=2 And charEnemy(pChar(count))>0 Then pChar(no_plays)=charEnemy(pChar(count))
     Next
    EndIf
    ;check not already out
    For count=1 To no_plays-1
     If pChar(no_plays)=pChar(count) Then satisfied=0
    Next
    If charInjured(pChar(no_plays))>1 Then satisfied=0
    its=its+1
    If its>1000 Then satisfied=1
   Until satisfied=1
   pControl(no_plays)=0 : pJob(no_plays)=2 : pCostume(no_plays)=2
   randy=Rnd(0,4)
   If randy=0 Then pCostume(no_plays)=3
  EndIf
 Next
EndIf
;set career controls
If no_plays>playLim Then no_plays=playLim
If game=1
 For cyc=1 To no_plays
  If pChar(cyc)=gamChar(slot) Then pControl(cyc)=3 Else pControl(cyc)=0
 Next 
EndIf

;PPPPPPPPPPPPPPPPPP LOAD PLAYERS PPPPPPPPPPPPPPPPPPPPPPPPPPPPPP
For cyc=1 To no_plays
 If pChar(cyc)=0 Then pChar(cyc)=Rnd(1,no_chars)
 ;determine roles
 If cyc=<no_wrestlers Then pJob(cyc)=0 ;wrestlers
 If no_refs>0 And cyc>no_wrestlers And cyc=<no_wrestlers+no_refs Then pJob(cyc)=1 ;ref
 ;determine teams
 If matchTeams>0 
  If cyc=<(no_wrestlers/2) Then pTeam(cyc)=1 Else pTeam(cyc)=2
  If game=1 And gamVariable(slot)=10 ;gang bang!
   If cyc=no_wrestlers Then pTeam(cyc)=2 Else pTeam(cyc)=1
  EndIf
 Else
  If pJob(cyc)=1 Then pTeam(cyc)=0 Else pTeam(cyc)=cyc
 EndIf
 If pJob(cyc)=3 Then pTeam(cyc)=pTeam(pManaging(cyc)) ;assign managers to clients
 If cyc=<no_wrestlers Then tmLegal(pTeam(cyc))=cyc
 ;determine costume
 If pJob(cyc)=0 Then pCostume(cyc)=1
 If pJob(cyc)=3 Or matchOfficial=0 Then pCostume(cyc)=2
 If pJob(cyc)=1 Then pCostume(cyc)=3
 If matchPromo=30 Then pCostume(cyc)=2 ;marriage gear!
 ;loader
 Loading(cyc)
 SetFont font1 : Color 255,255,255
 If pJob(cyc)=0 Then Text rX#(400),rY#(510),"Loading wrestler "+cyc+" of "+no_wrestlers+" ("+charName$(pChar(cyc))+")...",1,1
 If pJob(cyc)=1 Then Text rX#(400),rY#(510),"Loading referee...",1,1
 If pJob(cyc)=>2 Then Text rX#(400),rY#(510),"Loading secondary characters...",1,1
 Flip
 ;models
 p(cyc)=LoadAnimMesh("model/bodies/body"+charModel(pChar(cyc),pCostume(cyc))+".3ds");0
 ProcessSequences(cyc)
 scaler#=charHeight(pChar(cyc))*0.0025
 ScaleEntity p(cyc),0.37+scaler#,0.37+scaler#,0.37+scaler#
 Animate p(cyc),1,Rnd(0.1,0.5),Seq(1),0
 EntityOrder p(cyc),8
 ;texturing
 GetLimbs(cyc)
 For limber=1 To 18
  pLimbIntact(cyc,limber)=1
  pScarred(cyc,limber)=0
 Next
 ApplyCostume(cyc,pChar(cyc),pCostume(cyc))
 GetAccessories(cyc,pChar(cyc),pCostume(cyc)) 
 ;Hollow Man cheat!
 If KeyDown(57)
  PlaySound sShock
  For limber=1 To 18
   If limber<>2 Then EntityAlpha pLimb(cyc,limber),0.1
  Next
 EndIf
 ;weapon handling
 For count=19 To no_weapLimbs
  HideEntity pLimb(cyc,count)
 Next
 EntityAlpha pLimb(cyc,31),0.75
 ;sprite
 pSprite(cyc)=CreateSprite()
 ScaleSprite pSprite(cyc),6,3
 SpriteViewMode pSprite(cyc),2
 EntityFX pSprite(cyc),1
 ;shadow
 If optShadows=1
  pShadow(cyc)=LoadSprite("world/sprites/shadow.bmp",12)
  ScaleSprite pShadow(cyc),9,9
  RotateEntity pShadow(cyc),90,0,0
  SpriteViewMode pShadow(cyc),2
  EntityAlpha pShadow(cyc),0.2
 EndIf
 ;data
 pReady(cyc)=0 : pState(cyc)=0 : pOldState(cyc)=-1
 pAnim(cyc)=0 : pAnimTim(cyc)=0
 ResetExcuses(cyc,0)
 pGrappling(cyc)=0 : pGrappler(cyc)=0
 pCarrying(cyc)=0 : pHolding(cyc)=0 : pPerch(cyc)=0
 pFoc(cyc)=0 : pDT(cyc)=0 : pDazeTim(cyc)=0
 pBloody(cyc)=0 : pInjured(cyc)=0 : pBurning(cyc)=0
 pRunUp(cyc)=0 : pMomentum(cyc)=0 : pElevator#(cyc)=0
 pSpeaking(cyc)=0 : pSpeak(cyc)=0
 ;standard locations
 pX#(cyc)=Rnd(-100,100) : pZ#(cyc)=Rnd(200,300) : pYA#(cyc)=Rnd(0,360)
 pY#(cyc)=wGround#
 If pJob(cyc)=0 Then pX#(cyc)=Rnd(67,71) : pZ#(cyc)=460+(10*(no_wrestlers-cyc)) : pYA#(cyc)=180
 If pJob(cyc)=1 Then pY#(cyc)=wStage# : pX#(cyc)=Rnd(66,74) : pZ#(cyc)=Rnd(-50,50) : pYA#(cyc)=0
 If pJob(cyc)=3 Then pX#(cyc)=pX#(pManaging(cyc))-2 : pZ#(cyc)=pZ#(pManaging(cyc))+4 : pYA#(cyc)=190
 ;interferer locations
 If pJob(cyc)=2 
  If pCostume(cyc)=3 Or matchOfficial=0 Then randy=Rnd(0,6) Else randy=Rnd(0,11)
  If randy=<2 Then pX#(cyc)=Rnd(-25,140) : pZ#(cyc)=Rnd(562,844) : pY#(cyc)=wGround#
  If randy=3 Or randy=4 Then pX#(cyc)=Rnd(-55,-155) : pZ#(cyc)=Rnd(562,844) : pY#(cyc)=wGround#
  If randy=5 Or randy=6 Then pX#(cyc)=Rnd(167,302) : pZ#(cyc)=Rnd(585,805) : pY#(cyc)=wGround#
  If randy=7 Then pX#(cyc)=Rnd(-90,30) : pZ#(cyc)=Rnd(157,175) : pY#(cyc)=wGround#
  If randy=8 Then pX#(cyc)=Rnd(107,240) : pZ#(cyc)=Rnd(157,175) : pY#(cyc)=wGround#
  If randy=9 Then pX#(cyc)=Rnd(-100,-72) : pZ#(cyc)=Rnd(-200,175) : pY#(cyc)=wGround#
  If randy=10 Then pX#(cyc)=Rnd(222,250) : pZ#(cyc)=Rnd(-200,175) : pY#(cyc)=wGround#
  If randy=11 Then pX#(cyc)=Rnd(-100,250) : pZ#(cyc)=Rnd(-200,-176) : pY#(cyc)=wGround#
 EndIf
 ;initial AI
 pAtt(cyc)=0 : pTX#(cyc)=pX#(cyc) : pTZ#(cyc)=pZ#(cyc)
 pRouteX#(cyc)=999 : pRouteZ#(cyc)=999 : pRouteSatisfied(cyc)=20
 pOutTim(cyc)=0 : pCheckPoint(cyc)=0 : pAppeared(cyc)=0
 pRefVerdict(cyc)=0 : pRefVictim(cyc)=0
 pStretched(cyc)=0 : pChecked(cyc)=0 : pTouched(cyc)=0
 pEliminated(cyc)=0 : pFalls(cyc)=0 : tmFalls(pTeam(cyc))=0
 If optDiff=0 Then pIntensity(cyc)=500
 If optDiff=1 Then pIntensity(cyc)=100
 If optDiff=2 Then pIntensity(cyc)=30
 If optDiff=3 Then pIntensity(cyc)=15
 If optDiff=>4 Then pIntensity(cyc)=10
 If game=1 And gamVariable(slot)=3 Then pIntensity(cyc)=750
 If pJob(cyc)=1 Then pIntensity(cyc)=2500 : pReady(cyc)=1
 ;If pJob(cyc)=2 Then pIntensity(cyc)=pIntensity(cyc)*2
 If pJob(cyc)=3 Then pIntensity(cyc)=250
 ;translate attributes
 pName$(cyc)=charName$(pChar(cyc))
 pHeel(cyc)=charHeel(pChar(cyc))
 If optHealth=0 Then maxHealth=50 : divider=4
 If optHealth=1 Then maxHealth=100 : divider=2
 If optHealth=2 Then maxHealth=200 : divider=1
 pHealth(cyc)=maxHealth
 If game=1 Then pHealth(cyc)=charHealth(pChar(cyc))/divider
 If game=1 And charInjured(pChar(cyc))>0 Then pInjured(cyc)=1
 pHP(cyc)=pHealth(cyc)/10
 pHeat(cyc)=40 : pSpecial(cyc)=0
 pPop(cyc)=charPop(pChar(cyc))
 pStr(cyc)=charStr(pChar(cyc))
 pSkl(cyc)=charSkl(pChar(cyc))
 pAgl(cyc)=charAgl(pChar(cyc))
 pDefSpeed#(cyc)=0.013*pAgl(cyc)
 If pDefSpeed#(cyc)<0.3 Then pDefSpeed#(cyc)=0.3 
 pSpeed#(cyc)=pDefSpeed#(cyc)
 pStam(cyc)=charStam(pChar(cyc))
 pTough(cyc)=charTough(pChar(cyc))
 pRep(cyc)=charRep(pChar(cyc))
Next

;IDENTIFY PRIMARY HUMANS/REF
matchPlayer=0 : matchRef=0 : matchMulti=0
For cyc=1 To no_plays
 If pControl(cyc)>0 And matchPlayer=0 Then matchPlayer=cyc
 If pControl(cyc)>0 And matchPlayer>0 And matchPlayer<>cyc Then matchMulti=1
 If pJob(cyc)=1 And matchRef=0 Then matchRef=cyc
 ;make sure human is legal man
 If matchTeams=2 And pControl(cyc)>0 And pJob(cyc)=0 Then tmLegal(pTeam(cyc))=cyc
Next

;FIND PROMO ACTORS
actor(1)=0 : actor(2)=0 : actor(3)=0
For count=1 To 3
 ;ref
 If promoActor(matchPromo,count)=-1 Then actor(count)=matchRef
 ;search for next wrestler
 If promoActor(matchPromo,count)>0
  For cyc=1 To no_plays
   If pTeam(cyc)=promoActor(matchPromo,count) And cyc<>actor(1) And cyc<>actor(2) And cyc<>actor(3)
    actor(count)=cyc : Exit
   EndIf
  Next
  If actor(count)=0 Then actor(count)=promoActor(matchPromo,count)
 EndIf
Next
;reset timers
promoTim=promoDuration(matchPromo)
For count=1 To 10
 promoReact(count)=0
Next
;unlock
promoLocked(matchPromo)=0

;wwwwwwwwwwwwwwwwwwwwwwww WEAPONS wwwwwwwwwwwwwwwwwwwwwwwww
rotor=0 : orig_weaps=no_weaps
;reset weapons
For cyc=1 To no_weaps
 weapType(cyc)=0
Next
;prepare titles for "crown new"
If matchChamps=2 Then weapType(1)=28
If matchChamps=3 Then weapType(1)=29
If matchChamps=4 Then weapType(1)=30 : weapType(2)=30
;no champs in interpromotionals
If game=1 
 If gamSchedule(slot,GetDate())=>3 Then matchChamps=0
EndIf
;MAKE ROOM FOR COMPULSARIES
matchChampsOrig=matchChamps
For cyc=1 To no_plays
 pWeapon(cyc)=0
 If charWeapon(pChar(cyc))>0 And pJob(cyc)<>1 Then pWeapon(cyc)=charWeapon(pChar(cyc))
 ;promo mic
 If matchPromo>0 And fed<>7 And (actor(1)=cyc Or actor(2)=cyc Or actor(3)=cyc) Then pWeapon(cyc)=6
 ;tag titles
 If TitleHolder(pChar(cyc))=3 And pJob(cyc)<>1
  pWeapon(cyc)=30
  If matchTeams>0 And pJob(cyc)=0 And matchChampsOrig=1 And no_wrestlers=>3 And no_wrestlers=<4 Then matchChamps=4
  If matchChamps=4 And game=1 And gamRole(slot)=1 Then matchChamps=0
 EndIf
 ;inter title
 If TitleHolder(pChar(cyc))=2 And pJob(cyc)<>1
  pWeapon(cyc)=29
  If matchTeams=<0 And pJob(cyc)=0 And matchChampsOrig=1 And matchChamps<>2 Then matchChamps=3
 EndIf
 ;world title
 If TitleHolder(pChar(cyc))=1 And pJob(cyc)<>1
  pWeapon(cyc)=28
  If matchTeams=<0 And pJob(cyc)=0 And matchChampsOrig=1 Then matchChamps=2
 EndIf
 ;advertising!
 If game=1 And cyc=1 And gamVariable(slot)=5 Then pWeapon(cyc)=15
 ;apply it
 If pWeapon(cyc)>0
  no_weaps=no_weaps+1
  If no_weaps>weapLim Then no_weaps=weapLim
  weapType(no_weaps)=pWeapon(cyc)
 EndIf
Next
;/////////////// LOADING PROCESS /////////////////////////
If no_weaps>0
For cyc=1 To no_weaps
 Loading(no_plays)
 SetFont font1 : Color 255,255,255
 Text rX#(400),rY#(510),"Loading weapons...",1,1
 Flip
 ;selection
 If weapType(cyc)=0
  If weapSelection=0 Or weapSelection=weaps_available+2 Then weapType(cyc)=Rnd(1,27) Else weapType(cyc)=weapSelection
  If weapSelection=weaps_available+1 ;one of each
   rotor=rotor+1
   If rotor>27 Then rotor=1
   weapType(cyc)=rotor
  EndIf
  randy=Rnd(0,1)
  If randy=0 And weapSelection=weaps_available+2 And weapStandard(weapType(cyc))=0
   Repeat 
    weapType(cyc)=Rnd(1,27)
   Until weapStandard(weapType(cyc))=1
  EndIf
 EndIf
 ;essentials
 If matchPromo>0 And cyc=<3 Then weapType(cyc)=6
 ;generate
 weap(cyc)=LoadAnimMesh(weapDir$(weapType(cyc)))
 ScaleEntity weap(cyc),0.5,0.5,0.5
 For count=1 To CountChildren(weap(cyc))
  EntityTexture GetChild(weap(cyc),count),weapTex(weapType(cyc))
  If weapType(cyc)=15 Or weapType(cyc)=22 Then EntityAlpha GetChild(weap(cyc),count),0.75
 Next
 ;FIND LOCATION
 iteration=0
 Repeat
  conflict=0 : randy=Rnd(0,5) : weapA#(cyc)=Rnd(0,360)
  ;in ring
  If itemLayout=2 Or (itemLayout=1 And randy=2)
   weapX#(cyc)=Rnd(wBlockX2#(2),wBlockX1#(3)) : weapZ#(cyc)=Rnd(wBlockZ2#(5),wBlockZ1#(4))
   ;randy=Rnd(0,3)
   ;If randy=0 And itemLayout=1 Then conflict=1 
  EndIf
  ;outside of ring
  If itemLayout=3 Or (itemLayout=<1 And randy=<1)
   Repeat
    weapX#(cyc)=Rnd(-56,203) : weapZ#(cyc)=Rnd(-157,139)
    rando=Rnd(0,2)
    If rando=0 And arenaCrowd=0 Then weapX#(cyc)=Rnd(wWest#,wEast#) : weapZ#(cyc)=Rnd(wSouth#,450)
   Until InConfines(weapX#(cyc),weapZ#(cyc),5)=0
  EndIf
  ;aisle way
  If itemLayout=4 Or (itemLayout=1 And randy=3) Then weapX#(cyc)=Rnd(49,89) : weapZ#(cyc)=Rnd(140,561)
  ;backstage
  If itemLayout=5 Or (itemLayout=<1 And randy=>4) Then weapX#(cyc)=Rnd(-154,323) : weapZ#(cyc)=Rnd(562,844)
  ;check for blocks
  For v=2 To no_blocks
	If weapX#(cyc)<wBlockX2#(v) And weapX#(cyc)>wBlockX1#(v) And weapZ#(cyc)<wBlockZ2#(v) And weapZ#(cyc)>wBlockZ1#(v) And wBlockY2#(v)>30 Then conflict=1
  Next
  For v=1 To cyc
   If weapX#(cyc)<weapX#(v)+weapDim#(weapType(v)) And weapX#(cyc)>weapX#(v)-weapDim#(weapType(v)) And weapZ#(cyc)<weapZ#(v)+weapDim#(weapType(v)) And weapZ#(cyc)>weapZ#(v)-weapDim#(weapType(v)) And cyc<>v Then conflict=1
  Next
  iteration=iteration+1
  If iteration>1000 Then conflict=0
 Until conflict=0
 ;place "crown new" belts
 If cyc=1 And matchChamps=2 And weapType(cyc)=28 Then weapX#(cyc)=69 : weapZ#(cyc)=-96 : weapA#(cyc)=270
 If cyc=1 And matchChamps=3 And weapType(cyc)=29 Then weapX#(cyc)=69 : weapZ#(cyc)=-96 : weapA#(cyc)=270
 If cyc=<2 And matchChamps=4 And weapType(cyc)=30 Then weapX#(cyc)=69 : weapZ#(cyc)=-96 : weapA#(cyc)=270
 ;set data
 If InConfines(weapX#(cyc),weapZ#(cyc),-5) Then weapY#(cyc)=wStage# Else weapY#(cyc)=wGround#
 weapCarrier(cyc)=0 : weapAnim(cyc)=0 : weapBurning(cyc)=0 : weapBurnt(cyc)=0
 For count=1 To no_plays
  weapHit(cyc,count)=0
 Next
Next
EndIf

;GIVE WEAPONS TO PLAYERS AS STANDARD
For cyc=1 To no_plays
 For count=1 To no_weaps
  If weapType(count)=pWeapon(cyc) And pHolding(cyc)=0 And weapCarrier(count)=0 Then AttainWeapon(cyc,count)
 Next
Next

;INIT BOUT
If matchChamps>1 Then matchTim=200 Else matchTim=150
matchEnter=no_wrestlers+1
matchMins=0 : matchSecs=0 : matchLastMin=0
matchBlasted=0 : matchState=0 : matchWinner=0
matchInvader=0 : matchQuit=0
entHardcore=0
paused=0 : marScript$=""
;unsanctioned brawl!
If matchOfficial=0
 locator=Rnd(0,3)
 For cyc=1 To no_plays
  If pJob(cyc)<>2
   If locator=<1 Then pX#(cyc)=Rnd(-5,120)
   If locator=2 Then pX#(cyc)=Rnd(-135,-75)
   If locator=3 Then pX#(cyc)=Rnd(187,282)
   pZ#(cyc)=Rnd(650,750) : pY#(cyc)=wGround# : pYA#(cyc)=Rnd(0,360)
   pOldX#(cyc)=pX#(cyc) : pOldZ#(cyc)=pZ#(cyc) : pOutTim(cyc)=999
   pReady(cyc)=1 : pAppeared(cyc)=1 : pCheckPoint(cyc)=2
   If cyc=1 Then pFoc(cyc)=2 Else pFoc(cyc)=1
  EndIf
 Next
 matchState=1 : matchTim=75 : matchEnter=0
 camX#=pX#(1)-50 : camZ#=pZ#(1)-70 : camY#=10 : camType=10
EndIf
;original champs
oldChampWorld=fedChampWorld(fed) : oldChampInter=fedChampInter(fed)
oldChampTag1=fedChampTag1(fed) : oldChampTag2=fedChampTag2(fed)
;increment career experience
If game=1 And gamResult(slot,GetDate())=-2
 gamMatches(slot)=gamMatches(slot)+1
 If fed=<6 Then gamExperience(slot,fed)=1
EndIf
;final loader
Loading(no_plays)
SetFont font1 : Color 255,255,255
Text rX#(400),rY#(510),"Preparing to play...",1,1
Flip

;FPS
If optSpeed=0 Then period=1000/20
If optSpeed=1 Then period=1000/FPS
If optSpeed=2 Then period=1000/35
If optSpeed=3 Then period=1000/40
If optSpeed=4 Then period=1000/60  
time=MilliSecs()-period
UpdateWorld
RenderWorld 1
Flip
;MAIN LOOP
StopChannel chSong
keytim=0 : go=0 : gotim=0
While go=0

	Cls
	Repeat
		elapsed=MilliSecs()-time
		If KeyDown(56) And KeyDown(45) Then Exit 
	Until elapsed

	;how many 'frames' have elapsed	
	ticks=elapsed/period
	
	;fractional remainder
	tween#=Float(elapsed Mod period)/Float(period)
	
For k=1 To ticks
	time=time+period
	;If k=ticks Then CaptureWorld
	
	;timers
	keytim=keytim-1
	If keytim<1 Then keytim=0
	camtim=camtim-1
	If camtim<1 Then camtim=0
    
    ;PORTAL
    gotim=gotim+1
	If gotim>20
	 If KeyDown(keyProceed) Or KeyDown(keyEscape) 
	  ;skip intro
	  If matchState=0 And keytim=0 Then matchTim=0 : keytim=10
	  ;skip entrances
	  If matchState=1 And keytim=0 And matchOfficial=1
	   keytim=20 : pOutTim(matchEnter)=999 : matchTim=10
	   If InConfines(pX#(matchEnter),pZ#(matchEnter),0)=0;pAppeared(matchEnter)=0
	    For count=1 To no_plays
	     If pTeam(count)=pTeam(matchEnter) And pJob(count)<>2
	      pY#(count)=wStage#
	      If matchTeams=<0 Then pX#(count)=Rnd(wBlockX2#(2),wBlockX1#(3)) : pZ#(count)=Rnd(wBlockZ2#(5),wBlockZ1#(4))
	      If matchTeams>0 And pTeam(count)=1 Then pX#(count)=Rnd(wBlockX2#(2),60) : pZ#(count)=Rnd(wBlockZ2#(5),wBlockZ1#(4))
	      If matchTeams>0 And pTeam(count)=2 Then pX#(count)=Rnd(80,wBlockX1#(3)) : pZ#(count)=Rnd(wBlockZ2#(5),wBlockZ1#(4))
	      PositionEntity p(count),pX#(count),pY#(count),pZ#(count)
	      pOldX#(count)=pX#(count) : pOldZ#(count)=pZ#(count)
	      pOutTim(count)=999
	     EndIf
	    Next
	   EndIf
	   camTX#=pX#(matchEnter) : camTZ#=pZ#(matchEnter)-50 : camTY#=60
	   ZoomCamera()
	  EndIf
	  ;skip prmos
	  If matchState=2 And keytim=0 Then PlaySound sMenuSelect : promoTim=promoTim-200 : keytim=10
	  ;end match
	  If KeyDown(keyEscape) And matchState=3 And keytim=0
	   keytim=10 : matchState=4 : PlaySound sBell : Pop(0,3,1) : Pop(0,9,1)
	   If pEliminated(matchPlayer)=0 Then matchQuit=1
	  EndIf
	  ;leave match
	  If matchState=4 And keytim=0 Then go=1
	 EndIf
	EndIf
	
	;pppppppppppppppppp PAUSE pppppppppppppppppppppppppppppppppppppppppppp
    If KeyDown(25) And keytim=0 And gotim>20
     keytim=15 : PlaySound sMenuGo
     If paused=1 Then paused=0 Else paused=1
    EndIf
    ;pause loop
	If paused=0
	
	;//////////////// MATCH SCHEDULE ///////////////////////
	matchTim=matchTim-1
	If matchTim<1 Then matchTim=0
	If matchState=2 Then promoTim=promoTim-1
	If promoTim<1 Then promoTim=0
	;clock
	If matchstate=3
	 nTime=MilliSecs()
	 If optSpeed=0 Then matchSecs=(nTime-sTime)/1750 
     If optSpeed=1 Then matchSecs=(nTime-sTime)/1150 
	 If optSpeed=2 Then matchSecs=(nTime-sTime)/900
	 If optSpeed=3 Then matchSecs=(nTime-sTime)/650 
	 If optSpeed=4 Then matchSecs=(nTime-sTime)/300 
	 If matchSecs>59
	  matchMins=matchMins+1
	  sTime=nTime
	 EndIf
	EndIf
	;warnings
	If matchTimeLim>5 And matchMins=matchTimeLim-5 And matchSecs=<1 Then Marque(0,11,5)
	If matchTimeLim>1 And matchMins=matchTimeLim-1 And matchSecs=<1 Then Marque(0,12,4)
	If matchBlastTim>0 And matchMins=matchBlastTim-1 And matchSecs=<1 Then Marque(0,10,3)
	;trigger entrances
	If matchTim=0 And matchState=0 Then matchState=1 : matchEnter=matchEnter-1
	;trigger promo
	If matchEnter=0 And matchState=1 And matchTim=0
	 matchState=2
	EndIf
	;START BOUT
	If matchState=2 And matchTim=0 And promoTim=0
	 Pop(0,7,0) : PlaySound sBell 
	 matchState=3 : camType=8 : sTime=MilliSecs()
	 For cyc=1 To no_plays
	  If pControl(cyc)=0 Then GetNewFoc(cyc)
	  If pJob(cyc)=0 Then pAtt(cyc)=2
	  If pJob(cyc)=1 Then pAtt(cyc)=4 : pSatisfied(cyc)=30
	  If pJob(cyc)=3 Then pAtt(cyc)=1
	  pRouteX#(cyc)=999 : pRouteZ#(cyc)=999 : pRouteSatisfied(cyc)=30
	 Next
	 If matchPlayer>0 Then camFoc=matchPlayer Else camFoc=1
	 If matchMulti=1 Or matchPlayer=0 Then camType=no_cams
	 CauseChaos(200)
	 ;steroid heart attack!
	 If game=1 And pChar(1)=gamChar(slot) And gamVariable(slot)=2
	  randy=Rnd(0,18)
	  If randy=0 Then pInjured(1)=1 : pHealth(1)=pHealth(1)/2 : pHP(1)=0 : PlaySound sPain(4) : Marque(1,20,6)
	  If randy=1 Then pInjured(1)=2 : pHealth(1)=0 : pHP(1)=0 : PlaySound sPain(5) : Marque(1,21,6)
	 EndIf
	EndIf
	;INTERFERENCES
	If matchState=>3
	 randy=Rnd(0,10000) : needed=0
	 For cyc=1 To no_plays
	  If (pHealth(cyc)<maxHealth/2 Or pInjured(cyc)=1) And pJob(cyc)=0 Then needed=cyc
	  If needed=cyc And matchPlayer=cyc And optDiff=5 Then needed=0
	  If randy=cyc And pJob(cyc)=2 And pOutTim(cyc)=0 And AttackViable(cyc)=1 And needed>0 And matchMins>1
	   pOutTim(cyc)=1 : pReady(cyc)=1 : pAtt(cyc)=2 : pHeat(cyc)=90
	   pTeam(cyc)=Rnd(-2,2)
	   If pTeam(cyc)<0 Then pTeam(cyc)=pTeam(needed)
	   For count=1 To no_wrestlers ;find friends/enemies
        If pChar(cyc)=charFriend(pChar(count)) Then pTeam(cyc)=pTeam(count)
        If pChar(cyc)=charEnemy(pChar(count)) And pTeam(cyc)=pTeam(count) Then pTeam(cyc)=0
       Next
	   GetNewFoc(cyc)
	   If pCostume(cyc)=3 Then pJob(cyc)=1 : pTeam(cyc)=0 : pIntensity(cyc)=1500 ;referee interference!
	   If pCostume(cyc)=<2 And matchRules=0 And matchType<>5 And (matchChamps=2 Or matchChamps=3) 
	    pJob(cyc)=0 : pTeam(cyc)=cyc ;hardcore contender
	   EndIf
	   If camZ#>500 Then camTemper=80 : camTempFoc=cyc : camOldFoc=camFoc : pAppeared(cyc)=1 : pCheckpoint(cyc)=2
	  EndIf 
	 Next
	EndIf
	;RUMBLE PARTICIPANTS
	If matchMins<>matchLastMin And matchTeams=-1 And matchState=3
	 matchLastMin=matchMins : matchEnter=no_wrestlers
	 Repeat  
      matchEnter=matchEnter-1
      If KeyDown(207) Then Exit
     Until matchEnter=<0 Or pOutTim(matchEnter)=0
     If matchEnter>0
      PlaySound sBuzzer : Pop(0,9,1) ;: Marque(matchEnter,4,2)
	  If ChannelPlaying(chTheme) Then StopChannel chTheme : arenaLighting=0
	  ;human control?
	  For count=1 To no_wrestlers
	   If game=0 And pEliminated(count)=1 And pControl(count)>0 Then pControl(matchEnter)=pControl(count) : pControl(count)=0 : camFoc=count
	  Next
     EndIf
	EndIf
	;CONTENT ANALYSIS
	randy=Rnd(0,300)
	If randy=0 Then entHardcore=entHardcore-1
	If entHardcore<0 Then entHardcore=0
	;calculate average
	workers=no_wrestlers
	If matchTeams=2 Then workers=2
	entHardTotal=entHardcore/workers
	
	;CROWD FX
	If arenaCrowd=0 Then crowdVolMin#=0 : crowdVolMax#=0.05
	If arenaCrowd=1 Then crowdVolMin#=0.2 : crowdVolMax#=0.6
	If arenaCrowd=>2 Then crowdVolMin#=0.5 : crowdVolMax#=1.2
	randy=Rnd(0,400) ;volume
	If randy=0 Then crowdVolT#=Rnd(crowdVolMin#,crowdVolMax#)
	If crowdVol#>crowdVolT# Then crowdVol#=crowdVol#-0.0015
	If crowdVol#<crowdVolT# Then crowdVol#=crowdVol#+0.0015
	If crowdVol#<crowdVolMin# Then crowdVol#=crowdVolMin# 
	If crowdVol#>crowdVolMax# Then crowdVol#=crowdVolMax# 
	ChannelVolume chCrowd,crowdVol#
	randy=Rnd(0,300) ;pitch
	If randy=0 Then crowdPitchT#=Rnd(6500,9000)
	If crowdPitch#>crowdPitchT# Then crowdPitch#=crowdPitch#-0.5
	If crowdPitch#<crowdPitchT# Then crowdPitch#=crowdPitch#+0.5
	ChannelPitch chCrowd,crowdPitch#
	;lost it?
	If ChannelPlaying(chCrowd)=0 And arenaCrowd>0
	 LoopSound sCrowd(1)
     chCrowd=PlaySound(sCrowd(1))
	EndIf
	;random chants
	If matchState<>2
	 randy=Rnd(0,10000)
	 If randy=0 Then Pop(0,12,0)
	 voller#=Rnd(0.0,0.4)
	 If randy=1 Then Pop(0,13,voller#)
	 If randy=2 Then Pop(0,14,voller#)
	EndIf
	
	;FIDDLES
    ;toggle health displays
    If KeyDown(62) And keytim=0
     keytim=15 : PlaySound sMenuSelect
     If optMeters=1 Then optMeters=0 Else optMeters=1
    EndIf
    ;decrease health cheat!
    If KeyDown(29) And KeyDown(207) And keytim=0
     PlaySound sPain(4) : keytim=10
     For count=1 To no_wrestlers
      If pHealth(count)>0 Then pHealth(count)=pHealth(count)/2
     Next
    EndIf
    ;random explosion
    If KeyDown(15) And keytim=0
     keytim=5
     x#=Rnd(-56,203) : z#=Rnd(-157,139)
     If InConfines(x#,z#,-5) Then y#=wStage# Else y#=wGround#
     Explode(x#,y#,z#,Rnd(0,360),1)
    EndIf
    ;remove sprite crowd
    If KeyDown(56) And KeyDown(46) And keytim=0 
     keytim=10 : PlaySound sCrowd(6)
     For count=1 To 21
      If count<10 Then affix$="Crowder0" Else affix$="Crowder"
      HideEntity FindChild(arena,affix$+""+count)
     Next
    EndIf
    ;game speed
    If KeyDown(63) And keytim=0 Then optSpeed=0 : period=1000/20 : PlaySound sMicImpact : keytim=10
    If KeyDown(64) And keytim=0 Then optSpeed=1 : period=1000/FPS : PlaySound sMicImpact : keytim=10
    If KeyDown(65) And keytim=0 Then optSpeed=2 : period=1000/35 : PlaySound sMicImpact : keytim=10
    If KeyDown(66) And keytim=0 Then optSpeed=3 : period=1000/40 : PlaySound sMicImpact : keytim=10
    If KeyDown(67) And keytim=0 Then optSpeed=4 : period=1000/60 : PlaySound sMicImpact : keytim=10    
	
	;store old positions
	camOldX#=camX# : camOldZ#=camZ#
	For cyc=1 To no_plays
	 pOldX#(cyc)=pX#(cyc) : pOldZ#(cyc)=pZ#(cyc) : pOldY#(cyc)=pY#(cyc)
	 pOldProjX#(cyc)=pProjX#(cyc) : pOldProjZ#(cyc)=pProjZ#(cyc)
	Next
	
	;Control Cycle cccccccccccccccccccccccccccccccccccccccccccccccccccc
	For cyc=1 To no_plays
	
	 ;checks
	 pFocTim(cyc)=pFocTim(cyc)-1
	 If pFocTim(cyc)<0 Then pFocTim(cyc)=0
	 pFriction(cyc)=pFriction(cyc)-1
	 If pFriction(cyc)<0 Then pFriction(cyc)=0
	 ;running issues
	 If pState(cyc)=2 Then pRunUp(cyc)=pRunUp(cyc)+1 Else pRunUp(cyc)=pRunUp(cyc)-2
	 If pRunUp(cyc)<0 Then pRunUp(cyc)=0
	 If pRunUp(cyc)>10 Then pRunUp(cyc)=10
	 If pStepTim(cyc)>20
	  pStepTim(cyc)=0
	  If pAnim(cyc)=66 Then ProduceSound(sImpact1,22050,0.5)
	  If pY#(cyc)=wGround# 
	   ProduceSound(sStep2,8000,1) 
	  Else 
	   ProduceSound(sStep1,8000,1)
	  EndIf
	 EndIf
	 cRunTim(cyc)=cRunTim(cyc)-1
     If cRunTim(cyc)<0 Then cRunTim(cyc)=0
     pMomentum(cyc)=pMomentum(cyc)-1
     If pMomentum(cyc)<0 Then pMomentum(cyc)=0
	 ;statue check
	 If matchState=>3 And pReady(cyc)=0 And StatueViable(cyc)=1 And pOutTim(cyc)>0
	  pStatue(cyc)=pStatue(cyc)+1
	 EndIf
	 If pStatue(cyc)>1000 Then Revert(cyc) : pReady(cyc)=1 : pStatue(cyc)=0
	 ;chaos timer
	 If FindPolice()=0 Then pChaosTim(cyc)=100
	 If matchTeams=2 And InConfines(pX#(tmLegal(1)),pZ#(tmLegal(1)),0)=0 And InConfines(pX#(tmLegal(2)),pZ#(tmLegal(2)),0)=0 And pJob(cyc)=0 And pEliminated(cyc)=0
	  pChaosTim(cyc)=100 ;chaos if both leading men are outside
	 EndIf
	 pChaosTim(cyc)=pChaosTim(cyc)-1
	 If pChaosTim(cyc)<0 Then pChaosTim(cyc)=0
	 
	 ;////////////////////////// INPUT ///////////////////////////////////
	 cUp(cyc)=0 : cDown(cyc)=0 : cLeft(cyc)=0 : cRight(cyc)=0 
	 cRun(cyc)=0 : cPick(cyc)=0 : cSwitch(cyc)=0
	 cAttack(cyc)=0 : cGrab(cyc)=0 : cTaunt(cyc)=0 
	 If matchState=>1
	  ;MANUAL CONTROLS
	  If pControl(cyc)=1 Or pControl(cyc)=3
	   If KeyDown(200) Then cUp(cyc)=1
	   If KeyDown(208) Then cDown(cyc)=1
	   If KeyDown(203) Then cLeft(cyc)=1 
       If KeyDown(205) Then cRight(cyc)=1 
       If KeyDown(keyRun) Then cRunTim(cyc)=5
       If KeyDown(keyPick) Then cPick(cyc)=1
       If KeyDown(keySwitch) Then cSwitch(cyc)=1 
       If KeyDown(keyAttack) Then cAttack(cyc)=1
       If KeyDown(keyGrab) Then cGrab(cyc)=1
       If KeyDown(keyTaunt) Then cTaunt(cyc)=1
       If cRunTim(cyc)>0 Or pMomentum(cyc)>0 Then cRun(cyc)=1
      EndIf
      If pControl(cyc)=2 Or pControl(cyc)=3
	   If JoyYDir()=-1 Then cUp(cyc)=1
	   If JoyYDir()=1 Then cDown(cyc)=1
	   If JoyXDir()=-1 Then cLeft(cyc)=1
       If JoyXDir()=1 Then cRight(cyc)=1
       If JoyDown(buttRun) Then cRunTim(cyc)=5
       If JoyDown(buttPick) Then cPick(cyc)=1
       If JoyDown(buttSwitch) Then cSwitch(cyc)=1
       If JoyDown(buttAttack) Then cAttack(cyc)=1
       If JoyDown(buttGrab) Then cGrab(cyc)=1
       If JoyDown(buttTaunt) Then cTaunt(cyc)=1
       If cRunTim(cyc)>0 Or pMomentum(cyc)>0 Then cRun(cyc)=1
      EndIf
      ;forced entry
      If pControl(cyc)>0 And (matchEnter=cyc Or pOutTim(cyc)=1) And pAppeared(cyc)=0
       cUp(cyc)=0 : cLeft(cyc)=0 : cRight(cyc)=0 : cDown(cyc)=1 : cRunTim(cyc)=5
      EndIf
      ;ARTIFICIAL INTELLIGENCE
      If pControl(cyc)=0 
       AI(cyc)
       If matchState=2 Or (matchOfficial=0 And matchState=1)
        cUp(cyc)=0 : cLeft(cyc)=0 : cRight(cyc)=0 : cDown(cyc)=0 
        cAttack(cyc)=0 : cGrab(cyc)=0 : cRunTim(cyc)=0 : cRun(cyc)=0
       EndIf
      EndIf
     EndIf
    
     ;---------------- ENTRANCES
     ;increase outtim
     If (InConfines(pX#(cyc),pZ#(cyc),0) And pAnim(cyc)<>61) Or pEliminated(cyc)=1
      pOutTim(cyc)=pOutTim(cyc)+1
     EndIf
     ;ENTER
     If matchEnter=cyc And cyc=<no_wrestlers And matchTim=0 ;And matchState=1
      ;initiate
      If pOutTim(cyc)=0
       pReady(cyc)=1 : pOutTim(cyc)=1 : pCheckPoint(cyc)=0 : pFoc(cyc)=0
       If matchState<3 Then camFoc=cyc : arenaLighting=charLight(pChar(cyc)) Else arenaLighting=0
       If pControl(cyc)>0 Or matchState=3 Then camType=8 Else camType=1
       PlayTheme(pChar(cyc))
       ;activate team-mates too
       For count=1 To no_plays
        If pTeam(count)=pTeam(cyc) And pJob(count)<>1 And pJob(count)<>2
         pReady(count)=1 : pOutTim(count)=1 : pFoc(count)=0
         If pControl(count)>0 Then camFoc=count : camType=8
        EndIf
       Next
      EndIf
      ;satisfied?
      If pOutTim(cyc)=>100 And ChannelPlaying(chTheme)=1
       If chThemeVol#>0 Then chThemeVol#=chThemeVol#-0.01
       ChannelVolume chTheme,chThemeVol#
       If chThemeVol#=<0 Or pOutTim(cyc)>200 Then StopChannel chTheme
       If chThemeVol#=<0.3 Or pOutTim(cyc)>190 Then arenaLighting=0
      EndIf
      ;next guy
      If pOutTim(cyc)>210 
       Repeat  
        matchEnter=matchEnter-1
        If KeyDown(207) Then Exit
       Until matchEnter=<0 Or pOutTim(matchEnter)=0
       If matchTeams=-1 And cyc=<no_wrestlers-1 Then matchEnter=0 ;stop at first 2 in Rumbles
      EndIf
     EndIf
     ;appear through curtain
     If pZ#(cyc)<445 And pAppeared(cyc)=0 And pJob(cyc)<>1 And pOutTim(cyc)=1
      pAppeared(cyc)=1 : Pop(cyc,2,1) : crowdVolT#=Float(pPop(cyc))/90 : cTaunt(cyc)=1
      If pJob(cyc)=2 Or (pJob(cyc)=0 And matchState=3) Then camTemper=75 : camTempFoc=cyc : camOldFoc=camFoc
     EndIf
     ;entrance journey
     If pOutTim(cyc)=1 And InConfines(pX#(cyc),pZ#(cyc),0)=0
      pAtt(cyc)=0 : pAttRange(cyc)=5
      If pCheckPoint(cyc)=0 Then pTX#(cyc)=69 : pTZ#(cyc)=138 : pCheckPoint(cyc)=1
      If pCheckPoint(cyc)=1 And pZ#(cyc)=<145
       pCheckPoint(cyc)=2
       pTX#(cyc)=Rnd(wBlockX2#(2)+10,wBlockX1#(3)-10) : pTZ#(cyc)=Rnd(wBlockZ2#(5)+10,wBlockZ1#(4)-10)
       If matchTeams>0 And pTeam(cyc)=1 Then pTX#(cyc)=Rnd(wBlockX2#(2)+10,60)
       If matchTeams>0 And pTeam(cyc)=2 Then pTX#(cyc)=Rnd(80,wBlockX1#(3)-10)
      EndIf
      If pJob(cyc)=3 Then pAtt(cyc)=3 : pFoc(cyc)=pManaging(cyc)
     EndIf
     ;exhaust interferers
     If pJob(cyc)=2 And pOutTim(cyc)>1000 Then pJob(cyc)=3

     ;MAKE BYSTANDERS LOOK AT ACTION
     If pJob(cyc)=2 And pFoc(cyc)>0 And pOutTim(cyc)=0 And AttackViable(cyc)=1
      PointEntity p(cyc),p(pFoc(cyc))
      pYA#(cyc)=EntityYaw(p(cyc))
     EndIf

     ;--------------- FOCUS SWITCH
	 If cSwitch(cyc)=1 And keytim=0 And (pReady(cyc)=1 Or pAnim(cyc)=63)
	   keytim=10 : PlaySound sMenuSelect : oldfoc=pFoc(cyc)
	   If pFocTim(cyc)=0
	    For v=1 To no_plays
	     If InVicinity(cyc,v,25)=1 And cyc<>v And v<>oldfoc And pTeam(cyc)<>pTeam(v) Then pFoc(cyc)=v
	    Next
	    If pFoc(cyc)=oldfoc Then pFoc(cyc)=0
	   EndIf
	   If pFocTim(cyc)>0 Or pFoc(cyc)=oldfoc
	    iterations=0
	    Repeat
	     satisfied=1
	     pFoc(cyc)=pFoc(cyc)+1
	     If pFoc(cyc)>no_plays Then pFoc(cyc)=0
	     If pFoc(cyc)>0 And pOutTim(pFoc(cyc))=0 And pJob(pFoc(cyc))=0 Then satisfied=0
	     If pFoc(cyc)=cyc Or pTeam(pFoc(cyc))=pTeam(cyc) Then satisfied=0
	     iterations=iterations+1
	     If iterations>1000 Then satisfied=1
	     If KeyDown(207) Then Exit
	    Until satisfied=1
	   EndIf
	   pFocTim(cyc)=25
	 EndIf
	
	 ;////////////////////// READY LOOP ////////////////////////////////
	 If pReady(cyc)=1
	  pStatue(cyc)=0 : pOldAnim(cyc)=0 : pState(cyc)=0
	  If pHealth(cyc)=<optTired Or pInjured(cyc)>0 Then pState(cyc)=4
	  If pDazeTim(cyc)>0 Then pState(cyc)=6
	  If pSpecial(cyc)>0 Then pState(cyc)=0
	  ;trigger interference
	  If pJob(cyc)=2 And pOutTim(cyc)=0 
	   pOutTim(cyc)=1 : Pop(cyc,Rnd(4,9),0)
	   pAppeared(cyc)=1 : pCheckPoint(cyc)=2
	  EndIf
	  ;promo speech
	  If matchState=2 And matchPromo>0 And pSpeaking(cyc)=1 
	   If weapType(pHolding(cyc))=6 Then pState(cyc)=32 Else pState(cyc)=33
	  EndIf
	  ;MOVEMENT TRANSLATION
	  If cLeft(cyc)=1 
	    If cRun(cyc)=0 Or pInjured(cyc)>0 Then pX#(cyc)=pX#(cyc)-pSpeed#(cyc)
	    If cRun(cyc)=1 And pInjured(cyc)=0 Then pX#(cyc)=pX#(cyc)-(pSpeed#(cyc)+0.8)
        pTA#(cyc)=90
	  EndIf
	  If cRight(cyc)=1 
	    If cRun(cyc)=0 Or pInjured(cyc)>0 Then pX#(cyc)=pX#(cyc)+pSpeed#(cyc)
	    If cRun(cyc)=1 And pInjured(cyc)=0 Then pX#(cyc)=pX#(cyc)+(pSpeed#(cyc)+0.8)
	    If pYA#(cyc)<90 Then pTA#(cyc)=-90 Else pTA#(cyc)=270
	    If pYA#(cyc)=-90 And pTA#(cyc)=-90 Then pYA#(cyc)=270 : pTA#(cyc)=270
	  EndIf
	  If cUp(cyc)=1 
	    If cRun(cyc)=0 Or pInjured(cyc)>0 Then pZ#(cyc)=pZ#(cyc)+pSpeed#(cyc)
	    If cRun(cyc)=1 And pInjured(cyc)=0 Then pZ#(cyc)=pZ#(cyc)+(pSpeed#(cyc)+0.8)
	    If pYA#(cyc)>180 Then pTA#(cyc)=360 Else pTA#(cyc)=0
	    If pYA#(cyc)=360 And pTA#(cyc)=360 Then pYA#(cyc)=0 : pTA#(cyc)=0
	  EndIf
	  If cDown(cyc)=1
	    If cRun(cyc)=0 Or pInjured(cyc)>0 Then pZ#(cyc)=pZ#(cyc)-pSpeed#(cyc)
	    If cRun(cyc)=1 And pInjured(cyc)=0 Then pZ#(cyc)=pZ#(cyc)-(pSpeed#(cyc)+0.8)
	    pTA#(cyc)=180
	  EndIf 
	  If cLeft(cyc)=1 And cUp(cyc)=1 Then pTA#(cyc)=45
	  If cLeft(cyc)=1 And cDown(cyc)=1 Then pTA#(cyc)=135
	  If cRight(cyc)=1 And cUp(cyc)=1 Then pTA#(cyc)=315
	  If cRight(cyc)=1 And cDown(cyc)=1 Then pTA#(cyc)=225
	  ;movement states
	  If DirPressed(cyc)=1
	   If cRun(cyc)=1
	    pState(cyc)=2 
	   Else 
	    If pHealth(cyc)=<optTired And pSpecial(cyc)=0 Then pState(cyc)=5 Else pState(cyc)=1
	   EndIf
	   If pInjured(cyc)>0 And pSpecial(cyc)=0 Then pState(cyc)=5
	   If pDazeTim(cyc)>0 Then pState(cyc)=7
	  EndIf
	  ;direct running
	  If (DirPressed(cyc)=0 And cRun(cyc)=1 And pDazeTim(cyc)=0) Or pMomentum(cyc)>0
	   If pInjured(cyc)=0 Then MoveEntity p(cyc),0,0,(pSpeed#(cyc)+0.8) Else MoveEntity p(cyc),0,0,pSpeed#(cyc)
       pX#(cyc)=EntityX(p(cyc)) : pZ#(cyc)=EntityZ(p(cyc)) 
	   pStepTim(cyc)=pStepTim(cyc)+2 : pState(cyc)=2
	  EndIf
	  ;manual facing
	  If DirPressed(cyc)=1
	   pStepTim(cyc)=pStepTim(cyc)+2
	   If (cRun(cyc)=1 Or pFoc(cyc)=0 Or pDazeTim(cyc)>0) And pMomentum(cyc)=0
	    If pYA#(cyc)<>pTA#(cyc) Then pYA#(cyc)=pYA#(cyc)+BestRoute#(pYA#(cyc),pTA#(cyc),9)
	    pYA#(cyc)=CleanAngle#(pYA#(cyc))
	    If pYA#(cyc)>360 Then pYA#(cyc)=0
	    If pYA#(cyc)<0 Then pYA#(cyc)=360
	    If pYA#(cyc)>pTA#(cyc)-18 And pYA#(cyc)<pTA#(cyc)+18 Then pYA#(cyc)=pTA#(cyc)
	   EndIf
	  EndIf
	  ;check for rope bouncing
	  If pState(cyc)=2 And pY#(cyc)=wStage# Then RopeBounce(cyc,0)
	  ;DAZE PROTECTED ROUTINES
	  If pDazeTim(cyc)=0
	   ;AUTO FACING
	   If cRun(cyc)=0 And pFoc(cyc)>0 And pMomentum(cyc)=0
	    PositionEntity dummy,CurrX#(pFoc(cyc)),CurrY#(pFoc(cyc)),CurrZ#(pFoc(cyc))
	    PointEntity p(cyc),dummy : pTA#(cyc)=CleanAngle#(EntityYaw(p(cyc)))
	    If pYA#(cyc)<>pTA#(cyc)
	     pYA#(cyc)=pYA#(cyc)+BestRoute#(pYA#(cyc),pTA#(cyc),10)
	     If DirPressed(cyc)=0 And (pYA#(cyc)<pTA#(cyc)-12 Or pYA#(cyc)>pTA#(cyc)+12) Then pState(cyc)=3
	    EndIf
	    If pYA#(cyc)>360 Then pYA#(cyc)=0
	    If pYA#(cyc)<0 Then pYA#(cyc)=360
	    If pYA#(cyc)>pTA#(cyc)-12 And pYA#(cyc)<pTA#(cyc)+12 Then pYA#(cyc)=pTA#(cyc)
	    ;CPU cheat turning 
	    If pControl(cyc)=0 And pAtt(cyc)=2 And optDiff=>3 And matchState=>3 Then pYA#(cyc)=pTA#(cyc) ;CPU cheat!
	   EndIf
	   ;CLIMBING
	   Climbing(cyc)
	   ;declaw
	   declaw=0
	   If InConfines(pX#(cyc),pZ#(cyc),0)
	    If matchState=3 And matchTeams=2 And pChaosTim(cyc)=0 And cyc<>tmLegal(pTeam(cyc)) Then declaw=1
	    If matchState=3 And pChaosTim(cyc)=0 And pJob(cyc)=3 Then declaw=1
	   EndIf
	   If matchState=2 Then declaw=1
	   ;ATTACKS
	   If cAttack(cyc)=1 And cGrab(cyc)=0 And declaw=0
	    randy=Rnd(0,2) : puncher=0
	    If pControl(cyc)>0 And DirPressed(cyc)=1 Then puncher=1
	    If pControl(cyc)=0 And randy>0 Then puncher=1
	    If NearGrounded(cyc,4)=0 And puncher=1 Then pOldAnim(cyc)=0 : pAnim(cyc)=10 : pAnimTim(cyc)=0 ;punch
	    If NearGrounded(cyc,4)=0 And puncher=0 Then pAnim(cyc)=11 : pAnimTim(cyc)=0 ;kick
	    If NearGrounded(cyc,4)=0 And pRunUp(cyc)>5 Then pAnim(cyc)=13 : pAnimTim(cyc)=0 ;running attack
	    If NearGrounded(cyc,4)>0 Then pAnim(cyc)=12 : pAnimTim(cyc)=0 ;stomp
	    If NearGrounded(cyc,8)>0 And pRunUp(cyc)>5 Then pAnim(cyc)=18 : pAnimTim(cyc)=0 ;running crush
	   EndIf
	   If cGrab(cyc)=1 And cAttack(cyc)=0 And declaw=0
	    If NearGrounded(cyc,5)=0 Then pAnim(cyc)=100 : pAnimTim(cyc)=0 ;grapple lunge
	    If NearGrounded(cyc,5)>0 Then pAnim(cyc)=500 : pAnimTim(cyc)=0 ;ground lunge
	    If pHolding(cyc)>0 And Isolated(cyc,15)=1 Then pOldAnim(cyc)=0 : pAnim(cyc)=75 : pAnimTim(cyc)=0 ;throw weapon
	   EndIf
	   If ((cGrab(cyc)=1 And cAttack(cyc)=1) Or (cAttack(cyc)=1 And cRun(cyc)=1 And pRunUp(cyc)=0)) And declaw=0
	    If NearGrounded(cyc,4)=0 Then pAnim(cyc)=14 : pAnimTim(cyc)=0 ;standing strong attack
	    If NearGrounded(cyc,4)>0 Then pAnim(cyc)=16 : pAnimTim(cyc)=0 ;ground crush
	   EndIf
	   ;PICK UP LUNGE
	   If cPick(cyc)=1 And cRun(cyc)=0
	    For v=1 To no_items
         If ItemInVicinity(cyc,v,30)=1 And pAnim(cyc)<>70 And pAnim(cyc)<>71 And iCarryY#(iType(v),iState(v))=>0 And HoldingBroad(cyc)=0
          If ItemCollide(cyc,v,pX#(cyc),pZ#(cyc),2)=1
           If iState(v)=0 Then pAnim(cyc)=71 : pAnimTim(cyc)=0
           If iState(v)=1 Or iType(v)=10 Then pAnim(cyc)=70 : pAnimTim(cyc)=0
           PointEntity p(cyc),i(v)
           pYA#(cyc)=CleanAngle#(EntityYaw(p(cyc)))
          EndIf
         EndIf
        Next 
	    For v=1 To no_weaps
         If WeaponCollide(cyc,v,pX#(cyc),pZ#(cyc),2)=1 And pHolding(cyc)=0
          pAnim(cyc)=74 : pAnimTim(cyc)=0
          PointEntity p(cyc),weap(v)
          pYA#(cyc)=CleanAngle#(EntityYaw(p(cyc)))
         EndIf
        Next
        If pAnim(cyc)<>70 And pAnim(cyc)<>71 And pAnim(cyc)<>74 And pHolding(cyc)>0 Then pAnim(cyc)=76 : pAnimTim(cyc)=0
	   EndIf
	   ;SET FIRE LUNGE
	   If cPick(cyc)=1 And cRun(cyc)=1 And pRunUp(cyc)=<1 And declaw=0
	    sting=1
        For v=1 To no_items
         If ItemInVicinity(cyc,v,30)=1
          If ItemCollide(cyc,v,pX#(cyc),pZ#(cyc),2)=1 And sting=1 And iCarrier(v)=0 And pHolding(cyc)>0
           PointEntity p(cyc),i(v) 
           pYA#(cyc)=CleanAngle#(EntityYaw(p(cyc)))
	       pAnim(cyc)=77 : pAnimTim(cyc)=0
	       sting=0
	      EndIf
	     EndIf
        Next
        For v=1 To no_weaps
         If WeaponCollide(cyc,v,pX#(cyc),pZ#(cyc),0)=1 And sting=1 And weapCarrier(v)=0
          PointEntity p(cyc),weap(v) 
          pYA#(cyc)=CleanAngle#(EntityYaw(p(cyc)))
	      pAnim(cyc)=77 : pAnimTim(cyc)=0
	      sting=0
	     EndIf
        Next
        For v=1 To no_plays
         If InVicinity(cyc,v,9)=1 And sting=1 And (pAnim(v)=40 Or pAnim(v)=41) And pHolding(cyc)>0
          PointEntity p(cyc),p(v) 
          pYA#(cyc)=CleanAngle#(EntityYaw(p(cyc)))
	      pAnim(cyc)=77 : pAnimTim(cyc)=0
	      sting=0
	     EndIf
        Next
	   EndIf
	   ;REFEREE LUNGE / TAUNTING
	   If cTaunt(cyc)=1
	    ;look for pin
	    v=pFoc(cyc)
	    If matchState=3 And matchPins=1 And pJob(cyc)=0 And pJob(v)=0 And InVicinity(cyc,v,16) And PinViable(v) And pElevator#(cyc)=>pElevator#(v) And declaw=0
	     pAnim(cyc)=90 : pAnimTim(cyc)=0 : pAnimTim(v)=0
	     pState(cyc)=-1 : pTouched(v)=cyc : pReady(cyc)=0
	     pPinning(cyc)=v : pPinner(v)=cyc : pPinStyle(cyc)=FindPin(cyc,v)
	    EndIf
	    ;look for ref duties
	    If pJob(cyc)=1 And matchState=3
	     For v=1 To no_wrestlers
	      checker=WorthaLook(v)
	      If checker=1 Then range=18 Else range=20
	      If InVicinity(cyc,v,range) And checker>0 And pChecked(v)=0
	       PointEntity p(cyc),pLimb(v,1) 
           pYA#(cyc)=CleanAngle#(EntityYaw(p(cyc)))
	       pAnim(cyc)=80 : pAnimTim(cyc)=0 : pReady(cyc)=0
	       If checker=2 Then pAnim(cyc)=95 : pCount(v)=0
	       pRefVictim(cyc)=v : pRefVerdict(cyc)=0 : pChecked(v)=1
	      EndIf
	     Next
	    EndIf
	    ;taunt
	    If pReady(cyc)=1 Then pOldAnim(cyc)=pAnim(cyc) : pAnim(cyc)=82 : pAnimTim(cyc)=0
	   EndIf
	  EndIf ;if not dazed
	  ;EXHAUSTED FALL DOWN!
	  If pHP(cyc)<1
	   If pDT(cyc)<25 Then pDT(cyc)=25 
	   If pInjured(cyc)=2 And pDT(cyc)<100 Then pDT(cyc)=100 
	   pAnim(cyc)=Rnd(30,31) : pAnimTim(cyc)=0
	  EndIf
	 EndIf ;if ready
	
	 ;///////////////// HEALTH ISSUES /////////////////////////////////
	 If pInjured(cyc)=2 Or pEliminated(cyc)=1 Then pDT(cyc)=pDT(cyc)-Rnd(0,1) Else pDT(cyc)=pDT(cyc)-1
	 If pEliminated(cyc)=1 And matchKOs=1 Then pDT(cyc)=pDT(cyc)+Rnd(0,1)
	 If pDT(cyc)<0 Then pDT(cyc)=0
	 ;gain health
	 randy=Rnd(0,300-pStam(cyc)) 
	 If (pControl(cyc)>0 And optDiff=5) Or pHealth(cyc)=<0 Then randy=Rnd(0,400-pStam(cyc))
	 ;If pControl(cyc)=0 And optDiff=5 And matchTeams=<0 Then randy=Rnd(0,150-pStam(cyc))
	 If randy=0 And pInjured(cyc)=0 And pBurning(cyc)=0 Then pHealth(cyc)=pHealth(cyc)+1
	 ;gain HP
	 randy=Rnd(0,170-pStam(cyc)) 
	 If pControl(cyc)>0 And optDiff=5 Then randy=Rnd(0,300-pStam(cyc))
	 If pControl(cyc)=0 And optDiff=5 Then randy=Rnd(0,110-pStam(cyc)) 
	 If randy=0 And pInjured(cyc)=0 And pBurning(cyc)=0 Then pHP(cyc)=pHP(cyc)+1
	 ;career health limits
	 If optHealth=0 Then factor=4
     If optHealth=1 Then factor=2
     If optHealth=2 Then factor=1
     If game=1 And pHealth(cyc)>charHealth(pChar(cyc))/factor Then pHealth(cyc)=charHealth(pChar(cyc))/factor
	 ;lose health
	 randy=Rnd(0,5+(pTough(cyc)*2))
	 If randy=0 And pInjured(cyc)>0 Then pHealth(cyc)=pHealth(cyc)-1 : pHP(cyc)=pHP(cyc)-1 : ProduceSound(sPain(1),16000,0)
	 randy=Rnd(0,5+(pTough(cyc)/2))
	 If randy=0 And (pInjured(cyc)=2 Or pBurning(cyc)=1) Then pHealth(cyc)=pHealth(cyc)-Rnd(0,1) : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	 If randy=1 And pBurning(cyc)=1 Then ProduceSound(sPain(1),16000,0) : Scar(cyc,3) : Blade(cyc,10)
	 If pInjured(cyc)=2 And pReady(cyc)=1 Then pHP(cyc)=0
	 If pHealth(cyc)<0 Then pHealth(cyc)=0
	 If pHealth(cyc)>maxHealth Then pHealth(cyc)=maxHealth
	 If pHP(cyc)>(pHealth(cyc)/5) And pHealth(cyc)=>25 Then pHP(cyc)=pHealth(cyc)/5
	 If pHP(cyc)>5 And pHealth(cyc)<25 Then pHP(cyc)=5 
	 ;tired/injured state
	 pSpeed#(cyc)=pDefSpeed#(cyc)
	 If pHealth(cyc)=<optTired Then pSpeed#(cyc)=pDefSpeed#(cyc)/2
	 If pInjured(cyc)>0 Then pSpeed#(cyc)=pDefSpeed#(cyc)/3
	 If pInjured(cyc)=2 Then pSpeed#(cyc)=pDefSpeed#(cyc)/4 
	 ;dazed state
	 pDazeTim(cyc)=pDazeTim(cyc)-1
	 If pDazeTim(cyc)<0 Then pDazeTim(cyc)=0
	 If pControl(cyc)=0 And optDiff=5 And pDazeTim(cyc)>50 Then pDazeTim(cyc)=50
	 If pDazeTim(cyc)>0
	  pSpeed#(cyc)=-0.4
	  randy=Rnd(0,30)
	  If randy=0 And pReady(cyc)=1
	   If DirPressed(cyc)=1 Then pHP(cyc)=pHP(cyc)-Rnd(0,2)
	   PlaySound sPain(1)
	  EndIf
	 EndIf
	 ;legless!
	 If pLimbIntact(cyc,13)=0 And pLimbIntact(cyc,14)=0
	  pHP(cyc)=0
	  If pDT(cyc)<1 Then pDT(cyc)=1 
	 EndIf
	 ;limit
	 If pDT(cyc)>600 Then pDT(cyc)=600
	 If pInjured(cyc)>1 And pJob(cyc)=1 Then pInjured(cyc)=1
	
	 ;---------------- SPECIAL STATE
	 If pAnim(cyc)<110 Then pSpecial(cyc)=pSpecial(cyc)-1
     If pSpecial(cyc)<0 Then pSpecial(cyc)=0
     randy=Rnd(0,110+(pPop(cyc)/4))
     If randy=0 And matchState=>3 Then pHeat(cyc)=pHeat(cyc)-1
     If pHeat(cyc)<0 Then pHeat(cyc)=0
     If pHeat(cyc)>100 Then pHeat(cyc)=100
     If pHeat(cyc)=100 And pSpecial(cyc)=0 And pReady(cyc)=1 Then pAnim(cyc)=83 : pAnimTim(cyc)=0
     ;special FX
     If pSpecial(cyc)>0
      pSpeed#(cyc)=pDefSpeed#(cyc)+0.25
      pDazeTim(cyc)=0 : pDT(cyc)=0
      If pHP(cyc)<20 Then pHP(cyc)=pHP(cyc)+1
      randy=Rnd(0,70)
      If randy=0 Then pHealth(cyc)=pHealth(cyc)+1
      pHeat(cyc)=100
      If pSpecial(cyc)=<2 Then pHeat(cyc)=30
      pStr(cyc)=99 : pSkl(cyc)=99 : pAgl(cyc)=99
      pStam(cyc)=99 : pTough(cyc)=99
     Else
      pStr(cyc)=charStr(pChar(cyc))
      pSkl(cyc)=charSkl(pChar(cyc))
      pAgl(cyc)=charAgl(pChar(cyc))
      pStam(cyc)=charStam(pChar(cyc))
      pTough(cyc)=charTough(pChar(cyc))
      If optDiff=5 And pControl(cyc)>0 ;handicap
       pStr(cyc)=pStr(cyc)-(pStr(cyc)/3)
       pSkl(cyc)=pSkl(cyc)-(pSkl(cyc)/2)
       pAgl(cyc)=pAgl(cyc)-(pAgl(cyc)/3)
       pStam(cyc)=pStam(cyc)-(pStam(cyc)/3)
       pTough(cyc)=pTough(cyc)-(pTough(cyc)/4)
      EndIf
     EndIf
	
	 ;----------- AUTO ELIMINATION
	 ;auto pin counting
	 If no_refs=0 And pPinning(cyc)>0 And WorthaLook(pPinning(cyc))=2 And pAnimTim(cyc)>10
	  v=pPinning(cyc)
      pRefTim(cyc)=pRefTim(cyc)-1
      If pRefTim(cyc)<0 Then pRefTim(cyc)=0
      If pRefTim(cyc)=0 And pCount(v)<3
       pRefTim(cyc)=65 : pCount(v)=pCount(v)+1
       PlaySound sImpact2 : PlaySound sCount(pCount(v)) : Pop(v,Rnd(4,6),0)
      EndIf
     EndIf
	 ;declare elimination
	 If no_refs=0 And matchState=3 And Eliminatable(cyc)>0 And pExamined(cyc)=0
	  pExamined(cyc)=Eliminatable(cyc)
	  Pop(0,3-pHeel(cyc),1) : crowdVolT#=crowdVolMax#
      ProduceSound(sBell,11000,1)
      If matchType=>1 And matchType=<3 
       pFalls(pTouched(cyc))=pFalls(pTouched(cyc))+1
       tmFalls(pTeam(pTouched(cyc)))=tmFalls(pTeam(pTouched(cyc)))+1
       Marque(pTouched(cyc),1,1)
      EndIf
      If matchType=4 Then matchWinner=pTouched(cyc) : Marque(pTouched(cyc),2,1)
      If matchType=5 Then pEliminated(cyc)=1 : GetNewLegal(cyc) : Marque(cyc,3,0)
      If matchTeams=2 Then CauseChaos(200)
	 EndIf
	 ;over the top eliminations
	 If matchState=3 And matchOTT=1 And LegalMan(cyc) And StompViable(cyc) And InConfines(pX#(cyc),pZ#(cyc),0)=0 And pJob(cyc)=0 And pEliminated(cyc)=0 And pOutTim(cyc)>200
	  Pop(0,3-pHeel(cyc),1) : crowdVol#=crowdVolMax# : ProduceSound(sBell,11000,1)
      pEliminated(cyc)=1 : GetNewLegal(cyc) : matchWinStyle=6 : Marque(cyc,3,0)
      If matchTeams=2 Then CauseChaos(200)
	 EndIf
	 ;eliminated state
	 ;If pDT(cyc)<200 And pEliminated(cyc)=1 Then pDT(cyc)=200 : pIntensity(cyc)=500
	 
	 ;----------- ANIMATIONS
	 Anims(cyc)
	
	 ;----------- WORLD PARAMETERS
	 If arenaCage>0 Then pExcusedEdge(cyc)=0
	 If pProjection(cyc)>0 Then EnforceProjection(cyc) Else EnforceBlocks(cyc)
	
	 ;--------- SPEAKING
	 FacialExpressions(cyc)

	 ;----------- PLAYER AS ITEM/WEAPON
	 ;burning weapon
     If pHolding(cyc)>0 And weapBurning(pHolding(cyc))=1
      v=pHolding(cyc)
      randy=Rnd(0,3)
      If randy=0 
       randy=Rnd(1,2)
       EntityTexture pLimb(cyc,weapLimb(weapType(v))),tFlames(randy)
       RotateTexture tFlames(randy),Rnd(-3,3)
      EndIf
      randy=Rnd(0,850)
      If randy=0
       EntityTexture pLimb(cyc,weapLimb(weapType(v))),tFlames(0)
       For count=1 To CountChildren(weap(v))
        EntityTexture GetChild(weap(v),count),tFlames(0)
       Next
       RotateTexture tFlames(0),0
       StopChannel weapFireChannel(v)
       weapBurning(v)=0 : weapBurnt(v)=1
      EndIf
     EndIf
     ;burning flesh!
     If pBurning(cyc)=1
      randy=Rnd(0,3)
      If randy=0 
       For count=1 To 18
        randy=Rnd(1,2)
        EntityTexture pLimb(cyc,count),tFlames(randy),0,3
        RotateTexture tFlames(randy),Rnd(-3,3)
       Next
      EndIf
      randy=Rnd(0,300)
      If randy=0 Then ExtinguishPlayer(cyc)
     EndIf
	
	;end control cycle
	Next
	;ccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccc	
	
	;--------- DISPLAY PLAYERS
	For cyc=1 To no_plays
	 PositionEntity p(cyc),pX#(cyc),pY#(cyc)+Elevate#(cyc),pZ#(cyc)
	 RotateEntity p(cyc),0,pYA#(cyc),0 
	 ;SPRITES
	 tag=0
	 If pInjured(cyc)>0 Then tag=tagInjured ;injured
	 If pSpecial(cyc)>0 Then tag=tagSpecial ;special
	 ;legal man
	 If matchTeams=2 And matchState=3 And pJob(cyc)=0 And tmLegal(pTeam(cyc))=cyc And pChaosTim(cyc)>0 Then tag=tagLegal
	 ;don't get DQ'ed!  
	 If matchState=3 And matchRules=2 And pJob(cyc)=0 And pEliminated(cyc)=0 And LegalMan(cyc) 
	  If FindPolice()>0 And pHolding(cyc)>0 And weapType(pHolding(cyc))<>18 And InConfines(CurrX#(cyc),CurrZ#(cyc),0) Then tag=tagWarning 
	 EndIf
	 ;get out!
	 If matchState=3 And LegalMan(cyc)=0 And pChaosTim(cyc)=0 And InConfines(CurrX#(cyc),CurrZ#(cyc),-20) And pJob(cyc)<>1 And pJob(cyc)<>2 And pAnim(cyc)<>85 And pAnim(cyc)<>86
	  tag=tagGetOut
	 EndIf
	 If pJob(cyc)=0 And pEliminated(cyc)=1 And matchState=3 And no_wrestlers>2 Then tag=tagEliminated ;eliminated
	 ;display it
	 If tag>0
	  ShowEntity pSprite(cyc)
	  EntityTexture pSprite(cyc),tag
	  rocker=0
	  If tag=tagSpecial Or tag=tagWarning Or (tag=tagInjured And pInjured(cyc)=>2) Then rocker=1
	  randy=Rnd(0,1)
	  If randy=0 And rocker=1 Then pSpriteX#(cyc)=Rnd(-1,1) : pSpriteY#(cyc)=Rnd(-1,1) : pSpriteZ#(cyc)=Rnd(-1,1)
	  PositionEntity pSprite(cyc),CurrX#(cyc)+pSpriteX#(cyc),(CurrY#(cyc)+35)+pSpriteY#(cyc),CurrZ#(cyc)+pSpriteZ#(cyc)
     Else
      HideEntity pSprite(cyc)
     EndIf
     ;SHADOW
     If optShadows=1
      If InConfines(CurrX#(cyc),CurrZ#(cyc),-8) Then y#=wStage#+0.1 Else y#=wGround#+0.1
      PositionEntity pShadow(cyc),CurrX#(cyc),y#,CurrZ#(cyc)
	 EndIf
	Next
	
	;------ PERFORM ITEM & WEAPON OPERATIONS
	ItemCycle()
	WeaponCycle()
	ExplosionCycle()
	RopeCycle()
	;cage
	If arenaCage>0
	 If cagetim<100 Then cagetim=cagetim+1
	 If cagetim=1 Or cagetim=4 Or cagetim=7
	  cageX#=Rnd(-1.25,1.25) : cageY#=Rnd(-1,1) : cageZ#=Rnd(-1.25,1.25)
	 EndIf
	 If cagetim>11 Then cageX#=0 : cageY#=0 : cageZ#=0 
	 PositionEntity cage,cageX#,cageY#,cageZ#
    EndIf
 	
	;KEEP TRACK OF MATCH
    If matchState=3 Then MatchAnalysis()

    ;///////////////////////// WORLD EFFECTS //////////////////////////
	;---------- LIGHTING
	If fed=7 Or (game=1 And gamVariable(slot)=8) Then arenaLighting=0
	If arenaLighting=0 Then AmbientLight lightAmbR,lightAmbG,lightAmbB ;off
	If arenaLighting=1 Then AmbientLight Rnd(50,255),Rnd(50,255),Rnd(50,255) ;multi
	If arenaLighting=2 Then AmbientLight Rnd(50,255),Rnd(20,55),Rnd(20,55) ;red
	If arenaLighting=3 Then AmbientLight Rnd(20,55),Rnd(50,255),Rnd(20,55) ;green
	If arenaLighting=4 Then AmbientLight Rnd(20,55),Rnd(20,55),Rnd(50,255) ;blue
	If arenaLighting=5 Then AmbientLight Rnd(100,255),Rnd(20,100),Rnd(100,255) ;pink
	If arenaLighting=6 Then AmbientLight 255,Rnd(100,255),0 ;gold
	If arenaLighting=7 Then AmbientLight Rnd(200,255),Rnd(200,255),Rnd(200,255) ;bright 
	If arenaLighting=8 Then AmbientLight Rnd(0,80),Rnd(0,100),Rnd(0,80) ;murky 
	If arenaLighting=9 Then AmbientLight 20,20,80 ;darkness 
	If KeyDown(56) And KeyDown(38) And keytim=0
	 lightAmbR=Rnd(0,255) : lightAmbG=Rnd(0,255) : lightAmbB=Rnd(0,255)
	 AmbientLight lightAmbR,lightAmbG,lightAmbB : keytim=10
	EndIf
	If KeyDown(56) And KeyDown(33) And keytim=0
	 lightFogR=Rnd(0,255) : lightFogG=Rnd(0,255) : lightFogB=Rnd(0,255)
	 CameraFogColor cam,lightFogR,lightFogG,lightFogB : keytim=10
	EndIf
	;bulb
	If KeyDown(56) And KeyDown(48) And keytim=0
	 keytim=10 : PlaySound sMenuGo
	 PositionEntity light,Rnd(-100,100),Rnd(10,100),Rnd(-100,100)
	 PositionEntity lightPivot,0,50,0
     PointEntity light,lightPivot
	EndIf
	;bulb colour
	If KeyDown(56) And KeyDown(47) And keytim=0
	 keytim=10 : PlaySound sMenuGo
	 LightColor light,Rnd(20,255),Rnd(20,255),Rnd(20,255)
	EndIf

    ;--------- VIDEO SCREEN
    If optVideo>0 And fed<>7
	 randy=Rnd(0,90)
	 If randy=0 Then vid=Rnd(0,8)
	 If vid=7 Then vid=5
	 If vid=8 Then vid=6
	 If arenaApron=3 And vid=0 Then vid=4
	 If matchState=2 And arenaApron=3 Then vid=4
	 If game=1 And gamVariable(slot)=8 Then vid=0
     If vid<>oldVid Then EntityTexture FindChild(arena,"Screen"),tVideo(vid) : oldVid=vid
    EndIf
    ;ELECTRIC ROPES
    If arenaRopeType=2
     ropTexPos#=ropTexPos#+0.25
     PositionTexture tElectric,ropTexPos#,1
    EndIf
    ;BLAST GIMMICK
    If matchMins=>matchBlastTim And matchBlastTim>0 And matchState=3
     ;initial explosion
     If matchBlasted=0
      PlaySound sBuzzer : matchBlasted=1
      Explode(69,wStage#,0,Rnd(0,360),1)
     EndIf 
     ;additional explosions
     If matchMins=matchBlastTim And matchSecs<10 Then randy=Rnd(0,5) Else randy=Rnd(0,75)
     If randy=0
      x#=Rnd(-56,203) : z#=Rnd(-157,139)
      If InConfines(x#,z#,-5) Then y#=wStage# Else y#=wGround#
      Explode(x#,y#,z#,Rnd(0,360),1)
     EndIf
    EndIf

    ;CROWD BUSTLE
    If optCrowdMove=1
     For count=1 To 21
      If count<10 Then affix$="Crowder0" Else affix$="Crowder"
      crowdy=FindChild(arena,affix$+""+count)
      randy=Rnd(0,8) : mosher#=Rnd(-3.0,-1.0)
      If randy=0 Then PositionEntity crowdy,EntityX(crowdy),mosher#,EntityZ(crowdy)
     Next
    EndIf

    ;pppppppppp END OF PAUSE LOOP ppppppppppppppppppppppppppppppppp
    EndIf

	;----------- CAMERA OPERATION
	Camera()
	
	;screen manipulation
	If KeyDown(87) And keytim=0
	 keytim=10 : PlaySound sMenuGo
	 For count=1 To no_plays
	  HideEntity p(count)
	 Next
	EndIf
	If KeyDown(68) Then HideEntity arena : CameraClsColor cam,255,0,255 
	
If paused=0 Then UpdateWorld
Next  
RenderWorld 1;tween#
;video
If optVideo>0
 If vid=5 Then CopyRect rX#(270),rY#(160),256,256,0,0,0,TextureBuffer(tVideo(5))
 randy=Rnd(0,100)
 If randy=0 Then CopyRect rX#(270),rY#(160),256,256,0,0,0,TextureBuffer(tVideo(6))
EndIf

;--------------------- DISPLAY ------------------------------
;CLOCK
If paused=0 And matchState=>3
 If optRes<2 Then SetFont font1 Else SetFont font2
 If matchSecs<10 Then affix$="0" Else affix$=""
 If matchState=4 Then r=200 : g=200 : b=200 Else r=255 : g=255 : b=255
 Outline(matchMins+" : "+affix$+matchSecs,rX#(400),rY#(580),0,0,0,r,g,b)
EndIf
;MATCH STATUS
If matchState=3
 SetFont font1
 If matchType=3 And matchLeader>0 And matchTeams=<0 Then Outline(pName$(matchLeader)+" is leading with "+pFalls(matchLeader)+" falls...",rX#(400),rY#(560),100,50,0,255,200,0)
 If matchType=4 And matchLeader>0 And matchTeams=<0 Then Outline(pName$(matchLeader)+" is leading...",rX#(400),rY#(560),100,50,0,255,200,0)
 If (matchType=2 Or matchType=3) And matchTeams>0 Then Outline(tmFalls(1)+" Vs "+tmFalls(2),rX#(400),rY#(560),100,50,0,255,200,0)
 If matchType=5 And matchTeams=<0 And no_wrestlers>2 Then Outline(matchRemaining+" Wrestlers Remaining",rX#(400),rY#(560),100,50,0,255,200,0)
 If matchType=5 And matchTeams>0 Then Outline(tmRemaining(1)+" Vs "+tmRemaining(2),rX#(400),rY#(560),100,50,0,255,200,0)
EndIf
;TV ICON
If matchState<>2 Then DrawImage gTVLogo,rX#(56),rY#(571) 
;NAME LINES
If matchState=<3 And matchEnter>0 And matchEnter=<no_wrestlers And pAppeared(matchEnter)=1 And pOutTim(matchEnter)<175
 DrawNameLine(matchEnter,113,568)
EndIf
If matchState=4 Then DrawNameLine(matchWinner,108,568)
;CHAMPIONSHIP INTRO
If matchState=0
 SetFont font3
 If matchChamps=2
   DrawImage gBeltIcon(4),rX#(200),rY#(80)
  Outline("World Championship on the line!",rX#(400),rY#(80),0,0,0,255,Rnd(130,230),0)
 EndIf
 If matchChamps=3
  DrawImage gBeltIcon(5),rX#(200),rY#(80)
  Outline("Inter Championship on the line!",rX#(400),rY#(80),0,0,0,255,Rnd(130,230),0)
 EndIf
 If matchChamps=4
  DrawImage gBeltIcon(6),rX#(200),rY#(80)
  Outline("Tag Championships on the line!",rX#(400),rY#(80),0,0,0,255,Rnd(130,230),0)
 EndIf
 If matchChamps=5 Then Outline("Loser must lose their HAIR!!!",rX#(400),rY#(80),0,0,0,255,Rnd(130,230),0)
 If matchChamps=6 Then Outline("Loser must LEAVE the company!!!",rX#(400),rY#(80),0,0,0,255,Rnd(130,230),0)
EndIf
;CHAMPIONSHIP WINS!
If matchState=4 And matchWinner>0
 If matchChamps=2 And fedChampWorld(fed)<>oldChampWorld
  SetFont font3 : DrawImage gBeltIcon(4),rX#(250),rY#(80) 
  Outline("NEW World Champion!",rX#(400),rY#(80),0,0,0,255,Rnd(130,230),0)
 EndIf
 If matchChamps=3 And fedChampInter(fed)<>oldChampInter
  SetFont font3 : DrawImage gBeltIcon(5),rX#(250),rY#(80) 
  Outline("NEW Inter Champion!",rX#(400),rY#(80),0,0,0,255,Rnd(130,230),0)
 EndIf
 If matchChamps=4 And fedChampTag1(fed)<>oldChampTag1 And fedChampTag1(fed)<>oldChampTag2
  SetFont font3 : DrawImage gBeltIcon(6),rX#(250),rY#(80) 
  Outline("NEW Tag Champions!",rX#(400),rY#(80),0,0,0,255,Rnd(130,230),0)
 EndIf
EndIf
;MARQUE
If matchState=3
 SetFont font1
 If marColour=0 Then r=100 : g=100 : b=100
 If marColour=1 Then r=0 : g=200 : b=0
 If marColour=2 Then r=0 : g=0 : b=200
 If marColour=3 Then r=250 : g=Rnd(40,125) : b=0
 If marColour=4 Then r=255 : g=Rnd(140,220) : b=0
 If marColour=5 Then r=200 : g=200 : b=200
 If marColour=6 Then r=Rnd(100,200) : g=0 : b=0
 marX#=marX#-4
 If marX#>-200 Then Outline(marScript$,rX#(marX#),rY#(marY#),0,0,0,r,g,b)
EndIf 
;CAMERA
If camtim>0
 DrawImage gCamera,rX#(55),rY#(40)
 SetFont font2
 OutlineStraight(textCam$(camType),rX#(100),rY#(40),0,0,150,195,195,230)
 SetFont font1
 If camType<>no_cams Then OutlineStraight("Following "+pName$(camFoc),rX#(100),rY#(55),20,50,20,150,180,120) 
 If camType=no_cams Then OutlineStraight("Following Everybody!",rX#(100),rY#(55),20,50,20,150,180,120)  
EndIf
;HEALTH DISPLAYS
SetFont font1
x=70 : y=60 : spacing=110
If no_wrestlers=2 Then x=300 : spacing=200
If no_wrestlers=3 Then x=250 : spacing=150
If no_wrestlers=4 Then x=175 : spacing=150
If no_wrestlers=5 Then x=160 : spacing=120
If no_wrestlers=6 Then x=125 : spacing=110
If optMeters=1 And matchState=3 And no_wrestlers=<14
 For cyc=1 To no_wrestlers
  ;get box
  If matchTeams>0
   If pTeam(cyc)=1 Then box=cyc
   If pTeam(cyc)=2 Then box=(cyc-(no_wrestlers/2))+15
   x=healthPosX(box) : y=healthPosY(box)
  EndIf
  If rX#(x)>rX#(200) Or rY#(y)>rY#(60) Or camTim=0 ;prevent cam conflict
   ;photo
   If optRes=>2 Then DrawImageRect charPhoto(pChar(cyc)),rX#(x),rY#(y+1),0,0,70,52
   ;health meters
   Color 130,0,0 : Rect rX#(x-50),rY#(y),rX#(100),rY#(5),1
   Color 200,0,0 : Rect rX#(x-49),rY#(y),rX#(98),rY#(3),1
   If optHealth=0 Then liner=pHealth(cyc)*2
   If optHealth=1 Then liner=pHealth(cyc)
   If optHealth=2 Then liner=pHealth(cyc)/2
   If pInjured(cyc)>0 Then Color 80,0,0 Else Color 0,130,0
   Rect rX#(x-50),rY#(y),rX#(liner),rY#(5),1
   If pInjured(cyc)>0 Then Color Rnd(130,220),0,0 Else Color 0,200,0
   Rect rX#(x-49),rY#(y),rX#(liner-2),rY#(3),1
   ;special meter
   Color 200,100,0 : Line rX#(x-50),rY#(y+5),rX#(x+49),rY#(y+5)
   If pSpecial(cyc)>0 Then Color 255,Rnd(150,230),0 Else Color 250,230,0
   Line rX#(x-50),rY#(y+5),rX#((x-50)+pHeat(cyc)),rY#(y+5)
   Color 250,150,0 : Line rX#(x-50),rY#(y+5),rX#(x-48),rY#(y+5)
   ;name
   r=210 : g=190 : b=190
   If cyc=matchLeader And (matchType=3 Or matchType=4) Then r=130 : g=210 : b=130
   If LegalMan(cyc) And matchTeams=2 Then r=255 : g=220 : b=100
   If pEliminated(cyc)=1 Then r=90 : g=30 : b=30 
   If optRes=0 Then y=y-5 
   Outline(charName$(pChar(cyc)),rX#(x),rY#(y-5),0,0,0,r,g,b)
   If optRes>0 And (matchType=2 Or matchType=3) Then Outline("Falls: "+pFalls(cyc),rX#(x),rY#(y+10),0,0,0,200,200,200)
  EndIf
  ;spacing
  x=x+spacing
  If x>730 Then x=70 : y=y+85
 Next
EndIf
;DIAGNOSTICS
;Outline("pTX: "+pTX#(2),700,50,0,0,100,250,200,110)
;Outline("pTZ: "+pTZ#(2),700,65,0,0,100,250,200,110)
;Outline("pTempX: "+pTempX#(2),700,85,0,0,100,250,200,110)
;Outline("pTempZ: "+pTempZ#(2),700,100,0,0,100,250,200,110)
;Outline("pRouteX: "+pRouteX#(2),700,120,0,0,100,250,200,110)
;Outline("pRouteZ: "+pRouteZ#(2),700,135,0,0,100,250,200,110)
;Outline("pRouteSatisfied: "+pRouteSatisfied(2),700,150,0,0,100,250,200,110)
;Outline("pNowhere: "+pNowhere(2),700,170,0,0,100,250,200,110)
;PROMO TEXT
If matchState=2 And matchPromo>0 Then Subtitles()
;PAUSE
If paused=1
 DrawImage gLogo2,rX#(400),rY#(246)
 SetFont font4
 OutlineS("PAUSED",rX#(400),rY#(300),80,0,80,180,0,180)
 SetFont font1
 Outline("Press 'P' to resume play...",rX#(400),rY#(325),50,50,50,250,250,250)
 Outline("Use F1/F2/F3 to adjust camera...",rX#(400),rY#(340),30,30,30,190,190,190)
EndIf

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()
;If KeyDown(56) And KeyDown(45) Then Exit 
Wend
;LEAVING PROCESS
;normalise sound
Loader("Please Wait","Reverting sound & music...")
If ChannelPlaying(chTheme) Then StopChannel chTheme
StopChannel chCrowd
For count=1 To 14
 SoundVolume sCrowd(count),1
Next
If ChannelPlaying(chSong)=0
 LoopSound sSong
 chSong=PlaySound(sSong)
EndIf
ChannelPitch chSong,44100
;free entities
For cyc=1 To no_plays
 Loader("Please Wait",pName$(cyc)+" is getting changed...")
 FreeEntity p(cyc)
 FreeEntity pSprite(cyc)
 If optShadows=1 Then FreeEntity pShadow(cyc)
 If ChannelPlaying(pFireChannel(cyc))=1 Then StopChannel pFireChannel(cyc)
Next
Loader("Please Wait","Removing items...")
For cyc=1 To no_items
 FreeEntity i(cyc)
 If ChannelPlaying(iFireChannel(cyc))=1 Then StopChannel iFireChannel(cyc)
Next
Loader("Please Wait","Removing weapons...")
For cyc=1 To no_weaps
 FreeEntity weap(cyc)
 If ChannelPlaying(weapFireChannel(cyc))=1 Then StopChannel weapFireChannel(cyc)
Next
no_weaps=orig_weaps
Loader("Please Wait","Removing particles...")
For cyc=1 To no_explodes
 FreeEntity ex(cyc)
Next
If optFX=>1
 For cyc=1 To no_parts
  FreeEntity part(cyc)
 Next
EndIf
If optFX=2 And optBlood=1
 For cyc=1 To no_pools
  FreeEntity pool(cyc)
 Next
EndIf
;free arena
Loader("Please Wait","Cleaning up arena...")
FreeEntity arena
FreeTexture tVideo(3)
FreeTexture tVideo(4)
For count=1 To 12
 FreeEntity rope(count)
 If ChannelPlaying(ropFireChannel(count))=1 Then StopChannel ropFireChannel(count)
Next
If tBackWall>0 Then FreeTexture tBackWall
If tBackGround>0 Then FreeTexture tBackGround
If tArenaWall>0 Then FreeTexture tArenaWall
If tArenaRoof>0 Then FreeTexture tArenaRoof
If tArenaGround>0 Then FreeTexture tArenaGround
If tArenaApron>0 Then FreeTexture tArenaApron
If tArenaCanvas>0 Then FreeTexture tArenaCanvas
FreeEntity light
FreeEntity lightPivot
FreeEntity cam 
FreeEntity camPivot
FreeEntity dummy
If arenaCage>0 Then FreeEntity cage
;career result
If game=1 And gamResult(slot,GetDate())=-2
 gamResult(slot,GetDate())=0
 If matchWinner=matchPlayer Or pTeam(matchWinner)=pTeam(matchPlayer) 
  gamResult(slot,GetDate())=1 : gamWins(slot)=gamWins(slot)+1
 EndIf
 If matchWinner>0 And matchWinner<>matchPlayer And pTeam(matchWinner)<>pTeam(matchPlayer)  
  gamResult(slot,GetDate())=-1
 EndIf
EndIf
If game=1 And gamSchedule(slot,GetDate())=<2 Then FindAngles()
;loser leaves town!
If matchChamps=6 And matchWinner>0
 For count=1 To no_wrestlers
  If count<>matchWinner And pTeam(count)<>pTeam(matchWinner) 
   Trade(pChar(count),fed,7)
   If game=1 And pChar(count)=gamChar(slot)
    gamRole(slot)=1 : gamContract(slot)=0 : gamSalary(slot)=0
    gamClauseImage(slot)=1 : gamClausePerform(slot)=0
    gamClauseHealth(slot)=0 : gamClauseTrain(slot)=0
    ResetSchedule(GetDate())
   EndIf
  EndIf
 Next
EndIf
SaveFeds()
If game=0 Then matchChamps=1
If game=1 Then screen=18 Else screen=1
;restore 800x600
If optRes<>2
 optRes=2 : currRes=2
 Graphics3D 800,600,16,1
 LoadImages()
 Loader("Please Wait","Adjusting game media...")
 LoadTextures()
 LoadPhotos()
 LoadWeapons()
EndIf
RestoreOptions()
End Function  

;CAMERA OPERATION
Function Camera()
 ;selection shorcuts
 If KeyDown(2) Then camType=2 : camtim=200
 If KeyDown(3) Then camType=3 : camtim=200
 If KeyDown(4) Then camType=4 : camtim=200
 If KeyDown(5) Then camType=8 : camtim=200
 If KeyDown(6) Then camType=23 : camtim=200
 If KeyDown(7) Then camType=20 : camtim=200
 If KeyDown(8) Then camType=14 : camtim=200
 If KeyDown(9) Then camType=18 : camtim=200
 If KeyDown(10) Then camType=no_cams : ZoomCamera() : camtim=200
 If KeyDown(11) Then camType=0 : camtim=200
 If KeyDown(59) And keytim=0 Then camType=camType-1 : camtim=200 : keytim=6 : PlaySound sMenuSelect
 If KeyDown(60) And keytim=0 Then camType=camType+1 : camtim=200 : keytim=6 : PlaySound sMenuSelect
 If camType<0 Then camType=no_cams
 If camType>no_cams Then camType=0
 ;zoom
 If KeyDown(61) And keytim=0 Then ZoomCamera() : camtim=200 : keytim=10 : PlaySound sMenuGo
 ;camfoc
 If KeyDown(12) And keytim=0
  camtim=200 : keytim=8 : PlaySound sMenuSelect
  Repeat 
   camFoc=camFoc-1 : satisfied=1
   If camFoc<1 Then camFoc=no_plays
   If pJob(camFoc)=2 And pOutTim(camFoc)=0 Then satisfied=0
   If pEliminated(camFoc)=1 And optHideElim=1 And matchState=3 Then satisfied=0 
  Until satisfied=1
 EndIf
 If KeyDown(13) And keytim=0
  camtim=200 : keytim=8 : PlaySound sMenuSelect
  Repeat 
   camFoc=camFoc+1 : satisfied=1
   If camFoc>no_plays Then camFoc=1
   If pJob(camFoc)=2 And pOutTim(camFoc)=0 Then satisfied=0
   If pEliminated(camFoc)=1 And optHideElim=1 And matchState=3 Then satisfied=0  
  Until satisfied=1
 EndIf
 If camFoc<1 Then camFoc=no_plays
 If camFoc>no_plays Then camFoc=1
 ;temporary focus
 camTemper=camTemper-1 
 If camTemper<1 Then camTemper=0 : camTempFoc=0
 If camTemper>1 And camTempFoc>0 Then camFoc=camTempFoc
 If camTemper=1 Then camFoc=camOldFoc
 ;data
 If camType=1 ;promo
  If camFoc=1 Then camTX#=CurrX#(camFoc)+5 Else camTX#=CurrX#(camFoc)-5
  camTY#=CurrY#(camFoc)+24 : camTZ#=CurrZ#(camFoc)-14
  If camTY#<wStage#+2 Then camTY#=wStage#+2
  camSpeed#=0.5 : camPoint=2 : camExcusedBlocks=0
 EndIf 
 If camType=2 ;close
  camTX#=CurrX#(camFoc) : camTY#=CurrY#(camFoc)+30 : camTZ#=CurrZ#(camFoc)-30
  camSpeed#=1 : camPoint=1 : camExcusedBlocks=0 
 EndIf 
 If camType=3 ;low
  camTX#=CurrX#(camFoc) : camTY#=CurrY#(camFoc)+10 : camTZ#=CurrZ#(camFoc)-40
  camSpeed#=1 : camPoint=1 : camExcusedBlocks=0
 EndIf 
 If camType=4 ;mid
  camTX#=CurrX#(camFoc) : camTY#=CurrY#(camFoc)+30 : camTZ#=CurrZ#(camFoc)-55
  camSpeed#=1 : camPoint=1 : camExcusedBlocks=0 
 EndIf 
 If camType=5 ;angled
  camTX#=CurrX#(camFoc)-25 : camTY#=CurrY#(camFoc)+40 : camTZ#=CurrZ#(camFoc)-50
  If screen=3 Then camSpeed#=1 : camPoint=1 : camExcusedBlocks=0
 EndIf 
 If camType=6 ;sideways
  camTX#=CurrX#(camFoc)-50 : camTY#=CurrY#(camFoc)+40 : camTZ#=CurrZ#(camFoc)
  camSpeed#=1 : camPoint=1 : camExcusedBlocks=0
 EndIf 
 If camType=7 ;behind
  camTX#=CurrX#(camFoc) : camTY#=CurrY#(camFoc)+40 : camTZ#=CurrZ#(camFoc)+50
  camSpeed#=1 : camPoint=1 : camExcusedBlocks=0 
 EndIf 
 If camType=8 Or camType=23 ;normal (close)
  camTX#=CurrX#(camFoc) : camTY#=CurrY#(camFoc)+40 : camTZ#=CurrZ#(camFoc)-50
  camSpeed#=1 : camPoint=1 : camExcusedBlocks=0
 EndIf 
 If camType=9 ;static close
  camTX#=CurrX#(camFoc) : camTY#=CurrY#(camFoc)+40 : camTZ#=CurrZ#(camFoc)-50
  camXA#=24 : camYA#=0 : camZA#=0 : camSpeed#=1 : camPoint=0 : camExcusedBlocks=0
 EndIf 
 If camType=10 ;normal
  camTX#=CurrX#(camFoc) : camTY#=CurrY#(camFoc)+50 : camTZ#=CurrZ#(camFoc)-65
  camSpeed#=1 : camPoint=1 : camExcusedBlocks=0 
 EndIf 
 If camType=11 ;static far
  camTX#=CurrX#(camFoc) : camTY#=CurrY#(camFoc)+55 : camTZ#=CurrZ#(camFoc)-70
  camXA#=28 : camYA#=0 : camZA#=0 : camSpeed#=1 : camPoint=0 : camExcusedBlocks=0 
 EndIf
 If camType=12 ;normal(distant)
  camTX#=CurrX#(camFoc) : camTY#=CurrY#(camFoc)+60 : camTZ#=CurrZ#(camFoc)-80
  camSpeed#=1 : camPoint=1 : camExcusedBlocks=0 
 EndIf 
 If camType=13 ;high
  camTX#=CurrX#(camFoc) : camTY#=CurrY#(camFoc)+100 : camTZ#=CurrZ#(camFoc)-110
  camSpeed#=1 : camPoint=1 : camExcusedBlocks=0 
 EndIf  
 If camType=14 ;distant centre
  camTX#=69 : camTY#=90 : camTZ#=-160 : camPoint=1 : camSpeed#=1 : camExcusedBlocks=1
 EndIf
 If camType=15 ;distant left
  camTX#=-40 : camTY#=100 : camTZ#=-130 : camPoint=1 : camSpeed#=1 : camExcusedBlocks=1
 EndIf
 If camType=16 ;fan cam
  ;camTX#=69 : camTY#=35 : camTZ#=-190 : camPoint=1 : camSpeed#=1 : camExcusedBlocks=1
  camTX#=-95 : camTY#=38 : camTZ#=-5 : camPoint=1 : camSpeed#=1 : camExcusedBlocks=1
 EndIf
 If camType=17 ;announcer's view
  camTX#=-30 : camTY#=30 : camTZ#=135 : camPoint=1 : camSpeed#=1 : camExcusedBlocks=1
 EndIf 
 If camType=18 And camFoc>0 ;host's view
  If camFoc<>matchRef And matchRef>0 Then looker=matchRef Else looker=2
  PointEntity p(looker),p(camFoc) 
  PlaceDummy(looker,EntityYaw(p(looker)))
  MoveEntity dummy,0,0,10
  camX#=EntityX(dummy) : camZ#=EntityZ(dummy) : camY#=pY#(looker)+28
  camTX#=camX# : camTZ#=camZ# : camTY#=camY#
  camSpeed#=1 : camPoint=2 : camExcusedBlocks=1 
 EndIf
 If camType=19 And camFoc>0 ;first person
  PositionEntity dummy,CurrX#(camFoc),CurrY#(camFoc)+25,CurrZ#(camFoc)
  RotateEntity dummy,0,pYA#(camFoc),0
  MoveEntity dummy,0,0,10
  camX#=EntityX(dummy) : camZ#=EntityZ(dummy)
  camY#=CurrY#(camFoc)+26 : camSpeed#=1 : camPoint=3 : camExcusedBlocks=1 
 EndIf
 If camType=20 ;over the top
  camTX#=CurrX#(camFoc) : camTY#=CurrY#(camFoc)+70 : camTZ#=CurrZ#(camFoc)-15
  camXA#=70 : camYA#=0 : camZA#=0 : camSpeed#=1 : camPoint=0 : camExcusedBlocks=0
 EndIf
 If camType=21 ;blueprint
  camTX#=69 : camTY#=230 : camTZ#=-75
  camXA#=70 : camYA#=0 : camZA#=0 : camSpeed#=2 : camPoint=0 : camExcusedBlocks=1
 EndIf 
 If camType=22 ;distant static
  camTX#=CurrX#(camFoc) : camTY#=90 : camTZ#=-180
  camXA#=22 : camYA#=0 : camZA#=0 : camPoint=0 : camSpeed#=0.4 : camExcusedBlocks=1
 EndIf
 If camType=0 ;controllable 
  If KeyDown(36) Then camX#=camX#-1 : camTX#=camX#
  If KeyDown(38) Then camX#=camX#+1 : camTX#=camX#
  If KeyDown(23) Then camZ#=camZ#+1 : camTZ#=camZ#
  If KeyDown(37) Then camZ#=camZ#-1 : camTZ#=camZ#
  If KeyDown(35) Then camY#=camY#-1 : camTY#=camY#
  If KeyDown(21) Then camY#=camY#+1 : camTY#=camY#
  camExcusedBlocks=0 : camPoint=1 : camSpeed#=1
 EndIf 
 ;'CONTAIN ALL' PROCESS
 If camType=no_cams
  ;find values
  hiX1#=999 : guyX1=0 : hiX2#=-999 : guyX2=0
  hiZ#=999 : guyZ=0 : heighter#=0 : loSpeed#=5
  For count=1 To no_wrestlers
   If pJob(count)=0 And pEliminated(count)=0 And (LegalMan(count) Or pChaosTim(count)>0)
    If pY#(count)>heighter# Then heighter#=pY#(count)
    If CurrX#(count)<hiX1# Then guyX1=count : hiX1#=CurrX#(count) ;leftmost guy
    If CurrX#(count)>hiX2# Then guyX2=count : hiX2#=CurrX#(count) ;rightmost guy
    If CurrZ#(count)<hiZ# Then guyZ=count : hiZ#=CurrZ#(count) ;lowermost guy
    If (pSpeed#(count)-0.2)<loSpeed# Then loSpeed#=(pSpeed#(count)-0.2)
    If pReady(count)=0 And pAnim(count)<>2 Then loSpeed#=0.25
   EndIf
  Next
  ;calculate X
  differ#=(CurrX#(guyX2)-CurrX#(guyX1))/2
  camTX#=CurrX#(guyX1)+differ#
  ;calculate Z
  backer#=differ#*1.5
  If backer#<45 Then backer#=45
  If CurrZ#(guyX1)<CurrZ#(guyX2) Then checker=guyX1 Else checker=guyX2
  camTZ#=CurrZ#(checker)-backer#
  If camTZ#>CurrZ#(guyZ)-45 Then camTZ#=CurrZ#(guyZ)-45
  ;average Y#
  heighter#=heighter#/2
  camTY#=(heighter#+25)+(backer#/2)
  If camTY#<heighter#+30 Then camTY#=heighter#+30
  If camTY#>100 Then camTY#=100 
  ;cam properties
  camPoint=0 : camExcusedBlocks=1 : camXA#=24 : camYA#=0 : camZA#=0
 EndIf 
 ;CAM SPEED
 If camSpeed#=1
  camSpeed#=pSpeed#(camFoc)-0.2
  If pState(camFoc)=2 And pInjured(camFoc)=0 Then camSpeed#=camSpeed#+0.7
  If pReady(camFoc)=0 And pAnim(camFoc)<>2 Then camSpeed#=0.25
  If pAnim(camFoc)=15 Or pAnim(camFoc)=17 Then camSpeed#=0.5
 EndIf
 If camType=no_cams Then camSpeed#=loSpeed#
 If screen=23 Or screen=24 Then camSpeed#=0.25 ;non-game camera
 If camSpeed#<0.25 Then camSpeed#=0.25
 ;catch up
 If camX#<camTX#-50 Or camX#>camTX#+50 Or camZ#<camTZ#-50 Or camZ#>camTZ#+50
  ;If (camFoc=matchEnter And matchEnter>0) Or camTemper>0 Then camspeed#=2
  If matchState>0 Then camspeed#=2
 EndIf
 ;intro cam
 If screen=-1  
  camspeed#=0.15 
  If pAnim(1)<20 Then camPoint=2 Else camPoint=1
  If pAnim(1)=99 
   camTX#=69 : camTZ#=375 : camTY#=28 : camspeed#=4
   If camZ#<70 And camTY#<30 Then camTY#=30
  EndIf 
 EndIf
 ;tracking
 randy=Rnd(0,100)
 If randy=0
  If camPause=0 Then camPause=1 Else camPause=0
 EndIf
 If camPause=0 Or camType<>23
  If camZ#>camTZ# Then camSpeed#=camSpeed#+0.2
  If camX#<camTX# Then camX#=camX#+camSpeed#
  If camX#>camTX# Then camX#=camX#-camSpeed#
  If camY#<camTY# Then camY#=camY#+(camSpeed#/2)
  If camY#>camTY# Then camY#=camY#-(camSpeed#/2)
  If camZ#<camTZ# Then camZ#=camZ#+camSpeed#
  If camZ#>camTZ# Then camZ#=camZ#-camSpeed#
 EndIf
 ;CHECK LOCATION
 If camExcusedBlocks=0
  For v=1 To no_blocks
   If camOldX#<wBlockX2#(v) And camOldX#>wBlockX1#(v) And camOldZ#<wBlockZ2#(v) And camOldZ#>wBlockZ1#(v)
   Else
    If v=>6 And v=<12 And v<>8 And arenaCrowd>0 And camType>0 Then y#=150 Else y#=wBlockY2#(v) ;keep out of crowd
    If camX#<wBlockX2#(v) And camX#>wBlockX1#(v) And camZ#<wBlockZ2#(v) And camZ#>wBlockZ1#(v) And camY#>wBlockY1#(v) And camY#<y# And wBlockCam(v)=1 And camExcusedBlock(v)=0
     If camOldX#<wBlockX2#(v) And camOldX#>wBlockX1#(v) Then camZ#=camOldZ#
     If camOldZ#<wBlockZ2#(v) And camOldZ#>wBlockZ1#(v) Then camX#=camOldX#
    EndIf
   EndIf
  Next
 EndIf
 If arenaCrowd>0 And camZ#<-200 Then camZ#=-200
 If camZ#<wSouth# Then camZ#=wSouth#
 ;CHECK OBSCURITIES
 If matchState=>3 Then GhostScenery()
 ;POSITION CAMERA
 PositionEntity cam,camX#,camY#,camZ#
 ;point camera
 If camPoint=0 Then RotateEntity cam,camXA#,camYA#,camZA# ;static to specification
 If camPoint=1 ;mid char's location
  If pProjection(camFoc)=0 Then PositionEntity camPivot,pX#(camFoc),pY#(camFoc)+20,pZ#(camFoc) ;natural
  If pProjection(camFoc)=1 Then PositionEntity camPivot,pProjX#(camFoc),pY#(camFoc)+20,pProjZ#(camFoc) ;move
  If pProjection(camFoc)=2 Then PositionEntity camPivot,pProjX#(camFoc),pProjY#(camFoc),pProjZ#(camFoc) ;real anim
  If pProjection(camFoc)=3 Then PositionEntity camPivot,pProjX#(camFoc),pProjY#(camFoc)+11,pProjZ#(camFoc) ;buckle special
  If pAnim(camFoc)=38 Then PositionEntity camPivot,pProjX#(camFoc),pProjY#(camFoc)+11,pProjZ#(camFoc) ;topple special
  PointEntity cam,camPivot 
 EndIf
 If camPoint=2 Then PointEntity cam,pLimb(camFoc,1) ;char's head
 If camPoint=3 And dummy>0 ;first person
  PositionEntity dummy,CurrX#(camFoc),CurrY#(camFoc)+25,CurrZ#(camFoc)
  RotateEntity dummy,0,pYA#(camFoc),0
  MoveEntity dummy,0,0,25
  PointEntity cam,dummy 
 EndIf
End Function

;CALCULATE CURRENT *X*
Function CurrX#(cyc)
 x#=0
 If pProjection(cyc)=0 Then x#=pX#(cyc)
 If pProjection(cyc)=1 Then x#=pProjX#(cyc)
 If pProjection(cyc)=>2 Then x#=pProjX#(cyc)
 Return x#
End Function

;CALCULATE CURRENT *Y*
Function CurrY#(cyc)
 y#=0
 If pProjection(cyc)=0 Then y#=pY#(cyc)
 If pProjection(cyc)=1 Then y#=pY#(cyc)
 If pProjection(cyc)=>2 Then y#=pProjY#(cyc)-12
 Return y#
End Function

;CALCULATE CURRENT *Z*
Function CurrZ#(cyc)
 z#=0
 If pProjection(cyc)=0 Then z#=pZ#(cyc)
 If pProjection(cyc)=1 Then z#=pProjZ#(cyc)
 If pProjection(cyc)=>2 Then z#=pProjZ#(cyc)
 Return z#
End Function

;ZOOM CAMERA TO TARGET
Function ZoomCamera()
 camX#=camTX#
 camY#=camTY# 
 camZ#=camTZ#
End Function

;GHOST SCENERY
Function GhostScenery()
 ;init
 For count=1 To no_blocks
  camExcusedBlock(count)=0
 Next
 ;under ring
 If UnderRing(camFoc)=1 And InConfines(pX#(camFoc),pZ#(camFoc),-15) And (InConfines(camX#,camZ#,0)=0 Or camY#>wStage#)
  If Ghosted(0)=0
   EntityAlpha FindChild(arena,"Apron"),0.85
   EntityAlpha FindChild(arena,"Canvas"),0.85
   Ghosted(0)=1
  EndIf
  camExcusedBlock(1)=1
 Else
  If Ghosted(0)=1
   EntityAlpha FindChild(arena,"Apron"),1
   EntityAlpha FindChild(arena,"Canvas"),1
   Ghosted(0)=0
  EndIf
 EndIf
 ;ring (obscuring view)
 If CurrX#(camFoc)>wBlockX1#(1)+5 And CurrX#(camFoc)<wBlockX2#(1)-5 And CurrZ#(camFoc)=>wBlockZ2#(1) And CurrZ#(camFoc)<wBlockZ2#(1)+15 And camZ#<wBlockZ2#(1) And camY#<70
  If Ghosted(1)=0
   EntityAlpha FindChild(arena,"Apron"),0.85
   EntityAlpha FindChild(arena,"Canvas"),0.85
   EntityAlpha FindChild(arena,"Posts"),0.4
   EntityAlpha FindChild(arena,"Pads"),0.4
   Ghosted(1)=1
  EndIf
 Else
  If Ghosted(1)=1
   EntityAlpha FindChild(arena,"Apron"),1
   EntityAlpha FindChild(arena,"Canvas"),1
   EntityAlpha FindChild(arena,"Posts"),1
   EntityAlpha FindChild(arena,"Pads"),1
   Ghosted(1)=0
  EndIf
 EndIf
 ;video wall
 If ((camZ#<459 And CurrZ#(camFoc)>450) Or (camZ#>450 And CurrZ#(camFoc)<459))
  If Ghosted(2)=0
   EntityAlpha FindChild(arena,"Screen"),0.4
   EntityAlpha FindChild(arena,"Video"),0.4
   EntityAlpha FindChild(arena,"Curtain"),0.5
   Ghosted(2)=1
  EndIf
  camExcusedBlock(15)=1
  camExcusedBlock(16)=1
  camExcusedBlock(17)=1
 Else
  If Ghosted(2)=1
   EntityAlpha FindChild(arena,"Screen"),1
   EntityAlpha FindChild(arena,"Video"),1
   EntityAlpha FindChild(arena,"Curtain"),0.85
   Ghosted(2)=0
  EndIf
 EndIf
 ;gorilla wall
 doit=0
 If ((camZ#<562 And CurrZ#(camFoc)>562) Or (camZ#>562 And CurrZ#(camFoc)<562)) And (CurrX#(camFoc)<37 Or CurrX#(camFoc)>100) Then doit=1
 If camZ#<562 And CurrZ#(camFoc)>562 And camY#>45 Then doit=1
 If doit=1
  If Ghosted(3)=0
   EntityAlpha FindChild(arena,"Wall01"),0.4
   EntityAlpha FindChild(arena,"Wall10"),0.4
   EntityAlpha FindChild(arena,"Gorilla"),0.4
   Ghosted(3)=1
  EndIf
  camExcusedBlock(13)=1
  camExcusedBlock(14)=1
 Else
  If Ghosted(3)=1
   EntityAlpha FindChild(arena,"Wall01"),1
   EntityAlpha FindChild(arena,"Wall10"),1
   EntityAlpha FindChild(arena,"Gorilla"),1
   Ghosted(3)=0
  EndIf
 EndIf
 ;office wall
 If ((camX#>-39 And CurrX#(camFoc)<-39) Or (camX#<-39 And CurrX#(camFoc)>-39))
  If Ghosted(4)=0
   EntityAlpha FindChild(arena,"Wall09"),0.4
   Ghosted(4)=1
  EndIf
  camExcusedBlock(21)=1
  camExcusedBlock(22)=1
  camExcusedBlock(23)=1
 Else
  If Ghosted(4)=1
   EntityAlpha FindChild(arena,"Wall09"),1
   Ghosted(4)=0
  EndIf
 EndIf
 ;locker wall
 If ((camX#>153 And CurrX#(camFoc)<153) Or (camX#<153 And CurrX#(camFoc)>153))
  If Ghosted(5)=0
   EntityAlpha FindChild(arena,"Wall08"),0.4
   Ghosted(5)=1
  EndIf
  camExcusedBlock(24)=1
  camExcusedBlock(25)=1
  camExcusedBlock(26)=1
 Else
  If Ghosted(5)=1
   EntityAlpha FindChild(arena,"Wall08"),1
   Ghosted(5)=0
  EndIf
 EndIf
 ;backstage ceiling
 If camY#>100
  If Ghosted(6)=0 Then EntityAlpha FindChild(arena,"BackRoof"),0.1 : Ghosted(6)=1
 Else
  If Ghosted(6)=1 Then EntityAlpha FindChild(arena,"BackRoof"),1 : Ghosted(6)=0
 EndIf
 ;arena ceiling
 If camY#>200
  If Ghosted(7)=0 Then EntityAlpha FindChild(arena,"Ceiling"),0.1 : Ghosted(7)=1
 Else
  If Ghosted(7)=1 Then EntityAlpha FindChild(arena,"Ceiling"),1 : Ghosted(7)=0
 EndIf
 ;cage wall
 If arenaCage>0
  If camZ#<wBlockZ1#(1)+10 And CurrZ#(cyc)>wBlockZ1#(1)+10
   If Ghosted(8)=0 Then EntityAlpha FindChild(cage,"Cage03"),0.4 : Ghosted(8)=1
  Else
   If Ghosted(8)=1 Then EntityAlpha FindChild(cage,"Cage03"),1 : Ghosted(8)=0
  EndIf
 EndIf
End Function

;PRODUCE VARIANT SOUND
Function ProduceSound(sound,pitch,vol#)
 p1=pitch-(pitch/8)
 p2=pitch+(pitch/12)
 If pitch=44000
  If p1<41000 Then p1=41000
  If p2>45500 Then p2=45500
 EndIf
 pitcher=Rnd(p1,p2)
 If vol#=0 Then vol#=Rnd(0.4,1.2)
 ;If pZ#(camFoc)>550 And camZ#<450 Then vol#=0.1
 ;If pZ#(camFoc)<450 And camZ#>550 Then vol#=0.1
 If sound>0
  SoundPitch sound,pitcher
  SoundVolume sound,vol#
  PlaySound sound
  ;reset
  SoundPitch sound,pitch
  SoundVolume sound,1
 EndIf
End Function

;CROWD POP SOUND!
Function Pop(cyc,sound,vol#)
 If cyc>0
  If sound=2 Or sound=3 Then sound=2+pHeel(cyc)
  If pHeel(cyc)=1 And sound=7 Then sound=3
 EndIf
 If vol#=0 Then vol#=Rnd(0.5,1.1) 
 If pZ#(cyc)>450 And camZ#<450 Then vol#=0.15
 If pZ#(cyc)<450 And camZ#>450 Then vol#=0.1
 If cyc>0 And matchState<>2
  popper#=Float(pPop(cyc))/90 
  randy=Rnd(0,1)
  If (randy=0 Or matchState=1) And vol#>popper# Then vol#=popper#
 EndIf
 If vol#>crowdVolMax# Then vol#=crowdVolMax#
 SoundVolume sCrowd(sound),vol#
 ;SoundPitch sCrowd(sound),pCrowd# 
 If arenaCrowd>0 Then PlaySound sCrowd(sound)
End Function

;MATCH ANALYSIS
Function MatchAnalysis()
 ;find wrestler with best health
 matchLeader=0 : hi=0
 For cyc=1 To no_wrestlers
  If pJob(cyc)=0 And pEliminated(cyc)=0 And pHealth(cyc)>hi Then matchLeader=cyc : hi=pHealth(cyc)
 Next
 ;FIND WINNERS
 ;first fall wins
 If matchType=1
  For cyc=1 To no_plays
   If pJob(cyc)=0 And pFalls(cyc)=>1 Then DeclareWinner(cyc)
  Next
 EndIf
 ;best of three
 If matchType=2
  For cyc=1 To no_plays
   If pJob(cyc)=0 And matchTeams=<0 And pFalls(cyc)=>2 Then DeclareWinner(cyc)
   If pJob(cyc)=0 And matchTeams>0 And tmFalls(pTeam(cyc))=>2 Then DeclareWinner(cyc)
  Next
 EndIf
 ;ironman
 If matchType=3
  matchLeader=0 : hi=0
  For cyc=1 To no_plays
   If pJob(cyc)=0 
    If matchTeams=<0 And pFalls(cyc)>hi Then matchLeader=cyc : hi=pFalls(cyc)
    If matchTeams>0 And tmFalls(pTeam(cyc))>hi Then matchLeader=cyc : hi=tmFalls(pTeam(cyc))
    If matchTeams=<0 And matchLeader<>cyc And pFalls(cyc)=pFalls(matchLeader) Then matchLeader=0 ;negate
    If matchTeams>0 And pTeam(matchLeader)<>pTeam(cyc) And tmFalls(pTeam(cyc))=tmFalls(pTeam(matchLeader)) Then matchLeader=0 ;negate
   EndIf
  Next
  If matchMins=matchTimeLim And matchLeader>0 Then DeclareWinner(matchLeader)
 EndIf
 ;last fall wins (24/7)
 If matchType=4
  matchLeader=matchWinner
  If matchMins=matchTimeLim And matchWinner>0 Then DeclareWinner(matchWinner)
 EndIf
 ;elimination
 If matchType=5
  matchRemaining=0 : matchSurvivor=0
  tmRemaining(1)=0 : tmRemaining(2)=0
  For cyc=1 To no_wrestlers
   If pEliminated(cyc)=0
    matchRemaining=matchRemaining+1 : matchSurvivor=cyc
    tmRemaining(pTeam(cyc))=tmRemaining(pTeam(cyc))+1
   EndIf
  Next
  If matchTeams=<0 And matchRemaining=1 Then DeclareWinner(matchSurvivor)
  If matchTeams>0 And (tmRemaining(1)=0 Or tmRemaining(2)=0) Then DeclareWinner(matchSurvivor)
 EndIf
 ;time out
 If matchMins=matchTimeLim And matchTimeLim>0 
  PlaySound sBell : matchState=4 : matchSecs=0
  If matchWinner=0 Then Pop(0,9,0)
 EndIf
End Function

;DECLARE WINNER
Function DeclareWinner(cyc)
 matchState=4 : matchWinner=cyc : camFoc=cyc : camType=1
 Pop(cyc,2,1) : crowdVolT#=crowdVolMax#
 PlayTheme(pChar(cyc))
 pIntensity(cyc)=1000 : CauseChaos(1000)
 If pReady(cyc)=1 Then pOldAnim(cyc)=pAnim(cyc) : pAnim(cyc)=82 : pAnimTim(cyc)=0
 ;belt changes hands?
 If matchWinStyle>0 And matchOfficial=1
  If matchChamps=2 Then fedChampWorld(fed)=pChar(matchWinner)
  If matchChamps=3 Then fedChampInter(fed)=pChar(matchWinner)
  If matchChamps=4 
   fedChampTag1(fed)=pChar(matchWinner)
   fedChampTag2(fed)=pChar(matchWinner)
   For checker=1 To no_wrestlers  
    If pTeam(checker)=pTeam(matchWinner) And checker<>matchWinner Then fedChampTag2(fed)=pChar(checker)
   Next
  EndIf
 EndIf
 ;hair vs hair!
 If matchChamps=5
  Pop(0,8,1) : Pop(0,9,1)
  For count=1 To no_wrestlers
   If count<>matchWinner
    pDazeTim(count)=500 
    charHairStyle(pChar(count),1)=0
    charHairStyle(pChar(count),2)=0
    charHairStyle(pChar(count),3)=0
    For h=1 To no_hairLimbs
     EntityAlpha FindChild(p(count),textHairLimb$(h)),0
    Next 
   EndIf
  Next
 EndIf
End Function

;PLAY THEME
Function PlayTheme(char)
 If charTheme(char)=<no_themes
  LoopSound sTheme(charTheme(char))
  chTheme=PlaySound(sTheme(charTheme(char)))
  ChannelPitch chTheme,charThemePitch(char)
 Else 
  chTheme=PlayCDTrack(charTheme(char)-no_themes,2)
 EndIf
 chThemeVol#=1 : ChannelVolume chTheme,chThemeVol#
End Function

;DRAW NAME LINE
Function DrawNameLine(cyc,x,y)
 ;coloured lines
 Color 50,0,0 : Line rX#(x),rY#(y),rX#(610),rY#(y)
 Color 130,0,0 : Line rX#(x),rY#(y+1),rX#(610),rY#(y+1)
 Color 180,180,180 : Line rX#(x),rY#(y+2),rX#(610),rY#(y+2)
 Color 0,0,130 : Line rX#(x),rY#(y+4),rX#(610),rY#(y+4)
 ;wrestler
 SetFont font4
 If matchTeams>0 Then affix$="'s Team" Else affix$=""
 ;If matchState<4 And matchTeams=<0 And pManager(cyc)>0 Then affix$=" (w/ "+charName$(pManager(cyc))+")"
 If matchState=4
  If matchTeams>0 Then affix$="'s Team Wins!" Else affix$=" Wins!"
 EndIf
 If matchState=4 And cyc=0 Then lead$="Nobody won this contest..." : affix$="" Else lead$=pName$(cyc)
 OutlineStraightS(lead$+affix$,rX#(x+5),rY#(y-14),100,100,150,255,255,255) 
 If cyc>0 Then DrawImageRect charPhoto(pChar(cyc)),rX#(590),rY#(y+5),0,0,70,55
 ;manager reference
 If matchState<4 And matchTeams=<0 And pManager(cyc)>0
  adder=StringWidth(pName$(cyc))+7
  SetFont font1
  OutlineStraight("(w/ "+charName$(pManager(cyc))+")",rX#((x+5)+adder),rY#(y-9),50,50,70,200,200,215)  
 EndIf 
 ;title references
 belter=0 : belty$=""
 If pChar(cyc)=fedChampTag1(fed) Or pChar(cyc)=fedChampTag2(fed)
  belter=3
  If matchTeams>0 Then belty$="Tag Champions" Else belty$="Tag Champion"
  If matchState=4 And pChar(cyc)<>oldChampTag1 And pChar(cyc)<>oldChampTag2 Then belty$="NEW Tag Champions!"
 EndIf
 If pChar(cyc)=fedChampInter(fed)
  belter=2 : belty$="Inter Champion"
  If matchState=4 And pChar(cyc)<>oldChampInter Then belty$="NEW Inter Champion!"
 EndIf
 If pChar(cyc)=fedChampWorld(fed) 
  belter=1 : belty$="World Champion"
  If matchState=4 And pChar(cyc)<>oldChampWorld Then belty$="NEW World Champion!"
 EndIf
 If belter>0 And cyc>0
  SetFont font1 : DrawImage gBeltIcon(belter),rX#(x+92),rY#(y+13)
  If Left$(belty$,3)="NEW" Then r=255 : g=Rnd(120,220) : b=0 Else r=0 : g=110 : b=220 
  OutlineStraight(belty$,rX#(x+132),rY#(y+13),0,0,80,r,g,b)
 EndIf
End Function