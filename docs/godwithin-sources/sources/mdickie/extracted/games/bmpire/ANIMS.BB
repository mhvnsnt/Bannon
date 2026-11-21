;---------------------- BOOKING MPIRE ------------------------
;aaaaaaaaaaaaa ANIMATIONS aaaaaaaaaaaaaaaaaaaaaaaaaaa

;ROUTINES
Function Anims(cyc)
 
 ;NULL
 If pAnim(cyc)=0
  ResetExcuses(cyc,0)
  pGrappling(cyc)=0 : pProjection(cyc)=0
  ;burn hands!
  randy=Rnd(0,200)
  If randy=0 And pHolding(cyc)>0 And weapBurning(pHolding(cyc))=1
   PlaySound sBurn : PlaySound sPain(Rnd(1,3)) : pHealth(cyc)=pHealth(cyc)-1
   pAnim(cyc)=21 : pAnimTim(cyc)=-1 : DropWeapon(cyc,0)
   pScarred(cyc,10)=pScarred(cyc,10)+1
   If pScarred(cyc,10)>4 Then pScarred(cyc,10)=4
   EntityTexture pLimb(cyc,10),tScar(pScarred(cyc,10)),0,2
  EndIf
 EndIf
 ;STAND DELAY
 If pAnim(cyc)=1
  pReady(cyc)=0 : pState(cyc)=-1
  If pAnimTim(cyc)=0 Then Animate p(cyc),1,1,Seq(1),10
  If pAnimTim(cyc)=>10 Then Revert(cyc)
 EndIf
 ;FORCED RUNNING
 If pAnim(cyc)=2
  pReady(cyc)=0 : pOldState(cyc)=2 : pState(cyc)=2 : pHP(cyc)=1 : pTA#(cyc)=pYA#(cyc)
  MoveEntity p(cyc),0,0,pSpeed#(cyc)+0.8
  pX#(cyc)=EntityX(p(cyc)) : pZ#(cyc)=EntityZ(p(cyc)) 
  pStepTim(cyc)=pStepTim(cyc)+2
  ;check for bounce
  RopeBounce(cyc,1) 
  If pAnim(cyc)<>3
   ;obstacles
   impact=0
   For v=1 To no_blocks
    If pX#(cyc)<wBlockX2#(v) And pX#(cyc)>wBlockX1#(v) And pZ#(cyc)<wBlockZ2#(v) And pZ#(cyc)>wBlockZ1#(v) And pY#(cyc)>wBlockY1#(v) And pY#(cyc)<wBlockY2#(v)
     If pRunUp(cyc)=>1 Then impact=1 Else impact=-1
    EndIf
   Next
   For v=1 To no_items
    If pX#(cyc)<iX#(v)+30 And pX#(cyc)>iX#(v)-30 And pZ#(cyc)<iZ#(v)+30 And pZ#(cyc)>iZ#(v)-30 And pY#(cyc)>iY#(v)-5 And pY#(cyc)<iY#(v)+10 And iState(v)=0
     If ItemCollide(cyc,v,pX#(cyc),pZ#(cyc),0.5)=1
      If pRunUp(cyc)=>1 Then impact=2 Else impact=-1
     EndIf
    EndIf
   Next
   For v=1 To no_plays
    If pAnim(v)=100 Or (pAnim(v)=>10 And pAnim(v)=<19) Then checker#=5.5 Else checker#=8
    If pX#(cyc)<CurrX#(v)+checker# And pX#(cyc)>CurrX#(v)-checker# And pZ#(cyc)<CurrZ#(v)+checker# And pZ#(cyc)>CurrZ#(v)-checker# And pY#(cyc)=pY#(v) And cyc<>v
     If pRunUp(cyc)=>1 And StompViable(v)=0 Then impact=1 Else impact=-1
     If impact=1 And AttackViable(v) Then pAnim(v)=Rnd(20,21) : pAnimTim(v)=0 : pHealth(v)=pHealth(v)-1 : pHP(v)=pHP(v)-1 : pFallA#(v)=pYA#(cyc)
    EndIf
   Next
   ;impact (-1=stop,0=null,1=solid smash,2=stumble over)
   If impact=1 Or impact=2 
    PlaySound sPain(Rnd(1,3)) : PlaySound sImpact2 : ProduceSound(sHit(Rnd(1,2)),11000,1)
    pHealth(cyc)=pHealth(cyc)-2 : pHP(cyc)=0 : pDT(cyc)=200-pHealth(cyc) : Blade(cyc,10)
    pAnim(cyc)=Rnd(30,31) : pAnimTim(cyc)=0 : entScore=entScore+6
    If impact=2 Then pYA#(cyc)=pYA#(cyc)+180
   EndIf
   ;stop
   If pSpecial(cyc)>0 Or InVicinity(cyc,pFoc(cyc),15) Then randy=Rnd(0,10) Else randy=Rnd(0,50)
   If pAnimTim(cyc)>3 And randy=0 Then Revert(cyc) : pOldAnim(cyc)=0 : pMomentum(cyc)=5 : pHP(cyc)=1
   If impact=-1 Then Revert(cyc) : pAnim(cyc)=1 : pHP(cyc)=5
  EndIf ;if not due a bounce
 EndIf
 ;ROPE TURN
 If pAnim(cyc)=3
  pReady(cyc)=0 : pOldState(cyc)=2 : pState(cyc)=2
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2,Seq(116),1 : pSpeeder#(cyc)=0.1
  If pAnimTim(cyc)=0 And pControl(cyc)=0 ;returning AI
   pTX#(cyc)=Rnd(wBlockX2#(2)+10,wBlockX1#(3)-10) : pTZ#(cyc)=Rnd(wBlockZ2#(5)+10,wBlockZ1#(4)-10)
  EndIf
  If pAnimTim(cyc)=4 And arenaRopeType=0 Then ProduceSound(sRopes,19000,0)
  If pAnimTim(cyc)=4 And arenaRopeType>0 Then ProduceSound(sTrash,22050,0)
  If pAnimTim(cyc)<5 Then MoveEntity p(cyc),0,0,1 
  If pAnimTim(cyc)=>25
   If pSpeeder#(cyc)<(pSpeed#(cyc)+1) Then pSpeeder#(cyc)=pSpeeder#(cyc)+0.25
   MoveEntity p(cyc),0,0,-pSpeeder#(cyc) 
  EndIf
  pX#(cyc)=EntityX(p(cyc)) : pZ#(cyc)=EntityZ(p(cyc))
  If pAnimTim(cyc)=>32 
   pYA#(cyc)=CleanAngle#(pYA#(cyc)+180) : pTA#(cyc)=pYA#(cyc) : pAnim(cyc)=pOldAnim(cyc)
   If pOldAnim(cyc)=0 
    pReady(cyc)=1 : pMomentum(cyc)=5
    If cLeft(cyc)=1 And pYA#(cyc)=270 Then pMomentum(cyc)=0
    If cRight(cyc)=1 And pYA#(cyc)=90 Then pMomentum(cyc)=0
    If cUp(cyc)=1 And pYA#(cyc)=180 Then pMomentum(cyc)=0
    If cDown(cyc)=1 And pYA#(cyc)=0 Then pMomentum(cyc)=0
   EndIf
   Animate p(cyc),1,LegSpeed#(cyc,1),Seq(3),0 
  EndIf
  ;cage hurt
  If arenaCage>0 And pAnimTim(cyc)=6
   If arenaCage<>6 Then ProduceSound(sTrash,22000,1)
   If arenaCage=6 Then ProduceSound(sMessy,22000,1) 
   Pop(cyc,Rnd(2,9),0) : entScore=entScore+3
   pHealth(cyc)=pHealth(cyc)-1 : pHP(cyc)=pHP(cyc)-1
   Scar(cyc,5) : Injure(cyc,150) : PlaySound sPain(Rnd(1,3))
   Spurt(x#,pY#(cyc)+6,z#,1) : Spurt(x#,pY#(cyc)+6,z#,1)
   cagetim=0
  EndIf
  ;collapse!
  randy=Rnd(0,100)
  If randy=0 And pAnimTim(cyc)=>15 And pHP(cyc)=<0 Then pYA#(cyc)=Rnd(0,360) : pAnim(cyc)=Rnd(30,31) : pAnimTim(cyc)=0
  ;knock apron dwellers!
  If pAnimTim(cyc)=8 
   For v=1 To no_plays
    If arenaCage>0 Then randy=1 Else randy=Rnd(0,1)
    If randy=0 And pAnim(v)=84 And InVicinity(cyc,v,15)
     pAnim(v)=20 : pAnimTim(v)=0 : pHP(v)=0
     PlaySound sHit(5) : PlaySound sPain(3)
    EndIf
   Next
  EndIf
 EndIf

 ;////////////////// ATTACKS //////////////////////////////////
 ;PUNCH
 If pAnim(cyc)=10
  pReady(cyc)=0 : pState(cyc)=-1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,3.5,Seq(6),5 : pSting(cyc)=1
  If pOldAnim(cyc)<>84
   If pAnimTim(cyc)>5 And pAnimTim(cyc)<10 And Isolated(cyc,7) Then MoveEntity p(cyc),0,0,0.3
   pX#(cyc)=EntityX(p(cyc)) : pZ#(cyc)=EntityZ(p(cyc))
  EndIf
  If pAnimTim(cyc)=4 And pHolding(cyc)>0 Then ProduceSound(sSwing,22000,0)
  If pAnimTim(cyc)=4 And pHolding(cyc)=0 Then ProduceSound(sSwing,22000,0.4)
  If pAnimTim(cyc)=>10 And pAnimTim(cyc)=<12 And pSting(cyc)=1
   For v=1 To no_plays
    If AttackViable(v)=1
	 If InRange(cyc,v,2,4)=1 And pSting(cyc)=1
	  ProduceSound(sHit(Rnd(1,2)),11000,1) : PlaySound sPain(Rnd(1,2))
	  ImpactChecks(v) : pSting(cyc)=0 : pReady(v)=0 
	  pAnim(v)=20 : pAnimTim(v)=0 : pFallA#(v)=pYA#(cyc)
	  If pControl(v)=0 Or optAutoFoc=1 Then pFoc(v)=cyc
	  pHealth(v)=pHealth(v)-Rnd(1,pStr(cyc)/18) : pHP(v)=pHP(v)-Rnd(1,pStr(cyc)/18)
	  pDT(v)=200-pHealth(v) : entScore=entScore+Rnd(1,pStr(cyc)/18)
	  pHeat(cyc)=pHeat(cyc)+Rnd(1,3) : pHeat(v)=pHeat(v)-1 : Pop(cyc,Rnd(2,7),0.5)
	  WeaponImpact(cyc,v) : Spurt(pX#(v),pY#(v)+25,pZ#(v),Rnd(0,1))
	  pTouched(v)=cyc : Blade(v,25) : ClockInvader(cyc,v)
	  randy=Rnd(0,5)
	  If randy=0 Then pDazeTim(v)=Rnd(50,250)
	 EndIf
	EndIf
   Next
  EndIf
  If pAnimTim(cyc)=>20 Or (pAnimTim(cyc)=>15 And pSpecial(cyc)>0 And cAttack(cyc)=1)
   Revert(cyc) : pAnim(cyc)=pOldAnim(cyc)
   If pOldAnim(cyc)<>0 Then pReady(cyc)=0
  EndIf
  If HoldingBroad(cyc) And pOldAnim(cyc)<>84 Then pAnim(cyc)=14 : pAnimTim(cyc)=0
 EndIf
 ;KICK
 If pAnim(cyc)=11
  pReady(cyc)=0 : pState(cyc)=-1 : move=charKick(pChar(cyc))
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,kickSpeed#(move),Seq(8),5 : pSting(cyc)=1
  If pAnimTim(cyc)=kickImpactTim(move)/2 Then ProduceSound(sSwing,22000,0.4)
  If pAnimTim(cyc)>10 And pAnimTim(cyc)<15 And Isolated(cyc,7) Then MoveEntity p(cyc),0,0,0.4
  pX#(cyc)=EntityX(p(cyc)) : pZ#(cyc)=EntityZ(p(cyc))
  If pAnimTim(cyc)=>kickImpactTim(move) And pAnimTim(cyc)=<kickImpactTim(move)+2 And pSting(cyc)=1
   For v=1 To no_plays
    If AttackViable(v)=1
	 If InRange(cyc,v,2,4)=1 And pSting(cyc)=1
	  ProduceSound(sHit(3),11000,1) : PlaySound sPain(Rnd(1,3))
	  ImpactChecks(v) : pSting(cyc)=0 : pReady(v)=0 : ClockInvader(cyc,v)
	  pAnim(v)=21 : pAnimTim(v)=0 : pFallA#(v)=pYA#(cyc)
	  If pControl(v)=0 Or optAutoFoc=1 Then pFoc(v)=cyc
	  pHealth(v)=pHealth(v)-Rnd(1,pStr(cyc)/15) : pHP(v)=pHP(v)-Rnd(1,pStr(cyc)/15)
	  pHeat(cyc)=pHeat(cyc)+Rnd(1,3) : pHeat(v)=pHeat(v)-1 : entScore=entScore+Rnd(1,pStr(cyc)/18)
	  pTouched(v)=cyc : pDT(v)=200-pHealth(v) : Spurt(pX#(v),pY#(v)+15,pZ#(v),0)
	  If kickStyle(move)=1 Then WeaponImpact(cyc,v)
	  randy=Rnd(0,1)
	  If randy=0 Then Pop(cyc,Rnd(2,7),0)
	 EndIf
	EndIf
   Next
  EndIf
  If pAnimTim(cyc)=>kickDuration(move) Then Revert(cyc)
 EndIf
 ;STOMP
 If pAnim(cyc)=12
  pReady(cyc)=0 : pState(cyc)=-1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,3,Seq(16),5
  If pAnimTim(cyc)=10
   sting=1
   For v=1 To no_plays
    If StompViable(v)=1
	 If InRange(cyc,v,2,4)=1 And sting=1
	  ProduceSound(sHit(3),11000,1) : PlaySound sPain(Rnd(1,3))
	  GroundImpactChecks(v) : StompedAnims(v) : sting=0
	  pHealth(v)=pHealth(v)-Rnd(0,1) : pDT(v)=pDT(v)-5 : pTouched(v)=cyc
	  entScore=entScore+1 : ClockInvader(cyc,v)
	  randy=Rnd(0,1)
	  If randy=0 Then Pop(cyc,Rnd(2,7),0)
	 EndIf
	EndIf
   Next
  EndIf
  If pAnimTim(cyc)=11 Then pStepTim(cyc)=21
  If pAnimTim(cyc)=>20 Then Revert(cyc)
 EndIf
 ;RUNNING ATTACK
 If pAnim(cyc)=13
  pReady(cyc)=0 : pState(cyc)=-1 : move=charRunAttack(pChar(cyc))
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,runSpeed#(move),Seq(19),5 : pSting(cyc)=1
  If pAnimTim(cyc)<runTravelTim(move) And Isolated(cyc,7) Then MoveEntity p(cyc),0,0,runTravel#(move)
  pX#(cyc)=EntityX(p(cyc)) : pZ#(cyc)=EntityZ(p(cyc))
  If pAnimTim(cyc)=runImpactTim(move)/2 Then ProduceSound(sSwing,22000,0)
  If pAnimTim(cyc)=>runImpactTim(move) And pAnimTim(cyc)=<runImpactTim(move)+3 And pSting(cyc)=1
   For v=1 To no_plays
    If AttackViable(v)=1
	 If InRange(cyc,v,3,runRange(move))=1 And pSting(cyc)=1
	  ProduceSound(sHit(5),11000,1) : PlaySound sPain(Rnd(1,3))
	  ImpactChecks(v) : pSting(cyc)=0 : pReady(v)=0 : ClockInvader(cyc,v)
	  pAnim(v)=24 : pAnimTim(v)=0 : pFallA#(v)=pYA#(cyc)
	  If pControl(v)=0 Or optAutoFoc=1 Then pFoc(v)=cyc
	  damager=pStr(cyc)/18
	  If damager<2 Then damager=2
	  pHealth(v)=pHealth(v)-damager
	  damager=pStr(cyc)/8
	  If damager<5 Then damager=5 
	  pHP(v)=pHP(v)-damager : entScore=entScore+(damager*2)
	  pHeat(cyc)=pHeat(cyc)+5 : pHeat(v)=pHeat(v)-2 : pDT(v)=275-pHealth(v)
	  pTouched(v)=cyc : Blade(v,10) : Pop(cyc,Rnd(2,7),0)
	  Spurt(pX#(v),pY#(v)+25,pZ#(v),Rnd(0,1))
	  If runStyle(move)=1 Then WeaponImpact(cyc,v)
	 EndIf
	EndIf
   Next
  EndIf
  ;bounce?
  If runBounceTim(move)>0 And pAnimTim(cyc)=runBounceTim(move)
   PlaySound sImpact3 : PlaySound sFall : Smash(cyc,pX#(cyc),pZ#(cyc)) : DropWeapon(cyc,2)
  EndIf
  If pAnimTim(cyc)=runDuration(move)/2 Then pStepTim(cyc)=30
  If pAnimTim(cyc)=>runDuration(move) Then Revert(cyc)
  If HoldingBroad(cyc) Then pAnim(cyc)=14 : pAnimTim(cyc)=0 : pRunUp(cyc)=50
 EndIf
 ;BIG ATTACK
 If pAnim(cyc)=14
  pReady(cyc)=0 : pState(cyc)=-1
  If HoldingBroad(cyc) Then move=0 Else move=charBigAttack(pChar(cyc))
  If pAnimTim(cyc)=0 And move>0 Then Animate p(cyc),3,bigSpeed#(move),Seq(37),5 : pSting(cyc)=1
  If pAnimTim(cyc)=0 And move=0 Then Animate p(cyc),3,bigSpeed#(move),Seq(171),5 : pSting(cyc)=1
  If HoldingBroad(cyc) And pAnimTim(cyc)<15 And pRunUp(cyc)>0 Then MoveEntity p(cyc),0,0,pSpeed#(cyc)
  If pAnimTim(cyc)=>10 And pAnimTim(cyc)<25 And Isolated(cyc,7) Then MoveEntity p(cyc),0,0,bigTravel#(move)
  pX#(cyc)=EntityX(p(cyc)) : pZ#(cyc)=EntityZ(p(cyc))
  If pAnimTim(cyc)=(bigImpactTim(move)/2) Then ProduceSound(sSwing,22000,0)
  If pAnimTim(cyc)=>bigImpactTim(move) And pAnimTim(cyc)=<bigImpactTim(move)+4 And pSting(cyc)=1
   For v=1 To no_plays
    If AttackViable(v)=1
	 If InRange(cyc,v,2,bigRange(move))=1 And pSting(cyc)=1
	  ProduceSound(sHit(5),11000,1) : PlaySound sPain(Rnd(2,3))
	  ImpactChecks(v) : pSting(cyc)=0 : pReady(v)=0 : ClockInvader(cyc,v)
	  pAnim(v)=24 : pAnimTim(v)=0 : pFallA#(v)=pYA#(cyc)
	  If pControl(v)=0 Or optAutoFoc=1 Then pFoc(v)=cyc 
	  damager=pStr(cyc)/18
	  If damager<2 Then damager=2
	  pHealth(v)=pHealth(v)-damager
	  damager=pStr(cyc)/10
	  If damager<4 Then damager=4
	  pHP(v)=pHP(v)-damager : entScore=entScore+(damager*2)
	  pHeat(cyc)=pHeat(cyc)+Rnd(2,6) : pHeat(v)=pHeat(v)-2 : pDT(v)=275-pHealth(v)
	  Spurt(pX#(v),pY#(v)+25,pZ#(v),Rnd(0,1))
	  If bigStyle(move)=1 Then WeaponImpact(cyc,v)
	  randy=Rnd(0,3)
	  If randy=0 Then pDazeTim(v)=Rnd(50,250)
	  pTouched(v)=cyc : Blade(v,10) : Pop(cyc,Rnd(2,7),0)
	 EndIf
	EndIf
   Next
  EndIf
  ;bounce?
  If bigBounceTim(move)>0 And pAnimTim(cyc)=bigBounceTim(move)
   PlaySound sImpact3 : PlaySound sFall : Smash(cyc,pX#(cyc),pZ#(cyc)) : DropWeapon(cyc,2)
  EndIf
  If pAnimTim(cyc)=>bigDuration(move) Then Revert(cyc)
 EndIf
 ;FLYING ATTACK
 If pAnim(cyc)=15
  pReady(cyc)=0 : pState(cyc)=-1 : move=charFlyAttack(pChar(cyc))
  pExcusedWorld(cyc)=0 : pExcusedEdge(cyc)=1
  If pAnimTim(cyc)=0
   pSting(cyc)=1 : pFaller#(cyc)=2.5 : PlaySound sSwing
   Animate p(cyc),3,1.9,Seq(38),5
   If pOldPerch(cyc)=888 Or (pPerch(cyc)=>700 And pPerch(cyc)=<703) Then pFaller#(cyc)=pFaller#(cyc)+0.5 : pFlyer#(cyc)=pFlyer#(cyc)+0.5
   ;If pPerch(cyc)=>700 And pPerch(cyc)=<703 Then pFaller#(cyc)=pFaller#(cyc)+1 : pFlyer#(cyc)=pFlyer#(cyc)+0.5
  EndIf
  If pAnimTim(cyc)=10 Then Pop(cyc,Rnd(2,9),1)
  ;flight
  If InLineWith(cyc,pFoc(cyc),22)=1 And pFoc(cyc)>0 And FlightBlocked(cyc)=0 Then pFlyer#(cyc)=pFlyer#(cyc)-0.06
  If pFlyer#(cyc)<0.6 Then pFlyer#(cyc)=0.6
  If pFlyer#(cyc)>1.6 Then pFlyer#(cyc)=1.6
  If pAnimTim(cyc)>5 And pAnimTim(cyc)=<85 Then MoveEntity p(cyc),0,0,pFlyer#(cyc)
  If pAnimTim(cyc)>85 And pAnimTim(cyc)<95 Then MoveEntity p(cyc),0,0,0.4
  pX#(cyc)=EntityX(p(cyc)) : pZ#(cyc)=EntityZ(p(cyc))
  If pAnimTim(cyc)>10
   If InConfines(pX#(cyc),pZ#(cyc),-15) Then pGround#(cyc)=wStage# Else pGround#(cyc)=wGround#
  EndIf
  If pAnimTim(cyc)>5
   If pAnimTim(cyc)>10 Then pacer#=pPerchY#(cyc)/80 Else pacer#=0.25
   If pacer#<0.2 Then pacer#=0.2
   If pacer#>0.4 Then pacer#=0.4
   If pFaller#(cyc)>-3 Then pFaller#(cyc)=pFaller#(cyc)-pacer#
   If pY#(cyc)>pGround#(cyc) And FlightBlocked(cyc)=0 Then pY#(cyc)=pY#(cyc)+pFaller#(cyc)
  EndIf
  ;impact
  dropper#=2
  If move=1 Then dropper#=4
  If move=4 Or move=5 Then dropper#=8 
  If pY#(cyc)=>pGround#(cyc)+dropper# And pY#(cyc)=<pGround#(cyc)+(dropper#+3.5)
   For v=1 To no_plays
    If AttackViable(v)=1
	 If InRange(cyc,v,3,flyRange(move))=1
	  ProduceSound(sHit(5),11000,1) : PlaySound sPain(Rnd(2,3))
	  ImpactChecks(v) : pSting(cyc)=0 : pReady(v)=0 : ClockInvader(cyc,v)
	  pAnim(v)=Rnd(30,31) : pAnimTim(v)=0 : pFallA#(v)=pYA#(cyc)
	  If flyLand(move)>0 Then pFlyer#(cyc)=0.05 : pFaller#(cyc)=2 Else pFlyer#(cyc)=0.1 : pFaller#(cyc)=0.5
	  If pControl(v)=0 Or optAutoFoc=1 Then pFoc(v)=cyc
	  pHealth(v)=pHealth(v)-(pStr(cyc)/10) : pHP(v)=0 : pDT(v)=300-pHealth(v)
	  pHeat(cyc)=pHeat(cyc)+10 : pHeat(v)=pHeat(v)-3 : entScore=entScore+15
	  pTouched(v)=cyc : Blade(v,10) : Pop(cyc,Rnd(2,7),0)
	  WeaponImpact(cyc,v) : Spurt(pX#(v),pY#(v)+25,pZ#(v),Rnd(0,1))
	  randy=Rnd(0,pAgl(cyc)/10)
	  If randy=0 Then pHP(cyc)=pHP(cyc)-1
	 EndIf
	EndIf
   Next
  EndIf
  If pY#(cyc)=>pGround#(cyc)+4 And pY#(cyc)=<pGround#(cyc)+7 Then Smash(cyc,pX#(cyc),pZ#(cyc))
  If pY#(cyc)=<pGround#(cyc) And pAnimTim(cyc)<85
   PlaySound sImpact3 : ShakeRing(cyc) : DropWeapon(cyc,0)
   pY#(cyc)=pGround#(cyc) : pFaller#(cyc)=0 : pAnimTim(cyc)=85
   If flyLand(move)>0 Then PlaySound sFall : PlaySound sPain(1)
   randy=Rnd(0,pAgl(cyc)/15)
   If (randy=0 Or flyLand(move)>0) And pSting(cyc)=1 Then PlaySound sPain(3) : pHP(cyc)=0 : pHealth(cyc)=pHealth(cyc)-1 : pDT(cyc)=pDT(cyc)+50
  EndIf
  If pHP(cyc)<1 And flyLand(move)=0 Then pY#(cyc)=pGround#(cyc) : PlaySound sPain(Rnd(1,2)) : pAnimTim(cyc)=flyDuration(move)
  If move=1 And pSting(cyc)=0 Then ender=flyDuration(move)-20 Else ender=flyDuration(move)
  If pAnimTim(cyc)=>ender
   If flyLand(move)=0 Then Revert(cyc) ;land on feet
   If flyLand(move)=1 ;land on front
    If pSting(cyc)=0 Then pDT(cyc)=Rnd(-25,50)
    pYA#(cyc)=pYA#(cyc)+180 : pAnim(cyc)=41 : pAnimTim(cyc)=0
    Animate p(cyc),3,1,Seq(14),0
   EndIf
  EndIf
 EndIf
 ;CRUSH
 If pAnim(cyc)=16
  pReady(cyc)=0 : pState(cyc)=-1
  If HoldingBroad(cyc) Then move=0 Else move=charCrush(pChar(cyc))
  If pAnimTim(cyc)=0 And move>0 Then Animate p(cyc),3,crushSpeed#(move),Seq(39),5
  If pAnimTim(cyc)=0 And move=0 Then Animate p(cyc),3,crushSpeed#(move),Seq(172),5
  If pAnimTim(cyc)=5 Then ProduceSound(sSwing,22000,0)
  If pAnimTim(cyc)=crushImpactTim(move)
   PlaySound sImpact3
   If move>0 And move<>2 Then PlaySound sFall
   sting=1
   For v=1 To no_plays
    If StompViable(v)=1
	 If InRange(cyc,v,3,4)=1 And sting=1
	  ProduceSound(sHit(3),11000,1) : PlaySound sPain(3) : Pop(cyc,Rnd(2,7),0)
	  GroundImpactChecks(v) : pTouched(v)=cyc : StompedAnims(v) : sting=0
	  pHealth(v)=pHealth(v)-Rnd(1,crushDamage(move)) : pDT(v)=pDT(v)-20 : Scar(v,1)
	  entScore=entScore+5 : ClockInvader(cyc,v) : Pop(cyc,Rnd(2,7),0)
	  If crushStyle(move)=1 Then WeaponImpact(cyc,v)
	  If move=0 
	   Smash(v,pX#(v),pZ#(v))
	   If pDT(v)>10 Then pDT(v)=pDT(v)-50
	  EndIf
	 EndIf
	EndIf
   Next
   If sting=1 And move=0 Then ProduceSound(weapSound(weapType(pHolding(cyc))),22000,1) : entScore=entScore+5
   If sting=1 And move<>2 Then Smash(cyc,pX#(cyc),pZ#(cyc)) : pHP(cyc)=0 : entScore=entScore+5
  EndIf
  If pAnimTim(cyc)>crushImpactTim(move)+5 And pHP(cyc)<1 Then pAnimTim(cyc)=crushDuration(move)
  If pAnimTim(cyc)=>crushDuration(move) Then Revert(cyc)
 EndIf
 ;FLYING CRUSH ATTACK
 If pAnim(cyc)=17
  pReady(cyc)=0 : pState(cyc)=-1 : move=charFlyCrush(pChar(cyc))
  pExcusedWorld(cyc)=0 : pExcusedEdge(cyc)=1
  If pAnimTim(cyc)=0
   pSting(cyc)=1 : pFaller#(cyc)=2.5 : pFallA#(cyc)=pYA#(cyc) : PlaySound sSwing
   Animate p(cyc),3,2,Seq(109),5
   If pOldPerch(cyc)=888 Then pFaller#(cyc)=pFaller#(cyc)+0.5 : pFlyer#(cyc)=pFlyer#(cyc)+0.5
  EndIf
  If pAnimTim(cyc)=10 Then Pop(cyc,Rnd(2,9),1)
  ;flight
  If InLineWith(cyc,pFoc(cyc),22)=1 And pFoc(cyc)>0 And FlightBlocked(cyc)=0 Then pFlyer#(cyc)=pFlyer#(cyc)-splashDrift#(move)
  If pFlyer#(cyc)<0.6 Then pFlyer#(cyc)=0.6
  If pFlyer#(cyc)>1.6 Then pFlyer#(cyc)=1.6
  PlaceDummy(cyc,pFallA#(cyc))
  If pAnimTim(cyc)>5 And pAnimTim(cyc)=<75 Then MoveEntity dummy,0,0,pFlyer#(cyc)
  If pAnimTim(cyc)>75 And pAnimTim(cyc)<85 Then MoveEntity dummy,0,0,0.3
  pX#(cyc)=EntityX(dummy) : pZ#(cyc)=EntityZ(dummy)
  If pAnimTim(cyc)>10
   If InConfines(pX#(cyc),pZ#(cyc),-15) Then pGround#(cyc)=wStage# Else pGround#(cyc)=wGround#
  EndIf
  If pAnimTim(cyc)>5
   If pAnimTim(cyc)>10 Then pacer#=pPerchY#(cyc)/100 Else pacer#=0.25
   If pacer#<0.2 Then pacer#=0.2
   If pacer#>0.4 Then pacer#=0.4
   If pFaller#(cyc)>-3 Then pFaller#(cyc)=pFaller#(cyc)-pacer#
   If pY#(cyc)>pGround#(cyc) And FlightBlocked(cyc)=0 Then pY#(cyc)=pY#(cyc)+pFaller#(cyc)
  EndIf
  If pAnimTim(cyc)>5 And pAnimTim(cyc)<75
   If cLeft(cyc)=1 Then pYA#(cyc)=pYA#(cyc)+(pAgl(cyc)/18)
   If cRight(cyc)=1 Then pYA#(cyc)=pYA#(cyc)-(pAgl(cyc)/18)
  EndIf
  ;mid-air impact
  If pY#(cyc)=>pGround#(cyc)+8 And pY#(cyc)=<pGround#(cyc)+16
   For v=1 To no_plays
    If AttackViable(v)=1 And InVicinity(cyc,v,10)=1
     If InRange(cyc,v,3,4)=1
	  ProduceSound(sHit(5),11000,1) : PlaySound sPain(Rnd(2,3))
	  ImpactChecks(v) : pSting(cyc)=0 
	  pAnim(v)=Rnd(30,31) : pAnimTim(v)=0 : pReady(v)=0
	  pFallA#(v)=pYA#(v) : pFlyer#(cyc)=0.1 : pFaller#(cyc)=0.5
	  pYA#(cyc)=pYA#(cyc)+Rnd(-30,30) : pFallA#(cyc)=pFallA#(cyc)+Rnd(-10,10)
	  If pControl(v)=0 Or optAutoFoc=1 Then pFoc(v)=cyc
	  pHealth(v)=pHealth(v)-1 : pHP(v)=0 : pDT(v)=200-pHealth(v)
	  pHeat(cyc)=pHeat(cyc)+5 : pHeat(v)=pHeat(v)-3 : entScore=entScore+5
	  pTouched(v)=cyc : Pop(cyc,Rnd(2,11),1)
	  Spurt(pX#(v),pY#(v)+23,pZ#(v),Rnd(0,1))
	 EndIf
	EndIf
   Next
  EndIf
  ;ground impact
  If pY#(cyc)=>pGround#(cyc)+4 And pY#(cyc)=<pGround#(cyc)+7
   Smash(cyc,pX#(cyc),pZ#(cyc))
   For v=1 To no_plays
    If StompViable(v)=1 And InVicinity(cyc,v,11)=1
	 ProduceSound(sHit(3),11000,1) : PlaySound sFall : PlaySound sPain(3)
	 pTouched(v)=cyc : Pop(cyc,Rnd(2,11),1) : pSting(cyc)=0
	 GroundImpactChecks(v) : StompedAnims(v) : ClockInvader(cyc,v)
	 pHealth(v)=pHealth(v)-splashDamage(move) : pDT(v)=(250-pHealth(v))+(splashDamage(move)*10)
	 entScore=entScore+(splashDamage(move)*2)
	 pHeat(cyc)=pHeat(cyc)+10 : pHeat(v)=pHeat(v)-Rnd(0,2) : Scar(v,1)
	 If splashStyle(move)=1 Then WeaponImpact(cyc,v)
	EndIf
   Next
  EndIf
  ;land
  If pY#(cyc)=<pGround#(cyc) And pAnimTim(cyc)<75
   PlaySound sFall : PlaySound sImpact3 : DropWeapon(cyc,1) : ShakeRing(cyc)
   pY#(cyc)=pGround#(cyc) : pFaller#(cyc)=0 : pAnimTim(cyc)=75 : entScore=entScore+10
   If pSting(cyc)=1 Then PlaySound sPain(3) : pHealth(cyc)=pHealth(cyc)-5 : pDT(cyc)=pDT(cyc)+(150-pAgl(cyc))
  EndIf
  If pAnimTim(cyc)=>((splashDuration(move)-70)/2)+75
   If pSting(cyc)=0 Then pDT(cyc)=0
   If splashLand(move)=1 Then pYA#(cyc)=pYA#(cyc)+180 : pAnim(cyc)=41 : pAnimTim(cyc)=0 : Animate p(cyc),3,1,Seq(14),0
   If splashLand(move)=2 Then pAnim(cyc)=40 : pAnimTim(cyc)=0
   If splashLand(move)=3 Then pAnim(cyc)=41 : pAnimTim(cyc)=0
   If splashLand(move)=4 Then pYA#(cyc)=pYA#(cyc)+180 : pAnim(cyc)=40 : pAnimTim(cyc)=0 : Animate p(cyc),3,1,Seq(10),0
  EndIf
 EndIf
 ;RUNNING CRUSH
 If pAnim(cyc)=18
  pReady(cyc)=0 : pState(cyc)=-1 : pExcusedPlays(cyc)=1
  move=charRunCrush(pChar(cyc))
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2.5,Seq(166),5
  If pAnimTim(cyc)=4 Then ProduceSound(sSwing,22000,0)
  ;travelling
  If pAnimTim(cyc)<32 
   MoveEntity p(cyc),0,0,rushTravel#(move)
   pX#(cyc)=EntityX(p(cyc)) : pZ#(cyc)=EntityZ(p(cyc))
  EndIf
  ;impact
  If pAnimTim(cyc)=27
   PlaySound sImpact3 : PlaySound sFall : ShakeRing(cyc)
   sting=1
   For v=1 To no_plays
    If StompViable(v)=1 And InVicinity(cyc,v,12)=1 And sting=1
	 ProduceSound(sHit(3),11000,1) : PlaySound sPain(3) : Pop(cyc,Rnd(2,7),0)
	 GroundImpactChecks(v) : pTouched(v)=cyc : StompedAnims(v) : sting=0
	 pHealth(v)=pHealth(v)-rushDamage(move) : pDT(v)=pDT(v)+50 : Pop(cyc,Rnd(2,7),0)
	 entScore=entScore+(rushDamage(move)*2) : ClockInvader(cyc,v)
	 pHeat(v)=pHeat(v)-1 : Scar(v,1) : Smash(v,pX#(v),pZ#(v))
	 If rushStyle(move)=1 Then WeaponImpact(cyc,v)
	EndIf
   Next
   If sting=1
    PlaySound sPain(3) : Smash(cyc,pX#(cyc),pZ#(cyc)) : DropWeapon(cyc,0) : Pop(cyc,Rnd(2,8),0)
    pHealth(cyc)=pHealth(cyc)-1 : pHP(cyc)=0 : pDT(cyc)=pDT(cyc)+(150-pAgl(cyc))
   EndIf
  EndIf
  ;leave
  If pAnimTim(cyc)=>rushDuration(move)
   If rushLand(move)=1 Then pYA#(cyc)=pYA#(cyc)+180 : pAnim(cyc)=41 : pAnimTim(cyc)=0 : Animate p(cyc),3,1,Seq(14),0
   If rushLand(move)=2 Then pAnim(cyc)=40 : pAnimTim(cyc)=0
   If rushLand(move)=3 Then pAnim(cyc)=41 : pAnimTim(cyc)=0
   If rushLand(move)=4 Then pYA#(cyc)=pYA#(cyc)+180 : pAnim(cyc)=40 : pAnimTim(cyc)=0 : Animate p(cyc),3,1,Seq(10),0
  EndIf
 EndIf

 ;/////////////////// HURTING ///////////////////////////
 ;HURT FACE
 If pAnim(cyc)=20
  pReady(cyc)=0 : pState(cyc)=-1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,Rnd(0.75,2.5),Seq(7),5
  PlaceDummy(cyc,pFallA#(cyc))
  If pAnimTim(cyc)<7 And pPerch(cyc)=0 Then MoveEntity dummy,0,0,0.4
  pX#(cyc)=EntityX(dummy) : pZ#(cyc)=EntityZ(dummy)
  randy=Rnd(0,20)
  If optDiff=3 And pControl(cyc)=0 Then randy=Rnd(0,13)
  If optDiff=4 And pControl(cyc)=0 Then randy=Rnd(0,8)
  If optDiff=5 And pControl(cyc)=0 Then randy=Rnd(0,5)
  If pSpecial(cyc)>0 Or pDazeTim(cyc)>25 Then randy=Rnd(0,3)
  If randy=0 And pAnimTim(cyc)>2 Then pAnimTim(cyc)=100
  If pHP(cyc)<1 Then pAnimTim(cyc)=100
  If pAnimTim(cyc)=>30 Then Revert(cyc)
  LoseGrapple(cyc) : DropItem(cyc) : FallOff(cyc)
 EndIf
 ;HURT BODY
 If pAnim(cyc)=21
  pReady(cyc)=0 : pState(cyc)=-1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,Rnd(0.75,2.5),Seq(12),5 : DropWeapon(cyc,1)
  PlaceDummy(cyc,pFallA#(cyc))
  If pAnimTim(cyc)<7 And pPerch(cyc)=0 Then MoveEntity dummy,0,0,0.5
  pX#(cyc)=EntityX(dummy) : pZ#(cyc)=EntityZ(dummy)
  randy=Rnd(0,20)
  If optDiff=3 And pControl(cyc)=0 Then randy=Rnd(0,13)
  If optDiff=4 And pControl(cyc)=0 Then randy=Rnd(0,8)
  If optDiff=5 And pControl(cyc)=0 Then randy=Rnd(0,5)
  If pSpecial(cyc)>0 Or pDazeTim(cyc)>25 Then randy=Rnd(0,3)
  If randy=0 And pAnimTim(cyc)>2 Then pAnimTim(cyc)=100
  If pHP(cyc)<1 Then pAnimTim(cyc)=100
  If pAnimTim(cyc)=>30 Then Revert(cyc)
  LoseGrapple(cyc) : DropItem(cyc) : FallOff(cyc)
 EndIf
 ;HURT LYING ON BACK
 If pAnim(cyc)=22
  pReady(cyc)=0 : pState(cyc)=-1 : pOldState(cyc)=-1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,Rnd(0.7,2.0),Seq(17),1 : DropWeapon(cyc,1)
  If pDT(cyc)=<0 Then randy=0 Else randy=Rnd(0,300)
  If randy=0 And pAnimTim(cyc)=>5 Then pAnimTim(cyc)=100
  If pAnimTim(cyc)=>25 Then pAnim(cyc)=40 : pAnimTim(cyc)=20
 EndIf
 ;HURT LYING ON FRONT
 If pAnim(cyc)=23
  pReady(cyc)=0 : pState(cyc)=-1 : pOldState(cyc)=-1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,Rnd(0.7,2.0),Seq(18),1
  If pDT(cyc)=<0 Then randy=0 Else randy=Rnd(0,300)
  If randy=0 And pAnimTim(cyc)=>5 Then pAnimTim(cyc)=100
  If pAnimTim(cyc)=>25 Then pAnim(cyc)=41 : pAnimTim(cyc)=20
 EndIf
 ;HURT BIG
 If pAnim(cyc)=24
  pReady(cyc)=0 : pState(cyc)=-1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.5,Seq(7),5
  PlaceDummy(cyc,pFallA#(cyc))
  If pAnimTim(cyc)<10 And pPerch(cyc)=0 Then MoveEntity dummy,0,0,0.6
  pX#(cyc)=EntityX(dummy) : pZ#(cyc)=EntityZ(dummy)
  randy=Rnd(0,25)
  If optDiff=3 And pControl(cyc)=0 Then randy=Rnd(0,20)
  If optDiff=4 And pControl(cyc)=0 Then randy=Rnd(0,15)
  If optDiff=5 And pControl(cyc)=0 Then randy=Rnd(0,10)
  If pSpecial(cyc)>0 Or pDazeTim(cyc)>25 Then randy=Rnd(0,5)
  If randy=0 And pAnimTim(cyc)>4 Then pAnimTim(cyc)=100
  If pHP(cyc)<1 Then pAnimTim(cyc)=100
  If pAnimTim(cyc)=>40 Then Revert(cyc)
  LoseGrapple(cyc) : DropItem(cyc) : FallOff(cyc)
 EndIf

 ;////////////////////// FALLING /////////////////////
 ;FALL ONTO BACK
 If pAnim(cyc)=30
  pReady(cyc)=0 : pState(cyc)=-1 : pExcusedItems(cyc)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.5,Seq(9),5
  If pAnimTim(cyc)<27 Then MoveEntity p(cyc),0,0,-0.6
  pX#(cyc)=EntityX(p(cyc)) : pZ#(cyc)=EntityZ(p(cyc))
  If pAnimTim(cyc)=20 Then PlaySound sFall : Smash(cyc,pX#(cyc),pZ#(cyc)) : Scar(cyc,1)
  randy=Rnd(0,8)
  If randy=0 And pAnimTim(cyc)<10 Then FallOut(cyc,pX#(cyc),pZ#(cyc),0)
  If pAnimTim(cyc)=>36 Then pAnim(cyc)=40 : pAnimTim(cyc)=0
  LoseGrapple(cyc) : DropItem(cyc) : FallOff(cyc)
 EndIf
 ;FALL ONTO FRONT
 If pAnim(cyc)=31
  pReady(cyc)=0 : pState(cyc)=-1 : pExcusedItems(cyc)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.5,Seq(13),5
  If pAnimTim(cyc)<35 Then MoveEntity p(cyc),0,0,-0.5
  pX#(cyc)=EntityX(p(cyc)) : pZ#(cyc)=EntityZ(p(cyc))
  If pAnimTim(cyc)=24 Then Smash(cyc,pX#(cyc),pZ#(cyc))
  If pAnimTim(cyc)=27 Then PlaySound sFall : Scar(cyc,1)
  randy=Rnd(0,8)
  If randy=0 And pAnimTim(cyc)<10 Then FallOut(cyc,pX#(cyc),pZ#(cyc),0)
  If pAnimTim(cyc)=>41 Then pAnim(cyc)=41 : pAnimTim(cyc)=0
  LoseGrapple(cyc) : DropItem(cyc) : FallOff(cyc)
 EndIf
 ;FALL FROM A HEIGHT
 If pAnim(cyc)=32 Or pAnim(cyc)=33
  pReady(cyc)=0 : pState(cyc)=-1 : pExcusedItems(cyc)=1 
  pExcusedWorld(cyc)=0 : pExcusedEdge(cyc)=0
  If pAnimTim(cyc)=0
   pSpeeder#(cyc)=25/(pY#(cyc)-pGround#(cyc)) 
   If pSpeeder#(cyc)>1.3 Then pSpeeder#(cyc)=1.3
   If pSpeeder#(cyc)<0.8 Then pSpeeder#(cyc)=0.8
   pFaller#(cyc)=2 ;(pY#(cyc)-pGround#(cyc))/20
   If pOldPerch(cyc)=666 Then pFaller#(cyc)=1
   If pAnim(cyc)=32 Then Animate p(cyc),3,pSpeeder#(cyc),Seq(54),5
   If pAnim(cyc)=33 Then Animate p(cyc),3,pSpeeder#(cyc),Seq(56),5
  EndIf
  If pAnimTim(cyc)=3 Then PlaySound sPain(4)
  If pAnimTim(cyc)=10 Then Pop(cyc,Rnd(2,9),0)
  ;avoid disfunctional angles
  If pOldPerch(cyc)=888 And PassageClear(cyc,pYA#(cyc),-30)=0
   its=0
   Repeat
    pYA#(cyc)=pYA#(cyc)+5
    If pYA#(cyc)>360 Then pYA#(cyc)=0
    its=its+1
    If its>1000 Then Exit
   Until PassageClear(cyc,pYA#(cyc),-30)=1
  EndIf
  ;flight
  If pOldPerch(cyc)=888 Or pOldPerch(cyc)=666 Then flyer#=-1 Else flyer#=-0.6
  MoveEntity p(cyc),0,0,flyer#
  pX#(cyc)=EntityX(p(cyc)) : pZ#(cyc)=EntityZ(p(cyc))
  If InConfines(pX#(cyc),pZ#(cyc),-20) And pY#(cyc)<wStage# Then pGround#(cyc)=wStage# Else pGround#(cyc)=wGround#
  If pFaller#(cyc)>-2.5 Then pFaller#(cyc)=pFaller#(cyc)-0.175
  If pY#(cyc)>pGround#(cyc) And (FlightBlocked(cyc)=0 Or pAnimTim(cyc)>100) Then pY#(cyc)=pY#(cyc)+pFaller#(cyc)
  If pY#(cyc)=>pGround#(cyc)+4 And pY#(cyc)=<pGround#(cyc)+7 Then Smash(cyc,pX#(cyc),pZ#(cyc))
  If pY#(cyc)=<pGround#(cyc)
   PlaySound sImpact3 : PlaySound sFall : Scar(cyc,3) : Injure(cyc,10)
   pHealth(cyc)=pHealth(cyc)-2 : pDT(cyc)=pDT(cyc)+100 : pHeat(cyc)=pHeat(cyc)-2
   pY#(cyc)=pGround#(cyc) : pAnimTim(cyc)=0 : ShakeRing(cyc) : entScore=entScore+10
   If pAnim(cyc)=32 Then pAnim(cyc)=34 Else pAnim(cyc)=35
  EndIf
  LoseGrapple(cyc) : DropItem(cyc)
 EndIf
 ;BOUNCE ON BACK
 If pAnim(cyc)=34
  pReady(cyc)=0 : pState(cyc)=-1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.2,Seq(55),5
  If pAnimTim(cyc)<5 Then pY#(cyc)=pY#(cyc)+0.6
  If pAnimTim(cyc)>5 Then pY#(cyc)=pY#(cyc)-0.6
  If pY#(cyc)<pGround#(cyc) Then pY#(cyc)=pGround#(cyc)
  If pAnimTim(cyc)<20 Then MoveEntity p(cyc),0,0,-0.3
  pX#(cyc)=EntityX(p(cyc)) : pZ#(cyc)=EntityZ(p(cyc))
  If pAnimTim(cyc)=5 Then ProduceSound(sFall,8000,0.5) : PlaySound sPain(1)
  If pAnimTim(cyc)=>30 Then pAnim(cyc)=40 : pAnimTim(cyc)=0
 EndIf
 ;BOUNCE ON FRONT
 If pAnim(cyc)=35
  pReady(cyc)=0 : pState(cyc)=-1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.2,Seq(57),5
  If pAnimTim(cyc)<20 Then MoveEntity p(cyc),0,0,-0.3
  pX#(cyc)=EntityX(p(cyc)) : pZ#(cyc)=EntityZ(p(cyc))
  If pAnimTim(cyc)=5 Then ProduceSound(sFall,8000,0.5) : PlaySound sPain(1)
  If pAnimTim(cyc)=>30 Then pAnim(cyc)=41 : pAnimTim(cyc)=0
 EndIf
 ;THROWN OUT OF RING ONTO BACK/FRONT
 If pAnim(cyc)=36 Or pAnim(cyc)=37
  pReady(cyc)=0 : pState(cyc)=-1 : pExcusedItems(cyc)=1 
  pExcusedWorld(cyc)=1 : pExcusedEdge(cyc)=1
  If pAnimTim(cyc)=0
   pFaller#(cyc)=2
   If OverBuckles(cyc)=1 Then pFaller#(cyc)=3
   If pAnim(cyc)=36 Then Animate p(cyc),3,1.5,Seq(104),0
   If pAnim(cyc)=37 Then Animate p(cyc),3,1.5,Seq(105),0
  EndIf
  If pAnimTim(cyc)=3 Then PlaySound sPain(4)
  If pAnimTim(cyc)=10 Then Pop(cyc,Rnd(2,9),matchOTT)
  ;avoid narrow angles
  If pFlyer#(cyc)>0 Then checker#=40 Else checker=-40
  If PassageClear(cyc,pFallA#(cyc),checker#)=0
   its=0
   Repeat
    pFallA#(cyc)=pFallA#(cyc)+5
    its=its+1
    If its>1000 Then Exit
   Until PassageClear(cyc,pFallA#(cyc),checker#)=1
  EndIf
  ;translate flight
  PlaceDummy(cyc,pFallA#(cyc))
  If pAnimTim(cyc)=0 Then MoveEntity dummy,0,0,(pFlyer#(cyc)*2)
  If pAnimTim(cyc)<35 Then MoveEntity dummy,0,0,pFlyer#(cyc)
  If pAnimTim(cyc)>35 And pAnimTim(cyc)<50 Then MoveEntity dummy,0,0,pFlyer#(cyc)/4
  pX#(cyc)=EntityX(dummy) : pZ#(cyc)=EntityZ(dummy)
  If InConfines(pX#(cyc),pZ#(cyc),-30) Then pGround#(cyc)=wStage# Else pGround#(cyc)=wGround#
  If pFaller#(cyc)>-3 Then pFaller#(cyc)=pFaller#(cyc)-0.25
  If pY#(cyc)>pGround#(cyc) And FlightBlocked(cyc)=0 Then pY#(cyc)=pY#(cyc)+pFaller#(cyc)
  If pY#(cyc)<pGround#(cyc) Then pY#(cyc)=pGround#(cyc)
  ;impact
  If pAnimTim(cyc)=30 Then Smash(cyc,pX#(cyc),pZ#(cyc))
  If pAnimTim(cyc)=36
   PlaySound sFall : PlaySound sImpact3 : Pop(cyc,Rnd(2,11),1) : entScore=entScore+20
   Scar(cyc,3)  : Injure(cyc,10) : DropWeapon(cyc,0) : pHeat(cyc)=pHeat(cyc)-3
   pHealth(cyc)=pHealth(cyc)-Rnd(7,15) : pDT(cyc)=pDT(cyc)+(300-pHealth(cyc))
   Spurt(pX#(cyc),pY#(cyc)+5,pZ#(cyc),0) : Spurt(pX#(cyc),pY#(cyc)+5,pZ#(cyc),0)
   If pAnim(cyc)=36 Then Spurt(pX#(cyc),pY#(cyc)+5,pZ#(cyc),1) : Blade(cyc,5)
  EndIf
  If pAnimTim(cyc)=46 Then ProduceSound(sFall,8000,0.5) : PlaySound sPain(1)
  If pAnimTim(cyc)=>60
   pY#(cyc)=pGround#(cyc) : pAnimTim(cyc)=0
   If pAnim(cyc)=36 Then pAnim(cyc)=40 Else pAnim(cyc)=41 
  EndIf
 EndIf
 ;KNOCKED OUT OF RING
 If pAnim(cyc)=38
  pReady(cyc)=0 : pState(cyc)=-1 : pProjection(cyc)=2
  pExcusedItems(cyc)=1 : pExcusedWorld(cyc)=1 : pExcusedEdge(cyc)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2,Seq(106),5
  If pAnimTim(cyc)=3 Then PlaySound sPain(4)
  If pAnimTim(cyc)=10 Then Pop(cyc,Rnd(2,9),matchOTT)
  If pAnimTim(cyc)=6 
   If pYA#(cyc)=180 Then TouchRope(cyc,1,1) : TouchRope(cyc,5,1) : TouchRope(cyc,9,1) ;top
   If pYA#(cyc)=90 Then TouchRope(cyc,2,1) : TouchRope(cyc,6,1) : TouchRope(cyc,10,1) ;right
   If pYA#(cyc)=0 Then TouchRope(cyc,3,1) : TouchRope(cyc,7,1) : TouchRope(cyc,11,1) ;bottom
   If pYA#(cyc)=270 Then TouchRope(cyc,4,1) : TouchRope(cyc,8,1) : TouchRope(cyc,12,1) ;left
  EndIf
  If pAnimTim(cyc)=42 Then Smash(cyc,pProjX#(cyc),pProjZ#(cyc))
  If pAnimTim(cyc)=48
   PlaySound sFall : PlaySound sImpact3 : Scar(cyc,3) 
   Pop(cyc,Rnd(2,11),1) : Injure(cyc,10) : DropWeapon(cyc,1) : entScore=entScore+15
   pHealth(cyc)=pHealth(cyc)-4 : pDT(cyc)=pDT(cyc)+100 : pHeat(cyc)=pHeat(cyc)-2
   Spurt(pProjX#(cyc),pProjY#(cyc),pProjZ#(cyc),0) : Spurt(pProjX#(cyc),pProjY#(cyc),pProjZ#(cyc),0)
  EndIf
  If pAnimTim(cyc)=57 Then ProduceSound(sFall,8000,0.5) : PlaySound sPain(1)
  If pAnimTim(cyc)=>65
   EndProjection(cyc) : pYA#(cyc)=pYA#(cyc)+180 : pY#(cyc)=wGround#
   pAnim(cyc)=40 : pAnimTim(cyc)=0 : ForceOutRing(cyc,-1)
   Animate p(cyc),3,1,Seq(10),0
  EndIf
 EndIf
 
 ;//////////////// LYING AND CRAWLING ////////////////////
 ;LYING ON BACK
 If pAnim(cyc)=40
  pReady(cyc)=0 : pState(cyc)=10 : pPerch(cyc)=0 : v=pPinner(cyc)
  ResetExcuses(cyc,0) : pGrappler(cyc)=0
  If pAnimTim(cyc)>5
   If pPinner(cyc)>0
    If pCount(cyc)=>1 Then CauseChaos(150)
    If pCount(cyc)=2 
     If pHealth(cyc)>0 And pInjured(cyc)=0 Then pDT(cyc)=pDT(cyc)-Rnd(0,1)
     randy=Rnd(0,100-(pHealth(cyc)/2))
     If randy=0 Then pDT(cyc)=0
    EndIf
   EndIf
   randy=Rnd(0,300)
   If randy=0 And pHealth(cyc)>0 And matchState=3 And pDT(cyc)>200 And pEliminated(cyc)=0 Then pDT(cyc)=0 : Pop(cyc,Rnd(2,7),0) : entScore=entScore+3
   doit=0
   If pControl(cyc)=0 And pPinning(cyc)=0 Then doit=1
   If pControl(cyc)>0 And ActionPressed(cyc) Then doit=1
   If pDT(cyc)=<0 And doit=1 Then pAnim(cyc)=50 : pAnimTim(cyc)=0
  EndIf
  If pPinner(cyc)=0 Then downer=100 Else downer=1
  If pControl(cyc)=0 And pPinner(cyc)>0 Then cUp(cyc)=1
  If pAnimTim(cyc)>10 And pDT(cyc)=<downer And pGrappler(cyc)=0
   If DirPressed(cyc)=1 Then pAnim(cyc)=42 : pAnimTim(cyc)=0
  EndIf
  ;pin issues
  If pPinner(cyc)>0 And (pPinStyle(v)=2 Or pPinStyle(v)=4)
   pState(cyc)=-1
   If pAnimTim(cyc)=10 And pAnimTim(v)<15 Then Animate p(cyc),1,Rnd(0.3,0.6),Seq(161),22
   If pAnimTim(cyc)=1 And pAnimTim(v)=>15 Then Animate p(cyc),1,Rnd(0.3,0.6),Seq(161),10
  EndIf
 EndIf
 ;LYING ON FRONT
 If pAnim(cyc)=41
  pReady(cyc)=0 : pState(cyc)=11 : pPerch(cyc)=0 : pFriction(cyc)=0
  ResetExcuses(cyc,0) : pGrappler(cyc)=0
  If pAnimTim(cyc)>5
   randy=Rnd(0,300)
   If randy=0 And pHealth(cyc)>0 And matchState=3 And pDT(cyc)>200 And pEliminated(cyc)=0 Then pDT(cyc)=0 : Pop(cyc,Rnd(2,7),0) : entScore=entScore+3
   doit=0
   If pControl(cyc)=0 And pPinning(cyc)=0 Then doit=1
   If pControl(cyc)>0 And ActionPressed(cyc) Then doit=1
   If pDT(cyc)=<0 And cPick(cyc)=0 And doit=1 Then pAnim(cyc)=51 : pAnimTim(cyc)=0
  EndIf
  ;crawl
  doit=1
  If pControl(cyc)=0 And pPinning(cyc)>0 Then doit=0
  If pAnimTim(cyc)>10 And pDT(cyc)=<100 And doit=1 ;And BeingChecked(cyc)=0
   If cLeft(cyc)=1 Then pX#(cyc)=pX#(cyc)-0.2 : pTA#(cyc)=270
   If cRight(cyc)=1 Then pX#(cyc)=pX#(cyc)+0.2 : pTA#(cyc)=90 
   If cUp(cyc)=1 Then pZ#(cyc)=pZ#(cyc)+0.2 : pTA#(cyc)=180
   If cDown(cyc)=1 Then pZ#(cyc)=pZ#(cyc)-0.2 : pTA#(cyc)=0
   If cLeft(cyc)=1 And cUp(cyc)=1 Then pTA#(cyc)=225
   If cRight(cyc)=1 And cUp(cyc)=1 Then pTA#(cyc)=135 
   If cLeft(cyc)=1 And cDown(cyc)=1 Then pTA#(cyc)=315
   If cRight(cyc)=1 And cDown(cyc)=1 Then pTA#(cyc)=45
   If DirPressed(cyc)=1
    pStepTim(cyc)=pStepTim(cyc)+1 : pState(cyc)=12    
    If pYA#(cyc)<>pTA#(cyc) Then pYA#(cyc)=pYA#(cyc)+BestRoute#(pYA#(cyc),pTA#(cyc),2)
    pYA#(cyc)=CleanAngle#(pYA#(cyc))
    If pYA#(cyc)>360 Then pYA#(cyc)=0
    If pYA#(cyc)<0 Then pYA#(cyc)=360
    If pYA#(cyc)>pTA#(cyc)-4 And pYA#(cyc)<pTA#(cyc)+4 Then pYA#(cyc)=pTA#(cyc)
   EndIf
   ;grab weapon!
   If cPick(cyc)=1 And pHolding(cyc)=0 Then pAnim(cyc)=78 : pAnimTim(cyc)=0
  EndIf
 EndIf
 ;ROLL ONTO FRONT
 If pAnim(cyc)=42
  pReady(cyc)=0 : pState(cyc)=-1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.5,Seq(31),5
  If pAnimTim(cyc)=5 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=15 Then ProduceSound(sFall,8000,0.3)
  If pAnimTim(cyc)=>26 Then pAnim(cyc)=41 : pAnimTim(cyc)=0
 EndIf
 ;ROLL ONTO BACK
 If pAnim(cyc)=43
  pReady(cyc)=0 : pState(cyc)=-1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,-2,Seq(31),5
  If pAnimTim(cyc)=10 Then ProduceSound(sFall,8000,0.3)
  If pAnimTim(cyc)=>20 Then pAnim(cyc)=40 : pAnimTim(cyc)=0
 EndIf
 ;GET UP OFF BACK
 If pAnim(cyc)=50
  pReady(cyc)=0 : pState(cyc)=-1
  If pAnimTim(cyc)=0 
   maxer#=Float(pAgl(cyc))/120 : pSpeeder#(cyc)=Rnd(0.85,0.85+maxer#)
   If pSpecial(cyc)>0 Then pSpeeder#(cyc)=0.85+maxer#
   Animate p(cyc),3,pSpeeder#(cyc),Seq(11),5
  EndIf
  If pAnimTim(cyc)=Int(20/pSpeeder#(cyc)) Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=Int(48/pSpeeder#(cyc)) Then PlaySound sStep1
  ;If pControl(cyc)=0 And Isolated(cyc,16)=0 Then cAttack(cyc)=1
  randy=Rnd(0,2)
  If randy>0 And pAnimTim(cyc)=Int(50/pSpeeder#(cyc)) And cAttack(cyc)=1
   pAnim(cyc)=52 : pAnimTim(cyc)=0
  EndIf
  If pAnimTim(cyc)=>Int(67/pSpeeder#(cyc))
   Revert(cyc) : pHP(cyc)=Rnd(1,20)
   randy=Rnd(0,2)
   If randy=0 Then pDazeTim(v)=Rnd(50,250)
  EndIf
 EndIf
 ;GET UP OFF FRONT
 If pAnim(cyc)=51
  pReady(cyc)=0 : pState(cyc)=-1
  If pAnimTim(cyc)=0 
   pYA#(cyc)=pYA#(cyc)+180
   maxer#=Float(pAgl(cyc))/120 : pSpeeder#(cyc)=Rnd(0.85,0.85+maxer#)
   If pSpecial(cyc)>0 Then pSpeeder#(cyc)=0.85+maxer#
   Animate p(cyc),3,pSpeeder#(cyc),Seq(15),0
  EndIf
  If pAnimTim(cyc)=Int(15/pSpeeder#(cyc)) Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=Int(50/pSpeeder#(cyc)) Then PlaySound sStep1
  ;If pControl(cyc)=0 And Isolated(cyc,16)=0 Then cAttack(cyc)=1
  randy=Rnd(0,2)
  If randy>0 And pAnimTim(cyc)=Int(40/pSpeeder#(cyc)) And cAttack(cyc)=1
   pAnim(cyc)=52 : pAnimTim(cyc)=0
  EndIf
  If pAnimTim(cyc)=>Int(61/pSpeeder#(cyc))
   Revert(cyc) : pHP(cyc)=Rnd(1,20)
   randy=Rnd(0,2)
   If randy=0 Then pDazeTim(v)=Rnd(50,250)
  EndIf
 EndIf
 ;RISING PUNCH
 If pAnim(cyc)=52
  pReady(cyc)=0 : pState(cyc)=-1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.5,Seq(167),5 : pSting(cyc)=1
  If pAnimTim(cyc)=5 Then ProduceSound(sSwing,22000,0.4)
  If pAnimTim(cyc)=>11 And pAnimTim(cyc)=<14 And pSting(cyc)=1
   For v=1 To no_plays
    If AttackViable(v)=1
	 If InRange(cyc,v,2,4)=1 And pSting(cyc)=1
	  ProduceSound(sHit(3),11000,1) : PlaySound sPain(Rnd(1,3))
	  ImpactChecks(v) : pSting(cyc)=0 : pReady(v)=0
	  pAnim(v)=21 : pAnimTim(v)=0 : pFallA#(v)=pYA#(cyc)
	  If pControl(v)=0 Or optAutoFoc=1 Then pFoc(v)=cyc
	  pHealth(v)=pHealth(v)-1 : pHP(v)=pHP(v)-Rnd(1,pStr(cyc)/18)
	  pHeat(cyc)=pHeat(cyc)+Rnd(1,3) : pHeat(v)=pHeat(v)-Rnd(0,1)
	  entScore=entScore+6
	  pTouched(v)=cyc : pDT(v)=200-pHealth(v) : Pop(cyc,Rnd(2,10),0)
	  WeaponImpact(cyc,v) : Spurt(pX#(v),pY#(v)+15,pZ#(v),0)
	 EndIf
	EndIf
   Next
  EndIf
  If pAnimTim(cyc)=>31 Then Revert(cyc) : pHP(cyc)=Rnd(-2,10)
 EndIf

 ;//////////////////// CLIMBING ///////////////////////////////
 ;CLIMB OUT OF RING
 If pAnim(cyc)=60
  pReady(cyc)=0 : ResetExcuses(cyc,1) : pProjection(cyc)=2
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.3,Seq(100),5
  If pAnimTim(cyc)=23 Or pAnimTim(cyc)=31 Or pAnimTim(cyc)=76 Then PlaySound sStep1
  If pAnimTim(cyc)=42 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=18 
   If pYA#(cyc)=0 Then TouchRope(cyc,1,1) : TouchRope(cyc,5,1) : TouchRope(cyc,9,1) ;top
   If pYA#(cyc)=270 Then TouchRope(cyc,2,1) : TouchRope(cyc,6,1) : TouchRope(cyc,10,1) ;right
   If pYA#(cyc)=180 Then TouchRope(cyc,3,1) : TouchRope(cyc,7,1) : TouchRope(cyc,11,1) ;bottom
   If pYA#(cyc)=90 Then TouchRope(cyc,4,1) : TouchRope(cyc,8,1) : TouchRope(cyc,12,1) ;left
  EndIf
  If pAnimTim(cyc)=40 And arenaCage>0 Then ProduceSound(sTrash,22000,1) : cagetim=0
  If pAnimTim(cyc)=70
   PlaySound sImpact3 : Smash(cyc,pProjX#(cyc),pProjZ#(cyc))
   randy=Rnd(0,pAgl(cyc)/10)
   If randy=0 Then pHP(cyc)=pHP(cyc)-1
  EndIf
  If pAnimTim(cyc)=>82
   EndProjection(cyc) : pY#(cyc)=wGround# : Revert(cyc) : ForceOutRing(cyc,1)
   Animate p(cyc),3,1,Seq(1),0 
  EndIf
  If pCarrying(cyc)>0 ;drag item
   v=pCarrying(cyc)
   PositionEntity i(v),CurrX#(cyc),CurrY#(cyc),CurrZ#(cyc)
   RotateEntity i(v),0,pYA#(cyc),0
   MoveEntity i(v),0,0,(iDimZ#(iType(v))+5)
   iX#(v)=EntityX(i(v)) : iZ#(v)=EntityZ(i(v)) : iY#(v)=CurrY#(cyc) : iA#(v)=EntityYaw(i(v))
   iY#(v)=iY#(v)+iCarryY#(iType(v),iState(v)) : iA#(v)=iA#(v)+iCarryA#(iType(v),iState(v))
   If pAnimTim(cyc)=>27 
    DropItem(cyc) : iGround#(v)=wGround#
    iA#(v)=pYA#(cyc) : iAnim(v)=11 : iAnimTim(v)=0
   EndIf
  EndIf
 EndIf
 ;CLIMB INTO RING
 If pAnim(cyc)=61
  pReady(cyc)=0 : ResetExcuses(cyc,1) : pProjection(cyc)=2 : pY#(cyc)=wGround#+0.5
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1,Seq(101),5
  If pAnimTim(cyc)=25 Or pAnimTim(cyc)=40 Or pAnimTim(cyc)=67 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=72 Then PlaySound sStep1
  If pAnimTim(cyc)=35 
   If pYA#(cyc)=180 Then TouchRope(cyc,9,1) ;top
   If pYA#(cyc)=90 Then TouchRope(cyc,10,1) ;right
   If pYA#(cyc)=0 Then TouchRope(cyc,11,1) ;bottom
   If pYA#(cyc)=270 Then TouchRope(cyc,12,1) ;left
  EndIf
  If pAnimTim(cyc)=22 And arenaCage>0 Then ProduceSound(sTrash,22000,1) : cagetim=0
  If pAnimTim(cyc)=>89
   EndProjection(cyc) : ConfineToRing(cyc) : Revert(cyc)
   Animate p(cyc),3,1,Seq(1),0 
  EndIf
  If pCarrying(cyc)>0 ;drag item
   v=pCarrying(cyc)
   PositionEntity i(v),CurrX#(cyc),wStage#,CurrZ#(cyc)
   RotateEntity i(v),0,pYA#(cyc),0
   MoveEntity i(v),0,0,(iDimZ#(iType(v))+5)
   iX#(v)=EntityX(i(v)) : iZ#(v)=EntityZ(i(v)) : iA#(v)=EntityYaw(i(v))
   iA#(v)=iA#(v)+iCarryA#(iType(v),iState(v))
   If iY#(v)<wStage# Then iY#(v)=iY#(v)+3
   If pAnimTim(cyc)>74 Then DropItem(cyc) : iY#(v)=wStage# : iGround#(v)=wStage#
  EndIf
 EndIf
 ;CLIMB ONTO ITEM
 If pAnim(cyc)=62
  pReady(cyc)=0 : pExcusedWorld(cyc)=1 : pExcusedItems(cyc)=1 : pExcusedPlays(cyc)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.2,Seq(4),5
  If pAnimTim(cyc)>10 
   If pY#(cyc)<pGround#(cyc)+pPerchY#(cyc) Then pY#(cyc)=pY#(cyc)+(pPerchY#(cyc)/15)
  EndIf
  If pAnimTim(cyc)<5
   MoveEntity p(cyc),0,0,-0.3
   pX#(cyc)=EntityX(p(cyc)) : pZ#(cyc)=EntityZ(p(cyc))
  EndIf
  If pAnimTim(cyc)>15
   If pX#(cyc)<pPerchX#(cyc) Then pX#(cyc)=pX#(cyc)+0.45
   If pX#(cyc)>pPerchX#(cyc) Then pX#(cyc)=pX#(cyc)-0.45
   If pZ#(cyc)<pPerchZ#(cyc) Then pZ#(cyc)=pZ#(cyc)+0.45
   If pZ#(cyc)>pPerchZ#(cyc) Then pZ#(cyc)=pZ#(cyc)-0.45
  EndIf
  If pAnimTim(cyc)=>50
   If pPerch(cyc)=999 Then pX#(cyc)=pPerchX#(cyc) : pZ#(cyc)=pPerchZ#(cyc)
   pAnim(cyc)=63 : pAnimTim(cyc)=0 : pOldState(cyc)=-1
  EndIf
  If pAnimTim(cyc)=25 Then ProduceSound(sImpact1,22000,0)
  If pAnimTim(cyc)=30 Then ProduceSound(sShuffle,22050,0)
  If pPerch(cyc)<100 And pAnimTim(cyc)>5 ;immediate fall down
   If iState(pPerch(cyc))=1 Or iCarrier(pPerch(cyc))>0 Then pAnim(cyc)=Rnd(32,33) : pAnimTim(cyc)=-1
  EndIf
 EndIf
 ;STANDING ON ITEM
 If pAnim(cyc)=63
  pReady(cyc)=0 : pExcusedItems(cyc)=1 : pExcusedPlays(cyc)=1 ;: pExcusedWorld(cyc)=1
  v=pPerch(cyc) : pOldPerch(cyc)=pPerch(cyc)
  If v>100 Then v=0
  If pInjured(cyc)>0 Then pState(cyc)=4 Else pState(cyc)=0
  If pPerch(cyc)=888 Then pState(cyc)=60
  ;If iCarrier(v)>0 Then pX#(cyc)=iX#(v) : pZ#(cyc)=iZ#(v)
  pY#(cyc)=pGround#(cyc)+pPerchY#(cyc)
  ;facing
  If pPerch(cyc)=888 Then turner#=5 Else turner#=10
  If pAnimTim(cyc)>3
   If pFoc(cyc)>0
    PositionEntity dummy,CurrX#(pFoc(cyc)),CurrY#(pFoc(cyc)),CurrZ#(pFoc(cyc))
	PointEntity p(cyc),dummy : pTA#(cyc)=CleanAngle#(EntityYaw(p(cyc)))
   EndIf
   If DirPressed(cyc)=1 
    If pPerch(cyc)=888 Then pState(cyc)=8 Else pState(cyc)=1
    If cRun(cyc)=1 Then pFriction(cyc)=pFriction(cyc)+4 Else pFriction(cyc)=pFriction(cyc)+2
    If cLeft(cyc)=1 Then pTA#(cyc)=90
    If cRight(cyc)=1 Then pTA#(cyc)=270 
    If cUp(cyc)=1 Then pTA#(cyc)=0
    If cDown(cyc)=1 Then pTA#(cyc)=180
    If cLeft(cyc)=1 And cUp(cyc)=1 Then pTA#(cyc)=45
    If cRight(cyc)=1 And cUp(cyc)=1 Then pTA#(cyc)=315 
    If cLeft(cyc)=1 And cDown(cyc)=1 Then pTA#(cyc)=135
    If cRight(cyc)=1 And cDown(cyc)=1 Then pTA#(cyc)=225
   EndIf
   If pYA#(cyc)<>pTA#(cyc)
    pYA#(cyc)=pYA#(cyc)+BestRoute#(pYA#(cyc),pTA#(cyc),turner#)
    If DirPressed(cyc)=0 And (pYA#(cyc)<(pTA#(cyc)-(turner#+2)) Or pYA#(cyc)>(pTA#(cyc)+(turner#+2)))
     If pPerch(cyc)=888 Then pState(cyc)=8 Else pState(cyc)=3
    EndIf
   EndIf
   pYA#(cyc)=CleanAngle#(pYA#(cyc))
   ;If pYA#(cyc)>360 Then pYA#(cyc)=0
   ;If pYA#(cyc)<0 Then pYA#(cyc)=360
   If pYA#(cyc)>(pTA#(cyc)-(turner#+2)) And pYA#(cyc)<(pTA#(cyc)+(turner#+2)) Then pYA#(cyc)=pTA#(cyc)
  EndIf
  ;CPU orientation
  If pControl(cyc)=0 And PassageClear(cyc,pYA#(cyc),12)=0
   its=0
   Repeat
    pYA#(cyc)=pYA#(cyc)+5
    If pYA#(cyc)>360 Then pYA#(cyc)=0
    its=its+1
    If its>1000 Then Exit
   Until PassageClear(cyc,pYA#(cyc),12)=1
   pTA#(cyc)=pYA#(cyc)
  EndIf
  ;knocked off
  ;randy=Rnd(0,2000) ;stop camping
  ;If randy=0 Then pHP(cyc)=0
  randy=Rnd(0,pAgl(cyc)/5)
  If iState(v)=1 Or pHP(cyc)=0 Or iCarrier(v)>0 Or pAnim(cyc)<>63 Or (randy=0 And pAnimTim(cyc)=1)
   If (pPerch(cyc)=666 Or pPerch(cyc)=888) And arenaCage>0 And InConfines(pX#(cyc),pZ#(cyc),0) Then pYA#(cyc)=pYA#(cyc)+180
   pAnim(cyc)=Rnd(32,33) : pAnimTim(cyc)=-1 : pPerch(cyc)=0 : pY#(cyc)=pY#(cyc)-4 : pGround#(cyc)=wStage#
  EndIf
  ;hot item!
  randy=Rnd(0,100)
  If randy=0 And pAnimTim(cyc)>5 And iBurning(v)=1
   PlaySound sBurn : PlaySound sPain(Rnd(1,3))
   pHealth(cyc)=pHealth(cyc)-1 : pHP(cyc)=0
   Spurt(pX#(cyc),pY#(cyc)+2,pZ#(cyc),2)
   Spurt(pX#(cyc),pY#(cyc)+2,pZ#(cyc),1)
   Spurt(pX#(cyc),pY#(cyc)+2,pZ#(cyc),0)
   For limber=17 To 18
    pScarred(cyc,limber)=pScarred(cyc,limber)+1
    If pScarred(cyc,limber)>4 Then pScarred(cyc,limber)=4
    EntityTexture pLimb(cyc,limber),tScar(pScarred(cyc,limber)),0,2
   Next
  EndIf
  ;CPU check for enemies
  If pControl(cyc)=0
   PlaceDummy(cyc,pYA#(cyc))
   If pPerch(cyc)=>700 And pPerch(cyc)=<777 Then MoveEntity dummy,0,0,-25 Else MoveEntity dummy,0,0,25
   checkX#=EntityX(dummy) : checkZ#=EntityZ(dummy)
   randy=Rnd(0,50) : v=pFoc(cyc)
   If pX#(v)>checkX#-15 And pX#(v)<checkX#+15 And pZ#(v)>checkZ#-15 And pZ#(v)<checkZ#+15 Then randy=Rnd(0,2)
   If randy=0 Then cAttack(cyc)=1
  EndIf
  ;jump off
  If pPerch(cyc)=888 Then actTim=1 Else actTim=10
  If pAnimTim(cyc)>actTim
   If DirPressed(cyc)=1 Then checker#=pTA#(cyc) Else checker#=pYA#(cyc)
   If cAttack(cyc)=1 And PassageClear(cyc,checker#,pPerchY#(cyc)+10) Then LaunchAttack(cyc)
   If DirPressed(cyc)=1 And pFriction(cyc)>25 And PassageClear(cyc,checker#,12) Then pAnim(cyc)=64 : pAnimTim(cyc)=0 : pFriction(cyc)=0 : pYA#(cyc)=pTA#(cyc)
   If cTaunt(cyc)=1 Then pOldAnim(cyc)=pAnim(cyc) : pAnim(cyc)=82 : pAnimTim(cyc)=0 ;taunt
   If cGrab(cyc)=1 And cAttack(cyc)=0 And pHolding(cyc)>0 Then pOldAnim(cyc)=pAnim(cyc) : pAnim(cyc)=75 : pAnimTim(cyc)=0 ;throw weapon
  EndIf
 EndIf
 ;CLIMB OFF ITEM
 If pAnim(cyc)=64
  pReady(cyc)=0 : pExcusedWorld(cyc)=0 : pExcusedItems(cyc)=1 : pExcusedPlays(cyc)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.5,Seq(5),5
  If pPerch(cyc)=999 Then drifter#=0.5 Else drifter#=0.8
  If pPerch(cyc)=>700 And pPerch(cyc)=<703 Then drifter#=1
  If pAnimTim(cyc)>2 And pAnimTim(cyc)=<30 Then MoveEntity p(cyc),0,0,drifter#
  If InConfines(pX#(cyc),pZ#(cyc),0)=0 Then pGround#(cyc)=wGround#
  faller#=(pPerchY#(cyc)/17)
  If faller#<0.5 Then faller#=0.5
  If pAnimTim(cyc)>10 And pY#(cyc)>pGround#(cyc) Then pY#(cyc)=pY#(cyc)-faller#
  pX#(cyc)=EntityX(p(cyc)) : pZ#(cyc)=EntityZ(p(cyc))
  If pY#(cyc)=<pGround#(cyc) And pAnimTim(cyc)<90
   pY#(cyc)=pGround#(cyc) : ProduceSound(sImpact2,22000,0.65)
   Smash(cyc,pX#(cyc),pZ#(cyc)) : pAnimTim(cyc)=90
   randy=Rnd(0,pAgl(cyc)/10)
   If randy=0 Then pHP(cyc)=pHP(cyc)-1
  EndIf
  If pAnimTim(cyc)>100
   Revert(cyc) : pPerch(cyc)=0
   If pOldPerch(cyc)=888 Then pAtt(cyc)=1
  EndIf
 EndIf
 ;CLIMB ONTO TURNBUCKLE
 If pAnim(cyc)=65
  pReady(cyc)=0 : pProjection(cyc)=3
  pExcusedWorld(cyc)=1 : pExcusedItems(cyc)=1 : pExcusedPlays(cyc)=1
  maxer#=Float(charAgl(pChar(cyc)))/150
  If pInjured(cyc)>0 And maxer#>0.15 And pSpecial(cyc)=0 Then maxer#=0.15
  pSpeeder#(cyc)=1.0+maxer#
  If pAnimTim(cyc)=0 
   Animate p(cyc),3,pSpeeder#(cyc),Seq(102),5
  EndIf
  If pAnimTim(cyc)=Int(25/pSpeeder#(cyc)) Or pAnimTim(cyc)=Int(40/pSpeeder#(cyc)) Or pAnimTim(cyc)=Int(60/pSpeeder#(cyc)) Or pAnimTim(cyc)=Int(100/pSpeeder#(cyc))
   ProduceSound(sShuffle,22050,0)
  EndIf
  If pAnimTim(cyc)=Int(30/pSpeeder#(cyc)) Or pAnimTim(cyc)=Int(50/pSpeeder#(cyc)) Or pAnimTim(cyc)=Int(70/pSpeeder#(cyc)) Or pAnimTim(cyc)=Int(85/pSpeeder#(cyc))
   ProduceSound(sStep1,8000,1)
  EndIf
  If pAnimTim(cyc)=Int(25/pSpeeder#(cyc)) 
   If pYA#(cyc)=45 Then TouchRope(cyc,1,1) : TouchRope(cyc,5,1) : TouchRope(cyc,9,1) ;top
   If pYA#(cyc)=315 Then TouchRope(cyc,2,1) : TouchRope(cyc,6,1) : TouchRope(cyc,10,1) ;right
   If pYA#(cyc)=225 Then TouchRope(cyc,3,1) : TouchRope(cyc,7,1) : TouchRope(cyc,11,1) ;bottom
   If pYA#(cyc)=135 Then TouchRope(cyc,4,1) : TouchRope(cyc,8,1) : TouchRope(cyc,12,1) ;left
  EndIf
  If pAnimTim(cyc)=>Int(126/pSpeeder#(cyc))
   EndProjection(cyc)
   Animate p(cyc),3,0.6,Seq(103),0
   pPerchX#(cyc)=pX#(cyc) : pPerchZ#(cyc)=pZ#(cyc)
   pTA#(cyc)=pYA#(cyc) : pY#(cyc)=pGround#(cyc)+pPerchY#(cyc)
   pAnim(cyc)=63 : pAnimTim(cyc)=0 : pOldState(cyc)=-1
  EndIf
 EndIf
 ;WALL CLIMBING
 If pAnim(cyc)=66
  pReady(cyc)=0 : pState(cyc)=61 : pExcusedWorld(cyc)=1 : pOldPerch(cyc)=pPerch(cyc)
  If pPerch(cyc)=777 Then pPerchY#(cyc)=pY#(cyc) Else pPerchY#(cyc)=pY#(cyc)-wStage#
  If pAnimTim(cyc)=2 Then PlaySound sImpact1
  If pAnimTim(cyc)<5 Then pY#(cyc)=pY#(cyc)+0.5
  If pAnimTim(cyc)<5 And pPerch(cyc)<777
   MoveEntity p(cyc),0,0,0.15
   pX#(cyc)=EntityX(p(cyc)) : pZ#(cyc)=EntityZ(p(cyc))
  EndIf
  If pAnimTim(cyc)>5
   WallClimbing(cyc)
   ;launch
   randy=Rnd(0,40)
   If pControl(cyc)=0 And randy=0 Then cAttack(cyc)=1
   If cAttack(cyc)=1 And (pX#(cyc)<wBlockX1#(11) Or pX#(cyc)>wBlockX2#(11)) And (pX#(cyc)<wBlockX1#(12) Or pX#(cyc)>wBlockX2#(12))
    checkA#=CleanAngle#(pYA#(cyc)+180) : aimA#=checkA#
    If pFoc(cyc)>0
     PointEntity p(cyc),p(pFoc(cyc)) 
     aimA#=CleanAngle#(EntityYaw(p(cyc)))
    EndIf
    If aimA#>checkA#-90 And aimA#<checkA#+90 Then pYA#(cyc)=aimA# Else pYA#(cyc)=checkA#
    LaunchAttack(cyc)
   EndIf
   If cPick(cyc)=1 Then DropWeapon(cyc,0)
   ;climb off 
   If InConfines(pX#(cyc),pZ#(cyc),0)=1 Then pGround#(cyc)=wStage# : y#=12 Else pGround#(cyc)=wGround# : y#=5
   If pTemp(cyc)=1 And pY#(cyc)<pGround#(cyc)+y#
    PlaySound sStep1 : Revert(cyc)
    If pPerch(cyc)=777
     pAnim(cyc)=1 : pY#(cyc)=pGround#(cyc) : pPerch(cyc)=0 
    Else 
     pAnim(cyc)=64 : pAnimTim(cyc)=-1 : pYA#(cyc)=pYA#(cyc)+180 : pReady(cyc)=0 : cagetim=0
    EndIf
   EndIf
   ;fall off!
   randy=Rnd(0,200)
   If randy=0 Or pHP(cyc)=0 Then pAnim(cyc)=Rnd(32,33) : pAnimTim(cyc)=-1 : pPerch(cyc)=0
  EndIf 
 EndIf
 ;CLIMB OUT ONTO APRON
 If pAnim(cyc)=67
  pReady(cyc)=0 : ResetExcuses(cyc,1) : pProjection(cyc)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.5,Seq(164),5
  If pAnimTim(cyc)=15 Or pAnimTim(cyc)=32 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=40 Then PlaySound sStep1
  If pAnimTim(cyc)=16 
   If pYA#(cyc)=0 Then TouchRope(cyc,1,1) : TouchRope(cyc,5,1) : TouchRope(cyc,9,1) ;top
   If pYA#(cyc)=270 Then TouchRope(cyc,2,1) : TouchRope(cyc,6,1) : TouchRope(cyc,10,1) ;right
   If pYA#(cyc)=180 Then TouchRope(cyc,3,1) : TouchRope(cyc,7,1) : TouchRope(cyc,11,1) ;bottom
   If pYA#(cyc)=90 Then TouchRope(cyc,4,1) : TouchRope(cyc,8,1) : TouchRope(cyc,12,1) ;left
  EndIf
  If pAnimTim(cyc)=>48
   EndProjection(cyc) : Revert(cyc) : ResetExcuses(cyc,1)
   pAnim(cyc)=84 : pAnimTim(cyc)=0
   Animate p(cyc),3,1,Seq(1),0 
  EndIf
  If pCarrying(cyc)>0 Then DropItem(cyc)
 EndIf
 ;CLIMB IN FROM APRON
 If pAnim(cyc)=68
  pReady(cyc)=0 : ResetExcuses(cyc,1) : pProjection(cyc)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.5,Seq(165),5
  If pAnimTim(cyc)=10 Or pAnimTim(cyc)=30 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=45 Then PlaySound sStep1
  If pAnimTim(cyc)=16
   If pYA#(cyc)=180 Then TouchRope(cyc,1,1) : TouchRope(cyc,5,1) : TouchRope(cyc,9,1) ;top
   If pYA#(cyc)=90 Then TouchRope(cyc,2,1) : TouchRope(cyc,6,1) : TouchRope(cyc,10,1) ;right
   If pYA#(cyc)=0 Then TouchRope(cyc,3,1) : TouchRope(cyc,7,1) : TouchRope(cyc,11,1) ;bottom
   If pYA#(cyc)=270 Then TouchRope(cyc,4,1) : TouchRope(cyc,8,1) : TouchRope(cyc,12,1) ;left
  EndIf
  If pAnimTim(cyc)=>52
   EndProjection(cyc) : Revert(cyc)
   ResetExcuses(cyc,0) : GetNewAtt(cyc)
   Animate p(cyc),3,1,Seq(1),0 
  EndIf
 EndIf
 ;CLIMB OUT CLOSER TO CAGE
 If pAnim(cyc)=69
  pReady(cyc)=0 : ResetExcuses(cyc,1) : pProjection(cyc)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2.5,Seq(165),5
  If pAnimTim(cyc)=10 Or pAnimTim(cyc)=20 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=25 Then PlaySound sStep1
  If pAnimTim(cyc)=6 
   If pYA#(cyc)=0 Then TouchRope(cyc,1,1) : TouchRope(cyc,5,1) : TouchRope(cyc,9,1) ;top
   If pYA#(cyc)=270 Then TouchRope(cyc,2,1) : TouchRope(cyc,6,1) : TouchRope(cyc,10,1) ;right
   If pYA#(cyc)=180 Then TouchRope(cyc,3,1) : TouchRope(cyc,7,1) : TouchRope(cyc,11,1) ;bottom
   If pYA#(cyc)=90 Then TouchRope(cyc,4,1) : TouchRope(cyc,8,1) : TouchRope(cyc,12,1) ;left
  EndIf
  If pAnimTim(cyc)=>34
   EndProjection(cyc) : Revert(cyc) : ResetExcuses(cyc,1)
   pReady(cyc)=0 : pAnim(cyc)=66 : pAnimTim(cyc)=-1 : cagetim=0
   Animate p(cyc),3,1,Seq(1),0 
  EndIf
  If pCarrying(cyc)>0 Then DropItem(cyc)
 EndIf

 ;//////////////////////// ITEM INTERACTION ////////////////////////////
 ;PICK UP ITEM (from floor)
 If pAnim(cyc)=70
  pReady(cyc)=0 : pState(cyc)=-1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2,Seq(27),5
  If pAnimTim(cyc)=17
   sting=1
   For v=1 To no_items
    If ItemInVicinity(cyc,v,30)=1 And sting=1 And iCarrier(v)=0 And iCarryY#(iType(v),iState(v))=>0 And (pLimbIntact(cyc,10)=1 Or pLimbIntact(cyc,11)=1)
     If ItemCollide(cyc,v,pX#(cyc),pZ#(cyc),2)=1
	  ProduceSound(sShuffle,22050,0) : sting=0
	  pCarrying(cyc)=v : iCarrier(v)=cyc
	  pAnim(cyc)=72 : pAnimTim(cyc)=0 : GetNewAtt(cyc)
	 EndIf
	EndIf
   Next
  EndIf
  If pAnimTim(cyc)=>40 Then Revert(cyc)
 EndIf
 ;PICK UP ITEM (standing)
 If pAnim(cyc)=71
  pReady(cyc)=0 : pState(cyc)=-1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2,Seq(27),5
  If pAnimTim(cyc)=6
   sting=1
   For v=1 To no_items
    If ItemInVicinity(cyc,v,30)=1 And sting=1 And iCarrier(v)=0 And iCarryY#(iType(v),iState(v))=>0 And (pLimbIntact(cyc,10)=1 Or pLimbIntact(cyc,11)=1)
     If ItemCollide(cyc,v,pX#(cyc),pZ#(cyc),2)=1 
	  ProduceSound(sShuffle,22050,0) : sting=0
	  pCarrying(cyc)=v : iCarrier(v)=cyc
	  pAnim(cyc)=72 : pAnimTim(cyc)=0 : GetNewAtt(cyc)
	 EndIf
	EndIf
   Next
  EndIf
  If pAnimTim(cyc)=>40 Then Revert(cyc)
 EndIf
 ;CARRY ITEM
 If pAnim(cyc)=72
  pReady(cyc)=0 : pState(cyc)=30 : v=pCarrying(cyc)
  pExcusedWorld(cyc)=0 : pExcusedPlays(cyc)=0
  ;movement
  If iState(v)=0 Then carrytim=3 Else carrytim=6
  If pAnimTim(cyc)>carrytim
   If cLeft(cyc)=1 Then pX#(cyc)=pX#(cyc)-(pSpeed#(cyc)/2) : pTA#(cyc)=270
   If cRight(cyc)=1 Then pX#(cyc)=pX#(cyc)+(pSpeed#(cyc)/2) : pTA#(cyc)=90 
   If cUp(cyc)=1 Then pZ#(cyc)=pZ#(cyc)+(pSpeed#(cyc)/2) : pTA#(cyc)=180
   If cDown(cyc)=1 Then pZ#(cyc)=pZ#(cyc)-(pSpeed#(cyc)/2) : pTA#(cyc)=0
   If cLeft(cyc)=1 And cUp(cyc)=1 Then pTA#(cyc)=225
   If cRight(cyc)=1 And cUp(cyc)=1 Then pTA#(cyc)=135 
   If cLeft(cyc)=1 And cDown(cyc)=1 Then pTA#(cyc)=315
   If cRight(cyc)=1 And cDown(cyc)=1 Then pTA#(cyc)=45
   If DirPressed(cyc)=1
    pStepTim(cyc)=pStepTim(cyc)+2 : pState(cyc)=31
    If cRun(cyc)=0
     If pYA#(cyc)<>pTA#(cyc) Then pYA#(cyc)=pYA#(cyc)+BestRoute#(pYA#(cyc),pTA#(cyc),3)
     If pYA#(cyc)>360 Then pYA#(cyc)=0
     If pYA#(cyc)<0 Then pYA#(cyc)=360
     If pYA#(cyc)>pTA#(cyc)-6 And pYA#(cyc)<pTA#(cyc)+6 Then pYA#(cyc)=pTA#(cyc)
    EndIf
    Climbing(cyc) ;climbing check
   EndIf
  EndIf
  ;position item
  PositionEntity i(v),pX#(cyc),pY#(cyc),pZ#(cyc)
  RotateEntity i(v),0,pYA#(cyc),0
  MoveEntity i(v),0,0,iCarryDepth#(iType(v))
  iX#(v)=EntityX(i(v)) : iZ#(v)=EntityZ(i(v)) : iA#(v)=EntityYaw(i(v))
  If iState(v)=0 And iType(v)<>10 Then iY#(v)=pY#(cyc)+iCarryY#(iType(v),iState(v)) : iA#(v)=iA#(v)+iCarryA#(iType(v),iState(v))
  If iState(v)=0 And iType(v)=10
   If iY#(v)<(pY#(cyc)+iCarryY#(iType(v),iState(v))) Then iY#(v)=iY#(v)+1.5
   iA#(v)=iA#(v)+iCarryA#(iType(v),iState(v))
  EndIf
  If iState(v)=1
   If iY#(v)<(pY#(cyc)+iCarryY#(iType(v),iState(v))) Then iY#(v)=iY#(v)+1.5
   iA#(v)=iA#(v)+iCarryA#(iType(v),iState(v))
  EndIf
  ;drop item
  If pAnimTim(cyc)=>10 And (cGrab(cyc)=1 Or cAttack(cyc)=1 Or cPick(cyc)=1) And cRun(cyc)=0
   DropItem(cyc) : Revert(cyc)
   pAnim(cyc)=1 : pAnimTim(cyc)=-1 : pReady(cyc)=0
  EndIf
  ;fix item
  If pJob(cyc)=1 Then randy=Rnd(0,50) Else randy=Rnd(0,150)
  If randy=0 And pControl(cyc)=0 Then cRun(cyc)=1 : cPick(cyc)=1
  If pAnimTim(cyc)=>10 And cRun(cyc)=1 And cPick(cyc)=1 And iState(v)=1
   pAnim(cyc)=73 : pAnimTim(cyc)=0 : pReady(cyc)=0
  EndIf
  ;burn hands
  randy=Rnd(0,70)
  If randy=0 And pAnimTim(cyc)>5 And iBurning(v)=1
   PlaySound sBurn : PlaySound sPain(Rnd(1,3)) : pHealth(cyc)=pHealth(cyc)-1
   pAnim(cyc)=21 : pAnimTim(cyc)=-1 : DropItem(cyc)
   Spurt(iX#(v),iY#(v)+2,iZ#(v),2)
   Spurt(iX#(v),iY#(v)+2,iZ#(v),1)
   Spurt(iX#(v),iY#(v)+2,iZ#(v),0)
   For limber=10 To 11
    pScarred(cyc,limber)=pScarred(cyc,limber)+1
    If pScarred(cyc,limber)>4 Then pScarred(cyc,limber)=4
    EntityTexture pLimb(cyc,limber),tScar(pScarred(cyc,limber)),0,2
   Next
  EndIf
 EndIf
 ;FIX ITEM
 If pAnim(cyc)=73
  pReady(cyc)=0 : pState(cyc)=-1 : v=pCarrying(cyc)
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2,Seq(27),5 : Animate i(v),3,-0.6,0,0 : iY#(v)=pY#(cyc)
  If pAnimTim(cyc)=8 Then PlaySound iSound(iType(v)) : ShatterItem(v,0) : iState(v)=0 : DropItem(cyc)
  If pAnimTim(cyc)=>40 Then Revert(cyc)
 EndIf
 ;PICK UP WEAPON
 If pAnim(cyc)=74
  pReady(cyc)=0 : pState(cyc)=-1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2.5,Seq(27),5
  If pAnimTim(cyc)=12
   sting=1
   For v=1 To no_weaps
    If WeaponCollide(cyc,v,pX#(cyc),pZ#(cyc),3)=1 And sting=1 And pHolding(cyc)=0 And pLimbIntact(cyc,10)=1 
	 If weapType(v)=>23 And weapType(v)=<26 
	  ProduceSound(sImpact1,22000,0.4) 
	 Else 
	  ProduceSound(weapSound(weapType(v)),22000,0.3)
	 EndIf
	 ProduceSound(sShuffle,22050,0) : sting=0
	 AttainWeapon(cyc,v) : GetNewAtt(cyc)
	EndIf
   Next
  EndIf
  If pAnimTim(cyc)=>35 Then Revert(cyc)
  ;burn hands!
  randy=Rnd(0,25)
  If pAnimTim(cyc)>16 And pHolding(cyc)>0 And weapBurning(pHolding(cyc))=1 And randy=0
   PlaySound sBurn : PlaySound sPain(Rnd(1,3)) : pHealth(cyc)=pHealth(cyc)-1
   pAnim(cyc)=21 : pAnimTim(cyc)=-1 : DropWeapon(cyc,0)
   pScarred(cyc,10)=pScarred(cyc,10)+1
   If pScarred(cyc,10)>4 Then pScarred(cyc,10)=4
   EntityTexture pLimb(cyc,10),tScar(pScarred(cyc,10)),0,2
  EndIf
 EndIf
 ;THROW WEAPON
 If pAnim(cyc)=75
  pReady(cyc)=0 : pState(cyc)=-1
  If pAnimTim(cyc)=0
   Animate p(cyc),3,2.5,Seq(79),5 : weapFlight#(pHolding(cyc))=2
   If pJob(cyc)=1 And matchState=3 And pControl(cyc)=0 Then pYA#(cyc)=pYA#(cyc)+90 ;ref assistance!
  EndIf
  If pAnimTim(cyc)>2 And pAnimTim(cyc)<10 And cGrab(cyc)=1
   weapFlight#(pHolding(cyc))=weapFlight#(pHolding(cyc))+0.2 
  EndIf
  If pAnimTim(cyc)=10 Then ThrowWeapon(cyc,pHolding(cyc)) : PlaySound sSwing
  If pAnimTim(cyc)=>25 
   Revert(cyc) : pAnim(cyc)=pOldAnim(cyc)
   If pOldAnim(cyc)<>0 Then pReady(cyc)=0
  EndIf
 EndIf
 ;DROP WEAPON
 If pAnim(cyc)=76
  pReady(cyc)=0 : pState(cyc)=-1
  If pAnimTim(cyc)=0 Then Animate p(cyc),1,1,Seq(33),10
  If pAnimTim(cyc)=1 Then DropWeapon(cyc,0)
  If pAnimTim(cyc)=>6 Then Revert(cyc)
 EndIf
 ;SET FIRE
 If pAnim(cyc)=77
  pReady(cyc)=0 : pState(cyc)=-1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2,Seq(27),5
  If pAnimTim(cyc)=17 And (pLimbIntact(cyc,10)=1 Or pLimbIntact(cyc,11)=1)
   sting=1
   For v=1 To no_items
    If ItemInVicinity(cyc,v,30)=1 And sting=1 And iCarrier(v)=0 And iBurning(v)=0 And iFlammable(iType(v))=1 And pHolding(cyc)>0 And weapBurning(pHolding(cyc))=1
     If ItemCollide(cyc,v,pX#(cyc),pZ#(cyc),2)=1
	  IgniteItem(v)
	  sting=0
	 EndIf
	EndIf
   Next
   For v=1 To no_weaps
    If WeaponCollide(cyc,v,pX#(cyc),pZ#(cyc),0)=1 And sting=1 And weapCarrier(v)=0 And weapBurning(v)=0 And weapFlammable(weapType(v))=1
	 IgniteWeapon(v)
	 sting=0
	EndIf
   Next
   For v=1 To no_plays
    If InVicinity(cyc,v,9)=1 And sting=1 And pBurning(v)=0 And (pAnim(v)=40 Or pAnim(v)=41) And pHolding(cyc)>0 And weapBurning(pHolding(cyc))=1
     IgnitePlayer(v)
	 sting=0
	EndIf
   Next
   If sting=1 Then PlaySound sDud
  EndIf
  If pAnimTim(cyc)=>40 Then Revert(cyc)
 EndIf
 ;PICK UP WEAPON WHILST ON GROUND!
 If pAnim(cyc)=78
  pReady(cyc)=0 : pState(cyc)=-1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1,Seq(32),5
  If pAnimTim(cyc)=6
   sting=1
   For v=1 To no_weaps
    If WeaponCollide(cyc,v,pX#(cyc),pZ#(cyc),4)=1 And sting=1 And pHolding(cyc)=0 And pLimbIntact(cyc,10)=1 
	 ProduceSound(weapSound(weapType(v)),22000,0.3)
	 ProduceSound(sShuffle,22050,0) : sting=0
	 AttainWeapon(cyc,v)
	EndIf
   Next
  EndIf
  If pAnimTim(cyc)=>20 Then pAnim(cyc)=41 : pAnimTim(cyc)=20
 EndIf

 ;////////////////// TAUNTING & GESTURING ////////////////////////
 ;REF EXAMINATION
 If pAnim(cyc)=80
  pReady(cyc)=0 : pState(cyc)=-1 : pSpeaking(cyc)=1 : v=pRefVictim(cyc)
  ;init
  If pAnimTim(cyc)<1000 And WorthaLook(v)>0 And pAnim(v)<>50 And pAnim(v)<>51 
   PointEntity p(cyc),pLimb(v,1) 
   pYA#(cyc)=CleanAngle#(EntityYaw(p(cyc)))
  EndIf
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.3,Seq(151),5 : pExpression(cyc)=Rnd(0,1)
  If pAnimTim(cyc)=12 Then ProduceSound(sFall,8000,0.5) : DropWeapon(cyc,2)
  ;loop
  If pAnimTim(cyc)=30 Then Animate p(cyc),1,Rnd(0.4,0.8),Seq(152),1 : Pop(cyc,Rnd(2,11),0)
  If pAnimTim(cyc)=>30 And pAnimTim(cyc)<1000
   If pAnimTim(cyc)=>70
    If Eliminatable(v)=1 And pRefVerdict(cyc)=0 Then pRefVerdict(cyc)=v : pDT(v)=pDT(v)+1000
    If pRefVerdict(cyc)>0 Or WorthaLook(v)=0 Or InVicinity(cyc,v,22)=0 Then pAnimTim(cyc)=1000
    If Eliminatable(v)=0 And pStretched(v)=0 Then pAnimTim(cyc)=1000 ;get up after one KO look
    If pStretched(v)=1 And pControl(cyc)=0 And pChar(pGrappler(v))<>charFriend(pChar(cyc)) And pChar(v)<>charEnemy(pChar(cyc))
     If InRopes(v)=1 Or InRopes(pGrappler(v))=1
      pAnimTim(cyc)=1000 : PlaySound sRopeBreak : pRefPissed(cyc)=75
      pFoc(cyc)=pGrappler(v) : pAtt(cyc)=2 : pAttRange(cyc)=1
      pTX#(cyc)=pX#(pFoc(cyc)) : pTZ#(cyc)=pZ#(pFoc(cyc))
      Pop(v,Rnd(4,6),0) : entScore=entScore+5
     EndIf
    EndIf
   EndIf
   If pControl(cyc)>0 And cGrab(cyc)=1 Then pAnimTim(cyc)=1000
  EndIf
  ;leave
  If pAnimTim(cyc)=1000 Then Animate p(cyc),3,-1.3,Seq(151),2
  If pAnimTim(cyc)=1010 Then ProduceSound(sFall,8000,0.5)
  If pAnimTim(cyc)=>1029 Or (pAnimTim(cyc)=>1022 And pRefVerdict(cyc)>0) 
   Revert(cyc) : pSpeaking(cyc)=0 : pAtt(cyc)=4
   pRefVictim(cyc)=0 : pChecked(v)=0 
   If pStretched(v)>0 And InRopes(v)=0 Then pExamined(v)=0 Else pExamined(v)=1
   If pRefVerdict(cyc)>0 Then pAnim(cyc)=81 : pAnimTim(cyc)=0 : pExamined(v)=1 Else Pop(0,Rnd(2,11),0)
   RelocateRef(cyc,v)
  EndIf
 EndIf
 ;DECLARE ELIMINATION/FALL
 If pAnim(cyc)=81
  pReady(cyc)=0 : pState(cyc)=-1 : pSpeaking(cyc)=1
  v=pRefVerdict(cyc)
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2,Seq(67),5 : pExpression(cyc)=Rnd(0,1)
  If pAnimTim(cyc)=15 And matchState=3
   If pReady(v)=1 Then Pop(0,3,1) : Pop(0,9,1)
   If pReady(v)=0 Then Pop(0,3-pHeel(v),1)
   crowdVolT#=crowdVolMax# : ProduceSound(sBell,11000,1)
   If matchType=>1 And matchType=<3 ;increment falls
    pFalls(pTouched(v))=pFalls(pTouched(v))+1
    tmFalls(pTeam(pTouched(v)))=tmFalls(pTeam(pTouched(v)))+1
    Marque(pTouched(v),1,1)
   EndIf
   If matchType=4 Then matchWinner=pTouched(v) : Marque(pTouched(v),2,1) ;become 24/7 leader
   If matchType=5 Then pEliminated(v)=1 : GetNewLegal(v) : Marque(v,3,0) ;eliminated
   If matchTeams=2 Then CauseChaos(200)
   pFoc(cyc)=pTouched(v) : DeclareLoser(v)
   If matchType=1 Or matchType=5 Then entScore=entScore+(pPop(v)/4) Else entScore=entScore+(pPop(v)/10)
  EndIf
  If pAnimTim(cyc)=>125 Then Revert(cyc) : pSpeaking(cyc)=0 : pRefVerdict(cyc)=0
 EndIf
 ;TAUNT/GESTURE
 If pAnim(cyc)=82
  pReady(cyc)=0 : pState(cyc)=-1 : pSpeaking(cyc)=1
  If pSpecial(cyc)>0 Then move=charTauntX(pChar(cyc)) Else move=charTaunt(pChar(cyc))
  If pAnimTim(cyc)=0
   pExpression(cyc)=Rnd(0,1)
   If pPerch(cyc)=888 Then tran=10 Else tran=5
   If pSpecial(cyc)>0 Then sq=69 Else sq=68
   Animate p(cyc),1,tauntSpeed#(move),Seq(sq),tran
  EndIf
  If pAnimTim(cyc)=tauntLength(move)/3
   If matchState=3 And (pJob(cyc)=0 Or pJob(cyc)=2) Then Pop(cyc,Rnd(2,10),0)
   pHeat(cyc)=pHeat(cyc)+Rnd(1,pPop(cyc)/18)
   If pJob(cyc)=0 And pEliminated(cyc)=0 And LegalMan(cyc) Then entScore=entScore+Rnd(1,pCharm(cyc)/18)
   If pCarrying(cyc)>0 Then DropItem(cyc)
  EndIf
  abort=0
  If pControl(cyc)>0 And pAnimTim(cyc)>10 And (DirPressed(cyc)=1 Or ActionPressed(cyc)=1) Then abort=1
  If pControl(cyc)=0 And pAnimTim(cyc)>10 And (Isolated(cyc,15)=0 Or pAtt(cyc)=5) Then abort=1 
  If pAnimTim(cyc)=>tauntLength(move) Or pHP(cyc)<1 Or abort=1
   Revert(cyc) : pAnim(cyc)=pOldAnim(cyc) : pSpeaking(cyc)=0
   If pOldAnim(cyc)<>0 Then pReady(cyc)=0
  EndIf
  ;travelling
  If (move=36 Or move=37 Or move=38) And pOldAnim(cyc)<>63 And pOldAnim(cyc)<>84
   If move=36 Then MoveEntity p(cyc),0,0,-0.6
   If move=37 Then MoveEntity p(cyc),0,0,0.2
   If move=38 Then MoveEntity p(cyc),0.5,0,0
   pX#(cyc)=EntityX(p(cyc)) : pZ#(cyc)=EntityZ(p(cyc))
   pStepTim(cyc)=pStepTim(cyc)+1
  EndIf
 EndIf
 ;SPECIAL IGNITION
 If pAnim(cyc)=83
  pReady(cyc)=0 : pState(cyc)=-1 : pSpeaking(cyc)=1
  If pAnimTim(cyc)=0 
   pExpression(cyc)=Rnd(0,1)
   Animate p(cyc),1,tauntSpeed#(charTauntX(pChar(cyc))),Seq(69),5
  EndIf
  If pAnimTim(cyc)=10
   Pop(cyc,11,1) : pSpecial(cyc)=800 : entScore=entScore+(pPop(cyc)/10)
   If pCarrying(cyc)>0 Then DropItem(cyc)
  EndIf
  abort=0
  If pControl(cyc)>0 And pAnimTim(cyc)>25 And ActionPressed(cyc)=1 Then abort=1
  If pControl(cyc)=0 And pAnimTim(cyc)>25 And (Isolated(cyc,15)=0 Or pAtt(cyc)=5) Then abort=1 
  If abort=1 Or pAnimTim(cyc)=>tauntLength(charTauntX(pChar(cyc))) Or pHP(cyc)<1 Then Revert(cyc) : pSpeaking(cyc)=0
 EndIf
 ;APRON WAITING
 If pAnim(cyc)=84
  pReady(cyc)=0 : ResetExcuses(cyc,1)
  pPerch(cyc)=666 : pOldPerch(cyc)=pPerch(cyc)
  If pInjured(cyc)>0 Then pState(cyc)=4 Else pState(cyc)=0
  ;look at leading opponent
  If pAnimTim(cyc)>5
   If pTeam(cyc)=1 Then pFoc(cyc)=tmLegal(2)
   If pTeam(cyc)=2 Then pFoc(cyc)=tmLegal(1)
   PositionEntity dummy,CurrX#(pFoc(cyc)),CurrY#(pFoc(cyc)),CurrZ#(pFoc(cyc))
   PointEntity p(cyc),dummy : pTA#(cyc)=CleanAngle#(EntityYaw(p(cyc)))
   If pYA#(cyc)<>pTA#(cyc)
    pYA#(cyc)=pYA#(cyc)+BestRoute#(pYA#(cyc),pTA#(cyc),5)
    If pYA#(cyc)<pTA#(cyc)-8 Or pYA#(cyc)>pTA#(cyc)+8 Then pState(cyc)=3
   EndIf
   pYA#(cyc)=CleanAngle#(pYA#(cyc))
   If pYA#(cyc)>(pTA#(cyc)-8) And pYA#(cyc)<(pTA#(cyc)+8) Then pYA#(cyc)=pTA#(cyc)
  EndIf
  ;CPU anger
  For v=1 To no_plays
   randy=Rnd(0,8)
   If randy=0 And pControl(cyc)=0 And pJob(cyc)=0 And pJob(v)<>1 And pTeam(cyc)<>pTeam(v) And InVicinity(cyc,v,18) And AttackViable(v)
    cAttack(cyc)=1
   EndIf 
  Next
  ;action translation
  If pAnimTim(cyc)=>10
   If cTaunt(cyc)=1 Then pOldAnim(cyc)=84 : pAnim(cyc)=82 : pAnimTim(cyc)=-1 ;taunt
   If cAttack(cyc)=1 Then pOldAnim(cyc)=84 : pAnim(cyc)=10 : pAnimTim(cyc)=-1 ;punch
   ;entering ring
   abort=0
   If pControl(cyc)>0 And DirPressed(cyc) Then abort=1 ;human enter
   randy=Rnd(0,30)
   If randy=0 And pControl(cyc)=0 And DirPressed(cyc) And pChaosTim(cyc)>50 Then abort=1 ;CPU enter
   If pControl(cyc)=0 And matchOTT=1 And matchTeams<>2 Then abort=1 ;protect CPU from OTT
   If pJob(cyc)=0 And pEliminated(cyc)=0 And pChaosTim(cyc)=0 And matchTeams=2 And matchOTT=0 Then abort=0 ;only if chaos
   If matchTeams=2 And tmLegal(pTeam(cyc))=cyc Then abort=1 ;automatic if legal man
   For v=1 To no_wrestlers
    If InVicinity(cyc,v,5) And cyc>v Then abort=1 ;don't occupy same slot
   Next
   If abort=1
    pAnim(cyc)=68 : pAnimTim(cyc)=-1 : pPerch(cyc)=0 
    If pZ#(cyc)>wBlockZ1#(4) Then pYA#(cyc)=180
    If pZ#(cyc)<wBlockZ2#(5) Then pYA#(cyc)=0
    If pX#(cyc)<wBlockX2#(2) Then pYA#(cyc)=270
    If pX#(cyc)>wBlockX1#(3) Then pYA#(cyc)=90
   EndIf
  EndIf
 EndIf
 ;MAKE A TAG
 If pAnim(cyc)=85
  pReady(cyc)=0 : pState(cyc)=-1 : v=pGrappling(cyc)
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,3,Seq(66),5
  If pAnimTim(cyc)=5 Then ProduceSound(sSwing,22000,0.5)
  If pAnimTim(cyc)=13
   PlaySound sHit(1) : pChaosTim(cyc)=175
   tmLegal(pTeam(cyc))=v : SwapControls(cyc,v,0)
   If pHealth(cyc)<pHealth(v)
    entScore=entScore+10 : Pop(cyc,7,0) 
   Else 
    entScore=entScore+5
   EndIf
  EndIf
  If pAnimTim(cyc)=>26 Then Revert(cyc) : GetNewAtt(cyc)
 EndIf
 ;RECEIVE A TAG
 If pAnim(cyc)=86
  pReady(cyc)=0 : pState(cyc)=-1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,3,Seq(66),5
  If pAnimTim(cyc)=13 Then tmLegal(pTeam(cyc))=cyc : Pop(cyc,Rnd(2,9),0) : pChaosTim(cyc)=175
  If pAnimTim(cyc)=>26 Then pAnim(cyc)=84 : pAnimTim(cyc)=-1 : pAtt(cyc)=3
 EndIf

 ;///////////////////////// PINNING /////////////////////////////////
 ;PIN
 If pAnim(cyc)=90
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pPinning(cyc) : pFoc(v)=cyc
  ;apply
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1,Seq(149),1 : pRefTim(cyc)=30 : DropWeapon(cyc,2)
  If pAnim(v)=23 Or pAnim(v)=41 Then pAnim(v)=43 : pAnimTim(v)=0 ;turn onto back
  If pAnimTim(cyc)=10 
   ProduceSound(sFall,8000,0.5) : pExpression(cyc)=Rnd(0,1) : pExpression(v)=Rnd(0,1)
   entScore=entScore+3
  EndIf
  If pAnimTim(cyc)<25
   If pPinStyle(cyc)=0 Then ApplyPin(cyc,v,0,-13,-3) ;over head
   If pPinStyle(cyc)=1 Then ApplyPin(cyc,v,-5,-3,-3) ;from left (flat)
   If pPinStyle(cyc)=2 Then ApplyPin(cyc,v,-6,-5,-5) : pState(v)=-1 ;from left (hook leg)
   If pPinStyle(cyc)=3 Then ApplyPin(cyc,v,5,-3,-3) ;from right (flat)
   If pPinStyle(cyc)=4 Then ApplyPin(cyc,v,6,-4,-5) : pState(v)=-1 ;from right (hook leg)
  EndIf
  If pAnimTim(cyc)=>10 And pAnimTim(cyc)<30
   If pAnim(v)=50 Or pAnim(v)=51 Or pAnim(v)=41 Or pAnim(v)=42 Then pAnim(cyc)=Rnd(30,31) : pAnimTim(cyc)=-1
  EndIf
  ;loop
  If pAnimTim(cyc)=20
   If pDT(v)=>100 Then pDT(v)=pDT(v)+Rnd(0,100)
   If pPinStyle(cyc)=<1 Or pPinStyle(cyc)=3 Then Animate p(cyc),1,Rnd(0.2,0.6),Seq(150),5
   If pPinStyle(cyc)=2 Then Animate p(cyc),1,Rnd(0.2,0.5),Seq(163),5
   If pPinStyle(cyc)=4 Then Animate p(cyc),1,Rnd(0.2,0.5),Seq(160),5
  EndIf
  If pAnimTim(cyc)=30 Then Pop(cyc,Rnd(2,11),0) : ProduceSound(sShuffle,22050,0) : pRefTim(cyc)=30 : pCount(v)=0
  If pAnimTim(cyc)=>30 And pAnimTim(cyc)<1000
   ;check for ropes
   breaker=0
   If no_refs=0 And pAnimTim(cyc)>50 
    If InRopes(cyc)=1 Or InRopes(v)=1 Then PlaySound sRopeBreak : breaker=1 : Pop(v,Rnd(4,6),0) : entScore=entScore+3
   EndIf
   ;kick out
   If pAnim(v)<>40 Or (pControl(cyc)>0 And cGrab(cyc)=1) Or (pControl(cyc)=0 And pEliminated(v)=1) Or (pControl(cyc)=0 And matchState=4) Or breaker=1 
    pAnimTim(cyc)=1000 : pDT(v)=pDT(v)-5 : Pop(v,Rnd(2,10),0)
    pPinning(cyc)=0 : pPinner(v)=0 : pExcusedPlays(cyc)=0
    pState(v)=-1 : pOldState(v)=-1
    If pAnim(v)<>40 Then pHP(cyc)=pHP(cyc)-1
    randy=Rnd(0,4)
    If randy=0 And pAnim(v)<>40 Then pAnim(cyc)=Rnd(30,31) : pAnimTim(cyc)=-1
    If randy=>3 And (pCount(v)=>2 Or pDT(v)>0) And cGrab(cyc)=0 ;close fall
     pAnim(cyc)=91 : pAnimTim(cyc)=0
     If pDT(v)>0 Then pDT(v)=pDT(v)+50 ;stay down after turn
    EndIf
    If cGrab(cyc)=0 And pContrived(v)<10 
     If pCount(v)=1 Then Pop(v,Rnd(4,6),0) : entScore=entScore+5
     If pCount(v)=2 Then Pop(v,2,1) : entScore=entScore+(pPop(v)/4)
    EndIf
   EndIf
   ;If pControl(cyc)=0 And (pEliminated(v)=1 Or pCount(v)=>3) Then pAnimTim(cyc)=980
  EndIf
  ;leave
  If pAnimTim(cyc)=1000
   pPinning(cyc)=0 : pExcusedPlays(cyc)=0
   If v>0 Then pState(v)=-1 : pOldState(v)=-1 : pPinner(v)=0
   Animate p(cyc),3,-0.8,Seq(149),2
  EndIf
  If pAnimTim(cyc)=1002 Then Pop(cyc,5,0)
  If pAnimTim(cyc)=1012 Then ProduceSound(sFall,8000,0.4)
  If pAnimTim(cyc)=>1035 Then Revert(cyc)
 EndIf
 ;EXASPERATED PIN LEAVE
 If pAnim(cyc)=91
  pReady(cyc)=0 : pState(cyc)=-1 : pSpeaking(cyc)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.5,Seq(162),2 : pExpression(cyc)=Rnd(0,1)
  If pAnimTim(cyc)=3 Then PlaySound sPain(2) : Pop(cyc,Rnd(2,11),0) : entScore=entScore+1
  If pAnimTim(cyc)=13 Then ProduceSound(sFall,8000,0.4)
  If pAnimTim(cyc)<15 Or (pAnimTim(cyc)=>80 And pAnimTim(cyc)=<103)
   MoveEntity p(cyc),0,0,-0.1
   pX#(cyc)=EntityX(p(cyc)) : pZ#(cyc)=EntityZ(p(cyc))
  EndIf
  If pAnimTim(cyc)=40 Or pAnimTim(cyc)=96 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=90 Then PlaySound sStep1
  If pAnimTim(cyc)=>107 Then Revert(cyc) : pSpeaking(cyc)=0
 EndIf
 ;REF PIN COUNTING
 If pAnim(cyc)=95
  pReady(cyc)=0 : pState(cyc)=-1 : pSpeaking(cyc)=1 : v=pRefVictim(cyc)
  pRefTim(cyc)=pRefTim(cyc)-1
  If pRefTim(cyc)<0 Then pRefTim(cyc)=0
  ;init
  If pAnimTim(cyc)<1000
   PointEntity p(cyc),pLimb(v,1) 
   pYA#(cyc)=CleanAngle#(EntityYaw(p(cyc)))
  EndIf
  If pAnimTim(cyc)=0 
   Animate p(cyc),3,1.5,Seq(151),5 : pRefTim(cyc)=0 : pExpression(cyc)=Rnd(0,1)
   pCountSpeed(cyc)=Rnd(30,45) ;look for corruption
   If pChar(v)=charFriend(pChar(cyc)) Or pChar(cyc)=charManager(pChar(v)) Or pChar(pPinner(v))=charEnemy(pChar(cyc)) Then pCountSpeed(cyc)=Rnd(70,85)
   If pChar(v)=charEnemy(pChar(cyc)) Or pChar(pPinner(v))=charFriend(pChar(cyc)) Then pCountSpeed(cyc)=Rnd(10,25)
  EndIf
  If pAnimTim(cyc)=10 Then ProduceSound(sFall,8000,0.4) : DropWeapon(cyc,2)
  ;counting loop
  If pAnimTim(cyc)=26 Then Animate p(cyc),1,Rnd(0.5,0.7),Seq(152),5 : Pop(cyc,Rnd(2,11),0)
  If pAnimTim(cyc)=>26 And pAnimTim(cyc)<1000
   If pRefVerdict(cyc)>0 Or WorthaLook(v)<>2 Then pAnimTim(cyc)=1000
   If pControl(cyc)=0 And pChar(pPinner(v))<>charFriend(pChar(cyc)) And pChar(v)<>charEnemy(pChar(cyc))
    If InRopes(v)=1 Or InRopes(pPinner(v))=1
     pAnimTim(cyc)=1000 : PlaySound sRopeBreak : pRefPissed(cyc)=75
     pFoc(cyc)=pPinner(v) : pAtt(cyc)=2 : pAttRange(cyc)=1
     pTX#(cyc)=CurrX#(pFoc(cyc)) : pTZ#(cyc)=CurrZ#(pFoc(cyc))
     Pop(v,Rnd(4,6),0) : entScore=entScore+5
    EndIf
   EndIf
   If pControl(cyc)>0 And cGrab(cyc)=1 Then pAnimTim(cyc)=1000
   If (pControl(cyc)>0 And cTaunt(cyc)=1) Or (pRefTim(cyc)=0 And pControl(cyc)=0) And pAnimTim(cyc)<1000
    If pCount(v)<3 Then pAnim(cyc)=96 : pAnimTim(cyc)=0
   EndIf
   If pRefTim(cyc)=55 Then Pop(0,3-pHeel(v),1)
  EndIf
  ;leave
  If pAnimTim(cyc)=1000 Then Animate p(cyc),3,-1.3,Seq(151),2
  If pAnimTim(cyc)=1000 And pCount(v)=>2 Then Pop(cyc,Rnd(2,11),1)
  If pAnimTim(cyc)=1010 Then ProduceSound(sFall,8000,0.5)
  If pAnimTim(cyc)=>1029 Or (pAnimTim(cyc)=>1022 And pRefVerdict(cyc)>0) 
   Revert(cyc) : pSpeaking(cyc)=0 : pAtt(cyc)=4
   pRefVictim(cyc)=0 : pChecked(v)=0
   If InRopes(v)=1 Or InRopes(pPinner(v))=1 Or pRefVerdict(cyc)>0 Then pExamined(v)=2
   If pRefVerdict(cyc)>0 Then pAnim(cyc)=81 : pAnimTim(cyc)=-1 Else Pop(0,Rnd(2,11),0)
   RelocateRef(cyc,v)
  EndIf
 EndIf
 ;ADMINISTER COUNT
 If pAnim(cyc)=96
  pReady(cyc)=0 : pState(cyc)=-1 : v=pRefVictim(cyc)
  PointEntity p(cyc),pLimb(v,1) 
  pYA#(cyc)=CleanAngle#(EntityYaw(p(cyc)))
  If pAnimTim(cyc)=0 Then Animate p(cyc),1,2,Seq(153),5
  If pAnimTim(cyc)<20
   If pAnim(v)<>40 Or pPinning(pTouched(v))=0 Then pAnimTim(cyc)=99
  EndIf
  If pAnimTim(cyc)=20
   pCount(v)=pCount(v)+1 : Pop(v,Rnd(4,6),0)
   If pCount(v)>3 Then pCount(v)=3
   PlaySound sImpact2 : PlaySound sCount(pCount(v))
   If matchType=1 Or matchType=5 Then entScore=entScore+5 Else entScore=entScore+2
   If pHolding(cyc)>0 Then ProduceSound(weapSound(weapType(pHolding(cyc))),22000,0)
   If pCountSpeed(cyc)<25 Then pDT(v)=pDT(v)-Rnd(5,25) ;react to fast count
   If pCount(v)=3 And pRefVerdict(cyc)=0
    pRefVerdict(cyc)=v
    If pDT(v)>20 Then pDT(v)=pDT(v)+1000
   EndIf
  EndIf
  If pAnimTim(cyc)=>30 Then pAnim(cyc)=95 : pAnimTim(cyc)=25 : pRefTim(cyc)=pCountSpeed(cyc)
 EndIf

 ;////////////////////////// GRAPPLING //////////////////////////////
 MoveAnims(cyc)
 GroundAnims(cyc)
 ;increment
 pAnimTim(cyc)=pAnimTim(cyc)+1
 ;TRIGGER STATES
 ApplyStates(cyc)
	 	
End Function

;////////////// STATE TRIGGERS /////////////////////////
Function ApplyStates(cyc)
 If pState(cyc)<>pOldState(cyc)
  ;walking states
  If pState(cyc)=0 ;stood	
   Animate p(cyc),1,Rnd(0.4,0.7),Seq(1),10 
   If HoldingBroad(cyc) Then Animate p(cyc),1,Rnd(0.4,0.7),Seq(170),10  
  EndIf
  If pState(cyc)=1 ;walk
   Animate p(cyc),1,LegSpeed#(cyc,0),Seq(2),5 
   If HoldingBroad(cyc) Then Animate p(cyc),1,LegSpeed#(cyc,0),Seq(169),5 
  EndIf
  If pState(cyc)=2 ;run
   Animate p(cyc),1,LegSpeed#(cyc,1),Seq(3),5
   If HoldingBroad(cyc) Then Animate p(cyc),1,LegSpeed#(cyc,1),Seq(168),5
  EndIf
  If pState(cyc)=3 ;turn
   If pHealth(cyc)=<optTired Or pInjured(cyc)>0 Then Animate p(cyc),1,3.5,Seq(30),5 Else Animate p(cyc),1,3.5,Seq(2),5
   If HoldingBroad(cyc) Then Animate p(cyc),1,3.5,Seq(169),5
  EndIf
  If pState(cyc)=4 ;hurt stood	
   Animate p(cyc),1,Rnd(0.3,0.6),Seq(29),10
   If HoldingBroad(cyc) Then Animate p(cyc),1,Rnd(0.3,0.6),Seq(170),10 	 
  EndIf
  If pState(cyc)=5 ;hurt walk
   Animate p(cyc),1,4,Seq(30),5 
   If HoldingBroad(cyc) Then Animate p(cyc),1,4,Seq(169),5
  EndIf
  If pState(cyc)=6 Then Animate p(cyc),1,Rnd(0.4,0.7),Seq(35),5 ;dazed stood		 
  If pState(cyc)=7 Then Animate p(cyc),1,2,Seq(36),5 ;dazed walk
  If pState(cyc)=8 Then Animate p(cyc),1,2,Seq(28),5 ;crouching turn
  ;lying states
  If pState(cyc)=10 Then Animate p(cyc),1,Rnd(0.2,0.4),Seq(10),5 ;lying on back
  If pState(cyc)=11 Then Animate p(cyc),1,Rnd(0.2,0.4),Seq(14),5 ;lying on front
  If pState(cyc)=12 Then Animate p(cyc),1,1.2,Seq(32),5 ;crawl
  ;standing grappling
  If pState(cyc)=20 Then Animate p(cyc),1,1,Seq(21),5 ;grappler
  If pState(cyc)=21 Then Animate p(cyc),1,1,Seq(72),5 ;grappled
  If pState(cyc)=22 Then Animate p(cyc),1,2.6,Seq(22),5 ;grapple move
  ;carrying
  If pState(cyc)=30 Then Animate p(cyc),1,Rnd(0.3,0.6),Seq(33),10 ;carry stood
  If pState(cyc)=31 Then Animate p(cyc),1,4,Seq(34),5 ;carry walk
  If pState(cyc)=32 Then Animate p(cyc),1,Rnd(0.3,0.6),Seq(173),5 ;mic speech
  If pState(cyc)=33 Then Animate p(cyc),1,Rnd(0.35,0.7),Seq(256),5 ;no mic speech
  ;announcers
  If pState(cyc)=40 Then Animate p(cyc),1,Rnd(0.3,0.5),Seq(350),10 ;announcer sat back
  If pState(cyc)=41 Then Animate p(cyc),1,Rnd(0.1,0.4),Seq(351),10 ;announcer sat forward
  If pState(cyc)=42 Then Animate p(cyc),1,Rnd(0.4,0.7),Seq(352),10 ;announcer point
  If pState(cyc)=43 Then Animate p(cyc),1,Rnd(0.1,0.4),Seq(353),10 ;announcer bored
  If pState(cyc)=44 Then Animate p(cyc),1,Rnd(0.1,0.4),Seq(354),10 ;announcer shocked
  If pState(cyc)=45 Then Animate p(cyc),1,Rnd(0.1,0.4),Seq(355),10 ;announcer concentrate
  ;climbing and perching
  If pState(cyc)=60 Then Animate p(cyc),1,Rnd(0.4,0.7),Seq(103),10 ;perched
  If pState(cyc)=61 Then Animate p(cyc),1,Rnd(0.4,0.6),Seq(107),5 ;hanging
  If pState(cyc)=62 Then Animate p(cyc),1,1.5,Seq(108),5 ;climbing
  ;leg grappling
  If pState(cyc)=70 Then Animate p(cyc),1,0.6,Seq(119),5 ;holding legs [execute]
  If pState(cyc)=71 Then Animate p(cyc),1,0.6,Seq(120),5 ;holding legs [receive]
  If pState(cyc)=72 Then Animate p(cyc),1,1.1,Seq(123),5 ;drag legs [execute]
  If pState(cyc)=73 Then Animate p(cyc),1,1.1,Seq(124),5 ;dragged by legs [receive]
  ;head grappling
  If pState(cyc)=80 Then Animate p(cyc),1,0.6,Seq(135),5 ;holding head [execute]
  If pState(cyc)=81 Then Animate p(cyc),1,0.6,Seq(136),5 ;holding head [receive]
  If pState(cyc)=82 Then Animate p(cyc),1,1.1,Seq(139),5 ;drag head [execute]
  If pState(cyc)=83 Then Animate p(cyc),1,1.1,Seq(140),5 ;dragged by head [receive]
  pOldState(cyc)=pState(cyc)
 EndIf
End Function

;GET LEGSPEED
Function LegSpeed#(cyc,style)
 If style=0 Then value#=(pDefSpeed#(cyc)+0.9)*2 ;walking speed
 If style=1 Then value#=(pDefSpeed#(cyc)+1.2)*2	;running speed
 Return value#
End Function

;REVERT
Function Revert(cyc)
 pAnim(cyc)=0 : pAnimTim(cyc)=0 : pReady(cyc)=1
 pState(cyc)=0 : ResetExcuses(cyc,0)
 pYA#(cyc)=CleanAngle#(pYA#(cyc)) : pTA#(cyc)=pYA#(cyc)
 pGrappling(cyc)=0 : pGrappler(cyc)=0
 pChecked(cyc)=0 : pExamined(cyc)=0
 pPinning(cyc)=0 : pPinner(cyc)=0 : pPinStyle(cyc)=0
 pCount(cyc)=0 : pStretched(cyc)=0
 If pSatisfied(cyc)<20 Then pSatisfied(cyc)=20 ;CPU delay
End Function

;RELOCATE REF AFTER EXAMINATION
Function RelocateRef(cyc,v)
 If InVicinity(cyc,v,10) ;relocate if overlapping
  PlaceDummy(cyc,pYA#(cyc))
  MoveEntity dummy,0,0,-25
  pTX#(cyc)=EntityX(dummy) : pTZ#(cyc)=EntityZ(dummy)
  pAtt(cyc)=0
 EndIf
End Function

;PLACE DUMMY (ready for projection)
Function PlaceDummy(cyc,a#)
 PositionEntity dummy,CurrX#(cyc),CurrY#(cyc),CurrZ#(cyc)
 RotateEntity dummy,0,a#,0
End Function

;LOSE GRAPPLE
Function LoseGrapple(cyc)
 If pGrappling(cyc)>0
  v=pGrappling(cyc)
  If pHP(v)>0 And (pAnim(v)<30 And pAnim(v)>33) Then pAnim(v)=21 Else pAnim(v)=Rnd(30,31)
  pAnimTim(v)=0 : pGrappler(v)=0 : pGrappling(cyc)=0
 EndIf
End Function

;STOMPED ANIMATIONS
Function StompedAnims(cyc)
 If pAnim(cyc)=40 Then pAnim(cyc)=22 : pAnimTim(cyc)=0
 If pAnim(cyc)=41 Or pAnim(cyc)=78 Then pAnim(cyc)=23 : pAnimTim(cyc)=0
 If pAnim(cyc)=42 And pAnimTim(cyc)=<11 Then pAnim(cyc)=22 : pAnimTim(cyc)=0
 If pAnim(cyc)=42 And pAnimTim(cyc)>11 Then pAnim(cyc)=23 : pAnimTim(cyc)=0
End Function

;ELEVATE LYING PLAYER
Function Elevate#(cyc)
 If pProjection(cyc)>0 Then x#=pProjX#(cyc) : z#=pProjZ#(cyc) Else x#=pX#(cyc) : z#=pZ#(cyc)
 ;elevated by items
 debris#=0
 For v=1 To no_items
  If x#<iX#(v)+30 And x#>iX#(v)-30 And z#<iZ#(v)+30 And z#>iZ#(v)-30 And pY#(cyc)>iY#(v)-5 And pY#(cyc)<iY#(v)+10 And iState(v)=1 And iCarrier(v)<>cyc
   If ItemCollide(cyc,v,x#,z#,-3)=1 And iElevate#(iType(v))>debris#
    debris#=iElevate#(iType(v))
   EndIf
  EndIf
 Next
 ;elevated by players
 extra#=0
 If StompViable(cyc)
  PlaceDummy(cyc,pYA#(cyc))
  MoveEntity dummy,0,0,-5
  x#=EntityX(dummy) : z#=EntityZ(dummy)
 Else
  x#=pX#(cyc) : z#=pZ#(cyc)
 EndIf
 For v=1 To no_plays
  If x#<pX#(v)+10 And x#>pX#(v)-10 And z#<pZ#(v)+10 And z#>pZ#(v)-10 And pY#(cyc)>pY#(v)-5 And pY#(cyc)<pY#(v)+5 And ((StompViable(cyc)=1 And pAnimTim(cyc)<pAnimTim(v)) Or pAnim(cyc)=17 Or pAnim(cyc)=18) And StompViable(v)=1 And pAnim(cyc)<>90 And pAnim(v)<>90 And cyc<>v
   extra#=3.2
   If charModel(pChar(v),pCostume(cyc))=4 Then extra#=3.4 ;muscular offset
   If charModel(pChar(v),pCostume(cyc))=5 Then extra#=3.8 ;plump offset
   If charModel(pChar(v),pCostume(cyc))=6 Then extra#=4.2 ;obese offset
   If pAnim(v)=40 And pAnim(cyc)<>18 And pPinning(cyc)=0 And pPinning(v)=0 And pPinner(v)=0 And pElevator#(cyc)=>pElevator#(v) 
    pPinning(cyc)=v : pPinner(v)=cyc ;casual pinning!
   EndIf
  EndIf
 Next
 ;lose casual pin
 If extra#=0 And pAnim(cyc)<>90 And pPinning(cyc)>0
  If pCount(pPinning(cyc))=2 And StompViable(cyc) And pContrived(pPinning(cyc))<10 
   Pop(pPinning(cyc),Rnd(2,10),1) : entScore=entScore+(pPop(pPinning(cyc))/4)
  EndIf
  pPinner(pPinning(cyc))=0 : pPinning(cyc)=0
 EndIf
 ;calculate
 pEleTarget#(cyc)=debris#+extra#
 For count=1 To 4
  If pElevator#(cyc)<pEleTarget#(cyc) Then pElevator#(cyc)=pElevator#(cyc)+0.2
  If pElevator#(cyc)>pEleTarget#(cyc) Then pElevator#(cyc)=pElevator#(cyc)-0.2
 Next
 If pElevator#(cyc)<0 Then pElevator#(cyc)=0
 ;animations that are exempt
 If pAnim(cyc)=61 Or pAnim(cyc)=65 Or pAnim(cyc)=70 Then pElevator#(cyc)=0 : pEleTarget#(cyc)=0
 Return pElevator#(cyc)
End Function

;//////////////// WALL CLIMBING VARIATIONS //////////
Function WallClimbing(cyc)
 pTemp(cyc)=0
 If DirPressed(cyc)=1 Then pState(cyc)=62 : pStepTim(cyc)=pStepTim(cyc)+2 
 ;VIDEO or NORTH WALL
 If pPerch(cyc)=777 Or pPerch(cyc)=700
  pYA#(cyc)=0
  If cLeft(cyc)=1 Then pX#(cyc)=pX#(cyc)-0.4
  If cRight(cyc)=1 Then pX#(cyc)=pX#(cyc)+0.4
  If cUp(cyc)=1 Then pY#(cyc)=pY#(cyc)+0.3
  If cDown(cyc)=1 Then pY#(cyc)=pY#(cyc)-0.5 : pTemp(cyc)=1
 EndIf
 ;EAST WALL
 If pPerch(cyc)=701
  pYA#(cyc)=270
  If cDown(cyc)=1 Then pZ#(cyc)=pZ#(cyc)-0.4
  If cUp(cyc)=1 Then pZ#(cyc)=pZ#(cyc)+0.4
  If cRight(cyc)=1 Then pY#(cyc)=pY#(cyc)+0.3
  If cLeft(cyc)=1 Then pY#(cyc)=pY#(cyc)-0.5 : pTemp(cyc)=1
 EndIf
 ;SOUTH WALL
 If pPerch(cyc)=702
  pYA#(cyc)=180
  If cLeft(cyc)=1 Then pX#(cyc)=pX#(cyc)-0.4
  If cRight(cyc)=1 Then pX#(cyc)=pX#(cyc)+0.4
  If cDown(cyc)=1 Then pY#(cyc)=pY#(cyc)+0.3
  If cUp(cyc)=1 Then pY#(cyc)=pY#(cyc)-0.5 : pTemp(cyc)=1
 EndIf
 ;WEST WALL
 If pPerch(cyc)=703
  pYA#(cyc)=90
  If cDown(cyc)=1 Then pZ#(cyc)=pZ#(cyc)-0.4
  If cUp(cyc)=1 Then pZ#(cyc)=pZ#(cyc)+0.4
  If cLeft(cyc)=1 Then pY#(cyc)=pY#(cyc)+0.3
  If cRight(cyc)=1 Then pY#(cyc)=pY#(cyc)-0.5 : pTemp(cyc)=1
 EndIf
 ;CHECKS
 ;cage checks
 ;north wall checks
 If pPerch(cyc)=700 Or pPerch(cyc)=702
  If pX#(cyc)<wBlockX1#(1)+25 Then pX#(cyc)=wBlockX1#(1)+25
  If pX#(cyc)>wBlockX2#(1)-25 Then pX#(cyc)=wBlockX2#(1)-25
  If pY#(cyc)>62 Then pY#(cyc)=62
 EndIf
 If pPerch(cyc)=701 Or pPerch(cyc)=703
  If pZ#(cyc)<wBlockZ1#(1)+25 Then pZ#(cyc)=wBlockZ1#(1)+25
  If pZ#(cyc)>wBlockZ2#(1)-25 Then pZ#(cyc)=wBlockZ2#(1)-25
  If pY#(cyc)>62 Then pY#(cyc)=62
 EndIf
 ;video checks
 If pPerch(cyc)=777
  pZ#(cyc)=wBlockZ1#(15)-1
  If pX#(cyc)<30.5 Then pX#(cyc)=30.5
  If pX#(cyc)>107 Then pX#(cyc)=107.5
  If pY#(cyc)>62 Then pY#(cyc)=62
  For v=11 To 12
   If pX#(cyc)<wBlockX2#(v) And pX#(cyc)>wBlockX1#(v) And pY#(cyc)<wBlockY2#(v) And pY#(cyc)>wBlockY1#(v)
    If pOldX#(cyc)<wBlockX2#(v) And pOldX#(cyc)>wBlockX1#(v) Then pY#(cyc)=pOldY#(cyc)
	If pOldY#(cyc)<wBlockY2#(v) And pOldY#(cyc)>wBlockY1#(v) Then pX#(cyc)=pOldX#(cyc)
   EndIf
  Next
 EndIf
End Function

;;///////////// REGULAR CLIMBING CHECKS ////////////
Function Climbing(cyc)
 ;///////////// TURNBUCKLES ////////////////
 ;UPPER LEFT POST
 If cUp(cyc)=1 And cLeft(cyc)=1 And pY#(cyc)=wStage# And pX#(cyc)>wBlockX1#(1) And pX#(cyc)<wBlockX1#(1)+29 And pZ#(cyc)<wBlockZ2#(1) And pZ#(cyc)>wBlockZ2#(1)-29 And pCarrying(cyc)=0
  If cRun(cyc)=1 Then pFriction(cyc)=pFriction(cyc)+4 Else pFriction(cyc)=pFriction(cyc)+2 
  If pFriction(cyc)>20 And BuckleBusy(cyc,1)=0
   pPerch(cyc)=888 : pGround#(cyc)=wStage# : pPerchY#(cyc)=20
   ;pPerchX#(cyc)=wBlockX1#(1)+20 : pPerchZ#(cyc)=wBlockZ2#(1)-20
   pX#(cyc)=wBlockX2#(2)+1 : pZ#(cyc)=wBlockZ1#(4)-1
   pYA#(cyc)=45 : pAnim(cyc)=65 : pAnimTim(cyc)=-1 : pState(cyc)=-1 : pFriction(cyc)=0
  EndIf
 EndIf
 ;UPPER RIGHT POST
 If cUp(cyc)=1 And cRight(cyc)=1 And pY#(cyc)=wStage# And pX#(cyc)>wBlockX2#(1)-29 And pX#(cyc)<wBlockX2#(1) And pZ#(cyc)<wBlockZ2#(1) And pZ#(cyc)>wBlockZ2#(1)-29 And pCarrying(cyc)=0
  If cRun(cyc)=1 Then pFriction(cyc)=pFriction(cyc)+4 Else pFriction(cyc)=pFriction(cyc)+2 
  If pFriction(cyc)>20 And BuckleBusy(cyc,2)=0
   pPerch(cyc)=888 : pGround#(cyc)=wStage# : pPerchY#(cyc)=20
   pX#(cyc)=wBlockX1#(3)-1 : pZ#(cyc)=wBlockZ1#(4)-1
   pYA#(cyc)=315 : pAnim(cyc)=65 : pAnimTim(cyc)=-1 : pState(cyc)=-1 : pFriction(cyc)=0
  EndIf
 EndIf
 ;LOWER LEFT POST
 If cDown(cyc)=1 And cLeft(cyc)=1 And pY#(cyc)=wStage# And pX#(cyc)>wBlockX1#(1) And pX#(cyc)<wBlockX1#(1)+29 And pZ#(cyc)<wBlockZ1#(1)+29 And pZ#(cyc)>wBlockZ1#(1) And pCarrying(cyc)=0
  If cRun(cyc)=1 Then pFriction(cyc)=pFriction(cyc)+4 Else pFriction(cyc)=pFriction(cyc)+2 
  If pFriction(cyc)>20 And BuckleBusy(cyc,4)=0
   pPerch(cyc)=888 : pGround#(cyc)=wStage# : pPerchY#(cyc)=20
   pX#(cyc)=wBlockX2#(2)+1 : pZ#(cyc)=wBlockZ2#(5)+1
   pYA#(cyc)=135 : pAnim(cyc)=65 : pAnimTim(cyc)=-1 : pState(cyc)=-1 : pFriction(cyc)=0
  EndIf
 EndIf
 ;LOWER RIGHT POST
 If cDown(cyc)=1 And cRight(cyc)=1 And pY#(cyc)=wStage# And pX#(cyc)>wBlockX2#(1)-29 And pX#(cyc)<wBlockX2#(1) And pZ#(cyc)<wBlockZ1#(1)+29 And pZ#(cyc)>wBlockZ1#(1) And pCarrying(cyc)=0
  If cRun(cyc)=1 Then pFriction(cyc)=pFriction(cyc)+4 Else pFriction(cyc)=pFriction(cyc)+2 
  If pFriction(cyc)>20 And BuckleBusy(cyc,3)=0
   pPerch(cyc)=888 : pGround#(cyc)=wStage# : pPerchY#(cyc)=20
   pX#(cyc)=wBlockX1#(3)-1 : pZ#(cyc)=wBlockZ2#(5)+1
   pYA#(cyc)=225 : pAnim(cyc)=65 : pAnimTim(cyc)=-1 : pState(cyc)=-1 : pFriction(cyc)=0
  EndIf
 EndIf
 ;///////////// RING //////////////////////
 ;SOUTH - climb up into ring
 If cUp(cyc)=1 And pY#(cyc)=wGround# And pX#(cyc)>wBlockX1#(1)+24 And pX#(cyc)<wBlockX2#(1)-24 And pZ#(cyc)>wBlockZ1#(1)-2 And pZ#(cyc)<wBlockZ1#(1)+2 And LockedOut(cyc)=0
  If cRun(cyc)=1 Then pFriction(cyc)=pFriction(cyc)+4 Else pFriction(cyc)=pFriction(cyc)+3 
  If pFriction(cyc)>25 And RingClear(cyc,0) Then pYA#(cyc)=0 : pAnim(cyc)=61 : pAnimTim(cyc)=-1 : pState(cyc)=-1 : pFriction(cyc)=0
 EndIf
 ;SOUTH - climb down out of ring
 If cDown(cyc)=1 And pY#(cyc)=wStage# And pX#(cyc)>wBlockX1#(1)+24 And pX#(cyc)<wBlockX2#(1)-24 And pZ#(cyc)>wBlockZ2#(5)-2 And pZ#(cyc)<wBlockZ2#(5)+1
  If cRun(cyc)=1 Then pFriction(cyc)=pFriction(cyc)+1 Else pFriction(cyc)=pFriction(cyc)+3 
  v=SpaceOccupied(cyc,3)
  If pFriction(cyc)>25 And RingClear(cyc,180) And (v=0 Or LegalMan(cyc))
   pOldA#(cyc)=pYA#(cyc) : pYA#(cyc)=180 : pAnim(cyc)=60 : pAnimTim(cyc)=-1 : pState(cyc)=-1 : pFriction(cyc)=0
   ;tag positioning for team 1
   If matchTeams=2 And pX#(cyc)<wBlockX2#(2)+35 And pTeam(cyc)=1 And pJob(cyc)=0 And pEliminated(cyc)=0 Then InitTag(cyc,v)
   CheckClimbOut(cyc,v)
  EndIf
 EndIf
 ;NORTH - climb down into ring
 If cDown(cyc)=1 And pY#(cyc)=wGround# And pX#(cyc)>wBlockX1#(1)+24 And pX#(cyc)<wBlockX2#(1)-24 And pZ#(cyc)>wBlockZ2#(1)-2 And pZ#(cyc)<wBlockZ2#(1)+2 And LockedOut(cyc)=0
  If cRun(cyc)=1 Then pFriction(cyc)=pFriction(cyc)+4 Else pFriction(cyc)=pFriction(cyc)+3 
  If pFriction(cyc)>25 And RingClear(cyc,180) Then pYA#(cyc)=180 : pAnim(cyc)=61 : pAnimTim(cyc)=-1 : pState(cyc)=-1 : pFriction(cyc)=0
 EndIf
 ;NORTH - climb up out of ring
 If cUp(cyc)=1 And pY#(cyc)=wStage# And pX#(cyc)>wBlockX1#(1)+24 And pX#(cyc)<wBlockX2#(1)-24 And pZ#(cyc)>wBlockZ1#(4)-1 And pZ#(cyc)<wBlockZ1#(4)+2
  If cRun(cyc)=1 Then pFriction(cyc)=pFriction(cyc)+1 Else pFriction(cyc)=pFriction(cyc)+3 
  v=SpaceOccupied(cyc,1)
  If pFriction(cyc)>25 And RingClear(cyc,0) And (v=0 Or LegalMan(cyc))
   pOldA#(cyc)=pYA#(cyc) : pYA#(cyc)=0 : pAnim(cyc)=60 : pAnimTim(cyc)=-1 : pState(cyc)=-1 : pFriction(cyc)=0
   ;tag positioning for team 2
   If matchTeams=2 And pX#(cyc)>wBlockX1#(3)-35 And pTeam(cyc)=2 And pJob(cyc)=0 And pEliminated(cyc)=0 Then InitTag(cyc,v)
   CheckClimbOut(cyc,v)
  EndIf
 EndIf
 ;WEST - climb right into ring
 If cRight(cyc)=1 And pY#(cyc)=wGround# And pZ#(cyc)>wBlockZ1#(1)+24 And pZ#(cyc)<wBlockZ2#(1)-24 And pX#(cyc)>wBlockX1#(1)-2 And pX#(cyc)<wBlockX1#(1)+2 And LockedOut(cyc)=0
  If cRun(cyc)=1 Then pFriction(cyc)=pFriction(cyc)+4 Else pFriction(cyc)=pFriction(cyc)+3 
  If pFriction(cyc)>25 And RingClear(cyc,270) Then pYA#(cyc)=270 : pAnim(cyc)=61 : pAnimTim(cyc)=-1 : pState(cyc)=-1 : pFriction(cyc)=0
 EndIf
 ;WEST - climb left out of ring
 If cLeft(cyc)=1 And pY#(cyc)=wStage# And pZ#(cyc)>wBlockZ1#(1)+24 And pZ#(cyc)<wBlockZ2#(1)-24 And pX#(cyc)>wBlockX2#(2)-2 And pX#(cyc)<wBlockX2#(2)+1
  If cRun(cyc)=1 Then pFriction(cyc)=pFriction(cyc)+1 Else pFriction(cyc)=pFriction(cyc)+3 
  v=SpaceOccupied(cyc,4)
  If pFriction(cyc)>25 And RingClear(cyc,90) And (v=0 Or LegalMan(cyc))
   pOldA#(cyc)=pYA#(cyc) : pYA#(cyc)=90 : pAnim(cyc)=60 : pAnimTim(cyc)=-1 : pState(cyc)=-1 : pFriction(cyc)=0
   ;tag positioning for team 1
   If matchTeams=2 And pZ#(cyc)<wBlockZ2#(5)+35 And pTeam(cyc)=1 And pJob(cyc)=0 And pEliminated(cyc)=0 Then InitTag(cyc,v)
   CheckClimbOut(cyc,v)
  EndIf
 EndIf
 ;EAST - climb left into ring
 If cLeft(cyc)=1 And pY#(cyc)=wGround# And pZ#(cyc)>wBlockZ1#(1)+24 And pZ#(cyc)<wBlockZ2#(1)-24 And pX#(cyc)>wBlockX2#(1)-2 And pX#(cyc)<wBlockX2#(1)+2 And LockedOut(cyc)=0
  If cRun(cyc)=1 Then pFriction(cyc)=pFriction(cyc)+4 Else pFriction(cyc)=pFriction(cyc)+3
  If pFriction(cyc)>25 And RingClear(cyc,90) Then pYA#(cyc)=90 : pAnim(cyc)=61 : pAnimTim(cyc)=-1 : pState(cyc)=-1 : pFriction(cyc)=0
 EndIf
 ;EAST - climb right out of ring
 If cRight(cyc)=1 And pY#(cyc)=wStage# And pZ#(cyc)>wBlockZ1#(1)+24 And pZ#(cyc)<wBlockZ2#(1)-24 And pX#(cyc)>wBlockX1#(3)-1 And pX#(cyc)<wBlockX1#(3)+2
  If cRun(cyc)=1 Then pFriction(cyc)=pFriction(cyc)+1 Else pFriction(cyc)=pFriction(cyc)+3 
  v=SpaceOccupied(cyc,2)
  If pFriction(cyc)>25 And RingClear(cyc,270) And (v=0 Or LegalMan(cyc))
   pOldA#(cyc)=pYA#(cyc) : pYA#(cyc)=270 : pAnim(cyc)=60 : pAnimTim(cyc)=-1 : pState(cyc)=-1 : pFriction(cyc)=0
   ;tag positioning for team 2
   If matchTeams=2 And pZ#(cyc)>wBlockZ1#(4)-35 And pTeam(cyc)=2 And pJob(cyc)=0 And pEliminated(cyc)=0 Then InitTag(cyc,v)
   CheckClimbOut(cyc,v)
  EndIf
 EndIf
 ;///////////// RAILINGS //////////////////////
 If pZ#(cyc)<435
 ;HORIZONTAL CLIMBING
 For count=1 To 4
  If count=1 Then b=6
  If count=2 Then b=7
  If count=3 Then b=11
  If count=4 Then b=12
  ;left facing
  If cLeft(cyc)=1 And pY#(cyc)=wGround# And pX#(cyc)>wBlockX2#(b)-5 And pX#(cyc)<wBlockX2#(b)+5 And pZ#(cyc)>wBlockZ1#(b) And pZ#(cyc)<wBlockZ2#(b) And pCarrying(cyc)=0
   If cRun(cyc)=1 Then pFriction(cyc)=pFriction(cyc)+4 Else pFriction(cyc)=pFriction(cyc)+2 
   If pFriction(cyc)>20
    pPerch(cyc)=999 : pPerchX#(cyc)=wBlockX1#(b)+((wBlockX2#(b)-wBlockX1#(b))/2)
    pPerchZ#(cyc)=pZ#(cyc) : pGround#(cyc)=wGround# : pPerchY#(cyc)=wBlockY2#(b)
    pYA#(cyc)=90 : pAnim(cyc)=62 : pAnimTim(cyc)=-1 : pState(cyc)=-1 : pFriction(cyc)=0
    pReady(cyc)=0
   EndIf
  EndIf
  ;right facing
  If cRight(cyc)=1 And pY#(cyc)=wGround# And pX#(cyc)>wBlockX1#(b)-5 And pX#(cyc)<wBlockX1#(b)+5 And pZ#(cyc)>wBlockZ1#(b) And pZ#(cyc)<wBlockZ2#(b) And pCarrying(cyc)=0
   If cRun(cyc)=1 Then pFriction(cyc)=pFriction(cyc)+4 Else pFriction(cyc)=pFriction(cyc)+2 
   If pFriction(cyc)>20
    pPerch(cyc)=999 : pPerchX#(cyc)=wBlockX1#(b)+((wBlockX2#(b)-wBlockX1#(b))/2)
    pPerchZ#(cyc)=pZ#(cyc) : pGround#(cyc)=wGround# : pPerchY#(cyc)=wBlockY2#(b)
    pYA#(cyc)=270 : pAnim(cyc)=62 : pAnimTim(cyc)=-1 : pState(cyc)=-1 : pFriction(cyc)=0
    pReady(cyc)=0
   EndIf
  EndIf
 Next
 ;VERTICAL CLIMBING
 For count=1 To 3
  If count=1 Then b=8
  If count=2 Then b=9
  If count=3 Then b=10
  ;up facing
  If cUp(cyc)=1 And pY#(cyc)=wGround# And pZ#(cyc)>wBlockZ1#(b)-5 And pZ#(cyc)<wBlockZ1#(b)+5 And pX#(cyc)>wBlockX1#(b)+3 And pX#(cyc)<wBlockX2#(b)-3 And pCarrying(cyc)=0
   If cRun(cyc)=1 Then pFriction(cyc)=pFriction(cyc)+4 Else pFriction(cyc)=pFriction(cyc)+2 
   If pFriction(cyc)>20
    pPerch(cyc)=999 : pPerchZ#(cyc)=wBlockZ1#(b)+((wBlockZ2#(b)-wBlockZ1#(b))/2)
    pPerchX#(cyc)=pX#(cyc) : pGround#(cyc)=wGround# : pPerchY#(cyc)=wBlockY2#(b)
    pYA#(cyc)=0 : pAnim(cyc)=62 : pAnimTim(cyc)=-1 : pState(cyc)=-1 : pFriction(cyc)=0
    pReady(cyc)=0
   EndIf
  EndIf
  ;down facing
  If cDown(cyc)=1 And pY#(cyc)=wGround# And pZ#(cyc)>wBlockZ2#(b)-5 And pZ#(cyc)<wBlockZ2#(b)+5 And pX#(cyc)>wBlockX1#(b)+3 And pX#(cyc)<wBlockX2#(b)-3 And pCarrying(cyc)=0
   If cRun(cyc)=1 Then pFriction(cyc)=pFriction(cyc)+4 Else pFriction(cyc)=pFriction(cyc)+2 
   If pFriction(cyc)>20
    pPerch(cyc)=999 : pPerchZ#(cyc)=wBlockZ1#(b)+((wBlockZ2#(b)-wBlockZ1#(b))/2)
    pPerchX#(cyc)=pX#(cyc) : pGround#(cyc)=wGround# : pPerchY#(cyc)=wBlockY2#(b)
    pYA#(cyc)=180 : pAnim(cyc)=62 : pAnimTim(cyc)=-1 : pState(cyc)=-1 : pFriction(cyc)=0
   EndIf
  EndIf
 Next
 EndIf ;if in front of video section
 ;/////////// VIDEO SCREEN ///////////
 If cUp(cyc)=1 And pY#(cyc)=wGround# And pX#(cyc)>wBlockX1#(17) And pX#(cyc)<wBlockX2#(17) And (pX#(cyc)=<wBlockX2#(15) Or pX#(cyc)=>wBlockX1#(16)) And pZ#(cyc)>wBlockZ1#(15)-5 And pZ#(cyc)<wBlockZ1#(15)+5
  If cRun(cyc)=1 Then pFriction(cyc)=pFriction(cyc)+4 Else pFriction(cyc)=pFriction(cyc)+2 
  If pFriction(cyc)>25
   pPerch(cyc)=777 : pGround#(cyc)=wGround# : pYA#(cyc)=0 : pExcusedWorld(cyc)=1
   pAnim(cyc)=66 : pAnimTim(cyc)=-1 : pState(cyc)=-1 : pFriction(cyc)=0
  EndIf
 EndIf
End Function

;IS TAG SPACE OCCUPIED?
Function SpaceOccupied(cyc,dir) ;1=check north, 2=check east, 3=check south, 4=check west
 value=0
 checkX#=pX#(cyc) : checkZ#=pZ#(cyc)
 If dir=1 Then checkZ#=checkZ#+15
 If dir=2 Then checkX#=checkX#+15
 If dir=3 Then checkZ#=checkZ#-15
 If dir=4 Then checkX#=checkX#-15
 For v=1 To no_wrestlers
  If cyc<>v And pX#(v)>checkX#-9 And pX#(v)<checkX#+9 And pZ#(v)>checkZ#-9 And pZ#(v)<checkZ#+9
   If pAnim(v)=67 Or pAnim(v)=68 Or pAnim(v)=84 Then value=v
  EndIf
 Next
 Return value
End Function

;INITIATE TAG
Function InitTag(cyc,v)
 If tmLegal(pTeam(cyc))<>cyc Then pAnim(cyc)=67
 If tmLegal(pTeam(cyc))=cyc And (pAnim(v)=84 Or pOldAnim(v)=84)
  pAnim(cyc)=85 : pAnimTim(cyc)=-1 : pAnim(v)=86 : pAnimTim(v)=0
  pGrappling(cyc)=v
 EndIf
 If tmLegal(pTeam(cyc))=cyc And v>0 And pAnim(v)<84 And pOldAnim(v)<>84 Then Revert(cyc)
End Function

;CHECK THAT CLIMB OUT IS ACCEPTABLE
Function CheckClimbOut(cyc,v)
 If pAnim(cyc)=60
  ;no climb outs in OTT
  If matchOTT=1 And matchState=3 And LockedOut(cyc)=0 Then pAnim(cyc)=67
  ;turn climb into wall climb in cage matches
  If arenaCage>0 And matchState<4 And pJob(cyc)=<2 And pEliminated(cyc)=0
   pAnim(cyc)=69
   If pYA#(cyc)=0 Then pPerch(cyc)=700
   If pYA#(cyc)=270 Then pPerch(cyc)=701
   If pYA#(cyc)=180 Then pPerch(cyc)=702
   If pYA#(cyc)=90 Then pPerch(cyc)=703
  EndIf
  ;prevent tag weaving
  If AiAllows(cyc)=0 Then pAnim(cyc)=0 : pYA#(cyc)=pOldA#(cyc)
  If v>0 Then pAnim(cyc)=0 : pYA#(cyc)=pOldA#(cyc)
 EndIf
End Function

;CHECK THAT AI REQUIRES THEM TO LEAVE RING
Function AiAllows(cyc)
 value=1
 If pControl(cyc)=0 And InConfines(pTX#(cyc),pTZ#(cyc),0)=1 Then value=0
 If pAtt(cyc)=>15 And pAtt(cyc)=<18 And LegalMan(cyc)=0 Then value=0
 Return value
End Function

;CLOCK INVADER
Function ClockInvader(cyc,v)
 If pJob(cyc)>1 And pTeam(cyc)<>pTeam(v) Then pInvader(v)=cyc
End Function

;ATTACK VIABILITY
Function AttackViable(cyc)
 viable=0 : anim=pAnim(cyc)
 If anim=0 Then viable=1
 If anim=1 Then viable=1
 If anim=2 Then viable=1
 If anim=3 Then viable=1
 If anim=10 Then viable=1
 If anim=11 Then viable=1
 If anim=12 Then viable=1
 If anim=13 Then viable=1
 If anim=14 Then viable=1
 If anim=16 Then viable=1
 If anim=20 Then viable=1
 If anim=21 Then viable=1
 If anim=24 Then viable=1
 If anim=63 Then viable=1
 If anim=66 Then viable=1
 If anim=70 Then viable=1
 If anim=71 Then viable=1
 If anim=72 Then viable=1 
 If anim=74 Then viable=1
 If anim=75 Then viable=1
 If anim=76 Then viable=1 
 If anim=77 Then viable=1
 If anim=80 Then viable=1
 If anim=81 Then viable=1
 If anim=82 Then viable=1 
 If anim=83 Then viable=1
 If anim=84 Then viable=1
 If anim=91 Then viable=1 
 If anim=95 Then viable=1
 If anim=96 Then viable=1
 If anim=100 Then viable=1
 If anim=101 Then viable=1
 If anim=102 Then viable=1
 If anim=104 Then viable=1
 If anim=105 Then viable=1
 ;submission issues
 If anim=>500 Then viable=1
 If anim=502 Then viable=0
 If anim=613 Then viable=0
 ;additional checks
 If pJob(cyc)=0 And pOutTim(cyc)=0 Then viable=0
 If anim=13 And runBounceTim(charRunAttack(pChar(cyc)))>0 And pAnimTim(cyc)>10 Then viable=0
 If anim=14 And bigBounceTim(charBigAttack(pChar(cyc)))>0 And charBigAttack(pChar(cyc))<>11 And pAnimTim(cyc)>10 Then viable=0
 Return viable
End Function

;GRAB VIABILITY
Function GrabViable(cyc)
 viable=0 : anim=pAnim(cyc)
 If anim=0 Then viable=1
 If anim=1 Then viable=1
 If anim=2 Then viable=1
 If anim=3 Then viable=1
 If anim=10 Then viable=1
 If anim=11 Then viable=1
 If anim=12 Then viable=1
 If anim=13 Then viable=1
 If anim=14 Then viable=1
 If anim=16 Then viable=1
 If anim=20 Then viable=1
 If anim=21 Then viable=1
 If anim=24 Then viable=1
 If anim=70 Then viable=1
 If anim=71 Then viable=1
 If anim=72 Then viable=1 
 If anim=74 Then viable=1
 If anim=75 Then viable=1
 If anim=76 Then viable=1 
 If anim=77 Then viable=1 
 If anim=80 Then viable=1 
 If anim=81 Then viable=1
 If anim=82 Then viable=1 
 If anim=83 Then viable=1
 If anim=91 Then viable=1
 If anim=95 Then viable=1
 If anim=96 Then viable=1
 If anim=100 Then viable=1
 ;additional checks
 If pJob(cyc)=0 And pOutTim(cyc)=0 Then viable=0
 If pOldAnim(cyc)=84 Then viable=0
 If anim=13 And runBounceTim(charRunAttack(pChar(cyc)))>0 And pAnimTim(cyc)>10 Then viable=0
 If anim=14 And bigBounceTim(charBigAttack(pChar(cyc)))>0 And pAnimTim(cyc)>10 Then viable=0
 Return viable
End Function

;STOMP VIABILITY
Function StompViable(cyc)
 viable=0 : anim=pAnim(cyc)
 If anim=22 Then viable=1
 If anim=23 Then viable=1
 If anim=40 Then viable=1
 If anim=41 Then viable=1
 If anim=42 Then viable=1
 If anim=43 Then viable=1
 If anim=78 Then viable=1
 If anim=90 And pAnimTim(cyc)=>28 And pAnimTim(cyc)=<1000 Then viable=1
 If anim=40 And pPinner(cyc)>0 And pAnim(pPinner(cyc))=90 Then viable=0
 Return viable
End Function

;PIN VIABILITY
Function PinViable(cyc)
 viable=0 : anim=pAnim(cyc)
 If anim=22 And pDT(cyc)>0 Then viable=1
 If anim=23 And pDT(cyc)>0 Then viable=1
 If anim=40 Then viable=1
 If anim=41 Then viable=1
 If pPinning(pTouched(cyc))=cyc Then viable=0
 Return viable
End Function

;STATUE VIABLE
Function StatueViable(cyc)
 viable=1
 If pAnim(cyc)=3 Then viable=0
 If pAnim(cyc)=40 Then viable=0
 If pAnim(cyc)=41 Then viable=0
 If pAnim(cyc)=63 Then viable=0
 If pAnim(cyc)=66 Then viable=0
 If pAnim(cyc)=72 Then viable=0
 If pAnim(cyc)=80 Then viable=0
 If pAnim(cyc)=84 Then viable=0
 If pAnim(cyc)=90 Then viable=0
 If pAnim(cyc)=95 Then viable=0
 If pAnim(cyc)=101 Then viable=0
 If pAnim(cyc)=>110 Then viable=0
 If pAnim(cyc)=>500 Then viable=0
 Return viable
End Function