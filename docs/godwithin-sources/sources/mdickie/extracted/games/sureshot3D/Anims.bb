;//////////////////////////////////////////////////////////////////////////////
;---------------------------- SURE SHOT: ANIMATIONS ---------------------------
;//////////////////////////////////////////////////////////////////////////////

;///////////////// HUMAN INPUT & ARTIFICIAL INTELLIGENCE ///////////////////////
Function GetInput(cyc)
 ;HUMAN TRIGGERS
 cFire(cyc)=0 : cRope(cyc)=0 : cBomb(cyc)=0 
 ;p1 fire
 If MouseDown(1) Or KeyDown(42) Then cFire(1)=1 
 ;p2 fire
 If MouseDown(2) Or KeyDown(54) Then cFire(2)=1 
 ;rope fiddling
 If KeyDown(29) Then cRope(1)=1 ;p1 pull
 If KeyDown(157) Then cRope(2)=1 ;p2 pull
 If KeyDown(57) Then cBomb(1)=1 : cBomb(2)=1 ;explode!
 ;explosion cheat!
 If KeyDown(15) And keytim=0
  Explosion(Rnd(wStageX#-150,wStageX#+150),wGround#+5,Rnd(wStageZ#-100,wStageZ#+100))
  keytim=10
 EndIf
 ;-------- ARTIFICIAL INTELLIGENCE ---------------
 If pType(cyc)>0
  ;MOVEMENT DESTINATIONS
  randy=Rnd(1,700)
  If pAnim(cyc)=>30 And pAnim(cyc)=<35 Then randy=Rnd(0,2000)
  ;favour attack if near
  If pAnim(cyc)<10 And pZ#(cyc)>wStageZ#-10 And pZ#(cyc)<wStageZ#+10 And optStance>0 
   If pX#(cyc)<pX#(1)+35 And pAnim(1)<>21 And pAnim(1)<>22 Then randy=1
   If pX#(cyc)>pX#(2)-35 And pAnim(2)<>21 And pAnim(2)<>22 Then randy=2
  EndIf
  ;favour player if hostage
  If randy=99 And pAnim(cyc)<>40 And (pType(cyc)=4 Or pType(cyc)=>9) Then randy=0
  ;void if game over
  If gamState<>1 Then randy=999
  ;find player!
  If randy=<2 And pZ#(cyc)>wStageZ#-20 And pZ#(cyc)<wStageZ#+20 And (optStance>0 Or pType(cyc)=>9)
   If pX#(cyc)=<wStageX# Then nearest=1 Else nearest=2
   pTX#(cyc)=pX#(nearest) : pTZ#(cyc)=pZ#(nearest)
   pSatisfied(cyc)=0 : pNowhere(cyc)=0 
  EndIf
  ;wander
  If randy=3 Or randy=4 Or randy=5 Or pNowhere(cyc)>10 
   pTX#(cyc)=Rnd(wStageX#-100,wStageX#+100)
   pTZ#(cyc)=Rnd(wStageZ#-100,wStageZ#+100)
   If randy=3 Then pTZ#(cyc)=Rnd(wStageZ#-20,wStageZ#+20)
   pSatisfied(cyc)=0 : pNowhere(cyc)=0
  EndIf
  ;contemplate
  If (randy=6 Or randy=7) And pZ#(cyc)>wStageZ#-50 And pAnim(cyc)<10 
   pTA#(cyc)=Rnd(0,360)
   pTX#(cyc)=pX#(cyc) : pTZ#(cyc)=pZ#(cyc)
   pSatisfied(cyc)=1
  EndIf
  ;stop pursuing dead player!
  If pTX#(cyc)=pX#(1) And pAnim(1)=21 Then pSatisfied(cyc)=1
  If pTX#(cyc)=pX#(2) And pAnim(2)=21 Then pSatisfied(cyc)=1
  ;update target angle
  If pSatisfied(cyc)=0
   PositionEntity dummy,pTX#(cyc),pY#(cyc),pTZ#(cyc)
   PointEntity p(cyc),dummy
   pTA#(cyc)=CleanAngle#(EntityYaw(p(cyc))) 
   RotateEntity p(cyc),0,pA#(cyc),0 
  EndIf
  ;ATTACKING RANGE
  If pZ#(cyc)>wStageZ#-5 And pZ#(cyc)<wStageZ#+5 And pAnim(cyc)=<10 And (optStance>0 Or pType(cyc)=>9)
   PositionEntity dummy,pX#(cyc),pY#(cyc),pZ#(cyc)
   RotateEntity dummy,0,pA#(cyc),0
   For count=1 To eRange(pType(cyc))
    MoveEntity dummy,0,0,5
    For v=1 To 2 
     If EntityX(dummy)>pX#(v)-5 And EntityX(dummy)<pX#(v)+5 And EntityZ(dummy)>pZ#(v)-5 And EntityZ(dummy)<pZ#(v)+5 And pAnim(v)<>21 And pAnim(v)<>22
      If pType(cyc)=<8 Then cFire(cyc)=1 ;enemy
      If pType(cyc)=>9 Then pAnim(cyc)=40 : pAnimTim(cyc)=0 ;hostage
     EndIf
    Next
   Next
  EndIf
 EndIf
 ;-------------- TRANSLATE INPUT ------------------------
 ;PLAYER ACTIONS
 If pType(cyc)=0 And gamState=1
  ;fire!
  If pAnim(cyc)=0 And cFire(cyc)=1 Then ChangeAnim(cyc,10) : pFireTim(cyc)=0
  ;rope fiddling
  If pAnim(cyc)=0 And optRope>0 And ropeState>0
   If cRope(cyc)=1 Then ChangeAnim(cyc,11) ;pull
   If cBomb(cyc)=1 Then ChangeAnim(cyc,12) ;explode!
  EndIf
 EndIf
 ;CPU ACTIONS
 If pType(cyc)>0
  ;movement
  If pAnim(cyc)<10 And pAnim(cyc)<>1 And pOut(cyc)=1
   If pSatisfied(cyc)=0 Or pA#(cyc)<>pTA#(cyc) Then ChangeAnim(cyc,1)
  EndIf
  ;crawling
  If pAnim(cyc)=31 And pOut(cyc)=1
   If pSatisfied(cyc)=0 Or pA#(cyc)<>pTA#(cyc) Then ChangeAnim(cyc,33)
  EndIf
  ;fire!
  If pAnim(cyc)<10 And cFire(cyc)=1 And eRange(pType(cyc))>0
   ChangeAnim(cyc,10) : pFireTim(cyc)=0
  EndIf
 EndIf
End Function

;//////////////////////// PLAYER ANIMATIONS ////////////////////////////////
Function PlayerAnims(cyc)
  ;RESTING STATES
  ;rest
  If pAnim(cyc)=0
   If pAnimTim(cyc)=0 And pHealth(cyc)>5 Then Animate p(cyc),1,Rnd(0.1,0.3),pSeq(cyc,3),10
   If pAnimTim(cyc)=0 And pHealth(cyc)=<5 Then Animate p(cyc),1,Rnd(0.1,0.3),pSeq(cyc,7),10
  EndIf
  ;assume lying position
  If pAnim(cyc)=1 And optStance=0
   If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.5,pSeq(cyc,2),10
   If pAnimTim(cyc)=13 Then ProduceSound(sFall,8000,0.3)
   If pAnimTim(cyc)>30 
    ChangeAnim(cyc,0) : gamState=1
    If pTag(cyc)>0 Then ShowEntity pTag(cyc)
   EndIf
  EndIf
  ;assume squatting position
  If pAnim(cyc)=1 And optStance=1
   If pAnimTim(cyc)=0 Then Animate p(cyc),3,1,pSeq(cyc,2),10
   If pAnimTim(cyc)>20
    ChangeAnim(cyc,0) : gamState=1
    If pTag(cyc)>0 Then ShowEntity pTag(cyc)
   EndIf
  EndIf
  ;opening gesture
  If pAnim(cyc)=2
   If pAnimTim(cyc)=0 Then Animate p(cyc),1,Rnd(0.3,0.5),pSeq(cyc,10),10
   If pAnimTim(cyc)>100 And optStance=<1 Then ChangeAnim(cyc,1)
   If pAnimTim(cyc)>100 And optStance=2 
    ChangeAnim(cyc,0) : gamState=1
    If pTag(cyc)>0 Then ShowEntity pTag(cyc)
   EndIf
  EndIf
  ;celebration
  If pAnim(cyc)=3
   If pAnimTim(cyc)=0 Then Animate p(cyc),1,Rnd(0.6,0.8),pSeq(cyc,9),10
  EndIf
  ;failure
  If pAnim(cyc)=4
   If pAnimTim(cyc)=0 Then Animate p(cyc),1,Rnd(0.1,0.3),pSeq(cyc,7),10
  EndIf
  ;ACTION STATES
  ;fire
  If pAnim(cyc)=10
   If pAnimTim(cyc)=0 Then Animate p(cyc),1,Rnd(1.2,1.5),pSeq(cyc,4),5
   pFireTim(cyc)=pFireTim(cyc)+1
   If pFireTim(cyc)>5
    If optBullets=1 Then PlaySound sShot(3) Else PlaySound sShot(Rnd(1,2))
    pFireTim(cyc)=2 : FireBullet(cyc)
   EndIf
   If pAnimTim(cyc)>7 And cFire(cyc)=0 Then ChangeAnim(cyc,0)
  EndIf
  ;rope fiddle
  If pAnim(cyc)=11
   If pAnimTim(cyc)=0 Then Animate p(cyc),1,Rnd(1.0,2.0),pSeq(cyc,8),5
   If pAnimTim(cyc)>5 And ropeState>0
    ropeState=2
    If ropeX#>pX#(cyc) Then ropeX#=ropeX#-2
    If ropeX#<pX#(cyc) Then ropeX#=ropeX#+2 
   EndIf
   If pAnimTim(cyc)>5 And cRope(cyc)=0 Then ChangeAnim(cyc,0)
  EndIf
  ;rope explode
  If pAnim(cyc)=12
   If pAnimTim(cyc)=0 Then Animate p(cyc),1,Rnd(1.0,2.0),pSeq(cyc,8),5
   If pAnimTim(cyc)>5 And ropeState>0 
    If optRope=1 Then Explosion(ropeX#,ropeY#+5,ropeZ#) ;explosion
    If optRope=2 ;electricity
     PlaySound sElectric
     For count=1 To 6
      EntityTexture FindChild(rope,"Rope0"+count),tCableB
      EntityAlpha FindChild(rope,"Rope0"+count),0.8
      EntityFX FindChild(rope,"Rope0"+count),1
     Next
     ScaleEntity rope,1.6,2,2
    EndIf
    ropeState=0 : ropeTim=0
   EndIf
   If pAnimTim(cyc)>15 Then ChangeAnim(cyc,0)
  EndIf
  ;PAIN STATES
  ;hurt
  If pAnim(cyc)=20
   If pAnimTim(cyc)=0 Then Animate p(cyc),3,Rnd(1.0,2.0),pSeq(cyc,5),2
   If pAnimTim(cyc)=1 Then ProduceSound(sPain(Rnd(1,2)),22050,0)
   randy=Rnd(0,300)
   If (randy=0 And cFire(cyc)=1) Or pAnimTim(cyc)=>25 Then ChangeAnim(cyc,0)
  EndIf
  ;low death
  If (pAnim(cyc)=21 Or pAnim(cyc)=22) And optStance=<1
   If pAnimTim(cyc)=0 Then Animate p(cyc),3,2,pSeq(cyc,6),2
   If pAnimTim(cyc)=1 Then ProduceSound(sPain(3),22050,0)
   If pAnimTim(cyc)=15 Then HideEntity pShadow(cyc)
   If pAnimTim(cyc)=5 And pTag(cyc)>0 Then HideEntity pTag(cyc)
   If pAnimTim(cyc)=20 Then ProduceSound(sFall,8000,0)
   If pAnimTim(cyc)>20 Then gamState=3
  EndIf
  ;standing death
  If (pAnim(cyc)=21 Or pAnim(cyc)=22) And optStance=2
   If pAnimTim(cyc)=0 Then Animate p(cyc),3,2.5,pSeq(cyc,6),2
   If pAnimTim(cyc)=1 Then ProduceSound(sPain(3),22050,0)
   If pAnimTim(cyc)>3 And pAnimTim(cyc)<30
    MoveEntity p(cyc),0,0,-0.75
    If pAnim(cyc)=22 Then MoveEntity p(cyc),0,0,-0.5
    pX#(cyc)=EntityX(p(cyc)) : pZ#(cyc)=EntityZ(p(cyc))
   EndIf  
   If pAnimTim(cyc)=20 Then ProduceSound(sFall,8000,0)
   If pAnimTim(cyc)=5 And pTag(cyc)>0 Then HideEntity pTag(cyc)
   If pAnimTim(cyc)>20 Then gamState=3
  EndIf
  ;INCREMENT
  pAnimTim(cyc)=pAnimTim(cyc)+1
End Function

;///////////////////// ENEMY ANIMATIONS ///////////////////////////////
Function EnemyAnims(cyc)
  ;STANDING STATES
  ;rest
  If pAnim(cyc)=0
   If pAnimTim(cyc)=0 Then Animate p(cyc),1,Rnd(0.1,0.3),pSeq(cyc,51),10
   If pAnimTim(cyc)=50 Then Animate p(cyc),1,Rnd(0.2,0.6),pSeq(cyc,59),10
   If pAnimTim(cyc)=>5 Then RiskEvade(cyc)
  EndIf
  ;movement
  If pAnim(cyc)=1
   speeder#=eSpeed#(pType(cyc))+(eSpeed#(pType(cyc))/3)
   If pAnimTim(cyc)=0 Then Animate p(cyc),1,speeder#,pSeq(cyc,52),5
   If pA#(cyc)<>pTA#(cyc) ;turn
    pA#(cyc)=pA#(cyc)+ReachAngle#(pA#(cyc),pTA#(cyc),10)
    If pA#(cyc)>pTA#(cyc)-15 And pA#(cyc)<pTA#(cyc)+15 Then pA#(cyc)=pTA#(cyc)
   EndIf
   If pSatisfied(cyc)=0 ;advance
    MoveEntity p(cyc),0,0,eSpeed#(pType(cyc))
    pX#(cyc)=EntityX(p(cyc)) : pZ#(cyc)=EntityZ(p(cyc))
    ranger#=eSpeed#(pType(cyc))+0.5
    If pX#(cyc)>pTX#(cyc)-ranger# And pX#(cyc)<pTX#(cyc)+ranger# And pZ#(cyc)>pTZ#(cyc)-ranger# And pZ#(cyc)<pTZ#(cyc)+ranger#
     pSatisfied(cyc)=1
    EndIf
   EndIf
   If pAnimTim(cyc)>5 And pSatisfied(cyc)=1 And pA#(cyc)=pTA#(cyc) Then ChangeAnim(cyc,0)
   If pAnimTim(cyc)=>5 Then RiskEvade(cyc)
   pStepTim(cyc)=pStepTim(cyc)+1
   If pStepTim(cyc)>30-(eSpeed#(pType(cyc))*10)
    ProduceSound(sStep,8000,Rnd(0.1,0.3)) : pStepTim(cyc)=0
   EndIf
  EndIf
  ;ACTION STATES
  ;fire
  If pAnim(cyc)=10 And pType(cyc)=<5
   If pAnimTim(cyc)=0 Then Animate p(cyc),1,Rnd(1.2,1.5),pSeq(cyc,55),5
   pFireTim(cyc)=pFireTim(cyc)+1
   If pFireTim(cyc)>10
    PlaySound sShot(Rnd(1,2)) : pFireTim(cyc)=0
    For v=1 To 2
     ranger#=40
     If pX#(cyc)<pX#(v)+ranger# And pX#(cyc)>pX#(v)-ranger# And pZ#(cyc)<pZ#(v)+ranger# And pZ#(cyc)>pZ#(v)-ranger#
      PlaySound sImpact(Rnd(1,3)) : PlaySound sBleed(Rnd(1,3))
      If v=1 Then ImpactEffect(pX#(v)+5,pY#(v)+21,pZ#(v),pA#(cyc))
      If v=2 Then ImpactEffect(pX#(v)-5,pY#(v)+21,pZ#(v),pA#(cyc))
      If (pAnim(v)<>20 And pAnim(v)<>21) Or (pAnim(v)=20 And pAnimTim(v)>15) Then pAnim(v)=20 : pAnimTim(v)=0
      randy=Rnd(0,2)
      If randy=0 And cFire(v)=1 Then pAnim(v)=0 : pAnimTim(v)=0
      pHealth(v)=pHealth(v)-1
      If pHealth(v)=<0 And pAnim(v)<>21 Then pAnim(v)=21 : pAnimTim(v)=0
     EndIf
    Next
   EndIf
   If pAnimTim(cyc)>5 And cFire(cyc)=0 Then ChangeAnim(cyc,0)
  EndIf
  ;attack
  If pAnim(cyc)=10 And pType(cyc)=>6
   If pAnimTim(cyc)=0 Then Animate p(cyc),1,2,pSeq(cyc,55),5
   If pAnimTim(cyc)=5 Then ProduceSound(sSwing,22050,0.5)
   If pAnimTim(cyc)=12
    For v=1 To 2
     ranger#=40
     If pX#(cyc)<pX#(v)+ranger# And pX#(cyc)>pX#(v)-ranger# And pZ#(cyc)<pZ#(v)+ranger# And pZ#(cyc)>pZ#(v)-ranger#
      PlaySound sImpact(Rnd(1,3)) : PlaySound sBleed(Rnd(1,3))
      If v=1 Then ImpactEffect(pX#(v)+5,pY#(v)+21,pZ#(v),pA#(cyc))
      If v=2 Then ImpactEffect(pX#(v)-5,pY#(v)+21,pZ#(v),pA#(cyc))
      If (pAnim(v)<>20 And pAnim(v)<>21) Or (pAnim(v)=20 And pAnimTim(v)>15) Then pAnim(v)=20 : pAnimTim(v)=0
      randy=Rnd(0,2)
      If randy=0 And cFire(v)=1 Then pAnim(v)=0 : pAnimTim(v)=0
      pHealth(v)=pHealth(v)-1
      If pHealth(v)=<0 And pAnim(v)<>21 Then pAnim(v)=21 : pAnimTim(v)=0
     EndIf
    Next
   EndIf
   If pAnimTim(cyc)=>25 Then ChangeAnim(cyc,0)
  EndIf
  ;PAIN STATES
  ;hurt
  If pAnim(cyc)=20
   If pAnimTim(cyc)=0 Then Animate p(cyc),3,Rnd(1.0,2.0),pSeq(cyc,53),2
   If pAnimTim(cyc)=1 Then ProduceSound(sPain(Rnd(1,2)),22050,0)
   If pAnimTim(cyc)>3 And pAnimTim(cyc)<15
    MoveEntity p(cyc),0,0,-0.3
    pX#(cyc)=EntityX(p(cyc)) : pZ#(cyc)=EntityZ(p(cyc))
    If pX#(cyc)<pX#(1)+20 Then pX#(cyc)=pX#(cyc)+0.5
    If pX#(cyc)>pX#(2)-20 Then pX#(cyc)=pX#(cyc)-0.5
   EndIf
   randy=Rnd(0,300)
   If (randy=0 And pAnimTim(cyc)=>5) Or pAnimTim(cyc)=>30 Then ChangeAnim(cyc,0)
   RiskEvade(cyc)
  EndIf
  ;death
  If pAnim(cyc)=21 Or pAnim(cyc)=22
   If pAnimTim(cyc)=0 Then Animate p(cyc),3,2.5,pSeq(cyc,54),2
   If pAnimTim(cyc)=1 Then ProduceSound(sPain(3),22050,0)
   If pAnimTim(cyc)>3 And pAnimTim(cyc)<30
    MoveEntity p(cyc),0,0,-0.6
    If pAnim(cyc)=22 Then MoveEntity p(cyc),0,0,-0.75
    pX#(cyc)=EntityX(p(cyc)) : pZ#(cyc)=EntityZ(p(cyc))
   EndIf  
   If pAnimTim(cyc)=20 
    ProduceSound(sFall,8000,Rnd(0.6,1.1))
    If pType(cyc)=5 ;officer effect!
     For v=1 To no_plays
      If pType(v)=>1 And pType(v)=<8 Then pTX#(v)=pX#(cyc) : pTZ#(v)=pZ#(cyc) : pSatisfied(v)=0
     Next
    EndIf
    If pType(cyc)=8 ;bomber!
     Explosion(pX#(cyc),wGround#+5,pZ#(cyc))
     HideEntity FindChild(p(cyc),"Bomb01")
     HideEntity FindChild(p(cyc),"Bomb02")
    EndIf
   EndIf
   If pAnimTim(cyc)>250 And optBury=1 Then pY#(cyc)=pY#(cyc)-0.1
   If pAnimTim(cyc)>325 And pOut(cyc)=1
    HideEntity p(cyc) : HideEntity pShadow(cyc)
    If pType(cyc)=>9 And optTags=1 Then HideEntity pTag(cyc)
    pOut(cyc)=0
   EndIf
   If pType(cyc)=>9 And pAnimTim(cyc)>20 Then gamState=3 ;fail hostages
  EndIf
  ;EVADING STATES
  ;get down
  If pAnim(cyc)=30
   If pAnimTim(cyc)=0 Then Animate p(cyc),3,2,pSeq(cyc,56),5
   If pAnimTim(cyc)=15 Then ProduceSound(sFall,8000,Rnd(0.2,0.7))
   If pAnimTim(cyc)=>22 Then ChangeAnim(cyc,31)
  EndIf
  ;stay down
  If pAnim(cyc)=31
   If pAnimTim(cyc)=0 Then Animate p(cyc),1,Rnd(0.2,0.4),pSeq(cyc,57),5
   randy=Rnd(0,200)
   If randy=0 And pAnimTim(cyc)=>5 Then ChangeAnim(cyc,32)
  EndIf
  ;get up
  If pAnim(cyc)=32
   If pAnimTim(cyc)=0 Then Animate p(cyc),3,-2,pSeq(cyc,56),5
   If pAnimTim(cyc)=5 Then ProduceSound(sStep,8000,0.4)
   If pAnimTim(cyc)=10 Then ProduceSound(sShuffle,22050,0)
   If pAnimTim(cyc)=>22 Then ChangeAnim(cyc,0)
  EndIf
  ;crawl
  If pAnim(cyc)=33
   speeder#=eSpeed#(pType(cyc))+(eSpeed#(pType(cyc))/3)
   If pAnimTim(cyc)=0 Then Animate p(cyc),1,speeder#/2,pSeq(cyc,58),5
   If pA#(cyc)<>pTA#(cyc) ;turn
    pA#(cyc)=pA#(cyc)+ReachAngle#(pA#(cyc),pTA#(cyc),1)
    If pA#(cyc)>pTA#(cyc)-5 And pA#(cyc)<pTA#(cyc)+5 Then pA#(cyc)=pTA#(cyc)
   EndIf
   If pSatisfied(cyc)=0 ;advance
    MoveEntity p(cyc),0,0,eSpeed#(pType(cyc))/6
    pX#(cyc)=EntityX(p(cyc)) : pZ#(cyc)=EntityZ(p(cyc))
    ranger#=eSpeed#(pType(cyc))
    If pX#(cyc)>pTX#(cyc)-ranger# And pX#(cyc)<pTX#(cyc)+ranger# And pZ#(cyc)>pTZ#(cyc)-ranger# And pZ#(cyc)<pTZ#(cyc)+ranger#
     pSatisfied(cyc)=1
    EndIf
   EndIf
   If pAnimTim(cyc)>5 And pSatisfied(cyc)=1 And pA#(cyc)=pTA#(cyc) Then ChangeAnim(cyc,31)
   randy=Rnd(0,200)
   If pZ#(cyc)>wStageZ#-6 And pZ#(cyc)<wStageZ#+6 
    If pX#(cyc)<pX#(1)+30 Or pX#(cyc)>pX#(2)-30 Then randy=0
   EndIf
   If randy=0 And pAnimTim(cyc)=>5 Then ChangeAnim(cyc,32)
   pStepTim(cyc)=pStepTim(cyc)+1
   If pStepTim(cyc)>40-(eSpeed#(pType(cyc))*10)
    ProduceSound(sShuffle,22050,Rnd(0.1,0.3)) : pStepTim(cyc)=0
   EndIf
  EndIf
  ;HOSTAGE STATES
  ;rescued!
  If pAnim(cyc)=40
   If pAnimTim(cyc)=0 Then Animate p(cyc),1,0.5,pSeq(cyc,60),10
   If pAnimTim(cyc)=150 Then Animate p(cyc),1,0.2,pSeq(cyc,61),10
   If pAnimTim(cyc)=0 ;look at saviour
    ProduceSound(sSwing,22050,0.3)
    If pX#(cyc)<wStageX# Then pX#(cyc)=pX#(1)-15 : saviour=1
    If pX#(cyc)>wStageX# Then pX#(cyc)=pX#(2)+15 : saviour=2
    PositionEntity p(cyc),pX#(cyc),pY#(cyc),pZ#(cyc)
    PointEntity p(cyc),p(saviour)
    pA#(cyc)=EntityYaw(p(cyc))
    If pHealth(saviour)<20 Then pHealth(saviour)=pHealth(saviour)+1
   EndIf
   If pAnimTim(cyc)>325 And pOut(cyc)=1 ;remove
    HideEntity p(cyc) : HideEntity pShadow(cyc)
    If optTags=1 Then HideEntity pTag(cyc)
    pOut(cyc)=0
   EndIf
  EndIf
  ;INCREMENT
  pAnimTim(cyc)=pAnimTim(cyc)+1
End Function

;//////////////// ENFORCE BLOCKS/LIMITS //////////////////
Function EnforceBlocks(cyc)
 If pType(cyc)>0 And pOut(cyc)=1 And pAnim(cyc)<>40
  ;enemy bumping
  For v=1 To no_plays
   ranger#=10
   If pOldX#(cyc)<pX#(v)+ranger# And pOldX#(cyc)>pX#(v)-ranger# And pOldZ#(cyc)<pZ#(v)+ranger# And pOldZ#(cyc)>pZ#(v)-ranger# And cyc<>v
   	trapped=1
   Else
	If pX#(cyc)<pX#(v)+ranger# And pX#(cyc)>pX#(v)-ranger# And pZ#(cyc)<pZ#(v)+ranger# And pZ#(cyc)>pZ#(v)-ranger# And cyc<>v And pOut(v)=1
     If pOldX#(cyc)<pX#(v)+ranger# And pOldX#(cyc)>pX#(v)-ranger# Then pZ#(cyc)=pOldZ#(cyc)
     If pOldZ#(cyc)<pZ#(v)+ranger# And pOldZ#(cyc)>pZ#(v)-ranger# Then pX#(cyc)=pOldX#(cyc)
     pNowhere(cyc)=pNowhere(cyc)+1
	EndIf
   EndIf
  Next
  ;world limits
  If pType(cyc)=<5 Then ranger#=25 Else ranger#=15
  If optStance=2 And (optStage=4 Or optStage=9 Or optStage=25) Then ranger#=35
  If optStance=0 And optStage=9 Then ranger#=40
  If optStance=2 And optStage=14 Then ranger#=40 
  If optStance=0 And optStage=14 Then ranger#=45 
  If optStage=12
   If optStance=0 Then ranger#=45 Else ranger#=40
  EndIf
  If pX#(cyc)<pX#(1)+ranger# Then pX#(cyc)=pX#(1)+ranger# : pNowhere(cyc)=pNowhere(cyc)+1
  If pX#(cyc)>pX#(2)-ranger# Then pX#(cyc)=pX#(2)-ranger# : pNowhere(cyc)=pNowhere(cyc)+1
  If pZ#(cyc)>wNorth# Then pZ#(cyc)=wNorth# : pNowhere(cyc)=pNowhere(cyc)+1
  If pZ#(cyc)<wSouth# Then pZ#(cyc)=wSouth# : pNowhere(cyc)=pNowhere(cyc)+1
  ;special limits
  If optStage=26 And pZ#(cyc)<80 Then pZ#(cyc)=80 : pNowhere(cyc)=pNowhere(cyc)+1
  If optStage=27 And pZ#(cyc)<-120 Then pZ#(cyc)=-120 : pNowhere(cyc)=pNowhere(cyc)+1
  If optStage=28 And pZ#(cyc)<-100 Then pZ#(cyc)=-100 : pNowhere(cyc)=pNowhere(cyc)+1 
 EndIf
End Function

;///////////////// BULLET LIFE CYCLES ///////////////////////
Function BulletCycle()
 For cyc=1 To no_bullets
  ;ACTIVE
  If bulletState(cyc)=1
   ;travel
   For flyer=1 To 7
    MoveEntity bullet(cyc),0,0,2
    bulletX#(cyc)=EntityX(bullet(cyc))
 	bulletY#(cyc)=EntityY(bullet(cyc))
 	bulletZ#(cyc)=EntityZ(bullet(cyc)) 
    PositionEntity bullet(cyc),bulletX#(cyc),bulletY#(cyc),bulletZ#(cyc)
    ;ricochet
    For v=1 To no_bullets
     randy=Rnd(0,4)
     If randy=0 And cyc<>v And bulletX#(cyc)>bulletX#(v)-1 And bulletX#(cyc)<bulletX#(v)+1 And bulletState(cyc)=1 And bulletState(v)=1 
      ProduceSound(sRicochet,22050,0) : bulletState(cyc)=0 : bulletState(v)=0
      ImpactEffect(bulletX#(cyc),bulletY#(cyc),bulletZ#(cyc),EntityYaw(bullet(cyc)))
      If optBullets=3 Then Explosion(bulletX#(cyc),bulletY#(cyc),bulletZ#(cyc)) 
     EndIf
    Next
    ;hit player
    For v=1 To no_plays
     If v=<2 And optStance=0 Then ranger#=12 Else ranger#=6
     If AttackViable(v) And bulletX#(cyc)>pX#(v)-ranger# And bulletX#(cyc)<pX#(v)+ranger# And bulletZ#(cyc)>pZ#(v)-6 And bulletZ#(cyc)<pZ#(v)+6 And bulletState(cyc)=1
      If optBullets<>2 Then PlaySound sImpact(Rnd(1,3))
      PlaySound sBleed(Rnd(1,3))
      ImpactEffect(bulletX#(cyc),bulletY#(cyc),bulletZ#(cyc),EntityYaw(bullet(cyc)))
      If optBullets=3 And pType(v)>0 Then Explosion(bulletX#(cyc),bulletY#(cyc),bulletZ#(cyc)) 
      bulletState(cyc)=0
      If (pAnim(v)<>20 And pAnim(v)<>21) Or (pAnim(v)=20 And pAnimTim(v)>15) Then pAnim(v)=20 : pAnimTim(v)=0
      pHealth(v)=pHealth(v)-1
      If pHealth(v)=<0 And pAnim(v)<>21 Then pAnim(v)=21 : pAnimTim(v)=0
     EndIf
    Next
    ;hit intro logos
    If screen=0 And bulletX#(cyc)>wStageX#-20 And bulletX#(cyc)<wStageX#+20 And bulletState(cyc)=1
     If (gotim>100 And gotim<200) Or (gotim>300 And gotim<400) Or gotim>500
      PlaySound sImpact(Rnd(1,3))
      ImpactEffect(bulletX#(cyc),bulletY#(cyc),bulletZ#(cyc)-1,EntityYaw(bullet(cyc)))
      bulletState(cyc)=0
     EndIf
    EndIf
   Next
   ;expire
   bulletTim(cyc)=bulletTim(cyc)+1
   If bulletTim(cyc)>1000 Then bulletState(cyc)=0
  EndIf
  ;REMOVE
  If bulletState(cyc)=0 Then HideEntity bullet(cyc)
 Next
End Function

;////////////// EXPLOSION LIFE CYCLES //////////////////////
Function ExplosionCycle()
 For cyc=1 To no_explodes
  ;IMPACT EXPLOSIONS
  If exType(cyc)=0 And exState(cyc)=1
   ;ignite
   exTim(cyc)=exTim(cyc)+1
   If exTim(cyc)=1 Then Animate ex(cyc),3,2,0,0
   MoveEntity ex(cyc),0,-0.25,0.6
   ;expire
   If exAlpha#(cyc)>0 Then exAlpha#(cyc)=exAlpha#(cyc)-0.07
   If exAlpha#(cyc)>0 Then EntityAlpha FindChild(ex(cyc),"Burst"),exAlpha#(cyc)
   If exAlpha#(cyc)=<0 Then exState(cyc)=0
  EndIf
  ;BOMB EXPLOSIONS
  If exType(cyc)=1 And exState(cyc)=1
   ;ignite
   exTim(cyc)=exTim(cyc)+1
   If exTim(cyc)=1 Then Animate ex(cyc),3,1.2,0,0
   ;expire
   If exAlpha#(cyc)>0 Then exAlpha#(cyc)=exAlpha#(cyc)-0.025
   If exAlpha#(cyc)>0 Then EntityAlpha FindChild(ex(cyc),"Burst"),exAlpha#(cyc)
   If exAlpha#(cyc)=<0 Then exState(cyc)=0
   ;damage
   If exTim(cyc)<20
    ranger#=30
    For v=1 To no_plays
     If pX#(v)<exX#(cyc)+ranger# And pX#(v)>exX#(cyc)-ranger# And pZ#(v)<exZ#(cyc)+ranger# And pZ#(v)>exZ#(cyc)-ranger# And pAnim(v)<>21 And pAnim(v)<>22 And pAnim(v)<>40 And pOut(v)=1
      PlaySound sBleed(Rnd(1,3))
      ;ImpactEffect(pX#(v),pY#(v)+18,pZ#(v),pA#(v))
      If pType(v)>0 Then pA#(v)=pA#(v)+Rnd(-90,90)
      pHealth(v)=0 : pAnim(v)=22 : pAnimTim(v)=0
     EndIf
    Next
   EndIf
  EndIf
  ;REMOVE
  If exState(cyc)=0 Then HideEntity ex(cyc)
 Next
End Function

;//////////////// ROPE LIFE CYCLE ///////////////////////
Function RopeCycle()
 ;BOMB ON A ROPE
 If optRope>0
  ;trigger states
  If ropeState<>ropeOldState
   If ropeState=0 Then HideEntity ropeBomb : Animate rope,1,10,2,0
   If ropeState=1 Then Animate rope,1,1,1,10
   If ropeState=2 Then Animate rope,1,Rnd(2.0,4.0),2,0
   ropeOldState=ropeState
  EndIf
  ;positioning
  If ropeState=2
   randy=Rnd(0,8)
   If randy=0 Then ProduceSound(sShuffle,22050,0)
   If randy=0 Then ropeY#=wGround#+Rnd(0.75,2.0)
   If randy=1 Then ropeZ#=wStageZ#+Rnd(-0.5,0.5)
   If randy=2 Then RotateEntity ropeBomb,Rnd(-5,5),Rnd(35,45),Rnd(-5,5)
  Else
   ropeY#=wGround#+1.0 : ropeZ#=wStageZ#
   RotateEntity ropeBomb,0,40,0
  EndIf 
  ;world limits
  If optStance=2 And (optStage=4 Or optStage=25) Then ranger#=25 Else ranger#=15
  If ropeX#<pX#(1)+ranger# Then ropeX#=pX#(1)+ranger# 
  If ropeX#>pX#(2)-ranger# Then ropeX#=pX#(2)-ranger#
  PositionEntity ropeBomb,ropeX#,ropeY#,ropeZ#
  ;electric shock!
  If optRope=2 And ropeState=0 And ropeTim=<20   
   For v=1 To no_plays
    If pZ#(v)>wStageZ#-10 And pZ#(v)<wStageZ#+10 And pType(v)>0 And pAnim(v)<>21 And pAnim(v)<>22 And pAnim(v)<>40
     PlaySound sBleed(Rnd(1,3)) : PlaySound sImpact(Rnd(1,3))
     ImpactEffect(pX#(v)-2,pY#(v)+10,pZ#(v),pA#(v))
     ImpactEffect(pX#(v),pY#(v)+5,pZ#(v),pA#(v))
     ImpactEffect(pX#(v)+2,pY#(v)+5,pZ#(v),pA#(v))
     pHealth(v)=0 : pA#(v)=pA#(v)+Rnd(-90,90)
     pAnim(v)=22 : pAnimTim(v)=0
    EndIf
   Next
  EndIf
  ;remove rope
  ropeTim=ropeTim+1
  If ropeState=0 And ropeTim=30 Then HideEntity rope
  ;reset
  If ropeState>0 Then ropeState=1
 EndIf
 ;LEARNING LINE
 If optLine>0
  highlight=0
  For v=1 To no_plays
   If pZ#(v)>wStageZ#-5 And pZ#(v)<wStageZ#+5 And pType(v)>0 And AttackViable(v)
    highlight=1
   EndIf
  Next
  If highlight=1 Then EntityAlpha wLine,0.25 Else EntityAlpha wLine,0.1
  If optLine=1 And optRope>0 And ropeState>0 Then EntityAlpha wLine,0
 EndIf
End Function

;--------------------------------------------------------------
;////////////////// UTILITY FUNCTIONS /////////////////////////
;--------------------------------------------------------------

;CHANGE ANIMATION
Function ChangeAnim(cyc,newAnim)
 pOldAnim(cyc)=pAnim(cyc)
 pAnim(cyc)=newAnim
 If pOldAnim(cyc)>newAnim Then pAnimTim(cyc)=-1 Else pAnimTim(cyc)=0
End Function

;CLEAN GIVEN ANGLE
Function CleanAngle#(angle#)
 Repeat
  If angle#<0 Then angle#=angle#+360
  If angle#>360 Then angle#=angle#-360
 Until angle#=>0 And angle#=<360
 Return angle#
End Function

;FIND BEST ANGLE ROUTE
Function ReachAngle#(sA#,tA#,speed#)
 If sA#<tA# Then value#=speed# Else value#=-speed#
 If sA#>270 And tA#<90 Then value#=speed#
 If sA#<90 And tA#>270 Then value#=-speed#
 Return value#
End Function

;ATTACK VIABLE?
Function AttackViable(cyc)
 viable=1
 ;death states
 If pAnim(cyc)=21 Or pAnim(cyc)=22
  If optStance=0 And pAnimTim(cyc)>25 Then viable=0
  If (optStance=1 Or pType(cyc)=0) And pAnimTim(cyc)>15 Then viable=0
  If optStance=2 And pAnimTim(cyc)>5 Then viable=0
 EndIf
 ;evading states
 If pAnim(cyc)=30 And pAnimTim(cyc)>10 Then viable=0
 If pAnim(cyc)=31 Then viable=0
 If pAnim(cyc)=32 And pAnimTim(cyc)<15 Then viable=0 
 If pAnim(cyc)=33 Then viable=0  
 If pAnim(cyc)=40 Then viable=0   
 If pOut(cyc)=0 Then viable=0
 Return viable
End Function

;COUNT ENEMIES
Function CountEnemies()
 value=0
 For v=1 To no_plays
  If (pAnim(v)=21 Or pAnim(v)=22) And pAnimTim(v)>20 Then dead=1 Else dead=0
  If pType(v)=>1 And pType(v)=<8 And dead=0 Then value=value+1
 Next
 Return value
End Function

;RISK EVADE
Function RiskEvade(cyc)
 randy=Rnd(0,eEvasion(pType(cyc)))
 If randy=0 And pOut(cyc)=1 And pZ#(cyc)>wStageZ#-20 And pZ#(cyc)<wStageZ#+20 And optStance>0 And gamState=1
  ChangeAnim(cyc,30)
 EndIf
End Function

;FIRE BULLET
Function FireBullet(cyc)
 ;find slot
 bulletCount=bulletCount+1
 If bulletCount>no_bullets Then bulletCount=1
 b=bulletCount
 ;initiate position
 PositionEntity bullet(b),pX#(cyc),pY#(cyc),pZ#(cyc)
 RotateEntity bullet(b),0,pA#(cyc),0 
 If optStance=0 Then MoveEntity bullet(b),2.5,5,15
 If optStance=1 Then MoveEntity bullet(b),2,18,15
 If optStance=2 Then MoveEntity bullet(b),2.75,30.25,15
 bulletX#(b)=EntityX(bullet(b))
 bulletY#(b)=EntityY(bullet(b))
 bulletZ#(b)=EntityZ(bullet(b)) 
 ;deliver
 ShowEntity bullet(b) 
 bulletState(b)=1
 bulletTim(b)=0
 ;novelty bullet!
 If optBullets=2 Then EntityColor bullet(b),Rnd(0,255),Rnd(0,255),Rnd(0,255) 
End Function

;PRODUCE EXPLOSION FROM BULLET
Function ImpactEffect(x#,y#,z#,a#)
 ;find slot
 exCount=exCount+1
 If exCount>no_explodes Then exCount=1
 ;locate
 exX#(exCount)=x#+Rnd(-1.0,1.0) 
 exY#(exCount)=y#+Rnd(-1.0,1.0)
 exZ#(exCount)=z#+Rnd(-1.0,1.0)
 PositionEntity ex(exCount),exX#(exCount),exY#(exCount),exZ#(exCount)
 RotateEntity ex(exCount),0,a#,0
 scaler#=Rnd(0.0075,0.0175)
 If screen=0 
  If (gotim>100 And gotim<200) Or (gotim>300 And gotim<400) Or gotim>500 Then scaler#=Rnd(0.02,0.03)
 EndIf
 ScaleEntity ex(exCount),scaler#,scaler#,scaler#
 ;deliver
 ShowEntity ex(exCount)
 exAlpha#(exCount)=Rnd(0.4,0.9)
 exType(exCount)=0
 exState(exCount)=1
 exTim(exCount)=0
 ;novelty bullet!
 If optBullets=2 Then EntityColor FindChild(ex(exCount),"Burst"),Rnd(0,255),Rnd(0,255),Rnd(0,255)
End Function

;PRODUCE EXPLOSION FROM *BOMB*
Function Explosion(x#,y#,z#)
 ;find slot
 exCount=exCount+1
 If exCount>no_explodes Then exCount=1
 ;locate
 exX#(exCount)=x# : exY#(exCount)=y# : exZ#(exCount)=z#
 PositionEntity ex(exCount),exX#(exCount),exY#(exCount),exZ#(exCount)
 RotateEntity ex(exCount),0,Rnd(0,360),0
 scaler#=0.11
 ScaleEntity ex(exCount),scaler#,scaler#,scaler#
 ;deliver
 PlaySound sExplode
 ShowEntity ex(exCount)
 exAlpha#(exCount)=0.8
 exType(exCount)=1 
 exState(exCount)=1
 exTim(exCount)=0
 ;negate paintball
 If optBullets=2 Then EntityColor FindChild(ex(exCount),"Burst"),255,255,255
End Function