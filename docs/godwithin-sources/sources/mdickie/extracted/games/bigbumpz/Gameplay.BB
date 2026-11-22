;-------------------------------------------------------------------------
;////////////////////////////// BIG BUMPZ ////////////////////////////////
;-------------------------------------------------------------------------
;~~~~~~~~~~~~~~~~~~~~~ Copyright © Mat Dickie 2003 ~~~~~~~~~~~~~~~~~~~~~~~
;~~~~~~~~~~ This program may not be re-released under any other ~~~~~~~~~~
;~~~~~~~ identity or sold commercially without express permission. ~~~~~~~
;~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

AppTitle "Big Bumpz"
Graphics3D 800,600,16,1
AutoMidHandle True
SeedRnd(MilliSecs()) 
SetBuffer BackBuffer()
Global chSong
Global sSong=LoadSound("sfx/theme.wav")

;FONTS
Global font1=LoadFont("helvetica",15,1,0,0)
Global font2=LoadFont("helvetica",20,1,0,0)
Global font3=LoadFont("helvetica",25,1,0,0)
Global font4=LoadFont("helvetica",50,1,0,0)

;//////////////////////////////// INTRO /////////////////////////////////////
Global gBumpZTile=LoadImage("gfx\tile.bmp")
Global gMDickie1=LoadImage("gfx\mdlogo.bmp")
MaskImage gMDickie1,255,0,255
Global gMDickie3=LoadImage("gfx\mdlogo3.bmp")
MaskImage gMDickie3,255,0,255
Global gTable1=LoadImage("gfx\table1.bmp")
MaskImage gTable1,255,0,255
Global gTable2=LoadImage("gfx\table2.bmp")
MaskImage gTable2,255,0,255
Global gTable3=LoadImage("gfx\table3.bmp")
MaskImage gTable3,255,0,255
Global gBumper1=LoadImage("gfx\bumper1.bmp")
MaskImage gBumper1,255,0,255
Global gBumper2=LoadImage("gfx\bumper2.bmp")
MaskImage gBumper2,255,0,255
Global gWarning=LoadImage("gfx\warning.jpg")
Global sTable=LoadSound("sfx/wood.wav")
Global sImpact=LoadSound("sfx/fall.wav")
Global sOw=LoadSound("sfx/pain3.wav")
Global sBing=LoadSound("sfx/menu3.wav")
Intro()
;function
Function Intro()
 period=1000/30
 time=MilliSecs()-period
 tableframe=1 : mdframe=1 : mdX#=900 : mdY#=-100 : mdlanded=0
 bumpframe=1 : bumpX#=900 : bumpY#=-100 : bumplanded=0
 introtim=0 : frame=0
While introgo=0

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
	
    introtim=introtim+1
	If introtim>20 
	 If KeyDown(1) Or KeyDown(28) Or JoyDown(1)
	  If introtim<200 Then introtim=200
	  If introtim=>220 Then introgo=1
	 EndIf
	EndIf
	
	If introtim=220 Then PlaySound sBing
	;md fall
	If introtim>300
	 If mdlanded=0 Then mdX#=mdX#-15.4
	 mdY#=mdY#+12
	 If mdY#>280
	  mdY#=300 : tableframe=2 : mdframe=2
	  If mdlanded=0 Then PlaySound sTable : mdrocker=7 : mdlanded=1
	 EndIf
	EndIf
	;md rock
	mdrocker=mdrocker-1
	If mdrocker<0 Then mdrocker=0
	If mdrocker>0
	 If mdrocker=>4 And mdrocker=<7 Then mdY#=mdY#-4 : mdX#=mdX#-2
	 If mdrocker=>1 And mdrocker=<3 Then mdY#=mdY#+3 : mdX#=mdX#+2
	EndIf
	;bumper fall
	If introtim>400
	 If bumplanded=0 Then bumpX#=bumpX#-10
	 bumpY#=bumpY#+8
	 If bumpY#>233
	  bumpY#=233 : bumpframe=2
	  If bumplanded=0 Then PlaySound sImpact : PlaySound sOw : bumprocker=7 : bumplanded=1
	 EndIf
	EndIf
	;bump rock
	bumprocker=bumprocker-1
	If bumprocker<0 Then bumprocker=0
	If bumprocker>0
	 If bumprocker=>4 And bumprocker=<7 Then bumpY#=bumpY#-4 : bumpX#=bumpX#-2
	 If bumprocker=>1 And bumprocker=<3 Then bumpY#=bumpY#+3 : bumpX#=bumpX#+2 : bumpframe=1
	EndIf
	
	If introtim>465 Then introgo=1
	
	
UpdateWorld
Next
RenderWorld tween#

;DISPLAY
TileImage gBumpzTile
If introtim>220
 If tableframe=1 Then DrawImage gTable1,400,330 Else DrawImage gTable2,390,330
 If mdframe=1 Then DrawImage gMDickie3,mdX#,mdY# Else DrawImage gMDickie1,mdX#,mdY#
 If bumpframe=1 Then DrawImage gBumper1,bumpX#,bumpY# Else DrawImage gBumper2,bumpX#,bumpY#
 If tableframe=2 Then DrawImage gTable3,410,330
EndIf
;warning
If introtim<200
 DrawImage gWarning,400,250
 SetFont font3
 Color 255,255,255
 Text 400,480,"The wrestlers portrayed in this game",1,1
 Text 400,507,"are highly trained 3D models.",1,1
 Color 200,0,0
 Text 400,545,"DO NOT ATTEMPT TO IMITATE THEIR ACTIONS!",1,1
EndIf
;loading
If introgo=1
  SetFont font3
  Color 255,155,0
  Text 400,480,"Loading",1,1
  SetFont font1 : Color 255,255,255
  Text 400,500,"Please wait...",1,1
EndIf

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()

Wend
FreeImage gWarning
FreeImage gMDickie3
FreeImage gTable1
FreeImage gTable2
FreeImage gTable3
FreeImage gBumper1
FreeImage gBumper2
FreeSound sTable
FreeSound sImpact
FreeSound sOw
FreeSound sBing
End Function

;THEME
LoopSound sSong
chSong=PlaySound(sSong)

;INCLUDES
Include "values.bb"
Include "create.bb"
Include "menus.bb"
Include "moves.bb"
Include "anims.bb"
Include "promos.bb"

;READ SAVED DATA
RestoreData()

;------------ MAIN LOOP (Destiny Provider) -----------------
Global screen=1
Repeat
 If screen=1 Then Titles()
 If screen=2 Then Hospital()
 If screen=3 Then Create()
 If screen=4 Then Main()
 If screen=5 Then Options()
 If screen=6 Then Redefine()
 If screen=7 Then ModeSetup()
 If screen=8 Then CharSelect()
 If screen=9 Then ArenaSetup()
 If screen=10 Then StoryMode()
 If screen=11 Then StorySlot()
 If screen=12 Then Credits()
Until screen=0
End 

;////////////////////// 10. MAIN /////////////////////////////
Function Main()
;LOADING
Loading(0)
SetFont font1 : Color 255,255,255
Text 400,500,"Building world...",1,1
Flip

;CAMERAS & LIGHTS
camPivot=CreatePivot()
cam=CreateCamera()
CameraViewport cam,0,0,GraphicsWidth(),GraphicsHeight()
CameraRange cam,1,2000

;light
AmbientLight 120,120,120
light=CreateLight(1)
lightPivot=CreatePivot()

;WORLD
;bbbbbbbbbb STAGES bbbbbbbbbbbbbbbbbbb
;1. WRESTLING RING
If stage=1
 LoadArena()
 sStep1=sStepSoft : sStep2=sStepGravel
 ;data
 no_blocks=2 : lGround#=2 : lPlatform#=26
 lEdge#=72 : lRunEdge#=52
 lDist1#=105 : lDist2#=130
 lPlatLeft#=17 : lPlatRight#=121
 lPlatTop#=52 : lPlatBot#=-55
 lFloorLeft#=-56 : lFloorRight#=207
 lFloorTop#=300 : lFloorBot#=-161
 ;ring
 BlockX1#(1)=-8
 BlockX2#(1)=147
 BlockZ1#(1)=-77
 BlockZ2#(1)=77
 BlockY1#(1)=0
 BlockY2#(1)=26
 BlockCam(1)=1
 ;entrance
 BlockX1#(2)=35
 BlockX2#(2)=102
 BlockZ1#(2)=293
 BlockZ2#(2)=310
 BlockY1#(2)=0
 BlockY2#(2)=97
 BlockCam(2)=1
EndIf
;2. ENTRANCE WAY
If stage=2
 LoadArena()
 sStep1=sStepMetal : sStep2=sStepGravel
 ;data
 no_blocks=2 : lGround#=2 : lPlatform#=97
 lEdge#=-290 : lRunEdge#=-292
 lDist1#=-230 : lDist2#=-220
 lPlatLeft#=-109 : lPlatRight#=-31
 lPlatTop#=-292 : lPlatBot#=-319
 lFloorLeft#=-204 : lFloorRight#=56
 lFloorTop#=160 : lFloorBot#=-298 
 ;entrance
 BlockX1#(1)=-102
 BlockX2#(1)=-36
 BlockZ1#(1)=-310
 BlockZ2#(1)=-288
 BlockY1#(1)=0
 BlockY2#(1)=97
 BlockCam(1)=1
 ;ring
 BlockX1#(2)=-146
 BlockX2#(2)=8
 BlockZ1#(2)=-76
 BlockZ2#(2)=79
 BlockY1#(2)=0
 BlockY2#(2)=26
 BlockCam(2)=1
EndIf
;3. STEEL CAGE
If stage=3
 LoadArena()
 sStep1=sStepMetal : sStep2=sStepGravel
 ;cage
 cage=LoadAnimMesh("world/cage/cage.3ds")
 RotateEntity cage,0,-90,0
 cage01=FindChild(cage,"Cage01")
 cage02=FindChild(cage,"Cage02")
 cage03=FindChild(cage,"Cage03")
 cage04=FindChild(cage,"Cage04")
 cage05=FindChild(cage,"Cage05")
 EntityTexture cage01,tCage
 EntityTexture cage02,tCage
 EntityTexture cage03,tCage
 EntityTexture cage04,tCage
 EntityTexture cage05,tCage
 ;data
 no_blocks=2 : lGround#=2 : lPlatform#=102
 lEdge#=112 : lRunEdge#=112
 lDist1#=180 : lDist2#=230
 lPlatLeft#=-33 : lPlatRight#=171
 lPlatTop#=112 : lPlatBot#=-113
 lFloorLeft#=-56 : lFloorRight#=207
 lFloorTop#=300 : lFloorBot#=-161
 ;cage
 BlockX1#(1)=-41
 BlockX2#(1)=181
 BlockZ1#(1)=-121
 BlockZ2#(1)=118
 BlockY1#(1)=0
 BlockY2#(1)=102
 BlockCam(1)=0
 ;entrance
 BlockX1#(2)=35
 BlockX2#(2)=102
 BlockZ1#(2)=293
 BlockZ2#(2)=310
 BlockY1#(2)=0
 BlockY2#(2)=97
 BlockCam(2)=1
EndIf
;4. CITY
If stage=4
 ;model
 arena=LoadAnimMesh("world/city/city.3ds")
 videoScreen=FindChild(arena,"Screen")
 RotateEntity arena,0,180,0
 EntityOrder arena,9
 EntityTexture FindChild(arena,"Wire"),tCage
 LoadOutAmb()
 ;detail
 If optDetail=0
  EntityAlpha FindChild(arena,"Box03"),0
  For count=12 To 16
   EntityAlpha FindChild(arena,"Box"+count),0
  Next
 EndIf
 ;data
 no_blocks=4 : lGround#=5 : lPlatform#=248
 lEdge#=23 : lRunEdge#=23
 lDist1#=90 : lDist2#=140
 lPlatLeft#=-49 : lPlatRight#=68
 lPlatTop#=23 : lPlatBot#=-53
 lFloorLeft#=-353 : lFloorRight#=348
 lFloorTop#=265 : lFloorBot#=-494
 ;sound
 sAmb=sCity : optCrowd=0 : optVideo=1
 sStep1=sStepGravel : sStep2=sStepGravel
 ;sky scraper
 BlockX1#(1)=-60
 BlockX2#(1)=81
 BlockZ1#(1)=-61
 BlockZ2#(1)=28
 BlockY1#(1)=0
 BlockY2#(1)=248
 BlockCam(1)=1
 ;fence
 BlockX1#(2)=-137
 BlockX2#(2)=350
 BlockZ1#(2)=-164
 BlockZ2#(2)=-146
 BlockY1#(2)=0
 BlockY2#(2)=60
 BlockCam(2)=0
 ;building
 BlockX1#(3)=270
 BlockX2#(3)=350
 BlockZ1#(3)=-354
 BlockZ2#(3)=-218
 BlockY1#(3)=0
 BlockY2#(3)=100
 BlockCam(3)=1
 ;dumpster
 BlockX1#(4)=327
 BlockX2#(4)=350
 BlockZ1#(4)=-494
 BlockZ2#(4)=-449
 BlockY1#(4)=0
 BlockY2#(4)=30
 BlockCam(4)=1
EndIf
;5. STREETS
If stage=5
 ;model
 arena=LoadAnimMesh("world/city/city.3ds")
 videoScreen=FindChild(arena,"Screen")
 RotateEntity arena,0,270,0
 EntityOrder arena,9
 EntityTexture FindChild(arena,"Wire"),tCage
 LoadOutAmb()
 ;detail
 If optDetail=0
  EntityAlpha FindChild(arena,"Box03"),0
  For count=12 To 16
   EntityAlpha FindChild(arena,"Box"+count),0
  Next
 EndIf
 ;data
 no_blocks=7 : lGround#=5 : lPlatform#=61
 lEdge#=-362 : lRunEdge#=-362
 lDist1#=90 : lDist2#=140
 lPlatLeft#=-20 : lPlatRight#=494
 lPlatTop#=-362 : lPlatBot#=-372
 lFloorLeft#=-268 : lFloorRight#=494
 lFloorTop#=352 : lFloorBot#=-500
 ;sound
 sAmb=sCity : optCrowd=0 : optVideo=1
 sStep1=sStepGravel : sStep2=sStepGravel
 ;wall
 BlockX1#(1)=-31
 BlockX2#(1)=500
 BlockZ1#(1)=-380
 BlockZ2#(1)=-355
 BlockY1#(1)=0
 BlockY2#(1)=61
 BlockCam(1)=1 
 ;fence
 BlockX1#(2)=145
 BlockX2#(2)=160
 BlockZ1#(2)=-137
 BlockZ2#(2)=355
 BlockY1#(2)=0
 BlockY2#(2)=60
 BlockCam(2)=0
 ;stairway
 BlockX1#(3)=-270
 BlockX2#(3)=-187
 BlockZ1#(3)=-410
 BlockZ2#(3)=-356
 BlockY1#(3)=0
 BlockY2#(3)=20
 BlockCam(3)=0
 ;sky scraper
 BlockX1#(4)=-31
 BlockX2#(4)=64
 BlockZ1#(4)=-62
 BlockZ2#(4)=82
 BlockY1#(4)=0
 BlockY2#(4)=248
 BlockCam(4)=1
 ;building
 BlockX1#(5)=216
 BlockX2#(5)=356
 BlockZ1#(5)=271
 BlockZ2#(5)=355
 BlockY1#(5)=0
 BlockY2#(5)=100
 BlockCam(5)=1
 ;dumpster front
 BlockX1#(6)=449
 BlockX2#(6)=500
 BlockZ1#(6)=325
 BlockZ2#(6)=355
 BlockY1#(6)=0
 BlockY2#(6)=30
 BlockCam(6)=1
 ;dumpster back
 BlockX1#(7)=464
 BlockX2#(7)=500
 BlockZ1#(7)=-425
 BlockZ2#(7)=-375
 BlockY1#(7)=0
 BlockY2#(7)=30
 BlockCam(7)=1
EndIf
;6. HOUSE
If stage=6
 ;model
 arena=LoadAnimMesh("world/backyard/backyard.3ds")
 RotateEntity arena,0,180,0
 EntityOrder arena,9
 LoadOutAmb()
 sStep1=sStepSoft : sStep2=sStepGravel
 ;detail
 If optDetail=0
  EntityAlpha FindChild(arena,"Box75"),0
  EntityAlpha FindChild(arena,"Box31"),0
  EntityAlpha FindChild(arena,"Box42"),0
  EntityAlpha FindChild(arena,"Box43"),0
  EntityAlpha FindChild(arena,"Box44"),0
  EntityAlpha FindChild(arena,"Box46"),0
  For count=62 To 73
   EntityAlpha FindChild(arena,"Box"+count),0
  Next
  For count=34 To 41
   EntityAlpha FindChild(arena,"Box"+count),0
  Next
 EndIf
 ;data
 no_blocks=2 : lGround#=3 : lPlatform#=95
 lEdge#=98 : lRunEdge#=98
 lDist1#=160 : lDist2#=200
 lPlatLeft#=-15 : lPlatRight#=108
 lPlatTop#=98 : lPlatBot#=1
 lFloorLeft#=-108 : lFloorRight#=173
 lFloorTop#=629 : lFloorBot#=-90
 ;sound
 sAmb=sCity : optCrowd=0 : optVideo=0
 ;house
 BlockX1#(1)=-110
 BlockX2#(1)=116
 BlockZ1#(1)=-95
 BlockZ2#(1)=104
 BlockY1#(1)=0
 BlockY2#(1)=95
 BlockCam(1)=1
 ;extension
 BlockX1#(2)=-110
 BlockX2#(2)=-15
 BlockZ1#(2)=-95
 BlockZ2#(2)=179
 BlockY1#(2)=0
 BlockY2#(2)=95
 BlockCam(2)=1
EndIf
;7. GARDEN
If stage=7
 ;model
 arena=LoadAnimMesh("world/backyard/backyard.3ds")
 RotateEntity arena,0,0,0
 EntityOrder arena,9
 LoadOutAmb()
 ;detail
 If optDetail=0
  EntityAlpha FindChild(arena,"Box75"),0
  EntityAlpha FindChild(arena,"Box31"),0
  EntityAlpha FindChild(arena,"Box42"),0
  EntityAlpha FindChild(arena,"Box43"),0
  EntityAlpha FindChild(arena,"Box44"),0
  EntityAlpha FindChild(arena,"Box46"),0
  For count=62 To 73
   EntityAlpha FindChild(arena,"Box"+count),0
  Next
  For count=34 To 41
   EntityAlpha FindChild(arena,"Box"+count),0
  Next
 EndIf
 ;data
 no_blocks=3 : lGround#=3 : lPlatform#=34
 lEdge#=-637 : lRunEdge#=-637
 lDist1#=160 : lDist2#=200
 lPlatLeft#=-169 : lPlatRight#=102
 lPlatTop#=-637 : lPlatBot#=-643
 lFloorLeft#=-174 : lFloorRight#=108
 lFloorTop#=92 : lFloorBot#=-650
 ;sound
 sAmb=sCity : optCrowd=0 : optVideo=0
 sStep1=sStepSoft : sStep2=sStepGravel
 ;fence
 BlockX1#(1)=-176
 BlockX2#(1)=112
 BlockZ1#(1)=-650
 BlockZ2#(1)=-630
 BlockY1#(1)=0
 BlockY2#(1)=34
 BlockCam(1)=1
 ;extension
 BlockX1#(2)=15
 BlockX2#(2)=110
 BlockZ1#(2)=-177
 BlockZ2#(2)=95
 BlockY1#(2)=0
 BlockY2#(2)=95
 BlockCam(2)=1
 ;house
 BlockX1#(3)=-117
 BlockX2#(3)=110
 BlockZ1#(3)=-105
 BlockZ2#(3)=95
 BlockY1#(3)=0
 BlockY2#(3)=95
 BlockCam(3)=1
EndIf
;8. Bar
If stage=8
 arena=LoadAnimMesh("world/bar/bar.3ds")
 RotateEntity arena,0,180,0
 EntityOrder arena,9
 videoScreen=FindChild(arena,"Screen02")
 ;crowd and bottles
 For count=1 To 4
   randy=Rnd(1,4)
   If randy=1 Then crowder=crowder1
   If randy=2 Then crowder=crowder2
   If randy=3 Then crowder=crowder3
   If randy=4 Then crowder=crowder4
   EntityTexture FindChild(arena,"Crowder0"+count),crowder
   If optDetail=0 Then EntityAlpha FindChild(arena,"Crowder0"+count),0
 Next
 For count=1 To 7
   EntityAlpha FindChild(arena,"Bottle0"+count),0.7 
   If optDetail=0 Then EntityAlpha FindChild(arena,"Bottle0"+count),0
 Next
 ;atmos
 If optAtmos=0 Then AmbientLight 120,120,120 : optDisco=0
 If optAtmos=1 Then AmbientLight 20,20,100 : optDisco=0
 If optAtmos=2 Then AmbientLight Rnd(0,155),Rnd(0,155),Rnd(0,155) : optDisco=1
 ;data
 no_blocks=7 : lGround#=1 : lPlatform#=22
 lEdge#=-127 : lRunEdge#=-127
 lDist1#=-75 : lDist2#=-35
 lPlatLeft#=-117 : lPlatRight#=108
 lPlatTop#=-127 : lPlatBot#=-251
 lFloorLeft#=-117 : lFloorRight#=398
 lFloorTop#=294 : lFloorBot#=-251
 ;sound
 sAmb=sBar : optCrowd=1 : optVideo=1
 sCrowd1=sCheer2 : sCrowd2=sBoo2
 sStep1=sStepSoft : sStep2=sStepSoft
 ;bar
 BlockX1#(1)=-120
 BlockX2#(1)=116
 BlockZ1#(1)=-253
 BlockZ2#(1)=-122
 BlockY1#(1)=0
 BlockY2#(1)=22
 BlockCam(1)=1
 ;bar rails
 BlockX1#(2)=128
 BlockX2#(2)=144
 BlockZ1#(2)=-253
 BlockZ2#(2)=-85
 BlockY1#(2)=0
 BlockY2#(2)=25
 BlockCam(2)=1
 ;stage rails
 BlockX1#(3)=128
 BlockX2#(3)=144
 BlockZ1#(3)=34
 BlockZ2#(3)=296
 BlockY1#(3)=0
 BlockY2#(3)=25
 BlockCam(3)=1
 ;stage
 BlockX1#(4)=144
 BlockX2#(4)=400
 BlockZ1#(4)=150
 BlockZ2#(4)=296
 BlockY1#(4)=0
 BlockY2#(4)=19
 BlockCam(4)=1
 ;bar block
 BlockX1#(5)=-119
 BlockX2#(5)=81
 BlockZ1#(5)=-253
 BlockZ2#(5)=-161
 BlockY1#(5)=0
 BlockY2#(5)=25
 BlockCam(5)=0
 ;till 1
 BlockX1#(6)=-49
 BlockX2#(6)=-26
 BlockZ1#(6)=-162
 BlockZ2#(6)=-143
 BlockY1#(6)=0
 BlockY2#(6)=25
 BlockCam(6)=0
 ;till 2
 BlockX1#(7)=51
 BlockX2#(7)=73
 BlockZ1#(7)=-162
 BlockZ2#(7)=-143
 BlockY1#(7)=0
 BlockY2#(7)=25
 BlockCam(7)=0
EndIf
;9. Dance Floor
If stage=9
 arena=LoadAnimMesh("world/bar/bar.3ds")
 RotateEntity arena,0,0,0
 EntityOrder arena,9
 videoScreen=FindChild(arena,"Screen01")
 ;crowd and bottles
 For count=1 To 4
   randy=Rnd(1,4)
   If randy=1 Then crowder=crowder1
   If randy=2 Then crowder=crowder2
   If randy=3 Then crowder=crowder3
   If randy=4 Then crowder=crowder4
   EntityTexture FindChild(arena,"Crowder0"+count),crowder
   If optDetail=0 Then EntityAlpha FindChild(arena,"Crowder0"+count),0
 Next
 For count=1 To 7
   EntityAlpha FindChild(arena,"Bottle0"+count),0.7
   If optDetail=0 Then EntityAlpha FindChild(arena,"Bottle0"+count),0
 Next
 ;atmos
 If optAtmos=0 Then AmbientLight 120,120,120 : optDisco=0
 If optAtmos=1 Then AmbientLight 20,20,100 : optDisco=0
 If optAtmos=2 Then AmbientLight Rnd(0,155),Rnd(0,155),Rnd(0,155) : optDisco=1
 ;data
 no_blocks=4 : lGround#=1 : lPlatform#=19
 lEdge#=-158 : lRunEdge#=-158
 lDist1#=-90 : lDist2#=-60
 lPlatLeft#=-398 : lPlatRight#=-138
 lPlatTop#=-158 : lPlatBot#=-295
 lFloorLeft#=-398 : lFloorRight#=116
 lFloorTop#=250 : lFloorBot#=-295
 ;sound
 sAmb=sBar : optCrowd=1 : optVideo=1
 sCrowd1=sCheer2 : sCrowd2=sBoo2
 sStep1=sStepSoft : sStep2=sStepSoft
 ;stage
 BlockX1#(1)=-401
 BlockX2#(1)=-135
 BlockZ1#(1)=-297
 BlockZ2#(1)=-152
 BlockY1#(1)=0
 BlockY2#(1)=19
 BlockCam(1)=1
 ;stage rails
 BlockX1#(2)=-146
 BlockX2#(2)=-129
 BlockZ1#(2)=-297
 BlockZ2#(2)=-38
 BlockY1#(2)=0
 BlockY2#(2)=25
 BlockCam(2)=1
 ;bar rails
 BlockX1#(3)=-146
 BlockX2#(3)=-129
 BlockZ1#(3)=88
 BlockZ2#(3)=252
 BlockY1#(3)=0
 BlockY2#(3)=25
 BlockCam(3)=1
 ;bar
 BlockX1#(4)=-118
 BlockX2#(4)=118
 BlockZ1#(4)=121
 BlockZ2#(4)=252
 BlockY1#(4)=0
 BlockY2#(4)=22
 BlockCam(4)=1
EndIf
;10. Factory
If stage=10
 arena=LoadAnimMesh("world/factory/factory.3ds")
 RotateEntity arena,0,90,0
 EntityOrder arena,9
 EntityTexture FindChild(arena,"Wire01"),tCage
 EntityTexture FindChild(arena,"Wire02"),tCage
 ;detail
 If optDetail=0
  For count=1 To 20
    If count<10 Then EntityAlpha FindChild(arena,"Game0"+count),0 Else EntityAlpha FindChild(arena,"Game"+count),0
  Next
 EndIf
 ;atmos
 If optAtmos=0 Then AmbientLight 120,120,120 : optDisco=0
 If optAtmos=1 Then AmbientLight 20,20,100 : optDisco=0
 If optAtmos=2 Then AmbientLight Rnd(0,155),Rnd(0,155),Rnd(0,155) : optDisco=1
 ;data
 no_blocks=11 : lGround#=1 : lPlatform#=97
 lEdge#=-150 : lRunEdge#=-150
 lDist1#=-80 : lDist2#=-20
 lPlatLeft#=-83 : lPlatRight#=96
 lPlatTop#=-150 : lPlatBot#=-271
 lFloorLeft#=-275 : lFloorRight#=285
 lFloorTop#=263 : lFloorBot#=-271
 ;sound
 sAmb=sCity : optCrowd=0 : optVideo=0
 sStep1=sStepMetal : sStep2=sStepGravel
 ;stage
 BlockX1#(1)=-92
 BlockX2#(1)=105
 BlockZ1#(1)=-276
 BlockZ2#(1)=-143
 BlockY1#(1)=0
 BlockY2#(1)=97
 BlockCam(1)=1
 ;left fence
 BlockX1#(2)=-233
 BlockX2#(2)=-84
 BlockZ1#(2)=-193
 BlockZ2#(2)=-175
 BlockY1#(2)=0
 BlockY2#(2)=40
 BlockCam(2)=0
 ;right fence
 BlockX1#(3)=97
 BlockX2#(3)=246
 BlockZ1#(3)=-193
 BlockZ2#(3)=-175
 BlockY1#(3)=0
 BlockY2#(3)=40
 BlockCam(3)=0
 ;left dumpster
 BlockX1#(4)=-206
 BlockX2#(4)=-152
 BlockZ1#(4)=-220
 BlockZ2#(4)=-190
 BlockY1#(4)=0
 BlockY2#(4)=30
 BlockCam(4)=1
 ;right dumpster
 BlockX1#(5)=95
 BlockX2#(5)=136
 BlockZ1#(5)=-259
 BlockZ2#(5)=-205
 BlockY1#(5)=0
 BlockY2#(5)=30
 BlockCam(5)=1
 ;right chamber
 BlockX1#(6)=184
 BlockX2#(6)=287
 BlockZ1#(6)=50
 BlockZ2#(6)=116
 BlockY1#(6)=0
 BlockY2#(6)=35
 BlockCam(6)=1
 ;right belt
 BlockX1#(7)=-45
 BlockX2#(7)=190
 BlockZ1#(7)=59
 BlockZ2#(7)=104
 BlockY1#(7)=0
 BlockY2#(7)=20
 BlockCam(7)=1
 ;left chamber
 BlockX1#(8)=-280
 BlockX2#(8)=-171
 BlockZ1#(8)=149
 BlockZ2#(8)=215
 BlockY1#(8)=0
 BlockY2#(8)=35
 BlockCam(8)=1
 ;left belt
 BlockX1#(9)=-180
 BlockX2#(9)=57
 BlockZ1#(9)=158
 BlockZ2#(9)=203
 BlockY1#(9)=0
 BlockY2#(9)=20
 BlockCam(9)=1
 ;console
 BlockX1#(10)=-280
 BlockX2#(10)=-246
 BlockZ1#(10)=98
 BlockZ2#(10)=151
 BlockY1#(10)=0
 BlockY2#(10)=20
 BlockCam(10)=1
 ;chimney
 BlockX1#(11)=-12
 BlockX2#(11)=27
 BlockZ1#(11)=-280
 BlockZ2#(11)=-251
 BlockY1#(11)=0
 BlockY2#(11)=200
 BlockCam(11)=1
EndIf

;init ambience
StopChannel chSong
LoopSound sAmb
chAmb=PlaySound(sAmb)
vCrowd#=1 : vTCrowd#=0.6 
pCrowd#=8000 : pTCrowd#=7000 
ChannelVolume chAmb,vCrowd#

;iiiiiiiiiiiiiii ITEMS iiiiiiiiiiiiiiiiiiiiiiiiii
If no_items>0
For cyc=1 To no_items
 Loading(0)
 SetFont font1 : Color 255,255,255
 Text 400,500,"Loading items...",1,1
 Flip
 If itemSelection=-2 And cyc=<items_available Then iType(cyc)=cyc
 If itemSelection=-2 And cyc>items_available Then iType(cyc)=Rnd(1,items_available)
 If itemSelection=-1 Then iType(cyc)=Rnd(1,items_available)
 If itemSelection=0 Then GetStandardItems(cyc)
 If itemSelection>0 Then iType(cyc)=itemSelection 
 i(cyc)=LoadAnimMesh(iDir$(iType(cyc)))
 ScaleEntity i(cyc),.4,.4,.4
 ;find logical location
 iteration=0
 Repeat
  conflict=0
  If itemLayout=0 Then GetStandardLayout(cyc)
  If itemLayout=1 Then iX#(cyc)=Rnd(lPlatLeft#,lPlatRight#) : iZ#(cyc)=Rnd(lEdge#+10,lEdge#+100)
  If itemLayout=2 Then iX#(cyc)=Rnd(lFloorLeft#,lFloorRight#) : iZ#(cyc)=Rnd(lFloorBot#,lFloorTop#)
  For v=1 To no_blocks
	If iX#(cyc)<BlockX2#(v) And iX#(cyc)>BlockX1#(v) And iZ#(cyc)<BlockZ2#(v) And iZ#(cyc)>BlockZ1#(v) Then conflict=1
  Next
  For v=1 To cyc
   If iX#(cyc)<iX#(v)+iDimX#(iType(v)) And iX#(cyc)>iX#(v)-iDimX#(iType(v)) And iZ#(cyc)<iZ#(v)+iDimZ#(iType(v)) And iZ#(cyc)>iZ#(v)-iDimZ#(iType(v)) And cyc<>v And iBlockable(iType(v))=1 Then conflict=1
  Next
  iteration=iteration+1
  If iteration>10000 Then conflict=0
 Until conflict=0
 iY#(cyc)=lGround#
 iA#(cyc)=0 : iState(cyc)=0 : iFalling(cyc)=0 : iCrashed(cyc)=0
 iBase(cyc)=0 : iRider(cyc)=0 : iHumanRider(cyc)=0 : iBurning(cyc)=0
 ;special characteristics
 If iType(cyc)=3 ;ladder tone
  EntityColor FindChild(i(cyc),"Top"),120,120,120
  EntityColor FindChild(i(cyc),"Support01"),150,150,150 
  EntityColor FindChild(i(cyc),"Support02"),150,150,150
 EndIf
 If iType(cyc)=4 ;barbed wire mesh
  For count=1 To CountChildren(i(cyc))
   EntityTexture GetChild(i(cyc),count),tCage
  Next
 EndIf
 If iType(cyc)=7 Then EntityAlpha FindChild(i(cyc),"Glass"),0.3 ;glass pane
 If iType(cyc)=8 ;glass box
  For count=1 To CountChildren(i(cyc))
   EntityTexture GetChild(i(cyc),count),tGlass
   EntityAlpha GetChild(i(cyc),count),0.3
  Next
 EndIf
 If iType(cyc)=9 ;glass table
  For count=1 To 2
   EntityTexture FindChild(i(cyc),"Table0"+count),tGlass
   EntityAlpha FindChild(i(cyc),"Table0"+count),0.3
  Next
 EndIf
 If iType(cyc)=10 ;metal box
  For count=1 To CountChildren(i(cyc))
   EntityTexture GetChild(i(cyc),count),tMetal
  Next
 EndIf
 If iType(cyc)=11 ;metal table
  EntityTexture FindChild(i(cyc),"Table01"),tMetal
  EntityTexture FindChild(i(cyc),"Table02"),tMetal
 EndIf
Next
EndIf

;check for title
ChampLine=0
For cyc=1 To no_plays
 If game<>0 And game<>2 And pChar(cyc)=Champ And no_plays=>2 Then ChampLine=1
Next
OldChamp=Champ

;PPPPPPP PLAYER PPPPPPPPPPPPPP
LoadChars()
For cyc=1 To no_humans
 Loading(cyc)
 SetFont font1 : Color 255,255,255
 Text 400,500,"Loading wrestler "+cyc+" of "+no_humans,1,1
 Flip
 ;atts
 pJump1(cyc)=charJump1(pChar(cyc)) : pJump2(cyc)=charJump2(pChar(cyc)) : pJump3(cyc)=charJump3(pChar(cyc))
 ;models
 p(cyc)=LoadAnimMesh("model/body"+charModel(pChar(cyc))+".3ds");0
 LoadAnimSeq p(cyc),"model/stood01.3ds";1
 LoadAnimSeq p(cyc),"model/run01.3ds";2
 LoadAnimSeq p(cyc),"model/walk01.3ds";3
 If stage=1 Then LoadAnimSeq p(cyc),"model/climb_out.3ds" Else LoadAnimSeq p(cyc),"model/climb_off.3ds";4
 If stage=1 Then LoadAnimSeq p(cyc),"model/climb_in.3ds" Else LoadAnimSeq p(cyc),"model/climb_on.3ds";5
 LoadAnimSeq p(cyc),"model/climb_buckle.3ds";6
 LoadAnimSeq p(cyc),"model/perch.3ds";7
 LoadAnimSeq p(cyc),"model/jump01.3ds";8
 LoadAnimSeq p(cyc),mDir$(pJump1(cyc));9
 LoadAnimSeq p(cyc),"model/dead01.3ds";10
 LoadAnimSeq p(cyc),"model/getup.3ds";11
 LoadAnimSeq p(cyc),"model/dead02.3ds";12
 LoadAnimSeq p(cyc),"model/dead03.3ds";13
 LoadAnimSeq p(cyc),"model/carry.3ds";14
 LoadAnimSeq p(cyc),"model/drag.3ds";15
 LoadAnimSeq p(cyc),"model/hang.3ds";16
 LoadAnimSeq p(cyc),"model/climb.3ds";17
 LoadAnimSeq p(cyc),mDir$(pJump2(cyc));18
 LoadAnimSeq p(cyc),mDir$(pJump3(cyc));19
 LoadAnimSeq p(cyc),"model/hurt_stood.3ds";20
 LoadAnimSeq p(cyc),"model/hurt_walk.3ds";21
 LoadAnimSeq p(cyc),"model/crushed01.3ds";22
 LoadAnimSeq p(cyc),"model/crushed02.3ds";23
 LoadAnimSeq p(cyc),"model/carried.3ds";24
 LoadAnimSeq p(cyc),"model/pickup.3ds";25
 LoadAnimSeq p(cyc),"model/gesture01.3ds";26
 LoadAnimSeq p(cyc),"model/gesture02.3ds";27
 LoadAnimSeq p(cyc),"model/gesture03.3ds";28
 LoadAnimSeq p(cyc),"model/gesture04.3ds";29
 ScaleEntity p(cyc),.4,.4,.4
 Animate p(cyc),1,Rnd(0.1,0.5),1,0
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
 Next 
 ;find logical location
 iteration=0
 Repeat
  conflict=0
  If cyc=1 
   pX#(cyc)=Rnd(lPlatLeft#,lPlatRight#)
   pY#(cyc)=lPlatform#
   pZ#(cyc)=Rnd(lPlatBot#,lPlatTop#)
   pYA#(cyc)=0 : pInside(cyc)=1
   If stage=8 Then pZ#(cyc)=Rnd(-155,-122) 
  Else
   If cyc=<no_plays Then pX#(cyc)=Rnd(lPlatLeft#,lPlatRight#) : pZ#(cyc)=Rnd(lEdge#+10,lEdge#+100)
   If cyc>no_plays Then pX#(cyc)=Rnd(lFloorLeft#,lFloorRight#) : pZ#(cyc)=Rnd(lFloorBot#,lFloorTop#)
   pY#(cyc)=lGround#
   pYA#(cyc)=Rnd(0,360) : pInside(cyc)=0
  EndIf
  For v=1 To no_blocks
	If pX#(cyc)<BlockX2#(v) And pX#(cyc)>BlockX1#(v) And pZ#(cyc)<BlockZ2#(v) And pZ#(cyc)>BlockZ1#(v) Then conflict=1
  Next
  For v=1 To no_items
   If pX#(cyc)<iX#(v)+iDimX#(iType(v)) And pX#(cyc)>iX#(v)-iDimX#(iType(v)) And pZ#(cyc)<iZ#(v)+iDimZ#(iType(v)) And pZ#(cyc)>iZ#(v)-iDimZ#(iType(v)) And iBlockable(iType(v))=1 Then conflict=1
  Next
  For v=1 To cyc
   If pX#(cyc)<pX#(v)+HumanX# And pX#(cyc)>pX#(v)-HumanX# And pZ#(cyc)<pZ#(v)+HumanZ# And pZ#(cyc)>pZ#(v)-HumanZ# And cyc<>v Then conflict=1
  Next
  iteration=iteration+1
  If iteration>10000 Then conflict=0
 Until conflict=0
 ;init variables
 If game=0 Then pHealth(cyc)=999 Else pHealth(cyc)=100
 If game=3 Then pHealth(1)=storyHealth(slot)
 pScore(cyc)=0 : pSpeed#(cyc)=3
 TeamScoreA=0 : TeamScoreB=0
 pReady(cyc)=1 : pBloody(cyc)=0 : pState(cyc)=0 : pOldState(cyc)=0
 pAnim(cyc)=0 : pAnimTim(cyc)=0 : pSeated(cyc)=0
 pBase(cyc)=0 : pCarrying(cyc)=0 : pBurning(cyc)=0
 pCrashed(cyc)=0 : pFalling(cyc)=0 : pBase(cyc)=0
 pMovesHit(cyc)=0
Next
If pHealth(1)=<0 Then pHealth(1)=15

;PROMO ISSUES
actor=1 : no_actors=PromoCast(promo)
promotim=PromoLength(promo)
If promotim>0 
 pZ#(1)=lEdge#+120 : pY#(1)=lGround# : pInside(1)=0 : pYA#(1)=228
 If no_actors=>2 Then pX#(2)=pX#(1)+12 : pZ#(2)=pZ#(1)+2 : pY#(2)=pY#(1) : pYA#(2)=138
 If no_actors=3 Then pX#(3)=pX#(1)+25 : pZ#(3)=pZ#(1)-7 : pY#(3)=pY#(1) : pYA#(3)=100
 If game=3 And level=7 ;suicide level
  pX#(1)=lPlatLeft#+((lPlatRight#-lPlatLeft#)/2)
  pZ#(1)=lEdge#-10 : pY#(1)=lPlatform# : pInside(1)=1
  pX#(2)=-112: pZ#(2)=-38 : pY#(2)=lGround# : pYA#(2)=220
 EndIf
 If game=3 And level=8 ;entrance level
  pX#(1)=-70 : pZ#(1)=-285 : pY#(1)=lGround# : pYA#(1)=0 : pInside(1)=0
  pX#(2)=-70 : pZ#(2)=-50 : pY#(2)=26 : pYA#(2)=180 : actor=2
 EndIf
 camx#=pX#(actor)-15 : camy#=pY#(actor)+40 : camz#=pZ#(actor)-30
EndIf

;INIT GAME WORLD
If promotim=0 Then camx#=lFloorLeft#+5 : camy#=lPlatform#-20 : camz#=lEdge#+100
PositionEntity cam,camx#,camy#,camz#
camxa#=27 : camya#=321 : camza#=0
camtype=5 : follow=1 : camspeed#=0.5
If optVideo=1
 tVideo(8)=LoadTexture("gfx/stage"+stage+".jpg")
 tVideo(9)=LoadTexture("data/photo"+pChar(1)+".bmp")
EndIf
marX#=-800
;states
player=1 : camfoc=player
matchstate=1 : winner=0 : won=0
fulfilled=0 : played=0 : themevol#=1
optRoamer=0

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
	If actor>no_humans Then actor=no_humans
	
	discotim=discotim-1
	If discotim<1 Then discotim=0
    
    gotim=gotim+1
	If gotim>20 And promotim=0
	 If KeyDown(1) Then go=-1
	 If matchstate=2
	  If KeyDown(1) Or KeyDown(28) Or KeyDown(keyJump1) Or KeyDown(keyJump2) Or KeyDown(keyJump3) Or KeyDown(keyTurn) Or JoyDown(buttJump1) Or JoyDown(buttJump2) Or JoyDown(buttJump3) Or JoyDown(buttTurn)
	   ;trigger end promo
       If PromoEnd(promo)>0 Then promo=PromoEnd(promo) : promotim=PromoLength(promo) : go=0 Else go=1
	  EndIf
	 EndIf
	EndIf
	
	;AMBIENCE
	;volume
	If stage=<3
	 randy=Rnd(0,500) 
	 If randy=0 Then vTCrowd#=Rnd(0.2,1)
	 If vCrowd#>vTCrowd# Then vCrowd#=vCrowd#-0.001
	 If vCrowd#<vTCrowd# Then vCrowd#=vCrowd#+0.001 
	 ChannelVolume chCrowd,vCrowd#
	EndIf
	;pitch
	randy=Rnd(0,300) 
	If randy=0 Then pTCrowd#=Rnd(6000,9000)
	If pCrowd#>pTCrowd# Then pCrowd#=pCrowd#-0.5
	If pCrowd#<pTCrowd# Then pCrowd#=pCrowd#+0.5
	ChannelPitch chCrowd,pCrowd#
	;theme fade
	If promo=8 And ChannelPlaying(chTheme)=1
	 If gotim>1500 Then themevol#=themevol#-0.005
	 If themevol#<0 Then themevol#=0 : StopChannel chTheme
	 ChannelVolume chTheme,themevol#
	EndIf
	 
	;MARQUE
	If marX#>-800 Then marX#=marX#-2
	
	;FIDDLES
	If pAnim(player)=0 Or pAnim(player)=12 ;return to platform
	 If KeyDown(14) And keytim=0 Then pX#(player)=lPlatLeft#+50 : pZ#(player)=lEdge#-10 : pY#(player)=lPlatform# : pInside(player)=1 : PlaySound sStep1 : keytim=10
	EndIf
	If KeyDown(29) And KeyDown(31) And keytim=0 ;scarring
	 keytim=10
	 randy=Rnd(player,3)
	 EntityTexture limb(player,0),tBlood(randy),0,2
	 limber=Rnd(3,18) : randy=Rnd(1,3)
	 EntityTexture limb(player,limber),tScar(randy),0,2
	EndIf
	If KeyDown(199) And keytim=0
	 keytim=10 : PlaySound sMenuGo
	 If optRoamer=0 Then optRoamer=1 Else optRoamer=0
	EndIf
	
	;STORY MODE CHALLENGES
	If game=3
	 If challenge=0 And pScore(1)=>target Then fulfilled=1 ;target score
	 If challenge=1 And pMovesHit(1)=>3 Then fulfilled=1 ;3 moves
	 If challenge=2 And pScore(1)=>target And pHealth(1)>optInjury Then fulfilled=1 ;target without injury
	 If challenge=3 ;destroy all items
	  itemsleft=0
	  For count=1 To no_items
	   If iState(count)=0 Then itemsleft=itemsleft+1
	  Next
	  If itemsleft=0 And pHealth(1)>0 Then fulfilled=1
	 EndIf
	 If challenge=4 And pScore(1)=>target And pHealth(1)=0 Then fulfilled=1 ;die for target
	 If challenge=5 And tempScore=>target Then fulfilled=1 ;spectacular bump
	 If challenge=6 And pMovesHit(1)=>3 Then fulfilled=1 ;3 good moves
	 ;Cheats!!!
	 If KeyDown(29) And KeyDown(207) And keytim=0 Then fulfilled=1 : PlaySound sMenuGo ;auto fulfill
	 If KeyDown(29) And KeyDown(35) Then pHealth(1)=pHealth(1)+1 ;health increase
	EndIf
	
	;store old positions
	camOldX#=camx# : camOldZ#=camz#
	For cyc=1 To no_humans
	 pOldX#(cyc)=pX#(cyc)
	 pOldZ#(cyc)=pZ#(cyc)
	Next
	
	;Control Cycle cccccccccccccccccccccccccccccccccccccccccccccccccccc
	For cyc=1 To no_humans
	
	 ;Checks
	 pFriction(cyc)=pFriction(cyc)-1
	 If pFriction(cyc)<0 Then pFriction(cyc)=0
	 If pAnim(cyc)<>10 And pAnim(cyc)<>11 Then pRunUp#(cyc)=pRunUp#(cyc)-0.02
	 If pRunUp#(cyc)<0 Then pRunUp#(cyc)=0
	 If pStepTim(cyc)>20
	  pStepTim(cyc)=0
	  If pInside(cyc)=1 Or pAnim(cyc)=30 Then PlaySound sStep1 Else PlaySound sStep2
	 EndIf
	 ;Health issues
	 If pHealth(cyc)<0 Then pHealth(cyc)=0
	 If pHealth(cyc)=<optInjury Then pSpeed#(cyc)=1 : pRunUp#(cyc)=0 Else pSpeed#(cyc)=3
	 
	 ;/////////// INPUT ///////////////
	 cUp(cyc)=0 : cDown(cyc)=0 : cLeft(cyc)=0 : cRight(cyc)=0
	 cJump1(cyc)=0 : cJump2(cyc)=0 : cJump3(cyc)=0 : cTurn(cyc)=0 : cCombo(cyc)=0
	 ;------------- MANUAL CONTROLS -----------------------------------
	 If cyc=player And promotim=0
	  If KeyDown(200) Or JoyYDir()=-1 Then cUp(cyc)=1
	  If KeyDown(208) Or JoyYDir()=1 Then cDown(cyc)=1
	  If KeyDown(203) Or JoyXDir()=-1 Then cLeft(cyc)=1
      If KeyDown(205) Or JoyXDir()=1 Then cRight(cyc)=1
      If KeyDown(keyJump1) Or JoyDown(buttJump1) Then cJump1(cyc)=1
      If KeyDown(keyJump2) Or JoyDown(buttJump2) Then cJump2(cyc)=1
      If KeyDown(keyJump3) Or JoyDown(buttJump3) Then cJump3(cyc)=1
      If cJump1(cyc)=1 And cJump2(cyc)=1 And cJump3(cyc)=1 Then cCombo(cyc)=1
      If KeyDown(keyTurn) Or JoyDown(buttTurn) Then cTurn(cyc)=1
     EndIf
	
	 ;/////// READY LOOP ////////////
	 If pReady(cyc)=1 And cyc=player
	  If promotim=0 Then pState(cyc)=0
	  ;FLOOR MOVEMENT
	  If pInside(cyc)=0
	   If cLeft(cyc)=1 
	    pX#(cyc)=pX#(cyc)-pSpeed#(cyc) : pState(cyc)=1
        pTA#(cyc)=90
	   EndIf
	   If cRight(cyc)=1 
	    pX#(cyc)=pX#(cyc)+pSpeed#(cyc) : pState(cyc)=1
	    If pYA#(cyc)<90 Then pTA#(cyc)=-90 Else pTA#(cyc)=270
	    If pYA#(cyc)=-90 And pTA#(cyc)=-90 Then pYA#(cyc)=270 : pTA#(cyc)=270
	   EndIf
	   If cUp(cyc)=1 
	    pZ#(cyc)=pZ#(cyc)+pSpeed#(cyc) : pState(cyc)=1
	    If pYA#(cyc)>180 Then pTA#(cyc)=360 Else pTA#(cyc)=0
	    If pYA#(cyc)=360 And pTA#(cyc)=360 Then pYA#(cyc)=0 : pTA#(cyc)=0
	   EndIf
	   If cDown(cyc)=1
	    pZ#(cyc)=pZ#(cyc)-pSpeed#(cyc) : pState(cyc)=1
	    pTA#(cyc)=180
	   EndIf 
	   If cLeft(cyc)=1 And cUp(cyc)=1 Then pTA#(cyc)=45
	   If cLeft(cyc)=1 And cDown(cyc)=1 Then pTA#(cyc)=135
	   If cRight(cyc)=1 And cUp(cyc)=1
	    If pYA#(cyc)<45 Then pTA#(cyc)=-45 Else pTA#(cyc)=315
	   EndIf
	   If cRight(cyc)=1 And cDown(cyc)=1 Then pTA#(cyc)=225
	   ;turning
	   If cLeft(cyc)=1 Or cRight(cyc)=1 Or cUp(cyc)=1 Or cDown(cyc)=1
	    If optMove=1
	     If pYA#(cyc)<pTA#(cyc) Then pYA#(cyc)=pYA#(cyc)+6
	     If pYA#(cyc)>pTA#(cyc) Then pYA#(cyc)=pYA#(cyc)-6
	     If pYA#(cyc)>pTA#(cyc)-10 And pYA#(cyc)<pTA#(cyc)+10 Then pYA#(cyc)=pTA#(cyc)
	    Else
	     pYA#(cyc)=pTA#(cyc)
	    EndIf
	   EndIf
	  EndIf
	  ;PLATFORM MOVEMENT
	  If pInside(cyc)=1
	   If cLeft(cyc)=1 
	    pX#(cyc)=pX#(cyc)-(pSpeed#(cyc)/2) : pState(cyc)=2
	   EndIf
	   If cRight(cyc)=1 
	    pX#(cyc)=pX#(cyc)+(pSpeed#(cyc)/2) : pState(cyc)=2
	   EndIf
	   If cUp(cyc)=1 
	    If pHealth(cyc)=<optInjury Then pZ#(cyc)=pZ#(cyc)+(pSpeed#(cyc)/2) Else pZ#(cyc)=pZ#(cyc)+pSpeed#(cyc)
	    pState(cyc)=1
	    If pZ#(cyc)<lRunEdge# And cDown(cyc)=0 Then pRunUp#(cyc)=pRunUp#(cyc)+0.06
	    If pRunUp#(cyc)>2 Then pRunUp#(cyc)=2
	   EndIf
	   If cDown(cyc)=1
	    pZ#(cyc)=pZ#(cyc)-(pSpeed#(cyc)/2) : pState(cyc)=2
	    pRunUp#(cyc)=0
	   EndIf 
	   If promotim=0 Then pYA#(cyc)=0
	   If cTurn(cyc)=1 Then pYA#(cyc)=pYA#(cyc)+180 
	  EndIf
	  ;steps
	  If cLeft(cyc)=1 Or cRight(cyc)=1 Or cUp(cyc)=1 Or cDown(cyc)=1 Then pStepTim(cyc)=pStepTim(cyc)+2
	  ;CLIMBING - 1. Wrestling Ring 
	  If stage=1
	   If cUp(cyc)=1 And pInside(cyc)=1 And pZ#(cyc)>50 And pZ#(cyc)<60 ;climb up out of ring
	    pFriction(cyc)=pFriction(cyc)+2 
	    If pFriction(cyc)>20 Then pYA#(cyc)=0 : pAnim(cyc)=41 : pAnimTim(cyc)=0 : pState(cyc)=999 : pFriction(cyc)=0
	   EndIf
	   If cDown(cyc)=1 And pInside(cyc)=0 And pX#(cyc)=>17 And pX#(cyc)=<121 And pZ#(cyc)>70 And pZ#(cyc)<80 ;climb down into ring
	    pFriction(cyc)=pFriction(cyc)+2 
	    If pFriction(cyc)>20 Then pYA#(cyc)=180 : pAnim(cyc)=42 : pAnimTim(cyc)=0 : pState(cyc)=999 : pFriction(cyc)=0
	   EndIf
	   If cDown(cyc)=1 And pInside(cyc)=1 And pZ#(cyc)>-60 And pZ#(cyc)<-52 ;climb down out of ring
	    pFriction(cyc)=pFriction(cyc)+2 
	    If pFriction(cyc)>20 Then pYA#(cyc)=180 : pAnim(cyc)=41 : pAnimTim(cyc)=0 : pState(cyc)=999 : pFriction(cyc)=0
	   EndIf
	   If cUp(cyc)=1 And pInside(cyc)=0 And pX#(cyc)=>17 And pX#(cyc)=<121 And pZ#(cyc)>-80 And pZ#(cyc)<-70 ;climb up into ring
	    pFriction(cyc)=pFriction(cyc)+2 
	    If pFriction(cyc)>20 Then pYA#(cyc)=0 : pAnim(cyc)=42 : pAnimTim(cyc)=0 : pState(cyc)=999 : pFriction(cyc)=0
	   EndIf
	   If cLeft(cyc)=1 And pInside(cyc)=1 And pX#(cyc)>10 And pX#(cyc)<20 ;climb left out of ring
	    pFriction(cyc)=pFriction(cyc)+2 
	    If pFriction(cyc)>20 Then pYA#(cyc)=90 : pAnim(cyc)=41 : pAnimTim(cyc)=0 : pState(cyc)=999 : pFriction(cyc)=0
	   EndIf
	   If cRight(cyc)=1 And pInside(cyc)=0 And pX#(cyc)>-10 And pX#(cyc)<0 And pZ#(cyc)=>-55 And pZ#(cyc)=<52 ;climb right into ring
	    pFriction(cyc)=pFriction(cyc)+2 
	    If pFriction(cyc)>20 Then pYA#(cyc)=270 : pAnim(cyc)=42 : pAnimTim(cyc)=0 : pState(cyc)=999 : pFriction(cyc)=0
	   EndIf
	   If cRight(cyc)=1 And pInside(cyc)=1 And pX#(cyc)>119 And pX#(cyc)<125 ;climb right out of ring
	    pFriction(cyc)=pFriction(cyc)+2 
	    If pFriction(cyc)>20 Then pYA#(cyc)=270 : pAnim(cyc)=41 : pAnimTim(cyc)=0 : pState(cyc)=999 : pFriction(cyc)=0
	   EndIf
	   If cLeft(cyc)=1 And pInside(cyc)=0 And pX#(cyc)>140 And pX#(cyc)<150 And pZ#(cyc)=>-55 And pZ#(cyc)=<52 ;climb left into ring
	    pFriction(cyc)=pFriction(cyc)+2 
	    If pFriction(cyc)>20 Then pYA#(cyc)=90 : pAnim(cyc)=42 : pAnimTim(cyc)=0 : pState(cyc)=999 : pFriction(cyc)=0
	   EndIf
	   ;climb left turnbuckle
	   If cUp(cyc)=1 And cLeft(cyc)=1 And pInside(cyc)=1 And pX#(cyc)>10 And pX#(cyc)<20 And pZ#(cyc)>50 And pZ#(cyc)<60
	    pFriction(cyc)=pFriction(cyc)+2 
	    If pFriction(cyc)>10 Then pYA#(cyc)=45 : pAnim(cyc)=43 : pAnimTim(cyc)=0 : pState(cyc)=999 : pFriction(cyc)=0
	   EndIf
	   ;climb right turnbuckle
	   If cUp(cyc)=1 And cRight(cyc)=1 And pInside(cyc)=1 And pX#(cyc)>119 And pX#(cyc)<125 And pZ#(cyc)>50 And pZ#(cyc)<60
	    pFriction(cyc)=pFriction(cyc)+2 
	    If pFriction(cyc)>10 Then pYA#(cyc)=315 : pAnim(cyc)=45 : pAnimTim(cyc)=0 : pState(cyc)=999 : pFriction(cyc)=0
	   EndIf
	  EndIf
	  ;CLIMBING - STAGES 2+
	  If stage=>2 Then WallClimb(cyc)
	  ;JUMPING!
	  If pInside(cyc)=1 Or optRoamer=1 Then GetJump(cyc)
	  ;GRAB ITEM/PLAYER
	  If pInside(cyc)=0 And cTurn(cyc)=1 And pCarrying(cyc)=0 And keytim=0
	   For v=1 To no_humans
        If pX#(cyc)<pX#(v)+(HumanX#+3) And pX#(cyc)>pX#(v)-(HumanX#+3) And pZ#(cyc)<pZ#(v)+(HumanZ#+3) And pZ#(cyc)>pZ#(v)-(HumanZ#+3) And pY#(v)=>pY#(cyc) And pY#(v)<pY#(cyc)+HumanY# And v<>cyc And pCarrying(cyc)=0 And pAnim(v)<>13 
	     PointEntity p(cyc),p(v) : pYA#(cyc)=EntityYaw(p(cyc))
	     MoveEntity p(cyc),0,0,9
	     If pState(v)=0 Then pYA#(v)=pYA#(cyc)
	     pX#(v)=EntityX(p(cyc)) : pZ#(v)=EntityZ(p(cyc)) : pZA#(v)=0
	     pOrigX#(v)=pX#(cyc)-pX#(v) : pOrigZ#(v)=pZ#(cyc)-pZ#(v)
	     pCarrying(cyc)=v : pAnim(cyc)=21 : pAnimTim(cyc)=0
	     If pState(v)=4 Then pAnim(cyc)=24
        EndIf
       Next
	   For v=1 To no_items
	    sharp=0
	    ;If iType(v)=7 Or iType(v)=8 Or iType(v)=9
	     ;If iState(v)=1 Then sharp=1
	    ;EndIf
        If pX#(cyc)<iX#(v)+(iDimX#(iType(v))+3) And pX#(cyc)>iX#(v)-(iDimX#(iType(v))+3) And pZ#(cyc)<iZ#(v)+(iDimZ#(iType(v))+3) And pZ#(cyc)>iZ#(v)-(iDimZ#(iType(v))+3) And pY#(cyc)=iY#(v) And pCarrying(cyc)=0 And sharp=0
	     PointEntity p(cyc),i(v) : pYA#(cyc)=EntityYaw(p(cyc))
	     If iType(v)=12 Or iType(v)=13
	      MoveEntity p(cyc),0,0,10
	      iX#(v)=EntityX(p(cyc)) : iZ#(v)=EntityZ(p(cyc))
	     EndIf
	     iOrigX#(v)=pX#(cyc)-iX#(v) : iOrigZ#(v)=pZ#(cyc)-iZ#(v)
	     pCarrying(cyc)=v : pAnim(cyc)=20 : pAnimTim(cyc)=0
	     If iState(v)=1 Or iGoodY#(iType(v))=>5 Then pAnim(cyc)=23
        EndIf
       Next  
	  EndIf
	  ;BURN ITEM/PLAYER
	  If cCombo(cyc)=1 Then pAnim(cyc)=27 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pState(cyc)=999
	 EndIf;end if ready
	 
	 ;ANIMATIONS
	 Anims(cyc)
	
	 ;WORLD PARAMETERS
	 ;gradient formula for roof
	 If stage=6
	  lPlatform#=95
	  If pZ#(player)=<lEdge#
	   grad=lEdge#-pZ#(player)
	   For count=1 To grad
	    lPlatform#=lPlatform#+0.58
	   Next
	  EndIf
	 EndIf
	 ;collision detection
	 If pExcusedWorld(cyc)=0 
	  CheckLocation(cyc)
	  ;constant blocks
	  For v=1 To no_blocks
	   If pOldX#(cyc)<BlockX2#(v) And pOldX#(cyc)>BlockX1#(v) And pOldZ#(cyc)<BlockZ2#(v) And pOldZ#(cyc)>BlockZ1#(v)
	   Else
	    If pX#(cyc)<BlockX2#(v) And pX#(cyc)>BlockX1#(v) And pZ#(cyc)<BlockZ2#(v) And pZ#(cyc)>BlockZ1#(v) And pY#(cyc)>BlockY1#(v) And pY#(cyc)<BlockY2#(v)
		 If pOldX#(cyc)<BlockX2#(v) And pOldX#(cyc)>BlockX1#(v) Then pZ#(cyc)=pOldZ#(cyc)
		 If pOldZ#(cyc)<BlockZ2#(v) And pOldZ#(cyc)>BlockZ1#(v) Then pX#(cyc)=pOldX#(cyc)
	    EndIf
	   EndIf
	  Next
	  ;item blocks
	  For v=1 To no_items
	   If pOldX#(cyc)<iX#(v)+iDimX#(iType(v)) And pOldX#(cyc)>iX#(v)-iDimX#(iType(v)) And pOldZ#(cyc)<iZ#(v)+iDimZ#(iType(v)) And pOldZ#(cyc)>iZ#(v)-iDimZ#(iType(v))
	   Else
	    If pX#(cyc)<iX#(v)+iDimX#(iType(v)) And pX#(cyc)>iX#(v)-iDimX#(iType(v)) And pZ#(cyc)<iZ#(v)+iDimZ#(iType(v)) And pZ#(cyc)>iZ#(v)-iDimZ#(iType(v)) And pY#(cyc)=>iY#(v) And pY#(cyc)<iY#(v)+iDimY#(iType(v)) And iState(v)=0 And iBlockable(iType(v))=1
		 If pOldX#(cyc)<iX#(v)+iDimX#(iType(v)) And pOldX#(cyc)>iX#(v)-iDimX#(iType(v)) Then pZ#(cyc)=pOldZ#(cyc)
		 If pOldZ#(cyc)<iZ#(v)+iDimZ#(iType(v)) And pOldZ#(cyc)>iZ#(v)-iDimZ#(iType(v)) Then pX#(cyc)=pOldX#(cyc)
	    EndIf
	   EndIf
	  Next
	  ;player blocks
	  For v=1 To no_humans
	   If pOldX#(cyc)<pX#(v)+HumanX# And pOldX#(cyc)>pX#(v)-HumanX# And pOldZ#(cyc)<pZ#(v)+HumanZ# And pOldZ#(cyc)>pZ#(v)-HumanZ# And cyc<>v
	   Else
	    If pX#(cyc)<pX#(v)+HumanX# And pX#(cyc)>pX#(v)-HumanX# And pZ#(cyc)<pZ#(v)+HumanZ# And pZ#(cyc)>pZ#(v)-HumanZ# And pY#(cyc)=>pY#(v) And pY#(cyc)<pY#(v)+HumanY# And pState(v)=0 And cyc<>v
		 If pOldX#(cyc)<pX#(v)+HumanX# And pOldX#(cyc)>pX#(v)-HumanX# Then pZ#(cyc)=pOldZ#(cyc)
		 If pOldZ#(cyc)<pZ#(v)+HumanZ# And pOldZ#(cyc)>pZ#(v)-HumanZ# Then pX#(cyc)=pOldX#(cyc)
	    EndIf
	   EndIf
	  Next
	 EndIf
	
	 ;PLAYER AS AN ITEM
	 If pBase(cyc)>0 And iState(pBase(cyc))=1 Then pFalling(cyc)=1
	 If pZ#(cyc)=<lEdge# Then pFalling(cyc)=0
	 If pFalling(cyc)=1
	  iHumanRider(pBase(cyc))=0 : pBase(cyc)=0 : pY#(cyc)=pY#(cyc)-1
	  If pY#(cyc)=<lGround#+3 Then pY#(cyc)=lGround#+3 : pFalling(cyc)=0
	 EndIf
	 ;burn player!
     If pBurning(cyc)=1
      randy=Rnd(0,3)
      If randy=0
       For limber=0 To 18
        randy=Rnd(1,2)
	    EntityTexture limb(cyc,limber),tBurn(randy),0,2
	    EntityColor limb(cyc,limber),255,255,255
	    RotateTexture tBurn(randy),Rnd(-3,3)
       Next
      EndIf
      randy=Rnd(0,800)
      If randy=0
       For limber=0 To 18
        randy=Rnd(1,3)
	    EntityTexture limb(cyc,limber),tScar(randy),0,2
	    RotateTexture tScar(randy),0
       Next
       For limber=0 To 18
        randy=Rnd(1,3)
	    EntityTexture limb(cyc,limber),tScar(4),0,3
	    RotateTexture tScar(4),0
       Next
       GetDressed(cyc)
       StopChannel chHumanFire(cyc)
       pBurning(cyc)=0
      EndIf
     EndIf

     ;promo issues
     If promo>0 And promotim=0 
      If no_actors>1 And cyc=>2 And cyc=<no_actors And pAnim(cyc)=0 And cyc>no_plays Then PointEntity p(cyc),p(1) : pYA#(cyc)=EntityYaw(p(cyc))
     EndIf
     If promotim>0 
      ;pYA#(1)=228 : pYA#(2)=138 : pYA#(3)=100
      pSpeakTim(cyc)=pSpeakTim(cyc)-1
      If pSpeakTim(cyc)<1 Then pSpeakTim(cyc)=0
      If pSpeaking(cyc)=1
       If pSpeakTim(cyc)=0 Then pSpeak(cyc)=Rnd(0,4) : pSpeakTim(cyc)=Rnd(5,10) 
       If pSpeak(cyc)=0 Then pSpeak(cyc)=1
       EntityTexture limb(cyc,0),tSpeak(pSpeak(cyc)),0,3
      Else
       EntityTexture limb(cyc,0),tSpeak(1),0,3
       If pAnim(cyc)=0 Then pState(cyc)=0
      EndIf
      ;look at each other for end promo
      If no_actors>1 And cyc=>2 And cyc=<no_actors And pAnim(cyc)=0 And matchstate=2 Then PointEntity p(cyc),p(1) : pYA#(cyc)=EntityYaw(p(cyc))
 	  If no_actors>1 And cyc=1 And pAnim(cyc)=0 And matchstate=2 Then PointEntity p(cyc),p(2) : pYA#(cyc)=EntityYaw(p(cyc))
      If promo=114 And pAnim(cyc)=0 And cyc=1 Then PointEntity p(cyc),p(3) : pYA#(cyc)=EntityYaw(p(cyc)) : pXA#(cyc)=0 : pZA#(cyc)=0
      For v=1 To no_humans
       ForceOutActor(cyc,v)
      Next
     EndIf
	 
	 ;Display Player
	 PositionEntity p(cyc),pX#(cyc),pY#(cyc),pZ#(cyc)
	 RotateEntity p(cyc),pXA#(cyc),pYA#(cyc),pZA#(cyc)
	
	;end control cycle
	Next
	;ccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccc	
	
	;ITEM CYCLE
	For cyc=1 To no_items
	 ;checks
	 If iState(cyc)=0 And iBlockable(iType(cyc))=1 Then iA#(cyc)=0
	 If iState(cyc)=1 And iRider(cyc)>0 Then iFalling(iRider(cyc))=1 
	 ;fall
	 If iFalling(cyc)=1
	  iRider(iBase(cyc))=0 : iBase(cyc)=0
	  iY#(cyc)=iY#(cyc)-3
	  If iY#(cyc)<lGround# Then iY#(cyc)=lGround# : iFalling(cyc)=0
	 EndIf
	 ;burn
     If iBurning(cyc)=1
      randy=Rnd(0,3)
      If randy=0 
       For count=1 To CountChildren(i(cyc))
        randy=Rnd(1,2)
        EntityTexture GetChild(i(cyc),count),tBurn(randy)
        RotateTexture tBurn(randy),Rnd(-3,3)
       Next
      EndIf
      randy=Rnd(0,1000)
      If randy=0
       For count=1 To CountChildren(i(cyc))
        EntityTexture GetChild(i(cyc),count),tCoal
        RotateTexture tCoal,0
       Next
       StopChannel chFire(cyc)
       iBurning(cyc)=0
      EndIf
     EndIf
     ;explosion lifecycle
     If iType(cyc)=6 And iTimer(cyc)>0
      iTimer(cyc)=iTimer(cyc)+1
      If iTimer(cyc)=>1 Then EntityAlpha FindChild(i(cyc),"Burst"),0.8 : EntityAlpha FindChild(i(cyc),"TNT"),0
      If iTimer(cyc)=>8 Then EntityAlpha FindChild(i(cyc),"Burst"),0.65
      If iTimer(cyc)=>15 Then EntityAlpha FindChild(i(cyc),"Burst"),0.55
      If iTimer(cyc)=>22 Then EntityAlpha FindChild(i(cyc),"Burst"),0.4
      If iTimer(cyc)=>30 Then EntityAlpha FindChild(i(cyc),"Burst"),0.3
      If iTimer(cyc)=>40 Then EntityAlpha FindChild(i(cyc),"Burst"),0.2
      If iTimer(cyc)=>55 Then iY#(cyc)=lGround#-100
      If iTimer(cyc)=>70
       EntityAlpha FindChild(i(cyc),"TNT"),1
       Animate i(cyc),3,1,0,0 : Animate i(cyc),0,1,0,0
      EndIf
      If iTimer(cyc)=>200
       EntityAlpha FindChild(i(cyc),"Burst"),1 : iTimer(cyc)=0
       iState(cyc)=0 : iY#(cyc)=lGround#
       iX#(cyc)=Rnd(lFloorLeft#,lFloorRight#) : iZ#(cyc)=Rnd(lEdge#+10,lEdge#+100)
      EndIf
      ;destroy other items
      If iTimer(cyc)=3
       For v=1 To no_items
        If iX#(v)<iX#(cyc)+30 And iX#(v)>iX#(cyc)-30 And iZ#(v)<iZ#(cyc)+30 And iZ#(v)>iZ#(cyc)-30 And iY#(cyc)=>iY#(v) And iY#(cyc)<iY#(v)+30 And cyc<>v And iTimer(v)=0
	     If iState(v)=0 Then iState(v)=1 : Animate i(v),3,0.4
	     PlaySound iSound(iType(v))
	     iX#(v)=iX#(v)+Rnd(-10,10) : iZ#(v)=iZ#(v)+Rnd(-10,10) : iA#(v)=Rnd(-30,30)
	     If iY#(v)>lGround# Then iFalling(v)=1
	     If iFlammable(iType(v))=1 And iBurning(v)=0
	      PlaySound sBurn : iBurning(v)=1
	      LoopSound sFire : chFire(v)=PlaySound(sFire)
	      For count=1 To CountChildren(i(v))
	       randy=Rnd(1,2)
           EntityTexture GetChild(i(v),count),tBurn(randy)
          Next
         EndIf
         If iType(v)=6 Then iTimer(v)=1
	    EndIf
       Next
       ;destroy humans
 	   For v=1 To no_humans
        If pX#(v)<iX#(cyc)+30 And pX#(v)>iX#(cyc)-30 And pZ#(v)<iZ#(cyc)+30 And pZ#(v)>iZ#(cyc)-30 And iY#(cyc)=>pY#(v) And iY#(cyc)<pY#(v)+30 And v<>player
	     If pState(v)=0 Then pXA#(v)=270
	     pAnim(v)=14 : pAnimTim(v)=0 : pLanded(v)=0
	     PlaySound sPain(5)
	     pX#(v)=pX#(v)+Rnd(-5,5) : pZ#(v)=pZ#(v)+Rnd(-5,5) : pYA#(v)=pYA#(v)+Rnd(-20,20)
	     If pBase(v)>0 And pZ#(v)>lEdge# Then pFalling(v)=1
	     If pY#(v)>lGround#+3 And pZ#(v)>lEdge# Then pFalling(v)=1
	     Blade(v,3)
	     If pBurning(v)=0
	      PlaySound sBurn
	      LoopSound sFire : chHumanFire(v)=PlaySound(sFire)
	      For limber=0 To 18
           randy=Rnd(1,2)
	       EntityTexture limb(v,limber),tBurn(randy),0,2
	       EntityColor limb(v,limber),255,255,255
          Next
          pBurning(v)=1
         EndIf
	     ;For limber=0 To 18
	      ;EntityTexture limb(v,limber),tScar(4),0,3
         ;Next
        EndIf
       Next
      EndIf
     EndIf ;if explosion
	 ;display
	 PositionEntity i(cyc),iX#(cyc),iY#(cyc),iZ#(cyc)
	 RotateEntity i(cyc),0,iA#(cyc),0
	Next
	 
	;VIDEO SCREEN
	If optVideo=1
	 If KeyDown(59) Then vid=6
	 If KeyDown(60) Then vid=7
	 randy=Rnd(0,150)
	 If randy=0 Then vid=Rnd(1,13)
	 If vid>11 Then vid=7
	 If vid>9 Then vid=6
	 EntityTexture videoScreen,tVideo(vid)
	EndIf
	
	;LIGHTING
	If KeyDown(34) And KeyDown(32) And keytim=0 
	 keytim=10
	 If optDisco=1 Then optDisco=0 Else optDisco=1
	EndIf
	If optDisco=1
	 If discotim=0 Then AmbientLight Rnd(0,155),Rnd(0,155),Rnd(0,155) : discotim=Rnd(3,10)
	EndIf
	If KeyDown(56) And KeyDown(38) And keytim=0 Then AmbientLight Rnd(0,255),Rnd(0,255),Rnd(0,255) : keytim=10
	If KeyDown(56) And KeyDown(33) And keytim=0 Then CameraFogColor cam,Rnd(0,255),Rnd(0,255),Rnd(0,255) : keytim=10
	LightColor light,255,255,255
    PositionEntity light,0,100,0
	PositionEntity lightPivot,0,25,-200
    PointEntity light,lightPivot

	;CAMERAS
	;selection
	If KeyDown(63) Then camtype=0
	If KeyDown(2) Then camtype=1
	If KeyDown(3) Then camtype=2
	If KeyDown(4) Then camtype=3
	If KeyDown(5) Then camtype=4
	If KeyDown(6) Then camtype=5
	If KeyDown(7) Then camtype=6
	If KeyDown(8) Then camtype=7
	If KeyDown(9) Then camtype=8
	If KeyDown(10) Then camtype=9
	If KeyDown(11) Then camtype=10
	If KeyDown(12) Then camtype=11
	;data
	If camtype=1
 	 camx#=pX#(camfoc) : camy#=pY#(camfoc)+26 : camz#=pZ#(camfoc)+5
 	 camxa#=0 : camya#=0 : camza#=0 : follow=3 
	EndIf 
	If camtype=2
 	 tcamx#=pX#(camfoc) : tcamy#=pY#(camfoc)+10 : tcamz#=pZ#(camfoc)-50
 	 camxa#=0 : camya#=0 : camza#=0 : follow=1 
	EndIf 
	If camtype=30
 	 tcamx#=pX#(camfoc) : tcamy#=pY#(camfoc)+40 : tcamz#=pZ#(camfoc)+50
 	 camxa#=10 : camya#=180 : camza#=0 : follow=1 
	EndIf 
	If camtype=3
 	 tcamx#=pX#(camfoc)-25 : tcamy#=pY#(camfoc)+25 : tcamz#=pZ#(camfoc)+25
 	 camxa#=10 : camya#=180 : camza#=0 : follow=1 
	EndIf 
	If camtype=4
 	 tcamx#=pX#(camfoc) : tcamy#=pY#(camfoc)+40 : tcamz#=pZ#(camfoc)-50
 	 camxa#=24 : camya#=0 : camza#=0 : follow=1 
	EndIf 
	If camtype=5
 	 tcamx#=pX#(camfoc)-20 : tcamy#=pY#(camfoc)+50 : tcamz#=pZ#(camfoc)-50
 	 camxa#=30 : camya#=350 : camza#=0 : follow=1 
	EndIf 
	If camtype=6
 	 tcamx#=pX#(camfoc) : tcamy#=pY#(camfoc)+80 : tcamz#=pZ#(camfoc)-10
 	 camxa#=70 : camya#=0 : camza#=0 : follow=1 
	EndIf 
	If camtype=7
 	 tcamx#=pX#(camfoc)-50 : tcamy#=pY#(camfoc)+40 : tcamz#=pZ#(camfoc)+10
 	 camxa#=24 : camya#=280 : camza#=0 : follow=1 
	EndIf 
	If camtype=8
     camx#=-150 : camy#=150 : camz#=lEdge#-172
     camxa#=27 : camya#=321 : camza#=0 : follow=1
     If stage=8 Or stage=9 Then camy#=100
    EndIf
    If camtype=9
     camx#=-150 : camy#=150 : camz#=lEdge#+150
     camxa#=27 : camya#=220 : camza#=0 : follow=1
     If stage=8 Or stage=9 Then camy#=100
    EndIf
    If camtype=10 And no_humans=>2 ;opponent's view
     If player=2 Then camx#=pX#(1) : camy#=pY#(1)+20 : camz#=pZ#(1)-5 Else camx#=pX#(2) : camy#=pY#(2)+20 : camz#=pZ#(2)-5
     camxa#=0 : camya#=0 : camza#=0 : follow=1
    EndIf
    If camtype=11 ;promo
 	 If actor=1 Then tcamx#=pX#(actor)+3 Else tcamx#=pX#(actor)-3
     tcamy#=pY#(actor)+29 : tcamz#=pZ#(actor)-13
 	 camxa#=0 : camya#=0 : camza#=0 : follow=2
	EndIf 
	If camtype=15 ;drift away
     tcamx#=-150 : tcamy#=150 : tcamz#=lEdge#-172
     camxa#=27 : camya#=321 : camza#=0 : follow=2
    EndIf
    If camtype=0 ;controllable
 	 If KeyDown(36) Then tcamx#=tcamx#-1
     If KeyDown(38) Then tcamx#=tcamx#+1
     If KeyDown(23) Then tcamz#=tcamz#+1
     If KeyDown(37) Then tcamz#=tcamz#-1
     If KeyDown(35) Then tcamy#=tcamy#-1
     If KeyDown(21) Then tcamy#=tcamy#+1
 	 camxa#=0 : camya#=0 : camza#=0 
	EndIf 
    ;find  
    If camx#>tcamx#-50 And camx#<tcamx#+50 And camz#>tcamz#-50 And camz#<tcamz#+50 And camy#>tcamy#-50 And camy#<tcamy#+50
     If camspeed#>0.5 Then camspeed#=camspeed#-0.1
    Else
     If camspeed#<2.5 Then camspeed#=camspeed#+0.1
    EndIf
    If pAnim(camfoc)=10 Or pAnim(camfoc)=11 Then camspeed#=2.5
    If game=3 And promo=114 And promotim<400 Then camspeed#=0.5 
    If camx#<tcamx# Then camx#=camx#+camspeed#
 	If camx#>tcamx# Then camx#=camx#-camspeed#
 	If camy#<tcamy# Then camy#=camy#+camspeed#
 	If camy#>tcamy# Then camy#=camy#-camspeed#
 	If camz#<tcamz# Then camz#=camz#+camspeed#
 	If camz#>tcamz# Then camz#=camz#-camspeed#
    ;check cam location
    If camX#<lFloorLeft# Then camX#=lFloorLeft#
    If camX#>lFloorRight# Then camX#=lFloorRight#
    If camZ#<lFloorBot# And stage<>2 And stage<>7 Then camZ#=lFloorBot#
    If camZ#>lFloorTop# Then camZ#=lFloorTop#
    If stage=6 ;gradient
	 BlockY2#(1)=95
	 If camZ#=<lEdge#
	   grad=lEdge#-camZ#
	   For count=1 To grad
	    BlockY2#(1)=BlockY2#(1)+0.58
	   Next
	 EndIf 
	 BlockY2#(2)=BlockY2#(1)
	EndIf
	For v=1 To no_blocks
	  If camOldX#<BlockX2#(v) And camOldX#>BlockX1#(v) And camOldZ#<BlockZ2#(v) And camOldZ#>BlockZ1#(v)
	  Else
	   If camX#<BlockX2#(v) And camX#>BlockX1#(v) And camZ#<BlockZ2#(v) And camZ#>BlockZ1#(v) And camY#>BlockY1#(v) And camY#<BlockY2#(v) And BlockCam(v)=1
		If camOldX#<BlockX2#(v) And camOldX#>BlockX1#(v) Then camZ#=camOldZ#
		If camOldZ#<BlockZ2#(v) And camOldZ#>BlockZ1#(v) Then camX#=camOldX#
	   EndIf
	  EndIf
	Next
	;manual ghosting
    If KeyDown(157)
     alphy#=0.3 : optGhost=0
     GhostScenery()
    Else
     optGhost=1
    EndIf
	;auto ghosting
	oldalphy#=alphy#
	If optGhost=1
	 manInfront=0 : camBehind=0 : conflict=0
	 If pX#(player)<lPlatRight#+10 And pX#(player)>lPlatLeft#-10 And pZ#(player)>BlockZ1#(1) And pY#(player)>BlockY1#(1) And pY#(player)<BlockY2#(1) And BlockCam(1)=1 Then manInfront=1
	 If camX#<lPlatRight#+13 And camX#>lPlatLeft#-13 And camZ#<BlockZ2#(1) And camY#>BlockY1#(1) And camY#<BlockY2#(1)+5 And BlockCam(1)=1 Then camBehind=1
	 If manInfront=1 And camBehind=1 Then conflict=1
	 If camX#<BlockX2#(1) And camX#>BlockX1#(1) And camZ#<BlockZ2#(1) And camZ#>BlockZ1#(1) And camY#>BlockY1#(1) And camY#<BlockY2#(1) And BlockCam(1)=1 Then conflict=1
	 If conflict=1 Then alphy#=0.3 Else alphy#=1
	 If oldalphy#<>alphy# Then GhostScenery()
	EndIf
    ;position camera
	PositionEntity cam,camx#,camy#,camz#
	RotateEntity cam,camxa#,camya#,camza#
	If follow>0
	 If follow=1 Then PositionEntity camPivot,pX#(camfoc),pY#(camfoc)+20,pZ#(camfoc) : PointEntity cam,camPivot
	 If follow=2 Then PointEntity cam,limb(actor,0)
	 If follow=3 
	  PositionEntity camPivot,pX#(camfoc),lGround#+30,pZ#(camfoc)+150
	  PointEntity cam,camPivot
	 EndIf
	EndIf
	If KeyDown(87) Then HideEntity p(1)
	If KeyDown(68) Then HideEntity arena : CameraClsColor cam,255,0,255 
	
UpdateWorld
Next 
RenderWorld tween#
If optVideo=1 ;vids
 CopyRect 200,80,256,256,0,0,0,TextureBuffer(tVideo(6))
 randy=Rnd(0,100)
 If randy=0 Then CopyRect 200,80,256,256,0,0,0,TextureBuffer(tVideo(7))
EndIf

;move reminder
If KeyDown(29)
 SetFont font4
 Outline(textJump$(pJump1(player)),150,550,255,100,0,0,0,0)
 Outline(textJump$(pJump2(player)),400,550,255,100,0,0,0,0)
 Outline(textJump$(pJump3(player)),650,550,255,100,0,0,0,0)
EndIf
;DISPLAY
If promotim=0
 DrawImage gBumpz2,400,60
 SetFont font2
 Outline("Health",250,50,0,0,0,255,100,0)
 If pHealth(player)=<15 Then r=Rnd(100,255) : g=0 : b=0 Else r=255 : g=255 : b=255
 Outline(pHealth(player)+"%",250,70,0,0,0,r,g,b)
 Outline("Score",550,50,0,0,0,255,100,0)
 Outline(pScore(player)+"pts",550,70,0,0,0,255,255,255)
 SetFont font1
 If pScore(player)=>HiScore(stage) And player=leader And game>0 And game<3
  Outline("NEW RECORD!",550,90,0,0,0,255,Rnd(130,200),0)
 Else 
  If game<3 Then Outline("Hi: "+HiScore(stage),550,90,0,0,0,170,170,170)
  If game=3 And target>0 And challenge<>4 And challenge<>5 Then Outline("Target: "+target,550,90,0,0,0,170,170,170)
  If game=3 And challenge=1 Then Outline("Target: 3 moves on friend",550,90,0,0,0,170,170,170)
  If game=3 And challenge=2 Then Outline("(without injury)",550,105,0,0,0,170,170,170)
  If game=3 And challenge=3 Then Outline("Target: Destroy all items!",550,90,0,0,0,170,170,170)
  If game=3 And challenge=4 Then Outline("Target: Death!",550,90,0,0,0,170,170,170)
  If game=3 And challenge=5 Then Outline("Target: Spectacular bump",550,90,0,0,0,170,170,170)
  If game=3 And challenge=5 Then Outline("(worth "+target+"pts)",550,105,0,0,0,170,170,170)
  If game=3 And challenge=6 Then Outline("Target: 3 good moves on friend",550,90,0,0,0,170,170,170)
 EndIf
EndIf
;find leader and guysleft
leader=0 : hi=0 : guysleft=0
For count=1 To no_plays
 If pScore(count)>hi Then hi=pScore(count) : leader=count
 If pHealth(count)>0 Then guysleft=guysleft+1
Next
;score summary
If promotim=0
 SetFont font1
 If no_plays=2 Then y=60
 If no_plays=3 Then y=50
 If no_plays=4 Then y=40
 If game<>2 And no_plays>1
  For count=1 To no_plays
   If ChampLine=1 And pChar(count)=Champ Then DrawImage gBelt1,700,y-5
   If leader=count Then DrawImage gStar,640,y
   If pHealth(count)=0 Then r=150 : g=0 : b=0 Else r=155 : g=155 : b=155
   If count=player Then r=255 : g=220 : b=0
   Outline(charName$(pChar(count))+": "+pScore(count),700,y,0,0,0,r,g,b)
   y=y+20
  Next 
 EndIf
 ;team summary
 If game=2
  For count=1 To 4
   If count=<2 Then x=100 Else x=700
   If count=1 Or count=3 Then y=50 Else y=70
   If pHealth(count)=0 Then r=150 : g=0 : b=0 Else r=155 : g=155 : b=155
   If player=count Then r=255 : g=220 : b=0
   Outline(charName$(pChar(count))+": "+pScore(count),x,y,0,0,0,r,g,b)
  Next
  SetFont font2
  TeamScoreA=pScore(1)+pScore(2) : TeamScoreB=pScore(3)+pScore(4)
  If TeamScoreA>TeamScoreB Then DrawImage gStar,40,60
  If player=<2 Then r=255 : g=220 : b=0 Else r=155 : g=155 : b=155
  Outline(TeamScoreA+"pts",100,95,0,0,0,r,g,b)
  If TeamScoreB>TeamScoreA Then DrawImage gStar,640,60
  If player=>3 Then r=255 : g=220 : b=0 Else r=155 : g=155 : b=155
  Outline(TeamScoreB+"pts",700,95,0,0,0,r,g,b)
 EndIf
 ;marque message
 SetFont font1
 If optMarque=1 Then Outline(marMessage$,marX#,580,0,0,0,255,150,0)
EndIf
;move display
If pSeated(player)=0 And matchstate=1
 If pAnim(player)=12 Or pAnim(player)=13
  SetFont font3
  If pLanded(player)=1 Then r=255 : g=Rnd(130,230) : b=0 Else r=200 : g=0 : b=0
  Outline(pMove$(player),400,160,0,0,0,r,g,b)
  SetFont font1
  Outline("Move: "+pScoreMove(player)+"pts",400,185,0,0,0,255,255,255)
  Outline("Distance Bonus: "+pScoreDist(player)+"%",400,205,0,0,0,255,255,255)
  Outline("Items: "+pScoreItem(player)+"pts",400,225,0,0,0,255,255,255)
  tempScore=pScoreMove(player)+pScoreItem(player)
  tempHealth=pOldHealth(player)-pHealth(player)
  Outline("Health Loss: -"+tempHealth,400,245,0,0,0,255,0,0)
  SetFont font3
  Outline("Total: "+tempScore+"pts",400,275,0,0,0,255,255,0)
  SetFont font1
  Outline("Average: "+(tempScore/tempHealth)+"pts per unit of health",400,300,0,0,0,255,0,100)
 EndIf
EndIf
;gameover
If matchstate=2 And promotim=0
 If ChampLine=1 And game<>2 Then DrawImage gBelt2,280,350
 ;story mode display
 If game=3 And won=0 Then SetFont font4 : Outline("STAGE FAILED!",400,300,200,0,0,0,0,0)
 If game=3 And won=1
  SetFont font4
  Outline("STAGE CLEAR!",400,300,0,200,0,0,0,0)
  ;SetFont font1
  ;Outline(charName$(pChar(winner))+" achieved the target with...",400,325,0,0,0,255,255,255)
  ;SetFont font3
  ;Outline(pHealth(winner)+"% health remaining!",400,345,0,0,0,255,Rnd(130,200),0)
  If ChampLine=1 
   SetFont font3
   If Champ<>OldChamp Then Outline("NEW Big BumpZ Champion!",400,375,0,0,0,255,Rnd(80,180),0)
   If Champ=OldChamp Then Outline("STILL Big BumpZ Champion!",400,375,0,0,0,255,Rnd(80,180),0)
  EndIf
  ;DrawImage charPhoto(pChar(winner)),400,250
 EndIf
 ;individual display
 If game=<1
  SetFont font4
  Outline("GAME OVER!",400,300,255,100,0,0,0,0)
  SetFont font1
  If no_plays>1 Then Outline(charName$(pChar(winner))+" won this contest with:",400,325,0,0,0,255,255,255)
  If no_plays=1 Then Outline(charName$(pChar(winner))+" scored:",400,325,0,0,0,255,255,255)
  SetFont font3
  Outline(pScore(winner)+" points!",400,345,0,0,0,255,Rnd(130,200),0)
  If ChampLine=1 
   SetFont font3
   If Champ<>OldChamp Then Outline("NEW Big BumpZ Champion!",400,375,0,0,0,255,Rnd(80,180),0)
   If Champ=OldChamp Then Outline("STILL Big BumpZ Champion!",400,375,0,0,0,255,Rnd(80,180),0)
  EndIf
  DrawImage charPhoto(pChar(winner)),400,250
 EndIf
 ;team display
 If game=2
  SetFont font4
  Outline("GAME OVER!",400,300,255,100,0,0,0,0)
  SetFont font1
  Outline(charName$(pChar(winner))+" and "+charName$(pChar(winner+1))+" won this contest with:",400,325,0,0,0,255,255,255)
  SetFont font3
  If TeamScoreA>TeamScoreB Then winningScore=TeamScoreA Else winningScore=TeamScoreB
  Outline(winningScore+" points!",400,345,0,0,0,255,Rnd(130,200),0)
  DrawImage charPhoto(pChar(winner)),365,250 : DrawImage charPhoto(pChar(winner+1)),435,250
  ;man of the match
  DrawImage charPhoto(pChar(leader)),400,420 
  SetFont font1
  If pScore(leader)=HiScore(stage)
   Outline(charName$(pChar(leader))+" was the man of the match and set a NEW RECORD of...",400,460,0,0,0,255,255,255) 
  Else 
   Outline(charName$(pChar(leader))+" was the man of the match with...",400,460,0,0,0,255,255,255)
  EndIf
  SetFont font3
  Outline(pScore(leader)+"pts!",400,480,0,0,0,255,Rnd(130,200),0)
 EndIf
EndIf
;congrats!
If promo=114 And game=3 And promotim<400 And won=1
  SetFont font4
  Outline("CONGRATULATIONS!!!",400,60,0,0,0,Rnd(150,220),0,Rnd(150,220))
EndIf
;promo
If promotim>0 Then GetPromo()

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()

Wend
;save hi scores
If matchstate=2
 fileout=WriteFile("data/hiscores.dat")
  WriteInt fileout,Champ
  For count=1 To no_stages
	WriteInt fileout,HiScore(count)
  Next
 CloseFile(fileout)
EndIf
;story mode progress
If game=3 And go=1
 If won=1 And storyProgress(slot)=level Then storyProgress(slot)=storyProgress(slot)+1
 If storyProgress(slot)=>16 Then completed=1 : storyProgress(slot)=16
 storyHealth(slot)=pHealth(1)+80
 If storyHealth(slot)>100 Then storyHealth(slot)=100
EndIf
;free entities
StopChannel chAmb
For count=1 To no_humans
 FreeEntity p(count)
 If pBurning(count)=1 Then StopChannel chHumanFire(count)
Next
For count=1 To no_items
 FreeEntity i(count)
 If iBurning(count)=1 Then StopChannel chFire(count)
Next
FreeEntity arena
FreeEntity light
FreeEntity lightPivot
FreeEntity cam
FreeEntity camPivot
If optVideo=1 Then FreeTexture tVideo(8) : FreeTexture tVideo(9)
If stage=3 Then FreeEntity cage
If stage=4 Or stage=5 Or stage=6 Or stage=7 Then FreeEntity sky
;init theme
If ChannelPlaying(chTheme)=1 Then StopChannel chTheme
If ChannelPlaying(chSong)=0
 LoopSound sSong
 chSong=PlaySound(sSong)
 ChannelPitch chSong,22050
EndIf
;next screen
If game=3 Then screen=10 Else screen=1
If game=3 And matchstate=2 And won=0 Then screen=2
If game=3 And go=-1 And matchstate=1 Then storyHealth(slot)=pHealth(1)
If won=1 And level=15 And game=3 Then screen=12
;costume updates
If game=3 And won=1
 If storyProgress(slot)=6 Then saver=storyChar(slot) : screen=3
 If storyProgress(slot)=8 Then saver=storyChar(slot) : screen=3
 If storyProgress(slot)=14 Then saver=storyChar(slot) : screen=3
EndIf
End Function  

;wwwwwwwwwwwwwwwwwww WORLD LOCATION CHECKS wwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwww
Function CheckLocation(cyc)
   If pInside(cyc)=1
    If pX#(cyc)<lPlatLeft# Then pX#(cyc)=lPlatLeft#
    If pX#(cyc)>lPlatRight# Then pX#(cyc)=lPlatRight#
    If pZ#(cyc)<lPlatBot# Then pZ#(cyc)=lPlatBot#
    If pZ#(cyc)>lPlatTop# Then pZ#(cyc)=lPlatTop#
    If pAnim(cyc)=0 Then pY#(cyc)=lPlatform#
   Else 
    If pX#(cyc)<lFloorLeft# Then pX#(cyc)=lFloorLeft#
    If pX#(cyc)>lFloorRight# Then pX#(cyc)=lFloorRight#
    If pZ#(cyc)<lFloorBot# Then pZ#(cyc)=lFloorBot#
    If pZ#(cyc)>lFloorTop# Then pZ#(cyc)=lFloorTop#
    If pAnim(cyc)=0 And cyc=player Then pY#(cyc)=lGround#
   EndIf
   If game=3 And level=8 Then pY#(2)=26
End Function

;WALL CLIMBING
Function WallClimb(cyc)
 ;climb up
 If cDown(cyc)=1 And pInside(cyc)=0 And pX#(cyc)=>lPlatLeft# And pX#(cyc)=<lPlatRight# And pZ#(cyc)>lPlatTop# And pZ#(cyc)<lPlatTop#+7
  pFriction(cyc)=pFriction(cyc)+2 
  If pFriction(cyc)>10 Then pZ#(cyc)=lPlatTop#+4 : pYA#(cyc)=180 : pAnim(cyc)=30 : pAnimTim(cyc)=0 : pState(cyc)=999 : pFriction(cyc)=0
 EndIf
 ;climb down
 If cUp(cyc)=1 And pInside(cyc)=1 And pZ#(cyc)>lPlatTop#-3 And pZ#(cyc)<lPlatTop#+7 
   pFriction(cyc)=pFriction(cyc)+2 
   If pFriction(cyc)>20 Then pYA#(cyc)=180 : pAnim(cyc)=32 : pAnimTim(cyc)=0 : pState(cyc)=999 : pFriction(cyc)=0
 EndIf
End Function

;xxxxxxxxxxx CRASH ASSESSMENT xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
Function Crash(cyc)
 ;items
 For v=1 To no_items
    If iState(v)=0 Then tempHeight#=iDimY#(iType(v)) Else tempHeight#=iDimY#(iType(v))/2
    If pX#(cyc)<iX#(v)+iDimX#(iType(v)) And pX#(cyc)>iX#(v)-iDimX#(iType(v)) And pZ#(cyc)<iZ#(v)+iDimZ#(iType(v)) And pZ#(cyc)>iZ#(v)-iDimZ#(iType(v)) And pY#(cyc)=>iY#(v) And pY#(cyc)<iY#(v)+tempHeight# And iCrashed(v)=0
	 If iState(v)=0 Then iState(v)=1 : Animate i(v),3,0.6
	 PlaySound iSound(iType(v)) : iCrashed(v)=1
	 If iBlockable(iType(v))=1
	  iX#(v)=iX#(v)+Rnd(-10,10) : iZ#(v)=iZ#(v)+Rnd(-10,10) : iA#(v)=Rnd(-30,30)
	 EndIf
	 If iY#(v)>lGround# Then iFalling(v)=1
	 pHealth(cyc)=pHealth(cyc)-Rnd(iDamage(iType(v))-3,iDamage(iType(v))+3)
	 pScoreItem(cyc)=pScoreItem(cyc)+iScore(iType(v))
	 Blade(cyc,3)
	 If iBurning(v)=1 ;burning
	  PlaySound sBurn : PlaySound sPain(Rnd(3,4))
	  pHealth(cyc)=pHealth(cyc)-Rnd(iDamage(iType(v))-3,iDamage(iType(v))+3)
	  pScoreItem(cyc)=pScoreItem(cyc)+iScore(iType(v))
	  Blade(cyc,3)
	 EndIf
	 If iType(v)=6 ;explosion
	  PlaySound sPain(Rnd(3,4)) : Blade(cyc,3) : Blade(cyc,3)
	  iTimer(v)=1 : randy=Rnd(0,3)
	  For limber=0 To 18
	   EntityTexture limb(cyc,limber),tScar(4),0,3
      Next
	 EndIf
	 If iType(v)=7 Then EntityTexture FindChild(i(v),"Glass"),tGlassBroken : Blade(cyc,3)
	 If iType(v)=8 ;glass box
	  Blade(cyc,3)
      For count=1 To CountChildren(i(v))
       EntityTexture GetChild(i(v),count),tGlassBroken2
      Next
     EndIf
     If iType(v)=9 ;glass table
	  Blade(cyc,3) : EntityTexture FindChild(i(v),"Table01"),tGlassBroken2
      EntityTexture FindChild(i(v),"Table02"),tGlassBroken2
     EndIf
    EndIf
 Next
 ;players
 For v=1 To no_humans
    If pState(v)=0 Then tempHeight#=HumanY#*2 Else tempHeight#=HumanY#
    If pState(v)=4 Then tempX#=HumanX#*1.5 Else tempX#=HumanX#
    If pX#(cyc)<pX#(v)+tempX# And pX#(cyc)>pX#(v)-tempX# And pZ#(cyc)<pZ#(v)+HumanZ# And pZ#(cyc)>pZ#(v)-HumanZ# And pY#(cyc)=>pY#(v) And pY#(cyc)<pY#(v)+tempHeight# And pCrashed(v)=0 And cyc<>v
	 If pState(v)=0 Then pXA#(v)=270
	 pAnim(v)=14 : pAnimTim(v)=0 : pLanded(v)=0
	 PlaySound sPain(5) : PlaySound sFall : pCrashed(v)=1
	 pX#(v)=pX#(v)+Rnd(-5,5) : pZ#(v)=pZ#(v)+Rnd(-5,5) : pYA#(v)=pYA#(v)+Rnd(-20,20)
	 If pBase(v)>0 And pZ#(v)>lEdge# Then pFalling(v)=1
	 If pY#(v)>lGround#+3 And pZ#(v)>lEdge# Then pFalling(v)=1
	 pHealth(cyc)=pHealth(cyc)-Rnd(1,7)
	 pScoreItem(cyc)=pScoreItem(cyc)+200
	 Blade(cyc,1) : Blade(v,3)
	 If pBurning(v)=1
	  PlaySound sBurn : PlaySound sPain(Rnd(3,4))
	  pHealth(cyc)=pHealth(cyc)-Rnd(1,7)
	  pScoreItem(cyc)=pScoreItem(cyc)+200
	  Blade(cyc,3)
	 EndIf
    EndIf
 Next
End Function

;////////////////// UTILITY FUNCTIONS /////////////////////////
;CRUISE TO TARGET
Function Cruise(cyc,x#,y#,z#,speed#)
 If pX#(cyc)<x# Then pX#(cyc)=pX#(cyc)+speed#
 If pX#(cyc)>x# Then pX#(cyc)=pX#(cyc)-speed#
 If pZ#(cyc)<z# Then pZ#(cyc)=pZ#(cyc)+speed#
 If pZ#(cyc)>z# Then pZ#(cyc)=pZ#(cyc)-speed#
 If pY#(cyc)<y# Then pY#(cyc)=pY#(cyc)+speed#
 If pY#(cyc)>y# Then pY#(cyc)=pY#(cyc)-speed#
End Function

;LANDING
Function Land(cyc)
 ;impact
 PlaySound sFall
 If pLanded(cyc)=0 ;bad
  If optCrowd=1 Then PlaySound sCrowd2
  PlaySound sPain(Rnd(1,3))
  pHealth(cyc)=pHealth(cyc)-Rnd(10,20)
  Blade(cyc,1)
 EndIf
 If pLanded(cyc)=1 ;good
  If optCrowd=1 Then PlaySound sCrowd1
  PlaySound sPain(Rnd(1,2))
  pHealth(cyc)=pHealth(cyc)-Rnd(5,10)
 EndIf
 ;height pain
 If pZ#(cyc)=>lDist1# Then pHealth(cyc)=pHealth(cyc)-1
 If pZ#(cyc)=>lDist2# Then pHealth(cyc)=pHealth(cyc)-1
 ;angle limits
 If pXA#(cyc)<-720 Then pXA#(cyc)=-720
 If pXA#(cyc)>1080 Then pXA#(cyc)=1079 
 ;face down checks
 If stage=6 And pInside(cyc)=1 
  If pYA#(cyc)>-90 And pYA#(cyc)<90 Then facedownA#=125 Else facedownA#=60
 Else 
  facedownA#=90
 EndIf
 If pXA#(cyc)=>-720 And pXA#(cyc)<-540 Then pXA#(cyc)=facedownA#
 If pXA#(cyc)=>-360 And pXA#(cyc)<-180 Then pXA#(cyc)=facedownA#
 If pXA#(cyc)=>10 And pXA#(cyc)<180 Then pXA#(cyc)=facedownA#
 If pXA#(cyc)=>360 And pXA#(cyc)<540 Then pXA#(cyc)=facedownA#
 If pXA#(cyc)=>720 And pXA#(cyc)<900 Then pXA#(cyc)=facedownA#
 ;face up checks
 If stage=6 And pInside(cyc)=1 
  If pYA#(cyc)>-90 And pYA#(cyc)<90 Then faceupA#=-60 Else faceupA#=-125
 Else 
  faceupA#=270
 EndIf
 If pXA#(cyc)=>-540 And pXA#(cyc)<-360 Then pXA#(cyc)=faceupA#
 If pXA#(cyc)=>-180 And pXA#(cyc)<10 Then pXA#(cyc)=faceupA#
 If pXA#(cyc)=>180 And pXA#(cyc)<360 Then pXA#(cyc)=faceupA#
 If pXA#(cyc)=>540 And pXA#(cyc)<720 Then pXA#(cyc)=faceupA#
 If pXA#(cyc)=>900 And pXA#(cyc)<1080 Then pXA#(cyc)=faceupA#
 ;calculate
 If pHealth(cyc)=<0
  pLanded(cyc)=0 : pMove$(cyc)="EXHAUSTED!" : pScoreMove(cyc)=0
  pScoreDist(cyc)=0 : pScoreItem(cyc)=0
 EndIf
 If pLanded(cyc)=1
  If pZ#(cyc)=<lEdge# Then pScoreMove(cyc)=pScoreMove(cyc)/2
  If pZ#(cyc)=>lDist1# And pZ#(cyc)<lDist2# Then pScoreMove(cyc)=pScoreMove(cyc)+(pScoreMove(cyc)/4) : pScoreDist(cyc)=25
  If pZ#(cyc)=>lDist2# Then pScoreMove(cyc)=pScoreMove(cyc)+(pScoreMove(cyc)/2) : pScoreDist(cyc)=50
 EndIf
 ;story mode challenges
 If challenge=1 And pLanded(cyc)=1 And pScoreMove(cyc)=>100 And pAnim(2)=14 Then pMovesHit(cyc)=pMovesHit(cyc)+1 ;any 3 moves of p2
 If challenge=6 And pLanded(cyc)=1 And pScoreMove(cyc)>200 And pAnim(2)=14 Then pMovesHit(cyc)=pMovesHit(cyc)+1 ;3 GOOD moves of p2
 ;increment score
 pScore(cyc)=pScore(cyc)+(pScoreMove(cyc)+pScoreItem(cyc))
 GetMarque(1)
 pSeated(cyc)=0
End Function

;OUTLINE
Function Outline(script$,x,y,r1,g1,b1,r2,g2,b2)
 Color r1,g1,b1
 Text x+1,y,script$,1,1
 Text x-1,y,script$,1,1
 Text x,y+1,script$,1,1
 Text x,y-1,script$,1,1
 Color r2,g2,b2
 Text x,y,script$,1,1
End Function

;DROP ITEM
Function Drop(cyc)
 iY#(pCarrying(cyc))=pY#(cyc)
 If iState(pCarrying(cyc))=0 And iBlockable(iType(pCarrying(cyc)))=1 Then ForceOut(cyc,pCarrying(cyc))
 pAnim(cyc)=29 : pAnimTim(cyc)=0 : pReady(cyc)=0
 For v=1 To no_items ;stack?
   If iX#(pCarrying(cyc))<iX#(v)+iDimX#(iType(v)) And iX#(pCarrying(cyc))>iX#(v)-iDimX#(iType(v)) And iZ#(pCarrying(cyc))<iZ#(v)+iDimZ#(iType(v)) And iZ#(pCarrying(cyc))>iZ#(v)-iDimZ#(iType(v)) And iY#(v)=lGround# And iState(v)=0 And v<>pCarrying(cyc) And iBase(pCarrying(cyc))=0 And iRider(pCarrying(cyc))=0 And iRider(v)=0 And iHumanRider(pCarrying(cyc))=0 And iStackable(iType(v))=1
    iY#(pCarrying(cyc))=iY#(pCarrying(cyc))+iDimY#(iType(v))	
    iBase(pCarrying(cyc))=v : iRider(v)=pCarrying(cyc) 
    pAnim(cyc)=26 : pAnimTim(cyc)=0 : pReady(cyc)=0
   EndIf
 Next
 pCarrying(cyc)=0 
End Function

;DROP PLAYER AS ITEM
Function DropPlayer(cyc)
 If pState(pCarrying(cyc))=4
  pY#(pCarrying(cyc))=lGround#+3 : pAnim(pCarrying(cyc))=12 
 Else 
  pY#(pCarrying(cyc))=pY#(cyc) : pAnim(pCarrying(cyc))=0 : pState(pCarrying(cyc))=0 : pReady(pCarrying(cyc))=1
 EndIf
 pAnim(cyc)=29 : pAnimTim(cyc)=0 : pReady(cyc)=0
 For v=1 To no_items ;stack?
   If pX#(pCarrying(cyc))<iX#(v)+iDimX#(iType(v)) And pX#(pCarrying(cyc))>iX#(v)-iDimX#(iType(v)) And pZ#(pCarrying(cyc))<iZ#(v)+iDimZ#(iType(v)) And pZ#(pCarrying(cyc))>iZ#(v)-iDimZ#(iType(v)) And iY#(v)=lGround# And iState(v)=0 And pBase(pCarrying(cyc))=0 And iHumanRider(v)=0 And iStackable(iType(v))=1
    pY#(pCarrying(cyc))=pY#(cyc)+(iDimY#(iType(v))+1)	
    pBase(pCarrying(cyc))=v : iHumanRider(v)=pCarrying(cyc)
    pAnim(cyc)=26 : pAnimTim(cyc)=0 : pReady(cyc)=0
   EndIf
 Next
 pCarrying(cyc)=0 
End Function

;LAUNCH
Function GetJump(cyc)
 If cJump1(cyc)=1 Or cJump2(cyc)=1 Or cJump3(cyc)=1
   If KeyDown(19) Then PlaySound sExplode : pRunup#(cyc)=5 ;rocket jump
   If pAnim(cyc)=43 Or pAnim(cyc)=45 Then pYA#(cyc)=pYA#(cyc)-45 ;turnbuckle offset
   If pAnim(cyc)=30 Then pZ#(cyc)=pZ#(cyc)+3 ;wall jump offset
   pAnim(cyc)=10 : pAnimTim(cyc)=0 : pState(cyc)=999
   If cJump1(cyc)=1 Then pJump(cyc)=pJump1(cyc)
   If cJump2(cyc)=1 Then pJump(cyc)=pJump2(cyc)
   If cJump3(cyc)=1 Then pJump(cyc)=pJump3(cyc)
 EndIf
End Function

;GET SCREENSHOT
Function GetShot()   
 screenshot = CreateImage(800,600)
 GrabImage screenshot,400,300
 tmp = MilliSecs()/10
 SaveImage(screenshot,"screen" + tmp + ".bmp")
End Function

;BLADE
Function Blade(cyc,degree) 
     ;face    
	 randy=Rnd(0,5)
	 If degree=3 And randy=<1 Then PlaySound sBleed
	 If randy=0 Then pBloody(cyc)=pBloody(cyc)+1
	 If pBloody(cyc)>3 Then pBloody(cyc)=3
	 If pBloody(cyc)>0 Then EntityTexture limb(1,0),tBlood(pBloody(cyc)),0,2
	 ;body
	 limber=Rnd(3,18) : randy=Rnd(1,degree)
	 EntityTexture limb(1,limber),tScar(randy),0,2
End Function

;RESTORE NORMAL COSTUME
Function GetDressed(cyc)
 For limber=0 To 18
	EntityTexture limb(cyc,limber),tex(chartex(pChar(cyc),limber)),0,1
	EntityColor limb(cyc,limber),rchar(pChar(cyc),limber),gchar(pChar(cyc),limber),bchar(pChar(cyc),limber)
	If chartex(pChar(cyc),limber)=0 Then EntityAlpha limb(cyc,limber),0 Else EntityAlpha limb(cyc,limber),1
 Next 
End Function

;HOTSEAT SHIFT
Function Hotseat(cyc)
 pSeated(cyc)=0
 If pY#(cyc)>lGround#+3 And pBase(cyc)=0 And pZ#(cyc)>lEdge# Then pFalling(cyc)=1
 Repeat
  player=player+1
  If player>no_plays Then player=1
 Until pHealth(player)>0
 pSeated(player)=1 : pLanded(player)=1 : camfoc=player
 If guysleft>1 Then PlaySound sBurn
 pAnimTim(player)=10
 pSeated(player)=1
 If pAnim(player)=0 Then pAnim(player)=1 : pAnimTim(player)=0
 ;negate stacking
 If pBase(player)>0 Then iHumanRider(pBase(player))=0 : pBase(player)=0 : pReady(player)=1
 If pState(player)=0 Then GetMarque(0)
End Function

;MATCH OVER
Function WinMatch()
 LoopSound sSong
 chSong=PlaySound(sSong)
 ChannelPitch chSong,22050
 If optCrowd=1 
  If game<>3 Then PlaySound sCrowd1
  If game=3 And won=1 Then PlaySound sCrowd1
  If game=3 And won=0 Then PlaySound sCrowd2
 EndIf
 matchstate=2 
 If game=2
  If TeamScoreA>TeamScoreB Then winner=1 Else winner=3
  player=winner : pLanded(winner)=1 : pLanded(winner+1)=1
 Else
  winner=leader : player=winner : pLanded(winner)=1
 EndIf
 camfoc=winner : camtype=3 : gotim=0
 ;check for new record and titles
 If game>0 And pScore(leader)>HiScore(stage) Then HiScore(stage)=pScore(leader) 
 If ChampLine=1 Then Champ=pChar(leader)
 ;story mode status
 If game=3
  If won=0 Then ChannelPitch chSong,14000 : pLanded(winner)=0
 EndIf
End Function

;COMMON LOAD ARENA CODE
Function LoadArena()
 ;model
 arena=LoadAnimMesh("world/arena/arena"+optDetail+".3ds")
 If stage=2 Then RotateEntity arena,0,-270,0 Else RotateEntity arena,0,-90,0
 EntityOrder arena,9
 ;parts
 videoScreen=FindChild(arena,"Screen")
 ropes01=FindChild(arena,"Ropes01")
 ropes02=FindChild(arena,"Ropes02")
 ropes03=FindChild(arena,"Ropes03")
 EntityColor ropes01,160,0,0
 EntityColor ropes03,0,0,180
 ;crowd & atmos issues
 If optAtmos<2
   ;CameraFogMode cam,1 : CameraFogRange cam,400,600 : CameraFogColor cam,100,100,100
   EntityAlpha FindChild(arena,"Crowd01"),0
   EntityAlpha FindChild(arena,"Crowd02"),0
   EntityAlpha FindChild(arena,"Crowd03"),0
   EntityAlpha FindChild(arena,"Crowd04"),0
 EndIf
 If optAtmos=0 And optDetail=0
   EntityAlpha FindChild(arena,"Crowder01"),0
   EntityAlpha FindChild(arena,"Crowder02"),0
   EntityAlpha FindChild(arena,"Crowder03"),0
   EntityAlpha FindChild(arena,"Crowder04"),0
 EndIf
 If optDetail=1
  For count=1 To 40
   randy=Rnd(1,4)
   If randy=1 Then crowder=crowder1
   If randy=2 Then crowder=crowder2
   If randy=3 Then crowder=crowder3
   If randy=4 Then crowder=crowder4
   If count<10 Then EntityTexture FindChild(arena,"Crowder0"+count),crowder Else EntityTexture FindChild(arena,"Crowder"+count),crowder
   If optAtmos=0
    If count<10 Then EntityAlpha FindChild(arena,"Crowder0"+count),0 Else EntityAlpha FindChild(arena,"Crowder"+count),0
   EndIf
  Next
 EndIf
 ;properties
 If optAtmos>0 Then sAmb=sCrowd : optCrowd=1 Else sAmb=sCity : optCrowd=0
 sCrowd1=sCheer1 : sCrowd2=sBoo1
 optVideo=1 : optDisco=0
End Function

;LOAD COMMON OUTDOOR CODE
Function LoadOutAmb()
 ;sky
 sky=CreateSphere()
 If optAtmos=2 Then EntityTexture sky,tNightSky,0,1 Else EntityTexture sky,tSky,0,1
 PositionEntity sky,(lPlatRight#-lPlatLeft#)/2,0,lEdge#
 ScaleEntity sky,-700,-600,-700
 EntityOrder sky,10
 ;fog
 CameraFogMode cam,1
 CameraFogRange cam,400,600
 If optAtmos=0 Then CameraFogColor cam,255,255,200 : AmbientLight 120,120,120
 If optAtmos=1 Then CameraFogColor cam,255,190,100 : AmbientLight 60,60,90
 If optAtmos=2 Then CameraFogColor cam,20,20,80 : AmbientLight 20,20,100
 optDisco=0
End Function

;GHOST SCENERY
Function GhostScenery()
     If stage=1
      EntityAlpha FindChild(arena,"Canvas"),alphy# : EntityAlpha FindChild(arena,"Apron"),alphy#
      EntityAlpha FindChild(arena,"Supports"),alphy# : EntityAlpha FindChild(arena,"Pads"),alphy#
      EntityAlpha FindChild(arena,"Pad01"),alphy# : EntityAlpha FindChild(arena,"Pad02"),alphy#
      EntityAlpha FindChild(arena,"Pad03"),alphy# : EntityAlpha FindChild(arena,"Pad04"),alphy#
      EntityAlpha FindChild(arena,"Posts"),alphy# : EntityAlpha FindChild(arena,"Ropes01"),alphy#
      EntityAlpha FindChild(arena,"Ropes02"),alphy# : EntityAlpha FindChild(arena,"Ropes03"),alphy#
     EndIf
     If stage=2
      EntityAlpha FindChild(arena,"Video"),alphy#
      EntityAlpha FindChild(arena,"Screen"),alphy#
      EntityAlpha FindChild(arena,"Curtain"),alphy#
     EndIf
     If stage=3
      For count=1 To CountChildren(cage)
       EntityAlpha GetChild(cage,count),alphy# 
      Next
     EndIf
     If stage=4 Then EntityAlpha FindChild(arena,"Skyscraper"),alphy#
     If stage=5 Then EntityAlpha FindChild(arena,"Wall"),alphy#
     If stage=6
      For count=1 To 4
       EntityAlpha FindChild(arena,"Roof0"+count),alphy# 
      Next
      For count=1 To 8
       EntityAlpha FindChild(arena,"Wall0"+count),alphy# 
      Next
     EndIf
     If stage=7 Then EntityAlpha FindChild(arena,"Box17"),alphy#
     If stage=8
      EntityAlpha FindChild(arena,"Bar01"),alphy#
      EntityAlpha FindChild(arena,"Bar02"),alphy#
     EndIf
     If stage=9 Then EntityAlpha FindChild(arena,"Stage"),alphy#
     If stage=10 
      EntityAlpha FindChild(arena,"Factory01"),alphy#
      EntityAlpha FindChild(arena,"Factory02"),alphy#
      For count=1 To 5
       EntityAlpha FindChild(arena,"Game0"+count),alphy#
      Next
     EndIf
End Function

;DETERMINE STANDARD ITEM SELECTION
Function GetStandardItems(cyc)
 ;wrestling
 If stage=<3
  If cyc=<4 Then randy=cyc Else randy=Rnd(1,4)
  If randy=1 Then iType(cyc)=2 
  If randy=2 Then iType(cyc)=1 
  If randy=3 Then iType(cyc)=12 
  If randy=4 Then iType(cyc)=3 
 EndIf
 ;city
 If stage=>4 And stage=<5
  If cyc=<4 Then randy=cyc Else randy=Rnd(1,4)
  If randy=1 Then iType(cyc)=13 
  If randy=2 Then iType(cyc)=5 
  If randy=3 Then iType(cyc)=4 
  If randy=4 Then iType(cyc)=3 
 EndIf
 ;house
 If stage=>6 And stage=<7
  If cyc=<6 Then randy=cyc Else randy=Rnd(1,6)
  If randy=1 Then iType(cyc)=13 
  If randy=2 Then iType(cyc)=5 
  If randy=3 Then iType(cyc)=7 
  If randy=4 Then iType(cyc)=3
  If randy=5 Then iType(cyc)=12 
  If randy=6 Then iType(cyc)=1 
 EndIf
 ;bar
 If stage=>8 And stage=<9
  If cyc=<6 Then randy=cyc Else randy=Rnd(1,6)
  If randy=1 Then iType(cyc)=9
  If randy=2 Then iType(cyc)=12 
  If randy=3 Then iType(cyc)=1
  If randy=4 Then iType(cyc)=7
  If randy=5 Then iType(cyc)=2 
  If randy=6 Then iType(cyc)=13 
 EndIf
 ;factory
 If stage=10
  If cyc=<8 Then randy=cyc Else randy=Rnd(1,8)
  If randy=1 Then iType(cyc)=3
  If randy=2 Then iType(cyc)=5
  If randy=3 Then iType(cyc)=10
  If randy=4 Then iType(cyc)=11
  If randy=5 Then iType(cyc)=12
  If randy=6 Then iType(cyc)=13 
  If randy=7 Then iType(cyc)=8 
  If randy=8 Then iType(cyc)=6
 EndIf
End Function

;DETERMINE STANDARD ITEM LAYOUT
Function GetStandardLayout(cyc)
 iX#(cyc)=Rnd(lFloorLeft#,lFloorRight#) : iZ#(cyc)=Rnd(lFloorBot#,lFloorTop#)
 ;ring
 If stage=1
  iX#(1)=125 : iZ#(1)=269
  iX#(2)=-22 : iZ#(2)=256
  iX#(3)=-16 : iZ#(3)=282
  iX#(4)=64 : iZ#(4)=-123
 EndIf
 ;entrance
 If stage=2
  iX#(1)=-181 : iZ#(1)=135
  iX#(2)=2 : iZ#(2)=-278
  iX#(3)=3 : iZ#(3)=-258
  iX#(4)=-74 : iZ#(4)=-112
 EndIf
 ;cage
 If stage=3
  iX#(1)=125 : iZ#(1)=269
  iX#(2)=-22 : iZ#(2)=256
  iX#(3)=-16 : iZ#(3)=282
  iX#(4)=67 : iZ#(4)=167
 EndIf
 ;city
 If stage=4
  iX#(1)=-352 : iZ#(1)=8
  iX#(2)=-65 : iZ#(2)=9
  iX#(3)=335 : iZ#(3)=-130
  iX#(4)=-341 : iZ#(4)=247
 EndIf
 ;streets
 If stage=5
  iX#(1)=-8 : iZ#(1)=-73
  iX#(2)=388 : iZ#(2)=333
  iX#(3)=169 : iZ#(3)=-117
  iX#(4)=-43 : iZ#(4)=-371
 EndIf
 ;house
 If stage=6
  iX#(1)=164 : iZ#(1)=-77
  iX#(2)=-82 : iZ#(2)=597
  iX#(3)=80 : iZ#(3)=108
  iX#(4)=152 : iZ#(4)=375
  iX#(5)=-64 : iZ#(5)=225
  iX#(6)=-64 : iZ#(6)=216
 EndIf
 ;garden
 If stage=7
  iX#(1)=-165 : iZ#(1)=65
  iX#(2)=87 : iZ#(2)=-616
  iX#(3)=-66 : iZ#(3)=-112
  iX#(4)=-165 : iZ#(4)=-385
  iX#(5)=56 : iZ#(5)=241
  iX#(6)=56 : iZ#(6)=-257
 EndIf
 ;bar
 If stage=8
  iX#(1)=-90 : iZ#(1)=-70
  iX#(2)=-90 : iZ#(2)=-60
  iX#(3)=-58 : iZ#(3)=243
  iX#(4)=124 : iZ#(4)=-245
  iX#(5)=101 : iZ#(5)=280
  iX#(6)=-112 : iZ#(6)=93
 EndIf
 ;club
 If stage=9
  iX#(1)=70 : iZ#(1)=56
  iX#(2)=-43 : iZ#(2)=-205
  iX#(3)=-43 : iZ#(3)=-223
  iX#(4)=-137 : iZ#(4)=5
  iX#(5)=-187 : iZ#(5)=227
  iX#(6)=-118 : iZ#(6)=-283
 EndIf
 ;factory
 If stage=10
  iX#(1)=227 : iZ#(1)=33
  iX#(2)=65 : iZ#(2)=180
  iX#(3)=-58 : iZ#(3)=78
  iX#(4)=-258 : iZ#(4)=81
  iX#(5)=-232 : iZ#(5)=135
  iX#(6)=-139 : iZ#(6)=-203
 EndIf
End Function

;FORCE ITEM OUT OF PLAYER
Function ForceOut(cyc,v)
 Repeat
  conflict=0
  MoveEntity p(cyc),0,0,1
  iX#(v)=EntityX(p(cyc)) : iZ#(v)=EntityZ(p(cyc))
  If iRider(v)>0 Then iX#(iRider(v))=iX#(v) : iZ#(iRider(v))=iZ#(v)
  If iHumanRider(v)>0 Then pX#(iHumanRider(v))=iX#(v) : pZ#(iHumanRider(v))=iZ#(v)
  If pX#(cyc)<iX#(v)+iDimX#(iType(v)) And pX#(cyc)>iX#(v)-iDimX#(iType(v)) And pZ#(cyc)<iZ#(v)+iDimZ#(iType(v)) And pZ#(cyc)>iZ#(v)-iDimZ#(iType(v)) And pY#(cyc)=>iY#(v) And pY#(cyc)<iY#(v)+iDimY#(iType(v))
   conflict=1	 
  EndIf
 Until conflict=0
End Function

;FORCE ACTORS OUT OF EACH OTHER
Function ForceOutActor(cyc,v)
 Repeat
  conflict=0
  If pX#(cyc)<pX#(v)+10 And pX#(cyc)>pX#(v)-10 And pZ#(cyc)<pZ#(v)+10 And pZ#(cyc)>pZ#(v)-10 And pY#(cyc)>pY#(v)-10 And pY#(cyc)<pY#(v)+10 And pAnim(cyc)=0 And pAnim(v)=0 And cyc<>v
   MoveEntity p(cyc),0,0,-1
   pX#(cyc)=EntityX(p(cyc)) : pZ#(cyc)=EntityZ(p(cyc))
   conflict=1	 
  EndIf
 Until conflict=0
End Function

;GET MARQUE MESSAGE
Function GetMarque(state)
 marMessage$=""
 ;start session messages STORY
 If state=0 And game=3
   If challenge=0 And pScore(player)<target And pScore(player)=>target-1000 Then marMessage$="You need "+(target-pScore(player))+"pts to clear this stage..."
   If challenge=1 And pMovesHit(player)<3 And 3-pMovesHit(player)>1 Then marMessage$="You need to hit "+(3-pMovesHit(player))+" more moves to clear this stage..."
   If challenge=1 And pMovesHit(player)<3 And 3-pMovesHit(player)=1 Then marMessage$="You need to hit 1 more move to clear this stage..."
   If challenge=2 And pScore(player)<target And pScore(player)=>target-1000 And pHealth(player)>optInjury Then marMessage$="You have "+(target-pScore(player))+"pts to score without losing more than "+(pHealth(player)-optInjury)+" health..."
   If challenge=3 And itemsleft>0 Then marMessage$="You need to destroy "+itemsleft+" more items to clear this stage..."
   If challenge=6 And pMovesHit(player)<3 And 3-pMovesHit(player)>1 Then marMessage$="You need to hit "+(3-pMovesHit(player))+" more good moves to clear this stage..."
   If challenge=6 And pMovesHit(player)<3 And 3-pMovesHit(player)=1 Then marMessage$="You need to hit 1 more good move to clear this stage..."
 EndIf
 ;start session messages INDY
 If state=0 And game=<1
  If no_plays>1
   If player<>leader And pScore(player)=>pScore(leader)-1000 Then marMessage$=charName$(pChar(player))+" needs "+(pScore(leader)-pScore(player))+"pts to take the lead..."
  EndIf
  If player=leader Or no_plays=1 
   If pScore(player)<HiScore(stage) And pScore(player)=>HiScore(stage)-1000 And game>0 Then marMessage$=charName$(pChar(player))+" needs "+(HiScore(stage)-pScore(player))+"pts to set a new record..."
  EndIf
 EndIf
 ;landed messages INDY
 If state=1 And game=<1
  If no_plays>1
   If player<>leader And pScore(player)=>pScore(leader) Then marMessage$=charName$(pChar(player))+" has TAKEN THE LEAD with "+pScore(player)+"pts!!!"
  EndIf
  If player=leader Or no_plays=1 
   If pScore(player)=>HiScore(stage) And game>0 Then marMessage$=charName$(pChar(player))+" has set a NEW RECORD of "+pScore(player)+"pts!!!"
  EndIf
  ;If pHealth(player)=0 Then marMessage$=charName$(pChar(player))+" has retired with a score of "+pScore(player)+"pts..."
 EndIf
 ;start session messages TEAMS
 If state=0 And game=2
  TeamScoreA=pScore(1)+pScore(2) : TeamScoreB=pScore(3)+pScore(4)
  If player=<2 And TeamScoreB>TeamScoreA And TeamScoreA=>TeamScoreB-1000 Then marMessage$=charName$(pChar(player))+" needs "+(TeamScoreB-TeamScoreA)+"pts to put their team in the lead..."
  If player=>3 And TeamScoreA>TeamScoreB And TeamScoreB=>TeamScoreA-1000 Then marMessage$=charName$(pChar(player))+" needs "+(TeamScoreA-TeamScoreB)+"pts to put their team in the lead..."
 EndIf
 ;landed messages TEAMS
 If state=1 And game=2
  TeamScoreA=pScore(1)+pScore(2) : TeamScoreB=pScore(3)+pScore(4)
  If player=<2 And TeamScoreA>TeamScoreB Then marMessage$=charName$(pChar(player))+"'s team are in the lead with "+TeamScoreA+"pts!!!"
  If player=>3 And TeamScoreB>TeamScoreA Then marMessage$=charName$(pChar(player))+"'s team are in the lead with "+TeamScoreB+"pts!!!"
  If player=leader And pScore(player)=>HiScore(stage) Then marMessage$=charName$(pChar(player))+" has set a NEW RECORD of "+pScore(player)+"pts!!!"
 EndIf
 If marMessage$<>"" Then marX#=900
End Function