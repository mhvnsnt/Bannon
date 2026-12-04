;//////////////////////////////////////////////////////////////////////////////
;------------------------- WORLD WAR ALPHA: ANIMATIONS ------------------------
;//////////////////////////////////////////////////////////////////////////////

;-----------------------------------------------------------------
;//////////////// LOAD ANIMATION SEQUENCES ///////////////////////
;-----------------------------------------------------------------
Function LoadSequences(cyc)
 ;source files
 pSeq(cyc,600)=LoadAnimSeq(p(cyc),"Characters/Sequences/Standard.3ds")
 pSeq(cyc,601)=LoadAnimSeq(p(cyc),"Characters/Sequences/Archery.3ds")
 ;0-10: stances
 pSeq(cyc,1)=ExtractAnimSeq(p(cyc),0,40,pSeq(cyc,600)) ;standing (bare hands)
 pSeq(cyc,2)=ExtractAnimSeq(p(cyc),1145,1185,pSeq(cyc,600)) ;kneeling (bare hands)
 pSeq(cyc,3)=ExtractAnimSeq(p(cyc),2925,2965,pSeq(cyc,600)) ;injured stance
 pSeq(cyc,4)=ExtractAnimSeq(p(cyc),3065,3105,pSeq(cyc,600)) ;dazed stance
 pSeq(cyc,5)=ExtractAnimSeq(p(cyc),5225,5305,pSeq(cyc,600)) ;speech
 ;10-20: movement
 pSeq(cyc,10)=ExtractAnimSeq(p(cyc),140,220,pSeq(cyc,600)) ;standing turn
 pSeq(cyc,11)=ExtractAnimSeq(p(cyc),1195,1275,pSeq(cyc,600)) ;kneeling turn
 pSeq(cyc,12)=ExtractAnimSeq(p(cyc),50,130,pSeq(cyc,600)) ;running (bare hands)
 pSeq(cyc,13)=ExtractAnimSeq(p(cyc),2975,3055,pSeq(cyc,600)) ;injured movement
 pSeq(cyc,14)=ExtractAnimSeq(p(cyc),3115,3195,pSeq(cyc,600)) ;dazed movement
 pSeq(cyc,15)=ExtractAnimSeq(p(cyc),3985,4065,pSeq(cyc,600)) ;running block
 pSeq(cyc,16)=ExtractAnimSeq(p(cyc),3895,3975,pSeq(cyc,600)) ;running weapon block
 pSeq(cyc,17)=ExtractAnimSeq(p(cyc),3805,3885,pSeq(cyc,600)) ;running shield block
 pSeq(cyc,18)=ExtractAnimSeq(p(cyc),4075,4155,pSeq(cyc,600)) ;weapon run
 ;20-30: weapon interaction
 pSeq(cyc,20)=ExtractAnimSeq(p(cyc),1985,2045,pSeq(cyc,600)) ;pick-up weapon
 pSeq(cyc,21)=ExtractAnimSeq(p(cyc),2065,2075,pSeq(cyc,600)) ;drop weapon
 pSeq(cyc,22)=ExtractAnimSeq(p(cyc),2205,2275,pSeq(cyc,600)) ;throw weapon
 pSeq(cyc,23)=ExtractAnimSeq(p(cyc),3205,3265,pSeq(cyc,600)) ;pick-up shield
 pSeq(cyc,24)=ExtractAnimSeq(p(cyc),3285,3295,pSeq(cyc,600)) ;drop shield
 pSeq(cyc,25)=ExtractAnimSeq(p(cyc),4165,4245,pSeq(cyc,600)) ;assess technology
 pSeq(cyc,26)=ExtractAnimSeq(p(cyc),4585,4645,pSeq(cyc,600)) ;plant mine
 pSeq(cyc,27)=ExtractAnimSeq(p(cyc),4255,4325,pSeq(cyc,600)) ;snatch weapon
 ;30-40: hand-2-hand attacks
 pSeq(cyc,30)=ExtractAnimSeq(p(cyc),250,320,pSeq(cyc,600)) ;upper punch
 pSeq(cyc,31)=ExtractAnimSeq(p(cyc),1060,1135,pSeq(cyc,600)) ;lower kick
 pSeq(cyc,32)=ExtractAnimSeq(p(cyc),1405,1455,pSeq(cyc,600)) ;stomp
 pSeq(cyc,33)=ExtractAnimSeq(p(cyc),1675,1745,pSeq(cyc,600)) ;big attack
 pSeq(cyc,34)=ExtractAnimSeq(p(cyc),1775,1875,pSeq(cyc,600)) ;rear attack
 pSeq(cyc,35)=ExtractAnimSeq(p(cyc),2105,2175,pSeq(cyc,600)) ;rising attack
 ;40-50: sword attacks
 pSeq(cyc,40)=ExtractAnimSeq(p(cyc),2305,2375,pSeq(cyc,600)) ;upper swing
 pSeq(cyc,41)=ExtractAnimSeq(p(cyc),2405,2485,pSeq(cyc,600)) ;lower swing
 pSeq(cyc,42)=ExtractAnimSeq(p(cyc),2745,2815,pSeq(cyc,600)) ;ground swing
 pSeq(cyc,43)=ExtractAnimSeq(p(cyc),2515,2585,pSeq(cyc,600)) ;big swing
 pSeq(cyc,44)=ExtractAnimSeq(p(cyc),2615,2715,pSeq(cyc,600)) ;rear swing
 ;50-60: archery & novelty weapons
 pSeq(cyc,50)=ExtractAnimSeq(p(cyc),10,110,pSeq(cyc,601)) ;fire arrow
 pSeq(cyc,51)=ExtractAnimSeq(p(cyc),4675,4745,pSeq(cyc,600)) ;quick stab
 pSeq(cyc,52)=ExtractAnimSeq(p(cyc),4875,4945,pSeq(cyc,600)) ;ground stab
 pSeq(cyc,53)=ExtractAnimSeq(p(cyc),4775,4845,pSeq(cyc,600)) ;big stab
 ;60-70: gun fire
 pSeq(cyc,60)=ExtractAnimSeq(p(cyc),3405,3445,pSeq(cyc,600)) ;rifle stance
 pSeq(cyc,61)=ExtractAnimSeq(p(cyc),3455,3535,pSeq(cyc,600)) ;rifle movement
 pSeq(cyc,62)=ExtractAnimSeq(p(cyc),3545,3585,pSeq(cyc,600)) ;rifle fire
 pSeq(cyc,63)=ExtractAnimSeq(p(cyc),3595,3635,pSeq(cyc,600)) ;rifle fire (one arm)
 pSeq(cyc,64)=ExtractAnimSeq(p(cyc),3735,3795,pSeq(cyc,600)) ;pistol fire
 pSeq(cyc,65)=ExtractAnimSeq(p(cyc),3645,3725,pSeq(cyc,600)) ;reload
 ;70-80: hurting & blocking
 pSeq(cyc,70)=ExtractAnimSeq(p(cyc),340,390,pSeq(cyc,600)) ;upper hurt
 pSeq(cyc,71)=ExtractAnimSeq(p(cyc),1320,1380,pSeq(cyc,600)) ;lower hurt
 pSeq(cyc,72)=ExtractAnimSeq(p(cyc),1490,1550,pSeq(cyc,600)) ;ground hurt (on back)
 pSeq(cyc,73)=ExtractAnimSeq(p(cyc),1575,1645,pSeq(cyc,600)) ;ground hurt (on front)
 pSeq(cyc,74)=ExtractAnimSeq(p(cyc),1885,1925,pSeq(cyc,600)) ;upper block
 pSeq(cyc,75)=ExtractAnimSeq(p(cyc),1935,1975,pSeq(cyc,600)) ;lower block
 pSeq(cyc,76)=ExtractAnimSeq(p(cyc),2825,2865,pSeq(cyc,600)) ;upper weapon block
 pSeq(cyc,77)=ExtractAnimSeq(p(cyc),2875,2915,pSeq(cyc,600)) ;lower weapon block
 pSeq(cyc,78)=ExtractAnimSeq(p(cyc),3305,3345,pSeq(cyc,600)) ;upper shield block
 pSeq(cyc,79)=ExtractAnimSeq(p(cyc),3355,3395,pSeq(cyc,600)) ;lower shield block
 ;80-90: falling & rising
 pSeq(cyc,80)=ExtractAnimSeq(p(cyc),415,500,pSeq(cyc,600)) ;fall onto back
 pSeq(cyc,81)=ExtractAnimSeq(p(cyc),510,550,pSeq(cyc,600)) ;lying on back
 pSeq(cyc,82)=ExtractAnimSeq(p(cyc),560,670,pSeq(cyc,600)) ;get up off back
 pSeq(cyc,83)=ExtractAnimSeq(p(cyc),695,780,pSeq(cyc,600)) ;fall onto front (turn)
 pSeq(cyc,84)=ExtractAnimSeq(p(cyc),790,830,pSeq(cyc,600)) ;lying on front
 pSeq(cyc,85)=ExtractAnimSeq(p(cyc),840,910,pSeq(cyc,600)) ;get up off front
 pSeq(cyc,86)=ExtractAnimSeq(p(cyc),935,1030,pSeq(cyc,600)) ;fall onto front (direct)
 pSeq(cyc,87)=ExtractAnimSeq(p(cyc),5055,5095,pSeq(cyc,600)) ;falling from a height
 pSeq(cyc,88)=ExtractAnimSeq(p(cyc),5105,5165,pSeq(cyc,600)) ;landing from a fall
 ;90-100: gestures
 randy=Rnd(1,3)
 If randy=1 Then pSeq(cyc,90)=ExtractAnimSeq(p(cyc),5175,5215,pSeq(cyc,600)) ;one-armed celebration
 If randy=2 Then pSeq(cyc,90)=ExtractAnimSeq(p(cyc),4955,4995,pSeq(cyc,600)) ;two-armed celebration
 If randy=3 Then pSeq(cyc,90)=ExtractAnimSeq(p(cyc),5005,5045,pSeq(cyc,600)) ;outstretched celebration
 pSeq(cyc,91)=ExtractAnimSeq(p(cyc),4385,4425,pSeq(cyc,600)) ;attack
 pSeq(cyc,92)=ExtractAnimSeq(p(cyc),4485,4525,pSeq(cyc,600)) ;retreat
 pSeq(cyc,93)=ExtractAnimSeq(p(cyc),4335,4375,pSeq(cyc,600)) ;follow me
 pSeq(cyc,94)=ExtractAnimSeq(p(cyc),4435,4475,pSeq(cyc,600)) ;tool up
 pSeq(cyc,95)=ExtractAnimSeq(p(cyc),5385,5445,pSeq(cyc,600)) ;first aid
End Function

;----------------------------------------------------------------
;////////////////// MANAGE ANIMATIONS ///////////////////////////
;----------------------------------------------------------------
Function Animations(cyc)
 ;----------- 0-10: STANCES ----------
 ;standing
 If pAnim(cyc)=0
  anim=1 : speeder#=Rnd(0.1,0.3)
  If pWeapon(cyc)>0 And weapStyle(weapType(pWeapon(cyc)))=4 And pShield(cyc)=0 Then anim=60
  If pInjured(cyc)>0 Then anim=3
  If pDazed(cyc)>0 Then anim=4 : speeder#=Rnd(0.3,0.6)
  If battleState=-1 And pSpeaking(cyc)=1 And pInjured(cyc)=0 Then anim=5 : speeder#=Rnd(0.25,0.5)
  If pAnimTim(cyc)=0 Or anim<>pState(cyc)
   Animate p(cyc),1,speeder#,pSeq(cyc,anim),10
   pState(cyc)=anim
  EndIf
 EndIf
 ;kneeling
 If pAnim(cyc)=1
  anim=2
  If pAnimTim(cyc)=0 Or anim<>pState(cyc)
   Animate p(cyc),1,Rnd(0.1,0.3),pSeq(cyc,anim),10
   pState(cyc)=anim
  EndIf
  If pAnimTim(cyc)>5
   If DirPressed(cyc) Or pDazed(cyc)>0 Or battleState=-1 Then ChangeAnim(cyc,0)
  EndIf
 EndIf
 ;----------- 10-20: MOVEMENT ----------
 ;standard turn
 If pAnim(cyc)=10
  anim=10
  If pWeapon(cyc)>0 And weapStyle(weapType(pWeapon(cyc)))=4 And pShield(cyc)=0 Then anim=61
  If pInjured(cyc)>0 Then anim=13
  If pDazed(cyc)>0 Then anim=14
  If pAnimTim(cyc)=0 Or anim<>pState(cyc)
   randy=Rnd(-1,1)
   If randy=-1 Then Animate p(cyc),1,-3.0,pSeq(cyc,anim),5
   If randy=>0 Then Animate p(cyc),1,3.0,pSeq(cyc,anim),5
   pState(cyc)=anim
  EndIf
  If pAnimTim(cyc)>5 And (pA#(cyc)=pTA#(cyc) Or DirPressed(cyc)) Then ChangeAnim(cyc,0)
  pStepTim(cyc)=pStepTim(cyc)+1
 EndIf
 ;kneeling turn
 If pAnim(cyc)=11
  anim=11
  If pAnimTim(cyc)=0 Or anim<>pState(cyc)
   randy=Rnd(-1,1)
   If randy=-1 Then Animate p(cyc),1,-3.0,pSeq(cyc,anim),5
   If randy=>0 Then Animate p(cyc),1,3.0,pSeq(cyc,anim),5
   pState(cyc)=anim
  EndIf
  If pAnimTim(cyc)>5
   If pA#(cyc)=pTA#(cyc) Or DirPressed(cyc) Or pDazed(cyc)>0 Then ChangeAnim(cyc,1)
  EndIf
  pStepTim(cyc)=pStepTim(cyc)+1
 EndIf
 ;running
 If pAnim(cyc)=12
  anim=12 : transition=5
  speeder#=pSpeed#(cyc)*2.0
  If pWeapon(cyc)>0 Then anim=18
  If pWeapon(cyc)>0 And weapStyle(weapType(pWeapon(cyc)))=4 And pShield(cyc)=0 Then anim=61
  If pInjured(cyc)>0 Then anim=13 : speeder#=pSpeed#(cyc)*4.0
  If pDazed(cyc)>0 Then anim=14 : speeder#=pSpeed#(cyc)*5.0
  If speeder#<3.0 Then speeder#=3.0
  If pOldAnim(cyc)=1 Or pOldAnim(cyc)=11 Then transition=10
  If pAnimTim(cyc)=0 Or anim<>pState(cyc)
   Animate p(cyc),1,speeder#,pSeq(cyc,anim),transition
   pState(cyc)=anim
  EndIf
  If DirPressed(cyc)
   pTA#(cyc)=RequestAngle#(cyc)
   RotateEntity pPivot(cyc),0,pTA#(cyc),0
   If pDazed(cyc)=0 Then MoveEntity pPivot(cyc),0,0,pSpeed#(cyc)
   If pDazed(cyc)>0 Then MoveEntity pPivot(cyc),0,0,-pSpeed#(cyc)
  EndIf
  If pAnimTim(cyc)>5 And DirPressed(cyc)=0 Then pTA#(cyc)=pA#(cyc) : ChangeAnim(cyc,0)
  pStepTim(cyc)=pStepTim(cyc)+1
 EndIf
 ;----------- 20-30: WEAPON INTERACTION ----------
 ;pick up weapon
 If pAnim(cyc)=20
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,3.0,pSeq(cyc,20),5
  If pAnimTim(cyc)=<11 And WeaponProximity(cyc,v,5)=0
   RotateEntity pPivot(cyc),0,pA#(cyc),0
   MoveEntity pPivot(cyc),0,0,0.3
   pStepTim(cyc)=pStepTim(cyc)+Rnd(0,1)
  EndIf
  If pAnimTim(cyc)=5 Then ProduceSound(p(cyc),sSwing,22050,0.1)
  If pAnimTim(cyc)=11 And pScar(cyc,19)=<4 And pScar(cyc,18)=<4 And pScar(cyc,17)=<4
   For v=1 To no_weaps
    range=weapSize#(weapType(v))+5
    If weapState(v)=1 And weapStyle(weapType(v))<>2 And pWeapon(cyc)=0 And weapCarrier(v)=0 And pY#(cyc)=>weapY#(v)-15 And pY#(cyc)=<weapY#(v)+15
     If LimbProximity(pLimb(cyc,19),weapX#(v),weapZ#(v),range) Or WeaponProximity(cyc,v,5)
	  ProduceSound(p(cyc),sShuffle(Rnd(1,3)),44100,0)
	  ProduceSound(weap(v),weapSound(weapType(v)),22050,0.5)
	  CreateSpurt(weapX#(v),weapY#(v)+1,weapZ#(v),2,10,5) 
	  If weapMineTim(v)=0 Then AttainWeapon(cyc,v) 
	  If weapMineTim(v)>0 Then ExplodeWeapon(v,0)
	 EndIf
	EndIf
   Next
  EndIf
  If pAnimTim(cyc)>20 
   ChangeAnim(cyc,0)
   If pWeapon(cyc)>0 And weapTech(weapType(pWeapon(cyc)))<0 And charType(pChar(cyc))=>10 Then ChangeAnim(cyc,25)
   If pWeapon(cyc)>0 And weapTech(weapType(pWeapon(cyc)))>0 And charType(pChar(cyc))<10 Then ChangeAnim(cyc,25)
  EndIf
 EndIf
 ;drop weapon
 If pAnim(cyc)=21
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2.0,pSeq(cyc,21),10
  If pAnimTim(cyc)=4 Then DropWeapon(cyc,1,0)
  If pAnimTim(cyc)>6 Then ChangeAnim(cyc,0)
 EndIf
 ;throw weapon
 If pAnim(cyc)=22
  If pAnimTim(cyc)=0 
   Animate p(cyc),3,3.5,pSeq(cyc,22),5
   weapGravity#(pWeapon(cyc))=1.0
  EndIf
  If pAnimTim(cyc)=6 Then ProduceSound(p(cyc),sSwing,22050,0)
  If pAnimTim(cyc)=<11
   If cThrow(cyc)=1 Or pControl(cyc)=0 Then weapGravity#(pWeapon(cyc))=weapGravity#(pWeapon(cyc))+0.25 
  EndIf
  If pAnimTim(cyc)=11 Then ThrowWeapon(cyc)
  If pAnimTim(cyc)>21 Then ChangeAnim(cyc,0)
 EndIf
 ;pick up shield
 If pAnim(cyc)=23
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,3.0,pSeq(cyc,23),5
  If pAnimTim(cyc)=<11
   RotateEntity pPivot(cyc),0,pA#(cyc),0
   MoveEntity pPivot(cyc),0,0,0.3
   pStepTim(cyc)=pStepTim(cyc)+Rnd(0,1)
  EndIf
  If pAnimTim(cyc)=5 Then ProduceSound(p(cyc),sSwing,22050,0.1)
  If pAnimTim(cyc)=11 And pScar(cyc,6)=<4 And pScar(cyc,5)=<4 And pScar(cyc,4)=<4
   For v=1 To no_weaps
    range=weapSize#(weapType(v))+5
    If weapState(v)=1 And weapStyle(weapType(v))=2 And pShield(cyc)=0 And weapCarrier(v)=0 And pY#(cyc)=>weapY#(v)-15 And pY#(cyc)=<weapY#(v)+15
     If LimbProximity(pLimb(cyc,6),weapX#(v),weapZ#(v),range) Or WeaponProximity(cyc,v,range) 
	  ProduceSound(p(cyc),sShuffle(Rnd(1,3)),44100,0)
	  ProduceSound(weap(v),weapSound(weapType(v)),22050,0.5)
	  CreateSpurt(weapX#(v),weapY#(v)+1,weapZ#(v),2,10,5) 
	  AttainWeapon(cyc,v)
	 EndIf
	EndIf
   Next
  EndIf
  If pAnimTim(cyc)>20 Then ChangeAnim(cyc,0)
 EndIf
 ;drop shield
 If pAnim(cyc)=24
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2.0,pSeq(cyc,24),10
  If pAnimTim(cyc)=4 Then DropWeapon(cyc,2,0)
  If pAnimTim(cyc)>6 Then ChangeAnim(cyc,0)
 EndIf
 ;asess technology
 If pAnim(cyc)=25
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,Rnd(0.5,1.0),pSeq(cyc,25),15
  If pAnimTim(cyc)>10
   randy=Rnd(0,80)
   If Isolated(cyc,30)=0 Then randy=Rnd(0,40)
   If Isolated(cyc,20)=0 Then randy=Rnd(0,20)
   If Isolated(cyc,10)=0 Then randy=Rnd(0,10)
   If randy=0 Or pAnimTim(cyc)>80 Or pTech(cyc,weapType(pWeapon(cyc)))=1
    pTech(cyc,weapType(pWeapon(cyc)))=1
    ChangeAnim(cyc,0)
   EndIf
  EndIf
 EndIf
 ;plant mine
 If pAnim(cyc)=26
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2.0,pSeq(cyc,26),5
  If pAnimTim(cyc)=10 Then ProduceSound(p(cyc),sShuffle(Rnd(1,3)),44100,0)
  If pAnimTim(cyc)=20 
   ProduceSound(p(cyc),sMine,22050,0)
   v=pWeapon(cyc)
   Animate weap(v),3,1.0,0,1
   weapMineTim(v)=1
   DropWeapon(cyc,1,0)
   limb=pLimb(cyc,19)
   PositionEntity weap(v),EntityX(limb,1),EntityY(limb,1),EntityZ(limb,1)
   weapGravity#(v)=0 : weapFlight#(v)=0
  EndIf
  If pAnimTim(cyc)>30
   If pControl(cyc)=0 Then pAgenda(cyc)=0 : pNowhere(cyc)=99
   ChangeAnim(cyc,0)
  EndIf
 EndIf
 ;snatch weapon
 If pAnim(cyc)=27
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,3.5,pSeq(cyc,27),5 : pSting(cyc)=1
  If pAnimTim(cyc)=<15
   RotateEntity pPivot(cyc),0,pA#(cyc),0
   MoveEntity pPivot(cyc),0,0,0.5
   pStepTim(cyc)=pStepTim(cyc)+Rnd(0,1)
  EndIf                                                                    
  If pAnimTim(cyc)=6 Then ProduceSound(p(cyc),sSwing,22050,Rnd(0.2,0.5))
  If pAnimTim(cyc)=>9 And pAnimTim(cyc)=<13 And pScar(cyc,19)=<4 And pScar(cyc,18)=<4 And pScar(cyc,17)=<4 And pSting(cyc)=1
   For v=1 To no_plays
    w=0
    If pShield(v)>0 Then w=pShield(v)
    If pWeapon(v)>0 Then w=pWeapon(v)
    If w>0 And cyc<>v And AttackViable(v)=>1 And AttackViable(v)=<2 And pSting(cyc)=1
     If LimbProximity(pLimb(cyc,19),EntityX(pLimb(v,19),1),EntityZ(pLimb(v,19),1),6)
      ProduceSound(p(v),sImpact(Rnd(4,5)),22050,0)
      ProduceSound(p(v),sPain(Rnd(1,8)),22050,0)
      CreateSpurt(EntityX(pLimb(v,19),1),EntityY(pLimb(v,19),1)-5,EntityZ(pLimb(v,19),1),2,10,4)
      pHurtA#(v)=pA#(cyc) : pStagger#(v)=0.6
      ChangeAnim(v,71)   
      ProduceSound(p(cyc),sShuffle(Rnd(1,3)),44100,0)
	  ProduceSound(p(v),weapSound(weapType(w)),22050,0)
	  randy=Rnd(0,2)
      If randy=<1
       HideEntity FindChild(p(v),weapFile$(weapType(w)))
       AttainWeapon(cyc,w)
       If weapStyle(weapType(w))<>2 Then pWeapon(v)=0 
       If weapStyle(weapType(w))=2 Then pShield(v)=0 
      EndIf
      If randy=2 Then DropWeapon(v,0,0)
      pSting(cyc)=0
     EndIf
    EndIf
   Next
  EndIf
  If pAnimTim(cyc)>21
   If pWeapon(cyc)>0 And weapTech(weapType(pWeapon(cyc)))<0 And charType(pChar(cyc))=>10 Then ChangeAnim(cyc,25)
   If pWeapon(cyc)>0 And weapTech(weapType(pWeapon(cyc)))>0 And charType(pChar(cyc))<10 Then ChangeAnim(cyc,25)
   If pAnim(cyc)=27 Then ChangeAnim(cyc,0)
  EndIf
 EndIf
 ;----------- 30-40: HAND-2-HAND ATTACKS ----------
 ;upper punch
 If pAnim(cyc)=30
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,4.0,pSeq(cyc,30),5 : pSting(cyc)=1
  If pAnimTim(cyc)=3 Then ProduceSound(p(cyc),sSwing,22050,Rnd(0.1,0.3))
  If pAnimTim(cyc)=<15
   RotateEntity pPivot(cyc),0,pA#(cyc),0
   MoveEntity pPivot(cyc),0,0,0.5
   pStepTim(cyc)=pStepTim(cyc)+Rnd(0,1)
  EndIf
  If pAnimTim(cyc)=>4 And pAnimTim(cyc)=<10 And pScar(cyc,18)=<4 And pSting(cyc)=1
   For v=1 To no_plays
    range=pAnimTim(cyc)-3
    If cyc<>v And pTeam(cyc)<>pTeam(v) And InProximity(cyc,v,15+range) And pY#(cyc)>pY#(v)-30 And pY#(cyc)<pY#(v)+5 And AttackViable(v)=1 And pSting(cyc)=1
     contact=InRange(cyc,v,range)
     If contact>0
      blocked=0
      randy=Rnd(0,10)
      If randy=<7+(pShield(v)*2) And pAnim(v)=>74 And pAnim(v)=<76 And InLine(v,p(cyc),90) Then blocked=1
      If blocked=0
       ProduceSound(p(v),sImpact(Rnd(1,2)),22050,0)
       ProduceSound(p(v),sPain(Rnd(1,8)),22050,0)
       CreateSpurt(pX#(v),pY#(cyc)+22,pZ#(v),2,10,99)
       ScarLimb(v,1,10)
       ChangeAnim(v,70) : pDT(v)=(150-pHealth(v))*2
       pHealth(v)=pHealth(v)-1 : pHP(v)=pHP(v)-Rnd(1,2)
      EndIf
      If blocked=1 
       If pWeapon(v)>0 And pShield(v)=0 Then ProduceSound(p(v),weapSound(weapType(pWeapon(v))),22050,0) : DropWeapon(v,1,10)
       If pShield(v)>0 Then ProduceSound(p(v),weapSound(weapType(pShield(v))),22050,0) : ScarWeapon(pShield(v),10) : DropWeapon(v,2,10)
       ProduceSound(p(v),sImpact(Rnd(4,5)),22050,0)
       CreateSpurt(pX#(v),pY#(cyc)+22,pZ#(v),2,10,4)
       For limb=4 To 29
        If pWeapon(v)=0 And pShield(v)=0 Then ScarLimb(v,limb,10)
       Next
       pHP(v)=pHP(v)-Rnd(0,1)
      EndIf
      WeaponImpact(cyc,v,blocked)
      pHurtA#(v)=pA#(cyc) : pStagger#(v)=(8-contact)*0.2
      If pStagger#(v)<0.2 Then pStagger#(v)=0.2 
      pSting(cyc)=0
     EndIf
    EndIf
   Next
  EndIf
  If pAnimTim(cyc)>18 Then ChangeAnim(cyc,0)
  If pWeapon(cyc)>0 And (weapStyle(weapType(pWeapon(cyc)))=1 Or weapStyle(weapType(pWeapon(cyc)))=7) Then ChangeAnim(cyc,40)
 EndIf
 ;lower kick
 If pAnim(cyc)=31
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,3.5,pSeq(cyc,31),8 : pSting(cyc)=1
  If pAnimTim(cyc)=2 Then ProduceSound(p(cyc),sSwing,22050,Rnd(0.1,0.3))
  If pAnimTim(cyc)=<18
   RotateEntity pPivot(cyc),0,pA#(cyc),0
   MoveEntity pPivot(cyc),0,0,0.5
   pStepTim(cyc)=pStepTim(cyc)+Rnd(0,1)
  EndIf
  If pAnimTim(cyc)=>4 And pAnimTim(cyc)=<10 And pScar(cyc,32)=<4 And pSting(cyc)=1
   For v=1 To no_plays
    range=pAnimTim(cyc)
    If range>7 Then range=7
    If cyc<>v And pTeam(cyc)<>pTeam(v) And InProximity(cyc,v,15+range) And pY#(cyc)>pY#(v)-15 And pY#(cyc)<pY#(v)+15 And AttackViable(v)=>1 And AttackViable(v)=<2 And pSting(cyc)=1
     contact=InRange(cyc,v,range)
     If contact>0
      blocked=0
      randy=Rnd(0,10)
      If randy=<7+(pShield(v)*2) And pAnim(v)=>74 And pAnim(v)=<76 And InLine(v,p(cyc),90) Then blocked=1
      If blocked=0
       ProduceSound(p(v),sImpact(Rnd(4,5)),22050,0)
       ProduceSound(p(v),sPain(Rnd(1,8)),22050,0)
       CreateSpurt(pX#(v),pY#(cyc)+15,pZ#(v),2,10,99)
       ScarArea(v,pX#(v),pY#(cyc)+15,pZ#(v),10)
       ChangeAnim(v,71) : pDT(v)=(150-pHealth(v))*2
       pHealth(v)=pHealth(v)-1 : pHP(v)=pHP(v)-1    
      EndIf
      If blocked=1
       If pWeapon(v)>0 And pShield(v)=0 Then ProduceSound(p(v),weapSound(weapType(pWeapon(v))),22050,0) : DropWeapon(v,1,10)
       If pShield(v)>0 Then ProduceSound(p(v),weapSound(weapType(pShield(v))),22050,0) : ScarWeapon(pShield(v),10) : DropWeapon(v,2,10)
       ProduceSound(p(v),sImpact(Rnd(4,5)),22050,0)
       CreateSpurt(pX#(v),pY#(cyc)+15,pZ#(v),2,10,4)
       For limb=4 To 29
        If pWeapon(v)=0 And pShield(v)=0 Then ScarLimb(v,limb,10)
       Next
       pHP(v)=pHP(v)-Rnd(0,1)
      EndIf
      pHurtA#(v)=pA#(cyc) : pStagger#(v)=(8-contact)*0.3
      If pStagger#(v)<0.3 Then pStagger#(v)=0.3
      pSting(cyc)=0
     EndIf
    EndIf
   Next
  EndIf
  If pAnimTim(cyc)>22 Then ChangeAnim(cyc,1)
  If pWeapon(cyc)>0 And (weapStyle(weapType(pWeapon(cyc)))=1 Or weapStyle(weapType(pWeapon(cyc)))=7) Then ChangeAnim(cyc,41)
 EndIf
 ;stomp
 If pAnim(cyc)=32
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,3.0,pSeq(cyc,32),5 : pSting(cyc)=1
  If pAnimTim(cyc)=3 Then ProduceSound(p(cyc),sSwing,22050,Rnd(0.1,0.3))
  If pAnimTim(cyc)=<12 And InProximity(cyc,pFoc(cyc),10)=0
   RotateEntity pPivot(cyc),0,pA#(cyc),0
   MoveEntity pPivot(cyc),0,0,0.5
  EndIf
  If pAnimTim(cyc)=>7 And pAnimTim(cyc)=<11 And pScar(cyc,35)=<4 And pSting(cyc)=1
   ;For v=1 To no_plays 
   v=pFoc(cyc)
    If cyc<>v And pTeam(cyc)<>pTeam(v) And InProximity(cyc,v,25) And pY#(cyc)>pY#(v)-15 And pY#(cyc)<pY#(v)+15 And AttackViable(v)=3 And pSting(cyc)=1
     contact=InRange(cyc,v,6)
     If contact>0
      ProduceSound(p(v),sImpact(Rnd(4,5)),22050,0)
      If pHealth(v)>0 Then ProduceSound(p(v),sPain(Rnd(1,8)),22050,0)
      limb=pLimb(cyc,36)
      CreateSpurt(EntityX(limb,1),pY#(v),EntityZ(limb,1),2,10,99)
      ScarArea(v,EntityX(limb,1),pY#(v),EntityZ(limb,1),10)
      GroundReaction(v) : pDT(v)=pDT(v)-10
      pHealth(v)=pHealth(v)-1
      pSting(cyc)=0
     EndIf
    EndIf
   ;Next
  EndIf
  If pAnimTim(cyc)>18 Then ChangeAnim(cyc,0)
  If pWeapon(cyc)>0 And (weapStyle(weapType(pWeapon(cyc)))=<1 Or weapStyle(weapType(pWeapon(cyc)))=7) Then ChangeAnim(cyc,42) 
 EndIf
 ;big attack
 If pAnim(cyc)=33
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,3.0,pSeq(cyc,33),10 : pSting(cyc)=1
  If pAnimTim(cyc)=5 Then ProduceSound(p(cyc),sSwing,22050,Rnd(0.3,0.5))
  If pAnimTim(cyc)=<16
   RotateEntity pPivot(cyc),0,pA#(cyc),0
   MoveEntity pPivot(cyc),0,0,0.5
   pStepTim(cyc)=pStepTim(cyc)+Rnd(0,1)
  EndIf
  If pAnimTim(cyc)=>10 And pAnimTim(cyc)=<14 And (pScar(cyc,18)=<4 Or pScar(cyc,5)=<4) And pSting(cyc)=1
   For v=1 To no_plays
    range=pAnimTim(cyc)-8
    If range>5 Then range=5
    If pWeapon(cyc)>0 Or pShield(cyc)>0 Then range=range+1
    If cyc<>v And pTeam(cyc)<>pTeam(v) And InProximity(cyc,v,15+range) And pY#(cyc)>pY#(v)-30 And pY#(cyc)<pY#(v)+15 And AttackViable(v)=>1 And AttackViable(v)=<2 And pSting(cyc)=1
     contact=InRange(cyc,v,range)
     If contact>0
      blocked=0
      randy=Rnd(0,10)
      If randy=<5+(pShield(v)*2) And pAnim(v)=>74 And pAnim(v)=<76 And InLine(v,p(cyc),90) Then blocked=1
      If blocked=0
       ProduceSound(p(v),sImpact(3),22050,0)
       ProduceSound(p(v),sPain(Rnd(1,8)),22050,1)
       impactY#=pY#(cyc)+20
       If impactY#>EntityY(pLimb(v,1),1) Then impactY#=EntityY(pLimb(v,1),1) 
       CreateSpurt(pX#(v),impactY#,pZ#(v),2,10,99)
       ScarLimb(v,1,10)
       ChangeAnim(v,70) : pDT(v)=(200-pHealth(v))*2
       pHealth(v)=pHealth(v)-2 : pHP(v)=pHP(v)-Rnd(3,5)
      EndIf
      If blocked=1
       If pWeapon(v)>0 And pShield(v)=0 Then ProduceSound(p(v),weapSound(weapType(pWeapon(v))),22050,0) : DropWeapon(v,1,10)
       If pShield(v)>0 Then ProduceSound(p(v),weapSound(weapType(pShield(v))),22050,0) : ScarWeapon(pShield(v),10) : DropWeapon(v,2,10)
       ProduceSound(p(v),sImpact(6),22050,0)
       impactY#=pY#(cyc)+20
       If impactY#>EntityY(pLimb(v,1),1) Then impactY#=EntityY(pLimb(v,1),1) 
       CreateSpurt(pX#(v),impactY#,pZ#(v),2,10,4)
       For limb=4 To 29
        If pWeapon(v)=0 And pShield(v)=0 Then ScarLimb(v,limb,10)
       Next
       If pWeapon(v)=0 And pShield(v)=0 Then pHealth(v)=pHealth(v)-1
       pHP(v)=pHP(v)-1
      EndIf
      WeaponImpact(cyc,v,blocked)
      pHurtA#(v)=pA#(cyc) : pStagger#(v)=(8-contact)*0.2
      If pStagger#(v)<0.2 Then pStagger#(v)=0.2
      pSting(cyc)=0
     EndIf
    EndIf
   Next
  EndIf
  If pAnimTim(cyc)>23 Then ChangeAnim(cyc,0)
  If pWeapon(cyc)>0 And (weapStyle(weapType(pWeapon(cyc)))=1 Or weapStyle(weapType(pWeapon(cyc)))=7) Then ChangeAnim(cyc,43)
 EndIf
 ;rear attack
 If pAnim(cyc)=34
  If pAnimTim(cyc)=0
   Animate p(cyc),3,4.0,pSeq(cyc,34),10
   For v=1 To no_plays
    pMultiSting(cyc,v)=1
   Next
  EndIf
  If pAnimTim(cyc)=5 Then ProduceSound(p(cyc),sSwing,22050,Rnd(0.3,0.5))
  If pAnimTim(cyc)=>5 And pAnimTim(cyc)=<16
   RotateEntity pPivot(cyc),0,pA#(cyc),0
   MoveEntity pPivot(cyc),0,0,-1.0
   pStepTim(cyc)=pStepTim(cyc)+Rnd(0,1)
  EndIf
  If pAnimTim(cyc)=>7 And pAnimTim(cyc)=<17 And pScar(cyc,18)=<4
   For v=1 To no_plays
    range=pAnimTim(cyc)-8
    If range>5 Then range=5
    If cyc<>v And LimbProximity(pLimb(cyc,18),pX#(v),pZ#(v),8) And pY#(cyc)>pY#(v)-30 And pY#(cyc)<pY#(v)+5 And AttackViable(v)=1 And pMultiSting(cyc,v)=1
     blocked=0
     randy=Rnd(0,10)
     If randy=<5+(pShield(v)*2) And pAnim(v)=>74 And pAnim(v)=<76 And InLine(v,p(cyc),90) Then blocked=1
     If blocked=0
      ProduceSound(p(v),sImpact(3),22050,0)
      ProduceSound(p(v),sPain(Rnd(1,8)),22050,1)
      limb=pLimb(cyc,18)
      CreateSpurt(EntityX(limb,1),pY#(cyc)+20,EntityZ(limb,1),2,10,99)
      ScarLimb(v,1,10)
      ChangeAnim(v,70) : pDT(v)=(200-pHealth(v))*2
      pHealth(v)=pHealth(v)-2 : pHP(v)=pHP(v)-Rnd(3,5)
     EndIf
     If blocked=1
      If pWeapon(v)>0 And pShield(v)=0 Then ProduceSound(p(v),weapSound(weapType(pWeapon(v))),22050,0) : DropWeapon(v,1,10)
      If pShield(v)>0 Then ProduceSound(p(v),weapSound(weapType(pShield(v))),22050,0) : ScarWeapon(pShield(v),10) : DropWeapon(v,2,10)
      ProduceSound(p(v),sImpact(6),22050,0)
      CreateSpurt(pX#(v),pY#(cyc)+20,pZ#(v),2,10,4)
      For limb=4 To 29
       If pWeapon(v)=0 And pShield(v)=0 Then ScarLimb(v,limb,10)
      Next
      If pWeapon(v)=0 And pShield(v)=0 Then pHealth(v)=pHealth(v)-1
      pHP(v)=pHP(v)-1
     EndIf
     WeaponImpact(cyc,v,blocked)
     pHurtA#(v)=pA#(v)+180 : pStagger#(v)=1.2
     pMultiSting(cyc,v)=0
    EndIf
   Next
  EndIf
  If pAnimTim(cyc)>27 Then SharpTransition(cyc,1,180) : ChangeAnim(cyc,0)
  If pWeapon(cyc)>0 And weapStyle(weapType(pWeapon(cyc)))=1 Then ChangeAnim(cyc,44) 
 EndIf
 ;rising punch
 If pAnim(cyc)=35
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,3.0,pSeq(cyc,35),5 : pSting(cyc)=1
  If pAnimTim(cyc)=3 Then ProduceSound(p(cyc),sSwing,22050,Rnd(0.1,0.3))
  If pAnimTim(cyc)=<15
   RotateEntity pPivot(cyc),0,pA#(cyc),0
   MoveEntity pPivot(cyc),0,0,0.2
   pStepTim(cyc)=pStepTim(cyc)+Rnd(0,1)
  EndIf
  If pAnimTim(cyc)=>6 And pAnimTim(cyc)=<11 And pScar(cyc,18)=<4 And pSting(cyc)=1
   For v=1 To no_plays
    range=pAnimTim(cyc)-3
    If range>6 Then range=6
    If cyc<>v And pTeam(cyc)<>pTeam(v) And InProximity(cyc,v,15+range) And pY#(cyc)>pY#(v)-15 And pY#(cyc)<pY#(v)+15 And AttackViable(v)=>1 And AttackViable(v)=<2 And pSting(cyc)=1
     contact=InRange(cyc,v,range)
     If contact>0
      blocked=0
      randy=Rnd(0,10)
      If randy=<7+(pShield(v)*2) And pAnim(v)=>74 And pAnim(v)=<76 And InLine(v,p(cyc),90) Then blocked=1
      If blocked=0
       ProduceSound(p(v),sImpact(Rnd(4,5)),22050,0)
       ProduceSound(p(v),sPain(Rnd(1,8)),22050,0)
       CreateSpurt(pX#(v),pY#(cyc)+15,pZ#(v),2,10,99)
       ScarArea(v,pX#(v),pY#(cyc)+15,pZ#(v),10)
       ChangeAnim(v,71) : pDT(v)=(150-pHealth(v))*2
       pHealth(v)=pHealth(v)-1 : pHP(v)=pHP(v)-1
      EndIf
      If blocked=1
       If pWeapon(v)>0 And pShield(v)=0 Then ProduceSound(p(v),weapSound(weapType(pWeapon(v))),22050,0) : DropWeapon(v,1,10)
       If pShield(v)>0 Then ProduceSound(p(v),weapSound(weapType(pShield(v))),22050,0) : ScarWeapon(pShield(v),10) : DropWeapon(v,2,10)
       ProduceSound(p(v),sImpact(Rnd(4,5)),22050,0)
       CreateSpurt(pX#(v),pY#(cyc)+15,pZ#(v),2,10,4)
       For limb=4 To 29
        If pWeapon(v)=0 And pShield(v)=0 Then ScarLimb(v,limb,10)
       Next
       pHP(v)=pHP(v)-Rnd(0,1)
      EndIf
      WeaponImpact(cyc,v,blocked)
      pHurtA#(v)=pA#(cyc) : pStagger#(v)=(8-contact)*0.2
      If pStagger#(v)<0.2 Then pStagger#(v)=0.2
      pSting(cyc)=0
     EndIf
    EndIf
   Next
  EndIf
  If pAnimTim(cyc)>25 Then ChangeAnim(cyc,1)
  If pWeapon(cyc)>0 And (weapStyle(weapType(pWeapon(cyc)))=1 Or weapStyle(weapType(pWeapon(cyc)))=7) Then ChangeAnim(cyc,41)
 EndIf
 ;----------- 40-50: SWORD ATTACKS ----------
 ;upper swing
 If pAnim(cyc)=40
  anim=40
  If weapStyle(weapType(pWeapon(cyc)))=7 Then anim=51
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,4.0,pSeq(cyc,anim),5 : pSting(cyc)=1
  If pAnimTim(cyc)=3 Then ProduceSound(p(cyc),sSwing,22050,0)
  If pAnimTim(cyc)=<11
   RotateEntity pPivot(cyc),0,pA#(cyc),0
   MoveEntity pPivot(cyc),0,0,0.4
   pStepTim(cyc)=pStepTim(cyc)+Rnd(0,1)
  EndIf
  If pAnimTim(cyc)=>5 And pAnimTim(cyc)=<9 And pSting(cyc)=1
   For v=1 To no_plays
    range=weapRange#(weapType(pWeapon(cyc)))
    If cyc<>v And pTeam(cyc)<>pTeam(v) And InProximity(cyc,v,20+range) And pY#(cyc)>pY#(v)-30 And pY#(cyc)<pY#(v)+15 And AttackViable(v)=>1 And AttackViable(v)=<2 And pSting(cyc)=1
     contact=InRange(cyc,v,range)
     If contact>0
      blocked=0
      randy=Rnd(0,10)
      If randy=<7+(pShield(v)*2) And pAnim(v)=>74 And pAnim(v)=<76 And InLine(v,p(cyc),90) Then blocked=1
      If blocked=0
       ProduceSound(p(v),weapSound(weapType(pWeapon(cyc))),22050,1)
       If weapStyle(weapType(pWeapon(cyc)))=7 Then ProduceSound(p(v),sArrow,22050,1) 
       ProduceSound(p(v),sPain(Rnd(1,8)),22050,0)
       CreateSpurt(pX#(v),pY#(cyc)+20,pZ#(v),2,10,99)
       ScarArea(v,pX#(v),pY#(cyc)+20,pZ#(v),optHealth)
       If CountScars(v)=>2 Then ScarWeapon(pWeapon(cyc),5) : CreatePool(pX#(v),pZ#(v),Rnd(2.0,8.0),1,1) 
       ChangeAnim(v,70) : pDT(v)=(150-pHealth(v))*2
       pDT(v)=pDT(v)+(weapDamage(weapType(pWeapon(cyc)))*10)
       pHealth(v)=pHealth(v)-Rnd(1,weapDamage(weapType(pWeapon(cyc))))
       pHP(v)=pHP(v)-Rnd(1,weapDamage(weapType(pWeapon(cyc))))   
      EndIf
      If blocked=1
       If pWeapon(v)>0 And pShield(v)=0 Then ProduceSound(p(v),weapSound(weapType(pWeapon(v))),22050,0) : DropWeapon(v,1,10)
       If pShield(v)>0 Then ProduceSound(p(v),weapSound(weapType(pShield(v))),22050,0) : ScarWeapon(pShield(v),5) : DropWeapon(v,2,10)
       ProduceSound(p(v),weapSound(weapType(pWeapon(cyc))),22050,0)
       ProduceSound(p(v),sImpact(Rnd(4,5)),22050,0)
       CreateSpurt(pX#(v),pY#(cyc)+20,pZ#(v),2,10,4)
       For limb=4 To 29
        If pWeapon(v)=0 And pShield(v)=0 Then ScarLimb(v,limb,10)
       Next
       If pWeapon(v)=0 And pShield(v)=0 Then pHealth(v)=pHealth(v)-1
       pHP(v)=pHP(v)-Rnd(0,1)
      EndIf
      pHurtA#(v)=pA#(cyc) : pStagger#(v)=(range-contact)*0.2
      If pStagger#(v)<0.2 Then pStagger#(v)=0.2
      pSting(cyc)=0
     EndIf
    EndIf
   Next
  EndIf
  If pAnimTim(cyc)>18 Then ChangeAnim(cyc,0)
 EndIf
 ;lower swing
 If pAnim(cyc)=41
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,4.0,pSeq(cyc,41),5 : pSting(cyc)=1
  If pAnimTim(cyc)=3 Then ProduceSound(p(cyc),sSwing,22050,0)
  If pAnimTim(cyc)=<11
   RotateEntity pPivot(cyc),0,pA#(cyc),0
   MoveEntity pPivot(cyc),0,0,0.4
   pStepTim(cyc)=pStepTim(cyc)+Rnd(0,1)
  EndIf
  If pAnimTim(cyc)=>5 And pAnimTim(cyc)=<9 And pSting(cyc)=1
   For v=1 To no_plays
    range=weapRange#(weapType(pWeapon(cyc)))-1
    If cyc<>v And pTeam(cyc)<>pTeam(v) And InProximity(cyc,v,20+range) And pY#(cyc)>pY#(v)-15 And pY#(cyc)<pY#(v)+15 And AttackViable(v)=>1 And AttackViable(v)=<2 And pSting(cyc)=1
     contact=InRange(cyc,v,range)
     If contact>0
      blocked=0
      randy=Rnd(0,10)
      If randy=<7+(pShield(v)*2) And pAnim(v)=>74 And pAnim(v)=<76 And InLine(v,p(cyc),90) Then blocked=1
      If blocked=0
       ProduceSound(p(v),weapSound(weapType(pWeapon(cyc))),22050,1)
        If weapStyle(weapType(pWeapon(cyc)))=7 Then ProduceSound(p(v),sArrow,22050,1)
       ProduceSound(p(v),sPain(Rnd(1,8)),22050,0)
       CreateSpurt(pX#(v),pY#(cyc)+10,pZ#(v),2,10,99)
       ScarArea(v,pX#(v),pY#(cyc)+10,pZ#(v),optHealth)
       If CountScars(v)=>2 Then ScarWeapon(pWeapon(cyc),5) : CreatePool(pX#(v),pZ#(v),Rnd(2.0,8.0),1,1) 
       ChangeAnim(v,71) : pDT(v)=(150-pHealth(v))*2
       pDT(v)=pDT(v)+(weapDamage(weapType(pWeapon(cyc)))*10)
       pHealth(v)=pHealth(v)-Rnd(1,weapDamage(weapType(pWeapon(cyc))))
       pHP(v)=pHP(v)-Rnd(1,weapDamage(weapType(pWeapon(cyc))))   
      EndIf
      If blocked=1
       If pWeapon(v)>0 And pShield(v)=0 Then ProduceSound(p(v),weapSound(weapType(pWeapon(v))),22050,0) : DropWeapon(v,1,10)
       If pShield(v)>0 Then ProduceSound(p(v),weapSound(weapType(pShield(v))),22050,0) : ScarWeapon(pShield(v),5) : DropWeapon(v,2,10)
       ProduceSound(p(v),weapSound(weapType(pWeapon(cyc))),22050,0)
       ProduceSound(p(v),sImpact(Rnd(4,5)),22050,0)
       CreateSpurt(pX#(v),pY#(cyc)+10,pZ#(v),2,10,4)
       For limb=4 To 29
        If pWeapon(v)=0 And pShield(v)=0 Then ScarLimb(v,limb,10)
       Next
       If pWeapon(v)=0 And pShield(v)=0 Then pHealth(v)=pHealth(v)-1
       pHP(v)=pHP(v)-Rnd(0,1)
      EndIf
      pHurtA#(v)=pA#(cyc) : pStagger#(v)=(range-contact)*0.2
      If pStagger#(v)<0.2 Then pStagger#(v)=0.2
      pSting(cyc)=0
     EndIf
    EndIf
   Next
  EndIf
  If pAnimTim(cyc)>20 Then ChangeAnim(cyc,1)
 EndIf
 ;ground swing
 If pAnim(cyc)=42
  anim=42
  If weapStyle(weapType(pWeapon(cyc)))=7 Then anim=52
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,3.5,pSeq(cyc,anim),10 : pSting(cyc)=1
  If pAnimTim(cyc)=4 Then ProduceSound(p(cyc),sSwing,22050,0)
  If pAnimTim(cyc)=<14 And InProximity(cyc,pFoc(cyc),15)=0
   RotateEntity pPivot(cyc),0,pA#(cyc),0
   MoveEntity pPivot(cyc),0,0,0.3
  EndIf
  If pAnimTim(cyc)=>10 And pAnimTim(cyc)=<15 And pSting(cyc)=1
   ;For v=1 To no_plays 
   v=pFoc(cyc)
    If cyc<>v And pTeam(cyc)<>pTeam(v) And pY#(cyc)>pY#(v)-15 And pY#(cyc)<pY#(v)+15 And AttackViable(v)=3 And pSting(cyc)=1
     range=weapRange#(weapType(pWeapon(cyc)))+(weapRange#(weapType(pWeapon(cyc)))/3)
     If LimbProximity(FindChild(p(cyc),weapFile$(weapType(pWeapon(cyc)))),pX#(v),pZ#(v),range) Or LimbProximity(pLimb(cyc,19),pX#(v),pZ#(v),range/2)
      ProduceSound(p(v),weapSound(weapType(pWeapon(cyc))),22050,1)
      If weapStyle(weapType(pWeapon(cyc)))=7 Then ProduceSound(p(v),sArrow,22050,1) 
      If pHealth(v)>0 Then ProduceSound(p(v),sPain(Rnd(1,8)),22050,0)
      limb=FindChild(p(cyc),weapFile$(weapType(pWeapon(cyc))))
      CreateSpurt(pX#(v),pY#(v),pZ#(v),3,10,99)
      ScarArea(v,pX#(v),pY#(v),pZ#(v),optHealth)
      If CountScars(v)=>2 Then ScarWeapon(pWeapon(cyc),5) : CreatePool(pX#(v),pZ#(v),Rnd(2.0,8.0),1,1) 
      GroundReaction(v) : pDT(v)=pDT(v)-10
      pHealth(v)=pHealth(v)-weapDamage(weapType(pWeapon(cyc)))
      pSting(cyc)=0
     EndIf
    EndIf
   ;Next
  EndIf
  If pAnimTim(cyc)>22 Then ChangeAnim(cyc,0)
 EndIf
 ;big swing
 If pAnim(cyc)=43
  anim=43
  If weapStyle(weapType(pWeapon(cyc)))=7 Then anim=53
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,3.0,pSeq(cyc,anim),10 : pSting(cyc)=1
  If pAnimTim(cyc)=5 Then ProduceSound(p(cyc),sSwing,22050,0)
  If pAnimTim(cyc)=<16
   RotateEntity pPivot(cyc),0,pA#(cyc),0
   MoveEntity pPivot(cyc),0,0,0.4
   pStepTim(cyc)=pStepTim(cyc)+Rnd(0,1)
  EndIf
  If pAnimTim(cyc)=>10 And pAnimTim(cyc)=<15 And pSting(cyc)=1
   For v=1 To no_plays
    range=weapRange#(weapType(pWeapon(cyc)))
    If cyc<>v And pTeam(cyc)<>pTeam(v) And InProximity(cyc,v,20+range) And pY#(cyc)>pY#(v)-30 And pY#(cyc)<pY#(v)+15 And AttackViable(v)=>1 And AttackViable(v)=<2 And pSting(cyc)=1
     contact=InRange(cyc,v,range)
     If contact>0
      blocked=0
      randy=Rnd(0,10)
      If randy=<5+(pShield(v)*2) And pAnim(v)=>74 And pAnim(v)=<76 And InLine(v,p(cyc),90) Then blocked=1
      If blocked=0
       ProduceSound(p(v),weapSound(weapType(pWeapon(cyc))),22050,1)
       If weapStyle(weapType(pWeapon(cyc)))=7 Then ProduceSound(p(v),sArrow,22050,1) 
       ProduceSound(p(v),sImpact(3),22050,0)
       ProduceSound(p(v),sPain(Rnd(1,8)),22050,1)
       impactY#=pY#(cyc)+20
       If impactY#>EntityY(pLimb(v,1),1) Then impactY#=EntityY(pLimb(v,1),1)
       CreateSpurt(pX#(v),impactY#,pZ#(v),2,10,99) 
       ScarArea(v,pX#(v),impactY#,pZ#(v),optHealth)
       If CountScars(v)=>2 Then ScarWeapon(pWeapon(cyc),5) : CreatePool(pX#(v),pZ#(v),Rnd(2.0,8.0),1,1) 
       ChangeAnim(v,70) : pDT(v)=(200-pHealth(v))*2
       pDT(v)=pDT(v)+(weapDamage(weapType(pWeapon(cyc)))*10)
       pHealth(v)=pHealth(v)-weapDamage(weapType(pWeapon(cyc)))
       pHP(v)=pHP(v)-weapDamage(weapType(pWeapon(cyc)))
      EndIf
      If blocked=1
       If pWeapon(v)>0 And pShield(v)=0 Then ProduceSound(p(v),weapSound(weapType(pWeapon(v))),22050,0) : DropWeapon(v,1,10)
       If pShield(v)>0 Then ProduceSound(p(v),weapSound(weapType(pShield(v))),22050,0) : ScarWeapon(pShield(v),5) : DropWeapon(v,2,10)
       ProduceSound(p(v),weapSound(weapType(pWeapon(cyc))),22050,0)
       ProduceSound(p(v),sImpact(6),22050,0)
       impactY#=pY#(cyc)+20
       If impactY#>EntityY(pLimb(v,1),1) Then impactY#=EntityY(pLimb(v,1),1) 
       CreateSpurt(pX#(v),impactY#,pZ#(v),2,10,4)
       For limb=4 To 29
        If pWeapon(v)=0 And pShield(v)=0 Then ScarLimb(v,limb,10)
       Next
       If pWeapon(v)=0 And pShield(v)=0 Then pHealth(v)=pHealth(v)-1
       pHP(v)=pHP(v)-1
      EndIf
      pHurtA#(v)=pA#(cyc) : pStagger#(v)=(range-contact)*0.2
      If pStagger#(v)<0.2 Then pStagger#(v)=0.2
      pSting(cyc)=0
     EndIf
    EndIf
   Next
  EndIf
  If pAnimTim(cyc)>26 Then ChangeAnim(cyc,0)
 EndIf
 ;rear swing
 If pAnim(cyc)=44
  If pAnimTim(cyc)=0
   Animate p(cyc),3,4.0,pSeq(cyc,44),10
   For v=1 To no_plays
    pMultiSting(cyc,v)=1
   Next
  EndIf
  If pAnimTim(cyc)=5 Then ProduceSound(p(cyc),sSwing,22050,0)
  If pAnimTim(cyc)=>5 And pAnimTim(cyc)=<16
   RotateEntity pPivot(cyc),0,pA#(cyc),0
   MoveEntity pPivot(cyc),0,0,-1.0
   pStepTim(cyc)=pStepTim(cyc)+Rnd(0,1)
  EndIf
  If pAnimTim(cyc)=>7 And pAnimTim(cyc)=<20
   For v=1 To no_plays
    If cyc<>v And pY#(cyc)>pY#(v)-30 And pY#(cyc)<pY#(v)+5 And AttackViable(v)=1 And pMultiSting(cyc,v)=1
     If LimbProximity(FindChild(p(cyc),weapFile$(weapType(pWeapon(cyc)))),pX#(v),pZ#(v),8) Or LimbProximity(pLimb(cyc,18),pX#(v),pZ#(v),8) Or LimbProximity(pLimb(cyc,19),pX#(v),pZ#(v),8)
      blocked=0
      randy=Rnd(0,10)
      If randy=<5+(pShield(v)*2) And pAnim(v)=>74 And pAnim(v)=<76 And InLine(v,p(cyc),90) Then blocked=1
      If blocked=0
       ProduceSound(p(v),weapSound(weapType(pWeapon(cyc))),22050,1)
       If weapStyle(weapType(pWeapon(cyc)))=7 Then ProduceSound(p(v),sArrow,22050,1) 
       ProduceSound(p(v),sImpact(3),22050,0)
       ProduceSound(p(v),sPain(Rnd(1,8)),22050,1)
       CreateSpurt(pX#(v),pY#(cyc)+20,pZ#(v),2,10,99)
       ScarArea(v,pX#(v),pY#(cyc)+20,pZ#(v),optHealth)
       If CountScars(v)=>2 Then ScarWeapon(pWeapon(cyc),5) : CreatePool(pX#(v),pZ#(v),Rnd(2.0,8.0),1,1) 
       ChangeAnim(v,70) : pDT(v)=(200-pHealth(v))*2
       pDT(v)=pDT(v)+(weapDamage(weapType(pWeapon(cyc)))*10)
       pHealth(v)=pHealth(v)-weapDamage(weapType(pWeapon(cyc)))
       pHP(v)=pHP(v)-weapDamage(weapType(pWeapon(cyc)))
      EndIf
      If blocked=1
       If pWeapon(v)>0 And pShield(v)=0 Then ProduceSound(p(v),weapSound(weapType(pWeapon(v))),22050,0) : DropWeapon(v,1,10)
       If pShield(v)>0 Then ProduceSound(p(v),weapSound(weapType(pShield(v))),22050,0) : ScarWeapon(pShield(v),5) : DropWeapon(v,2,10)
       ProduceSound(p(v),weapSound(weapType(pWeapon(cyc))),22050,1)
       ProduceSound(p(v),sImpact(6),22050,0)
       CreateSpurt(pX#(v),pY#(cyc)+20,pZ#(v),2,10,4)
       For limb=4 To 29
        If pWeapon(v)=0 And pShield(v)=0 Then ScarLimb(v,limb,10)
       Next
       If pWeapon(v)=0 And pShield(v)=0 Then pHealth(v)=pHealth(v)-1
       pHP(v)=pHP(v)-1
      EndIf
      pHurtA#(v)=pA#(v)+180 : pStagger#(v)=1.2
      pMultiSting(cyc,v)=0
     EndIf
    EndIf
   Next
  EndIf
  If pAnimTim(cyc)>27 Then SharpTransition(cyc,1,180) : ChangeAnim(cyc,0)
 EndIf
 ;----------- 50-60: ARCHERY ATTACKS ----------
 ;fire arrow
 If pAnim(cyc)=50
  If pAnimTim(cyc)=0 
   Animate p(cyc),3,3.0,pSeq(cyc,50),5 
   If pControl(cyc)=0 Then pCharge#(cyc)=Rnd(0.0,3.0) Else pCharge#(cyc)=3.0
  EndIf
  If pAnimTim(cyc)=<15 And (cAttack(cyc)=1 Or pControl(cyc)=0) Then pCharge#(cyc)=pCharge#(cyc)+0.5
  If pAnimTim(cyc)=10 Then ProduceSound(p(cyc),sString,22050,pCharge#(cyc)/15)
  If pAnimTim(cyc)=15
   If weapAmmo(pWeapon(cyc))=0 Then ProduceSound(p(cyc),sSwing,22050,pCharge#(cyc)/20)
   If weapAmmo(pWeapon(cyc))>0 Then ProduceSound(p(cyc),sSwing,22050,pCharge#(cyc)/10) : FireArrow(cyc)
  EndIf
  If pAnimTim(cyc)>35 Then ChangeAnim(cyc,0)
 EndIf
 ;----------- 60-70: GUN ATTACKS ----------
 ;fire machine gun
 If pAnim(cyc)=60
  anim=62
  If pShield(cyc)>0 Then anim=63
  If pAnimTim(cyc)=0 Then Animate p(cyc),1,1.5,pSeq(cyc,anim),5 : pFireTim(cyc)=0
  pFireTim(cyc)=pFireTim(cyc)+1
  If pFireTim(cyc)=5
   ProduceSound(p(cyc),sShot(Rnd(1,2)),22050,0)
   flame=FindChild(p(cyc),"FlameA")
   CreateParticle(EntityX(flame,1),EntityY(flame,1),EntityZ(flame,1),2)
  EndIf
  If pFireTim(cyc)=6 Then FireBullet(cyc)
  If pFireTim(cyc)=>7 Then pFireTim(cyc)=1
  endTim=10
  If pControl(cyc)=0 Then endTim=20
  If pAnimTim(cyc)>endTim And (cAttack(cyc)=0 Or InProximity(cyc,pFoc(cyc),20)) Then ChangeAnim(cyc,0)
  If weapClip(pWeapon(cyc))=0 Then ChangeAnim(cyc,62)
 EndIf
 ;fire pistol
 If pAnim(cyc)=61
  If pAnimTim(cyc)=0 Then Animate p(cyc),1,1.5,pSeq(cyc,64),5 : pFireTim(cyc)=0
  pFireTim(cyc)=pFireTim(cyc)+1
  If pFireTim(cyc)=5
   ProduceSound(p(cyc),sShot(Rnd(1,2)),22050,1)
   flame=FindChild(p(cyc),"FlameB")
   CreateParticle(EntityX(flame,1),EntityY(flame,1),EntityZ(flame,1),2)
  EndIf
  If pFireTim(cyc)=6 Then FireBullet(cyc)
  If pFireTim(cyc)=>7 Then pFireTim(cyc)=-5
  endTim=10
  If pControl(cyc)=0 Then endTim=20
  If pAnimTim(cyc)>endTim And (cAttack(cyc)=0 Or InProximity(cyc,pFoc(cyc),20)) Then ChangeAnim(cyc,0)
  If weapClip(pWeapon(cyc))=0 Then ChangeAnim(cyc,62)
 EndIf
 ;reload
 If pAnim(cyc)=62
  If pAnimTim(cyc)=0 Then Animate p(cyc),1,3.0,pSeq(cyc,65),5
  If pAnimTim(cyc)=13
   ProduceSound(p(cyc),sReload,22050,0)
   weapClip(pWeapon(cyc))=Rnd(1,10)
   If weapClip(pWeapon(cyc))>weapAmmo(pWeapon(cyc)) Then weapClip(pWeapon(cyc))=weapAmmo(pWeapon(cyc))
  EndIf
  If pAnimTim(cyc)>28 
   ChangeAnim(cyc,0)
   If pControl(cyc)=0 And weapClip(pWeapon(cyc))=0 Then ChangeAnim(cyc,21)
  EndIf
 EndIf
 ;----------- 70-80: HURTING & BLOCKING ----------
 ;upper hurt
 If pAnim(cyc)=70
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,Rnd(1.0,2.0),pSeq(cyc,70),5
  pStagger#(cyc)=pStagger#(cyc)-0.04
  If pAnimTim(cyc)=<10 And pStagger#(cyc)>0
   RotateEntity pPivot(cyc),0,pHurtA#(cyc),0
   MoveEntity pPivot(cyc),0,0,pStagger#(cyc)
   pStepTim(cyc)=pStepTim(cyc)+Rnd(0,1)
  EndIf
  If pAnimTim(cyc)>5
   randy=Rnd(0,50)
   If randy=0 And DirPressed(cyc) Then ChangeAnim(cyc,0)
   If randy=<1 And ActionPressed(cyc) Then ChangeAnim(cyc,0)
  EndIf
  If pAnimTim(cyc)>25 Then ChangeAnim(cyc,0)
  DropWeapon(cyc,0,20)
 EndIf
 ;lower hurt
 If pAnim(cyc)=71
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,Rnd(1.5,2.5),pSeq(cyc,71),5
  pStagger#(cyc)=pStagger#(cyc)-0.04
  If pAnimTim(cyc)=<10 And pStagger#(cyc)>0
   RotateEntity pPivot(cyc),0,pHurtA#(cyc),0
   MoveEntity pPivot(cyc),0,0,pStagger#(cyc)
   pStepTim(cyc)=pStepTim(cyc)+Rnd(0,1)
  EndIf
  If pAnimTim(cyc)>5
   randy=Rnd(0,50)
   If randy=0 And DirPressed(cyc) Then ChangeAnim(cyc,0)
   If randy=<1 And ActionPressed(cyc) Then ChangeAnim(cyc,0)
  EndIf
  If pAnimTim(cyc)>25 Then ChangeAnim(cyc,0)
  DropWeapon(cyc,0,20)
 EndIf
 ;ground hurt (on back)
 If pAnim(cyc)=72
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,Rnd(1.5,2.5),pSeq(cyc,72),5
  randy=Rnd(0,100)
  If randy=0 And pAnimTim(cyc)>5 Then ChangeAnim(cyc,81)
  If pDT(cyc)=<0 And (DirPressed(cyc) Or ActionPressed(cyc) Or pHealth(cyc)=<0) Then ChangeAnim(cyc,81) 
  If pAnimTim(cyc)>24 Then ChangeAnim(cyc,81)
  DropWeapon(cyc,0,5)
  RiskChoking(cyc,20)
 EndIf
 ;ground hurt (on front)
 If pAnim(cyc)=73
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,Rnd(1.5,2.5),pSeq(cyc,73),5
  randy=Rnd(0,100)
  If randy=0 And pAnimTim(cyc)>5 Then ChangeAnim(cyc,84)
  If pDT(cyc)=<0 And (DirPressed(cyc) Or ActionPressed(cyc) Or pHealth(cyc)=<0) Then ChangeAnim(cyc,84)
  If pAnimTim(cyc)>28 Then ChangeAnim(cyc,84)
  DropWeapon(cyc,0,5)
  RiskChoking(cyc,20)
 EndIf
 ;upper block
 If pAnim(cyc)=74
  anim=74 : threat=FindThreat(cyc)
  If pWeapon(cyc)>0 Then anim=76
  If pShield(cyc)>0 Then anim=78
  If pAnimTim(cyc)=0 Or anim<>pState(cyc)
   Animate p(cyc),1,Rnd(0.2,0.5),pSeq(cyc,anim),6
   pState(cyc)=anim
  EndIf
  pStagger#(cyc)=pStagger#(cyc)-0.1
  If pStagger#(cyc)>0
   RotateEntity pPivot(cyc),0,pHurtA#(cyc),0
   MoveEntity pPivot(cyc),0,0,pStagger#(cyc)
   pStepTim(cyc)=pStepTim(cyc)+Rnd(0,1)
  EndIf
  If pAnimTim(cyc)>5 And pStagger#(cyc)=<0 
   If cDefend(cyc)=0 Or cAttack(cyc)=1 Then ChangeAnim(cyc,0)
  EndIf
  If DirPressed(cyc) And threat<>2 Then ChangeAnim(cyc,76)
  If threat=2 Then ChangeAnim(cyc,75)
 EndIf
 ;lower block
 If pAnim(cyc)=75
  anim=75 : threat=FindThreat(cyc)
  If pWeapon(cyc)>0 Then anim=77
  If pShield(cyc)>0 Then anim=79
  If pAnimTim(cyc)=0 Or anim<>pState(cyc)
   Animate p(cyc),1,Rnd(0.2,0.5),pSeq(cyc,anim),6
   pState(cyc)=anim
  EndIf
  pStagger#(cyc)=pStagger#(cyc)-0.1
  If pStagger#(cyc)>0
   RotateEntity pPivot(cyc),0,pHurtA#(cyc),0
   MoveEntity pPivot(cyc),0,0,pStagger#(cyc)
   pStepTim(cyc)=pStepTim(cyc)+Rnd(0,1)
  EndIf
  If pAnimTim(cyc)>5 And pStagger#(cyc)=<0 
   If cDefend(cyc)=0 Or cAttack(cyc)=1 Then ChangeAnim(cyc,1)
  EndIf
  If DirPressed(cyc) And threat<>2 Then ChangeAnim(cyc,76)
 EndIf
 ;running block
 If pAnim(cyc)=76
  threat=FindThreat(cyc)
  anim=15 : transition=5
  If pWeapon(cyc)>0 Then anim=16
  If pShield(cyc)>0 Then anim=17
  speeder#=pSpeed#(cyc)*2.0
  If speeder#<3.0 Then speeder#=3.0
  If pOldAnim(cyc)=75 Then transition=10
  If pAnimTim(cyc)=0 Or anim<>pState(cyc)
   Animate p(cyc),1,speeder#,pSeq(cyc,anim),transition
   pState(cyc)=anim
  EndIf
  pStagger#(cyc)=pStagger#(cyc)-0.1
  If pStagger#(cyc)>0
   RotateEntity pPivot(cyc),0,pHurtA#(cyc),0
   MoveEntity pPivot(cyc),0,0,pStagger#(cyc)
   pStepTim(cyc)=pStepTim(cyc)+Rnd(0,1)
  EndIf
  If DirPressed(cyc) And pStagger#(cyc)=<0
   pTA#(cyc)=RequestAngle#(cyc)
   RotateEntity pPivot(cyc),0,pTA#(cyc),0
   MoveEntity pPivot(cyc),0,0,pSpeed#(cyc)-(pSpeed#(cyc)/3)
  EndIf
  If pAnimTim(cyc)>5 And pStagger#(cyc)=<0
   If DirPressed(cyc)=0 Or cDefend(cyc)=0 Or cAttack(cyc)=1 Then pTA#(cyc)=pA#(cyc) : ChangeAnim(cyc,0)
  EndIf
  If threat=2 Then ChangeAnim(cyc,75)
  pStepTim(cyc)=pStepTim(cyc)+1
 EndIf
 ;----------- 80-90: FALLING & RISING ----------
 ;fall onto back
 If pAnim(cyc)=80
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2.0,pSeq(cyc,80),10 : pStagger#(cyc)=1.75
  pStagger#(cyc)=pStagger#(cyc)-0.04
  If pAnimTim(cyc)=<30 And pStagger#(cyc)>0
   RotateEntity pPivot(cyc),0,pA#(cyc),0
   MoveEntity pPivot(cyc),0,0,-pStagger#(cyc)
   pStepTim(cyc)=pStepTim(cyc)+Rnd(0,1)
  EndIf
  If pAnimTim(cyc)=22
   ProduceSound(p(cyc),sFall,22050,0)
   ProduceSound(p(cyc),sPain(Rnd(1,8)),22050,0)
   ScarArea(cyc,0,0,0,10)
   FindSmashes(cyc)
   RiskInjury(cyc,200)
  EndIf
  If pAnimTim(cyc)>45 Then ChangeAnim(cyc,81)
  DropWeapon(cyc,0,20)
 EndIf
 ;lying on back
 If pAnim(cyc)=81
  If pOldAnim(cyc)=72 Then transition=10 Else transition=5
  If pAnimTim(cyc)=0 Or pHealth(cyc)=<0 Then Animate p(cyc),1,Rnd(0.1,0.4),pSeq(cyc,81),transition
  If pDT(cyc)=<0 And pHealth(cyc)>0
   If DirPressed(cyc) Or ActionPressed(cyc) Then ChangeAnim(cyc,82)
  EndIf
  RiskChoking(cyc,20)
 EndIf
 ;get up off back
 If pAnim(cyc)=82
  If pAnimTim(cyc)=0 
   pAnimSpeed#(cyc)=Rnd(2.0,4.0)
   If pInjured(cyc)>0 Then pAnimSpeed#(cyc)=2.0
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,82),5
  EndIf
  If pAnimTim(cyc)=Int(25/pAnimSpeed#(cyc)) Or pAnimTim(cyc)=Int(55/pAnimSpeed#(cyc)) Then ProduceSound(p(cyc),sShuffle(Rnd(1,3)),44100,0.5)
  If pAnimTim(cyc)=Int(85/pAnimSpeed#(cyc)) 
   pStepTim(cyc)=99
   If cAttack(cyc)=0 And pControl(cyc)=0 And InProximity(cyc,pFoc(cyc),20) 
    If AttackViable(pFoc(cyc))=>1 And AttackViable(pFoc(cyc))=<2 Then cAttack(cyc)=Rnd(0,1)
   EndIf
   If cAttack(cyc)=1 Or cDefend(cyc)=1
    SharpTransition(cyc,2,90)
    If cAttack(cyc)=1 Then ChangeAnim(cyc,35)
    If cDefend(cyc)=1 Then ChangeAnim(cyc,75)
   EndIf
  EndIf
  If pAnimTim(cyc)>Int(115/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,0)
  If unitHealth(charType(pChar(cyc)))=<0 Then pHP(cyc)=Rnd(1,10)
  If unitHealth(charType(pChar(cyc)))=1 Then pHP(cyc)=Rnd(5,15)
 EndIf 
 ;fall onto front (turn)
 If pAnim(cyc)=83
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2.0,pSeq(cyc,83),10 : pStagger#(cyc)=1.5
  pStagger#(cyc)=pStagger#(cyc)-0.025
  If pAnimTim(cyc)=<35 And pStagger#(cyc)>0
   RotateEntity pPivot(cyc),0,pA#(cyc),0
   MoveEntity pPivot(cyc),0,0,-pStagger#(cyc)
   pStepTim(cyc)=pStepTim(cyc)+Rnd(0,1)
  EndIf
  If pAnimTim(cyc)=22
   ProduceSound(p(cyc),sFall,22050,0)
   ProduceSound(p(cyc),sPain(Rnd(1,8)),22050,0)
   ScarArea(cyc,0,0,0,10)
   FindSmashes(cyc)
   RiskInjury(cyc,200)
  EndIf
  If pAnimTim(cyc)>50 Then ChangeAnim(cyc,84)
  DropWeapon(cyc,0,20)
 EndIf
 ;lying on front
 If pAnim(cyc)=84
  If pOldAnim(cyc)=73 Then transition=10 Else transition=5
  If pAnimTim(cyc)=0 Or pHealth(cyc)=<0 Then Animate p(cyc),1,Rnd(0.1,0.4),pSeq(cyc,84),transition
  If pDT(cyc)=<0 And pHealth(cyc)>0
   If DirPressed(cyc) Or ActionPressed(cyc) Then SharpTransition(cyc,85,180) : ChangeAnim(cyc,85)
  EndIf
  RiskChoking(cyc,20)
 EndIf
 ;get up off front
 If pAnim(cyc)=85
  If pAnimTim(cyc)=0 
   pAnimSpeed#(cyc)=Rnd(2.0,4.0)
   If pInjured(cyc)>0 Then pAnimSpeed#(cyc)=2.0
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,85),5
  EndIf
  If pAnimTim(cyc)=Int(25/pAnimSpeed#(cyc)) Then ProduceSound(p(cyc),sShuffle(Rnd(1,3)),44100,0.5)
  If pAnimTim(cyc)=Int(55/pAnimSpeed#(cyc))
   pStepTim(cyc)=99
   If cAttack(cyc)=0 And pControl(cyc)=0 And InProximity(cyc,pFoc(cyc),20) 
    If AttackViable(pFoc(cyc))=>1 And AttackViable(pFoc(cyc))=<2 Then cAttack(cyc)=Rnd(0,1)
   EndIf
   If cAttack(cyc)=1 Then ChangeAnim(cyc,35)
   If cDefend(cyc)=1 Then ChangeAnim(cyc,75)
  EndIf
  If pAnimTim(cyc)>Int(75/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,0)
  If unitHealth(charType(pChar(cyc)))=<0 Then pHP(cyc)=Rnd(1,10)
  If unitHealth(charType(pChar(cyc)))=1 Then pHP(cyc)=Rnd(5,15)
 EndIf 
 ;fall onto front (direct)
 If pAnim(cyc)=86
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,2.5,pSeq(cyc,86),10 : pStagger#(cyc)=1.0
  pStagger#(cyc)=pStagger#(cyc)-0.01
  If pAnimTim(cyc)=<35 And pStagger#(cyc)>0
   RotateEntity pPivot(cyc),0,pA#(cyc),0
   MoveEntity pPivot(cyc),0,0,pStagger#(cyc)
   pStepTim(cyc)=pStepTim(cyc)+Rnd(0,1)
  EndIf
  If pAnimTim(cyc)=21
   ProduceSound(p(cyc),sFall,22050,0)
   ProduceSound(p(cyc),sPain(Rnd(1,8)),22050,0)
   ScarArea(cyc,0,0,0,10)
   FindSmashes(cyc) 
   RiskInjury(cyc,200)
  EndIf
  If pAnimTim(cyc)>45 Then SharpTransition(cyc,84,180) : ChangeAnim(cyc,84) 
  DropWeapon(cyc,0,20)
 EndIf
 ;falling from a height
 If pAnim(cyc)=87
  If pAnimTim(cyc)=0
   Animate p(cyc),1,Rnd(0.5,1.0),pSeq(cyc,87),5
   If pGravity#(cyc)<0 Then pGravity#(cyc)=0
  EndIf
  If DirPressed(cyc) Then pTA#(cyc)=RequestAngle#(cyc)
  RotateEntity pPivot(cyc),0,pA#(cyc),0
  MoveEntity pPivot(cyc),0,0,1.0
  If pY#(cyc)<pGround#(cyc)+5 
   ProduceSound(p(cyc),sThud,22050,0)
   CreateSpurt(pX#(cyc),pY#(cyc),pZ#(cyc),5,5,4)
   If gotim>0 And pGravity#(cyc)<-3.0 Then pHP(cyc)=pHP(cyc)-1
   If gotim>0 And pGravity#(cyc)=<-10.0 Then pHP(cyc)=0 : pHealth(cyc)=pHealth(cyc)-1
   ChangeAnim(cyc,88)
  EndIf
  If pY#(cyc)<0 And pOldY#(cyc)>0
   ProduceSound(p(cyc),sSplash(Rnd(1,2)),11025,0)
   CreateSpurt(pX#(cyc),-3,pZ#(cyc),5,10,6)
  EndIf
 EndIf
 ;landing from a fall
 If pAnim(cyc)=88
  If pAnimTim(cyc)=0 Then Animate p(cyc),1,3.0,pSeq(cyc,88),5
  If pAnimTim(cyc)=10 Then pStepTim(cyc)=99
  If (pAnimTim(cyc)>10 And pHP(cyc)=<0) Or pAnimTim(cyc)>20 Then ChangeAnim(cyc,0)
 EndIf 
 ;----------- 90-100: GESTURES ----------
 ;celebration
 If pAnim(cyc)=90
  If pAnimTim(cyc)=0 Then Animate p(cyc),1,Rnd(0.5,1.25),pSeq(cyc,90),10
 EndIf
 ;attack
 If pAnim(cyc)=91
  If pAnimTim(cyc)=0 Then Animate p(cyc),1,1.0,pSeq(cyc,91),10
  For v=1 To no_plays
   If pTeam(v)=pTeam(cyc)
    pTacticTim(v,1)=300-(GetDistance#(pX#(cyc),pZ#(cyc),pX#(v),pZ#(v))/2)
    pTacticTim(v,2)=0 : pTacticTim(v,3)=0 : pTacticTim(v,4)=0
   EndIf
  Next
  If pAnimTim(cyc)>20 
   If cTactic(cyc)=0 Or cAttack(cyc)=0 Then ChangeAnim(cyc,0)
  EndIf
 EndIf
 ;retreat
 If pAnim(cyc)=92
  If pAnimTim(cyc)=0 Then Animate p(cyc),1,1.0,pSeq(cyc,92),10
  For v=1 To no_plays
   If pTeam(v)=pTeam(cyc)
    pTacticTim(v,2)=300-(GetDistance#(pX#(cyc),pZ#(cyc),pX#(v),pZ#(v))/2)
    pTacticTim(v,1)=0 : pTacticTim(v,3)=0 : pTacticTim(v,4)=0
   EndIf
  Next
  If pAnimTim(cyc)>20 
   If cTactic(cyc)=0 Or cDefend(cyc)=0 Then ChangeAnim(cyc,0)
  EndIf
 EndIf
 ;follow me
 If pAnim(cyc)=93
  If pAnimTim(cyc)=0 Then Animate p(cyc),1,1.0,pSeq(cyc,93),10
  For v=1 To no_plays
   If pTeam(v)=pTeam(cyc)
    pTacticTim(v,3)=300-(GetDistance#(pX#(cyc),pZ#(cyc),pX#(v),pZ#(v))/2)
    pTacticTim(v,1)=0 : pTacticTim(v,2)=0 : pTacticTim(v,4)=0
   EndIf
  Next
  If pAnimTim(cyc)>20 
   If cTactic(cyc)=0 Or cThrow(cyc)=0 Then ChangeAnim(cyc,0)
  EndIf
 EndIf
 ;tool up
 If pAnim(cyc)=94
  If pAnimTim(cyc)=0 Then Animate p(cyc),1,1.0,pSeq(cyc,94),10
  For v=1 To no_plays
   If pTeam(v)=pTeam(cyc)
    pTacticTim(v,4)=300-(GetDistance#(pX#(cyc),pZ#(cyc),pX#(v),pZ#(v))/2)
    pTacticTim(v,1)=0 : pTacticTim(v,2)=0 : pTacticTim(v,3)=0
   EndIf
  Next
  If pAnimTim(cyc)>20 
   If cTactic(cyc)=0 Or cPickUp(cyc)=0 Then ChangeAnim(cyc,0)
  EndIf
 EndIf
 ;first aid
 If pAnim(cyc)=95
  v=pDoctor(cyc)
  If pAnimTim(cyc)=0 Then Animate p(cyc),1,1.0,pSeq(cyc,95),10
  If InProximity(cyc,v,15)=0
   RotateEntity pPivot(cyc),0,pA#(cyc),0
   MoveEntity pPivot(cyc),0,0,0.05
  EndIf
  If pAnimTim(cyc)>5 
   randy=Rnd(0,5)
   If randy=0 And pHealth(v)>0 And pHealth(v)<pHealthLimit(v)
    ProduceSound(p(cyc),sShuffle(Rnd(1,3)),44010,0)
    pHealth(v)=pHealth(v)+1
    pDT(v)=pDT(v)-5
    limb=Rnd(1,40)
    If pScar(v,limb)=>2 And pScar(v,limb)=<4 Then pScar(v,limb)=pScar(v,limb)-1 
   EndIf
  EndIf
  If pAnimTim(cyc)>10
   If pControl(cyc)>0 And (DirPressed(cyc) Or ActionPressed(cyc)) Then ChangeAnim(cyc,1)
   If pControl(cyc)=0 And Isolated(cyc,30)=0 Then ChangeAnim(cyc,1)
   If AttackViable(v)<>3 Or pHealth(v)=<0 Or pHealth(v)=>pHealthLimit(v) Then ChangeAnim(cyc,1)
   If pAnim(cyc)=1 And pControl(cyc)=0 Then pAgenda(cyc)=0 : pNowhere(cyc)=99
  EndIf
  DropWeapon(cyc,0,1)
 EndIf
 ;INCREMENTATION
 pAnimTim(cyc)=pAnimTim(cyc)+1
End Function

;--------------------------------------------------------------
;////////////////// RELATED FUNCTIONS /////////////////////////
;--------------------------------------------------------------

;CHANGE ANIMATION
Function ChangeAnim(cyc,anim)
 pOldAnim(cyc)=pAnim(cyc)
 pAnim(cyc)=anim
 If pOldAnim(cyc)>anim Then pAnimTim(cyc)=-1 Else pAnimTim(cyc)=0
End Function

;IMMEDIATE TRANSITION
Function SharpTransition(cyc,anim,offset#)
 ;honour current co-ords
 pX#(cyc)=EntityX(pLimb(cyc,30),1)
 pZ#(cyc)=EntityZ(pLimb(cyc,30),1)
 If offset#=0 Then pA#(cyc)=EntityYaw(pLimb(cyc,30),1)
 If offset#>0 Then pA#(cyc)=pA#(cyc)+offset# 
 pA#(cyc)=CleanAngle#(pA#(cyc)) 
 pTA#(cyc)=pA#(cyc)
 ;update old values
 pOldX#(cyc)=pX#(cyc) : pOldZ#(cyc)=pZ#(cyc)
 ;immediate transition 
 Animate p(cyc),1,1,pSeq(cyc,anim),0
End Function

;POINT BODY
Function PointBody(cyc,entity)
 ;identify limbs involved
 limb=pLimb(cyc,3)
 source=pLimb(cyc,30)
 ;stabilize and point
 RotateEntity limb,EntityPitch(source),EntityYaw(source),EntityRoll(source) 
 PointEntity limb,entity
 If pAnim(cyc)=50 ;bow & arrow
  RotateEntity limb,EntityPitch(limb),EntityYaw(limb)+62,EntityRoll(limb)
  If AttackViable(pFoc(cyc))=3 Then RotateEntity limb,EntityPitch(limb)+10,EntityYaw(limb),EntityRoll(limb)
 EndIf
 If pAnim(cyc)=60 ;machine gun
  RotateEntity limb,EntityPitch(limb)+5,EntityYaw(limb)-40,EntityRoll(limb)
  If AttackViable(pFoc(cyc))=3 Then RotateEntity limb,EntityPitch(limb)+10,EntityYaw(limb),EntityRoll(limb)
 EndIf
 If pAnim(cyc)=61 ;pistol
  RotateEntity limb,EntityPitch(limb)+10,EntityYaw(limb)+36,EntityRoll(limb)
  If AttackViable(pFoc(cyc))=3 Then RotateEntity limb,EntityPitch(limb)+15,EntityYaw(limb),EntityRoll(limb)
 EndIf 
 ;X limitations
 If EntityPitch(limb)<EntityPitch(source)-50 Then RotateEntity limb,EntityPitch(source)-50,EntityYaw(limb),EntityRoll(limb)
 If EntityPitch(limb)>EntityPitch(source)+60 Then RotateEntity limb,EntityPitch(source)+60,EntityYaw(limb),EntityRoll(limb)
 ;Y limitations
 If EntityYaw(limb)<EntityYaw(source)-40 Then RotateEntity limb,EntityPitch(limb),EntityYaw(source)-40,EntityRoll(limb)
 If EntityYaw(limb)>EntityYaw(source)+40 Then RotateEntity limb,EntityPitch(limb),EntityYaw(source)+40,EntityRoll(limb) 
 ;Z limitations
 RotateEntity limb,EntityPitch(limb),EntityYaw(limb),0
End Function

;POINT ARM
Function PointArm(cyc,entity)
 ;identify limbs involved
 limb=pLimb(cyc,17)
 source=pLimb(cyc,3)
 ;stabilize and point
 RotateEntity limb,EntityPitch(source),EntityYaw(source),EntityRoll(source) 
 PointEntity limb,entity
 RotateEntity limb,EntityPitch(limb)-85,EntityYaw(limb),EntityRoll(limb)
 ;X limitations
 If EntityPitch(limb)<EntityPitch(source)-65 Then RotateEntity limb,EntityPitch(source)-65,EntityYaw(limb),EntityRoll(limb)
 If EntityPitch(limb)>EntityPitch(source)+125 Then RotateEntity limb,EntityPitch(source)+125,EntityYaw(limb),EntityRoll(limb)
 ;Y limitations
 If EntityYaw(limb)<EntityYaw(source)-125 Then RotateEntity limb,EntityPitch(limb),EntityYaw(source)-125,EntityRoll(limb)
 If EntityYaw(limb)>EntityYaw(source)+15 Then RotateEntity limb,EntityPitch(limb),EntityYaw(source)+15,EntityRoll(limb) 
 ;Z limitations
 RotateEntity limb,EntityPitch(limb),EntityYaw(limb),0
End Function

;POINT HEAD
Function PointHead(cyc,entity)
 ;identify limbs involved
 limb=pLimb(cyc,1)
 source=pLimb(cyc,3)
 ;stabilize and point
 RotateEntity limb,EntityPitch(source),EntityYaw(source),EntityRoll(source) 
 PointEntity limb,entity
 ;X limitations
 If EntityPitch(limb)<EntityPitch(source)-60 Then RotateEntity limb,EntityPitch(source)-60,EntityYaw(limb),EntityRoll(limb)
 If EntityPitch(limb)>EntityPitch(source)+10 Then RotateEntity limb,EntityPitch(source)+10,EntityYaw(limb),EntityRoll(limb)
 ;Y limitations
 If EntityYaw(limb)<EntityYaw(source)-45 Then RotateEntity limb,EntityPitch(limb),EntityYaw(source)-45,EntityRoll(limb)
 If EntityYaw(limb)>EntityYaw(source)+45 Then RotateEntity limb,EntityPitch(limb),EntityYaw(source)+45,EntityRoll(limb) 
 ;Z limitations
 RotateEntity limb,EntityPitch(limb),EntityYaw(limb),0
 ;preserve long hair
 If FindChild(p(cyc),"Hair_Long")>0
  RotateEntity FindChild(p(cyc),"Hair_Long"),-EntityPitch(limb),-(EntityYaw(limb)-(EntityYaw(limb)/3)),-(EntityRoll(limb)/2)
  If EntityPitch(FindChild(p(cyc),"Hair_Long"))<EntityPitch(source)-10
   RotateEntity FindChild(p(cyc),"Hair_Long"),EntityPitch(source)-10,EntityYaw(FindChild(p(cyc),"Hair_Long")),EntityRoll(FindChild(p(cyc),"Hair_Long"))
  EndIf
 EndIf
End Function

;GRIMACE VIABLE?
Function GrimaceViable(cyc)
 viable=1
 If pAnim(cyc)<20 Then viable=0 ;movement
 If pAnim(cyc)=>74 And pAnim(cyc)=<76 Then viable=0 ;blocking
 If pAnim(cyc)=81 Or pAnim(cyc)=84 Then viable=0 ;lying
 Return viable
End Function

;TURN VIABLE?
Function TurnViable(cyc)
 viable=0
 If pAnim(cyc)<20 Or pAnim(cyc)=76 Then viable=1 ;movement states
 If pAnim(cyc)=22 And pWeapon(cyc)>0 
  If DirPressed(cyc)=0 Or pControl(cyc)=0 Then viable=1 ;mid-throw
 EndIf
 If pAnim(cyc)=27 And pWeapon(cyc)=0 Then viable=1 ;mid-snatch
 If pAnim(cyc)=>30 And pAnim(cyc)=<49 And pAnim(cyc)<>34 And pAnim(cyc)<>44
  If pSting(cyc)=1 Then viable=1 ;mid attack
 EndIf
 If pAnim(cyc)=50 Or pAnim(cyc)=60 Or pAnim(cyc)=61 Then viable=1 ;firing
 If pAnim(cyc)=>74 And pAnim(cyc)=<76 Then viable=1 ;blocking
 If pAnim(cyc)=87 Then viable=1 ;falling
 Return viable
End Function

;COLLAPSE VIABLE?
Function CollapseViable(cyc)
 viable=1
 If pAnim(cyc)=>72 And pAnim(cyc)=<73 Then viable=0 ;ground hurt
 If pAnim(cyc)=>80 And pAnim(cyc)=<89 Then viable=0 ;lying
 Return viable
End Function

;ATTACK VIABLE?
Function AttackViable(cyc) ;1=upper, 2=lower, 3=ground
 ;upper as standard
 viable=1
 ;lower variations
 If pAnim(cyc)=1 Or pAnim(cyc)=11 Then viable=2 ;kneeling
 If pAnim(cyc)=75 Then viable=2 ;lower block
 If pAnim(cyc)=95 Then viable=2 ;healing
 ;ground variations
 If pAnim(cyc)=72 Or pAnim(cyc)=73 Then viable=3 ;lying hurt
 If pAnim(cyc)=81 Or pAnim(cyc)=84 Then viable=3 ;lying
 ;exceptions
 If pAnim(cyc)=80 Or pAnim(cyc)=83 Or pAnim(cyc)=86 Then viable=0 ;falling
 If pAnim(cyc)=35 Or pAnim(cyc)=82 Or pAnim(cyc)=85 Then viable=0 ;getting up
 ;unavailable
 If pHidden(cyc)=1 Then viable=0
 Return viable
End Function

;GROUND HURT REACTION
Function GroundReaction(cyc)
 If pHealth(cyc)>0
  ;lying on back
  If pAnim(cyc)=72 Or pAnim(cyc)=81 Then ChangeAnim(cyc,72)
  ;lying on front
  If pAnim(cyc)=73 Or pAnim(cyc)=84 Then ChangeAnim(cyc,73)
 EndIf
End Function

;RISK CHOKING
Function RiskChoking(cyc,chance)
 randy=Rnd(0,chance)
 If randy=<0 And EntityY(pLimb(cyc,1),1)<0 And pHealth(cyc)>0
  ProduceSound(p(cyc),sChoke,22050,0)
  ProduceSound(p(cyc),sSplash(Rnd(1,2)),11025,Rnd(0.1,0.3))
  CreateSpurt(EntityX(pLimb(cyc,1),1),EntityY(pLimb(cyc,1),1)+1,EntityZ(pLimb(cyc,1),1),2,10,6)
  If pAnim(cyc)=81 Then ChangeAnim(cyc,72)
  If pAnim(cyc)=84 Then ChangeAnim(cyc,73)
  pHealth(cyc)=pHealth(cyc)-1
  pDT(cyc)=pDT(cyc)-5
 EndIf
End Function