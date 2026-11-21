;//////////////////////////////////////////////////////////////////////////////
;------------------------- WORLD WAR ALPHA: WEAPONS ---------------------------
;//////////////////////////////////////////////////////////////////////////////

;-----------------------------------------------------------------
;////////////////////// LOAD WEAPONS /////////////////////////////
;-----------------------------------------------------------------
Function LoadWeapons()
 For cyc=1 To no_weaps
  ;generate
  ;Loader("Please Wait","Loading Weapon "+cyc+" of "+no_weaps)
  If weapType(cyc)=0 Then weapType(cyc)=Rnd(1,weapList)
  weap(cyc)=LoadAnimMesh("Weapons/"+weapFile$(weapType(cyc))+".3ds")
  ScaleEntity weap(cyc),0.4,0.4,0.4
  If weapTex(weapType(cyc))>0
   For count=1 To CountChildren(weap(cyc))
    EntityTexture GetChild(weap(cyc),count),weapTex(weapType(cyc))
   Next
  EndIf
  If weapShiny#(weapType(cyc))>0
   For count=1 To CountChildren(weap(cyc))
    EntityShininess GetChild(weap(cyc),count),weapShiny#(weapType(cyc))
   Next
  EndIf
  weapColour(cyc)=Rnd(1,3)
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
  weapX#(cyc)=Rnd(-750,750) : weapZ#(cyc)=Rnd(-750,750)
  If battleArchitect>0
   While weapX#(cyc)>EntityX(wArchitect,1)-250 And weapX#(cyc)<EntityX(wArchitect,1)+250 And weapZ#(cyc)>EntityZ(wArchitect,1)-250 And weapZ#(cyc)<EntityZ(wArchitect,1)+250
    weapX#(cyc)=Rnd(-750,750) : weapZ#(cyc)=Rnd(-750,750)
   Wend
  EndIf
  If battleLayout=2 Then weapX#(cyc)=Rnd(-100,100) : weapZ#(cyc)=Rnd(-100,100)
  weapA#(cyc)=Rnd(0,360) : weapY#(cyc)=300 
  PositionEntity weap(cyc),weapX#(cyc),weapY#(cyc),weapZ#(cyc)
  RotateEntity weap(cyc),0,weapA#(cyc),0
  ;reset data
  weapState(cyc)=1 : weapCarrier(cyc)=0
  weapScar(cyc)=0 : weapOldScar(cyc)=-1
  weapAmmo(cyc)=optHealth*30 : weapClip(cyc)=10
  If weapStyle(weapType(cyc))=6 Then weapClip(cyc)=0
  weapMineTim(cyc)=0
  ;plant mines
  If game=1 And gamPromo=8 And weapType(cyc)=16
   weapX#(cyc)=Rnd(-400,400) : weapZ#(cyc)=Rnd(-200,200)
   PositionEntity weap(cyc),weapX#(cyc),weapY#(cyc),weapZ#(cyc)
   Animate weap(cyc),3,1.0,0,1
   weapMineTim(cyc)=1 : weapAmmo(cyc)=20
  EndIf
 Next
End Function

;-----------------------------------------------------------------
;////////////////////// WEAPON CYCLE /////////////////////////////
;-----------------------------------------------------------------
Function WeaponCycle()
 For cyc=1 To no_weaps
  If weapState(cyc)>0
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
    If weapY#(cyc)<0 And weapOldY#(cyc)>0
     ProduceSound(weap(cyc),sSplash(Rnd(1,2)),11025,0)
     CreateSpurt(weapX#(cyc),weapY#(cyc),weapZ#(cyc),2,10,6)
    EndIf
    ;bounce on ground
    If weapY#(cyc)<EntityY(weapGround(cyc))+0.5 And weapGravity#(cyc)<-(weapWeight#(weapType(cyc))*5)
     If weapY#(cyc)>0 Then CreateSpurt(weapX#(cyc),weapY#(cyc),weapZ#(cyc),2,5,5)
     weapFlight#(cyc)=weapFlight#(cyc)-(weapFlight#(cyc)/6)
     ProduceSound(weap(cyc),weapSound(weapType(cyc)),22050,weapGravity#(cyc)/8)
     weapGravity#(cyc)=MakePositive#(weapGravity#(cyc))
     weapGravity#(cyc)=weapGravity#(cyc)-(weapGravity#(cyc)/3)
     If weapGravity#(cyc)<0.25 Then weapGravity#(cyc)=0
     If weapFlight#(cyc)<weapGravity#(cyc)/5 Then weapFlight#(cyc)=weapGravity#(cyc)/5
     weapA#(cyc)=weapA#(cyc)+Rnd(-20,20)
     If weapGravity#(cyc)<1.0
      For v=1 To no_plays
       weapSting(cyc,v)=0
      Next
     EndIf
     ExplodeWeapon(cyc,0)
    EndIf
    ;bounce off wall
    If weapFlight#(cyc)>0 And weapY#(cyc)>EntityY(weapGround(cyc))+0.5
     If weapX#(cyc)>EntityX(weapWall(cyc))-2.0 And weapX#(cyc)<EntityX(weapWall(cyc))+2.0 And weapY#(cyc)>EntityY(weapWall(cyc))-2.0 And weapY#(cyc)<EntityY(weapWall(cyc))+2.0 And weapZ#(cyc)>EntityZ(weapWall(cyc))-2.0 And weapZ#(cyc)<EntityZ(weapWall(cyc))+2.0
      ProduceSound(weap(cyc),weapSound(weapType(cyc)),22050,Rnd(0.1,0.3))
      CreateSpurt(weapX#(cyc),weapY#(cyc),weapZ#(cyc),1,5,5)
      weapGravity#(cyc)=1.0 : weapFlight#(cyc)=weapFlight#(cyc)/4
      weapFlightA#(cyc)=weapFlightA#(cyc)+180 
      weapA#(cyc)=weapA#(cyc)+Rnd(-20,20)
      ExplodeWeapon(cyc,0)
     EndIf
    EndIf
    ;bounce off humans
    If weapFlight#(cyc)>0 And weapY#(cyc)>EntityY(weapGround(cyc))+0.5
     For v=1 To no_plays
      range=weapSize#(weapType(cyc))-(weapSize#(weapType(cyc))/3)
      If AttackViable(v)=3 Then range=range*2
      If WeaponProximity(v,cyc,range) And weapY#(cyc)=>pY#(v)+5 And weapY#(cyc)=<EntityY(FindChild(p(v),"Head"),1)+5 And AttackViable(v)>0 And weapSting(cyc,v)=1
       blocked=0 
       If pAnim(v)=>74 And pAnim(v)=<76 And InLine(v,weap(cyc),90) Then blocked=1
       ProduceSound(weap(cyc),weapSound(weapType(cyc)),22050,0) 
       ExplodeWeapon(cyc,0)
       If blocked=0
        If pHealth(v)>0 Then ProduceSound(p(v),sPain(Rnd(1,8)),22050,0)
        CreateSpurt(pX#(v),weapY#(cyc)-4,pZ#(v),2,10,99)
        ScarArea(v,weapX#(cyc),weapY#(cyc),weapZ#(cyc),5)
        If CountScars(v)=>2 Then ScarWeapon(cyc,0)
        pHealth(v)=pHealth(v)-Rnd(1,weapDamage(weapType(cyc)))
        pHP(v)=pHP(v)-Rnd(1,weapDamage(weapType(cyc)))
        pHurtA#(v)=weapFlightA#(cyc) : pStagger#(v)=0.5
        If AttackViable(v)=>1 And AttackViable(v)=<2
         If weapY#(cyc)=>pY#(v)+20 Then ChangeAnim(v,70)
         If weapY#(cyc)<pY#(v)+20 Then ChangeAnim(v,71)
         randy=Rnd(0,3)
         If randy=0 And weapY#(cyc)=>pY#(v)+20 Then pDazed(v)=Rnd(50,200)
        EndIf
        If AttackViable(v)=3 Then GroundReaction(v) : pDT(v)=pDT(v)-10
       EndIf
       If blocked=1
        CreateSpurt(pX#(v),weapY#(cyc)-4,pZ#(v),2,5,4)
        If pWeapon(v)>0 And pShield(v)=0 Then ProduceSound(p(v),weapSound(weapType(pWeapon(v))),22050,0) : DropWeapon(v,1,10)
        If pShield(v)>0 Then ProduceSound(p(v),weapSound(weapType(pShield(v))),22050,0) : ScarWeapon(pShield(v),10) : DropWeapon(v,2,10)
       EndIf
       weapFlightA#(cyc)=weapFlightA#(cyc)+180
       weapA#(cyc)=weapA#(cyc)+Rnd(-50,50)
       weapGravity#(cyc)=1.0 : weapFlight#(cyc)=weapFlight#(cyc)/4
       If weapFlight#(cyc)>1.0 Then weapFlight#(cyc)=1.0
       If weapStyle(weapType(cyc))=7 And blocked=0
        ProduceSound(weap(cyc),sArrow,22050,1)
        weapGravity#(cyc)=0 : weapFlight#(cyc)=0
       EndIf
       weapSting(cyc,v)=0
      EndIf
     Next
    EndIf
    ;flight
    weapFlight#(cyc)=weapFlight#(cyc)-0.015
    If weapFlight#(cyc)<0 Then weapFlight#(cyc)=0
    If weapFlight#(cyc)>0
     If weapStyle(weapType(cyc))<>7 Then weapA#(cyc)=weapA#(cyc)+weapFlight#(cyc)
     RotateEntity weap(cyc),0,weapFlightA#(cyc),0
     MoveEntity weap(cyc),0,0,weapFlight#(cyc)
     If weapFlight#(cyc)>0.5
      randy=Rnd(0,5)
      If randy=<0 And weapY#(cyc)<0 Then CreateParticle(weapX#(cyc),weapY#(cyc),weapZ#(cyc),6)
      randy=Rnd(0,60)
      If randy=<weapScar(cyc) And weapScar(cyc)>1 Then CreatePool(weapX#(cyc),weapZ#(cyc),Rnd(0.5,2.0),1,1) ;: CreateParticle(weapX#(cyc),weapY#(cyc),weapZ#(cyc),3)
     EndIf
    EndIf
    RotateEntity weap(cyc),0,weapA#(cyc),0
    ;gravity
    If weapY#(cyc)=weapOldY#(cyc) And weapGravity#(cyc)<0 Then weapGravity#(cyc)=0 
    If weapGravity#(cyc)>-8 Then weapGravity#(cyc)=weapGravity#(cyc)-weapWeight#(weapType(cyc))
    MoveEntity weap(cyc),0,weapGravity#(cyc),0
    ;identify ground 
    ResetEntity weapGround(cyc)
    PositionEntity weapGround(cyc),weapX#(cyc),weapY#(cyc)+5,weapZ#(cyc)
    RotateEntity weapGround(cyc),0,weapA#(cyc),0
    EntityType weapGround(cyc),4,0
    EntityRadius weapGround(cyc),4,1
    MoveEntity weapGround(cyc),0,-500,0 
    ;identify walls
    ResetEntity weapWall(cyc)
    PositionEntity weapWall(cyc),weapX#(cyc),weapY#(cyc),weapZ#(cyc)
    RotateEntity weapWall(cyc),0,weapFlightA#(cyc),0
    EntityType weapWall(cyc),4,0
    EntityRadius weapWall(cyc),4,1
    MoveEntity weapWall(cyc),0,0,500 
    ;laser buzz
    If FindChild(weap(cyc),"LaserB")>0
     EntityFX FindChild(weap(cyc),"LaserB"),1
     EntityAlpha FindChild(weap(cyc),"LaserB"),Rnd(0.5,1.1)
     If weapColour(cyc)=1 Then EntityColor FindChild(weap(cyc),"LaserB"),255,45,0 ;red
     If weapColour(cyc)=2 Then EntityColor FindChild(weap(cyc),"LaserB"),55,255,0 ;green
     If weapColour(cyc)=3 Then EntityColor FindChild(weap(cyc),"LaserB"),0,175,255 ;blue
    EndIf
    ;mine detonation
    If weapMineTim(cyc)>0 And gotim>0 Then weapMineTim(cyc)=weapMineTim(cyc)+1
    If weapMineTim(cyc)>50
     For v=1 To no_plays
      If WeaponProximity(v,cyc,15) And pHidden(v)=0 Then ProduceSound(weap(cyc),sMine,22050,0) : ExplodeWeapon(cyc,-1)
     Next
    EndIf
   EndIf
   ;follow carrier
   v=weapCarrier(cyc)
   If v>0
    If weapStyle(weapType(cyc))=2 Then limb=pLimb(v,6) Else limb=pLimb(v,19)
    If EntityY(limb,1)>pY#(v)+10 Then PositionEntity weap(cyc),EntityX(limb,1),EntityY(limb,1),EntityZ(limb,1)
    If EntityY(limb,1)=<pY#(v)+10 Then PositionEntity weap(cyc),EntityX(limb,1),pY#(v)+10,EntityZ(limb,1)
    weapA#(cyc)=EntityYaw(FindChild(p(v),weapFile$(weapType(cyc))),1)
   EndIf
   ;scarring
   ManageWeaponScars(cyc)
  EndIf
 Next
End Function

;-----------------------------------------------------------------
;///////////////////////// ARROWS ////////////////////////////////
;-----------------------------------------------------------------

;LOAD ARROWS
Function LoadArrows()
 For cyc=1 To no_arrows
  ;generate
  arrow(cyc)=LoadAnimMesh("Weapons/Arrow.3ds")
  ScaleEntity arrow(cyc),0.4,0.4,0.4
  ;collision detection
  EntityType arrow(cyc),3,0
  EntityRadius arrow(cyc),3,1
  ;reset data
  arrowState(cyc)=0
  HideEntity arrow(cyc)
 Next
End Function

;FIRE ARROW
Function FireArrow(cyc)
 ;find empty slot
 v=0
 For count=1 To no_arrows
  If arrowState(count)=0 Then v=count
 Next
 If v=0 Then v=Rnd(1,no_arrows)
 ;decrement ammo
 weapAmmo(pWeapon(cyc))=weapAmmo(pWeapon(cyc))-2
 If weapAmmo(pWeapon(cyc))<0 Then weapAmmo(pWeapon(cyc))=0
 ;generate
 limb=FindChild(p(cyc),"Arrow")
 arrowX#(v)=EntityX(limb,1) : arrowY#(v)=EntityY(limb,1) : arrowZ#(v)=EntityZ(limb,1)
 PositionEntity arrow(v),arrowX#(v),arrowY#(v),arrowZ#(v)
 PointEntity arrow(v),pLimb(pFoc(cyc),1)
 arrowDip#(v)=EntityPitch(arrow(v),1)
 If arrowDip#(v)<EntityPitch(pLimb(cyc,3))-80 Then arrowDip#(v)=EntityPitch(pLimb(cyc,3))-80
 If arrowDip#(v)>EntityPitch(pLimb(cyc,3))+80 Then arrowDip#(v)=EntityPitch(pLimb(cyc,3))+80 
 arrowA#(v)=pA#(cyc) : arrowSpin#(v)=0
 arrowGravity#(v)=1.5 : arrowFlight#(v)=pCharge#(cyc)
 arrowTim(v)=0 : arrowState(v)=1  
 ShowEntity arrow(v)
 ;make potent
 For count=0 To no_plays
  arrowSting(v,count)=1
 Next
 arrowSting(v,cyc)=0
 arrowVictim(v)=0 
End Function

;ARROW CYCLE
Function ArrowCycle()
 For cyc=1 To no_arrows
  If arrowState(cyc)=>1 And arrowState(cyc)=<2
   ;store old positions 
   arrowOldX#(cyc)=arrowX#(cyc)
   arrowOldY#(cyc)=arrowY#(cyc)
   arrowOldZ#(cyc)=arrowZ#(cyc)
   ;honour collision detection 
   arrowX#(cyc)=EntityX(arrow(cyc))
   arrowY#(cyc)=EntityY(arrow(cyc))
   arrowZ#(cyc)=EntityZ(arrow(cyc))
   ;orientation
   arrowDip#(cyc)=arrowDip#(cyc)+(arrowFlight#(cyc)/12)
   RotateEntity arrow(cyc),arrowDip#(cyc),arrowA#(cyc),0
   ;flight
   arrowFlight#(cyc)=arrowFlight#(cyc)-0.01
   If arrowFlight#(cyc)<0 Then arrowFlight#(cyc)=0
   If arrowFlight#(cyc)>0 Then MoveEntity arrow(cyc),0,0,arrowFlight#(cyc)
   randy=Rnd(0,5)
   If randy=<0 And arrowY#(cyc)<0 And arrowFlight#(cyc)>0.25 Then CreateParticle(arrowX#(cyc),arrowY#(cyc),arrowZ#(cyc),6) 
   ;gravity
   If arrowY#(cyc)=arrowOldY#(cyc) And arrowGravity#(cyc)<0 Then arrowGravity#(cyc)=0 
   If arrowGravity#(cyc)>-8 Then arrowGravity#(cyc)=arrowGravity#(cyc)-0.125
   MoveEntity arrow(cyc),0,arrowGravity#(cyc),0
   ;splash through water
   If arrowY#(cyc)<0 And arrowOldY#(cyc)>0
    ProduceSound(arrow(cyc),sSplash(Rnd(1,2)),11025,0.5)
    CreateSpurt(arrowX#(cyc),arrowY#(cyc),arrowZ#(cyc),1,5,6)
   EndIf
   ;ground contact
   If arrowY#(cyc)<TerrainY(wTerrain,arrowX#(cyc),0,arrowZ#(cyc))+5.0
    If arrowState(cyc)=1
     ProduceSound(arrow(cyc),sArrow,22050,0)
     CreateSpurt(arrowX#(cyc),arrowY#(cyc)-3.0,arrowZ#(cyc),2,5,4)
    EndIf
    RotateEntity arrow(cyc),EntityPitch(arrow(cyc))+Rnd(0,45),EntityYaw(arrow(cyc))+Rnd(-45,45),EntityRoll(arrow(cyc))+Rnd(-45,45)
    arrowState(cyc)=3 : arrowTim(cyc)=0
   EndIf
   ;scenery contact
   If arrowState(cyc)=1
    For count=1 To CountCollisions(arrow(cyc))
     If CollisionEntity(arrow(cyc),count)>0 And CollisionEntity(arrow(cyc),count)=wArchitect
      ProduceSound(arrow(cyc),sArrow,22050,0)
      CreateSpurt(arrowX#(cyc),arrowY#(cyc)-3.0,arrowZ#(cyc),2,5,4)
      arrowA#(cyc)=arrowA#(cyc)+Rnd(90,270)
      arrowGravity#(cyc)=1.0 : arrowFlight#(cyc)=arrowFlight#(cyc)/10
      If arrowFlight#(cyc)<0.2 Then arrowFlight#(cyc)=0.2
      arrowState(cyc)=2
     EndIf
    Next
   EndIf
   ;human contact
   For v=1 To no_plays
    range=10
    If AttackViable(v)=3 Then range=15
    If ArrowProximity(cyc,v,range) And arrowY#(cyc)=>pY#(v) And arrowY#(cyc)=<EntityY(FindChild(p(v),"Head"),1)+5 And AttackViable(v)>0 And arrowSting(cyc,v)=1 And arrowSting(cyc,0)=1
     blocked=0 : checkA#=CleanAngle#(arrowA#(cyc)+180)
     If pAnim(v)=>74 And pAnim(v)=<76 And SatisfiedAngle(pA#(v),checkA#,90) Then blocked=1
     If blocked=0 
      ProduceSound(arrow(cyc),sArrow,22050,0)  
      ProduceSound(p(v),sPain(Rnd(1,8)),22050,0) 
      If AttackViable(v)<>3 Then CreateSpurt(pX#(v),arrowY#(cyc)-5,pZ#(v),1,5,99) 
      If AttackViable(v)=3 Then CreateSpurt(arrowX#(cyc),arrowY#(cyc)-5,arrowZ#(cyc),1,5,99) 
      ScarArea(v,arrowX#(cyc),arrowY#(cyc),arrowZ#(cyc),optHealth)
      pHealth(v)=pHealth(v)-1 : pHP(v)=pHP(v)-1
      pHurtA#(v)=arrowA#(cyc) : pStagger#(v)=0.5
      If AttackViable(v)=>1 And AttackViable(v)=<2
       If arrowY#(cyc)=>pY#(v)+20 Then ChangeAnim(v,70)
       If arrowY#(cyc)<pY#(v)+20 Then ChangeAnim(v,71)
       randy=Rnd(0,3)
       If randy=0 And arrowY#(cyc)=>pY#(v)+20 Then pDazed(v)=Rnd(50,200)
       pDT(v)=(150-pHealth(v))*2
      EndIf
      If AttackViable(v)=3 Then GroundReaction(v) : pDT(v)=pDT(v)-10 : arrowDip#(cyc)=arrowDip#(cyc)+45
      arrowGravity#(cyc)=0 : arrowFlight#(cyc)=0
     EndIf
     If blocked=1
      ProduceSound(arrow(cyc),sImpact(Rnd(4,5)),22050,0)
      CreateSpurt(pX#(v),arrowY#(cyc)-5,pZ#(v),1,5,4)  
      If pWeapon(v)>0 And pShield(v)=0 Then ProduceSound(p(v),weapSound(weapType(pWeapon(v))),22050,0) : DropWeapon(v,1,10)
      If pShield(v)>0 Then ProduceSound(p(v),weapSound(weapType(pShield(v))),22050,0) : ScarWeapon(pShield(v),10) : DropWeapon(v,2,10)
      If pWeapon(v)=0 And pShield(v)=0 Then pHealth(v)=pHealth(v)-Rnd(0,1) : pHP(v)=pHP(v)-Rnd(0,1)
      arrowA#(cyc)=arrowA#(cyc)+Rnd(90,270)
      arrowGravity#(cyc)=1.0 : arrowFlight#(cyc)=arrowFlight#(cyc)/10
      If arrowFlight#(cyc)<0.2 Then arrowFlight#(cyc)=0.2
     EndIf
     arrowSting(cyc,v)=0
     arrowSting(cyc,0)=0
     arrowState(cyc)=2
    EndIf
   Next
  EndIf
  ;remove
  arrowTim(cyc)=arrowTim(cyc)+1
  If arrowState(cyc)=>2 Or arrowTim(cyc)>1000
   If arrowTim(cyc)>200 Then arrowState(cyc)=0 : HideEntity arrow(cyc)
  EndIf 
 Next
End Function

;-----------------------------------------------------------------
;///////////////////////// BULLETS ///////////////////////////////
;-----------------------------------------------------------------

;LOAD BULLETS
Function LoadBullets()
 For cyc=1 To no_bullets
  bullet(cyc)=CreatePivot()
  EntityType bullet(cyc),4,0
  EntityRadius bullet(cyc),1,1
  HideEntity bullet(cyc)
  bulletState(cyc)=0
 Next
End Function

;FIRE BULLET
Function FireBullet(cyc)
 ;decrement ammo
 weapAmmo(pWeapon(cyc))=weapAmmo(pWeapon(cyc))-1
 If weapAmmo(pWeapon(cyc))<0 Then weapAmmo(pWeapon(cyc))=0
 weapClip(pWeapon(cyc))=weapClip(pWeapon(cyc))-1
 If weapClip(pWeapon(cyc))<0 Then weapClip(pWeapon(cyc))=0
 ;find slot
 v=0
 For count=1 To no_bullets
  If bulletState(count)=0 Then v=count
 Next
 If v=0 Then v=Rnd(1,no_bullets)
 ;initiate bullet
 If weapStyle(weapType(pWeapon(cyc)))=3 
  limb=FindChild(p(cyc),"FlameB")
  PositionEntity bullet(v),EntityX(limb,1),EntityY(limb,1),EntityZ(limb,1)
  bulletXA#(v)=-EntityPitch(limb,1) : bulletYA#(v)=EntityYaw(limb,1)+90 : bulletZA#(v)=EntityRoll(limb,1)
 EndIf
 If weapStyle(weapType(pWeapon(cyc)))=4
  limb=FindChild(p(cyc),"FlameA")
  PositionEntity bullet(v),EntityX(limb,1),EntityY(limb,1),EntityZ(limb,1)
  bulletXA#(v)=EntityPitch(limb,1) : bulletYA#(v)=EntityYaw(limb,1)+90 : bulletZA#(v)=EntityRoll(limb,1) 
 EndIf
 bulletState(v)=1 : bulletTim(v)=0
 ShowEntity bullet(v)
End Function

;BULLET CYCLE
Function BulletCycle()
For cyc=1 To no_bullets
 If bulletState(cyc)=1
  For depth=1 To 10
   ;honour collision detection 
   bulletX#(cyc)=EntityX(bullet(cyc))
   bulletY#(cyc)=EntityY(bullet(cyc))
   bulletZ#(cyc)=EntityZ(bullet(cyc))
   ;flight
   RotateEntity bullet(cyc),bulletXA#(cyc),bulletYA#(cyc),bulletZA#(cyc)
   MoveEntity bullet(cyc),0,0,10
   ;terrain contact
   groundY#=TerrainY(wTerrain,bulletX#(cyc),0,bulletZ#(cyc))
   If bulletY#(cyc)<groundY#+5 And bulletState(cyc)=1
    randy=Rnd(0,1)
    If randy=0 Then ProduceSound(bullet(cyc),sRicochet(Rnd(1,3)),22050,Rnd(0.1,1.0))
    ProduceSound(bullet(cyc),sImpact(Rnd(4,5)),22050,0)
    CreateSpurt(bulletX#(cyc),groundY#,bulletZ#(cyc),0,5,4)
    MakeCrater(bulletX#(cyc),bulletZ#(cyc),0)
    bulletState(cyc)=0 : HideEntity bullet(cyc) 
   EndIf 
   ;scenery contact
   If bulletState(cyc)=1
    For count=1 To CountCollisions(bullet(cyc))
     If CollisionEntity(bullet(cyc),count)>0 And CollisionEntity(bullet(cyc),count)=wArchitect
      ProduceSound(bullet(cyc),sRicochet(Rnd(1,3)),22050,0)
      ProduceSound(bullet(cyc),sImpact(Rnd(4,5)),22050,0)
      CreateSpurt(bulletX#(cyc),bulletY#(cyc)-5,bulletZ#(cyc),0,5,4)
      bulletState(cyc)=0 : HideEntity bullet(cyc) 
     EndIf
    Next
   EndIf
   ;human contact
   For v=1 To no_plays
    range=10
    If AttackViable(v)=3 Then range=20
    If bulletX#(cyc)>pX#(v)-range And bulletX#(cyc)<pX#(v)+range And bulletZ#(cyc)>pZ#(v)-range And bulletZ#(cyc)<pZ#(v)+range And bulletY#(cyc)=>pY#(v) And bulletY#(cyc)=<EntityY(FindChild(p(v),"Head"),1)+5
     If AttackViable(v)>0 And bulletState(cyc)=1
      blocked=0 : checkA#=CleanAngle#(bulletYA#(cyc)+180)
      If pAnim(v)=>74 And pAnim(v)=<76 And SatisfiedAngle(pA#(v),checkA#,90) Then blocked=1
      If blocked=0
       ProduceSound(p(v),sImpact(Rnd(4,5)),22050,0)
       ProduceSound(p(v),sArrow,22050,0)
       ProduceSound(p(v),sPain(Rnd(1,8)),22050,0)
       CreateSpurt(pX#(v),bulletY#(cyc)-5,pZ#(v),0,5,99)
       ScarArea(v,bulletX#(cyc),bulletY#(cyc)-5,bulletZ#(cyc),optHealth)
       CreatePool(bulletX#(cyc),bulletZ#(cyc),Rnd(2.0,8.0),1,1)
       If AttackViable(v)=>1 And AttackViable(v)=<2
        If bulletY#(cyc)=>pY#(v)+20 And pAnim(v)<>70 Then ChangeAnim(v,70)
        If bulletY#(cyc)<pY#(v)+20 And pAnim(v)<>71 Then ChangeAnim(v,71)
        pDT(v)=(150-pHealth(v))*2
       EndIf 
       If AttackViable(v)=3 And pAnim(v)<>72 And pAnim(v)<>73 Then GroundReaction(v) : pDT(v)=pDT(v)-10
       pHealth(v)=pHealth(v)-1 : pHP(v)=pHP(v)-1 
      EndIf
      If blocked=1 
       If pWeapon(v)>0 And pShield(v)=0 Then ProduceSound(p(v),weapSound(weapType(pWeapon(v))),22050,0)
       If pShield(v)>0 Then ProduceSound(p(v),weapSound(weapType(pShield(v))),22050,0) : ScarWeapon(pShield(v),10)
       ProduceSound(p(v),sImpact(Rnd(4,5)),22050,0)
       ProduceSound(p(v),sRicochet(Rnd(1,3)),22050,Rnd(0.1,1.0))
       CreateSpurt(pX#(v),bulletY#(cyc)-5,pZ#(v),0,5,4)
       For limb=4 To 29
        If pWeapon(v)=0 And pShield(v)=0 Then ScarLimb(v,limb,10)
       Next
       If pWeapon(v)=0 And pShield(v)=0 Then pHealth(v)=pHealth(v)-Rnd(0,1) : pHP(v)=pHP(v)-Rnd(0,1)
      EndIf
      pHurtA#(v)=bulletYA#(cyc) : pStagger#(v)=0.6 
      bulletState(cyc)=0 : HideEntity bullet(cyc) 
     EndIf
    EndIf
   Next 
  Next
  ;range limit
  bulletTim(cyc)=bulletTim(cyc)+1
  If bulletTim(cyc)>5 Then bulletState(cyc)=0 : HideEntity bullet(cyc)
 EndIf
Next
End Function

;--------------------------------------------------------------
;////////////////// RELATED FUNCTIONS /////////////////////////
;--------------------------------------------------------------

;ATTAIN WEAPON
Function AttainWeapon(cyc,v)
 ;bind to player
 If weapStyle(weapType(v))=2 Then pShield(cyc)=v Else pWeapon(cyc)=v
 weapCarrier(v)=cyc
 weapMineTim(v)=0
 ;texturing issues
 If weapTex(weapType(v))>0
  EntityTexture FindChild(p(cyc),weapFile$(weapType(v))),weapTex(weapType(v))
 EndIf
 EntityShininess FindChild(p(cyc),weapFile$(weapType(v))),weapShiny#(weapType(v)) 
 ;switch display
 ShowEntity FindChild(p(cyc),weapFile$(weapType(v))) 
 HideEntity weap(v) : weapOldScar(v)=-1 
End Function

;DROP WEAPON
Function DropWeapon(cyc,hand,chance) ;0=either, 1=weapon, 2=shield
 ;establish shield or weapon
 v=0 
 If hand=1 And pWeapon(cyc)>0 Then v=pWeapon(cyc)
 If hand=2 And pShield(cyc)>0 Then v=pShield(cyc)
 If hand=0
  If pWeapon(cyc)>0 Or pShield(cyc)>0
   v=0
   Repeat
    randy=Rnd(1,2) 
    If randy=1 And pWeapon(cyc)>0 Then v=pWeapon(cyc)
    If randy=2 And pShield(cyc)>0 Then v=pShield(cyc)
   Until v>0
  EndIf
 EndIf
 ;risk dropping
 randy=Rnd(0,chance)
 If randy=0 And v>0
  ProduceSound(p(cyc),sShuffle(Rnd(1,3)),44100,0.5)
  If weapY#(v)<pY#(cyc)+10 Then weapY#(v)=pY#(cyc)+10
  If pAnim(cyc)=83 And pAnimTim(cyc)>10 Then weapFlightA#(v)=pA#(cyc)+135 Else weapFlightA#(v)=pA#(cyc)+315
  If weapStyle(weapType(v))=2
   If pAnim(cyc)=83 And pAnimTim(cyc)>10 Then weapFlightA#(v)=pA#(cyc)+270 Else weapFlightA#(v)=pA#(cyc)+45
  EndIf
  weapGravity#(v)=1.0 : weapFlight#(v)=0.5
  weapCarrier(v)=0 
  If weapStyle(weapType(v))=2 Then pShield(cyc)=0 Else pWeapon(cyc)=0  
  HideEntity FindChild(p(cyc),weapFile$(weapType(v)))
  ShowEntity weap(v) : weapOldScar(v)=-1
  For count=1 To no_plays
   weapSting(v,count)=0
  Next
 EndIf
End Function

;THROW WEAPON
Function ThrowWeapon(cyc)
 v=pWeapon(cyc)
 If v=0 Then v=pShield(cyc)
 If v>0
  ;reset state
  weapFlightA#(v)=pA#(cyc) : weapFlight#(v)=1.5+weapGravity#(v)
  If weapStyle(weapType(v))=7
   weapFlight#(v)=weapFlight#(v)+(weapFlight#(v)/4) 
   weapGravity#(v)=weapGravity#(v)-(weapGravity#(v)/3)
   weapA#(v)=pA#(cyc)+180
  EndIf
  weapCarrier(v)=0
  If weapStyle(weapType(v))=2 Then pShield(cyc)=0 Else pWeapon(cyc)=0 
  HideEntity FindChild(p(cyc),weapFile$(weapType(v)))
  ShowEntity weap(v) : weapOldScar(v)=-1
  ;make potent
  For count=1 To no_plays
   weapSting(v,count)=1
  Next
  weapSting(v,cyc)=0 
  If weapStyle(weapType(v))=6 Then weapClip(v)=1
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
 If randy=<10 And weapScar(cyc)>1 And weapY#(cyc)<0
  weapScar(cyc)=weapScar(cyc)-1
  CreateParticle(weapX#(cyc),weapY#(cyc),weapZ#(cyc),3)
 EndIf 
 If weapScar(cyc)<0 Then weapScar(cyc)=0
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

;FIND NEAREST WEAPON
Function NearestWeapon(cyc) 
 value=0 : hi#=9999
 If no_weaps>0
  For v=1 To no_weaps 
   distance#=GetDistance#(pX#(cyc),pZ#(cyc),weapX#(v),weapZ#(v))
   If distance#<hi# And weapCarrier(v)=0 And pWeaponTim(cyc,v)=0 And weapState(v)=1 And weapMineTim(v)=0 Then value=v : hi#=distance#
  Next
 EndIf
 Return value
End Function

;WEAPON SEARCH CONFLICT
Function WeaponConflict(cyc)
 conflict=0
 For v=1 To no_plays
  If pWeapFoc(v)=pWeapFoc(cyc) And pTeam(v)=pTeam(cyc) And pControl(v)=0 And pAnim(v)<20
   If GetDistance#(pX#(cyc),pZ#(cyc),weapX#(pWeapFoc(cyc)),weapZ#(pWeapFoc(cyc)))>GetDistance#(pX#(v),pZ#(v),weapX#(pWeapFoc(cyc)),weapZ#(pWeapFoc(cyc)))
    conflict=1
   EndIf
  EndIf
 Next
 Return conflict
End Function

;WEAPON IN PROXIMITY?
Function WeaponProximity(cyc,v,range)
 value=0
 If weapState(v)=1 And pY#(cyc)>weapY#(v)-30 And pY#(cyc)<weapY#(v)+30
  If pX#(cyc)>weapX#(v)-range And pX#(cyc)<weapX#(v)+range And pZ#(cyc)>weapZ#(v)-range And pZ#(cyc)<weapZ#(v)+range Then value=1
 EndIf
 Return value
End Function

;ARROW PROXIMITY
Function ArrowProximity(cyc,v,range)
 value=0
 If arrowX#(cyc)>pX#(v)-range And arrowX#(cyc)<pX#(v)+range And arrowZ#(cyc)>pZ#(v)-range And arrowZ#(cyc)<pZ#(v)+range
  value=1
 EndIf
 Return value
End Function

;FIND (SPONTANEOUS) WEAPON IMPACT
Function WeaponImpact(cyc,v,blocked)
 w=pWeapon(cyc)
 If pAnim(cyc)=33 And pWeapon(cyc)=0 And pShield(cyc)>0 Then w=pShield(cyc)
 If w>0
  ;effect
  ProduceSound(p(v),weapSound(weapType(w)),22050,0)
  If weapStyle(weapType(w))=7 Then ProduceSound(p(v),sArrow,22050,0)
  ScarArea(v,pX#(v),EntityY(pLimb(cyc,19),1),pZ#(v),optHealth)
  If CountScars(v)=>2 Then ScarWeapon(w,5) : CreatePool(pX#(v),pZ#(v),Rnd(2.0,8.0),1,1)
  ;damage
  If blocked=1
   pHealth(v)=pHealth(v)-1
   pHP(v)=pHP(v)-1
  Else
   pHealth(v)=pHealth(v)-Rnd(1,weapDamage(weapType(w)))
   pHP(v)=pHP(v)-Rnd(1,weapDamage(weapType(w)))
   pDT(v)=pDT(v)+(weapDamage(weapType(w))*10)
  EndIf
 EndIf
End Function

;FIND SMASHES
Function FindSmashes(cyc)
 ;weapon contact
 For v=1 To no_weaps
  range=weapSize#(weapType(v))+(weapSize#(weapType(v))/2)
  If weapState(v)=1 And WeaponProximity(cyc,v,range) And pY#(cyc)>weapY#(v)-5 And weapCarrier(v)=0
   ProduceSound(p(cyc),sPain(Rnd(1,8)),22050,0)
   ProduceSound(weap(v),weapSound(weapType(v)),22050,0)
   CreateSpurt(weapX#(v),weapY#(v),weapZ#(v),3,10,99)
   ScarArea(cyc,weapX#(v),pY#(cyc),weapZ#(v),5)
   If CountScars(cyc)=>2 Then ScarWeapon(v,1) : CreatePool(weapX#(v),weapZ#(v),Rnd(3.0,10.0),2,1)
   If weapStyle(weapType(v))<>6 Then Animate weap(v),3,2.0,0,1
   weapA#(v)=weapA#(v)+Rnd(-30,30)
   weapX#(v)=weapX#(v)+Rnd(-2,2) : weapZ#(v)=weapZ#(v)+Rnd(-2,2)
   pHealth(cyc)=pHealth(cyc)-Rnd(1,weapDamage(weapType(v)))
   pDT(cyc)=pDT(cyc)+(10*weapDamage(weapType(v)))
   RiskInjury(cyc,100)
   ExplodeWeapon(v,-1)
  EndIf
 Next
 ;human contact
 For v=1 To no_plays
  If InProximity(cyc,v,20) And AttackViable(v)=3
   ProduceSound(p(cyc),sPain(Rnd(1,8)),22050,0)
   ProduceSound(p(v),sPain(Rnd(1,8)),22050,0)
   ProduceSound(p(v),sImpact(6),22050,0)
   CreateSpurt(pX#(cyc),pY#(v),pZ#(cyc),3,10,99)
   ScarArea(cyc,pX#(cyc),pY#(v),pZ#(cyc),10)
   ScarArea(v,pX#(cyc),pY#(v),pZ#(cyc),10)
   GroundReaction(v) : pDT(cyc)=pDT(cyc)+50
   pHealth(cyc)=pHealth(cyc)-1
   pHealth(v)=pHealth(v)-1
   RiskInjury(cyc,200)
   RiskInjury(v,200)
  EndIf
 Next
End Function

;EXPLODE WEAPON
Function ExplodeWeapon(cyc,chance)
 randy=Rnd(0,chance)
 If randy=0 And weapStyle(weapType(cyc))=6 And (weapClip(cyc)>0 Or chance<0)
  ;explode
  CreateExplosion(weap(cyc),weapX#(cyc),weapY#(cyc),weapZ#(cyc),10)
  ;relocate
  weapMineTim(cyc)=0
  weapAmmo(cyc)=weapAmmo(cyc)-20
  If weapAmmo(cyc)<0 Then weapAmmo(cyc)=0
  weapClip(cyc)=0
  If weapAmmo(cyc)>0
   weapX#(cyc)=Rnd(-500,500) : weapZ#(cyc)=Rnd(-500,500)
   weapA#(cyc)=Rnd(0,360) : weapY#(cyc)=400 
   PositionEntity weap(cyc),weapX#(cyc),weapY#(cyc),weapZ#(cyc)
   RotateEntity weap(cyc),0,weapA#(cyc),0
   Animate weap(cyc),3,-1.0,0,1
  Else
   weapState(cyc)=0
   HideEntity weap(cyc)
  EndIf
 EndIf
End Function