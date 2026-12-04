;---------------------- BIG BUMPZ ------------------------
;aaaaaaaaaaaaa ANIMATIONS aaaaaaaaaaaaaaaaaaaaaaaaaaa
Function Anims(cyc)
     ;null
	 If pAnim(cyc)=0
	  pExcusedWorld(cyc)=0 : pXA#(cyc)=0 : pZA#(cyc)=0
	 EndIf
	 ;raise arms
	 If pAnim(cyc)=1
	  pReady(cyc)=0 : pState(cyc)=999
	  If pAnimTim(cyc)=0 Then Animate p(cyc),3,0.3,16,15
	  If pAnimTim(cyc)>20 Then pAnim(cyc)=0 : pAnimTim(cyc)=0 : pReady(cyc)=1 : pState(cyc)=0
	 EndIf
	 ;////////////////// FLYING AND LANDING ///////////////////////////////////
	 ;initial jump
	 If pAnim(cyc)=10
	  pReady(cyc)=0 : pExcusedWorld(cyc)=1 : pInside(cyc)=0
	  If pAnimTim(cyc)=1 
	   Animate p(cyc),3,1,8,1 : pY#(cyc)=pY#(cyc)+10 : pFlyY#(cyc)=3+(pRunUp#(cyc)/10) : pFlyZ#(cyc)=1.1
	   If KeyDown(20) Then PlaySound sExplode : pFlyY#(cyc)=10
	   If pYA#(cyc)=0 Then pDir(cyc)=0
	   If pYA#(cyc)=180 Then pDir(cyc)=1
	   pScoreItem(cyc)=0 : pOldHealth(cyc)=pHealth(cyc)
	  EndIf
	  If pRunUp#(cyc)>0 Then pZ#(cyc)=pZ#(cyc)+pRunUp#(cyc)
	  If pAnimTim(cyc)=>5 
	   pFlyY#(cyc)=pFlyY#(cyc)-0.05
	   If pFlyY#(cyc)<1 Then pFlyY#(cyc)=1
	   pY#(cyc)=pY#(cyc)+pFlyY#(cyc) : pZ#(cyc)=pZ#(cyc)+pFlyZ#(cyc)
	   If mRoType(pJump(cyc))=0
	    If cLeft(cyc)=1 Then pYA#(cyc)=pYA#(cyc)+(mYRotate#(pJump(cyc))/2)
	    If cRight(cyc)=1 Then pYA#(cyc)=pYA#(cyc)-(mYRotate#(pJump(cyc))/2)
	   Else
	    If cLeft(cyc)=1 Then pZA#(cyc)=pZA#(cyc)+(mYRotate#(pJump(cyc))/2)
	    If cRight(cyc)=1 Then pZA#(cyc)=pZA#(cyc)-(mYRotate#(pJump(cyc))/2)
	   EndIf
	   If cUp(cyc)=1 Then pXA#(cyc)=pXA#(cyc)+(mXRotate#(pJump(cyc))/2)
	   If cDown(cyc)=1 Then pXA#(cyc)=pXA#(cyc)-(mXRotate#(pJump(cyc))/2)
	  EndIf
	  If pAnimTim(cyc)=>13
	   pAnim(cyc)=11 : pAnimTim(cyc)=0
	   pXRotate#(cyc)=Rnd(mXRotate#(pJump(cyc))-2,mXRotate#(pJump(cyc))+0.5)
	   pYRotate#(cyc)=Rnd(mYRotate#(pJump(cyc))-2,mYRotate#(pJump(cyc))+0.5)
	   If pHealth(cyc)=<optInjury Then pXRotate#(cyc)=mXRotate#(pJump(cyc))-2 : pYRotate#(cyc)=mYRotate#(pJump(cyc))-2
	   If pJump(cyc)=2 Then pYRotate#(cyc)=pXRotate#(cyc)
	  EndIf
	 EndIf
	 ;fly
	 If pAnim(cyc)=11
	  pReady(cyc)=0 : pExcusedWorld(cyc)=1 : pState(cyc)=20
	  If pFlyY#(cyc)>-6 Then pFlyY#(cyc)=pFlyY#(cyc)-0.4 Else pFlyY#(cyc)=pFlyY#(cyc)-0.1
	  If KeyDown(25) And keytim=0 ;pause in mid air
	   keytim=10 : pRunUp#(cyc)=0
	   If halt=1 Then halt=0 Else halt=1
	  EndIf 
	  If halt=1 Then pFlyY#(cyc)=0 : pFlyZ#(cyc)=0
	  pY#(cyc)=pY#(cyc)+pFlyY#(cyc) : pZ#(cyc)=pZ#(cyc)+pFlyZ#(cyc)
	  pZ#(cyc)=pZ#(cyc)+pRunUp#(cyc)
	  If mRoType(pJump(cyc))=0
	   If cLeft(cyc)=1 Then pYA#(cyc)=pYA#(cyc)+pYRotate#(cyc)
	   If cRight(cyc)=1 Then pYA#(cyc)=pYA#(cyc)-pYRotate#(cyc)
	  Else
	   If cLeft(cyc)=1 Then pZA#(cyc)=pZA#(cyc)+pYRotate#(cyc)
	   If cRight(cyc)=1 Then pZA#(cyc)=pZA#(cyc)-pYRotate#(cyc)
	  EndIf
	  If cUp(cyc)=1 Then pXA#(cyc)=pXA#(cyc)+pXRotate#(cyc)
	  If cDown(cyc)=1 Then pXA#(cyc)=pXA#(cyc)-pXRotate#(cyc)
	  Crash(cyc)
	  If pY#(cyc)=<lGround# Then pAnim(cyc)=12 : pAnimTim(cyc)=0 : pY#(cyc)=lGround#+3 : GetMove(cyc) : Land(cyc)
	  If pY#(cyc)=<lPlatform# And pZ#(cyc)<lEdge# Then pAnim(cyc)=12 : pAnimTim(cyc)=0 : pInside(cyc)=1 : pY#(cyc)=lPlatform#+3 : GetMove(cyc) : Land(cyc)
	 EndIf
	 ;dead
	 If pAnim(cyc)=12
	  pReady(cyc)=0 : pExcusedWorld(cyc)=1 : pState(cyc)=4
	  If pLanded(cyc)=1 And pXA#(cyc)=facedownA# And cyc=player Then pState(cyc)=5
	  If pLanded(cyc)=1 And pXA#(cyc)=faceupA# And cyc=player Then pState(cyc)=6
	  If matchstate=2 And cyc=>winner And cyc=<winner+1 And game=2 ;celebrations
	   If pXA#(cyc)=facedownA# Then pState(cyc)=5
	   If pXA#(cyc)=faceupA# Then pState(cyc)=6
	  EndIf
	  If game=3 And challenge=4 Then pState(cyc)=4
	  If pAnimTim(cyc)=0 And pScoreItem(cyc)>0 ;lying on an item?
	   raised=0
	   For v=1 To no_items
	    If pX#(cyc)<iX#(v)+iDimX#(iType(v)) And pX#(cyc)>iX#(v)-iDimX#(iType(v)) And pZ#(cyc)<iZ#(v)+iDimZ#(iType(v)) And pZ#(cyc)>iZ#(v)-iDimZ#(iType(v)) And pY#(cyc)=>iY#(v) And pY#(cyc)<iY#(v)+iDimY#(iType(v))
		 pY#(cyc)=pY#(cyc)+5 : raised=1
		 Exit
	    EndIf
	   Next
	   For v=1 To no_humans
	    If pX#(cyc)<pX#(v)+(HumanX#*2) And pX#(cyc)>pX#(v)-(HumanX#*2) And pZ#(cyc)<pZ#(v)+HumanZ# And pZ#(cyc)>pZ#(v)-HumanZ# And pY#(cyc)=>pY#(v) And pY#(cyc)<pY#(v)+10 And cyc<>v And raised=0
		 pY#(cyc)=pY#(cyc)+5 : raised=1
		 Exit
	    EndIf
	   Next
	  EndIf
	  If pAnimTim(cyc)=2 And cyc=player Then pY#(cyc)=pY#(cyc)+5
	  If pAnimTim(cyc)=5 And cyc=player Then pY#(cyc)=pY#(cyc)-5
	  If pY#(cyc)<lGround#+3 Then pY#(cyc)=lGround#+3
	  ;If cyc<>player And pBase(cyc)=0 And pY#(cyc)>lGround#+3 And pY#(cyc)<lGround#+10 Then pFalling(cyc)=1
	  ;trigger stand up or hotseat shift
	  If pAnimTim(cyc)>50
	   If cJump1(cyc)=1 Or cJump2(cyc)=1 Or cJump3(cyc)=1 Or cTurn(cyc)=1 
	    If guysleft=1 Then pSeated(cyc)=1
	    If pSeated(cyc)=1 And pHealth(cyc)>0 And matchstate=1 
	      pAnim(cyc)=13 : pAnimTim(cyc)=0 : GetMarque(0)
	    Else
	      If optHotseat=1 And guysleft>0 Then Hotseat(cyc)
	      If optHotseat=2 And guysleft>0 And pScoreMove(cyc)=0 Then Hotseat(cyc)
	      If optHotseat=3 And guysleft>0 And pHealth(cyc)=0 Then Hotseat(cyc) 
	    EndIf
	    If game<>3 And guysleft=0 And matchstate=1 Then WinMatch()
	    If matchstate=1 And game=3 And fulfilled=1 Then won=1 : WinMatch()
	    If matchstate=1 And game=3 And pHealth(1)=0 And fulfilled=0 Then won=0 : WinMatch()
	   EndIf ;if pressed button
	  EndIf ;if anim tim allows
	 EndIf
	 ;getup
	 If pAnim(cyc)=13
	  pReady(cyc)=0 : pExcusedWorld(cyc)=0
	  If pInside(cyc)=1 Then pY#(cyc)=lPlatform# Else pY#(cyc)=lGround#
	  If pXA#(cyc)=270 Then pYA#(cyc)=pYA#(cyc)+180
	  pXA#(cyc)=0 : pZA#(cyc)=0
	  If pAnimTim(cyc)=0 Then Animate p(cyc),3,0.6,11,1
	  If pAnimTim(cyc)=5 Then PlaySound sShuffle
	  If pAnimTim(cyc)>50 Then pAnim(cyc)=0 : pReady(cyc)=1 : pState(cyc)=0 : pRunUp#(cyc)=0
	  For count=1 To no_items ;reset crashers
	   iCrashed(count)=0
	  Next
	  For count=1 To no_humans
	   pCrashed(count)=0
	  Next
	 EndIf
	 ;crushed
	 If pAnim(cyc)=14
	  pReady(cyc)=0 : pExcusedWorld(cyc)=0 : pState(cyc)=999
	  If pAnimTim(cyc)=0 
	   If pXA#(cyc)=270 Then Animate p(cyc),3,0.6,22,1
	   If pXA#(cyc)=90 Then Animate p(cyc),3,0.6,23,1
	  EndIf
	  If pAnimTim(cyc)>23 Then pAnim(cyc)=12 : pAnimTim(cyc)=6
	 EndIf
	 ;////////////////// ITEM INTERACTION ///////////////////////////////////
	 ;carry item
	 If pAnim(cyc)=20
	  pReady(cyc)=0 : pExcusedWorld(cyc)=0 : pState(cyc)=7
	  If cLeft(cyc)=1 Then pX#(cyc)=pX#(cyc)-1 : iX#(pCarrying(cyc))=iX#(pCarrying(cyc))-1 : pState(cyc)=8
	  If cRight(cyc)=1 Then pX#(cyc)=pX#(cyc)+1 : iX#(pCarrying(cyc))=iX#(pCarrying(cyc))+1 : pState(cyc)=8
	  If cUp(cyc)=1 Then pZ#(cyc)=pZ#(cyc)+1 : iZ#(pCarrying(cyc))=iZ#(pCarrying(cyc))+1 : pState(cyc)=8
	  If cDown(cyc)=1 Then pZ#(cyc)=pZ#(cyc)-1 : iZ#(pCarrying(cyc))=iZ#(pCarrying(cyc))-1 : pState(cyc)=8
	  If iRider(pCarrying(cyc))>0 Then iX#(iRider(pCarrying(cyc)))=iX#(pCarrying(cyc)) : iZ#(iRider(pCarrying(cyc)))=iZ#(pCarrying(cyc))
	  If iHumanRider(pCarrying(cyc))>0 Then pX#(iHumanRider(pCarrying(cyc)))=iX#(pCarrying(cyc)) : pZ#(iHumanRider(pCarrying(cyc)))=iZ#(pCarrying(cyc))
	  iY#(pCarrying(cyc))=pY#(cyc)
	  If iState(pCarrying(cyc))=0 And iRider(pCarrying(cyc))=0 And iHumanRider(pCarrying(cyc))=0 Then iY#(pCarrying(cyc))=pY#(cyc)+iGoodY#(iType(pCarrying(cyc)))
	  If iState(pCarrying(cyc))=1 Then iY#(pCarrying(cyc))=pY#(cyc)+iBrokenY#(iType(pCarrying(cyc)))
	  If cTurn(cyc)=1 And pAnimTim(cyc)>20 Then Drop(cyc) : keytim=20
	  If pX#(cyc)-iX#(pCarrying(cyc))<iOrigX#(pCarrying(cyc))-1 Or pX#(cyc)-iX#(pCarrying(cyc))>iOrigX#(pCarrying(cyc))+1 Or pZ#(cyc)-iZ#(pCarrying(cyc))<iOrigZ#(pCarrying(cyc))-1 Or pZ#(cyc)-iZ#(pCarrying(cyc))>iOrigZ#(pCarrying(cyc))+1
	   Drop(cyc)
	  EndIf
	  If iBurning(pCarrying(cyc))=1 And pAnimTim(cyc)>5 Then PlaySound sBurn : PlaySound sPain(1) : Drop(cyc)
	  If cCombo(cyc)=1 And iState(pCarrying(cyc))=1 And pAnimTim(cyc)>20 Then pAnim(cyc)=25 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pState(cyc)=99
	  If cLeft(cyc)=1 Or cRight(cyc)=1 Or cUp(cyc)=1 Or cDown(cyc)=1 Then pStepTim(cyc)=pStepTim(cyc)+1
	 EndIf
	 ;carry player as item
	 If pAnim(cyc)=21
	  pReady(cyc)=0 : pExcusedWorld(cyc)=0 : pState(cyc)=7
	  If cLeft(cyc)=1 Then pX#(cyc)=pX#(cyc)-1 : pX#(pCarrying(cyc))=pX#(pCarrying(cyc))-1 : pState(cyc)=8
	  If cRight(cyc)=1 Then pX#(cyc)=pX#(cyc)+1 : pX#(pCarrying(cyc))=pX#(pCarrying(cyc))+1 : pState(cyc)=8
	  If cUp(cyc)=1 Then pZ#(cyc)=pZ#(cyc)+1 : pZ#(pCarrying(cyc))=pZ#(pCarrying(cyc))+1 : pState(cyc)=8
	  If cDown(cyc)=1 Then pZ#(cyc)=pZ#(cyc)-1 : pZ#(pCarrying(cyc))=pZ#(pCarrying(cyc))-1 : pState(cyc)=8
	  If pState(pCarrying(cyc))=0 Then pY#(pCarrying(cyc))=pY#(cyc) : pAnim(pCarrying(cyc))=22
	  If pState(pCarrying(cyc))=4 Then pY#(pCarrying(cyc))=pY#(cyc)+18 : pAnim(pCarrying(cyc))=12
	  If cTurn(cyc)=1 And pAnimTim(cyc)>20 Then DropPlayer(cyc) : keytim=20
	  If pX#(cyc)-pX#(pCarrying(cyc))<pOrigX#(pCarrying(cyc))-1 Or pX#(cyc)-pX#(pCarrying(cyc))>pOrigX#(pCarrying(cyc))+1 Or pZ#(cyc)-pZ#(pCarrying(cyc))<pOrigZ#(pCarrying(cyc))-1 Or pZ#(cyc)-pZ#(pCarrying(cyc))>pOrigZ#(pCarrying(cyc))+1
	   DropPlayer(cyc)
	  EndIf
	  If cCombo(cyc)=1 And pAnimTim(cyc)>20 And pState(pCarrying(cyc))=4 And pHealth(pCarrying(cyc))>0
	   pAnim(pCarrying(cyc))=13 : pAnimTim(pCarrying(cyc))=0
	   pCarrying(cyc)=0 : pAnim(cyc)=29 : pAnimTim(cyc)=0
	  EndIf
	  ;If pBurning(pCarrying(cyc))=1 And pAnimTim(cyc)>5 Then PlaySound sBurn : PlaySound sPain(3) : Drop(cyc)
	  If cLeft(cyc)=1 Or cRight(cyc)=1 Or cUp(cyc)=1 Or cDown(cyc)=1 Then pStepTim(cyc)=pStepTim(cyc)+1
	 EndIf
	 ;player carried as item
	 If pAnim(cyc)=22
	  pReady(cyc)=0 : pExcusedWorld(cyc)=1 : pState(cyc)=11
	 EndIf
	 ;pick up item
	 If pAnim(cyc)=23
	  pReady(cyc)=0 : pExcusedWorld(cyc)=0 : pState(cyc)=999
	  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1,25,5
	  If pAnimTim(cyc)=9
	   If iState(pCarrying(cyc))=1 Or iBlockable(iType(pCarrying(cyc)))=0
	     iA#(pCarrying(cyc))=pYA#(cyc)
	     If iType(pCarrying(cyc))=6 Then MoveEntity p(cyc),0,0,5 Else MoveEntity p(cyc),0,0,11
	     iX#(pCarrying(cyc))=EntityX(p(cyc)) : iZ#(pCarrying(cyc))=EntityZ(p(cyc))
	   EndIf
	   iOrigX#(pCarrying(cyc))=pX#(cyc)-iX#(pCarrying(cyc)) : iOrigZ#(pCarrying(cyc))=pZ#(cyc)-iZ#(pCarrying(cyc))
	  EndIf
	  If pAnimTim(cyc)>8 Then iY#(pCarrying(cyc))=iY#(pCarrying(cyc))+1
	  If iY#(pCarrying(cyc))>pY#(cyc)+iBrokenY#(iType(pCarrying(cyc))) And iState(pCarrying(cyc))=1 Then iY#(pCarrying(cyc))=pY#(cyc)+iBrokenY#(iType(pCarrying(cyc)))
	  If iY#(pCarrying(cyc))>pY#(cyc)+iGoodY#(iType(pCarrying(cyc))) And iGoodY#(iType(pCarrying(cyc)))=>5 And iState(pCarrying(cyc))=0 Then iY#(pCarrying(cyc))=pY#(cyc)+iGoodY#(iType(pCarrying(cyc)))
	  If pAnimTim(cyc)>18 Then pAnim(cyc)=20 : pAnimTim(cyc)=0
	 EndIf
	 ;pick up player
	 If pAnim(cyc)=24
	  pReady(cyc)=0 : pExcusedWorld(cyc)=0 : pState(cyc)=999
	  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1,25,5
	  If pAnimTim(cyc)=9
	   MoveEntity p(cyc),0,0,7 : pYA#(pCarrying(cyc))=pYA#(cyc)-90
	   pX#(pCarrying(cyc))=EntityX(p(cyc)) : pZ#(pCarrying(cyc))=EntityZ(p(cyc)) : pZA#(pCarrying(cyc))=0
	   pOrigX#(pCarrying(cyc))=pX#(cyc)-pX#(pCarrying(cyc)) : pOrigZ#(pCarrying(cyc))=pZ#(cyc)-pZ#(pCarrying(cyc))
	  EndIf
	  If pAnimTim(cyc)>8 Then pY#(pCarrying(cyc))=pY#(pCarrying(cyc))+1
	  If pY#(pCarrying(cyc))>pY#(cyc)+18 Then pY#(pCarrying(cyc))=pY#(cyc)+18
	  If pAnimTim(cyc)>18 Then pAnim(cyc)=21 : pAnimTim(cyc)=0
	 EndIf
	 ;fix item
	 If pAnim(cyc)=25
	  iY#(pCarrying(cyc))=pY#(cyc) : iA#(pCarrying(cyc))=0
	  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1,25,5 
	  If pAnimTim(cyc)=3 Then Animate i(pCarrying(cyc)),3,-1
	  If pAnimTim(cyc)=9 
	   PlaySound iSound(iType(pCarrying(cyc)))
	   If iType(pCarrying(cyc))=7 Then EntityTexture FindChild(i(pCarrying(cyc)),"Glass"),tGlass
	   If iType(pCarrying(cyc))=8 
        For count=1 To CountChildren(i(pCarrying(cyc)))
         EntityTexture GetChild(i(pCarrying(cyc)),count),tGlass
        Next
       EndIf
       If iType(pCarrying(cyc))=9
	    EntityTexture FindChild(i(pCarrying(cyc)),"Table01"),tGlass
        EntityTexture FindChild(i(pCarrying(cyc)),"Table02"),tGlass
       EndIf
	  EndIf
	  If pAnimTim(cyc)=13 Then ForceOut(cyc,pCarrying(cyc))
	  If pAnimTim(cyc)>13 Then iState(pCarrying(cyc))=0 : Drop(cyc)
	  If pAnimTim(cyc)>16 Then pAnim(cyc)=0 : pAnimTim(cyc)=0 : pReady(cyc)=1 : pState(cyc)=0
	 EndIf
	 ;stack item
	 If pAnim(cyc)=26
	  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1,16,10
	  If pAnimTim(cyc)=2 Then PlaySound sShuffle
	  If pAnimTim(cyc)>11 Then pAnim(cyc)=0 : pAnimTim(cyc)=0 : pReady(cyc)=1 : pState(cyc)=0
	 EndIf
	 ;set fire
	 If pAnim(cyc)=27
	  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1,25,5 
	  If pAnimTim(cyc)=9
	   ;find items
	   For v=1 To no_items
        If pX#(cyc)<iX#(v)+(iDimX#(iType(v))+3) And pX#(cyc)>iX#(v)-(iDimX#(iType(v))+3) And pZ#(cyc)<iZ#(v)+(iDimZ#(iType(v))+3) And pZ#(cyc)>iZ#(v)-(iDimZ#(iType(v))+3) And pY#(cyc)=>iY#(v) And pY#(cyc)<iY#(v)+iDimY#(iType(v)) And iBurning(v)=0 And iFlammable(iType(v))=1
	     PlaySound sBurn
	     LoopSound sFire : chFire(v)=PlaySound(sFire)
	     For count=1 To CountChildren(i(v))
	      randy=Rnd(1,2)
          EntityTexture GetChild(i(v),count),tBurn(randy)
         Next
         iBurning(v)=1
         Exit
	    EndIf
       Next
       ;find player
	   For v=1 To no_humans
        If pX#(cyc)<pX#(v)+(HumanX#+3) And pX#(cyc)>pX#(v)-(HumanX#+3) And pZ#(cyc)<pZ#(v)+(HumanZ#+3) And pZ#(cyc)>pZ#(v)-(HumanZ#+3) And pY#(v)=>pY#(cyc) And pY#(v)<pY#(cyc)+HumanY# And v<>cyc And pBurning(v)=0 And pAnim(v)<>13
	     PlaySound sBurn : PlaySound sPain(4)
	     LoopSound sFire : chHumanFire(v)=PlaySound(sFire)
	     For limber=0 To 18
          randy=Rnd(1,2)
	      EntityTexture limb(v,limber),tBurn(randy),0,2
	      EntityColor limb(v,limber),255,255,255
         Next
         pBurning(v)=1
         Exit
	    EndIf
       Next
	  EndIf
	  If pAnimTim(cyc)>16 Then pAnim(cyc)=0 : pAnimTim(cyc)=0 : pReady(cyc)=1 : pState(cyc)=0
	 EndIf
	 ;drop delay
	 If pAnim(cyc)=29
	  pState(cyc)=0
	  If pAnimTim(cyc)=1 Then PlaySound sShuffle
	  If pAnimTim(cyc)>5 Then pAnim(cyc)=0 : pAnimTim(cyc)=0 : pReady(cyc)=1 : pState(cyc)=0
	 EndIf
	 ;////////////////// CLIMBING ///////////////////////////////////
	 ;climb surface
	 If pAnim(cyc)=30
	  pReady(cyc)=0 : pExcusedWorld(cyc)=1 : pState(cyc)=9 : pYA#(cyc)=180
	  If cLeft(cyc)=1 Then pX#(cyc)=pX#(cyc)-1 : pState(cyc)=10
	  If cRight(cyc)=1 Then pX#(cyc)=pX#(cyc)+1 : pState(cyc)=10
	  If cUp(cyc)=1 Then pY#(cyc)=pY#(cyc)-1 : pState(cyc)=10
	  If cDown(cyc)=1 Then pY#(cyc)=pY#(cyc)+1 : pState(cyc)=10
	  If pX#(cyc)<lPlatLeft#+5 Then pX#(cyc)=lPlatLeft#+5 
	  If pX#(cyc)>lPlatRight#-5 Then pX#(cyc)=lPlatRight#-5 
	  If cUp(cyc)=1 And pY#(cyc)=<lGround#+2 Then pZ#(cyc)=pZ#(cyc)+2 : pAnim(cyc)=0 : pAnimTim(cyc)=0 : pReady(cyc)=1 : pState(cyc)=99 : PlaySound sStep2
	  If cDown(cyc)=1 And pY#(cyc)=>lPlatform#-35 Then pAnim(cyc)=31 : pAnimTim(cyc)=0 : pReady(cyc)=0 : pState(cyc)=99
	  GetJump(cyc)
	  If cLeft(cyc)=1 Or cRight(cyc)=1 Or cUp(cyc)=1 Or cDown(cyc)=1 Then pStepTim(cyc)=pStepTim(cyc)+Rnd(0,1)
	 EndIf
	 ;climb up from climbing
	 If pAnim(cyc)=31
	  pReady(cyc)=0 : pExcusedWorld(cyc)=1
	  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1,5,5
	  If pAnimTim(cyc)=>18 And pAnimTim(cyc)=<45 Then MoveEntity p(cyc),0,0,0.4
	  If pAnimTim(cyc)=>5 And pAnimTim(cyc)=<20 Then pY#(cyc)=pY#(cyc)+2.15
	  If pY#(cyc)>lPlatform#-7 And pAnimTim(cyc)=<13 Then pY#(cyc)=lPlatform#-7
	  If pY#(cyc)>lPlatform# Then pY#(cyc)=lPlatform# 
	  pX#(cyc)=EntityX(p(cyc)) : pZ#(cyc)=EntityZ(p(cyc))
	  If pAnimTim(cyc)=>55 Then pAnim(cyc)=0 : pReady(cyc)=1 : pState(cyc)=0 : pInside(cyc)=1 : PlaySound sStep1
	  If pAnimTim(cyc)=40 Then PlaySound sShuffle
	 EndIf
	 ;climb down into climbing
	 If pAnim(cyc)=32
	  pReady(cyc)=0 : pExcusedWorld(cyc)=1
	  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1,4,5
	  If pAnimTim(cyc)=>2 And pAnimTim(cyc)=<6 Then MoveEntity p(cyc),0,0,-1.0
	  If pAnimTim(cyc)=>5 And pAnimTim(cyc)=<35 Then pY#(cyc)=pY#(cyc)-1.15
	  pX#(cyc)=EntityX(p(cyc)) : pZ#(cyc)=EntityZ(p(cyc))
	  If pY#(cyc)=<lGround#+2 Then pZ#(cyc)=pZ#(cyc)+2 : pAnim(cyc)=0 : pAnimTim(cyc)=0 : pReady(cyc)=1 : pState(cyc)=99 : pInside(cyc)=0
	  If pAnimTim(cyc)=>35 Then pAnim(cyc)=30 : pReady(cyc)=0 : pState(cyc)=999 : pInside(cyc)=0
	  If pAnimTim(cyc)=20 Then PlaySound sShuffle
	 EndIf
	 ;climb out of ring
	 If pAnim(cyc)=41
	  pReady(cyc)=0 : pExcusedWorld(cyc)=1
	  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1,4,5
	  If pAnimTim(cyc)=>10 And pAnimTim(cyc)=<28 Then MoveEntity p(cyc),0,0,1.5
	  If pAnimTim(cyc)=>20 And pAnimTim(cyc)=<35 Then pY#(cyc)=pY#(cyc)-1.5
	  pX#(cyc)=EntityX(p(cyc)) : pZ#(cyc)=EntityZ(p(cyc))
	  If pAnimTim(cyc)=>35 Then pAnim(cyc)=0 : pReady(cyc)=1 : pState(cyc)=0 : pInside(cyc)=0 : PlaySound sStep2
	  If pAnimTim(cyc)=20 Then PlaySound sShuffle
	 EndIf
	 ;climb into ring
	 If pAnim(cyc)=42
	  pReady(cyc)=0 : pExcusedWorld(cyc)=1
	  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1,5,5
	  If pAnimTim(cyc)=>18 And pAnimTim(cyc)=<45 Then MoveEntity p(cyc),0,0,1.1
	  If pAnimTim(cyc)=>5 And pAnimTim(cyc)=<20 Then pY#(cyc)=pY#(cyc)+1.5
	  pX#(cyc)=EntityX(p(cyc)) : pZ#(cyc)=EntityZ(p(cyc))
	  If pAnimTim(cyc)=>55 Then pAnim(cyc)=0 : pReady(cyc)=1 : pState(cyc)=0 : pInside(cyc)=1 : PlaySound sStep1
	  If pAnimTim(cyc)=20 Then PlaySound sShuffle
	 EndIf
	 ;climb up left turnbuckle
	 If pAnim(cyc)=43
	  pReady(cyc)=0 : pExcusedWorld(cyc)=1
	  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1,6,5
	  If pAnimTim(cyc)=>5 And pAnimTim(cyc)=<20 Then MoveEntity p(cyc),0,0,0.12
	  If pAnimTim(cyc)=>5 And pAnimTim(cyc)=<20 Then pY#(cyc)=pY#(cyc)+1
	  pX#(cyc)=EntityX(p(cyc)) : pZ#(cyc)=EntityZ(p(cyc))
	  If pAnimTim(cyc)=>25
	   pState(cyc)=3 : pYA#(cyc)=45 : pRunUp#(cyc)=Rnd(0.0,0.3)
	   If cTurn(cyc)=1 And pAnimTim(cyc)>35 Then pYA#(cyc)=pYA#(cyc)+180
	   Cruise(cyc,10,46,56,0.5)
	   If cDown(cyc)=1 And pAnimTim(cyc)>35 Then pAnim(cyc)=44 : pAnimTim(cyc)=0 : pState(cyc)=999
	   If pAnimTim(cyc)>35 Then GetJump(cyc)
	  EndIf
	  If pAnimTim(cyc)=10 Then PlaySound sShuffle
	 EndIf
	 ;climb off left turnbuckle
	 If pAnim(cyc)=44
	  pReady(cyc)=0 : pExcusedWorld(cyc)=1 : pYA#(cyc)=45
	  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1,6,5
	  If pAnimTim(cyc)=>0 And pAnimTim(cyc)=<20 Then MoveEntity p(cyc),0,0,-0.7
	  If pAnimTim(cyc)=>5 And pAnimTim(cyc)=<20 Then pY#(cyc)=pY#(cyc)-1
	  pX#(cyc)=EntityX(p(cyc)) : pZ#(cyc)=EntityZ(p(cyc))
	  If pAnimTim(cyc)=>25 Then pAnim(cyc)=0 : pReady(cyc)=1 : pState(cyc)=0
	  If pAnimTim(cyc)=10 Then PlaySound sShuffle
	 EndIf
	 ;climb up right turnbuckle
	 If pAnim(cyc)=45
	  pReady(cyc)=0 : pExcusedWorld(cyc)=1
	  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1,6,5
	  If pAnimTim(cyc)=>5 And pAnimTim(cyc)=<20 Then MoveEntity p(cyc),0,0,0.12
	  If pAnimTim(cyc)=>5 And pAnimTim(cyc)=<20 Then pY#(cyc)=pY#(cyc)+1
	  pX#(cyc)=EntityX(p(cyc)) : pZ#(cyc)=EntityZ(p(cyc))
	  If pAnimTim(cyc)=>25
	   pState(cyc)=3 : pRunUp#(cyc)=Rnd(0.0,0.3)
	   If pAnimTim(cyc)>40
	    If cTurn(cyc)=1 Then pYA#(cyc)=225 Else pYA#(cyc)=45
	   Else
	    If pYA#(cyc)<405 And pYA#(cyc)<>45 Then pYA#(cyc)=pYA#(cyc)+5
	    If pYA#(cyc)=>405 Then pYA#(cyc)=45
	   EndIf
	   Cruise(cyc,127,46,56,0.5)
	   If cDown(cyc)=1 And pAnimTim(cyc)>40 Then pAnim(cyc)=46 : pAnimTim(cyc)=0 : pState(cyc)=999
	   If pAnimTim(cyc)>40 Then GetJump(cyc)
	  EndIf
	  If pAnimTim(cyc)=10 Then PlaySound sShuffle
	 EndIf
	 ;climb off right turnbuckle
	 If pAnim(cyc)=46
	  pReady(cyc)=0 : pExcusedWorld(cyc)=1 : pYA#(cyc)=315
	  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1,6,5
	  If pAnimTim(cyc)=>0 And pAnimTim(cyc)=<20 Then MoveEntity p(cyc),0,0,-0.7
	  If pAnimTim(cyc)=>5 And pAnimTim(cyc)=<20 Then pY#(cyc)=pY#(cyc)-1
	  pX#(cyc)=EntityX(p(cyc)) : pZ#(cyc)=EntityZ(p(cyc))
	  If pAnimTim(cyc)=>25 Then pAnim(cyc)=0 : pReady(cyc)=1 : pState(cyc)=0
	  If pAnimTim(cyc)=10 Then PlaySound sShuffle
	 EndIf
	 pAnimTim(cyc)=pAnimTim(cyc)+1
	 
	 ;////////////////// STATE TRIGGERS ///////////////////////////////////
	 If pState(cyc)<>pOldState(cyc)
		If pState(cyc)=0 
		 If pHealth(cyc)>optInjury Then Animate p(cyc),1,0.4,1,10 ;stood
		 If pHealth(cyc)=<optInjury Then Animate p(cyc),1,0.4,20,10 ;stood (hurt)
		EndIf
 		If pState(cyc)=1 
         If pHealth(cyc)>optInjury Then Animate p(cyc),1,2.5,2,5 ;run
         If pHealth(cyc)=<optInjury Then Animate p(cyc),1,2.2,21,5 ;run (hurt)
		EndIf
        If pState(cyc)=2 
         If pHealth(cyc)>optInjury Then Animate p(cyc),1,2.2,3,5 ;walk
         If pHealth(cyc)=<optInjury Then Animate p(cyc),1,2.2,21,5 ;walk (hurt)
        EndIf
        If pState(cyc)=3 Then Animate p(cyc),1,0.5,7,20 ;perch
        If pState(cyc)=4 Then Animate p(cyc),1,0.3,10,20 ;dead
        If pState(cyc)=5 Then Animate p(cyc),1,0.3,12,20 ;landed face down
        If pState(cyc)=6 Then Animate p(cyc),1,0.3,13,20 ;landed face up
        If pState(cyc)=7 Then Animate p(cyc),1,0.5,14,10 ;hold item
 		If pState(cyc)=8 Then Animate p(cyc),1,2,15,5 ;drag item
        If pState(cyc)=9 Then Animate p(cyc),1,0.5,16,10 ;hang
        If pState(cyc)=10 Then Animate p(cyc),1,2,17,5 ;climb
        If pState(cyc)=11 Then Animate p(cyc),1,0.6,24,10 ;carried
        If pState(cyc)=20 ;fly
         If pJump(cyc)=pJump1(cyc) Then Animate p(cyc),1,1,9,5
         If pJump(cyc)=pJump2(cyc) Then Animate p(cyc),1,1,18,5
         If pJump(cyc)=pJump3(cyc) Then Animate p(cyc),1,1,19,5 
        EndIf
        ;promo gestures
        If pState(cyc)=30 Then Animate p(cyc),1,0.2,14,10 ;wide hands looking down
        If pState(cyc)=31 Then Animate p(cyc),1,0.3,26,10 ;slight pointing
        If pState(cyc)=32 Then Animate p(cyc),1,0.2,27,10 ;worried
        If pState(cyc)=33 Then Animate p(cyc),1,0.2,28,10 ;hands on hips
        If pState(cyc)=34 Then Animate p(cyc),1,0.4,29,10 ;looking
 		pOldState(cyc)=pState(cyc)
	 EndIf
	
End Function