;//////////////////////////////////////////////////////////////////////////////
;--------------------------- WORLD WAR ALPHA: WORLD ---------------------------
;//////////////////////////////////////////////////////////////////////////////

;SET COLLISIONS
Function SetCollisions()
 ;player physics
 For count=10 To 11
  Collisions 1,count,2,3 ;player >>> scenery
  Collisions 2,count,2,3 ;shadows >>> scenery
  ;weapon physics
  Collisions 3,count,2,1 ;weapon models >>> scenery
  Collisions 4,count,2,1 ;weapon pivots >>> scenery
 Next
 ;camera physics
 Collisions 5,10,2,3 ;camera >>> scenery
 Collisions 5,12,2,3 ;camera >>> water
End Function

;--------------------------------------------------------------------
;///////////////////////// LOAD TERRAIN /////////////////////////////
;--------------------------------------------------------------------
Function LoadWorld()
 ;load terrain
 Loader("Please Wait","Loading Terrain")
 wTerrain=LoadTerrain("World/Maps/Map"+Dig$(battleMap,10)+".JPG")
 EntityType wTerrain,10,1
 TerrainDetail wTerrain,optDetail*1000,1
 TerrainShading wTerrain,1
 If optDetail=<1 Then TerrainShading wTerrain,0 
 ;contours
 If battleContours=0 Then ScaleEntity wTerrain,10,25,10 : level#=50
 If battleContours=1 Then ScaleEntity wTerrain,10,100,10 : level#=20
 If battleContours=2 Then ScaleEntity wTerrain,10,150,10 : level#=10
 If battleContours=3 Then ScaleEntity wTerrain,10,200,10 : level#=0
 If battleContours=4 Then ScaleEntity wTerrain,10,250,10 : level#=-5
 If battleContours=5 Then ScaleEntity wTerrain,10,300,10 : level#=-10
 PositionEntity wTerrain,-1275,level#-40,-1275
 ;texture terrain
 tTerrain=LoadTexture("World/Terrain/Terrain"+Dig$(battleTerrain,10)+".JPG")
 EntityTexture wTerrain,tTerrain,0,1
 ScaleTexture tTerrain,256,256
 EntityTexture wTerrain,tSurface,0,2
 ScaleTexture tSurface,16,16
 ;add sky
 wSky=LoadMesh("World/Backgrounds/Sky0"+battleSky+"/Sky.3ds")
 EntityType wSky,10,1
 PositionEntity wSky,0,EntityY(wTerrain),0
 ;add water
 wWater=LoadMesh("World/Water/Water.3ds")
 EntityType wWater,12,1
 EntityTexture wWater,tWater,0,1
 EntityAlpha wWater,0.7
 ;add architecture
 If battleArchitect>0
  namer$=textArchitect$(battleArchitect)
  wArchitect=LoadMesh("World/Architecture/"+namer$+"/"+namer$+".3ds")
  If battleArchitect=7 Then EntityShininess wArchitect,0.5
  EntityType wArchitect,11,1 
  y#=999 : width=15
  If battleArchitect=2 Then width=25
  If battleArchitect=3 Then width=23
  If battleArchitect=4 Then width=21
  If battleArchitect=5 Then width=25
  If battleArchitect=7 Then width=10
  If battleArchitect=8 Then width=20
  Repeat
   x#=Rnd(-750,750) : z#=Rnd(-750,750) 
  Until x#<-(width*10) Or x#>width*10 Or z#<-(width*10) Or z#>width*10 Or battleLayout<2
  For scanX=1 To width*2
   For scanZ=1 To width*2
    scanY#=TerrainY(wTerrain,x#+((scanX*10)-(width*10)),0,z#+((scanZ*10)-(width*10)))
    If scanY#<y# Then y#=scanY#
   Next
  Next
  PositionEntity wArchitect,x#,y#,z#
  RotateEntity wArchitect,0,Rnd(0,360),0
 EndIf
End Function

;--------------------------------------------------------------------
;//////////////////////// LOAD ATMOSPHERE ///////////////////////////
;--------------------------------------------------------------------
Function LoadAtmos()
 ;CAMERA(S)
 If screen=50 And battleControl=>2 Then no_cams=2 Else no_cams=1
 If no_cams=1 Then camFoc(2)=0
 For cyc=1 To no_cams
  cam(cyc)=CreateCamera()
  If no_cams=1 Then CameraViewport cam(cyc),0,0,GraphicsWidth(),GraphicsHeight()
  If no_cams=2 And cyc=1 Then CameraViewport cam(cyc),rX#(0),rY#(120),rX#(400),rY#(360) 
  If no_cams=2 And cyc=2 Then CameraViewport cam(cyc),rX#(400),rY#(120),rX#(400),rY#(360)
  EntityType cam(cyc),5,0
  EntityRadius cam(cyc),5
  camType=camShortcut(optCamera) : camFoc(cyc)=cyc
  camX#(cyc)=-750 : camY#(cyc)=300 : camZ#(cyc)=0
  If screen=51 Then camX#(cyc)=50 : camY#(cyc)=160 : camZ#(cyc)=-600
  PositionEntity cam(cyc),camX#(cyc),camY#(cyc),camZ#(cyc) 
  ;pivot
  camPivot(cyc)=CreatePivot()
  camPivX#(cyc)=0 : camPivY#(cyc)=300 : camPivZ#(cyc)=0
  If screen=51 Then camPivX#(cyc)=-150 : camPivY#(cyc)=100 : camPivZ#(cyc)=-750
  PositionEntity camPivot(cyc),camPivX#(cyc),camPivY#(cyc),camPivZ#(cyc)
  ;fog effect
  CameraRange cam(cyc),1,2250
  CameraFogMode cam(cyc),0 
  If optFog>0 Then CameraFogMode cam(cyc),1
  If optFog=1 Then CameraFogRange cam(cyc),250,500
  If optFog=2 Then CameraFogRange cam(cyc),500,1000
  If optFog=3 Then CameraFogRange cam(cyc),750,1500
  If optFog=4 Then CameraFogRange cam(cyc),1000,2000
 Next
 ;additional
 If screen=50
  If no_cams=2 Then range#=0.001 Else range#=0.02
  camListener=CreateListener(cam(1),range#,range#,range#)
 EndIf
 dummy=CreatePivot() 
 ;lighting
 light=CreateLight(1) 
 lightPivot=CreatePivot()
 randy=Rnd(0,1)
 If randy=0 Then lightX#=-300 Else lightX#=300
 randy=Rnd(0,1)
 If randy=0 Then lightZ#=-300 Else lightZ#=300 
 PositionEntity light,lightX#,Rnd(100,300),lightZ#
 PositionEntity lightPivot,0,0,0 
 PointEntity light,lightPivot
 ;ATMOSPHERE
 ;dawn properties
 If battleAtmos=1
  ambR#=190 : ambG#=180 : ambB#=180
  lightR#=200 : lightG#=180 : lightB#=180
  atmosR#=200 : atmosG#=190 : atmosB#=190
  skyR#=240 : skyG#=220 : skyB#=220
 EndIf
 ;day properties
 If battleAtmos=2
  ambR#=200 : ambG#=200 : ambB#=200
  lightR#=250 : lightG#=230 : lightB#=210
  atmosR#=200 : atmosG#=200 : atmosB#=240
  skyR#=255 : skyG#=255 : skyB#=255
 EndIf
 ;dusk properties
 If battleAtmos=3
  ambR#=190 : ambG#=180 : ambB#=160
  lightR#=200 : lightG#=180 : lightB#=160
  atmosR#=160 : atmosG#=130 : atmosB#=100
  skyR#=250 : skyG#=230 : skyB#=210
 EndIf
 ;twilight properties
 If battleAtmos=4
  ambR#=150 : ambG#=150 : ambB#=170
  lightR#=100 : lightG#=100 : lightB#=140
  atmosR#=100 : atmosG#=90 : atmosB#=120
  skyR#=200 : skyG#=200 : skyB#=220
 EndIf
 ;night properties
 If battleAtmos=5
  ambR#=120 : ambG#=120 : ambB#=140
  lightR#=80 : lightG#=80 : lightB#=120
  atmosR#=35 : atmosG#=20 : atmosB#=50
  skyR#=140 : skyG#=140 : skyB#=160
 EndIf
 ;apply settings
 AmbientLight ambR#,ambG#,ambB#
 LightColor light,lightR#,lightG#,lightB#
 For cyc=1 To no_cams
  CameraFogColor cam(cyc),atmosR#,atmosG#,atmosB#
  CameraClsColor cam(cyc),atmosR#,atmosG#,atmosB#
 Next
 If screen=50 Then EntityColor wSky,skyR#,skyG#,skyB#
 If screen=51 Then EntityColor FindChild(wTerrain,"Sky"),skyR#,skyG#,skyB#
End Function

;--------------------------------------------------------------------
;//////////////////// CAMERA OPERATIONS /////////////////////////////
;--------------------------------------------------------------------
Function Camera()
 For cyc=1 To no_cams
  ;honour collision detection
  camX#(cyc)=EntityX(cam(cyc))
  camY#(cyc)=EntityY(cam(cyc))
  camZ#(cyc)=EntityZ(cam(cyc))
  ;selection
  If screen=50 And battleState=0
   For count=1 To 10
    If KeyDown(count+1) And keytim=0 
     PlaySound sCamera : camTim=100 : keytim=20
     If camType<>camShortcut(count) Then camType=camShortcut(count) Else ZoomCamera(cyc)
    EndIf
   Next
  EndIf
  ;CAMERA TYPES 
  camSpeed=45
  ;manual control
  If camType=0
   If cyc=1
    If KeyDown(36) And CamConflict(36)=0 Then MoveEntity cam(cyc),-2,0,0
    If KeyDown(38) And CamConflict(38)=0 Then MoveEntity cam(cyc),2,0,0
    If KeyDown(35) And CamConflict(35)=0 Then MoveEntity cam(cyc),0,-2,0
    If KeyDown(21) And CamConflict(21)=0 Then MoveEntity cam(cyc),0,2,0
    If KeyDown(23) And CamConflict(23)=0 Then MoveEntity cam(cyc),0,0,2
    If KeyDown(37) And CamConflict(37)=0 Then MoveEntity cam(cyc),0,0,-2
   EndIf
   camX#(cyc)=EntityX(cam(cyc)) : camTX#(cyc)=camX#(cyc)
   camY#(cyc)=EntityY(cam(cyc)) : camTY#(cyc)=camY#(cyc)
   camZ#(cyc)=EntityZ(cam(cyc)) : camTZ#(cyc)=camZ#(cyc)
  EndIf
  ;normal (over the shoulder)
  If camType=>1 And camType=<3 
   camTA#(cyc)=CleanAngle#(pA#(camFoc(cyc))) 
   If RunningBack(camFoc(cyc)) Then camTA#(cyc)=pOrientation#(camFoc(cyc))
   If pAnim(cyc)<20 Or pAnim(cyc)=76 Then turner#=1.0 Else turner#=0.5
   If camType=1 Then turner#=turner#*2
   camA#(cyc)=camA#(cyc)+ReachAngle#(camA#(cyc),camTA#(cyc),turner#)
   camA#(cyc)=CleanAngle#(camA#(cyc))
   If SatisfiedAngle(camA#(cyc),camTA#(cyc),turner#*2) Then camA#(cyc)=camTA#(cyc)
   PositionEntity dummy,pX#(camFoc(cyc)),pY#(camFoc(cyc)),pZ#(camFoc(cyc))
   RotateEntity dummy,0,camA#(cyc),0
   If camType=1 Then MoveEntity dummy,0,0,-75 : camTY#(cyc)=pY#(camFoc(cyc))+40
   If camType=2 Then MoveEntity dummy,0,0,-125 : camTY#(cyc)=pY#(camFoc(cyc))+60
   If camType=3 Then MoveEntity dummy,0,0,-175 : camTY#(cyc)=pY#(camFoc(cyc))+80
   If RunningBack(camFoc(cyc)) Then MoveEntity dummy,0,0,-25
   camTX#(cyc)=EntityX(dummy) : camTZ#(cyc)=EntityZ(dummy)  
   If camType=1 Then camSpeed=30
  EndIf 
  ;bird's eye (over the shoulder)
  If camType=>4 And camType=<6
   camTA#(cyc)=CleanAngle#(pA#(camFoc(cyc)))
   If RunningBack(camFoc(cyc)) Then camTA#(cyc)=pOrientation#(camFoc(cyc))
   If pAnim(cyc)<20 Or pAnim(cyc)=76 Then turner#=0.5 Else turner#=0.25
   camA#(cyc)=camA#(cyc)+ReachAngle#(camA#(cyc),camTA#(cyc),turner#)
   camA#(cyc)=CleanAngle#(camA#(cyc))
   If SatisfiedAngle(camA#(cyc),camTA#(cyc),turner#*2) Then camA#(cyc)=camTA#(cyc)
   PositionEntity dummy,pX#(camFoc(cyc)),pY#(camFoc(cyc)),pZ#(camFoc(cyc))
   RotateEntity dummy,0,camA#(cyc),0
   If camType=4 Then zoom=-20 : camTY#(cyc)=pY#(camFoc(cyc))+100
   If camType=5 Then zoom=-25 : camTY#(cyc)=pY#(camFoc(cyc))+200
   If camType=6 Then zoom=-30 : camTY#(cyc)=pY#(camFoc(cyc))+300
   MoveEntity dummy,0,0,zoom
   If RunningBack(camFoc(cyc)) Then MoveEntity dummy,0,0,zoom
   camTX#(cyc)=EntityX(dummy) : camTZ#(cyc)=EntityZ(dummy)  
   camSpeed=15
  EndIf
  ;normal (square)
  ;If camType=2 
   ;camTX#(cyc)=pX#(camFoc(cyc)) : camTY#(cyc)=pY#(camFoc(cyc))+60 : camTZ#(cyc)=pZ#(camFoc(cyc))-125
   ;If pFoc(camFoc(cyc))>0 And camTZ#(cyc)>pZ#(pFoc(camFoc(cyc)))-10 Then camTZ#(cyc)=pZ#(pFoc(camFoc(cyc)))-10
  ;EndIf
  ;bird's eye (square)
  ;If camType=4
   ;camTX#(cyc)=pX#(camFoc(cyc)) : camTY#(cyc)=pY#(camFoc(cyc))+250 : camTZ#(cyc)=pZ#(camFoc(cyc))-25
   ;camSpeed=15
  ;EndIf
  ;static (low)
  If camType=7
   camTX#(cyc)=0 : camTY#(cyc)=pY#(camFoc(cyc))+60 : camTZ#(cyc)=0
  EndIf
  ;static (high)
  If camType=8
   camTX#(cyc)=0 : camTY#(cyc)=400 : camTZ#(cyc)=0
  EndIf
  ;head shot
  If camType=9
   ResetDummy(camFoc(cyc))
   MoveEntity dummy,10,0,25
   camTX#(cyc)=EntityX(dummy) : camTZ#(cyc)=EntityZ(dummy)  
   camTY#(cyc)=pY#(camFoc(cyc))+30
  EndIf
  ;ending override
  If screen=50 And battleState=1 And camType>0
   camType=-1 : camTim=0
   For count=1 To no_cams
    If camX#(count)>0 Then camTX#(count)=-1000 Else camTX#(count)=1000  
    If camZ#(count)>0 Then camTZ#(count)=-1000 Else camTZ#(count)=1000
    camTY#(count)=500
   Next
  EndIf
  ;cutscene ending
  If screen=51 And promoTim>9950
   camTX#(1)=250 : camTY#(1)=200 : camTZ#(1)=-350
   camSpeed=240
  EndIf
  ;limit to ground
  If screen=50
   If camTY#(cyc)<TerrainY(wTerrain,camX#(cyc),0,camZ#(cyc))+15
    camTY#(cyc)=TerrainY(wTerrain,camX#(cyc),0,camZ#(cyc))+15
   EndIf
  EndIf
  ;pivot placement
  camPivTX#(cyc)=pX#(camFoc(cyc))
  camPivTY#(cyc)=pY#(camFoc(cyc))+25
  camPivTZ#(cyc)=pZ#(camFoc(cyc)) 
  ;CAMERA OPERATION
  ;camera tracking 
  If gotim>0 
   If screen=50 And battleState=0 And gotim<155 Then camSpeed=200-gotim
   If screen=50 And battleState=1 Then camSpeed=900
   GetCamSpeeds(cyc,camSpeed)
   If camX#(cyc)<camTX#(cyc) Then camX#(cyc)=camX#(cyc)+camSpeedX#
   If camX#(cyc)>camTX#(cyc) Then camX#(cyc)=camX#(cyc)-camSpeedX#
   If camY#(cyc)<camTY#(cyc) Then camY#(cyc)=camY#(cyc)+(camSpeedY#/2)
   If camY#(cyc)>camTY#(cyc) Then camY#(cyc)=camY#(cyc)-(camSpeedY#/2)
   If camZ#(cyc)<camTZ#(cyc) Then camZ#(cyc)=camZ#(cyc)+camSpeedZ#
   If camZ#(cyc)>camTZ#(cyc) Then camZ#(cyc)=camZ#(cyc)-camSpeedZ#
  EndIf
  ;pivot tracking 
  camSpeed=15
  GetPivotSpeeds(cyc,camSpeed)
  If camPivX#(cyc)<camPivTX#(cyc) Then camPivX#(cyc)=camPivX#(cyc)+camSpeedX#
  If camPivX#(cyc)>camPivTX#(cyc) Then camPivX#(cyc)=camPivX#(cyc)-camSpeedX#
  If camPivY#(cyc)<camPivTY#(cyc) Then camPivY#(cyc)=camPivY#(cyc)+camSpeedY#
  If camPivY#(cyc)>camPivTY#(cyc) Then camPivY#(cyc)=camPivY#(cyc)-camSpeedY#
  If camPivZ#(cyc)<camPivTZ#(cyc) Then camPivZ#(cyc)=camPivZ#(cyc)+camSpeedZ#
  If camPivZ#(cyc)>camPivTZ#(cyc) Then camPivZ#(cyc)=camPivZ#(cyc)-camSpeedZ#
  ;position & point 
  PositionEntity camPivot(cyc),camPivX#(cyc),camPivY#(cyc),camPivZ#(cyc)
  PointEntity cam(cyc),camPivot(cyc)
  PositionEntity cam(cyc),camX#(cyc),camY#(cyc),camZ#(cyc) 
 Next
End Function

;ZOOM CAMERA TO TARGET
Function ZoomCamera(cyc)
 camX#(cyc)=camTX#(cyc)
 camY#(cyc)=camTY#(cyc)
 camZ#(cyc)=camTZ#(cyc)
End Function

;CALCULATE SMOOTH CAMERA SPEEDS
Function GetCamSpeeds(cyc,factor)
 ;calculate differences & identify leader
 camDiffX#=GetDiff#(camX#(cyc),camTX#(cyc))
 camLead#=camDiffX# : lead=1
 camDiffY#=GetDiff#(camY#(cyc),camTY#(cyc)) 
 If camDiffY#>camLead# Then camLead#=camDiffY# : lead=2
 camDiffZ#=GetDiff#(camZ#(cyc),camTZ#(cyc))
 If camDiffZ#>camLead# Then camLead#=camDiffZ# : lead=3
 ;make anchor speed from leading difference
 camAnchor#=camLead#/factor
 ;calculate respective speeds
 If lead=1 Then camSpeedX#=camAnchor# Else camSpeedX#=camAnchor#*(camDiffX#/camLead#)
 If lead=2 Then camSpeedY#=camAnchor# Else camSpeedY#=camAnchor#*(camDiffY#/camLead#)
 If lead=3 Then camSpeedZ#=camAnchor# Else camSpeedZ#=camAnchor#*(camDiffZ#/camLead#)
End Function

;CALCULATE SMOOTH PIVOT SPEEDS
Function GetPivotSpeeds(cyc,factor)
 ;calculate differences & identify leader
 camDiffX#=GetDiff#(camPivX#(cyc),camPivTX#(cyc))
 camLead#=camDiffX# : lead=1
 camDiffY#=GetDiff#(camPivY#(cyc),camPivTY#(cyc)) 
 If camDiffY#>camLead# Then camLead#=camDiffY# : lead=2
 camDiffZ#=GetDiff#(camPivZ#(cyc),camPivTZ#(cyc))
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

;CALCULATE GRID X POSITION
Function GridX(x#)
 differ#=GetDiff#(-1280,x#)
 value=Int(differ#/10)
 If value<0 Then value=0
 If value>256 Then value=256
 Return value
End Function

;CALCULATE GRID Z POSITION
Function GridZ(z#)
 differ#=GetDiff#(-1280,z#)
 value=Int(differ#/10)
 If value<0 Then value=0
 If value>256 Then value=256
 Return value
End Function

;CREATE CRATER
Function MakeCrater(x#,z#,style)
 ;minor damage
 If style=0
  terrHeight#=TerrainHeight(wTerrain,GridX(x#),GridZ(z#))
  If terrHeight#>0.05 Then ModifyTerrain(wTerrain,GridX(x#),GridZ(z#),terrHeight#-0.005,1)
 EndIf
 ;major damage
 If style=>1 And style=<2
  If style=2 Then damage#=0.025 Else damage#=-0.025
  terrHeight#=TerrainHeight(wTerrain,GridX(x#),GridZ(z#))
  If terrHeight#>0.05 And terrHeight#<0.95 Then ModifyTerrain(wTerrain,GridX(x#),GridZ(z#),terrHeight#+(damage#*2),1)
  terrHeight#=TerrainHeight(wTerrain,GridX(x#),GridZ(z#)+1)
  If terrHeight#>0.05 And terrHeight#<0.95 Then ModifyTerrain(wTerrain,GridX(x#),GridZ(z#)+1,terrHeight#+damage#,1)
  terrHeight#=TerrainHeight(wTerrain,GridX(x#)+1,GridZ(z#)+1)
  If terrHeight#>0.05 And terrHeight#<0.95 Then ModifyTerrain(wTerrain,GridX(x#)+1,GridZ(z#)+1,terrHeight#+damage#,1)
  terrHeight#=TerrainHeight(wTerrain,GridX(x#)+1,GridZ(z#))
  If terrHeight#>0.05 And terrHeight#<0.95 Then ModifyTerrain(wTerrain,GridX(x#)+1,GridZ(z#),terrHeight#+damage#,1) 
  terrHeight#=TerrainHeight(wTerrain,GridX(x#)+1,GridZ(z#)-1)
  If terrHeight#>0.05 And terrHeight#<0.95 Then ModifyTerrain(wTerrain,GridX(x#)+1,GridZ(z#)-1,terrHeight#+damage#,1)
  terrHeight#=TerrainHeight(wTerrain,GridX(x#),GridZ(z#)-1)
  If terrHeight#>0.05 And terrHeight#<0.95 Then ModifyTerrain(wTerrain,GridX(x#),GridZ(z#)-1,terrHeight#+damage#,1)
  terrHeight#=TerrainHeight(wTerrain,GridX(x#)-1,GridZ(z#)-1)
  If terrHeight#>0.05 And terrHeight#<0.95 Then ModifyTerrain(wTerrain,GridX(x#)-1,GridZ(z#)-1,terrHeight#+damage#,1)
  terrHeight#=TerrainHeight(wTerrain,GridX(x#)-1,GridZ(z#))
  If terrHeight#>0.05 And terrHeight#<0.95 Then ModifyTerrain(wTerrain,GridX(x#)-1,GridZ(z#),terrHeight#+damage#,1) 
  terrHeight#=TerrainHeight(wTerrain,GridX(x#)-1,GridZ(z#)+1)
  If terrHeight#>0.05 And terrHeight#<0.95 Then ModifyTerrain(wTerrain,GridX(x#)-1,GridZ(z#)+1,terrHeight#+damage#,1)
 EndIf
End Function