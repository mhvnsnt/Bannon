;//////////////////////////////////////////////////////////////////////////////
;--------------------------- GRASS ROOTS: CAREER ------------------------------
;//////////////////////////////////////////////////////////////////////////////

;//////////////////////////////////////////////////////////////////////////////
;---------------------------- 19. CAMPAIGN MENU -------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function CampaignMenu()
;frame rating
timer=CreateTimer(60)
;MAIN LOOP
confirmA=0 : confirmB=0
game=1 : screenSource=0
foc=1 : oldfoc=foc
go=0 : gotim=0 : keytim=20
While go=0

 Cls
 frames=WaitTimer(timer)
 For framer=1 To frames
	
	;timers
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PORTAL
    gotim=gotim+1
	If gotim>30 And keytim=0
	 ;leave
	 If KeyDown(1) 
	  If confirmA=0 And confirmB=0 Then go=-1
	  If confirmA=1 Then confirmA=0 : PlaySound sMenuBrowse : keytim=20
	  If confirmB=1 Then confirmB=0 : PlaySound sMenuBrowse : keytim=20 
	 EndIf
	 ;proceed
	 If KeyDown(28) Or JoyDown(1) Or MouseDown(1)
	  If foc=1 Or foc=4 Then go=1
	  If foc=2 And confirmA=1 Then go=1
	  If foc=2 And confirmA=0 Then confirmA=1 : PlaySound sMenuBrowse : keytim=20
	  If foc=5 Then go=-1
	 EndIf
	EndIf
	
	;CONFIGURATION 
	If gotim>30 And keytim=0
	 ;highlight options
	 If KeyDown(200) Or JoyYDir()=-1
	  newFoc=foc-1
	  If foc=3 And gamChar=0 Then newFoc=1  
	  If foc<>newFoc Then foc=newFoc : keytim=10
	 EndIf
	 If KeyDown(208) Or JoyYDir()=1
	  newFoc=foc+1
	  If foc=1 And gamChar=0 Then newFoc=3  
	  If foc<>newFoc Then foc=newFoc : keytim=10
	 EndIf
	 ;limits
	 If foc<1 Then foc=1
	 If foc>5 Then foc=5
	EndIf 
	
	;RESETTING PROCESS
	If gotim>20 And keytim=0 And foc=3
	 If KeyDown(28) Or JoyDown(1) Or MouseDown(1)
	  ;confirm?
	  If confirmB=0 Then confirmB=1 : PlaySound sMenuBrowse : keytim=20
	  ;execute
	  If confirmB=1 And keytim=0
	   Loader("Please Wait","Resetting World")
	   PlaySound sMenuBrowse : keytim=20
	   LoadWorld()
	   LoadChars()
	   LoadPhotos()
	   If gamChar>0 And charSquad(gamChar)<>gamTeam
	    Trade(gamChar,gamTeam)
	   EndIf
	   SaveWorld()
	   SaveChars()
	   PlaySound sTrash : confirmB=0
	  EndIf
	 EndIf  
	EndIf
	;reset confirmer
	If foc<>2 Then confirmA=0
	If foc<>3 Then confirmB=0  
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 TileImage gSea
 DrawImage gMap,rX#(400),rY#(300)
 TileImage gBlackout
 DrawImage gLogo(1),rX#(260),rY#(260)
 ;options
 SetFont font(1)
 x=620 : y=160
 If gamChar=0
  DrawOption(1,rX#(x),rY#(210),"START CAMPAIGN","")
 EndIf
 If gamChar>0
  DrawOption(1,rX#(x),rY#(185),"CONTINUE CAMPAIGN","")
  If foc=1 Then DrawProfile(gamChar,rX#(x),rY#(185),1)
  If foc=2 And confirmA=1 Then namer$="ARE YOU SURE?" Else namer$="END CAMPAIGN"
  DrawOption(2,rX#(x),rY#(230),namer$,"")
  If foc=2 Then DrawProfile(gamChar,rX#(x),rY#(230),1)
 EndIf
 If foc=3 And confirmB=1 Then namer$="ARE YOU SURE?" Else namer$="RESET WORLD" 
 DrawOption(3,rX#(x),rY#(290),namer$,"")
 DrawOption(4,rX#(x),rY#(345),"HALL OF FAME","")
 DrawOption(5,rX#(400),rY#(560),"<<< BACK <<<","")
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect  
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
FreeTimer timer
If go=1 Then PlaySound sMenuGo Else PlaySound sMenuBack 
If go=1
 ;resume campaign
 If foc=1 And gamChar>0 Then screen=17
 ;begin campaign 
 If foc=1 And gamChar=0 
  gamChar=1 : gamTeam=21
  saver=gamChar : squad=gamTeam
  screen=51 : screenAgenda=4
 EndIf
 ;retire campaign
 If foc=2
  negChar=0
  For count=1 To squadSize(gamTeam)
   If negChar=0 And squadRoster(gamTeam,count)<>gamChar Then negChar=squadRoster(gamTeam,count) 
  Next 
  negTopic=-1 : screen=52 
 EndIf
 ;hall of fame
 If foc=4 Then screen=20
EndIf
;exit
If go=-1 Then screen=1
End Function

;//////////////////////////////////////////////////////////////////////////////
;---------------------------- 17. ADVENTURE HUB -------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function AdventureMenu()
;restore last setting
matchVenue=gamVenue
matchAtmos=gamAtmos
matchBall=gamBall
;prepare for tactics
matchHumans=1
teamSide(1)=1
;frame rating
timer=CreateTimer(60)
;MAIN LOOP
game=1 : screenSource=3
foc=7 : oldfoc=foc
go=0 : gotim=0 : keytim=20
While go=0

 Cls
 frames=WaitTimer(timer)
 For framer=1 To frames
	
	;timers
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PORTAL
    gotim=gotim+1
	If gotim>30 And keytim=0
	 ;leave
	 If KeyDown(1) Then go=-1
	 ;proceed
	 If KeyDown(28) Or JoyDown(1) Or MouseDown(1)
	  If foc=8 Then go=-1 Else go=1
	 EndIf
	EndIf
	
	;CONFIGURATION 
	If gotim>30 And keytim=0
	 ;browse up
	 If KeyDown(200) Or JoyYDir()=-1 
	  newFoc=foc-1
	  If foc=1 Then newFoc=foc
	  If foc=>7 And foc=<8 Then newFoc=6
	  If newFoc<>foc Then foc=newFoc : keytim=10
	 EndIf
	 ;browse down
	 If KeyDown(208) Or JoyYDir()=1 
	  newFoc=foc+1
	  If foc=>7 And foc=<8 Then newFoc=foc
	  If newFoc<>foc Then foc=newFoc : keytim=10
	 EndIf
	 ;browse left
	 If KeyDown(203) Or JoyXDir()=-1
	  newFoc=foc
	  If foc=7 Then newFoc=8
	  If newFoc<>foc Then foc=newFoc : keytim=10
	 EndIf
	 ;browse right
	 If KeyDown(205) Or JoyXDir()=1 
	  newFoc=foc
	  If foc=8 Then newFoc=7
	  If newFoc<>foc Then foc=newFoc : keytim=10
	 EndIf
	EndIf 
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 TileImage gSea
 DrawImage gMap,rX#(400),rY#(300)
 TileImage gBlackout
 DrawImage gLogo(1),rX#(260),rY#(260)
 ;options
 SetFont font(1)
 x=620 : y=160
 DrawOption(1,rX#(x),rY#(y),"EDIT TEAM","")
 DrawOption(2,rX#(x),rY#(y+45),"EDIT TACTICS","")
 DrawOption(3,rX#(x),rY#(y+90),"TRAINING","")
 DrawOption(4,rX#(x),rY#(y+145),"RECRUIT PLAYER","")
 DrawOption(5,rX#(x),rY#(y+190),"DISMISS PLAYER","")
 DrawOption(6,rX#(x),rY#(y+235),"STUDY DATABASE","")
 DrawOption(7,rX#(500),rY#(560),">>> MOVE ON >>>","")
 DrawOption(8,rX#(300),rY#(560),"<<< SAVE & EXIT <<<","")
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect  
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
FreeTimer timer
If go=1 Then PlaySound sMenuGo Else PlaySound sMenuBack 
If go=1
 If foc=1 Then team=1 : teamSide(team)=1 : matchHumans=1 : squad=gamTeam : screen=12 : screenAgenda=1 ;edit team
 If foc=2 Then team=1 : teamSide(team)=1 : matchHumans=1 : squad=gamTeam : screen=14 ;edit tactics
 If foc=3 Then squad=gamTeam : screen=12 : screenAgenda=3 ;training
 If foc=4 Then squad=gamTarget : screen=12 : screenAgenda=2 ;recruit
 If foc=5 Then squad=gamTeam : screen=12 : screenAgenda=2 ;dismiss
 If foc=6 Then screen=18 ;database
 If foc=7 Then screen=16 ;move on
EndIf
If go=-1 Then screen=19
End Function

;//////////////////////////////////////////////////////////////////////////////
;----------------------------- 16. NAVIGATION ---------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function Navigation()
;honour move request
moveTim=0
If gamVariable>100 Then foc=gamVariable-100 : moveTim=1
;frame rating
timer=CreateTimer(60)
;MAIN LOOP
go=0 : gotim=0 : keytim=20
While go=0

 Cls
 frames=WaitTimer(timer)
 For framer=1 To frames
	
	;timers
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PORTAL
    gotim=gotim+1
	If gotim>30 And keytim=0 And moveTim=0
	 ;leave
	 If KeyDown(1) Then go=-1
	 ;proceed
	 If KeyDown(28) Or JoyDown(1) Or MouseDown(1) 
	  If foc<>gamSource Then moveTim=1 : PlaySound sMenuGo
	  If foc=gamSource Then go=-1
	 EndIf
	 ;progress cheat!
	 If KeyDown(199) Then gamSource=foc : PlaySound sSwing : keytim=20
	 ;conquer cheat
	 If KeyDown(56) And KeyDown(46) Then gamConquest(foc)=1 : PlaySound sCrowd(4) : keytim=20 
	EndIf
	;travel delay
	If moveTim>0 Then moveTim=moveTim+1
	If gamVariable<100 And moveTim>20 Then go=1
	If gamVariable>100 And moveTim>60 Then go=1 
	
	;clock directions
	cUp(0)=0 : cDown(0)=0 : cLeft(0)=0 : cRight(0)=0
	If KeyDown(200) Or JoyYDir()=-1 Then cUp(0)=1
	If KeyDown(208) Or JoyYDir()=1 Then cDown(0)=1
	If KeyDown(203) Or JoyXDir()=-1 Then cLeft(0)=1
	If KeyDown(205) Or JoyXDir()=1 Then cRight(0)=1 
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 TileImage gSea
 x=400 : y=300
 DrawImage gMap,rX#(x),rY#(y)
 ;mouse hotspots
 If moveTim=0
  foc=MapRequest(gamSource)
  For count=1 To 20
   If MouseX()>(rX#(x)+mapX(count))-(mapWidth(count)/3) And MouseX()<(rX#(x)+mapX(count))+(mapWidth(count)/3) And MouseY()>(rY#(y)+mapY(count))-(mapHeight(count)/3) And MouseY()<(rY#(y)+mapY(count))+(mapHeight(count)/3)
    If Connected(gamSource,count) Then foc=count
   EndIf
  Next
 EndIf
 ;territories
 sourceX=0 : sourceY=0 : targetX=0 : targetY=0 
 For count=1 To 20
  If count=gamSource Then sourceX=rX#(x)+mapX(count) : sourceY=rY#(y)+mapY(count)
  If count=gamSource And moveTim=0 Then DrawImage gBall,rX#(x)+mapX(count),rY#(y)+mapY(count)
  If count=foc And moveTim>0 Then DrawImage gBall,rX#(x)+mapX(count),rY#(y)+mapY(count)
  If foc=count
   DrawImage gArea(count,1),rX#(x)+mapX(count),rY#(y)+mapY(count)
   SetFont font(0)
   Outline(mapName$(count),rX#(x)+mapX(count),rY#(y)+mapY(count),0,0,0,255,230,100)
   targetX=rX#(x)+mapX(count) : targetY=rY#(y)+mapY(count)
  EndIf
  If foc<>count And count<>gamSource
   ;If gamConquest(count)=-1 Then DrawImage gArea(count,3),rX#(x)+mapX(count),rY#(y)+mapY(count)
   If gamConquest(count)=<0 Then DrawImage gArea(count,0),rX#(x)+mapX(count),rY#(y)+mapY(count)
   If gamConquest(count)=1 Then DrawImage gArea(count,2),rX#(x)+mapX(count),rY#(y)+mapY(count)
  EndIf
 Next
 ;plot switching lines
 If sourceX<>0 And sourceY<>0 And targetX<>0 And targetY<>0 And sourceX<>targetX And sourceY<>targetY
  DrawLine(sourceX,sourceY,targetX,targetY,250,Rnd(180,220),100)
 EndIf
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect  
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
FreeTimer timer
If go=-1 Then PlaySound sMenuBack 
If go=1 
 gamTarget=foc
 If gamAdvanced=0 Then AdvanceDate()
 If squadSize(gamTarget)>5 Then ranger=5 Else ranger=squadSize(gamTarget)
 gamHost=squadRoster(gamTarget,Rnd(1,ranger))
 GenerateMatch()
 screen=53
EndIf
If go=-1 Then screen=17
End Function

;//////////////////////////////////////////////////////////////////////////////
;---------------------------- 21. SELECT AREA ---------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function SelectArea()
;frame rating
timer=CreateTimer(60)
;MAIN LOOP
foc=9 : oldfoc=foc
go=0 : gotim=0 : keytim=20
While go=0

 Cls
 frames=WaitTimer(timer)
 For framer=1 To frames
	
	;timers
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PORTAL
    gotim=gotim+1
	If gotim>30 And keytim=0
	 ;leave
	 ;If KeyDown(1) Then go=-1
	 ;proceed
	 If KeyDown(28) Or JoyDown(1) Or MouseDown(1) Then go=1
	EndIf
	
	;CONFIGURATION
	If gotim>30 And keytim=0
	 ;clock directions
	 cUp(0)=0 : cDown(0)=0 : cLeft(0)=0 : cRight(0)=0
	 If KeyDown(200) Or JoyYDir()=-1 Then cUp(0)=1
	 If KeyDown(208) Or JoyYDir()=1 Then cDown(0)=1
	 If KeyDown(203) Or JoyXDir()=-1 Then cLeft(0)=1
	 If KeyDown(205) Or JoyXDir()=1 Then cRight(0)=1
	 ;explore routes
	 request=MapRequest(foc)
	 If request=>1 And request=<20 Then foc=request : keytim=10
	EndIf
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 TileImage gSea
 x=400 : y=300
 DrawImage gMap,rX#(x),rY#(y)
 ;mouse hotspots
 For count=1 To 20
  If MouseX()>(rX#(x)+mapX(count))-(mapWidth(count)/3) And MouseX()<(rX#(x)+mapX(count))+(mapWidth(count)/3) And MouseY()>(rY#(y)+mapY(count))-(mapHeight(count)/3) And MouseY()<(rY#(y)+mapY(count))+(mapHeight(count)/3)
   foc=count
  EndIf
 Next
 ;territories
 For count=1 To 20
  If foc=count
   DrawImage gArea(count,1),rX#(x)+mapX(count),rY#(y)+mapY(count)
   DrawImage charPhoto(gamChar),rX#(x)+mapX(count),(rY#(y)+mapY(count))-15
   SetFont font(0)
   Outline(mapName$(count),rX#(x)+mapX(count),rY#(y)+mapY(count),0,0,0,255,230,100)
   targetX=rX#(x)+mapX(count) : targetY=rY#(y)+mapY(count)
  EndIf
  If foc<>count
   DrawImage gArea(count,0),rX#(x)+mapX(count),rY#(y)+mapY(count)
  EndIf
 Next
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect  
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
FreeTimer timer
If go=1 Then PlaySound sMenuGo Else PlaySound sMenuBack 
If go=1 
 gamTarget=foc : gamSource=gamTarget
 If squadSize(gamTarget)>5 Then ranger=5 Else ranger=squadSize(gamTarget)
 gamHost=squadRoster(gamTarget,Rnd(1,ranger))
 matchVenue=9 : matchAtmos=1 : matchCrowd=0
 If gamTarget=9 Or gamTarget=10 Or (gamTarget=>12 And gamTarget=<17) Or gamTarget=19 Then matchVenue=8
 gamPromo=15 : screen=53
EndIf
If go=-1 Then screen=19
End Function

;-----------------------------------------------------------------
;////////////////////// 54. TRAINING /////////////////////////////
;-----------------------------------------------------------------
Function Training()
;load setting
Loader("Please Wait","Preparing To Train")
ChannelVolume chTheme,0.5
;location
world=LoadAnimMesh("World/Gym/Gym.3ds")
For count=1 To 2
 If FindChild(world,"Net0"+count)>0 
  EntityTexture FindChild(world,"Net0"+count),tNet(3)
  EntityAlpha FindChild(world,"Net0"+count),0.6
 EndIf
Next
For count=1 To 50
 If FindChild(world,"Crowd"+Dig$(count,10))>0
  HideEntity FindChild(world,"Crowd"+Dig$(count,10))
 EndIf
Next
;atmosphere
LoadAtmos()
CameraFogMode cam,0
;character
pX#(1)=180 : pZ#(1)=340
pY#(1)=6 : pA#(1)=160
LoadMeeter(1,negChar)
;prepare camera
camX#=pX#(1)-39 : camY#=pY#(1)+24 : camZ#=pZ#(1)-46
PositionEntity cam,camX#,camY#,camZ#
camPivX#=pX#(1)+15 : camPivY#=pY#(1)+21 : camPivZ#=pZ#(1)-10
PositionEntity camPivot,camPivX#,camPivY#,camPivZ#
camType=99 : camFoc=1
PointEntity light,p(1)
;frame rating
timer=CreateTimer(60)
;MAIN LOOP
oldCourse=-1 : oldLevel=-1
foc=1 : oldfoc=foc
go=0 : gotim=-20 : keytim=10
While go=0
 
 Cls

 frames=WaitTimer(timer)
 For framer=1 To frames
	
	;timers
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PORTAL
    gotim=gotim+1
	If gotim>40 And keytim=0  
	 ;leave
	 If KeyDown(1) Then go=-1
	 ;activations
	 If KeyDown(28) Or JoyDown(1) Or MouseDown(1)
	  ;trigger course
	  If foc=<6 And charTrainCourse(negChar)<>foc
	   blocked=0
	   If charInjured(negChar)>0 Or charVariable(negChar)=3 Or charOldVariable(negChar)=3 Then blocked=1
	   If blocked=1 Then PlaySound sVoid : keytim=20
	   If blocked=0
	    PlaySound sMenuBrowse : PlaySound sStep(1)
	    charTrainCourse(negChar)=foc : keytim=20
	    If charTrainLevel(negChar)<1 Then charTrainLevel(negChar)=1
	   EndIf
	  EndIf
	  ;proceed
	  If foc=8 And keytim=0 Then go=1
	 EndIf
	EndIf
	
	;CONFIGURE
	If gotim>40 And keytim=0 
	 ;highlight option
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=10
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=10
	 If foc<0 Then foc=0
	 If foc>8 Then foc=8 
	 ;adjust intensity
	 If foc=7 
	  If KeyDown(203) Or JoyXDir()=-1 Or MouseDown(2) 
	   PlaySound sMenuBrowse : keytim=10
	   charTrainLevel(negChar)=charTrainLevel(negChar)-1
	  EndIf
	  If KeyDown(205) Or JoyXDir()=1 Or MouseDown(1)
	   PlaySound sMenuBrowse : keytim=10
	   charTrainLevel(negChar)=charTrainLevel(negChar)+1
	  EndIf
	 EndIf
	EndIf 
	;check limits
	If charTrainLevel(negChar)<1 Then charTrainLevel(negChar)=3
	If charTrainLevel(negChar)>3 Then charTrainLevel(negChar)=1 
	If charInjured(negChar)>0 Then charTrainCourse(negChar)=0
	If charTrainCourse(negChar)=0 Then charTrainLevel(negChar)=0  
	
	;MANAGE ANIMATION   	
	If oldCourse<>charTrainCourse(negChar) Or oldLevel<>charTrainLevel(negChar)
	 ;get initial speed
	 speeder#=1.5
	 If charTrainCourse(negChar)=0 Then speeder#=0.1
	 If charTrainCourse(negChar)=4 Then speeder#=1.0   
	 ;intensity variations
	 If charTrainLevel(negChar)=<1 Then speeder#=speeder#-(speeder#/4)
	 If charTrainLevel(negChar)=3 Then speeder#=speeder#+(speeder#/4)  
	 ;deliver animation
	 Animate p(1),1,speeder#,pSeq(1,charTrainCourse(negChar)),10
    EndIf   
    ;record changes
    oldCourse=charTrainCourse(negChar) 
	oldLevel=charTrainLevel(negChar)

	;SPEAKING
	If charTrainCourse(negChar)>0 Then pSpeaking(1)=1 Else pSpeaking(1)=0 
	FacialExpressions(1)
	
	;CAMERA
	Camera()
	
 UpdateWorld
 Next  
 RenderWorld 1

 ;DISPLAY
 ;options
 x=620 : y=120
 SetFont font(1)
 For count=0 To 6
  DrawOption(count,rX#(x),rY#(y),Upper$(textTrainCourse$(count)),"")
  If count=charTrainCourse(negChar) Then DrawProfile(negChar,rX#(x),rY#(y),-1)
  y=y+45
 Next
 DrawOption(7,rX#(x),rY#(y+10),"Intensity",textTrainLevel$(charTrainLevel(negChar)))
 DrawOption(8,rX#(400),rY#(560),"<<< SAVE & EXIT <<<","") 
 ;intensity preview
 If charTrainLevel(negChar)>0
  Color 100,0,0 : Rect rX#(x)-50,rY#(y+10)+15,100,5,1
  Color 200,50,50 : Rect rX#(x)-49,rY#(y+10)+16,98,3,1
  If charTrainLevel(negChar)=1 Then liner=75
  If charTrainLevel(negChar)=2 Then liner=50
  If charTrainLevel(negChar)=3 Then liner=25
  Color 0,100,0 : Rect rX#(x)-50,rY#(y+10)+15,liner,5,1
  Color 50,200,50 : Rect rX#(x)-49,rY#(y+10)+16,liner-2,3,1  
 EndIf
 ;diagnostics
 ;SetFont font(1)
 ;Outline("camX#: "+EntityX(cam),100,50,0,0,0,255,255,255)
 ;Outline("camY#: "+EntityY(cam),100,65,0,0,0,255,255,255)
 ;Outline("camZ#: "+EntityZ(cam),100,80,0,0,0,255,255,255)
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect 
 DrawImage gCursor,MouseX()+10,MouseY()+9
 ;mask shaky start
 If gotim=<0 Then Loader("Please Wait","Preparing To Train")

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
If go=-1 Then PlaySound sMenuBack Else PlaySound sMenuGo
ChannelVolume chTheme,1	
;free entities
FreeEntity world
FreeEntity cam
FreeEntity camPivot
FreeEntity light
FreeEntity lightPivot
FreeEntity dummy
FreeEntity p(1)
FreeEntity pShadow(1)
;proceed
screen=12 : screenAgenda=3
End Function

;----------------------------------------------------------------------
;////////////////////// 18. WORLD LEADERS /////////////////////////////
;----------------------------------------------------------------------
Function WorldLeaders()
;initiate list
GetRankings(1)
;frame ratings
timer=CreateTimer(60)
;MAIN LOOP
foc=2 : oldfoc=foc : page=1
go=0 : gotim=0 : keytim=10
While go=0

 Cls

 frames=WaitTimer(timer)
 For framer=1 To frames
	
	;counters
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PORTAL
	oldPage=page
    gotim=gotim+1
	If gotim>30 And keytim=0 
	 ;leave
	 If KeyDown(1) Then go=-1 
	 ;proceed
	 If KeyDown(28) Or JoyDown(1) Or MouseDown(1) 
	  If foc=1 Then go=-1
	 EndIf
	EndIf
	
	;CONFIGURE 
	If gotim>30 And keytim=0
	 ;highlight options
	 If KeyDown(203) Or JoyXDir()=-1 
	  If foc=2 Then foc=foc-1 : PlaySound sMenuBrowse : keytim=10
	 EndIf
	 If KeyDown(205) Or JoyXDir()=1 
	  If foc=1 Then foc=foc+1 : PlaySound sMenuBrowse : keytim=10
	 EndIf
	 ;browse pages
	 If foc=2
	  If KeyDown(28) Or JoyDown(1) Or MouseDown(1) 
	   PlaySound sMenuBrowse : keytim=10  
	   page=page+1
	   If page>8 Then page=1
	   GetRankings(page)
	  EndIf
	 EndIf 
	EndIf
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 TileImage gTile
 DrawImage gLogo(1),rX#(260),rY#(260)
 ;RANKINGS
 x=rX#(620) : y=130
 For count=1 To 10
  ;photo
  char=chartChar(count)
  If char>0 Then DrawImage charPhoto(char),x-150,rY#(y)-15
  ;position
  If count=1 Then SetFont font(2) Else SetFont font(1)
  If charSquad(char)=gamTeam And page=<6 Then r=255 : g=Rnd(130,220) : b=100 Else r=250 : g=250 : b=130
  Outline(count+".",x-126,rY#(y),0,0,0,r,g,b)
  ;name
  If count=1 Then SetFont font(2) Else SetFont font(1)
  If char>0 Then namer$=charName$(char) Else namer$="-"
  If charSquad(char)=gamTeam And page=<6 Then r=255 : g=Rnd(130,220) : b=100 Else r=250 : g=200 : b=70
  OutlineStraight(namer$,x-110,rY#(y),0,0,0,r,g,b)
  ;team
  If page=<6
   If count=1 Then SetFont font(1) Else SetFont font(0)
   If charSquad(char)=gamTeam Then r=255 : g=Rnd(130,220) : b=100 Else r=250 : g=130 : b=65
   If char>0 Then namer$=squadName$(charSquad(char)) Else namer$="-"
   Outline(namer$,x+65,rY#(y),0,0,0,r,g,b)
  EndIf
  ;value
  If count=1 Then SetFont font(2) Else SetFont font(1)
  If page=1 Then namer$=CharValue(char)+"%" : header$="Best Overall Players"
  If page=2 Then namer$=charPower(char)+"%" : header$="Most Powerful Players"
  If page=3 Then namer$=charAccuracy(char)+"%" : header$="Most Accurate Players"
  If page=4 Then namer$=charSkill(char)+"%" : header$="Most Skillful Players"
  If page=5 Then namer$=charSpeed(char)+"%" : header$="Fastest Players"
  If page=6 Then namer$=charStamina(char)+"%" : header$="Fittest Players"
  If page=7 Then namer$=charMatches(char)+" matches" : header$="Most Experienced Players"
  If page=8 Then namer$=charGoals(char)+" goals" : header$="Highest Scoring Players"
  If char=0 Then namer$=""
  If charSquad(char)=gamTeam And page=<6 Then r=255 : g=Rnd(130,220) : b=100 Else r=180 : g=250 : b=80
  Outline(namer$,x+130,rY#(y),0,0,0,r,g,b)
  y=y+38
 Next 
 ;header
 SetFont font(2)
 Outline(header$,rX#(620),rY#(60),0,0,0,135,235,135)
 DrawImage gDivider,rX#(620),rY#(95)
 ;options
 SetFont font(1)
 DrawOption(1,rX#(300),rY#(560),"<<< EXIT <<<","")
 DrawOption(2,rX#(500),rY#(560),">>> CATEGORY >>>","")
 ;cursor 
 If foc>0 And foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect 
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
FreeTimer timer
If go=1 Then PlaySound sMenuGo Else PlaySound sMenuBack
screen=17
End Function

;----------------------------------------------------------------------
;/////////////////////// 20. HALL OF FAME /////////////////////////////
;----------------------------------------------------------------------
Function HallOfFame()
;initiate list
If hiInduct>0 Then PlaySound sCrowd(9)
CareerRankings(1)
;frame ratings
timer=CreateTimer(60)
;MAIN LOOP
foc=2 : oldfoc=foc : page=1
go=0 : gotim=0 : keytim=10
While go=0

 Cls

 frames=WaitTimer(timer)
 For framer=1 To frames
	
	;counters
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PORTAL
	oldPage=page
    gotim=gotim+1
	If gotim>30 And keytim=0 
	 ;leave
	 If KeyDown(1) Then go=-1 
	 ;proceed
	 If KeyDown(28) Or JoyDown(1) Or MouseDown(1) 
	  If foc=1 Then go=-1
	 EndIf
	EndIf
	
	;CONFIGURE 
	If gotim>30 And keytim=0
	 ;highlight options
	 If KeyDown(203) Or JoyXDir()=-1 
	  If foc=2 Then foc=foc-1 : PlaySound sMenuBrowse : keytim=10
	 EndIf
	 If KeyDown(205) Or JoyXDir()=1 
	  If foc=1 Then foc=foc+1 : PlaySound sMenuBrowse : keytim=10
	 EndIf
	 ;browse pages
	 If foc=2
	  If KeyDown(28) Or JoyDown(1) Or MouseDown(1) 
	   PlaySound sMenuBrowse : keytim=10  
	   page=page+1
	   If page>5 Then page=1
	   CareerRankings(page)
	  EndIf
	 EndIf  
	 ;reset list
	 If KeyDown(29) And KeyDown(19)
	  PlaySound sTrash : keytim=20
	  For count=1 To 10
       hiChar(count)=Rnd(1,no_chars)
       hiPhoto(count)=charPhoto(hiChar(count))
       SaveImage(hiPhoto(count),"Data/Portraits/Legends/Photo"+Dig$(count,100)+".bmp")
       hiName$(count)=charName$(hiChar(count))
       hiConquest(count)=count*2
       hiMatches(count)=count
       hiWins(count)=count*2
       hiGoals(count)=count
       hiRoster(count)=count
      Next
     EndIf
	EndIf
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 TileImage gSea
 DrawImage gMap,rX#(400),rY#(300)
 TileImage gBlackout
 DrawImage gLogo(1),rX#(260),rY#(260)
 ;RANKINGS
 x=rX#(620) : y=130
 For count=1 To 10
  ;photo
  cyc=chartChar(count)
  If hiChar(cyc)>0 And hiPhoto(cyc)>0 Then DrawImage hiPhoto(cyc),x-150,rY#(y)-15
  ;position
  If count=1 Then SetFont font(2) Else SetFont font(1)
  If hiInduct>0 And cyc=hiInduct Then r=255 : g=Rnd(130,220) : b=100 Else r=250 : g=250 : b=130
  Outline(count+".",x-126,rY#(y),0,0,0,r,g,b)
  ;name
  If count=1 Then SetFont font(2) Else SetFont font(1)
  If hiChar(cyc)>0 Then namer$=hiName$(cyc) Else namer$="-"
  If hiInduct>0 And cyc=hiInduct Then r=255 : g=Rnd(130,220) : b=100 Else r=250 : g=200 : b=70
  OutlineStraight(namer$,x-110,rY#(y),0,0,0,r,g,b)
  ;value
  If count=1 Then SetFont font(2) Else SetFont font(1)
  If page=1 Then namer$=hiConquest(cyc)+"% of map" : header$="Most Successful Campaigns"
  If page=2 Then namer$=hiMatches(cyc)+" matches" : header$="Longest Campaigns"
  If page=3 Then namer$=hiWins(cyc)+"% wins" : header$="Most Consistent Campaigns"
  If page=4 Then namer$=hiGoals(cyc)+" goals" : header$="Highest Scoring Campaigns"
  If page=5 Then namer$=hiRoster(cyc)+" characters" : header$="Most Popular Campaigns"
  If hiChar(cyc)=0 Then namer$=""
  If hiInduct>0 And cyc=hiInduct Then r=255 : g=Rnd(130,220) : b=100 Else r=180 : g=250 : b=80
  Outline(namer$,x+110,rY#(y),0,0,0,r,g,b)
  y=y+38
 Next 
 ;header
 SetFont font(2)
 Outline(header$,rX#(620),rY#(60),0,0,0,135,235,135)
 DrawImage gDivider,rX#(620),rY#(95)
 ;options
 SetFont font(1)
 DrawOption(1,rX#(300),rY#(560),"<<< EXIT <<<","")
 DrawOption(2,rX#(500),rY#(560),">>> CATEGORY >>>","")
 ;cursor 
 If foc>0 And foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect 
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
FreeTimer timer
If go=1 Then PlaySound sMenuGo Else PlaySound sMenuBack
screen=19
If hiInduct>0 Then screen=5 : hiInduct=0
End Function

;////////////////////////////////////////////////////////////////
;---------------------- RELATED FUNCTIONS -----------------------
;////////////////////////////////////////////////////////////////

;MAP REQUEST
Function MapRequest(area)
 ;standard directions
 value=0
 If cUp(0)=1 Then value=mapRoute(area,1) ;north
 If cRight(0)=1 Then value=mapRoute(area,3) ;east
 If cDown(0)=1 Then value=mapRoute(area,5) ;south
 If cLeft(0)=1 Then value=mapRoute(area,7) ;west
 ;diagonals
 If cUp(0)=1 And cRight(0)=1 Then value=mapRoute(area,2) ;north east
 If cDown(0)=1 And cRight(0)=1 Then value=mapRoute(area,4) ;south east
 If cDown(0)=1 And cLeft(0)=1 Then value=mapRoute(area,6) ;south west
 If cUp(0)=1 And cLeft(0)=1 Then value=mapRoute(area,8) ;north west
 ;stay put if nothing else
 If value=0 Then value=area
 Return value
End Function

;CONNECTED AREAS?
Function Connected(cyc,v)
 linked=0
 For dir=1 To 8
  If v=mapRoute(cyc,dir) Then linked=1
 Next
 Return linked
End Function

;ALTERNATIVE ROUTE?
Function AlternativeRoute(cyc,v)
 route=0
 For dir=1 To 8
  If mapRoute(cyc,dir)>0 And mapRoute(cyc,dir)<>v And gamBlocked(mapRoute(cyc,dir))=0 Then route=1
 Next
 Return route
End Function

;COUNT TERRITORIES
Function CountTerritories() 
 value=0
 For count=1 To 20
  If gamConquest(count)>0 Then value=value+1
 Next
 Return value
End Function

;FIND MINORITY
Function FindMinority(t,task) ;-1=female, 0=white, 1=latino, 2=black
 value=0
 For v=1 To squadSize(t)
  char=squadRoster(t,v)
  If task=-1 And GetGender(char)=1 Then value=1
  If task=>0 And GetRace(char)=task Then value=1
 Next
 Return value
End Function

;LOAD MATCH PRESET
Function LoadMatch()
 ;team vs team
 If matchType=1 Then matchPlayers=5 : matchRules=3 : matchFouls=1
 ;teams in one goal
 If matchType=2 Then matchPlayers=2 : matchRules=3 : matchFouls=1
 ;individuals
 If matchType=3 Then matchPlayers=3 : matchRules=1 : matchFouls=1
 ;pass & shoot
 If matchType=4 Then matchPlayers=4 : matchRules=3 : matchFouls=1
 ;penalty shoot-out
 If matchType=5 Then matchPlayers=5 : matchRules=0 : matchFouls=1
 ;universal time
 matchTime=optLength
 If (matchType=2 And matchPlayers=<1) Or (matchType=3 And matchPlayers=<2)
  If matchTime>1 Then matchTime=matchTime-1
 EndIf 
 ;add handicaps
 matchHumans=1 : matchHandicap=0
 If optLevel=0 Then matchHandicap=1
 If optLevel=4 Then matchHandicap=2
End Function

;GENERATE ADVENTURE MATCH
Function GenerateMatch()
 ;venue
 randy=Rnd(0,7)
 If gamTarget=19 Then randy=Rnd(1,4)
 If randy=0 Then matchVenue=1
 If randy=>1 And randy=<4 Then matchVenue=mapVenue(gamTarget,randy)
 If randy=5 Then matchVenue=6
 If randy=6 Then matchVenue=7
 If randy=7 Then matchVenue=14
 gamVenue=matchVenue
 ;atmosphere
 matchAtmos=Rnd(1,5)
 gamAtmos=matchAtmos
 matchCrowd=1
 ;ball
 matchBall=Rnd(1,no_balls)
 randy=Rnd(0,2)
 If randy=0 And matchVenue=>5 And matchVenue=>7 Then matchBall=Rnd(12,13) 
 If randy=0 And matchVenue=11 Then matchBall=Rnd(14,15)
 randy=Rnd(0,10)
 If randy=0 And (gamTarget=1 Or gamTarget=2 Or gamTarget=6 Or gamTarget=20) Then matchBall=18
 If randy=1 And (gamTarget=9 Or gamTarget=19) Then matchBall=17
 While matchVenue=<7 And matchBall=>14 And matchBall=<17
  matchBall=Rnd(1,no_balls)
 Wend
 While matchBall=17 And (gamTarget=1 Or gamTarget=3 Or gamTarget=4 Or gamTarget=6 Or gamTarget=7 Or gamTarget=8 Or gamTarget=11)
  matchBall=Rnd(1,no_balls)
 Wend
 While matchBall=18 And gamTarget<>1 And gamTarget<>2 And gamTarget<>6 And gamTarget<>20
  matchBall=Rnd(1,no_balls)
 Wend
 gamBall=matchBall
 ;generate story
 GenerateStory()
 ;find match
 Repeat 
  viable=1
  matchPreset=Rnd(-5,17)
  If matchPreset=>-1 And matchPreset=<0 Then matchPreset=1
  If matchPreset=<-2 Then matchPreset=Rnd(1,3)                                                                                                                                                  
  If squadSize(gamTeam)=<1 Or squadSize(gamTarget)=<1
   If matchPreset<7 Or matchPreset>14 Then viable=0
  EndIf
  If squadSize(gamTeam)<3 Or squadSize(gamTarget)<3 Or matchVenue=<5
   If matchPreset=>15 And matchPreset=<17 Then viable=0
  EndIf
  If gamPromo=5 
   If matchPreset<>3 And matchPreset<>6 And matchPreset<>9 And matchPreset<>17 Then viable=0
  EndIf
  If gamPromo=7 Or (gamPromo=>20 And gamPromo=<25)
   If matchPreset=>7 And matchPreset=<12 Then viable=0
  EndIf
  If gamPromo=26
   If matchPreset=>13 And matchPreset=<14 Then viable=0
  EndIf
 Until viable=1
 If gamPromo=13 Or gamPromo=18 Or gamPromo=34 Then matchPreset=2
 If gamPromo=16 Then matchPreset=9
 If gamPromo=17 Then matchPreset=12
 If gamPromo=28 Or gamPromo=35 Or gamPromo=38 Then matchPreset=3
 If gamPromo=31 Then matchPreset=Rnd(1,3) 
 ;construct match
 matchType=1 : LoadMatch()
 If matchPreset=2 Then matchType=1 : matchPlayers=5 : matchRules=3 : matchFouls=2 ;standard match (strict)
 If matchPreset=3 Then matchType=1 : matchPlayers=5 : matchRules=3 : matchFouls=0 ;standard match (hardcore)
 If matchPreset=4 Then matchType=2 : matchPlayers=2 : matchRules=3 : matchFouls=1 ;2 on 2 match (normal)
 If matchPreset=5 Then matchType=2 : matchPlayers=2 : matchRules=3 : matchFouls=2 ;2 vs 2 match (strict)
 If matchPreset=6 Then matchType=2 : matchPlayers=2 : matchRules=3 : matchFouls=0 ;2 vs 2 match (hardcore)
 If matchPreset=7 Then matchType=3 : matchPlayers=2 : matchRules=1 : matchFouls=1 ;1 on 1 match (normal)
 If matchPreset=8 Then matchType=3 : matchPlayers=2 : matchRules=1 : matchFouls=2 ;1 vs 1 match (strict)
 If matchPreset=9 Then matchType=3 : matchPlayers=2 : matchRules=1 : matchFouls=0 ;1 vs 1 match (hardcore)
 If matchPreset=10 Then matchType=3 : matchPlayers=4 : matchRules=1 : matchFouls=1 ;4-way match (normal)
 If matchPreset=11 Then matchType=3 : matchPlayers=4 : matchRules=1 : matchFouls=2 ;4-way match (strict)
 If matchPreset=12 Then matchType=3 : matchPlayers=4 : matchRules=1 : matchFouls=0 ;4-way match (hardcore)
 If matchPreset=>13 And matchPreset=<14 Then matchType=5 : matchPlayers=5 : matchRules=0 : matchFouls=0 ;penalty shoot-out
 If matchPreset=15 Then matchType=1 : matchPlayers=3 : matchRules=3 : matchFouls=1 ;3-on-3 match (normal)
 If matchPreset=16 Then matchType=1 : matchPlayers=3 : matchRules=3 : matchFouls=2 ;3-on-3 match (strict)
 If matchPreset=17 Then matchType=1 : matchPlayers=3 : matchRules=3 : matchFouls=0 ;3-on-3 match (hardcore)
 ;link pitch rules to venue
 If matchVenue=>11 And matchVenue=<13
  If matchRules>2 Then matchRules=2
 EndIf
 ;less time for one-on-one
 If (matchType=2 And matchPlayers=<1) Or (matchType=3 And matchPlayers=<2)
  If matchTime>1 Then matchTime=matchTime-1
 EndIf 
 ;extra time for big match
 If gamPromo=13 And matchTime<5 Then matchTime=matchTime+1
End Function

;GENERATE STORYLINE
Function GenerateStory()
 ;territory status
 gamPromo=1
 If gamConquest(gamTarget)=1 Then gamPromo=2 ;won territory
 If gamConquest(gamTarget)=-1 Then gamPromo=3 ;lost territory
 If gamAreaVariable(gamTarget)=2
  If gamConquest(gamTarget)=1 Then gamPromo=36 ;close victory
  If gamConquest(gamTarget)=-1 Then gamPromo=37 ;close loss
 EndIf
 If gamConquest(gamTarget)=0 And gamMatches=>4 And gamWins=>gamMatches And gamStory(gamTarget,30)=0 Then gamPromo=30 ;winning streak
 ;novelty venue
 If matchVenue=1 And gamStory(gamTarget,19)=0 Then gamPromo=19 ;professional venue
 If matchVenue=14 And gamStory(gamTarget,4)=0 Then gamPromo=4 ;warehouse work
 If matchVenue=>8 And matchVenue=<9 And charEyes(gamHost)=<2 
  randy=Rnd(1,2)
  If randy=1 And gamStory(gamTarget,5)=0 Then gamPromo=5 ;gangbanging
  If randy=2 And gamStory(gamTarget,38)=0 Then gamPromo=38 ;drug trafficking
 EndIf
 ;prejudice
 randy=Rnd(0,1)
 If charInjured(gamChar)=1 Or (randy=0 And charHealth(gamChar)<50 And charTrainLevel(gamChar)=<2) Or (randy=0 And charHealth(gamChar)<25 And charTrainLevel(gamChar)=3)
  If gamStory(gamTarget,33)=0 Then gamPromo=33 ;weary player
 EndIf
 randy=Rnd(0,1)
 If randy=0 And FindMinority(gamTeam,-1)>0 And FindMinority(gamTarget,-1)=0 And gamStory(gamTarget,20)=0 Then gamPromo=20 ;victim of sexism
 If randy=1 And GetGender(gamHost)=1 And FindMinority(gamTeam,-1)=0 And gamStory(gamTarget,21)=0 Then gamPromo=21 ;accused of sexism
 randy=Rnd(0,5)
 If randy=0 And FindMinority(gamTeam,0)>0 And FindMinority(gamTarget,0)=0 And gamStory(gamTarget,22)=0 Then gamPromo=22 ;victim of anti-white racism
 If randy=1 And FindMinority(gamTeam,1)>0 And FindMinority(gamTarget,1)=0 And gamStory(gamTarget,23)=0 Then gamPromo=23 ;victim of anti-asian racism
 If randy=2 And FindMinority(gamTeam,2)>0 And FindMinority(gamTarget,2)=0 And gamStory(gamTarget,24)=0 Then gamPromo=24 ;victim of anti-black racism
 randy=Rnd(0,2)
 If GetRace(gamHost)=randy And FindMinority(gamTeam,GetRace(gamHost))=0 And gamStory(gamTarget,25)=0 Then gamPromo=25 ;accused of racism
 If charInjured(gamHost)>0 And gamStory(gamTarget,32)=0 Then gamPromo=32 ;injured host
 ;random possibilities
 randy=Rnd(0,12)
 If randy=0 And gamStory(gamTarget,8)=0 Then gamPromo=8 ;join us!
 If randy=1 And gamStory(gamTarget,18)=0 Then gamPromo=18 ;fund-raising event
 If randy=2 And optLength>1 And gamStory(gamTarget,26)=0 Then gamPromo=26 ;time limit
 If randy=3 And gamStory(gamTarget,27)=0 Then gamPromo=27 ;no crowd
 If randy=4 And squadSize(gamTeam)<optTeamLim And squadSize(gamTarget)>5 And gamStory(gamTarget,28)=0 Then gamPromo=28 ;beaten local
 If (randy=5 And gamMatches>10) Or (randy=6 And gamMatches>20)
  If gamConquest(gamTarget)<>0 And gamStory(gamTarget,31)=0 Then gamPromo=31 ;all or nothing
 EndIf
 ;confront ex-teammate
 For count=1 To squadSize(gamTarget)
  If charOldSquad(squadRoster(gamTarget,count))=gamTeam And gamStory(gamTarget,6)=0 
   gamHost=squadRoster(gamTarget,count)
   gamPromo=6 
  EndIf
 Next
 ;recruit return
 For count=1 To squadSize(gamTeam)
  If charOldSquad(squadRoster(gamTeam,count))=gamTarget And gamStory(gamTarget,7)=0 Then gamPromo=7 
 Next
 ;old friend
 If gamHost=charFriend(gamChar) Or gamChar=charFriend(gamHost)
  If gamStory(gamTarget,29)=0 Then gamPromo=29
 EndIf
 ;violent consequences
 If gamAreaVariable(gamLastTarget)=1 And gamTarget<>gamLastTarget And gamStory(gamTarget,34)=0 Then gamPromo=34 ;violent reputation
 If gamAreaVariable(gamTarget)=1 And gamStory(gamTarget,35)=0 Then gamPromo=35 ;scene of the crime
 ;ball type
 If matchBall=16 And gamStory(gamTarget,9)=0 Then gamPromo=9 ;flat ball
 If matchBall=17 And gamStory(gamTarget,10)=0 Then gamPromo=10 ;human head
 If matchBall=18 And gamStory(gamTarget,11)=0 Then gamPromo=11 ;american football
 ;kit conflict
 If charKitPreset(gamChar)=charKitPreset(gamHost) And gamStory(gamTarget,12)=0 Then gamPromo=12
 ;penultimate match
 If CountTerritories()=19 And gamConquest(gamTarget)=<0 And gamComplete=0 And gamStory(gamTarget,14)=0 Then gamPromo=14
 ;refused access
 If gamBlocked(gamTarget)>0 And AlternativeRoute(gamSource,gamTarget)>0 Then gamPromo=0
 ;guaranteed territory
 If gamStory(gamTarget,31)>0 Then gamPromo=-1
 ;leadership challenge
 randy=Rnd(0,30)
 If randy=<1 And squadSize(gamTeam)=>5 And gamMatches>10
  Repeat 
   gamHost=squadRoster(gamTeam,Rnd(1,squadSize(gamTeam)))
  Until gamHost<>gamChar 
  gamPromo=16+randy
 EndIf
 ;all star match
 If CountTerritories()=>20 And gamComplete=0
  squadName$(0)="All Stars"
  squadSize(0)=9
  For count=1 To squadSize(0)
   squadRoster(0,count)=0
  Next
  For slot=1 To squadSize(0)
   leader=0 : hi=0
   For char=1 To no_chars
    added=0
    For count=1 To squadSize(0)
     If squadRoster(0,count)=char Then added=1
    Next
    If added=0 And charSquad(char)<>gamTeam And CharValue(char)>hi Then leader=char : hi=CharValue(char)
   Next
   If slot=<5 Then squadRoster(0,6-slot)=leader Else squadRoster(0,slot)=leader
  Next
  matchVenue=1 : matchCrowd=2 : matchBall=3
  gamHost=squadRoster(0,5)
  gamPromo=13 : gamComplete=1
 EndIf
End Function

;ASSIGN CAREER TEAMS
Function AssignTeams()
 ;assign teams
 ResetSelections()
 teamSquad(1)=gamTeam
 teamSquad(2)=gamTarget
 If gamPromo=13 Then teamSquad(2)=0
 If matchType=2
  Repeat
   teamSquad(3)=Rnd(1,no_squads)
  Until squadSize(teamSquad(3))>0 And teamSquad(3)<>teamSquad(1) And teamSquad(3)<>teamSquad(2)
 EndIf
 ;assign individuals
 If matchType=3 And gamPromo<>16 And gamPromo<>17
  pChar(1)=gamChar
  pChar(2)=gamHost
  For count=3 To 6
   Repeat
    conflict=0
    pChar(count)=Rnd(1,no_chars)
    If count=<matchPlayers+1
     For v=1 To count-1
      If charSquad(pChar(count))=charSquad(pChar(v)) Then conflict=1
     Next
    EndIf
   Until conflict=0
  Next
 EndIf
 ;civil war variation
 If matchType=3 And gamPromo=>16 And gamPromo=<17
  pChar(1)=gamChar
  pChar(2)=gamHost
  For v=3 To squadSize(gamTeam)
   Repeat
    pChar(v)=squadRoster(gamTeam,Rnd(1,squadSize(gamTeam)))
    conflict=0
    For count=1 To v-1
     If pChar(v)=pChar(count) Then conflict=1
    Next
   Until conflict=0
  Next
 EndIf
End Function

;PREPARE MATCH
Function PrepareMatch()
 ;fill in missing keeper
 If matchType=2 And teamSquad(3)=0
  Repeat
   teamSquad(3)=Rnd(1,no_squads)
  Until squadSize(teamSquad(3))>0 And teamSquad(3)<>teamSquad(1) And teamSquad(3)<>teamSquad(2)
 EndIf
 ;honour squad size
 If matchType=1 Or matchType=2 Or matchType=5
  For team=1 To 2
   If matchPlayers>squadSize(teamSquad(team)) Then matchPlayers=squadSize(teamSquad(team))
  Next
 EndIf
 ;tactic sides
 teamSide(1)=1 : teamSide(2)=2
 If matchType=2 Or matchType=3 Then teamSide(2)=1
 ;preserve career health
 For char=1 To no_chars
  charOldKit(char)=charKitPreset(char)
  charOldHealth(char)=charHealth(char)
  charOldInjured(char)=charInjured(char)
  If game=0 Then charHealth(char)=100 : charInjured(char)=0
  ResetOldValues(char)
 Next
 ;prevent kit conflicts
 If matchType<>3 And matchType<>4
  If game=1 And gamPromo=13
   For v=1 To squadSize(teamSquad(2))
    If charKitPreset(squadRoster(teamSquad(2),v))=charKitPreset(gamChar)
     newKit=charKitPreset(squadRoster(teamSquad(2),v))+1
     If newKit>no_kits Then newKit=1
     charKitPreset(squadRoster(teamSquad(2),v))=newKit
    EndIf
   Next
  Else
   If charKitPreset(squadRoster(teamSquad(1),1))=charKitPreset(squadRoster(teamSquad(2),1))
    newKit=charKitPreset(squadRoster(teamSquad(1),1))+1
    If newKit>no_kits Then newKit=1
    For v=1 To squadSize(teamSquad(1))
     charKitPreset(squadRoster(teamSquad(1),v))=newKit
    Next
   EndIf
  EndIf
 EndIf
 ;optimize CPU rosters
 AutomatedSubs()
End Function

;ADVANCE DATE
Function AdvanceDate()
 ;increment time
 gamWeek=gamWeek+1
 If gamWeek>4 Then gamMonth=gamMonth+1 : gamWeek=1
 If gamMonth>12 Then gamYear=gamYear+1 : gamMonth=1
 gamOldVariable=gamVariable
 gamVariable=0
 gamAdvanced=1
 ;clock territory neglect
 For count=1 To 20
  gamNeglect(count)=gamNeglect(count)+1
 Next
 ;CHARACTER DEVELOPMENT
 For char=1 To no_chars
  ;simulate CPU exhaustion 
  If charSquad(char)<>gamTeam
   charHealth(char)=Rnd(-25,75)
   If charHealth(char)<0 Then charHealth(char)=0
   randy=Rnd(0,100)
   If randy=0 And charInjured(char)=0 Then charInjured(char)=Rnd(2,6)
  EndIf
  ;restore health
  charHealth(char)=charHealth(char)+Rnd(charStamina(char)/2,charStamina(char))
  If charSquad(char)=gamTeam And charTrainCourse(char)>0
   If charTrainLevel(char)=1 And charHealth(char)>75 Then charHealth(char)=75
   If charTrainLevel(char)=2 And charHealth(char)>50 Then charHealth(char)=50
   If charTrainLevel(char)=3 And charHealth(char)>25 Then charHealth(char)=25
  EndIf
  If charHealth(char)>100 Then charHealth(char)=100
  If charInjured(char)>0 Then charHealth(char)=0 : charTrainCourse(char)=0
  charInjured(char)=charInjured(char)-1
  If charInjured(char)<0 Then charInjured(char)=0
  ;fluctuate stats
  If charSquad(char)<>gamTeam
   randy=Rnd(0,3) : level=Rnd(1,6)
   If randy=0 Or charPlayed(char)=1 Then charPower(char)=charPower(char)+Rnd(-1,1);PursueValue(charPower(char),statLevel(level),1)
   randy=Rnd(0,3) : level=Rnd(1,6)
   If randy=0 Or charPlayed(char)=1 Then charAccuracy(char)=charAccuracy(char)+Rnd(-1,1);PursueValue(charAccuracy(char),statLevel(level),1)
   randy=Rnd(0,3) : level=Rnd(1,6)
   If randy=0 Or charPlayed(char)=1 Then charSkill(char)=charSkill(char)+Rnd(-1,1);PursueValue(charSkill(char),statLevel(level),1)
   randy=Rnd(0,3) : level=Rnd(1,6)
   If randy=0 Or charPlayed(char)=1 Then charSpeed(char)=charSpeed(char)+Rnd(-1,1);PursueValue(charSpeed(char),statLevel(level),1)
   randy=Rnd(0,3) : level=Rnd(1,6)
   If randy=0 Or charPlayed(char)=1 Then charStamina(char)=charStamina(char)+Rnd(-1,1);PursueValue(charStamina(char),statLevel(level),1)
  EndIf
  ;training effects
  If charSquad(char)<>gamTeam Then charTrainCourse(char)=0 : charTrainLevel(char)=0
  If charSquad(char)=gamTeam And charTrainCourse(char)>0 And charInjured(char)=0
   randy=Rnd(0,3-charTrainLevel(char))
   If randy=<0 ;dedicated training
    If charTrainCourse(char)=1 Then charPower(char)=charPower(char)+PursueValue(charPower(char),100,Rnd(1,charTrainLevel(char)))
    If charTrainCourse(char)=2 Then charAccuracy(char)=charAccuracy(char)+PursueValue(charAccuracy(char),100,Rnd(1,charTrainLevel(char)))
    If charTrainCourse(char)=3 Then charSkill(char)=charSkill(char)+PursueValue(charSkill(char),100,Rnd(1,charTrainLevel(char)))
    If charTrainCourse(char)=4 Then charSpeed(char)=charSpeed(char)+PursueValue(charSpeed(char),100,Rnd(1,charTrainLevel(char)))
    If charTrainCourse(char)=5 Then charStamina(char)=charStamina(char)+PursueValue(charStamina(char),100,Rnd(1,charTrainLevel(char)))
   EndIf
   If charTrainCourse(char)=6 ;universal training 
    For count=1 To charTrainLevel(char)
     randy=Rnd(1,10)
     If randy=1 Then charPower(char)=charPower(char)+PursueValue(charPower(char),100,1)
     If randy=2 Then charAccuracy(char)=charAccuracy(char)+PursueValue(charAccuracy(char),100,1)
     If randy=3 Then charSkill(char)=charSkill(char)+PursueValue(charSkill(char),100,1)
     If randy=4 Then charSpeed(char)=charSpeed(char)+PursueValue(charSpeed(char),100,1)
     If randy=5 Then charStamina(char)=charStamina(char)+PursueValue(charStamina(char),100,1)
    Next
   EndIf
  EndIf
  ;reset status
  charOldVariable(char)=charVariable(char)
  charVariable(char)=0
  charNegotiated(char)=0
 Next
End Function

;CALCULATE DATE FROM WEEK & MONTH
Function GetDate()
 value=0
 If gamWeek>0 And gamMonth>0
  value=((gamMonth-1)*4)+gamWeek
 EndIf
 Return value
End Function

;CALCULATE REAL DATE!
Function GetRealDate()
 ;week
 gamWeek=1
 weeker=Int(Left$(CurrentDate$(),2))
 If weeker=<7 Then gamWeek=1
 If weeker=>8 And weeker=<15 Then gamWeek=2
 If weeker=>16 And weeker=<23 Then gamWeek=3
 If weeker>23 Then gamWeek=4
 ;month
 gamMonth=1
 For count=1 To 12
  monther$=Mid$(CurrentDate$(),4,3)
  If monther$=Left$(textMonth$(count),3) Then gamMonth=count
 Next
 ;year
 gamYear=Int(Right$(CurrentDate$(),4))
End Function

;GET CHARACTER RANKINGS
Function GetRankings(category)
 ;reset checkers
 For count=1 To 10
  chartChar(count)=0
 Next
 For char=1 To no_chars
  charRanked(char)=0
 Next
 ;find top 10
 For finder=1 To 10
  hi=-1 : leader=0
  For char=1 To no_chars
   If charRanked(char)=0
    If category=1 And CharValue(char)>hi Then hi=CharValue(char) : leader=char
    If category=2 And charPower(char)>hi Then hi=charPower(char) : leader=char
    If category=3 And charAccuracy(char)>hi Then hi=charAccuracy(char) : leader=char
    If category=4 And charSkill(char)>hi Then hi=charSkill(char) : leader=char
    If category=5 And charSpeed(char)>hi Then hi=charSpeed(char) : leader=char
    If category=6 And charStamina(char)>hi Then hi=charStamina(char) : leader=char
    If category=7 And charMatches(char)>0 And charMatches(char)>hi Then hi=charMatches(char) : leader=char
    If category=8 And charGoals(char)>0 And charGoals(char)>hi Then hi=charGoals(char) : leader=char
   EndIf
  Next
  chartChar(finder)=leader : charRanked(leader)=finder
 Next
End Function

;GET CAREER RANKINGS
Function CareerRankings(category)
 ;reset checkers
 For count=1 To 10
  chartChar(count)=0
 Next
 For char=1 To 10
  charRanked(char)=0
 Next
 ;find top 10
 For finder=1 To 10
  hi=-1 : leader=0
  For cyc=1 To 10
   If hiChar(cyc)>0 And charRanked(cyc)=0
    If category=1 And hiConquest(cyc)>hi Then hi=hiConquest(cyc) : leader=cyc
    If category=2 And hiMatches(cyc)>hi Then hi=hiMatches(cyc) : leader=cyc
    If category=3 And hiWins(cyc)>hi Then hi=hiWins(cyc) : leader=cyc
    If category=4 And hiGoals(cyc)>hi Then hi=hiGoals(cyc) : leader=cyc
    If category=5 And hiRoster(cyc)>hi Then hi=hiRoster(cyc) : leader=cyc
   EndIf
  Next
  chartChar(finder)=leader : charRanked(leader)=finder
 Next
End Function

;END CAMPAIGN
Function EndCampaign()
 ;get working values
 hiChar(0)=gamChar
 hiName$(0)=charName$(gamChar)
 hiMatches(0)=gamMatches
 hiGoals(0)=gamGoals 
 ;calculate conquest %
 hiConquest(0)=0
 percy#=Float#(CountTerritories())/20
 percy#=percy#*100
 hiConquest(0)=Int(percy#)
 ;calculate win %
 hiWins(0)=0
 If gamMatches>0
  percy#=Float#(gamWins)/Float#(gamMatches)
  percy#=percy#*100
  hiWins(0)=Int(percy#)
 EndIf
 ;count signings
 hiRoster(0)=0
 For char=1 To no_chars
  If gamRecruit(char)>0 Then hiRoster(0)=hiRoster(0)+1
 Next
 ;find hall of fame slot
 hiInduct=0
 For cyc=1 To 10
  If hiChar(cyc)=0 Then hiInduct=cyc
 Next
 If hiInduct=0
  hi=999 : loser=0
  For cyc=1 To 10
   If hiWins(cyc)<hi Then hi=hiWins(cyc) : loser=cyc
  Next
  hiInduct=loser
 EndIf
 ;transfer details
 If hiInduct>0
  hiPhoto(hiInduct)=charPhoto(gamChar)
  SaveImage(hiPhoto(hiInduct),"Data/Portraits/Legends/Photo"+Dig$(hiInduct,100)+".bmp")
  hiChar(hiInduct)=hiChar(0)
  hiName$(hiInduct)=hiName$(0)
  hiConquest(hiInduct)=hiConquest(0)
  hiMatches(hiInduct)=hiMatches(0)
  hiWins(hiInduct)=hiWins(0)
  hiGoals(hiInduct)=hiGoals(0)
  hiRoster(hiInduct)=hiRoster(0) 
 EndIf
 ;empty slot
 gamChar=0
End Function