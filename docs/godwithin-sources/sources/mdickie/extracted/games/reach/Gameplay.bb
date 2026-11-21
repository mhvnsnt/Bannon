;-------------------------------------------------------------------------
;/////////////////////////////// REACH ///////////////////////////////////
;-------------------------------------------------------------------------
;~~~~~~~~~~~~~~~~~~~~~ Copyright © Mat Dickie 2007 ~~~~~~~~~~~~~~~~~~~~~~~
;~~~~~~~~~~ This program may not be re-released under any other ~~~~~~~~~~
;~~~~~~~ identity or sold commercially without express permission. ~~~~~~~
;~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

;FILE STRUCTURE
SeedRnd(MilliSecs())
AppTitle "Reach"  
Include "Values.bb"        
Include "Texts.bb"
Include "Functions.bb"
Include "Data.bb"
Include "Credits.bb"
Include "Menus.bb"
Include "Tournaments.bb"
Include "Career.bb"
Include "News.bb"
Include "Meetings.bb"
Include "Conferences.bb"
Include "Negotiations.bb"
Include "Training.bb"
Include "Editor.bb"
Include "World.bb"
Include "Particles.bb"
Include "Players.bb"
Include "Anims.bb"
Include "AI.bb"

;INITIATE ENGINE 
LoadOptions()
ChangeResolution(optMenuRes,0)
SetBuffer BackBuffer()
AutoMidHandle True
EnableDirectInput True
MoveMouse rX#(650),rY#(500)
SeedRnd(MilliSecs())   

;LOADING PROCESS
;start intro
Intro()
;initiate theme
;PlayTheme(-1)
;load media
LoadImages()
LoadTextures()
;default universe
Loader("Please Wait","Restoring Data")
LoadUniverse()
slot=0
LoadProgress(slot)
LoadWorld(slot)
LoadChars(slot)
LoadPhotos(slot)
;initial match
matchPreset=5
GetMatch() 
GenerateArena(Rnd(0,3))
;fiddles
;For char=1 To no_chars
;Next

;SCREEN MANAGEMENT
SeedRnd(MilliSecs())
screen=1
Repeat
 ;load screen
 If screen>0
  LoadScreen(screen)
 EndIf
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
 If request=4 Then RedefineKeys()
 If request=5 Then RedefineGamepad()
 If request=6 Then Outro()
 If request=7 Then Credits()
 ;setup menus
 If request=10 Then SelectSlot()
 If request=11 Then SelectRoster()
 If request=12 Then SelectCharacter()
 If request=13 Then ArenaSetup()
 If request=14 Then MatchSetup()
 If request=15 Then Tournament()
 If request=16 Then TournamentSetup()
 ;career screens
 If request=20 Then Calendar()
 If request=21 Then Aftermath()
 If request=22 Then IntroduceDate()
 If request=23 Then NewsReports()
 If request=24 Then FinanceReport()
 If request=25 Then Retirement()
 If request=26 Then HallOfFame()
 If request=27 Then ConfirmUniverse()
 ;3D scenes
 If request=50 Then Gameplay()
 If request=51 Then Editor()
 If request=52 Then Negotiations()
 If request=53 Then Meeting()
 If request=54 Then Training()
 If request=55 Then PressConference()
 If request=56 Then ArrangeMatch()
End Function

;DELIBERATE CRASH LOOPHOLE
Function LoopHole()
 LoopHole()
End Function

;--------------------------------------------------------------------------
;/////////////////////////// 50. GAMEPLAY /////////////////////////////////
;--------------------------------------------------------------------------
Function Gameplay()
;adjust resolution
ChangeResolution(optGameRes,1)
ResetTextures()
;prepare loading media
If slot=0 Then GetRealDate()
gOpponent=CopyImage(charPhoto(pChar(2)))
ScaleImage gOpponent,-1,1
MaskImage gOpponent,charPhotoR(pChar(2)),charPhotoG(pChar(2)),charPhotoB(pChar(2))
;load location
MatchLoader("Please Wait","Loading Arena")
LoadArena()
;load ropes
MatchLoader("Please Wait","Loading Ropes")
LoadRopes()
;load atmosphere
MatchLoader("Please Wait","Loading Atmosphere")
LoadAtmos()
;adjust length option
optOldLength=optLength
If game=1
 If screenAgenda=12 Or screenAgenda=13 Or screenAgenda=14 Then optLength=1
EndIf
;prepare cast
matchReferee=optReferee
If matchCriteria=0 And matchCountOuts=0 Then matchReferee=0
If game=1 And screenAgenda=13 Then matchReferee=1
no_plays=2+matchReferee
matchPlayer=0
matchMulti=0
For cyc=1 To 2
 pRole(cyc)=0 : pTeam(cyc)=cyc
 pManager(cyc)=0 : pClient(cyc)=0
 If optManagers>0 Or (game=1 And screenAgenda=14)
  If charManager(pChar(cyc))>0 And FindCharacter(charManager(pChar(cyc)))=0
   no_plays=no_plays+1
   pChar(no_plays)=charManager(pChar(cyc))
   pRole(no_plays)=2 : pTeam(no_plays)=cyc
   pManager(cyc)=no_plays : pClient(no_plays)=cyc
   If game=1 And pChar(no_plays)=gamChar Then pControl(no_plays)=3
  EndIf
 EndIf
Next
;insert referee
If matchReferee>0
 If pChar(3)=0
  Repeat
   newbie=Rnd(1,no_chars)
  Until charFed(newbie)=4 And FindCharacter(newbie)=0
  pChar(3)=newbie
 EndIf
 pRole(3)=1 : pTeam(3)=0
 If game=1 And pChar(3)=gamChar Then pControl(3)=3
 matchReferee=3
EndIf
;load characters
LoadPlayers()
;activate dual control
If matchPlayer>0 And matchMulti=0 Then pControl(matchPlayer)=3
;establish bad guys
For cyc=1 To no_plays
 If pRole(cyc)<>1
  If pTeam(cyc)=1 And charPopularity(pChar(1))<charPopularity(pChar(2)) Then pHeel(cyc)=1
  If pTeam(cyc)=2 And charPopularity(pChar(2))<charPopularity(pChar(1)) Then pHeel(cyc)=1
 EndIf
Next
;enlarge portraits
MatchLoader("Please Wait","Loading Portraits")
For cyc=1 To 3
 If cyc=<2 
  gPlayer(cyc)=CopyImage(charPhoto(pChar(cyc)))
  MaskImage gPlayer(cyc),charPhotoR(pChar(cyc)),charPhotoG(pChar(cyc)),charPhotoB(pChar(cyc))
 EndIf
 If cyc=3 
  gPlayer(cyc)=CopyImage(charPhoto(pChar(2)))
  MaskImage gPlayer(cyc),charPhotoR(pChar(2)),charPhotoG(pChar(2)),charPhotoB(pChar(2))
 EndIf
 If cyc=1 Or cyc=3 Then ScaleImage gPlayer(cyc),2,2
 If cyc=2 Then ScaleImage gPlayer(cyc),-2,2
Next
;clean textures
MatchLoader("Please Wait","Cleaning Textures")
RestoreTextures()
;load particles
If optFX>0
 MatchLoader("Please Wait","Loading Effects")
 no_particles=1000 
 If optFX=1 Then no_particles=no_particles/2
 LoadParticles()
EndIf
;load pools
If optGore=>2
 no_pools=50 
 If optFX=<1 Then no_pools=no_pools/2
 LoadPools()
EndIf
;reset status
matchState=0 : matchTim=0 : matchCountTim=0
matchRound=1 : matchSecs=0 : matchClock=0
If matchRounds>0 Then matchMins=optLength Else matchMins=0
matchWinner=0 : matchWinStyle=0
If matchLocation>0 Or screenAgenda=10 Then matchEnter=0 Else matchEnter=2
For cyc=1 To 2
 For round=1 To matchRounds
  matchScore(cyc,round)=0
 Next
Next
matchPause=0
;prepare press photo
If game=1
 x#=rX#(512)
 If x#>700 Then x#=700
 gPressPhoto=CreateImage(x#,rY#(256))
EndIf
;stop theme
MatchLoader("Please Wait","Finalizing World")
If ChannelPlaying(chTheme)>0 Then StopChannel chTheme
;frame rating
timer=CreateTimer(60)
SeedRnd(MilliSecs())
;MAIN LOOP
go=0 : gotim=-(50*no_plays) : keytim=20
While go=0

 Cls
 frames=WaitTimer(timer)
 For framer=1 To frames
	
  ;COUNTERS
  keytim=keytim-1
  If keytim<1 Then keytim=0
  ;store old match/cam states
  matchOldState=matchState
  camOldFoc=camFoc
	
  ;PORTAL
  gotim=gotim+1
  If gotim>40 And keytim=0 
   If KeyDown(1) 
    ;skip intro
    If matchState=0
     ProduceSound(cam,sSwing,20000,0.5) : keytim=20
     matchState=1 : matchTim=100
     If matchEnter=0 Then GetCamera(optDefaultCam)
    EndIf
    ;skip entrance
    If matchState=1 And matchEnter>0 And pOutTim(matchEnter)>0
     For cyc=1 To no_plays
      If pTeam(cyc)=pTeam(matchEnter) And InsideRing(pX#(cyc),pZ#(cyc),0)=0 And ProjectedAnim(cyc)=0
       If cyc=matchEnter Then ProduceSound(p(cyc),sSwing,20000,0.5) : keytim=20
       pX#(cyc)=Rnd(-60,60) : pY#(cyc)=wStage# : pZ#(cyc)=Rnd(-60,60)
       pOldX#(cyc)=pX#(cyc) : pOldZ#(cyc)=pZ#(cyc)
       PositionEntity p(cyc),pX#(cyc),pY#(cyc),pZ#(cyc)
       If pOutTim(cyc)<450 Then pOutTim(cyc)=450
       If camFoc=cyc Then camPivX#=pX#(cyc) : camPivZ#=pZ#(cyc)
       If camZ#>390 Then camX#=0 : camY#=30 : camZ#=390 : camOldX#=camX# : camOldY#=camY# : camOldZ#=camZ#
       If camZ#<-390 Then camX#=0 : camY#=30 : camZ#=-390 : camOldX#=camX# : camOldY#=camY# : camOldZ#=camZ#
       PositionEntity light(1),Rnd(-100,100),100,Rnd(-100,100)
       PositionEntity lightPivot,Rnd(-100,100),20,Rnd(-100,100)
       PointEntity light(1),lightPivot 
       matchTim=0
      EndIf
     Next
    EndIf
    ;abort match
    abortBlock=0 
    If game=1 And (screenAgenda=13 Or screenAgenda=14) Then abortBlock=1
    If abortBlock=0 And matchState=2 And matchTim>50
     If matchPlayer>0 And matchMulti=0 
      matchWinStyle=0 : EndMatch(pRival(matchPlayer)) : keytim=20
     Else
      matchWinStyle=0 : EndMatch(0) : keytim=20
     EndIf
    EndIf
    ;skip break
    If game=0 Or (pHP(1)=>pHealth(1)/11 And pHP(2)=>pHealth(2)/11)
     If matchState=3 And matchSecs>1 Then matchMins=0 : matchSecs=1 : keytim=20
    EndIf
    ;exit
    leaveTim=300
    If pConcussed(1)>0 Or pConcussed(2)>0 Then leaveTim=1000
    If matchState=4 And matchTim>leaveTim Then go=-1
   EndIf   
  EndIf
  
  ;ppppppppppppppppppppppp PAUSE LOOP pppppppppppppppppppppppppppppppp
  ;pause toggle
  If (KeyDown(25) And gotim>20 And keytim=0) Or (KeyDown(1) And matchPause=1)
   PlaySound sMenuSelect : keytim=40
   If matchPause=1 Then matchPause=0 Else matchPause=1
  EndIf
  ;pause loop
  If matchPause=0  

   ;FIDDLES
   If gotim>40 And keytim=0 
    ;stop crowd animation
    If KeyDown(65) 
     PlaySound sMenuSelect : keytim=20
     If optCrowdAnim=1 Then optCrowdAnim=0 Else optCrowdAnim=1
    EndIf
   EndIf

   ;MATCH ANALYSIS
   ;versatile timer
   If gotim=>0 Then matchTim=matchTim+1
   ;trigger entrances
   If matchState=0 And matchTim>360 
    matchState=1 : matchTim=0
    If matchEnter=0 Then GetCamera(optDefaultCam)
   EndIf
   ;trigger match
   startReady=0
   If InsideRing(pX#(1),pZ#(1),-15) And InsideRing(pX#(2),pZ#(2),-15) And InProximity(1,2,50)=0 Then startReady=1
   If matchReferee>0 And InsideRing(pX#(matchReferee),pZ#(matchReferee),0)=0 Then startReady=0
   If matchLocation>0 Then startReady=1
   If matchTim>1000 Then startReady=1  
   If matchState=1 And matchEnter=0 And matchTim>100 And startReady=1
    EmitSound sBell,cam : crowdVol#=1.0
    Pop(0,Rnd(2,9),1) : Pop(0,Rnd(2,9),1)
    For cyc=1 To no_plays
     If pRole(cyc)=1 Then pFoc(cyc)=Rnd(1,2) Else pFoc(cyc)=pRival(pTeam(cyc))
     ApplyBelt(cyc,0)
     If pRole(cyc)=2 And pChampion(pClient(cyc))>0 Then ApplyBelt(cyc,pChampion(pClient(cyc)))
    Next
    matchState=2 : matchTim=0
    GetCamera(optDefaultCam)
    arenaLight=1
   EndIf
   ;linear time
   If matchRounds=0 And matchState=2
    matchClock=matchClock+1
    If matchClock=>60 Then matchSecs=matchSecs+1 : matchClock=0
    If matchSecs=>60 Then matchMins=matchMins+1 : matchSecs=0
    If matchMins=>60 Then matchMins=0 : matchSecs=0
   EndIf
   ;round time
   If matchRounds>0 And matchState=>2 And matchState=<3 And matchCountTim=0
    matchClock=matchClock+1
    If matchClock=>60 Then matchSecs=matchSecs-1 : matchClock=0
    If matchSecs<0 
     If matchMins>0 Then matchSecs=59 Else matchSecs=0
     matchMins=matchMins-1
    EndIf
    If matchMins<0 Then matchMins=0
    If matchMins=0 And matchSecs=0 
     EmitSound sBell,cam : Pop(0,Rnd(2,9),0)
     If matchState=3
      matchState=2 : matchTim=0
      matchMins=optLength
      matchRound=matchRound+1
      ResetReactions()
      For cyc=1 To no_plays
       If pRole(cyc)=1 Then pFoc(cyc)=Rnd(1,2) Else pFoc(cyc)=pRival(pTeam(cyc))
       pThrown(cyc)=0 : pLanded(cyc)=0 : pFalls(cyc)=0
      Next
     Else 
      ScoreRound()
      matchState=3 : matchTim=0
      matchMins=0 : matchSecs=20+(optLength*10) 
      If matchRound=matchRounds
       Pop(0,6,0) : Pop(0,9,0)
       matchState=5 : matchSecs=0 : matchWinStyle=1
       If matchReferee>0 And pFoc(matchReferee)<>1 And pFoc(matchReferee)<>2 Then pFoc(matchReferee)=Rnd(1,2)
      EndIf
      ResetReactions()
      For cyc=1 To no_plays
       If pRole(cyc)=2 Then pFoc(cyc)=pTeam(cyc)
      Next 
     EndIf
    EndIf
   EndIf
   ;hide/reveal stools
   If matchState=2
    If pAnim(1)<34 Or pAnim(1)>37 Then HideEntity FindChild(world,"Stool01")
    If pAnim(2)<34 Or pAnim(2)>37 Then HideEntity FindChild(world,"Stool02")
   Else
    ShowEntity FindChild(world,"Stool01")
    ShowEntity FindChild(world,"Stool02")
   EndIf
   ;KO count
   If CountViable(1) Or pCount(1)=10 Or CountViable(2) Or pCount(2)=10
    If matchState=2
     matchCountTim=matchCountTim+1
     If matchCountTim>CountSpeed() And matchReferee=0
      matchCountTim=0
      For v=1 To 2
       If CountViable(v) And pCount(v)<10 And pCount(pRival(v))<10
        pCount(v)=pCount(v)+1
        EmitSound sCount(pCount(v)),cam
        Pop(pRival(v),Rnd(2,9),Float(pCount(v))/20)
       EndIf
      Next 
     EndIf
    EndIf
   Else
    If matchReferee>0 And matchCountTim>0 And pCount(1)<10 And pCount(2)<10 And matchState=2
     If pAnim(matchReferee)<30 And pDizzyTim(matchReferee)=0
      PositionEntity dummy,GetCentre#(RealX#(1),RealX#(2)),pY#(cyc),GetCentre#(RealZ#(1),RealZ#(2))
      InstantTurn(matchReferee,dummy)
      ChangeAnim(matchReferee,104)
     EndIf
    EndIf
    matchCountTim=0
   EndIf
   ;declare KO's
   If matchState=2
    For v=1 To 2
     If (matchCriteria=0 And pFalls(v)>0) Or (matchCriteria=2 And pFalls(v)=>3)
      matchWinStyle=2
      If matchReferee=0 Then EndMatch(pRival(v))
      If matchReferee>0 And pAnim(matchReferee)<30 And pDizzyTim(matchReferee)=0 Then pRefMan(matchReferee)=pRival(v) : ChangeAnim(matchReferee,102)
     EndIf
     If matchCriteria>0 And pCount(v)=>10 And pCount(pRival(v))<10
      matchWinStyle=3
      If matchCountOuts>0 And InsideRing(pX#(v),pZ#(v),-15)=0 And pRecovered(v) Then matchWinStyle=4
      If matchReferee=0 And matchCountTim>20 Then EndMatch(pRival(v))
      If matchReferee>0 And pAnim(matchReferee)<30 And pDizzyTim(matchReferee)=0 Then pRefMan(matchReferee)=pRival(v) : ChangeAnim(matchReferee,102)
     EndIf
    Next
    If matchCriteria>0 And pCount(1)=>10 And pCount(2)=>10
     matchWinStyle=3
     If matchCountOuts>0 And (InsideRing(pX#(1),pZ#(1),-15)=0 Or InsideRing(pX#(2),pZ#(2),-15)=0) Then matchWinStyle=4
     If matchReferee=0 And matchCountTim>20 Then EndMatch(0)
     If matchReferee>0 And pAnim(matchReferee)<30 And pDizzyTim(matchReferee)=0 Then pRefMan(matchReferee)=0 : ChangeAnim(matchReferee,102)
    EndIf
   EndIf  
   ;declare points winner
   If matchState=5
    If matchTim>50 And matchTim<500
     If matchReferee>0 And pAnim(matchReferee)<30 And pDizzyTim(matchReferee)=0 And InsideRing(pX#(matchReferee),pZ#(matchReferee),-15)
      PositionEntity dummy,GetCentre#(RealX#(1),RealX#(2)),pY#(matchReferee),GetCentre#(RealZ#(1),RealZ#(2))
      InstantTurn(matchReferee,dummy)
      ChangeAnim(matchReferee,105)
     EndIf
    EndIf
    If matchTim>500 Or (matchTim>250 And matchReferee=0)
     winner=0
     If matchScore(1,0)>matchScore(2,0) Then winner=1
     If matchScore(2,0)>matchScore(1,0) Then winner=2 
     ;If winner=0 
      ;If pHealth(1)>pHealth(2) Then winner=1 Else winner=2
     ;EndIf
     If matchReferee=0 Then EndMatch(winner)
     If matchReferee>0 And (pAnim(matchReferee)<30 Or pAnim(matchReferee)=105) And pDizzyTim(matchReferee)=0
      pRefMan(matchReferee)=winner
      If winner>0
       pFoc(matchReferee)=winner
       InstantTurn(matchReferee,p(winner))
       ChangeAnim(matchReferee,106) 
      Else
       PositionEntity dummy,GetCentre#(RealX#(1),RealX#(2)),pY#(matchReferee),GetCentre#(RealZ#(1),RealZ#(2))
       InstantTurn(matchReferee,dummy)
       ChangeAnim(matchReferee,102)
      EndIf
     EndIf
    EndIf
   EndIf
   ;automatic exit
   If matchState=4 And matchTim>10000 Then go=-1
 
   ;PLAYER CYCLE
   ;get new input
   PlayerCycle()
   ;update display
   DisplayPlayers()

   ;PARTICLE EFFECTS
   ;particles
   If optFX>0
    ParticleCycle()
   EndIf
   ;pools
   If optGore=>2
    PoolCycle()
   EndIf

   ;ROPES
   RopeCycle()

   ;CROWD
   ManageCrowd()
   
   ;VIDEO DISPLAY
   For count=1 To 10
    If FindChild(world,"Screen"+Dig$(count,10))>0
     ;change image
	 randy=Rnd(0,400)
	 If randy=<2 Then videoScreen(count)=Rnd(0,5)
	 If randy=3 Then videoScreen(count)=6  
	 ;apply to screen
     If videoScreen(count)<>videoOldScreen(count)
      EntityTexture FindChild(world,"Screen"+Dig$(count,10)),tVideo(videoScreen(count)),0,1
      If videoScreen(count)=5 Or videoScreen(count)=6
       EntityTexture FindChild(world,"Screen"+Dig$(count,10)),tVideoOverlay,0,2
      Else
       EntityTexture FindChild(world,"Screen"+Dig$(count,10)),tMouth(0),0,2
      EndIf
      videoOldScreen(count)=videoScreen(count)
     EndIf
     ;shake noise
     randy=Rnd(0,4)
     If randy=0 And videoScreen(count)=0 Then PositionTexture tVideo(0),1,Rnd(0.0,2.0)
    EndIf
   Next

   ;ATMOSPHERE
   ManageAtmos()
   ;If KeyDown(68) Then HideEntity world

  ;ppppppppppppppppppppp END OF PAUSE LOOP pppppppppppppppppppppppp
  EndIf

  ;CAMERA
  Camera() 

 ;UPDATE WORLD
 If matchPause=0 Then UpdateWorld
 Next

 ;ANIMATION OVERRIDE
 If matchPause=0
  For cyc=1 To no_plays
   ;blocking movement
   If Grounded(cyc)=0 And GetPunch(cyc)=0
    limb=FindChild(p(cyc),"Body")
    RotateEntity limb,EntityPitch(limb)+pBlockXA#(cyc),EntityYaw(limb),EntityRoll(limb)+pBlockZA#(cyc) 
   EndIf
   ;aimed punches
   If GetPunch(cyc)>0 And pFoc(cyc)>0 And matchPause=0
    limb=FindChild(p(cyc),"Body")
    offset#=(EntityY(limb,1)-EntityY(FindChild(p(pFoc(cyc)),"Body"),1))*2
    If Right$(punchName$(charPunch(pChar(cyc),GetPunch(cyc))),8)="Uppercut"
     If offset#<0 Then offset#=0
    EndIf
    If charPunch(pChar(cyc),GetPunch(cyc))=87 Or charPunch(pChar(cyc),GetPunch(cyc))=88 Or charPunch(pChar(cyc),GetPunch(cyc))=97 Or charPunch(pChar(cyc),GetPunch(cyc))=98
     If offset#>0 Then offset#=0
    EndIf
    If offset#<-10 Then offset#=-10
    If offset#>10 Then offset#=10
    RotateEntity limb,EntityPitch(limb)+offset#,EntityYaw(limb),EntityRoll(limb)
   EndIf
   ;hugging offset
   If pAnim(cyc)=150
    limb=FindChild(p(cyc),"Body")
    offset#=charHeight(pChar(cyc))-charHeight(pChar(pHugging(cyc)))
    RotateEntity limb,EntityPitch(limb)+offset#,EntityYaw(limb),EntityRoll(limb)
   EndIf
   ;pointed heads
   If HeadViable(cyc) And pFoc(cyc)>0 And pDizzyTim(cyc)=0
    PointHead(cyc,FindChild(p(pFoc(cyc)),"Head"))
   EndIf
  Next
 EndIf

 ;RENDER SCENE
 RenderWorld 1
 ;save shots for video
 If gotim>0
  CopyRect rX#(400)-256,rY#(275)-128,512,256,0,0,0,TextureBuffer(tVideo(5)) ;live feed
  randy=Rnd(0,500)
  If matchState=4 And matchTim>100 Then randy=99
  If randy=0 Or matchState=0
   CopyRect rX#(400)-256,rY#(275)-128,512,256,0,0,0,TextureBuffer(tVideo(6)) ;sporadic feed
   If game=1 Then GrabImage gPressPhoto,rX#(400),rY#(300) ;press photo
  EndIf
 EndIf
  
 ;POST-RENDER DETAILS
 For cyc=1 To no_plays
  ;clock true positions
  If matchPause=0
   move=charPunch(pChar(cyc),GetPunch(cyc))
   For depth=1 To 3
    If punchHand(move)=1 Then prefix$="L" Else prefix$="R"
    If depth=1 Then fist=FindChild(p(cyc),prefix$+"_Glove")
    If depth=2 Then fist=FindChild(p(cyc),prefix$+"_Hand")
    If depth=3 Then fist=FindChild(p(cyc),prefix$+"_Arm")
    pFistX#(cyc,depth)=EntityX(fist,1)
    pFistY#(cyc,depth)=EntityY(fist,1)
    pFistZ#(cyc,depth)=EntityZ(fist,1)
   Next
   pHeadX#(cyc)=EntityX(FindChild(p(cyc),"Head"),1)
   pHeadY#(cyc)=EntityY(FindChild(p(cyc),"Head"),1)
   pHeadZ#(cyc)=EntityZ(FindChild(p(cyc),"Head"),1)
  EndIf
  ;reset expressions
  ResetExpressions(cyc)
 Next

 ;DISPLAY
 ;name lines
 x=60 : y=580
 If matchState=1 And matchEnter>0 And pOutTim(matchEnter)=>2 And pOutTim(matchEnter)<350
  DrawNameLine(matchEnter,rX#(x),rY#(y)) 
 EndIf
 If matchState=4 And (matchTim<225 Or matchRounds=0)
  DrawNameLine(matchWinner,rX#(x),rY#(y))
 EndIf
 ;meters
 If matchState=>2
  DisplayMeters()
 EndIf
 ;scoring
 If matchRounds>0
  DisplayScores()
 EndIf
 ;camera
 If camTim>0
  x=rX#(762) : y=rY#(568)
  DrawImage gCamera,x,y
  If camName$(camType,camOption)=""
   SetFont font(4)
   OutlineStraight(camName$(camType,0),(x-38)-StringWidth(camName$(camType,0)),y,0,0,0,195,195,230)
  Else
   SetFont font(4)
   OutlineStraight(camName$(camType,0),(x-38)-StringWidth(camName$(camType,0)),y-10,0,0,0,195,195,230)
   SetFont font(3)
   OutlineStraight(camName$(camType,camOption),(x-38)-StringWidth(camName$(camType,camOption)),y+13,0,0,0,150,180,120)
  EndIf
 EndIf
 ;diagnostics
 ;SetFont font(1)
 ;Outline("X: "+pX#(1),100,150,0,0,0,255,255,255)
 ;Outline("Y: "+pY#(1),100,165,0,0,0,255,255,255)
 ;Outline("Z: "+pZ#(1),100,180,0,0,0,255,255,255) 
 ;mask shaky start
 If gotim=<0 Then MatchLoader("Please Wait","Finalizing World")

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;restore sound
Loader("Please Wait","Restoring Sound")
FreeTimer timer
FreeEntity camListener
StopChannel chCrowd
StopChannel chAtmos
FreeSound sAtmos
PlayTheme(-1)
;remove camera
Loader("Please Wait","Removing Camera")
FreeEntity cam
FreeEntity camPivot
FreeEntity dummy
;remove lights
For cyc=1 To no_lights
 Loader("Please Wait","Removing Lights") 
 FreeEntity light(cyc)
Next
FreeEntity lightPivot
;remove world
Loader("Please Wait","Removing Arena")
FreeEntity world
;removes ropes
Loader("Please Wait","Removing Ropes")
For cyc=1 To 4
 FreeEntity rope(cyc)
Next
;remove players
For cyc=1 To no_plays
 Loader("Please Wait","Removing Players") 
 FreeEntity p(cyc)
 For limb=1 To 50
  If pShadow(cyc,limb)>0
   FreeEntity pShadow(cyc,limb)
  EndIf 
 Next
Next
;remove temporary images
FreeImage gOpponent
For count=1 To 3
 FreeImage gPlayer(count)
Next
;remove particles
If optFX>0
 Loader("Please Wait","Removing Effects")
 For cyc=1 To no_particles
  FreeEntity part(cyc)
 Next
EndIf
;remove pools
If optGore=>2
 Loader("Please Wait","Removing Effects")  
 For cyc=1 To no_pools
  FreeEntity pool(cyc)  
 Next
EndIf
;process photo
If game=1
 Loader("Please Wait","Processing Photo")
 ResizeImage gPressPhoto,256,128
 SaveImage(gPressPhoto,"Graphics/Articles/Photo.bmp")
 FreeImage gPressPhoto
EndIf
;universal flush
ClearWorld 1,1,0
;restore resolution
ChangeResolution(optMenuRes,1)
;proceed
screen=1
If screenAgenda=11 And game=0
 cupResult(cupSlot,cupFoc(cupSlot))=matchWinner
 If cupFoc(cupSlot)>1 And cupResult(cupSlot,cupFoc(cupSlot))>0
  cupBracket(cupSlot,cupTargetBracket(cupFoc(cupSlot)),cupTargetSlot(cupFoc(cupSlot)))=cupBracket(cupSlot,cupFoc(cupSlot),cupResult(cupSlot,cupFoc(cupSlot))) 
  cupFoc(cupSlot)=0
 EndIf
 For cyc=1 To no_plays
  char=pChar(cyc)
  cupCharHealth(cupSlot,char)=Int(GetPercent#(pHealth(cyc),optLength*5000))
  For count=0 To 5
   If pInjured(cyc,count)>0
    cupCharInjured(cupSlot,char,count)=pInjured(cyc,count)*2
    cupCharHealth(cupSlot,char)=0
   EndIf 
  Next
 Next
 screen=15
EndIf
If game=1 Then screen=21
End Function

;-----------------------------------------------------------------
;////////////////////// RELATED FUNCTIONS ////////////////////////
;-----------------------------------------------------------------

;CROWD MANAGEMENT
Function ManageCrowd()
 ;fluctuate volume
 randy=Rnd(0,1000)
 If randy=<1 Then crowdVolTarget#=Rnd(0.5,1.0)
 If crowdVol#>crowdVolTarget# Then crowdVol#=crowdVol#-0.00025
 If crowdVol#<crowdVolTarget# Then crowdVol#=crowdVol#+0.00025
 If arenaType=1 Then attendance#=20+PercentOf#(40,arenaAttendance)
 If arenaType=>2 Then attendance#=25+PercentOf#(75,arenaAttendance)
 If arenaCrowd=0 Then attendance#=0
 ChannelVolume chCrowd,PercentOf#(crowdVol#,attendance#)
 If camZ#>400 Or camZ#<-400 Then ChannelVolume chCrowd,PercentOf#(crowdVol#,attendance#)/2 
 ;fluctuate pitch
 randy=Rnd(0,1000)
 If randy=0 Then crowdPitchTarget#=Rnd(40000,48000)
 If randy=1 Then crowdPitchTarget#=44000
 If crowdPitch#>crowdPitchTarget# Then crowdPitch#=crowdPitch#-5
 If crowdPitch#<crowdPitchTarget# Then crowdPitch#=crowdPitch#+5
 ChannelPitch chCrowd,crowdPitch#
 ;random boring chant
 randy=Rnd(0,10000)
 If randy=0 Then Pop(0,11,0.5)
 ;animate cut-out's
 If arenaCrowd>0 And (optCrowdAnim=1 Or KeyDown(66))
  For cyc=1 To 200
   If FindChild(world,"Crowd"+Dig$(cyc,100))>0
    randy=Rnd(0,8)
    If randy=0 Then crowdTY#(cyc)=crowdSource#(cyc)+Rnd(-1.0,1.0)
    If crowdY#(cyc)<crowdTY#(cyc) Then crowdY#(cyc)=crowdY#(cyc)+0.125
    If crowdY#(cyc)>crowdTY#(cyc) Then crowdY#(cyc)=crowdY#(cyc)-0.125
    If crowdY#(cyc)<crowdTY#(cyc)-0.075 Or crowdY#(cyc)>crowdTY#(cyc)+0.075
     limb=FindChild(world,"Crowd"+Dig$(cyc,100))
     PositionEntity limb,EntityX(limb),crowdY#(cyc),EntityZ(limb)
    EndIf
    If KeyDown(66) Then HideEntity FindChild(world,"Crowd"+Dig$(cyc,100))
   EndIf
  Next
 EndIf
End Function

;CROWD REACTION
Function Pop(cyc,sound,vol#)
 ;bind response to allegiance
 If cyc>0
  If sound=2 Or sound=3 Then sound=2+pHeel(cyc)
  If sound=4 Or sound=5 Then sound=4+pHeel(cyc) 
  If sound=6 Or sound=7 Then sound=6+pHeel(cyc)
 EndIf
 ;determine volume
 If vol#=0 Then vol#=Rnd(0.5,1.1) 
 If cyc>0 Then vol#=PercentOf#(vol#,pPopularity(cyc))
 If vol#>crowdVol# Then vol#=crowdVol#
 If arenaType=1 Then attendance#=20+PercentOf#(40,arenaAttendance)
 If arenaType=>2 Then attendance#=25+PercentOf#(75,arenaAttendance)
 If arenaCrowd=0 Then attendance#=0 
 vol#=PercentOf#(vol#,attendance#)
 If screen=50 And (camZ#>400 Or camZ#<-400) Then vol#=vol#/2 
 ;deliver sound
 If sound>1 And arenaCrowd>0
  SoundVolume sCrowd(sound),vol#
  EmitSound sCrowd(sound),cam
 EndIf
End Function

;SCORE ROUND
Function ScoreRound()
 roundWinStyle=0
 For cyc=1 To 2
  ;default score
  matchScore(cyc,0)=0
  matchScore(cyc,matchRound)=10
  If pLanded(cyc)=<pThrown(pRival(cyc))
   If pThrown(cyc)=>pLanded(pRival(cyc))
    If Int(GetPercent#(pLanded(cyc),pThrown(cyc)))<Int(GetPercent#(pLanded(pRival(cyc)),pThrown(pRival(cyc))))
     matchScore(cyc,matchRound)=matchScore(cyc,matchRound)-1
     roundWinStyle=2
    EndIf
   Else
    matchScore(cyc,matchRound)=matchScore(cyc,matchRound)-1
    roundWinStyle=1
   EndIf
  EndIf
  ;minus fouls
  matchScore(cyc,matchRound)=matchScore(cyc,matchRound)-pFalls(cyc)
  matchScore(cyc,matchRound)=matchScore(cyc,matchRound)-pFouls(cyc)
  ;match total
  For count=1 To matchRounds
   matchScore(cyc,0)=matchScore(cyc,0)+matchScore(cyc,count)
  Next
 Next
End Function

;ROUND CLAIM
Function RoundClaim(cyc)
 claim=0
 If pFalls(cyc)+pFouls(cyc)=<pFalls(pRival(cyc))+pFouls(pRival(cyc))
  rateA=Int(GetPercent#(pLanded(cyc),pThrown(cyc)))
  rateB=Int(GetPercent#(pLanded(pRival(cyc)),pThrown(pRival(cyc))))
  If rateA=>rateB-(rateB/8) And pThrown(cyc)>pLanded(pRival(cyc)) Then claim=1
  If pLanded(cyc)>pThrown(pRival(cyc))-(pThrown(pRival(cyc))/5) Then claim=1
 EndIf
 If pFalls(pRival(cyc))+pFouls(pRival(cyc))>pFalls(cyc)+pFouls(cyc) Then claim=1
 Return claim
End Function

;END MATCH
Function EndMatch(cyc)
 ;match status
 EmitSound sBell,cam
 matchState=4 : matchTim=0
 matchWinner=cyc : camFoc=cyc
 If cyc>0 Then camType=12 : camA#=CleanAngle#(pA#(camFoc))
 If cyc>0 And matchWinStyle=4 Then pFouls(pRival(cyc))=pFouls(pRival(cyc))+1
 ScoreRound()
 ;crowd reaction
 crowdVol#=1.0
 Pop(matchWinner,Rnd(2,9),1)
 Pop(matchWinner,Rnd(2,9),1)
 If matchWinner>0 Then PlayTheme(pChar(matchWinner))
 ;titles changes
 If screenAgenda=0 And cyc>0 And pChampion(pRival(cyc))>0 And pChampion(pRival(cyc))>pChampion(cyc)
  pChampion(cyc)=pChampion(pRival(cyc))
  pChampion(pRival(cyc))=0
 EndIf 
 ;reveal trophy
 If screenAgenda=11 And cupFoc(cupSlot)=1 And cyc>0
  HideEntity FindChild(world,"Trophy")
  ShowEntity FindChild(p(cyc),"Trophy")
  For limb=8 To 18
   EntityAlpha pLimb(cyc,limb),1
  Next
  For limb=21 To 31
   EntityAlpha pLimb(cyc,limb),1
  Next
  For limb=32 To 35
   EntityAlpha pLimb(cyc,limb),0
  Next
 EndIf
 ;human reaction
 ResetReactions()
 For v=1 To no_plays
  ApplyBelt(v,pChampion(v))
  If matchWinner>0 Then pFoc(v)=matchWinner : pAgenda(v)=0
  If pRole(v)=0 And pRecovered(v)=0
   randy=Rnd(0,pToughness(v))
   If randy=<5 Then pConcussed(v)=1
  EndIf
 Next
 If cyc=matchWinner Then pFoc(cyc)=0
End Function

;DRAW NAME LINE
Function DrawNameLine(cyc,x,y)
 ;logo
 DrawImage gLogo(3),x,y
 ;portrait
 char=pChar(cyc)
 If cyc>0
  If cyc=2 Then display=3 Else display=1
  reveal=(128-(PortraitHead#(char)*2))+20
  DrawImageRect gPlayer(display),x+4,(y-16)+(128-reveal),0,0,152,reveal
 EndIf
 If pChampion(cyc)>0 Then DrawImage gBelt(pChampion(cyc)),x,y-20
 ;coloured lines
 Color 100,0,0 : Rect x+55,y-14,400,3,0
 Color 235,75,45 : Line x+56,y-13,x+453,y-13
 Color 100,0,0 : Rect x+53,y+6,340,3,0
 Color 235,75,45 : Line x+54,y+7,x+393,y+7
 ;main text
 SetFont font(6)
 namer$=charName$(char)
 If matchState=4 And cyc>0 Then namer$=namer$+" Wins!"
 If matchState=4 And cyc=0 Then namer$="Nobody won this contest..."
 OutlineStraight(namer$,x+55,y-32,0,0,0,255,255,255) 
 ;manager line
 If cyc>0 And matchState=<3 And pManager(cyc)>0
  offset=StringWidth(charName$(char))
  SetFont font(2)
  OutlineStraight("w/ "+charName$(pChar(pManager(cyc))),(x+61)+offset,y-26,0,0,0,225,225,225) 
 EndIf
 ;secondary text
 SetFont font(2)
 namer$=""
 If matchState=4
  timing$=" in the "+textNumber$(matchRound)+" round"
  If matchRounds=0 And matchMins=0 Then timing$=" after "+matchSecs+" seconds"
  If matchRounds=0 And matchMins>0 Then timing$=" after "+matchMins+" minutes" 
  If matchWinner=0
   If matchWinStyle=0 Then namer$="The match was cancelled"+timing$
   If matchWinStyle=1 Then namer$="The final scores were tied at "+matchScore(1,0)
   If matchWinStyle=2 Or matchWinStyle=3 Then namer$="Both fighters were knocked out"+timing$
   If matchWinStyle=4 Then namer$="Both fighters were disqualified"+timing$
  Else
   If matchWinStyle=0 Then namer$="Won by forfeit"+timing$
   If matchWinStyle=1 Then namer$="Won by "+matchScore(matchWinner,0)+" points to "+matchScore(pRival(matchWinner),0)
   If matchWinStyle=2 And matchCriteria=0 Then namer$="Won by knock-down"+timing$
   If matchWinStyle=2 And matchCriteria>0 Then namer$="Won by technical knock-out"+timing$
   If matchWinStyle=3 Then namer$="Won by knock-out"+timing$
   If matchWinStyle=4 Then namer$="Won by disqualification"+timing$
  EndIf
 Else
  If cyc>0
   ranker$="#"+charRank(char)+" "+textClass$(charFed(char))
   If charRank(char)=1 Then ranker$=textClass$(charFed(char))+" Champion"
   namer$=ranker$+", "+charMatches(char)+" fights, "+GetWinRate(char)+"% wins"
  EndIf
 EndIf
 OutlineStraight(namer$,x+57,y-4,0,0,0,250,240,130)  
End Function

;DISPLAY METERS
Function DisplayMeters()
 ;clock
 y=28
 DrawImage gClock,rX#(400),rY#(y)
 SetFont font(5)
 Outline(matchMins+":"+Dig$(matchSecs,10),rX#(400),rY#(y)-6,0,0,0,255,255,255)
 SetFont font(1)
 If matchState=2 Then namer$="ROUND "+matchRound+"/"+matchRounds
 If matchState=3 Then namer$="ROUND "+matchRound+" REST" 
 If matchRounds=0 Then namer$="NO ROUNDS"
 If matchState=4 Then namer$="FIGHT OVER"
 If matchState=5 Then namer$="SCORING FIGHT"
 If matchPause=1 Then namer$="PAUSED"
 Outline(namer$,rX#(400),rY#(y)+26,0,0,0,255,255,255)
 ;left meter
 x=207 : y=32
 DisplayPortrait(1,rX#(x)-172,rY#(y)+11)
 SetFont font(3)
 OutlineStraight(charName$(pChar(1)),rX#(x)-136,rY#(y)+36,0,0,0,255,255,255)
 DrawImage gMeter(1),rX#(x),rY#(y)
 meter=PercentOf#(272,GetPercent#(pShowHP(1),500*optLength))
 If FindInjury(1)>0 Then shower=3 Else shower=1
 DrawImageRect gHealth(shower),rX#(x)+(272-meter),rY#(y),272-meter,0,meter,51
 meter=PercentOf#(159,GetPercent#(pShowHeat(1),100))
 DrawImageRect gHeat(1),rX#(x)+56,rY#(y),0,0,meter,51
 If pSpecial(1)>0 And pSpecialFlash(1)>5 Then DrawImageRect gSpecial(1),rX#(x)+56,rY#(y),0,0,meter,51
 ;right meter
 x=593 : y=32
 DisplayPortrait(2,rX#(x)+172,rY#(y)+11)
 SetFont font(3)
 namer$=charName$(pChar(2))
 OutlineStraight(namer$,(rX#(x)+136)-StringWidth(namer$),rY#(y)+36,0,0,0,255,255,255)
 DrawImage gMeter(2),rX#(x),rY#(y)
 meter=PercentOf#(272,GetPercent#(pShowHP(2),500*optLength))
 If FindInjury(2)>0 Then shower=4 Else shower=2
 DrawImageRect gHealth(shower),rX#(x),rY#(y),0,0,meter,51
 meter=PercentOf#(159,GetPercent#(pShowHeat(2),100))
 DrawImageRect gHeat(2),(rX#(x)-57)+(159-meter),rY#(y),159-meter,0,meter,51
 If pSpecial(2)>0 And pSpecialFlash(2)>5 Then DrawImageRect gSpecial(2),(rX#(x)-57)+(159-meter),rY#(y),159-meter,0,meter,51
End Function

;DISPLAY PORTRAIT
Function DisplayPortrait(cyc,x,y)
 ;base portrait
 DrawImage gPortraitBase,x,y
 DrawImageRect gPlayer(cyc),x+50,(y+128)-31,51,(128-(PortraitHead#(pChar(cyc))*2))-32,53,63
 DrawImage gPortraitBorder,x,y
 ;10-count & falls
 If matchState=2
  If CountViable(cyc) Or pCount(cyc)>0 Then DrawImage gBlackout,x,y
  If matchCriteria=2 And Grounded(cyc) And pFalls(cyc)>0
   SetFont font(1)
   Outline(Upper$(textNumber$(pFalls(cyc)))+" FALL",x,y+34,0,0,0,200,200,200)
  EndIf
  If pCount(cyc)>0
   If matchCountTim<50
    SetFont font(7)
    Outline(pCount(cyc),x,y,0,0,0,255,240,100)
   Else
    SetFont font(6)
    Outline(pCount(cyc),x,y,0,0,0,255,255,255)
   EndIf
  EndIf
 EndIf
 ;loser descriptions
 If matchState=4 And matchWinner>0 And cyc<>matchWinner
  DrawImage gBlackout,x,y
  If matchWinStyle=<1 Or matchWinStyle=>4 Then DrawImage gLoser(1),x,y
  If matchWinStyle=2 Then DrawImage gLoser(2),x,y
  If matchWinStyle=3 Then DrawImage gLoser(3),x,y
 EndIf
 ;decorate winner
 If matchState=4 And cyc=matchWinner 
  DrawImage gCrown,x,y-34
  SetFont font(1)
  Outline("WINNER!",x,y+34,0,0,0,255,Rnd(175,225),100)
 EndIf
End Function

;DISPLAY SCORES
Function DisplayScores()
 If matchState=3 And matchTim>100 
  ;P1 breakdown
  SetFont font(3)
  cyc=1 : x=rX#(207)-197 : y=rY#(32)+66
  If matchTim>120
   OutlineStraight("Punches Thrown",x,y,0,0,0,120,130,180) : OutlineStraight("=",x+137,y+1,0,0,0,250,230,100)
   r=255 : g=255 : b=255
   If roundWinStyle=1 And pThrown(cyc)<pLanded(pRival(cyc)) Then r=220 : g=100 : b=100
   OutlineStraight(pThrown(cyc),x+151,y,0,0,0,r,g,b) : y=y+22
  EndIf
  If matchTim>130
   OutlineStraight("Punches Landed",x,y,0,0,0,120,130,180) : OutlineStraight("=",x+133,y+1,0,0,0,250,230,100)
   r=255 : g=255 : b=255
   If roundWinStyle=1 And pLanded(cyc)>pThrown(pRival(cyc)) Then r=100 : g=220 : b=100
   OutlineStraight(pLanded(cyc),x+148,y,0,0,0,r,g,b) : y=y+22
  EndIf
  If matchTim>140
   OutlineStraight("Hit Rate",x,y,0,0,0,120,130,180) : OutlineStraight("=",x+71,y+1,0,0,0,250,230,100)
   r=255 : g=255 : b=255
   If roundWinStyle=2 And Int(GetPercent#(pLanded(cyc),pThrown(cyc)))>Int(GetPercent#(pLanded(pRival(cyc)),pThrown(pRival(cyc)))) Then r=100 : g=220 : b=100
   If roundWinStyle=2 And Int(GetPercent#(pLanded(cyc),pThrown(cyc)))<Int(GetPercent#(pLanded(pRival(cyc)),pThrown(pRival(cyc)))) Then r=220 : g=100 : b=100
   OutlineStraight(Int(GetPercent#(pLanded(cyc),pThrown(cyc)))+"%",x+87,y,0,0,0,r,g,b) : y=y+20
  EndIf
  If matchTim>150 Then DrawLine(x,y,x+150,y,250,230,100) : y=y+20
  If matchTim>160
   OutlineStraight("Falls",x,y,0,0,0,120,130,180) : OutlineStraight("=",x+41,y+1,0,0,0,250,230,100)
   If pFalls(cyc)=0 Then OutlineStraight(pFalls(cyc),x+57,y,0,0,0,255,255,255) : y=y+22
   If pFalls(cyc)>0 Then OutlineStraight(pFalls(cyc),x+57,y,0,0,0,220,100,100) : y=y+22
  EndIf
  If matchTim>170
   OutlineStraight("Fouls",x,y,0,0,0,120,130,180) : OutlineStraight("=",x+46,y+1,0,0,0,250,230,100)
   If pFouls(cyc)=0 Then OutlineStraight(pFouls(cyc),x+62,y,0,0,0,255,255,255) : y=y+20
   If pFouls(cyc)>0 Then OutlineStraight(-pFouls(cyc),x+62,y,0,0,0,220,100,100) : y=y+20
  EndIf
  If matchTim>180 Then DrawLine(x,y,x+120,y,250,230,100) : y=y+20
  If matchTim>190
   OutlineStraight("Score",x,y,0,0,0,120,130,180) : OutlineStraight("=",x+50,y+1,0,0,0,250,230,100)
   r=255 : g=255 : b=255
   OutlineStraight(matchScore(cyc,matchRound)+"/10",x+65,y,0,0,0,r,g,b)
  EndIf
  ;P2 breakdown
  SetFont font(3)
  cyc=2 : x=rX#(593)+197 : y=rY#(32)+66
  If matchTim>120
   stringer=StringWidth(pThrown(cyc))
   OutlineStraight("Punches Thrown",(x-stringer)-151,y,0,0,0,120,130,180) : OutlineStraight("=",(x-stringer)-14,y+1,0,0,0,250,230,100)
   r=255 : g=255 : b=255
   If roundWinStyle=1 And pThrown(cyc)<pLanded(pRival(cyc)) Then r=220 : g=100 : b=100
   OutlineStraight(pThrown(cyc),(x-stringer),y,0,0,0,r,g,b) : y=y+22
  EndIf
  If matchTim>130
   stringer=StringWidth(pLanded(cyc))
   OutlineStraight("Punches Landed",(x-stringer)-148,y,0,0,0,120,130,180) : OutlineStraight("=",(x-stringer)-14,y+1,0,0,0,250,230,100)
   r=255 : g=255 : b=255
   If roundWinStyle=1 And pLanded(cyc)>pThrown(pRival(cyc)) Then r=100 : g=220 : b=100
   OutlineStraight(pLanded(cyc),(x-stringer),y,0,0,0,r,g,b) : y=y+22
  EndIf
  If matchTim>140
   stringer=StringWidth(Int(GetPercent#(pLanded(cyc),pThrown(cyc)))+"%")
   OutlineStraight("Hit Rate",(x-stringer)-87,y,0,0,0,120,130,180) : OutlineStraight("=",(x-stringer)-14,y+1,0,0,0,250,230,100)
   r=255 : g=255 : b=255
   If roundWinStyle=2 And Int(GetPercent#(pLanded(cyc),pThrown(cyc)))>Int(GetPercent#(pLanded(pRival(cyc)),pThrown(pRival(cyc)))) Then r=100 : g=220 : b=100
   If roundWinStyle=2 And Int(GetPercent#(pLanded(cyc),pThrown(cyc)))<Int(GetPercent#(pLanded(pRival(cyc)),pThrown(pRival(cyc)))) Then r=220 : g=100 : b=100
   OutlineStraight(Int(GetPercent#(pLanded(cyc),pThrown(cyc)))+"%",(x-stringer),y,0,0,0,r,g,b) : y=y+20
  EndIf
  If matchTim>150 Then DrawLine(x,y,x-150,y,250,230,100) : y=y+20
  If matchTim>160
   If pFalls(cyc)>0 Then stringer=StringWidth(-pFalls(cyc)) Else stringer=StringWidth(pFalls(cyc))
   OutlineStraight("Falls",(x-stringer)-57,y,0,0,0,120,130,180) : OutlineStraight("=",(x-stringer)-14,y+1,0,0,0,250,230,100)
   If pFalls(cyc)=0 Then OutlineStraight(pFalls(cyc),(x-stringer),y,0,0,0,255,255,255) : y=y+22
   If pFalls(cyc)>0 Then OutlineStraight(pFalls(cyc),(x-stringer),y,0,0,0,220,100,100) : y=y+22
  EndIf
  If matchTim>170
   If pFouls(cyc)>0 Then stringer=StringWidth(-pFouls(cyc)) Else stringer=StringWidth(pFouls(cyc))
   OutlineStraight("Fouls",(x-stringer)-62,y,0,0,0,120,130,180) : OutlineStraight("=",(x-stringer)-14,y+1,0,0,0,250,230,100)
   If pFouls(cyc)=0 Then OutlineStraight(pFouls(cyc),(x-stringer),y,0,0,0,255,255,255) : y=y+20
   If pFouls(cyc)>0 Then OutlineStraight(-pFouls(cyc),(x-stringer),y,0,0,0,220,100,100) : y=y+20
  EndIf
  If matchTim>180 Then DrawLine(x,y,x-120,y,250,230,100) : y=y+20
  If matchTim>190
   stringer=StringWidth(matchScore(cyc,matchRound)+"/10")
   OutlineStraight("Score",(x-stringer)-65,y,0,0,0,120,130,180) : OutlineStraight("=",(x-stringer)-14,y+1,0,0,0,250,230,100)
   r=255 : g=255 : b=255
   OutlineStraight(matchScore(cyc,matchRound)+"/10",(x-stringer),y,0,0,0,r,g,b)
  EndIf
 EndIf
 ;score card
 If (matchState=3 And matchTim>200) Or (matchState=4 And matchRounds>0 And matchTim>250)
  x=rX#(85) : y=rY#(550)
  DrawImage gScore(1),x,y
  SqueezeFont(charName$(pChar(1)),140,3)
  Outline(charName$(pChar(1)),x,y,0,0,0,255,255,155)
  DrawImage gScore(1),x,y+28
  SqueezeFont(charName$(pChar(2)),140,3)
  Outline(charName$(pChar(2)),x,y+28,0,0,0,255,255,155)
  x=x+87
  For round=1 To matchRounds
   DrawImage gScore(2),x,y-28
   Outline(round,x,y-28,0,0,0,255,220,100)
   DrawImage gScore(3),x,y
   If matchRound=>round Then Outline(matchScore(1,round),x,y,0,0,0,255,255,255)
   DrawImage gScore(3),x,y+28
   If matchRound=>round Then Outline(matchScore(2,round),x,y+28,0,0,0,255,255,255)
   x=x+28
  Next
  x=x+15
  DrawImage gScore(4),x,y
  Outline(matchScore(1,0),x,y,0,0,0,255,220,100)
  DrawImage gScore(4),x,y+28
  Outline(matchScore(2,0),x,y+28,0,0,0,255,220,100)
 EndIf
End Function