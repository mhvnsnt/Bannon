;-------------------------------------------------------------------------
;//////////////////////////// THE MDICKIE SHOW ///////////////////////////
;-------------------------------------------------------------------------
;~~~~~~~~~~~~~~~~~~~~~ Copyright © Mat Dickie 2003 ~~~~~~~~~~~~~~~~~~~~~~~
;~~~~~~~~~~ This program may not be re-released under any other ~~~~~~~~~~
;~~~~~~~ identity or sold commercially without express permission. ~~~~~~~
;~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

AppTitle "The MDickie Show"
Graphics3D 800,600,16,1
AutoMidHandle True
SeedRnd(MilliSecs()) 
SetBuffer BackBuffer()                   
Global chSong
Global sSong=LoadSound("sfx/theme.wav")

;FONTS
Global font1=LoadFont("helvetica",15,1,0,0)
Global font2=LoadFont("helvetica",20,1,0,0)
Global font3=LoadFont("helvetica",28,1,0,0)
Global font4=LoadFont("helvetica",36,1,0,0)
;menu FX
Global sMenuBrowse=LoadSound("sfx/menu1.wav")
Global sMenuSelect=LoadSound("sfx/menu2.wav")
Global sMenuGo=LoadSound("sfx/menu3.wav")
Global sMenuBack=LoadSound("sfx/menu4.wav")
;initial includes
Include "values.bb"
LoadTextures()
Include "create.bb"

;////////////////////////// INTRO /////////////////////////////////////
Dim sIntroLine(4),chIntroLine(4)
Intro()
Function Intro()
;material
sCrowdLoop=LoadSound("sfx/crowd_loop.wav")
sCrowd6=LoadSound("sfx/crowd_yay.wav")
sCrowd7=LoadSound("sfx/crowd_excite.wav")
sCrowd10=LoadSound("sfx/crowd_clap.wav")
sIntroSwing=LoadSound("sfx/swing.wav")
sSmash=LoadSound("sfx/smash_metal.wav")
sIntroPain=LoadSound("sfx/pain3.wav")
SoundVolume sCrowd6,0.5
SoundVolume sCrowd7,0.5
SoundVolume sCrowd10,0.5
;load crowd
LoopSound sCrowdLoop
chCrowdLoop=PlaySound(sCrowdLoop)
ChannelVolume chCrowdLoop,0.25
;camera
camPivot=CreatePivot()
cam=CreateCamera()
CameraViewport cam,0,0,GraphicsWidth(),GraphicsHeight()
camX#=0 : camZ#=60 : camY#=35
camType=17 : camFoc=1 : camSpeed#=1
PositionEntity cam,camX#,camY#,camZ#
CameraFogMode cam,1
CameraFogColor cam,255,190,100 
AmbientLight 0,0,0 : amb#=0
introLight=CreateLight()
;studio
studio=LoadAnimMesh("world/studio/studio.3ds")
vidScreen=FindChild(studio,"Screen")
EntityOrder studio,9
EntityTexture vidScreen,tVideo(1)
EntityColor FindChild(studio,"Ceiling"),155,155,155
;chairs
For cyc=1 To 2
 i(cyc)=LoadAnimMesh("items/armchair.3ds")
 ScaleEntity i(cyc),.4,.4,.4
 For count=1 To CountChildren(i(cyc))
  EntityColor GetChild(i(cyc),count),210,200,150
 Next
 EntityColor FindChild(i(cyc),"ChamferBox"),220,210,160
 If cyc=1 Then PositionEntity i(cyc),-30,28.5,120 
 If cyc=2 Then PositionEntity i(cyc),30,28.5,120 
 RotateEntity i(cyc),0,180,0
Next
;statue
i(3)=LoadAnimMesh("items/intro_model.3ds")
ScaleEntity i(3),.3,.3,.3
PositionEntity i(3),-30,135,115 
;RotateEntity i(3),0,0,15
;load char data
filein=ReadFile("data/chars.dat")
 no_chars=ReadInt(filein)
CloseFile(filein)
LoadChars()
;guests
pChar(1)=4 : pChar(2)=8
For cyc=1 To 2
 p(cyc)=LoadAnimMesh("model/bodies/body"+charModel(pChar(cyc))+".3ds");0
 LoadAnimSeq(p(cyc),"model/sequences/sitting.3ds") ;1
 ExtractAnimSeq(p(cyc),  0, 40,1) ;2
 ExtractAnimSeq(p(cyc),305,355,1) ;3
 ExtractAnimSeq(p(cyc),730,770,1) ;4
 ScaleEntity p(cyc),.4,.4,.4
 Animate p(cyc),1,Rnd(0.05,0.2),2,0
 EntityOrder p(cyc),8
 ;texturing
 GetLimbs(cyc)
 For limber=1 To 18
  EntityTexture pLimb(cyc,limber),tex(charTex(pChar(cyc),limber)),0,1
  EntityColor pLimb(cyc,limber),charTexR(pChar(cyc),limber),charTexG(pChar(cyc),limber),charTexB(pChar(cyc),limber)
  If charTex(pChar(cyc),limber)=0 Then EntityAlpha pLimb(cyc,limber),0 Else EntityAlpha pLimb(cyc,limber),1
 Next 
 For count=19 To no_weapLimbs
  HideEntity pLimb(cyc,count)
 Next
 GetAccessories(cyc,pChar(cyc))
 If cyc=1 Then pX#(cyc)=-30 : pY#(cyc)=28.5 : pZ#(cyc)=120 
 If cyc=2 Then pX#(cyc)=30 : pY#(cyc)=28.5 : pZ#(cyc)=120 
 PositionEntity p(cyc),pX#(cyc),pY#(cyc),pZ#(cyc)
 RotateEntity p(cyc),0,180,0
 pDefSpeed#(cyc)=0.5
Next
;script
filein=ReadFile("data/config.dat")
 void=ReadInt(filein)
 void=ReadInt(filein)
 void=ReadInt(filein)
 void=ReadInt(filein)
 void=ReadInt(filein)
 void=ReadInt(filein)
 c=ReadInt(filein) : c=1 ;FORCED CENSOR
CloseFile(filein)
sIntroLine(1)=LoadSound("speech/"+textCensor$(c)+"/intro/ConvA.wav")
sIntroLine(2)=LoadSound("speech/"+textCensor$(c)+"/intro/ConvB.wav")
sIntroLine(3)=LoadSound("speech/"+textCensor$(c)+"/intro/ConvC.wav")
sIntroJingle=LoadSound("sfx/jingle.wav")
chIntroJingle=PlaySound(sIntroJingle)
jingleVol#=1
ChannelVolume chIntroJingle,jingleVol#
;init
matchstate=2 : promoStage=1 : no_plays=2
For count=1 To 4
 played(count)=0
Next
;frame rating
period=1000/30
time=MilliSecs()-period
go=0 : gotim=0 : falltim=200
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
	If gotim>20 And keytim=0
	 If KeyDown(1) Or KeyDown(28) Or KeyDown(2) Or KeyDown(3) Or JoyDown(1)
	  keytim=5
	  For count=1 To 4
	   If ChannelPlaying(chIntroLine(count))>0 Then StopChannel chIntroLine(count)
	  Next
	  If promoStage=>4 Or KeyDown(1) Then go=1
	 EndIf
	EndIf
	
	;run through lines 
	promoDelay=promoDelay-1 
	If promoDelay<1 Then promoDelay=0
    For count=1 To 3
     If promoDelay=0 And promoStage=count And gotim>65
      If count=1 Or count=3 Then actor=1 Else actor=2
      If played(count)=0
       chIntroLine(count)=PlaySound(sIntroLine(count))
       camFoc=actor : camType=17 : played(count)=1
       Animate p(actor),1,Rnd(0.2,0.4),3,10
      EndIf
      If actor=1 Then ChannelPan chIntroLine(count),0.75
      If actor=2 Then ChannelPan chIntroLine(count),-0.75
      pSpeaking(actor)=1 
      If ChannelPlaying(chIntroLine(count))=0
       pSpeaking(actor)=0 : pSpeak(actor)=1 : promoStage=promoStage+1 : promoDelay=10
       Animate p(actor),1,Rnd(0.1,0.3),2,10
       If promoStage=2 Then PlaySound sCrowd6
       If promoStage=3 Then PlaySound sCrowd10
       If promoStage=4 Then PlaySound sCrowd6 : falltim=0 : pDefSpeed#(1)=0.2
      EndIf
     EndIf
    Next
    ;expressions
    For cyc=1 To 2
	 If pSpeaking(cyc)=1
	  randy=Rnd(0,2)
	  If randy=0 Then pSpeak(cyc)=Rnd(-1,3)
	  If pSpeak(cyc)<0 Then pSpeak(cyc)=0
	  EntityTexture pLimb(cyc,1),tSpeak(pSpeak(cyc)),0,4
	 EndIf
	 If pSpeaking(cyc)=0 And pSpeak(cyc)>0 Then pSpeak(cyc)=0 : EntityTexture pLimb(cyc,1),tSpeak(0),0,4
	Next
	
	;herecles
	If falltim<200 Then falltim=falltim+1
	If falltim=1 Then PositionEntity i(3),-30,35,115 : Animate i(3),3,1
	If falltim=5 Then SoundPitch sIntroSwing,17000 : PlaySound sIntroSwing
	If falltim=15 Then camType=4
	If falltim=30 Then SoundPitch sSmash,18500 : PlaySound sSmash : PlaySound sIntroPain : PlaySound sCrowd7 : Animate p(1),3,0.5,4,5
	If promoStage=4 And falltim>110 Then go=1
	
	;fade in
	jingleVol#=jingleVol#-0.006
	If jingleVol#<0 Then jingleVol#=0  
    ChannelVolume chIntroJingle,jingleVol#
	If amb#<180 Then amb#=amb#+1.5
	AmbientLight amb#,amb#,amb#
	LightColor introLight,amb#,amb#,amb#
	Camera()
	
UpdateWorld
Next
RenderWorld 1

;DISPLAY
;loading
If go=1
 SetFont font3
 Outline("Loading",400,480,100,50,0,255,155,0)
 SetFont font2
 Outline("Please wait...",400,505,70,70,0,240,240,240)
EndIf

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()

Wend
PlaySound sMenuGo
StopChannel chCrowdLoop
StopChannel chIntroJingle
FreeSound sCrowdLoop
FreeSound sIntroJingle
FreeSound sCrowd6
FreeSound sCrowd7
FreeSound sCrowd10
FreeSound sIntroSwing
FreeSound sSmash
FreeSound sIntroPain
FreeEntity studio
FreeEntity introLight
FreeEntity cam
For cyc=1 To 2
 FreeEntity p(cyc)
Next
For cyc=1 To 3
 FreeEntity i(cyc)
Next
For count=1 To 3
 If ChannelPlaying(chIntroLine(count))>0 Then StopChannel chIntroLine(count) 
Next
End Function

;start theme
LoopSound sSong
chSong=PlaySound(sSong)

;INCLUDES
LoadImages()
LoadSounds()
LoadItems()
LoadWeapons()
Include "menus.bb"
Include "anims.bb"
Include "promos.bb"
Include "moves.bb"

;READ SAVED DATA
RestoreData()

;------------ MAIN LOOP (Destiny Provider) -----------------
Global screen=1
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
 If screen=10 Then ArenaSetup()
 If screen=11 Then Newspaper()
 If screen=12 Then SlotSelect()
 If screen=13 Then NextUp()
 If screen=14 Then RedefinePad()
 If screen=15 Then Outro()
Until screen=0
End 

;////////////////////// 3. MAIN /////////////////////////////
Function Main()
;LOADING
If optRes<>2
 ;ChannelVolume chSong,0.3
 ;PlaySound sWarning
 If optRes=0 Then Graphics3D 320,240,16,1
 If optRes=1 Then Graphics3D 640,480,16,1
 If optRes=3 Then Graphics3D 1024,768,16,1
 If optRes=4 Then Graphics3D 1280,1024,16,1
 LoadImages()
 LoadTextures()
 LoadPhotos()
 LoadWeapons()
EndIf
Loading(0)
SetFont font1 : Color 255,255,255
Text rX#(400),rY#(510),"Decorating studio...",1,15
Flip
;init crowd
;ChannelVolume chSong,1
LoopSound sCrowd(1)
chCrowd=PlaySound(sCrowd(1))
ChannelVolume chCrowd,0.3
vCrowd#=1.0 : vTCrowd#=0.5 
pCrowd#=8000 : pTCrowd#=8500 
;CAMERAS & LIGHTS
dummy=CreatePivot()
camPivot=CreatePivot()
cam=CreateCamera()
CameraViewport cam,0,0,GraphicsWidth(),GraphicsHeight()
camX#=0 : camZ#=160 : camY#=35
camType=12 : camFoc=1 : camSpeed#=1
PositionEntity cam,camX#,camY#,camZ#
camTemper=0 : camTempFoc=0
;atmosphere
CameraFogMode cam,1
If optAtmos=0 Then CameraFogColor cam,255,190,100 : lightAmbR=180 : lightAmbG=180 : lightAmbB=175 : arenaOutside=0 ;normal 
If optAtmos=1 Then CameraFogColor cam,255,190,100 : lightAmbR=180 : lightAmbG=180 : lightAmbB=175 : arenaOutside=1 ;outdoor (day)
If optAtmos=2 Then CameraFogColor cam,220,100,10 : lightAmbR=140 : lightAmbG=130 : lightAmbB=100 : arenaOutside=1 ;outdoor (dusk)
If optAtmos=3 Then CameraFogColor cam,60,60,100 : lightAmbR=100 : lightAmbG=130 : lightAmbB=200 : arenaOutside=1 ;outdoor (night)
If optAtmos=4 Then CameraFogColor cam,255,210,150 : lightAmbR=255 : lightAmbG=245 : lightAmbB=220 : arenaOutside=0 ;cartoon
If optAtmos=5 Then CameraFogColor cam,80,80,120 : lightAmbR=110 : lightAmbG=100 : lightAmbB=130 : arenaOutside=0 ;dark
If optAtmos=6 Then CameraFogColor cam,190,50,50 : lightAmbR=220 : lightAmbG=150 : lightAmbB=150 : arenaOutside=0 ;red
If optAtmos=7 Then CameraFogColor cam,100,200,100 : lightAmbR=180 : lightAmbG=220 : lightAmbB=180 : arenaOutside=0 ;greens
If optAtmos=8 Then CameraFogColor cam,150,50,180 : lightAmbR=180 : lightAmbG=180 : lightAmbB=220 : arenaOutside=0 ;blue
If optAtmos=9 Then CameraFogColor cam,200,0,200 : lightAmbR=200 : lightAmbG=0 : lightAmbB=200 : arenaOutside=0 ;disco
If optAtmos=10 Then CameraFogColor cam,Rnd(20,255),Rnd(20,255),Rnd(20,255) : lightAmbR=Rnd(20,255) : lightAmbG=Rnd(20,255) : lightAmbB=Rnd(20,255) : arenaOutside=0 ;random!
If arenaOutside=1 Then CameraFogRange cam,300,700 : CameraRange cam,1,2000 Else CameraFogRange cam,150,450 : CameraRange cam,1,1000
AmbientLight lightAmbR,lightAmbG,lightAmbB
light=CreateLight(1)
lightPivot=CreatePivot()
PositionEntity light,0,100,0
If optAtmos=3 Or optAtmos=5 Then LightColor light,120,120,120 : PositionEntity lightPivot,0,15,0 Else LightColor light,200,200,200 : PositionEntity lightPivot,0,25,-200
PointEntity light,lightPivot
If optAtmos=10 ;random bulb!
 LightColor light,Rnd(20,255),Rnd(20,255),Rnd(20,255)
 PositionEntity light,Rnd(-100,100),Rnd(10,100),Rnd(-100,100)
 PositionEntity lightPivot,0,50,0
 PointEntity light,lightPivot
EndIf

;WORLD
arenaGround=Rnd(1,7) : arenaWall=Rnd(1,8) : arenaStage=Rnd(1,2)
arena=LoadAnimMesh("world/studio/studio.3ds")
RotateEntity arena,0,0,0
EntityOrder arena,9
;specific
vidScreen=FindChild(arena,"Screen")
vid=1 : oldVid=0
EntityColor FindChild(arena,"Ceiling"),155,155,155
EntityAlpha FindChild(arena,"Curtain"),0.75
;crowd
EntityTexture FindChild(arena,"crowder01"),tCrowder
EntityTexture FindChild(arena,"crowder02"),tCrowder
EntityTexture FindChild(arena,"crowder03"),tCrowder
If optCrowd=0 
 HideEntity FindChild(arena,"Crowd")
 HideEntity FindChild(arena,"crowder01")
 HideEntity FindChild(arena,"crowder02")
 HideEntity FindChild(arena,"crowder03")
EndIf
;get decoration
If stage=1 Then arenaWall=1 : arenaGround=1 : arenaStage=1
If stage=2 Then arenaWall=2 : arenaGround=2 : arenaStage=2
If stage=3 Then arenaWall=3 : arenaGround=6 : arenaStage=1
If stage=4 Then arenaWall=4 : arenaGround=4 : arenaStage=2
If stage=5 Then arenaWall=5 : arenaGround=5 : arenaStage=1
If stage=6 Then arenaWall=6 : arenaGround=3 : arenaStage=1
If stage=7 Then arenaWall=7 : arenaGround=6 : arenaStage=2
If stage=8 Then arenaWall=8 : arenaGround=7 : arenaStage=2
;apply decoration
EntityTexture FindChild(arena,"Floor"),tGround(arenaGround)
EntityColor FindChild(arena,"Barrier"),100,100,100
For count=1 To 9
 EntityTexture FindChild(arena,"Wall0"+count),tWall(arenaWall)
Next
EntityTexture FindChild(arena,"Ceiling"),tWall(arenaWall)
EntityTexture FindChild(arena,"BackWall"),tWall(arenaWall)
EntityAlpha FindChild(arena,"Window"),0.3 
EntityTexture FindChild(arena,"Stage"),tStage(arenaStage)
If arenaOutside=0
 HideEntity FindChild(arena,"BackWall")
 HideEntity FindChild(arena,"Window")
EndIf
;world data
GetWorldBlocks()
;reset ghosting
For count=1 To 10
 Ghosted(count)=0
Next
;SKY
If arenaOutside=1
 For count=6 To 9
  HideEntity FindChild(arena,"Wall0"+count)
 Next
 HideEntity FindChild(arena,"Wall01")
 HideEntity FindChild(arena,"Wall05")
 HideEntity FindChild(arena,"Ceiling")
 sky=CreateSphere()
 If optAtmos=3 Then EntityTexture sky,tSkyNight,0,1 Else EntityTexture sky,tSkyDay,0,1
 PositionEntity sky,0,0,50
 ScaleEntity sky,-700,-600,-700
 EntityOrder sky,10
EndIf
;CAGE
If optCage=1
 cage=LoadAnimMesh("world/cage/cage.3ds")
 EntityTexture FindChild(cage,"Cage"),tCage
 cageX#=0 : cageY#=0 : cageZ#=0 : cagetim=100
EndIf
;arena shot on video
tVideo(3)=LoadTexture("world/shots/stage"+stage+".jpg")

;iiiiiiiiiiiiiii ITEMS iiiiiiiiiiiiiiiiiiiiiiiiii
rotor=-1
no_items=no_items+4 ;account for essentials
If no_items>itemLim Then no_items=itemLim
randy=Rnd(0,5) : backer=0
If randy=<2 Then backer=7
If randy=3 Or randy=4 Then backer=18
If randy=5 Then backer=12
If no_items>0
For cyc=1 To no_items
 Loading(0)
 SetFont font1 : Color 255,255,255
 Text rX#(400),rY#(510),"Placing items...",1,1
 Flip
 ;selection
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
 ;compulsaries
 If cyc=<2 And arenaOutside=0 Then iType(cyc)=0 ;walls
 If cyc>2 And cyc=<2+no_guests Then iType(cyc)=2 ;chairs
 If cyc=3+no_guests Or cyc=4+no_guests Then iType(cyc)=backer ;plants
 ;generate
 i(cyc)=LoadAnimMesh(iDir$(iType(cyc))+".3ds")
 LoadAnimSeq i(cyc),iDir$(iType(cyc))+"_debris.3ds"
 If iType(cyc)>0 Then ScaleEntity i(cyc),.4,.4,.4
 ;special texturing
 If iType(cyc)=0 ;wall
  For count=1 To CountChildren(i(cyc))
   EntityTexture GetChild(i(cyc),count),tWall(arenaWall)
  Next
 EndIf
 If iType(cyc)=2 ;armchair
  ;r=Rnd(20,200) : g=Rnd(20,200) : b=Rnd(20,200)
  ;r=160 : g=130 : b=90
  r=210 : g=200 : b=150
  ;r=20 : g=20 : b=20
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
   EntityTexture FindChild(i(cyc),"Face"+count),tCage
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
 ;find logical location
 iteration=0
 Repeat
  conflict=0
  If itemLayout=0 Or itemLayout=5 Then iX#(cyc)=Rnd(wEast#,wWest#) : iZ#(cyc)=Rnd(wSouth#,wNorth#)
  If itemLayout=1 Then iX#(cyc)=Rnd(-105,105) : iZ#(cyc)=Rnd(70,170)
  If itemLayout=2 Then iX#(cyc)=Rnd(-105,105) : iZ#(cyc)=Rnd(200,350)
  If itemLayout=3 Or (itemLayout=5 And iStandard(iType(cyc))=0)
   randy=Rnd(0,1)
   If randy=0 Then iX#(cyc)=Rnd(-280,-120) : iZ#(cyc)=Rnd(80,350)
   If randy=1 Then iX#(cyc)=Rnd(120,280) : iZ#(cyc)=Rnd(80,350)
  EndIf
  If itemLayout=4 Then iX#(cyc)=Rnd(-280,280) : iZ#(cyc)=Rnd(-20,55)
  For v=1 To no_blocks
	If iX#(cyc)<wBlockX2#(v) And iX#(cyc)>wBlockX1#(v) And iZ#(cyc)<wBlockZ2#(v) And iZ#(cyc)>wBlockZ1#(v) And wBlockY2#(v)>30 And v<>2 Then conflict=1
  Next
  For v=1 To cyc
   If iX#(cyc)<iX#(v)+iDimX#(iType(v)) And iX#(cyc)>iX#(v)-iDimX#(iType(v)) And iZ#(cyc)<iZ#(v)+iDimZ#(iType(v)) And iZ#(cyc)>iZ#(v)-iDimZ#(iType(v)) And cyc<>v Then conflict=1
  Next
  If itemLayout<>1 And iX#(cyc)<115 And iX#(cyc)>-115 And iZ#(cyc)<185 And iZ#(cyc)>65 Then conflict=1
  iteration=iteration+1
  If iteration>10000 Then conflict=0
 Until conflict=0
 iY#(cyc)=wGround#
 If iX#(cyc)>-118 And iX#(cyc)<117 And iZ#(cyc)>65 And iZ#(cyc)<355 Then iY#(cyc)=wStage#
 iA#(cyc)=Rnd(0,360) : iState(cyc)=0 : iCarrier(cyc)=0 : iBurning(cyc)=0
 ;place standards
 If cyc=1 And arenaOutside=0 Then iX#(cyc)=-202.78 : iZ#(cyc)=67.6 : iY#(cyc)=wGround# : iA#(cyc)=0 ;wall
 If cyc=2 And arenaOutside=0 Then iX#(cyc)=199.75 : iZ#(cyc)=67.6 : iY#(cyc)=wGround# : iA#(cyc)=0 ;wall
 If cyc=3 Then iX#(cyc)=-30 : iZ#(cyc)=120 : iY#(cyc)=wStage# : iA#(cyc)=180 ;chair
 If cyc=4 Then iX#(cyc)=30 : iZ#(cyc)=120 : iY#(cyc)=wStage# : iA#(cyc)=180 ;chair
 If cyc=5 And no_guests=>3 Then iX#(cyc)=-57 : iZ#(cyc)=115 : iY#(cyc)=wStage# : iA#(cyc)=200 ;chair
 If cyc=6 And no_guests=4 Then iX#(cyc)=57 : iZ#(cyc)=115 : iY#(cyc)=wStage# : iA#(cyc)=160 ;chair
 If cyc=3+no_guests And backer<>12 Then iX#(cyc)=-95 : iZ#(cyc)=170 : iY#(cyc)=wStage# : iA#(cyc)=0 ;plant
 If cyc=4+no_guests And backer<>12 Then iX#(cyc)=95 : iZ#(cyc)=170 : iY#(cyc)=wStage# : iA#(cyc)=0 ;plant
 If cyc=3+no_guests And backer=12 Then iX#(cyc)=-80 : iZ#(cyc)=170 : iY#(cyc)=wStage# : iA#(cyc)=0 ;nmdickie logo
 If cyc=4+no_guests And backer=12 Then iX#(cyc)=80 : iZ#(cyc)=170 : iY#(cyc)=wStage# : iA#(cyc)=0 ;md logo
Next
EndIf

;wwwwwwwwwwwwwwwwwwwwwwww WEAPONS wwwwwwwwwwwwwwwwwwwwwwwww
rotor=0
If (promoWeapA(promo)>0 Or promoWeapB(promo)>0) And no_weaps<3 Then no_weaps=3
If no_weaps>weapLim Then no_weaps=weapLim
If no_weaps>0
For cyc=1 To no_weaps
 Loading(0)
 SetFont font1 : Color 255,255,255
 Text rX#(400),rY#(510),"Placing weapons...",1,1
 Flip
 ;selection
 If weapSelection=0 Or weapSelection=weaps_available+2 Then weapType(cyc)=Rnd(1,weaps_available) Else weapType(cyc)=weapSelection
 If weapSelection=weaps_available+1 ;one of each
  rotor=rotor+1
  If rotor>weaps_available Then rotor=1
  weapType(cyc)=rotor
 EndIf
 randy=Rnd(0,1)
 If randy=0 And weapSelection=weaps_available+2 And weapStandard(weapType(cyc))=0
  Repeat 
   weapType(cyc)=Rnd(1,weaps_available)
  Until weapStandard(weapType(cyc))=1
 EndIf
 ;essentials
 If promo>0
  If cyc=1 Then weapType(cyc)=6
  If cyc=2 And promoWeapA(promo)>0 Then weapType(cyc)=promoWeapA(promo)
  If cyc=3 And promoWeapB(promo)>0 Then weapType(cyc)=promoWeapB(promo)
 EndIf
 ;generate
 weap(cyc)=LoadAnimMesh(weapDir$(weapType(cyc)))
 ScaleEntity weap(cyc),.5,.5,.5
 For count=1 To CountChildren(weap(cyc))
  EntityTexture GetChild(weap(cyc),count),weapTex(weapType(cyc))
  If weapType(cyc)=15 Then EntityAlpha GetChild(weap(cyc),count),0.85
  If weapType(cyc)=22 Then EntityAlpha GetChild(weap(cyc),count),0.4
 Next
 ;find logical location
 iteration=0
 Repeat
  conflict=0
  If itemLayout=0 Or itemLayout=5 Then weapX#(cyc)=Rnd(wEast#,wWest#) : weapZ#(cyc)=Rnd(wSouth#,wNorth#)
  If itemLayout=1 Then weapX#(cyc)=Rnd(-105,105) : weapZ#(cyc)=Rnd(70,170)
  If itemLayout=2 Then weapX#(cyc)=Rnd(-105,105) : weapZ#(cyc)=Rnd(200,350)
  If itemLayout=3
   randy=Rnd(0,1)
   If randy=0 Then weapX#(cyc)=Rnd(-280,-120) : weapZ#(cyc)=Rnd(80,350)
   If randy=1 Then weapX#(cyc)=Rnd(120,280) : weapZ#(cyc)=Rnd(80,350)
  EndIf
  If itemLayout=4 Then weapX#(cyc)=Rnd(wEast#,wWest#) : weapZ#(cyc)=Rnd(-20,55)
  For v=1 To no_blocks
	If weapX#(cyc)<wBlockX2#(v) And weapX#(cyc)>wBlockX1#(v) And weapZ#(cyc)<wBlockZ2#(v) And weapZ#(cyc)>wBlockZ1#(v) And wBlockY2#(v)>30 And v<>2 Then conflict=1
  Next
  For v=1 To cyc
   If weapX#(cyc)<weapX#(v)+weapDim#(weapType(v)) And weapX#(cyc)>weapX#(v)-weapDim#(weapType(v)) And weapZ#(cyc)<weapZ#(v)+weapDim#(weapType(v)) And weapZ#(cyc)>weapZ#(v)-weapDim#(weapType(v)) And cyc<>v Then conflict=1
  Next
  iteration=iteration+1
  If iteration>10000 Then conflict=0
 Until conflict=0
 weapY#(cyc)=wGround#
 If weapX#(cyc)>-118 And weapX#(cyc)<117 And weapZ#(cyc)>65 And weapZ#(cyc)<355 Then weapY#(cyc)=wStage#
 weapA#(cyc)=Rnd(0,360) : weapCarrier(cyc)=0 : weapAnim(cyc)=0
 weapBurning(cyc)=0 : weapBurnt(cyc)=0
 For count=1 To no_plays
  weapHit(cyc,count)=0
 Next
Next
EndIf

;xxxxxxxxx EXPLOSIVES xxxxxxxxxxx
exploder=0
For cyc=1 To no_explodes
 Loading(0)
 SetFont font1 : Color 255,255,255
 Text rX#(400),rY#(510),"Fuelling pyrotechnics...",1,1
 Flip
 ex(cyc)=LoadAnimMesh("items/explosion.3ds")
 ScaleEntity ex(cyc),.35,.35,.35
 HideEntity ex(cyc)
 exX#(cyc)=0 : exY#(cyc)=-20 : exZ#(cyc)=0 : exA#(cyc)=0
 exOut(cyc)=0 : exTim(cyc)=0
Next
;blood
spurter=0
If optFX=>1
 For cyc=1 To no_parts
  randy=Rnd(1,2)
  part(cyc)=LoadSprite("gfx/particle0"+randy+".bmp",4)
  partTim(cyc)=200 : HideEntity part(cyc)
  partX#(cyc)=999 : partY#(cyc)=999 : partZ#(cyc)=999
  SpriteViewMode part(cyc),2
 Next
EndIf
;pools
pooler=0
If optFX=2 And optBlood=1
 For cyc=1 To no_pools
  randy=Rnd(1,3)
  pool(cyc)=LoadSprite("gfx/particle0"+randy+".bmp",4)
  HideEntity pool(cyc)
  poolX#(cyc)=999 : poolY#(cyc)=999 : poolZ#(cyc)=999
  SpriteViewMode pool(cyc),2
 Next
EndIf

;PPPPPPP PLAYERS PPPPPPPPPPPPPP
player=0 : host=0 : multiplayer=0
If no_plays>playLim Then no_plays=playLim
For cyc=1 To no_plays
 ;assess teams/roles
 pTeam(cyc)=cyc
 If teams=1 And no_guests=>3 Then pTeam(3)=1
 If teams=1 And no_guests=4 Then pTeam(4)=2
 If cyc=<no_guests Then pJob(cyc)=0 ;fighters
 If cyc=no_guests+1 And optHost=1 Then pJob(cyc)=1 ;host
 If cyc=no_guests+1 And optHost=0 Then pJob(cyc)=2 ;intruder
 If cyc>no_guests+1 Then pJob(cyc)=2 ;invaders
 If pJob(cyc)=2
  pControl(cyc)=0
  Repeat
   satisfied=1
   pChar(cyc)=Rnd(1,no_chars)
   For count=1 To cyc-1
    If pChar(count)=pChar(cyc) Then satisfied=0
   Next
  Until satisfied=1
 EndIf
 ;loader
 Loading(cyc)
 SetFont font1 : Color 255,255,255
 If pJob(cyc)=0 Then Text rX#(400),rY#(510),"Preparing guest "+cyc+" of "+no_guests+"...",1,1
 If pJob(cyc)=1 Then Text rX#(400),rY#(510),"Preparing host...",1,1
 If pJob(cyc)=2 Then Text rX#(400),rY#(510),"Preparing secondary characters...",1,1
 Flip
 ;models
 p(cyc)=LoadAnimMesh("model/bodies/body"+charModel(pChar(cyc))+".3ds");0
 ProcessSequences(cyc)
 ScaleEntity p(cyc),.4,.4,.4
 Animate p(cyc),1,Rnd(0.1,0.5),Seq(1),0
 EntityOrder p(cyc),8
 ;texturing
 GetLimbs(cyc)
 For limber=1 To 18
  EntityTexture pLimb(cyc,limber),tex(charTex(pChar(cyc),limber)),0,1
  ;If cyc=1 And limber=0 Then EntityTexture pLimb(cyc,limber),tSpeak(2),0,3 
  EntityColor pLimb(cyc,limber),charTexR(pChar(cyc),limber),charTexG(pChar(cyc),limber),charTexB(pChar(cyc),limber)
  If charTex(pChar(cyc),limber)=0 Then EntityAlpha pLimb(cyc,limber),0 Else EntityAlpha pLimb(cyc,limber),1
  pScarred(cyc,limber)=0 : pLimbIntact(cyc,limber)=1
 Next 
 ;weapon handling
 For count=19 To no_weapLimbs
  HideEntity pLimb(cyc,count)
 Next
 EntityAlpha pLimb(cyc,31),0.85
 ;accessories
 GetAccessories(cyc,pChar(cyc))
 ;sprite
 If optCensor=0 Then pSprite(cyc)=LoadSprite("gfx/specialA.bmp",4)
 If optCensor=1 Then pSprite(cyc)=LoadSprite("gfx/specialB.bmp",4)
 ScaleSprite pSprite(cyc),6,3
 SpriteViewMode pSprite(cyc),2
 ;data
 pReady(cyc)=0 : pState(cyc)=0 : pOldState(cyc)=-1
 pAnim(cyc)=0 : pAnimTim(cyc)=0
 pExcusedWorld(cyc)=0 : pExcusedEdge(cyc)=0
 pExcusedPlays(cyc)=0 : pExcusedItems(cyc)=0
 pGrappling(cyc)=0 : pGrappler(cyc)=0
 pCarrying(cyc)=0 : pHolding(cyc)=0
 pFoc(cyc)=0 : pDT(cyc)=0
 pBloody(cyc)=0 : pInjured(cyc)=0 : pBurning(cyc)=0
 pGesture(cyc)=50 : pSitting(cyc)=0
 pSpeaking(cyc)=0 : pSpeak(cyc)=0
 ;standard locations
 pX#(cyc)=Rnd(-100,100) : pZ#(cyc)=Rnd(200,300) : pYA#(cyc)=Rnd(0,360)
 pY#(cyc)=wStage#
 If pJob(cyc)=0 Then pX#(cyc)=0 : pZ#(cyc)=240+(5*cyc) : pYA#(cyc)=180
 If pJob(cyc)=1 Then pX#(cyc)=0 : pZ#(cyc)=200 : pYA#(cyc)=180
 randy=Rnd(0,5)
 If optCage=1 Then randy=0
 If matchtype=>3 And (randy=2 Or randy=3) Then randy=5
 If randy=<1 And pJob(cyc)=2 Then pX#(cyc)=Rnd(-105,105) : pZ#(cyc)=Rnd(200,330) : pY#(cyc)=wStage# ;backstage inter
 If randy=2 And pJob(cyc)=2 Then pX#(cyc)=Rnd(-285,-120) : pZ#(cyc)=Rnd(100,330) : pY#(cyc)=wGround# ;left corridor inter
 If randy=3 And pJob(cyc)=2 Then pX#(cyc)=Rnd(120,285) : pZ#(cyc)=Rnd(100,330) : pY#(cyc)=wGround# ;right corridor inter
 If randy=>4 And pJob(cyc)=2 Then pX#(cyc)=Rnd(-200,200) : pZ#(cyc)=-100 : pY#(cyc)=wGround# ;crowd inter
 If cyc=3 And no_guests=>3 Then pX#(cyc)=iX#(5) : pZ#(cyc)=iZ#(5) : pSitting(cyc)=5 : pY#(cyc)=wStage# : pAnim(cyc)=3 : pOut(cyc)=1
 If cyc=4 And no_guests=4 Then pX#(cyc)=iX#(6) : pZ#(cyc)=iZ#(6) : pSitting(cyc)=6 : pY#(cyc)=wStage# : pAnim(cyc)=3 : pOut(cyc)=1
 ;initial AI
 pAtt(cyc)=1 : pHeel(cyc)=Rnd(0,1)
 pRouteX#(cyc)=999 : pRouteZ#(cyc)=999 : pRouteSatisfied(cyc)=20
 pOut(cyc)=0 : pCheckPoint(cyc)=0 : pAppeared(cyc)=0
 pRefVerdict(cyc)=0 : pRefVictim(cyc)=0
 pEliminated(cyc)=0 : pChecked(cyc)=0 : pTouched(cyc)=0
 If optDiff=0 Then pIntensity(cyc)=500
 If optDiff=1 Then pIntensity(cyc)=100
 If optDiff=2 Then pIntensity(cyc)=25
 If optDiff=>3 Then pIntensity(cyc)=10
 If pJob(cyc)=1 Then pIntensity(cyc)=1000 : pHeel(cyc)=0
 If pJob(cyc)=2 Then pIntensity(cyc)=100
 ;translate attributes
 pName$(cyc)=charName$(pChar(cyc))
 pVoice(cyc)=charVoice(pChar(cyc))
 If optHealth=0 Then maxHealth=50
 If optHealth=1 Then maxHealth=100
 If optHealth=2 Then maxHealth=200
 pHealth(cyc)=maxHealth : pHP(cyc)=maxHealth/10
 pHeat(cyc)=40 : pSpecial(cyc)=0
 pStr(cyc)=charStr(pChar(cyc))
 pSkl(cyc)=charSkl(pChar(cyc))
 pAgl(cyc)=charAgl(pChar(cyc))
 pDefSpeed#(cyc)=0.35+(pAgl(cyc)*0.3)
 pSpeed#(cyc)=pDefSpeed#(cyc)
 ;handicap
 If optDiff=6 And cyc=player
  pHealth(cyc)=maxHealth/2 : pHP(cyc)=5
  pStr(cyc)=pStr(cyc)-1 : pSkl(cyc)=pSkl(cyc)-1
  If pStr(cyc)<1 Then pStr(cyc)=1
  If pSkl(cyc)<1 Then pSkl(cyc)=1
 EndIf
 ;identify primary human and primary host
 If pControl(cyc)>0 And player=0 Then player=cyc
 If pControl(cyc)>0 And player>0 And player<>cyc Then multiplayer=1
 If pJob(cyc)=1 And host=0 Then host=cyc
 ;GIVE WEAPONS TO PLAYERS AS STANDARD
 If no_weaps>0
  For count=1 To no_weaps
   ;host's mic
   If pJob(cyc)=1 And weapType(count)=6 And pHolding(cyc)=0 And weapCarrier(count)=0 Then AttainWeapon(cyc,count)
   ;promo props
   If promo>0
    If cyc=1 And weapType(count)=promoWeapA(promo) And pHolding(cyc)=0 And weapCarrier(count)=0 Then AttainWeapon(cyc,count) 
    If cyc=2 And weapType(count)=promoWeapB(promo) And pHolding(cyc)=0 And weapCarrier(count)=0 Then AttainWeapon(cyc,count) 
   EndIf
   ;random gift
   randy=Rnd(0,100)
   If randy=0 And pJob(cyc)<>1 And pHolding(cyc)=0 And weapCarrier(count)=0 Then AttainWeapon(cyc,count)
  Next
 EndIf
Next

;GET PROMO MATERIAL
If promo>0
 Loading(cyc)
 SetFont font1 : Color 255,255,255
 Text rX#(400),rY#(510),"Preparing scripts...",1,1
 Flip
 ;lines
 If promo<>35
  sLine(1)=LoadSound("speech/"+textCensor$(optCensor)+"/"+promoDir$(promo)+"/ConvA.wav")
  sLine(2)=LoadSound("speech/"+textCensor$(optCensor)+"/"+promoDir$(promo)+"/ConvB.wav")
  sLine(3)=LoadSound("speech/"+textCensor$(optCensor)+"/"+promoDir$(promo)+"/ConvC.wav")
  sLine(4)=LoadSound("speech/"+textCensor$(optCensor)+"/"+promoDir$(promo)+"/ConvD.wav")
  pRemark(1,1)=LoadSound("speech/"+textCensor$(optCensor)+"/"+promoDir$(promo)+"/RemarkA.wav")
  pRemark(1,2)=LoadSound("speech/"+textCensor$(optCensor)+"/"+promoDir$(promo)+"/RemarkC.wav")
  pRemark(2,1)=LoadSound("speech/"+textCensor$(optCensor)+"/"+promoDir$(promo)+"/RemarkB.wav")
  pRemark(2,2)=LoadSound("speech/"+textCensor$(optCensor)+"/"+promoDir$(promo)+"/RemarkD.wav")
 EndIf
 ;gobbeldygook!
 If promo=35
  source1=Rnd(Rnd(1,32)) : source2=Rnd(Rnd(1,32)) : source3=Rnd(Rnd(1,32)) : source4=Rnd(Rnd(1,32))
  sLine(1)=LoadSound("speech/"+textCensor$(optCensor)+"/"+promoDir$(source1)+"/ConvA.wav")
  sLine(2)=LoadSound("speech/"+textCensor$(optCensor)+"/"+promoDir$(source2)+"/ConvB.wav")
  sLine(3)=LoadSound("speech/"+textCensor$(optCensor)+"/"+promoDir$(source3)+"/ConvC.wav")
  sLine(4)=LoadSound("speech/"+textCensor$(optCensor)+"/"+promoDir$(source4)+"/ConvD.wav")
  pRemark(1,1)=LoadSound("speech/"+textCensor$(optCensor)+"/"+promoDir$(source1)+"/RemarkA.wav")
  pRemark(1,2)=LoadSound("speech/"+textCensor$(optCensor)+"/"+promoDir$(source3)+"/RemarkC.wav")
  pRemark(2,1)=LoadSound("speech/"+textCensor$(optCensor)+"/"+promoDir$(source2)+"/RemarkB.wav")
  pRemark(2,2)=LoadSound("speech/"+textCensor$(optCensor)+"/"+promoDir$(source4)+"/RemarkD.wav")
 EndIf 
 ;init promo
 If promoHeel(promo)=1 Then pHeel(1)=1 : pHeel(2)=0 Else pHeel(1)=0 : pHeel(2)=1
 For count=1 To 4
  played(count)=0
  reacted(count)=0
 Next
 promoDelay=0 : promoStage=0 : promoTim=0
 tVideo(7)=LoadTexture("world/videos/video_topic"+promo+".jpg")
 EntityTexture vidScreen,tVideo(7)
EndIf
If promo=0 Then EntityTexture vidScreen,tVideo(1)
;inter remarks 
If no_inters>0
 For cyc=1 To no_plays
  If pJob(cyc)=2
   randy=Rnd(1,46)
   pRemark(cyc,1)=LoadSound("speech/intruders/Remark"+randy+".wav")
  EndIf
 Next
EndIf

;init bout
matchstate=0 : matchtim=250 : enterer=0
winner=0 : result=0

;FPS
period=1000/FPS
time=MilliSecs()-period

;MAIN LOOP
StopChannel chSong
sPitch=22000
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
	
	;timers
	keytim=keytim-1
	If keytim<1 Then keytim=0
	camtim=camtim-1
	If camtim<1 Then camtim=0
    
    ;PORTAL
    gotim=gotim+1
	If gotim>20
	 If KeyDown(keyProceed) Or KeyDown(keyEscape) 
	  If matchstate=0 And keytim=0 ;skip opening shot
	   If optHost=1 Then pX#(host)=0 : pZ#(host)=72
	   matchtim=0 : keytim=15 : PlaySound sMenuSelect : ZoomCamera()
	  EndIf
	  If matchstate=1 And keytim=0 ;skip entrances
	   keytim=15 : PlaySound sMenuSelect ;: ZoomCamera()
	   pSitting(1)=3 : pAnim(1)=3 : pAnimTim(1)=0 : pOut(1)=1
	   pSitting(2)=4 : pAnim(2)=3 : pAnimTim(2)=0 : pOut(2)=1
	   If ChannelPlaying(chJingle)=1 Then StopChannel chJingle
	  EndIf
	  If matchstate=2 And keytim=0 ;skip promo lines
	   keytim=15 : PlaySound sMenuSelect 
	   For count=1 To 4
	    If ChannelPlaying(chLine(count))=1 Then StopChannel chLine(count)
	   Next
	  EndIf
	  If KeyDown(keyEscape) And matchstate=3 And keytim=0 Then go=-1 ;quit
	  If matchstate=4 And keytim=0 Then go=1 ;proceed to menus
	 EndIf
	EndIf
	
	;pppppppppppppppppp PAUSE pppppppppppppppppppppppppppppppppppppppppppp
    If KeyDown(25) And keytim=0 And gotim>20
     keytim=15 : PlaySound sMenuGo
     If paused=1 Then paused=0 Else paused=1
    EndIf
    ;pause loop
	If paused=0
	
	;MATCH SCHEDULE
	matchtim=matchtim-1
	If matchtim<1 Then matchtim=0
	;trigger entrances
	If matchtim=0 And matchstate=0
	 AmbientLight lightAmbR,lightAmbG,lightAmbB
	 matchstate=1 : matchtim=10 : enterer=enterer+1
	EndIf
	;trigger promo
	If pOut(1)=1 And pOut(2)=1 And matchstate=1
	 If promo=0 Then matchstate=2 : promoDelay=0 : promoStage=5 : enterer=0
	 If promo>0 Then matchstate=2 : promoStage=1 : enterer=0
	EndIf
	If matchstate=2
	 promoDelay=promoDelay-1
 	 If promoDelay<1 Then promoDelay=0
	 Converse()
	EndIf
	;start fight!
	If matchstate=2 And promoDelay=0 And promoStage>4
	 Pop(0,13,0) : Pop(0,7,1) : pFoc(1)=2 : pFoc(2)=1
	 For cyc=1 To no_plays
	  If pJob(cyc)=<1 Then pReady(cyc)=1
	  If pJob(cyc)=0 Then pAtt(cyc)=2 Else pAtt(cyc)=0 : pSatisfied(cyc)=30
	  pRouteX#(cyc)=999 : pRouteZ#(cyc)=999 : pRouteSatisfied(cyc)=30
	  If pJob(cyc)=1 Then pFoc(cyc)=2 : pAtt(cyc)=4
	  If pAnim(cyc)=3 And pControl(cyc)=0 Then pAnimTim(cyc)=-5 ;stay seated for a while
	 Next
	 matchstate=3 : camFoc=player : camType=7
	 If multiplayer=1 Then camType=9
	EndIf
	;interferences
	If matchstate=>3
	 randy=Rnd(0,2000) : needed=0
	 For cyc=1 To no_plays
	  free=1
	  If pZ#(cyc)>60 And pX#(cyc)<-115 And iState(1)=0 And arenaOutside=0 Then free=0
	  If pZ#(cyc)>60 And pX#(cyc)>115 And iState(2)=0 And arenaOutside=0 Then free=0
	  If (pHealth(cyc)<maxHealth/2 Or pInjured(cyc)=1) And pJob(cyc)=0 Then needed=cyc
	  If needed=cyc And player=cyc And optDiff=>5 Then needed=0
	  If randy=cyc And pJob(cyc)=2 And pOut(cyc)=0 And AttackViable(cyc)=1 And free=1 And needed>0
	   pOut(cyc)=1 : pReady(cyc)=1
	   pTeam(cyc)=Rnd(-2,2) : Pop(cyc,2,0.4)
	   If pTeam(cyc)<0 Then pTeam(cyc)=pTeam(needed)
	   ;GetNewFoc(cyc)
	   If pTeam(cyc)=1 Then pFoc(cyc)=2 Else pFoc(cyc)=1
	   pAtt(cyc)=2 : PlayRemark(cyc,2)
	   camTemper=75 : camTempFoc=cyc : camOldFoc=camFoc
	  EndIf 
	 Next
	EndIf
	
	;CROWD FX
	If optCrowd=0 Then vCrowdMin#=0.01 : vCrowdMax#=0.08 Else vCrowdMin#=0.4 : vCrowdMax#=1.2
	randy=Rnd(0,500) ;volume
	If randy=0 Then vTCrowd#=Rnd(vCrowdMin#,vCrowdMax#)
	If matchstate=2 Then vCrowdMin#=0.1 : vTCrowd#=0.1 : vCrowdMax#=0.4
	If vCrowd#>vTCrowd# Then vCrowd#=vCrowd#-0.001
	If vCrowd#<vTCrowd# Then vCrowd#=vCrowd#+0.001
	If vCrowd#<vCrowdMin# Then vCrowd#=vCrowdMin# 
	If vCrowd#>vCrowdMax# Then vCrowd#=vCrowdMax# 
	ChannelVolume chCrowd,vCrowd#
	randy=Rnd(0,300) ;pitch
	If randy=0 Then pTCrowd#=Rnd(6000,9000)
	If pCrowd#>pTCrowd# Then pCrowd#=pCrowd#-0.5
	If pCrowd#<pTCrowd# Then pCrowd#=pCrowd#+0.5
	If pCrowd#>9000 Then pCrowd#=9000
	ChannelPitch chCrowd,pCrowd#
	;lost it?
	If ChannelPlaying(chCrowd)=0 And optCrowd>0
	 LoopSound sCrowd(1)
     chCrowd=PlaySound(sCrowd(1))
	EndIf
	;random chants
	If matchstate<>2
	 randy=Rnd(0,10000)
	 If randy=0 Then Pop(0,12,0)
	 If randy=1 Or randy=2 Then Pop(0,13,0)
	 If randy=3 Or randy=4 Then Pop(0,14,0)
	EndIf
	
	;FIDDLES
	If KeyDown(14) And keytim=0 ;sitting position
	 keytim=10 : PlaySound sLine(4)
	EndIf
	If KeyDown(36) And KeyDown(23) And keytim=0 Then pHealth(1)=15
	If KeyDown(34) And keytim=0 And matchstate=2 ;activate guest!
	 keytim=15 : PlaySound sHit(1)
	 For cyc=1 To no_plays
	  If pSpeaking(cyc)=1 And pAnim(cyc)=3 Then pAnim(cyc)=4 : pAnimTim(cyc)=0
	 Next
 	EndIf
    If KeyDown(35) And keytim=0 And matchstate=<2 ;activate host!
	 keytim=15 : PlaySound sMicImpact
	 For cyc=1 To no_plays
	  If pJob(cyc)=1 Then pReady(cyc)=1
	 Next
 	EndIf
    ;toggle health displays
    If KeyDown(62) And keytim=0
     keytim=15 : PlaySound sMenuSelect
     If optMeters=1 Then optMeters=0 Else optMeters=1
    EndIf
    ;decrease health cheat!
    If KeyDown(29) And KeyDown(207) And keytim=0
     PlaySound sPain(4) : keytim=10
     For count=1 To no_guests
      If pHealth(count)>0 Then pHealth(count)=pHealth(count)/2
     Next
    EndIf
    ;game speed
    If KeyDown(63) And keytim=0 Then period=1000/20 : PlaySound sMicImpact : keytim=10
    If KeyDown(64) And keytim=0 Then period=1000/FPS : PlaySound sMicImpact : keytim=10
    If KeyDown(65) And keytim=0 Then period=1000/40 : PlaySound sMicImpact : keytim=10
    If KeyDown(66) And keytim=0 Then period=1000/60 : PlaySound sMicImpact : keytim=10
	
	;store old positions
	camOldX#=camX# : camOldZ#=camZ#
	For cyc=1 To no_plays
	 pOldX#(cyc)=pX#(cyc) : pOldZ#(cyc)=pZ#(cyc)
	 pOldProjX#(cyc)=pProjX#(cyc) : pOldProjZ#(cyc)=pProjZ#(cyc)
	Next
	
	;Control Cycle cccccccccccccccccccccccccccccccccccccccccccccccccccc
	For cyc=1 To no_plays
	
	 ;checks
	 pFocTim(cyc)=pFocTim(cyc)-1
	 If pFocTim(cyc)<0 Then pFocTim(cyc)=0
	 pFriction(cyc)=pFriction(cyc)-1
	 If pFriction(cyc)<0 Then pFriction(cyc)=0
	 If pState(cyc)=2 Then pRunUp(cyc)=pRunUp(cyc)+1 Else pRunUp(cyc)=pRunUp(cyc)-2
	 If pRunUp(cyc)<0 Then pRunUp(cyc)=0
	 If pStepTim(cyc)>20
	  pStepTim(cyc)=0
	  If pY#(cyc)=wGround#
	   ProduceSound(sStep2,8000,1) 
	  Else 
	   ProduceSound(sStep1,8000,1)
	  EndIf
	 EndIf
	 cRunTim(cyc)=cRunTim(cyc)-1
     If cRunTim(cyc)<0 Then cRunTim(cyc)=0
	 ;statue check
	 If matchstate=>3 And pReady(cyc)=0 And StatueViable(cyc)=1 And pOut(cyc)=1
	  pStatue(cyc)=pStatue(cyc)+1
	 EndIf
	 If pStatue(cyc)>1000 Then Revert(cyc) : pReady(cyc)=1 : pStatue(cyc)=0
	 
	 ;////////////////////////// INPUT ///////////////////////////////////
	 cUp(cyc)=0 : cDown(cyc)=0 : cLeft(cyc)=0 : cRight(cyc)=0 
	 cRun(cyc)=0 : cPick(cyc)=0 : cSwitch(cyc)=0
	 cAttack(cyc)=0 : cGrab(cyc)=0 : cTaunt(cyc)=0 
	 If matchstate=>2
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
       If cRunTim(cyc)>0 Then cRun(cyc)=1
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
       If cRunTim(cyc)>0 Then cRun(cyc)=1
      EndIf
      ;ARTIFICIAL INTELLIGENCE
      If pControl(cyc)=0 Then AI(cyc)
     EndIf

     ;HOST ENTRANCE
     If matchtim<140 And matchstate=<1 And pJob(cyc)=1
      If pZ#(cyc)<193 And pAppeared(cyc)=0 Then pAppeared(cyc)=1 : Pop(0,11,1)
      pTX#(cyc)=0 : pTZ#(cyc)=72 : pAttRange(cyc)=3 : pSatisfied(cyc)=0
      If matchstate=0
       PathFinding(cyc)
       MovementApply(cyc)
      EndIf 
      If matchstate=1 And (enterer=1 Or enterer=2) 
       pState(cyc)=0
       PointEntity p(cyc),p(enterer)
       pYA#(cyc)=EntityYaw(p(cyc))
      EndIf
     EndIf 
    
     ;ENTRANCES
     If enterer=cyc And matchstate=1 And cyc=<2
      If pAppeared(cyc)=0 Then camFoc=cyc : camType=17
      If pZ#(cyc)<193 And pAppeared(cyc)=0 Then pAppeared(cyc)=1 : Pop(cyc,2,0) : chJingle=PlaySound(sJingle) : chJingleVol#=1
      If ChannelPlaying(chJingle)=1
       If pHeel(cyc)=0 Then ChannelPitch chJingle,22500
       If pHeel(cyc)=1 Then ChannelPitch chJingle,17000
       If chJingleVol#>0 Then chJingleVol#=chJingleVol#-0.003
       ChannelVolume chJingle,chJingleVol#
       If chJingleVol#=<0 Then StopChannel chJingle
      EndIf
      If pCheckPoint(cyc)=0 Then pTX#(cyc)=0 : pTZ#(cyc)=iZ#(cyc+2)-30 : pAttRange(cyc)=5
      If pCheckPoint(cyc)=1 Then pTX#(cyc)=iX#(cyc+2) : pTZ#(cyc)=iZ#(cyc+2)-8 : pAttRange(cyc)=1
      PathFinding(cyc)
      MovementApply(cyc)
     EndIf

     ;MAKE BYSTANDERS LOOK AT ACTION
     If pJob(cyc)=2 And pFoc(cyc)>0 And pOut(cyc)=0 And AttackViable(cyc)=1
      PointEntity p(cyc),p(pFoc(cyc))
      pYA#(cyc)=EntityYaw(p(cyc))
     EndIf

     ;FOCUS SWITCH
	 If cSwitch(cyc)=1 And keytim=0 And (pReady(cyc)=1 Or pAnim(cyc)=63)
	   keytim=10 : PlaySound sMenuSelect : oldfoc=pFoc(cyc)
	   If pFocTim(cyc)=0
	    For v=1 To no_plays
	     If InVicinity(cyc,v,22)=1 And cyc<>v And v<>oldfoc And pTeam(cyc)<>pTeam(v) Then pFoc(cyc)=v
	    Next
	    If pFoc(cyc)=oldfoc Then pFoc(cyc)=0
	   EndIf
	   If pFocTim(cyc)>0 Or pFoc(cyc)=oldfoc
	    iterations=0
	    Repeat
	     satisfied=1
	     pFoc(cyc)=pFoc(cyc)+1
	     If pFoc(cyc)>no_plays Then pFoc(cyc)=0
	     If pFoc(cyc)=cyc Or pFoc(cyc)=oldfoc Then satisfied=0
	     iterations=iterations+1
	     If iterations>1000 Then satisfied=1
	    Until satisfied=1
	   EndIf
	   pFocTim(cyc)=15
	 EndIf
	
	 ;////////////////////// READY LOOP ////////////////////////////////
	 If pReady(cyc)=1
	  If pJob(cyc)=2 And pOut(cyc)=0 Then pOut(cyc)=1 : Pop(cyc,Rnd(4,7),0.5) : PlayRemark(cyc,0)
	  pStatue(cyc)=0
	  MovementApply(cyc)
	  If pDazeTim(cyc)=0
	   ;auto facing
	   If cRun(cyc)=0 And pFoc(cyc)>0
	    PointEntity p(cyc),p(pFoc(cyc))
	    pTA#(cyc)=CleanAngle#(EntityYaw(p(cyc)))
	    If pYA#(cyc)<>pTA#(cyc)
	     pYA#(cyc)=pYA#(cyc)+BestRoute(pYA#(cyc),pTA#(cyc),10)
	     If DirPressed(cyc)=0 And (pYA#(cyc)<pTA#(cyc)-12 Or pYA#(cyc)>pTA#(cyc)+12) Then pState(cyc)=3
	    EndIf
	    If pYA#(cyc)>360 Then pYA#(cyc)=0
	    If pYA#(cyc)<0 Then pYA#(cyc)=360
	    If pYA#(cyc)>pTA#(cyc)-12 And pYA#(cyc)<pTA#(cyc)+12 Then pYA#(cyc)=pTA#(cyc)
	    ;CPU cheat turning 
	    If pControl(cyc)=0 And pAtt(cyc)=2 And optDiff=>3 And matchstate=>3 Then pYA#(cyc)=pTA#(cyc) ;CPU cheat!
	   EndIf
	   ;ACTIONS
	   ;climb up onto stage
	   lockedout=0
	   If matchtype=>3 And pEliminated(cyc)=1 Then lockedout=1
	   If cUp(cyc)=1 And pY#(cyc)=wGround# And pX#(cyc)>-111 And pX#(cyc)<112 And pZ#(cyc)>55 And pZ#(cyc)<65 And lockedout=0
	    If cRun(cyc)=1 Then pFriction(cyc)=pFriction(cyc)+5 Else pFriction(cyc)=pFriction(cyc)+2 
	    If pFriction(cyc)>20 Then pYA#(cyc)=0 : pAnim(cyc)=60 : pAnimTim(cyc)=0 : pState(cyc)=-1 : pFriction(cyc)=0
	   EndIf
	   ;climb down off stage
	   If cDown(cyc)=1 And pY#(cyc)=wStage# And pX#(cyc)>-115 And pX#(cyc)<115 And pZ#(cyc)>63 And pZ#(cyc)<73 And optCage=0 And matchtype<3
	    If cRun(cyc)=1 Then pFriction(cyc)=pFriction(cyc)+5 Else pFriction(cyc)=pFriction(cyc)+2 
	    If pFriction(cyc)>20 Then pYA#(cyc)=180 : pAnim(cyc)=61 : pAnimTim(cyc)=0 : pState(cyc)=-1 : pFriction(cyc)=0
	   EndIf
	   ;ATTACKS
	   If cAttack(cyc)=1 And cGrab(cyc)=0
	    If NearGrounded(cyc,4)=0 And DirPressed(cyc)=1 Then pAnim(cyc)=10 : pAnimTim(cyc)=0 ;punch
	    If NearGrounded(cyc,4)=0 And DirPressed(cyc)=0 Then pAnim(cyc)=11 : pAnimTim(cyc)=0 ;kick
	    If NearGrounded(cyc,4)=0 And cRun(cyc)=1 And pRunUp(cyc)>5
	     If OnEdge(cyc)=0 Then pAnim(cyc)=13 : pAnimTim(cyc)=0 ;running attack
	     If OnEdge(cyc)=1 Then pFlySpeed#(cyc)=0.75 : pGround#(cyc)=wGround# : pAnim(cyc)=15 : pAnimTim(cyc)=0 ;running flying attack
	    EndIf
	    If NearGrounded(cyc,4)>0 Then pAnim(cyc)=12 : pAnimTim(cyc)=0 ;stomp
	   EndIf
	   If cGrab(cyc)=1 And cAttack(cyc)=0
	    If NearGrounded(cyc,4)=0 Then pAnim(cyc)=100 : pAnimTim(cyc)=0 ;grapple lunge
	    If NearGrounded(cyc,5)>0 Then pAnim(cyc)=104 : pAnimTim(cyc)=0 ;ground lunge
	    If pHolding(cyc)>0 And Isolated(cyc,15)=1 Then pAnim(cyc)=75 : pAnimTim(cyc)=0 ;throw weapon
	   EndIf
	   If (cGrab(cyc)=1 And cAttack(cyc)=1) Or (cAttack(cyc)=1 And cRun(cyc)=1 And pRunUp(cyc)=0)
	    If NearGrounded(cyc,4)=0 And OnEdge(cyc)=0 Then pAnim(cyc)=14 : pAnimTim(cyc)=0 ;standing strong attack
	    If NearGrounded(cyc,4)>0 And OnEdge(cyc)=0 Then pAnim(cyc)=16 : pAnimTim(cyc)=0 ;ground crush
	    If OnEdge(cyc)=1 And Isolated(cyc,10)=1 Then pFlySpeed#(cyc)=0.75 : pGround#(cyc)=wGround# : pAnim(cyc)=15 : pAnimTim(cyc)=0 ;flying attack
	   EndIf
	   ;PICK UP LUNGE
	   If cPick(cyc)=1 And cRun(cyc)=0
	    For v=1 To no_items
         If ItemInVicinity(cyc,v,30)=1 And pAnim(cyc)<>70 And pAnim(cyc)<>71 And iCarryY#(iType(v),iState(v))=>0
          If ItemCollide(cyc,v,pX#(cyc),pZ#(cyc),2)=1
           If iState(v)=0 Then pAnim(cyc)=71 : pAnimTim(cyc)=0
           If iState(v)=1 Or iType(v)=10 Then pAnim(cyc)=70 : pAnimTim(cyc)=0
           PointEntity p(cyc),i(v)
           pYA#(cyc)=CleanAngle#(EntityYaw(p(cyc)))
          EndIf
         EndIf
        Next 
	    For v=1 To no_weaps
         If WeaponCollide(cyc,v,pX#(cyc),pZ#(cyc),0)=1
          pAnim(cyc)=74 : pAnimTim(cyc)=0
          PointEntity p(cyc),weap(v)
          pYA#(cyc)=CleanAngle#(EntityYaw(p(cyc)))
         EndIf
        Next
        If pAnim(cyc)<>70 And pAnim(cyc)<>71 And pAnim(cyc)<>74 And pHolding(cyc)>0 Then pAnim(cyc)=76 : pAnimTim(cyc)=0
	   EndIf
	   ;SET FIRE LUNGE
	   If cPick(cyc)=1 And cRun(cyc)=1 And pRunUp(cyc)=<1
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
	    v=NearGrounded(cyc,5)
	    If pJob(cyc)=1 And v>0 ;ref check
	     PointEntity p(cyc),pLimb(v,1) 
         pYA#(cyc)=CleanAngle#(EntityYaw(p(cyc)))
	     pAnim(cyc)=80 : pAnimTim(cyc)=0 : pRefVictim(cyc)=v : pRefVerdict(cyc)=0 
	    EndIf
	    If pJob(cyc)<>1 Or Isolated(cyc,16)=1 Then pAnim(cyc)=82 : pAnimTim(cyc)=0
	   EndIf
	  EndIf ;if not dazed
	  ;fall down
	  If pHP(cyc)<1
	   If pDT(cyc)<25 Then pDT(cyc)=25 
	   pAnim(cyc)=Rnd(30,31) : pAnimTim(cyc)=0
	  EndIf
	 EndIf ;if ready
	
	 ;///////////////// HEALTH ISSUES /////////////////////////////////
	 pDT(cyc)=pDT(cyc)-1
	 If pDT(cyc)<0 Then pDT(cyc)=0
	 ;gain health
	 randy=Rnd(0,300)
	 If optDiff=>5 And pControl(cyc)>0 Then randy=Rnd(0,800)
	 If optDiff=>5 And pControl(cyc)=0 Then randy=Rnd(0,200)
	 If optDiff=6 And pControl(cyc)>0 Then randy=1
	 If randy=0 And pInjured(cyc)=0 And pBurning(cyc)=0 Then pHealth(cyc)=pHealth(cyc)+1
	 randy=Rnd(0,175)
	 If optDiff=>5 And pControl(cyc)>0 Then randy=Rnd(0,350)
	 If optDiff=>5 And pControl(cyc)=0 Then randy=Rnd(0,100)
	 If randy=0 And pInjured(cyc)=0 And pBurning(cyc)=0 Then pHP(cyc)=pHP(cyc)+1
	 ;lose health
	 randy=Rnd(0,250)
	 If randy=0 And pInjured(cyc)=1 Then pHealth(cyc)=pHealth(cyc)-1 : pHP(cyc)=pHP(cyc)-1 : PlaySound sPain(1)
	 randy=Rnd(0,100)
	 If randy=0 And (pInjured(cyc)=2 Or pBurning(cyc)=1) Then pHealth(cyc)=pHealth(cyc)-1 : pHP(cyc)=pHP(cyc)-Rnd(1,2) : PlaySound sPain(1)
	 If pHealth(cyc)<0 Then pHealth(cyc)=0
	 If pHealth(cyc)>maxHealth Then pHealth(cyc)=maxHealth
	 If pHP(cyc)>(pHealth(cyc)/5) And pHealth(cyc)=>15 Then pHP(cyc)=pHealth(cyc)/5
	 If pHP(cyc)>3 And pHealth(cyc)<15 Then pHP(cyc)=3
	 ;tired/injured state
	 pSpeed#(cyc)=pDefSpeed#(cyc)
	 If pHealth(cyc)=<optTired Then pSpeed#(cyc)=pDefSpeed#(cyc)/2
	 If pInjured(cyc)=1 Then pSpeed#(cyc)=pDefSpeed#(cyc)/3 
	 ;dazed state
	 pDazeTim(cyc)=pDazeTim(cyc)-1
	 If pDazeTim(cyc)<0 Then pDazeTim(cyc)=0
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
	 ;elimination
	 If (optHost=0 Or matchtype=>3) And matchstate=3 And pAnimTim(cyc)>10 And Eliminatable(cyc)=1
	  Pop(0,3-pHeel(cyc),1) : Pop(0,10,0) : vTCrowd#=vCrowdMax# : pEliminated(cyc)=1 
      If guysleft>2 Then ProduceSound(sJingle,15000,1)
	 EndIf
	 If pDT(cyc)<200 And pEliminated(cyc)=1 Then pDT(cyc)=200
	
	 ;SPECIAL STATE
	 If pAnim(cyc)<110 Then pSpecial(cyc)=pSpecial(cyc)-1
     If pSpecial(cyc)<0 Then pSpecial(cyc)=0
     randy=Rnd(0,200)
     If optDiff=>2 And pControl(cyc)=0 Then randy=Rnd(0,300)
     If optDiff=>5 And pControl(cyc)=0 Then randy=Rnd(0,500)
     If randy=0 And matchstate=>3 Then pHeat(cyc)=pHeat(cyc)-1
     If pHeat(cyc)<0 Then pHeat(cyc)=0
     If pHeat(cyc)>100 Then pHeat(cyc)=100
     If pHeat(cyc)=100 And pSpecial(cyc)=0 And pReady(cyc)=1 Then pAnim(cyc)=83 : pAnimTim(cyc)=0
     ;special FX
     If pSpecial(cyc)>0
      pSpeed#(cyc)=pDefSpeed#(cyc)+0.25
      pDazeTim(cyc)=0 : pDT(cyc)=0
      randy=Rnd(0,100)
      If randy=0 Then pHealth(cyc)=pHealth(cyc)+1 : pHP(cyc)=pHP(cyc)+3
      pHeat(cyc)=100
      If pSpecial(cyc)=<2 Then pHeat(cyc)=30
      pStr(cyc)=5 : pSkl(cyc)=5 : pAgl(cyc)=5
     Else
      ;EVERYBODY WAS THE SAME?!!!
      pStr(cyc)=charStr(pChar(cyc))
      pSkl(cyc)=charSkl(pChar(cyc))
      pAgl(cyc)=charAgl(pChar(cyc))
     EndIf
	 
	 ;ANIMATIONS
	 Anims(cyc)
	
	 ;WORLD PARAMETERS
	 If optCage=1 Then pExcusedEdge(cyc)=0
	 If pProjection(cyc)=1 Then EnforceProjection(cyc) Else EnforceBlocks(cyc)
	
	 ;SPEAKING
	 ;random remark
	 If matchstate=>3 And pEliminated(cyc)=0 And pOut(cyc)=1 And ((cyc=<2 And promo>0) Or pJob(cyc)=2)
	  If cTaunt(cyc)=1 Then randy=Rnd(0,200) Else randy=Rnd(0,1800)
	  If pJob(cyc)=2 Then randy=Rnd(0,2500)
	  If randy=0 Then PlayRemark(cyc,0)
	  If ChannelPlaying(chRemark(cyc))=1 Then pSpeaking(cyc)=1 Else pSpeaking(cyc)=0 : pSpeak(cyc)=1
	 EndIf
	 ;expressions
	 If pSpeaking(cyc)=1
	  randy=Rnd(0,2)
	  If randy=0 Then pSpeak(cyc)=Rnd(-1,3)
	  If pSpeak(cyc)<0 Then pSpeak(cyc)=0
	  EntityTexture pLimb(cyc,1),tSpeak(pSpeak(cyc)),0,4
	 EndIf
	 If pSpeaking(cyc)=0 And pSpeak(cyc)>0 Then pSpeak(cyc)=0 : EntityTexture pLimb(cyc,1),tSpeak(0),0,4

	 ;PLAYER AS ITEM/WEAPON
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
      randy=Rnd(0,500)
      If randy=0 Then ExtinguishPlayer(cyc)
     EndIf
	
	;end control cycle
	Next
	;ccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccccc	
	
	;DISPLAY PLAYERS
	For cyc=1 To no_plays
	 PositionEntity p(cyc),pX#(cyc),pY#(cyc)+Elevate#(cyc),pZ#(cyc)
	 RotateEntity p(cyc),pXA#(cyc),pYA#(cyc),pZA#(cyc)
	 If pSpecial(cyc)>0
	  ShowEntity pSprite(cyc)
	  randy=Rnd(0,1)
	  If randy=0 Then pSpriteX#(cyc)=Rnd(-1,1) : pSpriteY#(cyc)=Rnd(-1,1) : pSpriteZ#(cyc)=Rnd(-1,1)
	  If pProjection(cyc)=1 Then x#=pProjX#(cyc) : z#=pProjZ#(cyc) Else x#=pX#(cyc) : z#=pZ#(cyc)
	  PositionEntity pSprite(cyc),x#+pSpriteX#(cyc),(pY#(cyc)+33)+pSpriteY#(cyc),z#+pSpriteZ#(cyc)
     Else
      HideEntity pSprite(cyc)
     EndIf
	Next
	
	;PERFORM ITEM & WEAPON OPERATIONS
	ItemCycle()
	WeaponCycle()
	ExplosionCycle()
	;cage
	If optCage=1
	 If cagetim<100 Then cagetim=cagetim+1
	 If cagetim=1 Or cagetim=4 Or cagetim=7 Then cageX#=Rnd(-1,1) : cageY#=Rnd(-2,2) : cageZ#=Rnd(-3,1)
	 If cagetim>11 Then cageX#=0 : cageY#=0 : cageZ#=0 
	 PositionEntity cage,cageX#,cageY#,cageZ#
    EndIf
 	
	;MATCH STATUS
    guysleft=0 : guysleft1=0 : guysleft2=0
    guy=0 : leader=0 : leadhi=0
	For cyc=1 To no_plays
	 If pJob(cyc)=0 And pEliminated(cyc)=0
	  guysleft=guysleft+1 : guy=cyc
	  If pTeam(cyc)=1 Then guysleft1=guysleft1+1 
	  If pTeam(cyc)=2 Then guysleft2=guysleft2+1 
	  If pHealth(cyc)>leadhi Then leader=cyc : leadhi=pHealth(cyc)
	 EndIf
	Next
	If teams=1 And guysleft1=0 Then guysleft=1 : guy=2
	If teams=1 And guysleft2=0 Then guysleft=1 : guy=1
	;crown sole survivor
	If matchstate=3 And guysleft=1
	 matchstate=4 : winner=guy : camFoc=guy : camType=17
	 Pop(guy,2,1) : vCrowd#=vCrowdMax# : vTCrowd#=vCrowdMax# 
	 LoopSound sSong
     chSong=PlaySound(sSong)
     If pHeel(guy)=0 Then ChannelPitch chSong,32000 Else ChannelPitch chSong,20500
     PlayRemark(guy,1) : pIntensity(guy)=1000
     If pReady(guy)=1 Then pAnim(guy)=82 : pAnimTim(guy)=0
	EndIf
	
	;LIGHTING
	If matchstate=0 Or optAtmos=9 Then AmbientLight Rnd(20,255),Rnd(20,255),Rnd(20,255)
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
	
	;DESIGN
	;ground
	If KeyDown(56) And KeyDown(34) And keytim=0
	 keytim=10 : arenaGround=Rnd(1,7) : PlaySound sMenuSelect
	 EntityTexture FindChild(arena,"Floor"),tGround(arenaGround)
	EndIf
	;wall
	If KeyDown(56) And KeyDown(17) And keytim=0
	 keytim=10 : arenaWall=Rnd(1,8) : PlaySound sMenuSelect
     For count=1 To 9
      EntityTexture FindChild(arena,"Wall0"+count),tWall(arenaWall)
     Next
     EntityTexture FindChild(arena,"Ceiling"),tWall(arenaWall)
	EndIf
	;stage
	If KeyDown(56) And KeyDown(31) And keytim=0
	 keytim=10 : arenaStage=Rnd(1,2) : PlaySound sMenuSelect
     EntityTexture FindChild(arena,"Stage"),tStage(arenaStage)
	EndIf
	;crowd
	If KeyDown(56) And KeyDown(46) And keytim=0
	 keytim=10 : PlaySound sMenuBack
	 If optCrowd=1
	  optCrowd=0
      HideEntity FindChild(arena,"Crowd")
      HideEntity FindChild(arena,"crowder01")
      HideEntity FindChild(arena,"crowder02")
      HideEntity FindChild(arena,"crowder03")
     Else
      optCrowd=1 
      ShowEntity FindChild(arena,"Crowd")
      ShowEntity FindChild(arena,"crowder01")
      ShowEntity FindChild(arena,"crowder02")
      ShowEntity FindChild(arena,"crowder03")
     EndIf
	EndIf

    ;VIDEO SCREEN
    If optVideo>0
	 randy=Rnd(0,120)
	 If randy=0 Then vid=Rnd(0,10)
	 If vid=8 Then vid=5
	 If vid=9 Then vid=6
	 If matchstate=0 Or vid=10 Then vid=7
	 If vid=7 And promo=0 Then vid=1
     If vid<>oldVid Then EntityTexture vidScreen,tVideo(vid) : oldVid=vid
    EndIf

    ;pppppppppp END OF PAUSE LOOP ppppppppppppppppppppppppppppppppp
    EndIf

	;CAMERA OPERATION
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
 If vid=5 Then CopyRect rX#(200),rY#(80),256,256,0,0,0,TextureBuffer(tVideo(5))
 randy=Rnd(0,100)
 If randy=0 Then CopyRect rX#(200),rY#(80),256,256,0,0,0,TextureBuffer(tVideo(6))
EndIf

;DISPLAY
;TV icon
If matchstate<>2 Or optSubtitles=0 Or promo=>32
 DrawImage gTVLogo,rX#(56),rY#(573)
 SetFont font1
 If promo>0 And (matchstate=3 Or (matchstate=2 And optSubtitles=0)) Then OutlineStraightS(Upper$(promoTitle$(promo)),rX#(104),rY#(575),100,100,100,250,250,250) 
EndIf
;entrance name lines
If matchstate=1 And (enterer=1 Or enterer=2) And pAppeared(enterer)=1
 y=573
 Color 0,0,0 : Line rX#(108),rY#(y),rX#(600),rY#(y)
 Color 150,0,0 : Line rX#(108),rY#(y+1),rX#(600),rY#(y+1)
 Color 200,100,0 : Line rX#(108),rY#(y+2),rX#(600),rY#(y+2)
 Color 255,200,0 : Line rX#(108),rY#(y+4),rX#(600),rY#(y+4)
 SetFont font4
 OutlineStraightS(pName$(enterer),rX#(113),rY#(y-14),100,100,150,255,255,255) 
 DrawImage charPhoto(pChar(enterer)),rX#(590),rY#(y-18)
 If promo>0
  SetFont font1
  x=StringWidth(pName$(enterer))*3
  OutlineStraight(promoSummary$(promo,enterer),rX#(110+x),rY#(y-8),0,0,0,195,195,195) 
 EndIf
EndIf
;victor line
If matchstate=4 And winner>0
 y=573
 Color 0,0,0 : Line rX#(108),rY#(y),rX#(600),rY#(y)
 Color 150,0,0 : Line rX#(108),rY#(y+1),rX#(600),rY#(y+1)
 Color 200,100,0 : Line rX#(108),rY#(y+2),rX#(600),rY#(y+2)
 Color 255,200,0 : Line rX#(108),rY#(y+4),rX#(600),rY#(y+4)
 SetFont font4
 If teams=0 Then OutlineStraightS(pName$(winner)+" Wins!",rX#(113),rY#(y-14),100,100,150,255,255,255) 
 If teams=1 Then OutlineStraightS(pName$(winner)+"'s Side Wins!",rX#(113),rY#(y-14),100,100,150,255,255,255) 
 DrawImage charPhoto(pChar(winner)),rX#(590),rY#(y-18)
 ;SetFont font1
 ;x=StringWidth(pName$(winner))*3
 ;If winner=<2 Then OutlineStraight(promoSummary$(promo,winner),110+x,y+8,0,0,0,195,195,195) 
EndIf
;camera selection
If camtim>0
 DrawImage gCamera,rX#(55),rY#(40)
 SetFont font2
 OutlineStraight(textCam$(camType),rX#(100),rY#(40),0,0,150,195,195,230)
 SetFont font1
 OutlineStraight("Following "+pName$(camFoc),rX#(100),rY#(55),20,50,20,150,180,120) 
EndIf
;HEALTH DISPLAYS
SetFont font1
y=85
If no_guests=3 Then spacing=150 Else spacing=200
If no_guests=2 Then x=300
If no_guests=3 Then x=250
If no_guests=4 Then x=100
If optMeters=1 And matchstate=>3
 For cyc=1 To no_guests
   If teams=1
    If cyc=1 Then x=300
    If cyc=2 Then x=500
    If cyc=3 Then x=195
    If cyc=4 Then x=605
   EndIf
   If optRes=>2 Then DrawImage charPhoto(pChar(cyc)),rX#(x),rY#(y-35)
   If optRes=1 Then DrawImage charThumbnail(pChar(cyc)),rX#(x),rY#(y-35)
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
   If pEliminated(cyc)=0 Then r=210 : g=190 : b=190 Else r=100 : g=20 : b=20 
   Outline(charName$(pChar(cyc)),rX#(x),rY#(y-5),0,0,0,r,g,b)
   If teams=0 Then x=x+spacing
 Next
EndIf
;diagnostics
;Outline("AmbR: "+lightAmbR,700,50,100,0,100,250,200,110)
;Outline("AmbG: "+lightAmbG,700,70,100,0,100,250,200,110)
;Outline("AmbB: "+lightAmbB,700,90,100,0,100,250,200,110)
;Outline("FogR: "+lightFogR,700,130,0,0,100,250,200,110)
;Outline("FogG: "+lightFogG,700,150,0,0,100,250,200,110)
;Outline("FogB: "+lightFogB,700,170,0,0,100,250,200,110)
;display subtitles
If matchstate=2 And promo>0 Then Subtitles()
;paused?
If paused=1
 DrawImage gLogo2,rX#(400),rY#(250)
 SetFont font4
 OutlineS("TECHNICAL DIFFICULTIES",rX#(400),rY#(300),80,0,0,180,0,0)
 SetFont font1
 Outline("We regret that this broadcast has been interupted.",rX#(400),rY#(325),0,0,0,255,255,255)
 Outline("Please bear with us while we attempt to resume transmission...",rX#(400),rY#(340),0,0,0,255,255,255)
 Outline("(Press 'P' to resume play!)",rX#(400),rY#(360),0,0,0,244,180,60)
 Outline("(Press F1-F2 to adjust camera)",rX#(400),rY#(375),0,10,50,0,130,250)
EndIf

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()

Wend
;free entities
For cyc=1 To no_plays
 FreeEntity p(cyc)
 FreeEntity pSprite(cyc)
 If ChannelPlaying(pFireChannel(cyc))=1 Then StopChannel pFireChannel(cyc)
 If pRemark(cyc,1)>0 Then FreeSound pRemark(cyc,1)
 If pRemark(cyc,2)>0 Then FreeSound pRemark(cyc,2)
Next
For cyc=1 To no_items
 FreeEntity i(cyc)
 If ChannelPlaying(iFireChannel(cyc))=1 Then StopChannel iFireChannel(cyc)
Next
no_items=no_items-4
For cyc=1 To no_weaps
 FreeEntity weap(cyc)
 If ChannelPlaying(weapFireChannel(cyc))=1 Then StopChannel weapFireChannel(cyc)
Next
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
FreeEntity arena
FreeEntity light
FreeEntity lightPivot
FreeEntity cam 
FreeEntity camPivot
If tVideo(7)>0 Then FreeTexture tVideo(7)
If optCage=1 Then FreeEntity cage
If arenaOutside=1 Then FreeEntity sky
;normalise sound
If promo>0
 For count=1 To 4
  If ChannelPlaying(chLine(count))=1 Then StopChannel chLine(count)
  FreeSound sLine(count)
 Next
EndIf
StopChannel chCrowd
For count=1 To 14
 SoundVolume sCrowd(count),1
Next
If ChannelPlaying(chSong)=0
 LoopSound sSong
 chSong=PlaySound(sSong)
EndIf
ChannelPitch chSong,32000
;result
screen=1 : result=0
If game=1 And promo>0
 promoUnlocked(promo)=1
 If winner=player And pHeel(player)=0 Then result=-1
 If winner=player And pHeel(player)=1 Then result=1
 screen=11
EndIf
;restore 800x600
If optRes<>2
 Graphics3D 800,600,16,1
 LoadImages()
 LoadTextures()
 LoadPhotos()
 LoadWeapons()
EndIf
End Function  

;COLLISION DETECTION
Function EnforceBlocks(cyc)
 ;world blocks
 If pExcusedWorld(cyc)=0 
  For v=1 To no_blocks
   If pOldX#(cyc)<wBlockX2#(v) And pOldX#(cyc)>wBlockX1#(v) And pOldZ#(cyc)<wBlockZ2#(v) And pOldZ#(cyc)>wBlockZ1#(v)
   Else
    doit=1
    If v=2 And pExcusedEdge(cyc)=1 Then doit=0
	If pX#(cyc)<wBlockX2#(v) And pX#(cyc)>wBlockX1#(v) And pZ#(cyc)<wBlockZ2#(v) And pZ#(cyc)>wBlockZ1#(v) And pY#(cyc)>wBlockY1#(v) And pY#(cyc)<wBlockY2#(v) And doit=1
     If pOldX#(cyc)<wBlockX2#(v) And pOldX#(cyc)>wBlockX1#(v) Then pZ#(cyc)=pOldZ#(cyc)
	 If pOldZ#(cyc)<wBlockZ2#(v) And pOldZ#(cyc)>wBlockZ1#(v) Then pX#(cyc)=pOldX#(cyc)
	 If DirPressed(cyc)=1 Then pNowhere(cyc)=pNowhere(cyc)+2
	EndIf
   EndIf
  Next
  If pY#(cyc)=wStage# And pZ#(cyc)<68 And (pReady(cyc)=1 Or StompViable(cyc)=1) Then pZ#(cyc)=68
  If pY#(cyc)=wGround# And pX#(cyc)>-117 And pX#(cyc)<117 And pZ#(cyc)>58 And (pReady(cyc)=1 Or StompViable(cyc)=1) Then pZ#(cyc)=58
  If (pX#(cyc)<-120 Or pX#(cyc)>120 Or pZ#(cyc)<60) And pY#(cyc)<>wGround# And pReady(cyc)=1 Then pY#(cyc)=wGround#
  If pX#(cyc)>-115 And pX#(cyc)<115 And pZ#(cyc)>65 And pY#(cyc)<>wStage# And pReady(cyc)=1 Then pY#(cyc)=wStage#
  If arenaOutside=0 And pZ#(cyc)>58 And pX#(cyc)<-118 And iState(1)=0 And pJob(cyc)<>2 Then pZ#(cyc)=58 ;wall prisoners
  If arenaOutside=0 And pZ#(cyc)>58 And pX#(cyc)>117 And iState(2)=0 And pJob(cyc)<>2 Then pZ#(cyc)=58 ;wall prisoners
  ;cage
  If optCage=1
   If pX#(cyc)<-112 Then pX#(cyc)=-112 
   If pX#(cyc)>111 Then pX#(cyc)=111 
   If pZ#(cyc)<71 Then pZ#(cyc)=71 
   If pReady(cyc)=1 Or StompViable(cyc)=1 Then pY#(cyc)=wStage#
  EndIf
 EndIf
 ;item blocks
 If pExcusedItems(cyc)=0 
  For v=1 To no_items
   excused=0
   If (iType(v)<>2 And matchstate=1) Or matchstate=0 Then excused=1
   If matchstate=<1 And iType(v)=2 And v<>3 And v<>4 Then excused=1
   If pX#(cyc)<iX#(v)+30 And pX#(cyc)>iX#(v)-30 And pZ#(cyc)<iZ#(v)+30 And pZ#(cyc)>iZ#(v)-30 And pY#(cyc)>iY#(v)-5 And pY#(cyc)<iY#(v)+10 And iState(v)=0 And excused=0
    If ItemCollide(cyc,v,pOldX#(cyc),pOldZ#(cyc),0)=0 
     If ItemCollide(cyc,v,pX#(cyc),pZ#(cyc),0.5)=1
      If ItemCollide(cyc,v,pOldX#(cyc),pZ#(cyc),0.5)=1 Then pZ#(cyc)=pOldZ#(cyc)
      If ItemCollide(cyc,v,pX#(cyc),pOldZ#(cyc),0.5)=1 Then pX#(cyc)=pOldX#(cyc)
      ;If ItemCollide(cyc,v,pX#(cyc),pZ#(cyc),0)=1 Then pX#(cyc)=pOldX#(cyc) : pZ#(cyc)=pOldZ#(cyc)  
      If DirPressed(cyc)=1 And (pReady(cyc)=1 Or matchstate=1) ;interact
       pNowhere(cyc)=pNowhere(cyc)+3
       If cRun(cyc)=1 Or matchstate=1 Then pFriction(cyc)=pFriction(cyc)+4 Else pFriction(cyc)=pFriction(cyc)+2
       If pFriction(cyc)=>20 And iType(v)=2 And pCarrying(cyc)=0 And iCarrier(v)=0 And ItemBusy(v)=0 Then ItemSit(cyc,v) : pFriction(cyc)=0
       If pFriction(cyc)=>20 And iClimbable#(iType(v))>0 And pCarrying(cyc)=0 And iCarrier(v)=0 And ItemBusy(v)=0
        PointEntity p(cyc),i(v)
        pYA#(cyc)=CleanAngle#(EntityYaw(p(cyc)))
        pAnim(cyc)=62 : pAnimTim(cyc)=-1 : pSitting(cyc)=v : pFriction(cyc)=0
       EndIf
      EndIf
     EndIf
    EndIf
   EndIf
  Next
 EndIf
 ;player blocks
 If pExcusedPlays(cyc)=0
  size#=7
  For v=1 To no_plays
   If pOldX#(cyc)<pX#(v)+size# And pOldX#(cyc)>pX#(v)-size# And pOldZ#(cyc)<pZ#(v)+size# And pOldZ#(cyc)>pZ#(v)-size# And cyc<>v
   Else
    excused=0
    If matchstate=<1 And pJob(cyc)<>1 Then excused=1
	If pX#(cyc)<pX#(v)+size# And pX#(cyc)>pX#(v)-size# And pZ#(cyc)<pZ#(v)+size# And pZ#(cyc)>pZ#(v)-size# And pY#(cyc)=>pY#(v) And pY#(cyc)<pY#(v)+15 And cyc<>v And excused=0
     If pOldX#(cyc)<pX#(v)+size# And pOldX#(cyc)>pX#(v)-size# Then pZ#(cyc)=pOldZ#(cyc)
     If pOldZ#(cyc)<pZ#(v)+size# And pOldZ#(cyc)>pZ#(v)-size# Then pX#(cyc)=pOldX#(cyc)
     If DirPressed(cyc)=1 Then pNowhere(cyc)=pNowhere(cyc)+2
	EndIf
   EndIf
  Next
 EndIf
End Function

;PROJECTION PARAMETERS
Function EnforceProjection(cyc)
 PositionEntity dummy,pX#(cyc),pY#(cyc),pZ#(cyc)
 RotateEntity dummy,pXA#(cyc),pYA#(cyc),pZA#(cyc)
 MoveEntity dummy,(EntityX(pLimb(cyc,12))/2.5),0,(EntityZ(pLimb(cyc,12))/2.5)
 pProjX#(cyc)=EntityX(dummy)
 pProjZ#(cyc)=EntityZ(dummy)
 ;check blocks
 If pExcusedWorld(cyc)=0 
  For v=1 To no_blocks
   doit=1
   If v=2 And pExcusedEdge(cyc)=1 Then doit=0
   If pProjX#(cyc)<wBlockX2#(v) And pProjX#(cyc)>wBlockX1#(v) And pProjZ#(cyc)<wBlockZ2#(v) And pProjZ#(cyc)>wBlockZ1#(v) And pY#(cyc)>wBlockY1#(v) And pY#(cyc)<wBlockY2#(v) And doit=1
    iterations=0
    Repeat
     iterations=iterations+1
     conflict=0
     doit=1
     If v=2 And pExcusedEdge(cyc)=1 Then doit=0
     If pProjX#(cyc)<wBlockX2#(v) And pProjX#(cyc)>wBlockX1#(v) And pProjZ#(cyc)<wBlockZ2#(v) And pProjZ#(cyc)>wBlockZ1#(v) And pY#(cyc)>wBlockY1#(v) And pY#(cyc)<wBlockY2#(v) And doit=1
      If pOldZ#(cyc)<wBlockZ2#(v) And pOldZ#(cyc)>wBlockZ1#(v)
       If pProjX#(cyc)>pOldProjX#(cyc) Then pX#(cyc)=pX#(cyc)-1
       If pProjX#(cyc)<pOldProjX#(cyc) Then pX#(cyc)=pX#(cyc)+1
      EndIf
      If pOldX#(cyc)<wBlockX2#(v) And pOldX#(cyc)>wBlockX1#(v)
       If pProjZ#(cyc)>pOldProjZ#(cyc) Then pZ#(cyc)=pZ#(cyc)-1
       If pProjZ#(cyc)<pOldProjZ#(cyc) Then pZ#(cyc)=pZ#(cyc)+1
      EndIf
      PositionEntity dummy,pX#(cyc),pY#(cyc),pZ#(cyc)
      RotateEntity dummy,pXA#(cyc),pYA#(cyc),pZA#(cyc)
 	  MoveEntity dummy,(EntityX(pLimb(cyc,12))/2.5),0,(EntityZ(pLimb(cyc,12))/2.5)
 	  pProjX#(cyc)=EntityX(dummy)
 	  pProjZ#(cyc)=EntityZ(dummy)
      conflict=1
     EndIf
     If iterations>1000 Then conflict=0
    Until conflict=0 
   EndIf
  Next
 EndIf
End Function

;CAMERA OPERATION
Function Camera()
 ;selection shorcuts
 If KeyDown(2) Then camType=1 : camtim=200
 If KeyDown(3) Then camType=2 : camtim=200
 If KeyDown(4) Then camType=3 : camtim=200
 If KeyDown(5) Then camType=4 : camtim=200
 If KeyDown(6) Then camType=7 : camtim=200
 If KeyDown(7) Then camType=8 : camtim=200
 If KeyDown(8) Then camType=11 : camtim=200
 If KeyDown(9) Then camType=12 : camtim=200
 If KeyDown(10) Then camType=16 : camtim=200
 If KeyDown(11) Then camType=0 : camtim=200
 If KeyDown(59) And keytim=0 Then camType=camType-1 : camtim=200 : keytim=6 : PlaySound sMenuSelect
 If KeyDown(60) And keytim=0 Then camType=camType+1 : camtim=200 : keytim=6 : PlaySound sMenuSelect
 If camType<0 Then camType=no_cams
 If camType>no_cams Then camType=0
 If KeyDown(61) And keytim=0 Then ZoomCamera() : camtim=200 : keytim=10 : PlaySound sMenuGo
 ;camfoc
 If KeyDown(12) And keytim=0
  camtim=200 : keytim=8 : PlaySound sMenuSelect
  Repeat 
   camFoc=camFoc-1 : satisfied=1
   If camFoc<1 Then camFoc=no_plays
   If pJob(camFoc)=2 And pOut(camFoc)=0 Then satisfied=0
  Until satisfied=1
 EndIf
 If KeyDown(13) And keytim=0
  camtim=200 : keytim=8 : PlaySound sMenuSelect
  Repeat 
   camFoc=camFoc+1 : satisfied=1
   If camFoc>no_plays Then camFoc=1
   If pJob(camFoc)=2 And pOut(camFoc)=0 Then satisfied=0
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
 If camType=1 ;low
  camTX#=pX#(camFoc) : camTY#=pY#(camFoc)+10 : camTZ#=pZ#(camFoc)-40
  camSpeed#=1 : camPoint=1 : camExcusedBlocks=0
 EndIf 
 If camType=2 ;mid
  camTX#=pX#(camFoc) : camTY#=pY#(camFoc)+30 : camTZ#=pZ#(camFoc)-55
  camSpeed#=1 : camPoint=1 : camExcusedBlocks=0 
 EndIf 
 If camType=3 ;close
  camTX#=pX#(camFoc) : camTY#=pY#(camFoc)+30 : camTZ#=pZ#(camFoc)-30
  camSpeed#=1 : camPoint=1 : camExcusedBlocks=0 
 EndIf 
 If camType=4 ;angled
  camTX#=pX#(camFoc)-25 : camTY#=pY#(camFoc)+40 : camTZ#=pZ#(camFoc)-50
  If screen=3 Then camSpeed#=1 : camPoint=1 : camExcusedBlocks=0
 EndIf 
 If camType=5 ;sideways
  camTX#=pX#(camFoc)-50 : camTY#=pY#(camFoc)+40 : camTZ#=pZ#(camFoc)
  camSpeed#=1 : camPoint=1 : camExcusedBlocks=0
 EndIf 
 If camType=6 ;behind
  camTX#=pX#(camFoc) : camTY#=pY#(camFoc)+40 : camTZ#=pZ#(camFoc)+50
  camSpeed#=1 : camPoint=1 : camExcusedBlocks=0 
 EndIf 
 If camType=7 ;normal (close)
  camTX#=pX#(camFoc) : camTY#=pY#(camFoc)+40 : camTZ#=pZ#(camFoc)-50
  camSpeed#=1 : camPoint=1 : camExcusedBlocks=0
 EndIf 
 If camType=8 ;normal
  camTX#=pX#(camFoc) : camTY#=pY#(camFoc)+50 : camTZ#=pZ#(camFoc)-65
  camSpeed#=1 : camPoint=1 : camExcusedBlocks=0 
 EndIf 
 If camType=9 ;normal(distant)
  camTX#=pX#(camFoc) : camTY#=pY#(camFoc)+60 : camTZ#=pZ#(camFoc)-80
  camSpeed#=1 : camPoint=1 : camExcusedBlocks=0 
 EndIf 
 If camType=10 ;high
  camTX#=pX#(camFoc) : camTY#=pY#(camFoc)+100 : camTZ#=pZ#(camFoc)-100
  camSpeed#=1 : camPoint=1 : camExcusedBlocks=0 
 EndIf 
 If camType=11 ;fan cam
  camTX#=0 : camTY#=40 : camTZ#=-61 : camPoint=1 : camSpeed#=1 : camExcusedBlocks=1
 EndIf 
 If camType=12 ;distant left
  camTX#=-150 : camTY#=100 : camTZ#=-75 : camPoint=1 : camSpeed#=1 : camExcusedBlocks=1
 EndIf
 If camType=13 ;distant centre
  camTX#=0 : camTY#=100 : camTZ#=-80 : camPoint=1 : camSpeed#=1 : camExcusedBlocks=1
 EndIf
 If camType=14 ;distant static
  camTX#=pX#(camFoc) : camTY#=90 : camTZ#=-175
  camXA#=20 : camYA#=0 : camZA#=1 : camPoint=0 : camSpeed#=0.4 : camExcusedBlocks=1
 EndIf
 If camType=15 ;first person
  PositionEntity dummy,pX#(camfoc),pY#(camfoc),pZ#(camfoc)
  RotateEntity dummy,0,pYA#(camfoc),0
  MoveEntity dummy,0,0,8
  camX#=EntityX(dummy) : camZ#=EntityZ(dummy)
  camY#=pY#(camFoc)+26 : camSpeed#=1 : camPoint=3 : camExcusedBlocks=1 
 EndIf 
 If camType=16 ;host's view
  If camFoc<>host And no_plays=>3 Then looker=host Else looker=2
  MoveEntity p(looker),0,0,8
  camX#=EntityX(p(looker)) : camZ#=EntityZ(p(looker)) : camY#=pY#(looker)+28
  camTX#=camX# : camTZ#=camZ# : camTY#=camY#
  camSpeed#=1 : camPoint=2 : camExcusedBlocks=1
  PositionEntity p(looker),pX#(looker),pY#(looker),pZ#(looker) 
 EndIf
 If camType=17 ;promo
  If camFoc=1 Then camTX#=pX#(camFoc)+5 Else camTX#=pX#(camFoc)-5
  camTY#=pY#(camFoc)+24 : camTZ#=pZ#(camFoc)-14
  camSpeed#=0.5 : camPoint=2 : camExcusedBlocks=0
 EndIf 
 If camType=18 ;over the top
  camTX#=pX#(camFoc) : camTY#=pY#(camFoc)+70 : camTZ#=pZ#(camFoc)-15
  camXA#=70 : camYA#=0 : camZA#=0
  camSpeed#=1 : camPoint=0 : camExcusedBlocks=0
 EndIf
 If camType=19 ;blueprint
  camTX#=0 : camTY#=325 : camTZ#=50
  camXA#=70 : camYA#=0 : camZA#=0
  camSpeed#=2 : camPoint=0 : camExcusedBlocks=1
 EndIf 
 If camType=0 ;controllable
  If KeyDown(36) Then camTX#=camTX#-1
  If KeyDown(38) Then camTX#=camTX#+1
  If KeyDown(23) Then camTZ#=camTZ#+1
  If KeyDown(37) Then camTZ#=camTZ#-1
  If KeyDown(35) Then camTY#=camTY#-1
  If KeyDown(21) Then camTY#=camTY#+1
  camExcusedBlocks=0 : camPoint=1 : camSpeed#=1
 EndIf 
 ;find  
 If camspeed#>pDefSpeed#(camFoc)-0.1 Then camspeed#=pDefSpeed#(camFoc)-0.1
 If matchstate=<1 Or pInjured(camFoc)>0 Or pAnim(camFoc)=72 Or pAnim(camFoc)=101 Or pAnim(camFoc)=41 Then camSpeed#=0.3
 ;If camX#<camTX#-50 Or camX#>camTX#+50 Or camZ#<camTZ#-50 Or camZ#>camTZ#+50
  ;If matchstate>1 Then camspeed#=camspeed#*2
 ;EndIf
 If camX#<camTX# Then camX#=camX#+camSpeed#
 If camX#>camTX# Then camX#=camX#-camSpeed#
 If camY#<camTY# Then camY#=camY#+camSpeed#
 If camY#>camTY# Then camY#=camY#-camSpeed#
 If camZ#<camTZ# Then camZ#=camZ#+camSpeed#
 If camZ#>camTZ# Then camZ#=camZ#-camSpeed#
 ;CHECK LOCATION
 If camExcusedBlocks=0
  For v=1 To no_blocks
   If camOldX#<wBlockX2#(v) And camOldX#>wBlockX1#(v) And camOldZ#<wBlockZ2#(v) And camOldZ#>wBlockZ1#(v)
   Else
    If camX#<wBlockX2#(v) And camX#>wBlockX1#(v) And camZ#<wBlockZ2#(v) And camZ#>wBlockZ1#(v) And camY#>wBlockY1#(v) And camY#<wBlockY2#(v) And wBlockCam(v)=1 And camExcusedBlock(v)=0
     ;If camOldX#<wBlockX2#(v) And camOldX#>wBlockX1#(v) Then camZ#=camOldZ#
     If camOldZ#<wBlockZ2#(v) And camOldZ#>wBlockZ1#(v) Then camX#=camOldX#
    EndIf
   EndIf
  Next
 EndIf
 If camType<>8 And camType<>9 And camZ#<-75 Then camZ#=-75
 ;CHECK OBSCURITIES
 If matchstate=>3 Then GhostScenery()
 ;POSITION CAMERA
 PositionEntity cam,camX#,camY#,camZ#
 ;point camera
 If camPoint=0 Then RotateEntity cam,camXA#,camYA#,camZA# ;static to specification
 If camPoint=1 ;mid char's location
  If pProjection(camFoc)=0 Then PositionEntity camPivot,pX#(camFoc),pY#(camFoc)+20,pZ#(camFoc)
  If pProjection(camFoc)=1 Then PositionEntity camPivot,pProjX#(camFoc),pY#(camFoc)+20,pProjZ#(camFoc)
  PointEntity cam,camPivot 
 EndIf
 If camPoint=2 Then PointEntity cam,pLimb(camFoc,1) ;char's head
 If camPoint=3 And dummy>0 ;first person
  PositionEntity dummy,pX#(camfoc),pY#(camfoc)+25,pZ#(camfoc)
  RotateEntity dummy,0,pYA#(camfoc),0
  MoveEntity dummy,0,0,25
  PointEntity cam,dummy 
 EndIf
 ;promo issues
 If matchstate=0 Then PointEntity cam,vidScreen 
 If matchstate=2 And promo=3 And promoTim>250 And promoTim<400 And promoStage=4 Then PointEntity cam,vidScreen : vid=4
 If matchstate=2 And promo=20 And promoTim>375 And promoTim<510 And promoStage=2 Then PointEntity cam,FindChild(arena,"crowder02")
 If matchstate=2 And promo=23 And promoTim>700 And promoTim<900 And promoStage=4
  If optHost=1 Then looker=pLimb(3,10) Else looker=FindChild(arena,"crowder02")
  PointEntity cam,looker 
 EndIf
 If matchstate=2 And promo=28 And promoTim>225 And promoTim<360 And promoStage=3 And ChannelPlaying(chLine(2))=0 Then PointEntity cam,FindChild(arena,"crowder02")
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
 ;video wall
 If ((camZ#<199 And pZ#(camFoc)>199) Or (camZ#>179 And pZ#(camFoc)<179)) And pX#(camFoc)=>-112 And pX#(camFoc)=<112 ;And camY#>0 And camY#<140
  If Ghosted(1)=0
   EntityAlpha FindChild(arena,"Wall03"),0.35
   EntityAlpha FindChild(arena,"Screen"),0.35
   EntityAlpha FindChild(arena,"Video"),0.35
   EntityAlpha FindChild(arena,"Curtain"),0.35
   Ghosted(1)=1
  EndIf
  camExcusedBlock(5)=1
  camExcusedBlock(6)=1
  camExcusedBlock(15)=1
 Else
  If Ghosted(1)=1
   EntityAlpha FindChild(arena,"Wall03"),1
   EntityAlpha FindChild(arena,"Screen"),1
   EntityAlpha FindChild(arena,"Video"),1
   EntityAlpha FindChild(arena,"Curtain"),0.8
   Ghosted(1)=0
  EndIf
 EndIf
 ;west doorway
 If ((camZ#<79 And pZ#(camFoc)>79) Or (camZ#>59 And pZ#(camFoc)<59)) And pX#(camFoc)=>-285 And pX#(camFoc)=<-112 ;And camY#>0 And camY#<140
  If Ghosted(2)=0 Then EntityAlpha FindChild(arena,"Wall01"),0.35 : Ghosted(2)=1
  camExcusedBlock(7)=1
  camExcusedBlock(8)=1
 Else
  If Ghosted(2)=1 Then EntityAlpha FindChild(arena,"Wall01"),1 : Ghosted(2)=0
 EndIf
 ;east doorway
 If ((camZ#<79 And pZ#(camFoc)>79) Or (camZ#>59 And pZ#(camFoc)<59)) And pX#(camFoc)=>111 And pX#(camFoc)=<285 ;And camY#>0 And camY#<140
  If Ghosted(3)=0 Then EntityAlpha FindChild(arena,"Wall05"),0.35 : Ghosted(3)=1
  camExcusedBlock(9)=1
  camExcusedBlock(10)=1
 Else
  If Ghosted(3)=1 Then EntityAlpha FindChild(arena,"Wall05"),1 : Ghosted(3)=0
 EndIf
 ;west wall
 If ((camX#<-133 And pX#(camFoc)>-133) Or (camX#>-112 And pX#(camFoc)<-112)) And pZ#(camFoc)=>59 And pZ#(camFoc)=<360 ;And camY#>0 And camY#<140
  If Ghosted(4)=0 Then EntityAlpha FindChild(arena,"Wall02"),0.35 : Ghosted(4)=1
  camExcusedBlock(3)=1
  camExcusedBlock(7)=1
  camExcusedBlock(8)=1
 Else
  If Ghosted(4)=1 Then EntityAlpha FindChild(arena,"Wall02"),1 : Ghosted(4)=0
 EndIf
 ;east wall
 If ((camX#<111 And pX#(camFoc)>111) Or (camX#>130 And pX#(camFoc)<130)) And pZ#(camFoc)=>59 And pZ#(camFoc)=<360 ;And camY#>0 And camY#<140
  If Ghosted(5)=0 Then EntityAlpha FindChild(arena,"Wall04"),0.35 : Ghosted(5)=1
  camExcusedBlock(4)=1
  camExcusedBlock(9)=1
  camExcusedBlock(10)=1
 Else
  If Ghosted(5)=1 Then EntityAlpha FindChild(arena,"Wall04"),1 : Ghosted(5)=0
 EndIf
 ;ceiling
 If camY#>120
  If Ghosted(6)=0 Then EntityAlpha FindChild(arena,"Ceiling"),0.1 : Ghosted(6)=1
 Else
  If Ghosted(6)=1 Then EntityAlpha FindChild(arena,"Ceiling"),1 : Ghosted(6)=0
 EndIf
End Function

;////////////////// UTILITY FUNCTIONS /////////////////////////
;GET CLEAN ANGLE
Function CleanAngle#(a#)
 value#=a#
 If a#<0 Then value#=360-(a#-a#-a#)
 If a#>360 Then value#=a#-360
 Return value#
End Function

;GET BEST ANGLE ROUTE
Function BestRoute(sA#,tA#,speed#)
 If sA#<tA# Then value=speed# Else value=-speed#
 If sA#>270 And tA#<90 Then value=speed#
 If sA#<90 And tA#>270 Then value=-speed#
 Return value
End Function

;OPPONENT IN RANGE?
Function InRange(cyc,v,width,depth)
 value=0
 If cyc<>v
  PositionEntity dummy,pX#(cyc),pY#(cyc),pZ#(cyc)
  RotateEntity dummy,pXA#(cyc),pYA#(cyc),pZA#(cyc)
  MoveEntity dummy,-width,0,-2
  ;find collision
  For countX=0 To width*2
   For countZ=0 To depth
    MoveEntity dummy,0,0,0.5
    If EntityX(dummy)>pX#(v)-5 And EntityX(dummy)<pX#(v)+5 And EntityZ(dummy)>pZ#(v)-5 And EntityZ(dummy)<pZ#(v)+5 And pY#(cyc)>pY#(v)-25 And pY#(cyc)<pY#(v)+25
     value=1 
    EndIf
   Next
   MoveEntity dummy,1,0,0
  Next
 EndIf
 Return value
End Function

;OPPONENT IN VICINITY?
Function InVicinity(cyc,v,range)
 value=0
 If pX#(cyc)<pX#(v)+range And pX#(cyc)>pX#(v)-range And pZ#(cyc)<pZ#(v)+range And pZ#(cyc)>pZ#(v)-range And pY#(cyc)>pY#(v)-25 And pY#(cyc)<pY#(v)+25 And cyc<>v
  value=1
 EndIf
 Return value
End Function

;ITEM COLLISION
Function ItemCollide(cyc,v,x#,z#,offset#)
 value=0
 If v<>pCarrying(cyc)
  PositionEntity dummy,iX#(v),iY#(v),iZ#(v)
  RotateEntity dummy,0,iA#(v),0
  MoveEntity dummy,-(iDimX#(iType(v))+offset#),0,0
  MoveEntity dummy,0,0,-(iDimZ#(iType(v))+offset#)
  ;find collision
  For countX=1 To (iDimX#(iType(v))+offset#)*2
   For countZ=1 To (iDimZ#(iType(v))+offset#)*2
    MoveEntity dummy,0,0,1
    If x#>EntityX(dummy)-3 And x#<EntityX(dummy)+3 And z#>EntityZ(dummy)-3 And z#<EntityZ(dummy)+3 And pY#(cyc)>iY#(v)-5 And pY#(cyc)<iY#(v)+10
     value=1 
    EndIf
   Next
   MoveEntity dummy,0,0,-(iDimZ#(iType(v))+offset#)*2
   MoveEntity dummy,1,0,0
  Next
 EndIf
 Return value
End Function

;ITEM IN VICINITY?
Function ItemInVicinity(cyc,v,range)
 value=0
 If pX#(cyc)<iX#(v)+range And pX#(cyc)>iX#(v)-range And pZ#(cyc)<iZ#(v)+range And pZ#(cyc)>iZ#(v)-range And pY#(cyc)=>iY#(v) And pY#(cyc)<iY#(v)+15
  value=1
 EndIf
 Return value
End Function

;ITEM IN RANGE FOR SITTING
Function ItemSit(cyc,v)
 value=0
 PositionEntity dummy,iX#(v),iY#(v),iZ#(v)
 RotateEntity dummy,0,iA#(v),0
 MoveEntity dummy,-4,0,0
 ;find collision
 For countX=1 To 8
   For countZ=1 To 15
    MoveEntity dummy,0,0,1
    If pX#(cyc)>EntityX(dummy)-3 And pX#(cyc)<EntityX(dummy)+3 And pZ#(cyc)>EntityZ(dummy)-3 And pZ#(cyc)<EntityZ(dummy)+3 And pY#(cyc)>iY#(v)-5 And pY#(cyc)<iY#(v)+10
     value=1 : Exit
    EndIf
   Next
   MoveEntity dummy,0,0,-15
   MoveEntity dummy,1,0,0
   If value=1 Then Exit
 Next
 If value=1 Then pYA#(cyc)=iA#(v) : pAnim(cyc)=2 : pAnimTim(cyc)=0 : pSitting(cyc)=v
End Function

;CHECK IF ITEM IS BUSY
Function ItemBusy(cyc)
 value=0
 For v=1 To no_plays
  If pSitting(v)=cyc Then value=v
 Next
 Return value
End Function

;WEAPON COLLISION
Function WeaponCollide(cyc,v,x#,z#,offset#)
 value=0
 If x#<weapX#(v)+(weapDim#(weapType(v))+offset#) And x#>weapX#(v)-(weapDim#(weapType(v))+offset#) And z#<weapZ#(v)+(weapDim#(weapType(v))+offset#) And z#>weapZ#(v)-(weapDim#(weapType(v))+offset#) And pY#(cyc)>weapY#(v)-5 And pY#(cyc)<weapY#(v)+10 And weapCarrier(v)=0 And weapAnim(v)=0
  value=1
 EndIf
 Return value
End Function

;FLYING WEAPON COLLISION
Function FlyingWeaponCollide(cyc,hostile)
 ;players
 If hostile=1
 For v=1 To no_plays
  If weapX#(cyc)<pX#(v)+10 And weapX#(cyc)>pX#(v)-10 And weapZ#(cyc)<pZ#(v)+10 And weapZ#(cyc)>pZ#(v)-10 And weapY#(cyc)=>pY#(v) And weapY#(cyc)<pY#(v)+26
   connected=0
   If weapY#(cyc)=>2 And AttackViable(v)=1 And weapHit(cyc,v)=0
    connected=1
    If weapY#(cyc)=>20 Then pAnim(v)=20 : pAnimTim(v)=-1 : Blade(v,8) : pDazeTim(v)=Rnd(-50,200) : Spurt(pX#(v),pY#(v)+25,pZ#(v),1)
    If weapY#(cyc)<20 Then pAnim(v)=21 : pAnimTim(v)=-1 : Scar(v,2)
   EndIf
   If weapY#(cyc)<10 And StompViable(v)=1 And weapHit(cyc,v)=0
    connected=1 : Scar(v,2) : Spurt(pX#(v),pY#(v)+6,pZ#(v),1)
    StompedAnims(v)
   EndIf
   If connected=1
    If weapHit(cyc,v)=0
     PlaySound weapSound(weapType(cyc)) : PlaySound sPain(3) : Pop(0,Rnd(2,9),0)
     If weapType(cyc)=10 Or weapType(cyc)=11 Then ProduceSound(sImpact4,22000,1)
     pHealth(v)=pHealth(v)-weapDamage(weapType(cyc)) : pHP(v)=pHP(v)-5
     If weapBurning(cyc)=1
      PlaySound sBurn : PlaySound sPain(3)
      pHealth(v)=pHealth(v)-weapDamage(weapType(cyc))
     EndIf
    EndIf
    weapHit(cyc,v)=1
    weapA#(cyc)=weapA#(cyc)+Rnd(-50,50) : weapFlight#(cyc)=0.5 : weapFlySpeed#(cyc)=-0.2
    RiskExplode(cyc,-1)
   EndIf
  EndIf
 Next
 EndIf
 ;blocks
 For v=1 To no_blocks
   If weapOldX#(cyc)<wBlockX2#(v) And weapOldX#(cyc)>wBlockX1#(v) And weapOldZ#(cyc)<wBlockZ2#(v) And weapOldZ#(cyc)>wBlockZ1#(v)
   Else
	If weapX#(cyc)<wBlockX2#(v) And weapX#(cyc)>wBlockX1#(v) And weapZ#(cyc)<wBlockZ2#(v) And weapZ#(cyc)>wBlockZ1#(v) And weapY#(cyc)>wBlockY1#(v) And weapY#(cyc)<wBlockY2#(v) And v<>2
     If weapOldX#(cyc)<wBlockX2#(v) And weapOldX#(cyc)>wBlockX1#(v) Then weapZ#(cyc)=weapOldZ#(cyc)
	 If weapOldZ#(cyc)<wBlockZ2#(v) And weapOldZ#(cyc)>wBlockZ1#(v) Then weapX#(cyc)=weapOldX#(cyc) 
	 weapA#(cyc)=weapA#(cyc)+Rnd(-90,90) : weapFlySpeed#(cyc)=-0.5
	 ProduceSound(weapSound(weapType(cyc)),22000,0) : RiskExplode(cyc,-1)
	EndIf
   EndIf
 Next
 randy=Rnd(0,3)
 If optCage=1 And randy>0 And weapGround#(cyc)=wStage# And weapZ#(cyc)<71
  weapZ#(cyc)=weapOldZ#(cyc) : weapA#(cyc)=Rnd(140,220)
  weapFlySpeed#(cyc)=-0.5 : ProduceSound(weapSound(weapType(cyc)),22000,0)
 EndIf
 ;world limits
 If weapX#(cyc)<wEast# Then weapX#(cyc)=wEast#
 If weapX#(cyc)>wWest# Then weapX#(cyc)=wWest#
 If weapZ#(cyc)<wSouth# Then weapZ#(cyc)=wSouth#
 If weapZ#(cyc)>wNorth# Then weapZ#(cyc)=wNorth#
 ;items
 For v=1 To no_items
  If weapX#(cyc)<iX#(v)+10 And weapX#(cyc)>iX#(v)-10 And weapZ#(cyc)<iZ#(v)+10 And weapZ#(cyc)>iZ#(v)-10 And weapY#(cyc)>iY#(v) And weapY#(cyc)<iY#(v)+10
   If iState(v)=0 And weapFlySpeed#(cyc)>0 Then weapFlight#(cyc)=0.5 : weapA#(cyc)=weapA#(cyc)+Rnd(-90,90) : weapFlySpeed#(cyc)=-0.5
   If weapBurning(cyc)=1 Then IgniteItem(v)
   RiskExplode(cyc,3)
  EndIf
 Next
End Function

;SMASH ITEMS
Function Smash(cyc,x#,z#)
 ;items
 For v=1 To no_items
  If x#<iX#(v)+30 And x#>iX#(v)-30 And z#<iZ#(v)+30 And z#>iZ#(v)-30 And pY#(cyc)>iY#(v)-5 And pY#(cyc)<iY#(v)+10
   If iType(v)=0 And iState(v)=0 Then ranger=2 Else ranger=0
   If ItemCollide(cyc,v,x#,z#,ranger)=1
    ProduceSound(iSound(iType(v)),22000,1)
    If iType(v)=16 Then ProduceSound(sGlass,22000,0)
    If iExplodable(iType(v))=1 And iState(v)=0
     Spurt(x#,pY#(cyc)+6,z#,4)
     randy=Rnd(0,2)
     If randy=0 Then Explode(iX#(v),iY#(v),iZ#(v),iA#(v),1)
    EndIf
    If iState(v)=0 Then iState(v)=1 : Animate i(v),3,1,0 Else Animate i(v),3,1.5,1
    iX#(v)=iX#(v)+Rnd(-5,5) : iZ#(v)=iZ#(v)+Rnd(-5,5) : iA#(v)=iA#(v)+Rnd(-30,30)
    pHealth(cyc)=pHealth(cyc)-iDamage(iType(v)) : pHP(cyc)=pHP(cyc)-5
    pDT(cyc)=pDT(cyc)+(10*iDamage(iType(v))) : Pop(cyc,Rnd(2,8),0)
    Blade(cyc,8) : Scar(cyc,iDamage(iType(v))) : Injure(cyc,100)
    Spurt(x#,pY#(cyc)+6,z#,1) : Gore(x#,pY#(cyc),z#,Rnd(4,12),1)
    If iType(v)=10 Then EntityTexture FindChild(i(v),"Screen"),tVideo(10)
    If iBurning(v)=1
     PlaySound sBurn : PlaySound sPain(3)
     pHealth(cyc)=pHealth(cyc)-iDamage(iType(v)) : pHP(cyc)=0
     pDT(cyc)=pDT(cyc)+(5*iDamage(iType(v))) : Pop(cyc,Rnd(2,9),0)
     Blade(cyc,10) : Scar(cyc,iDamage(iType(v))) : Injure(cyc,100)
     Spurt(x#,pY#(cyc)+6,z#,2)
     randy=Rnd(0,3)
     If randy=0 Then IgnitePlayer(cyc)
    EndIf
    If BloodSoaked(cyc)=1 And optBlood=1
     For count=1 To CountChildren(i(v))
      randy=Rnd(0,3)
      If randy=0 Then EntityTexture GetChild(i(v),count),tScar(Rnd(1,4)),0,2
     Next
    EndIf
    If iCarrier(v)>0 Then pAnim(iCarrier(v))=21 : pAnimTim(iCarrier(v))=0
    ShatterItem(v,1)
   EndIf
  EndIf
 Next
 ;weapons
 For v=1 To no_weaps
  If WeaponCollide(cyc,v,x#,z#,-2)=1
   ProduceSound(weapSound(weapType(v)),22000,1)
   If weapType(v)=10 Or weapType(v)=11 Then ProduceSound(sImpact4,22000,1)
   Animate weap(v),3,Rnd(2,4)
   weapX#(v)=weapX#(v)+Rnd(-5,5) : weapZ#(v)=weapZ#(v)+Rnd(-5,5) : weapA#(v)=weapA#(v)+Rnd(-30,30)
   pHealth(cyc)=pHealth(cyc)-weapDamage(weapType(v)) : pHP(cyc)=pHP(cyc)-5
   pDT(cyc)=pDT(cyc)+(5*weapDamage(weapType(v))) : Pop(cyc,Rnd(2,8),0)
   Blade(cyc,16) : Scar(cyc,weapDamage(weapType(v))) : Injure(cyc,200)
   Spurt(x#,pY#(cyc)+5,z#,1) : Gore(x#,pY#(cyc),z#,Rnd(3,8),1)
   If weapBurning(v)=1
    PlaySound sBurn : PlaySound sPain(3) : Pop(cyc,Rnd(2,9),0)
    pHealth(cyc)=pHealth(cyc)-weapDamage(weapType(v)) : pHP(cyc)=0
    Blade(cyc,20) : Scar(cyc,weapDamage(weapType(v))) : Injure(cyc,200)
    Spurt(x#,pY#(cyc)+5,z#,2)
   EndIf
   If BloodSoaked(cyc)=1
    For count=1 To CountChildren(weap(v))
     randy=Rnd(0,1)
     If randy=0 Then EntityTexture GetChild(weap(v),count),tScar(Rnd(1,4)),0,2
    Next
   EndIf
   RiskExplode(v,0)
  EndIf
 Next
 ;PLAYERS
 For v=1 To no_plays
  ;standing players
  If AttackViable(v)=1 And cyc<>v And pAnim(cyc)<>22 And pAnim(cyc)<>23
   If x#<pX#(v)+6 And x#>pX#(v)-6 And z#<pZ#(v)+6 And z#>pZ#(v)-6 And pY#(cyc)>pY#(v)-5 And pY#(cyc)<pY#(v)+10
	PlaySound sHit(3) : PlaySound sPain(3)
	pAnim(v)=21 : pAnimTim(v)=0 : Pop(cyc,Rnd(2,8),0)
	pHealth(v)=pHealth(v)-2 : pHP(v)=pHP(v)-10 : pHP(cyc)=0 
	Scar(cyc,1) : Scar(v,1) : Injure(cyc,100) : Injure(v,200)
   EndIf
  EndIf
  ;grounded players
  If StompViable(v)=1 And cyc<>v And pAnim(cyc)<>16
   If x#<pX#(v)+10 And x#>pX#(v)-10 And z#<pZ#(v)+10 And z#>pZ#(v)-10 And pY#(cyc)>pY#(v)-5 And pY#(cyc)<pY#(v)+10
	PlaySound sHit(3) : PlaySound sPain(3)
	StompedAnims(v)
	pHealth(v)=pHealth(v)-2 : Scar(cyc,1) : Scar(v,1)
	Injure(cyc,50) : Injure(v,200) : Pop(cyc,Rnd(2,8),0)
    If pBurning(v)=1
     PlaySound sBurn : PlaySound sPain(3)
     pHealth(cyc)=pHealth(cyc)-5 : pHP(cyc)=0
     Scar(cyc,3) : Injure(cyc,200)
    EndIf
   EndIf
  EndIf
 Next
 ;cage
 If optCage=1 And z#<75
  ProduceSound(sTrash,22000,1)
  pHealth(cyc)=pHealth(cyc)-5 : pHP(cyc)=pHP(cyc)-5
  pDT(cyc)=pDT(cyc)+50 : Pop(cyc,Rnd(2,8),0)
  Blade(cyc,6) : Scar(cyc,5) : Injure(cyc,150)
  Spurt(x#,pY#(cyc)+6,z#,1) : Gore(x#,pY#(cyc),z#,Rnd(4,10),1) : cagetim=0
 EndIf
End Function

;SHATTER ITEM
Function ShatterItem(cyc,style)
 If style=0 Then texturi=tGlass
 If style=1 And iType(cyc)=13 Then texturi=tShards1
 If style=1 And iType(cyc)<>13 Then texturi=tShards2
 If iType(cyc)=13 Then EntityTexture FindChild(i(cyc),"Glass"),texturi ;glass pane
 If iType(cyc)=14 ;glass box
  For count=1 To 6
   EntityTexture FindChild(i(cyc),"Face"+count),texturi
  Next
 EndIf
 If iType(cyc)=16 ;glass cabinet
  EntityTexture FindChild(i(cyc),"Box09"),texturi
  EntityTexture FindChild(i(cyc),"Box10"),texturi
 EndIf
End Function

;BLADE
Function Blade(cyc,degree)    
 randy=Rnd(0,degree)
 If randy=0
  ;pHeat(cyc)=pHeat(cyc)+Rnd(1,5)
  pBloody(cyc)=pBloody(cyc)+1 : Pop(cyc,Rnd(2,9),0)
  If optBlood=0 Then pBloody(cyc)=1
  If pBloody(cyc)=2 Or pBloody(cyc)=3 Then PlaySound sBleed : pDazeTim(cyc)=pDazeTim(cyc)+Rnd(100,250)
  If pBloody(cyc)>3 Then pBloody(cyc)=3
  randy=Rnd(0,5) ;lose accessories!
  If randy=0 And charHat(pChar(cyc))=1 Then HideEntity FindChild(p(cyc),"Hat")
  If randy=0 And (charHat(pChar(cyc))=2 Or charHat(pChar(cyc))=3) Then HideEntity FindChild(p(cyc),"CapA")
  If randy=0 And (charHat(pChar(cyc))=4 Or charHat(pChar(cyc))=5) Then HideEntity FindChild(p(cyc),"CapB")
  If randy=1 And charSpecs(pChar(cyc))>0 Then HideEntity FindChild(p(cyc),"Specs")
  If randy=2 And charSpecs(pChar(cyc))>0 Then HideEntity FindChild(p(cyc),"LensA")
  If randy=3 And charSpecs(pChar(cyc))>0 Then HideEntity FindChild(p(cyc),"LensB")
  If pBloody(cyc)>0 Then EntityTexture pLimb(cyc,1),tBlood(pBloody(cyc)),0,2
 EndIf
End Function

;SCAR
Function Scar(cyc,degree) 
 If degree<1 Then degree=1
 For count=1 To degree
   limber=Rnd(-1,18)
   If limber=>2
    doit=1
    If pScarred(cyc,limber)=>1 And degree=<2 Then doit=0
    If optBlood=0 And pScarred(cyc,limber)=>1 Then doit=0
    If doit=1 Then pScarred(cyc,limber)=pScarred(cyc,limber)+1
    If pScarred(cyc,limber)=>3 And pScarred(cyc,limber)=<4 Then PlaySound sBleed
    If pScarred(cyc,limber)>4 Then pScarred(cyc,limber)=4
    If limber<>2 Then EntityTexture pLimb(cyc,limber),tScar(pScarred(cyc,limber)),0,2
    If limber=2 And charHair(pChar(cyc))>0 ;apply to all hairstyles
     For count=1 To no_hairLimbs
      EntityTexture FindChild(p(cyc),textHairLimb$(count)),tScar(pScarred(cyc,limber)),0,2
     Next
    EndIf
   EndIf
 Next
 ;lose limbs!!!
 If degree>2 And optLimbs=1
  If pScarred(cyc,4)=4 And pScarred(cyc,6)=4 And pLimbIntact(cyc,6)=1 And pLimbIntact(cyc,8)=0 Then LoseLimb(cyc,6,4) ;right bicep
  If pScarred(cyc,5)=4 And pScarred(cyc,7)=4 And pLimbIntact(cyc,7)=1 And pLimbIntact(cyc,9)=0 Then LoseLimb(cyc,7,5) ;left bicep
  If pScarred(cyc,6)=4 And pScarred(cyc,8)=4 And pLimbIntact(cyc,8)=1 And pLimbIntact(cyc,10)=0 Then LoseLimb(cyc,8,6) ;right arm
  If pScarred(cyc,7)=4 And pScarred(cyc,9)=4 And pLimbIntact(cyc,9)=1 And pLimbIntact(cyc,11)=0 Then LoseLimb(cyc,9,7) ;left arm
  If pScarred(cyc,8)=4 And pScarred(cyc,10)=4 And pLimbIntact(cyc,10)=1 Then LoseLimb(cyc,10,8) ;right hand
  If pScarred(cyc,9)=4 And pScarred(cyc,11)=4 And pLimbIntact(cyc,11)=1 Then LoseLimb(cyc,11,9) ;left hand
  If pScarred(cyc,12)=4 And pScarred(cyc,13)=4 And pLimbIntact(cyc,13)=1 And pLimbIntact(cyc,15)=0 Then LoseLimb(cyc,13,12) ;right thigh
  If pScarred(cyc,12)=4 And pScarred(cyc,14)=4 And pLimbIntact(cyc,14)=1 And pLimbIntact(cyc,16)=0 Then LoseLimb(cyc,14,12) ;left thigh
  If pScarred(cyc,13)=4 And pScarred(cyc,15)=4 And pLimbIntact(cyc,15)=1 And pLimbIntact(cyc,17)=0 Then LoseLimb(cyc,15,13) ;right leg
  If pScarred(cyc,14)=4 And pScarred(cyc,16)=4 And pLimbIntact(cyc,16)=1 And pLimbIntact(cyc,18)=0 Then LoseLimb(cyc,16,14) ;left leg
  If pScarred(cyc,15)=4 And pScarred(cyc,17)=4 And pLimbIntact(cyc,17)=1 Then LoseLimb(cyc,17,15) ;right foot
  If pScarred(cyc,16)=4 And pScarred(cyc,18)=4 And pLimbIntact(cyc,18)=1 Then LoseLimb(cyc,18,16) ;left foot
  If pScarred(cyc,2)=4 And pBloody(cyc)=>2 And pLimbIntact(cyc,1)=1 And pLimbIntact(cyc,2)=1 And charHair(pChar(cyc))>0 Then LoseLimb(cyc,2,1) ;hair!!!
  If pScarred(cyc,3)=4 And pScarred(cyc,4)=4 And pScarred(cyc,5)=4 And pBloody(cyc)=>3 And pLimbIntact(cyc,1)=1 Then LoseLimb(cyc,1,3) ;head!!!
 EndIf
End Function

;LOSE LIMB!
Function LoseLimb(cyc,limb,source)
 PlaySound sBleed : PlaySound sHit(4) : PlaySound sPain(4)
 Spurt(pX#(cyc),pY#(cyc)+5,pZ#(cyc),2) 
 Spurt(pX#(cyc),pY#(cyc)+5,pZ#(cyc),1)
 Spurt(pX#(cyc),pY#(cyc)+5,pZ#(cyc),2)
 Gore(pX#(cyc),pY#(cyc),pZ#(cyc),Rnd(7,12),1)
 If pInjured(cyc)=0 Then pInjured(cyc)=1
 HideEntity pLimb(cyc,limb) : pLimbIntact(cyc,limb)=0 
 If source=1 Then EntityTexture pLimb(cyc,source),tScar(4),0,6 Else EntityTexture pLimb(cyc,source),tScar(5),0,4
 If (limb=1 Or limb=2) And charHair(pChar(cyc))>0
  For count=1 To no_hairLimbs
   EntityAlpha FindChild(p(cyc),textHairLimb$(count)),0
  Next
 EndIf
End Function

;CHECK IF BLOODSOAKED!
Function BloodSoaked(cyc)
 value=0 : wounds=0
 For limber=0 To 18
   If pScarred(cyc,limber)=>2 Then wounds=wounds+1
 Next
 If wounds=>3 Then value=1
 Return value
End Function

;INJURE
Function Injure(cyc,degree)    
 randy=Rnd(0,degree)
 If randy=0 And pInjured(cyc)=0
  Pop(cyc,Rnd(2,8),0) : PlaySound sPain(4)
  pInjured(cyc)=1 : pHealth(cyc)=pHealth(cyc)-5;/2
 EndIf
End Function

;CHECK DIRECTIONS EMPLOYED
Function DirPressed(cyc)
 If cLeft(cyc)=1 Or cRight(cyc)=1 Or cUp(cyc)=1 Or cDown(cyc)=1 Then value=1 Else value=0
 Return value
End Function

;CHECK ACTIONS ARE EMPLOYED
Function ActionPressed(cyc)
 If cAttack(cyc)=1 Or cGrab(cyc)=1 Or cRun(cyc)=1 Or cPick(cyc)=1 Then value=1 Else value=0
 Return value
End Function

;PRODUCE VARIANT SOUND
Function ProduceSound(sound,pitch,vol#)
 p1=pitch-(pitch/8)
 p2=pitch+(pitch/12)
 pitcher=Rnd(p1,p2)
 If vol#=0 Then vol#=Rnd(0.5,1.2)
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
 ;If vol#>vCrowd# Then vol#=vCrowd#
 If vol#=0 Then vol#=Rnd(0.3,1.1)
 SoundVolume sCrowd(sound),vol#
 ;SoundPitch sCrowd(sound),pCrowd# 
 If optCrowd>0 Then PlaySound sCrowd(sound)
End Function

;PLAY A REMARK
Function PlayRemark(cyc,vol#)
 If pJob(cyc)<>1
  If vol#=0 Then vol#=Rnd(0.6,1.5)
  If pJob(cyc)=0 Then remarker=Rnd(1,2) Else remarker=1
  If pRemark(cyc,remarker)>0
   chRemark(cyc)=PlaySound(pRemark(cyc,remarker))
   ChannelVolume chRemark(cyc),vol#
   ChannelPitch chRemark(cyc),pVoice(cyc)
   pSpeaking(cyc)=1 : pSpeak(cyc)=1
  EndIf
 EndIf
End Function

;NEAR GROUNDED OPPONENT?
Function NearGrounded(cyc,range)
 grounder=0
 For v=1 To no_plays
   If StompViable(v)=1 And InVicinity(cyc,v,range*3)=1
    If InRange(cyc,v,3,range)=1 Then grounder=v
   EndIf
 Next
 Return grounder
End Function

;OPPONENT BEING CHECKED?
Function BeingChecked(cyc)
 value=0
 For v=1 To no_plays
  If pJob(v)=1 And pAnim(v)=80 And pRefVictim(v)=cyc Then value=1
 Next
 Return value
End Function

;PLAYER ISOLATED FROM THREAT?
Function Isolated(cyc,range)
 alone=1
 For v=1 To no_plays
  If InVicinity(cyc,v,range)=1 Then alone=0
 Next
 Return alone
End Function

;ELIIMNATION CONDITIONS
Function WorthaLook(cyc)
 value=0
 ;normal KO rules
 If (matchtype=1 Or matchtype=4) And pJob(cyc)=0 And pEliminated(cyc)=0 And pHealth(cyc)=<50 And pDT(cyc)>25 Then value=1
 ;injury rules
 If (matchtype=2 Or matchtype=4) And pJob(cyc)=0 And pEliminated(cyc)=0 And pDT(cyc)>25 Then value=1
 ;over the top rules
 ;If matchtype=3 And pJob(cyc)=0 And pEliminated(cyc)=0 And StompViable(cyc)=1 And pY#(cyc)=wGround# Then value=1
 Return value
End Function

;ELIIMNATION CONDITIONS MET
Function Eliminatable(cyc)
 value=0
 ;normal KO rules
 If (matchtype=1 Or matchtype=4) And pJob(cyc)=0 And pEliminated(cyc)=0 And StompViable(cyc)=1 And pHealth(cyc)=<0 And pDT(cyc)>25 And pTouched(cyc)>0 And pEliminated(pTouched(cyc))=0 And pJob(pTouched(cyc))=0 Then value=1
 ;injury rules
 If (matchtype=2 Or matchtype=4) And pJob(cyc)=0 And pEliminated(cyc)=0 And StompViable(cyc)=1 And pInjured(cyc)>0 And pTouched(cyc)>0 And pEliminated(pTouched(cyc))=0 And pJob(pTouched(cyc))=0 Then value=1
 ;over the top rules
 If (matchtype=3 Or matchtype=4) And pJob(cyc)=0 And pEliminated(cyc)=0 And pY#(cyc)=wGround# Then value=1
 Return value
End Function

;READY TO JUMP?
Function OnEdge(cyc)
 value=0
 If optCage=0 And matchtype<3
  If pRunUp(cyc)>5 Then edger#=85 Else edger#=75
  If pY#(cyc)=wStage# And pZ#(cyc)=<edger# And CleanAngle#(pYA#(cyc))=>130 And CleanAngle#(pYA#(cyc))=<230 Then value=1
 EndIf
 Return value
End Function

;GET SCREENSHOT
Function GetShot()   
 screenshot = CreateImage(GraphicsWidth(),GraphicsHeight())
 GrabImage screenshot,GraphicsWidth()/2,GraphicsHeight()/2
 tmp = MilliSecs()/10
 SaveImage(screenshot,"screen" + tmp + ".bmp")
End Function

;GET WORLD BLOCKS
Function GetWorldBlocks()
 no_blocks=15
 ;world
 wGround#=0.5 : wStage#=29
 wNorth#=354 : wSouth#=-20
 wEast#=-278 : wWest#=278
 ;stage
 wBlockX1#(1)=-118
 wBlockX2#(1)=117
 wBlockZ1#(1)=59
 wBlockZ2#(1)=355
 wBlockY1#(1)=0
 wBlockY2#(1)=28
 wBlockCam(1)=1
 ;stage edge
 wBlockX1#(2)=-118
 wBlockX2#(2)=117
 wBlockZ1#(2)=-50
 wBlockZ2#(2)=68
 wBlockY1#(2)=28
 wBlockY2#(2)=100
 wBlockCam(2)=0
 ;stage wall left
 wBlockX1#(3)=-133
 wBlockX2#(3)=-112
 wBlockZ1#(3)=59
 wBlockZ2#(3)=360
 wBlockY1#(3)=0
 wBlockY2#(3)=100
 wBlockCam(3)=1
 ;stage wall right
 wBlockX1#(4)=111
 wBlockX2#(4)=130
 wBlockZ1#(4)=59
 wBlockZ2#(4)=360
 wBlockY1#(4)=0
 wBlockY2#(4)=100
 wBlockCam(4)=1
 ;stage wall back left
 wBlockX1#(5)=-113
 wBlockX2#(5)=-7
 wBlockZ1#(5)=179
 wBlockZ2#(5)=199
 wBlockY1#(5)=0
 wBlockY2#(5)=100
 wBlockCam(5)=1
 ;stage wall back right
 wBlockX1#(6)=7.5
 wBlockX2#(6)=112
 wBlockZ1#(6)=179
 wBlockZ2#(6)=199
 wBlockY1#(6)=0
 wBlockY2#(6)=100
 wBlockCam(6)=1
 ;left corridor wall left
 wBlockX1#(7)=-285
 wBlockX2#(7)=-210
 wBlockZ1#(7)=59
 wBlockZ2#(7)=79
 wBlockY1#(7)=0
 wBlockY2#(7)=100
 wBlockCam(7)=1
 ;left corridor wall right
 wBlockX1#(8)=-193
 wBlockX2#(8)=-112
 wBlockZ1#(8)=59
 wBlockZ2#(8)=79
 wBlockY1#(8)=0
 wBlockY2#(8)=100
 wBlockCam(8)=1
 ;right corridor wall left
 wBlockX1#(9)=111
 wBlockX2#(9)=193
 wBlockZ1#(9)=59
 wBlockZ2#(9)=79
 wBlockY1#(9)=0
 wBlockY2#(9)=100
 wBlockCam(9)=1
 ;right corridor wall right
 wBlockX1#(10)=208
 wBlockX2#(10)=285
 wBlockZ1#(10)=59
 wBlockZ2#(10)=79
 wBlockY1#(10)=0
 wBlockY2#(10)=100
 wBlockCam(10)=1
 ;world wall east
 wBlockX1#(11)=-290
 wBlockX2#(11)=-279
 wBlockZ1#(11)=-200
 wBlockZ2#(11)=360
 wBlockY1#(11)=0
 wBlockY2#(11)=100
 wBlockCam(11)=1
 ;world wall west
 wBlockX1#(12)=278
 wBlockX2#(12)=298
 wBlockZ1#(12)=-200
 wBlockZ2#(12)=360
 wBlockY1#(12)=0
 wBlockY2#(12)=100
 wBlockCam(12)=1
 ;world wall north
 wBlockX1#(13)=-279
 wBlockX2#(13)=279
 wBlockZ1#(13)=354
 wBlockZ2#(13)=360
 wBlockY1#(13)=0
 wBlockY2#(13)=100
 wBlockCam(13)=1
 ;world wall south (railings)
 wBlockX1#(14)=-279
 wBlockX2#(14)=279
 wBlockZ1#(14)=-200
 wBlockZ2#(14)=-20
 wBlockY1#(14)=0
 wBlockY2#(14)=20
 wBlockCam(14)=1
 ;video section
 wBlockX1#(15)=-25
 wBlockX2#(15)=25
 wBlockZ1#(15)=179
 wBlockZ2#(15)=199
 wBlockY1#(15)=60
 wBlockY2#(15)=140
 wBlockCam(15)=0
 ;remove walls for outdoors
 If arenaOutside=1
  For count=7 To 10
   wBlockX1#(count)=999
   wBlockX2#(count)=999
   wBlockZ1#(count)=999
   wBlockZ2#(count)=999
   wBlockY1#(count)=999
   wBlockY2#(count)=999
   wBlockCam(count)=0
  Next
 EndIf
End Function

;-------------------- ARTIFICIAL INTELLIGENCE ---------------------------
Function AI(cyc)
 ;adjust attitude
 If matchstate=4 Then randy=Rnd(0,1500) Else randy=Rnd(0,500)
 If randy=0 Then GetNewAtt(cyc)
 ;hunt for weapon
 randy=Rnd(0,1000)
 If randy=3 And no_items>0 And pCarrying(cyc)=0 And pJob(cyc)<>1 Then pAtt(cyc)=10
 If randy=<2 And no_weaps>0 And pCarrying(cyc)=0 And pHolding(cyc)=0 And pJob(cyc)<>1 Then pAtt(cyc)=11
 ;adjust target
 randy=Rnd(0,350)
 If randy=0 Then GetNewFoc(cyc)
 ;ROUTES
 ;random location
 If pAtt(cyc)=1
  pFoc(cyc)=0 : pAtt(cyc)=0 : pAttRange(cyc)=10
  randy=Rnd(0,3)
  If matchtype=>3 And pEliminated(cyc)=0 And pJob(cyc)=0 Then randy=1 ;hug stage in OTT mode
  If randy=0 Then pTX#(cyc)=Rnd(wEast#,wWest#) : pTZ#(cyc)=Rnd(wSouth#,wNorth#)
  If randy>0 Then pTX#(cyc)=Rnd(-112,111) : pTZ#(cyc)=Rnd(69,179) ;stage favour
 EndIf
 ;follow enemy close
 If pAtt(cyc)=2 And pFoc(cyc)>0
  pTX#(cyc)=pX#(pFoc(cyc)) : pTZ#(cyc)=pZ#(pFoc(cyc)) : pAttRange(cyc)=10
 EndIf
 ;follow enemy medium
 If pAtt(cyc)=3 And pFoc(cyc)>0
  pTX#(cyc)=pX#(pFoc(cyc)) : pTZ#(cyc)=pZ#(pFoc(cyc)) : pAttRange(cyc)=30
 EndIf
 ;follow enemy far
 If pAtt(cyc)=4 And pFoc(cyc)>0
  pTX#(cyc)=pX#(pFoc(cyc)) : pTZ#(cyc)=pZ#(pFoc(cyc)) : pAttRange(cyc)=50
 EndIf
 ;follow enemy close for checking
 If pAtt(cyc)=5 And pFoc(cyc)>0 And pJob(cyc)=1
  pTX#(cyc)=pX#(pFoc(cyc)) : pTZ#(cyc)=pZ#(pFoc(cyc)) : pAttRange(cyc)=10
  If InVicinity(cyc,pFoc(cyc),15)=1 And StompViable(pFoc(cyc))=1 And WorthaLook(pFoc(cyc))=1 And pChecked(pFoc(cyc))=0 And pEliminated(pFoc(cyc))=0 And pTouched(pFoc(cyc))>0 And pEliminated(pTouched(pFoc(cyc)))=0 And pJob(pTouched(pFoc(cyc)))=0
   cTaunt(cyc)=1
  EndIf
  If StompViable(pFoc(cyc))=0 Then GetNewAtt(cyc)
  ;run to it
  If pX#(cyc)<pTX#(cyc)-15 Or pX#(cyc)>pTX#(cyc)+15 Or pZ#(cyc)<pTZ#(cyc)-15 Or pZ#(cyc)>pTZ#(cyc)+15 Then cRunTim(cyc)=10
 EndIf
 ;edge of the stage
 If pAtt(cyc)=9 And matchtype=>3 And matchstate=3
  pTX#(cyc)=Rnd(-105,105) : pTZ#(cyc)=50 : pAttRange(cyc)=10 : pAtt(cyc)=0
 EndIf
 ;follow item
 If pAtt(cyc)=10
  If pItemFoc(cyc)=0 Then pItemFoc(cyc)=Rnd(1,no_items)
  pTX#(cyc)=iX#(pItemFoc(cyc)) : pTZ#(cyc)=iZ#(pItemFoc(cyc)) : pAttRange(cyc)=5
 EndIf
 ;follow weapon
 If pAtt(cyc)=11
  If pItemFoc(cyc)=0 Then pItemFoc(cyc)=Rnd(1,no_weaps)
  pTX#(cyc)=weapX#(pItemFoc(cyc)) : pTZ#(cyc)=weapZ#(pItemFoc(cyc)) : pAttRange(cyc)=5
 EndIf
 ;PREVENT INACCESSIBLE DESTINATIONS
 inaccessible=0
 If arenaOutside=0 And pTX#(cyc)<-118 And iState(1)=0 And pTZ#(cyc)>60 Then inaccessible=1
 If arenaOutside=0 And pTX#(cyc)>117 And iState(2)=0 And pTZ#(cyc)>60 Then inaccessible=1
 If matchtype=>3 And pEliminated(cyc)=0 And pJob(cyc)=0 And (pTX#(cyc)<-115 Or pTX#(cyc)>115 Or pTZ#(cyc)<60) Then inaccessible=1
 ;If (pTX#(cyc)<-118 Or pTX#(cyc)>117 Or pTZ#(cyc)>60) And optCage=1 Then inaccessible=1
 If inaccessible=1 
  randy=Rnd(0,200)
  If randy=0 Then pTX#(cyc)=Rnd(-112,111) : pTZ#(cyc)=Rnd(68,179)
 EndIf
 ;SUB ROUTE?
 If pRouteX#(cyc)=999 And pRouteZ#(cyc)=999 And pRouteSatisfied(cyc)=0
  ;getting into left corridor
  If pTX#(cyc)<-115 And pTZ#(cyc)>65
   If pZ#(cyc)<75 Or pX#(cyc)>-115
    pTempX#(cyc)=pTX#(cyc) : pTempZ#(cyc)=pTZ#(cyc)
    pRouteZ#(cyc)=55
    If arenaOutside=1 Then pRouteX#(cyc)=-135 Else pRouteX#(cyc)=-200
   EndIf
  EndIf
  ;getting out of left corridor
  If pTX#(cyc)>-115 Or pTZ#(cyc)<65
   If pZ#(cyc)>75 And pX#(cyc)<-115
    pTempX#(cyc)=pTX#(cyc) : pTempZ#(cyc)=pTZ#(cyc)
    pRouteZ#(cyc)=55
    If arenaOutside=1 Then pRouteX#(cyc)=-135 Else pRouteX#(cyc)=-200
   EndIf
  EndIf
  ;getting into right corridor
  If pTX#(cyc)>115 And pTZ#(cyc)>65
   If pZ#(cyc)<75 Or pX#(cyc)<115
    pTempX#(cyc)=pTX#(cyc) : pTempZ#(cyc)=pTZ#(cyc)
    pRouteZ#(cyc)=55
    If arenaOutside=1 Then pRouteX#(cyc)=135 Else pRouteX#(cyc)=200
   EndIf
  EndIf
  ;getting out of right corridor
  If pTX#(cyc)<115 Or pTZ#(cyc)<65
   If pZ#(cyc)>75 And pX#(cyc)>115
    pTempX#(cyc)=pTX#(cyc) : pTempZ#(cyc)=pTZ#(cyc)
    pRouteZ#(cyc)=55
    If arenaOutside=1 Then pRouteX#(cyc)=135 Else pRouteX#(cyc)=200
   EndIf
  EndIf
  ;getting into backstage
  If pTX#(cyc)>-118 And pTX#(cyc)<117 And pTZ#(cyc)>180
   If pZ#(cyc)<200 Or pX#(cyc)=<-118 Or pX#(cyc)=>117
    pTempX#(cyc)=pTX#(cyc) : pTempZ#(cyc)=pTZ#(cyc)
    pRouteX#(cyc)=0 : pRouteZ#(cyc)=200
   EndIf
  EndIf
  ;getting out of backstage
  If pTX#(cyc)<-118 Or pTX#(cyc)>117 Or pTZ#(cyc)<180
   If pZ#(cyc)>185 And pX#(cyc)>-118 And pX#(cyc)<117
    pTempX#(cyc)=pTX#(cyc) : pTempZ#(cyc)=pTZ#(cyc)
    pRouteX#(cyc)=0 : pRouteZ#(cyc)=175
   EndIf
  EndIf
 EndIf
 ;apply route
 If pRouteX#(cyc)<>999 And pRouteZ#(cyc)<>999 And pRouteSatisfied(cyc)=0 Then pTX#(cyc)=pRouteX#(cyc) : pTZ#(cyc)=pRouteZ#(cyc) : pAttRange(cyc)=3
 ;has it been used?
 If pX#(cyc)>pRouteX#(cyc)-5 And pX#(cyc)<pRouteX#(cyc)+5 And pZ#(cyc)>pRouteZ#(cyc)-5 And pZ#(cyc)<pRouteZ#(cyc)+5 And pRouteSatisfied(cyc)=0 
  pTX#(cyc)=pTempX#(cyc) : pTZ#(cyc)=pTempZ#(cyc)
  pRouteX#(cyc)=999 : pRouteZ#(cyc)=999 : pRouteSatisfied(cyc)=100
 EndIf
 ;FOLLOW ROUTE
 PathFinding(cyc)
 ;check making progress
 If pNowhere(cyc)>45
  pNowhere(cyc)=0 : pAtt(cyc)=1 ;GetNewAtt(cyc)
  pRouteX#(cyc)=999 : pRouteZ#(cyc)=999
  randy=Rnd(0,2)
  If randy=0
   For v=1 To no_items
    If ItemInVicinity(cyc,v,20)=1 And iCarryY#(iType(v),iState(v))=>0 Then pItemFoc(cyc)=v : cPick(cyc)=1 : cRun(cyc)=0 : cGrab(cyc)=0
   Next
  EndIf
 EndIf
 ;ITEM INTERACTION
 If pAtt(cyc)=10 And pItemFoc(cyc)>0 And pCarrying(cyc)=0
  If ItemInVicinity(cyc,pItemFoc(cyc),10)=1 
   cPick(cyc)=1 : cRun(cyc)=0
   randy=Rnd(0,2)
   If randy=0 And pHolding(cyc)>0 And weapBurning(pHolding(cyc))=1 And iBurning(pItemFoc(cyc))=0 And iFlammable(iType(pItemFoc(cyc)))=1 And pCarrying(cyc)=0 Then cRun(cyc)=1
  EndIf
  If pCarrying(cyc)>0 Then GetNewAtt(cyc) : pItemFoc(cyc)=0
 EndIf
 If pAtt(cyc)=11 And pItemFoc(cyc)>0 And pCarrying(cyc)=0 And pHolding(cyc)=0
  If WeaponCollide(cyc,pItemFoc(cyc),pX#(cyc),pZ#(cyc),0)=1
   cPick(cyc)=1 : cRun(cyc)=0
   randy=Rnd(0,5)
   If randy=0 And weapBurning(pItemFoc(cyc))=0 And weapFlammable(weapType(pItemFoc(cyc)))=1 And pCarrying(cyc)=0 Then cRun(cyc)=1
  EndIf
  If pHolding(cyc)>0 Then GetNewAtt(cyc) : pItemFoc(cyc)=0
 EndIf
 ;occassional drop
 randy=Rnd(0,100)
 If randy=0 And pCarrying(cyc)>0 Then cPick(cyc)=1 : cGrab(cyc)=0 : cRun(cyc)=0 : cAttack(cyc)=0
 randy=Rnd(0,300)
 If pJob(cyc)=1 And weapType(pHolding(cyc))=6 Then randy=3 ;hang onto mic
 If randy=<1 And pHolding(cyc)>0 Then cGrab(cyc)=1 : cPick(cyc)=0
 If randy=2 And pHolding(cyc)>0 Then cGrab(cyc)=0 : cPick(cyc)=1
 ;item attraction
 If pReady(cyc)=1 And no_items>0 And pCarrying(cyc)=0 And pAtt(cyc)<>5
  For v=1 To no_items
   randy=Rnd(0,500)
   If ItemBusy(v)=pFoc(cyc) Then randy=0
   If randy=0 And ItemInVicinity(cyc,v,12)=1 And iCarrier(v)=0 And iCarryY#(iType(v),iState(v))=>0 And (pLimbIntact(cyc,10)=1 Or pLimbIntact(cyc,11)=1)
    pItemFoc(cyc)=v : pAtt(cyc)=10
   EndIf
  Next
 EndIf
 If pReady(cyc)=1 And no_weaps>0 And pHolding(cyc)=0 And pAtt(cyc)<>5
  For v=1 To no_weaps
   randy=Rnd(0,20)
   If randy=0 And WeaponCollide(cyc,v,pX#(cyc),pZ#(cyc),3)=1 Then pItemFoc(cyc)=v : pAtt(cyc)=11
  Next
 EndIf
 ;ENEMY INTERACTION
 If pReady(cyc)=1
  ;enemy attraction
  For v=1 To no_plays
   If InVicinity(cyc,v,20)=1 And pTeam(v)<>pTeam(cyc) And pAtt(cyc)<>5
    If pCarrying(cyc)>0 And pFoc(v)=cyc And pReady(v)=1 And pJob(v)<>1 Then cPick(cyc)=1 : cGrab(cyc)=0 : cRun(cyc)=0 : cAttack(cyc)=0
    If pFoc(v)=cyc Then randy=Rnd(0,3) Else randy=Rnd(0,100)
    If pAtt(cyc)<2 Or pY#(cyc)=wGround# Then randy=Rnd(0,250)
    If pEliminated(v)=1 Or (pJob(v)=1 And pHeel(cyc)<>pHeel(v)) Or pJob(v)=2 Then randy=Rnd(0,750)
    If pJob(v)=1 And pHeel(cyc)=pHeel(v) Then randy=Rnd(0,1500)
    If randy=0 And pFoc(cyc)<>v And pJob(cyc)<>1 Then pFoc(cyc)=v : pAtt(cyc)=2
   EndIf
  Next
  ;attacking
  If InVicinity(cyc,pFoc(cyc),15)=1 And pFoc(cyc)>0 And pTeam(pFoc(cyc))<>pTeam(cyc)
   If InRange(cyc,pFoc(cyc),3,5)=1
    randy=Rnd(0,pIntensity(cyc))
    If pJob(cyc)=1 And pHeel(pFoc(cyc))<>pHeel(cyc) Then randy=Rnd(0,pIntensity(cyc)/2)
    If pReady(pFoc(cyc))=1 ;be quick against potent enemies
     If randy=<8 And BeingChecked(pFoc(cyc))=0 Then cAttack(cyc)=1 : cGrab(cyc)=0
     If randy=9 And BeingChecked(pFoc(cyc))=0 Then cAttack(cyc)=1 : cGrab(cyc)=1
     If randy=10 And BeingChecked(pFoc(cyc))=0 Then cAttack(cyc)=0 : cGrab(cyc)=1
    EndIf
    If pReady(pFoc(cyc))=0 Or pSpecial(cyc)>0 ;be strong against weakened enemies
     If randy=<3 And BeingChecked(pFoc(cyc))=0 Then cAttack(cyc)=1 : cGrab(cyc)=0
     If randy=>4 And randy=<6 And BeingChecked(pFoc(cyc))=0 Then cAttack(cyc)=1 : cGrab(cyc)=1
     If randy=>7 And randy=<10 And BeingChecked(pFoc(cyc))=0 Then cAttack(cyc)=0 : cGrab(cyc)=1
    EndIf
    If pCarrying(cyc)>0 Then cPick(cyc)=1 : cGrab(cyc)=0 : cRun(cyc)=0 : cAttack(cyc)=0
   EndIf
  EndIf
  ;REFEREEING
  If pJob(cyc)=1
   For v=1 To no_plays
    If pJob(v)=0 And StompViable(v)=1 And WorthaLook(v)=1 And pChecked(v)=0 And pEliminated(v)=0 And cyc<>v And pTouched(v)>0 And pEliminated(pTouched(v))=0 And pJob(pTouched(v))=0
     pFoc(cyc)=v : pAtt(cyc)=5
     If pCarrying(cyc)>0 Then cPick(cyc)=1 : cGrab(cyc)=0 : cRun(cyc)=0 : cAttack(cyc)=0
    EndIf
   Next
  EndIf
 EndIf ;if ready
End Function

;GET NEW AI ATTITUDE
Function GetNewAtt(cyc)
 pAtt(cyc)=Rnd(1,3)
 randy=Rnd(0,1)
 If randy=0 And pJob(cyc)<>1 Then pAtt(cyc)=2
 If pJob(cyc)=1 And pAtt(cyc)=>2 Then pAtt(cyc)=4
 randy=Rnd(0,1)
 If pJob(cyc)=0 And matchtype=>3 And matchstate=3 Then pAtt(cyc)=9
 If pSpecial(cyc)>0 Then pAtt(cyc)=2
 If pAtt(cyc)>1 And pFoc(cyc)=0 And pControl(cyc)=0 Then GetNewFoc(cyc)
End Function

;GET NEW ENEMY
Function GetNewFoc(cyc)
 iterations=0
 Repeat
  pFoc(cyc)=Rnd(1,no_plays)
  satisfied=1
  If pJob(cyc)=0 And guysleft>1 And pJob(pFoc(cyc))<>0 Then satisfied=0 ;focus on combatants
  If guysleft>1 And pEliminated(pFoc(cyc))=1 Then satisfied=0 ;ignore eliminated
  randy=Rnd(0,2)
  If randy=0 And guysleft>2 And cyc<>leader Then pFoc(cyc)=leader ;hunt for leader
  If pFoc(cyc)=cyc Then satisfied=0 ; don't focus on self!
  iterations=iterations+1
  If iterations>1000 Then satisfied=1
 Until satisfied=1
End Function

;PATH FINDING CODE
Function PathFinding(cyc)
 ;controllers
 pNowhere(cyc)=pNowhere(cyc)-1
 If pNowhere(cyc)<0 Then pNowhere(cyc)=0
 pSatisfied(cyc)=pSatisfied(cyc)-1
 If pSatisfied(cyc)<0 Then pSatisfied(cyc)=0
 pRouteSatisfied(cyc)=pRouteSatisfied(cyc)-1
 If pRouteSatisfied(cyc)<0 Then pRouteSatisfied(cyc)=0
 cUpTim(cyc)=cUpTim(cyc)-1
 If cUpTim(cyc)<0 Then cUpTim(cyc)=0
 cDownTim(cyc)=cDownTim(cyc)-1
 If cDownTim(cyc)<0 Then cDownTim(cyc)=0
 cLeftTim(cyc)=cLeftTim(cyc)-1
 If cLeftTim(cyc)<0 Then cLeftTim(cyc)=0
 cRightTim(cyc)=cRightTim(cyc)-1
 If cRightTim(cyc)<0 Then cRightTim(cyc)=0
 ;execution
 If pSatisfied(cyc)=0
  If pX#(cyc)<pTX#(cyc) Then cRightTim(cyc)=15
  If pX#(cyc)>pTX#(cyc) Then cLeftTim(cyc)=15
  If pZ#(cyc)<pTZ#(cyc) Then cUpTim(cyc)=15
  If pZ#(cyc)>pTZ#(cyc) Then cDownTim(cyc)=15
  If pX#(cyc)<pTX#(cyc)-100 Or pX#(cyc)>pTX#(cyc)+100 Or pZ#(cyc)<pTZ#(cyc)-100 Or pZ#(cyc)>pTZ#(cyc)+100
   If matchstate=<1 Then cRunTim(cyc)=5 Else cRunTim(cyc)=15
  EndIf
 EndIf
 If cUpTim(cyc)>0 Then cUp(cyc)=1
 If cDownTim(cyc)>0 Then cDown(cyc)=1
 If cLeftTim(cyc)>0 Then cLeft(cyc)=1
 If cRightTim(cyc)>0 Then cRight(cyc)=1
 If cRunTim(cyc)>0 Then cRun(cyc)=1
 ;satisfied?
 If pX#(cyc)>pTX#(cyc)-pAttRange(cyc) And pX#(cyc)<pTX#(cyc)+pAttRange(cyc) Then cLeft(cyc)=0 : cRight(cyc)=0
 If pZ#(cyc)>pTZ#(cyc)-pAttRange(cyc) And pZ#(cyc)<pTZ#(cyc)+pAttRange(cyc) Then cUp(cyc)=0 : cDown(cyc)=0
 If pX#(cyc)>pTX#(cyc)-pAttRange(cyc) And pX#(cyc)<pTX#(cyc)+pAttRange(cyc) And pZ#(cyc)>pTZ#(cyc)-pAttRange(cyc) And pZ#(cyc)<pTZ#(cyc)+pAttRange(cyc) 
  ;pTX#(cyc)=pX#(cyc) : pTZ#(cyc)=pZ#(cyc)
  pSatisfied(cyc)=20
  If pCheckPoint(cyc)=0 And matchstate=1 Then pCheckPoint(cyc)=1 : pSatisfied(cyc)=10
  If matchstate=4 Then pSatisfied(cyc)=100
 EndIf
 ;sensible direction use
 If cUp(cyc)=1 And cDownTim(cyc)>0 Then cUp(cyc)=0
 If cDown(cyc)=1 And cUpTim(cyc)>0 Then cDown(cyc)=0
 If cLeft(cyc)=1 And cRightTim(cyc)>0 Then cLeft(cyc)=0
 If cRight(cyc)=1 And cLeftTim(cyc)>0 Then cRight(cyc)=0
 ;taunting
 If matchstate=4 Then randy=Rnd(0,50) Else randy=Rnd(0,200)
 If randy=0 And DirPressed(cyc)=0 And pReady(cyc)=1 And Isolated(cyc,15)=1 Then cTaunt(cyc)=1
End Function

;MOVEMENT CODE
Function MovementApply(cyc)
      pState(cyc)=0
	  If pHealth(cyc)=<optTired Or pInjured(cyc)>0 Then pState(cyc)=4
	  If pDazeTim(cyc)>0 Then pState(cyc)=6
	  If pSpecial(cyc)>0 Then pState(cyc)=0
	  ;movement
	  If matchstate=1 And enterer=cyc Then pSpeed#(cyc)=0.9
	  If matchstate=0 And pJob(cyc)=1 Then pSpeed#(cyc)=0.8
	  If cLeft(cyc)=1 
	    If cRun(cyc)=0 Or pInjured(cyc)>0 Then pX#(cyc)=pX#(cyc)-pSpeed#(cyc)
	    If cRun(cyc)=1 And pInjured(cyc)=0 Then pX#(cyc)=pX#(cyc)-(pSpeed#(cyc)+1)
        pTA#(cyc)=90
	  EndIf
	  If cRight(cyc)=1 
	    If cRun(cyc)=0 Or pInjured(cyc)>0 Then pX#(cyc)=pX#(cyc)+pSpeed#(cyc)
	    If cRun(cyc)=1 And pInjured(cyc)=0 Then pX#(cyc)=pX#(cyc)+(pSpeed#(cyc)+1)
	    If pYA#(cyc)<90 Then pTA#(cyc)=-90 Else pTA#(cyc)=270
	    If pYA#(cyc)=-90 And pTA#(cyc)=-90 Then pYA#(cyc)=270 : pTA#(cyc)=270
	  EndIf
	  If cUp(cyc)=1 
	    If matchstate=1 And enterer=cyc Then pSpeed#(cyc)=pSpeed#(cyc)/2
	    If cRun(cyc)=0 Or pInjured(cyc)>0 Then pZ#(cyc)=pZ#(cyc)+pSpeed#(cyc)
	    If cRun(cyc)=1 And pInjured(cyc)=0 Then pZ#(cyc)=pZ#(cyc)+(pSpeed#(cyc)+1)
	    If pYA#(cyc)>180 Then pTA#(cyc)=360 Else pTA#(cyc)=0
	    If pYA#(cyc)=360 And pTA#(cyc)=360 Then pYA#(cyc)=0 : pTA#(cyc)=0
	  EndIf
	  If cDown(cyc)=1
	    If cRun(cyc)=0 Or pInjured(cyc)>0 Then pZ#(cyc)=pZ#(cyc)-pSpeed#(cyc)
	    If cRun(cyc)=1 And pInjured(cyc)=0 Then pZ#(cyc)=pZ#(cyc)-(pSpeed#(cyc)+1)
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
	  If DirPressed(cyc)=0 And cRun(cyc)=1 And pDazeTim(cyc)=0
	   If pInjured(cyc)=0 Then MoveEntity p(cyc),0,0,(pSpeed#(cyc)+1) Else MoveEntity p(cyc),0,0,pSpeed#(cyc)
       pX#(cyc)=EntityX(p(cyc)) : pZ#(cyc)=EntityZ(p(cyc)) 
	   pStepTim(cyc)=pStepTim(cyc)+2 : pState(cyc)=2
	  EndIf
	  ;manual facing
	  If DirPressed(cyc)=1
	   pStepTim(cyc)=pStepTim(cyc)+2
	   If cRun(cyc)=1 Or pFoc(cyc)=0 Or pDazeTim(cyc)>0
	    If pYA#(cyc)<>pTA#(cyc) Then pYA#(cyc)=pYA#(cyc)+BestRoute(pYA#(cyc),pTA#(cyc),10)
	    If pYA#(cyc)>360 Then pYA#(cyc)=0
	    If pYA#(cyc)<0 Then pYA#(cyc)=360
	    If pYA#(cyc)>pTA#(cyc)-12 And pYA#(cyc)<pTA#(cyc)+12 Then pYA#(cyc)=pTA#(cyc)
	   EndIf
	  EndIf
End Function

;iiiiiiiiiiiiiii ITEM OPERATIONS iiiiiiiiiiiiiiiiiiiiiiiiiiiiii
Function ItemCycle()
	For cyc=1 To no_items
	 ;fall off edge of stage
	 If iZ#(cyc)<60 And iY#(cyc)>wGround# And iCarrier(cyc)=0
	  If iZ#(cyc)>58 Then iZ#(cyc)=58
	  iY#(cyc)=iY#(cyc)-2
	  If iY#(cyc)<wGround# Then iY#(cyc)=wGround# : PlaySound sImpact1
	 EndIf
	 ;drop
	 If iAnim(cyc)=10
	  iY#(cyc)=iY#(cyc)-1.25 : iA#(cyc)=iA#(cyc)+1
	  If iY#(cyc)<iGround#(cyc)
	   ProduceSound(sImpact1,22000,1)
	   iY#(cyc)=iGround#(cyc) : iAnim(cyc)=0
	  EndIf
	 EndIf
	 ;burn
     If iBurning(cyc)=1
      randy=Rnd(0,3)
      If randy=0 
       For count=1 To CountChildren(i(cyc))
        randy=Rnd(1,2)
        EntityTexture GetChild(i(cyc),count),tFlames(randy)
        RotateTexture tFlames(randy),Rnd(-3,3)
       Next
      EndIf
      randy=Rnd(0,1000)
      If randy=0
       For count=1 To CountChildren(i(cyc))
        EntityTexture GetChild(i(cyc),count),tFlames(0)
        RotateTexture tFlames(0),0
       Next
       StopChannel iFireChannel(cyc)
       iBurning(cyc)=0
      EndIf
     EndIf
     ;world limits
     If iCarrier(cyc)=0
 	  If iX#(cyc)<wEast# Then iX#(cyc)=wEast#
 	  If iX#(cyc)>wWest# Then iX#(cyc)=wWest#
 	  If iZ#(cyc)<wSouth# Then iZ#(cyc)=wSouth#
 	  If iZ#(cyc)>wNorth# Then iZ#(cyc)=wNorth#
     EndIf
     ;tv screens
     If iType(cyc)=10 And iState(cyc)=0 And iBurning(cyc)=0 And optVideo=2
	  randy=Rnd(0,80)
	  If randy=0 Then iScreen(cyc)=Rnd(0,12)
	  If iScreen(cyc)=8 Then iScreen(cyc)=5
	  If iScreen(cyc)=9 Then iScreen(cyc)=6
	  If iScreen(cyc)=10 Then iScreen(cyc)=10
	  If iScreen(cyc)=>11 Then iScreen(cyc)=9
	  If iScreen(cyc)=7 And promo=0 Then iScreen(cyc)=9
      If iScreen(cyc)<>iOldScreen(cyc) Then EntityTexture FindChild(i(cyc),"Screen"),tVideo(iScreen(cyc)) : iOldScreen(cyc)=iScreen(cyc)
	  randy=Rnd(0,2)
	  If randy=0 And iScreen(cyc)=9 Then RotateTexture tVideo(iScreen(cyc)),Rnd(-3,3)
	 EndIf
	 ;display
	 If iCarrier(cyc)>0 Then PositionEntity i(cyc),iX#(cyc),iY#(cyc)+Elevate#(iCarrier(cyc)),iZ#(cyc) Else PositionEntity i(cyc),iX#(cyc),iY#(cyc),iZ#(cyc)
	 RotateEntity i(cyc),0,iA#(cyc),0
	Next
End Function
	
;wwwwwwwwwwwwwwwww WEAPON OPERATIONS wwwwwwwwwwwwwwwwwwwwwwwwww
Function WeaponCycle()
	For cyc=1 To no_weaps
	 weapOldX#(cyc)=weapX#(cyc) : weapOldZ#(cyc)=weapZ#(cyc)
	 ;burn
     If weapBurning(cyc)=1
      randy=Rnd(0,3)
      If randy=0 
       For count=1 To CountChildren(weap(cyc))
        randy=Rnd(1,2)
        EntityTexture GetChild(weap(cyc),count),tFlames(randy)
        RotateTexture tFlames(randy),Rnd(-3,3)
       Next
      EndIf
      randy=Rnd(0,1000)
      If randy=0 And weapCarrier(cyc)=0
       For count=1 To CountChildren(weap(cyc))
        EntityTexture GetChild(weap(cyc),count),tFlames(0)
        RotateTexture tFlames(0),0
       Next
       StopChannel weapFireChannel(cyc)
       weapBurning(cyc)=0 : weapBurnt(cyc)=1
      EndIf
     EndIf
	 ;fall
	 If weapAnim(cyc)=10
	  If weapAnimTim(cyc)=0 Then Animate weap(cyc),3,Rnd(1,3)
	  weapY#(cyc)=weapY#(cyc)-1.25 : weapA#(cyc)=weapA#(cyc)+5
	  If weapY#(cyc)<weapGround#(cyc)
	   ProduceSound(weapSound(weapType(cyc)),22000,0)
	   weapY#(cyc)=weapGround#(cyc) : weapAnim(cyc)=0
	  EndIf
	 EndIf
	 ;fly
	 If weapAnim(cyc)=20 Or weapAnim(cyc)=22
	  If weapAnimTim(cyc)=0 Then Animate weap(cyc),3,Rnd(1,3)
	  If weapFlight#(cyc)>-3 Then weapFlight#(cyc)=weapFlight#(cyc)-0.2
      If weapY#(cyc)>weapGround#(cyc) Then weapY#(cyc)=weapY#(cyc)+weapFlight#(cyc)
	  PositionEntity weap(cyc),weapX#(cyc),weapY#(cyc),weapZ#(cyc)
	  MoveEntity weap(cyc),0,0,weapFlySpeed#(cyc)
	  weapX#(cyc)=EntityX(weap(cyc)) : weapZ#(cyc)=EntityZ(weap(cyc))
	  If weapX#(cyc)>-117 And weapX#(cyc)<117 And weapZ#(cyc)>68 Then weapGround#(cyc)=wStage# Else weapGround#(cyc)=wGround#
	  If weapAnimTim(cyc)>4 And weapAnim(cyc)<>22 Then hostility=1 Else hostility=0
	  If weapAnimTim(cyc)>1 And weapBurning(cyc)=1 Then Spurt(weapX#(cyc),weapY#(cyc),weapZ#(cyc),-1)
	  FlyingWeaponCollide(cyc,hostility)
	  If weapY#(cyc)=<weapGround#(cyc)
	   If weapBurning(cyc)=1 Then PlaySound sBurn
	   Spurt(weapX#(cyc),weapY#(cyc)+4,weapZ#(cyc),-1)
	   ProduceSound(weapSound(weapType(cyc)),22000,0)
	   weapFlySpeed#(cyc)=weapFlySpeed#(cyc)/2 : weapA#(cyc)=weapA#(cyc)+Rnd(-30,30)
	   weapY#(cyc)=weapGround#(cyc) : weapAnim(cyc)=21 : weapAnimTim(cyc)=0
       If hostility=1 Then RiskExplode(cyc,-1)
	  EndIf
	 EndIf
	 ;bounce
	 If weapAnim(cyc)=21
	  If weapAnimTim(cyc)=0 Then Animate weap(cyc),3,Rnd(1,3) : weapFlight#(cyc)=Rnd(1.0,2.5) : weapY#(cyc)=weapGround#(cyc)+0.2
	  If weapFlight#(cyc)>-3 Then weapFlight#(cyc)=weapFlight#(cyc)-0.2
      If weapY#(cyc)>weapGround#(cyc) Then weapY#(cyc)=weapY#(cyc)+weapFlight#(cyc)
	  PositionEntity weap(cyc),weapX#(cyc),weapY#(cyc),weapZ#(cyc)
	  MoveEntity weap(cyc),0,0,weapFlySpeed#(cyc)
	  weapX#(cyc)=EntityX(weap(cyc)) : weapZ#(cyc)=EntityZ(weap(cyc))
	  If weapX#(cyc)>-117 And weapX#(cyc)<117 And weapZ#(cyc)>68 Then weapGround#(cyc)=wStage# Else weapGround#(cyc)=wGround#
	  FlyingWeaponCollide(cyc,0)
	  If weapY#(cyc)=<weapGround#(cyc)
	   ProduceSound(weapSound(weapType(cyc)),22000,0.3)
	   weapY#(cyc)=weapGround#(cyc) : weapAnim(cyc)=0
	   For count=1 To no_plays
	    weapHit(cyc,count)=0
	   Next
	  EndIf
	 EndIf
	 ;explode relocation
	 If weapAnim(cyc)=50
	  weapY#(cyc)=wGround#-50
	  If weapAnimTim(cyc)>200 Then RelocateWeapon(cyc) : weapAnim(cyc)=0 : weapAnimTim(cyc)=0
	 EndIf
	 weapAnimTim(cyc)=weapAnimTim(cyc)+1
	 ;display
	 PositionEntity weap(cyc),weapX#(cyc),weapY#(cyc),weapZ#(cyc)
	 RotateEntity weap(cyc),0,weapA#(cyc),0
	Next
End Function
	
;xxxxx EXPLOSION LIFE CYCLE xxxxxxxxxxxxxxxxxxx
Function ExplosionCycle()
	For cyc=1 To no_explodes
     If exOut(cyc)=1
      exTim(cyc)=exTim(cyc)+1
      If exTim(cyc)=1 Then Animate ex(cyc),3,0.5,0,0
      If exTim(cyc)=>125
       exY#(cyc)=wGround#-100 : exTim(cyc)=0 : exOut(cyc)=0
       HideEntity ex(cyc)
      EndIf
      ;fade
      If exAlpha#(cyc)>0 Then exAlpha#(cyc)=exAlpha#(cyc)-0.0175
      EntityAlpha FindChild(ex(cyc),"Burst"),exAlpha#(cyc)
      ;DESTRUCTION
      If exTim(cyc)=3
       If exType(cyc)>1 Then Gore(exX#(cyc),exY#(cyc),exZ#(cyc),Rnd(10,15),exType(cyc)) ;pools
       ;humans
       For v=1 To no_plays
        If pX#(v)<exX#(cyc)+25 And pX#(v)>exX#(cyc)-25 And pZ#(v)<exZ#(cyc)+25 And pZ#(v)>exZ#(cyc)-25 And pY#(v)>exY#(cyc)-25 And pY#(v)<exY#(cyc)+25
	     PlaySound sPain(3) : ProduceSound(sHit(4),11000,0)
	     If AttackViable(v)=1 Then pAnim(v)=20 : pAnimTim(v)=0
	     StompedAnims(v)
	     If StompViable(v)=1 Then pAnim(v)=Rnd(30,31) : pAnimTim(v)=0
	     pX#(v)=pX#(v)+Rnd(-10,10) : pZ#(v)=pZ#(v)+Rnd(-10,10) : pYA#(v)=pYA#(v)+Rnd(-60,60)
	     pHP(v)=pHP(v)-10 : pDT(v)=pDT(v)+Rnd(50,125) : pDazeTim(v)=Rnd(50,300)
	     If exType(cyc)=>2 And pBurning(v)=1
	      Spurt(pX#(v),pY#(v)+15,pZ#(v),0) : Gore(pX#(v),pY#(v),pZ#(v),Rnd(2,12),1)
	      ProduceSound(sDud,11000,1) : ExtinguishPlayer(v)
	     EndIf
	     If exType(cyc)=1
	      Spurt(pX#(v),pY#(v)+15,pZ#(v),Rnd(0,2))
	      pHealth(v)=pHealth(v)-Rnd(10,25) : pDT(v)=pDT(v)+Rnd(50,100)
	      Scar(v,20) : Injure(v,10) : Blade(v,2)
	      randy=Rnd(0,3)
          If randy=0 Then IgnitePlayer(v)
         EndIf
         If exType(cyc)=3 Then ProduceSound(sBleed,22000,0)
	    EndIf
	   Next
	   ;items
	   For v=1 To no_items
	    If iX#(v)<exX#(cyc)+25 And iX#(v)>exX#(cyc)-25 And iZ#(v)<exZ#(cyc)+25 And iZ#(v)>exZ#(cyc)-25 And iY#(v)>exY#(cyc)-25 And iY#(v)<exY#(cyc)+25 And iCarrier(v)=0
	     ProduceSound(iSound(iType(v)),22000,1)
    	 If iState(v)=0 Then iState(v)=1 : Animate i(v),3,1,0 Else Animate i(v),3,1.5,1
    	 iX#(v)=iX#(v)+Rnd(-15,15) : iZ#(v)=iZ#(v)+Rnd(-15,15) : iA#(v)=iA#(v)+Rnd(-90,90)
    	 If iType(v)=10 Then EntityTexture FindChild(i(v),"Screen"),tVideo(10)
         randy=Rnd(0,2)
         If randy=0 And exType(cyc)=1 Then IgniteItem(v)
         If exType(cyc)=>2 And iBurning(v)=1
          ProduceSound(sDud,11000,1)
          For count=1 To CountChildren(i(v))
           EntityTexture GetChild(i(v),count),tFlames(0)
           RotateTexture tFlames(0),0
          Next
          StopChannel iFireChannel(v)
          iBurning(v)=0
         EndIf 
         ShatterItem(v,1)
        EndIf
	   Next
	   ;weapons
	   For v=1 To no_weaps
	    If weapX#(v)<exX#(cyc)+25 And weapX#(v)>exX#(cyc)-25 And weapZ#(v)<exZ#(cyc)+25 And weapZ#(v)>exZ#(cyc)-25 And weapY#(v)>exY#(cyc)-25 And weapY#(v)<exY#(cyc)+25 And weapCarrier(v)=0 And weapAnim(v)<>50
	     ProduceSound(weapSound(weapType(v)),22000,1)
    	 Animate weap(v),3,Rnd(2,4)
    	 weapX#(v)=weapX#(v)+Rnd(-15,15) : weapZ#(v)=weapZ#(v)+Rnd(-15,15)
         weapA#(v)=weapA#(v)+Rnd(-90,90)
         randy=Rnd(0,2)
         If randy=0 Then IgniteWeapon(v)
         If exType(cyc)=>2 And weapBurning(v)=1
          ProduceSound(sDud,11000,1)
          For count=1 To CountChildren(weap(v))
           EntityTexture GetChild(weap(v),count),tFlames(0)
           RotateTexture tFlames(0),0
          Next
          StopChannel weapFireChannel(v)
          weapBurning(v)=0
         EndIf
        EndIf
	   Next
      EndIf
      ;display
      exA#(cyc)=exA#(cyc)+3
      PositionEntity ex(cyc),exX#(cyc),exY#(cyc),exZ#(cyc)
	  RotateEntity ex(cyc),0,exA#(cyc),0
     EndIf
	Next
	;BLOOD CYCLE
	If optFX=>1
	 For cyc=1 To no_parts
      If partTim(cyc)<100
       partTim(cyc)=partTim(cyc)+1
       If partTim(cyc)>5 Then partY#(cyc)=partY#(cyc)-0.7 : partY#(cyc)=partY#(cyc)+0.5
       If partAlpha#(cyc)>0 Then partAlpha#(cyc)=partAlpha#(cyc)-0.02
       EntityAlpha part(cyc),partAlpha#(cyc)
       PositionEntity part(cyc),partX#(cyc),partY#(cyc),partZ#(cyc)
       If partTim(cyc)=5 And cyc=1 And partType(cyc)=1 Then Gore(partX#(cyc),partY#(cyc),partZ#(cyc),Rnd(2,6),1)
      EndIf
      If partTim(cyc)=100 Then HideEntity part(cyc)
     Next
    EndIf
    ;BLOOD POOL CYCLE
	If optFX=2 And optBlood=1
	 For cyc=1 To no_pools
      If poolSz#(cyc)=>1
       If poolAlpha#(cyc)>0 Then poolAlpha#(cyc)=poolAlpha#(cyc)-0.0005
       EntityAlpha pool(cyc),poolAlpha#(cyc)
       RotateEntity pool(cyc),90,poolA#(cyc),0
       PositionEntity pool(cyc),poolX#(cyc),poolY#(cyc),poolZ#(cyc)
       poolSz#(cyc)=poolSz#(cyc)-0.005
       ScaleSprite pool(cyc),poolSz#(cyc),poolSz#(cyc)
      EndIf
      If poolSz#(cyc)<1 Then HideEntity pool(cyc)
     Next
    EndIf
End Function

;RISK EXPLOSION
Function RiskExplode(cyc,chance)
 If chance=-1 Then randy=Rnd(0,2) Else randy=Rnd(0,chance)
 If randy=0 And weapExplodable(weapType(cyc))>0
  weapAnim(cyc)=50 : weapAnimTim(cyc)=0
  Explode(weapX#(cyc),weapY#(cyc),weapZ#(cyc),weapA#(cyc),weapExplodable(weapType(cyc)))
 EndIf
End Function

;EXPLODER
Function Explode(x#,y#,z#,a#,style)
 ProduceSound(sExplode,22000,1)
 exploder=exploder+1
 If exploder>no_explodes Then exploder=1
 exX#(exploder)=x# : exZ#(exploder)=z#
 exY#(exploder)=y# : exA#(exploder)=a#
 exOut(exploder)=1 : exTim(exploder)=0
 ShowEntity ex(exploder) : exAlpha#(exploder)=0.9
 exType(exploder)=style
 If exType(exploder)=1 Then EntityTexture FindChild(ex(exploder),"Burst"),tExplosion
 If exType(exploder)=>2 Then EntityTexture FindChild(ex(exploder),"Burst"),tFoam
 If exType(exploder)=2 Then EntityColor FindChild(ex(exploder),"Burst"),255,255,255
 If exType(exploder)=3 Then EntityColor FindChild(ex(exploder),"Burst"),150,50,0 : exAlpha#(exploder)=0.7
 If exType(exploder)=4 Then EntityColor FindChild(ex(exploder),"Burst"),100,200,255 : exAlpha#(exploder)=0.7
End Function

;RELOCATE WEAPON
Function RelocateWeapon(cyc)
 weapX#(cyc)=Rnd(wEast#,wWest#) : weapZ#(cyc)=Rnd(wSouth#,wNorth#) : weapY#(cyc)=wGround#
 If weapX#(cyc)>-118 And weapX#(cyc)<117 And weapZ#(cyc)>59 And weapZ#(cyc)<355 Then weapY#(cyc)=wStage#
End Function

;BLEEDER
Function Spurt(x#,y#,z#,style)
 If optFX=>1
  ;ProduceSound(sBleed,22000,0.4)
  If style=-1 Then spurter=1 : style=0 Else spurter=10
  If style=1 And optBlood=0 Then style=Rnd(3,4)
  r=Rnd(0,255) : g=Rnd(0,255) : b=Rnd(0,255)
  For count=1 To spurter
   parter=parter+1
   If parter>no_parts Then parter=1
   partX#(parter)=Rnd(x#-3,x#+3)
   partY#(parter)=Rnd(y#-3,y#+3)
   partZ#(parter)=Rnd(z#-3,z#+3)
   partTim(parter)=0 : partAlpha#(parter)=Rnd(0.4,0.9)
   If style=0 Then r=Rnd(180,255) : EntityColor part(parter),r,r,r
   If style=1 Then EntityColor part(parter),Rnd(180,230),0,0
   If style=2 Then EntityColor part(parter),255,Rnd(50,180),0
   If style=3 Then EntityColor part(parter),r,g,b
   If style=4 Then EntityColor part(parter),Rnd(0,255),Rnd(0,255),Rnd(0,255)
   partType(cyc)=style
   ScaleSprite part(parter),Rnd(0.5,3),Rnd(0.5,3)
   ShowEntity part(parter)
  Next
 EndIf
End Function

;PRODUCE POOL
Function Gore(x#,y#,z#,size#,style)
 If optFX=2 And optBlood=1
   pooler=pooler+1
   If pooler>no_pools Then pooler=1
   poolX#(pooler)=x# : poolY#(pooler)=y# : poolZ#(pooler)=z#
   If y#>20 Then poolY#(pooler)=wStage#+0.55 Else poolY#(pooler)=wGround#+0.1
   If x#<-115 Or x#>115 Or z#<62 Then poolY#(pooler)=wGround#+0.1
   If style=1 Then poolAlpha#(pooler)=Rnd(0.7,0.9) Else poolAlpha#(pooler)=0.7
   If style=1 Then EntityColor pool(pooler),Rnd(175,240),0,0 ;blood
   If style=2 Then EntityColor pool(pooler),255,255,255 ;foam
   If style=3 Then EntityColor pool(pooler),150,50,0 ;beer
   If style=4 Then EntityColor pool(pooler),100,200,255 ;water
   poolA#(pooler)=Rnd(0,360) : poolSz#(pooler)=size#
   ScaleSprite pool(pooler),poolSz#(pooler),poolSz#(pooler)
   ShowEntity pool(pooler)
 EndIf
End Function