;///////////////////////////////////// BOOKING MPIRE ////////////////////////////////////
;-------------------------- ITEM & SCENERY FUNCTIONS --------------------------------

;iiiiiiiiiiiiiiiiiiiiiiiii ITEM CYCLE iiiiiiiiiiiiiiiiiiiiiiiiiiiiii
Function ItemCycle()
	For cyc=1 To no_items
	 ;fall off edge of stage
	 If InConfines(iX#(cyc),iZ#(cyc),-5)=0 And iY#(cyc)>wGround# And iCarrier(cyc)=0 And iAnim(cyc)=0
	  iAnim(cyc)=10 : iAnimTim(cyc)=0 : iGround#(cyc)=wGround#
	 EndIf
	 ;drop
	 If iAnim(cyc)=10 Or iAnim(cyc)=11
	  iY#(cyc)=iY#(cyc)-1.26 : iA#(cyc)=iA#(cyc)+0.5
	  If iAnim(cyc)=11 ;drift
	   MoveEntity i(cyc),0,0,1
	   iX#(cyc)=EntityX(i(cyc)) : iZ#(cyc)=EntityZ(i(cyc))
	  EndIf
	  If iGround#(cyc)<wGround# Then iGround#(cyc)=wGround#
	  If iY#(cyc)<iGround#(cyc)
	   ProduceSound(sImpact1,22000,1)
	   iY#(cyc)=iGround#(cyc) : iAnim(cyc)=0
	  EndIf
	 EndIf
	 ;burn
     If iBurning(cyc)=1
      randy=Rnd(0,3)
      If randy=0 
       For count=1 To CountChildren(i(cyc))
        randy=Rnd(1,2)
        EntityTexture GetChild(i(cyc),count),tFlames(randy)
        RotateTexture tFlames(randy),Rnd(-3,3)
       Next
      EndIf
      randy=Rnd(0,1000)
      If randy=0 Then ExtinguishItem(cyc) 
     EndIf
     ;world limits
     If iCarrier(cyc)=0
 	  If iX#(cyc)>wEast# Then iX#(cyc)=wEast#
 	  If iX#(cyc)<wWest# Then iX#(cyc)=wWest#
 	  If iZ#(cyc)<wSouth# Then iZ#(cyc)=wSouth#
 	  If iZ#(cyc)>wNorth# Then iZ#(cyc)=wNorth#
     EndIf
     ;tv screens
     If iType(cyc)=10 And iState(cyc)=0 And iBurning(cyc)=0 And optVideo=2 And blockVideo=0
	  randy=Rnd(0,80)
	  If randy=0 Then iScreen(cyc)=Rnd(0,13)
	  If iScreen(cyc)=7 Then iScreen(cyc)=5
	  If iScreen(cyc)=8 Then iScreen(cyc)=6
	  If iScreen(cyc)=>11 Then iScreen(cyc)=9
      If iScreen(cyc)<>iOldScreen(cyc) Then EntityTexture FindChild(i(cyc),"Screen"),tVideo(iScreen(cyc)) : iOldScreen(cyc)=iScreen(cyc)
	  randy=Rnd(0,2)
	  If randy=0 And iScreen(cyc)=9 Then RotateTexture tVideo(iScreen(cyc)),Rnd(-3,3)
	 EndIf
	 ;display
	 If iCarrier(cyc)>0 Then PositionEntity i(cyc),iX#(cyc),iY#(cyc)+Elevate#(iCarrier(cyc)),iZ#(cyc) Else PositionEntity i(cyc),iX#(cyc),iY#(cyc),iZ#(cyc)
	 RotateEntity i(cyc),0,iA#(cyc),0
	Next
End Function
	
;wwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwww WEAPON CYCLE wwwwwwwwwwwwwwwwwwwwwwwwww
Function WeaponCycle()
	For cyc=1 To no_weaps
	 weapOldX#(cyc)=weapX#(cyc) : weapOldZ#(cyc)=weapZ#(cyc)
	 ;burn
     If weapBurning(cyc)=1
      randy=Rnd(0,3)
      If randy=0 
       For count=1 To CountChildren(weap(cyc))
        randy=Rnd(1,2)
        EntityTexture GetChild(weap(cyc),count),tFlames(randy)
        RotateTexture tFlames(randy),Rnd(-3,3)
       Next
      EndIf
      randy=Rnd(0,1000)
      If randy=0 And weapCarrier(cyc)=0
       For count=1 To CountChildren(weap(cyc))
        EntityTexture GetChild(weap(cyc),count),tFlames(0)
        RotateTexture tFlames(0),0
       Next
       StopChannel weapFireChannel(cyc)
       weapBurning(cyc)=0 : weapBurnt(cyc)=1
      EndIf
     EndIf
	 ;fall
	 If weapAnim(cyc)=10
	  If weapAnimTim(cyc)=0 Then Animate weap(cyc),3,Rnd(1,3)
	  weapY#(cyc)=weapY#(cyc)-1.25 : weapA#(cyc)=weapA#(cyc)+5
	  If weapY#(cyc)<weapGround#(cyc)
	   ProduceSound(weapSound(weapType(cyc)),22000,0)
	   weapY#(cyc)=weapGround#(cyc) : weapAnim(cyc)=0
	  EndIf
	 EndIf
	 ;fly
	 If weapAnim(cyc)=20 Or weapAnim(cyc)=22
	  If weapAnimTim(cyc)=0 Then Animate weap(cyc),3,Rnd(1,3)
	  If weapFlight#(cyc)>-3 Then weapFlight#(cyc)=weapFlight#(cyc)-0.2
      If weapY#(cyc)>weapGround#(cyc) Then weapY#(cyc)=weapY#(cyc)+weapFlight#(cyc)
	  PositionEntity weap(cyc),weapX#(cyc),weapY#(cyc),weapZ#(cyc)
	  MoveEntity weap(cyc),0,0,weapFlySpeed#(cyc)
	  weapX#(cyc)=EntityX(weap(cyc)) : weapZ#(cyc)=EntityZ(weap(cyc))
	  If InConfines(weapX#(cyc),weapZ#(cyc),-10) Then weapGround#(cyc)=wStage# Else weapGround#(cyc)=wGround#
	  If weapAnimTim(cyc)>4 And weapAnim(cyc)<>22 Then hostility=1 Else hostility=0
	  If weapAnimTim(cyc)>1 And weapBurning(cyc)=1 Then Spurt(weapX#(cyc),weapY#(cyc),weapZ#(cyc),-1)
	  FlyingWeaponCollide(cyc,hostility)
	  If weapY#(cyc)=<weapGround#(cyc)
	   If weapBurning(cyc)=1 Then PlaySound sBurn
	   Spurt(weapX#(cyc),weapY#(cyc)+4,weapZ#(cyc),-1)
	   ProduceSound(weapSound(weapType(cyc)),22000,0)
	   weapFlySpeed#(cyc)=weapFlySpeed#(cyc)/2 : weapA#(cyc)=weapA#(cyc)+Rnd(-30,30)
	   weapY#(cyc)=weapGround#(cyc) : weapAnim(cyc)=21 : weapAnimTim(cyc)=0
       If hostility=1 Then RiskExplode(cyc,-1)
	  EndIf
	 EndIf
	 ;bounce
	 If weapAnim(cyc)=21
	  If weapAnimTim(cyc)=0 Then Animate weap(cyc),3,Rnd(1,3) : weapFlight#(cyc)=Rnd(1.0,2.5) : weapY#(cyc)=weapGround#(cyc)+0.2
	  If weapFlight#(cyc)>-3 Then weapFlight#(cyc)=weapFlight#(cyc)-0.2
      If weapY#(cyc)>weapGround#(cyc) Then weapY#(cyc)=weapY#(cyc)+weapFlight#(cyc)
	  PositionEntity weap(cyc),weapX#(cyc),weapY#(cyc),weapZ#(cyc)
	  MoveEntity weap(cyc),0,0,weapFlySpeed#(cyc)
	  weapX#(cyc)=EntityX(weap(cyc)) : weapZ#(cyc)=EntityZ(weap(cyc))
	  If InConfines(weapX#(cyc),weapZ#(cyc),-10) Then weapGround#(cyc)=wStage# Else weapGround#(cyc)=wGround#
	  FlyingWeaponCollide(cyc,0)
	  If weapY#(cyc)=<weapGround#(cyc)
	   ProduceSound(weapSound(weapType(cyc)),22000,0.3)
	   weapY#(cyc)=weapGround#(cyc) : weapAnim(cyc)=0
	   For count=1 To no_plays
	    weapHit(cyc,count)=0
	   Next
	  EndIf
	 EndIf
	 ;explode relocation
	 If weapAnim(cyc)=50
	  weapY#(cyc)=wGround#-50
	  If weapAnimTim(cyc)>200 Then RelocateWeapon(cyc) : weapAnim(cyc)=0 : weapAnimTim(cyc)=0
	 EndIf
	 weapAnimTim(cyc)=weapAnimTim(cyc)+1
	 ;display
	 PositionEntity weap(cyc),weapX#(cyc),weapY#(cyc),weapZ#(cyc)
	 RotateEntity weap(cyc),0,weapA#(cyc),0
	Next
End Function
	
;xxxxxxxxxxxxxxxxxxxxxxxxxxx EXPLOSION LIFE CYCLE xxxxxxxxxxxxxxxxxxx
Function ExplosionCycle()
	For cyc=1 To no_explodes
     If exOut(cyc)=1
      exTim(cyc)=exTim(cyc)+1
      If exTim(cyc)=1 Then Animate ex(cyc),3,0.5,0,0
      If exTim(cyc)=>125
       exY#(cyc)=wGround#-100 : exTim(cyc)=0 : exOut(cyc)=0
       HideEntity ex(cyc)
      EndIf
      ;fade
      If exAlpha#(cyc)>0 Then exAlpha#(cyc)=exAlpha#(cyc)-0.0175
      EntityAlpha FindChild(ex(cyc),"Burst"),exAlpha#(cyc)
      ;DESTRUCTION
      If exTim(cyc)=3
       If exType(cyc)>1 Then Gore(exX#(cyc),exY#(cyc),exZ#(cyc),Rnd(10,15),exType(cyc)) ;pools
       ;humans
       For v=1 To no_plays
        If pX#(v)<exX#(cyc)+25 And pX#(v)>exX#(cyc)-25 And pZ#(v)<exZ#(cyc)+25 And pZ#(v)>exZ#(cyc)-25 And pY#(v)>exY#(cyc)-25 And pY#(v)<exY#(cyc)+25
	     PlaySound sPain(3) : ProduceSound(sHit(4),11000,0)
	     pAnim(v)=Rnd(30,33) : pAnimTim(v)=0 : entScore=entScore+5
	     pX#(v)=pX#(v)+Rnd(-10,10) : pZ#(v)=pZ#(v)+Rnd(-10,10) : pYA#(v)=pYA#(v)+Rnd(-60,60)
	     pHP(v)=pHP(v)-10 : pDT(v)=pDT(v)+Rnd(50,125) : pDazeTim(v)=Rnd(50,300)
	     If exType(cyc)=>2 And pBurning(v)=1
	      Spurt(pX#(v),pY#(v)+15,pZ#(v),0) : Gore(pX#(v),pY#(v),pZ#(v),Rnd(2,12),1)
	      ExtinguishPlayer(v)
	     EndIf
	     If exType(cyc)=1
	      entScore=entScore+3 : entHardcore=entHardcore+5
	      Spurt(pX#(v),pY#(v)+15,pZ#(v),Rnd(0,2))
	      pHealth(v)=pHealth(v)-Rnd(10,25) : pDT(v)=pDT(v)+Rnd(50,100)
	      Scar(v,25) : Injure(v,10) : Blade(v,2)
	      randy=Rnd(0,5)
          If randy=0 Then IgnitePlayer(v)
         EndIf
         If exType(cyc)=3 Then ProduceSound(sBleed,22000,0)
	    EndIf
	   Next
	   ;items
	   For v=1 To no_items
	    If iX#(v)<exX#(cyc)+25 And iX#(v)>exX#(cyc)-25 And iZ#(v)<exZ#(cyc)+25 And iZ#(v)>exZ#(cyc)-25 And iY#(v)>exY#(cyc)-25 And iY#(v)<exY#(cyc)+25 And iCarrier(v)=0
	     ProduceSound(iSound(iType(v)),22000,1)
    	 If iState(v)=0 Then iState(v)=1 : Animate i(v),3,1,0 Else Animate i(v),3,1.5,1
    	 iX#(v)=iX#(v)+Rnd(-15,15) : iZ#(v)=iZ#(v)+Rnd(-15,15) : iA#(v)=iA#(v)+Rnd(-90,90)
    	 If iType(v)=10 Then EntityTexture FindChild(i(v),"Screen"),tVideo(10)
         randy=Rnd(0,2)
         If randy=0 And exType(cyc)=1 Then IgniteItem(v)
         If exType(cyc)=>2 Then ExtinguishItem(v) 
         ShatterItem(v,1)
        EndIf
	   Next
	   ;weapons
	   For v=1 To no_weaps
	    If weapX#(v)<exX#(cyc)+25 And weapX#(v)>exX#(cyc)-25 And weapZ#(v)<exZ#(cyc)+25 And weapZ#(v)>exZ#(cyc)-25 And weapY#(v)>exY#(cyc)-25 And weapY#(v)<exY#(cyc)+25 And weapCarrier(v)=0 And weapAnim(v)<>50
	     ProduceSound(weapSound(weapType(v)),22000,1)
    	 Animate weap(v),3,Rnd(2,4)
    	 weapX#(v)=weapX#(v)+Rnd(-15,15) : weapZ#(v)=weapZ#(v)+Rnd(-15,15)
         weapA#(v)=weapA#(v)+Rnd(-90,90)
         randy=Rnd(0,2)
         If randy=0 And exType(cyc)=1 Then IgniteWeapon(v)
         If exType(cyc)=>2 Then ExtinguishWeapon(v)
        EndIf
	   Next
	   ;ropes
	   If exType(cyc)=1 Then BurnRopes(exX#(cyc),exY#(cyc),exZ#(cyc),20,1)
	   If exType(cyc)=>2 Then BurnRopes(exX#(cyc),exY#(cyc),exZ#(cyc),20,0)
      EndIf
      ;display
      exA#(cyc)=exA#(cyc)+3
      PositionEntity ex(cyc),exX#(cyc),exY#(cyc),exZ#(cyc)
	  RotateEntity ex(cyc),0,exA#(cyc),0
     EndIf
	Next
	;BLOOD CYCLE
	If optFX=>1
	 For cyc=1 To no_parts
      If partTim(cyc)<100
       partTim(cyc)=partTim(cyc)+1
       If partTim(cyc)>5 Then partY#(cyc)=partY#(cyc)-0.7 : partY#(cyc)=partY#(cyc)+0.5
       If partAlpha#(cyc)>0 Then partAlpha#(cyc)=partAlpha#(cyc)-0.02
       EntityAlpha part(cyc),partAlpha#(cyc)
       PositionEntity part(cyc),partX#(cyc),partY#(cyc),partZ#(cyc)
       If partTim(cyc)=5 And cyc=1 And partType(cyc)=1 Then Gore(partX#(cyc),partY#(cyc),partZ#(cyc),Rnd(2,6),1)
      EndIf
      If partTim(cyc)=100 Then HideEntity part(cyc)
     Next
    EndIf
    ;BLOOD POOL CYCLE
	If optFX=2 And optBlood=1
	 For cyc=1 To no_pools
      If poolSz#(cyc)=>1
       If poolAlpha#(cyc)>0 Then poolAlpha#(cyc)=poolAlpha#(cyc)-0.0005
       EntityAlpha pool(cyc),poolAlpha#(cyc)
       RotateEntity pool(cyc),90,poolA#(cyc),0
       PositionEntity pool(cyc),poolX#(cyc),poolY#(cyc),poolZ#(cyc)
       poolSz#(cyc)=poolSz#(cyc)-0.005
       ScaleSprite pool(cyc),poolSz#(cyc),poolSz#(cyc)
      EndIf
      If poolSz#(cyc)<1 Then HideEntity pool(cyc)
     Next
    EndIf
End Function

;//////////////////// CHECK FOR SMASHES ////////////////////////////
Function Smash(cyc,x#,z#)
 If pProjection(cyc)=2 Then y#=wGround# Else y#=pY#(cyc)
 ;ITEMS
 For v=1 To no_items
  If x#<iX#(v)+30 And x#>iX#(v)-30 And z#<iZ#(v)+30 And z#>iZ#(v)-30 And y#>iY#(v)-10 And y#<iY#(v)+10
   If iType(v)=0 And iState(v)=0 Then ranger=2 Else ranger=0
   If ItemCollide(cyc,v,x#,z#,ranger)=1
    ProduceSound(iSound(iType(v)),22000,1)
    If iType(v)=16 Then ProduceSound(sGlass,22000,0)
    If iExplodable(iType(v))=1 And iState(v)=0
     Spurt(x#,y#+6,z#,4)
     randy=Rnd(0,2)
     If randy=0 Then Explode(iX#(v),iY#(v),iZ#(v),iA#(v),1)
    EndIf
    If iState(v)=0 Then iState(v)=1 : Animate i(v),3,1,0 Else Animate i(v),3,1.5,1
    iX#(v)=iX#(v)+Rnd(-5,5) : iZ#(v)=iZ#(v)+Rnd(-5,5) : iA#(v)=iA#(v)+Rnd(-30,30)
    pHealth(cyc)=pHealth(cyc)-Rnd(1,iDamage(iType(v))) : pHP(cyc)=pHP(cyc)-5
    pDT(cyc)=pDT(cyc)+(15*iDamage(iType(v))) : Pop(cyc,Rnd(2,8),0)
    Blade(cyc,5) : Scar(cyc,iDamage(iType(v))) : Injure(cyc,100)
    Spurt(x#,y#+6,z#,1) : Gore(x#,y#,z#,Rnd(4,12),1)
    If iType(v)=10 Then EntityTexture FindChild(i(v),"Screen"),tVideo(10)
    If iBurning(v)=1
     PlaySound sBurn : PlaySound sPain(3)
     pHealth(cyc)=pHealth(cyc)-1 : pHP(cyc)=0
     pDT(cyc)=pDT(cyc)+50 : Pop(cyc,Rnd(2,9),0)
     Blade(cyc,10) : Scar(cyc,iDamage(iType(v)))
     Injure(cyc,100) : Spurt(x#,y#+6,z#,2)
     entHardcore=entHardcore+iDamage(iType(v))
     entScore=entScore+iDamage(iType(v))
     randy=Rnd(0,5)
     If randy=0 Then IgnitePlayer(cyc)
    EndIf
    If BloodSoaked(cyc)=1 And optBlood=1
     For count=1 To CountChildren(i(v))
      randy=Rnd(0,3)
      If randy=0 Then EntityTexture GetChild(i(v),count),tScar(Rnd(1,4)),0,2
     Next
    EndIf
    If iCarrier(v)>0 Then pAnim(iCarrier(v))=21 : pAnimTim(iCarrier(v))=0
    ShatterItem(v,1)
    entHardcore=entHardcore+iDamage(iType(v))
    entScore=entScore+iDamage(iType(v))
   EndIf
  EndIf
 Next
 ;WEAPONS
 For v=1 To no_weaps
  If WeaponCollide(cyc,v,x#,z#,-2)=1 And pAnim(cyc)<>60
   ProduceSound(weapSound(weapType(v)),22000,1)
   If weapType(v)=10 Or weapType(v)=11 Then ProduceSound(sImpact4,22000,1)
   Animate weap(v),3,Rnd(2,4)
   weapX#(v)=weapX#(v)+Rnd(-5,5) : weapZ#(v)=weapZ#(v)+Rnd(-5,5) : weapA#(v)=weapA#(v)+Rnd(-30,30)
   pHealth(cyc)=pHealth(cyc)-Rnd(1,weapDamage(weapType(v))) : pHP(cyc)=pHP(cyc)-1
   pDT(cyc)=pDT(cyc)+(10*weapDamage(weapType(v))) : Pop(cyc,Rnd(2,8),0)
   Blade(cyc,10) : Scar(cyc,weapDamage(weapType(v))) : Injure(cyc,200)
   Spurt(x#,y#+5,z#,1) : Gore(x#,y#,z#,Rnd(3,8),1)
   If weapBurning(v)=1
    PlaySound sBurn : PlaySound sPain(3) : Pop(cyc,Rnd(2,9),0)
    pHealth(cyc)=pHealth(cyc)-weapDamage(weapType(v)) : pHP(cyc)=0
    Blade(cyc,20) : Scar(cyc,weapDamage(weapType(v))) : Injure(cyc,200)
    Spurt(x#,y#+5,z#,2) : entHardcore=entHardcore+weapDamage(weapType(v))
    entScore=entScore+weapDamage(weapType(v))
   EndIf
   If BloodSoaked(cyc)=1
    For count=1 To CountChildren(weap(v))
     randy=Rnd(0,1)
     If randy=0 Then EntityTexture GetChild(weap(v),count),tScar(Rnd(1,4)),0,2
    Next
   EndIf
   RiskExplode(v,0)
   entHardcore=entHardcore+weapDamage(weapType(v))
   entScore=entScore+weapDamage(weapType(v))
  EndIf
 Next
 ;PLAYERS
 For v=1 To no_plays
  ;standing players
  If AttackViable(v)=1 And cyc<>v And pAnim(cyc)<>15 And pAnim(cyc)<>22 And pAnim(cyc)<>23
   If x#<pX#(v)+6 And x#>pX#(v)-6 And z#<pZ#(v)+6 And z#>pZ#(v)-6 And CurrY#(cyc)>pY#(v)-5 And CurrY#(cyc)<pY#(v)+10
	PlaySound sHit(3) : PlaySound sPain(3) : entScore=entScore+4
	pAnim(v)=21 : pAnimTim(v)=0 : Pop(cyc,Rnd(2,8),0)
	pHealth(v)=pHealth(v)-1 : pHP(v)=pHP(v)-10 : pHP(cyc)=0 
	Scar(cyc,1) : Scar(v,1) : Injure(cyc,100) : Injure(v,200)
   EndIf
  EndIf
  ;grounded players
  If StompViable(v)=1 And cyc<>v And pAnim(cyc)<>16
   If x#<pX#(v)+10 And x#>pX#(v)-10 And z#<pZ#(v)+10 And z#>pZ#(v)-10 And CurrY#(cyc)>pY#(v)-5 And CurrY#(cyc)<pY#(v)+10
	PlaySound sHit(3) : PlaySound sPain(3) : Pop(cyc,Rnd(2,8),0)
	GroundImpactChecks(v) : StompedAnims(v) : entScore=entScore+4
	pHealth(v)=pHealth(v)-1 : Scar(cyc,1) : Scar(v,1)
	Injure(cyc,50) : Injure(v,200)
    If pBurning(v)=1
     PlaySound sBurn : PlaySound sPain(3)
     pHealth(cyc)=pHealth(cyc)-1 : pHP(cyc)=0
     Scar(cyc,3) : Injure(cyc,200)
    EndIf
   EndIf
  EndIf
 Next
 ;CAGE
 If arenaCage=1 And InConfines(x#,z#,0)=1 And InConfines(x#,z#,-27)=0 And pAnim(cyc)<>15 And pAnim(cyc)<>17 And pAnim(cyc)<>64
  If arenaCage<>6 Then ProduceSound(sTrash,22000,1)
  If arenaCage=6 Then ProduceSound(sMessy,22000,1) 
  pHealth(cyc)=pHealth(cyc)-Rnd(1,5) : pHP(cyc)=pHP(cyc)-5
  pDT(cyc)=pDT(cyc)+50 : Pop(cyc,Rnd(2,8),0)
  Blade(cyc,5) : Scar(cyc,5) : Injure(cyc,150)
  Spurt(x#,pY#(cyc)+6,z#,1) : Spurt(x#,pY#(cyc)+6,z#,1) : cagetim=0
  If BloodSoaked(cyc)=1
   For count=1 To CountChildren(cage)
    randy=Rnd(0,4)
    If randy=0 Then EntityTexture GetChild(cage,count),tScar(Rnd(1,4)),0,2
   Next
  EndIf
  entHardcore=entHardcore+5 : entScore=entScore+5
 EndIf
End Function

;SHATTER ITEM
Function ShatterItem(cyc,style)
 If style=0 Then texturi=tGlass
 If style=1 And iType(cyc)=13 Then texturi=tShards1
 If style=1 And iType(cyc)<>13 Then texturi=tShards2
 If iType(cyc)=13 Then EntityTexture FindChild(i(cyc),"Glass"),texturi ;glass pane
 If iType(cyc)=14 ;glass box
  For count=1 To 6
   EntityTexture FindChild(i(cyc),"Face"+count),texturi
  Next
 EndIf
 If iType(cyc)=16 ;glass cabinet
  EntityTexture FindChild(i(cyc),"Box09"),texturi
  EntityTexture FindChild(i(cyc),"Box10"),texturi
 EndIf
End Function

;ITEM COLLISION
Function ItemCollide(cyc,v,x#,z#,offset#)
 value=0
 If pProjection(cyc)=2 Then y#=wGround# Else y#=pY#(cyc)
 If v<>pCarrying(cyc)
  PositionEntity dummy,iX#(v),iY#(v),iZ#(v)
  RotateEntity dummy,0,iA#(v),0
  MoveEntity dummy,-(iDimX#(iType(v))+offset#),0,0
  MoveEntity dummy,0,0,-(iDimZ#(iType(v))+offset#)
  ;find collision
  For countX=1 To (iDimX#(iType(v))+offset#)*2
   For countZ=1 To (iDimZ#(iType(v))+offset#)*2
    MoveEntity dummy,0,0,1
    If x#>EntityX(dummy)-3 And x#<EntityX(dummy)+3 And z#>EntityZ(dummy)-3 And z#<EntityZ(dummy)+3 And y#>iY#(v)-10 And y#<iY#(v)+10
     value=1 
    EndIf
   Next
   MoveEntity dummy,0,0,-(iDimZ#(iType(v))+offset#)*2
   MoveEntity dummy,1,0,0
  Next
 EndIf
 Return value
End Function

;ITEM IN VICINITY?
Function ItemInVicinity(cyc,v,range)
 value=0
 If pX#(cyc)<iX#(v)+range And pX#(cyc)>iX#(v)-range And pZ#(cyc)<iZ#(v)+range And pZ#(cyc)>iZ#(v)-range And pY#(cyc)=>iY#(v) And pY#(cyc)<iY#(v)+15
  value=1
 EndIf
 Return value
End Function

;CHECK IF ITEM IS BUSY
Function ItemBusy(cyc)
 value=0
 For v=1 To no_plays
  If pPerch(v)=cyc Then value=v
 Next
 Return value
End Function

;WEAPON COLLISION
Function WeaponCollide(cyc,v,x#,z#,offset#)
 value=0
 If x#<weapX#(v)+(weapDim#(weapType(v))+offset#) And x#>weapX#(v)-(weapDim#(weapType(v))+offset#) And z#<weapZ#(v)+(weapDim#(weapType(v))+offset#) And z#>weapZ#(v)-(weapDim#(weapType(v))+offset#) And CurrY#(cyc)>weapY#(v)-5 And CurrY#(cyc)<weapY#(v)+10 And weapCarrier(v)=0 And weapAnim(v)=0
  value=1
 EndIf
 Return value
End Function

;FLYING WEAPON COLLISION
Function FlyingWeaponCollide(cyc,hostile)
 ;players
 If hostile=1
 For v=1 To no_plays
  If weapX#(cyc)<CurrX#(v)+10 And weapX#(cyc)>CurrX#(v)-10 And weapZ#(cyc)<CurrZ#(v)+10 And weapZ#(cyc)>CurrZ#(v)-10 And weapY#(cyc)=>pY#(v) And weapY#(cyc)<pY#(v)+26
   connected=0
   If weapY#(cyc)=>2 And AttackViable(v)=1 And weapHit(cyc,v)=0
    If weapY#(cyc)=>22 Then connected=1 : pAnimTim(v)=-1 : Blade(v,8) : pDazeTim(v)=Rnd(-50,200) : Spurt(pX#(v),pY#(v)+25,pZ#(v),1)
    If weapY#(cyc)<22 Then connected=2 : pAnimTim(v)=-1 : Scar(v,2)
   EndIf
   If weapY#(cyc)<10 And StompViable(v)=1 And weapHit(cyc,v)=0
    connected=3 : GroundImpactChecks(v) : StompedAnims(v)
    Scar(v,2) : Spurt(pX#(v),pY#(v)+6,pZ#(v),1)
   EndIf
   If connected>0
    If weapHit(cyc,v)=0
     PlaySound weapSound(weapType(cyc)) : PlaySound sPain(3) : Pop(0,Rnd(2,9),0)
     If weapType(cyc)=10 Or weapType(cyc)=11 Then ProduceSound(sImpact4,22000,1)
     ImpactChecks(v)
     If connected=1 Then pAnim(v)=20
     If connected=2 Then pAnim(v)=21
     pHealth(v)=pHealth(v)-Rnd(1,weapDamage(weapType(cyc)))
     pHP(v)=pHP(v)-Rnd(1,weapDamage(weapType(cyc)))
     entScore=entScore+Rnd(1,weapDamage(weapType(cyc)))
     If weapBurning(cyc)=1
      PlaySound sBurn : PlaySound sPain(3)
      pHealth(v)=pHealth(v)-1 : pHP(cyc)=pHP(cyc)-1
     EndIf
    EndIf
    pFallA#(v)=pYA#(v)+180 : weapHit(cyc,v)=1
    weapA#(cyc)=weapA#(cyc)+Rnd(-50,50) : weapFlight#(cyc)=0.5 : weapFlySpeed#(cyc)=-0.2
    RiskExplode(cyc,-1)
   EndIf
  EndIf
 Next
 EndIf
 ;blocks
 For v=1 To no_blocks
  If weapOldX#(cyc)<wBlockX2#(v) And weapOldX#(cyc)>wBlockX1#(v) And weapOldZ#(cyc)<wBlockZ2#(v) And weapOldZ#(cyc)>wBlockZ1#(v)
  Else
   excused=0 : randy=Rnd(0,5)
   If v=>2 And v=<5 And randy>0 Then excused=1
   If weapX#(cyc)<wBlockX2#(v) And weapX#(cyc)>wBlockX1#(v) And weapZ#(cyc)<wBlockZ2#(v) And weapZ#(cyc)>wBlockZ1#(v) And weapY#(cyc)>wBlockY1#(v) And weapY#(cyc)<wBlockY2#(v)+4 And excused=0
    If weapOldX#(cyc)<wBlockX2#(v) And weapOldX#(cyc)>wBlockX1#(v) Then weapZ#(cyc)=weapOldZ#(cyc)
	If weapOldZ#(cyc)<wBlockZ2#(v) And weapOldZ#(cyc)>wBlockZ1#(v) Then weapX#(cyc)=weapOldX#(cyc) 
	weapA#(cyc)=weapA#(cyc)+Rnd(-90,90) : weapFlySpeed#(cyc)=-0.5 
	ProduceSound(weapSound(weapType(cyc)),22000,0) : RiskExplode(cyc,-1)
	If weapBurning(cyc)=1 Then BurnRopes(weapX#(cyc),weapY#(cyc),weapZ#(cyc),5,1)
   EndIf
  EndIf
 Next
 ;cage blocks
 randy=Rnd(-2,1)
 If arenaCage>0 And randy=<0 And weapY#(cyc)=<70 And InConfines(weapX#(cyc),weapZ#(cyc),2)=1 And InConfines(weapX#(cyc),weapZ#(cyc),-6)=0
  weapA#(cyc)=weapA#(cyc)+Rnd(-90,90) : weapFlySpeed#(cyc)=-1
  ProduceSound(weapSound(weapType(cyc)),22000,0) : RiskExplode(cyc,-1)
  cagetim=0
 EndIf
 ;world limits
 If weapX#(cyc)>wEast# Then weapX#(cyc)=wEast#
 If weapX#(cyc)<wWest# Then weapX#(cyc)=wWest#
 If weapZ#(cyc)<wSouth# Then weapZ#(cyc)=wSouth#
 If weapZ#(cyc)>wNorth# Then weapZ#(cyc)=wNorth#
 ;items
 For v=1 To no_items
  If weapX#(cyc)<iX#(v)+10 And weapX#(cyc)>iX#(v)-10 And weapZ#(cyc)<iZ#(v)+10 And weapZ#(cyc)>iZ#(v)-10 And weapY#(cyc)>iY#(v) And weapY#(cyc)<iY#(v)+10
   If iState(v)=0 And weapFlySpeed#(cyc)>0 Then weapFlight#(cyc)=0.5 : weapA#(cyc)=weapA#(cyc)+Rnd(-90,90) : weapFlySpeed#(cyc)=-0.5
   If weapBurning(cyc)=1 Then IgniteItem(v)
   RiskExplode(cyc,3)
  EndIf
 Next
End Function

;RISK EXPLOSION
Function RiskExplode(cyc,chance)
 If chance=-1 Then randy=Rnd(0,2) Else randy=Rnd(0,chance)
 If randy=0 And weapExplodable(weapType(cyc))>0
  weapAnim(cyc)=50 : weapAnimTim(cyc)=0
  Explode(weapX#(cyc),weapY#(cyc),weapZ#(cyc),weapA#(cyc),weapExplodable(weapType(cyc)))
 EndIf
End Function

;CREATE EXPLOSION
Function Explode(x#,y#,z#,a#,style)
 ProduceSound(sExplode,22000,1) : Pop(0,Rnd(2,9),0)
 exploder=exploder+1
 If exploder>no_explodes Then exploder=1
 exX#(exploder)=x# : exZ#(exploder)=z#
 exY#(exploder)=y# : exA#(exploder)=a#
 exOut(exploder)=1 : exTim(exploder)=0
 ShowEntity ex(exploder) : exAlpha#(exploder)=0.9
 exType(exploder)=style
 If exType(exploder)=1 Then EntityTexture FindChild(ex(exploder),"Burst"),tExplosion
 If exType(exploder)=>2 Then EntityTexture FindChild(ex(exploder),"Burst"),tFoam
 If exType(exploder)=<2 Then EntityColor FindChild(ex(exploder),"Burst"),255,255,255
 If exType(exploder)=3 Then EntityColor FindChild(ex(exploder),"Burst"),150,50,0 : exAlpha#(exploder)=0.7
 If exType(exploder)=4 Then EntityColor FindChild(ex(exploder),"Burst"),100,200,255 : exAlpha#(exploder)=0.7
 entScore=entScore+1
End Function

;RELOCATE WEAPON
Function RelocateWeapon(cyc)
 weapX#(cyc)=Rnd(wEast#,wWest#) : weapZ#(cyc)=Rnd(wSouth#,wNorth#) : weapY#(cyc)=wGround#
 If InConfines(weapX#(cyc),weapZ#(cyc),-5) Then weapY#(cyc)=wStage#
End Function

;DROP ITEM
Function DropItem(cyc)
 If pCarrying(cyc)>0
  v=pCarrying(cyc)
  PlaySound sShuffle 
  PositionEntity i(v),CurrX#(cyc),pY#(cyc),CurrZ#(cyc)
  RotateEntity i(v),0,pYA#(cyc),0
  MoveEntity i(v),0,0,(iDimZ#(iType(v))+5)
  iX#(v)=EntityX(i(v)) : iZ#(v)=EntityZ(i(v))
  If iState(v)=1 Or iType(v)=10 Then iAnim(v)=10 : iAnimTim(v)=0 : iGround#(v)=pY#(cyc) Else iY#(v)=pY#(cyc)
  pCarrying(cyc)=0 : iCarrier(v)=0
 EndIf
 DropWeapon(cyc,5)
End Function

;DROP WEAPON
Function DropWeapon(cyc,chance)
 If HoldingBroad(cyc) Then chance=0
 randy=Rnd(0,chance)
 If pHolding(cyc)>0 And randy=0
  v=pHolding(cyc)
  PlaySound sShuffle 
  PositionEntity dummy,CurrX#(cyc),pY#(cyc),CurrZ#(cyc)
  RotateEntity dummy,0,pYA#(cyc),0
  If pAnim(cyc)=66 Then MoveEntity dummy,0,0,-5 Else MoveEntity dummy,0,0,5
  weapX#(v)=EntityX(dummy) : weapZ#(v)=EntityZ(dummy) : weapY#(v)=pY#(cyc)+16
  weapGround#(v)=pY#(cyc) : weapAnim(v)=22 : weapAnimTim(v)=0
  weapFlySpeed#(v)=0.2 : weapFlight#(v)=0.5
  weapA#(v)=EntityYaw(p(cyc))
  HideEntity pLimb(cyc,weapLimb(weapType(v))) : ShowEntity weap(v)
  If HoldingBroad(cyc)
   If pAnim(cyc)=14 Or pAnim(cyc)=16 Then Animate p(cyc),3,1,Seq(12),5
  EndIf
  pHolding(cyc)=0 : weapCarrier(v)=0
 EndIf
End Function

;THROW WEAPON
Function ThrowWeapon(cyc,v)
 MoveEntity p(cyc),0,0,4
 weapX#(v)=EntityX(p(cyc)) : weapZ#(v)=EntityZ(p(cyc)) : weapY#(v)=pY#(cyc)+16
 weapA#(v)=EntityYaw(p(cyc))
 HideEntity pLimb(cyc,weapLimb(weapType(v))) : ShowEntity weap(v)
 pHolding(cyc)=0 : weapCarrier(v)=0
 weapAnim(v)=20 : weapAnimTim(v)=0
 weapFlySpeed#(v)=3
 If cPick(cyc)=1 Then weapFlight#(v)=6 : weapFlySpeed#(v)=1
 If cAttack(cyc)=1 Then weapFlight#(v)=2 : weapFlySpeed#(v)=6
End Function

;ATTAIN WEAPON
Function AttainWeapon(cyc,v)
 pHolding(cyc)=v : weapCarrier(v)=cyc
 weapX#(v)=pX#(cyc) : weapZ#(v)=pZ#(cyc) : weapY#(v)=pY#(cyc)+15
 ShowEntity pLimb(cyc,weapLimb(weapType(v))) : HideEntity weap(v)
 EntityTexture pLimb(cyc,weapLimb(weapType(v))),weapTex(weapType(v))
 If weapBurning(v)=1
  randy=Rnd(1,2)
  EntityTexture pLimb(cyc,weapLimb(weapType(v))),tFlames(randy)
 EndIf
 If weapBurnt(v)=1 And weapBurning(v)=0 Then EntityTexture pLimb(cyc,weapLimb(weapType(v))),tFlames(0)
End Function

;HOLDING BROAD WEAPON?
Function HoldingBroad(cyc)
 value=0
 If pHolding(cyc)>0
  If weapType(pHolding(cyc))=>23 And weapType(pHolding(cyc))=<26 Then value=1
 EndIf
 Return value
End Function

;WEAPON IMPACTS
Function WeaponImpact(cyc,v)
 If pHolding(cyc)>0
  ProduceSound(weapSound(weapType(pHolding(cyc))),22000,1) 
  ProduceSound(sHit(4),11000,0)
  pHealth(v)=pHealth(v)-Rnd(1,weapDamage(weapType(pHolding(cyc))))
  pHP(v)=pHP(v)-Rnd(1,weapDamage(weapType(pHolding(cyc))))
  pHeat(v)=pHeat(v)+Rnd(0,1) : pDazeTim(v)=pDazeTim(v)+Rnd(0,50)
  pDT(v)=pDT(v)+Rnd(0,50) : Blade(v,10) : Pop(cyc,Rnd(2,8),0)
  entHardcore=entHardcore+weapDamage(weapType(pHolding(cyc)))
  entScore=entScore+weapDamage(weapType(pHolding(cyc)))
  If pAnim(v)=20 Or pAnim(v)=21 Then pAnim(v)=24 : pAnimTim(v)=0
  If weapBurning(pHolding(cyc))=1
   PlaySound sBurn : PlaySound sPain(3)
   pHealth(v)=pHealth(v)-Rnd(1,weapDamage(weapType(pHolding(cyc))))
   pDT(v)=pDT(v)+Rnd(0,50) : pHP(v)=pHP(v)-weapDamage(weapType(pHolding(cyc)))
   entHardcore=entHardcore+weapDamage(weapType(pHolding(cyc)))
   entScore=entScore+weapDamage(weapType(pHolding(cyc)))
  EndIf
  ;scarring & spurting
  If weapType(v)=10 Or weapType(v)=11 Or weapType(v)=16 Or weapType(v)=21 Then ProduceSound(sImpact4,22000,1) : Scar(v,2)
  randy=Rnd(0,3)
  If randy=0 And optBlood=1
   EntityTexture pLimb(cyc,weapLimb(weapType(pHolding(cyc)))),tScar(Rnd(1,4)),0,2
  EndIf
  If pProjection(v)=1 Then x#=pProjX#(v) : y#=pY#(v)+18 : z#=pProjZ#(v) Else x#=pX#(v) : y#=pY#(v)+25 : z#=pZ#(v)
  If StompViable(v)=1 Then y#=pY#(v)+5
  If pAnim(cyc)<>615
   Spurt(x#,y#,z#,1)
   If weapBurning(pHolding(cyc))=1 Then Spurt(x#,y#,z#,2)
   If weapType(pHolding(cyc))=21 Then Spurt(x#,y#,z#,4)
  EndIf
  If weapType(pHolding(cyc))<>18 Then DQ(cyc,v)
  randy=Rnd(0,4)
  If randy=0 Or HoldingBroad(cyc)=0 Then DropWeapon(cyc,3)
 EndIf
 ;burning flesh
 If pBurning(cyc)=1
  PlaySound sBurn : PlaySound sPain(3)
  pHealth(v)=pHealth(v)-2 : pHP(v)=pHP(v)-2
 EndIf
End Function

;/////////////////////// IGNITIONS & EXTINGUISHING ///////////////////////////////////////////
;IGNITE ITEM
Function IgniteItem(cyc)
 If iBurning(cyc)=0 And iFlammable(iType(cyc))=1
  PlaySound sBurn : PlaySound sBlaze : LoopSound sFire
  iFireChannel(cyc)=PlaySound(sFire)
  ChannelPitch iFireChannel(cyc),Rnd(7000,8600)
  For count=1 To CountChildren(i(cyc))
   randy=Rnd(1,2)
   EntityTexture GetChild(i(cyc),count),tFlames(randy)
   EntityColor GetChild(i(cyc),count),255,255,255
  Next
  iBurning(cyc)=1 : Pop(0,Rnd(2,9),0)
  Spurt(iX#(cyc),iY#(cyc)+5,iZ#(cyc),2)
  Spurt(iX#(cyc),iY#(cyc)+5,iZ#(cyc),0)
  BurnRopes(iX#(cyc),iY#(cyc),iZ#(cyc),5,1)
  EntityFX i(cyc),1
 EndIf
End Function

;EXTINGUISH ITEM
Function ExtinguishItem(cyc)
 If iBurning(cyc)=1
  ProduceSound(sDud,11000,1)
  For count=1 To CountChildren(i(cyc))
   EntityTexture GetChild(i(cyc),count),tFlames(0)
   RotateTexture tFlames(0),0
  Next
  StopChannel iFireChannel(cyc)
  EntityFX i(cyc),0
  iBurning(cyc)=0
 EndIf
End Function

;IGNITE WEAPON
Function IgniteWeapon(cyc)
 If weapBurning(cyc)=0 And weapFlammable(weapType(cyc))=1
  PlaySound sBurn : PlaySound sBlaze : LoopSound sFire
  weapFireChannel(cyc)=PlaySound(sFire)
  ChannelPitch weapFireChannel(cyc),Rnd(7000,8600)
  For count=1 To CountChildren(weap(cyc))
   randy=Rnd(1,2)
   EntityTexture GetChild(weap(cyc),count),tFlames(randy)
   EntityColor GetChild(weap(cyc),count),255,255,255
  Next
  weapBurning(cyc)=1 : Pop(0,Rnd(2,9),0.4)
  Spurt(weapX#(cyc),weapY#(cyc)+5,weapZ#(cyc),2)
  Spurt(weapX#(cyc),weapY#(cyc)+5,weapZ#(cyc),0)
  EntityFX weap(cyc),1
 EndIf
End Function

;EXTINGUISH WEAPON
Function ExtinguishWeapon(cyc)
 If weapBurning(cyc)=1
  ProduceSound(sDud,11000,1)
  For count=1 To CountChildren(weap(cyc))
   EntityTexture GetChild(weap(cyc),count),tFlames(0)
   RotateTexture tFlames(0),0
  Next
  StopChannel weapFireChannel(cyc)
  EntityFX weap(cyc),0
  weapBurning(cyc)=0
 EndIf
End Function

;FIND ROPES TO BURN
Function BurnRopes(x#,y#,z#,range,style)
 ;set fire to
 If style=1
  If y#=>wStage# And x#<wBlockX2#(2)+range Then IgniteRope(4) : IgniteRope(8) : IgniteRope(12);left
  If y#=>wStage# And x#>wBlockX1#(3)-range Then IgniteRope(2) : IgniteRope(6) : IgniteRope(10);right
  If y#=>wStage# And z#>wBlockZ1#(4)-range Then IgniteRope(1) : IgniteRope(5) : IgniteRope(9);top
  If y#=>wStage# And z#<wBlockZ2#(5)+range Then IgniteRope(3) : IgniteRope(7) : IgniteRope(11);bottom
 EndIf
 ;extinguish
 If style=0
  If y#=>wStage# And x#<wBlockX2#(2)+range Then ExtinguishRope(4) : ExtinguishRope(8) : ExtinguishRope(12);left
  If y#=>wStage# And x#>wBlockX1#(3)-range Then ExtinguishRope(2) : ExtinguishRope(6) : ExtinguishRope(10);right
  If y#=>wStage# And z#>wBlockZ1#(4)-range Then ExtinguishRope(1) : ExtinguishRope(5) : ExtinguishRope(9);top
  If y#=>wStage# And z#<wBlockZ2#(5)+range Then ExtinguishRope(3) : ExtinguishRope(7) : ExtinguishRope(11);bottom
 EndIf
End Function

;IGNITE PLAYER
Function IgnitePlayer(cyc)
 PlaySound sBurn : PlaySound sBlaze : PlaySound sPain(4)
 LoopSound sFire
 pFireChannel(cyc)=PlaySound(sFire)
 ChannelPitch pFireChannel(cyc),Rnd(7000,8600)
 For count=1 To 18
  If count>1 Then EntityTexture pLimb(cyc,count),tSpeak(0),0,1
  EntityColor pLimb(cyc,count),255,255,255
  EntityTexture pLimb(cyc,count),tFlames(Rnd(1,2)),0,3
 Next
 For count=1 To no_hairLimbs
  EntityTexture FindChild(p(cyc),textHairLimb$(count)),tSpeak(0),0,1
  EntityColor FindChild(p(cyc),textHairLimb$(count)),2555,255,255
  EntityTexture FindChild(p(cyc),textHairLimb$(count)),tFlames(Rnd(1,2)),0,3
 Next
 pBurning(cyc)=1 : Pop(0,Rnd(2,9),0)
 Spurt(pX#(cyc),pY#(cyc)+5,pZ#(cyc),2)
 Spurt(pX#(cyc),pY#(cyc)+5,pZ#(cyc),1)
 Scar(cyc,10)
 entHardcore=entHardcore+5
End Function

;EXTINGUISH BURNING HUMAN
Function ExtinguishPlayer(cyc)
 ProduceSound(sDud,11000,1)
 ApplyCostume(cyc,pChar(cyc),pCostume(cyc))
 For count=1 To 18
  EntityTexture pLimb(cyc,count),tScar(6),0,3
 Next
 For count=1 To no_hairLimbs
  EntityTexture FindChild(p(cyc),textHairLimb$(count)),tScar(6),0,3
  EntityTexture FindChild(p(cyc),textHairLimb$(count)),tHair(charHair(pChar(cyc),pCostume(cyc))),0,1
  EntityColor FindChild(p(cyc),textHairLimb$(count)),charHairR(pChar(cyc),pCostume(cyc)),charHairG(pChar(cyc),pCostume(cyc)),charHairB(pChar(cyc),pCostume(cyc))
 Next
 For count=19 To no_weapLimbs
  HideEntity pLimb(cyc,count)
 Next
 HideEntity FindChild(p(cyc),"Hat") : HideEntity FindChild(p(cyc),"Horns")
 HideEntity FindChild(p(cyc),"CapA") : HideEntity FindChild(p(cyc),"CapB")
 HideEntity FindChild(p(cyc),"Hat") : HideEntity FindChild(p(cyc),"Specs")
 HideEntity FindChild(p(cyc),"LensA") : HideEntity FindChild(p(cyc),"LensB")
 RotateTexture tScar(6),0
 StopChannel pFireChannel(cyc)
 pBurning(cyc)=0
End Function

;rrrrrrrrrrrrrrrrrrrrrrrrrrrrrr ROPE INTERACTION rrrrrrrrrrrrrrrrrrrrrrrrrrrrrrrrrrrrrr
;ROPE CYCLE
Function RopeCycle()
 For cyc=1 To 12
  ;shake
  If ropAnim(cyc)=1
   If ropAnimTim(cyc)=0 Then Animate rope(cyc),3,Rnd(0.7,1.5),1,1
   If ropAnimTim(cyc)>5 Then ropAnim(cyc)=0
  EndIf
  ;whipped
  If ropAnim(cyc)=2
   If ropAnimTim(cyc)=0 Then Animate rope(cyc),3,1.5,2,1
   If ropAnimTim(cyc)>30 Then ropAnim(cyc)=0
  EndIf
  ropAnimTim(cyc)=ropAnimTim(cyc)+1
  ;burn
  If arenaRopeType=3 Then ropBurning(cyc)=1
  If ropBurning(cyc)=1
   randy=Rnd(0,3)
   If randy=0 
    For count=1 To 3
     randy=Rnd(1,2)
     If count=1 Then EntityTexture FindChild(rope(cyc),"RopeA"),tFlames(randy)
     If count=2 Then EntityTexture FindChild(rope(cyc),"RopeB"),tFlames(randy)
     If count=3 Then EntityTexture FindChild(rope(cyc),"RopeC"),tFlames(randy)
     RotateTexture tFlames(randy),Rnd(-3,3)
    Next
   EndIf
   randy=Rnd(0,700)
   If randy=0 And arenaRopeType<>3 Then ExtinguishRope(cyc)
  EndIf
 Next
End Function

;PLACE A ROW OF ROPING
Function PlaceRopes(source,y#)
 ;north
 PositionEntity rope(source),74,y#,61
 RotateEntity rope(source),0,0,0 
 ;east
 PositionEntity rope(source+1),138.5,y#,-4.5
 RotateEntity rope(source+1),0,270,0
 ;south
 PositionEntity rope(source+2),73.5,y#,-71.5
 RotateEntity rope(source+2),0,180,0
 ;west
 PositionEntity rope(source+3),7.5,y#,-4.5
 RotateEntity rope(source+3),0,90,0
End Function

;ROPE TRIGGERS
Function TouchRope(cyc,r,anim)
 If ropAnim(r)=0 Then ropAnim(r)=anim : ropAnimTim(r)=0
 ;stains!
 If (BloodSoaked(cyc)=1 Or arenaRopeType=1) And optBlood=1 And cyc>0
  randy=Rnd(0,30)
  If randy=1 Then EntityTexture FindChild(rope(r),"RopeA"),tScar(Rnd(1,4)),0,2
  If randy=2 Then EntityTexture FindChild(rope(r),"RopeB"),tScar(Rnd(1,4)),0,2
  If randy=3 Then EntityTexture FindChild(rope(r),"RopeC"),tScar(Rnd(1,4)),0,2
 EndIf
 ;burning!
 If cyc>0 And (ropBurning(r)=1 Or arenaRopeType>0) And pAnim(cyc)<>65 And pAnim(cyc)<>67 And pAnim(cyc)<>68 And pAnim(cyc)<>69
  If ropBurning(r)=1 Then ProduceSound(sBurn,11025,0) : style=1
  If arenaRopeType=1 Then ProduceSound(sImpact4,22050,0) : style=0
  If arenaRopeType=2 Then ProduceSound(sBurn,11025,0) : ProduceSound(sShock,8000,0) : style=1
  PlaySound sPain(Rnd(1,3)) : Scar(cyc,2)
  pHealth(cyc)=pHealth(cyc)-Rnd(0,1) : pHP(cyc)=pHP(cyc)-Rnd(0,1)
  If pProjection(cyc)>0 Then x#=CurrX#(cyc) : z#=CurrZ#(cyc)
  If pProjection(cyc)=0
   PlaceDummy(cyc,pYA#(cyc))
   MoveEntity dummy,0,0,4
   x#=EntityX(dummy) : z#=EntityZ(dummy) 
  EndIf
  If r=<4 Then RopeSpurt(x#,CurrY#(cyc)+21,z#,style)
  If r=>5 And r=<8 Then RopeSpurt(x#,CurrY#(cyc)+16,z#,style)
  If r=>9 And r=<12 Then RopeSpurt(x#,CurrY#(cyc)+12,z#,style)
  randy=Rnd(0,4)
  If randy=0 And anim=2 And arenaRopeType=2 And r=<4 Then Explode(x#,pY#(cyc),z#,Rnd(0,360),1)
  entHardcore=entHardcore+1 : entScore=entScore+2
 EndIf
End Function

;ROPE SPURTING
Function RopeSpurt(x#,y#,z#,style)
 If style=0 Then Spurt(x#,y#,z#,1)
 If style=1 Then Spurt(x#,y#,z#,2) : Spurt(x#,y#,z#,0)
End Function

;IGNITE ROPE!!!
Function IgniteRope(cyc)
 If ropBurning(cyc)=0 And arenaRopeType=0
  PlaySound sBurn : PlaySound sBlaze : LoopSound sFire
  ropFireChannel(cyc)=PlaySound(sFire)
  ChannelPitch ropFireChannel(cyc),Rnd(7000,8600)
  EntityTexture FindChild(rope(cyc),"RopeA"),tFlames(Rnd(1,2))
  EntityColor FindChild(rope(cyc),"RopeA"),255,255,255
  EntityTexture FindChild(rope(cyc),"RopeB"),tFlames(Rnd(1,2))
  EntityColor FindChild(rope(cyc),"RopeB"),255,255,255
  EntityTexture FindChild(rope(cyc),"RopeC"),tFlames(Rnd(1,2))
  EntityColor FindChild(rope(cyc),"RopeC"),255,255,255
  ropBurning(cyc)=1 : Pop(0,Rnd(2,9),0)
 EndIf
End Function

;EXTINGUISH ROPES
Function ExtinguishRope(cyc)
 If ropBurning(cyc)=1 And arenaRopeType=0
  ProduceSound(sDud,11000,1)
  EntityTexture FindChild(rope(cyc),"RopeA"),tFlames(0)
  EntityTexture FindChild(rope(cyc),"RopeB"),tFlames(0)
  EntityTexture FindChild(rope(cyc),"RopeC"),tFlames(0)
  RotateTexture tFlames(0),0
  StopChannel ropFireChannel(cyc)
  ropBurning(cyc)=0
 EndIf
End Function

;BOUNCE OFF THE ROPES?
Function RopeBounce(cyc,style) ;0=manual,1=forced
 bounce=0 : buckled=0
 PlaceDummy(cyc,pYA#(cyc))
 MoveEntity dummy,0,0,8
 checkX#=EntityX(dummy) : checkZ#=EntityZ(dummy)
 ;check for buckles
 MoveEntity dummy,0,0,10
 buckX#=EntityX(dummy) : buckZ#=EntityZ(dummy)
 If buckX#<wBlockX2#(2) And buckZ#>wBlockZ1#(4) Then buckled=1 ;top left
 If buckX#>wBlockX1#(3) And buckZ#>wBlockZ1#(4) Then buckled=1 ;top right
 If buckX#<wBlockX2#(2) And buckZ#<wBlockZ2#(5) Then buckled=1 ;bottom left
 If buckX#>wBlockX1#(3) And buckZ#<wBlockZ2#(5) Then buckled=1 ;bottom right
 If buckled=0
  ;left ropes
  If checkX#<wBlockX2#(2) And pX#(cyc)<wBlockX2#(2)+2 And pX#(cyc)>wBlockX2#(2)-2 And pZ#(cyc)<wBlockZ2#(2)-30 And pZ#(cyc)>wBlockZ1#(2)+30 And pY#(cyc)=wStage#
   pYA#(cyc)=90 : bounce=1 : TouchRope(cyc,4,2) : TouchRope(cyc,8,2) : TouchRope(cyc,12,1)
  EndIf
  ;right ropes
  If checkX#>wBlockX1#(3) And pX#(cyc)<wBlockX1#(3)+2 And pX#(cyc)>wBlockX1#(3)-2 And pZ#(cyc)<wBlockZ2#(3)-30 And pZ#(cyc)>wBlockZ1#(3)+30 And pY#(cyc)=wStage#
   pYA#(cyc)=270 : bounce=1 : TouchRope(cyc,2,2) : TouchRope(cyc,6,2) : TouchRope(cyc,10,1)
  EndIf
  ;top ropes
  If checkZ#>wBlockZ1#(4) And pX#(cyc)<wBlockX2#(4)-30 And pX#(cyc)>wBlockX1#(4)+30 And pZ#(cyc)<wBlockZ1#(4)+2 And pZ#(cyc)>wBlockZ1#(4)-2 And pY#(cyc)=wStage#
   pYA#(cyc)=0 : bounce=1 : TouchRope(cyc,1,2) : TouchRope(cyc,5,2) : TouchRope(cyc,9,1)
  EndIf
  ;bottom ropes
  If checkZ#<wBlockZ2#(5) And pX#(cyc)<wBlockX2#(5)-30 And pX#(cyc)>wBlockX1#(5)+30 And pZ#(cyc)<wBlockZ2#(5)+2 And pZ#(cyc)>wBlockZ2#(5)-2 And pY#(cyc)=wStage#
   pYA#(cyc)=180 : bounce=1 : TouchRope(cyc,3,2) : TouchRope(cyc,7,2) : TouchRope(cyc,11,1)
  EndIf
 EndIf
 ;trigger animation
 If bounce>0 And style=0 Then pAnim(cyc)=3 : pAnimTim(cyc)=0 : pOldAnim(cyc)=0
 If bounce>0 And style=1 Then pAnim(cyc)=3 : pAnimTim(cyc)=0 : pOldAnim(cyc)=2
End Function

;**************************************************************************************
;////////////////////////////// ARENA CREATION ////////////////////////////////////////
;**************************************************************************************
Function PrepareArena()
 ;get atmosphere
 lightAmbR=210 : lightAmbG=200 : lightAmbB=195
 ;If game=1 And gamVariable=8 Then arenaAtmos=12 ;power failure!
 If game=1 And gamProduce(9)=0 And fed=gamFed Then arenaAtmos=0 
 If arenaAtmos>0 Then CameraFogMode cam,1
 If arenaAtmos=1 Then CameraFogColor cam,0,0,0 ;dark horizon 
 If arenaAtmos=2 Then CameraFogColor cam,200,200,210 ;light horizon
 If arenaAtmos=3 Then CameraFogColor cam,190,130,100 ;dusty horizon
 If arenaAtmos=4 Then CameraFogColor cam,255,210,150 ;cream horizon
 If arenaAtmos=5 Then CameraFogColor cam,255,100,0 ;orange horizon
 If arenaAtmos=6 Then CameraFogColor cam,120,40,10 ;cola horizon
 If arenaAtmos=7 Then CameraFogColor cam,180,100,220 ;purple horizon
 If arenaAtmos=8 Then CameraFogColor cam,200,200,250 ;sky blue horizon
 If arenaAtmos=9 Then CameraFogColor cam,70,50,60 ;dark haze
 If arenaAtmos=10 Then CameraFogColor cam,180,150,120 ;thick fog
 If arenaAtmos=11 Then CameraFogColor cam,30,30,70 : lightAmbR=90 : lightAmbG=80 : lightAmbB=110 ;dim
 If arenaAtmos=12 Then CameraFogColor cam,0,0,0 : lightAmbR=30 : lightAmbG=20 : lightAmbB=40 ;dark
 If arenaAtmos=13 Then CameraFogColor cam,190,50,50 : lightAmbR=220 : lightAmbG=150 : lightAmbB=150 ;red
 If arenaAtmos=14 Then CameraFogColor cam,100,200,100 : lightAmbR=180 : lightAmbG=220 : lightAmbB=180 ;greens
 If arenaAtmos=15 Then CameraFogColor cam,150,50,180 : lightAmbR=180 : lightAmbG=180 : lightAmbB=220 ;blue
 If arenaAtmos=no_atmos Then CameraFogColor cam,Rnd(20,255),Rnd(20,255),Rnd(20,255) : lightAmbR=Rnd(20,255) : lightAmbG=Rnd(20,255) : lightAmbB=Rnd(20,255) : arenaOutside=0 ;random!
 ;apply atmosphere
 If arenaAtmos=10 Then CameraFogRange cam,30,170 Else CameraFogRange cam,200,550
 AmbientLight lightAmbR,lightAmbG,lightAmbB
 arenaLighting=0
 light=CreateLight(1)
 lightPivot=CreatePivot()
 PositionEntity light,0,100,0
 If arenaAtmos=>no_atmos-5 
  LightColor light,120,120,120 : PositionEntity lightPivot,0,15,0 
 Else 
  LightColor light,200,200,200 : PositionEntity lightPivot,0,25,-200
 EndIf
 If arenaAtmos=12 Then LightColor light,20,20,50
 PointEntity light,lightPivot
 ;production blocks
 blockMusic=0 : blockVideo=0
 If game=1 And fed=gamFed And gamProduce(8)=0 Then blockMusic=1
 If game=1 And fed=gamFed And gamProduce(10)=0 Then blockVideo=1
 If fed=7 Then blockVideo=1
 ;wwwwwwwwwwwwwwwwwwwwww WORLD wwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwww
 ;load model
 arena=LoadAnimMesh("world/arena/arena.3ds")
 RotateEntity arena,0,270,0
 EntityOrder arena,9
 ;GET ARENA COMPONENTS
 tBackWall=0 : tBackGround=0 : tArenaWall=0 : tArenaRoof=0 : tArenaGround=0
 If arenaPreset=1 Then tBackWall=5 : tBackGround=0 : tArenaWall=0 : tArenaRoof=0 : tArenaGround=1 : arenaRailings=1 ;dirty stadium
 If arenaPreset=2 Then tBackWall=1 : tBackGround=11 : tArenaWall=0 : tArenaRoof=0 : tArenaGround=2 : arenaRailings=2 ;dark stadium
 If arenaPreset=3 Then tBackWall=0 : tBackGround=2 : tArenaWall=0 : tArenaRoof=0 : tArenaGround=3 : arenaRailings=0 ;wooden stadium
 If arenaPreset=4 Then tBackWall=5 : tBackGround=1 : tArenaWall=6 : tArenaRoof=6 : tArenaGround=0 : arenaRailings=2 ;red hall
 If arenaPreset=5 Then tBackWall=0 : tBackGround=11 : tArenaWall=14 : tArenaRoof=14 : tArenaGround=13 : arenaRailings=1 ;concrete hall
 If arenaPreset=6 Then tBackWall=1 : tBackGround=0 : tArenaWall=7 : tArenaRoof=7 : tArenaGround=2 : arenaRailings=2 ;dark hall
 If arenaPreset=7 Then tBackWall=2 : tBackGround=1 : tArenaWall=8 : tArenaRoof=8 : tArenaGround=3 : arenaRailings=0 ;wooden hall
 If arenaPreset=8 Then tBackWall=4 : tBackGround=3 : tArenaWall=8 : tArenaRoof=8 : tArenaGround=12 : arenaRailings=1 ;leisure centre
 If arenaPreset=9 Then tBackWall=4 : tBackGround=1 : tArenaWall=4 : tArenaRoof=4 : tArenaGround=1 : arenaRailings=3 ;desert hall
 If arenaPreset=10 Then tBackWall=5 : tBackGround=2 : tArenaWall=9 : tArenaRoof=10 : tArenaGround=1 : arenaRailings=2 ;road wild
 If arenaPreset=11 Then tBackWall=3 : tBackGround=11 : tArenaWall=9 : tArenaRoof=10 : tArenaGround=15 : arenaRailings=3 ;backyard
 If arenaPreset=12 Then tBackWall=3 : tBackGround=4 : tArenaWall=9 : tArenaRoof=10 : tArenaGround=4 : arenaRailings=0 ;beach
 ;random!
 If arenaPreset=13 Then tBackWall=Rnd(0,13) : tBackGround=Rnd(0,13) : tArenaWall=Rnd(0,13) : tArenaRoof=Rnd(0,13) : tArenaGround=Rnd(0,13) : arenaRailings=Rnd(0,3)
 ;APPLY ARENA COMPONENTS
 If tBackWall>0 
  tBackWall=LoadTexture("world/arena/variations/material"+tBackWall+".jpg")
  For count=5 To 9
   EntityTexture FindChild(arena,"Wall0"+count),tBackWall
  Next
  EntityTexture FindChild(arena,"Wall10"),tBackWall
  EntityTexture FindChild(arena,"BackRoof"),tBackWall
 EndIf
 If tBackGround>0 
  tBackGround=LoadTexture("world/arena/variations/material"+tBackGround+".jpg")
  EntityTexture FindChild(arena,"BackFloor"),tBackGround
 EndIf
 If tArenaWall>0 
  tArenaWall=LoadTexture("world/arena/variations/material"+tArenaWall+".jpg")
  For count=1 To 4
   EntityTexture FindChild(arena,"Wall0"+count),tArenaWall
  Next
 EndIf
 If tArenaRoof>0 
  tArenaRoof=LoadTexture("world/arena/variations/material"+tArenaRoof+".jpg")
  EntityTexture FindChild(arena,"Ceiling"),tArenaRoof
  EntityColor FindChild(arena,"Ceiling"),180,180,180
 EndIf
 If tArenaGround>0 
  tArenaGround=LoadTexture("world/arena/variations/material"+tArenaGround+".jpg")
  EntityTexture FindChild(arena,"Ground"),tArenaGround
 EndIf
 If arenaRailings>0
  If arenaRailings=1 Then r=160 : g=160 : b=160 ;grey
  If arenaRailings=2 Then r=80 : g=80 : b=80 ;dark
  If arenaRailings=3 Then r=140 : g=100 : b=50 ;brown
  EntityColor FindChild(arena,"Rail_North"),r,g,b
  EntityColor FindChild(arena,"Rail_South"),r,g,b
  EntityColor FindChild(arena,"Rail_East"),r,g,b
 EndIf
 ;apron
 tArenaApron=0
 If (arenaApron=1 Or arenaApron=2) And fed=>8 Then arenaApron=0
 If arenaApron>0
  If arenaApron=1 Then tArenaApron=LoadTexture("world/aprons/TV/fed"+fed+".jpg")
  If arenaApron=2 Then tArenaApron=LoadTexture("world/aprons/PPVs/fed"+fed+".jpg")
  If arenaApron=3 Then tArenaApron=LoadTexture("world/aprons/Tribute.jpg")
  If arenaApron=4 Then tArenaApron=LoadTexture("world/aprons/Charity.jpg")
  If arenaApron=5 Then tArenaApron=LoadTexture("world/aprons/International.jpg")
  EntityTexture FindChild(arena,"Apron"),tArenaApron
 EndIf
 ;canvas
 tArenaCanvas=0
 If arenaCanvas=3 And fed=>7 Then arenaCanvas=0
 If arenaCanvas=1 Then EntityColor FindChild(arena,"Canvas"),200,200,250
 If arenaCanvas=2 Then EntityColor FindChild(arena,"Canvas"),255,210,150
 If arenaCanvas=3 Or arenaCanvas=4
  If arenaCanvas=3 Then tArenaCanvas=LoadTexture("world/aprons/canvases/fed"+fed+".jpg")
  If arenaCanvas=4 Then tArenaCanvas=LoadTexture("world/aprons/canvases/MPire.jpg")
  EntityTexture FindChild(arena,"Canvas"),tArenaCanvas
 EndIf
 ;matting
 If arenaMatting=0 Then HideEntity FindChild(arena,"Matting")
 If arenaMatting=2 Then EntityColor FindChild(arena,"Matting"),50,50,50
 If arenaMatting=3 Then EntityColor FindChild(arena,"Matting"),70,100,200
 If arenaMatting=4 Then EntityColor FindChild(arena,"Matting"),120,90,50
 ;misc
 EntityAlpha FindChild(arena,"Curtain"),0.85
 EntityColor FindChild(arena,"BackRoof"),180,180,180
 ;EntityColor FindChild(arena,"Canvas"),200,230,255;Rnd(0,255),Rnd(0,255),Rnd(0,255)
 ;vvvvvvvvvvvvvvvvvv VIDEO SCREEN vvvvvvvvvvvvvvvvvvvv
 tVideo(3)=LoadTexture("gfx/fed"+fed+".bmp")
 If arenaApron=3
  tVideo(4)=LoadTexture("data/portraits/photo"+fedRoster(9,fedSize(9))+".bmp")
  ScaleTexture tVideo(4),1,2
  PositionTexture tVideo(4),1,0.85 
 Else
  tVideo(4)=LoadTexture("world/shots/stage"+arenaPreset+".jpg")
 EndIf
 vid=3 : oldVid=0
 If arenaApron=3 Then vid=4
 EntityTexture FindChild(arena,"Screen"),tVideo(vid)
 If blockVideo=1 Then EntityTexture FindChild(arena,"Screen"),tCrate
 EntityFX FindChild(arena,"Screen"),1
 ;office paintings
 EntityTexture FindChild(arena,"Picture01"),tVideo(3)
 EntityTexture FindChild(arena,"Picture02"),tVideo(1)
 HideEntity FindChild(arena,"Picture03")
 HideEntity FindChild(arena,"Frame03")
 ;ccccccccccc CROWD ccccccccccccccccccccccc
 tCrowd=Rnd(1,4)
 For count=1 To 21
  If count<10 Then affix$="Crowder0" Else affix$="Crowder"
  If optCrowd=3 Then tCrowd=Rnd(1,4) ;full detail
  EntityTexture FindChild(arena,affix$+""+count),tCrowder(tCrowd)
  If optCrowd=1 And (count=<7 Or count>14) Then HideEntity FindChild(arena,affix$+""+count)
  If arenaCrowd=0 Or optCrowd=0 Then HideEntity FindChild(arena,affix$+""+count)
 Next
 For count=1 To 5
  EntityColor FindChild(arena,"Crowd0"+count),220,220,220
  If arenaCrowd=<1 Then HideEntity FindChild(arena,"Crowd0"+count)
 Next
 ;rrrrrrrrrrrrr ROPES rrrrrrrrrrrrrrrrrrrrrrrrrrr
 For cyc=1 To 12
  rope(cyc)=LoadAnimMesh("world/ropes/ropes.3ds")
  ExtractAnimSeq(rope(cyc),  0, 50,0);1
  ExtractAnimSeq(rope(cyc), 60,155,0);2
  ropAnim(cyc)=0 : ropAnimTim(cyc)=0 : ropBurning(cyc)=0
  ;get colours
  If arenaRopes=0 ;red,white,and blue
   If cyc=<4 Then r=160 : g=0 : b=0
   If cyc=>5 And cyc=<8 Then r=255 : g=255 : b=255
   If cyc=>9 Then r=0 : g=0 : b=180
  EndIf
  If arenaRopes=1 Then r=160 : g=0 : b=0 ;all red
  If arenaRopes=2 Then r=0 : g=130 : b=250 ;all blue
  If arenaRopes=3 Then r=0 : g=0 : b=0 ;all black
  If arenaRopes=4 Then r=255 : g=255 : b=255 ;all white
  If arenaRopes=5 ;mdickie
   If cyc=<4 Then r=255 : g=200 : b=0
   If cyc=>5 And cyc=<8 Then r=220 : g=90 : b=0
   If cyc=>9 Then r=120 : g=0 : b=0
  EndIf
  If arenaRopes=6 ;black,white,yellow
   If cyc=<4 Then r=0 : g=0 : b=0
   If cyc=>5 And cyc=<8 Then r=255 : g=255 : b=255
   If cyc=>9 Then r=255 : g=200 : b=0
  EndIf
  If arenaRopes=7 ;green,white,brown
   If cyc=<4 Then r=0 : g=120 : b=0
   If cyc=>5 And cyc=<8 Then r=220 : g=220 : b=220
   If cyc=>9 Then r=110 : g=50 : b=0
  EndIf
  If arenaRopes=8 ;mexican
   If cyc=<4 Then r=180 : g=40 : b=0
   If cyc=>5 And cyc=<8 Then r=255 : g=255 : b=255
   If cyc=>9 Then r=0 : g=150 : b=0
  EndIf
  If arenaRopeType>0 Then r=255 : g=255 : b=255
  ;novelty type
  ropTex=0 : ropFX=0
  If arenaRopeType=1 Then ropTex=tBarbs : ropFX=0
  If arenaRopeType=2 Then ropTex=tElectric : ropFX=1
  If arenaRopeType=3 Then ropTex=tFlames(1) : ropFX=1
  If r=0 And g=0 And b=0 Then ropTex=tFlames(0)
  If ropTex>0
   r=255 : g=255 : b=255
   EntityTexture FindChild(rope(cyc),"RopeA"),ropTex : EntityFX FindChild(rope(cyc),"RopeA"),ropFX
   EntityTexture FindChild(rope(cyc),"RopeB"),ropTex : EntityFX FindChild(rope(cyc),"RopeB"),ropFX
   EntityTexture FindChild(rope(cyc),"RopeC"),ropTex : EntityFX FindChild(rope(cyc),"RopeC"),ropFX
  EndIf
  ;apply colour
  EntityColor FindChild(rope(cyc),"RopeA"),r,g,b
  EntityColor FindChild(rope(cyc),"RopeB"),r,g,b
  EntityColor FindChild(rope(cyc),"RopeC"),r,g,b
 Next
 ;placing
 PlaceRopes(1,46.75)
 PlaceRopes(5,39.2) 
 PlaceRopes(9,32)
 ropTexPos#=1
End Function

;****************************************************************************
;////////////////////////// 26. PREVIEW ARENA ///////////////////////////////
;****************************************************************************
Function PreviewArena()
Loader("Please Wait","Constructing the arena...")
ConstructArena()
;camera & atmos
camPivot=CreatePivot()
cam=CreateCamera()
CameraViewport cam,0,0,GraphicsWidth(),GraphicsHeight()
camX#=69 : camZ#=150 : camY#=80
camTX#=camX# : camTZ#=camZ# : camTY#=camY#
camType=8 : camFoc=1 : camSpeed#=0.5
PositionEntity cam,camX#,camY#,camZ#
light=CreateLight(1) 
LightColor light,180,180,180
PositionEntity light,0,100,0
;contruct arena
PrepareArena()
;cam focus
dummy=CreatePivot()
dumX#=-30 : dumY#=30 : dumZ#=-150
;init crowd
LoopSound sCrowd(1)
chCrowd=PlaySound(sCrowd(1))
If arenaCrowd=0 Then ChannelVolume chCrowd,0.05
If arenaCrowd=1 Then ChannelVolume chCrowd,0.5
If arenaCrowd=2 Then ChannelVolume chCrowd,1.2
ChannelVolume chSong,0.4
;frame rating
UpdateWorld
RenderWorld 1
period=1000/30
time=MilliSecs()-period
go=0 : gotim=0
While go=0

	Cls
	Repeat
	 elapsed=MilliSecs()-time 
	Until elapsed
	;how many 'frames' have elapsed	
	ticks=elapsed/period
	
	;fractional remainder
	tween#=Float(elapsed Mod period)/Float(period)
	
For k=1 To ticks
	time=time+period
	;If k=ticks Then CaptureWorld
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	;portal
    gotim=gotim+1
	If gotim>50 And keytim=0
	 If KeyDown(keyEscape) Or KeyDown(keyProceed) Or JoyDown(1) Or MouseDown(1) Then go=1
    EndIf
    If gotim>500 Then go=1
    If gotim=50 And arenaCrowd=0 Then PlaySound sCrowd(8) 
    If gotim=50 And arenaCrowd=1 Then PlaySound sCrowd(10)
    If gotim=50 And arenaCrowd=2 Then PlaySound sCrowd(2)

    ;CAMERA
    dumX#=dumX#+0.7
    PositionEntity cam,camX#,camY#,camZ#
    PositionEntity dummy,dumX#,dumY#,dumZ#
    PointEntity light,dummy
    PointEntity cam,dummy
	
UpdateWorld
Next
RenderWorld 1

;DISPLAY
DrawImage gFed(gamFed),90,55
If gotim>50
 SetFont font2
 Outline("Tonight's show has been attended by",325,55,0,0,0,235,195,255)
 Outline("fans!",604,55,0,0,0,235,195,255)
 SetFont font4
 Outline(GetFigure$(gamAttendance),530,55,0,0,0,255,Rnd(130,230),0) 
EndIf

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()

Wend
;leave
PlaySound sMenuGo
StopChannel chCrowd
ChannelVolume chSong,1
FreeEntity arena
For cyc=1 To 12
 FreeEntity rope(cyc)
Next
FreeEntity dummy
FreeEntity light
FreeEntity lightPivot
FreeEntity cam 
FreeEntity camPivot
If tBackWall>0 Then FreeTexture tBackWall
If tBackGround>0 Then FreeTexture tBackGround
If tArenaWall>0 Then FreeTexture tArenaWall
If tArenaRoof>0 Then FreeTexture tArenaRoof
If tArenaGround>0 Then FreeTexture tArenaGround
If tArenaApron>0 Then FreeTexture tArenaApron
If tArenaCanvas>0 Then FreeTexture tArenaCanvas
;proceed
SaveProgress()
screen=17
;risk invasion
randy=Rnd(0,4)
If randy=0
 Repeat
  negChar=fedRoster(fed,Rnd(1,fedSize(fed)))
 Until negChar<>gamChar
 Repeat
  pChar(4)=Rnd(1,no_chars)
 Until charFed(pChar(4))<>gamFed And charFed(pChar(4))=<6
 negTopic=65 : screen=23
EndIf
;ending segments
ending=0
If gamMission>0 And gamMissTime=GetDate() Then ending=1 ;failed
If showRank(fed)=1 And gamCompleted=0 Then ending=2 ;success
If ending>0
 matchPreset=1 : GetMatch() : matchPromo=50+ending
 no_refs=0 : no_plays=2 : matchTimeLim=1
 pChar(1)=gamChar : pChar(2)=62
 For count=1 To playLim
  pControl(count)=0
 Next
 pControl(1)=3
 screen=3
EndIf
End Function