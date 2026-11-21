;//////////////////////////////////////////////////////////////////////////////
;-------------------------------- REACH: WORLD --------------------------------
;//////////////////////////////////////////////////////////////////////////////

;--------------------------------------------------------------------
;////////////////////////// LOAD ARENA //////////////////////////////
;--------------------------------------------------------------------
Function LoadArena()
 ;load model
 GetArenaSettings(arenaPreset)
 If arenaType=1 Then world=LoadAnimMesh("World/Arena/Hall.3ds")
 If arenaType=>2 Then world=LoadAnimMesh("World/Arena/Stadium.3ds")
 DecorateArena()
 DecorateRing()
 PrepareScenery()
 ;trophy
 If optDetail>0 And screenAgenda=11
  ShowEntity FindChild(world,"Trophy")
  EntityShininess FindChild(world,"Trophy"),1.0
 Else
  HideEntity FindChild(world,"Trophy")
 EndIf
 ;video screens
 For count=1 To 10
  If FindChild(world,"Screen"+Dig$(count,10))>0
   EntityFX FindChild(world,"Screen"+Dig$(count,10)),1
  EndIf
  videoScreen(count)=0 : videoOldScreen(count)=-1
 Next
 ;girders
 EntityTexture FindChild(world,"Girders"),tGirder
 ;banner advertizing
 For count=1 To 16
  If optDetail=<1
   HideEntity FindChild(world,"Banner"+Dig$(count,10))
  Else
   tBanner=LoadTexture("World/Decor/Banners/Banner"+Dig$(Rnd(1,10),10)+".JPG")
   EntityTexture FindChild(world,"Banner"+Dig$(count,10)),tBanner
   FreeTexture tBanner
  EndIf
 Next 
 ;remove posters/books
 If optDetail=<1
  For count=1 To 10
   If FindChild(world,"PFrame"+Dig$(count,10))>0
    HideEntity FindChild(world,"PFrame"+Dig$(count,10))
   EndIf
  Next
  For count=1 To 12
   If FindChild(world,"Poster"+Dig$(count,10))>0
    HideEntity FindChild(world,"Poster"+Dig$(count,10))
   EndIf
  Next
  For count=1 To 25
   If FindChild(world,"Books"+Dig$(count,10))>0
    HideEntity FindChild(world,"Books"+Dig$(count,10))
   EndIf
  Next
 EndIf
 ;reduced detail
 If optDetail=0
  For count=1 To 3
   HideEntity FindChild(world,"Toilet"+Dig$(count,10))
   HideEntity FindChild(world,"Lid"+Dig$(count,10))
  Next
  For count=1 To 6
   HideEntity FindChild(world,"Plant"+Dig$(count,10))
  Next
  HideEntity FindChild(world,"Trash01")
  HideEntity FindChild(world,"Monitor")
  HideEntity FindChild(world,"Monitor01") 
  HideEntity FindChild(world,"Chair01") 
  HideEntity FindChild(world,"Chair02") 
  HideEntity FindChild(world,"Chair04") 
  HideEntity FindChild(world,"Chair05") 
  HideEntity FindChild(world,"Chair09") 
  For count=1 To 16
   HideEntity FindChild(world,"Locker"+Dig$(count,10))
  Next
  HideEntity FindChild(world,"Book Shelf") 
  For count=1 To 2
   HideEntity FindChild(world,"Sofa"+Dig$(count,10))
  Next
  HideEntity FindChild(world,"Table01") 
  HideEntity FindChild(world,"Desk01")
 EndIf
 ;crowd
 crowdLimit=0
 If arenaType=1
  arenaCrowd=0
  ;If arenaAttendance>0 Then arenaCrowd=1
  ;If arenaAttendance>35 Then arenaCrowd=2
  ;If arenaAttendance>70 Then arenaCrowd=3
  If arenaAttendance>0 Then arenaCrowd=3
  If arenaCrowd=1 Then crowdLimit=10 
  If arenaCrowd=2 Then crowdLimit=20 
  If arenaCrowd=3 Then crowdLimit=30
 EndIf
 If arenaType=>2
  arenaCrowd=PercentOf#(14,arenaAttendance)
  If arenaAttendance>0 And arenaCrowd<1 Then arenaCrowd=1
  ;If arenaCrowd=1 Then crowdLimit=10 
  ;If arenaCrowd=2 Then crowdLimit=16 
  If arenaCrowd=>1 Then crowdLimit=22 
  For count=1 To 12
   If count>1 And arenaCrowd=>count Then crowdLimit=crowdLimit+14
  Next
 EndIf
 For count=1 To 200
  If FindChild(world,"Crowd"+Dig$(count,100))>0
   EntityTexture FindChild(world,"Crowd"+Dig$(count,100)),tCrowd(Rnd(1,5))
   crowdSource#(count)=EntityY(FindChild(world,"Crowd"+Dig$(count,100)))
   crowdY#(count)=crowdSource#(count)
   crowdTY#(count)=crowdY#(count)
   If count>crowdLimit Then HideEntity FindChild(world,"Crowd"+Dig$(count,100))
  EndIf
 Next
 ;load scenery blocks
 LoadBlocks()
End Function

;GET ARENA SETTINGS
Function GetArenaSettings(option)
 ;white hall
 If option=1 Or option=11
  If option=>11 Then arenaType=2 Else arenaType=1
  arenaWall(1)=1 : arenaCeiling(1)=2 : arenaGround(1)=8
  arenaWall(2)=2 : arenaCeiling(2)=4 : arenaGround(2)=7
  arenaWall(3)=5 : arenaCeiling(3)=8 : arenaGround(3)=11
 EndIf 
 ;grey hall
 If option=2 Or option=12
  If option=>11 Then arenaType=2 Else arenaType=1
  arenaWall(1)=2 : arenaCeiling(1)=4 : arenaGround(1)=7
  arenaWall(2)=9 : arenaCeiling(2)=6 : arenaGround(2)=5
  arenaWall(3)=8 : arenaCeiling(3)=5 : arenaGround(3)=12
 EndIf 
 ;dingy hall
 If option=3 Or option=13
  If option=>11 Then arenaType=2 Else arenaType=1
  arenaWall(1)=3 : arenaCeiling(1)=5 : arenaGround(1)=4
  arenaWall(2)=9 : arenaCeiling(2)=6 : arenaGround(2)=5
  arenaWall(3)=2 : arenaCeiling(3)=4 : arenaGround(3)=1
 EndIf 
 ;classy hall
 If option=4 Or option=14
  If option=>11 Then arenaType=2 Else arenaType=1
  arenaWall(1)=4 : arenaCeiling(1)=3 : arenaGround(1)=12
  arenaWall(2)=6 : arenaCeiling(2)=7 : arenaGround(2)=5
  arenaWall(3)=5 : arenaCeiling(3)=8 : arenaGround(3)=8
 EndIf 
 ;wooden hall
 If option=5 Or option=15
  If option=>11 Then arenaType=2 Else arenaType=1
  arenaWall(1)=5 : arenaCeiling(1)=8 : arenaGround(1)=8
  arenaWall(2)=1 : arenaCeiling(2)=2 : arenaGround(2)=7
  arenaWall(3)=7 : arenaCeiling(3)=3 : arenaGround(3)=10
 EndIf 
 ;red brick hall
 If option=6 Or option=16
  If option=>11 Then arenaType=2 Else arenaType=1
  arenaWall(1)=6 : arenaCeiling(1)=7 : arenaGround(1)=3
  arenaWall(2)=8 : arenaCeiling(2)=5 : arenaGround(2)=4
  arenaWall(3)=3 : arenaCeiling(3)=5 : arenaGround(3)=1
 EndIf 
 ;yellow brick hall
 If option=7 Or option=17
  If option=>11 Then arenaType=2 Else arenaType=1
  arenaWall(1)=7 : arenaCeiling(1)=3 : arenaGround(1)=9
  arenaWall(2)=1 : arenaCeiling(2)=2 : arenaGround(2)=8
  arenaWall(3)=5 : arenaCeiling(3)=8 : arenaGround(3)=11
 EndIf 
 ;dark hall
 If option=8 Or option=18
  If option=>11 Then arenaType=2 Else arenaType=1
  arenaWall(1)=8 : arenaCeiling(1)=5 : arenaGround(1)=2
  arenaWall(2)=11 : arenaCeiling(2)=5 : arenaGround(2)=6
  arenaWall(3)=9 : arenaCeiling(3)=6 : arenaGround(3)=12
 EndIf 
 ;concrete hall
 If option=9 Or option=19
  If option=>11 Then arenaType=2 Else arenaType=1
  arenaWall(1)=9 : arenaCeiling(1)=6 : arenaGround(1)=1
  arenaWall(2)=2 : arenaCeiling(2)=4 : arenaGround(2)=4
  arenaWall(3)=8 : arenaCeiling(3)=5 : arenaGround(3)=11
 EndIf 
 ;metal hall
 If option=10 Or option=20
  If option=>11 Then arenaType=2 Else arenaType=1
  arenaWall(1)=11 : arenaCeiling(1)=5 : arenaGround(1)=6
  arenaWall(2)=9 : arenaCeiling(2)=6 : arenaGround(2)=4
  arenaWall(3)=2 : arenaCeiling(3)=4 : arenaGround(3)=1
 EndIf 
 ;starry stadium
 If option=21
  arenaType=2
  arenaWall(1)=12 : arenaCeiling(1)=1 : arenaGround(1)=4
  arenaWall(2)=9 : arenaCeiling(2)=6 : arenaGround(2)=1
  arenaWall(3)=8 : arenaCeiling(3)=5 : arenaGround(3)=11
 EndIf
 ;classic stadium
 If option=22
  arenaType=2
  arenaWall(1)=14 : arenaCeiling(1)=1 : arenaGround(1)=2
  arenaWall(2)=2 : arenaCeiling(2)=4 : arenaGround(2)=7
  arenaWall(3)=6 : arenaCeiling(3)=7 : arenaGround(3)=10
 EndIf
 ;regular stadium
 If option=23
  arenaType=2
  arenaWall(1)=13 : arenaCeiling(1)=1 : arenaGround(1)=1
  arenaWall(2)=3 : arenaCeiling(2)=5 : arenaGround(2)=4
  arenaWall(3)=4 : arenaCeiling(3)=3 : arenaGround(3)=10
 EndIf
 ;vegas stadium
 If option=24
  arenaType=2
  arenaWall(1)=15 : arenaCeiling(1)=1 : arenaGround(1)=7
  arenaWall(2)=11 : arenaCeiling(2)=5 : arenaGround(2)=6
  arenaWall(3)=7 : arenaCeiling(3)=3 : arenaGround(3)=8
 EndIf
 ;outdoor concrete
 If option=25
  arenaType=3
  arenaWall(1)=16 : arenaCeiling(1)=9 : arenaGround(1)=2
  arenaWall(2)=6 : arenaCeiling(2)=7 : arenaGround(2)=7
  arenaWall(3)=3 : arenaCeiling(3)=5 : arenaGround(3)=1
 EndIf
 ;outdoor beach
 If option=26
  arenaType=3
  arenaWall(1)=16 : arenaCeiling(1)=9 : arenaGround(1)=9
  arenaWall(2)=1 : arenaCeiling(2)=2 : arenaGround(2)=9
  arenaWall(3)=7 : arenaCeiling(3)=3 : arenaGround(3)=9
 EndIf
End Function

;GENERATE ARENA (for career match)
Function GenerateArena(event)
 ;location
 arenaPreset=Rnd(1,no_arenas)
 If game=1 And gamVenue(gamDate)>0 Then arenaPreset=gamVenue(gamDate) 
 If event=4
  If CupStage(cupFoc(cupSlot))=1 Then arenaPreset=Rnd(11,26)
  If CupStage(cupFoc(cupSlot))=2 Then arenaPreset=Rnd(11,26)
  If CupStage(cupFoc(cupSlot))=3 Then arenaPreset=Rnd(11,26)
  If CupStage(cupFoc(cupSlot))=4 Then arenaPreset=Rnd(1,10)
  If CupStage(cupFoc(cupSlot))=5 Then arenaPreset=Rnd(1,10)
  If game=1 Then gamVenue(gamDate)=arenaPreset
 EndIf
 If game=1 And event=<2 And (charRank(pChar(1))=1 Or charRank(pChar(2))=1)
  If arenaPreset<11 Then arenaPreset=Rnd(11,26)
 EndIf
 ;atmosphere
 arenaAtmos=0
 If optFog>0
  arenaAtmos=Rnd(1,no_atmos)
  If arenaPreset=25 Or arenaPreset=26 Then arenaAtmos=Rnd(3,4)
 EndIf
 ;attendance
 If game=1
  gamAttendance(gamDate)=(charPopularity(pChar(1))-30)*(charPopularity(pChar(2))-30)
  gamAttendance(gamDate)=Rnd(gamAttendance(gamDate),gamAttendance(gamDate)*2)
  If charRank(pChar(1))=1 Or charRank(pChar(2))=1 Then gamAttendance(gamDate)=gamAttendance(gamDate)*2
  If gamAttendance(gamDate)>5000 Then gamAttendance(gamDate)=5000
  arenaAttendance=Int(GetPercent#(gamAttendance(gamDate),5000))
  If arenaPreset=>11
   magnifier#=(Float(charPopularity(pChar(1)))/20)+(Float(charPopularity(pChar(2)))/20)
   gamAttendance(gamDate)=Int(gamAttendance(gamDate)*magnifier#)
   If event=<2 Then gamAttendance(gamDate)=gamAttendance(gamDate)/2
   arenaAttendance=Int(GetPercent#(gamAttendance(gamDate),50000))
  EndIf
 Else
  arenaAttendance=Rnd(0,10)
  arenaAttendance=arenaAttendance*10
 EndIf
 ;ring
 arenaRopes=Rnd(0,no_ropes)
 randy=Rnd(0,5)
 If randy=0 Then arenaRopes=Rnd(1,2)
 If randy=1 Then arenaRopes=10
 If randy=2 Then arenaRopes=14
 arenaPads=Rnd(1,4)
 arenaCanvas=Rnd(1,7) 
 If game=1 And event=<2 And (charRank(pChar(1))=1 Or charRank(pChar(2))=1) Then arenaCanvas=Rnd(8,no_canvases)
 If event=>3 Then arenaCanvas=Rnd(8,no_canvases)
 arenaApron=Rnd(6,10) 
 If event=0 Then arenaApron=Rnd(1,5) 
 If event=3 Then arenaApron=Rnd(11,15)
 If event=4 Then arenaApron=Rnd(16,20)
 arenaMatting=Rnd(0,3)
 randy=Rnd(0,1)
 If randy=0 Then arenaMatting=Rnd(1,2)
End Function

;DECORATE ARENA
Function DecorateArena()
 ;building
 For count=1 To 3
  ;walls
  tWall(count)=LoadTexture("World/Decor/Walls/Wall"+Dig$(arenaWall(count),10)+".JPG")
  If arenaType=2 And arenaWall(count)=<10 Then ScaleTexture tWall(count),0.5,1.0
  EntityTexture FindChild(world,"Walls"+Dig$(count,10)),tWall(count)
  FreeTexture tWall(count)
  ;ceilings
  tCeiling(count)=LoadTexture("World/Decor/Ceilings/Ceiling"+Dig$(arenaCeiling(count),10)+".JPG")
  If arenaType=2 And arenaWall(count)=<10 Then ScaleTexture tCeiling(count),0.5,0.5
  EntityTexture FindChild(world,"Ceiling"+Dig$(count,10)),tCeiling(count)
  FreeTexture tCeiling(count)
  ;grounds
  tGround(count)=LoadTexture("World/Decor/Floors/Ground"+Dig$(arenaGround(count),10)+".JPG")
  If count=1 And (arenaGround(count)=11 Or arenaGround(count)=12)
   RotateTexture tGround(count),90
   ScaleTexture tGround(count),0.5,0.5
  EndIf
  EntityTexture FindChild(world,"Ground"+Dig$(count,10)),tGround(count)
  FreeTexture tGround(count)
 Next
 ;sky effect
 If arenaType=3
  EntityFX FindChild(world,"Walls01"),1
  EntityFX FindChild(world,"Ceiling01"),1
  HideEntity FindChild(world,"Girders")
 EndIf
End Function

;DECORATE RING
Function DecorateRing()
 ;apron
 If arenaApron=<5 Then tApron=LoadTexture("World/Ring/Aprons/Basic"+Dig$(arenaApron,10)+".JPG")
 If arenaApron=>6 And arenaApron=<10
  If game=1 Then fed=charFed(pChar(1))
  If fed=0 Then tApron=LoadTexture("World/Ring/Aprons/PPV"+Dig$(arenaApron-5,10)+".JPG")
  If fed=1 Then tApron=LoadTexture("World/Ring/Aprons/Lightweight"+Dig$(arenaApron-5,10)+".JPG")
  If fed=2 Then tApron=LoadTexture("World/Ring/Aprons/Middleweight"+Dig$(arenaApron-5,10)+".JPG")
  If fed=3 Then tApron=LoadTexture("World/Ring/Aprons/Heavyweight"+Dig$(arenaApron-5,10)+".JPG")
  If fed=>4 Then tApron=LoadTexture("World/Ring/Aprons/Basic"+Dig$(arenaApron-5,10)+".JPG")
 EndIf
 If arenaApron=>11 And arenaApron=<15 Then tApron=LoadTexture("World/Ring/Aprons/PPV"+Dig$(arenaApron-10,10)+".JPG")
 If arenaApron=>16 And arenaApron=<20 Then tApron=LoadTexture("World/Ring/Aprons/Tournament"+Dig$(arenaApron-15,10)+".JPG")
 EntityTexture FindChild(world,"Apron"),tApron
 FreeTexture tApron
 ;canvas
 tCanvas=LoadTexture("World/Ring/Canvases/Canvas"+Dig$(arenaCanvas,10)+".JPG")
 EntityTexture FindChild(world,"Canvas"),tCanvas,0,1
 FreeTexture tCanvas
 If arenaApron=<5 Then tCanvasEdge=LoadTexture("World/Ring/Aprons/Edge"+Dig$(arenaApron,10)+".JPG")
 If arenaApron=>6 And arenaApron=<10 Then tCanvasEdge=LoadTexture("World/Ring/Aprons/Edge"+Dig$(arenaApron-5,10)+".JPG")
 If arenaApron=>11 And arenaApron=<15 Then tCanvasEdge=LoadTexture("World/Ring/Aprons/Edge"+Dig$(arenaApron-10,10)+".JPG")
 If arenaApron=>16 And arenaApron=<20 Then tCanvasEdge=LoadTexture("World/Ring/Aprons/Edge"+Dig$(arenaApron-15,10)+".JPG")
 If arenaApron=>21 And arenaApron=<25 Then tCanvasEdge=LoadTexture("World/Ring/Aprons/Edge"+Dig$(arenaApron-20,10)+".JPG")
 EntityTexture FindChild(world,"Canvas"),tCanvasEdge,0,2
 FreeTexture tCanvasEdge
 ;pads
 If arenaPads=>1 And arenaPads=<2
  tPad=LoadTexture("World/Ring/Pads/BigPad0"+arenaPads+".JPG")
  EntityTexture FindChild(world,"Pad02"),tPad
  EntityTexture FindChild(world,"Pad04"),tPad
  FreeTexture tPad
  For count=1 To 4
   HideEntity FindChild(world,"Pads0"+count)
  Next
 EndIf
 If arenaPads=>3 And arenaPads=<4
  tPad=LoadTexture("World/Ring/Pads/Pad0"+(arenaPads-2)+".JPG")
  EntityTexture FindChild(world,"Pads02"),tPad
  EntityTexture FindChild(world,"Pads04"),tPad
  FreeTexture tPad
  For count=1 To 4
   HideEntity FindChild(world,"Pad0"+count)
  Next
 EndIf
 ;posts
 If arenaPads=1 Or arenaPads=3 Then tPost=LoadTexture("World/Ring/Pads/Post01.JPG")
 If arenaPads=2 Or arenaPads=4 Then tPost=LoadTexture("World/Ring/Pads/Post02.JPG") 
 EntityTexture FindChild(world,"Post02"),tPost
 EntityTexture FindChild(world,"Post04"),tPost
 FreeTexture tPost 
 For count=1 To 4
  EntityShininess FindChild(world,"Post0"+count),0.25
 Next
 ;matting
 If arenaMatting>0
  tMatting=LoadTexture("World/Ring/Mats/Mat0"+arenaMatting+".JPG")
  EntityTexture FindChild(world,"Matting"),tMatting
  FreeTexture tMatting
 Else 
  HideEntity FindChild(world,"Matting")
 EndIf
End Function

;APPLY UNIVERSAL SCENERY
Function PrepareScenery()
 ;plants
 For count=1 To 20
  If FindChild(world,"Tree"+Dig$(count,10))>0
   EntityTexture FindChild(world,"Tree"+Dig$(count,10)),tPlant(1)
   If screen=50 And optDetail=0 Then HideEntity FindChild(world,"Tree"+Dig$(count,10))
  EndIf
  If FindChild(world,"Fern"+Dig$(count,10))>0
   EntityTexture FindChild(world,"Fern"+Dig$(count,10)),tPlant(2)
   If screen=50 And optDetail=0 Then HideEntity FindChild(world,"Fern"+Dig$(count,10))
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
End Function

;/////////////////////////////////////////////////////////
;------------------- SCENERY BLOCKS ----------------------
;/////////////////////////////////////////////////////////
Function LoadBlocks()
 ;reset by default
 For count=1 To 100
  blockType(count)=0
 Next
 ;ring base
 n=0 : blockType(n)=2
 blockX1#(n)=-94 : blockX2#(n)=94
 blockZ1#(n)=-94 : blockZ2#(n)=94
 blockY1#(n)=0 : blockY2#(n)=25
 ;ropes (north)
 n=1 : blockType(n)=1
 blockX1#(n)=blockX1#(0) : blockX2#(n)=blockX2#(0)
 blockZ1#(n)=66 : blockZ2#(n)=blockZ2#(0)
 blockY1#(n)=25 : blockY2#(n)=52
 ;ropes (east)
 n=2 : blockType(n)=1
 blockX1#(n)=66 : blockX2#(n)=blockX2#(0)
 blockZ1#(n)=blockZ1#(0) : blockZ2#(n)=blockZ2#(0)
 blockY1#(n)=25 : blockY2#(n)=52
 ;ropes (south)
 n=3 : blockType(n)=1
 blockX1#(n)=blockX1#(0) : blockX2#(n)=blockX2#(0)
 blockZ1#(n)=blockZ1#(0) : blockZ2#(n)=-66
 blockY1#(n)=25 : blockY2#(n)=52
 ;ropes (west)
 n=4 : blockType(n)=1
 blockX1#(n)=blockX1#(0) : blockX2#(n)=-66
 blockZ1#(n)=blockZ1#(0) : blockZ2#(n)=blockZ2#(0)
 blockY1#(n)=25 : blockY2#(n)=52
 ;north east aisle railing
 n=5 : blockType(n)=2
 blockX1#(n)=18 : blockX2#(n)=33
 blockZ1#(n)=133 : blockZ2#(n)=405
 blockY1#(n)=0 : blockY2#(n)=20
 ;north east railing
 n=6 : blockType(n)=2
 blockX1#(n)=18 : blockX2#(n)=148
 blockZ1#(n)=133 : blockZ2#(n)=148
 blockY1#(n)=0 : blockY2#(n)=20
 ;east railing
 n=7 : blockType(n)=2
 blockX1#(n)=133 : blockX2#(n)=148
 blockZ1#(n)=-148 : blockZ2#(n)=148
 blockY1#(n)=0 : blockY2#(n)=20
 ;south east railing
 n=8 : blockType(n)=2
 blockX1#(n)=18 : blockX2#(n)=148
 blockZ1#(n)=-148 : blockZ2#(n)=-133
 blockY1#(n)=0 : blockY2#(n)=20
 ;south east aisle railing
 n=9 : blockType(n)=2
 blockX1#(n)=18 : blockX2#(n)=33 
 blockZ1#(n)=-405 : blockZ2#(n)=-133
 blockY1#(n)=0 : blockY2#(n)=20
 ;north west aisle railing
 n=10 : blockType(n)=2
 blockX1#(n)=-33 : blockX2#(n)=-18
 blockZ1#(n)=133 : blockZ2#(n)=405
 blockY1#(n)=0 : blockY2#(n)=20
 ;north west railing
 n=11 : blockType(n)=2
 blockX1#(n)=-148 : blockX2#(n)=-18
 blockZ1#(n)=133 : blockZ2#(n)=148
 blockY1#(n)=0 : blockY2#(n)=20 
 ;west railing
 n=12 : blockType(n)=2
 blockX1#(n)=-148 : blockX2#(n)=-133
 blockZ1#(n)=-148 : blockZ2#(n)=148
 blockY1#(n)=0 : blockY2#(n)=20
 ;south west railing
 n=13 : blockType(n)=2
 blockX1#(n)=-148 : blockX2#(n)=-18
 blockZ1#(n)=-148 : blockZ2#(n)=-133
 blockY1#(n)=0 : blockY2#(n)=20
 ;south west aisle railing
 n=14 : blockType(n)=2
 blockX1#(n)=-33 : blockX2#(n)=-18
 blockZ1#(n)=-405 : blockZ2#(n)=-133
 blockY1#(n)=0 : blockY2#(n)=20
 ;north west seating block / hall wall
 n=15 : blockType(n)=2
 blockX1#(n)=-615 : blockX2#(n)=-32
 blockZ1#(n)=193 : blockZ2#(n)=620
 blockY1#(n)=0 : blockY2#(n)=300
 If arenaType=1 Then blockX2#(n)=-77
 ;north tunnel ceiling / hall wall
 n=16 : blockType(n)=2
 blockX1#(n)=-615 : blockX2#(n)=615
 blockZ1#(n)=382 : blockZ2#(n)=620
 blockY1#(n)=50 : blockY2#(n)=300
 ;north east seating block / hall wall
 n=17 : blockType(n)=2
 blockX1#(n)=32 : blockX2#(n)=615
 blockZ1#(n)=193 : blockZ2#(n)=620
 blockY1#(n)=0 : blockY2#(n)=300
 If arenaType=1 Then blockX1#(n)=77
 ;east seating block / hall wall
 n=18 : blockType(n)=2
 blockX1#(n)=190 : blockX2#(n)=615
 blockZ1#(n)=-620 : blockZ2#(n)=620
 blockY1#(n)=0 : blockY2#(n)=300
 ;south east seating block / hall wall
 n=19 : blockType(n)=2
 blockX1#(n)=32 : blockX2#(n)=615
 blockZ1#(n)=-620 : blockZ2#(n)=-193
 blockY1#(n)=0 : blockY2#(n)=300
 If arenaType=1 Then blockX1#(n)=77
 ;south tunnel ceiling / hall wall
 n=20 : blockType(n)=2
 blockX1#(n)=-45 : blockX2#(n)=45
 blockZ1#(n)=-620 : blockZ2#(n)=-382
 blockY1#(n)=50 : blockY2#(n)=300
 ;south west seating block / hall wall
 n=21 : blockType(n)=2
 blockX1#(n)=-615 : blockX2#(n)=-32
 blockZ1#(n)=-620 : blockZ2#(n)=-193
 blockY1#(n)=0 : blockY2#(n)=300
 If arenaType=1 Then blockX2#(n)=-77
 ;west seating block / hall wall
 n=22 : blockType(n)=2
 blockX1#(n)=-615 : blockX2#(n)=-190
 blockZ1#(n)=-620 : blockZ2#(n)=620
 blockY1#(n)=0 : blockY2#(n)=300
 ;north west curtain edge
 n=23 : blockType(n)=2
 blockX1#(n)=-45 : blockX2#(n)=-12
 blockZ1#(n)=383 : blockZ2#(n)=405
 blockY1#(n)=0 : blockY2#(n)=55
 ;north east curtain edge
 n=24 : blockType(n)=2
 blockX1#(n)=12 : blockX2#(n)=45
 blockZ1#(n)=383 : blockZ2#(n)=405
 blockY1#(n)=0 : blockY2#(n)=55
 ;south west curtain edge
 n=25 : blockType(n)=2
 blockX1#(n)=-45 : blockX2#(n)=-12
 blockZ1#(n)=-405 : blockZ2#(n)=-383
 blockY1#(n)=0 : blockY2#(n)=55
 ;south east curtain edge
 n=26 : blockType(n)=2
 blockX1#(n)=12 : blockX2#(n)=45
 blockZ1#(n)=-405 : blockZ2#(n)=-383
 blockY1#(n)=0 : blockY2#(n)=55
 ;north west tunnel wall
 n=27 : blockType(n)=2
 blockX1#(n)=-615 : blockX2#(n)=-32
 blockZ1#(n)=388 : blockZ2#(n)=620
 blockY1#(n)=0 : blockY2#(n)=300
 ;north east tunnel wall
 n=28 : blockType(n)=2
 blockX1#(n)=32 : blockX2#(n)=315
 blockZ1#(n)=388 : blockZ2#(n)=620
 blockY1#(n)=0 : blockY2#(n)=300
 ;south west tunnel wall
 n=29 : blockType(n)=2
 blockX1#(n)=-615 : blockX2#(n)=-32
 blockZ1#(n)=-620 : blockZ2#(n)=-388
 blockY1#(n)=0 : blockY2#(n)=300
 ;south east tunnel wall
 n=30 : blockType(n)=2
 blockX1#(n)=32 : blockX2#(n)=315
 blockZ1#(n)=-620 : blockZ2#(n)=-388
 blockY1#(n)=0 : blockY2#(n)=300
 ;north east backstage wall
 n=31 : blockType(n)=2
 blockX1#(n)=-265 : blockX2#(n)=-235
 blockZ1#(n)=590 : blockZ2#(n)=910
 blockY1#(n)=0 : blockY2#(n)=105
 ;north backstage wall
 n=32 : blockType(n)=2
 blockX1#(n)=-265 : blockX2#(n)=265
 blockZ1#(n)=880 : blockZ2#(n)=910
 blockY1#(n)=0 : blockY2#(n)=105
 ;north west backstage wall
 n=33 : blockType(n)=2
 blockX1#(n)=235 : blockX2#(n)=265
 blockZ1#(n)=590 : blockZ2#(n)=910
 blockY1#(n)=0 : blockY2#(n)=105
 ;south east backstage wall
 n=34 : blockType(n)=2
 blockX1#(n)=-265 : blockX2#(n)=-142
 blockZ1#(n)=-910 : blockZ2#(n)=-590
 blockY1#(n)=0 : blockY2#(n)=105
 ;south backstage wall
 n=35 : blockType(n)=2
 blockX1#(n)=-265 : blockX2#(n)=265
 blockZ1#(n)=-910 : blockZ2#(n)=-792 
 blockY1#(n)=0 : blockY2#(n)=105
 ;south west backstage wall
 n=36 : blockType(n)=2
 blockX1#(n)=142 : blockX2#(n)=265
 blockZ1#(n)=-910 : blockZ2#(n)=-590
 blockY1#(n)=0 : blockY2#(n)=105
If optDetail>0
 ;north west desk
 n=37 : blockType(n)=2
 blockX1#(n)=-140 : blockX2#(n)=-94
 blockZ1#(n)=107 : blockZ2#(n)=140
 blockY1#(n)=0 : blockY2#(n)=18
 ;south east table
 n=38 : blockType(n)=1
 blockX1#(n)=95 : blockX2#(n)=140
 blockZ1#(n)=-140 : blockZ2#(n)=-108
 blockY1#(n)=0 : blockY2#(n)=18
EndIf
 ;toilet cubicles
 n=39 : blockType(n)=2
 blockX1#(n)=-250 : blockX2#(n)=-172
 blockZ1#(n)=610 : blockZ2#(n)=726
 blockY1#(n)=0 : blockY2#(n)=51
If optDetail>0
 ;toilet plant
 n=40 : blockType(n)=2
 blockX1#(n)=-250 : blockX2#(n)=-216
 blockZ1#(n)=726 : blockZ2#(n)=745
 blockY1#(n)=0 : blockY2#(n)=12
 ;locker room trashcan
 n=41 : blockType(n)=2
 blockX1#(n)=-250 : blockX2#(n)=-219
 blockZ1#(n)=864 : blockZ2#(n)=890
 blockY1#(n)=0 : blockY2#(n)=22
 ;north lockers
 n=42 : blockType(n)=2
 blockX1#(n)=86 : blockX2#(n)=250
 blockZ1#(n)=865 : blockZ2#(n)=890
 blockY1#(n)=0 : blockY2#(n)=40
 ;north east lockers
 n=43 : blockType(n)=2
 blockX1#(n)=220 : blockX2#(n)=250
 blockZ1#(n)=827 : blockZ2#(n)=890
 blockY1#(n)=0 : blockY2#(n)=18
 ;locker room chairs
 n=44 : blockType(n)=1
 blockX1#(n)=226 : blockX2#(n)=250
 blockZ1#(n)=759 : blockZ2#(n)=890
 blockY1#(n)=0 : blockY2#(n)=20
 ;south east lockers
 n=45 : blockType(n)=2
 blockX1#(n)=222 : blockX2#(n)=250
 blockZ1#(n)=610 : blockZ2#(n)=750
 blockY1#(n)=0 : blockY2#(n)=40
 ;south lockers
 n=46 : blockType(n)=2
 blockX1#(n)=183 : blockX2#(n)=250
 blockZ1#(n)=610 : blockZ2#(n)=636
 blockY1#(n)=0 : blockY2#(n)=18
 ;north west lounge plant
 n=47 : blockType(n)=2
 blockX1#(n)=-150 : blockX2#(n)=-124
 blockZ1#(n)=-634 : blockZ2#(n)=-610
 blockY1#(n)=0 : blockY2#(n)=12
 ;north east lounge plant
 n=48 : blockType(n)=2
 blockX1#(n)=126 : blockX2#(n)=150
 blockZ1#(n)=-634 : blockZ2#(n)=-610
 blockY1#(n)=0 : blockY2#(n)=12
 ;south west sofa
 n=49 : blockType(n)=2
 blockX1#(n)=-150 : blockX2#(n)=-120
 blockZ1#(n)=-800 : blockZ2#(n)=-698
 blockY1#(n)=0 : blockY2#(n)=23
 ;south sofa
 n=50 : blockType(n)=2
 blockX1#(n)=-150 : blockX2#(n)=-51
 blockZ1#(n)=-800 : blockZ2#(n)=-768
 blockY1#(n)=0 : blockY2#(n)=23
 ;bookshelf plant
 n=51 : blockType(n)=2
 blockX1#(n)=8 : blockX2#(n)=35
 blockZ1#(n)=-800 : blockZ2#(n)=-773
 blockY1#(n)=0 : blockY2#(n)=12
 ;south bookshelf
 n=52 : blockType(n)=2
 blockX1#(n)=27 : blockX2#(n)=150
 blockZ1#(n)=-800 : blockZ2#(n)=-780
 blockY1#(n)=0 : blockY2#(n)=43
 ;south east bookshelf
 n=53 : blockType(n)=2
 blockX1#(n)=131 : blockX2#(n)=150
 blockZ1#(n)=-800 : blockZ2#(n)=-675
 blockY1#(n)=0 : blockY2#(n)=43
EndIf
End Function

;--------------------------------------------------------------------
;//////////////////////////// ROPES /////////////////////////////////
;--------------------------------------------------------------------
;LOAD ROPES
Function LoadRopes()
 For cyc=1 To 4
  ;generate model
  rope(cyc)=LoadAnimMesh("World/Ring/Ropes/Ropes.3ds")
  ;animations
  ropeSeq(cyc,0)=ExtractAnimSeq(rope(cyc),0,0,0) ;static
  ropeSeq(cyc,1)=ExtractAnimSeq(rope(cyc),165,210,0) ;mild shake (left)
  ropeSeq(cyc,2)=ExtractAnimSeq(rope(cyc),389,430,0) ;mild shake (middle)
  ropeSeq(cyc,3)=ExtractAnimSeq(rope(cyc),275,320,0) ;mild shake (right)
  ropeSeq(cyc,4)=ExtractAnimSeq(rope(cyc),55,100,0) ;mild shake (all)
  ropeSeq(cyc,11)=ExtractAnimSeq(rope(cyc),110,210,0) ;big shake (left)
  ropeSeq(cyc,12)=ExtractAnimSeq(rope(cyc),330,430,0) ;big shake (middle)
  ropeSeq(cyc,13)=ExtractAnimSeq(rope(cyc),220,320,0) ;big shake (right)
  ropeSeq(cyc,14)=ExtractAnimSeq(rope(cyc),0,100,0) ;big shake (all)
  ropeSeq(cyc,21)=ExtractAnimSeq(rope(cyc),440,540,0) ;entrance shake (left)
  ropeSeq(cyc,22)=ExtractAnimSeq(rope(cyc),660,760,0) ;entrance shake (middle)
  ropeSeq(cyc,23)=ExtractAnimSeq(rope(cyc),550,650,0) ;entrance shake (right)
  ropeAnim(cyc)=0 : ropeAnimTim(cyc)=0
  ;get rope textures
  If arenaRopes=<8 Then ropeA=tRope(arenaRopes) : ropeB=tRope(arenaRopes) : ropeC=tRope(arenaRopes) : ropeD=tRope(arenaRopes)
  If arenaRopes=9 Then ropeA=tRope(2) : ropeB=tRope(1) : ropeC=tRope(2) : ropeD=tRope(1) ;black & white
  If arenaRopes=10 Then ropeA=tRope(3) : ropeB=tRope(1) : ropeC=tRope(4) : ropeD=tRope(1) ;american
  If arenaRopes=11 Then ropeA=tRope(2) : ropeB=tRope(3) : ropeC=tRope(7) : ropeD=tRope(6) ;flames
  If arenaRopes=12 Then ropeA=tRope(3) : ropeB=tRope(1) : ropeC=tRope(5) : ropeD=tRope(2) ;latino
  If arenaRopes=13 Then ropeA=tRope(5) : ropeB=tRope(1) : ropeC=tRope(7) : ropeD=tRope(6) ;irish
  If arenaRopes=14 Then ropeA=tRope(4) : ropeB=tRope(1) : ropeC=tRope(3) : ropeD=tRope(1) ;british
  If arenaRopes=15 Then ropeA=tRope(4) : ropeB=tRope(1) : ropeC=tRope(4) : ropeD=tRope(2) ;scottish
  If arenaRopes=16 Then ropeA=tRope(3) : ropeB=tRope(1) : ropeC=tRope(3) : ropeD=tRope(1) ;canadian
  ;apply rope colours
  For count=1 To 3
   EntityTexture FindChild(rope(cyc),"Top0"+count),ropeA
   EntityTexture FindChild(rope(cyc),"Mid0"+count),ropeB
   EntityTexture FindChild(rope(cyc),"Lower0"+count),ropeC
   EntityTexture FindChild(rope(cyc),"Bottom0"+count),ropeD
  Next
  For count=1 To 2
   If arenaPads=1 Or arenaPads=3 Then EntityTexture FindChild(rope(cyc),"Binder0"+count),tBinder(1)
   If arenaPads=2 Or arenaPads=4 Then EntityTexture FindChild(rope(cyc),"Binder0"+count),tBinder(2)
  Next
 Next
 ;position sides
 PositionEntity rope(1),0,0,73 : RotateEntity rope(1),0,0,0
 PositionEntity rope(2),73,0,0 : RotateEntity rope(2),0,270,0
 PositionEntity rope(3),0,0,-73 : RotateEntity rope(3),0,180,0
 PositionEntity rope(4),-73,0,0 : RotateEntity rope(4),0,90,0
End Function

;ROPE CYCLE
Function RopeCycle()
 For cyc=1 To 4
  ;stop
  If ropeAnim(cyc)=0
   If ropeAnimTim(cyc)=0 Then Animate rope(cyc),3,0,ropeSeq(cyc,0),30
  EndIf
  ;mild shakes
  If ropeAnim(cyc)=>1 And ropeAnim(cyc)=<9
   If ropeAnimTim(cyc)=0 Then Animate rope(cyc),3,Rnd(0.5,1.0),ropeSeq(cyc,ropeAnim(cyc)),10
   randy=Rnd(0,100)
   If (randy=0 And ropeAnimTim(cyc)>10) Or ropeAnimTim(cyc)>100
    ropeAnim(cyc)=0 : ropeAnimTim(cyc)=-1
   EndIf
  EndIf
  ;big shakes
  If ropeAnim(cyc)=>11 And ropeAnim(cyc)=<19
   If ropeAnimTim(cyc)=0 Then Animate rope(cyc),3,Rnd(0.5,1.0),ropeSeq(cyc,ropeAnim(cyc)),10
   randy=Rnd(0,200)
   If (randy=0 And ropeAnimTim(cyc)>20) Or ropeAnimTim(cyc)>200
    ropeAnim(cyc)=0 : ropeAnimTim(cyc)=-1
   EndIf
  EndIf
  ;entrance shakes
  If ropeAnim(cyc)=>21 And ropeAnim(cyc)=<29
   If ropeAnimTim(cyc)=0 Then Animate rope(cyc),3,1.0,ropeSeq(cyc,ropeAnim(cyc)),10
   If ropeAnimTim(cyc)>100 Then ropeAnim(cyc)=ropeAnim(cyc)-20 : ropeAnimTim(cyc)=-1
  EndIf
  ;increment
  ropeAnimTim(cyc)=ropeAnimTim(cyc)+1
 Next
End Function

;FIND ROPE SEGMENT
Function RopeSegment(cyc,x#,z#)
 value=2
 ;north matches
 If cyc=1
  If x#=<-25 Then value=1
  If x#=>25 Then value=3
 EndIf
 ;east matches
 If cyc=2
  If z#=<-25 Then value=3
  If z#=>25 Then value=1
 EndIf
 ;south matches
 If cyc=3
  If x#=<-25 Then value=3
  If x#=>25 Then value=1
 EndIf
 ;west matches
 If cyc=4
  If z#=<-25 Then value=1
  If z#=>25 Then value=3
 EndIf
 Return value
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
 If matchLocation=1 Then camX#=0 : camY#=60 : camZ#=880 : camPivZ#=760
 If matchLocation=2 Then camX#=-20 : camY#=50 : camZ#=-790 : camPivZ#=-695 
 If screenAgenda=11 Then camX#=110 : camY#=25 : camZ#=-80
 camTX#=camX# : camTY#=camY# : camTZ#=camZ#
 PositionEntity cam,camX#,camY#,camZ# 
 GetCamera(optDefaultCam)
 camFoc=0
 ;pivot
 dummy=CreatePivot()
 camPivot=CreatePivot() 
 PositionEntity camPivot,camPivX#,camPivY#,camPivZ#
 ;fog effect
 CameraRange cam,1,2000
 If arenaAtmos>0
  CameraFogMode cam,1
  If arenaType=1 Then CameraFogRange cam,250,1000
  If arenaType=2 Then CameraFogRange cam,375,1250
  If arenaType=3 Then CameraFogRange cam,500,1500
  If arenaAtmos=1 Then CameraFogColor cam,0,0,0 ;black
  If arenaAtmos=2 Then CameraFogColor cam,200,200,200 ;white
  If arenaAtmos=3 Then CameraFogColor cam,160,130,100 ;cream
  If arenaAtmos=4 Then CameraFogColor cam,200,200,240 ;daylight 
  If arenaAtmos=5 Then CameraFogColor cam,100,90,120 ;purple
  If arenaAtmos=6 Then CameraFogColor cam,100,50,50 ;red
  If arenaAtmos=7 Then CameraFogColor cam,50,100,50 ;green
  If arenaAtmos=8 Then CameraFogColor cam,50,50,100 ;blue
  If arenaAtmos=9 Then CameraFogColor cam,Rnd(0,255),Rnd(0,255),Rnd(0,255) ;random
 EndIf
 ;3D listener
 range#=0.02
 camListener=CreateListener(cam,range#,range#,range#)
 ;lighting
 LoadLighting()
 arenaLight=1
 ambR#=0 : ambG#=0 : ambB#=0
 If arenaType=3 Or matchLocation>0
  ambR#=220 : ambG#=210 : ambB#=200
  lightR#=250 : lightG#=230 : lightB#=150
 EndIf
 ;initiate crowd
 LoopSound sCrowd(1)
 chCrowd=EmitSound(sCrowd(1),cam)
 crowdVol#=0.5 : crowdVolTarget#=crowdVol#
 crowdPitch#=44100 : crowdPitchTarget#=crowdPitch# 
 If arenaType=1 Then attendance#=20+PercentOf#(40,arenaAttendance)
 If arenaType=>2 Then attendance#=25+PercentOf#(75,arenaAttendance)
 If arenaCrowd=0 Then attendance#=0
 ChannelVolume chCrowd,PercentOf#(crowdVol#,attendance#)
 ChannelPitch chCrowd,crowdPitch#
 ;add background noise
 If arenaPreset=<24 Then sAtmos=LoadSound("Sound/Crowd/Atmosphere.wav")
 If arenaPreset=25 Then sAtmos=LoadSound("Sound/Crowd/City.wav") 
 If arenaPreset=26 Then sAtmos=LoadSound("Sound/Crowd/Beach.wav") 
 LoopSound sAtmos
 chAtmos=EmitSound(sAtmos,cam)
 ChannelVolume chAtmos,0.5
End Function

;LOAD LIGHTING
Function LoadLighting()
 ;load light entities
 lightPivot=CreatePivot()
 no_lights=3
 ;main ring light
 light(1)=CreateLight(3)
 PositionEntity light(1),Rnd(-100,100),100,Rnd(-100,100)
 PositionEntity lightPivot,Rnd(-100,100),20,Rnd(-100,100)
 PointEntity light(1),lightPivot
 ;north backstage light
 light(2)=CreateLight(3)
 PositionEntity light(2),Rnd(-230,230),100,Rnd(645,860)
 PositionEntity lightPivot,Rnd(-230,230),5,Rnd(645,860)
 PointEntity light(2),lightPivot
 ;south backstage light
 light(3)=CreateLight(3)
 PositionEntity light(3),Rnd(-150,150),75,Rnd(645,800)
 PositionEntity lightPivot,Rnd(-150,150),5,Rnd(645,800)
 PointEntity light(3),lightPivot
End Function

;MANAGE ATMOSPHERE
Function ManageAtmos()
 ;outdoor override
 If arenaType=3 Then arenaLight=1
 ;darkness
 If arenaLight=0
  ambTR#=20 : ambTG#=20 : ambTB#=30
  lightTR#=10 : lightTG#=10 : lightTB#=10
 EndIf
 ;main light
 If arenaLight=1
  ambTR#=220 : ambTG#=210 : ambTB#=200
  lightTR#=250 : lightTG#=230 : lightTB#=150
 EndIf
 ;multi-coloured (dark)
 If arenaLight=2 Or arenaLight=3
  If arenaLight=3 Then randy=Rnd(0,10) Else randy=Rnd(0,50)
  If randy=0 Then ambTR#=Rnd(0,100) : ambTG#=Rnd(0,100) : ambTB#=Rnd(0,100)
  If randy=1 Then lightTR#=Rnd(0,100) : lightTG#=Rnd(0,100) : lightTB#=Rnd(0,100) 
  If arenaLight=3
   ambR#=ambTR# : ambG#=ambTG# : ambB#=ambTB#
   lightR#=lightTR# : lightG#=lightTG# : lightB#=lightTB#
  EndIf  
 EndIf
 ;multi-coloured (normal)
 If arenaLight=4 Or arenaLight=5
  If arenaLight=5 Then randy=Rnd(0,10) Else randy=Rnd(0,50)
  If randy=0 Then ambTR#=Rnd(0,255) : ambTG#=Rnd(0,255) : ambTB#=Rnd(0,255)
  If randy=1 Then lightTR#=Rnd(0,255) : lightTG#=Rnd(0,255) : lightTB#=Rnd(0,255) 
  If arenaLight=5
   ambR#=ambTR# : ambG#=ambTG# : ambB#=ambTB#
   lightR#=lightTR# : lightG#=lightTG# : lightB#=lightTB#
  EndIf  
 EndIf
 ;red
 If arenaLight=6
  randy=Rnd(0,50)
  If randy=0 Then ambTR#=Rnd(100,255) : ambTG#=Rnd(0,100) : ambTB#=Rnd(0,100)
  If randy=1 Then lightTR#=Rnd(100,255) : lightTG#=Rnd(0,100) : lightTB#=Rnd(0,100)
 EndIf
 ;green
 If arenaLight=7
  randy=Rnd(0,50)
  If randy=0 Then ambTR#=Rnd(0,100) : ambTG#=Rnd(100,255) : ambTB#=Rnd(0,100)
  If randy=1 Then lightTR#=Rnd(0,100) : lightTG#=Rnd(100,255) : lightTB#=Rnd(0,100)
 EndIf
 ;blue
 If arenaLight=8
  randy=Rnd(0,50)
  If randy=0 Then ambTR#=Rnd(0,100) : ambTG#=Rnd(0,100) : ambTB#=Rnd(100,255)
  If randy=1 Then lightTR#=Rnd(0,100) : lightTG#=Rnd(0,100) : lightTB#=Rnd(100,255)
 EndIf
 ;pink
 If arenaLight=9
  randy=Rnd(0,50)
  If randy=0 Then ambTR#=255 : ambTG#=Rnd(0,255) : ambTB#=255
  If randy=1 Then lightTR#=255 : lightTG#=Rnd(0,255) : lightTB#=255
 EndIf
 ;gold
 If arenaLight=10
  randy=Rnd(0,50)
  If randy=0 Then ambTR#=255 : ambTG#=Rnd(150,255) : ambTB#=Rnd(0,150)
  If randy=1 Then lightTR#=255 : lightTG#=Rnd(150,255) : lightTB#=Rnd(0,100)
 EndIf
 ;dark light
 If arenaLight=11
  ambTR#=20 : ambTG#=20 : ambTB#=30
  randy=Rnd(0,50)
  If randy=1 Then lightTR#=Rnd(0,255) : lightTG#=Rnd(0,255) : lightTB#=Rnd(0,255) 
 EndIf
 ;flashing lights
 If arenaLight=>2
  randy=Rnd(0,50)
  If randy=0
   PositionEntity light(1),Rnd(-100,100),100,Rnd(-100,100)
   PositionEntity lightPivot,Rnd(-100,100),20,Rnd(-100,100)
   PointEntity light(1),lightPivot
  EndIf
 EndIf
 ;apply ambience
 changer#=1.0
 If matchState=1 Then changer#=2.5
 If gotim<0 Then changer#=0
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
 For count=1 To no_lights
  LightColor light(count),lightR#,lightG#,lightB#
  ;EntityColor FindChild(world,"Bulb"+Dig$(count,10)),lightR#,lightG#,lightB#
 Next
 If matchState=0 And screenAgenda=11 Then PointEntity light(1),FindChild(world,"Trophy")
End Function

;--------------------------------------------------------------------
;//////////////////// CAMERA OPERATIONS /////////////////////////////
;--------------------------------------------------------------------
Function Camera()
 ;store old position
 camOldX#=camX#
 camOldY#=camY#
 camOldZ#=camZ#
 If camType<>camOldType Then camAccel=0
 camOldType=camType
 ;SELECTION PROCESS
 ;display timer
 camTim=camTim-1
 If camTim<0 Then camTim=0 
 ;browse presets
 For count=1 To 10
  If KeyDown(count+1) And camShortCut(count)>0 And keytim=0
   PlaySound sCamera : keytim=15 : camTim=200 : camOldType=-1
   If camType=camShortCut(count)
    camOption=camOption+1
   Else
    camType=camShortCut(count)
   EndIf
  EndIf
 Next
 ;trigger manual
 ;If KeyDown(21) And CamConflict(21)=0 Then camType=0 : camTim=100
 ;If KeyDown(23) And CamConflict(23)=0 Then camType=0 : camTim=100
 ;For count=35 To 38
  ;If KeyDown(count) And CamConflict(count)=0 Then camType=0 : camTim=100
 ;Next
 If screen=50
  camMouseX#=MouseXSpeed()/2
  camMouseY#=-(MouseYSpeed()/2)
  If (camMouseX#<>0 Or camMouseY#<>0) And matchState=>1 Then camType=0 : camTim=100
  MoveMouse rX#(400),rY#(300)
 EndIf
 ;ESTABLISH FOCUS
 ;appropriate target
 If screen=50
  camFoc=0
  If matchLocation>0 Or screenAgenda=10
   If matchState=0 And matchPlayer>0 And matchMulti=0 Then camFoc=matchPlayer : camType=12
  EndIf
  If matchState=1 And matchEnter>0 Then camFoc=matchEnter
  If matchState=2
   For cyc=1 To 2
    If Grounded(cyc) And Grounded(pRival(cyc))=0 Then camFoc=cyc
    If matchCountOuts>0 And InsideRing(pX#(cyc),pZ#(cyc),0)=0 And InsideRing(pX#(pRival(cyc)),pZ#(pRival(cyc)),0) And Grounded(pRival(cyc))=0 Then camFoc=cyc
    If cyc=matchPlayer And matchMulti=0 And InProximity(cyc,pRival(cyc),100)=0
     If InsideRing(pX#(1),pZ#(1),0)=0 Or InsideRing(pX#(2),pZ#(2),0)=0 Then camFoc=cyc
    EndIf
   Next
  EndIf 
  If matchState=3
   If pControl(1)>0 And pControl(2)=0 Then camFoc=1
   If pControl(2)>0 And pControl(1)=0 Then camFoc=2
  EndIf
  If matchState=5 And matchReferee>0 Then camFoc=matchReferee : camType=10
  If matchState=4 And matchWinner>0 Then camFoc=matchWinner
  If matchState=4 And matchTim>500
   If matchPlayer>0 And matchMulti=0 Then camFoc=matchPlayer
   If pConcussed(1)>0 Then camFoc=1
   If pConcussed(2)>0 Then camFoc=2
   If camType=12 Then camType=2 : camOption=2 : camA#=CleanAngle#(pA#(camFoc)+180)
  EndIf
 EndIf
 ;focus on character
 If camFoc>0
  camPivTX#=RealX#(camFoc) : camPivTZ#=RealZ#(camFoc) 
  camPivTY#=EyeLevel#(camFoc)
 EndIf
 ;contain all
 If camFoc=0
  camPivTX#=GetCentre#(RealX#(1),RealX#(2))
  camPivTY#=GetCentre#(EyeLevel#(1),EyeLevel#(2))
  If screen=54 Then camPivTY#=pY#(1)+24
  camPivTZ#=GetCentre#(RealZ#(1),RealZ#(2))
 EndIf
 ;camera orientation
 If screen=50
  If camFoc=0 Then camTA#=WatchAngle#(1,2)
  If camFoc>0
   If Grounded(camFoc) Or pAnim(camFoc)=36 Then camTA#=CleanAngle#(camTA#+0.2) Else camTA#=CleanAngle#(pA#(camFoc))
  EndIf 
  turner#=0.1
  If (camType=>1 And camType=<3) Or camType=12
   If camFoc>0 And Grounded(camFoc)=0 And pAnim(camFoc)<>36 Then turner#=turner#*2
  EndIf
  If camType=4 Then turner#=turner#/2
  If SatisfiedAngle(camA#,camTA#,turner#)=0 Then camA#=camA#+ReachAngle#(camA#,camTA#,turner#) Else camA#=camTA#
  camA#=CleanAngle#(camA#)
 EndIf
 ;GET TARGET POSITION
 ;manual control
 If camType=0
  camOption=1
  ;If KeyDown(36) And CamConflict(36)=0 Then MoveEntity cam,-1,0,0
  ;If KeyDown(38) And CamConflict(38)=0 Then MoveEntity cam,1,0,0
  ;If KeyDown(35) And CamConflict(35)=0 Then MoveEntity cam,0,-1,0
  ;If KeyDown(21) And CamConflict(21)=0 Then MoveEntity cam,0,1,0
  ;If KeyDown(23) And CamConflict(23)=0 Then MoveEntity cam,0,0,1
  ;If KeyDown(37) And CamConflict(37)=0 Then MoveEntity cam,0,0,-1
  If MouseDown(1) Or MouseDown(2)
   If camMouseY#>0 And ReachedCord(camX#,camZ#,camPivTX#,camPivTZ#,10) And camY#=>camPivTY#-20 And camY#=<camPivTY#+5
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
 ;low follow
 If camType=1
  If camOption>3 Then camOption=1
  PositionEntity dummy,camPivTX#,camPivTY#,camPivTZ#
  RotateEntity dummy,0,camA#,0
  If camFoc>0
   If camOption=1 Then zoom#=55
   If camOption=2 Then zoom#=75
   If camOption=3 Then zoom#=95
   If pAnim(camFoc)=11 Then zoom#=zoom#+(zoom#/4)
   If pAnim(camFoc)=12 Then zoom#=zoom#+(zoom#/2)
  Else
   distance#=GetDistance#(RealX#(1),RealZ#(1),RealX#(2),RealZ#(2))
   If distance#<30 Then distance#=30
   If camOption=1 Then zoom#=distance#+(distance#/2)
   If camOption=2 Then zoom#=distance#*2 
   If camOption=3 Then zoom#=distance#*4 
  EndIf
  If ZoomViable(camFoc) Then zoom#=zoom#/2
  If zoom#>200 Then zoom#=200
  MoveEntity dummy,0,-(zoom#/10),-zoom#
  camTX#=EntityX(dummy) : camTY#=EntityY(dummy) : camTZ#=EntityZ(dummy) 
 EndIf 
 ;level follow
 If camType=2
  If camOption>3 Then camOption=1
  PositionEntity dummy,camPivTX#,camPivTY#,camPivTZ#
  RotateEntity dummy,0,camA#,0
  If camFoc>0
   If camOption=1 Then zoom#=55
   If camOption=2 Then zoom#=75
   If camOption=3 Then zoom#=95
   If pAnim(camFoc)=11 Then zoom#=zoom#+(zoom#/4)
   If pAnim(camFoc)=12 Then zoom#=zoom#+(zoom#/2)
  Else
   distance#=GetDistance#(RealX#(1),RealZ#(1),RealX#(2),RealZ#(2))
   If distance#<40 Then distance#=40
   If camOption=1 Then zoom#=distance#+(distance#/2)
   If camOption=2 Then zoom#=distance#*2 
   If camOption=3 Then zoom#=distance#*4 
  EndIf
  If zoom#>200 Then zoom#=200
  If ZoomViable(camFoc) Then zoom#=zoom#/2
  MoveEntity dummy,0,zoom#/4,-zoom#
  camTX#=EntityX(dummy) : camTY#=EntityY(dummy) : camTZ#=EntityZ(dummy) 
 EndIf 
 ;high follow
 If camType=3
  If camOption>3 Then camOption=1
  PositionEntity dummy,camPivTX#,camPivTY#,camPivTZ#
  RotateEntity dummy,0,camA#,0
  If camFoc>0
   If camOption=1 Then zoom#=55
   If camOption=2 Then zoom#=75
   If camOption=3 Then zoom#=95
   If pAnim(camFoc)=11 Then zoom#=zoom#+(zoom#/4)
   If pAnim(camFoc)=12 Then zoom#=zoom#+(zoom#/2)
  Else
   distance#=GetDistance#(RealX#(1),RealZ#(1),RealX#(2),RealZ#(2))
   If distance#<30 Then distance#=30
   If camOption=1 Then zoom#=distance#+(distance#/2)
   If camOption=2 Then zoom#=distance#*2 
   If camOption=3 Then zoom#=distance#*4 
  EndIf
  If zoom#>200 Then zoom#=200 
  If ZoomViable(camFoc) Then zoom#=zoom#/2
  MoveEntity dummy,0,zoom#/2,-zoom#
  camTX#=EntityX(dummy) : camTY#=EntityY(dummy) : camTZ#=EntityZ(dummy) 
 EndIf 
 ;bird's eye
 If camType=4
  If camOption>3 Then camOption=1
  PositionEntity dummy,camPivTX#,camPivTY#,camPivTZ#
  RotateEntity dummy,0,camA#,0
  distance#=GetDistance#(RealX#(1),RealZ#(1),RealX#(2),RealZ#(2))
  If distance#<30 Or camFoc>0 Then distance#=30
  If camOption=1 Then zoom#=distance#*2
  If camOption=2 Then zoom#=distance#*3 
  If camOption=3 Then zoom#=distance#*4 
  If camOption=2 And zoom#<120 Then zoom#=120
  If camOption=3 And zoom#<150 Then zoom#=150
  If ZoomViable(camFoc) Then zoom#=zoom#/2
  MoveEntity dummy,0,zoom#,-(zoom#/10)
  camTX#=EntityX(dummy) : camTY#=EntityY(dummy) : camTZ#=EntityZ(dummy) 
 EndIf 
 ;static distant 
 If camType=5
  If camOption>9 Then camOption=1
  If camOption=1 Then camTX#=0 : camTY#=110 : camTZ#=200 
  If camOption=2 Then camTX#=175 : camTY#=110 : camTZ#=175
  If camOption=3 Then camTX#=200 : camTY#=110 : camTZ#=0 
  If camOption=4 Then camTX#=175 : camTY#=110 : camTZ#=-175 
  If camOption=5 Then camTX#=0 : camTY#=110 : camTZ#=-200 
  If camOption=6 Then camTX#=-175 : camTY#=110 : camTZ#=-175 
  If camOption=7 Then camTX#=-200 : camTY#=110 : camTZ#=0 
  If camOption=8 Then camTX#=-175 : camTY#=110 : camTZ#=175
  If camOption=9 Then camTX#=0 : camTY#=140 : camTZ#=0 
 EndIf
 ;fan perspective
 If camType=6
  If camOption>6 Then camOption=1
  If camOption=1 Then camTX#=80 : camTY#=45 : camTZ#=200 
  If camOption=2 Then camTX#=225 : camTY#=45 : camTZ#=0 
  If camOption=3 Then camTX#=80 : camTY#=45 : camTZ#=-200 
  If camOption=4 Then camTX#=-80 : camTY#=45 : camTZ#=-200 
  If camOption=5 Then camTX#=-225 : camTY#=45 : camTZ#=0 
  If camOption=6 Then camTX#=-80 : camTY#=45 : camTZ#=200 
 EndIf 
 ;corner perspective
 If camType=7
  If camOption>4 Then camOption=1
  If camOption=1 Then camTX#=75 : camTY#=56 : camTZ#=75 
  If camOption=2 Then camTX#=75 : camTY#=56 : camTZ#=-75 
  If camOption=3 Then camTX#=-75 : camTY#=56 : camTZ#=-75
  If camOption=4 Then camTX#=-75 : camTY#=56 : camTZ#=75 
 EndIf 
 ;cut-scene head shot
 If camType=10 And camFoc>0
  camOption=1
  PositionEntity dummy,camPivTX#,camPivTY#,camPivTZ#
  RotateEntity dummy,0,pA#(camFoc),0
  swing=0
  If screen=52 Or screen=53 Or screen=56
   If camFoc=2 Or camFoc=3 Then swing=-15 Else swing=15
  EndIf
  If screen=54
   If camFoc=2 Then swing=15 Else swing=-15
  EndIf
  If screen=55
   swing=0
   If camFoc=1 Or camFoc=4 Then swing=-15
   If camFoc=2 Or camFoc=5 Then swing=15
  EndIf
  MoveEntity dummy,swing,5,35
  camTX#=EntityX(dummy) : camTY#=EntityY(dummy) : camTZ#=EntityZ(dummy) 
 EndIf
 ;spontaneous
 If camType=11
  camOption=1
  randy=Rnd(0,750)
  If randy=<1 Or gotim=0 Or camType<>camOldType Or camFoc<>camOldFoc Or matchState<>matchOldState
   camTX#=camPivTX# : camTY#=camPivTY# : camTZ#=camPivTZ#
  EndIf
  range#=GetDistance#(RealX#(1),RealZ#(1),RealX#(2),RealZ#(2))
  If range#<50 Then range#=50
  If camFoc>0 Then range#=30
  If range#>150 Then range#=150
  While camTX#>camPivTX#-range# And camTX#<camPivTX#+range# And camTZ#>camPivTZ#-range# And camTZ#<camPivTZ#+range# And camTY#<camPivTY#+60
   camTX#=camPivTX#+Rnd(-(range#-50),range#+50)
   randy=Rnd(0,1) 
   If randy=0 Then camTY#=camPivTY#+Rnd(-20,60) Else camTY#=camPivTY#+Rnd(-20,100) 
   camTZ#=camPivTZ#+Rnd(-(range#-50),range#+50)
   randy=Rnd(0,2)
   If randy=<1 Or (matchState=1 And matchEnter=camFoc And pOutTim(matchEnter)<2)
    camTX#=camPivTX#+Rnd(-(range#-5),range#+5)
    camTZ#=camPivTZ#+Rnd(-(range#-5),range#+5)
    camTY#=camPivTY#+Rnd(-10,30)
   EndIf
  Wend
  If matchState=1 And (camTZ#>200 Or camTZ#<-200)
   If camTX#<-30 Then camTX#=-30 
   If camTX#>30 Then camTX#=30 
  EndIf
 EndIf
 ;in-game head shot
 If camType=12 And camFoc>0
  camOption=1
  PositionEntity dummy,camPivTX#,camPivTY#,camPivTZ#
  RotateEntity dummy,0,camA#,0
  zoom#=50
  If pAnim(camFoc)=11 Then zoom#=zoom#+(zoom#/4)
  If pAnim(camFoc)=12 Then zoom#=zoom#+(zoom#/2)
  MoveEntity dummy,0,5,zoom#
  camTX#=EntityX(dummy) : camTY#=EntityY(dummy) : camTZ#=EntityZ(dummy) 
 EndIf
 ;intro override
 If matchState=0 And matchLocation=0 And screenAgenda<>10
  camTX#=0 : camTY#=50 : camTZ#=0
  If screenAgenda=11 Then camTX#=0 : camTY#=100 : camTZ#=100
 EndIf
 ;entrance protection
 If matchState=1 And matchLocation=0 And matchEnter>0 And pOutTim(matchEnter)=0
  If camTZ#>380 Then camTZ#=380
  If camTZ#<-380 Then camTZ#=-380
 EndIf
 ;training override
 If screen=54
  If trainStage=1 Then camTX#=pX#(1)-20 : camTY#=30 : camTZ#=pZ#(1)-65
  If trainStage=2
   camTX#=pX#(1)-55 : camTY#=30 : camTZ#=pZ#(1)-55
   If trainCourse=5 Then camTX#=pX#(1)-20 : camTZ#=pZ#(1)-65
  EndIf
 EndIf
 ;press conference override
 If screen=55 And negStage=5 And negTim>1000
  camTX#=-110 : camTY#=90 : camTZ#=-150
 EndIf
 ;ADJUST TARGETS
 ;focus on fallen boxer's head
 If screen=50 And camFoc>0 And Grounded(camFoc)
  camPivTX#=EntityX(FindChild(p(camFoc),"Head"),1) 
  camPivTY#=EntityY(FindChild(p(camFoc),"Head"),1)
  camPivTZ#=EntityZ(FindChild(p(camFoc),"Head"),1)
 EndIf
 If screen=50 And camType>0 And (pOutTim(camFoc)>1 Or matchState=>2)
  ;dip under tunnel
  If InsideTunnel(camX#,camZ#) Or InsideTunnel(camTX#,camTZ#) Or InsideTunnel(camPivTX#,camPivTZ#) Or (camZ#<392 And camPivTZ#>610) Or (camZ#>610 And camPivTZ#<392) Or (camZ#>-392 And camPivTZ#<-610) Or (camZ#<-610 And camPivTZ#>-392)
   If camPivTY#>30 Then camPivTY#=30
   If camTY#>45 Then camTY#=45
  EndIf
  ;follow behind curtain
  If camPivTZ#>400 And camTZ#<400 Then camTZ#=400
  If camPivTZ#<390 And camTZ#>390 Then camTZ#=390
  If camPivTZ#<-400 And camTZ#>-400 Then camTZ#=-400
  If camPivTZ#>-390 And camTZ#<-390 Then camTZ#=-390
  ;follow into tunnel/backstage
  If camPivTZ#>615 And camTZ#<615 Then camTZ#=615
  If camPivTZ#<605 And camTZ#>605 Then camTZ#=605
  If camPivTZ#<-615 And camTZ#>-615 Then camTZ#=-615
  If camPivTZ#>-605 And camTZ#<-605 Then camTZ#=-605
  ;get through tunnel
  If (camZ#>610 And camTZ#<610) Or (camZ#<610 And camTZ#>610) Or (camZ#>-610 And camTZ#<-610) Or (camZ#<-610 And camTZ#>-610)
   If camTX#<-20 Then camTX#=-20
   If camTX#>20 Then camTX#=20
  EndIf 
  ;get through curtain
  If (camZ#>394 And camTZ#<394) Or (camZ#<394 And camTZ#>394) Or (camZ#>-394 And camTZ#<-394) Or (camZ#<-394 And camTZ#>-394)
   If camTX#<-5 Then camTX#=-5
   If camTX#>5 Then camTX#=5
  EndIf
 EndIf
 ;intro arena scan
 If matchState=0 And matchLocation=0 And screenAgenda<>10
  PositionEntity dummy,camX#,camY#,camZ#
  RotateEntity dummy,0,180+matchTim,0
  MoveEntity dummy,0,0,200
  camPivTX#=EntityX(dummy) : camPivTY#=EntityY(dummy) : camPivTZ#=EntityZ(dummy)
 EndIf
 ;PURSUE TARGETS
 If camType<>camOldType Then camAccel=0
 camAccel=camAccel+2
 If camAccel>100 Then camAccel=100
 If camType=11 And pOutTim(cyc)=<2 Then camAccel=100
 ;camera tracking 
 If gotim>0 
  speeder=120
  If screen=50 
   speeder=480-gotim
   If speeder<120 Then speeder=120
  EndIf
  ;If screen=50 And camType=12 Then speeder=30
  If screen=50 And camFoc>0 And camType<>11
   If pAnim(camFoc)=11 Then speeder=speeder-(speeder/4)
   If pAnim(camFoc)=12 Then speeder=speeder/2
  EndIf
  If screen=50 And camType=11 Then speeder=speeder*2
  If screen=55 And negStage=5 And negTim>1000 Then speeder=480
  GetSmoothSpeeds(camX#,camTX#,camY#,camTY#,camZ#,camTZ#,speeder)
  If camType=11
   speedX#=PercentOf#(speedX#,camAccel)
   speedY#=PercentOf#(speedY#,camAccel)
   speedZ#=PercentOf#(speedZ#,camAccel)
  EndIf
  If camX#<camTX# Then camX#=camX#+speedX#
  If camX#>camTX# Then camX#=camX#-speedX#
  If camY#<camTY# Then camY#=camY#+(speedY#/2)
  If camY#>camTY# Then camY#=camY#-(speedY#/2)
  If camZ#<camTZ# Then camZ#=camZ#+speedZ#
  If camZ#>camTZ# Then camZ#=camZ#-speedZ#
 EndIf
 ;enforce blocks
 If screen=50 And gotim>0
  For v=0 To 100
   If blockType(v)=2
    If camOldX#=>blockX1#(v) And camOldX#=<blockX2#(v) And camOldZ#=>blockZ1#(v) And camOldZ#=<blockZ2#(v)
     trapped=1
    Else
     If camX#=<blockX2#(v) And camX#=>blockX1#(v) And camZ#=<blockZ2#(v) And camZ#=>blockZ1#(v) And camY#=>blockY1#(v) And camY#=<blockY2#(v)
      If camOldX#=>blockX1#(v) And camOldX#=<blockX2#(v) Then camZ#=camOldZ#
      If camOldZ#=>blockZ1#(v) And camOldZ#=<blockZ2#(v) Then camX#=camOldX#
     EndIf
    EndIf
   EndIf
  Next
 EndIf
 ;height limits
 If camY#<wGround#+2 Then camY#=wGround#+2
 If InsideRing(camX#,camZ#,-10) And camY#<wStage#+1 Then camY#=wStage#+1
 If arenaType=1 And camY#>140 Then camY#=140
 If arenaType=>2 And camY#>300 Then camY#=300
 If camZ#>610 And camY#>95 Then camY#=95
 If camZ#<-610 And camY#>75 Then camY#=75
 If InsideTunnel(camX#,camZ#) And camY#>45
  If camOldY#=<50 Or camZ#>590 Or camZ#<-590 Or arenaType=1 Then camY#=45
 EndIf
 ;pivot tracking 
 speeder=60
 ;If screen=50 And camType=12 Then speeder=15
 If screen=50 And camFoc>0
  If pAnim(camFoc)=11 Then speeder=speeder-(speeder/3)
  If pAnim(camFoc)=12 Then speeder=speeder/3
 EndIf
 If screen>50 Then speeder=45
 GetSmoothSpeeds(camPivX#,camPivTX#,camPivY#,camPivTY#,camPivZ#,camPivTZ#,speeder)
 If camPivX#<camPivTX# Then camPivX#=camPivX#+speedX#
 If camPivX#>camPivTX# Then camPivX#=camPivX#-speedX#
 If camPivY#<camPivTY# Then camPivY#=camPivY#+speedY#
 If camPivY#>camPivTY# Then camPivY#=camPivY#-speedY#
 If camPivZ#<camPivTZ# Then camPivZ#=camPivZ#+speedZ#
 If camPivZ#>camPivTZ# Then camPivZ#=camPivZ#-speedZ#
 ;first person override
 If camType=8 
  If matchPlayer>0 Then camFoc=matchPlayer Else camFoc=1
  limb=FindChild(p(camFoc),"Head")
  PositionEntity dummy,EntityX(limb,1),EntityY(limb,1)+1,EntityZ(limb,1)
  RotateEntity dummy,EntityPitch(limb,1),EntityYaw(limb,1),EntityRoll(limb,1)
  MoveEntity dummy,0,0,1
  camX#=EntityX(dummy) : camY#=EntityY(dummy) : camZ#=EntityZ(dummy)
  If pFoc(camFoc)>0
   limb=FindChild(p(pFoc(camFoc)),"Head")
   camPivX#=EntityX(limb,1) : camPivY#=EntityY(limb,1) : camPivZ#=EntityZ(limb,1)
  Else 
   MoveEntity dummy,0,0,30 
   camPivX#=EntityX(dummy) : camPivY#=EntityY(dummy) : camPivZ#=EntityZ(dummy)
  EndIf
 EndIf
 ;opponent's view override
 If camType=9 
  If matchPlayer>0 Then camFoc=pRival(matchPlayer) Else camFoc=2
  limb=FindChild(p(camFoc),"Head")
  PositionEntity dummy,EntityX(limb,1),EntityY(limb,1)+1,EntityZ(limb,1)
  RotateEntity dummy,EntityPitch(limb,1),EntityYaw(limb,1),EntityRoll(limb,1)
  MoveEntity dummy,0,0,1
  camX#=EntityX(dummy) : camY#=EntityY(dummy) : camZ#=EntityZ(dummy)
  limb=FindChild(p(pRival(camFoc)),"Head")
  camPivX#=EntityX(limb,1) : camPivY#=EntityY(limb,1) : camPivZ#=EntityZ(limb,1)
 EndIf
 ;trophy override
 If matchState=0 And screenAgenda=11
  limb=FindChild(world,"Trophy")
  camPivX#=EntityX(limb,1) : camPivY#=EntityY(limb,1) : camPivZ#=EntityZ(limb,1)
 EndIf
 ;position & point 
 PositionEntity camPivot,camPivX#,camPivY#,camPivZ#
 PointEntity cam,camPivot
 PositionEntity cam,camX#,camY#,camZ# 
 ;SCENERY ISSUES
 If screen=50
  ;lighting conflict
  If arenaType=>2
   girder=FindChild(world,"Girders")
   If EntityY(girder)>140 Then PositionEntity girder,EntityX(girder),EntityY(girder)-1,EntityZ(girder)
   If EntityY(girder)<camY#+15 ;And InsideRing(camX#,camZ#,0)
    PositionEntity girder,EntityX(girder),camY#+15,EntityZ(girder)
   EndIf
  EndIf
  ;ghost scenery
  For count=1 To 2
   EntityAlpha FindChild(world,"Curtain0"+count),0.9
  Next
  If matchState=>2
   If (camZ#<395 And camPivTZ#>400) Or (camZ#>395 And camPivTZ#<385) Then EntityAlpha FindChild(world,"Curtain01"),0.6
   If (camZ#<-395 And camPivTZ#>-385) Or (camZ#>-395 And camPivTZ#<-400) Then EntityAlpha FindChild(world,"Curtain02"),0.6
  EndIf
 EndIf
End Function

;GET CAMERA SETTINGS (from option)
Function GetCamera(option)
 ;low follows
 If option=1 Then camType=1 : camOption=1
 If option=2 Then camType=1 : camOption=2
 If option=3 Then camType=1 : camOption=3
 ;level follows
 If option=4 Then camType=2 : camOption=1
 If option=5 Then camType=2 : camOption=2
 If option=6 Then camType=2 : camOption=3
 ;raised follows
 If option=7 Then camType=3 : camOption=1
 If option=8 Then camType=3 : camOption=2
 If option=9 Then camType=3 : camOption=3
 ;bird's eye follows
 If option=10 Then camType=4 : camOption=1
 If option=11 Then camType=4 : camOption=2
 If option=12 Then camType=4 : camOption=3
 ;static perspectives
 If option=13 Then camType=5 : camOption=1
 If option=14 Then camType=5 : camOption=2
 If option=15 Then camType=5 : camOption=3
 If option=16 Then camType=5 : camOption=4
 If option=17 Then camType=5 : camOption=5
 If option=18 Then camType=5 : camOption=6
 If option=19 Then camType=5 : camOption=7
 If option=20 Then camType=5 : camOption=8
 If option=21 Then camType=5 : camOption=9 
 ;fan perspectives
 If option=22 Then camType=6 : camOption=1
 If option=23 Then camType=6 : camOption=2
 If option=24 Then camType=6 : camOption=3
 If option=25 Then camType=6 : camOption=4
 If option=26 Then camType=6 : camOption=5
 If option=27 Then camType=6 : camOption=6 
 ;corner perspectives
 If option=28 Then camType=7 : camOption=1
 If option=29 Then camType=7 : camOption=2
 If option=30 Then camType=7 : camOption=3
 If option=31 Then camType=7 : camOption=4
 ;misc
 If option=32 Then camType=8 : camOption=1
 If option=33 Then camType=9 : camOption=1
 If option=34 Then camType=11 : camOption=1
 If option=35 Then camType=12 : camOption=1
End Function

;ZOOM CAMERA TO TARGET
Function ZoomCamera()
 camX#=camTX#
 camY#=camTY#
 camZ#=camTZ#
End Function

;CAMERA vs CONTROL CONFLICTS?
Function CamConflict(command)
 conflict=0
 If command=keyUpperLeft Or command=keyUpperRight Or command=keyLowerLeft Or command=keyLowerRight Then conflict=1
 If command=keySwitch Or command=keyTaunt Then conflict=1
 Return conflict
End Function

;GET SUITABLE HEIGHT FOR FOCUSING
Function EyeLevel#(cyc)
 ;default standing height
 height#=pY#(cyc)+(23+(charHeight(pChar(cyc))/3))
 ;head shot offset
 If camType=12 Or camType=10 Or camFoc>0
  height#=pY#(cyc)+(25+(charHeight(pChar(cyc))/3))
  If (screen=52 Or screen=53 Or screen=55 Or screen=56) And pAnim(cyc)<10 Then height#=pY#(cyc)+23
  If screen=54 And camFoc=1 Then height#=pY#(cyc)+23
 EndIf
 ;projected animation
 If ProjectedAnim(cyc) Then height#=EntityY(FindChild(p(cyc),"Hips"),1)+9
 Return height#
End Function

;CALCULATE PERFECT WATCHING ANGLE
Function WatchAngle#(cyc,v)
 ;assess first perspective
 PositionEntity dummy,RealX#(cyc),pY#(cyc),RealZ#(cyc)
 PointEntity dummy,p(v)
 view1#=CleanAngle#(EntityYaw(dummy))
 angle1#=view1#-90
 PositionEntity dummy,GetCentre#(RealX#(cyc),RealX#(v)),0,GetCentre#(RealZ#(cyc),RealZ#(v))
 RotateEntity dummy,0,angle1#,0
 MoveEntity dummy,0,0,-100
 distance1#=GetDistance#(EntityX(dummy),EntityZ(dummy),camX#,camZ#)
 ;assess second perspective
 PositionEntity dummy,RealX#(v),pY#(v),RealZ#(v)
 PointEntity dummy,p(cyc)
 view2#=CleanAngle#(EntityYaw(dummy))
 angle2#=view2#-90
 PositionEntity dummy,GetCentre#(RealX#(cyc),RealX#(v)),0,GetCentre#(RealZ#(cyc),RealZ#(v))
 RotateEntity dummy,0,angle2#,0
 MoveEntity dummy,0,0,-100
 distance2#=GetDistance#(EntityX(dummy),EntityZ(dummy),camX#,camZ#)
 ;choose better angle
 ;angle#=0
 ;If view1#=<view2# Then angle#=view1#-90 Else angle#=view2#-90 
 If distance1#<distance2# Then angle#=angle1# Else angle#=angle2#
 angle#=CleanAngle#(angle#)
 Return angle#
End Function

;ZOOM IN ON SOLO CHARACTER
Function ZoomViable(cyc)
 viable=0
 If cyc>0
  If Grounded(cyc) Then viable=1 ;down
  If matchState=3 And pAnim(cyc)=36 Then viable=1 ;round break
  If matchState=>4 Then viable=1 ;match over
 EndIf
 Return viable
End Function

;CO-ORDINATES INSIDE TUNNEL?
Function InsideTunnel(x#,z#)
 value=0
 If x#>-615 And x#<615
  If z#>392 And z#<610 Then value=1
  If z#>-610 And z#<-392 Then value=1
 EndIf
 Return value
End Function