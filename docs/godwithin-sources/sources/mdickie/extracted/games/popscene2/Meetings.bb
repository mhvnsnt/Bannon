;//////////////////////////////////////////////////////////////////////////////
;----------------------------- POPSCENE 2: MEETINGS ---------------------------
;//////////////////////////////////////////////////////////////////////////////

;----------------------------------------------------------------
;////////////////////// RISK LABEL MEETINGS /////////////////////
;----------------------------------------------------------------
Function RiskLabelMeetings()
 ;reset by default
 fed=charFed(gamChar) : negChar=fedBooker(fed)
 negTopic=0 : negSetting=1
 ;media opportunities
 If CountSongs(gamAlbum)>0
  chance=(110-AveragePopularity(gamChar))+(110-AverageReputation(gamChar))
  If charFed(gamChar)=5 Then chance=chance*2
  randy=Rnd(0,chance)
  If randy=0 Then negTopic=14 ;sell song to commercial
  If randy=1 Then negTopic=15 ;sell song to movie
  If randy=2 Then negTopic=19 ;DVD offer
  If randy=3 Then negTopic=20 ;clothing line offer
  If randy=4 Then negTopic=21 ;appear in movie 
 EndIf
 ;random suggestions
 randy=Rnd(0,30)
 If randy=<1 And NearestBooking()>0 Then negTopic=12 ;charity event
 ;mission assignments
 If gamMission=0 And gamDate=<41 And charExperience(gamChar,fed)>4
  randy=Rnd(0,50)
  If fed=<4
   If randy=>1 And randy=<2 And AveragePopularity(gamChar)<75 Then negTopic=101 ;improve popularity
   If randy=>3 And randy=<4 And AverageReputation(gamChar)<75 Then negTopic=102 ;improve reputation
   If randy=5 And AverageAttitude(gamChar)<75 Then negTopic=103 ;improve attitude
   If randy=6 And AverageHappiness(gamChar)<75 Then negTopic=104 ;improve happiness
   If randy=7 And AverageProduce(gamChar)<75 Then negTopic=105 ;improve production
   If randy=8 And AverageWriting(gamChar)<75 Then negTopic=106 ;improve writing
   If randy=9 And AveragePerform(gamChar)<75 Then negTopic=107 ;improve performance
   If randy=10 And AverageTalent(gamChar)<75 Then negTopic=108 ;improve talent
   If randy=11 And gamBank<1000000 Then negTopic=109 ;improve bank balance
   If randy=12 And BandSize(gamChar)<5 Then negTopic=112 ;acquire artist
   If randy=13
    For count=1 To 5
     char=charRoster(gamChar,count)
     If char>0 And char<>gamChar And charContract(char)=<4 Then negTopic=113 ;remove artist
    Next
   EndIf
  EndIf
  If albumState(gamAlbum)<2
   If randy=14 And CountSongs(gamAlbum)<10 Then negTopic=114 ;produce more tracks
   If randy=15 And BestSong(gamAlbum,1)<5 And CountSongs(gamAlbum)<10 Then negTopic=115 ;produce entertaining track
   If randy=16 And BestSong(gamAlbum,2)<5 And CountSongs(gamAlbum)<10 Then negTopic=116 ;produce artistic track
   If (randy=17 And CountSingles(gamAlbum)=0 And CountSongs(gamAlbum)>0) Or (randy=18 And CountSingles(gamAlbum)=<1 And CountSongs(gamAlbum)>1)
    negTopic=117 ;single release deadline
   EndIf
   If randy=19 And CountSongs(gamAlbum)=>4 Then negTopic=118 ;album release deadline
  EndIf
  If randy=>20 And randy=<25 And fed=5 And charExperience(gamChar,fed)>12 Then negTopic=111 ;get a deal!
  If gamBank<0 Then negTopic=110 ;get out of debt!
 EndIf
 ;tribute suggestion
 If gamFatality>0 And NearestBooking()>0 Then negTopic=11
 gamFatality=0
 ;mission completions
 If gamMission=1
  If AveragePopularity(gamChar)=>gamTarget Then negTopic=120 ;improved popularity
 EndIf
 If gamMission=2
  If AverageReputation(gamChar)=>gamTarget Then negTopic=120 ;improved reputation
 EndIf
 If gamMission=3
  If AverageAttitude(gamChar)=>gamTarget Then negTopic=120 ;improved attitude
 EndIf
 If gamMission=4
  If AverageHappiness(gamChar)=>gamTarget Then negTopic=120 ;improved happiness
 EndIf
 If gamMission=5
  If AverageProduce(gamChar)=>gamTarget Then negTopic=120 ;improved produce
 EndIf
 If gamMission=6
  If AverageWriting(gamChar)=>gamTarget Then negTopic=120 ;improved writing
 EndIf
 If gamMission=7
  If AveragePerform(gamChar)=>gamTarget Then negTopic=120 ;improved perform
 EndIf
 If gamMission=8
  If AverageTalent(gamChar)=>gamTarget Then negTopic=120 ;improved talent
 EndIf
 If gamMission=9 And gamBank=>gamTarget Then negTopic=121 ;improved bank balance
 If gamMission=10 And gamBank=>0 Then negTopic=121 ;got out of debt
 If gamMission=11 And charFed(gamChar)=<4 Then negTopic=120 ;got a deal
 If gamMission=12
  If charBand(gamTarget)=gamChar Then negTopic=120 ;acquired artist
 EndIf
 If gamMission=13
  If charBand(gamTarget)<>gamChar Then negTopic=120 ;removed artist
 EndIf
 If gamMission=14
  If CountSongs(gamMissionAlbum)=>gamTarget Then negTopic=120 ;produced more tracks
 EndIf
 If gamMission=15
  If BestSong(gamMissionAlbum,1)=>5 Then negTopic=120 ;produced entertaining track
 EndIf
 If gamMission=16
  If BestSong(gamMissionAlbum,2)=>5 Then negTopic=120 ;produced artistic track
 EndIf
 If gamMission=17
  If CountSingles(gamMissionAlbum)=>gamTarget Or albumState(gamMissionAlbum)=2 Then negTopic=120 ;released single
 EndIf
 If gamMission=18 And albumState(gamMissionAlbum)=2 Then negTopic=120 ;released album
 ;mission failure
 If gamMission>0 And gamDate=>gamDeadline And negTopic<120
  If fed=5 Then negTopic=131 Else negTopic=130
 EndIf
 ;execute
 If negTopic>0 And negChar>0 And screen<>25 And screen<>50 Then screen=53 : Meeting() 
End Function

;----------------------------------------------------------------
;///////////////////// RISK BAND MEETINGS ///////////////////////
;----------------------------------------------------------------
Function RiskBandMeetings()
 fed=charFed(gamChar) 
 For count=1 To 5
  negTopic=0 : negChar=charRoster(gamChar,count)
  If negChar<>gamChar And charVacant(negChar)=0
   ;random suggestions
   randy=Rnd(0,100)
   If randy=0 And charEyes(gamChar)<3 Then negTopic=2 ;raise tone
   If randy=1 And charEyes(gamChar)>1 Then negTopic=3 ;lower tone
   If randy=2 And charAgreement(negChar,2)=0 Then negTopic=5 ;change costume
   If randy=3 And charAgreement(gamChar,2)=0 Then negTopic=13 ;synchronize costumes
   If randy=4 And charAgreement(negChar,3)=0 Then negTopic=6 ;change hairstyle
   If randy=5 And gamAgreement(2)=0 Then negTopic=7 ;change band name
   If randy=6 And albumState(gamAlbum)<2 And gamAgreement(3)=0 Then negTopic=9 ;change album name
   If randy=7 And albumState(gamAlbum)<2 And CountSongs(gamAlbum)>0 Then negTopic=10 ;change song name
   If randy=8 And albumState(gamAlbum)<2 And CountSongs(gamAlbum)<10 Then negTopic=18 ;ask to write song
   If randy=9 And charAgreement(negChar,7)=0 Then negTopic=22 ;change role
   If randy=10 And charRole(negChar)>0 And charAgreement(negChar,8)=0 Then negTopic=23 ;swap positions
   If randy=11 And gamAgreement(4)=0 Then negTopic=24 ;change formation
   If randy=12 And BandSize(gamChar)<5 And fedSize(fed)<optRosterLim Then negTopic=25 ;hire friend
   ;dissent 
   chance=(charAttitude(negChar)-25)+(charHappiness(negChar)-25)
   randy=Rnd(0,chance)
   If randy=0 And charVacant(negChar)=0 And charExperience(negChar,0)>4 Then negTopic=4 ;ask for a break
   If randy=1 And charContract(negChar)>1 And charExperience(negChar,0)>4 Then negTopic=28 ;ask for a release
   If randy=2 And gamBank>0 Then negTopic=29 ;held up for money
   If randy=3 And BandSize(gamChar)>2 And charVacant(negChar)=0 Then negTopic=26 ;remove enemy
   If randy=4 And BandSize(gamChar)>2 And charVacant(negChar)=0 Then negTopic=27 ;send enemy home
   If randy=5
    If CountRelationships(gamChar,1)>5 Then negTopic=31 ;ask to give up friend 
   EndIf
   ;label invasion
   randy=Rnd(0,100)
   If randy=<1 And charFed(gamChar)=5 Then negTopic=8
  EndIf
  ;contract renewals
  If charContract(negChar)=0 And negChar<>gamChar Then negTopic=-1
  ;execute
  If negChar>0 And screen<>25 And screen<>50
   If negTopic>0 Then screen=53 : Meeting() 
   If negTopic=-1 Then negTopic=1 : screen=57 : RecruitMember() 
  EndIf
 Next
End Function

;---------------------------------------------------------------
;///////////////// LOAD MEETING SETTING ////////////////////////
;---------------------------------------------------------------
Function PrepareMeeting()
 ;CALCULATE CAST
 ResetTextures()
 For count=1 To optPlayLim
  pChar(count)=0
 Next
 no_plays=2
 pChar(1)=gamChar : pChar(2)=negChar
 negStar=1 : negVisitor=2
 ;recruitment reversal
 If screen=57 And negSetting=1
  If fed=charFed(gamChar)
   pChar(1)=negChar : pChar(2)=gamChar
   negStar=2 : negVisitor=1
  EndIf
  If negTopic=2 Then camFoc=negVisitor Else camFoc=negStar
 EndIf
 ;office entourage
 If negSetting=1 And optEntourage>0
  no_plays=6 : spot=2
  For cyc=1 To 5
   char=charRoster(gamChar,cyc)
   If char>0 And char<>gamChar And char<>negChar And charVacant(char)=0
    If spot=<3 Or optEntourage=2 Then spot=spot+1 : pChar(spot)=char
   EndIf
  Next
 EndIf
 ;label owner
 If screen=57 And negSetting=1 And charFed(negChar)<>charFed(gamChar)
  If fedBooker(charFed(negChar))>0 And fedBooker(charFed(negChar))<>negChar Then no_plays=7 : pChar(no_plays)=fedBooker(charFed(negChar))  
 EndIf
 ;court cast
 If screen=55 
  no_plays=5 : pChar(1)=gamChar : pChar(2)=negChar
  pChar(3)=fedBooker(charFed(pChar(1))) : pChar(4)=fedBooker(charFed(pChar(2)))
  pChar(5)=138 : camFoc=5
 EndIf
 ;LOCATION
 ;office locations
 If negSetting=>1 And negSetting=<5 
  world=LoadAnimMesh("World/Office/Office.3ds")
  tempLogo=LoadTexture("World/Videos/Label0"+charFed(pChar(2))+".JPG")
  EntityTexture FindChild(world,"Poster01"),tempLogo
  FreeTexture tempLogo
  EntityAlpha FindChild(world,"Window"),0.5 
  If negSetting=1 And camFoc=1 ;seated (aiming for guest)
   randy=Rnd(1,2)
   If randy=1 Then camX#=-80 : camY#=50 : camZ#=90
   If randy=2 Then camX#=100 : camY#=50 : camZ#=-80
  EndIf
  If negSetting=1 And camFoc=2 ;seated (aiming for host)
   randy=Rnd(1,2)
   If randy=1 Then camX#=-90 : camY#=50 : camZ#=-90
   If randy=2 Then camX#=90 : camY#=50 : camZ#=-90
  EndIf
  If negSetting=2 ;north east
   camX#=-80 : camY#=Rnd(25,50) : camZ#=-80
   meetX#=65 : meetY#=5 : meetZ#=80 : meetA#=135
  EndIf
  If negSetting=3 ;south east
   camX#=-90 : camY#=Rnd(10,50) : camZ#=90
   meetX#=60 : meetY#=5 : meetZ#=-70 : meetA#=45
  EndIf
  If negSetting=4 ;south west
   camX#=90 : camY#=Rnd(10,50) : camZ#=90
   meetX#=-55 : meetY#=5 : meetZ#=-60 : meetA#=315
  EndIf
  If negSetting=5 ;north west
   camX#=80 : camY#=Rnd(25,50) : camZ#=-80
   meetX#=-70 : meetY#=5 : meetZ#=80 : meetA#=225
  EndIf
  lightX#=0 : lightY#=65 : lightZ#=0
  arenaNorth#=110 : arenaSouth#=-110
  arenaWest#=-100 : arenaEast#=105
  arenaGround#=5 : arenaCeiling#=75
 EndIf
 ;studio locations
 If negSetting=>6 And negSetting=<10 
  world=LoadAnimMesh("World/Studio/Studio.3ds") 
  EntityAlpha FindChild(world,"Window01"),0.25
  If negSetting=6 ;seated
   randy=Rnd(1,2)
   If randy=1 Then camX#=-135 : camY#=Rnd(10,50) : camZ#=-150
   If randy=2 Then camX#=70 : camY#=Rnd(10,50) : camZ#=-145
   HideEntity FindChild(world,"Chair01")
   HideEntity FindChild(world,"Chair02")
   HideEntity FindChild(world,"Chair03")
  Else
   HideEntity FindChild(world,"Chair04")
   HideEntity FindChild(world,"Chair05")
  EndIf
  If negSetting=7 ;south west corner
   camX#=70 : camY#=Rnd(10,50) : camZ#=-90
   meetX#=-110 : meetY#=3 : meetZ#=-115 : meetA#=270
  EndIf
  If negSetting=8 ;south east corner
   camX#=-120 : camY#=Rnd(10,50) : camZ#=-80
   meetX#=45 : meetY#=3 : meetZ#=-125 : meetA#=90
  EndIf
  If negSetting=9 ;inside booth
   camX#=-70 : camY#=Rnd(10,50) : camZ#=-50
   meetX#=0 : meetY#=3 : meetZ#=0 : meetA#=180
  EndIf
  If negSetting=10 ;inside corner of booth
   camX#=40 : camY#=Rnd(10,50) : camZ#=55
   meetX#=-45 : meetY#=3 : meetZ#=-25 : meetA#=315
  EndIf
  lightX#=0 : lightY#=65 : lightZ#=0
  arenaNorth#=71 : arenaSouth#=-156
  arenaWest#=-175 : arenaEast#=83
  arenaGround#=25 : arenaCeiling#=84
 EndIf
 ;courtroom
 If negSetting=20
  world=LoadAnimMesh("World/Court/Court.3ds")
  For count=1 To 15
   EntityTexture FindChild(world,"Crowd"+Dig$(count,100)),tCrowd(Rnd(1,5))
  Next
  camX#=10 : camY#=35 : camZ#=-150 
  lightX#=0 : lightY#=70 : lightZ#=100
  arenaNorth#=160 : arenaSouth#=-270
  arenaWest#=-165 : arenaEast#=175
  arenaGround#=5 : arenaCeiling#=110
 EndIf
 ;universal scenery
 PrepareScenery()
 ;ATMOSPHERE
 ;camera
 cam=CreateCamera()
 CameraViewport cam,0,0,GraphicsWidth(),GraphicsHeight()
 CameraZoom cam,1.5 
 PositionEntity cam,camX#,camY#,camZ# 
 camType=10
 ;pivot
 dummy=CreatePivot()
 camPivot=CreatePivot()
 ;lighting
 AmbientLight 220,210,200
 light=CreateLight(1) 
 LightColor light,250,230,210
 PositionEntity light,lightX#,lightY#,lightZ#
 lightPivot=CreatePivot()
 PositionEntity lightPivot,lightX#+Rnd(-100,100),lightY#,lightZ#+Rnd(-110,110) 
 PointEntity light,lightPivot
 ;CHARACTERS
 ;office positions
 If negSetting=1
  pX#(1)=0 : pY#(1)=5 : pZ#(1)=-4 : pA#(1)=0 : pAnim(1)=Rnd(4,11)
  If pAnim(1)>9 Then pAnim(1)=9
  pX#(2)=0 : pY#(2)=5 : pZ#(2)=67 : pA#(2)=180 : pAnim(2)=Rnd(1,8)
  If gamChar=pChar(1)
   pX#(3)=10 : pY#(3)=5 : pZ#(3)=-23 : pA#(3)=15 : pAnim(3)=Rnd(10,13)
   pX#(4)=-10 : pY#(4)=5 : pZ#(4)=-23 : pA#(4)=345 : pAnim(4)=Rnd(10,13) 
   pX#(5)=20 : pY#(5)=5 : pZ#(5)=-8 : pA#(5)=45 : pAnim(5)=Rnd(10,13)
   pX#(6)=-20 : pY#(6)=5 : pZ#(6)=-8 : pA#(6)=315 : pAnim(6)=Rnd(10,13)
  Else
   pX#(3)=-10 : pY#(3)=5 : pZ#(3)=90 : pA#(3)=195 : pAnim(3)=Rnd(10,13)
   pX#(4)=10 : pY#(4)=5 : pZ#(4)=90 : pA#(4)=165 : pAnim(4)=Rnd(10,13) 
   pX#(5)=-20 : pY#(5)=5 : pZ#(5)=75 : pA#(5)=225 : pAnim(5)=Rnd(10,13)
   pX#(6)=20 : pY#(6)=5 : pZ#(6)=75 : pA#(6)=135 : pAnim(6)=Rnd(10,13)
  EndIf
  If negChar=pChar(1)
   pX#(7)=15 : pY#(7)=5 : pZ#(7)=-23 : pA#(7)=15 : pAnim(7)=Rnd(10,13)
  Else
   pX#(7)=-15 : pY#(7)=5 : pZ#(7)=90 : pA#(7)=195 : pAnim(7)=Rnd(10,13)
  EndIf
 EndIf
 ;studio seats
 If negSetting=6
  pX#(1)=-17 : pY#(1)=2 : pZ#(1)=-93 : pA#(1)=220 : pAnim(1)=Rnd(4,11)
  If pAnim(1)>9 Then pAnim(1)=9
  pX#(2)=13 : pY#(2)=2 : pZ#(2)=-93 : pA#(2)=140 : pAnim(2)=Rnd(4,11)
  If pAnim(2)>9 Then pAnim(2)=9
 EndIf
 ;standing positions
 If (negSetting=>2 And negSetting=<5) Or (negSetting=>7 And negSetting=<10)
  PositionEntity dummy,meetX#,meetY#,meetZ#
  RotateEntity dummy,0,meetA#,0
  MoveEntity dummy,12,0,0
  pX#(1)=EntityX(dummy) : pY#(1)=meetY# : pZ#(1)=EntityZ(dummy) : pA#(1)=meetA#+60 : pAnim(1)=Rnd(10,13)
  PositionEntity dummy,meetX#,meetY#,meetZ#
  RotateEntity dummy,0,meetA#,0
  MoveEntity dummy,-12,0,0
  pX#(2)=EntityX(dummy) : pY#(2)=meetY# : pZ#(2)=EntityZ(dummy) : pA#(2)=meetA#-60 : pAnim(2)=Rnd(10,13)
 EndIf
 ;court positions
 If negSetting=20
  pX#(1)=-45 : pY#(1)=2 : pZ#(1)=10 : pA#(1)=-15 : pAnim(1)=Rnd(10,13)
  pX#(2)=55 : pY#(2)=2 : pZ#(2)=10 : pA#(2)=15 : pAnim(2)=Rnd(10,13)
  pX#(3)=-65 : pY#(3)=2 : pZ#(3)=7 : pA#(3)=-40 : pAnim(3)=Rnd(10,13)
  pX#(4)=75 : pY#(4)=2 : pZ#(4)=7 : pA#(4)=40 : pAnim(4)=Rnd(10,13)
  pX#(5)=7 : pY#(5)=18 : pZ#(5)=127 : pA#(5)=180 : pAnim(5)=Rnd(1,8)
 EndIf
 ;load models
 For cyc=1 To no_plays
  If pChar(cyc)>0
   LoadMeeter(cyc,pChar(cyc))
  EndIf
 Next
 ;restore textures
 RestoreTextures()
 ;point camera at camfoc
 camPivX#=pX#(camFoc) : camPivY#=pY#(camFoc)+30 : camPivZ#=pZ#(camFoc)
 PositionEntity camPivot,camPivX#,camPivY#,camPivZ#
 pFoc(1)=2 : pFoc(2)=1
End Function

;---------------------------------------------------------------
;//////////////// LOAD MEETING CHARACTER ///////////////////////
;---------------------------------------------------------------
Function LoadMeeter(cyc,char)
 ;generate model
 p(cyc)=LoadAnimMesh("Characters/Models/Model"+Dig$(charBuild(char),10)+".3ds")
 ApplyCostume(cyc)
 RemoveInstruments(cyc)
 pEyes(cyc)=charEyes(pChar(cyc)) : pOldEyes(cyc)=-1
 pFoc(cyc)=0
 ;load sequences
 pSeq(cyc,1000)=LoadAnimSeq(p(cyc),"Characters/Animation/Female.3ds") 
 pSeq(cyc,1001)=LoadAnimSeq(p(cyc),"Characters/Animation/Vocals.3ds")
 pSeq(cyc,1002)=LoadAnimSeq(p(cyc),"Characters/Animation/Dancing.3ds")
 pSeq(cyc,1010)=LoadAnimSeq(p(cyc),"Characters/Animation/Gestures.3ds") 
 ;sitting animations
 pSeq(cyc,0)=ExtractAnimSeq(p(cyc),2090,2100,pSeq(cyc,1010)) ;dead!
 pSeq(cyc,1)=ExtractAnimSeq(p(cyc),1480,1520,pSeq(cyc,1010)) ;sitting at desk (hands spread)
 pSeq(cyc,2)=ExtractAnimSeq(p(cyc),2280,2320,pSeq(cyc,1010)) ;sitting at desk (hands overlapped)
 pSeq(cyc,3)=ExtractAnimSeq(p(cyc),2330,2370,pSeq(cyc,1010)) ;sitting at desk (hands clasped)
 pSeq(cyc,4)=ExtractAnimSeq(p(cyc),2180,2220,pSeq(cyc,1010)) ;sitting rubbing chin
 pSeq(cyc,5)=ExtractAnimSeq(p(cyc),2230,2270,pSeq(cyc,1010)) ;sitting arms folded
 pSeq(cyc,6)=ExtractAnimSeq(p(cyc),2480,2520,pSeq(cyc,1010)) ;sitting relaxed
 pSeq(cyc,7)=ExtractAnimSeq(p(cyc),2430,2470,pSeq(cyc,1010)) ;sitting hands behind head
 pSeq(cyc,8)=ExtractAnimSeq(p(cyc),2380,2420,pSeq(cyc,1010)) ;sitting arms on sides
 pSeq(cyc,9)=ExtractAnimSeq(p(cyc),1530,1570,pSeq(cyc,1010)) ;sitting cross-legged
 ;standing animations
 pSeq(cyc,10)=ExtractAnimSeq(p(cyc),490,530,pSeq(cyc,1002)) ;standing straight
 pSeq(cyc,11)=ExtractAnimSeq(p(cyc),2110,2170,pSeq(cyc,1010)) ;standing rubbing chin
 pSeq(cyc,12)=ExtractAnimSeq(p(cyc),160,220,pSeq(cyc,1002)) ;standing hands on hips
 pSeq(cyc,13)=ExtractAnimSeq(p(cyc),2020,2080,pSeq(cyc,1010)) ;standing folded arms
 pSeq(cyc,14)=ExtractAnimSeq(p(cyc),100,280,pSeq(cyc,1001)) ;court speech
 pSeq(cyc,20)=ExtractAnimSeq(p(cyc),70,110,pSeq(cyc,1010)) ;injured stance
 pSeq(cyc,21)=ExtractAnimSeq(p(cyc),135,175,pSeq(cyc,1000)) ;feminine
 If pAnim(cyc)<10 And charFed(char)=6 And char<>fedBooker(6) And char<>138 And char<>146 Then pAnim(cyc)=0
 If pAnim(cyc)=>10 And GetGender(pChar(cyc))=1 Then pAnim(cyc)=21
 Animate p(cyc),1,Rnd#(0.1,0.3),pSeq(cyc,pAnim(cyc)),0
 ;orientation
 PositionEntity p(cyc),pX#(cyc),pY#(cyc),pZ#(cyc)
 RotateEntity p(cyc),0,pA#(cyc),0
 scaler#=0.055+(GetPercent#(charHeight(char),24)/10000)
 If pAnim(cyc)<10 Then scaler#=0.06
 ScaleEntity p(cyc),scaler#,scaler#,scaler# 
 ;shadows
 LoadShadows(cyc)
End Function

;----------------------------------------------------------------------------
;//////////////////////// 53. MEETING PROCESS ///////////////////////////////
;----------------------------------------------------------------------------
Function Meeting()
;loading message
Loader("Please Wait","Meeting "+charName$(negChar))
ChannelVolume chTheme,0.5
;costume suggestion
If negTopic=5
 CopyChar(negChar,0)
 Repeat 
  idol=Rnd(1,no_chars)
 Until idol<>negChar
 charHatStyle(negChar)=charHatStyle(idol)
 charHat(negChar)=charHat(idol)
 charSpecs(negChar)=charSpecs(idol)
 charAccessory(negChar)=charAccessory(idol) 
 charInstrument(negChar)=Rnd(1,no_guitars)
 charBody(negChar)=charBody(idol)
 charArms(negChar)=charArms(idol)
 charShorts(negChar)=charShorts(idol)
 charLegs(negChar)=charLegs(idol)
 charShoes(negChar)=charShoes(idol)
 charBaggy(negChar)=charBaggy(idol)
EndIf
;hairstyle suggestion
If negTopic=6
 CopyChar(negChar,0)
 its=0
 Repeat 
  idol=Rnd(1,no_chars) : its=its+1
 Until (idol<>negChar And GetRace(idol)=GetRace(negChar)) Or its>1000
 charHair(negChar)=charHair(idol)
 charHatStyle(negChar)=0
 charHairStyle(negChar)=Rnd(0,no_hairstyles)
EndIf
;load setting
camFoc=2 : negSetting=Rnd(2,13)
If negSetting>10 Then negSetting=6
If negChar=fedBooker(charFed(negChar)) Or negTopic=32 Then fed=charFed(negChar) : negSetting=1 
PrepareMeeting()
;name suggestions
If negTopic=7 Then charBandName$(negChar)=textBandName$(Rnd(1,no_bandnames))
If negTopic=9 Then albumTitle$(0)=textSongTitle$(Rnd(1,no_songtitles))
If negTopic=10
 Repeat
  negVariable=Rnd(1,14)
 Until songState(gamAlbum,negVariable)>0
 songTitle$(0,negVariable)=textSongTitle$(Rnd(1,no_songtitles))
EndIf
;label invasion target
If negTopic=8 Then negVariable=Rnd(1,4)
;tribute/charity date
If negTopic=11 Or negTopic=12 Then negDate=NearestBooking()
;target song
If negTopic=>14 And negTopic=<16
 Repeat
  negVariable=Rnd(1,14)
 Until songState(gamAlbum,negVariable)>0
EndIf
;target role
If negTopic=22
 Repeat
  negVariable=Rnd(0,no_roles)
 Until negVariable<>charRole(negChar)
EndIf
;target position
If negTopic=23
 Repeat
  negVariable=Rnd(1,5)
 Until charRoster(gamChar,negVariable)>0 And charRoster(gamChar,negVariable)<>negChar
EndIf
;target formation
If negTopic=24
 Repeat
  negVariable=Rnd(0,no_formations)
 Until negVariable<>gamFormation
EndIf
;target friend to hire
If negTopic=25
 its=0
 Repeat
  negVariable=Rnd(1,no_chars) : its=its+1
 Until charBand(negVariable)<>gamChar And charFed(negVariable)=<5 And negVariable<>fedBooker(charFed(negVariable)) And (charRelationship(negChar,negVariable)>0 Or its>1000)
 ChangeRelationship(negChar,negVariable,1)
EndIf
;target enemy to remove
If negTopic=26 Or negTopic=27
 its=0
 Repeat
  negVariable=charRoster(gamChar,Rnd(1,5)) : its=its+1
 Until negVariable>0 And negVariable<>gamChar And negVariable<>negChar And (charRelationship(negChar,negVariable)<0 Or its>1000)
 ChangeRelationship(negChar,negVariable,-1)
EndIf
;target friend to give up
If negTopic=31
 its=0
 Repeat
  negVariable=Rnd(1,no_chars) : its=its+1
 Until charBand(negVariable)<>gamChar And charFed(negVariable)=<5 And (charRelationship(gamChar,negVariable)>0 Or its>1000)
 ChangeRelationship(gamChar,negVariable,1)
EndIf
;booking details
If negTopic=>33 And negTopic=<39
 Repeat
  negDate=gamDate+Rnd(1,4)
 Until gamSchedule(negDate)=0
 Repeat
  negVenue=Rnd(1,no_stages)
 Until negVenue<>1 And negVenue<>3 And negVenue<>4 And negVenue<>14 And negVenue<>18 And negVenue<>19 And negVenue<>20
 Repeat
  negSet=Rnd(1,5)
 Until negSet=<CountSongs(gamAlbum)
EndIf
;target artist for mission
If negTopic=112
 Repeat
  gamTarget=fedRoster(5,Rnd(1,fedSize(5)))
 Until gamTarget<>fedBooker(5)
EndIf
If negTopic=113
 Repeat
  gamTarget=charRoster(gamChar,Rnd(1,5))
 Until gamTarget>0 And gamTarget<>gamChar And charContract(gamTarget)=<4
EndIf
;reset situation
negStage=0 : negTim=0
negVerdict=0
;bribe amount
gamIncome(0)=0
negPayOff=gamBank/10
negPayOff=Rnd(negPayOff/2,negPayOff*2)
If negTopic=>14 And negTopic=<16 
 negPayOff=(songPop(gamAlbum,negVariable)*songPop(gamAlbum,negVariable))*songArt(gamAlbum,negVariable) ;song sale value
 negPayOff=negPayOff*1000
EndIf
If negTopic=17 Then negPayOff=(charProduce(negChar)*charWriting(negChar))*10 ;song buy value
If (negTopic=>19 And negTopic=<21) Or negTopic=32
 negPayOff=(AveragePopularity(gamChar)*AverageReputation(gamChar))*10 ;media fees
 If negTopic=21 Then negPayOff=negPayOff*2
EndIf
If negTopic=29 Then negPayOff=(charPopularity(negChar)*charReputation(negChar))*10 ;blackmail
negPayOff=RoundOff(negPayOff,1000)
If negPayOff<1000 Then negPayOff=1000
If negPayOff>1000000 Then negPayOff=1000000
If charFed(gamChar)=5 Then negPayOff=negPayOff/2
;frame rating
timer=CreateTimer(30)
;MAIN LOOP
foc=1 : oldfoc=foc : charged=0
go=0 : gotim=-20 : keytim=20
While go=0

 Cls
 frames=WaitTimer(timer)
 For framer=1 To frames
	
	;timers
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PORTAL 
    gotim=gotim+1
    If gotim>25 Then negTim=negTim+1 
    ;speed-ups
    If gotim>0 And negStage<>1 And negStage<>3 And keytim=0
	 If KeyDown(1) Or MouseDown(1) Then negTim=negTim+50 : keytim=5 ;: PlaySound sMenuBrowse
	EndIf
	
	;CHOICE CONFIRMATION
	If keytim=0 And negStage=1
	 ;proceed 
     If KeyDown(1) Or MouseDown(1)
	  PlaySound sMenuGo : keytim=20
	  negStage=2 : negTim=0
	  If foc=1 Then negVerdict=1
	  If foc=2 Or KeyDown(1) Then negVerdict=-1
	 EndIf
	EndIf
	
	;SPEAKING
	For cyc=1 To no_plays
	 If pChar(cyc)>0
	  ;facial expressions
	  RandomizeAnimation(cyc)
	  FacialExpressions(cyc)
	  ;shadows
	  For limb=1 To 50
       If pShadow(cyc,limb)>0
        RotateEntity pShadow(cyc,limb),90,EntityYaw(pLimb(cyc,limb),1),0
        PositionEntity pShadow(cyc,limb),EntityX(pLimb(cyc,limb),1),pY#(cyc)+0.4,EntityZ(pLimb(cyc,limb),1)
       EndIf
      Next
     EndIf 
	Next
	
	;CAMERA
	Camera()  
	
 UpdateWorld
 Next  
 ;animation override
 For cyc=1 To no_plays
  viable=1
  If negSetting=1
   If cyc=1 And pFoc(cyc)=2 Then viable=0
   If cyc=2 And pFoc(cyc)=1 Then viable=0
  EndIf
  If viable=1 And pFoc(cyc)>0 And pChar(cyc)>0 And pChar(pFoc(cyc))>0
   PointHead(cyc,FindChild(p(pFoc(cyc)),"Head"))
  EndIf
 Next

 RenderWorld 1

 ;DISPLAY
 DrawImage gLogo(2),rX#(400),rY#(60)
 ;reset expressions
 For cyc=1 To no_plays
  pSpeaking(cyc)=0
 Next
 ;reset subtitles
 lineA$="" : lineB$=""
 redLineA$="" : redLineB$=""
 greenLineA$="" : greenLineB$=""
 ;------------------------ TOPICS ----------------------------
 ;1. RETIREMENT CONFIRMATION
 If negTopic=1
  optionA$="Yes, retire..." : optionB$="No, keep working!"
  If negStage=0 And negTim>25 And negTim<325
   Speak(2,1,3)
   lineA$="Hey, "+charName$(gamChar)+", what's all this I hear about"
   lineB$="retirement?! Are you sure you want to call it a day?"
  EndIf
  If negStage=0 And negTim>325 Then camFoc=1
  If negStage=0 And negTim>350 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(2,1,1)
   lineA$="If that's what you want, I guess there's nothing left"
   lineB$="to say. Some people just haven't got what it takes..."
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(2,1,3)
   lineA$="Good, I hate to see people throwing away their careers!"
   lineB$="Remember, you've only ever failed when you give up..."
  EndIf
  If negStage=2 And negTim>375 Then go=1 
 EndIf
 ;2. ADOPT NICER TONE
 If negTopic=2
  optionA$="Yes, raise the tone!" : optionB$="No, stay the same..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(2,1,2)
   lineA$="Hi, "+charName$(gamChar)+". Sorry to bother you, but"
   lineB$="I'd like to make a suggestion about the group..."
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,1,3)
   lineA$="Why don't we adopt a more positive attitude towards our"
   lineB$="music? The fans will relate to us much better that way!"
  EndIf
  If negStage=0 And negTim>650 Then camFoc=1
  If negStage=0 And negTim>675 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(2,1,3)
   If charged=0
    For count=1 To 5
     char=charRoster(gamChar,count)
     charEyes(char)=3 : charAgreement(char,1)=4
     charPopularity(char)=charPopularity(char)+1
     charReputation(char)=charReputation(char)-1
     charAttitude(char)=charAttitude(char)+1
     charHappiness(char)=charHappiness(char)+1
    Next
    For song=1 To 14
     songTone(gamAlbum,song)=3
    Next
    gamAgreement(1)=4 : charged=1
   EndIf
   lineA$="Good, a few smiley faces is just what we need!"
   lineB$="There's nothing 'corny' about being happy..."
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(2,1,1)
   If charged=0 Then AdjustAttitude(gamChar,-1) : AdjustAttitude(negChar,1) : charged=1
   lineA$="Fine, let's carry on depressing our audiences!"
   lineB$="There's nothing 'cool' about being miserable..."
  EndIf
  If negStage=2 And negTim>375 Then go=1 
 EndIf
 ;3. ADOPT MEANER TONE
 If negTopic=3
  optionA$="Yes, lower the tone!" : optionB$="No, stay the same..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(2,1,2)
   lineA$="Hi, "+charName$(gamChar)+". Sorry to bother you, but"
   lineB$="I'd like to make a suggestion about the group..."
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,1,1)
   lineA$="Why don't we bring a bit of attitude to our music?"
   lineB$="Smiles don't get us any respect from the street!"
  EndIf
  If negStage=0 And negTim>650 Then camFoc=1
  If negStage=0 And negTim>675 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(2,1,3)
   If charged=0
    For count=1 To 5
     char=charRoster(gamChar,count)
     charEyes(char)=1 : charAgreement(char,1)=4
     charPopularity(char)=charPopularity(char)-1
     charReputation(char)=charReputation(char)+1
     charAttitude(char)=charAttitude(char)-1
     If char<>negChar Then charHappiness(char)=charHappiness(char)-1
     If char=negChar Then charHappiness(char)=charHappiness(char)+1
    Next
    For song=1 To 14
     songTone(gamAlbum,song)=1
    Next
    gamAgreement(1)=4 : charged=1
   EndIf
   lineA$="Cool! From now on, we'll be more aggressive!"
   lineB$="Let's show these punks that we mean business..."
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(2,1,1)
   If charged=0 Then AdjustAttitude(gamChar,-1) : AdjustAttitude(negChar,1) : charged=1
   lineA$="Fine, let's carry on being the laughing stock of the"
   lineB$="business! You've got no idea how stupid we look..."
  EndIf
  If negStage=2 And negTim>375 Then go=1 
 EndIf
 ;4. MEMBER ASKS FOR A BREAK
 If negTopic=4
  optionA$="Yes, take a break!" : optionB$="No, get to work..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(2,1,2)
   lineA$="Hi, "+charName$(gamChar)+". Sorry to bother you, but"
   lineB$="I'd like to talk about my work schedule..."
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,1,3)
   lineA$="I've got a lot going on right now and could really"
   lineB$="use a couple of weeks to get myself together?"
  EndIf
  If negStage=0 And negTim>650 Then camFoc=1
  If negStage=0 And negTim>675 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(2,1,3)
   If charged=0
    charVacant(negChar)=2
    charAttitude(negChar)=charAttitude(negChar)+PursueValue(charAttitude(negChar),100,0)
    charHappiness(negChar)=charHappiness(negChar)+PursueValue(charHappiness(negChar),100,0) 
    AdjustAttitude(gamChar,1) : charged=1
   EndIf
   lineA$="Thanks for understanding! Sorry to leave you like"
   lineB$="this, but at least I'll return better than ever..."
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(2,1,1)
   If charged=0 
    charAgreement(negChar,5)=1
    charAttitude(negChar)=charAttitude(negChar)+PursueValue(charAttitude(negChar),30,0)
    charHappiness(negChar)=charHappiness(negChar)+PursueValue(charHappiness(negChar),30,0) 
    AdjustAttitude(gamChar,-1) : charged=1
   EndIf
   lineA$="Fine, let's just carry on working ourselves into the"
   lineB$="ground! Don't blame me if my work starts to suffer..."
  EndIf
  If negStage=2 And negTim>375 Then go=1 
 EndIf
 ;5. MEMBER SUGGESTS COSTUME CHANGE
 If negTopic=5
  optionA$="Yes, change costume!" : optionB$="No, take it off..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(2,1,3)
   lineA$="Hey, "+charName$(gamChar)+", what do you think"
   lineB$="of this costume that I put together?"
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,1,3)
   lineA$="Shall I start dressing like this all the time?"
   lineB$="It could be just what I need to reinvent myself!"
  EndIf
  If negStage=0 And negTim>650 Then camFoc=1
  If negStage=0 And negTim>675 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(2,1,3)
   If charged=0  
    AdjustAttitude(gamChar,1) : AdjustAttitude(negChar,-1)
    charAgreement(negChar,2)=4 : charged=1
   EndIf
   lineA$="I'm glad you like it. Let's hope the fans do too!"
   lineB$="I can't wait to see how people react to my new look..."
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(2,1,1)
   If charged=0
    AdjustAttitude(gamChar,-1) : AdjustAttitude(negChar,1)
    CopyChar(0,negChar) : charged=1
   EndIf 
   lineA$="Well that shows what you know about fashion!"
   lineB$="Everybody will be dressing like this one day..."
  EndIf
  If negStage=2 And negTim>375 Then go=1 
 EndIf
 ;6. MEMBER SUGGESTS HAIRSTYLE CHANGE
 If negTopic=6
  optionA$="Yes, keep hairstyle!" : optionB$="No, change it back..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(2,1,3)
   lineA$="Hey,  "+charName$(gamChar)+", what do you think"
   lineB$="of this hairstyle that I put together?"
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,1,3)
   lineA$="Shall I start wearing it like this all the time?"
   lineB$="It could be just what I need to reinvent myself!"
  EndIf
  If negStage=0 And negTim>650 Then camFoc=1
  If negStage=0 And negTim>675 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(2,1,3)
   If charged=0  
    charHatStyle(negChar)=charHatStyle(0)
    AdjustAttitude(gamChar,1) : AdjustAttitude(negChar,-1)
    charAgreement(negChar,3)=4 : charged=1
   EndIf
   lineA$="I'm glad you like it. Let's hope the fans do too!"
   lineB$="I can't wait to see how people react to my new look..."
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(2,1,1)
   If charged=0
    AdjustAttitude(gamChar,-1) : AdjustAttitude(negChar,1)
    CopyChar(0,negChar) : charged=1
   EndIf 
   lineA$="Well you obviously don't know much about style!"
   lineB$="Everybody will be wearing it like this soon..."
  EndIf
  If negStage=2 And negTim>375 Then go=1 
 EndIf
 ;7. MEMBER SUGGESTS BAND NAME CHANGE
 If negTopic=7
  optionA$="Yes, change band name!" : optionB$="No, forget it..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(2,1,2)
   lineA$="Listen, I'm not sure '"+charBandName$(gamChar)+"'"
   lineB$="sums up what our act is really about!"
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,1,3)
   lineA$="How would you feel about changing it to something"
   lineB$="like '"+charBandName$(negChar)+"'? Doesn't that sound better?"
  EndIf
  If negStage=0 And negTim>650 Then camFoc=1
  If negStage=0 And negTim>675 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(2,1,3)
   If charged=0  
    charBandName$(gamChar)=charBandName$(negChar)
    AdjustAttitude(gamChar,1) : AdjustAttitude(negChar,-1)
    gamAgreement(2)=4 : charged=1
   EndIf
   lineA$="I'm glad you agree! I'm sure we'll have much more"
   lineB$="success under the identity of '"+charBandName$(negChar)+"'..."
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(2,1,1)
   If charged=0 Then AdjustAttitude(gamChar,-1) : AdjustAttitude(negChar,1) : charged=1 
   lineA$="We'll never be taken seriously with a name"
   lineB$="like '"+charBandName$(gamChar)+"'! We're a laughing stock..."
  EndIf
  If negStage=2 And negTim>375 Then go=1 
 EndIf
 ;8. LABEL INVASION!
 If negTopic=8
  optionA$="Yes, pursue a deal!" : optionB$="No thanks..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(2,1,3)
   lineA$="Hey, "+charName$(gamChar)+", a friend of mine works at"
   lineB$=fedName$(negVariable)+" and he can help us get a deal!"
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,1,3)
   lineA$="He could arrange for us to perform in front of"
   lineB$=charName$(fedBooker(negVariable))+" if we want the oppportunity?"
  EndIf
  If negStage=0 And negTim>650 Then camFoc=1
  If negStage=0 And negTim>675 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(2,1,3)
   If charged=0 Then AdjustAttitude(gamChar,-1) : AdjustAttitude(negChar,-1) : charged=1
   lineA$="This is what we've been waiting for! Let's barge"
   lineB$="into that office and demand the respect we deserve..."
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(2,1,1)
   If charged=0 Then AdjustAttitude(gamChar,1) : AdjustAttitude(negChar,1) : charged=1 
   lineA$="Come on, you don't get anywhere by playing it safe!"
   lineB$="You've got to get out there and make things happen..."
  EndIf
  If negStage=2 And negTim>375 Then go=1 
 EndIf
 ;9. MEMBER SUGGESTS PROJECT NAME CHANGE
 If negTopic=9
  optionA$="Yes, change album name!" : optionB$="No, forget it..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(2,1,2)
   lineA$="Listen, I'm not sure '"+albumTitle$(gamAlbum)+"'"
   lineB$="sums up what the album is really about!"
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,1,3)
   lineA$="How would you feel about changing it to something"
   lineB$="like '"+albumTitle$(0)+"'? Doesn't that sound better?"
  EndIf
  If negStage=0 And negTim>650 Then camFoc=1
  If negStage=0 And negTim>675 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(2,1,3)
   If charged=0  
    albumTitle$(gamAlbum)=albumTitle$(0)
    AdjustAttitude(gamChar,1) : AdjustAttitude(negChar,-1)
    gamAgreement(3)=1 : charged=1
   EndIf
   lineA$="I'm glad you agree! I'm sure we'll sell a lot more"
   lineB$="copies with a title like '"+albumTitle$(0)+"'..."
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(2,1,1)
   If charged=0 Then AdjustAttitude(gamChar,-1) : AdjustAttitude(negChar,1) : charged=1 
   lineA$="The project will never be taken seriously with a"
   lineB$="title like '"+albumTitle$(gamAlbum)+"'! We're wasting our time..."
  EndIf
  If negStage=2 And negTim>375 Then go=1 
 EndIf
 ;10. MEMBER SUGGESTS SONG NAME CHANGE
 If negTopic=10
  optionA$="Yes, change song name!" : optionB$="No, forget it..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(2,1,2)
   lineA$="Listen, I'm not sure '"+songTitle$(gamAlbum,negVariable)+"'"
   lineB$="sums up what the "+textNumber$(negVariable)+" track is really about!"
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,1,3)
   lineA$="How would you feel about changing it to something"
   lineB$="like '"+songTitle$(0,negVariable)+"'? Doesn't that sound better?"
  EndIf
  If negStage=0 And negTim>650 Then camFoc=1
  If negStage=0 And negTim>675 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(2,1,3)
   If charged=0  
    songTitle$(gamAlbum,negVariable)=songTitle$(0,negVariable)
    AdjustAttitude(gamChar,1) : AdjustAttitude(negChar,-1)
    gamAgreement(10+negVariable)=1 : charged=1
   EndIf
   lineA$="I'm glad you agree! I'm sure it'll get a better"
   lineB$="response with a title like '"+songTitle$(0,negVariable)+"'..."
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(2,1,1)
   If charged=0 Then AdjustAttitude(gamChar,-1) : AdjustAttitude(negChar,1) : charged=1 
   lineA$="The song will never be taken seriously with a"
   lineB$="title like '"+songTitle$(gamAlbum,negVariable)+"'! It's such a shame..."
  EndIf
  If negStage=2 And negTim>375 Then go=1 
 EndIf
 ;11. TRIBUTE SUGGESTION
 If negTopic=11
  optionA$="Yes, pay tribute!" : optionB$="No, forget it..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(2,1,2)
   lineA$="Hi, "+charName$(gamChar)+". I'm sure you heard about"
   lineB$="the tragic death of "+charName$(fedRoster(6,fedSize(6)))+"?"
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,1,3)
   lineA$="I notice you've got a show on the "+DescribeDate$(negDate,0)+"."
   lineB$="Why not turn it into a tribute to "+charName$(fedRoster(6,fedSize(6)))+"?"
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(2,1,3)
   lineA$="We'd have to donate the proceeds to a memorial fund,"
   lineB$="but it'd be a good opportunity to show our respect?"
  EndIf
  If negStage=0 And negTim>975 Then camFoc=1
  If negStage=0 And negTim>1000 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(2,1,3)
   If charged=0  
    charAttitude(gamChar)=charAttitude(gamChar)+1
    gamSchedule(negDate)=3 : charged=1
   EndIf
   lineA$="Good, that's very gracious of you!"
   lineB$="I'm sure you'll do "+charName$(fedRoster(6,fedSize(6)))+" proud..."
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(2,1,1)
   If charged=0 
    ProduceSound(0,sPopReact(1),0,0.5)
    charPopularity(gamChar)=charPopularity(gamChar)-1
    charReputation(gamChar)=charReputation(gamChar)-1
    charAttitude(gamChar)=charAttitude(gamChar)-1
    charHappiness(gamChar)=charHappiness(gamChar)-1
    charged=1 
   EndIf 
   lineA$="You DON'T want to pay tribute to a fellow musician?!"
   lineB$="This isn't going to play well with the public..."
  EndIf
  If negStage=2 And negTim>375 Then go=1 
 EndIf
 ;12. CHARITY SUGGESTION
 If negTopic=12
  optionA$="Yes, work for charity!" : optionB$="No, forget it..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(2,1,3)
   lineA$="Hey, "+charName$(gamChar)+", I notice you've"
   lineB$="got a show on the "+DescribeDate$(negDate,0)+"?"
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,1,3)
   lineA$="How would you feel about donating the proceeds to charity?"
   lineB$="It would be a good way of improving your reputation!"
  EndIf
  If negStage=0 And negTim>650 Then camFoc=1
  If negStage=0 And negTim>675 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(2,1,3)
   If charged=0  
    charAttitude(gamChar)=charAttitude(gamChar)+1
    gamSchedule(negDate)=2 : charged=1
   EndIf
   lineA$="Good, that's very gracious of you! There's"
   lineB$="more to this business than making money..."
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(2,1,1)
   If charged=0 
    ProduceSound(0,sPopReact(1),0,0.5)
    charPopularity(gamChar)=charPopularity(gamChar)-1
    charReputation(gamChar)=charReputation(gamChar)-1
    charAttitude(gamChar)=charAttitude(gamChar)-1
    charHappiness(gamChar)=charHappiness(gamChar)-1
    charged=1 
   EndIf 
   lineA$="You can't spare one night's takings for charity?!"
   lineB$="This isn't going to play well with the public..."
  EndIf
  If negStage=2 And negTim>375 Then go=1 
 EndIf
 ;13. MEMBER WANTS TO SYNCHRONIZE COSTUMES
 If negTopic=13
  optionA$="Yes, synchronize costumes!" : optionB$="No, forget it..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(2,1,1)
   lineA$="Hey, "+charName$(gamChar)+", I'm embarrassed by the"
   lineB$="way we dress! We don't look like a proper band..."
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,1,3)
   lineA$="How about if everybody copies what I'm wearing?"
   lineB$="Then we can present a united front out there!"
  EndIf
  If negStage=0 And negTim>650 Then camFoc=1
  If negStage=0 And negTim>675 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(2,1,3)
   If charged=0 
    For count=1 To 5
     char=charRoster(gamChar,count)
     If char<>negChar
      charHatStyle(char)=charHatStyle(negChar)
      charHat(char)=charHat(negChar)
      charSpecs(char)=charSpecs(negChar)
      charAccessory(char)=charAccessory(negChar) 
      charBody(char)=charBody(negChar)
      charArms(char)=charArms(negChar)
      charShorts(char)=charShorts(negChar)
      charLegs(char)=charLegs(negChar)
      charShoes(char)=charShoes(negChar)
      charBaggy(char)=charBaggy(negChar) 
      charHappiness(char)=charHappiness(char)-1
     EndIf
     charAgreement(char,2)=4
    Next
    AdjustAttitude(negChar,-1) : charged=1  
   EndIf
   lineA$="I'm glad you agree! The others might not like it"
   lineB$="at first, but they'll soon see that it makes sense..."
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(2,1,1)
   If charged=0 Then AdjustAttitude(gamChar,-1) : AdjustAttitude(negChar,1) : charged=1 
   lineA$="What's wrong with the way I dress?! Everybody knows"
   lineB$="I'm the most fashionable member of the band..."
  EndIf
  If negStage=2 And negTim>375 Then go=1 
 EndIf
 ;14. SELL SONG FOR COMMERCIAL
 If negTopic=14
  optionA$="Yes, accept $"+GetFigure$(negPayOff)+"!" : optionB$="No thanks..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(2,1,3)
   lineA$="Good news, "+charName$(gamChar)+"! An advertizing company"
   lineB$="wants to use one of YOUR songs in a commercial..."
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,1,3)
   lineA$="The song they're interested in is '"+songTitle$(gamAlbum,negVariable)+"'"
   lineB$="and they're willing to pay us $"+GetFigure$(negPayOff)+" to use it?"
  EndIf
  If negStage=0 And negTim>650 Then camFoc=1
  If negStage=0 And negTim>675 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(2,1,3)
   If charged=0
    PlaySound sCash
    If songPop(gamAlbum,negVariable)<5 Then songPop(gamAlbum,negVariable)=songPop(gamAlbum,negVariable)+1
    If songArt(gamAlbum,negVariable)>1 Then songArt(gamAlbum,negVariable)=songArt(gamAlbum,negVariable)-1
    charPopularity(gamChar)=charPopularity(gamChar)+1
    charReputation(gamChar)=charReputation(gamChar)-1
    AdjustAttitude(gamChar,-1)
    gamIncome(0)=negPayOff : charged=1
   EndIf
   lineA$="A wise move! Some people might accuse you of"
   lineB$="'selling out' but just think about the publicity..."
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(2,1,1)
   If charged=0 Then AdjustAttitude(gamChar,1) : charged=1
   lineA$="Why are you here if you don't want to make money?!"
   lineB$="Don't give me that crap about 'protecting your art'..."
  EndIf
  If negStage=2 And negTim>375 Then go=1 
 EndIf
 ;15. SELL SONG TO MOVIE
 If negTopic=15
  optionA$="Yes, accept $"+GetFigure$(negPayOff)+"!" : optionB$="No thanks..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(2,1,3)
   lineA$="Good news, "+charName$(gamChar)+"! A production company"
   lineB$="wants to use one of YOUR songs in a movie..."
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,1,3)
   lineA$="The song they're interested in is '"+songTitle$(gamAlbum,negVariable)+"'"
   lineB$="and they're willing to pay us $"+GetFigure$(negPayOff)+" to use it?"
  EndIf
  If negStage=0 And negTim>650 Then camFoc=1
  If negStage=0 And negTim>675 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(2,1,3)
   If charged=0
    PlaySound sCash
    If songPop(gamAlbum,negVariable)<5 Then songPop(gamAlbum,negVariable)=songPop(gamAlbum,negVariable)+1
    If songArt(gamAlbum,negVariable)<5 Then songArt(gamAlbum,negVariable)=songArt(gamAlbum,negVariable)+1
    charPopularity(gamChar)=charPopularity(gamChar)+1
    charReputation(gamChar)=charReputation(gamChar)+1
    AdjustAttitude(gamChar,-1)
    gamIncome(0)=negPayOff : charged=1
   EndIf
   lineA$="A wise move! The song will take on a whole new"
   lineB$="meaning once people have heard it in a movie..."
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(2,1,1)
   If charged=0 Then AdjustAttitude(gamChar,1) : charged=1
   lineA$="You DON'T want to be in the soundtrack of a movie?!"
   lineB$="An endorsement like that could've changed your life..."
  EndIf
  If negStage=2 And negTim>375 Then go=1 
 EndIf
 ;16. SELL SONG TO ARTIST
 If negTopic=16
  optionA$="Yes, accept $"+GetFigure$(negPayOff)+"!" : optionB$="No thanks..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(2,1,3)
   lineA$="Hi, "+charName$(gamChar)+", I'm a big fan of your work"
   lineB$="and I'd love to do a cover of '"+songTitle$(gamAlbum,negVariable)+"'!"
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,1,3)
   lineA$="Would you be willing to sell the rights to"
   lineB$="that song if I offered you $"+GetFigure$(negPayOff)+" for it?"
  EndIf
  If negStage=0 And negTim>650 Then camFoc=1
  If negStage=0 And negTim>675 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(2,1,3)
   If charged=0
    PlaySound sCash
    songTitle$(gamAlbum,negVariable)="Sold To "+charName$(negChar)
    songState(gamAlbum,negVariable)=0
    ChangeRelationship(gamChar,negChar,1)
    AdjustAttitude(gamChar,-1)
    gamIncome(0)=negPayOff : charged=1
   EndIf
   lineA$="I'm glad we could come to an agreement! Don't"
   lineB$="worry - I'm sure you'll like my version of it..."
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(2,1,1)
   If charged=0 
    ChangeRelationship(gamChar,negChar,-1)
    AdjustAttitude(gamChar,1) : charged=1
   EndIf
   lineA$="Fine, the song isn't that good anyway!"
   lineB$="I was just trying to be supportive..."
  EndIf
  If negStage=2 And negTim>375 Then go=1 
 EndIf 
 ;17. BUY SONG FROM ARTIST
 If negTopic=17
  optionA$="Yes, pay $"+GetFigure$(negPayOff)+"!" : optionB$="No thanks..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(2,1,3)
   lineA$="Hi, "+charName$(gamChar)+", I'm a big fan of your work"
   lineB$="and I'd love to produce a song for you!"
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,1,3)
   lineA$="For just $"+GetFigure$(negPayOff)+", I'd be happy to put"
   lineB$="something together for your latest project?"
  EndIf
  If negStage=0 And negTim>650 Then camFoc=1
  If negStage=0 And negTim>675 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(2,1,3)
   If charged=0
    PlaySound sCash : gamBank=gamBank-negPayOff
    Repeat
     negVariable=Rnd(1,14)
    Until songState(gamAlbum,negVariable)=0
    songTitle$(gamAlbum,negVariable)=charName$(negChar)+"'s Song"
    songPop(gamAlbum,negVariable)=GetProduceScore(negChar)
    songArt(gamAlbum,negVariable)=GetWritingScore(negChar)
    songStyle(gamAlbum,negVariable)=Rnd(1,no_styles)
    songTone(gamAlbum,negVariable)=Rnd(0,4)
    songState(gamAlbum,negVariable)=1
    ChangeRelationship(gamChar,negChar,1)
    AdjustAttitude(gamChar,2) : charged=1
   EndIf
   lineA$="Good, I'm glad we could come to an agreement!"
   lineB$="I'm sure you'll love the song I've made for you..."
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(2,1,1)
   If charged=0 
    ChangeRelationship(gamChar,negChar,-1)
    AdjustAttitude(gamChar,-2) : charged=1
   EndIf
   lineA$="Fine, I'll just find somebody else for the song!"
   lineB$="You'll be sorry when you see it in the charts..."
  EndIf
  If negStage=2 And negTim>375 Then go=1 
 EndIf 
 ;18. ALLOW MEMBER TO WRITE SONG
 If negTopic=18
  optionA$="Yes, write a song!" : optionB$="No, play your part..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(2,1,2)
   lineA$="Hey, "+charName$(gamChar)+", I'm finding it hard to"
   lineB$="express myself by making songs in a team..."
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,1,3)
   lineA$="Can't I write a song of my own for the album?"
   lineB$="It'd be better than anything we have so far!"
  EndIf
  If negStage=0 And negTim>650 Then camFoc=1
  If negStage=0 And negTim>675 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(2,1,3)
   If charged=0
    Repeat
     negVariable=Rnd(1,14)
    Until songState(gamAlbum,negVariable)=0
    songTitle$(gamAlbum,negVariable)=charName$(negChar)+"'s Song"
    songPop(gamAlbum,negVariable)=GetProduceScore(negChar)
    songArt(gamAlbum,negVariable)=GetWritingScore(negChar)
    songStyle(gamAlbum,negVariable)=Rnd(1,no_styles)
    songTone(gamAlbum,negVariable)=Rnd(0,4)
    songState(gamAlbum,negVariable)=1
    charAttitude(negChar)=charAttitude(negChar)+PursueValue(charAttitude(negChar),100,0)
    charHappiness(negChar)=charHappiness(negChar)+PursueValue(charHappiness(negChar),100,0) 
    AdjustAttitude(gamChar,1) : charged=1
   EndIf
   lineA$="Thanks for letting me do this! It'll be great to"
   lineB$="have a song on the album that I can call my own..."
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(2,1,1)
   If charged=0 
    charAttitude(negChar)=charAttitude(negChar)+PursueValue(charAttitude(negChar),30,0)
    charHappiness(negChar)=charHappiness(negChar)+PursueValue(charHappiness(negChar),30,0) 
    AdjustAttitude(gamChar,-1) : charged=1
   EndIf
   lineA$="What's wrong with personalizing a few songs?!"
   lineB$="Teams only ever churn out predictable rubbish..."
  EndIf
  If negStage=2 And negTim>375 Then go=1 
 EndIf 
 ;19. DVD OFFER
 If negTopic=19
  optionA$="Yes, accept $"+GetFigure$(negPayOff)+"!" : optionB$="No thanks..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(2,1,3)
   lineA$="Good news, "+charName$(gamChar)+"! A production company"
   lineB$="wants to put together a '"+ArtistName$(gamChar)+"' DVD..."
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,1,3)
   lineA$="It'd be a great package for the fans, and they're"
   lineB$="willing to throw in $"+GetFigure$(negPayOff)+" to make it worth your while?"
  EndIf
  If negStage=0 And negTim>650 Then camFoc=1
  If negStage=0 And negTim>675 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(2,1,3)
   If charged=0
    PlaySound sCash
    charPopularity(gamChar)=charPopularity(gamChar)+1
    AdjustAttitude(gamChar,2)
    gamIncome(0)=negPayOff : charged=1
   EndIf
   lineA$="Excellent! They'll be filming you over the next couple"
   lineB$="of weeks. Make sure you give them some good footage..."
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(2,1,1)
   If charged=0 Then AdjustAttitude(gamChar,-2) : charged=1
   lineA$="You don't want to produce a DVD for the fans?!"
   lineB$="You'll never make history with that attitude..."
  EndIf
  If negStage=2 And negTim>375 Then go=1 
 EndIf
 ;20. CLOTHING LINE OFFER
 If negTopic=20
  optionA$="Yes, accept $"+GetFigure$(negPayOff)+"!" : optionB$="No thanks..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(2,1,3)
   lineA$="Good news, "+charName$(gamChar)+"! A fashion label wants"
   lineB$="to create a clothing line based on your style..."
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,1,3)
   lineA$="It would be a great opportunity to raise your profile,"
   lineB$="and they're willing to pay $"+GetFigure$(negPayOff)+" for your co-operation?"
  EndIf
  If negStage=0 And negTim>650 Then camFoc=1
  If negStage=0 And negTim>675 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(2,1,3)
   If charged=0
    PlaySound sCash
    charPopularity(gamChar)=charPopularity(gamChar)+1
    charReputation(gamChar)=charReputation(gamChar)-1
    AdjustAttitude(gamChar,-1)
    gamIncome(0)=negPayOff : charged=1
   EndIf
   lineA$="Great! People might accuse you of 'selling out'"
   lineB$="but they're just jealous of your style..."
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(2,1,1)
   If charged=0 Then AdjustAttitude(gamChar,1) : charged=1
   lineA$="You don't want to have your own clothing line?!"
   lineB$="The fans would love a chance to copy your style..."
  EndIf
  If negStage=2 And negTim>375 Then go=1 
 EndIf
 ;21. MOVIE OFFER
 If negTopic=21
  optionA$="Yes, accept $"+GetFigure$(negPayOff)+"!" : optionB$="No thanks..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(2,1,3)
   lineA$="Good news, "+charName$(gamChar)+"! A production company"
   lineB$="is shooting a movie and they want YOU to appear!"
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,1,3)
   lineA$="You'd have to clear out your schedule for the duration"
   lineB$="of the shoot, but they're willing to pay $"+GetFigure$(negPayOff)+"?"
  EndIf
  If negStage=0 And negTim>650 Then camFoc=1
  If negStage=0 And negTim>675 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(2,1,3)
   If charged=0
    PlaySound sCash
    For count=1 To 5
     char=charRoster(gamChar,count)
     If char>0
      charPopularity(char)=charPopularity(char)+PursueValue(charPopularity(char),100,0)
      charReputation(char)=charReputation(char)-1
      charHappiness(char)=charHappiness(char)+PursueValue(charHappiness(char),100,0)
      charAttitude(char)=charAttitude(char)-1
      If char<>gamChar And charVacant(char)<2 Then charVacant(char)=2
     EndIf 
    Next
    For date=gamDate To gamDate+2
     If gamSchedule(date)<5 Then gamSchedule(date)=0
    Next
    gamIncome(0)=negPayOff : charged=1
   EndIf
   lineA$="Your profile will go through the roof after this!"
   lineB$="Let's just hope your music career doesn't suffer..."
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(2,1,1)
   If charged=0 Then AdjustAttitude(gamChar,1) : charged=1
   lineA$="You DON'T want to appear in a movie?!"
   lineB$="You'll never be a star with that attitude..."
  EndIf
  If negStage=2 And negTim>375 Then go=1 
 EndIf
 ;22. CHANGE ROLE
 If negTopic=22
  optionA$="Yes, change role!" : optionB$="No, play your part..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(2,1,2)
   lineA$="Hi, "+charName$(gamChar)+". Sorry to bother you, but"
   lineB$="I'd like to make a suggestion about the group..."
  EndIf
  If negStage=0 And negTim>350 And negTim<650 And negVariable=0
   Speak(2,1,1)
   lineA$="I'm tired of being in the limelight all the time!"
   lineB$="Would it be possible for me to play a backstage role?
  EndIf
  If negStage=0 And negTim>350 And negTim<650 And charRole(negChar)=0 And negVariable>0
   Speak(2,1,1)
   lineA$="I'm tired of being stuck backstage all the time!"
   lineB$="How about if I reinvent myself as a '"+textRole$(negVariable)+"'?"
  EndIf
  If negStage=0 And negTim>350 And negTim<650 And charRole(negChar)>0 And negVariable>0
   Speak(2,1,3)
   lineA$="I'm getting tired of being a '"+textRole$(charRole(negChar))+"'!"
   lineB$="Would it be possible to become a '"+textRole$(negVariable)+"'?"
  EndIf
  If negStage=0 And negTim>650 Then camFoc=1
  If negStage=0 And negTim>675 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(2,1,3)
   If charged=0
    charRole(negChar)=negVariable
    AdjustAttitude(gamChar,1) : AdjustAttitude(negChar,-1)
    charAgreement(negChar,7)=4 : charged=1
   EndIf
   lineA$="Thanks, they say a change is as good as a rest!"
   lineB$="It should make better use of my talents too..."
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(2,1,1)
   If charged=0 Then AdjustAttitude(gamChar,-1) : AdjustAttitude(negChar,1) : charged=1
   lineA$="Come on, does it really matter what role I play?!"
   lineB$="The most important thing is that people are happy..."
  EndIf
  If negStage=2 And negTim>375 Then go=1 
 EndIf
 ;23. SWAP POSITIONS
 If negTopic=23
  optionA$="Yes, swap positions!" : optionB$="No, play your part..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(2,1,2)
   lineA$="Hi, "+charName$(gamChar)+". Sorry to bother you, but"
   lineB$="I'd like to make a suggestion about the group..."
  EndIf
  If negStage=0 And negTim>350 And negTim<650 And charRoster(gamChar,negVariable)=gamChar
   Speak(2,1,1)
   lineA$="I don't like where you've put me in the line-up!"
   lineB$="Would it be possible to swap places with you?
  EndIf
  If negStage=0 And negTim>350 And negTim<650 And charRoster(gamChar,negVariable)<>gamChar
   Speak(2,1,1)
   lineA$="I don't like my position on the stage!"
   lineB$="Can I swap places with "+charName$(charRoster(gamChar,negVariable))+"?"
  EndIf
  If negStage=0 And negTim>650 Then camFoc=1
  If negStage=0 And negTim>675 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(2,1,3)
   If charged=0
    trader=charRoster(gamChar,negVariable)
    For count=1 To 5
     If charRoster(gamChar,count)=negChar Then charRoster(gamChar,count)=trader 
    Next
    charRoster(gamChar,negVariable)=negChar
    If trader<>gamChar Then charHappiness(trader)=charHappiness(trader)-1
    AdjustAttitude(gamChar,1) : AdjustAttitude(negChar,-1)
    charAgreement(negChar,8)=4 : charged=1
   EndIf
   lineA$="Thanks, they say a change is as good as a rest!"
   lineB$="It should make better use of my talents too..."
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(2,1,1)
   If charged=0 Then AdjustAttitude(gamChar,-1) : AdjustAttitude(negChar,1) : charged=1
   lineA$="What's wrong with wanting to mix things up?!"
   lineB$="There's nothing worse than being predictable..."
  EndIf
  If negStage=2 And negTim>375 Then go=1 
 EndIf
 ;24. CHANGE FORMATION
 If negTopic=24
  optionA$="Yes, change formation!" : optionB$="No, stay the same..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(2,1,2)
   lineA$="Hi, "+charName$(gamChar)+". Sorry to bother you, but"
   lineB$="I'd like to make a suggestion about the group..."
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,1,3)
   lineA$="I don't think the '"+textFormation$(gamFormation)+"' formation works"
   lineB$="for us! Why don't we change it to '"+textFormation$(negVariable)+"'?
  EndIf
  If negStage=0 And negTim>650 Then camFoc=1
  If negStage=0 And negTim>675 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(2,1,3)
   If charged=0
    gamFormation=negVariable
    AdjustAttitude(gamChar,1) : AdjustAttitude(negChar,-1)
    gamAgreement(4)=4 : charged=1
   EndIf
   lineA$="I'm glad you're receptive to change! I'm sure"
   lineB$="you'll find things work much better this way..."
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(2,1,1)
   If charged=0 Then AdjustAttitude(gamChar,-1) : AdjustAttitude(negChar,1) : charged=1
   lineA$="What's wrong with wanting to mix things up?!"
   lineB$="There's nothing worse than being predictable..."
  EndIf
  If negStage=2 And negTim>375 Then go=1 
 EndIf
 ;25. HIRE FRIEND
 If negTopic=25
  g=GetGender(negVariable)
  optionA$="Yes, hire "+Him$(g)+"!" : optionB$="No, forget it..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(2,1,2)
   lineA$="Hi, "+charName$(gamChar)+". Sorry to bother you, but"
   lineB$="I'd like to make a suggestion about the group..."
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,1,3)
   lineA$="My friend '"+charName$(negVariable)+"' would love to work with us!"
   lineB$="Do you think we could bring "+Him$(g)+" in on a trial basis?"
  EndIf
  If negStage=0 And negTim>650 Then camFoc=1
  If negStage=0 And negTim>675 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(2,1,3)
   If charged=0
    JoinBand(negVariable,gamChar)
    charContract(negVariable)=4
    For count=1 To 3
     charRoyalties(negVariable,count)=1
    Next
    charAttitude(negChar)=charAttitude(negChar)+PursueValue(charAttitude(negChar),100,0)
    charHappiness(negChar)=charHappiness(negChar)+PursueValue(charHappiness(negChar),100,0)
    charAttitude(negVariable)=charAttitude(negVariable)+PursueValue(charAttitude(negVariable),100,0)
    charHappiness(negVariable)=charHappiness(negVariable)+PursueValue(charHappiness(negVariable),100,0) 
    AdjustAttitude(gamChar,1)
    charged=1
   EndIf
   lineA$="Thanks, it'll be great to work with my friend!"
   lineB$="I'm sure "+Lower$(He$(g))+"'ll be an asset to the band too..."
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(2,1,1)
   If charged=0
    charAttitude(negChar)=charAttitude(negChar)+PursueValue(charAttitude(negChar),30,0)
    charHappiness(negChar)=charHappiness(negChar)+PursueValue(charHappiness(negChar),30,0) 
    AdjustAttitude(gamChar,-1) : charged=1
   EndIf
   lineA$="Why can't we bring our friends onboard?!"
   lineB$="I wish I was free to start my own band..."
  EndIf
  If negStage=2 And negTim>375 Then go=1 
 EndIf
 ;26. REMOVE ENEMY
 If negTopic=26
  g=GetGender(negVariable)
  optionA$="Yes, get rid of "+Him$(g)+"!" : optionB$="No, forget it..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(2,1,1)
   lineA$="Hey, "+charName$(gamChar)+", I'm sick of breathing"
   lineB$="the same air as that asshole '"+charName$(negVariable)+"'!"
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,1,1)
   lineA$="Nobody likes "+Him$(g)+", so why don't we just get rid of"
   lineB$=Him$(g)+"? I swear to God, if "+Lower$(He$(g))+" doesn't go then I will!"
  EndIf
  If negStage=0 And negTim>650 Then camFoc=1
  If negStage=0 And negTim>675 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(2,1,3)
   If charged=0
    charAgreement(negVariable,4)=1
    LeaveBand(negVariable)
    GenerateContract(negVariable)
    charAttitude(negChar)=charAttitude(negChar)+PursueValue(charAttitude(negChar),100,0)
    charHappiness(negChar)=charHappiness(negChar)+PursueValue(charHappiness(negChar),100,0)
    charHappiness(negVariable)=charHappiness(negVariable)+PursueValue(charHappiness(negVariable),30,0)
    ChangeRelationship(gamChar,negVariable,-1) 
    AdjustAttitude(gamChar,-2)
    charged=1
   EndIf
   lineA$="That's great! Sorry to sound like a jerk, but"
   lineB$="the band really will be better off without "+Him$(g)+"..."
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(2,1,1)
   If charged=0
    charVacant(negChar)=2
    charAttitude(negChar)=charAttitude(negChar)+PursueValue(charAttitude(negChar),30,0)
    charHappiness(negChar)=charHappiness(negChar)+PursueValue(charHappiness(negChar),30,0) 
    AdjustAttitude(gamChar,1) : charged=1
   EndIf
   lineA$="You're choosing that loser over ME?!"
   lineB$="Fine, let's see how you get on without me..."
  EndIf
  If negStage=2 And negTim>375 Then go=1 
 EndIf
 ;27. SEND ENEMY HOME
 If negTopic=27
  g=GetGender(negVariable)
  optionA$="Yes, send "+Him$(g)+" home!" : optionB$="No, forget it..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(2,1,1)
   lineA$="Hey, "+charName$(gamChar)+", I'm sick of breathing"
   lineB$="the same air as that asshole '"+charName$(negVariable)+"'!"
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,1,1)
   lineA$="Can't you send "+Him$(g)+" away for a couple of weeks?"
   lineB$="I'm sure we'd get a lot more done without "+Him$(g)+"!"
  EndIf
  If negStage=0 And negTim>650 Then camFoc=1
  If negStage=0 And negTim>675 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(2,1,3)
   If charged=0
    charVacant(negVariable)=2
    charAttitude(negChar)=charAttitude(negChar)+PursueValue(charAttitude(negChar),100,0)
    charHappiness(negChar)=charHappiness(negChar)+PursueValue(charHappiness(negChar),100,0)
    charHappiness(negVariable)=charHappiness(negVariable)+PursueValue(charHappiness(negVariable),30,0)
    ChangeRelationship(gamChar,negVariable,-1) 
    AdjustAttitude(gamChar,1)
    charged=1
   EndIf
   lineA$="That's a relief! "+He$(g)+" was making my life a misery."
   lineB$="It'll be great to have a little breathing space..."
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(2,1,1)
   If charged=0
    charVacant(negChar)=2
    charAttitude(negChar)=charAttitude(negChar)+PursueValue(charAttitude(negChar),30,0)
    charHappiness(negChar)=charHappiness(negChar)+PursueValue(charHappiness(negChar),30,0) 
    AdjustAttitude(gamChar,-2) : charged=1
   EndIf
   lineA$="You're choosing that loser over ME?!"
   lineB$="Fine, let's see how you get on without me..."
  EndIf
  If negStage=2 And negTim>375 Then go=1 
 EndIf
 ;28. MUTUAL TERMINATION
 If negTopic=28
  optionA$="Yes, terminate contract..." : optionB$="No, keep working!"
  If negStage=0 And negTim>25 And negTim<325
   Speak(2,1,1)
   lineA$="Listen, "+charName$(gamChar)+", I think we both know"
   lineB$="that things aren't working out for me here..."
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,1,3)
   lineA$="I know I've got "+charContract(negChar)+" weeks left on my contract, but"
   lineB$="wouldn't it be better if we agree to part ways?"
  EndIf
  If negStage=0 And negTim>650 Then camFoc=1
  If negStage=0 And negTim>675 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(2,1,3)
   If charged=0
    charAgreement(negChar,4)=1
    LeaveBand(negChar)
    GenerateContract(negChar)
    charHappiness(negChar)=charHappiness(negChar)+PursueValue(charHappiness(negChar),100,0)
    ChangeRelationship(gamChar,negChar,1) 
    AdjustAttitude(gamChar,1)
    charged=1
   EndIf
   lineA$="Thanks, that's very gracious of you! Sorry to leave"
   lineB$="you like this, but it's the best thing for both of us..."
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(2,1,1)
   If charged=0
    charAgreement(negChar,5)=1
    charAttitude(negChar)=charAttitude(negChar)+PursueValue(charAttitude(negChar),30,0)
    charHappiness(negChar)=charHappiness(negChar)+PursueValue(charHappiness(negChar),30,0)
    ChangeRelationship(gamChar,negChar,-1) 
    AdjustAttitude(gamChar,-1) : charged=1
   EndIf
   lineA$="Fine, I'll just have to raise hell until you BEG"
   lineB$="me to leave! You can't force me to work for you..."
  EndIf
  If negStage=2 And negTim>375 Then go=1 
 EndIf
 ;29. HELD UP FOR MONEY
 If negTopic=29
  optionA$="Yes, pay $"+GetFigure$(negPayOff)+"..." : optionB$="No, get to work!"
  If negStage=0 And negTim>25 And negTim<325
   Speak(2,1,1)
   lineA$="Hey, "+charName$(gamChar)+", I'm not sure that you"
   lineB$="appreciate how important I am to this band!"
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,1,1)
   lineA$="I'm the star and yet YOU get all the money!"
   lineB$="Give me $"+GetFigure$(negPayOff)+" or I'll take my talents elsewhere..."
  EndIf
  If negStage=0 And negTim>650 Then camFoc=1
  If negStage=0 And negTim>675 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(2,1,1)
   If charged=0
    PlaySound sCash : gamBank=gamBank-negPayOff
    charAttitude(negChar)=charAttitude(negChar)+PursueValue(charAttitude(negChar),30,0)
    charHappiness(negChar)=charHappiness(negChar)+PursueValue(charHappiness(negChar),100,0)
    AdjustAttitude(gamChar,-2)
    charged=1
   EndIf
   lineA$="That's more like it! Remember how lucky you are"
   lineB$="to work with me and show more respect in future..."
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(2,1,1)
   If charged=0
    charVacant(negChar)=4 : charAgreement(negChar,5)=1
    charAttitude(negChar)=charAttitude(negChar)+PursueValue(charAttitude(negChar),30,0)
    charHappiness(negChar)=charHappiness(negChar)+PursueValue(charHappiness(negChar),30,0)
    ChangeRelationship(gamChar,negChar,-1) 
    AdjustAttitude(gamChar,1) : charged=1
   EndIf
   lineA$="You don't think I'm worth $"+GetFigure$(negPayOff)+"?"
   lineB$="Fine, let's see how you get on without me!"
  EndIf
  If negStage=2 And negTim>375 Then go=1 
 EndIf
 ;30. SOCIALIZE WITH ARTIST
 If negTopic=30
  optionA$="Yes, make friends..." : optionB$="No, go away!"
  If negStage=0 And negTim>25 And negTim<325
   Speak(2,1,3)
   lineA$="Nice to meet you, "+charName$(gamChar)+"! I'm "+charName$(negChar)
   lineB$="from "+fedName$(charFed(negChar))+". We're on the same bill..."
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,1,3)
   lineA$="Do you want to hang out with me after the show?"
   lineB$="I'm sure we've got a lot of stories to share!"
  EndIf
  If negStage=0 And negTim>650 Then camFoc=1
  If negStage=0 And negTim>675 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(2,1,3)
   If charged=0
    charPopularity(gamChar)=charPopularity(gamChar)+1
    ChangeRelationship(gamChar,negChar,1) 
    AdjustAttitude(gamChar,2) : charged=1
   EndIf
   lineA$="Cool, it'll be good to get to know you!"
   lineB$="Who knows? Maybe we'll work together some time..."
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(2,1,1)
   If charged=0
    charPopularity(gamChar)=charPopularity(gamChar)-1
    ChangeRelationship(gamChar,negChar,-1) 
    AdjustAttitude(gamChar,-2) : charged=1
   EndIf
   lineA$="Hey, I was only trying to be friendly!"
   lineB$="This industry is all about connections..."
  EndIf
  If negStage=2 And negTim>375 Then go=1 
 EndIf
 ;31. GIVE UP FRIEND
 If negTopic=31
  g=GetGender(negVariable)
  optionA$="Yes, give up friend..." : optionB$="No, take it easy!"
  If negStage=0 And negTim>25 And negTim<325
   Speak(2,1,1)
   lineA$="Hey, "+charName$(gamChar)+", why are you friends"
   lineB$="with an asshole like '"+charName$(negVariable)+"'?!"
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,1,1)
   lineA$="That loser is damaging our reputation!"
   lineB$="Tell "+Him$(g)+" to get lost or I will..."
  EndIf
  If negStage=0 And negTim>650 Then camFoc=1
  If negStage=0 And negTim>675 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(2,1,3)
   If charged=0
    charReputation(gamChar)=charReputation(gamChar)+1
    ChangeRelationship(gamChar,negVariable,-1) 
    ChangeRelationship(negChar,negVariable,-1)
    AdjustAttitude(gamChar,-2) : charged=1
   EndIf
   lineA$="Thank God for that! I thought you were really"
   lineB$="friends! We don't need people like that..."
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(2,1,1)
   If charged=0
    charAgreement(negChar,6)=1
    charReputation(gamChar)=charReputation(gamChar)-1
    charAttitude(negChar)=charAttitude(negChar)+PursueValue(charAttitude(negChar),30,0)
    charHappiness(negChar)=charHappiness(negChar)+PursueValue(charHappiness(negChar),30,0)
    ChangeRelationship(gamChar,negChar,-1) 
    ChangeRelationship(negChar,negVariable,-1)
    AdjustAttitude(gamChar,1) : charged=1
   EndIf
   lineA$="Any friend of "+Lower$(His$(g))+" ISN'T a friend of mine!"
   lineB$="You better reconsider the company you keep..."
  EndIf
  If negStage=2 And negTim>375 Then go=1 
 EndIf
 ;32. MAGAZINE OFFER
 If negTopic=32
  optionA$="Yes, accept $"+GetFigure$(negPayOff)+"!" : optionB$="No thanks..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(2,1,3)
   lineA$="Hello, "+charName$(gamChar)+". I write for Popscene Magascene,"
   lineB$="and we'd love to publish an article about your career!"
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,1,3)
   lineA$="Are you free to spend the day talking to us?"
   lineB$="We'd be willing to pay $"+GetFigure$(negPayOff)+" for your story!"
  EndIf
  If negStage=0 And negTim>650 Then camFoc=1
  If negStage=0 And negTim>675 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(2,1,3)
   If charged=0
    PlaySound sCash
    If gamSchedule(gamDate)<5 Then gamSchedule(gamDate)=0
    charPopularity(gamChar)=charPopularity(gamChar)+1
    charReputation(gamChar)=charReputation(gamChar)+1
    AdjustAttitude(gamChar,-1)
    gamIncome(0)=negPayOff : charged=1
   EndIf
   lineA$="Cancel any bookings you've got today because you're"
   lineB$="mine for the next few hours! I want all the details..."
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(2,1,1)
   If charged=0 
    charPopularity(gamChar)=charPopularity(gamChar)-1
    charReputation(gamChar)=charReputation(gamChar)-1
    AdjustAttitude(gamChar,1) : charged=1
   EndIf
   lineA$="Most artists would kill to feature in our magazine!"
   lineB$="That article could have really put you on the map..."
  EndIf
  If negStage=2 And negTim>375 Then go=1 
 EndIf
 ;33. GENERIC BOOKING REQUEST
 If negTopic=33
  optionA$="Yes, book the gig!" : optionB$="No, forget it..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(2,1,3)
   If negSet>1 Then songLine$=negSet+" songs" Else songLine$="1 song"
   lineA$="You're in demand, "+charName$(gamChar)+"! We've received a"
   lineB$="request you to perform "+songLine$+" at a "+textLocation$(negVenue)+"..."
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,1,3)
   lineA$="It'd be an ideal opportunity to fill up your schedule."
   lineB$="Shall we pencil it in for the "+DescribeDate$(negDate,0)+"?"
  EndIf
  If negStage=0 And negTim>650 Then camFoc=1
  If negStage=0 And negTim>675 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(2,1,3)
   If charged=0
    PlaySound sPaper
    gamSchedule(negDate)=1 : gamVenue(negDate)=negVenue : gamSet(negDate)=negSet
    AdjustAttitude(gamChar,2) : charged=1
   EndIf
   lineA$="OK, I'll call them back right away to seal the deal!"
   lineB$="Make sure you're ready by the "+DescribeDate$(negDate,0)+"..."
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(2,1,1)
   If charged=0 Then AdjustAttitude(gamChar,-2) : charged=1
   lineA$="Fine, let's see if YOU can arrange something better!"
   lineB$="Opportunities like this don't come around every day..."
  EndIf
  If negStage=2 And negTim>375 Then go=1 
 EndIf
 ;34. RADIO BOOKING REQUEST
 If negTopic=34
  optionA$="Yes, book the gig!" : optionB$="No, forget it..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(2,1,3)
   If negSet>1 Then songLine$=negSet+" songs" Else songLine$="1 song"
   lineA$="You're in demand, "+charName$(gamChar)+"! We've received a"
   lineB$="request you to perform "+songLine$+" on a radio show..."
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,1,3)
   lineA$="It'd be a great opportunity to boost your profile!"
   lineB$="Shall we pencil it in for the "+DescribeDate$(negDate,0)+"?"
  EndIf
  If negStage=0 And negTim>650 Then camFoc=1
  If negStage=0 And negTim>675 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(2,1,3)
   If charged=0
    PlaySound sPaper
    gamSchedule(negDate)=1 : gamVenue(negDate)=3 : gamSet(negDate)=negSet
    AdjustAttitude(gamChar,2) : charged=1
   EndIf
   lineA$="OK, I'll call them back right away to seal the deal!"
   lineB$="Make sure you're ready by the "+DescribeDate$(negDate,0)+"..."
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(2,1,1)
   If charged=0 Then AdjustAttitude(gamChar,-2) : charged=1
   lineA$="Do you realise how many people listen to that show?!"
   lineB$="It's hard to make it big without their assistance..."
  EndIf
  If negStage=2 And negTim>375 Then go=1 
 EndIf
 ;35. STORE BOOKING REQUEST
 If negTopic=35
  optionA$="Yes, book the gig!" : optionB$="No, forget it..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(2,1,3)
   If negSet>1 Then songLine$=negSet+" songs" Else songLine$="1 song"
   lineA$="You're in demand, "+charName$(gamChar)+"! We've received a"
   lineB$="request you to perform "+songLine$+" at a record store..."
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,1,3)
   lineA$="It'd be a great opportunity to promote your material!"
   lineB$="Shall we pencil it in for the "+DescribeDate$(negDate,0)+"?"
  EndIf
  If negStage=0 And negTim>650 Then camFoc=1
  If negStage=0 And negTim>675 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(2,1,3)
   If charged=0
    PlaySound sPaper
    gamSchedule(negDate)=1 : gamVenue(negDate)=4 : gamSet(negDate)=negSet
    AdjustAttitude(gamChar,2) : charged=1
   EndIf
   lineA$="OK, I'll call them back right away to seal the deal!"
   lineB$="Make sure you're ready by the "+DescribeDate$(negDate,0)+"..."
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(2,1,1)
   If charged=0 Then AdjustAttitude(gamChar,-2) : charged=1
   lineA$="Hey, I know it's not a 'proper' show - but little things"
   lineB$="like that can make all the difference in the charts!"
  EndIf
  If negStage=2 And negTim>375 Then go=1 
 EndIf
 ;36. TV BOOKING REQUEST
 If negTopic=36
  optionA$="Yes, book the gig!" : optionB$="No, forget it..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(2,1,3)
   If negSet>1 Then songLine$=negSet+" songs" Else songLine$="1 song"
   lineA$="You're in demand, "+charName$(gamChar)+"! We've received a"
   lineB$="request you to perform "+songLine$+" on a TV show..."
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,1,3)
   lineA$="It'd be a great opportunity to boost your profile!"
   lineB$="Shall we pencil it in for the "+DescribeDate$(negDate,0)+"?"
  EndIf
  If negStage=0 And negTim>650 Then camFoc=1
  If negStage=0 And negTim>675 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(2,1,3)
   If charged=0
    PlaySound sPaper
    gamSchedule(negDate)=1 : gamVenue(negDate)=14 : gamSet(negDate)=negSet
    AdjustAttitude(gamChar,2) : charged=1
   EndIf
   lineA$="OK, I'll call them back right away to seal the deal!"
   lineB$="Make sure you're ready by the "+DescribeDate$(negDate,0)+"..."
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(2,1,1)
   If charged=0 Then AdjustAttitude(gamChar,-2) : charged=1
   lineA$="Do you realize how many people watch that show?!"
   lineB$="Opportunities like this don't come around often..."
  EndIf
  If negStage=2 And negTim>375 Then go=1 
 EndIf
 ;37. WRESTLING BOOKING REQUEST
 If negTopic=37
  optionA$="Yes, book the gig!" : optionB$="No, forget it..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(2,1,3)
   If negSet>1 Then songLine$=negSet+" songs" Else songLine$="1 song"
   lineA$="You're in demand, "+charName$(gamChar)+"! We've received a"
   lineB$="request you to perform "+songLine$+" at a wrestling show..."
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,1,3)
   lineA$="It'd be a great opportunity to reach new audiences!"
   lineB$="Shall we pencil it in for the "+DescribeDate$(negDate,0)+"?"
  EndIf
  If negStage=0 And negTim>650 Then camFoc=1
  If negStage=0 And negTim>675 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(2,1,3)
   If charged=0
    PlaySound sPaper
    gamSchedule(negDate)=1 : gamVenue(negDate)=18 : gamSet(negDate)=negSet
    AdjustAttitude(gamChar,2) : charged=1
   EndIf
   lineA$="OK, I'll call them back right away to seal the deal!"
   lineB$="Make sure you're ready by the "+DescribeDate$(negDate,0)+"..."
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(2,1,1)
   If charged=0 Then AdjustAttitude(gamChar,-2) : charged=1
   lineA$="Do you realize how many people attend those shows?!"
   lineB$="Opportunities like this don't come around often..."
  EndIf
  If negStage=2 And negTim>375 Then go=1 
 EndIf
 ;38. FESTIVAL BOOKING REQUEST
 If negTopic=38
  optionA$="Yes, book the gig!" : optionB$="No, forget it..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(2,1,3)
   If negSet>1 Then songLine$=negSet+" songs" Else songLine$="1 song"
   lineA$="You're in demand, "+charName$(gamChar)+"! We've received a"
   lineB$="request you to perform "+songLine$+" at a music festival..."
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,1,3)
   lineA$="These outdoor events draw the biggest audiences possible!"
   lineB$="Would you want to take part on the "+DescribeDate$(negDate,0)+"?"
  EndIf
  If negStage=0 And negTim>650 Then camFoc=1
  If negStage=0 And negTim>675 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(2,1,3)
   If charged=0
    PlaySound sPaper
    gamSchedule(negDate)=1 : gamVenue(negDate)=19 : gamSet(negDate)=negSet
    AdjustAttitude(gamChar,2) : charged=1
   EndIf
   lineA$="OK, I'll call them back right away to seal the deal!"
   lineB$="Make sure you're ready by the "+DescribeDate$(negDate,0)+"..."
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(2,1,1)
   If charged=0 Then AdjustAttitude(gamChar,-2) : charged=1
   lineA$="A field full of music fans isn't good enough for you?!"
   lineB$="What are you waiting for - a performance in outer space?!"
  EndIf
  If negStage=2 And negTim>375 Then go=1 
 EndIf
 ;39. BEACH BOOKING REQUEST
 If negTopic=39
  optionA$="Yes, book the gig!" : optionB$="No, forget it..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(2,1,3)
   If negSet>1 Then songLine$=negSet+" songs" Else songLine$="1 song"
   lineA$="You're in demand, "+charName$(gamChar)+"! We've received a"
   lineB$="request you to perform "+songLine$+" at a beach party..."
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,1,3)
   lineA$="These outdoor events draw the biggest audiences possible!"
   lineB$="Would you want to take part on the "+DescribeDate$(negDate,0)+"?"
  EndIf
  If negStage=0 And negTim>650 Then camFoc=1
  If negStage=0 And negTim>675 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(2,1,3)
   If charged=0
    PlaySound sPaper
    gamSchedule(negDate)=1 : gamVenue(negDate)=20 : gamSet(negDate)=negSet
    AdjustAttitude(gamChar,2) : charged=1
   EndIf
   lineA$="OK, I'll call them back right away to seal the deal!"
   lineB$="Make sure you're ready by the "+DescribeDate$(negDate,0)+"..."
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(2,1,1)
   If charged=0 Then AdjustAttitude(gamChar,-2) : charged=1
   lineA$="Do you realize how hard it is to arrange these things?!"
   lineB$="The authorities hardly ever let us promote beach parties..."
  EndIf
  If negStage=2 And negTim>375 Then go=1 
 EndIf

 ;-------------------------- MISSION ASSIGNMENTS ---------------------------------
 ;STANDARD INTRO
 If negTopic>100 And negTopic<120 
  If negTim>25 And negTim<325
   Speak(2,1,2)
   lineA$="Listen, "+charName$(gamChar)+", I've been keeping a close eye"
   lineB$="on your progress and I think changes need to be made..."
  EndIf
 EndIf
 ;1. IMPROVE OVERALL POPULARITY
 If negTopic=101
  If negTim>350 And negTim<650 
   Speak(2,1,1)
   gamTarget=AveragePopularity(gamChar)+5 : gamDeadline=gamDate+Rnd(4,6)
   lineA$="I'm not sure your act has the potential to succeed!"
   lineB$="We need to prove that there's an audience for it..."
  EndIf
  If negTim>675 And negTim<975
   Speak(2,1,1)
   lineA$="Raise your popularity to "+gamTarget+"% by the "+DescribeDate$(gamDeadline,0)
   lineB$="or there's no point in promoting this freak show!"
  EndIf
  If negTim>1025 Then gamMission=1 : go=1
 EndIf
 ;2. IMPROVE OVERALL REPUTATION
 If negTopic=102
  If negTim>350 And negTim<650 
   Speak(2,1,1)
   gamTarget=AverageReputation(gamChar)+5 : gamDeadline=gamDate+Rnd(4,6)
   lineA$="Your act isn't being taken seriously by music fans!"
   lineB$="We need that credibility for long-term success..."
  EndIf
  If negTim>675 And negTim<975
   Speak(2,1,1)
   lineA$="Improve your reputation to "+gamTarget+"% by the "+DescribeDate$(gamDeadline,0)
   lineB$="or I'm afraid you won't have a future to invest in!"
  EndIf
  If negTim>1025 Then gamMission=2 : go=1
 EndIf
 ;3. IMPROVE OVERALL ATTITUDE
 If negTopic=103
  If negTim>350 And negTim<650 
   Speak(2,1,1)
   gamTarget=AverageAttitude(gamChar)+5 : gamDeadline=gamDate+Rnd(4,6)
   lineA$="Your dishevelled act brings shame on this label!"
   lineB$="We're supposed to be professionals around here..."
  EndIf
  If negTim>675 And negTim<975
   Speak(2,1,1)
   lineA$="Improve your attitude to "+gamTarget+"% by the "+DescribeDate$(gamDeadline,0)
   lineB$="or I'll lose patience with your behaviour!"
  EndIf
  If negTim>1025 Then gamMission=3 : go=1
 EndIf
 ;4. IMPROVE OVERALL HAPPINESS
 If negTopic=104
  If negTim>350 And negTim<650 
   Speak(2,1,1)
   gamTarget=AverageHappiness(gamChar)+5 : gamDeadline=gamDate+Rnd(4,6)
   lineA$="Your miserable act is bringing everybody down!"
   lineB$="This is supposed to be a great place to work..."
  EndIf
  If negTim>675 And negTim<975
   Speak(2,1,1)
   lineA$="Raise morale to "+gamTarget+"% by the "+DescribeDate$(gamDeadline,0)
   lineB$="or I'll really give you something to cry about!"
  EndIf
  If negTim>1025 Then gamMission=4 : go=1
 EndIf
 ;5. IMPROVE OVERALL PRODUCTION
 If negTopic=105
  If negTim>350 And negTim<650 
   Speak(2,1,1)
   gamTarget=AverageProduce(gamChar)+5 : gamDeadline=gamDate+Rnd(4,6)
   lineA$="You lack the skills to put together a decent tune!"
   lineB$="We're looking for music that will top the charts..."
  EndIf
  If negTim>675 And negTim<975
   Speak(2,1,1)
   lineA$="Get your production up to "+gamTarget+"% by the "+DescribeDate$(gamDeadline,0)
   lineB$="or I'll lose interest in your style of music!"
  EndIf
  If negTim>1025 Then gamMission=5 : go=1
 EndIf
 ;6. IMPROVE OVERALL WRITING
 If negTopic=106
  If negTim>350 And negTim<650 
   Speak(2,1,1)
   gamTarget=AverageWriting(gamChar)+5 : gamDeadline=gamDate+Rnd(4,6)
   lineA$="You lack the skills to pen a meaningful song!"
   lineB$="We're looking for music that will live forever..."
  EndIf
  If negTim>675 And negTim<975
   Speak(2,1,1)
   lineA$="Improve your writing to "+gamTarget+"% by the "+DescribeDate$(gamDeadline,0)
   lineB$="or I'll lose faith in the future of your act!"
  EndIf
  If negTim>1025 Then gamMission=6 : go=1
 EndIf
 ;7. IMPROVE OVERALL PERFORMANCE
 If negTopic=107
  If negTim>350 And negTim<650 
   Speak(2,1,1)
   gamTarget=AveragePerform(gamChar)+5 : gamDeadline=gamDate+Rnd(4,6)
   lineA$="You lack the skills to entertain an audience!"
   lineB$="At the end of the day, that's what we're here for..."
  EndIf
  If negTim>675 And negTim<975
   Speak(2,1,1)
   lineA$="Start performing at "+gamTarget+"% by the "+DescribeDate$(gamDeadline,0)
   lineB$="or I'll lose interest in your boring act!"
  EndIf
  If negTim>1025 Then gamMission=7 : go=1
 EndIf
 ;8. IMPROVE OVERALL TALENT
 If negTopic=108
  If negTim>350 And negTim<650 
   Speak(2,1,1)
   gamTarget=AverageTalent(gamChar)+5 : gamDeadline=gamDate+Rnd(4,6)
   lineA$="You lack the skills to deliver a piece of music!"
   lineB$="A masterpiece is wasted in the hands of animals..."
  EndIf
  If negTim>675 And negTim<975
   Speak(2,1,1)
   lineA$="Get your talent up to "+gamTarget+"% by the "+DescribeDate$(gamDeadline,0)
   lineB$="or I'll lose faith in this freak show!"
  EndIf
  If negTim>1025 Then gamMission=8 : go=1
 EndIf
 ;9. IMPROVE BANK BALANCE
 If negTopic=109
  If negTim>350 And negTim<650 
   Speak(2,1,1)
   If charFed(gamChar)=5 Then gamTarget=gamBank+10000 Else gamTarget=gamBank+100000
   If gamTarget<10000 Then gamTarget=10000
   gamDeadline=gamDate+Rnd(4,6)
   lineA$="I'm not confident about your ability to make money!"
   lineB$="At the end of the day, that's what we're here for..."
  EndIf
  If negTim>675 And negTim<975
   Speak(2,1,1)
   lineA$="Amass a fortune of $"+GetFigure$(gamTarget)+" by the "+DescribeDate$(gamDeadline,0)
   lineB$="or I'll make sure you never earn another dollar here!"
  EndIf
  If negTim>1025 Then gamMission=9 : go=1
 EndIf
 ;10. GET OUT OF DEBT
 If negTopic=110
  If negTim>350 And negTim<650 And charFed(gamChar)=<4
   Speak(2,1,1) : gamDeadline=gamDate+4
   lineA$="Your financial status brings shame on this company!"
   lineB$="Our artists are supposed to be rich - not POOR!"
  EndIf
  If negTim>350 And negTim<650 And charFed(gamChar)=5
   Speak(2,1,1) : gamDeadline=gamDate+4
   lineA$="You're running on empty! You'll never make it in"
   lineB$="this business if you can't manage your finances..."
  EndIf
  If negTim>675 And negTim<975
   Speak(2,1,1)
   lineA$="You better get out of debt by the "+DescribeDate$(gamDeadline,0)
   lineB$="or I'll put you out on the street where you belong!"
  EndIf
  If negTim>1025 Then gamMission=10 : go=1
 EndIf
 ;11. GET A DEAL
 If negTopic=111
  If negTim>350 And negTim<650
   Speak(2,1,1) : gamDeadline=gamDate+4
   lineA$="You can't stay independent forever! I've got"
   lineB$="other artists waiting for this opportunity..."
  EndIf
  If negTim>675 And negTim<975
   Speak(2,1,1)
   lineA$="Sign with a major label by the "+DescribeDate$(gamDeadline,0)
   lineB$="or we'll have to assume that it's never gonna happen!"
  EndIf
  If negTim>1025 Then gamMission=11 : go=1
 EndIf
 ;12. ACQUIRE ARTIST
 If negTopic=112
  g=GetGender(gamTarget)
  If negTim>350 And negTim<650
   Speak(2,1,3) : gamDeadline=gamDate+4
   lineA$="Are you aware of an independent artist called"
   lineB$="'"+charName$(gamTarget)+"'? I've heard good things about "+Him$(g)+"!"
  EndIf
  If negTim>675 And negTim<975
   Speak(2,1,1)
   lineA$="Make "+Him$(g)+" part of your act by the "+DescribeDate$(gamDeadline,0)
   lineB$="or "+Lower$(He$(g))+"'ll be joining the label as your replacement!"
  EndIf
  If negTim>1025 Then gamMission=12 : go=1
 EndIf
 ;13. REMOVE ARTIST
 If negTopic=113
  g=GetGender(gamTarget)
  If negTim>350 And negTim<650
   Speak(2,1,1) : gamDeadline=gamDate+charContract(gamTarget)
   If gamDeadline<gamDate+1 Then gamDeadline=gamDate+1
   lineA$="'"+charName$(gamTarget)+"' is holding your act back!"
   lineB$=He$(g)+" needs to go as soon as possible..."
  EndIf
  If negTim>675 And negTim<975
   Speak(2,1,1)
   lineA$="Get rid of "+Him$(g)+" at the nearest opportunity"
   lineB$="or I'll pull the plug on your entire act!"
  EndIf
  If negTim>1025 Then gamMission=13 : go=1
 EndIf
 ;14. PRODUCE MORE TRACKS
 If negTopic=114
  If negTim>350 And negTim<650 
   Speak(2,1,1) : gamMissionAlbum=gamAlbum
   gamTarget=CountSongs(gamAlbum)+2 : gamDeadline=gamDate+Rnd(4,6)
   lineA$="You don't seem to be making much progress on this"
   lineB$="new album! I'd like to see some more tracks..."
  EndIf
  If negTim>675 And negTim<975
   Speak(2,1,1)
   lineA$="Expand the playlist by the "+DescribeDate$(gamDeadline,0)
   lineB$="or I'll pull the plug on the entire project!"
  EndIf
  If negTim>1025 Then gamMission=14 : go=1
 EndIf
 ;15. PRODUCE ENTERTAINING TRACK
 If negTopic=115
  If negTim>350 And negTim<650 
   Speak(2,1,1)
   gamMissionAlbum=gamAlbum : gamDeadline=gamDate+Rnd(4,6)
   lineA$="Your playlist is lacking a truly entertaining song!"
   lineB$="The project is dooomed without a chart-topper..."
  EndIf
  If negTim>675 And negTim<975
   Speak(2,1,1)
   lineA$="Record one by the "+DescribeDate$(gamDeadline,0)+" or"
   lineB$="I'll pull the plug on the entire project!"
  EndIf
  If negTim>1025 Then gamMission=15 : go=1
 EndIf
 ;16. PRODUCE ARTISTIC TRACK
 If negTopic=116
  If negTim>350 And negTim<650 
   Speak(2,1,1)
   gamMissionAlbum=gamAlbum : gamDeadline=gamDate+Rnd(4,6)
   lineA$="Your playlist is lacking a truly meaningful song!"
   lineB$="The project is dooomed without a masterpiece..."
  EndIf
  If negTim>675 And negTim<975
   Speak(2,1,1)
   lineA$="Record one by the "+DescribeDate$(gamDeadline,0)+" or"
   lineB$="I'll pull the plug on the entire project!"
  EndIf
  If negTim>1025 Then gamMission=16 : go=1
 EndIf
 ;17. SINGLE RELEASE DEADLINE
 If negTopic=117
  If negTim>350 And negTim<650 
   Speak(2,1,1) : gamMissionAlbum=gamAlbum
   gamTarget=CountSingles(gamAlbum)+1 : gamDeadline=gamDate+4
   lineA$="You haven't released enough singles from the album!"
   lineB$="We need something out there to generate a buzz..."
  EndIf
  If negTim>675 And negTim<975
   Speak(2,1,1)
   lineA$="Release more material by the "+DescribeDate$(gamDeadline,0)
   lineB$="or I'll pull the plug on the entire project!"
  EndIf
  If negTim>1025 Then gamMission=17 : go=1
 EndIf
 ;18. ALBUM RELEASE DEADLINE
 If negTopic=118
  If negTim>350 And negTim<650 
   Speak(2,1,1)
   gamMissionAlbum=gamAlbum : gamDeadline=gamDate+Rnd(4,6)
   lineA$="Why hasn't the latest album been released yet?"
   lineB$="We need to start selling copies as soon as possible!"
  EndIf
  If negTim>675 And negTim<975
   Speak(2,1,1)
   lineA$="Finish the project by the "+DescribeDate$(gamDeadline,0)
   lineB$="or I'll pull the plug on the whole thing!"
  EndIf
  If negTim>1025 Then gamMission=18 : go=1
 EndIf

 ;MISSION ACCOMPLISHED! (STANDARD)
 If negTopic=120
  If negTim>25 And negTim<325
   Speak(2,1,3)
   lineA$="Congratulations, "+charName$(gamChar)+"! You followed my"
   lineB$="advice and made your prospects better than ever..."
  EndIf
  If negTim>350 And negTim<650 And charFed(gamChar)=<4 
   Speak(2,1,3) : negPayOff=10000
   If charged=0 
    PlaySound sCash : charged=1
    gamBank=gamBank+negPayOff
   EndIf
   lineA$="As a reward for your struggle, here's a $"+GetFigure$(negPayOff)+" bonus!"
   lineB$="I'll still be watching though, so don't get complacent..."
  EndIf
  If negTim>350 And negTim<650 And charFed(gamChar)=5 
   Speak(2,1,3)
   lineA$="I wish I could offer you a reward, but at this"
   lineB$="level experience is the only reward there is!"
  EndIf
  If negTim>700 Then gamMission=0 : go=1
 EndIf
 ;MISSION ACCOMPLISHED! (FINANCIAL)
 If negTopic=121
  If negTim>25 And negTim<325
   Speak(2,1,3)
   lineA$="Congratulations, "+charName$(gamChar)+"! With $"+GetFigure$(gamBank)
   lineB$="in the bank, the future of your act is safe..."
  EndIf
  If negTim>350 And negTim<650 
   Speak(2,1,3)
   lineA$="I wish I could offer you a reward, but you're obviously"
   lineB$="capable of earning your own money! Just keep it up..."
  EndIf
  If negTim>700 Then gamMission=0 : go=1
 EndIf
 ;MISSED FAILED (PROFESSIONAL)
 If negTopic=130
  If negTim>25 And negTim<325
   Speak(2,1,1)
   lineA$="Well, "+charName$(gamChar)+", your time is up and it"
   lineB$="appears that you've failed to follow my advice..."
  EndIf
  If negTim>350 And negTim<650 
   Speak(2,1,1) : ChannelPitch chTheme,40000
   lineA$="Slackers like you don't belong at THIS label!"
   lineB$="Clean out your office and get out of my sight..."
  EndIf
  If negTim>675 Then camFoc=1 : pEyes(camFoc)=1
  If negTim>825 Then gamMission=0 : go=1
 EndIf
 ;MISSED FAILED (INDEPENDENT)
 If negTopic=131
  If negTim>25 And negTim<325
   Speak(2,1,1)
   lineA$="Well, "+charName$(gamChar)+", your time is up and it"
   lineB$="looks like you've failed to deliver the goods..."
  EndIf
  If negTim>350 And negTim<650 
   Speak(2,1,1) : ChannelPitch chTheme,40000
   lineA$="Unfortunately, this is the end of the road for you."
   lineB$="Maybe you'll put more effort into your next big idea..."
  EndIf
  If negTim>675 Then camFoc=1 : pEyes(camFoc)=1
  If negTim>825 Then gamMission=0 : go=1
 EndIf
 ;---------- DISPLAY SUBTITLES ----------
 DisplaySubtitles()
 ;---------- OPTION BOX ---------------
 If negStage=1 And negVerdict=0
  ;reflect mood
  mood=2
  If negTopic=999
   If foc=1 Then mood=1
   If foc=2 Then mood=3
  Else
   If foc=1 Then mood=3
   If foc=2 Then mood=1
  EndIf
  Speak(1,2,mood)
  ;display options
  DrawOption(1,rX#(400),rY#(520),optionA$,"")
  DrawOption(2,rX#(400),rY#(560),optionB$,"")
  ;stat reminder
  char=negChar
  If (negTopic=>25 And negTopic=<27) Or negTopic=31 Then char=negVariable
  If MouseDown(2)
   If char=gamChar Then char=negChar Else char=gamChar
  EndIf
  If char=gamChar Then DrawBandProfile(gamChar) Else DrawProfile(char)
 EndIf
 ;return camera
 If negStage=2 And negTim>10 Then camFoc=2
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect 
 DrawImage gCursor,MouseX(),MouseY()
 ;mask shaky start
 If gotim=<0 Then Loader("Please Wait","Meeting "+charName$(negChar))

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;restore sound
ChannelVolume chTheme,1.0	
FreeTimer timer
;free entities
FreeEntity world
FreeEntity cam 
FreeEntity camPivot
FreeEntity dummy
FreeEntity light
FreeEntity lightPivot
;remove characters
For cyc=1 To no_plays
 If pChar(cyc)>0
  FreeEntity p(cyc)
  For limb=1 To 50
   If pShadow(cyc,limb)>0
    FreeEntity pShadow(cyc,limb)
   EndIf
  Next
 EndIf
Next
;leave label
If negTopic=130
 gamAgreement(30+charFed(gamChar))=1
 MoveBand(gamChar,5)
 GenerateContract(gamChar)
 charPopularity(gamChar)=charPopularity(gamChar)-1
 charAttitude(gamChar)=charAttitude(gamChar)-1
 charHappiness(gamChar)=charHappiness(gamChar)-1
EndIf
;check changes
For count=1 To 5
 CheckLimits(charRoster(gamChar,count))
Next
;receive endorsements
If gamIncome(0)>0
 screen=30 : Finances(3)
EndIf
;proceed
screen=20
If negTopic=0 Then gamScroll=-((GetMonth(gamDate)-1)*125)
If (negTopic=1 And negVerdict=1) Or negTopic=131 Then screen=25
;label invasion detour
If negTopic=8 And negVerdict=1
 no_songs=1
 arenaLocation=1
 screen=50 : screenAgenda=0
EndIf
End Function

;/////////////////////////////////////////////////////////////////
;---------------------- RELATED FUNCTIONS ------------------------
;/////////////////////////////////////////////////////////////////

;ADJUST ATTITUDE
Function AdjustAttitude(char,level)
 If level=2 Then charAttitude(char)=charAttitude(char)+1 : charHappiness(char)=charHappiness(char)+1 ;2. thoroughly positive
 If level=1 Then charAttitude(char)=charAttitude(char)+1 : charHappiness(char)=charHappiness(char)-1 ;1. unhappy consent
 If level=-1 Then charAttitude(char)=charAttitude(char)-1 : charHappiness(char)=charHappiness(char)+1 ;-1. happy rebellion
 If level=-2 Then charAttitude(char)=charAttitude(char)-1 : charHappiness(char)=charHappiness(char)-1 ;-2. thoroughly negative
 ;limits
 randy=Rnd(0,1)
 If randy=0 And charHappiness(char)>90 And charHappiness(char)>charOldHappiness(char) Then charHappiness(char)=charOldHappiness(char)
 If randy=1 And charAttitude(char)>90 And charAttitude(char)>charOldAttitude(char) Then charAttitude(char)=charOldAttitude(char)
 If charAttitude(char)>99 Then charAttitude(char)=99
 If charHappiness(char)>99 Then charHappiness(char)=99
End Function

;CHANGE RELATIONSHIP
Function ChangeRelationship(char,v,relation)
 charRelationship(char,v)=relation
 charRelationship(v,char)=relation
End Function

;RANDOMIZE MEETING ANIMATIONS
Function RandomizeAnimation(cyc)
 randy=Rnd(0,5000)
 ;seated animations
 If randy=<1 And pAnim(cyc)=>1 And pAnim(cyc)=<9
  Repeat
   pAnim(cyc)=Rnd(1,9) : satisfied=1
   If negSetting=6 Or (negSetting=1 And cyc=1)
    If pAnim(cyc)=<3 Then satisfied=0
   EndIf
   If pAnim(cyc)=9 And negSetting=1 And cyc=2 Then satisfied=0
  Until satisfied=1
 EndIf
 ;standing animations 
 If pAnim(cyc)=>10 And pAnim(cyc)=<14
  If randy=<1 Then pAnim(cyc)=Rnd(10,14) 
  If randy=<10 And pSpeaking(cyc)>0 Then pAnim(cyc)=14
  If pAnim(cyc)=14 And pSpeaking(cyc)=0 Then pAnim(cyc)=Rnd(10,13) 
 EndIf
 ;activate
 If pAnim(cyc)<>pOldAnim(cyc)
  animSpeed#=Rnd#(0.1,0.3)
  Animate p(cyc),1,animSpeed#,pSeq(cyc,pAnim(cyc)),20
  pOldAnim(cyc)=pAnim(cyc)
 EndIf
End Function