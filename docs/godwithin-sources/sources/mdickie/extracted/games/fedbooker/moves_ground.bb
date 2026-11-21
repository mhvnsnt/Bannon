Global wrencher

;/////////// SUBMISSION GRAPPLING //////////////////////////
Function Moves_Ground(cyc)
	 ;ground grapple lunge
	 If pAnim(cyc)=73
	  If pCarrying(cyc)>0 Or pHolding(cyc)>0 Then Drop(cyc)
	  pFrame(cyc)=pStandFrame(cyc)
	  If pAnimTim(cyc)>10 Then  pFrame(cyc)=401
	  If pAnimTim(cyc)=26 
	   For v=1 To no_plays
	    nearhead=0
	    If pDir(v)=0
	     If wX#(cyc)<wX#(v) Then nearhead=1 Else nearhead=0
	    Else
	     If wX#(cyc)>wX#(v) Then nearhead=1 Else nearhead=0
		EndIf
	    If wX#(cyc)>wX#(v)-50 And wX#(cyc)<wX#(v)+50 And pY#(cyc)>pY#(v)-10 And pY#(cyc)<pY#(v)+10 And cyc<>v And pGrappling(cyc)=0 And pDown(v)=1 And pGrappling(v)=0 And pGrappler(v)=0 And AttackViable(pAnim(v))=2
	     pGrappling(cyc)=v : pGrappler(v)=cyc : pFoc(v)=cyc
	     PlaySound sShuffle
	     pAnimTim(cyc)=0 : pReady(cyc)=0
	     pAnimTim(v)=0 : pReady(v)=0 
	     If nearhead=1 
	      pAnim(cyc)=74 : pAnim(v)=75
	      pDir(cyc)=pDir(v) : pDeadFrame(v)=375
	      If pDir(v)=0 Then wX#(cyc)=wX#(v)-30 Else wX#(cyc)=wX#(v)+30
	      pY#(cyc)=pY#(v)
	     Else
	      pAnim(cyc)=76 : pAnim(v)=77 
	      If pDir(v)=0 Then wX#(cyc)=wX#(v)+40 : pDir(cyc)=1 Else wX#(cyc)=wX#(v)-40 : pDir(cyc)=0 
	   	  pY#(cyc)=pY#(pGrappling(cyc)) : pDeadFrame(v)=370
	     EndIf
	    EndIf
	   Next
	  EndIf
	  If pAnimTim(cyc)>40 Then pFrame(cyc)=20
	  If pAnimTim(cyc)>55 Then pFrame(cyc)=pStandFrame(cyc)
	  If pAnimTim(cyc)=>65 Then pAnim(cyc)=0 : pReady(cyc)=1
	 EndIf
	 ;head grappler
	 If pAnim(cyc)=74
	  pLoopTim(cyc)=pLoopTim(cyc)+1
	  pFrame(cyc)=950
	  If cLeft(cyc)=1 Or cRight(cyc)=1 Or cUp(cyc)=1 Or cDown(cyc)=1 
	   If pLoopTim(cyc)>48 Then pLoopTim(cyc)=0
	   If pLoopTim(cyc)>12 Then pFrame(cyc)=951
	   If pLoopTim(cyc)>24 Then pFrame(cyc)=950
	   If pLoopTim(cyc)>36 Then pFrame(cyc)=952
	  Else
	   If pLoopTim(cyc)>pBreathe(cyc) Then pLoopTim(cyc)=0
	   If pLoopTim(cyc)>pBreathe(cyc)/2 Then pFrame(cyc)=953
	  EndIf
	  If cLeft(cyc)=1 
	   If pDir(cyc)=0 Then wX#(cyc)=wX#(cyc)-0.4 Else wX#(cyc)=wX#(cyc)-0.2
	  EndIf
	  If cRight(cyc)=1 
	   If pDir(cyc)=1 Then wX#(cyc)=wX#(cyc)+0.4 Else wX#(cyc)=wX#(cyc)+0.2
	  EndIf
	  If cUp(cyc)=1 Then pY#(cyc)=pY#(cyc)-0.2 
	  If cDown(cyc)=1 Then pY#(cyc)=pY#(cyc)+0.2 
	  ;break out!
	  chance=500-(attSkl(pGrappling(cyc))*2)
	  If pControl(pGrappling(cyc))>0 And optDifficulty<4 Then chance=chance/2
	  If pControl(pGrappling(cyc))=0 And optDifficulty=4 Then chance=chance/3
	  If pControl(pGrappling(cyc))=0 And optDifficulty=5 Then chance=chance/5
	  If pSpecial(pGrappling(cyc))=1 Then chance=10
	  randy=Rnd(0,chance)
	  If randy=0 And pSpecial(cyc)=0
	   If pControl(pGrappling(cyc))=0
	    randy=Rnd(0,2)
	    If randy=1 Then cPunch(pGrappling(cyc))=1
	    If randy=2 Then cKick(pGrappling(cyc))=1
	   EndIf 
	   If cPunch(pGrappling(cyc))=1 Or cKick(pGrappling(cyc))=1
	    pAnimTim(cyc)=0 : pAnim(cyc)=24 : pReady(cyc)=0 : PlaySound sFall : pHP(cyc)=0 : entScore=entScore+5
	    pAnimTim(pGrappling(cyc))=0 : pAnim(pGrappling(cyc))=27 : pReady(pGrappling(cyc))=0
	    Pop(pGrappling(cyc),Rnd(2,7),Rnd(0.1,Float(attPop(pGrappling(cyc)))/100)) : pHeat(pGrappling(cyc))=pHeat(pGrappling(cyc))+1
	   EndIf	
	  EndIf
	  ;lose grapple	 
	  If pY#(cyc)<pY#(pGrappling(cyc))-5 Or pY#(cyc)>pY#(pGrappling(cyc))+5 Or wX#(cyc)>wX#(pGrappling(cyc))+50 Or wX#(cyc)<wX#(pGrappling(cyc))-50
	    pAnimTim(cyc)=0 : pAnim(cyc)=81 : pReady(cyc)=0 : pAnim(pGrappling(cyc))=99 : pReady(pGrappling(cyc))=0
	  EndIf 
	  ;get move
	  move=0
	  If pAnimTim(cyc)>20 And pControl(cyc)>0
	   If cGrab(cyc)=1 
	    move=400
	    If cLeft(cyc)=1 Or cRight(cyc)=1 Or cUp(cyc)=1 Or cDown(cyc)=1 Then move=81
	   EndIf
	   If cPunch(cyc)=1 Then move=subAHead(cyc)
	   If cKick(cyc)=1 Then move=subBHead(cyc)
	   If cPin(cyc)=1 Then move=subCHead(cyc)
	   ;testing
	   ;If KeyDown(16) Then move=410
	  EndIf
	  If pAnimTim(cyc)>20 And pControl(cyc)=0
	   randy=Rnd(0,cpuIntensity/4)
	   If randy=0 Then rando=Rnd(1,8)
	   If rando=>1 And rando=<5 Then move=400
	   If rando=6 Then move=subAHead(cyc)
	   If rando=7 Then move=subBHead(cyc)
	   If rando=8 Then move=subCHead(cyc)
	   If teams>0 And pTeam(cyc)=pTeam(pGrappling(cyc)) Then move=400
	   If pJob(cyc)=1 Then move=400
	  EndIf
	  ;execute move
	  If move<>0
	   pAnimTim(cyc)=0 : pAnim(cyc)=move : pInitX#(cyc)=wX#(cyc)
	   pInitY#(cyc)=pY#(cyc) : pInitZ(cyc)=pZ(cyc) : pInitDir(cyc)=pDir(cyc)
	   v=pGrappling(cyc) : pAnimTim(v)=0 : pAnim(v)=99 : pInitX#(v)=wX#(v)
	   pInitY#(v)=pY#(cyc) : pInitZ(v)=pZ(cyc) : pInitDir(v)=pDir(v)
	   pWrenchTim(cyc)=((200+50)-pHealth(v))*4 
	  EndIf
	 EndIf
	 ;head grappled
	 If pAnim(cyc)=75
	  pTapping(cyc)=0
	  If pGrappler(cyc)>0
	   If pDir(cyc)=0 Then wX#(cyc)=wX#(pGrappler(cyc))+30 Else wX#(cyc)=wX#(pGrappler(cyc))-30
	   pY#(cyc)=pY#(pGrappler(cyc))
	  EndIf
 	  pLoopTim(cyc)=pLoopTim(cyc)+1
	  pFrame(cyc)=954
	  If pLoopTim(cyc)>pBreathe(cyc) Then pLoopTim(cyc)=0
	  If pLoopTim(cyc)>pBreathe(cyc)/2 Then pFrame(cyc)=955
	  If pGrappler(cyc)=0 Then pAnim(cyc)=25 : pReady(cyc)=0
	 EndIf
	 ;leg grappler
	 If pAnim(cyc)=76
	  pLoopTim(cyc)=pLoopTim(cyc)+1
	  pFrame(cyc)=950
	  If cLeft(cyc)=1 Or cRight(cyc)=1 Or cUp(cyc)=1 Or cDown(cyc)=1 
	   If pLoopTim(cyc)>48 Then pLoopTim(cyc)=0
	   If pLoopTim(cyc)>12 Then pFrame(cyc)=951
	   If pLoopTim(cyc)>24 Then pFrame(cyc)=950
	   If pLoopTim(cyc)>36 Then pFrame(cyc)=952
	  Else
	   If pLoopTim(cyc)>pBreathe(cyc) Then pLoopTim(cyc)=0
	   If pLoopTim(cyc)>pBreathe(cyc)/2 Then pFrame(cyc)=953
	  EndIf
	  If cLeft(cyc)=1 
	   If pDir(cyc)=0 Then wX#(cyc)=wX#(cyc)-0.4 Else wX#(cyc)=wX#(cyc)-0.2
	  EndIf
	  If cRight(cyc)=1 
	   If pDir(cyc)=1 Then wX#(cyc)=wX#(cyc)+0.4 Else wX#(cyc)=wX#(cyc)+0.2
	  EndIf
	  If cUp(cyc)=1 Then pY#(cyc)=pY#(cyc)-0.2 
	  If cDown(cyc)=1 Then pY#(cyc)=pY#(cyc)+0.2 
	  ;break out!
	  chance=500-(attSkl(pGrappling(cyc))*2)
	  If pControl(pGrappling(cyc))>0 And optDifficulty<4 Then chance=chance/2
	  If pControl(pGrappling(cyc))=0 And optDifficulty=4 Then chance=chance/3
	  If pControl(pGrappling(cyc))=0 And optDifficulty=5 Then chance=chance/5
	  If pSpecial(pGrappling(cyc))=1 Then chance=10
	  randy=Rnd(0,chance)
	  If randy=0 And pSpecial(cyc)=0
	   If pControl(pGrappling(cyc))=0
	    randy=Rnd(0,2)
	    If randy=1 Then cPunch(pGrappling(cyc))=1
	    If randy=2 Then cKick(pGrappling(cyc))=1
	   EndIf 
	   If cPunch(pGrappling(cyc))=1 Or cKick(pGrappling(cyc))=1
	    pAnimTim(cyc)=0 : pAnim(cyc)=24 : pReady(cyc)=0 : PlaySound sFall pHP(cyc)=0 : entScore=entScore+5
	    pAnimTim(pGrappling(cyc))=0 : pAnim(pGrappling(cyc))=26  : pReady(pGrappling(cyc))=0
	    Pop(pGrappling(cyc),Rnd(2,7),Rnd(0.1,Float(attPop(pGrappling(cyc)))/100)) : pHeat(pGrappling(cyc))=pHeat(pGrappling(cyc))+1
	   EndIf	
	  EndIf
	  ;lose grapple
	  If pY#(cyc)<pY#(pGrappling(cyc))-5 Or pY#(cyc)>pY#(pGrappling(cyc))+5 Or wX#(cyc)>wX#(pGrappling(cyc))+50 Or wX#(cyc)<wX#(pGrappling(cyc))-50
	    pAnimTim(cyc)=0 : pAnim(cyc)=81 : pReady(cyc)=0 : pAnim(pGrappling(cyc))=99 : pReady(pGrappling(cyc))=0
	  EndIf 
	  ;get move
	  move=0
	  If pAnimTim(cyc)>20 And pControl(cyc)>0
	   If cGrab(cyc)=1 
	    move=400
	    If cLeft(cyc)=1 Or cRight(cyc)=1 Or cUp(cyc)=1 Or cDown(cyc)=1 Then move=81
	   EndIf
	   If cPunch(cyc)=1 Then move=subALegs(cyc)
	   If cKick(cyc)=1 Then move=subBLegs(cyc)
	   If cPin(cyc)=1 Then move=subCLegs(cyc)
	   ;testing
	   ;If KeyDown(16) Then move=434
	  EndIf
	  If pAnimTim(cyc)>20 And pControl(cyc)=0
	   randy=Rnd(0,cpuIntensity/4)
	   If randy=0 Then rando=Rnd(1,8)
	   If rando=>1 And rando=<5 Then move=400
	   If rando=6 Then move=subALegs(cyc)
	   If rando=7 Then move=subBLegs(cyc)
	   If rando=8 Then move=subCLegs(cyc)
	   If teams>0 And pTeam(cyc)=pTeam(pGrappling(cyc)) Then move=400
	   If pJob(cyc)=1 Then move=400
	  EndIf
	  ;execute move
	  If move<>0
	   v=pGrappling(cyc) : pAnimTim(cyc)=0 : pAnim(cyc)=move : pInitX#(cyc)=wX#(cyc)
	   pInitY#(cyc)=pY#(cyc) : pInitZ(cyc)=pZ(cyc) : pInitDir(cyc)=pDir(v)
	   pAnimTim(v)=0 : pAnim(v)=99 : pInitX#(v)=wX#(v)
	   pInitY#(v)=pY#(cyc) : pInitZ(v)=pZ(cyc) : pInitDir(v)=pDir(v)
	   pWrenchTim(cyc)=((200+50)-pHealth(v))*4 
	  EndIf
	 EndIf
	 ;legs grappled
	 If pAnim(cyc)=77
	  pTapping(cyc)=0
	  If pGrappler(cyc)>0
	   If pDir(cyc)=0 Then wX#(cyc)=wX#(pGrappler(cyc))-40 Else wX#(cyc)=wX#(pGrappler(cyc))+40
	   pY#(cyc)=pY#(pGrappler(cyc))
	  EndIf
	  pLoopTim(cyc)=pLoopTim(cyc)+1
	  pFrame(cyc)=956
	  If pLoopTim(cyc)>pBreathe(cyc) Then pLoopTim(cyc)=0
	  If pLoopTim(cyc)>pBreathe(cyc)/2 Then pFrame(cyc)=957
	  If pGrappler(cyc)=0 Then pAnim(cyc)=25 : pReady(cyc)=0
	 EndIf
	 ;ground grapple breaker
	 If pAnim(cyc)=81
	  v=pGrappling(cyc)
	  pFrame(cyc)=20 : pFrame(v)=372
	  If pAnimTim(cyc)=2 Then PlaySound sShuffle
	  If pAnimTim(cyc)=>20
	   pAnim(cyc)=0 : pReady(cyc)=1
	   pAnim(pGrappling(cyc))=25 : pReady(pGrappling(cyc))=0
	   pGrappler(pGrappling(cyc))=0 : pGrappling(cyc)=0
	  EndIf
	 EndIf
	 ;sssssssssss GROUND GRAPPLING ACTIONS sssssssssssssss
	 ;pick guy up
	 If pAnim(cyc)=400
	  v=pGrappling(cyc)
	  If pDir(cyc)=0 Then wX#(v)=wX#(cyc)+30 Else wX#(v)=wX#(cyc)-30
	  pFrame(cyc)=401 : pFrame(v)=954
	  If pAnimTim(cyc)>20 Then pFrame(cyc)=20 : pFrame(v)=360
	  If pAnimTim(cyc)>35 Then pFrame(cyc)=703 : pFrame(v)=20
	  If pAnimTim(cyc)=>45
	     pGrappling(cyc)=v : pGrappler(v)=cyc
	     PlaySound sShuffle
	     pAnimTim(cyc)=0 : pAnim(cyc)=71 : pReady(cyc)=0
	     pAnimTim(v)=0 : pAnim(v)=72 : pReady(v)=0 
	     If pDir(cyc)=0 Then pDir(v)=1
	     If pDir(cyc)=1 Then pDir(v)=0
	     pY#(v)=pY#(cyc) : pDown(v)=0 : pHP(v)=3
	     pDazed(v)=1 : pDazeTim(v)=pDT(v)
	  EndIf
	 EndIf
	 ;/////////////////////////// MOVE EXECUTION /////////////////////////////////////////
.Head
	 ;------------ CAMEL CLUTCH 01 ---------------------------
	 If pAnim(cyc)=401
	  v=pGrappling(cyc) : SubmissionStuff(cyc,v)
	  If pAnimTim(cyc)>15 ;frame 1
	   pFrame(cyc)=761 : pY#(cyc)=pInitY#(cyc)+22 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=862 : pY#(v)=pInitY#(cyc)+12 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)+2 : pDir(cyc)=1
	    wX#(v)=pInitX#(v)-2 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(v)-2 : pDir(cyc)=0
	    wX#(v)=pInitX#(v)+2 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=wrencher ;wrench!
	    randy=Rnd(1,3) : PlaySound sPain(randy) : pHealth(v)=pHealth(v)-Rnd(0,1)
	    pHeat(cyc)=pHeat(cyc)+2 : pHeat(v)=pHeat(v)-1 : entScore=entScore+4
	  EndIf
	  If pAnimTim(cyc)>wrencher ;frame 2
	   pFrame(cyc)=759 : pY#(cyc)=pInitY#(cyc)+22 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=887 : pY#(v)=pInitY#(cyc)+8 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)+2 : pDir(cyc)=1
	    wX#(v)=pInitX#(v)+2 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(v)-2 : pDir(cyc)=0
	    wX#(v)=pInitX#(v)-2 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>wrencher*2
	   pAnimTim(cyc)=16 : subrandy=Rnd(0,(pHealth(v)+5)*3)
	   If pInjured(v)>0 Then subrandy=Rnd(0,2)
	   If subrandy=0 And pTapping(v)=0 Then pTapping(v)=1 : PlaySound sPain(4)
	  EndIf
	 EndIf
	 ;------------ EVIL HEAD SMASH ---------------------------
	 If pAnim(cyc)=402
	  v=pGrappling(cyc) : SubmissionStuff(cyc,v)
	  If pAnimTim(cyc)>15 ;frame 1
	   pFrame(cyc)=781 : pY#(cyc)=pInitY#(cyc)+21 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=766 : pY#(v)=pInitY#(cyc)+8 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)-16 : pDir(cyc)=1
	    wX#(v)=pInitX#(v)-15 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(v)+16 : pDir(cyc)=0
	    wX#(v)=pInitX#(v)+15 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=wrencher ;wrench!
	    randy=Rnd(1,3) : PlaySound sPain(randy) : pHealth(v)=pHealth(v)-1
	    pHeat(cyc)=pHeat(cyc)+2 : pHeat(v)=pHeat(v)-1 : entScore=entScore+4 : PlaySound sHit(1) : MoveSmash(v,pInitY#(cyc))
	  EndIf
	  If pAnimTim(cyc)>wrencher ;frame 2
	   pFrame(cyc)=778 : pY#(cyc)=pInitY#(cyc)+21 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=829 : pY#(v)=pInitY#(cyc)+14 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)-16 : pDir(cyc)=1
	    wX#(v)=pInitX#(v)-3 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(v)+16 : pDir(cyc)=0
	    wX#(v)=pInitX#(v)+3 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>wrencher*2
	   pAnimTim(cyc)=16 : subrandy=Rnd(0,(pHealth(v)+5)*2)
	   If pInjured(v)>0 Then subrandy=Rnd(0,2)
	   If subrandy=0 And pTapping(v)=0 Then pTapping(v)=1 : PlaySound sPain(4)
	  EndIf
	  pWrenchTim(cyc)=pWrenchTim(cyc)-1 ;reduces wrench duration!
	 EndIf
	 ;------------ HEADLOCK 01 ---------------------------
	 If pAnim(cyc)=403
	  v=pGrappling(cyc) : SubmissionStuff(cyc,v)
	  If pAnimTim(cyc)>15 ;frame 1
	   pFrame(cyc)=793 : pY#(cyc)=pInitY#(cyc)+20 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=817 : pY#(v)=pInitY#(cyc)+47 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)-26 : pDir(cyc)=0
	    wX#(v)=pInitX#(v)-1 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(v)+26 : pDir(cyc)=1
	    wX#(v)=pInitX#(v)+1 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=wrencher ;wrench!
	    randy=Rnd(1,3) : PlaySound sPain(randy) : pHealth(v)=pHealth(v)-Rnd(0,1)
	    pHeat(cyc)=pHeat(cyc)+2 : pHeat(v)=pHeat(v)-1 : entScore=entScore+3
	  EndIf
	  If pAnimTim(cyc)>wrencher ;frame 2
	   pFrame(cyc)=792 : pY#(cyc)=pInitY#(cyc)+20 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=805 : pY#(v)=pInitY#(cyc)+48 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)-26 : pDir(cyc)=0
	    wX#(v)=pInitX#(v)-2 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(v)+26 : pDir(cyc)=1
	    wX#(v)=pInitX#(v)+2 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>wrencher*2
	   pAnimTim(cyc)=16 : subrandy=Rnd(0,(pHealth(v)+5)*10)
	   If pInjured(v)>0 Then subrandy=Rnd(0,2)
	   If subrandy=0 And pTapping(v)=0 Then pTapping(v)=1 : PlaySound sPain(4)
	  EndIf
	 EndIf
	 ;------------ VICIOUS HEADLOCK ---------------------------
	 If pAnim(cyc)=404
	  v=pGrappling(cyc) : SubmissionStuff(cyc,v)
	  If pAnimTim(cyc)>15 ;frame 1
	   pFrame(cyc)=793 : pY#(cyc)=pInitY#(cyc)+20 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=817 : pY#(v)=pInitY#(cyc)+48 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)-26 : pDir(cyc)=0
	    wX#(v)=pInitX#(v)-1 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(v)+26 : pDir(cyc)=1
	    wX#(v)=pInitX#(v)+1 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=wrencher ;wrench!
	    randy=Rnd(1,3) : PlaySound sPain(randy) : pHealth(v)=pHealth(v)-Rnd(0,1)
	    pHeat(cyc)=pHeat(cyc)+2 : pHeat(v)=pHeat(v)-1 : entScore=entScore+4
	  EndIf
	  If pAnimTim(cyc)>wrencher ;frame 2
	   pFrame(cyc)=788 : pY#(cyc)=pInitY#(cyc)+20 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=840 : pY#(v)=pInitY#(cyc)-8 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)-26 : pDir(cyc)=0
	    wX#(v)=pInitX#(v)-1 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(v)+26 : pDir(cyc)=1
	    wX#(v)=pInitX#(v)+1 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>wrencher*2
	   pAnimTim(cyc)=16 : subrandy=Rnd(0,(pHealth(v)+5)*3)
	   If pInjured(v)>0 Then subrandy=Rnd(0,2)
	   If subrandy=0 And pTapping(v)=0 Then pTapping(v)=1 : PlaySound sPain(4)
	  EndIf
	 EndIf
	 ;------------ SITTING ARM WRENCH ---------------------------
	 If pAnim(cyc)=405
	  v=pGrappling(cyc) : SubmissionStuff(cyc,v)
	  If pAnimTim(cyc)>15 ;frame 1
	   pFrame(cyc)=795 : pY#(cyc)=pInitY#(cyc)+20 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=817 : pY#(v)=pInitY#(cyc)+48 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)-26 : pDir(cyc)=0
	    wX#(v)=pInitX#(v)-1 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(v)+26 : pDir(cyc)=1
	    wX#(v)=pInitX#(v)+1 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=wrencher ;wrench!
	    randy=Rnd(1,3) : PlaySound sPain(randy) : pHealth(v)=pHealth(v)-Rnd(0,1)
	    pHeat(cyc)=pHeat(cyc)+2 : pHeat(v)=pHeat(v)-1 : entScore=entScore+3
	  EndIf
	  If pAnimTim(cyc)>wrencher ;frame 2
	   pFrame(cyc)=788 : pY#(cyc)=pInitY#(cyc)+20 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=816 : pY#(v)=pInitY#(cyc)+48 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)-26 : pDir(cyc)=0
	    wX#(v)=pInitX#(v)-1 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(v)+26 : pDir(cyc)=1
	    wX#(v)=pInitX#(v)+1 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>wrencher*2
	   pAnimTim(cyc)=16 : subrandy=Rnd(0,(pHealth(v)+5)*3)
	   If pInjured(v)>0 Then subrandy=Rnd(0,2)
	   If subrandy=0 And pTapping(v)=0 Then pTapping(v)=1 : PlaySound sPain(4)
	  EndIf
	 EndIf
	 ;------------ STRANGLE ---------------------------
	 If pAnim(cyc)=406
	  v=pGrappling(cyc) : SubmissionStuff(cyc,v)
	  If pAnimTim(cyc)>15 ;frame 1
	   pFrame(cyc)=793 : pY#(cyc)=pInitY#(cyc)+20 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=839 : pY#(v)=pInitY#(cyc)-2 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v) : pDir(cyc)=1
	    wX#(v)=pInitX#(v)-21 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(v) : pDir(cyc)=0
	    wX#(v)=pInitX#(v)+21 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=wrencher ;wrench!
	    randy=Rnd(1,3) : PlaySound sPain(randy) : pHealth(v)=pHealth(v)-Rnd(0,1)
	    pHeat(cyc)=pHeat(cyc)+2 : pHeat(v)=pHeat(v)-1 : entScore=entScore+4
	  EndIf
	  If pAnimTim(cyc)>wrencher ;frame 2
	   pFrame(cyc)=795 : pY#(cyc)=pInitY#(cyc)+20 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=829 : pY#(v)=pInitY#(cyc)+12 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v) : pDir(cyc)=1
	    wX#(v)=pInitX#(v)-3 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(v) : pDir(cyc)=0
	    wX#(v)=pInitX#(v)+3 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>wrencher*2
	   pAnimTim(cyc)=16 : subrandy=Rnd(0,(pHealth(v)+5)*3)
	   If pInjured(v)>0 Then subrandy=Rnd(0,2)
	   If subrandy=0 And pTapping(v)=0 Then pTapping(v)=1 : PlaySound sPain(4)
	  EndIf
	 EndIf
	 ;------------ HEAD SMASH ---------------------------
	 If pAnim(cyc)=407
	  v=pGrappling(cyc) : SubmissionStuff(cyc,v)
	  If pAnimTim(cyc)>15 ;frame 1
	   pFrame(cyc)=771 : pY#(cyc)=pInitY#(cyc)+21 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=839 : pY#(v)=pInitY#(cyc)-2 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)-16 : pDir(cyc)=1
	    wX#(v)=pInitX#(v)-13 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(v)+16 : pDir(cyc)=0
	    wX#(v)=pInitX#(v)+13 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=wrencher ;wrench!
	    randy=Rnd(1,3) : PlaySound sPain(randy) : pHealth(v)=pHealth(v)-Rnd(0,1)
	    pHeat(cyc)=pHeat(cyc)+2 : pHeat(v)=pHeat(v)-1 : entScore=entScore+4 : PlaySound sHit(1) : MoveSmash(v,pInitY#(cyc))
	  EndIf
	  If pAnimTim(cyc)>wrencher ;frame 2
	   pFrame(cyc)=778 : pY#(cyc)=pInitY#(cyc)+21 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=829 : pY#(v)=pInitY#(cyc)+14 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)-16 : pDir(cyc)=1
	    wX#(v)=pInitX#(v)-3 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(v)+16 : pDir(cyc)=0
	    wX#(v)=pInitX#(v)+3 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>wrencher*2
	   pAnimTim(cyc)=16 : subrandy=Rnd(0,(pHealth(v)+5)*3)
	   If pInjured(v)>0 Then subrandy=Rnd(0,2)
	   If subrandy=0 And pTapping(v)=0 Then pTapping(v)=1 : PlaySound sPain(4)
	  EndIf 
	  pWrenchTim(cyc)=pWrenchTim(cyc)-1 ;reduces wrench duration!
	 EndIf
	 ;------------ CAMEL CLUTCH 02 ---------------------------
	 If pAnim(cyc)=408
	  v=pGrappling(cyc) : SubmissionStuff(cyc,v)
	  If pAnimTim(cyc)>15 ;frame 1
	   pFrame(cyc)=761 : pY#(cyc)=pInitY#(cyc)+21 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=876 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)+2 : pDir(cyc)=1
	    wX#(v)=pInitX#(v)+4 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(v)-2 : pDir(cyc)=0
	    wX#(v)=pInitX#(v)-4 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=wrencher ;wrench!
	    randy=Rnd(1,3) : PlaySound sPain(randy) : pHealth(v)=pHealth(v)-Rnd(0,1)
	    pHeat(cyc)=pHeat(cyc)+2 : pHeat(v)=pHeat(v)-1 : entScore=entScore+4
	  EndIf
	  If pAnimTim(cyc)>wrencher ;frame 2
	   pFrame(cyc)=759 : pY#(cyc)=pInitY#(cyc)+21 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=878 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)+2 : pDir(cyc)=1
	    wX#(v)=pInitX#(v)+4 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(v)-2 : pDir(cyc)=0
	    wX#(v)=pInitX#(v)-4 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>wrencher*2
	   pAnimTim(cyc)=16 : subrandy=Rnd(0,(pHealth(v)+5)*3)
	   If pInjured(v)>0 Then subrandy=Rnd(0,2)
	   If subrandy=0 And pTapping(v)=0 Then pTapping(v)=1 : PlaySound sPain(4)
	  EndIf
	 EndIf
	 ;------------ CRIPPLER CROSSFACE ---------------------------
	 If pAnim(cyc)=409
	  v=pGrappling(cyc) : SubmissionStuff(cyc,v)
	  If pAnimTim(cyc)>15 ;frame 1
	   pFrame(cyc)=911 : pY#(cyc)=pInitY#(cyc)+20 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=882 : pY#(v)=pInitY#(cyc)+12 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)+7 : pDir(cyc)=1
	    wX#(v)=pInitX#(v)+1 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(v)-7 : pDir(cyc)=0
	    wX#(v)=pInitX#(v)-1 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=wrencher ;wrench!
	    randy=Rnd(1,3) : PlaySound sPain(randy) : pHealth(v)=pHealth(v)-1
	    pHeat(cyc)=pHeat(cyc)+2 : pHeat(v)=pHeat(v)-1 : entScore=entScore+4
	  EndIf
	  If pAnimTim(cyc)>wrencher ;frame 2
	   pFrame(cyc)=910 : pY#(cyc)=pInitY#(cyc)+20 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=861 : pY#(v)=pInitY#(cyc)+12 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)+7 : pDir(cyc)=1
	    wX#(v)=pInitX#(v)+1 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(v)-7 : pDir(cyc)=0
	    wX#(v)=pInitX#(v)-1 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>wrencher*2
	   pAnimTim(cyc)=16 : subrandy=Rnd(0,(pHealth(v)+5)*2)
	   If pInjured(v)>0 Then subrandy=Rnd(0,2)
	   If subrandy=0 And pTapping(v)=0 Then pTapping(v)=1 : PlaySound sPain(4)
	  EndIf
	 EndIf
	 ;------------ CHOKE HOLD ------------------------------------
	 If pAnim(cyc)=410
	  v=pGrappling(cyc) : SubmissionStuff(cyc,v)
	  If pAnimTim(cyc)>15 ;frame 1
	   pFrame(cyc)=760 : pY#(cyc)=pInitY#(cyc)+24 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=372 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)-1 : pDir(cyc)=1
	    wX#(v)=pInitX#(v)-8 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(v)+1 : pDir(cyc)=0
	    wX#(v)=pInitX#(v)+8 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=wrencher ;wrench!
	    randy=Rnd(1,3) : PlaySound sPain(randy) : pHealth(v)=pHealth(v)-Rnd(0,1)
	    pHeat(cyc)=pHeat(cyc)+2 : pHeat(v)=pHeat(v)-1 : entScore=entScore+4
	  EndIf
	  If pAnimTim(cyc)>wrencher ;frame 2
	   pFrame(cyc)=761 : pY#(cyc)=pInitY#(cyc)+24 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=373 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)-1 : pDir(cyc)=1
	    wX#(v)=pInitX#(v)-8 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(v)+1 : pDir(cyc)=0
	    wX#(v)=pInitX#(v)+8 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>wrencher*2
	   pAnimTim(cyc)=16 : subrandy=Rnd(0,(pHealth(v)+5)*3)
	   If pInjured(v)>0 Then subrandy=Rnd(0,2)
	   If subrandy=0 And pTapping(v)=0 Then pTapping(v)=1 : PlaySound sPain(4)
	  EndIf
	 EndIf
	 ;------------ LEG CHOKE HOLD ------------------------------------
	 If pAnim(cyc)=411
	  v=pGrappling(cyc) : SubmissionStuff(cyc,v)
	  If pAnimTim(cyc)>15 ;frame 1
	   pFrame(cyc)=262 : pY#(cyc)=pInitY#(cyc)+59
	   pFrame(v)=373 : pY#(v)=pInitY#(cyc)
	   If cyc<v Then pZ(cyc)=pInitZ(cyc)+1 : pZ(v)=pInitZ(cyc)+1 Else pZ(cyc)=pInitZ(cyc)+1 : pZ(v)=pInitZ(cyc)+2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)-51 : pDir(cyc)=0
	    wX#(v)=pInitX#(v)-8 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(v)+51 : pDir(cyc)=1
	    wX#(v)=pInitX#(v)+8 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=wrencher ;wrench!
	    randy=Rnd(1,3) : PlaySound sPain(randy) : pHealth(v)=pHealth(v)-Rnd(0,1)
	    pHeat(cyc)=pHeat(cyc)+2 : pHeat(v)=pHeat(v)-1 : entScore=entScore+4
	  EndIf
	  If pAnimTim(cyc)>wrencher ;frame 2
	   pFrame(cyc)=400 : pY#(cyc)=pInitY#(cyc)+1
	   pFrame(v)=372 : pY#(v)=pInitY#(cyc)
	   If cyc<v Then pZ(cyc)=pInitZ(cyc)+1 : pZ(v)=pInitZ(cyc)-1 Else pZ(cyc)=pInitZ(cyc)+1 : pZ(v)=pInitZ(cyc)
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)-46 : pDir(cyc)=0
	    wX#(v)=pInitX#(v)-8 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(v)+46 : pDir(cyc)=1
	    wX#(v)=pInitX#(v)+8 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>wrencher*2
	   pAnimTim(cyc)=16 : subrandy=Rnd(0,(pHealth(v)+5)*3)
	   If pInjured(v)>0 Then subrandy=Rnd(0,2)
	   If subrandy=0 And pTapping(v)=0 Then pTapping(v)=1 : PlaySound sPain(4)
	  EndIf
	 EndIf
	 ;------------ LYING HEADLOCK ------------------------------------
	 If pAnim(cyc)=412
	  v=pGrappling(cyc) : SubmissionStuff(cyc,v)
	  If pAnimTim(cyc)>15 ;frame 1
	   pFrame(cyc)=372 : pY#(cyc)=pInitY#(cyc)-4
	   pFrame(v)=371 : pY#(v)=pInitY#(cyc)
	   If cyc<v Then pZ(cyc)=pInitZ(cyc)+1 : pZ(v)=pInitZ(cyc) Else pZ(cyc)=pInitZ(cyc)+1 : pZ(v)=pInitZ(cyc)+1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)-18 : pDir(cyc)=0
	    wX#(v)=pInitX#(v) : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(v)+18 : pDir(cyc)=1
	    wX#(v)=pInitX#(v) : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=wrencher ;wrench!
	    randy=Rnd(1,3) : PlaySound sPain(randy) : pHealth(v)=pHealth(v)-Rnd(0,1)
	    pHeat(cyc)=pHeat(cyc)+2 : pHeat(v)=pHeat(v)-1 : entScore=entScore+4
	  EndIf
	  If pAnimTim(cyc)>wrencher ;frame 2
	   pFrame(cyc)=370 : pY#(cyc)=pInitY#(cyc)-4
	   pFrame(v)=370 : pY#(v)=pInitY#(cyc)
	   If cyc<v Then pZ(cyc)=pInitZ(cyc)+1 : pZ(v)=pInitZ(cyc) Else pZ(cyc)=pInitZ(cyc)+1 : pZ(v)=pInitZ(cyc)+1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)-18 : pDir(cyc)=0
	    wX#(v)=pInitX#(v)-2 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(v)+18 : pDir(cyc)=1
	    wX#(v)=pInitX#(v)+2 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>wrencher*2
	   pAnimTim(cyc)=16 : subrandy=Rnd(0,(pHealth(v)+5)*3)
	   If pInjured(v)>0 Then subrandy=Rnd(0,2)
	   If subrandy=0 And pTapping(v)=0 Then pTapping(v)=1 : PlaySound sPain(4)
	  EndIf
	 EndIf
	 ;------------ dRAGON SLEEPER ------------------------------------
	 If pAnim(cyc)=413
	  v=pGrappling(cyc) : SubmissionStuff(cyc,v)
	  If pAnimTim(cyc)>15 ;frame 1
	   pFrame(cyc)=908 : pY#(cyc)=pInitY#(cyc)+2 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=815 : pY#(v)=pInitY#(cyc)+48 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)-44 : pDir(cyc)=0
	    wX#(v)=pInitX#(v) : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(v)+44 : pDir(cyc)=1
	    wX#(v)=pInitX#(v) : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=wrencher ;wrench!
	    randy=Rnd(1,3) : PlaySound sPain(randy) : pHealth(v)=pHealth(v)-Rnd(0,1)
	    pHeat(cyc)=pHeat(cyc)+2 : pHeat(v)=pHeat(v)-1 : entScore=entScore+4
	  EndIf
	  If pAnimTim(cyc)>wrencher ;frame 2
	   pFrame(cyc)=908 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=839 : pY#(v)=pInitY#(cyc)+4 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)-44 : pDir(cyc)=0
	    wX#(v)=pInitX#(v)-4 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(v)+44 : pDir(cyc)=1
	    wX#(v)=pInitX#(v)+4 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>wrencher*2
	   pAnimTim(cyc)=16 : subrandy=Rnd(0,(pHealth(v)+5)*3)
	   If pInjured(v)>0 Then subrandy=Rnd(0,2)
	   If subrandy=0 And pTapping(v)=0 Then pTapping(v)=1 : PlaySound sPain(4)
	  EndIf
	 EndIf
	 ;------------ ARM PULL ------------------------------------
	 If pAnim(cyc)=414
	  v=pGrappling(cyc) : SubmissionStuff(cyc,v)
	  If pAnimTim(cyc)>15 ;frame 1
	   pFrame(cyc)=809 : pY#(cyc)=pInitY#(cyc)+48 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=843 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)-74 : pDir(cyc)=0
	    wX#(v)=pInitX#(v)+9 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(v)+74 : pDir(cyc)=1
	    wX#(v)=pInitX#(v)-9 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=wrencher ;wrench!
	    randy=Rnd(1,3) : PlaySound sPain(randy) : pHealth(v)=pHealth(v)-Rnd(0,1)
	    pHeat(cyc)=pHeat(cyc)+2 : pHeat(v)=pHeat(v)-1 : entScore=entScore+3
	  EndIf
	  If pAnimTim(cyc)>wrencher ;frame 2
	   pFrame(cyc)=807 : pY#(cyc)=pInitY#(cyc)+48 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=842 : pY#(v)=pInitY#(cyc)-10 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)-74 : pDir(cyc)=0
	    wX#(v)=pInitX#(v) : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(v)+74 : pDir(cyc)=1
	    wX#(v)=pInitX#(v) : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>wrencher*2
	   pAnimTim(cyc)=16 : subrandy=Rnd(0,(pHealth(v)+5)*3)
	   If pInjured(v)>0 Then subrandy=Rnd(0,2)
	   If subrandy=0 And pTapping(v)=0 Then pTapping(v)=1 : PlaySound sPain(4)
	  EndIf
	 EndIf
	 ;------------ KNEE TO FACE ---------------------------
	 If pAnim(cyc)=415
	  v=pGrappling(cyc) : SubmissionStuff(cyc,v)
	  If pAnimTim(cyc)>15 ;frame 1
	   pFrame(cyc)=796 : pY#(cyc)=pInitY#(cyc)+20 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=775 : pY#(v)=pInitY#(cyc)+12 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)-46 : pDir(cyc)=0
	    wX#(v)=pInitX#(v)+1 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(v)+46 : pDir(cyc)=1
	    wX#(v)=pInitX#(v)-1 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=wrencher ;wrench!
	    randy=Rnd(1,3) : PlaySound sPain(randy) : pHealth(v)=pHealth(v)-Rnd(0,1)
	    pHeat(cyc)=pHeat(cyc)+2 : pHeat(v)=pHeat(v)-1 : entScore=entScore+4 : PlaySound sHit(1) : Blade(v,10)
	  EndIf
	  If pAnimTim(cyc)>wrencher ;frame 2
	   pFrame(cyc)=792 : pY#(cyc)=pInitY#(cyc)+20 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=876 : pY#(v)=pInitY#(cyc)-1 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)-46 : pDir(cyc)=0
	    wX#(v)=pInitX#(v)+8 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(v)+46 : pDir(cyc)=1
	    wX#(v)=pInitX#(v)-8 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>wrencher*2
	   pAnimTim(cyc)=16 : subrandy=Rnd(0,(pHealth(v)+5)*3)
	   If pInjured(v)>0 Then subrandy=Rnd(0,2)
	   If subrandy=0 And pTapping(v)=0 Then pTapping(v)=1 : PlaySound sPain(4)
	  EndIf 
	  pWrenchTim(cyc)=pWrenchTim(cyc)-1 ;reduces wrench duration!
	 EndIf
	 ;------------ HEADBUTTS ---------------------------
	 If pAnim(cyc)=416
	  v=pGrappling(cyc) : SubmissionStuff(cyc,v)
	  If pAnimTim(cyc)>15 ;frame 1
	   pFrame(cyc)=790 : pY#(cyc)=pInitY#(cyc)+20 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=778 : pY#(v)=pInitY#(cyc)+22 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)-40 : pDir(cyc)=0
	    wX#(v)=pInitX#(v)+14 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(v)+40 : pDir(cyc)=1
	    wX#(v)=pInitX#(v)-14 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=wrencher ;wrench!
	    randy=Rnd(1,3) : PlaySound sPain(randy) : pHealth(v)=pHealth(v)-1
	    pHeat(cyc)=pHeat(cyc)+2 : pHeat(v)=pHeat(v)-1 : entScore=entScore+4 : PlaySound sHit(1) : Blade(v,10)
	  EndIf
	  If pAnimTim(cyc)>wrencher ;frame 2
	   pFrame(cyc)=792 : pY#(cyc)=pInitY#(cyc)+20 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=777 : pY#(v)=pInitY#(cyc)+22 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)-40 : pDir(cyc)=0
	    wX#(v)=pInitX#(v)+17 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(v)+40 : pDir(cyc)=1
	    wX#(v)=pInitX#(v)-17 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>wrencher*2
	   pAnimTim(cyc)=16 : subrandy=Rnd(0,(pHealth(v)+5)*3)
	   If pInjured(v)>0 Then subrandy=Rnd(0,2)
	   If subrandy=0 And pTapping(v)=0 Then pTapping(v)=1 : PlaySound sPain(4)
	  EndIf 
	  pWrenchTim(cyc)=pWrenchTim(cyc)-1 ;reduces wrench duration!
	 EndIf
	 ;------------ BACK TORTURE ------------------------------------
	 If pAnim(cyc)=417
	  v=pGrappling(cyc) : SubmissionStuff(cyc,v)
	  If pAnimTim(cyc)>15 ;frame 1
	   pFrame(cyc)=788 : pY#(cyc)=pInitY#(cyc)+20
	   pFrame(v)=836 : pY#(v)=pInitY#(cyc)-23
	   If cyc<v Then pZ(cyc)=pInitZ(cyc)+1 : pZ(v)=pInitZ(cyc)+1 Else pZ(cyc)=pInitZ(cyc)+1 : pZ(v)=pInitZ(cyc)+2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)-11 : pDir(cyc)=0
	    wX#(v)=pInitX#(v) : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(v)+11 : pDir(cyc)=1
	    wX#(v)=pInitX#(v) : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=wrencher ;wrench!
	    randy=Rnd(1,3) : PlaySound sPain(randy) : pHealth(v)=pHealth(v)-1
	    pHeat(cyc)=pHeat(cyc)+2 : pHeat(v)=pHeat(v)-1 : entScore=entScore+4
	  EndIf
	  If pAnimTim(cyc)>wrencher ;frame 2
	   pFrame(cyc)=795 : pY#(cyc)=pInitY#(cyc)+20
	   pFrame(v)=842 : pY#(v)=pInitY#(cyc)-12
	   If cyc<v Then pZ(cyc)=pInitZ(cyc)+1 : pZ(v)=pInitZ(cyc)+1 Else pZ(cyc)=pInitZ(cyc)+1 : pZ(v)=pInitZ(cyc)+2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)-11 : pDir(cyc)=0
	    wX#(v)=pInitX#(v) : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(v)+11 : pDir(cyc)=1
	    wX#(v)=pInitX#(v) : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>wrencher*2
	   pAnimTim(cyc)=16 : subrandy=Rnd(0,(pHealth(v)+5)*2)
	   If pInjured(v)>0 Then subrandy=Rnd(0,2)
	   If subrandy=0 And pTapping(v)=0 Then pTapping(v)=1 : PlaySound sPain(4)
	  EndIf
	 EndIf
	 ;------------ FRONTFACE LOCK ------------------------------------
	 If pAnim(cyc)=418
	  v=pGrappling(cyc) : SubmissionStuff(cyc,v)
	  If pAnimTim(cyc)>15 ;frame 1
	   pFrame(cyc)=795 : pY#(cyc)=pInitY#(cyc)+22 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=876 : pY#(v)=pInitY#(cyc)-1 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)-49 : pDir(cyc)=0
	    wX#(v)=pInitX#(v)+2 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(v)+49 : pDir(cyc)=1
	    wX#(v)=pInitX#(v)-2 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=wrencher ;wrench!
	    randy=Rnd(1,3) : PlaySound sPain(randy) : pHealth(v)=pHealth(v)-Rnd(0,1)
	    pHeat(cyc)=pHeat(cyc)+2 : pHeat(v)=pHeat(v)-1 : entScore=entScore+4
	  EndIf
	  If pAnimTim(cyc)>wrencher ;frame 2
	   pFrame(cyc)=793 : pY#(cyc)=pInitY#(cyc)+22 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=875 : pY#(v)=pInitY#(cyc)-1 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)-49 : pDir(cyc)=0
	    wX#(v)=pInitX#(v)+2 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(v)+49 : pDir(cyc)=1
	    wX#(v)=pInitX#(v)-2 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>wrencher*2
	   pAnimTim(cyc)=16 : subrandy=Rnd(0,(pHealth(v)+5)*3)
	   If pInjured(v)>0 Then subrandy=Rnd(0,2)
	   If subrandy=0 And pTapping(v)=0 Then pTapping(v)=1 : PlaySound sPain(4)
	  EndIf
	 EndIf
	 ;------------ SHOULDER HOLD ------------------------------------
	 If pAnim(cyc)=419
	  v=pGrappling(cyc) : SubmissionStuff(cyc,v)
	  If pAnimTim(cyc)>15 ;frame 1
	   pFrame(cyc)=795 : pY#(cyc)=pInitY#(cyc)+20
	   pFrame(v)=876 : pY#(v)=pInitY#(cyc)-2
	   If cyc<v Then pZ(cyc)=pInitZ(cyc)+1 : pZ(v)=pInitZ(cyc) Else pZ(cyc)=pInitZ(cyc)+1 : pZ(v)=pInitZ(cyc)+1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)-37 : pDir(cyc)=0
	    wX#(v)=pInitX#(v)-2 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(v)+37 : pDir(cyc)=1
	    wX#(v)=pInitX#(v)+2 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=wrencher ;wrench!
	    randy=Rnd(1,3) : PlaySound sPain(randy) : pHealth(v)=pHealth(v)-Rnd(0,1)
	    pHeat(cyc)=pHeat(cyc)+2 : pHeat(v)=pHeat(v)-1 : entScore=entScore+3
	  EndIf
	  If pAnimTim(cyc)>wrencher ;frame 2
	   pFrame(cyc)=800 : pY#(cyc)=pInitY#(cyc)+20
	   pFrame(v)=878 : pY#(v)=pInitY#(cyc)-2
	   If cyc<v Then pZ(cyc)=pInitZ(cyc)+1 : pZ(v)=pInitZ(cyc) Else pZ(cyc)=pInitZ(cyc)+1 : pZ(v)=pInitZ(cyc)+1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)-37 : pDir(cyc)=0
	    wX#(v)=pInitX#(v)-2 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(v)+37 : pDir(cyc)=1
	    wX#(v)=pInitX#(v)+2 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>wrencher*2
	   pAnimTim(cyc)=16 : subrandy=Rnd(0,(pHealth(v)+5)*3)
	   If pInjured(v)>0 Then subrandy=Rnd(0,2)
	   If subrandy=0 And pTapping(v)=0 Then pTapping(v)=1 : PlaySound sPain(4)
	  EndIf
	 EndIf
	 ;------------ MISERY ------------------------------------
	 If pAnim(cyc)=420
	  v=pGrappling(cyc) : SubmissionStuff(cyc,v)
	  If pAnimTim(cyc)>15 ;frame 1
	   pFrame(cyc)=809 : pY#(cyc)=pInitY#(cyc)+48 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=843 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)-44 : pDir(cyc)=0
	    wX#(v)=pInitX#(v)-1 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(v)+44 : pDir(cyc)=1
	    wX#(v)=pInitX#(v)+1 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=wrencher ;wrench!
	    randy=Rnd(1,3) : PlaySound sPain(randy) : pHealth(v)=pHealth(v)-Rnd(0,1)
	    pHeat(cyc)=pHeat(cyc)+2 : pHeat(v)=pHeat(v)-1 : entScore=entScore+4
	  EndIf
	  If pAnimTim(cyc)>wrencher ;frame 2
	   pFrame(cyc)=807 : pY#(cyc)=pInitY#(cyc)+48 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=842 : pY#(v)=pInitY#(cyc)-10 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)-44 : pDir(cyc)=0
	    wX#(v)=pInitX#(v)-10 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(v)+44 : pDir(cyc)=1
	    wX#(v)=pInitX#(v)+10 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>wrencher*2
	   pAnimTim(cyc)=16 : subrandy=Rnd(0,(pHealth(v)+5)*2)
	   If pInjured(v)>0 Then subrandy=Rnd(0,2)
	   If subrandy=0 And pTapping(v)=0 Then pTapping(v)=1 : PlaySound sPain(4)
	  EndIf
	 EndIf
	 ;////////////////////////////////// LEGS //////////////////////////////////
.Legs
	 ;------------ ANKLE LOCK ---------------------------
	 If pAnim(cyc)=425
	  v=pGrappling(cyc) : SubmissionStuff(cyc,v)
	  If pAnimTim(cyc)>15 ;frame 1
	   pFrame(cyc)=792 : pY#(cyc)=pInitY#(cyc)+20 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=884 : pY#(v)=pInitY#(cyc)-6 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)+61 : pDir(cyc)=1
	    wX#(v)=pInitX#(v)-1 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(v)-61 : pDir(cyc)=0
	    wX#(v)=pInitX#(v)+1 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=wrencher ;wrench!
	    randy=Rnd(1,3) : PlaySound sPain(randy) : pHealth(v)=pHealth(v)-1
	    pHeat(cyc)=pHeat(cyc)+2 : pHeat(v)=pHeat(v)-1 : entScore=entScore+4
	  EndIf
	  If pAnimTim(cyc)>wrencher ;frame 2
	   pFrame(cyc)=790 : pY#(cyc)=pInitY#(cyc)+20 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=889 : pY#(v)=pInitY#(cyc)-27 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)+61 : pDir(cyc)=1
	    wX#(v)=pInitX#(v)+13 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(v)-61 : pDir(cyc)=0
	    wX#(v)=pInitX#(v)-13 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>wrencher*2 
	   pAnimTim(cyc)=16 : subrandy=Rnd(0,(pHealth(v)+5)*2)
	   If pInjured(v)>0 Then subrandy=Rnd(0,2)
	   If subrandy=0 And pTapping(v)=0 Then pTapping(v)=1 : PlaySound sPain(4)
	  EndIf
	 EndIf
	 ;------------ FIGURE 4 ---------------------------
	 If pAnim(cyc)=426
	  v=pGrappling(cyc) : SubmissionStuff(cyc,v)
	  If pAnimTim(cyc)>15 ;frame 1
	   pFrame(cyc)=817 : pY#(cyc)=pInitY#(cyc)+46 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=829 : pY#(v)=pInitY#(cyc)+16 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)+69 : pDir(cyc)=1
	    wX#(v)=pInitX#(v)-3 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(v)-69 : pDir(cyc)=0
	    wX#(v)=pInitX#(v)+3 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=wrencher ;wrench!
	    randy=Rnd(1,3) : PlaySound sPain(randy) : pHealth(v)=pHealth(v)-1
	    pHeat(cyc)=pHeat(cyc)+2 : pHeat(v)=pHeat(v)-1 : entScore=entScore+4
	  EndIf
	  If pAnimTim(cyc)>wrencher ;frame 2
	   pFrame(cyc)=818 : pY#(cyc)=pInitY#(cyc)+46 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=825 : pY#(v)=pInitY#(cyc)+16 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)+69 : pDir(cyc)=1
	    wX#(v)=pInitX#(v)-3 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(v)-69 : pDir(cyc)=0
	    wX#(v)=pInitX#(v)+3 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>wrencher*2 
	   pAnimTim(cyc)=16 : subrandy=Rnd(0,(pHealth(v)+5)*2)
	   If pInjured(v)>0 Then subrandy=Rnd(0,2)
	   If subrandy=0 And pTapping(v)=0 Then pTapping(v)=1 : PlaySound sPain(4)
	  EndIf
	 EndIf
	 ;------------ LEG WRENCH ---------------------------
	 If pAnim(cyc)=427
	  v=pGrappling(cyc) : SubmissionStuff(cyc,v)
	  If pAnimTim(cyc)>15 ;frame 1
	   pFrame(cyc)=793 : pY#(cyc)=pInitY#(cyc)+20 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=851 : pY#(v)=pInitY#(cyc)+16 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)+40 : pDir(cyc)=1
	    wX#(v)=pInitX#(v)-4 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(v)-40 : pDir(cyc)=0
	    wX#(v)=pInitX#(v)+4 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=wrencher ;wrench!
	    randy=Rnd(1,3) : PlaySound sPain(randy) : pHealth(v)=pHealth(v)-Rnd(0,1)
	    pHeat(cyc)=pHeat(cyc)+2 : pHeat(v)=pHeat(v)-1 : entScore=entScore+3
	  EndIf
	  If pAnimTim(cyc)>wrencher ;frame 2
	   pFrame(cyc)=791 : pY#(cyc)=pInitY#(cyc)+20 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=849 : pY#(v)=pInitY#(cyc)-8 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)+40 : pDir(cyc)=1
	    wX#(v)=pInitX#(v)+4 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(v)-40 : pDir(cyc)=0
	    wX#(v)=pInitX#(v)-4 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>wrencher*2 
	   pAnimTim(cyc)=16 : subrandy=Rnd(0,(pHealth(v)+5)*3)
	   If pInjured(v)>0 Then subrandy=Rnd(0,2)
	   If subrandy=0 And pTapping(v)=0 Then pTapping(v)=1 : PlaySound sPain(4)
	  EndIf
	 EndIf
	 ;------------ SHARPSHOOTER 01 ---------------------------
	 If pAnim(cyc)=428
	  v=pGrappling(cyc) : SubmissionStuff(cyc,v)
	  If pAnimTim(cyc)>15 ;frame 1
	   pFrame(cyc)=761 : pY#(cyc)=pInitY#(cyc)+20 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=885 : pY#(v)=pInitY#(cyc)-4 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)+11 : pDir(cyc)=0
	    wX#(v)=pInitX#(v) : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(v)-11 : pDir(cyc)=1
	    wX#(v)=pInitX#(v) : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=wrencher ;wrench!
	    randy=Rnd(1,3) : PlaySound sPain(randy) : pHealth(v)=pHealth(v)-1
	    pHeat(cyc)=pHeat(cyc)+2 : pHeat(v)=pHeat(v)-1 : entScore=entScore+4
	  EndIf
	  If pAnimTim(cyc)>wrencher ;frame 2
	   pFrame(cyc)=756 : pY#(cyc)=pInitY#(cyc)+20 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=889 : pY#(v)=pInitY#(cyc)-28 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)+11 : pDir(cyc)=0
	    wX#(v)=pInitX#(v)-10 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(v)-11 : pDir(cyc)=1
	    wX#(v)=pInitX#(v)+10 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>wrencher*2 
	   pAnimTim(cyc)=16 : subrandy=Rnd(0,(pHealth(v)+5)*2)
	   If pInjured(v)>0 Then subrandy=Rnd(0,2)
	   If subrandy=0 And pTapping(v)=0 Then pTapping(v)=1 : PlaySound sPain(4)
	  EndIf
	 EndIf
	 ;------------ KNEELING LIONTAMER ---------------------------
	 If pAnim(cyc)=429
	  v=pGrappling(cyc) : SubmissionStuff(cyc,v)
	  If pAnimTim(cyc)>15 ;frame 1
	   pFrame(cyc)=788 : pY#(cyc)=pInitY#(cyc)+22 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=903 : pY#(v)=pInitY#(cyc)-4 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)+18 : pDir(cyc)=0
	    wX#(v)=pInitX#(v)+28 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(v)-18 : pDir(cyc)=1
	    wX#(v)=pInitX#(v)-28 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=wrencher ;wrench!
	    randy=Rnd(1,3) : PlaySound sPain(randy) : pHealth(v)=pHealth(v)-1
	    pHeat(cyc)=pHeat(cyc)+2 : pHeat(v)=pHeat(v)-1 : entScore=entScore+4
	  EndIf
	  If pAnimTim(cyc)>wrencher ;frame 2
	   pFrame(cyc)=791 : pY#(cyc)=pInitY#(cyc)+22 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=901 : pY#(v)=pInitY#(cyc)-9 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0
	    wX#(cyc)=pInitX#(v)+18 : pDir(cyc)=0
	    wX#(v)=pInitX#(v)+28 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(v)-18 : pDir(cyc)=1
	    wX#(v)=pInitX#(v)-28 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>wrencher*2 
	   pAnimTim(cyc)=16 : subrandy=Rnd(0,(pHealth(v)+5)*2)
	   If pInjured(v)>0 Then subrandy=Rnd(0,2)
	   If subrandy=0 And pTapping(v)=0 Then pTapping(v)=1 : PlaySound sPain(4)
	  EndIf
	 EndIf
	 ;------------ STANDING LIONTAMER ---------------------------
	 If pAnim(cyc)=430
	  v=pGrappling(cyc) : SubmissionStuff(cyc,v)
	  If pAnimTim(cyc)>15 ;frame 1
	   pFrame(cyc)=732 : pY#(cyc)=pInitY#(cyc)+1 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=901 : pY#(v)=pInitY#(cyc)-6 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)+28 : pDir(cyc)=0
	    wX#(v)=pInitX#(v)+32 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(v)-28 : pDir(cyc)=1
	    wX#(v)=pInitX#(v)-32 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=wrencher ;wrench!
	    randy=Rnd(1,3) : PlaySound sPain(randy) : pHealth(v)=pHealth(v)-1
	    pHeat(cyc)=pHeat(cyc)+2 : pHeat(v)=pHeat(v)-1 : entScore=entScore+4
	  EndIf
	  If pAnimTim(cyc)>wrencher ;frame 2
	   pFrame(cyc)=733 : pY#(cyc)=pInitY#(cyc)+1 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=903 : pY#(v)=pInitY#(cyc)-9 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0
	    wX#(cyc)=pInitX#(v)+28 : pDir(cyc)=0
	    wX#(v)=pInitX#(v)+33 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(v)-28 : pDir(cyc)=1
	    wX#(v)=pInitX#(v)-33 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>wrencher*2 
	   pAnimTim(cyc)=16 : subrandy=Rnd(0,(pHealth(v)+5)*2)
	   If pInjured(v)>0 Then subrandy=Rnd(0,2)
	   If subrandy=0 And pTapping(v)=0 Then pTapping(v)=1 : PlaySound sPain(4)
	  EndIf
	 EndIf
	 ;------------ THIGH STRAIN ---------------------------
	 If pAnim(cyc)=431
	  v=pGrappling(cyc) : SubmissionStuff(cyc,v)
	  If pAnimTim(cyc)>15 ;frame 1
	   pFrame(cyc)=752 : pY#(cyc)=pInitY#(cyc)+2 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=893 : pY#(v)=pInitY#(cyc)-8 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)+54 : pDir(cyc)=1
	    wX#(v)=pInitX#(v)+9 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(v)-54 : pDir(cyc)=0
	    wX#(v)=pInitX#(v)-9 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=wrencher ;wrench!
	    randy=Rnd(1,3) : PlaySound sPain(randy) : pHealth(v)=pHealth(v)-Rnd(0,1)
	    pHeat(cyc)=pHeat(cyc)+2 : pHeat(v)=pHeat(v)-1 : entScore=entScore+3
	  EndIf
	  If pAnimTim(cyc)>wrencher ;frame 2
	   pFrame(cyc)=742 : pY#(cyc)=pInitY#(cyc)+2 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=901 : pY#(v)=pInitY#(cyc)-8 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)+54 : pDir(cyc)=1
	    wX#(v)=pInitX#(v)+9 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(v)-54 : pDir(cyc)=0
	    wX#(v)=pInitX#(v)-9 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>wrencher*2 
	   pAnimTim(cyc)=16 : subrandy=Rnd(0,(pHealth(v)+5)*3)
	   If pInjured(v)>0 Then subrandy=Rnd(0,2)
	   If subrandy=0 And pTapping(v)=0 Then pTapping(v)=1 : PlaySound sPain(4)
	  EndIf
	 EndIf
	 ;------------ TIGHT SHARPSHOOTER ---------------------------
	 If pAnim(cyc)=432
	  v=pGrappling(cyc) : SubmissionStuff(cyc,v)
	  If pAnimTim(cyc)>15 ;frame 1
	   pFrame(cyc)=759 : pY#(cyc)=pInitY#(cyc)+20 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=883 : pY#(v)=pInitY#(cyc)-14 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)+25 : pDir(cyc)=0
	    wX#(v)=pInitX#(v)+17 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(v)-25 : pDir(cyc)=1
	    wX#(v)=pInitX#(v)-17 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=wrencher ;wrench!
	    randy=Rnd(1,3) : PlaySound sPain(randy) : pHealth(v)=pHealth(v)-1
	    pHeat(cyc)=pHeat(cyc)+2 : pHeat(v)=pHeat(v)-1 : entScore=entScore+4
	  EndIf
	  If pAnimTim(cyc)>wrencher ;frame 2
	   pFrame(cyc)=756 : pY#(cyc)=pInitY#(cyc)+20 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=901 : pY#(v)=pInitY#(cyc)-8 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)+25 : pDir(cyc)=0
	    wX#(v)=pInitX#(v)+32 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(v)-25 : pDir(cyc)=1
	    wX#(v)=pInitX#(v)-32 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>wrencher*2 
	   pAnimTim(cyc)=16 : subrandy=Rnd(0,(pHealth(v)+5)*2)
	   If pInjured(v)>0 Then subrandy=Rnd(0,2)
	   If subrandy=0 And pTapping(v)=0 Then pTapping(v)=1 : PlaySound sPain(4)
	  EndIf
	 EndIf
	 ;------------ LIGER TORTURE ---------------------------
	 If pAnim(cyc)=433
	  v=pGrappling(cyc) : SubmissionStuff(cyc,v)
	  If pAnimTim(cyc)>15 ;frame 1
	   pFrame(cyc)=852 : pY#(cyc)=pInitY#(cyc)+14 : pZ(cyc)=pInitZ(cyc)+2
	   pFrame(v)=844 : pY#(v)=pInitY#(cyc)-20 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)+27 : pDir(cyc)=0
	    wX#(v)=pInitX#(v)+7 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(v)-27 : pDir(cyc)=1
	    wX#(v)=pInitX#(v)-7 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=wrencher ;wrench!
	    PlaySound sPain(Rnd(1,3)) : pHealth(v)=pHealth(v)-1
	    pHeat(cyc)=pHeat(cyc)+2 : pHeat(v)=pHeat(v)-1 : entScore=entScore+4
	  EndIf
	  If pAnimTim(cyc)>wrencher ;frame 2
	   pFrame(cyc)=848 : pY#(cyc)=pInitY#(cyc)+7 : pZ(cyc)=pInitZ(cyc)+2
	   pFrame(v)=842 : pY#(v)=pInitY#(cyc)-33 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)+27 : pDir(cyc)=0
	    wX#(v)=pInitX#(v)+9 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(v)-27 : pDir(cyc)=1
	    wX#(v)=pInitX#(v)-9 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>wrencher*2 
	   pAnimTim(cyc)=16 : subrandy=Rnd(0,(pHealth(v)+5)*2)
	   If pInjured(v)>0 Then subrandy=Rnd(0,2)
	   If subrandy=0 And pTapping(v)=0 Then pTapping(v)=1 : PlaySound sPain(4)
	  EndIf
	 EndIf
	 ;------------ LEG PULL ---------------------------
	 If pAnim(cyc)=434
	  v=pGrappling(cyc) : SubmissionStuff(cyc,v)
	  If pAnimTim(cyc)>15 ;frame 1
	   pFrame(cyc)=809 : pY#(cyc)=pInitY#(cyc)+48 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=836 : pY#(v)=pInitY#(cyc)+16 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)+72 : pDir(cyc)=1
	    wX#(v)=pInitX#(v)+3 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(v)-72 : pDir(cyc)=0
	    wX#(v)=pInitX#(v)-3 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=wrencher ;wrench!
	    randy=Rnd(1,3) : PlaySound sPain(randy) : pHealth(v)=pHealth(v)-Rnd(0,1)
	    pHeat(cyc)=pHeat(cyc)+2 : pHeat(v)=pHeat(v)-1 : entScore=entScore+3
	  EndIf
	  If pAnimTim(cyc)>wrencher ;frame 2
	   pFrame(cyc)=807 : pY#(cyc)=pInitY#(cyc)+48 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=828 : pY#(v)=pInitY#(cyc)-2 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)+72 : pDir(cyc)=1
	    wX#(v)=pInitX#(v)+3 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(v)-72 : pDir(cyc)=0
	    wX#(v)=pInitX#(v)-3 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>wrencher*2 
	   pAnimTim(cyc)=16 : subrandy=Rnd(0,(pHealth(v)+5)*3)
	   If pInjured(v)>0 Then subrandy=Rnd(0,2)
	   If subrandy=0 And pTapping(v)=0 Then pTapping(v)=1 : PlaySound sPain(4)
	  EndIf
	 EndIf
	 ;------------ KNEE TORTURE ---------------------------
	 If pAnim(cyc)=435
	  v=pGrappling(cyc) : SubmissionStuff(cyc,v)
	  If pAnimTim(cyc)>15 ;frame 1
	   pFrame(cyc)=792 : pY#(cyc)=pInitY#(cyc)+22 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=824 : pY#(v)=pInitY#(cyc)-6 : pZ(v)=pInitZ(cyc)+1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)+44 : pDir(cyc)=1
	    wX#(v)=pInitX#(v)+3 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(v)-44 : pDir(cyc)=0
	    wX#(v)=pInitX#(v)-3 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=wrencher ;wrench!
	    randy=Rnd(1,3) : PlaySound sPain(randy) : pHealth(v)=pHealth(v)-Rnd(0,1)
	    pHeat(cyc)=pHeat(cyc)+2 : pHeat(v)=pHeat(v)-1 : entScore=entScore+3
	  EndIf
	  If pAnimTim(cyc)>wrencher ;frame 2
	   pFrame(cyc)=794 : pY#(cyc)=pInitY#(cyc)+22 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=842 : pY#(v)=pInitY#(cyc)-6 : pZ(v)=pInitZ(cyc)+1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)+44 : pDir(cyc)=1
	    wX#(v)=pInitX#(v) : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(v)-44 : pDir(cyc)=0
	    wX#(v)=pInitX#(v) : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>wrencher*2 
	   pAnimTim(cyc)=16 : subrandy=Rnd(0,(pHealth(v)+5)*3)
	   If pInjured(v)>0 Then subrandy=Rnd(0,2)
	   If subrandy=0 And pTapping(v)=0 Then pTapping(v)=1 : PlaySound sPain(4)
	  EndIf
	 EndIf
	 ;------------ KNEE SMASH ---------------------------
	 If pAnim(cyc)=436
	  v=pGrappling(cyc) : SubmissionStuff(cyc,v)
	  If pAnimTim(cyc)>15 ;frame 1
	   pFrame(cyc)=796 : pY#(cyc)=pInitY#(cyc)+21 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=889 : pY#(v)=pInitY#(cyc)-29 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)+68 : pDir(cyc)=1
	    wX#(v)=pInitX#(v)+13 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(v)-68 : pDir(cyc)=0
	    wX#(v)=pInitX#(v)-13 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=wrencher ;wrench!
	    randy=Rnd(1,3) : PlaySound sPain(randy) : pHealth(v)=pHealth(v)-Rnd(0,1)
	    pHeat(cyc)=pHeat(cyc)+2 : pHeat(v)=pHeat(v)-1 : entScore=entScore+4 : PlaySound sHit(1) : MoveSmash(v,pInitY#(cyc))
	  EndIf
	  If pAnimTim(cyc)>wrencher ;frame 2
	   pFrame(cyc)=795 : pY#(cyc)=pInitY#(cyc)+21 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=875 : pY#(v)=pInitY#(cyc)-1 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)+68 : pDir(cyc)=1
	    wX#(v)=pInitX#(v)+8 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(v)-68 : pDir(cyc)=0
	    wX#(v)=pInitX#(v)-8 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>wrencher*2 
	   pAnimTim(cyc)=16 : subrandy=Rnd(0,(pHealth(v)+5)*3)
	   If pInjured(v)>0 Then subrandy=Rnd(0,2)
	   If subrandy=0 And pTapping(v)=0 Then pTapping(v)=1 : PlaySound sPain(4)
	  EndIf
	 EndIf
	 ;------------ HEEL SMASH ---------------------------
	 If pAnim(cyc)=437
	  v=pGrappling(cyc) : SubmissionStuff(cyc,v)
	  If pAnimTim(cyc)>15 ;frame 1
	   pFrame(cyc)=796 : pY#(cyc)=pInitY#(cyc)+22 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=857 : pY#(v)=pInitY#(cyc)-17 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)+67 : pDir(cyc)=1
	    wX#(v)=pInitX#(v)+21 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(v)-67 : pDir(cyc)=0
	    wX#(v)=pInitX#(v)-21 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=wrencher ;wrench!
	    randy=Rnd(1,3) : PlaySound sPain(randy) : pHealth(v)=pHealth(v)-Rnd(0,1)
	    pHeat(cyc)=pHeat(cyc)+2 : pHeat(v)=pHeat(v)-1 : entScore=entScore+4 : PlaySound sHit(1) : MoveSmash(v,pInitY#(cyc))
	  EndIf
	  If pAnimTim(cyc)>wrencher ;frame 2
	   pFrame(cyc)=795 : pY#(cyc)=pInitY#(cyc)+22 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=822 : pY#(v)=pInitY#(cyc)+16 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)+67 : pDir(cyc)=1
	    wX#(v)=pInitX#(v)-5 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(v)-67 : pDir(cyc)=0
	    wX#(v)=pInitX#(v)+5 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>wrencher*2 
	   pAnimTim(cyc)=16 : subrandy=Rnd(0,(pHealth(v)+5)*3)
	   If pInjured(v)>0 Then subrandy=Rnd(0,2)
	   If subrandy=0 And pTapping(v)=0 Then pTapping(v)=1 : PlaySound sPain(4)
	  EndIf
	 EndIf
	 ;!!!! Anims 401-500 are reserved for submission holds
	 ;------------ SLING SHOT ---------------------------
	 If pAnim(cyc)=500
	  v=pGrappling(cyc) : pReady(cyc)=0 : pZ(cyc)=pInitZ(cyc)
	  pFrame(cyc)=401 : pInitX#(cyc)=wX#(cyc) : pY#(cyc)=pInitY#(cyc)
	  pFrame(v)=954 : wX#(v)=pInitX#(v) : pY#(v)=pInitY#(v) : pDir(v)=pInitDir(v)
	  If pAnimTim(cyc)>15 ;frame 1
	   pFrame(cyc)=727 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=856 : pY#(v)=pInitY#(cyc)+3 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)+38 : pDir(cyc)=1
	    wX#(v)=pInitX#(v)+5 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(v)-38 : pDir(cyc)=0
	    wX#(v)=pInitX#(v)-5 : pDir(v)=1
	   EndIf
	  EndIf
      If pAnimTim(cyc)>30 ;frame 2
	   pFrame(cyc)=732 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=905 : pY#(v)=pInitY#(cyc)-7 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)+39 : pDir(cyc)=1
	    wX#(v)=pInitX#(v)+25 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(v)-39 : pDir(cyc)=0
	    wX#(v)=pInitX#(v)-25 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>50 ;frame 3
	   pFrame(cyc)=762 : pY#(cyc)=pInitY#(cyc)+20 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=840 : pY#(v)=pInitY#(cyc)-26 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)+53 : pDir(cyc)=1
	    wX#(v)=pInitX#(v)+26 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(v)-53 : pDir(cyc)=0
	    wX#(v)=pInitX#(v)-26 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>60 ;frame 4
	   pFrame(cyc)=839 : pY#(cyc)=pInitY#(cyc)+2 : pZ(cyc)=pInitZ(cyc)
	   pFrame(v)=736 : pY#(v)=pInitY#(cyc)+2 : pZ(v)=pInitZ(cyc)
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)+88 : pDir(cyc)=1
	    wX#(v)=pInitX#(v)+87 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(v)-88 : pDir(cyc)=0
	    wX#(v)=pInitX#(v)-87 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>75 ;frame 5
	   pFrame(cyc)=841 : pY#(cyc)=pInitY#(cyc)+2 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=878 : pY#(v)=pInitY#(cyc)-27 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)+92 : pDir(cyc)=1
	    wX#(v)=pInitX#(v)+138 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(v)-92 : pDir(cyc)=0
	    wX#(v)=pInitX#(v)-138 : pDir(v)=1
	   EndIf
	  EndIf	
	  If pAnimTim(cyc)=85 And pGrappling(cyc)>0 ;impact
	   PlaySound sFall : PlaySound sPain(2) : MoveSmash(v,pInitY#(cyc)) : Blade(v,50) : pDeadFrame(v)=375
	   pHP(v)=0 : pHealth(v)=pHealth(v)-5 : pDown(v)=1 : pDT(v)=((200-pHealth(v))*2)+10 : entScore=entScore+15
	   pHeat(cyc)=pHeat(cyc)+4 : pHeat(v)=pHeat(v)-2 : Pop(cyc,Rnd(2,7),Rnd(0.1,Float(attPop(cyc))/100)) 
	  EndIf
	  If pAnimTim(cyc)>85 ;frame 6
	   pFrame(cyc)=860 : pY#(cyc)=pInitY#(cyc)+14 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=869 : pY#(v)=pInitY#(cyc)-14 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(v)+89 : pDir(cyc)=1
	    wX#(v)=pInitX#(v)+182 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(v)-89 : pDir(cyc)=0
	    wX#(v)=pInitX#(v)-182 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>105 ;leave 
	   pFrame(cyc)=370 : pAnim(cyc)=26 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=372 : pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   If pInitDir(v)=0 Then pDir(v)=1 Else pDir(v)=0
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf
End Function

Function SubmissionStuff(cyc,v)
      If pAnimTim(cyc)=10 Then Pop(cyc,Rnd(2,7),Rnd(0.1,Float(attPop(cyc))/100))
      If subs=1 And tmLegal(pTeam(cyc))=cyc And tmLegal(pTeam(pSubmitting(cyc)))=pSubmitting(cyc) Then ComeIn(200)
	  wrencher=55
	  If pSpecial(cyc)=1 Then wrencher=35
	  pReady(cyc)=0 : pZ(cyc)=pInitZ(cyc)
	  pFrame(cyc)=401 : pInitX#(cyc)=wX#(cyc) : pY#(cyc)=pInitY#(cyc)
	  pFrame(v)=954 : wX#(v)=pInitX#(v) : pY#(v)=pInitY#(v) : pDir(v)=pInitDir(v)
	  ;subrandy=1 : randy=Rnd(0,3);travel
	  ;If randy=0
	   ;If cLeft(v)=1 
	    ;If cRight(cyc)=1 Then pInitX#(v)=pInitX#(v)-0.2 Else pInitX#(v)=pInitX#(v)-0.4
	   ;EndIf
	   ;If cRight(v)=1 
	    ;If cLeft(cyc)=1 Then pInitX#(v)=pInitX#(v)+0.2 Else pInitX#(v)=pInitX#(v)+0.4
	   ;EndIf
	  ;EndIf  
	  If pAnimTim(cyc)>15 Then pSubmitting(cyc)=v
	  pWrenchTim(cyc)=pWrenchTim(cyc)-1
	  randy=Rnd(0,200)
	  If randy=0 Then pWrenchTim(cyc)=pWrenchTim(cyc)-100
	  If pControl(cyc)>0 And cGrab(cyc)=1 Then pWrenchTim(cyc)=5
	  If pWrenchTim(cyc)=<0 ;leave
	    pDT(v)=Rnd(0,(200-pHealth(v)))
	    pFrame(cyc)=402 : pAnim(cyc)=27 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pY#(cyc)=pInitY#(cyc)
	    pFrame(v)=372 : pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc) : pDir(v)=pInitDir(v)
	    pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	    pGrappler(v)=0 : pGrappling(cyc)=0 : pSubmitting(cyc)=0 : PlaySound sShuffle
	  EndIf
End Function