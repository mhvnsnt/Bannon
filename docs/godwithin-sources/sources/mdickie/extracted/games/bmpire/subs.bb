;//////////////////////// BOOKING MPIRE - GROUND MOVES //////////////////////////////////

Function GroundAnims(cyc)
 ;GROUND LUNGE
 If pAnim(cyc)=500
  pReady(cyc)=0 : pState(cyc)=-1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2,Seq(27),5
  If pAnimTim(cyc)=6 Then ProduceSound(sSwing,22000,0.4)
  ;If pAnimTim(cyc)>4 And pAnimTim(cyc)<15 Then MoveEntity p(cyc),0,0,0.2
  ;pX#(cyc)=EntityX(p(cyc)) : pZ#(cyc)=EntityZ(p(cyc))
  If pAnimTim(cyc)=17
   sting=1
   For v=1 To no_plays
    If StompViable(v)=1 And sting=1 And pAnim(v)<>90 ;And pPinning(v)=0 And pPinner(v)=0 
	 If InRange(cyc,v,3,5)=1
	  ProduceSound(sShuffle,22050,0) : ProduceSound(sPain(1),16000,0)
	  pAnim(cyc)=ClosestLimb(cyc,v) : pAnimTim(cyc)=0 : sting=0
	  pOldAnim(v)=pAnim(v) : pAnim(v)=502 : pAnimTim(v)=0
	  pGrappling(cyc)=v : pGrappler(v)=cyc
	  If pTouched(v)<>cyc Then pChecked(v)=0
	  pTouched(v)=cyc : pHP(v)=pHP(v)+Rnd(0,1)
	  If pControl(v)=0 Or optAutoFoc=1 Then pFoc(v)=cyc
	 EndIf
	EndIf
   Next
  EndIf
  If pAnimTim(cyc)=>40 Then Revert(cyc)
 EndIf
 ;////////////////////////////// LEG GRAPPLING ////////////////////////////////////////
.Legs
 ;CRUISE TO LEGS
 If pAnim(cyc)=501
  pReady(cyc)=0 : pState(cyc)=-1 : v=pGrappling(cyc)
  pExcusedPlays(cyc)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),1,2.2,Seq(28),1
  pStepTim(cyc)=pStepTim(cyc)+1
  ;make victim viable
  conflict=0
  PlaceDummy(v,pYA#(v))
  MoveEntity dummy,0,0,20
  checkX#=EntityX(dummy) : checkZ#=EntityZ(dummy)
  For b=1 To no_blocks
   If checkX#<wBlockX2#(b)+2 And checkX#>wBlockX1#(b)-2 And checkZ#<wBlockZ2#(b)+2 And checkZ#>wBlockZ1#(b)-2 And pY#(v)>wBlockY1#(b) And pY#(v)<wBlockY2#(b)
    conflict=1
   EndIf
  Next
  For b=1 To no_items
   If checkX#<iX#(b)+30 And checkX#>iX#(b)-30 And checkX#<iZ#(b)+30 And checkX#>iZ#(b)-30 And pY#(v)>iY#(b)-5 And pY#(v)<iY#(b)+10 And iState(b)=0
    If ItemCollide(v,b,checkX#,checkZ#,0.5)=1 Then conflict=1
   EndIf
  Next
  If conflict=1
   PlaceDummy(v,pYA#(v))
   MoveEntity dummy,0,0,-1
   pX#(v)=EntityX(dummy) : pZ#(v)=EntityZ(dummy)
  EndIf
  ;find location
  PlaceDummy(v,pYA#(v))
  MoveEntity dummy,0,0,20
  pTX#(cyc)=EntityX(dummy) : pTZ#(cyc)=EntityZ(dummy)
  CruiseToPosition(cyc,pTX#(cyc),pTZ#(cyc),0.5)
  ;find angle
  pTA#(cyc)=CleanAngle#(pYA#(v)+180)
  CruiseToAngle(cyc,pTA#(cyc),5)
  ;satisfied?
  If pAnimTim(cyc)>50 Or (pX#(cyc)>pTX#(cyc)-2 And pX#(cyc)<pTX#(cyc)+2 And pZ#(cyc)>pTZ#(cyc)-2 And pZ#(cyc)<pTZ#(cyc)+2)
   If pOldAnim(v)=41 Or pOldAnim(v)=23 Then pAnim(cyc)=504 Else pAnim(cyc)=503
   pX#(cyc)=pX#(v) : pZ#(cyc)=pZ#(v) : pYA#(cyc)=pYA#(v) : pAnimTim(cyc)=0
   pProjX#(cyc)=pX#(cyc) : pProjZ#(cyc)=pZ#(cyc) : pOldProjX#(cyc)=pX#(cyc) : pOldProjZ#(cyc)=pZ#(cyc)
   pProjX#(v)=pX#(v) : pProjZ#(v)=pZ#(v) : pOldProjX#(v)=pX#(v) : pOldProjZ#(v)=pZ#(v)
  EndIf
 EndIf
 ;GROUND HOLD VICTIM
 If pAnim(cyc)=502
  pReady(cyc)=0
  If pAnim(pGrappler(cyc))<100 Then pAnim(cyc)=40 : pAnimTim(cyc)=0
 EndIf
 ;PICK-UP LEGS (normally)
 If pAnim(cyc)=503
  pReady(cyc)=0 : pState(cyc)=-1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.2,Seq(117),0 : Animate p(v),3,1.2,Seq(118),0
  If pAnimTim(cyc)=1 Then ProduceSound(sPain(1),16000,0)
  If pAnimTim(cyc)=5 Or pAnimTim(cyc)=18 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=10 Then PlaySound sStep1
  If pAnimTim(cyc)=>25 Then pAnim(cyc)=506 : pAnimTim(cyc)=0
 EndIf
 ;PICK-UP LEGS (turning onto back)
 If pAnim(cyc)=504
  pReady(cyc)=0 : pState(cyc)=-1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.5,Seq(121),0 : Animate p(v),3,1.5,Seq(122),0
  If pAnimTim(cyc)=20 Then ProduceSound(sPain(1),16000,0)
  If pAnimTim(cyc)=15 Then ProduceSound(sFall,8000,0.5)
  If pAnimTim(cyc)=8 Or pAnimTim(cyc)=20 Or pAnimTim(cyc)=35 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=12 Or pAnimTim(cyc)=27 Or pAnimTim(cyc)=40 Then PlaySound sStep1
  If pAnimTim(cyc)=>54 Then pAnim(cyc)=506 : pAnimTim(cyc)=0
 EndIf
 ;RELEASE LEGS
 If pAnim(cyc)=505
  pReady(cyc)=0 : pState(cyc)=-1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.8,Seq(125),5 : Animate p(v),3,1.8,Seq(126),5
  If pAnimTim(cyc)=4 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=10 Then ProduceSound(sFall,8000,0.5)
  If pAnimTim(cyc)=>20
   EndMove(cyc,v) : Revert(cyc) : pAnim(v)=40
   Animate p(cyc),3,1,Seq(1),0
   If pHP(cyc)<1 Then pHP(cyc)=1
  EndIf
 EndIf
 ;HOLD LEGS
 If pAnim(cyc)=506
  pReady(cyc)=0 : v=pGrappling(cyc)
  pState(cyc)=70 : pState(v)=71
  ResetExcuses(cyc,0) : ResetExcuses(v,0)
  pProjection(cyc)=1 : pProjection(v)=1
  pDT(v)=pDT(v)+Rnd(0,1) ;keep down time coasting!
  ;movement
  If pAnimTim(cyc)>3
   If cLeft(cyc)=1 Then pX#(v)=pX#(v)-0.25 : pTA#(cyc)=90
   If cRight(cyc)=1 Then pX#(v)=pX#(v)+0.25 : pTA#(cyc)=270 
   If cUp(cyc)=1 Then pZ#(v)=pZ#(v)+0.25 : pTA#(cyc)=0
   If cDown(cyc)=1 Then pZ#(v)=pZ#(v)-0.25 : pTA#(cyc)=180
   If cLeft(cyc)=1 And cUp(cyc)=1 Then pTA#(cyc)=45
   If cRight(cyc)=1 And cUp(cyc)=1 Then pTA#(cyc)=315 
   If cLeft(cyc)=1 And cDown(cyc)=1 Then pTA#(cyc)=135
   If cRight(cyc)=1 And cDown(cyc)=1 Then pTA#(cyc)=225
   If DirPressed(cyc)=1
    pStepTim(cyc)=pStepTim(cyc)+2 : pState(cyc)=72 : pState(v)=73 
    CruiseToAngle(cyc,pTA#(cyc),1.5)
   EndIf
  EndIf
  ;consistant positioning
  EnforceBlocks(v)
  pX#(cyc)=pX#(v) : pY#(cyc)=pY#(v) : pZ#(cyc)=pZ#(v) : pYA#(v)=pYA#(cyc)
  EnforceBlocks(cyc)
  If pX#(cyc)<pX#(v)-0.5 Or pX#(cyc)>pX#(v)+0.5 Or pZ#(cyc)<pZ#(v)-0.5 Or pZ#(cyc)>pZ#(v)+0.5 Then pAnim(cyc)=505 : pAnimTim(cyc)=-1
  ;*actions*
  If pAnimTim(cyc)>3 And pAnim(cyc)<>505
   ;player input
   If pControl(cyc)>0
    If cGrab(cyc)=1 Then pAnim(cyc)=505 : pAnimTim(cyc)=-1
    If cGrab(cyc)=1 And DirPressed(cyc)=1 Then pAnim(cyc)=510 : pAnimTim(cyc)=0
    If cAttack(cyc)=1 Then pAnim(cyc)=lsubAnim(charLegSubA(pChar(cyc))) : pAnimTim(cyc)=0
    If cRun(cyc)=1 Then pAnim(cyc)=lsubAnim(charLegSubB(pChar(cyc))) : pAnimTim(cyc)=0
    If cPick(cyc)=1
     randy=Rnd(1,2)
     If randy=1 Then pAnim(cyc)=lsubAnim(charLegSubA(pChar(cyc))) : pAnimTim(cyc)=0
     If randy=2 Then pAnim(cyc)=lsubAnim(charLegSubB(pChar(cyc))) : pAnimTim(cyc)=0
    EndIf
   EndIf
   ;CPU input
   If pControl(cyc)=0
    randy=Rnd(0,85)
    If (pJob(cyc)=1 Or pTeam(cyc)=pTeam(v)) And randy=>4 And randy=<7 Then randy=Rnd(0,1)
    If pJob(cyc)=0 And matchOTT=1 And randy=>4 And randy=<7 Then randy=1
    If randy=0 Then pAnim(cyc)=505 : pAnimTim(cyc)=-1
    If randy=1 Or randy=2 Or randy=3 Then pAnim(cyc)=510 : pAnimTim(cyc)=0
    If randy=4 Or randy=5 Then pAnim(cyc)=lsubAnim(charLegSubA(pChar(cyc))) : pAnimTim(cyc)=0
    If randy=6 Or randy=7 Then pAnim(cyc)=lsubAnim(charLegSubB(pChar(cyc))) : pAnimTim(cyc)=0
   EndIf
   ;break out
   If pDT(v)=0 Then randy=Rnd(0,100) Else randy=Rnd(0,300)
   If pSpecial(v)>0 Or pAnim(cyc)=>510 Then randy=Rnd(0,20) 
   If randy=0
    PlaySound sHit(3) : pGrappler(v)=0 : pGrappling(cyc)=0
    EndMove(cyc,v) : Animate p(cyc),3,1,Seq(1),0
    pAnim(cyc)=Rnd(30,31) : pAnimTim(cyc)=-1
    pAnim(v)=42 : pAnimTim(v)=0 : entScore=entScore+5
   EndIf
  EndIf
 EndIf
 ;---------------------------- LEG MOVES --------------------------------------------
.LegMoves
 ;DRAG ONTO FEET
 If pAnim(cyc)=510
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pState(cyc)=-1 : pState(v)=-1 : pProjection(cyc)=1 : pProjection(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.5,Seq(127),1 : Animate p(v),3,1.5,Seq(128),1
  If pAnimTim(cyc)=5 Or pAnimTim(cyc)=20 Or pAnimTim(cyc)=35 Or pAnimTim(cyc)=50 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=10 Or pAnimTim(cyc)=27 Or pAnimTim(cyc)=45 Then PlaySound sStep1
  If pAnimTim(cyc)=15 Then ProduceSound(sPain(1),16000,0)
 randy=Rnd(0,pSkl(cyc)/9) ;fuck up
  If randy=<0 And pAnimTim(cyc)=35 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>51
   EndMove(cyc,v) : Revert(cyc) : pReady(cyc)=0
   pGrappling(cyc)=v : pGrappler(v)=cyc
   pAnim(cyc)=101 : pAnimTim(cyc)=-1
   Animate p(cyc),3,1,Seq(21),0
   pAnim(v)=102 : pAnimTim(v)=0
   Animate p(v),3,1,Seq(72),0
   ;perfect positioning
   PositionEntity p(cyc),pX#(cyc),pY#(cyc),pZ#(cyc)
   PlaceDummy(cyc,pYA#(cyc))
   MoveEntity dummy,0,0,11
   pX#(v)=EntityX(dummy) : pZ#(v)=EntityZ(dummy)
   PositionEntity p(v),pX#(v),pY#(v),pZ#(v)
  EndIf
 EndIf
 ;SHARPSHOOTER
 If pAnim(cyc)=511
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pState(cyc)=-1 : pState(v)=-1 : pProjection(cyc)=1 : pProjection(v)=1
  ;apply
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2,Seq(129),1 : Animate p(v),3,2,Seq(130),1
  If pAnimTim(cyc)=5 Then Pop(cyc,Rnd(2,11),0) : DropWeapon(cyc,3)
  If pAnimTim(cyc)=10 Or pAnimTim(cyc)=40 Or pAnimTim(cyc)=65 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=25 Or pAnimTim(cyc)=66 Then ProduceSound(sImpact2,22050,0.6)
  If pAnimTim(cyc)=52 Then PlaySound sPain(Rnd(1,3))
  If pAnimTim(cyc)=60 Then ProduceSound(sFall,8000,0.4)
  randy=Rnd(0,pSkl(cyc)/15) ;fuck up
  If randy=<0 And pAnimTim(cyc)=50 Then FuckUp(cyc,v)
  ;wrench
  If pAnimTim(cyc)=72
   Pop(cyc,Rnd(2,11),1) : PlaySound sPain(3) : pStretched(v)=1 : entScore=entScore+3
   If pSpecial(cyc)>0 Then speeder#=1.5 Else speeder#=Rnd(0.7,1.3)
   Animate p(cyc),1,speeder#,Seq(131),1 : Animate p(v),1,speeder#,Seq(132),1
  EndIf
  If pAnimTim(cyc)=>72 And pAnimTim(cyc)<1000 Then SubEffects(cyc,v,72,23,5,0.07,1)
  ;leave
  If pAnimTim(cyc)=1000 Then Animate p(cyc),3,-2,Seq(129),1 : Animate p(v),3,-2,Seq(130),1
  If pAnimTim(cyc)=1005 Then Pop(cyc,5,0)
  If pAnimTim(cyc)=1030 Then ProduceSound(sFall,8000,0.4)
  If pAnimTim(cyc)=>1060 Then pAnim(cyc)=505 : pAnimTim(cyc)=-1
 EndIf
 ;BOSTON CRAB
 If pAnim(cyc)=512
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pState(cyc)=-1 : pState(v)=-1 : pProjection(cyc)=1 : pProjection(v)=1
  ;apply
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.5,Seq(180),1 : Animate p(v),3,1.5,Seq(181),1
  If pAnimTim(cyc)=5 Then Pop(cyc,Rnd(2,11),0) : DropWeapon(cyc,3)
  If pAnimTim(cyc)=10 Or pAnimTim(cyc)=35 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=35 Then ProduceSound(sImpact2,22050,0.6)
  If pAnimTim(cyc)=20 Then PlaySound sPain(Rnd(1,3))
  If pAnimTim(cyc)=30 Then ProduceSound(sFall,8000,0.4)
  randy=Rnd(0,pSkl(cyc)/10) ;fuck up
  If randy=<0 And pAnimTim(cyc)=24 Then FuckUp(cyc,v)
  ;wrench
  If pAnimTim(cyc)=46
   Pop(cyc,Rnd(2,11),0) : PlaySound sPain(3) : pStretched(v)=1 : entScore=entScore+3
   If pSpecial(cyc)>0 Then speeder#=1.5 Else speeder#=Rnd(0.7,1.3)
   Animate p(cyc),1,speeder#,Seq(182),1 : Animate p(v),1,speeder#,Seq(183),1
  EndIf
  If pAnimTim(cyc)=>46 And pAnimTim(cyc)<1000 Then SubEffects(cyc,v,46,23,10,0.07,1)
  ;leave
  If pAnimTim(cyc)=1000 Then Animate p(cyc),3,-1.5,Seq(180),1 : Animate p(v),3,-1.5,Seq(181),1
  If pAnimTim(cyc)=1005 Then Pop(cyc,5,0)
  If pAnimTim(cyc)=1020 Then ProduceSound(sFall,8000,0.4)
  If pAnimTim(cyc)=>1041 Then pAnim(cyc)=505 : pAnimTim(cyc)=-1
 EndIf
 ;HALF CRAB
 If pAnim(cyc)=513
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pState(cyc)=-1 : pState(v)=-1 : pProjection(cyc)=1 : pProjection(v)=1
  ;apply
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.5,Seq(190),1 : Animate p(v),3,1.5,Seq(191),1
  If pAnimTim(cyc)=5 Then Pop(cyc,Rnd(2,11),0) : DropWeapon(cyc,3)
  If pAnimTim(cyc)=10 Or pAnimTim(cyc)=35 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=35 Then ProduceSound(sImpact2,22050,0.6)
  If pAnimTim(cyc)=20 Then PlaySound sPain(Rnd(1,3))
  If pAnimTim(cyc)=30 Then ProduceSound(sFall,8000,0.4)
  randy=Rnd(0,pSkl(cyc)/10) ;fuck up
  If randy=<0 And pAnimTim(cyc)=24 Then FuckUp(cyc,v)
  ;wrench
  If pAnimTim(cyc)=46
   Pop(cyc,Rnd(2,11),0) : PlaySound sPain(3) : pStretched(v)=1 : entScore=entScore+3
   If pSpecial(cyc)>0 Then speeder#=1.5 Else speeder#=Rnd(0.7,1.3)
   Animate p(cyc),1,speeder#,Seq(192),1 : Animate p(v),1,speeder#,Seq(193),1
  EndIf
  If pAnimTim(cyc)=>46 And pAnimTim(cyc)<1000 Then SubEffects(cyc,v,46,30,20,0.07,1)
  ;leave
  If pAnimTim(cyc)=1000 Then Animate p(cyc),3,-1.5,Seq(190),1 : Animate p(v),3,-1.5,Seq(191),1
  If pAnimTim(cyc)=1005 Then Pop(cyc,5,0)
  If pAnimTim(cyc)=1020 Then ProduceSound(sFall,8000,0.4)
  If pAnimTim(cyc)=>1041 Then pAnim(cyc)=505 : pAnimTim(cyc)=-1
 EndIf
 ;ANKLE LOCK
 If pAnim(cyc)=514
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pState(cyc)=-1 : pState(v)=-1 : pProjection(cyc)=1 : pProjection(v)=1
  ;apply
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.5,Seq(194),1 : Animate p(v),3,1.5,Seq(195),1
  If pAnimTim(cyc)=5 Then Pop(cyc,Rnd(2,11),0) : DropWeapon(cyc,3)
  If pAnimTim(cyc)=10 Or pAnimTim(cyc)=35 Then ProduceSound(sShuffle,22050,1)
  If pAnimTim(cyc)=15 Then PlaySound sPain(Rnd(1,3))
  If pAnimTim(cyc)=27 Then ProduceSound(sFall,8000,0.5)
  randy=Rnd(0,pSkl(cyc)/10) ;fuck up
  If randy=<0 And pAnimTim(cyc)=24 Then FuckUp(cyc,v)
  ;wrench
  If pAnimTim(cyc)=43
   Pop(cyc,Rnd(2,11),1) : PlaySound sPain(3) : pStretched(v)=1 : entScore=entScore+3
   If pSpecial(cyc)>0 Then speeder#=1.7 Else speeder#=Rnd(1,1.4)
   Animate p(cyc),1,speeder#,Seq(196),1 : Animate p(v),1,speeder#,Seq(197),1
  EndIf
  If pAnimTim(cyc)=>43 And pAnimTim(cyc)<1000 Then SubEffects(cyc,v,43,26,6,0.08,1)
  ;leave
  If pAnimTim(cyc)=1000 Then Animate p(cyc),3,-1.5,Seq(194),1 : Animate p(v),3,-1.5,Seq(195),1
  If pAnimTim(cyc)=1005 Then Pop(cyc,5,0)
  If pAnimTim(cyc)=1020 Then ProduceSound(sFall,8000,0.4)
  If pAnimTim(cyc)=>1038 Then pAnim(cyc)=505 : pAnimTim(cyc)=-1
 EndIf
 ;FIGURE 4 LEGLOCK
 If pAnim(cyc)=515
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pState(cyc)=-1 : pState(v)=-1 : pProjection(cyc)=1 : pProjection(v)=1
  ;apply
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2,Seq(220),1 : Animate p(v),3,2,Seq(221),1
  If pAnimTim(cyc)=5 Then Pop(cyc,Rnd(2,11),0) : DropWeapon(cyc,3)
  If pAnimTim(cyc)=10 Or pAnimTim(cyc)=25 Or pAnimTim(cyc)=39 Then ProduceSound(sShuffle,22050,1)
  If pAnimTim(cyc)=20 Or pAnimTim(cyc)=32 Then PlaySound sStep1
  If pAnimTim(cyc)=52 Then PlaySound sPain(Rnd(1,3))
  If pAnimTim(cyc)=60 Then ProduceSound(sFall,8000,0.7)
  randy=Rnd(0,pSkl(cyc)/15) ;fuck up
  If randy=<0 And pAnimTim(cyc)=50 Then FuckUp(cyc,v)
  ;wrench
  If pAnimTim(cyc)=80
   Pop(cyc,Rnd(2,11),1) : PlaySound sPain(3) : pStretched(v)=1 : entScore=entScore+3
   If pSpecial(cyc)>0 Then speeder#=1.1 Else speeder#=Rnd(0.5,0.8)
   Animate p(cyc),1,speeder#,Seq(222),1 : Animate p(v),1,speeder#,Seq(223),1
  EndIf
  If pAnimTim(cyc)=>80 And pAnimTim(cyc)<1000 Then SubEffects(cyc,v,80,23,5,0.05,1)
  ;leave
  If pAnimTim(cyc)=1000 Then Animate p(cyc),3,-2.5,Seq(220),1 : Animate p(v),3,-2.5,Seq(221),1
  If pAnimTim(cyc)=1005 Then Pop(cyc,5,0)
  If pAnimTim(cyc)=>1060 Then pAnim(cyc)=505 : pAnimTim(cyc)=-1
 EndIf
 ;SPINNING TOE HOLD
 If pAnim(cyc)=516
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pState(cyc)=-1 : pState(v)=-1 : pProjection(cyc)=1 : pProjection(v)=1
  ;apply
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.5,Seq(224),1 : Animate p(v),3,1.5,Seq(225),1
  If pAnimTim(cyc)=5 Then Pop(cyc,Rnd(2,11),0) : DropWeapon(cyc,3)
  If pAnimTim(cyc)=10 Then ProduceSound(sShuffle,22050,1)
  If pAnimTim(cyc)=25 Then PlaySound sStep1
  randy=Rnd(0,pSkl(cyc)/10) ;fuck up
  If randy=<0 And pAnimTim(cyc)=20 Then FuckUp(cyc,v)
  ;wrench
  If pAnimTim(cyc)=26
   Pop(cyc,Rnd(2,11),0) : PlaySound sPain(3) : pStretched(v)=1 : entScore=entScore+3
   If pSpecial(cyc)>0 Then speeder#=1.3 Else speeder#=Rnd(0.65,1)
   Animate p(cyc),2,speeder#,Seq(226),1 : Animate p(v),2,speeder#,Seq(227),1
  EndIf
  If pAnimTim(cyc)=>26 And pAnimTim(cyc)<1000 Then SubEffects(cyc,v,26,30,20,0.05,1)
  ;leave
  If pAnimTim(cyc)=1000 Then Animate p(cyc),3,-1.5,Seq(224),5 : Animate p(v),3,-1.5,Seq(225),5
  If pAnimTim(cyc)=1005 Then Pop(cyc,5,0)
  If pAnimTim(cyc)=>1022 Then pAnim(cyc)=505 : pAnimTim(cyc)=-1
 EndIf
 ;GROIN KICK
 If pAnim(cyc)=517
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pState(cyc)=-1 : pState(v)=-1 : pProjection(cyc)=1 : pProjection(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.2,Seq(228),1 : Animate p(v),3,1.2,Seq(229),1
  If pAnimTim(cyc)=5 Then DropWeapon(cyc,3)
  If pAnimTim(cyc)=16 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=45 Or pAnimTim(cyc)=62 Then Pop(cyc,Rnd(2,9),0)
  If pAnimTim(cyc)=75 Then PlaySound sSwing
  If pAnimTim(cyc)=79
   PlaySound sHit(5) : PlaySound sPain(3) : Pop(cyc,Rnd(2,9),0) : entScore=entScore+10
   pHealth(v)=pHealth(v)-3 : pHeat(cyc)=pHeat(cyc)+5 : pHeat(v)=pHeat(v)-5 
  EndIf
  If pAnimTim(cyc)=83 Or pAnimTim(cyc)=88 Then PlaySound sPain(Rnd(1,2))
  If pAnimTim(cyc)=92 Then ProduceSound(sFall,8000,0.6)
  If pAnimTim(cyc)=>116
   EndMove(cyc,v) : Revert(cyc) : pAnim(v)=40
   Animate p(cyc),3,1,Seq(1),0
  EndIf
 EndIf
 ;LEG WRENCH
 If pAnim(cyc)=518
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pState(cyc)=-1 : pState(v)=-1 : pProjection(cyc)=1 : pProjection(v)=1
  ;apply
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.5,Seq(261),1 : Animate p(v),3,1.5,Seq(262),1
  If pAnimTim(cyc)=5 Then Pop(cyc,Rnd(2,11),0) : DropWeapon(cyc,3)
  If pAnimTim(cyc)=16 Or pAnimTim(cyc)=41 Then ProduceSound(sShuffle,22050,1)
  If pAnimTim(cyc)=30 Then PlaySound sStep1
  If pAnimTim(cyc)=48 Then PlaySound sImpact2
  If pAnimTim(cyc)=51 Then ProduceSound(sFall,8000,0.8)
  randy=Rnd(0,pSkl(cyc)/10) ;fuck up
  If randy=<0 And pAnimTim(cyc)=43 Then FuckUp(cyc,v)
  ;wrench
  If pAnimTim(cyc)=56
   Pop(cyc,Rnd(2,11),0) : PlaySound sPain(3) : pStretched(v)=1 : entScore=entScore+3
   If pSpecial(cyc)>0 Then speeder#=1.3 Else speeder#=Rnd(0.6,1.0)
   Animate p(cyc),1,speeder#,Seq(263),1 : Animate p(v),1,speeder#,Seq(264),1
  EndIf
  If pAnimTim(cyc)=>56 And pAnimTim(cyc)<1000 Then SubEffects(cyc,v,56,30,20,0.05,1)
  ;leave
  If pAnimTim(cyc)=1000 Then Animate p(cyc),3,-2,Seq(261),1 : Animate p(v),3,-2,Seq(262),1
  If pAnimTim(cyc)=1005 Then Pop(cyc,5,0)
  If pAnimTim(cyc)=1015 Then ProduceSound(sFall,8000,0.4)
  If pAnimTim(cyc)=>1038 Then pAnim(cyc)=505 : pAnimTim(cyc)=-1
 EndIf

 ;//////////////////////////// HEAD GRAPPLING //////////////////////////////////
.Head
 ;CRUISE TO HEAD
 If pAnim(cyc)=601
  pReady(cyc)=0 : pState(cyc)=-1 : v=pGrappling(cyc)
  pExcusedPlays(cyc)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),1,2.2,Seq(28),1
  pStepTim(cyc)=pStepTim(cyc)+1
  ;make victim viable
  conflict=0
  PlaceDummy(v,pYA#(v))
  MoveEntity dummy,0,0,-20
  checkX#=EntityX(dummy) : checkZ#=EntityZ(dummy)
  For b=1 To no_blocks
   If checkX#<wBlockX2#(b)+2 And checkX#>wBlockX1#(b)-2 And checkZ#<wBlockZ2#(b)+2 And checkZ#>wBlockZ1#(b)-2 And pY#(v)>wBlockY1#(b) And pY#(v)<wBlockY2#(b)
    conflict=1
   EndIf
  Next
  For b=1 To no_items
   If checkX#<iX#(b)+30 And checkX#>iX#(b)-30 And checkX#<iZ#(b)+30 And checkX#>iZ#(b)-30 And pY#(v)>iY#(b)-5 And pY#(v)<iY#(b)+10 And iState(b)=0
    If ItemCollide(v,b,checkX#,checkZ#,0.5)=1 Then conflict=1
   EndIf
  Next
  If conflict=1
   PlaceDummy(v,pYA#(v))
   MoveEntity dummy,0,0,1
   pX#(v)=EntityX(dummy) : pZ#(v)=EntityZ(dummy)
  EndIf
  ;find location
  PlaceDummy(v,pYA#(v))
  MoveEntity dummy,0,0,-20
  pTX#(cyc)=EntityX(dummy) : pTZ#(cyc)=EntityZ(dummy)
  CruiseToPosition(cyc,pTX#(cyc),pTZ#(cyc),0.5)
  ;find angle
  pTA#(cyc)=CleanAngle#(pYA#(v))
  CruiseToAngle(cyc,pTA#(cyc),5)
  ;satisfied?
  If pAnimTim(cyc)>50 Or (pX#(cyc)>pTX#(cyc)-2 And pX#(cyc)<pTX#(cyc)+2 And pZ#(cyc)>pTZ#(cyc)-2 And pZ#(cyc)<pTZ#(cyc)+2)
   If pOldAnim(v)=41 Or pOldAnim(v)=23 Then pAnim(cyc)=604 Else pAnim(cyc)=603
   pX#(cyc)=pX#(v) : pZ#(cyc)=pZ#(v) : pYA#(cyc)=pYA#(v) : pAnimTim(cyc)=0
   pProjX#(cyc)=pX#(cyc) : pProjZ#(cyc)=pZ#(cyc) : pOldProjX#(cyc)=pX#(cyc) : pOldProjZ#(cyc)=pZ#(cyc)
   pProjX#(v)=pX#(v) : pProjZ#(v)=pZ#(v) : pOldProjX#(v)=pX#(v) : pOldProjZ#(v)=pZ#(v)
  EndIf
 EndIf
 ;PICK-UP HEAD (normally)
 If pAnim(cyc)=603
  pReady(cyc)=0 : pState(cyc)=-1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.75,Seq(133),0 : Animate p(v),3,1.75,Seq(134),0
  If pAnimTim(cyc)=1 Then ProduceSound(sPain(1),16000,0)
  If pAnimTim(cyc)=5 Or pAnimTim(cyc)=19 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=10 Then PlaySound sStep1
  If pAnimTim(cyc)=>28 Then pAnim(cyc)=606 : pAnimTim(cyc)=0
 EndIf
 ;PICK-UP HEAD (turning onto back)
 If pAnim(cyc)=604
  pReady(cyc)=0 : pState(cyc)=-1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2,Seq(137),0 : Animate p(v),3,2,Seq(138),0
  If pAnimTim(cyc)=15 Then ProduceSound(sFall,8000,0.5)
  If pAnimTim(cyc)=20 Then ProduceSound(sPain(1),16000,0)
  If pAnimTim(cyc)=8 Or pAnimTim(cyc)=20 Or pAnimTim(cyc)=35 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=12 Or pAnimTim(cyc)=27 Or pAnimTim(cyc)=40 Then PlaySound sStep1
  If pAnimTim(cyc)=>47 Then pAnim(cyc)=606 : pAnimTim(cyc)=0
 EndIf
 ;RELEASE HEAD
 If pAnim(cyc)=605
  pReady(cyc)=0 : pState(cyc)=-1 : v=pGrappling(cyc)
  pProjection(cyc)=1 : pProjection(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.8,Seq(141),5 : Animate p(v),3,1.8,Seq(142),5
  If pAnimTim(cyc)=4 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=10 Then ProduceSound(sFall,8000,0.5)
  If pAnimTim(cyc)=>19
   EndMove(cyc,v) : Revert(cyc) : pAnim(v)=40
   Animate p(cyc),3,1,Seq(1),0
   If pHP(cyc)<1 Then pHP(cyc)=1
  EndIf
 EndIf
 ;HOLD HEAD
 If pAnim(cyc)=606
  pReady(cyc)=0 : v=pGrappling(cyc)
  pState(cyc)=80 : pState(v)=81
  ResetExcuses(cyc,0) : ResetExcuses(v,0)
  pProjection(cyc)=1 : pProjection(v)=1
  pDT(v)=pDT(v)+Rnd(0,1) ;keep down time coasting!
  ;movement
  If pAnimTim(cyc)>3
   If cLeft(cyc)=1 Then pX#(v)=pX#(v)-0.2 : pTA#(cyc)=270
   If cRight(cyc)=1 Then pX#(v)=pX#(v)+0.2 : pTA#(cyc)=90 
   If cUp(cyc)=1 Then pZ#(v)=pZ#(v)+0.2 : pTA#(cyc)=180
   If cDown(cyc)=1 Then pZ#(v)=pZ#(v)-0.2 : pTA#(cyc)=0
   If cLeft(cyc)=1 And cUp(cyc)=1 Then pTA#(cyc)=225
   If cRight(cyc)=1 And cUp(cyc)=1 Then pTA#(cyc)=135 
   If cLeft(cyc)=1 And cDown(cyc)=1 Then pTA#(cyc)=315
   If cRight(cyc)=1 And cDown(cyc)=1 Then pTA#(cyc)=45
   If DirPressed(cyc)=1
    pStepTim(cyc)=pStepTim(cyc)+2 : pState(cyc)=82 : pState(v)=83 
    CruiseToAngle(cyc,pTA#(cyc),1)
   EndIf
  EndIf
  ;consistant positioning
  EnforceBlocks(v)
  pX#(cyc)=pX#(v) : pY#(cyc)=pY#(v) : pZ#(cyc)=pZ#(v) : pYA#(v)=pYA#(cyc)
  EnforceBlocks(cyc)
  If pX#(cyc)<pX#(v)-0.5 Or pX#(cyc)>pX#(v)+0.5 Or pZ#(cyc)<pZ#(v)-0.5 Or pZ#(cyc)>pZ#(v)+0.5 Then pAnim(cyc)=605 : pAnimTim(cyc)=-1
  ;*actions*
  If pAnimTim(cyc)>3 And pAnim(cyc)<>605
   ;player input
   If pControl(cyc)>0
    If cGrab(cyc)=1 Then pAnim(cyc)=605 : pAnimTim(cyc)=-1
    If cGrab(cyc)=1 And DirPressed(cyc)=1 Then pAnim(cyc)=610 : pAnimTim(cyc)=0
    If cAttack(cyc)=1 Then pAnim(cyc)=hsubAnim(charHeadSubA(pChar(cyc))) : pAnimTim(cyc)=0
    If cRun(cyc)=1 Then pAnim(cyc)=hsubAnim(charHeadSubB(pChar(cyc))) : pAnimTim(cyc)=0
    If cPick(cyc)=1
     randy=Rnd(1,2) 
     If randy=1 Then pAnim(cyc)=hsubAnim(charHeadSubA(pChar(cyc))) : pAnimTim(cyc)=0
     If randy=2 Then pAnim(cyc)=hsubAnim(charHeadSubB(pChar(cyc))) : pAnimTim(cyc)=0
    EndIf
   EndIf
   ;CPU input
   If pControl(cyc)=0
    randy=Rnd(0,85)
    If (pJob(cyc)=1 Or pTeam(cyc)=pTeam(v)) And randy=>4 And randy=<7 Then randy=Rnd(0,1)
    If pJob(cyc)=0 And matchOTT=1 And randy=>4 And randy=<7 Then randy=1
    If randy=0 Then pAnim(cyc)=605 : pAnimTim(cyc)=-1
    If randy=1 Or randy=2 Or randy=3 Then pAnim(cyc)=610 : pAnimTim(cyc)=0
    If randy=4 Or randy=5 Then pAnim(cyc)=hsubAnim(charHeadSubA(pChar(cyc))) : pAnimTim(cyc)=0
    If randy=6 Or randy=7 Then pAnim(cyc)=hsubAnim(charHeadSubB(pChar(cyc))) : pAnimTim(cyc)=0
   EndIf
   ;break out
   If pDT(v)=0 Then randy=Rnd(0,100) Else randy=Rnd(0,300)
   If pSpecial(v)>0 Or pAnim(cyc)=>610 Then randy=Rnd(0,20)
   If pX#(cyc)<pX#(v)-2 Or pX#(cyc)>pX#(v)+2 Or pZ#(cyc)<pZ#(v)-2 Or pZ#(cyc)>pZ#(v)+2 Then randy=0
   If randy=0
    PlaySound sHit(3) : pGrappler(v)=0 : pGrappling(cyc)=0
    EndMove(cyc,v) : Animate p(cyc),3,1,Seq(1),0
    pAnim(cyc)=Rnd(30,31) : pAnimTim(cyc)=-1
    pAnim(v)=42 : pAnimTim(v)=0 : entScore=entScore+5
   EndIf
  EndIf
 EndIf
 ;---------------------------- HEAD MOVES --------------------------------------------
.HeadMoves
 ;DRAG ONTO FEET
 If pAnim(cyc)=610
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pState(cyc)=-1 : pState(v)=-1 : pProjection(cyc)=1 : pProjection(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2,Seq(143),1 : Animate p(v),3,2,Seq(144),1
  If pAnimTim(cyc)=9 Then ProduceSound(sFall,8000,0.5)
  If pAnimTim(cyc)=4 Or pAnimTim(cyc)=18 Or pAnimTim(cyc)=47 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=28 Or pAnimTim(cyc)=38 Or pAnimTim(cyc)=54 Then PlaySound sStep1
  If pAnimTim(cyc)=18 Then ProduceSound(sPain(1),16000,0)
  randy=Rnd(0,pSkl(cyc)/9) ;fuck up
  If randy=<0 And pAnimTim(cyc)=42 Then FuckUp(cyc,v)
  If pAnimTim(cyc)=>57
   EndMove(cyc,v) : Revert(cyc) : pReady(cyc)=0
   pGrappling(cyc)=v : pGrappler(v)=cyc
   pAnim(cyc)=101 : pAnimTim(cyc)=-1
   Animate p(cyc),3,1,Seq(21),0
   pAnim(v)=102 : pAnimTim(v)=0 : pYA#(v)=pYA#(v)+180
   Animate p(v),3,1,Seq(72),0
   ;perfect positioning
   PositionEntity p(cyc),pX#(cyc),pY#(cyc),pZ#(cyc)
   PlaceDummy(cyc,pYA#(cyc))
   MoveEntity dummy,0,0,11
   pX#(v)=EntityX(dummy) : pZ#(v)=EntityZ(dummy)
   PositionEntity p(v),pX#(v),pY#(v),pZ#(v)
  EndIf
 EndIf
 ;SLEEPER HOLD
 If pAnim(cyc)=611
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pState(cyc)=-1 : pState(v)=-1 : pProjection(cyc)=1 : pProjection(v)=1
  ;apply
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.5,Seq(145),1 : Animate p(v),3,1.5,Seq(146),1
  If pAnimTim(cyc)=5 Then Pop(cyc,Rnd(2,11),0) : DropWeapon(cyc,0)
  If pAnimTim(cyc)=5 Or pAnimTim(cyc)=20 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=15 Then ProduceSound(sImpact2,22050,0.4)
  ;wrench
  If pAnimTim(cyc)=23
   Pop(cyc,Rnd(2,11),0) : PlaySound sPain(3) : pStretched(v)=1 : entScore=entScore+3
   If pSpecial(cyc)>0 Then speeder#=1.5 Else speeder#=Rnd(0.6,1.3)
   Animate p(cyc),1,speeder#,Seq(147),1 : Animate p(v),1,speeder#,Seq(148),1
  EndIf
  If pAnimTim(cyc)=>23 And pAnimTim(cyc)<1000 Then SubEffects(cyc,v,23,35,50,0.05,0)
  ;leave
  If pAnimTim(cyc)=1000 Then Animate p(cyc),3,-1.5,Seq(145),1 : Animate p(v),3,-1.5,Seq(146),1
  If pAnimTim(cyc)=1005 Then Pop(cyc,5,0)
  If pAnimTim(cyc)=1010 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=>1018 Then pAnim(cyc)=605 : pAnimTim(cyc)=-1
 EndIf
 ;CHOKE HOLD
 If pAnim(cyc)=612
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pState(cyc)=-1 : pState(v)=-1 : pProjection(cyc)=1 : pProjection(v)=1
  ;apply
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.3,Seq(154),1 : Animate p(v),3,1.3,Seq(155),1
  If pAnimTim(cyc)=5 Then Pop(cyc,Rnd(2,11),0) : DropWeapon(cyc,3)
  If pAnimTim(cyc)=5 Or pAnimTim(cyc)=20 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=11 Then ProduceSound(sFall,8000,0.5)
  ;wrench
  If pAnimTim(cyc)=23
   Pop(cyc,Rnd(2,11),1) : PlaySound sPain(3) : ProduceSound(sCough,8000,1)
   pStretched(v)=1 : entScore=entScore+3
   If pSpecial(cyc)>0 Then speeder#=1.6 Else speeder#=Rnd(0.7,1.4)
   Animate p(cyc),1,speeder#,Seq(156),1 : Animate p(v),1,speeder#,Seq(157),1
  EndIf
  If pAnimTim(cyc)=>23 And pAnimTim(cyc)<1000 Then SubEffects(cyc,v,23,25,15,0.06,0)
  ;leave
  If pAnimTim(cyc)=1000 Then Animate p(cyc),3,1.5,Seq(158),1 : Animate p(v),3,1.5,Seq(159),1
  If pAnimTim(cyc)=1005 Then Pop(cyc,5,0)
  If pAnimTim(cyc)=1010 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=>1023 
   EndMove(cyc,v) : Revert(cyc) : pAnim(v)=40
   Animate p(cyc),3,1,Seq(1),0
  EndIf
 EndIf
 ;HEAD SMASH
 If pAnim(cyc)=613
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pState(cyc)=-1 : pState(v)=-1 : pProjection(cyc)=1 : pProjection(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.5,Seq(198),1 : Animate p(v),3,1.5,Seq(199),1
  If pAnimTim(cyc)=5 Then Pop(cyc,Rnd(2,11),0) : DropWeapon(cyc,3)
  If pAnimTim(cyc)=5 Or pAnimTim(cyc)=20 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=10 Then ProduceSound(sFall,8000,0.5)
  If pAnimTim(cyc)=45 Or pAnimTim(cyc)=65 Or pAnimTim(cyc)=85 
   ProduceSound(sHit(Rnd(1,2)),11000,1) : PlaySound sImpact3 : ProduceSound(sFall,8000,0.5)
   PlaySound sPain(Rnd(1,3)) : Pop(cyc,Rnd(2,9),0) : entScore=entScore+2
   pHealth(v)=pHealth(v)-1 : pHeat(cyc)=pHeat(cyc)+1 : pHeat(v)=pHeat(v)-1 
   Blade(v,5) : Scar(v,1) : WeaponImpact(cyc,v) : Smash(v,pX#(v),pZ#(v)) ;: DropWeapon(cyc,5)
  EndIf
  If pAnimTim(cyc)=70 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=>110
   EndMove(cyc,v) : Revert(cyc) : pAnim(v)=40 : pDT(v)=0
   Animate p(cyc),3,1,Seq(1),0
  EndIf
 EndIf
 ;DRAGON SLEEPER
 If pAnim(cyc)=614
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pState(cyc)=-1 : pState(v)=-1 : pProjection(cyc)=1 : pProjection(v)=1
  ;apply
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.3,Seq(200),1 : Animate p(v),3,1.3,Seq(201),1
  If pAnimTim(cyc)=5 Then Pop(cyc,Rnd(2,11),0) : DropWeapon(cyc,2)
  If pAnimTim(cyc)=5 Or pAnimTim(cyc)=20 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=15 Then ProduceSound(sImpact2,22050,0.4)
  ;wrench
  If pAnimTim(cyc)=23
   Pop(cyc,Rnd(2,11),0) : PlaySound sPain(3) : pStretched(v)=1 : entScore=entScore+3
   If pSpecial(cyc)>0 Then speeder#=1.3 Else speeder#=Rnd(0.6,1.1)
   Animate p(cyc),1,speeder#,Seq(202),1 : Animate p(v),1,speeder#,Seq(203),3
  EndIf
  If pAnimTim(cyc)=>23 And pAnimTim(cyc)<1000 Then SubEffects(cyc,v,23,25,10,0.06,0)
  ;leave
  If pAnimTim(cyc)=1000 Then Animate p(cyc),3,-1.5,Seq(200),1 : Animate p(v),3,-1.5,Seq(201),1
  If pAnimTim(cyc)=1005 Then Pop(cyc,5,0)
  If pAnimTim(cyc)=1010 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=>1018 Then pAnim(cyc)=605 : pAnimTim(cyc)=-1
 EndIf
 ;MOUNTED PUNCHES
 If pAnim(cyc)=615
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pState(cyc)=-1 : pState(v)=-1 : pProjection(cyc)=1 : pProjection(v)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.5,Seq(218),1 : Animate p(v),3,1.5,Seq(219),1
  If pAnimTim(cyc)=5 Then Pop(cyc,Rnd(2,11),0) : DropWeapon(cyc,5)
  If pAnimTim(cyc)=13 Or pAnimTim(cyc)=179 Then PlaySound sStep1
  If pAnimTim(cyc)=8 Or pAnimTim(cyc)=25 Or pAnimTim(cyc)=165 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=20 Then ProduceSound(sFall,8000,0.5)
  If pAnimTim(cyc)=34 Or pAnimTim(cyc)=57 Or pAnimTim(cyc)=80 Or pAnimTim(cyc)=103 Or pAnimTim(cyc)=140 Then ProduceSound(sSwing,22000,0.4)
  If pAnimTim(cyc)=38 Or pAnimTim(cyc)=61 Or pAnimTim(cyc)=84 Or pAnimTim(cyc)=107 Or pAnimTim(cyc)=144   
   ProduceSound(sHit(Rnd(1,2)),11000,1) : PlaySound sPain(Rnd(1,3)) : Pop(cyc,Rnd(2,6),0)
   pHealth(v)=pHealth(v)-Rnd(0,1) : pHeat(cyc)=pHeat(cyc)+1 : pHeat(v)=pHeat(v)-1
   Blade(v,10) : WeaponImpact(cyc,v) : entScore=entScore+2
  EndIf
  If pAnimTim(cyc)=>186
   EndMove(cyc,v) : Revert(cyc) : pAnim(v)=40 : pDT(v)=0
   Animate p(cyc),3,1,Seq(1),0
  EndIf
 EndIf
 ;CAMEL CLUTCH
 If pAnim(cyc)=616
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pState(cyc)=-1 : pState(v)=-1 : pProjection(cyc)=1 : pProjection(v)=1
  ;apply
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.5,Seq(240),1 : Animate p(v),3,1.5,Seq(241),1
  If pAnimTim(cyc)=5 Then Pop(cyc,Rnd(2,11),0) : DropWeapon(cyc,3)
  If pAnimTim(cyc)=10 Or pAnimTim(cyc)=25 Then ProduceSound(sShuffle,22050,1)
  If pAnimTim(cyc)=34 Or pAnimTim(cyc)=41 Then PlaySound sStep1
  ;wrench
  If pAnimTim(cyc)=46
   Pop(cyc,Rnd(2,11),0) : PlaySound sPain(1) : pStretched(v)=1 : entScore=entScore+3
   If pSpecial(cyc)>0 Then speeder#=1.2 Else speeder#=Rnd(0.5,1)
   Animate p(cyc),1,speeder#,Seq(242),1 : Animate p(v),1,speeder#,Seq(243),1
  EndIf
  If pAnimTim(cyc)=>46 And pAnimTim(cyc)<1000 Then SubEffects(cyc,v,46,30,20,0.05,1)
  ;leave
  If pAnimTim(cyc)=1000 Then Animate p(cyc),3,-2,Seq(240),1 : Animate p(v),3,-2,Seq(241),1
  If pAnimTim(cyc)=1005 Then Pop(cyc,5,0)
  If pAnimTim(cyc)=1014 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=>1031 Then pAnim(cyc)=605 : pAnimTim(cyc)=-1
 EndIf
 ;CROSSFACE
 If pAnim(cyc)=617
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pState(cyc)=-1 : pState(v)=-1 : pProjection(cyc)=1 : pProjection(v)=1
  ;apply
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.5,Seq(248),1 : Animate p(v),3,1.5,Seq(249),1
  If pAnimTim(cyc)=5 Then Pop(cyc,Rnd(2,11),0) : DropWeapon(cyc,3)
  If pAnimTim(cyc)=12 Or pAnimTim(cyc)=45 Then ProduceSound(sShuffle,22050,1)
  If pAnimTim(cyc)=30 Or pAnimTim(cyc)=38 Then PlaySound sStep1
  If pAnimTim(cyc)=43 Then ProduceSound(sFall,8000,0.8)
  ;wrench
  If pAnimTim(cyc)=50
   Pop(cyc,Rnd(2,11),1) : PlaySound sPain(1) : pStretched(v)=1 : entScore=entScore+3
   If pSpecial(cyc)>0 Then speeder#=1.2 Else speeder#=Rnd(0.5,1)
   Animate p(cyc),1,speeder#,Seq(250),1 : Animate p(v),1,speeder#,Seq(251),1
  EndIf
  If pAnimTim(cyc)=>50 And pAnimTim(cyc)<1000 Then SubEffects(cyc,v,50,25,10,0.06,1)
  ;leave
  If pAnimTim(cyc)=1000 Then Animate p(cyc),3,-2,Seq(248),1 : Animate p(v),3,-2,Seq(249),1
  If pAnimTim(cyc)=1005 Then Pop(cyc,5,0)
  If pAnimTim(cyc)=1010 Or pAnimTim(cyc)=1020 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=>1032 Then pAnim(cyc)=605 : pAnimTim(cyc)=-1
 EndIf
 ;ARM BAR
 If pAnim(cyc)=618
  pReady(cyc)=0 : pExcusedPlays(cyc)=1 : v=pGrappling(cyc)
  pState(cyc)=-1 : pState(v)=-1 : pProjection(cyc)=1 : pProjection(v)=1
  ;apply
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.7,Seq(257),1 : Animate p(v),3,1.7,Seq(258),1
  If pAnimTim(cyc)=5 Then Pop(cyc,Rnd(2,11),0) : DropWeapon(cyc,2)
  If pAnimTim(cyc)=9 Or pAnimTim(cyc)=34 Then ProduceSound(sShuffle,22050,1)
  If pAnimTim(cyc)=25 Or pAnimTim(cyc)=42 Then PlaySound sStep1
  If pAnimTim(cyc)=54 Then ProduceSound(sFall,8000,0.8)
  randy=Rnd(0,pSkl(cyc)/10) ;fuck up
  If randy=<0 And pAnimTim(cyc)=40 Then FuckUp(cyc,v)
  ;wrench
  If pAnimTim(cyc)=58
   Pop(cyc,Rnd(2,11),0) : PlaySound sPain(3) : pStretched(v)=1 : entScore=entScore+3
   If pSpecial(cyc)>0 Then speeder#=1.3 Else speeder#=Rnd(0.6,1.1)
   Animate p(cyc),1,speeder#,Seq(259),1 : Animate p(v),1,speeder#,Seq(260),3
  EndIf
  If pAnimTim(cyc)=>66 And pAnimTim(cyc)<1000 Then SubEffects(cyc,v,58,30,20,0.05,0)
  ;leave
  If pAnimTim(cyc)=1000 Then Animate p(cyc),3,-2,Seq(257),1 : Animate p(v),3,-2,Seq(258),1
  If pAnimTim(cyc)=1005 Then Pop(cyc,5,0)
  If pAnimTim(cyc)=1015 Then ProduceSound(sShuffle,22050,0)
  If pAnimTim(cyc)=>1040 Then pAnim(cyc)=605 : pAnimTim(cyc)=-1
 EndIf
End Function

;CRUISE TO POSITION
Function CruiseToPosition(cyc,tX#,tZ#,speed#)
 If pX#(cyc)<tX# Then pX#(cyc)=pX#(cyc)+speed#
 If pX#(cyc)>tX# Then pX#(cyc)=pX#(cyc)-speed#
 If pZ#(cyc)<tZ# Then pZ#(cyc)=pZ#(cyc)+speed#
 If pZ#(cyc)>tZ# Then pZ#(cyc)=pZ#(cyc)-speed#
End Function

;CRUISE TO ANGLE
Function CruiseToAngle(cyc,tA#,speed#)
 tA#=CleanAngle#(tA#)
 If pYA#(cyc)<>tA# Then pYA#(cyc)=pYA#(cyc)+BestRoute#(pYA#(cyc),tA#,speed#)
 pYA#(cyc)=CleanAngle#(pYA#(cyc))
 If pYA#(cyc)>tA#-(speed#*2) And pYA#(cyc)<tA#+(speed#*2) Then pYA#(cyc)=tA#
End Function

;CALCULATE CLOSEST LIMB
Function ClosestLimb(cyc,v) ;501=legs, 601=head
 value=0
 ;find distance to legs
 PlaceDummy(v,pYA#(v))
 MoveEntity dummy,0,0,20
 legX#=EntityX(dummy) : legZ#=EntityZ(dummy)
 distX#=legX#-pX#(cyc)
 If distX#<0 Then distX#=distX#-(distX#*3)
 distZ#=legZ#-pZ#(cyc)
 If distZ#<0 Then distZ#=distZ#-(distZ#*3)
 legDist#=distX#+distZ#
 ;find distance to head
 PlaceDummy(v,pYA#(v))
 MoveEntity dummy,0,0,-20
 headX#=EntityX(dummy) : headZ#=EntityZ(dummy)
 distX#=headX#-pX#(cyc)
 If distX#<0 Then distX#=distX#-(distX#*3)
 distZ#=headZ#-pZ#(cyc)
 If distZ#<0 Then distZ#=distZ#-(distZ#*3)
 headDist#=distX#+distZ#
 ;conclude
 If headDist#<legDist# Then value=601 Else value=501
 Return value
End Function

;IMPACT CHECKS
Function ImpactChecks(cyc)
 ;whip correction
 If pAnim(cyc)=3 Then pYA#(cyc)=pYA#(cyc)+180 
 ;ground grapping issues
 If pAnim(cyc)=>500
  v=pGrappling(cyc)
  pGrappler(v)=0 : pGrappling(cyc)=0
  pAnim(v)=40 : pAnimTim(v)=0
  If pAnim(cyc)=510 Or pAnim(cyc)=610 Then pAnim(v)=Rnd(30,31)
  If pProjection(cyc)>0 Then EndMove(cyc,v) : Animate p(cyc),3,1,Seq(1),0
 EndIf
 ;ref pissed off!
 If pJob(cyc)=1 Then pRefPissed(cyc)=25
End Function

;GROUND IMPACT CHECKS
Function GroundImpactChecks(cyc)
 ;pin kick off
 If pPinning(cyc)>0 
  v=pPinning(cyc)
  If pCount(v)=1 Then Pop(v,Rnd(4,6),0) : entScore=entScore+5
  If pCount(v)=2 Then Pop(v,2,1) : entScore=entScore+(pPop(v)/4)
  pPinner(pPinning(cyc))=0 : pPinning(cyc)=0
 EndIf
 If pAnim(cyc)=90
  pAnim(cyc)=Rnd(30,31) : pAnimTim(cyc)=-1
 EndIf
End Function

;SUBMISSION HOLD WRENCHING
Function SubEffects(cyc,v,start,wrench,power,crawl#,dir)
 pSpeaking(cyc)=1 : pSpeaking(v)=1 
 ;movement
 If pAnimTim(cyc)>start+5
  If cLeft(v)=1 Then pX#(v)=pX#(v)-crawl# : pTA#(v)=270
  If cRight(v)=1 Then pX#(v)=pX#(v)+crawl# : pTA#(v)=90 
  If cUp(v)=1 Then pZ#(v)=pZ#(v)+crawl# : pTA#(v)=180
  If cDown(v)=1 Then pZ#(v)=pZ#(v)-crawl# : pTA#(v)=0
  If cLeft(v)=1 And cUp(v)=1 Then pTA#(v)=225
  If cRight(v)=1 And cUp(v)=1 Then pTA#(v)=135 
  If cLeft(v)=1 And cDown(v)=1 Then pTA#(v)=315
  If cRight(v)=1 And cDown(v)=1 Then pTA#(v)=45
  If dir=0 Then pTA#(v)=CleanAngle#(pTA#(v)-180) ;travel correction (0=on back, 1=on front)
  If DirPressed(v)=1 Then pStepTim(v)=pStepTim(v)+1 : CruiseToAngle(v,pTA#(v),crawl#*2)
  EnforceBlocks(v)
  pX#(cyc)=pX#(v) : pY#(cyc)=pY#(v) : pZ#(cyc)=pZ#(v) : pYA#(cyc)=pYA#(v)
  EnforceBlocks(cyc)
 EndIf
 ;pain
 sting=0
 If pSpecial(cyc)>0 Then wrench=wrench-(wrench/3)
 randy=Rnd(0,wrench)
 If randy=0 ;small wrench
  PlaySound sPain(Rnd(1,2)) : pExpression(cyc)=Rnd(0,1) : pExpression(v)=Rnd(0,1)
  pHealth(v)=pHealth(v)-Rnd(0,1) : pHeat(cyc)=pHeat(cyc)+1 : pHeat(v)=pHeat(v)-1 
  If pHolding(cyc)>0 Then ProduceSound(weapSound(weapType(pHolding(cyc))),22000,0.5) : entScore=entScore+1
  entScore=entScore+Rnd(0,2)
 EndIf
 If randy=1 Then ProduceSound(sShuffle,22050,0)
 randy=Rnd(0,150)
 If randy=0 Then ProduceSound(sCough,8000,0.4)
 randy=Rnd(0,wrench*3)
 If randy=0 ;big wrench
  PlaySound sPain(3) : pAtt(v)=1 : sting=1 : pHealth(v)=pHealth(v)-1 
  If pHolding(cyc)>0 
   ProduceSound(weapSound(weapType(pHolding(cyc))),22000,0.65) : entScore=entScore+1
   pHealth(v)=pHealth(v)-1 : DropWeapon(cyc,2) : entHardcore=entHardcore+1
  EndIf
  If pSpecial(cyc)>0 
   pSpecial(cyc)=pSpecial(cyc)-75
   If pSpecial(cyc)=<2 Then pHeat(cyc)=30
  EndIf
  pExpression(cyc)=0 : pExpression(v)=1 : entScore=entScore+3
 EndIf
 ;release
 If pSpecial(cyc)>0 Then randy=Rnd(0,600) Else randy=Rnd(0,600-pHealth(v))
 If pAnimTim(cyc)<start+200 Then randy=999
 If pControl(cyc)=0 And pAnimTim(cyc)<start+200 Then cGrab(cyc)=0
 If no_refs=0 And pAnimTim(cyc)>start+50 
  If InRopes(cyc)=1 Or InRopes(v)=1 Then randy=0 : PlaySound sRopeBreak : Pop(v,Rnd(4,6),0) : entScore=entScore+5
 EndIf
 If randy=0 Or cGrab(cyc)=1 Then pStretched(v)=0 : pAnimTim(cyc)=1000 : pSpeaking(cyc)=0 : pSpeaking(v)=0
 ;kick out
 If pSpecial(cyc)>0 Then randy=Rnd(0,300) Else randy=Rnd(0,300-pHealth(v))
 If randy>0 And pAnimTim(cyc)>start+200 Then randy=Rnd(0,100)
 If pSpecial(v)>0 Then randy=Rnd(0,10)
 If randy=0 And pAnimTim(cyc)>start+10
  PlaySound sHit(3) : EndMove(cyc,v) : Animate p(cyc),3,1,Seq(1),0
  pAnim(cyc)=Rnd(30,31) : pAnimTim(cyc)=-1 : pYA#(cyc)=Rnd(0,360)
  pAnim(v)=40+dir : pAnimTim(v)=0 : pDT(v)=Rnd(-10,50) : pHP(v)=1
  pHeat(v)=pHeat(v)+5 : entScore=entScore+5
 EndIf
 ;tapping
 If pInjured(v)>0 Then randy=Rnd(0,1) Else randy=Rnd(0,(pHealth(v)+1)*power)
 If pInjured(v)=2 Then randy=0
 If sting=1 And randy=0 And pAnimTim(cyc)>start+10
  If pEliminated(v)=0 And pStretched(v)<>2 And matchSubs=1 Then Pop(cyc,Rnd(2,7),1) : entScore=entScore+5
  pStretched(v)=2 : ProduceSound(sPain(5),44000,1) : pDT(v)=pDT(v)+100
 EndIf
 If pEliminated(v)=1 And pStretched(v)=2 Then pDT(v)=pDT(v)+1000
 ;chaos
 If pAnimTim(cyc)>start+20 And matchSubs=1 And LegalMan(cyc) And LegalMan(v)
  CauseChaos(150)
 EndIf
End Function

;PLAYER REACHED THE ROPES?
Function InRopes(cyc)
 value=0
 If matchRules=>1 And cyc>0 And pJob(cyc)=0 And pEliminated(cyc)=0
  If pStretched(cyc)>0 Then range=-29 Else range=-28
  If InConfines(CurrX#(cyc),CurrZ#(cyc),0)=1 And InConfines(CurrX#(cyc),CurrZ#(cyc),range)=0 Then value=1
  ;If InConfines(pProjX#(cyc),pProjZ#(cyc),0)=1 And InConfines(pProjX#(cyc),pProjZ#(cyc),range)=0 Then value=1
 EndIf
 Return value
End Function