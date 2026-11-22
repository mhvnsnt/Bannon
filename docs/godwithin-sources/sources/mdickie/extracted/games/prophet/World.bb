;//////////////////////////////////////////////////////////////////////////////
;---------------------------- MUHAMMAD PROJECT: WORLD -------------------------
;//////////////////////////////////////////////////////////////////////////////

;SET COLLISIONS
Function SetCollisions()
 For count=10 To 12 ;(10=terrain, 11=architecture, 12=camera excluded architecture)
  ;player physics
  Collisions 1,count,2,3 ;player >>> scenery
  Collisions 2,count,2,3 ;shadows >>> scenery
  ;weapon physics
  Collisions 3,count,2,1 ;weapon models >>> scenery
  Collisions 4,count,2,1 ;weapon pivots >>> scenery
  ;camera physics
  If count<>12 Then Collisions 5,count,2,3 ;camera >>> scenery
 Next
 Collisions 5,13,2,3 ;camera >>> water
End Function

;--------------------------------------------------------------------
;///////////////////////// LOAD TERRAIN /////////////////////////////
;--------------------------------------------------------------------
Function LoadWorld()
 ;load terrain
 wTerrain=LoadTerrain("World/Maps/Area"+Dig$(gamLocation,10)+"/Terrain.png")
 EntityType wTerrain,10,1
 TerrainDetail wTerrain,optDetail*1000,1
 TerrainShading wTerrain,1
 ScaleEntity wTerrain,5,150,5
 PositionEntity wTerrain,-640,-40,-640
 ;texture terrain
 tTerrain=LoadTexture("World/Maps/Area"+Dig$(gamLocation,10)+"/Texture.JPG")
 EntityTexture wTerrain,tTerrain,0,1
 ScaleTexture tTerrain,256,256
 EntityTexture wTerrain,tSurface,0,2
 ScaleTexture tSurface,28,28
 FreeTexture tTerrain
 ;add sky
 wSky=LoadMesh("World/Backgrounds/Sky.3ds")
 EntityType wSky,10,1
 ScaleEntity wSky,0.5,0.75,0.5
 PositionEntity wSky,0,EntityY(wTerrain)-10,0
 tSky=LoadTexture("World/Backgrounds/Background"+Dig$(areaBackground(gamLocation),10)+".JPG")
 EntityTexture wSky,tSky,0,1
 FreeTexture tSky
 ;add water
 wWater=LoadMesh("World/Water/Water.3ds")
 EntityType wWater,13,1
 ScaleEntity wWater,0.5,0.5,0.5
 EntityTexture wWater,tWater,0,1
 EntityAlpha wWater,0.7
 PositionEntity wWater,0,wWaterLevel#,0
 ;add architecture
 wArchitecture=LoadAnimMesh("World/Architecture/Area"+Dig$(gamLocation,10)+".3ds")
 If wArchitecture>0 Then EntityType wArchitecture,11,1
 If gamLocation=14 Then Animate wArchitecture,0,1 
 ;prepare foliage
 If wArchitecture>0
  PrepareFoliage()
 EndIf
 ;prepare fire
 If wArchitecture>0
  For count=1 To 4
   If FindChild(wArchitecture,"Fire"+Dig$(count,10))>0
    EntityAlpha FindChild(wArchitecture,"Fire"+Dig$(count,10)),0
    If ChannelPlaying(chFire) Then StopChannel chFire
    LoopSound sFire
    chFire=EmitSound(sFire,FindChild(wArchitecture,"Fire"+Dig$(count,10)))
    ChannelVolume chFire,0.5
   EndIf
  Next
 EndIf
 ;label signs
 If wArchitecture>0
  For count=1 To 4
   If areaDestination(gamLocation,count)>0 And FindChild(wArchitecture,"Sign"+Dig$(count,10))>0
    tSign=LoadTexture("World/Maps/Area"+Dig$(areaDestination(gamLocation,count),10)+"/Sign.JPG")
    If tSign>0
     EntityTexture FindChild(wArchitecture,"Sign"+Dig$(count,10)),tSign,0,2
     FreeTexture tSign
    EndIf
   EndIf
  Next
  If gamLocation=17
   tSign=LoadTexture("World/Maps/Area18/Sign.JPG")
   EntityTexture FindChild(wArchitecture,"Sign02"),tSign,0,2
   FreeTexture tSign
   tSign=LoadTexture("World/Maps/Area16/Sign.JPG")
   EntityTexture FindChild(wArchitecture,"Sign03"),tSign,0,2
   FreeTexture tSign
   tSign=LoadTexture("World/Maps/Area20/Sign.JPG")
   EntityTexture FindChild(wArchitecture,"Sign04"),tSign,0,2
   FreeTexture tSign
  EndIf
  If gamLocation=18
   tSign=LoadTexture("World/Maps/Area17/Sign.JPG")
   EntityTexture FindChild(wArchitecture,"Sign04"),tSign,0,2
   FreeTexture tSign
  EndIf
 EndIf
 ;hide invisible blocks
 If FindChild(wArchitecture,"Block")>0
  EntityAlpha FindChild(wArchitecture,"Block"),0
 EndIf
 ;unique properties
 If gamLocation=17
  EntityShininess FindChild(wArchitecture,"Dish"),0.6
  EntityType FindChild(wArchitecture,"Dish"),12,0
 EndIf
End Function

;PREPARE FOLIAGE
Function PrepareFoliage()
  For count=1 To 20
   ;invisible stems
   If FindChild(wArchitecture,"Stem"+Dig$(count,10))>0
    EntityAlpha FindChild(wArchitecture,"Stem"+Dig$(count,10)),0
   EndIf
   ;visible trunks
   If FindChild(wArchitecture,"Trunk"+Dig$(count,10))>0
    limb=FindChild(wArchitecture,"Trunk"+Dig$(count,10))
    If areaPlant(gamLocation)>0 Then PositionEntity limb,EntityX(limb),TerrainY(wTerrain,EntityX(limb),0,EntityZ(limb)),EntityZ(limb)
   EndIf
   ;trees
   TextureFoliage(FindChild(wArchitecture,"TreeA"+Dig$(count,10)),tTree(1),areaPlant(gamLocation))
   TextureFoliage(FindChild(wArchitecture,"TreeB"+Dig$(count,10)),tTree(2),areaPlant(gamLocation))
   TextureFoliage(FindChild(wArchitecture,"TreeC"+Dig$(count,10)),tTree(3),areaPlant(gamLocation))
   TextureFoliage(FindChild(wArchitecture,"TreeD"+Dig$(count,10)),tTree(4),areaPlant(gamLocation))
   TextureFoliage(FindChild(wArchitecture,"TreeE"+Dig$(count,10)),tTree(5),areaPlant(gamLocation))
   TextureFoliage(FindChild(wArchitecture,"TreeF"+Dig$(count,10)),tTree(6),areaPlant(gamLocation))
   TextureFoliage(FindChild(wArchitecture,"TreeG"+Dig$(count,10)),tTree(7),areaPlant(gamLocation))
   TextureFoliage(FindChild(wArchitecture,"Palm"+Dig$(count,10)),tPalm,0)
   ;plants
   TextureFoliage(FindChild(wArchitecture,"Reed"+Dig$(count,10)),tReeds,areaPlant(gamLocation))
   TextureFoliage(FindChild(wArchitecture,"Fern"+Dig$(count,10)),tPalm,0)
   TextureFoliage(FindChild(wArchitecture,"PlantA"+Dig$(count,10)),tFlower(1),areaPlant(gamLocation))
   TextureFoliage(FindChild(wArchitecture,"PlantB"+Dig$(count,10)),tFlower(2),areaPlant(gamLocation))
   TextureFoliage(FindChild(wArchitecture,"PlantC"+Dig$(count,10)),tFlower(3),areaPlant(gamLocation))
   TextureFoliage(FindChild(wArchitecture,"PlantD"+Dig$(count,10)),tFlower(4),areaPlant(gamLocation))
   ;trees
   ;TextureFoliageFromFile(FindChild(wArchitecture,"TreeA"+Dig$(count,10)),"Tree01",areaPlant(gamLocation))
   ;TextureFoliageFromFile(FindChild(wArchitecture,"TreeB"+Dig$(count,10)),"Tree02",areaPlant(gamLocation))
   ;TextureFoliageFromFile(FindChild(wArchitecture,"TreeC"+Dig$(count,10)),"Tree03",areaPlant(gamLocation))
   ;TextureFoliageFromFile(FindChild(wArchitecture,"TreeD"+Dig$(count,10)),"Tree04",areaPlant(gamLocation))
   ;TextureFoliageFromFile(FindChild(wArchitecture,"TreeE"+Dig$(count,10)),"Tree05",areaPlant(gamLocation))
   ;TextureFoliageFromFile(FindChild(wArchitecture,"TreeF"+Dig$(count,10)),"Tree06",areaPlant(gamLocation))
   ;TextureFoliageFromFile(FindChild(wArchitecture,"TreeG"+Dig$(count,10)),"Tree07",areaPlant(gamLocation))
   ;TextureFoliageFromFile(FindChild(wArchitecture,"Palm"+Dig$(count,10)),"Palm",0)
   ;plants
   ;TextureFoliageFromFile(FindChild(wArchitecture,"Reed"+Dig$(count,10)),"Reeds",areaPlant(gamLocation))
   ;TextureFoliageFromFile(FindChild(wArchitecture,"Fern"+Dig$(count,10)),"Palm",0)
   ;TextureFoliageFromFile(FindChild(wArchitecture,"PlantA"+Dig$(count,10)),"Flower01",areaPlant(gamLocation))
   ;TextureFoliageFromFile(FindChild(wArchitecture,"PlantB"+Dig$(count,10)),"Flower02",areaPlant(gamLocation))
   ;TextureFoliageFromFile(FindChild(wArchitecture,"PlantC"+Dig$(count,10)),"Flower03",areaPlant(gamLocation))
   ;TextureFoliageFromFile(FindChild(wArchitecture,"PlantD"+Dig$(count,10)),"Flower04",areaPlant(gamLocation))
  Next
  ;special fig tree texture
  If gamStory>50 And gamLocation=10
   TextureFoliage(FindChild(wArchitecture,"TreeG01"),tTree(2),areaPlant(gamLocation))
  EndIf
End Function

;TEXTURE FOLIAGE
Function TextureFoliage(entity,tex,plant)
 If entity>0 And tex>0
  If optPlants=0 And (tex=tReeds Or tex=tFlower(1) Or tex=tFlower(2) Or tex=tFlower(3) Or tex=tFlower(4))
   HideEntity entity
  Else
   EntityTexture entity,tex
   EntityType entity,0,0
   If plant>0
    PositionEntity entity,EntityX(entity),TerrainY(wTerrain,EntityX(entity),0,EntityZ(entity)),EntityZ(entity)
   EndIf
  EndIf
 EndIf
End Function

;TEXTURE FOLIAGE (from file)
Function TextureFoliageFromFile(entity,filer$,plant)
 If entity>0 And filer$<>""
  tex=LoadTexture("World/Foliage/"+filer$+".png",4)
  EntityTexture entity,tex
  FreeTexture tex
  EntityType entity,0,0
  If plant>0
   PositionEntity entity,EntityX(entity),TerrainY(wTerrain,EntityX(entity),0,EntityZ(entity)),EntityZ(entity)
  EndIf
 EndIf
End Function

;--------------------------------------------------------------------
;/////////////////////////// ATMOSPHERE /////////////////////////////
;--------------------------------------------------------------------
;LOAD ATMOSPHERE
Function LoadAtmos()
 ;camera
 cam=CreateCamera()
 CameraViewport cam,0,0,GraphicsWidth(),GraphicsHeight()
 CameraZoom cam,1.5
 EntityType cam,5,0
 EntityRadius cam,5 
 If camX#=0 And camY#=0 And camZ#=0 Then camY#=areaSpawnY#(gamLocation)
 If gamLocation=14
  If camX#>-160 And camX#<140 And camZ#>-120 And camZ#<170 And camY#<155 Then camX#=165 : camZ#=150
 EndIf
 If camX#<areaCamX1#(gamLocation) Then camX#=areaCamX1#(gamLocation)
 If camX#>areaCamX2#(gamLocation) Then camX#=areaCamX2#(gamLocation)
 If camZ#<areaCamZ1#(gamLocation) Then camZ#=areaCamZ1#(gamLocation)
 If camZ#>areaCamZ2#(gamLocation) Then camZ#=areaCamZ2#(gamLocation)
 camTX#=camX# : camTY#=camY# : camTZ#=camZ#
 camOldX#=camX# : camOldY#=camY# : camOldZ#=camZ#
 camPivX#=0 : camPivY#=0 : camPivZ#=0 
 PositionEntity cam,camX#,camY#,camZ# 
 camType=1 : camAccel=100 : camPivAccel=100
 ;pivot
 dummy=CreatePivot()
 camPivot=CreatePivot() 
 PositionEntity camPivot,camPivX#,camPivY#,camPivZ#
 ;3D listener
 range#=0.02
 camListener=CreateListener(cam,range#,range#,range#)
 ;fog effect
 CameraRange cam,1,2250 
 If optFog>0
  CameraFogMode cam,1
  CameraFogRange cam,250,1000
 EndIf
 ;lighting
 light=CreateLight(3)
 lightPivot=CreatePivot()
 PositionEntity light,Rnd(-250,250),150,Rnd(-250,250)
 PositionEntity lightPivot,Rnd(-250,250),0,Rnd(-250,250)
 PointEntity light,lightPivot
 ;ambR#=0 : ambG#=0 : ambB#=0
 ;lightR#=0 : lightG#=0 : lightB#=0
 ;atmosR#=0 : atmosG#=0 : atmosB#=0
 ;skyR#=0 : skyG#=0 : skyB#=0
 ;sound effect
 LoopSound sAtmos
 chAtmos=EmitSound(sAtmos,cam)
 ChannelVolume chAtmos,Rnd#(0.1,0.3)
 ;word of god
 LoopSound sWord
 chWord=EmitSound(sWord,cam)
 chWordVol#=0 : chWordTargetVol#=chWordVol#
 ChannelVolume chWord,chWordVol#
End Function

;MANAGE ATMOSPHERE
Function ManageAtmos()
 ;increment time
 gamClock=gamClock+1
 If KeyDown(56) And KeyDown(12) Then gamClock=gamClock-100 : atmosChangeTim=10
 If KeyDown(56) And KeyDown(13) Then gamClock=gamClock+100 : atmosChangeTim=10
 If gamStory=36 And promoUsed(160)>0 And gamLocation<>4 Then gamClock=gamClock+100 : atmosChangeTim=10
 If gamClock<0 Then gamDate=gamDate-1 : gamClock=20000 
 If gamClock>20000 Then gamDate=gamDate+1 : gamClock=0 
 If gamDate<0 Then gamDate=0
 ;call to prayer
 If gamStory=>29 And gamStory<>36 And AtWar(charPlayer(charJesus))=0
  If gamClock=20000-50 Or gamClock=3000-50 Or gamClock=8000-50 Or gamClock=11000-50 Or gamClock=14000-50 
   If gamPromo>0 Then vol#=0.1 Else vol#=1
   ProduceSound(0,sAdhan(Rnd(1,4)),0,vol#)
  EndIf
 EndIf
 ;day properties
 If gamClock=>3000 And gamClock=<8000
  ambTR#=220 : ambTG#=210 : ambTB#=200
  lightTR#=250 : lightTG#=230 : lightTB#=150
  atmosTR#=200 : atmosTG#=200 : atmosTB#=240
  skyTR#=255 : skyTG#=255 : skyTB#=255
 EndIf
 ;dawn/dusk properties
 If (gamClock=>0 And gamClock=<3000) Or (gamClock=>8000 And gamClock=<11000)
  ambTR#=220 : ambTG#=190 : ambTB#=180
  lightTR#=150 : lightTG#=100 : lightTB#=50
  atmosTR#=175 : atmosTG#=100 : atmosTB#=75
  skyTR#=200 : skyTG#=200 : skyTB#=200
 EndIf
 ;twilight properties
 If (gamClock=>11000 And gamClock=<14000) Or (gamClock=>17000 And gamClock=<20000)
  ambTR#=150 : ambTG#=140 : ambTB#=130
  lightTR#=10 : lightTG#=20 : lightTB#=30
  atmosTR#=100 : atmosTG#=90 : atmosTB#=120
  skyTR#=150 : skyTG#=150 : skyTB#=150
 EndIf
 ;night properties
 If gamClock=>14000 And gamClock=<17000
  ambTR#=70 : ambTG#=60 : ambTB#=50
  lightTR#=10 : lightTG#=15 : lightTB#=20
  atmosTR#=20 : atmosTG#=20 : atmosTB#=40
  skyTR#=75 : skyTG#=75 : skyTB#=75
 EndIf
 ;apply ambience
 atmosChangeTim=atmosChangeTim-1
 If atmosChangeTim<0 Then atmosChangeTim=0
 changer#=0.1
 If atmosChangeTim>0 Then changer#=2.0
 ;If gotim<100 Then changer#=PercentOf#(10.0,gotim)
 If gotim<0 Then changer#=10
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
 ;apply sky
 If skyR#<skyTR# Then skyR#=skyR#+changer#
 If skyR#>skyTR# Then skyR#=skyR#-changer#
 If skyG#<skyTG# Then skyG#=skyG#+changer#
 If skyG#>skyTG# Then skyG#=skyG#-changer#
 If skyB#<skyTB# Then skyB#=skyB#+changer#
 If skyB#>skyTB# Then skyB#=skyB#-changer# 
 EntityColor wSky,skyR#,skyG#,skyB#
 ;rearrange light
 If KeyDown(56) And KeyDown(14)
  PositionEntity light,Rnd(-250,250),150,Rnd(-250,250)
  PositionEntity lightPivot,Rnd(-250,250),0,Rnd(-250,250)
  PointEntity light,lightPivot
 EndIf
 ;water flow
 wWaterFlow#=wWaterFlow#-0.001
 PositionTexture tWater,wWaterFlow#,0
 ;water level
 If gotim>0
  If wWaterLevel#<0 Then wWaterLevel#=wWaterLevel#+0.01
  If wWaterLevel#>0 Then wWaterLevel#=wWaterLevel#-0.01
  If gamStory=29 And gamPromo<>29 And wWaterLevel#>-40 Then wWaterLevel#=wWaterLevel#-0.02 ;drought
  If gamStory=>42 And gamStory=<43 And gamPromo<>43 And wWaterLevel#<30 Then wWaterLevel#=wWaterLevel#+0.02 ;flood
  PositionEntity wWater,0,wWaterLevel#,0
 EndIf
End Function

;--------------------------------------------------------------------
;//////////////////// CAMERA OPERATIONS /////////////////////////////
;--------------------------------------------------------------------
Function Camera()
 ;honour collision detection
 camX#=EntityX(cam) : camY#=EntityY(cam) : camZ#=EntityZ(cam)
 camOldX#=camX# : camOldY#=camY# : camOldZ#=camZ#
 ;clock camera change
 If camType<>camOldType Then camAccel=0
 camOldType=camType
 ;camera type
 camOverride=camOverride-1
 If camOverride<0 Then camOverride=0
 If camOverride=0
  camType=1
  If pAnim(camFoc)=20 Or pAnim(camFoc)=21 Or pAnim(camFoc)=23 Or pAnim(camFoc)=24 Then camType=11 ;meditating
  If pAnim(camFoc)=>190 And pAnim(camFoc)=<196 Then camType=11 ;praying
  If pAnim(camFoc)=30 Or pAnim(camFoc)=31 Then camType=11 ;hugging
  If pAnim(camFoc)=160 Then camType=12 ;dying on back
  If pAnim(camFoc)=161 Then camType=13 ;dying on front
  If pAnim(camFoc)=164 Then camType=14 ;breakdown
  If charCrucified(pChar(camFoc))>0 Then camType=15 ;crucified
  If pAnim(camFoc)=162 Or pAnim(camFoc)=163 Or pAnim(camFoc)=167 Then camType=16 ;dead
  If gamStory=61 Then camType=16 ;ending
  If gamPromo>0 Then camType=10 ;promo
 EndIf
 ;trigger manual
 camMouseX#=MouseXSpeed()/2
 camMouseY#=-(MouseYSpeed()/2)
 If camMouseX#<>0 Or camMouseY#<>0 Then camType=0 : camOverride=25
 MoveMouse rX#(400),rY#(300)
 ;determine focus
 If gamPromo=0
  camFoc=charPlayer(charStar)
  If charOvershadow(charStar)>0 Then camFoc=charPlayer(charOvershadow(charStar))
  If gamTrial>0 And charPlayer(charPilate)>0 Then camFoc=charPlayer(charPilate)
 EndIf
 ;focus on character
 If camFoc>0
  camPivTX#=pX#(camFoc) : camPivTZ#=pZ#(camFoc) 
  offset#=GetDistance#(camX#,camZ#,pX#(camFoc),pZ#(camFoc))
  If offset#>100 Then offset#=100
  camPivTY#=(pLimbY#(camFoc,1)+1)-PercentOf#(15,offset#)
  If camType=11
   If (pAnim(camFoc)=>190 And pAnim(camFoc)=<192) Or pAnim(camFoc)=196 Then camPivTY#=pY#(camFoc)+15
   If pAnim(camFoc)=>193 And pAnim(camFoc)=<195 Then camPivTY#=pY#(camFoc)+8
  EndIf
  If camType=10 And pAnim(camFoc)=>20 And ReachedCord(pLimbX#(camFoc,1),pLimbZ#(camFoc,1),pX#(camFoc),pZ#(camFoc),5)=0
   camPivTX#=pLimbX#(camFoc,1)
   camPivTY#=pLimbY#(camFoc,1)
   camPivTZ#=pLimbZ#(camFoc,1)
  EndIf 
 EndIf
 ;follow hand-over
 If gamPromo=169 And promoTim>100 And promoTim<350
  If pHolding(promoActor(1))>0 Then v=promoActor(1) Else v=promoActor(2)
  camPivTX#=pLimbX#(v,21) : camPivTY#=pLimbY#(v,21) : camPivTZ#=pLimbZ#(v,21)
 EndIf 
 ;camera orientation
 If camType=16 
  camA#=camA#+0.25
 Else
  camTA#=CleanAngle#(pA#(camFoc))
  turner#=1.0
  If SatisfiedAngle(camA#,camTA#,turner#)=0 Then camA#=camA#+ReachAngle#(camA#,camTA#,turner#) Else camA#=camTA#
 EndIf
 camA#=CleanAngle#(camA#)
 ;GET TARGET POSITION
 ;manual control
 If camType=0
  If MouseDown(1) Or MouseDown(2)
   If camMouseY#>0 And ReachedCord(camX#,camZ#,camPivTX#,camPivTZ#,10) And camY#=>pY#(camFoc) And camY#=<pY#(camFoc)+TranslateHeight#(camFoc,40)
    MoveEntity cam,camMouseX#,0,0
   Else
    MoveEntity cam,camMouseX#,0,camMouseY#
   EndIf
  Else
   MoveEntity cam,camMouseX#,camMouseY#/2,0
  EndIf
  camX#=EntityX(cam) : camTX#=camX#
  camY#=EntityY(cam) : camTY#=camY#
  camZ#=EntityZ(cam) : camTZ#=camZ#
 EndIf
 ;level follow
 If camType=1
  PositionEntity dummy,camPivTX#,pY#(camFoc),camPivTZ#
  RotateEntity dummy,0,camA#,0
  zoom#=80
  MoveEntity dummy,0,15+(zoom#/3),-zoom#
  camTX#=EntityX(dummy) : camTY#=EntityY(dummy) : camTZ#=EntityZ(dummy) 
 EndIf 
 ;cut-scene head shot
 If camType=10
  If pFoc(camFoc)>0
   offset#=30-GetDistance#(pX#(camFoc),pZ#(camFoc),pX#(pFoc(camFoc)),pZ#(pFoc(camFoc)))
   If offset#<0 Then offset#=0
  Else
   offset#=0
  EndIf
  nearestSide=NearestSideTo(camFoc,camX#,camZ#)
  If nearestSide=1 Then swing#=(-10)-offset# Else swing#=10+offset#
  zoom#=20
  If gamPromo=16 And promoTim>675 And promoTim<975 Then zoom#=120 : swing#=swing#*5
  If gamPromo=29 And promoTim>350 And promoTim<650 Then zoom#=120 : swing#=swing#*5
  If gamPromo=43 And promoTim>350 And promoTim<650 Then zoom#=120 : swing#=swing#*5
  If gamPromo=113 And promoTim>400 And promoTim<650 Then zoom#=120 : swing#=swing#*5 
  If gamPromo=169 And promoTim>100 And promoTim<350 Then zoom#=zoom#*2 : swing#=swing#*2 
  PositionEntity dummy,pX#(camFoc),camPivTY#,pZ#(camFoc)
  RotateEntity dummy,0,pA#(camFoc),0
  MoveEntity dummy,swing#,0,zoom#
  camTX#=EntityX(dummy) : camTY#=EntityY(dummy) : camTZ#=EntityZ(dummy)  
  If pAnim(camFoc)=154 Or pAnim(camFoc)=194 Then camTY#=pY#(camFoc)
  camA#=CleanAngle#(EntityYaw(cam,1))
 EndIf
 ;meditation view
 If camType=11
  zoom#=40 : swing#=0
  If pAnim(camFoc)=21 Or pAnim(camFoc)=30 Or pAnim(camFoc)=31
   nearestSide=NearestSideTo(camFoc,camX#,camZ#)
   If nearestSide=1 Then swing#=-10 Else swing#=10
  EndIf
  If pAnim(camFoc)=>190 And pAnim(camFoc)=<196
   nearestSide=NearestSideTo(camFoc,camX#,camZ#)
   If nearestSide=1 Then swing#=-15 Else swing#=15
   zoom#=50
  EndIf
  PositionEntity dummy,camPivTX#,camPivTY#,camPivTZ#
  RotateEntity dummy,0,pA#(camFoc),0
  MoveEntity dummy,swing#,0,zoom#
  camTX#=EntityX(dummy) : camTY#=EntityY(dummy) : camTZ#=EntityZ(dummy) 
  ;If pAnim(camFoc)=>193 And pAnim(camFoc)=<196 Then camTY#=pY#(camFoc)
  camA#=CleanAngle#(EntityYaw(cam,1))
 EndIf
 ;dying on back
 If camType=12
  nearestSide=NearestSideTo(camFoc,camX#,camZ#)
  PositionEntity dummy,camPivTX#,camPivTY#,camPivTZ#
  RotateEntity dummy,0,pA#(camFoc),0
  If nearestSide=1 Then swing#=-15 Else swing#=15
  MoveEntity dummy,swing#,0,20
  camTX#=EntityX(dummy) : camTZ#=EntityZ(dummy)  
  camTY#=pY#(camFoc)+10
  camA#=CleanAngle#(EntityYaw(cam,1))
 EndIf
 ;dying on front
 If camType=13
  nearestSide=NearestSideTo(camFoc,camX#,camZ#)
  PositionEntity dummy,camPivTX#,camPivTY#,camPivTZ#
  RotateEntity dummy,0,pA#(camFoc),0
  If nearestSide=1 Then swing#=-10 Else swing#=10
  MoveEntity dummy,swing#,0,40
  camTX#=EntityX(dummy) : camTZ#=EntityZ(dummy)  
  camTY#=pY#(camFoc)+1
  camA#=CleanAngle#(EntityYaw(cam,1))
 EndIf
 ;nervous breakdown
 If camType=14
  nearestSide=NearestSideTo(camFoc,camX#,camZ#)
  PositionEntity dummy,camPivTX#,camPivTY#,camPivTZ#
  RotateEntity dummy,0,pA#(camFoc),0
  If nearestSide=1 Then swing#=-20 Else swing#=20
  MoveEntity dummy,swing#,0,40
  camTX#=EntityX(dummy) : camTZ#=EntityZ(dummy)  
  camTY#=pY#(camFoc)+5
  camA#=CleanAngle#(EntityYaw(cam,1))
 EndIf
 ;crucifixion view
 If camType=15
  nearestSide=NearestSideTo(camFoc,camX#,camZ#)
  PositionEntity dummy,camPivTX#,camPivTY#,camPivTZ#
  RotateEntity dummy,0,pA#(camFoc),0
  If nearestSide=1 Then swing#=-20 Else swing#=20
  MoveEntity dummy,swing#,-20,40
  camTX#=EntityX(dummy) : camTY#=EntityY(dummy) : camTZ#=EntityZ(dummy)  
  camA#=CleanAngle#(EntityYaw(cam,1))
 EndIf
 ;dead ascent
 If camType=16
  PositionEntity dummy,camPivTX#,pY#(camFoc),camPivTZ#
  RotateEntity dummy,0,camA#,0
  MoveEntity dummy,0,0,-20
  camTX#=EntityX(dummy) : camTZ#=EntityZ(dummy) 
  If gamStory=61 Then camTX#=-100 : camTZ#=-200
  camTY#=500
 EndIf
 ;peep through prison doors
 If gamLocation=4
  prison=FindPrison(camFoc,0)
  If prison=1 Or prison=2 Or prison=5
   If camZ#>EntityZ(FindChild(wArchitecture,"Bars0"+prison),1) Then camTX#=EntityX(FindChild(wArchitecture,"Bars0"+prison),1)
  EndIf
  If prison=3 Or prison=4 Or prison=6
   If camX#>EntityX(FindChild(wArchitecture,"Bars0"+prison),1) Then camTZ#=EntityZ(FindChild(wArchitecture,"Bars0"+prison),1)
  EndIf
 EndIf
 ;kaba logic
 If gamLocation=14 And gamPromo=0
  If InsideKaba(pX#(camFoc),pY#(camFoc),pZ#(camFoc)) Then camTX#=110 : camTZ#=20
  If pX#(camFoc)>100 And pX#(camFoc)<140 And pZ#(camFoc)>5 And pZ#(camFoc)<45 And pY#(camFoc)<90 Then camTX#=160 : camTZ#=65
 EndIf
 ;PURSUE TARGETS
 ;camera tracking 
 If gotim>0 
  speeder=120-gotim
  If gamTrial>0 Then speeder=240-gotim
  If speeder<60 Then speeder=60
  If pAnim(camFoc)=11 Or pAnim(camFoc)=12
   If SatisfiedAngle(pTA#(camFoc),EntityYaw#(cam)+180,80)
    If pAnim(camFoc)=11 Then speeder=speeder-(speeder/4)
    If pAnim(camFoc)=12 Then speeder=speeder/2
   EndIf
  EndIf
  GetSmoothSpeeds(camX#,camTX#,camY#,camTY#,camZ#,camTZ#,speeder)
  If camType=16
   speedY#=0.75
   If gamStory=61 Then speedX#=speedX#/10 : speedZ#=speedZ#/10
  EndIf
  If camType<>camOldType Then camAccel=0
  camAccel=camAccel+2
  If camAccel>100 Then camAccel=100
  speedX#=PercentOf#(speedX#,camAccel)
  speedY#=PercentOf#(speedY#,camAccel)
  speedZ#=PercentOf#(speedZ#,camAccel)
  If gamPromo<>80 Then speedY#=speedY#/2
  If camX#<camTX# Then camX#=camX#+speedX#
  If camX#>camTX# Then camX#=camX#-speedX#
  If camY#<camTY# Then camY#=camY#+speedY#
  If camY#>camTY# Then camY#=camY#-speedY#
  If camZ#<camTZ# Then camZ#=camZ#+speedZ#
  If camZ#>camTZ# Then camZ#=camZ#-speedZ#
 EndIf
 ;world limitations
 If camType>0
  If camX#<areaCamX1#(gamLocation) And camOldX#=>areaCamX1#(gamLocation) Then camX#=areaCamX1#(gamLocation)
  If camX#>areaCamX2#(gamLocation) And camOldX#=<areaCamX2#(gamLocation) Then camX#=areaCamX2#(gamLocation)
  If camZ#<areaCamZ1#(gamLocation) And camOldZ#=>areaCamZ1#(gamLocation) Then camZ#=areaCamZ1#(gamLocation)
  If camZ#>areaCamZ2#(gamLocation) And camOldZ#=<areaCamZ2#(gamLocation) Then camZ#=areaCamZ2#(gamLocation)
  If gamPromo=0
   If InsideKaba(camX#,camY#,camZ#) And InsideKaba(camOldX#,camOldY#,camOldZ#)=0 Then camX#=camOldX# : camZ#=camOldZ#
  EndIf
 EndIf
 If camY#<wWaterLevel#+5 Then camY#=wWaterLevel#+5 
 If camY#<TerrainY(wTerrain,camX#,camY#,camZ#) Then camY#=TerrainY(wTerrain,camX#,camY#,camZ#)+1
 ;pivot tracking 
 speeder=30
 If pAnim(camFoc)=11 Or pAnim(camFoc)=12
  If SatisfiedAngle(pTA#(camFoc),EntityYaw#(cam)+180,80)
   If pAnim(camFoc)=11 Then speeder=speeder-(speeder/3)
   If pAnim(camFoc)=12 Then speeder=speeder/3 
  EndIf
 EndIf
 GetSmoothSpeeds(camPivX#,camPivTX#,camPivY#,camPivTY#,camPivZ#,camPivTZ#,speeder)
 camPivAccel=camPivAccel+1
 If camPivAccel>100 Then camPivAccel=100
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

;--------------------------------------------------------------------------
;///////////////////////// RELATED FUNCTIONS //////////////////////////////
;--------------------------------------------------------------------------

;NEAREST SIDE TO (STANDING PLAYER)
Function NearestSideTo(cyc,x#,z#) ;1=left, 2=right 
 ;find distance to left
 ProjectDummy(cyc,-20,0,0)
 leftX#=EntityX(dummy) : leftZ#=EntityZ(dummy)
 ;find distance to right
 ProjectDummy(cyc,20,0,0)
 rightX#=EntityX(dummy) : rightZ#=EntityZ(dummy)
 ;return closest
 If GetDistance#(x#,z#,leftX#,leftZ#)<GetDistance#(x#,z#,rightX#,rightZ#) Then value=1 Else value=2
 Return value
End Function

;CALCULATE GRID X/Z POSITION
Function TerrainCord(location#)
 value=Int((location#+640)/5)
 If value<1 Then value=1
 If value>256 Then value=256
 Return value
End Function

;CHANGE TERRAIN
Function ChangeTerrain(x#,z#,change#)
 For gridX=32 To 224
  For gridZ=32 To 224
   distance#=GetDistance#(gridX,gridZ,TerrainCord(x#),TerrainCord(z#))
   If distance#<32
    factor#=GetPercent#(32-distance#,32)
    newHeight#=TerrainHeight(wTerrain,gridX,gridZ)+PercentOf#(change#,factor#)
    If newHeight#<0 Then newHeight#=0
    If newHeight#>1.0 Then newHeight#=1.0
    ModifyTerrain(wTerrain,gridX,gridZ,newHeight#,1) 
   EndIf
  Next
 Next
End Function

;RELOCATE CHARACTERS
Function RelocateCharacters()
 For char=1 To no_chars
  If char<>charStar
   ;remove dead bodies
   chance=10
   If charCrucified(char)>0 Then chance=chance*2
   randy=Rnd(0,chance)
   If randy=<1 And (charAnim(char)=162 Or charAnim(char)=163 Or charAnim(char)=167) And DeathViable(char) 
    If charHolding(char)>0 Then stockCarrier(charHolding(char))=0 : charHolding(char)=0
    charLocation(char)=0
   EndIf
   ;give birth to offspring!
   If charPregnant(char)>0
    charSpouse(char)=charPregnant(char)
    If charSpouse(char)=charStar Then charPromo(char)=116
    charPregnant(char)=0
    Repeat
     kid=Rnd(1,no_chars)
    Until DeathViable(kid) And kid<>charStar And kid<>char And kid<>charSpouse(char)
    GenerateCharacter(kid,charSpouse(char),char)
   EndIf
   ;generate new incarnation
   randy=Rnd(0,10)
   If randy=<1 And charLocation(char)=0 And DeathViable(char) And char<>charJesus And char<>charSatan
    GenerateCharacter(char,0,0)
   EndIf
   ;converts muslims
   If gamStory=>16
    randy=Rnd(0,1000)
    If randy=<1 And charRole(char)=0 And DeathViable(char) Then ChangeRole(char,2)
   EndIf
   ;relocate living characters
   If charLocation(char)>0 And charCrucified(char)=0 And charAnim(char)<>162 And charAnim(char)<>163 And charAnim(char)<>167
    ;new area
    randy=Rnd(0,100)
    If randy=<1 Or (randy=<10 And char=charSatan)
     Repeat
      area=Rnd(1,no_areas) : satisfied=1
      If char<>charJesus And char<>charSatan
       randy=Rnd(0,2)
       If randy=0 And area<>charHome(char) Then satisfied=0
      EndIf
      randy=Rnd(0,1)
      If randy=0 And areaInhabitable(area)<2 Then satisfied=0
      randy=Rnd(0,1)
      If randy=0 And char=charSatan And area<>charLocation(charStar) Then satisfied=0
      If areaInhabitable(area)=0 Then satisfied=0
      If area=charLocation(char) Then satisfied=0
     Until satisfied=1
     MoveToLocation(char,area)
    EndIf
    ;random afflictions
    If DeathViable(char)
     randy=Rnd(0,1000)
     If randy=0 And charRole(char)<>1 Then ImprisonCharacter(char,Rnd(1,6)) ;prison
     If randy=1 And charRole(char)<>1 Then CrucifyCharacter(char,Rnd(1,5)) ;crucifixion
     If randy=2 Then charLocation(char)=0 ;death
     randy=Rnd(0,1000)
     If randy=0 Then charInjured(char,Rnd(0,5))=100000 : MessUpCharacter(char,1)
     If randy=1
      Repeat
       limb=Rnd(1,50)
      Until limbSource(limb)>0
      charScar(char,limb)=5
     EndIf 
     If randy=2 Then MessUpCharacter(char,1)
     If randy=3 And charCrucified(char)=0 Then charAnim(char)=Rnd(162,163) : charHealth(char)=0
     If randy=4 Then charDizzyTim(char)=Rnd(1000,10000)
     If randy=5 Then charBlindTim(char)=Rnd(1000,10000)
    EndIf
    ;keep families together
    If charMother(char)>0 And charLocation(char)<>charLocation(charMother(char))
     MoveToLocation(char,charLocation(charMother(char)))
    EndIf
    spouse=charSpouse(char)
    If GetGender(char)=1 And charSpouse(char)>0 And charLocation(char)<>charLocation(charSpouse(char))
     MoveToLocation(char,charLocation(charSpouse(char)))
    EndIf
   EndIf
  EndIf
 Next
End Function

;MOVE CHARACTER TO LOCATION
Function MoveToLocation(char,area)
 If charLocation(char)<>area
  charLocation(char)=area
  Repeat
   charX#(char)=Rnd(areaSpawnX1#(charLocation(char)),areaSpawnX2#(charLocation(char)))
   charZ#(char)=Rnd(areaSpawnZ1#(charLocation(char)),areaSpawnZ2#(charLocation(char)))
   satisfied=1
   If charLocation(char)=11 And ReachedCord(charX#(char),charZ#(char),0,0,50) Then satisfied=0
   If charLocation(char)=14 And ReachedCord(charX#(char),charZ#(char),27,13,100) Then satisfied=0
  Until satisfied=1
  charY#(char)=areaSpawnY#(charLocation(char)) : charA#(char)=Rnd(0,360)
  If charHolding(char)>0
   holder=charHolding(char)
   stockLocation(charHolding(char))=charLocation(char)
  EndIf
  If charCrucified(char)>0 And charLocation(char)<>8 Then charCrucified(char)=0
  charAnim(char)=0
 EndIf
End Function

;COUNT POPULATION
Function CountPopulation(area,role)
 population=0
 For char=1 To no_chars
  If (slot=0 And charHome(char)=area) Or (slot>0 And charLocation(char)=area) Or area=0 
   If charRole(char)=role Or role=-1 Then population=population+1
  EndIf
 Next
 Return population
End Function

;COUNT GENDER
Function CountGender(area,gender)
 population=0
 For char=1 To no_chars
  If (slot=0 And charHome(char)=area) Or (slot>0 And charLocation(char)=area) Or area=0 
   If GetGender(char)=gender Then population=population+1
  EndIf
 Next
 Return population
End Function

;COUNT CHILDREN
Function CountKids(area)
 population=0
 For char=1 To no_chars
  If (slot=0 And charHome(char)=area) Or (slot>0 And charLocation(char)=area) Or area=0 
   If charAge(char)<18 Then population=population+1
  EndIf
 Next
 Return population
End Function

;BUILD UP POPULATION
Function IncreasePopulation(area,population,role)
 If population>CountPopulation(0,role) Then population=CountPopulation(0,role)
 While CountPopulation(area,role)<population And CountPopulation(area,-1)<optPopulation
  its=0
  Repeat
   satisfied=1 : its=its+1
   newbie=Rnd(1,no_chars)
   If role=>0 And charRole(newbie)<>role Then satisfied=0
   If charLocation(newbie)=0 Or charLocation(newbie)=area Then satisfied=0
   If charHealth(newbie)=<0 Or charCrucified(newbie)>0 Then satisfied=0
   ;If charSpouse(newbie)=charStar Or charFather(newbie)=charStar Then satisfied=0 
   If newbie=charStar Or newbie=charJesus Or newbie=charChristian Or newbie=charChrist Then satisfied=0 
   If its>1000 Then satisfied=1 ;: newbie=0
  Until satisfied=1
  If newbie>0 Then MoveToLocation(newbie,area)
 Wend
End Function

;REDUCE POPULATION
Function ReducePopulation(area,population,role)
 wits=0
 While CountPopulation(area,role)>population And wits<100
  wits=wits+1
  ;find character to remove
  its=0
  Repeat
   satisfied=1 : its=its+1
   exile=Rnd(1,no_chars) 
   If role=>0 And charRole(exile)<>role Then satisfied=0
   If charLocation(exile)<>area Then satisfied=0
   ;If charSpouse(exile)=charStar Or charFather(exile)=charStar Then satisfied=0
   If exile=charStar Then satisfied=0
   If charCrucified(exile)>0 Then satisfied=0
   If its>100 Then satisfied=1 : exile=0
  Until satisfied=1
  ;find new place to go
  If exile>0
   Repeat
    newArea=Rnd(1,no_areas) : satisfied=1
    randy=Rnd(0,1)
    If randy=0 And exile<>charJesus And newArea<>charHome(exile) Then satisfied=0
    randy=Rnd(0,1)
    If (randy=0 And areaInhabitable(newArea)<2) Or areaInhabitable(newArea)=0 Then satisfied=0
    If newArea=charLocation(exile) Then satisfied=0
   Until satisfied=1
   MoveToLocation(exile,newArea)
  EndIf
 Wend
End Function

;COUNT IN SCENE
Function CountInScene(role)
 population=0
 For v=1 To no_plays
  If pAnim(v)<>162 And pAnim(v)<>163 And pChar(v)<>charPilate
   If charRole(pChar(v))=role Or role=-1 Or (role=2 And pChar(v)=charStar) Or (role=2 And pChar(v)=charJesus) Or (role=2 And pChar(v)=charUbbay)
    population=population+1
   EndIf
  EndIf
 Next
 Return population
End Function

;FREE UP CROSS
Function FreeCross(cross)
 For char=1 To no_chars
  If charCrucified(char)=cross Then charLocation(char)=0 : charCrucified(char)=0
 Next
End Function

;CRUCIFY CHARACTER
Function CrucifyCharacter(char,cross)
 If charCrucified(char)<>cross
  If charHolding(char)>0 Then stockCarrier(charHolding(char))=0 : charHolding(char)=0
  MoveToLocation(char,8) 
  FreeCross(cross)
  charCrucified(char)=cross
  charAnim(char)=165
  charHealth(char)=Rnd(750,1000) 
  If char=charStar Then charHealth(char)=charHealth(char)/2
  If charUpperCostume(char)=>5 Then charUpperCostume(char)=1+GetGender(char) : charLowerCostume(char)=charUpperCostume(char)
  charUpperRobe(char)=0
  If char=charJesus And charLowerRobe(char)>2 Then charLowerRobe(char)=2
  If charHatStyle(char)=4 Then charHatStyle(char)=0
  MessUpCharacter(char,2)
 EndIf
End Function

;IMPRISON CHARACTER
Function ImprisonCharacter(char,prison)
 MoveToLocation(char,4)
 If prison=1 Then charX#(char)=Rnd(-25,25) : charZ#(char)=Rnd(275,325)
 If prison=2 Then charX#(char)=Rnd(-125,-75) : charZ#(char)=Rnd(275,325)
 If prison=3 Then charX#(char)=Rnd(250,300) : charZ#(char)=Rnd(50,100)
 If prison=4 Then charX#(char)=Rnd(235,285) : charZ#(char)=Rnd(160,210)
 If prison=5 Then charX#(char)=Rnd(85,135) : charZ#(char)=Rnd(275,325)
 If prison=6 Then charX#(char)=Rnd(260,310) : charZ#(char)=Rnd(-55,-5)
 charY#(char)=40
 gamPrison(prison)=Rnd(1000,10000)
 charHealth(char)=charHealth(char)/2
 charMind(char)=charMind(char)/2
 MessUpCharacter(char,1)
End Function

;IDENTIFY PRISON (for player)
Function FindPrison(cyc,locked)
 prison=0
 If gamLocation=4 And pY#(cyc)=>15 And pY#(cyc)=<75
  If pX#(cyc)=>-50 And pX#(cyc)=<55 And pZ#(cyc)=>250 And pZ#(cyc)=<350
   If gamPrison(1)>0 Or locked=0 Then prison=1 
  EndIf
  If pX#(cyc)=>-155 And pX#(cyc)=<-50 And pZ#(cyc)=>250 And pZ#(cyc)=<350
   If gamPrison(2)>0 Or locked=0 Then prison=2  
  EndIf
  If pX#(cyc)=>60 And pX#(cyc)=<160 And pZ#(cyc)=>250 And pZ#(cyc)=<350
   If gamPrison(5)>0 Or locked=0 Then prison=5
  EndIf
  If pX#(cyc)=>225 And pX#(cyc)=<325 And pZ#(cyc)=>25 And pZ#(cyc)=<125
   If gamPrison(3)>0 Or locked=0 Then prison=3
  EndIf
  If pX#(cyc)=>210 And pX#(cyc)=<315 And pZ#(cyc)=>130 And pZ#(cyc)=<235
   If gamPrison(4)>0 Or locked=0 Then prison=4  
  EndIf
  If pX#(cyc)=>235 And pX#(cyc)=<340 And pZ#(cyc)=>-80 And pZ#(cyc)=<20
   If gamPrison(6)>0 Or locked=0 Then prison=6
  EndIf
 EndIf
 Return prison
End Function

;IDENTIFY PRISON (for character)
Function FindCharPrison(char)
 prison=0
 If charLocation(char)=29 And charY#(char)=>15 And charY#(char)=<75
  If gamPrison(1)>0 And charX#(char)=>-50 And charX#(char)=<50 And charZ#(char)=>-350 And charZ#(char)=<-250 Then prison=1
  If gamPrison(2)>0 And charX#(char)=>55 And charX#(char)=<155 And charZ#(char)=>-350 And charZ#(char)=<-250 Then prison=2  
  If gamPrison(5)>0 And charX#(char)=>-160 And charX#(char)=<-60 And charZ#(char)=>-350 And charZ#(char)=<-250 Then prison=5
  If gamPrison(3)>0 And charX#(char)=>-325 And charX#(char)=<-225 And charZ#(char)=>-125 And charZ#(char)=<25 Then prison=3
  If gamPrison(4)>0 And charX#(char)=>-310 And charX#(char)=<-210 And charZ#(char)=>-235 And charZ#(char)=<-135 Then prison=4  
  If gamPrison(6)>0 And charX#(char)=>-335 And charX#(char)=<-235 And charZ#(char)=>-20 And charZ#(char)=<80 Then prison=6
 EndIf
 Return prison
End Function

;INSIDE KABA?
Function InsideKaba(x#,y#,z#)
 inside=0
 If gamLocation=14
  If x#>-80 And x#<120 And z#>-105 And z#<90 And y#>30 And y#<150 Then inside=1
 EndIf
 Return inside
End Function

;POLLUTED KABA
Function PurifiedKaba()
 pure=1
 For v=1 To no_weaps
  If InsideKaba(weapX#(v),weapY#(v),weapZ#(v)) And (weapHidden(v)=0 Or weapCarrier(v)>0) Then pure=0
 Next
 Return pure
End Function