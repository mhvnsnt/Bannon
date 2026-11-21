;//////////////////////////////////////////////////////////////////////////////
;-------------------------- JESUS PROJECT: ATTACKS ----------------------------
;//////////////////////////////////////////////////////////////////////////////

;-----------------------------------------------------------------
;////////////////////// ATTACK ANIMATIONS ////////////////////////
;-----------------------------------------------------------------
Function AttackAnims(cyc)
 ;STANDING ATTACKS
 If pAnim(cyc)=>60 And pAnim(cyc)=<63
  newAnim=-1 : move=pAnim(cyc)-59
  ;initiation
  If pAnimTim(cyc)=0
   factor#=50+PercentOf#(50,pAgility(cyc))
   If factor#<75 Then factor#=75
   pAnimSpeed#(cyc)=PercentOf#(attackSpeed#(move),factor#)
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,pAnim(cyc)),Float#(attackTransition(move))/pAnimSpeed#(cyc)
   pTravel#(cyc)=PercentOf#(attackTravel#(move),factor#)
   If pAnim(cyc)=63 Then pTravel#(cyc)=pSpeed#(cyc)*1.5
   pHurtDelay(cyc)=0 : pDelayAnim(cyc)=0
   pStagger#(cyc)=0 : pSting(cyc)=1
  EndIf
  ;travelling
  AttackMovement(cyc,attackMomentum(move))
  ;swing
  If pAnimTim(cyc)=Int(attackActive(move)/pAnimSpeed#(cyc))/2
   If move=<2 Then ProduceSound(p(cyc),sSwing,22000,0.2)
   If move=>3 Then ProduceSound(p(cyc),sSwing,20000,0.4)
  EndIf
  ;find impacts
  intact=1
  If pAnim(cyc)<>61 And pScar(cyc,20)=5 Then intact=0
  If pAnim(cyc)=61 And pScar(cyc,43)=5 Then intact=0 
  If intact=1 And pAnimTim(cyc)=>Int(attackActive(move)/pAnimSpeed#(cyc)) And pAnimTim(cyc)=<Int(attackExpire(move)/pAnimSpeed#(cyc)) And pSting(cyc)=1
   If pAnim(cyc)=61 Then weapon=0 Else weapon=1
   FindAttackImpacts(cyc,attackActive(move),attackImpact(move),attackExpire(move),attackRange#(move),attackHeight#(move),attackPower(move),weapon,move)
  EndIf
  ;risk injury
  If pAnimTim(cyc)=Int(attackExpire(move)/pAnimSpeed#(cyc)) And pSting(cyc)=0
   If pAnim(cyc)<>61 Then ScarLimb(cyc,Rnd(20,31),25)
   If pAnim(cyc)=61 Then limb=Rnd(1,2) Else limb=4
   RiskInjury(cyc,limb,100)
  EndIf
  ;aggravate injuries
  If pAnimTim(cyc)>Int(attackExpire(move)/pAnimSpeed#(cyc)) And pSting(cyc)=0
   randy=Rnd(0,25)
   If randy=0 And pAnim(cyc)<>61 And pInjured(cyc,1)>0 Then newAnim=111
   If randy=1 And pAnim(cyc)<>61 And pInjured(cyc,2)>0 Then newAnim=112
   If randy=2 And pAnim(cyc)=61 And pInjured(cyc,4)>0 Then newAnim=114 
   If pReaction(cyc)=>111 And pReaction(cyc)=<115 Then newAnim=pReaction(cyc) : pImmunity(cyc)=20 : pReaction(cyc)=0
  EndIf
  ;end
  If pHurtDelay(cyc)>0
   If pAnimTim(cyc)>Int(attackExpire(move)/pAnimSpeed#(cyc)) Then newAnim=pDelayAnim(cyc) : pHurtDelay(cyc)=0
  Else
   If pAnimTim(cyc)=>Int(attackLength(move)/pAnimSpeed#(cyc)) Then newAnim=0 
  EndIf 
  ;divert to weapon variations
  If pHolding(cyc)>0
   If pAnim(cyc)=60 Then newAnim=70
   If pAnim(cyc)=60 And weapHold(weapType(pHolding(cyc)))=1 Then newAnim=72
   If pAnim(cyc)=60 And weapHold(weapType(pHolding(cyc)))=2 Then newAnim=74
   If pAnim(cyc)=62 Then newAnim=71
   If pAnim(cyc)=62 And weapHold(weapType(pHolding(cyc)))=1 Then newAnim=73
   If pAnim(cyc)=62 And weapHold(weapType(pHolding(cyc)))=2 Then newAnim=75
  EndIf
  If newAnim=>0 Then ChangeAnim(cyc,newAnim) : pPensiveTim(cyc)=100
 EndIf
 ;STOMP ATTACK
 If pAnim(cyc)=64
  move=1
  ;initiation
  If pAnimTim(cyc)=0
   factor#=50+PercentOf#(50,pAgility(cyc))
   If factor#<75 Then factor#=75
   pAnimSpeed#(cyc)=PercentOf#(crushSpeed#(move),factor#)
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,pAnim(cyc)),crushTransition(move)/pAnimSpeed#(cyc)
   pTravel#(cyc)=PercentOf#(crushTravel#(move),factor#)
   pHurtDelay(cyc)=0 : pDelayAnim(cyc)=0
   pStagger#(cyc)=0 : pSting(cyc)=1
  EndIf
  ;travelling
  If pAnimTim(cyc)=Int(crushImpactLow(move)/pAnimSpeed#(cyc))/2 Then ProduceSound(p(cyc),sSwing,22000,0.2)
  pTravel#(cyc)=pTravel#(cyc)-(pTravel#(cyc)/Int(crushMomentum(move)/pAnimSpeed#(cyc)))
  If pSting(cyc)=0 Then pTravel#(cyc)=pTravel#(cyc)/2
  If pTravel#(cyc)<0 Then pTravel#(cyc)=0
  Advance(cyc,pA#(cyc),pTravel#(cyc))
  If pTravel#(cyc)>0.1 Then pStepTim#(cyc)=pStepTim#(cyc)+1
  ;find impacts
  intact=1
  If pScar(cyc,43)=5 Then intact=0 
  If intact=1 And pAnimTim(cyc)=Int(crushImpactHigh(move)/pAnimSpeed#(cyc)) Or pAnimTim(cyc)=Int(crushImpactLow(move)/pAnimSpeed#(cyc))
   range#=TranslateHeight#(cyc,crushRange#(move))
   ProjectDummy(cyc,0,0,range#)
   impactX#=EntityX(dummy) : impactZ#=EntityZ(dummy)
   For v=1 To no_plays
    impact=0
    If pAnimTim(cyc)=Int(crushImpactLow(move)/pAnimSpeed#(cyc)) And AttackViable(v)=>2 And AttackViable(v)=<3 Then impact=2
    If pAnimTim(cyc)=Int(crushImpactLow(move)/pAnimSpeed#(cyc)) And AttackViable(v)=>3 And AttackViable(v)=<4 Then impact=1
    If pControl(cyc)=0 And pFoc(cyc)>0 And v<>pFoc(cyc) Then impact=0
    If impact>0
     If cyc<>v And pY#(cyc)>pY#(v)-5 And pY#(cyc)<pY#(v)+5 And GettingUp(v)=0 And pSting(cyc)=1
      ScanBody(v)
      For scan=0 To 6
       If (ReachedCord(impactX#,impactZ#,pScanX#(v,scan),pScanZ#(v,scan),8) Or ReachedCord(pX#(cyc),pZ#(cyc),pScanX#(v,scan),pScanZ#(v,scan),range#)) And pSting(cyc)=1
        If charHealth(pChar(v))>0 Then ProduceSound(p(v),sPain(Rnd(1,8)),GetVoice(v),Rnd(0.25,1.0))
        ProduceSound(p(cyc),sBlock(Rnd(1,4)),22050,0)
        If impact=2 Then impactY#=pY#(cyc)+5 Else impactY#=pY#(cyc)+2
        impactX#=pLimbX#(cyc,44) : impactZ#=pLimbZ#(cyc,44) 
        ImpactSpurt(impactX#,impactY#,impactZ#,1,1)
        BloodSpurt(impactX#,impactY#,impactZ#,-1,FindBlood(v,impactX#,impactY#,impactZ#),0)
        ;ScarArea(v,impactX#,impactY#,impactZ#,10)
        ScarArea(v,0,0,0,10)
        If AttackViable(v)=<2 Then ChangeAnim(v,Rnd(102,105)) : pHurtTim(v)=5
        If AttackViable(v)=>3 Then GroundReaction(v) : pHurtTim(v)=5
        pain=PercentOf#(crushPower(move),pStrength(cyc))
        charHealth(pChar(v))=charHealth(pChar(v))-pain
        pDT(v)=pDT(v)-(pDT(v)/10)
        pFoc(cyc)=v : pFocBlock(cyc)=25 
        If pControl(cyc)>0 And charAngerTim(pChar(cyc),pChar(v))<25 Then charAngerTim(pChar(cyc),pChar(v))=25
        FindConsequences(cyc,v,1)
        If pChar(cyc)=charStar And pChar(v)=charJesus And gamStory=61 And gamPromo=0 Then TriggerPromo(134,cyc,v,0) 
        pSting(cyc)=0
       EndIf
      Next
     EndIf
    EndIf
   Next
  EndIf
  ;failed attempt
  If pAnimTim(cyc)=Int(crushImpactLow(move)/pAnimSpeed#(cyc))
   ProduceSound(p(cyc),sThud,22050,0.5)
   pStepTim#(cyc)=99
  EndIf
  ;end
  If pAnimTim(cyc)=>Int(crushLength(move)/pAnimSpeed#(cyc))
   anim=0
   randy=Rnd(0,5)
   If randy=0 And pInjured(cyc,4)>0 And pSting(cyc)=0 Then anim=114 
   ChangeAnim(cyc,anim) : pPensiveTim(cyc)=100
  EndIf 
  ;switch to weapon version
  If pHolding(cyc)>0
   If weapHold(weapType(pHolding(cyc)))<>2 Then ChangeAnim(cyc,77)
   If weapHold(weapType(pHolding(cyc)))=2 Then ChangeAnim(cyc,78)
  EndIf
 EndIf
 
 ;LOADED PUNCH
 If pAnim(cyc)=70
  newAnim=-1
  If pAnimTim(cyc)=0
   factor#=50+PercentOf#(50,pAgility(cyc))
   pAnimSpeed#(cyc)=PercentOf#(3.0,factor#)
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,70),15/pAnimSpeed#(cyc)
   factor#=50+PercentOf#(50,pAgility(cyc))
   pTravel#(cyc)=PercentOf#(0.5,factor#)
   pHurtDelay(cyc)=0 : pDelayAnim(cyc)=0
   pStagger#(cyc)=0 : pSting(cyc)=1
  EndIf
  AttackMovement(cyc,60)
  If pAnimTim(cyc)=Int(15/pAnimSpeed#(cyc)) Then ProduceSound(p(cyc),sSwing,21000,0.5)
  If pAnimTim(cyc)=>Int(24/pAnimSpeed#(cyc)) And pAnimTim(cyc)=<Int(45/pAnimSpeed#(cyc)) And pSting(cyc)=1
   FindAttackImpacts(cyc,25,30,45,15+weapSize#(weapType(pHolding(cyc))),28,25,1,1)
  EndIf
  If pSting(cyc)=0 And pAnimTim(cyc)=Int(45/pAnimSpeed#(cyc)) Then RiskInjury(cyc,Rnd(1,2),100)
  If pAnimTim(cyc)>Int(45/pAnimSpeed#(cyc)) And (pSting(cyc)=0 Or weapHold(weapType(pHolding(cyc)))=3) Then DropWeapon(cyc,500)
  If pAnimTim(cyc)>Int(45/pAnimSpeed#(cyc)) And pSting(cyc)=0
   randy=Rnd(0,25)
   If randy=0 And pInjured(cyc,1)>0 Then newAnim=111
   If randy=1 And pInjured(cyc,2)>0 Then newAnim=112
   If pReaction(cyc)=>111 And pReaction(cyc)=<115 Then newAnim=pReaction(cyc) : pImmunity(cyc)=20 : pReaction(cyc)=0
  EndIf
  If pHurtDelay(cyc)>0
   If pAnimTim(cyc)>Int(45/pAnimSpeed#(cyc)) Then newAnim=pDelayAnim(cyc) : pHurtDelay(cyc)=0
  Else
   If pAnimTim(cyc)=>Int(75/pAnimSpeed#(cyc)) Then newAnim=0 
  EndIf 
  If newAnim=>0 Then ChangeAnim(cyc,newAnim) : pPensiveTim(cyc)=100
 EndIf
 ;LOADED DOUBLE AXE-HANDLE
 If pAnim(cyc)=71
  newAnim=-1
  If pAnimTim(cyc)=0
   factor#=50+PercentOf#(50,pAgility(cyc))
   pAnimSpeed#(cyc)=PercentOf#(3.0,factor#)
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,71),30/pAnimSpeed#(cyc)
   factor#=50+PercentOf#(50,pAgility(cyc))
   pTravel#(cyc)=PercentOf#(0.3,factor#)
   pHurtDelay(cyc)=0 : pDelayAnim(cyc)=0
   pStagger#(cyc)=0 : pSting(cyc)=1
  EndIf
  AttackMovement(cyc,95)
  If pAnimTim(cyc)=Int(30/pAnimSpeed#(cyc)) Then ProduceSound(p(cyc),sSwing,20000,0)
  If pAnimTim(cyc)=>Int(42/pAnimSpeed#(cyc)) And pAnimTim(cyc)=<Int(65/pAnimSpeed#(cyc)) And pSting(cyc)=1
   FindAttackImpacts(cyc,42,48,65,13+weapSize#(weapType(pHolding(cyc))),26,50,1,3)
  EndIf
  If pSting(cyc)=0 And pAnimTim(cyc)=Int(65/pAnimSpeed#(cyc)) Then RiskInjury(cyc,Rnd(1,2),100)
  If pAnimTim(cyc)>Int(65/pAnimSpeed#(cyc)) And (pSting(cyc)=0 Or weapHold(weapType(pHolding(cyc)))=3) Then DropWeapon(cyc,500)
  If pAnimTim(cyc)>Int(65/pAnimSpeed#(cyc)) And pSting(cyc)=0
   randy=Rnd(0,25)
   If randy=0 And pInjured(cyc,1)>0 Then newAnim=111
   If randy=1 And pInjured(cyc,2)>0 Then newAnim=112
   If pReaction(cyc)=>111 And pReaction(cyc)=<115 Then newAnim=pReaction(cyc) : pImmunity(cyc)=20 : pReaction(cyc)=0
  EndIf
  If pHurtDelay(cyc)>0
   If pAnimTim(cyc)>Int(65/pAnimSpeed#(cyc)) Then newAnim=pDelayAnim(cyc) : pHurtDelay(cyc)=0
  Else
   If pAnimTim(cyc)=>Int(120/pAnimSpeed#(cyc)) Then newAnim=0 
  EndIf 
  If newAnim=>0 Then ChangeAnim(cyc,newAnim) : pPensiveTim(cyc)=100
 EndIf 
 ;WEAK SWING
 If pAnim(cyc)=72
  newAnim=-1
  If pAnimTim(cyc)=0
   factor#=50+PercentOf#(50,pAgility(cyc))
   pAnimSpeed#(cyc)=PercentOf#(2.75,factor#)
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,72),15/pAnimSpeed#(cyc)
   factor#=50+PercentOf#(50,pAgility(cyc))
   pTravel#(cyc)=PercentOf#(0.3,factor#)
   pHurtDelay(cyc)=0 : pDelayAnim(cyc)=0
   pStagger#(cyc)=0 : pSting(cyc)=1
  EndIf
  AttackMovement(cyc,35)
  If pAnimTim(cyc)=Int(15/pAnimSpeed#(cyc)) Then ProduceSound(p(cyc),sSwing,21000,0)
  If pAnimTim(cyc)=>Int(20/pAnimSpeed#(cyc)) And pAnimTim(cyc)=<Int(40/pAnimSpeed#(cyc)) And pSting(cyc)=1
   FindAttackImpacts(cyc,20,32,40,12+PercentOf#(weapSize#(weapType(pHolding(cyc))),150),28,25,1,1)
  EndIf
  If pSting(cyc)=0 And pAnimTim(cyc)=Int(40/pAnimSpeed#(cyc)) Then RiskInjury(cyc,Rnd(1,2),100)
  If pAnimTim(cyc)>Int(40/pAnimSpeed#(cyc)) And pSting(cyc)=0 Then DropWeapon(cyc,500)
  If pAnimTim(cyc)>Int(40/pAnimSpeed#(cyc)) And pSting(cyc)=0
   randy=Rnd(0,25)
   If randy=0 And pInjured(cyc,1)>0 Then newAnim=111
   If randy=1 And pInjured(cyc,2)>0 Then newAnim=112
   If pReaction(cyc)=>111 And pReaction(cyc)=<115 Then newAnim=pReaction(cyc) : pImmunity(cyc)=20 : pReaction(cyc)=0
  EndIf
  If pHurtDelay(cyc)>0
   If pAnimTim(cyc)>Int(40/pAnimSpeed#(cyc)) Then newAnim=pDelayAnim(cyc) : pHurtDelay(cyc)=0
  Else
   If pAnimTim(cyc)=>Int(55/pAnimSpeed#(cyc)) Then newAnim=0 
  EndIf 
  If newAnim=>0 Then ChangeAnim(cyc,newAnim) : pPensiveTim(cyc)=100
 EndIf
 ;STRONG SWING
 If pAnim(cyc)=73
  newAnim=-1
  If pAnimTim(cyc)=0
   factor#=50+PercentOf#(50,pAgility(cyc))
   pAnimSpeed#(cyc)=PercentOf#(3.25,factor#)
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,73),30/pAnimSpeed#(cyc)
   factor#=50+PercentOf#(50,pAgility(cyc))
   pTravel#(cyc)=PercentOf#(0.3,factor#)
   pHurtDelay(cyc)=0 : pDelayAnim(cyc)=0
   pStagger#(cyc)=0 : pSting(cyc)=1
  EndIf
  AttackMovement(cyc,95)
  If pAnimTim(cyc)=Int(30/pAnimSpeed#(cyc)) Then ProduceSound(p(cyc),sSwing,20000,1)
  If pAnimTim(cyc)=>Int(40/pAnimSpeed#(cyc)) And pAnimTim(cyc)=<Int(70/pAnimSpeed#(cyc)) And pSting(cyc)=1
   FindAttackImpacts(cyc,40,52,70,12+PercentOf#(weapSize#(weapType(pHolding(cyc))),150),28,50,1,3)
  EndIf
  If pSting(cyc)=0 And pAnimTim(cyc)=Int(70/pAnimSpeed#(cyc)) Then RiskInjury(cyc,Rnd(1,2),100)
  If pAnimTim(cyc)>Int(70/pAnimSpeed#(cyc)) And pSting(cyc)=0 Then DropWeapon(cyc,500)
  If pAnimTim(cyc)>Int(70/pAnimSpeed#(cyc)) And pSting(cyc)=0
   randy=Rnd(0,25)
   If randy=0 And pInjured(cyc,1)>0 Then newAnim=111
   If randy=1 And pInjured(cyc,2)>0 Then newAnim=112 
   If pReaction(cyc)=>111 And pReaction(cyc)=<115 Then newAnim=pReaction(cyc) : pImmunity(cyc)=20 : pReaction(cyc)=0
  EndIf
  If pHurtDelay(cyc)>0
   If pAnimTim(cyc)>Int(70/pAnimSpeed#(cyc)) Then newAnim=pDelayAnim(cyc) : pHurtDelay(cyc)=0
  Else
   If pAnimTim(cyc)=>Int(120/pAnimSpeed#(cyc)) Then newAnim=0 
  EndIf 
  If newAnim=>0 Then ChangeAnim(cyc,newAnim) : pPensiveTim(cyc)=100 
 EndIf 
 ;WEAK STAB
 If pAnim(cyc)=74
  newAnim=-1
  If pAnimTim(cyc)=0
   factor#=50+PercentOf#(50,pAgility(cyc))
   pAnimSpeed#(cyc)=PercentOf#(2.75,factor#)
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,74),15/pAnimSpeed#(cyc)
   factor#=50+PercentOf#(50,pAgility(cyc))
   pTravel#(cyc)=PercentOf#(0.3,factor#)
   pHurtDelay(cyc)=0 : pDelayAnim(cyc)=0
   pStagger#(cyc)=0 : pSting(cyc)=1
  EndIf
  AttackMovement(cyc,35)
  If pAnimTim(cyc)=Int(15/pAnimSpeed#(cyc)) Then ProduceSound(p(cyc),sSwing,21000,0)
  If pAnimTim(cyc)=>Int(20/pAnimSpeed#(cyc)) And pAnimTim(cyc)=<Int(40/pAnimSpeed#(cyc)) And pSting(cyc)=1
   FindAttackImpacts(cyc,20,30,40,16+weapSize#(weapType(pHolding(cyc))),28,25,1,1)
  EndIf
  If pSting(cyc)=0 And pAnimTim(cyc)=Int(40/pAnimSpeed#(cyc)) Then RiskInjury(cyc,Rnd(1,2),100)
  If pAnimTim(cyc)>Int(40/pAnimSpeed#(cyc)) And pSting(cyc)=0 Then DropWeapon(cyc,500)
  If pAnimTim(cyc)>Int(40/pAnimSpeed#(cyc)) And pSting(cyc)=0
   randy=Rnd(0,25)
   If randy=0 And pInjured(cyc,1)>0 Then newAnim=111
   If randy=1 And pInjured(cyc,2)>0 Then newAnim=112
   If pReaction(cyc)=>111 And pReaction(cyc)=<115 Then newAnim=pReaction(cyc) : pImmunity(cyc)=20 : pReaction(cyc)=0
  EndIf
  If pHurtDelay(cyc)>0
   If pAnimTim(cyc)>Int(40/pAnimSpeed#(cyc)) Then newAnim=pDelayAnim(cyc) : pHurtDelay(cyc)=0
  Else
   If pAnimTim(cyc)=>Int(55/pAnimSpeed#(cyc)) Then newAnim=0 
  EndIf 
  If newAnim=>0 Then ChangeAnim(cyc,newAnim) : pPensiveTim(cyc)=100
 EndIf
 ;STRONG STAB
 If pAnim(cyc)=75
  newAnim=-1
  If pAnimTim(cyc)=0
   factor#=50+PercentOf#(50,pAgility(cyc))
   pAnimSpeed#(cyc)=PercentOf#(3.25,factor#)
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,75),30/pAnimSpeed#(cyc)
   factor#=50+PercentOf#(50,pAgility(cyc))
   pTravel#(cyc)=PercentOf#(0.3,factor#)
   pHurtDelay(cyc)=0 : pDelayAnim(cyc)=0
   pStagger#(cyc)=0 : pSting(cyc)=1
  EndIf
  AttackMovement(cyc,95)
  If pAnimTim(cyc)=Int(30/pAnimSpeed#(cyc)) Then ProduceSound(p(cyc),sSwing,20000,1)
  If pAnimTim(cyc)=>Int(40/pAnimSpeed#(cyc)) And pAnimTim(cyc)=<Int(65/pAnimSpeed#(cyc)) And pSting(cyc)=1
   FindAttackImpacts(cyc,40,50,65,16+weapSize#(weapType(pHolding(cyc))),28,50,1,3)
  EndIf
  If pSting(cyc)=0 And pAnimTim(cyc)=Int(65/pAnimSpeed#(cyc)) Then RiskInjury(cyc,Rnd(1,2),100)
  If pAnimTim(cyc)>Int(65/pAnimSpeed#(cyc)) And pSting(cyc)=0 Then DropWeapon(cyc,500)
  If pAnimTim(cyc)>Int(65/pAnimSpeed#(cyc)) And pSting(cyc)=0
   randy=Rnd(0,25)
   If randy=0 And pInjured(cyc,1)>0 Then newAnim=111
   If randy=1 And pInjured(cyc,2)>0 Then newAnim=112
   If pReaction(cyc)=>111 And pReaction(cyc)=<115 Then newAnim=pReaction(cyc) : pImmunity(cyc)=20 : pReaction(cyc)=0
  EndIf
  If pHurtDelay(cyc)>0
   If pAnimTim(cyc)>Int(65/pAnimSpeed#(cyc)) Then newAnim=pDelayAnim(cyc) : pHurtDelay(cyc)=0
  Else
   If pAnimTim(cyc)=>Int(120/pAnimSpeed#(cyc)) Then newAnim=0 
  EndIf 
  If newAnim=>0 Then ChangeAnim(cyc,newAnim) : pPensiveTim(cyc)=100
 EndIf 
 ;GROUND SWING
 If pAnim(cyc)=>77 And pAnim(cyc)=<78
  newAnim=-1
  If pAnimTim(cyc)=0
   factor#=50+PercentOf#(50,pAgility(cyc))
   pAnimSpeed#(cyc)=PercentOf#(3.5,factor#)
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,pAnim(cyc)),30/pAnimSpeed#(cyc)
   factor#=50+PercentOf#(50,pAgility(cyc))
   pTravel#(cyc)=PercentOf#(0.3,factor#)
   If weapHold(weapType(pHolding(cyc)))=0 Or weapHold(weapType(pHolding(cyc)))=2 Then pTravel#(cyc)=pTravel#(cyc)+(pTravel#(cyc)/2)
   pHurtDelay(cyc)=0 : pDelayAnim(cyc)=0
   pStagger#(cyc)=0 : pSting(cyc)=1
  EndIf
  AttackMovement(cyc,75)
  If pAnimTim(cyc)=Int(30/pAnimSpeed#(cyc)) Then ProduceSound(p(cyc),sSwing,20000,1)
  If pAnimTim(cyc)=>Int(40/pAnimSpeed#(cyc)) And pAnimTim(cyc)=<Int(50/pAnimSpeed#(cyc))
   range#=5+weapSize#(weapType(pHolding(cyc)))
   range#=range#+(range#/8)
   range#=TranslateHeight#(cyc,range#)
   ProjectDummy(cyc,0,0,range#)
   impactX#=EntityX(dummy) : impactZ#=EntityZ(dummy)
   For v=1 To no_plays
    impact=0
    If pAnimTim(cyc)=Int(40/pAnimSpeed#(cyc)) And AttackViable(v)=2 Then impact=3
    If pAnimTim(cyc)=<Int(45/pAnimSpeed#(cyc)) And AttackViable(v)=3 Then impact=2
    If pAnimTim(cyc)>Int(45/pAnimSpeed#(cyc)) And AttackViable(v)=4 Then impact=1
    If impact>0 And cyc<>v And InLine(cyc,p(v),45) And pY#(cyc)>pY#(v)-15 And pY#(cyc)<pY#(v)+5 And GettingUp(v)=0 And pSting(cyc)=1
     ScanBody(v)
     For scan=0 To 6
      If (ReachedCord(impactX#,impactZ#,pScanX#(v,scan),pScanZ#(v,scan),8) Or ReachedCord(pX#(cyc),pZ#(cyc),pScanX#(v,scan),pScanZ#(v,scan),range#)) And pSting(cyc)=1
       If charHealth(pChar(v))>0 Then ProduceSound(p(v),sPain(Rnd(1,8)),GetVoice(v),1)
       ProduceSound(p(cyc),sBlock(Rnd(5,7)),22050,0.5)
       If ReachedCord(impactX#,impactZ#,pScanX#(v,scan),pScanZ#(v,scan),8)=0 
        ProjectDummy(cyc,0,0,range#/2)
        impactX#=EntityX(dummy) : impactZ#=EntityZ(dummy)
       EndIf
       impactY#=pY#(cyc)+2
       If impact=2 Then impactY#=pY#(cyc)+5
       If impact=3 Then impactY#=pY#(cyc)+10
       ImpactSpurt(impactX#,impactY#,impactZ#,1,1)
       BloodSpurt(impactX#,impactY#,impactZ#,-1,FindBlood(v,impactX#,impactY#,impactZ#)*2,1)
       ;ScarArea(v,impactX#,impactY#,impactZ#,10)
       ScarArea(v,0,0,0,5)
       GroundReaction(v) : pHurtTim(v)=5
       pain=PercentOf#(25,pStrength(cyc))
       charHealth(pChar(v))=charHealth(pChar(v))-pain
       pDT(v)=pDT(v)-(pDT(v)/10)
       WeaponImpact(cyc,v,1)
       pFoc(cyc)=v : pFocBlock(cyc)=25 
       If charAngerTim(pChar(cyc),pChar(v))<25 Then charAngerTim(pChar(cyc),pChar(v))=25
       FindConsequences(cyc,v,1)
       pSting(cyc)=0
      EndIf
     Next
    EndIf
   Next
  EndIf
  If pAnimTim(cyc)=Int(50/pAnimSpeed#(cyc))
   ProduceSound(p(cyc),sThud,22050,0.5)
   pStepTim#(cyc)=99
   RiskInjury(cyc,Rnd(1,2),100)
   If pSting(cyc)=1 
    ProduceSound(p(cyc),weapSound(weapType(pHolding(cyc))),22050,0)
    ;ProduceSound(p(cyc),sPain(Rnd(1,8)),GetVoice(cyc),0.5)
    ;pHP(cyc)=0 : pHurtA#(cyc)=Rnd(0,360)
   EndIf  
  EndIf
  If pAnimTim(cyc)>Int(50/pAnimSpeed#(cyc)) Then DropWeapon(cyc,100)
  If pAnimTim(cyc)>Int(50/pAnimSpeed#(cyc))
   randy=Rnd(0,25)
   If randy=0 And pInjured(cyc,1)>0 Then newAnim=111
   If randy=1 And pInjured(cyc,2)>0 Then newAnim=112
   If pReaction(cyc)=>111 And pReaction(cyc)=<115 Then newAnim=pReaction(cyc) : pImmunity(cyc)=20 : pReaction(cyc)=0
  EndIf
  If pAnimTim(cyc)=>Int(110/pAnimSpeed#(cyc)) Then newAnim=0  
  If newAnim=>0 Then ChangeAnim(cyc,newAnim) : pPensiveTim(cyc)=100
 EndIf
End Function

;--------------------------------------------------------------
;////////////////// RELATED FUNCTIONS /////////////////////////
;--------------------------------------------------------------

;RESET MULTI STING
Function ResetMultiSting(cyc)
 ;reset human contacts
 For v=1 To no_plays
  pMultiSting(cyc,v)=1
  If pAnim(cyc)=>120 And pAnim(cyc)=<139
   If InProximity(cyc,v,8) And pY#(cyc)=>pY#(v)-5 And pY#(cyc)=<pY#(v)+5 Then pMultiSting(cyc,v)=0 
  EndIf
 Next
 ;reset weapon contacts
 For v=1 To no_weaps
  weapSting(v,cyc)=1
 Next
End Function

;ATTACK TRAVELLING
Function AttackMovement(cyc,momentum)
 If pStagger#(cyc)>0
  ;recoil
  pStagger#(cyc)=pStagger#(cyc)-(pStagger#(cyc)/10)
  If pStagger#(cyc)<0 Then pStagger#(cyc)=0
  Advance(cyc,pA#(cyc),-pStagger#(cyc))
 Else
  ;travel
  pTravel#(cyc)=pTravel#(cyc)-(pTravel#(cyc)/Int(momentum/pAnimSpeed#(cyc)))
  If pSting(cyc)=0 Then pTravel#(cyc)=pTravel#(cyc)/2
  If pTravel#(cyc)<0 Then pTravel#(cyc)=0
  Advance(cyc,pA#(cyc),pTravel#(cyc))
  If pTravel#(cyc)>0.1 Then pStepTim#(cyc)=pStepTim#(cyc)+1
 EndIf
End Function

;FIND ATTACK IMPACTS
Function FindAttackImpacts(cyc,activeTim,impactTim,expireTim,baseRange#,height#,basePower,weapon,style)
 ;assess range
 peakTim=Int(impactTim/pAnimSpeed#(cyc)) 
 peakRange#=TranslateHeight#(cyc,baseRange#)
 stretch#=PercentOf#(peakRange#,25)
 If pAnimTim(cyc)<peakTim Then factor#=GetPercent#(peakTim-pAnimTim(cyc),peakTim-Int(activeTim/pAnimSpeed#(cyc)))
 If pAnimTim(cyc)=>peakTim Then factor#=GetPercent#(pAnimTim(cyc)-peakTim,Int(expireTim/pAnimSpeed#(cyc))-peakTim)
 range#=peakRange#-PercentOf#(stretch#,factor#)
 ;find contacts
 For v=1 To no_plays
  blockOffset#=0
  If pAnim(v)=>80 And pAnim(v)=<89 Then blockOffset#=2.0
  contact#=GetDistance#(pX#(cyc),pZ#(cyc),pX#(v),pZ#(v))
  If pY#(cyc)+TranslateHeight#(cyc,height#)>pY#(v)+TranslateHeight#(v,20) Or AttackViable(v)=2
   If GetDistance#(pX#(cyc),pZ#(cyc),pLimbX#(v,1),pLimbZ#(v,1))<contact# Then contact#=GetDistance#(pX#(cyc),pZ#(cyc),pLimbX#(v,1),pLimbZ#(v,1))
  EndIf
  angle#=60-((contact#-10)*4)
  If angle#<5 Then angle#=5 
  If cyc<>v And contact#<range#+blockOffset# And pY#(cyc)+TranslateHeight#(cyc,height#)>pY#(v) And pY#(cyc)+TranslateHeight#(cyc,height#)<pY#(v)+TranslateHeight#(v,40) And pSting(cyc)=1
   impact=0
   If AttackViable(v)=1 Then impact=1
   If AttackViable(v)=2 
    If TranslateHeight#(cyc,height#)<TranslateHeight#(v,20) Then impact=2
    If style=>3 And pAnimTim(cyc)>Int(impactTim/pAnimSpeed#(cyc)) Then impact=2
    If pHolding(cyc)>0 And weapHold(weapType(pHolding(cyc)))>0 And pAnimTim(cyc)>Int(impactTim/pAnimSpeed#(cyc)) Then impact=2
   EndIf
   If pControl(cyc)=0 And pFoc(cyc)>0 And v<>pFoc(cyc) Then impact=0
   impactY#=pY#(cyc)+TranslateHeight#(cyc,height#)
   If impactY#>pLimbY#(v,1) Then impactY#=pLimbY#(v,1)
   ;successful contact
   If impact>0 And InLine(cyc,p(v),angle#)
    If style=>3 And style=<4
     If pHolding(cyc)=0 Then ProduceSound(p(cyc),sImpact(Rnd(5,7)),22050,1)
     If pHolding(cyc)>0 Then ProduceSound(p(cyc),sImpact(Rnd(5,7)),22050,0.5)
     ProduceSound(p(v),sPain(Rnd(1,8)),GetVoice(v),1)
    Else
     If impactY#>pY#(v)+TranslateHeight#(v,20)
      If pHolding(cyc)=0 Then ProduceSound(p(cyc),sImpact(Rnd(1,4)),22050,0)
      If pHolding(cyc)>0 Then ProduceSound(p(cyc),sImpact(Rnd(1,4)),22050,0.5)
     Else
      ProduceSound(p(cyc),sBlock(Rnd(1,4)),22050,0)
     EndIf 
     ProduceSound(p(v),sPain(Rnd(1,8)),GetVoice(v),0)
    EndIf
    If impactY#>pY#(v)+TranslateHeight#(v,20)
     ImpactSpurt(pLimbX#(v,1),impactY#,pLimbZ#(v,1),1,1)
     BloodSpurt(pLimbX#(v,1),impactY#,pLimbZ#(v,1),pA#(cyc),pScar(v,1),1) 
     ScarLimb(v,1,10) : ScarLimb(v,45,10) : ScarLimb(v,46,10)
     If pDizzyTim(v)>0 And pBlindTim(v)=0 Then pDelayAnim(v)=91 Else pDelayAnim(v)=Rnd(92,95)
    Else 
     ImpactSpurt(pX#(v),impactY#,pZ#(v),1,1)
     BloodSpurt(pX#(v),impactY#,pZ#(v),pA#(cyc),FindBlood(v,pX#(v),impactY#,pZ#(v)),1)
     ScarArea(v,pX#(v),impactY#,pZ#(v),10)
     If pDizzyTim(v)>0 And pBlindTim(v)=0 Then pDelayAnim(v)=101 Else pDelayAnim(v)=Rnd(102,105)
    EndIf
    pain=PercentOf#(basePower,pStrength(cyc))
    chance=200-pStrength(cyc)
    If style=>3 Then chance=chance/2
    randy=Rnd(0,chance)
    If randy=<2
     If pDelayAnim(v)=>90 And pDelayAnim(v)=<99 Then pDelayAnim(v)=90
     If pDelayAnim(v)=>100 And pDelayAnim(v)=<109 Then pDelayAnim(v)=100
     pain=pain*2
    EndIf
    charHealth(pChar(v))=charHealth(pChar(v))-pain
    pHP(v)=pHP(v)-Rnd(pain*2,pain*4)
    If pAnim(cyc)=63 Then pHP(v)=pHP(v)-(pain*2)
    pDT(v)=GetDT(v)
    If charPower(pChar(v))=18 Or (pChar(v)=charSatan And gamStory=<53) Then pHP(cyc)=0
    If weapon>0 And style=<2 Then WeaponImpact(cyc,v,1)
    If weapon>0 And style=>3 Then WeaponImpact(cyc,v,2)
    If pDelayAnim(v)=>90 And pDelayAnim(v)=<95 Then RiskDizziness(v,pain) : RiskBlindness(v,pain) : RiskInjury(v,5,100)
    If pDelayAnim(v)=>100 And pDelayAnim(v)=<105 Then RiskInjury(v,3,100) : RiskInjury(v,4,200)
    If pAnim(v)=>60 And pAnim(v)=<63
     randy=Rnd(0,20)
     If randy=<1 And pDelayAnim(v)<>90 And pDelayAnim(v)<>100 Then pHurtDelay(v)=1 
     chance=pHP(cyc)+pHP(v)
     If chance<100 Then chance=100
     randy=Rnd(0,chance) 
     If randy=<1
      ProduceSound(p(cyc),sPain(Rnd(1,8)),GetVoice(cyc),1)
      ProduceSound(p(v),sPain(Rnd(1,8)),GetVoice(v),1)
      pHP(cyc)=0 : pHP(v)=0
     EndIf
    EndIf
    If pReaction(v)=>111 And pReaction(v)=<115 
     ChangeAnim(v,pReaction(v)) : pImmunity(v)=20 : pReaction(v)=0
    Else
     If pHurtDelay(v)=0 Then ChangeAnim(v,pDelayAnim(v))
    EndIf
    pHurtA#(v)=pA#(cyc)
    pStagger#(v)=(25-GetDistance#(pX#(cyc),pZ#(cyc),pX#(v),pZ#(v)))/6
    If pStagger#(v)<0 Then pStagger#(v)=0
    pHurtTim(v)=2
    If style=2 Then pHurtTim(v)=4
    If style=>3 Then pHurtTim(v)=8
    pSitAgenda(v)=0
    pFoc(cyc)=v : pFocBlock(cyc)=25 
    If pControl(cyc)>0 And charAngerTim(pChar(cyc),pChar(v))<25 Then charAngerTim(pChar(cyc),pChar(v))=25
    FindConsequences(cyc,v,1)
    pSting(cyc)=0
   EndIf
  EndIf
 Next
End Function

;FORECAST WORKABLE ATTACK RANGE
Function RequiredRange#(cyc,anim)
 range#=0
 ;standard attacks
 If anim=>60 And anim=<63 
  range#=attackRange#(anim-59)
 EndIf
 If anim=64 Then range#=20
 ;weapon attacks
 If anim=>70 And anim=<71 Then range#=12+weapSize#(weapType(pHolding(cyc)))
 If anim=>72 And anim=<73 Then range#=10+PercentOf#(weapSize#(weapType(pHolding(cyc))),150)
 If anim=>74 And anim=<75 Then range#=14+weapSize#(weapType(pHolding(cyc)))
 If anim=>77 And anim=<78 Then range#=20
 ;filter through height
 range#=TranslateHeight#(cyc,range#)
 ;add travel
 range#=range#+Float#(pAgility(cyc)/50)
 If anim=63 Then range#=range#+Float#(pAgility(cyc)/10)
 Return range#
End Function

;GROUND REACTION
Function GroundReaction(cyc)
 If charHealth(pChar(cyc))>0
  ;on back by default
  anim=99
  ;lying on front
  If pAnim(cyc)=138 Then anim=109 ;breaking down onto front
  If pAnim(cyc)=151 And pAnimTim(cyc)>Int(30/pAnimSpeed#(cyc)) Then anim=109 ;turning onto front
  If pAnim(cyc)=152 Or pAnim(cyc)=109 Then anim=109 ;already on front
  If pAnim(cyc)=153 Then anim=109 ;rising off front
  If pAnim(cyc)=159 And pAnimTim(cyc)=<Int(25/pAnimSpeed#(cyc)) Then anim=109 ;turning onto back
  ;kneeling
  If AttackViable(cyc)=2 Then anim=137
  ;hands & knees breakdown
  breaker=0
  If pAnim(cyc)=137 Or (pAnim(cyc)=138 And pAnimTim(cyc)=<Int(20/pAnimSpeed#(cyc))) Or (pAnim(cyc)=139 And pAnimTim(cyc)=<Int(20/pAnimSpeed#(cyc)))  Then breaker=1
  If (pAnim(cyc)=151 And pAnimTim(cyc)>Int(40/pAnimSpeed#(cyc))) Or (pAnim(cyc)=153 And pAnimTim(cyc)>Int(20/pAnimSpeed#(cyc))) Or pAnim(cyc)=154 Or pAnim(cyc)=158 Then breaker=1
  If AttackViable(cyc)=3 And pAnim(cyc)=>193 And pAnim(cyc)=<196 Then breaker=1
  If breaker=1
   anim=Rnd(138,139)
   If anim=138 And (pAnim(cyc)=139 Or pAnim(cyc)=151) Then SharpTransition(cyc,138,0,180)
   If anim=139 And pAnim(cyc)<>139 And pAnim(cyc)<>151 Then SharpTransition(cyc,139,0,180)
  EndIf
  ;instant transition to front
  If anim=109
   If pAnim(cyc)=151 Or pAnim(cyc)=159 Then SharpTransition(cyc,152,0,180)
  EndIf
  ;activate animation
  ChangeAnim(cyc,anim)
 EndIf
End Function

;TRYING TO GET UP?
Function GettingUp(cyc)
 value=0
 If pDT(cyc)=0 And charHealth(pChar(cyc))>0 And GetUpViable(cyc) And (pAnim(cyc)<190 Or pAnim(cyc)>196)
  If ActionPressed(cyc) Or pControl(cyc)=0 Then value=1
  If DirPressed(cyc) And pAnim(cyc)<>154 And pAnim(cyc)<>158 Then value=1
 EndIf
 Return value
End Function

;GET DOWN TIME
Function GetDT(cyc)
 factor#=25+GetPercent#(1000-charHealth(pChar(cyc)),1000)
 value=PercentOf#(500,factor#)
 value=Rnd(value/2,value)
 Return value
End Function

;RISK DIZZINESS
Function RiskDizziness(cyc,pain)
 If pain>50 Then pain=50
 randy=Rnd(0,1000)
 If randy=<pain And pDizzyTim(cyc)=0
  ProduceSound(p(cyc),sPain(Rnd(1,8)),GetVoice(cyc),1)
  pDizzyTim(cyc)=Rnd(0,250)
 EndIf
End Function

;RISK BLINDNESS
Function RiskBlindness(cyc,pain)
 If pain>50 Then pain=50
 randy=Rnd(0,1000)
 If randy=<pain And pBlindTim(cyc)=0
  ProduceSound(p(cyc),sPain(Rnd(1,8)),GetVoice(cyc),1)
  pBlindTim(cyc)=Rnd(0,250)
 EndIf
End Function