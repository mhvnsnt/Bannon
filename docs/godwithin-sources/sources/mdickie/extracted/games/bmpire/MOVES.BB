;//////////////////////////// BOOKING MPIRE - MOVES //////////////////////////

Function MoveAnims(cyc)
 ;GRAPPLE LUNGE
 If pAnim(cyc)=100
  pReady(cyc)=0 : pState(cyc)=-1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2.8,Seq(20),5 : pSting(cyc)=1
  If pAnimTim(cyc)>3 And pAnimTim(cyc)<22 And Isolated(cyc,5) Then MoveEntity p(cyc),0,0,0.5
  If pAnimTim(cyc)=12 Then ProduceSound(sSwing,22000,0.5)
  pX#(cyc)=EntityX(p(cyc)) : pZ#(cyc)=EntityZ(p(cyc))
  If pAnimTim(cyc)=>20 And pAnimTim(cyc)=<23 And pSting(cyc)=1
   For v=1 To no_plays
    If GrabViable(v)=1 And pGrappling(v)=0 And pGrappler(v)=0 And pSting(cyc)=1 
	 If InRange(cyc,v,2,4)=1
	  PlaySound sHit(3) : ProduceSound(sPain(1),16000,0)
	  pAnim(cyc)=101 : pAnimTim(cyc)=0
	  pGrappling(cyc)=v : pGrappler(v)=cyc
	  pAnim(v)=102 : pAnimTim(v)=0 : pSting(cyc)=0
	  pTouched(v)=cyc : pChecked(v)=0 : ClockInvader(cyc,v)
	  If pControl(v)=0 Or optAutoFoc=1 Then pFoc(v)=cyc
	  DropItem(v)
	 EndIf
	EndIf
   Next
  EndIf
  If pAnimTim(cyc)=>35 Then Revert(cyc)
 EndIf
 ;STANDING GRAPPLER
 If pAnim(cyc)=101
  v=pGrappling(cyc) : pFoc(cyc)=v : pFoc(v)=cyc : pGrappler(v)=cyc
  pReady(cyc)=0 : pReady(v)=0 : pState(cyc)=20 : pState(v)=21 : LoseGrapple(v)
  move=0
  If pRunUp(v)>1 move=movAnim(charMovWhip(pChar(cyc)))
  If pRunUp(v)>1 And pSpecial(cyc)>0 Then move=movAnim(charMovX(pChar(cyc))) 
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
  PlaceDummy(cyc,pYA#(cyc))
  MoveEntity dummy,0,0,11
  pX#(v)=EntityX(dummy) : pZ#(v)=EntityZ(dummy) : pY#(v)=pY#(cyc)
  PointEntity dummy,p(cyc)
  pYA#(v)=CleanAngle#(EntityYaw(dummy))
  If pAnimTim(cyc)=0 Then pExcusedPlays(cyc)=1 : pExcusedPlays(v)=1
  If pAnimTim(cyc)=1 Then pExcusedPlays(cyc)=0 : pExcusedPlays(v)=0
  EnforceBlocks(v)
  ;lose grip
  If pAnimTim(cyc)>5
   If InVicinity(cyc,v,13)=0 Or (cGrab(cyc)=1 And DirPressed(cyc)=0 And pAnimTim(cyc)>10) Or pAnim(v)=20 Or pAnim(v)=21 Or pAnim(v)=24
    ProduceSound(sShuffle,22050,0) : pAnim(cyc)=21 : pAnimTim(cyc)=-1 : pAnim(v)=20 : pAnimTim(v)=0
    pHP(v)=pHP(v)+Rnd(0,1) : pGrappler(v)=0 : pGrappling(cyc)=0
   EndIf
  EndIf
  ;*actions*
  If pAnimTim(cyc)>10
   ;find human moves
   If pControl(cyc)>0
    If cGrab(cyc)=1 And DirPressed(cyc)=1 Then move=112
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
    If pIntensity(cyc)<100 Then randy=Rnd(0,pIntensity(cyc)*3) Else randy=Rnd(-2,150)
    If arenaRopeType>0 Then randy=randy-3
    If (pJob(cyc)=1 Or pTeam(cyc)=pTeam(v)) And randy=>4 And randy=<15 Then randy=3
    If randy=<3 Then move=112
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
    If randy=>16 And randy=<20 And matchOTT=1 Then move=125 ;rumble help
    If pSpecial(cyc)>0 Then move=movAnim(charMovX(pChar(cyc)))
    If pSpecial(cyc)>0 And randy=<1 Then move=movAnim(charMovX(pChar(v)))
   EndIf
   ;break out
   If pControl(cyc)>0 Then chance=100 Else chance=125
   If optDiff=2 And pControl(v)=0 Then chance=100
   If optDiff=3 And pControl(v)=0 Then chance=75
   If optDiff=>4 And pControl(v)=0 Then chance=50
   If pSpecial(cyc)>0 Then chance=125
   If pSpecial(v)>0 Then chance=25
   If move>0 Then chance=chance/25
   ;If move>0 And optDiff=>5 Then chance=1
   If chance<1 Then chance=1
   randy=Rnd(0,chance)
   If randy=0
    ProduceSound(sShuffle,22050,0) : pAnim(cyc)=1 : pAnimTim(cyc)=-1
    pAnim(v)=Rnd(10,11) : pOldAnim(v)=0 : pAnimTim(v)=0
    pHP(v)=pHP(v)+Rnd(0,2) : pHeat(v)=pHeat(v)+5
    pGrappler(v)=0 : pGrappling(cyc)=0 : move=0
   EndIf
  EndIf
  ;move trigger
  If move>0
   If move=120 Or move=121 Or move=122 Or move=123 Or move=126 Or move=127 Or move=128 Or move=129 Or move=130 Or move=132
    If optMoveSet=1 Then move=125
   EndIf
   DropWeapon(cyc,6) : DropWeapon(v,2) : checker=0
   If move=112 Then checker=ThrowCheck(cyc)
   If checker>0 Then move=checker
   pAnim(cyc)=move : pAnimTim(cyc)=-1 : pState(cyc)=-1 : pReady(cyc)=0
   pAnim(v)=1 : pAnimTim(v)=0 : pState(v)=-1 : pReady(v)=0 : pGrappler(v)=0
   If move>100
    pAnimTim(cyc)=0 : pAnim(v)=103 : pAnimTim(v)=0 : pState(v)=-1 : pReady(v)=0
    pExcusedItems(cyc)=1 : pExcusedItems(v)=1
    pProjX#(cyc)=pX#(cyc) : pProjZ#(cyc)=pZ#(cyc) : pOldProjX#(cyc)=pX#(cyc) : pOldProjZ#(cyc)=pZ#(cyc)
    pProjX#(v)=pX#(v) : pProjZ#(v)=pZ#(v) : pOldProjX#(v)=pX#(v) : pOldProjZ#(v)=pZ#(v)
    PositionEntity p(v),pX#(cyc),pY#(cyc),pZ#(cyc)
    RotateEntity p(v),0,pYA#(cyc),0
    pX#(v)=EntityX(p(v)) : pZ#(v)=EntityZ(p(v)) : pYA#(v)=EntityYaw(p(v)) : pTA#(v)=EntityYaw(p(v))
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
 ;//////////////////////// MANIPULATIVE MOVES ////////////////////////////
.ManipMoves
 ;THROW INTO RING
 If pAnim(cyc)=110
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pExcusedWorld(cyc)=1 : pExcusedWorld(v)=1
  pProjection(cyc)=1 : pProjection(v)=2
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.5,Seq(110),0 : Animate p(v),3,1.5,Seq(111),0
  If pAnimTim(cyc)=20 Or pAnimTim(cyc)=45 Or pAnimTim(cyc)=55 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=24 Or pAnimTim(cyc)=40 Or pAnimTim(cyc)=60 Then PlaySound sStep1
  If pAnimTim(cyc)=29 Then PlaySound sSwing
  If pAnimTim(cyc)=40 
   If pYA#(cyc)=0 Then TouchRope(cyc,9,1) ;top
   If pYA#(cyc)=270 Then TouchRope(cyc,10,1) ;right
   If pYA#(cyc)=180 Then TouchRope(cyc,11,1) ;bottom
   If pYA#(cyc)=90 Then TouchRope(cyc,12,1) ;left
  EndIf
  If pAnimTim(cyc)=>64
   pDT(v)=pDT(v)+50 : entScore=entScore+3
   EndMove(cyc,v) : Revert(cyc)
   Animate p(cyc),3,1,Seq(1),0
   pYA#(v)=pYA#(v)+90 : pY#(v)=wStage# : pAnim(v)=40
   Animate p(v),3,1,Seq(10),0
  EndIf
 EndIf
 ;THROW OUT OF RING
 If pAnim(cyc)=111
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pExcusedWorld(cyc)=1 : pExcusedWorld(v)=1
  pProjection(cyc)=1 : pProjection(v)=2
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.5,Seq(112),0 : Animate p(v),3,1.5,Seq(113),0
  If pAnimTim(cyc)=15 Or pAnimTim(cyc)=45 Or pAnimTim(cyc)=55 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=24 Or pAnimTim(cyc)=40 Or pAnimTim(cyc)=60 Then PlaySound sStep1
  If pAnimTim(cyc)=29 Then PlaySound sSwing
  If pAnimTim(cyc)=55 Then ProduceSound(sPain(1),16000,0) : ProduceSound(sFall,8000,0.5)
  If pAnimTim(cyc)=22 
   If pYA#(cyc)=180 Then TouchRope(cyc,1,1) : TouchRope(cyc,5,1) : TouchRope(cyc,9,1) ;top
   If pYA#(cyc)=90 Then TouchRope(cyc,2,1) : TouchRope(cyc,6,1) : TouchRope(cyc,10,1) ;right
   If pYA#(cyc)=0 Then TouchRope(cyc,3,1) : TouchRope(cyc,7,1) : TouchRope(cyc,11,1) ;bottom
   If pYA#(cyc)=270 Then TouchRope(cyc,4,1) : TouchRope(cyc,8,1) : TouchRope(cyc,12,1) ;left
  EndIf
  If pAnimTim(cyc)=65 Then Smash(v,pProjX#(v),pProjZ#(v))
  If pAnimTim(cyc)=70
   PlaySound sFall : PlaySound sImpact3 : PlaySound sPain(Rnd(1,3)) : Scar(v,1) : entScore=entScore+6
   pDT(v)=pDT(v)+100 : pHealth(v)=pHealth(v)-3 : pHeat(v)=pHeat(v)-5 : Pop(cyc,Rnd(2,7),0)
  EndIf
  If pAnimTim(cyc)=>90
   EndMove(cyc,v) : Revert(cyc)
   Animate p(cyc),3,1,Seq(1),0
   pYA#(v)=pYA#(v)+90 : pY#(v)=wGround# : pAnim(v)=41
   Animate p(v),3,1,Seq(14),0
  EndIf
 EndIf
 ;IRISH WHIP
 If pAnim(cyc)=112
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.5,Seq(114),0 : Animate p(v),3,1.5,Seq(115),0
  If pAnimTim(cyc)=15 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=38 Then PlaySound sSwing
  If pAnimTim(cyc)=30 Or pAnimTim(cyc)=40 Or pAnimTim(cyc)=50 Then PlaySound sStep1
  randy=Rnd(0-matchOTT,pSkl(cyc)/5) ;fuck up
  If randy=<0 And pAnimTim(cyc)=37 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=47
   pGrappling(cyc)=0 : pGrappler(v)=0 : pDazeTim(v)=0
   pExcusedPlays(v)=0 : pExcusedItems(v)=0 : pExcusedWorld(v)=0
   EndProjection(v) : pAnim(v)=2 : pAnimTim(v)=0 : pRunUp(v)=3
   PositionEntity p(v),pX#(v),pY#(v),pZ#(v)
   MoveEntity p(v),-1,0,1.75
   pX#(v)=EntityX(p(v)) : pZ#(v)=EntityZ(p(v)) 
   pOldX#(v)=pX#(v) : pOldZ#(v)=pZ#(v)
   PositionEntity p(v),pX#(v),pY#(v),pZ#(v)
   Animate p(v),1,4,Seq(3),0
   entScore=entScore+3
  EndIf
  If pAnimTim(cyc)=>60
   EndMove(cyc,v) : Revert(cyc)
   Animate p(cyc),3,1,Seq(1),0
  EndIf
 EndIf
 ;//////////////////////// REGULAR MOVES ////////////////////////////
.RegularMoves
 ;THROW
 If pAnim(cyc)=120
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1 : pExcusedEdge(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.75,Seq(23),0 : Animate p(v),3,1.75,Seq(24),0
  randy=Rnd(0-matchOTT,pSkl(cyc)/5) ;fuck up
  If randy=<0 And pAnimTim(cyc)=10 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=25 And v>0
   PlaySound sFall : PlaySound sImpact3 : PlaySound sPain(Rnd(1,3)) : Scar(v,2) : Pop(cyc,Rnd(2,7),0)
   pHealth(v)=pHealth(v)-3 : pDT(v)=260-pHealth(v) : Smash(v,pProjX#(v),pProjZ#(v))
   pHeat(cyc)=pHeat(cyc)+6 : pHeat(v)=pHeat(v)-3 :  SpecialEffect(cyc,v) : entScore=entScore+5
  EndIf
  If pAnimTim(cyc)=>42
   EndMove(cyc,v) : Revert(cyc) : pAnim(v)=41
   Animate p(cyc),3,1,Seq(1),0
   If v>0 Then Animate p(v),3,1,Seq(14),0
  EndIf
  If v>0 Then MoveFallCheck(15,25,cyc,v,5,42)
 EndIf
 ;powerbomb
 If pAnim(cyc)=121
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1 : pExcusedEdge(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.5,Seq(25),0 : Animate p(v),3,1.5,Seq(26),0
  If pAnimTim(cyc)=22 Then PlaySound sPain(2)
  randy=Rnd(0-matchOTT,pStr(cyc)/20) ;fuck up
  If randy=<0 And pAnimTim(cyc)=40 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>25 And pAnimTim(cyc)=<60 Then MoveTurn(cyc,v,8) ;turning
  If pAnimTim(cyc)=68 And v>0
   PlaySound sFall : PlaySound sImpact3 : PlaySound sHit(5)
   PlaySound sPain(Rnd(1,3)) : Scar(v,3) : Pop(cyc,Rnd(2,10),1) : entScore=entScore+20
   pHealth(v)=pHealth(v)-12 : pDT(v)=360-pHealth(v) : Smash(v,pProjX#(v),pProjZ#(v))
   pHeat(cyc)=pHeat(cyc)+12 : pHeat(v)=pHeat(v)-3 : SpecialEffect(cyc,v) : ShakeRing(cyc)
  EndIf
  If pAnimTim(cyc)=>90 ;leave
   EndMove(cyc,v) : Revert(cyc)
   pYA#(v)=pYA#(v)+180 : pTA#(v)=pYA#(v) : pAnim(v)=40
   If v>0 Then Animate p(v),3,1,Seq(10),0
  EndIf
  If v>0 Then MoveFallCheck(55,65,cyc,v,1,45)
 EndIf
 ;spear
 If pAnim(cyc)=122
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.5,Seq(40),0 : Animate p(v),3,1.5,Seq(41),0
  If pAnimTim(cyc)=22 Then PlaySound sHit(3) : PlaySound sPain(3) : WeaponImpact(cyc,v) : Pop(cyc,Rnd(2,7),0)
  randy=Rnd(0,pStr(cyc)/10) ;fuck up
  If randy=<0 And pAnimTim(cyc)=25 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>23 And pAnimTim(cyc)=<30 Then MoveTurn(cyc,v,5) ;turning
  If pAnimTim(cyc)=36
   PlaySound sFall : PlaySound sImpact3 : PlaySound sPain(Rnd(1,3)) : Scar(v,2)
   pHealth(v)=pHealth(v)-6 : pDT(v)=310-pHealth(v) : Smash(v,pProjX#(v),pProjZ#(v))
   pHeat(cyc)=pHeat(cyc)+10 : pHeat(v)=pHeat(v)-3 : SpecialEffect(cyc,v) : ShakeRing(cyc)
   entScore=entScore+8
  EndIf
  If pAnimTim(cyc)=>75 ;leave
   EndMove(cyc,v)
   Revert(cyc) : Animate p(cyc),3,1,Seq(1),0
   pYA#(v)=pYA#(v)+180 : pTA#(v)=pYA#(v)
   pAnim(v)=40 : Animate p(v),3,1,Seq(10),0
  EndIf
 EndIf
 ;headlock
 If pAnim(cyc)=123
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.8,Seq(42),0 : Animate p(v),3,1.8,Seq(43),0
  If pAnimTim(cyc)=30 Then ProduceSound(sSwing,22000,0)
  If pAnimTim(cyc)=35 
   PlaySound sHit(1) : PlaySound sPain(2) : Blade(v,3) : WeaponImpact(cyc,v)
   pHealth(v)=pHealth(v)-4 : pDT(v)=260-pHealth(v) : Pop(cyc,Rnd(2,8),0)
   pHeat(cyc)=pHeat(cyc)+8 : pHeat(v)=pHeat(v)-3 : SpecialEffect(cyc,v)
   entScore=entScore+5
  EndIf
  If pAnimTim(cyc)=50
   PlaySound sFall : PlaySound sPain(Rnd(1,2)) : Scar(v,1) : Smash(v,pProjX#(v),pProjZ#(v))
  EndIf
  If pAnimTim(cyc)=>70 ;leave
   EndMove(cyc,v)
   Revert(cyc)
   pYA#(v)=pYA#(v)+180 : pTA#(v)=pYA#(v)
   pAnim(v)=40 : Animate p(v),3,1,Seq(10),0
  EndIf
 EndIf
 ;press slam
 If pAnim(cyc)=124
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1 : pExcusedEdge(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.5,Seq(44),0 : Animate p(v),3,1.5,Seq(45),0
  If pAnimTim(cyc)=23 Or pAnimTim(cyc)=44 Then ProduceSound(sPain(1),16000,0)
  randy=Rnd(0-matchOTT,pStr(cyc)/20) ;fuck up
  If randy=<0 And pAnimTim(cyc)=43 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>30 And pAnimTim(cyc)=<60 Then MoveTurn(cyc,v,5) ;turning
  If pAnimTim(cyc)=76 And v>0
   PlaySound sFall : PlaySound sImpact3 : PlaySound sPain(Rnd(1,3)) : Scar(v,3) : Pop(cyc,Rnd(2,10),1)
   pHealth(v)=pHealth(v)-10 : pDT(v)=310-pHealth(v) : Smash(v,pProjX#(v),pProjZ#(v))
   pHeat(cyc)=pHeat(cyc)+12 : pHeat(v)=pHeat(v)-3 : SpecialEffect(cyc,v) : ShakeRing(cyc)
   entScore=entScore+20
  EndIf
  If pAnimTim(cyc)=>100 ;leave
   EndMove(cyc,v) : Revert(cyc)
   pYA#(v)=pYA#(v)+0 : pTA#(v)=pYA#(v) : pAnim(v)=40 
   If v>0 Then Animate p(v),3,1,Seq(10),0
  EndIf
  If v>0 Then MoveFallCheck(68,75,cyc,v,4,43)
 EndIf
 ;body slam
 If pAnim(cyc)=125
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1 : pExcusedEdge(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.5,Seq(46),0 : Animate p(v),3,1.5,Seq(47),0
  If pAnimTim(cyc)=23 Then ProduceSound(sPain(1),16000,0)
  randy=Rnd(0-matchOTT,pStr(cyc)/10) ;fuck up
  If randy=<0 And pAnimTim(cyc)=26 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>15 And pAnimTim(cyc)=<33 Then MoveTurn(cyc,v,10) ;turning
  If pAnimTim(cyc)=50 And v>0
   PlaySound sFall : PlaySound sImpact3 : PlaySound sPain(Rnd(1,3)) : Scar(v,3) : Pop(cyc,Rnd(2,7),0)
   pHealth(v)=pHealth(v)-5 : pDT(v)=270-pHealth(v) : Smash(v,pProjX#(v),pProjZ#(v))
   pHeat(cyc)=pHeat(cyc)+8 : pHeat(v)=pHeat(v)-3 : SpecialEffect(cyc,v) : ShakeRing(cyc)
   entScore=entScore+10
  EndIf
  If pAnimTim(cyc)=>73 ;leave
   EndMove(cyc,v) : Revert(cyc)
   pYA#(v)=pYA#(v)+0 : pTA#(v)=pYA#(v) : pAnim(v)=40
   If v>0 Then Animate p(v),3,1,Seq(10),0
  EndIf
  If v>0 Then MoveFallCheck(40,48,cyc,v,3,40)
 EndIf
 ;back body drop
 If pAnim(cyc)=126
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1 : pExcusedEdge(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.5,Seq(48),0 : Animate p(v),3,1.5,Seq(49),0
  If pAnimTim(cyc)=21 Then ProduceSound(sPain(1),16000,0)
  randy=Rnd(0-matchOTT,pStr(cyc)/10) ;fuck up
  If randy=<0 And pAnimTim(cyc)=20 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>10 And pAnimTim(cyc)=<30 Then MoveTurn(cyc,v,8) ;turning
  If pAnimTim(cyc)=41 And v>0
   PlaySound sFall : PlaySound sImpact3 : PlaySound sPain(Rnd(1,3)) : Scar(v,2) : Pop(cyc,Rnd(2,7),0)
   pHealth(v)=pHealth(v)-6 : pDT(v)=290-pHealth(v) : Smash(v,pProjX#(v),pProjZ#(v))
   pHeat(cyc)=pHeat(cyc)+10 : pHeat(v)=pHeat(v)-3 : SpecialEffect(cyc,v) : ShakeRing(cyc)
   entScore=entScore+10
  EndIf
  If pAnimTim(cyc)=>65 ;leave
   EndMove(cyc,v) : Revert(cyc)
   Animate p(cyc),3,1,Seq(1),0
   pYA#(v)=pYA#(v)+180 : pTA#(v)=pYA#(v) : pAnim(v)=40
   If v>0 Then Animate p(v),3,1,Seq(10),0
  EndIf
  If v>0 Then MoveFallCheck(30,40,cyc,v,2,43)
 EndIf
 ;push
 If pAnim(cyc)=127
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.5,Seq(50),0 : Animate p(v),3,1.5,Seq(51),0
  If pAnimTim(cyc)=21 Then PlaySound sHit(3) : ProduceSound(sPain(1),16000,0) : WeaponImpact(cyc,v)
  If pAnimTim(cyc)=36
   PlaySound sFall : PlaySound sImpact3 : PlaySound sPain(Rnd(1,3)) : Scar(v,2) : Pop(cyc,Rnd(2,7),0)
   pHealth(v)=pHealth(v)-3 : pDT(v)=210-pHealth(v) : Smash(v,pProjX#(v),pProjZ#(v))
   pHeat(cyc)=pHeat(cyc)+8 : pHeat(v)=pHeat(v)-4 : SpecialEffect(cyc,v) : entScore=entScore+5
  EndIf
  If pAnimTim(cyc)=>53 ;leave
   EndMove(cyc,v) : Revert(cyc)
   pYA#(v)=pYA#(v)+180 : pTA#(v)=pYA#(v)
   pAnim(v)=40 : Animate p(v),3,1,Seq(10),0
  EndIf
 EndIf
 ;headbutt
 If pAnim(cyc)=128
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2,Seq(52),0 : Animate p(v),3,2,Seq(53),0
  If pAnimTim(cyc)=27 
   PlaySound sImpact2 : PlaySound sHit(5) : PlaySound sPain(3) : Pop(cyc,Rnd(2,7),0)
   pHealth(v)=pHealth(v)-5 : pDT(v)=300-pHealth(v) : Blade(v,3) : entScore=entScore+5
   pHeat(cyc)=pHeat(cyc)+10 : pHeat(v)=pHeat(v)-3 : SpecialEffect(cyc,v)
  EndIf
  If pAnimTim(cyc)=>5 And pAnimTim(cyc)=<18 Then MoveTurn(cyc,v,5) ;turning
  If pAnimTim(cyc)=42
   PlaySound sFall : PlaySound sPain(Rnd(1,2)) : Scar(v,1) : Smash(v,pProjX#(v),pProjZ#(v))
  EndIf
  If pAnimTim(cyc)=>57 ;leave
   EndMove(cyc,v) : Revert(cyc)
   pYA#(v)=pYA#(v)+180 : pTA#(v)=pYA#(v)
   pAnim(v)=40 : Animate p(v),3,1,Seq(10),0
  EndIf
 EndIf
 ;groin kick
 If pAnim(cyc)=129
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2.5,Seq(60),0 : Animate p(v),3,2.5,Seq(61),0
  If pAnimTim(cyc)=22 
   PlaySound sHit(5) : PlaySound sPain(3) : PlaySound sBleed : Pop(cyc,Rnd(2,9),0)
   pHealth(v)=pHealth(v)-6 : pDT(v)=260-pHealth(v) : Scar(v,1) : entScore=entScore+5
   pHeat(cyc)=pHeat(cyc)+10 : pHeat(v)=pHeat(v)-5 : SpecialEffect(cyc,v)
  EndIf
  If pAnimTim(cyc)=>5 And pAnimTim(cyc)=<15 Then MoveTurn(cyc,v,5) ;turning
  If pAnimTim(cyc)=41
   PlaySound sFall : PlaySound sPain(Rnd(1,2)) : Smash(v,pProjX#(v),pProjZ#(v))
  EndIf
  If pAnimTim(cyc)=>60 ;leave
   EndMove(cyc,v) : Revert(cyc) 
   pYA#(v)=pYA#(v)+180 : pTA#(v)=pYA#(v)
   pAnim(v)=41 : Animate p(v),3,1,Seq(14),0
  EndIf
 EndIf
 ;snapmare
 If pAnim(cyc)=130
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2.2,Seq(62),0 : Animate p(v),3,2.2,Seq(63),0
  If pAnimTim(cyc)=25 Then ProduceSound(sPain(1),16000,0)
  randy=Rnd(0,pSkl(cyc)/5) ;fuck up
  If randy=<0 And pAnimTim(cyc)=35 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>25 And pAnimTim(cyc)=<42 Then MoveTurn(cyc,v,6) ;turning
  If pAnimTim(cyc)=46
   PlaySound sFall : PlaySound sImpact3 : PlaySound sPain(Rnd(1,3)) : Scar(v,2) : WeaponImpact(cyc,v)
   pHealth(v)=pHealth(v)-4 : pDT(v)=260-pHealth(v) : Smash(v,pProjX#(v),pProjZ#(v)) : Pop(cyc,Rnd(2,7),0)
   pHeat(cyc)=pHeat(cyc)+5 : pHeat(v)=pHeat(v)-3 : SpecialEffect(cyc,v) : ShakeRing(cyc)
   entScore=entScore+8
  EndIf
  If pAnimTim(cyc)=>62 ;leave
   EndMove(cyc,v) : Revert(cyc)
   Animate p(cyc),3,1,Seq(1),0
   pYA#(v)=pYA#(v)+180 : pTA#(v)=pYA#(v)
   pAnim(v)=40 : Animate p(v),3,1,Seq(10),0
  EndIf
 EndIf
 ;belly2belly slam
 If pAnim(cyc)=131
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.8,Seq(70),0 : Animate p(v),3,1.8,Seq(71),0
  If pAnimTim(cyc)=12 Then PlaySound sHit(3)
  If pAnimTim(cyc)=32 Then ProduceSound(sPain(1),16000,0)
  randy=Rnd(0,pSkl(cyc)/10) ;fuck up
  If randy=<0 And pAnimTim(cyc)=40 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>12 And pAnimTim(cyc)=<35 Then MoveTurn(cyc,v,8) ;turning
  If pAnimTim(cyc)=52
   PlaySound sFall : PlaySound sHit(5) : PlaySound sPain(Rnd(1,3)) : Scar(v,2) : Pop(cyc,Rnd(2,7),0)
   pHealth(v)=pHealth(v)-7 : pDT(v)=310-pHealth(v) : Smash(v,pProjX#(v),pProjZ#(v)) : ShakeRing(cyc)
   pHeat(cyc)=pHeat(cyc)+9 : pHeat(v)=pHeat(v)-3 : SpecialEffect(cyc,v) : WeaponImpact(cyc,v)
   entScore=entScore+12
  EndIf
  If pAnimTim(cyc)=>98 ;leave
   EndMove(cyc,v) : Revert(cyc)
   pYA#(v)=pYA#(v)-90 : pTA#(v)=pYA#(v)
   pAnim(v)=40 : Animate p(v),3,1,Seq(10),0
  EndIf
 EndIf
 ;stunner
 If pAnim(cyc)=132
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2.5,Seq(58),0 : Animate p(v),3,2.5,Seq(59),0
  If pAnimTim(cyc)=15 Then PlaySound sHit(3) : PlaySound sPain(3)
  If pAnimTim(cyc)=>50 And pAnimTim(cyc)=<57 Then MoveTurn(cyc,v,5) ;turning
  randy=Rnd(0,pSkl(cyc)/25) ;fuck up
  If randy=<0 And pAnimTim(cyc)=45 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=60
   PlaySound sFall : PlaySound sHit(5) : PlaySound sPain(Rnd(1,2)) : Blade(v,2) : WeaponImpact(cyc,v)
   pHealth(v)=pHealth(v)-12 : pDT(v)=350-pHealth(v) : Smash(cyc,pProjX#(cyc),pProjZ#(cyc)) : Pop(cyc,Rnd(2,10),1)
   pHeat(cyc)=pHeat(cyc)+12 : pHeat(v)=pHeat(v)-3 : SpecialEffect(cyc,v) : ShakeRing(cyc)
   entScore=entScore+20
  EndIf
  If pAnimTim(cyc)=85
   PlaySound sImpact3 : PlaySound sFall : PlaySound sPain(Rnd(1,2))
   Scar(v,1) : Smash(v,pProjX#(v),pProjZ#(v))
  EndIf
  If pAnimTim(cyc)=>118 ;leave
   EndMove(cyc,v) : Revert(cyc)
   pYA#(v)=pYA#(v)+180 : pTA#(v)=pYA#(v)
   pAnim(v)=40 : Animate p(v),3,1,Seq(10),0
  EndIf
 EndIf
 ;belly-2-belly suplex
 If pAnim(cyc)=133
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1 : pExcusedEdge(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2.5,Seq(64),0 : Animate p(v),3,2.5,Seq(65),0
  If pAnimTim(cyc)=5 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=22 Then ProduceSound(sPain(1),16000,0)
  randy=Rnd(0-matchOTT,pSkl(cyc)/10) ;fuck up
  If randy=<0 And pAnimTim(cyc)=32 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>5 And pAnimTim(cyc)=<30 Then MoveTurn(cyc,v,6) ;turning
  If pAnimTim(cyc)=47 And v>0
   PlaySound sFall : PlaySound sImpact3 : PlaySound sPain(Rnd(1,3)) : Scar(v,2)
   pHealth(v)=pHealth(v)-8 : pDT(v)=325-pHealth(v) : Pop(cyc,Rnd(2,7),0)
   Smash(cyc,pProjX#(cyc),pProjZ#(cyc)) : Smash(v,pProjX#(v),pProjZ#(v))
   pHeat(cyc)=pHeat(cyc)+10 : pHeat(v)=pHeat(v)-3 : SpecialEffect(cyc,v) : ShakeRing(cyc)
   entScore=entScore+15
  EndIf
  If pAnimTim(cyc)=>66 ;leave
   EndMove(cyc,v)
   Revert(cyc) : pReady(cyc)=0
   pYA#(cyc)=pYA#(cyc)+180 : pTA#(cyc)=pYA#(cyc)
   pAnim(cyc)=40 : Animate p(cyc),3,1,Seq(10),0
   pYA#(v)=pYA#(v)+180 : pTA#(v)=pYA#(v) : pAnim(v)=40 
   If v>0 Then Animate p(v),3,1,Seq(10),0
  EndIf
  If v>0 Then MoveFallCheck(35,41,cyc,v,2,40)
 EndIf
 ;DDT
 If pAnim(cyc)=134
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2,Seq(73),0 : Animate p(v),3,2,Seq(74),0
  If pAnimTim(cyc)=10 Then ProduceSound(sShuffle,22050,0)
  randy=Rnd(0,pSkl(cyc)/5) ;fuck up
  If randy=<0 And pAnimTim(cyc)=30 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>10 And pAnimTim(cyc)=<35 Then MoveTurn(cyc,v,8) ;turning
  If pAnimTim(cyc)=42
   PlaySound sHit(5) : PlaySound sFall : PlaySound sPain(Rnd(2,3)) : Pop(cyc,Rnd(2,7),0)
   Smash(cyc,pProjX#(cyc),pProjZ#(cyc)) : Smash(v,pProjX#(v),pProjZ#(v)) : WeaponImpact(cyc,v)
   pHealth(v)=pHealth(v)-9 : pDT(v)=310-pHealth(v) : Scar(v,1) : Blade(v,5) : entScore=entScore+12
   pHeat(cyc)=pHeat(cyc)+9 : pHeat(v)=pHeat(v)-3 : SpecialEffect(cyc,v) : ShakeRing(cyc)
  EndIf
  If pAnimTim(cyc)=>108 ;leave
   EndMove(cyc,v) : Revert(cyc)
   Animate p(cyc),3,1,Seq(1),0 
   pYA#(v)=pYA#(v) : pTA#(v)=pYA#(v)
   pAnim(v)=41 : Animate p(v),3,1,Seq(14),0
  EndIf
 EndIf
 ;hurricanranna
 If pAnim(cyc)=135
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1 : pExcusedEdge(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2.5,Seq(75),0 : Animate p(v),3,2.5,Seq(76),0
  If pAnimTim(cyc)=10 Then ProduceSound(sPain(1),16000,0)
  If pAnimTim(cyc)=26 Then ProduceSound(sShuffle,22050,0) : PlaySound sHit(3)
  randy=Rnd(0-matchOTT,pAgl(cyc)/15) ;fuck up
  If randy=<0 And pAnimTim(cyc)=38 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>25 And pAnimTim(cyc)=<68 Then MoveTurn(cyc,v,6) ;turning
  If pAnimTim(cyc)=72 And v>0
   PlaySound sFall : PlaySound sImpact3 : PlaySound sPain(Rnd(1,3)) : Scar(v,2)
   pHealth(v)=pHealth(v)-12 : pDT(v)=350-pHealth(v) : ShakeRing(cyc) : Pop(cyc,Rnd(2,10),1)
   Smash(cyc,pProjX#(cyc),pProjZ#(cyc)) : Smash(v,pProjX#(v),pProjZ#(v)) : entScore=entScore+20
   pHeat(cyc)=pHeat(cyc)+12 : pHeat(v)=pHeat(v)-3 : SpecialEffect(cyc,v)
  EndIf
  If pAnimTim(cyc)=>105 ;leave
   EndMove(cyc,v) : Revert(cyc)
   Animate p(cyc),3,1,Seq(1),0
   pYA#(v)=pYA#(v)+180 : pTA#(v)=pYA#(v) : pAnim(v)=40
   If v>0 Then Animate p(v),3,1,Seq(10),0
  EndIf
  If v>0 Then MoveFallCheck(60,70,cyc,v,2,45)
 EndIf
 ;Backbreaker
 If pAnim(cyc)=136
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2,Seq(77),0 : Animate p(v),3,2,Seq(78),0
  If pAnimTim(cyc)=17 Then ProduceSound(sShuffle,22050,0) : ProduceSound(sPain(1),16000,0)
  randy=Rnd(0,pSkl(cyc)/10) ;fuck up
  If randy=<0 And pAnimTim(cyc)=35 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>10 And pAnimTim(cyc)=<40 Then MoveTurn(cyc,v,6) ;turning
  If pAnimTim(cyc)=57
   PlaySound sHit(5) : PlaySound sPain(3) : Pop(cyc,Rnd(2,7),0) : WeaponImpact(cyc,v)
   pHealth(v)=pHealth(v)-7 : pDT(v)=300-pHealth(v) : Scar(v,1) : entScore=entScore+10
   pHeat(cyc)=pHeat(cyc)+9 : pHeat(v)=pHeat(v)-3 : SpecialEffect(cyc,v)
  EndIf
  If pAnimTim(cyc)=82
   PlaySound Impact3 : PlaySound sFall : PlaySound sPain(Rnd(1,2)) : Smash(v,pProjX#(v),pProjZ#(v))
  EndIf
  If pAnimTim(cyc)=>107 ;leave
   EndMove(cyc,v) : Revert(cyc)
   pYA#(v)=pYA#(v)+270 : pTA#(v)=pYA#(v)
   pAnim(v)=41 : Animate p(v),3,1,Seq(14),0
  EndIf
 EndIf
 ;Powerslam
 If pAnim(cyc)=137
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2,Seq(80),0 : Animate p(v),3,2,Seq(81),0
  If pAnimTim(cyc)=17 Then ProduceSound(sShuffle,22050,0) : ProduceSound(sPain(1),16000,0)
  randy=Rnd(0,pStr(cyc)/10) ;fuck up
  If randy=<0 And pAnimTim(cyc)=38 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>10 And pAnimTim(cyc)=<50 Then MoveTurn(cyc,v,6) ;turning
  If pAnimTim(cyc)=61
   PlaySound sHit(5) : PlaySound sPain(3) : PlaySound sFall : Pop(cyc,Rnd(2,7),0)
   Smash(cyc,pProjX#(cyc),pProjZ#(cyc)) : Smash(v,pProjX#(v),pProjZ#(v)) : WeaponImpact(cyc,v)
   pHealth(v)=pHealth(v)-7 : pDT(v)=300-pHealth(v) : Scar(v,1) : ShakeRing(cyc)
   pHeat(cyc)=pHeat(cyc)+9 : pHeat(v)=pHeat(v)-3 : SpecialEffect(cyc,v) : entScore=entScore+10
  EndIf
  If pAnimTim(cyc)=>97 ;leave
   EndMove(cyc,v) : Revert(cyc)
   Animate p(cyc),3,1,Seq(1),0 
   pYA#(v)=pYA#(v)+270 : pTA#(v)=pYA#(v)
   pAnim(v)=40 : Animate p(v),3,1,Seq(10),0
  EndIf
 EndIf
 ;HUG of death (MDKO)
 If pAnim(cyc)=138
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.8,Seq(82),0 : Animate p(v),3,1.8,Seq(83),0
  If pAnimTim(cyc)=15 Or pAnimTim(cyc)=100 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=23 Then ProduceSound(sHit(3),11000,0)
  If pAnimTim(cyc)=35 Then Pop(cyc,Rnd(2,10),0)
  If pAnimTim(cyc)=60 Then ProduceSound(sPain(1),16000,0)
  randy=Rnd(0,pSkl(cyc)/25) ;fuck up
  If randy=<0 And pAnimTim(cyc)=65 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>42 And pAnimTim(cyc)=<75 Then MoveTurn(cyc,v,7) ;turning
  If pAnimTim(cyc)=78
   PlaySound sFall : PlaySound sHit(5) : PlaySound sImpact3 : PlaySound sPain(3)
   Blade(v,2) : Scar(v,2) : Pop(cyc,Rnd(2,10),1) : WeaponImpact(cyc,v) 
   pHealth(v)=pHealth(v)-15 : pDT(v)=345-pHealth(v) : ShakeRing(cyc)
   Smash(cyc,pProjX#(cyc),pProjZ#(cyc)) : Smash(v,pProjX#(v),pProjZ#(v))
   pHeat(cyc)=pHeat(cyc)+12 : pHeat(v)=pHeat(v)-3 : SpecialEffect(cyc,v)
   entScore=entScore+15
  EndIf
  If pAnimTim(cyc)=>123 ;leave
   EndMove(cyc,v) : Revert(cyc) : pReady(cyc)=0
   pYA#(cyc)=pYA#(v) : pTA#(cyc)=pYA#(cyc)
   pAnim(cyc)=40 : Animate p(cyc),3,1,Seq(10),0
   pYA#(v)=pYA#(v) : pTA#(v)=pYA#(v)
   pAnim(v)=40 : Animate p(v),3,1,Seq(10),0
  EndIf
 EndIf 
 ;throat toss
 If pAnim(cyc)=139
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1 : pExcusedEdge(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2.5,Seq(84),0 : Animate p(v),3,2.5,Seq(85),0
  If pAnimTim(cyc)=8 Then PlaySound sHit(3)
  If pAnimTim(cyc)=33 Then ProduceSound(sPain(1),16000,0)
  If pAnimTim(cyc)=36 Then PlaySound sSwing
  randy=Rnd(0-matchOTT,pStr(cyc)/10) ;fuck up
  If randy=<0 And pAnimTim(cyc)=37 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>14 And pAnimTim(cyc)=<30 Then MoveTurn(cyc,v,6) ;turning
  If pAnimTim(cyc)=52 And v>0
   PlaySound sFall : PlaySound sImpact3 : PlaySound sPain(Rnd(1,3)) : Scar(v,2) : Pop(cyc,Rnd(2,7),0)
   pHealth(v)=pHealth(v)-8 : pDT(v)=310-pHealth(v) : Smash(v,pProjX#(v),pProjZ#(v))
   pHeat(cyc)=pHeat(cyc)+10 : pHeat(v)=pHeat(v)-3 : SpecialEffect(cyc,v) : ShakeRing(cyc)
   entScore=entScore+15
  EndIf
  If pAnimTim(cyc)=>65 ;leave
   EndMove(cyc,v) : Revert(cyc)
   pYA#(v)=pYA#(v)+180 : pTA#(v)=pYA#(v) : pAnim(v)=40
   If v>0 Then Animate p(v),3,1,Seq(10),0
  EndIf
  If v>0 Then MoveFallCheck(37,46,cyc,v,1,42)
 EndIf
 ;BIG chokeslam
 If pAnim(cyc)=140
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1 : pExcusedEdge(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2,Seq(86),0 : Animate p(v),3,2,Seq(87),0
  If pAnimTim(cyc)=10 Then PlaySound sHit(3)
  If pAnimTim(cyc)=42 Then ProduceSound(sPain(1),16000,0)
  If pAnimTim(cyc)=52 Then Pop(cyc,Rnd(2,7),0)
  If pAnimTim(cyc)=74 Then PlaySound sSwing
  randy=Rnd(0-matchOTT,pStr(cyc)/20) ;fuck up
  If randy=<0 And pAnimTim(cyc)=50 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>15 And pAnimTim(cyc)=<80 Then MoveTurn(cyc,v,6) ;turning
  If pAnimTim(cyc)=82 And v>0
   PlaySound sFall : PlaySound sImpact3 : PlaySound sPain(Rnd(2,3)) : Scar(v,2) : Pop(cyc,Rnd(2,10),1)
   pHealth(v)=pHealth(v)-13 : pDT(v)=350-pHealth(v) : Smash(v,pProjX#(v),pProjZ#(v)) : ShakeRing(cyc)
   pHeat(cyc)=pHeat(cyc)+12 : pHeat(v)=pHeat(v)-3 : SpecialEffect(cyc,v) : WeaponImpact(cyc,v)
   entScore=entScore+20
  EndIf
  If pAnimTim(cyc)=>110 ;leave
   EndMove(cyc,v) : Revert(cyc)
   pYA#(v)=pYA#(v)+180 : pTA#(v)=pYA#(v) : pAnim(v)=40
   If v>0 Then Animate p(v),3,1,Seq(10),0
  EndIf
  If v>0 Then MoveFallCheck(70,75,cyc,v,1,45)
 EndIf
 ;quick chokeslam
 If pAnim(cyc)=141
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2,Seq(88),0 : Animate p(v),3,2,Seq(89),0
  If pAnimTim(cyc)=10 Then PlaySound sHit(3)
  If pAnimTim(cyc)=42 Then ProduceSound(sPain(1),16000,0)
  If pAnimTim(cyc)=58 Then PlaySound sSwing
  randy=Rnd(0,pStr(cyc)/10) ;fuck up
  If randy=<0 And pAnimTim(cyc)=45 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>15 And pAnimTim(cyc)=<50 Then MoveTurn(cyc,v,6) ;turning
  If pAnimTim(cyc)=62
   PlaySound sFall : PlaySound sImpact3 : PlaySound sPain(Rnd(1,3)) : Scar(v,2) : Pop(cyc,Rnd(2,7),0)
   pHealth(v)=pHealth(v)-10 : pDT(v)=310-pHealth(v) : Smash(v,pProjX#(v),pProjZ#(v)) : ShakeRing(cyc)
   pHeat(cyc)=pHeat(cyc)+10 : pHeat(v)=pHeat(v)-3 : SpecialEffect(cyc,v) : WeaponImpact(cyc,v)
   entScore=entScore+15
  EndIf
  If pAnimTim(cyc)=>90 ;leave
   EndMove(cyc,v) : Revert(cyc)
   pYA#(v)=pYA#(v)+180 : pTA#(v)=pYA#(v)
   pAnim(v)=40 : Animate p(v),3,1,Seq(10),0
  EndIf
 EndIf
 ;leg trip
 If pAnim(cyc)=142
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1 : pExcusedEdge(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2.5,Seq(90),0 : Animate p(v),3,2.5,Seq(91),0
  If pAnimTim(cyc)=10 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=24 Then ProduceSound(sPain(1),16000,0)
  If pAnimTim(cyc)=37 Then PlaySound sSwing
  randy=Rnd(0-matchOTT,pSkl(cyc)/5) ;fuck up
  If randy=<0 And pAnimTim(cyc)=35 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>13 And pAnimTim(cyc)=<31 Then MoveTurn(cyc,v,6) ;turning
  If pAnimTim(cyc)=46 And v>0
   PlaySound sFall : PlaySound sImpact3 : PlaySound sPain(Rnd(1,3)) : Scar(v,2) : Pop(cyc,Rnd(2,7),0)
   pHealth(v)=pHealth(v)-5 : pDT(v)=220-pHealth(v) : Smash(v,pProjX#(v),pProjZ#(v))
   pHeat(cyc)=pHeat(cyc)+8 : pHeat(v)=pHeat(v)-2 : SpecialEffect(cyc,v) : ShakeRing(cyc)
   entScore=entScore+5
  EndIf
  If pAnimTim(cyc)=>63 ;leave
   EndMove(cyc,v) : Revert(cyc)
   pYA#(v)=pYA#(v)+180 : pTA#(v)=pYA#(v) : pAnim(v)=40 
   If v>0 Then Animate p(v),3,1,Seq(10),0
  EndIf
  If v>0 Then MoveFallCheck(35,40,cyc,v,1,40)
 EndIf
 ;slingshot
 If pAnim(cyc)=143
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1 : pExcusedEdge(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2,Seq(92),0 : Animate p(v),3,2,Seq(93),0
  If pAnimTim(cyc)=10 Or pAnimTim(cyc)=80 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=34 Or pAnimTim(cyc)=75 Then ProduceSound(sPain(1),16000,0)
  If pAnimTim(cyc)=38 Or pAnimTim(cyc)=85 Then PlaySound sSwing
  If pAnimTim(cyc)=49 Then PlaySound sHit(3) : ProduceSound(sFall,8000,0.5)
  If pAnimTim(cyc)=80 Then ProduceSound(sFall,8000,0)
  randy=Rnd(0-matchOTT,pSkl(cyc)/10) ;fuck up
  If randy=<0 And pAnimTim(cyc)=35 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>15 And pAnimTim(cyc)=<60 Then MoveTurn(cyc,v,5) ;turning
  If pAnimTim(cyc)=82 Then Smash(cyc,pProjX#(cyc),pProjZ#(cyc))
  If pAnimTim(cyc)=105 And v>0
   PlaySound sImpact3 : PlaySound sFall : PlaySound sPain(Rnd(2,3))
   Smash(v,pProjX#(v),pProjZ#(v)) : Pop(cyc,Rnd(2,7),0) : ShakeRing(cyc)
   pHealth(v)=pHealth(v)-8 : pDT(v)=275-pHealth(v) : Scar(v,1) : Blade(v,8)
   pHeat(cyc)=pHeat(cyc)+12 : pHeat(v)=pHeat(v)-2 : SpecialEffect(cyc,v)
   entScore=entScore+12
  EndIf
  If pAnimTim(cyc)=>129 ;leave
   EndMove(cyc,v) : Revert(cyc) : pReady(cyc)=0
   pYA#(cyc)=pYA#(v) : pTA#(cyc)=pYA#(cyc)
   pAnim(cyc)=40 : Animate p(cyc),3,1,Seq(10),0
   pYA#(v)=pYA#(v) : pTA#(v)=pYA#(v) : pAnim(v)=41
   If v>0 Then Animate p(v),3,1,Seq(14),0
  EndIf
  If v>0 Then MoveFallCheck(80,90,cyc,v,5,40)
 EndIf
 ;SIDE SLAM
 If pAnim(cyc)=144
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2,Seq(94),0 : Animate p(v),3,2,Seq(95),0
  If pAnimTim(cyc)=15 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=60 Then ProduceSound(sPain(1),16000,0)
  randy=Rnd(0,pStr(cyc)/10) ;fuck up
  If randy=<0 And pAnimTim(cyc)=65 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>20 And pAnimTim(cyc)=<66 Then MoveTurn(cyc,v,6) ;turning
  If pAnimTim(cyc)=75
   PlaySound sFall : PlaySound sHit(5) : PlaySound sImpact3 : PlaySound sPain(3)
   Scar(v,2) : Pop(cyc,Rnd(2,7),0) : WeaponImpact(cyc,v) : entScore=entScore+12 
   pHealth(v)=pHealth(v)-8 : pDT(v)=300-pHealth(v) : ShakeRing(cyc)
   Smash(cyc,pProjX#(cyc),pProjZ#(cyc)) : Smash(v,pProjX#(v),pProjZ#(v))
   pHeat(cyc)=pHeat(cyc)+10 : pHeat(v)=pHeat(v)-3 : SpecialEffect(cyc,v)
  EndIf
  If pAnimTim(cyc)=>110 ;leave
   EndMove(cyc,v) : Revert(cyc) : pReady(cyc)=0
   pYA#(cyc)=pYA#(v)+270 : pTA#(cyc)=pYA#(cyc)
   pAnim(cyc)=40 : Animate p(cyc),3,1,Seq(10),0
   pYA#(v)=pYA#(v)+270 : pTA#(v)=pYA#(v)
   pAnim(v)=40 : Animate p(v),3,1,Seq(10),0
  EndIf
 EndIf
 ;bulldog
 If pAnim(cyc)=145
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2.5,Seq(96),0 : Animate p(v),3,2.5,Seq(97),0
  If pAnimTim(cyc)=13 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=41 Then ProduceSound(sPain(1),16000,0) : PlaySound sSwing
  randy=Rnd(0,pSkl(cyc)/10) ;fuck up
  If randy=<0 And pAnimTim(cyc)=38 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>17 And pAnimTim(cyc)=<40 Then MoveTurn(cyc,v,6) ;turning
  If pAnimTim(cyc)=56
   PlaySound sImpact3 : PlaySound sFall : PlaySound sPain(Rnd(2,3))
   Smash(v,pProjX#(v),pProjZ#(v)) : Smash(cyc,pProjX#(cyc),pProjZ#(cyc))
   Pop(cyc,Rnd(2,7),0) : ShakeRing(cyc) : WeaponImpact(cyc,v) : entScore=entScore+10
   pHealth(v)=pHealth(v)-8 : pDT(v)=310-pHealth(v) : Scar(v,1) : Blade(v,2)
   pHeat(cyc)=pHeat(cyc)+10 : pHeat(v)=pHeat(v)-3 : SpecialEffect(cyc,v)
  EndIf
  If pAnimTim(cyc)=>88 ;leave
   EndMove(cyc,v) : Revert(cyc) : pReady(cyc)=0
   pYA#(cyc)=pYA#(v)+180 : pTA#(cyc)=pYA#(cyc)
   pAnim(cyc)=40 : Animate p(cyc),3,1,Seq(10),0
   pYA#(v)=pYA#(v) : pTA#(v)=pYA#(v)
   pAnim(v)=41 : Animate p(v),3,1,Seq(14),0
  EndIf
 EndIf
 ;kiss of death!
 If pAnim(cyc)=146
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1
  pSpeaking(cyc)=1 : pSpeaking(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2,Seq(98),0 : Animate p(v),3,2,Seq(99),0
  If pAnimTim(cyc)=6 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=20 Then PlaySound sKiss : entScore=entScore+10
  If pAnimTim(cyc)=75 Then PlaySound sCough
  If pAnimTim(cyc)=35 Or pAnimTim(cyc)=50 Then ProduceSound(sPain(1),16000,0) : Pop(cyc,Rnd(2,11),0)
  randy=Rnd(0,pSkl(cyc)/5) ;fuck up
  If randy=<0 And pAnimTim(cyc)=40 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>22 And pAnimTim(cyc)=<68 Then MoveTurn(cyc,v,5) ;turning
  If pAnimTim(cyc)=94
   PlaySound sFall : PlaySound sImpact3 : PlaySound sPain(Rnd(1,3)) : Scar(v,2) : Pop(cyc,Rnd(2,7),0)
   pHealth(v)=pHealth(v)-2 : pDT(v)=200-pHealth(v) : Smash(v,pProjX#(v),pProjZ#(v))
   pHeat(cyc)=pHeat(cyc)+10 : pHeat(v)=pHeat(v)-5 : SpecialEffect(cyc,v)
   pSpeaking(cyc)=0 : pSpeaking(v)=0 : entScore=entScore+10
  EndIf
  If pAnimTim(cyc)=>106 ;leave
   EndMove(cyc,v) : Revert(cyc)
   pYA#(v)=pYA#(v)+180 : pTA#(v)=pYA#(v)
   pAnim(v)=40 : Animate p(v),3,1,Seq(10),0
   pSpeaking(cyc)=0 : pSpeaking(v)=0
  EndIf
 EndIf
 ;STALLING SUPLEX
 If pAnim(cyc)=147
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1 : pExcusedEdge(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2,Seq(174),0 : Animate p(v),3,2,Seq(175),0
  If pAnimTim(cyc)=5 Or pAnimTim(cyc)=33 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=50 Then ProduceSound(sPain(1),16000,0)
  If pAnimTim(cyc)=80 Then PlaySound sPain(2)
  If pAnimTim(cyc)=85 Then Pop(cyc,Rnd(2,10),0)
  randy=Rnd(0-matchOTT,pSkl(cyc)/10) ;fuck up
  If randy=<0 And pAnimTim(cyc)=60 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>60 And pAnimTim(cyc)=<120 Then MoveTurn(cyc,v,5) ;turning
  If pAnimTim(cyc)=125 Then PlaySound sSwing
  If pAnimTim(cyc)=133 Then Smash(cyc,pProjX#(cyc),pProjZ#(cyc)) : Smash(v,pProjX#(v),pProjZ#(v))
  If pAnimTim(cyc)=135 And v>0
   PlaySound sFall : PlaySound sHit(3) : PlaySound sImpact3
   PlaySound sPain(Rnd(1,3)) : Scar(v,2) : Pop(cyc,Rnd(2,7),0) : entScore=entScore+15
   pHealth(v)=pHealth(v)-12 : pDT(v)=310-pHealth(v) : WeaponImpact(cyc,v)
   pHeat(cyc)=pHeat(cyc)+15 : pHeat(v)=pHeat(v)-3 : SpecialEffect(cyc,v) : ShakeRing(cyc)
  EndIf
  If pAnimTim(cyc)=135 And v=0 Then PlaySound sFall
  If pAnimTim(cyc)=>162 ;leave
   EndMove(cyc,v)
   Revert(cyc) : pReady(cyc)=0
   pAnim(cyc)=40
   pYA#(v)=pYA#(v)+180 : pTA#(v)=pYA#(v) : pAnim(v)=40 
   If v>0 Then Animate p(v),3,1,Seq(10),0
  EndIf
  If v>0 Then MoveFallCheck(124,132,cyc,v,2,42)
 EndIf
 ;REGULAR SUPLEX
 If pAnim(cyc)=148
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1 : pExcusedEdge(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2,Seq(176),0 : Animate p(v),3,2,Seq(177),0
  If pAnimTim(cyc)=5 Or pAnimTim(cyc)=33 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=50 Then ProduceSound(sPain(1),16000,0)
  randy=Rnd(0-matchOTT,pSkl(cyc)/10) ;fuck up
  If randy=<0 And pAnimTim(cyc)=60 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>55 And pAnimTim(cyc)=<80 Then MoveTurn(cyc,v,6) ;turning
  If pAnimTim(cyc)=86 Then PlaySound sSwing
  If pAnimTim(cyc)=91 Then Smash(cyc,pProjX#(cyc),pProjZ#(cyc)) : Smash(v,pProjX#(v),pProjZ#(v))
  If pAnimTim(cyc)=93 And v>0
   PlaySound sFall : PlaySound sImpact3 : PlaySound sPain(Rnd(1,3)) : Scar(v,2) : Pop(cyc,Rnd(2,7),0)
   pHealth(v)=pHealth(v)-8 : pDT(v)=285-pHealth(v) : WeaponImpact(cyc,v) : entScore=entScore+10
   pHeat(cyc)=pHeat(cyc)+10 : pHeat(v)=pHeat(v)-3 : SpecialEffect(cyc,v) : ShakeRing(cyc)
  EndIf
  If pAnimTim(cyc)=93 And v=0 Then PlaySound sFall
  If pAnimTim(cyc)=>122 ;leave
   EndMove(cyc,v)
   Revert(cyc) : pReady(cyc)=0
   pAnim(cyc)=40
   pYA#(v)=pYA#(v)+180 : pTA#(v)=pYA#(v) : pAnim(v)=40 
   If v>0 Then Animate p(v),3,1,Seq(10),0
  EndIf
  If v>0 Then MoveFallCheck(75,85,cyc,v,2,42)
 EndIf
 ;SNAP SUPLEX
 If pAnim(cyc)=149
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1 : pExcusedEdge(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,3,Seq(178),0 : Animate p(v),3,3,Seq(179),0
  If pAnimTim(cyc)=5 Or pAnimTim(cyc)=25 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=36 Then ProduceSound(sPain(1),16000,0)
  randy=Rnd(0-matchOTT,pSkl(cyc)/10) ;fuck up
  If randy=<0 And pAnimTim(cyc)=40 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>35 And pAnimTim(cyc)=<50 Then MoveTurn(cyc,v,6) ;turning
  If pAnimTim(cyc)=50 Then PlaySound sSwing
  If pAnimTim(cyc)=56 Then Smash(cyc,pProjX#(cyc),pProjZ#(cyc)) : Smash(v,pProjX#(v),pProjZ#(v))
  If pAnimTim(cyc)=57 And v>0
   PlaySound sFall : PlaySound sImpact3 : PlaySound sPain(Rnd(1,3)) : Scar(v,2) : Pop(cyc,Rnd(2,7),0)
   pHealth(v)=pHealth(v)-8 : pDT(v)=285-pHealth(v) : WeaponImpact(cyc,v) : entScore=entScore+10
   pHeat(cyc)=pHeat(cyc)+10 : pHeat(v)=pHeat(v)-3 : SpecialEffect(cyc,v) : ShakeRing(cyc)
  EndIf
  If pAnimTim(cyc)=57 And v=0 Then PlaySound sFall
  If pAnimTim(cyc)=>75 ;leave
   EndMove(cyc,v)
   Revert(cyc) : pReady(cyc)=0
   pAnim(cyc)=40
   pYA#(v)=pYA#(v)+180 : pTA#(v)=pYA#(v) : pAnim(v)=40 
   If v>0 Then Animate p(v),3,1,Seq(10),0
  EndIf
  If v>0 Then MoveFallCheck(45,55,cyc,v,2,42)
 EndIf
 ;STALLING BRAINBUSTER
 If pAnim(cyc)=150
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1 : pExcusedEdge(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2,Seq(184),0 : Animate p(v),3,2,Seq(185),0
  If pAnimTim(cyc)=5 Or pAnimTim(cyc)=34 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=50 Then ProduceSound(sPain(1),16000,0)
  If pAnimTim(cyc)=78 Then PlaySound sPain(2)
  If pAnimTim(cyc)=83 Then Pop(cyc,Rnd(2,10),0)
  randy=Rnd(0-matchOTT,pSkl(cyc)/15) ;fuck up
  If randy=<0 And pAnimTim(cyc)=58 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>58 And pAnimTim(cyc)=<118 Then MoveTurn(cyc,v,5) ;turning
  If pAnimTim(cyc)=123 Then PlaySound sSwing
  If pAnimTim(cyc)=131 Then Smash(cyc,pProjX#(cyc),pProjZ#(cyc)) : Smash(v,pProjX#(v),pProjZ#(v))
  If pAnimTim(cyc)=133 And v>0
   PlaySound sFall : PlaySound sHit(5) : PlaySound sImpact3
   PlaySound sPain(3) : Blade(v,10) : Scar(v,2) : Pop(cyc,Rnd(2,10),1) : entScore=entScore+18
   pHealth(v)=pHealth(v)-15 : pDT(v)=325-pHealth(v) : WeaponImpact(cyc,v)
   pHeat(cyc)=pHeat(cyc)+15 : pHeat(v)=pHeat(v)-3 : SpecialEffect(cyc,v) : ShakeRing(cyc)
  EndIf
  If pAnimTim(cyc)=133 And v=0 Then PlaySound sFall
  If pAnimTim(cyc)=>164 ;leave
   EndMove(cyc,v)
   Revert(cyc) : pReady(cyc)=0 : pAnim(cyc)=40 
   Animate p(cyc),3,1,Seq(10),0
   pYA#(v)=pYA#(v)+180 : pTA#(v)=pYA#(v) : pAnim(v)=40 
   If v>0 Then Animate p(v),3,1,Seq(10),0
  EndIf
  If v>0 Then MoveFallCheck(122,130,cyc,v,2,42)
 EndIf
 ;REGULAR BRAINBUSTER
 If pAnim(cyc)=151
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1 : pExcusedEdge(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2,Seq(186),0 : Animate p(v),3,2,Seq(187),0
  If pAnimTim(cyc)=5 Or pAnimTim(cyc)=33 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=50 Then ProduceSound(sPain(1),16000,0)
  randy=Rnd(0-matchOTT,pSkl(cyc)/15) ;fuck up
  If randy=<0 And pAnimTim(cyc)=60 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>55 And pAnimTim(cyc)=<80 Then MoveTurn(cyc,v,6) ;turning
  If pAnimTim(cyc)=86 Then PlaySound sSwing
  If pAnimTim(cyc)=91 Then Smash(cyc,pProjX#(cyc),pProjZ#(cyc)) : Smash(v,pProjX#(v),pProjZ#(v))
  If pAnimTim(cyc)=93 And v>0
   PlaySound sFall : PlaySound sImpact3 : PlaySound sHit(2) : entScore=entScore+12
   PlaySound sPain(3) : Blade(v,10) : Scar(v,2) : Pop(cyc,Rnd(2,10),1)
   pHealth(v)=pHealth(v)-10 : pDT(v)=300-pHealth(v) : WeaponImpact(cyc,v)
   pHeat(cyc)=pHeat(cyc)+10 : pHeat(v)=pHeat(v)-3 : SpecialEffect(cyc,v) : ShakeRing(cyc)
  EndIf
  If pAnimTim(cyc)=93 And v=0 Then PlaySound sFall
  If pAnimTim(cyc)=>125 ;leave
   EndMove(cyc,v)
   Revert(cyc) : pReady(cyc)=0 : pAnim(cyc)=40 
   Animate p(cyc),3,1,Seq(10),0
   pYA#(v)=pYA#(v)+180 : pTA#(v)=pYA#(v) : pAnim(v)=40 
   If v>0 Then Animate p(v),3,1,Seq(10),0
  EndIf
  If v>0 Then MoveFallCheck(75,85,cyc,v,2,42)
 EndIf
 ;REVERSE SUPLEX
 If pAnim(cyc)=152
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1 : pExcusedEdge(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2,Seq(188),0 : Animate p(v),3,2,Seq(189),0
  If pAnimTim(cyc)=5 Or pAnimTim(cyc)=33 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=50 Then ProduceSound(sPain(1),16000,0)
  randy=Rnd(0-matchOTT,pSkl(cyc)/10) ;fuck up
  If randy=<0 And pAnimTim(cyc)=60 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>55 And pAnimTim(cyc)=<90 Then MoveTurn(cyc,v,5) ;turning
  If pAnimTim(cyc)=105 Then PlaySound sSwing
  If pAnimTim(cyc)=113 Then Smash(cyc,pProjX#(cyc),pProjZ#(cyc)) : Smash(v,pProjX#(v),pProjZ#(v))
  If pAnimTim(cyc)=115 And v>0
   PlaySound sFall : PlaySound sImpact3 : PlaySound sHit(5) : entScore=entScore+12
   PlaySound sPain(3) : Blade(v,5) : Scar(v,2) : Pop(cyc,Rnd(2,7),0)
   pHealth(v)=pHealth(v)-10 : pDT(v)=300-pHealth(v) : WeaponImpact(cyc,v)
   pHeat(cyc)=pHeat(cyc)+10 : pHeat(v)=pHeat(v)-3 : SpecialEffect(cyc,v) : ShakeRing(cyc)
  EndIf
  If pAnimTim(cyc)=115 And v=0 Then PlaySound sFall
  If pAnimTim(cyc)=>136 ;leave
   EndMove(cyc,v)
   pYA#(cyc)=pYA#(cyc)+180 : pTA#(cyc)=pYA#(cyc) : pAnim(cyc)=41
   Animate p(cyc),3,1,Seq(14),0
   pYA#(v)=pYA#(v) : pTA#(v)=pYA#(v) : pAnim(v)=41
   If v>0 Then Animate p(v),3,1,Seq(14),0
  EndIf
  If v>0 Then MoveFallCheck(103,110,cyc,v,6,42)
 EndIf
 ;ROCK BOTTOM
 If pAnim(cyc)=153
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.9,Seq(204),0 : Animate p(v),3,1.9,Seq(205),0
  If pAnimTim(cyc)=24 Then PlaySound sHit(3)
  If pAnimTim(cyc)=30 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=46 Then ProduceSound(sPain(1),16000,0)
  If pAnimTim(cyc)=55 Then PlaySound sSwing
  randy=Rnd(0,pSkl(cyc)/25) ;fuck up
  If randy=<0 And pAnimTim(cyc)=59 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>42 And pAnimTim(cyc)=<64 Then MoveTurn(cyc,v,6) ;turning
  If pAnimTim(cyc)=73
   PlaySound sFall : PlaySound sImpact3 : PlaySound sHit(5) : PlaySound sPain(3)
   pHealth(v)=pHealth(v)-15 : pDT(v)=350-pHealth(v) : Pop(cyc,Rnd(2,10),1)
   Smash(v,pProjX#(v),pProjZ#(v)) : Scar(v,2) : WeaponImpact(cyc,v) : ShakeRing(cyc)
   pHeat(cyc)=pHeat(cyc)+10 : pHeat(v)=pHeat(v)-3 : SpecialEffect(cyc,v)
   entScore=entScore+20
  EndIf
  If pAnimTim(cyc)=>100 ;leave
   EndMove(cyc,v) : pAnimTim(cyc)=-2
   pYA#(cyc)=pYA#(cyc)+180 : pTA#(cyc)=pYA#(cyc) : pAnim(cyc)=41
   Animate p(cyc),3,1,Seq(14),0
   pYA#(v)=pYA#(v)+180 : pTA#(v)=pYA#(v)
   pAnim(v)=40 : Animate p(v),3,1,Seq(10),0
  EndIf
 EndIf
 ;PEDIGREE
 If pAnim(cyc)=154
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.6,Seq(206),0 : Animate p(v),3,1.6,Seq(207),0
  If pAnimTim(cyc)=10 Or pAnimTim(cyc)=35 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=20 Then PlaySound sStep1
  If pAnimTim(cyc)=48 Then ProduceSound(sPain(1),16000,0) : PlaySound sSwing
  randy=Rnd(0,pSkl(cyc)/25) ;fuck up
  If randy=<0 And pAnimTim(cyc)=52 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>45 And pAnimTim(cyc)=<65 Then MoveTurn(cyc,v,6) ;turning
  If pAnimTim(cyc)=70
   PlaySound sFall : PlaySound sImpact3 : PlaySound sHit(5)
   PlaySound sPain(3) : Blade(v,5) : Scar(v,2) : Pop(cyc,Rnd(2,10),1)
   pHealth(v)=pHealth(v)-15 : pDT(v)=350-pHealth(v) : WeaponImpact(cyc,v)
   pHeat(cyc)=pHeat(cyc)+10 : pHeat(v)=pHeat(v)-3 : SpecialEffect(cyc,v) : ShakeRing(cyc)
   Smash(cyc,pProjX#(cyc),pProjZ#(cyc)) : Smash(v,pProjX#(v),pProjZ#(v))
   entScore=entScore+20
  EndIf
  If pAnimTim(cyc)=>110 ;leave
   EndMove(cyc,v) : Revert(cyc)
   Animate p(cyc),3,1,Seq(1),0 
   pYA#(v)=pYA#(v) : pTA#(v)=pYA#(v) : pAnim(v)=41
   If v>0 Then Animate p(v),3,1,Seq(14),0
  EndIf
 EndIf
 ;JUMPING PILEDRIVER
 If pAnim(cyc)=155
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2,Seq(208),0 : Animate p(v),3,2,Seq(209),0
  If pAnimTim(cyc)=7 Or pAnimTim(cyc)=25 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=15 Then PlaySound sStep1
  If pAnimTim(cyc)=45 Then ProduceSound(sPain(1),16000,0)
  If pAnimTim(cyc)=70 Then PlaySound sSwing
  randy=Rnd(0,pSkl(cyc)/18) ;fuck up
  If randy=<0 And pAnimTim(cyc)=55 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>47 And pAnimTim(cyc)=<79 Then MoveTurn(cyc,v,10) ;turning
  If pAnimTim(cyc)=82
   PlaySound sFall : PlaySound sImpact3 : PlaySound sHit(5) : entScore=entScore+15
   PlaySound sPain(3) : Blade(v,5) : Scar(v,2) : Pop(cyc,Rnd(2,10),0)
   pHealth(v)=pHealth(v)-12 : pDT(v)=325-pHealth(v) : WeaponImpact(cyc,v)
   pHeat(cyc)=pHeat(cyc)+10 : pHeat(v)=pHeat(v)-3 : SpecialEffect(cyc,v) : ShakeRing(cyc)
   Smash(cyc,pProjX#(cyc),pProjZ#(cyc)) : Smash(v,pProjX#(v),pProjZ#(v))
  EndIf
  If pAnimTim(cyc)=>115 ;leave
   EndMove(cyc,v)
   pAnim(cyc)=40 : Animate p(cyc),3,1,Seq(10),0
   pYA#(v)=pYA#(v) : pTA#(v)=pYA#(v) : pAnim(v)=41
   If v>0 Then Animate p(v),3,1,Seq(14),0
  EndIf
 EndIf
 ;PILEDRIVER
 If pAnim(cyc)=156
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2,Seq(210),0 : Animate p(v),3,2,Seq(211),0
  If pAnimTim(cyc)=7 Or pAnimTim(cyc)=25 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=15 Then PlaySound sStep1
  If pAnimTim(cyc)=45 Then ProduceSound(sPain(1),16000,0)
  If pAnimTim(cyc)=65 Then PlaySound sSwing
  randy=Rnd(0,pSkl(cyc)/18) ;fuck up
  If randy=<0 And pAnimTim(cyc)=55 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>47 And pAnimTim(cyc)=<69 Then MoveTurn(cyc,v,4) ;turning
  If pAnimTim(cyc)=72
   PlaySound sFall : PlaySound sImpact3 : PlaySound sHit(5) : entScore=entScore+12
   PlaySound sPain(3) : Blade(v,5) : Scar(v,2) : Pop(cyc,Rnd(2,10),0)
   pHealth(v)=pHealth(v)-10 : pDT(v)=310-pHealth(v) : WeaponImpact(cyc,v)
   pHeat(cyc)=pHeat(cyc)+10 : pHeat(v)=pHeat(v)-3 : SpecialEffect(cyc,v) : ShakeRing(cyc)
   Smash(cyc,pProjX#(cyc),pProjZ#(cyc)) : Smash(v,pProjX#(v),pProjZ#(v))
  EndIf
  If pAnimTim(cyc)=>105 ;leave
   EndMove(cyc,v)
   pAnim(cyc)=40 : Animate p(cyc),3,1,Seq(10),0
   pYA#(v)=pYA#(v) : pTA#(v)=pYA#(v) : pAnim(v)=41
   If v>0 Then Animate p(v),3,1,Seq(14),0
  EndIf
 EndIf
 ;GERMAN SUPLEX
 If pAnim(cyc)=157
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1 : pExcusedEdge(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2.2,Seq(212),0 : Animate p(v),3,2.2,Seq(213),0
  If pAnimTim(cyc)=8 Or pAnimTim(cyc)=21 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=24 Then ProduceSound(sPain(1),16000,0)
  If pAnimTim(cyc)=28 Then PlaySound sSwing
  randy=Rnd(0-matchOTT,pSkl(cyc)/18) ;fuck up
  If randy=<0 And pAnimTim(cyc)=31 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>24 And pAnimTim(cyc)=<46 Then MoveTurn(cyc,v,6) ;turning
  If pAnimTim(cyc)=47 And v>0 Then Smash(v,pProjX#(v),pProjZ#(v))
  If pAnimTim(cyc)=49 And v>0
   PlaySound sFall : PlaySound sImpact3 : PlaySound sHit(5) : PlaySound sPain(Rnd(1,3))
   pHealth(v)=pHealth(v)-10 : pDT(v)=310-pHealth(v) : Pop(cyc,Rnd(2,10),0)
   Smash(cyc,pProjX#(cyc),pProjZ#(cyc)) : WeaponImpact(cyc,v) : ShakeRing(cyc)
   pHeat(cyc)=pHeat(cyc)+10 : pHeat(v)=pHeat(v)-3 : SpecialEffect(cyc,v)
   entScore=entScore+15
  EndIf
  If pAnimTim(cyc)=50 And v=0 Then PlaySound sFall
  If pAnimTim(cyc)=>73 ;leave
   EndMove(cyc,v)
   pAnim(cyc)=40 : Animate p(cyc),3,1,Seq(10),0
   If v>0 Then pAnim(v)=40 : Animate p(v),3,1,Seq(10),0
  EndIf
  If v>0 Then MoveFallCheck(40,45,cyc,v,0,42)
 EndIf
 ;BACK SUPLEX
 If pAnim(cyc)=158
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1 : pExcusedEdge(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2,Seq(214),0 : Animate p(v),3,2,Seq(215),0
  If pAnimTim(cyc)=10 Or pAnimTim(cyc)=24 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=31 Then ProduceSound(sPain(1),16000,0)
  If pAnimTim(cyc)=40 Then PlaySound sSwing
  randy=Rnd(0-matchOTT,pSkl(cyc)/10) ;fuck up
  If randy=<0 And pAnimTim(cyc)=36 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>32 And pAnimTim(cyc)=<50 Then MoveTurn(cyc,v,7) ;turning
  If pAnimTim(cyc)=52 And v>0 Then Smash(v,pProjX#(v),pProjZ#(v))
  If pAnimTim(cyc)=54 And v>0
   PlaySound sFall : PlaySound sImpact3 : PlaySound sHit(5) : PlaySound sPain(Rnd(1,3))
   pHealth(v)=pHealth(v)-7 : pDT(v)=290-pHealth(v) : Pop(cyc,Rnd(2,10),0)
   Smash(cyc,pProjX#(cyc),pProjZ#(cyc)) : WeaponImpact(cyc,v) : ShakeRing(cyc)
   pHeat(cyc)=pHeat(cyc)+8 : pHeat(v)=pHeat(v)-3 : SpecialEffect(cyc,v)
   entScore=entScore+10
  EndIf
  If pAnimTim(cyc)=55 And v=0 Then PlaySound sFall
  If pAnimTim(cyc)=>80 ;leave
   EndMove(cyc,v)
   pAnim(cyc)=40 : Animate p(cyc),3,1,Seq(10),0
   If v>0 Then pAnim(v)=40 : Animate p(v),3,1,Seq(10),0
  EndIf
  If v>0 Then MoveFallCheck(44,49,cyc,v,0,42)
 EndIf
 ;GORILLA PRESS SLAM
 If pAnim(cyc)=159
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1 : pExcusedEdge(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.5,Seq(216),0 : Animate p(v),3,1.5,Seq(217),0
  If pAnimTim(cyc)=23 Or pAnimTim(cyc)=44 Then ProduceSound(sPain(1),16000,0)
  If pAnimTim(cyc)=62 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=68 Then Pop(cyc,Rnd(2,9),0)
  If pAnimTim(cyc)=92 Then PlaySound sSwing
  randy=Rnd(0-matchOTT,pStr(cyc)/20) ;fuck up
  If randy=<0 And pAnimTim(cyc)=43 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>30 And pAnimTim(cyc)=<89 Then MoveTurn(cyc,v,4) ;turning
  If pAnimTim(cyc)=101 And v>0
   PlaySound sFall : PlaySound sImpact3 : PlaySound sPain(Rnd(1,3)) : Scar(v,3) : Pop(cyc,Rnd(2,10),1)
   pHealth(v)=pHealth(v)-12 : pDT(v)=325-pHealth(v) : Smash(v,pProjX#(v),pProjZ#(v))
   pHeat(cyc)=pHeat(cyc)+12 : pHeat(v)=pHeat(v)-3 : SpecialEffect(cyc,v) : ShakeRing(cyc)
   entScore=entScore+20
  EndIf
  If pAnimTim(cyc)=>123 ;leave
   EndMove(cyc,v) : Revert(cyc)
   pYA#(v)=pYA#(v)+270 : pTA#(v)=pYA#(v)
   If v>0 Then pAnim(v)=41 : Animate p(v),3,1,Seq(14),0
  EndIf
  If v>0 Then MoveFallCheck(86,93,cyc,v,5,43)
 EndIf
 ;SAMOAN DROP
 If pAnim(cyc)=160
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.5,Seq(230),0 : Animate p(v),3,1.5,Seq(231),0
  If pAnimTim(cyc)=16 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=26 Then ProduceSound(sPain(1),16000,0)
  If pAnimTim(cyc)=45 Then PlaySound sSwing
  randy=Rnd(0,pSkl(cyc)/15) ;fuck up
  If randy=<0 And pAnimTim(cyc)=36 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>20 And pAnimTim(cyc)=<50 Then MoveTurn(cyc,v,5) ;turning
  If pAnimTim(cyc)=54 Then Smash(v,pProjX#(v),pProjZ#(v))
  If pAnimTim(cyc)=56
   PlaySound sFall : PlaySound sImpact3 : PlaySound sPain(Rnd(1,3)) : Scar(v,2)
   pHealth(v)=pHealth(v)-10 : pDT(v)=300-pHealth(v) : Pop(cyc,Rnd(2,9),0)
   Smash(cyc,pProjX#(cyc),pProjZ#(cyc)) : WeaponImpact(cyc,v) : entScore=entScore+12
   pHeat(cyc)=pHeat(cyc)+10 : pHeat(v)=pHeat(v)-3 : SpecialEffect(cyc,v) : ShakeRing(cyc)
  EndIf
  If pAnimTim(cyc)=>83 ;leave
   EndMove(cyc,v) 
   pYA#(cyc)=pYA#(cyc)+45 : pTA#(cyc)=pYA#(cyc)
   pAnim(cyc)=40 : Animate p(cyc),3,1,Seq(10),0
   ;pYA#(v)=pYA#(v)+180 : pTA#(v)=pYA#(v)
   pAnim(v)=40 : Animate p(v),3,1,Seq(10),0
  EndIf
 EndIf
 ;DEATH VALLEY DRIVER
 If pAnim(cyc)=161
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.5,Seq(232),0 : Animate p(v),3,1.5,Seq(233),0
  If pAnimTim(cyc)=16 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=26 Then ProduceSound(sPain(1),16000,0)
  If pAnimTim(cyc)=62 Then PlaySound sSwing
  randy=Rnd(0,pSkl(cyc)/25) ;fuck up
  If randy=<0 And pAnimTim(cyc)=36 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>20 And pAnimTim(cyc)=<60 Then MoveTurn(cyc,v,5) ;turning
  If pAnimTim(cyc)=71 Then Smash(v,pProjX#(v),pProjZ#(v))
  If pAnimTim(cyc)=73
   PlaySound sFall : PlaySound sImpact3 : PlaySound sHit(5) : PlaySound sPain(3)
   pHealth(v)=pHealth(v)-13 : pDT(v)=350-pHealth(v) : Pop(cyc,Rnd(2,10),1) : entScore=entScore+16
   Smash(cyc,pProjX#(cyc),pProjZ#(cyc)) : WeaponImpact(cyc,v) : Blade(v,5) : Scar(v,2)
   pHeat(cyc)=pHeat(cyc)+12 : pHeat(v)=pHeat(v)-3 : SpecialEffect(cyc,v) : ShakeRing(cyc)
  EndIf
  If pAnimTim(cyc)=>106 ;leave
   EndMove(cyc,v) 
   pYA#(cyc)=pYA#(cyc)+45 : pTA#(cyc)=pYA#(cyc)
   pAnim(cyc)=40 : Animate p(cyc),3,1,Seq(10),0
   pYA#(v)=pYA#(v)+180 : pTA#(v)=pYA#(v)
   pAnim(v)=40 : Animate p(v),3,1,Seq(10),0
  EndIf
 EndIf
 ;ATOMIC DROP
 If pAnim(cyc)=162
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.5,Seq(234),0 : Animate p(v),3,1.5,Seq(235),0
  If pAnimTim(cyc)=10 Or pAnimTim(cyc)=24 Or pAnimTim(cyc)=90 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=31 Then ProduceSound(sPain(1),16000,0)
  If pAnimTim(cyc)=72 Then PlaySound sSwing
  randy=Rnd(0,pSkl(cyc)/10) ;fuck up
  If randy=<0 And pAnimTim(cyc)=43 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>40 And pAnimTim(cyc)=<73 Then MoveTurn(cyc,v,5) ;turning
  If pAnimTim(cyc)=82 
   PlaySound sImpact3 : PlaySound sHit(5) : PlaySound sPain(3) : Pop(cyc,Rnd(2,9),0)
   pHealth(v)=pHealth(v)-8 : pDT(v)=300-pHealth(v) : SpecialEffect(cyc,v) : WeaponImpact(cyc,v)
   entScore=entScore+10
  EndIf
  If pAnimTim(cyc)=104
   PlaySound sFall : PlaySound sPain(Rnd(1,2)) : Smash(v,pProjX#(v),pProjZ#(v))
   Scar(v,2) : pHeat(cyc)=pHeat(cyc)+10 : pHeat(v)=pHeat(v)-3
  EndIf
  If pAnimTim(cyc)=>133 ;leave
   EndMove(cyc,v) : Revert(cyc) 
   pYA#(v)=pYA#(v)+180 : pTA#(v)=pYA#(v)
   pAnim(v)=41 : Animate p(v),3,1,Seq(14),0
  EndIf
 EndIf
 ;SPINE BUSTER
 If pAnim(cyc)=163
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.5,Seq(236),0 : Animate p(v),3,1.5,Seq(237),0
  If pAnimTim(cyc)=13 Or pAnimTim(cyc)=70 Then ProduceSound(sShuffle,22050,1)
  If pAnimTim(cyc)=20 Then ProduceSound(sPain(1),16000,0)
  If pAnimTim(cyc)=33 Then PlaySound sSwing
  randy=Rnd(0,pSkl(cyc)/10) ;fuck up
  If randy=<0 And pAnimTim(cyc)=23 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>10 And pAnimTim(cyc)=<35 Then MoveTurn(cyc,v,8) ;turning
  If pAnimTim(cyc)=41 Then Smash(v,pProjX#(v),pProjZ#(v))
  If pAnimTim(cyc)=43
   PlaySound sFall : PlaySound sImpact3 : PlaySound sPain(3) : Scar(v,2)
   pHealth(v)=pHealth(v)-8 : pDT(v)=300-pHealth(v) : Pop(cyc,Rnd(2,7),0)
   Smash(cyc,pProjX#(cyc),pProjZ#(cyc)) : WeaponImpact(cyc,v) : ShakeRing(cyc)
   pHeat(cyc)=pHeat(cyc)+8 : pHeat(v)=pHeat(v)-3 : SpecialEffect(cyc,v)
   entScore=entScore+10
  EndIf
  If pAnimTim(cyc)=>83 ;leave
   EndMove(cyc,v)
   Revert(cyc) : Animate p(cyc),3,1,Seq(1),0
   pYA#(v)=pYA#(v)+180 : pTA#(v)=pYA#(v)
   pAnim(v)=40 : Animate p(v),3,1,Seq(10),0
  EndIf
 EndIf
 ;INVERTED ATOMIC DROP
 If pAnim(cyc)=164
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.5,Seq(238),0 : Animate p(v),3,1.5,Seq(239),0
  If pAnimTim(cyc)=13 Then ProduceSound(sShuffle,22050,1)
  If pAnimTim(cyc)=20 Then ProduceSound(sPain(1),16000,0)
  If pAnimTim(cyc)=33 Then PlaySound sSwing
  randy=Rnd(0,pSkl(cyc)/10) ;fuck up
  If randy=<0 And pAnimTim(cyc)=23 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>16 And pAnimTim(cyc)=<40 Then MoveTurn(cyc,v,6) ;turning
  If pAnimTim(cyc)=40 
   PlaySound sImpact3 : PlaySound sHit(5) : PlaySound sPain(3) : Pop(cyc,Rnd(2,9),0)
   pHealth(v)=pHealth(v)-8 : pDT(v)=300-pHealth(v) : SpecialEffect(cyc,v) : WeaponImpact(cyc,v)
   entScore=entScore+10
  EndIf
  If pAnimTim(cyc)=55
   PlaySound sFall : PlaySound sPain(Rnd(1,2)) : Smash(v,pProjX#(v),pProjZ#(v))
   Scar(v,2) : pHeat(cyc)=pHeat(cyc)+10 : pHeat(v)=pHeat(v)-3
  EndIf
  If pAnimTim(cyc)=>73 ;leave
   EndMove(cyc,v) : Revert(cyc)
   pYA#(v)=pYA#(v)+180 : pTA#(v)=pYA#(v)
   pAnim(v)=40 : Animate p(v),3,1,Seq(10),0
  EndIf
 EndIf
 ;TOMBSTONE
 If pAnim(cyc)=165
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.5,Seq(244),0 : Animate p(v),3,1.5,Seq(245),0
  If pAnimTim(cyc)=23 Then ProduceSound(sPain(1),16000,0)
  If pAnimTim(cyc)=13 Or pAnimTim(cyc)=30 Or pAnimTim(cyc)=46 Then ProduceSound(sShuffle,22050,1)
  If pAnimTim(cyc)=69 Then PlaySound sSwing
  randy=Rnd(0,pSkl(cyc)/25) ;fuck up
  If randy=<0 And pAnimTim(cyc)=60 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>26 And pAnimTim(cyc)=<75 Then MoveTurn(cyc,v,5) ;turning
  If pAnimTim(cyc)=80
   PlaySound sFall : PlaySound sImpact3 : PlaySound sHit(5) : PlaySound sPain(3)
   Smash(cyc,pProjX#(cyc),pProjZ#(cyc)) : Smash(v,pProjX#(v),pProjZ#(v)) : WeaponImpact(cyc,v)
   pHealth(v)=pHealth(v)-12 : pDT(v)=350-pHealth(v) : pHeat(cyc)=pHeat(cyc)+12 : pHeat(v)=pHeat(v)-3
   Blade(v,5) : Scar(v,2) : Pop(cyc,Rnd(2,10),1) : SpecialEffect(cyc,v) : ShakeRing(cyc)
   entScore=entScore+20
  EndIf
  If pAnimTim(cyc)=93 Then ProduceSound(sFall,8000,0.5)
  If pAnimTim(cyc)=>123 ;leave
   EndMove(cyc,v) : Revert(cyc)
   pAnim(v)=40 : Animate p(v),3,1,Seq(10),0
  EndIf
 EndIf
 ;SHOULDER SLAM
 If pAnim(cyc)=166
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.5,Seq(246),0 : Animate p(v),3,1.5,Seq(247),0
  If pAnimTim(cyc)=23 Then ProduceSound(sPain(1),16000,0)
  If pAnimTim(cyc)=13 Or pAnimTim(cyc)=30 Or pAnimTim(cyc)=44 Then ProduceSound(sShuffle,22050,1)
  If pAnimTim(cyc)=56 Then PlaySound sSwing
  randy=Rnd(0,pStr(cyc)/10) ;fuck up
  If randy=<0 And pAnimTim(cyc)=50 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>26 And pAnimTim(cyc)=<58 Then MoveTurn(cyc,v,7) ;turning
  If pAnimTim(cyc)=66
   PlaySound sFall : PlaySound sImpact3 : PlaySound sHit(5) : PlaySound sPain(3)
   Smash(cyc,pProjX#(cyc),pProjZ#(cyc)) : Smash(v,pProjX#(v),pProjZ#(v)) : WeaponImpact(cyc,v)
   pHealth(v)=pHealth(v)-9 : pDT(v)=300-pHealth(v) : pHeat(cyc)=pHeat(cyc)+9 : pHeat(v)=pHeat(v)-3
   Scar(v,2) : Pop(cyc,Rnd(2,7),0) : SpecialEffect(cyc,v) : ShakeRing(cyc) : entScore=entScore+12
  EndIf
  If pAnimTim(cyc)=99 Then ProduceSound(sShuffle,22050,1)
  If pAnimTim(cyc)=>110 ;leave
   EndMove(cyc,v) : Revert(cyc)
   Animate p(cyc),3,1,Seq(1),0
   pAnim(v)=40 : Animate p(v),3,1,Seq(10),0
  EndIf
 EndIf
 ;SHOULDER BREAKER
 If pAnim(cyc)=167
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.5,Seq(252),0 : Animate p(v),3,1.5,Seq(253),0
  If pAnimTim(cyc)=23 Then ProduceSound(sPain(1),16000,0)
  If pAnimTim(cyc)=13 Or pAnimTim(cyc)=30 Or pAnimTim(cyc)=46 Or pAnimTim(cyc)=115 Then ProduceSound(sShuffle,22050,1)
  If pAnimTim(cyc)=66 Then PlaySound sSwing
  randy=Rnd(0,pSkl(cyc)/15) ;fuck up
  If randy=<0 And pAnimTim(cyc)=60 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>26 And pAnimTim(cyc)=<70 Then MoveTurn(cyc,v,5) ;turning
  If pAnimTim(cyc)=76
   PlaySound sImpact3 : PlaySound sHit(5) : PlaySound sPain(3) : WeaponImpact(cyc,v)
   pHealth(v)=pHealth(v)-10 : pDT(v)=300-pHealth(v) : pHeat(cyc)=pHeat(cyc)+10 : pHeat(v)=pHeat(v)-2
   Scar(v,2) : Pop(cyc,Rnd(2,10),0) : SpecialEffect(cyc,v) : ShakeRing(cyc) : entScore=entScore+12
  EndIf
  If pAnimTim(cyc)=93 Then ProduceSound(sFall,8000,1) : Smash(v,pProjX#(v),pProjZ#(v))
  If pAnimTim(cyc)=>130 ;leave
   EndMove(cyc,v) : Revert(cyc)
   pAnim(v)=40 : Animate p(v),3,1,Seq(10),0
  EndIf
 EndIf
 ;HEADLOCK TAKEDOWN
 If pAnim(cyc)=168
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.5,Seq(254),0 : Animate p(v),3,1.5,Seq(255),0
  If pAnimTim(cyc)=13 Or pAnimTim(cyc)=70 Then ProduceSound(sShuffle,22050,1)
  If pAnimTim(cyc)=30 Then ProduceSound(sPain(1),16000,0)
  If pAnimTim(cyc)=40 Then PlaySound sSwing
  randy=Rnd(0,pStr(cyc)/10) ;fuck up
  If randy=<0 And pAnimTim(cyc)=26 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>20 And pAnimTim(cyc)=<40 Then MoveTurn(cyc,v,8) ;turning
  If pAnimTim(cyc)=46
   PlaySound sFall : PlaySound sImpact3 : PlaySound sPain(Rnd(1,3)) : Scar(v,2) : Pop(cyc,Rnd(2,7),0)
   pHealth(v)=pHealth(v)-6 : pDT(v)=260-pHealth(v) : Smash(v,pProjX#(v),pProjZ#(v))
   pHeat(cyc)=pHeat(cyc)+8 : pHeat(v)=pHeat(v)-3 : SpecialEffect(cyc,v) : ShakeRing(cyc)
   entScore=entScore+6
  EndIf
  If pAnimTim(cyc)=>83 ;leave
   EndMove(cyc,v) : Revert(cyc)
   Animate p(cyc),3,1,Seq(1),0
   pYA#(v)=pYA#(v)+180 : pTA#(v)=pYA#(v)
   pAnim(v)=40 : Animate p(v),3,1,Seq(10),0
  EndIf
 EndIf
 ;SWINGING NECKBREAKER
 If pAnim(cyc)=169
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.8,Seq(265),0 : Animate p(v),3,1.8,Seq(266),0
  If pAnimTim(cyc)=15 Or pAnimTim(cyc)=32 Or pAnimTim(cyc)=46 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=51 Then ProduceSound(sPain(1),16000,0)
  randy=Rnd(0,pSkl(cyc)/10) ;fuck up
  If randy=<0 And pAnimTim(cyc)=52 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>28 And pAnimTim(cyc)=<58 Then MoveTurn(cyc,v,4) ;turning
  If pAnimTim(cyc)=55 Then PlaySound sSwing
  If pAnimTim(cyc)=71
   PlaySound sFall : PlaySound sImpact3 : PlaySound sHit(5) : PlaySound sPain(Rnd(1,3))
   Smash(cyc,pProjX#(cyc),pProjZ#(cyc)) : Smash(v,pProjX#(v),pProjZ#(v)) : WeaponImpact(cyc,v)
   pHealth(v)=pHealth(v)-8 : pDT(v)=285-pHealth(v) : Pop(cyc,Rnd(2,7),0) : Scar(v,2)
   pHeat(cyc)=pHeat(cyc)+10 : pHeat(v)=pHeat(v)-3 : SpecialEffect(cyc,v) : ShakeRing(cyc)
   entScore=entScore+10
  EndIf
  If pAnimTim(cyc)=>95 ;leave
   EndMove(cyc,v)
   pYA#(cyc)=pYA#(v)+180 : pTA#(cyc)=pYA#(cyc) : pAnim(cyc)=40
   Animate p(cyc),3,1,Seq(10),0
   pAnim(v)=40 : Animate p(v),3,1,Seq(10),0
  EndIf
 EndIf
 ;NECKBREAKER
 If pAnim(cyc)=170
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.6,Seq(267),0 : Animate p(v),3,1.6,Seq(268),0
  If pAnimTim(cyc)=10 Or pAnimTim(cyc)=28 Or pAnimTim(cyc)=91 Or pAnimTim(cyc)=102 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=18 Or pAnimTim(cyc)=38 Then PlaySound sStep1
  If pAnimTim(cyc)=35 Then ProduceSound(sPain(1),16000,0)
  randy=Rnd(0,pSkl(cyc)/15) ;fuck up
  If randy=<0 And pAnimTim(cyc)=39 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>10 And pAnimTim(cyc)=<50 Then MoveTurn(cyc,v,4) ;turning
  If pAnimTim(cyc)=44 Then PlaySound sSwing
  If pAnimTim(cyc)=60
   PlaySound sFall : PlaySound sImpact3 : PlaySound sHit(5) : PlaySound sPain(3)
   Smash(cyc,pProjX#(cyc),pProjZ#(cyc)) : Smash(v,pProjX#(v),pProjZ#(v)) : WeaponImpact(cyc,v)
   pHealth(v)=pHealth(v)-10 : pDT(v)=300-pHealth(v) : Pop(cyc,Rnd(2,10),1) : Scar(v,2) : Blade(v,5)
   pHeat(cyc)=pHeat(cyc)+10 : pHeat(v)=pHeat(v)-4 : SpecialEffect(cyc,v) : ShakeRing(cyc)
   entScore=entScore+12
  EndIf
  If pAnimTim(cyc)=>115 ;leave
   EndMove(cyc,v) : Revert(cyc)
   Animate p(cyc),3,1,Seq(1),0
   pAnim(v)=40 : Animate p(v),3,1,Seq(10),0
  EndIf
 EndIf
 ;RUSSIAN LEGSWEEP
 If pAnim(cyc)=171
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.5,Seq(269),0 : Animate p(v),3,1.5,Seq(270),0
  If pAnimTim(cyc)=15 Or pAnimTim(cyc)=25 Or pAnimTim(cyc)=30 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=10 Or pAnimTim(cyc)=20 Then PlaySound sStep1
  If pAnimTim(cyc)=44 Then ProduceSound(sPain(1),16000,0)
  If pAnimTim(cyc)=50 Then PlaySound sSwing
  randy=Rnd(0,pSkl(cyc)/15) ;fuck up
  If randy=<0 And pAnimTim(cyc)=40 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=60
   PlaySound sFall : PlaySound sImpact3 : PlaySound sHit(5) : PlaySound sPain(Rnd(1,3))
   pHealth(v)=pHealth(v)-8 : pDT(v)=300-pHealth(v) : Pop(cyc,Rnd(2,10),0) : Scar(v,2)
   Smash(cyc,pProjX#(cyc),pProjZ#(cyc)) : Smash(v,pProjX#(v),pProjZ#(v)) : WeaponImpact(cyc,v)
   pHeat(cyc)=pHeat(cyc)+10 : pHeat(v)=pHeat(v)-3 : SpecialEffect(cyc,v) : ShakeRing(cyc) 
   entScore=entScore+10
  EndIf
  If pAnimTim(cyc)=>80 ;leave
   EndMove(cyc,v) 
   pYA#(cyc)=pYA#(v)+180 : pTA#(cyc)=pYA#(cyc)
   pAnim(cyc)=40 : Animate p(cyc),3,1,Seq(10),0
   pYA#(v)=pYA#(v)+180 : pTA#(v)=pYA#(v)
   pAnim(v)=40 : Animate p(v),3,1,Seq(10),0
  EndIf
 EndIf
 ;SITTING POWERBOMB
 If pAnim(cyc)=172
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.7,Seq(271),0 : Animate p(v),3,1.7,Seq(272),0
  If pAnimTim(cyc)=10 Or pAnimTim(cyc)=22 Or pAnimTim(cyc)=40 Or pAnimTim(cyc)=72 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=44 Then PlaySound sPain(2)
  randy=Rnd(0,pSkl(cyc)/20) ;fuck up
  If randy=<0 And pAnimTim(cyc)=46 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>40 And pAnimTim(cyc)=<93 Then MoveTurn(cyc,v,7) ;turning
  If pAnimTim(cyc)=44 Or pAnimTim(cyc)=82 Then PlaySound sSwing
  If pAnimTim(cyc)=96
   PlaySound sFall : PlaySound sImpact3 : PlaySound sHit(5) : PlaySound sPain(3)
   pHealth(v)=pHealth(v)-12 : pDT(v)=350-pHealth(v) : Scar(v,3) : Pop(cyc,Rnd(2,10),1)
   Smash(cyc,pProjX#(cyc),pProjZ#(cyc)) : Smash(v,pProjX#(v),pProjZ#(v)) : WeaponImpact(cyc,v)
   pHeat(cyc)=pHeat(cyc)+12 : pHeat(v)=pHeat(v)-3 : SpecialEffect(cyc,v) : ShakeRing(cyc)
   entScore=entScore+20
  EndIf
  If pAnimTim(cyc)=>129 ;leave
   EndMove(cyc,v) : pAnim(cyc)=40
   pYA#(v)=pYA#(v)+180 : pTA#(v)=pYA#(v)
   pAnim(v)=40 : Animate p(v),3,1,Seq(10),0
  EndIf
 EndIf
 ;JUMPING DDT
 If pAnim(cyc)=173
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.7,Seq(273),0 : Animate p(v),3,1.7,Seq(274),0
  If pAnimTim(cyc)=8 Or pAnimTim(cyc)=40 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=35 Then ProduceSound(sHit(3),11000,1)
  If pAnimTim(cyc)=13 Or pAnimTim(cyc)=48 Then ProduceSound(sSwing,22000,0)
  If pAnimTim(cyc)=11 Or pAnimTim(cyc)=44 Then ProduceSound(sPain(1),16000,0)
  randy=Rnd(0,pAgl(cyc)/15) ;fuck up
  If randy=<0 And pAnimTim(cyc)=46 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>30 And pAnimTim(cyc)=<54 Then MoveTurn(cyc,v,8) ;turning
  If pAnimTim(cyc)=58
   PlaySound sFall : PlaySound sImpact3 : PlaySound sHit(5) : entScore=entScore+15
   PlaySound sPain(3) : Blade(v,5) : Scar(v,2) : Pop(cyc,Rnd(2,10),1)
   pHealth(v)=pHealth(v)-15 : pDT(v)=320-pHealth(v) : WeaponImpact(cyc,v)
   Smash(cyc,pProjX#(cyc),pProjZ#(cyc)) : Smash(v,pProjX#(v),pProjZ#(v))
   pHeat(cyc)=pHeat(cyc)+10 : pHeat(v)=pHeat(v)-3 : SpecialEffect(cyc,v) : ShakeRing(cyc)
  EndIf
  If pAnimTim(cyc)=>82 ;leave
   EndMove(cyc,v)
   Revert(cyc) : pReady(cyc)=0 : pAnim(cyc)=40 
   pYA#(cyc)=pYA#(cyc)+50 : pTA#(cyc)=pYA#(cyc)
   Animate p(cyc),3,1,Seq(10),0
   pYA#(v)=pYA#(v)+180 : pTA#(v)=pYA#(v)
   pAnim(v)=40 : Animate p(v),3,1,Seq(10),0
  EndIf
 EndIf
 ;ROLLING DDT
 If pAnim(cyc)=174
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.7,Seq(275),0 : Animate p(v),3,1.7,Seq(276),0
  If pAnimTim(cyc)=12 Or pAnimTim(cyc)=45 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=26 Then ProduceSound(sSwing,22000,1)
  If pAnimTim(cyc)=18 Then ProduceSound(sPain(1),16000,0)
  randy=Rnd(0,pSkl(cyc)/10) ;fuck up
  If randy=<0 And pAnimTim(cyc)=26 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>15 And pAnimTim(cyc)=<30 Then MoveTurn(cyc,v,6) ;turning
  If pAnimTim(cyc)=35
   PlaySound sFall : PlaySound sImpact3 : PlaySound sHit(5) : entScore=entScore+10
   PlaySound sPain(3) : Blade(v,5) : Scar(v,2) : Pop(cyc,Rnd(2,10),0)
   pHealth(v)=pHealth(v)-10 : pDT(v)=280-pHealth(v) : WeaponImpact(cyc,v)
   Smash(cyc,pProjX#(cyc),pProjZ#(cyc)) : Smash(v,pProjX#(v),pProjZ#(v))
   pHeat(cyc)=pHeat(cyc)+10 : pHeat(v)=pHeat(v)-3 : SpecialEffect(cyc,v) : ShakeRing(cyc)
  EndIf
  If pAnimTim(cyc)=>58 ;leave
   EndMove(cyc,v)
   Revert(cyc) : pReady(cyc)=0 : pAnim(cyc)=40 
   pYA#(cyc)=pYA#(cyc)+50 : pTA#(cyc)=pYA#(cyc)
   Animate p(cyc),3,1,Seq(10),0
   pYA#(v)=pYA#(v)+180 : pTA#(v)=pYA#(v)
   pAnim(v)=40 : Animate p(v),3,1,Seq(10),0
  EndIf
 EndIf
 ;REVERSE DDT
 If pAnim(cyc)=175
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.5,Seq(277),0 : Animate p(v),3,1.5,Seq(278),0
  If pAnimTim(cyc)=35 Then ProduceSound(sPain(1),16000,0)
  If pAnimTim(cyc)=13 Or pAnimTim(cyc)=30 Or pAnimTim(cyc)=75 Then ProduceSound(sShuffle,22050,1)
  If pAnimTim(cyc)=45 Then PlaySound sSwing
  randy=Rnd(0,pSkl(cyc)/15) ;fuck up
  If randy=<0 And pAnimTim(cyc)=45 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>25 And pAnimTim(cyc)=<55 Then MoveTurn(cyc,v,5) ;turning
  If pAnimTim(cyc)=60
   PlaySound sImpact3 : PlaySound sHit(5) : PlaySound sPain(3) : WeaponImpact(cyc,v)
   Smash(cyc,pProjX#(cyc),pProjZ#(cyc)) : Smash(v,pProjX#(v),pProjZ#(v))
   pHealth(v)=pHealth(v)-15 : pDT(v)=320-pHealth(v) : pHeat(cyc)=pHeat(cyc)+10 : pHeat(v)=pHeat(v)-3
   Scar(v,2) : Pop(cyc,Rnd(2,10),1) : SpecialEffect(cyc,v) : ShakeRing(cyc) : entScore=entScore+15
  EndIf
  If pAnimTim(cyc)=>100 ;leave
   EndMove(cyc,v) : Revert(cyc) : Animate p(cyc),3,1,Seq(1),0
   pAnim(v)=40 : Animate p(v),3,1,Seq(10),0
  EndIf
 EndIf
 ;FLYING HEAD SCISSORS
 If pAnim(cyc)=176
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1 : pExcusedEdge(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.7,Seq(279),0 : Animate p(v),3,1.7,Seq(280),0
  If pAnimTim(cyc)=8 Or pAnimTim(cyc)=80 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=36 Then ProduceSound(sPain(1),16000,0)
  If pAnimTim(cyc)=32 Then ProduceSound(sHit(3),11000,1)
  If pAnimTim(cyc)=12 Or pAnimTim(cyc)=40 Then ProduceSound(sSwing,22000,0)
  randy=Rnd(0-matchOTT,pAgl(cyc)/15) ;fuck up
  If randy=<0 And pAnimTim(cyc)=42 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>30 And pAnimTim(cyc)=<56 Then MoveTurn(cyc,v,6) ;turning
  If pAnimTim(cyc)=61 And v>0
   PlaySound sFall : PlaySound sImpact3 : PlaySound sPain(Rnd(1,3)) : Scar(v,2) : Blade(v,5)
   pHealth(v)=pHealth(v)-10 : pDT(v)=300-pHealth(v) : ShakeRing(cyc) : Pop(cyc,Rnd(2,10),1)
   Smash(cyc,pProjX#(cyc),pProjZ#(cyc)) : Smash(v,pProjX#(v),pProjZ#(v)) : entScore=entScore+15
   pHeat(cyc)=pHeat(cyc)+12 : pHeat(v)=pHeat(v)-4 : SpecialEffect(cyc,v)
  EndIf
  If pAnimTim(cyc)=61 And v=0 Then PlaySound sFall
  If pAnimTim(cyc)=>105 ;leave
   EndMove(cyc,v) : Revert(cyc)
   Animate p(cyc),3,1,Seq(1),0
   pYA#(v)=pYA#(v)+180 : pTA#(v)=pYA#(v) : pAnim(v)=40
   If v>0 Then Animate p(v),3,1,Seq(10),0
  EndIf
  If v>0 Then MoveFallCheck(51,56,cyc,v,2,45)
 EndIf
 ;JACKHAMMER
 If pAnim(cyc)=177
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.8,Seq(281),0 : Animate p(v),3,1.8,Seq(282),0
  If pAnimTim(cyc)=6 Or pAnimTim(cyc)=36 Or pAnimTim(cyc)=170 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=55 Then ProduceSound(sPain(1),16000,0)
  If pAnimTim(cyc)=87 Then PlaySound sPain(2)
  If pAnimTim(cyc)=94 Then Pop(cyc,Rnd(2,10),0)
  randy=Rnd(0,pStr(cyc)/18) ;fuck up
  If randy=<0 And pAnimTim(cyc)=66 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>63 And pAnimTim(cyc)=<145 Then MoveTurn(cyc,v,5) ;turning
  If pAnimTim(cyc)=138 Then PlaySound sSwing
  If pAnimTim(cyc)=150 Then Smash(cyc,pProjX#(cyc),pProjZ#(cyc)) : Smash(v,pProjX#(v),pProjZ#(v))
  If pAnimTim(cyc)=152
   PlaySound sFall : PlaySound sHit(5) : PlaySound sImpact3
   PlaySound sPain(3) : Scar(v,2) : Pop(cyc,Rnd(2,10),1) : entScore=entScore+20
   pHealth(v)=pHealth(v)-18 : pDT(v)=325-pHealth(v) : WeaponImpact(cyc,v)
   pHeat(cyc)=pHeat(cyc)+15 : pHeat(v)=pHeat(v)-3 : SpecialEffect(cyc,v) : ShakeRing(cyc)
  EndIf
  If pAnimTim(cyc)=>191 ;leave
   EndMove(cyc,v) : Revert(cyc) : Animate p(cyc),3,1,Seq(1),0
   pYA#(v)=pYA#(v)+270 : pTA#(v)=pYA#(v)
   pAnim(v)=40 : Animate p(v),3,1,Seq(10),0
  EndIf
 EndIf
 ;STANDING CLOTHESLINE
 If pAnim(cyc)=178
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.7,Seq(283),0 : Animate p(v),3,1.7,Seq(284),0
  If pAnimTim(cyc)=14 Then ProduceSound(sShuffle,22050,1)
  If pAnimTim(cyc)=26 Then PlaySound sSwing
  If pAnimTim(cyc)=>8 And pAnimTim(cyc)=<35 Then MoveTurn(cyc,v,5) ;turning
  If pAnimTim(cyc)=31
   PlaySound sImpact2 : PlaySound sHit(5) : PlaySound sPain(3) : Pop(cyc,Rnd(2,10),0)
   pHealth(v)=pHealth(v)-(pStr(cyc)/10) : pDT(v)=(220-pHealth(v))+pStr(cyc) : Blade(v,3)
   entScore=entScore+(pStr(cyc)/10) : pHeat(cyc)=pHeat(cyc)+10 : pHeat(v)=pHeat(v)-5
   SpecialEffect(cyc,v) : WeaponImpact(cyc,v)
  EndIf
  If pAnimTim(cyc)=49
   PlaySound sFall : PlaySound sPain(Rnd(1,2)) : Scar(v,1) : Smash(v,pProjX#(v),pProjZ#(v))
  EndIf
  If pAnimTim(cyc)=>78 ;leave
   EndMove(cyc,v) : Revert(cyc)
   Animate p(cyc),3,1,Seq(1),0
   pYA#(v)=pYA#(v)+270 : pTA#(v)=pYA#(v)
   pAnim(v)=40 : Animate p(v),3,1,Seq(10),0
  EndIf
 EndIf
 ;HIP TOSS
 If pAnim(cyc)=179
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1 : pExcusedEdge(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2.5,Seq(285),0 : Animate p(v),3,2.5,Seq(286),0
  If pAnimTim(cyc)=8 Then ProduceSound(sShuffle,22050,1)
  If pAnimTim(cyc)=16 Then PlaySound sSwing
  randy=Rnd(0-matchOTT,pSkl(cyc)/10) ;fuck up
  If randy=<0 And pAnimTim(cyc)=16 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>8 And pAnimTim(cyc)=<30 Then MoveTurn(cyc,v,4) ;turning
  If pAnimTim(cyc)=34 And v>0
   PlaySound sFall : PlaySound sImpact3 : PlaySound sPain(Rnd(1,3)) : Pop(cyc,Rnd(2,10),0)
   pHealth(v)=pHealth(v)-5 : pDT(v)=275-pHealth(v) : Smash(v,pProjX#(v),pProjZ#(v)) : Scar(v,1)
   pHeat(cyc)=pHeat(cyc)+10 : pHeat(v)=pHeat(v)-3 : SpecialEffect(cyc,v) : ShakeRing(cyc)
   entScore=entScore+10
  EndIf
  If pAnimTim(cyc)=>50 ;leave
   EndMove(cyc,v) : Revert(cyc) : Animate p(cyc),3,1,Seq(1),0
   pYA#(v)=pYA#(v)+180 : pTA#(v)=pYA#(v) : pAnim(v)=40 
   If v>0 Then Animate p(v),3,1,Seq(10),0
  EndIf
  If v>0 Then MoveFallCheck(25,30,cyc,v,2,41)
 EndIf
 ;LEG TAKEDOWN
 If pAnim(cyc)=180
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.8,Seq(287),0 : Animate p(v),3,1.8,Seq(288),0
  If pAnimTim(cyc)=10 Or pAnimTim(cyc)=20 Or pAnimTim(cyc)=55 Then ProduceSound(sShuffle,22050,0)
  randy=Rnd(0,pSkl(cyc)/5) ;fuck up
  If randy=<0 And pAnimTim(cyc)=22 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>19 And pAnimTim(cyc)=<35 Then MoveTurn(cyc,v,5) ;turning
  If pAnimTim(cyc)=30 Then PlaySound sSwing
  If pAnimTim(cyc)=38 Then Smash(v,pProjX#(v),pProjZ#(v))
  If pAnimTim(cyc)=41
   PlaySound sFall : PlaySound sImpact3 : PlaySound sPain(Rnd(1,3)) : Pop(cyc,Rnd(2,7),0)
   pHealth(v)=pHealth(v)-4 : pDT(v)=225-pHealth(v) :  SpecialEffect(cyc,v) : Scar(v,2) 
   pHeat(cyc)=pHeat(cyc)+8 : pHeat(v)=pHeat(v)-3 : entScore=entScore+6
  EndIf
  If pAnimTim(cyc)=>73
   EndMove(cyc,v) : Revert(cyc) : Animate p(cyc),3,1,Seq(1),0
   pAnim(v)=41 : Animate p(v),3,1,Seq(14),0
  EndIf
 EndIf
End Function

;END MOVE
Function EndMove(cyc,v)
   ;end cyc
   pYA#(cyc)=CleanAngle#(pYA#(cyc)+EntityYaw(pLimb(cyc,12)))
   pTA#(cyc)=pYA#(cyc)
   RotateEntity p(cyc),0,pYA#(cyc),0
   pAnimTim(cyc)=0 : pProjection(cyc)=0
   pX#(cyc)=pProjX#(cyc) : pZ#(cyc)=pProjZ#(cyc)
   pOldX#(cyc)=pProjX#(cyc) : pOldZ#(cyc)=pProjZ#(cyc)
   ResetExcuses(cyc,0)
   ;end v
   ;pYA#(v)=CleanAngle#(pYA#(v)+EntityYaw(pLimb(v,12)))
   ;pTA#(v)=pYA#(v)
   ;RotateEntity p(v),0,pYA#(v),0
   pAnimTim(v)=0 : pProjection(v)=0
   pX#(v)=pProjX#(v) : pZ#(v)=pProjZ#(v)
   pOldX#(v)=pProjX#(v) : pOldZ#(v)=pProjZ#(v)
   ResetExcuses(v,0)
   ;clean up
   pSpeaking(cyc)=0 : pSpeaking(v)=0
   pGrappling(cyc)=0 : pGrappler(v)=0
   pStretched(v)=0 : pTouched(v)=cyc 
   randy=Rnd(0,pSkl(cyc)/5)
   If randy=0 Then pHP(cyc)=0
End Function

;END PROJECTION
Function EndProjection(cyc)
 pYA#(cyc)=CleanAngle#(pYA#(cyc)+EntityYaw(pLimb(cyc,12)))
 pTA#(cyc)=pYA#(cyc)
 RotateEntity p(cyc),0,pYA#(cyc),0
 pX#(cyc)=pProjX#(cyc) : pZ#(cyc)=pProjZ#(cyc)
 pOldX#(cyc)=pProjX#(cyc) : pOldZ#(cyc)=pProjZ#(cyc)
 pProjection(cyc)=0
End Function

;MOVE TURNING
Function MoveTurn(cyc,v,degree#)
 If cLeft(cyc)=1 Then pYA#(cyc)=pYA#(cyc)+degree#
 If cRight(cyc)=1 Then pYA#(cyc)=pYA#(cyc)-degree#
 pYA#(v)=pYA#(cyc)
End Function

;FUCK UP
Function FuckUp(cyc,v)
 If pSpecial(cyc)=0 And v>0
  EndMove(cyc,v)
  ProduceSound(sShuffle,22050,0) : ProduceSound(sSwing,22000,0)
  PlaySound sHit(3) : PlaySound sPain(Rnd(1,3))
  Pop(v,Rnd(2,10),0)
  pHP(cyc)=0 : pDT(cyc)=Rnd(0,100) : pAnim(cyc)=Rnd(30,31) : pAnimTim(cyc)=1
  pHP(v)=0 : pDT(v)=Rnd(-50,100) : pAnim(v)=Rnd(30,31) : pAnimTim(v)=1
  Injure(cyc,50) : Injure(v,100) : entScore=entScore+Rnd(1,6)
  pHeat(cyc)=pHeat(cyc)-1 : pHeat(v)=pHeat(v)+5
  DropWeapon(cyc,2) : DropWeapon(v,2)
  Repeat
   pYA#(v)=Rnd(0,360)
  Until pYA#(v)<pYA#(cyc)-20 Or pYA#(v)>pYA#(cyc)+20
  ;instant animation
  If pAnim(cyc)=30 Then Animate p(cyc),3,1.5,Seq(9),0 Else Animate p(cyc),3,1.5,Seq(13),0
  If pAnim(v)=30 Then Animate p(v),3,1.5,Seq(9),0 Else Animate p(v),3,1.5,Seq(13),0
 EndIf
End Function

;SPECIAL EFFECTS
Function SpecialEffect(cyc,v)
 If pSpecial(cyc)>0
  pHealth(v)=pHealth(v)-10 : pDT(v)=pDT(v)+100 : Pop(cyc,2,1)
  pHeat(v)=pHeat(v)-3 : pSpecial(cyc)=pSpecial(cyc)-Rnd(400,700)
  entScore=entScore+10
  If pSpecial(cyc)=<2 Then pHeat(cyc)=30
 EndIf
 ;applause for any move
 randy=Rnd(0,4)
 If randy=0 Then Pop(cyc,10,0)
 ;drop weapon
 DropWeapon(cyc,3) : DropWeapon(v,1)
End Function

;MOVE FALL OUT CHECKING
Function MoveFallCheck(range1,range2,cyc,v,style,y#)
 If pAnimTim(cyc)=>range1 And pAnimTim(cyc)=<range2 Then MoveFall(cyc,v,style,y#)
 If pAnimTim(cyc)>range2 Then pExcusedEdge(v)=0
End Function

;MOVE FALLS OUT OF RING
Function MoveFall(cyc,v,style,y#)
 If InConfines(pProjX#(v),pProjZ#(v),-25)=0 And pY#(cyc)=wStage# And arenaCage=0
  EndProjection(v) : pYA#(v)=pYA#(cyc) : pY#(v)=y# 
  pGrappling(cyc)=0 : pGrappler(v)=0 : pGround#(v)=wGround#
  ;onto back
  If style=0 Then pFallA#(v)=pYA#(v) : pFlyer#(v)=-1.3 : pAnim(v)=36 : pAnimTim(v)=0 ;thrown behind, head first onto back
  If style=1 Then pYA#(v)=pYA#(v)+180 : pFallA#(v)=pYA#(v) : pFlyer#(v)=-1.3 : pAnim(v)=36 : pAnimTim(v)=0 ;thrown forward, head first onto back
  If style=2 Then pYA#(v)=pYA#(v)+180 : pFallA#(v)=pYA#(v) : pFlyer#(v)=1.3 : pAnim(v)=36 : pAnimTim(v)=0 ;thrown behind, feet first onto back
  If style=3 Then pFallA#(v)=pYA#(v) : pFlyer#(v)=1.3 : pAnim(v)=36 : pAnimTim(v)=0 ;thrown forward, feet first onto back
  ;onto front
  If style=4 Then pYA#(v)=pYA#(v)+180 : pFallA#(v)=pYA#(v) : pFlyer#(v)=-1.4 : pAnim(v)=37 : pAnimTim(v)=0 ;thrown forward, head first
  If style=5 Then pFallA#(v)=pYA#(v) : pFlyer#(v)=-1.4 : pAnim(v)=37 : pAnimTim(v)=0 ;thrown behind, head first
  If style=6 Then pFallA#(v)=pYA#(v) : pFlyer#(v)=1.4 : pAnim(v)=37 : pAnimTim(v)=0 ;thrown forward, feet first
 EndIf
 ;immediate animation
 If pAnim(cyc)=36 Then Animate p(cyc),3,1.5,Seq(104),0
 If pAnim(cyc)=37 Then Animate p(cyc),3,1.5,Seq(105),0
End Function

;FALLEN OFF ITEM/BUCKLE
Function FallOff(cyc)
 If pPerch(cyc)>0
  pAnim(cyc)=Rnd(32,33) : pAnimTim(cyc)=0
  If pPerch(cyc)=666 Or pPerch(cyc)=888
   pGround#(cyc)=wGround#
   If arenaCage>0 And InConfines(pX#(cyc),pZ#(cyc),0) Then pYA#(cyc)=pYA#(cyc)+180 : pGround#(cyc)=wStage#
  EndIf
  If arenaCage>0 And pPerch(cyc)=666 Then ProduceSound(sTrash,22000,0) : cagetim=0
  pHP(cyc)=0 : pPerch(cyc)=0
 EndIf
 ;perch types: 
 ;999=railings
 ;888=turnbuckle
 ;777=wall (video)
 ;700=north cage wall
 ;701=east cage wall
 ;702=south cage wall
 ;703=west cage wall
 ;666=apron
End Function

;KNOCKED OUT OF RING
Function FallOut(cyc,x#,z#,a#)
 If arenaCage=0
  ;working angle
  checkA#=CleanAngle#(pYA#(cyc))
  ;north
  If pY#(cyc)=wStage# And checkA#>150 And checkA#<210 And x#>wBlockX1#(1)+24 And x#<wBlockX2#(1)-24 And z#>wBlockZ1#(4)-3 And z#<wBlockZ1#(4)+3
   pYA#(cyc)=180 : pAnim(cyc)=38 : pAnimTim(cyc)=0
  EndIf
  ;south
  If (checkA#>-30 And checkA#<30) Or (checkA#>330 And checkA#<390)
   If pY#(cyc)=wStage# And x#>wBlockX1#(1)+24 And x#<wBlockX2#(1)-24 And z#>wBlockZ2#(5)-3 And z#<wBlockZ2#(5)+3
    pYA#(cyc)=0 : pAnim(cyc)=38 : pAnimTim(cyc)=0
   EndIf
  EndIf
  ;east
  If pY#(cyc)=wStage# And checkA#>60 And checkA#<120 And z#>wBlockZ1#(1)+24 And z#<wBlockZ2#(1)-24 And x#>wBlockX1#(3)-3 And x#<wBlockX1#(3)+3
   pYA#(cyc)=90 : pAnim(cyc)=38 : pAnimTim(cyc)=0
  EndIf
  ;west
  If (checkA#>240 And checkA#<300) Or (checkA#>-120 And checkA#<-60)
   If pY#(cyc)=wStage# And z#>wBlockZ1#(1)+24 And z#<wBlockZ2#(1)-24 And x#>wBlockX2#(2)-3 And x#<wBlockX2#(2)+3
    pYA#(cyc)=270 : pAnim(cyc)=38 : pAnimTim(cyc)=0
   EndIf
  EndIf
 EndIf
End Function

;CHECK FOR THROW IN/OUT OF RING
Function ThrowCheck(cyc)
 value=0
 ;working angle
 checkA#=CleanAngle#(pYA#(cyc))
 ;SOUTH - throw up into ring
 If pY#(cyc)=wGround# And pX#(cyc)>wBlockX1#(1)+24 And pX#(cyc)<wBlockX2#(1)-24 And pZ#(cyc)>wBlockZ1#(1)-2 And pZ#(cyc)<wBlockZ1#(1)+2
  If cUp(cyc)=1 Or (checkA#>150 And checkA#<210) Then pYA#(cyc)=180 : value=110
 EndIf
 ;SOUTH - throw down out of ring
 If pY#(cyc)=wStage# And pX#(cyc)>wBlockX1#(1)+24 And pX#(cyc)<wBlockX2#(1)-24 And pZ#(cyc)>wBlockZ2#(5)-2 And pZ#(cyc)<wBlockZ2#(5)+2 And matchOTT=0 And arenaCage=0
  If cDown(cyc)=1 Or (checkA#>-30 And checkA#<30) Or (checkA#>330 And checkA#<390) Then pYA#(cyc)=0 : value=111
 EndIf
 ;NORTH - throw down into ring
 If pY#(cyc)=wGround# And pX#(cyc)>wBlockX1#(1)+24 And pX#(cyc)<wBlockX2#(1)-24 And pZ#(cyc)>wBlockZ2#(1)-2 And pZ#(cyc)<wBlockZ2#(1)+2
  If cDown(cyc)=1 Or (checkA#>-30 And checkA#<30) Or (checkA#>330 And checkA#<390) Then pYA#(cyc)=0 : value=110
 EndIf
 ;NORTH - throw up out of ring
 If  pY#(cyc)=wStage# And pX#(cyc)>wBlockX1#(1)+24 And pX#(cyc)<wBlockX2#(1)-24 And pZ#(cyc)>wBlockZ1#(4)-2 And pZ#(cyc)<wBlockZ2#(4) And matchOTT=0 And arenaCage=0
  If cUp(cyc)=1 Or (checkA#>150 And checkA#<210) Then pYA#(cyc)=180 : value=111
 EndIf
 ;WEST - throw right into ring
 If pY#(cyc)=wGround# And pZ#(cyc)>wBlockZ1#(1)+24 And pZ#(cyc)<wBlockZ2#(1)-24 And pX#(cyc)>wBlockX1#(1)-2 And pX#(cyc)<wBlockX1#(1)+2
  If cRight(cyc)=1 Or (checkA#>60 And checkA#<120) Then pYA#(cyc)=90 : value=110
 EndIf
 ;WEST - throw left out of ring
 If pY#(cyc)=wStage# And pZ#(cyc)>wBlockZ1#(1)+24 And pZ#(cyc)<wBlockZ2#(1)-24 And pX#(cyc)>wBlockX2#(2)-2 And pX#(cyc)<wBlockX2#(2)+2 And matchOTT=0 And arenaCage=0
  If cLeft(cyc)=1 Or (checkA#>240 And checkA#<300) Then pYA#(cyc)=270 : value=111
 EndIf
 ;EAST - throw left into ring
 If pY#(cyc)=wGround# And pZ#(cyc)>wBlockZ1#(1)+24 And pZ#(cyc)<wBlockZ2#(1)-24 And pX#(cyc)>wBlockX2#(1)-2 And pX#(cyc)<wBlockX2#(1)+2
  If cLeft(cyc)=1 Or (checkA#>240 And checkA#<300) Then pYA#(cyc)=270 : value=110
 EndIf
 ;EAST - throw right out of ring
 If pY#(cyc)=wStage# And pZ#(cyc)>wBlockZ1#(1)+24 And pZ#(cyc)<wBlockZ2#(1)-24 And pX#(cyc)>wBlockX1#(3)-2 And pX#(cyc)<wBlockX1#(3)+2 And matchOTT=0 And arenaCage=0
  If cRight(cyc)=1 Or (checkA#>60 And checkA#<120) Then pYA#(cyc)=90 : value=111
 EndIf
 Return value
End Function

;SHAKE RING (ALL ROPES)
Function ShakeRing(cyc)
 If InConfines(CurrX#(cyc),CurrZ#(cyc),0)
  For count=1 To 4
   randy=Rnd(0,4)
   If randy=0 Then TouchRope(0,count,1)
  Next
  For count=5 To 8
   randy=Rnd(0,2)
   If randy=0 Then TouchRope(0,count,1)
  Next
  For count=9 To 12
   TouchRope(0,count,1)
  Next
 EndIf
End Function