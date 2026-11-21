;//////////////////////////////////////////////////////////////////////////////
;----------------------------- GRASS ROOTS: WORLD -----------------------------
;//////////////////////////////////////////////////////////////////////////////

;SET COLLISIONS
Function SetCollisions()
 ;player physics
 Collisions 1,10,2,3 ;player >>> scenery
 Collisions 1,11,2,3 ;player >>> landscape
 Collisions 1,12,2,3 ;player >>> goals 
 Collisions 2,10,2,3 ;shadows >>> scenery
 Collisions 2,11,2,3 ;shadows >>> landscape
 Collisions 2,12,2,3 ;shadows >>> goals 
 ;ball physics
 Collisions 3,10,2,3 ;ball >>> scenery
 Collisions 3,11,2,3 ;ball >>> landscape
 Collisions 3,12,2,3 ;ball >>> goals
 Collisions 4,10,2,1 ;target >>> scenery
 Collisions 4,11,2,3 ;target >>> landscape
 Collisions 4,12,2,1 ;target >>> goals
 ;camera physics
 Collisions 5,10,2,3 ;camera >>> scenery
 Collisions 5,11,2,3 ;camera >>> landscape
 Collisions 5,13,2,3 ;camera >>> water
End Function

;--------------------------------------------------------------------
;///////////////////////// LOAD LOCATION ////////////////////////////
;--------------------------------------------------------------------
Function LoadLocation()
 ;PRESET LOCATIONS
 If matchCrowd>1 And matchVenue<>1 Then matchCrowd=1
 ;stadium
 If matchVenue=1
  world=LoadAnimMesh("World/Stadium/Stadium.3ds")
  EntityType world,10,1
  If matchCrowd=<1 Then EntityTexture FindChild(world,"Seating"),tSeating(1)
  If matchCrowd=>2 Then EntityTexture FindChild(world,"Seating"),tSeating(2)
  wPitchX1#=-592 : wPitchX2#=592
  wPitchZ1#=-393 : wPitchZ2#=392
  wGoalY#=60 : wGoalWidth#=80
  wMeetY#=5.7 : wStep=1 : wNet=1
  sAtmos=Load3DSound("Sound/Ambience/Generic.wav") : chAtmosVol#=1.0
 EndIf
 ;outdoor cages
 If matchVenue=>2 And matchVenue=<4
  If matchVenue=2 Then world=LoadAnimMesh("World/Woodlands/Woodlands.3ds")
  If matchVenue=3 Then world=LoadAnimMesh("World/Hills/Hills.3ds")
  If matchVenue=4 Then world=LoadAnimMesh("World/Mountains/Mountains.3ds")
  EntityType world,10,1
  For count=1 To 4
   EntityTexture FindChild(world,"Cage0"+count),tFence(1)
  Next
  wPitchX1#=-592 : wPitchX2#=592
  wPitchZ1#=-393 : wPitchZ2#=392
  wGoalY#=60 : wGoalWidth#=80
  wMeetY#=5.7 : wStep=1 : wNet=1
  sAtmos=Load3DSound("Sound/Ambience/Tropical.wav") : chAtmosVol#=0.3
 EndIf
 ;concrete penn
 If matchVenue=5
  world=LoadAnimMesh("World/Concrete/Concrete.3ds")
  EntityType world,10,1
  For count=1 To 4
   EntityTexture FindChild(world,"Cage0"+count),tFence(1)
  Next
  wPitchX1#=-592 : wPitchX2#=592
  wPitchZ1#=-393 : wPitchZ2#=392
  wGoalY#=60 : wGoalWidth#=80
  wMeetY#=5.7 : wStep=5 : wNet=3
  sAtmos=Load3DSound("Sound/Ambience/City.wav") : chAtmosVol#=0.2
 EndIf
 ;astroturf
 If matchVenue=6
  world=LoadAnimMesh("World/Astroturf/Astroturf.3ds")
  EntityType world,10,1 
  wPitchX1#=-445 : wPitchX2#=445
  wPitchZ1#=-295 : wPitchZ2#=295
  wGoalY#=60 : wGoalWidth#=80
  wMeetY#=5.7 : wStep=1 : wNet=3 
  sAtmos=Load3DSound("Sound/Ambience/Generic.wav") : chAtmosVol#=1.0
 EndIf
 ;indoor gym
 If matchVenue=7
  world=LoadAnimMesh("World/Gym/Gym.3ds")
  EntityType world,10,1 
  wPitchX1#=-445 : wPitchX2#=445
  wPitchZ1#=-295 : wPitchZ2#=295
  wGoalY#=60 : wGoalWidth#=80
  wMeetY#=5.7 : wStep=3 : wNet=3
  sAtmos=Load3DSound("Sound/Ambience/Generic.wav") : chAtmosVol#=1.0
 EndIf
 ;village
 If matchVenue=8
  world=LoadAnimMesh("World/Village/Village.3ds")
  EntityType world,10,1 
  For count=1 To 4
   EntityTexture FindChild(world,"Wire0"+count),tFence(2)
  Next
  wPitchX1#=-445 : wPitchX2#=445
  wPitchZ1#=-295 : wPitchZ2#=295
  wGoalY#=60 : wGoalWidth#=80
  wMeetY#=6.5 : wStep=1 : wNet=0
  sAtmos=Load3DSound("Sound/Ambience/Park.wav") : chAtmosVol#=0.1
 EndIf
 ;street
 If matchVenue=9
  world=LoadAnimMesh("World/Street/Street.3ds")
  EntityType world,10,1 
  For count=1 To 2
   EntityTexture FindChild(world,"Fence0"+count),tFence(2)
  Next
  wPitchX1#=-396 : wPitchX2#=404
  wPitchZ1#=-295 : wPitchZ2#=295
  wGoalY#=65 : wGoalWidth#=60
  wMeetY#=8.5 : wStep=5 : wNet=0
  sAtmos=Load3DSound("Sound/Ambience/City.wav") : chAtmosVol#=0.25
 EndIf
 ;park
 If matchVenue=10
  world=LoadAnimMesh("World/Park/Park.3ds")
  EntityType world,10,1
  EntityTexture FindChild(world,"Fence01"),tFence(1)
  For count=2 To 5
   EntityTexture FindChild(world,"Fence0"+count),tFence(2)
  Next
  EntityFX FindChild(world,"Goal01"),4
  EntityFX FindChild(world,"Goal02"),4
  wPitchX1#=-550 : wPitchX2#=549
  wPitchZ1#=-412 : wPitchZ2#=408
  wGoalY#=70 : wGoalWidth#=60
  wMeetY#=23.5 : wStep=1 : wNet=0
  sAtmos=Load3DSound("Sound/Ambience/Park.wav") : chAtmosVol#=0.25
 EndIf
 ;beach
 If matchVenue=11
  world=LoadAnimMesh("World/Beach/Beach.3ds")
  EntityType world,10,1 
  wPitchX1#=-455 : wPitchX2#=455
  wPitchZ1#=-350 : wPitchZ2#=350
  wGoalY#=80 : wGoalWidth#=80
  wMeetY#=23 : wStep=1 : wNet=2
  sAtmos=Load3DSound("Sound/Ambience/Coast.wav") : chAtmosVol#=0.25
 EndIf
 ;plains
 If matchVenue=12
  world=LoadAnimMesh("World/Plains/Plains.3ds")
  If screen>50 
   RotateEntity world,0,90,0
   PositionEntity world,50,0,-20
  EndIf
  EntityType world,10,1
  For count=1 To 4
   EntityTexture FindChild(world,"Palm"+Dig$(count,10)),tTree(2)
   EntityType FindChild(world,"Palm"+Dig$(count,10)),0
  Next
  wPitchX1#=-503 : wPitchX2#=496
  wPitchZ1#=-400 : wPitchZ2#=400
  wGoalY#=90 : wGoalWidth#=60
  wMeetY#=12.5 : wStep=5 : wNet=0
  sAtmos=Load3DSound("Sound/Ambience/Tropical.wav") : chAtmosVol#=0.5
 EndIf
 ;tundra
 If matchVenue=13
  world=LoadAnimMesh("World/Tundra/Tundra.3ds")
  If screen>50 Then PositionEntity world,-50,0,0
  EntityType world,10,1
  wPitchX1#=-501 : wPitchX2#=498
  wPitchZ1#=-400 : wPitchZ2#=400
  wGoalY#=61 : wGoalWidth#=60
  wMeetY#=12 : wStep=5 : wNet=0
  sAtmos=Load3DSound("Sound/Ambience/Wind.wav") : chAtmosVol#=0.25
 EndIf
 ;warehouse
 If matchVenue=14
  world=LoadAnimMesh("World/Warehouse/Warehouse.3ds")
  For count=5 To 8
   HideEntity FindChild(world,"Wall0"+count)
  Next
  EntityType world,10,1 
  wPitchX1#=-446 : wPitchX2#=448
  wPitchZ1#=-349 : wPitchZ2#=351
  wGoalY#=65 : wGoalWidth#=60
  wMeetY#=5.5 : wStep=5 : wNet=0
  sAtmos=Load3DSound("Sound/Ambience/City.wav") : chAtmosVol#=0.15
 EndIf
 ;UNIVERSAL PROPERTIES
 ;identify landscape
 If FindChild(world,"Landscape")>0 Then EntityType FindChild(world,"Landscape"),11,0
 ;hide blocks
 If FindChild(world,"Block")>0 Then EntityAlpha FindChild(world,"Block"),0
 ;texture goal nets
 For count=1 To 2
  If FindChild(world,"Goal0"+count)>0 Then EntityType FindChild(world,"Goal0"+count),12,0
  If FindChild(world,"Net0"+count)>0 
   EntityType FindChild(world,"Net0"+count),12,0
   EntityTexture FindChild(world,"Net0"+count),tNet(wNet)
   If wNet=3 Then EntityAlpha FindChild(world,"Net0"+count),0.6
  EndIf
 Next
 ;texture crowd
 For count=1 To 50
  If FindChild(world,"Crowd"+Dig$(count,10))>0
   EntityTexture FindChild(world,"Crowd"+Dig$(count,10)),tCrowd(0),Rnd(0,3)
   If matchCrowd=0 Or screen<>50 Then HideEntity FindChild(world,"Crowd"+Dig$(count,10))
   EntityType FindChild(world,"Crowd"+Dig$(count,10)),0
   crowdSource#(count)=EntityY(FindChild(world,"Crowd"+Dig$(count,10)))
   crowdY#(count)=crowdSource#(count)
   crowdTY#(count)=crowdY#(count)
  EndIf
 Next
 ;texture water
 If FindChild(world,"Water")>0
  EntityTexture FindChild(world,"Water"),tWater
  EntityAlpha FindChild(world,"Water"),0.8
  EntityType FindChild(world,"Water"),13,0
 EndIf
 ;assess pitch properties
 wPitchLength#=GetDiff#(wPitchX1#,wPitchX2#)
 wPitchWidth#=GetDiff#(wPitchZ1#,wPitchZ2#) 
 wGoalX#=GetCentre#(wPitchX1#,wPitchX2#)
 wGoalZ#=GetCentre#(wPitchZ1#,wPitchZ2#)
End Function

;--------------------------------------------------------------------
;//////////////////////// LOAD ATMOSPHERE ///////////////////////////
;--------------------------------------------------------------------
Function LoadAtmos()
 ;CAMERA
 cam=CreateCamera()
 CameraViewport cam,0,0,GraphicsWidth(),GraphicsHeight()
 CameraRange cam,1,2500
 EntityType cam,5,0
 EntityRadius cam,5
 If matchSubstitute=0 
  If screen=50 Then camType=camShortcut(optCamera) : camFoc=1
  camX#=wPitchX1# : camZ#=wPitchZ1# : camY#=wGoalY# 
 EndIf
 PositionEntity cam,camX#,camY#,camZ# 
 ;pivot
 camPivot=CreatePivot()
 If matchSubstitute=0
  camPivX#=wGoalX# : camPivY#=wGoalY# : camPivZ#=wGoalZ#
 EndIf
 PositionEntity camPivot,camPivX#,camPivY#,camPivZ#
 ;assistants
 camListener=CreateListener(cam,0.0001,0.0001,0.0001)
 dummy=CreatePivot() 
 ;fog effect
 CameraFogMode cam,0 
 If optAtmos>0
  CameraFogMode cam,1
  CameraFogRange cam,wPitchLength#/2,wPitchLength#*2
 EndIf
 ;light entity
 light=CreateLight(1) 
 lightPivot=CreatePivot()
 PositionEntity light,Rnd(-300,300),Rnd(100,200),-300
 PositionEntity lightPivot,0,0,0 
 PointEntity light,lightPivot
 ;ATMOSPHERE
 ;dawn properties
 If matchAtmos=1
  ambR#=190 : ambG#=180 : ambB#=180
  lightR#=190 : lightG#=180 : lightB#=180
  atmosR#=200 : atmosG#=190 : atmosB#=190
  skyR#=250 : skyG#=240 : skyB#=240
 EndIf
 ;day properties
 If matchAtmos=2
  ambR#=200 : ambG#=200 : ambB#=200
  lightR#=200 : lightG#=200 : lightB#=200
  atmosR#=200 : atmosG#=200 : atmosB#=240
  skyR#=255 : skyG#=255 : skyB#=255
 EndIf
 ;dusk properties
 If matchAtmos=3
  ambR#=190 : ambG#=180 : ambB#=160
  lightR#=180 : lightG#=170 : lightB#=160
  atmosR#=160 : atmosG#=130 : atmosB#=100
  skyR#=250 : skyG#=240 : skyB#=230
 EndIf
 ;twilight properties
 If matchAtmos=4
  ambR#=160 : ambG#=160 : ambB#=170
  lightR#=100 : lightG#=100 : lightB#=120
  atmosR#=100 : atmosG#=90 : atmosB#=120
  skyR#=175 : skyG#=175 : skyB#=185
  If matchVenue=1 Or matchVenue=6 Or matchVenue=7 Or matchVenue=14
   lightR#=200 : lightG#=190 : lightB#=180
  EndIf
 EndIf
 ;night properties
 If matchAtmos=5
  ambR#=130 : ambG#=130 : ambB#=140
  lightR#=80 : lightG#=80 : lightB#=100
  atmosR#=50 : atmosG#=40 : atmosB#=75
  skyR#=150 : skyG#=150 : skyB#=160
  If matchVenue=1 Or matchVenue=6 Or matchVenue=7 Or matchVenue=14
   lightR#=200 : lightG#=190 : lightB#=180
  EndIf
 EndIf
 ;apply settings
 AmbientLight ambR#,ambG#,ambB#
 LightColor light,lightR#,lightG#,lightB#
 CameraFogColor cam,atmosR#,atmosG#,atmosB#
 If FindChild(world,"Sky")>0
  EntityColor FindChild(world,"Sky"),skyR#,skyG#,skyB#
 EndIf
End Function

;--------------------------------------------------------------------
;//////////////////// CAMERA OPERATIONS /////////////////////////////
;--------------------------------------------------------------------
Function Camera()
 ;store old position
 If screen=50 Then camOldX#=camX# : camOldZ#=camZ#
 ;timers
 camTim=camTim-1
 If matchState<>0 Then camTim=camTim-1
 If camTim<0 Then camTim=0
 camOverride=camOverride-1
 If camOverride<0 Then camOverride=0
 ;limit views
 If camView<1 Then camView=1
 If camView>2 Then camView=2
 ;selection
 If screen=50
  For count=1 To 10
   If KeyDown(count+1) And keytim=0 
    PlaySound sCamera : camTim=400 : camOverride=0 : keytim=20
    If camType<>camShortcut(count) Then camType=camShortcut(count) Else ZoomCamera()
   EndIf
  Next
 EndIf
 ;CAMERA TYPES
 ;manual control
 If camType=0
  If KeyDown(36) And CamConflict(36)=0 Then MoveEntity cam,-1,0,0
  If KeyDown(38) And CamConflict(38)=0 Then MoveEntity cam,1,0,0
  If KeyDown(35) And CamConflict(35)=0 Then MoveEntity cam,0,-1,0
  If KeyDown(21) And CamConflict(21)=0 Then MoveEntity cam,0,1,0
  If KeyDown(23) And CamConflict(23)=0 Then MoveEntity cam,0,0,1
  If KeyDown(37) And CamConflict(37)=0 Then MoveEntity cam,0,0,-1
  camX#=EntityX(cam) : camY#=EntityY(cam) : camZ#=EntityZ(cam)
  camOverride=0 : camView=1
 EndIf
 ;horizontal (close)
 If camType=1 Then camTX#=ballX# : camTY#=ballGround#+70 : camTZ#=ballZ#-150 : camView=1
 ;horizontal (normal)
 If camType=2 Then camTX#=ballX# : camTY#=ballGround#+85 : camTZ#=ballZ#-200 : camView=1
 ;horizontal (distant)
 If camType=3 Then camTX#=ballX# : camTY#=ballGround#+100 : camTZ#=ballZ#-250 : camView=1
 ;horizontal (static)
 If camType=4 Then camTX#=wGoalX# : camTY#=wGoalY#+75 : camTZ#=wPitchZ1#-50 : camView=1
 ;vertical (close)
 If camType=5 Then camTX#=ballX#-75 : camTY#=ballGround#+200 : camTZ#=ballZ# : camView=2
 ;vertical (normal)
 If camType=6 Then camTX#=ballX#-100 : camTY#=ballGround#+275 : camTZ#=ballZ# : camView=2
 ;vertical (distant)
 If camType=7 Then camTX#=ballX#-125 : camTY#=ballGround#+350 : camTZ#=ballZ# : camView=2
 ;vertical (static)
 If camType=8 Then camTX#=wPitchX1#-50 : camTY#=wGoalY#+150 : camTZ#=wGoalZ# : camView=2
 ;first person
 If camType=9
  camFoc=teamNearest(1)
  limb=pLimb(camFoc,1)
  PositionEntity dummy,EntityX(limb,1),pY#(camFoc)+35,EntityZ(limb,1)
  PointEntity dummy,ball
  RotateEntity dummy,0,EntityYaw(dummy),0 
  If ballHeld=camFoc Or BallProximity(camFoc,15,1) Then RotateEntity dummy,0,pA#(camFoc),0 
  MoveEntity dummy,0,0,10
  camX#=EntityX(dummy) : camY#=EntityY(dummy) : camZ#=EntityZ(dummy)
  camTX#=camX# : camTY#=camY# : camTZ#=camZ#
 EndIf
 ;spontaneous!
 If camType=10 
  camTX#=ballX# : camTY#=ballGround#+85 : camTZ#=ballZ#-200 : camView=1
  randy=Rnd(0,250)
  If randy=0 And camOverride=0
   camTempX#=Rnd(-100,100) : camTempZ#=Rnd(10,300)
   camTempY#=Rnd(5,100) : camOverride=Rnd(200,800)
  EndIf
  If camOverride>100 Then camTX#=ballX#+camTempX# : camTY#=ballGround#+camTempY# : camTZ#=ballZ#-camTempZ#
 EndIf
 ;PIVOT PLACEMENT
 ;focus on ball
 camPivTX#=ballX#
 camPivTY#=Ground#+25
 camPivTZ#=ballZ# 
 ;spot kick offsets
 If ballSpotTim>50 And camType>0 And camType<>4 And camType<>8
  If matchState=3 And camTZ#>wGoalZ#-150 Then camTZ#=wGoalZ#-150
  If matchState=>5 And matchState=<6 
   If matchState=6 Then swing=25 Else swing=50
   If teamSide(ballTeam)=1 Then camTX#=ballX#-swing : camPivTX#=ballX#+swing
   If teamSide(ballTeam)=2 Then camTX#=ballX#+swing : camPivTX#=ballX#-swing
  EndIf
 EndIf
 ;bird's eye protection
 If camView=2 And camType<>4 And camType<>8
  If camPivTX#<camX#-(camY#/10) Then camPivTX#=camX#-(camY#/10)
  If camTX#>camPivX#-(camY#/10) Then camTX#=camPivX#-(camY#/10)
 EndIf
 ;goal override
 If matchScorer>0 And matchScoreTim>0
  camPivTX#=pX#(matchScorer) : camPivTY#=pY#(matchScorer)+25 : camPivTZ#=pZ#(matchScorer) 
  If teamSide(pTeam(matchScorer))=1 Then camTX#=pX#(matchScorer)-30 Else camTX#=pX#(matchScorer)+30
  camTY#=pY#(matchScorer)+40 : camTZ#=pZ#(matchScorer)-60 : camView=1
 EndIf
 ;ending override
 If matchState=99 
  If ballX#<wGoalX# Then camTX#=wPitchX2#+100 Else camTX#=wPitchX1#-100
  If ballZ#>wGoalZ# Then camTZ#=wPitchZ1#-100 Else camTZ#=wPitchZ2#+100
  camTY#=wGoalY#-50 : camView=1
 EndIf
 ;meeting override
 If screen=52
  camPivTX#=pX#(camFoc) : camPivTY#=pY#(camFoc)+10 : camPivTZ#=pZ#(camFoc) 
  If camFoc=1 Then camTX#=pX#(camFoc)+25
  If camFoc=2 Then camTX#=pX#(camFoc)-25
  camTY#=pY#(camFoc)+12 : camTZ#=pZ#(camFoc)-15
 EndIf
 ;confrontation override
 If screen=53
  camPivTX#=pX#(camFoc) : camPivTY#=pY#(camFoc)+25 : camPivTZ#=pZ#(camFoc) 
  If camFoc=1 Then camTX#=pX#(camFoc)+25
  If camFoc=2 Then camTX#=pX#(camFoc)-25
  camTY#=pY#(camFoc)+30 : camTZ#=pZ#(camFoc)-15
 EndIf
 ;training override
 If screen=54
  camTX#=pX#(camFoc)-39 : camTY#=pY#(camFoc)+24 : camTZ#=pZ#(camFoc)-46
  camPivTX#=pX#(camFoc)+15 : camPivTY#=pY#(camFoc)+21 : camPivTZ#=pZ#(camFoc)-10
 EndIf
 ;manual override
 If camType=0 Then camTX#=camX# : camTY#=camY# : camTZ#=camZ#
 ;CAMERA OPERATION
 ;camera tracking 
 If gotim>0
  camSpeed=45
  If ballSpot>0 Then camSpeed=120
  If matchMins=matchTime And ballHalf=<1 And (matchState=-1 Or matchState=2) Then camSpeed=320
  If matchState=99 Then camSpeed=1000
  If screen<>50 Then camSpeed=150
  GetCamSpeeds(camSpeed)
  If camX#<camTX# Then camX#=camX#+camSpeedX#
  If camX#>camTX# Then camX#=camX#-(camSpeedX#*camView)
  If camY#<camTY# Then camY#=camY#+(camSpeedY#/2)
  If camY#>camTY# Then camY#=camY#-(camSpeedY#/2)
  If camZ#<camTZ# Then camZ#=camZ#+(camSpeedZ#*camView)
  If camZ#>camTZ# Then camZ#=camZ#-(camSpeedZ#*camView)
 EndIf
 ;pivot tracking 
 camSpeed=15
 If screen=50 And matchState=>3 And matchState=<6 Then camSpeed=45
 GetPivotSpeeds(camSpeed)
 If camPivX#<camPivTX# Then camPivX#=camPivX#+camSpeedX#
 If camPivX#>camPivTX# Then camPivX#=camPivX#-camSpeedX#
 If camPivY#<camPivTY# Then camPivY#=camPivY#+camSpeedY#
 If camPivY#>camPivTY# Then camPivY#=camPivY#-camSpeedY#
 If camPivZ#<camPivTZ# Then camPivZ#=camPivZ#+camSpeedZ#
 If camPivZ#>camPivTZ# Then camPivZ#=camPivZ#-camSpeedZ#
 ;position & point 
 PositionEntity camPivot,camPivX#,camPivY#,camPivZ#
 PointEntity cam,camPivot
 PositionEntity cam,camX#,camY#,camZ# 
 ;first person offset
 If screen=50 And camType=9
  If ballHeld=camFoc Or BallProximity(camFoc,15,1) Then RotateEntity cam,0,pA#(camFoc),0 
 EndIf
End Function

;ZOOM CAMERA TO TARGET
Function ZoomCamera()
 camX#=camTX#
 camY#=camTY#
 camZ#=camTZ#
End Function

;CALCULATE SMOOTH CAMERA SPEEDS
Function GetCamSpeeds(factor)
 ;calculate differences & identify leader
 camDiffX#=GetDiff#(camX#,camTX#)
 camLead#=camDiffX# : lead=1
 camDiffY#=GetDiff#(camY#,camTY#) 
 If camDiffY#>camLead# Then camLead#=camDiffY# : lead=2
 camDiffZ#=GetDiff#(camZ#,camTZ#)
 If camDiffZ#>camLead# Then camLead#=camDiffZ# : lead=3
 ;make anchor speed from leading difference
 camAnchor#=camLead#/factor
 ;calculate respective speeds
 If lead=1 Then camSpeedX#=camAnchor# Else camSpeedX#=camAnchor#*(camDiffX#/camLead#)
 If lead=2 Then camSpeedY#=camAnchor# Else camSpeedY#=camAnchor#*(camDiffY#/camLead#)
 If lead=3 Then camSpeedZ#=camAnchor# Else camSpeedZ#=camAnchor#*(camDiffZ#/camLead#)
End Function

;CALCULATE SMOOTH PIVOT SPEEDS
Function GetPivotSpeeds(factor)
 ;calculate differences & identify leader
 camDiffX#=GetDiff#(camPivX#,camPivTX#)
 camLead#=camDiffX# : lead=1
 camDiffY#=GetDiff#(camPivY#,camPivTY#) 
 If camDiffY#>camLead# Then camLead#=camDiffY# : lead=2
 camDiffZ#=GetDiff#(camPivZ#,camPivTZ#)
 If camDiffZ#>camLead# Then camLead#=camDiffZ# : lead=3
 ;make anchor speed from leading difference
 camAnchor#=camLead#/factor
 ;calculate respective speeds
 If lead=1 Then camSpeedX#=camAnchor# Else camSpeedX#=camAnchor#*(camDiffX#/camLead#)
 If lead=2 Then camSpeedY#=camAnchor# Else camSpeedY#=camAnchor#*(camDiffY#/camLead#)
 If lead=3 Then camSpeedZ#=camAnchor# Else camSpeedZ#=camAnchor#*(camDiffZ#/camLead#)
End Function

;RESET DUMMY (in terms of target)
Function ResetDummy(cyc)
 PositionEntity dummy,pX#(cyc),pY#(cyc),pZ#(cyc)
 RotateEntity dummy,0,pA#(cyc),0
End Function

;CAMERA vs CONTROL CONFLICTS?
Function CamConflict(command)
 conflict=0
 If command=keyShoot Or command=keyPass Or command=keyLob Then conflict=1
 Return conflict
End Function

;PLAYER VISIBLE BY CAMERA?
Function PlayerVisible(cyc)
 visible=1
 If pControl(cyc)>0
  If camView=1 Then distance#=GetDistance#(camX#,camZ#,ballX#,ballZ#)
  If camView=2 Then distance#=GetDiff#(ballY#,camY#)
  distX#=distance# : distZ#=distance#
  If camView=1 Then distZ#=distZ#-(distZ#/3)
  If pX#(cyc)<ballX#-distX# Or pX#(cyc)>ballX#+distX# Or pZ#(cyc)<ballZ#-distZ# Or pZ#(cyc)>ballZ#+distX# Then visible=0
 EndIf
 Return visible
End Function