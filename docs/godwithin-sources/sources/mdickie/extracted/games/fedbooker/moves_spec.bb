Function MovesSpec(cyc)
     ;!!!! Anims 250-300 are reserved for suggested finishers
	 ;------------ STUNNER! ---------------------------
	 If pAnim(cyc)=250
	  v=pGrappling(cyc) : pReady(cyc)=0 : pZ(cyc)=pInitZ(cyc)
	  pFrame(cyc)=700 : wX#(cyc)=pInitX#(cyc) : pY#(cyc)=pInitY#(cyc) : pDir(cyc)=pInitDir(cyc)
	  pFrame(v)=710 : wX#(v)=pInitX#(v) : pY#(v)=pInitY#(v) : pDir(v)=pInitDir(v)
	  If pAnimTim(cyc)>10 ;frame 1 (kick in)
	   pFrame(cyc)=231 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=300 : pZ(v)=pInitZ(cyc)-2
	   If pAnimTim(cyc)=11 And pGrappling(cyc)>0 Then PlaySound sHit(3) : PlaySound sPain(2)
	  EndIf
	  If pAnimTim(cyc)>25 ;frame 2
	   pFrame(cyc)=702 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=10 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+7 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+35 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-7 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-35 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>35 ;frame 3
	   pFrame(cyc)=747 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=11 : pY#(v)=pInitY#(cyc)-2 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+1 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+25 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-1 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-25 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>50 ;frame 4
	   pFrame(cyc)=816 : pY#(cyc)=pInitY#(cyc)+3 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=778 : pY#(v)=pInitY#(cyc)-15 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-7 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+29 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+7 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-29 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=60 And pGrappling(cyc)>0 ;impact
	   PlaySound sHit(1) : PlaySound sFall : PlaySound sPain(2) : Pop(cyc,2,Float(attPop(cyc))/100)
	   pHP(v)=0 : pHealth(v)=pHealth(v)-15 : pDown(v)=1 : pDT(v)=(220-pHealth(v))*4
	   MoveSmash(cyc,pInitY#(cyc)) : MoveSmash(v,pInitY#(cyc)) : pHeat(v)=pHeat(v)-10
	   Blade(v,5) : pDeadFrame(v)=375 : pSpecialTim(cyc)=pSpecialTim(cyc)-Rnd(200,600) : entScore=entScore+30
	  EndIf
	  If pAnimTim(cyc)>60 ;frame 5
	   pFrame(cyc)=816 : pY#(cyc)=pInitY#(cyc)+49 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=778 : pY#(v)=pInitY#(cyc)+20 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-12 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+28 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+12 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-28 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>75 ;frame 6
	   pFrame(cyc)=813 : pY#(cyc)=pInitY#(cyc)+50 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=876 : pY#(v)=pInitY#(cyc)+1 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-13 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+26 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+13 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-26 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>90 ;leave 
	   pFrame(cyc)=402 : pAnim(cyc)=27 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=370 : pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   If pInitDir(cyc)=0 Then pDir(v)=0 Else pDir(v)=1
	   pGrappler(v)=0 : pGrappling(cyc)=0
	  EndIf
	 EndIf
	 ;------------ SUPLEX TO X-FACTOR ---------------------------
	 If pAnim(cyc)=251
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
	  If pAnimTim(cyc)=>35 And pAnimTim(cyc)<50 ;change dir
	   If cLeft(cyc)=1 Then pInitDir(cyc)=1
	   If cRight(cyc)=1 Then pInitDir(cyc)=0
	  EndIf
	  If pAnimTim(cyc)>70 ;frame 5
	   pFrame(cyc)=737 : pY#(cyc)=pInitY#(cyc)+2 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=883 : pY#(v)=pInitY#(cyc)-90 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-6 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+9 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+6 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-9 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>85 ;frame 6
	   pFrame(cyc)=758 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=882 : pY#(v)=pInitY#(cyc)-30 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-4 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+57 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+4 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-57 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=95 And pGrappling(cyc)>0 ;impact
	   PlaySound sFall : PlaySound sPain(3) : PlaySound sHit(1) : pSpecialTim(cyc)=pSpecialTim(cyc)-Rnd(200,600)
	   pHP(v)=0 : pHealth(v)=pHealth(v)-12 : pDown(v)=1 : pDT(v)=(220-pHealth(v))*4 : MoveSmash(v,pInitY#(cyc))
	   pHeat(v)=pHeat(v)-5 : Pop(cyc,2,Float(attPop(cyc))/100) : Blade(v,20) : pDeadFrame(v)=375
	   entScore=entScore+20
	  EndIf
	  If pAnimTim(cyc)>95 ;frame 7
	   pFrame(cyc)=810 : pY#(cyc)=pInitY#(cyc)+49 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=862 : pY#(v)=pInitY#(cyc)+18 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+1 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+62 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-1 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-62 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>115 ;leave 
	   pFrame(cyc)=402 : pAnim(cyc)=27 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=372 : pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   If pInitDir(cyc)=0 Then pDir(v)=0 Else pDir(v)=1
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0
	  EndIf
	 EndIf
	 ;------------ BELLY TO BELLY BRAINBUSTER ---------------------------
	 If pAnim(cyc)=252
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
	  If pAnimTim(cyc)>30 ;frame 2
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
	  If pAnimTim(cyc)>50 ;frame 3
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
	  randy=Rnd(0,attSkl(cyc)/10) ;fuck up
	  If pAnimTim(cyc)=60 And randy=0 
	   pHP(cyc)=0 : pHP(v)=0 : pY#(cyc)=Rnd(pInitY#(cyc),pInitY#(cyc)+5) : pY#(v)=Rnd(pInitY#(cyc)-10,pInitY#(cyc))
	   pDir(cyc)=Rnd(0,1) : pDir(v)=Rnd(0,1) : Pop(v,Rnd(2,7),Rnd(0.1,Float(attPop(v))/100)) : pAnimTim(cyc)=0 
	  EndIf
	  If pAnimTim(cyc)>60 ;frame 4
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
	  If pAnimTim(cyc)>70 ;frame 5
	   pFrame(cyc)=841 : pY#(cyc)=pInitY#(cyc)-22 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=900 : pY#(v)=pInitY#(cyc)-46 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-33 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-59 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+33 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+59 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=80 And pGrappling(cyc)>0 ;impact
	   PlaySound sFall : PlaySound sPain(3) : PlaySound sHit(1) : MoveSmash(v,pInitY#(cyc))
	   pHP(v)=0 : pHealth(v)=pHealth(v)-9 : pDown(v)=1 : pDT(v)=(200-pHealth(v))*3
	   pHeat(cyc)=pHeat(cyc)+8 : pHeat(v)=pHeat(v)-5 : Pop(cyc,2,Rnd(0.4,Float(attPop(cyc))/100))
	   Blade(v,20) : pDeadFrame(v)=375 : entScore=entScore+20
	   If pSpecLaunch(cyc)=1 Then pHealth(v)=pHealth(v)-5 : pDT(v)=pDT(v)+(200-pHealth(v)) : pSpecialTim(cyc)=pSpecialTim(cyc)-Rnd(200,600)
	  EndIf
	  If pAnimTim(cyc)>80 ;frame 6
	   pFrame(cyc)=833 : pY#(cyc)=pInitY#(cyc)+8 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=904 : pY#(v)=pInitY#(cyc)+2 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-44 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-92 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+44 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+92 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>100 ;leave 
	   pFrame(cyc)=370 : pAnim(cyc)=26 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=372 : pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0
	  EndIf
	 EndIf
	 ;------------ PULL DRIVER ---------------------------
	 If pAnim(cyc)=253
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
	   pFrame(cyc)=732 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=908 : pY#(v)=pInitY#(cyc)+2 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+42 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-42 : pDir(v)=0
	   EndIf
	  EndIf
	  randy=Rnd(0,attSkl(cyc)/10) ;fuck up
	  If pAnimTim(cyc)=70 And randy=0 
	   pHP(cyc)=0 : pHP(v)=0 : pY#(cyc)=Rnd(pInitY#(cyc),pInitY#(cyc)+5) : pY#(v)=Rnd(pInitY#(cyc)-10,pInitY#(cyc))
	   pDir(cyc)=Rnd(0,1) : pDir(v)=Rnd(0,1) : Pop(v,Rnd(2,7),Rnd(0.1,Float(attPop(v))/100)) : pAnimTim(cyc)=0 
	  EndIf
	  If pAnimTim(cyc)>70 ;frame 4
	   pFrame(cyc)=735 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=908 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+42 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-42 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>90 ;frame 5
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
	  If pAnimTim(cyc)>115 ;frame 7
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
	  If pAnimTim(cyc)=115 And pGrappling(cyc)>0 ;impact
	   PlaySound sFall : PlaySound sPain(3) : PlaySound sImpact
	   pHP(v)=0 : pHealth(v)=pHealth(v)-8 : pDown(v)=1 : pDT(v)=(220-pHealth(v))*3 : MoveSmash(v,pInitY#(cyc))
	   pHeat(cyc)=pHeat(cyc)+7 : pHeat(v)=pHeat(v)-5 : Pop(cyc,2,Rnd(0.4,Float(attPop(cyc))/100)) : Blade(v,10) : pDeadFrame(v)=375
	   If pSpecLaunch(cyc)=1 Then pHealth(v)=pHealth(v)-5 : pDT(v)=pDT(v)+(200-pHealth(v)) : pSpecialTim(cyc)=pSpecialTim(cyc)-Rnd(200,600)
	   entScore=entScore+20
	  EndIf
	  If pAnimTim(cyc)>135 ;frame 8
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
	  If pAnimTim(cyc)>155 ;leave 
	   pFrame(cyc)=402 : pAnim(cyc)=27 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=372 : pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   If pInitDir(cyc)=0 Then pDir(v)=0 Else pDir(v)=1
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf
	 ;------------ PEDIGREE ---------------------------
	 If pAnim(cyc)=254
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
	   pFrame(cyc)=732 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=908 : pY#(v)=pInitY#(cyc)+2 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+42 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-42 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>70 ;frame 4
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
	  If pAnimTim(cyc)>85 ;frame 5
	   pFrame(cyc)=777 : pY#(cyc)=pInitY#(cyc)-16 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=873 : pY#(v)=pInitY#(cyc)-28 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-24 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+5 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+24 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-5 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>100 ;frame 6
	   pFrame(cyc)=778 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=882 : pY#(v)=pInitY#(cyc)-10 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-42 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-13 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+42 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+13 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=110 And pGrappling(cyc)>0 ;impact
	   PlaySound sFall : PlaySound sPain(3) : PlaySound sImpact
	   pHP(v)=0 : pHealth(v)=pHealth(v)-15 : pDown(v)=1 : pDT(v)=(220-pHealth(v))*4 : MoveSmash(v,pInitY#(cyc))
	   pHeat(cyc)=pHeat(cyc)+7 : pHeat(v)=pHeat(v)-5 : Pop(cyc,2,Float(attPop(cyc))/100) : Blade(v,5) : pDeadFrame(v)=375
	   pSpecialTim(cyc)=pSpecialTim(cyc)-Rnd(200,600) : entScore=entScore+25
	  EndIf
	  If pAnimTim(cyc)>110 ;frame 7
	   pFrame(cyc)=778 : pY#(cyc)=pInitY#(cyc)+20 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=862 : pY#(v)=pInitY#(cyc)+13 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-61 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-27 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+61 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+27 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>135 ;leave 
	   pFrame(cyc)=402 : pAnim(cyc)=27 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=372 : pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   If pInitDir(cyc)=0 Then pDir(v)=0 Else pDir(v)=1
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf
	 ;------------ MDKO ---------------------------
	 If pAnim(cyc)=255
	  v=pGrappling(cyc) : pReady(cyc)=0 : pZ(cyc)=pInitZ(cyc)
	  pFrame(cyc)=700 : wX#(cyc)=pInitX#(cyc) : pY#(cyc)=pInitY#(cyc) : pDir(cyc)=pInitDir(cyc)
	  pFrame(v)=710 : wX#(v)=pInitX#(v) : pY#(v)=pInitY#(v) : pDir(v)=pInitDir(v)
	  If pAnimTim(cyc)>10 ;frame 1
	   pFrame(cyc)=720 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=732 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+6 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+24 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-6 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-24 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>40 ;frame 2
	   pFrame(cyc)=728 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=725 : pY#(v)=pInitY#(cyc)-9 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+6 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+29 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-6 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-29 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>50 ;frame 3
	   pFrame(cyc)=730 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=724 : pY#(v)=pInitY#(cyc)-20 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+6 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+19 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-6 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-19 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>60 ;frame 4
	   pFrame(cyc)=747 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=873 : pY#(v)=pInitY#(cyc)-64 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-3 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+8 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+3 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-8 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>75 ;frame 5
	   pFrame(cyc)=840 : pY#(cyc)=pInitY#(cyc)-24 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=882 : pY#(v)=pInitY#(cyc)-38 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-30 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-7 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+30 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+7 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>85 ;frame 6
	   pFrame(cyc)=833 : pY#(cyc)=pInitY#(cyc)-8 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=889 : pY#(v)=pInitY#(cyc)-41 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-33 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-42 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+33 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+42 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>95 ;frame 7
	   pFrame(cyc)=833 : pY#(cyc)=pInitY#(cyc)+9 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=901 : pY#(v)=pInitY#(cyc)-18 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-52 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-58 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+52 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+58 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=95 And pGrappling(cyc)>0 ;impact
	   PlaySound sHit(1) : PlaySound sFall : PlaySound sPain(2) : Pop(cyc,2,Float(attPop(cyc))/100)
	   pHP(v)=0 : pHealth(v)=pHealth(v)-15 : pDown(v)=1 : pDT(v)=(220-pHealth(v))*4
	   MoveSmash(cyc,pInitY#(cyc)) : MoveSmash(v,pInitY#(cyc)) : pHeat(v)=pHeat(v)-10
	   Blade(v,5) : pDeadFrame(v)=375 : pSpecialTim(cyc)=pSpecialTim(cyc)-Rnd(200,600) : entScore=entScore+25
	  EndIf
	  If pAnimTim(cyc)>115 ;frame 8
	   pFrame(cyc)=822 : pY#(cyc)=pInitY#(cyc)+18 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=880 : pY#(v)=pInitY#(cyc)-20 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-52 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-54 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+52 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+54 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>135 ;leave 
	   pFrame(cyc)=402 : pAnim(cyc)=27 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=370 : pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   If pInitDir(cyc)=0 Then pDir(v)=0 Else pDir(v)=1
	   pGrappler(v)=0 : pGrappling(cyc)=0
	  EndIf
	 EndIf
	 ;------------ SUPER PRESS SLAM ---------------------------
	 If pAnim(cyc)=256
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
	  If pAnimTim(cyc)=>55 And pAnimTim(cyc)<175  ;change dir
	   If cLeft(cyc)=1 Then pInitDir(cyc)=1
	   If cRight(cyc)=1 Then pInitDir(cyc)=0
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
	  If pAnimTim(cyc)=95 And pGrappling(cyc)>0
	   Pop(v,Rnd(2,7),Rnd(0.1,Float(attPop(v))/100))
	  EndIf
	  If pAnimTim(cyc)>95 ;frame 6
	   pFrame(cyc)=918 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)
	   pFrame(v)=876 : pY#(v)=pInitY#(cyc)-84 : pZ(v)=pInitZ(cyc)+2
	  EndIf
	  If pAnimTim(cyc)>115 ;frame 7
	   pFrame(cyc)=919 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)
	   pFrame(v)=887 : pY#(v)=pInitY#(cyc)-92 : pZ(v)=pInitZ(cyc)+2
	  EndIf
	  If pAnimTim(cyc)=115 Then Pop(cyc,2,Float(attPop(cyc))/100)
	  If pAnimTim(cyc)>135 ;frame 8
	   pFrame(cyc)=918 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)
	   pFrame(v)=876 : pY#(v)=pInitY#(cyc)-84 : pZ(v)=pInitZ(cyc)+2
	  EndIf
	  If pAnimTim(cyc)>155 ;frame 9
	   pFrame(cyc)=919 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)
	   pFrame(v)=887 : pY#(v)=pInitY#(cyc)-92 : pZ(v)=pInitZ(cyc)+2
	  EndIf
	  If pAnimTim(cyc)>175 ;frame 10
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
	  If pAnimTim(cyc)>185 ;frame 11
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
	  If pAnimTim(cyc)=195 And pGrappling(cyc)>0 ;impact
	   PlaySound sFall : PlaySound sPain(2) : PlaySound sImpact
	   pHP(v)=0 : pHealth(v)=pHealth(v)-13 : pDown(v)=1 : pDT(v)=(220-pHealth(v))*4 : MoveSmash(v,pInitY#(cyc))
	   pHeat(cyc)=pHeat(cyc)+7 : pHeat(v)=pHeat(v)-5 : Pop(cyc,2,Float(attPop(cyc))/100) : pDeadFrame(v)=370
	   pSpecialTim(cyc)=pSpecialTim(cyc)-Rnd(200,600) : entScore=entScore+25
	  EndIf
	  If pAnimTim(cyc)>195 ;frame 12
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
	  If pAnimTim(cyc)>215 ;leave 
	   pAnim(cyc)=0 : pAnimTim(cyc)=0 : pReady(cyc)=1 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=372 : pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   If pInitDir(cyc)=0 Then pDir(v)=0 Else pDir(v)=1
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf
	 ;------------ VAN DAMINATOR ---------------------------
	 If pAnim(cyc)=257
	  v=pGrappling(cyc) : pReady(cyc)=0 : pZ(cyc)=pInitZ(cyc)
	  pFrame(cyc)=700 : wX#(cyc)=pInitX#(cyc) : pY#(cyc)=pInitY#(cyc) : pDir(cyc)=pInitDir(cyc)
	  pFrame(v)=710 : wX#(v)=pInitX#(v) : pY#(v)=pInitY#(v) : pDir(v)=pInitDir(v)
	  If pAnimTim(cyc)>10 ;frame 1
	   pFrame(cyc)=155 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=10 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+49 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-49 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>25 Then pFrame(cyc)=500 : pFrame(v)=13 ;frame 2
	  If pAnimTim(cyc)>35 Then pFrame(cyc)=505 : pFrame(v)=80 ;frame 3
	  If pAnimTim(cyc)>45 Then pFrame(cyc)=21 : pFrame(v)=500 ;frame 4
	  If pAnimTim(cyc)>55 Then pFrame(cyc)=151 : pFrame(v)=503 ;frame 5
	  If pAnimTim(cyc)>70 ;frame 6
	   pFrame(cyc)=262 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=504 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+8 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+57 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-8 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-57 : pDir(v)=0
	   EndIf
	  EndIf	
	  If pAnimTim(cyc)=70 And pGrappling(cyc)>0 ;impact
	   PlaySound sChair : PlaySound sPain(3) : Pop(cyc,2,Float(attPop(cyc))/100) : BleedSpurt(v) : BleedSpurt(v)
	   pHP(v)=0 : pHealth(v)=pHealth(v)-15 : pDT(v)=(220-pHealth(v))*4 : pDown(v)=1
	   pHeat(v)=pHeat(v)-10 : Blade(v,5) : pDeadFrame(v)=375 : pSpecialTim(cyc)=pSpecialTim(cyc)-Rnd(200,600) : entScore=entScore+25
	  EndIf
      If pAnimTim(cyc)>85 ;frame 7
	   pFrame(cyc)=161 : pY#(cyc)=pInitY#(cyc)-4 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=350 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+30 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+78 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-30 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-78 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=90 And pGrappling(cyc)>0 ;fall
	   PlaySound sFall : MoveSmash(v,pInitY#(cyc))
	  EndIf
	  If pAnimTim(cyc)>95 ;frame 8
	   pFrame(cyc)=508 : pY#(cyc)=pInitY#(cyc)-2 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=360 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+30 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+97 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-30 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-97 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>110 ;frame 9
	   pFrame(cyc)=155 : pY#(cyc)=pInitY#(cyc)-2 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=370 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+30 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+97 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-30 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-97 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>130 ;leave 
	   pAnim(cyc)=0 : pAnimTim(cyc)=0 : pReady(cyc)=1 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=370 : pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0
	  EndIf
	 EndIf
	 ;------------ KICK IN DDT ---------------------------
	 If pAnim(cyc)=258
	  v=pGrappling(cyc) : pReady(cyc)=0 : pZ(cyc)=pInitZ(cyc)
	  pFrame(cyc)=700 : wX#(cyc)=pInitX#(cyc) : pY#(cyc)=pInitY#(cyc) : pDir(cyc)=pInitDir(cyc)
	  pFrame(v)=710 : wX#(v)=pInitX#(v) : pY#(v)=pInitY#(v) : pDir(v)=pInitDir(v)
	  If pAnimTim(cyc)>10 ;frame 1 (kick in)
	   pFrame(cyc)=231 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=300 : pZ(v)=pInitZ(cyc)-2
	   If pAnimTim(cyc)=11 And pGrappling(cyc)>0 Then PlaySound sHit(3) : PlaySound sPain(2)
	  EndIf
	  If pAnimTim(cyc)>25 ;frame 2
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
	  If pAnimTim(cyc)>45 ;frame 3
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
	  If pAnimTim(cyc)>60 ;frame 4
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
	  If pAnimTim(cyc)=70 And pGrappling(cyc)>0 ;impact
	   PlaySound sHit(1) : PlaySound sFall : PlaySound sPain(3) : Pop(cyc,2,Float(attPop(cyc))/100)
	   pHP(v)=0 : pHealth(v)=pHealth(v)-10 : pDown(v)=1 : pDT(v)=(220-pHealth(v))*4
	   MoveSmash(cyc,pInitY#(cyc)) : MoveSmash(v,pInitY#(cyc)) : pHeat(v)=pHeat(v)-10
	   Blade(v,10) : pDeadFrame(v)=375 : pSpecialTim(cyc)=pSpecialTim(cyc)-Rnd(200,600) : entScore=entScore+25
	  EndIf
	  If pAnimTim(cyc)>70 ;frame 5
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
	  If pAnimTim(cyc)>85 ;frame 6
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
	  If pAnimTim(cyc)>105 ;leave 
	   pFrame(cyc)=370 : pAnim(cyc)=26 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=372 : pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)-3
	   If pInitDir(cyc)=0 Then pDir(v)=0 Else pDir(v)=1
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf
	 ;------------ ROCK BOTTOM ---------------------------
	 If pAnim(cyc)=259
	  v=pGrappling(cyc) : pReady(cyc)=0 : pZ(cyc)=pInitZ(cyc)
	  pFrame(cyc)=700 : wX#(cyc)=pInitX#(cyc) : pY#(cyc)=pInitY#(cyc) : pDir(cyc)=pInitDir(cyc)
	  pFrame(v)=710 : wX#(v)=pInitX#(v) : pY#(v)=pInitY#(v) : pDir(v)=pInitDir(v)
	  If pAnimTim(cyc)>10 ;frame 1
	   pFrame(cyc)=796 : pY#(cyc)=pInitY#(cyc)+21 : pZ(cyc)=pInitZ(cyc)+2
	   pFrame(v)=70 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+4 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+29 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-4 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-29 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>30 ;frame 2
	   pFrame(cyc)=720 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+2
	   pFrame(v)=721 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+12 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+27 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-12 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-27 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>50 ;frame 3
	   pFrame(cyc)=724 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+2
	   pFrame(v)=731 : pY#(v)=pInitY#(cyc)+2 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+12 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+32 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-12 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-32 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>65 ;frame 4
	   pFrame(cyc)=728 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+2
	   pFrame(v)=724 : pY#(v)=pInitY#(cyc)-18 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+12 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+23 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-12 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-23 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>90 ;frame 5
	   pFrame(cyc)=876 : pY#(cyc)=pInitY#(cyc)-42 : pZ(cyc)=pInitZ(cyc)+2
	   pFrame(v)=835 : pY#(v)=pInitY#(cyc)-48 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+42 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+42 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-42 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-42 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>100 ;frame 6
	   pFrame(cyc)=876 : pY#(cyc)=pInitY#(cyc)-17 : pZ(cyc)=pInitZ(cyc)+2
	   pFrame(v)=835 : pY#(v)=pInitY#(cyc)-22 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+50 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+50 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-50 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-50 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=110 And pGrappling(cyc)>0 ;impact
	   PlaySound sImpact : PlaySound sFall : PlaySound sPain(3) : Pop(cyc,2,Float(attPop(cyc))/100)
	   pHP(v)=0 : pHealth(v)=pHealth(v)-15 : pDown(v)=1 : pDT(v)=(220-pHealth(v))*4
	   MoveSmash(v,pInitY#(cyc)) : pHeat(v)=pHeat(v)-10
	   pDeadFrame(v)=370 : pSpecialTim(cyc)=pSpecialTim(cyc)-Rnd(200,600) : entScore=entScore+25
	  EndIf
	  If pAnimTim(cyc)>110 ;frame 7
	   pFrame(cyc)=862 : pY#(cyc)=pInitY#(cyc)+12 : pZ(cyc)=pInitZ(cyc)+2
	   pFrame(v)=859 : pY#(v)=pInitY#(cyc)+15 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+70 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+72 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-70 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-72 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>130 ;leave 
	   pFrame(cyc)=402 : pAnim(cyc)=27 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=372 : pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)-3
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf
	 ;------------ RIKISHI DRIVER ---------------------------
	 If pAnim(cyc)=260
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
	  If pAnimTim(cyc)>30 ;frame 1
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
	  If pAnimTim(cyc)>45 ;frame 2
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
	  If pAnimTim(cyc)>45 And pAnimTim(cyc)<75 ;change dir
	   If cLeft(cyc)=1 Then pInitDir(cyc)=1
	   If cRight(cyc)=1 Then pInitDir(cyc)=0
	  EndIf
	  If pAnimTim(cyc)>75 ;frame 3
	   pFrame(cyc)=754 : pY#(cyc)=pInitY#(cyc)-5 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=871 : pY#(v)=pInitY#(cyc)-84 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+18 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-18 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>90 ;frame 4
	   pFrame(cyc)=805 : pY#(cyc)=pInitY#(cyc)+49 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=890 : pY#(v)=pInitY#(cyc)-31 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+5 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+32 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-5 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-32 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=90 And pGrappling(cyc)>0 ;impact
	   PlaySound sImpact : PlaySound sFall : PlaySound sPain(3) : Pop(cyc,2,Float(attPop(cyc))/100)
	   pHP(v)=0 : pHealth(v)=pHealth(v)-15 : pDown(v)=1 : pDT(v)=(220-pHealth(v))*4
	   MoveSmash(v,pInitY#(cyc)) : pHeat(v)=pHeat(v)-10
	   Blade(v,10) : pDeadFrame(v)=375 : pSpecialTim(cyc)=pSpecialTim(cyc)-Rnd(200,600) : entScore=entScore+25
	  EndIf
	  If pAnimTim(cyc)>110 ;frame 5
	   pFrame(cyc)=817 : pY#(cyc)=pInitY#(cyc)+49 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=904 : pY#(v)=pInitY#(cyc)+7 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+5 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+55 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-5 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-55 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>125 ;leave 
	   pFrame(cyc)=402 : pAnim(cyc)=27 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=370 : pAnim(v)=25 : pAnimTim(v)=0 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf
	 ;------------ TOMBSTONE ---------------------------
	 If pAnim(cyc)=261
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
	  If pAnimTim(cyc)>30 ;frame 1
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
	  If pAnimTim(cyc)>45 ;frame 2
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
	  If pAnimTim(cyc)>45 And pAnimTim(cyc)<70 ;change dir
	   If cLeft(cyc)=1 Then pInitDir(cyc)=1
	   If cRight(cyc)=1 Then pInitDir(cyc)=0
	  EndIf
	  If pAnimTim(cyc)>70 ;frame 3
	   pFrame(cyc)=720 : pY#(cyc)=pInitY#(cyc)+2 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=902 : pY#(v)=pInitY#(cyc)-52 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+5 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+18 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-5 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-18 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>95 ;frame 4
	   pFrame(cyc)=773 : pY#(cyc)=pInitY#(cyc)-25 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=900 : pY#(v)=pInitY#(cyc)-72 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+13 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+21 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-13 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-21 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=110 And pGrappling(cyc)>0 ;impact
	   PlaySound sImpact : PlaySound sFall : PlaySound sPain(3) : Pop(cyc,2,Float(attPop(cyc))/100)
	   pHP(v)=0 : pHealth(v)=pHealth(v)-15 : pDown(v)=1 : pDT(v)=(220-pHealth(v))*4
	   MoveSmash(v,pInitY#(cyc)) : pHeat(v)=pHeat(v)-10
	   Blade(v,10) : pDeadFrame(v)=375 : pSpecialTim(cyc)=pSpecialTim(cyc)-Rnd(200,600) : entScore=entScore+25
	  EndIf
	  If pAnimTim(cyc)>110 ;frame 5
	   pFrame(cyc)=771 : pY#(cyc)=pInitY#(cyc)+21 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=894 : pY#(v)=pInitY#(cyc)-23 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+25 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+37 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-25 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-37 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>130 ;frame 6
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
	  If pAnimTim(cyc)>155 ;leave 
	   pFrame(cyc)=402 : pAnim(cyc)=27 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=370 : pAnim(v)=25 : pAnimTim(v)=0 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf
	 ;------------ ANGLE SLAM ---------------------------
	 If pAnim(cyc)=262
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
	   pFrame(cyc)=918 : pY#(cyc)=pInitY#(cyc)+2 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=873 : pY#(v)=pInitY#(cyc)-68 : pZ(v)=pInitZ(cyc)
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc) : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc) : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>30 And pAnimTim(cyc)<65 ;change dir
	   If cLeft(cyc)=1 Then pInitDir(cyc)=1
	   If cRight(cyc)=1 Then pInitDir(cyc)=0
	  EndIf
	  If pAnimTim(cyc)>50 ;frame 3
	   pFrame(cyc)=82 : pY#(cyc)=pInitY#(cyc)+2 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=873 : pY#(v)=pInitY#(cyc)-68 : pZ(v)=pInitZ(cyc)
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc) : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc) : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>65 ;frame 4
	   pFrame(cyc)=764 : pY#(cyc)=pInitY#(cyc)+2 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=874 : pY#(v)=pInitY#(cyc)-80 : pZ(v)=pInitZ(cyc)
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+20 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+36 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-20 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-36 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>80 ;frame 5
	   pFrame(cyc)=833 : pY#(cyc)=pInitY#(cyc)-28 : pZ(cyc)=pInitZ(cyc)
	   pFrame(v)=904 : pY#(v)=pInitY#(cyc)-15 : pZ(v)=pInitZ(cyc)
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+44 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+79 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-44 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-79 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=90 And pGrappling(cyc)>0 ;impact
	   PlaySound sImpact : PlaySound sFall : PlaySound sPain(3) : Pop(cyc,2,Float(attPop(cyc))/100)
	   pHP(v)=0 : pHealth(v)=pHealth(v)-15 : pDown(v)=1 : pDT(v)=(220-pHealth(v))*4
	   MoveSmash(v,pInitY#(cyc)) : pHeat(v)=pHeat(v)-10
	   pDeadFrame(v)=370 : pSpecialTim(cyc)=pSpecialTim(cyc)-Rnd(200,600) : entScore=entScore+25
	  EndIf
	  If pAnimTim(cyc)>90 ;frame 6
	   pFrame(cyc)=834 : pY#(cyc)=pInitY#(cyc)-8 : pZ(cyc)=pInitZ(cyc)
	   pFrame(v)=833 : pY#(v)=pInitY#(cyc)+10 : pZ(v)=pInitZ(cyc)
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+52 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+91 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-52 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-91 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>110 ;frame 7
	   pFrame(cyc)=832 : pY#(cyc)=pInitY#(cyc)+18 : pZ(cyc)=pInitZ(cyc)
	   pFrame(v)=836 : pY#(v)=pInitY#(cyc)+18 : pZ(v)=pInitZ(cyc)
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+52 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+91 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-52 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-91 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>125 ;leave 
	   pFrame(cyc)=402 : pAnim(cyc)=27 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=370 : pAnim(v)=25 : pAnimTim(v)=0 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf
	 ;------------ F5 ---------------------------
	 If pAnim(cyc)=263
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
	   pFrame(cyc)=918 : pY#(cyc)=pInitY#(cyc)+2 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=873 : pY#(v)=pInitY#(cyc)-68 : pZ(v)=pInitZ(cyc)
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc) : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc) : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>30 And pAnimTim(cyc)<65 ;change dir
	   If cLeft(cyc)=1 Then pInitDir(cyc)=1
	   If cRight(cyc)=1 Then pInitDir(cyc)=0
	  EndIf
	  If pAnimTim(cyc)>50 ;frame 3
	   pFrame(cyc)=46 : pY#(cyc)=pInitY#(cyc)-4 : pZ(cyc)=pInitZ(cyc)
	   pFrame(v)=883 : pY#(v)=pInitY#(cyc)-96 : pZ(v)=pInitZ(cyc)
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+2 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+4 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-2 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-4 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>70 ;frame 4
	   pFrame(cyc)=762 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=904 : pY#(v)=pInitY#(cyc)-54 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+19 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+41 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-19 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-41 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>85 ;frame 5
	   pFrame(cyc)=805 : pY#(cyc)=pInitY#(cyc)+20 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=856 : pY#(v)=pInitY#(cyc)-30 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+18 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+52 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-18 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-52 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=95 And pGrappling(cyc)>0 ;impact
	   PlaySound sImpact : PlaySound sFall : PlaySound sPain(3) : Pop(cyc,2,Float(attPop(cyc))/100)
	   pHP(v)=0 : pHealth(v)=pHealth(v)-15 : pDown(v)=1 : pDT(v)=(220-pHealth(v))*4
	   MoveSmash(v,pInitY#(cyc)) : pHeat(v)=pHeat(v)-10
	   pDeadFrame(v)=370 : pSpecialTim(cyc)=pSpecialTim(cyc)-Rnd(200,600) : entScore=entScore+25
	  EndIf
	  If pAnimTim(cyc)>95 ;frame 6
	   pFrame(cyc)=809 : pY#(cyc)=pInitY#(cyc)+49 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=836 : pY#(v)=pInitY#(cyc)+13 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+30 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+66 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-30 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-66 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>120 ;leave 
	   pFrame(cyc)=402 : pAnim(cyc)=27 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=370 : pAnim(v)=25 : pAnimTim(v)=0 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf
	 ;------------ GERMAN BRAINBUSTER ---------------------------
	 If pAnim(cyc)=264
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
	  randy=Rnd(0,attSkl(cyc)/10) ;fuck up
	  If pAnimTim(cyc)=30 And randy=0 
	   pHP(cyc)=0 : pHP(v)=0 : pY#(cyc)=Rnd(pInitY#(cyc),pInitY#(cyc)+5) : pY#(v)=Rnd(pInitY#(cyc)-10,pInitY#(cyc))
	   pDir(cyc)=Rnd(0,1) : pDir(v)=Rnd(0,1) : Pop(v,Rnd(2,7),Rnd(0.1,Float(attPop(v))/100)) : pAnimTim(cyc)=0 
	  EndIf
	  If pAnimTim(cyc)>30 ;frame 2
	   pFrame(cyc)=762 : pY#(cyc)=pInitY#(cyc)+21 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=762 : pY#(v)=pInitY#(cyc)+4 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-9 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+4 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)+9 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-4 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>50 ;frame 3
	   pFrame(cyc)=837 : pY#(cyc)=pInitY#(cyc)-11 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=860 : pY#(v)=pInitY#(cyc)-26 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-41 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-54 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)+41 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+54 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=60 And pGrappling(cyc)>0 ;impact
	   PlaySound sImpact : PlaySound sFall : PlaySound sPain(3) : Pop(cyc,2,Rnd(0.4,Float(attPop(cyc))/100))
	   pHP(v)=0 : pHealth(v)=pHealth(v)-9 : pDown(v)=1 : pDT(v)=(200-pHealth(v))*3
	   MoveSmash(v,pInitY#(cyc)) : pHeat(cyc)=pHeat(cyc)+7 : pHeat(v)=pHeat(v)-5 : entScore=entScore+20
	   If pSpecLaunch(cyc)=1 Then pHealth(v)=pHealth(v)-5 : pDT(v)=pDT(v)+(200-pHealth(v)) : pSpecialTim(cyc)=pSpecialTim(cyc)-Rnd(200,600)
	  EndIf
	  If pAnimTim(cyc)>60 ;frame 5
	   pFrame(cyc)=842 : pY#(cyc)=pInitY#(cyc)-10 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=870 : pY#(v)=pInitY#(cyc)-30 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-46 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-82 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)+46 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+82 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>80 ;leave 
	   pFrame(cyc)=370 : pAnim(cyc)=26 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=372 : pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   If pInitDir(cyc)=0 Then pDir(v)=1 Else pDir(v)=0
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf
	 ;------------ TKO ---------------------------
	 If pAnim(cyc)=265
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
	   pFrame(cyc)=918 : pY#(cyc)=pInitY#(cyc)+2 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=873 : pY#(v)=pInitY#(cyc)-68 : pZ(v)=pInitZ(cyc)
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc) : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc) : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>50 ;frame 3
	   pFrame(cyc)=46 : pY#(cyc)=pInitY#(cyc)-4 : pZ(cyc)=pInitZ(cyc)
	   pFrame(v)=883 : pY#(v)=pInitY#(cyc)-96 : pZ(v)=pInitZ(cyc)
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+2 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+4 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-2 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-4 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>70 ;frame 5
	   pFrame(cyc)=816 : pY#(cyc)=pInitY#(cyc)+9 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=778 : pY#(v)=pInitY#(cyc)-20 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-12 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+28 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+12 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-28 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=85 And pGrappling(cyc)>0 ;impact
	   PlaySound sHit(1) : PlaySound sFall : PlaySound sPain(2) : Pop(cyc,2,Float(attPop(cyc))/100)
	   pHP(v)=0 : pHealth(v)=pHealth(v)-15 : pDown(v)=1 : pDT(v)=(220-pHealth(v))*4
	   MoveSmash(cyc,pInitY#(cyc)) : MoveSmash(v,pInitY#(cyc)) : pHeat(v)=pHeat(v)-10
	   Blade(v,5) : pDeadFrame(v)=375 : pSpecialTim(cyc)=pSpecialTim(cyc)-Rnd(200,600) : entScore=entScore+25
	  EndIf
	  If pAnimTim(cyc)>85 ;frame 5
	   pFrame(cyc)=816 : pY#(cyc)=pInitY#(cyc)+49 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=778 : pY#(v)=pInitY#(cyc)+20 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-12 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+28 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+12 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-28 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>100 ;frame 6
	   pFrame(cyc)=813 : pY#(cyc)=pInitY#(cyc)+50 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=876 : pY#(v)=pInitY#(cyc)+1 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-13 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+26 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+13 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-26 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>115 ;leave 
	   pFrame(cyc)=402 : pAnim(cyc)=27 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=370 : pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   If pInitDir(cyc)=0 Then pDir(v)=0 Else pDir(v)=1
	   pGrappler(v)=0 : pGrappling(cyc)=0
	  EndIf
	 EndIf
	 ;------------ CHOKE SLAM ---------------------------
	 If pAnim(cyc)=266
	  v=pGrappling(cyc) : pReady(cyc)=0 : pZ(cyc)=pInitZ(cyc)
	  pFrame(cyc)=700 : wX#(cyc)=pInitX#(cyc) : pY#(cyc)=pInitY#(cyc) : pDir(cyc)=pInitDir(cyc)
	  pFrame(v)=710 : wX#(v)=pInitX#(v) : pY#(v)=pInitY#(v) : pDir(v)=pInitDir(v)
	  If pAnimTim(cyc)>10 ;frame 1
	   pFrame(cyc)=30 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=10 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-2 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+35 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+2 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-35 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=31 Then PlaySound sHit(2)
	  If pAnimTim(cyc)>30 ;frame 2
	   pFrame(cyc)=201 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=316 : pY#(v)=pInitY#(cyc)-6 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-2 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+25 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+2 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-25 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>50 ;frame 3
	   pFrame(cyc)=34 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)
	   pFrame(v)=778 : pY#(v)=pInitY#(cyc)-18 : pZ(v)=pInitZ(cyc)+1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-2 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-5 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+2 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+5 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>65 ;frame 4
	   pFrame(cyc)=49 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)
	   pFrame(v)=317 : pY#(v)=pInitY#(cyc)-22 : pZ(v)=pInitZ(cyc)+1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-2 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-25 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+2 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+25 : pDir(v)=0
	   EndIf
	  EndIf
	  randy=Rnd(0,attStr(cyc)/5) ;fuck up
	  If pAnimTim(cyc)=85 And randy=0 
	   pHP(cyc)=0 : pHP(v)=0 : pY#(cyc)=Rnd(pInitY#(cyc),pInitY#(cyc)+5) : pY#(v)=Rnd(pInitY#(cyc)-10,pInitY#(cyc))
	   pDir(cyc)=Rnd(0,1) : pDir(v)=Rnd(0,1) : Pop(v,Rnd(2,7),Rnd(0.1,Float(attPop(v))/100)) : pAnimTim(cyc)=0 
	  EndIf
	  If pAnimTim(cyc)>50 And pAnimTim(cyc)<95 ;change dir
	   If cLeft(cyc)=1 Then pInitDir(cyc)=1
	   If cRight(cyc)=1 Then pInitDir(cyc)=0
	  EndIf
      If pAnimTim(cyc)>95 ;frame 5
	   pFrame(cyc)=950 : pY#(cyc)=pInitY#(cyc)-5 : pZ(cyc)=pInitZ(cyc)
	   pFrame(v)=848 : pY#(v)=pInitY#(cyc)-19 : pZ(v)=pInitZ(cyc)+1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-2 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+14 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+2 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-14 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=110 And pGrappling(cyc)>0 ;impact
	   PlaySound sImpact : PlaySound sFall : PlaySound sPain(3) : Pop(cyc,2,Rnd(0.4,Float(attPop(cyc))/100))
	   pHP(v)=0 : pHealth(v)=pHealth(v)-10 : pDown(v)=1 : pDT(v)=(200-pHealth(v))*3
	   MoveSmash(v,pInitY#(cyc)) : pDeadFrame(v)=370 : pHeat(cyc)=pHeat(cyc)+7 : pHeat(v)=pHeat(v)-5
	   If pSpecLaunch(cyc)=1 Then pHealth(v)=pHealth(v)-5 : pDT(v)=pDT(v)+(200-pHealth(v)) : pSpecialTim(cyc)=pSpecialTim(cyc)-Rnd(200,600)
	   entScore=entScore+20
	  EndIf
      If pAnimTim(cyc)>110 ;frame 6
	   pFrame(cyc)=24 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)
	   pFrame(v)=836 : pY#(v)=pInitY#(cyc)+16 : pZ(v)=pInitZ(cyc)+1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-2 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+43 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+2 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-43 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>130 ;leave 
	   pFrame(cyc)=24 : pAnim(cyc)=0 : pAnimTim(cyc)=0 : pReady(cyc)=1 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=370 : pAnim(v)=25 : pAnimTim(v)=0 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0
	  EndIf
	 EndIf
	 ;------------ KNEELING CHOKE SLAM ---------------------------
	 If pAnim(cyc)=267
	  v=pGrappling(cyc) : pReady(cyc)=0 : pZ(cyc)=pInitZ(cyc)
	  pFrame(cyc)=700 : wX#(cyc)=pInitX#(cyc) : pY#(cyc)=pInitY#(cyc) : pDir(cyc)=pInitDir(cyc)
	  pFrame(v)=710 : wX#(v)=pInitX#(v) : pY#(v)=pInitY#(v) : pDir(v)=pInitDir(v)
	  If pAnimTim(cyc)>10 ;frame 1
	   pFrame(cyc)=30 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=10 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-2 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+35 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+2 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-35 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=31 Then PlaySound sHit(2)
	  If pAnimTim(cyc)>30 ;frame 2
	   pFrame(cyc)=201 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=316 : pY#(v)=pInitY#(cyc)-6 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-2 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+25 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+2 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-25 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>50 ;frame 3
	   pFrame(cyc)=34 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)
	   pFrame(v)=778 : pY#(v)=pInitY#(cyc)-18 : pZ(v)=pInitZ(cyc)+1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-2 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-5 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+2 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+5 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>65 ;frame 4
	   pFrame(cyc)=49 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)
	   pFrame(v)=317 : pY#(v)=pInitY#(cyc)-22 : pZ(v)=pInitZ(cyc)+1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-2 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-25 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+2 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+25 : pDir(v)=0
	   EndIf
	  EndIf
	  randy=Rnd(0,attStr(cyc)/5) ;fuck up
	  If pAnimTim(cyc)=85 And randy=0 
	   pHP(cyc)=0 : pHP(v)=0 : pY#(cyc)=Rnd(pInitY#(cyc),pInitY#(cyc)+5) : pY#(v)=Rnd(pInitY#(cyc)-10,pInitY#(cyc))
	   pDir(cyc)=Rnd(0,1) : pDir(v)=Rnd(0,1) : Pop(v,Rnd(2,7),Rnd(0.1,Float(attPop(v))/100)) : pAnimTim(cyc)=0 
	  EndIf
	  If pAnimTim(cyc)>50 And pAnimTim(cyc)<95 ;change dir
	   If cLeft(cyc)=1 Then pInitDir(cyc)=1
	   If cRight(cyc)=1 Then pInitDir(cyc)=0
	  EndIf
      If pAnimTim(cyc)>95 ;frame 5
	   pFrame(cyc)=952 : pY#(cyc)=pInitY#(cyc)-5 : pZ(cyc)=pInitZ(cyc)
	   pFrame(v)=848 : pY#(v)=pInitY#(cyc)-19 : pZ(v)=pInitZ(cyc)+1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-2 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+14 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+2 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-14 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=110 And pGrappling(cyc)>0 ;impact
	   PlaySound sImpact : PlaySound sFall : PlaySound sPain(3) : Pop(cyc,2,Rnd(0.4,Float(attPop(cyc))/100))
	   pHP(v)=0 : pHealth(v)=pHealth(v)-10 : pDown(v)=1 : pDT(v)=(200-pHealth(v))*3
	   MoveSmash(v,pInitY#(cyc)) : pDeadFrame(v)=370 : pHeat(cyc)=pHeat(cyc)+7 : pHeat(v)=pHeat(v)-5
	   If pSpecLaunch(cyc)=1 Then pHealth(v)=pHealth(v)-5 : pDT(v)=pDT(v)+(200-pHealth(v)) : pSpecialTim(cyc)=pSpecialTim(cyc)-Rnd(200,600)
	   entScore=entScore+20
	  EndIf
      If pAnimTim(cyc)>110 ;frame 6
	   pFrame(cyc)=795 : pY#(cyc)=pInitY#(cyc)+19 : pZ(cyc)=pInitZ(cyc)
	   pFrame(v)=836 : pY#(v)=pInitY#(cyc)+16 : pZ(v)=pInitZ(cyc)+1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+17 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+23 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-17 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-23 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>130 ;leave 
	   pFrame(cyc)=402 : pAnim(cyc)=27 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=370 : pAnim(v)=25 : pAnimTim(v)=0 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0
	  EndIf
	 EndIf
	 ;------------ HUMAN WHIP ---------------------------
	 If pAnim(cyc)=268
	  v=pGrappling(cyc) : pReady(cyc)=0 : pZ(cyc)=pInitZ(cyc)
	  pFrame(cyc)=700 : wX#(cyc)=pInitX#(cyc) : pY#(cyc)=pInitY#(cyc) : pDir(cyc)=pInitDir(cyc)
	  pFrame(v)=710 : wX#(v)=pInitX#(v) : pY#(v)=pInitY#(v) : pDir(v)=pInitDir(v)
	  If pAnimTim(cyc)>10 ;frame 1
	   pFrame(cyc)=30 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=10 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-2 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+35 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+2 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-35 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=31 Then PlaySound sHit(2)
	  If pAnimTim(cyc)>30 ;frame 2
	   pFrame(cyc)=201 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=316 : pY#(v)=pInitY#(cyc)-6 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-2 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+25 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+2 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-25 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>50 ;frame 3
	   pFrame(cyc)=34 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)
	   pFrame(v)=778 : pY#(v)=pInitY#(cyc)-18 : pZ(v)=pInitZ(cyc)+1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-2 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-5 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+2 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+5 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>65 ;frame 4
	   pFrame(cyc)=49 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)
	   pFrame(v)=317 : pY#(v)=pInitY#(cyc)-22 : pZ(v)=pInitZ(cyc)+1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-2 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-25 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+2 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+25 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>50 And pAnimTim(cyc)<95 ;change dir
	   If cLeft(cyc)=1 Then pInitDir(cyc)=1
	   If cRight(cyc)=1 Then pInitDir(cyc)=0
	  EndIf
      If pAnimTim(cyc)>95 ;frame 5
	   pFrame(cyc)=952 : pY#(cyc)=pInitY#(cyc)-4 : pZ(cyc)=pInitZ(cyc)
	   pFrame(v)=896 : pY#(v)=pInitY#(cyc)-26 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-2 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+54 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)+2 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-54 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=110 And pGrappling(cyc)>0 ;impact
	   PlaySound sHit(1) : PlaySound sFall : PlaySound sPain(3) : Pop(cyc,2,Float(attPop(cyc))/100)
	   pHP(v)=0 : pHealth(v)=pHealth(v)-15 : pDown(v)=1 : pDT(v)=(220-pHealth(v))*4
	   MoveSmash(v,pInitY#(cyc)) : pHeat(v)=pHeat(v)-10 : Blade(v,20)
	   pDeadFrame(v)=375 : pSpecialTim(cyc)=pSpecialTim(cyc)-Rnd(200,600) : entScore=entScore+25
	  EndIf
      If pAnimTim(cyc)>110 ;frame 6
	   pFrame(cyc)=795 : pY#(cyc)=pInitY#(cyc)+19 : pZ(cyc)=pInitZ(cyc)
	   pFrame(v)=833 : pY#(v)=pInitY#(cyc)+4 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+6 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+71 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-6 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-71 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>130 ;leave 
	   pFrame(cyc)=402 : pAnim(cyc)=27 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=370 : pAnim(v)=25 : pAnimTim(v)=0 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0
	  EndIf
	 EndIf
	 ;------------ FELINE MDKO ---------------------------
	 If pAnim(cyc)=269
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
	  If pAnimTim(cyc)>30 ;frame 2
	   pFrame(cyc)=147 : pY#(cyc)=pInitY#(cyc)-8 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=71 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+17 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+52 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-17 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-52 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>45 ;frame 3
	   pFrame(cyc)=877 : pY#(cyc)=pInitY#(cyc)-58 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=747 : pY#(v)=pInitY#(cyc)+2 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+56 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+76 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-56 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-76 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>65 ;frame 4
	   pFrame(cyc)=907 : pY#(cyc)=pInitY#(cyc)-53 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=833 : pY#(v)=pInitY#(cyc)-26 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+103 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+93 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-103 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-93 : pDir(v)=0
	   EndIf
	  EndIf
      If pAnimTim(cyc)>75 ;frame 5
	   pFrame(cyc)=907 : pY#(cyc)=pInitY#(cyc)-16 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=833 : pY#(v)=pInitY#(cyc)+9 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+125 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+117 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-125 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-117 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=75 And pGrappling(cyc)>0 ;impact
	   PlaySound sHit(1) : PlaySound sFall : PlaySound sPain(3) : Pop(cyc,2,Float(attPop(cyc))/100)
	   pHP(v)=0 : pHealth(v)=pHealth(v)-15 : pDown(v)=1 : pDT(v)=(220-pHealth(v))*4
	   MoveSmash(v,pInitY#(cyc)) : pHeat(v)=pHeat(v)-10 : Blade(v,20)
	   pDeadFrame(v)=375 : pSpecialTim(cyc)=pSpecialTim(cyc)-Rnd(200,600) : entScore=entScore+25
	  EndIf
      If pAnimTim(cyc)>95 ;frame 6
	   pFrame(cyc)=876 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=829 : pY#(v)=pInitY#(cyc)+17 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+111 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+117 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-111 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-117 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>115 ;leave 
	   pFrame(cyc)=402 : pAnim(cyc)=27 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=370 : pAnim(v)=25 : pAnimTim(v)=0 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0
	  EndIf
	 EndIf
	 ;------------ ROLLING FELINE MDKO ---------------------------
	 If pAnim(cyc)=270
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
	  If pAnimTim(cyc)>30 ;frame 2
	   pFrame(cyc)=147 : pY#(cyc)=pInitY#(cyc)-8 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=71 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+17 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+52 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-17 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-52 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>45 ;frame 3
	   pFrame(cyc)=877 : pY#(cyc)=pInitY#(cyc)-58 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=747 : pY#(v)=pInitY#(cyc)+2 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+56 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+76 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-56 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-76 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>55 ;frame 4
	   pFrame(cyc)=907 : pY#(cyc)=pInitY#(cyc)-53 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=833 : pY#(v)=pInitY#(cyc)-26 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+103 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+93 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-103 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-93 : pDir(v)=0
	   EndIf
	  EndIf
      If pAnimTim(cyc)>65 ;frame 5
	   pFrame(cyc)=907 : pY#(cyc)=pInitY#(cyc)-16 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=833 : pY#(v)=pInitY#(cyc)+9 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+125 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+117 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-125 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-117 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=65 And pGrappling(cyc)>0 ;impact
	   PlaySound sHit(1) : PlaySound sFall : PlaySound sPain(3) : Pop(cyc,2,Float(attPop(cyc))/100)
	   pHP(v)=0 : pHealth(v)=pHealth(v)-15 : pDown(v)=1 : pDT(v)=(220-pHealth(v))*4
	   MoveSmash(v,pInitY#(cyc)) : pHeat(v)=pHeat(v)-10 : Blade(v,20)
	   pDeadFrame(v)=375 : pSpecialTim(cyc)=pSpecialTim(cyc)-Rnd(200,600) : entScore=entScore+25
	  EndIf
      If pAnimTim(cyc)>80 ;frame 6
	   pFrame(cyc)=896 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=829 : pY#(v)=pInitY#(cyc)+17 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+158 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+117 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-158 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-117 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>90 ;frame 7
	   pFrame(cyc)=834 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=829 : pY#(v)=pInitY#(cyc)+17 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+180 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+117 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-180 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-117 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>100 ;leave 
	   pFrame(cyc)=402 : pAnim(cyc)=27 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=370 : pAnim(v)=25 : pAnimTim(v)=0 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0
	  EndIf
	 EndIf
	 ;------------ RAZOR'S EDGE ---------------------------
	 If pAnim(cyc)=271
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
	  If pAnimTim(cyc)>80 ;frame 5
	   pFrame(cyc)=731 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=764 : pY#(v)=pInitY#(cyc)-31 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+2 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-9 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-2 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+9 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=>80 And pAnimTim(cyc)<110  ;change dir
	   If cLeft(cyc)=1 Then pInitDir(cyc)=1
	   If cRight(cyc)=1 Then pInitDir(cyc)=0
	  EndIf
	  If pAnimTim(cyc)>110 ;frame 7
	   pFrame(cyc)=786 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=849 : pY#(v)=pInitY#(cyc)-48 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+21 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+44 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-21 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-44 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>125 ;frame 8
	   pFrame(cyc)=878 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=896 : pY#(v)=pInitY#(cyc)+4 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+59 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+97 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-59 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-97 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=125 And pGrappling(cyc)>0 ;impact
	   PlaySound sFall : MoveSmash(v,pInitY#(cyc)) : PlaySound sImpact : PlaySound sPain(3)
	   pHP(v)=0 : pHealth(v)=pHealth(v)-15 : pDown(v)=1 : pDT(v)=(220-pHealth(v))*4
	   pHeat(cyc)=pHeat(cyc)+7 : pHeat(v)=pHeat(v)-5 : Pop(cyc,Rnd(2,7),Rnd(0.1,Float(attPop(cyc))/100)) : pDeadFrame(v)=370
	   pSpecialTim(cyc)=pSpecialTim(cyc)-Rnd(200,600) : entScore=entScore+25
	  EndIf
	  If pAnimTim(cyc)>145 ;frame 8
	   pFrame(cyc)=875 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=860 : pY#(v)=pInitY#(cyc)+17 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+59 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+112 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)-59 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-112 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>155 ;leave 
	   pFrame(cyc)=402 : pAnim(cyc)=27 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=372 : pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf
	 ;------------ X FACTOR ---------------------------
	 If pAnim(cyc)=272
	  v=pGrappling(cyc) : pReady(cyc)=0 : pZ(cyc)=pInitZ(cyc)
	  pFrame(cyc)=700 : wX#(cyc)=pInitX#(cyc) : pY#(cyc)=pInitY#(cyc) : pDir(cyc)=pInitDir(cyc)
	  pFrame(v)=710 : wX#(v)=pInitX#(v) : pY#(v)=pInitY#(v) : pDir(v)=pInitDir(v)
	  If pAnimTim(cyc)>10 ;frame 1 (kick in)
	   pFrame(cyc)=231 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=300 : pZ(v)=pInitZ(cyc)-2
	   If pAnimTim(cyc)=11 And pGrappling(cyc)>0 Then PlaySound sHit(3) : PlaySound sPain(2)
	  EndIf
	  If pAnimTim(cyc)>25 ;frame 2
	   pFrame(cyc)=724 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=786 : pY#(v)=pInitY#(cyc)+18 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-17 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+46 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+17 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-46 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>45 ;frame 3
	   pFrame(cyc)=756 : pY#(cyc)=pInitY#(cyc)-25 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=876 : pY#(v)=pInitY#(cyc)-62 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-35 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+21 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+35 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-21 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>55 ;frame 4
	   pFrame(cyc)=805 : pY#(cyc)=pInitY#(cyc)+9 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=882 : pY#(v)=pInitY#(cyc)-28 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-60 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-7 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+60 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+7 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=65 And pGrappling(cyc)>0 ;impact
	   PlaySound sHit(1) : PlaySound sFall : PlaySound sPain(3) : Pop(cyc,2,Float(attPop(cyc))/100)
	   pHP(v)=0 : pHealth(v)=pHealth(v)-15 : pDown(v)=1 : pDT(v)=(220-pHealth(v))*4
	   MoveSmash(cyc,pInitY#(cyc)) : MoveSmash(v,pInitY#(cyc)) : pHeat(v)=pHeat(v)-10
	   Blade(v,10) : pDeadFrame(v)=375 : pSpecialTim(cyc)=pSpecialTim(cyc)-Rnd(200,600) : entScore=entScore+25
	  EndIf
	  If pAnimTim(cyc)>65 ;frame 5
	   pFrame(cyc)=810 : pY#(cyc)=pInitY#(cyc)+48 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=882 : pY#(v)=pInitY#(cyc)+15 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-78 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-21 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+78 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+21 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>85 ;leave 
	   pFrame(cyc)=402 : pAnim(cyc)=27 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=372 : pAnim(v)=25 : pReady(v)=0 : pY#(v)=pInitY#(cyc)-3
	   If pInitDir(cyc)=0 Then pDir(v)=0 Else pDir(v)=1
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf
	 ;------------ TWIST OF FATE ---------------------------
	 If pAnim(cyc)=273
	  v=pGrappling(cyc) : pReady(cyc)=0 : pZ(cyc)=pInitZ(cyc)
	  pFrame(cyc)=700 : wX#(cyc)=pInitX#(cyc) : pY#(cyc)=pInitY#(cyc) : pDir(cyc)=pInitDir(cyc)
	  pFrame(v)=710 : wX#(v)=pInitX#(v) : pY#(v)=pInitY#(v) : pDir(v)=pInitDir(v)
	  If pAnimTim(cyc)>10 ;frame 1
	   pFrame(cyc)=720 : pY#(cyc)=pInitY#(cyc) : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=727 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+28 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc) : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-28 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>40 ;frame 2
	   pFrame(cyc)=758 : pY#(cyc)=pInitY#(cyc)-14 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=724 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-21 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+28 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+21 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-28 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>50 ;frame 3
	   pFrame(cyc)=833 : pY#(cyc)=pInitY#(cyc)-48 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=778 : pY#(v)=pInitY#(cyc) : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-17 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+28 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+17 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-28 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>60 ;frame 4
	   pFrame(cyc)=833 : pY#(cyc)=pInitY#(cyc)-22 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=876 : pY#(v)=pInitY#(cyc)-18 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-31 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+20 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+31 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-20 : pDir(v)=0
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=70 And pGrappling(cyc)>0 ;impact
	   PlaySound sHit(1) : PlaySound sFall : PlaySound sPain(3) : Pop(cyc,2,Float(attPop(cyc))/100)
	   pHP(v)=0 : pHealth(v)=pHealth(v)-15 : pDown(v)=1 : pDT(v)=(220-pHealth(v))*4
	   MoveSmash(cyc,pInitY#(cyc)) : MoveSmash(v,pInitY#(cyc)) : pHeat(v)=pHeat(v)-10
	   Blade(v,10) : pDeadFrame(v)=375 : pSpecialTim(cyc)=pSpecialTim(cyc)-Rnd(200,600) : entScore=entScore+20
	  EndIf
	  If pAnimTim(cyc)>70 ;frame 5
	   pFrame(cyc)=833 : pY#(cyc)=pInitY#(cyc)+8 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=882 : pY#(v)=pInitY#(cyc)+14 : pZ(v)=pInitZ(cyc)-1
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)-47 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)+2 : pDir(v)=1
	   Else
	    wX#(cyc)=pInitX#(cyc)+47 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)-2 : pDir(v)=0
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
	 ;------------ JUVI DRIVER ---------------------------
	 If pAnim(cyc)=274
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
	  If pAnimTim(cyc)>30 ;frame 1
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
	  If pAnimTim(cyc)>45 ;frame 2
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
	  If pAnimTim(cyc)>45 And pAnimTim(cyc)<75 ;change dir
	   If cLeft(cyc)=1 Then pInitDir(cyc)=1
	   If cRight(cyc)=1 Then pInitDir(cyc)=0
	  EndIf
	  If pAnimTim(cyc)>75 ;frame 3
	   pFrame(cyc)=758 : pY#(cyc)=pInitY#(cyc)-8 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=897 : pY#(v)=pInitY#(cyc)-49 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+5 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+40 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-5 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-40 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>90 ;frame 4
	   pFrame(cyc)=809 : pY#(cyc)=pInitY#(cyc)+22 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=833 : pY#(v)=pInitY#(cyc)-22 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+20 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+65 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-20 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-65 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)=100 And pGrappling(cyc)>0 ;impact
	   PlaySound sImpact : PlaySound sFall : PlaySound sPain(3) : Pop(cyc,2,Float(attPop(cyc))/100)
	   pHP(v)=0 : pHealth(v)=pHealth(v)-12 : pDown(v)=1 : pDT(v)=(220-pHealth(v))*4 : entScore=entScore+20
	   MoveSmash(v,pInitY#(cyc)) : pHeat(v)=pHeat(v)-10 : pDeadFrame(v)=370 : pSpecialTim(cyc)=pSpecialTim(cyc)-Rnd(200,600)
	  EndIf
	  If pAnimTim(cyc)>100 ;frame 5
	   pFrame(cyc)=810 : pY#(cyc)=pInitY#(cyc)+48 : pZ(cyc)=pInitZ(cyc)+1
	   pFrame(v)=836 : pY#(v)=pInitY#(cyc)+14 : pZ(v)=pInitZ(cyc)-2
	   If pInitDir(cyc)=0 
	    wX#(cyc)=pInitX#(cyc)+40 : pDir(cyc)=0
	    wX#(v)=pInitX#(cyc)+87 : pDir(v)=0
	   Else
	    wX#(cyc)=pInitX#(cyc)-40 : pDir(cyc)=1
	    wX#(v)=pInitX#(cyc)-87 : pDir(v)=1
	   EndIf
	  EndIf
	  If pAnimTim(cyc)>120 ;leave 
	   pFrame(cyc)=402 : pAnim(cyc)=27 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pY#(cyc)=pInitY#(cyc)
	   pFrame(v)=370 : pAnim(v)=25 : pAnimTim(v)=0 : pReady(v)=0 : pY#(v)=pInitY#(cyc)
	   pOldX#(cyc)=wX#(cyc) : pOldY#(cyc)=pInitY#(cyc) : pOldX#(v)=wX#(v) : pOldY#(v)=pInitY#(v)
	   pGrappler(v)=0 : pGrappling(cyc)=0 : pHP(cyc)=pHP(cyc)-Rnd(0,1)
	  EndIf
	 EndIf
End Function