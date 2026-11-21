;//////////////////////////////////////////////////////////////////////////////
;------------------------ JESUS PROJECT: PARTICLE EFFECTS ---------------------
;//////////////////////////////////////////////////////////////////////////////

;-----------------------------------------------------------------
;/////////////////////// PARTICLE EFFECTS ////////////////////////
;-----------------------------------------------------------------

;LOAD PARTICLE EFFECTS
Function LoadParticles()
 For cyc=1 To no_particles
  If cyc=<no_particles/2 Then part(cyc)=LoadSprite("World/Sprites/Particle.bmp") : partTexture(cyc)=1
  If cyc>no_particles/2 Then part(cyc)=LoadSprite("World/Sprites/Particle.bmp",2) : partTexture(cyc)=2 
  EntityFX part(cyc),9
  partState(cyc)=0
  HideEntity part(cyc)
 Next
 ;reset explosions
 For count=1 To no_explodes
  exTim(count)=0
 Next
End Function

;CREATE PARTICLE EFFECT
Function CreateParticle(x#,y#,z#,angle#,style)
If optFX>0 And (optGore>0 Or style<>6 Or style<>14 Or style<>15)
 ;get texture style
 require=1
 If style=6 Or style=12 Or style=13 Or style=14 Or style=15 Or style=23 Or style=25 Then require=2
 ;find empty spot
 cyc=0
 For count=1 To no_particles
  If partState(count)=0 And partTexture(count)=require Then cyc=count
 Next
 ;force spot!
 If cyc=0 
  Repeat
   cyc=Rnd(1,no_particles)
  Until partTexture(cyc)=require
 EndIf
 ;activate new particle
 If cyc>0
  partX#(cyc)=x# : partY#(cyc)=y# : partZ#(cyc)=z#
  If angle#=>0 Then partA#(cyc)=angle# Else partA#(cyc)=Rnd(0,360)
  ;unique traits
  partType(cyc)=style
  If partType(cyc)=1 ;fire
   randy=Rnd(0,4)
   If randy=<3 Then EntityColor part(cyc),220,Rnd(0,100),0
   If randy=4 Then EntityColor part(cyc),220,150,100
   partSize#(cyc)=Rnd#(4.0,8.0) : partFlight#(cyc)=0.3
   partGravity#(cyc)=Rnd#(1.0,2.0) : partWeight#(cyc)=0.15
   partAlpha#(cyc)=Rnd#(0.7,1.0) : partFade#(cyc)=0.05
  EndIf
  If partType(cyc)=2 ;light smoke
   randy=Rnd(0,100)
   EntityColor part(cyc),randy,randy,randy 
   partSize#(cyc)=Rnd#(1.0,4.0) : partFlight#(cyc)=0.3
   partGravity#(cyc)=0.5 : partWeight#(cyc)=0
   partAlpha#(cyc)=Rnd#(0.4,0.8) : partFade#(cyc)=0.01
  EndIf
  If partType(cyc)=3 ;red impact
   randy=Rnd(0,4)
   If randy=<3 Then EntityColor part(cyc),Rnd(50,200),0,0
   If randy=4 Then EntityColor part(cyc),Rnd(50,200),0,Rnd(50,200)
   partSize#(cyc)=Rnd#(1.0,5.0) : partFlight#(cyc)=0.2
   partGravity#(cyc)=Rnd#(0.5,1.0) : partWeight#(cyc)=0.1
   partAlpha#(cyc)=Rnd#(0.7,0.9) : partFade#(cyc)=0.04
  EndIf
  If partType(cyc)=4 ;yellow impact
   EntityColor part(cyc),Rnd(90,110),Rnd(70,90),Rnd(40,60)
   partSize#(cyc)=Rnd#(1.0,5.0) : partFlight#(cyc)=0.1
   partGravity#(cyc)=Rnd#(0.5,1.0) : partWeight#(cyc)=0.1
   partAlpha#(cyc)=Rnd#(0.6,0.8) : partFade#(cyc)=0.04
  EndIf
  If partType(cyc)=5 ;sweat spittle
   randy=Rnd(1,3)
   If randy=1 Then EntityColor part(cyc),200,200,200
   If randy=2 Then EntityColor part(cyc),230,200,100
   If randy=3 Then EntityColor part(cyc),150,200,250
   partSize#(cyc)=Rnd#(0.05,0.5) : partFlight#(cyc)=Rnd#(0.2,0.5)
   partGravity#(cyc)=Rnd#(1.0,2.0) : partWeight#(cyc)=0.15
   partAlpha#(cyc)=Rnd#(0.3,0.6) : partFade#(cyc)=0.01
  EndIf
  If partType(cyc)=6 ;blood spittle
   EntityColor part(cyc),255,0,0
   partSize#(cyc)=Rnd#(0.1,1.0) : partFlight#(cyc)=Rnd#(0.2,0.5)
   partGravity#(cyc)=Rnd#(1.0,2.0) : partWeight#(cyc)=0.2
   partAlpha#(cyc)=Rnd#(0.6,0.8) : partFade#(cyc)=0.015
  EndIf
  If partType(cyc)=7 ;dust
   EntityColor part(cyc),100,80,50 
   partSize#(cyc)=Rnd#(1.0,4.0) : partFlight#(cyc)=0.3
   partGravity#(cyc)=0.5 : partWeight#(cyc)=0.15
   partAlpha#(cyc)=Rnd#(0.2,0.5) : partFade#(cyc)=0.02 
  EndIf
  If partType(cyc)=8 ;water
   EntityColor part(cyc),40,60,80
   partSize#(cyc)=Rnd(2.0,6.0) : partFlight#(cyc)=0.1
   partGravity#(cyc)=0 : partWeight#(cyc)=0.01
   partAlpha#(cyc)=Rnd(0.3,0.6) : partFade#(cyc)=0.02
  EndIf
  If partType(cyc)=9 ;small fire
   randy=Rnd(0,4)
   If randy=<3 Then EntityColor part(cyc),220,Rnd(0,100),0
   If randy=4 Then EntityColor part(cyc),220,150,100
   partSize#(cyc)=Rnd#(1.0,4.0) : partFlight#(cyc)=0.3
   partGravity#(cyc)=Rnd#(0.75,1.25) : partWeight#(cyc)=0.15
   partAlpha#(cyc)=Rnd#(0.7,1.0) : partFade#(cyc)=0.075
  EndIf
  If partType(cyc)=10 ;multi-coloured spark
   randy=Rnd(0,4)
   If randy=0 Then EntityColor part(cyc),Rnd(100,250),Rnd(100,250),Rnd(100,250)
   If randy=1 Then EntityColor part(cyc),Rnd(150,250),50,50
   If randy=2 Then EntityColor part(cyc),50,Rnd(150,250),50
   If randy=3 Then EntityColor part(cyc),50,50,Rnd(150,250)
   If randy=4 Then EntityColor part(cyc),250,Rnd(100,250),Rnd(0,150)
   partSize#(cyc)=Rnd#(1.0,4.0) : partFlight#(cyc)=0.1
   partGravity#(cyc)=0.5 : partWeight#(cyc)=0.05
   partAlpha#(cyc)=Rnd#(0.4,0.8) : partFade#(cyc)=0.05
  EndIf
  If partType(cyc)=11 ;green mist
   EntityColor part(cyc),0,Rnd(100,225),0
   partSize#(cyc)=Rnd#(1.0,5.0) : partFlight#(cyc)=0.3
   partGravity#(cyc)=0.5 : partWeight#(cyc)=0.1
   partAlpha#(cyc)=Rnd#(0.7,1.0) : partFade#(cyc)=0.035
  EndIf
  If partType(cyc)=12 ;beer spit
   EntityColor part(cyc),Rnd(150,250),Rnd(50,200),0
   partSize#(cyc)=Rnd#(2.5,7.0) : partFlight#(cyc)=0.3
   partGravity#(cyc)=0.5 : partWeight#(cyc)=0.1
   partAlpha#(cyc)=Rnd#(0.3,0.5) : partFade#(cyc)=0.02
  EndIf
  If partType(cyc)=13 ;dark smoke
   randy=Rnd(0,100)
   EntityColor part(cyc),randy,randy,randy 
   partSize#(cyc)=Rnd#(1.0,4.0) : partFlight#(cyc)=0.3
   partGravity#(cyc)=0.5 : partWeight#(cyc)=0
   partAlpha#(cyc)=Rnd#(0.25,0.5) : partFade#(cyc)=0.01
  EndIf
  If partType(cyc)=14 ;blood spurt
   EntityColor part(cyc),Rnd(200,250),0,0
   partSize#(cyc)=Rnd#(3.5,7.5) : partFlight#(cyc)=Rnd#(0.3,0.6)
   partGravity#(cyc)=Rnd#(1.5,2.5) : partWeight#(cyc)=0.3
   partAlpha#(cyc)=Rnd#(0.8,1.0) : partFade#(cyc)=0.005
  EndIf
  If partType(cyc)=15 ;blood drop
   EntityColor part(cyc),Rnd(200,250),0,0
   partSize#(cyc)=Rnd#(0.75,2.25) : partFlight#(cyc)=Rnd#(0.0,0.1)
   partGravity#(cyc)=1.0 : partWeight#(cyc)=0.3
   partAlpha#(cyc)=Rnd#(0.8,1.0) : partFade#(cyc)=0.005
  EndIf

  If partType(cyc)=20 ;explosion (fire)
   randy=Rnd(0,4)
   If randy=<3 Then EntityColor part(cyc),220,Rnd(0,100),0
   If randy=4 Then EntityColor part(cyc),220,150,100
   partSize#(cyc)=Rnd#(7.5,15.0) : partFlight#(cyc)=0.3
   partGravity#(cyc)=0.5 : partWeight#(cyc)=0.025
   partAlpha#(cyc)=Rnd#(0.9,1.1) : partFade#(cyc)=0.03
  EndIf
  If partType(cyc)=21 ;explosion (foam)
   randy=Rnd(50,200)
   EntityColor part(cyc),randy,randy,randy
   partSize#(cyc)=Rnd#(7.5,15.0) : partFlight#(cyc)=0.5
   partGravity#(cyc)=1.0 : partWeight#(cyc)=0.025
   partAlpha#(cyc)=Rnd#(0.4,0.6) : partFade#(cyc)=0.02
  EndIf
  If partType(cyc)=22 ;explosion (water)
   randy=Rnd(0,2)
   If randy=<1 Then EntityColor part(cyc),40,80,120
   If randy=2 Then EntityColor part(cyc),50,50,Rnd(50,200)
   partSize#(cyc)=Rnd#(7.5,15.0) : partFlight#(cyc)=0.3
   partGravity#(cyc)=1.0 : partWeight#(cyc)=0.025
   partAlpha#(cyc)=Rnd#(0.7,0.9) : partFade#(cyc)=0.02
  EndIf
  If partType(cyc)=23 ;explosion (beer)
   EntityColor part(cyc),Rnd(150,250),Rnd(50,150),0
   partSize#(cyc)=Rnd#(10.0,20.0) : partFlight#(cyc)=0.5
   partGravity#(cyc)=1.0 : partWeight#(cyc)=0.025
   partAlpha#(cyc)=Rnd#(0.3,0.5) : partFade#(cyc)=0.01
  EndIf
  If partType(cyc)=24 ;explosion (white smoke)
   randy=Rnd(0,100)
   EntityColor part(cyc),randy,randy,randy 
   partSize#(cyc)=Rnd#(7.5,15.0) : partFlight#(cyc)=0.3 
   partGravity#(cyc)=0.25 : partWeight#(cyc)=0
   partAlpha#(cyc)=Rnd#(0.7,0.9) : partFade#(cyc)=0.01
  EndIf
  If partType(cyc)=25 ;explosion (black smoke)
   randy=Rnd(0,100)
   EntityColor part(cyc),randy,randy,randy 
   partSize#(cyc)=Rnd#(7.5,15.0) : partFlight#(cyc)=0.3
   partGravity#(cyc)=0.25 : partWeight#(cyc)=0
   partAlpha#(cyc)=Rnd#(0.5,0.8) : partFade#(cyc)=0.01
  EndIf
  ;reset & show
  partTim(cyc)=0
  partState(cyc)=1
  ShowEntity part(cyc)
  PositionEntity part(cyc),partX#(cyc),partY#(cyc),partZ#(cyc)
  RotateEntity part(cyc),0,partA#(cyc),0
  ScaleSprite part(cyc),partSize#(cyc),partSize#(cyc)
  EntityAlpha part(cyc),partAlpha#(cyc)
 EndIf
EndIf
End Function

;CREATE SPURT OF ONE PARTICLE
Function CreateSpurt(x#,y#,z#,angle#,spread#,density,style)
 If optFX>0
  If optFX=<1 Then density=density/2 
  If density<1 Then density=1
  For count=1 To density 
   If angle#=-1 Then CreateParticle(x#+Rnd(-spread#,spread#),y#+Rnd(-spread#,spread#),z#+Rnd(-spread#,spread#),Rnd(0,360),style)
   If angle#=>0 Then CreateParticle(x#+Rnd(-spread#,spread#),y#+Rnd(-spread#,spread#),z#+Rnd(-spread#,spread#),angle#+Rnd(-45,45),style)
  Next
 EndIf
End Function

;CREATE IMPACT SPURT
Function ImpactSpurt(x#,y#,z#,spread#,density)
 CreateSpurt(x#,y#,z#,-1,0.5*spread#,10,3) ;red
 CreateSpurt(x#,y#,z#,-1,0.5*spread#,10,4) ;yellow
 CreateSpurt(x#,y#,z#,-1,0,5,5) ;sweat
End Function

;BLOOD SPURT
Function BloodSpurt(x#,y#,z#,angle#,density,style) ;0=spittle, 1=full spurt
 If optGore>0 And density>0
  If style=<1 Then CreateSpurt(x#,y#,z#,angle#,0,density,6) ;spittle
  If style=1 Then CreateSpurt(x#,y#,z#,angle#,0,density,14) ;thick
 EndIf
End Function

;ADD FIRE IMPACT SPURT
Function FireSpurt(x#,y#,z#,angle#)
 CreateParticle(x#,y#,z#,angle#,1)
 CreateParticle(x#,y#,z#,angle#,9) 
 CreateParticle(x#,y#,z#,angle#,2)
 CreateParticle(x#,y#,z#,angle#,13)
 CreateParticle(x#,y#,z#,angle#,5)
End Function

;CREATE SPIT MIST
Function CreateSpit(cyc,startTim,peakTim,style)
 limb=pLimb(cyc,1)
 If optFX=<1 Then density=2 Else density=4
 For count=1 To density
  PositionEntity dummy,pLimbX#(cyc,1),pLimbY#(cyc,1),pLimbZ#(cyc,1)
  RotateEntity dummy,EntityPitch(limb,1),EntityYaw(limb,1),EntityRoll(limb,1)
  factor#=GetPercent#(pAnimTim(cyc)-startTim,peakTim-startTim)
  If factor#>100 Then factor#=100
  If startTim=peakTim Then factor#=100
  pusher#=PercentOf#(Rnd(5,15),factor#)
  If pusher#<5 Or count=1 Then pusher#=5
  spray#=pusher#/5
  MoveEntity dummy,0,0,pusher#
  CreateParticle(EntityX(dummy)+Rnd#(-spray#,spray#),EntityY(dummy)+Rnd#(-spray#,spray#),EntityZ(dummy)+Rnd#(-spray#,spray#),EntityYaw(limb,1),style)
  If style=1 Or style=9
   If count=1
    CreateParticle(EntityX(dummy)+Rnd#(-spray#,spray#),EntityY(dummy)+Rnd#(-spray#,spray#),EntityZ(dummy)+Rnd#(-spray#,spray#),EntityYaw(limb,1),2)
    CreateParticle(EntityX(dummy)+Rnd#(-spray#,spray#),EntityY(dummy)+Rnd#(-spray#,spray#),EntityZ(dummy)+Rnd#(-spray#,spray#),EntityYaw(limb,1),13)
   EndIf
  Else
   If count=2 Then CreateParticle(EntityX(dummy)+Rnd#(-spray#,spray#),EntityY(dummy)+Rnd#(-spray#,spray#),EntityZ(dummy)+Rnd#(-spray#,spray#),EntityYaw(limb,1),5)
  EndIf
 Next
End Function

;PARTICLE CYCLE
Function ParticleCycle()
 For cyc=1 To no_particles
  If partState(cyc)>0
   ;flight
   ;partFlight#(cyc)=partFlight#(cyc)-0.01
   ;If partFlight#(cyc)<0 Then partFlight#(cyc)=0
   MoveEntity part(cyc),0,0,partFlight#(cyc)
   partX#(cyc)=EntityX(part(cyc))
   partZ#(cyc)=EntityZ(part(cyc))
   ;gravity
   partGravity#(cyc)=partGravity#(cyc)-partWeight#(cyc)
   If partType(cyc)=>20 And partGravity#(cyc)<0.1 Then partGravity#(cyc)=0.1
   partY#(cyc)=partY#(cyc)+partGravity#(cyc)
   ;land on ground
   If partGravity#(cyc)<0 And partY#(cyc)=<TerrainY#(wTerrain,partX#(cyc),partY#(cyc),partZ#(cyc))
    If partType(cyc)=6 Or partType(cyc)=14 Or partType(cyc)=15
     randy=Rnd(0,6)
     If optFX=<1 Then randy=Rnd(0,12) 
     If randy=<1 And partType(cyc)=6 Then CreatePool(partX#(cyc),partZ#(cyc),Rnd(1.0,3.0),1,1)
     If randy=<6 And partType(cyc)=>14 And partType(cyc)=<15 Then CreatePool(partX#(cyc),partZ#(cyc),Rnd(2.0,7.0),1,1)
    EndIf
    partState(cyc)=0
   EndIf
   ;update properties
   PositionEntity part(cyc),partX#(cyc),partY#(cyc),partZ#(cyc)
   RotateEntity part(cyc),0,partA#(cyc),0
   If partType(cyc)=14 Or partType(cyc)=15 Then partSize#(cyc)=partSize#(cyc)-0.25
   ScaleSprite part(cyc),partSize#(cyc),partSize#(cyc)
   ;transparency
   partAlpha#(cyc)=partAlpha#(cyc)-partFade#(cyc)
   EntityAlpha part(cyc),partAlpha#(cyc)
   ;clock
   partTim(cyc)=partTim(cyc)+1
   If partAlpha#(cyc)=<0 Or partTim(cyc)>1000 Then partState(cyc)=0
  EndIf
  ;remove
  If partState(cyc)=0 Then HideEntity part(cyc)
 Next
End Function

;-----------------------------------------------------------------
;///////////////////////// EXPLOSIONS ////////////////////////////
;-----------------------------------------------------------------

;TRIGGER EXPLOSION
Function CreateExplosion(x#,y#,z#)
 If optFX>0
  ;find empty slot
  cyc=0
  For count=1 To no_explodes
   If exTim(count)=0 Then cyc=count
  Next
  If cyc=0 Then cyc=Rnd(1,no_explodes)
  ;initiate explosion
  If style<1 Then style=1
  exType(cyc)=style : exTim(cyc)=20
  exX#(cyc)=x# : exY#(cyc)=y# : exZ#(cyc)=z#
  For v=1 To no_plays
   exSting(cyc,v)=1
  Next
  ProduceSound(0,sExplosion,0,1)
 EndIf
End Function

;EXPLOSION CYCLE
Function ExplosionCycle()
 For cyc=1 To no_explodes
  If exTim(cyc)>0
   ;blaze sequence
   If exTim(cyc)=20 Or exTim(cyc)=15 Or exTim(cyc)=10 Or exTim(cyc)=5
    billow=GetPercent#(20-exTim(cyc),5)
    If billow>100 Then billow=100
    range#=PercentOf#(5,billow)
    If optFX=<1 Then randy=Rnd(0,1) Else randy=0
    If randy=0 Then CreateParticle(exX#(cyc),exY#(cyc),exZ#(cyc),-1,19+exType(cyc))
    If optFX=<1 Then density=1 Else density=2
    For count=1 To density
     CreateParticle(exX#(cyc)+Rnd#(-range#,range#),exY#(cyc)+Rnd#(-range#,range#),exZ#(cyc)+Rnd#(-range#,range#),-1,19+exType(cyc))
    Next
    If optFX=<1 Then density=4 Else density=8
    For count=1 To density
     range#=PercentOf#(10,billow)
     CreateParticle(exX#(cyc)+Rnd#(-range#,range#),exY#(cyc)+Rnd#(-range#,range#),exZ#(cyc)+Rnd#(-range#,range#),-1,19+exType(cyc))
    Next
    If optFX=<1 Then density=7 Else density=14
    For count=1 To density
     range#=PercentOf#(15,billow)
     CreateParticle(exX#(cyc)+Rnd#(-range#,range#),exY#(cyc)+Rnd#(-range#,range#),exZ#(cyc)+Rnd#(-range#,range#),-1,19+exType(cyc))
    Next
    If optFX=<1 Then randy=Rnd(0,1) Else randy=0
    If randy=0 Then CreateParticle(exX#(cyc)+Rnd#(-range#,range#),exY#(cyc)+Rnd#(-range#,range#),exZ#(cyc)+Rnd#(-range#,range#),-1,24)
    If optFX=<1 Then randy=Rnd(0,1) Else randy=0
    If randy=0 Then CreateParticle(exX#(cyc)+Rnd#(-range#,range#),exY#(cyc)+Rnd#(-range#,range#),exZ#(cyc)+Rnd#(-range#,range#),-1,25)
   EndIf
   ;human damage
   If exTim(cyc)=>5 And exTim(cyc)=<15
    For v=1 To no_plays
     If charPower(pChar(v))<>20
      If BlastProximity(cyc,pX#(v),pY#(v),pZ#(v),30) Then pBlindTim(v)=Rnd(50,500)
      If BlastProximity(cyc,pX#(v),pY#(v),pZ#(v),20) And exSting(cyc,v)=1 ;And AttackViable(v)>0
       If charHealth(pChar(v))>0 Then ProduceSound(p(v),sPain(Rnd(1,8)),GetVoice(v),0)
       ScarArea(v,0,0,0,2)
       charHealth(pChar(v))=charHealth(pChar(v))-100
       If BlastProximity(cyc,pX#(v),pY#(v),pZ#(v),10) Then charHealth(pChar(v))=charHealth(pChar(v))/2
       RiskInjury(v,Rnd(0,5),1)
       If pAnim(v)<>162 And pAnim(v)<>163
        If AttackViable(v)=>3
         If BlastProximity(cyc,pX#(v),pY#(v),pZ#(v),10)=0 Then GroundReaction(v)
         pA#(v)=pA#(v)+Rnd(-25,25)
        Else 
         pHP(v)=0 : pHurtA#(v)=Rnd(0,360)
         If AttackViable(v)>0 And BlastProximity(cyc,pX#(v),pY#(v),pZ#(v),10)=0 Then ChangeAnim(v,Rnd(102,105))
         pA#(v)=pA#(v)+Rnd(-45,45)
        EndIf
        If AttackViable(v)=0 Or BlastProximity(cyc,pX#(v),pY#(v),pZ#(v),10) Then ChangeAnim(v,Rnd(120,129))
       EndIf
       If charCrucified(pChar(v))>0
        EntityType pPivot(v),1,0 
        Advance(v,pA#(v),5)
        pGravity#(v)=1.0
        charCrucified(pChar(v))=0
       EndIf
       exSting(cyc,v)=0
      EndIf
     EndIf
    Next
   EndIf
   ;damage items
   If exTim(cyc)=15
    For v=1 To no_weaps
     If BlastProximity(cyc,weapX#(v),weapY#(v),weapZ#(v),30)
      ProduceSound(weap(v),weapSound(weapType(v)),22050,0.25)
      weapX#(v)=weapX#(v)+Rnd#(-1.0,1.0) : weapZ#(v)=weapZ#(v)+Rnd#(-1.0,1.0)
      weapA#(v)=weapA#(v)+Rnd(-20,20) : weapFlightA#(v)=Rnd(0,360)
      weapFlight#(v)=1.0 : weapGravity#(v)=1.0
     EndIf
    Next
   EndIf
   ;expire
   exTim(cyc)=exTim(cyc)-1
  EndIf
 Next
End Function

;BLAST PROXIMITY
Function BlastProximity(cyc,x#,y#,z#,range#)
 value=0
 If y#>exY#(cyc)-30 And y#<exY#(cyc)+30
  If x#>exX#(cyc)-range# And x#<exX#(cyc)+range# And z#>exZ#(cyc)-range# And z#<exZ#(cyc)+range# Then value=1
 EndIf
 Return value
End Function

;-----------------------------------------------------------------
;//////////////////////////// POOLS //////////////////////////////
;-----------------------------------------------------------------

;LOAD POOLS
Function LoadPools()
 For cyc=1 To no_pools
  pool(cyc)=LoadSprite("World/Sprites/Pool.png",4)
  SpriteViewMode pool(cyc),2
  HideEntity pool(cyc)
  poolState(cyc)=0
 Next
End Function

;PRODUCE POOL
Function CreatePool(x#,z#,size#,layers,style)
 If optFX>0 And (optGore=>2 Or style<>1)
  ;check for overlap
  overlap=0
  For v=1 To no_pools
   If poolState(v)>0 And poolAlpha#(v)>0.35
    If ReachedCord(x#,z#,poolX#(v),poolZ#(v),size#) Or ReachedCord(poolX#(v),poolZ#(v),x#,z#,poolSize#(v)) Then overlap=1
   EndIf
  Next
  ;proceed to create
  If overlap=0
   For count=1 To layers
    ;find empty spot
    cyc=0
    For count=1 To no_pools
     If poolState(count)=0 Then cyc=count
    Next
    ;force spot!
    If cyc=0 Then cyc=Rnd(1,no_pools)
    ;generate pool
    poolX#(cyc)=x# : poolZ#(cyc)=z#
    If count>1 Then poolX#(cyc)=x#+Rnd(-5,5) : poolZ#(cyc)=z#+Rnd(-5,5)
    poolA#(cyc)=Rnd(0,360)
    poolY#(cyc)=TerrainY#(wTerrain,poolX#(cyc),0,poolZ#(cyc))+0.1
    poolSize#(cyc)=size# : poolAlpha#(cyc)=0.7 
    poolState(cyc)=1 : ShowEntity pool(cyc)
    ;colour variations
    poolType(cyc)=style
    If style=1 Then EntityColor pool(cyc),Rnd(150,220),0,0 ;blood
    If style=2 Then EntityColor pool(cyc),255,255,255 ;foam
    If style=3 Then EntityColor pool(cyc),100,200,255 ;water
    If style=4 Then EntityColor pool(cyc),150,50,0 ;beer
   Next
  EndIf
 EndIf
End Function

;POOL CYCLE
Function PoolCycle()
 For cyc=1 To no_pools
  If poolState(cyc)=1
   ;location
   PositionEntity pool(cyc),poolX#(cyc),poolY#(cyc),poolZ#(cyc)
   RotateEntity pool(cyc),90,poolA#(cyc),0
   ;fade away
   If poolType(cyc)=1 Then poolAlpha#(cyc)=poolAlpha#(cyc)-0.00005 Else poolAlpha#(cyc)=poolAlpha#(cyc)-0.0005
   EntityAlpha pool(cyc),poolAlpha#(cyc)
   ;shrink away
   poolSize#(cyc)=poolSize#(cyc)-0.01
   ScaleSprite pool(cyc),poolSize#(cyc),poolSize#(cyc)
   ;remove
   If poolSize#(cyc)<0.5 Or poolAlpha#(cyc)<0.01 Then poolState(cyc)=0 : HideEntity pool(cyc)
  EndIf
 Next
End Function

;-----------------------------------------------------------------
;////////////////////////// SCARRING /////////////////////////////
;-----------------------------------------------------------------

;SCAR SPECIFIC LIMB
Function ScarLimb(cyc,limb,chance)
 randy=Rnd(0,chance)
 If randy=0 And pScar(cyc,limb)=<4
  ;add scarring
  pScar(cyc,limb)=pScar(cyc,limb)+1 
  If pScar(cyc,limb)>4 Then pScar(cyc,limb)=4
  If pScar(cyc,limb)=>2 And limb>0 And pLimb(cyc,limb)>0
   If MajorLimb(limb) Then ProduceSound(p(cyc),sBleed,22050,Float#(pScar(cyc,limb))*0.15)
   If MajorLimb(limb) Then CreateParticle(pLimbX#(cyc,limb),pLimbY#(cyc,limb),pLimbZ#(cyc,limb),-1,15)
   If MajorLimb(limb)=0 Then CreateParticle(pLimbX#(cyc,limb),pLimbY#(cyc,limb),pLimbZ#(cyc,limb),-1,6)
   LoseLimb(cyc,limb,chance*15)
  EndIf
  ;head damage
  If limb=1
   If pScar(cyc,limb)=>1
    LoseLimb(cyc,2,chance*15)
    LoseLimb(cyc,3,chance*15)
   EndIf
   If pBlindTim(cyc)=0 Then pBlindTim(cyc)=Rnd(0,250) 
  EndIf 
 EndIf
End Function

;SCAR WHOLE BODY
Function ScarArea(cyc,x#,y#,z#,chance)
 For limb=0 To 50
  If limb=1 Then risk=chance*2 Else risk=chance
  If limb=1 And risk<1 Then risk=1
  If x#=0 And y#=0 And z#=0 
   ScarLimb(cyc,limb,risk)
  Else
   If pLimb(cyc,limb)>0
    If x#>pLimbX#(cyc,limb)-5 And x#<pLimbX#(cyc,limb)+5 And z#>pLimbZ#(cyc,limb)-5 And z#<pLimbZ#(cyc,limb)+5 And y#>pLimbY#(cyc,limb)-5 And y#<pLimbY#(cyc,limb)+5
     ScarLimb(cyc,limb,chance)
    EndIf
   EndIf
  EndIf
 Next
End Function

;LOSE LIMB
Function LoseLimb(cyc,limb,chance)
 ;risk loss
 If chance=>0
  If chance<5 Then chance=5
  If MajorLimb(limb) Then chance=chance*2
  If (limbPrecede(limb)>0 And pScar(cyc,limbPrecede(limb))=<1) Or (limbSource(limb)>0 And pScar(cyc,limbSource(limb))=<1)
   chance=chance*2
  EndIf
 EndIf
 randy=Rnd(0,chance)
 If randy=<1 And pLimb(cyc,limb)>0 And limbSource(limb)>0 And pScar(cyc,limb)=<4 And pScar(cyc,limbSource(limb))=<4 And (optGore=>3 Or chance=-1)
  If DeathViable(pChar(cyc)) Or chance=-1
   ;pain and mess
   ProduceSound(p(cyc),sBleed,22050,1)
   If charHealth(pChar(cyc))>0 Then ProduceSound(p(cyc),sAgony(Rnd(1,3)),GetVoice(cyc),1)
   If MajorLimb(limb)
    BloodSpurt(pLimbX#(cyc,limb),pLimbY#(cyc,limb),pLimbZ#(cyc,limb),-1,20,1)
    charHealth(pChar(cyc))=charHealth(pChar(cyc))/2
    If charMind(pChar(cyc))>0 Then charMind(pChar(cyc))=charMind(pChar(cyc))/2
    If pDT(cyc)<500 Then pDT(cyc)=500
    If limb=>19 And limb=<31 Then pInjured(cyc,2)=10000
    If limb=>36 And limb=<44 Then pInjured(cyc,4)=10000
    If FindInjury(cyc)=<1 Then pInjured(cyc,0)=1000
    charMind(charAttacker(pChar(cyc)))=charMind(charAttacker(pChar(cyc)))-25
    charSoul(charAttacker(pChar(cyc)))=charSoul(charAttacker(pChar(cyc)))-100
    If AttackViable(cyc)=>1 And AttackViable(cyc)=<2 Then pHP(cyc)=pHP(cyc)/2
    DropWeapon(cyc,0)
   Else
    ;If charHealth(pChar(cyc))>0 Then ProduceSound(p(cyc),sPain(Rnd(1,8)),GetVoice(cyc),1)
    BloodSpurt(pLimbX#(cyc,limb),pLimbY#(cyc,limb),pLimbZ#(cyc,limb),-1,20,0)
    charHealth(pChar(cyc))=charHealth(pChar(cyc))-(charHealth(pChar(cyc))/10)
    If charMind(pChar(cyc))>0 Then charMind(pChar(cyc))=charMind(pChar(cyc))-(charMind(pChar(cyc))/10)
    ;If (limb=>2 And limb=<3) Or (limb=>45 And limb=<46) Then pInjured(cyc,5)=5000
    If limb=>21 And limb=<31 Then pInjured(cyc,1)=10000
    If limb=>45 And limb=<46 Then pBlindTim(cyc)=1000
   EndIf
   ;queue reaction
   If limb=>2 And limb=<3 Then pReaction(cyc)=110
   If limb=>21 And limb=<31 Then pReaction(cyc)=111
   If limb=>19 And limb=<20 Then pReaction(cyc)=112
   If limb=8 Then pReaction(cyc)=113
   If limb=>39 And limb=<44 Then pReaction(cyc)=114
   If limb=>45 And limb=<46 Then pReaction(cyc)=115
   ;remove limb
   pScar(cyc,limb)=5
   SeverLimbs(cyc)
   EntityAlpha pLimb(cyc,limb),0  
   ;anger at perpetrator
   If charAttacker(pChar(cyc))>0
    ChangeRelationship(pChar(cyc),charAttacker(pChar(cyc)),-1)
    charAngerTim(pChar(cyc),charAttacker(pChar(cyc)))=1000
   EndIf 
  EndIf
 EndIf
End Function

;COUNT MISSING LIMBS
Function MissingLimbs(cyc)
 value=0
 For limb=1 To 50
  If pLimb(cyc,limb)>0 And pScar(cyc,limb)=>5 Then value=value+1
 Next 
 Return value
End Function

;SEVER LIMBS
Function SeverLimbs(cyc) 
 ;clean by default
 For limb=1 To 50
  If pLimb(cyc,limb)>0
   EntityTexture pLimb(cyc,limb),tBlank,0,6
   If limb=1 Then EntityTexture pLimb(cyc,limb),tBlank,0,7
  EndIf
 Next
 ;eyes
 If pScar(cyc,45)=5 And pScar(cyc,46)=<4 Then EntityTexture pLimb(cyc,1),tSeverEyes(1),0,7
 If pScar(cyc,45)=<4 And pScar(cyc,46)=5 Then EntityTexture pLimb(cyc,1),tSeverEyes(2),0,7
 If pScar(cyc,45)=5 And pScar(cyc,46)=5 Then EntityTexture pLimb(cyc,1),tSeverEyes(3),0,7
 ;ears
 If pScar(cyc,2)=5 And pScar(cyc,3)=<4 Then EntityTexture pLimb(cyc,1),tSeverEars(1),0,6
 If pScar(cyc,2)=<4 And pScar(cyc,3)=5 Then EntityTexture pLimb(cyc,1),tSeverEars(2),0,6
 If pScar(cyc,2)=5 And pScar(cyc,3)=5 Then EntityTexture pLimb(cyc,1),tSeverEars(3),0,6
 ;torso
 If pScar(cyc,6)=5 And pScar(cyc,19)=<4 Then EntityTexture pLimb(cyc,5),tSeverBody(1),0,6
 If pScar(cyc,6)=<4 And pScar(cyc,19)=5 Then EntityTexture pLimb(cyc,5),tSeverBody(2),0,6
 If pScar(cyc,6)=5 And pScar(cyc,19)=5 Then EntityTexture pLimb(cyc,5),tSeverBody(3),0,6
 ;arms
 For limb=6 To 31
  If pScar(cyc,limb)=5
   If limbSource(limb)=>9 And limbSource(limb)=<18 Then EntityTexture pLimb(cyc,limbSource(limb)),tSeverHand(1),0,6
   If limbSource(limb)=>22 And limbSource(limb)=<31 Then EntityTexture pLimb(cyc,limbSource(limb)),tSeverHand(1),0,6
   If limbSource(limb)=8 Or limbSource(limb)=21 Then EntityTexture pLimb(cyc,limbSource(limb)),tSeverHand(2),0,6
   If limbSource(limb)=7 Or limbSource(limb)=20 Then EntityTexture pLimb(cyc,limbSource(limb)),tSeverArm(2),0,6
   If limbSource(limb)=6 Or limbSource(limb)=19 Then EntityTexture pLimb(cyc,limbSource(limb)),tSeverArm(3),0,6  
  EndIf
 Next
 ;legs
 For limb=39 To 44
  If pScar(cyc,limb)=5
   If limbSource(limb)=40 Or limbSource(limb)=43 Then EntityTexture pLimb(cyc,limbSource(limb)),tSeverLegs(1),0,6
   If limbSource(limb)=39 Or limbSource(limb)=42 Then EntityTexture pLimb(cyc,limbSource(limb)),tSeverLegs(2),0,6
   If limbSource(limb)=36 Then EntityTexture pLimb(cyc,limbSource(limb)),tSeverLegs(3),0,6
  EndIf
 Next
 ;crucifixion
 If charCrucified(pChar(cyc))>0
  EntityTexture pLimb(cyc,7),tSeverArm(2),0,6
  EntityTexture pLimb(cyc,8),tSeverArm(2),0,6
  EntityTexture pLimb(cyc,20),tSeverArm(2),0,6
  EntityTexture pLimb(cyc,21),tSeverArm(2),0,6
  EntityTexture pLimb(cyc,40),tSeverLegs(1),0,6
  EntityTexture pLimb(cyc,41),tSeverLegs(1),0,6
  EntityTexture pLimb(cyc,43),tSeverLegs(1),0,6
  EntityTexture pLimb(cyc,44),tSeverLegs(1),0,6
 EndIf
End Function

;HEAL INSTANTLY
Function HealInstantly(cyc)
 ;restore limbs
 For limb=1 To 50
  If pLimb(cyc,limb)>0 And pScar(cyc,limb)=>5
   EntityAlpha pLimb(cyc,limb),1.0  
   If limb=>2 And limb=<3 Then pReaction(cyc)=110
   If limb=>6 And limb=<18 Then pReaction(cyc)=112
   If limb=>19 And limb=<20 Then pReaction(cyc)=112
   If limb=>21 And limb=<31 Then pReaction(cyc)=111
   If limb=>39 And limb=<44 Then pReaction(cyc)=114
   If limb=>45 And limb=<46 Then pReaction(cyc)=115
  EndIf
  pScar(cyc,limb)=0
 Next
 SeverLimbs(cyc)
 ;remove ailments
 For limb=0 To 5
  If pInjured(cyc,limb)>0
   If limb=0 Then pReaction(cyc)=114 Else pReaction(cyc)=110+limb 
   pInjured(cyc,limb)=0
  EndIf
 Next
 pDizzyTim(cyc)=0
 pBlindTim(cyc)=0
End Function

;HEAL GRADUALLY
Function HealGradually(cyc)
 ;restore limbs
 limb=Rnd(1,50)
 If pLimb(cyc,limb)>0 And pScar(cyc,limb)=>5 And (pScar(cyc,limbSource(limb))=<4 Or limbSource(limb)=0)
  If pChar(cyc)<>charStar Then ProduceSound(p(cyc),sMiracle,22050,0.5)
  EntityAlpha pLimb(cyc,limb),1.0
  pScar(cyc,limb)=4
  SeverLimbs(cyc)
  If (limb=>9 And limb=<18) Or (limb=>22 And limb=<31)
   charMind(charStar)=charMind(charStar)+10
   If pChar(cyc)<>charStar Then charSoul(charStar)=charSoul(charStar)+10
  Else
   charMind(charStar)=charMind(charStar)+25
   If pChar(cyc)<>charStar Then charSoul(charStar)=charSoul(charStar)+25
  EndIf
  If pChar(cyc)<>charStar
   If limb=>2 And limb=<3 Then pReaction(cyc)=110
   If limb=>6 And limb=<18 Then pReaction(cyc)=112
   If limb=>19 And limb=<20 Then pReaction(cyc)=112
   If limb=>21 And limb=<31 Then pReaction(cyc)=111
   If limb=>39 And limb=<44 Then pReaction(cyc)=114
   If limb=>45 And limb=<46 Then pReaction(cyc)=115
  EndIf
  If pChar(cyc)<>charStar And gamPromo=0 And charPromo(pChar(cyc))=0 And promoDelay=0 And promoBlock(138)=0 And pDizzyTim(cyc)=0 And pBlindTim(cyc)=0
   randy=Rnd(0,10)
   If randy=<1 Or (randy=<3 And MajorLimb(limb)) Then charPromo(pChar(cyc))=138 : charPromoVariable(pChar(cyc))=limb
  EndIf
 EndIf
 ;reduce scars
 limb=Rnd(1,50)
 If pScar(cyc,limb)>0 And pScar(cyc,limb)=<4
  If pChar(cyc)<>charStar And gamPromo=0 And charPromo(pChar(cyc))=0 And promoDelay=0 And promoBlock(140)=0 And pDizzyTim(cyc)=0 And pBlindTim(cyc)=0
   randy=Rnd(0,10)
   If randy=<1 And pScar(cyc,limb)=>2 And CountScars(cyc)<5 And MissingLimbs(cyc)=0 Then charPromo(pChar(cyc))=140
  EndIf
  charMind(charStar)=charMind(charStar)+1
  If pChar(cyc)<>charStar And pScar(cyc,limb)=>2 Then charSoul(charStar)=charSoul(charStar)+1 
  pScar(cyc,limb)=pScar(cyc,limb)-1
 EndIf
 ;reduce injuries
 For limb=0 To 5
  If pInjured(cyc,limb)>0
   pInjured(cyc,limb)=pInjured(cyc,limb)-100
   charMind(charStar)=charMind(charStar)+1
   If pChar(cyc)<>charStar Then charSoul(charStar)=charSoul(charStar)+1
   If pInjured(cyc,limb)<0 And pChar(cyc)<>charStar
    ProduceSound(p(cyc),sMiracle,22050,0.5)
    If limb=0 Then pReaction(cyc)=114 Else pReaction(cyc)=110+limb
    randy=Rnd(0,10)
    If randy=<1 And gamPromo=0 And charPromo(pChar(cyc))=0 And promoDelay=0 And pDizzyTim(cyc)=0 And pBlindTim(cyc)=0
     If promoBlock(139)=0 Then charPromo(pChar(cyc))=139 : charPromoVariable(pChar(cyc))=limb
    EndIf
   EndIf
  EndIf
 Next
 ;reduce ailments
 If pDizzyTim(cyc)>0
  If pDizzyTim(cyc)>1000 Then pDizzyTim(cyc)=pDizzyTim(cyc)-100 Else pDizzyTim(cyc)=pDizzyTim(cyc)-10
  charMind(charStar)=charMind(charStar)+1
  If pChar(cyc)<>charStar Then charSoul(charStar)=charSoul(charStar)+Rnd(0,1)
  If pDizzyTim(cyc)<0 And pChar(cyc)<>charStar
   ProduceSound(p(cyc),sMiracle,22050,0.5) : pReaction(cyc)=110
   randy=Rnd(0,10)
   If randy=<1 And gamPromo=0 And charPromo(pChar(cyc))=0 And promoDelay=0 And pBlindTim(cyc)=0
    If promoBlock(141)=0 Then charPromo(pChar(cyc))=141
   EndIf
  EndIf
 EndIf
 If pBlindTim(cyc)>0
  If pBlindTim(cyc)>1000 Then pBlindTim(cyc)=pBlindTim(cyc)-100 Else pBlindTim(cyc)=pBlindTim(cyc)-10
  charMind(charStar)=charMind(charStar)+1
  If pChar(cyc)<>charStar Then charSoul(charStar)=charSoul(charStar)+Rnd(0,1)
  If pBlindTim(cyc)<0 And pChar(cyc)<>charStar
   ProduceSound(p(cyc),sMiracle,22050,0.5) : pReaction(cyc)=110
   randy=Rnd(0,10)
   If randy=<1 And gamPromo=0 And charPromo(pChar(cyc))=0 And promoDelay=0 And pDizzyTim(cyc)=0
    If promoBlock(141)=0 Then charPromo(pChar(cyc))=141
   EndIf
  EndIf
 EndIf
End Function

;MANAGE SCARS
Function ManageScars(cyc)
 For limb=1 To 50
  ;inherit limb loss
  If limb=<4 And pScar(cyc,limb)=<4 Then pScar(cyc,limb)=pScar(cyc,1)
  If pScar(cyc,limb)=5 And limbPrecede(limb)>0 And pScar(cyc,limbPrecede(limb))<5
   EntityAlpha pLimb(cyc,limbPrecede(limb)),0
   pScar(cyc,limbPrecede(limb))=5
  EndIf
  If limbSource(limb)>0 And pScar(cyc,limbSource(limb))=5 And pScar(cyc,limb)<5
   EntityAlpha pLimb(cyc,limb),0
   pScar(cyc,limb)=5
  EndIf 
  If pScar(cyc,limb)=<4 And pLimb(cyc,limb)>0
   ;heal scars
   randy=Rnd(0,10000)
   If pAnim(cyc)=162 Or pAnim(cyc)=163 Or pAnim(cyc)=167
    If randy=<1 Then pScar(cyc,limb)=pScar(cyc,limb)+1
   Else
    If randy=0 And charCrucified(pChar(cyc))=0 And UnderArrest(cyc)=0 Then pScar(cyc,limb)=pScar(cyc,limb)-1
    If randy=<100 And pLimbY#(cyc,limb)<wWaterLevel# And pScar(cyc,limb)>1 Then pScar(cyc,limb)=pScar(cyc,limb)-1 : charMind(pChar(cyc))=charMind(pChar(cyc))+1
   EndIf
   If pChar(cyc)=charJesus And gamStory=<4 And pScar(cyc,limb)<1 Then pScar(cyc,limb)=1
   If pScar(cyc,limb)<0 Then pScar(cyc,limb)=0
   If pScar(cyc,limb)>4 Then pScar(cyc,limb)=4 
   ;prevent gore
   If (optGore=0 Or limb=0) And pScar(cyc,limb)>1 Then pScar(cyc,limb)=1
   ;apply scars (standard)
   If pScar(cyc,limb)<>pOldScar(cyc,limb)
    If limb=1
     EntityTexture FindChild(p(cyc),"TurbanA"),tBodyScar(pScar(cyc,limb)),0,2
     EntityTexture FindChild(p(cyc),"TurbanB"),tBodyScar(pScar(cyc,limb)),0,2
     EntityTexture FindChild(p(cyc),"Hood"),tBodyScar(pScar(cyc,limb)),0,2
     EntityTexture FindChild(p(cyc),"Helmet"),tBodyScar(pScar(cyc,limb)),0,2
     If FindChild(p(cyc),"Veil")>0
      EntityTexture FindChild(p(cyc),"Veil"),tBodyScar(pScar(cyc,limb)),0,2
     EndIf
    EndIf
    If limb=<4 Then EntityTexture pLimb(cyc,limb),tFaceScar(pScar(cyc,limb)),0,5
    If limb=5 Then EntityTexture pLimb(cyc,limb),tBodyScar(pScar(cyc,limb)),0,5
    If (limb=>6 And limb=<7) Or (limb=>19 And limb=<20) Then EntityTexture pLimb(cyc,limb),tArmScar(pScar(cyc,limb)),0,5
    If (limb=>8 And limb=<18) Or (limb=>21 And limb=<31) Then EntityTexture pLimb(cyc,limb),tHandScar(pScar(cyc,limb)),0,5 
    If limb=>36 And limb=<44 Then EntityTexture pLimb(cyc,limb),tLegScar(pScar(cyc,limb)),0,5
    If limb=>45 And limb=<46 Then EntityTexture pLimb(cyc,limb),tEyeScar(pScar(cyc,limb)),0,5 
   EndIf
   ;store status
   pOldScar(cyc,limb)=pScar(cyc,limb)
  EndIf
 Next 
End Function

;MESS UP CHARACTER
Function MessUpCharacter(char,level)
 For limb=1 To 50
  If charScar(char,limb)<level Then charScar(char,limb)=Rnd(1,level)
 Next
End Function

;COUNT SCARS
Function CountScars(cyc)
 value=0
 For limb=1 To 50
  If pLimb(cyc,limb)>0 And pScar(cyc,limb)=>2 And MajorLimb(limb)
   If limb=5 Then value=value+2 Else value=value+1
  EndIf
 Next 
 Return value
End Function

;MEASURE BLOOD AT CO-ORDINATES
Function FindBlood(cyc,x#,y#,z#)
 value=0 : range#=5.0
 For limb=1 To 50
  If pLimb(cyc,limb)>0 And MajorLimb(limb)
   doit=0
   If y#>pLimbY#(cyc,limb)-range# And y#<pLimbY#(cyc,limb)+range#
    If x#>pLimbX#(cyc,limb)-range# And x#<pLimbX#(cyc,limb)+range# And z#>pLimbZ#(cyc,limb)-range# And z#<pLimbZ#(cyc,limb)+range# Then doit=1
   EndIf
   If x#=0 And y#=0 And z#=0 Then doit=1 
   gore=pScar(cyc,limb)
   If limb=39 Or limb=42 Then gore=(pScar(cyc,limb)+pScar(cyc,36))/2
   If doit=1 And gore>1 And gore>value Then value=gore
  EndIf
 Next
 If value<0 Then value=0
 If value>4 Then value=4
 Return value
End Function