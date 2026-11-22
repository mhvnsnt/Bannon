;-------------------------------------------------------------------------
;////////////////////////////// GRASS ROOTS //////////////////////////////
;-------------------------------------------------------------------------
;~~~~~~~~~~~~~~~~~~~~~ Copyright © Mat Dickie 2006 ~~~~~~~~~~~~~~~~~~~~~~~
;~~~~~~~~~~ This program may not be re-released under any other ~~~~~~~~~~
;~~~~~~~ identity or sold commercially without express permission. ~~~~~~~
;~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

;FILE STRUCTURE
SeedRnd(MilliSecs())
AppTitle "Grass Roots"
Include "Values.bb"
Include "Texts.bb"
Include "Data.bb"
Include "Functions.bb"
Include "Credits.bb"
Include "Menus.bb"
Include "Career.bb"
Include "World.bb"
Include "Ball.bb"
Include "Players.bb"
Include "Editor.bb"
Include "AI.bb"
Include "Anims.bb"
Include "Particles.bb"
Include "Meetings.bb"
Include "Promos.bb"

;INITIATE ENGINE
LoadOptions()    
ChangeResolution(optMenuRes,0)
SetBuffer BackBuffer()
AutoMidHandle True
EnableDirectInput True
MoveMouse 500,500
SeedRnd(MilliSecs())

;LOADING PROCESS
;restore data
LoadProgress()
LoadWorld()
LoadChars()
;intro
Intro()
;initiation process
LoadImages()
LoadTextures()
Loader("Please Wait","Loading Statistics")
LoadPhotos()
;initial match
SeedRnd(MilliSecs())
matchType=1 : LoadMatch()
matchVenue=Rnd(1,no_venues)
matchAtmos=Rnd(1,5)
matchBall=Rnd(1,no_balls)
;fiddles

;SCREEN MANAGEMENT
SeedRnd(MilliSecs())
screen=1
Repeat
 ;load screen
 LoadScreen(screen)
 ;get-out clause
 If KeyDown(56) And KeyDown(45) Then End
Until screen=0
End 

;SCREEN ACCESS
Function LoadScreen(request)
 ;main menus
 If request=1 Then MainMenu()
 If request=2 Then Options()
 If request=3 Then DisplayOptions()
 If request=4 Then RedefineControls()
 If request=5 Then Credits()
 If request=6 Then Outro() 
 ;game menus
 If request=10 Then MatchSetup()
 If request=11 Then SelectTeam()
 If request=12 Then SelectPlayer()
 If request=13 Then PitchSetup()
 If request=14 Then EditTactics()
 If request=15 Then PrepareTeams()
 If request=16 Then Navigation()
 If request=17 Then AdventureMenu()
 If request=18 Then WorldLeaders()
 If request=19 Then CampaignMenu()
 If request=20 Then HallOfFame()
 If request=21 Then SelectArea()
 ;3D scenes
 If request=50 Then PlayMatch()
 If request=51 Then EditCharacter()
 If request=52 Then Meeting()
 If request=53 Then Confrontation()
 If request=54 Then Training()
End Function

;--------------------------------------------------------------------------
;////////////////////////// 50. PLAY MATCH ////////////////////////////////
;--------------------------------------------------------------------------
Function PlayMatch()
;adjust resolution
If matchSubstitute=0
 ChangeResolution(optGameRes,1)
EndIf
;load location
Loader("Please Wait","Loading Venue")
LoadLocation()
;load atmosphere
Loader("Please Wait","Loading Atmosphere")
LoadAtmos()
;prepare team structure
If matchSubstitute=0
 no_teams=2 : teamSide(1)=1 : teamSide(2)=2
 If matchType=2 Then no_teams=3 : teamSide(1)=1 : teamSide(2)=1 : teamSide(3)=2
 If matchType=3
  no_teams=matchPlayers+1
  For team=1 To no_teams
   If team=no_teams Then teamSide(team)=2 Else teamSide(team)=1
  Next
 EndIf 
EndIf
;set team data
For team=1 To no_teams
 If matchSubstitute=0
  If teamSide(team)=1 Then teamRival(team)=2 Else teamRival(team)=1 
  teamScore(team)=0
 EndIf
 teamCount(team)=0
 teamKeeper(team)=0
 If matchSubstitute=0 Then teamPlayer(team)=0
 teamControlTim(team)=0
 teamNearest(team)=0
Next
UpdateFormations(0)
;difficulty setting
If matchSubstitute=0
 For team=1 To no_teams
  teamKeepLevel(team)=optLevel
  If matchHandicap=0 And matchHumans=1 And team=1 
   If optLevel=<1 Then teamKeepLevel(team)=teamKeepLevel(team)+1
   If optLevel=>3 Then teamKeepLevel(team)=teamKeepLevel(team)-1
  EndIf
  If matchHandicap=1 Or (matchHumans=1 And matchHandicap=0 And optLevel=0) 
   If team=1 Then teamKeepLevel(team)=teamKeepLevel(team)+1
   If team<>1 Then teamKeepLevel(team)=teamKeepLevel(team)-1
  EndIf
  If matchHandicap=2 Or (matchHumans=1 And matchHandicap=0 And optLevel=4) 
   If team=1 Then teamKeepLevel(team)=teamKeepLevel(team)-1
   If team<>1 Then teamKeepLevel(team)=teamKeepLevel(team)+1
  EndIf
  If teamKeepLevel(team)<1 Then teamKeepLevel(team)=1
  If teamKeepLevel(team)>3 Then teamKeepLevel(team)=3 
 Next
EndIf
;prepare player structure
If matchSubstitute=0
 If matchType=1 Or matchType=5 
  no_plays=matchPlayers*2
  For cyc=1 To no_plays
   If cyc=<matchPlayers Then pTeam(cyc)=1 Else pTeam(cyc)=2
  Next
 EndIf
 If matchType=2 
  no_plays=(matchPlayers*2)+1
  For cyc=1 To no_plays
   If cyc=<matchPlayers Then pTeam(cyc)=1 Else pTeam(cyc)=2
   If cyc=no_plays Then pTeam(cyc)=3
  Next
 EndIf
 If matchType=3 
  no_plays=matchPlayers+1
  For cyc=1 To no_plays
   pTeam(cyc)=cyc
  Next
 EndIf 
 If matchType=4
  no_plays=matchPlayers+1
  For cyc=1 To no_plays
   If cyc=no_plays Then pTeam(cyc)=2 Else pTeam(cyc)=1
  Next
 EndIf
EndIf
;prepare for penalties
penSlot=0 : penLimit=10 : penTaken=1
If matchType=1 Or matchType=5 Then offset=2 Else offset=1
If offset>matchPlayers Then offset=matchPlayers
rotor=offset : slot=1
For count=1 To 5
 penTaker(slot)=rotor
 rotor=rotor+1
 If rotor>matchPlayers Then rotor=1;offset
 slot=slot+2
Next
rotor=matchPlayers+offset : slot=2
For count=1 To 5
 penTaker(slot)=rotor
 rotor=rotor+1
 If rotor>matchPlayers*2 Then rotor=matchPlayers+1;offset
 slot=slot+2
Next 
;load players
LoadPlayers()
;establish basic control
If matchSubstitute=0
 If matchHumans=1 Then teamPlayer(1)=FormationLeader(1) : pControl(teamPlayer(1))=3
 If matchHumans=2
  teamPlayer(1)=FormationLeader(1) : pControl(teamPlayer(1))=1
  teamPlayer(2)=FormationLeader(2) : pControl(teamPlayer(2))=2
 EndIf
EndIf
;ensure career control
For cyc=1 To no_plays
 If matchSubstitute=1 And pChar(cyc)=teamControlChar(pTeam(cyc))
  pControl(teamPlayer(pTeam(cyc)))=0
  teamPlayer(pTeam(cyc))=cyc
  If matchHumans=1 Then pControl(cyc)=3
  If matchHumans=2 Then pControl(cyc)=pTeam(cyc)
 EndIf
 If game=1 And optTeamControl=1 And pChar(cyc)=gamChar And matchSubstitute=0
  If pTeam(cyc)<>1 Then pControl(teamPlayer(1))=0 : teamPlayer(1)=0
  pControl(teamPlayer(pTeam(cyc)))=0
  teamPlayer(pTeam(cyc))=cyc : pControl(cyc)=3
 EndIf
 If pControl(cyc)>0 Then teamPlayer(pTeam(cyc))=cyc
Next
;load ball
LoadBall()
;load effects
If optFX>0
 Loader("Please Wait","Loading Effects")
 LoadParticles()
EndIf
;reset match state
If matchSubstitute=0
 matchClock=0 : matchSecs=0 : matchMins=matchTime
 matchHalf=1 : matchKickOff=Rnd(1,2)
 matchScorer=0 : matchScoreTim=0
 matchWinner=0 : matchState=0 : matchEndTim=0
 If game=1 Then matchVisitor=1 Else matchVisitor=2
 If game=1 And matchType<>4 Then gamAreaVariable(gamTarget)=0
EndIf
;prepare kick-off's
If matchSubstitute=0
 If matchType=1
  ballTeam=matchKickOff
  ballSpot=FormationLeader(ballTeam)
  ;ballHeld=ballSpot
  ;PositionEntity ball,pX#(ballHeld),pY#(ballHeld),pZ#(ballHeld)
  ballSpotX#=wGoalX# : ballSpotZ#=wGoalZ#
  matchState=-1
 EndIf
 If matchType=>2 And matchType=<4
  ballTeam=no_teams : ballReturn=0
  matchState=2 ;: ballHeld=no_plays
  ;PositionEntity ball,pX#(ballHeld),pY#(ballHeld),pZ#(ballHeld)
 EndIf
EndIf
;initiate crowd
If ChannelPlaying(chTheme) Then StopChannel chTheme
If ChannelPlaying(chCrowd) Then StopChannel chCrowd
LoopSound sCrowd(1)
chCrowd=EmitSound(sCrowd(1),cam)
If matchSubstitute=0
 crowdVol#=0.2 : crowdVolTarget#=crowdVol#
 If matchCrowd=0 Then crowdVol#=0.0 : crowdVolTarget#=0.0
 crowdPitch#=44010 : crowdPitchTarget#=crowdPitch# 
EndIf
ChannelVolume chCrowd,crowdVol#
;add atmosphere
If ChannelPlaying(chAtmos) Then StopChannel chAtmos
LoopSound sAtmos
chAtmos=EmitSound(sAtmos,cam)
ChannelVolume chAtmos,chAtmosVol#
;enable collisions
SetCollisions()
;frame rating
matchPause=0 : matchSubstitute=0
Loader("Please Wait","Finalizing World")
timer=CreateTimer(frameRate(optSpeed))
SeedRnd(MilliSecs())
;MAIN LOOP
go=0 : gotim=-30 : keytim=20
While go=0

 Cls
 screenCall=0

 frames=WaitTimer(timer)
 For framer=1 To frames
	
   ;COUNTERS
   keytim=keytim-1
   If keytim<1 Then keytim=0
   speedTim=speedTim-1
   If speedTim<1 Then speedTim=0
	
   ;PORTAL
   gotim=gotim+1
   If gotim>40 And keytim=0
    ;leave finished game
    If matchState=99
	 If KeyDown(1) Or KeyDown(28) Or MouseDown(1) Then go=-1
	 If matchEndTim>250 And JoyDown(1) Then go=1
	EndIf
	;alter current game
	If KeyDown(1) And matchState<>99 Then screenCall=1 : PlaySound sMenuBack : keytim=20
   EndIf

   ;ppppppppppppppppppppppp PAUSE LOOP pppppppppppppppppppppppppppppppp
   ;pause toggle
   If KeyDown(25) And gotim>20 And keytim=0
    PlaySound sMenuBack : keytim=30
    If matchPause=1 Then matchPause=0 Else matchPause=1
   EndIf
   ;pause loop
   If matchPause=0

    ;FIDDLES
    If gotim>40 And keytim=0
     ;adjust game speed
     For count=59 To 62
      If KeyDown(count)
       PlaySound sMenuBrowse : keytim=20
       optSpeed=count-58 : speedTim=200
       FreeTimer timer
       timer=CreateTimer(frameRate(optSpeed)) 
      EndIf
     Next
    EndIf
    
    ;PLAYER CYCLE
    ;reset nearest players
    For team=1 To no_teams
     If teamCount(team)>1 Then teamNearest(team)=0
     teamNearLog#(team)=9999
    Next
    If ballPossess>0 Then teamNearest(pTeam(ballPossess))=ballPossess
    If ballSpot>0 Then teamNearest(pTeam(ballSpot))=ballSpot
    ;find nearest players
    For v=1 To no_plays 
     distance#=GetDistance#(pX#(v),pZ#(v),ballX#,ballZ#)
     excused=0
     If v=teamKeeper(pTeam(v)) And ballLastPossess<>v Then excused=1
     If excused=0 And distance#<teamNearLog#(pTeam(v)) Then teamNearest(pTeam(v))=v : teamNearLog#(pTeam(v))=distance#
    Next
    ;pass control to nearest
    For team=1 To no_teams
     teamControlTim(team)=teamControlTim(team)-1
     If teamControlTim(team)<1 Then teamControlTim(team)=0
     If matchState<>0 And team<>ballTeam And teamPlayer(team)<>teamKeeper(team) Then teamControlTim(team)=1
     If matchType=5 And teamNearest(team)=teamKeeper(team) And teamNearest(team)<>penTaker(penSlot) And teamPlayer(team)<>teamKeeper(team) Then teamControlTim(team)=1
     If optTeamControl=0 And teamPlayer(team)>0 And teamNearest(team)<>teamPlayer(team) And teamControlTim(team)=0 And matchState<>99
      If matchState=>0 Or matchHalf=>2 Or team=ballTeam Then PassControl(teamPlayer(team),teamNearest(team))
     EndIf
    Next
    ;manual switch
    If optTeamControl=1 And teamPlayer(1)>0 And teamCount(1)>0 
     If KeyDown(15) And keytim=0
      newbie=teamPlayer(1)
      Repeat 
       newbie=newbie+1
       If newbie>no_plays Then newbie=1
      Until pTeam(newbie)=1
      If newbie<>teamPlayer(1) 
       PlaySound sMenuSelect : keytim=20
       PassControl(teamPlayer(1),newbie)
      EndIf
     EndIf
    EndIf
    ;monitor ball possession
    ballChangePossess=0
    If ballPossess>0 And pTeam(ballPossess)<>pTeam(ballLastPossess) Then ballChangePossess=1
    If ballPossess>0 Then ballLastPossess=ballPossess
    ballOldPossess=ballPossess
    ballPossess=0
    ;get new input
    PlayerCycle()
    ;store old positions
    PreserveOldPositions()
    ;update display
    DisplayPlayers()

    ;BALL PHYSICS
    If gotim=>0 Then BallPhysics()

    ;MATCH ANALYSIS
    ;monitor match
    MatchAnalysis()
    ;record old ball positions
    ballOldX#=ballX#
    ballOldY#=ballY#
    ballOldZ#=ballZ#

    ;PARTICLE EFFECTS
    If optFX>0
     ParticleCycle()  
    EndIf
 
    ;ATMOSPHERICS
    ;water flow
    If FindChild(world,"Water")>0
     wWaterFlow#=wWaterFlow#-0.0003
     PositionTexture tWater,wWaterFlow#,0
    EndIf 
    ;crowd effects
    If gotim=>0 Then ManageCrowd()

   ;ppppppppppppppppppppp END OF PAUSE LOOP pppppppppppppppppppppppp
   EndIf
 
   ;CAMERA
   ;trigger manual
   If KeyDown(21) And CamConflict(21)=0 Then camType=0 : camTim=200 : camOverride=0
   If KeyDown(23) And CamConflict(23)=0 Then camType=0 : camTim=200 : camOverride=0
   For count=35 To 38
    If KeyDown(count) And CamConflict(count)=0 Then camType=0 : camTim=200
   Next
   ;manage operation
   If matchPause=0 Or camType=0
    Camera()
   EndIf
	
 If matchPause=0
  UpdateWorld
 EndIf

 ;override animation
 For cyc=1 To no_plays
  If pAnim(cyc)=<2 And matchState=0 And cyc<>ballPossess And cyc<>ballOldPossess
   PointHead(cyc,ball)
  EndIf
 Next
 
 Next
 RenderWorld 1
 
 ;DISPLAY
 ;reset expressions
 For cyc=1 To no_plays
  ResetExpressions(cyc)
 Next
 ;match status
 If camTim=0
  DrawImage gLogo(3),rX#(55),rY#(550)
  SetFont font(5)
  If matchPause=0
   If matchType<>5 Or matchState=1 Or matchState=99
    If matchState=-1 Or (matchState=2 And matchMins=matchTime)
     If matchHalf=1 Then OutlineStraight("KICK OFF",rX#(105),rY#(550),0,0,0,250,250,100)
     If matchHalf=2 Then OutlineStraight("HALF TIME",rX#(105),rY#(550),0,0,0,250,250,100)
     If matchHalf=>3 Then OutlineStraight("EXTRA TIME",rX#(105),rY#(550),0,0,0,250,250,100)
    EndIf
    If matchState=1 Then OutlineStraight("GOAL!!!",rX#(105),rY#(550),0,0,0,255,Rnd(150,220),55)
    If matchState=2 And matchMins<>matchTime Then OutlineStraight("GOAL KICK",rX#(105),rY#(550),0,0,0,50,100,200)
    If matchState=3 Then OutlineStraight("CORNER KICK",rX#(105),rY#(550),0,0,0,200,50,200)
    If matchState=4 Then OutlineStraight("THROW IN",rX#(105),rY#(550),0,0,0,100,200,50) 
    If matchState=5 Then OutlineStraight("FREE KICK",rX#(105),rY#(550),0,0,0,200,100,50)
    If matchState=6 Then OutlineStraight("PENALTY!",rX#(105),rY#(550),0,0,0,200,0,0) 
    If matchState=99 
     namer$=Upper$(squadName$(teamSquad(matchWinner)))+" WINS!!!"
     If squadName$(teamSquad(matchWinner))="Grass Roots" Then namer$="GRASS ROOTS WIN!!!"
     If squadName$(teamSquad(matchWinner))="All Stars" Then namer$="ALL STARS WIN!!!"
     If matchType=3 Or matchType=4 Then namer$=Upper$(charName$(pChar(matchWinner)))+" WINS!!!"
     OutlineStraight(namer$,rX#(105),rY#(550),0,0,0,255,Rnd(150,220),55)
    EndIf
   EndIf
   If matchType=5 And matchState<>99
    If matchState=6 And matchPenTim>0 Then OutlineStraight("PENALTY SHOOT-OUT!",rX#(105),rY#(550),0,0,0,200,0,0)
    If penTaken=1 And matchScorer=0 And matchScoreTim>0 Then OutlineStraight("MISS!!!",rX#(105),rY#(550),0,0,0,200,50,200)
   EndIf
  EndIf
  If matchPause=1 Then OutlineStraight("PAUSED",rX#(105),rY#(550),0,0,0,200,0,0)
 EndIf
 ;penalty shoot-out
 If matchType=5 And matchState<>1 And matchState<>99 And matchPenTim=0 And matchScoreTim=0 And camTim=0 And matchPause=0
  x#=135 : y#=515
  For cyc=1 To penLimit
   DrawImage charPhoto(pChar(penTaker(cyc))),rX#(x#),rY#(y#)
   If cyc<penSlot And penResult(cyc)=1 Then DrawImage gHit,rX#(x#),rY#(y#)+15
   If cyc<penSlot And penResult(cyc)=-1 Then DrawImage gMiss,rX#(x#),rY#(y#)+15
   If cyc=penSlot Then DrawImage gBall,rX#(x#),rY#(y#)+15
   y#=y#+40
   If y#>560 Then y#=515 : x#=x#+55 
  Next
 EndIf
 ;camera angle
 If camTim>0 
  DrawImage gCamera,rX#(55),rY#(550)
  SetFont font(5)
  OutlineStraight(textCamera$(camType),rX#(105),rY#(550),0,0,150,195,195,230)
 EndIf
 ;clock
 If matchState<>99 And matchType<>5
  SetFont font(2)
  Outline(matchMins+" : "+Dig$(matchSecs,10),rX#(400),rY#(560),0,0,0,255,255,255)
  SetFont font(1)
  If matchHalf=<1 Then Outline("(1st Half)",rX#(400),rY#(580),0,0,0,200,200,200)
  If matchHalf=2 Then Outline("(2nd Half)",rX#(400),rY#(580),0,0,0,200,200,200)
  If matchHalf=>3 Then Outline("(Extra Time)",rX#(400),rY#(580),0,0,0,200,200,200)
 EndIf
 ;radar
 If camView=1 Then x#=rX#(705) : y#=rY#(535)
 If camView=2 Then x#=rX#(730) : y#=rY#(510)
 DrawImage gRadar(camView),x#,y#
 If camView=1 Then blipX#=x#-75 : blipY#=y#+50
 If camView=2 Then blipX#=y#+75 : blipY#=x#-50
 If ballX#=>wPitchX1# Then diffX#=PercentOf#(150,GetPercent#(GetDiff#(wPitchX1#,ballX#),wPitchLength#))
 If ballX#<wPitchX1# Then diffX#=-PercentOf#(150,GetPercent#(GetDiff#(wPitchX1#,ballX#),wPitchLength#))
 If ballZ#=>wPitchZ1# Then diffY#=-PercentOf#(100,GetPercent#(GetDiff#(wPitchZ1#,ballZ#),wPitchWidth#))
 If ballZ#<wPitchZ1# Then diffY#=PercentOf#(100,GetPercent#(GetDiff#(wPitchZ1#,ballZ#),wPitchWidth#)) 
 If camView=1 Then DrawImage gBlip(0),blipX#+diffX#,blipY#+diffY#
 If camView=2 Then DrawImage gBlip(0),(blipY#+diffY#)+100,blipX#-diffX#
 For v=1 To no_plays
  If camView=1 Then blipX#=x#-75 : blipY#=y#+50
  If camView=2 Then blipX#=y#+75 : blipY#=x#-50
  If pX#(v)=>wPitchX1# Then diffX#=PercentOf#(150,GetPercent#(GetDiff#(wPitchX1#,pX#(v)),wPitchLength#))
  If pX#(v)<wPitchX1# Then diffX#=-PercentOf#(150,GetPercent#(GetDiff#(wPitchX1#,pX#(v)),wPitchLength#))
  If pZ#(v)=>wPitchZ1# Then diffY#=-PercentOf#(100,GetPercent#(GetDiff#(wPitchZ1#,pZ#(v)),wPitchWidth#))
  If pZ#(v)<wPitchZ1# Then diffY#=PercentOf#(100,GetPercent#(GetDiff#(wPitchZ1#,pZ#(v)),wPitchWidth#))
  If teamPlayer(pTeam(v))=v
   If camView=1 And pTeam(v)=1 Then DrawImage gBlip(7),blipX#+diffX#,blipY#+diffY#
   If camView=1 And pTeam(v)=2 Then DrawImage gBlip(8),blipX#+diffX#,blipY#+diffY#
   If camView=2 And pTeam(v)=1 Then DrawImage gBlip(7),(blipY#+diffY#)+100,blipX#-diffX#
   If camView=2 And pTeam(v)=2 Then DrawImage gBlip(8),(blipY#+diffY#)+100,blipX#-diffX#
  EndIf
  If camView=1 Then DrawImage gBlip(pTeam(v)),blipX#+diffX#,blipY#+diffY#
  If camView=2 Then DrawImage gBlip(pTeam(v)),(blipY#+diffY#)+100,blipX#-diffX#
 Next
 ;scores
 no_slots=no_teams
 If matchType=>2 And matchType=<3 Then no_slots=no_teams-1
 If matchType=4 Then no_slots=no_plays-1 
 If no_slots=1 Then x#=400 : y#=80 : spacer#=0
 If no_slots=2 Then x#=250 : y#=80 : spacer#=300
 If no_slots=3 Then x#=200 : y#=80 : spacer#=200
 If no_slots=4 Then x#=130 : y#=80 : spacer#=180
 If no_slots=5 Then x#=100 : y#=80 : spacer#=150 
 For team=1 To no_slots
  If matchType<>3 And matchType<>4
   photoX#=(rX#(x#)+10)-((teamCount(team)*20)/2)
   For v=1 To teamCount(team)
    DrawImage charPhoto(pChar(teamChar(team,v))),photoX#,rY#(y#)-50
    photoX#=photoX#+20
   Next
  EndIf
  If matchType=3 Or matchType=4 Then DrawImage charPhoto(pChar(team)),rX#(x#),rY#(y#)-50
  SetFont font(3)
  r=255 : g=255 : b=255
  If matchState=1 
   If matchType<>4 And team=pTeam(matchScorer) Then SetFont font(4) : r=255 : g=Rnd(150,220) : b=55
   If matchType=4 And team=matchScorer Then SetFont font(4) : r=255 : g=Rnd(150,220) : b=55
  EndIf
  If matchType=4 Then scorer=pScore(team) Else scorer=teamScore(team)
  Outline(scorer,rX#(x#),rY#(y#),0,0,0,r,g,b)
  SetFont font(1)
  r=teamR(team) : g=teamG(team) : b=teamB(team)
  If matchType=4 Then r=teamR(1) : g=teamG(1) : b=teamB(1)
  namer$=squadName$(teamSquad(team))
  If matchType=3 Or matchType=4 Then namer$=charName$(pChar(team))
  Outline(namer$,rX#(x#),rY#(y#)-20,0,0,0,r,g,b)
  x#=x#+spacer#
 Next
 ;speed icon
 If speedTim>0
  x=rX#(36) : y=rY#(500)
  For count=1 To optSpeed
   DrawImage gSpeeder,x,y
   x=x+14
  Next
 EndIf
 ;diagnostics
 ;If KeyDown(56)
  ;SetFont font(1)
  ;Outline("pX#: "+pX#(teamPlayer(1)),100,50,0,0,0,255,255,255)
  ;Outline("pY#: "+pY#(teamPlayer(1)),100,65,0,0,0,255,255,255)
  ;Outline("pZ#: "+pZ#(teamPlayer(1)),100,80,0,0,0,255,255,255)
  ;Outline("pA#: "+pA#(teamPlayer(1)),100,120,0,0,0,255,255,255)
  ;Outline("pNowhere: "+pNowhere(teamPlayer(1)),100,150,0,0,0,255,255,255) 
  ;Outline("matchState: "+matchState,100,200,0,0,0,255,255,255) 
  ;Outline("ballSpot: "+ballSpot+" ("+teamPlayer(1)+")",100,220,0,0,0,255,255,255) 
  ;OutlineStraight("Keeper(1): "+pNowhere(teamKeeper(1))+" | "+pAgenda(teamKeeper(1))+" | "+pRelocate(teamKeeper(1))+" | TX:"+pTX#(teamKeeper(1))+" | TZ:"+pTZ#(teamKeeper(1))+" | SX:"+pSubX#(teamKeeper(1))+" | SZ:"+pSubZ#(teamKeeper(1)),100,300,0,0,0,255,255,255)  
  ;OutlineStraight("Keeper(2): "+pNowhere(teamKeeper(2))+" | "+pAgenda(teamKeeper(2))+" | "+pRelocate(teamKeeper(2))+" | TX:"+pTX#(teamKeeper(2))+" | TZ:"+pTZ#(teamKeeper(2))+" | SX:"+pSubX#(teamKeeper(2))+" | SZ:"+pSubZ#(teamKeeper(2)),100,315,0,0,0,255,255,255)  
  ;Outline("ballY#: "+ballY#,700,50,0,0,0,255,255,255)
  ;Outline("ballGround#: "+ballGround#,700,70,0,0,0,255,255,255)
  ;Outline("ballGravity#: "+ballGravity#,700,90,0,0,0,255,255,255)
  ;Outline("ballSpeed#: "+ballSpeed#,700,110,0,0,0,255,255,255)
  ;Outline("ballA#: "+ballA#,700,130,0,0,0,255,255,255)
  ;Outline("ballLost: "+ballLost,700,160,0,0,0,255,255,255)
  ;Outline("ballSpotTim: "+ballSpotTim,700,190,0,0,0,255,255,255)
  ;Outline("ballReturn: "+ballReturn,700,220,0,0,0,255,255,255)
  ;Outline("ballChangePossess: "+ballChangePossess,700,235,0,0,0,255,255,255)
  ;Outline("penTaken: "+penTaken,rX#(700),rY#(250),0,0,0,200,200,200)
  ;Outline("penTim: "+ballPenTim,rX#(700),rY#(270),0,0,0,200,200,200)
  ;Outline("frameRate: "+optSpeed+" ("+frameRate(optSpeed)+")",rX#(700),rY#(300),0,0,0,200,200,200)
  ;Outline("AreaVariable: "+gamAreaVariable(gamTarget),700,450,0,0,0,255,255,255)
  ;;health diagnostics
  ;SetFont font(0)
  ;y=350
  ;For count=1 To no_plays
   ;Outline(charName$(pChar(count))+" = "+pHealth(count)+"% | pSpeed:"+pSpeed#(count),rX#(100),y,0,0,0,0,255,0)
  ; y=y+15
  ;Next
 ;EndIf
 ;mask shaky start
 If gotim=<0 Then Loader("Please Wait","Finalizing World")

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

 ;DETOUR TO TACTICS
 If screenCall=1
  ;preserve control
  For team=1 To 2
   teamControlChar(team)=0
   If teamPlayer(team)>0 Then teamControlChar(team)=pChar(teamPlayer(team))
  Next
  ;translate player status
  TranslateStatus()
  ;call up screen
  screenSource=2 : screen=15
  FreeTimer timer 
  Repeat
   If screen<>50 Then LoadScreen(screen)
  Until screen=50
  timer=CreateTimer(frameRate(optSpeed))
  keytim=20
 EndIf

Wend
;restore sound
Loader("Please Wait","Restoring Sound")
FreeEntity camListener
If matchSubstitute=0
 StopChannel chCrowd
 If ChannelPlaying(chAtmos) Then StopChannel chAtmos
 If sAtmos>0 Then FreeSound sAtmos
 LoopSound sTheme
 chTheme=PlaySound(sTheme)
EndIf
;remove atmospherics
Loader("Please Wait","Cleaning Arena")
FreeTimer timer
FreeEntity world
FreeEntity cam
FreeEntity camPivot
FreeEntity light
FreeEntity lightPivot
FreeEntity dummy
;remove players
For cyc=1 To no_plays
 Loader("Please Wait","Removing "+charName$(pChar(cyc))) 
 FreeEntity p(cyc)
 FreeEntity pPivot(cyc)
 FreeEntity pShadow(cyc)
 FreeEntity pHighlight(cyc)
 If optTags>0 Then FreeEntity pTag(cyc)
Next
;remove ball
Loader("Please Wait","Removing Ball")
FreeEntity ball
FreeEntity ballTarget
FreeEntity ballShadow
If optPointers>0
 For team=1 To 2
  FreeEntity ballPointer(team)
 Next
EndIf
;remove particles
If optFX>0
 Loader("Please Wait","Removing Effects")
 For cyc=1 To no_particles
  FreeEntity part(cyc)
 Next
EndIf
;clear collisions
ClearCollisions
;restore character status
Loader("Please Wait","Managing Statistics")
TranslateStatus()
If matchSubstitute=0
 For char=1 To no_chars
  If game=0 Or matchType=4
   charHealth(char)=charOldHealth(char)
   charInjured(char)=charOldInjured(char)
  EndIf
  If game=1 And gamPromo=12 And matchState=99 And matchWinner<>1 Then charOldKit(char)=charKitPreset(char) : gamVariable=2
  charKitPreset(char)=charOldKit(char)
  RestoreOldValues(char)
  If game=1 And matchType<>4 And charPlayed(char)=1
   charPower(char)=charPower(char)+Rnd(-1,1);PursueValue(charPower(char),statLevel(Rnd(1,6)),1)
   charAccuracy(char)=charAccuracy(char)+Rnd(-1,1);PursueValue(charAccuracy(char),statLevel(Rnd(1,6)),1)
   charSkill(char)=charSkill(char)+Rnd(-1,1);PursueValue(charSkill(char),statLevel(Rnd(1,6)),1)
   charSpeed(char)=charSpeed(char)+Rnd(-1,1);PursueValue(charSpeed(char),statLevel(Rnd(1,6)),1)
   charStamina(char)=charStamina(char)+Rnd(-1,1);PursueValue(charStamina(char),statLevel(Rnd(1,6)),1)
   If charTrainCourse(char)=1 And charPower(char)<charOldPower(char) Then charPower(char)=charOldPower(char)
   If charTrainCourse(char)=2 And charAccuracy(char)<charOldAccuracy(char) Then charAccuracy(char)=charOldAccuracy(char)
   If charTrainCourse(char)=3 And charSkill(char)<charOldSkill(char) Then charSkill(char)=charOldSkill(char)
   If charTrainCourse(char)=4 And charSpeed(char)<charOldSpeed(char) Then charSpeed(char)=charOldSpeed(char)
   If charTrainCourse(char)=5 And charStamina(char)<charOldStamina(char) Then charStamina(char)=charOldStamina(char)
  EndIf
  CheckLimits(char)
 Next
EndIf
;restore squad status
If game=0 And matchSubstitute=0
 LoadWorld()
EndIf
;clock career result
If game=1 And matchType<>4 And matchSubstitute=0
 If matchState<>99 And matchWinner=1 Then matchWinner=2
 ;If gamPromo=>16 And gamPromo=<17 
  ;If matchState=99 And matchWinner>0 Then gamChar=pChar(matchWinner)
  ;If matchState<>99 Or matchWinner=0 Then gamChar=gamHost
 ;EndIf
 If matchWinner=1 
  gamWins=gamWins+1 : gamSource=gamTarget
  If gamPromo<>16 And gamPromo<>17
   gamConquest(gamTarget)=1 : squadLocked(gamTarget)=0
   For v=1 To squadSize(gamTeam) 
    If charPlayed(squadRoster(gamTeam,v))=1 And charEyes(squadRoster(gamTeam,v))<3 Then charEyes(squadRoster(gamTeam,v))=charEyes(squadRoster(gamTeam,v))+Rnd(0,1)
   Next
  EndIf
 EndIf
 If matchWinner<>1 
  If gamPromo<>13 And gamStory(gamTarget,31)=0 Then gamConquest(gamTarget)=-1
  For v=1 To squadSize(gamTeam) 
   If charEyes(squadRoster(gamTeam,v))>1 Then charEyes(squadRoster(gamTeam,v))=charEyes(squadRoster(gamTeam,v))-Rnd(0,1)
  Next
 EndIf
 If matchState<>99 ;punish quitters
  gamConquest(gamTarget)=-1
  For v=1 To squadSize(gamTeam) 
   charHealth(squadRoster(gamTeam,v))=0
   If charEyes(squadRoster(gamTeam,v))>1 Then charEyes(squadRoster(gamTeam,v))=charEyes(squadRoster(gamTeam,v))-1
  Next
 EndIf
 For count=1 To 20
  gamBlocked(count)=0
 Next
 gamNeglect(gamTarget)=0
 gamBlocked(gamTarget)=1
 gamMatches=gamMatches+1
 gamLastTarget=gamTarget 
 gamAdvanced=0
 SaveProgress()
EndIf
;restore resolution
If matchSubstitute=0
 If optGameRes<>optMenuRes Then ChangeResolution(optMenuRes,1)
EndIf
;post-match meetings
If game=1 And matchType<>4 And matchSubstitute=0 
 If gamPromo<>13 And gamPromo<>15 And gamPromo<>16 And gamPromo<>17 And gamPromo<>31
  RiskMeeting(1)
 EndIf
 If gamPromo=13 And matchWinner=1 Then negChar=gamHost : negTopic=32 : screen=52 : Meeting() ;ending aftermath (victory)
 If gamPromo=13 And matchWinner<>1 Then negChar=gamHost : negTopic=33 : screen=52 : Meeting() ;ending aftermath (loss)
 If gamPromo=15
  Repeat 
   negChar=squadRoster(gamTeam,Rnd(1,squadSize(gamTeam)))
  Until negChar<>gamChar
  negTopic=26 : screen=52 : Meeting() ;intro aftermath
 EndIf
 If gamPromo=16 Or gamPromo=17 
  If matchWinner=1 Then negChar=gamHost : negTopic=34 : screen=52 : Meeting() ;leadership aftermath (victory)
  If matchWinner<>1 Then negChar=pChar(matchWinner) : negTopic=35 : screen=52 : Meeting() ;leadership aftermath (failure)
 EndIf
 If gamPromo=31 And matchWinner<>1 Then negChar=gamHost : negTopic=31 : screen=52 : Meeting() ;all or nothing aftermath
 If squadSize(gamTeam)=1 And gamChar>0 Then negTopic=-1 : screen=52 : Meeting() ;out of players
EndIf
;proceed
screenSource=0 : screen=10
If game=1 
 screen=17
 If gamChar=0 Then screen=20
EndIf
;reload substitutions
If matchSubstitute=1 Then screen=50
End Function

;-----------------------------------------------------------------
;////////////////////// RELATED FUNCTIONS ////////////////////////
;-----------------------------------------------------------------

;MANAGE CROWD EFFECTS
Function ManageCrowd()
 ;determine volume limits
 If matchCrowd=0 Then crowdVolMin#=0.0 : crowdVolMax#=0.025
 If matchCrowd=1 Then crowdVolMin#=0.1 : crowdVolMax#=0.4
 If matchCrowd=2 Then crowdVolMin#=0.3 : crowdVolMax#=0.6
 ;fluctuate volume
 randy=Rnd(0,800)
 If randy=0 Then crowdVolTarget#=Rnd(crowdVolMin#,crowdVolMax#)
 If crowdVol#>crowdVolTarget# Then crowdVol#=crowdVol#-0.0005
 If crowdVol#<crowdVolTarget# Then crowdVol#=crowdVol#+0.0005
 If crowdVol#<crowdVolMin# Then crowdVol#=crowdVolMin# 
 If crowdVol#>crowdVolMax# Then crowdVol#=crowdVolMax# 
 ChannelVolume chCrowd,crowdVol#+(Float(matchCrowd)/15)
 ;fluctuate pitch
 randy=Rnd(0,1600)
 If randy=0 Then crowdPitchTarget#=Rnd(35000,48000)
 If randy=1 Then crowdPitchTarget#=Rnd(40000,45000) 
 If crowdPitch#>crowdPitchTarget# Then crowdPitch#=crowdPitch#-25
 If crowdPitch#<crowdPitchTarget# Then crowdPitch#=crowdPitch#+25
 ChannelPitch chCrowd,crowdPitch#
 ;random chant
 randy=Rnd(0,5000)
 If randy=<1 Then Pop(0,10,0)
 ;animate cut-out's
 If matchCrowd>0 And optCrowdAnim=1
  For cyc=1 To 50
   If FindChild(world,"Crowd"+Dig$(cyc,10))>0
    randy=Rnd(0,4)
    If randy=0 Then crowdTY#(cyc)=crowdSource#(cyc)+Rnd(-0.5,1.0)
    If crowdY#(cyc)<crowdTY#(cyc) Then crowdY#(cyc)=crowdY#(cyc)+0.125
    If crowdY#(cyc)>crowdTY#(cyc) Then crowdY#(cyc)=crowdY#(cyc)-0.125
    If crowdY#(cyc)<crowdTY#(cyc)-0.125 Or crowdY#(cyc)>crowdTY#(cyc)+0.125
     limb=FindChild(world,"Crowd"+Dig$(cyc,10))
     PositionEntity limb,EntityX(limb),crowdY#(cyc),EntityZ(limb)
    EndIf
   EndIf
  Next
 EndIf
End Function

;CROWD REACTION
Function Pop(team,sound,vol#)
 ;force positive reaction
 If team>0 And team<>matchVisitor
  If sound=3 Then sound=2
  If sound=5 Then sound=4
  If sound=7 Then sound=6
 EndIf
 ;force negative reaction
 If team>0 And team=matchVisitor
  If sound=2 Then sound=3
  If sound=4 Then sound=5 
  If sound=6 Then sound=7
 EndIf
 ;determine volume
 If vol#=0 Then vol#=Rnd(crowdVolMin#,crowdVolMax#) 
 If vol#>crowdVolMax# Then vol#=crowdVolMax#
 ;deliver sound
 If sound>1 And matchCrowd>0
  SoundVolume sCrowd(sound),vol#
  EmitSound sCrowd(sound),cam
 EndIf
End Function

;RISK APPLAUSE
Function RiskApplause(chance)
 randy=Rnd(0,chance)
 If randy=0 Then Pop(0,9,0)
End Function

;MATCH ANALYSIS
Function MatchAnalysis()
 ;clock
 If matchState=0 And matchType<>5 Then matchClock=matchClock+1
 If matchClock=>60 Then matchSecs=matchSecs-1 : matchClock=0
 If matchSecs<0 Then matchMins=matchMins-1 : matchSecs=59
 ;switch sides
 If matchMins=0 And matchSecs=0 And matchType<>5
  If matchHalf=1 Or (matchHalf=>2 And matchWinner=0) Then SwitchSides()
 EndIf
 ;trigger penalties
 matchPenTim=matchPenTim-1
 If matchPenTim<0 Then matchPenTim=0
 If matchHalf=>5 And matchType<>3 And matchType<>4 And matchState<>99
  Pop(0,Rnd(2,7),1) : Pop(0,7,1)
  crowdVolTarget#=crowdVolMax#
  matchSecs=0 : matchMins=matchTime
  matchClock=0 : matchHalf=1
  matchType=5 : matchRules=0
  matchPenTim=300 : penSlot=1
  AwardPenalty(penTaker(penSlot)) 
 EndIf 
 ;designate penalties
 If matchType=5 And matchState<>6 And matchState<>99 And (matchState<>1 Or penSlot=penLimit)
  If penTaken=1 And (matchScoreTim=0 Or penSlot=penLimit)
   penSlot=penSlot+1
   If penSlot=<penLimit Then AwardPenalty(penTaker(penSlot))
   If penSlot>penLimit Then matchHalf=5 : penSlot=1
  EndIf
 EndIf
 ;clock penalty taking
 If matchType=5 And matchState<>6 And penTaken=0
  If ballX#<wPitchX1# Or ballX#>wPitchX2# Or ballHeld>0 Or ballSpeed#=<0 Or ballPenTim=0 ;Or ballLastPosses<>ballSpot
   penTaken=1
  EndIf
  If penTaken=1 And InsideNet(ballX#,ballZ#)=0 
   Pop(0,Rnd(2,8),1) : Pop(0,7,0) : Pop(0,8,0)
   matchScorer=0 : matchScoreTim=125
   penResult(penSlot)=-1 
  EndIf
 EndIf
 ;goal score
 If matchState=0
  If InsideNet(ballX#,ballZ#)>0 And GoalPopulated(InsideNet(ballX#,ballZ#)) And InsidePitch(ballOldX#,ballOldZ#)
   ProduceSound(0,sWhistle(1),22050,Rnd(0.2,0.4))
   For v=1 To no_plays
    If InsideNet(ballX#,ballZ#)=teamSide(pTeam(v)) Then ballTeam=pTeam(v)
    pReacted(v)=0
   Next
   matchScorer=ballLastPossess
   If pTeam(ballLastPossess)=ballTeam Then matchScorer=NearestEnemy(ballLastPossess)
   teamScore(pTeam(matchScorer))=teamScore(pTeam(matchScorer))+1
   pScore(matchScorer)=pScore(matchScorer)+1
   If game=1 And charSquad(pChar(matchScorer))=gamTeam
    charGoals(pChar(matchScorer))=charGoals(pChar(matchScorer))+1
    gamGoals=gamGoals+1
   EndIf
   If matchType=5 Then penResult(penSlot)=1
   Pop(pTeam(matchScorer),Rnd(2,3),1) : Pop(pTeam(matchScorer),Rnd(4,8),0)
   RiskApplause(0) : crowdVolTarget#=crowdVolMax#
   matchState=1 : matchScoreTim=500
   ballHeld=0 : ballReturn=0
   If matchType=5 Then ballReturn=1
  EndIf
 EndIf
 ;score timer
 matchScoreTim=matchScoreTim-1
 If ballHeld=teamKeeper(ballTeam) And InsideArea(pX#(teamKeeper(ballTeam)),pZ#(teamKeeper(ballTeam)))=teamSide(ballTeam) Then matchScoreTim=matchScoreTim-1
 If matchState=0 And matchType<>5 Then matchScoreTim=-1
 If matchScoreTim<0 Then matchScoreTim=0 : matchScorer=0
 ;goal kick/corner kick
 If matchState=0 And matchRules=>1
  If (ballX#<wPitchX1# And GoalPopulated(1)) Or (ballX#>wPitchX2# And GoalPopulated(2))
   ProduceSound(0,sWhistle(1),22050,Rnd(0.2,0.4))
   For team=1 To no_teams
    If InsideSide(ballX#)=teamSide(team) 
     matchState=2 : ballTeam=team
     If matchType=1 And matchRules=>2 And pTeam(ballLastPossess)=team And teamCount(team)>2
      ballTeam=pTeam(NearestEnemy(ballLastPossess))
      matchState=3
     EndIf
    EndIf
   Next
   TeamClaim(ballTeam)
   Pop(ballTeam,Rnd(2,8),0) : RiskApplause(2)
   If ballZ#>wGoalZ#-100 And ballZ#<wGoalZ#+100 And ballY#<wGoalY#+20
    Pop(0,Rnd(4,5),0) : Pop(0,Rnd(7,8),0)
    crowdVolTarget#=crowdVolMax#
   EndIf
   If matchState=3
    ballSpot=teamNearest(ballTeam) : ballSpotTim=0
    If InsideSide(ballX#)=1 Then ballSpotX#=wPitchX1#+5 Else ballSpotX#=wPitchX2#-5
    If ballZ#<wGoalZ# Then ballSpotZ#=wPitchZ1#+5 Else ballSpotZ#=wPitchZ2#-5
   EndIf
   If matchState=2 And matchType<>5 Then ballReturn=0
   ballHeld=0
  EndIf
 EndIf
 ;throw in
 If matchState=0 And matchRules=>3
  If ballZ#<wPitchZ1# Or ballZ#>wPitchZ2#
   ProduceSound(0,sWhistle(1),22050,Rnd(0.2,0.4))
   If matchType=4 Then ballTeam=1 Else ballTeam=pTeam(NearestEnemy(ballLastPossess))
   If teamCount(ballTeam)<2
    If pTeam(ballLastPossess)=1 Then ballTeam=2 Else ballTeam=1
   EndIf
   TeamClaim(ballTeam)
   Pop(ballTeam,Rnd(2,8),0) : RiskApplause(2)
   ballSpot=teamNearest(ballTeam) : ballSpotTim=0
   ballSpotX#=ballX#
   If ballZ#<wPitchZ1# Then ballSpotZ#=wPitchZ1#-5
   If ballZ#>wPitchZ2# Then ballSpotZ#=wPitchZ2#+5
   matchState=4
   ballHeld=0
  EndIf
 EndIf
 ;acknowledge return to area
 If ballReturn=0
  k=teamKeeper(ballTeam)
  If ballHeld=k And InsideArea(pX#(k),pZ#(k))=teamSide(ballTeam) Then ballReturn=1
 EndIf
 ;acknowledge release
 If matchState<>0 And matchState<>99 And ballHeld=0 And ballSpot=0 And ballReturn=1
  If LegalMan(ballLastPossess) Or matchState=-1 Or matchState=>3
   If InsidePitch(ballX#,ballZ#) Or matchState=3 Or matchState=5 Then matchState=0
  EndIf
 EndIf
 ;identify winner/leader
 matchWinner=0 : hi=0
 If matchType<>4
  For team=1 To no_teams
   If hi>0 And teamScore(team)=hi 
    matchWinner=0
   Else
    If teamScore(team)>hi Then matchWinner=team : hi=teamScore(team)
   EndIf
  Next
 EndIf
 If matchType=4
  For v=1 To no_plays
   If hi>0 And pScore(v)=hi 
    matchWinner=0
   Else
    If pScore(v)>hi Then matchWinner=v : hi=pScore(v)
   EndIf
  Next
 EndIf
 ;end match
 If (matchHalf=2 And matchMins=0 And matchSecs=0) Or matchHalf=>3
  If matchWinner>0 And matchState<>99
   ProduceSound(0,sWhistle(2),22050,Rnd(0.2,0.4))
   Pop(matchWinner,2,1) : Pop(matchWinner,6,1)
   RiskApplause(0) : crowdVolTarget#=crowdVolMax#
   For v=1 To no_plays
    pReacted(v)=0
    If game=1 And matchWinner=1 And pTeam(v)=2 And (gamPromo=5 Or gamPromo=38)
     limb=FindChild(p(v),"Gun") 
     CreateSpurt(EntityX(limb,1),EntityY(limb,1),EntityZ(limb,1),10,5)
     HideEntity limb
    EndIf 
   Next
   matchEndTim=0
   matchState=99
  EndIf
 EndIf
 ;automatic leave
 If matchState=99
  matchEndTim=matchEndTim+1
  If matchEndTim>1000 Then go=1
 EndIf
End Function

;SWITCH SIDES
Function SwitchSides()
 ;call for changes
 ProduceSound(0,sWhistle(2),22050,Rnd(0.2,0.4))
 Pop(0,Rnd(4,5),0) : RiskApplause(1)
 UpdateFormations(1)
 ;reset clock
 If game=1 And matchHalf=2 And matchWinner=0 Then gamAreaVariable(gamTarget)=2 
 If matchHalf=2 And matchTime>1 Then matchTime=matchTime/2
 matchClock=0 : matchSecs=0 : matchMins=matchTime
 matchHalf=matchHalf+1
 matchKickOff=matchKickOff+1
 If matchKickOff>2 Then matchKickOff=1
 ;standard kick-off
 If matchType=1
  ballTeam=matchKickOff
  ballSpot=FormationLeader(ballTeam)
  ballSpotX#=wGoalX# : ballSpotZ#=wGoalZ#
  matchState=-1 : ballReturn=1
 EndIf
 ;one-goal restart
 If matchType=>2 And matchType=<4
  ballTeam=no_teams : ballReturn=0
  matchState=2
 EndIf
End Function

;UPDATE FORMATIONS
Function UpdateFormations(switch) ;0=initiate, 1=switch sides
 For team=1 To no_teams
  ;switch sides
  If switch>0
   If teamSide(team)=1 Then teamSide(team)=2 Else teamSide(team)=1
   If teamRival(team)=1 Then teamRival(team)=2 Else teamRival(team)=1 
  EndIf
  ;update formation
  For count=1 To 5
   teamDefendX#(team,count)=squadDefendX#(teamSquad(team),count)
   teamDefendZ#(team,count)=squadDefendZ#(teamSquad(team),count)
   teamAttackX#(team,count)=squadAttackX#(teamSquad(team),count)
   teamAttackZ#(team,count)=squadAttackZ#(teamSquad(team),count) 
   ;reverse for opposition
   If teamSide(team)=2
    teamDefendX#(team,count)=100-squadDefendX#(teamSquad(team),count)
    teamDefendZ#(team,count)=100-squadDefendZ#(teamSquad(team),count)
    teamAttackX#(team,count)=100-squadAttackX#(teamSquad(team),count)
    teamAttackZ#(team,count)=100-squadAttackZ#(teamSquad(team),count) 
   EndIf
  Next
 Next
End Function

;GENERATE NEW FORMATION
Function GenerateFormation(cyc,request)
 ;find defensive formation
 If request=0
  squadFormation(cyc,1)=Rnd(1,no_forms)
  randy=Rnd(0,6)
  If randy=0 Then squadFormation(cyc,1)=1
  If randy=1 Then squadFormation(cyc,1)=3 
 EndIf
 ;honour request
 If request>0 Then squadFormation(cyc,1)=request
 ;make attack relative
 squadFormation(cyc,2)=squadFormation(cyc,1)
 If squadFormation(cyc,1)=4 Then squadFormation(cyc,2)=5
 If squadFormation(cyc,1)=6 Then squadFormation(cyc,2)=7
 ;copy data
 For count=1 To 5
  squadDefendX#(cyc,count)=formX#(squadFormation(cyc,1),1,count)
  squadDefendZ#(cyc,count)=formZ#(squadFormation(cyc,1),1,count) 
  squadAttackX#(cyc,count)=formX#(squadFormation(cyc,2),2,count)
  squadAttackZ#(cyc,count)=formZ#(squadFormation(cyc,2),2,count) 
 Next
End Function

;SWAP POSITIONS (mid-game)
Function SwapPositions(cyc,v)
 ;swap keeper role
 oldKeeper=teamKeeper(team)
 If oldKeeper=v Then teamKeeper(team)=cyc
 If oldKeeper=cyc Then teamKeeper(team)=v
 ;swap position ID's
 temp=pPosition(v)
 pPosition(v)=pPosition(cyc)
 pPosition(cyc)=temp
 ;re-write character list
 For count=1 To no_plays
  teamChar(pTeam(count),pPosition(count))=count
 Next
 ;consistent control
 If cyc>matchPlayers Or v>matchPlayers
  teamControlChar(0)=teamControlChar(team)
  If teamControlChar(0)=pChar(cyc) Then teamControlChar(team)=pChar(v)
  If teamControlChar(0)=pChar(v) Then teamControlChar(team)=pChar(cyc)
 EndIf
 ;clock substitutions
 If charLoaded(pChar(cyc))=0 Or charLoaded(pChar(v))=0 Then matchSubstitute=1
 ;redress after keeper change
 If teamKeeper(team)<>oldKeeper And matchSubstitute=0
  ApplyClothing(cyc,pChar(cyc))
  ApplyClothing(v,pChar(v))
 EndIf
End Function

;FIND POSITION OF CHARACTER
Function FindPosition(char)
 position=0
 For count=1 To squadSize(charSquad(char))
  If squadRoster(charSquad(char),count)=char Then position=count
 Next
 Return position
End Function

;FIND CHARACTER WITHIN PLAYER STRUCTURE
Function FindCharacter(char)
 value=0
 For v=1 To no_plays
  If pChar(v)=char Then value=v
 Next
 Return value
End Function

;TRANSLATE HEALTH STATUS
Function TranslateStatus()
 For cyc=1 To no_plays 
  ;translate health
  charHealth(pChar(cyc))=pHealth(cyc)
  ;acknowledge injuries
  If pInjured(cyc)>0 
   If charInjured(pChar(cyc))<1 Then charInjured(pChar(cyc))=1
   If game=1 And charOldInjured(pChar(cyc))=0 
    InjureCharacter(pChar(cyc),Rnd(1,5))
    charOldInjured(pChar(cyc))=charInjured(pChar(cyc))
   EndIf
  EndIf
 Next
End Function

;INJURE CHARACTER
Function InjureCharacter(char,degree)
 ;time out
 charInjured(char)=degree
 ;affect stats
 charPower(char)=charPower(char)+PursueValue(charPower(char),50,5)
 charAccuracy(char)=charAccuracy(char)+PursueValue(charAccuracy(char),50,5)
 charSkill(char)=charSkill(char)+PursueValue(charSkill(char),50,5)
 charSpeed(char)=charSpeed(char)+PursueValue(charSpeed(char),50,5)
 charStamina(char)=charStamina(char)+PursueValue(charStamina(char),50,5)
 ;affect old equally
 If game=1
  charOldPower(char)=charOldPower(char)+PursueValue(charOldPower(char),50,5)
  charOldAccuracy(char)=charOldAccuracy(char)+PursueValue(charOldAccuracy(char),50,5)
  charOldSkill(char)=charOldSkill(char)+PursueValue(charOldSkill(char),50,5)
  charOldSpeed(char)=charOldSpeed(char)+PursueValue(charOldSpeed(char),50,5)
  charOldStamina(char)=charOldStamina(char)+PursueValue(charOldStamina(char),50,5)
 EndIf
End Function

;MAKE CPU SUBSTITUTIONS
Function AutomatedSubs() 
 For team=1 To 2
  If team>matchHumans And matchType<>3 And matchType<>4
   If screenSource<>2 Then GenerateFormation(teamSquad(team),0)
   For cyc=1 To matchPlayers
    ;find candidates
    sub=0
    For v=1 To squadSize(teamSquad(team))
     If v>matchPlayers And v<>cyc
      If charHealth(squadRoster(teamSquad(team),v))=>20
       If CharValue(squadRoster(teamSquad(team),v))>CharValue(squadRoster(teamSquad(team),cyc)) And charHealth(squadRoster(teamSquad(team),v))=>charHealth(squadRoster(teamSquad(team),cyc)) Then sub=v
       If charHealth(squadRoster(teamSquad(team),v))=>charHealth(squadRoster(teamSquad(team),cyc))*2 Then sub=v
       If charInjured(squadRoster(teamSquad(team),cyc))>0 And charInjured(squadRoster(teamSquad(team),v))=0 Then sub=v
       randy=Rnd(0,8)
       If randy=0 And screenSource<>2 Then sub=v
      EndIf
      If game=1 And cyc=matchPlayers And squadRoster(teamSquad(team),v)=gamHost Then sub=v
     EndIf
    Next
    ;make change
    If sub>0 
     If screenSource=2 Then SwapPositions(cyc,sub)
     temp=squadRoster(teamSquad(team),cyc)
     squadRoster(teamSquad(team),cyc)=squadRoster(teamSquad(team),sub)
     squadRoster(teamSquad(team),sub)=temp
     If screenSource=2 Then GenerateFormation(teamSquad(team),0)
    EndIf
   Next
  EndIf
 Next
End Function