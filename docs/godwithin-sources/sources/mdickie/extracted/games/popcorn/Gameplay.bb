;-------------------------------------------------------------------------
;//////////////////////////////// POPCORN ////////////////////////////////
;-------------------------------------------------------------------------
;~~~~~~~~~~~~~~~~~~~~~ Copyright © Mat Dickie 2005 ~~~~~~~~~~~~~~~~~~~~~~~
;~~~~~~~~~~ This program may not be re-released under any other ~~~~~~~~~~
;~~~~~~~ identity or sold commercially without express permission. ~~~~~~~
;~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

AppTitle "Popcorn"
Graphics3D 800,600,16,1
SetBuffer BackBuffer()
HWMultiTex 0
AutoMidHandle True
EnableDirectInput True
SeedRnd(MilliSecs())
MoveMouse 500,500

;INCLUDES
Include "Values.bb"
Include "Data.bb"
Include "Functions.bb"
Include "Credits.bb"
Include "Menus.bb"
Include "World.bb"
Include "Editor.bb"
Include "Anims.bb"
Include "Negotiations.bb"
Include "Meetings.bb"
Include "Booking.bb"
Include "News.bb"
Include "Charts.bb"
Include "Scenes.bb"
;initiate intro
Intro()
;initiation process
LoadImages()
LoadTextures()
FilmLoader("Please Wait","Loading Statistics")
LoadProgress()
LoadWorld()
LoadChars()
FilmLoader("Please Wait","Loading Portraits")
LoadPhotos()
;fiddles
;slot=1
;gamBank(slot)=600000
;charSalary(gamCrew(slot,1))=10000
;charRoyals(gamCrew(slot,1))=10
;gamWorth(slot)=charSalary(gamCrew(slot,1))

;SCREEN MANAGEMENT
SeedRnd(MilliSecs())
screen=1
Repeat
 ;menus
 If screen=1 Then Titles()
 If screen=2 Then SelectStudio()
 If screen=3 Then SelectCharacter()
 If screen=4 Then ManageCrew()
 If screen=5 Then ManageScenes()
 If screen=6 Then SelectCrew()
 If screen=7 Then ManageProject()
 If screen=8 Then SelectProject()
 If screen=9 Then Calendar()
 If screen=10 Then NewsReports()
 If screen=11 Then IntroduceWeek()
 If screen=12 Then ManageResources()
 If screen=13 Then SelectSlot()
 If screen=14 Then WorldLeaders()
 If screen=15 Then HallOfFame()
 If screen=16 Then EndCareer()
 If screen=17 Then Credits()
 If screen=18 Then Outro()
 ;scenes
 If screen=20 Then ShootScene()
 If screen=21 Then EditCharacter()
 If screen=22 Then Negotiations()
 If screen=23 Then WriteScene()
 If screen=24 Then Meeting()
 If screen=25 Then BookLocation()
 If screen=26 Then BookMusic()
 If screen=27 Then PlasticSurgery()
 If screen=28 Then CourtCase()
 If screen=29
  For award=1 To 5
   AwardCeremony(award)
  Next
 EndIf
 ;get-out clause
 If KeyDown(56) And KeyDown(45) Then End
Until screen=0
End 

;--------------------------------------------------------------------------
;////////////////////////// 20. SHOOT SCENE ///////////////////////////////
;--------------------------------------------------------------------------
Function ShootScene()
;load location
FilmLoader("Please Wait","Loading Set")
LoadSet()
;load atmosphere
FilmLoader("Please Wait","Loading Atmosphere")
optLight=3 : optAtmos=5 : optFog=3
If gamSet=23 Then optFog=0
LoadAtmos()
;load actors
FilmLoader("Please Wait","Loading Actors")
LoadActors()
;reset stats
FilmLoader("Please Wait","Finalizing World")
gamLeaver=0 : gamCollisions=0
gamEntShow=0 : gamArtShow=0
gamEntScore=0 : gamArtScore=0
gamEntReact=0 : gamArtReact=0
;introduce ambience
LoopSound sAtmos
chAtmos=PlaySound(sAtmos)
ChannelVolume chAtmos,0.5
;bustle of extras
If gamExtras(slot,GetDate())>0
 LoopSound sCrowd
 chCrowd=PlaySound(sCrowd)
 ChannelVolume chCrowd,0.1
EndIf
;replace music
StopChannel chTheme
music=sceneMusic(slot,gamProject(slot),gamScene)
If music>0
 LoopSound sMusic(music)
 chTheme=PlaySound(sMusic(music))
 ChannelVolume chTheme,0.3
EndIf
;frame rating
period=1000/FPS
time=MilliSecs()-period
SeedRnd(MilliSecs())
;MAIN LOOP
page=1 : no_pages=2+no_plays
go=0 : gotim=-20 : keytim=10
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
	
	;COUNTERS
	keytim=keytim-1
	If keytim<1 Then keytim=0
	flashTim=flashTim+1
	If flashTim>40 Then flashTim=0
	
	;PORTAL
    gotim=gotim+1
	If gotim>30 And keytim=0 And gamLeaver=0
	 ;quit
	 If KeyDown(1) Then go=-1
	 ;trigger shoot 
	 If KeyDown(28) 
	  gamLeaver=1 : PlaySound sCamera
	  ;obtain scores
	  gamEntScore=0 : gamArtScore=0
	  For cyc=1 To no_plays
	   ;performance
	   talent=charPer(pChar(cyc))
	   If charMakeUp(pChar(cyc))>0 Then talent=talent+5 ;make-up bonus
	   If charProp(pChar(cyc))>0 And charProp(pChar(cyc))<>11 Then talent=talent+5 ;prop bonus
	   If gamExtras(slot,GetDate())>0 Then talent=talent+5 ;extras bonus
	   temp=SceneRating(talent,sceneDir(slot,gamProject(slot),gamScene))
	   If temp>gamEntScore Then gamEntScore=temp 
	   ;acting
	   talent=charAct(pChar(cyc))
	   If charMakeUp(pChar(cyc))>0 Then talent=talent-5 ;make-up offset
	   If charProp(pChar(cyc))>0 And charProp(pChar(cyc))<>11 Then talent=talent-5 ;prop offset
	   If gamExtras(slot,GetDate())>0 Then talent=talent-5 ;extras offset
	   If gamResource(slot,3)>0 Then talent=talent+5 ;lighting bonus
	   If setPrice(gamSet)>0 Then talent=talent+(setPrice(gamSet)/500) ;location bonus
       temp=SceneRating(talent,sceneWri(slot,gamProject(slot),gamScene))
       If temp>gamArtScore Then gamArtScore=temp 
      Next
      ;music bonus
      music=sceneMusic(slot,gamProject(slot),gamScene)
      If music=>1 And music=<5 And gamEntScore<5 Then gamEntScore=gamEntScore+1
      If music=>6 And music=<10 And gamArtScore<5 Then gamArtScore=gamArtScore+1
     EndIf
    EndIf

    ;RATING PROCESS
	If gamLeaver>0 Then DevelopRatings()

    ;CONFIGURATION
    If keytim=0 And gamLeaver=0
     ;shortcuts
     For count=1 To (2+no_plays)
      If KeyDown(count+1) Then page=count : PlaySound sMenuBrowse : keytim=8
     Next
     ;browse pages
     If foc=1
      If MouseDown(2) Then page=page-1 : PlaySound sMenuBrowse : keytim=8
      If MouseDown(1) Then page=page+1 : PlaySound sMenuBrowse : keytim=8
     EndIf
     ;1. configure camera
     If foc=2 And page=1
      If MouseDown(2) Then camTarget=camTarget-1 : PlaySound sMenuBrowse : keytim=8
      If MouseDown(1) Then camTarget=camTarget+1 : PlaySound sMenuBrowse : keytim=8
     EndIf
     ;2. configure atmosphere
     If page=2 And gamResource(slot,3)>0
      If foc=2
       If MouseDown(2) Then optLight=optLight-1 : PlaySound sMenuBrowse : keytim=8
       If MouseDown(1) Then optLight=optLight+1 : PlaySound sMenuBrowse : keytim=8 
      EndIf
      If foc=3
       If MouseDown(2) Then optAtmos=optAtmos-1 : PlaySound sMenuBrowse : keytim=8
       If MouseDown(1) Then optAtmos=optAtmos+1 : PlaySound sMenuBrowse : keytim=8
      EndIf
      If foc=4
       If MouseDown(2) Then optFog=optFog-1 : PlaySound sMenuBrowse : keytim=8
       If MouseDown(1) Then optFog=optFog+1 : PlaySound sMenuBrowse : keytim=8 
      EndIf
     EndIf
     ;3. configure animation
     If foc=2 And page=>3
      cyc=page-2
      If MouseDown(2) Then pStance(cyc)=pStance(cyc)-1 : PlaySound sMenuBrowse : keytim=5
      If MouseDown(1) Then pStance(cyc)=pStance(cyc)+1 : PlaySound sMenuBrowse : keytim=5
      If pStance(cyc)<1 Then pStance(cyc)=no_anims
      If pStance(cyc)>no_anims Then pStance(cyc)=1
     EndIf
    EndIf
    ;limits
    If page<1 Then page=no_pages
    If page>no_pages Then page=1
    If camTarget<0 Then camTarget=no_plays
    If camTarget>no_plays Then camTarget=0
    If optLight<1 Then optLight=9
    If optLight>9 Then optLight=1
    If optAtmos<1 Then optAtmos=11
    If optAtmos>11 Then optAtmos=1
    If optFog<0 Then optFog=4
    If optFog>4 Then optFog=0
    ;no lighting!
    If gamResource(slot,3)=0 Then optLight=3 : optAtmos=0 : optFog=0
 
    ;ACTOR CYCLE
    ActorCycle()

    ;ATMOSPHERE
    ManageAtmos()

    ;CAMERA
    Camera()
    ;hide world!
    If KeyDown(87) 
     ClsColor 255,0,255
     CameraClsColor cam,255,0,255
     HideEntity world 
    EndIf
	
 If gamLeaver=0 Then UpdateWorld
 Next
 RenderWorld 1
 If gotim>-15 And gamCollisions=0 Then EnableCollisions()
 
 ;DISPLAY
 SetFont font(1)
 ;borders
 If page=1 Or gamLeaver>0
  Color 0,0,0 : Rect 0,0,100,600,1
  Color 0,0,0 : Rect 0,0,800,120,1
  Color 0,0,0 : Rect 700,0,100,600,1
  Color 0,0,0 : Rect 0,480,800,120,1
 EndIf
 ;logo
 DrawImage gLogo(2),400,65
 ;setup displays
 If gamLeaver=0
  ;options
  foc=0
  If page=1 ;camera
   DrawOption(1,150,65,"Control","Camera",1,2)
   If camTarget>0 Then namer$=charName$(pChar(camTarget)) Else namer$="Manual"
   DrawOption(2,150,100,"Target",namer$,1,2)
  EndIf
  If page=2 ;atmosphere
   DrawOption(1,150,65,"Control","Atmosphere",1,2)
   DrawOption(2,150,100,"Lighting",textLight$(optLight),1,2)
   DrawOption(3,150,130,"Atmosphere",textAtmos$(optAtmos),1,2)
   DrawOption(4,150,160,"Fog",textFog$(optFog),1,2)
  EndIf
  If page=>3 ;actors
   DrawOption(1,150,65,"Control",charName$(pChar(page-2)),1,2)
   DrawOption(2,150,100,"Stance",textAnim$(pStance(page-2)),1,2)
  EndIf
  ;advice
  If page=<2 And camTarget=-1
   Outline("UP/DOWN=Zoom In/Out, LEFT/RIGHT=Turn Left/Right, A/Z=Raise/Lower",400,580,0,0,0,255,255,255)
  EndIf
  If page=<2 And camTarget=>0
   Outline("UP/DOWN=Zoom In/Out, LEFT/RIGHT=Pan Left/Right, A/Z=Raise/Lower",400,580,0,0,0,255,255,255)
  EndIf
  If page=>3
   Outline("CURSORS=Move Character, Z=Run, A=Lift, SPACE=Make Camera Follow",400,580,0,0,0,255,255,255)
  EndIf
  ;crosshair
  If page=1
   DrawImage gCrosshair,400,300
   If flashTim>20
    Outline("PRESS ENTER",400,290,0,0,0,255,255,255) 
    Outline("TO SHOOT SCENE",400,310,0,0,0,255,255,255) 
   EndIf
  EndIf
  ;cursor
  If foc>0 And foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect
  DrawImage gCursor,MouseX()+10,MouseY()+9
 EndIf
 ;ratings
 If gamLeaver>0
  If gamEntShow=0 And gamLeaver>10 Then DrawImage gStars(1),Rnd(340,360),Rnd(530,550)
  If gamEntShow>0 Then DrawImage gStars(gamEntShow),350,540
  If gamArtShow=0 And gamLeaver>45 Then DrawImage gHearts(1),Rnd(440,460),Rnd(530,550)
  If gamArtShow>0 Then DrawImage gHearts(gamArtShow),450,540
 EndIf
 ;diagnostics
 ;Outline("Performing Potential:",100,300,0,0,0,255,255,255)
 ;Outline("Acting Potential:",100,315,0,0,0,255,255,255)
 ;mask shaky start!
 If gotim=<0 Then FilmLoader("Please Wait","Finalizing World")

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()
 ;catch photo
 current=scenePer(slot,gamProject(slot),gamScene)+sceneAct(slot,gamProject(slot),gamScene)
 If go=1 And ((gamEntScore+gamArtScore)>current Or gamResource(slot,5)=0)
  sceneShot(gamScene)=CreateImage(600,400)
  GrabImage sceneShot(gamScene),400,300
 EndIf

Wend
;restore sound
QuickLoader(400,300,"Please Wait","Processing Footage")
StopChannel chAtmos
If gamExtras(slot,GetDate())>0 Then StopChannel chCrowd
If sceneMusic(slot,gamProject(slot),gamScene)>0 Then StopChannel chTheme
LoopSound sTheme
chTheme=PlaySound(sTheme)
ChannelVolume chTheme,1.0
ChannelPitch chTheme,44010
;remove atmospherics
FreeEntity world
FreeEntity cam
FreeEntity camPivot
FreeEntity light
FreeEntity lightPivot
FreeEntity dummy
;remove players
For cyc=1 To no_plays
 FreeEntity p(cyc)
 FreeEntity pPivot(cyc)
 FreeEntity pShadow(cyc)
Next
ClearCollisions
;process footage
If go=1
 current=scenePer(slot,gamProject(slot),gamScene)+sceneAct(slot,gamProject(slot),gamScene)
 If (gamEntScore+gamArtScore)=>current Or gamResource(slot,5)=0
  ;save image
  ResizeImage sceneShot(gamScene),150,100
  SaveImage sceneShot(gamScene),"Projects/Career0"+slot+"/Project"+Dig$(gamProject(slot),10)+"/Scene0"+gamScene+".bmp"
  MaskImage sceneShot(gamScene),255,0,255
  ;find star
  star=0 : hi=0
  For cyc=1 To no_plays
   If charPop(pChar(cyc))>hi Then star=pChar(cyc) : hi=charPop(pChar(cyc))
  Next
  sceneStar(slot,gamProject(slot),gamScene)=star
  ;save changes
  scenePer(slot,gamProject(slot),gamScene)=gamEntScore
  sceneAct(slot,gamProject(slot),gamScene)=gamArtScore
  sceneState(slot,gamProject(slot),gamScene)=2
  SaveProgress()
 EndIf
 ;affect participants
 For cyc=1 To no_plays
  char=pChar(cyc)
  charAtt(char)=charAtt(char)+PursueValue(charAtt(char),statLevel(gamArtScore),1) 
  charHap(char)=charHap(char)+PursueValue(charHap(char),statLevel(gamEntScore),1) 
  charPer(char)=charPer(char)+PursueValue(charPer(char),statLevel(gamEntScore),1) 
  charAct(char)=charAct(char)+PursueValue(charAct(char),statLevel(gamArtScore),1)
  CheckLimits(char)
  charWorked(char)=1
 Next
 ;acknowledge resources
 If gamResource(slot,3)=1 Then gamResource(slot,3)=2 
 If gamResource(slot,5)=1 Then gamResource(slot,5)=2  
EndIf
;proceed
screen=5
End Function

;------------------------------------------------------------------------------
;///////////////////////////// 23. WRITE SCENE ////////////////////////////////
;------------------------------------------------------------------------------
Function WriteScene()
;load setting
FilmLoader("Please Wait","Preparing To Write")
ChannelVolume chTheme,0.5
negSetting=3 : camFoc=1
PrepareMeeting()
camType=99
;reset values
gamLeaver=0
gamEntShow=0 : gamArtShow=0
gamEntScore=0 : gamArtScore=0
gamEntReact=0 : gamArtReact=0
;typing effect
LoopSound sTyping
chAtmos=PlaySound(sTyping)
ChannelVolume chAtmos,1.0
;frame rating
period=1000/FPS  
time=MilliSecs()-period
SeedRnd(MilliSecs())
;MAIN LOOP
foc=1 : oldfoc=foc
keytim=0 : go=0 : gotim=0
While go=0

	Cls
	Repeat
		elapsed=MilliSecs()-time
	Until elapsed
    ticks=elapsed/period
    tween#=Float(elapsed Mod period)/Float(period)
	
 For k=1 To ticks
	time=time+period
	
	;RATING PROCESS
	gotim=gotim+1 
	If gotim>100 And gamLeaver=0
	 ;obtain scores
	 gamLeaver=1
	 gamEntScore=0 : gamArtScore=0
	 For cyc=1 To no_plays
	  temp=SceneRating(charDir(pChar(cyc)),5)
	  If temp>gamEntScore Then gamEntScore=temp
      temp=SceneRating(charWri(pChar(cyc)),5)
      If temp>gamArtScore Then gamArtScore=temp 
     Next
	 ;note participants
	 If no_plays=1 Then director=1 Else director=2 
	 sceneDirector(slot,gamProject(slot),gamScene)=pChar(director)
	 sceneWriter(slot,gamProject(slot),gamScene)=pChar(1) 
	EndIf
	;process ratings
	If gamLeaver>0 Then DevelopRatings()
	
	;SPEAKING
	For cyc=1 To no_plays
	 pSpeaking(cyc)=1
	 FacialExpressions(cyc)
	Next
	
	;CAMERA
	If gotim<190 Then camTX#=-48 : camTY#=25 : camTZ#=-40 
	If gotim=>190 Then camTX#=-70 : camTY#=20 : camTZ#=50  
	Camera()
	
 UpdateWorld
 Next  
 RenderWorld 1

 ;DISPLAY
 DrawImage gLogo(2),400,65
 ;ratings
 If gamLeaver>0
  If gamEntShow=0 And gamLeaver>10 Then DrawImage gStars(1),Rnd(340,360),Rnd(550,570)
  If gamEntShow>0 Then DrawImage gStars(gamEntShow),350,560
  If gamArtShow=0 And gamLeaver>45 Then DrawImage gHearts(1),Rnd(440,460),Rnd(550,570)
  If gamArtShow>0 Then DrawImage gHearts(gamArtShow),450,560
 EndIf
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect 
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;free entities	
StopChannel chAtmos
ChannelVolume chTheme,1.0
ChannelPitch chTheme,44010
FreeEntity world
FreeEntity cam 
FreeEntity camPivot
FreeEntity dummy
FreeEntity light
For cyc=1 To no_plays
 FreeEntity p(cyc)
Next
;acknowledge changes
current=sceneDir(slot,gamProject(slot),gamScene)+sceneWri(slot,gamProject(slot),gamScene)
If (gamEntScore+gamArtScore)=>current Or gamResource(slot,4)=0
 sceneDir(slot,gamProject(slot),gamScene)=gamEntScore
 sceneWri(slot,gamProject(slot),gamScene)=gamArtScore
EndIf
If sceneState(slot,gamProject(slot),gamScene)<1 Then sceneState(slot,gamProject(slot),gamScene)=1
;affect participants
For cyc=1 To no_plays
 char=pChar(cyc)
 charAtt(char)=charAtt(char)+PursueValue(charAtt(char),statLevel(gamArtScore),1) 
 charHap(char)=charHap(char)+PursueValue(charHap(char),statLevel(gamEntScore),1) 
 charDir(char)=charDir(char)+PursueValue(charDir(char),statLevel(gamEntScore),1) 
 charWri(char)=charWri(char)+PursueValue(charWri(char),statLevel(gamArtScore),1)
 CheckLimits(char)
 charWorked(char)=1
Next
;acknowledge resources
If gamResource(slot,4)=1 Then gamResource(slot,4)=2 
;proceed
SaveProgress()
screen=5
End Function

;--------------------------------------------------------------------------
;/////////////////////////// ??. SHOW MOVIE ///////////////////////////////
;--------------------------------------------------------------------------
Function ShowMovie(project)
;load location
FilmLoader("Please Wait","Preparing Movie")
gamSet=7 : gamMovie=1
LoadSet()
;load atmos
optLight=1 : optAtmos=7 : optFog=2
LoadAtmos() 
;adjust camera
camType=99
camX#=120 : camY#=100 : camZ#=130
PositionEntity cam,camX#,camY#,camZ# 
;get screens
tVideo(6)=LoadTexture("Graphics/Studio0"+gamStudio(slot)+".bmp")
tVideo(12)=tVideo(6)
For count=1 To 5
 tVideo(6+count)=LoadTexture("Projects/Career0"+slot+"/Project"+Dig$(project,10)+"/Scene0"+count+".bmp")
Next
EntityTexture FindChild(world,"Screen"),tVideo(1)
;crowd ambience
StopChannel chTheme
LoopSound sCrowd
chAtmos=PlaySound(sCrowd)
ChannelVolume chAtmos,0.3
;frame rating
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
page=1
go=0 : gotim=-100 : keytim=10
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
	
	;SHOW FOOTAGE
	oldPage=page
    gotim=gotim+1
    If page=<5 Then counter=50 Else counter=150
	If gotim>counter 
	 ;adjust scene
	 page=page+1 : gotim=1
	 If page=6 Then ProduceSound(sWelcome,0,0.5)
	 If page=>7 And page=<11
	  ProduceSound(sPopReact(scenePer(slot,project,page-6)),0,0.5) 
	  ProduceSound(sArtReact(sceneAct(slot,project,page-6)),0,0.5)
	  ;play music 
	  If ChannelPlaying(chTheme) Then StopChannel chTheme
	  music=sceneMusic(slot,gamProject(slot),page-6)
	  If music>0
 	   LoopSound sMusic(music)
 	   chTheme=PlaySound(sMusic(music))
 	   ChannelVolume chTheme,0.4
	  EndIf 
	 EndIf
	EndIf
	;update screen
	If page<>oldPage And page=<12
	 EntityTexture FindChild(world,"Screen"),tVideo(page)
	EndIf
	;leaving process 
	If page=>12 And ChannelPlaying(chTheme) Then StopChannel chTheme
	If page>12 Or (KeyDown(1) And gotim>50) Then go=1 

    ;ATMOSPHERE
    ManageAtmos()

    ;CAMERA
    camTX#=-50 : camTY#=70 : camTZ#=-52 
    If page=>12 Then camTX#=50 : camTY#=100 : camTZ#=-130
    Camera()
	
 UpdateWorld
 Next
 RenderWorld 1
 
 ;DISPLAY
 SetFont font(1)
 ;mask shaky start!
 If gotim=<0 Then FilmLoader("Please Wait","Preparing Movie")

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;restore sound
;Loader("Please Wait","Leaving Cinema")
StopChannel chAtmos
If ChannelPlaying(chTheme) Then StopChannel chTheme
LoopSound sTheme
chTheme=PlaySound(sTheme)
ChannelVolume chTheme,1.0
;remove atmospherics
FreeEntity world
FreeEntity cam
FreeEntity camPivot
FreeEntity light
FreeEntity lightPivot
FreeEntity dummy
;remove screens
For count=6 To 11
 FreeTexture tVideo(count)
Next
;proceed
go=0 : gotim=0 : keytim=10
gamMovie=0 : screen=7
End Function

;/////////////////////////////////////////////////////////////////////////////////////
;------------------------------ RELATED FUNCTIONS ------------------------------------
;/////////////////////////////////////////////////////////////////////////////////////

;DEVELOP RATINGS
Function DevelopRatings()
 gamLeaver=gamLeaver+1
 If screen=20 And gamLeaver>120 Then go=1
 If screen=23 And gamLeaver>230 Then go=1
 ;pop grades
 gamEntShow=0
 If gamLeaver>30 And gamEntScore=>1 Then gamEntShow=1 
 If gamLeaver>35 And gamEntScore=>2 Then gamEntShow=2 
 If gamLeaver>40 And gamEntScore=>3 Then gamEntShow=3 
 If gamLeaver>45 And gamEntScore=>4 Then gamEntShow=4 
 If gamLeaver>50 And gamEntScore=>5 Then gamEntShow=5
 If gamEntShow=gamEntScore And gamEntReact=0
  ProduceSound(sPopReact(gamEntScore),0,0.5)
  gamEntReact=1
 EndIf
 ;art grades
 gamArtShow=0
 If gamLeaver>55 And gamArtScore=>1 Then gamArtShow=1 
 If gamLeaver>60 And gamArtScore=>2 Then gamArtShow=2 
 If gamLeaver>65 And gamArtScore=>3 Then gamArtShow=3 
 If gamLeaver>70 And gamArtScore=>4 Then gamArtShow=4 
 If gamLeaver>75 And gamArtScore=>5 Then gamArtShow=5
 If gamArtShow=gamArtScore And gamArtReact=0
  ProduceSound(sArtReact(gamArtScore),0,0.5)
  gamArtReact=1
 EndIf
End Function

;DETERMINE SCENE RATING
Function SceneRating(talent,limit)
 ;get initial rating
 value=1
 If screen=23 Then factor=55 Else factor=60
 If screen=23 Then offset=-25 Else offset=-60
 randy=Rnd(offset,talent*3)
 If randy=>factor And (gotim=>100 Or screen=23) Then value=2
 If randy=>factor*2 And (gotim=>200 Or screen=23) Then value=3
 If randy=>factor*3 And (gotim=>300 Or screen=23) Then value=4
 If randy=>factor*4 And (gotim=>400 Or screen=23) Then value=5
 If value>limit Then value=limit
 Return value
End Function

;DETERMINE PROJECT RATING
Function ProjectRating(project,task)
 value=1 : total=0
 For count=1 To 5
  If task=1 Then total=total+sceneDir(slot,project,count)
  If task=2 Then total=total+sceneWri(slot,project,count)
  If task=3 Then total=total+scenePer(slot,project,count)
  If task=4 Then total=total+sceneAct(slot,project,count)
 Next
 floater#=Float(total)/4.5
 value=Floor(floater#)
 If value<1 Or projState(slot,project)=0 Then value=1
 If value>5 Then value=5
 Return value
End Function

;COUNT PROJECTS
Function CountProjects()
 value=0
 For count=1 To 10
  If projState(slot,count)=>2 Then value=value+1
 Next
 Return value
End Function

;COUNT SCENES
Function CountScenes(task) ;1=written, 2=filmed
 value=0
 For count=1 To 5
  If sceneState(slot,gamProject(slot),count)=>task Then value=value+1
 Next
 Return value
End Function

;COUNT SONGS
Function CountSongs(project)
 value=0
 For count=1 To 5
  If sceneMusic(slot,project,count)>0 Then value=value+1
 Next
 Return value
End Function

;ASSESS STAR POWER
Function GetStarPower(project)
 ;producer foundation
 value=charPop(gamCrew(slot,1))
 ;writer & director
 value=value+charPop(GetStar(project,1))
 value=value+charPop(GetStar(project,2))
 ;screen stars
 For count=1 To 5
  value=value+charPop(sceneStar(slot,project,count))
 Next
 ;average
 value=value/8
 Return value
End Function

;ASSESS GROUP REPUTATION
Function GetRepPower(project)
 ;producer foundation
 value=charRep(gamCrew(slot,1))
 ;writer & director
 value=value+charRep(GetStar(project,1))
 value=value+charRep(GetStar(project,2))
 ;screen stars
 For count=1 To 5
  value=value+charRep(sceneStar(slot,project,count))
 Next
 ;average
 value=value/8
 Return value
End Function

;FIND KEY WORKER (in scene)
Function GetStar(project,task) ;1=director,2=writer,3=star
 leader=0 : hi=0
 For count=1 To 5
  If task=1 Then char=sceneDirector(slot,project,count)
  If task=2 Then char=sceneWriter(slot,project,count)
  If task=3 Then char=sceneStar(slot,project,count)
  If charPop(char)>hi Then leader=char : hi=charPop(char)
 Next
 Return leader
End Function

;FIND BEST SKILL (in crew)
Function FindTalent(task) ;1=pop - 8=act
 leader=0 : hi=0
 For count=1 To 8
  char=gamCrew(slot,count)
  If task=1 And charPop(char)>hi Then leader=char : hi=charPop(char)
  If task=2 And charRep(char)>hi Then leader=char : hi=charRep(char)
  If task=3 And charAtt(char)>hi Then leader=char : hi=charAtt(char)
  If task=4 And charHap(char)>hi Then leader=char : hi=charHap(char)
  If task=5 And charDir(char)>hi Then leader=char : hi=charDir(char)
  If task=6 And charWri(char)>hi Then leader=char : hi=charWri(char)
  If task=7 And charPer(char)>hi Then leader=char : hi=charPer(char)
  If task=8 And charAct(char)>hi Then leader=char : hi=charAct(char)
 Next
 Return leader
End Function

;FIND SCENE QUALITY
Function FindScene(project,task) ;1=directing - 4=acting
 hi=0
 For count=1 To 5
  If task=1 And sceneDir(slot,project,count)>hi Then hi=sceneDir(slot,project,count)
  If task=2 And sceneWri(slot,project,count)>hi Then hi=sceneWri(slot,project,count)
  If task=3 And scenePer(slot,project,count)>hi Then hi=scenePer(slot,project,count)
  If task=4 And sceneAct(slot,project,count)>hi Then hi=sceneAct(slot,project,count)
 Next
 Return hi
End Function

;COUNT RESOURCES
Function CountResources()
 value=0
 For count=1 To 6
  If gamResource(slot,count)>0 Then value=value+1
 Next
 Return value
End Function