;----------------------------------------------------------------------------------------
;BIG BUMPZ VALUES
;----------------------------------------------------------------------------------------

;CONSTANTS
.Options
Const FPS=30
Global no_plays=1,no_dummies=0,no_humans,no_chars,player,guysleft
Global optMove=1 ;movement style (0=sharp, 1-smooth)
Global filein,fileout,saver,loader
Global game=1 ;0=practice, 1=versus, 2=team, 3=career
Global matchstate,winner,leader,target,won
Global level,fulfilled,challenge ;0=target score
Global optMarque=1,marX#,marMessage$
Global go,gotim,played
;hi scores
Global Champ=1,OldChamp,ChampLine
Dim HiScore(10)
;story mode scores
Global completed,slot
Dim storyChar(3)
Dim storyProgress(3)
Dim storyHealth(3)
;options
Global optInjury=15 ;what health incurs injury?
Global optHotseat=1 ;1=after each jump, 2=after each BAD jump, 3=after a whole session
Global optDetail=1 ;0=reduce detail, 1=full
Global optGhost=1 ;should the game make obstacles transparent?

;PROMOS
.Promos
Global promo,promotim,actor,no_actors
Dim pSpeak(10),pSpeakTim(10),pSpeaking(10)
Dim tSpeak(5)
tSpeak(1)=LoadTexture("textures/speech/speak01.bmp")
tSpeak(2)=LoadTexture("textures/speech/speak02.bmp")
tSpeak(3)=LoadTexture("textures/speech/speak03.bmp")
tSpeak(4)=LoadTexture("textures/speech/speak04.bmp")
Dim PromoLength(200),PromoEnd(200),PromoCast(200)
;openers
PromoLength(0)=0 : PromoEnd(0)=0 : PromoCast(0)=0
PromoLength(1)=900 : PromoEnd(1)=100 : PromoCast(1)=1
PromoLength(2)=900 : PromoEnd(2)=101 : PromoCast(2)=2
PromoLength(3)=900 : PromoEnd(3)=102 : PromoCast(3)=3
PromoLength(4)=1000 : PromoEnd(4)=103 : PromoCast(4)=2
PromoLength(5)=1300 : PromoEnd(5)=104 : PromoCast(5)=3
PromoLength(6)=550 : PromoEnd(6)=105 : PromoCast(6)=2
PromoLength(7)=900 : PromoEnd(7)=106 : PromoCast(7)=2
PromoLength(8)=850 : PromoEnd(8)=107 : PromoCast(8)=2
PromoLength(9)=900 : PromoEnd(9)=108 : PromoCast(9)=3
PromoLength(10)=1200 : PromoEnd(10)=109 : PromoCast(10)=3
PromoLength(11)=1200 : PromoEnd(11)=110 : PromoCast(11)=3
PromoLength(12)=1200 : PromoEnd(12)=111 : PromoCast(12)=3
PromoLength(13)=900 : PromoEnd(13)=112 : PromoCast(13)=3
PromoLength(14)=1500 : PromoEnd(14)=113 : PromoCast(14)=2
PromoLength(15)=1400 : PromoEnd(15)=114 : PromoCast(15)=3
;closers
PromoLength(100)=350
PromoLength(101)=350
PromoLength(102)=350
PromoLength(103)=350
PromoLength(104)=350
PromoLength(105)=350
PromoLength(106)=350
PromoLength(107)=350
PromoLength(108)=350
PromoLength(109)=350
PromoLength(110)=350
PromoLength(111)=350
PromoLength(112)=350
PromoLength(113)=350
PromoLength(114)=1950
;hospital
PromoLength(200)=1050 : PromoEnd(200)=0 : PromoCast(200)=2

;KEYS
Global keyJump1=44,keyJump2=45,keyJump3=46,keyTurn=57
Global buttJump1=1,buttJump2=2,buttJump3=3,buttTurn=4
;key names
Dim Key$(255)
For count=0 To 255
 Key$(count)="?" 
Next
Key$(2)="1" : Key$(3)="2" : Key$(4)="3" : Key$(5)="4" : Key$(6)="5" : Key$(7)="6" : Key$(8)="7" : Key$(9)="8" : Key$(10)="9"
Key$(16)="Q" : Key$(17)="W" : Key$(18)="E" : Key$(19)="R" : Key$(20)="T" : Key$(21)="Y"
Key$(22)="U" : Key$(23)="I" : Key$(24)="O" : Key$(25)="P" : Key$(26)="[" : Key$(27)="]"
Key$(29)="Left Ctrl" : Key$(30)="A" : Key$(31)="S" : Key$(32)="D" : Key$(33)="F" : Key$(34)="G"
Key$(35)="H" : Key$(36)="J" : Key$(37)="K" : Key$(38)="L" : Key$(39)=";" : Key$(40)="'"
Key$(42)="Left Shift" : Key$(43)="\" : Key$(44)="Z" : Key$(45)="X" : Key$(46)="C" : Key$(47)="V"
Key$(48)="B" : Key$(49)="N" : Key$(50)="M" : Key$(51)="," : Key$(52)="." : Key$(53)="/"
Key$(54)="Right Shift" : Key$(56)="Left Alt" : Key$(157)="Right Ctrl" : Key$(184)="Right Alt"
Key$(57)="Space" : Key$(200)="Cursor Up" : Key$(208)="Cursor Down" 
Key$(203)="Cursor Left" : Key$(205)="Cursor Right"

;gggggggggggggg 2D GRAPHICS gggggggggggggggggggggggg
.Gfx
Global gMDickie2=LoadImage("gfx\mdlogo2.bmp")
MaskImage gMDickie2,255,0,255
Global gBumpz1=LoadImage("gfx\bumpz01.bmp")
MaskImage gBumpz1,255,0,255
Global gBumpz2=LoadImage("gfx\bumpz02.bmp")
MaskImage gBumpz2,255,0,255
Global gColour=LoadImage("gfx\colour.bmp")
MaskImage gColour,255,0,255
Global gNew=LoadImage("gfx\new.bmp")
MaskImage gNew,105,0,0
Global gBlackout=LoadImage("gfx\blackout.bmp")
MaskImage gBlackout,105,0,0
Global gStar=LoadImage("gfx\star.bmp")
MaskImage gStar,255,0,255
Global gBelt1=LoadImage("gfx\belt.bmp")
MaskImage gBelt1,255,0,255
Global gBelt2=LoadImage("gfx\bigbelt.bmp")
MaskImage gBelt2,255,0,255
Global gModel1=LoadImage("gfx\model1.bmp")
MaskImage gModel1,255,0,255
Global gModel2=LoadImage("gfx\model2.bmp")
MaskImage gModel2,255,0,255
;stages
Dim gStage(15)
gStage(1)=LoadImage("gfx/stage1.jpg")
gStage(2)=LoadImage("gfx/stage2.jpg")
gStage(3)=LoadImage("gfx/stage3.jpg")
gStage(4)=LoadImage("gfx/stage4.jpg")
gStage(5)=LoadImage("gfx/stage5.jpg")
gStage(6)=LoadImage("gfx/stage6.jpg")
gStage(7)=LoadImage("gfx/stage7.jpg")
gStage(8)=LoadImage("gfx/stage8.jpg")
gStage(9)=LoadImage("gfx/stage9.jpg")
gStage(10)=LoadImage("gfx/stage10.jpg")
;story levels
Dim gLevelA(15),gLevelB(15)
For count=1 To 15
 If count<10 Then gLevelA(count)=LoadImage("gfx/story/level0"+count+"a.bmp") : gLevelB(count)=LoadImage("gfx/story/level0"+count+"b.bmp")
 If count=>10 Then gLevelA(count)=LoadImage("gfx/story/level"+count+"a.bmp") : gLevelB(count)=LoadImage("gfx/story/level"+count+"b.bmp")
 MaskImage gLevelA(count),255,0,255
 MaskImage gLevelB(count),255,0,255
Next

;TEXTURES
Dim tBurn(2)
tBurn(1)=LoadTexture("items/burner1.bmp")
tBurn(2)=LoadTexture("items/burner2.bmp")
Global tCoal=LoadTexture("items/coal.bmp")
Global tCage=LoadTexture("world/cage/cage.bmp",4)
Global tMetal=LoadTexture("items/metal.bmp")
Global tGlass=LoadTexture("items/glass.jpg",4)
Global tGlassBroken=LoadTexture("items/glass_broken.bmp",4)
Global tGlassBroken2=LoadTexture("items/glass_broken2.bmp",4)
Global tSky=LoadTexture("world/sky.bmp")
Global tNightSky=LoadTexture("world/nightsky.bmp")
;blood
Dim tBlood(5)
tBlood(1)=LoadTexture("textures/blood/bloodmask01.bmp")
tBlood(2)=LoadTexture("textures/blood/bloodmask02.bmp")
tBlood(3)=LoadTexture("textures/blood/bloodmask03.bmp")
Dim tScar(5)
tScar(1)=LoadTexture("textures/blood/scarmask01.bmp")
tScar(2)=LoadTexture("textures/blood/scarmask02.bmp")
tScar(3)=LoadTexture("textures/blood/scarmask03.bmp")
tScar(4)=LoadTexture("textures/blood/scarmask04.bmp")
;videos
Global vid=1
Dim tVideo(9)
tVideo(1)=LoadTexture("world/arena/video01.jpg")
tVideo(2)=LoadTexture("world/arena/video02.jpg")
tVideo(3)=LoadTexture("world/arena/video03.jpg")
tVideo(4)=LoadTexture("world/arena/video04.jpg")
tVideo(5)=LoadTexture("world/arena/video05.jpg")
tVideo(6)=CreateTexture(256,256)
tVideo(7)=CreateTexture(256,256)
;crowd
Global crowder1=LoadTexture("world/arena/crowd01.bmp",4)
Global crowder2=LoadTexture("world/arena/crowd02.bmp",4)
Global crowder3=LoadTexture("world/arena/crowd03.bmp",4)
Global crowder4=LoadTexture("world/arena/crowd04.bmp",4)

;ssssssssssssssss SOUNDS ssssssssssssssssssssssssssssssss
.Sfx
Global chAmb,sAmb,sCrowd1,sCrowd2,chTheme
Global sWood=LoadSound("sfx/wood.wav")
Global sMetal=LoadSound("sfx/metal.wav")
Global sTrash=LoadSound("sfx/trash.wav")
Global sGlass=LoadSound("sfx/glass.wav")
Global sExplode=LoadSound("sfx/explode.wav")
Global sFall=LoadSound("sfx/fall.wav")
Global sStep1,sStep2
Global sStepSoft=LoadSound("sfx/step01.wav")
Global sStepMetal=LoadSound("sfx/step02.wav")
Global sStepGravel=LoadSound("sfx/step03.wav")
Dim chFire(20)
Dim chHumanFire(10)
Global sFire=LoadSound("sfx/fire.wav")
Global sBurn=LoadSound("sfx/burn.wav")
Global sBleed=LoadSound("sfx/bleed.wav")
Global sShuffle=LoadSound("sfx/shuffle.wav")
Global sCrowd=LoadSound("sfx/crowd1.wav")
Global sCheer1=LoadSound("sfx/crowd2.wav")
Global sCheer2=LoadSound("sfx/clap.wav")
Global sBoo1=LoadSound("sfx/crowd3.wav")
Global sBoo2=LoadSound("sfx/boo.wav")
Global sCity=LoadSound("sfx/city.wav")
Global sBar=LoadSound("sfx/bar.wav")
Dim sPain(5)
sPain(1)=LoadSound("sfx/pain1.wav")
sPain(2)=LoadSound("sfx/pain2.wav")
sPain(3)=LoadSound("sfx/pain3.wav")
sPain(4)=LoadSound("sfx/pain4.wav")
sPain(5)=LoadSound("sfx/pain5.wav")
Global sClick=LoadSound("sfx/switch.wav")
;menu FX
Global sMenuBrowse=LoadSound("sfx/menu1.wav")
Global sMenuSelect=LoadSound("sfx/menu2.wav")
Global sMenuGo=LoadSound("sfx/menu3.wav")
Global sMenuBack=LoadSound("sfx/menu4.wav")

;pppppppppppppppppp PLAYER ARRAYS ppppppppppppppppppppppppp
.Player
Dim p(10)
Dim pShadow(10)
Dim pChar(10)
Dim pX#(10)
Dim pY#(10)
Dim pZ#(10)
Dim pOldX#(10)
Dim pOldY#(10)
Dim pOldZ#(10)
Dim pFoc(10)
Dim pXA#(10)
Dim pYA#(10)
Dim pZA#(10)
Dim pTA#(10)
Dim pState(10)
Dim pOldState(10)
Dim pReady(10)
Dim pInside(10)
Dim pExcusedWorld(10)
Dim pFriction(10)
Dim pFlyY#(10)
Dim pFlyZ#(10)
Dim pDir(10)
Dim pRunUp#(10)
Dim pJump(10)
Dim pJump1(10)
Dim pJump2(10)
Dim pJump3(10)
Dim pCarrying(10)
Dim pBloody(10)
Dim pSeated(10)
Dim pStepTim(10)
Dim pXRotate#(10)
Dim pYRotate#(10)
Dim pMovesHit(10)
;player as an item
Dim pCrashed(10)
Dim pOrigX#(10)
Dim pOrigZ#(10)
Dim pFalling(10)
Dim pBase(10)
Dim pBurning(10)
;scoring
Dim pLanded(10) ;0=bad, 1=good
Dim pMove$(10)
Dim pScore(10)
Dim pScoreMove(10)
Dim pScoreDist(10)
Dim pScoreItem(10)
Global TeamScoreA,TeamScoreB
;atts
Dim pHealth(10)
Dim pOldHealth(10)
Dim pSpeed#(10)
Dim attName$(10)
;controllers
Dim pControl(10)
Dim cUp(10)
Dim cDown(10)
Dim cLeft(10)
Dim cRight(10)
Dim cJump1(10)
Dim cJump2(10)
Dim cJump3(10)
Dim cTurn(10)
Dim cCombo(10) 
;animation
Dim pAnim(10)
Dim pAnimTim(10)

;CREATION
.Creator
Global cliptex=1,clipr=255,clipg=255,clipb=255
Dim limb(10,18);(player,limb)
Dim texlimb(10,18);(player,limb)
Dim rlimb(10,18)
Dim glimb(10,18)
Dim blimb(10,18)
Dim chartex(60,18);(character ID,limb texture)
Dim rchar(60,18)
Dim gchar(60,18)
Dim bchar(60,18)
Dim charPhoto(60)
Dim charName$(60)
Global no_models=15
Dim charModel(60)
Dim charJump1(60)
Dim charJump2(60)
Dim charJump3(60)
Global charLimit=28
Global no_cameos=7

;jjjjjjjjjjjjjjj MOVES jjjjjjjjjjjjjjjjjjjjjjjjjj
.Moves
Global no_moves=9
Dim mDir$(10)
Dim mXRotate#(10)
Dim mYRotate#(10)
Dim mRoType(10) ;0=Y, 1=Z
;splash
mDir$(1)="model/fly_splash.3ds"
mXRotate#(1)=10 : mYRotate#(1)=6
mRoType(1)=0
;ball
mDir$(2)="model/fly_ball.3ds"
mXRotate#(2)=20 : mYRotate#(2)=20
mRoType(2)=0
;swanton
mDir$(3)="model/fly_swan.3ds"
mXRotate#(3)=7 : mYRotate#(3)=3
mRoType(3)=0
;leg drop
mDir$(4)="model/fly_leg.3ds"
mXRotate#(4)=11 : mYRotate#(4)=11
mRoType(4)=0
;elbow drop
mDir$(5)="model/fly_elbow.3ds"
mXRotate#(5)=6 : mYRotate#(5)=3
mRoType(5)=1
;dream
mDir$(6)="model/fly_dream.3ds"
mXRotate#(6)=15 : mYRotate#(6)=15
mRoType(6)=0
;sumo
mDir$(7)="model/fly_sumo.3ds"
mXRotate#(7)=7 : mYRotate#(7)=6
mRoType(7)=0
;5 star splash
mDir$(8)="model/fly_5star.3ds"
mXRotate#(8)=15 : mYRotate#(8)=10
mRoType(8)=0
;stupid
mDir$(9)="model/fly_stupid.3ds"
mXRotate#(9)=5 : mYRotate#(9)=5
mRoType(9)=0

;wwwwwwwwwwwwwwwwwwwww WORLD ARRAYS wwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwww
.World
Global cam,camfoc,camtype,alphy#
Global arena,cage,sky,videoScreen,ropes01,ropes02,ropes03
Global stage=1,no_blocks,no_stages=10
Global lGround#,lPlatform#,lEdge#,lRunEdge#
Global lFloorLeft#,lFloorRight#,lFloorTop#,lFloorBot#
Global lPlatLeft#,lPlatRight#,lPlatTop#,lPlatBot#
Global lDist1#,lDist2#,facedownA#,faceupA#
Global optCrowd,optVideo,optAtmos=2,optDisco
Dim BlockX1#(15)
Dim BlockX2#(15)
Dim BlockZ1#(15)
Dim BlockZ2#(15)
Dim BlockY1#(15)
Dim BlockY2#(15)
Dim BlockCam(15)

;iiiiiiiiiiiiiiiiiiiiiii ITEMS iiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiii
.Items
Global no_items=4,itemSelection,itemLayout,itemsleft
;state
Dim i(20)
Dim iType(20)
Dim iX#(20)
Dim iY#(20)
Dim iZ#(20)
Dim iA#(20)
Dim iState(20)
Dim iCrashed(20)
Dim iOrigX#(20)
Dim iOrigZ#(20)
Dim iFalling(20)
Dim iBase(20)
Dim iRider(20)
Dim iHumanRider(20)
Dim iBurning(20)
Dim iTimer(20)
;type
Dim iDir$(20)
Dim iDimX#(20)
Dim iDimY#(20)
Dim iDimZ#(20)
Dim iSound(20)
Dim iGoodY#(20)
Dim iBrokenY#(20)
Dim iDamage(20)
Dim iScore(20)
Dim iStackable(20)
Dim iFlammable(20)
Dim iBlockable(20)
;human as an item
Global HumanX#=9,HumanY#=15,HumanZ#=9
;DATA
Global items_available=13
;table
iDir$(1)="items/table.3ds"
iSound(1)=sWood
iDimX#(1)=23 : iDimY#(1)=17 : iDimZ#(1)=12
iGoodY#(1)=2 : iBrokenY#(1)=10
iDamage(1)=4 : iScore(1)=150
iStackable(1)=1 : iFlammable(1)=1 : iBlockable(1)=1
;announce desk
iDir$(2)="items/announce.3ds"
iSound(2)=sWood
iDimX#(2)=22 : iDimY#(2)=17 : iDimZ#(2)=11
iGoodY#(2)=2 : iBrokenY#(2)=10
iDamage(2)=5 : iScore(2)=150
iStackable(2)=1 : iFlammable(2)=1 : iBlockable(2)=1
;ladder
iDir$(3)="items/ladder.3ds"
iSound(3)=sMetal
iDimX#(3)=16 : iDimY#(3)=40 : iDimZ#(3)=9
iGoodY#(3)=0 : iBrokenY#(3)=10
iDamage(3)=8 : iScore(3)=250
iStackable(3)=0 : iFlammable(3)=1 : iBlockable(3)=1
;barbed wire
iDir$(4)="items/crate.3ds"
iSound(4)=sTrash
iDimX#(4)=13 : iDimY#(4)=18 : iDimZ#(4)=13
iGoodY#(4)=1 : iBrokenY#(4)=10
iDamage(4)=8 : iScore(4)=250
iStackable(4)=1 : iFlammable(4)=0 : iBlockable(4)=1
;crate
iDir$(5)="items/crate.3ds"
iSound(5)=sWood
iDimX#(5)=13 : iDimY#(5)=18 : iDimZ#(5)=13
iGoodY#(5)=1 : iBrokenY#(5)=10
iDamage(5)=4 : iScore(5)=150
iStackable(5)=1 : iFlammable(5)=1 : iBlockable(5)=1
;TNT
iDir$(6)="items/tnt.3ds"
iSound(6)=sExplode
iDimX#(6)=10 : iDimY#(6)=10 : iDimZ#(6)=10
iGoodY#(6)=15 : iBrokenY#(6)=15
iDamage(6)=20 : iScore(6)=500
iStackable(6)=0 : iFlammable(6)=0 : iBlockable(6)=0
;glass
iDir$(7)="items/glass.3ds"
iSound(7)=sGlass
iDimX#(7)=15 : iDimY#(7)=25 : iDimZ#(7)=6
iGoodY#(7)=2 : iBrokenY#(7)=12
iDamage(7)=12 : iScore(7)=350
iStackable(7)=0 : iFlammable(7)=0 : iBlockable(7)=1
;glass box
iDir$(8)="items/crate.3ds"
iSound(8)=sGlass
iDimX#(8)=13 : iDimY#(8)=18 : iDimZ#(8)=13
iGoodY#(8)=1 : iBrokenY#(8)=10
iDamage(8)=12 : iScore(8)=350
iStackable(8)=1 : iFlammable(8)=0 : iBlockable(8)=1
;glass table
iDir$(9)="items/table.3ds"
iSound(9)=sGlass
iDimX#(9)=23 : iDimY#(9)=17 : iDimZ#(9)=12
iGoodY#(9)=2 : iBrokenY#(9)=10
iDamage(9)=12 : iScore(9)=350
iStackable(9)=1 : iFlammable(9)=0 : iBlockable(9)=1
;metal box
iDir$(10)="items/crate.3ds"
iSound(10)=sMetal
iDimX#(10)=13 : iDimY#(10)=18 : iDimZ#(10)=13
iGoodY#(10)=1 : iBrokenY#(10)=10
iDamage(10)=8 : iScore(10)=250
iStackable(10)=1 : iFlammable(10)=1 : iBlockable(10)=1
;metal table
iDir$(11)="items/table.3ds"
iSound(11)=sMetal
iDimX#(11)=23 : iDimY#(11)=17 : iDimZ#(11)=12
iGoodY#(11)=2 : iBrokenY#(11)=10
iDamage(11)=8 : iScore(11)=250
iStackable(11)=1 : iFlammable(11)=1 : iBlockable(11)=1
;chair
iDir$(12)="items/chair.3ds"
iSound(12)=sMetal
iDimX#(12)=12: iDimY#(12)=20 : iDimZ#(12)=13
iGoodY#(12)=3 : iBrokenY#(12)=16
iDamage(12)=6 : iScore(12)=250
iStackable(12)=0 : iFlammable(12)=1 : iBlockable(12)=1
;trashcan
iDir$(13)="items/trashcan.3ds"
iSound(13)=sTrash
iDimX#(13)=12 : iDimY#(13)=22 : iDimZ#(13)=12
iGoodY#(13)=1 : iBrokenY#(13)=13
iDamage(13)=6 : iScore(13)=200
iStackable(13)=1 : iFlammable(13)=1 : iBlockable(13)=1

;ttttttttttttttttttttttttttttttttttt TEXT tttttttttttttttttttttttttttttttt
.Texty
Dim textModel$(15)
textModel$(1)="Thin"
textModel$(2)="Normal"
textModel$(3)="Fat"
textModel$(4)="Pony Tail"
textModel$(5)="Female"
textModel$(6)="Skirt"
textModel$(7)="Hat"
textModel$(8)="Steroids"
textModel$(9)="Fringe"
textModel$(10)="Quiff"
textModel$(11)="Balding"
textModel$(12)="Afro"
textModel$(13)="Full Hair"
textModel$(14)="Legend"
textModel$(15)="Mohican"
Dim textJump$(15)
textJump$(1)="Splash"
textJump$(2)="Ball"
textJump$(3)="Swanton"
textJump$(4)="Leg Drop"
textJump$(5)="Elbow Drop"
textJump$(6)="Dream"
textJump$(7)="Sumo"
textJump$(8)="5 Star"
textJump$(9)="Clueless"
Dim textStage$(15)
textStage$(1)="Wrestling Ring"
textStage$(2)="Entrance Way"
textStage$(3)="Steel Cage"
textStage$(4)="Skyscraper"
textStage$(5)="Streets"
textStage$(6)="House"
textStage$(7)="Garden"
textStage$(8)="Bar"
textStage$(9)="Dance Floor"
textStage$(10)="Factory"
Dim textLimb$(20)
textLimb$(0)="Face"
textLimb$(1)="Short Hair"
textLimb$(2)="Long Hair"
textLimb$(3)="Neck"
textLimb$(4)="Chest"
textLimb$(5)="Back"
textLimb$(6)="Right Bicep"
textLimb$(7)="Left Bicep"
textLimb$(8)="Right Arm"
textLimb$(9)="Left Arm"
textLimb$(10)="Right Hand"
textLimb$(11)="Left Hand"
textLimb$(12)="Hips"
textLimb$(13)="Right Thigh"
textLimb$(14)="Left Thigh"
textLimb$(15)="Right Shin"
textLimb$(16)="Left Shin"
textLimb$(17)="Right Foot"
textLimb$(18)="Left Foot"
Dim textLevel$(15)
textLevel$(1)="Monkey See..."
textLevel$(2)="Show Off"
textLevel$(3)="Street Magic"
textLevel$(4)="Coffee 'Break'"
textLevel$(5)="Drinking Games"
textLevel$(6)="The Tryouts"
textLevel$(7)="Leap of Faith"
textLevel$(8)="Grand Entrance"
textLevel$(9)="First Pro Match"
textLevel$(10)="Back to Basics"
textLevel$(11)="Subdued Entrance"
textLevel$(12)="Protesticide"
textLevel$(13)="Hardcore!"
textLevel$(14)="Reflections"
textLevel$(15)="The Main Event"