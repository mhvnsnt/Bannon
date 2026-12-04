;//////////////////////////////////////////////////////////////////////////////
;---------------------------- SURE SHOT: VARIABLES ----------------------------
;//////////////////////////////////////////////////////////////////////////////

;STRUCTURE
Const FPS=30
Global go,gotim,keytim,foc
Global filein,fileout,saver,loader
Global screen,screenAgenda
Global optPause
;progress
Global game,gamState ;0=intro,1=game,2=victory,3=failed
Global gamStage=1,gamProgress=1,gamCompleted
Global gamEnemies,gamStance,gamRope,gamTime=4
Dim gamHiScore(25)
Dim gamAtmos(6)
gamAtmos(1)=5
gamAtmos(2)=4
gamAtmos(3)=1
gamAtmos(4)=2
gamAtmos(5)=3
gamAtmos(6)=4

;OPTIONS
.Options
Global optRes=2,currRes=2
Global optDisplay=2 ;0=none, 1=data only, 2=logo & data
Global optControls=1 ;show control reminder?
Global optStage=1,optAtmos=2
Global optStance=1 ;0=lying,1=squatting,2=standing
Global optBullets=0 ;0=normal, 1=laser, 2=paintball, 3=explosive
Global optBury=0 ;0=vanish enemies, 1=bury enemies
Global optLine=1 ;0=never, 1=if no rope, 2=always
Global optRope=1 ;rope bomb on or off?
Global optHealth=1 ;health bars on/off?
Global optTags=1 ;hostage tags on/off?
Global optEnemies,optSequence

;----------------------- SOUND -------------------------
.Sound
Global chTheme,chAmbience,sAmbience,chChopper
Global sIntro=LoadSound("Sound/Intro.wav")
Global sCheer=LoadSound("Sound/Cheer.wav")
Global sJingle=LoadSound("Sound/Jingle.wav")
Global sTheme=LoadSound("Sound/Theme.wav")
Global sMenuBrowse=LoadSound("Sound/Menu Browse.wav")
Global sMenuSelect=LoadSound("Sound/Menu Select.wav")
Global sMenuGo=LoadSound("Sound/Menu Go.wav")
Global sMenuBack=LoadSound("Sound/Menu Back.wav")
Global sCamera=LoadSound("Sound/Camera.wav")
Global sRicochet=LoadSound("Sound/Ricochet.wav")
Global sFall=LoadSound("Sound/Fall.wav")
Global sShuffle=LoadSound("Sound/Shuffle.wav")
Global sStep=LoadSound("Sound/Step.wav")
Global sExplode=LoadSound("Sound/Explode.wav")
Global sElectric=LoadSound("Sound/Electric.wav")
Global sSwing=LoadSound("Sound/Swing.wav")
Global sChopper=LoadSound("Sound/Chopper.wav")
Dim sShot(3)
sShot(1)=LoadSound("Sound/Shot01.wav")
sShot(2)=LoadSound("Sound/Shot02.wav")
sShot(3)=LoadSound("Sound/Laser.wav")
Dim sImpact(3)
sImpact(1)=LoadSound("Sound/Impact01.wav")
sImpact(2)=LoadSound("Sound/Impact02.wav")
sImpact(3)=LoadSound("Sound/Impact03.wav")
Dim sBleed(3)
sBleed(1)=LoadSound("Sound/Bleed01.wav")
sBleed(2)=LoadSound("Sound/Bleed02.wav")
sBleed(3)=LoadSound("Sound/Bleed03.wav")
Dim sPain(3)
sPain(1)=LoadSound("Sound/Pain01.wav")
sPain(2)=LoadSound("Sound/Pain02.wav")
sPain(3)=LoadSound("Sound/Pain03.wav")

;--------------------- GRAPHICS ------------------------
.Images
;variables
Dim font(10)
Dim fontStencil(10)
Global gLogoA,gLogoB,gMDickie
Global gMenuA,gMenuB,gTile
Global gOptionA,gOptionB
Global gAreaClear,gAreaFail
Global gMedalA,gMedalB,gMedalC
Global gBorder,gAreaBorder,gHighlighter
Dim gResult(5)
Dim gArea(10)
Dim gStage(30)
Global gClock
Dim gAtmos(6)
Global gStoryBorder
Dim gStory(15)
Global gControls
;LOADING PROCESS
Function LoadImages()
 ;basic fonts
 font(0)=LoadFont("helvetica",11,1,0,0)
 font(1)=LoadFont("helvetica",15,1,0,0)
 font(2)=LoadFont("helvetica",20,1,1,0)
 font(3)=LoadFont("helvetica",25,1,0,0)
 font(4)=LoadFont("helvetica",36,1,0,0)
 font(5)=LoadFont("helvetica",45,1,0,0)
 ;stencil fonts
 fontStencil(0)=LoadFont("Stencil.ttf",12,0,0,0)
 fontStencil(1)=LoadFont("Stencil.ttf",14,0,0,0)
 fontStencil(2)=LoadFont("Stencil.ttf",16,0,0,0)
 fontStencil(3)=LoadFont("Stencil.ttf",18,0,0,0)
 fontStencil(4)=LoadFont("Stencil.ttf",20,0,0,0) 
 fontStencil(5)=LoadFont("Stencil.ttf",22,0,0,0)
 fontStencil(6)=LoadFont("Stencil.ttf",36,0,0,0)
 ;logos
 gTile=LoadImage("Graphics/Tile.JPG")
 MaskImage gTile,0,100,0
 gLogoA=LoadImage("Graphics/LogoA.png")
 MaskImage gLogoA,0,100,0
 gLogoB=LoadImage("Graphics/LogoB.bmp")
 MaskImage gLogoB,0,100,0
 gMDickie=LoadImage("Graphics/MDickie.bmp")
 MaskImage gMDickie,255,0,255
 ;menus
 gMenuA=LoadImage("Graphics/MenuA.bmp")
 MaskImage gMenuA,0,100,0
 gMenuB=LoadImage("Graphics/MenuB.bmp")
 MaskImage gMenuB,0,100,0
 gOptionA=LoadImage("Graphics/OptionA.bmp")
 MaskImage gOptionA,0,100,0
 gOptionB=LoadImage("Graphics/OptionB.bmp")
 MaskImage gOptionB,0,100,0
 ;area texts
 gAreaClear=LoadImage("Graphics/Area_Clear.png")
 MaskImage gAreaClear,255,0,255
 gAreaFail=LoadImage("Graphics/Area_Fail.png")
 MaskImage gAreaFail,255,0,255
 ;medals
 gMedalA=LoadImage("Graphics/MedalA.bmp")
 MaskImage gMedalA,255,0,255
 gMedalB=LoadImage("Graphics/MedalB.bmp")
 MaskImage gMedalB,255,0,255
 gMedalC=LoadImage("Graphics/MedalC.bmp")
 MaskImage gMedalC,255,0,255
 ;stage shots
 gBorder=LoadImage("Graphics/Stages/Border.bmp")
 MaskImage gBorder,255,0,255
 For count=0 To 28
  gStage(count)=LoadImage("Graphics/Stages/Stage"+Dig$(count,10)+".JPG")
  MaskImage gStage(count),255,0,255
 Next
 ;area displays
 For count=1 To 5
  gArea(count)=LoadImage("Graphics/Areas/Area"+count+"A.JPG")
  MaskImage gArea(count),255,0,255
  gArea(count+5)=LoadImage("Graphics/Areas/Area"+count+"B.JPG")
  MaskImage gArea(count+5),255,0,255
 Next
 gAreaBorder=LoadImage("Graphics/Areas/Border.bmp")
 MaskImage gAreaBorder,255,0,255
 gHighlighter=LoadImage("Graphics/Areas/Highlighter.bmp")
 MaskImage gHighlighter,255,0,255
 ;result icons
 gResult(0)=LoadImage("Graphics/Areas/Result_Void.bmp")
 gResult(1)=LoadImage("Graphics/Areas/Result_Complete.bmp")
 gResult(2)=LoadImage("Graphics/Areas/Result_Gold.bmp")
 gResult(3)=LoadImage("Graphics/Areas/Result_Silver.bmp")
 gResult(4)=LoadImage("Graphics/Areas/Result_Bronze.bmp")
 gResult(5)=LoadImage("Graphics/Areas/Result_Circler.bmp")
 For count=0 To 5
  MaskImage gResult(count),255,0,255
 Next
 ;clock segments
 gClock=LoadImage("Graphics/Clock/Wheel.bmp")
 MaskImage gClock,255,0,255
 For count=1 To 6
  gAtmos(count)=LoadImage("Graphics/Clock/Atmos0"+count+".bmp")
  MaskImage gAtmos(count),255,0,255
 Next
 ;story photos
 For count=1 To 13 
  gStory(count)=LoadImage("Graphics/Story/Story"+Dig$(count,10)+".JPG")
  MaskImage gStory(count),255,0,255
 Next
 gStoryBorder=LoadImage("Graphics/Story/Border.png")
 MaskImage gStoryBorder,255,0,255
 ;control reminder
 gControls=LoadImage("Graphics/Controls.png")
 MaskImage gControls,255,0,255
End Function

;--------------------- TEXTURES ------------------------
.Textures
;variables
Global tWater,tFenceA,tFenceB,tCrowd
Global tLine,tCableA,tCableB
Dim tTree(5)
Dim tMouth(5)
Dim tMessage(5)
Global tHealthBar
Dim tHealth(2)
;LOADING PROCESS
Function LoadTextures()
 ;mouth expressions
 tMouth(0)=LoadTexture("Characters/Expressions/Mouth00.JPG") 
 tMouth(1)=LoadTexture("Characters/Expressions/Mouth01.JPG")
 tMouth(2)=LoadTexture("Characters/Expressions/Mouth02.JPG")
 tMouth(3)=LoadTexture("Characters/Expressions/Mouth03.JPG")
 tMouth(4)=LoadTexture("Characters/Expressions/Mouth04.JPG")
 tMouth(5)=LoadTexture("Characters/Expressions/Mouth05.JPG")
 ;health sprites
 tHealthBar=LoadTexture("World/Sprites/HealthA.JPG") 
 tHealth(1)=LoadTexture("World/Sprites/HealthB.JPG") 
 tHealth(2)=LoadTexture("World/Sprites/HealthB.JPG")   
 ;hostage messages
 tMessage(1)=LoadTexture("World/Sprites/MessageA.bmp",4) 
 tMessage(2)=LoadTexture("World/Sprites/MessageB.bmp",4)
 tMessage(3)=LoadTexture("World/Sprites/MessageC.bmp",4)
 tMessage(4)=LoadTexture("World/Sprites/MessageD.bmp",4)
 ;world
 tTree(1)=LoadTexture("World/Props/Tree01.bmp",4) 
 tTree(2)=LoadTexture("World/Props/Tree02.bmp",4) 
 tWater=LoadTexture("World/Props/Water.JPG") 
 tFenceA=LoadTexture("World/Props/FenceA.bmp",4)
 tFenceB=LoadTexture("World/Props/FenceB.bmp",4)  
 tCrowd=LoadTexture("World/Props/Crowd.png",4) 
 tLine=LoadTexture("World/Sprites/LineOfSight.JPG")  
 tCableA=LoadTexture("World/Props/CableA.JPG") 
 tCableB=LoadTexture("World/Props/CableB.bmp",4) 
End Function

;----------------------- WORLD -------------------------
.World
Global world
Global wNorth#,wSouth#,wEast#,wWest#
Global wTop#,wGround#
Global wStageX#,wStageZ#
Global wLine,wWaterFlow#
;CAMERA
Global cam,camPivot
Global camType,camTim,camSpeed#
Global camX#,camY#,camZ#
Global camTX#,camTY#,camTZ#
Global dummy
Dim camName$(10)
camName$(0)="Manual"
camName$(1)="Lowered"
camName$(2)="Level"
camName$(3)="Raised"
camName$(4)="Bird's Eye View"
camName$(5)="High Angle"
camName$(6)="Low Angle"
camName$(7)="Over-The-Shoulder"
camName$(8)="First-Person"
camName$(9)="Worm's Eye View"
camName$(10)="Distant"
;lighting
Global light,lightPivot
Global lightX#,lightZ#
Global lightTX#,lightTZ#

;-------------------- PLAYERS -------------------------
.Players
Global no_plays=20
Dim p(20)
Dim pType(20)
Dim pX#(20)
Dim pY#(20)
Dim pZ#(20)
Dim pOldX#(20)
Dim pOldY#(20)
Dim pOldZ#(20)
Dim pA#(20)
;status
Dim pOut(20)
Dim pHealth(20)
Dim pTag(20)
;AI
Dim pTX#(20)
Dim pTZ#(20)
Dim pTA#(20)
Dim pSatisfied(20)
Dim pNowhere(20)
;triggers
Dim cFire(20)
Dim pFireTim(20)
Dim cRope(20)
Dim cBomb(20)
;animation
Dim pSeq(20,110)
Dim pAnim(20)
Dim pAnimTim(20)
Dim pOldAnim(20)
Dim pStepTim(20)
;additional
Dim pMouth(20)
Dim pShadow(20)
;ENEMIES
Global no_enemies=15,no_seqs=9
Dim enemyType(20)
Dim enemyTim(20)
;properties
Dim eName$(20)
Dim eHealth(20)
Dim eSpeed#(20)
Dim eEvasion(20)
Dim eRange(20)

;------------------ PYROTECHNICS ----------------------
.Pyro
;bullets
Global bulletCount,no_bullets=30
Dim bullet(no_bullets)
Dim bulletX#(no_bullets)
Dim bulletY#(no_bullets)
Dim bulletZ#(no_bullets)
Dim bulletA#(no_bullets)
Dim bulletState(no_bullets)
Dim bulletTim(no_bullets)
;explosions
Global exCount,no_explodes=30
Dim ex(no_explodes)
Dim exType(no_explodes) ;0=impact,1=bomb
Dim exX#(no_explodes)
Dim exY#(no_explodes)
Dim exZ#(no_explodes)
Dim exAlpha#(no_explodes)
Dim exTim(no_explodes)
Dim exState(no_explodes)
;rope
Global rope,ropeBomb,ropeTim
Global ropeX#,ropeY#,ropeZ#
Global ropeState,ropeOldState ;0=used,1=static,2=tugged


;TEXTS
.Texts
;area names
Dim textArea$(5)
textArea$(1)="Woods"
textArea$(2)="Plains"
textArea$(3)="Base"
textArea$(4)="Mountains"
textArea$(5)="Coast"
;stage names
Dim textStage$(30)
textStage$(0)="Random"
textStage$(1)="Area 1:1" : textStage$(2)="Area 1:2" : textStage$(3)="Area 1:3"
textStage$(4)="Area 1:4" : textStage$(5)="Area 1:5"
textStage$(6)="Area 2:1" : textStage$(7)="Area 2:2" : textStage$(8)="Area 2:3"
textStage$(9)="Area 2:4" : textStage$(10)="Area 2:5"
textStage$(11)="Area 3:1" : textStage$(12)="Area 3:2" : textStage$(13)="Area 3:3"
textStage$(14)="Area 3:4" : textStage$(15)="Area 3:5"
textStage$(16)="Area 4:1" : textStage$(17)="Area 4:2" : textStage$(18)="Area 4:3"
textStage$(19)="Area 4:4" : textStage$(20)="Area 4:5"
textStage$(21)="Area 5:1" : textStage$(22)="Area 5:2" : textStage$(23)="Area 5:3"
textStage$(24)="Area 5:4" : textStage$(25)="Area 5:5"
textStage$(26)="MDickie Show"
textStage$(27)="Wrestling MPire"
textStage$(28)="Popscene"
;atmospheres
Dim textAtmos$(15)
textAtmos$(0)="None"
textAtmos$(1)="Dawn"
textAtmos$(2)="Daylight"
textAtmos$(3)="Dusk"
textAtmos$(4)="Twilight"
textAtmos$(5)="Night" 
textAtmos$(6)="Bright"
textAtmos$(7)="Yellow"
textAtmos$(8)="Orange"
textAtmos$(9)="Red"
textAtmos$(10)="Purple"
textAtmos$(11)="Green"
textAtmos$(12)="Random"
;stance names
Dim textStance$(5)
textStance$(0)="Lying"
textStance$(1)="Kneeling"
textStance$(2)="Standing"
;rope types
Dim textRope$(5)
textRope$(0)="None"
textRope$(1)="Rope Bomb"
textRope$(2)="Electric Cable"
;enemies & sequences
Global textEnemies$,textSequence$
;OPTIONS
;on/off
Dim textOnOff$(1)
textOnOff$(0)="Off"
textOnOff$(1)="On"
;resolution
Dim textRes$(3)
textRes$(0)="320 x 240"
textRes$(1)="640 x 480"
textRes$(2)="800 x 600"
textRes$(3)="1024 x 768"
;display
Dim textDisplay$(2)
textDisplay$(0)="None"
textDisplay$(1)="Data Only"
textDisplay$(2)="Logo & Data"
;learning line
Dim textLine$(2)
textLine$(0)="Never"
textLine$(1)="Only If No Rope"
textLine$(2)="Always"
;enemy removal
Dim textBury$(2)
textBury$(0)="Vanish"
textBury$(1)="Bury"
;bullet names
Dim textBullets$(5)
textBullets$(0)="Normal"
textBullets$(1)="Lasers"
textBullets$(2)="Paintball"
textBullets$(3)="Explosive!"