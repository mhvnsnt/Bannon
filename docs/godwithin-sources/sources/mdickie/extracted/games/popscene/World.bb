;//////////////////////////////////////////////////////////////////////////////
;---------------------------- POPSCENE: LOCATIONS -----------------------------
;//////////////////////////////////////////////////////////////////////////////

;GET ATTENDANCE
Function GetAttendance(popper)
 ;calculate multiplying pop
 multiplier=popper-30
 If multiplier<3 Then multiplier=3
 value=multiplier*multiplier*multiplier
 ;divide multiplied value
 divider=(10-(popper/10))*2
 If divider>10 Then divider=10
 value=value/divider
 value=Rnd(value-(value/5),value+(value/5))
 ;indy detriment
 If label=5 Then value=value/2
 ;special event
 If game=1 And gamSchedule(slot,GetDate())=>2 Then value=value*2
 If game=1 And gamSchedule(slot,GetDate())=4 Then value=100000
 ;check & return
 If value<0 Or stage=<1 Then value=0
 Return value
End Function

;/////////////////// SET UP LOCATIONS //////////////////////////
Function LoadLocation()
 ;attain attendance
 If game=1 And screenAgenda=0 Then gamAttendance(slot)=GetAttendance(gamPop)
 ;OFFICE
 If stage=0
  ;model
  world=LoadAnimMesh("World/Office/Office.3ds")
  RotateEntity world,0,180,0
  EntityTexture FindChild(world,"Picture02"),tVideo(7),0,2
  HideEntity FindChild(world,"Chair01")
  ;values
  wNorth#=176 : wSouth#=-56
  wEast#=142 : wWest#=-78
  wTop#=70 : wBottom#=3
  wStageX#=25 : wStageY#=2 : wStageZ#=102 
  wVideo=0 : wOutdoors=0
  ;crowd issues
  no_crowders=0 : wCrowd=0
  If gamAttendance(slot)>0 Then gamAttendance(slot)=0
 EndIf
 ;RECORDING STUDIO
 If stage=1
  ;model
  world=LoadAnimMesh("World/Studio/Studio.3ds")
  RotateEntity world,0,0,0
  If screenAgenda<>2 Then EntityTexture FindChild(world,"Picture01"),tVideo(5),0,2
  If screenAgenda=2 Then EntityTexture FindChild(world,"Picture01"),tVideo(7),0,2
  EntityAlpha FindChild(world,"Screen"),0.2
  EntityColor FindChild(world,"Locker02"),155,155,155
  EntityColor FindChild(world,"Locker04"),155,155,155
  ;values
  wNorth#=71 : wSouth#=-156
  wEast#=83 : wWest#=-75
  wTop#=84 : wBottom#=25
  wStageX#=0 : wStageY#=2 : wStageZ#=-30 
  wVideo=0 : wOutdoors=0
  ;crowd issues
  no_crowders=0 : wCrowd=0
  If gamAttendance(slot)>0 Then gamAttendance(slot)=0
 EndIf
 ;CITY CENTRE
 If stage=2
  ;model
  world=LoadAnimMesh("World/City/City.3ds")
  RotateEntity world,0,0,0
  EntityTexture FindChild(world,"Wire"),tWire
  ;values
  wNorth#=500 : wSouth#=-330
  wEast#=0 : wWest#=-500
  wTop#=120 : wBottom#=10
  wStageX#=-220 : wStageY#=4 : wStageZ#=-10 
  wVideo=1 : wOutdoors=1 
  ;crowd issues
  no_crowders=15 : wCrowd=0
  If gamAttendance(slot)>10 Then wCrowd=1 
  If gamAttendance(slot)>500 Then wCrowd=2 
  If gamAttendance(slot)>1000 Then gamAttendance(slot)=1000
 EndIf
 ;STORE
 If stage=3
  ;model
  world=LoadAnimMesh("World/Store/Store.3ds")
  RotateEntity world,0,0,0
  ;values
  wNorth#=183 : wSouth#=-280
  wEast#=145 : wWest#=-152
  wTop#=80 : wBottom#=10
  wStageX#=0 : wStageY#=2 : wStageZ#=-65 
  wVideo=1 : wOutdoors=0
  ;crowd issues
  no_crowders=10 : wCrowd=0
  If gamAttendance(slot)>10 Then wCrowd=1 
  If gamAttendance(slot)>500 Then wCrowd=2 
  If gamAttendance(slot)>1000 Then gamAttendance(slot)=1000
 EndIf
 ;BAR
 If stage=4
  ;model
  world=LoadAnimMesh("World/Bar/Bar.3ds")
  RotateEntity world,0,0,0
  For count=1 To 12
   EntityAlpha FindChild(world,"Bottle"+Dig$(count,10)),0.7
  Next
  ;values
  wNorth#=240 : wSouth#=-295
  wEast#=90 : wWest#=-395
  wTop#=110 : wBottom#=4
  wStageX#=0 : wStageY#=2 : wStageZ#=30
  wVideo=1 : wOutdoors=0
  ;crowd issues
  no_crowders=20 : wCrowd=0
  If gamAttendance(slot)>10 Then wCrowd=1 
  If gamAttendance(slot)>750 Then wCrowd=2 
  If gamAttendance(slot)>2000 Then gamAttendance(slot)=2000
 EndIf
 ;NIGHTCLUB
 If stage=5
  ;model
  world=LoadAnimMesh("World/Bar/Nightclub.3ds")
  RotateEntity world,0,180,0
  For count=1 To 12
   EntityAlpha FindChild(world,"Bottle"+Dig$(count,10)),0.7
  Next
  ;values
  wNorth#=287 : wSouth#=-273
  wEast#=398 : wWest#=-117
  wTop#=110 : wBottom#=23
  wStageX#=255 : wStageY#=19.5 : wStageZ#=180
  wVideo=1 : wOutdoors=0
  ;crowd issues
  no_crowders=20 : wCrowd=0
  If gamAttendance(slot)>10 Then wCrowd=1 
  If gamAttendance(slot)>750 Then wCrowd=2 
  If gamAttendance(slot)>2000 Then gamAttendance(slot)=2000
 EndIf
 ;MDICKIE SHOW
 If stage=6
  ;model
  world=LoadAnimMesh("World/Show/Show.3ds")
  RotateEntity world,0,0,0
  EntityAlpha FindChild(world,"Curtain"),0.8
  ;values
  wNorth#=180 : wSouth#=-85
  wEast#=115 : wWest#=-115
  wTop#=120 : wBottom#=31
  wStageX#=0 : wStageY#=30 : wStageZ#=90 
  wVideo=1 : wOutdoors=0
  ;crowd issues
  no_crowders=3 : wCrowd=0
  If gamAttendance(slot)>10 Then wCrowd=1 
  If gamAttendance(slot)>1000 Then wCrowd=2 
  If gamAttendance(slot)>2500 Then wCrowd=3 
  If gamAttendance(slot)>5000 Then gamAttendance(slot)=5000
  If wCrowd=<1 Then EntityTexture FindChild(world,"Crowd"),tCrowdEmpty
  If wCrowd=2 Then EntityTexture FindChild(world,"Crowd"),tCrowdHalf
  If wCrowd=>3 Then EntityTexture FindChild(world,"Crowd"),tCrowdFull
 EndIf
 ;HALL
 If stage=7
  ;model
  world=LoadAnimMesh("World/Hall/Hall.3ds")
  RotateEntity world,0,0,0
  ;values
  wNorth#=217 : wSouth#=-330
  wEast#=145 : wWest#=-145
  wTop#=85 : wBottom#=32
  wStageX#=-5 : wStageY#=31.5 : wStageZ#=95 
  wVideo=1 : wOutdoors=0
  ;crowd issues
  no_crowders=20 : wCrowd=0
  If gamAttendance(slot)>10 Then wCrowd=1 
  If gamAttendance(slot)>1000 Then wCrowd=2 
  If gamAttendance(slot)>5000 Then wCrowd=3 
  If gamAttendance(slot)>10000 Then gamAttendance(slot)=10000 
 EndIf
 ;WRESTLING ARENA
 If stage=8
  ;model
  world=LoadAnimMesh("World/Arena/Arena.3ds")
  RotateEntity world,0,270,0
  EntityAlpha FindChild(world,"Curtain"),0.8
  EntityColor FindChild(world,"Ropes01"),160,0,0
  EntityColor FindChild(world,"Ropes03"),0,0,180
  ;values
  wNorth#=450 : wSouth#=-377
  wEast#=374 : wWest#=-332
  wTop#=160 : wBottom#=28
  wStageX#=15 : wStageY#=26 : wStageZ#=-25
  wVideo=1 : wOutdoors=0
  ;crowd issues
  no_crowders=21 : wCrowd=0
  If gamAttendance(slot)>10 Then wCrowd=1 
  If gamAttendance(slot)>1000 Then wCrowd=2 
  If gamAttendance(slot)>5000 Then wCrowd=3 
  If gamAttendance(slot)>10000 Then wCrowd=4 
  If gamAttendance(slot)>20000 Then gamAttendance(slot)=20000 
  If wCrowd=<2 Then EntityTexture FindChild(world,"Crowd"),tCrowdEmpty
  If wCrowd=3 Then EntityTexture FindChild(world,"Crowd"),tCrowdHalf
  If wCrowd=4 Then EntityTexture FindChild(world,"Crowd"),tCrowdFull 
 EndIf
 ;STADIUM
 If stage=9
  ;model
  world=LoadAnimMesh("World/Stadium/Stadium.3ds")
  RotateEntity world,0,180,0
  EntityAlpha FindChild(world,"Curtain"),0.8
  ;values
  wNorth#=20 : wSouth#=-500
  wEast#=300 : wWest#=-280
  wTop#=120 : wBottom#=60
  wStageX#=15 : wStageY#=43 : wStageZ#=-70 
  wVideo=1 : wOutdoors=0
  ;crowd issues
  no_crowders=20 : wCrowd=0
  If gamAttendance(slot)>10 Then wCrowd=1 
  If gamAttendance(slot)>5000 Then wCrowd=2 
  If gamAttendance(slot)>10000 Then wCrowd=3 
  If gamAttendance(slot)>20000 Then wCrowd=4 
  If gamAttendance(slot)>30000 Then gamAttendance(slot)=30000 
 EndIf
 ;FESTIVAL
 If stage=10
  ;model
  world=LoadAnimMesh("World/Festival/Festival.3ds")
  RotateEntity world,0,180,0
  EntityAlpha FindChild(world,"Curtain"),0.8
  ;values
  wNorth#=20 : wSouth#=-500
  wEast#=300 : wWest#=-280
  wTop#=100 : wBottom#=60
  wStageX#=15 : wStageY#=43 : wStageZ#=-70 
  wVideo=1 : wOutdoors=1
  ;crowd issues
  no_crowders=20 : wCrowd=0
  If gamAttendance(slot)>10 Then wCrowd=1 
  If gamAttendance(slot)>5000 Then wCrowd=2 
  If gamAttendance(slot)>15000 Then wCrowd=3 
  If gamAttendance(slot)>30000 Then wCrowd=4 
  If gamAttendance(slot)>100000 Then gamAttendance(slot)=100000  
 EndIf
 ;BEACH
 If stage=11
  ;model
  world=LoadAnimMesh("World/Beach/Beach.3ds")
  RotateEntity world,0,180,0
  EntityAlpha FindChild(world,"Curtain"),0.8
  ;values
  wNorth#=20 : wSouth#=-500
  wEast#=300 : wWest#=-280
  wTop#=100 : wBottom#=60
  wStageX#=15 : wStageY#=43 : wStageZ#=-70 
  wVideo=1 : wOutdoors=1
  ;crowd issues
  no_crowders=20 : wCrowd=0
  If gamAttendance(slot)>10 Then wCrowd=1 
  If gamAttendance(slot)>5000 Then wCrowd=2 
  If gamAttendance(slot)>15000 Then wCrowd=3 
  If gamAttendance(slot)>30000 Then wCrowd=4 
  If gamAttendance(slot)>100000 Then gamAttendance(slot)=100000  
 EndIf
 ;default atmospheres
 If game=1 And screenAgenda<>4
  wAtmos=no_atmos
  If stage=<1 Then wAtmos=0
  If wOutdoors=1 Then wAtmos=Rnd(1,4)
  If gamSchedule(slot,GetDate())=4 Then wAtmos=5
 EndIf
 ;*confirm entity order
 EntityOrder world,9
 ;ensure crowd for CD player
 ;If game=0 And stage>1 And wCrowd<1 Then wCrowd=1
 ;---------- CONSTRUCT CROWD --------------
 If no_crowders>0
  ;texture & hide
  For count=1 To no_crowders
   EntityTexture FindChild(world,"Crowd"+Dig$(count,10)),tCrowd(Rnd(1,4))
   crowdY#(count)=EntityY(FindChild(world,"Crowd"+Dig$(count,10)))
   If wCrowd=0 Then HideEntity FindChild(world,"Crowd"+Dig$(count,10))
  Next
  ;quartered audience
  If (stage=7 And wCrowd=1) Or (stage=>9 And wCrowd=1)
   For count=1 To no_crowders
    If count>no_crowders/4 Then HideEntity FindChild(world,"Crowd"+Dig$(count,10))
   Next
  EndIf
  ;halved audience
  If (stage=<5 And wCrowd=1) Or (stage=7 And wCrowd=2) Or (stage=>9 And wCrowd=2)
   For count=1 To no_crowders
    If count>no_crowders/2 Then HideEntity FindChild(world,"Crowd"+Dig$(count,10))
   Next
  EndIf
  ;three-quartered audience
  If stage=>9 And wCrowd=3
   For count=1 To no_crowders
    If count>(no_crowders/4)*3 Then HideEntity FindChild(world,"Crowd"+Dig$(count,10))
   Next
  EndIf
 EndIf
End Function

;/////////////////// LOAD PERFORMANCE ATMOSPHERE ///////////////////////////
Function LoadAtmos()
 ;CAMERA 
 camPivot=CreatePivot()
 cam=CreateCamera()
 CameraViewport cam,0,0,GraphicsWidth(),GraphicsHeight()
 CameraRange cam,1,1000
 If wOutdoors=1 Or stage=9 Then CameraRange cam,1,2000
 camX#=wStageX#+50 : camY#=wStageY#+40 : camZ#=wStageZ#+80
 If stage=0 Then camX#=0 : camY#=35 : camZ#=-15
 If stage=1 And screenAgenda=0 Then camX#=50 : camY#=35 : camZ#=-100
 If stage=1 And screenAgenda=2 Then camX#=wStageX#-65 : camY#=wStageY#+20 : camZ#=wStageZ#+40
 PositionEntity cam,camX#,camY#,camZ#
 camType=1 : camFoc=1
 If screenAgenda=2 Then camType=9
 ;ATMOSPHERE
 If game=1 And optAtmos=0 Then wAtmos=0
 If wAtmos>0
  ;fog properties
  CameraFogMode cam,1
  CameraFogRange cam,200,800
  If stage=<6 And stage<>2 Then CameraFogRange cam,100,600 ;smaller venues
  If wOutdoors=1 ;outdoors
   CameraFogRange cam,500,1000 
   If stage=2 Then CameraFogRange cam,300,1000 ;streets
   If wAtmos=3 ;night
    CameraFogRange cam,250,1000 
    EntityColor FindChild(world,"Dome"),60,50,100
   EndIf
  EndIf
  ;presets
  If wAtmos=1 Then CameraFogColor cam,175,175,240 ;daylight
  If wAtmos=2 Then CameraFogColor cam,160,130,100 ;dusk
  If wAtmos=3 Then CameraFogColor cam,20,10,30 ;night
  If wAtmos=4 Then CameraFogColor cam,130,130,130 ;overcast
  If wAtmos=5 Then CameraFogColor cam,230,230,200 ;bright
  If wAtmos=6 Then CameraFogColor cam,250,200,50 ;yellow 
  If wAtmos=7 Then CameraFogColor cam,170,80,10 ;orange
  If wAtmos=8 Then CameraFogColor cam,200,50,50 ;red
  If wAtmos=9 Then CameraFogColor cam,130,20,140 ;purple
  If wAtmos=10 Then CameraFogColor cam,50,50,200 ;blue
  If wAtmos=11 Then CameraFogColor cam,50,200,50 ;green
  If wAtmos=12 ;random
   lightFogR=Rnd(0,255) : lightFogG=Rnd(0,255) : lightFogB=Rnd(0,255)
   CameraFogColor cam,lightFogR,lightFogG,lightFogB 
   lightFogTR=Rnd(0,255) : lightFogTG=Rnd(0,255) : lightFogTB=Rnd(0,255)
  EndIf
 EndIf
 ;lighting
 AmbientLight 100,100,100
 If stage=<1 Or (wOutdoors=1 And wAtmos<>3) Then AmbientLight 150,150,150
 light=CreateLight(1) 
 LightColor light,200,180,160
 PositionEntity light,Rnd(wStageX#-60,wStageX#+60),Rnd(wStageY#,wStageY#+20),wStageZ#-50 
 ;VIDEO SCREEN
 If wVideo=1
  EntityFX FindChild(world,"Screen"),1
  vid=1 : oldVid=-1
  ;tribute issues
  If game=1 And gamSchedule(slot,GetDate())=2
   tVideo(7)=LoadTexture("Graphics/Label06.bmp")
   tVideo(6)=LoadTexture("Data/Portraits/Photo"+Dig$(labRoster(6,labSize(6)),100)+".bmp")
   ScaleTexture tVideo(6),1,2
   PositionTexture tVideo(6),1,0.85 
  EndIf
 EndIf
End Function

;VIDEO SCREEN PROCESS
Function VideoScreen()
 If wVideo>0
  ;search guantlet
  randy=Rnd(0,50)
  If randy=0 Then vid=Rnd(1,11)
  If vid=10 Then vid=8
  If vid=11 Then vid=9
  If (vid=8 Or vid=9) And songPlay=0 Then vid=Rnd(1,7)
  If vid=6 And (game=0 Or gamSchedule(slot,GetDate())<>2) Then vid=7
  If vid=4 And game=1 And gamSchedule(slot,GetDate())=2 Then vid=6
  ;apply new
  If vid<>oldVid 
   EntityTexture FindChild(world,"Screen"),tVideo(vid) : oldVid=vid
   If vid<>7 Then EntityTexture FindChild(world,"Screen"),tMouth(0),0,2
   If vid=7 Then EntityTexture FindChild(world,"Screen"),tVideo(0),0,2
  EndIf
 EndIf
End Function

;/////////////// CAMERA OPERATIONS /////////////////////////
Function Camera()
 ;selection shorcuts
 If KeyDown(2) Then camType=1 : camTim=200
 If KeyDown(3) Then camType=2 : camTim=200
 If KeyDown(4) Then camType=3 : camTim=200
 If KeyDown(5) Then camType=4 : camTim=200
 If KeyDown(6) Then camType=5 : camTim=200
 If KeyDown(7) Then camType=6 : camTim=200
 If KeyDown(8) Then camType=7 : camTim=200
 If KeyDown(9) Then camType=8 : camTim=200
 If KeyDown(10) Then camType=9 : camTim=200
 If KeyDown(11) Then camType=10 : camTim=200
 If KeyDown(200) Or KeyDown(208) Or KeyDown(203) Or KeyDown(205) Or KeyDown(30) Or KeyDown(44) 
  If camType>0 Then camType=0 : camTim=200 ;: PlaySound sMenuSelect
 EndIf
 ;zoom
 If KeyDown(14) And keytim=0 Then ZoomCamera() : camTim=200 : keytim=10 : PlaySound sCamera
 ;switch focus
 If screen=4 And KeyDown(12) And keytim=0 
  camTim=200 : keytim=8 : PlaySound sMenuSelect
  Repeat 
   camFoc=camFoc-1 : satisfied=1
   If camFoc<1 Then camFoc=no_plays
   If pChar(camFoc)=0 Or pRole(camFoc)=0 Then satisfied=0
  Until satisfied=1
 EndIf
 If screen=4 And KeyDown(13) And keytim=0
  camTim=200 : keytim=8 : PlaySound sMenuSelect
  Repeat 
   camFoc=camFoc+1 : satisfied=1
   If camFoc>no_plays Then camFoc=1
   If pChar(camFoc)=0 Or pRole(camFoc)=0 Then satisfied=0
  Until satisfied=1
 EndIf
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
  camPoint=1 : camSpeed#=0
 EndIf
 ;PROMO CAMERAS
 If camType=1
  camTX#=pX#(camFoc)-6 : camTY#=pY#(camFoc)+30 : camTZ#=pZ#(camFoc)-20
  camPoint=1 : camSpeed#=0.5
  If screen=4 And camFoc=6 Then camTX#=pX#(camFoc)+5 : camTY#=pY#(camFoc)+25 : camTZ#=pZ#(camFoc)+20 : camSpeed#=0.4 ;radio
  ;seated variations
  If (screen=6 Or screen=12 Or (screen=10 And negSetting=0)) And camFoc=<5 
   camTY#=pY#(camFoc)+25 : camTZ#=pZ#(camFoc)+20 : camSpeed#=0.4 
  EndIf
  If (screen=6 Or screen=12 Or (screen=10 And negSetting=0)) And camFoc=6 
   camTY#=pY#(camFoc)+25 : camSpeed#=0.4 
  EndIf
  If screen=18 And camFoc=5 Then camTY#=pY#(camFoc)+25 : camSpeed#=0.4
  ;standing meeting variations
  If (screen=10 And negSetting=1 And camFoc=1) Or (screen=18 And camFoc=1)
   camTX#=pX#(camFoc)+5 : camTZ#=pZ#(camFoc)+17 : camSpeed#=0.4 
  EndIf
  If (screen=10 And negSetting=1 And camFoc=6) Or (screen=18 And camFoc=2)
   camTX#=pX#(camFoc)-5 : camTZ#=pZ#(camFoc)+17 : camSpeed#=0.4 
  EndIf
  ;hospital variations
  If screen=19 And camFoc=1 Then camTX#=pX#(camFoc)+14 : camTY#=pY#(camFoc)+15 : camTZ#=pZ#(camFoc)-9
  If screen=19 And camFoc=2 Then camTX#=pX#(camFoc)+20
 EndIf
 ;STANDARD CAMERAS
 ;rear and close
 If camType=2
  camTX#=pX#(camFoc)+6 : camTY#=pY#(camFoc)+30 : camTZ#=pZ#(camFoc)+20
  camPoint=1 : camSpeed#=0.5
 EndIf
 ;front angle
 If camType=3
  camTX#=pX#(camFoc)+20 : camTY#=pY#(camFoc)+33 : camTZ#=pZ#(camFoc)-50
  camPoint=1 : camSpeed#=0.5
 EndIf
 ;rear angle
 If camType=4
  camTX#=pX#(camFoc)-30 : camTY#=pY#(camFoc)+33 : camTZ#=pZ#(camFoc)+80
  camPoint=1 : camSpeed#=0.5
 EndIf
 ;low angle
 If camType=5
  camTX#=pX#(camFoc)-20 : camTY#=pY#(camFoc)+5 : camTZ#=pZ#(camFoc)-40
  camPoint=1 : camSpeed#=0.5
 EndIf
 ;side angle
 If camType=6
  camTX#=pX#(camFoc)+80 : camTY#=pY#(camFoc)+25 : camTZ#=pZ#(camFoc)-5
  camPoint=1 : camSpeed#=0.5
 EndIf
 ;far and high
 If camType=7
  camTX#=wStageX#+100 : camTY#=wStageY#+50 : camTZ#=wStageZ#-200
  camPoint=1 : camSpeed#=1
 EndIf
 ;far and low
 If camType=8
  camTX#=wStageX#-50 : camTY#=15 : camTZ#=wStageZ#-100
  If stage=4 Then camTX#=wStageX#-80 : camTZ#=wStageZ#-30
  If stage=5 Then camTY#=25
  If stage=7 Then camTY#=25
  camPoint=1 : camSpeed#=1
 EndIf
 ;stage specific
 If camType=9
  If stage=0 Then camTX#=43 : camTY#=32 : camTZ#=-8 ;office  
  If stage=1 Then camTX#=50 : camTY#=35 : camTZ#=-130 ;studio
  If stage=2 Then camTX#=-57 : camTY#=46 : camTZ#=212 ;city
  If stage=3 Then camTX#=-106 : camTY#=52 : camTZ#=-232 ;store
  If stage=4 Then camTX#=90 : camTY#=38 : camTZ#=165 ;bar
  If stage=5 Then camTX#=55 : camTY#=40 : camTZ#=-195 ;nightclub
  If stage=6 Then camTX#=80 : camTY#=50 : camTZ#=-85 ;mdickie show
  If stage=7 Then camTX#=-145 : camTY#=57 : camTZ#=-178 ;hall
  If stage=8 Then camTX#=-105 : camTY#=35 : camTZ#=150 ;wrestling arena
  If stage=9 Then camTX#=14 : camTY#=80 : camTZ#=-500 ;stadium
  If stage=>10 Then camTX#=14 : camTY#=60 : camTZ#=-500 ;festival
  camPoint=1 : camSpeed#=1
  If screenAgenda=2 Then camSpeed#=0.5
 EndIf
 ;spontaneous
 If camType=10
  arrived=0
  If camX#>camTX#-5 And camX#<camTX#+5 And camZ#>camTZ#-5 And camZ#<camTZ#+5 And camY#>camTY#-5 And camY#<camTY#+5
   arrived=1
  EndIf
  randy=Rnd(0,200)
  If randy=0 Or camTim=200 Or arrived=1
   camTX#=Rnd(wStageX#-100,wStageX#+100) : camTY#=Rnd(wStageY#,wStageY#+50) : camTZ#=Rnd(wStageZ#-100,wStageZ#+100)
   If camTY#<wBottom# Then camTY#=wBottom# 
  EndIf
  ;If randy=1
   ;Repeat 
    ;camFoc=Rnd(1,no_plays)
   ;Until pChar(camFoc)>0 And pRole(camFoc)>0
  ;EndIf
  camPoint=1 : camSpeed#=0.5
 EndIf
 ;fade away
 If camType=11
  camTX#=wWest# : camTY#=wStageY#+50 : camTZ#=wSouth#
  camPoint=1 : camSpeed#=0.5
 EndIf
 ;----------- OPERATION ----------------
 ;tracking 
 ;If camX#<camTX#-50 Or camX#>camTX#+50 Or camZ#<camTZ#-50 Or camZ#>camTZ#+50 Or camY#<camTY#-50 Or camY#>camTY#+50
  ;If gotim>200 Then camSpeed#=camSpeed#*2
 ;EndIf
 If camX#<camTX# Then camX#=camX#+camSpeed#
 If camX#>camTX# Then camX#=camX#-camSpeed#
 If camY#<camTY# Then camY#=camY#+(camSpeed#/2)
 If camY#>camTY# Then camY#=camY#-(camSpeed#/2)
 If camZ#<camTZ# Then camZ#=camZ#+camSpeed#
 If camZ#>camTZ# Then camZ#=camZ#-camSpeed#
 ;world limits
 If camX#>wEast# Then camX#=wEast#
 If camX#<wWest# Then camX#=wWest#
 If camY#>wTop# Then camY#=wTop#
 If camY#<wBottom# Then camY#=wBottom#
 If camZ#>wNorth# Then camZ#=wNorth#
 If camZ#<wSouth# Then camZ#=wSouth#
 ;position and aim
 PositionEntity cam,camX#,camY#,camZ# 
 If (screen=4 And charRole(pChar(camFoc))=4) Or (screen=4 And camFoc=6) Or (screen=6 And camFoc=<6) Or (screen=10 And negSetting=0) Or (screen=12 And camFoc=<6) Or (screen=18 And camFoc=5)
  camPoint=2 ;specify sitting height
 EndIf
 If camPoint=1 Then PositionEntity camPivot,pX#(camFoc),pY#(camFoc)+30,pZ#(camFoc) ;standing height
 If camPoint=2 Then PositionEntity camPivot,pX#(camFoc),pY#(camFoc)+23,pZ#(camFoc) ;sitting height
 PointEntity cam,camPivot
End Function

;ZOOM CAMERA TO TARGET
Function ZoomCamera()
 camX#=camTX#
 camY#=camTY# 
 camZ#=camTZ#
End Function