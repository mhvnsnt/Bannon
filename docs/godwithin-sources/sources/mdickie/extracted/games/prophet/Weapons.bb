;//////////////////////////////////////////////////////////////////////////////
;------------------------ MUHAMMAD PROJECT: WEAPONS ---------------------------
;//////////////////////////////////////////////////////////////////////////////

;-----------------------------------------------------------------
;////////////////////// LOAD WEAPONS /////////////////////////////
;----------------------------------------------------------------- 
Function LoadWeapons()
 For cyc=1 To no_weaps
  ;generate
  weapType(cyc)=stockType(weapID(cyc))
  weap(cyc)=LoadAnimMesh("Characters/Models/"+weapFile$(weapType(cyc))+".3ds")
  ScaleEntity weap(cyc),0.45,0.45,0.45
  ;unique properties
  If weapTex(weapType(cyc))>0
   For count=1 To CountChildren(weap(cyc))
    EntityTexture GetChild(weap(cyc),count),weapTex(weapType(cyc))
   Next
  EndIf
  If weapShine#(weapType(cyc))>0
   For count=1 To CountChildren(weap(cyc))
    EntityShininess GetChild(weap(cyc),count),weapShine#(weapType(cyc))
   Next
  EndIf
  If weapFile$(weapType(cyc))="Bag" Then EntityTexture FindChild(weap(cyc),"Tacks"),tCoins
  ;collision detection
  EntityType weap(cyc),3,0
  EntityRadius weap(cyc),4,1
  weapGround(cyc)=CreatePivot()
  EntityType weapGround(cyc),4,0
  EntityRadius weapGround(cyc),4,1
  weapWall(cyc)=CreatePivot()
  EntityType weapWall(cyc),4,0
  EntityRadius weapWall(cyc),4,1 
  ;location
  weapX#(cyc)=stockX#(weapID(cyc)) : weapZ#(cyc)=stockZ#(weapID(cyc))
  weapY#(cyc)=stockY#(weapID(cyc))+5 : weapA#(cyc)=stockA#(weapID(cyc))
  PositionEntity weap(cyc),weapX#(cyc),weapY#(cyc),weapZ#(cyc)
  RotateEntity weap(cyc),0,weapA#(cyc),0
  ;reset status
  weapGravity#(cyc)=-1.0 : weapFlight#(cyc)=0
  weapScar(cyc)=stockScar(weapID(cyc)) : weapOldScar(cyc)=-1
  ;hide if necessary
  weapHidden(cyc)=stockHidden(weapID(cyc))
  If weapHidden(cyc)>0 Then HideEntity weap(cyc)
  ;give weapons to carriers 
  weapCarrier(cyc)=0
  For v=1 To no_plays
   If charHolding(pChar(v))=weapID(cyc) Then AttainWeapon(v,cyc)
  Next
 Next
End Function

;-----------------------------------------------------------------
;////////////////////// WEAPON CYCLE /////////////////////////////
;-----------------------------------------------------------------
Function WeaponCycle()
 For cyc=1 To no_weaps
  If weapHidden(cyc)=0
   ;store old positions 
   weapOldX#(cyc)=weapX#(cyc)
   weapOldY#(cyc)=weapY#(cyc)
   weapOldZ#(cyc)=weapZ#(cyc)
   ;honour collision detection 
   weapX#(cyc)=EntityX(weap(cyc))
   weapY#(cyc)=EntityY(weap(cyc))
   weapZ#(cyc)=EntityZ(weap(cyc))
   If weapCarrier(cyc)=0
    ;splash through water
    If weapY#(cyc)<wWaterLevel# And weapOldY#(cyc)>wWaterLevel#
     ProduceSound(weap(cyc),sSplash(Rnd(1,2)),11025,0)
     CreateSpurt(weapX#(cyc),weapY#(cyc),weapZ#(cyc),-1,2,5,8)
    EndIf
    ;bounce on ground
    If weapY#(cyc)<EntityY(weapGround(cyc))+0.5 And weapGravity#(cyc)<-(weapWeight#(weapType(cyc))*5)
     If weapY#(cyc)>0 Then CreateParticle(weapX#(cyc),weapY#(cyc),weapZ#(cyc),-1,7)
     weapFlight#(cyc)=weapFlight#(cyc)-(weapFlight#(cyc)/6)
     If gotim>0 Then ProduceSound(weap(cyc),weapSound(weapType(cyc)),22050,weapGravity#(cyc)/8)
     weapGravity#(cyc)=MakePositive#(weapGravity#(cyc))
     weapGravity#(cyc)=weapGravity#(cyc)-(weapGravity#(cyc)/3)
     If weapGravity#(cyc)<0.1 Or gotim<0 Then weapGravity#(cyc)=0
     If weapFlight#(cyc)<weapGravity#(cyc)/5 Then weapFlight#(cyc)=weapGravity#(cyc)/5
     If weapFile$(weapType(cyc))="Bag"
      If weapGravity#(cyc)>0.5 Then weapGravity#(cyc)=0.5
      If weapFlight#(cyc)>0.5 Then weapFlight#(cyc)=0.5
     EndIf
     weapA#(cyc)=weapA#(cyc)+Rnd(-10,10)
     If weapGravity#(cyc)<1.0
      For v=1 To no_plays
       weapSting(cyc,v)=0
      Next
     EndIf
    EndIf
    ;bounce off wall
    If weapFlight#(cyc)>0 And weapY#(cyc)>EntityY(weapGround(cyc))+0.5
     If Reached(weapX#(cyc),EntityX(weapWall(cyc)),2.0) And Reached(weapY#(cyc),EntityY(weapWall(cyc)),2.0) And Reached(weapZ#(cyc),EntityZ(weapWall(cyc)),2.0)
      If gotim>0 Then ProduceSound(weap(cyc),weapSound(weapType(cyc)),22050,Rnd(0.1,0.3))
      CreateParticle(weapX#(cyc),weapY#(cyc),weapZ#(cyc),-1,7)
      weapGravity#(cyc)=1.0 : weapFlight#(cyc)=weapFlight#(cyc)/4
      weapFlightA#(cyc)=weapFlightA#(cyc)+180
      weapA#(cyc)=weapA#(cyc)+Rnd(-10,10)
     EndIf
    EndIf
    ;bounce off humans
    If weapFlight#(cyc)>0 And weapY#(cyc)>EntityY(weapGround(cyc))+0.5
     For v=1 To no_plays
      range#=weapSize#(weapType(cyc))/2
      If range#<4 Then range#=4
      If AttackViable(v)=>3 Then range#=range#*2
      If WeaponProximity(v,cyc,range#) And weapY#(cyc)=>pY#(v)+5 And weapY#(cyc)=<pLimbY#(v,1)+5 And AttackViable(v)>0 And weapSting(cyc,v)=1
       ProduceSound(weap(cyc),weapSound(weapType(cyc)),22050,0) 
       If charHealth(pChar(v))>0 Then ProduceSound(p(v),sPain(Rnd(1,8)),GetVoice(v),0)
       ImpactSpurt(weapX#(cyc),weapY#(cyc),weapZ#(cyc),1,1)
       BloodSpurt(weapX#(cyc),weapY#(cyc),weapZ#(cyc),pA#(v),FindBlood(v,weapX#(cyc),weapY#(cyc),weapZ#(cyc)),1)
       ScarArea(v,weapX#(cyc),weapY#(cyc),weapZ#(cyc),5)
       If FindBlood(v,weapX#(cyc),weapY#(cyc),weapZ#(cyc))>0 Then ScarWeapon(cyc,3)
       pain=weapDamage(weapType(cyc))*2
       charHealth(pChar(v))=charHealth(pChar(v))-pain
       pHP(v)=pHP(v)-(pain*2) : pDT(v)=GetDT(v)
       If weapThrower(cyc)>0 And (charPower(pChar(weapThrower(cyc)))=17 Or charPower(pChar(weapThrower(cyc)))=18) Then pHP(v)=0 
       pHurtA#(v)=weapFlightA#(cyc) : pStagger#(v)=0.5 : pHurtTim(v)=5
       If AttackViable(v)=>1 And AttackViable(v)=<2
        If weapY#(cyc)=>pY#(v)+TranslateHeight#(v,20) Then ChangeAnim(v,Rnd(90,95)) : RiskBlindness(v,pain) : RiskDizziness(v,pain)
        If weapY#(cyc)<pY#(v)+TranslateHeight#(v,20) Then ChangeAnim(v,Rnd(100,105))
       EndIf
       If AttackViable(v)=>3 Then GroundReaction(v) : pDT(v)=pDT(v)-(pDT(v)/10)
       weapFlightA#(cyc)=weapFlightA#(cyc)+180
       weapA#(cyc)=weapA#(cyc)+Rnd(-50,50)
       weapGravity#(cyc)=1.0 : weapFlight#(cyc)=weapFlight#(cyc)/4
       If weapFlight#(cyc)>1.0 Then weapFlight#(cyc)=1.0
       If weapHold(weapType(cyc))=2
        ProduceSound(weap(cyc),sStab,22050,1)
        weapGravity#(cyc)=0 : weapFlight#(cyc)=0
       EndIf
       If weapThrower(cyc)>0 And weapThrower(cyc)<>v
        FindConsequences(weapThrower(cyc),v,1)
        If charAngerTim(pChar(v),pChar(weapThrower(cyc)))<100 Then charAngerTim(pChar(v),pChar(weapThrower(cyc)))=100
       EndIf
       weapSting(cyc,v)=0
      EndIf
     Next
    EndIf
    ;flight
    weapFlight#(cyc)=weapFlight#(cyc)-0.03
    If weapY#(cyc)<wWaterLevel# Then weapFlight#(cyc)=weapFlight#(cyc)-0.01
    If weapFlight#(cyc)<0 Then weapFlight#(cyc)=0
    If weapFlight#(cyc)>0
     If weapHold(weapType(cyc))<>2 Then weapA#(cyc)=weapA#(cyc)+weapFlight#(cyc)
     RotateEntity weap(cyc),0,weapFlightA#(cyc),0
     MoveEntity weap(cyc),0,0,weapFlight#(cyc)
     If weapFlight#(cyc)>0.5
      randy=Rnd(0,5)
      If randy=<0 And weapY#(cyc)<0 Then CreateParticle(weapX#(cyc),weapY#(cyc),weapZ#(cyc),-1,8)
     EndIf
    EndIf
    RotateEntity weap(cyc),0,weapA#(cyc),0
    ;gravity
    If weapY#(cyc)=weapOldY#(cyc) And weapGravity#(cyc)<0 Then weapGravity#(cyc)=0 
    If weapGravity#(cyc)>-8.0 Then weapGravity#(cyc)=weapGravity#(cyc)-weapWeight#(weapType(cyc))
    If weapY#(cyc)<wWaterLevel#+1
     MoveEntity weap(cyc),0,weapGravity#(cyc)/2,0
    Else
     MoveEntity weap(cyc),0,weapGravity#(cyc),0
    EndIf 
    If gotim<0 Then MoveEntity weap(cyc),0,-1.0,0
    ;stay above ground
    If weapY#(cyc)<TerrainY(wTerrain,weapX#(cyc),weapY#(cyc),weapZ#(cyc))-1
     PositionEntity weap(cyc),weapX#(cyc),TerrainY(wTerrain,weapX#(cyc),weapY#(cyc),weapZ#(cyc))+1,weapZ#(cyc)
    EndIf
    ;bag state
    If weapFile$(weapType(cyc))="Bag" And weapCarrier(cyc)=0
     If weapY#(cyc)=>EntityY(weapGround(cyc))-3 And weapY#(cyc)=<EntityY(weapGround(cyc))+3
      HideEntity FindChild(weap(cyc),"Bag")
      ShowEntity FindChild(weap(cyc),"Empty")
      ShowEntity FindChild(weap(cyc),"Tacks")
     Else
      ShowEntity FindChild(weap(cyc),"Bag")
      HideEntity FindChild(weap(cyc),"Empty")
      HideEntity FindChild(weap(cyc),"Tacks")
     EndIf
    EndIf
    ;identify ground 
    ResetEntity weapGround(cyc)
    PositionEntity weapGround(cyc),weapX#(cyc),weapY#(cyc)+5,weapZ#(cyc)
    RotateEntity weapGround(cyc),0,weapA#(cyc),0
    EntityType weapGround(cyc),4,0
    EntityRadius weapGround(cyc),4,1
    MoveEntity weapGround(cyc),0,-250,0 
    ;identify walls
    ResetEntity weapWall(cyc)
    PositionEntity weapWall(cyc),weapX#(cyc),weapY#(cyc),weapZ#(cyc)
    RotateEntity weapWall(cyc),0,weapFlightA#(cyc),0
    EntityType weapWall(cyc),4,0
    EntityRadius weapWall(cyc),4,1
    MoveEntity weapWall(cyc),0,0,250 
   EndIf
   ;follow carrier
   v=weapCarrier(cyc)
   If v>0
    ResetEntity weap(cyc)
    limb=pLimb(v,21)
    PositionEntity weap(cyc),EntityX(limb,1),EntityY(limb,1),EntityZ(limb,1)
    If EntityY(limb,1)=<pY#(v)+10 Then PositionEntity weap(cyc),EntityX(limb,1),pY#(v)+10,EntityZ(limb,1)
    weapA#(cyc)=EntityYaw(FindChild(p(v),weapFile$(weapType(cyc))),1)
    EntityType weap(cyc),3,0
    EntityRadius weap(cyc),4,1
   EndIf
   ;access timer
   weapAccess(cyc)=weapAccess(cyc)-1
   If weapAccess(cyc)<0 Then weapAccess(cyc)=0
   ;scarring
   ManageWeaponScars(cyc)
  EndIf
 Next
End Function

;--------------------------------------------------------------
;////////////////// RELATED FUNCTIONS /////////////////////////
;--------------------------------------------------------------

;GENERATE WEAPON (as stock)
Function GenerateItem(cyc,task) ;0=generate, 1=replace
 ;default location
 If task=1
  If stockType(cyc)=>2 And stockType(cyc)=<6
   stockType(cyc)=Rnd(2,6)
  Else
   stockType(cyc)=Rnd(6,weapList) 
   If stockType(cyc)=6 Then stockType(cyc)=1
  EndIf
 Else
  stockType(cyc)=Rnd(1,weapList)
  randy=Rnd(0,20)
  If randy=<2 Then stockType(cyc)=Rnd(2,6)
  If randy=3 Then stockType(cyc)=Rnd(8,10)
  If randy=4 Then stockType(cyc)=20
 EndIf
 stockLocation(cyc)=Rnd(1,no_areas) : stockHidden(cyc)=0
 randy=Rnd(0,4)
 If randy=0 And stockType(cyc)=21 Then stockLocation(cyc)=4
 If randy=1 And stockType(cyc)=21 Then stockLocation(cyc)=8
 If randy=2 And stockType(cyc)=21 Then stockLocation(cyc)=0 
 randy=Rnd(0,10)
 If randy=0 And stockType(cyc)=>10 And stockType(cyc)=<11 Then stockLocation(cyc)=4
 If randy=1 And stockType(cyc)=>10 And stockType(cyc)=<11 Then stockLocation(cyc)=8
 randy=Rnd(0,10)
 If randy=0 And stockType(cyc)=5 Then stockLocation(cyc)=1
 If randy=1 And stockType(cyc)=5 Then stockLocation(cyc)=5
 If randy=2 And stockType(cyc)=5 Then stockLocation(cyc)=9  
 randy=Rnd(0,10)
 If randy=<1 And stockType(cyc)=>8 And stockType(cyc)=<9 Then stockLocation(cyc)=15
 randy=Rnd(0,20)
 If randy=<1 Or areaInhabitable(stockLocation(cyc))=0 Or (stockLocation(cyc)=8 And stockType(cyc)=<6) 
  stockLocation(cyc)=0 : stockHidden(cyc)=1
 EndIf
 stockX#(cyc)=Rnd(areaSpawnX1#(stockLocation(cyc)),areaSpawnX2#(stockLocation(cyc)))
 stockZ#(cyc)=Rnd(areaSpawnZ1#(stockLocation(cyc)),areaSpawnZ2#(stockLocation(cyc)))
 stockY#(cyc)=areaSpawnY#(stockLocation(cyc)) : stockA#(cyc)=Rnd(0,360)
 stockScar(cyc)=0
 ;remove from carrier
 If stockCarrier(cyc)>0 Then charHolding(stockCarrier(cyc))=0 
 stockCarrier(cyc)=0
 ;ideal locations
 If stockLocation(cyc)=14 ;mecca
  randy=Rnd(0,40)
  If weapPurpose(stockType(cyc))<>1 And weapPurpose(stockType(cyc))<>2 And gamStory=<52
   If randy=0 Then stockX#(cyc)=35+Rnd(-10,10) : stockZ#(cyc)=-90+Rnd(-10,10)
   If randy=1 Then stockX#(cyc)=15+Rnd(-10,10) : stockZ#(cyc)=-65+Rnd(-10,10)
   If randy=2 Then stockX#(cyc)=45+Rnd(-10,10) : stockZ#(cyc)=-55+Rnd(-10,10)
   If randy=3 Then stockX#(cyc)=70+Rnd(-10,10) : stockZ#(cyc)=-35+Rnd(-10,10)
   If randy=4 Then stockX#(cyc)=-50+Rnd(-10,10) : stockZ#(cyc)=Rnd(-10,10)
   If randy=5 Then stockX#(cyc)=-25+Rnd(-10,10) : stockZ#(cyc)=5+Rnd(-10,10)
   If randy=6 Then stockX#(cyc)=15+Rnd(-10,10) : stockZ#(cyc)=65+Rnd(-10,10)
   If randy=7 Then stockX#(cyc)=40+Rnd(-10,10) : stockZ#(cyc)=40+Rnd(-10,10)
   If randy=>8 And randy=<10 Then stockX#(cyc)=Rnd(-20,80) : stockZ#(cyc)=Rnd(-60,40)
  EndIf
  If randy=11 Then stockX#(cyc)=295+Rnd(-10,10) : stockZ#(cyc)=-215+Rnd(-10,10)
  If randy=12 Then stockX#(cyc)=290+Rnd(-10,10) : stockZ#(cyc)=-245+Rnd(-10,10)
  If randy=13 Then stockX#(cyc)=250+Rnd(-10,10) : stockZ#(cyc)=-290+Rnd(-10,10)
  If randy=14 Then stockX#(cyc)=215+Rnd(-10,10) : stockZ#(cyc)=-295+Rnd(-10,10)
 EndIf
 If stockLocation(cyc)=15 ;mina
  randy=Rnd(0,10)
  If randy=<1 Or (stockType(cyc)=>8 And stockType(cyc)=<9) Then stockX#(cyc)=Rnd(100,270) : stockZ#(cyc)=Rnd(100,270)
 EndIf
 If stockLocation(cyc)=17 ;abyssinia
  randy=Rnd(0,5)
  If randy=0 Then stockX#(cyc)=Rnd(-306,-270) : stockZ#(cyc)=Rnd(202,278)
  If randy=1 Then stockX#(cyc)=Rnd(-270,-195) : stockZ#(cyc)=Rnd(285,318)
  If randy=2 Then stockX#(cyc)=Rnd(-15,-15) : stockZ#(cyc)=Rnd(-5,25)
 EndIf
 ;ideal fish locations
 randy=Rnd(0,1)
 If randy=0 And stockType(cyc)=5
  If stockLocation(cyc)=1 Then stockX#(cyc)=Rnd(-400,-100)
  If stockLocation(cyc)=5 Then stockX#(cyc)=Rnd(-400,-100)
  If stockLocation(cyc)=6 Then stockX#(cyc)=-115+Rnd(-100,100) : stockZ#(cyc)=140+Rnd(-100,100)
  If stockLocation(cyc)=9 Then stockX#(cyc)=Rnd(-300,100)
  If stockLocation(cyc)=13 Then stockX#(cyc)=Rnd(-250,150) : stockZ#(cyc)=Rnd(-250,70)
  If stockLocation(cyc)=17 Then stockX#(cyc)=Rnd(-270,-160) : stockZ#(cyc)=Rnd(-260,-150)
 EndIf
End Function

;REFRESH ITEMS
Function RefreshItems()
 For cyc=1 To weapStock
  If stockCarrier(cyc)=0
   randy=Rnd(0,1000)
   If randy=<1 Or (randy=<10 And stockHidden(cyc)=1) Then GenerateItem(cyc,1)
  EndIf
 Next
End Function

;ASSIGN WEAPON (to character)
Function AssignWeapon(char,item)
 If stockType(charHolding(char))<>item
  ;find item in stock
  its=0
  Repeat
   cyc=Rnd(1,weapStock) : its=its+1  
  Until (stockType(cyc)=item And stockLocation(cyc)=charLocation(char) And stockCarrier(cyc)=0) Or its>1000
  ;give to character
  stockType(cyc)=item
  If stockCarrier(cyc)>0 Then charHolding(stockCarrier(cyc))=0
  If charHolding(char)>0 Then stockCarrier(charHolding(char))=0
  charHolding(char)=cyc : stockCarrier(cyc)=char
  stockLocation(cyc)=charLocation(char) : stockHidden(cyc)=0
 EndIf
End Function

;PREPARE ITEMS FOR MANIFESTATION
Function PrepareManifestations()
 For item=1 To weapList
  ;check for existing slot
  ready=0
  For cyc=1 To weapStock
   If stockType(cyc)=item And (stockHidden(cyc)>0 Or stockLocation(cyc)=0) Then stockLocation(cyc)=gamLocation : ready=1 
  Next
  ;create new slot
  If ready=0
   its=0
   Repeat
    cyc=Rnd(1,weapStock) : its=its+1
   Until stockCarrier(cyc)=0 Or its>100
   stockLocation(cyc)=gamLocation : stockType(cyc)=item : stockHidden(cyc)=1
   If stockCarrier(cyc)>0 Then charHolding(stockCarrier(cyc))=0 : stockCarrier(cyc)=0
  EndIf
 Next
End Function

;FIND IDEAL MANIFESTATION SLOT
Function FindManifestion(item)
 ;prioritize hidden
 manifest=0
 For cyc=1 To no_weaps
  If weapType(cyc)=item And weapHidden(cyc)>0 Then manifest=cyc
 Next
 ;resort to any
 If manifest=0
  its=0
  Repeat
   cyc=Rnd(1,no_weaps) : its=its+1
   If weapType(cyc)=item And (weapCarrier(cyc)=0 Or its>100) Then manifest=cyc
  Until manifest>0 Or its>200
 EndIf
 Return manifest
End Function

;MANIFEST ITEM (OUT OF THIN AIR)
Function ManifestItem(item,x#,y#,z#,inhand)
 cyc=FindManifestion(item)
 weapManifest=cyc
 If cyc>0
  ;place at co-ords
  weapX#(cyc)=x# : weapZ#(cyc)=z#
  weapY#(cyc)=y# : weapA#(cyc)=Rnd(0,360)
  weapGravity#(cyc)=2.0 : weapFlight#(cyc)=0.1
  PositionEntity weap(cyc),weapX#(cyc),weapY#(cyc),weapZ#(cyc)
  ShowEntity weap(cyc) : weapHidden(cyc)=0  
  ;remove from holder
  If weapCarrier(cyc)>0
   HideEntity FindChild(p(weapCarrier(cyc)),weapFile$(weapType(cyc)))
   pHolding(weapCarrier(cyc))=0 : weapCarrier(cyc)=0
  EndIf 
  ;give to new owner
  ProduceSound(weap(cyc),sSwing,22050,0.25)
  If inhand>0
   AttainWeapon(inhand,cyc)
   ProduceSound(weap(cyc),weapSound(weapType(cyc)),22050,0.25)
  EndIf
 EndIf
End Function

;CONVERT ITEM (FROM ONE TO THE OTHER)
Function ConvertItem(cyc,item)
 v=FindManifestion(item)
 weapManifest=v
 If v>0 And weapType(cyc)<>weapType(v)
  ;place at co-ords
  weapX#(v)=weapX#(cyc) : weapZ#(v)=weapZ#(cyc)
  weapY#(v)=weapY#(cyc) : weapA#(v)=weapA#(cyc)
  weapGravity#(v)=2.0 : weapFlight#(v)=0
  PositionEntity weap(v),weapX#(v),weapY#(v),weapZ#(v)
  ShowEntity weap(v) : weapHidden(v)=0  
  HideEntity weap(cyc) : weapHidden(cyc)=1  
  ;remove target from holder
  If weapCarrier(v)>0
   HideEntity FindChild(p(weapCarrier(v)),weapFile$(weapType(v)))
   pHolding(weapCarrier(v))=0 : weapCarrier(v)=0
  EndIf 
  ;consistent holding
  If weapCarrier(cyc)>0 
   AttainWeapon(weapCarrier(cyc),v)
   HideEntity FindChild(p(weapCarrier(cyc)),weapFile$(weapType(cyc)))
   weapCarrier(cyc)=0
  EndIf
  ;sound effect
  ProduceSound(weap(v),sSwing,22050,0.25)
  ProduceSound(weap(v),weapSound(weapType(v)),22050,0.25)
 EndIf
End Function

;ATTAIN WEAPON
Function AttainWeapon(cyc,v)
 ;bind to player
 If weapCarrier(v)>0 
  HideEntity FindChild(p(weapCarrier(v)),weapFile$(weapType(v)))
  pHolding(weapCarrier(v))=0
 EndIf
 pHolding(cyc)=v : weapCarrier(v)=cyc
 ;texturing issues
 If weapTex(weapType(v))>0
  EntityTexture FindChild(p(cyc),weapFile$(weapType(v))),weapTex(weapType(v))
 EndIf
 EntityShininess FindChild(p(cyc),weapFile$(weapType(v))),weapShine#(weapType(v)) 
 ;switch display
 ShowEntity FindChild(p(cyc),weapFile$(weapType(v))) 
 HideEntity weap(v) : weapOldScar(v)=-1 
 weapHidden(v)=0
End Function

;TRIGGER HAND-OVER PROCESS
Function HandOver(cyc,v)
 If pAnim(cyc)<20 And pHolding(cyc)>0 And weapHold(weapType(pHolding(cyc)))<>3
  pFoc(cyc)=v : pFocBlock(cyc)=25
  InstantTurn(cyc,p(v))
  ChangeAnim(cyc,54)
  ;stimulate recipient
  pFoc(v)=cyc : pFocBlock(v)=25 
  If pAnim(v)<20
   InstantTurn(v,p(cyc))
   ChangeAnim(v,55)
  EndIf
 EndIf
End Function

;FIND RECIPIENT FOR HAND-OVER
Function FindRecipient(cyc)
 recipient=0
 If pHolding(cyc)>0 And weapHold(weapType(pHolding(cyc)))<>3
  For v=0 To no_plays
   If v=0 Then v=pFoc(cyc)
   If recipient=0 And v>0 And cyc<>v And pHolding(v)=0 And InProximity(cyc,v,25) And pY#(cyc)=>pY#(v)-10 And pY#(cyc)=<pY#(v)+10 And pAnim(v)<20 And pDizzyTim(v)=0 And pBlindTim(v)=0 And charAngerTim(pChar(cyc),pChar(v))=0
    If InLine(cyc,p(v),90) Then recipient=v
   EndIf
  Next
 EndIf
 Return recipient
End Function

;DROP WEAPON
Function DropWeapon(cyc,chance)
 v=pHolding(cyc)
 If weapHold(weapType(v))=3 Then chance=chance/2
 randy=Rnd(0,chance)
 If randy=0 And v>0
  ProduceSound(p(cyc),sShuffle(Rnd(1,3)),44100,0.5)
  limb=FindChild(p(cyc),"R_Hand")
  weapX#(v)=EntityX(limb,1) : weapY#(v)=EntityY(limb,1) : weapZ#(v)=EntityZ(limb,1)
  If weapY#(v)<pY#(cyc)+5 Then weapY#(v)=pY#(cyc)+5
  PositionEntity weap(v),weapX#(v),weapY#(v),weapZ#(v)
  weapA#(v)=EntityYaw(FindChild(p(cyc),weapFile$(weapType(v))),1)
  If weapHold(weapType(v))=3 Then weapA#(v)=weapA#(v)+180
  weapGravity#(v)=weapWeight#(weapType(v))*5 : weapFlight#(v)=0.5
  If pAnim(cyc)=52 Then weapFlightA#(v)=pA#(cyc)+Rnd(135,315) Else weapFlightA#(v)=Rnd(0,360) 
  weapCarrier(v)=0 : pHolding(cyc)=0 : weapAccess(v)=20 
  HideEntity FindChild(p(cyc),weapFile$(weapType(v)))
  ShowEntity weap(v) : weapOldScar(v)=-1
  For count=1 To no_plays
   weapSting(v,count)=0
  Next
  ;aim to reclaim
  If pAnim(cyc)<>52 And pChar(cyc)<>charJesus Then pAgenda(cyc)=20 : pWeapFoc(cyc)=v 
 EndIf
End Function

;THROW WEAPON
Function ThrowWeapon(cyc)
 v=pHolding(cyc)
 If v>0
  ;position for release
  limb=FindChild(p(cyc),"R_Hand")
  PositionEntity dummy,EntityX(limb,1),EntityY(limb,1),EntityZ(limb,1)
  weapA#(v)=EntityYaw(FindChild(p(cyc),weapFile$(weapType(v))),1)
  RotateEntity dummy,0,weapA#(v),0
  MoveEntity dummy,-2,0,0
  weapX#(v)=EntityX(dummy) : weapY#(v)=EntityY(dummy) : weapZ#(v)=EntityZ(dummy)
  PositionEntity weap(v),weapX#(v),weapY#(v),weapZ#(v) 
  ;reset state
  weapFlightA#(v)=pA#(cyc) : weapFlight#(v)=1.5+weapGravity#(v)
  If weapHold(weapType(v))=2
   weapFlight#(v)=weapFlight#(v)+(weapFlight#(v)/4) 
   weapGravity#(v)=weapGravity#(v)-(weapGravity#(v)/3)
   weapA#(v)=pA#(cyc)+180
  EndIf
  weapThrower(v)=cyc : weapCarrier(v)=0
  pHolding(cyc)=0
  HideEntity FindChild(p(cyc),weapFile$(weapType(v)))
  ShowEntity weap(v) : weapOldScar(v)=-1
  ;make potent
  For count=1 To no_plays
   weapSting(v,count)=1
  Next
  weapSting(v,cyc)=0 
 EndIf
End Function

;SCAR WEAPON
Function ScarWeapon(cyc,chance)
 randy=Rnd(0,chance)
 If randy=0 Then weapScar(cyc)=weapScar(cyc)+1
 If weapScar(cyc)>4 Then weapScar(cyc)=4 
End Function

;MANAGE WEAPON SCARS
Function ManageWeaponScars(cyc)
 ;heal scars
 randy=Rnd(0,10000)
 If randy=0 Then weapScar(cyc)=weapScar(cyc)-1
 If randy=<100 And weapScar(cyc)>1 And weapY#(cyc)<0 Then weapScar(cyc)=weapScar(cyc)-1
 If weapScar(cyc)<0 Then weapScar(cyc)=0
 If weapScar(cyc)>4 Then weapScar(cyc)=4
 ;prevent gore
 If optGore=0 And weapScar(cyc)>1 Then weapScar(cyc)=1
 ;apply scars
 If weapScar(cyc)<>weapOldScar(cyc)
  For limb=1 To CountChildren(weap(cyc))
   EntityTexture GetChild(weap(cyc),limb),tBodyScar(weapScar(cyc)),0,2
  Next
  If weapCarrier(cyc)>0
   limb=FindChild(p(weapCarrier(cyc)),weapFile$(weapType(cyc)))
   EntityTexture limb,tBodyScar(weapScar(cyc)),0,2 
  EndIf
  weapOldScar(cyc)=weapScar(cyc)
 EndIf
End Function

;WEAPON IN PROXIMITY?
Function WeaponProximity(cyc,v,range#)
 value=0
 If weapHidden(v)=0
  If pX#(cyc)>weapX#(v)-range# And pX#(cyc)<weapX#(v)+range# And pZ#(cyc)>weapZ#(v)-range# And pZ#(cyc)<weapZ#(v)+range#
   value=1
  EndIf
 EndIf
 Return value
End Function

;FIND NEAREST WEAPON
Function NearestWeapon(cyc) 
 value=0 : hi#=9999
 For v=1 To no_weaps 
  If weapHidden(v)=0
   distance#=GetDistance#(pX#(cyc),pZ#(cyc),weapX#(v),weapZ#(v))  
   If weapCarrier(v)>0 Then distance#=distance#+(distance#/2)
   If weapY#(v)<pY#(cyc)-30 Or weapY#(v)>pY#(cyc)+30 Or (weapY#(v)>EntityY(weapGround(v))+1.0 And weapCarrier(v)=0) Then distance#=distance#*2
   If weapAccess(v)>0 Then distance#=distance#*4
   If distance#<hi# And distance#<50 Then value=v : hi#=distance#
  EndIf
 Next
 Return value
End Function

;FIND SPONTANEOUS WEAPON IMPACT
Function WeaponImpact(cyc,v,force) ;0=blocked, 1=weak, 2=strong
 w=pHolding(cyc)
 If w>0
  ;weak effect
  If force=1
   ProduceSound(p(v),weapSound(weapType(w)),22050,0)
   If weapHold(weapType(w))=2 Then ProduceSound(p(v),sStab,22050,0)
   ScarArea(v,pX#(v),pLimbY#(cyc,21),pZ#(v),5) : ScarWeapon(w,10)
   RiskInjury(v,Rnd(0,5),10)
   pain=weapDamage(weapType(w))
  EndIf
  ;strong effect
  If force=2
   ProduceSound(p(v),weapSound(weapType(w)),22050,1)
   If weapHold(weapType(w))=2 Then ProduceSound(p(v),sStab,22050,1)
   ScarArea(v,pX#(v),pLimbY#(cyc,21),pZ#(v),1) : ScarWeapon(w,5)
   RiskInjury(v,Rnd(0,5),1)
   pain=weapDamage(weapType(w))+(weapDamage(weapType(w))/2)
  EndIf
  ;damage
  charHealth(pChar(v))=charHealth(pChar(v))-pain
  If AttackViable(v)=>1 And AttackViable(v)=<2 Then pHP(v)=pHP(v)-Rnd(pain*2,pain*4)
  If AttackViable(v)=<2 Then pDT(v)=pDT(v)+Rnd(pain/2,pain)
  charSoul(pChar(cyc))=charSoul(pChar(cyc))-25
  charSoul(pChar(v))=charSoul(pChar(v))+10
  If charMind(pChar(v))>0 Then charMind(pChar(v))=charMind(pChar(v))-10
 EndIf
End Function

;CRASH INTO THINGS WHEN FALLING
Function FindSmashes(cyc,level#)
 ;get co-ordinates
 checkX#=pX#(cyc) : checkZ#=pZ#(cyc)
 ;weapon contacts
 For v=1 To no_weaps
  range#=5+(weapSize#(weapType(v))/2)
  If checkX#>weapX#(v)-range# And checkX#<weapX#(v)+range# And checkZ#>weapZ#(v)-range# And checkZ#<weapZ#(v)+range# And level#=>weapY#(v)-5 And level#=<weapY#(v)+5 And weapHidden(v)=0 And weapCarrier(v)=0 And weapSting(v,cyc)=1
   ProduceSound(p(cyc),sPain(Rnd(1,8)),GetVoice(cyc),1)
   ProduceSound(weap(v),weapSound(weapType(v)),22050,0)
   ImpactSpurt(weapX#(v),weapY#(v)+2,weapZ#(v),1,1)
   BloodSpurt(weapX#(v),weapY#(v)+2,weapZ#(v),-1,FindBlood(cyc,weapX#(v),weapY#(v),weapZ#(v)),1)
   ScarArea(cyc,weapX#(v),pY#(cyc),weapZ#(v),10)
   If FindBlood(cyc,weapX#(v),weapY#(v),weapZ#(v))>0 Then ScarWeapon(v,3)
   Animate weap(v),3,2.0,0,2
   weapA#(v)=weapA#(v)+Rnd(-20,20)
   weapX#(v)=weapX#(v)+Rnd#(-1.0,1.0) : weapZ#(v)=weapZ#(v)+Rnd#(-1.0,1.0)
   pain=weapDamage(weapType(v))
   charHealth(pChar(cyc))=charHealth(pChar(cyc))-pain
   If AttackViable(cyc)<3 Then pDT(cyc)=pDT(cyc)+Rnd(pain/2,pain)
   ;If pAnim(cyc)=54 Or (pAnim(cyc)=>60 And pAnim(cyc)=<73) Then pHP(cyc)=0 : pHurtA#(cyc)=pA#(cyc)+180
   RiskInjury(cyc,Rnd(0,5),10)
   weapSting(v,cyc)=0
  EndIf
 Next
 ;human contacts
 For v=1 To no_plays
  ;standing victims
  If cyc<>v And ReachedCord(checkX#,checkZ#,pX#(v),pZ#(v),8) And pMultiSting(cyc,v)=1
   If level#=>pY#(v)-5 And ((level#<pY#(v)+40 And AttackViable(v)=1) Or (level#<pY#(v)+30 And AttackViable(v)=2))
    ProduceSound(p(v),sImpact(Rnd(5,7)),22050,0) 
    ProduceSound(p(v),sPain(Rnd(1,8)),GetVoice(v),0)
    ChangeAnim(v,Rnd(92,95))
    charHealth(pChar(v))=charHealth(pChar(v))-50
    pHP(v)=0 : pHurtA#(v)=pA#(v)+180
    pMultiSting(cyc,v)=0
   EndIf 
  EndIf
  ;grounded victims 
  If cyc<>v And level#>pY#(v)-10 And pMultiSting(cyc,v)=1 And pMultiSting(cyc,v)<>AttackViable(v)
   If (level#<pY#(v)+20 And AttackViable(v)=3) Or (level#<pY#(v)+10 And AttackViable(v)=4)
    ScanBody(v)
    For scan=0 To 6
     If ReachedCord(checkX#,checkZ#,pScanX#(v,scan),pScanZ#(v,scan),10) And pMultiSting(cyc,v)=1
      ProduceSound(p(v),sBlock(7),22050,0) 
      If charHealth(pChar(v))>0 Then ProduceSound(p(v),sPain(Rnd(1,8)),GetVoice(v),0)
      GroundReaction(v) : pHurtTim(v)=10
      charHealth(pChar(v))=charHealth(pChar(v))-50
      pMultiSting(cyc,v)=0    
     EndIf
    Next
   EndIf  
  EndIf
 Next
End Function