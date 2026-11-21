;//////////////////////////////////////////////////////////////////////////////
;------------------------ GRASS ROOTS: PARTICLE EFFECTS -----------------------
;//////////////////////////////////////////////////////////////////////////////

;-----------------------------------------------------------------
;/////////////////////// PARTICLE EFFECTS ////////////////////////
;-----------------------------------------------------------------

;LOAD PARTICLE EFFECTS
Function LoadParticles()
 For cyc=1 To no_particles
  part(cyc)=LoadSprite("World/Sprites/Particle.bmp")
  EntityFX part(cyc),9
  partState(cyc)=0
  HideEntity part(cyc)
 Next
End Function

;CREATE PARTICLE EFFECT
Function CreateParticle(x#,y#,z#,style)
If optFX>0
 ;find empty spot
 cyc=0
 For count=1 To no_particles
  If partState(count)=0 Then cyc=count
 Next
 ;force spot!
 If cyc=0 Then cyc=Rnd(1,no_particles)
 ;activate new particle
 If cyc>0
  partX#(cyc)=x#
  partY#(cyc)=y#
  partZ#(cyc)=z#
  partA#(cyc)=Rnd(0,360)
  partGravity#(cyc)=Rnd(1.0,2.0)
  partFlight#(cyc)=0.3 
  partSize#(cyc)=Rnd(1.0,5.0)
  partAlpha#(cyc)=Rnd(0.5,0.9)
  partFade#(cyc)=0.02 
  ;unique traits
  partType(cyc)=style
  If partType(cyc)=1 ;fire
   EntityColor part(cyc),220,Rnd(0,100),0 
  EndIf
  If partType(cyc)=2 ;smoke
   randy=Rnd(0,100)
   EntityColor part(cyc),randy,randy,randy 
   partFlight#(cyc)=0.1
   partFade#(cyc)=0.0075
  EndIf
  If partType(cyc)=3 ;blood
   EntityColor part(cyc),Rnd(50,200),0,0
   partFlight#(cyc)=0.15 : partSize#(cyc)=Rnd(1.0,4.0)
   partGravity#(cyc)=Rnd(1.0,1.5)
   partAlpha#(cyc)=Rnd(0.8,1.0)
   partFade#(cyc)=0.03
  EndIf
  If partType(cyc)=4 ;impact
   EntityColor part(cyc),Rnd(90,110),Rnd(70,90),Rnd(40,60);250,Rnd(100,200),0
   partFlight#(cyc)=0.15 : partSize#(cyc)=Rnd(1.0,4.0)
   partGravity#(cyc)=Rnd(1.0,1.5)
   partFade#(cyc)=0.03
  EndIf
  If partType(cyc)=5 ;dust
   EntityColor part(cyc),100,80,50 
   partAlpha#(cyc)=Rnd(0.2,0.5)
   ;partSize#(cyc)=Rnd(1.0,4.0)
   partGravity#(cyc)=0.5
  EndIf
  If partType(cyc)=6 ;water
   EntityColor part(cyc),40,80,120
   partGravity#(cyc)=Rnd(0.75,1.25)
   partFlight#(cyc)=0.3 
   partFade#(cyc)=0.015
  EndIf
  If partType(cyc)=7 ;small fire
   EntityColor part(cyc),220,Rnd(0,100),0
   partSize#(cyc)=Rnd(1.0,4.0)
   partGravity#(cyc)=Rnd(0.75,1.25)
   partFade#(cyc)=0.03
  EndIf
  If partType(cyc)=8 ;multi-coloured
   EntityColor part(cyc),Rnd(100,250),Rnd(100,250),Rnd(100,250) 
  EndIf
  If partType(cyc)=9 ;green mist
   EntityColor part(cyc),0,Rnd(100,180),0
   partGravity#(cyc)=Rnd(0.75,1.25)
   partFade#(cyc)=0.03
  EndIf
  If partType(cyc)=10 ;explosion (fire)
   EntityColor part(cyc),220,Rnd(0,100),0
   partSize#(cyc)=Rnd(5.0,10.0)
   partAlpha#(cyc)=Rnd(0.8,1.0)
  EndIf
  If partType(cyc)=11 ;explosion (foam)
   randy=Rnd(100,200)
   EntityColor part(cyc),randy,randy,randy
   partSize#(cyc)=Rnd(5.0,10.0)
   partAlpha#(cyc)=Rnd(0.6,0.8)
  EndIf
  If partType(cyc)=12 ;explosion (water)
   EntityColor part(cyc),40,80,120
   partSize#(cyc)=Rnd(5.0,10.0)
   partAlpha#(cyc)=Rnd(0.7,0.9)
  EndIf
  If partType(cyc)=13 ;explosion (beer)
   EntityColor part(cyc),Rnd(50,150),50,0
   partSize#(cyc)=Rnd(5.0,10.0)
   partAlpha#(cyc)=Rnd(0.7,0.9)
  EndIf
  If partType(cyc)=14 ;beer (small)
   EntityColor part(cyc),Rnd(50,150),50,0
   partGravity#(cyc)=Rnd(0.75,1.25)
   partFlight#(cyc)=0.3 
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
Function CreateSpurt(x#,y#,z#,density,style)
 If optFX>0
  If optFX=<1 Then density=density/2
  For count=1 To density 
   If style<99 Then CreateParticle(Rnd(x#-1,x#+1),Rnd(y#-1,y#+1),Rnd(z#-1,z#+1),style)
   If style=99 
    CreateParticle(Rnd(x#-1,x#+1),Rnd(y#-1,y#+1),Rnd(z#-1,z#+1),3) 
    CreateParticle(Rnd(x#-1,x#+1),Rnd(y#-1,y#+1),Rnd(z#-1,z#+1),4)
   EndIf
  Next
 EndIf
End Function

;PARTICLE CYCLE
Function ParticleCycle()
 For cyc=1 To no_particles
  If partState(cyc)>0
   ;gravity
   If partGravity#(cyc)>-3.0 Then partGravity#(cyc)=partGravity#(cyc)-0.05
   If partType(cyc)=2 And partGravity#(cyc)<0.05 Then partGravity#(cyc)=0.05
   partY#(cyc)=partY#(cyc)+partGravity#(cyc)
   ;flight
   MoveEntity part(cyc),0,0,partFlight#(cyc)
   partX#(cyc)=EntityX(part(cyc))
   partZ#(cyc)=EntityZ(part(cyc))
   ;update properties
   PositionEntity part(cyc),partX#(cyc),partY#(cyc),partZ#(cyc)
   RotateEntity part(cyc),0,partA#(cyc),0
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
;/////////////////////// GORE & SCARRING /////////////////////////
;-----------------------------------------------------------------

;SCAR SPECIFIC LIMB
Function ScarLimb(cyc,limb,chance)
 If limb=0 Then chance=chance*2
 randy=Rnd(0,chance)
 If randy=0 And pScar(cyc,limb)=<4
  ;add scarring
  pScar(cyc,limb)=pScar(cyc,limb)+1
  ;lose accessories?
  If limb=1
   randy=Rnd(0,8)
   If randy=0 And charHat(pChar(cyc))>0
    HideEntity FindChild(p(cyc),"BandA")
    HideEntity FindChild(p(cyc),"BandB")
    HideEntity FindChild(p(cyc),"CapA")
    HideEntity FindChild(p(cyc),"Hat")
    HideEntity FindChild(p(cyc),"Helmet")
    HideEntity FindChild(p(cyc),"Horns")
   EndIf
   If randy=1 And charSpecs(pChar(cyc))>0 Then HideEntity FindChild(p(cyc),"Specs")
   If randy=2 And charSpecs(pChar(cyc))>0 Then HideEntity FindChild(p(cyc),"LensA")
   If randy=3 And charSpecs(pChar(cyc))>0 Then HideEntity FindChild(p(cyc),"LensB")
  EndIf
 EndIf
End Function

;SCAR WHOLE BODY
Function ScarArea(cyc,x#,y#,z#,chance)
 For limb=0 To 40
  If pLimb(cyc,limb)>0
   limbX#=EntityX(pLimb(cyc,limb),1)
   limbY#=EntityY(pLimb(cyc,limb),1)
   limbZ#=EntityZ(pLimb(cyc,limb),1)
   If x#>limbX#-8 And x#<limbX#+8 And z#>limbZ#-8 And z#<limbZ#+8 And y#>limbY#-8 And y#<limbY#+8
    If limb=1 Then risk=chance*2 Else risk=chance
    ScarLimb(cyc,limb,risk)
   EndIf
  EndIf
  If limb=1 Then risk=chance*2 Else risk=chance
  If checkX#=0 And checkY#=0 And checkZ#=0 Then ScarLimb(cyc,limb,risk)
 Next
End Function

;MANAGE SCARS
Function ManageScars(cyc)
 For limb=0 To 40
  If pScar(cyc,limb)=<4
   ;heal scars
   randy=Rnd(0,20000)
   If randy=0 Or (randy=1 And limb=1) Then pScar(cyc,limb)=pScar(cyc,limb)-1
   If pScar(cyc,limb)<0 Then pScar(cyc,limb)=0
   ;prevent gore
   If (optGore=0 Or limb=0) And pScar(cyc,limb)>1 Then pScar(cyc,limb)=1
   If limb=1 And pScar(cyc,limb)>3 Then pScar(cyc,limb)=3
   ;apply scars (standard)
   If pScar(cyc,limb)<>pOldScar(cyc,limb) And pLimb(cyc,limb)>0
    If limb=1 And tFaceScar(pScar(cyc,limb))>0
     EntityTexture pLimb(cyc,limb),tFaceScar(pScar(cyc,limb)),0,5
     EntityTexture pLimb(cyc,37),tFaceScar(pScar(cyc,limb)),0,5
     hatter=pScar(cyc,limb)-1
     If hatter>0
      EntityTexture FindChild(p(cyc),"BandA"),tFaceScar(hatter),0,5
      EntityTexture FindChild(p(cyc),"BandB"),tFaceScar(hatter),0,5
      EntityTexture FindChild(p(cyc),"CapA"),tFaceScar(hatter),0,5
      EntityTexture FindChild(p(cyc),"Hat"),tFaceScar(hatter),0,5
      EntityTexture FindChild(p(cyc),"Helmet"),tFaceScar(hatter),0,5
      EntityTexture FindChild(p(cyc),"Horns"),tFaceScar(hatter),0,5
     EndIf
    EndIf
    If limb=>2 And limb=<3 And tBodyScar(pScar(cyc,limb))>0 Then EntityTexture pLimb(cyc,limb),tBodyScar(pScar(cyc,limb)),0,5
    If limb=>4 And limb=<29 And tArmScar(pScar(cyc,limb))>0 Then EntityTexture pLimb(cyc,limb),tArmScar(pScar(cyc,limb)),0,5
    If limb=>30 And limb=<36 And tLegScar(pScar(cyc,limb))>0 Then EntityTexture pLimb(cyc,limb),tLegScar(pScar(cyc,limb)),0,5
   EndIf
   ;apply scars (to hair)
   If pScar(cyc,limb)<>pOldScar(cyc,limb) And limb=0 And tBodyScar(pScar(cyc,limb))>0
    For count=1 To 15
     EntityTexture FindChild(p(cyc),hairFile$(count)),tBodyScar(pScar(cyc,limb)),0,5
    Next
   EndIf
   ;store status
   pOldScar(cyc,limb)=pScar(cyc,limb)
  EndIf
 Next 
End Function