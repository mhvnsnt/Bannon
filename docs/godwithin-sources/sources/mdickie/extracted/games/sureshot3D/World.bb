;//////////////////////////////////////////////////////////////////////////////
;------------------------------ SURE SHOT: WORLD ------------------------------
;//////////////////////////////////////////////////////////////////////////////

;///////////////// LOAD LOCATION ///////////////////////
Function LoadLocation()
 ;********************* 1. WOODLANDS *********************
 ;1.1 WOODLANDS (PATH)
 If optStage=1
  world=LoadAnimMesh("World/Woodlands/Woodlands01.3ds")
  sAmbience=LoadSound("Sound/Ambience/Generic.wav")
  wNorth#=100 : wSouth#=-350 
  wEast#=250 : wWest#=-250
  wTop#=200 : wGround#=3.25
  wStageX#=5 : wStageZ#=-50
  TextureTrees(164,1)
 EndIf
 ;1.2 WOODLANDS (RIVER)
 If optStage=2
  world=LoadAnimMesh("World/Woodlands/Woodlands02.3ds")
  sAmbience=LoadSound("Sound/Ambience/River.wav")
  wNorth#=50 : wSouth#=-400 
  wEast#=250 : wWest#=-250
  wTop#=200 : wGround#=3.25
  wStageX#=5 : wStageZ#=-125
  ;water effect
  EntityTexture FindChild(world,"Water"),tWater
  EntityAlpha FindChild(world,"Water"),0.9
  TextureTrees(164,1)
 EndIf
 ;1.3 WOODLANDS (DEEP)
 If optStage=3
  world=LoadAnimMesh("World/Woodlands/Woodlands03.3ds")
  sAmbience=LoadSound("Sound/Ambience/Generic.wav")
  wNorth#=100 : wSouth#=-350 
  wEast#=250 : wWest#=-250
  wTop#=200 : wGround#=3.25
  wStageX#=5 : wStageZ#=-50
  TextureTrees(164,1)
 EndIf
 ;1.4 WOODLANDS (BASE)
 If optStage=4
  world=LoadAnimMesh("World/Woodlands/Woodlands04.3ds")
  sAmbience=LoadSound("Sound/Ambience/Generic.wav")
  wNorth#=100 : wSouth#=-350 
  wEast#=250 : wWest#=-250
  wTop#=200 : wGround#=3.25
  wStageX#=62 : wStageZ#=-80
  TextureTrees(164,1)
  ;hide crates if not standing
  If optStance<2
   HideEntity FindChild(world,"Crate09") : HideEntity FindChild(world,"Crate10")
   HideEntity FindChild(world,"Crate11") : HideEntity FindChild(world,"Crate12") 
  EndIf
 EndIf
 ;1.5 WOODLANDS (GATE)
 If optStage=5
  world=LoadAnimMesh("World/Woodlands/Woodlands05.3ds")
  sAmbience=LoadSound("Sound/Ambience/Generic.wav")
  wNorth#=100 : wSouth#=-400 
  wEast#=250 : wWest#=-250
  wTop#=200 : wGround#=3.25
  wStageX#=5 : wStageZ#=-100
  TextureTrees(164,1)
  ;texture wire fence
  EntityTexture FindChild(world,"Fence"),tFenceA
 EndIf
 ;********************* 2. PLAINS ************************
 ;2.1 PLAINS (emerging from grasslands)
 If optStage=6
  world=LoadAnimMesh("World/Plains/Plains01.3ds")
  sAmbience=LoadSound("Sound/Ambience/Generic.wav")
  wNorth#=100 : wSouth#=-350 
  wEast#=250 : wWest#=-250
  wTop#=200 : wGround#=12.0
  wStageX#=7 : wStageZ#=0
  TextureTrees(16,1)
 EndIf
 ;2.2 PLAINS (desolate road)
 If optStage=7
  world=LoadAnimMesh("World/Plains/Plains02.3ds")
  sAmbience=LoadSound("Sound/Ambience/Generic.wav")
  wNorth#=100 : wSouth#=-350 
  wEast#=250 : wWest#=-250
  wTop#=200 : wGround#=12.0
  wStageX#=0 : wStageZ#=0
 EndIf
 ;2.3 PLAINS (deep desert)
 If optStage=8
  world=LoadAnimMesh("World/Plains/Plains03.3ds")
  sAmbience=LoadSound("Sound/Ambience/Generic.wav")
  wNorth#=100 : wSouth#=-350 
  wEast#=250 : wWest#=-250
  wTop#=200 : wGround#=12.0
  wStageX#=0 : wStageZ#=0
  ;water effect
  EntityTexture FindChild(world,"Water"),tWater
  EntityAlpha FindChild(world,"Water"),0.9
 EndIf
 ;2.4 PLAINS (returning road)
 If optStage=9
  world=LoadAnimMesh("World/Plains/Plains04.3ds")
  sAmbience=LoadSound("Sound/Ambience/Generic.wav")
  wNorth#=100 : wSouth#=-350 
  wEast#=250 : wWest#=-250
  wTop#=200 : wGround#=12.0
  wStageX#=-2 : wStageZ#=12
  ;hide barriers if not standing
  If optStance=1
   HideEntity FindChild(world,"Barrier") : HideEntity FindChild(world,"Barrier02")
  EndIf
 EndIf
 ;2.5 PLAINS (base entrance)
 If optStage=10
  world=LoadAnimMesh("World/Plains/Plains05.3ds")
  sAmbience=LoadSound("Sound/Ambience/Generic.wav")
  wNorth#=100 : wSouth#=-450 
  wEast#=250 : wWest#=-250
  wTop#=200 : wGround#=12.0
  wStageX#=0 : wStageZ#=-150
  TextureTrees(128,1)
  ;texture wire fence
  EntityTexture FindChild(world,"Fence"),tFenceA
 EndIf
 ;********************* 3. BASE ************************
 ;3.1 BASE (entrance)
 If optStage=11
  world=LoadAnimMesh("World/Base/Base01.3ds")
  sAmbience=LoadSound("Sound/Ambience/Generic.wav")
  wNorth#=100 : wSouth#=-350 
  wEast#=250 : wWest#=-250
  wTop#=200 : wGround#=12.0
  wStageX#=7 : wStageZ#=0
  ;texture trees & windows
  TextureTrees(108,1)
  For count=1 To 2
   EntityAlpha FindChild(world,"Window0"+count),0.4
   EntityShininess FindChild(world,"Window0"+count),1
  Next
  EntityTexture FindChild(world,"Fence01"),tFenceA
  EntityTexture FindChild(world,"Fence02"),tFenceA
  EntityTexture FindChild(world,"Fence03"),tFenceA
 EndIf
 ;3.2 BASE (inside dorms)
 If optStage=12
  world=LoadAnimMesh("World/Base/Base02.3ds")
  sAmbience=LoadSound("Sound/Ambience/Generic.wav")
  wNorth#=100 : wSouth#=-165 
  wEast#=250 : wWest#=-250
  wTop#=100 : wGround#=14
  wStageX#=0 : wStageZ#=0
  ;texture trees & windows
  For count=1 To 3
   EntityAlpha FindChild(world,"Window0"+count),0.4
   EntityShininess FindChild(world,"Window0"+count),1
  Next
 EndIf
 ;3.3 BASE (network)
 If optStage=13
  world=LoadAnimMesh("World/Base/Base03.3ds")
  sAmbience=LoadSound("Sound/Ambience/Generic.wav")
  wNorth#=100 : wSouth#=-300 
  wEast#=250 : wWest#=-250
  wTop#=200 : wGround#=12.0
  wStageX#=7 : wStageZ#=50
  ;texture trees & windows
  TextureTrees(108,1)
  For count=1 To 6
   EntityAlpha FindChild(world,"Window0"+count),0.4
   EntityShininess FindChild(world,"Window0"+count),1
  Next
  EntityTexture FindChild(world,"Fence01"),tFenceA
  EntityTexture FindChild(world,"Fence02"),tFenceA
 EndIf
 ;3.4 BASE (inside offices)
 If optStage=14
  world=LoadAnimMesh("World/Base/Base04.3ds")
  sAmbience=LoadSound("Sound/Ambience/Generic.wav")
  wNorth#=80 : wSouth#=-165 
  wEast#=250 : wWest#=-250
  wTop#=100 : wGround#=14
  wStageX#=0 : wStageZ#=0
  ;texture trees & windows
  For count=1 To 3
   EntityAlpha FindChild(world,"Window0"+count),0.4
   EntityShininess FindChild(world,"Window0"+count),1
  Next
  ;hide tables if not standing
  If optStance=1
   HideEntity FindChild(world,"Table01") : HideEntity FindChild(world,"Table02")
  EndIf
 EndIf
 ;3.5 BASE (exit)
 If optStage=15
  world=LoadAnimMesh("World/Base/Base05.3ds")
  sAmbience=LoadSound("Sound/Ambience/Windy.wav")
  wNorth#=50 : wSouth#=-375 
  wEast#=250 : wWest#=-250
  wTop#=200 : wGround#=12.0
  wStageX#=7 : wStageZ#=-75
  ;texture trees & windows
  TextureTrees(88,1)
  For count=1 To 4
   EntityAlpha FindChild(world,"Window0"+count),0.4
   EntityShininess FindChild(world,"Window0"+count),1
  Next
  EntityTexture FindChild(world,"Fence01"),tFenceA
  EntityTexture FindChild(world,"Fence02"),tFenceA
  EntityTexture FindChild(world,"Fence03"),tFenceA
 EndIf
 ;********************* 4. MOUNTAINS ************************
 ;4.1 MOUNTAINS (plain hills)
 If optStage=16
  world=LoadAnimMesh("World/Mountains/Mountains01.3ds")
  sAmbience=LoadSound("Sound/Ambience/Windy.wav")
  wNorth#=100 : wSouth#=-350 
  wEast#=250 : wWest#=-250
  wTop#=200 : wGround#=12.0
  wStageX#=0 : wStageZ#=0
 EndIf
 ;4.2 MOUNTAINS (grassy hills)
 If optStage=17
  world=LoadAnimMesh("World/Mountains/Mountains02.3ds")
  sAmbience=LoadSound("Sound/Ambience/Windy.wav")
  wNorth#=100 : wSouth#=-350 
  wEast#=250 : wWest#=-250
  wTop#=200 : wGround#=12.0
  wStageX#=0 : wStageZ#=0
  TextureTrees(88,1)
 EndIf
 ;4.3 MOUNTAINS (snowy peak)
 If optStage=18
  world=LoadAnimMesh("World/Mountains/Mountains03.3ds")
  sAmbience=LoadSound("Sound/Ambience/Windy.wav")
  wNorth#=100 : wSouth#=-350 
  wEast#=250 : wWest#=-250
  wTop#=200 : wGround#=12.0
  wStageX#=0 : wStageZ#=0
  TextureTrees(64,2)
 EndIf
 ;4.4 MOUNTAINS (snowy return)
 If optStage=19
  world=LoadAnimMesh("World/Mountains/Mountains04.3ds")
  sAmbience=LoadSound("Sound/Ambience/Windy.wav")
  wNorth#=100 : wSouth#=-350 
  wEast#=250 : wWest#=-250
  wTop#=200 : wGround#=12.0
  wStageX#=0 : wStageZ#=0
  TextureTrees(52,2)
 EndIf
 ;4.5 MOUNTAINS (approaching beach)
 If optStage=20
  world=LoadAnimMesh("World/Mountains/Mountains05.3ds")
  sAmbience=LoadSound("Sound/Ambience/Shore.wav")
  wNorth#=100 : wSouth#=-350 
  wEast#=250 : wWest#=-250
  wTop#=200 : wGround#=12.0
  wStageX#=0 : wStageZ#=0
  ;texture trees & gate
  TextureTrees(52,1)
  EntityTexture FindChild(world,"Gate"),tFenceB
 EndIf
 ;********************* 5. COAST ************************
 ;5.1 COAST (approaching beach)
 If optStage=21
  world=LoadAnimMesh("World/Coast/Coast01.3ds")
  sAmbience=LoadSound("Sound/Ambience/Shore.wav")
  wNorth#=100 : wSouth#=-350 
  wEast#=250 : wWest#=-250
  wTop#=200 : wGround#=25
  wStageX#=0 : wStageZ#=-50
  ;texture trees & water
  TextureTrees(40,1)
  EntityTexture FindChild(world,"Water"),tWater
  EntityAlpha FindChild(world,"Water"),0.9
 EndIf
 ;5.2 COAST (beach side)
 If optStage=22
  world=LoadAnimMesh("World/Coast/Coast02.3ds")
  sAmbience=LoadSound("Sound/Ambience/Shore.wav")
  wNorth#=100 : wSouth#=-400 
  wEast#=250 : wWest#=-250
  wTop#=200 : wGround#=25
  wStageX#=0 : wStageZ#=-110
  ;texture water
  EntityTexture FindChild(world,"Water"),tWater
  EntityAlpha FindChild(world,"Water"),0.9
 EndIf
 ;5.3 COAST (cavern)
 If optStage=23
  world=LoadAnimMesh("World/Coast/Coast03.3ds")
  sAmbience=LoadSound("Sound/Ambience/River.wav")
  wNorth#=0 : wSouth#=-400 
  wEast#=200 : wWest#=-200
  wTop#=100 : wGround#=25
  wStageX#=0 : wStageZ#=-150
  ;texture water
  EntityTexture FindChild(world,"Water"),tWater
  EntityAlpha FindChild(world,"Water"),0.9
 EndIf
 ;5.4 COAST (docks)
 If optStage=24
  world=LoadAnimMesh("World/Coast/Coast04.3ds")
  sAmbience=LoadSound("Sound/Ambience/Docks.wav")
  wNorth#=0 : wSouth#=-450 
  wEast#=250 : wWest#=-250
  wTop#=200 : wGround#=49
  wStageX#=0 : wStageZ#=-175
  ;texture water & windows
  EntityTexture FindChild(world,"Fence01"),tFenceA
  EntityTexture FindChild(world,"Fence02"),tFenceA
  EntityTexture FindChild(world,"Water"),tWater
  EntityAlpha FindChild(world,"Water"),0.9
  For count=1 To 4
   EntityAlpha FindChild(world,"Window0"+count),0.4
   EntityShininess FindChild(world,"Window0"+count),1
  Next
 EndIf
 ;5.5 COAST (choppers!)
 If optStage=25
  world=LoadAnimMesh("World/Coast/Coast05.3ds")
  sAmbience=LoadSound("Sound/Ambience/Docks.wav")
  wNorth#=0 : wSouth#=-450 
  wEast#=250 : wWest#=-250
  wTop#=200 : wGround#=49
  wStageX#=0 : wStageZ#=-49
  ;texture water & windows
  EntityTexture FindChild(world,"Water"),tWater
  EntityAlpha FindChild(world,"Water"),0.9
  ;hide crates if not standing
  If optStance<2
   HideEntity FindChild(world,"Crate19") : HideEntity FindChild(world,"Crate20")
   HideEntity FindChild(world,"Crate21") : HideEntity FindChild(world,"Crate22") 
  EndIf
 EndIf
 ;********************* EXTRAS ************************
 ;THE MDICKIE SHOW
 If optStage=26
  world=LoadAnimMesh("World/Show/Show.3ds")
  sAmbience=LoadSound("Sound/Ambience/Crowd.wav")
  ScaleEntity world,1.2,1.2,1.2
  wNorth#=210 : wSouth#=-120
  wEast#=115 : wWest#=-115
  wTop#=130 : wGround#=35
  wStageX#=0 : wStageZ#=140
  ;texture crowd
  EntityAlpha FindChild(world,"Curtain"),0.8
  EntityTexture FindChild(world,"Crowd"),tCrowd
 EndIf
 ;WRESTLING MPIRE
 If optStage=27
  world=LoadAnimMesh("World/Arena/Arena.3ds")
  sAmbience=LoadSound("Sound/Ambience/Crowd.wav")
  RotateEntity world,0,270,0
  ScaleEntity world,1.7,1.3,1.7
  wNorth#=100 : wSouth#=-300
  wEast#=124 : wWest#=-74
  wTop#=150 : wGround#=35
  wStageX#=15 : wStageZ#=-5
  ;texture crowd
  EntityAlpha FindChild(world,"Curtain"),0.8
  EntityColor FindChild(world,"Ropes01"),160,0,0
  EntityColor FindChild(world,"Ropes03"),0,0,180
  EntityTexture FindChild(world,"Crowd"),tCrowd
 EndIf
 ;POPSCENE
 If optStage=28
  world=LoadAnimMesh("World/Stadium/Stadium.3ds")
  sAmbience=LoadSound("Sound/Ambience/Crowd.wav")
  RotateEntity world,0,180,0
  ScaleEntity world,1.2,1.2,1.2
  wNorth#=60 : wSouth#=-300
  wEast#=250 : wWest#=-250
  wTop#=150 : wGround#=52
  wStageX#=15 : wStageZ#=-30
  ;texture crowd
  EntityAlpha FindChild(world,"Curtain"),0.8
  EntityTexture FindChild(world,"Crowd"),tCrowd
 EndIf
End Function

;TEXTURE TREES
Function TextureTrees(range,tree)
 For count=1 To range
  EntityTexture FindChild(world,"Tree"+Dig$(count,10)),tTree(tree)
  EntityAlpha FindChild(world,"Tree"+Dig$(count,10)),0.8
 Next
End Function

;//////////////////////// LOAD ATMOSPHERE ///////////////////////////
Function LoadAtmos()
 ;CAMERA
 cam=CreateCamera()
 camPivot=CreatePivot()
 dummy=CreatePivot()
 CameraViewport cam,0,0,GraphicsWidth(),GraphicsHeight() 
 CameraRange cam,1,1500
 camX#=wStageX#-5 : camY#=wGround#+82 : camZ#=wStageZ#-145
 If screen=0 Then camX#=wStageX# : camY#=wGround#+50 : camZ#=wStageZ#-145
 PositionEntity cam,camX#,camY#,camZ#
 PositionEntity camPivot,wStageX#,wGround#+30,wStageZ#
 PointEntity cam,camPivot
 camType=3 
 ;ATMOSPHERE
 If optAtmos>0
  CameraFogMode cam,1
  If optStage=<5 Then CameraFogRange cam,200,800 Else CameraFogRange cam,200,900 
  If optAtmos=1 Then CameraFogColor cam,180,170,170 ;dawn
  If optAtmos=2 Then CameraFogColor cam,200,200,240 ;daylight
  If optAtmos=3 Then CameraFogColor cam,160,130,100 ;dusk
  If optAtmos=4 Then CameraFogColor cam,100,90,120 ;twilight 
  If optAtmos=5 Then CameraFogColor cam,40,40,70 ;dark
  If optAtmos=6 Then CameraFogColor cam,240,240,220 ;bright
  If optAtmos=7 Then CameraFogColor cam,190,170,80 ;yellow 
  If optAtmos=8 Then CameraFogColor cam,200,120,10 ;orange
  If optAtmos=9 Then CameraFogColor cam,100,20,0 ;red
  If optAtmos=10 Then CameraFogColor cam,130,80,140 ;purple
  If optAtmos=11 Then CameraFogColor cam,90,120,20 ;green
  If optAtmos=12 Then CameraFogColor cam,Rnd(0,255),Rnd(0,255),Rnd(0,255) ;random
 EndIf
 ;sky variations
 If optAtmos=4 And optStage=<25 Then EntityColor FindChild(world,"Sky"),150,150,150
 If optAtmos=5 And optStage=<25 Then EntityColor FindChild(world,"Sky"),100,100,100
 ;LIGHTING
 ;ambient light
 AmbientLight 200,200,200
 If optAtmos=4 Then AmbientLight 140,140,140
 If optAtmos=5 Or optStage=23 Then AmbientLight 100,100,100
 ;entity
 If optAtmos=4 Or optStage=23 Then light=CreateLight(1) Else light=CreateLight(3) 
 lightPivot=CreatePivot()
 LightColor light,250,220,160
 If optAtmos=4 Then LightColor light,50,40,60
 If optAtmos=5 Then LightColor light,150,130,100
 ;location
 PositionEntity light,wStageX#,wGround#+100,wStageZ#-200 
 If optAtmos=5 Then PositionEntity light,wStageX#,wGround#+150,wStageZ#-25
 lightX#=wStageX# : lightZ#=wStageZ#
 lightTX#=lightX# : lightTZ#=lightZ#
End Function

;/////////////////////// LOAD PLAYERS ///////////////////////////////////
Function LoadPlayers() 
 For cyc=1 To no_plays
  ;establish roles
  If cyc=<2
   pType(cyc)=0 : pOut(cyc)=1 
   pHealth(cyc)=20
  Else 
   pType(cyc)=enemyType(cyc) : pOut(cyc)=0
   pHealth(cyc)=eHealth(pType(cyc))
  EndIf
  ;sequences (player)
  If pType(cyc)=0
   p(cyc)=LoadAnimMesh("Characters/Player"+cyc+"/Player.3ds")
   pSeq(cyc,100)=LoadAnimSeq(p(cyc),"Characters/Sequences/Gunners.3ds")
   pSeq(cyc,1)=ExtractAnimSeq(p(cyc),0,30,pSeq(cyc,100)) ;standing loop
   If optStance=0 
    pSeq(cyc,2)=ExtractAnimSeq(p(cyc),585,630,pSeq(cyc,100)) ;lie down
    pSeq(cyc,3)=ExtractAnimSeq(p(cyc),635,665,pSeq(cyc,100)) ;lying rest
    pSeq(cyc,4)=ExtractAnimSeq(p(cyc),835,865,pSeq(cyc,100)) ;lying fire
    pSeq(cyc,5)=ExtractAnimSeq(p(cyc),875,920,pSeq(cyc,100)) ;lying hurt
    pSeq(cyc,6)=ExtractAnimSeq(p(cyc),195,270,pSeq(cyc,100)) ;lying death
    pSeq(cyc,7)=ExtractAnimSeq(p(cyc),635,665,pSeq(cyc,100)) ;lying tired
    pSeq(cyc,8)=ExtractAnimSeq(p(cyc),1050,1080,pSeq(cyc,100)) ;rope fiddle
    pSeq(cyc,9)=ExtractAnimSeq(p(cyc),1210,1240,pSeq(cyc,100)) ;celebration
   EndIf
   If optStance=1 
    pSeq(cyc,2)=ExtractAnimSeq(p(cyc),40,60,pSeq(cyc,100)) ;kneel down
    pSeq(cyc,3)=ExtractAnimSeq(p(cyc),1370,1400,pSeq(cyc,100)) ;kneeling rest
    pSeq(cyc,4)=ExtractAnimSeq(p(cyc),110,130,pSeq(cyc,100)) ;kneeling fire
    pSeq(cyc,5)=ExtractAnimSeq(p(cyc),140,185,pSeq(cyc,100)) ;kneeling hurt
    pSeq(cyc,6)=ExtractAnimSeq(p(cyc),195,270,pSeq(cyc,100)) ;kneeling death
    pSeq(cyc,7)=ExtractAnimSeq(p(cyc),795,825,pSeq(cyc,100)) ;kneeling tired
    pSeq(cyc,8)=ExtractAnimSeq(p(cyc),1010,1040,pSeq(cyc,100)) ;rope fiddle
    pSeq(cyc,9)=ExtractAnimSeq(p(cyc),1170,1200,pSeq(cyc,100)) ;celebration
   EndIf
   If optStance=2
    pSeq(cyc,2)=ExtractAnimSeq(p(cyc),0,30,pSeq(cyc,100)) ;void
    pSeq(cyc,3)=ExtractAnimSeq(p(cyc),0,30,pSeq(cyc,100)) ;standing rest
    pSeq(cyc,4)=ExtractAnimSeq(p(cyc),930,960,pSeq(cyc,100)) ;standing fire
    pSeq(cyc,5)=ExtractAnimSeq(p(cyc),375,440,pSeq(cyc,100)) ;standing hurt
    pSeq(cyc,6)=ExtractAnimSeq(p(cyc),450,545,pSeq(cyc,100)) ;standing death
    pSeq(cyc,7)=ExtractAnimSeq(p(cyc),970,1000,pSeq(cyc,100)) ;standing tired
    pSeq(cyc,8)=ExtractAnimSeq(p(cyc),1090,1120,pSeq(cyc,100)) ;rope fiddle
    pSeq(cyc,9)=ExtractAnimSeq(p(cyc),1130,1160,pSeq(cyc,100)) ;celebration
   EndIf
   ;*starting gesture
   randy=Rnd(0,4)
   If randy=0 Then pSeq(cyc,10)=ExtractAnimSeq(p(cyc),1130,1160,pSeq(cyc,100)) ;celebrate
   If randy=1 Then pSeq(cyc,10)=ExtractAnimSeq(p(cyc),745,785,pSeq(cyc,100)) ;look around
   If randy=2 Then pSeq(cyc,10)=ExtractAnimSeq(p(cyc),1250,1280,pSeq(cyc,100)) ;wave
   If randy=3 Then pSeq(cyc,10)=ExtractAnimSeq(p(cyc),1290,1320,pSeq(cyc,100)) ;check gun
   If randy=4 Then pSeq(cyc,10)=ExtractAnimSeq(p(cyc),1330,1360,pSeq(cyc,100)) ;scratch balls
  EndIf
  ;sequences (troopers)
  If pType(cyc)=>1 And pType(cyc)=<4
   p(cyc)=LoadAnimMesh("Characters/"+eName$(pType(cyc))+"/"+eName$(pType(cyc))+".3ds") 
   pSeq(cyc,100)=LoadAnimSeq(p(cyc),"Characters/Sequences/Gunners.3ds")
   pSeq(cyc,51)=ExtractAnimSeq(p(cyc),0,30,pSeq(cyc,100)) ;standing loop
   pSeq(cyc,52)=ExtractAnimSeq(p(cyc),305,365,pSeq(cyc,100)) ;running loop
   pSeq(cyc,53)=ExtractAnimSeq(p(cyc),375,440,pSeq(cyc,100)) ;hurt
   pSeq(cyc,54)=ExtractAnimSeq(p(cyc),450,545,pSeq(cyc,100)) ;death
   pSeq(cyc,55)=ExtractAnimSeq(p(cyc),555,575,pSeq(cyc,100)) ;attack loop
   pSeq(cyc,56)=ExtractAnimSeq(p(cyc),585,630,pSeq(cyc,100)) ;get down
   pSeq(cyc,57)=ExtractAnimSeq(p(cyc),635,665,pSeq(cyc,100)) ;stay down
   pSeq(cyc,58)=ExtractAnimSeq(p(cyc),675,735,pSeq(cyc,100)) ;crawl
   pSeq(cyc,59)=ExtractAnimSeq(p(cyc),745,785,pSeq(cyc,100)) ;gesture
  EndIf
  ;sequences (hand-to-hand)
  If pType(cyc)=>5 And pType(cyc)=<8
   p(cyc)=LoadAnimMesh("Characters/"+eName$(pType(cyc))+"/"+eName$(pType(cyc))+".3ds") 
   pSeq(cyc,100)=LoadAnimSeq(p(cyc),"Characters/Sequences/Gunners.3ds")
   pSeq(cyc,101)=LoadAnimSeq(p(cyc),"Characters/Sequences/Hand2Hand.3ds")
   pSeq(cyc,51)=ExtractAnimSeq(p(cyc),0,30,pSeq(cyc,101)) ;standing loop
   pSeq(cyc,52)=ExtractAnimSeq(p(cyc),40,100,pSeq(cyc,101)) ;running loop
   pSeq(cyc,53)=ExtractAnimSeq(p(cyc),275,340,pSeq(cyc,101)) ;hurt
   pSeq(cyc,54)=ExtractAnimSeq(p(cyc),450,545,pSeq(cyc,100)) ;death
   If pType(cyc)=5 Then pSeq(cyc,55)=ExtractAnimSeq(p(cyc),350,370,pSeq(cyc,101)) ;gun loop
   If pType(cyc)=>6 Then pSeq(cyc,55)=ExtractAnimSeq(p(cyc),420,470,pSeq(cyc,101)) ;attack loop
   pSeq(cyc,56)=ExtractAnimSeq(p(cyc),110,155,pSeq(cyc,101)) ;get down
   pSeq(cyc,57)=ExtractAnimSeq(p(cyc),165,195,pSeq(cyc,101)) ;stay down
   pSeq(cyc,58)=ExtractAnimSeq(p(cyc),205,265,pSeq(cyc,101)) ;crawl
   pSeq(cyc,59)=ExtractAnimSeq(p(cyc),380,410,pSeq(cyc,101)) ;gesture
  EndIf
  ;sequences (hostage)
  If pType(cyc)=>9
   p(cyc)=LoadAnimMesh("Characters/"+eName$(pType(cyc))+"/"+eName$(pType(cyc))+".3ds") 
   pSeq(cyc,100)=LoadAnimSeq(p(cyc),"Characters/Sequences/Gunners.3ds")
   pSeq(cyc,101)=LoadAnimSeq(p(cyc),"Characters/Sequences/Hand2Hand.3ds")
   pSeq(cyc,51)=ExtractAnimSeq(p(cyc),480,510,pSeq(cyc,101)) ;standing loop
   pSeq(cyc,52)=ExtractAnimSeq(p(cyc),520,580,pSeq(cyc,101)) ;running loop
   pSeq(cyc,53)=ExtractAnimSeq(p(cyc),590,655,pSeq(cyc,101)) ;hurt
   pSeq(cyc,54)=ExtractAnimSeq(p(cyc),450,545,pSeq(cyc,100)) ;death
   pSeq(cyc,55)=ExtractAnimSeq(p(cyc),420,470,pSeq(cyc,101)) ;attack loop
   pSeq(cyc,56)=ExtractAnimSeq(p(cyc),665,710,pSeq(cyc,101)) ;get down
   pSeq(cyc,57)=ExtractAnimSeq(p(cyc),720,750,pSeq(cyc,101)) ;stay down
   pSeq(cyc,58)=ExtractAnimSeq(p(cyc),760,820,pSeq(cyc,101)) ;crawl
   pSeq(cyc,59)=ExtractAnimSeq(p(cyc),830,860,pSeq(cyc,101)) ;gesture
   pSeq(cyc,60)=ExtractAnimSeq(p(cyc),870,900,pSeq(cyc,101)) ;saved!
   pSeq(cyc,61)=ExtractAnimSeq(p(cyc),0,30,pSeq(cyc,101)) ;rescued stance
  EndIf
  ;scale
  ScaleEntity p(cyc),0.4,0.4,0.4
  ;location
  If cyc=1 
   pY#(cyc)=wGround# : pA#(cyc)=270
   If optStance=0 Then pX#(cyc)=wStageX#-140 : pZ#(cyc)=wStageZ#+2.5
   If optStance=1 Then pX#(cyc)=wStageX#-135 : pZ#(cyc)=wStageZ#+2
   If optStance=2 Then pX#(cyc)=wStageX#-135 : pZ#(cyc)=wStageZ#+2.75
  EndIf
  If cyc=2 
   pY#(cyc)=wGround# : pA#(cyc)=90
   If optStance=0 Then pX#(cyc)=wStageX#+140 : pZ#(cyc)=wStageZ#-2.5
   If optStance=1 Then pX#(cyc)=wStageX#+135 : pZ#(cyc)=wStageZ#-2
   If optStance=2 Then pX#(cyc)=wStageX#+135 : pZ#(cyc)=wStageZ#-2.75
  EndIf
  If cyc=>3 
   pX#(cyc)=Rnd(wStageX#-20,wStageX#+20)
   pY#(cyc)=wGround# : pZ#(cyc)=wSouth# : pA#(cyc)=0
   If optStage=26 Or optStage=28 Then pX#(cyc)=wStageX# : pZ#(cyc)=wNorth# : pA#(cyc)=180
  EndIf
  If pX#(cyc)<wWest# Then pX#(cyc)=wWest#
  If pX#(cyc)>wEast# Then pX#(cyc)=wEast#
  PositionEntity p(cyc),pX#(cyc),pY#(cyc),pZ#(cyc)
  RotateEntity p(cyc),0,pA#(cyc),0
  If pType(cyc)=0 Then Animate p(cyc),1,0.3,pSeq(cyc,1),0
  If pType(cyc)>0 Then Animate p(cyc),1,0.3,pSeq(cyc,51),0
  ;values
  pAnim(cyc)=-1 : pAnimTim(cyc)=0
  pNowhere(cyc)=99
  ;shadow
  pShadow(cyc)=LoadSprite("World/Sprites/Shadow.bmp",12)
  ScaleSprite pShadow(cyc),10,10
  RotateEntity pShadow(cyc),90,0,0
  SpriteViewMode pShadow(cyc),2
  EntityAlpha pShadow(cyc),0.2
  PositionEntity pShadow(cyc),pX#(cyc),pY#(cyc)+0.4,pZ#(cyc)
  ;health tag
  pTag(cyc)=0
  If pType(cyc)=0 And optHealth=1 And screen>0
   pTag(cyc)=CreateSprite()
   ScaleSprite pTag(cyc),8,1
   SpriteViewMode pTag(cyc),1
   ;EntityAlpha pTag(cyc),0.8
   EntityFX pTag(cyc),1 
   EntityTexture pTag(cyc),tHealthBar,0,1
   EntityTexture pTag(cyc),tHealth(cyc),0,2
   ScaleTexture tHealth(cyc),2,1 
   If cyc=2 Then RotateTexture tHealth(cyc),180
  EndIf
  ;hostage tag
  If pType(cyc)=>9 And optTags=1
   pTag(cyc)=CreateSprite()
   ScaleSprite pTag(cyc),17,5
   SpriteViewMode pTag(cyc),1
   ;EntityAlpha pTag(cyc),0.8
   EntityFX pTag(cyc),1 
  EndIf
  ;expression
  ;EntityTexture FindChild(p(cyc),"Head"),tEyes(0),0,2
  ;hide by default
  If pOut(cyc)=0 Then HideEntity p(cyc) : HideEntity pShadow(cyc)
  If pTag(cyc)>0 Then HideEntity pTag(cyc) 
 Next
End Function

;//////////////////////// LOAD EXTRAS /////////////////////////////
Function LoadExtras()
 ;---------- PARTICLE EFFECTS ------------
 ;AMMO
 bulletCount=0
 For cyc=1 To no_bullets
  bullet(cyc)=LoadMesh("World/Props/Bullet.3ds")
  ScaleEntity bullet(cyc),0.7,0.7,0.9
  If optBullets=3 Then ScaleEntity bullet(cyc),1,1,1.2 
  HideEntity bullet(cyc)
  bulletState(cyc)=0
  ;lazer mode!
  If optBullets=1
   EntityTexture bullet(cyc),tMouth(0)
   ScaleEntity bullet(cyc),0.5,0.5,2.5
   EntityColor bullet(cyc),250,0,0
   EntityAlpha bullet(cyc),0.4
   EntityFX bullet(cyc),1
  EndIf
 Next
 ;EXPLOSIONS
 exCount=0
 For cyc=1 To no_explodes
  ex(cyc)=LoadAnimMesh("World/Props/Explosion.3ds") 
  EntityFX FindChild(ex(cyc),"Burst"),1 
  HideEntity ex(cyc)
  exState(cyc)=0
 Next
 ;-------- ROPES & LINES -------------
 ;BOMB ON A ROPE
 If optRope>0
  ;rope
  rope=LoadAnimMesh("World/Props/Rope.3ds")
  ExtractAnimSeq(rope,0,10,0) ;1. still
  ExtractAnimSeq(rope,20,100,0) ;2. moving
  ScaleEntity rope,1.6,0.7,0.7
  ropeX#=wStageX# : ropeY#=wGround#+1 : ropeZ#=wStageZ#
  PositionEntity rope,ropeX#,ropeY#,ropeZ#
  ropeState=1 : ropeOldState=-1
  Animate rope,1,3,2
  ;bomb
  ropeBomb=LoadMesh("World/Props/Bomb.3ds")
  ScaleEntity ropeBomb,0.6,0.6,0.6
  PositionEntity ropeBomb,ropeX#,ropeY#,ropeZ#
  RotateEntity ropeBomb,0,40,0
  ;electric cable
  If optRope=2  
   For count=1 To 6
    EntityTexture FindChild(rope,"Rope0"+count),tCableA
   Next
   ScaleTexture tCableA,5,2
   HideEntity ropeBomb
  EndIf
 EndIf
 ;LEARNING LINE
 If optLine>0
  wLine=CreateSprite()
  ScaleSprite wLine,125,3
  RotateEntity wLine,90,0,0
  SpriteViewMode wLine,2
  EntityAlpha wLine,0.1
  EntityColor wLine,200,0,0
  EntityTexture wLine,tLine
  PositionEntity wLine,wStageX#,wGround#+0.4,wStageZ#
 EndIf
End Function

;/////////////// CAMERA OPERATIONS /////////////////////////
Function Camera()
 ;---------- CAMERA SELECTION -------------
 If KeyDown(200) Or KeyDown(203) Or KeyDown(205) Or KeyDown(208) Or KeyDown(30) Or KeyDown(44)
  camType=0 : camTim=50
 EndIf
 For count=1 To 10
  If KeyDown(count+1) And keytim=0 
   If camType=count 
    ZoomCamera() : camTim=200 : PlaySound sCamera : keytim=10
   Else
    camType=count : camTim=200 : PlaySound sCamera : keytim=10
   EndIf
  EndIf
 Next
 ;----------- CAMERA TYPES -------------
 ;manual control
 If camType=0
  If KeyDown(200) Then camZ#=camZ#+1
  If KeyDown(208) Then camZ#=camZ#-1
  If KeyDown(203) Then camX#=camX#-1
  If KeyDown(205) Then camX#=camX#+1
  If KeyDown(30) Then camY#=camY#+1
  If KeyDown(44) Then camY#=camY#-1
  camTX#=camX# : camTY#=camY# : camTZ#=camZ#
 EndIf
 ;lowered
 If camType=1
  camTX#=wStageX#-7 : camTY#=wGround#+17 : camTZ#=wStageZ#-160 
 EndIf
 ;level
 If camType=2
  camTX#=wStageX#-7 : camTY#=wGround#+47 : camTZ#=wStageZ#-160 
 EndIf
 ;raised
 If camType=3
  camTX#=wStageX#-5 : camTY#=wGround#+82 : camTZ#=wStageZ#-145 
 EndIf
 ;bird's eye
 If camType=4
  camTX#=wStageX#-1 : camTY#=wGround#+177 : camTZ#=wStageZ#-60 
 EndIf
 ;high angle
 If camType=5
  camTX#=wStageX#-90 : camTY#=wGround#+97 : camTZ#=wStageZ#-160 
 EndIf
 ;low angle
 If camType=6
  camTX#=wStageX#-180 : camTY#=wGround#+47 : camTZ#=wStageZ#-60 
 EndIf
 ;over-the-shoulder
 If camType=7
  camTX#=wStageX#-195 : camTY#=wGround#+47 : camTZ#=wStageZ#
 EndIf
 ;first-person
 If camType=8
  camTX#=wStageX#-133 : camTY#=wGround#+21 : camTZ#=wStageZ#
  If optStance=0 Then camTX#=wStageX#-126 : camTY#=wGround#+10 : camTZ#=wStageZ#
  If optStance=2 Then camTX#=wStageX#-132 : camTY#=wGround#+34 : camTZ#=wStageZ#+1
  If optStance>0 And pHealth(1)=<5 Then camTX#=camTX#+5
 EndIf
 ;worm's eye
 If camType=9
  camTX#=wStageX#-155 : camTY#=wGround#+12 : camTZ#=wStageZ#+17
 EndIf
 ;distant
 If camType=10
  camTX#=wStageX#-35 : camTY#=wTop# : camTZ#=wSouth#
 EndIf
 ;----------- OPERATION ----------------
 ;tracking 
 camSpeed#=1.0
 ;If gotim<10 Then camSpeed#=0
 If camX#<camTX# Then camX#=camX#+camSpeed#
 If camX#>camTX# Then camX#=camX#-camSpeed#
 If camY#<camTY# Then camY#=camY#+camSpeed#
 If camY#>camTY# Then camY#=camY#-camSpeed#
 If camZ#<camTZ# Then camZ#=camZ#+camSpeed#
 If camZ#>camTZ# Then camZ#=camZ#-camSpeed#
 ;world limits
 If screen<>7
  If camX#>wEast# Then camX#=wEast#
  If camX#<wWest# Then camX#=wWest#
  If camY#>wTop# Then camY#=wTop#
  If camY#<wGround#+10 Then camY#=wGround#+10
  If camZ#>wNorth# Then camZ#=wNorth#
  If camZ#<wSouth# Then camZ#=wSouth#
 EndIf
 ;position and aim
 PositionEntity cam,camX#,camY#,camZ# 
 PositionEntity camPivot,wStageX#,wGround#+30,wStageZ#
 If KeyDown(12) Then PositionEntity camPivot,pX#(1),pY#(1)+25,pZ#(1)
 If KeyDown(13) Then PositionEntity camPivot,pX#(2),pY#(2)+25,pZ#(2)
 ;If KeyDown(14) ;KeyDown(56) Or KeyDown(184) 
  ;PositionEntity cam,wStageX#,wGround#+10,wStageZ#+100 
  ;PositionEntity camPivot,wStageX#,wGround#+10,wSouth#
 ;EndIf
 PointEntity cam,camPivot
End Function

;ZOOM CAMERA TO TARGET
Function ZoomCamera()
 camX#=camTX#
 camY#=camTY# 
 camZ#=camTZ#
End Function