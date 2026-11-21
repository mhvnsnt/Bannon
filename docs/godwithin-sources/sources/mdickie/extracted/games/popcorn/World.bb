;//////////////////////////////////////////////////////////////////////////////
;----------------------------- POPCORN: WORLD ---------------------------------
;//////////////////////////////////////////////////////////////////////////////

;--------------------------------------------------------------------
;////////////////////////// LOAD SET ////////////////////////////////
;--------------------------------------------------------------------
Function LoadSet()
 ;Office
 If gamSet=1
  world=LoadAnimMesh("World/Office/Office.3ds")
  EntityType world,10,1
  EntityShininess FindChild(world,"Screen"),1.0
  EntityFX FindChild(world,"Screen"),9
  tPicture=LoadTexture("Graphics/Studio0"+gamStudio(slot)+".bmp")
  EntityTexture FindChild(world,"Picture04"),tPicture,0,1
 EndIf
 ;Boardroom
 If gamSet=2 
  world=LoadAnimMesh("World/Boardroom/Boardroom.3ds")
  EntityType world,10,1
  tPicture=LoadTexture("Graphics/Studio0"+fed+".bmp")
  EntityTexture FindChild(world,"Picture02"),tPicture,0,1
 EndIf
 ;Courtroom
 If gamSet=3
  world=LoadAnimMesh("World/Courtroom/Courtroom.3ds")
  EntityType world,10,1
 EndIf
 ;Hospital
 If gamSet=4
  world=LoadAnimMesh("World/Hospital/Hospital.3ds")
  EntityType world,10,1
 EndIf
 ;Record Studio
 If gamSet=5
  world=LoadAnimMesh("World/Studio/Studio.3ds")
  EntityType world,10,1
  EntityAlpha FindChild(world,"Window"),0.5
  EntityShininess FindChild(world,"Window"),1.0
 EndIf
 ;Shopping Store
 If gamSet=6
  world=LoadAnimMesh("World/Store/Store.3ds")
  EntityType world,10,1
  EntityFX FindChild(world,"Screen01"),9
  EntityFX FindChild(world,"Screen02"),9
 EndIf 
 ;Cinema
 If gamSet=7
  world=LoadAnimMesh("World/Cinema/Cinema.3ds")
  EntityType world,10,1
  EntityFX FindChild(world,"Screen"),9
  EntityFX FindChild(world,"Sign01"),9
  EntityFX FindChild(world,"Sign02"),9 
 EndIf
 ;Cafetaria
 If gamSet=8
  world=LoadAnimMesh("World/Cafetaria/Cafetaria.3ds")
  EntityType world,10,1
  For count=1 To 4
   EntityAlpha FindChild(world,"Window"+Dig$(count,10)),0.7
   EntityShininess FindChild(world,"Window"+Dig$(count,10)),1.0
  Next
 EndIf
 ;Barber Shop
 If gamSet=9
  world=LoadAnimMesh("World/Barber Shop/Barber Shop.3ds")
  EntityType world,10,1
  For count=1 To 3
   EntityAlpha FindChild(world,"Window"+Dig$(count,10)),0.7
   EntityShininess FindChild(world,"Window"+Dig$(count,10)),1.0
  Next
  For count=1 To 2
   EntityAlpha FindChild(world,"Mirror"+Dig$(count,10)),0.3
   EntityShininess FindChild(world,"Mirror"+Dig$(count,10)),1.0
  Next
 EndIf
 ;Prison
 If gamSet=10
  world=LoadAnimMesh("World/Prison/Prison.3ds")
  EntityType world,10,1
 EndIf
 ;Bar
 If gamSet=11
  world=LoadAnimMesh("World/Bar/Bar.3ds")
  EntityType world,10,1
  EntityFX FindChild(world,"Screen01"),9
  EntityFX FindChild(world,"Screen02"),9
  For count=1 To 12
   EntityAlpha FindChild(world,"Bottle"+Dig$(count,10)),0.7
   EntityShininess FindChild(world,"Bottle"+Dig$(count,10)),1.0
  Next
 EndIf
 ;Appartment
 If gamSet=12
  world=LoadAnimMesh("World/Appartment/Appartment.3ds")
  EntityType world,10,1
  EntityFX FindChild(world,"Screen01"),9
  EntityAlpha FindChild(world,"Window01"),0.6
  EntityShininess FindChild(world,"Window01"),1.0
 EndIf
 ;Suburban Street
 If gamSet=13
  world=LoadAnimMesh("World/Street/Street.3ds")
  EntityType world,10,1
  For count=12 To 44
   EntityAlpha FindChild(world,"Window"+Dig$(count,10)),0.9
   EntityShininess FindChild(world,"Window"+Dig$(count,10)),1.0
  Next
  For count=1 To 19
   EntityTexture FindChild(world,"Leaves"+Dig$(count,10)),tTree(1)
   EntityType FindChild(world,"Leaves"+Dig$(count,10)),0
  Next
 EndIf
 ;Road
 If gamSet=14
  world=LoadAnimMesh("World/Road/Road.3ds")
  EntityType world,10,1
  For count=1 To 16
   EntityTexture FindChild(world,"Leaves"+Dig$(count,10)),tTree(1)
   EntityType FindChild(world,"Leaves"+Dig$(count,10)),0
  Next
 EndIf
 ;Military Base
 If gamSet=15
  world=LoadAnimMesh("World/Base/Base.3ds")
  EntityType world,10,1
  EntityTexture FindChild(world,"Tree01"),tTree(3)
  EntityType FindChild(world,"Tree01"),0
  For count=1 To 6
   EntityAlpha FindChild(world,"Window"+Dig$(count,10)),0.8
   EntityShininess FindChild(world,"Window"+Dig$(count,10)),1.0
  Next
  For count=1 To 2
   EntityTexture FindChild(world,"Fence"+Dig$(count,10)),tFence
  Next
 EndIf
 ;Docks
 If gamSet=16
  world=LoadAnimMesh("World/Docks/Docks.3ds")
  EntityType world,10,1
  For count=1 To 4
   EntityAlpha FindChild(world,"Window"+Dig$(count,10)),0.8
   EntityShininess FindChild(world,"Window"+Dig$(count,10)),1.0
  Next
  For count=1 To 2
   EntityTexture FindChild(world,"Fence"+Dig$(count,10)),tFence
  Next
 EndIf
 ;Island Coast
 If gamSet=17
  world=LoadAnimMesh("World/Island/Coast.3ds")
  EntityType world,10,1
  For count=1 To 6
   EntityTexture FindChild(world,"Leaves"+Dig$(count,10)),tTree(1)
   EntityType FindChild(world,"Leaves"+Dig$(count,10)),0
  Next
  For count=1 To 8
   EntityTexture FindChild(world,"Palm"+Dig$(count,10)),tTree(2)
   EntityType FindChild(world,"Palm"+Dig$(count,10)),0
  Next
 EndIf
 ;Craggy Cliffs
 If gamSet=18
  world=LoadAnimMesh("World/Island/Craggy.3ds")
  EntityType world,10,1
  For count=1 To 2
   EntityTexture FindChild(world,"Leaves"+Dig$(count,10)),tTree(1)
   EntityType FindChild(world,"Leaves"+Dig$(count,10)),0
  Next
  For count=1 To 5
   EntityTexture FindChild(world,"Palm"+Dig$(count,10)),tTree(2)
   EntityType FindChild(world,"Palm"+Dig$(count,10)),0
  Next
 EndIf
 ;Ancient Garden
 If gamSet=19
  world=LoadAnimMesh("World/Island/Garden.3ds")
  EntityType world,10,1
  For count=1 To 7
   EntityTexture FindChild(world,"Leaves"+Dig$(count,10)),tTree(1)
   EntityType FindChild(world,"Leaves"+Dig$(count,10)),0
  Next
  For count=1 To 4
   EntityTexture FindChild(world,"Palm"+Dig$(count,10)),tTree(2)
   EntityType FindChild(world,"Palm"+Dig$(count,10)),0
  Next
  EntityAlpha FindChild(world,"Obelisk"),0.8
  EntityShininess FindChild(world,"Obelisk"),1.0
 EndIf
 ;Woodlands
 If gamSet=20
  world=LoadAnimMesh("World/Woods/Woods.3ds")
  EntityType world,10,1
  EntityTexture FindChild(world,"Tree01"),tTree(3)
  EntityType FindChild(world,"Tree01"),0
 EndIf
 ;Snowy Path
 If gamSet=21
  world=LoadAnimMesh("World/Snowy/Snowy.3ds")
  EntityType world,10,1
  EntityTexture FindChild(world,"Tree01"),tTree(4)
  EntityType FindChild(world,"Tree01"),0
 EndIf
 ;Space Planet
 If gamSet=22
  world=LoadAnimMesh("World/Space/Planet.3ds")
  EntityType world,10,1
 EndIf
 ;Spaceship
 If gamSet=23
  world=LoadAnimMesh("World/Space/Spaceship.3ds")
  EntityType world,10,1
  For count=1 To 2
   EntityAlpha FindChild(world,"Window"+Dig$(count,10)),0.5
   EntityShininess FindChild(world,"Window"+Dig$(count,10)),1.0
  Next
 EndIf
 ;TV Show
 If gamSet=24
  world=LoadAnimMesh("World/Show/Show.3ds")
  EntityType world,10,1
  EntityFX FindChild(world,"Screen"),9
  EntityAlpha FindChild(world,"Curtain"),0.6
  EntityType FindChild(world,"Curtain"),0
  If gamExtras(slot,GetDate())=0 Then EntityTexture FindChild(world,"Crowd"),tCrowdEmpty
  If gamExtras(slot,GetDate())>0 Then EntityTexture FindChild(world,"Crowd"),tCrowdFull 
 EndIf
 ;Wrestling Arena
 If gamSet=25
  world=LoadAnimMesh("World/Arena/Arena.3ds")
  EntityType world,10,1
  EntityFX FindChild(world,"Screen"),9
  EntityColor FindChild(world,"Ropes01"),160,0,0
  EntityColor FindChild(world,"Ropes03"),0,0,180
  If gamExtras(slot,GetDate())=0 Then EntityTexture FindChild(world,"Crowd"),tCrowdEmpty
  If gamExtras(slot,GetDate())>0 Then EntityTexture FindChild(world,"Crowd"),tCrowdFull 
 EndIf 
 ;Stadium
 If gamSet=26
  world=LoadAnimMesh("World/Stadium/Stadium.3ds")
  EntityType world,10,1
  EntityFX FindChild(world,"Screen"),9
 EndIf
 ;GENERIC SETTINGS
 ;manage extras
 show=0
 If screen=20 And gamExtras(slot,GetDate())>0 Then show=1
 If gamMovie>0 Or screen=28 Or screen=29 Then show=1
 For count=1 To 30
  If FindChild(world,"Crowd"+Dig$(count,10))>0
   If show=1
    EntityTexture FindChild(world,"Crowd"+Dig$(count,10)),tCrowd,Rnd(0,3)
    EntityType FindChild(world,"Crowd"+Dig$(count,10)),0
   Else
    HideEntity FindChild(world,"Crowd"+Dig$(count,10))
    HideEntity FindChild(world,"Crowd"+Dig$(count,10))
   EndIf
  EndIf
 Next
 ;texture water
 If FindChild(world,"Water")>0
  EntityTexture FindChild(world,"Water"),tWater
  EntityAlpha FindChild(world,"Water"),0.8
  EntityType FindChild(world,"Water"),11,0
 EndIf
 ;hide blocks
 If FindChild(world,"Block")>0 Then EntityAlpha FindChild(world,"Block"),0
End Function

;--------------------------------------------------------------------
;//////////////////////// LOAD ATMOSPHERE ///////////////////////////
;--------------------------------------------------------------------
Function LoadAtmos()
 ;CAMERA
 cam=CreateCamera()
 CameraViewport cam,0,0,GraphicsWidth(),GraphicsHeight() 
 CameraRange cam,1,2200
 EntityType cam,3,0
 EntityRadius cam,2
 camX#=Rnd(-50,50) : camZ#=Rnd(-50,50) : camY#=50 
 PositionEntity cam,camX#,camY#,camZ#
 camType=3 : camFoc=1 : camTarget=1
 ;assistants
 camPivot=CreatePivot()
 dummy=CreatePivot() 
 ;atmospherics
 CameraFogMode cam,1
 CameraFogRange cam,250,1100 
 CameraFogColor cam,atmosR#,atmosG#,atmosB#
 ;LIGHTING
 ;ambient light
 AmbientLight ambR#,ambG#,ambB#
 light=CreateLight(1) 
 LightColor light,lightR#,lightG#,lightB#
 ;location
 lightPivot=CreatePivot()
 PositionEntity light,-200,200,-200
 If gamSet=1 Then PositionEntity light,100,50,100
 If gamSet=13 Then PositionEntity light,-300,0,300
 PositionEntity lightPivot,0,20,0 
 PointEntity light,lightPivot
End Function

;--------------------------------------------------------------------
;////////////////////// MANAGE ATMOSPHERE ///////////////////////////
;--------------------------------------------------------------------
Function ManageAtmos()
 ;light settings
 If optLight=1 ;dark
  ambTR#=80 : ambTG#=80 : ambTB#=80
  lightTR#=80 : lightTG#=80 : lightTB#=80
 EndIf
 If optLight=2 ;dim
  ambTR#=130 : ambTG#=130 : ambTB#=130
  lightTR#=130 : lightTG#=130 : lightTB#=130
 EndIf
 If optLight=3 ;normal
  ambTR#=170 : ambTG#=170 : ambTB#=170
  lightTR#=170 : lightTG#=170 : lightTB#=170
 EndIf
 If optLight=4 ;bright
  ambTR#=200 : ambTG#=200 : ambTB#=200
  lightTR#=200 : lightTG#=200 : lightTB#=200
 EndIf
 If optLight=5 ;cartoon
  ambTR#=255 : ambTG#=255 : ambTB#=255
  lightTR#=255 : lightTG#=255 : lightTB#=255
 EndIf
 If optLight=6 ;red
  ambTR#=150 : ambTG#=50 : ambTB#=50
  lightTR#=250 : lightTG#=230 : lightTB#=230
 EndIf
 If optLight=7 ;green
  ambTR#=50 : ambTG#=150 : ambTB#=50
  lightTR#=230 : lightTG#=250 : lightTB#=130
 EndIf
 If optLight=8 ;blue
  ambTR#=50 : ambTG#=50 : ambTB#=150
  lightTR#=230 : lightTG#=230 : lightTB#=250
 EndIf
 If optLight=9 ;dark lit
  ambTR#=80 : ambTG#=80 : ambTB#=80
  lightTR#=250 : lightTG#=230 : lightTB#=200
 EndIf
 ;atmosphere settings
 If optAtmos=1 Then atmosTR#=0 : atmosTG#=0 : atmosTB#=0 ;black
 If optAtmos=2 Then atmosTR#=255 : atmosTG#=255 : atmosTB#=255 ;white
 If optAtmos=3 Then atmosTR#=170 : atmosTG#=160 : atmosTB#=160 ;grey
 If optAtmos=4 Then atmosTR#=200 : atmosTG#=200 : atmosTB#=240 ;daylight
 If optAtmos=5 Then atmosTR#=160 : atmosTG#=130 : atmosTB#=100 ;dusk
 If optAtmos=6 Then atmosTR#=100 : atmosTG#=90 : atmosTB#=120 ;twilight 
 If optAtmos=7 Then atmosTR#=40 : atmosTG#=40 : atmosTB#=70 ;night 
 If optAtmos=8 Then atmosTR#=150 : atmosTG#=0 : atmosTB#=0 ;red
 If optAtmos=9 Then atmosTR#=0 : atmosTG#=150 : atmosTB#=0 ;green
 If optAtmos=10 Then atmosTR#=150 : atmosTG#=50 : atmosTB#=150 ;purple
 If optAtmos=11 Then atmosTR#=255 : atmosTG#=200 : atmosTB#=0 ;yellow
 ;apply ambience
 changer#=2.0
 If ambR#<ambTR# Then ambR#=ambR#+changer#
 If ambR#>ambTR# Then ambR#=ambR#-changer#
 If ambG#<ambTG# Then ambG#=ambG#+changer#
 If ambG#>ambTG# Then ambG#=ambG#-changer#
 If ambB#<ambTB# Then ambB#=ambB#+changer#
 If ambB#>ambTB# Then ambB#=ambB#-changer# 
 AmbientLight ambR#,ambG#,ambB#
 ;apply lighting
 If lightR#<lightTR# Then lightR#=lightR#+changer#
 If lightR#>lightTR# Then lightR#=lightR#-changer#
 If lightG#<lightTG# Then lightG#=lightG#+changer#
 If lightG#>lightTG# Then lightG#=lightG#-changer#
 If lightB#<lightTB# Then lightB#=lightB#+changer#
 If lightB#>lightTB# Then lightB#=lightB#-changer# 
 LightColor light,lightR#,lightG#,lightB#
 ;apply atmosphere
 If atmosR#<atmosTR# Then atmosR#=atmosR#+changer#
 If atmosR#>atmosTR# Then atmosR#=atmosR#-changer#
 If atmosG#<atmosTG# Then atmosG#=atmosG#+changer#
 If atmosG#>atmosTG# Then atmosG#=atmosG#-changer#
 If atmosB#<atmosTB# Then atmosB#=atmosB#+changer#
 If atmosB#>atmosTB# Then atmosB#=atmosB#-changer# 
 CameraFogColor cam,atmosR#,atmosG#,atmosB#
 ;determine fog range
 If optFog=0 Then CameraFogMode cam,0 Else CameraFogMode cam,1
 If optFog=1 Then CameraFogRange cam,100,400 ;near
 If optFog=2 Then CameraFogRange cam,100,800 ;medium
 If optFog=3 Then CameraFogRange cam,200,1200 ;far
 If optFog=4 Then CameraFogRange cam,300,1800 ;distant
 ;water flow
 If FindChild(world,"Water")>0
  wWaterFlow#=wWaterFlow#-0.0005
  PositionTexture tWater,wWaterFlow#,0
 EndIf 
End Function

;--------------------------------------------------------------------
;//////////////////// CAMERA OPERATIONS /////////////////////////////
;--------------------------------------------------------------------
Function Camera()
 ;honour collision effects
 camX#=EntityX(cam)
 camY#=EntityY(cam)
 camZ#=EntityZ(cam)
 ;determine target
 If screen=20
  If page=<2 Then camFoc=camTarget : camType=0
  If page=>3 
   camFoc=page-2 : camType=99
   If KeyDown(57) Then camType=3 : camTarget=camFoc
  EndIf
 EndIf
 ;CAMERA TYPES
 ;manual control (focused)
 If camType=0 And gamLeaver=0 And camTarget=>1
  speeder#=2.0
  If KeyDown(200) Then MoveEntity cam,0,0,speeder#
  If KeyDown(208) Then MoveEntity cam,0,0,-speeder#
  If KeyDown(203) Then MoveEntity cam,-speeder#,0,0
  If KeyDown(205) And camTarget=>0 Then MoveEntity cam,speeder#,0,0
  If KeyDown(30) Then TranslateEntity cam,0,speeder#,0
  If KeyDown(44) Then TranslateEntity cam,0,-speeder#,0
  camX#=EntityX(cam) : camY#=EntityY(cam) : camZ#=EntityZ(cam)
  camTX#=camX# : camTY#=camY# : camTZ#=camZ#
 EndIf
 ;manual control (manual)
 If camType=0 And gamLeaver=0 And camTarget=0 
  speeder#=2.0
  If KeyDown(200) Then MoveEntity cam,0,0,speeder#
  If KeyDown(208) Then MoveEntity cam,0,0,-speeder#
  If KeyDown(203) Then TurnEntity cam,0,speeder#,0
  If KeyDown(205) Then TurnEntity cam,0,-speeder#,0
  If KeyDown(30) Then TurnEntity cam,-speeder#,0,0
  If KeyDown(44) Then TurnEntity cam,speeder#,0,0
  camX#=EntityX(cam) : camY#=EntityY(cam) : camZ#=EntityZ(cam)
  camTX#=camX# : camTY#=camY# : camTZ#=camZ#
 EndIf
 ;raised follow
 If camType=3
  ResetDummy(camFoc)
  MoveEntity dummy,0,0,-70
  camTX#=EntityX(dummy) : camTZ#=EntityZ(dummy)
  camTY#=pY#(camFoc)+50
 EndIf
 ;promo headshot
 If camType=10
  ResetDummy(camFoc)
  mover=-9
  If screen=22 And pAnim(camFoc)=2 Then mover=9
  If screen=24 And pAnim(camFoc)=2 And camFoc=2 Then mover=9
  If screen=27 And pAnim(camFoc)=2 And camFoc=2 Then mover=9
  MoveEntity dummy,mover,0,22
  camTX#=EntityX(dummy) : camTZ#=EntityZ(dummy)
  camTY#=pY#(camFoc)+30
  ;sit down offset
  If pAnim(camFoc)<>2 Then camTY#=pY#(camFoc)+23 
  ;working meeting variations
  If screen=24 And negSetting=3 And camFoc=1 Then camTX#=pX#(camFoc)+20 : camTZ#=pZ#(camFoc)-8
  If screen=24 And negSetting=3 And camFoc=2 Then camTX#=pX#(camFoc)+20 : camTZ#=pZ#(camFoc)+8
  ;standing meeting variations
  If screen=24 And negSetting=2 And camFoc=1 Then camTX#=pX#(camFoc)+20 : camTZ#=pZ#(camFoc)-8
  If screen=24 And negSetting=2 And camFoc=2 
   camTX#=pX#(camFoc)+20 : camTZ#=pZ#(camFoc)+6
   If negTopic=7 And negStage=0 Then camTX#=pX#(camFoc)+30
  EndIf
  ;studio meeting variations
  If screen=26 And negSetting=4 And camFoc=1 Then camTX#=pX#(camFoc)-15 : camTZ#=pZ#(camFoc)-10
  If screen=26 And negSetting=4 And camFoc=2 Then camTX#=pX#(camFoc)+15 : camTZ#=pZ#(camFoc)-10
  ;court case variations
  If screen=28 And camFoc=1 Then camTX#=pX#(camFoc)+15 : camTZ#=pZ#(camFoc)+25
  If screen=28 And camFoc=2 Then camTX#=pX#(camFoc)-15 : camTZ#=pZ#(camFoc)+25
  ;award variations
  If screen=29 Then camTX#=pX#(camFoc)+12 : camTZ#=pZ#(camFoc)+29
  ;hospital meeting variations
  ;If negSetting=5 And camFoc=2 Then camTX#=pX#(camFoc)+10 : camTZ#=pZ#(camFoc)-20
 EndIf
 ;fade out
 If camType=11
  MoveEntity cam,0.5,-0.05,-1.2
  camX#=EntityX(cam) : camY#=EntityY(cam) : camZ#=EntityZ(cam)
  camTX#=camX# : camTY#=camY# : camTZ#=camZ#
 EndIf
 ;CAMERA OPERATION
 ;tracking 
 If gotim>0
  camSpeed=15
  If screen=>21 Then camSpeed=30
  If screen=23 Or screen=>26 Then camSpeed=60
  If screen=24 And negSetting<>1 Then camSpeed=60
  If gamMovie=1 Then camSpeed=60
  GetCamSpeeds(camSpeed)
  If camX#<camTX# Then camX#=camX#+camSpeedX#
  If camX#>camTX# Then camX#=camX#-camSpeedX#
  If camY#<camTY# Then camY#=camY#+camSpeedY#
  If camY#>camTY# Then camY#=camY#-camSpeedY#
  If camZ#<camTZ# Then camZ#=camZ#+camSpeedZ#
  If camZ#>camTZ# Then camZ#=camZ#-camSpeedZ#
 Else
  If screen=20 And gamMovie=0 Then camY#=pY#(camFoc)+15
 EndIf
 ;position and aim
 PositionEntity cam,camX#,camY#,camZ# 
 If camTarget=>1 Or screen<>20
  If screen>20 And pAnim(camFoc)<>2 Then height#=25 Else height#=28
  PositionEntity camPivot,pX#(camFoc),pY#(camFoc)+height#,pZ#(camFoc)
  PointEntity cam,camPivot
 EndIf
 If camTarget=0 Then RotateEntity cam,EntityPitch(cam),EntityYaw(cam),0 ;manual
 If screen=23 Or gamMovie=1 Then PointEntity cam,FindChild(world,"Screen") ;cinema
 If screen=27 And negSetting=5 And camFoc=1 Then PointEntity cam,FindChild(p(1),"Head") ;hospital
End Function

;ZOOM CAMERA TO TARGET
Function ZoomCamera()
 camX#=camTX#
 camY#=camTY#
 camZ#=camTZ#
End Function

;CALCULATE SMOOTH CAMERA SPEEDS
Function GetCamSpeeds(factor)
 ;X travelling
 camDiffX#=GetDiff#(camX#,camTX#)
 camSpeedX#=camDiffX#/factor
 ;Y travelling (related to X)
 camDiffY#=GetDiff#(camY#,camTY#)
 camAnchor#=camDiffY#/camDiffX#
 camSpeedY#=camSpeedX#*camAnchor#
 ;Z travelling (related to X)
 camDiffZ#=GetDiff#(camZ#,camTZ#)
 camAnchor#=camDiffZ#/camDiffX#
 camSpeedZ#=camSpeedX#*camAnchor#
End Function

;RESET DUMMY (in terms of target)
Function ResetDummy(cyc)
 PositionEntity dummy,pX#(cyc),pY#(cyc),pZ#(cyc)
 RotateEntity dummy,0,pA#(cyc),0
End Function