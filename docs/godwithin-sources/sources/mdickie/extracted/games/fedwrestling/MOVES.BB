Function Moves(cyc)
	 ;/////////// GRAPPLING //////////////////////////
	 ;stall slot (while V is in here, CYC can have his way with V)
	 If pAnim(cyc)=99 
	  pReady(cyc)=0
	  If pGrappler(cyc)=0 Then pAnim(cyc)=0 : pReady(cyc)=1
	 EndIf
	 ;grapple lunge
	 If pAnim(cyc)=70
	  If pCarrying(cyc)>0 Or pHolding(cyc)>0 Then Drop(cyc)
	  pFrame(cyc)=pStandFrame(cyc)
	  If pAnimTim(cyc)>10 Then  pFrame(cyc)=104
	  If pAnimTim(cyc)>25 Then pFrame(cyc)=702
	  If pAnimTim(cyc)>10 And pAnimTim(cyc)<25 And pGrappling(cyc)=0 
	   If pDir(cyc)=0 Then wX#(cyc)=wX#(cyc)+0.5 Else wX#(cyc)=wX#(cyc)-0.5
	  EndIf
	  If pAnimTim(cyc)=26 
	   For v=1 To no_plays
	    facing=0
	    If pDir(cyc)=0 And wX#(cyc)=<wX#(v) Then facing=1
	    If pDir(cyc)=1 And wX#(cyc)=>wX#(v) Then facing=1
	    If wX#(cyc)>wX#(v)-50 And wX#(cyc)<wX#(v)+50 And pY#(cyc)>pY#(v)-10 And pY#(cyc)<pY#(v)+10 And cyc<>v And facing=1 And pGrappling(cyc)=0 And pGrappling(v)=0 And pGrappler(v)=0 And pAnim(v)<99 And pAnim(v)<>40 And pDown(v)=0 And AttackViable(pAnim(v))=1
	     pGrappling(cyc)=v : pGrappler(v)=cyc : pFoc(v)=cyc
	     PlaySound sShuffle : pDeadFrame(v)=370
	     pAnimTim(cyc)=0 : pAnim(cyc)=71 : pReady(cyc)=0
	     pAnimTim(v)=0 : pAnim(v)=72 : pReady(v)=0 
	     If pDir(cyc)=0 Then pDir(v)=1
	     If pDir(cyc)=1 Then pDir(v)=0
	     pY#(v)=pY#(cyc)
	    EndIf
	   Next
	  EndIf
	  If pAnimTim(cyc)>40 Then pFrame(cyc)=24
	  If pAnimTim(cyc)>55 Then pFrame(cyc)=pStandFrame(cyc)
	  If pAnimTim(cyc)=>65 Then pAnim(cyc)=0 : pReady(cyc)=1
	 EndIf
	 ;grappler
	 If pAnim(cyc)=71 
	  pLoopTim(cyc)=pLoopTim(cyc)+1
	  pFrame(cyc)=700
	  If cLeft(cyc)=1 Or cRight(cyc)=1 Or cUp(cyc)=1 Or cDown(cyc)=1 
	   If pLoopTim(cyc)>48 Then pLoopTim(cyc)=0
	   If pLoopTim(cyc)>12 Then pFrame(cyc)=701
	   If pLoopTim(cyc)>24 Then pFrame(cyc)=700
	   If pLoopTim(cyc)>36 Then pFrame(cyc)=702
	  Else
	   If pLoopTim(cyc)>pBreathe(cyc) Then pLoopTim(cyc)=0
	   If pLoopTim(cyc)>pBreathe(cyc)/2 Then pFrame(cyc)=703
	  EndIf
	  If cLeft(cyc)=1 
	   If pDir(cyc)=0 Then wX#(cyc)=wX#(cyc)-0.6 Else wX#(cyc)=wX#(cyc)-0.3
	  EndIf
	  If cRight(cyc)=1 
	   If pDir(cyc)=1 Then wX#(cyc)=wX#(cyc)+0.6 Else wX#(cyc)=wX#(cyc)+0.3
	  EndIf
	  If cUp(cyc)=1 Then pY#(cyc)=pY#(cyc)-0.3 
	  If cDown(cyc)=1 Then pY#(cyc)=pY#(cyc)+0.3 
	  ;break out!
	  chance=300-(attSkl(cyc)*2)
	  If pControl(pGrappling(cyc))>0 And optDifficulty<4 Then chance=chance/2
	  If pControl(pGrappling(cyc))=0 And optDifficulty=4 Then chance=chance/2
	  If pSpecial(pGrappling(cyc))=1 Then chance=10
	  randy=Rnd(0,chance)
	  If randy=0 And pSpecial(cyc)=0
	   If pControl(pGrappling(cyc))=0
	    randy=Rnd(0,3)
	    If randy=1 Then cPunch(pGrappling(cyc))=1
	    If randy=2 Then cKick(pGrappling(cyc))=1
	    If randy=3 Then cBig(pGrappling(cyc))=1
	   EndIf 
	   If cPunch(pGrappling(cyc))=1 Or cKick(pGrappling(cyc))=1 Or cBig(pGrappling(cyc))=1
	    pAnimTim(cyc)=0 : pAnim(cyc)=21 : pReady(cyc)=0
	    pAnimTim(pGrappling(cyc))=0 : pReady(pGrappling(cyc))=0 : PlaySound sShuffle
	    pHeat(pGrappling(cyc))=pHeat(pGrappling(cyc))+1
	   EndIf
	   If cPunch(pGrappling(cyc))=1 Then pAnim(pGrappling(cyc))=10 
	   If cKick(pGrappling(cyc))=1 Then pAnim(pGrappling(cyc))=11
	   If cBig(pGrappling(cyc))=1 Then pAnim(pGrappling(cyc))=12	
	  EndIf
	  ;lose grapple
	  If pY#(cyc)<pY#(pGrappling(cyc))-5 Or pY#(cyc)>pY#(pGrappling(cyc))+5 Or wX#(cyc)>wX#(pGrappling(cyc))+50 Or wX#(cyc)<wX#(pGrappling(cyc))-50
	    pAnimTim(cyc)=0 : pAnim(cyc)=80 : pReady(cyc)=0 : pAnim(pGrappling(cyc))=99 : pReady(pGrappling(cyc))=0
	  EndIf
	  ;get move
	  move=0
	  If pAnimTim(cyc)>10 And pControl(cyc)>0
	   If cGrab(cyc)=1 Then move=80
	   If cGrab(cyc)=1 And cLeft(cyc)=1
	    If pDir(cyc)=0 Then move=100 Else move=103
	   EndIf
	   If cGrab(cyc)=1 And cRight(cyc)=1
	    If pDir(cyc)=1 Then move=100 Else move=103
	   EndIf
	   If cGrab(cyc)=1 And cUp(cyc)=1 Then move=101
	   If cGrab(cyc)=1 And cDown(cyc)=1 Then move=102
	   If cPunch(cyc)=1 Then move=movA(cyc)
	   If cPunch(cyc)=1 And cUp(cyc)=1 Then move=movAUp(cyc)
	   If cPunch(cyc)=1 And cDown(cyc)=1 Then move=movADown(cyc)
	   If cPunch(cyc)=1 And cLeft(cyc)=1 Then move=movALeft(cyc)
	   If cPunch(cyc)=1 And cRight(cyc)=1 Then move=movARight(cyc)
	   If cKick(cyc)=1 Then move=movB(cyc)
	   If cKick(cyc)=1 And cUp(cyc)=1 Then move=movBUp(cyc)
	   If cKick(cyc)=1 And cDown(cyc)=1 Then move=movBDown(cyc)
	   If cKick(cyc)=1 And cLeft(cyc)=1 Then move=movBLeft(cyc)
	   If cKick(cyc)=1 And cRight(cyc)=1 Then move=movBRight(cyc)
	   If cPin(cyc)=1 Then move=movC(cyc)
	   If cPin(cyc)=1 And cUp(cyc)=1 Then move=movCUp(cyc)
	   If cPin(cyc)=1 And cDown(cyc)=1 Then move=movCDown(cyc)
	   If cPin(cyc)=1 And cLeft(cyc)=1 Then move=movCLeft(cyc)
	   If cPin(cyc)=1 And cRight(cyc)=1 Then move=movCRight(cyc)
	   If pSpecial(cyc)=1
	    If cPunch(cyc)=1 Or cKick(cyc)=1 Or cPin(cyc)=1 Then move=movSpec(cyc)
	    If cBig(cyc)=1 Then move=movSpec(pGrappling(cyc))
	   EndIf
	   ;testing
	   ;If KeyDown(16) Then move=271
	  EndIf
	  If pAnimTim(cyc)>10 And pControl(cyc)=0 ;CPU choice
	   randy=Rnd(0,cpuIntensity/4)
	   If randy=0 Then rando=Rnd(1,19)
	   If rando=1 Then move=100
	   If rando=2 Then move=101
	   If rando=3 Then move=102
	   If rando=4 Then move=103
	   If rando=>1 And rando=<4 And pDazeTim(pGrappling(cyc))>50 Then move=80
	   If rando=5 Then move=movA(cyc)
	   If rando=6 Then move=movAUp(cyc)
	   If rando=7 Then move=movADown(cyc)
	   If rando=8 Then move=movALeft(cyc)
	   If rando=9 Then move=movARight(cyc)
	   If rando=10 Then move=movB(cyc)
	   If rando=11 Then move=movBUp(cyc)
	   If rando=12 Then move=movBDown(cyc)
	   If rando=13 Then move=movBLeft(cyc)
	   If rando=14 Then move=movBRight(cyc)
	   If rando=15 Then move=movC(cyc)
	   If rando=16 Then move=movCUp(cyc)
	   If rando=17 Then move=movCDown(cyc)
	   If rando=18 Then move=movCLeft(cyc)
	   If rando=19 Then move=movCRight(cyc)
	   If pSpecial(cyc)=1 
	    randy=Rnd(0,10)
	    If randy=0 Then move=movSpec(pGrappling(cyc)) Else move=movSpec(cyc)
	   EndIf
	   If teams>0 And pTeam(cyc)=pTeam(pGrappling(cyc)) Then move=80
	   If pJob(pGrappling(cyc))=1 Then move=Rnd(100,103)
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
	 ;grappled
	 If pAnim(cyc)=72
	  If pCarrying(cyc)>0 Or pHolding(cyc)>0 Then Drop(cyc)
	  pReady(cyc)=0 : pTapping(cyc)=0
	  If pGrappler(cyc)>0
	   pY#(cyc)=pY#(pGrappler(cyc))
	   If pDir(cyc)=0 Then wX#(cyc)=wX#(pGrappler(cyc))-30 
	   If pDir(cyc)=1 Then wX#(cyc)=wX#(pGrappler(cyc))+30 
	  EndIf
	  pLoopTim(cyc)=pLoopTim(cyc)+1
	  pFrame(cyc)=710
	  If cLeft(pGrappler(cyc))=1 Or cRight(pGrappler(cyc))=1 Or cUp(pGrappler(cyc))=1 Or cDown(pGrappler(cyc))=1 
	   If pLoopTim(cyc)>60 Then pLoopTim(cyc)=0
	   If pLoopTim(cyc)>15 Then pFrame(cyc)=711
	   If pLoopTim(cyc)>30 Then pFrame(cyc)=710
	   If pLoopTim(cyc)>45 Then pFrame(cyc)=712
	  Else
	   If pLoopTim(cyc)>pBreathe(cyc) Then pLoopTim(cyc)=0
	   If pLoopTim(cyc)>pBreathe(cyc)/2 Then pFrame(cyc)=713
	  EndIf
	  If pGrappler(cyc)=0 Then pAnim(cyc)=0 : pReady(cyc)=1
	 EndIf
	 ;standing grapple breaker
	 If pAnim(cyc)=80
	  v=pGrappling(cyc)
	  pFrame(cyc)=60 : pFrame(v)=pSellFrameB(v)
	  If pAnimTim(cyc)=2 Then PlaySound sShuffle
	  If pAnimTim(cyc)=>20
	   pAnim(cyc)=0 : pReady(cyc)=1
	   pAnim(pGrappling(cyc))=0 : pReady(pGrappling(cyc))=1
	   pGrappler(pGrappling(cyc))=0 : pGrappling(cyc)=0
	  EndIf
	 EndIf
	 ;mmmmmmmmmmmmmmm MOVES mmmmmmmmmmmmmmmmmmmmmmmmmmmmmm
.Moves	 
	 ;------------ THROW BEHIND ---------------------------
	 If pAnim(cyc)=100
	  v=pGrappling(cyc) : pReady(cyc)=0 : pZ(cyc)=pInitZ(cyc)
	  pFrame(cyc)=700 : wX#(cyc)=pInitX#(cyc) : pY#(cyc)=pInitY#(cyc) : pDir(cyc)=pInitDir(cyc)
	  pFrame(v)=710 : wX#(v)=pInitX#(v) : pY#(v)=pInitY#(v) : pDir(v)=pInitDir(v)
	  If pAnimTim(cyc)>10 ;frame 1
	   pFrame(cyc)=201 : pY#(cyc)=pInitY#(cyc)-1 : pZ(cyc)=pInitZ(cyc)
	   pFrame(v)=312 : pY#(v)=pInitY#(cyc)+2 : pZ(v)=pInitZ(cyc)+1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-8 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-24 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)+8 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+24 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>25 ;frame 2
	   pFrame(cyc)=20 : pY#(cyc)=pInitY#(cyc)-1 : pZ(cyc)=pInitZ(cyc)
	   pFrame(v)=360 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-13 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-49 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)+13 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+49 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=25 And pGrappling(cyc)>0 ;impact and throw outs
	   If pInitDir(cyc)=0 And wX#(cyc)=>-215 And wX#(cyc)=<-190 And pY#(v)=>175 And pY#(v)<290 And optCage=0
	    pAnim(cyc)=0 : pReady(cyc)=1 : pY#(cyc)=pInitY#(cyc)
		pAnimTim(v)=0 : pAnim(v)=335 : pReady(v)=0
		pDazed(v)=1 : pDazeTim(v)=Rnd(50,250)
		pGrappler(v)=0 : pGrappling(cyc)=0
	   EndIf
	   If pInitDir(cyc)=0 And wX#(cyc)=>300 And wX#(cyc)=<325 And pY#(v)<350 And pY#(v)=>215 And optCage=0
	    pAnim(cyc)=0 : pReady(cyc)=1 : pY#(cyc)=pInitY#(cyc)
		pAnimTim(v)=0 : pAnim(v)=332 : pReady(v)=0
		pDazed(v)=1 : pDazeTim(v)=Rnd(50,250)
		pGrappler(v)=0 : pGrappling(cyc)=0
	   EndIf
	   If pInitDir(cyc)=1 And wX#(cyc)=<215 And wX#(cyc)=>190 And pY#(v)=>175 And pY#(v)<290 And optCage=0
	    pAnim(cyc)=0 : pReady(cyc)=1 : pY#(cyc)=pInitY#(cyc)
		pAnimTim(v)=0 : pAnim(v)=333 : pReady(v)=0
		pDazed(v)=1 : pDazeTim(v)=Rnd(50,250)
		pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-1
	   EndIf
	   If pInitDir(cyc)=1 And wX#(cyc)=<-300 And wX#(cyc)=>-325 And pY#(v)<350 And pY#(v)=>215 And optCage=0
	    pAnim(cyc)=0 : pReady(cyc)=1 : pY#(cyc)=pInitY#(cyc)
		pAnimTim(v)=0 : pAnim(v)=334 : pReady(v)=0
		pDazed(v)=1 : pDazeTim(v)=Rnd(50,250)
		pGrappler(v)=0 : pGrappling(cyc)=0
	   EndIf
	   If pAnim(cyc)<>0
	    PlaySound sFall : MoveSmash(v,pInitY#(cyc))
	    pHP(v)=0 : pHealth(v)=pHealth(v)-2 : pDown(v)=1 : pDT(v)=(200-pHealth(v))+0
	    pHeat(cyc)=pHeat(cyc)+2 : pHeat(v)=pHeat(v)-1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>37 ;frame 3
	   pFrame(cyc)=23 : pY#(cyc)=pInitY#(cyc)-1 : pZ(cyc)=pInitZ(cyc)
	   pFrame(v)=372 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-13 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-65 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)+13 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+65 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>47 ;leave 
	   pAnim(cyc)=0 : pReady(cyc)=1 : pY#(cyc)=pInitY#(cyc)
	   pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf
	 ;------------ THROW UP ---------------------------
	 If pAnim(cyc)=101
	  v=pGrappling(cyc) : pReady(cyc)=0 : pZ(cyc)=pInitZ(cyc)
	  pFrame(cyc)=700 : wX#(cyc)=pInitX#(cyc) : pY#(cyc)=pInitY#(cyc) : pDir(cyc)=pInitDir(cyc)
	  pFrame(v)=710 : wX#(v)=pInitX#(v) : pY#(v)=pInitY#(v) : pDir(v)=pInitDir(v)
	  If pAnimTim(cyc)>10 ;frame 1
	   pFrame(cyc)=40 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=124 : pY#(v)=pInitY#(cyc)-12 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-2 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+16 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+2 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-16 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>25 ;frame 2
	   pFrame(cyc)=43 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+2
	   pFrame(v)=151 : pY#(v)=pInitY#(cyc)+18 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-2 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+17 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+2 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-17 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=25 And pGrappling(cyc)>0 ;impact
	   If wX#(v)=>-200 And wX#(v)=<200 And pY#(v)=<415 And pY#(v)>390 And optCage=0
	    pAnim(cyc)=0 : pReady(cyc)=1 : pY#(cyc)=pInitY#(cyc)
		pAnimTim(v)=0 : pAnim(v)=330 : pReady(v)=0
		pDazed(v)=1 : pDazeTim(v)=Rnd(50,250)
		pGrappler(v)=0 : pGrappling(cyc)=0
	   Else
	    PlaySound sFall : MoveSmash(v,pInitY#(cyc)-16)
	    pHP(v)=0 : pHealth(v)=pHealth(v)-2 : pDown(v)=1 : pDT(v)=(200-pHealth(v))+0
	    pHeat(cyc)=pHeat(cyc)+2 : pHeat(v)=pHeat(v)-1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>37 ;frame 3
	   pFrame(cyc)=1 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=261 : pY#(v)=pInitY#(cyc)+35 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+5 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+20 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-5 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-20 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>47 ;leave 
	   pAnim(cyc)=0 : pReady(cyc)=1 : pY#(cyc)=pInitY#(cyc)
	   pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)-16
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf
	 ;------------ THROW DOWN ---------------------------
	 If pAnim(cyc)=102
	  v=pGrappling(cyc) : pReady(cyc)=0 : pZ(cyc)=pInitZ(cyc)
	  pFrame(cyc)=700 : wX#(cyc)=pInitX#(cyc) : pY#(cyc)=pInitY#(cyc) : pDir(cyc)=pInitDir(cyc)
	  pFrame(v)=710 : wX#(v)=pInitX#(v) : pY#(v)=pInitY#(v) : pDir(v)=pInitDir(v)
	  If pAnimTim(cyc)>10 ;frame 1
	   pFrame(cyc)=20 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)
	   pFrame(v)=350 : pY#(v)=pInitY#(cyc)+9 : pZ(v)=pInitZ(cyc)+1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+5 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+16 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-5 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-16 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>25 ;frame 2
	   pFrame(cyc)=21 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)
	   pFrame(v)=360 : pY#(v)=pInitY#(cyc)+16 : pZ(v)=pInitZ(cyc)+1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+5 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+16 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-5 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-16 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=25 And pGrappling(cyc)>0 ;impact
	   If wX#(v)=>-200 And wX#(v)=<200 And pY#(v)<320 And pY#(v)=>310 And optCage=0
	    pAnim(cyc)=0 : pReady(cyc)=1 : pY#(cyc)=pInitY#(cyc)
		pAnimTim(v)=0 : pAnim(v)=331 : pReady(v)=0
		pGrappler(v)=0 : pGrappling(cyc)=0
		pDazed(v)=1 : pDazeTim(v)=Rnd(50,250)
	   Else
	    PlaySound sFall : MoveSmash(v,pInitY#(cyc)+16)
	    pHP(v)=0 : pHealth(v)=pHealth(v)-2 : pDown(v)=1 : pDT(v)=(200-pHealth(v))+0
	    pHeat(cyc)=pHeat(cyc)+2 : pHeat(v)=pHeat(v)-1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>37 ;frame 3
	   pFrame(cyc)=20 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)
	   pFrame(v)=372 : pY#(v)=pInitY#(cyc)+18 : pZ(v)=pInitZ(cyc)+1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+5 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+35 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-5 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-35 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>47 ;leave 
	   pAnim(cyc)=0 : pReady(cyc)=1 : pY#(cyc)=pInitY#(cyc)
	   pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)+16
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf
	 ;------------ THROW FORWARD ---------------------------
	 If pAnim(cyc)=103
	  v=pGrappling(cyc) : pReady(cyc)=0 : pZ(cyc)=pInitZ(cyc)
	  pFrame(cyc)=700 : wX#(cyc)=pInitX#(cyc) : pY#(cyc)=pInitY#(cyc) : pDir(cyc)=pInitDir(cyc)
	  pFrame(v)=710 : wX#(v)=pInitX#(v) : pY#(v)=pInitY#(v) : pDir(v)=pInitDir(v)
	  If pAnimTim(cyc)>10 ;frame 1
	   pFrame(cyc)=201 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)
	   pFrame(v)=311 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+10 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+27 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-10 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-27 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>25 ;frame 2
	   pFrame(cyc)=22 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)
	   pFrame(v)=360 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+25 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+47 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-25 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-47 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=25 And pGrappling(cyc)>0 ;impact and throw outs
	   If pInitDir(cyc)=1 And wX#(v)=>-215 And wX#(v)=<-190 And pY#(v)=>175 And pY#(v)<290 And optCage=0
	    pAnim(cyc)=0 : pReady(cyc)=1 : pY#(cyc)=pInitY#(cyc)
		pAnimTim(v)=0 : pAnim(v)=335 : pReady(v)=0
		pDazed(v)=1 : pDazeTim(v)=Rnd(50,250)
		pGrappler(v)=0 : pGrappling(cyc)=0
	   EndIf
	   If pInitDir(cyc)=1 And wX#(v)=>300 And wX#(v)=<325 And pY#(v)<350 And pY#(v)=>215 And optCage=0
	    pAnim(cyc)=0 : pReady(cyc)=1 : pY#(cyc)=pInitY#(cyc)
		pAnimTim(v)=0 : pAnim(v)=332 : pReady(v)=0
		pDazed(v)=1 : pDazeTim(v)=Rnd(50,250)
		pGrappler(v)=0 : pGrappling(cyc)=0
	   EndIf
	   If pInitDir(cyc)=0 And wX#(v)=<215 And wX#(v)=>190 And pY#(v)=>175 And pY#(v)<290 And optCage=0
	    pAnim(cyc)=0 : pReady(cyc)=1 : pY#(cyc)=pInitY#(cyc)
		pAnimTim(v)=0 : pAnim(v)=333 : pReady(v)=0
		pDazed(v)=1 : pDazeTim(v)=Rnd(50,250)
		pGrappler(v)=0 : pGrappling(cyc)=0
	   EndIf
	   If pInitDir(cyc)=0 And wX#(v)=<-300 And wX#(v)=>-325 And pY#(v)<350 And pY#(v)=>215 And optCage=0
	    pAnim(cyc)=0 : pReady(cyc)=1 : pY#(cyc)=pInitY#(cyc)
		pAnimTim(v)=0 : pAnim(v)=334 : pReady(v)=0
		pDazed(v)=1 : pDazeTim(v)=Rnd(50,250)
		pGrappler(v)=0 : pGrappling(cyc)=0
	   EndIf
	   If pAnim(cyc)<>0
	    PlaySound sFall : MoveSmash(v,pInitY#(cyc))
	    pHP(v)=0 : pHealth(v)=pHealth(v)-2 : pDown(v)=1 : pDT(v)=(200-pHealth(v))+0
	    pHeat(cyc)=pHeat(cyc)+2 : pHeat(v)=pHeat(v)-1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>37 ;frame 3
	   pFrame(cyc)=20 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)
	   pFrame(v)=372 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+25 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+68 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-25 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-68 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>47 ;leave 
	   pAnim(cyc)=0 : pReady(cyc)=1 : pY#(cyc)=pInitY#(cyc)
	   pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf
	 ;------------ BODY SLAM ---------------------------
	 If pAnim(cyc)=104
	  v=pGrappling(cyc) : pReady(cyc)=0 : pZ(cyc)=pInitZ(cyc)
	  pFrame(cyc)=700 : wX#(cyc)=pInitX#(cyc) : pY#(cyc)=pInitY#(cyc) : pDir(cyc)=pInitDir(cyc)
	  pFrame(v)=710 : wX#(v)=pInitX#(v) : pY#(v)=pInitY#(v) : pDir(v)=pInitDir(v)
	  If pAnimTim(cyc)>10 ;frame 1
	   pFrame(cyc)=726 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)
	   pFrame(v)=758 : pY#(v)=pInitY#(cyc)+3 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+36 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-36 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>25 ;frame 2
	   pFrame(cyc)=728 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)
	   pFrame(v)=889 : pY#(v)=pInitY#(cyc)-77 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+7 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-7 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>25 And pAnimTim(cyc)<40 ;change dir
	   If cLeft(cyc)=1 Then pInitDir(cyc)=1
	   If cRight(cyc)=1 Then pInitDir(cyc)=0
	  EndIf
	  randy=Rnd(0,attStr(cyc)/5) ;fuck up
	  If pAnimTim(cyc)=45 And randy=0 
	   pHP(cyc)=0 : pHP(v)=0 : pY#(cyc)=Rnd(pInitY#(cyc),pInitY#(cyc)+5) : pY#(v)=Rnd(pInitY#(cyc)-10,pInitY#(cyc))
	   pDir(cyc)=Rnd(0,1) : pDir(v)=Rnd(0,1) : Pop(v,Rnd(2,5),Rnd(0.1,Float(attPop(v))/100)) : pAnimTim(cyc)=0 
	  EndIf
	  If pAnimTim(cyc)>40 ;frame 3
	   pFrame(cyc)=726 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=890 : pY#(v)=pInitY#(cyc)-64 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+34 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-34 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>50 ;frame 4
	   pFrame(cyc)=727 : pY#(cyc)=pInitY#(cyc)-2 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=856 : pY#(v)=pInitY#(cyc)-12 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+5 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+62 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-5 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-62 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=50 And pGrappling(cyc)>0 ;impact
	   PlaySound sFall : MoveSmash(v,pInitY#(cyc))
	   pHP(v)=0 : pHealth(v)=pHealth(v)-3 : pDown(v)=1 : pDT(v)=((200-pHealth(v))*2)+10
	   pHeat(cyc)=pHeat(cyc)+4 : pHeat(v)=pHeat(v)-2 : Pop(cyc,Rnd(2,5),Rnd(0.1,Float(attPop(cyc))/100)) 
	  EndIf
	  If pAnimTim(cyc)>60 ;frame 5
	   pFrame(cyc)=727 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=836 : pY#(v)=pInitY#(cyc)+14 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+8 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+69 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-8 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-69 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>75 ;leave 
	   pFrame(cyc)=724 : pAnim(cyc)=0 : pAnimTim(cyc)=0 : pReady(cyc)=1 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=370 : pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf
	 ;------------ FALLING BODY SLAM ---------------------------
	 If pAnim(cyc)=105
	  v=pGrappling(cyc) : pReady(cyc)=0 : pZ(cyc)=pInitZ(cyc)
	  pFrame(cyc)=700 : wX#(cyc)=pInitX#(cyc) : pY#(cyc)=pInitY#(cyc) : pDir(cyc)=pInitDir(cyc)
	  pFrame(v)=710 : wX#(v)=pInitX#(v) : pY#(v)=pInitY#(v) : pDir(v)=pInitDir(v)
	  If pAnimTim(cyc)>10 ;frame 1
	   pFrame(cyc)=726 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)
	   pFrame(v)=758 : pY#(v)=pInitY#(cyc)+3 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+36 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-36 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>25 ;frame 2
	   pFrame(cyc)=728 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)
	   pFrame(v)=889 : pY#(v)=pInitY#(cyc)-77 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+7 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-7 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>45 ;frame 3
	   pFrame(cyc)=876 : pY#(cyc)=pInitY#(cyc)-34 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=834 : pY#(v)=pInitY#(cyc)-30 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+23 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+58 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-23 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-58 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=>25 And pAnimTim(cyc)<45  ;change dir
	   If cLeft(cyc)=1 Then pInitDir(cyc)=1
	   If cRight(cyc)=1 Then pInitDir(cyc)=0
	  EndIf
	  randy=Rnd(0,attStr(cyc)/10) ;fuck up
	  If pAnimTim(cyc)=45 And randy=0 
	   pHP(cyc)=0 : pHP(v)=0 : pY#(cyc)=Rnd(pInitY#(cyc),pInitY#(cyc)+5) : pY#(v)=Rnd(pInitY#(cyc)-10,pInitY#(cyc))
	   pDir(cyc)=Rnd(0,1) : pDir(v)=Rnd(0,1) : Pop(v,Rnd(2,5),Rnd(0.1,Float(attPop(v))/100)) : pAnimTim(cyc)=0 
	  EndIf
	  If pAnimTim(cyc)>55 ;frame 4
	   pFrame(cyc)=876 : pY#(cyc)=pInitY#(cyc)-1 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=833 : pY#(v)=pInitY#(cyc)+5 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+31 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+65 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-31 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-65 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=55 And pGrappling(cyc)>0 ;impact
	   PlaySound sFall : PlaySound sPain(2) : MoveSmash(v,pInitY#(cyc))
	   pHP(v)=0 : pHealth(v)=pHealth(v)-5 : pDown(v)=1 : pDT(v)=((200-pHealth(v))*2)+70
	   pHeat(cyc)=pHeat(cyc)+6 : pHeat(v)=pHeat(v)-4 : Pop(cyc,Rnd(2,5),Rnd(0.1,Float(attPop(cyc))/100)) 
	   If pSpecial(cyc)=1 Then pHealth(v)=pHealth(v)-5 : pDT(v)=pDT(v)+(200-pHealth(v)) : pSpecialTim(cyc)=pSpecialTim(cyc)-300
	  EndIf
	  If pAnimTim(cyc)>65 ;frame 5
	   pFrame(cyc)=875 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=829 : pY#(v)=pInitY#(cyc)+16 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+25 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+65 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-25 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-65 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>85 ;leave 
	   pAnim(cyc)=27 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pY#(cyc)=pInitY#(cyc)
	   pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf
	 ;------------ SHOULDER BREAKER ---------------------------
	 If pAnim(cyc)=106
	  v=pGrappling(cyc) : pReady(cyc)=0 : pZ(cyc)=pInitZ(cyc)
	  pFrame(cyc)=700 : wX#(cyc)=pInitX#(cyc) : pY#(cyc)=pInitY#(cyc) : pDir(cyc)=pInitDir(cyc)
	  pFrame(v)=710 : wX#(v)=pInitX#(v) : pY#(v)=pInitY#(v) : pDir(v)=pInitDir(v)
	  If pAnimTim(cyc)>10 ;frame 1
	   pFrame(cyc)=726 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)
	   pFrame(v)=758 : pY#(v)=pInitY#(cyc)+3 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+36 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-36 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>25 ;frame 2
	   pFrame(cyc)=728 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)
	   pFrame(v)=889 : pY#(v)=pInitY#(cyc)-77 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+7 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-7 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>45 ;frame 3
	   pFrame(cyc)=746 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=889 : pY#(v)=pInitY#(cyc)-80 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+7 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+8 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-7 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-8 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=>25 And pAnimTim(cyc)<45  ;change dir
	   If cLeft(cyc)=1 Then pInitDir(cyc)=1
	   If cRight(cyc)=1 Then pInitDir(cyc)=0
	  EndIf
	  randy=Rnd(0,attSkl(cyc)/20) ;fuck up
	  If pAnimTim(cyc)=45 And randy=0 
	   pHP(cyc)=0 : pHP(v)=0 : pY#(cyc)=Rnd(pInitY#(cyc),pInitY#(cyc)+5) : pY#(v)=Rnd(pInitY#(cyc)-10,pInitY#(cyc))
	   pDir(cyc)=Rnd(0,1) : pDir(v)=Rnd(0,1) : Pop(v,Rnd(2,5),Rnd(0.1,Float(attPop(v))/100)) : pAnimTim(cyc)=0 
	  EndIf
	  If pAnimTim(cyc)>60 ;frame 4
	   pFrame(cyc)=788 : pY#(cyc)=pInitY#(cyc)+20 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=902 : pY#(v)=pInitY#(cyc)-37 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+28 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+42 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-28 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-42 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=60 And pGrappling(cyc)>0 ;impact
	   PlaySound sImpact : PlaySound sPain(2)
	   pHP(v)=0 : pHealth(v)=pHealth(v)-5 : pDown(v)=1 : pDT(v)=((200-pHealth(v))*2)+90
	   pHeat(cyc)=pHeat(cyc)+7 : pHeat(v)=pHeat(v)-5 : Pop(cyc,Rnd(2,5),Rnd(0.1,Float(attPop(cyc))/100)) 
	   If pSpecial(cyc)=1 Then pHealth(v)=pHealth(v)-5 : pDT(v)=pDT(v)+(200-pHealth(v)) : pSpecialTim(cyc)=pSpecialTim(cyc)-300
	  EndIf
	  If pAnimTim(cyc)>85 ;frame 5
	   pFrame(cyc)=876 : pY#(cyc)=pInitY#(cyc)-1 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=833 : pY#(v)=pInitY#(cyc)+5 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+34 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+68 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-34 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-68 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=85 And pGrappling(cyc)>0 ;impact
	   PlaySound sFall : MoveSmash(v,pInitY#(cyc))
	  EndIf
	  If pAnimTim(cyc)>100 ;frame 6
	   pFrame(cyc)=875 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=829 : pY#(v)=pInitY#(cyc)+16 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+30 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+70 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-30 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-70 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>115 ;leave 
	   pAnim(cyc)=27 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pY#(cyc)=pInitY#(cyc)
	   pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf
	 ;------------ VERTICAL SUPLEX ---------------------------
	 If pAnim(cyc)=107
	  v=pGrappling(cyc) : pReady(cyc)=0 : pZ(cyc)=pInitZ(cyc)
	  pFrame(cyc)=700 : wX#(cyc)=pInitX#(cyc) : pY#(cyc)=pInitY#(cyc) : pDir(cyc)=pInitDir(cyc)
	  pFrame(v)=710 : wX#(v)=pInitX#(v) : pY#(v)=pInitY#(v) : pDir(v)=pInitDir(v)
	  If pAnimTim(cyc)>10 ;frame 1
	   pFrame(cyc)=725 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=727 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+43 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-43 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>20 ;frame 2
	   pFrame(cyc)=727 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=724 : pY#(v)=pInitY#(cyc)+3 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+41 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-41 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>35 ;frame 3
	   pFrame(cyc)=728 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=888 : pY#(v)=pInitY#(cyc)-95 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+2 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-2 : pDir(v)=0
	   EndIf
	  EndIf
	  randy=Rnd(0,attSkl(cyc)/20) ;fuck up
	  If pAnimTim(cyc)=50 And randy=0 
	   pHP(cyc)=0 : pHP(v)=0 : pY#(cyc)=Rnd(pInitY#(cyc),pInitY#(cyc)+5) : pY#(v)=Rnd(pInitY#(cyc)-10,pInitY#(cyc))
	   pDir(cyc)=Rnd(0,1) : pDir(v)=Rnd(0,1) : Pop(v,Rnd(2,5),Rnd(0.1,Float(attPop(v))/100)) : pAnimTim(cyc)=0 
	  EndIf
	  If pAnimTim(cyc)>50 ;frame 4
	   pFrame(cyc)=731 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=894 : pY#(v)=pInitY#(cyc)-92 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-11 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+11 : pDir(v)=0
	   EndIf
	  EndIf	
	  If pAnimTim(cyc)=>35 And pAnimTim(cyc)<70  ;change dir
	   If cLeft(cyc)=1 Then pInitDir(cyc)=0
	   If cRight(cyc)=1 Then pInitDir(cyc)=1
	  EndIf	
	  If pAnimTim(cyc)>70 ;frame 5
	   pFrame(cyc)=747 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=905 : pY#(v)=pInitY#(cyc)-85 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-3 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-42 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+3 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+42 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>85 ;frame 6
	   pFrame(cyc)=764 : pY#(cyc)=pInitY#(cyc)+12 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=904 : pY#(v)=pInitY#(cyc)-64 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-24 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-69 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+24 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+69 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>95 ;frame 7
	   pFrame(cyc)=843 : pY#(cyc)=pInitY#(cyc)-22 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=833 : pY#(v)=pInitY#(cyc)-24 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-39 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-103 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+39 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+103 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=105 And pGrappling(cyc)>0 ;impact
	   PlaySound sFall : PlaySound sPain(2)
	   pHP(v)=0 : pHealth(v)=pHealth(v)-5 : pDown(v)=1 : pDT(v)=((200-pHealth(v))*2)+80 : MoveSmash(v,pInitY#(cyc))
	   pHeat(cyc)=pHeat(cyc)+7 : pHeat(v)=pHeat(v)-5 : Pop(cyc,Rnd(2,5),Rnd(0.1,Float(attPop(cyc))/100)) 
	  EndIf
	  If pAnimTim(cyc)>105 ;frame 8
	   pFrame(cyc)=822 : pY#(cyc)=pInitY#(cyc)+16 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=822 : pY#(v)=pInitY#(cyc)+16 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-52 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-118 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+52 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+118 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>115 ;leave 
	   pFrame(cyc)=370 : pAnim(cyc)=26 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=372 : pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf
	 ;------------ SNAP SUPLEX ---------------------------
	 If pAnim(cyc)=108
	  v=pGrappling(cyc) : pReady(cyc)=0 : pZ(cyc)=pInitZ(cyc)
	  pFrame(cyc)=700 : wX#(cyc)=pInitX#(cyc) : pY#(cyc)=pInitY#(cyc) : pDir(cyc)=pInitDir(cyc)
	  pFrame(v)=710 : wX#(v)=pInitX#(v) : pY#(v)=pInitY#(v) : pDir(v)=pInitDir(v)
	  If pAnimTim(cyc)>10 ;frame 1
	   pFrame(cyc)=725 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=727 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+43 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-43 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>20 ;frame 2
	   pFrame(cyc)=727 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=724 : pY#(v)=pInitY#(cyc)+3 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+41 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-41 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>30 ;frame 3
	   pFrame(cyc)=728 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=888 : pY#(v)=pInitY#(cyc)-95 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+2 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-2 : pDir(v)=0
	   EndIf
	  EndIf
	  randy=Rnd(0,attSkl(cyc)/20) ;fuck up
	  If pAnimTim(cyc)=40 And randy=0 
	   pHP(cyc)=0 : pHP(v)=0 : pY#(cyc)=Rnd(pInitY#(cyc),pInitY#(cyc)+5) : pY#(v)=Rnd(pInitY#(cyc)-10,pInitY#(cyc))
	   pDir(cyc)=Rnd(0,1) : pDir(v)=Rnd(0,1) : Pop(v,Rnd(2,5),Rnd(0.1,Float(attPop(v))/100)) : pAnimTim(cyc)=0 
	  EndIf		
	  If pAnimTim(cyc)>40 ;frame 6
	   pFrame(cyc)=764 : pY#(cyc)=pInitY#(cyc)+12 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=904 : pY#(v)=pInitY#(cyc)-64 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-24 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-69 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+24 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+69 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>50 ;frame 7
	   pFrame(cyc)=843 : pY#(cyc)=pInitY#(cyc)-22 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=833 : pY#(v)=pInitY#(cyc)-24 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-39 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-103 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+39 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+103 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=60 And pGrappling(cyc)>0 ;impact
	   PlaySound sFall : PlaySound sPain(2)
	   pHP(v)=0 : pHealth(v)=pHealth(v)-6 : pDown(v)=1 : pDT(v)=((200-pHealth(v))*2)+80 : MoveSmash(v,pInitY#(cyc))
	   pHeat(cyc)=pHeat(cyc)+5 : pHeat(v)=pHeat(v)-5 : Pop(cyc,Rnd(2,5),Rnd(0.1,Float(attPop(cyc))/100)) 
	  EndIf
	  If pAnimTim(cyc)>60 ;frame 8
	   pFrame(cyc)=822 : pY#(cyc)=pInitY#(cyc)+16 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=822 : pY#(v)=pInitY#(cyc)+16 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-52 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-118 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+52 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+118 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>70 ;leave 
	   pFrame(cyc)=370 : pAnim(cyc)=26 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=372 : pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf
	 ;------------ BRAINBUSTER ---------------------------
	 If pAnim(cyc)=109
	  v=pGrappling(cyc) : pReady(cyc)=0 : pZ(cyc)=pInitZ(cyc)
	  pFrame(cyc)=700 : wX#(cyc)=pInitX#(cyc) : pY#(cyc)=pInitY#(cyc) : pDir(cyc)=pInitDir(cyc)
	  pFrame(v)=710 : wX#(v)=pInitX#(v) : pY#(v)=pInitY#(v) : pDir(v)=pInitDir(v)
	  If pAnimTim(cyc)>10 ;frame 1
	   pFrame(cyc)=725 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=727 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+43 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-43 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>20 ;frame 2
	   pFrame(cyc)=727 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=724 : pY#(v)=pInitY#(cyc)+3 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+41 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-41 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>35 ;frame 3
	   pFrame(cyc)=728 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=888 : pY#(v)=pInitY#(cyc)-95 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+2 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-2 : pDir(v)=0
	   EndIf
	  EndIf
	  randy=Rnd(0,attSkl(cyc)/20) ;fuck up
	  If pAnimTim(cyc)=50 And randy=0 
	   pHP(cyc)=0 : pHP(v)=0 : pY#(cyc)=Rnd(pInitY#(cyc),pInitY#(cyc)+5) : pY#(v)=Rnd(pInitY#(cyc)-10,pInitY#(cyc))
	   pDir(cyc)=Rnd(0,1) : pDir(v)=Rnd(0,1) : Pop(v,Rnd(2,5),Rnd(0.1,Float(attPop(v))/100)) : pAnimTim(cyc)=0 
	  EndIf
	  If pAnimTim(cyc)>50 ;frame 4
	   pFrame(cyc)=731 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=894 : pY#(v)=pInitY#(cyc)-92 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-11 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+11 : pDir(v)=0
	   EndIf
	  EndIf	
	  If pAnimTim(cyc)=>35 And pAnimTim(cyc)<70  ;change dir
	   If cLeft(cyc)=1 Then pInitDir(cyc)=0
	   If cRight(cyc)=1 Then pInitDir(cyc)=1
	  EndIf	
	  If pAnimTim(cyc)>70 ;frame 5
	   pFrame(cyc)=747 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=905 : pY#(v)=pInitY#(cyc)-85 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-3 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-42 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+3 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+42 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>85 ;frame 6
	   pFrame(cyc)=764 : pY#(cyc)=pInitY#(cyc)+12 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=904 : pY#(v)=pInitY#(cyc)-64 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-24 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-69 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+24 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+69 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>95 ;frame 7
	   pFrame(cyc)=840 : pY#(cyc)=pInitY#(cyc)-22 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=905 : pY#(v)=pInitY#(cyc)-61 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-52 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-75 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+52 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+75 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=105 And pGrappling(cyc)>0 ;impact
	   PlaySound sFall : PlaySound sPain(2) : PlaySound sHit(1)
	   pHP(v)=0 : pHealth(v)=pHealth(v)-9 : pDown(v)=1 : pDT(v)=((200-pHealth(v))*2)+100 : MoveSmash(v,pInitY#(cyc))
	   pHeat(cyc)=pHeat(cyc)+7 : pHeat(v)=pHeat(v)-5 : Pop(cyc,Rnd(2,5),Rnd(0.1,Float(attPop(cyc))/100)) : pDeadFrame(v)=375 
	   If pSpecial(cyc)=1 Then pHealth(v)=pHealth(v)-5 : pDT(v)=pDT(v)+(200-pHealth(v)) : pSpecialTim(cyc)=pSpecialTim(cyc)-300
	  EndIf
	  If pAnimTim(cyc)>105 ;frame 8
	   pFrame(cyc)=833 : pY#(cyc)=pInitY#(cyc)+6 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=905 : pY#(v)=pInitY#(cyc)-5 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-54 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-107 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+54 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+107 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>125 ;leave 
	   pFrame(cyc)=370 : pAnim(cyc)=26 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=372 : pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf
	 ;------------ SUPLEX DROP ---------------------------
	 If pAnim(cyc)=110
	  v=pGrappling(cyc) : pReady(cyc)=0 : pZ(cyc)=pInitZ(cyc)
	  pFrame(cyc)=700 : wX#(cyc)=pInitX#(cyc) : pY#(cyc)=pInitY#(cyc) : pDir(cyc)=pInitDir(cyc)
	  pFrame(v)=710 : wX#(v)=pInitX#(v) : pY#(v)=pInitY#(v) : pDir(v)=pInitDir(v)
	  If pAnimTim(cyc)>10 ;frame 1
	   pFrame(cyc)=725 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=727 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+43 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-43 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>20 ;frame 2
	   pFrame(cyc)=727 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=724 : pY#(v)=pInitY#(cyc)+3 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+41 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-41 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>35 ;frame 3
	   pFrame(cyc)=728 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=888 : pY#(v)=pInitY#(cyc)-95 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+2 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-2 : pDir(v)=0
	   EndIf
	  EndIf
	  randy=Rnd(0,attSkl(cyc)/20) ;fuck up
	  If pAnimTim(cyc)=50 And randy=0 
	   pHP(cyc)=0 : pHP(v)=0 : pY#(cyc)=Rnd(pInitY#(cyc),pInitY#(cyc)+5) : pY#(v)=Rnd(pInitY#(cyc)-10,pInitY#(cyc))
	   pDir(cyc)=Rnd(0,1) : pDir(v)=Rnd(0,1) : Pop(v,Rnd(2,5),Rnd(0.1,Float(attPop(v))/100)) : pAnimTim(cyc)=0 
	  EndIf
	  If pAnimTim(cyc)>50 ;frame 4
	   pFrame(cyc)=731 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=894 : pY#(v)=pInitY#(cyc)-92 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-11 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+11 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=>50 And pAnimTim(cyc)<70  ;change dir
	   If cLeft(cyc)=1 Then pInitDir(cyc)=1
	   If cRight(cyc)=1 Then pInitDir(cyc)=0
	  EndIf		
	  If pAnimTim(cyc)>70 ;frame 5
	   pFrame(cyc)=728 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=888 : pY#(v)=pInitY#(cyc)-95 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+2 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-2 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>80 ;frame 6
	   pFrame(cyc)=875 : pY#(cyc)=pInitY#(cyc)-35 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=885 : pY#(v)=pInitY#(cyc)-28 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+14 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+67 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-14 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-67 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=90 And pGrappling(cyc)>0 ;impact
	   PlaySound sFall : PlaySound sPain(2) : PlaySound sHit(1)
	   pHP(v)=0 : pHealth(v)=pHealth(v)-6 : pDown(v)=1 : pDT(v)=((200-pHealth(v))*2)+90 : MoveSmash(v,pInitY#(cyc))
	   pHeat(cyc)=pHeat(cyc)+7 : pHeat(v)=pHeat(v)-5 : Pop(cyc,Rnd(2,5),Rnd(0.1,Float(attPop(cyc))/100)) : Blade(v,20) : pDeadFrame(v)=375
	  EndIf
	  If pAnimTim(cyc)>90 ;frame 7
	   pFrame(cyc)=862 : pY#(cyc)=pInitY#(cyc)+14 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=866 : pY#(v)=pInitY#(cyc)+16 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+30 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+87 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-30 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-87 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>110 ;leave 
	   pFrame(cyc)=402 : pAnim(cyc)=27 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=372 : pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   If pInitDir(cyc)=0 Then pDir(v)=0 Else pDir(v)=1
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf
	 ;------------ BELLY TO BELLY SUPLEX ---------------------------
	 If pAnim(cyc)=111
	  v=pGrappling(cyc) : pReady(cyc)=0 : pZ(cyc)=pInitZ(cyc)
	  pFrame(cyc)=700 : wX#(cyc)=pInitX#(cyc) : pY#(cyc)=pInitY#(cyc) : pDir(cyc)=pInitDir(cyc)
	  pFrame(v)=710 : wX#(v)=pInitX#(v) : pY#(v)=pInitY#(v) : pDir(v)=pInitDir(v)
	  If pAnimTim(cyc)>10 ;frame 1
	   pFrame(cyc)=720 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=732 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+14 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-14 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=>10 And pAnimTim(cyc)<40  ;change dir
	   If cLeft(cyc)=1 Then pInitDir(cyc)=0
	   If cRight(cyc)=1 Then pInitDir(cyc)=1
	  EndIf
	  If pAnimTim(cyc)>25 ;frame 2
	   pFrame(cyc)=755 : pY#(cyc)=pInitY#(cyc)+21 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=783 : pY#(v)=pInitY#(cyc)+8 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-10 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+7 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+10 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-7 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>40 ;frame 3
	   pFrame(cyc)=729 : pY#(cyc)=pInitY#(cyc)+2 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=724 : pY#(v)=pInitY#(cyc)-25 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-10 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+2 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+10 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-2 : pDir(v)=0
	   EndIf
	  EndIf
	  randy=Rnd(0,attSkl(cyc)/20) ;fuck up
	  If pAnimTim(cyc)=40 And randy=0 
	   pHP(cyc)=0 : pHP(v)=0 : pY#(cyc)=Rnd(pInitY#(cyc),pInitY#(cyc)+5) : pY#(v)=Rnd(pInitY#(cyc)-10,pInitY#(cyc))
	   pDir(cyc)=Rnd(0,1) : pDir(v)=Rnd(0,1) : Pop(v,Rnd(2,5),Rnd(0.1,Float(attPop(v))/100)) : pAnimTim(cyc)=0 
	  EndIf
	  If pAnimTim(cyc)>50 ;frame 4
	   pFrame(cyc)=764 : pY#(cyc)=pInitY#(cyc)+8 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=889 : pY#(v)=pInitY#(cyc)-90 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-25 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-55 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+25 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+55 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>60 ;frame 5
	   pFrame(cyc)=841 : pY#(cyc)=pInitY#(cyc)-20 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=905 : pY#(v)=pInitY#(cyc)-40 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-45 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-112 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+45 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+112 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=70 And pGrappling(cyc)>0 ;impact
	   PlaySound sFall : PlaySound sPain(2) : MoveSmash(v,pInitY#(cyc))
	   pHP(v)=0 : pHealth(v)=pHealth(v)-7 : pDown(v)=1 : pDT(v)=((200-pHealth(v))*2)+150
	   pHeat(cyc)=pHeat(cyc)+8 : pHeat(v)=pHeat(v)-5 : Pop(cyc,Rnd(2,5),Rnd(0.1,Float(attPop(cyc))/100)) 
	  EndIf
	  If pAnimTim(cyc)>70 ;frame 6
	   pFrame(cyc)=835 : pY#(cyc)=pInitY#(cyc)+6 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=833 : pY#(v)=pInitY#(cyc)+9 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-45 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-143 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+45 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+143 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>85 ;leave 
	   pFrame(cyc)=370 : pAnim(cyc)=26 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=372 : pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf
	 ;------------ DDT ---------------------------
	 If pAnim(cyc)=112
	  v=pGrappling(cyc) : pReady(cyc)=0 : pZ(cyc)=pInitZ(cyc)
	  pFrame(cyc)=700 : wX#(cyc)=pInitX#(cyc) : pY#(cyc)=pInitY#(cyc) : pDir(cyc)=pInitDir(cyc)
	  pFrame(v)=710 : wX#(v)=pInitX#(v) : pY#(v)=pInitY#(v) : pDir(v)=pInitDir(v)
	  If pAnimTim(cyc)>10 ;frame 1
	   pFrame(cyc)=720 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=727 : pY#(v)=pInitY#(cyc)-2 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+7 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+38 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-7 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-38 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>30 ;frame 2
	   pFrame(cyc)=762 : pY#(cyc)=pInitY#(cyc)+4 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=873 : pY#(v)=pInitY#(cyc)-38 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-5 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+21 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+5 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-21 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>45 ;frame 3
	   pFrame(cyc)=839 : pY#(cyc)=pInitY#(cyc)-8 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=883 : pY#(v)=pInitY#(cyc)-48 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-25 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-18 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+25 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+18 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=55 And pGrappling(cyc)>0 ;impact
	   PlaySound sFall : PlaySound sPain(2) : PlaySound sImpact
	   pHP(v)=0 : pHealth(v)=pHealth(v)-6 : pDown(v)=1 : pDT(v)=((200-pHealth(v))*2)+90 : MoveSmash(v,pInitY#(cyc))
	   pHeat(cyc)=pHeat(cyc)+7 : pHeat(v)=pHeat(v)-5 : Pop(cyc,Rnd(2,5),Rnd(0.1,Float(attPop(cyc))/100)) : Blade(v,20) : pDeadFrame(v)=375
	  EndIf
	  If pAnimTim(cyc)>55 ;frame 4
	   pFrame(cyc)=822 : pY#(cyc)=pInitY#(cyc)+17 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=890 : pY#(v)=pInitY#(cyc)-30 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-35 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-54 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+35 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+54 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>70 ;frame 5
	   pFrame(cyc)=829 : pY#(cyc)=pInitY#(cyc)+17 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=883 : pY#(v)=pInitY#(cyc)-16 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-35 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-34 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+35 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+34 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>90 ;leave 
	   pFrame(cyc)=370 : pAnim(cyc)=26 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=372 : pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)-3
	   If pInitDir(cyc)=0 Then pDir(v)=0 Else pDir(v)=1
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf
	 ;------------ PILEDRIVER ---------------------------
	 If pAnim(cyc)=113
	  v=pGrappling(cyc) : pReady(cyc)=0 : pZ(cyc)=pInitZ(cyc)
	  pFrame(cyc)=700 : wX#(cyc)=pInitX#(cyc) : pY#(cyc)=pInitY#(cyc) : pDir(cyc)=pInitDir(cyc)
	  pFrame(v)=710 : wX#(v)=pInitX#(v) : pY#(v)=pInitY#(v) : pDir(v)=pInitDir(v)
	  If pAnimTim(cyc)>10 ;frame 1
	   pFrame(cyc)=720 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=724 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+39 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-39 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>30 ;frame 2
	   pFrame(cyc)=727 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=908 : pY#(v)=pInitY#(cyc)+2 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+42 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-42 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>55 ;frame 3
	   pFrame(cyc)=763 : pY#(cyc)=pInitY#(cyc)-12 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=890 : pY#(v)=pInitY#(cyc)-88 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-14 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-12 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+14 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+12 : pDir(v)=0
	   EndIf
	  EndIf
	  randy=Rnd(0,attSkl(cyc)/20) ;fuck up
	  If pAnimTim(cyc)=70 And randy=0 
	   pHP(cyc)=0 : pHP(v)=0 : pY#(cyc)=Rnd(pInitY#(cyc),pInitY#(cyc)+5) : pY#(v)=Rnd(pInitY#(cyc)-10,pInitY#(cyc))
	   pDir(cyc)=Rnd(0,1) : pDir(v)=Rnd(0,1) : Pop(v,Rnd(2,5),Rnd(0.1,Float(attPop(v))/100)) : pAnimTim(cyc)=0 
	  EndIf
	  If pAnimTim(cyc)>70 ;frame 4
	   pFrame(cyc)=762 : pY#(cyc)=pInitY#(cyc)+10 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=902 : pY#(v)=pInitY#(cyc)-49 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-18 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-2 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+18 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+2 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>80 ;frame 5
	   pFrame(cyc)=806 : pY#(cyc)=pInitY#(cyc)+48 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=894 : pY#(v)=pInitY#(cyc)-18 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-37 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-22 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+37 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+22 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=80 And pGrappling(cyc)>0 ;impact
	   PlaySound sFall : PlaySound sPain(2) : PlaySound sImpact
	   pHP(v)=0 : pHealth(v)=pHealth(v)-8 : pDown(v)=1 : pDT(v)=((200-pHealth(v))*2)+100 : MoveSmash(cyc,pInitY#(cyc)) : MoveSmash(v,pInitY#(cyc))
	   pHeat(cyc)=pHeat(cyc)+7 : pHeat(v)=pHeat(v)-5 : Pop(cyc,Rnd(2,5),Rnd(0.1,Float(attPop(cyc))/100)) : Blade(v,20) : pDeadFrame(v)=375
	   If pSpecial(cyc)=1 Then pHealth(v)=pHealth(v)-5 : pDT(v)=pDT(v)+(200-pHealth(v)) : pSpecialTim(cyc)=pSpecialTim(cyc)-300
	  EndIf
	  If pAnimTim(cyc)>100 ;frame 6
	   pFrame(cyc)=817 : pY#(cyc)=pInitY#(cyc)+48 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=874 : pY#(v)=pInitY#(cyc)-16 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-37 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-12 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+37 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+12 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>120 ;leave 
	   pFrame(cyc)=402 : pAnim(cyc)=27 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=372 : pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   If pInitDir(cyc)=0 Then pDir(v)=0 Else pDir(v)=1
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf 
	 ;------------ PILE FACE BUSTER ---------------------------
	 If pAnim(cyc)=114
	  v=pGrappling(cyc) : pReady(cyc)=0 : pZ(cyc)=pInitZ(cyc)
	  pFrame(cyc)=700 : wX#(cyc)=pInitX#(cyc) : pY#(cyc)=pInitY#(cyc) : pDir(cyc)=pInitDir(cyc)
	  pFrame(v)=710 : wX#(v)=pInitX#(v) : pY#(v)=pInitY#(v) : pDir(v)=pInitDir(v)
	  If pAnimTim(cyc)>10 ;frame 1
	   pFrame(cyc)=720 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=724 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+39 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-39 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>30 ;frame 2
	   pFrame(cyc)=727 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=908 : pY#(v)=pInitY#(cyc)+2 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+42 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-42 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>55 ;frame 3
	   pFrame(cyc)=728 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=907 : pY#(v)=pInitY#(cyc)-52 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+27 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-27 : pDir(v)=0
	   EndIf
	  EndIf
	  randy=Rnd(0,attSkl(cyc)/20) ;fuck up
	  If pAnimTim(cyc)=70 And randy=0 
	   pHP(cyc)=0 : pHP(v)=0 : pY#(cyc)=Rnd(pInitY#(cyc),pInitY#(cyc)+5) : pY#(v)=Rnd(pInitY#(cyc)-10,pInitY#(cyc))
	   pDir(cyc)=Rnd(0,1) : pDir(v)=Rnd(0,1) : Pop(v,Rnd(2,5),Rnd(0.1,Float(attPop(v))/100)) : pAnimTim(cyc)=0 
	  EndIf
	  If pAnimTim(cyc)>80 ;frame 4
	   pFrame(cyc)=778 : pY#(cyc)=pInitY#(cyc)+9 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=889 : pY#(v)=pInitY#(cyc)-35 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+7 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+27 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-7 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-27 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=95 And pGrappling(cyc)>0 ;impact
	   PlaySound sFall : PlaySound sPain(2) : PlaySound sImpact
	   pHP(v)=0 : pHealth(v)=pHealth(v)-6 : pDown(v)=1 : pDT(v)=((200-pHealth(v))*2)+90 : MoveSmash(v,pInitY#(cyc))
	   pHeat(cyc)=pHeat(cyc)+7 : pHeat(v)=pHeat(v)-5 : Pop(cyc,Rnd(2,5),Rnd(0.1,Float(attPop(cyc))/100)) : Blade(v,20) : pDeadFrame(v)=375
	  EndIf
	  If pAnimTim(cyc)>95 ;frame 5
	   pFrame(cyc)=876 : pY#(cyc)=pInitY#(cyc)-1 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=862 : pY#(v)=pInitY#(cyc)+16 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+19 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+40 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-19 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-40 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>120 ;leave 
	   pFrame(cyc)=402 : pAnim(cyc)=27 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=372 : pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   If pInitDir(cyc)=0 Then pDir(v)=0 Else pDir(v)=1
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf
	 ;------------ POWERBOMB ---------------------------
	 If pAnim(cyc)=115
	  v=pGrappling(cyc) : pReady(cyc)=0 : pZ(cyc)=pInitZ(cyc)
	  pFrame(cyc)=700 : wX#(cyc)=pInitX#(cyc) : pY#(cyc)=pInitY#(cyc) : pDir(cyc)=pInitDir(cyc)
	  pFrame(v)=710 : wX#(v)=pInitX#(v) : pY#(v)=pInitY#(v) : pDir(v)=pInitDir(v)
	  If pAnimTim(cyc)>10 ;frame 1
	   pFrame(cyc)=720 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=724 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+39 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-39 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>30 ;frame 2
	   pFrame(cyc)=727 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=908 : pY#(v)=pInitY#(cyc)+2 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+42 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-42 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>50 ;frame 3
	   pFrame(cyc)=728 : pY#(cyc)=pInitY#(cyc)+1 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=904 : pY#(v)=pInitY#(cyc)-54 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+2 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+7 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-2 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-7 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>60 ;frame 4
	   pFrame(cyc)=730 : pY#(cyc)=pInitY#(cyc)+1 : pZ(cyc)=pInitZ(cyc)-1
	   pFrame(v)=758 : pY#(v)=pInitY#(cyc)-45 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+2 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-2 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-2 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+2 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=>60 And pAnimTim(cyc)<90  ;change dir
	   If cLeft(cyc)=1 Then pInitDir(cyc)=1
	   If cRight(cyc)=1 Then pInitDir(cyc)=0
	  EndIf
	  randy=Rnd(0,attStr(cyc)/20) ;fuck up
	  If pAnimTim(cyc)=80 And randy=0 
	   pHP(cyc)=0 : pHP(v)=0 : pY#(cyc)=Rnd(pInitY#(cyc),pInitY#(cyc)+5) : pY#(v)=Rnd(pInitY#(cyc)-10,pInitY#(cyc))
	   pDir(cyc)=Rnd(0,1) : pDir(v)=Rnd(0,1) : Pop(v,Rnd(2,5),Rnd(0.1,Float(attPop(v))/100)) : pAnimTim(cyc)=0 
	  EndIf
	  If pAnimTim(cyc)>90 ;frame 5
	   pFrame(cyc)=721 : pY#(cyc)=pInitY#(cyc)+1 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=848 : pY#(v)=pInitY#(cyc)-60 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+1 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+30 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-1 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-30 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>100 ;frame 6
	   pFrame(cyc)=727 : pY#(cyc)=pInitY#(cyc)+1 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=856 : pY#(v)=pInitY#(cyc)+10 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+1 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+40 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-1 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-40 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=100 And pGrappling(cyc)>0 ;impact
	   PlaySound sFall : PlaySound sPain(2) : PlaySound sImpact
	   pHP(v)=0 : pHealth(v)=pHealth(v)-10 : pDown(v)=1 : pDT(v)=((200-pHealth(v))*2)+150 : MoveSmash(v,pInitY#(cyc))
	   pHeat(cyc)=pHeat(cyc)+7 : pHeat(v)=pHeat(v)-5 : Pop(cyc,Rnd(2,5),Rnd(0.4,Float(attPop(cyc))/100)) : pDeadFrame(v)=370
	   If pSpecial(cyc)=1 Then pHealth(v)=pHealth(v)-5 : pDT(v)=pDT(v)+(200-pHealth(v)) : pSpecialTim(cyc)=pSpecialTim(cyc)-300
	  EndIf
	  If pAnimTim(cyc)>120 ;frame 7
	   pFrame(cyc)=1 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=370 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+45 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-45 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>140 ;leave 
	   pAnim(cyc)=0 : pAnimTim(cyc)=0 : pReady(cyc)=1 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=372 : pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf
	 ;------------ SITTING POWERBOMB ---------------------------
	 If pAnim(cyc)=116
	  v=pGrappling(cyc) : pReady(cyc)=0 : pZ(cyc)=pInitZ(cyc)
	  pFrame(cyc)=700 : wX#(cyc)=pInitX#(cyc) : pY#(cyc)=pInitY#(cyc) : pDir(cyc)=pInitDir(cyc)
	  pFrame(v)=710 : wX#(v)=pInitX#(v) : pY#(v)=pInitY#(v) : pDir(v)=pInitDir(v)
	  If pAnimTim(cyc)>10 ;frame 1
	   pFrame(cyc)=720 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=724 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+39 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-39 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>30 ;frame 2
	   pFrame(cyc)=727 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=908 : pY#(v)=pInitY#(cyc)+2 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+42 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-42 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>50 ;frame 3
	   pFrame(cyc)=728 : pY#(cyc)=pInitY#(cyc)+1 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=904 : pY#(v)=pInitY#(cyc)-54 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+2 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+7 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-2 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-7 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>60 ;frame 4
	   pFrame(cyc)=730 : pY#(cyc)=pInitY#(cyc)+1 : pZ(cyc)=pInitZ(cyc)-1
	   pFrame(v)=758 : pY#(v)=pInitY#(cyc)-45 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+2 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-2 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-2 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+2 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=>60 And pAnimTim(cyc)<90  ;change dir
	   If cLeft(cyc)=1 Then pInitDir(cyc)=1
	   If cRight(cyc)=1 Then pInitDir(cyc)=0
	  EndIf 
	  randy=Rnd(0,attSkl(cyc)/20) ;fuck up
	  If pAnimTim(cyc)=80 And randy=0 
	   pHP(cyc)=0 : pHP(v)=0 : pY#(cyc)=Rnd(pInitY#(cyc),pInitY#(cyc)+5) : pY#(v)=Rnd(pInitY#(cyc)-10,pInitY#(cyc))
	   pDir(cyc)=Rnd(0,1) : pDir(v)=Rnd(0,1) : Pop(v,Rnd(2,5),Rnd(0.1,Float(attPop(v))/100)) : pAnimTim(cyc)=0 
	  EndIf
	  If pAnimTim(cyc)>90 ;frame 5
	   pFrame(cyc)=762 : pY#(cyc)=pInitY#(cyc)-9 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=848 : pY#(v)=pInitY#(cyc)-70 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+1 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+20 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-1 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-20 : pDir(v)=0
	   EndIf
	  EndIf 
	  If pAnimTim(cyc)>100 ;frame 6
	   pFrame(cyc)=813 : pY#(cyc)=pInitY#(cyc)+2 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=848 : pY#(v)=pInitY#(cyc)-46 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+11 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+25 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-11 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-25 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=110 And pGrappling(cyc)>0 ;impact
	   PlaySound sFall : PlaySound sPain(2) : PlaySound sImpact
	   pHP(v)=0 : pHealth(v)=pHealth(v)-10 : pDown(v)=1 : pDT(v)=((200-pHealth(v))*2)+150 : MoveSmash(cyc,pInitY#(cyc)) : MoveSmash(v,pInitY#(cyc))
	   pHeat(cyc)=pHeat(cyc)+7 : pHeat(v)=pHeat(v)-5 : Pop(cyc,Rnd(2,5),Rnd(0.4,Float(attPop(cyc))/100)) : pDeadFrame(v)=370
	   If pSpecial(cyc)=1 Then pHealth(v)=pHealth(v)-5 : pDT(v)=pDT(v)+(200-pHealth(v)) : pSpecialTim(cyc)=pSpecialTim(cyc)-300
	  EndIf
	  If pAnimTim(cyc)>110 ;frame 7
	   pFrame(cyc)=805 : pY#(cyc)=pInitY#(cyc)+48 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=848 : pY#(v)=pInitY#(cyc)+6 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+21 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+43 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-21 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-43 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>135 ;leave 
	   pFrame(cyc)=402 : pAnim(cyc)=27 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=372 : pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf
	 ;------------ PRESS SLAM ---------------------------
	 If pAnim(cyc)=117
	  v=pGrappling(cyc) : pReady(cyc)=0 : pZ(cyc)=pInitZ(cyc)
	  pFrame(cyc)=700 : wX#(cyc)=pInitX#(cyc) : pY#(cyc)=pInitY#(cyc) : pDir(cyc)=pInitDir(cyc)
	  pFrame(v)=710 : wX#(v)=pInitX#(v) : pY#(v)=pInitY#(v) : pDir(v)=pInitDir(v)
	  If pAnimTim(cyc)>10 ;frame 1
	   pFrame(cyc)=793 : pY#(cyc)=pInitY#(cyc)+20 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=720 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)+1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+8 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+41 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-8 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-41 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>35 ;frame 3
	   pFrame(cyc)=1 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)
	   pFrame(v)=769 : pY#(v)=pInitY#(cyc)-30 : pZ(v)=pInitZ(cyc)+2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+8 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+29 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-8 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-29 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>55 ;frame 4
	   pFrame(cyc)=918 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)
	   pFrame(v)=876 : pY#(v)=pInitY#(cyc)-84 : pZ(v)=pInitZ(cyc)+2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+8 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-1 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-8 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+1 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=>55 And pAnimTim(cyc)<75  ;change dir
	   If cLeft(cyc)=1 Then pInitDir(cyc)=1
	   If cRight(cyc)=1 Then pInitDir(cyc)=0
	  EndIf
	  randy=Rnd(0,attStr(cyc)/20) ;fuck up
	  If pAnimTim(cyc)=75 And randy=0 
	   pHP(cyc)=0 : pHP(v)=0 : pY#(cyc)=Rnd(pInitY#(cyc),pInitY#(cyc)+5) : pY#(v)=Rnd(pInitY#(cyc)-10,pInitY#(cyc))
	   pDir(cyc)=Rnd(0,1) : pDir(v)=Rnd(0,1) : Pop(v,Rnd(2,5),Rnd(0.1,Float(attPop(v))/100)) : pAnimTim(cyc)=0 
	  EndIf
	  If pAnimTim(cyc)>75 ;frame 5
	   pFrame(cyc)=919 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)
	   pFrame(v)=887 : pY#(v)=pInitY#(cyc)-92 : pZ(v)=pInitZ(cyc)+2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+8 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-1 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-8 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+1 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>105 ;frame 6
	   pFrame(cyc)=700 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=888 : pY#(v)=pInitY#(cyc)-88 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+8 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+42 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-8 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-42 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>115 ;frame 7
	   pFrame(cyc)=951 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=896 : pY#(v)=pInitY#(cyc)-12 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+5 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+66 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-5 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-66 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=125 And pGrappling(cyc)>0 ;impact
	   PlaySound sFall : PlaySound sPain(2) : PlaySound sImpact
	   pHP(v)=0 : pHealth(v)=pHealth(v)-8 : pDown(v)=1 : pDT(v)=(200-pHealth(v))*3 : MoveSmash(v,pInitY#(cyc))
	   pHeat(cyc)=pHeat(cyc)+7 : pHeat(v)=pHeat(v)-5 : Pop(cyc,Rnd(2,5),Rnd(0.1,Float(attPop(cyc))/100)) : pDeadFrame(v)=370
	  EndIf
	  If pAnimTim(cyc)>125 ;frame 8
	   pFrame(cyc)=950 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=860 : pY#(v)=pInitY#(cyc)+14 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+5 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+79 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-5 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-79 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>145 ;leave 
	   pAnim(cyc)=0 : pAnimTim(cyc)=0 : pReady(cyc)=1 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=372 : pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   If pInitDir(cyc)=0 Then pDir(v)=0 Else pDir(v)=1
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf
	 ;------------ GORILLA PRESS SLAM ---------------------------
	 If pAnim(cyc)=118
	  v=pGrappling(cyc) : pReady(cyc)=0 : pZ(cyc)=pInitZ(cyc)
	  pFrame(cyc)=700 : wX#(cyc)=pInitX#(cyc) : pY#(cyc)=pInitY#(cyc) : pDir(cyc)=pInitDir(cyc)
	  pFrame(v)=710 : wX#(v)=pInitX#(v) : pY#(v)=pInitY#(v) : pDir(v)=pInitDir(v)
	  If pAnimTim(cyc)>10 ;frame 1
	   pFrame(cyc)=793 : pY#(cyc)=pInitY#(cyc)+20 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=720 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)+1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+8 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+41 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-8 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-41 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>35 ;frame 3
	   pFrame(cyc)=1 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)-1
	   pFrame(v)=769 : pY#(v)=pInitY#(cyc)-30 : pZ(v)=pInitZ(cyc)+1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+8 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+29 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-8 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-29 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>55 ;frame 4
	   pFrame(cyc)=918 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)
	   pFrame(v)=876 : pY#(v)=pInitY#(cyc)-84 : pZ(v)=pInitZ(cyc)+2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+8 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-1 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-8 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+1 : pDir(v)=1
	   EndIf
	  EndIf
	  randy=Rnd(0,attStr(cyc)/20) ;fuck up
	  If pAnimTim(cyc)=75 And randy=0 
	   pHP(cyc)=0 : pHP(v)=0 : pY#(cyc)=Rnd(pInitY#(cyc),pInitY#(cyc)+5) : pY#(v)=Rnd(pInitY#(cyc)-10,pInitY#(cyc))
	   pDir(cyc)=Rnd(0,1) : pDir(v)=Rnd(0,1) : Pop(v,Rnd(2,5),Rnd(0.1,Float(attPop(v))/100)) : pAnimTim(cyc)=0 
	  EndIf
	  If pAnimTim(cyc)>75 ;frame 5
	   pFrame(cyc)=919 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)
	   pFrame(v)=887 : pY#(v)=pInitY#(cyc)-92 : pZ(v)=pInitZ(cyc)+2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+8 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-1 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-8 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+1 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>105 ;frame 6
	   pFrame(cyc)=918 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)
	   pFrame(v)=885 : pY#(v)=pInitY#(cyc)-67 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+8 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+3 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-8 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-3 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>115 ;frame 7
	   pFrame(cyc)=918 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)
	   pFrame(v)=886 : pY#(v)=pInitY#(cyc)-26 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+8 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+3 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-8 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-3 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=125 And pGrappling(cyc)>0 ;impact
	   PlaySound sFall : PlaySound sPain(2) : PlaySound sImpact
	   pHP(v)=0 : pHealth(v)=pHealth(v)-10 : pDown(v)=1 : pDT(v)=(200-pHealth(v))*3 : MoveSmash(v,pInitY#(cyc)-5)
	   pHeat(cyc)=pHeat(cyc)+7 : pHeat(v)=pHeat(v)-5 : Pop(cyc,Rnd(2,5),Rnd(0.1,Float(attPop(cyc))/100)) : pDeadFrame(v)=370
	   If pSpecial(cyc)=1 Then pHealth(v)=pHealth(v)-5 : pDT(v)=pDT(v)+(200-pHealth(v)) : pSpecialTim(cyc)=pSpecialTim(cyc)-300
	  EndIf
	  If pAnimTim(cyc)>125 ;frame 8
	   pFrame(cyc)=70 : pY#(cyc)=pInitY#(cyc)+2 : pZ(cyc)=pInitZ(cyc)
	   pFrame(v)=882 : pY#(v)=pInitY#(cyc)+12 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+8 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+8 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-8 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-8 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>145 ;leave 
	   pAnim(cyc)=0 : pAnimTim(cyc)=0 : pReady(cyc)=1 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=372 : pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)-5
	   If pInitDir(cyc)=0 Then pDir(v)=1 Else pDir(v)=0
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf
	 ;------------ BACK BREAKER ---------------------------
	 If pAnim(cyc)=119
	  v=pGrappling(cyc) : pReady(cyc)=0 : pZ(cyc)=pInitZ(cyc)
	  pFrame(cyc)=700 : wX#(cyc)=pInitX#(cyc) : pY#(cyc)=pInitY#(cyc) : pDir(cyc)=pInitDir(cyc)
	  pFrame(v)=710 : wX#(v)=pInitX#(v) : pY#(v)=pInitY#(v) : pDir(v)=pInitDir(v)
	  If pAnimTim(cyc)>10 ;frame 1
	   pFrame(cyc)=726 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)
	   pFrame(v)=758 : pY#(v)=pInitY#(cyc)+3 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+36 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-36 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>30 ;frame 3
	   pFrame(cyc)=70 : pY#(cyc)=pInitY#(cyc)+2 : pZ(cyc)=pInitZ(cyc)-1
	   pFrame(v)=831 : pY#(v)=pInitY#(cyc)-33 : pZ(v)=pInitZ(cyc)+1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+8 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+2 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-8 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-2 : pDir(v)=1
	   EndIf
	  EndIf
	  randy=Rnd(0,attSkl(cyc)/20) ;fuck up
	  If pAnimTim(cyc)=45 And randy=0 
	   pHP(cyc)=0 : pHP(v)=0 : pY#(cyc)=Rnd(pInitY#(cyc),pInitY#(cyc)+5) : pY#(v)=Rnd(pInitY#(cyc)-10,pInitY#(cyc))
	   pDir(cyc)=Rnd(0,1) : pDir(v)=Rnd(0,1) : Pop(v,Rnd(2,5),Rnd(0.1,Float(attPop(v))/100)) : pAnimTim(cyc)=0 
	  EndIf
	  If pAnimTim(cyc)>60 ;frame 4
	   pFrame(cyc)=400 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)-1
	   pFrame(v)=843 : pY#(v)=pInitY#(cyc)-17 : pZ(v)=pInitZ(cyc)+1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+6 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+13 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-6 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-13 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=60 And pGrappling(cyc)>0 ;impact
	   PlaySound sImpact : PlaySound sPain(2) : pDeadFrame(v)=370
	   pHP(v)=0 : pHealth(v)=pHealth(v)-5 : pDown(v)=1 : pDT(v)=((200-pHealth(v))*2)+90
	   pHeat(cyc)=pHeat(cyc)+7 : pHeat(v)=pHeat(v)-5 : Pop(cyc,Rnd(2,5),Rnd(0.1,Float(attPop(cyc))/100)) 
	  EndIf
	  If pAnimTim(cyc)>85 ;frame 5
	   pFrame(cyc)=402 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)-1
	   pFrame(v)=372 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)+1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+6 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+6 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-6 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-6 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=85 And pGrappling(cyc)>0 ;impact
	   PlaySound sFall : MoveSmash(v,pInitY#(cyc))
	  EndIf
	  If pAnimTim(cyc)>100 ;frame 6
	   pFrame(cyc)=27 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)-1
	   pFrame(v)=370 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)+1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+6 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+6 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-6 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-6 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>115 ;leave 
	   pAnim(cyc)=0 : pAnimTim(cyc)=0 : pReady(cyc)=1 : pY#(cyc)=pInitY#(cyc)
	   pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf
	 ;------------ BELLY TO BELLY SLAM ---------------------------
	 If pAnim(cyc)=120
	  v=pGrappling(cyc) : pReady(cyc)=0 : pZ(cyc)=pInitZ(cyc)
	  pFrame(cyc)=700 : wX#(cyc)=pInitX#(cyc) : pY#(cyc)=pInitY#(cyc) : pDir(cyc)=pInitDir(cyc)
	  pFrame(v)=710 : wX#(v)=pInitX#(v) : pY#(v)=pInitY#(v) : pDir(v)=pInitDir(v)
	  If pAnimTim(cyc)>10 ;frame 1
	   pFrame(cyc)=720 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=732 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+14 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-14 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=>10 And pAnimTim(cyc)<40  ;change dir
	   If cLeft(cyc)=1 Then pInitDir(cyc)=0
	   If cRight(cyc)=1 Then pInitDir(cyc)=1
	  EndIf
	  If pAnimTim(cyc)>25 ;frame 2
	   pFrame(cyc)=755 : pY#(cyc)=pInitY#(cyc)+21 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=783 : pY#(v)=pInitY#(cyc)+8 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-10 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+7 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+10 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-7 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>40 ;frame 3
	   pFrame(cyc)=729 : pY#(cyc)=pInitY#(cyc)+2 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=724 : pY#(v)=pInitY#(cyc)-25 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-10 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+2 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+10 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-2 : pDir(v)=0
	   EndIf
	  EndIf
	  randy=Rnd(0,attSkl(cyc)/20) ;fuck up
	  If pAnimTim(cyc)=40 And randy=0 
	   pHP(cyc)=0 : pHP(v)=0 : pY#(cyc)=Rnd(pInitY#(cyc),pInitY#(cyc)+5) : pY#(v)=Rnd(pInitY#(cyc)-10,pInitY#(cyc))
	   pDir(cyc)=Rnd(0,1) : pDir(v)=Rnd(0,1) : Pop(v,Rnd(2,5),Rnd(0.1,Float(attPop(v))/100)) : pAnimTim(cyc)=0 
	  EndIf
	  If pAnimTim(cyc)>50 ;frame 4
	   pFrame(cyc)=725 : pY#(cyc)=pInitY#(cyc)-4 : pZ(cyc)=pInitZ(cyc)+2
	   pFrame(v)=814 : pY#(v)=pInitY#(cyc)-10 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-4 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-27 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)+4 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+27 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>60 ;frame 5
	   pFrame(cyc)=876 : pY#(cyc)=pInitY#(cyc)-27 : pZ(cyc)=pInitZ(cyc)+2
	   pFrame(v)=836 : pY#(v)=pInitY#(cyc)-17 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-33 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-38 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)+33 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+38 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=70 And pGrappling(cyc)>0 ;impact
	   PlaySound sFall : PlaySound sPain(2) : MoveSmash(v,pInitY#(cyc)) : pDeadFrame(v)=370
	   pHP(v)=0 : pHealth(v)=pHealth(v)-7 : pDown(v)=1 : pDT(v)=((200-pHealth(v))*2)+150
	   pHeat(cyc)=pHeat(cyc)+8 : pHeat(v)=pHeat(v)-5 : Pop(cyc,Rnd(2,5),Rnd(0.1,Float(attPop(cyc))/100)) 
	  EndIf
	  If pAnimTim(cyc)>70 ;frame 6
	   pFrame(cyc)=875 : pY#(cyc)=pInitY#(cyc)-2 : pZ(cyc)=pInitZ(cyc)+2
	   pFrame(v)=860 : pY#(v)=pInitY#(cyc)+12 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-53 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-54 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)+53 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+54 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>95 ;leave 
	   pFrame(cyc)=402 : pAnim(cyc)=27 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=372 : pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   If pInitDir(cyc)=0 Then pDir(v)=0 Else pDir(v)=1
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf
	 ;------------ HURRICANRANNA ---------------------------
	 If pAnim(cyc)=121
	  v=pGrappling(cyc) : pReady(cyc)=0 : pZ(cyc)=pInitZ(cyc)
	  pFrame(cyc)=700 : wX#(cyc)=pInitX#(cyc) : pY#(cyc)=pInitY#(cyc) : pDir(cyc)=pInitDir(cyc)
	  pFrame(v)=710 : wX#(v)=pInitX#(v) : pY#(v)=pInitY#(v) : pDir(v)=pInitDir(v)
	  If pAnimTim(cyc)>10 ;frame 1
	   pFrame(cyc)=727 : pY#(cyc)=pInitY#(cyc)-44 : pZ(cyc)=pInitZ(cyc)+2
	   pFrame(v)=734 : pY#(v)=pInitY#(cyc)+1 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+25 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-25 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>25 ;frame 2
	   pFrame(cyc)=758 : pY#(cyc)=pInitY#(cyc)-40 : pZ(cyc)=pInitZ(cyc)+2
	   pFrame(v)=733 : pY#(v)=pInitY#(cyc)+2 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+25 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+29 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-25 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-29 : pDir(v)=0
	   EndIf
	  EndIf
      If pAnimTim(cyc)>55 ;frame 3
	   pFrame(cyc)=763 : pY#(cyc)=pInitY#(cyc)-40 : pZ(cyc)=pInitZ(cyc)+2
	   pFrame(v)=728 : pY#(v)=pInitY#(cyc)+2 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+25 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+29 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-25 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-29 : pDir(v)=0
	   EndIf
	  EndIf
	  randy=Rnd(0,attAgl(cyc)/30) ;fuck up
	  If pAnimTim(cyc)=65 And randy=0 
	   pHP(cyc)=0 : pHP(v)=0 : pY#(cyc)=Rnd(pInitY#(cyc),pInitY#(cyc)+5) : pY#(v)=Rnd(pInitY#(cyc)-10,pInitY#(cyc))
	   pDir(cyc)=Rnd(0,1) : pDir(v)=Rnd(0,1) : Pop(v,Rnd(2,5),Rnd(0.1,Float(attPop(v))/100)) : pAnimTim(cyc)=0
	  EndIf
      If pAnimTim(cyc)>65 ;frame 4
	   pFrame(cyc)=834 : pY#(cyc)=pInitY#(cyc)-40 : pZ(cyc)=pInitZ(cyc)+2
	   pFrame(v)=726 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-5 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+30 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+5 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-30 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>75 ;frame 5
	   pFrame(cyc)=906 : pY#(cyc)=pInitY#(cyc)-25 : pZ(cyc)=pInitZ(cyc)+2
	   pFrame(v)=885 : pY#(v)=pInitY#(cyc)-38 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-15 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+9 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+15 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-9 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>85 ;frame 6
	   pFrame(cyc)=888 : pY#(cyc)=pInitY#(cyc)-25 : pZ(cyc)=pInitZ(cyc)+2
	   pFrame(v)=905 : pY#(v)=pInitY#(cyc)-34 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-15 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-53 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+15 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+53 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=95 And pGrappling(cyc)>0 ;impact
	   PlaySound sImpact : PlaySound sFall : PlaySound sPain(2) : MoveSmash(v,pInitY#(cyc))
	   pHP(v)=0 : pHealth(v)=pHealth(v)-10 : pDown(v)=1 : pDT(v)=(200-pHealth(v))*3 : pDeadFrame(v)=370
	   pHeat(cyc)=pHeat(cyc)+8 : pHeat(v)=pHeat(v)-5 : Pop(cyc,Rnd(2,5),Rnd(0.1,Float(attPop(cyc))/100)) 
	   If pSpecial(cyc)=1 Then pHealth(v)=pHealth(v)-5 : pDT(v)=pDT(v)+(200-pHealth(v)) : pSpecialTim(cyc)=pSpecialTim(cyc)-300
	  EndIf
	  If pAnimTim(cyc)>95 ;frame 7
	   pFrame(cyc)=875 : pY#(cyc)=pInitY#(cyc)-3 : pZ(cyc)=pInitZ(cyc)+2
	   pFrame(v)=833 : pY#(v)=pInitY#(cyc)+2 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-38 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-76 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+38 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+76 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>120 ;leave 
	   pFrame(cyc)=402 : pAnim(cyc)=27 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=372 : pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf
	 ;------------ GERMAN SUPLEX ---------------------------
	 If pAnim(cyc)=122
	  v=pGrappling(cyc) : pReady(cyc)=0 : pZ(cyc)=pInitZ(cyc)
	  pFrame(cyc)=700 : wX#(cyc)=pInitX#(cyc) : pY#(cyc)=pInitY#(cyc) : pDir(cyc)=pInitDir(cyc)
	  pFrame(v)=710 : wX#(v)=pInitX#(v) : pY#(v)=pInitY#(v) : pDir(v)=pInitDir(v)
	  If pAnimTim(cyc)>10 ;frame 1
	   pFrame(cyc)=726 : pY#(cyc)=pInitY#(cyc)-2 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=724 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+2 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+21 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-2 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-21 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>30 ;frame 2
	   pFrame(cyc)=762 : pY#(cyc)=pInitY#(cyc)+21 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=762 : pY#(v)=pInitY#(cyc)+4 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-19 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-6 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)+19 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+6 : pDir(v)=1
	   EndIf
	  EndIf
	  randy=Rnd(0,attSkl(cyc)/20) ;fuck up
	  If pAnimTim(cyc)=45 And randy=0 
	   pHP(cyc)=0 : pHP(v)=0 : pY#(cyc)=Rnd(pInitY#(cyc),pInitY#(cyc)+5) : pY#(v)=Rnd(pInitY#(cyc)-10,pInitY#(cyc))
	   pDir(cyc)=Rnd(0,1) : pDir(v)=Rnd(0,1) : Pop(v,Rnd(2,5),Rnd(0.1,Float(attPop(v))/100)) : pAnimTim(cyc)=0 
	  EndIf
	  If pAnimTim(cyc)>45 ;frame 3
	   pFrame(cyc)=837 : pY#(cyc)=pInitY#(cyc)-11 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=860 : pY#(v)=pInitY#(cyc)-26 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-51 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-64 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)+51 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+64 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=55 And pGrappling(cyc)>0 ;impact
	   PlaySound sImpact : PlaySound sFall : PlaySound sPain(2) : MoveSmash(v,pInitY#(cyc))
	   pHP(v)=0 : pHealth(v)=pHealth(v)-8 : pDown(v)=1 : pDT(v)=(200-pHealth(v))*3 : pDeadFrame(v)=370
	   pHeat(cyc)=pHeat(cyc)+8 : pHeat(v)=pHeat(v)-5 : Pop(cyc,Rnd(2,5),Rnd(0.1,Float(attPop(cyc))/100)) 
	  EndIf
	  If pAnimTim(cyc)>55 ;frame 5
	   pFrame(cyc)=842 : pY#(cyc)=pInitY#(cyc)-6 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=858 : pY#(v)=pInitY#(cyc)+4 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-61 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-87 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)+61 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+87 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>75 ;leave 
	   pFrame(cyc)=370 : pAnim(cyc)=26 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=372 : pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf
	 ;------------ SCOOP SLAM ---------------------------
	 If pAnim(cyc)=123
	  v=pGrappling(cyc) : pReady(cyc)=0 : pZ(cyc)=pInitZ(cyc)
	  pFrame(cyc)=700 : wX#(cyc)=pInitX#(cyc) : pY#(cyc)=pInitY#(cyc) : pDir(cyc)=pInitDir(cyc)
	  pFrame(v)=710 : wX#(v)=pInitX#(v) : pY#(v)=pInitY#(v) : pDir(v)=pInitDir(v)
	  If pAnimTim(cyc)>10 ;frame 1
	   pFrame(cyc)=792 : pY#(cyc)=pInitY#(cyc)+20 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=724 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+11 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+39 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-11 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-39 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>30 ;frame 2
	   pFrame(cyc)=30 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)-1
	   pFrame(v)=889 : pY#(v)=pInitY#(cyc)-66 : pZ(v)=pInitZ(cyc)+1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-2 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc) : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)+2 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc) : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>30 And pAnimTim(cyc)<55 ;change dir
	   If cLeft(cyc)=1 Then pInitDir(cyc)=1
	   If cRight(cyc)=1 Then pInitDir(cyc)=0
	  EndIf
	  randy=Rnd(0,attStr(cyc)) ;fuck up
	  If pAnimTim(cyc)=55 And randy=0 
	   pHP(cyc)=0 : pHP(v)=0 : pY#(cyc)=Rnd(pInitY#(cyc),pInitY#(cyc)+5) : pY#(v)=Rnd(pInitY#(cyc)-10,pInitY#(cyc))
	   pDir(cyc)=Rnd(0,1) : pDir(v)=Rnd(0,1) : Pop(v,Rnd(2,5),Rnd(0.1,Float(attPop(v))/100)) : pAnimTim(cyc)=0 
	  EndIf
	  If pAnimTim(cyc)>55 ;frame 3
	   pFrame(cyc)=950 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=890 : pY#(v)=pInitY#(cyc)-64 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+34 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-34 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>65 ;frame 4
	   pFrame(cyc)=952 : pY#(cyc)=pInitY#(cyc)-2 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=856 : pY#(v)=pInitY#(cyc)-12 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+5 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+62 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-5 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-62 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=65 And pGrappling(cyc)>0 ;impact
	   PlaySound sImpact : PlaySound sFall : MoveSmash(v,pInitY#(cyc)) : pDeadFrame(v)=370
	   pHP(v)=0 : pHealth(v)=pHealth(v)-3 : pDown(v)=1 : pDT(v)=((200-pHealth(v))*2)+10
	   pHeat(cyc)=pHeat(cyc)+4 : pHeat(v)=pHeat(v)-2 : Pop(cyc,Rnd(2,5),Rnd(0.1,Float(attPop(cyc))/100)) 
	  EndIf
	  If pAnimTim(cyc)>75 ;frame 5
	   pFrame(cyc)=24 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=836 : pY#(v)=pInitY#(cyc)+14 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+8 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+69 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-8 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-69 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>90 ;leave 
	   pFrame(cyc)=24 : pAnim(cyc)=0 : pAnimTim(cyc)=0 : pReady(cyc)=1 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=370 : pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf
	 ;------------ THESZ PRESS ---------------------------
	 If pAnim(cyc)=124
	  v=pGrappling(cyc) : pReady(cyc)=0 : pZ(cyc)=pInitZ(cyc)
	  pFrame(cyc)=700 : wX#(cyc)=pInitX#(cyc) : pY#(cyc)=pInitY#(cyc) : pDir(cyc)=pInitDir(cyc)
	  pFrame(v)=710 : wX#(v)=pInitX#(v) : pY#(v)=pInitY#(v) : pDir(v)=pInitDir(v)
	  If pAnimTim(cyc)>10 ;frame 1
	   pFrame(cyc)=727 : pY#(cyc)=pInitY#(cyc)-32 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=729 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+25 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+39 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-25 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-39 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>25 ;frame 2
	   pFrame(cyc)=778 : pY#(cyc)=pInitY#(cyc)-18 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=839 : pY#(v)=pInitY#(cyc)-24 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+53 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+65 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-53 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-65 : pDir(v)=0
	   EndIf
	  EndIf
	  randy=Rnd(0,attSkl(cyc)/5) ;fuck up
	  If pAnimTim(cyc)=35 And randy=0 
	   pHP(cyc)=0 : pHP(v)=0 : pY#(cyc)=Rnd(pInitY#(cyc),pInitY#(cyc)+5) : pY#(v)=Rnd(pInitY#(cyc)-10,pInitY#(cyc))
	   pDir(cyc)=Rnd(0,1) : pDir(v)=Rnd(0,1) : Pop(v,Rnd(2,5),Rnd(0.1,Float(attPop(v))/100)) : pAnimTim(cyc)=0 
	  EndIf
	  If pAnimTim(cyc)>35 ;frame 3
	   pFrame(cyc)=876 : pY#(cyc)=pInitY#(cyc)-29 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=833 : pY#(v)=pInitY#(cyc)-16 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+75 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+72 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-75 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-72 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=45 And pGrappling(cyc)>0 ;impact
	   PlaySound sImpact : PlaySound sFall : MoveSmash(v,pInitY#(cyc)) : pDeadFrame(v)=370
	   pHP(v)=0 : pHealth(v)=pHealth(v)-4 : pDown(v)=1 : pDT(v)=((200-pHealth(v))*2)+10
	   pHeat(cyc)=pHeat(cyc)+4 : pHeat(v)=pHeat(v)-2 : Pop(cyc,Rnd(2,5),Rnd(0.1,Float(attPop(cyc))/100)) 
	  EndIf
	  If pAnimTim(cyc)>45 ;frame 4
	   pFrame(cyc)=875 : pY#(cyc)=pInitY#(cyc)+1 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=829 : pY#(v)=pInitY#(cyc)+16 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+88 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+91 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-88 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-91 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>70 ;leave 
	   pFrame(cyc)=402 : pAnim(cyc)=27 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=370 : pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf
	 ;------------ SPEAR ---------------------------
	 If pAnim(cyc)=125
	  v=pGrappling(cyc) : pReady(cyc)=0 : pZ(cyc)=pInitZ(cyc)
	  pFrame(cyc)=700 : wX#(cyc)=pInitX#(cyc) : pY#(cyc)=pInitY#(cyc) : pDir(cyc)=pInitDir(cyc)
	  pFrame(v)=710 : wX#(v)=pInitX#(v) : pY#(v)=pInitY#(v) : pDir(v)=pInitDir(v)
	  If pAnimTim(cyc)>10 ;frame 1
	   pFrame(cyc)=403 : pY#(cyc)=pInitY#(cyc)-2 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=10 : pY#(v)=pInitY#(cyc)+1 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-3 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+44 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+5 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-44 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=31 Then PlaySound sHit(3) : PlaySound sPain(2)
	  If pAnimTim(cyc)>30 ;frame 2
	   pFrame(cyc)=885 : pY#(cyc)=pInitY#(cyc)-39 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=747 : pY#(v)=pInitY#(cyc)+4 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+38 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+64 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-38 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-64 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>45 ;frame 3
	   pFrame(cyc)=877 : pY#(cyc)=pInitY#(cyc)-24 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=763 : pY#(v)=pInitY#(cyc)+10 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+58 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+89 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-58 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-89 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=55 And pGrappling(cyc)>0 ;impact
	   PlaySound sImpact : PlaySound sFall : MoveSmash(v,pInitY#(cyc)) : pDeadFrame(v)=370
	   pHP(v)=0 : pHealth(v)=pHealth(v)-8 : pDown(v)=1 : pDT(v)=(200-pHealth(v))*3
	   pHeat(cyc)=pHeat(cyc)+4 : pHeat(v)=pHeat(v)-2 : Pop(cyc,Rnd(2,5),Rnd(0.1,Float(attPop(cyc))/100)) 
	   If pSpecial(cyc)=1 Then pHealth(v)=pHealth(v)-5 : pDT(v)=pDT(v)+(200-pHealth(v)) : pSpecialTim(cyc)=pSpecialTim(cyc)-300 : pSpecialTim(cyc)=pSpecialTim(cyc)-300
	  EndIf
	  If pAnimTim(cyc)>55 ;frame 4
	   pFrame(cyc)=880 : pY#(cyc)=pInitY#(cyc)-20 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=824 : pY#(v)=pInitY#(cyc)+16 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+88 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+99 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-88 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-99 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>75 ;frame 5
	   pFrame(cyc)=875 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=836 : pY#(v)=pInitY#(cyc)+16 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+88 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+106 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-88 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-106 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>105 ;leave 
	   pFrame(cyc)=402 : pAnim(cyc)=27 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=370 : pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf
	 ;------------ SPINEBUSTER ---------------------------
	 If pAnim(cyc)=126
	  v=pGrappling(cyc) : pReady(cyc)=0 : pZ(cyc)=pInitZ(cyc)
	  pFrame(cyc)=700 : wX#(cyc)=pInitX#(cyc) : pY#(cyc)=pInitY#(cyc) : pDir(cyc)=pInitDir(cyc)
	  pFrame(v)=710 : wX#(v)=pInitX#(v) : pY#(v)=pInitY#(v) : pDir(v)=pInitDir(v)
	  If pAnimTim(cyc)>10 ;frame 1
	   pFrame(cyc)=792 : pY#(cyc)=pInitY#(cyc)+22 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=724 : pY#(v)=pInitY#(cyc)+2 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+10 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+39 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-10 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-39 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>30 ;frame 2
	   pFrame(cyc)=720 : pY#(cyc)=pInitY#(cyc)+2 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=736 : pY#(v)=pInitY#(cyc)-24 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+6 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+19 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-6 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-19 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=>30 And pAnimTim(cyc)<50  ;change dir
	   If cLeft(cyc)=1 Then pInitDir(cyc)=1
	   If cRight(cyc)=1 Then pInitDir(cyc)=0
	  EndIf
	  If pAnimTim(cyc)>50 ;frame 3
	   pFrame(cyc)=745 : pY#(cyc)=pInitY#(cyc)-6 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=735 : pY#(v)=pInitY#(cyc)-34 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+11 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+26 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-11 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-26 : pDir(v)=0
	   EndIf
	  EndIf
	  randy=Rnd(0,attSkl(cyc)/10) ;fuck up
	  If pAnimTim(cyc)=50 And randy=0 
	   pHP(cyc)=0 : pHP(v)=0 : pY#(cyc)=Rnd(pInitY#(cyc),pInitY#(cyc)+5) : pY#(v)=Rnd(pInitY#(cyc)-10,pInitY#(cyc))
	   pDir(cyc)=Rnd(0,1) : pDir(v)=Rnd(0,1) : Pop(v,Rnd(2,5),Rnd(0.1,Float(attPop(v))/100)) : pAnimTim(cyc)=0 
	  EndIf
	  If pAnimTim(cyc)>65 ;frame 4
	   pFrame(cyc)=875 : pY#(cyc)=pInitY#(cyc)-32 : pZ(cyc)=pInitZ(cyc)-1
	   pFrame(v)=814 : pY#(v)=pInitY#(cyc)+12 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+28 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+54 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-28 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-54 : pDir(v)=0
	   EndIf
	  EndIf 
	  If pAnimTim(cyc)=80 And pGrappling(cyc)>0 ;impact
	   PlaySound sImpact : PlaySound sFall : PlaySound sPain(2)
	   pHP(v)=0 : pHealth(v)=pHealth(v)-6 : pDown(v)=1 : pDT(v)=(200-pHealth(v))*3 : MoveSmash(v,pInitY#(cyc))
	   pHeat(cyc)=pHeat(cyc)+7 : pHeat(v)=pHeat(v)-5 : Pop(cyc,Rnd(2,5),Rnd(0.1,Float(attPop(cyc))/100)) : pDeadFrame(v)=370
	   If pSpecial(cyc)=1 Then pHealth(v)=pHealth(v)-5 : pDT(v)=pDT(v)+(200-pHealth(v)) : pSpecialTim(cyc)=pSpecialTim(cyc)-300 : pSpecialTim(cyc)=pSpecialTim(cyc)-300
	  EndIf
	  If pAnimTim(cyc)>80 ;frame 5
	   pFrame(cyc)=876 : pY#(cyc)=pInitY#(cyc)-1 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=860 : pY#(v)=pInitY#(cyc)+14 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+49 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+53 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-49 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-53 : pDir(v)=0
	   EndIf
	  EndIf 
	  If pAnimTim(cyc)>105 ;leave 
	   pFrame(cyc)=402 : pAnim(cyc)=27 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=372 : pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf
	 ;------------ SQUATTING POWERBOMB ---------------------------
	 If pAnim(cyc)=127
	  v=pGrappling(cyc) : pReady(cyc)=0 : pZ(cyc)=pInitZ(cyc)
	  pFrame(cyc)=700 : wX#(cyc)=pInitX#(cyc) : pY#(cyc)=pInitY#(cyc) : pDir(cyc)=pInitDir(cyc)
	  pFrame(v)=710 : wX#(v)=pInitX#(v) : pY#(v)=pInitY#(v) : pDir(v)=pInitDir(v)
	  If pAnimTim(cyc)>10 ;frame 1
	   pFrame(cyc)=720 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=724 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+39 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-39 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>30 ;frame 2
	   pFrame(cyc)=727 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=908 : pY#(v)=pInitY#(cyc)+2 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+42 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-42 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>50 ;frame 3
	   pFrame(cyc)=728 : pY#(cyc)=pInitY#(cyc)+1 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=904 : pY#(v)=pInitY#(cyc)-54 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+2 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+7 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-2 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-7 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>60 ;frame 4
	   pFrame(cyc)=730 : pY#(cyc)=pInitY#(cyc)+1 : pZ(cyc)=pInitZ(cyc)-1
	   pFrame(v)=758 : pY#(v)=pInitY#(cyc)-45 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+2 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-2 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-2 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+2 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=>60 And pAnimTim(cyc)<90  ;change dir
	   If cLeft(cyc)=1 Then pInitDir(cyc)=1
	   If cRight(cyc)=1 Then pInitDir(cyc)=0
	  EndIf 
	  randy=Rnd(0,attSkl(cyc)/20) ;fuck up
	  If pAnimTim(cyc)=80 And randy=0 
	   pHP(cyc)=0 : pHP(v)=0 : pY#(cyc)=Rnd(pInitY#(cyc),pInitY#(cyc)+5) : pY#(v)=Rnd(pInitY#(cyc)-10,pInitY#(cyc))
	   pDir(cyc)=Rnd(0,1) : pDir(v)=Rnd(0,1) : Pop(v,Rnd(2,5),Rnd(0.1,Float(attPop(v))/100)) : pAnimTim(cyc)=0 
	  EndIf
	  If pAnimTim(cyc)>90 ;frame 5
	   pFrame(cyc)=762 : pY#(cyc)=pInitY#(cyc)+20 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=833 : pY#(v)=pInitY#(cyc)-40 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-3 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+13 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+3 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-13 : pDir(v)=0
	   EndIf
	  EndIf 
	  If pAnimTim(cyc)=105 And pGrappling(cyc)>0 ;impact
	   PlaySound sFall : PlaySound sPain(2) : PlaySound sImpact
	   pHP(v)=0 : pHealth(v)=pHealth(v)-8 : pDown(v)=1 : pDT(v)=(200-pHealth(v))*3 : MoveSmash(v,pInitY#(cyc))
	   pHeat(cyc)=pHeat(cyc)+7 : pHeat(v)=pHeat(v)-5 : Pop(cyc,Rnd(2,5),Rnd(0.4,Float(attPop(cyc))/100)) : pDeadFrame(v)=370
	   If pSpecial(cyc)=1 Then pHealth(v)=pHealth(v)-5 : pDT(v)=pDT(v)+(200-pHealth(v)) : pSpecialTim(cyc)=pSpecialTim(cyc)-300 : pSpecialTim(cyc)=pSpecialTim(cyc)-300
	  EndIf
	  If pAnimTim(cyc)>105 ;frame 6
	   pFrame(cyc)=761 : pY#(cyc)=pInitY#(cyc)+20 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=845 : pY#(v)=pInitY#(cyc)+16 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-3 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+39 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+3 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-39 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>125 ;leave 
	   pFrame(cyc)=402 : pAnim(cyc)=27 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=372 : pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf
	 ;------------ NOTHERN LIGHTS ---------------------------
	 If pAnim(cyc)=128
	  v=pGrappling(cyc) : pReady(cyc)=0 : pZ(cyc)=pInitZ(cyc)
	  pFrame(cyc)=700 : wX#(cyc)=pInitX#(cyc) : pY#(cyc)=pInitY#(cyc) : pDir(cyc)=pInitDir(cyc)
	  pFrame(v)=710 : wX#(v)=pInitX#(v) : pY#(v)=pInitY#(v) : pDir(v)=pInitDir(v)
	  If pAnimTim(cyc)>10 ;frame 1
	   pFrame(cyc)=792 : pY#(cyc)=pInitY#(cyc)+22 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=724 : pY#(v)=pInitY#(cyc)+2 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+10 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+39 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-10 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-39 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>30 ;frame 2
	   pFrame(cyc)=764 : pY#(cyc)=pInitY#(cyc)+20 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=869 : pY#(v)=pInitY#(cyc)-60 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-15 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-36 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+15 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+36 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>50 ;frame 3
	   pFrame(cyc)=842 : pY#(cyc)=pInitY#(cyc)-11 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=858 : pY#(v)=pInitY#(cyc)+4 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-44 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-83 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+44 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+83 : pDir(v)=0
	   EndIf
	  EndIf
	  randy=Rnd(0,attSkl(cyc)/10) ;fuck up
	  If pAnimTim(cyc)=45 And randy=0 
	   pHP(cyc)=0 : pHP(v)=0 : pY#(cyc)=Rnd(pInitY#(cyc),pInitY#(cyc)+5) : pY#(v)=Rnd(pInitY#(cyc)-10,pInitY#(cyc))
	   pDir(cyc)=Rnd(0,1) : pDir(v)=Rnd(0,1) : Pop(v,Rnd(2,5),Rnd(0.1,Float(attPop(v))/100)) : pAnimTim(cyc)=0 
	  EndIf
	  If pAnimTim(cyc)=50 And pGrappling(cyc)>0 ;impact
	   PlaySound sImpact : PlaySound sFall : PlaySound sPain(2)
	   pHP(v)=0 : pHealth(v)=pHealth(v)-6 : pDown(v)=1 : pDT(v)=(200-pHealth(v))*3 : MoveSmash(v,pInitY#(cyc))
	   pHeat(cyc)=pHeat(cyc)+7 : pHeat(v)=pHeat(v)-5 : Pop(cyc,Rnd(2,5),Rnd(0.1,Float(attPop(cyc))/100)) : pDeadFrame(v)=370
	  EndIf
	  If pAnimTim(cyc)>75 ;leave 
	   pFrame(cyc)=370 : pAnim(cyc)=26 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=372 : pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf
	 ;------------ FLAPJACK ---------------------------
	 If pAnim(cyc)=129
	  v=pGrappling(cyc) : pReady(cyc)=0 : pZ(cyc)=pInitZ(cyc)
	  pFrame(cyc)=700 : wX#(cyc)=pInitX#(cyc) : pY#(cyc)=pInitY#(cyc) : pDir(cyc)=pInitDir(cyc)
	  pFrame(v)=710 : wX#(v)=pInitX#(v) : pY#(v)=pInitY#(v) : pDir(v)=pInitDir(v)
	  If pAnimTim(cyc)>10 ;frame 1
	   pFrame(cyc)=792 : pY#(cyc)=pInitY#(cyc)+22 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=724 : pY#(v)=pInitY#(cyc)+2 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+10 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+39 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-10 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-39 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>30 ;frame 2
	   pFrame(cyc)=720 : pY#(cyc)=pInitY#(cyc)+2 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=736 : pY#(v)=pInitY#(cyc)-24 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+6 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+19 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-6 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-19 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=>30 And pAnimTim(cyc)<50  ;change dir
	   If cLeft(cyc)=1 Then pInitDir(cyc)=0
	   If cRight(cyc)=1 Then pInitDir(cyc)=1
	  EndIf
	  If pAnimTim(cyc)>50 ;frame 3
	   pFrame(cyc)=764 : pY#(cyc)=pInitY#(cyc)+21 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=864 : pY#(v)=pInitY#(cyc)-56 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-15 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-42 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+15 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+42 : pDir(v)=0
	   EndIf
	  EndIf
	  randy=Rnd(0,attSkl(cyc)/10) ;fuck up
	  If pAnimTim(cyc)=50 And randy=0 
	   pHP(cyc)=0 : pHP(v)=0 : pY#(cyc)=Rnd(pInitY#(cyc),pInitY#(cyc)+5) : pY#(v)=Rnd(pInitY#(cyc)-10,pInitY#(cyc))
	   pDir(cyc)=Rnd(0,1) : pDir(v)=Rnd(0,1) : Pop(v,Rnd(2,5),Rnd(0.1,Float(attPop(v))/100)) : pAnimTim(cyc)=0 
	  EndIf
	  If pAnimTim(cyc)>65 ;frame 4
	   pFrame(cyc)=833 : pY#(cyc)=pInitY#(cyc)-18 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=885 : pY#(v)=pInitY#(cyc)-28 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-51 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-93 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+51 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+93 : pDir(v)=0
	   EndIf
	  EndIf 
	  If pAnimTim(cyc)=75 And pGrappling(cyc)>0 ;impact
	   PlaySound sImpact : PlaySound sFall : PlaySound sPain(3) : Blade(v,20)
	   pHP(v)=0 : pHealth(v)=pHealth(v)-6 : pDown(v)=1 : pDT(v)=(200-pHealth(v))*3 : MoveSmash(v,pInitY#(cyc))
	   pHeat(cyc)=pHeat(cyc)+7 : pHeat(v)=pHeat(v)-5 : Pop(cyc,Rnd(2,5),Rnd(0.1,Float(attPop(cyc))/100)) : pDeadFrame(v)=375
	   If pSpecial(cyc)=1 Then pHealth(v)=pHealth(v)-5 : pDT(v)=pDT(v)+(200-pHealth(v)) : pSpecialTim(cyc)=pSpecialTim(cyc)-300 : pSpecialTim(cyc)=pSpecialTim(cyc)-300
	  EndIf
	  If pAnimTim(cyc)>75 ;frame 5
	   pFrame(cyc)=833 : pY#(cyc)=pInitY#(cyc)+7 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=869 : pY#(v)=pInitY#(cyc)-14 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-71 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-123 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+71 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+123 : pDir(v)=0
	   EndIf
	  EndIf 
	  If pAnimTim(cyc)>95 ;leave 
	   pFrame(cyc)=370 : pAnim(cyc)=26 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=372 : pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   If pInitDir(cyc)=0 Then pDir(v)=0 Else pDir(v)=1
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf
	 ;------------ BULLDOG ---------------------------
	 If pAnim(cyc)=130
	  v=pGrappling(cyc) : pReady(cyc)=0 : pZ(cyc)=pInitZ(cyc)
	  pFrame(cyc)=700 : wX#(cyc)=pInitX#(cyc) : pY#(cyc)=pInitY#(cyc) : pDir(cyc)=pInitDir(cyc)
	  pFrame(v)=710 : wX#(v)=pInitX#(v) : pY#(v)=pInitY#(v) : pDir(v)=pInitDir(v)
	  If pAnimTim(cyc)>10 ;frame 1
	   pFrame(cyc)=732 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=727 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+3 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+34 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-3 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-34 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>30 ;frame 2
	   pFrame(cyc)=732 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=727 : pY#(v)=pInitY#(cyc)-1 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+3 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+27 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-3 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-27 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>50 ;frame 3
	   pFrame(cyc)=737 : pY#(cyc)=pInitY#(cyc)-28 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=778 : pY#(v)=pInitY#(cyc)-25 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-12 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+9 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+12 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-9 : pDir(v)=0
	   EndIf
	  EndIf
	  randy=Rnd(0,attSkl(cyc)/10) ;fuck up
	  If pAnimTim(cyc)=65 And randy=0 
	   pHP(cyc)=0 : pHP(v)=0 : pY#(cyc)=Rnd(pInitY#(cyc),pInitY#(cyc)+5) : pY#(v)=Rnd(pInitY#(cyc)-10,pInitY#(cyc))
	   pDir(cyc)=Rnd(0,1) : pDir(v)=Rnd(0,1) : Pop(v,Rnd(2,5),Rnd(0.1,Float(attPop(v))/100)) : pAnimTim(cyc)=0 
	  EndIf
	  If pAnimTim(cyc)>65 ;frame 4
	   pFrame(cyc)=754 : pY#(cyc)=pInitY#(cyc)+6 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=876 : pY#(v)=pInitY#(cyc)-30 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-46 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-15 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+46 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+15 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=75 And pGrappling(cyc)>0 ;impact
	   PlaySound sImpact : PlaySound sPain(2) : pDeadFrame(v)=375 : PlaySound sFall : MoveSmash(cyc,pInitY#(cyc)) : MoveSmash(v,pInitY#(cyc))
	   pHP(v)=0 : pHealth(v)=pHealth(v)-5 : pDown(v)=1 : pDT(v)=(200-pHealth(v))*3 : Blade(v,20)
	   pHeat(cyc)=pHeat(cyc)+7 : pHeat(v)=pHeat(v)-5 : Pop(cyc,Rnd(2,5),Rnd(0.1,Float(attPop(cyc))/100)) 
	   If pSpecial(cyc)=1 Then pHealth(v)=pHealth(v)-5 : pDT(v)=pDT(v)+(200-pHealth(v)) : pSpecialTim(cyc)=pSpecialTim(cyc)-300 : pSpecialTim(cyc)=pSpecialTim(cyc)-300
	  EndIf
	  If pAnimTim(cyc)>75 ;frame 5
	   pFrame(cyc)=817 : pY#(cyc)=pInitY#(cyc)+48 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=886 : pY#(v)=pInitY#(cyc)+14 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-69 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-44 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+69 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+44 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>95 ;leave 
	   pFrame(cyc)=402 : pAnim(cyc)=27 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=370 : pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   If pInitDir(cyc)=0 Then pDir(v)=0 Else pDir(v)=1
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf
	 ;------------ NECKBREAKER ---------------------------
	 If pAnim(cyc)=131
	  v=pGrappling(cyc) : pReady(cyc)=0 : pZ(cyc)=pInitZ(cyc)
	  pFrame(cyc)=700 : wX#(cyc)=pInitX#(cyc) : pY#(cyc)=pInitY#(cyc) : pDir(cyc)=pInitDir(cyc)
	  pFrame(v)=710 : wX#(v)=pInitX#(v) : pY#(v)=pInitY#(v) : pDir(v)=pInitDir(v)
	  If pAnimTim(cyc)>10 ;frame 1
	   pFrame(cyc)=725 : pY#(cyc)=pInitY#(cyc)+3 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=724 : pY#(v)=pInitY#(cyc)+7 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+1 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+46 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-1 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-46 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>30 ;frame 2
	   pFrame(cyc)=730 : pY#(cyc)=pInitY#(cyc)+3 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=729 : pY#(v)=pInitY#(cyc)-1 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-2 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+29 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)+2 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-29 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>45 ;frame 3
	   pFrame(cyc)=747 : pY#(cyc)=pInitY#(cyc)+2 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=729 : pY#(v)=pInitY#(cyc)-10 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-11 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+17 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)+11 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-17 : pDir(v)=1
	   EndIf
	  EndIf
	  randy=Rnd(0,attSkl(cyc)/10) ;fuck up
	  If pAnimTim(cyc)=60 And randy=0 
	   pHP(cyc)=0 : pHP(v)=0 : pY#(cyc)=Rnd(pInitY#(cyc),pInitY#(cyc)+5) : pY#(v)=Rnd(pInitY#(cyc)-10,pInitY#(cyc))
	   pDir(cyc)=Rnd(0,1) : pDir(v)=Rnd(0,1) : Pop(v,Rnd(2,5),Rnd(0.1,Float(attPop(v))/100)) : pAnimTim(cyc)=0 
	  EndIf
	  If pAnimTim(cyc)>60 ;frame 4
	   pFrame(cyc)=765 : pY#(cyc)=pInitY#(cyc)+10 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=729 : pY#(v)=pInitY#(cyc)-2 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-26 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+4 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)+26 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-4 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=70 And pGrappling(cyc)>0 ;impact
	   PlaySound sImpact : PlaySound sPain(2) : pDeadFrame(v)=375 : PlaySound sFall : MoveSmash(cyc,pInitY#(cyc)) : MoveSmash(v,pInitY#(cyc))
	   pHP(v)=0 : pHealth(v)=pHealth(v)-5 : pDown(v)=1 : pDT(v)=(200-pHealth(v))*3
	   pHeat(cyc)=pHeat(cyc)+7 : pHeat(v)=pHeat(v)-8 : Pop(cyc,Rnd(2,5),Rnd(0.1,Float(attPop(cyc))/100)) 
	   If pSpecial(cyc)=1 Then pHealth(v)=pHealth(v)-5 : pDT(v)=pDT(v)+(200-pHealth(v)) : pSpecialTim(cyc)=pSpecialTim(cyc)-300 : pSpecialTim(cyc)=pSpecialTim(cyc)-300
	  EndIf
	  If pAnimTim(cyc)>70 ;frame 5
	   pFrame(cyc)=816 : pY#(cyc)=pInitY#(cyc)+48 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=814 : pY#(v)=pInitY#(cyc)+44 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-49 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-13 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)+49 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+13 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>90 ;frame 6
	   pFrame(cyc)=819 : pY#(cyc)=pInitY#(cyc)+48 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=824 : pY#(v)=pInitY#(cyc)+16 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-49 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-20 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)+49 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+20 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>100 ;leave 
	   pFrame(cyc)=402 : pAnim(cyc)=27 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=370 : pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf
	 ;------------ SWINGING NECKBREAKER ---------------------------
	 If pAnim(cyc)=132
	  v=pGrappling(cyc) : pReady(cyc)=0 : pZ(cyc)=pInitZ(cyc)
	  pFrame(cyc)=700 : wX#(cyc)=pInitX#(cyc) : pY#(cyc)=pInitY#(cyc) : pDir(cyc)=pInitDir(cyc)
	  pFrame(v)=710 : wX#(v)=pInitX#(v) : pY#(v)=pInitY#(v) : pDir(v)=pInitDir(v)
	  If pAnimTim(cyc)>10 ;frame 1
	   pFrame(cyc)=726 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=908 : pY#(v)=pInitY#(cyc)+1 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+4 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+53 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-4 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-53 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>30 ;frame 2
	   pFrame(cyc)=837 : pY#(cyc)=pInitY#(cyc)-52 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=839 : pY#(v)=pInitY#(cyc)-44 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+10 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+39 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-10 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-39 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>40 ;frame 3
	   pFrame(cyc)=860 : pY#(cyc)=pInitY#(cyc)-20 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=835 : pY#(v)=pInitY#(cyc)-37 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-4 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+44 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)+4 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-44 : pDir(v)=1
	   EndIf
	  EndIf
	  randy=Rnd(0,attSkl(cyc)/10) ;fuck up
	  If pAnimTim(cyc)=30 And randy=0 
	   pHP(cyc)=0 : pHP(v)=0 : pY#(cyc)=Rnd(pInitY#(cyc),pInitY#(cyc)+5) : pY#(v)=Rnd(pInitY#(cyc)-10,pInitY#(cyc))
	   pDir(cyc)=Rnd(0,1) : pDir(v)=Rnd(0,1) : Pop(v,Rnd(2,5),Rnd(0.1,Float(attPop(v))/100)) : pAnimTim(cyc)=0 
	  EndIf
	  If pAnimTim(cyc)>50 ;frame 4
	   pFrame(cyc)=860 : pY#(cyc)=pInitY#(cyc)+18 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=836 : pY#(v)=pInitY#(cyc)+14 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-10 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+48 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)+10 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-48 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=50 And pGrappling(cyc)>0 ;impact
	   PlaySound sImpact : PlaySound sPain(2) : pDeadFrame(v)=375 : PlaySound sFall : MoveSmash(cyc,pInitY#(cyc)) : MoveSmash(v,pInitY#(cyc))
	   pHP(v)=0 : pHealth(v)=pHealth(v)-5 : pDown(v)=1 : pDT(v)=(200-pHealth(v))*2
	   pHeat(cyc)=pHeat(cyc)+7 : pHeat(v)=pHeat(v)-8 : Pop(cyc,Rnd(2,5),Rnd(0.1,Float(attPop(cyc))/100)) 
	  EndIf
	  If pAnimTim(cyc)>70 ;leave 
	   pFrame(cyc)=372 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=370 : pY#(v)=pInitY#(cyc)
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	  EndIf
	  If pAnimTim(cyc)>85 ;leave 
	   pFrame(cyc)=402 : pAnim(cyc)=27 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=372 : pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf
	 ;------------ STUNGUN ---------------------------
	 If pAnim(cyc)=133
	  v=pGrappling(cyc) : pReady(cyc)=0 : pZ(cyc)=pInitZ(cyc)
	  pFrame(cyc)=700 : wX#(cyc)=pInitX#(cyc) : pY#(cyc)=pInitY#(cyc) : pDir(cyc)=pInitDir(cyc)
	  pFrame(v)=710 : wX#(v)=pInitX#(v) : pY#(v)=pInitY#(v) : pDir(v)=pInitDir(v)
	  If pAnimTim(cyc)>10 ;frame 1
	   pFrame(cyc)=720 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=724 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+39 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-39 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>30 ;frame 2
	   pFrame(cyc)=727 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=908 : pY#(v)=pInitY#(cyc)+2 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+42 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-42 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>50 ;frame 3
	   pFrame(cyc)=728 : pY#(cyc)=pInitY#(cyc)+1 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=904 : pY#(v)=pInitY#(cyc)-54 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+2 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+7 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-2 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-7 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>60 ;frame 4
	   pFrame(cyc)=730 : pY#(cyc)=pInitY#(cyc)+1 : pZ(cyc)=pInitZ(cyc)-1
	   pFrame(v)=758 : pY#(v)=pInitY#(cyc)-45 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+2 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-2 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-2 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+2 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=>60 And pAnimTim(cyc)<80  ;change dir
	   If cLeft(cyc)=1 Then pInitDir(cyc)=0
	   If cRight(cyc)=1 Then pInitDir(cyc)=1
	  EndIf
	  randy=Rnd(0,attStr(cyc)/20) ;fuck up
	  If pAnimTim(cyc)=80 And randy=0 
	   pHP(cyc)=0 : pHP(v)=0 : pY#(cyc)=Rnd(pInitY#(cyc),pInitY#(cyc)+5) : pY#(v)=Rnd(pInitY#(cyc)-10,pInitY#(cyc))
	   pDir(cyc)=Rnd(0,1) : pDir(v)=Rnd(0,1) : Pop(v,Rnd(2,5),Rnd(0.1,Float(attPop(v))/100)) : pAnimTim(cyc)=0 
	  EndIf
	  If pAnimTim(cyc)>80 ;frame 5
	   pFrame(cyc)=764 : pY#(cyc)=pInitY#(cyc)-3 : pZ(cyc)=pInitZ(cyc)-1
	   pFrame(v)=778 : pY#(v)=pInitY#(cyc)-50 : pZ(v)=pInitZ(cyc)+1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-16 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-32 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+16 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+32 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>90 ;frame 6
	   pFrame(cyc)=833 : pY#(cyc)=pInitY#(cyc)-18 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=885 : pY#(v)=pInitY#(cyc)-28 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-31 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-73 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+31 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+73 : pDir(v)=0
	   EndIf
	  EndIf 
	  If pAnimTim(cyc)=100 And pGrappling(cyc)>0 ;impact
	   PlaySound sImpact : PlaySound sFall : PlaySound sPain(3) : Blade(v,20)
	   pHP(v)=0 : pHealth(v)=pHealth(v)-8 : pDown(v)=1 : pDT(v)=(200-pHealth(v))*3 : MoveSmash(v,pInitY#(cyc))
	   pHeat(cyc)=pHeat(cyc)+7 : pHeat(v)=pHeat(v)-5 : Pop(cyc,Rnd(2,5),Rnd(0.1,Float(attPop(cyc))/100)) : pDeadFrame(v)=375
	   If pSpecial(cyc)=1 Then pHealth(v)=pHealth(v)-5 : pDT(v)=pDT(v)+(200-pHealth(v)) : pSpecialTim(cyc)=pSpecialTim(cyc)-300 : pSpecialTim(cyc)=pSpecialTim(cyc)-300
	  EndIf
	  If pAnimTim(cyc)>100 ;frame 7
	   pFrame(cyc)=833 : pY#(cyc)=pInitY#(cyc)+7 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=869 : pY#(v)=pInitY#(cyc)-14 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-51 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-103 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+51 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+103 : pDir(v)=0
	   EndIf
	  EndIf 
	  If pAnimTim(cyc)>120 ;leave 
	   pFrame(cyc)=370 : pAnim(cyc)=26 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=372 : pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   If pInitDir(cyc)=0 Then pDir(v)=0 Else pDir(v)=1
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf
	 ;------------ DRAGON SCREW ---------------------------
	 If pAnim(cyc)=134
	  v=pGrappling(cyc) : pReady(cyc)=0 : pZ(cyc)=pInitZ(cyc)
	  pFrame(cyc)=700 : wX#(cyc)=pInitX#(cyc) : pY#(cyc)=pInitY#(cyc) : pDir(cyc)=pInitDir(cyc)
	  pFrame(v)=710 : wX#(v)=pInitX#(v) : pY#(v)=pInitY#(v) : pDir(v)=pInitDir(v)
	  If pAnimTim(cyc)>10 ;frame 1
	   pFrame(cyc)=726 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)
	   pFrame(v)=749 : pY#(v)=pInitY#(cyc)+2 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+59 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-59 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>30 ;frame 2
	   pFrame(cyc)=769 : pY#(cyc)=pInitY#(cyc)+10 : pZ(cyc)=pInitZ(cyc)
	   pFrame(v)=750 : pY#(v)=pInitY#(cyc)+2 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+8 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+59 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-8 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-59 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>40 ;frame 3
	   pFrame(cyc)=860 : pY#(cyc)=pInitY#(cyc)-14 : pZ(cyc)=pInitZ(cyc)
	   pFrame(v)=752 : pY#(v)=pInitY#(cyc)+2 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+32 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+78 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-32 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-78 : pDir(v)=0
	   EndIf
	  EndIf
	  randy=Rnd(0,attAgl(cyc)/10) ;fuck up
	  If pAnimTim(cyc)=50 And randy=0 
	   pHP(cyc)=0 : pHP(v)=0 : pY#(cyc)=Rnd(pInitY#(cyc),pInitY#(cyc)+5) : pY#(v)=Rnd(pInitY#(cyc)-10,pInitY#(cyc))
	   pDir(cyc)=Rnd(0,1) : pDir(v)=Rnd(0,1) : Pop(v,Rnd(2,5),Rnd(0.1,Float(attPop(v))/100)) : pAnimTim(cyc)=0 
	  EndIf
	  If pAnimTim(cyc)>50 ;frame 4
	   pFrame(cyc)=875 : pY#(cyc)=pInitY#(cyc)-20 : pZ(cyc)=pInitZ(cyc)
	   pFrame(v)=867 : pY#(v)=pInitY#(cyc)-9 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+41 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+89 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-41 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-89 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=60 And pGrappling(cyc)>0 ;impact
	   PlaySound sImpact : PlaySound sFall : PlaySound sPain(2) : pDeadFrame(v)=370
	   pHP(v)=0 : pHealth(v)=pHealth(v)-5 : pDown(v)=1 : pDT(v)=(200-pHealth(v))*2 : MoveSmash(v,pInitY#(cyc))
	   pHeat(cyc)=pHeat(cyc)+7 : pHeat(v)=pHeat(v)-5 : Pop(cyc,Rnd(2,5),Rnd(0.1,Float(attPop(cyc))/100)) : pDeadFrame(v)=370
	  EndIf
	  If pAnimTim(cyc)>60 ;frame 5
	   pFrame(cyc)=876 : pY#(cyc)=pInitY#(cyc)-2 : pZ(cyc)=pInitZ(cyc)
	   pFrame(v)=861 : pY#(v)=pInitY#(cyc)+14 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+46 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+103 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-46 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-103 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>80 ;leave 
	   pFrame(cyc)=402 : pAnim(cyc)=27 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=372 : pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   If pInitDir(cyc)=0 Then pDir(v)=1 Else pDir(v)=0
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf
	 ;------------ SIDE DRAGON SCREW ---------------------------
	 If pAnim(cyc)=135
	  v=pGrappling(cyc) : pReady(cyc)=0 : pZ(cyc)=pInitZ(cyc)
	  pFrame(cyc)=700 : wX#(cyc)=pInitX#(cyc) : pY#(cyc)=pInitY#(cyc) : pDir(cyc)=pInitDir(cyc)
	  pFrame(v)=710 : wX#(v)=pInitX#(v) : pY#(v)=pInitY#(v) : pDir(v)=pInitDir(v)
	  If pAnimTim(cyc)>10 ;frame 1
	   pFrame(cyc)=726 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)
	   pFrame(v)=749 : pY#(v)=pInitY#(cyc)+2 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+59 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-59 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>30 ;frame 2
	   pFrame(cyc)=792 : pY#(cyc)=pInitY#(cyc)+20 : pZ(cyc)=pInitZ(cyc)
	   pFrame(v)=752 : pY#(v)=pInitY#(cyc)-1 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-3 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+36 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+3 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-36 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>43 ;frame 3
	   pFrame(cyc)=788 : pY#(cyc)=pInitY#(cyc)+20 : pZ(cyc)=pInitZ(cyc)
	   pFrame(v)=746 : pY#(v)=pInitY#(cyc)-7 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+1 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-42 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-1 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+42 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=58 And pGrappling(cyc)>0 ;impact
	   PlaySound sImpact : PlaySound sFall : PlaySound sPain(2) : pDeadFrame(v)=370
	   pHP(v)=0 : pHealth(v)=pHealth(v)-5 : pDown(v)=1 : pDT(v)=(200-pHealth(v))*2 : MoveSmash(v,pInitY#(cyc))
	   pHeat(cyc)=pHeat(cyc)+7 : pHeat(v)=pHeat(v)-5 : Pop(cyc,Rnd(2,5),Rnd(0.1,Float(attPop(cyc))/100)) : pDeadFrame(v)=370
	  EndIf
	  If pAnimTim(cyc)>58 ;frame 4
	   pFrame(cyc)=795 : pY#(cyc)=pInitY#(cyc)+20 : pZ(cyc)=pInitZ(cyc)
	   pFrame(v)=828 : pY#(v)=pInitY#(cyc)-1 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+1 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-55 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-1 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+55 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>70 ;leave 
	   pFrame(cyc)=402 : pAnim(cyc)=27 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=372 : pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf
	 ;------------ ENZIGURI ---------------------------
	 If pAnim(cyc)=136
	  v=pGrappling(cyc) : pReady(cyc)=0 : pZ(cyc)=pInitZ(cyc)
	  pFrame(cyc)=700 : wX#(cyc)=pInitX#(cyc) : pY#(cyc)=pInitY#(cyc) : pDir(cyc)=pInitDir(cyc)
	  pFrame(v)=710 : wX#(v)=pInitX#(v) : pY#(v)=pInitY#(v) : pDir(v)=pInitDir(v)
	  If pAnimTim(cyc)>10 ;frame 1
	   pFrame(cyc)=749 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)
	   pFrame(v)=727 : pY#(v)=pInitY#(cyc)+1 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+1 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+55 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-1 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-55 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>30 ;frame 2
	   pFrame(cyc)=749 : pY#(cyc)=pInitY#(cyc)+2 : pZ(cyc)=pInitZ(cyc)
	   pFrame(v)=726 : pY#(v)=pInitY#(cyc)+1 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+1 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+55 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-1 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-55 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>50 ;frame 3
	   pFrame(cyc)=152 : pY#(cyc)=pInitY#(cyc)-3 : pZ(cyc)=pInitZ(cyc)-1
	   pFrame(v)=726 : pY#(v)=pInitY#(cyc)+2 : pZ(v)=pInitZ(cyc)
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+19 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+62 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-19 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-62 : pDir(v)=0
	   EndIf
	  EndIf
	  randy=Rnd(0,attAgl(cyc)/10) ;fuck up
	  If pAnimTim(cyc)=60 And randy=0 
	   pHP(cyc)=0 : pHP(v)=0 : pY#(cyc)=Rnd(pInitY#(cyc),pInitY#(cyc)+5) : pY#(v)=Rnd(pInitY#(cyc)-10,pInitY#(cyc))
	   pDir(cyc)=Rnd(0,1) : pDir(v)=Rnd(0,1) : Pop(v,Rnd(2,5),Rnd(0.1,Float(attPop(v))/100)) : pAnimTim(cyc)=0 
	  EndIf
	  If pAnimTim(cyc)>65 ;frame 4
	   pFrame(cyc)=259 : pY#(cyc)=pInitY#(cyc)-2 : pZ(cyc)=pInitZ(cyc)-1
	   pFrame(v)=306 : pY#(v)=pInitY#(cyc)+4 : pZ(v)=pInitZ(cyc)
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+16 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+62 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-16 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-62 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=65 And pGrappling(cyc)>0 ;impact
	   PlaySound sHit(2) : PlaySound sPain(2) : pDeadFrame(v)=375 : Blade(v,20)
	   pHP(v)=0 : pHealth(v)=pHealth(v)-5 : pDown(v)=1 : pDT(v)=(200-pHealth(v))*2
	   pHeat(cyc)=pHeat(cyc)+7 : pHeat(v)=pHeat(v)-5 : Pop(cyc,Rnd(2,5),Rnd(0.1,Float(attPop(cyc))/100))
	   If pSpecial(cyc)=1 Then pHealth(v)=pHealth(v)-5 : pDT(v)=pDT(v)+(200-pHealth(v)) : pSpecialTim(cyc)=pSpecialTim(cyc)-300
	  EndIf
	  If pAnimTim(cyc)>80 ;frame 5
	   pFrame(cyc)=262 : pY#(cyc)=pInitY#(cyc)+25 : pZ(cyc)=pInitZ(cyc)-1
	   pFrame(v)=360 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+15 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+59 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-15 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-59 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=81 And pGrappling(cyc)>0 ;fall
	   PlaySound sFall : MoveSmash(cyc,pInitY#(cyc)) : MoveSmash(v,pInitY#(cyc))
	  EndIf
	  If pAnimTim(cyc)>90 ;leave 
	   pFrame(cyc)=402 : pAnim(cyc)=27 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=372 : pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf
	 ;------------ SIDE BACKBREAKER ---------------------------
	 If pAnim(cyc)=137
	  v=pGrappling(cyc) : pReady(cyc)=0 : pZ(cyc)=pInitZ(cyc)
	  pFrame(cyc)=700 : wX#(cyc)=pInitX#(cyc) : pY#(cyc)=pInitY#(cyc) : pDir(cyc)=pInitDir(cyc)
	  pFrame(v)=710 : wX#(v)=pInitX#(v) : pY#(v)=pInitY#(v) : pDir(v)=pInitDir(v)
	  If pAnimTim(cyc)>10 ;frame 1
	   pFrame(cyc)=793 : pY#(cyc)=pInitY#(cyc)+20 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=735 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+3 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+34 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-3 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-34 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>30 ;frame 2
	   pFrame(cyc)=727 : pY#(cyc)=pInitY#(cyc)+2 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=747 : pY#(v)=pInitY#(cyc)+6 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+3 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+16 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-3 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-16 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>50 ;frame 3
	   pFrame(cyc)=720 : pY#(cyc)=pInitY#(cyc)+2 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=860 : pY#(v)=pInitY#(cyc)-44 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+3 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+6 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-3 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-6 : pDir(v)=1
	   EndIf
	  EndIf
	  randy=Rnd(0,attSkl(cyc)/10) ;fuck up
	  If pAnimTim(cyc)=80 And randy=0 
	   pHP(cyc)=0 : pHP(v)=0 : pY#(cyc)=Rnd(pInitY#(cyc),pInitY#(cyc)+5) : pY#(v)=Rnd(pInitY#(cyc)-10,pInitY#(cyc))
	   pDir(cyc)=Rnd(0,1) : pDir(v)=Rnd(0,1) : Pop(v,Rnd(2,5),Rnd(0.1,Float(attPop(v))/100)) : pAnimTim(cyc)=0 
	  EndIf
	  If pAnimTim(cyc)>80 ;frame 4
	   pFrame(cyc)=746 : pY#(cyc)=pInitY#(cyc)+2 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=857 : pY#(v)=pInitY#(cyc)-52 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+3 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+10 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-3 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-10 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=100 And pGrappling(cyc)>0 ;impact
	   PlaySound sImpact : PlaySound sPain(2)
	   pHP(v)=0 : pHealth(v)=pHealth(v)-6 : pDown(v)=1 : pDT(v)=(200-pHealth(v))*3
	   pHeat(cyc)=pHeat(cyc)+7 : pHeat(v)=pHeat(v)-5 : Pop(cyc,Rnd(2,5),Rnd(0.1,Float(attPop(cyc))/100)) : pDeadFrame(v)=370
	  EndIf
	  If pAnimTim(cyc)>100 ;frame 5
	   pFrame(cyc)=788 : pY#(cyc)=pInitY#(cyc)+20 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=842 : pY#(v)=pInitY#(cyc)-22 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+3 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+4 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-3 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-4 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=120 And pGrappling(cyc)>0 ;impact
	   PlaySound sFall : MoveSmash(v,pInitY#(cyc))
	  EndIf
	  If pAnimTim(cyc)>120 ;frame 6
	   pFrame(cyc)=795 : pY#(cyc)=pInitY#(cyc)+20 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=824 : pY#(v)=pInitY#(cyc)+16 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+3 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+2 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-3 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-2 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>135 ;leave 
	   pFrame(cyc)=402 : pAnim(cyc)=27 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=372 : pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf
	 ;------------ SIDE SLAM ---------------------------
	 If pAnim(cyc)=138
	  v=pGrappling(cyc) : pReady(cyc)=0 : pZ(cyc)=pInitZ(cyc)
	  pFrame(cyc)=700 : wX#(cyc)=pInitX#(cyc) : pY#(cyc)=pInitY#(cyc) : pDir(cyc)=pInitDir(cyc)
	  pFrame(v)=710 : wX#(v)=pInitX#(v) : pY#(v)=pInitY#(v) : pDir(v)=pInitDir(v)
	  If pAnimTim(cyc)>10 ;frame 1
	   pFrame(cyc)=793 : pY#(cyc)=pInitY#(cyc)+20 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=735 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+3 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+34 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-3 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-34 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>30 ;frame 2
	   pFrame(cyc)=727 : pY#(cyc)=pInitY#(cyc)+2 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=747 : pY#(v)=pInitY#(cyc)+6 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+3 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+16 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-3 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-16 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>50 ;frame 3
	   pFrame(cyc)=720 : pY#(cyc)=pInitY#(cyc)+2 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=860 : pY#(v)=pInitY#(cyc)-44 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+3 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+6 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-3 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-6 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=>50 And pAnimTim(cyc)<80  ;change dir
	   If cLeft(cyc)=1 Then pInitDir(cyc)=1
	   If cRight(cyc)=1 Then pInitDir(cyc)=0
	  EndIf
	  randy=Rnd(0,attSkl(cyc)/10) ;fuck up
	  If pAnimTim(cyc)=70 And randy=0 
	   pHP(cyc)=0 : pHP(v)=0 : pY#(cyc)=Rnd(pInitY#(cyc),pInitY#(cyc)+5) : pY#(v)=Rnd(pInitY#(cyc)-10,pInitY#(cyc))
	   pDir(cyc)=Rnd(0,1) : pDir(v)=Rnd(0,1) : Pop(v,Rnd(2,5),Rnd(0.1,Float(attPop(v))/100)) : pAnimTim(cyc)=0 
	  EndIf
	  If pAnimTim(cyc)>80 ;frame 4
	   pFrame(cyc)=746 : pY#(cyc)=pInitY#(cyc)+2 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=857 : pY#(v)=pInitY#(cyc)-52 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+3 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+10 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-3 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-10 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>100 ;frame 5
	   pFrame(cyc)=754 : pY#(cyc)=pInitY#(cyc)+11 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=836 : pY#(v)=pInitY#(cyc)-35 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+20 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+30 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-30 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-30 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=115 And pGrappling(cyc)>0 ;impact
	   PlaySound sImpact : PlaySound sFall : PlaySound sPain(2)
	   pHP(v)=0 : pHealth(v)=pHealth(v)-8 : pDown(v)=1 : pDT(v)=(200-pHealth(v))*3 : MoveSmash(cyc,pInitY#(cyc)) : MoveSmash(v,pInitY#(cyc))
	   pHeat(cyc)=pHeat(cyc)+7 : pHeat(v)=pHeat(v)-5 : Pop(cyc,Rnd(2,5),Rnd(0.1,Float(attPop(cyc))/100)) : pDeadFrame(v)=370
	   If pSpecial(cyc)=1 Then pHealth(v)=pHealth(v)-5 : pDT(v)=pDT(v)+(200-pHealth(v)) : pSpecialTim(cyc)=pSpecialTim(cyc)-300
	  EndIf
	  If pAnimTim(cyc)>115 ;frame 6
	   pFrame(cyc)=805 : pY#(cyc)=pInitY#(cyc)+48 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=833 : pY#(v)=pInitY#(cyc)+4 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+44 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+47 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-44 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-47 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>135 ;leave 
	   pFrame(cyc)=402 : pAnim(cyc)=27 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=372 : pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf
	 ;------------ GUTWRENCH ---------------------------
	 If pAnim(cyc)=139
	  v=pGrappling(cyc) : pReady(cyc)=0 : pZ(cyc)=pInitZ(cyc)
	  pFrame(cyc)=700 : wX#(cyc)=pInitX#(cyc) : pY#(cyc)=pInitY#(cyc) : pDir(cyc)=pInitDir(cyc)
	  pFrame(v)=710 : wX#(v)=pInitX#(v) : pY#(v)=pInitY#(v) : pDir(v)=pInitDir(v)
	  If pAnimTim(cyc)>10 ;frame 1
	   pFrame(cyc)=793 : pY#(cyc)=pInitY#(cyc)+20 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=735 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+3 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+34 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-3 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-34 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>30 ;frame 2
	   pFrame(cyc)=720 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=876 : pY#(v)=pInitY#(cyc)-44 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+1 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+10 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-1 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-10 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>60 ;frame 3
	   pFrame(cyc)=746 : pY#(cyc)=pInitY#(cyc)+1 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=889 : pY#(v)=pInitY#(cyc)-58 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+7 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc) : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-7 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc) : pDir(v)=0
	   EndIf
	  EndIf
	  randy=Rnd(0,attSkl(cyc)/10) ;fuck up
	  If pAnimTim(cyc)=70 And randy=0 
	   pHP(cyc)=0 : pHP(v)=0 : pY#(cyc)=Rnd(pInitY#(cyc),pInitY#(cyc)+5) : pY#(v)=Rnd(pInitY#(cyc)-10,pInitY#(cyc))
	   pDir(cyc)=Rnd(0,1) : pDir(v)=Rnd(0,1) : Pop(v,Rnd(2,5),Rnd(0.1,Float(attPop(v))/100)) : pAnimTim(cyc)=0 
	  EndIf
	  If pAnimTim(cyc)>80 ;frame 4
	   pFrame(cyc)=800 : pY#(cyc)=pInitY#(cyc)+20 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=876 : pY#(v)=pInitY#(cyc)-16 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+7 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+11 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-7 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-11 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=80 And pGrappling(cyc)>0 ;impact
	   PlaySound sImpact : PlaySound sPain(3)
	   pHP(v)=0 : pHealth(v)=pHealth(v)-6 : pDown(v)=1 : pDT(v)=(200-pHealth(v))*3
	   pHeat(cyc)=pHeat(cyc)+7 : pHeat(v)=pHeat(v)-5 : Pop(cyc,Rnd(2,5),Rnd(0.1,Float(attPop(cyc))/100)) : pDeadFrame(v)=370
	   If pSpecial(cyc)=1 Then pHealth(v)=pHealth(v)-5 : pDT(v)=pDT(v)+(200-pHealth(v)) : pSpecialTim(cyc)=pSpecialTim(cyc)-300
	  EndIf
	  If pAnimTim(cyc)>105 ;frame 5
	   pFrame(cyc)=794 : pY#(cyc)=pInitY#(cyc)+20 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=886 : pY#(v)=pInitY#(cyc)+14 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+7 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+17 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-7 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-17 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=105 And pGrappling(cyc)>0 ;impact
	   PlaySound sFall : MoveSmash(v,pInitY#(cyc))
	  EndIf
	  If pAnimTim(cyc)>120 ;leave 
	   pFrame(cyc)=402 : pAnim(cyc)=27 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=372 : pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   If pInitDir(cyc)=0 Then pDir(v)=0 Else pDir(v)=1
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf
	 ;------------ SUPER SHOULDER BREAKER ---------------------------
	 If pAnim(cyc)=140
	  v=pGrappling(cyc) : pReady(cyc)=0 : pZ(cyc)=pInitZ(cyc)
	  pFrame(cyc)=700 : wX#(cyc)=pInitX#(cyc) : pY#(cyc)=pInitY#(cyc) : pDir(cyc)=pInitDir(cyc)
	  pFrame(v)=710 : wX#(v)=pInitX#(v) : pY#(v)=pInitY#(v) : pDir(v)=pInitDir(v)
	  If pAnimTim(cyc)>10 ;frame 1
	   pFrame(cyc)=720 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=724 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+39 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-39 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>30 ;frame 2
	   pFrame(cyc)=727 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=908 : pY#(v)=pInitY#(cyc)+2 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+42 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-42 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>50 ;frame 3
	   pFrame(cyc)=728 : pY#(cyc)=pInitY#(cyc)+1 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=904 : pY#(v)=pInitY#(cyc)-54 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+2 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+7 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-2 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-7 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>60 ;frame 4
	   pFrame(cyc)=728 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=842 : pY#(v)=pInitY#(cyc)-70 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+3 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-6 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-3 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+6 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=>60 And pAnimTim(cyc)<90  ;change dir
	   If cLeft(cyc)=1 Then pInitDir(cyc)=1
	   If cRight(cyc)=1 Then pInitDir(cyc)=0
	  EndIf
	  randy=Rnd(0,attStr(cyc)/10) ;fuck up
	  If pAnimTim(cyc)=90 And randy=0 
	   pHP(cyc)=0 : pHP(v)=0 : pY#(cyc)=Rnd(pInitY#(cyc),pInitY#(cyc)+5) : pY#(v)=Rnd(pInitY#(cyc)-10,pInitY#(cyc))
	   pDir(cyc)=Rnd(0,1) : pDir(v)=Rnd(0,1) : Pop(v,Rnd(2,5),Rnd(0.1,Float(attPop(v))/100)) : pAnimTim(cyc)=0 
	  EndIf
	  If pAnimTim(cyc)>90 ;frame 5
	   pFrame(cyc)=747 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=843 : pY#(v)=pInitY#(cyc)-82 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+14 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+1 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-14 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-1 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=105 And pGrappling(cyc)>0 ;impact
	   PlaySound sImpact : PlaySound sPain(3)
	   pHP(v)=0 : pHealth(v)=pHealth(v)-9 : pDown(v)=1 : pDT(v)=(200-pHealth(v))*3
	   pHeat(cyc)=pHeat(cyc)+7 : pHeat(v)=pHeat(v)-5 : Pop(cyc,Rnd(2,5),Rnd(0.4,Float(attPop(cyc))/100)) : pDeadFrame(v)=370
	   If pSpecial(cyc)=1 Then pHealth(v)=pHealth(v)-5 : pDT(v)=pDT(v)+(200-pHealth(v)) : pSpecialTim(cyc)=pSpecialTim(cyc)-300
	  EndIf
	  If pAnimTim(cyc)>105 ;frame 6
	   pFrame(cyc)=788 : pY#(cyc)=pInitY#(cyc)+20 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=894 : pY#(v)=pInitY#(cyc)-36 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+28 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+43 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-28 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-43 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>125 ;frame 7
	   pFrame(cyc)=788 : pY#(cyc)=pInitY#(cyc)+20 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=891 : pY#(v)=pInitY#(cyc)-46 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+28 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+43 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-28 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-43 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>135 ;frame 8
	   pFrame(cyc)=795 : pY#(cyc)=pInitY#(cyc)+20 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=873 : pY#(v)=pInitY#(cyc)+3 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+28 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+68 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-28 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-68 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=135 And pGrappling(cyc)>0 ;impact
	   PlaySound sFall : MoveSmash(v,pInitY#(cyc))
	  EndIf
	  If pAnimTim(cyc)>150 ;leave 
	   pFrame(cyc)=402 : pAnim(cyc)=27 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=372 : pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   If pInitDir(cyc)=0 Then pDir(v)=0 Else pDir(v)=1
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf
	 ;------------ CANADIAN BACKBREAKER ---------------------------
	 If pAnim(cyc)=141
	  v=pGrappling(cyc) : pReady(cyc)=0 : pZ(cyc)=pInitZ(cyc)
	  pFrame(cyc)=700 : wX#(cyc)=pInitX#(cyc) : pY#(cyc)=pInitY#(cyc) : pDir(cyc)=pInitDir(cyc)
	  pFrame(v)=710 : wX#(v)=pInitX#(v) : pY#(v)=pInitY#(v) : pDir(v)=pInitDir(v)
	  If pAnimTim(cyc)>10 ;frame 1
	   pFrame(cyc)=720 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=724 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+39 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-39 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>30 ;frame 2
	   pFrame(cyc)=727 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=908 : pY#(v)=pInitY#(cyc)+2 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+42 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-42 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>50 ;frame 3
	   pFrame(cyc)=728 : pY#(cyc)=pInitY#(cyc)+1 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=904 : pY#(v)=pInitY#(cyc)-54 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+2 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+7 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-2 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-7 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>60 ;frame 4
	   pFrame(cyc)=728 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=842 : pY#(v)=pInitY#(cyc)-70 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+3 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-6 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-3 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+6 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=>60 And pAnimTim(cyc)<90  ;change dir
	   If cLeft(cyc)=1 Then pInitDir(cyc)=1
	   If cRight(cyc)=1 Then pInitDir(cyc)=0
	  EndIf
	  randy=Rnd(0,attStr(cyc)/10) ;fuck up
	  If pAnimTim(cyc)=90 And randy=0 
	   pHP(cyc)=0 : pHP(v)=0 : pY#(cyc)=Rnd(pInitY#(cyc),pInitY#(cyc)+5) : pY#(v)=Rnd(pInitY#(cyc)-10,pInitY#(cyc))
	   pDir(cyc)=Rnd(0,1) : pDir(v)=Rnd(0,1) : Pop(v,Rnd(2,5),Rnd(0.1,Float(attPop(v))/100)) : pAnimTim(cyc)=0 
	  EndIf
	  If pAnimTim(cyc)>90 ;frame 5
	   pFrame(cyc)=747 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=856 : pY#(v)=pInitY#(cyc)-82 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+14 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+1 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-14 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-1 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=110 And pGrappling(cyc)>0 ;impact
	   PlaySound sImpact : PlaySound sPain(3)
	   pHP(v)=0 : pHealth(v)=pHealth(v)-9 : pDown(v)=1 : pDT(v)=(200-pHealth(v))*3
	   pHeat(cyc)=pHeat(cyc)+7 : pHeat(v)=pHeat(v)-5 : Pop(cyc,Rnd(2,5),Rnd(0.4,Float(attPop(cyc))/100)) : pDeadFrame(v)=370
	   If pSpecial(cyc)=1 Then pHealth(v)=pHealth(v)-5 : pDT(v)=pDT(v)+(200-pHealth(v)) : pSpecialTim(cyc)=pSpecialTim(cyc)-300
	  EndIf
	  If pAnimTim(cyc)>110 ;frame 6
	   pFrame(cyc)=799 : pY#(cyc)=pInitY#(cyc)+23 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=842 : pY#(v)=pInitY#(cyc)-47 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+28 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+16 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-28 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-16 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>135 ;frame 7
	   pFrame(cyc)=788 : pY#(cyc)=pInitY#(cyc)+20 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=891 : pY#(v)=pInitY#(cyc)-46 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+28 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+43 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-28 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-43 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>145 ;frame 8
	   pFrame(cyc)=795 : pY#(cyc)=pInitY#(cyc)+20 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=873 : pY#(v)=pInitY#(cyc)+3 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+28 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+68 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-28 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-68 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=145 And pGrappling(cyc)>0 ;impact
	   PlaySound sFall : MoveSmash(v,pInitY#(cyc))
	  EndIf
	  If pAnimTim(cyc)>155 ;leave 
	   pFrame(cyc)=402 : pAnim(cyc)=27 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=372 : pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   If pInitDir(cyc)=0 Then pDir(v)=0 Else pDir(v)=1
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf
	 ;------------ SNAPMARE ---------------------------
	 If pAnim(cyc)=142
	  v=pGrappling(cyc) : pReady(cyc)=0 : pZ(cyc)=pInitZ(cyc)
	  pFrame(cyc)=700 : wX#(cyc)=pInitX#(cyc) : pY#(cyc)=pInitY#(cyc) : pDir(cyc)=pInitDir(cyc)
	  pFrame(v)=710 : wX#(v)=pInitX#(v) : pY#(v)=pInitY#(v) : pDir(v)=pInitDir(v)
	  If pAnimTim(cyc)>10 ;frame 1
	   pFrame(cyc)=798 : pY#(cyc)=pInitY#(cyc)+20 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=727 : pY#(v)=pInitY#(cyc)-2 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+7 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+38 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-7 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-38 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>30 ;frame 2
	   pFrame(cyc)=792 : pY#(cyc)=pInitY#(cyc)+20 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=883 : pY#(v)=pInitY#(cyc)-60 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+7 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-7 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-7 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+7 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>45 ;frame 3
	   pFrame(cyc)=793 : pY#(cyc)=pInitY#(cyc)+20 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=904 : pY#(v)=pInitY#(cyc)-31 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+7 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-52 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-7 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+52 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=55 And pGrappling(cyc)>0 ;impact
	   PlaySound sImpact : PlaySound sFall : PlaySound sPain(2) : pDeadFrame(v)=375
	   pHP(v)=0 : pHealth(v)=pHealth(v)-4 : pDown(v)=1 : pDT(v)=(200-pHealth(v))*2 : MoveSmash(v,pInitY#(cyc))
	   pHeat(cyc)=pHeat(cyc)+7 : pHeat(v)=pHeat(v)-5 : Pop(cyc,Rnd(2,5),Rnd(0.1,Float(attPop(cyc))/100))
	  EndIf
	  If pAnimTim(cyc)>55 ;frame 4
	   pFrame(cyc)=795 : pY#(cyc)=pInitY#(cyc)+20 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=860 : pY#(v)=pInitY#(cyc)+12 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+7 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-50 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-7 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+50 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>70 ;leave 
	   pFrame(cyc)=402 : pAnim(cyc)=27 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=372 : pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf
	 ;------------ STEP THRU NECKBREAKER ---------------------------
	 If pAnim(cyc)=143
	  v=pGrappling(cyc) : pReady(cyc)=0 : pZ(cyc)=pInitZ(cyc)
	  pFrame(cyc)=700 : wX#(cyc)=pInitX#(cyc) : pY#(cyc)=pInitY#(cyc) : pDir(cyc)=pInitDir(cyc)
	  pFrame(v)=710 : wX#(v)=pInitX#(v) : pY#(v)=pInitY#(v) : pDir(v)=pInitDir(v)
	  If pAnimTim(cyc)>10 ;frame 1
	   pFrame(cyc)=745 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=722 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+18 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+25 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-18 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-25 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>30 ;frame 2
	   pFrame(cyc)=764 : pY#(cyc)=pInitY#(cyc)+2 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=729 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+51 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+25 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-51 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-25 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>40 ;frame 3
	   pFrame(cyc)=833 : pY#(cyc)=pInitY#(cyc)-35 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=839 : pY#(v)=pInitY#(cyc)-21 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+94 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+51 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-94 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-51 : pDir(v)=0
	   EndIf
	  EndIf
	  randy=Rnd(0,attSkl(cyc)/10) ;fuck up
	  If pAnimTim(cyc)=40 And randy=0 
	   pHP(cyc)=0 : pHP(v)=0 : pY#(cyc)=Rnd(pInitY#(cyc),pInitY#(cyc)+5) : pY#(v)=Rnd(pInitY#(cyc)-10,pInitY#(cyc))
	   pDir(cyc)=Rnd(0,1) : pDir(v)=Rnd(0,1) : Pop(v,Rnd(2,5),Rnd(0.1,Float(attPop(v))/100)) : pAnimTim(cyc)=0 
	  EndIf
	  If pAnimTim(cyc)>50 ;frame 4
	   pFrame(cyc)=833 : pY#(cyc)=pInitY#(cyc)-14 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=833 : pY#(v)=pInitY#(cyc)-22 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+111 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+62 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-111 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-62 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=60 And pGrappling(cyc)>0 ;impact
	   PlaySound sImpact : PlaySound sPain(2) : pDeadFrame(v)=375 : PlaySound sFall : MoveSmash(cyc,pInitY#(cyc)) : MoveSmash(v,pInitY#(cyc))
	   pHP(v)=0 : pHealth(v)=pHealth(v)-7 : pDown(v)=1 : pDT(v)=(200-pHealth(v))*3
	   pHeat(cyc)=pHeat(cyc)+7 : pHeat(v)=pHeat(v)-8 : Pop(cyc,Rnd(2,5),Rnd(0.1,Float(attPop(cyc))/100)) 
	   If pSpecial(cyc)=1 Then pHealth(v)=pHealth(v)-5 : pDT(v)=pDT(v)+(200-pHealth(v)) : pSpecialTim(cyc)=pSpecialTim(cyc)-300
	  EndIf
	  If pAnimTim(cyc)>60
	   pFrame(cyc)=860 : pY#(cyc)=pInitY#(cyc)+16 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=860 : pY#(v)=pInitY#(cyc)+10 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+122 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+75 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-122 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-75 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>75 
	   pFrame(cyc)=372 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=370 : pY#(v)=pInitY#(cyc)
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	  EndIf
	  If pAnimTim(cyc)>85 ;leave 
	   pFrame(cyc)=402 : pAnim(cyc)=27 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=372 : pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf
	 ;------------ NECKBREAK DROP ---------------------------
	 If pAnim(cyc)=144
	  v=pGrappling(cyc) : pReady(cyc)=0 : pZ(cyc)=pInitZ(cyc)
	  pFrame(cyc)=700 : wX#(cyc)=pInitX#(cyc) : pY#(cyc)=pInitY#(cyc) : pDir(cyc)=pInitDir(cyc)
	  pFrame(v)=710 : wX#(v)=pInitX#(v) : pY#(v)=pInitY#(v) : pDir(v)=pInitDir(v)
	  If pAnimTim(cyc)>10 ;frame 1
	   pFrame(cyc)=720 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=764 : pY#(v)=pInitY#(cyc)+18 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+3 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+28 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-3 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-28 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>40 ;frame 2
	   pFrame(cyc)=728 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=856 : pY#(v)=pInitY#(cyc)-58 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+26 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-26 : pDir(v)=1
	   EndIf
	  EndIf
	  randy=Rnd(0,attSkl(cyc)/10) ;fuck up
	  If pAnimTim(cyc)=55 And randy=0 
	   pHP(cyc)=0 : pHP(v)=0 : pY#(cyc)=Rnd(pInitY#(cyc),pInitY#(cyc)+5) : pY#(v)=Rnd(pInitY#(cyc)-10,pInitY#(cyc))
	   pDir(cyc)=Rnd(0,1) : pDir(v)=Rnd(0,1) : Pop(v,Rnd(2,5),Rnd(0.1,Float(attPop(v))/100)) : pAnimTim(cyc)=0 
	  EndIf
	  If pAnimTim(cyc)>55 ;frame 4
	   pFrame(cyc)=876 : pY#(cyc)=pInitY#(cyc)-25 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=833 : pY#(v)=pInitY#(cyc)-21 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-19 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+31 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)+19 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-31 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=65 And pGrappling(cyc)>0 ;impact
	   PlaySound sImpact : PlaySound sPain(2) : pDeadFrame(v)=375 : PlaySound sFall : MoveSmash(cyc,pInitY#(cyc)) : MoveSmash(v,pInitY#(cyc))
	   pHP(v)=0 : pHealth(v)=pHealth(v)-7 : pDown(v)=1 : pDT(v)=(200-pHealth(v))*3
	   pHeat(cyc)=pHeat(cyc)+7 : pHeat(v)=pHeat(v)-8 : Pop(cyc,Rnd(2,5),Rnd(0.1,Float(attPop(cyc))/100)) 
	   If pSpecial(cyc)=1 Then pHealth(v)=pHealth(v)-5 : pDT(v)=pDT(v)+(200-pHealth(v)) : pSpecialTim(cyc)=pSpecialTim(cyc)-300
	  EndIf
	  If pAnimTim(cyc)>65
	   pFrame(cyc)=876 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=833 : pY#(v)=pInitY#(cyc)+4 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-19 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+31 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)+19 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-31 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>85 ;leave 
	   pFrame(cyc)=402 : pAnim(cyc)=27 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=372 : pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf
	 ;------------ INVERTED POWERSLAM ---------------------------
	 If pAnim(cyc)=145
	  v=pGrappling(cyc) : pReady(cyc)=0 : pZ(cyc)=pInitZ(cyc)
	  pFrame(cyc)=700 : wX#(cyc)=pInitX#(cyc) : pY#(cyc)=pInitY#(cyc) : pDir(cyc)=pInitDir(cyc)
	  pFrame(v)=710 : wX#(v)=pInitX#(v) : pY#(v)=pInitY#(v) : pDir(v)=pInitDir(v)
	  If pAnimTim(cyc)>10 ;frame 1
	   pFrame(cyc)=720 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=724 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+39 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-39 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>30 ;frame 2
	   pFrame(cyc)=727 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=908 : pY#(v)=pInitY#(cyc)+2 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+42 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-42 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>50 ;frame 3
	   pFrame(cyc)=728 : pY#(cyc)=pInitY#(cyc)+1 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=904 : pY#(v)=pInitY#(cyc)-54 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+2 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+7 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-2 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-7 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>60 ;frame 4
	   pFrame(cyc)=728 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=842 : pY#(v)=pInitY#(cyc)-70 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+3 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-6 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-3 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+6 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=>60 And pAnimTim(cyc)<90  ;change dir
	   If cLeft(cyc)=1 Then pInitDir(cyc)=1
	   If cRight(cyc)=1 Then pInitDir(cyc)=0
	  EndIf
	  randy=Rnd(0,attStr(cyc)/10) ;fuck up
	  If pAnimTim(cyc)=90 And randy=0 
	   pHP(cyc)=0 : pHP(v)=0 : pY#(cyc)=Rnd(pInitY#(cyc),pInitY#(cyc)+5) : pY#(v)=Rnd(pInitY#(cyc)-10,pInitY#(cyc))
	   pDir(cyc)=Rnd(0,1) : pDir(v)=Rnd(0,1) : Pop(v,Rnd(2,5),Rnd(0.1,Float(attPop(v))/100)) : pAnimTim(cyc)=0 
	  EndIf	
	  If pAnimTim(cyc)>90 ;frame 5
	   pFrame(cyc)=875 : pY#(cyc)=pInitY#(cyc)-40 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=907 : pY#(v)=pInitY#(cyc)-50 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+17 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+50 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-17 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-50 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>105 ;frame 6
	   pFrame(cyc)=876 : pY#(cyc)=pInitY#(cyc)-22 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=889 : pY#(v)=pInitY#(cyc)-32 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+38 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+67 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-38 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-67 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>115 ;frame 7
	   pFrame(cyc)=876 : pY#(cyc)=pInitY#(cyc)+1 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=882 : pY#(v)=pInitY#(cyc)+14 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+47 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+81 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-47 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-81 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=115 And pGrappling(cyc)>0 ;impact
	   PlaySound sFall : MoveSmash(v,pInitY#(cyc)) : PlaySound sImpact : PlaySound sPain(3)
	   pHP(v)=0 : pHealth(v)=pHealth(v)-8 : pDown(v)=1 : pDT(v)=(200-pHealth(v))*3
	   pHeat(cyc)=pHeat(cyc)+7 : pHeat(v)=pHeat(v)-5 : Pop(cyc,Rnd(2,5),Rnd(0.1,Float(attPop(cyc))/100)) : pDeadFrame(v)=370
	   If pSpecial(cyc)=1 Then pHealth(v)=pHealth(v)-5 : pDT(v)=pDT(v)+(200-pHealth(v)) : pSpecialTim(cyc)=pSpecialTim(cyc)-300
	  EndIf
	  If pAnimTim(cyc)>135 ;leave 
	   pFrame(cyc)=402 : pAnim(cyc)=27 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=372 : pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   If pInitDir(cyc)=0 Then pDir(v)=0 Else pDir(v)=1
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf
	 ;------------ TORNADO DDT ---------------------------
	 If pAnim(cyc)=146
	  v=pGrappling(cyc) : pReady(cyc)=0 : pZ(cyc)=pInitZ(cyc)
	  pFrame(cyc)=700 : wX#(cyc)=pInitX#(cyc) : pY#(cyc)=pInitY#(cyc) : pDir(cyc)=pInitDir(cyc)
	  pFrame(v)=710 : wX#(v)=pInitX#(v) : pY#(v)=pInitY#(v) : pDir(v)=pInitDir(v)
	  If pAnimTim(cyc)>10 ;frame 1
	   pFrame(cyc)=727 : pY#(cyc)=pInitY#(cyc)-32 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=732 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+20 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+33 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-20 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-33 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>30 ;frame 2
	   pFrame(cyc)=777 : pY#(cyc)=pInitY#(cyc)-32 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=720 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+45 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+36 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-45 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-36 : pDir(v)=1
	   EndIf
	  EndIf
	  randy=Rnd(0,attAgl(cyc)/10) ;fuck up
	  If pAnimTim(cyc)=45 And randy=0 
	   pHP(cyc)=0 : pHP(v)=0 : pY#(cyc)=Rnd(pInitY#(cyc),pInitY#(cyc)+5) : pY#(v)=Rnd(pInitY#(cyc)-10,pInitY#(cyc))
	   pDir(cyc)=Rnd(0,1) : pDir(v)=Rnd(0,1) : Pop(v,Rnd(2,5),Rnd(0.1,Float(attPop(v))/100)) : pAnimTim(cyc)=0 
	  EndIf	
	  If pAnimTim(cyc)>45 ;frame 3
	   pFrame(cyc)=756 : pY#(cyc)=pInitY#(cyc)-1 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=727 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+66 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+36 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-66 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-36 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>55 ;frame 4
	   pFrame(cyc)=837 : pY#(cyc)=pInitY#(cyc)-13 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=863 : pY#(v)=pInitY#(cyc)-44 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+100 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+96 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-100 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-96 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=65 And pGrappling(cyc)>0 ;impact
	   PlaySound sFall : PlaySound sPain(2) : PlaySound sImpact
	   pHP(v)=0 : pHealth(v)=pHealth(v)-10 : pDown(v)=1 : pDT(v)=(200-pHealth(v))*3 : MoveSmash(v,pInitY#(cyc))
	   pHeat(cyc)=pHeat(cyc)+7 : pHeat(v)=pHeat(v)-5 : Pop(cyc,Rnd(2,5),Rnd(0.1,Float(attPop(cyc))/100)) : Blade(v,20) : pDeadFrame(v)=375
	   If pSpecial(cyc)=1 Then pHealth(v)=pHealth(v)-5 : pDT(v)=pDT(v)+(200-pHealth(v)) : pSpecialTim(cyc)=pSpecialTim(cyc)-300
	  EndIf
	  If pAnimTim(cyc)>65 ;frame 5
	   pFrame(cyc)=860 : pY#(cyc)=pInitY#(cyc)+14 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=891 : pY#(v)=pInitY#(cyc)-28 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+111 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+123 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-111 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-123 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>85 ;frame 6
	   pFrame(cyc)=829 : pY#(cyc)=pInitY#(cyc)+16 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=874 : pY#(v)=pInitY#(cyc)-12 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+111 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+113 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-111 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-113 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>95 ;leave 
	   pFrame(cyc)=370 : pAnim(cyc)=26 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=372 : pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)-3
	   If pInitDir(cyc)=0 Then pDir(v)=1 Else pDir(v)=0
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf
	 ;------------ REVERSE SUPLEX ---------------------------
	 If pAnim(cyc)=147
	  v=pGrappling(cyc) : pReady(cyc)=0 : pZ(cyc)=pInitZ(cyc)
	  pFrame(cyc)=700 : wX#(cyc)=pInitX#(cyc) : pY#(cyc)=pInitY#(cyc) : pDir(cyc)=pInitDir(cyc)
	  pFrame(v)=710 : wX#(v)=pInitX#(v) : pY#(v)=pInitY#(v) : pDir(v)=pInitDir(v)
	  If pAnimTim(cyc)>10 ;frame 1
	   pFrame(cyc)=720 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=764 : pY#(v)=pInitY#(cyc)+18 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+3 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+28 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-3 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-28 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>40 ;frame 2
	   pFrame(cyc)=728 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=833 : pY#(v)=pInitY#(cyc)-60 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+28 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-28 : pDir(v)=1
	   EndIf
	  EndIf
	  randy=Rnd(0,attSkl(cyc)/10) ;fuck up
	  If pAnimTim(cyc)=70 And randy=0 
	   pHP(cyc)=0 : pHP(v)=0 : pY#(cyc)=Rnd(pInitY#(cyc),pInitY#(cyc)+5) : pY#(v)=Rnd(pInitY#(cyc)-10,pInitY#(cyc))
	   pDir(cyc)=Rnd(0,1) : pDir(v)=Rnd(0,1) : Pop(v,Rnd(2,5),Rnd(0.1,Float(attPop(v))/100)) : pAnimTim(cyc)=0 
	  EndIf
	  If pAnimTim(cyc)>50 ;frame 3
	   pFrame(cyc)=730 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=902 : pY#(v)=pInitY#(cyc)-89 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-6 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+6 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=>50 And pAnimTim(cyc)<75  ;change dir
	   If cLeft(cyc)=1 Then pInitDir(cyc)=0
	   If cRight(cyc)=1 Then pInitDir(cyc)=1
	  EndIf
	  If pAnimTim(cyc)>75 ;frame 4
	   pFrame(cyc)=747 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=889 : pY#(v)=pInitY#(cyc)-98 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-6 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-36 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)+6 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+36 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>85 ;frame 5
	   pFrame(cyc)=837 : pY#(cyc)=pInitY#(cyc)-38 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=885 : pY#(v)=pInitY#(cyc)-41 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-51 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-102 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)+51 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+102 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=95 And pGrappling(cyc)>0 ;impact
	   PlaySound sImpact : PlaySound sPain(2) : pDeadFrame(v)=375 : PlaySound sFall : MoveSmash(cyc,pInitY#(cyc)) : MoveSmash(v,pInitY#(cyc))
	   pHP(v)=0 : pHealth(v)=pHealth(v)-7 : pDown(v)=1 : pDT(v)=(200-pHealth(v))*3
	   pHeat(cyc)=pHeat(cyc)+7 : pHeat(v)=pHeat(v)-8 : Pop(cyc,Rnd(2,5),Rnd(0.1,Float(attPop(cyc))/100)) 
	   If pSpecial(cyc)=1 Then pHealth(v)=pHealth(v)-5 : pDT(v)=pDT(v)+(200-pHealth(v)) : pSpecialTim(cyc)=pSpecialTim(cyc)-300
	  EndIf
      If pAnimTim(cyc)>95 ;frame 6
	   pFrame(cyc)=822 : pY#(cyc)=pInitY#(cyc)+16 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=882 : pY#(v)=pInitY#(cyc)+14 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-76 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-123 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)+76 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+123 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>115 ;leave 
	   pFrame(cyc)=370 : pAnim(cyc)=26 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=372 : pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   If pInitDir(cyc)=0 Then pDir(v)=1 Else pDir(v)=0
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf
	 ;------------ RUSSIAN LEGSWEEP ---------------------------
	 If pAnim(cyc)=148
	  v=pGrappling(cyc) : pReady(cyc)=0 : pZ(cyc)=pInitZ(cyc)
	  pFrame(cyc)=700 : wX#(cyc)=pInitX#(cyc) : pY#(cyc)=pInitY#(cyc) : pDir(cyc)=pInitDir(cyc)
	  pFrame(v)=710 : wX#(v)=pInitX#(v) : pY#(v)=pInitY#(v) : pDir(v)=pInitDir(v)
	  If pAnimTim(cyc)>10 ;frame 1
	   pFrame(cyc)=720 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=732 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+7 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-7 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>30 ;frame 2
	   pFrame(cyc)=724 : pFrame(v)=727
	  EndIf
	  If pAnimTim(cyc)>55 ;frame 2
	   pFrame(cyc)=745 : pFrame(v)=733
	  EndIf
	  randy=Rnd(0,attSkl(cyc)/10) ;fuck up
	  If pAnimTim(cyc)=65 And randy=0 
	   pHP(cyc)=0 : pHP(v)=0 : pY#(cyc)=Rnd(pInitY#(cyc),pInitY#(cyc)+5) : pY#(v)=Rnd(pInitY#(cyc)-10,pInitY#(cyc))
	   pDir(cyc)=Rnd(0,1) : pDir(v)=Rnd(0,1) : Pop(v,Rnd(2,5),Rnd(0.1,Float(attPop(v))/100)) : pAnimTim(cyc)=0 
	  EndIf
	  If pAnimTim(cyc)>65 ;frame 4
	   pFrame(cyc)=840 : pY#(cyc)=pInitY#(cyc)-24 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=824 : pY#(v)=pInitY#(cyc)-29 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-35 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-29 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)+35 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+29 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>75 ;frame 5
	   pFrame(cyc)=860 : pY#(cyc)=pInitY#(cyc)-10 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=829 : pY#(v)=pInitY#(cyc)-16 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-50 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-50 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)+50 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+50 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=85 And pGrappling(cyc)>0 ;impact
	   PlaySound sImpact : PlaySound sPain(2) : pDeadFrame(v)=370 : PlaySound sFall : MoveSmash(cyc,pInitY#(cyc)) : MoveSmash(v,pInitY#(cyc))
	   pHP(v)=0 : pHealth(v)=pHealth(v)-7 : pDown(v)=1 : pDT(v)=(200-pHealth(v))*3
	   pHeat(cyc)=pHeat(cyc)+7 : pHeat(v)=pHeat(v)-8 : Pop(cyc,Rnd(2,5),Rnd(0.1,Float(attPop(cyc))/100)) 
	   If pSpecial(cyc)=1 Then pHealth(v)=pHealth(v)-5 : pDT(v)=pDT(v)+(200-pHealth(v)) : pSpecialTim(cyc)=pSpecialTim(cyc)-300
	  EndIf
	  If pAnimTim(cyc)>85 ;6
	   pFrame(cyc)=822 : pY#(cyc)=pInitY#(cyc)+16 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=856 : pY#(v)=pInitY#(cyc)+2 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-62 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-57 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)+62 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+57 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>105 ;leave 
	   pFrame(cyc)=370 : pAnim(cyc)=26 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=372 : pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf
	 ;------------ BACK BODY DROP ---------------------------
	 If pAnim(cyc)=149
	  v=pGrappling(cyc) : pReady(cyc)=0 : pZ(cyc)=pInitZ(cyc)
	  pFrame(cyc)=700 : wX#(cyc)=pInitX#(cyc) : pY#(cyc)=pInitY#(cyc) : pDir(cyc)=pInitDir(cyc)
	  pFrame(v)=710 : wX#(v)=pInitX#(v) : pY#(v)=pInitY#(v) : pDir(v)=pInitDir(v)
	  If pAnimTim(cyc)>10 ;frame 1
	   pFrame(cyc)=804 : pY#(cyc)=pInitY#(cyc)+20 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=727 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+10 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+45 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-10 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-45 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>30 ;frame 2
	   pFrame(cyc)=720 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=727 : pY#(v)=pInitY#(cyc)-30 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+6 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+19 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-6 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-19 : pDir(v)=0
	   EndIf
	  EndIf
	  randy=Rnd(0,attStr(cyc)/10) ;fuck up
	  If pAnimTim(cyc)=45 And randy=0 
	   pHP(cyc)=0 : pHP(v)=0 : pY#(cyc)=Rnd(pInitY#(cyc),pInitY#(cyc)+5) : pY#(v)=Rnd(pInitY#(cyc)-10,pInitY#(cyc))
	   pDir(cyc)=Rnd(0,1) : pDir(v)=Rnd(0,1) : Pop(v,Rnd(2,5),Rnd(0.1,Float(attPop(v))/100)) : pAnimTim(cyc)=0 
	  EndIf
	  If pAnimTim(cyc)=>30 And pAnimTim(cyc)<45  ;change dir
	   If cLeft(cyc)=1 Then pInitDir(cyc)=0
	   If cRight(cyc)=1 Then pInitDir(cyc)=1
	  EndIf
	  If pAnimTim(cyc)>45 ;frame 3
	   pFrame(cyc)=731 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=883 : pY#(v)=pInitY#(cyc)-86 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+6 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-22 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-6 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+22 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>55 ;frame 4
	   pFrame(cyc)=730 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=896 : pY#(v)=pInitY#(cyc)-42 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+6 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-60 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-6 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+60 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=65 And pGrappling(cyc)>0 ;impact
	   PlaySound sImpact : PlaySound sFall : PlaySound sPain(2)
	   pHP(v)=0 : pHealth(v)=pHealth(v)-8 : pDown(v)=1 : pDT(v)=(200-pHealth(v))*2 : MoveSmash(v,pInitY#(cyc))
	   pHeat(cyc)=pHeat(cyc)+7 : pHeat(v)=pHeat(v)-5 : Pop(cyc,Rnd(2,5),Rnd(0.1,Float(attPop(cyc))/100)) : pDeadFrame(v)=370
	  EndIf
	  If pAnimTim(cyc)>65 ;frame 5
	   pFrame(cyc)=734 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=904 : pY#(v)=pInitY#(cyc)+8 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+6 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-68 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-6 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+68 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>75 ;leave 
	   pFrame(cyc)=pStandFrame(cyc) : pAnim(cyc)=0 : pAnimTim(cyc)=0 : pReady(cyc)=1 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=372 : pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf
	 ;!!!! Anims 300-325 are reserved for standing submissions
.Submitters
	 ;------------ HANG HOLD ---------------------------
	 If pAnim(cyc)=300
	  v=pGrappling(cyc) : StandSubStuff(cyc,v)
	  If pAnimTim(cyc)>10 ;frame 1
	   pFrame(cyc)=725 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=784 : pY#(v)=pInitY#(cyc)+20 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+5 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+40 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-5 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-40 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=wrencher ;wrench!
	    PlaySound sPain(Rnd(1,3)) : pHealth(v)=pHealth(v)-Rnd(0,1)
	    pHeat(cyc)=pHeat(cyc)+2 : pHeat(v)=pHeat(v)-1
	  EndIf
	  If pAnimTim(cyc)>wrencher ;frame 2
	   pFrame(cyc)=728 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=733 : pY#(v)=pInitY#(cyc)-7 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+5 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+30 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-5 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-30 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>wrencher*2 
	   pAnimTim(cyc)=11 : subrandy=Rnd(0,(pHealth(v)+5)*3)
	   If pInjured(v)>0 Then subrandy=Rnd(0,2)
	   If subrandy=0 And pTapping(v)=0 Then pTapping(v)=1 : PlaySound sPain(4)
	  EndIf
	 EndIf
	 ;------------ VICIOUS HANG HOLD ---------------------------
	 If pAnim(cyc)=301
	  v=pGrappling(cyc) : StandSubStuff(cyc,v)
	  If pAnimTim(cyc)>10 ;frame 1
	   pFrame(cyc)=725 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=784 : pY#(v)=pInitY#(cyc)+20 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+5 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+40 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-5 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-40 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=wrencher ;wrench!
	    PlaySound sPain(Rnd(1,3)) : pHealth(v)=pHealth(v)-Rnd(0,1)
	    pHeat(cyc)=pHeat(cyc)+2 : pHeat(v)=pHeat(v)-1
	  EndIf
	  If pAnimTim(cyc)>wrencher ;frame 2
	   pFrame(cyc)=730 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=724 : pY#(v)=pInitY#(cyc)-36 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+5 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+25 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-5 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-25 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>wrencher*2 
	   pAnimTim(cyc)=11 : subrandy=Rnd(0,(pHealth(v)+5)*3)
	   If pInjured(v)>0 Then subrandy=Rnd(0,2)
	   If subrandy=0 And pTapping(v)=0 Then pTapping(v)=1 : PlaySound sPain(4)
	  EndIf
	 EndIf
	 ;------------ HEADBUTTS ---------------------------
	 If pAnim(cyc)=302
	  v=pGrappling(cyc) : StandSubStuff(cyc,v)
	  If pAnimTim(cyc)>10 ;frame 1
	   pFrame(cyc)=722 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=724 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+5 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+52 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-5 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-52 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=wrencher ;wrench!
	    PlaySound sHit(1) : PlaySound sPain(Rnd(1,3)) : pHealth(v)=pHealth(v)-Rnd(0,1)
	    pHeat(cyc)=pHeat(cyc)+2 : pHeat(v)=pHeat(v)-1 : Blade(v,10)
	  EndIf
	  If pAnimTim(cyc)>wrencher ;frame 2
	   pFrame(cyc)=724 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=726 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+5 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+61 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-5 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-61 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>wrencher*2 
	   pAnimTim(cyc)=11 : subrandy=Rnd(0,(pHealth(v)+5)*3)
	   If pInjured(v)>0 Then subrandy=Rnd(0,2)
	   If subrandy=0 And pTapping(v)=0 Then pTapping(v)=1 : PlaySound sPain(4)
	  EndIf
	 EndIf
	 ;------------ VICIOUS SLEEPER ---------------------------
	 If pAnim(cyc)=303
	  v=pGrappling(cyc) : StandSubStuff(cyc,v)
	  If pAnimTim(cyc)>10 ;frame 1
	   pFrame(cyc)=725 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=766 : pY#(v)=pInitY#(cyc)+22 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+5 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+31 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-5 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-31 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=wrencher ;wrench!
	    PlaySound sPain(Rnd(1,3)) : pHealth(v)=pHealth(v)-Rnd(0,1)
	    pHeat(cyc)=pHeat(cyc)+2 : pHeat(v)=pHeat(v)-1
	  EndIf
	  If pAnimTim(cyc)>wrencher ;frame 2
	   pFrame(cyc)=728 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=746 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+5 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+28 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-5 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-28 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>wrencher*2 
	   pAnimTim(cyc)=11 : subrandy=Rnd(0,(pHealth(v)+5)*3)
	   If pInjured(v)>0 Then subrandy=Rnd(0,2)
	   If subrandy=0 And pTapping(v)=0 Then pTapping(v)=1 : PlaySound sPain(4)
	  EndIf
	 EndIf
	 ;------------ SLEEPER HOLD ---------------------------
	 If pAnim(cyc)=304
	  v=pGrappling(cyc) : StandSubStuff(cyc,v)
	  If pAnimTim(cyc)>10 ;frame 1
	   pFrame(cyc)=721 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=732 : pY#(v)=pInitY#(cyc)+2 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+5 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+21 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-5 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-21 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=wrencher ;wrench!
	    PlaySound sPain(Rnd(1,3)) : pHealth(v)=pHealth(v)-Rnd(0,1)
	    pHeat(cyc)=pHeat(cyc)+2 : pHeat(v)=pHeat(v)-1
	  EndIf
	  If pAnimTim(cyc)>wrencher ;frame 2
	   pFrame(cyc)=728 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=746 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+5 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+28 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-5 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-28 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>wrencher*2 
	   pAnimTim(cyc)=11 : subrandy=Rnd(0,(pHealth(v)+5)*3)
	   If pInjured(v)>0 Then subrandy=Rnd(0,2)
	   If subrandy=0 And pTapping(v)=0 Then pTapping(v)=1 : PlaySound sPain(4)
	  EndIf
	 EndIf
	 ;------------ BEARHUG ---------------------------
	 If pAnim(cyc)=305
	  v=pGrappling(cyc) : StandSubStuff(cyc,v)
	  If pAnimTim(cyc)>10 ;frame 1
	   pFrame(cyc)=724 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=720 : pY#(v)=pInitY#(cyc)-3 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+1 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+25 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-1 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-25 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=wrencher ;wrench!
	    PlaySound sPain(Rnd(1,3)) : pHealth(v)=pHealth(v)-Rnd(0,1)
	    pHeat(cyc)=pHeat(cyc)+2 : pHeat(v)=pHeat(v)-1
	  EndIf
	  If pAnimTim(cyc)>wrencher ;frame 2
	   pFrame(cyc)=728 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=735 : pY#(v)=pInitY#(cyc)-25 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+1 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+13 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-1 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-13 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>wrencher*2 
	   pAnimTim(cyc)=11 : subrandy=Rnd(0,(pHealth(v)+5)*2)
	   If pInjured(v)>0 Then subrandy=Rnd(0,2)
	   If subrandy=0 And pTapping(v)=0 Then pTapping(v)=1 : PlaySound sPain(4)
	  EndIf
	 EndIf
End Function

;STANDING SUBMISSION CODE
Function StandSubStuff(cyc,v)
      If subs=1 And tmLegal(pTeam(cyc))=cyc And tmLegal(pTeam(pSubmitting(cyc)))=pSubmitting(cyc) Then ComeIn(200)
	  wrencher=55
	  If pSpecial(cyc)=1 Then wrencher=35
	  pReady(cyc)=0 : pZ(cyc)=pInitZ(cyc)
	  pFrame(cyc)=700 : wX#(cyc)=pInitX#(cyc) : pY#(cyc)=pInitY#(cyc) : pDir(cyc)=pInitDir(cyc)
	  pFrame(v)=710 : wX#(v)=pInitX#(v) : pY#(v)=pInitY#(v) : pDir(v)=pInitDir(v)
	  ;latter part
	  If pAnimTim(cyc)>10 Then pSubmitting(cyc)=v
	  pWrenchTim(cyc)=pWrenchTim(cyc)-1
	  randy=Rnd(0,200)
	  If randy=0 Then pWrenchTim(cyc)=pWrenchTim(cyc)-100
	  If pControl(cyc)>0 And cGrab(cyc)=1 Then pWrenchTim(cyc)=5
	  If pWrenchTim(cyc)=<0 ;leave 
	   pFrame(cyc)=0 : pAnim(cyc)=0 : pAnimTim(cyc)=0 : pReady(cyc)=1 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=10 : pAnim(v)=0 : pReady(v)=1 : pY#(v)=pInitY#(cyc)
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pSubmitting(cyc)=0 : pHP(v)=0
	  EndIf
End Function