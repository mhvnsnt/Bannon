;//////////////////////////////////////////////////////////////////////////////
;--------------------------- REACH: PARTICLE EFFECTS --------------------------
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
End Function

;CREATE PARTICLE EFFECT
Function CreateParticle(x#,y#,z#,angle#,style)
If optFX>0
 ;get texture style
 If style=6 Then require=2 Else require=1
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
  partA#(cyc)=angle#
  ;unique traits
  partType(cyc)=style
  If partType(cyc)=1 ;fire
   EntityColor part(cyc),220,Rnd(0,100),0 
   partSize#(cyc)=Rnd(1.0,5.0)
   partGravity#(cyc)=Rnd(1.0,2.0) : partFlight#(cyc)=0.3 
   partAlpha#(cyc)=Rnd(0.5,0.9) : partFade#(cyc)=0.02 
  EndIf
  If partType(cyc)=2 ;smoke
   randy=Rnd(0,100)
   EntityColor part(cyc),randy,randy,randy 
   partSize#(cyc)=Rnd(1.0,3.0)
   partFlight#(cyc)=0.1 : partGravity#(cyc)=0.1
   partAlpha#(cyc)=Rnd(0.4,0.8) : partFade#(cyc)=0.01
  EndIf
  If partType(cyc)=3 ;red impact
   EntityColor part(cyc),Rnd(50,200),0,0
   partSize#(cyc)=Rnd(1.0,5.0)
   partFlight#(cyc)=0.2 : partGravity#(cyc)=Rnd(0.5,1.0)
   partAlpha#(cyc)=Rnd(0.7,0.9) : partFade#(cyc)=0.03
  EndIf
  If partType(cyc)=4 ;yellow impact
   EntityColor part(cyc),Rnd(90,110),Rnd(70,90),Rnd(40,60)
   partSize#(cyc)=Rnd(1.0,5.0)
   partFlight#(cyc)=0.1 : partGravity#(cyc)=Rnd(0.5,1.0)
   partAlpha#(cyc)=Rnd(0.6,0.8) : partFade#(cyc)=0.03
  EndIf
  If partType(cyc)=5 ;sweat spittle
   randy=Rnd(1,3)
   If randy=1 Then EntityColor part(cyc),200,200,200
   If randy=2 Then EntityColor part(cyc),230,220,150
   If randy=3 Then EntityColor part(cyc),170,200,200
   partSize#(cyc)=Rnd(0.05,0.5)
   partFlight#(cyc)=Rnd(0.1,0.3) : partGravity#(cyc)=Rnd(1.0,2.0)
   partAlpha#(cyc)=Rnd(0.2,0.4) : partFade#(cyc)=0.006
  EndIf
  If partType(cyc)=6 ;blood spittle
   EntityColor part(cyc),255,0,0 : partSize#(cyc)=Rnd(0.1,0.75)
   partFlight#(cyc)=Rnd(0.1,0.3) : partGravity#(cyc)=Rnd(1.0,2.0)
   partAlpha#(cyc)=Rnd(0.6,0.8) : partFade#(cyc)=0.01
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

;CREATE SPURT OF PARTICLES
Function CreateSpurt(x#,y#,z#,angle#,spread#,density,style)
 If optFX>0
  If optFX=<1 Then density=density/2 
  For count=1 To density 
   If angle#<0 
    CreateParticle(x#+Rnd(-spread#,spread#),y#+Rnd(-spread#,spread#),z#+Rnd(-spread#,spread#),Rnd(0,360),style)
   Else
    CreateParticle(x#+Rnd(-spread#,spread#),y#+Rnd(-spread#,spread#),z#+Rnd(-spread#,spread#),angle#+Rnd(-45,45),style)
   EndIf
  Next
 EndIf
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
   If partGravity#(cyc)>-2.0 Then partGravity#(cyc)=partGravity#(cyc)-0.075
   partY#(cyc)=partY#(cyc)+partGravity#(cyc)
   ;blood splatter
   randy=Rnd(0,10)
   If randy=0 And partType(cyc)=6
    If InsideRing(partX#(cyc),partZ#(cyc),-10)=0 And partY#(cyc)<wGround#+5.0
     If InsideRing(partX#(cyc),partZ#(cyc),20) Then CreatePool(partX#(cyc),wGround#+1.5,partZ#(cyc),Rnd(1.0,3.0),1,1)
     If InsideRing(partX#(cyc),partZ#(cyc),20)=0 Then CreatePool(partX#(cyc),wGround#,partZ#(cyc),Rnd(1.0,3.0),1,1)
     partState(cyc)=0
    EndIf
    If InsideRing(partX#(cyc),partZ#(cyc),-10) And partY#(cyc)=>wStage# And partY#(cyc)=<wStage#+5.0
     CreatePool(partX#(cyc),wStage#,partZ#(cyc),Rnd(1.0,3.0),1,1)
     partState(cyc)=0
    EndIf
   EndIf
   ;update properties
   PositionEntity part(cyc),partX#(cyc),partY#(cyc),partZ#(cyc)
   RotateEntity part(cyc),0,partA#(cyc),0
   ;partSize#(cyc)=partSize#(cyc)-0.01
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
Function CreatePool(x#,y#,z#,size#,layers,style)
 If optGore=>2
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
   poolA#(cyc)=Rnd(0,360) : poolY#(cyc)=y#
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
End Function

;POOL CYCLE
Function PoolCycle()
 For cyc=1 To no_pools
  If poolState(cyc)=1
   ;location
   PositionEntity pool(cyc),poolX#(cyc),poolY#(cyc),poolZ#(cyc)
   RotateEntity pool(cyc),90,poolA#(cyc),0
   ;fade away
   poolAlpha#(cyc)=poolAlpha#(cyc)-0.0005
   EntityAlpha pool(cyc),poolAlpha#(cyc)
   ;shrink away
   poolSize#(cyc)=poolSize#(cyc)-0.0025
   ScaleSprite pool(cyc),poolSize#(cyc),poolSize#(cyc)
   ;remove
   If poolSize#(cyc)<0.5 Or poolAlpha#(cyc)<0.01 Then poolState(cyc)=0 : HideEntity pool(cyc)
  EndIf
 Next
End Function