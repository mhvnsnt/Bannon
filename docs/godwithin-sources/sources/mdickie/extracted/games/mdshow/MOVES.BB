;//////////////////////////// MDICKIE SHOW - MOVES //////////////////////////

Function MoveAnims(cyc)
 ;standing grapple lunge
 If pAnim(cyc)=100
  pReady(cyc)=0 : pState(cyc)=-1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2.8,Seq(20),5
  If pAnimTim(cyc)>3 And pAnimTim(cyc)<22 Then MoveEntity p(cyc),0,0,0.5
  If pAnimTim(cyc)=12 Then ProduceSound(sSwing,22000,0.5)
  pX#(cyc)=EntityX(p(cyc)) : pZ#(cyc)=EntityZ(p(cyc))
  If pAnimTim(cyc)=20
   sting=1
   For v=1 To no_plays
    If GrabViable(v)=1 
	 If InRange(cyc,v,2,4)=1 And sting=1
	  PlaySound sHit(3) : PlaySound sPain(1)
	  pAnim(cyc)=101 : pAnimTim(cyc)=0
	  pGrappling(cyc)=v : pGrappler(v)=cyc
	  pAnim(v)=102 : pAnimTim(v)=0 : sting=0
	  pTouched(v)=cyc : pChecked(v)=0
	  If pControl(v)=0 Or optAutoFoc=1 Then pFoc(v)=cyc
	  DropItem(v)
	 EndIf
	EndIf
   Next
  EndIf
  If pAnimTim(cyc)=>35 Then Revert(cyc)
 EndIf
 ;STANDING grappler
 If pAnim(cyc)=101
  v=pGrappling(cyc) : pFoc(cyc)=v : pFoc(v)=cyc : pGrappler(v)=cyc
  pReady(cyc)=0 : pReady(v)=0 : pState(cyc)=20 : pState(v)=21 ;: pExcusedPlays(cyc)=1
  LoseGrapple(v)
  ;got to edge in rumbles
  randy=Rnd(0,200)
  If randy=0 And pAtt(cyc)<>9 And matchtype=>3 And matchstate=3 Then pAtt(cyc)=9
  ;movement
  If pAnimTim(cyc)>3
   If cLeft(cyc)=1 Then pX#(cyc)=pX#(cyc)-0.5 : pTA#(cyc)=270
   If cRight(cyc)=1 Then pX#(cyc)=pX#(cyc)+0.5 : pTA#(cyc)=90 
   If cUp(cyc)=1 Then pZ#(cyc)=pZ#(cyc)+0.5 : pTA#(cyc)=180
   If cDown(cyc)=1 Then pZ#(cyc)=pZ#(cyc)-0.5 : pTA#(cyc)=0
   If cLeft(cyc)=1 And cUp(cyc)=1 Then pTA#(cyc)=225
   If cRight(cyc)=1 And cUp(cyc)=1 Then pTA#(cyc)=135 
   If cLeft(cyc)=1 And cDown(cyc)=1 Then pTA#(cyc)=315
   If cRight(cyc)=1 And cDown(cyc)=1 Then pTA#(cyc)=45
   If DirPressed(cyc)=1
    pStepTim(cyc)=pStepTim(cyc)+2 : pState(cyc)=22 : pState(pGrappling(cyc))=22
    If cPick(cyc)=0
     If pYA#(cyc)<>pTA#(cyc) Then pYA#(cyc)=pYA#(cyc)+BestRoute(pYA#(cyc),pTA#(cyc),3)
     If pYA#(cyc)>360 Then pYA#(cyc)=0
     If pYA#(cyc)<0 Then pYA#(cyc)=360
     If pYA#(cyc)>pTA#(cyc)-6 And pYA#(cyc)<pTA#(cyc)+6 Then pYA#(cyc)=pTA#(cyc)
    EndIf
   EndIf
  EndIf
  ;position victim
  PositionEntity dummy,pX#(cyc),pY#(cyc),pZ#(cyc)
  RotateEntity dummy,pXA#(cyc),pYA#(cyc),pZA#(cyc)
  MoveEntity dummy,0,0,11
  pX#(v)=EntityX(dummy) : pZ#(v)=EntityZ(dummy) : pY#(v)=pY#(cyc)
  PointEntity dummy,p(cyc)
  pYA#(v)=CleanAngle#(EntityYaw(dummy))
  If pAnimTim(cyc)=0 Then pExcusedPlays(cyc)=1 : pExcusedPlays(v)=1
  If pAnimTim(cyc)=1 Then pExcusedPlays(cyc)=0 : pExcusedPlays(v)=0
  EnforceBlocks(v)
  ;climbing
  lockedout=0
  If matchtype=>3 And pEliminated(cyc)=1 Then lockedout=1
  If cUp(cyc)=1 And pY#(cyc)=wGround# And pX#(cyc)>-112 And pX#(cyc)<111 And pZ#(cyc)>55 And pZ#(cyc)<65 And lockedout=0
	pFriction(cyc)=pFriction(cyc)+2 
	If pFriction(cyc)>20 Then pZ#(v)=59 : pYA#(v)=0 : pAnim(v)=60 : pAnimTim(v)=-1 : pState(v)=-1 : Revert(cyc) : pExcusedPlays(cyc)=1 : pExcusedPlays(v)=1 : pFriction(cyc)=15
  EndIf
  If cDown(cyc)=1 And pY#(cyc)=wStage# And pX#(cyc)>-112 And pX#(cyc)<111 And pZ#(cyc)>63 And pZ#(cyc)<73 And optCage=0 And matchtype<>3
	pFriction(cyc)=pFriction(cyc)+2 
	If pFriction(cyc)>20 Then pZ#(v)=68 : pYA#(v)=180 : pAnim(v)=61 : pAnimTim(v)=-1 : pState(v)=-1 : Revert(cyc) : pExcusedPlays(cyc)=1 : pExcusedPlays(v)=1 : pFriction(cyc)=15
  EndIf
  ;break out
  If pAnimTim(cyc)>5
   randy=Rnd(0,200)
   If pControl(v)>0 Then randy=Rnd(0,100)
   If optDiff=3 And pControl(v)=0 Then randy=Rnd(0,60)
   If optDiff=4 And pControl(v)=0 Then randy=Rnd(0,30)
   If optDiff=5 And pControl(v)=0 Then randy=Rnd(0,15)
   If optDiff=6 And pControl(v)=0 Then randy=Rnd(0,5)
   If pSpecial(v)>0 Then randy=Rnd(0,5)
   If randy=0
    PlaySound sShuffle : pAnim(cyc)=1 : pAnimTim(cyc)=-1 : pAnim(v)=Rnd(10,11) : pAnimTim(v)=0
    pHP(v)=pHP(v)+Rnd(0,1) : pHeat(v)=pHeat(v)+3 : pGrappler(v)=0 : pGrappling(cyc)=0
   EndIf
   ;lose grip
   If InVicinity(cyc,v,13)=0 Or (cGrab(cyc)=1 And DirPressed(cyc)=0 And pAnimTim(cyc)>10) Or pAnim(v)=20 Or pAnim(v)=21 Or pAnim(v)=24
    PlaySound sShuffle : pAnim(cyc)=21 : pAnimTim(cyc)=-1 : pAnim(v)=20 : pAnimTim(v)=0
    pHP(v)=pHP(v)+Rnd(0,1) : pGrappler(v)=0 : pGrappling(cyc)=0
   EndIf
  EndIf
  ;human input 
  If pAnimTim(cyc)>10
   ;find human moves
   move=0
   If pControl(cyc)>0
    If cGrab(cyc)=1 And DirPressed(cyc)=1 Then move=110
    If cAttack(cyc)=1 Then move=movAnim(charMovA(pChar(cyc)))
    If cAttack(cyc)=1 And cUp(cyc)=1 Then move=movAnim(charMovAUp(pChar(cyc)))
    If cAttack(cyc)=1 And cDown(cyc)=1 Then move=movAnim(charMovADown(pChar(cyc)))
    If cAttack(cyc)=1 And (cLeft(cyc)=1 Or cRight(cyc)=1) Then move=movAnim(charMovASide(pChar(cyc)))
    If cRun(cyc)=1 Then move=movAnim(charMovB(pChar(cyc)))
    If cRun(cyc)=1 And cUp(cyc)=1 Then move=movAnim(charMovBUp(pChar(cyc)))
    If cRun(cyc)=1 And cDown(cyc)=1 Then move=movAnim(charMovBDown(pChar(cyc)))
    If cRun(cyc)=1 And (cLeft(cyc)=1 Or cRight(cyc)=1) Then move=movAnim(charMovBSide(pChar(cyc)))
    If cPick(cyc)=1 Then move=movAnim(charMovC(pChar(cyc)))
    If cPick(cyc)=1 And cUp(cyc)=1 Then move=movAnim(charMovCUp(pChar(cyc)))
    If cPick(cyc)=1 And cDown(cyc)=1 Then move=movAnim(charMovCDown(pChar(cyc)))
    If cPick(cyc)=1 And (cLeft(cyc)=1 Or cRight(cyc)=1) Then move=movAnim(charMovCSide(pChar(cyc)))   
    If pSpecial(cyc)>0 
     If cAttack(cyc)=1 Or cRun(cyc)=1 Or cPick(cyc)=1 Then move=movAnim(charMovX(pChar(cyc)))
     If (cAttack(cyc)=1 And cRun(cyc)=1) Or (cAttack(cyc)=1 And cGrab(cyc)=1) ;opponent's!
      move=movAnim(charMovX(pChar(v)))
     EndIf
    EndIf
   EndIf
   ;find CPU moves
   If pControl(cyc)=0
    randy=Rnd(0,pIntensity(cyc)*2)
    If matchtype=3 Then randy=Rnd(0,pIntensity(cyc)*4)
    If randy=<3 Then move=110
    If randy=4 Then move=movAnim(charMovA(pChar(cyc)))
    If randy=5 Then move=movAnim(charMovAUp(pChar(cyc)))
    If randy=6 Then move=movAnim(charMovADown(pChar(cyc)))
    If randy=7 Then move=movAnim(charMovASide(pChar(cyc)))
    If randy=8 Then move=movAnim(charMovB(pChar(cyc)))
    If randy=9 Then move=movAnim(charMovBUp(pChar(cyc)))
    If randy=10 Then move=movAnim(charMovBDown(pChar(cyc)))
    If randy=11 Then move=movAnim(charMovBSide(pChar(cyc)))  
    If randy=12 Then move=movAnim(charMovC(pChar(cyc)))
    If randy=13 Then move=movAnim(charMovCUp(pChar(cyc)))
    If randy=14 Then move=movAnim(charMovCDown(pChar(cyc)))
    If randy=15 Then move=movAnim(charMovCSide(pChar(cyc)))
    If pSpecial(cyc)>0 Then move=movAnim(charMovX(pChar(cyc)))
    If pSpecial(cyc)>0 And randy=<1 Then move=movAnim(charMovX(pChar(v)))
   EndIf
   ;move trigger
   If move>0
    DropWeapon(cyc,6) : DropWeapon(v,2)
    pAnim(cyc)=move : pAnimTim(cyc)=-1 : pState(cyc)=-1 : pReady(cyc)=0
    pAnim(v)=1 : pAnimTim(v)=0 : pState(v)=-1 : pReady(v)=0
    pGrappler(v)=0 : pFalling(v)=0
    If move>100
     pAnimTim(cyc)=0 : pAnim(v)=103 : pAnimTim(v)=0 : pState(v)=-1 : pReady(v)=0
     pExcusedItems(cyc)=1 : pExcusedItems(v)=1
     pProjX#(cyc)=pX#(cyc) : pProjZ#(cyc)=pZ#(cyc) : pOldProjX#(cyc)=pX#(cyc) : pOldProjZ#(cyc)=pZ#(cyc)
     pProjX#(v)=pX#(v) : pProjZ#(v)=pZ#(v) : pOldProjX#(v)=pX#(v) : pOldProjZ#(v)=pZ#(v)
     PositionEntity p(v),pX#(cyc),pY#(cyc),pZ#(cyc)
     RotateEntity p(v),pXA#(cyc),pYA#(cyc),pZA#(cyc)
     pX#(v)=EntityX(p(v)) : pZ#(v)=EntityZ(p(v)) : pYA#(v)=EntityYaw(p(v)) : pTA#(v)=EntityYaw(p(v))
    EndIf
   EndIf
  EndIf
 EndIf
 ;grapple victim
 If pAnim(cyc)=102
  pReady(cyc)=0 ;: pState(cyc)=20 ;: pExcusedPlays(cyc)=1
  If pAnim(pGrappler(cyc))<100 Then Revert(cyc)
 EndIf
 ;move victim
 If pAnim(cyc)=103
  pReady(cyc)=0 : pExcusedPlays(cyc)=1
 EndIf
 ;ground lunge
 If pAnim(cyc)=104
  pReady(cyc)=0 : pState(cyc)=-1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2,Seq(27),5
  If pAnimTim(cyc)=6 Then ProduceSound(sSwing,22000,0.4)
  If pAnimTim(cyc)>4 And pAnimTim(cyc)<15 Then MoveEntity p(cyc),0,0,0.2
  pX#(cyc)=EntityX(p(cyc)) : pZ#(cyc)=EntityZ(p(cyc))
  If pAnimTim(cyc)=17
   sting=1
   For v=1 To no_plays
    If StompViable(v)=1 
	 If InRange(cyc,v,2,4)=1 And sting=1
	  PlaySound sHit(3) : PlaySound sPain(1)
	  pAnim(cyc)=105 : pAnimTim(cyc)=0 : pGrappling(cyc)=v
	  pAnim(v)=106 : pAnimTim(v)=0 : sting=0
	  pTouched(v)=cyc : pHP(v)=pHP(v)+Rnd(0,1)
	  If pControl(v)=0 Or optAutoFoc=1 Then pFoc(v)=cyc
	 EndIf
	EndIf
   Next
  EndIf
  If pAnimTim(cyc)=>40 Then Revert(cyc)
 EndIf
 ;drag onto feet
 If pAnim(cyc)=105
  pReady(cyc)=0 : pState(cyc)=-1 : v=pGrappling(cyc) : pGrappler(v)=cyc
  pReady(v)=0 : pState(v)=-1 : pAnim(v)=106
  If pAnimTim(cyc)=0 
   PointEntity p(cyc),p(v)
   pYA#(cyc)=CleanAngle#(EntityYaw(p(cyc))) : pTA#(cyc)=pYA#(cyc)
   PositionEntity dummy,pX#(cyc),pY#(cyc),pZ#(cyc)
   RotateEntity dummy,pXA#(cyc),pYA#(cyc),pZA#(cyc)
   MoveEntity dummy,0,0,9
   pX#(v)=EntityX(dummy) : pZ#(v)=EntityZ(dummy)
   PointEntity p(v),p(cyc)
   pYA#(v)=CleanAngle#(EntityYaw(p(v))) : pTA#(v)=pYA#(v)
   Animate p(cyc),3,0.9,Seq(28),1 : Animate p(v),3,0.8,Seq(11),0
  EndIf
  If pAnimTim(cyc)=5 Or pAnimTim(cyc)=35 Then PlaySound sShuffle
  If pAnimTim(cyc)=25 Then PlaySound sStep1
  randy=Rnd(0,100)
  If pAnimTim(cyc)<20 Then randy=1
  If randy=0 Or pAnim(cyc)=20 Or pAnim(cyc)=21 Or pAnim(cyc)=24 Or pAnim(cyc)=30 Or pAnim(cyc)=31 Or pAnim(cyc)=32 Or pAnim(cyc)=33 Or pAnim(v)=20 Or pAnim(v)=21 Or pAnim(v)=24 Or pAnim(v)=30 Or pAnim(v)=31 Or pAnim(v)=32 Or pAnim(v)=33 Or pHP(cyc)<1 ;lose grip?
   PlaySound sPain(1) : PlaySound sShuffle : pHP(v)=Rnd(0,1)
   pAnim(cyc)=21 : pAnimTim(cyc)=-1 : pAnim(v)=Rnd(30,31) : pAnimTim(v)=0
  EndIf
  If pAnimTim(cyc)=>47
   pAnim(cyc)=101 : pAnimTim(cyc)=0 : pGrappling(cyc)=v
   pAnim(v)=102 : pAnimTim(v)=0 : pHP(v)=2
  EndIf
 EndIf
 ;drag victim
 If pAnim(cyc)=106
  pReady(cyc)=0 : pExcusedPlays(cyc)=1
  If pAnimTim(cyc)=>55 Then Revert(cyc)
 EndIf
 ;//////////////////////// MOVES ////////////////////////////
.Moves
 ;throw
 If pAnim(cyc)=110
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1 : pExcusedEdge(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.75,Seq(23),0 : Animate p(v),3,1.75,Seq(24),0
  If matchtype=3 Then randy=Rnd(0,2) Else randy=Rnd(0,pSkl(cyc)*4) ;fuck up
  If randy=<0 And pAnimTim(cyc)=10 Then FuckUp(cyc,v)
  If (pAnimTim(cyc)=25 And pFalling(v)=0) Or (pAnimTim(cyc)=35 And pFalling(v)=1)
   PlaySound sFall : PlaySound sImpact3 : PlaySound sPain(Rnd(1,3)) : Scar(v,2) : Pop(cyc,Rnd(2,7),0)
   pHealth(v)=pHealth(v)-3 : pDT(v)=250-pHealth(v) : Smash(v,pProjX#(v),pProjZ#(v))
   pHeat(cyc)=pHeat(cyc)+4 : pHeat(v)=pHeat(v)-1
   If pY#(v)<wStage# Then pY#(v)=wGround#
  EndIf
  If pAnimTim(cyc)=>42
   EndMove(cyc,v)
   Revert(cyc) : Animate p(cyc),3,1,Seq(1),0
   pAnim(v)=41 : Animate p(v),3,1,Seq(14),0
  EndIf
  If (pAnimTim(cyc)=>15 And pAnimTim(cyc)=<25) Or pFalling(v)=1 Then MoveDrop(v)
 EndIf
 ;powerbomb
 If pAnim(cyc)=111
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1 : pExcusedEdge(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.5,Seq(25),0 : Animate p(v),3,1.5,Seq(26),0
  If pAnimTim(cyc)=22 Then PlaySound sPain(2)
  randy=Rnd(-2,pStr(cyc)) ;fuck up
  If randy=<0 And pAnimTim(cyc)=40 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>25 And pAnimTim(cyc)=<60 Then MoveTurn(cyc,v,8) ;turning
  If (pAnimTim(cyc)=68 And pFalling(v)=0) Or (pAnimTim(cyc)=80 And pFalling(v)=1)
   PlaySound sFall : PlaySound sImpact3 : PlaySound sPain(Rnd(1,3)) : Scar(v,3) : Pop(cyc,Rnd(2,7),1)
   pHealth(v)=pHealth(v)-12 : pDT(v)=350-pHealth(v) : Smash(v,pProjX#(v),pProjZ#(v))
   pHeat(cyc)=pHeat(cyc)+10 : pHeat(v)=pHeat(v)-1 : SpecialEffect(cyc,v)
   If pY#(v)<wStage# Then pY#(v)=wGround#
  EndIf
  If pAnimTim(cyc)=>90 ;leave
   EndMove(cyc,v)
   Revert(cyc)
   pYA#(v)=pYA#(v)+180 : pTA#(v)=pYA#(v)
   pAnim(v)=40 : Animate p(v),3,1,Seq(10),0
  EndIf
  If pAnimTim(cyc)=66 Or pFalling(v)=1 Then MoveDrop(v)
 EndIf
 ;spear
 If pAnim(cyc)=112
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1 : pExcusedEdge(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.5,Seq(40),0 : Animate p(v),3,1.5,Seq(41),0
  If pAnimTim(cyc)=22 Then PlaySound sHit(3) : PlaySound sPain(3) : WeaponImpact(cyc,v) : Pop(cyc,Rnd(2,7),0)
  randy=Rnd(-1,pSkl(cyc)*2) ;fuck up
  If randy=<0 And pAnimTim(cyc)=25 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>23 And pAnimTim(cyc)=<30 Then MoveTurn(cyc,v,5) ;turning
  If (pAnimTim(cyc)=36 And pFalling(v)=0) Or (pAnimTim(cyc)=50 And pFalling(v)=1)
   PlaySound sFall : PlaySound sImpact3 : PlaySound sPain(Rnd(1,3)) : Scar(v,2)
   pHealth(v)=pHealth(v)-5 : pDT(v)=300-pHealth(v) : Smash(v,pProjX#(v),pProjZ#(v))
   pHeat(cyc)=pHeat(cyc)+7 : pHeat(v)=pHeat(v)-1 : SpecialEffect(cyc,v)
   If pY#(v)<wStage# Then pY#(v)=wGround#
  EndIf
  If pAnimTim(cyc)=>75 ;leave
   EndMove(cyc,v)
   Revert(cyc) : Animate p(cyc),3,1,Seq(1),0
   pYA#(v)=pYA#(v)+180 : pTA#(v)=pYA#(v)
   pAnim(v)=40 : Animate p(v),3,1,Seq(10),0
  EndIf
  If pAnimTim(cyc)=30 Or pFalling(v)=1 Then MoveDrop(v)
 EndIf
 ;headlock
 If pAnim(cyc)=113
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.8,Seq(42),0 : Animate p(v),3,1.8,Seq(43),0
  If pAnimTim(cyc)=30 Then ProduceSound(sSwing,22000,0)
  If pAnimTim(cyc)=35 Then PlaySound sHit(1) : PlaySound sPain(2) : Blade(v,3) : WeaponImpact(cyc,v) : Pop(cyc,Rnd(2,7),0)
  If pAnimTim(cyc)=50
   PlaySound sFall : PlaySound sPain(Rnd(1,2)) : Scar(v,1)
   pHealth(v)=pHealth(v)-5 : pDT(v)=300-pHealth(v) : Smash(v,pProjX#(v),pProjZ#(v))
   pHeat(cyc)=pHeat(cyc)+5 : pHeat(v)=pHeat(v)-2 : SpecialEffect(cyc,v)
  EndIf
  If pAnimTim(cyc)=>70 ;leave
   EndMove(cyc,v)
   Revert(cyc)
   pYA#(v)=pYA#(v)+180 : pTA#(v)=pYA#(v)
   pAnim(v)=40 : Animate p(v),3,1,Seq(10),0
  EndIf
 EndIf
 ;press slam
 If pAnim(cyc)=114
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1 : pExcusedEdge(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.5,Seq(44),0 : Animate p(v),3,1.5,Seq(45),0
  If pAnimTim(cyc)=23 Or pAnimTim(cyc)=44 Then PlaySound sPain(1)
  randy=Rnd(-2,pStr(cyc)) ;fuck up
  If randy=<0 And pAnimTim(cyc)=43 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>30 And pAnimTim(cyc)=<60 Then MoveTurn(cyc,v,5) ;turning
  If (pAnimTim(cyc)=76 And pFalling(v)=0) Or (pAnimTim(cyc)=87 And pFalling(v)=1)
   PlaySound sFall : PlaySound sImpact3 : PlaySound sPain(Rnd(1,3)) : Scar(v,3) : Pop(cyc,Rnd(2,7),0)
   pHealth(v)=pHealth(v)-10 : pDT(v)=325-pHealth(v) : Smash(v,pProjX#(v),pProjZ#(v))
   pHeat(cyc)=pHeat(cyc)+10 : pHeat(v)=pHeat(v)-1 : SpecialEffect(cyc,v)
   If pY#(v)<wStage# Then pY#(v)=wGround#
  EndIf
  If pAnimTim(cyc)=>100 ;leave
   EndMove(cyc,v)
   Revert(cyc)
   pYA#(v)=pYA#(v)+0 : pTA#(v)=pYA#(v)
   pAnim(v)=40 : Animate p(v),3,1,Seq(10),0
  EndIf
  If pAnimTim(cyc)=72 Or pFalling(v)=1 Then MoveDrop(v)
 EndIf
 ;body slam
 If pAnim(cyc)=115
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1 : pExcusedEdge(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,3,Seq(46),0 : Animate p(v),3,3,Seq(47),0
  If pAnimTim(cyc)=23 Then PlaySound sPain(1)
  randy=Rnd(-1,pStr(cyc)*2) ;fuck up
  If randy=<0 And pAnimTim(cyc)=26 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>15 And pAnimTim(cyc)=<30 Then MoveTurn(cyc,v,10) ;turning
  If (pAnimTim(cyc)=47 And pFalling(v)=0) Or (pAnimTim(cyc)=58 And pFalling(v)=1)
   PlaySound sFall : PlaySound sImpact3 : PlaySound sPain(Rnd(1,3)) : Scar(v,3) : Pop(cyc,Rnd(2,7),0)
   pHealth(v)=pHealth(v)-5 : pDT(v)=280-pHealth(v) : Smash(v,pProjX#(v),pProjZ#(v))
   pHeat(cyc)=pHeat(cyc)+6 : pHeat(v)=pHeat(v)-1 : SpecialEffect(cyc,v)
   If pY#(v)<wStage# Then pY#(v)=wGround#
  EndIf
  If pAnimTim(cyc)=>70 ;leave
   EndMove(cyc,v)
   Revert(cyc)
   pYA#(v)=pYA#(v)+0 : pTA#(v)=pYA#(v)
   pAnim(v)=40 : Animate p(v),3,1,Seq(10),0
  EndIf
  If pAnimTim(cyc)=42 Or pFalling(v)=1 Then MoveDrop(v)
 EndIf
 ;back body drop
 If pAnim(cyc)=116
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1 : pExcusedEdge(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.5,Seq(48),0 : Animate p(v),3,1.5,Seq(49),0
  If pAnimTim(cyc)=21 Then PlaySound sPain(1)
  randy=Rnd(-1,pStr(cyc)*2) ;fuck up
  If randy=<0 And pAnimTim(cyc)=20 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>10 And pAnimTim(cyc)=<30 Then MoveTurn(cyc,v,8) ;turning
  If (pAnimTim(cyc)=41 And pFalling(v)=0) Or (pAnimTim(cyc)=51 And pFalling(v)=1)
   PlaySound sFall : PlaySound sImpact3 : PlaySound sPain(Rnd(1,3)) : Scar(v,2) : Pop(cyc,Rnd(2,7),0)
   pHealth(v)=pHealth(v)-6 : pDT(v)=300-pHealth(v) : Smash(v,pProjX#(v),pProjZ#(v))
   pHeat(cyc)=pHeat(cyc)+8 : pHeat(v)=pHeat(v)-1 : SpecialEffect(cyc,v)
   If pY#(v)<wStage# Then pY#(v)=wGround#
  EndIf
  If pAnimTim(cyc)=>65 ;leave
   EndMove(cyc,v)
   Revert(cyc) : Animate p(cyc),3,1,Seq(1),0
   pYA#(v)=pYA#(v)+180 : pTA#(v)=pYA#(v)
   pAnim(v)=40 : Animate p(v),3,1,Seq(10),0
  EndIf
  If pAnimTim(cyc)=40 Or pFalling(v)=1 Then MoveDrop(v)
 EndIf
 ;push
 If pAnim(cyc)=117
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1 : pExcusedEdge(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.5,Seq(50),0 : Animate p(v),3,1.5,Seq(51),0
  If pAnimTim(cyc)=21 Then PlaySound sHit(3) : PlaySound sPain(1) : WeaponImpact(cyc,v)
  If (pAnimTim(cyc)=36 And pFalling(v)=0) Or (pAnimTim(cyc)=47 And pFalling(v)=1)
   PlaySound sFall : PlaySound sImpact3 : PlaySound sPain(Rnd(1,3)) : Scar(v,2) : Pop(cyc,Rnd(2,7),0)
   pHealth(v)=pHealth(v)-3 : pDT(v)=250-pHealth(v) : Smash(v,pProjX#(v),pProjZ#(v))
   pHeat(cyc)=pHeat(cyc)+5 : pHeat(v)=pHeat(v)-2 : SpecialEffect(cyc,v)
   If pY#(v)<wStage# Then pY#(v)=wGround#
  EndIf
  If pAnimTim(cyc)=>53 ;leave
   EndMove(cyc,v)
   Revert(cyc)
   pYA#(v)=pYA#(v)+180 : pTA#(v)=pYA#(v)
   pAnim(v)=40 : Animate p(v),3,1,Seq(10),0
  EndIf
  If pAnimTim(cyc)=30 Or pFalling(v)=1 Then MoveDrop(v)
 EndIf
 ;headbutt
 If pAnim(cyc)=118
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1 : pExcusedEdge(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2,Seq(53),0 : Animate p(v),3,2,Seq(54),0
  If pAnimTim(cyc)=27 Then PlaySound sImpact2 : PlaySound sHit(5) : PlaySound sPain(3) : Blade(v,3) : Pop(cyc,Rnd(2,7),0)
  If pAnimTim(cyc)=>5 And pAnimTim(cyc)=<18 Then MoveTurn(cyc,v,5) ;turning
  If (pAnimTim(cyc)=42 And pFalling(v)=0) Or (pAnimTim(cyc)=53 And pFalling(v)=1)
   PlaySound sFall : PlaySound sPain(Rnd(1,2)) : Scar(v,1)
   pHealth(v)=pHealth(v)-4 : pDT(v)=300-pHealth(v) : Smash(v,pProjX#(v),pProjZ#(v))
   pHeat(cyc)=pHeat(cyc)+6 : pHeat(v)=pHeat(v)-2 : SpecialEffect(cyc,v)
   If pY#(v)<wStage# Then pY#(v)=wGround#
  EndIf
  If pAnimTim(cyc)=>57 ;leave
   EndMove(cyc,v)
   Revert(cyc)
   pYA#(v)=pYA#(v)+180 : pTA#(v)=pYA#(v)
   pAnim(v)=40 : Animate p(v),3,1,Seq(10),0
  EndIf
  If pAnimTim(cyc)=41 Or pFalling(v)=1 Then MoveDrop(v)
 EndIf
 ;groin kick
 If pAnim(cyc)=119
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1 : pExcusedEdge(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2.5,Seq(60),0 : Animate p(v),3,2.5,Seq(61),0
  If pAnimTim(cyc)=22 Then PlaySound sHit(5) : PlaySound sPain(3) : PlaySound sBleed : Pop(cyc,Rnd(2,7),0)
  If pAnimTim(cyc)=>5 And pAnimTim(cyc)=<15 Then MoveTurn(cyc,v,5) ;turning
  If (pAnimTim(cyc)=41 And pFalling(v)=0) Or (pAnimTim(cyc)=51 And pFalling(v)=1)
   PlaySound sFall : PlaySound sPain(Rnd(1,2)) : Smash(v,pProjX#(v),pProjZ#(v))
   pHealth(v)=pHealth(v)-6 : pDT(v)=300-pHealth(v) : Scar(v,1)
   pHeat(cyc)=pHeat(cyc)+5 : pHeat(v)=pHeat(v)-5 : SpecialEffect(cyc,v)
   If pY#(v)<wStage# Then pY#(v)=wGround#
  EndIf
  If pAnimTim(cyc)=>60 ;leave
   EndMove(cyc,v)
   Revert(cyc) 
   pYA#(v)=pYA#(v)+180 : pTA#(v)=pYA#(v)
   pAnim(v)=41 : Animate p(v),3,1,Seq(14),0
  EndIf
  If pAnimTim(cyc)=40 Or pFalling(v)=1 Then MoveDrop(v)
 EndIf
 ;snapmare
 If pAnim(cyc)=120
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1 : pExcusedEdge(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2.2,Seq(62),0 : Animate p(v),3,2.2,Seq(63),0
  If pAnimTim(cyc)=25 Then PlaySound sPain(1)
  randy=Rnd(-1,pSkl(cyc)*2) ;fuck up
  If randy=<0 And pAnimTim(cyc)=35 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>25 And pAnimTim(cyc)=<42 Then MoveTurn(cyc,v,6) ;turning
  If (pAnimTim(cyc)=46 And pFalling(v)=0) Or (pAnimTim(cyc)=56 And pFalling(v)=1)
   PlaySound sFall : PlaySound sImpact3 : PlaySound sPain(Rnd(1,3)) : Scar(v,2) : WeaponImpact(cyc,v)
   pHealth(v)=pHealth(v)-4 : pDT(v)=300-pHealth(v) : Smash(v,pProjX#(v),pProjZ#(v)) : Pop(cyc,Rnd(2,7),0)
   pHeat(cyc)=pHeat(cyc)+5 : pHeat(v)=pHeat(v)-1 : SpecialEffect(cyc,v)
   If pY#(v)<wStage# Then pY#(v)=wGround#
  EndIf
  If pAnimTim(cyc)=>62 ;leave
   EndMove(cyc,v)
   Revert(cyc) : Animate p(cyc),3,1,Seq(1),0
   pYA#(v)=pYA#(v)+180 : pTA#(v)=pYA#(v)
   pAnim(v)=40 : Animate p(v),3,1,Seq(10),0
  EndIf
  If pAnimTim(cyc)=45 Or pFalling(v)=1 Then MoveDrop(v)
 EndIf
 ;belly2belly slam
 If pAnim(cyc)=121
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.8,Seq(70),0 : Animate p(v),3,1.8,Seq(71),0
  If pAnimTim(cyc)=12 Then PlaySound sHit(3)
  If pAnimTim(cyc)=32 Then PlaySound sPain(1)
  randy=Rnd(-1,pSkl(cyc)*2) ;fuck up
  If randy=<0 And pAnimTim(cyc)=40 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>12 And pAnimTim(cyc)=<35 Then MoveTurn(cyc,v,8) ;turning
  If pAnimTim(cyc)=52
   PlaySound sFall : PlaySound sHit(5) : PlaySound sPain(Rnd(1,3)) : Scar(v,2) : Pop(cyc,Rnd(2,7),0)
   pHealth(v)=pHealth(v)-7 : pDT(v)=300-pHealth(v) : Smash(v,pProjX#(v),pProjZ#(v))
   pHeat(cyc)=pHeat(cyc)+7 : pHeat(v)=pHeat(v)-1 : SpecialEffect(cyc,v) : WeaponImpact(cyc,v)
  EndIf
  If pAnimTim(cyc)=>98 ;leave
   EndMove(cyc,v)
   Revert(cyc)
   pYA#(v)=pYA#(v)-90 : pTA#(v)=pYA#(v)
   pAnim(v)=40 : Animate p(v),3,1,Seq(10),0
  EndIf
 EndIf
 ;stunner
 If pAnim(cyc)=122
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1 : pExcusedEdge(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2.5,Seq(58),0 : Animate p(v),3,2.5,Seq(59),0
  If pAnimTim(cyc)=15 Then PlaySound sHit(3) : PlaySound sPain(3)
  If pAnimTim(cyc)=>50 And pAnimTim(cyc)=<57 Then MoveTurn(cyc,v,5) ;turning
  randy=Rnd(-1,pSkl(cyc)) ;fuck up
  If randy=<0 And pAnimTim(cyc)=45 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=60
   PlaySound sFall : PlaySound sHit(5) : PlaySound sPain(Rnd(1,2)) : Blade(v,2) : WeaponImpact(cyc,v)
   pHealth(v)=pHealth(v)-12 : pDT(v)=350-pHealth(v) : Smash(cyc,pProjX#(cyc),pProjZ#(cyc)) : Pop(cyc,Rnd(2,7),0)
   pHeat(cyc)=pHeat(cyc)+10 : pHeat(v)=pHeat(v)-1 : SpecialEffect(cyc,v)
  EndIf
  If (pAnimTim(cyc)=85 And pFalling(v)=0) Or (pAnimTim(cyc)=98 And pFalling(v)=1)
   PlaySound sImpact3 : PlaySound sFall : PlaySound sPain(Rnd(1,2))
   Scar(v,1) : Smash(v,pProjX#(v),pProjZ#(v))
   If pY#(v)<wStage# Then pY#(v)=wGround#
  EndIf
  If pAnimTim(cyc)=>118 ;leave
   EndMove(cyc,v)
   Revert(cyc)
   pYA#(v)=pYA#(v)+180 : pTA#(v)=pYA#(v)
   pAnim(v)=40 : Animate p(v),3,1,Seq(10),0
  EndIf
  If pAnimTim(cyc)=80 Or pFalling(v)=1 Then MoveDrop(v)
 EndIf
 ;belly-2-belly suplex
 If pAnim(cyc)=123
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1 : pExcusedEdge(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2.5,Seq(64),0 : Animate p(v),3,2.5,Seq(65),0
  If pAnimTim(cyc)=5 Then PlaySound sShuffle
  If pAnimTim(cyc)=22 Then PlaySound sPain(1)
  randy=Rnd(-1,pSkl(cyc)*2) ;fuck up
  If randy=<0 And pAnimTim(cyc)=32 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>5 And pAnimTim(cyc)=<30 Then MoveTurn(cyc,v,6) ;turning
  If (pAnimTim(cyc)=47 And pFalling(v)=0) Or (pAnimTim(cyc)=58 And pFalling(v)=1)
   PlaySound sFall : PlaySound sImpact3 : PlaySound sPain(Rnd(1,3)) : Scar(v,2) : Pop(cyc,Rnd(2,7),0)
   pHealth(v)=pHealth(v)-6 : pDT(v)=300-pHealth(v) : pDT(cyc)=Rnd(-10,(200-pHealth(cyc)))
   Smash(cyc,pProjX#(cyc),pProjZ#(cyc)) : Smash(v,pProjX#(v),pProjZ#(v))
   pHeat(cyc)=pHeat(cyc)+7 : pHeat(v)=pHeat(v)-1 : SpecialEffect(cyc,v)
   If pY#(v)<wStage# Then pY#(v)=wGround#
  EndIf
  If pAnimTim(cyc)=>66 ;leave
   EndMove(cyc,v)
   Revert(cyc) : pReady(cyc)=0
   pYA#(cyc)=pYA#(cyc)+180 : pTA#(cyc)=pYA#(cyc)
   pAnim(cyc)=40 : Animate p(cyc),3,1,Seq(10),0
   pYA#(v)=pYA#(v)+180 : pTA#(v)=pYA#(v)
   pAnim(v)=40 : Animate p(v),3,1,Seq(10),0
  EndIf
  If pAnimTim(cyc)=41 Or pFalling(v)=1 Then MoveDrop(v)
 EndIf
 ;DDT
 If pAnim(cyc)=124
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2,Seq(73),0 : Animate p(v),3,2,Seq(74),0
  If pAnimTim(cyc)=10 Then PlaySound sShuffle
  randy=Rnd(-1,pSkl(cyc)*2) ;fuck up
  If randy=<0 And pAnimTim(cyc)=30 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>10 And pAnimTim(cyc)=<35 Then MoveTurn(cyc,v,8) ;turning
  If pAnimTim(cyc)=42
   PlaySound sHit(5) : PlaySound sFall : PlaySound sPain(Rnd(2,3)) : Pop(cyc,Rnd(2,7),0)
   Smash(cyc,pProjX#(cyc),pProjZ#(cyc)) : Smash(v,pProjX#(v),pProjZ#(v)) : WeaponImpact(cyc,v)
   pHealth(v)=pHealth(v)-9 : pDT(v)=350-pHealth(v) : Scar(v,1) : Blade(v,5)
   pHeat(cyc)=pHeat(cyc)+7 : pHeat(v)=pHeat(v)-1 : SpecialEffect(cyc,v)
  EndIf
  If pAnimTim(cyc)=>108 ;leave
   EndMove(cyc,v)
   Revert(cyc) : Animate p(cyc),3,1,Seq(1),0 
   pYA#(v)=pYA#(v) : pTA#(v)=pYA#(v)
   pAnim(v)=41 : Animate p(v),3,1,Seq(14),0
  EndIf
 EndIf
 ;hurricanranna
 If pAnim(cyc)=125
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1 : pExcusedEdge(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2.5,Seq(75),0 : Animate p(v),3,2.5,Seq(76),0
  If pAnimTim(cyc)=10 Then PlaySound sPain(1)
  If pAnimTim(cyc)=26 Then PlaySound sShuffle : PlaySound sHit(3)
  randy=Rnd(-1,pAgl(cyc)) ;fuck up
  If randy=<0 And pAnimTim(cyc)=38 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>25 And pAnimTim(cyc)=<68 Then MoveTurn(cyc,v,6) ;turning
  If (pAnimTim(cyc)=72 And pFalling(v)=0) Or (pAnimTim(cyc)=85 And pFalling(v)=1)
   PlaySound sFall : PlaySound sImpact3 : PlaySound sPain(Rnd(1,3)) : Scar(v,2) : Pop(cyc,Rnd(2,7),0)
   pHealth(v)=pHealth(v)-12 : pDT(v)=350-pHealth(v)
   Smash(cyc,pProjX#(cyc),pProjZ#(cyc)) : Smash(v,pProjX#(v),pProjZ#(v))
   pHeat(cyc)=pHeat(cyc)+10 : pHeat(v)=pHeat(v)-1 : SpecialEffect(cyc,v)
   If pY#(v)<wStage# Then pY#(v)=wGround#
  EndIf
  If pAnimTim(cyc)=>105 ;leave
   EndMove(cyc,v)
   Revert(cyc) : Animate p(cyc),3,1,Seq(1),0
   pYA#(v)=pYA#(v)+180 : pTA#(v)=pYA#(v)
   pAnim(v)=40 : Animate p(v),3,1,Seq(10),0
  EndIf
  If pAnimTim(cyc)=69 Or pFalling(v)=1 Then MoveDrop(v)
 EndIf
 ;Backbreaker
 If pAnim(cyc)=126
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2,Seq(77),0 : Animate p(v),3,2,Seq(78),0
  If pAnimTim(cyc)=17 Then PlaySound sShuffle : PlaySound sPain(1)
  randy=Rnd(-1,pSkl(cyc)*2) ;fuck up
  If randy=<0 And pAnimTim(cyc)=35 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>10 And pAnimTim(cyc)=<40 Then MoveTurn(cyc,v,6) ;turning
  If pAnimTim(cyc)=57
   PlaySound sHit(5) : PlaySound sPain(3) : Pop(cyc,Rnd(2,7),0) : WeaponImpact(cyc,v)
   pHealth(v)=pHealth(v)-7 : pDT(v)=300-pHealth(v) : Scar(v,1)
   pHeat(cyc)=pHeat(cyc)+7 : pHeat(v)=pHeat(v)-1 : SpecialEffect(cyc,v)
  EndIf
  If pAnimTim(cyc)=82
   PlaySound Impact3 : PlaySound sFall : PlaySound sPain(Rnd(1,2)) : Smash(v,pProjX#(v),pProjZ#(v))
  EndIf
  If pAnimTim(cyc)=>107 ;leave
   EndMove(cyc,v)
   Revert(cyc) ;: Animate p(cyc),3,1,Seq(1),0 
   pYA#(v)=pYA#(v)+270 : pTA#(v)=pYA#(v)
   pAnim(v)=41 : Animate p(v),3,1,Seq(14),0
  EndIf
 EndIf
 ;Powerslam
 If pAnim(cyc)=127
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2,Seq(80),0 : Animate p(v),3,2,Seq(81),0
  If pAnimTim(cyc)=17 Then PlaySound sShuffle : PlaySound sPain(1)
  randy=Rnd(-1,pStr(cyc)*2) ;fuck up
  If randy=<0 And pAnimTim(cyc)=38 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>10 And pAnimTim(cyc)=<50 Then MoveTurn(cyc,v,6) ;turning
  If pAnimTim(cyc)=61
   PlaySound sHit(5) : PlaySound sPain(3) : PlaySound sFall : Pop(cyc,Rnd(2,7),0)
   Smash(cyc,pProjX#(cyc),pProjZ#(cyc)) : Smash(v,pProjX#(v),pProjZ#(v)) : WeaponImpact(cyc,v)
   pHealth(v)=pHealth(v)-7 : pDT(v)=300-pHealth(v) : Scar(v,1)
   pHeat(cyc)=pHeat(cyc)+7 : pHeat(v)=pHeat(v)-1 : SpecialEffect(cyc,v)
  EndIf
  If pAnimTim(cyc)=>97 ;leave
   EndMove(cyc,v)
   Revert(cyc) : Animate p(cyc),3,1,Seq(1),0 
   pYA#(v)=pYA#(v)+270 : pTA#(v)=pYA#(v)
   pAnim(v)=40 : Animate p(v),3,1,Seq(10),0
  EndIf
 EndIf
 ;HUG of death (MDKO)
 If pAnim(cyc)=128
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.8,Seq(82),0 : Animate p(v),3,1.8,Seq(83),0
  If pAnimTim(cyc)=15 Or pAnimTim(cyc)=100 Then PlaySound sShuffle
  If pAnimTim(cyc)=25 Then PlaySound sHit(3)
  If pAnimTim(cyc)=35 Then Pop(cyc,Rnd(2,10),0)
  If pAnimTim(cyc)=60 Then PlaySound sPain(1)
  randy=Rnd(-1,pSkl(cyc)) ;fuck up
  If randy=<0 And pAnimTim(cyc)=65 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>42 And pAnimTim(cyc)=<75 Then MoveTurn(cyc,v,7) ;turning
  If pAnimTim(cyc)=78
   PlaySound sFall : PlaySound sHit(5) : PlaySound sImpact3 : PlaySound sPain(3)
   Blade(v,2) : Scar(v,2) : Pop(cyc,Rnd(2,7),0) : WeaponImpact(cyc,v) 
   pHealth(v)=pHealth(v)-15 : pDT(v)=400-pHealth(v) : pDT(cyc)=Rnd(-10,(200-pHealth(cyc)))
   Smash(cyc,pProjX#(cyc),pProjZ#(cyc)) : Smash(v,pProjX#(v),pProjZ#(v))
   pHeat(cyc)=pHeat(cyc)+10 : pHeat(v)=pHeat(v)-1 : SpecialEffect(cyc,v)
  EndIf
  If pAnimTim(cyc)=>123 ;leave
   EndMove(cyc,v)
   Revert(cyc) : pReady(cyc)=0
   pYA#(cyc)=pYA#(v) : pTA#(cyc)=pYA#(cyc)
   pAnim(cyc)=40 : Animate p(cyc),3,1,Seq(10),0
   pYA#(v)=pYA#(v) : pTA#(v)=pYA#(v)
   pAnim(v)=40 : Animate p(v),3,1,Seq(10),0
  EndIf
 EndIf 
 ;throat toss
 If pAnim(cyc)=129
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1 : pExcusedEdge(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2.5,Seq(84),0 : Animate p(v),3,2.5,Seq(85),0
  If pAnimTim(cyc)=8 Then PlaySound sHit(3)
  If pAnimTim(cyc)=33 Then PlaySound sPain(1)
  If pAnimTim(cyc)=36 Then PlaySound sSwing
  randy=Rnd(-1,pStr(cyc)*2) ;fuck up
  If randy=<0 And pAnimTim(cyc)=37 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>14 And pAnimTim(cyc)=<30 Then MoveTurn(cyc,v,6) ;turning
  If (pAnimTim(cyc)=52 And pFalling(v)=0) Or (pAnimTim(cyc)=62 And pFalling(v)=1)
   PlaySound sFall : PlaySound sImpact3 : PlaySound sPain(Rnd(1,3)) : Scar(v,2) : Pop(cyc,Rnd(2,7),0)
   pHealth(v)=pHealth(v)-8 : pDT(v)=300-pHealth(v) : Smash(v,pProjX#(v),pProjZ#(v))
   pHeat(cyc)=pHeat(cyc)+8 : pHeat(v)=pHeat(v)-1 : SpecialEffect(cyc,v)
   If pY#(v)<wStage# Then pY#(v)=wGround#
  EndIf
  If pAnimTim(cyc)=>65 ;leave
   EndMove(cyc,v)
   Revert(cyc)
   pYA#(v)=pYA#(v)+180 : pTA#(v)=pYA#(v)
   pAnim(v)=40 : Animate p(v),3,1,Seq(10),0
  EndIf
  If pAnimTim(cyc)=48 Or pFalling(v)=1 Then MoveDrop(v)
 EndIf
 ;BIG chokeslam
 If pAnim(cyc)=130
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1 : pExcusedEdge(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2,Seq(86),0 : Animate p(v),3,2,Seq(87),0
  If pAnimTim(cyc)=10 Then PlaySound sHit(3)
  If pAnimTim(cyc)=42 Then PlaySound sPain(1)
  If pAnimTim(cyc)=52 Then Pop(cyc,Rnd(2,7),0)
  If pAnimTim(cyc)=74 Then PlaySound sSwing
  randy=Rnd(-1,pStr(cyc)) ;fuck up
  If randy=<0 And pAnimTim(cyc)=50 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>15 And pAnimTim(cyc)=<80 Then MoveTurn(cyc,v,6) ;turning
  If (pAnimTim(cyc)=82 And pFalling(v)=0) Or (pAnimTim(cyc)=94 And pFalling(v)=1)
   PlaySound sFall : PlaySound sImpact3 : PlaySound sPain(Rnd(2,3)) : Scar(v,2) : Pop(cyc,Rnd(2,7),0)
   pHealth(v)=pHealth(v)-13 : pDT(v)=400-pHealth(v) : Smash(v,pProjX#(v),pProjZ#(v))
   pHeat(cyc)=pHeat(cyc)+10 : pHeat(v)=pHeat(v)-1 : SpecialEffect(cyc,v) : WeaponImpact(cyc,v)
   If pY#(v)<wStage# Then pY#(v)=wGround#
  EndIf
  If pAnimTim(cyc)=>110 ;leave
   EndMove(cyc,v)
   Revert(cyc)
   pYA#(v)=pYA#(v)+180 : pTA#(v)=pYA#(v)
   pAnim(v)=40 : Animate p(v),3,1,Seq(10),0
  EndIf
  If pAnimTim(cyc)=79 Or pFalling(v)=1 Then MoveDrop(v)
 EndIf
 ;quick chokeslam
 If pAnim(cyc)=131
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1 : pExcusedEdge(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2,Seq(88),0 : Animate p(v),3,2,Seq(89),0
  If pAnimTim(cyc)=10 Then PlaySound sHit(3)
  If pAnimTim(cyc)=42 Then PlaySound sPain(1)
  If pAnimTim(cyc)=58 Then PlaySound sSwing
  randy=Rnd(-1,pStr(cyc)*2) ;fuck up
  If randy=<0 And pAnimTim(cyc)=45 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>15 And pAnimTim(cyc)=<50 Then MoveTurn(cyc,v,6) ;turning
  If (pAnimTim(cyc)=62 And pFalling(v)=0) Or (pAnimTim(cyc)=74 And pFalling(v)=1)
   PlaySound sFall : PlaySound sImpact3 : PlaySound sPain(Rnd(1,3)) : Scar(v,2) : Pop(cyc,Rnd(2,7),0)
   pHealth(v)=pHealth(v)-10 : pDT(v)=370-pHealth(v) : Smash(v,pProjX#(v),pProjZ#(v))
   pHeat(cyc)=pHeat(cyc)+8 : pHeat(v)=pHeat(v)-1 : SpecialEffect(cyc,v) : WeaponImpact(cyc,v)
   If pY#(v)<wStage# Then pY#(v)=wGround#
  EndIf
  If pAnimTim(cyc)=>90 ;leave
   EndMove(cyc,v)
   Revert(cyc)
   pYA#(v)=pYA#(v)+180 : pTA#(v)=pYA#(v)
   pAnim(v)=40 : Animate p(v),3,1,Seq(10),0
  EndIf
  If pAnimTim(cyc)=59 Or pFalling(v)=1 Then MoveDrop(v)
 EndIf
 ;leg trip
 If pAnim(cyc)=132
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1 : pExcusedEdge(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2.5,Seq(90),0 : Animate p(v),3,2.5,Seq(91),0
  If pAnimTim(cyc)=10 Then PlaySound sShuffle
  If pAnimTim(cyc)=24 Then PlaySound sPain(1)
  If pAnimTim(cyc)=37 Then PlaySound sSwing
  randy=Rnd(-1,pSkl(cyc)*3) ;fuck up
  If randy=<0 And pAnimTim(cyc)=35 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>13 And pAnimTim(cyc)=<31 Then MoveTurn(cyc,v,6) ;turning
  If (pAnimTim(cyc)=46 And pFalling(v)=0) Or (pAnimTim(cyc)=57 And pFalling(v)=1)
   PlaySound sFall : PlaySound sImpact3 : PlaySound sPain(Rnd(1,3)) : Scar(v,2) : Pop(cyc,Rnd(2,7),0)
   pHealth(v)=pHealth(v)-5 : pDT(v)=300-pHealth(v) : Smash(v,pProjX#(v),pProjZ#(v))
   pHeat(cyc)=pHeat(cyc)+6 : pHeat(v)=pHeat(v)-2 : SpecialEffect(cyc,v)
   If pY#(v)<wStage# Then pY#(v)=wGround#
  EndIf
  If pAnimTim(cyc)=>63 ;leave
   EndMove(cyc,v)
   Revert(cyc)
   pYA#(v)=pYA#(v)+180 : pTA#(v)=pYA#(v)
   pAnim(v)=40 : Animate p(v),3,1,Seq(10),0
  EndIf
  If pAnimTim(cyc)=42 Or pFalling(v)=1 Then MoveDrop(v)
 EndIf
 ;slingshot
 If pAnim(cyc)=133
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1 : pExcusedEdge(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2,Seq(92),0 : Animate p(v),3,2,Seq(93),0
  If pAnimTim(cyc)=10 Or pAnimTim(cyc)=80 Then PlaySound sShuffle
  If pAnimTim(cyc)=34 Or pAnimTim(cyc)=75 Then PlaySound sPain(1)
  If pAnimTim(cyc)=38 Or pAnimTim(cyc)=85 Then PlaySound sSwing
  If pAnimTim(cyc)=49 Then PlaySound sHit(3) : ProduceSound(sFall,8000,0.5)
  If pAnimTim(cyc)=80 Then ProduceSound(sFall,8000,0)
  randy=Rnd(-1,pSkl(cyc)*2) ;fuck up
  If randy=<0 And pAnimTim(cyc)=35 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>15 And pAnimTim(cyc)=<60 Then MoveTurn(cyc,v,5) ;turning
  If pAnimTim(cyc)=82 Then Smash(cyc,pProjX#(cyc),pProjZ#(cyc))
  If (pAnimTim(cyc)=105 And pFalling(v)=0) Or (pAnimTim(cyc)=110 And pFalling(v)=1)
   PlaySound sImpact3 : PlaySound sFall : PlaySound sPain(Rnd(2,3))
   Smash(v,pProjX#(v),pProjZ#(v)) : Pop(cyc,Rnd(2,7),0) : pDT(cyc)=Rnd(-10,(200-pHealth(cyc)))
   pHealth(v)=pHealth(v)-8 : pDT(v)=350-pHealth(v) : Scar(v,1) : Blade(v,8)
   pHeat(cyc)=pHeat(cyc)+10 : pHeat(v)=pHeat(v)-2 : SpecialEffect(cyc,v)
   If pY#(v)<wStage# Then pY#(v)=wGround#
  EndIf
  If pAnimTim(cyc)=>129 ;leave
   EndMove(cyc,v)
   Revert(cyc) : pReady(cyc)=0
   pYA#(cyc)=pYA#(v) : pTA#(cyc)=pYA#(cyc)
   pAnim(cyc)=40 : Animate p(cyc),3,1,Seq(10),0
   pYA#(v)=pYA#(v) : pTA#(v)=pYA#(v)
   pAnim(v)=41 : Animate p(v),3,1,Seq(14),0
  EndIf
  If pAnimTim(cyc)=100 Or pFalling(v)=1 Then MoveDrop(v)
 EndIf
 ;SIDE SLAM
 If pAnim(cyc)=134
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2,Seq(94),0 : Animate p(v),3,2,Seq(95),0
  If pAnimTim(cyc)=15 Then PlaySound sShuffle
  If pAnimTim(cyc)=60 Then PlaySound sPain(1)
  randy=Rnd(-1,pSkl(cyc)*2) ;fuck up
  If randy=<0 And pAnimTim(cyc)=65 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>20 And pAnimTim(cyc)=<66 Then MoveTurn(cyc,v,6) ;turning
  If pAnimTim(cyc)=75
   PlaySound sFall : PlaySound sHit(5) : PlaySound sImpact3 : PlaySound sPain(3)
   Scar(v,2) : Pop(cyc,Rnd(2,7),0) : WeaponImpact(cyc,v) 
   pHealth(v)=pHealth(v)-8 : pDT(v)=350-pHealth(v) : pDT(cyc)=Rnd(-10,(200-pHealth(cyc)))
   Smash(cyc,pProjX#(cyc),pProjZ#(cyc)) : Smash(v,pProjX#(v),pProjZ#(v))
   pHeat(cyc)=pHeat(cyc)+6 : pHeat(v)=pHeat(v)-1 : SpecialEffect(cyc,v)
  EndIf
  If pAnimTim(cyc)=>110 ;leave
   EndMove(cyc,v)
   Revert(cyc) : pReady(cyc)=0
   pYA#(cyc)=pYA#(v)+270 : pTA#(cyc)=pYA#(cyc)
   pAnim(cyc)=40 : Animate p(cyc),3,1,Seq(10),0
   pYA#(v)=pYA#(v)+270 : pTA#(v)=pYA#(v)
   pAnim(v)=40 : Animate p(v),3,1,Seq(10),0
  EndIf
 EndIf
 ;bulldog
 If pAnim(cyc)=135
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2.5,Seq(96),0 : Animate p(v),3,2.5,Seq(97),0
  If pAnimTim(cyc)=13 Then PlaySound sShuffle
  If pAnimTim(cyc)=41 Then PlaySound sPain(1) : PlaySound sSwing
  randy=Rnd(-1,pSkl(cyc)*2) ;fuck up
  If randy=<0 And pAnimTim(cyc)=38 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>17 And pAnimTim(cyc)=<40 Then MoveTurn(cyc,v,6) ;turning
  If pAnimTim(cyc)=56
   PlaySound sImpact3 : PlaySound sFall : PlaySound sPain(Rnd(2,3))
   Smash(v,pProjX#(v),pProjZ#(v)) : Smash(cyc,pProjX#(cyc),pProjZ#(cyc)) : WeaponImpact(cyc,v) 
   Pop(cyc,Rnd(2,7),0) : pDT(cyc)=Rnd(-10,(200-pHealth(cyc)))
   pHealth(v)=pHealth(v)-8 : pDT(v)=360-pHealth(v) : Scar(v,1) : Blade(v,2)
   pHeat(cyc)=pHeat(cyc)+6 : pHeat(v)=pHeat(v)-1 : SpecialEffect(cyc,v)
  EndIf
  If pAnimTim(cyc)=>94 ;leave
   EndMove(cyc,v)
   Revert(cyc) : pReady(cyc)=0
   pYA#(cyc)=pYA#(v)+180 : pTA#(cyc)=pYA#(cyc)
   pAnim(cyc)=40 : Animate p(cyc),3,1,Seq(10),0
   pYA#(v)=pYA#(v) : pTA#(v)=pYA#(v)
   pAnim(v)=41 : Animate p(v),3,1,Seq(14),0
  EndIf
 EndIf
 ;kiss of death!
 If pAnim(cyc)=136
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1 : pExcusedEdge(v)=1
  pSpeaking(cyc)=1 : pSpeaking(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2,Seq(98),0 : Animate p(v),3,2,Seq(99),0
  If pAnimTim(cyc)=6 Then PlaySound sShuffle
  If pAnimTim(cyc)=20 Then PlaySound sKiss
  If pAnimTim(cyc)=75 Then PlaySound sCough
  If pAnimTim(cyc)=35 Or pAnimTim(cyc)=50 Then PlaySound sPain(1) : Pop(cyc,Rnd(2,11),0)
  randy=Rnd(-1,pSkl(cyc)*3) ;fuck up
  If randy=<0 And pAnimTim(cyc)=40 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>22 And pAnimTim(cyc)=<68 Then MoveTurn(cyc,v,5) ;turning
  If (pAnimTim(cyc)=94 And pFalling(v)=0) Or (pAnimTim(cyc)=103 And pFalling(v)=1)
   PlaySound sFall : PlaySound sImpact3 : PlaySound sPain(Rnd(1,3)) : Scar(v,2) : Pop(cyc,Rnd(2,7),0)
   pHealth(v)=pHealth(v)-3 : pDT(v)=400-pHealth(v) : Smash(v,pProjX#(v),pProjZ#(v))
   pHeat(cyc)=pHeat(cyc)+12 : pHeat(v)=pHeat(v)-3 : SpecialEffect(cyc,v) : Blade(v,8)
   pSpeaking(cyc)=0 : pSpeaking(v)=0
   If pY#(v)<wStage# Then pY#(v)=wGround#
  EndIf
  If pAnimTim(cyc)=>106 ;leave
   EndMove(cyc,v)
   Revert(cyc)
   pYA#(v)=pYA#(v)+180 : pTA#(v)=pYA#(v)
   pAnim(v)=40 : Animate p(v),3,1,Seq(10),0
   pSpeaking(cyc)=0 : pSpeaking(v)=0
  EndIf
  If pAnimTim(cyc)=76 Or pFalling(v)=1 Then MoveDrop(v)
 EndIf
End Function

;END MOVE
Function EndMove(cyc,v)
   pYA#(cyc)=CleanAngle#(pYA#(cyc)+EntityYaw(pLimb(cyc,12)))
   pTA#(cyc)=pYA#(cyc)
   RotateEntity p(cyc),pXA#(cyc),pYA#(cyc),pZA#(cyc)
   ;pYA#(v)=CleanAngle#(pYA#(v)+EntityYaw(pLimb(v,12)))
   ;pTA#(v)=pYA#(v)
   ;RotateEntity p(v),pXA#(v),pYA#(v),pZA#(v)
   pAnimTim(cyc)=0 : pAnimTim(v)=0
   pProjection(cyc)=0 : pProjection(v)=0
   pX#(cyc)=pProjX#(cyc) : pZ#(cyc)=pProjZ#(cyc)
   pX#(v)=pProjX#(v) : pZ#(v)=pProjZ#(v)
   pOldX#(cyc)=pProjX#(cyc) : pOldZ#(cyc)=pProjZ#(cyc)
   pOldX#(v)=pProjX#(v) : pOldZ#(v)=pProjZ#(v)
   pExcusedWorld(cyc)=0 : pExcusedEdge(cyc)=0 : pExcusedPlays(cyc)=0 : pExcusedItems(cyc)=0
   pExcusedWorld(v)=0 : pExcusedEdge(v)=0 : pExcusedPlays(v)=0 : pExcusedItems(v)=0
   pGrappler(v)=0 : DropWeapon(cyc,3) : DropWeapon(v,2)
   pTouched(v)=cyc
   randy=Rnd(0,pSkl(cyc))
   If randy=0 Then pHP(cyc)=pHP(cyc)-1
End Function

;FUCK UP
Function FuckUp(cyc,v)
 If pSpecial(cyc)=0
  EndMove(cyc,v)
  PlaySound sShuffle : PlaySound sPain(Rnd(1,3)) : ProduceSound(sSwing,22000,0)
  Pop(v,Rnd(2,10),0)
  pHP(cyc)=0 : pDT(cyc)=Rnd(0,100) : pAnim(cyc)=Rnd(30,31) : pAnimTim(cyc)=-1
  pHP(v)=0 : pDT(v)=Rnd(0,100) : pAnim(v)=Rnd(30,31) : pAnimTim(v)=0
  pYA#(v)=Rnd(0,360) : Injure(cyc,50) : Injure(v,50)
  pHeat(cyc)=pHeat(cyc)-1 : pHeat(v)=pHeat(v)+1
  ;instant animation
  If pAnim(cyc)=30 Then Animate p(cyc),3,1,Seq(9),0 Else Animate p(cyc),3,1,Seq(13),0
  If pAnim(v)=30 Then Animate p(v),3,1,Seq(9),0 Else Animate p(v),3,1,Seq(13),0
 EndIf
End Function

;SPECIAL EFFECTS
Function SpecialEffect(cyc,v)
 If pSpecial(cyc)>0
  pHealth(v)=pHealth(v)-10 : pDT(v)=pDT(v)+100 : Pop(cyc,2,1)
  pHeat(v)=pHeat(v)-1 : pSpecial(cyc)=pSpecial(cyc)-Rnd(300,600)
  If pSpecial(cyc)=<2 Then pHeat(cyc)=30
 EndIf
 ;applause for any move
 randy=Rnd(0,5)
 If randy=0 Then Pop(cyc,10,0)
End Function

;MOVE DROP?
Function MoveDrop(cyc)
 If pProjZ#(cyc)<68 And optCage=0 ;pY#(pGrappler(cyc))=wStage# And 
  If pY#(cyc)=wStage# Then PlaySound sPain(4) : Pop(0,Rnd(8,9),0)
  If pProjZ#(cyc)>58 Then pZ#(cyc)=pZ#(cyc)-1
  If pY#(cyc)>wGround# Then pY#(cyc)=pY#(cyc)-1.5 : pFalling(cyc)=1 : pExcusedWorld(cyc)=1
  If pY#(cyc)<wGround#
   pHealth(cyc)=pHealth(cyc)-3 : pDT(cyc)=pDT(cyc)+50
   pY#(cyc)=wGround# : pExcusedWorld(cyc)=0
   If pProjZ#(cyc)>58 Or pZ#(cyc)>58 Then pZ#(cyc)=58
  EndIf
 EndIf
End Function