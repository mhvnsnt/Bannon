;-------------------------------------------------------------------------
;///////////////////////////// BOXER'S STORY /////////////////////////////
;-------------------------------------------------------------------------
;~~~~~~~~~~~~~~~~~~~~~ Copyright © Mat Dickie 2002 ~~~~~~~~~~~~~~~~~~~~~~~
;~~~~~~~~~~ This program may not be re-released under any other ~~~~~~~~~~
;~~~~~~~ identity or sold commercially without express permission. ~~~~~~~
;~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

AppTitle "Boxer's Story"
Graphics3D 640,480,16,1
AutoMidHandle True
SeedRnd(MilliSecs()) 
SetBuffer BackBuffer()
;data
Global filein,fileout,saver,loader,optBlood=1

;FONTS ffffffffffffffffffffffffffffffffffffffffff
Global font1=LoadFont("helvetica",15,1,0,0)
Global font2=LoadFont("helvetica",45,1,0,0)
Global font3=LoadFont("helvetica",20,1,0,0)
Global gLogo=LoadImage("gfx\logo.bmp")
MaskImage gLogo,0,0,0
Global gLogo22=LoadImage("gfx\logo2.bmp")
MaskImage gLogo22,0,0,0
Global gLogo3=LoadImage("gfx\logo3.bmp")
MaskImage gLogo3,0,0,0
Global gLogo4=LoadImage("gfx\logo4.bmp")
MaskImage gLogo4,0,0,0
Global sCrowd2=LoadSound("sfx/crowd2.wav")

;LOADING 1
Cls
DrawImage gLogo,320,240
SetFont font1
Color 155,155,155
Text 320,350,"LOADING",1,1
Text 320,365,"Please Wait...",1,1
Flip

Const FPS=30

;SOUND sssssssssssssssssssssssssssssss
Global chMusic_Menu,chMusic_Story,chMusic_Fantasy,chCrowd,sTiger,sCrowd
Global sImpact1=LoadSound("sfx/impact1.wav")
Global sImpact2=LoadSound("sfx/impact2.wav")
Global sImpact3=LoadSound("sfx/impact3.wav")
Global sImpact4=LoadSound("sfx/impact4.wav")
Global sFall=LoadSound("sfx/fall.wav")
Global sCrowd1=LoadSound("sfx/crowd1.wav")
Global sQuiet=LoadSound("sfx/quiet.wav")
Global sCrowd3=LoadSound("sfx/crowd3.wav")
Global sChant=LoadSound("sfx/chant.wav")
Global sCrowdCount=LoadSound("sfx/count.wav")
Global sBell=LoadSound("sfx/bell.wav")
Global sTiger1=LoadSound("sfx/tTiger1.wav")
Global sTiger2=LoadSound("sfx/tTiger2.wav")
Dim sCount(10)
sCount(1)=LoadSound("sfx/one.wav")
sCount(2)=LoadSound("sfx/two.wav")
sCount(3)=LoadSound("sfx/three.wav")
sCount(4)=LoadSound("sfx/four.wav")
sCount(5)=LoadSound("sfx/five.wav")
sCount(6)=LoadSound("sfx/six.wav")
sCount(7)=LoadSound("sfx/seven.wav")
sCount(8)=LoadSound("sfx/eight.wav")
sCount(9)=LoadSound("sfx/nine.wav")
sCount(10)=LoadSound("sfx/ten.wav")

;music
Global sMusic_Menu=LoadSound("music/music_mainmenu.wav")
Global sMusic_Story=LoadSound("music/music_story.wav")
Global sMusic_Fantasy=LoadSound("music/music_fantasy.wav")
;LOADING 2
Cls
PlaySound sImpact2
DrawImage gLogo22,320,240
SetFont font1
Color 155,155,155
Text 320,350,"LOADING",1,1
Text 320,365,"Please Wait...",1,1
Flip
Global sMusic_Intro1=LoadSound("music/music_fightintro.wav")
Global sMusic_Intro2=LoadSound("music/music_champintro.wav")
Global sMusic_Outro1=LoadSound("music/music_fightoutro.wav")
Global sMusic_Outro2=LoadSound("music/music_champwin.wav")

;IMAGES
Global gTitles1=LoadImage("gfx\titles.bmp")
MaskImage gTitles1,255,255,255
Global gAdam=LoadImage("gfx\Adam.bmp")
Global gMat=LoadImage("gfx\Mat.bmp")
Global gLogo2=LoadImage("gfx\logo_small.bmp")
Global gKooldog=LoadImage("gfx\kooldog_small.bmp")
Global gTitles2=LoadImage("gfx\titles_small.bmp")
Global gBelt=LoadImage("gfx\title.bmp")
MaskImage gBelt,255,0,255
Global gVs=LoadImage("gfx\vs.bmp")
MaskImage gVs,255,0,255
Global gColour=LoadImage("gfx\colour.bmp")
MaskImage gColour,255,0,255
Global gStats=LoadImage("gfx\stats.bmp")
MaskImage gStats,255,0,255
Dim gStar(5)
gStar(1)=LoadImage("gfx\1star.bmp")	
MaskImage gStar(1),255,0,255
gStar(2)=LoadImage("gfx\2star.bmp")	
MaskImage gStar(2),255,0,255
gStar(3)=LoadImage("gfx\3star.bmp")	
MaskImage gStar(3),255,0,255
gStar(4)=LoadImage("gfx\4star.bmp")	
MaskImage gStar(4),255,0,255
gStar(5)=LoadImage("gfx\5star.bmp")
MaskImage gStar(5),255,0,255		
;movies
Global gMovies=LoadImage("gfx\movies.bmp")
MaskImage gMovies,255,0,255
Global gGlow=LoadImage("gfx\glow.bmp")
MaskImage gGlow,255,0,255
;arena images
Dim gArena(10)
Global aron

;LOADING 3
Cls
PlaySound sImpact2
DrawImage gLogo3,320,240
SetFont font1
Color 155,155,155
Text 320,350,"LOADING",1,1
Text 320,365,"Please Wait...",1,1
Flip

;TEXTURES ttttttttttttttttttttttttttttttttttttttttt
Dim tex(105)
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
;hair
tex(17)=LoadTexture("textures/hair_black.bmp",4)
tex(18)=LoadTexture("textures/hair_brown1.bmp",4)
tex(19)=LoadTexture("textures/hair_brown2.bmp",4)
tex(20)=LoadTexture("textures/hair_blonde1.bmp",4)
tex(21)=LoadTexture("textures/hair_generic1.bmp",4)
tex(22)=LoadTexture("textures/hair_generic2.bmp",4)
tex(23)=LoadTexture("textures/hair_mrt.bmp",4)
;tops
tex(24)=LoadTexture("textures/top_body1.bmp",4)
tex(25)=LoadTexture("textures/top_body2.bmp",4)
tex(26)=LoadTexture("textures/top_body3.bmp",4)
tex(27)=LoadTexture("textures/top_body4.bmp",4)
;solids
tex(28)=LoadTexture("textures/skin_white.bmp",4)
tex(29)=LoadTexture("textures/skin_black.bmp",4)
tex(30)=LoadTexture("textures/solid_red.bmp",4)
tex(31)=LoadTexture("textures/solid_leather.bmp",4)
tex(32)=LoadTexture("textures/solid_white.bmp",4)
tex(33)=LoadTexture("textures/solid_white2.bmp",4)
;mixes
tex(34)=LoadTexture("textures/skin_whitetat1.bmp",4)
tex(35)=LoadTexture("textures/skin_band1.bmp",4)
tex(36)=LoadTexture("textures/skin_band2.bmp",4)
tex(37)=LoadTexture("textures/socks_black1.bmp",4)
tex(38)=LoadTexture("textures/socks_black2.bmp",4)
tex(39)=LoadTexture("textures/socks_white1.bmp",4)
tex(40)=LoadTexture("textures/socks_white2.bmp",4)
tex(41)=LoadTexture("textures/glove_red1.bmp",4)
tex(42)=LoadTexture("textures/glove_red2.bmp",4)
;shorts
tex(43)=LoadTexture("textures/shorts_br1.bmp",4)
tex(44)=LoadTexture("textures/shorts_br2.bmp",4)
tex(45)=LoadTexture("textures/shorts_br3.bmp",4)
tex(46)=LoadTexture("textures/shorts_bw1.bmp",4)
tex(47)=LoadTexture("textures/shorts_bw2.bmp",4)
tex(48)=LoadTexture("textures/shorts_bw3.bmp",4)
tex(49)=LoadTexture("textures/shorts_by1.bmp",4)
tex(50)=LoadTexture("textures/shorts_by2.bmp",4)
tex(51)=LoadTexture("textures/shorts_by3.bmp",4)
tex(52)=LoadTexture("textures/shorts_rw1.bmp",4)
tex(53)=LoadTexture("textures/shorts_rw2.bmp",4)
tex(54)=LoadTexture("textures/shorts_rw3.bmp",4)
tex(55)=LoadTexture("textures/shorts_ry1.bmp",4)
tex(56)=LoadTexture("textures/shorts_ry2.bmp",4)
tex(57)=LoadTexture("textures/shorts_ry3.bmp",4)
tex(58)=LoadTexture("textures/shorts_usa1.bmp",4)
tex(59)=LoadTexture("textures/shorts_usa2.bmp",4)
tex(60)=LoadTexture("textures/shorts_usa3.bmp",4)
tex(61)=LoadTexture("textures/shorts_wb1.bmp",4)
tex(62)=LoadTexture("textures/shorts_wb2.bmp",4)
tex(63)=LoadTexture("textures/shorts_wb3.bmp",4)
tex(64)=LoadTexture("textures/shorts_wr1.bmp",4)
tex(65)=LoadTexture("textures/shorts_wr2.bmp",4)
tex(66)=LoadTexture("textures/shorts_wr3.bmp",4)
tex(67)=LoadTexture("textures/shorts_yb1.bmp",4)
tex(68)=LoadTexture("textures/shorts_yb2.bmp",4)
tex(69)=LoadTexture("textures/shorts_yb3.bmp",4)
tex(70)=LoadTexture("textures/shorts_yr1.bmp",4)
tex(71)=LoadTexture("textures/shorts_yr2.bmp",4)
tex(72)=LoadTexture("textures/shorts_yr3.bmp",4)
tex(73)=LoadTexture("textures/shorts_lep1.bmp",4)
tex(74)=LoadTexture("textures/shorts_lep2.bmp",4)
tex(75)=LoadTexture("textures/shorts_lep3.bmp",4)
tex(76)=LoadTexture("textures/shorts_md1.bmp",4)
tex(77)=LoadTexture("textures/shorts_md2.bmp",4)
tex(78)=LoadTexture("textures/shorts_md3.bmp",4)
;extras
tex(79)=LoadTexture("textures/shirt1.bmp",4)
tex(80)=LoadTexture("textures/shirt2.bmp",4)
tex(81)=LoadTexture("gfx/blood.bmp",4)
tex(82)=LoadTexture("gfx/glow.bmp",4)
tex(83)=LoadTexture("gfx/logo.bmp",4)
tex(84)=LoadTexture("gfx/kooldog.bmp",4)
tex(85)=LoadTexture("gfx/kooldog_small.bmp",4)
tex(86)=LoadTexture("gfx/titles_small.bmp",4)
tex(87)=LoadTexture("arena/bg1.bmp",4)
tex(88)=LoadTexture("arena/bg2.bmp",4)
tex(89)=LoadTexture("arena/Buckle.bmp",4)
tex(90)=LoadTexture("arena/concrete.bmp",4)
tex(91)=LoadTexture("arena/crowd.bmp",4)
tex(92)=LoadTexture("arena/mat1.bmp",4)
tex(93)=LoadTexture("arena/mat2.bmp",4)
tex(94)=LoadTexture("arena/mat3.bmp",4)
tex(95)=LoadTexture("arena/mat4.bmp",4)
tex(96)=LoadTexture("arena/matting.bmp",4)
tex(97)=LoadTexture("arena/Metal.bmp",4)
;blood
tex(100)=LoadTexture("textures/bloodmask01.bmp",4)
tex(101)=LoadTexture("textures/bloodmask02.bmp",4)
tex(102)=LoadTexture("textures/bloodmask03.bmp",4)
tex(103)=LoadTexture("textures/bloodmask04.bmp",4)
;LOADING 4
Cls
PlaySound sImpact3 : PlaySound sFall
DrawImage gLogo4,320,240
SetFont font1
Color 155,155,155
Text 320,350,"LOADING",1,1
Text 320,365,"Please Wait...",1,1
PlaySound sCrowd3
Flip

Const hundred#=100
;blood
Global tBlood=LoadTexture("gfx/blood.bmp",4)
;Ring textures
Global tMat,tCorner1,tCorner2,tRopes,tBG,tApron
Global tStool=LoadTexture("arena/stool.bmp")
Global tRed=LoadTexture("arena/red.bmp")
Global tYellow=LoadTexture("arena/yellow.bmp")
Global tWhite=LoadTexture("arena/white.bmp")
Global tBlack=LoadTexture("arena/curtain.bmp")
Global tBlue=LoadTexture("arena/blue.bmp")
Global tMetal=LoadTexture("arena/metal.bmp")
Global tMat1=LoadTexture("arena/mat1.bmp")
Global tMat2=LoadTexture("arena/mat2.bmp")
Global tMat3=LoadTexture("arena/mat3.bmp")
Global tMat4=LoadTexture("arena/mat4.bmp")
Global tBG1=LoadTexture("arena/bg1.bmp")
Global tBG2=LoadTexture("arena/bg2.bmp")
Global tApron1=LoadTexture("arena/apron1.bmp")
Global tApron2=LoadTexture("arena/apron2.bmp")
Global tApron3=LoadTexture("arena/apron3.bmp")
Global tMaxx=LoadTexture("gfx\kooldog_small.bmp")
Global tKool=LoadTexture("gfx\kooldog.bmp")
Global tMDickie=LoadTexture("gfx\logo.bmp")
Global tStory=LoadTexture("gfx\titles.bmp")
;constants
Global game=1
Global go=0, gotim=0
Global no_tex=97, cliptex=28,clipr=255,clipg=255,clipb=255
Global no_plays=2
Global no_chars=16
Global no_particles=40
Global stage=1,no_stages=9,empty,rules,diff=1,shot
Global lLeft,lRight,lTop,lBot,lGround
Global countspeed=80
Global round,roundon,rMins,rSecs,roundlength=3
Global breaktim,breaklim=1000
Global matchstate ;0=intro,1=fighting,2=over
Global matchtim,winner,showstats=0
Global Champ=14,nChamp=0,progress=1,fight=1

;DATA
;fileout=WriteFile("data/data.dat")
;WriteInt fileout,14;champion
;WriteInt fileout,1;progress
;WriteInt fileout,16;no_chars
;CloseFile(fileout)

;read saved data
filein=ReadFile("data/data.dat")
Champ=ReadInt(filein)
progress=ReadInt(filein)
no_chars=ReadInt(filein)
CloseFile(filein)

;ARRAYS aaaaaaa
Dim particle(no_particles*2)
Dim bloodX#(6)
Dim bloodY#(6)
Dim bloodZ#(6)
Dim counttim(6)
Dim p(6);player ID
Dim pChar(6);player guy
Dim pX#(6)
Dim pY#(6)
Dim pZ#(6)
Dim pTX#(6)
Dim pTZ#(6)
Dim pOldX#(6)
Dim pOldZ#(6)
Dim pFoc(6)
Dim pEnemy(6)
Dim pReady(6)
Dim pBreaking(6)
Dim pState(6)
Dim pOldstate(6)
Dim pWalkstate(6)
Dim pStoodstate(6)
Dim pHealth(6)
Dim pHP(6)
Dim pDT(6)
Dim pDown(6)
Dim pTKO(6)
Dim pCount(6)
Dim pGlory(6)
Dim pWalkAtt(6)
Dim pBrawl(6)
;scoring
Dim pScore(6)
Dim pKDowns(6)
Dim pSpecials(6)
Dim pHooksThrown#(6)
Dim pHooksLanded#(6)
Dim pHookAv#(6)
Dim pHookPer#(6)
Dim pJabsThrown#(6)
Dim pJabsLanded#(6)
Dim pJabAv#(6)
Dim pJabPer#(6)
Dim pBodysThrown#(6)
Dim pBodysLanded#(6)
Dim pBodyAv#(6)
Dim pBodyPer#(6)
Dim pTotalAv#(6)
Dim pTotalPer#(6)
;charcter atts

Dim pStrength(6)
Dim pEndurance(6)
Dim pAgility(6)
Dim pSpeed#(6)
Dim pTheme(6)
Dim pFace(6)
Dim pFuckFace(6)
Dim pSkill(6)
Dim pBodyStyle(6)
Dim pMoveStyle(6)
Dim pAttack1Style(6)
Dim pAttack2Style(6)
Dim pTauntStyle(6)
Dim pName$(6)
Dim attName$(31)
Dim attStrength(31)
Dim attEndurance(31)
Dim attAgility(31)
Dim attTheme(31)
Dim attBodyStyle(31)
Dim attMoveStyle(31)
Dim attAttack1Style(31)
Dim attAttack2Style(31)
Dim attTauntStyle(31)
Dim pTiger(6)
Dim pTigertim(6)
Dim pSpecial(6)
;texts
Dim textBody$(4)
textBody$(1)="Normal"
textBody$(2)="Big"
textBody$(3)="Obese!"
textBody$(4)="Afro"
Dim textMove$(4)
textMove$(1)="Normal"
textMove$(2)="Monster"
textMove$(3)="Martial Arts"
textMove$(4)="Restless"
Dim textAttack1$(4)
textAttack1$(1)="Hook"
textAttack1$(2)="Uppercut"
textAttack1$(3)="Roundhouse Kick!"
textAttack1$(4)="Hammer"
Dim textAttack2$(3)
textAttack2$(1)="Punch"
textAttack2$(2)="Hack"
textAttack2$(3)="Kick!"
Dim textTaunt$(5)
textTaunt$(1)="Arms Raised"
textTaunt$(2)="Hands On Hips"
textTaunt$(3)="Emotional"
textTaunt$(4)="Wave"
textTaunt$(5)="Big Mouth"
;control
Dim pControl(6);0=CPU,1=Keys,2=Pad
pControl(1)=1
pControl(2)=0
Dim cUp(6)
Dim cDown(6)
Dim cLeft(6)
Dim cRight(6)
Dim cRHook(6)
Dim cLHook(6)
Dim cRJab(6)
Dim cLJab(6)
Dim cRBody(6)
Dim cLBody(6)
Dim cBlock(6)
;KEYS
Global keyUp
Global keyDwn
Global keyLeft
Global keyRight
Global keyLHook
Global keyRHook
Global keyLJab
Global keyRJab
Global keyLBody
Global keyRBody
Global keyBlock
;key names
Dim Key$(255)
For count=0 To 255
 Key$(count)="?" 
Next
Key$(16)="Q" : Key$(17)="W" : Key$(18)="E" : Key$(19)="R" : Key$(20)="T" : Key$(21)="Y"
Key$(22)="U" : Key$(23)="I" : Key$(24)="O" : Key$(25)="P" : Key$(26)="[" : Key$(27)="]"
Key$(29)="Left Ctrl" : Key$(30)="A" : Key$(31)="S" : Key$(32)="D" : Key$(33)="F" : Key$(34)="G"
Key$(35)="H" : Key$(36)="J" : Key$(37)="K" : Key$(38)="L" : Key$(39)=";" : Key$(40)="'"
Key$(42)="Left Shift" : Key$(43)="\" : Key$(44)="Z" : Key$(45)="X" : Key$(46)="C" : Key$(47)="V"
Key$(48)="B" : Key$(49)="N" : Key$(50)="M" : Key$(51)="," : Key$(52)="." : Key$(53)="/"
Key$(54)="Right Shift" : Key$(56)="Left Alt" : Key$(157)="Right Ctrl" : Key$(184)="Right Alt"
Key$(57)="Space" : Key$(200)="Cursor Up" : Key$(208)="Cursor Down" 
Key$(203)="Cursor Left" : Key$(205)="Cursor Right" 
;default keys
;fileout=WriteFile("data/controls.dat")
;WriteInt fileout,200
;WriteInt fileout,208
;WriteInt fileout,203
;WriteInt fileout,205
;WriteInt fileout,16
;WriteInt fileout,17
;WriteInt fileout,30
;WriteInt fileout,31
;WriteInt fileout,44
;WriteInt fileout,45
;WriteInt fileout,57
;CloseFile(fileout)
;restore keys
filein=ReadFile("data/controls.dat")
keyUp=ReadInt(filein)
keyDwn=ReadInt(filein)
keyLeft=ReadInt(filein)
keyRight=ReadInt(filein)
keyLHook=ReadInt(filein)
keyRHook=ReadInt(filein)
keyLJab=ReadInt(filein)
keyRJab=ReadInt(filein)
keyLBody=ReadInt(filein)
keyRBody=ReadInt(filein)
keyBlock=ReadInt(filein)
CloseFile(filein)
;anim times
Dim aRHooktim(6)
Dim aRHooklim(6)
Dim aLHooktim(6)
Dim aLHooklim(6)
Dim ahurt3tim(6)
Dim ahurt3lim(6)
Dim aRJabtim(6)
Dim aRJablim(6)
Dim aLJabtim(6)
Dim aLJablim(6)
Dim ahurt1tim(6)
Dim ahurt1lim(6)
Dim aRBodytim(6)
Dim aRBodylim(6)
Dim aLBodytim(6)
Dim aLBodylim(6)
Dim ahurt2tim(6)
Dim ahurt2lim(6)
Dim aFalltim(6)
Dim aFalllim(6)
Dim aGetuptim(6)
Dim aGetuplim(6);texturing
Dim limb(6,18);(player,limb)
Dim texlimb(6,18);(player,limb)
Dim rlimb(6,18)
Dim glimb(6,18)
Dim blimb(6,18)
Dim chartex(31,18);(character ID,limb texture)
Dim rchar(31,18)
Dim gchar(31,18)
Dim bchar(31,18)
Dim setPart(55)
Dim attPhoto(31)

;load characters
For loader=1 To no_chars
 filein=ReadFile("data/boxer"+ loader +".dat")
 attName$(loader)=ReadString(filein)
 attStrength(loader)=ReadInt(filein)
 attEndurance(loader)=ReadInt(filein)
 attAgility(loader)=ReadInt(filein)
 For count=0 To 18
	chartex(loader,count)=ReadInt(filein)
	rchar(loader,count)=ReadInt(filein)
	gchar(loader,count)=ReadInt(filein)
	bchar(loader,count)=ReadInt(filein)
 Next
 attBodyStyle(loader)=ReadInt(filein)
 attMoveStyle(loader)=ReadInt(filein)
 attAttack1Style(loader)=ReadInt(filein)
 attAttack2Style(loader)=ReadInt(filein)
 attTauntStyle(loader)=ReadInt(filein)
 CloseFile(filein)
Next

;BEGIN!
Titles()
;////////////////////// TITLES /////////////////////////////
Function Titles()

LoopSound sMusic_Menu
chMusic_Menu=PlaySound(sMusic_Menu) 

logox=320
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
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
    gotim=gotim+1
	If gotim>20 
	 If KeyDown(1) 
		Cls
		DrawImage gLogo,320,240
		SetFont font1
		Color 155,155,155
		Text 320,350,"LEAVING",1,1
		Text 320,365,"Please Wait...",1,1
		Flip
	    End
	 EndIf
	 If KeyDown(28) 
		go=1
		If game=3 And progress<16 Then go=0 : PlaySound sImpact4
	 EndIf
	EndIf
	;cheat
	If KeyDown(48) And KeyDown(31)
	 progress=16 : PlaySound sCrowd2
	 fileout=WriteFile("data/data.dat")
	 WriteInt fileout,Champ
	 WriteInt fileout,progress
	 WriteInt fileout,no_chars
	 CloseFile(fileout)
	 ;read saved data
	 filein=ReadFile("data/data.dat")
	 Champ=ReadInt(filein)
	 progress=ReadInt(filein)
	 no_chars=ReadInt(filein)
	 CloseFile(filein)
	EndIf
	;reset stats
	If KeyDown(29) And KeyDown(19)
	 PlaySound sBell
	 fileout=WriteFile("data/data.dat")
	 WriteInt fileout,10;champion
	 WriteInt fileout,1;progress
	 WriteInt fileout,16;roster
	 CloseFile(fileout)
	 ;read saved data
	 filein=ReadFile("data/data.dat")
	 Champ=ReadInt(filein)
	 progress=ReadInt(filein)
	 no_chars=ReadInt(filein)
	 CloseFile(filein)
	EndIf
	If KeyDown(203) Then logox=logox-10
	If KeyDown(205) Then logox=logox+10
	If KeyDown(200) And keytim=0 Then game=game-1 : keytim=6
	If KeyDown(208) And keytim=0 Then game=game+1 : keytim=6
	If game>5 Then game=1
	If game<1 Then game=5
	
UpdateWorld
Next
RenderWorld tween

;2D DISPLAY
DrawImage gAdam,320,120
DrawImage gTitles1,logox,120
DrawImage gLogo2,70,440
DrawImage gKooldog,570,440

;TEXT
SetFont font3
If game=1 Color 255,Rnd(130,235),0 Else Color 55,55,55
If progress<16
 Text 320,245,"Boxer's Story",1,1
Else
 Text 320,245,"Boxer's Victory",1,1
EndIf
SetFont font1
If game=1 Color 255,255,255 Else Color 25,25,25
If progress<16
 Text 320,260,"Play through the fights of Adam Bradbury's career...",1,1
Else
 Text 320,260,"Revisit the fights of Adam Bradbury's career...",1,1
EndIf
SetFont font3
If game=2 Color 255,Rnd(130,235),0 Else Color 55,55,55
Text 320,285,"Boxer's Fantasy",1,1
SetFont font1
If game=2 Color 255,255,255 Else Color 25,25,25
Text 320,300,"Configure the game to play any possible match...",1,1
SetFont font3
If game=3 Color 255,Rnd(130,235),0 Else Color 55,55,55
Text 320,325,"Boxer's Editor",1,1
SetFont font1
If game=3 Color 255,255,255 Else Color 25,25,25
If progress<16 
 Text 320,340,"Complete Boxer's Story to unlock this option!",1,1
Else
 Text 320,340,"Edit the existing boxers or create new ones...",1,1
EndIf
SetFont font3
If game=4 Color 255,Rnd(130,235),0 Else Color 55,55,55
Text 320,365,"Boxer's Keys",1,1
SetFont font1
If game=4 Color 255,255,255 Else Color 25,25,25
Text 320,380,"Redefine the keyboard controls...",1,1
SetFont font3
If game=5 Color 255,Rnd(130,235),0 Else Color 55,55,55
Text 320,405,"Boxer's Credits",1,1
SetFont font1
If game=5 Color 255,255,255 Else Color 25,25,25
Text 320,420,"Who did what...",1,1
SetFont font1
Color 155,155,155
Text 320,465,"UP/DOWN=Select Option, ENTER=Proceed, ESC=Quit",1,1	

Flip
;screenshot (F12)
If KeyHit(88)    
 screenshot = CreateImage(640,480)
 GrabImage screenshot,320,240
 tmp = MilliSecs()/10
 SaveImage(screenshot,"screen" + tmp + ".bmp")
EndIf

Wend
 StopChannel chMusic_Menu
 PlaySound sBell
 If game=1 
	Movie()
 EndIf 
 If game=2 
	Char()
 EndIf 
 If game=3 
	CreateOptions()
 EndIf
 If game=4 
	Redefine()
 EndIf
 If game=5 
	Credits()
 EndIf
End Function  

;////////////////////// KEYS /////////////////////////////
Function Redefine()

LoopSound sMusic_Story
chMusic_Story=PlaySound(sMusic_Story) 

;FPS
period=1000/FPS
time=MilliSecs()-period

;MAIN LOOP
go=0 : gotim=0 : foc=13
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
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	gotim=gotim+1
	If gotim>20 
	 If KeyDown(1) Then go=-1
	 If KeyDown(28) And foc=13 Then go=1
	EndIf
	If KeyDown(200) And keytim=0 Then foc=foc-1 : keytim=6
	If KeyDown(208) And keytim=0 Then foc=foc+1 : keytim=6
	If foc>13 Then foc=1
	If foc<1 Then foc=13
	If KeyDown(28) And gotim>20 And foc<12
	 DrawImage gTitles2,320,60
	 SetFont font3
     Color 255,0,0
     Text 320,200,"Press new key...",1,1
     Flip
	 If foc=1
	  keyUp=0
	  While keyUp=0 Or keyUp=28
	   For a=0 To 255
	    If KeyDown(a)=1 And a<>0 And a<>28 And a<>1 Then keyUp=a
 	   Next
      Wend
	 EndIf
	 If foc=2
	  keyDwn=0
	  While keyDwn=0 Or keyDwn=28
	   For a=0 To 255
	    If KeyDown(a)=1 And a<>0 And a<>28 And a<>1 Then keyDwn=a
 	   Next
      Wend
	 EndIf
	 If foc=3
	  keyLeft=0
	  While keyLeft=0 Or keyLeft=28
	   For a=0 To 255
	    If KeyDown(a)=1 And a<>0 And a<>28 And a<>1 Then keyLeft=a
 	   Next
      Wend
	 EndIf
	 If foc=4
	  keyRight=0
	  While keyRight=0 Or keyRight=28
	   For a=0 To 255
	    If KeyDown(a)=1 And a<>0 And a<>28 And a<>1 Then keyRight=a
 	   Next
      Wend
	 EndIf
	 If foc=5
	  keyLHook=0
	  While keyLHook=0 Or keyLHook=28
	   For a=0 To 255
	    If KeyDown(a)=1 And a<>0 And a<>28 And a<>1 Then keyLHook=a
 	   Next
      Wend
	 EndIf
	 If foc=6
	  keyRHook=0
	  While keyRHook=0 Or keyRHook=28
	   For a=0 To 255
	    If KeyDown(a)=1 And a<>0 And a<>28 And a<>1 Then keyRHook=a
	   Next
      Wend
	 EndIf
	 If foc=7
	  keyLJab=0
	  While keyLJab=0 Or keyLJab=28
	   For a=0 To 255
	    If KeyDown(a)=1 And a<>0 And a<>28 And a<>1 Then keyLJab=a
 	   Next
      Wend
	 EndIf
	 If foc=8
	  keyRJab=0
	  While keyRJab=0 Or keyRJab=28
	   For a=0 To 255
	    If KeyDown(a)=1 And a<>0 And a<>28 And a<>1 Then keyRJab=a
 	   Next
      Wend
	 EndIf
	 If foc=9
	  keyLBody=0
	  While keyLBody=0 Or keyLBody=28
	   For a=0 To 255
	    If KeyDown(a)=1 And a<>0 And a<>28 And a<>1 Then keyLBody=a
 	   Next
      Wend
	 EndIf
	 If foc=10
	  keyRBody=0
	  While keyRBody=0 Or keyRBody=28
	   For a=0 To 255
	    If KeyDown(a)=1 And a<>0 And a<>28 And a<>1 Then keyRBody=a
 	   Next
      Wend
	 EndIf
	 If foc=11
	  keyBlock=0
	  While keyBlock=0 Or keyBlock=28
	   For a=0 To 255
	    If KeyDown(a)=1 And a<>0 And a<>28 And a<>1 Then keyBlock=a
 	   Next
      Wend
	 EndIf
	EndIf
	;default
	If KeyDown(28) And gotim>20 And foc=12 And keytim=0
	 keytim=10 : PlaySound sImpact1
	 keyUp=200 : keyDwn=208 : keyLeft=203 : keyRight=205
	 keyLHook=16 : keyRHook=17 : keyLJab=30 : keyRJab=31
	 keyLBody=44 : keyRBody=45 : keyBlock=57
	EndIf

UpdateWorld
Next
RenderWorld tween

DrawImage gTitles2,320,60
;TEXT
SetFont font1
If foc=1 Then Color 255,Rnd(130,230),0 Else Color 105,105,105
Text 320,140,"Move Up: "+Key$(keyUp),1,1
If foc=2 Then Color 255,Rnd(130,230),0 Else Color 105,105,105
Text 320,160,"Move Down: "+Key$(keyDwn),1,1
If foc=3 Then Color 255,Rnd(130,230),0 Else Color 105,105,105
Text 320,180,"Move Left: "+Key$(keyLeft),1,1
If foc=4 Then Color 255,Rnd(130,230),0 Else Color 105,105,105
Text 320,200,"Move Right: "+Key$(keyRight),1,1
If foc=5 Then Color 255,Rnd(130,230),0 Else Color 105,105,105
Text 320,230,"Left Hook: "+Key$(keyLHook),1,1
If foc=6 Then Color 255,Rnd(130,230),0 Else Color 105,105,105
Text 320,250,"Right Hook: "+Key$(keyRHook),1,1
If foc=7 Then Color 255,Rnd(130,230),0 Else Color 105,105,105
Text 320,280,"Left Jab: "+Key$(keyLJab),1,1
If foc=8 Then Color 255,Rnd(130,230),0 Else Color 105,105,105
Text 320,300,"Right Jab: "+Key$(keyRJab),1,1
If foc=9 Then Color 255,Rnd(130,230),0 Else Color 105,105,105
Text 320,330,"Left Body: "+Key$(keyLBody),1,1
If foc=10 Then Color 255,Rnd(130,230),0 Else Color 105,105,105
Text 320,350,"Right Body: "+Key$(keyRBody),1,1
If foc=11 Then Color 255,Rnd(130,230),0 Else Color 105,105,105
Text 320,380,"Block: "+Key$(keyBlock),1,1
If foc=12 Then Color 255,Rnd(130,230),0 Else Color 105,105,105
Text 320,410,"DEFAULT KEYS",1,1
If foc=13 Then Color 255,Rnd(130,230),0 Else Color 105,105,105
Text 320,440,"SAVE & EXIT",1,1

;instr
SetFont font1
Color 155,155,155
Text 320,470,"UP/DOWN=Select Action, ENTER=Change Key, ESC=Cancel",1,1

Flip
If KeyHit(88)    ;screenshot (F12)
screenshot = CreateImage(640,480)
GrabImage screenshot,320,240
tmp = MilliSecs()/10
SaveImage(screenshot,"screen" + tmp + ".bmp")
EndIf

Wend
PlaySound sImpact1
StopChannel chMusic_Story
;save keys
If go=1
 fileout=WriteFile("data/controls.dat")
 WriteInt fileout,keyUp
 WriteInt fileout,keyDwn
 WriteInt fileout,keyLeft
 WriteInt fileout,keyRight
 WriteInt fileout,keyLHook
 WriteInt fileout,keyRHook
 WriteInt fileout,keyLJab
 WriteInt fileout,keyRJab
 WriteInt fileout,keyLBody
 WriteInt fileout,keyRBody
 WriteInt fileout,keyBlock
 CloseFile(fileout)
EndIf
;restore keys
filein=ReadFile("data/controls.dat")
keyUp=ReadInt(filein)
keyDwn=ReadInt(filein)
keyLeft=ReadInt(filein)
keyRight=ReadInt(filein)
keyLHook=ReadInt(filein)
keyRHook=ReadInt(filein)
keyLJab=ReadInt(filein)
keyRJab=ReadInt(filein)
keyLBody=ReadInt(filein)
keyRBody=ReadInt(filein)
keyBlock=ReadInt(filein)
CloseFile(filein)
Titles()
End Function

;////////////////////// CREDITS /////////////////////////////
Function Credits()

LoopSound sMusic_Story
chMusic_Story=PlaySound(sMusic_Story) 
PlaySound sCrowd2

;FPS
period=1000/FPS
time=MilliSecs()-period

;MAIN LOOP
logox=320
go=0 : gotim=0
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
	
	gotim=gotim+1
	If gotim>20 
	 If KeyDown(1) Then go=-1
	 If KeyDown(28) Then go=1
	EndIf
	If KeyDown(203) Then logox=logox-10
	If KeyDown(205) Then logox=logox+10	

UpdateWorld
Next
RenderWorld tween

DrawImage gMat,320,120
DrawImage gTitles1,logox,120
DrawImage gLogo2,70,440
DrawImage gKooldog,570,440
;TEXT
SetFont font1
Color 255,205,0
Text 320,250,"GAME DESIGN",1,1
Color 205,205,205
Text 320,265,"Mat Dickie",1,1
Color 255,175,0
Text 320,285,"PROGRAMMING",1,1
Color 205,205,205
Text 320,300,"Mat Dickie",1,1
Color 255,145,0
Text 320,320,"2D & 3D GRAPHICS",1,1
Color 205,205,205
Text 320,335,"Mat Dickie",1,1
Color 255,115,0
Text 320,355,"MUSIC",1,1
Color 205,205,205
Text 320,370,"Andrew Wilson",1,1
Color 255,85,0
Text 320,390,"PUBLISHING",1,1
Color 205,205,205
Text 320,405,"Idigicon Ltd.",1,1

;instr
SetFont font1
Color 155,155,155
Text 320,470,"ENTER/ESC=Main Menu...",1,1

Flip
If KeyHit(88)    ;screenshot (F12)
screenshot = CreateImage(640,480)
GrabImage screenshot,320,240
tmp = MilliSecs()/10
SaveImage(screenshot,"screen" + tmp + ".bmp")
EndIf

Wend
PlaySound sImpact1
StopChannel chMusic_Story
Titles()
End Function

;////////////////////// MOVIES /////////////////////////////
Function Movie()

LoopSound sMusic_Story
chMusic_Story=PlaySound(sMusic_Story)
;LOADING
Cls
DrawImage gLogo,320,240
SetFont font1
Color 155,155,155
Text 320,350,"LOADING",1,1
Text 320,365,"Please Wait...",1,1
Flip
stage=Rnd(1,no_stages)
;arena images
gArena(1)=LoadImage("gfx\arena1.bmp")	
gArena(2)=LoadImage("gfx\arena2.bmp")	
gArena(3)=LoadImage("gfx\arena3.bmp")	
gArena(4)=LoadImage("gfx\arena4.bmp")	
gArena(5)=LoadImage("gfx\arena5.bmp")
gArena(6)=LoadImage("gfx\arena6.bmp")	
gArena(7)=LoadImage("gfx\arena7.bmp")	
gArena(8)=LoadImage("gfx\arena8.bmp")	
gArena(9)=LoadImage("gfx\arena9.bmp")
gArena(10)=LoadImage("gfx\arena10.bmp")
For aron=1 To 10
MaskImage gArena(aron),255,0,255
Next
;load characters
For loader=1 To no_chars
 filein=ReadFile("data/boxer"+ loader +".dat")
 attName$(loader)=ReadString(filein)
 attStrength(loader)=ReadInt(filein)
 attEndurance(loader)=ReadInt(filein)
 attAgility(loader)=ReadInt(filein)
 For count=0 To 18
	chartex(loader,count)=ReadInt(filein)
	rchar(loader,count)=ReadInt(filein)
	gchar(loader,count)=ReadInt(filein)
	bchar(loader,count)=ReadInt(filein)
 Next
 attBodyStyle(loader)=ReadInt(filein)
 attMoveStyle(loader)=ReadInt(filein)
 attAttack1Style(loader)=ReadInt(filein)
 attAttack2Style(loader)=ReadInt(filein)
 attTauntStyle(loader)=ReadInt(filein)
 CloseFile(filein)
Next 

;read saved progress
filein=ReadFile("data/data.dat")
Champ=ReadInt(filein)
progress=ReadInt(filein)
no_chars=ReadInt(filein)
CloseFile(filein)

If progress>15 Then PlaySound sCrowd2

;FPS
period=1000/FPS
time=MilliSecs()-period

;MAIN LOOP
If pControl(1)=0 Then pControl(1)=1
pControl(2)=0
go=0 : gotim=0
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
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	gotim=gotim+1
	If gotim>20 
	 If KeyDown(1) Then go=-1
	 If KeyDown(28) Then go=1
	EndIf
	;controls
	If KeyDown(59) Then pControl(1)=1
	If KeyDown(60) Then pControl(1)=2
	
	;CONFIGURING
	If progress>15
	 If KeyDown(200) And keytim=0 Then fight=fight-1 : keytim=6
	 If KeyDown(208) And keytim=0 Then fight=fight+1 : keytim=6
	Else
	 fight=progress
	EndIf
	If fight>15 Then fight=1
	If fight<1 Then fight=15
	

UpdateWorld
Next
RenderWorld tween

;Text
SetFont font1
If pControl(1)=1 Then Color 255,135,0 Else Color 55,55,55
Text 10,10,"F1: Keyboard"
If pControl(1)=2 Then Color 255,135,0 Else Color 55,55,55
Text 10,25,"F2: Gamepad"
;Text 600,465,progress
If progress>15
 Color 255,Rnd(130,230),255
 Text 320,450,"CONGRATULATIONS!",1,1
 Color 255,255,255
 Text 320,465,"You've completed the story!",1,1
EndIf
;fight stories
;ONE
If fight=>1 And fight=<3  
	DrawImage gGlow,129,140
	SetFont font3
	Color 255,255,255
	Text 320,30,"Chapter I",1,1
	SetFont font1
	;1st fight
	If fight=1 Then Color 255,Rnd(130,230),0 Else Color 55,55,55
	Text 100,215,"Adam Bradbury vs Hugh McIntyre"
	If fight=1 Then Color 255,255,255 Else Color 40,40,40
	Text 100,235,"Aspiring boxer, Adam Bradbury, works out in the ring with his trainer."
	Text 100,250,"Has he got what it takes to impress the old veteran?"
	If fight=1 Then Color 255,0,0 Else Color 55,0,0
	Text 100,265,"You don't have to win this match to progress..."
	;2nd fight
	If fight=2 Then Color 255,Rnd(130,230),0 Else Color 55,55,55
	Text 100,285,"Adam Bradbury vs Trent Nixon"
	If fight=2 Then Color 255,255,255 Else Color 40,40,40
	Text 100,305,"Hugh puts Adam in the ring against another amateur at his gym."
	Text 100,320,"Do his skills hold up against a fellow hungry young boxer?"
	If fight=2 Then Color 255,0,0 Else Color 55,0,0
	Text 100,335,"You don't have to win this match to progress..."
	;3rd fight
	If fight=3 Then Color 255,Rnd(130,230),0 Else Color 55,55,55
	Text 100,355,"Adam Bradbury vs Quincy Jackson"
	If fight=3 Then Color 255,255,255 Else Color 40,40,40
	Text 100,375,"Established pro and No.1 contender, Quincy Jackson, likes what he sees and"
	Text 100,390,"kindly steps into the ring to give the new guy a pro workout. Crowds gather"
	Text 100,405,"to see Quincy in action, so Adam needs to use this opportunity to shine..."
	If fight=3 Then Color 0,255,0 Else Color 0,55,0
	Text 100,420,"You must win this match to progress!"
EndIf
;TWO
If fight=>4 And fight=<6  
	DrawImage gGlow,224,140
	SetFont font3
	Color 255,255,255
	Text 320,30,"Chapter II",1,1
	SetFont font1
	;1st fight
	If fight=4 Then Color 255,Rnd(130,230),0 Else Color 55,55,55
	Text 100,215,"Adam Bradbury vs Quincy Jackson"
	If fight=4 Then Color 255,255,255 Else Color 40,40,40
	Text 100,235,"As preparation for his big title fight, Quincy arranges a rematch with Adam."
	Text 100,250,"It's for real this time - Adam's first professional bout!"
	If fight=4 Then Color 255,0,0 Else Color 55,0,0
	Text 100,265,"You don't have to win this match to progress..."
	;2nd fight
	If fight=5 Then Color 255,Rnd(130,230),0 Else Color 55,55,55
	Text 100,285,"Quincy Jackson vs Beaumont Sanders"
	If fight=5 Then Color 255,255,255 Else Color 40,40,40
	Text 100,305,"Quincy's big night arrives: a shot against reigning champ, Beaumont Sanders."
	Text 100,320,"If he wins he'll be the first championship boxer to come out of Hugh's gym!"
	If fight=5 Then Color 0,255,0 Else Color 0,55,0
	Text 100,335,"You must win this match to progress!"
	;3rd fight
	If fight=6 Then Color 255,Rnd(130,230),0 Else Color 55,55,55
	Text 100,355,"Adam Bradbury vs Baby Bull"
	If fight=6 Then Color 255,255,255 Else Color 40,40,40
	Text 100,375,"High on success, Quincy pulls some strings to get his boy Adam into a"
	Text 100,390,"contendership match. If Adam wins, Quincy will give him a title shot!"
	If fight=6 Then Color 0,255,0 Else Color 0,55,0
	Text 100,405,"You must win this match to progress!"
EndIf
;THREE
If fight=>7 And fight=<9 
	DrawImage gGlow,319,140
	SetFont font3
	Color 255,255,255
	Text 320,30,"Chapter III",1,1
	SetFont font1
	If fight=7 Then Color 255,Rnd(130,230),0 Else Color 55,55,55
	Text 100,215,"Trent Nixon vs Quincy Jackson"
	If fight=7 Then Color 255,255,255 Else Color 40,40,40
	Text 100,235,"Fearing for his championship, Quincy goes back on his word and gives"
	Text 100,250,"the lucrative title shot to a far inferior boxer - Adam's colleague!"
	If fight=7 Then Color 255,0,0 Else Color 55,0,0
	Text 100,265,"You don't have to win this match to progress..."
	If fight=8 Then Color 255,Rnd(130,230),0 Else Color 55,55,55
	Text 100,285,"Adam Bradbury vs Quincy Jackson"
	If fight=8 Then Color 255,255,255 Else Color 40,40,40
	Text 100,305,"Quincy visits Hugh's gym to flaunt his beloved championship. Enraged at"
	Text 100,320,"his cowardice, Adam confronts Quincy in an unsanctioned streetfight!"
	If fight=8 Then Color 255,0,0 Else Color 55,0,0
	Text 100,335,"You don't have to win this match to progress..."
	If fight=9 Then Color 255,Rnd(130,230),0 Else Color 55,55,55
	Text 100,355,"Hugh McIntyre vs Quincy Jackson"
	If fight=9 Then Color 255,255,255 Else Color 40,40,40
	Text 100,375,"Quincy taunts Adam by placing his title shot in the hands of their frail"
	Text 100,390,"trainer. If old Hugh can beat the champ, Adam will finally get his shot!"
	Text 100,405,"For the sake of Adam's career, Hugh accepts Quincy's sick challenge..."
	If fight=9 Then Color 0,255,0 Else Color 0,55,0
	Text 100,420,"You must win this match to progress!"
EndIf
;FOUR
If fight=>10 And fight=<12  
	DrawImage gGlow,414,140
	SetFont font3
	Color 255,255,255
	Text 320,30,"Chapter IV",1,1
	SetFont font1
	;1st fight
	If fight=10 Then Color 255,Rnd(130,230),0 Else Color 55,55,55
	Text 100,215,"Adam Bradbury vs Kanu"
	If fight=10 Then Color 255,255,255 Else Color 40,40,40
	Text 100,235,"Concerned at his inexperience, Adam arranges another pro fight before"
	Text 100,250,"his big title match. But is this monster more than he bargained for?"
	If fight=10 Then Color 0,255,0 Else Color 0,55,0
	Text 100,265,"You must win this match to progress!"
	;2nd fight
	If fight=11 Then Color 255,Rnd(130,230),0 Else Color 55,55,55
	Text 100,285,"Adam Bradbury vs Kanu"
	If fight=11 Then Color 255,255,255 Else Color 40,40,40
	Text 100,305,"Kanu insists that he only lost because he is a 'real' fighter and challenges"
	Text 100,320,"Adam to a wild street fight. Although he should be training for the biggest"
	Text 100,335,"match of his life, Adam's foolish pride will not let him back down..."
	If fight=11 Then Color 0,255,0 Else Color 0,55,0
	Text 100,350,"You must win this match to progress!"
	;3rd fight
	If fight=12 Then Color 255,Rnd(130,230),0 Else Color 55,55,55
	Text 100,370,"Adam Bradbury vs Quincy Jackson"
	If fight=12 Then Color 255,255,255 Else Color 40,40,40
	Text 100,390,"Hurting from his vicious battle with Kanu, Adam has almost certainly ruined"
	Text 100,405,"his chances of winning the gold - but Quincy insists that it's now or never..."
	If fight=12 Then Color 255,0,0 Else Color 55,0,0
	Text 100,420,"You don't have to win this match to progress..."
EndIf
;FIVE
If fight=>13 And fight=<15  
	DrawImage gGlow,509,140
	SetFont font3
	Color 255,255,255
	Text 320,30,"Chapter V",1,1
	SetFont font1
	;1st fight
	If fight=13 Then Color 255,Rnd(130,230),0 Else Color 55,55,55
	Text 100,215,"Adam Bradbury vs Lynx"
	If fight=13 Then Color 255,255,255 Else Color 40,40,40
	Text 100,235,"Having blown his golden opportunity to win the title, Adam must earn a"
	Text 100,250,"second chance the hard way - by winning an official contendership match."
	If fight=13 Then Color 0,255,0 Else Color 0,55,0
	Text 100,265,"You must win this match to progress!"
	;2nd fight
	If fight=14 Then Color 255,Rnd(130,230),0 Else Color 55,55,55
	Text 100,285,"Adam Bradbury vs Trent Nixon"
	If fight=14 Then Color 255,255,255 Else Color 40,40,40
	Text 100,305,"As the big rematch looms, Adam again decides to step into the ring for a practice"
	Text 100,320,"bout - only this time he's playing it safe with an old friend from Hugh's gym."
	If fight=14 Then Color 255,0,0 Else Color 55,0,0
	Text 100,335,"You don't have to win this match to progress..."
	;3rd fight
	If fight=15 Then Color 255,Rnd(130,230),0 Else Color 55,55,55
	Text 100,355,"Adam Bradbury vs Quincy Jackson"
	If fight=15 Then Color 255,255,255 Else Color 40,40,40
	Text 100,375,"Adam finally gets to face the dispicable champion on equal terms. Enraged that"
	Text 100,390,"Adam's injuries tainted the last title defence, Quincy vows to prove his critics"
	Text 100,405,"wrong with a performance that will knock the challenger out of his life for good..." 
	If fight=15 Then Color 150,0,150 Else Color 25,0,25
	Text 100,420,"You must win this match to complete!"
EndIf
DrawImage gMovies,320,140

;get match settings
If game=1
	;c1
	If fight=1 Then stage=1 : pChar(1)=1 : pChar(2)=8 : Champ=10 : diff=0 : rules=0
	If fight=2 Then stage=1 : pChar(1)=1 : pChar(2)=11 : Champ=10 : diff=0 : rules=0
	If fight=3 Then stage=2 : pChar(1)=1 : pChar(2)=4 : Champ=10 : diff=1 : rules=0
	;c2
	If fight=4 Then stage=5 : pChar(1)=1 : pChar(2)=4 : Champ=10 : diff=2 : rules=0
	If fight=5 Then stage=3 : pChar(1)=4 : pChar(2)=10 : Champ=10 : diff=1 : rules=0
	If fight=6 Then stage=4 : pChar(1)=1 : pChar(2)=12 : Champ=10 : diff=1 : rules=0
	;c3
	If fight=7 Then stage=3 : pChar(1)=11 : pChar(2)=4 : Champ=4 : diff=2 : rules=0
	If fight=8 Then stage=10 : pChar(1)=1 : pChar(2)=4 : Champ=10 : diff=1 : rules=1
	If fight=9 Then stage=6 : pChar(1)=8 : pChar(2)=4 : Champ=10 : diff=1 : rules=0
	;c4
	If fight=10 Then stage=7 : pChar(1)=1 : pChar(2)=6 : Champ=4 : diff=1 : rules=0
	If fight=11 Then stage=9 : pChar(1)=1 : pChar(2)=6 : Champ=4 : diff=2 : rules=1
	If fight=12 Then stage=6 : pChar(1)=1 : pChar(2)=4 : Champ=4 : diff=2 : rules=0
	;c5
	If fight=13 Then stage=3 : pChar(1)=1 : pChar(2)=13 : Champ=4 : diff=2 : rules=0
	If fight=14 Then stage=1 : pChar(1)=1 : pChar(2)=11 : Champ=4 : diff=1 : rules=0
	If fight=15 Then stage=5 : pChar(1)=1 : pChar(2)=4 : Champ=4 : diff=2 : rules=0
EndIf
;get stats
For count=1 To 2
	pName$(count)=attName$(pChar(count))
	pStrength(count)=attStrength(pChar(count))
	pEndurance(count)=attEndurance(pChar(count))
	pAgility(count)=attAgility(pChar(count))
	pBodyStyle(count)=attBodyStyle(pChar(count))
	pMoveStyle(count)=attMoveStyle(pChar(count))
	pAttack1Style(count)=attAttack1Style(pChar(count))
	pAttack2Style(count)=attAttack2Style(pChar(count))
	pTauntStyle(count)=attTauntStyle(pChar(count))
Next

Flip
If KeyHit(88)    ;screenshot (F12)
screenshot = CreateImage(640,480)
GrabImage screenshot,320,240
tmp = MilliSecs()/10
SaveImage(screenshot,"screen" + tmp + ".bmp")
EndIf

Wend
PlaySound sImpact1
StopChannel chMusic_Story
If go=1
 If stage=1 Or stage=10 Then sCrowd=sQuiet Else sCrowd=sCrowd1
 LoopSound sCrowd
 chCrowd=PlaySound(sCrowd)
 Main()
Else
 For aron=1 To 10
  FreeImage gArena(aron)
 Next
 Titles()
EndIf
End Function  

;////////////////////// CREATE OPTIONS /////////////////////////////
Function CreateOptions()

LoopSound sMusic_Fantasy
chMusic_Fantasy=PlaySound(sMusic_Fantasy) 
;load characters
For loader=1 To no_chars
 filein=ReadFile("data/boxer"+ loader +".dat")
 attName$(loader)=ReadString(filein)
 attStrength(loader)=ReadInt(filein)
 attEndurance(loader)=ReadInt(filein)
 attAgility(loader)=ReadInt(filein)
 For count=0 To 18
	chartex(loader,count)=ReadInt(filein)
	rchar(loader,count)=ReadInt(filein)
	gchar(loader,count)=ReadInt(filein)
	bchar(loader,count)=ReadInt(filein)
 Next
 attBodyStyle(loader)=ReadInt(filein)
 attMoveStyle(loader)=ReadInt(filein)
 attAttack1Style(loader)=ReadInt(filein)
 attAttack2Style(loader)=ReadInt(filein)
 attTauntStyle(loader)=ReadInt(filein)
 CloseFile(filein)
Next

;FPS
period=1000/FPS
time=MilliSecs()-period

;MAIN LOOP
saver=0
go=0 : gotim=0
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
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	gotim=gotim+1
	If gotim>20 
	 If KeyDown(1) Then go=-1
	 If KeyDown(28) Then go=1
	EndIf
	
	;CONFIGURING
	If KeyDown(203) And keytim=0 Then saver=saver-1 : keytim=6
	If KeyDown(205) And keytim=0 Then saver=saver+1 : keytim=6
	If saver<1 Then saver=no_chars+1
	If saver>no_chars+1 Then saver=1
	

UpdateWorld
Next
RenderWorld tween

DrawImage gTitles1,320,150
;Text
SetFont font2
If saver=<no_chars
 Color 255,Rnd(150,200),0
 Text 320,300,"Edit",1,1
 Color 255,255,255
 Text 320,340,attName$(saver),1,1
EndIf
If saver=no_chars+1
 Color 255,Rnd(150,200),0
 Text 320,300,"Create",1,1
 Color 255,255,255
 Text 320,340,"New Boxer",1,1
 SetFont font1
 slots=30-no_chars
 If slots=0 Then Color 155,0,0 Else Color 0,155,0 
 Text 320,370,slots+" spaces remaining...",1,1
EndIf
;instr
SetFont font1
Color 155,155,155
Text 320,465,"LEFT/RIGHT=Select Option, ENTER=Proceed, ESC=Exit...",1,1

Flip
If KeyHit(88)    ;screenshot (F12)
screenshot = CreateImage(640,480)
GrabImage screenshot,320,240
tmp = MilliSecs()/10
SaveImage(screenshot,"screen" + tmp + ".bmp")
EndIf

Wend
PlaySound sImpact1
If go=1 And saver=<30
 Create()
Else
 StopChannel chMusic_Fantasy
 Titles()
EndIf
End Function  

;////////////////////// CREATE /////////////////////////////
Function Create()
;LOADING
Cls
DrawImage gLogo,320,240
SetFont font1
Color 155,155,155
Text 320,350,"LOADING",1,1
Text 320,365,"Please Wait...",1,1
Flip
;ENTITIES
wpivot=CreatePivot()
cam=CreateCamera()
CameraViewport cam,0,0,640,480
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
texlimb(1,1)=18
texlimb(1,2)=0
texlimb(1,3)=28
texlimb(1,4)=24
texlimb(1,5)=28
texlimb(1,6)=28
texlimb(1,7)=28
texlimb(1,8)=41
texlimb(1,9)=41
texlimb(1,10)=30
texlimb(1,11)=30
texlimb(1,12)=28
texlimb(1,13)=28
texlimb(1,14)=28
texlimb(1,15)=28
texlimb(1,16)=28
texlimb(1,17)=28
texlimb(1,18)=28
;colours
For count=0 To 18
 rlimb(1,count)=255
 glimb(1,count)=255
 blimb(1,count)=255
Next
attName$(saver)="New Boxer" 
attStrength(saver)=3
attEndurance(saver)=3
attAgility(saver)=3
attBodyStyle(saver)=1
attMoveStyle(saver)=1
attAttack1Style(saver)=1
attAttack2Style(saver)=1
attTauntStyle(saver)=1
EndIf

;PLAYER
If attBodyStyle(saver)=1 Then p(1)=LoadAnimMesh("model/body01.3ds");0
If attBodyStyle(saver)=2 Then p(1)=LoadAnimMesh("model/body02.3ds");0
If attBodyStyle(saver)=3 Then p(1)=LoadAnimMesh("model/body03.3ds");0
If attBodyStyle(saver)=4 Then p(1)=LoadAnimMesh("model/body04.3ds");0
;stance
If attMoveStyle(saver)=1 Then LoadAnimSeq p(1),"model/stance01.3ds";1
If attMoveStyle(saver)=2 Then LoadAnimSeq p(1),"model/stance02.3ds";1
If attMoveStyle(saver)=3 Then LoadAnimSeq p(1),"model/stance03.3ds";1
If attMoveStyle(saver)=4 Then LoadAnimSeq p(1),"model/stance04.3ds";1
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
PositionEntity pic,-16,22,0

;FPS
period=1000/FPS
time=MilliSecs()-period

;MAIN LOOP
no_bodies=4 : no_moves=4
no_attack1=4 : no_attack2=3 : no_taunts=5
listx=50 : listy=100
go=0 : gotim=0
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
	 If KeyDown(28) And foc=28 Then go=1
	EndIf
	
	If KeyDown(28) And keytim=0 And foc=27
	 keytim=10
	 SetFont font3
	 Color 255,155,0
     Text 320,240,"Reconstructing "+attName$(saver),1,1
     Flip
	 FreeEntity p(1)
	 If attBodyStyle(saver)=1 Then p(1)=LoadAnimMesh("model/body01.3ds");0
	 If attBodyStyle(saver)=2 Then p(1)=LoadAnimMesh("model/body02.3ds");0
	 If attBodyStyle(saver)=3 Then p(1)=LoadAnimMesh("model/body03.3ds");0
	 If attBodyStyle(saver)=4 Then p(1)=LoadAnimMesh("model/body04.3ds");0
	 If attMoveStyle(saver)=1 Then LoadAnimSeq p(1),"model/stance01.3ds";1
	 If attMoveStyle(saver)=2 Then LoadAnimSeq p(1),"model/stance02.3ds";1
	 If attMoveStyle(saver)=3 Then LoadAnimSeq p(1),"model/stance03.3ds";1
	 If attMoveStyle(saver)=4 Then LoadAnimSeq p(1),"model/stance04.3ds";1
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
	
	;CONFIGURING
	;limb select
	If KeyDown(200) And keytim=0 Then foc=foc-1 : keytim=6
	If KeyDown(208) And keytim=0 Then foc=foc+1 : keytim=6
	If foc<0 Then foc=28
	If foc>28 Then foc=0 
	;randomize
	If KeyDown(57)
		If foc=>0 And foc=<18 Then texlimb(1,foc)=Rnd(0,no_tex)
		If foc=19 Then attStrength(saver)=Rnd(1,5)
		If foc=20 Then attEndurance(saver)=Rnd(1,5)
		If foc=21 Then attAgility(saver)=Rnd(1,5)
		If foc=22 Then attBodyStyle(saver)=Rnd(1,no_bodies)
		If foc=23 Then attMoveStyle(saver)=Rnd(1,no_moves)
		If foc=24 Then attAttack1Style(saver)=Rnd(1,no_attack1)
		If foc=25 Then attAttack2Style(saver)=Rnd(1,no_attack2)
		If foc=26 Then attTauntStyle(saver)=Rnd(1,no_taunts)
	EndIf
	;texture
	If foc=>0 And foc=<18
	 If KeyDown(203) And keytim=0 Then texlimb(1,foc)=texlimb(1,foc)-1 : keytim=6
	 If KeyDown(205) And keytim=0 Then texlimb(1,foc)=texlimb(1,foc)+1 : keytim=6
	 If texlimb(1,foc)<0 Then texlimb(1,foc)=no_tex
	 If texlimb(1,foc)>no_tex Then texlimb(1,foc)=0
	 ;colours
	 If KeyDown(16) And keytim=0 Then rlimb(1,foc)=rlimb(1,foc)+10 : keytim=2
	 If KeyDown(30) And keytim=0 Then rlimb(1,foc)=rlimb(1,foc)-10 : keytim=2
	 If KeyDown(44) And keytim=0 Then rlimb(1,foc)=255 : keytim=2
	 If KeyDown(17) And keytim=0 Then glimb(1,foc)=glimb(1,foc)+10 : keytim=2
	 If KeyDown(31) And keytim=0 Then glimb(1,foc)=glimb(1,foc)-10 : keytim=2
	 If KeyDown(45) And keytim=0 Then glimb(1,foc)=255 : keytim=2
	 If KeyDown(18) And keytim=0 Then blimb(1,foc)=blimb(1,foc)+10 : keytim=2
	 If KeyDown(32) And keytim=0 Then blimb(1,foc)=blimb(1,foc)-10 : keytim=2
	 If KeyDown(46) And keytim=0 Then blimb(1,foc)=255 : keytim=2
     If rlimb(1,foc)<0 Then rlimb(1,foc)=0
	 If rlimb(1,foc)>255 Then rlimb(1,foc)=255
	 If glimb(1,foc)<0 Then glimb(1,foc)=0
	 If glimb(1,foc)>255 Then glimb(1,foc)=255
	 If blimb(1,foc)<0 Then blimb(1,foc)=0
	 If blimb(1,foc)>255 Then blimb(1,foc)=255
	EndIf
	;stats
	If foc=19
	 If KeyDown(203) And keytim=0 Then attStrength(saver)=attStrength(saver)-1 : keytim=6
	 If KeyDown(205) And keytim=0 Then attStrength(saver)=attStrength(saver)+1 : keytim=6
	EndIf
	If foc=20
	 If KeyDown(203) And keytim=0 Then attEndurance(saver)=attEndurance(saver)-1 : keytim=6
	 If KeyDown(205) And keytim=0 Then attEndurance(saver)=attEndurance(saver)+1 : keytim=6
	EndIf
	If foc=21
	 If KeyDown(203) And keytim=0 Then attAgility(saver)=attAgility(saver)-1 : keytim=6
	 If KeyDown(205) And keytim=0 Then attAgility(saver)=attAgility(saver)+1 : keytim=6
	EndIf
	If foc=22
	 If KeyDown(203) And keytim=0 Then attBodyStyle(saver)=attBodyStyle(saver)-1 : keytim=6
	 If KeyDown(205) And keytim=0 Then attBodyStyle(saver)=attBodyStyle(saver)+1 : keytim=6
	EndIf
	If foc=23
	 If KeyDown(203) And keytim=0 Then attMoveStyle(saver)=attMoveStyle(saver)-1 : keytim=6
	 If KeyDown(205) And keytim=0 Then attMoveStyle(saver)=attMoveStyle(saver)+1 : keytim=6
	EndIf
	If foc=24
	 If KeyDown(203) And keytim=0 Then attAttack1Style(saver)=attAttack1Style(saver)-1 : keytim=6
	 If KeyDown(205) And keytim=0 Then attAttack1Style(saver)=attAttack1Style(saver)+1 : keytim=6
	EndIf
	If foc=25
	 If KeyDown(203) And keytim=0 Then attAttack2Style(saver)=attAttack2Style(saver)-1 : keytim=6
	 If KeyDown(205) And keytim=0 Then attAttack2Style(saver)=attAttack2Style(saver)+1 : keytim=6
	EndIf
	If foc=26
	 If KeyDown(203) And keytim=0 Then attTauntStyle(saver)=attTauntStyle(saver)-1 : keytim=6
	 If KeyDown(205) And keytim=0 Then attTauntStyle(saver)=attTauntStyle(saver)+1 : keytim=6
	EndIf
	If attStrength(saver)<1 Then attStrength(saver)=1
	If attStrength(saver)>5 Then attStrength(saver)=5
	If attEndurance(saver)<1 Then attEndurance(saver)=1
	If attEndurance(saver)>5 Then attEndurance(saver)=5
	If attAgility(saver)<1 Then attAgility(saver)=1
	If attAgility(saver)>5 Then attAgility(saver)=5
	If attBodyStyle(saver)<1 Then attBodyStyle(saver)=no_bodies
	If attBodyStyle(saver)>no_bodies Then attBodyStyle(saver)=1
	If attMoveStyle(saver)<1 Then attMoveStyle(saver)=no_moves
	If attMoveStyle(saver)>no_moves Then attMoveStyle(saver)=1
	If attAttack1Style(saver)<1 Then attAttack1Style(saver)=no_attack1
	If attAttack1Style(saver)>no_attack1 Then attAttack1Style(saver)=1
	If attAttack2Style(saver)<1 Then attAttack2Style(saver)=no_attack2
	If attAttack2Style(saver)>no_attack2 Then attAttack2Style(saver)=1
	If attTauntStyle(saver)<1 Then attTauntStyle(saver)=no_taunts
	If attTauntStyle(saver)>no_taunts Then attTauntStyle(saver)=1
	;clipboard
	If foc=>0 And foc=<18
	 If KeyDown(54)
		PlaySound sImpact1
		cliptex=texlimb(1,foc)
		clipr=rlimb(1,foc)
		clipg=glimb(1,foc)
		clipb=blimb(1,foc)
	 EndIf
	 If KeyDown(157)
		PlaySound sImpact3
		texlimb(1,foc)=cliptex
		rlimb(1,foc)=clipr
		glimb(1,foc)=clipg
		blimb(1,foc)=clipb
	 EndIf
	EndIf
	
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
	If KeyDown(36) Then lX=lX-1
	If KeyDown(38) Then lX=lX+1
	If KeyDown(23) Then lZ=lZ+1
	If KeyDown(37) Then lZ=lZ-1
	If KeyDown(21) Then lY=lY+1
	If KeyDown(35) Then lY=lY-1
	PositionEntity light,lX,lY,lZ
	PointEntity light,p(1)
	PointEntity cam,p(1)
	PositionEntity cam,camx#,camy#,camz#
	RotateEntity cam,camxa#,camya#,camza#

UpdateWorld
Next
RenderWorld tween

;input name
	;inputter=0
	If KeyDown(49) And keytim=0
		keytim=10
		Color Rnd(150,255),0,0
		attName$(saver)=Input$("Enter the name of this boxer: ")
		Write "New Name: "+attName$(saver)+"!"
	EndIf

DrawImage gColour,495,267
;Text
SetFont font1
If foc=>0 And foc=<18
 Color 255,0,0
 Text 445,260,rlimb(1,foc)
 Color 0,255,0
 Text 485,260,glimb(1,foc)
 Color 0,0,255
 Text 525,260,blimb(1,foc)
Else
 Color 255,0,0
 Text 445,260,"???"
 Color 0,255,0
 Text 485,260,"???"
 Color 0,0,255
 Text 525,260,"???"
EndIf
SetFont font2
Color 255,155,0
Text 320,40,attName$(saver),1,1
SetFont font1
If foc=0 Then Color 255,Rnd(150,200),0 Else Color 255,255,255
Text listx,listy,"Face: "+texlimb(1,0)
If foc=1 Then Color 255,Rnd(150,200),0 Else Color 255,255,255
Text listx,listy+15,"Short Hair: "+texlimb(1,1)
If foc=2 Then Color 255,Rnd(150,200),0 Else Color 255,255,255
Text listx,listy+30,"Long Hair: "+texlimb(1,2)
If foc=3 Then Color 255,Rnd(150,200),0 Else Color 255,255,255
Text listx,listy+45,"Neck: "+texlimb(1,3)
If foc=4 Then Color 255,Rnd(150,200),0 Else Color 255,255,255
Text listx,listy+60,"Body: "+texlimb(1,4)
If foc=5 Then Color 255,Rnd(150,200),0 Else Color 255,255,255
Text listx,listy+75,"Back: "+texlimb(1,5)
If foc=6 Then Color 255,Rnd(150,200),0 Else Color 255,255,255
Text listx,listy+90,"Right Bicep: "+texlimb(1,6)
If foc=7 Then Color 255,Rnd(150,200),0 Else Color 255,255,255
Text listx,listy+105,"Left Bicep: "+texlimb(1,7)
If foc=8 Then Color 255,Rnd(150,200),0 Else Color 255,255,255
Text listx,listy+120,"Right Arm: "+texlimb(1,8)
If foc=9 Then Color 255,Rnd(150,200),0 Else Color 255,255,255
Text listx,listy+135,"Left Arm: "+texlimb(1,9)
If foc=10 Then Color 255,Rnd(150,200),0 Else Color 255,255,255
Text listx,listy+150,"Right Hand: "+texlimb(1,10)
If foc=11 Then Color 255,Rnd(150,200),0 Else Color 255,255,255
Text listx,listy+165,"Left Hand: "+texlimb(1,11)
If foc=12 Then Color 255,Rnd(150,200),0 Else Color 255,255,255
Text listx,listy+180,"Hips: "+texlimb(1,12)
If foc=13 Then Color 255,Rnd(150,200),0 Else Color 255,255,255
Text listx,listy+195,"Right Thigh: "+texlimb(1,13)
If foc=14 Then Color 255,Rnd(150,200),0 Else Color 255,255,255
Text listx,listy+210,"Left Thigh: "+texlimb(1,14)
If foc=15 Then Color 255,Rnd(150,200),0 Else Color 255,255,255
Text listx,listy+225,"Right Leg: "+texlimb(1,15)
If foc=16 Then Color 255,Rnd(150,200),0 Else Color 255,255,255
Text listx,listy+240,"Left Leg: "+texlimb(1,16)
If foc=17 Then Color 255,Rnd(150,200),0 Else Color 255,255,255
Text listx,listy+255,"Right Foot: "+texlimb(1,17)
If foc=18 Then Color 255,Rnd(150,200),0 Else Color 255,255,255
Text listx,listy+270,"Left Foot: "+texlimb(1,18)
;stats
If foc=19 Then Color 255,Rnd(150,200),0 Else Color 255,255,255
Text 445,300,"Strength: "+attStrength(saver)
If foc=20 Then Color 255,Rnd(150,200),0 Else Color 255,255,255
Text 445,310,"Endurance: "+attEndurance(saver)
If foc=21 Then Color 255,Rnd(150,200),0 Else Color 255,255,255
Text 445,320,"Agility: "+attAgility(saver)
If foc=22 Then Color 255,Rnd(150,200),0 Else Color 255,255,255
Text 445,340,"Model: "+textBody$(attBodyStyle(saver))
If foc=23 Then Color 255,Rnd(150,200),0 Else Color 255,255,255
Text 445,350,"Movement: "+textMove$(attMoveStyle(saver))
If foc=24 Then Color 255,Rnd(150,200),0 Else Color 255,255,255
Text 445,360,"Big Attack: "+textAttack1$(attAttack1Style(saver))
If foc=25 Then Color 255,Rnd(150,200),0 Else Color 255,255,255
Text 445,370,"Body Attack: "+textAttack2$(attAttack2Style(saver))
If foc=26 Then Color 255,Rnd(150,200),0 Else Color 255,255,255
Text 445,380,"Pose: "+textTaunt$(attTauntStyle(saver))
If foc=27 Then Color 255,Rnd(150,200),0 Else Color 255,255,255
Text 445,400,"UPDATE MODEL"
If foc=28 Then Color 255,Rnd(150,200),0 Else Color 255,255,255
Text 445,420,"SAVE"
;inst
Color 155,0,0
Text 320,450,"CURSORS=Change Values, SPACE=Randomize, Rt SHIFT=Copy, Rt CTRL=Paste,",1,1
Text 320,465,"MOUSE=Rotate Model, N=Change Name, ENTER=Proceed, ESC=Quit",1,1

Flip
If KeyHit(88)    ;screenshot (F12)
screenshot = CreateImage(640,480)
GrabImage screenshot,320,240
tmp = MilliSecs()/10
SaveImage(screenshot,"screen" + tmp + ".bmp")
EndIf

Wend
FreeEntity p(1)
FreeEntity light
FreeEntity cam
FreeEntity pic
StopChannel chMusic_Fantasy
;proceed to SAVE
If go=1
 SetFont font3
 Color 255,155,0
 Text 320,340,"Saving "+attName$(saver),1,1
 Flip
 ;take photo
 photo = CreateImage(180,180)
 If attMoveStyle(saver)=1 Then GrabImage photo,320,190
 If attMoveStyle(saver)=2 Then GrabImage photo,320,185
 If attMoveStyle(saver)=3 Then GrabImage photo,310,190
 If attMoveStyle(saver)=4 Then GrabImage photo,320,190
 SaveImage(photo,"data/photo" + saver + ".bmp")
 attPhoto(saver)=LoadImage("data/photo"+saver+".bmp")
 ;save data
 PlaySound sCrowd2
 fileout=WriteFile("data/boxer"+ saver +".dat")
 WriteString fileout,attName$(saver)
 WriteInt fileout,attStrength(saver)
 WriteInt fileout,attEndurance(saver)
 WriteInt fileout,attAgility(saver)
 For count=0 To 18
	WriteInt fileout,texlimb(1,count)
	WriteInt fileout,rlimb(1,count)
	WriteInt fileout,glimb(1,count)
	WriteInt fileout,blimb(1,count)
 Next
 WriteInt fileout,attBodyStyle(saver)
 WriteInt fileout,attMoveStyle(saver)
 WriteInt fileout,attAttack1Style(saver)
 WriteInt fileout,attAttack2Style(saver)
 WriteInt fileout,attTauntStyle(saver)
 CloseFile(fileout)
 ;increment roster
 If saver=no_chars+1
 	no_chars=no_chars+1
	fileout=WriteFile("data/data.dat")
	WriteInt fileout,Champ
	WriteInt fileout,progress
	WriteInt fileout,no_chars
	CloseFile(fileout)
 EndIf
 CreateOptions()
Else
 CreateOptions()
EndIf
End Function 


;////////////////////// CHARACTER /////////////////////////////
Function Char()
LoopSound sMusic_Fantasy
chMusic_Fantasy=PlaySound(sMusic_Fantasy) 
;LOADING
Cls
DrawImage gLogo,320,240
SetFont font1
Color 155,155,155
Text 320,350,"LOADING",1,1
Text 320,365,"Please Wait...",1,1
Flip
;load characters
For loader=1 To no_chars
 filein=ReadFile("data/boxer"+ loader +".dat")
 attName$(loader)=ReadString(filein)
 attStrength(loader)=ReadInt(filein)
 attEndurance(loader)=ReadInt(filein)
 attAgility(loader)=ReadInt(filein)
 For count=0 To 18
	chartex(loader,count)=ReadInt(filein)
	rchar(loader,count)=ReadInt(filein)
	gchar(loader,count)=ReadInt(filein)
	bchar(loader,count)=ReadInt(filein)
 Next
 attBodyStyle(loader)=ReadInt(filein)
 attMoveStyle(loader)=ReadInt(filein)
 attAttack1Style(loader)=ReadInt(filein)
 attAttack2Style(loader)=ReadInt(filein)
 attTauntStyle(loader)=ReadInt(filein)
 CloseFile(filein)
 ;get photos
 attPhoto(loader)=LoadImage("data/photo"+loader+".bmp")
Next

;read saved champ
filein=ReadFile("data/data.dat")
Champ=ReadInt(filein)
progress=ReadInt(filein)
no_chars=ReadInt(filein)
CloseFile(filein)

pChar(1)=Champ
pChar(2)=Rnd(1,no_chars)

;FPS
period=1000/FPS
time=MilliSecs()-period
foc=1

;stats
stat1x#=85
stat1y#=370
stat2x#=425
stat2y#=370

;MAIN LOOP
go=0 : gotim=0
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
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	gotim=gotim+1
	If gotim>20 
	 If KeyDown(1) Then go=-1
	 If KeyDown(28) Then go=1
	EndIf
	
	;CONFIGURING
	;scroll characters
	;If KeyDown(200) Then testy#=testy#-1
	;If KeyDown(208) Then testy#=testy#+1
	;If KeyDown(203) Then testx#=testx#-1
	;If KeyDown(205) Then testx#=testx#+1
	If KeyDown(200) And keytim=0 Then pChar(foc)=pChar(foc)+1 : keytim=6
	If KeyDown(208) And keytim=0 Then pChar(foc)=pChar(foc)-1 : keytim=6
	If KeyDown(203) Then foc=1
	If KeyDown(205) Then foc=2
	If KeyDown(57) Then pChar(foc)=Rnd(1,no_chars)
	If pChar(foc)>no_chars Then pChar(foc)=1
	If pChar(foc)<1 Then pChar(foc)=no_chars
	
	;get stats
	For count=1 To 2
		pName$(count)=attName$(pChar(count))
		pStrength(count)=attStrength(pChar(count))
		pEndurance(count)=attEndurance(pChar(count))
		pAgility(count)=attAgility(pChar(count))
		pBodyStyle(count)=attBodyStyle(pChar(count))
		pMoveStyle(count)=attMoveStyle(pChar(count))
		pAttack1Style(count)=attAttack1Style(pChar(count))
		pAttack2Style(count)=attAttack2Style(pChar(count))
		pTauntStyle(count)=attTauntStyle(pChar(count))
	Next 

UpdateWorld
Next
RenderWorld tween

DrawImage gTitles2,320,60
DrawImage attPhoto(pChar(1)),150,220
DrawImage attPhoto(pChar(2)),490,220
DrawImage gVs,315,240
;Text
SetFont font3
If foc=1 Then Color 255,Rnd(130,205),0 Else Color 55,55,55
Text 150,115,pName$(1),1,1
DrawImage gStats,stat1x#,stat1y#
DrawImage gStar(pStrength(1)),stat1x#+73,stat1y#-34
DrawImage gStar(pEndurance(1)),stat1x#+73,stat1y#
DrawImage gStar(pAgility(1)),stat1x#+73,stat1y#+34
If foc=2 Then Color 255,Rnd(130,205),0 Else Color 55,55,55
Text 490,115,pName$(2),1,1
DrawImage gStats,stat2x#,stat2y#
DrawImage gStar(pStrength(2)),stat2x#+73,stat2y#-34
DrawImage gStar(pEndurance(2)),stat2x#+73,stat2y#
DrawImage gStar(pAgility(2)),stat2x#+73,stat2y#+34
;Title
If pChar(1)=Champ Then DrawImage gBelt,145,280
If pChar(2)=Champ Then DrawImage gBelt,490,280
;instr
SetFont font1
Color 155,155,155
Text 320,465,"LEFT/RIGHT=Change Player, UP/DOWN=Change Character, ENTER=Proceed, ESC=Quit",1,1

Flip
If KeyHit(88)    ;screenshot (F12)
screenshot = CreateImage(640,480)
GrabImage screenshot,320,240
tmp = MilliSecs()/10
SaveImage(screenshot,"screen" + tmp + ".bmp")
EndIf

Wend
PlaySound sImpact2
For loader=1 To no_chars
 FreeImage attPhoto(loader)
Next
If go=1
 Arena()
Else
 StopChannel chMusic_Fantasy
 Titles()
EndIf
End Function

;////////////////////// ARENA /////////////////////////////
Function Arena()
;LOADING
Cls
DrawImage gLogo,320,240
SetFont font1
Color 155,155,155
Text 320,350,"LOADING",1,1
Text 320,365,"Please Wait...",1,1
Flip
stage=Rnd(1,no_stages)
;arena images
gArena(1)=LoadImage("gfx\arena1.bmp")	
gArena(2)=LoadImage("gfx\arena2.bmp")	
gArena(3)=LoadImage("gfx\arena3.bmp")	
gArena(4)=LoadImage("gfx\arena4.bmp")	
gArena(5)=LoadImage("gfx\arena5.bmp")
gArena(6)=LoadImage("gfx\arena6.bmp")	
gArena(7)=LoadImage("gfx\arena7.bmp")	
gArena(8)=LoadImage("gfx\arena8.bmp")	
gArena(9)=LoadImage("gfx\arena9.bmp")
gArena(10)=LoadImage("gfx\arena10.bmp")
For aron=1 To 10
MaskImage gArena(aron),255,0,255
Next 

;FPS
period=1000/FPS
time=MilliSecs()-period

;MAIN LOOP
go=0 : gotim=0 : foc=0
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
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	gotim=gotim+1
	If gotim>20 
	 If KeyDown(1) Then go=-1
	 If KeyDown(28) Then go=1
	EndIf
	
	;CONFIGURING
	If KeyDown(200) And keytim=0 Then foc=foc-1 : keytim=6
	If KeyDown(208) And keytim=0 Then foc=foc+1 : keytim=6
	If foc<0 Then foc=4
	If foc>4 Then foc=0
	If foc=0
	 If KeyDown(203) And keytim=0 Then rules=rules-1 : keytim=6
	 If KeyDown(205) And keytim=0 Then rules=rules+1 : keytim=6
	EndIf
	If foc=1
	 If KeyDown(203) And keytim=0 Then stage=stage-1 : keytim=6
	 If KeyDown(205) And keytim=0 Then stage=stage+1 : keytim=6
	EndIf
	If foc=2
	 If KeyDown(203) And keytim=0 Then pControl(1)=pControl(1)-1 : keytim=6
	 If KeyDown(205) And keytim=0 Then pControl(1)=pControl(1)+1 : keytim=6
	EndIf
	If foc=3
	 If KeyDown(203) And keytim=0 Then pControl(2)=pControl(2)-1 : keytim=6
	 If KeyDown(205) And keytim=0 Then pControl(2)=pControl(2)+1 : keytim=6
	EndIf
	If foc=4
	 If KeyDown(203) And keytim=0 Then diff=diff-1 : keytim=6
	 If KeyDown(205) And keytim=0 Then diff=diff+1 : keytim=6
	EndIf
	;checks
	If rules>2 Then rules=0
	If rules<0 Then rules=2
	If rules=0 Or rules=2 Then no_stages=8
	If rules=1 Then no_stages=10
	If stage>no_stages Then stage=1
	If stage<1 Then stage=no_stages
	If diff>2 Then diff=0
	If diff<0 Then diff=2
	If pControl(1)<0 Then pControl(1)=2
	If pControl(1)>2 Then pControl(1)=0
	If pControl(2)<0 Then pControl(2)=2
	If pControl(2)>2 Then pControl(2)=0	

UpdateWorld
Next
RenderWorld tween

DrawImage gTitles2,320,60
;TEXT OPTIONS
SetFont font1
;rules
If foc=0 Then Color 255,Rnd(150,200),0 Else Color 105,105,105
Text 320,115,"Rules",1,1
If foc=0 Then Color 255,255,255 Else Color 55,55,55
If rules=0 Then Text 320,130,"Normal (Rounds & TKOs)",1,1
If rules=1 Then Text 320,130,"Hardcore (No Rounds & No TKOs)",1,1
If rules=2 Then Text 320,130,"Technical (5 Rounds & Scoring)",1,1
;arena
If foc=1 Then Color 255,Rnd(150,200),0 Else Color 105,105,105
Text 320,150,"Arena "+stage,1,1
DrawImage gArena(stage),320,245
;p1 controls
If foc=2 Then Color 255,Rnd(150,200),0 Else Color 105,105,105
Text 320,350,"P1 Control",1,1
If foc=2 Then Color 255,255,255 Else Color 55,55,55
If pControl(1)=0 Then Text 320,365,"CPU",1,1
If pControl(1)=1 Then Text 320,365,"Keyboard",1,1
If pControl(1)=2 Then Text 320,365,"Gamepad",1,1
;p2 controls
If foc=3 Then Color 255,Rnd(150,200),0 Else Color 105,105,105
Text 320,385,"P2 Control",1,1
If foc=3 Then Color 255,255,255 Else Color 55,55,55
If pControl(2)=0 Then Text 320,400,"CPU",1,1
If pControl(2)=1 Then Text 320,400,"Keyboard",1,1
If pControl(2)=2 Then Text 320,400,"Gamepad",1,1
;difficulty
If foc=4 Then Color 255,Rnd(150,200),0 Else Color 105,105,105
Text 320,420,"CPU Level",1,1
If foc=4 Then Color 255,255,255 Else Color 55,55,55
If diff=0 Then Text 320,435,"Easy",1,1
If diff=1 Then Text 320,435,"Normal",1,1
If diff=2 Then Text 320,435,"Hard",1,1
;instr
SetFont font1
Color 155,155,155
Text 320,470,"CURSORS=Change Options, ENTER=Proceed, ESC=Quit",1,1

Flip
If KeyHit(88)    ;screenshot (F12)
screenshot = CreateImage(640,480)
GrabImage screenshot,320,240
tmp = MilliSecs()/10
SaveImage(screenshot,"screen" + tmp + ".bmp")
EndIf

Wend
PlaySound sImpact1
StopChannel chMusic_Fantasy
If go=1
 If stage=1 Or stage=10 Then sCrowd=sQuiet Else sCrowd=sCrowd1
 LoopSound sCrowd
 chCrowd=PlaySound(sCrowd)
 Main()
Else
 For aron=1 To 10
  FreeImage gArena(aron)
 Next
 Titles()
EndIf
End Function  

;//////////////////////////////MAIN GAME /////////////////////////////
Function Main()
;LOADING
Cls
SetFont font2
Color 255,255,255
Text 320,130,pName$(1),1,1
Text 320,350,pName$(2),1,1
SetFont font1
Color 155,155,155
Text 320,450,"LOADING",1,1
Text 320,465,"Please Wait...",1,1
DrawImage gArena(stage),320,240
DrawImage gVs,320,240
If pChar(1)=Champ Then DrawImage gBelt,320,80
If pChar(2)=Champ Then DrawImage gBelt,320,400
Flip
For aron=1 To 10
 FreeImage gArena(aron)
Next

;CAMERA ccccccccccccccccccccc
wpivot=CreatePivot()
camfoc=CreatePivot()
cam=CreateCamera()
CameraViewport cam,0,0,640,480
PositionEntity cam,0,60,-60
camx#=-114 : camy#=111 : camz#=-62
camxa#=27 : camya#=321 : camz#=0
camtype=5
camspeed#=0.1

AmbientLight 100,100,100
light=CreateLight(1)

;PLAYER ONE
;body
If pBodyStyle(1)=1 Then p(1)=LoadAnimMesh("model/body01.3ds");0
If pBodyStyle(1)=2 Then p(1)=LoadAnimMesh("model/body02.3ds");0
If pBodyStyle(1)=3 Then p(1)=LoadAnimMesh("model/body03.3ds");0
If pBodyStyle(1)=4 Then p(1)=LoadAnimMesh("model/body04.3ds");0
;stance
If pMoveStyle(1)=1 Then LoadAnimSeq p(1),"model/stance01.3ds";1
If pMoveStyle(1)=2 Then LoadAnimSeq p(1),"model/stance02.3ds";1
If pMoveStyle(1)=3 Then LoadAnimSeq p(1),"model/stance03.3ds";1
If pMoveStyle(1)=4 Then LoadAnimSeq p(1),"model/stance04.3ds";1
LoadAnimSeq p(1),"model/jab_right01.3ds";2
LoadAnimSeq p(1),"model/jab_left01.3ds";3
LoadAnimSeq p(1),"model/hurt_jab01.3ds";4
;attack 2
If pAttack2Style(1)=1
 LoadAnimSeq p(1),"model/body_right01.3ds";5
 LoadAnimSeq p(1),"model/body_left01.3ds";6
EndIf
If pAttack2Style(1)=2
 LoadAnimSeq p(1),"model/body_right02.3ds";5
 LoadAnimSeq p(1),"model/body_left02.3ds";6
EndIf
If pAttack2Style(1)=3
 LoadAnimSeq p(1),"model/body_right03.3ds";5
 LoadAnimSeq p(1),"model/body_left03.3ds";6
EndIf
LoadAnimSeq p(1),"model/hurt_body01.3ds";7
;attack 1
If pAttack1Style(1)=1
 LoadAnimSeq p(1),"model/hook_right01.3ds";8
 LoadAnimSeq p(1),"model/hook_left01.3ds";9
EndIf
If pAttack1Style(1)=2
 LoadAnimSeq p(1),"model/hook_right02.3ds";8
 LoadAnimSeq p(1),"model/hook_left02.3ds";9
EndIf
If pAttack1Style(1)=3
 LoadAnimSeq p(1),"model/hook_right03.3ds";8
 LoadAnimSeq p(1),"model/hook_left03.3ds";9
EndIf
If pAttack1Style(1)=4
 LoadAnimSeq p(1),"model/hook_right04.3ds";8
 LoadAnimSeq p(1),"model/hook_left04.3ds";9
EndIf
LoadAnimSeq p(1),"model/hurt_hook01.3ds";10
LoadAnimSeq p(1),"model/fall01.3ds";11
LoadAnimSeq p(1),"model/dead01.3ds";12
LoadAnimSeq p(1),"model/getup01.3ds";13
LoadAnimSeq p(1),"model/block01.3ds";14
LoadAnimSeq p(1),"model/sat01.3ds";15
LoadAnimSeq p(1),"model/advance_hurt01.3ds";16
;celebrate
If pTauntStyle(1)=1 Then LoadAnimSeq p(1),"model/celebrate01.3ds";17
If pTauntStyle(1)=2 Then LoadAnimSeq p(1),"model/celebrate02.3ds";17
If pTauntStyle(1)=3 Then LoadAnimSeq p(1),"model/celebrate03.3ds";17
If pTauntStyle(1)=4 Then LoadAnimSeq p(1),"model/celebrate04.3ds";17
If pTauntStyle(1)=5 Then LoadAnimSeq p(1),"model/celebrate05.3ds";17
LoadAnimSeq p(1),"model/stance_hurt01.3ds";18
;advance
If pMoveStyle(1)=1 Then LoadAnimSeq p(1),"model/advance01.3ds";19
If pMoveStyle(1)=2 Then LoadAnimSeq p(1),"model/advance02.3ds";19
If pMoveStyle(1)=3 Then LoadAnimSeq p(1),"model/advance03.3ds";19
If pMoveStyle(1)=4 Then LoadAnimSeq p(1),"model/advance04.3ds";19
LoadAnimSeq p(1),"model/crawl01.3ds";20
ScaleEntity p(1),.4,.4,.4
Animate p(1),1,0.1,1,1
;atts
pX#(1)=-25 : pY#(1)=23 : pZ#(1)=95
pOldX#(1)=-25 : pOldZ#(1)=95
pHealth(1)=1500+(100*pEndurance(1))
pHP(1)=((pEndurance(1)*20)+(pHealth(1)/4))
pSpeed#(1)=0.2*pAgility(1)
pTiger(1)=0
pTKO(1)=0 : pCount(1)=0 : pDown(1)=0
;movie mode handicaps
If game=1
	If fight=7 Then pHealth(1)=900
	If fight=12 Then pHealth(1)=250
EndIf
;anim
aRHooktim(1)=22
aRHooklim(1)=22
aLHooktim(1)=22
aLHooklim(1)=22
ahurt3tim(1)=13
ahurt3lim(1)=13
aRJabtim(1)=11
aRJablim(1)=11
aLJabtim(1)=11
aLJablim(1)=11
ahurt1tim(1)=10
ahurt1lim(1)=10
aRBodytim(1)=15
aRBodylim(1)=15
aLBodytim(1)=15
aLBodylim(1)=15
ahurt2tim(1)=10
ahurt2lim(1)=10
aFalltim(1)=30
aFalllim(1)=30
aGetuptim(1)=50
aGetuplim(1)=50
;states
pReady(1)=1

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

For limber=0 To 18
	EntityTexture limb(1,limber),tex(chartex(pChar(1),limber)),0,1
	EntityColor limb(1,limber),rchar(pChar(1),limber),gchar(pChar(1),limber),bchar(pChar(1),limber)
	If chartex(pChar(1),limber)=0 Then EntityAlpha limb(1,limber),0 Else EntityAlpha limb(1,limber),1
Next 

;PLAYER TWO
;body
If pBodyStyle(2)=1 Then p(2)=LoadAnimMesh("model/body01.3ds");0
If pBodyStyle(2)=2 Then p(2)=LoadAnimMesh("model/body02.3ds");0
If pBodyStyle(2)=3 Then p(2)=LoadAnimMesh("model/body03.3ds");0
If pBodyStyle(2)=4 Then p(2)=LoadAnimMesh("model/body04.3ds");0
;stance
If pMoveStyle(2)=1 Then LoadAnimSeq p(2),"model/stance01.3ds";1
If pMoveStyle(2)=2 Then LoadAnimSeq p(2),"model/stance02.3ds";1
If pMoveStyle(2)=3 Then LoadAnimSeq p(2),"model/stance03.3ds";1
If pMoveStyle(2)=4 Then LoadAnimSeq p(2),"model/stance04.3ds";1
LoadAnimSeq p(2),"model/jab_right01.3ds";2
LoadAnimSeq p(2),"model/jab_left01.3ds";3
LoadAnimSeq p(2),"model/hurt_jab01.3ds";4
;attack 2
If pAttack2Style(2)=1
 LoadAnimSeq p(2),"model/body_right01.3ds";5
 LoadAnimSeq p(2),"model/body_left01.3ds";6
EndIf
If pAttack2Style(2)=2
 LoadAnimSeq p(2),"model/body_right02.3ds";5
 LoadAnimSeq p(2),"model/body_left02.3ds";6
EndIf
If pAttack2Style(2)=3
 LoadAnimSeq p(2),"model/body_right03.3ds";5
 LoadAnimSeq p(2),"model/body_left03.3ds";6
EndIf
LoadAnimSeq p(2),"model/hurt_body01.3ds";7
;attack 1
If pAttack1Style(2)=1
 LoadAnimSeq p(2),"model/hook_right01.3ds";8
 LoadAnimSeq p(2),"model/hook_left01.3ds";9
EndIf
If pAttack1Style(2)=2
 LoadAnimSeq p(2),"model/hook_right02.3ds";8
 LoadAnimSeq p(2),"model/hook_left02.3ds";9
EndIf
If pAttack1Style(2)=3
 LoadAnimSeq p(2),"model/hook_right03.3ds";8
 LoadAnimSeq p(2),"model/hook_left03.3ds";9
EndIf
If pAttack1Style(2)=4
 LoadAnimSeq p(2),"model/hook_right04.3ds";8
 LoadAnimSeq p(2),"model/hook_left04.3ds";9
EndIf
LoadAnimSeq p(2),"model/hurt_hook01.3ds";10
LoadAnimSeq p(2),"model/fall01.3ds";11
LoadAnimSeq p(2),"model/dead01.3ds";12
LoadAnimSeq p(2),"model/getup01.3ds";13
LoadAnimSeq p(2),"model/block01.3ds";14
LoadAnimSeq p(2),"model/sat01.3ds";15
LoadAnimSeq p(2),"model/advance_hurt01.3ds";16
;celebrate
If pTauntStyle(2)=1 Then LoadAnimSeq p(2),"model/celebrate01.3ds";17
If pTauntStyle(2)=2 Then LoadAnimSeq p(2),"model/celebrate02.3ds";17
If pTauntStyle(2)=3 Then LoadAnimSeq p(2),"model/celebrate03.3ds";17
If pTauntStyle(2)=4 Then LoadAnimSeq p(2),"model/celebrate04.3ds";17
If pTauntStyle(2)=5 Then LoadAnimSeq p(2),"model/celebrate05.3ds";17
LoadAnimSeq p(2),"model/stance_hurt01.3ds";18
;advance
If pMoveStyle(2)=1 Then LoadAnimSeq p(2),"model/advance01.3ds";19
If pMoveStyle(2)=2 Then LoadAnimSeq p(2),"model/advance02.3ds";19
If pMoveStyle(2)=3 Then LoadAnimSeq p(2),"model/advance03.3ds";19
If pMoveStyle(2)=4 Then LoadAnimSeq p(2),"model/advance04.3ds";19
LoadAnimSeq p(2),"model/crawl01.3ds";20
ScaleEntity p(2),.4,.4,.4
Animate p(2),1,0.1,1,1
;atts
pX#(2)=30 : pY#(2)=23 : pZ#(2)=42
pOldX#(2)=30 : pOldZ#(2)=42
pHealth(2)=1500+(100*pEndurance(2))
pHP(2)=((pEndurance(2)*20)+(pHealth(2)/4))
pSpeed#(2)=0.2*pAgility(2)
pTiger(2)=0
pTKO(2)=0 : pCount(2)=0 : pDown(2)=0
pTZ#(1)=Rnd(lBot,lTop) : pTX#(1)=Rnd(lLeft,lRight)
pTZ#(2)=Rnd(lBot,lTop) : pTX#(2)=Rnd(lLeft,lRight)
pWalkAtt(1)=1 : pWalkAtt(2)=2
;anim
aRHooktim(2)=22
aRHooklim(2)=22
aLHooktim(2)=22
aLHooklim(2)=22
ahurt3tim(2)=13
ahurt3lim(2)=13
aRJabtim(2)=11
aRJablim(2)=11
aLJabtim(2)=11
aLJablim(2)=11
ahurt1tim(2)=10
ahurt1lim(2)=10
aRBodytim(2)=15
aRBodylim(2)=15
aLBodytim(2)=15
aLBodylim(2)=15
ahurt2tim(2)=10
ahurt2lim(2)=10
aFalltim(2)=30
aFalllim(2)=30
aGetuptim(2)=50
aGetuplim(2)=50
;states
pReady(2)=1

;LIMB ID ARRAY
limb(2,0)=FindChild(p(2),"Head")
limb(2,1)=FindChild(p(2),"Hair")
limb(2,2)=FindChild(p(2),"LongHair")
limb(2,3)=FindChild(p(2),"Neck")
limb(2,4)=FindChild(p(2),"Body")
limb(2,5)=FindChild(p(2),"Back")
limb(2,6)=FindChild(p(2),"R_Bicep")
limb(2,7)=FindChild(p(2),"L_Bicep")
limb(2,8)=FindChild(p(2),"R_Arm")
limb(2,9)=FindChild(p(2),"L_Arm")
limb(2,10)=FindChild(p(2),"R_Hand")
limb(2,11)=FindChild(p(2),"L_Hand")
limb(2,12)=FindChild(p(2),"Hips")
limb(2,13)=FindChild(p(2),"R_Thigh")
limb(2,14)=FindChild(p(2),"L_Thigh")
limb(2,15)=FindChild(p(2),"R_Leg")
limb(2,16)=FindChild(p(2),"L_Leg")
limb(2,17)=FindChild(p(2),"R_Foot")
limb(2,18)=FindChild(p(2),"L_Foot")

For limber=0 To 18
	EntityTexture limb(2,limber),tex(chartex(pChar(2),limber)),0,1
	EntityColor limb(2,limber),rchar(pChar(2),limber),gchar(pChar(2),limber),bchar(pChar(2),limber)
	If chartex(pChar(2),limber)=0 Then EntityAlpha limb(2,limber),0 Else EntityAlpha limb(2,limber),1
Next 

;video faces
p1tex=LoadTexture("data/photo"+pChar(1)+".bmp")
p2tex=LoadTexture("data/photo"+pChar(2)+".bmp")
arenatex=LoadTexture("gfx\arena"+stage+".bmp")

;difficulty
If diff=0 Then pSkill(1)=30 : pSkill(2)=30
If diff=1 Then pSkill(1)=20 : pSkill(2)=20
If diff=2 Then pSkill(1)=10 : pSkill(2)=10

;SET
set=LoadAnimMesh("arena/arena.3ds")
setPart(1)=FindChild(set,"Apron")
setPart(2)=FindChild(set,"Canvas")
setPart(3)=FindChild(set,"Screen")
setPart(4)=FindChild(set,"Corner1")
setPart(5)=FindChild(set,"Corner2")
setPart(6)=FindChild(set,"Corner3")
setPart(7)=FindChild(set,"Corner4")
setPart(8)=FindChild(set,"Pad1")
setPart(9)=FindChild(set,"Pad2")
setPart(10)=FindChild(set,"Pad3")
setPart(11)=FindChild(set,"Pad4")
setPart(12)=FindChild(set,"Ropes1")
setPart(13)=FindChild(set,"Ropes2")
setPart(14)=FindChild(set,"Ropes3")
setPart(15)=FindChild(set,"Ropes4")
setPart(16)=FindChild(set,"Tie1a")
setPart(17)=FindChild(set,"Tie1b")
setPart(18)=FindChild(set,"Tie1c")
setPart(19)=FindChild(set,"Tie1d")
setPart(20)=FindChild(set,"Tie2a")
setPart(21)=FindChild(set,"Tie2b")
setPart(22)=FindChild(set,"Tie2c")
setPart(23)=FindChild(set,"Tie2d")
setPart(24)=FindChild(set,"Tie3a")
setPart(25)=FindChild(set,"Tie3b")
setPart(26)=FindChild(set,"Tie3c")
setPart(27)=FindChild(set,"Tie3d")
setPart(28)=FindChild(set,"Tie4a")
setPart(29)=FindChild(set,"Tie4b")
setPart(30)=FindChild(set,"Tie4c")
setPart(31)=FindChild(set,"Tie4d")
setPart(32)=FindChild(set,"Stool1")
setPart(33)=FindChild(set,"Stool2")
setPart(34)=FindChild(set,"BG1")
setPart(35)=FindChild(set,"BG2")
setPart(36)=FindChild(set,"BG3")
setPart(37)=FindChild(set,"BG4")
setPart(38)=FindChild(set,"BG5")
setPart(39)=FindChild(set,"Matting")
setPart(40)=FindChild(set,"Blocker")
setPart(41)=FindChild(set,"Ground")
setPart(42)=FindChild(set,"Barrier")
setPart(43)=FindChild(set,"Curtain")
setPart(44)=FindChild(set,"Frame")
setPart(45)=FindChild(set,"CrowdLeft")
setPart(46)=FindChild(set,"CrowdRight")
setPart(47)=FindChild(set,"CrowdN1")
setPart(48)=FindChild(set,"CrowdS1")
setPart(49)=FindChild(set,"CrowdE1")
setPart(50)=FindChild(set,"CrowdW1")
setPart(51)=FindChild(set,"CrowdN2")
setPart(52)=FindChild(set,"CrowdS2")
setPart(53)=FindChild(set,"CrowdE2")
setPart(54)=FindChild(set,"CrowdW2")
PositionEntity set,0,0,0
ScaleEntity set,1,1,1

	;get arena colours
	;empty ring
	If stage=1
	 tMat=tMat1 : tCorner1=tRed : tCorner2=tBlue : tRopes=tWhite : tBG=tMetal
	 lLeft=-33 : lRight=35 : lTop=101 : lBot=37 : lGround=23
	 empty=1 : tApron=tApron1
	 HideEntity setPart(40) : HideEntity setPart(42)
	 HideEntity setPart(39)
	 ;remove video
	 HideEntity setPart(3) : HideEntity setPart(43)
	 HideEntity setPart(44)
	EndIf
	;quiet ring
	If stage=2
	 tMat=tMat1 : tCorner1=tRed : tCorner2=tBlue : tRopes=tWhite : tBG=tMetal
	 lLeft=-33 : lRight=35 : lTop=101 : lBot=37 : lGround=23
	 empty=0 : tApron=tApron1
	 HideEntity setPart(40) : HideEntity setPart(39) 
	 ;remove video
	 HideEntity setPart(3) : HideEntity setPart(43)
	 HideEntity setPart(44)
	 ;remove big crowd
	 HideEntity setPart(51) : HideEntity setPart(52)
	 HideEntity setPart(53) : HideEntity setPart(54)
	EndIf
	If stage=3
	 tMat=tMat2 : tCorner1=tRed : tCorner2=tBlue : tRopes=tYellow : tBG=tBG2
	 lLeft=-33 : lRight=35 : lTop=101 : lBot=37 : lGround=23
	 empty=0 : tApron=tApron3
	 HideEntity setPart(40)
	EndIf
	If stage=4
	 tMat=tMat3 : tCorner1=tRed : tCorner2=tYellow : tRopes=tBlue : tBG=tBG1
	 lLeft=-33 : lRight=35 : lTop=101 : lBot=37 : lGround=23
	 empty=0 : tApron=tApron2
	 HideEntity setPart(40)
	 EntityTexture setPart(42),tMetal
	EndIf
	If stage=5
	 tMat=tMat4 : tCorner1=tYellow : tCorner2=tWhite : tRopes=tRed : tBG=tBG1
	 lLeft=-33 : lRight=35 : lTop=101 : lBot=37 : lGround=23
	 empty=0 : tApron=tApron2
	 HideEntity setPart(40)
	EndIf 
	If stage=6
	 tMat=tMat3 : tCorner1=tRed : tCorner2=tBlue : tRopes=tWhite : tBG=tBG1
	 lLeft=-33 : lRight=35 : lTop=101 : lBot=37 : lGround=23
	 empty=0 : tApron=tApron3
	 HideEntity setPart(40)
	EndIf 
	If stage=7
	 tMat=tMat2 : tCorner1=tBlue : tCorner2=tWhite : tRopes=tRed : tBG=tBG2
	 lLeft=-33 : lRight=35 : lTop=101 : lBot=37 : lGround=23
	 empty=0 : tApron=tApron2
	 HideEntity setPart(40)
	 HideEntity setPart(51) : HideEntity setPart(52)
	 HideEntity setPart(53) : HideEntity setPart(54)
	EndIf 
	If stage=8
	 tMat=tMat4 : tCorner1=tRed : tCorner2=tBlue : tRopes=tWhite : tBG=tBG1
	 lLeft=-33 : lRight=35 : lTop=101 : lBot=37 : lGround=23
	 empty=0 : tApron=tApron3
	 HideEntity setPart(40)
	 HideEntity setPart(51) : HideEntity setPart(52)
	 HideEntity setPart(53) : HideEntity setPart(54)
	EndIf
	;hardcore
	If stage=9
	 tMat=tMat3 : tCorner1=tRed : tCorner2=tYellow : tRopes=tBlue : tBG=tBG1
	 lLeft=-86 : lRight=90 : lTop=176 : lBot=-14 : lGround=3
	 empty=0 : tApron=tApron3
	 For count=1 To 33
	  HideEntity setPart(count)
	 Next
	 ShowEntity setPart(3)
	 HideEntity setPart(39)
	EndIf 
	;empty hardcore
	If stage=10
	 tMat=tMat3 : tCorner1=tRed : tCorner2=tBlack : tRopes=tBlue : tBG=tMetal
	 lLeft=-86 : lRight=90 : lTop=176 : lBot=-14 : lGround=3
	 empty=1 : tApron=tApron3
	 For count=1 To 33
	  HideEntity setPart(count)
	 Next
	 ShowEntity setPart(3)
	 HideEntity setPart(39)
	 ;remove video
	 HideEntity setPart(3) : HideEntity setPart(43)
	 HideEntity setPart(44)
	EndIf
	;remove crowd
	If empty=1
	 For count=45 To 54
	  HideEntity setPart(count)
	 Next
	EndIf
	;apply them
	EntityTexture setPart(1),tApron
	EntityTexture setPart(2),tMat
	EntityTexture setPart(3),tKool
	;corner1
	EntityTexture setPart(4),tCorner1
	EntityTexture setPart(8),tCorner1
	EntityTexture setPart(16),tCorner1
	EntityTexture setPart(17),tCorner1
	EntityTexture setPart(18),tCorner1
	EntityTexture setPart(19),tCorner1
	;corner2
	EntityTexture setPart(7),tCorner2
	EntityTexture setPart(11),tCorner2
	EntityTexture setPart(28),tCorner2
	EntityTexture setPart(29),tCorner2
	EntityTexture setPart(30),tCorner2
	EntityTexture setPart(31),tCorner2
	;everything else
	EntityTexture setPart(5),tRopes
	EntityTexture setPart(6),tRopes
	EntityTexture setPart(9),tRopes
	EntityTexture setPart(10),tRopes
	EntityTexture setPart(12),tRopes
	EntityTexture setPart(13),tRopes
	EntityTexture setPart(14),tRopes
	EntityTexture setPart(15),tRopes
	EntityTexture setPart(20),tRopes
	EntityTexture setPart(21),tRopes
	EntityTexture setPart(22),tRopes
	EntityTexture setPart(23),tRopes
	EntityTexture setPart(24),tRopes
	EntityTexture setPart(25),tRopes
	EntityTexture setPart(26),tRopes
	EntityTexture setPart(27),tRopes
	For count=34 To 38
	 EntityTexture setPart(count),tBG
	Next
	;tiger sound
	If empty=0 Then sTiger=sTiger1 Else sTiger=sTiger2
	;Neon ropes
	If stage=8
 	 EntityColor setPart(12),Rnd(0,255),Rnd(0,255),Rnd(0,255)
 	 EntityColor setPart(13),Rnd(0,255),Rnd(0,255),Rnd(0,255)
 	 EntityColor setPart(14),Rnd(0,255),Rnd(0,255),Rnd(0,255)
 	 EntityColor setPart(15),Rnd(0,255),Rnd(0,255),Rnd(0,255)
	EndIf

;PARTICLES
If optBlood=1
 For count=0 To no_particles*2
	particle(count)=CreateSprite()
	EntityTexture particle(count),tBlood
	;EntityColor particle(count),Rnd(150,255),0,0
	ScaleSprite particle(count),0.4,0.4
	EntityAlpha particle(count),0.05
 Next
EndIf

;PIVOT
pFoc(1)=CreatePivot()
pFoc(2)=CreatePivot()
pEnemy(1)=2
pEnemy(2)=1
pBrawl(1)=0
pBrawl(2)=0

;scoring
For count=1 To 2
 pKDowns(count)=0
 pSpecials(count)=0
 pHooksThrown#(count)=0
 pHooksLanded#(count)=0
 pHookAv#(count)=0
 pHookPer#(count)=0
 pJabsThrown#(count)=0
 pJabsLanded#(count)=0
 pJabAv#(count)=0
 pJabPer#(count)=0
 pBodysThrown#(count)=0
 pBodysLanded#(count)=0
 pBodyAv#(count)=0
 pBodyPer#(count)=0
 pTotalAv#(count)=0
 pTotalPer#(count)=0
Next

;FPS
period=1000/FPS
time=MilliSecs()-period

spCrowd=11000
vCrowd#=1
vTCrowd#=0.2
matchstate=0
matchtim=820
round=1
break=0
roundon=0
rMins=0
lighting=0
winner=0
showstats=0
;counters
done50=0 : done51=0 : done52=0 : done53=0 : done54=0 : done55=0
done56=0 : done57=0 : done58=0 : done59=0

texture=CreateTexture(256,256)
EntityTexture setPart(3),texture

;intro music
If pChar(1)=Champ Or pChar(2)=Champ
	PlaySound sMusic_Intro2 
Else
	PlaySound sMusic_Intro1
EndIf

;MAIN LOOP mmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmm
go=0 : gotim=0
videon=1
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
	 If KeyDown(28) And matchstate=2 Then go=1
	EndIf
	
	;MATCH INTRO
	matchtim=matchtim-1
	If KeyDown(28) And matchtim>0 Then matchtim=0
	If matchtim<1 Then matchtim=0
	If matchtim=700 
		If empty=0 Then PlaySound sCrowd2
		lighting=1 : camtype=12
		camx#=pX#(1)+0 : camy#=pY#(1)+30 : camz#=pZ#(1)-34
 	    camxa#=24 : camya#=0 : camza#=0 : pGlory(1)=1
	EndIf
	If matchtim=400 Then lighting=0 : pGlory(1)=0
	If matchtim=350
		If empty=0 Then PlaySound sCrowd3
		lighting=1 : camtype=2
		camx#=pX#(2)+0 : camy#=pY#(2)+30 : camz#=pZ#(2)-34
	    camxa#=24 : camya#=0 : camza#=0 : pGlory(2)=1
	EndIf
	If matchtim=50 Then lighting=0 : pGlory(2)=0
	If matchtim=0 And matchstate=0
		PlaySound sBell : lighting=0 : pGlory(1)=0 : pGlory(2)=0
		pBrawl(1)=1 : pBrawl(2)=1
		If empty=0 Then PlaySound sCrowd2
		matchstate=1 : roundon=1 : camtype=1
		camx#=pX#(1)+0 : camy#=pY#(1)+30 : camz#=pZ#(1)-34
 	    camxa#=24 : camya#=0 : camza#=0
	    sTime=MilliSecs() 
	EndIf
	;MATCH OVER?
	If matchstate=1
	  If rules=0
	   If pCount(2)=>10 Or pTKO(2)=>3
		If pChar(1)=Champ Or pChar(2)=Champ Then PlaySound sMusic_Outro2 Else PlaySound sMusic_Outro1
		PlaySound sBell
		If empty=0 Then PlaySound sCrowd2
		winner=1 : matchstate=2 : lighting=1 : showstats=1
	   EndIf
	   If pCount(1)=>10 Or pTKO(1)=>3
		If pChar(1)=Champ Or pChar(2)=Champ Then PlaySound sMusic_Outro2 Else PlaySound sMusic_Outro1
		PlaySound sBell
		If empty=0 Then PlaySound sCrowd2
		winner=2 : matchstate=2 : lighting=1 : showstats=1
	   EndIf
	  EndIf
	  If rules=1 Or rules=2
	   If pCount(2)=>10
		If pChar(1)=Champ Or pChar(2)=Champ Then PlaySound sMusic_Outro2 Else PlaySound sMusic_Outro1
		PlaySound sBell 
		If empty=0 Then PlaySound sCrowd2
		winner=1 : matchstate=2 : lighting=1 : showstats=1
	   EndIf
	   If pCount(1)=>10
		If pChar(1)=Champ Or pChar(2)=Champ Then PlaySound sMusic_Outro2 Else PlaySound sMusic_Outro1
		PlaySound sBell 
		If empty=0 Then PlaySound sCrowd2
		winner=2 : matchstate=2 : lighting=1 : showstats=1
	   EndIf
	  EndIf
	  If rules=2
	   If round=5 And roundon=0
	    If pScore(1)>pScore(2)
		 If pChar(1)=Champ Or pChar(2)=Champ Then PlaySound sMusic_Outro2 Else PlaySound sMusic_Outro1
		 PlaySound sBell 
		 If empty=0 Then PlaySound sCrowd2
		 winner=1 : matchstate=2 : lighting=1 : showstats=1
	    Else
	 	 If pChar(1)=Champ Or pChar(2)=Champ Then PlaySound sMusic_Outro2 Else PlaySound sMusic_Outro1
		 PlaySound sBell 
		 If empty=0 Then PlaySound sCrowd2
		 winner=2 : matchstate=2 : lighting=1 : showstats=1
	    EndIf
	   EndIf
	  EndIf
	  If pChar(pEnemy(winner))=Champ
		Champ=pChar(winner) : nChamp=1
		;save new champ 
		fileout=WriteFile("data/data.dat")
		WriteInt fileout,Champ
		WriteInt fileout,progress
		WriteInt fileout,no_chars
		CloseFile(fileout)
	  Else 
		nChamp=0
	  EndIf
	EndIf
	
	;ROUND TIME
	If matchstate=1
	 nTime=MilliSecs()
	 rSecs=(nTime-sTime)/1000
	 If rSecs>59 Then rMins=rMins+1 : sTime=nTime
	EndIf
	If rMins=>roundlength And rules<>1 And matchstate=1
		If roundon=1 Then PlaySound sBell : breaktim=0 : showstats=1 : pBrawl(1)=0 : pBrawl(2)=0
		roundon=0 : break=1
		randy=Rnd(0,50)
		If randy=0 And pDown(1)=0 And pDown(2)=0 
		 If pBreaking(1)=0 Or pBreaking(2)=0 
		  PlaySound sBell
		  pBrawl(1)=0 : pBrawl(2)=0
		  If empty=0 Then PlaySound sCrowd3
		 EndIf
		EndIf
	EndIf
	;countdown
	If rules=2 And round=5 And rMins=2
	 If rSecs=50 And done50=0 Then PlaySound sCount(10) : done50=1
	 If rSecs=51 And done51=0 Then PlaySound sCount(9) : done51=1
	 If rSecs=52 And done52=0 Then PlaySound sCount(8) : done52=1
	 If rSecs=53 And done53=0 Then PlaySound sCount(7) : done53=1
	 If rSecs=54 And done54=0 Then PlaySound sCount(6) : done54=1
	 If rSecs=55 And done55=0 Then PlaySound sCount(5) : done55=1
	 If rSecs=56 And done56=0 Then PlaySound sCount(4) : done56=1
	 If rSecs=57 And done57=0 Then PlaySound sCount(3) : done57=1
	 If rSecs=58 And done58=0 Then PlaySound sCount(2) : done58=1
	 If rSecs=59 And done59=0 Then PlaySound sCount(1) : done59=1
	EndIf
	;BREAK TIME
	If break=1 
	 pTKO(1)=0 : pTKO(2)=0
	 pCount(1)=0 : pCount(2)=0
	 breaktim=breaktim+1
	 If breaktim=>breaklim
		PlaySound sBell 
		If empty=0 Then PlaySound sCrowd2
		pBrawl(1)=1 : pBrawl(2)=1
		pWalkAtt(1)=1 : pWalkAtt(2)=2
		round=round+1 : showstats=0
		break=0 : roundon=1
		rMins=0 : rSecs=0 : sTime=nTime
	 EndIf
	EndIf
	;hide stools
	If break=1
	 ShowEntity setPart(32)
	 ShowEntity setPart(33)
	Else
	 HideEntity setPart(32)
	 HideEntity setPart(33)
	EndIf
		
	;FIDDLES
	If KeyDown(59) And game=2 And pHealth(1)>850 Then pHealth(1)=850
	If KeyDown(60) And game=2 And pHealth(2)>850  Then pHealth(2)=850
	If KeyDown(59) And KeyDown(29) Then pHealth(1)=1 : pHP(1)=1
	If KeyDown(60) And KeyDown(29) Then pHealth(2)=1 : pHP(2)=1
	If KeyDown(14) And keytim=0
	 keytim=10
	 If showstats=1 Then showstats=0 Else showstats=1
	EndIf
	;CROWD
	If empty=0
	 randy=Rnd(0,2000)
	 If randy=2000 Then PlaySound sChant
	 If randy=>1950 Then spTCrowd=Rnd(7000,15000)
	 If spCrowd>spTCrowd Then spCrowd=spCrowd-1
	 If spCrowd<spTCrowd Then spCrowd=spCrowd+1
	 ChannelPitch chCrowd,spCrowd
	 If randy=<50 Then vTCrowd#=Rnd(0.5,2)
	 If vCrowd#>vTCrowd# Then vCrowd#=vCrowd#-0.05
	 If vCrowd#<vTCrowd# Then vCrowd#=vCrowd#+0.05
	 ChannelVolume chCrowd,vCrowd#
	EndIf
	
	;VIDEO
	randy=Rnd(0,150)
	If randy=0
		randy=Rnd(0,20)
		If randy=0 Then EntityTexture setPart(3),tMDickie : videon=0
		If randy=1 Then EntityTexture setPart(3),tStory : videon=0
		If randy=2 Then EntityTexture setPart(3),tKool : videon=0
		If randy=3 Then EntityTexture setPart(3),p1tex : videon=0
		If randy=4 Then EntityTexture setPart(3),p2tex : videon=0
		If randy=5 Then EntityTexture setPart(3),arenatex : videon=0
		If randy=6 Then EntityTexture setPart(3),tMaxx : videon=0
		If randy>6 Then EntityTexture setPart(3),texture : videon=1
	EndIf
	
	;ADJUST PIVOTS
	PositionEntity pFoc(1),pX#(2),pY#(1),pZ#(2)
	PositionEntity pFoc(2),pX#(1),pY#(2),pZ#(1)
	
	;Control Cycle cccccccccccccccccccccccccccccccccccccccccccccccccccc
	For cyc=1 To no_plays
	
	pOldX#(cyc)=pX#(cyc)
	pOldZ#(cyc)=pZ#(cyc)
	
	;count thrown punches
	If matchstate=1 And roundon=1
	 If aRHooktim(cyc)=10 Or aLHooktim(cyc)=10 Then pHooksThrown#(cyc)=pHooksThrown#(cyc)+1
	 If aRJabtim(cyc)=6 Or aLJabtim(cyc)=6 Then pJabsThrown#(cyc)=pJabsThrown#(cyc)+1
	 If aRBodytim(cyc)=8 Or aLBodytim(cyc)=8 Then pBodysThrown#(cyc)=pBodysThrown#(cyc)+1
	EndIf
	;check punch anims
	aRHooktim(cyc)=aRHooktim(cyc)+1
	If aRHooktim(cyc)=>aRHooklim(cyc) Then aRHooktim(cyc)=aRHooklim(cyc)
	aLHooktim(cyc)=aLHooktim(cyc)+1
	If aLHooktim(cyc)=>aLHooklim(cyc) Then aLHooktim(cyc)=aLHooklim(cyc)
	aRJabtim(cyc)=aRJabtim(cyc)+1
	If aRJabtim(cyc)=>aRJablim(cyc) Then aRJabtim(cyc)=aRJablim(cyc)
	aLJabtim(cyc)=aLJabtim(cyc)+1
	If aLJabtim(cyc)=>aLJablim(cyc) Then aLJabtim(cyc)=aLJablim(cyc)
	aRBodytim(cyc)=aRBodytim(cyc)+1
	If aRBodytim(cyc)=>aRBodylim(cyc) Then aRBodytim(cyc)=aRBodylim(cyc)
	aLBodytim(cyc)=aLBodytim(cyc)+1
	If aLBodytim(cyc)=>aLBodylim(cyc) Then aLBodytim(cyc)=aLBodylim(cyc)
	;check hurt anims
	ahurt1tim(cyc)=ahurt1tim(cyc)+1
	If ahurt1tim(cyc)=>ahurt1lim(cyc) Then ahurt1tim(cyc)=ahurt1lim(cyc)
	ahurt2tim(cyc)=ahurt2tim(cyc)+1
	If ahurt2tim(cyc)=>ahurt2lim(cyc) Then ahurt2tim(cyc)=ahurt2lim(cyc)
	ahurt3tim(cyc)=ahurt3tim(cyc)+1
	If ahurt3tim(cyc)=>ahurt3lim(cyc) Then ahurt3tim(cyc)=ahurt3lim(cyc)
	aFalltim(cyc)=aFalltim(cyc)+1
	If aFalltim(cyc)=>aFalllim(cyc) Then aFalltim(cyc)=aFalllim(cyc)
	aGetuptim(cyc)=aGetuptim(cyc)+1
	If aGetuptim(cyc)=>aGetuplim(cyc) Then aGetuptim(cyc)=aGetuplim(cyc)
	;check all finished
	If aRHooktim(cyc)=aRHooklim(cyc) And aLHooktim(cyc)=aLHooklim(cyc) And aRJabtim(cyc)=aRJablim(cyc) And aLJabtim(cyc)=aLJablim(cyc) And aRBodytim(cyc)=aRBodylim(cyc) And aLBodytim(cyc)=aLBodylim(cyc) And ahurt1tim(cyc)=ahurt1lim(cyc) And ahurt2tim(cyc)=ahurt2lim(cyc) And ahurt3tim(cyc)=ahurt3lim(cyc) And aFalltim(cyc)=aFalllim(cyc) And aGetuptim(cyc)=aGetuplim(cyc)
	 pReady(cyc)=1
	EndIf
	If aFalltim(cyc)=aFalllim(cyc) And pDown(cyc)=1
		pState(cyc)=3
	EndIf
	If aFalltim(cyc)=10 Then PlaySound sFall
	
	;count out
	If pState(cyc)=3 And pCount(cyc)<10 And roundon=1 And matchstate=1
		counttim(cyc)=counttim(cyc)+1
		If counttim(cyc)=>countspeed 
			If empty=0 Then PlaySound sCrowdCount
			pCount(cyc)=pCount(cyc)+1
			PlaySound sCount(pCount(cyc))
			If pCount(cyc)=10 
			 PlaySound sBell
			 If empty=0 Then PlaySound sCrowd2
			EndIf
			counttim(cyc)=0
		EndIf
	EndIf
	If pState(cyc)=3 Then pTiger(cyc)=pTiger(cyc)-Rnd(0,1)
	
	;SPECIAL benefits
	If pSpecial(cyc)=1
		pStrength(cyc)=5
		pAgility(cyc)=5
		pEndurance(cyc)=5
		randy=Rnd(0,5)
		If randy=0 Then pHP(cyc)=pHP(cyc)+1 : pHealth(cyc)=pHealth(cyc)+1
	Else
		pStrength(cyc)=attStrength(pChar(cyc))
		pAgility(cyc)=attAgility(pChar(cyc))
		pEndurance(cyc)=attEndurance(pChar(cyc))
	EndIf
	;restore health
	randy=Rnd(0,25)
	If randy=0 Then pHP(cyc)=pHP(cyc)+1
	If pHP(cyc)>((pEndurance(cyc)*20)+(pHealth(cyc)/4)) Then pHP(cyc)=((pEndurance(cyc)*20)+(pHealth(cyc)/4))
	;check health
	If pHealth(cyc)<0 Then pHealth(cyc)=0
	If break=1 And pHP(cyc)<0 Then pHP(cyc)=0 
	;bloody face
	If pHealth(cyc)<1300 Then EntityTexture limb(cyc,0),tex(100),0,2
	If pHealth(cyc)<1000 Then EntityTexture limb(cyc,0),tex(101),0,2
	If pHealth(cyc)<700 Then EntityTexture limb(cyc,0),tex(102),0,2
	If pHealth(cyc)<200 Then EntityTexture limb(cyc,0),tex(103),0,2
	
	;trigger post-match brawling
	If matchstate=2 
	 randy=Rnd(0,3000)
	 If randy=0 Then pBrawl(cyc)=1
	EndIf

	;Input Check
	If pReady(cyc)=1
	    ;find resting
		pBreaking(1)=0
		pBreaking(2)=0
	    If pX#(1)<=lLeft+6 And pZ#(1)>=lTop-6 And break=1
	     pBreaking(1)=1
		EndIf
		If pX#(2)>=lRight-6 And pZ#(2)<=lBot+6 And break=1
	     pBreaking(2)=1
		EndIf
		;walk state
		If pHealth(cyc)<400 And pSpecial(cyc)=0 
			pWalkstate(cyc)=2 : pStoodstate(cyc)=7
			pAgility(cyc)=attAgility(pChar(cyc))/2 
		Else 
			If pSpecial(cyc)=1 Then pAgility(cyc)=5 Else pAgility(cyc)=attAgility(pChar(cyc))
			pWalkstate(cyc)=19 : pStoodstate(cyc)=1
		EndIf
		;rest state
 		If pDown(cyc)=0 
         pCount(cyc)=0
		 If pBreaking(cyc)=1 
		  pState(cyc)=4
		  randy=Rnd(0,3)
		  If randy=0 Then pHealth(cyc)=pHealth(cyc)+1
		  pHP(cyc)=pHP(cyc)+1
		 Else
		  If matchstate=0 And pGlory(cyc)=0 Then pState(cyc)=1
		  If matchstate=0 And pGlory(cyc)=1 Then pState(cyc)=6
		  If matchstate=1 Then pState(cyc)=pStoodstate(cyc)
		  If matchstate=2 And winner=cyc Then pState(cyc)=6 
		  If matchstate=2 And winner=pEnemy(cyc) Then pState(cyc)=pStoodstate(cyc) 
		 EndIf
		EndIf
		;reset input
		cUp(cyc)=0 : cDown(cyc)=0 : cLeft(cyc)=0 : cRight(cyc)=0
		cRHook(cyc)=0 : cLHook(cyc)=0 : cRJab(cyc)=0 : cLJab(cyc)=0
		cRBody(cyc)=0 : cLBody(cyc)=0 : cBlock(cyc)=0
		;CPU
		If pControl(cyc)=0
 		 If matchstate=1
          ;walking attitudes
		  randy=Rnd(0,200)
		  If randy=0 
			pWalkAtt(cyc)=Rnd(0,30)
			pTZ#(cyc)=Rnd(lBot,lTop)
		    pTX#(cyc)=Rnd(lLeft,lRight)
		  EndIf
		  If break=1 And pBreaking(cyc)=0 Then pWalkAtt(cyc)=30
		  If pWalkAtt(cyc)=0
		   pTZ#(cyc)=pZ#(pEnemy(cyc))+13
		   pTX#(cyc)=pX#(pEnemy(cyc))+13
		  EndIf
		  If pWalkAtt(cyc)=1
		   pTZ#(cyc)=pZ#(pEnemy(cyc))+13
		   pTX#(cyc)=pX#(pEnemy(cyc))-13
		  EndIf
		  If pWalkAtt(cyc)=2
		   pTZ#(cyc)=pZ#(pEnemy(cyc))-13
		   pTX#(cyc)=pX#(pEnemy(cyc))+13
		  EndIf
		  If pWalkAtt(cyc)=3
		   pTZ#(cyc)=pZ#(pEnemy(cyc))-13
		   pTX#(cyc)=pX#(pEnemy(cyc))-13
		  EndIf
		  If pWalkAtt(1)=30
		   pTZ#(1)=lTop
		   pTX#(1)=lLeft
		  EndIf
		  If pWalkAtt(2)=30
		   pTZ#(2)=lBot
		   pTX#(2)=lRight
		  EndIf
		  ;go there
		  If pZ#(cyc)<pTZ#(cyc) Then cUp(cyc)=1
 		  If pZ#(cyc)>pTZ#(cyc) Then cDown(cyc)=1
 		  If pX#(cyc)>pTX#(cyc) Then cLeft(cyc)=1
 		  If pX#(cyc)<pTX#(cyc) Then cRight(cyc)=1
		  ;reevaluate
		  If pZ#(cyc)>pTZ#(cyc)-1 And pZ#(cyc)<pTZ#(cyc)+1 And pX#(cyc)>pTX#(cyc)-1 And pX#(cyc)<pTX#(cyc)+1 And pWalkAtt(cyc)<30
			pWalkAtt(cyc)=5
			randy=Rnd(0,150)
			If randy=0
			 pTZ#(cyc)=Rnd(lBot,lTop)
		     pTX#(cyc)=Rnd(lLeft,lRight)
		    EndIf
		    If randy=1 Then pWalkAtt(cyc)=Rnd(0,3) 
		  EndIf
		  ;stand
		  If pWalkAtt(cyc)=5
           cUp(cyc)=0 : cDown(cyc)=0 : cLeft(cyc)=0 : cRight(cyc)=0
		  EndIf
 		  ;sit down
		  If break=1
		   If pZ#(cyc)<pTZ#(cyc)+5 And pZ#(cyc)>pTZ#(cyc)-5 And pX#(cyc)>pTX#(cyc)-5 And pX#(cyc)<pTX#(cyc)+5
		    cUp(cyc)=0 : cDown(cyc)=0 : cLeft(cyc)=0 : cRight(cyc)=0
		   EndIf
		  EndIf
		 EndIf
		 ;attacking attitudes
		 If pBrawl(cyc)=1
		 randy=Rnd(0,pSkill(cyc))
		 If pDown(pEnemy(cyc))=0
		 ;hook range
		 If pX#(cyc)<pX#(pEnemy(cyc))+15 And pX#(cyc)>pX#(pEnemy(cyc))-15 And pZ#(cyc)<pZ#(pEnemy(cyc))+15 And pZ#(cyc)>pZ#(pEnemy(cyc))-15
          If randy=1 Then cRHook(cyc)=1 : cLHook(cyc)=0 : cRJab(cyc)=0  : cLJab(cyc)=0 : cRBody(cyc)=0 : cLBody(cyc)=0 : cBlock(cyc)=0    
 		  If randy=2 Then cRHook(cyc)=0 : cLHook(cyc)=1 : cRJab(cyc)=0  : cLJab(cyc)=0 : cRBody(cyc)=0 : cLBody(cyc)=0 : cBlock(cyc)=0  
          If randy>pSkill(cyc)/2 Then cRHook(cyc)=0 : cLHook(cyc)=0 : cRJab(cyc)=0  : cLJab(cyc)=0 : cRBody(cyc)=0 : cLBody(cyc)=0 : cBlock(cyc)=1 
          If aRHooktim(pEnemy(cyc))>4 And aRHooktim(pEnemy(cyc))<15 Then cRHook(cyc)=0 : cLHook(cyc)=0 : cRJab(cyc)=0  : cLJab(cyc)=0 : cRBody(cyc)=0 : cLBody(cyc)=0 : cBlock(cyc)=1  
  		 EndIf
		 ;jab range
		 If pX#(cyc)<pX#(pEnemy(cyc))+16 And pX#(cyc)>pX#(pEnemy(cyc))-16 And pZ#(cyc)<pZ#(pEnemy(cyc))+16 And pZ#(cyc)>pZ#(pEnemy(cyc))-16
 		  If randy=3 Then cRHook(cyc)=0 : cLHook(cyc)=0 : cRJab(cyc)=1  : cLJab(cyc)=0 : cRBody(cyc)=0 : cLBody(cyc)=0 : cBlock(cyc)=0  
 		  If randy=4 Then cRHook(cyc)=0 : cLHook(cyc)=0 : cRJab(cyc)=0  : cLJab(cyc)=1 : cRBody(cyc)=0 : cLBody(cyc)=0 : cBlock(cyc)=0  
          If randy>pSkill(cyc)/2 Then cRHook(cyc)=0 : cLHook(cyc)=0 : cRJab(cyc)=0  : cLJab(cyc)=0 : cRBody(cyc)=0 : cLBody(cyc)=0 : cBlock(cyc)=1  
		  If aRJabtim(pEnemy(cyc))>0 And aRJabtim(pEnemy(cyc))<8 Then cRHook(cyc)=0 : cLHook(cyc)=0 : cRJab(cyc)=0  : cLJab(cyc)=0 : cRBody(cyc)=0 : cLBody(cyc)=0 : cBlock(cyc)=1
		 EndIf
		 ;body range
		 If pX#(cyc)<pX#(pEnemy(cyc))+13 And pX#(cyc)>pX#(pEnemy(cyc))-13 And pZ#(cyc)<pZ#(pEnemy(cyc))+13 And pZ#(cyc)>pZ#(pEnemy(cyc))-13
 		  If randy=5 Then cRHook(cyc)=0 : cLHook(cyc)=0 : cRJab(cyc)=0  : cLJab(cyc)=0 : cRBody(cyc)=1 : cLBody(cyc)=0 : cBlock(cyc)=0   
 		  If randy=6 Then cRHook(cyc)=0 : cLHook(cyc)=0 : cRJab(cyc)=0  : cLJab(cyc)=0 : cRBody(cyc)=0 : cLBody(cyc)=1 : cBlock(cyc)=0  
          If randy>pSkill(cyc)/2 Then cRHook(cyc)=0 : cLHook(cyc)=0 : cRJab(cyc)=0  : cLJab(cyc)=0 : cRBody(cyc)=0 : cLBody(cyc)=0 : cBlock(cyc)=1   
		  If aRBodytim(pEnemy(cyc))>3 And aRBodytim(pEnemy(cyc))<10 Then cRHook(cyc)=0 : cLHook(cyc)=0 : cRJab(cyc)=0  : cLJab(cyc)=0 : cRBody(cyc)=0 : cLBody(cyc)=0 : cBlock(cyc)=1
		 EndIf
		 EndIf;if enemy down
		 ;get up!	
		 If	pDown(cyc) And randy>0
		  cRHook(cyc)=1 : cLHook(cyc)=1 : cRJab(cyc)=1 : cLJab(cyc)=1
	      cRBody(cyc)=1 : cLBody(cyc)=1 : cBlock(cyc)=1
		 EndIf 
		 EndIf;if brawling
		EndIf
		;Keys
		If pControl(cyc)=1
 		 If KeyDown(keyUp) Then cUp(cyc)=1
 		 If KeyDown(keyDwn) Then cDown(cyc)=1
 		 If KeyDown(keyLeft) Then cLeft(cyc)=1
 		 If KeyDown(keyRight) Then cRight(cyc)=1
		 If KeyDown(keyBlock) Then cRHook(cyc)=0 : cLHook(cyc)=0 : cRJab(cyc)=0  : cLJab(cyc)=0 : cRBody(cyc)=0 : cLBody(cyc)=0 : cBlock(cyc)=1
 		 If KeyDown(keyRHook) Then cRHook(cyc)=1 : cLHook(cyc)=0 : cRJab(cyc)=0  : cLJab(cyc)=0 : cRBody(cyc)=0 : cLBody(cyc)=0 : cBlock(cyc)=0  
 		 If KeyDown(keyLHook) Then cRHook(cyc)=0 : cLHook(cyc)=1 : cRJab(cyc)=0  : cLJab(cyc)=0 : cRBody(cyc)=0 : cLBody(cyc)=0 : cBlock(cyc)=0  
 		 If KeyDown(keyRJab) Then cRHook(cyc)=0 : cLHook(cyc)=0 : cRJab(cyc)=1  : cLJab(cyc)=0 : cRBody(cyc)=0 : cLBody(cyc)=0 : cBlock(cyc)=0  
 		 If KeyDown(keyLJab) Then cRHook(cyc)=0 : cLHook(cyc)=0 : cRJab(cyc)=0  : cLJab(cyc)=1 : cRBody(cyc)=0 : cLBody(cyc)=0 : cBlock(cyc)=0  
 		 If KeyDown(keyRBody) Then cRHook(cyc)=0 : cLHook(cyc)=0 : cRJab(cyc)=0  : cLJab(cyc)=0 : cRBody(cyc)=1 : cLBody(cyc)=0 : cBlock(cyc)=0  
 		 If KeyDown(keyLBody) Then cRHook(cyc)=0 : cLHook(cyc)=0 : cRJab(cyc)=0  : cLJab(cyc)=0 : cRBody(cyc)=0 : cLBody(cyc)=1 : cBlock(cyc)=0     
		EndIf
		;Pad
		If pControl(cyc)=2
 		 If JoyYDir()=-1 Then cUp(cyc)=1
 		 If JoyYDir()=1 Then cDown(cyc)=1
 		 If JoyXDir()=-1 Then cLeft(cyc)=1
 		 If JoyXDir()=1 Then cRight(cyc)=1
 		 If JoyDown(1) Then cRHook(cyc)=0 : cLHook(cyc)=0 : cRJab(cyc)=0  : cLJab(cyc)=0 : cRBody(cyc)=0 : cLBody(cyc)=0 : cBlock(cyc)=1
 		 If JoyDown(2) Then cRHook(cyc)=0 : cLHook(cyc)=0 : cRJab(cyc)=0  : cLJab(cyc)=0 : cRBody(cyc)=1 : cLBody(cyc)=0 : cBlock(cyc)=0   
 		 If JoyDown(3) Then cRHook(cyc)=0 : cLHook(cyc)=0 : cRJab(cyc)=0  : cLJab(cyc)=1 : cRBody(cyc)=0 : cLBody(cyc)=0 : cBlock(cyc)=0  
 		 If JoyDown(4) Then cRHook(cyc)=1 : cLHook(cyc)=0 : cRJab(cyc)=0  : cLJab(cyc)=0 : cRBody(cyc)=0 : cLBody(cyc)=0 : cBlock(cyc)=0 
 		 If JoyDown(5) Then cRHook(cyc)=0 : cLHook(cyc)=1 : cRJab(cyc)=0  : cLJab(cyc)=0 : cRBody(cyc)=0 : cLBody(cyc)=0 : cBlock(cyc)=0 
 		 If JoyDown(6) Then cRHook(cyc)=0 : cLHook(cyc)=0 : cRJab(cyc)=1  : cLJab(cyc)=0 : cRBody(cyc)=0 : cLBody(cyc)=0 : cBlock(cyc)=0 
		EndIf
		;translate input
		If pDown(cyc)=0 
 		 If cUp(cyc)=1 Then pZ#(cyc)=pZ#(cyc)+pSpeed#(cyc) : pState(cyc)=pWalkstate(cyc)
 		 If cDown(cyc)=1 Then pZ#(cyc)=pZ#(cyc)-pSpeed#(cyc) : pState(cyc)=pWalkstate(cyc)
 		 If cLeft(cyc)=1 Then pX#(cyc)=pX#(cyc)-pSpeed#(cyc) : pState(cyc)=pWalkstate(cyc)
 		 If cRight(cyc)=1 Then pX#(cyc)=pX#(cyc)+pSpeed#(cyc) : pState(cyc)=pWalkstate(cyc)
 		Else
 		 If cUp(cyc)=1 Then MoveEntity p(cyc),0,0,-0.05 : pState(cyc)=8
 		 If cDown(cyc)=1 Then MoveEntity p(cyc),0,0,0.05 : pState(cyc)=8
 		 If cLeft(cyc)=1 Then TurnEntity p(cyc),0,0.25,0 : pState(cyc)=8
 		 If cRight(cyc)=1 Then TurnEntity p(cyc),0,-0.25,0 : pState(cyc)=8
		 pX#(cyc)=EntityX(p(cyc))
  		 pZ#(cyc)=EntityZ(p(cyc))
		EndIf
		If pDown(cyc)=0 
		  If cBlock(cyc)=1 Then pState(cyc)=5 : pReady(cyc)=0 : pSpeed#(cyc)=0.05 Else pSpeed#(cyc)=0.2*pAgility(cyc)		 
		  If cRHook(cyc)=1 
  			aRHooktim(cyc)=0 : pReady(cyc)=0 : pState(cyc)=20
 		  EndIf 
 		  If cLHook(cyc)=1
  			aLHooktim(cyc)=0 : pReady(cyc)=0 : pState(cyc)=20
 		  EndIf
 		  If cRJab(cyc)=1 
  			aRJabtim(cyc)=0 : pReady(cyc)=0 : pState(cyc)=20
 		  EndIf 
 		  If cLjab(cyc)=1 
  			aLJabtim(cyc)=0 : pReady(cyc)=0 : pState(cyc)=20
 		  EndIf
 		  If cRBody(cyc)=1
  			aRBodytim(cyc)=0 : pReady(cyc)=0 : pState(cyc)=20
 		  EndIf 
 		  If cLBody(cyc)=1
  			aLBodytim(cyc)=0 : pReady(cyc)=0 : pState(cyc)=20
 		  EndIf
		Else
		  ;try to getup!
		  ;If cBlock(cyc)=1 Or cRHook(cyc)=1 Or cLHook(cyc)=1 Or cRJab(cyc)=1 Or cLJab(cyc)=1 Or cRBody(cyc)=1 Or cLBody(cyc)=1
		    ;If pHealth(cyc)>0 Then pHP(cyc)=pHP(cyc)+pEndurance(cyc) Else pHP(cyc)=pHP(cyc)+1
		  ;EndIf
		  ;CPU
		  If pControl(cyc)=0
		   randy=Rnd(0,3)
		   If randy>0 
		    randy=Rnd(10000)
		    If randy=9 Then pHP(cyc)=0 : pHealth(cyc)=pHealth(cyc)+100
		    If pHealth(cyc)>0 Then pHP(cyc)=pHP(cyc)+pEndurance(cyc) Else pHP(cyc)=pHP(cyc)+1
		   EndIf		  
		  EndIf
		  ;keys
		  If pControl(cyc)=1
		   If KeyHit(57)>0 Or KeyHit(16)>0 Or KeyHit(17)>0 Or KeyHit(30)>0 Or KeyHit(31)>0 Or KeyHit(44)>0 Or KeyHit(45)>0
		    randy=Rnd(10000)
		    If randy=9 Then pHP(cyc)=0 : pHealth(cyc)=pHealth(cyc)+100
		    For count=1 To 5
		     If pHealth(cyc)>0 Then pHP(cyc)=pHP(cyc)+pEndurance(cyc) Else pHP(cyc)=pHP(cyc)+1
			Next		   
		   EndIf		  
		  EndIf
		  ;pad
		  If pControl(cyc)=2
		   If JoyHit(1)>0 Or JoyHit(2)>0 Or JoyHit(3)>0 Or JoyHit(4)>0
		    randy=Rnd(10000)
		    If randy=9 Then pHP(cyc)=0 : pHealth(cyc)=pHealth(cyc)+100
		    For count=1 To 5
		     If pHealth(cyc)>0 Then pHP(cyc)=pHP(cyc)+pEndurance(cyc) Else pHP(cyc)=pHP(cyc)+1
			Next		   
		   EndIf	  
		  EndIf
		EndIf 
		;getup
		If pHP(cyc)>20 And pDown(cyc)=1
		  aGetuptim(cyc)=0 : pReady(cyc)=0 : pState(cyc)=20 
		  pHP(cyc)=(pEndurance(cyc)*20)+(pHealth(cyc)/4) : pDown(cyc)=0
		  If empty=0
	  	   randy=Rnd(0,1)
	  	   If randy=0 Then PlaySound sCrowd2 Else PlaySound sCrowd3 
 	 	  EndIf
		EndIf
		;trigger anims 
 		If aRHooktim(cyc)=0 Then Animate p(cyc),3,1,8,1
 		If aLHooktim(cyc)=0 Then Animate p(cyc),3,1,9,1
 		If aRJabtim(cyc)=0 Then Animate p(cyc),3,1,2,1
 		If aLJabtim(cyc)=0 Then Animate p(cyc),3,1,3,1
 		If aRBodytim(cyc)=0 Then Animate p(cyc),3,1,5,1
 		If aLBodytim(cyc)=0 Then Animate p(cyc),3,1,6,1
		If aGetuptim(cyc)=0 Then Animate p(cyc),3,0.4,13,1
	EndIf

	If pState(cyc)<>pOldstate(cyc)
		If pState(cyc)=1 Then Animate p(cyc),1,0.2,1,10
 		If pState(cyc)=19 Then Animate p(cyc),1,1,19,1
	    If pState(cyc)=2 Then Animate p(cyc),1,1,16,10
        If pState(cyc)=3 Then Animate p(cyc),1,0.1,12,10
		If pState(cyc)=4 Then Animate p(cyc),1,0.1,15,10
		If pState(cyc)=5 Then Animate p(cyc),1,0.1,14,5
	    If pState(cyc)=6 Then Animate p(cyc),1,0.2,17,10
	    If pState(cyc)=7 Then Animate p(cyc),1,0.1,18,10
	    If pState(cyc)=8 Then Animate p(cyc),1,0.3,20,1
 		pOldstate(cyc)=pState(cyc)
	EndIf

	;Check collisions
	If pDown(pEnemy(cyc))=0
	;hook range
	If pX#(cyc)<pX#(pEnemy(cyc))+15 And pX#(cyc)>pX#(pEnemy(cyc))-15 And pZ#(cyc)<pZ#(pEnemy(cyc))+15 And pZ#(cyc)>pZ#(pEnemy(cyc))-15 And aGetuptim(pEnemy(cyc))=aGetuplim(pEnemy(cyc))
 		If aRHooktim(cyc)=10 Or aLHooktim(cyc)=10
  			pReady(pEnemy(cyc))=0
			randy=Rnd(0,5)
            If pState(pEnemy(cyc))=5 And pHP(pEnemy(cyc))>5 And randy>0
			 PositionEntity p(pEnemy(cyc)),pX#(cyc),pY#(pEnemy(cyc)),pZ#(cyc)
  			 If aRHooktim(cyc)=10 Then MoveEntity p(pEnemy(cyc)),4,0,-15 Else MoveEntity p(pEnemy(cyc)),-4,0,-15
  			 pX#(pEnemy(cyc))=EntityX(p(pEnemy(cyc)))
  			 pZ#(pEnemy(cyc))=EntityZ(p(pEnemy(cyc)))
  			 PlaySound sImpact4
  			 pHealth(pEnemy(cyc))=pHealth(pEnemy(cyc))-(pStrength(cyc)*2)
  			 pHP(pEnemy(cyc))=pHP(pEnemy(cyc))-pStrength(cyc)
			 pTiger(cyc)=pTiger(cyc)+3 : pTiger(pEnemy(cyc))=pTiger(pEnemy(cyc))-3
			Else
			 If matchstate=1 And roundon=1 Then pHooksLanded#(cyc)=pHooksLanded#(cyc)+1
			 ahurt3tim(pEnemy(cyc))=0
  			 pState(pEnemy(cyc))=20
			 ;cancel current anim
			 aRHooktim(pEnemy(cyc))=aRHooklim(pEnemy(cyc)) : aLHooktim(pEnemy(cyc))=aLHooklim(pEnemy(cyc))
  			 aRJabtim(pEnemy(cyc))=aRJablim(pEnemy(cyc)) : aLJabtim(pEnemy(cyc))=aLJablim(pEnemy(cyc))
			 aRBodytim(pEnemy(cyc))=aRHooklim(pEnemy(cyc)) : aLBodytim(pEnemy(cyc))=aLBodylim(pEnemy(cyc)) 
			 Animate p(pEnemy(cyc)),3,1,10,1
  			 PositionEntity p(pEnemy(cyc)),pX#(cyc),pY#(pEnemy(cyc)),pZ#(cyc)
  			 If aRHooktim(cyc)=10 Then MoveEntity p(pEnemy(cyc)),4,0,-15 Else MoveEntity p(pEnemy(cyc)),-4,0,-15
  			 pX#(pEnemy(cyc))=EntityX(p(pEnemy(cyc)))
  			 pZ#(pEnemy(cyc))=EntityZ(p(pEnemy(cyc)))
  			 PlaySound sImpact3
			 randy=Rnd(0,10)
			 If randy=0 And empty=0 Then PlaySound sCrowd2
		   	 If randy=1 And empty=0 Then PlaySound sCrowd3
  			 pHealth(pEnemy(cyc))=pHealth(pEnemy(cyc))-(pStrength(cyc)*2)
  			 pHP(pEnemy(cyc))=pHP(pEnemy(cyc))-(pStrength(cyc)*2)
			 pTiger(cyc)=pTiger(cyc)+5 : pTiger(pEnemy(cyc))=pTiger(pEnemy(cyc))+3
			 ;miracle KO
			 randy=Rnd(0,300)
			 If randy=0
			  PlaySound sImpact1 : PlaySound sImpact2 : PlaySound sImpact3
			  pHealth(pEnemy(cyc))=pHealth(pEnemy(cyc))-200
  			  pHP(pEnemy(cyc))=0
  			 EndIf
			 ;blood qualities
			 splatter#=Rnd(1.5,2)
			 ;pissed off!
			 randy=Rnd(0,3)
			 If randy=0 Then pBrawl(pEnemy(cyc))=1
			EndIf
 		EndIf
	EndIf
	;jab range
	If pX#(cyc)<pX#(pEnemy(cyc))+16 And pX#(cyc)>pX#(pEnemy(cyc))-16 And pZ#(cyc)<pZ#(pEnemy(cyc))+16 And pZ#(cyc)>pZ#(pEnemy(cyc))-16 And aGetuptim(pEnemy(cyc))=aGetuplim(pEnemy(cyc))
 		If aRJabtim(cyc)=6 Or aLJabtim(cyc)=6
		  pReady(pEnemy(cyc))=0
		  If pState(pEnemy(cyc))=5 And pHP(pEnemy(cyc))>5
		    PositionEntity p(pEnemy(cyc)),pX#(cyc),pY#(pEnemy(cyc)),pZ#(cyc)
  			MoveEntity p(pEnemy(cyc)),0,0,-15
  			pX#(pEnemy(cyc))=EntityX(p(pEnemy(cyc)))
  			pZ#(pEnemy(cyc))=EntityZ(p(pEnemy(cyc)))
  			PlaySound sImpact4
  			pHealth(pEnemy(cyc))=pHealth(pEnemy(cyc))-pStrength(cyc)
  			pHP(pEnemy(cyc))=pHP(pEnemy(cyc))-(pStrength(cyc)/2)
			pTiger(cyc)=pTiger(cyc)+1 : pTiger(pEnemy(cyc))=pTiger(pEnemy(cyc))-1
		  Else
		    If matchstate=1 And roundon=1 Then pJabsLanded#(cyc)=pJabsLanded#(cyc)+1
  			ahurt1tim(pEnemy(cyc))=0
  			pState(pEnemy(cyc))=20
			;cancel current anim
			aRHooktim(pEnemy(cyc))=aRHooklim(pEnemy(cyc)) : aLHooktim(pEnemy(cyc))=aLHooklim(pEnemy(cyc))
  			aRJabtim(pEnemy(cyc))=aRJablim(pEnemy(cyc)) : aLJabtim(pEnemy(cyc))=aLJablim(pEnemy(cyc))
			aRBodytim(pEnemy(cyc))=aRHooklim(pEnemy(cyc)) : aLBodytim(pEnemy(cyc))=aLBodylim(pEnemy(cyc)) 
  			Animate p(pEnemy(cyc)),3,1,4,1
  			PositionEntity p(pEnemy(cyc)),pX#(cyc),pY#(pEnemy(cyc)),pZ#(cyc)
  			MoveEntity p(pEnemy(cyc)),0,0,-15
  			pX#(pEnemy(cyc))=EntityX(p(pEnemy(cyc)))
  			pZ#(pEnemy(cyc))=EntityZ(p(pEnemy(cyc)))
  			PlaySound sImpact2
			randy=Rnd(0,30)
			If randy=0 And empty=0 Then PlaySound sCrowd2
		   	If randy=1 And empty=0 Then PlaySound sCrowd3
  			pHealth(pEnemy(cyc))=pHealth(pEnemy(cyc))-pStrength(cyc)
  			pHP(pEnemy(cyc))=pHP(pEnemy(cyc))-pStrength(cyc)
		    pTiger(cyc)=pTiger(cyc)+2 : pTiger(pEnemy(cyc))=pTiger(pEnemy(cyc))+1
		    ;pissed off!
			randy=Rnd(0,3)
			If randy=0 Then pBrawl(pEnemy(cyc))=1
		  EndIf
 		EndIf
	EndIf
	;body blow range 
	If pX#(cyc)<pX#(pEnemy(cyc))+13 And pX#(cyc)>pX#(pEnemy(cyc))-13 And pZ#(cyc)<pZ#(pEnemy(cyc))+13 And pZ#(cyc)>pZ#(pEnemy(cyc))-13 And aGetuptim(pEnemy(cyc))=aGetuplim(pEnemy(cyc))
 		If aRBodytim(cyc)=8 Or aLBodytim(cyc)=8
  		   pReady(pEnemy(cyc))=0
           randy=Rnd(0,5)
		   If pState(pEnemy(cyc))=5 And pHP(pEnemy(cyc))>5 And randy>0
			PositionEntity p(pEnemy(cyc)),pX#(cyc),pY#(pEnemy(cyc)),pZ#(cyc)
  			If aRBodytim(cyc)=8 Then MoveEntity p(pEnemy(cyc)),2,0,-12 Else MoveEntity p(pEnemy(cyc)),-2,0,-12
  			pX#(pEnemy(cyc))=EntityX(p(pEnemy(cyc)))
  			pZ#(pEnemy(cyc))=EntityZ(p(pEnemy(cyc)))
  			PlaySound sImpact4
  			pHealth(pEnemy(cyc))=pHealth(pEnemy(cyc))-(pStrength(cyc)+3)
  			pHP(pEnemy(cyc))=pHP(pEnemy(cyc))-pStrength(cyc)
			If pHP(pEnemy(cyc))=<0 Then pHP(pEnemy(cyc))=1
			pTiger(cyc)=pTiger(cyc)+1 : pTiger(pEnemy(cyc))=pTiger(pEnemy(cyc))-1
		   Else
		    If matchstate=1 And roundon=1 Then pBodysLanded#(cyc)=pBodysLanded#(cyc)+1
  			ahurt2tim(pEnemy(cyc))=0
  			pState(pEnemy(cyc))=20
			;cancel current anim
			aRHooktim(pEnemy(cyc))=aRHooklim(pEnemy(cyc)) : aLHooktim(pEnemy(cyc))=aLHooklim(pEnemy(cyc))
  			aRJabtim(pEnemy(cyc))=aRJablim(pEnemy(cyc)) : aLJabtim(pEnemy(cyc))=aLJablim(pEnemy(cyc))
			aRBodytim(pEnemy(cyc))=aRHooklim(pEnemy(cyc)) : aLBodytim(pEnemy(cyc))=aLBodylim(pEnemy(cyc)) 
  			Animate p(pEnemy(cyc)),3,1,7,1
  			PositionEntity p(pEnemy(cyc)),pX#(cyc),pY#(pEnemy(cyc)),pZ#(cyc)
  			If aRBodytim(cyc)=8 Then MoveEntity p(pEnemy(cyc)),2,0,-12 Else MoveEntity p(pEnemy(cyc)),-2,0,-12
  			pX#(pEnemy(cyc))=EntityX(p(pEnemy(cyc)))
  			pZ#(pEnemy(cyc))=EntityZ(p(pEnemy(cyc)))
  			PlaySound sImpact1
			randy=Rnd(0,20)
			If randy=0 And empty=0 Then PlaySound sCrowd2
		   	If randy=1 And empty=0 Then PlaySound sCrowd3
  			pHealth(pEnemy(cyc))=pHealth(pEnemy(cyc))-(pStrength(cyc)+3)
  			pHP(pEnemy(cyc))=pHP(pEnemy(cyc))-(pStrength(cyc)+3)
			If pHP(pEnemy(cyc))=<0 Then pHP(pEnemy(cyc))=1
			pTiger(cyc)=pTiger(cyc)+2 : pTiger(pEnemy(cyc))=pTiger(pEnemy(cyc))+2
			;pissed off!
			randy=Rnd(0,3)
			If randy=0 Then pBrawl(pEnemy(cyc))=1
		   EndIf
 		EndIf
	EndIf 
	EndIf;if not down
	;knock downs
	If pHP(cyc)=<0 And pDown(cyc)=0
  	 aFalltim(cyc)=0 : pReady(cyc)=0 : pDown(cyc)=1
	 pHP(cyc)=pHealth(cyc)-Rnd(1900,2400)
	 pDT(cyc)=pHP(cyc)-20
	 If roundon=1 Then pTKO(cyc)=pTKO(cyc)+1
	 If matchstate=1 And roundon=1 Then pKDowns(pEnemy(cyc))=pKDowns(pEnemy(cyc))+1
	 Animate p(cyc),3,0.3,11,1
	 If empty=0
	  randy=Rnd(0,1)
	  If randy=0 Then PlaySound sCrowd2 Else PlaySound sCrowd3 
 	 EndIf
     pTZ#(cyc)=pZ#(cyc) : pTX#(cyc)=pX#(cyc)
     ;take enemy down too
     randy=Rnd(0,30)
	 If randy=0
	  aFalltim(pEnemy(cyc))=0 : pReady(pEnemy(cyc))=0 : pDown(pEnemy(cyc))=1
	  pHP(pEnemy(cyc))=pHealth(pEnemy(cyc))-Rnd(1900,2400)
	  pDT(pEnemy(cyc))=pHP(pEnemy(cyc))-20
	  If roundon=1 Then pTKO(pEnemy(cyc))=pTKO(pEnemy(cyc))+1
	  If matchstate=1 And roundon=1 Then pKDowns(cyc)=pKDowns(cyc)+1
	  Animate p(pEnemy(cyc)),3,0.3,11,1
	  PlaySound sCrowd3 
	  pTZ#(pEnemy(cyc))=pZ#(pEnemy(cyc)) : pTX#(pEnemy(cyc))=pX#(pEnemy(cyc))
	 EndIf
	 ;miracle second wind
	 If randy=1 Then pHP(cyc)=0 : pHealth(cyc)=pHealth(cyc)+100
    EndIf

	;Check location
	If pState(1)=4
	 pX#(1)=-30.6 : pZ#(1)=96.8
	Else
	 If pX#(1)<lLeft Then pX#(1)=lLeft
	 If pX#(1)>lRight Then pX#(1)=lRight
	 If pZ#(1)>lTop Then pZ#(1)=lTop
	 If pZ#(1)<lBot Then pZ#(1)=lBot
	EndIf
	If pState(2)=4
	 pX#(2)=35 : pZ#(2)=39.4
	Else
	 If pX#(2)<lLeft Then pX#(2)=lLeft
	 If pX#(2)>lRight Then pX#(2)=lRight
	 If pZ#(2)>lTop Then pZ#(2)=lTop
	 If pZ#(2)<lBot Then pZ#(2)=lBot
	EndIf
	;body blocks
	If matchstate=0
	 If pX#(cyc)<pX#(pEnemy(cyc))+16 And pX#(cyc)>pX#(pEnemy(cyc))-16 And pZ#(cyc)<pZ#(pEnemy(cyc))+16 And pZ#(cyc)>pZ#(pEnemy(cyc))-16
		pX#(cyc)=pOldX#(cyc)
		pZ#(cyc)=pOldZ#(cyc)
	 EndIf
	Else
	 If pX#(cyc)<pX#(pEnemy(cyc))+5 And pX#(cyc)>pX#(pEnemy(cyc))-5 And pZ#(cyc)<pZ#(pEnemy(cyc))+5 And pZ#(cyc)>pZ#(pEnemy(cyc))-5 And pDown(1)=0 And pDown(2)=0
		pX#(cyc)=pOldX#(cyc)
		pZ#(cyc)=pOldZ#(cyc)
	 EndIf
	EndIf
	
	;check tiger
	randy=Rnd(0,10)
	If randy=0 Then pTiger(cyc)=pTiger(cyc)-1
	If pTiger(cyc)<0 Then pTiger(cyc)=0
	If pTiger(cyc)>100 Then pTiger(cyc)=100
	If pTiger(cyc)=>100 And pSpecial(cyc)=0 And pSpecial(pEnemy(cyc))=0 Then pSpecial(cyc)=1 : pTigertim(cyc)=350 : PlaySound sTiger : pSpecials(cyc)=pSpecials(cyc)+1
	If pSpecial(cyc)=1 Then pTiger(cyc)=100 : pTiger(pEnemy(cyc))=pTiger(pEnemy(cyc))-1
	pTigertim(cyc)=pTigertim(cyc)-1
	If pTigertim(cyc)<0 Then pTigertim(cyc)=0
	If pTigertim(cyc)=0 And pSpecial(cyc)=1 Then pTiger(cyc)=10 : pSpecial(cyc)=0

	;Display Player
	pY#(cyc)=lGround
	PositionEntity p(cyc),pX#(cyc),pY#(cyc),pZ#(cyc)
	If pDown(cyc)=0 Then PointEntity p(cyc),pFoc(cyc)

	;blood
	If optBlood=1
	 If ahurt3tim(cyc)<ahurt3lim(cyc)
	  For count=(cyc*10)-10 To ((cyc*10)-10)+no_particles
		ShowEntity particle(count)
		EntityColor  particle(count),Rnd(155,255),0,0
	 	PositionEntity  particle(count),Rnd(pX#(cyc)-splatter#,pX#(cyc)+splatter#),Rnd((pY#(cyc)+25)-splatter#,(pY#(cyc)+25)+splatter#),Rnd(pZ#(cyc)-splatter#,pZ#(cyc)+splatter#)
		RotateEntity  particle(count),Rnd(0,360),Rnd(0,360),Rnd(0,360)
	  Next
	 Else
	  For count=(cyc*10)-10 To ((cyc*10)-10)+no_particles
		HideEntity particle(count)
	  Next
	 EndIf
	EndIf
	
	If pScore(cyc)<0 Then pScore(cyc)=0

	;end control cycle
	Next
	;ccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccc

;SET CAMS
If KeyDown(2) 
 camtype=1
 camx#=pX#(1)+0 : camy#=pY#(1)+30 : camz#=pZ#(1)-34
 camxa#=24 : camya#=0 : camza#=0
EndIf 
If KeyDown(3) 
 camtype=3
 camx#=pX#(1)+0 : camy#=pY#(1)+30 : camz#=pZ#(1)-14
 camxa#=24 : camya#=0 : camza#=0
EndIf 
If KeyDown(4) 
 camtype=10
 camx#=pX#(1)+0 : camy#=pY#(1)+20 : camz#=pZ#(1)-35
 camxa#=0 : camya#=0 : camza#=0
EndIf
If KeyDown(5) 
 camtype=12
 camx#=pX#(1)+0 : camy#=pY#(1)+20 : camz#=pZ#(1)-25
 camxa#=0 : camya#=0 : camza#=0
EndIf
If KeyDown(6) Then camtype=5
If KeyDown(7) Then camtype=6
If KeyDown(8) Then camtype=7
If KeyDown(9) Then camtype=8
If KeyDown(10) Then camtype=9
If KeyDown(11) Then camtype=0
;Camera Control
If camtype=0
 If KeyDown(44) Then camx#=camx#-3 
 If KeyDown(46) Then camx#=camx#+3
 If KeyDown(31) Then camz#=camz#+3
 If KeyDown(45) Then camz#=camz#-3
 If KeyDown(16) Then camy#=camy#+3 
 If KeyDown(30) Then camy#=camy#-3
 If KeyDown(19) Then camxa#=camxa#-3
 If KeyDown(33) Then camxa#=camxa#+3
 If KeyDown(32) Then camya#=camya#+3
 If KeyDown(34) Then camya#=camya#-3
EndIf
;presets
If camtype=1
 tcamx#=pX#(1)+0 : tcamy#=pY#(1)+30 : tcamz#=pZ#(1)-34
 camxa#=24 : camya#=0 : camza#=0 
 If camx#<tcamx# Then camx#=camx#+0.3
 If camx#>tcamx# Then camx#=camx#-0.3
 If camy#<tcamy# Then camy#=camy#+0.3
 If camy#>tcamy# Then camy#=camy#-0.3
 If camz#<tcamz# Then camz#=camz#+0.3
 If camz#>tcamz# Then camz#=camz#-0.3
EndIf 
If camtype=2
 tcamx#=pX#(2)+0 : tcamy#=pY#(2)+30 : tcamz#=pZ#(2)-34
 camxa#=24 : camya#=0 : camza#=0 
 If camx#<tcamx# Then camx#=camx#+0.3
 If camx#>tcamx# Then camx#=camx#-0.3
 If camy#<tcamy# Then camy#=camy#+0.3
 If camy#>tcamy# Then camy#=camy#-0.3
 If camz#<tcamz# Then camz#=camz#+0.3
 If camz#>tcamz# Then camz#=camz#-0.3
EndIf 
If camtype=3
 tcamx#=pX#(1)+0 : tcamy#=pY#(1)+30 : tcamz#=pZ#(1)-14
 camxa#=24 : camya#=0 : camza#=0
 If camx#<tcamx# Then camx#=camx#+0.3
 If camx#>tcamx# Then camx#=camx#-0.3
 If camy#<tcamy# Then camy#=camy#+0.3
 If camy#>tcamy# Then camy#=camy#-0.3
 If camz#<tcamz# Then camz#=camz#+0.3
 If camz#>tcamz# Then camz#=camz#-0.3
EndIf  
If camtype=5
 camx#=-114 : camy#=111 : camz#=-62
 camxa#=27 : camya#=321 : camza#=0
EndIf 
If camtype=6
 camx#=pX#(1) : camy#=pY#(1)+20 : camz#=pZ#(1)
 camxa#=0 : camya#=0 : camza#=0
EndIf 
If camtype=7
 camx#=pX#(1) : camy#=80 : camz#=pZ#(1)
 camxa#=85 : camya#=0 : camza#=0
EndIf 
If camtype=8
 camx#=30 : camy#=30 : camz#=1
 camxa#=351 : camya#=24 : camza#=0
EndIf 
If camtype=9
 camx#=5 : camy#=85 : camz#=-24
 camxa#=27 : camya#=0 : camza#=0
EndIf 
If camtype=10
 tcamx#=pX#(1)+0 : tcamy#=pY#(1)+20 : tcamz#=pZ#(1)-35
 camxa#=0 : camya#=0 : camza#=0
 If camx#<tcamx# Then camx#=camx#+0.3
 If camx#>tcamx# Then camx#=camx#-0.3
 If camy#<tcamy# Then camy#=camy#+0.3
 If camy#>tcamy# Then camy#=camy#-0.3
 If camz#<tcamz# Then camz#=camz#+0.3
 If camz#>tcamz# Then camz#=camz#-0.3
EndIf
If camtype=11
 tcamx#=pX#(2)+0 : tcamy#=pY#(2)+20 : tcamz#=pZ#(2)-35
 camxa#=0 : camya#=0 : camza#=0
 If camx#<tcamx# Then camx#=camx#+0.3
 If camx#>tcamx# Then camx#=camx#-0.3
 If camy#<tcamy# Then camy#=camy#+0.3
 If camy#>tcamy# Then camy#=camy#-0.3
 If camz#<tcamz# Then camz#=camz#+0.3
 If camz#>tcamz# Then camz#=camz#-0.3
EndIf
If camtype=12
 tcamx#=pX#(1)+0 : tcamy#=pY#(1)+20 : tcamz#=pZ#(1)-25
 camxa#=0 : camya#=0 : camza#=0
 If camx#<tcamx# Then camx#=camx#+0.3
 If camx#>tcamx# Then camx#=camx#-0.3
 If camy#<tcamy# Then camy#=camy#+0.3
 If camy#>tcamy# Then camy#=camy#-0.3
 If camz#<tcamz# Then camz#=camz#+0.3
 If camz#>tcamz# Then camz#=camz#-0.3
EndIf
If camtype=13
 tcamx#=pX#(2)+0 : tcamy#=pY#(2)+20 : tcamz#=pZ#(2)-25
 camxa#=0 : camya#=0 : camza#=0
 If camx#<tcamx# Then camx#=camx#+0.3
 If camx#>tcamx# Then camx#=camx#-0.3
 If camy#<tcamy# Then camy#=camy#+0.3
 If camy#>tcamy# Then camy#=camy#-0.3
 If camz#<tcamz# Then camz#=camz#+0.3
 If camz#>tcamz# Then camz#=camz#-0.3
EndIf
;finalise
PositionEntity cam,camx#,camy#,camz#
RotateEntity cam,camxa#,camya#,camza#
If camtype=6 
 PositionEntity camfoc,pX#(2),pY#(2)+20,pZ#(2)
 PointEntity cam,camfoc
EndIf
If camtype=8
 PointEntity cam,p(1)
EndIf

;lights
If lighting=1
 lightr=Rnd(0,255) : lightg=Rnd(0,255) : lightb=Rnd(0,255)
Else
 lightr=255 : lightg=255 : lightb=255
EndIf
If pSpecial(1)=1 Or pSpecial(2)=1 
 lightr=255 : lightb=0 : lightg=Rnd(100,200)
EndIf
LightColor light,lightr,lightg,lightb
PointEntity light,p(1)

UpdateWorld
Next
If videon=1 Then CopyRect 200,80,256,256,0,0,0,TextureBuffer(texture)
RenderWorld tween

If matchtim>50
 SetFont font1
 Color 155,155,155
 Text 320,465,"Press ENTER to skip intros...",1,1
EndIf
SetFont font1
Color 255,255,255
If matchstate=1
 ;P1's display
 If pSpecial(1)=1 Then Color 255,Rnd(100,200),0 Else Color 205,205,205
 Text 30+(((1500+(100*pEndurance(2)))/10)/2),20,pName$(1),1,1
 Color 100,0,0
 Rect 30,30,(1500+(100*pEndurance(1)))/10,10,1
 Color 255-(pHealth(1)/10),0+(pHealth(1)/10),0
 Rect 30,30,pHealth(1)/10,10,1
 If pDown(1)=0
  Color 170,125,0
  Rect 30,40,((pEndurance(1)*20)+(pHealth(1)/4))/6,5,1
  If pHP(1)<25 Then Color Rnd(150,255),0,0 Else Color 255,180,0
  Rect 30,40,pHP(1)/6,5,1
 Else
  Color 100,0,0
  Rect 30,40,0-(pDT(1)/15),5,1
  Color Rnd(150,255),0,0
  Rect 30,40,(0-(pDT(1)/15))-(0-(pHP(1)/15)),5,1  
 EndIf
 ;P2's display
 If pSpecial(2)=1 Then Color 255,Rnd(100,200),0 Else Color 205,205,205
 Text 400+(((1500+(100*pEndurance(2)))/10)/2),20,pName$(2),1,1
 Color 100,0,0
 Rect 400,30,(1500+(100*pEndurance(2)))/10,10,1
 Color 255-(pHealth(2)/10),0+(pHealth(2)/10),0
 Rect 400,30,pHealth(2)/10,10,1
 If pDown(2)=0
  Color 170,125,0
  Rect 400,40,((pEndurance(2)*20)+(pHealth(2)/4))/6,5,1
  If pHP(2)<25 Then Color Rnd(150,255),0,0 Else Color 255,180,0
  Rect 400,40,pHP(2)/6,5,1
 Else
  Color 100,0,0
  Rect 400,40,0-(pDT(2)/15),5,1
  Color Rnd(150,255),0,0
  Rect 400,40,(0-(pDT(2)/15))-(0-(pHP(2)/15)),5,1  
 EndIf
EndIf
;round times
Color 155,155,155
If matchstate=1 And rules<>1
 If roundon=1
  If rules=0 Then Text 320,20,"Round "+round,1,1
  If rules=2 And round<5 Then Text 320,20,"Round "+round,1,1
  If rules=2 And round=5 Then Text 320,20,"Final Round",1,1
  If rSecs=0 
   Text 320,35,(3-rMins)+" : 00",1,1
  Else
   If (60-rSecs)<10
    Text 320,35,(2-rMins)+" : 0"+(60-rSecs),1,1
   Else
    Text 320,35,(2-rMins)+" : "+(60-rSecs),1,1
   EndIf
  EndIf
 Else
  Text 320,20,"Break Time",1,1
  Text 320,35,breaklim-breaktim,1,1
  SetFont font1
  Color 155,155,155
  Text 320,465,"BACKSPACE=Toggle Stats",1,1
 EndIf
EndIf
;down count
If roundon=1 And matchstate=1
 If pState(1)=3 Or pState(1)=8 
  SetFont font2
  Color 255,215,0
  Text 300,100,pCount(1),1,1
 EndIf
 If pState(2)=3 Or pState(2)=8  
  SetFont font2
  Color 255,215,0
  Text 340,100,pCount(2),1,1
 EndIf
EndIf
;getup!
SetFont font1
Color Rnd(150,250),0,0
If matchstate=1 And pDown(1)=1 And pControl(1)=0
 Text 30+(((1500+(100*pEndurance(1)))/10)/2),55,"Get Up!",1,1
EndIf
If matchstate=1 And pDown(2)=1 And pControl(2)=0
 Text 400+(((1500+(100*pEndurance(2)))/10)/2),55,"Get Up!",1,1
EndIf
If matchstate=1 And pDown(1)=1 And pControl(1)=1
 Text 30+(((1500+(100*pEndurance(1)))/10)/2),55,"Bash Your Keys!",1,1
EndIf
If matchstate=1 And pDown(2)=1 And pControl(2)=1
 Text 400+(((1500+(100*pEndurance(2)))/10)/2),55,"Bash Your Keys!",1,1
EndIf
If matchstate=1 And pDown(1)=1 And pControl(1)=2
 Text 30+(((1500+(100*pEndurance(1)))/10)/2),55,"Bash Your Buttons!",1,1
EndIf
If matchstate=1 And pDown(2)=1 And pControl(2)=2
 Text 400+(((1500+(100*pEndurance(2)))/10)/2),55,"Bash Your Buttons!",1,1
EndIf
;winner
If matchstate=2
 SetFont font2
 Color 0,Rnd(130,230),0
 Text 320,50,pName$(winner)+" Wins!",1,1
  If nChamp=1
   Color 255,Rnd(130,230),0
   Text 320,400,"New Champion!",1,1
  EndIf
  If pChar(1)=Champ Or pChar(2)=Champ
	DrawImage gBelt,320,350
  EndIf
 ;instr
 SetFont font1
 Color 155,155,155
 Text 320,465,"BACKSPACE=Toggle Stats, ENTER=Proceed",1,1
EndIf
If matchstate=0 And matchtim>720
 If pChar(1)=Champ Or pChar(2)=Champ
	SetFont font2
	Color 255,Rnd(130,230),0
 	Text 320,400,"Championship Match",1,1
	DrawImage gBelt,320,350
 EndIf
EndIf
;p1 stats 11111111111111111111111111111111111111111111111111111111111111111
If pHooksThrown#(1)>0 Or pBodysThrown#(1)>0 Or pBodysThrown#(1)>0
 pTotalAv#(1)=(pHooksLanded#(1)+pJabsLanded#(1)+pBodysLanded#(1))/(pHooksThrown#(1)+pJabsThrown#(1)+pBodysThrown#(1))
 pTotalPer#(1)=pTotalAv#(1)*100
EndIf
pScore(1)=((pKDowns(1)*50)+(pHooksLanded#(1)*3)+(pJabsLanded#(1)*1)+(pBodysLanded#(1)*3)+(Int(pTotalPer#(1))*5)) - (((pHooksThrown#(1)-pHooksLanded#(1))*3)+((pJabsThrown#(1)-pJabsLanded#(1))*1)+((pBodysThrown#(1)-pBodysLanded#(1))*3))
If pScore(1)<0 Then pScore(1)=0
If showstats=1
SetFont font1
Color 255,255,255
Text 20,145,"Knock Downs: "+pKDowns(1)
Text 20,165,"Adrenaline Rushes: "+pSpecials(1)
Text 20,185,"Hooks Thrown: "+Int(pHooksThrown#(1))
Text 20,200,"Hooks Landed: "+Int(pHooksLanded#(1))
If pHooksThrown#(1)>0
 pHookAv#(1)=pHooksLanded#(1)/pHooksThrown#(1)
 pHookPer#(1)=pHookAv#(1)*100
 Text 20,215,"Hook Rate: "+Int(pHookPer#(1))+"%"
EndIf
Text 20,235,"Jabs Thrown: "+Int(pJabsThrown#(1))
Text 20,250,"Jabs Landed: "+Int(pJabsLanded#(1))
If pJabsThrown#(1)>0
 pJabAv#(1)=pJabsLanded#(1)/pJabsThrown#(1)
 pJabPer#(1)=pJabAv#(1)*hundred#
 Text 20,265,"Jab Rate: "+Int(pJabPer#(1))+"%"
EndIf
Text 20,285,"Bodies Thrown: "+Int(pBodysThrown#(1))
Text 20,300,"Bodies Landed: "+Int(pBodysLanded#(1))
If pBodysThrown#(1)>0
 pBodyAv#(1)=pBodysLanded#(1)/pBodysThrown#(1)
 pBodyPer#(1)=pBodyAv#(1)*100
 Text 20,315,"Body Rate: "+Int(pBodyPer#(1))+"%"
EndIf
Text 20,335,"Total Thrown: "+Int((pHooksThrown#(1)+pJabsThrown#(1)+pBodysThrown#(1)))
Text 20,350,"Total Landed: "+Int((pHooksLanded#(1)+pJabsLanded#(1)+pBodysLanded#(1)))
Text 20,365,"Hit Rate: "+Int(pTotalPer#(1))+"%"
Text 20,385,"Fight Score: "+pScore(1)
EndIf;if keydown
;p2 stats 2222222222222222222222222222222222222222222222222222222222
If pHooksThrown#(2)>0 Or pBodysThrown#(2)>0 Or pBodysThrown#(2)>0
 pTotalAv#(2)=(pHooksLanded#(2)+pJabsLanded#(2)+pBodysLanded#(2))/(pHooksThrown#(2)+pJabsThrown#(2)+pBodysThrown#(2))
 pTotalPer#(2)=pTotalAv#(2)*100
EndIf
pScore(2)=((pKDowns(2)*50)+(pHooksLanded#(2)*3)+(pJabsLanded#(2)*1)+(pBodysLanded#(2)*3)+(Int(pTotalPer#(2))*5)) - (((pHooksThrown#(2)-pHooksLanded#(2))*3)+((pJabsThrown#(2)-pJabsLanded#(2))*1)+((pBodysThrown#(2)-pBodysLanded#(2))*3))
If pScore(2)<0 Then pScore(2)=0
If showstats=1
SetFont font1
Color 255,255,255
Text 490,145,"Knock Downs: "+pKDowns(2)
Text 490,165,"Adrenaline Rushes: "+pSpecials(2)
Text 490,185,"Hooks Thrown: "+Int(pHooksThrown#(2))
Text 490,200,"Hooks Landed: "+Int(pHooksLanded#(2))
If pHooksThrown#(2)>0
 pHookAv#(2)=pHooksLanded#(2)/pHooksThrown#(2)
 pHookPer#(2)=pHookAv#(2)*100
 Text 490,215,"Hook Rate: "+Int(pHookPer#(2))+"%"
EndIf
Text 490,235,"Jabs Thrown: "+Int(pJabsThrown#(2))
Text 490,250,"Jabs Landed: "+Int(pJabsLanded#(2))
If pJabsThrown#(2)>0
 pJabAv#(2)=pJabsLanded#(2)/pJabsThrown#(2)
 pJabPer#(2)=pJabAv#(2)*hundred#
 Text 490,265,"Jab Rate: "+Int(pJabPer#(2))+"%"
EndIf
Text 490,285,"Bodies Thrown: "+Int(pBodysThrown#(2))
Text 490,300,"Bodies Landed: "+Int(pBodysLanded#(2))
If pBodysThrown#(2)>0
 pBodyAv#(2)=pBodysLanded#(2)/pBodysThrown#(2)
 pBodyPer#(2)=pBodyAv#(2)*100
 Text 490,315,"Body Rate: "+Int(pBodyPer#(2))+"%"
EndIf
Text 490,335,"Total Thrown: "+Int((pHooksThrown#(2)+pJabsThrown#(2)+pBodysThrown#(2)))
Text 490,350,"Total Landed: "+Int((pHooksLanded#(2)+pJabsLanded#(2)+pBodysLanded#(2)))
Text 490,365,"Hit Rate: "+Int(pTotalPer#(2))+"%"
Text 490,385,"Fight Score: "+pScore(2)
EndIf;if keydown
;in game display
If rules=2 And matchstate=1
 SetFont font3
 If pScore(1)>pScore(2) Then Color 255,185,0 Else Color 255,0,0
 Text 30+(((1500+(100*pEndurance(1)))/10)/2),75,pScore(1),1,1
 If pScore(2)>pScore(1) Then Color 255,185,0 Else Color 255,0,0
 Text 400+(((1500+(100*pEndurance(2)))/10)/2),75,pScore(2),1,1
EndIf

Flip
;small screenshot (F11)
If KeyHit(87)   
 screenshot = CreateImage(320,240)
 GrabImage screenshot,320,240
 tmp = MilliSecs()/10
 SaveImage(screenshot,"screen" + tmp + ".bmp")
EndIf
;big screenshot (F12)
If KeyHit(88)    
 screenshot = CreateImage(640,480)
 GrabImage screenshot,320,240
 tmp = MilliSecs()/10
 SaveImage(screenshot,"screen" + tmp + ".bmp")
EndIf

Wend
StopChannel chCrowd
FreeEntity p(1)
FreeEntity p(2)
FreeEntity light
FreeEntity set
FreeEntity cam
FreeTexture p1tex
FreeTexture p2tex
FreeTexture arenatex
If optBlood=1
 For count=0 To no_particles*2
	FreeEntity particle(count)
 Next
EndIf
If go=1
	If game=1
	 If fight=1 Then progress=progress+1
	 If fight=2 Then progress=progress+1
	 If fight=3 And winner=1 Then progress=progress+1
	 If fight=4 Then progress=progress+1
	 If fight=5 And winner=1 Then progress=progress+1
	 If fight=6 And winner=1 Then progress=progress+1
	 If fight=7 Then progress=progress+1
	 If fight=8 Then progress=progress+1
	 If fight=9 And winner=1 Then progress=progress+1
	 If fight=10 And winner=1 Then progress=progress+1
	 If fight=11 And winner=1 Then progress=progress+1
	 If fight=12 Then progress=progress+1
	 If fight=13 And winner=1 Then progress=progress+1
	 If fight=14 Then progress=progress+1
	 If fight=15 And winner=1 Then progress=progress+1
	 fileout=WriteFile("data/data.dat")
	 WriteInt fileout,Champ
	 WriteInt fileout,progress
	 WriteInt fileout,no_chars
	 CloseFile(fileout)
	 Movie()
	Else
	 Char()
	EndIf
Else
	Titles()
EndIf
End Function 

End