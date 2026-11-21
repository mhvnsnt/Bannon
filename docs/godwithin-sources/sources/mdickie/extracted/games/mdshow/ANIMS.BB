;---------------------- MDICKIE SHOW ------------------------
;aaaaaaaaaaaaa ANIMATIONS aaaaaaaaaaaaaaaaaaaaaaaaaaa

;ROUTINES
Function Anims(cyc)
 
 ;null
 If pAnim(cyc)=0
  pExcusedWorld(cyc)=0 : pExcusedEdge(cyc)=0
  pExcusedPlays(cyc)=0 : pExcusedItems(cyc)=0
  pGrappling(cyc)=0 : pProjection(cyc)=0
  ;burn hands!
  randy=Rnd(0,300)
  If pHolding(cyc)>0 And weapBurning(pHolding(cyc))=1 And randy=0
   PlaySound sBurn : PlaySound sPain(Rnd(1,3)) : pHealth(cyc)=pHealth(cyc)-1
   pAnim(cyc)=21 : pAnimTim(cyc)=-1 : DropWeapon(cyc,0)
   pScarred(cyc,10)=pScarred(cyc,10)+1
   If pScarred(cyc,10)>4 Then pScarred(cyc,10)=4
   EntityTexture pLimb(cyc,10),tScar(pScarred(cyc,10)),0,2
  EndIf
 EndIf
 ;stand delay
 If pAnim(cyc)=1
  pReady(cyc)=0 : pState(cyc)=-1
  If pAnimTim(cyc)=0 Then Animate p(cyc),1,1,Seq(1),10
  If pAnimTim(cyc)=>10 Then Revert(cyc)
 EndIf
 ;sit down
 If pAnim(cyc)=2
  pStepTim(cyc)=0
  pReady(cyc)=0 : pState(cyc)=-1 : pExcusedItems(cyc)=1 : pYA#(cyc)=iA#(pSitting(cyc))
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,0.5,Seq(55),10
  If pAnimTim(cyc)=<8
   MoveEntity p(cyc),0,0,-1.65
   pX#(cyc)=EntityX(p(cyc)) : pZ#(cyc)=EntityZ(p(cyc))
  EndIf
  If pAnimTim(cyc)=>10 Then pAnim(cyc)=3 : pAnimTim(cyc)=0
 EndIf
 ;sitting
 If pAnim(cyc)=3
  pStepTim(cyc)=0
  pReady(cyc)=0 : pExcusedItems(cyc)=1 : pExcusedEdge(cyc)=1
  If matchstate=2 Then pState(cyc)=pGesture(cyc) Else pState(cyc)=50
  If matchstate=>3 And cTaunt(cyc)=1 Then pState(cyc)=51
  pX#(cyc)=iX#(pSitting(cyc)) : pZ#(cyc)=iZ#(pSitting(cyc))
  pY#(cyc)=iY#(pSitting(cyc)) : pYA#(cyc)=iA#(pSitting(cyc))
  If iCarrier(pSitting(cyc))>0 Then pY#(cyc)=pY#(cyc)+iCarryY#(iType(pSitting(cyc)),iState(pSitting(cyc)))
  If pAnimTim(cyc)=>15 And DirPressed(cyc)=1 And matchstate=>3 Then pAnim(cyc)=4 : pAnimTim(cyc)=0
  If pAnimTim(cyc)>5 And iBurning(pSitting(cyc))=1 And matchstate=>3 ;burn arse!
   PlaySound sBurn : PlaySound sPain(Rnd(1,3)) : pHealth(cyc)=pHealth(cyc)-1
   pAnim(cyc)=4 : pAnimTim(cyc)=0
  EndIf
  If iState(pSitting(cyc))=1 And matchstate=>3 Then pAnim(cyc)=21 : pAnimTim(cyc)=0
  If pAnimTim(cyc)>50 And matchstate=1 And enterer=cyc Then pOut(cyc)=1 : enterer=enterer+1 : pAtt(cyc)=2
 EndIf
 ;sit up
 If pAnim(cyc)=4
  pReady(cyc)=0 : pState(cyc)=-1 : pExcusedItems(cyc)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,0.5,Seq(2),10
  If pAnimTim(cyc)=<8
   MoveEntity p(cyc),0,0,1.7
   pX#(cyc)=EntityX(p(cyc)) : pZ#(cyc)=EntityZ(p(cyc))
  EndIf
  If pAnimTim(cyc)=>10 Then Revert(cyc) ;pAnim(cyc)=1 : pAnimTim(cyc)=0
 EndIf
 ;////////////////// ATTACKS //////////////////////////////////
 ;punch
 If pAnim(cyc)=10
  pReady(cyc)=0 : pState(cyc)=-1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,3.5,Seq(6),5
  If pAnimTim(cyc)>5 And pAnimTim(cyc)<10 Then MoveEntity p(cyc),0,0,0.3
  pX#(cyc)=EntityX(p(cyc)) : pZ#(cyc)=EntityZ(p(cyc))
  If pAnimTim(cyc)=4 And pHolding(cyc)>0 Then ProduceSound(sSwing,22000,0)
  If pAnimTim(cyc)=4 And pHolding(cyc)=0 Then ProduceSound(sSwing,22000,0.4)
  If pAnimTim(cyc)=10
   sting=1
   For v=1 To no_plays
    If AttackViable(v)=1
	 If InRange(cyc,v,2,4)=1 And sting=1
	  ProduceSound(sHit(Rnd(1,2)),11000,1) : PlaySound sPain(Rnd(1,2))
	  pAnim(v)=20 : pAnimTim(v)=0 : sting=0
	  If pControl(v)=0 Or optAutoFoc=1 Then pFoc(v)=cyc
	  pHealth(v)=pHealth(v)-Rnd(0,pStr(cyc)) : pHP(v)=pHP(v)-Rnd(0,pStr(cyc)) : pDT(v)=200-pHealth(v)
	  pHeat(cyc)=pHeat(cyc)+Rnd(1,3) : pHeat(v)=pHeat(v)+Rnd(-1,1)
	  pTouched(v)=cyc : Blade(v,25)
	  randy=Rnd(0,5)
	  If randy=0 Then pDazeTim(v)=Rnd(50,250)
	  WeaponImpact(cyc,v) : Spurt(pX#(v),pY#(v)+25,pZ#(v),Rnd(0,1))
	 EndIf
	EndIf
   Next
  EndIf
  If pAnimTim(cyc)=>20 Then Revert(cyc)
 EndIf
 ;kick
 If pAnim(cyc)=11
  pReady(cyc)=0 : pState(cyc)=-1 : move=charKick(pChar(cyc))
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,kickSpeed#(move),Seq(8),5
  If pAnimTim(cyc)=kickImpactTim(move)/2 Then ProduceSound(sSwing,22000,0.4)
  If pAnimTim(cyc)>10 And pAnimTim(cyc)<15 Then MoveEntity p(cyc),0,0,0.4
  pX#(cyc)=EntityX(p(cyc)) : pZ#(cyc)=EntityZ(p(cyc))
  If pAnimTim(cyc)=kickImpactTim(move)
   sting=1
   For v=1 To no_plays
    If AttackViable(v)=1
	 If InRange(cyc,v,2,4)=1 And sting=1
	  ProduceSound(sHit(3),11000,1) : PlaySound sPain(Rnd(1,3))
	  pAnim(v)=21 : pAnimTim(v)=0 : sting=0
	  If pControl(v)=0 Or optAutoFoc=1 Then pFoc(v)=cyc
	  pHealth(v)=pHealth(v)-Rnd(1,pStr(cyc)) : pHP(v)=pHP(v)-Rnd(1,pStr(cyc))
	  pHeat(cyc)=pHeat(cyc)+Rnd(1,3) : pHeat(v)=pHeat(v)-Rnd(0,1)
	  pTouched(v)=cyc : pDT(v)=200-pHealth(v)
	  If kickStyle(move)=1 Then WeaponImpact(cyc,v)
	 EndIf
	EndIf
   Next
  EndIf
  If pAnimTim(cyc)=>kickDuration(move) Then Revert(cyc)
 EndIf
 ;stomp
 If pAnim(cyc)=12
  pReady(cyc)=0 : pState(cyc)=-1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,3,Seq(16),5
  If pAnimTim(cyc)=10
   sting=1
   For v=1 To no_plays
    If StompViable(v)=1
	 If InRange(cyc,v,2,3)=1 And sting=1
	  ProduceSound(sHit(3),11000,1) : PlaySound sPain(Rnd(1,3))
	  sting=0
	  StompedAnims(v)
	  pHealth(v)=pHealth(v)-Rnd(0,1) : pDT(v)=pDT(v)-5 : pTouched(v)=cyc
	  pHeat(v)=pHeat(v)-Rnd(-1,1)
	 EndIf
	EndIf
   Next
  EndIf
  If pAnimTim(cyc)=11 Then pStepTim(cyc)=21
  If pAnimTim(cyc)=>20 Then Revert(cyc)
 EndIf
 ;running attack
 If pAnim(cyc)=13
  pReady(cyc)=0 : pState(cyc)=-1 : move=charRunAttack(pChar(cyc))
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,runSpeed#(move),Seq(19),5
  If pAnimTim(cyc)<runTravelTim(move) Then MoveEntity p(cyc),0,0,runTravel#(move)
  pX#(cyc)=EntityX(p(cyc)) : pZ#(cyc)=EntityZ(p(cyc))
  If pAnimTim(cyc)=runImpactTim(move)/2 Then ProduceSound(sSwing,22000,0)
  If pAnimTim(cyc)=runImpactTim(move)
   sting=1
   For v=1 To no_plays
    If AttackViable(v)=1
	 If InRange(cyc,v,3,runRange(move))=1 And sting=1
	  ProduceSound(sHit(5),11000,1) : PlaySound sPain(Rnd(1,3))
	  pAnim(v)=24 : pAnimTim(v)=0 : sting=0
	  If pControl(v)=0 Or optAutoFoc=1 Then pFoc(v)=cyc
	  pHealth(v)=pHealth(v)-pStr(cyc) : pHP(v)=pHP(v)-(pStr(cyc)*4) : pDT(v)=250-pHealth(v)
	  pHeat(cyc)=pHeat(cyc)+5 : pHeat(v)=pHeat(v)-Rnd(0,1)
	  pTouched(v)=cyc : Blade(v,10) : Pop(cyc,Rnd(2,7),0)
	  Spurt(pX#(v),pY#(v)+25,pZ#(v),Rnd(0,1))
	  If runStyle(move)=1 Then WeaponImpact(cyc,v)
	 EndIf
	EndIf
   Next
  EndIf
  If pAnimTim(cyc)=runDuration(move)/2 Then pStepTim(cyc)=30
  If pAnimTim(cyc)=>runDuration(move) Then Revert(cyc)
 EndIf
 ;big attack
 If pAnim(cyc)=14
  pReady(cyc)=0 : pState(cyc)=-1 : move=charBigAttack(pChar(cyc))
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,bigSpeed#(move),Seq(37),5
  If pAnimTim(cyc)>10 And pAnimTim(cyc)<25 Then MoveEntity p(cyc),0,0,bigTravel#(move)
  pX#(cyc)=EntityX(p(cyc)) : pZ#(cyc)=EntityZ(p(cyc))
  If pAnimTim(cyc)=(bigImpactTim(move)/2) Then ProduceSound(sSwing,22000,0)
  If pAnimTim(cyc)=bigImpactTim(move)
   sting=1
   For v=1 To no_plays
    If AttackViable(v)=1
	 If InRange(cyc,v,2,bigRange(move))=1 And sting=1
	  ProduceSound(sHit(5),11000,1) : PlaySound sPain(Rnd(2,3))
	  pAnim(v)=24 : pAnimTim(v)=0 : sting=0
	  If pControl(v)=0 Or optAutoFoc=1 Then pFoc(v)=cyc
	  pHealth(v)=pHealth(v)-pStr(cyc) : pHP(v)=pHP(v)-(pStr(cyc)*3) : pDT(v)=250-pHealth(v)
	  pHeat(cyc)=pHeat(cyc)+Rnd(2,5) : pHeat(v)=pHeat(v)-Rnd(0,1)
	  Spurt(pX#(v),pY#(v)+25,pZ#(v),Rnd(0,1))
	  If bigStyle(move)=1 Then WeaponImpact(cyc,v)
	  randy=Rnd(0,3)
	  If randy=0 Then pDazeTim(v)=Rnd(50,250)
	  pTouched(v)=cyc : Blade(v,10) : Pop(cyc,Rnd(2,7),0)
	 EndIf
	EndIf
   Next
  EndIf
  If pAnimTim(cyc)=>bigDuration(move) Then Revert(cyc)
 EndIf
 ;flying attack
 If pAnim(cyc)=15
  pReady(cyc)=0 : pState(cyc)=-1 : pExcusedEdge(cyc)=1 : move=charFlyAttack(pChar(cyc))
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,flySpeed#(move),Seq(38),5 : pFlight#(cyc)=2.5 : PlaySound sSwing
  If cRun(cyc)=1 And pFlySpeed#(cyc)=0.75 Then flyer#=pFlySpeed#(cyc)*2 Else flyer#=pFlySpeed#(cyc)
  If flyer#<0.6 Then flyer#=0.6
  If flyer#>1.5 Then flyer#=1.5
  If (pAnimTim(cyc)>5 Or pRunUp(cyc)>1) And pAnimTim(cyc)<38 Then MoveEntity p(cyc),0,0,flyer#
  pX#(cyc)=EntityX(p(cyc)) : pZ#(cyc)=EntityZ(p(cyc))
  If pAnimTim(cyc)>10
   If pZ#(cyc)>65 And pX#(cyc)>-115 And pX#(cyc)<115 Then pGround#(cyc)=wStage# Else pGround#(cyc)=wGround#
  EndIf
  If pAnimTim(cyc)>5
   If pFlight#(cyc)>-3 Then pFlight#(cyc)=pFlight#(cyc)-0.25
   If pY#(cyc)>pGround#(cyc) Then pY#(cyc)=pY#(cyc)+pFlight#(cyc)
   If pY#(cyc)<pGround#(cyc) Then pY#(cyc)=pGround#(cyc) : pFlight#(cyc)=0 : PlaySound sImpact3 : PlaySound sStep2
  EndIf
  If pAnimTim(cyc)=28
   For v=1 To no_plays
    If AttackViable(v)=1
	 If InRange(cyc,v,3,flyRange(move))=1
	  ProduceSound(sHit(5),11000,1) : PlaySound sPain(Rnd(2,3))
	  pAnim(v)=24 : pAnimTim(v)=0 : sting=0
	  If pControl(v)=0 Or optAutoFoc=1 Then pFoc(v)=cyc
	  pHealth(v)=pHealth(v)-pStr(cyc) : pHP(v)=pHP(v)-(pStr(cyc)*4) : pDT(v)=250-pHealth(v)
	  pHeat(cyc)=pHeat(cyc)+6 : pHeat(v)=pHeat(v)-Rnd(0,2)
	  pTouched(v)=cyc : Blade(v,10) : Pop(cyc,Rnd(2,7),0)
	  randy=Rnd(0,3)
	  If randy=0 Then pDazeTim(v)=Rnd(50,250)
	  WeaponImpact(cyc,v) : Spurt(pX#(v),pY#(v)+25,pZ#(v),Rnd(0,1))
	  randy=Rnd(0,pAgl(cyc)*2)
	  If randy=0 Then pHP(cyc)=0
	 EndIf
	EndIf
   Next
  EndIf
  If pAnimTim(cyc)=33 Then Smash(cyc,pX#(cyc),pZ#(cyc))
  If pHP(cyc)<1 Then pY#(cyc)=pGround#(cyc) : pAnimTim(cyc)=100
  If pAnimTim(cyc)=>55 Then Revert(cyc)
 EndIf
 ;crush
 If pAnim(cyc)=16
  pReady(cyc)=0 : pState(cyc)=-1 : move=charCrush(pChar(cyc))
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,crushSpeed#(move),Seq(39),5
  If pAnimTim(cyc)=5 Then ProduceSound(sSwing,22000,0)
  If pAnimTim(cyc)=crushImpactTim(move)
   PlaySound sImpact3
   sting=1
   For v=1 To no_plays
    If StompViable(v)=1
	 If InRange(cyc,v,3,4)=1 And sting=1
	  ProduceSound(sHit(3),11000,1) : PlaySound sPain(3)
	  pTouched(v)=cyc : sting=0 : Pop(cyc,Rnd(2,7),0)
	  StompedAnims(v)
	  pHealth(v)=pHealth(v)-1 : pDT(v)=pDT(v)-10
	  pHeat(v)=pHeat(v)-Rnd(0,1) : Scar(v,1)
	  If crushStyle(move)=1 Then WeaponImpact(cyc,v)
	 EndIf
	EndIf
   Next
   If sting=1 And crushStyle(move)=0 Then Smash(cyc,pX#(cyc),pZ#(cyc)) : pHP(cyc)=pHP(cyc)-1
  EndIf
  If pHP(cyc)<1 Then pAnimTim(cyc)=100
  If pAnimTim(cyc)=>crushDuration(move) Then Revert(cyc)
 EndIf
 ;hurt face
 If pAnim(cyc)=20
  pReady(cyc)=0 : pState(cyc)=-1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,Rnd(1.5,3.5),Seq(7),10
  If pAnimTim(cyc)<5 And pSitting(cyc)=0 Then MoveEntity p(cyc),0,0,-0.5
  pX#(cyc)=EntityX(p(cyc)) : pZ#(cyc)=EntityZ(p(cyc))
  randy=Rnd(0,350)
  If optDiff=3 And pControl(cyc)=0 Then randy=Rnd(0,200)
  If optDiff=4 And pControl(cyc)=0 Then randy=Rnd(0,100)
  If optDiff=5 And pControl(cyc)=0 Then randy=Rnd(0,75)
  If pSpecial(v)>0 Then randy=Rnd(0,50)
  If randy=0 And pAnimTim(cyc)>5 Then pAnimTim(cyc)=100
  If pHP(cyc)<1 Then pAnimTim(cyc)=100
  If pAnimTim(cyc)=>20 Then Revert(cyc)
  LoseGrapple(cyc) : DropItem(cyc)
  If pSitting(cyc)>0
   If iType(pSitting(cyc))<>2 Then pAnim(cyc)=Rnd(32,33) : pAnimTim(cyc)=0 : pGround#(cyc)=iY#(pSitting(cyc))
   pHP(cyc)=0 : pSitting(cyc)=0
  EndIf
 EndIf
 ;hurt body
 If pAnim(cyc)=21
  pReady(cyc)=0 : pState(cyc)=-1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,Rnd(1.0,3.0),Seq(12),10
  If pAnimTim(cyc)<5 And pSitting(cyc)=0 Then MoveEntity p(cyc),0,0,-0.6
  pX#(cyc)=EntityX(p(cyc)) : pZ#(cyc)=EntityZ(p(cyc))
  randy=Rnd(0,350)
  If optDiff=3 And pControl(cyc)=0 Then randy=Rnd(0,200)
  If optDiff=4 And pControl(cyc)=0 Then randy=Rnd(0,100)
  If optDiff=5 And pControl(cyc)=0 Then randy=Rnd(0,75)
  If pSpecial(v)>0 Then randy=Rnd(0,50)
  If randy=0 And pAnimTim(cyc)>5 Then pAnimTim(cyc)=100
  If pHP(cyc)<1 Then pAnimTim(cyc)=100
  If pAnimTim(cyc)=>25 Then Revert(cyc)
  LoseGrapple(cyc) : DropItem(cyc)
  If pSitting(cyc)>0
   If iType(pSitting(cyc))<>2 Then pAnim(cyc)=Rnd(32,33) : pAnimTim(cyc)=0 : pGround#(cyc)=iY#(pSitting(cyc))
   pHP(cyc)=0 : pSitting(cyc)=0
  EndIf
 EndIf
 ;hurt lying on back
 If pAnim(cyc)=22
  pReady(cyc)=0 : pState(cyc)=-1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,Rnd(1.0,3.0),Seq(17),5
  randy=Rnd(0,150)
  If randy=0 Then pAnimTim(cyc)=pAnimTim(cyc)+5
  If pAnimTim(cyc)=>25 Or pDT(cyc)=<0 Then pAnim(cyc)=40 : pAnimTim(cyc)=20
 EndIf
 ;hurt lying on front
 If pAnim(cyc)=23
  pReady(cyc)=0 : pState(cyc)=-1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,Rnd(1.0,3.0),Seq(18),5
  randy=Rnd(0,300)
  If randy=0 And pAnimTim(cyc)>5 Then pAnimTim(cyc)=100
  If pAnimTim(cyc)=>25 Or pDT(cyc)=<0 Then pAnim(cyc)=41 : pAnimTim(cyc)=20
 EndIf
 ;hurt big
 If pAnim(cyc)=24
  pReady(cyc)=0 : pState(cyc)=-1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.5,Seq(7),10
  If pAnimTim(cyc)<10 And pSitting(cyc)=0 Then MoveEntity p(cyc),0,0,-0.8
  pX#(cyc)=EntityX(p(cyc)) : pZ#(cyc)=EntityZ(p(cyc))
  randy=Rnd(0,450)
  If optDiff=3 And pControl(cyc)=0 Then randy=Rnd(0,300)
  If optDiff=4 And pControl(cyc)=0 Then randy=Rnd(0,200)
  If optDiff=5 And pControl(cyc)=0 Then randy=Rnd(0,100)
  If pSpecial(v)>0 Then randy=Rnd(0,50)
  If randy=0 And pAnimTim(cyc)>5 Then pAnimTim(cyc)=100
  If pHP(cyc)<1 Then pAnimTim(cyc)=100
  If pAnimTim(cyc)=>25 Then Revert(cyc)
  LoseGrapple(cyc) : DropItem(cyc)
  If pSitting(cyc)>0
   If iType(pSitting(cyc))<>2 Then pAnim(cyc)=Rnd(32,33) : pAnimTim(cyc)=0 : pGround#(cyc)=iY#(pSitting(cyc))
   pHP(cyc)=0 : pSitting(cyc)=0
  EndIf
 EndIf
 ;fall onto back
 If pAnim(cyc)=30
  pReady(cyc)=0 : pState(cyc)=-1 : pExcusedItems(cyc)=1 : FallOff(cyc)
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1,Seq(9),5 : pTemp(cyc)=pSitting(cyc)
  If pAnimTim(cyc)<25 And pTemp(cyc)=0 Then MoveEntity p(cyc),0,0,-0.5
  pX#(cyc)=EntityX(p(cyc)) : pZ#(cyc)=EntityZ(p(cyc))
  If pAnimTim(cyc)=>36 Then pAnim(cyc)=40 : pAnimTim(cyc)=0
  If pAnimTim(cyc)=15 Then PlaySound sFall : Smash(cyc,pX#(cyc),pZ#(cyc)) : Scar(cyc,1)
  LoseGrapple(cyc) : DropItem(cyc)
  If pSitting(cyc)>0
   If iType(pSitting(cyc))<>2 Then pAnim(cyc)=Rnd(32,33) : pAnimTim(cyc)=0 : pGround#(cyc)=iY#(pSitting(cyc))
   pHP(cyc)=0 : pSitting(cyc)=0
  EndIf
 EndIf
 ;fall onto front
 If pAnim(cyc)=31
  pReady(cyc)=0 : pState(cyc)=-1 : pExcusedItems(cyc)=1 : FallOff(cyc)
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1,Seq(13),5 : pTemp(cyc)=pSitting(cyc)
  If pAnimTim(cyc)<25 And pTemp(cyc)=0 Then MoveEntity p(cyc),0,0,-0.5
  pX#(cyc)=EntityX(p(cyc)) : pZ#(cyc)=EntityZ(p(cyc))
  If pAnimTim(cyc)=>35 Then pAnim(cyc)=41 : pAnimTim(cyc)=0
  If pAnimTim(cyc)=15 Then PlaySound sFall : Smash(cyc,pX#(cyc),pZ#(cyc)) : Scar(cyc,1)
  LoseGrapple(cyc) : DropItem(cyc)
  If pSitting(cyc)>0
   If iType(pSitting(cyc))<>2 Then pAnim(cyc)=Rnd(32,33) : pAnimTim(cyc)=0 : pGround#(cyc)=iY#(pSitting(cyc))
   pHP(cyc)=0 : pSitting(cyc)=0
  EndIf
 EndIf
 ;fall onto back down to the floor
 If pAnim(cyc)=32
  pReady(cyc)=0 : pState(cyc)=-1 : pExcusedItems(cyc)=1 : pExcusedEdge(cyc)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,0.8,Seq(9),5 : PlaySound sPain(4)
  If pAnimTim(cyc)=10 Then Pop(cyc,Rnd(2,9),0)
  If pAnimTim(cyc)<35 And pSitting(cyc)=0 Then MoveEntity p(cyc),0,0,-0.6
  pX#(cyc)=EntityX(p(cyc)) : pZ#(cyc)=EntityZ(p(cyc))
  If pAnimTim(cyc)>10 And pY#(cyc)>pGround#(cyc) Then pY#(cyc)=pY#(cyc)-1.1
  If pAnimTim(cyc)=>40
   pY#(cyc)=pGround#(cyc)
   If pZ#(cyc)<68 And pZ#(cyc)>58 Then pZ#(cyc)=58
   pAnim(cyc)=40 : pAnimTim(cyc)=0
  EndIf
  If pY#(cyc)=>(pGround#(cyc)+6)-0.55 And pY#(cyc)=<(pGround#(cyc)+6)+0.55
   PlaySound sFall : Smash(cyc,pX#(cyc),pZ#(cyc)) : Scar(cyc,3) : Injure(cyc,10)
   pY#(cyc)=pGround#(cyc) : pHealth(cyc)=pHealth(cyc)-3 : pDT(cyc)=pDT(cyc)+50
   pHeat(cyc)=pHeat(cyc)-1
  EndIf
  If pZ#(cyc)<68 And pGround#(cyc)=wStage# Then pZ#(cyc)=68
  LoseGrapple(cyc) : DropItem(cyc)
 EndIf
 ;fall onto front down to floor
 If pAnim(cyc)=33
  pReady(cyc)=0 : pState(cyc)=-1 : pExcusedItems(cyc)=1 : pExcusedEdge(cyc)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,0.8,Seq(13),5 : PlaySound sPain(4)
  If pAnimTim(cyc)=10 Then Pop(cyc,Rnd(2,9),0)
  If pAnimTim(cyc)<30 And pSitting(cyc)=0 Then MoveEntity p(cyc),0,0,-0.7
  pX#(cyc)=EntityX(p(cyc)) : pZ#(cyc)=EntityZ(p(cyc))
  If pAnimTim(cyc)>10 And pY#(cyc)>pGround#(cyc) Then pY#(cyc)=pY#(cyc)-1.5
  If pAnimTim(cyc)=>40
   pY#(cyc)=pGround#(cyc)
   If pZ#(cyc)<68 And pZ#(cyc)>58 Then pZ#(cyc)=58
   pAnim(cyc)=41 : pAnimTim(cyc)=0
  EndIf
  If pY#(cyc)=>(pGround#(cyc)+6)-0.7 And pY#(cyc)=<(pGround#(cyc)+6)+0.7
   PlaySound sFall : Smash(cyc,pX#(cyc),pZ#(cyc)) : Scar(cyc,3) : Injure(cyc,10)
   pY#(cyc)=pGround#(cyc) : pHealth(cyc)=pHealth(cyc)-3 : pDT(cyc)=pDT(cyc)+50
   pHeat(cyc)=pHeat(cyc)-1
  EndIf
  If pZ#(cyc)<68 And pGround#(cyc)=wStage# Then pZ#(cyc)=68
  LoseGrapple(cyc) : DropItem(cyc)
 EndIf
 ;lying on back
 If pAnim(cyc)=40
  pReady(cyc)=0 : pState(cyc)=10
  If pAnimTim(cyc)>5
   randy=Rnd(0,200)
   If randy=0 Then pDT(cyc)=pDT(cyc)-200
   If pDT(cyc)=<0 And (ActionPressed(cyc)=1 Or pControl(cyc)=0) Then pAnim(cyc)=50 : pAnimTim(cyc)=0
  EndIf
  If pAnimTim(cyc)>10 And pDT(cyc)=<100
   If DirPressed(cyc)=1 Then pAnim(cyc)=42 : pAnimTim(cyc)=0
  EndIf
 EndIf
 ;lying on front
 If pAnim(cyc)=41
  pReady(cyc)=0 : pState(cyc)=11 : pExcusedItems(cyc)=0 : pFriction(cyc)=0
  If pAnimTim(cyc)>5
   randy=Rnd(0,200)
   If randy=0 Then pDT(cyc)=pDT(cyc)-200
   If pDT(cyc)=<0 And (ActionPressed(cyc)=1 Or pControl(cyc)=0) Then pAnim(cyc)=51 : pAnimTim(cyc)=0
  EndIf
  ;crawl
  If pAnimTim(cyc)>10 And pDT(cyc)=<100 ;And BeingChecked(cyc)=0
   crawler#=Rnd(0.05,0.35)
   If cLeft(cyc)=1 Then pX#(cyc)=pX#(cyc)-crawler# : pTA#(cyc)=270
   If cRight(cyc)=1 Then pX#(cyc)=pX#(cyc)+crawler# : pTA#(cyc)=90 
   If cUp(cyc)=1 Then pZ#(cyc)=pZ#(cyc)+crawler# : pTA#(cyc)=180
   If cDown(cyc)=1 Then pZ#(cyc)=pZ#(cyc)-crawler# : pTA#(cyc)=0
   If cLeft(cyc)=1 And cUp(cyc)=1 Then pTA#(cyc)=225
   If cRight(cyc)=1 And cUp(cyc)=1 Then pTA#(cyc)=135 
   If cLeft(cyc)=1 And cDown(cyc)=1 Then pTA#(cyc)=315
   If cRight(cyc)=1 And cDown(cyc)=1 Then pTA#(cyc)=45
   If DirPressed(cyc)=1
    pStepTim(cyc)=pStepTim(cyc)+2 : pState(cyc)=12    
    If pYA#(cyc)<>pTA#(cyc) Then pYA#(cyc)=pYA#(cyc)+BestRoute(pYA#(cyc),pTA#(cyc),2)
    pYA#(cyc)=CleanAngle#(pYA#(cyc))
    If pYA#(cyc)>360 Then pYA#(cyc)=0
    If pYA#(cyc)<0 Then pYA#(cyc)=360
    If pYA#(cyc)>pTA#(cyc)-4 And pYA#(cyc)<pTA#(cyc)+4 Then pYA#(cyc)=pTA#(cyc)
   EndIf
  EndIf
 EndIf
 ;roll onto front
 If pAnim(cyc)=42
  pReady(cyc)=0 : pState(cyc)=-1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2,Seq(31),5
  ;If pAnimTim(cyc)<25 Then MoveEntity p(cyc),0,0,-0.5
  ;pX#(cyc)=EntityX(p(cyc)) : pZ#(cyc)=EntityZ(p(cyc))
  If pAnimTim(cyc)=>25 Then pAnim(cyc)=41 : pAnimTim(cyc)=0
  If pAnimTim(cyc)=6 Then PlaySound sShuffle
 EndIf
 ;getup off back
 If pAnim(cyc)=50
  pReady(cyc)=0 : pState(cyc)=-1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1,Seq(11),5
  If pAnimTim(cyc)=10 Then PlaySound sShuffle
  If pAnimTim(cyc)=35 Then PlaySound sStep1
  If pAnimTim(cyc)=>40
   Revert(cyc) : pHP(cyc)=Rnd(1,20)
   randy=Rnd(0,2)
   If randy=0 Then pDazeTim(v)=Rnd(50,250)
  EndIf
 EndIf
 ;getup off front
 If pAnim(cyc)=51
  pReady(cyc)=0 : pState(cyc)=-1
  If pAnimTim(cyc)=0 Then pYA#(cyc)=pYA#(cyc)+180 : Animate p(cyc),3,1,Seq(15),0
  If pAnimTim(cyc)=10 Then PlaySound sShuffle
  If pAnimTim(cyc)=35 Then PlaySound sStep1
  If pAnimTim(cyc)=>57
   Revert(cyc) : pHP(cyc)=Rnd(1,20)
   randy=Rnd(0,2)
   If randy=0 Then pDazeTim(v)=Rnd(50,250)
  EndIf
 EndIf
 ;climb up
 If pAnim(cyc)=60
  pReady(cyc)=0 : pExcusedWorld(cyc)=1 : pExcusedPlays(cyc)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1,Seq(4),10
  If pAnimTim(cyc)=>25 And pAnimTim(cyc)=<40 Then MoveEntity p(cyc),0,0,0.8
  If pAnimTim(cyc)=>15 And pAnimTim(cyc)=<35 Then pY#(cyc)=pY#(cyc)+1.4
  pX#(cyc)=EntityX(p(cyc)) : pZ#(cyc)=EntityZ(p(cyc))
  If pAnimTim(cyc)=>47 Then pY#(cyc)=wStage# : Revert(cyc) : DropItem(cyc)
  If pAnimTim(cyc)=40 Then PlaySound sStep1
  ;position item
  If pCarrying(cyc)>0
   v=pCarrying(cyc)
   PositionEntity i(v),pX#(cyc),pY#(cyc),pZ#(cyc)
   RotateEntity i(v),0,pYA#(cyc),0
   MoveEntity i(v),0,0,(iDimZ#(iType(v))+3)
   iX#(v)=EntityX(i(v)) : iZ#(v)=EntityZ(i(v)) : iA#(v)=EntityYaw(i(v))
   iY#(v)=pY#(cyc)+iCarryY#(iType(v),iState(v)) : iA#(v)=iA#(v)+iCarryA#(iType(v),iState(v))
   If pAnimTim(cyc)=<25 Then iY#(v)=wStage# : iZ#(v)=69
  EndIf
 EndIf
 ;climb down
 If pAnim(cyc)=61
  pReady(cyc)=0 : pExcusedWorld(cyc)=1 : pExcusedPlays(cyc)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1,Seq(5),5
  If pAnimTim(cyc)=>5 And pAnimTim(cyc)=<33 Then MoveEntity p(cyc),0,0,0.6
  If pAnimTim(cyc)=>23 And pAnimTim(cyc)=<38 And pY#(cyc)>wGround# Then pY#(cyc)=pY#(cyc)-1.7
  pX#(cyc)=EntityX(p(cyc)) : pZ#(cyc)=EntityZ(p(cyc))
  If pAnimTim(cyc)=>45 Then pY#(cyc)=wGround# : Revert(cyc)
  If pAnimTim(cyc)=38
   PlaySound sImpact3 : PlaySound sStep2 : Smash(cyc,pX#(cyc),pZ#(cyc)) : DropItem(cyc)
   randy=Rnd(0,pAgl(cyc)*2)
   If randy=0 Then pHP(cyc)=pHP(cyc)-1
  EndIf
  If pHP(cyc)<1 Then pAnimTim(cyc)=100 : pY#(cyc)=wGround#
  ;position item
  If pCarrying(cyc)>0
   v=pCarrying(cyc)
   PositionEntity i(v),pX#(cyc),pY#(cyc),pZ#(cyc)
   RotateEntity i(v),0,pYA#(cyc),0
   MoveEntity i(v),0,0,(iDimZ#(iType(v))+5)
   iX#(v)=EntityX(i(v)) : iZ#(v)=EntityZ(i(v)) : iA#(v)=EntityYaw(i(v))
   iY#(v)=pY#(cyc)+iCarryY#(iType(v),iState(v)) : iA#(v)=iA#(v)+iCarryA#(iType(v),iState(v))
  EndIf
 EndIf
 ;climb onto item
 If pAnim(cyc)=62
  pReady(cyc)=0 : pExcusedItems(cyc)=1 : pExcusedPlays(cyc)=1 : v=pSitting(cyc)
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.2,Seq(52),10
  ;If pAnimTim(cyc)=>10 And pAnimTim(cyc)=<10+iDimZ#(iType(v)) Then MoveEntity p(cyc),0,0,1
  If pAnimTim(cyc)>5 
   If pY#(cyc)<iY#(v)+iClimbable#(iType(v)) Then pY#(cyc)=pY#(cyc)+(iClimbable#(iType(v))/10)
  EndIf
  pX#(cyc)=EntityX(p(cyc)) : pZ#(cyc)=EntityZ(p(cyc))
  If pAnimTim(cyc)>10
   If pX#(cyc)<iX#(v) Then pX#(cyc)=pX#(cyc)+0.35
   If pX#(cyc)>iX#(v) Then pX#(cyc)=pX#(cyc)-0.35
   If pZ#(cyc)<iZ#(v) Then pZ#(cyc)=pZ#(cyc)+0.35
   If pZ#(cyc)>iZ#(v) Then pZ#(cyc)=pZ#(cyc)-0.35
  EndIf
  If pAnimTim(cyc)=>43 Then pAnim(cyc)=63 : pAnimTim(cyc)=0 : pOldState(cyc)=-1
  If pAnimTim(cyc)=25 Then ProduceSound(sImpact1,22000,0)
  If pAnimTim(cyc)=30 Then PlaySound sShuffle
 EndIf
 ;STANDING ON ITEM
 If pAnim(cyc)=63
  pReady(cyc)=0 : pExcusedItems(cyc)=1 : pExcusedPlays(cyc)=1 ;: pExcusedWorld(cyc)=1
  v=pSitting(cyc)
  If pInjured(cyc)>0 Then pState(cyc)=4 Else pState(cyc)=0
  ;If iCarrier(v)>0 Then pX#(cyc)=iX#(v) : pZ#(cyc)=iZ#(v)
  pY#(cyc)=iY#(v)+iClimbable#(iType(v))
  ;facing
  If pAnimTim(cyc)>3
   If pFoc(cyc)>0
    PointEntity p(cyc),p(pFoc(cyc))
    pTA#(cyc)=CleanAngle#(EntityYaw(p(cyc)))
   EndIf
   If DirPressed(cyc)=1 
    pState(cyc)=1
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
    pYA#(cyc)=pYA#(cyc)+BestRoute(pYA#(cyc),pTA#(cyc),10)
    If DirPressed(cyc)=0 And (pYA#(cyc)<pTA#(cyc)-12 Or pYA#(cyc)>pTA#(cyc)+12) Then pState(cyc)=3
   EndIf
   If pYA#(cyc)>360 Then pYA#(cyc)=0
   If pYA#(cyc)<0 Then pYA#(cyc)=360
   If pYA#(cyc)>pTA#(cyc)-12 And pYA#(cyc)<pTA#(cyc)+12 Then pYA#(cyc)=pTA#(cyc)
  EndIf
  ;knocked off
  randy=Rnd(0,pAgl(cyc)*3)
  If iState(v)=1 Or pHP(cyc)=0 Or iCarrier(v)>0 Or pAnim(cyc)<>63 Or (randy=0 And pAnimTim(cyc)=1)
   pAnim(cyc)=Rnd(32,33) : pAnimTim(cyc)=-1 : pSitting(cyc)=0
   pGround#(cyc)=iY#(v) : pY#(cyc)=pY#(cyc)-4
  EndIf
  ;jump off
  If pJob(cyc)=1 Then randy=Rnd(0,100) Else randy=Rnd(0,10)
  If randy=0 And pControl(cyc)=0 Then cAttack(cyc)=1 ;CPU
  If pAnimTim(cyc)>10
   If cAttack(cyc)=1 Then pFlySpeed#(cyc)=iClimbable#(iType(v))/21 : pGround#(cyc)=iY#(v) : pAnim(cyc)=15 : pAnimTim(cyc)=-1 : pSitting(cyc)=0
   If DirPressed(cyc)=1 And pFriction(cyc)>25 Then pAnim(cyc)=64 : pAnimTim(cyc)=0 : pFriction(cyc)=0
  EndIf
 EndIf
 ;climb off item
 If pAnim(cyc)=64
  pReady(cyc)=0 : pExcusedItems(cyc)=1 : pExcusedPlays(cyc)=1 : v=pSitting(cyc)
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1,Seq(5),5
  If pAnimTim(cyc)>2 And pAnimTim(cyc)=<30 Then MoveEntity p(cyc),0,0,1
  faller#=(iClimbable#(iType(v))/17)
  If faller#<0.5 Then faller#=0.5
  If pAnimTim(cyc)>10 Then pY#(cyc)=pY#(cyc)-faller#
  pX#(cyc)=EntityX(p(cyc)) : pZ#(cyc)=EntityZ(p(cyc))
  If pY#(cyc)=<iY#(v)
   pY#(cyc)=iY#(v) : ProduceSound(sImpact2,22000,0.65) : Smash(cyc,pX#(cyc),pZ#(cyc)) : Revert(cyc)
   randy=Rnd(0,pAgl(cyc)*2)
   If randy=0 Then pHP(cyc)=pHP(cyc)-1
  EndIf
  If pAnimTim(cyc)>100 Then Revert(cyc)
 EndIf

 ;//////////////////////// ITEM INTERACTION ////////////////////////////
 ;pick up item from floor
 If pAnim(cyc)=70
  pReady(cyc)=0 : pState(cyc)=-1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2,Seq(27),5
  If pAnimTim(cyc)=17
   sting=1
   For v=1 To no_items
    If ItemInVicinity(cyc,v,30)=1 And sting=1 And iCarrier(v)=0 And iCarryY#(iType(v),iState(v))=>0 And (pLimbIntact(cyc,10)=1 Or pLimbIntact(cyc,11)=1)
     If ItemCollide(cyc,v,pX#(cyc),pZ#(cyc),2)=1
	  PlaySound sShuffle : sting=0
	  pCarrying(cyc)=v : iCarrier(v)=cyc
	  pAnim(cyc)=72 : pAnimTim(cyc)=0 : GetNewAtt(cyc)
	 EndIf
	EndIf
   Next
  EndIf
  If pAnimTim(cyc)=>40 Then Revert(cyc)
 EndIf
 ;pick up item standing
 If pAnim(cyc)=71
  pReady(cyc)=0 : pState(cyc)=-1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2,Seq(27),5
  If pAnimTim(cyc)=6
   sting=1
   For v=1 To no_items
    If ItemInVicinity(cyc,v,30)=1 And sting=1 And iCarrier(v)=0 And iCarryY#(iType(v),iState(v))=>0 And (pLimbIntact(cyc,10)=1 Or pLimbIntact(cyc,11)=1)
     If ItemCollide(cyc,v,pX#(cyc),pZ#(cyc),2)=1 
	  PlaySound sShuffle : sting=0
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
  ;movement
  If iState(v)=0 Then carrytim=1 Else carrytim=5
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
     If pYA#(cyc)<>pTA#(cyc) Then pYA#(cyc)=pYA#(cyc)+BestRoute(pYA#(cyc),pTA#(cyc),3)
     If pYA#(cyc)>360 Then pYA#(cyc)=0
     If pYA#(cyc)<0 Then pYA#(cyc)=360
     If pYA#(cyc)>pTA#(cyc)-6 And pYA#(cyc)<pTA#(cyc)+6 Then pYA#(cyc)=pTA#(cyc)
    EndIf
    ;climbing
    lockedout=0
	If matchtype=>3 And pEliminated(cyc)=1 Then lockedout=1
    If cUp(cyc)=1 And pY#(cyc)=wGround# And pX#(cyc)>-112 And pX#(cyc)<111 And pZ#(cyc)>55 And pZ#(cyc)<65 And lockedout=0
	 pFriction(cyc)=pFriction(cyc)+2 
	 If pFriction(cyc)>20 Then pYA#(cyc)=0 : pAnim(cyc)=60 : pAnimTim(cyc)=-1 : pState(cyc)=-1 : pFriction(cyc)=0
    EndIf
    If cDown(cyc)=1 And pY#(cyc)=wStage# And pX#(cyc)>-115 And pX#(cyc)<114 And pZ#(cyc)>63 And pZ#(cyc)<73 And optCage=0 And matchtype<>3
	 pFriction(cyc)=pFriction(cyc)+2 
	 If pFriction(cyc)>20 Then pYA#(cyc)=180 : pAnim(cyc)=61 : pAnimTim(cyc)=-1 : pState(cyc)=-1 : pFriction(cyc)=0
    EndIf
   EndIf
  EndIf
  ;position item
  PositionEntity i(v),pX#(cyc),pY#(cyc),pZ#(cyc)
  RotateEntity i(v),0,pYA#(cyc),0
  MoveEntity i(v),0,0,iCarryDepth#(iType(v))
  iX#(v)=EntityX(i(v)) : iZ#(v)=EntityZ(i(v)) : iA#(v)=EntityYaw(i(v))
  If iState(v)=0 And iType(v)<>10 Then iY#(v)=pY#(cyc)+iCarryY#(iType(v),iState(v)) : iA#(v)=iA#(v)+iCarryA#(iType(v),iState(v))
  If iState(v)=0 And iType(v)=10
   If iY#(v)<(pY#(cyc)+iCarryY#(iType(v),iState(v))) Then iY#(v)=iY#(v)+2
   iA#(v)=iA#(v)+iCarryA#(iType(v),iState(v))
  EndIf
  If iState(v)=1
   If iY#(v)<(pY#(cyc)+iCarryY#(iType(v),iState(v))) Then iY#(v)=iY#(v)+2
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
  ;burn hands!
  If pAnimTim(cyc)>5 And iBurning(v)=1
   PlaySound sBurn : PlaySound sPain(Rnd(1,3)) : pHealth(cyc)=pHealth(cyc)-1
   pAnim(cyc)=21 : pAnimTim(cyc)=-1 : DropItem(cyc)
   For limber=10 To 11
    pScarred(cyc,limber)=pScarred(cyc,limber)+1
    If pScarred(cyc,limber)>4 Then pScarred(cyc,limber)=4
    EntityTexture pLimb(cyc,limber),tScar(pScarred(cyc,limber)),0,2
   Next
  EndIf
 EndIf
 ;fix item
 If pAnim(cyc)=73
  pReady(cyc)=0 : pState(cyc)=-1 : v=pCarrying(cyc)
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2,Seq(27),5 : Animate i(v),3,-0.6,0,0 : iY#(v)=pY#(cyc)
  If pAnimTim(cyc)=8 Then PlaySound iSound(iType(v)) : ShatterItem(v,0) : iState(v)=0 : DropItem(cyc)
  If pAnimTim(cyc)=>40 Then Revert(cyc)
 EndIf
 ;pick up weapon from floor
 If pAnim(cyc)=74
  pReady(cyc)=0 : pState(cyc)=-1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2.5,Seq(27),5
  If pAnimTim(cyc)=12
   sting=1
   For v=1 To no_weaps
    If WeaponCollide(cyc,v,pX#(cyc),pZ#(cyc),0)=1 And sting=1 And pHolding(cyc)=0 And pLimbIntact(cyc,10)=1 
	 ProduceSound(weapSound(weapType(v)),22000,0.3)
	 PlaySound sShuffle : sting=0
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
 ;throw weapon
 If pAnim(cyc)=75
  pReady(cyc)=0 : pState(cyc)=-1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2.5,Seq(79),5 : weapFlight#(pHolding(cyc))=2
  If pAnimTim(cyc)>2 And pAnimTim(cyc)<10 And cGrab(cyc)=1
   weapFlight#(pHolding(cyc))=weapFlight#(pHolding(cyc))+0.2 
  EndIf
  If pAnimTim(cyc)=10 Then ThrowWeapon(cyc,pHolding(cyc)) : PlaySound sSwing
  If pAnimTim(cyc)=>25 Then Revert(cyc)
 EndIf
 ;drop weapon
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

 ;////////////////// REFEREE ACTIONS ////////////////////////
 ;kneel down to check
 If pAnim(cyc)=80
  pReady(cyc)=0 : pState(cyc)=-1 : v=pRefVictim(cyc)
  pSpeaking(cyc)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2,Seq(66),5
  If pAnimTim(cyc)=15 Then PlaySound sShuffle
  If pAnimTim(cyc)=20 Then PlaySound sStep1
  If pAnimTim(cyc)=30 Then Pop(cyc,9,0)
  If pAnimTim(cyc)<80
   PointEntity p(cyc),pLimb(v,1) 
   pYA#(cyc)=CleanAngle#(EntityYaw(p(cyc)))
  EndIf
  If optHost=1 And pAnimTim(cyc)>50 And pAnimTim(cyc)<80 And Eliminatable(v)=1 And pRefVerdict(cyc)=0 And matchstate=3
   pRefVerdict(cyc)=v : pDT(v)=pDT(v)+1000
  EndIf
  ;If pRefVerdict(cyc)>0 Then pAnimTim(cyc)=pAnimTim(cyc)+1
  If pAnimTim(cyc)=95 Then PlaySound sShuffle
  If pAnimTim(cyc)=105 Then PlaySound sStep1
  If pAnimTim(cyc)=>125 Or (pAnimTim(cyc)=>115 And pRefVerdict(cyc)>0) 
   Revert(cyc) : pSpeaking(cyc)=0 : pAtt(cyc)=4 : pRefVictim(cyc)=0 : pChecked(v)=1
   If pRefVerdict(cyc)>0 And StompViable(v)=1 Then pAnim(cyc)=81 : pAnimTim(cyc)=0 Else Pop(0,Rnd(2,11),0)
  EndIf
 EndIf
 ;declare elimination
 If pAnim(cyc)=81
  pReady(cyc)=0 : pState(cyc)=-1 : pSpeaking(cyc)=1
  v=pRefVerdict(cyc)
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2,Seq(67),5
  If pAnimTim(cyc)=15 And matchstate=3
   Pop(0,3-pHeel(v),1) : Pop(0,10,0) : vTCrowd#=vCrowdMax# : pEliminated(v)=1 
   If guysleft>2 Then ProduceSound(sJingle,15000,1)
  EndIf
  If pAnimTim(cyc)=>125 Then Revert(cyc) : pSpeaking(cyc)=0
 EndIf
 ;taunt/gesture
 If pAnim(cyc)=82
  pReady(cyc)=0 : pState(cyc)=-1 : pSpeaking(cyc)=1
  If pSpecial(cyc)>0 Then move=charTauntX(pChar(cyc)) Else move=charTaunt(pChar(cyc))
  If pAnimTim(cyc)=0
   If pSpecial(cyc)>0 Then Animate p(cyc),1,tauntSpeed#(move),Seq(69),5 Else Animate p(cyc),1,tauntSpeed#(move),Seq(68),5
  EndIf
  If pAnimTim(cyc)=tauntLength(move)/3
   Pop(cyc,Rnd(2,11),Rnd(0.0,0.5))
   pHeat(cyc)=pHeat(cyc)+1
   If pCarrying(cyc)>0 Then DropItem(cyc)
  EndIf
  abort=0
  If pControl(cyc)>0 And pAnimTim(cyc)>10 And (DirPressed(cyc)=1 Or ActionPressed(cyc)=1) Then abort=1
  If pControl(cyc)=0 And pAnimTim(cyc)>10 And Isolated(cyc,15)=0 Then abort=1 
  If pAnimTim(cyc)=>tauntLength(move) Or pHP(cyc)<1 Or abort=1 Then Revert(cyc) : pSpeaking(cyc)=0
 EndIf
 ;SPECIAL ignition
 If pAnim(cyc)=83
  pReady(cyc)=0 : pState(cyc)=-1 : pSpeaking(cyc)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),1,tauntSpeed#(charTauntX(pChar(cyc))),Seq(69),5
  If pAnimTim(cyc)=10
   Pop(cyc,11,1) : PlayRemark(cyc,1)
   pSpecial(cyc)=800
   If pCarrying(cyc)>0 Then DropItem(cyc)
  EndIf
  ;If pControl(cyc)>0 And pAnimTim(cyc)>10 And (DirPressed(cyc)=1 Or ActionPressed(cyc)=1) Then abort=1
  ;If pControl(cyc)=0 And pAnimTim(cyc)>10 And Isolated(cyc,15)=0 Then abort=1 
  If pAnimTim(cyc)=>tauntLength(charTauntX(pChar(cyc))) Or pHP(cyc)<1 Then Revert(cyc) : pSpeaking(cyc)=0
 EndIf

 ;////////////////////////// GRAPPLING //////////////////////////////
 MoveAnims(cyc)
 ;increment
 pAnimTim(cyc)=pAnimTim(cyc)+1

 ;////////////// STATE TRIGGERS /////////////////////////
 If pState(cyc)<>pOldState(cyc)
  If pState(cyc)=0 Then Animate p(cyc),1,Rnd(0.4,0.7),Seq(1),10 ;stood
  If matchstate=<1 Then legspeed#=4 Else legspeed#=(pDefSpeed#(cyc)*2)+1		 
  If pState(cyc)=1 Then Animate p(cyc),1,legspeed#,Seq(2),5 ;walk
  If matchstate=<1 Then legspeed#=5 Else legspeed#=(pDefSpeed#(cyc)+1.2)*2	
  If pState(cyc)=2 Then Animate p(cyc),1,legspeed#,Seq(3),5 ;run
  If pState(cyc)=3 ;turn
   If pHealth(cyc)=<optTired Or pInjured(cyc)>0 Then Animate p(cyc),1,3.5,Seq(30),5 Else Animate p(cyc),1,3.5,Seq(2),5
  EndIf
  If pState(cyc)=4 Then Animate p(cyc),1,Rnd(0.3,0.6),Seq(29),10 ;hurt stood		 
  If pState(cyc)=5 Then Animate p(cyc),1,4,Seq(30),5 ;hurt walk
  If pState(cyc)=6 Then Animate p(cyc),1,Rnd(0.4,0.7),Seq(35),5 ;dazed stood		 
  If pState(cyc)=7 Then Animate p(cyc),1,2,Seq(36),5 ;dazed walk
  If pState(cyc)=10 Then Animate p(cyc),1,Rnd(0.15,0.3),Seq(10),5 ;lying on back
  If pState(cyc)=11 Then Animate p(cyc),1,Rnd(0.15,0.3),Seq(14),5 ;lying on front
  If pState(cyc)=12 Then Animate p(cyc),1,1.2,Seq(32),5 ;crawl
  If pState(cyc)=20 Then Animate p(cyc),1,1,Seq(21),5 ;grappler
  If pState(cyc)=21 Then Animate p(cyc),1,1,Seq(72),5 ;grappled
  If pState(cyc)=22 Then Animate p(cyc),1,2.6,Seq(22),5 ;grapple move
  If pState(cyc)=30 Then Animate p(cyc),1,Rnd(0.3,0.6),Seq(33),10 ;carry stood
  If pState(cyc)=31 Then Animate p(cyc),1,4,Seq(34),5 ;carry walk
  If pState(cyc)=50 Then Animate p(cyc),1,0.3,Seq(55),10 ;sitting
  If pState(cyc)=51 Then Animate p(cyc),1,0.4,Seq(56),10 ;gesture A/B
  If pState(cyc)=52 Then Animate p(cyc),1,0.4,Seq(57),10 ;gesture C/D
  pOldState(cyc)=pState(cyc)
 EndIf
	 	
End Function

;REVERT
Function Revert(cyc)
 pAnim(cyc)=0 : pAnimTim(cyc)=0 : pReady(cyc)=1 : pState(cyc)=0
 pGrappling(cyc)=0 : pGrappler(cyc)=0
 pExcusedWorld(cyc)=0 : pExcusedEdge(cyc)=0
 pExcusedPlays(cyc)=0 : pExcusedItems(cyc)=0
 pYA#(cyc)=CleanAngle#(pYA#(cyc)) : pTA#(cyc)=pYA#(cyc)
 pSitting(cyc)=0 : pChecked(cyc)=0 ;: pTouched(cyc)=0
 pSatisfied(cyc)=20 ;CPU delay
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
 If pAnim(cyc)=41 Then pAnim(cyc)=23 : pAnimTim(cyc)=0
 If pAnim(cyc)=42 And pAnimTim(cyc)=<8 Then pAnim(cyc)=22 : pAnimTim(cyc)=0
 If pAnim(cyc)=42 And pAnimTim(cyc)=>9 Then pAnim(cyc)=23 : pAnimTim(cyc)=0
End Function

;DROP ITEM
Function DropItem(cyc)
 If pCarrying(cyc)>0
  v=pCarrying(cyc)
  PlaySound sShuffle 
  PositionEntity i(v),pX#(cyc),pY#(cyc),pZ#(cyc)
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
 randy=Rnd(0,chance)
 If pHolding(cyc)>0 And randy=0
  v=pHolding(cyc)
  PlaySound sShuffle 
  PositionEntity dummy,pX#(cyc),pY#(cyc),pZ#(cyc)
  RotateEntity dummy,0,pYA#(cyc),0
  MoveEntity dummy,0,0,5
  weapX#(v)=EntityX(dummy) : weapZ#(v)=EntityZ(dummy) : weapY#(v)=pY#(cyc)+16
  weapGround#(v)=pY#(cyc) : weapAnim(v)=22 : weapAnimTim(v)=0
  weapFlySpeed#(v)=0.2 : weapFlight#(v)=0.5
  weapA#(v)=EntityYaw(p(cyc))
  HideEntity pLimb(cyc,weapLimb(weapType(v))) : ShowEntity weap(v)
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

;WEAPON IMPACTS
Function WeaponImpact(cyc,v)
 If pHolding(cyc)>0
  ProduceSound(weapSound(weapType(pHolding(cyc))),22000,1) 
  ProduceSound(sHit(4),11000,0)
  pHealth(v)=pHealth(v)-weapDamage(weapType(pHolding(cyc)))
  pHP(v)=pHP(v)-weapDamage(weapType(pHolding(cyc)))
  pHeat(v)=pHeat(v)+Rnd(0,1)
  pDT(v)=pDT(v)+Rnd(0,50) : Blade(v,10) : Pop(cyc,Rnd(2,8),0)
  pDazeTim(v)=pDazeTim(v)+Rnd(0,50)
  If pAnim(v)=20 Or pAnim(v)=21 Then pAnim(v)=24 : pAnimTim(v)=0
  If weapBurning(pHolding(cyc))=1
   PlaySound sBurn : PlaySound sPain(3)
   pHealth(v)=pHealth(v)-weapDamage(weapType(pHolding(cyc)))
   pDT(v)=pDT(v)+Rnd(0,50) : pHP(v)=pHP(v)-weapDamage(weapType(pHolding(cyc)))
  EndIf
  ;scarring & spurting
  If weapType(v)=10 Or weapType(v)=11 Or weapType(v)=16 Or weapType(v)=21 Then ProduceSound(sImpact4,22000,1) : Scar(v,3)
  randy=Rnd(0,3)
  If randy=0 And optBlood=1
   EntityTexture pLimb(cyc,weapLimb(weapType(pHolding(cyc)))),tScar(Rnd(1,4)),0,2
  EndIf
  If pProjection(v)=1 Then x#=pProjX#(v) : y#=pY#(v)+18 : z#=pProjZ#(v) Else x#=pX#(v) : y#=pY#(v)+25 : z#=pZ#(v)
  If StompViable(v)=1 Then y#=pY#(v)+5
  Spurt(x#,y#,z#,1)
  If weapBurning(pHolding(cyc))=1 Then Spurt(x#,y#,z#,2)
  If weapType(pHolding(cyc))=21 Then Spurt(x#,y#,z#,4)
 EndIf
 ;burning flesh
 If pBurning(cyc)=1
  PlaySound sBurn : PlaySound sPain(3)
  pHealth(v)=pHealth(v)-2 : pHP(v)=pHP(v)-2
 EndIf
End Function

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
  EntityColor FindChild(p(cyc),textHairLimb$(count)),charTexR(pChar(cyc),2),charTexG(pChar(cyc),2),charTexB(pChar(cyc),2)
  EntityTexture FindChild(p(cyc),textHairLimb$(count)),tFlames(Rnd(1,2)),0,3
 Next
 pBurning(cyc)=1 : Pop(0,Rnd(2,9),0)
 Spurt(pX#(cyc),pY#(cyc)+5,pZ#(cyc),2)
 Spurt(pX#(cyc),pY#(cyc)+5,pZ#(cyc),1)
 Scar(cyc,10)
End Function

;EXTINGUISH BURNING HUMAN
Function ExtinguishPlayer(cyc)
 For count=1 To 18
  EntityTexture pLimb(cyc,count),tex(charTex(pChar(cyc),count)),0,1 
  EntityColor pLimb(cyc,count),charTexR(pChar(cyc),count),charTexG(pChar(cyc),count),charTexB(pChar(cyc),count)
  EntityTexture pLimb(cyc,count),tScar(6),0,3
 Next
 For count=1 To no_hairLimbs
  EntityTexture FindChild(p(cyc),textHairLimb$(count)),tScar(6),0,3
  EntityTexture FindChild(p(cyc),textHairLimb$(count)),tex(charTex(pChar(cyc),2)),0,1
  EntityColor FindChild(p(cyc),textHairLimb$(count)),charTexR(pChar(cyc),2),charTexG(pChar(cyc),2),charTexB(pChar(cyc),2)
 Next
 RotateTexture tScar(6),0
 StopChannel pFireChannel(cyc)
 pBurning(cyc)=0
End Function

;ELEVATE LYER
Function Elevate#(cyc)
 value#=0
 If pProjection(cyc)=1 Then x#=pProjX#(cyc) : z#=pProjZ#(cyc) Else x#=pX#(cyc) : z#=pZ#(cyc)
 For v=1 To no_items
  If x#<iX#(v)+30 And x#>iX#(v)-30 And z#<iZ#(v)+30 And z#>iZ#(v)-30 And pY#(cyc)>iY#(v)-5 And pY#(cyc)<iY#(v)+10 And iState(v)=1 And iCarrier(v)<>cyc And pAnim(cyc)<>70 ;And pGrappler(cyc)=0
   If ItemCollide(cyc,v,x#,z#,-4)=1
    value#=iElevate#(iType(v))
   EndIf
  EndIf
 Next
 ;If pGrappler(cyc)>0 Then value#=Elevate#(pGrappler(cyc))
 Return value#
End Function

;MOVE TURNING
Function MoveTurn(cyc,v,degree#)
 If cLeft(cyc)=1 Then pYA#(cyc)=pYA#(cyc)+degree#
 If cRight(cyc)=1 Then pYA#(cyc)=pYA#(cyc)-degree#
 pYA#(v)=pYA#(cyc)
End Function

;FALLEN OFF EDGE?
Function FallOff(cyc)
 If pAnimTim(cyc)=0 And optCage=0 
  pYA#(cyc)=CleanAngle#(pYA#(cyc))
  If (pYA#(cyc)=<45 And pYA#(cyc)=>0) Or (pYA#(cyc)=>315 And pYA#(cyc)=<360)
   If pY#(cyc)=wStage# And pZ#(cyc)=<75
    If pAnim(cyc)=30 Then pAnim(cyc)=32
    If pAnim(cyc)=31 Then pAnim(cyc)=33
    pAnimTim(cyc)=0 : pGround#(cyc)=wGround#
   EndIf
  EndIf
 EndIf
End Function


;ATTACK VIABILITY
Function AttackViable(cyc)
 viable=0 : anim=pAnim(cyc)
 If anim=0 Then viable=1
 If anim=1 Then viable=1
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
 If anim=100 Then viable=1
 If anim=101 Then viable=1
 If anim=102 Then viable=1
 If anim=104 Then viable=1
 If anim=105 Then viable=1
 Return viable
End Function

;GRAB VIABILITY
Function GrabViable(cyc)
 viable=0 : anim=pAnim(cyc)
 If anim=0 Then viable=1
 If anim=1 Then viable=1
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
 If anim=100 Then viable=1
 If anim=104 Then viable=1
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
 Return viable
End Function

;STATUE VIABLE
Function StatueViable(cyc)
 viable=1
 If pAnim(cyc)=3 Then viable=0
 If pAnim(cyc)=40 Then viable=0
 If pAnim(cyc)=41 Then viable=0
 If pAnim(cyc)=63 Then viable=0
 If pAnim(cyc)=72 Then viable=0
 If pAnim(cyc)=101 Then viable=0
 Return viable
End Function