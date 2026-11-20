;;;;;;;;;;;;;;;;;; ANIMATIONS FUNCTION ;;;;;;;;;;;;;;;;;;;;;;;;
;IDENTIFY ANIMS THAT CAN BE ATTACKED
Dim AttackViable(600) ;0=invincible, 1=standing, 2=ground
For c=1 To 600
 AttackViable(c)=0
Next
;1's (standing)
AttackViable(0)=1 : AttackViable(1)=1 : AttackViable(10)=1 : AttackViable(11)=1
AttackViable(12)=1 : AttackViable(13)=1 : AttackViable(14)=1 : AttackViable(15)=1 : AttackViable(16)=1 : AttackViable(17)=1 : AttackViable(20)=1
AttackViable(21)=1 : AttackViable(24)=1 : AttackViable(40)=1 : AttackViable(44)=1
AttackViable(45)=1 : AttackViable(47)=1 : AttackViable(48)=1 : AttackViable(49)=1 : AttackViable(50)=1 : AttackViable(51)=1
AttackViable(52)=1 : AttackViable(53)=1 : AttackViable(54)=1 : AttackViable(60)=1 : AttackViable(61)=1 : AttackViable(62)=1
AttackViable(70)=1 : AttackViable(71)=1 : AttackViable(72)=1 : AttackViable(73)=1
AttackViable(74)=1 : AttackViable(76)=1 : AttackViable(80)=1 : AttackViable(81)=1
For c=401 To 450
 AttackViable(c)=1
Next
For c=300 To 325
 AttackViable(c)=1
Next
;2's (ground)
AttackViable(22)=2 : AttackViable(25)=2 : AttackViable(75)=2 : AttackViable(77)=2

;****************** ANIMATIONS *********************************************
Function Anims(cyc)
	 ;ANIM check
	 pAnimTim(cyc)=pAnimTim(cyc)+1	
	 ;////////// STANDARD ////////////////
	 ;stood
	 If pAnim(cyc)=0 
	  pDown(cyc)=0 : pHurting(cyc)=0 : pCounting(cyc)=0 : pCount(cyc)=0 : pCounter(cyc)=0
	  pGrappling(cyc)=0 : pGrappler(cyc)=0
	  pLoopTim(cyc)=pLoopTim(cyc)+1
	  pFrame(cyc)=pStandFrame(cyc)
	  If pLoopTim(cyc)>pBreathe(cyc) Then pLoopTim(cyc)=0
	  If pLoopTim(cyc)>pBreathe(cyc)/2 Then pFrame(cyc)=pStandFrame(cyc)+3
	 EndIf
	 ;running
	 If pAnim(cyc)=1
	  pLoopTim(cyc)=pLoopTim(cyc)+1
	  pFrame(cyc)=pRunFrame(cyc)
	  If pLoopTim(cyc)>32 Then pLoopTim(cyc)=0
	  If pLoopTim(cyc)>8 Then pFrame(cyc)=pRunFrame(cyc)+1
	  If pLoopTim(cyc)>16 Then pFrame(cyc)=pRunFrame(cyc)
	  If pLoopTim(cyc)>24 Then pFrame(cyc)=pRunFrame(cyc)+2
	 EndIf
	 ;blade job!
	 If pAnim(cyc)=2
	  pFrame(cyc)=pStandFrame(cyc)
	  If pAnimTim(cyc)>10 Then pFrame(cyc)=155
	  If pAnimTim(cyc)>30 Then pFrame(cyc)=15
	  If pAnimTim(cyc)>45 Then pFrame(cyc)=18
	  If pAnimTim(cyc)=45 Then PlaySound sStab : Blade(cyc,0)
	  If pAnimTim(cyc)>60 Then pFrame(cyc)=155
	  If pAnimTim(cyc)=>75 Then pAnim(cyc)=0 : pReady(cyc)=1
	 EndIf
	 ;/////////// ATTACKS ///////////
	 ;punch
	 If pAnim(cyc)=10
	  If pCarrying(cyc)>0 Or pHolding(cyc)>0 Then Drop(cyc)
	  pFrame(cyc)=PunchFrameA(pPunchStyle(cyc))
	  If pAnimTim(cyc)>15 Then pFrame(cyc)=PunchFrameB(pPunchStyle(cyc))
	  ;connected?
	  If pAnimTim(cyc)=16
	   For v=1 To no_plays
	    facing=0
	    If pDir(cyc)=0 And wX#(cyc)=<wX#(v) Then facing=1
	    If pDir(cyc)=1 And wX#(cyc)=>wX#(v) Then facing=1
	    If wX#(cyc)>wX#(v)-PunchRange(pPunchStyle(cyc)) And wX#(cyc)<wX#(v)+PunchRange(pPunchStyle(cyc)) And pY#(cyc)>pZ(v)-10 And pY#(cyc)<pZ(v)+10 And cyc<>v And facing=1 And pHurting(cyc)=0 And AttackViable(pAnim(v))=1
	     pHurting(cyc)=v : pFoc(v)=cyc
	     randy=Rnd(0,2) 
		 If randy=0 Then PlaySound sPain(1)
	     got1=1 : randy=Rnd(1,2) : PlaySound sHit(randy)
	     pAnimTim(v)=0 : pAnim(v)=20 : pReady(v)=0 : pHurtReady(v)=0
		 If pDir(cyc)=0 Then wX#(v)=wX#(v)+8 : pFallDir(v)=0 Else wX#(v)=wX#(v)-8 : pFallDir(v)=1
		 pHP(v)=pHP(v)-Rnd(1,attStr(cyc)/20) : pHealth(v)=pHealth(v)-Rnd(0,attStr(cyc)/20) : pDeadFrame(v)=375
		 pHeat(cyc)=pHeat(cyc)+2 : pHeat(v)=pHeat(v)-1 : entScore=entScore+Rnd(1,attStr(cyc)/20)
		 pDT(v)=(200-pHealth(v))+10 : Blade(v,200)
	    EndIf
	   Next
	  EndIf
	  If pAnimTim(cyc)>30 Then pFrame(cyc)=pStandFrame(cyc) : pHurting(cyc)=0
	  If pAnimTim(cyc)=>35 Then pAnim(cyc)=0 : pReady(cyc)=1
	 EndIf
	 ;kick
	 If pAnim(cyc)=11
	  If pCarrying(cyc)>0 Or pHolding(cyc)>0 Then Drop(cyc)
	  pFrame(cyc)=KickFrameA(pKickStyle(cyc))
	  If pAnimTim(cyc)>20 Then pFrame(cyc)=KickFrameB(pKickStyle(cyc))
	  ;connected?
	  If pAnimTim(cyc)=21
	   For v=1 To no_plays
	    facing=0
	    If pDir(cyc)=0 And wX#(cyc)=<wX#(v) Then facing=1
	    If pDir(cyc)=1 And wX#(cyc)=>wX#(v) Then facing=1
	    If wX#(cyc)>wX#(v)-KickRange(pKickStyle(cyc)) And wX#(cyc)<wX#(v)+KickRange(pKickStyle(cyc)) And pY#(cyc)>pZ(v)-10 And pY#(cyc)<pZ(v)+10 And cyc<>v And facing=1 And pHurting(cyc)=0 And AttackViable(pAnim(v))=1
	     pHurting(cyc)=v : PlaySound sHit(3) : pFoc(v)=cyc
	     randy=Rnd(0,2) 
		 If randy=0 Then PlaySound sPain(1)
	     pAnimTim(v)=0 : pAnim(v)=21 : pReady(v)=0 : pHurtReady(v)=0
		 If pDir(cyc)=0 Then wX#(v)=wX#(v)+12 : pFallDir(v)=0 Else wX#(v)=wX#(v)-12 : pFallDir(v)=1
		 pHP(v)=pHP(v)-Rnd(1,attStr(cyc)/20) : pHealth(v)=pHealth(v)-Rnd(0,attStr(cyc)/20)
		 pHeat(cyc)=pHeat(cyc)+2 : pHeat(v)=pHeat(v)-1 : entScore=entScore+Rnd(1,attStr(cyc)/20)
		 pDT(v)=(200-pHealth(v))+10 : pDeadFrame(v)=370
	    EndIf
	   Next
	  EndIf
	  If pAnimTim(cyc)>35 Then pFrame(cyc)=pStandFrame(cyc) : pHurting(cyc)=0
	  If pAnimTim(cyc)=>45 Then pAnim(cyc)=0 : pReady(cyc)=1
	 EndIf
	 ;big attack
	 If pAnim(cyc)=12
	  If pCarrying(cyc)>0 Or pHolding(cyc)>0 Then Drop(cyc)
	  pFrame(cyc)=pStandFrame(cyc)
	  If pAnimTim(cyc)>10 
	   pFrame(cyc)=BigFrameA(pBigStyle(cyc))
	   If pDir(cyc)=0 Then wX#(cyc)=wX#(cyc)+BigTravel#(pBigStyle(cyc)) Else wX#(cyc)=wX#(cyc)-BigTravel#(pBigStyle(cyc))
	  EndIf
	  If pAnimTim(cyc)>25 Then pFrame(cyc)=BigFrameB(pBigStyle(cyc))
	  ;compulsary sounds
	  If pBigStyle(cyc)=19 Or pBigStyle(cyc)=20
	   If pAnimTim(cyc)=25 PlaySound BigSound(pBigStyle(cyc))
	  EndIf
	  ;connected?
	  If pAnimTim(cyc)=26
	   For v=1 To no_plays
	    facing=0
	    If pDir(cyc)=0 And wX#(cyc)=<wX#(v) Then facing=1
	    If pDir(cyc)=1 And wX#(cyc)=>wX#(v) Then facing=1
	    If wX#(cyc)>wX#(v)-BigRange(pBigStyle(cyc)) And wX#(cyc)<wX#(v)+BigRange(pBigStyle(cyc)) And pY#(cyc)>pZ(v)-10 And pY#(cyc)<pZ(v)+10 And cyc<>v And facing=1 And AttackViable(pAnim(v))=1
	     pHurting(cyc)=v : pFoc(v)=cyc
	     randy=Rnd(0,2) 
		 If randy=0 Then PlaySound sPain(2)
	     If pBigStyle(cyc)<19 Or pBigStyle(cyc)>20 Then PlaySound BigSound(pBigStyle(cyc))
	     pAnimTim(v)=0 : pAnim(v)=20 : pReady(v)=0 : pHurtReady(v)=0
		 If pDir(cyc)=0 Then wX#(v)=wX#(v)+16 : pFallDir(v)=0 Else wX#(v)=wX#(v)-16 : pFallDir(v)=1
		 pHP(v)=pHP(v)-(BigDamage(pBigStyle(cyc))+Rnd(0,attStr(cyc)/20)) : pHealth(v)=pHealth(v)-((BigDamage(pBigStyle(cyc))/2)+Rnd(0,attStr(cyc)/20))
		 pHeat(cyc)=pHeat(cyc)+3 : pHeat(v)=pHeat(v)-1 : pDeadFrame(v)=375
		 Pop(cyc,Rnd(2,7),Rnd(0.1,Float(attPop(cyc))/100))
		 If pBigStyle(cyc)=13 Or pBigStyle(cyc)=14 Then BleedSpurt(v) : Blade(v,20)
		 If pBigStyle(cyc)=19 Or pBigStyle(cyc)=21 Then BleedSpurt(v) : BleedSpurt(v) : Blade(v,20)
		 pDT(v)=(200-pHealth(v))+attStr(cyc) : Blade(v,200)
		 If pBigStyle(cyc)=20 Then pDazed(v)=1 : pDazeTim(v)=Rnd(50,200)
		 entScore=entScore+(BigDamage(pBigStyle(cyc))+(attStr(cyc)/20))
	    EndIf
	   Next
	   If pHurting(cyc)>0 Then pZ(cyc)=pZ(pHurting(cyc))+2
	  EndIf
	  If pAnimTim(cyc)>40 
	   pFrame(cyc)=BigFrameA(pBigStyle(cyc))
	  EndIf
	  If pAnimTim(cyc)>50 Then pFrame(cyc)=pStandFrame(cyc) : pHurting(cyc)=0
	  If pAnimTim(cyc)=>60 Then pAnim(cyc)=0 : pReady(cyc)=1
	 EndIf
	 ;van daminator
	 If pAnim(cyc)=18
	  pFrame(cyc)=500
	  If pAnimTim(cyc)>10 
	   pFrame(cyc)=161
	   If pDir(cyc)=0 Then wX#(cyc)=wX#(cyc)+0.8 Else wX#(cyc)=wX#(cyc)-0.8
	  EndIf
	  If pAnimTim(cyc)>25 Then pFrame(cyc)=283
	  ;connected?
	  If pAnimTim(cyc)=26
	   For v=1 To no_plays
	    facing=0
	    If pDir(cyc)=0 And wX#(cyc)=<wX#(v) Then facing=1
	    If pDir(cyc)=1 And wX#(cyc)=>wX#(v) Then facing=1
	    If wX#(cyc)>wX#(v)-60 And wX#(cyc)<wX#(v)+60 And pY#(cyc)>pZ(v)-10 And pY#(cyc)<pZ(v)+10 And cyc<>v And facing=1 And AttackViable(pAnim(v))=1
	     pHurting(cyc)=v : pFoc(v)=cyc
	     PlaySound sPain(3) : PlaySound sChair
	     pAnimTim(v)=0 : pAnim(v)=20 : pReady(v)=0 : pHurtReady(v)=0
		 If pDir(cyc)=0 Then wX#(v)=wX#(v)+16 : pFallDir(v)=0 Else wX#(v)=wX#(v)-16 : pFallDir(v)=1
		 pHP(v)=0 : pHealth(v)=pHealth(v)-5
		 BleedSpurt(v) : BleedSpurt(v) : Blade(v,5) : pDeadFrame(v)=375
		 pDT(v)=(200-pHealth(v))*2 : pDazed(v)=1 : pDazeTim(v)=Rnd(5,200)
		 Pop(cyc,Rnd(2,7),Float(attPop(cyc))/100)
		 If pJob(cyc)=0 And pJob(v)=<1 And pMatchState(cyc)=1 And pMatchState(v)=1 Then DQ(cyc,v)
		 entScore=entScore+15 : entHard=entHard+5
	    EndIf
	   Next
	  EndIf
	  If pAnimTim(cyc)=>26 And pAnimTim(cyc)<40 And pHurting(cyc)>0 Then pZ(cyc)=pZ(pHurting(cyc))+2
	  If pAnimTim(cyc)>40 
	   pFrame(cyc)=161
	  EndIf
	  If pAnimTim(cyc)>50 Then pFrame(cyc)=402 : pHurting(cyc)=0
	  If pAnimTim(cyc)=50 Then Drop(cyc) : PlaySound sChair
	  If pAnimTim(cyc)=>60 Then pAnim(cyc)=0 : pReady(cyc)=1
	 EndIf
	 ;stomp
	 If pAnim(cyc)=13
	  If pCarrying(cyc)>0 Or pHolding(cyc)>0 Then Drop(cyc)
	  pFrame(cyc)=StompFrameA(pStompStyle(cyc))
	  If pAnimTim(cyc)>20 Then pFrame(cyc)=StompFrameB(pStompStyle(cyc))
	  ;connected?
	  If pAnimTim(cyc)=21
	   For v=1 To no_plays
	    If wX#(cyc)>wX#(v)-35 And wX#(cyc)<wX#(v)+35 And pY#(cyc)>pY#(v)-10 And pY#(cyc)<pY#(v)+10 And cyc<>v And pHurting(cyc)=0 And pDown(v)=1 And AttackViable(pAnim(v))=2
	     pHurting(cyc)=v : PlaySound sHit(3) : pFoc(v)=cyc
	     randy=Rnd(0,2) 
		 If randy=0 Then PlaySound sPain(1)
	     pAnimTim(v)=0 : pAnim(v)=22 : pReady(v)=0 : pHurtReady(v)=0
		 pHealth(v)=pHealth(v)-1 : pHeat(cyc)=pHeat(cyc)+1 : pHeat(v)=pHeat(v)-1
		 pDeadFrame(v)=370 : pDT(v)=pDT(v)-20 : entScore=entScore+Rnd(0,attStr(cyc)/20)
	    EndIf
	   Next
	  EndIf
	  If pAnimTim(cyc)=>40 Then pAnim(cyc)=0 : pReady(cyc)=1 : pHurting(cyc)=0
	 EndIf
	 ;crush
	 If pAnim(cyc)=14
	  If pCarrying(cyc)>0 Or pHolding(cyc)>0 Then Drop(cyc)
	  pFrame(cyc)=pStandFrame(cyc)
	  If pAnimTim(cyc)>10 Then pFrame(cyc)=CrushFrameA(pCrushStyle(cyc))
	  If pAnimTim(cyc)>30 Then pFrame(cyc)=CrushFrameB(pCrushStyle(cyc))
	  ;connected?
	  If pAnimTim(cyc)=31
	   PlaySound sImpact
	   For v=1 To no_plays
	    If wX#(cyc)>wX#(v)-35 And wX#(cyc)<wX#(v)+35 And pY#(cyc)>pY#(v)-10 And pY#(cyc)<pY#(v)+10 And cyc<>v And pHurting(cyc)=0 And pDown(v)=1 And AttackViable(pAnim(v))=2
	     pHurting(cyc)=v : pFoc(v)=cyc
	     randy=Rnd(0,2) 
		 If randy=0 Then PlaySound sPain(2)
	     pAnimTim(v)=0 : pAnim(v)=22 : pReady(v)=0 : pHurtReady(v)=0
		 pHealth(v)=pHealth(v)-(2+Rnd(0,attStr(cyc)/20))
		 pHeat(cyc)=pHeat(cyc)+2 : pHeat(v)=pHeat(v)-1 : pDT(v)=pDT(v)-20
		 pDeadFrame(v)=370 : entScore=entScore+(attStr(cyc)/20)
	    EndIf
	   Next
	   Smash(cyc)
	   If pHurting(cyc)>0 Then pY#(cyc)=pY#(pHurting(cyc))+2
	  EndIf
	  If pAnimTim(cyc)>50 Then pFrame(cyc)=pCrouchFrame(cyc) : pHurting(cyc)=0
	  If pAnimTim(cyc)=>70 Then pAnim(cyc)=0 : pReady(cyc)=1
	 EndIf
	 ;weapon attack
	 If pAnim(cyc)=15
	  pFrame(cyc)=weapFrame(weapType(pHolding(cyc)))+4
	  If pAnimTim(cyc)>15 Then pFrame(cyc)=weapFrame(weapType(pHolding(cyc)))+5
	  If pAnimTim(cyc)=15 And weapType(pHolding(cyc))=12 Then PlaySound weapSound(weapType(pHolding(cyc)))
	  ;connected?
	  If pAnimTim(cyc)=16 
	   For v=1 To no_plays
	    facing=0
	    If pDir(cyc)=0 And wX#(cyc)=<wX#(v) Then facing=1
	    If pDir(cyc)=1 And wX#(cyc)=>wX#(v) Then facing=1
	    If wX#(cyc)>wX#(v)-weapRange(weapType(pHolding(cyc))) And wX#(cyc)<wX#(v)+weapRange(weapType(pHolding(cyc))) And pY#(cyc)>pZ(v)-10 And pY#(cyc)<pZ(v)+10 And cyc<>v And facing=1 And AttackViable(pAnim(v))=1
	     pHurting(cyc)=v : pFoc(v)=cyc
	     randy=Rnd(0,2) 
		 If randy=0 Then PlaySound sPain(2)
	     If weapType(pHolding(cyc))<>12 Then PlaySound weapSound(weapType(pHolding(cyc)))
	     pAnimTim(v)=0 : pAnim(v)=20 : pReady(v)=0 : pHurtReady(v)=0
		 If pDir(cyc)=0 Then wX#(v)=wX#(v)+16 : pFallDir(v)=0 Else wX#(v)=wX#(v)-16 : pFallDir(v)=1
		 pHP(v)=pHP(v)-(weapDamage(weapType(pHolding(cyc)))+Rnd(0,attStr(cyc)/20)) : pHealth(v)=pHealth(v)-((weapDamage(weapType(pHolding(cyc)))/2)+Rnd(0,attStr(cyc)/20))
		 BleedSpurt(v) : pHeat(cyc)=pHeat(cyc)+1 : pHeat(v)=pHeat(v)-1 : Blade(v,40)
		 pDT(v)=(200-pHealth(v))*3 : Pop(cyc,Rnd(2,7),Rnd(0.1,Float(attPop(cyc))/100))
		 pDeadFrame(v)=375
		 If weapType(pHolding(cyc))=12
		  entScore=entScore+10 : entHard=entHard+10 : Blade(v,5)
		  BleedSpurt(v) : PlaySound sPain(Rnd(1,3))
		  For injurer=1 To 25
		   Injure(v)
		  Next
		  randy=Rnd(0,1) ;holy shit!
          If randy=0 Then Pop(cyc,9,Rnd(0.1,1))
		 EndIf 
		 If pJob(cyc)=0 And pJob(v)=<1 And pMatchState(cyc)=1 And pMatchState(v)=1 Then DQ(cyc,v)
		 randy=Rnd(0,5) ;dazer
		 If randy=0 Then pDazed(v)=1 : pDazeTim(v)=Rnd(100,400)
		 entScore=entScore+(weapDamage(weapType(pHolding(cyc)))+(attStr(cyc)/20))
		 entHard=entHard+weapDamage(weapType(pHolding(cyc)))
	    EndIf
	   Next
	   If pHurting(cyc)>0 Then pZ(cyc)=pZ(pHurting(cyc))+2
	  EndIf
	  If pAnimTim(cyc)>30 
	   pFrame(cyc)=weapFrame(weapType(pHolding(cyc)))+6
	  EndIf
	  If pAnimTim(cyc)>45 Then pFrame(cyc)=weapFrame(weapType(pHolding(cyc))) : pHurting(cyc)=0
	  If pAnimTim(cyc)=>55 Then pAnim(cyc)=0 : pReady(cyc)=1
	 EndIf
	 ;weapon stomp
	 If pAnim(cyc)=16
	  If weapType(pHolding(cyc))<>12 Then pFrame(cyc)=weapFrame(weapType(pHolding(cyc)))+4
	  If weapType(pHolding(cyc))=12 Then pFrame(cyc)=weapFrame(weapType(pHolding(cyc)))+1
	  If pAnimTim(cyc)>15 And weapType(pHolding(cyc))<>12 Then pFrame(cyc)=weapFrame(weapType(pHolding(cyc)))+8
	  If pAnimTim(cyc)>15 And weapType(pHolding(cyc))=12 Then pFrame(cyc)=weapFrame(weapType(pHolding(cyc)))+7
	  ;connected?
	  If pAnimTim(cyc)=16
	   For v=1 To no_plays
	    If wX#(cyc)>wX#(v)-35 And wX#(cyc)<wX#(v)+35 And pY#(cyc)>pY#(v)-10 And pY#(cyc)<pY#(v)+10 And cyc<>v And pHurting(cyc)=0 And pDown(v)=1 And AttackViable(pAnim(v))=2
	     pHurting(cyc)=v : pFoc(v)=cyc
	     randy=Rnd(0,2) 
		 If randy=0 Then PlaySound sPain(2)
	     If weapCrushable(weapType(pHolding(cyc)))=1 Then PlaySound weapSound(weapType(pHolding(cyc))) Else PlaySound sHit(3)
	     pHealth(v)=pHealth(v)-((weapDamage(weapType(pHolding(cyc)))/2)+Rnd(0,attStr(cyc)/20))
	     pAnimTim(v)=0 : pAnim(v)=22 : pReady(v)=0 : pHurtReady(v)=0
	     If pJob(cyc)=0 And pJob(v)=<1 And pMatchState(cyc)=1 And pMatchState(v)=1 Then DQ(cyc,v)
		 If weapCrushable(weapType(pHolding(cyc)))=1 Then BleedGore(v,Rnd(50,200),pY#(v)) : Pop(cyc,Rnd(2,7),Rnd(0.1,Float(attPop(cyc))/100))
		 If weapType(pHolding(cyc))=1 Then Smash(v)
		 pHeat(cyc)=pHeat(cyc)+2 : pHeat(v)=pHeat(v)-1 : pDeadFrame(v)=370 : pDT(v)=pDT(v)-50
		 If weapCrushable(weapType(pHolding(cyc)))=1 Then entScore=entScore+weapDamage(weapType(pHolding(cyc))) : entHard=entHard+weapDamage(weapType(pHolding(cyc)))
	    EndIf
	   Next
	   If pHurting(cyc)>0 Then pY#(cyc)=pY#(pHurting(cyc))+2
	  EndIf
	  If pAnimTim(cyc)>45 Then pFrame(cyc)=weapFrame(weapType(pHolding(cyc)))+6 : pHurting(cyc)=0
	  If pAnimTim(cyc)=>60 Then pAnim(cyc)=0 : pReady(cyc)=1
	 EndIf
	 ;kneeling gun shot
	 If pAnim(cyc)=17
	  pFrame(cyc)=527
	  If pAnimTim(cyc)>15 Then pFrame(cyc)=529
	  If pAnimTim(cyc)=15 Then PlaySound weapSound(weapType(pHolding(cyc)))
	  ;connected?
	  If pAnimTim(cyc)=16 
	   For v=1 To no_plays
	    facing=0
	    If pDir(cyc)=0 And wX#(cyc)=<wX#(v) Then facing=1
	    If pDir(cyc)=1 And wX#(cyc)=>wX#(v) Then facing=1
	    If wX#(cyc)>wX#(v)-weapRange(weapType(pHolding(cyc))) And wX#(cyc)<wX#(v)+weapRange(weapType(pHolding(cyc))) And pY#(cyc)>pZ(v)-10 And pY#(cyc)<pZ(v)+10 And cyc<>v And facing=1 And AttackViable(pAnim(v))=1
	     pHurting(cyc)=v : pFoc(v)=cyc
	     pAnimTim(v)=0 : pAnim(v)=20 : pReady(v)=0 : pHurtReady(v)=0
		 If pDir(cyc)=0 Then wX#(v)=wX#(v)+16 : pFallDir(v)=0 Else wX#(v)=wX#(v)-16 : pFallDir(v)=1
		 pHP(v)=pHP(v)-(weapDamage(weapType(pHolding(cyc)))+Rnd(0,attStr(cyc)/20)) : pHealth(v)=pHealth(v)-((weapDamage(weapType(pHolding(cyc)))/2)+Rnd(0,attStr(cyc)/20))
		 BleedGore(v,Rnd(50,150),pY#(v)) : pHeat(cyc)=pHeat(cyc)+1 : pHeat(v)=pHeat(v)-1 : Blade(v,40)
		 pDT(v)=(200-pHealth(v))*3 : Pop(cyc,Rnd(2,7),Rnd(0.1,Float(attPop(cyc))/100))
		 pDeadFrame(v)=370
		 If weapType(pHolding(cyc))=12
		  entScore=entScore+10 : entHard=entHard+10
		  PlaySound sPain(Rnd(1,3))
		  For injurer=1 To 25
		   Injure(v)
		  Next
		  randy=Rnd(0,1) ;holy shit!
          If randy=0 Then Pop(cyc,9,Rnd(0.1,1))
		 EndIf 
		 If pJob(cyc)=0 And pJob(v)=<1 And pMatchState(cyc)=1 And pMatchState(v)=1 Then DQ(cyc,v)
		 randy=Rnd(0,5) ;dazer
		 If randy=0 Then pDazed(v)=1 : pDazeTim(v)=Rnd(100,400)
		 entScore=entScore+(weapDamage(weapType(pHolding(cyc)))+(attStr(cyc)/20))
		 entHard=entHard+weapDamage(weapType(pHolding(cyc)))
	    EndIf
	   Next
	   If pHurting(cyc)>0 Then pZ(cyc)=pZ(pHurting(cyc))+2
	  EndIf
	  If pAnimTim(cyc)>30 
	   pFrame(cyc)=527
	  EndIf
	  If pAnimTim(cyc)>45 Then pFrame(cyc)=526 : pHurting(cyc)=0
	  If pAnimTim(cyc)=>55 Then pAnim(cyc)=0 : pReady(cyc)=1
	 EndIf
	 ;///////// MOVEMENT ////////////////
	 ;hurt punch
	 If pAnim(cyc)=20
	  If pCarrying(cyc)>0 Or pHolding(cyc)>0 Then Drop(cyc)
	  pFrame(cyc)=349
	  If pAnimTim(cyc)>6 Then pFrame(cyc)=pSellFrameA(cyc)
	  If pAnimTim(cyc)=>10
	   randy=Rnd(0,30)
	   If optDifficulty=5 And pControl(cyc)=0 Then randy=Rnd(0,10)
	   If randy=0 Or pSpecial(cyc)=1 Then pAnim(cyc)=0 : pReady(cyc)=1
	  EndIf
	  If pAnimTim(cyc)>25 Then pFrame(cyc)=pStandFrame(cyc)
	  If pAnimTim(cyc)=>30 Then pAnim(cyc)=0 : pReady(cyc)=1
	 EndIf
	 ;hurt kick
	 If pAnim(cyc)=21
	  If pCarrying(cyc)>0 Or pHolding(cyc)>0 Then Drop(cyc)
	  pFrame(cyc)=349
	  If pAnimTim(cyc)>6 Then pFrame(cyc)=pSellFrameB(cyc)
	  If pAnimTim(cyc)=>10
	   randy=Rnd(0,30) 
	   If optDifficulty=5 And pControl(cyc)=0 Then randy=Rnd(0,10)
	   If randy=0 Or pSpecial(cyc)=1 Then pAnim(cyc)=0 : pReady(cyc)=1
	  EndIf
	  If pAnimTim(cyc)>25 Then pFrame(cyc)=pStandFrame(cyc)
	  If pAnimTim(cyc)=>30 Then pAnim(cyc)=0 : pReady(cyc)=1
	 EndIf
	 ;hurt stomp
	 If pAnim(cyc)=22
	  pFrame(cyc)=370
	  If pAnimTim(cyc)>6 Then pFrame(cyc)=463
	  If pAnimTim(cyc)>25 Then pFrame(cyc)=370
	  If pAnimTim(cyc)=>30 Then pAnim(cyc)=25 : pHurtReady(cyc)=1
	 EndIf
	 ;fall
	 If pAnim(cyc)=24
	  If pCarrying(cyc)>0 Or pHolding(cyc)>0 Then Drop(cyc)
	  pFrame(cyc)=350
	  If pFallDir(cyc)=0 Then wX#(cyc)=wX#(cyc)+1 Else wX#(cyc)=wX#(cyc)-1
	  If pAnimTim(cyc)>10 Then pFrame(cyc)=360
	  If pAnimTim(cyc)=10 Then Smash(cyc)  
	  If pAnimTim(cyc)>20 Then pFrame(cyc)=370
	  If pAnimTim(cyc)=>25 Then pAnim(cyc)=25 : pReady(cyc)=0 : entScore=entScore+1
	 EndIf
	 ;cancel states due to hurt
	 If pAnim(cyc)=20 Or pAnim(cyc)=21 Or pAnim(cyc)=22 Or pAnim(cyc)=24
	  If pJob(cyc)=1 Then pWalkAtt(cyc)=1 ;ref runs away!
	  If pPinning(cyc)>0 
	   If pAnimTim(cyc)=1 And pCount(pCounter(cyc))=2 Then Pop(pPinning(cyc),Rnd(2,7),Float(attPop(pPinning(cyc)))/100) : entScore=entScore+(attPop(pPinning(cyc))/2)
	   pAnimTim(pPinning(cyc))=0 : pAnim(pPinning(cyc))=43 : pReady(pPinning(cyc))=0
	   pKickoutFrame(pPinning(cyc))=Rnd(460,466)
	   pPinner(pPinning(cyc))=0 : pPinning(cyc)=0
	  EndIf
	  If pCounting(cyc)>0 Then pCounter(pCounting(cyc))=0 : pCounting(cyc)=0
	  If pGrappling(cyc)>0 Then pGrappler(pGrappling(cyc))=0 : pGrappling(cyc)=0
	  If pGrappler(cyc)>0 Then pGrappling(pGrappler(cyc))=0 : pGrappler(cyc)=0
	  If pSubmitting(cyc)>0
	   pAnim(cyc)=27 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pY#(cyc)=pInitY#(cyc)
	   pAnim(pSubmitting(cyc))=25 : pReady(pSubmitting(cyc))=0 : pY#(pSubmitting(cyc))=pInitY#(cyc)
	   pSubmitting(cyc)=0 : pWrenchTim(cyc)=0
	  EndIf
	 EndIf
	 ;ddddddddddd DEAD ddddddddddddddddddddddddddddddddd
	 If pAnim(cyc)=25
	  If pCarrying(cyc)>0 Or pHolding(cyc)>0 Then Drop(cyc)
	  pDown(cyc)=1
	  pLoopTim(cyc)=pLoopTim(cyc)+1
	  pFrame(cyc)=pDeadFrame(cyc)
	  If pDT(cyc)<200
	   If cLeft(cyc)=1 Or cRight(cyc)=1 Or cUp(cyc)=1 Or cDown(cyc)=1
	    If pLoopTim(cyc)>60 Then pLoopTim(cyc)=0
	    If pLoopTim(cyc)>15 Then pFrame(cyc)=pDeadFrame(cyc)+1
	    If pLoopTim(cyc)>30 Then pFrame(cyc)=pDeadFrame(cyc)
	    If pLoopTim(cyc)>45 Then pFrame(cyc)=pDeadFrame(cyc)+2
	   Else
	    If pLoopTim(cyc)>80 Then pLoopTim(cyc)=0
	    If pLoopTim(cyc)>40 Then pFrame(cyc)=pDeadFrame(cyc)+3
	   EndIf
	  Else
	    If pLoopTim(cyc)>80 Then pLoopTim(cyc)=0
	    If pLoopTim(cyc)>40 Then pFrame(cyc)=pDeadFrame(cyc)+3
	  EndIf
	  ;crawl
	  If pDT(cyc)<200
	   randy=Rnd(0,1)
	   If randy=0
	    If cLeft(cyc)=1 
	     If pDir(cyc)=0 Then wX#(cyc)=wX#(cyc)-0.4 Else wX#(cyc)=wX#(cyc)-0.2
	    EndIf
	    If cRight(cyc)=1 
	     If pDir(cyc)=1 Then wX#(cyc)=wX#(cyc)+0.4 Else wX#(cyc)=wX#(cyc)+0.2
	    EndIf
	    If cUp(cyc)=1 Then pY#(cyc)=pY#(cyc)-0.2 
	    If cDown(cyc)=1 Then pY#(cyc)=pY#(cyc)+0.2 
	   EndIf
	  EndIf;end if conscious
	  ;getup
	  If pSpecial(cyc)=1 Then pDT(cyc)=pDT(cyc)-50 Else pDT(cyc)=pDT(cyc)-1
	  randy=Rnd(0,500-((attEnd(cyc)+attTough(cyc))*2))
	  If randy=0 Then pDT(cyc)=pDT(cyc)-300
	  If pDT(cyc)=<0 Then pAnimTim(cyc)=0 : pAnim(cyc)=26 : pCrouchFrame(cyc)=Rnd(400,405)
	 EndIf
	 ;GETUPS
	 ;stand up from lying position
	 If pAnim(cyc)=26
	  pFrame(cyc)=370
	  If pAnimTim(cyc)>10 Then pFrame(cyc)=pCrouchFrame(cyc)
	  If pAnimTim(cyc)>40 Then pFrame(cyc)=10
	  If pAnimTim(cyc)=>50 
	   pDown(cyc)=0 
	   If pHP(cyc)=<0 Then pHP(cyc)=(pHealth(cyc)/10)+5
	   pAnim(cyc)=0 : pReady(cyc)=1
	   randy=Rnd(0,5) ;dazer
	   If randy=0 Then pDazed(v)=1 : pDazeTim(v)=Rnd(100,400)
	  EndIf
	 EndIf
	 ;stand up from crouching
	 If pAnim(cyc)=27
	  pFrame(cyc)=pCrouchFrame(cyc)
	  If pAnimTim(cyc)>25 Then pFrame(cyc)=pStandFrame(cyc)
	  If pAnimTim(cyc)=>35 
	   pDown(cyc)=0 
	   If pHP(cyc)=<0 Then pHP(cyc)=(pHealth(cyc)/10)+5
	   pAnim(cyc)=0 : pReady(cyc)=1
	  EndIf
	 EndIf
	 ;////// PINNING AND REFEREES /////////////
	 ;pinning
	 If pAnim(cyc)=40
	  If pCarrying(cyc)>0 Or pHolding(cyc)>0 Then Drop(cyc)
	  If pins=1 And tmLegal(pTeam(cyc))=cyc And tmLegal(pTeam(pPinning(cyc)))=pPinning(cyc) Then ComeIn(200)
	  pFrame(cyc)=pCrouchFrame(cyc)
	  If pAnimTim(cyc)>10 
	   pY#(cyc)=pY#(pPinning(cyc))+2
	   pFrame(cyc)=pPinFrame(cyc)
	   ;kickout occurs
	   If pDT(pPinning(cyc))=<0 Or cGrab(cyc)=1 Or pAnim(pPinning(cyc))<>41
	     pAnimTim(cyc)=0 : pAnim(cyc)=42 : pReady(cyc)=0
	     pAnimTim(pPinning(cyc))=0 : pAnim(pPinning(cyc))=43 : pReady(pPinning(cyc))=0
	     pKickoutFrame(pPinning(cyc))=Rnd(460,466)
	     pY#(cyc)=pY#(pPinning(cyc))-2
	   EndIf
	  EndIf
	 EndIf
	 ;pinned
	 If pAnim(cyc)=41
	  If pSpecial(cyc)=1 Then pDT(cyc)=pDT(cyc)-50 
	  If pHealth(cyc)>0 And pInjured(cyc)=0 Then pDT(cyc)=pDT(cyc)-Rnd(1,3) Else pDT(cyc)=pDT(cyc)-Rnd(1,2) 
	  randy=Rnd(0,1000) ;miracles
	  If randy=0 Then pDT(cyc)=pDT(cyc)-500
	  If randy=1 Then pDT(cyc)=pDT(cyc)+500
	  pFrame(cyc)=370
	  If pAnimTim(cyc)>10 
	   randy=Rnd(0,30)
	   If randy=0 Then pPinnedFrame(cyc)=Rnd(450,451)
	   If pHealth(cyc)=0 Then pPinnedFrame(cyc)=450
	   pFrame(cyc)=pPinnedFrame(cyc)
	   If pPinner(cyc)=0 Or pAnim(pPinner(cyc))<>40 Then pAnimTim(cyc)=0 : pAnim(cyc)=42 : pReady(cyc)=0
	  EndIf
	 EndIf
	 ;lose pin
	 If pAnim(cyc)=42
	  If pAnimTim(cyc)=1 And pCount(pCounter(cyc))=2 And cGrab(cyc)=0 ;near fall!
	   Pop(pPinning(cyc),Rnd(2,7),Float(attPop(pPinning(cyc)))/100)
	   randy=Rnd(1,10)
	   If randy=9 Or randy=10 Then Pop(pPinning(cyc),randy,Float(attPop(pPinning(cyc)))/100)
	   entScore=entScore+(attPop(pPinning(cyc))/2)
	  EndIf
	  If pAnimTim(cyc)=>2 Then pPinner(pPinning(cyc))=0 : pPinning(cyc)=0
	  pFrame(cyc)=pCrouchFrame(cyc)
	  If pAnimTim(cyc)>35 Then pFrame(cyc)=pStandFrame(cyc)
	  If pAnimTim(cyc)=>45 Then pAnim(cyc)=0 : pReady(cyc)=1 : pHeat(cyc)=pHeat(cyc)-3 : pHP(cyc)=pHP(cyc)-1
	 EndIf
	 ;kick out of pin
	 If pAnim(cyc)=43
      pFrame(cyc)=pPinnedFrame(cyc)
	  If pAnimTim(cyc)>5 Then pFrame(cyc)=pKickoutFrame(cyc)
	  If pAnimTim(cyc)=>25 Then pAnim(cyc)=25 : pReady(cyc)=0 : pHeat(cyc)=pHeat(cyc)+5 : entScore=entScore+5
	 EndIf
	 ;referee count prepare
	 If pAnim(cyc)=44
	  If pCarrying(cyc)>0 Or pHolding(cyc)>0 Then Drop(cyc)
	  pFrame(cyc)=pStandFrame(cyc)
	  If pAnimTim(cyc)>6 Then pFrame(cyc)=490
	  If pAnimTim(cyc)>25 
	   pFrame(cyc)=491
	   If pControl(cyc)=0 
	    If pAnimTim(cyc)=pCountSpeed(cyc) Then cPin(cyc)=1
	   EndIf
	   If cPin(cyc)=0 And pAnimTim(cyc)=110 And pCount(cyc)=>1 Then entScore=entScore+(attPop(cyc)/5) : Pop(cyc,2,Float(attPop(cyc))/100)
	   If cPin(cyc)=1 Then pAnim(cyc)=45 : pAnimTim(cyc)=0
	   If cGrab(cyc)=1 Or pPinning(pCounting(cyc))=0 Or pAnim(pCounting(cyc))<>40 Then pAnim(cyc)=46 : pAnimTim(cyc)=0
	  EndIf
	  ;corruption!
	  pCountSpeed(cyc)=80
	  If pFriend(cyc)=pChar(pCounting(cyc)) Or pEnemy(cyc)=pChar(pPinning(pCounting(cyc))) Then pCountSpeed(cyc)=45
	  If pEnemy(cyc)=pChar(pCounting(cyc)) Or pFriend(cyc)=pChar(pPinning(pCounting(cyc))) Then pCountSpeed(cyc)=150
	 EndIf
	 ;referee count
	 If pAnim(cyc)=45
	  pFrame(cyc)=491
	  If pAnimTim(cyc)>6 Then pFrame(cyc)=492
	  If pAnimTim(cyc)=7 
	   pCount(cyc)=pCount(cyc)+1 : PlaySound sCount(pCount(cyc)) : Pop(pCounting(cyc),4,Float(attPop(pCounting(cyc)))/100)
	   pRefsMan(cyc)=pCounting(cyc) : pRefsV(cyc)=pPinning(pCounting(cyc))
	   countScore=(attPop(cyc)/9)
	   If countScore<3 Then countScore=3
	   entScore=entScore+countScore
	   If pCount(cyc)=3 Then pDT(pPinning(pCounting(cyc)))=pDT(pPinning(pCounting(cyc)))+30
	  EndIf
	  If pAnimTim(cyc)>25 
	   pAnim(cyc)=44 : pAnimTim(cyc)=26
	   If pCount(cyc)=3 Then wintype=1 : pAnim(cyc)=47 : pAnimTim(cyc)=0
	  EndIf
	  If pCount(cyc)<3
	   If pPinning(pCounting(cyc))=0 Or pAnim(pCounting(cyc))<>40 Then pAnim(cyc)=46 : pAnimTim(cyc)=0
	  EndIf
	 EndIf
	 ;leave referee count
	 If pAnim(cyc)=46
	  pFrame(cyc)=490
	  If pAnimTim(cyc)>15 Then pFrame(cyc)=pCrouchFrame(cyc)
	  If pAnimTim(cyc)>35 Then pFrame(cyc)=pStandFrame(cyc)
	  If pAnimTim(cyc)=>45 Then pAnim(cyc)=0 : pReady(cyc)=1 : pCounter(pCounting(cyc))=0 : pCounting(cyc)=0 : pCount(cyc)=0
	 EndIf
	 ;declare fall
	 If pAnim(cyc)=47
	  pFrame(cyc)=490
	  If pAnimTim(cyc)>10 Then pFrame(cyc)=495
	  If pAnimTim(cyc)>25 Then pFrame(cyc)=496
	  If pAnimTim(cyc)=27
	   PlaySound sBell : Pop(pRefsMan(cyc),2,Float(attPop(pRefsV(cyc)))/100)
	   randy=Rnd(4,10)
	   If randy=9 Or randy=10 Then Pop(pRefsMan(cyc),randy,Float(attPop(pRefsV(cyc)))/100)
	   entScore=entScore+(attPop(pRefsV(cyc))/no_wrestlers)
	   entScore=entScore+(attPop(cyc)/4)
	   If wintype=2 Then entScore=entScore+(attPop(pRefsV(cyc))/8)
	   If wintype=4 Then entScore=entScore+(attPop(pRefsV(cyc))/4)
	   pFallsFor(pRefsMan(cyc))=pFallsFor(pRefsMan(cyc))+1
	   pFallsAgainst(pRefsV(cyc))=pFallsAgainst(pRefsV(cyc))+1
	   If matchtype<>4 Then loser=pRefsV(cyc)
	   If matchtype=4 And guysleft=no_wrestlers Then loser=pRefsV(cyc)
	   tmFallsFor(pTeam(pRefsMan(cyc)))=tmFallsFor(pTeam(pRefsMan(cyc)))+1
	   tmFallsAgainst(pTeam(pRefsV(cyc)))=tmFallsAgainst(pTeam(pRefsV(cyc)))+1
	   If matchtype=5 Then leader=pRefsMan(cyc)
	   ;pin end
	   If pPinning(pCounting(cyc))>0
	    pKickoutFrame(pPinning(pCounting(cyc)))=370 : pDT(pPinning(pCounting(cyc)))=pDT(pPinning(pCounting(cyc)))+100
	    pAnimTim(pCounting(cyc))=0 : pAnim(pCounting(cyc))=42 : pReady(pCounting(cyc))=0
	    pAnimTim(pPinning(pCounting(cyc)))=0 : pAnim(pPinning(pCounting(cyc)))=43 : pReady(pPinning(pCounting(cyc)))=0
	   EndIf
	   pCounting(cyc)=0 : pCount(cyc)=0
	  EndIf
	  If pAnimTim(cyc)>60 Then pFrame(cyc)=pStandFrame(cyc)
	  If pAnimTim(cyc)=>70 Then pAnim(cyc)=0 : pReady(cyc)=1
	 EndIf
	 ;referee submission checking
	 If pAnim(cyc)=48
	  If pCarrying(cyc)>0 Or pHolding(cyc)>0 Then Drop(cyc)
	  ;If wX#(cyc)<wX#(pSubmitting(pCounting(cyc))) Then pDir(cyc)=0 Else pDir(cyc)=1
	  pFrame(cyc)=pStandFrame(cyc)
	  If pAnimTim(cyc)>6 Then pFrame(cyc)=490
	  If pAnimTim(cyc)>25 Then pFrame(cyc)=493
	  If pAnimTim(cyc)>60 Then pFrame(cyc)=498
	  If pAnimTim(cyc)>95 Then pAnimTim(cyc)=26
	  ;get cancelations
	  If pAnimTim(cyc)>25
	   cancel=0
	   If pControl(cyc)>0 And cGrab(cyc)=1 Then cancel=1
	   If cancel=1 Or pSubmitting(pCounting(cyc))=0 Then pAnim(cyc)=46 : pAnimTim(cyc)=0
	  EndIf
	  If pAnimTim(cyc)>40
	   If pTapping(pSubmitting(pCounting(cyc)))=1 
	    wintype=2 : pAnim(cyc)=47 : pAnimTim(cyc)=0
	    pRefsMan(cyc)=pCounting(cyc) : pRefsV(cyc)=pSubmitting(pCounting(cyc))
	   EndIf
	  EndIf
	 EndIf
	 ;referee KO checking
	 If pAnim(cyc)=49
	  If pCarrying(cyc)>0 Or pHolding(cyc)>0 Then Drop(cyc)
	  If wX#(cyc)<wX#(pCounting(cyc)) Then pDir(cyc)=0 Else pDir(cyc)=1
	  pFrame(cyc)=pStandFrame(cyc)
	  If pAnimTim(cyc)>6 Then pFrame(cyc)=490
	  If pAnimTim(cyc)>25 Then pFrame(cyc)=493
	  If pAnimTim(cyc)>60 Then pFrame(cyc)=498
	  If pAnimTim(cyc)>95 Then pAnimTim(cyc)=26
	  ;get cancelations
	  If pAnimTim(cyc)>25
	   cancel=0
	   If pControl(cyc)>0 And cGrab(cyc)=1 Then cancel=1
	   If cancel=1 Or pAnim(pCounting(cyc))<>25 Then pAnim(cyc)=46 : pAnimTim(cyc)=0
	  EndIf
	  If pAnimTim(cyc)>40
	   If pHealth(pCounting(cyc))=<0 And pDT(pCounting(cyc))=>200 And kos=1 Then wintype=4 : pAnim(cyc)=47 : pAnimTim(cyc)=0 : pRefsMan(cyc)=0 : pRefsV(cyc)=pCounting(cyc) : pDT(pCounting(cyc))=10000 : pDazed(pCounting(cyc))=1 : pDazeTim(pCounting(cyc))=10000
	   If pInjured(pCounting(cyc))>0 And injs=1 Then wintype=4 : pAnim(cyc)=47 : pAnimTim(cyc)=0 : pRefsMan(cyc)=0 : pRefsV(cyc)=pCounting(cyc)
	   If pBloody(pCounting(cyc))=1 And bleeds=1 Then wintype=4 : pAnim(cyc)=47 : pAnimTim(cyc)=0 : pRefsMan(cyc)=0 : pRefsV(cyc)=pCounting(cyc)
	  EndIf
	 EndIf
	 ;/////////////// ITEMS AND WEAPONS ////////////////
	 ;pick up item
	 If pAnim(cyc)=50
	  pFrame(cyc)=70
	  If pAnimTim(cyc)>15 Then pFrame(cyc)=401
	  ;found a weapon?
	  If pAnimTim(cyc)>10 And pAnimTim(cyc)<25  
	   For v=1 To no_weaps
	    If wX#(cyc)>weapX#(v)-weapWidth(weapType(v)) And wX#(cyc)<weapX#(v)+weapWidth(weapType(v)) And pY#(cyc)>weapY#(v)-(weapTop(weapType(v))+5) And pY#(cyc)<weapY#(v)+10 And pCarrying(cyc)=0 And pHolding(cyc)=0 And weapCarrier(v)=0 
	     PlaySound sShuffle
	     pHolding(cyc)=v : weapCarrier(v)=cyc
	     pStandFrame(cyc)=weapFrame(weapType(v)) : pRunFrame(cyc)=weapFrame(weapType(v))
	     If weapType(v)=>4 And weapType(v)=<6
	      pStandFrame(cyc)=BeltStance(pBeltStyle(cyc))+BeltOff(weapType(v))
	      pRunFrame(cyc)=BeltStance(pBeltStyle(cyc))+BeltOff(weapType(v))
	     EndIf
	     pAnimTim(cyc)=0 : pAnim(cyc)=53 : pReady(cyc)=0 
	     ;adjust AI
	     pWeapFoc(cyc)=0 : pWalkAtt(cyc)=Rnd(0,no_atts)
	    EndIf
	   Next
	  EndIf
	  ;found an item?
	  If pAnimTim(cyc)>15 And pAnimTim(cyc)<30  
	   For v=1 To no_items
	    If wX#(cyc)>iX#(v)-iRange(iType(v)) And wX#(cyc)<iX#(v)+iRange(iType(v)) And pY#(cyc)>iY#(v)-(iTop(iType(v))+5) And pY#(cyc)<iY#(v)+10 And pCarrying(cyc)=0 And pHolding(cyc)=0 And iCarrier(v)=0
	     PlaySound sShuffle
	     pCarrying(cyc)=v : iCarrier(v)=cyc
	     pStandFrame(cyc)=iCarry(iType(v)) : pRunFrame(cyc)=iCarry(iType(v))
	     pSpeed#(cyc)=1.0
	     ;adjust AI
	     pItemFoc(cyc)=0 : pWalkAtt(cyc)=Rnd(0,no_atts)
	    EndIf
	   Next
	  EndIf
	  ;burn hands!
	  If pAnimTim(cyc)=35 And pCarrying(cyc)>0
	    If iState(pCarrying(cyc))=2
	     PlaySound sBurn : PlaySound sPain(3) : Pop(cyc,8,Rnd(0.1,Float(attPop(v))/100))
	     pHP(cyc)=pHP(cyc)-5 : pHealth(cyc)=pHealth(cyc)-5 
	     pAnimTim(cyc)=0 : pAnim(cyc)=21 : pReady(cyc)=0 : pHurtReady(cyc)=0
	     Drop(cyc) : BleedGore(cyc,Rnd(100,400),pY#(cyc))
	     pHeat(cyc)=pHeat(cyc)-1
	    EndIf
	  EndIf
	  If pAnimTim(cyc)>40 Then pFrame(cyc)=pStandFrame(cyc)
	  If pAnimTim(cyc)=>55 Then pAnim(cyc)=0 : pReady(cyc)=1
	 EndIf
	 ;put down item
	 If pAnim(cyc)=51
	  pFrame(cyc)=70
	  If pAnimTim(cyc)>10 Then pFrame(cyc)=400
	  If pAnimTim(cyc)=15 Then Drop(cyc)
	  If pAnimTim(cyc)>30 Then pFrame(cyc)=70
	  If pAnimTim(cyc)=>45 Then pAnim(cyc)=0 : pReady(cyc)=1
	 EndIf
	 ;set fire to item
	 If pAnim(cyc)=52
	  pFrame(cyc)=70
	  If pAnimTim(cyc)>10 Then pFrame(cyc)=401
	  If pAnimTim(cyc)=25 And fedProd(fed,11)=prodTime(11)
	   For v=1 To no_items
        If wX#(cyc)>iX#(v)-iRange(iType(v)) And wX#(cyc)<iX#(v)+iRange(iType(v)) And pY#(cyc)>iY#(v)-(iTop(iType(v))+5) And pY#(cyc)<iY#(v)+10 And pCarrying(cyc)=0 And iCarrier(v)=0 And iState(v)=1
	     PlaySound sBurn : LoopSound sFire : chFire(v)=PlaySound(sFire)
	     iState(v)=2 : iFrame(v)=2 : Pop(cyc,Rnd(4,9),1)
        EndIf
	   Next
	  EndIf
	  If pAnimTim(cyc)>30 Then pFrame(cyc)=403
	  If pAnimTim(cyc)>45 Then pFrame(cyc)=60
	  If pAnimTim(cyc)=>60 Then pAnim(cyc)=0 : pReady(cyc)=1
	 EndIf
	 ;lift up a weapon
	 If pAnim(cyc)=53
	  pFrame(cyc)=weapFrame(weapType(pHolding(cyc)))+7
	  If pAnimTim(cyc)>20 Then pFrame(cyc)=weapFrame(weapType(pHolding(cyc)))+6
	  If pAnimTim(cyc)>35 Then pFrame(cyc)=weapFrame(weapType(pHolding(cyc)))
	  If pAnimTim(cyc)=>45 Then pAnim(cyc)=0 : pReady(cyc)=1
	 EndIf
	 ;put down weapon
	 If pAnim(cyc)=54
	  pFrame(cyc)=weapFrame(weapType(pHolding(cyc)))+6
	  If pAnimTim(cyc)=15 Then Drop(cyc)
	  If pAnimTim(cyc)=>15 Then pFrame(cyc)=50
	  If pAnimTim(cyc)=>25 Then pAnim(cyc)=0 : pReady(cyc)=1
	 EndIf
	 ;fix item
	 If pAnim(cyc)=55
	  pFrame(cyc)=20
	  If pAnimTim(cyc)>15 Then pFrame(cyc)=70
	  If pAnimTim(cyc)=15 Then iState(pCarrying(cyc))=0 : iFrame(pCarrying(cyc))=0 : PlaySound iSound(iType(pCarrying(cyc)))
	  If pAnimTim(cyc)>30 Then pFrame(cyc)=401
	  If pAnimTim(cyc)=30 Then Drop(cyc)
	  If pAnimTim(cyc)=>45 Then pAnim(cyc)=0 : pReady(cyc)=1
	 EndIf
	 ;///////////// WRESTLER TAUNTING //////////////////
	 If pAnim(cyc)=60
	  If pCarrying(cyc)>0 Then Drop(cyc) 
	  pLoopTim(cyc)=pLoopTim(cyc)+1
	  ;controlled taunting
	  If pControl(cyc)>0
	   pTauntAtt(cyc)=1
	   If cLeft(cyc)=1 Then pTauntAtt(cyc)=2
	   If cRight(cyc)=1 Then pTauntAtt(cyc)=3
	   If cUp(cyc)=1 Then pTauntAtt(cyc)=4
	   If cDown(cyc)=1 Then pTauntAtt(cyc)=5
	  EndIf
	  ;show taunts
	  If pTauntAtt(cyc)=1
	   If pLoopTim(cyc)<pTauntSpeed(cyc) Then pTauntFrame(cyc)=TauntFrameA(pTaunt1(cyc))
	   If pLoopTim(cyc)=>pTauntSpeed(cyc) Then pTauntFrame(cyc)=TauntFrameB(pTaunt1(cyc))
	   If pSpecial(cyc)=1
	    If pLoopTim(cyc)<pTauntSpeed(cyc) Then pTauntFrame(cyc)=TauntFrameA(pTauntX(cyc))
	    If pLoopTim(cyc)=>pTauntSpeed(cyc) Then pTauntFrame(cyc)=TauntFrameB(pTauntX(cyc))
	   EndIf
	   If pHolding(cyc)>0 Then pTauntFrame(cyc)=weapFrame(weapType(pHolding(cyc)))+6
	   If pHolding(cyc)>0 And weapType(pHolding(cyc))=3 ;microphone
	    If pLoopTim(cyc)<pTauntSpeed(cyc) Then pTauntFrame(cyc)=541
	    If pLoopTim(cyc)=>pTauntSpeed(cyc) Then pTauntFrame(cyc)=545
	   EndIf
	   If pHolding(cyc)>0 And weapType(pHolding(cyc))=>4 And weapType(pHolding(cyc))=<6 ;belts
	    If pLoopTim(cyc)<pTauntSpeed(cyc) Then pTauntFrame(cyc)=583+BeltOff(weapType(pHolding(cyc)))
	    If pLoopTim(cyc)=>pTauntSpeed(cyc) Then pTauntFrame(cyc)=584+BeltOff(weapType(pHolding(cyc)))
	   EndIf
	  EndIf
	  If pTauntAtt(cyc)=2
	   If pLoopTim(cyc)<pTauntSpeed(cyc) Then pTauntFrame(cyc)=TauntFrameA(pTaunt2(cyc))
	   If pLoopTim(cyc)=>pTauntSpeed(cyc) Then pTauntFrame(cyc)=TauntFrameB(pTaunt2(cyc))
	   If pHolding(cyc)>0 Then pTauntFrame(cyc)=weapFrame(weapType(pHolding(cyc)))+6
	   If pHolding(cyc)>0 And weapType(pHolding(cyc))=3 ;microphone
	    If pLoopTim(cyc)<pTauntSpeed(cyc) Then pTauntFrame(cyc)=544
	    If pLoopTim(cyc)=>pTauntSpeed(cyc) Then pTauntFrame(cyc)=544
	   EndIf
	   If pHolding(cyc)>0 And weapType(pHolding(cyc))=>4 And weapType(pHolding(cyc))=<6 ;belts
	    If pLoopTim(cyc)<pTauntSpeed(cyc) Then pTauntFrame(cyc)=573+BeltOff(weapType(pHolding(cyc)))
	    If pLoopTim(cyc)=>pTauntSpeed(cyc) Then pTauntFrame(cyc)=574+BeltOff(weapType(pHolding(cyc)))
	   EndIf
	  EndIf
	  If pTauntAtt(cyc)=3
	   If pLoopTim(cyc)<pTauntSpeed(cyc) Then pTauntFrame(cyc)=TauntFrameA(pTaunt3(cyc))
	   If pLoopTim(cyc)=>pTauntSpeed(cyc) Then pTauntFrame(cyc)=TauntFrameB(pTaunt3(cyc))
	   If pHolding(cyc)>0 Then pTauntFrame(cyc)=weapFrame(weapType(pHolding(cyc)))+6
	   If pHolding(cyc)>0 And weapType(pHolding(cyc))=3 ;microphone
	    If pLoopTim(cyc)<pTauntSpeed(cyc) Then pTauntFrame(cyc)=543
	    If pLoopTim(cyc)=>pTauntSpeed(cyc) Then pTauntFrame(cyc)=543
	   EndIf
	   If pHolding(cyc)>0 And weapType(pHolding(cyc))=>4 And weapType(pHolding(cyc))=<6 ;belts
	    If pLoopTim(cyc)<pTauntSpeed(cyc) Then pTauntFrame(cyc)=550+BeltOff(weapType(pHolding(cyc)))
	    If pLoopTim(cyc)=>pTauntSpeed(cyc) Then pTauntFrame(cyc)=550+BeltOff(weapType(pHolding(cyc)))
	   EndIf
	  EndIf
	  If pTauntAtt(cyc)=4
	   If pLoopTim(cyc)<pTauntSpeed(cyc) Then pTauntFrame(cyc)=TauntFrameA(pTaunt4(cyc))
	   If pLoopTim(cyc)=>pTauntSpeed(cyc) Then pTauntFrame(cyc)=TauntFrameB(pTaunt4(cyc))
	   If pHolding(cyc)>0 Then pTauntFrame(cyc)=weapFrame(weapType(pHolding(cyc)))+6
	   If pHolding(cyc)>0 And weapType(pHolding(cyc))=3 ;microphone
	    If pLoopTim(cyc)<pTauntSpeed(cyc) Then pTauntFrame(cyc)=542
	    If pLoopTim(cyc)=>pTauntSpeed(cyc) Then pTauntFrame(cyc)=546
	   EndIf
	   If pHolding(cyc)>0 And weapType(pHolding(cyc))=>4 And weapType(pHolding(cyc))=<6 ;belts
	    If pLoopTim(cyc)<pTauntSpeed(cyc) Then pTauntFrame(cyc)=559+BeltOff(weapType(pHolding(cyc)))
	    If pLoopTim(cyc)=>pTauntSpeed(cyc) Then pTauntFrame(cyc)=559+BeltOff(weapType(pHolding(cyc)))
	   EndIf
	  EndIf
	  If pTauntAtt(cyc)=5
	   If pLoopTim(cyc)<pTauntSpeed(cyc) Then pTauntFrame(cyc)=TauntFrameA(pTaunt5(cyc))
	   If pLoopTim(cyc)=>pTauntSpeed(cyc) Then pTauntFrame(cyc)=TauntFrameB(pTaunt5(cyc))
	   If pHolding(cyc)>0 Then pTauntFrame(cyc)=weapFrame(weapType(pHolding(cyc)))+7
	   If pHolding(cyc)>0 And weapType(pHolding(cyc))=3 ;microphone
	    If pLoopTim(cyc)<pTauntSpeed(cyc) Then pTauntFrame(cyc)=536
	    If pLoopTim(cyc)=>pTauntSpeed(cyc) Then pTauntFrame(cyc)=536
	   EndIf
	   If pHolding(cyc)>0 And weapType(pHolding(cyc))=>4 And weapType(pHolding(cyc))=<6 ;belts
	    If pLoopTim(cyc)<pTauntSpeed(cyc) Then pTauntFrame(cyc)=585+BeltOff(weapType(pHolding(cyc)))
	    If pLoopTim(cyc)=>pTauntSpeed(cyc) Then pTauntFrame(cyc)=585+BeltOff(weapType(pHolding(cyc)))
	   EndIf
	  EndIf
	  ;frame it
	  If pLoopTim(cyc)>pTauntSpeed(cyc)*2
	   pLoopTim(cyc)=0 : pTauntSpeed(cyc)=Rnd(10,80)
	   If pControl(cyc)=0 Then pTauntAtt(cyc)=Rnd(1,5) : pHeat(cyc)=pHeat(cyc)+1
	   pHeat(cyc)=pHeat(cyc)+1
	   If pJob(cyc)=0 And pMatchState(cyc)<>2 Then entScore=entScore+Rnd(0,2)
	   If pHolding(cyc)>0 And weapType(pHolding(cyc))=>3 And weapType(pHolding(cyc))=<6 And matchstate>0 Then pHeat(cyc)=pHeat(cyc)+1
	  EndIf
	  If cTaunt(cyc)=0 Then pAnim(cyc)=0 : pReady(cyc)=1
	  pFrame(cyc)=pTauntFrame(cyc)
	 EndIf
	 ;ssss SPECIAL IGNITION TAUNT
	 If pAnim(cyc)=61
	  If pCarrying(cyc)>0 Or pHolding(cyc)>0 Then Drop(cyc) 
	  pFrame(cyc)=TauntFrameA(pTauntX(cyc))
	  If pAnimTim(cyc)>30 Then pFrame(cyc)=TauntFrameB(pTauntX(cyc))
	  If pAnimTim(cyc)>60 Then pAnim(cyc)=0 : pReady(cyc)=1
	  If pAnimTim(cyc)=2 Then pSpecial(cyc)=1 : pSpecialTim(cyc)=900 : Pop(cyc,2,Float(attPop(cyc))/100) : Pop(cyc,11,Float(attPop(cyc))/100) : entScore=entScore+attPop(cyc)/10
	 EndIf
	 ;entrance gesture
	 If pAnim(cyc)=62
	  If pJob(cyc)=0 Then wX#(cyc)=-650 : pY#(cyc)=202 : pZ(cyc)=202 Else wX#(cyc)=-680 : pY#(cyc)=200 : pZ(cyc)=200
	  If pHolding(cyc)>0
	   pFrame(cyc)=weapFrame(weapType(pHolding(cyc)))+2
	   If pAnimTim(cyc)>10 Then pFrame(cyc)=weapFrame(weapType(pHolding(cyc)))
	   If pAnimTim(cyc)>25 Then pFrame(cyc)=weapFrame(weapType(pHolding(cyc)))+3
	   If pAnimTim(cyc)>55 Then pFrame(cyc)=weapFrame(weapType(pHolding(cyc)))
	   If pAnimTim(cyc)>85 Then pAnim(cyc)=0 : pReady(cyc)=1
	  Else
	   pFrame(cyc)=pRunFrame(cyc)+2
	   If pAnimTim(cyc)>10 Then pFrame(cyc)=pRunFrame(cyc)
	   If pAnimTim(cyc)>25 Then pFrame(cyc)=TauntFrameA(pTaunt1(cyc))
	   If pAnimTim(cyc)>55 Then pFrame(cyc)=TauntFrameB(pTaunt1(cyc))
	   If pAnimTim(cyc)>85 Then pAnim(cyc)=0 : pReady(cyc)=1
	  EndIf
	 EndIf
	 ;******^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^******
	 ;only animations below >99< are checked for pain!
	 ;/////////////// CLIMBING /////////////////////////
	 ;climb up into ring
	 If pAnim(cyc)=330
	  pFrame(cyc)=40 : pY#(cyc)=415 : pInside(cyc)=1 : pZ(cyc)=403
	  If pAnimTim(cyc)>10 Then pFrame(cyc)=41 : pY#(cyc)=395
	  If pAnimTim(cyc)>20 Then pFrame(cyc)=370 : pY#(cyc)=325
	  If pAnimTim(cyc)>30 Then pFrame(cyc)=372 : pY#(cyc)=315
	  If pAnimTim(cyc)>40 Then pFrame(cyc)=pCrouchFrame(cyc) : pY#(cyc)=310 : pZ(cyc)=pY#(cyc)
	  If pAnimTim(cyc)>55 Then pFrame(cyc)=pStandFrame(cyc) : pY#(cyc)=310
	  If pAnimTim(cyc)=>60 Then pAnim(cyc)=0 : pReady(cyc)=1 : pY#(cyc)=310
	  If pAnimTim(cyc)>20 And pCarrying(cyc)>0 Then iY#(pCarrying(cyc))=310
	 EndIf
	 ;climb down out of ring
	 If pAnim(cyc)=331
	  pFrame(cyc)=pCrouchFrame(cyc) : pY#(cyc)=310 : pInside(cyc)=0
	  If pAnimTim(cyc)>15 Then pFrame(cyc)=372 : pY#(cyc)=315
	  If pAnimTim(cyc)>25 Then pFrame(cyc)=371 : pY#(cyc)=325
	  If pAnimTim(cyc)>35 Then pFrame(cyc)=41 : pY#(cyc)=395 : pZ(cyc)=410
	  If pAnimTim(cyc)>45 Then pFrame(cyc)=40 : pY#(cyc)=415
	  If pAnimTim(cyc)=>55 Then pAnim(cyc)=0 : pReady(cyc)=1 : pY#(cyc)=415
	 EndIf
	 ;climb into right side
	 If pAnim(cyc)=332
	  If pY#(cyc)<170 Then pY#(cyc)=170
	  pFrame(cyc)=20 : wX#(cyc)=305 : pInside(cyc)=1 : pZ(cyc)=pY#(cyc)
	  If pAnimTim(cyc)>15 Then pFrame(cyc)=411 : wX#(cyc)=270
	  If pAnimTim(cyc)=16 Then pY#(cyc)=pY#(cyc)-45
	  If pAnimTim(cyc)>30 Then pFrame(cyc)=412 : wX#(cyc)=245
	  If pAnimTim(cyc)>45 Then pFrame(cyc)=413 : wX#(cyc)=210
	  If pAnimTim(cyc)>60 Then pFrame(cyc)=pStandFrame(cyc) : wX#(cyc)=200
	  If pAnimTim(cyc)=>70 Then pAnim(cyc)=0 : pReady(cyc)=1 : wX#(cyc)=200
	 EndIf
	 ;climb out of right side
	 If pAnim(cyc)=333
	  pFrame(cyc)=413 : wX#(cyc)=210 : pInside(cyc)=0 : pDir(cyc)=1 : pZ(cyc)=pY#(cyc)
	  If pAnimTim(cyc)>15 Then pFrame(cyc)=412 : wX#(cyc)=245
	  If pAnimTim(cyc)>30 Then pFrame(cyc)=411 : wX#(cyc)=270
	  If pAnimTim(cyc)>45 Then pFrame(cyc)=20 : wX#(cyc)=305
	  If pAnimTim(cyc)=46 Then pY#(cyc)=pY#(cyc)+45
	  If pAnimTim(cyc)>60 Then pFrame(cyc)=pStandFrame(cyc) : wX#(cyc)=316
	  If pAnimTim(cyc)=>70 Then pAnim(cyc)=0 : pReady(cyc)=1 : wX#(cyc)=316
	 EndIf
	 ;climb into left side
	 If pAnim(cyc)=334
	  If pY#(cyc)<170 Then pY#(cyc)=170
	  pFrame(cyc)=20 : wX#(cyc)=-305 : pInside(cyc)=1 : pZ(cyc)=pY#(cyc)
	  If pAnimTim(cyc)>15 Then pFrame(cyc)=411 : wX#(cyc)=-270
	  If pAnimTim(cyc)=16 Then pY#(cyc)=pY#(cyc)-45
	  If pAnimTim(cyc)>30 Then pFrame(cyc)=412 : wX#(cyc)=-245
	  If pAnimTim(cyc)>45 Then pFrame(cyc)=413 : wX#(cyc)=-210
	  If pAnimTim(cyc)>60 Then pFrame(cyc)=pStandFrame(cyc) : wX#(cyc)=-200
	  If pAnimTim(cyc)=>70 Then pAnim(cyc)=0 : pReady(cyc)=1 : wX#(cyc)=-200
	 EndIf
	 ;climb out of left side
	 If pAnim(cyc)=335
	  pFrame(cyc)=413 : wX#(cyc)=-210 : pInside(cyc)=0 : pDir(cyc)=0 : pZ(cyc)=pY#(cyc)
	  If pAnimTim(cyc)>15 Then pFrame(cyc)=412 : wX#(cyc)=-245
	  If pAnimTim(cyc)>30 Then pFrame(cyc)=411 : wX#(cyc)=-270
	  If pAnimTim(cyc)>45 Then pFrame(cyc)=20 : wX#(cyc)=-305
	  If pAnimTim(cyc)=46 Then pY#(cyc)=pY#(cyc)+45
	  If pAnimTim(cyc)>60 Then pFrame(cyc)=pStandFrame(cyc) : wX#(cyc)=-316
	  If pAnimTim(cyc)=>70 Then pAnim(cyc)=0 : pReady(cyc)=1 : wX#(cyc)=-316
	 EndIf
	 ;climb up the upper right TURNBUCKLE
	 If pAnim(cyc)=336
	  If pHolding(cyc)>0 And weapClimbable(weapType(pHolding(cyc)))=0 Then Drop(cyc)
	  pFrame(cyc)=21 : wX#(cyc)=195 : pY#(cyc)=165 : pDir(cyc)=0 : pZ(cyc)=170
	  If pAnimTim(cyc)>15 Then pFrame(cyc)=23 : wX#(cyc)=199 : pY#(cyc)=150
	  If pAnimTim(cyc)>30 Then pFrame(cyc)=22 : wX#(cyc)=206 : pY#(cyc)=133
	  If pAnimTim(cyc)=30 ;knock off
	   For v=1 To no_plays
	    If wX#(cyc)>wX#(v)-60 And wX#(cyc)<wX#(v)+60 And pY#(v)=100 And pAnim(v)=350 And cyc<>v
	     PlaySound sHit(3) : pFoc(v)=cyc : PlaySound sPain(3)
	     Pop(v,Rnd(4,8),Float(attPop(v))/100) : entScore=entScore+10
	     pDir(v)=0 :pHealth(v)=pHealth(v)-5 : pHP(v)=1
	     pAnimTim(v)=0 : pReady(v)=0 : pGround(v)=pY#(v)+150
	     If pHolding(v)>0 Then pAnim(v)=353 Else pAnim(v)=351
	     If optCage=1 Then pDir(v)=1 : pGround(v)=pY#(v)+100
	    EndIf
	   Next
	  EndIf
	  If pAnimTim(cyc)>45 Then pFrame(cyc)=402 : wX#(cyc)=208 : pY#(cyc)=100
	  If pAnimTim(cyc)=>55 Then pAnim(cyc)=350 : pReady(cyc)=0
	 EndIf
	 ;climb down from the upper right TURNBUCKLE
	 If pAnim(cyc)=337
	  pFrame(cyc)=402 : wX#(cyc)=208 : pY#(cyc)=100 : pDir(cyc)=0 : pZ(cyc)=170
	  If pAnimTim(cyc)>15 Then pFrame(cyc)=22 : wX#(cyc)=206 : pY#(cyc)=133
	  If pAnimTim(cyc)>30 Then pFrame(cyc)=23 : wX#(cyc)=199 : pY#(cyc)=150
	  If pAnimTim(cyc)>45 Then pFrame(cyc)=21 : wX#(cyc)=195 : pY#(cyc)=170
	  If pAnimTim(cyc)=>65 Then pAnim(cyc)=0 : pReady(cyc)=1
	 EndIf
	 ;climb up the upper left TURNBUCKLE
	 If pAnim(cyc)=338
	  If pHolding(cyc)>0 And weapClimbable(weapType(pHolding(cyc)))=0 Then Drop(cyc)
	  pFrame(cyc)=21 : wX#(cyc)=-195 : pY#(cyc)=165 : pDir(cyc)=1 : pZ(cyc)=170
	  If pAnimTim(cyc)>15 Then pFrame(cyc)=23 : wX#(cyc)=-199 : pY#(cyc)=150
	  If pAnimTim(cyc)>30 Then pFrame(cyc)=22 : wX#(cyc)=-206 : pY#(cyc)=133
	  If pAnimTim(cyc)=30 ;knock off
	   For v=1 To no_plays
	    If wX#(cyc)>wX#(v)-60 And wX#(cyc)<wX#(v)+60 And pY#(v)=100 And pAnim(v)=350 And cyc<>v
	     PlaySound sHit(3) : pFoc(v)=cyc : PlaySound sPain(3)
	     Pop(v,Rnd(4,8),Float(attPop(v))/100) : entScore=entScore+10
	     pDir(v)=1 :pHealth(v)=pHealth(v)-5 : pHP(v)=1
	     pAnimTim(v)=0 : pReady(v)=0 : pGround(v)=pY#(v)+150
	     If pHolding(v)>0 Then pAnim(v)=353 Else pAnim(v)=351
	     If optCage=1 Then pDir(v)=0 : pGround(v)=pY#(v)+100
	    EndIf
	   Next
	  EndIf
	  If pAnimTim(cyc)>45 Then pFrame(cyc)=402 : wX#(cyc)=-208 : pY#(cyc)=100
	  If pAnimTim(cyc)=>55 Then pAnim(cyc)=350 : pReady(cyc)=0
	 EndIf
	 ;climb down from the upper left TURNBUCKLE
	 If pAnim(cyc)=339
	  pFrame(cyc)=402 : wX#(cyc)=-208 : pY#(cyc)=100 : pDir(cyc)=1 : pZ(cyc)=170
	  If pAnimTim(cyc)>15 Then pFrame(cyc)=22 : wX#(cyc)=-206 : pY#(cyc)=133
	  If pAnimTim(cyc)>30 Then pFrame(cyc)=23 : wX#(cyc)=-199 : pY#(cyc)=150
	  If pAnimTim(cyc)>45 Then pFrame(cyc)=21 : wX#(cyc)=-195 : pY#(cyc)=170
	  If pAnimTim(cyc)=>65 Then pAnim(cyc)=0 : pReady(cyc)=1
	 EndIf
	 ;climb up the lower right TURNBUCKLE
	 If pAnim(cyc)=340
	  If pHolding(cyc)>0 And weapClimbable(weapType(pHolding(cyc)))=0 Then Drop(cyc)
	  pFrame(cyc)=21 : wX#(cyc)=229 : pY#(cyc)=309 : pDir(cyc)=0 : pZ(cyc)=310
	  If pAnimTim(cyc)>15 Then pFrame(cyc)=23 : wX#(cyc)=235 : pY#(cyc)=293
	  If pAnimTim(cyc)>30 Then pFrame(cyc)=22 : wX#(cyc)=240 : pY#(cyc)=269
	  If pAnimTim(cyc)=30 ;knock off
	   For v=1 To no_plays
	    If wX#(cyc)>wX#(v)-60 And wX#(cyc)<wX#(v)+60 And pY#(v)=248 And pAnim(v)=350 And cyc<>v
	     PlaySound sHit(3) : pFoc(v)=cyc : PlaySound sPain(3)
	     Pop(v,Rnd(4,8),Float(attPop(v))/100) : entScore=entScore+10
	     pDir(v)=0 :pHealth(v)=pHealth(v)-5 : pHP(v)=1
	     pAnimTim(v)=0 : pReady(v)=0 : pGround(v)=pY#(v)+200
	     If pHolding(v)>0 Then pAnim(v)=353 Else pAnim(v)=351
	     If optCage=1 Then pDir(v)=1 : pGround(v)=300
	    EndIf
	   Next
	  EndIf
	  If pAnimTim(cyc)>45 Then pFrame(cyc)=402 : wX#(cyc)=248 : pY#(cyc)=248 : pZ(cyc)=403
	  If pAnimTim(cyc)=>55 Then pAnim(cyc)=350 : pReady(cyc)=0
	 EndIf
	 ;climb down the lower right TURNBUCKLE
	 If pAnim(cyc)=341
	  pFrame(cyc)=402 : wX#(cyc)=248 : pY#(cyc)=248 : pDir(cyc)=0 : pZ(cyc)=403
	  If pAnimTim(cyc)>15 Then pFrame(cyc)=22 : wX#(cyc)=240 : pY#(cyc)=269 : pZ(cyc)=310
	  If pAnimTim(cyc)>30 Then pFrame(cyc)=23 : wX#(cyc)=230 : pY#(cyc)=293
	  If pAnimTim(cyc)>45 Then pFrame(cyc)=21 : wX#(cyc)=210 : pY#(cyc)=309
	  If pAnimTim(cyc)=>65 Then pAnim(cyc)=0 : pReady(cyc)=1
	 EndIf
	 ;climb up the lower left TURNBUCKLE
	 If pAnim(cyc)=342
	  If pHolding(cyc)>0 And weapClimbable(weapType(pHolding(cyc)))=0 Then Drop(cyc)
	  pFrame(cyc)=21 : wX#(cyc)=-229 : pY#(cyc)=309 : pDir(cyc)=1 : pZ(cyc)=310
	  If pAnimTim(cyc)>15 Then pFrame(cyc)=23 : wX#(cyc)=-235 : pY#(cyc)=293
	  If pAnimTim(cyc)>30 Then pFrame(cyc)=22 : wX#(cyc)=-240 : pY#(cyc)=269
	  If pAnimTim(cyc)=30 ;knock off
	   For v=1 To no_plays
	    If wX#(cyc)>wX#(v)-60 And wX#(cyc)<wX#(v)+60 And pY#(v)=248 And pAnim(v)=350 And cyc<>v
	     PlaySound sHit(3) : pFoc(v)=cyc : PlaySound sPain(3)
	     Pop(v,Rnd(4,8),Float(attPop(v))/100) : entScore=entScore+10
	     pDir(v)=1 :pHealth(v)=pHealth(v)-5 : pHP(v)=1
	     pAnimTim(v)=0 : pReady(v)=0 : pGround(v)=pY#(v)+200
	     If pHolding(v)>0 Then pAnim(v)=353 Else pAnim(v)=351
	     If optCage=1 Then pDir(v)=0 : pGround(v)=300
	    EndIf
	   Next
	  EndIf
	  If pAnimTim(cyc)>45 Then pFrame(cyc)=402 : wX#(cyc)=-248 : pY#(cyc)=248 : pZ(cyc)=403
	  If pAnimTim(cyc)=>55 Then pAnim(cyc)=350 : pReady(cyc)=0
	 EndIf
	 ;climb down the lower left TURNBUCKLE
	 If pAnim(cyc)=343
	  pFrame(cyc)=402 : wX#(cyc)=-248 : pY#(cyc)=248 : pDir(cyc)=1 : pZ(cyc)=403
	  If pAnimTim(cyc)>15 Then pFrame(cyc)=22 : wX#(cyc)=-240 : pY#(cyc)=269 : pZ(cyc)=310
	  If pAnimTim(cyc)>30 Then pFrame(cyc)=23 : wX#(cyc)=-230 : pY#(cyc)=293
	  If pAnimTim(cyc)>45 Then pFrame(cyc)=21 : wX#(cyc)=-210 : pY#(cyc)=309
	  If pAnimTim(cyc)=>65 Then pAnim(cyc)=0 : pReady(cyc)=1
	 EndIf
	 ;climb under ring!
	 If pAnim(cyc)=345
	  pFrame(cyc)=pStandFrame(cyc) : pReady(cyc)=0
	  If pAnimTim(cyc)>10 Then pFrame(cyc)=pCrouchFrame(cyc)
	  If pAnimTim(cyc)>30 Then pFrame(cyc)=472
	  If pAnimTim(cyc)>45
	   pHeat(cyc)=pHeat(cyc)-Rnd(0,1)
	   pY#(cyc)=407 : pZ(cyc)=397
	   If cLeft(cyc)=1 Then wX#(cyc)=wX#(cyc)-1.0 : pDir(cyc)=1
	   If cRight(cyc)=1 Then wX#(cyc)=wX#(cyc)+1.0 : pDir(cyc)=0
	   If wX#(cyc)<-261 Then wX#(cyc)=-261
	   If wX#(cyc)>261 Then wX#(cyc)=261
	   If cDown(cyc)=1 Then pAnimTim(cyc)=0 : pAnim(cyc)=346
	  EndIf
	 EndIf
	 ;climb out from under ring!
	 If pAnim(cyc)=346
	  pFrame(cyc)=472 : pY#(cyc)=410 : pZ(cyc)=397 : pReady(cyc)=0
	  If pAnimTim(cyc)>10 Then pFrame(cyc)=472 : pY#(cyc)=415 : pZ(cyc)=415
	  If pAnimTim(cyc)>25 Then pFrame(cyc)=pCrouchFrame(cyc) : pY#(cyc)=415 : pZ(cyc)=415
	  If pAnimTim(cyc)>45 Then pFrame(cyc)=pStandFrame(cyc) : pY#(cyc)=415 : pZ(cyc)=415
	  If pAnimTim(cyc)>55 Then pAnim(cyc)=0 : pReady(cyc)=1 
	 EndIf
	 ;perch on turnbuckle
	 If pAnim(cyc)=350
	  pFrame(cyc)=402
	  If pHolding(cyc)>0 Then pFrame(cyc)=weapFrame(weapType(pHolding(cyc)))+7
	  If cLeft(cyc)=1 Then pDir(cyc)=1
	  If cRight(cyc)=1 Then pDir(cyc)=0
	  ;cage restrictions
	  If optCage=1
	   If wX#(cyc)=208 And pY#(cyc)=100 Then pDir(cyc)=1
	   If wX#(cyc)=-208 And pY#(cyc)=100 Then pDir(cyc)=0
	   If wX#(cyc)=248 And pY#(cyc)=248 Then pDir(cyc)=1
	   If wX#(cyc)=-248 And pY#(cyc)=248 Then pDir(cyc)=0
	  EndIf
	  If pControl(cyc)=0 ;cpu action
	   cDown(cyc)=0
	   randy=Rnd(0,400)
	   If randy=<5 Then cPunch(cyc)=1
	   If randy=10 Then cKick(cyc)=1
	   If randy=>395 Then cDown(cyc)=1
	   If optCage=1 And pJob(cyc)=1 Then cDown(cyc)=1 : cPunch(cyc)=0 : cKick(cyc)=0
	  EndIf
	  ;declaw tag teamers!
	  If teams=2 And pChaosTim(cyc)=0 And tmLegal(pTeam(cyc))<>cyc
	   cPunch(cyc)=0 : cKick(cyc)=0 : cBig(cyc)=0
	  EndIf
	  If cDown(cyc)=1 
	   pAnimTim(cyc)=0 : pReady(cyc)=0
	   If wX#(cyc)=208 And pY#(cyc)=100 Then pAnim(cyc)=337 : pWalkAtt(cyc)=1
	   If wX#(cyc)=-208 And pY#(cyc)=100 Then pAnim(cyc)=339 : pWalkAtt(cyc)=1
	   If wX#(cyc)=248 And pY#(cyc)=248 Then pAnim(cyc)=341 : pWalkAtt(cyc)=1
	   If wX#(cyc)=-248 And pY#(cyc)=248 Then pAnim(cyc)=343 : pWalkAtt(cyc)=1
	  EndIf
	  If cPunch(cyc)=1
	   Pop(cyc,5,Rnd(0.1,Float(attPop(cyc))/100)) 
	   pAnimTim(cyc)=0 : pReady(cyc)=0
	   If pHolding(cyc)>0 Then pAnim(cyc)=353 Else pAnim(cyc)=351
	   If pY#(cyc)=100 
	    If wX#(cyc)<-100 And pDir(cyc)=1 pGround(cyc)=pY#(cyc)+(120+(attAgl(cyc)/2))
	    If wX#(cyc)>100 And pDir(cyc)=0 pGround(cyc)=pY#(cyc)+(120+(attAgl(cyc)/2))
	    If wX#(cyc)<-100 And pDir(cyc)=0 pGround(cyc)=pY#(cyc)+(70+(attAgl(cyc)/2))
	    If wX#(cyc)>100 And pDir(cyc)=1 pGround(cyc)=pY#(cyc)+(70+(attAgl(cyc)/2))
	   EndIf
	   If pY#(cyc)=248 Then pGround(cyc)=pY#(cyc)+(170+(attAgl(cyc)/2))
	  EndIf
	  If cKick(cyc)=1 
	   Pop(cyc,5,Rnd(0.1,Float(attPop(cyc))/100)) 
	   pAnimTim(cyc)=0 : pReady(cyc)=0 : pHP(cyc)=1
	   If pHolding(cyc)>0 Then pAnim(cyc)=355 Else pAnim(cyc)=354
	   If pY#(cyc)=100
	    If wX#(cyc)<-100 And pDir(cyc)=1 pGround(cyc)=pY#(cyc)+(120+(attAgl(cyc)/2))
	    If wX#(cyc)>100 And pDir(cyc)=0 pGround(cyc)=pY#(cyc)+(120+(attAgl(cyc)/2))
	    If wX#(cyc)<-100 And pDir(cyc)=0 pGround(cyc)=pY#(cyc)+(70+(attAgl(cyc)/2))
	    If wX#(cyc)>100 And pDir(cyc)=1 pGround(cyc)=pY#(cyc)+(70+(attAgl(cyc)/2))
	   EndIf
	   If pY#(cyc)=248 Then pGround(cyc)=pY#(cyc)+(170+(attAgl(cyc)/2))
	  EndIf
	  If cBig(cyc)=1 And pHolding(cyc)>0 And weapType(pHolding(cyc))=1
	   Pop(cyc,5,Rnd(0.1,Float(attPop(cyc))/100)) 
	   pAnimTim(cyc)=0 : pReady(cyc)=0 : pAnim(cyc)=357
	   If pY#(cyc)=100 
	    If wX#(cyc)<-100 And pDir(cyc)=1 pGround(cyc)=pY#(cyc)+(120+(attAgl(cyc)/2))
	    If wX#(cyc)>100 And pDir(cyc)=0 pGround(cyc)=pY#(cyc)+(120+(attAgl(cyc)/2))
	    If wX#(cyc)<-100 And pDir(cyc)=0 pGround(cyc)=pY#(cyc)+(70+(attAgl(cyc)/2))
	    If wX#(cyc)>100 And pDir(cyc)=1 pGround(cyc)=pY#(cyc)+(70+(attAgl(cyc)/2))
	   EndIf
	   If pY#(cyc)=248 Then pGround(cyc)=pY#(cyc)+(170+(attAgl(cyc)/2))
	  EndIf
	  If optCage=1 And pGround(cyc)>310 Then pGround(cyc)=310
	 EndIf
	 ;normal FLYING attack
	 If pAnim(cyc)=351
	  fly=Float(attAgl(cyc))/35
	  pFrame(cyc)=405
	  If pAnimTim(cyc)>10 And pAnimTim(cyc)=<25 
	   pFrame(cyc)=22
	   If pDir(cyc)=0 Then wX#(cyc)=wX#(cyc)+fly Else wX#(cyc)=wX#(cyc)-fly
	   pY#(cyc)=pY#(cyc)-1.0
	  EndIf
	  If pAnimTim(cyc)>25 And pAnimTim(cyc)=<40  
	   pFrame(cyc)=BigFrameA(pFlyStyle(cyc))
	   If pDir(cyc)=0 Then wX#(cyc)=wX#(cyc)+fly Else wX#(cyc)=wX#(cyc)-fly
	   pY#(cyc)=pY#(cyc)+1.0
	  EndIf
	  If pAnimTim(cyc)>40
	   pFrame(cyc)=BigFrameA(pFlyStyle(cyc))
	   If pAnimTim(cyc)>40 Then pFrame(cyc)=BigFrameB(pFlyStyle(cyc))
	   If pDir(cyc)=0 Then wX#(cyc)=wX#(cyc)+fly Else wX#(cyc)=wX#(cyc)-fly
	   pY#(cyc)=pY#(cyc)+2.5
	  EndIf
	  If pAnimTim(cyc)>10 ;airtime
	   If pDir(cyc)=0 And cLeft(cyc)=1 Then wX#(cyc)=wX#(cyc)-(fly/2)
	   If pDir(cyc)=1 And cRight(cyc)=1 Then wX#(cyc)=wX#(cyc)+(fly/2)
	  EndIf
	  ;connected?
	  If pAnimTim(cyc)>40
	   For v=1 To no_plays
	    facing=0
	    If pDir(cyc)=0 And wX#(cyc)=<wX#(v) Then facing=1
	    If pDir(cyc)=1 And wX#(cyc)=>wX#(v) Then facing=1
	    If wX#(cyc)>wX#(v)-BigRange(pFlyStyle(cyc)) And wX#(cyc)<wX#(v)+BigRange(pFlyStyle(cyc)) And pY#(cyc)>pZ(v)-10 And pY#(cyc)<pZ(v)+10 And cyc<>v And facing=1 And pDown(v)=0 And AttackViable(pAnim(v))=1 And pHP(v)>0
	     If pCarrying(cyc)>0 Then Drop(cyc)
	     pHurting(cyc)=v : pFoc(v)=cyc : pGround(cyc)=pZ(v)
	     randy=Rnd(0,2) 
		 If randy=0 Then PlaySound sPain(2)
	     PlaySound BigSound(pFlyStyle(cyc))
	     pAnimTim(v)=0 : pAnim(v)=20 : pReady(v)=0 : pHurtReady(v)=0
		 If pDir(cyc)=0 Then wX#(v)=wX#(v)+16 : pFallDir(v)=0 Else wX#(v)=wX#(v)-16 : pFallDir(v)=1
		 pHP(v)=0 : pHealth(v)=pHealth(v)-(BigDamage(pFlyStyle(cyc))+Rnd(1,attStr(cyc)/20)) : Smash(v)
		 If pFlyStyle(cyc)=13 Or pFlyStyle(cyc)=14 Then BleedSpurt(v)
		 If pFlyStyle(cyc)=19 Or pFlyStyle(cyc)=21 Then BleedSpurt(v) : BleedSpurt(v)
		 pHeat(cyc)=pHeat(cyc)+3 : pHeat(v)=pHeat(v)-1 : pDeadFrame(v)=375
		 pDT(v)=(200-pHealth(v))*3 : Pop(cyc,Rnd(2,7),Rnd(0.1,Float(attPop(cyc))/100)) 
		 entScore=entScore+(BigDamage(pFlyStyle(cyc))*(attStr(cyc)/20))
	    EndIf
	   Next
	   If pHurting(cyc)>0 Then pZ(cyc)=pZ(pHurting(cyc))+2
	  EndIf
	  If pAnimTim(cyc)>10 Then pZ(cyc)=pGround(cyc)
	  If pAnimTim(cyc)>10 And optCage=1 And pZ(cyc)>310 Then pZ(cyc)=310
	  If wX#(cyc)<-200 Or wX#(cyc)>200 Or pY#(cyc)>310 Then pInside(cyc)=0
	  If pY#(cyc)=>pGround(cyc) Then pAnim(cyc)=352 : pAnimTim(cyc)=0 : pReady(cyc)=0 : PlaySound sFall : pHP(cyc)=pHP(cyc)-2
	 EndIf
	 ;weapon FLYING attack
	 If pAnim(cyc)=353
	  fly=Float(attAgl(cyc))/35
	  pFrame(cyc)=weapFrame(weapType(pHolding(cyc)))+7
	  If pAnimTim(cyc)>10 And pAnimTim(cyc)=<25 
	   pFrame(cyc)=weapFrame(weapType(pHolding(cyc)))+2
	   If pDir(cyc)=0 Then wX#(cyc)=wX#(cyc)+fly Else wX#(cyc)=wX#(cyc)-fly
	   pY#(cyc)=pY#(cyc)-1.0
	  EndIf
	  If pAnimTim(cyc)>25 And pAnimTim(cyc)=<40  
	   pFrame(cyc)=weapFrame(weapType(pHolding(cyc)))+4
	   If pDir(cyc)=0 Then wX#(cyc)=wX#(cyc)+fly Else wX#(cyc)=wX#(cyc)-fly
	   pY#(cyc)=pY#(cyc)+1.0
	  EndIf
	  If pAnimTim(cyc)>40
	   pFrame(cyc)=weapFrame(weapType(pHolding(cyc)))+4
	   If pAnimTim(cyc)>40 Then pFrame(cyc)=weapFrame(weapType(pHolding(cyc)))+5
	   If pDir(cyc)=0 Then wX#(cyc)=wX#(cyc)+fly Else wX#(cyc)=wX#(cyc)-fly
	   pY#(cyc)=pY#(cyc)+2.5
	  EndIf
	  If pAnimTim(cyc)>10 ;airtime
	   If pDir(cyc)=0 And cLeft(cyc)=1 Then wX#(cyc)=wX#(cyc)-(fly/2)
	   If pDir(cyc)=1 And cRight(cyc)=1 Then wX#(cyc)=wX#(cyc)+(fly/2)
	  EndIf
	  ;connected?
	  If pAnimTim(cyc)>40
	   For v=1 To no_plays
	    facing=0
	    If pDir(cyc)=0 And wX#(cyc)=<wX#(v) Then facing=1
	    If pDir(cyc)=1 And wX#(cyc)=>wX#(v) Then facing=1
	    If wX#(cyc)>wX#(v)-weapRange(weapType(pHolding(cyc))) And wX#(cyc)<wX#(v)+weapRange(weapType(pHolding(cyc))) And pY#(cyc)>pZ(v)-10 And pY#(cyc)<pZ(v)+10 And cyc<>v And facing=1 And pDown(v)=0 And AttackViable(pAnim(v))=1 And pHP(v)>0
	     If pCarrying(cyc)>0 Then Drop(cyc)
	     pHurting(cyc)=v : pFoc(v)=cyc : pGround(cyc)=pZ(v)
		 PlaySound sPain(2) : PlaySound weapSound(weapType(pHolding(cyc)))
	     pAnimTim(v)=0 : pAnim(v)=20 : pReady(v)=0 : pHurtReady(v)=0
		 If pDir(cyc)=0 Then wX#(v)=wX#(v)+16 : pFallDir(v)=0 Else wX#(v)=wX#(v)-16 : pFallDir(v)=1
		 pHP(v)=0 : pHealth(v)=pHealth(v)-(weapDamage(weapType(pHolding(cyc)))+Rnd(1,attStr(cyc)/20)) : Smash(v)
		 BleedSpurt(v) : BleedSpurt(v) : pDeadFrame(v)=375 : Blade(v,10)
		 pHeat(cyc)=pHeat(cyc)+3 : pHeat(v)=pHeat(v)-1
		 If pJob(cyc)=0 And pJob(v)=<1 And pMatchState(cyc)=1 And pMatchState(v)=1 Then DQ(cyc,v)
		 pDT(v)=(200-pHealth(v))*3 : Pop(cyc,Rnd(2,7),Rnd(0.1,Float(attPop(cyc))/100)) 
		 entScore=entScore+(weapDamage(weapType(pHolding(cyc)))*(attStr(cyc)/20))
		 entHard=entHard+weapDamage(weapType(pHolding(cyc)))
	    EndIf
	   Next
	   If pHurting(cyc)>0 Then pZ(cyc)=pZ(pHurting(cyc))+2
	  EndIf
	  If pAnimTim(cyc)>10 Then pZ(cyc)=pGround(cyc)
	  If pAnimTim(cyc)>10 And optCage=1 And pZ(cyc)>310 Then pZ(cyc)=310
	  If wX#(cyc)<-200 Or wX#(cyc)>200 Or pY#(cyc)>310 Then pInside(cyc)=0
	  If pY#(cyc)=>pGround(cyc) 
	   pAnim(cyc)=352 : pAnimTim(cyc)=0 : pReady(cyc)=0
	   PlaySound sFall : pHP(cyc)=pHP(cyc)-2
	   If weapCrushable(weapType(pHolding(cyc)))=1 Then PlaySound weapSound(weapType(pHolding(cyc))) Else PlaySound sImpact
	  EndIf
	 EndIf
	 ;FLYING VAN DAMINATOR
	 If pAnim(cyc)=357
	  fly=Float(attAgl(cyc))/35
	  pFrame(cyc)=507
	  If pAnimTim(cyc)>10 And pAnimTim(cyc)=<25 
	   pFrame(cyc)=502
	   If pDir(cyc)=0 Then wX#(cyc)=wX#(cyc)+fly Else wX#(cyc)=wX#(cyc)-fly
	   pY#(cyc)=pY#(cyc)-1.0
	  EndIf
	  If pAnimTim(cyc)>25 And pAnimTim(cyc)=<40  
	   pFrame(cyc)=161
	   If pDir(cyc)=0 Then wX#(cyc)=wX#(cyc)+fly Else wX#(cyc)=wX#(cyc)-fly
	   pY#(cyc)=pY#(cyc)+1.0
	  EndIf
	  If pAnimTim(cyc)>40
	   pFrame(cyc)=161
	   If pAnimTim(cyc)>40 Then pFrame(cyc)=283
	   If pDir(cyc)=0 Then wX#(cyc)=wX#(cyc)+fly Else wX#(cyc)=wX#(cyc)-fly
	   pY#(cyc)=pY#(cyc)+2.5
	  EndIf
	  If pAnimTim(cyc)>10 ;airtime
	   If pDir(cyc)=0 And cLeft(cyc)=1 Then wX#(cyc)=wX#(cyc)-(fly/2)
	   If pDir(cyc)=1 And cRight(cyc)=1 Then wX#(cyc)=wX#(cyc)+(fly/2)
	  EndIf
	  ;connected?
	  If pAnimTim(cyc)>40
	   For v=1 To no_plays
	    facing=0
	    If pDir(cyc)=0 And wX#(cyc)=<wX#(v) Then facing=1
	    If pDir(cyc)=1 And wX#(cyc)=>wX#(v) Then facing=1
	    If wX#(cyc)>wX#(v)-60 And wX#(cyc)<wX#(v)+60 And pY#(cyc)>pZ(v)-10 And pY#(cyc)<pZ(v)+10 And cyc<>v And facing=1 And pDown(v)=0 And AttackViable(pAnim(v))=1 And pHP(v)>0
	     pHurting(cyc)=v : pFoc(v)=cyc : pGround(cyc)=pZ(v)
		 PlaySound sPain(3) : PlaySound sChair
	     pAnimTim(v)=0 : pAnim(v)=20 : pReady(v)=0 : pHurtReady(v)=0
		 If pDir(cyc)=0 Then wX#(v)=wX#(v)+16 : pFallDir(v)=0 Else wX#(v)=wX#(v)-16 : pFallDir(v)=1
		 pHP(v)=0 : pHealth(v)=pHealth(v)-10 : Smash(v) : Blade(v,5)
		 BleedSpurt(v) : BleedSpurt(v) : pDeadFrame(v)=375
		 If pJob(cyc)=0 And pJob(v)=<1 And pMatchState(cyc)=1 And pMatchState(v)=1 Then DQ(cyc,v)
		 pDT(v)=(200-pHealth(v))*3 : Pop(cyc,Rnd(2,7),Float(attPop(cyc))/100) 
		 entScore=entScore+30 : entHard=entHard+5
	    EndIf
	   Next
	   If pHurting(cyc)>0 Then pZ(cyc)=pZ(pHurting(cyc))+2
	  EndIf
	  If pAnimTim(cyc)>10 Then pZ(cyc)=pGround(cyc)
	  If pAnimTim(cyc)>10 And optCage=1 And pZ(cyc)>310 Then pZ(cyc)=310
	  If wX#(cyc)<-200 Or wX#(cyc)>200 Or pY#(cyc)>310 Then pInside(cyc)=0
	  If pY#(cyc)=>pGround(cyc) 
	   pAnim(cyc)=352 : pAnimTim(cyc)=0 : pReady(cyc)=0
	   PlaySound sFall : pHP(cyc)=pHP(cyc)-2
	   PlaySound sChair : Drop(cyc)
	  EndIf
	 EndIf
	 ;land from flying attack
	 If pAnim(cyc)=352
	  pZ(cyc)=pY#(cyc)
	  If pCarrying(cyc)>0 Then Drop(cyc)
	  If pAnimTim(cyc)=1 Then Smash(cyc)
	  pFrame(cyc)=22
	  If pHolding(cyc)>0 Then pFrame(cyc)=weapFrame(weapType(pHolding(cyc)))+6
	  If pAnimTim(cyc)>10 
	   pFrame(cyc)=401
	   If pHolding(cyc)>0 Then pFrame(cyc)=weapFrame(weapType(pHolding(cyc)))+7
	  EndIf
	  If pAnimTim(cyc)>30 Then pFrame(cyc)=pStandFrame(cyc)
	  If pAnimTim(cyc)=>40 Then pAnim(cyc)=0 : pReady(cyc)=1
	  If wX#(cyc)=>-200 And wX#(cyc)=<200 And pY#(cyc)=>170 And pY#(cyc)=<310 Then pInside(cyc)=1
	  CheckLocation(cyc) 
	 EndIf
	 ;flying SPLASH attack
	 If pAnim(cyc)=354
	  fly=Float(attAgl(cyc))/35
	  pFrame(cyc)=405
	  If pAnimTim(cyc)>10 And pAnimTim(cyc)=<25 
	   pFrame(cyc)=22
	   If pDir(cyc)=0 Then wX#(cyc)=wX#(cyc)+fly Else wX#(cyc)=wX#(cyc)-fly
	   pY#(cyc)=pY#(cyc)-1.0
	  EndIf
	  If pAnimTim(cyc)>25 And pAnimTim(cyc)=<40  
	   pFrame(cyc)=CrushFrameA(pSplashStyle(cyc))
	   If pDir(cyc)=0 Then wX#(cyc)=wX#(cyc)+fly Else wX#(cyc)=wX#(cyc)-fly
	   pY#(cyc)=pY#(cyc)+1.0
	  EndIf
	  If pAnimTim(cyc)>40
	   pFrame(cyc)=CrushFrameA(pSplashStyle(cyc))
	   If pAnimTim(cyc)>40 Then pFrame(cyc)=CrushFrameB(pSplashStyle(cyc))
	   If pDir(cyc)=0 Then wX#(cyc)=wX#(cyc)+fly Else wX#(cyc)=wX#(cyc)-fly
	   pY#(cyc)=pY#(cyc)+2.5
	  EndIf
	  If pAnimTim(cyc)>10 ;airtime
	   If pDir(cyc)=0 And cLeft(cyc)=1 Then wX#(cyc)=wX#(cyc)-(fly/2)
	   If pDir(cyc)=1 And cRight(cyc)=1 Then wX#(cyc)=wX#(cyc)+(fly/2)
	  EndIf
	  ;connected?
	  If pAnimTim(cyc)>40
	   For v=1 To no_plays
	    If wX#(cyc)>wX#(v)-50 And wX#(cyc)<wX#(v)+50 And pY#(cyc)>pY#(v)-20 And pY#(cyc)<pY#(v)+20 And cyc<>v And pHurting(cyc)=0 And pDown(v)=1 And AttackViable(pAnim(v))=2
	     If pCarrying(cyc)>0 Then Drop(cyc)
	     pHurting(cyc)=v : pFoc(v)=cyc : pGround(cyc)=pZ(v)
	     randy=Rnd(2,3) : PlaySound sPain(randy)
	     PlaySound sImpact : pHP(cyc)=pHP(cyc)+Rnd(1,(attAgl(cyc)/20)*2)
	     pAnimTim(v)=0 : pAnim(v)=22 : pReady(v)=0 : pHurtReady(v)=0
		 pHealth(v)=pHealth(v)-10 : Smash(v)
		 pHeat(cyc)=pHeat(cyc)+3 : pHeat(v)=pHeat(v)-1 : pDT(v)=pDT(v)+((200-pHealth(v))*2)
		 Pop(cyc,Rnd(2,7),Rnd(0.1,Float(attPop(cyc))/100)) : pDeadFrame(v)=370 
		 entScore=entScore+25
	    EndIf
	   Next
	   If pHurting(cyc)>0 Then pZ(cyc)=pZ(pHurting(cyc))+2
	  EndIf
	  If pAnimTim(cyc)>10 Then pZ(cyc)=pGround(cyc)
	  If pAnimTim(cyc)>10 And optCage=1 And pZ(cyc)>310 Then pZ(cyc)=310
	  If wX#(cyc)<-200 Or wX#(cyc)>200 Or pY#(cyc)>310 Then pInside(cyc)=0
	  If pY#(cyc)=>pGround(cyc) Then pAnim(cyc)=356 : pAnimTim(cyc)=0 : pReady(cyc)=0 : PlaySound sFall
	 EndIf
	 ;flying WEAPON crush attack
	 If pAnim(cyc)=355
	  fly=Float(attAgl(cyc))/35
	  pFrame(cyc)=weapFrame(weapType(pHolding(cyc)))+7
	  If pAnimTim(cyc)>10 And pAnimTim(cyc)=<25 
	   pFrame(cyc)=weapFrame(weapType(pHolding(cyc)))+2
	   If pDir(cyc)=0 Then wX#(cyc)=wX#(cyc)+fly Else wX#(cyc)=wX#(cyc)-fly
	   pY#(cyc)=pY#(cyc)-1.0
	  EndIf
	  If pAnimTim(cyc)>25 And pAnimTim(cyc)=<40  
	   pFrame(cyc)=weapFrame(weapType(pHolding(cyc)))+4
	   If pDir(cyc)=0 Then wX#(cyc)=wX#(cyc)+fly Else wX#(cyc)=wX#(cyc)-fly
	   pY#(cyc)=pY#(cyc)+1.0
	  EndIf
	  If pAnimTim(cyc)>40
	   pFrame(cyc)=weapFrame(weapType(pHolding(cyc)))+4
	   If pAnimTim(cyc)>40 Then pFrame(cyc)=weapFrame(weapType(pHolding(cyc)))+8
	   If pDir(cyc)=0 Then wX#(cyc)=wX#(cyc)+fly Else wX#(cyc)=wX#(cyc)-fly
	   pY#(cyc)=pY#(cyc)+2.5
	  EndIf
	  If pAnimTim(cyc)>10 ;airtime
	   If pDir(cyc)=0 And cLeft(cyc)=1 Then wX#(cyc)=wX#(cyc)-(fly/2)
	   If pDir(cyc)=1 And cRight(cyc)=1 Then wX#(cyc)=wX#(cyc)+(fly/2)
	  EndIf
	  ;connected?
	  If pAnimTim(cyc)>40
	   For v=1 To no_plays
	    If wX#(cyc)>wX#(v)-50 And wX#(cyc)<wX#(v)+50 And pY#(cyc)>pY#(v)-20 And pY#(cyc)<pY#(v)+20 And cyc<>v And pHurting(cyc)=0 And pDown(v)=1 And AttackViable(pAnim(v))=2
	     If pCarrying(cyc)>0 Then Drop(cyc)
	     pHurting(cyc)=v : pFoc(v)=cyc : pGround(cyc)=pZ(v)
	     PlaySound sPain(3)
	     If weapCrushable(weapType(pHolding(cyc)))=1 Then PlaySound weapSound(weapType(pHolding(cyc))) Else PlaySound sHit(3)
	     pHP(cyc)=pHP(cyc)+Rnd(1,(attAgl(cyc)/20)*2)
	     pAnimTim(v)=0 : pAnim(v)=22 : pReady(v)=0 : pHurtReady(v)=0
		 pHealth(v)=pHealth(v)-(weapDamage(weapType(pHolding(cyc)))*2) : Smash(v) : Injure(v)
		 pHeat(cyc)=pHeat(cyc)+3 : pHeat(v)=pHeat(v)-1 : pDeadFrame(v)=370
		 If pJob(cyc)=0 And pJob(v)=<1 And pMatchState(cyc)=1 And pMatchState(v)=1 Then DQ(cyc,v)
		 Pop(cyc,Rnd(2,7),Rnd(0.1,Float(attPop(cyc))/100)) : pDT(v)=pDT(v)+((200-pHealth(v))*3)
		 entScore=entScore+(weapDamage(weapType(pHolding(cyc)))*8)
		 entHard=entHard+weapDamage(weapType(pHolding(cyc)))
	    EndIf
	   Next
	   If pHurting(cyc)>0 Then pZ(cyc)=pZ(pHurting(cyc))+2
	  EndIf
	  If pAnimTim(cyc)>10 Then pZ(cyc)=pGround(cyc)
	  If pAnimTim(cyc)>10 And optCage=1 And pZ(cyc)>310 Then pZ(cyc)=310
	  If wX#(cyc)<-200 Or wX#(cyc)>200 Or pY#(cyc)>310 Then pInside(cyc)=0
	  If pY#(cyc)=>pGround(cyc)
	   pAnim(cyc)=356 : pAnimTim(cyc)=0 : pReady(cyc)=0 : PlaySound sFall
	   If weapCrushable(weapType(pHolding(cyc)))=1 Then PlaySound weapSound(weapType(pHolding(cyc))) Else PlaySound sImpact
	  EndIf
	 EndIf
	 ;land from flying splash attack
	 If pAnim(cyc)=356
	  pZ(cyc)=pY#(cyc)
	  If pCarrying(cyc)>0 Then Drop(cyc)
	  If pAnimTim(cyc)=1 
	   Smash(cyc) : pHP(cyc)=pHP(cyc)-2 
	   If pHP(cyc)=<0 Then Pop(cyc,Rnd(4,8),Rnd(0.3,1)) : Injure(cyc)
	  EndIf
	  pFrame(cyc)=401
	  If pHolding(cyc)>0 Then pFrame(cyc)=weapFrame(weapType(pHolding(cyc)))+7
	  If pAnimTim(cyc)>30 Then pFrame(cyc)=pStandFrame(cyc)
	  If pAnimTim(cyc)=>40 Then pAnim(cyc)=0 : pReady(cyc)=1
	  If wX#(cyc)=>-200 And wX#(cyc)=<200 And pY#(cyc)=>170 And pY#(cyc)=<310 Then pInside(cyc)=1
	  CheckLocation(cyc) 
	 EndIf 
	 ;TAG TEAMING POSITIONS
	 ;reset team listings
	 If wX#(cyc)>-200 And wX#(cyc)<200 And pY#(cyc)>170 And pY#(cyc)<310
	  If tmPos1(pTeam(cyc))=cyc Then tmPos1(pTeam(cyc))=0
	  If tmPos2(pTeam(cyc))=cyc Then tmPos2(pTeam(cyc))=0
	  If tmPos3(pTeam(cyc))=cyc Then tmPos3(pTeam(cyc))=0
	  If tmPos4(pTeam(cyc))=cyc Then tmPos4(pTeam(cyc))=0
	 EndIf
	 ;tag out
	 If pAnim(cyc)=360
	  If pCarrying(cyc)>0 Or pHolding(cyc)>0 Then Drop(cyc)
	  pFrame(cyc)=201 : pChaosTim(cyc)=300
	  If pAnimTim(cyc)>15 Then pFrame(cyc)=pStandFrame(cyc)
	  If pAnimTim(cyc)=>25 Then pAnim(cyc)=0 : pAnimTim(cyc)=0 : pReady(cyc)=1
	 EndIf
	 ;TEAM 1
	 ;climb over to Team 1 Position 1
	 If pAnim(cyc)=361
	  If pCarrying(cyc)>0 Or pHolding(cyc)>0 Then Drop(cyc)
	  pFrame(cyc)=24 : wX#(cyc)=-200 : pDir(cyc)=1 : pZ(cyc)=299
	  If pAnimTim(cyc)>15 Then pFrame(cyc)=26 : wX#(cyc)=-220 : pY#(cyc)=299
	  If pAnimTim(cyc)>30 Then pFrame(cyc)=24 : wX#(cyc)=-260 : pDir(cyc)=0
	  If pAnimTim(cyc)=>45 Then pAnim(cyc)=362 : pAnimTim(cyc)=0 : pReady(cyc)=0
	 EndIf
	 ;rest at Team 1 Position 1
	 If pAnim(cyc)=362
	  wX#(cyc)=-273 : pDir(cyc)=0 : pY#(cyc)=299 : pZ(cyc)=299
	  tmPos1(pTeam(cyc))=cyc
	  pLoopTim(cyc)=pLoopTim(cyc)+1
	  pFrame(cyc)=pStandFrame(cyc)
	  If pLoopTim(cyc)>pBreathe(cyc) Then pLoopTim(cyc)=0
	  If pLoopTim(cyc)>pBreathe(cyc)/2 Then pFrame(cyc)=pStandFrame(cyc)+3
	  If cTaunt(cyc)=1 Then pFrame(cyc)=496 : pWalkAtt(tmLegal(pTeam(cyc)))=10
	  randy=Rnd(0,100)
	  If pControl(cyc)>0 Then randy=0
	  If randy=0 And cRight(cyc)=1 And pChaosTim(cyc)>0 And pWatched(cyc)=0 Then pAnim(cyc)=364 : pAnimTim(cyc)=0 : pReady(cyc)=0
	  If tmLegal(pTeam(cyc))=cyc Or pMatchState(cyc)=2 Then pAnim(cyc)=364 : pAnimTim(cyc)=0 : pReady(cyc)=0
	 EndIf
	 ;tag in from Team 1 Position 1
	 If pAnim(cyc)=363
	  pFrame(cyc)=201 : pChaosTim(cyc)=500
	  If pAnimTim(cyc)>15 Then pFrame(cyc)=pStandFrame(cyc)
	  If pAnimTim(cyc)=>25 Then pAnim(cyc)=364 : pAnimTim(cyc)=0 : pReady(cyc)=0
	 EndIf
	 ;climb in from Team 1 Position 1
	 If pAnim(cyc)=364
	  tmPos1(pTeam(cyc))=0
	  pFrame(cyc)=24 : wX#(cyc)=-273 : pDir(cyc)=0 : pY#(cyc)=299 : pZ(cyc)=299
	  If pAnimTim(cyc)>15 Then pFrame(cyc)=26 : wX#(cyc)=-260
	  If pAnimTim(cyc)>30 Then pFrame(cyc)=24 : wX#(cyc)=-220 : pDir(cyc)=1
	  If pAnimTim(cyc)>45 Then pFrame(cyc)=pStandFrame(cyc) : pDir(cyc)=0 : wX#(cyc)=-200
	  If pAnimTim(cyc)=>55 Then pAnim(cyc)=0 : pReady(cyc)=1 : pWalkAtt(cyc)=5
	 EndIf
	 ;climb over to Team 1 Position 2
	 If pAnim(cyc)=365
	  If pCarrying(cyc)>0 Or pHolding(cyc)>0 Then Drop(cyc)
	  pFrame(cyc)=24 : pY#(cyc)=310 : pZ(cyc)=310
	  If pAnimTim(cyc)>15 Then pFrame(cyc)=26 : wX#(cyc)=-210 : pY#(cyc)=315
	  If pAnimTim(cyc)>30 Then pFrame(cyc)=24 : wX#(cyc)=-220 : pY#(cyc)=320 : pDir(cyc)=0 : pZ(cyc)=403
	  If pAnimTim(cyc)=>45 Then pAnim(cyc)=366 : pAnimTim(cyc)=0 : pReady(cyc)=0
	 EndIf
	 ;rest at Team 1 Position 2
	 If pAnim(cyc)=366
	  wX#(cyc)=-235 : pDir(cyc)=0 : pY#(cyc)=324 : pZ(cyc)=403
	  tmPos2(pTeam(cyc))=cyc
	  pLoopTim(cyc)=pLoopTim(cyc)+1
	  pFrame(cyc)=pStandFrame(cyc)
	  If pLoopTim(cyc)>pBreathe(cyc) Then pLoopTim(cyc)=0
	  If pLoopTim(cyc)>pBreathe(cyc)/2 Then pFrame(cyc)=pStandFrame(cyc)+3
	  If cTaunt(cyc)=1 Then pFrame(cyc)=496 : pWalkAtt(tmLegal(pTeam(cyc)))=11
	  randy=Rnd(0,100)
	  If pControl(cyc)>0 Then randy=0
	  If randy=0 And cUp(cyc)=1 And pChaosTim(cyc)>0 And pWatched(cyc)=0 Then pAnim(cyc)=368 : pAnimTim(cyc)=0 : pReady(cyc)=0
	  If tmLegal(pTeam(cyc))=cyc Or pMatchState(cyc)=2 Then pAnim(cyc)=368 : pAnimTim(cyc)=0 : pReady(cyc)=0
	 EndIf
	 ;tag in from Team 1 Position 2
	 If pAnim(cyc)=367
	  pFrame(cyc)=201 : pChaosTim(cyc)=500
	  If pAnimTim(cyc)>15 Then pFrame(cyc)=pStandFrame(cyc)
	  If pAnimTim(cyc)=>25 Then pAnim(cyc)=368 : pAnimTim(cyc)=0 : pReady(cyc)=0
	 EndIf
	 ;climb in from Team 1 Position 2
	 If pAnim(cyc)=368
	  tmPos2(pTeam(cyc))=0
	  pFrame(cyc)=24 : wX#(cyc)=-235 : pDir(cyc)=0 : pY#(cyc)=324 : pZ(cyc)=403
	  If pAnimTim(cyc)>15 Then pFrame(cyc)=26 : wX#(cyc)=-220 : pY#(cyc)=315 : pZ(cyc)=310
	  If pAnimTim(cyc)>30 Then pFrame(cyc)=24 : wX#(cyc)=-210 : pY#(cyc)=310
	  If pAnimTim(cyc)>45 Then pFrame(cyc)=pStandFrame(cyc) : wX#(cyc)=-200
	  If pAnimTim(cyc)=>55 Then pAnim(cyc)=0 : pReady(cyc)=1 : pWalkAtt(cyc)=5
	 EndIf
	 ;climb over to Team 1 Position 3
	 If pAnim(cyc)=369
	  If pCarrying(cyc)>0 Or pHolding(cyc)>0 Then Drop(cyc)
	  pFrame(cyc)=24 : pY#(cyc)=310 : pZ(cyc)=310 : wX#(cyc)=-196
	  If pAnimTim(cyc)>15 Then pFrame(cyc)=26 : pY#(cyc)=315
	  If pAnimTim(cyc)>30 Then pFrame(cyc)=24 : pY#(cyc)=320 : pDir(cyc)=0 : pZ(cyc)=403
	  If pAnimTim(cyc)=>45 Then pAnim(cyc)=370 : pAnimTim(cyc)=0 : pReady(cyc)=0
	 EndIf
	 ;rest at Team 1 Position 3
	 If pAnim(cyc)=370
	  wX#(cyc)=-196 : pDir(cyc)=0 : pY#(cyc)=324 : pZ(cyc)=403
	  tmPos3(pTeam(cyc))=cyc
	  pLoopTim(cyc)=pLoopTim(cyc)+1
	  pFrame(cyc)=pStandFrame(cyc)
	  If pLoopTim(cyc)>pBreathe(cyc) Then pLoopTim(cyc)=0
	  If pLoopTim(cyc)>pBreathe(cyc)/2 Then pFrame(cyc)=pStandFrame(cyc)+3
	  If cTaunt(cyc)=1 Then pFrame(cyc)=496 : pWalkAtt(tmLegal(pTeam(cyc)))=12
	  randy=Rnd(0,100)
	  If pControl(cyc)>0 Then randy=0
	  If randy=0 And cUp(cyc)=1 And pChaosTim(cyc)>0 And pWatched(cyc)=0 Then pAnim(cyc)=372 : pAnimTim(cyc)=0 : pReady(cyc)=0
	  If tmLegal(pTeam(cyc))=cyc Or pMatchState(cyc)=2 Then pAnim(cyc)=372 : pAnimTim(cyc)=0 : pReady(cyc)=0
	 EndIf
	 ;tag in from Team 1 Position 3
	 If pAnim(cyc)=371
	  pFrame(cyc)=201 : pChaosTim(cyc)=500
	  If pAnimTim(cyc)>15 Then pFrame(cyc)=pStandFrame(cyc)
	  If pAnimTim(cyc)=>25 Then pAnim(cyc)=372 : pAnimTim(cyc)=0 : pReady(cyc)=0
	 EndIf
	 ;climb in from Team 1 Position 3
	 If pAnim(cyc)=372
	  tmPos3(pTeam(cyc))=0
	  pFrame(cyc)=24 : wX#(cyc)=-196 : pDir(cyc)=0 : pY#(cyc)=324 : pZ(cyc)=403
	  If pAnimTim(cyc)>15 Then pFrame(cyc)=26 : pY#(cyc)=315 : pZ(cyc)=310
	  If pAnimTim(cyc)>30 Then pFrame(cyc)=24 : pY#(cyc)=310
	  If pAnimTim(cyc)>45 Then pFrame(cyc)=pStandFrame(cyc)
	  If pAnimTim(cyc)=>55 Then pAnim(cyc)=0 : pReady(cyc)=1 : pWalkAtt(cyc)=5
	 EndIf
	 ;climb over to Team 1 Position 4
	 If pAnim(cyc)=373
	  If pCarrying(cyc)>0 Or pHolding(cyc)>0 Then Drop(cyc)
	  pFrame(cyc)=24 : wX#(cyc)=-200 : pDir(cyc)=1
	  If pAnimTim(cyc)>15 Then pFrame(cyc)=26 : wX#(cyc)=-220 : pZ(cyc)=264 : pY#(cyc)=264
	  If pAnimTim(cyc)>30 Then pFrame(cyc)=24 : wX#(cyc)=-255 : pDir(cyc)=0
	  If pAnimTim(cyc)=>45 Then pAnim(cyc)=374 : pAnimTim(cyc)=0 : pReady(cyc)=0
	 EndIf
	 ;rest at Team 1 Position 4
	 If pAnim(cyc)=374
	  wX#(cyc)=-268 : pDir(cyc)=0 : pY#(cyc)=264 : pZ(cyc)=264
	  tmPos4(pTeam(cyc))=cyc
	  pLoopTim(cyc)=pLoopTim(cyc)+1
	  pFrame(cyc)=pStandFrame(cyc)+1
	  If pLoopTim(cyc)>pBreathe(cyc) Then pLoopTim(cyc)=0
	  If pLoopTim(cyc)>pBreathe(cyc)/2 Then pFrame(cyc)=pStandFrame(cyc)+1
	  If cTaunt(cyc)=1 Then pFrame(cyc)=420 : pWalkAtt(tmLegal(pTeam(cyc)))=13
	  randy=Rnd(0,100)
	  If pControl(cyc)>0 Then randy=0
	  If randy=0 And cRight(cyc)=1 And pChaosTim(cyc)>0 And pWatched(cyc)=0 Then pAnim(cyc)=376 : pAnimTim(cyc)=0 : pReady(cyc)=0
	  If tmLegal(pTeam(cyc))=cyc Or pMatchState(cyc)=2 Then pAnim(cyc)=376 : pAnimTim(cyc)=0 : pReady(cyc)=0
	 EndIf
	 ;tag in from Team 1 Position 4
	 If pAnim(cyc)=375
	  pFrame(cyc)=201 : pChaosTim(cyc)=500
	  If pAnimTim(cyc)>15 Then pFrame(cyc)=pStandFrame(cyc)
	  If pAnimTim(cyc)=>25 Then pAnim(cyc)=376 : pAnimTim(cyc)=0 : pReady(cyc)=0
	 EndIf
	 ;climb in from Team 1 Position 4
	 If pAnim(cyc)=376
	  tmPos4(pTeam(cyc))=0
	  pFrame(cyc)=24 : wX#(cyc)=-268 : pDir(cyc)=0 : pY#(cyc)=264 : pZ(cyc)=264
	  If pAnimTim(cyc)>15 Then pFrame(cyc)=26 : wX#(cyc)=-255
	  If pAnimTim(cyc)>30 Then pFrame(cyc)=24 : wX#(cyc)=-220 : pDir(cyc)=1
	  If pAnimTim(cyc)>45 Then pFrame(cyc)=pStandFrame(cyc) : pDir(cyc)=0 : wX#(cyc)=-200
	  If pAnimTim(cyc)=>55 Then pAnim(cyc)=0 : pReady(cyc)=1 : pWalkAtt(cyc)=5
	 EndIf
	 ;TEAM 2
	 ;climb over to Team 2 Position 1
	 If pAnim(cyc)=381
	  If pCarrying(cyc)>0 Or pHolding(cyc)>0 Then Drop(cyc)
	  pFrame(cyc)=24 : wX#(cyc)=200 : pDir(cyc)=0 : pZ(cyc)=170
	  If pAnimTim(cyc)>15 Then pFrame(cyc)=26 : wX#(cyc)=215 : pY#(cyc)=168
	  If pAnimTim(cyc)>30 Then pFrame(cyc)=24 : wX#(cyc)=230 : pDir(cyc)=1 : pZ(cyc)=212
	  If pAnimTim(cyc)=>45 Then pAnim(cyc)=382 : pAnimTim(cyc)=0 : pReady(cyc)=0
	 EndIf
	 ;rest at Team 2 Position 1
	 If pAnim(cyc)=382
	  wX#(cyc)=241 : pDir(cyc)=1 : pY#(cyc)=168 : pZ(cyc)=212
	  tmPos1(pTeam(cyc))=cyc
	  pLoopTim(cyc)=pLoopTim(cyc)+1
	  pFrame(cyc)=pStandFrame(cyc)+1
	  If pLoopTim(cyc)>pBreathe(cyc) Then pLoopTim(cyc)=0
	  If pLoopTim(cyc)>pBreathe(cyc)/2 Then pFrame(cyc)=pStandFrame(cyc)+1
	  If cTaunt(cyc)=1 Then pFrame(cyc)=420 : pWalkAtt(tmLegal(pTeam(cyc)))=10
	  randy=Rnd(0,100)
	  If pControl(cyc)>0 Then randy=0
	  If randy=0 And cLeft(cyc)=1 And pChaosTim(cyc)>0 And pWatched(cyc)=0 Then pAnim(cyc)=384 : pAnimTim(cyc)=0 : pReady(cyc)=0
	  If tmLegal(pTeam(cyc))=cyc Or pMatchState(cyc)=2 Then pAnim(cyc)=384 : pAnimTim(cyc)=0 : pReady(cyc)=0
	 EndIf
	 ;tag in from Team 2 Position 1
	 If pAnim(cyc)=383
	  pFrame(cyc)=201 : pChaosTim(cyc)=500
	  If pAnimTim(cyc)>15 Then pFrame(cyc)=pStandFrame(cyc)
	  If pAnimTim(cyc)=>25 Then pAnim(cyc)=384 : pAnimTim(cyc)=0 : pReady(cyc)=0
	 EndIf
	 ;climb in from Team 2 Position 1
	 If pAnim(cyc)=384
	  tmPos1(pTeam(cyc))=0
	  pFrame(cyc)=24 : wX#(cyc)=241 : pDir(cyc)=1 : pY#(cyc)=168 : pZ(cyc)=212
	  If pAnimTim(cyc)>15 Then pFrame(cyc)=26 : wX#(cyc)=230
	  If pAnimTim(cyc)>30 Then pFrame(cyc)=24 : wX#(cyc)=215 : pDir(cyc)=0 : pZ(cyc)=170
	  If pAnimTim(cyc)>45 Then pFrame(cyc)=pStandFrame(cyc) : pDir(cyc)=1 : wX#(cyc)=200
	  If pAnimTim(cyc)=>55 Then pAnim(cyc)=0 : pReady(cyc)=1 : pWalkAtt(cyc)=5
	 EndIf
	 ;climb over to Team 2 Position 2
	 If pAnim(cyc)=385
	  If pCarrying(cyc)>0 Or pHolding(cyc)>0 Then Drop(cyc)
	  pFrame(cyc)=24 : pY#(cyc)=170 : pZ(cyc)=170
	  If pAnimTim(cyc)>15 Then pFrame(cyc)=26 : pY#(cyc)=160 : pZ(cyc)=166 : wX#(cyc)=191
	  If pAnimTim(cyc)>30 Then pFrame(cyc)=24 : pY#(cyc)=155 : pDir(cyc)=1
	  If pAnimTim(cyc)=>45 Then pAnim(cyc)=386 : pAnimTim(cyc)=0 : pReady(cyc)=0
	 EndIf
	 ;rest at Team 2 Position 2
	 If pAnim(cyc)=386
	  wX#(cyc)=191 : pDir(cyc)=1 : pY#(cyc)=155 : pZ(cyc)=166
	  tmPos2(pTeam(cyc))=cyc
	  pLoopTim(cyc)=pLoopTim(cyc)+1
	  pFrame(cyc)=pStandFrame(cyc)
	  If pLoopTim(cyc)>pBreathe(cyc) Then pLoopTim(cyc)=0
	  If pLoopTim(cyc)>pBreathe(cyc)/2 Then pFrame(cyc)=pStandFrame(cyc)+3
	  If cTaunt(cyc)=1 Then pFrame(cyc)=496 : pWalkAtt(tmLegal(pTeam(cyc)))=11
	  randy=Rnd(0,100)
	  If pControl(cyc)>0 Then randy=0
	  If randy=0 And cDown(cyc)=1 And pChaosTim(cyc)>0 And pWatched(cyc)=0 Then pAnim(cyc)=388 : pAnimTim(cyc)=0 : pReady(cyc)=0
	  If tmLegal(pTeam(cyc))=cyc Or pMatchState(cyc)=2 Then pAnim(cyc)=388 : pAnimTim(cyc)=0 : pReady(cyc)=0
	 EndIf
	 ;tag in from Team 2 Position 2
	 If pAnim(cyc)=387
	  pFrame(cyc)=201 : pChaosTim(cyc)=500
	  If pAnimTim(cyc)>15 Then pFrame(cyc)=pStandFrame(cyc)
	  If pAnimTim(cyc)=>25 Then pAnim(cyc)=388 : pAnimTim(cyc)=0 : pReady(cyc)=0
	 EndIf
	 ;climb in from Team 2 Position 2
	 If pAnim(cyc)=388
	  tmPos2(pTeam(cyc))=0
	  pFrame(cyc)=24 : wX#(cyc)=191 : pY#(cyc)=155 : pZ(cyc)=166
	  If pAnimTim(cyc)>15 Then pFrame(cyc)=26 : pY#(cyc)=160
	  If pAnimTim(cyc)>30 Then pFrame(cyc)=24 : pY#(cyc)=170 : pZ(cyc)=170
	  If pAnimTim(cyc)>45 Then pFrame(cyc)=pStandFrame(cyc) : pDir(cyc)=1
	  If pAnimTim(cyc)=>55 Then pAnim(cyc)=0 : pReady(cyc)=1 : pWalkAtt(cyc)=5
	 EndIf
	 ;climb over to Team 2 Position 3
	 If pAnim(cyc)=389
	  If pCarrying(cyc)>0 Or pHolding(cyc)>0 Then Drop(cyc)
	  pFrame(cyc)=24 : wX#(cyc)=200 : pDir(cyc)=0 : pZ(cyc)=190
	  If pAnimTim(cyc)>15 Then pFrame(cyc)=26 : wX#(cyc)=220 : pY#(cyc)=190
	  If pAnimTim(cyc)>30 Then pFrame(cyc)=24 : wX#(cyc)=240 : pDir(cyc)=1 : pZ(cyc)=215
	  If pAnimTim(cyc)=>45 Then pAnim(cyc)=390 : pAnimTim(cyc)=0 : pReady(cyc)=0
	 EndIf
	 ;rest at Team 2 Position 3
	 If pAnim(cyc)=390
	  wX#(cyc)=248 : pDir(cyc)=1 : pY#(cyc)=191 : pZ(cyc)=215
	  tmPos3(pTeam(cyc))=cyc
	  pLoopTim(cyc)=pLoopTim(cyc)+1
	  pFrame(cyc)=pStandFrame(cyc)+1
	  If pLoopTim(cyc)>pBreathe(cyc) Then pLoopTim(cyc)=0
	  If pLoopTim(cyc)>pBreathe(cyc)/2 Then pFrame(cyc)=pStandFrame(cyc)+1
	  If cTaunt(cyc)=1 Then pFrame(cyc)=420 : pWalkAtt(tmLegal(pTeam(cyc)))=12
	  randy=Rnd(0,100)
	  If pControl(cyc)>0 Then randy=0
	  If randy=0 And cLeft(cyc)=1 And pChaosTim(cyc)>0 And pWatched(cyc)=0 Then pAnim(cyc)=392 : pAnimTim(cyc)=0 : pReady(cyc)=0
	  If tmLegal(pTeam(cyc))=cyc Or pMatchState(cyc)=2 Then pAnim(cyc)=392 : pAnimTim(cyc)=0 : pReady(cyc)=0
	 EndIf
	 ;tag in from Team 2 Position 3
	 If pAnim(cyc)=391
	  pFrame(cyc)=201 : pChaosTim(cyc)=500
	  If pAnimTim(cyc)>15 Then pFrame(cyc)=pStandFrame(cyc)
	  If pAnimTim(cyc)=>25 Then pAnim(cyc)=392 : pAnimTim(cyc)=0 : pReady(cyc)=0
	 EndIf
	 ;climb in from Team 2 Position 3
	 If pAnim(cyc)=392
	  tmPos3(pTeam(cyc))=0
	  pFrame(cyc)=24 : wX#(cyc)=248 : pDir(cyc)=1 : pY#(cyc)=191 : pZ(cyc)=215
	  If pAnimTim(cyc)>15 Then pFrame(cyc)=26 : wX#(cyc)=235
	  If pAnimTim(cyc)>30 Then pFrame(cyc)=24 : wX#(cyc)=215 : pDir(cyc)=0 : pZ(cyc)=191
	  If pAnimTim(cyc)>45 Then pFrame(cyc)=pStandFrame(cyc) : pDir(cyc)=1 : wX#(cyc)=200
	  If pAnimTim(cyc)=>55 Then pAnim(cyc)=0 : pReady(cyc)=1 : pWalkAtt(cyc)=5
	 EndIf
	 ;climb over to Team 2 Position 4
	 If pAnim(cyc)=393
	  If pCarrying(cyc)>0 Or pHolding(cyc)>0 Then Drop(cyc)
	  pFrame(cyc)=24 : pY#(cyc)=170 : pZ(cyc)=170
	  If pAnimTim(cyc)>15 Then pFrame(cyc)=26 : pY#(cyc)=160 : pZ(cyc)=166 : wX#(cyc)=146
	  If pAnimTim(cyc)>30 Then pFrame(cyc)=24 : pY#(cyc)=155 : pDir(cyc)=1
	  If pAnimTim(cyc)=>45 Then pAnim(cyc)=394 : pAnimTim(cyc)=0 : pReady(cyc)=0
	 EndIf
	 ;rest at Team 2 Position 4
	 If pAnim(cyc)=394
	  wX#(cyc)=146 : pDir(cyc)=1 : pY#(cyc)=155 : pZ(cyc)=166
	  tmPos4(pTeam(cyc))=cyc
	  pLoopTim(cyc)=pLoopTim(cyc)+1
	  pFrame(cyc)=pStandFrame(cyc)
	  If pLoopTim(cyc)>pBreathe(cyc) Then pLoopTim(cyc)=0
	  If pLoopTim(cyc)>pBreathe(cyc)/2 Then pFrame(cyc)=pStandFrame(cyc)+3
	  If cTaunt(cyc)=1 Then pFrame(cyc)=496 : pWalkAtt(tmLegal(pTeam(cyc)))=13
	  randy=Rnd(0,100)
	  If pControl(cyc)>0 Then randy=0
	  If randy=0 And cDown(cyc)=1 And pChaosTim(cyc)>0 And pWatched(cyc)=0 Then pAnim(cyc)=396 : pAnimTim(cyc)=0 : pReady(cyc)=0
	  If tmLegal(pTeam(cyc))=cyc Or pMatchState(cyc)=2 Then pAnim(cyc)=396 : pAnimTim(cyc)=0 : pReady(cyc)=0
	 EndIf
	 ;tag in from Team 2 Position 4
	 If pAnim(cyc)=395
	  pFrame(cyc)=201 : pChaosTim(cyc)=500
	  If pAnimTim(cyc)>15 Then pFrame(cyc)=pStandFrame(cyc)
	  If pAnimTim(cyc)=>25 Then pAnim(cyc)=396 : pAnimTim(cyc)=0 : pReady(cyc)=0
	 EndIf
	 ;climb in from Team 2 Position 4
	 If pAnim(cyc)=396
	  tmPos4(pTeam(cyc))=0
	  pFrame(cyc)=24 : wX#(cyc)=146 : pY#(cyc)=155 : pZ(cyc)=166
	  If pAnimTim(cyc)>15 Then pFrame(cyc)=26 : pY#(cyc)=160
	  If pAnimTim(cyc)>30 Then pFrame(cyc)=24 : pY#(cyc)=170 : pZ(cyc)=170
	  If pAnimTim(cyc)>45 Then pFrame(cyc)=pStandFrame(cyc) : pDir(cyc)=1
	  If pAnimTim(cyc)=>55 Then pAnim(cyc)=0 : pReady(cyc)=1 : pWalkAtt(cyc)=5
	 EndIf
	
	 ;Goto move animations
	 Moves(cyc)
	 MovesSpec(cyc)
	 ;Goto ground move animations
	 Moves_Ground(cyc)

End Function