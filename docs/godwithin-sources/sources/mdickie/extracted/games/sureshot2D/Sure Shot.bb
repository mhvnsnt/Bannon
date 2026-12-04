;-------------------------------------------------------------------------
;/////////////////////////////// SURE SHOT ///////////////////////////////
;-------------------------------------------------------------------------
;~~~~~~~~~~~~~~~~~~~~~ Copyright © Mat Dickie 2002 ~~~~~~~~~~~~~~~~~~~~~~~
;~~~~~~~~~~ This program may not be re-released under any other ~~~~~~~~~~
;~~~~~~~ identity or sold commercially without express permission. ~~~~~~~
;~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

Graphics 800,600,16,1
SetBuffer BackBuffer()
AutoMidHandle True
SeedRnd(MilliSecs()) 

;Global VARS
Global tcount=0, frate=60
Global gameover=0 ;1=player win, 2=player lose
Global enemies, hosthelp, game=1, progress=1 

;//////// Fonts
Global font1=LoadFont("helvetica",15,1,0,0)
Global font2=LoadFont("helvetica",25,1,0,0)
Global font3=LoadFont("helvetica",40,1,0,0)
Global gMDickie1=LoadImage("gfx/mdlogo1.bmp")
MaskImage gMDickie1,255,0,255
Global gMDickie2=LoadImage("gfx/mdlogo2.bmp")
MaskImage gMDickie2,255,0,255
Global gLogo2=LoadImage("gfx\surelogo2.bmp")
MaskImage gLogo2,255,0,255
;intro graphics
Dim p(5) 
p(1)=LoadAnimImage("gfx\P1.bmp",120,120,0,12)
MaskImage p(1),255,0,255
p(2)=LoadAnimImage("gfx\P2.bmp",120,120,0,12)
MaskImage p(2),255,0,255
Global gMtendo=LoadImage("gfx\mtendo.bmp")
MaskImage gMtendo,255,0,255
Global gMDega=LoadImage("gfx\mdega.bmp")
MaskImage gMDega,255,0,255
Global sBling=LoadSound("sfx\mtendo.wav")
Global sShot1=LoadSound("sfx/shot1.wav")
;////////// STARTUP ///////////////////////////////////////////////////
Startup()
Function Startup() 
 ;frame rate
 timer=CreateTimer(frate)
 gotim=0 : logox=400 : logoy=300 : p1frame=0 : p2frame=0 : logo=0
 p1bullx=-100 : p2bullx=-100
 While go=0 
  frames=WaitTimer(timer)
  For tcount=1 To frames
	ClsColor 0,55,0
	Cls
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	gotim=gotim+1
	If gotim>20 
	 If KeyDown(1) Then End
	 If KeyDown(28) Then go=1
	EndIf
	If gotim>1000 Then go=1
	
	;ROUTINE
	;Nintendo on 
    If gotim=100 Then PlaySound sBling : logo=1 : logox=400 : logoy=300
    If gotim>200 And gotim<300 
     logo=1
     randy=Rnd(0,5)
     If randy=1 Then PlaySound sShot1
     If randy<3
      logox=Rnd(390,410) : logoy=Rnd(290,310)
      p1frame=Rnd(2,3) : p2frame=Rnd(2,3) 
     EndIf
    EndIf
    If gotim=300 Then logo=0 : p1frame=1 : p2frame=1  
    ;Sega on 
    If gotim=400 Then PlaySound sBling : logo=2 : logox=400 : logoy=300
    If gotim>500 And gotim<600 
     logo=2
     randy=Rnd(0,5)
     If randy=1 Then PlaySound sShot1
     If randy<3
      logox=Rnd(390,410) : logoy=Rnd(290,310)
      p1frame=Rnd(2,3) : p2frame=Rnd(2,3) 
     EndIf
    EndIf
    If gotim=600 Then logo=0 : p1frame=1 : p2frame=1
    ;MDickie on 
    If gotim=700 Then PlaySound sBling : logo=3 : logox=400 : logoy=300
    If gotim>750
     randy=Rnd(0,5)
     If randy=0
      p1frame=Rnd(8,9) : p2frame=Rnd(8,9) 
     EndIf
    EndIf
    If gotim>990 Then p1frame=4 : p2frame=4
	
  Next ;end of frame rate loop

  If logo=1 Then DrawImage gMtendo,logox,logoy
  If logo=2 Then DrawImage gMDega,logox,logoy
  If logo=3 Then DrawImage gMDickie1,logox,logoy
  DrawImage p(1),200,290,p1frame
  DrawImage p(2),600,290,p2frame
  ;TEXT
  SetFont font2
  If go=1
   Color 0,105,0
   Text 400,410,"LOADING",1,1
   Color 0,75,0
   Text 400,430,"Hold Your Fire!",1,1
  EndIf
	
  Flip

  ;big screenshot (F12)
  If KeyHit(88)    
   screenshot = CreateImage(800,600)
   GrabImage screenshot,400,300
   tmp = MilliSecs()/10
   SaveImage(screenshot,"screen" + tmp + ".bmp")
  EndIf
	
 Wend
End Function

;/////// SOUND ///////////////
Global sPain1=LoadSound("sfx/pain1.wav")
Global sPain2=LoadSound("sfx/pain2.wav")
Global sDie1=LoadSound("sfx/die1.wav")
Global sDie2=LoadSound("sfx/die2.wav")
Global sHit1=LoadSound("sfx/hit1.wav")
Global sHit2=LoadSound("sfx/hit2.wav")
Global sHit3=LoadSound("sfx/hit3.wav")
Global sImpact1=LoadSound("sfx/impact1.wav")
Global sImpact2=LoadSound("sfx/impact2.wav")
Global sImpact3=LoadSound("sfx/impact3.wav")
Global sShot2=LoadSound("sfx/shot2.wav")
Global sExplode=LoadSound("sfx/explode.wav")
Global sRico=LoadSound("sfx/rico.wav")
Global sShuffle=LoadSound("sfx/shuffle.wav")
Global chAmb,chMenu,sAmb
Global sAmb1=LoadSound("sfx/amb1.wav")
Global sAmb2=LoadSound("sfx/amb2.wav")
Global sAmb3=LoadSound("sfx/amb3.wav")
Global sAmb4=LoadSound("sfx/amb4.wav")
Global sLoad=LoadSound("sfx/load.wav")

;////// GRAPHICS ///////////////////
Global gLogo1=LoadImage("gfx\surelogo1.bmp")
MaskImage gLogo1,255,0,255
Global gClear=LoadImage("gfx\text_clear.bmp")
MaskImage gClear,255,0,255
Global gFail=LoadImage("gfx\text_fail.bmp")
MaskImage gFail,255,0,255
Global gMedal1=LoadImage("gfx\medal_bronze.bmp")
MaskImage gMedal1,255,0,255
Global gMedal2=LoadImage("gfx\medal_silver.bmp")
MaskImage gMedal2,255,0,255
Global gMedal3=LoadImage("gfx\medal_gold.bmp")
MaskImage gMedal3,255,0,255
Global gControls=LoadImage("gfx\controls.bmp")
MaskImage gControls,255,0,255
;Skies
Global gSky=1, no_skies=4
Dim sky(10)
Dim sky_small(10)
sky(1)=LoadImage("bgs\sky01.bmp")
sky(2)=LoadImage("bgs\sky02.bmp")
sky(3)=LoadImage("bgs\sky03.bmp")
sky(4)=LoadImage("bgs\sky04.bmp")
For count=1 To no_skies
 sky_small(count)=CopyImage(sky(count))
 ScaleImage sky_small(count),0.2,0.2
 MaskImage sky(count),255,0,255
 MaskImage sky_small(count),255,0,255
Next
;Backgrounds
Global gBG=1, no_bgs=8
Dim bg(14)
Dim bg_small(14)
bg(1)=LoadImage("bgs\bg01.bmp")
bg(2)=LoadImage("bgs\bg02.bmp")
bg(3)=LoadImage("bgs\bg03.bmp")
bg(4)=LoadImage("bgs\bg04.bmp")
bg(5)=LoadImage("bgs\bg05.bmp")
bg(6)=LoadImage("bgs\bg06.bmp")
bg(7)=LoadImage("bgs\bg07.bmp")
bg(8)=LoadImage("bgs\bg08.bmp")
For count=1 To no_bgs
 bg_small(count)=CopyImage(bg(count))
 ScaleImage bg_small(count),0.2,0.2
 MaskImage bg(count),255,0,255
 MaskImage bg_small(count),255,0,255
Next
;foregrounds
Global gFG=1, no_fgs=7
Dim fg(15)
Dim fg_small(15)
fg(1)=LoadImage("bgs\fg01.bmp")
fg(2)=LoadImage("bgs\fg02.bmp")
fg(3)=LoadImage("bgs\fg03.bmp")
fg(4)=LoadImage("bgs\fg04.bmp")
fg(5)=LoadImage("bgs\fg05.bmp")
fg(6)=LoadImage("bgs\fg06.bmp")
fg(7)=LoadImage("bgs\fg07.bmp")
For count=1 To no_fgs
 fg_small(count)=CopyImage(fg(count))
 ScaleImage fg_small(count),0.2,0.2
Next
;level names
Dim level_name$(35)
level_name$(1)="Area 1:1"
level_name$(2)="Area 1:2"
level_name$(3)="Area 1:3"
level_name$(4)="Area 1:4"
level_name$(5)="Area 1:5"
level_name$(6)="Area 2:1"
level_name$(7)="Area 2:2"
level_name$(8)="Area 2:3"
level_name$(9)="Area 2:4"
level_name$(10)="Area 2:5"
level_name$(11)="Area 3:1"
level_name$(12)="Area 3:2"
level_name$(13)="Area 3:3"
level_name$(14)="Area 3:4"
level_name$(15)="Area 3:5"
level_name$(16)="Area 4:1"
level_name$(17)="Area 4:2"
level_name$(18)="Area 4:3"
level_name$(19)="Area 4:4"
level_name$(20)="Area 4:5"
level_name$(21)="Area 5:1"
level_name$(22)="Area 5:2"
level_name$(23)="Area 5:3"
level_name$(24)="Area 5:4"
level_name$(25)="Area 5:5"

;////// HI SCORE DATA ////////
Dim hiscore(35)
;write data
;progress=1
;For count=1 To 25
; hiscore(count)=0
;Next
;fileout=WriteFile("hiscores.dat")
;WriteInt fileout,progress
;For count=1 To 25
; WriteInt fileout,hiscore(count)
;Next
;CloseFile(fileout)

;location array
Dim ball(35);x location of level balls
ball(1)=109
ball(2)=ball(1)+20
ball(3)=ball(1)+40
ball(4)=ball(1)+60
ball(5)=ball(1)+80
ball(6)=234
ball(7)=ball(6)+20
ball(8)=ball(6)+40
ball(9)=ball(6)+60
ball(10)=ball(6)+80
ball(11)=359
ball(12)=ball(11)+20
ball(13)=ball(11)+40
ball(14)=ball(11)+60
ball(15)=ball(11)+80
ball(16)=484
ball(17)=ball(16)+20
ball(18)=ball(16)+40
ball(19)=ball(16)+60
ball(20)=ball(16)+80
ball(21)=609
ball(22)=ball(21)+20
ball(23)=ball(21)+40
ball(24)=ball(21)+60
ball(25)=ball(21)+80
;SCREENS
Global gLevel1a=LoadImage("gfx/level1a.bmp")
MaskImage gLevel1a,255,0,255
Global gLevel1b=LoadImage("gfx/level1b.bmp")
MaskImage gLevel1b,255,0,255
Global gLevel2a=LoadImage("gfx/level2a.bmp")
MaskImage gLevel2a,255,0,255
Global gLevel2b=LoadImage("gfx/level2b.bmp")
MaskImage gLevel2b,255,0,255
Global gLevel3a=LoadImage("gfx/level3a.bmp")
MaskImage gLevel3a,255,0,255
Global gLevel3b=LoadImage("gfx/level3b.bmp")
MaskImage gLevel3b,255,0,255
Global gLevel4a=LoadImage("gfx/level4a.bmp")
MaskImage gLevel4a,255,0,255
Global gLevel4b=LoadImage("gfx/level4b.bmp")
MaskImage gLevel4b,255,0,255
Global gLevel5a=LoadImage("gfx/level5a.bmp")
MaskImage gLevel5a,255,0,255
Global gLevel5b=LoadImage("gfx/level5b.bmp")
MaskImage gLevel5b,255,0,255
Global gGreen=LoadImage("gfx/ball_green.bmp")
MaskImage gGreen,255,0,255
Global gGold=LoadImage("gfx/ball_gold.bmp")
MaskImage gGold,255,0,255
Global gSilver=LoadImage("gfx/ball_silver.bmp")
MaskImage gSilver,255,0,255
Global gBronze=LoadImage("gfx/ball_bronze.bmp")
MaskImage gBronze,255,0,255
Global gHead=LoadAnimImage("gfx/heads.bmp",30,30,0,4)
MaskImage gHead,255,0,255
;story pics
Dim gStory(25)
gStory(1)=LoadImage("gfx/story01.bmp")
gStory(2)=LoadImage("gfx/story02.bmp")
gStory(3)=LoadImage("gfx/story03.bmp")
gStory(4)=LoadImage("gfx/story04.bmp")
gStory(5)=LoadImage("gfx/story05.bmp")
gStory(6)=LoadImage("gfx/story06.bmp")
gStory(7)=LoadImage("gfx/story07.bmp")
gStory(8)=LoadImage("gfx/story08.bmp")
gStory(9)=LoadImage("gfx/story09.bmp")
gStory(10)=LoadImage("gfx/story10.bmp")
gStory(11)=LoadImage("gfx/story11.bmp")
gStory(12)=LoadImage("gfx/story12.bmp")
gStory(13)=LoadImage("gfx/story13.bmp")
gStory(14)=LoadImage("gfx/story14.bmp")
For count=1 To 14
 MaskImage gStory(count),255,0,255
Next

;////// ARRAYS //////
;players
Dim pX(5)
Dim pY(5)
Dim pFrame(5)
Dim pState(5)
Dim pHealth(5)
Dim pHealthLim(5)
Dim pScore(5)
;player tims
Dim pFiretim(5)
Dim pFiddletim(5)
Dim pWaittim(5)
Dim pHurttim(5)
Dim pDietim(5)
;shots
Dim pBullet(5) 
Dim pSlot(5) 
Dim p1Shot(15,3);0=Active? 1=x 2=y 
Dim p2Shot(15,3);0=Active? 1=x 2=y 
;enemies
Global no_enemies=15
Dim e(25) 
Dim eOut(25) 
Dim eX#(25)
Dim eY#(25)
Dim eFrame(25)
Dim eState(25)
Dim eHealth(25)
Dim eSpeed#(25)
Dim eEvade(25)
Dim eDamage(25)
Dim eType(25);1=soldier, 2=knife
Dim eAtt(25)
Dim eDir(25)
Dim eHoriz(25)
Dim eVert(25)
Dim eSAttack(25)
;enemy tims
Dim eWaittim(25)
Dim eRuntim(25)
Dim eHurttim(25)
Dim eDietim(25)
Dim eDeadtim(25)
Dim eEvadetim(25)
Dim eFiretim(25)

;enemy data ddddddddddddddddddddddddd
Dim eD(25) 
Dim eDHealth(25)
Dim eDSpeed#(25)
Dim eDEvade(25)
Dim eDDamage(25)
Dim eDType(25)
Dim eDHoriz(25)
Dim eDVert(25)
Dim eDSAttack(25)
;ENEMY 1 (Soldier)
eD(1)=LoadAnimImage("gfx\enemy1.bmp",155,120,0,24)
MaskImage eD(1),255,0,255
eDHoriz(1)=25 : eDVert(1)=40 : eDType(1)=1
eDHealth(1)=25 : eDSpeed#(1)=1.5 : eDEvade(1)=200 : eDDamage(1)=3
eDSAttack(1)=LoadSound("sfx/shot2.wav")
;ENEMY 2 (Armoured)
eD(2)=LoadAnimImage("gfx\enemy2.bmp",155,120,0,24)
MaskImage eD(2),255,0,255
eDHoriz(2)=25 : eDVert(2)=40 : eDType(2)=1
eDHealth(2)=60 : eDSpeed#(2)=0.5 : eDEvade(2)=400 : eDDamage(2)=3
eDSAttack(2)=LoadSound("sfx/shot2.wav")
;ENEMY 3 (Knifeman)
eD(3)=LoadAnimImage("gfx\enemy3.bmp",155,120,0,24)
MaskImage eD(3),255,0,255
eDHoriz(3)=25 : eDVert(3)=40 : eDType(3)=1
eDHealth(3)=15 : eDSpeed#(3)=2.5 : eDEvade(3)=30 : eDDamage(3)=3
eDSAttack(3)=LoadSound("sfx/hit1.wav")
;ENEMY 4 (Captain)
eD(4)=LoadAnimImage("gfx\enemy4.bmp",155,120,0,24)
MaskImage eD(4),255,0,255
eDHoriz(4)=25 : eDVert(4)=40 : eDType(4)=1
eDHealth(4)=25 : eDSpeed#(4)=1.6 : eDEvade(4)=50 : eDDamage(4)=3
eDSAttack(4)=LoadSound("sfx/shot1.wav")
;ENEMY 5 (Traitor)
eD(5)=LoadAnimImage("gfx\enemy5.bmp",155,120,0,24)
MaskImage eD(5),255,0,255
eDHoriz(5)=25 : eDVert(5)=40 : eDType(5)=1
eDHealth(5)=25 : eDSpeed#(5)=1.5 : eDEvade(5)=200 : eDDamage(5)=3
eDSAttack(5)=LoadSound("sfx/shot2.wav")
;ENEMY 6 (SAS)
eD(6)=LoadAnimImage("gfx\enemy6.bmp",155,120,0,24)
MaskImage eD(6),255,0,255
eDHoriz(6)=25 : eDVert(6)=40 : eDType(6)=1
eDHealth(6)=40 : eDSpeed#(6)=2.5 : eDEvade(6)=30 : eDDamage(6)=4
eDSAttack(6)=LoadSound("sfx/shot2.wav")
;ENEMY 7 (Muscle)
eD(7)=LoadAnimImage("gfx\enemy7.bmp",155,120,0,24)
MaskImage eD(7),255,0,255
eDHoriz(7)=25 : eDVert(7)=40 : eDType(7)=1
eDHealth(7)=20 : eDSpeed#(7)=1 : eDEvade(7)=400 : eDDamage(7)=1
eDSAttack(7)=LoadSound("sfx/hit3.wav")
;ENEMY 8 (TNT)
eD(8)=LoadAnimImage("gfx\enemy8.bmp",155,120,0,24)
MaskImage eD(8),255,0,255
eDHoriz(8)=25 : eDVert(8)=40 : eDType(8)=3
eDHealth(8)=20 : eDSpeed#(8)=1.5 : eDEvade(8)=200 : eDDamage(8)=100
eDSAttack(8)=LoadSound("sfx/hit2.wav")
;ENEMY 9 (Soldier2)
eD(9)=LoadAnimImage("gfx\enemy1.bmp",155,120,0,24)
MaskImage eD(9),255,0,255
eDHoriz(9)=25 : eDVert(9)=40 : eDType(9)=1
eDHealth(9)=25 : eDSpeed#(9)=1.5 : eDEvade(9)=200 : eDDamage(9)=3
eDSAttack(9)=LoadSound("sfx/shot2.wav")
;10 (Hostage1)
eD(10)=LoadAnimImage("gfx\hostage.bmp",120,120,0,24)
MaskImage eD(10),255,0,255
eDHoriz(10)=25 : eDVert(10)=40 : eDType(10)=2
eDHealth(10)=15 : eDSpeed#(10)=1 : eDEvade(10)=200 : eDDamage(10)=0
;11 (Hostage2)
eD(11)=LoadAnimImage("gfx\hostage2.bmp",120,120,0,24)
MaskImage eD(11),255,0,255
eDHoriz(11)=25 : eDVert(11)=40 : eDType(11)=2
eDHealth(11)=15 : eDSpeed#(11)=1 : eDEvade(11)=200 : eDDamage(11)=0

;PLAYER 1
pBullet(1)=LoadImage("gfx\Bullet1.bmp")
MaskImage pBullet(1),255,0,255
pX(1)=80 : pY(1)=400 : pFrame(1)=0
pHealth(1)=20 : pHealthLim(1)=20
;PLAYER 2
pBullet(2)=LoadImage("gfx\Bullet2.bmp")
MaskImage pBullet(2),255,0,255
pX(2)=720 : pY(2)=400 : pFrame(2)=1
pHealth(2)=20 : pHealthLim(2)=20
;TNT
Global pTNT=LoadImage("gfx/tnt.bmp")
MaskImage pTNT,255,0,255
Global tntX#=400, tntY#=450, tntOut
;explosions
Global gExplode=LoadAnimImage("gfx\explosion.bmp",225,180,0,3)
MaskImage gExplode,255,0,255
Dim explode(26,5);0=active?, 1=x, 2=y, 3=tim
;BLood
Global gBlood=LoadAnimImage("gfx\blood.bmp",35,35,0,3)
MaskImage gBlood,255,0,255
Dim blood(45,5);0=active?, 1=x, 2=y, 3=tim

;LEVELS
Global schedTim=0, schedPos=0, level=1
Global eSet=1, eSched=1
Dim schedEnemy(100,20);set,enemy
Dim eSetName$(100)
Dim schedNext(100,20);set,time of next enemy
Dim eSchedName$(100)

;ENEMY SETS eeeeeeeeeeeeee
Global no_eSets=34
;Enemies 1 eeeeeeeeeeeeeeee
eSetName$(1)="All Troopers"
For count=1 To 15
 schedEnemy(1,count)=1
Next
;Enemies 2 
eSetName$(2)="All Armoured Troopers"
For count=1 To 15
 schedEnemy(2,count)=2
Next
;Enemies 3 
eSetName$(3)="All Knifemen"
For count=1 To 15
 schedEnemy(3,count)=3
Next
;Enemies 4 
eSetName$(4)="All Generals"
For count=1 To 15
 schedEnemy(4,count)=4
Next
;Enemies 5 
eSetName$(5)="All Traitors"
For count=1 To 15
 schedEnemy(5,count)=5
Next
;Enemies 6 
eSetName$(6)="All Special Troopers"
For count=1 To 15
 schedEnemy(6,count)=6
Next
;Enemies 7 
eSetName$(7)="All Musclemen"
For count=1 To 15
 schedEnemy(7,count)=7
Next
;Enemies 8 
eSetName$(8)="All Explosives Experts"
For count=1 To 15
 schedEnemy(8,count)=8
Next
;Enemies 9
eSetName$(9)="Randomized (Without Hostages)"
;Enemies 10
eSetName$(10)="Randomized (With Hostages)"
;Enemies 11
eSetName$(11)="Sure Shot's Ark"
schedEnemy(11,1)=1
schedEnemy(11,2)=1
schedEnemy(11,3)=2
schedEnemy(11,4)=2
schedEnemy(11,5)=8
schedEnemy(11,6)=8
schedEnemy(11,7)=3
schedEnemy(11,8)=3
schedEnemy(11,9)=10
schedEnemy(11,10)=10
schedEnemy(11,11)=5
schedEnemy(11,12)=5
schedEnemy(11,13)=6
schedEnemy(11,14)=6
schedEnemy(11,15)=4
;Enemies 12
eSetName$(12)="Mind Games"
schedEnemy(12,1)=4
schedEnemy(12,2)=5
schedEnemy(12,3)=10
schedEnemy(12,4)=11
schedEnemy(12,5)=5
schedEnemy(12,6)=3
schedEnemy(12,7)=10
schedEnemy(12,8)=10
schedEnemy(12,9)=5
schedEnemy(12,10)=11
schedEnemy(12,11)=4
schedEnemy(12,12)=5
schedEnemy(12,13)=5
schedEnemy(12,14)=10
schedEnemy(12,15)=6
;Enemies 13
eSetName$(13)="Early Hostages"
schedEnemy(13,1)=10
schedEnemy(13,2)=10
schedEnemy(13,3)=10
schedEnemy(13,4)=10
schedEnemy(13,5)=10
schedEnemy(13,6)=3
schedEnemy(13,7)=1
schedEnemy(13,8)=1
schedEnemy(13,9)=2
schedEnemy(13,10)=5
schedEnemy(13,11)=7
schedEnemy(13,12)=1
schedEnemy(13,13)=4
schedEnemy(13,14)=2
schedEnemy(13,15)=6
;Enemies 14
eSetName$(14)="Sure Shot's Ark"
schedEnemy(14,1)=1
schedEnemy(14,2)=1
schedEnemy(14,3)=2
schedEnemy(14,4)=2
schedEnemy(14,5)=3
schedEnemy(14,6)=3
schedEnemy(14,7)=4
schedEnemy(14,8)=4
schedEnemy(14,9)=10
schedEnemy(14,10)=10
schedEnemy(14,11)=5
schedEnemy(14,12)=5
schedEnemy(14,13)=6
schedEnemy(14,14)=6
schedEnemy(14,15)=6
;LEVEL PRESETS
;1:1
eSetName$(15)="Musclemen & Troopers"
schedEnemy(15,1)=7
schedEnemy(15,2)=7
schedEnemy(15,3)=1
schedEnemy(15,4)=1
schedEnemy(15,5)=1
schedEnemy(15,6)=7
schedEnemy(15,7)=1
schedEnemy(15,8)=1
schedEnemy(15,9)=7
schedEnemy(15,10)=1
schedEnemy(15,11)=7
schedEnemy(15,12)=7
schedEnemy(15,13)=7
schedEnemy(15,14)=1
schedEnemy(15,15)=1
;1:2
eSetName$(16)="My First Armoured Trooper"
schedEnemy(16,1)=1
schedEnemy(16,2)=7
schedEnemy(16,3)=2
schedEnemy(16,4)=1
schedEnemy(16,5)=1
schedEnemy(16,6)=1
schedEnemy(16,7)=7
schedEnemy(16,8)=7
schedEnemy(16,9)=7
schedEnemy(16,10)=1
schedEnemy(16,11)=1
schedEnemy(16,12)=7
schedEnemy(16,13)=1
schedEnemy(16,14)=2
schedEnemy(16,15)=2
;1:3
eSetName$(17)="My First Knifeman"
schedEnemy(17,1)=1
schedEnemy(17,2)=1
schedEnemy(17,3)=1
schedEnemy(17,4)=7
schedEnemy(17,5)=7
schedEnemy(17,6)=1
schedEnemy(17,7)=1
schedEnemy(17,8)=2
schedEnemy(17,9)=1
schedEnemy(17,10)=1
schedEnemy(17,11)=2
schedEnemy(17,12)=7
schedEnemy(17,13)=1
schedEnemy(17,14)=1
schedEnemy(17,15)=3
;1:5
eSetName$(18)="Novice Mixture"
schedEnemy(18,1)=1
schedEnemy(18,2)=1
schedEnemy(18,3)=3
schedEnemy(18,4)=2
schedEnemy(18,5)=1
schedEnemy(18,6)=1
schedEnemy(18,7)=7
schedEnemy(18,8)=7
schedEnemy(18,9)=1
schedEnemy(18,10)=2
schedEnemy(18,11)=3
schedEnemy(18,12)=7
schedEnemy(18,13)=1
schedEnemy(18,14)=3
schedEnemy(18,15)=2
;2:1
eSetName$(19)="My First General"
schedEnemy(19,1)=2
schedEnemy(19,2)=2
schedEnemy(19,3)=7
schedEnemy(19,4)=2
schedEnemy(19,5)=3
schedEnemy(19,6)=1
schedEnemy(19,7)=1
schedEnemy(19,8)=3
schedEnemy(19,9)=1
schedEnemy(19,10)=2
schedEnemy(19,11)=1
schedEnemy(19,12)=3
schedEnemy(19,13)=2
schedEnemy(19,14)=4
schedEnemy(19,15)=3
;2:2
eSetName$(20)="My First Hostage"
schedEnemy(20,1)=3
schedEnemy(20,2)=1
schedEnemy(20,3)=1
schedEnemy(20,4)=7
schedEnemy(20,5)=2
schedEnemy(20,6)=2
schedEnemy(20,7)=2
schedEnemy(20,8)=3
schedEnemy(20,9)=1
schedEnemy(20,10)=1
schedEnemy(20,11)=7
schedEnemy(20,12)=10
schedEnemy(20,13)=2
schedEnemy(20,14)=3
schedEnemy(20,15)=4
;2:4
eSetName$(21)="Easy Mixture"
schedEnemy(21,1)=3
schedEnemy(21,2)=10
schedEnemy(21,3)=2
schedEnemy(21,4)=1
schedEnemy(21,5)=7
schedEnemy(21,6)=1
schedEnemy(21,7)=3
schedEnemy(21,8)=2
schedEnemy(21,9)=4
schedEnemy(21,10)=10
schedEnemy(21,11)=7
schedEnemy(21,12)=3
schedEnemy(21,13)=2
schedEnemy(21,14)=1
schedEnemy(21,15)=1
;2:5
eSetName$(22)="My First Group Of Hostages"
schedEnemy(22,1)=4
schedEnemy(22,2)=10
schedEnemy(22,3)=10
schedEnemy(22,4)=10
schedEnemy(22,5)=2
schedEnemy(22,6)=7
schedEnemy(22,7)=1
schedEnemy(22,8)=1
schedEnemy(22,9)=2
schedEnemy(22,10)=1
schedEnemy(22,11)=7
schedEnemy(22,12)=1
schedEnemy(22,13)=3
schedEnemy(22,14)=2
schedEnemy(22,15)=1
;3:1
eSetName$(23)="My First Traitor"
schedEnemy(23,1)=3
schedEnemy(23,2)=1
schedEnemy(23,3)=1
schedEnemy(23,4)=10
schedEnemy(23,5)=2
schedEnemy(23,6)=7
schedEnemy(23,7)=1
schedEnemy(23,8)=10
schedEnemy(23,9)=2
schedEnemy(23,10)=1
schedEnemy(23,11)=1
schedEnemy(23,12)=3
schedEnemy(23,13)=4
schedEnemy(23,14)=10
schedEnemy(23,15)=5
;3:2
eSetName$(24)="Hostages & Traitors"
schedEnemy(24,1)=5
schedEnemy(24,2)=10
schedEnemy(24,3)=5
schedEnemy(24,4)=10
schedEnemy(24,5)=2
schedEnemy(24,6)=7
schedEnemy(24,7)=5
schedEnemy(24,8)=1
schedEnemy(24,9)=3
schedEnemy(24,10)=5
schedEnemy(24,11)=4
schedEnemy(24,12)=5
schedEnemy(24,13)=10
schedEnemy(24,14)=3
schedEnemy(24,15)=5
;3:3
eSetName$(25)="My First Explosives Expert"
schedEnemy(25,1)=1
schedEnemy(25,2)=1
schedEnemy(25,3)=5
schedEnemy(25,4)=3
schedEnemy(25,5)=2
schedEnemy(25,6)=10
schedEnemy(25,7)=4
schedEnemy(25,8)=10
schedEnemy(25,9)=2
schedEnemy(25,10)=5
schedEnemy(25,11)=1
schedEnemy(25,12)=5
schedEnemy(25,13)=8
schedEnemy(25,14)=3
schedEnemy(25,15)=2
;3:5
eSetName$(26)="Explosives In The Mix"
schedEnemy(26,1)=8
schedEnemy(26,2)=1
schedEnemy(26,3)=3
schedEnemy(26,4)=8
schedEnemy(26,5)=8
schedEnemy(26,6)=1
schedEnemy(26,7)=2
schedEnemy(26,8)=10
schedEnemy(26,9)=2
schedEnemy(26,10)=3
schedEnemy(26,11)=1
schedEnemy(26,12)=5
schedEnemy(26,13)=10
schedEnemy(26,14)=4
schedEnemy(26,15)=8
;4:1
eSetName$(27)="My First Decoy Hostage"
schedEnemy(27,1)=4
schedEnemy(27,2)=10
schedEnemy(27,3)=1
schedEnemy(27,4)=5
schedEnemy(27,5)=10
schedEnemy(27,6)=1
schedEnemy(27,7)=2
schedEnemy(27,8)=11
schedEnemy(27,9)=10
schedEnemy(27,10)=5
schedEnemy(27,11)=1
schedEnemy(27,12)=3
schedEnemy(27,13)=8
schedEnemy(27,14)=2
schedEnemy(27,15)=3
;4:2
eSetName$(28)="My First Special Trooper"
schedEnemy(28,1)=1
schedEnemy(28,2)=11
schedEnemy(28,3)=3
schedEnemy(28,4)=2
schedEnemy(28,5)=8
schedEnemy(28,6)=4
schedEnemy(28,7)=11
schedEnemy(28,8)=10
schedEnemy(28,9)=2
schedEnemy(28,10)=7
schedEnemy(28,11)=10
schedEnemy(28,12)=5
schedEnemy(28,13)=11
schedEnemy(28,14)=5
schedEnemy(28,15)=6
;4:3
eSetName$(29)="Normal Mixture"
schedEnemy(29,1)=5
schedEnemy(29,2)=2
schedEnemy(29,3)=10
schedEnemy(29,4)=2
schedEnemy(29,5)=3
schedEnemy(29,6)=8
schedEnemy(29,7)=5
schedEnemy(29,8)=10
schedEnemy(29,9)=6
schedEnemy(29,10)=2
schedEnemy(29,11)=1
schedEnemy(29,12)=3
schedEnemy(29,13)=11
schedEnemy(29,14)=11
schedEnemy(29,15)=4
;4:4
eSetName$(30)="Hard Mixture 1"
schedEnemy(30,1)=6
schedEnemy(30,2)=3
schedEnemy(30,3)=10
schedEnemy(30,4)=5
schedEnemy(30,5)=1
schedEnemy(30,6)=8
schedEnemy(30,7)=6
schedEnemy(30,8)=11
schedEnemy(30,9)=2
schedEnemy(30,10)=3
schedEnemy(30,11)=10
schedEnemy(30,12)=11
schedEnemy(30,13)=5
schedEnemy(30,14)=4
schedEnemy(30,15)=6
;5:1
eSetName$(31)="Hard Mixture 2"
schedEnemy(31,1)=2
schedEnemy(31,2)=2
schedEnemy(31,3)=6
schedEnemy(31,4)=1
schedEnemy(31,5)=10
schedEnemy(31,6)=5
schedEnemy(31,7)=6
schedEnemy(31,8)=11
schedEnemy(31,9)=6
schedEnemy(31,10)=4
schedEnemy(31,11)=3
schedEnemy(31,12)=8
schedEnemy(31,13)=10
schedEnemy(31,14)=11
schedEnemy(31,15)=6
;5:4
eSetName$(32)="Hostages In The Mix"
schedEnemy(32,1)=2
schedEnemy(32,2)=10
schedEnemy(32,3)=6
schedEnemy(32,4)=4
schedEnemy(32,5)=11
schedEnemy(32,6)=3
schedEnemy(32,7)=5
schedEnemy(32,8)=6
schedEnemy(32,9)=1
schedEnemy(32,10)=5
schedEnemy(32,11)=2
schedEnemy(32,12)=3
schedEnemy(32,13)=10
schedEnemy(32,14)=11
schedEnemy(32,15)=4
;5:4
eSetName$(33)="One Of Each"
schedEnemy(33,1)=7
schedEnemy(33,2)=1
schedEnemy(33,3)=2
schedEnemy(33,4)=3
schedEnemy(33,5)=4
schedEnemy(33,6)=11
schedEnemy(33,7)=10
schedEnemy(33,8)=5
schedEnemy(33,9)=6
schedEnemy(33,10)=8
schedEnemy(33,11)=7
schedEnemy(33,12)=1
schedEnemy(33,13)=2
schedEnemy(33,14)=3
schedEnemy(33,15)=6
;34
eSetName$(34)="Hostage Mania"
schedEnemy(34,1)=1
schedEnemy(34,2)=10
schedEnemy(34,3)=6
schedEnemy(34,4)=11
schedEnemy(34,5)=2
schedEnemy(34,6)=11
schedEnemy(34,7)=4
schedEnemy(34,8)=10
schedEnemy(34,9)=5
schedEnemy(34,10)=10
schedEnemy(34,11)=6
schedEnemy(34,12)=11
schedEnemy(34,13)=2
schedEnemy(34,14)=10
schedEnemy(34,15)=3

;ENEMY SCHEDULES
Global no_eScheds=9
;Schedule 1 sssssssssssss
eSchedName$(1)="Steady Stream"
schedNext(1,1)=100
schedNext(1,2)=500
schedNext(1,3)=1000
schedNext(1,4)=1500
schedNext(1,5)=2000
schedNext(1,6)=2500
schedNext(1,7)=3000
schedNext(1,8)=3500
schedNext(1,9)=4000
schedNext(1,10)=4500
schedNext(1,11)=5000
schedNext(1,12)=5500
schedNext(1,13)=6000
schedNext(1,14)=6500
schedNext(1,15)=7000
;Schedule 2 (Invasion!)
eSchedName$(2)="Big Invasion"
schedNext(2,1)=100
schedNext(2,2)=103
schedNext(2,3)=104
schedNext(2,4)=105
schedNext(2,5)=106
schedNext(2,6)=107
schedNext(2,7)=108
schedNext(2,8)=109
schedNext(2,9)=110
schedNext(2,10)=111
schedNext(2,11)=112
schedNext(2,12)=113
schedNext(2,13)=114
schedNext(2,14)=115
schedNext(2,15)=116
;Schedule 3 (Noah)
eSchedName$(3)="Sure Shot's Ark"
schedNext(3,1)=100
schedNext(3,2)=101
schedNext(3,3)=500
schedNext(3,4)=501
schedNext(3,5)=900
schedNext(3,6)=901
schedNext(3,7)=1600
schedNext(3,8)=1601
schedNext(3,9)=2000
schedNext(3,10)=2001
schedNext(3,11)=2700
schedNext(3,12)=2701
schedNext(3,13)=3200
schedNext(3,14)=3201
schedNext(3,15)=3500
;Schedule 4
eSchedName$(4)="Gradual Stream"
schedNext(4,1)=100
schedNext(4,2)=500
schedNext(4,3)=1000
schedNext(4,4)=1400
schedNext(4,5)=1800
schedNext(4,6)=2100
schedNext(4,7)=2400
schedNext(4,8)=2650
schedNext(4,9)=2900
schedNext(4,10)=3100
schedNext(4,11)=3300
schedNext(4,12)=3500
schedNext(4,13)=3600
schedNext(4,14)=3700
schedNext(4,15)=3750
;Schedule 5
eSchedName$(5)="Steady Groups"
schedNext(5,1)=100
schedNext(5,2)=102
schedNext(5,3)=103
schedNext(5,4)=901
schedNext(5,5)=902
schedNext(5,6)=903
schedNext(5,7)=1800
schedNext(5,8)=1801
schedNext(5,9)=1802
schedNext(5,10)=2700
schedNext(5,11)=2701
schedNext(5,12)=3201
schedNext(5,13)=3202
schedNext(5,14)=3203
schedNext(5,15)=3204
;Schedule 6
eSchedName$(6)="Early Group"
schedNext(6,1)=100
schedNext(6,2)=101
schedNext(6,3)=102
schedNext(6,4)=103
schedNext(6,5)=500
schedNext(6,6)=903
schedNext(6,7)=1200
schedNext(6,8)=1801
schedNext(6,9)=2202
schedNext(6,10)=2700
schedNext(6,11)=3001
schedNext(6,12)=3501
schedNext(6,13)=4002
schedNext(6,14)=4203
schedNext(6,15)=4404
;Schedule 7
eSchedName$(7)="Double Invasion"
schedNext(7,1)=100
schedNext(7,2)=110
schedNext(7,3)=120
schedNext(7,4)=130
schedNext(7,5)=140
schedNext(7,6)=150
schedNext(7,7)=160
schedNext(7,8)=2001
schedNext(7,9)=2010
schedNext(7,10)=2011
schedNext(7,11)=2022
schedNext(7,12)=2033
schedNext(7,13)=2044
schedNext(7,14)=2055
schedNext(7,15)=2066
;Schedule 8 sssssssssssss
eSchedName$(8)="Irregular Stream"
schedNext(8,1)=100
schedNext(8,2)=400
schedNext(8,3)=1100
schedNext(8,4)=1300
schedNext(8,5)=2000
schedNext(8,6)=2500
schedNext(8,7)=3100
schedNext(8,8)=3500
schedNext(8,9)=4000
schedNext(8,10)=4600
schedNext(8,11)=5000
schedNext(8,12)=5100
schedNext(8,13)=6000
schedNext(8,14)=6200
schedNext(8,15)=7000
;Schedule 9 sssssssssssss
eSchedName$(9)="Fast Stream"
schedNext(9,1)=100
schedNext(9,2)=300
schedNext(9,3)=600
schedNext(9,4)=900
schedNext(9,5)=1200
schedNext(9,6)=1500
schedNext(9,7)=1800
schedNext(9,8)=2100
schedNext(9,9)=2400
schedNext(9,10)=2700
schedNext(9,11)=3000
schedNext(9,12)=3300
schedNext(9,13)=3600
schedNext(9,14)=3900
schedNext(9,15)=4200

;////////// Titles ///////////////////////////////////////////////////
game=1
Titles()
Function Titles() 
 LoopSound sAmb4
 chMenu=PlaySound(sAmb4)
 ;read saved data
 filein=ReadFile("hiscores.dat")
 progress=ReadInt(filein)
 For count=1 To 25
  hiscore(count)=ReadInt(filein)
 Next
 CloseFile(filein)
 ;frame rate
 timer=CreateTimer(frate)
 gotim=0
 While go=0 
  frames=WaitTimer(timer)
  For tcount=1 To frames
	ClsColor 0,55,0
	Cls
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	gotim=gotim+1
	If gotim>20 
	 If KeyDown(1) Then End
	 If KeyDown(28) Then go=1
	EndIf
	
	If KeyDown(200) And keytim=0 Then game=game-1 : keytim=15 : PlaySound sShuffle
	If KeyDown(208) And keytim=0 Then game=game+1 : keytim=15 : PlaySound sShuffle
	If game<0 Then game=3
	If game>3 Then game=0
	
	;reset
	If KeyDown(29) And KeyDown(19)
	 PlaySound sExplode
	 ;write data
	 progress=1
	 For count=1 To 25
 	  hiscore(count)=0
	 Next
	 fileout=WriteFile("hiscores.dat")
	 WriteInt fileout,progress
	 For count=1 To 25
 	  WriteInt fileout,hiscore(count)
	 Next
	 CloseFile(fileout)
	EndIf
	
  Next ;end of frame rate loop

  DrawImage gLogo1,400,200
  DrawImage gMDickie2,80,545
  DrawImage gMDickie2,720,545
  ;TEXT
  SetFont font2
  If game=0 Then Color 255,Rnd(130,230),0 Else Color 0,105,0
  Text 400,350,"Story",1,1
  SetFont font1
  If game=0 Then Color 255,255,255 Else Color 0,75,0
  If progress<26
   Text 400,370,"Discover how the Sure Shot tactic came about...",1,1
  Else
   Text 400,370,"Find out what happened once the Coast was liberated...",1,1
  EndIf
  SetFont font2
  If game=1 Then Color 255,Rnd(130,230),0 Else Color 0,105,0
  If progress<26
   Text 400,400,"Battle Ground",1,1
  Else
   Text 400,400,"Victory Ground",1,1
  EndIf
  SetFont font1
  If game=1 Then Color 255,255,255 Else Color 0,75,0
  If progress<26
   Text 400,420,"Play through the 25 preset areas...",1,1
  Else
   Text 400,420,"Return to any of the 25 preset areas...",1,1
  EndIf
  SetFont font2
  If game=2 Then Color 255,Rnd(130,230),0 Else Color 0,105,0
  Text 400,450,"Training Ground",1,1
  SetFont font1
  If game=2 Then Color 255,255,255 Else Color 0,75,0
  Text 400,470,"Configure your own game...",1,1
  SetFont font2
  If game=3 Then Color 255,Rnd(130,230),0 Else Color 0,105,0
  Text 400,500,"How To Play",1,1
  SetFont font1
  If game=3 Then Color 255,255,255 Else Color 0,75,0
  Text 400,520,"A brief guide to playing Sure Shot...",1,1
  ;inst
  SetFont font1
  Color 155,155,155
  Text 400,580,"UP/DOWN=Select Option, ENTER=Proceed, ESC=Quit",1,1
	
  Flip

  ;big screenshot (F12)
  If KeyHit(88)    
   screenshot = CreateImage(800,600)
   GrabImage screenshot,400,300
   tmp = MilliSecs()/10
   SaveImage(screenshot,"screen" + tmp + ".bmp")
  EndIf
	
 Wend
 PlaySound sShot2
 StopChannel chMenu
 If game=0
	Intro()
 EndIf
 If game=1
	Story()
 EndIf
 If game=2
	Custom()
 EndIf
 If game=3
	Controls()
 EndIf
End Function

;////////// Intro ///////////////////////////////////////////////////
Function Intro() 
 LoopSound sAmb4
 chMenu=PlaySound(sAmb4)
 If progress<26 Then page=1 Else page=10
 ;frame rate
 timer=CreateTimer(frate)
 gotim=0 : headtim=0
 While go=0 
  frames=WaitTimer(timer)
  For tcount=1 To frames
	ClsColor 0,55,0
	Cls
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	gotim=gotim+1
	If gotim>20 
	 If KeyDown(1) Then go=-1
	 If KeyDown(28) Then go=1
	EndIf
	
	;heads
	headtim=headtim+1
	If headtim>30 Then headtim=0
	If headtim=<15 Then head=0
	If headtim>15 Then head=1
	
	;flick pages
	If KeyDown(203) And keytim=0 Then page=page-1 : keytim=15 : PlaySound sShuffle
	If KeyDown(205) And keytim=0 Then page=page+1 : keytim=15 : PlaySound sShuffle
	If progress<26
	 If page<1 Then page=1
	 If page>9 Then page=9
	Else
	 If page<1 Then page=1
	 If page>14 Then page=14
	EndIf
	
	;cheat!
	If KeyDown(29) And KeyDown(46)
	 PlaySound sExplode
	 ;write data
	 progress=26
	 For count=1 To 25
 	  hiscore(count)=1
	 Next
	 fileout=WriteFile("hiscores.dat")
	 WriteInt fileout,progress
	 For count=1 To 25
 	  WriteInt fileout,hiscore(count)
	 Next
	 CloseFile(fileout)
	EndIf
	
  Next ;end of frame rate loop

  DrawImage gLogo2,400,100
  DrawImage gStory(page),400,300
  ;TEXT
  SetFont font1
  Color 255,255,255
  If page=1
   Text 185,400,"An army of 50 men was dispatched on this island. We were amongst them."
   Text 185,416,"Our mission was simply to destroy the enemy and liberate the territory..."
  EndIf
  If page=2
   Text 185,400,"However, our Commander had greatly underestimated the enemy."
   Text 185,416,"He led us into a suicidal war against 100's of Troopers..."
   head=head+2
  EndIf
  If page=3
   Text 185,400,"The mission was a fatal failure before we had even set up camp."
   Text 185,416,"In the panic, some men ran for their lives - never to be seen again..."
  EndIf
  If page=4
   Text 185,408,"Some surrendered to the enemy and vowed to serve as Traitors..."
  EndIf
  If page=5
   Text 185,400,"Many weren't fortunate enough to make either choice, as they were"
   Text 185,416,"captured by the enemy and forced to serve as Hostages..."
   head=head+2
  EndIf
  If page=6
   Text 185,400,"Us? We sought refuge in these Grasslands while we planned our next move."
   Text 185,416,"We couldn't hide forever - we needed to make some sort of assault..."
   head=head+2
  EndIf
  If page=7
   Text 185,400,"I suggested camping out on either side of the field, with a view to"
   Text 185,416,"sandwiching any enemy that passed by in a blaze of machine gun fire!"
  EndIf
  If page=8
   Text 185,400,"It would take perfect marksmanship and co-operation, as the slightest misfire"
   Text 185,416,"would see us shoot each other! But that was a risk we simply had to take..."
  EndIf
  If page=9
   Text 185,400,"Only then could we eliminate so many enemies, and liberate each area of the"
   Text 185,416,"island. Progressing to the Coast was our only hope to leave this place..."
  EndIf
  If page=10
   Text 185,400,"After we liberated the Coast, we located a nearby chopper that was harboring"
   Text 185,416,"a few remaining enemies. We had no trouble seizing the chopper for our getaway..."
   head=head+2
  EndIf
  If page=11
   Text 185,400,"The 30 surviving members of our army were safely loaded into the chopper."
   Text 185,416,"We were ready to make our triumphant return home!"
   head=head+2
  EndIf
  If page=12
   Text 185,400,"However, just as i was about to board the chopper my partner turned his gun on me!!!"
   Text 185,416,"In a manic rage, he warned me away from the door as he joined the rest of our men..."
   head=head+2
  EndIf
  If page=13
   Text 185,400,"As the chopper took off, he turned to me and shouted that the army was now under HIS"
   Text 185,416,"sole authority! He was overcome with a dangerous and disturbing sense of power..."
   head=head+2
  EndIf
  If page=14
   Text 185,400,"So here i am. Stranded on a desolate war torn island."
   Text 185,416,"To think, he and i overcame incredible odds thanks to perfect 'co-operation'."
   Text 185,432,"I sat in front of his gun for 25 areas, but i never thought he would turn it on me!"
   Text 185,448,"Whether he planned to do it all along, or decided at the last minute, i'll never know."
   Text 185,466,"What i do know is that his intentions for that army cannot be good. I'm SURE of it..."
   head=head+2
  EndIf
  DrawImage gHead,161,414,head
  ;progress
  SetFont font2
  If page=1 Color 255,Rnd(130,230),0 Else Color 0,75,0
  Text 200,200,"1",1,1
  If page=2 Color 255,Rnd(130,230),0 Else Color 0,75,0
  Text 230,200,"2",1,1
  If page=3 Color 255,Rnd(130,230),0 Else Color 0,75,0
  Text 260,200,"3",1,1
  If page=4 Color 255,Rnd(130,230),0 Else Color 0,75,0
  Text 290,200,"4",1,1
  If page=5 Color 255,Rnd(130,230),0 Else Color 0,75,0
  Text 320,200,"5",1,1
  If page=6 Color 255,Rnd(130,230),0 Else Color 0,75,0
  Text 350,200,"6",1,1
  If page=7 Color 255,Rnd(130,230),0 Else Color 0,75,0
  Text 380,200,"7",1,1
  If page=8 Color 255,Rnd(130,230),0 Else Color 0,75,0
  Text 410,200,"8",1,1
  If page=9 Color 255,Rnd(130,230),0 Else Color 0,75,0
  Text 440,200,"9",1,1
  If page=10 Color 255,Rnd(130,230),0 Else Color 0,75,0
  Text 470,200,"10",1,1
  If page=11 Color 255,Rnd(130,230),0 Else Color 0,75,0
  Text 500,200,"11",1,1
  If page=12 Color 255,Rnd(130,230),0 Else Color 0,75,0
  Text 530,200,"12",1,1
  If page=13 Color 255,Rnd(130,230),0 Else Color 0,75,0
  Text 560,200,"13",1,1
  If page=14 Color 255,Rnd(130,230),0 Else Color 0,75,0
  Text 590,200,"14",1,1
  ;inst
  If progress<26
   SetFont font1
   Color 255,Rnd(130,230),255
   Text 400,550,"COMPLETE THE MAIN GAME TO REVEAL THE FULL STORY!",1,1
  EndIf
  SetFont font1
  Color 155,155,155
  Text 400,580,"LEFT/RIGHT=Scroll Pages, ENTER/ESC=Exit",1,1
	
  Flip

  ;big screenshot (F12)
  If KeyHit(88)    
   screenshot = CreateImage(800,600)
   GrabImage screenshot,400,300
   tmp = MilliSecs()/10
   SaveImage(screenshot,"screen" + tmp + ".bmp")
  EndIf
	
 Wend
 PlaySound sShot2
 StopChannel chMenu
 Titles()
End Function

;////////// Controls ///////////////////////////////////////////////////
Function Controls() 
 LoopSound sAmb4
 chMenu=PlaySound(sAmb4)
 ;frame rate
 timer=CreateTimer(frate)
 gotim=0
 While go=0 
  frames=WaitTimer(timer)
  For tcount=1 To frames
	ClsColor 0,55,0
	Cls
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	gotim=gotim+1
	If gotim>20 
	 If KeyDown(1) Then go=-1
	 If KeyDown(28) Then go=1
	EndIf
	
  Next ;end of frame rate loop

  DrawImage gLogo2,400,100
  DrawImage gControls,400,300
  ;TEXT
  SetFont font1
  Color 255,255,255
  Text 400,430,"For co-operative play you may want to share the keyboard with a second player.",1,1
  Color 155,155,155
  Text 400,450,"During the game, enemies of all kinds will enter and patrol the battlefield.",1,1
  Text 400,465,"You must fire at them from either side of the field without killing each other.",1,1
  Text 400,480,"Success demands good judgment, reflexes, and co-operation!",1,1  
  Text 400,500,"The combined remaining health of both players will determine your score.",1,1
  Text 400,515,"High scores yield medals. The best player will recieve the Top Gun award.",1,1 
  Color 255,255,255
  Text 400,535,"Consult the game manual for more detailed instructions...",1,1 
  ;inst
  SetFont font1
  Color 155,155,155
  Text 400,580,"ENTER/ESC=Exit",1,1
	
  Flip

  ;big screenshot (F12)
  If KeyHit(88)    
   screenshot = CreateImage(800,600)
   GrabImage screenshot,400,300
   tmp = MilliSecs()/10
   SaveImage(screenshot,"screen" + tmp + ".bmp")
  EndIf
	
 Wend
 PlaySound sShot2
 StopChannel chMenu
 Titles()
End Function

;////////// STORY GAME ///////////////////////////////////////////////////
Function Story() 
 LoopSound sAmb4
 chMenu=PlaySound(sAmb4)
 ;read saved data
 filein=ReadFile("hiscores.dat")
 progress=ReadInt(filein)
 For count=1 To 25
  hiscore(count)=ReadInt(filein)
 Next
 CloseFile(filein)
 ;;;;;;;;;;
 foc=0 : headtim=0 : p1head=0 : p2head=2
 timer=CreateTimer(frate)
 gotim=0
 While go=0 
  frames=WaitTimer(timer)
  For tcount=1 To frames
	ClsColor 0,55,0
	Cls
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	gotim=gotim+1
	If gotim>20 
	 If KeyDown(1) Then go=-1
	 If KeyDown(28) Then go=1
	EndIf
	
	;heads
	headtim=headtim+1
	If headtim>30 Then headtim=0
	If headtim=<15 Then p1head=0 : p2head=3
	If headtim>15 Then p1head=1 : p2head=2
	
	;selection
	If KeyDown(203) And keytim=0 Then level=level-1 : keytim=15 : PlaySound sShuffle
	If KeyDown(205) And keytim=0 Then level=level+1 : keytim=15 : PlaySound sShuffle
	If level<1 Then level=25
	If level>25 Then level=1
	If progress<26 Then level=progress
	;get level data
	;Grasslands
	If level=1
	 gSky=1 : gBG=1 : gFG=1
	 eSet=15 : eSched=5 : tntOut=1 : hosthelp=1
	EndIf
	If level=2
	 gSky=3 : gBG=1 : gFG=2
	 eSet=16 : eSched=6 : tntOut=1 : hosthelp=1
	EndIf
	If level=3
	 gSky=4 : gBG=1 : gFG=4
	 eSet=17 : eSched=1 : tntOut=1 : hosthelp=1
	EndIf
	If level=4
	 gSky=1 : gBG=1 : gFG=1
	 eSet=18 : eSched=8 : tntOut=1 : hosthelp=1
	EndIf
	If level=5
	 gSky=2 : gBG=1 : gFG=4
	 eSet=18 : eSched=7 : tntOut=0 : hosthelp=1
	EndIf
	;Plains
	If level=6
	 gSky=4 : gBG=1 : gFG=3
	 eSet=19 : eSched=1 : tntOut=1 : hosthelp=1
	EndIf
	If level=7
	 gSky=1 : gBG=2 : gFG=3
	 eSet=20 : eSched=8 : tntOut=1 : hosthelp=1
	EndIf
	If level=8
	 gSky=2 : gBG=8 : gFG=1
	 eSet=3 : eSched=4 : tntOut=0 : hosthelp=1
	EndIf
	If level=9
	 gSky=3 : gBG=2 : gFG=1
	 eSet=21 : eSched=4 : tntOut=1 : hosthelp=1
	EndIf
	If level=10
	 gSky=1 : gBG=2 : gFG=2
	 eSet=22 : eSched=6 : tntOut=1 : hosthelp=1
	EndIf
	;Town
	If level=11
	 gSky=1 : gBG=8 : gFG=2
	 eSet=23 : eSched=8 : tntOut=1 : hosthelp=1
	EndIf
	If level=12
	 gSky=4 : gBG=8 : gFG=6
	 eSet=24 : eSched=1 : tntOut=1 : hosthelp=1
	EndIf
	If level=13
	 gSky=3 : gBG=8 : gFG=1
	 eSet=25 : eSched=1 : tntOut=1 : hosthelp=1
	EndIf
	If level=14
	 gSky=4 : gBG=8 : gFG=5
	 eSet=8 : eSched=8 : tntOut=0 : hosthelp=1
	EndIf
	If level=15
	 gSky=3 : gBG=3 : gFG=7
	 eSet=26 : eSched=5 : tntOut=1 : hosthelp=1
	EndIf
	;Mountains
	If level=16
	 gSky=1 : gBG=6 : gFG=7
	 eSet=27 : eSched=1 : tntOut=1 : hosthelp=1
	EndIf
	If level=17
	 gSky=3 : gBG=6 : gFG=3
	 eSet=28 : eSched=8 : tntOut=1 : hosthelp=1
	EndIf
	If level=18
	 gSky=4 : gBG=7 : gFG=5
	 eSet=29 : eSched=5 : tntOut=0 : hosthelp=1
	EndIf
	If level=19
	 gSky=1 : gBG=6 : gFG=5
	 eSet=30 : eSched=8 : tntOut=1 : hosthelp=1
	EndIf
	If level=20
	 gSky=2 : gBG=7 : gFG=4
	 eSet=6 : eSched=4 : tntOut=1 : hosthelp=1
	EndIf
	;Coast
	If level=21
	 gSky=2 : gBG=3 : gFG=2
	 eSet=31 : eSched=5 : tntOut=0 : hosthelp=0
	EndIf
	If level=22
	 gSky=3 : gBG=8 : gFG=6
	 eSet=12 : eSched=4 : tntOut=1 : hosthelp=0
	EndIf
	If level=23
	 gSky=1 : gBG=4 : gFG=2
	 eSet=11 : eSched=3 : tntOut=0 : hosthelp=0
	EndIf
	If level=24
	 gSky=4 : gBG=4 : gFG=5
	 eSet=33 : eSched=8 : tntOut=1 : hosthelp=0
	EndIf
	If level=25
	 gSky=2 : gBG=5 : gFG=6
	 eSet=32 : eSched=7 : tntOut=0 : hosthelp=0
	EndIf
	
	;tester
	If KeyDown(200) Then testy=testy-1
	If KeyDown(208) Then testy=testy+1
	If KeyDown(203) Then testx=testx-1
	If KeyDown(205) Then testx=testx+1
	
  Next ;end of frame rate loop

  DrawImage gLogo2,400,100
  ;stage
  DrawImage sky_small(gSky),400,220
  DrawImage fg_small(gFG),400,277
  DrawImage bg_small(gBG),400,220
  ;players
  DrawImage p(1),310,240,4
  DrawImage p(2),490,240,4
  DrawImage gHead,141,344,p1head
  DrawImage gHead,244,377,p2head
  ;Text 10,10,testx
  ;Text 10,25,testy
  ;medals
  If hiscore(level)=>15 And hiscore(level)<25 Then DrawImage gMedal1,200,240 : DrawImage gMedal1,600,240
  If hiscore(level)=>25 And hiscore(level)<35 Then DrawImage gMedal2,200,240 : DrawImage gMedal2,600,240
  If hiscore(level)=>35 Then DrawImage gMedal3,200,240 : DrawImage gMedal3,600,240
  ;progress
  SetFont font1
  ;grasslands
  If level=>1 And level=<5 
	Color 255,Rnd(130,230),0
	Text 150,427,"Grasslands",1,1
	DrawImage gLevel1a,150,480 
  Else 
    Color 0,85,0
    Text 150,427,"Grasslands",1,1
    DrawImage gLevel1b,150,480
  EndIf
  ;plains
  If level=>6 And level=<10
	Color 255,Rnd(130,230),0
	Text 275,427,"Plains",1,1
	DrawImage gLevel2a,275,480 
  Else 
    Color 0,85,0
    Text 275,427,"Plains",1,1
    DrawImage gLevel2b,275,480
  EndIf
  ;town
  If level=>11 And level=<15 
	Color 255,Rnd(130,230),0
	Text 400,427,"Base Camp",1,1
	DrawImage gLevel3a,400,480 
  Else 
    Color 0,85,0
    Text 400,427,"Base Camp",1,1
    DrawImage gLevel3b,400,480
  EndIf
  ;mountains
  If level=>16 And level=<20
	Color 255,Rnd(130,230),0
	Text 525,427,"Mountains",1,1
	DrawImage gLevel4a,525,480 
  Else 
    Color 0,85,0
    Text 525,427,"Mountains",1,1
    DrawImage gLevel4b,525,480
  EndIf
  ;coast
  If level=>21 And level=<25
	Color 255,Rnd(130,230),0
	Text 650,427,"Coast",1,1
	DrawImage gLevel5a,650,480 
  Else 
    Color 0,85,0
    Text 650,427,"Coast",1,1
    DrawImage gLevel5b,650,480
  EndIf

  ;balls
  For count=1 To 25
   If hiscore(count)>0 And hiscore(count)<15 Then DrawImage gGreen,ball(count),516
   If hiscore(count)=>15 And hiscore(count)<25 Then DrawImage gBronze,ball(count),516
   If hiscore(count)=>25 And hiscore(count)<35 Then DrawImage gSilver,ball(count),516
   If hiscore(count)=>35 Then DrawImage gGold,ball(count),516
  Next
  ;TEXT
  SetFont font2
  Color 255,255,255
  Text 400,160,level_name$(level),1,1
  SetFont font1
  Color 255,180,0
  Text 400,310,"Hi Score: "+hiscore(level),1,1
  Color 255,Rnd(130,230),0
  Oval ball(level)-10,507,20,20,0
  ;LEVEL STORIES llllllllllllllll
  SetFont font1
  Color 255,255,255
  ;grasslands
  If level=1
   Text 156,330,"A few groups of Troopers and Musclemen patrol this area. Shouldn't be too much trouble."
   Text 156,345,"This is our first time using the Sure Shot tactic! Be careful until we get used to it."
  EndIf
  If level=2
   Text 156,330,"It looks like they've called out some Armoured Troopers!"
   Text 156,345,"They'll take a lot of punishment, but don't be too careless..."
  EndIf
  If level=3
   Text 156,330,"They've grown cautious about traveling in groups - they're more spread out over here. "
   Text 156,345,"We've got to be extra careful about dropping them..."
  EndIf
  If level=4
   Text 156,330,"I can't believe i didn't spot that last Knifeman! They're a devious breed."
   Text 156,345,"I've located a few of them in this area. Don't take your eyes of them..."
  EndIf
  If level=5
   Text 156,330,"It looks like they don't want us to advance out of these Grasslands."
   Text 156,345,"They've formed two large groups. Let's blast our way through!"
  EndIf
  ;plains
  If level=6
   Text 156,330,"I think i can see some sort of General in this area!"
   Text 156,345,"We must be getting close to their Base Camp..."
  EndIf
  If level=7
   Text 156,330,"There's someone over here wearing OUR colours?! It could be a Traitor or a Hostage."
   Text 156,345,"Keep your eyes peeled - if they're not armed we don't want to kill them..."
  EndIf
  If level=8
   Text 156,330,"That Hostage advised us to go through this Knifeman Training Facility."
   Text 156,345,"This could be very tricky, but it's our best route forward..."
  EndIf
  If level=9
   Text 156,330,"I see more Hostages in this area. We must be getting closer to the Camp."
   Text 156,345,"Watch your fire - we must not kill our own men..."
  EndIf
  If level=10
   Text 156,330,"They're starting to use Hostages as shields?! There's a whole group of them here."
   Text 156,345,"They know we won't fire on our own men. Stay cool and shoot around them..."
  EndIf
  ;camp
  If level=11
   Text 156,330,"This is their Base Camp. There should be a lot of Hostages around here."
   Text 156,345,"I think this is where they train Traitors as well. Keep your eyes open..."
  EndIf
  If level=12
   Text 156,330,"I was right about the Traitors! There are even more of them in this area."
   Text 156,345,"They're lost causes - we have to kill them like all of the others..."
  EndIf
  If level=13
   Text 156,330,"It all happens in the Base Camp - they're even producing explosives over here!"
   Text 156,345,"If you see an enemy handling TNT, be careful where you kill him!!!"
  EndIf
  If level=14
   Text 156,330,"This is their training facility for Explosives Experts! Things could get ugly."
   Text 156,345,"There shouldn't be any Hostages to worry about. Fire at will..."
  EndIf
  If level=15
   Text 156,330,"This is making me nervous. They're sending more Explosives Experts into the field!"
   Text 156,345,"Watch where you kill them - don't let the Hostages go down with them..."
  EndIf
  ;mountains
  If level=16
   Text 156,330,"These mountainous areas could be quite unpredictable. The enemy train some of their"
   Text 156,345,"toughest troopers in these conditions. This particular area looks okay though..."
  EndIf
  If level=17
   Text 156,330,"Did you notice that Hostage?! They're playing with our minds now, dressing OUR"
   Text 156,345,"men in THEIR colours! Be extra careful that you don't accidentally shoot them..."
  EndIf
  If level=18
   Text 156,330,"That Special Trooper took us by surprise! Things are getting difficult now."
   Text 156,345,"We've got to concentrate on the Hostage situation amongst units like that?!"
  EndIf
  If level=19
   Text 156,330,"Oh no, i'm sure i can see multiple Special Troopers over here!"
   Text 156,345,"These guys are really testing our Sure Shot tactic..."
  EndIf
  If level=20
   Text 156,330,"This area is filled with Special Troopers. It must be their training ground."
   Text 156,345,"It's all that stands between us and the Coast, so we have to do it..."
  EndIf
  ;coast
  If level=21
   Text 156,330,"This is the final push. If we can advance towards the very edge of the Coast then we"
   Text 156,345,"can finally get out of here. Just make sure we take all Hostages with us..."
  EndIf
  If level=22
   Text 156,330,"Did you notice that the Hostages weren't shouting for us?! They must have been gagged!"
   Text 156,345,"We've got to be extremely careful about who we shoot at now..."
  EndIf
  If level=23
   Text 156,330,"They've called back enemies of all kinds to stop us leaving here alive!"
   Text 156,345,"The animals seem to coming in two by two..."
  EndIf
  If level=24
   Text 156,330,"I was right - I think there's at least one of EVERY enemy type over here!"
   Text 156,345,"At least we'll get to say 'goodbye' to everyone before we leave..."
  EndIf
  If level=25
   Text 156,330,"This is it. If we can clear this area we can make our exit! They've formed two"
   Text 156,345,"huge groups again. Only problem is our Hostages are stuck amongst them..."
  EndIf
  ;TNT verdict
  If tntOut=1
   Color 155,155,155
   Text 260,371,"I was able to lay down the TNT device. Spend it wisely..."
  Else
   Color 255,0,0
   Text 260,371,"I can't get in there to lay down the TNT device! We'll have to do without..."
  EndIf
  ;inst
  SetFont font1
  If progress<26
   Color 155,155,155
   Text 400,580,"ENTER=Play Area, ESC=Exit",1,1
  Else
   Color 255,Rnd(130,230),255
   Text 400,540,"CONGRATULATIONS!",1,1
   Color 255,255,255
   Text 400,555,"You completed Sure Shot! Now see how many Gold Medals you can earn...",1,1
   Color 155,155,155
   Text 400,580,"LEFT/RIGHT=Select Area, ENTER=Play Area, ESC=Exit",1,1
  EndIf
	
  Flip

  ;big screenshot (F12)
  If KeyHit(88)    
   screenshot = CreateImage(800,600)
   GrabImage screenshot,400,300
   tmp = MilliSecs()/10
   SaveImage(screenshot,"screen" + tmp + ".bmp")
  EndIf
	
 Wend
 StopChannel chMenu
 If go=-1
  PlaySound sShot1
  Titles()
 EndIf
 If go=1
  PlaySound sLoad
  Main()
 EndIf
End Function

;////////// Customize ///////////////////////////////////////////////////
Function Custom() 
 LoopSound sAmb4
 chMenu=PlaySound(sAmb4)
 foc=2
 timer=CreateTimer(frate)
 gotim=0
 While go=0 
  frames=WaitTimer(timer)
  For tcount=1 To frames
	ClsColor 0,55,0
	Cls
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	gotim=gotim+1
	If gotim>20 
	 If KeyDown(1) Then go=-1	 
	 If KeyDown(28) Then go=1
	EndIf
	
	;selection
	If KeyDown(200) And keytim=0 Then foc=foc-1 : keytim=15 : PlaySound sShuffle
	If KeyDown(208) And keytim=0 Then foc=foc+1 : keytim=15 : PlaySound sShuffle
	If foc<2 Then foc=8
	If foc>8 Then foc=2
	If KeyDown(203) And keytim=0
	 PlaySound sShuffle
	 If foc=2 And keytim=0 Then eSet=eSet-1 : keytim=15
	 If foc=3 And keytim=0 Then eSched=eSched-1 : keytim=15
	 If foc=4 And keytim=0 Then tntOut=tntOut-1 : keytim=15
	 If foc=5 And keytim=0 Then hosthelp=hosthelp-1 : keytim=15
	 If foc=6 And keytim=0 Then gSky=gSky-1 : keytim=15
	 If foc=7 And keytim=0 Then gBG=gBG-1 : keytim=15
	 If foc=8 And keytim=0 Then gFG=gFG-1 : keytim=15
	EndIf
	If KeyDown(205) And keytim=0
	 PlaySound sShuffle
	 If foc=2 And keytim=0 Then eSet=eSet+1 : keytim=15
	 If foc=3 And keytim=0 Then eSched=eSched+1 : keytim=15
	 If foc=4 And keytim=0 Then tntOut=tntOut+1 : keytim=15
	 If foc=5 And keytim=0 Then hosthelp=hosthelp+1 : keytim=15
	 If foc=6 And keytim=0 Then gSky=gSky+1 : keytim=15
	 If foc=7 And keytim=0 Then gBG=gBG+1 : keytim=15
	 If foc=8 And keytim=0 Then gFG=gFG+1 : keytim=15
	EndIf
	If eSet<1 Then eSet=no_eSets
	If eSet>no_eSets Then eSet=1
	If eSched<1 Then eSched=no_eScheds
	If eSched>no_eScheds Then eSched=1
	If tntOut<0 Then tntOut=1
	If tntOut>1 Then tntOut=0
	If hosthelp<0 Then hosthelp=1
	If hosthelp>1 Then hosthelp=0
	If gSky>no_skies Then gSky=1
	If gSky<1 Then gSky=no_skies
	If gBG>no_bgs Then gBG=1
	If gBG<1 Then gBG=no_bgs
	If gFG>no_fgs Then gFG=1
	If gFG<1 Then gFG=no_fgs
	;progress locks
	If progress<26 Then eSet=1 : gBG=1 : gFG=1
	
  Next ;end of frame rate loop

  DrawImage gLogo2,400,100
  ;stage
  DrawImage sky_small(gSky),400,420
  DrawImage fg_small(gFG),400,477
  DrawImage bg_small(gBG),400,420
  ;TEXT
  SetFont font1
  ;enemy set
  If foc=2 Then Color 255,Rnd(130,230),0 Else Color 0,105,0
  Text 400,175,"Enemy Set "+eSet,1,1
  If foc=2 Then Color 255,255,255 Else Color 0,75,0
  Text 400,190,eSetName$(eSet),1,1
  ;enemy schedule
  If foc=3 Then Color 255,Rnd(130,230),0 Else Color 0,105,0
  Text 400,225,"Enemy Wave "+eSched,1,1
  If foc=3 Then Color 255,255,255 Else Color 0,75,0
  Text 400,240,eSchedName$(eSched),1,1
  ;tnt?
  If foc=4 Then Color 255,Rnd(130,230),0 Else Color 0,105,0
  Text 400,275,"TNT Device",1,1
  If foc=4 Then Color 255,255,255 Else Color 0,75,0
  If tntOut=0 Then Text 400,290,"Off",1,1
  If tntOut=1 Then Text 400,290,"On",1,1
  ;hostage help
  If foc=5 Then Color 255,Rnd(130,230),0 Else Color 0,105,0
  Text 400,325,"Hostage Help",1,1
  If foc=5 Then Color 255,255,255 Else Color 0,75,0
  If hosthelp=0 Then Text 400,340,"Off",1,1
  If hosthelp=1 Then Text 400,340,"On",1,1
  ;stage
  SetFont font1
  If foc=6 Then Color 255,Rnd(130,230),0 Else Color 0,105,0
  Text 400,410,"Sky "+gSky,1,1
  If foc=7 Then Color 255,Rnd(130,230),0 Else Color 0,105,0
  Text 400,445,"Background "+gBG,1,1
  If foc=8 Then Color 255,Rnd(130,230),0 Else Color 0,105,0
  Text 400,480,"Foreground "+gFG,1,1
  ;inst
  If progress<26
   SetFont font1
   Color 255,Rnd(130,230),255
   Text 400,550,"COMPLETE THE MAIN GAME TO UNLOCK MORE OPTIONS!",1,1
  EndIf
  SetFont font1
  Color 155,155,155
  Text 400,580,"UP/DOWN=Select Option, LEFT/RIGHT=Change Option, ENTER=Play, ESC=Exit",1,1
	
  Flip

  ;big screenshot (F12)
  If KeyHit(88)    
   screenshot = CreateImage(800,600)
   GrabImage screenshot,400,300
   tmp = MilliSecs()/10
   SaveImage(screenshot,"screen" + tmp + ".bmp")
  EndIf
	
 Wend
 StopChannel chMenu
 If go=-1
  PlaySound sShot1
  Titles()
 EndIf
 If go=1
  PlaySound sLoad
  Main()
 EndIf
End Function

;////////// MAIN ///////////////////////////////////////////////////
Function Main() 
 ;ambience
 If gBG=1 Then sAmb=sAmb3
 If gBG=2 Then sAmb=sAmb3
 If gBG=3 Then sAmb=sAmb4
 If gBG=4 Then sAmb=sAmb1
 If gBG=5 Then sAmb=sAmb2
 If gBG=6 Then sAmb=sAmb4
 If gBG=7 Then sAmb=sAmb4
 If gBG=8 Then sAmb=sAmb1
 LoopSound sAmb
 chAmb=PlaySound(sAmb)
 ;get random sets
 If eSet=9
	For count=1 To 15
	 schedEnemy(eSet,count)=Rnd(1,8)
	Next
 EndIf
 If eSet=10
	For count=1 To 15
	 schedEnemy(eSet,count)=Rnd(1,11)
	Next
 EndIf
 If eSched=0
	For count=1 To 15
	 schedNext(eSched,count)=Rnd(1,8000)
	Next
 EndIf
 ;RESET GAME STATE
 gameover=0
 ;players
 tntX#=400 : tntY#=452
 For count=1 To 10
  p1shot(count,0)=0 
  p1shot(count,1)=0 
  p1shot(count,2)=0
  p2shot(count,0)=0 
  p2shot(count,1)=0 
  p2shot(count,2)=0 
 Next
 For count=1 To 2
  pHealth(count)=pHealthLim(count)
  pState(count)=0
  pScore(count)=0
  pFiretim(count)=0
  pWaittim(count)=0
  pHurttim(count)=0
  pDietim(count)=0
  pSlot(count)=0
 Next
 ;setup level
 schedTim=0 : schedPos=0
 For count=1 To 15
    ;get enemy typing
	e(count)=eD(schedEnemy(eSet,count))
	eHoriz(count)=eDHoriz(schedEnemy(eSet,count))
	eVert(count)=eDVert(schedEnemy(eSet,count))
	eHealth(count)=eDHealth(schedEnemy(eSet,count))
	eSpeed#(count)=eDSpeed#(schedEnemy(eSet,count))
	eEvade(count)=eDEvade(schedEnemy(eSet,count))
	eDamage(count)=eDDamage(schedEnemy(eSet,count))
	eType(count)=eDType(schedEnemy(eSet,count))
	eSAttack(count)=eDSAttack(schedEnemy(eSet,count))
	;init enemies
	eOut(count)=0
	eX#(count)=Rnd(300,500)
	eY#(count)=700
	eDeadtim(count)=0
	eWaittim(count)=0
	eRuntim(count)=0
	eHurttim(count)=0
	eDietim(count)=0
	eEvadetim(count)=0
	eFiretim(count)=0
 Next
 ;;;;;;
 testx=400 : testy=400
 timer=CreateTimer(frate)
 gotim=0
 While go=0 
  frames=WaitTimer(timer)
  For tcount=1 To frames
	Cls
	
	gotim=gotim+1
	If gotim>20 
	 If KeyDown(1) Then go=-1
	 If KeyDown(28) And gameover>0 Then go=1
	EndIf
	
	;GAMEOVERS
	;enemies left
	enemies=0
	For count=1 To 15
		If eHealth(count)>0 And eType(count)<>2 Then enemies=enemies+1
	Next
	If gameover=0
	 ;win!
	 If pHealth(1)>0 And pHealth(2)>0 And enemies<1 Then gameover=1
	 ;death
	 If pHealth(1)<1 Or pHealth(2)<1 Then gameover=2
	EndIf
	
	;////// LEVEL TIMING ttttttttttttttttttttt
	schedTim=schedTim+1
	For count=1 To 15
		If schedNext(eSched,count)=schedTim And gameover=0 Then eOut(count)=1 : schedPos=count
	Next
	
	;FIDDLES
	
	;explode timing
	For cyc=1 To 16
	 If explode(cyc,0)=1 Then explode(cyc,3)=explode(cyc,3)+1
	Next
	;blood timing
	For cyc=1 To 35
	 If blood(cyc,0)=1 Then blood(cyc,3)=blood(cyc,3)+1
	Next

	;ENEMY ANIMS aaaaaaaaaaaaaaaaaaaaaaaaaaaaa
	For cyc=1 To no_enemies
	If eOut(cyc)=1
	 ;level up
	 If eY#(cyc)>400 Then eY#(cyc)=eY#(cyc)-1 : eState(cyc)=1 : eAtt(cyc)=0
	 If eY#(cyc)<400 Then eY#(cyc)=400
	 If eY#(cyc)=400 And eAtt(cyc)=0 Then eAtt(cyc)=Rnd(1,2)
	 ;find action
	 If eY#(cyc)=400 And eHealth(cyc)>0 And eState(cyc)=<1
		randy=Rnd(0,200)
		If randy=100 Then eState(cyc)=0
		If randy<3 Then eState(cyc)=1
		randy=Rnd(0,eEvade(cyc))
		If randy=0 Then eState(cyc)=2 : eEvadetim(cyc)=0
	 EndIf
	 If gameover=2 And eHealth(cyc)>0 And eY#(cyc)=400 Then eState(cyc)=22 
	 ;waiting
	 If eState(cyc)=0
	  eWaittim(cyc)=eWaittim(cyc)+1
	  If eWaittim(cyc)>100
	    randy=Rnd(0,2)
	    If randy=0 Then eFrame(cyc)=0
	    If randy=1 Then eFrame(cyc)=3  
	    If randy=2 Then eFrame(cyc)=6   
		eWaittim(cyc)=0
	  EndIf
	 EndIf
	 ;running
	 If eState(cyc)=1
	  eRuntim(cyc)=eRuntim(cyc)+1
	  eFrame(cyc)=0
	  If eRuntim(cyc)>32 Then eRuntim(cyc)=0
	  If eRuntim(cyc)>8 Then eFrame(cyc)=1
	  If eRuntim(cyc)>16 Then eFrame(cyc)=0
	  If eRuntim(cyc)>24 Then eFrame(cyc)=2
	  randy=Rnd(0,50)
	  If randy=0 Then eAtt(cyc)=Rnd(1,2)
	  If eAtt(cyc)=1 Then eX#(cyc)=eX#(cyc)-eSpeed#(cyc) : eDir(cyc)=12
	  If eAtt(cyc)=2 Then eX#(cyc)=eX#(cyc)+eSpeed#(cyc) : eDir(cyc)=0
	 EndIf
	 ;evade down
	 If eState(cyc)=2 
	  eEvadetim(cyc)=eEvadetim(cyc)+1
	  eFrame(cyc)=7
	  If eEvadetim(cyc)>15 Then eFrame(cyc)=8 : eState(cyc)=3 : eEvadetim(cyc)=0   
	 EndIf
	 ;evading
	 If eState(cyc)=3 
	  eFrame(cyc)=8
	  randy=Rnd(0,200)
	  If randy=0 Then eState(cyc)=4 : eEvadetim(cyc)=0
	 EndIf
	 ;evade up
	 If eState(cyc)=4 
	  eEvadetim(cyc)=eEvadetim(cyc)+1
	  eFrame(cyc)=7
	  If eEvadetim(cyc)>15 Then eFrame(cyc)=6 : eState(cyc)=0 : eEvadetim(cyc)=0    
	 EndIf
	 ;hurt
	 If eState(cyc)=10 
	  eHurttim(cyc)=eHurttim(cyc)+1
	  eFrame(cyc)=9
	  If eHurttim(cyc)>15  
	   eState(cyc)=1 : eRuntim(cyc)=0 : eFrame(cyc)=0 
	   randy=Rnd(0,(eEvade(cyc)/4))
	   If randy=0 Then eState(cyc)=2 : eEvadetim(cyc)=0 : eFrame(cyc)=7
       If randy=1 Then eState(cyc)=0 : eWaittim(cyc)=0 : eFrame(cyc)=3 
	  EndIf
	 EndIf
	 ;dying
	 If eState(cyc)=11
	  eDietim(cyc)=eDietim(cyc)+1
	  eFrame(cyc)=9
	  If eDietim(cyc)>10 Then eFrame(cyc)=10 
	  If eDietim(cyc)>20 Then eFrame(cyc)=11 : eState(cyc)=12
	  If eDietim(cyc)=3 
		randy=Rnd(1,2)
		If randy=1 Then PlaySound sDie1 Else PlaySound sDie2
	  EndIf
	  ;exploder
	  If eType(cyc)=3 And eDietim(cyc)=3
	    explode(cyc,0)=1
		explode(cyc,1)=eX#(cyc)
		explode(cyc,2)=370
		explode(cyc,3)=0 
	  EndIf   
	 EndIf
	 ;dead
	 If eState(cyc)=12 
		eFrame(cyc)=11 : eDeadtim(cyc)=eDeadtim(cyc)+1
		If eType(cyc)=2 Then gameover=2
	 EndIf
	 If eDeadtim(cyc)>1000 Then eOut(cyc)=0
	 ;KILL!
	 If eX#(cyc)<120 
		eDir(cyc)=12
		If eType(cyc)=2 
		 eX#(cyc)=30 : eState(cyc)=25
		Else
		 eX#(cyc)=120 : eState(cyc)=20 : eFiretim(cyc)=0 : eFrame(cyc)=4
		EndIf
	 EndIf	 
	 If eX#(cyc)>680 
		eDir(cyc)=0
		If eType(cyc)=2 
		 eX#(cyc)=770 : eState(cyc)=26
		Else
		 eX#(cyc)=680 : eState(cyc)=21 : eFiretim(cyc)=0 : eFrame(cyc)=4
		EndIf
	 EndIf
	 ;kill p1
	 If eState(cyc)=20
		eFiretim(cyc)=eFiretim(cyc)+1
		eFrame(cyc)=4 
		If eFiretim(cyc)>10 Then eFrame(cyc)=5
		If eFiretim(cyc)>20 Then eFiretim(cyc)=0
		If eFiretim(cyc)=10
		    PlaySound eSAttack(cyc)
			PlaySound sHit2
			PlaySound sPain2
			pHealth(1)=pHealth(1)-eDamage(cyc)
			If pHealth(1)<1 
		 	 pState(1)=2 : pDietim(1)=0 
			Else
		 	 pState(1)=1 : pHurttim(1)=0
			EndIf
	    	blood(20+cyc,0)=1
			blood(20+cyc,1)=Rnd(pX(1)-5,pX(1)+5)
			blood(20+cyc,2)=Rnd(395,405)
			blood(20+cyc,3)=0
			;exploder
	  		If eType(cyc)=3
	    	 explode(cyc,0)=1
		   	 explode(cyc,1)=eX#(cyc)
			 explode(cyc,2)=370
			 explode(cyc,3)=0 
	  		EndIf
		EndIf
	 EndIf
	 ;kill p2
	 If eState(cyc)=21
		eFiretim(cyc)=eFiretim(cyc)+1
		eFrame(cyc)=4 
		If eFiretim(cyc)>10 Then eFrame(cyc)=5
		If eFiretim(cyc)>20 Then eFiretim(cyc)=0
		If eFiretim(cyc)=10
		    PlaySound eSAttack(cyc)
			PlaySound sHit2
			PlaySound sPain2
			pHealth(2)=pHealth(2)-eDamage(cyc)
			If pHealth(2)<1 
		 	 pState(2)=2 : pDietim(2)=0 
			Else
		 	 pState(2)=1 : pHurttim(2)=0
			EndIf
	    	blood(20+cyc,0)=1
			blood(20+cyc,1)=Rnd(pX(2)-5,pX(2)+5)
			blood(20+cyc,2)=Rnd(395,405)
			blood(20+cyc,3)=0
			;exploder
	  		If eType(cyc)=3
	    	 explode(cyc,0)=1
		   	 explode(cyc,1)=eX#(cyc)
			 explode(cyc,2)=370
			 explode(cyc,3)=0 
	  		EndIf
		EndIf
	 EndIf
	 ;over
	 If eState(cyc)=22 Then eFrame(cyc)=3
	 ;saved by p1!
	 If eState(cyc)=25
	  eDir(cyc)=0
	  eDeadtim(cyc)=eDeadtim(cyc)+1
	  eWaittim(cyc)=eWaittim(cyc)+1
	  If eWaittim(cyc)>100
	    randy=Rnd(0,2)
	    If randy=0 Then eFrame(cyc)=0
	    If randy=1 Then eFrame(cyc)=4  
	    If randy=2 Then eFrame(cyc)=5   
		eWaittim(cyc)=0
	  EndIf
	 EndIf
	 ;saved by p2!
	 If eState(cyc)=26
	  eDir(cyc)=12
	  eDeadtim(cyc)=eDeadtim(cyc)+1
	  eWaittim(cyc)=eWaittim(cyc)+1
	  If eWaittim(cyc)>100
	    randy=Rnd(0,2)
	    If randy=0 Then eFrame(cyc)=0
	    If randy=1 Then eFrame(cyc)=4  
	    If randy=2 Then eFrame(cyc)=5   
		eWaittim(cyc)=0
	  EndIf
	 EndIf
	EndIf;end if out
	Next
	
	;PLAYER ANIMS aaaaaaaaaaaaaaaaaaaaaaaaaaaaa
	For cyc=1 To 2
	 If pHealth(cyc)<1 Then pHealth(cyc)=0
	 If gameover=1 Then pState(cyc)=22 
	 If gameover=2 And pHealth(cyc)>0 Then pState(cyc)=4
	 If gameover=2 And pHealth(cyc)<1 Then pState(cyc)=3 
	 ;waiting
	 If pState(cyc)=0
	  pWaittim(cyc)=pWaittim(cyc)+1
	  pFrame(cyc)=1
	  If pWaittim(cyc)>2 Then pFiretim(cyc)=0
	  If pWaittim(cyc)>50 Then pFrame(cyc)=0 
	  If pWaittim(cyc)>250 Then pFrame(cyc)=4
	 EndIf
	 ;hurt
	 If pState(cyc)=1 
	  pHurttim(cyc)=pHurttim(cyc)+1
	  pFrame(cyc)=5
	  If pHurttim(cyc)>15 Then pState(cyc)=0 : pWaittim(cyc)=0   
	 EndIf
	 ;dying
	 If pState(cyc)=2 
	  pDietim(cyc)=pDietim(cyc)+1
	  pFrame(cyc)=5
	  If pDietim(cyc)>10 Then pFrame(cyc)=10 
	  If pDietim(cyc)>17 Then pFrame(cyc)=11 : pState(cyc)=3
	  If pDietim(cyc)=3 
		randy=Rnd(1,2)
		If randy=1 Then PlaySound sDie1 Else PlaySound sDie2
	  EndIf    
	 EndIf
	 ;dead
	 If pState(cyc)=3 Then pFrame(cyc)=11
	 ;pissed off
	 If pState(cyc)=4 Then pFrame(cyc)=5
	 ;victory
	 If pState(cyc)=22
	  pWaittim(cyc)=pWaittim(cyc)+1
	  pFrame(cyc)=8
	  If pWaittim(cyc)>20 Then pFrame(cyc)=9
	  If pWaittim(cyc)>40 Then pWaittim(cyc)=0 
	 EndIf
	Next
	
	;p1 fire 111111111111111111111111111111111111111111111
	If KeyDown(42) And pState(1)=0 And KeyDown(29)=0
	    pWaittim(1)=0  
		pFiretim(1)=pFiretim(1)+1
		If pFiretim(1)>12 Then pFiretim(1)=1   
		If pFiretim(1)=<6 Then pFrame(1)=2 Else pFrame(1)=3
		;release a shot
		If pFiretim(1)=1 Or pFiretim(1)=7
		 randy=Rnd(1,5)
		 If randy=1 Then PlaySound sShot2 Else PlaySound sShot1 
		 pSlot(1)=pSlot(1)+1
		 If pSlot(1)>10 Then pSlot(1)=1
		 p1Shot(pSlot(1),0)=1;Out?
		 p1Shot(pSlot(1),1)=123;X
		 p1Shot(pSlot(1),2)=Rnd(411,421);Y
		EndIf
	EndIf
	;tnt fiddle
	If KeyDown(29) And pState(1)=0 And tntOut=1
	  tntX#=tntX#-3 : tntY#=Rnd(450,453)
	  pWaittim(1)=0 
	  pFiddletim(1)=pFiddletim(1)+1
	  If pFiddletim(1)>12 Then pFiddletim(1)=1 : PlaySound sShuffle   
	  If pFiddletim(1)=<6 Then pFrame(1)=6 Else pFrame(1)=7
	EndIf
	;p1 bullets
    For cyc=1 To 10
	 If p1Shot(cyc,0)=1
	  p1Shot(cyc,1)=p1Shot(cyc,1)+10
	  ;hit p2
	  If p1Shot(cyc,1)>pX(2)-20 And p1Shot(cyc,1)<pX(2)+20 And pHealth(2)>0
		randy=Rnd(1,5)
		If randy=1 Then PlaySound sHit1
		If randy=2 Then PlaySound sHit2
		If randy=3 Then PlaySound sHit3
		randy=Rnd(1,3)
		If randy=1 Then PlaySound sImpact1
		If randy=2 Then PlaySound sImpact2
		If randy=3 Then PlaySound sImpact3
		randy=Rnd(1,10)
		If randy=1 Then PlaySound sPain1
		If randy=2 Then PlaySound sPain2
		If gameover=0 Then pHealth(2)=pHealth(2)-1 : pScore(1)=pScore(1)-1
		If pHealth(2)<1 
		 PlaySound sDie2
		 pState(2)=2 : pDietim(2)=0 
		Else
		 pState(2)=1 : pHurttim(2)=0
		EndIf
		p1Shot(cyc,0)=0
	    blood(cyc,0)=1
		blood(cyc,1)=pX(2)
		blood(cyc,2)=p1Shot(cyc,2)
		blood(cyc,3)=0
	  EndIf
	  ;hit enemy
	  For v=1 To no_enemies
	   If p1Shot(cyc,1)>eX#(v)-eHoriz(v) And p1Shot(cyc,1)<eX#(v)+eHoriz(v) And p1Shot(cyc,2)>eY#(v)-eVert(v) And p1Shot(cyc,2)<eY#(v)+eVert(v) And eHealth(v)>0 And eState(v)<>3 And eOut(v)=1 And eY#(v)=400
		randy=Rnd(1,5)
		If randy=1 Then PlaySound sHit1
		If randy=2 Then PlaySound sHit2
		If randy=3 Then PlaySound sHit3
		randy=Rnd(1,3)
		If randy=1 Then PlaySound sImpact1
		If randy=2 Then PlaySound sImpact2
		If randy=3 Then PlaySound sImpact3
		randy=Rnd(1,10)
		If randy=1 Then PlaySound sPain1
		If randy=2 Then PlaySound sPain2
		eX#(v)=eX#(v)+5
		If eType(v)=2 Then pScore(1)=pScore(1)-1 Else pScore(1)=pScore(1)+1
		eHealth(v)=eHealth(v)-1
		If eHealth(v)<1 
		 eState(v)=11 : eDietim(v)=0 
		Else
		 eState(v)=10 : eHurttim(v)=0
		EndIf
		p1Shot(cyc,0)=0
	    blood(cyc,0)=1
		blood(cyc,1)=eX#(v)
		blood(cyc,2)=p1Shot(cyc,2)-5
		blood(cyc,3)=0
	   EndIf
	  Next
	  ;rico
	  For v=1 To 10
	   If p1Shot(cyc,1)>p2Shot(v,1)-10 And p1Shot(cyc,1)<p2Shot(v,1)+10 And p1Shot(cyc,2)=p2Shot(v,2) And p2shot(v,0)=1
		PlaySound sRico
		p1Shot(cyc,0)=0 : p2Shot(v,0)=0
	   EndIf
	  Next
	 EndIf
	 If p1Shot(cyc,1)>820 Then p1Shot(cyc,0)=0
    Next

	;p2 fire 222222222222222222222222222222222222222222222222
	If KeyDown(54) And pState(2)=0 And KeyDown(157)=0
	    pWaittim(2)=0  
		pFiretim(2)=pFiretim(2)+1
		If pFiretim(2)>12 Then pFiretim(2)=1   
		If pFiretim(2)=<6 Then pFrame(2)=2 Else pFrame(2)=3
		;release a shot
		If pFiretim(2)=1 Or pFiretim(2)=7
		 randy=Rnd(1,5)
		 If randy=1 Then PlaySound sShot2 Else PlaySound sShot1 
		 pSlot(2)=pSlot(2)+1
		 If pSlot(2)>10 Then pSlot(2)=1
		 p2Shot(pSlot(2),0)=1;Out?
		 p2Shot(pSlot(2),1)=677;X
		 p2Shot(pSlot(2),2)=Rnd(411,421);Y
		EndIf
	EndIf
	;tnt fiddle
	If KeyDown(157) And pState(2)=0 And tntOut=1
	  tntX#=tntX#+3 : tntY#=Rnd(450,453)
	  pWaittim(2)=0 
	  pFiddletim(2)=pFiddletim(2)+1
	  If pFiddletim(2)>12 Then pFiddletim(2)=1 : PlaySound sShuffle  
	  If pFiddletim(2)=<6 Then pFrame(2)=6 Else pFrame(2)=7
	EndIf
	;p2 bullets
    For cyc=1 To 10
	 If p2Shot(cyc,0)=1
	  p2Shot(cyc,1)=p2Shot(cyc,1)-10
	  ;hit p2
	  If p2Shot(cyc,1)>pX(1)-20 And p2shot(cyc,1)<pX(1)+20 And pHealth(1)>0
		randy=Rnd(1,5)
		If randy=1 Then PlaySound sHit1
		If randy=2 Then PlaySound sHit2
		If randy=3 Then PlaySound sHit3
		randy=Rnd(1,3)
		If randy=1 Then PlaySound sImpact1
		If randy=2 Then PlaySound sImpact2
		If randy=3 Then PlaySound sImpact3
		randy=Rnd(1,10)
		If randy=1 Then PlaySound sPain1
		If randy=2 Then PlaySound sPain2
		If gameover=0 Then pHealth(1)=pHealth(1)-1 : pScore(2)=pScore(2)-1
		If pHealth(1)<1 
		 PlaySound sDie2
		 pState(1)=2 : pDietim(1)=0 
		Else
		 pState(1)=1 : pHurttim(1)=0
		EndIf
		p2Shot(cyc,0)=0
	    blood(10+cyc,0)=1
		blood(10+cyc,1)=pX(1)
		blood(10+cyc,2)=p2Shot(cyc,2)
		blood(10+cyc,3)=0
	  EndIf
	  ;hit enemy
	  For v=1 To no_enemies
	   If p2Shot(cyc,1)>eX#(v)-eHoriz(v) And p2Shot(cyc,1)<eX#(v)+eHoriz(v) And p2Shot(cyc,2)>eY#(v)-eVert(v) And p2Shot(cyc,2)<eY#(v)+eVert(v) And eHealth(v)>0 And eState(v)<>3 And eOut(v)=1 And eY#(v)=400
		randy=Rnd(1,5)
		If randy=1 Then PlaySound sHit1
		If randy=2 Then PlaySound sHit2
		If randy=3 Then PlaySound sHit3
		randy=Rnd(1,3)
		If randy=1 Then PlaySound sImpact1
		If randy=2 Then PlaySound sImpact2
		If randy=3 Then PlaySound sImpact3
		randy=Rnd(1,10)
		If randy=1 Then PlaySound sPain1
		If randy=2 Then PlaySound sPain2
		eX#(v)=eX#(v)-5
		If eType(v)=2 Then pScore(2)=pScore(2)-1 Else pScore(2)=pScore(2)+1
		eHealth(v)=eHealth(v)-1
		If eHealth(v)<1 
		 eState(v)=11 : eDietim(v)=0 
		Else
		 eState(v)=10 : eHurttim(v)=0
		EndIf
		p2Shot(cyc,0)=0
	    blood(cyc,0)=1
		blood(cyc,1)=eX#(v)
		blood(cyc,2)=p2Shot(cyc,2)-5
		blood(cyc,3)=0
	   EndIf
	  Next
	  ;rico
	  For v=1 To 10
	   If p2Shot(cyc,1)>p1Shot(v,1)-10 And p2Shot(cyc,1)<p1Shot(v,1)+10 And p2Shot(cyc,2)=p1Shot(v,2) And p1shot(v,0)=1
		PlaySound sRico
		p1Shot(cyc,0)=0 : p2Shot(v,0)=0
	   EndIf
	  Next
	 EndIf
	 If p2Shot(cyc,1)<-20 Then p2Shot(cyc,0)=0
    Next

	;EXPLODER
	If KeyDown(57) And tntOut=1 And pState(1)=0 And pState(2)=0
	    tntOut=0
		pFrame(1)=6 : pFrame(2)=7
		explode(16,0)=1
		explode(16,1)=tntX#
		explode(16,2)=370
		explode(16,3)=0
	EndIf
	;explosive kills
	For xcyc=1 To 16
	  If explode(xcyc,0)=1 And explode(xcyc,3)<50
	    If explode(xcyc,3)=0 Then PlaySound sExplode
	    ;kill p1
	    If explode(xcyc,1)<170 And pHealth(1)>0 
		 pHealth(1)=0 : pState(1)=2 : pDietim(1)=0 
	    EndIf
	    ;kill p2
	    If explode(xcyc,1)>630 And pHealth(2)>0 
		 pHealth(2)=0 : pState(2)=2 : pDietim(2)=0 
	    EndIf
	    ;kill enemies
	    For v=1 To no_enemies
	     If eX#(v)<explode(xcyc,1)+90 And eX#(v)>explode(xcyc,1)-90 And eHealth(v)>0 And eOut(v)=1 And eY#(v)=400
		  eHealth(v)=0 : eState(v)=11 : eDietim(v)=0 
	     EndIf
	    Next
	  EndIf;if explosion out
	Next
	
  Next ;end of frame rate loop

  ;/// DISPLAY ///////
  DrawImage sky(gSky),400,196
  DrawImage fg(gFG),400,493
  DrawImage bg(gBG),400,196
  ;If level=25 Then DrawImage gChopper,400,320
  ;tnt
  If tntX#<100 Then tntX#=100
  If tntX#>690 Then tntX#=690
  If tntOut=1 Then DrawImage pTNT,tntX#,tntY#
  ;explosions
  For cyc=1 To 16
    If explode(cyc,0)=1
	 spurt=0
	 If explode(cyc,3)>10 Then spurt=1
	 If explode(cyc,3)>20 Then spurt=2
	 If explode(cyc,3)>30 Then spurt=1
	 If explode(cyc,3)>40 Then spurt=2
	 If explode(cyc,3)>50 Then spurt=1
	 If explode(cyc,3)>60 Then spurt=0
	 If explode(cyc,3)>70 Then explode(cyc,0)=0
	 DrawImage gExplode,explode(cyc,1),explode(cyc,2),spurt
	EndIf
  Next
  ;players
  For cyc=1 To 2
   DrawImage p(cyc),pX(cyc),pY(cyc),pFrame(cyc)
  Next
  ;p1 bullets
  For cyc=1 To 10
	If p1Shot(cyc,0)=1 Then DrawImage pBullet(1),p1Shot(cyc,1),p1Shot(cyc,2)
  Next
  ;p2 bullets
  For cyc=1 To 10
	If p2Shot(cyc,0)=1 Then DrawImage pBullet(2),p2Shot(cyc,1),p2Shot(cyc,2)
  Next
  ;enemies
  For cyc=1 To no_enemies
   If eOut(cyc)=1 
	DrawImage e(cyc),eX#(cyc),eY#(cyc),eFrame(cyc)+eDir(cyc)
	;hostage words
	If eType(cyc)=2 And hosthelp=1
	 If eX#(cyc)>120 And eX#(cyc)<680
		SetFont font1
		If eHealth(cyc)>0 
		 Color 255,Rnd(130,230),0
		 If eState(cyc)=10
		  Text eX#(cyc),eY#(cyc)-60,"HEY!",1,1
		 Else
		  Text eX#(cyc),eY#(cyc)-60,"Don't Shoot!",1,1
		 EndIf
		Else
		 Color Rnd(130,230),0,0
		 Text eX#(cyc),eY#(cyc)-60,"Hostage Down!",1,1
		EndIf
	 Else
	    SetFont font1
		Color 255,Rnd(130,230),0
		Text eX#(cyc),eY#(cyc)-60,"Saved!",1,1
	 EndIf
	EndIf;end if hostage
   EndIf;end if out
  Next
  ;blood spurts
  For cyc=1 To 35
    If blood(cyc,0)=1
	 spurt=0
	 If blood(cyc,3)>5 Then spurt=1
	 If blood(cyc,3)>10 Then spurt=2
	 If blood(cyc,3)>15 Then spurt=1
	 If blood(cyc,3)>20 Then spurt=0
	 If blood(cyc,3)>25 Then blood(cyc,0)=0
	 DrawImage gBlood,blood(cyc,1),blood(cyc,2),spurt
	EndIf
  Next
	
  DrawImage gLogo2,400,50
  ;TEXT
  SetFont font2
  Color 0,155,0
  If pHealth(1)+pHealth(2)=>15 And pHealth(1)+pHealth(2)<25 Then Color 130,80,0
  If pHealth(1)+pHealth(2)=>25 And pHealth(1)+pHealth(2)<35 Then Color 200,200,205
  If pHealth(1)+pHealth(2)=>35 Then Color 255,220,0
  Text 400,103,"Score: "+(pHealth(1)+pHealth(2)),1,1
  SetFont font1
  Color 255,180,0
  If game=1 Then Text 400,120,"Hi Score: "+hiscore(level),1,1
  Color 255,255,255
  Text 400,580,enemies+" Enemies Remaining",1,1
  If pHealth(1)=<1 Then Color Rnd(150,230),0,0 Else Color 255,255,255
  Text 70,475,pHealth(1),1,1
  If pHealth(2)=<1 Then Color Rnd(150,230),0,0 Else Color 255,255,255
  Text 730,475,pHealth(2),1,1
  ;win/lose
  If gameover=1
   If pHealth(1)+pHealth(2)=>15 And pHealth(1)+pHealth(2)<25 Then DrawImage gMedal1,200,250 : DrawImage gMedal1,600,250
   If pHealth(1)+pHealth(2)=>25 And pHealth(1)+pHealth(2)<35 Then DrawImage gMedal2,200,250 : DrawImage gMedal2,600,250
   If pHealth(1)+pHealth(2)=>35 Then DrawImage gMedal3,200,250 : DrawImage gMedal3,600,250
   DrawImage gClear,400,250
   ;top gun
   SetFont font1
   Color 255,Rnd(130,235),0
   If pScore(2)>pScore(1)
    Text 730,350,"Top Gun!",1,1
   Else
    Text 70,350,"Top Gun!",1,1
   EndIf
  EndIf
  If gameover=2 Then DrawImage gFail,400,250

  Flip

  ;big screenshot (F12)
  If KeyHit(88)    
   screenshot = CreateImage(800,600)
   GrabImage screenshot,400,300
   tmp = MilliSecs()/10
   SaveImage(screenshot,"screen" + tmp + ".bmp")
  EndIf
	
 Wend
 StopChannel chAmb
 PlaySound sLoad
 ;save progress
 If gameover=1 And game=1
    If progress<level+1 Then progress=level+1
	If pHealth(1)+pHealth(2)>hiscore(level)
	 hiscore(level)=pHealth(1)+pHealth(2)
	EndIf
	fileout=WriteFile("hiscores.dat")
	WriteInt fileout,progress
	For count=1 To 25
	  WriteInt fileout,hiscore(count)
	Next
	CloseFile(fileout)
 EndIf
 If game=1
  If level=25 And gameover=1
   Intro()
  Else
   Story()
  EndIf
 EndIf
 If game=2
  Custom()
 EndIf
End Function

;LOADING SCREEN
;Function Load()
;End Function 

End