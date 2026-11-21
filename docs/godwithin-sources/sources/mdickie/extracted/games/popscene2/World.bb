;//////////////////////////////////////////////////////////////////////////////
;------------------------------ POPSCENE 2: WORLD -----------------------------
;//////////////////////////////////////////////////////////////////////////////

;-----------------------------------------------------------------------
;////////////////////////// LOAD LOCATION //////////////////////////////
;-----------------------------------------------------------------------
Function LoadLocation()
 ;office
 If arenaLocation=1
  world=LoadAnimMesh("World/Office/Office.3ds")
  EntityAlpha FindChild(world,"Window"),0.5 
  HideEntity FindChild(world,"BigChair02")
  RotateEntity world,0,180,0
  arenaStageX#=0 : arenaStageY#=5 : arenaStageZ#=30
  arenaNorth#=100 : arenaSouth#=-100
  arenaWest#=-100 : arenaEast#=100
  arenaGround#=7 : arenaCeiling#=80
  no_crowders=0 : arenaAtmos=1
  CameraFogRange cam,750,2000
  sAtmos=LoadSound("Sound/Atmosphere/Generic.wav")
 EndIf
 ;courtroom
 If arenaLocation=2
  world=LoadAnimMesh("World/Court/Court.3ds") 
  arenaStageX#=6 : arenaStageY#=3 : arenaStageZ#=-50
  arenaNorth#=160 : arenaSouth#=-270
  arenaWest#=-165 : arenaEast#=175
  arenaGround#=5 : arenaCeiling#=110
  no_crowders=15 : arenaAtmos=0
  sAtmos=LoadSound("Sound/Atmosphere/Generic.wav")
 EndIf
 ;recording studio
 If arenaLocation=3
  world=LoadAnimMesh("World/Studio/Studio.3ds") 
  EntityAlpha FindChild(world,"Window01"),0.25
  HideEntity FindChild(world,"Chair04")
  HideEntity FindChild(world,"Chair05")
  arenaStageX#=0 : arenaStageY#=2 : arenaStageZ#=-30
  arenaNorth#=71 : arenaSouth#=-156
  arenaWest#=-175 : arenaEast#=83
  arenaGround#=25 : arenaCeiling#=84
  no_crowders=0 : arenaAtmos=0
  sAtmos=LoadSound("Sound/Atmosphere/Generic.wav")
 EndIf
 ;store
 If arenaLocation=4
  world=LoadAnimMesh("World/Store/Store.3ds") 
  For count=1 To 4
   EntityAlpha FindChild(world,"Window"+Dig$(count,10)),0.25
  Next
  arenaStageX#=10 : arenaStageY#=28.5 : arenaStageZ#=-70
  arenaNorth#=185 : arenaSouth#=-280
  arenaWest#=-150 : arenaEast#=145
  arenaGround#=30 : arenaCeiling#=125
  no_crowders=19 : arenaAtmos=1
  CameraFogRange cam,750,1500
  sAtmos=LoadSound("Sound/Atmosphere/Generic.wav")
 EndIf
 ;suburban street
 If arenaLocation=5
  world=LoadAnimMesh("World/Street/Street.3ds") 
  arenaStageX#=18 : arenaStageY#=27.5 : arenaStageZ#=20
  arenaNorth#=400 : arenaSouth#=-400
  arenaWest#=-200 : arenaEast#=190
  arenaGround#=30 : arenaCeiling#=175
  no_crowders=25 : arenaAtmos=2 
  CameraFogRange cam,750,2000
  sAtmos=LoadSound("Sound/Atmosphere/City.wav")
 EndIf
 ;ghetto
 If arenaLocation=6
  world=LoadAnimMesh("World/Ghetto/Ghetto.3ds") 
  For count=1 To 5
   EntityTexture FindChild(world,"Fence0"+count),tFence
  Next
  arenaStageX#=0 : arenaStageY#=9.5 : arenaStageZ#=0
  arenaNorth#=90 : arenaSouth#=-435
  arenaWest#=-275 : arenaEast#=275
  arenaGround#=12 : arenaCeiling#=150
  no_crowders=25 : arenaAtmos=2 
  CameraFogRange cam,500,1750
  sAtmos=LoadSound("Sound/Atmosphere/City.wav")
 EndIf 
 ;beach
 If arenaLocation=7
  world=LoadAnimMesh("World/Beach/Beach.3ds") 
  EntityAlpha FindChild(world,"Water"),0.9
  arenaStageX#=10 : arenaStageY#=54.5 : arenaStageZ#=100
  arenaNorth#=250 : arenaSouth#=-350
  arenaWest#=-300 : arenaEast#=300
  arenaGround#=55 : arenaCeiling#=175
  no_crowders=36 : arenaAtmos=2 
  CameraRange cam,1,2500
  CameraFogRange cam,1000,2000
  sAtmos=LoadSound("Sound/Atmosphere/Coast.wav")
 EndIf
 ;military base
 If arenaLocation=8
  world=LoadAnimMesh("World/Base/Base.3ds") 
  EntityTexture FindChild(world,"Trees"),tPlant(3)
  For count=1 To 2
   EntityTexture FindChild(world,"Fence0"+count),tFence
  Next
  arenaStageX#=0 : arenaStageY#=12 : arenaStageZ#=50
  arenaNorth#=170 : arenaSouth#=-370
  arenaWest#=-270 : arenaEast#=270
  arenaGround#=15 : arenaCeiling#=150
  no_crowders=19 : arenaAtmos=2 
  CameraFogRange cam,750,1500
  sAtmos=LoadSound("Sound/Atmosphere/Industrial.wav")
 EndIf
 ;prison
 If arenaLocation=9
  world=LoadAnimMesh("World/Prison/Prison.3ds") 
  arenaStageX#=0 : arenaStageY#=12 : arenaStageZ#=-60
  arenaNorth#=200 : arenaSouth#=-335
  arenaWest#=-140 : arenaEast#=140
  arenaGround#=15 : arenaCeiling#=175
  no_crowders=27 : arenaAtmos=0
  sAtmos=LoadSound("Sound/Atmosphere/Generic.wav")
 EndIf
 ;warehouse
 If arenaLocation=10
  world=LoadAnimMesh("World/Warehouse/Warehouse.3ds")
  arenaStageX#=0 : arenaStageY#=6 : arenaStageZ#=30
  arenaNorth#=150 : arenaSouth#=-800
  arenaWest#=-380 : arenaEast#=380
  arenaGround#=8 : arenaCeiling#=150
  no_crowders=36 : arenaAtmos=1
  CameraFogRange cam,500,1500
  sAtmos=LoadSound("Sound/Atmosphere/Industrial.wav")
 EndIf
 ;gymn
 If arenaLocation=11
  world=LoadAnimMesh("World/Gym/Gym.3ds")
  For count=1 To 2
   EntityAlpha FindChild(world,"Net0"+count),0.75
  Next
  arenaStageX#=0 : arenaStageY#=6 : arenaStageZ#=85
  arenaNorth#=285 : arenaSouth#=-700
  arenaWest#=-370 : arenaEast#=370
  arenaGround#=8 : arenaCeiling#=150
  no_crowders=36 : arenaAtmos=0
  CameraFogRange cam,500,1500
  sAtmos=LoadSound("Sound/Atmosphere/Generic.wav")
 EndIf
 ;cafetaria
 If arenaLocation=12
  world=LoadAnimMesh("World/Cafetaria/Cafetaria.3ds") 
  For count=1 To 4
   EntityAlpha FindChild(world,"Window"+Dig$(count,10)),0.5
  Next
  arenaStageX#=5 : arenaStageY#=11 : arenaStageZ#=0
  arenaNorth#=150 : arenaSouth#=-320
  arenaWest#=-250 : arenaEast#=250
  arenaGround#=15 : arenaCeiling#=135
  no_crowders=15 : arenaAtmos=0
  sAtmos=LoadSound("Sound/Atmosphere/Social.wav")
 EndIf
 ;bar
 If arenaLocation=13
  world=LoadAnimMesh("World/Bar/Bar.3ds") 
  For count=1 To 12
   EntityAlpha FindChild(world,"Bottle"+Dig$(count,10)),0.9
  Next
  arenaStageX#=135 : arenaStageY#=19 : arenaStageZ#=170
  arenaNorth#=278 : arenaSouth#=-275
  arenaWest#=-255 : arenaEast#=255
  arenaGround#=20 : arenaCeiling#=100
  no_crowders=41 : arenaAtmos=0
  sAtmos=LoadSound("Sound/Atmosphere/Social.wav")
 EndIf
 ;TV show
 If arenaLocation=14
  world=LoadAnimMesh("World/TV Show/TV Show.3ds") 
  EntityTexture FindChild(world,"Girders"),tGirder
  arenaStageX#=0 : arenaStageY#=30 : arenaStageZ#=20
  arenaNorth#=120 : arenaSouth#=-275
  arenaWest#=-120 : arenaEast#=120
  arenaGround#=31 : arenaCeiling#=125
  no_crowders=16 : arenaAtmos=0
  sAtmos=LoadSound("Sound/Atmosphere/Generic.wav")
 EndIf
 ;cinema
 If arenaLocation=15
  world=LoadAnimMesh("World/Cinema/Cinema.3ds") 
  EntityTexture FindChild(world,"Girders"),tGirder
  arenaStageX#=0 : arenaStageY#=12 : arenaStageZ#=20
  arenaNorth#=105 : arenaSouth#=-300
  arenaWest#=-135 : arenaEast#=135
  arenaGround#=20 : arenaCeiling#=150
  no_crowders=22 : arenaAtmos=0
  sAtmos=LoadSound("Sound/Atmosphere/Generic.wav")
 EndIf
 ;hall
 If arenaLocation=16
  world=LoadAnimMesh("World/Hall/Hall.3ds") 
  EntityTexture FindChild(world,"Girders"),tGirder
  arenaStageX#=0 : arenaStageY#=31 : arenaStageZ#=150
  arenaNorth#=255 : arenaSouth#=-255
  arenaWest#=-155 : arenaEast#=155
  arenaGround#=32 : arenaCeiling#=100
  no_crowders=25 : arenaAtmos=0
  sAtmos=LoadSound("Sound/Atmosphere/Generic.wav")
 EndIf
 ;stadium
 If arenaLocation=17
  world=LoadAnimMesh("World/Stadium/Stadium.3ds") 
  EntityTexture FindChild(world,"Girders"),tGirder
  arenaStageX#=0 : arenaStageY#=28 : arenaStageZ#=210 
  arenaNorth#=310 : arenaSouth#=-210
  arenaWest#=-210 : arenaEast#=210
  arenaGround#=30 : arenaCeiling#=130
  no_crowders=148 : arenaAtmos=0
  CameraFogRange cam,750,1500
  sAtmos=LoadSound("Sound/Atmosphere/Generic.wav")
 EndIf
 ;wrestling ring
 If arenaLocation=18
  world=LoadAnimMesh("World/Ring/Ring.3ds") 
  EntityTexture FindChild(world,"Girders"),tGirder
  arenaStageX#=0 : arenaStageY#=26 : arenaStageZ#=-20 
  arenaNorth#=210 : arenaSouth#=-210
  arenaWest#=-210 : arenaEast#=210
  arenaGround#=30 : arenaCeiling#=130
  no_crowders=176 : arenaAtmos=0
  sAtmos=LoadSound("Sound/Atmosphere/Generic.wav")
 EndIf
 ;outdoor festival
 If arenaLocation=19
  world=LoadAnimMesh("World/Festival/Festival.3ds") 
  arenaStageX#=0 : arenaStageY#=46 : arenaStageZ#=245
  arenaNorth#=350 : arenaSouth#=-475
  arenaWest#=-310 : arenaEast#=310
  arenaGround#=48 : arenaCeiling#=175
  no_crowders=72 : arenaAtmos=2 
  CameraFogRange cam,750,2000
  sAtmos=LoadSound("Sound/Atmosphere/City.wav")
 EndIf
 ;beach festival
 If arenaLocation=20
  world=LoadAnimMesh("World/Beach Festival/Beach Festival.3ds") 
  EntityAlpha FindChild(world,"Water"),0.9
  arenaStageX#=0 : arenaStageY#=46 : arenaStageZ#=245
  arenaNorth#=350 : arenaSouth#=-475
  arenaWest#=-310 : arenaEast#=310
  arenaGround#=48 : arenaCeiling#=175
  no_crowders=72 : arenaAtmos=2 
  CameraFogRange cam,750,2000
  sAtmos=LoadSound("Sound/Atmosphere/Coast.wav")
 EndIf
 ;universal properties
 PrepareScenery()
 ;additional video
 tVideo(6)=LoadTexture("World/Videos/Label0"+charFed(gamChar)+".JPG") 
 ;crowd cut-out's
 If no_crowders=0 Then arenaAttendance=0 
 If no_crowders>0
  For count=1 To no_crowders
   If FindChild(world,"Crowd"+Dig$(count,100))>0
    EntityTexture FindChild(world,"Crowd"+Dig$(count,100)),tCrowd(Rnd(1,5))
    crowdSource#(count)=EntityY(FindChild(world,"Crowd"+Dig$(count,100)))
    crowdY#(count)=crowdSource#(count)
    crowdTY#(count)=crowdY#(count)
    If count>PercentOf#(no_crowders,arenaAttendance)
     HideEntity FindChild(world,"Crowd"+Dig$(count,100))
     If (arenaLocation=19 Or arenaLocation=20) And count>21 Then HideEntity FindChild(world,"Barrier02")
    EndIf
   EndIf
  Next
 EndIf
 ;crowd noise
 LoopSound sCrowd
 chCrowd=PlaySound(sCrowd)
 crowdVol#=0.5 : crowdVolTarget#=crowdVol#
 crowdPitch#=44100 : crowdPitchTarget#=crowdPitch# 
 attendance#=25+PercentOf#(75,arenaAttendance)
 If arenaAttendance=0 Then attendance#=0
 ChannelVolume chCrowd,PercentOf#(crowdVol#,attendance#)
 ChannelPitch chCrowd,crowdPitch#
 ;add background noise
 LoopSound sAtmos
 chAtmos=PlaySound(sAtmos)
 ChannelVolume chAtmos,0.25
 ;reposition camera
 camX#=Rnd(arenaWest#,arenaEast#) : camTX#=camX#
 camY#=Rnd(arenaGround#,arenaCeiling#) : camTY#=camY#
 camZ#=Rnd(arenaSouth#,arenaNorth#) : camTZ#=camZ#
End Function

;APPLY UNIVERSAL SCENERY
Function PrepareScenery()
 ;plants
 For count=1 To 50
  If FindChild(world,"Leaves"+Dig$(count,10))>0
   EntityTexture FindChild(world,"Leaves"+Dig$(count,10)),tPlant(1)
  EndIf
  If FindChild(world,"Bush"+Dig$(count,10))>0
   EntityTexture FindChild(world,"Bush"+Dig$(count,10)),tPlant(1)
  EndIf
  If FindChild(world,"Fern"+Dig$(count,10))>0
   EntityTexture FindChild(world,"Fern"+Dig$(count,10)),tPlant(2)
  EndIf
  If FindChild(world,"Palm"+Dig$(count,10))>0
   EntityTexture FindChild(world,"Palm"+Dig$(count,10)),tPlant(2)
  EndIf
 Next
 ;luminous signs
 For count=1 To 20
  If FindChild(world,"Sign"+Dig$(count,10))>0
   EntityFX FindChild(world,"Sign"+Dig$(count,10)),1
  EndIf
 Next
 ;light bulbs
 For count=1 To 100
  If FindChild(world,"Bulb"+Dig$(count,10))>0
   EntityFX FindChild(world,"Bulb"+Dig$(count,10)),9
   EntityShininess FindChild(world,"Bulb"+Dig$(count,10)),1.0
  EndIf
 Next
 ;video screens
 For count=1 To 10
  If FindChild(world,"Screen"+Dig$(count,10))>0
   EntityTexture FindChild(world,"Screen"+Dig$(count,10)),tScreen,0,1
   If screen=50 Then EntityFX FindChild(world,"Screen"+Dig$(count,10)),1
  EndIf
  videoScreen(count)=0 : videoOldScreen(count)=-1
 Next
End Function

;--------------------------------------------------------------------
;/////////////////////////// ATMOSPHERE /////////////////////////////
;--------------------------------------------------------------------
;LOAD ATMOSPHERE
Function LoadAtmos()
 ;CAMERA(S)
 cam=CreateCamera()
 CameraViewport cam,0,0,GraphicsWidth(),GraphicsHeight()
 CameraZoom cam,1.5
 camX#=0 : camY#=50 : camZ#=0
 camPivX#=0 : camPivY#=30 : camPivZ#=0 
 camTX#=camX# : camTY#=camY# : camTZ#=camZ#
 PositionEntity cam,camX#,camY#,camZ# 
 camFoc=1
 If screenAgenda=2 Then camType=13 Else camType=10
 camAccel=100 : camPivAccel=100
 ;pivot
 dummy=CreatePivot()
 camPivot=CreatePivot() 
 PositionEntity camPivot,camPivX#,camPivY#,camPivZ#
 ;fog effect
 CameraRange cam,1,2000 
 If optFog>0
  CameraFogMode cam,1
  CameraFogRange cam,250,1000
 EndIf
 ;lighting
 light=CreateLight(3)
 lightPivot=CreatePivot()
 ambR#=0 : ambG#=0 : ambB#=0
 atmosR#=0 : atmosG#=0 : atmosB#=0
 lightR#=0 : lightG#=0 : lightB#=0
 ambTR#=220 : ambTG#=210 : ambTB#=200
 atmosTR#=160 : atmosTG#=130 : atmosTB#=100
 lightTR#=250 : lightTG#=230 : lightTB#=150 
End Function

;MANAGE ATMOSPHERE
Function ManageAtmos()
 ;randomize colours
 randy=Rnd(0,50)
 If randy=0 Then ambTR#=Rnd(0,255) : ambTG#=Rnd(0,255) : ambTB#=Rnd(0,255)
 If randy=1 Then atmosTR#=Rnd(0,255) : atmosTG#=Rnd(0,255) : atmosTB#=Rnd(0,255) 
 If randy=2 Then lightTR#=Rnd(0,255) : lightTG#=Rnd(0,255) : lightTB#=Rnd(0,255) 
 ;light movement
 randy=Rnd(0,50)
 If (randy=0 And songPlay<>0 And arenaAtmos=<1) Or gotim<0
  PositionEntity light,arenaStageX#+Rnd(-100,100),arenaStageY#+75,arenaStageZ#+Rnd(-100,100)
  PositionEntity lightPivot,arenaStageX#+Rnd(-100,100),arenaStageY#,arenaStageZ#+Rnd(-100,100)
  PointEntity light,lightPivot
 EndIf
 ;normal override
 If songPlay=0 Or arenaAtmos=2
  ambTR#=220 : ambTG#=210 : ambTB#=200
  atmosTR#=160 : atmosTG#=130 : atmosTB#=100;atmosTR#=200 : atmosTG#=200 : atmosTB#=240
  lightTR#=250 : lightTG#=230 : lightTB#=150 
 EndIf
 If arenaAtmos=1 Then atmosTR#=160 : atmosTG#=130 : atmosTB#=100
 ;apply ambience
 changer#=5.0
 If gotim=<100 Then changer#=PercentOf#(changer#,gotim)
 If gotim<0 Then changer#=0
 If ambR#<ambTR# Then ambR#=ambR#+changer#
 If ambR#>ambTR# Then ambR#=ambR#-changer#
 If ambG#<ambTG# Then ambG#=ambG#+changer#
 If ambG#>ambTG# Then ambG#=ambG#-changer#
 If ambB#<ambTB# Then ambB#=ambB#+changer#
 If ambB#>ambTB# Then ambB#=ambB#-changer# 
 AmbientLight ambR#,ambG#,ambB#
 ;apply atmosphere
 If atmosR#<atmosTR# Then atmosR#=atmosR#+changer#
 If atmosR#>atmosTR# Then atmosR#=atmosR#-changer#
 If atmosG#<atmosTG# Then atmosG#=atmosG#+changer#
 If atmosG#>atmosTG# Then atmosG#=atmosG#-changer#
 If atmosB#<atmosTB# Then atmosB#=atmosB#+changer#
 If atmosB#>atmosTB# Then atmosB#=atmosB#-changer# 
 CameraFogColor cam,atmosR#,atmosG#,atmosB#
 ;apply lighting
 If lightR#<lightTR# Then lightR#=lightR#+changer#
 If lightR#>lightTR# Then lightR#=lightR#-changer#
 If lightG#<lightTG# Then lightG#=lightG#+changer#
 If lightG#>lightTG# Then lightG#=lightG#-changer#
 If lightB#<lightTB# Then lightB#=lightB#+changer#
 If lightB#>lightTB# Then lightB#=lightB#-changer# 
 LightColor light,lightR#,lightG#,lightB#
End Function

;GENERATE ATTENDANCE
Function GenerateAttendance(band,venue)
 attendance=0
 cut=(AveragePopularity(band)-40)*2
 If cut<10 Then cut=10
 If cut>100 Then cut=100
 attendance=Int(PercentOf#(arenaCapacity(venue),cut))
 repper=Int(GetPercent#(AverageReputation(band)-25,75))
 attendance=Rnd(Int(PercentOf#(attendance,repper)),attendance)
 Return attendance
End Function

;CROWD MANAGEMENT
Function ManageCrowd()
 ;fluctuate volume
 randy=Rnd(0,1000)
 If randy=<1 Then crowdVolTarget#=Rnd(0.5,1.0)
 If crowdVol#>crowdVolTarget# Then crowdVol#=crowdVol#-0.00025
 If crowdVol#<crowdVolTarget# Then crowdVol#=crowdVol#+0.00025
 attendance#=25+arenaAttendance
 If attendance#>100 Then attendance#=100
 If arenaCapacity(arenaLocation)>2000 And arenaCapacity(arenaLocation)<10000 Then attendance#=attendance#-(attendance#/4)
 If arenaCapacity(arenaLocation)=<2000 Then attendance#=attendance#/2 
 If arenaAttendance=0 Then attendance#=0
 ChannelVolume chCrowd,PercentOf#(crowdVol#,attendance#)
 ;fluctuate pitch
 randy=Rnd(0,1000)
 If randy=0 Then crowdPitchTarget#=Rnd(35000,48000)
 If randy=1 Then crowdPitchTarget#=44100
 If crowdPitch#>crowdPitchTarget# Then crowdPitch#=crowdPitch#-5
 If crowdPitch#<crowdPitchTarget# Then crowdPitch#=crowdPitch#+5
 ChannelPitch chCrowd,crowdPitch#
 ;animate cut-out's
 If arenaAttendance>0 And no_crowders>0 And optCrowdAnim=1
  For cyc=1 To no_crowders
   If FindChild(world,"Crowd"+Dig$(cyc,100))>0
    randy=Rnd(0,8)  
    If randy=0 Then crowdTY#(cyc)=crowdSource#(cyc)+Rnd(-1.0,1.0)
    If randy=1 And songPlay<>0 Then crowdTY#(cyc)=crowdSource#(cyc)+Rnd(-1.0,2.0)
    If crowdY#(cyc)<crowdTY#(cyc) Then crowdY#(cyc)=crowdY#(cyc)+0.125
    If crowdY#(cyc)>crowdTY#(cyc) Then crowdY#(cyc)=crowdY#(cyc)-0.125
    If crowdY#(cyc)<crowdTY#(cyc)-0.075 Or crowdY#(cyc)>crowdTY#(cyc)+0.075
     limb=FindChild(world,"Crowd"+Dig$(cyc,100))
     PositionEntity limb,EntityX(limb),crowdY#(cyc),EntityZ(limb)
    EndIf
   EndIf
  Next
 EndIf
End Function

;VIDEO DISPLAYS
Function VideoScreens()
 For count=1 To 10
  If FindChild(world,"Screen"+Dig$(count,10))>0
   ;change image
   randy=Rnd(-1,1000)
   If randy=<6 Then videoScreen(count)=randy
   If randy=>7 And randy=<12 Then videoScreen(count)=Rnd(10,12)
   If videoScreen(count)<0 Then videoScreen(count)=0
   ;apply to screen
   If videoScreen(count)<>videoOldScreen(count)
    EntityTexture FindChild(world,"Screen"+Dig$(count,10)),tVideo(videoScreen(count)),0,1
    EntityTexture FindChild(world,"Screen"+Dig$(count,10)),tScreenOverlay,0,2
    videoOldScreen(count)=videoScreen(count)
   EndIf
   ;shake noise
   randy=Rnd(0,4)
   If randy=0 And videoScreen(count)=0 Then PositionTexture tVideo(0),1,Rnd(0.0,2.0)
  EndIf
 Next
End Function

;--------------------------------------------------------------------
;//////////////////// CAMERA OPERATIONS /////////////////////////////
;--------------------------------------------------------------------
Function Camera()
 ;store old position
 camOldX#=camX# : camOldY#=camY# : camOldZ#=camZ#
 ;ESTABLISH FOCUS
 ;focus on character
 If camFoc>0
  camPivTX#=pX#(camFoc) : camPivTZ#=pZ#(camFoc) 
  camPivTY#=EyeLevel#(camFoc)
 Else
  camPivTX#=arenaStageX# : camPivTZ#=arenaStageZ#
  camPivTY#=arenaStageY#+25
 EndIf
 ;GET TARGET POSITION
 ;manual control
 If KeyDown(203) Then camType=0
 If KeyDown(205) Then camType=0
 If KeyDown(200) Then camType=0
 If KeyDown(208) Then camType=0
 If KeyDown(30) Then camType=0
 If KeyDown(44) Then camType=0
 If camType=0
  If KeyDown(203) Then MoveEntity cam,-1,0,0
  If KeyDown(205) Then MoveEntity cam,1,0,0
  If KeyDown(200) Then MoveEntity cam,0,0,1
  If KeyDown(208) Then MoveEntity cam,0,0,-1
  If KeyDown(30) Then MoveEntity cam,0,1,0
  If KeyDown(44) Then MoveEntity cam,0,-1,0
  camX#=EntityX(cam) : camTX#=camX#
  camY#=EntityY(cam) : camTY#=camY#
  camZ#=EntityZ(cam) : camTZ#=camZ#
 EndIf 
 ;cut-scene head shot
 If camType=10 And camFoc>0
  nearestSide=NearestSideTo(camFoc,camX#,camZ#)
  PositionEntity dummy,camPivTX#,camPivTY#,camPivTZ#
  RotateEntity dummy,0,pA#(camFoc),0
  swing#=0 : elevation#=5 : zoom#=35
  If screen=50
   elevation#=5 : zoom#=40
   If nearestSide=1 Then swing#=-15 Else swing#=15
  EndIf
  If screen=52 Or screen=53 Or screen=56 Or screen=57
   If camFoc=2 Or camFoc=4 Then swing#=-15 Else swing#=15
  EndIf
  If screen=54
   If camFoc=2 Then swing#=15 Else swing#=-15
  EndIf
  If screen=55
   If camFoc=1 Or camFoc=4 Then swing#=-15
   If camFoc=2 Or camFoc=5 Then swing#=15
  EndIf
  MoveEntity dummy,swing#,elevation#,zoom#
  camTX#=EntityX(dummy) : camTY#=EntityY(dummy) : camTZ#=EntityZ(dummy)  
  camA#=CleanAngle#(EntityYaw(cam,1))
 EndIf
 ;spontaneous
 If camType=11
  If Reached(camX#,camTX#,5) And Reached(camZ#,camTZ#,5) Then static=1 Else static=0
  randy=Rnd(0,1000)
  If randy=<1 Or gotim=0 Or static=1
   randy=Rnd(0,2) 
   If randy=<1
    camTX#=arenaStageX#+Rnd(-100,100)
    camTY#=arenaStageY#+Rnd(0,30)
    camTZ#=arenaStageZ#+Rnd(-100,100)
   Else 
    camTX#=Rnd(arenaWest#,arenaEast#)
    camTY#=Rnd(arenaGround#,arenaCeiling#)
    camTZ#=Rnd(arenaSouth#,arenaNorth#)
   EndIf
   camAccel=0
  EndIf
 EndIf
 ;ending retreat
 If camType=12
  camX#=camX#-0.5 : camY#=camY#+0.25 : camZ#=camZ#-0.5
  camTX#=camX# : camTY#=camY# : camTZ#=camZ#
  ;camTX#=arenaWest# : camTY#=arenaCeiling# : camTZ#=arenaSouth#
 EndIf
 ;studio retreat
 If camType=13 Then camTX#=75 : camTY#=35 : camTZ#=-135 
 ;PURSUE TARGETS
 ;target limits
 If camTX#<arenaWest# Then camTX#=arenaWest#
 If camTX#>arenaEast# Then camTX#=arenaEast#
 If camTY#<arenaGround# Then camTY#=arenaGround#
 If camTY#>arenaCeiling# Then camTY#=arenaCeiling# 
 If camTZ#<arenaSouth# Then camTZ#=arenaSouth#
 If camTZ#>arenaNorth# Then camTZ#=arenaNorth# 
 ;camera tracking 
 If gotim>0 
  speeder=60
  If screen=50 
   speeder=120-gotim
   If speeder<60 Then speeder=60
   If camType=>11 And camType=<13 Then speeder=speeder*2
  EndIf
  GetSmoothSpeeds(camX#,camTX#,camY#,camTY#,camZ#,camTZ#,speeder)
  camAccel=camAccel+2
  If camAccel>100 Then camAccel=100
  If screen<>50 Then camAccel=100
  speedX#=PercentOf#(speedX#,camAccel)
  speedY#=PercentOf#(speedY#,camAccel)
  speedZ#=PercentOf#(speedZ#,camAccel)
  If camX#<camTX# Then camX#=camX#+speedX#
  If camX#>camTX# Then camX#=camX#-speedX#
  If camY#<camTY# Then camY#=camY#+(speedY#/2)
  If camY#>camTY# Then camY#=camY#-(speedY#/2)
  If camZ#<camTZ# Then camZ#=camZ#+speedZ#
  If camZ#>camTZ# Then camZ#=camZ#-speedZ#
 EndIf
 ;limits
 If camX#<arenaWest# Then camX#=arenaWest#
 If camX#>arenaEast# Then camX#=arenaEast#
 If camY#<arenaGround# Then camY#=arenaGround#
 If camY#>arenaCeiling# Then camY#=arenaCeiling# 
 If camZ#<arenaSouth# Then camZ#=arenaSouth#
 If camZ#>arenaNorth# Then camZ#=arenaNorth# 
 ;pivot tracking 
 speeder=30
 GetSmoothSpeeds(camPivX#,camPivTX#,camPivY#,camPivTY#,camPivZ#,camPivTZ#,speeder)
 camPivAccel=camPivAccel+1
 If camPivAccel>100 Then camPivAccel=100
 If screen<>50 Then camPivAccel=100 
 speedX#=PercentOf#(speedX#,camPivAccel)
 speedY#=PercentOf#(speedY#,camPivAccel)
 speedZ#=PercentOf#(speedZ#,camPivAccel)
 If camPivX#<camPivTX# Then camPivX#=camPivX#+speedX#
 If camPivX#>camPivTX# Then camPivX#=camPivX#-speedX#
 If camPivY#<camPivTY# Then camPivY#=camPivY#+speedY#
 If camPivY#>camPivTY# Then camPivY#=camPivY#-speedY#
 If camPivZ#<camPivTZ# Then camPivZ#=camPivZ#+speedZ#
 If camPivZ#>camPivTZ# Then camPivZ#=camPivZ#-speedZ#
 ;position & point 
 PositionEntity camPivot,camPivX#,camPivY#,camPivZ#
 PointEntity cam,camPivot
 PositionEntity cam,camX#,camY#,camZ# 
End Function

;GET SUITABLE HEIGHT FOR FOCUSING
Function EyeLevel#(cyc)
 ;standing height
 height#=pY#(cyc)+(25+(charHeight(pChar(cyc))/3))
 ;seated height
 If screen=50 And pRole(cyc)=0 Then height#=pY#(cyc)+23
 If screen=52 Or screen=53 Or screen=55 Or screen=56 Or screen=57 
  If pAnim(cyc)<10 Then height#=pY#(cyc)+23
 EndIf
 Return height#
End Function

;NEAREST SIDE TO (STANDING PLAYER)
Function NearestSideTo(cyc,x#,z#) ;1=left, 2=right 
 ;find distance to left
 PositionEntity dummy,pX#(cyc),pY#(cyc),pZ#(cyc)
 RotateEntity dummy,0,pA#(cyc),0
 MoveEntity dummy,-20,0,0
 leftX#=EntityX(dummy) : leftZ#=EntityZ(dummy)
 ;find distance to right
 PositionEntity dummy,pX#(cyc),pY#(cyc),pZ#(cyc)
 RotateEntity dummy,0,pA#(cyc),0
 MoveEntity dummy,20,0,0
 rightX#=EntityX(dummy) : rightZ#=EntityZ(dummy)
 ;return closest
 If GetDistance#(x#,z#,leftX#,leftZ#)<GetDistance#(x#,z#,rightX#,rightZ#) Then value=1 Else value=2
 Return value
End Function