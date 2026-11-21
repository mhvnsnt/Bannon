;-------------------------------------------------------------------------
;/////////////////////// THE MAKING OF A PROPHET /////////////////////////
;-------------------------------------------------------------------------
;~~~~~~~~~~~~~~~~~~~~~ Copyright © Mat Dickie 2010 ~~~~~~~~~~~~~~~~~~~~~~~
;~~~~~~~~~~ This program may not be re-released under any other ~~~~~~~~~~
;~~~~~~~ identity or sold commercially without express permission. ~~~~~~~
;~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

;FILE STRUCTURE
SeedRnd(MilliSecs())
AppTitle "The Making Of A Prophet"
Include "Values.bb"
Include "Texts.bb"
Include "Functions.bb"
Include "Data.bb"
Include "Menus.bb"
Include "Credits.bb"
Include "World.bb"
Include "Editor.bb"
Include "Players.bb"
Include "Anims.bb"
Include "Attacks.bb"
Include "AI.bb"
Include "Weapons.bb"
Include "Particles.bb"
Include "Story.bb"
Include "Promos.bb"
Include "Discourses.bb"
Include "Quotes.bb"

;INITIATE ENGINE 
LoadOptions()
ChangeResolution(optMenuRes,0)
SetBuffer BackBuffer()
AutoMidHandle True
EnableDirectInput True
HidePointer
MoveMouse rX#(800),rY#(600)
SeedRnd(MilliSecs())   

;LOADING PROCESS
;intro
Intro()
;load media
LoadImages()
LoadTextures()
LoadWeaponData()
;restore
slot=0
LoadUniverse()
LoadProgress(slot)
LoadChars(slot)
;rearrange characters
;ResetIncarnation()
;counter=0 : homer=1
;For char=1 To no_chars
 ;counter=counter+1
 ;If counter>12 
  ;Repeat
   ;homer=homer+1
   ;If homer>20 Then homer=1
  ;Until areaInhabitable(homer)>0
  ;counter=0
 ;EndIf
 ;charHome(char)=homer
 ;charName$(char)=GenerateName$(char)
 ;charSpouse(char)=0
 ;charOffspring(char)=0
 ;charMother(char)=0
 ;charFather(char)=0
;Next


;SCREEN MANAGEMENT
SeedRnd(MilliSecs())
screen=1
Repeat
 ;load screen
 If screen>0
  LoadScreen(screen)
 EndIf
 ;get-out clause
 If KeyDown(56) And KeyDown(45) Then End
Until screen=0
End 

;SCREEN ACCESS
Function LoadScreen(request)
 ;main menus
 If request=1 Then MainMenu()
 If request=2 Then Options()
 If request=3 Then RedefineKeys()
 If request=4 Then RedefineGamepad()
 If request=5 Then Credits()
 If request=6 Then Outro()
 ;setup menus
 If request=10 Then SelectPlaySlot() 
 If request=11 Then SelectEditSlot() 
 If request=12 Then SelectCharacter()
 If request=13 Then ConfirmUniverse()
 If request=14 Then SelectArea()
 If request=15 Then SelectScene()
 ;3D scenes
 If request=50 Then Gameplay()
 If request=51 Then Editor()
 ;If request=60 Then SpriteRender()
End Function

;DELIBERATE CRASH LOOPHOLE
Function LoopHole()
 LoopHole()
End Function

;--------------------------------------------------------------------------
;/////////////////////////// 50. GAMEPLAY /////////////////////////////////
;--------------------------------------------------------------------------
Function Gameplay()
;adjust resolution
ChangeResolution(optGameRes,1)
ResetTextures()
;prepare story elements
gamQuote=Rnd(1,no_quotes)
gamLocation=charLocation(charStar)
MapLoader("Please Wait","Preparing Story",0)
PrepareStory()
;load atmosphere
MapLoader("Please Wait","Loading Atmosphere",0)
LoadAtmos()
;fader
fader=CreateSprite()
ScaleSprite fader,20,20
SpriteViewMode fader,1
fadeAlpha#=0 : fadeTarget#=0
EntityAlpha fader,fadeAlpha#
EntityColor fader,255,255,255
;load world
MapLoader("Please Wait","Loading World",1)
LoadWorld()
;load characters
no_plays=0
For char=1 To no_chars
 charPlayer(char)=0
 If charLocation(char)=gamLocation 
  no_plays=no_plays+1
  If no_plays>optPlayLim Then no_plays=optPlayLim
  pChar(no_plays)=char : charPlayer(char)=no_plays
  If (gamStory=>20 And gamStory=<21 And gamLocation=19) Or (gamStory=54 And gamLocation=15) 
   If charHolding(char)=0 And char<>charStar And char<>charJesus Then AssignWeapon(char,Rnd(8,9))
  EndIf
 EndIf
 If charHolding(char)>0 Then stockLocation(charHolding(char))=charLocation(char)
Next
LoadPlayers()
;clock default costume
charHairStyle(0)=charHairStyle(charStar)
charFace(0)=charFace(charStar)
charUpperCostume(0)=charUpperCostume(charStar)
charLowerCostume(0)=charLowerCostume(charStar)
charUpperRobe(0)=charUpperRobe(charStar)
charLowerRobe(0)=charLowerRobe(charStar)
;clean textures
MapLoader("Please Wait","Cleaning Textures",3)
RestoreTextures()
;load weapons
MapLoader("Please Wait","Loading Weapons",3)
PrepareManifestations()
no_weaps=0
For cyc=1 To weapStock
 If stockLocation(cyc)=gamLocation Then no_weaps=no_weaps+1 : weapID(no_weaps)=cyc
Next
If no_weaps>0 Then LoadWeapons()
;load particles
If optFX>0
 MapLoader("Please Wait","Loading Effects",3)
 no_particles=1000 
 If optFX=1 Then no_particles=no_particles/2
 LoadParticles()
EndIf
;load pools
If optFX>0
 no_pools=50 
 If optFX=<1 Then no_pools=no_pools/2
 LoadPools()
EndIf
;enable collisions
MapLoader("Please Wait","Preparing To Play",3)
UpdateWorld
SetCollisions()
;reset world
gamPromo=0 : promoTim=0
promoActor(1)=0 : promoActor(2)=0 : promoActor(3)=0
;frame rating
optPause=0
timer=CreateTimer(optFrameRate)
SeedRnd(MilliSecs())
;MAIN LOOP
delayTim=100
go=0 : gotim=-delayTim : keytim=20
While go=0

 Cls
 frames=WaitTimer(timer)
 For framer=1 To frames
	
  ;COUNTERS
  keytim=keytim-1
  If keytim<1 Then keytim=0
	
  ;PORTAL
  gotim=gotim+1
  If gotim>40 And keytim=0 
   ;quit
   If gamPromo=0 And gamTrial=0
    If pAnim(camFoc)<>160 And pAnim(camFoc)<>161 And pAnim(camFoc)<>162 And pAnim(camFoc)<>163 And pAnim(camFoc)<>164 And pAnim(camFoc)<>166 And pAnim(camFoc)<>167
     If KeyDown(1) Then go=-1  
    EndIf
   EndIf
   ;go to trial
   If KeyDown(56) And KeyDown(207) Then gamTrial=Rnd(1,5) : go=2
  EndIf
  
  ;ppppppppppppppppppppppp PAUSE LOOP pppppppppppppppppppppppppppppppp
  ;pause toggle
  If (KeyDown(25) And gotim>20 And keytim=0) Or (KeyDown(1) And optPause=1)
   PlaySound sMenuSelect : keytim=10
   If optPause=1 Then optPause=0 Else optPause=1
  EndIf
  ;pause loop
  If optPause=0  

   ;FIDDLES
   If gotim>40 And keytim=0
    ;cause limb loss
    If KeyDown(56) And KeyDown(47) Then ScarLimb(camFoc,Rnd(0,50),0)
    ;instant meter refills
    If KeyDown(56) And KeyDown(59) And keytim=0 Then charHealth(charStar)=1000 : ProduceSound(0,sMiracle,22050,1) : keytim=10
    If KeyDown(56) And KeyDown(60) And keytim=0 Then charMind(charStar)=1000 : ProduceSound(0,sMiracle,22050,1) : keytim=10
    If KeyDown(56) And KeyDown(61) And keytim=0 Then charSoul(charStar)=1000 : ProduceSound(0,sMiracle,22050,1) : keytim=10 
    ;unlock miracles
    If KeyDown(19) And KeyDown(50)
     ProduceSound(0,sMiracle,22050,1) : keytim=10 
     For count=1 To 20
      powerLearned(count)=1
     Next
    EndIf
    ;texture foliage
    ;If KeyDown(33) Then PrepareFoliage() : keytim=20
   EndIf
 
   ;PLAYERS
   ;overshadowing
   cyc=charPlayer(charStar)
   If charPower(charStar)=14 And gamPromo=0 And ((pAnim(cyc)=>24 And pAnim(cyc)=<25) Or (pAnim(cyc)=>194 And pAnim(cyc)=<195))
    If charOvershadow(charStar)<>charStar
     If charOvershadow(charStar)>0 Then pControl(charPlayer(charOvershadow(charStar)))=3 Else pControl(charPlayer(charOvershadow(charStar)))=0
    EndIf
   Else
    If charOvershadow(charStar)>0 And charOvershadow(charStar)<>charStar Then pControl(charPlayer(charOvershadow(charStar)))=0
    charOvershadow(charStar)=0
   EndIf
   ;cycles
   PlayerCycle()
   DisplayPlayers()
   ;preserve old positions
   For cyc=1 To no_plays
    pOldX#(cyc)=pX#(cyc)
    pOldY#(cyc)=pY#(cyc)
    pOldZ#(cyc)=pZ#(cyc)
   Next 
   ;find exits
   gamNewLocation=0 : gamExit=0
   cyc=charPlayer(charStar)
   If gotim>0 ;And gamStory<>35
    For count=1 To 4
     If areaDestination(gamLocation,count)>0
      If pX#(cyc)>areaExitX1#(gamLocation,count)-50 And pX#(cyc)<areaExitX2#(gamLocation,count)+50 And pZ#(cyc)>areaExitZ1#(gamLocation,count)-50 And pZ#(cyc)<areaExitZ2#(gamLocation,count)+50
       gamNewLocation=areaDestination(gamLocation,count)
       gamExit=count
       If pX#(cyc)>areaExitX1#(gamLocation,count) And pX#(cyc)<areaExitX2#(gamLocation,count) And pZ#(cyc)>areaExitZ1#(gamLocation,count) And pZ#(cyc)<areaExitZ2#(gamLocation,count)
        go=1
       EndIf
      EndIf
     EndIf
    Next
   EndIf

   ;STORYLINES 
   ;manage timers
   For count=100 To 200
    promoBlock(count)=promoBlock(count)-1
    If promoBlock(count)<0 Then promoBlock(count)=0
   Next
   promoDelay=promoDelay-1
   If promoDelay<0 Then promoDelay=0 
   gamStoryDelay=gamStoryDelay-1
   If gamStoryDelay<0 Then gamStoryDelay=0
   ;trigger storylines
   FindStorylines()
   ;active promo
   If gamPromo>0 
    ;timer
    If promoStage<>1 Then promoTim=promoTim+1 
    ;speed up
    If KeyDown(1) Or KeyDown(28) Or ButtonPressed()
	 If promoStage<>1 And promoTim>25 And promoTim<9975 And keytim=0
	  promoTim=promoTim+100 : keytim=10 
	  If promoTim>9975 Then promoTim=9975
	 EndIf 
    EndIf  
    ;options
    If promoStage=1 And keytim=0
	 If (KeyDown(200) Or JoyYDir()=-1) And foc=2 Then foc=1 : PlaySound sMenuSelect : keytim=6
	 If (KeyDown(208) Or JoyYDir()=1) And foc=1 Then foc=2 : PlaySound sMenuSelect : keytim=6
	 If foc<1 Then foc=1
	 If foc>2 Then foc=2 
	 If charMind(charStar)<0 Then foc=2
	 ;confirm
     If KeyDown(28) Or ButtonPressed()
	  PlaySound sMenuGo : keytim=10
	  If foc=1 Then promoStage=2 : promoTim=300
	  If foc=2 Then promoStage=3 : promoTim=300
	 EndIf
	 ;cancel
     If KeyDown(1) Or charMind(charStar)<0
	  PlaySound sMenuGo : keytim=10
	  promoStage=3 : promoTim=300
	 EndIf 
	 ;prepare return camera
	 If (promoStage=2 And gamPromo<>148) Or promoStage=3
	  If promoActor(1)=charPlayer(charStar) Then camFoc=promoActor(2)
	  If promoActor(2)=charPlayer(charStar) Then camFoc=promoActor(1)
	 EndIf
	 ;animated effects
	 cyc=charPlayer(charStar) : v=promoActor(2)
	 If (gamPromo=102 Or gamPromo=105) And promoStage=2 ;drop weapon
	  If pAnim(cyc)<20 Then ChangeAnim(cyc,52)
	  If pAnim(cyc)<>52 Then DropWeapon(cyc,0) 
	 EndIf
	 If gamPromo=103 And promoStage=2 ;sit down
	  If pAnim(cyc)<20 Then ChangeAnim(cyc,20)
	 EndIf 
	 If (gamPromo=104 And promoStage=2) Or (gamPromo=136 And promoStage=2) ;stand up
	  If pAnim(cyc)=21 Or pAnim(cyc)=23 Or pAnim(cyc)=24 Then ChangeAnim(cyc,22)
	  If pAnim(cyc)=150 Then ChangeAnim(cyc,151) 
	  If pAnim(cyc)=152 Then ChangeAnim(cyc,153)
	  If pAnim(cyc)=154 Or pAnim(cyc)=158 Then ChangeAnim(cyc,155) 
	  If pAnim(cyc)=156 Then ChangeAnim(cyc,157)
	  If pAnim(cyc)=191 Then ChangeAnim(cyc,192) 
	 EndIf 
	 If (gamPromo=117 Or gamPromo=118) And promoStage=2 Then HandOver(cyc,v) ;hand over item
	 If gamPromo=119 And promoStage=2 Then HandOver(v,cyc) ;receive item 
	 If (gamPromo=175 Or gamPromo=178) And promoStage=2 ;restore costume
	  ProduceSound(0,sMiracle,22050,1)
	  AdoptCostume(pChar(cyc),2) : charRole(pChar(cyc))=2
	  If GetGender(pChar(cyc))=1 Then charHatStyle(pChar(cyc))=10 
	  ApplyCostume(cyc)
	 EndIf 
	EndIf
   EndIf

   ;WEAPONS
   If no_weaps>0
    WeaponCycle()
   EndIf

   ;PARTICLE EFFECTS
   If optFX>0
    ;particles
    ParticleCycle()
    ;particles
    ExplosionCycle()
    ;pools
    PoolCycle()
   EndIf
   ;fire sources
   If optFX>0
    For count=1 To 4
     limb=FindChild(wArchitecture,"Fire"+Dig$(count,10))
     If limb>0
      CreateParticle(EntityX(limb),EntityY(limb),EntityZ(limb),-1,1)
      randy=Rnd(0,10)
      If randy=<1 Then CreateParticle(EntityX(limb),EntityY(limb),EntityZ(limb),-1,2)
      If randy=2 Then CreateParticle(EntityX(limb),EntityY(limb),EntityZ(limb),-1,13)
     EndIf
    Next
   EndIf

   ;ATMOSPHERE
   ManageAtmos()
   ;wireframe wear off
   If charPower(charStar)<>15 And optWireFrame=1
    ProduceSound(0,sMiracle,22050,0.5)
    optWireFrame=0 : WireFrame optWireFrame
   EndIf
   ;frame rate wear off
   If (charPower(charStar)<>9 Or gamPromo>0) And optFrameRate<>30
    optFrameRate=30
    FreeTimer timer
    timer=CreateTimer(optFrameRate) 
   EndIf
   ;word of god
   speeder#=0.01
   If pAnim(camFoc)=23 And pPranaY(camFoc)=>37 Then speeder#=0.05
   If gamPromo>0 And chWordVol#<chWordTargetVol# Then speeder#=0.05
   If pAnim(camFoc)<>23 And pAnim(camFoc)<>24 And pAnim(camFoc)<>25 And pAnim(camFoc)<>140
    If chWordVol#>chWordTargetVol# And chWordVol#>0.25 Then speeder#=0.05
   EndIf
   If chWordVol#<chWordTargetVol# Then chWordVol#=chWordVol#+speeder#
   If chWordVol#>chWordTargetVol# Then chWordVol#=chWordVol#-speeder#
   If chWordVol#<0 Then chWordVol#=0
   If chWordVol#>1.0 Then chWordVol#=1.0
   ChannelVolume chWord,chWordVol#
   chWordTargetVol#=0
   If charPower(charStar)>0 Then chWordTargetVol#=0.1
   ;prison doors
   If gamLocation=4
    For count=1 To 6
     limb=FindChild(wArchitecture,"Bars"+Dig$(count,10))
     If gamPromo=0 Or (gamPromo=35 And promoTim>350)
      If gamStory<>35 Or (gamPromo=35 And promoTim>350) Then gamPrison(count)=gamPrison(count)-1
      If gamPrison(count)<0 Then gamPrison(count)=0
      If gamPrison(count)=1
       ProduceSound(limb,sPrison,22050,1) 
       For v=1 To no_plays
        If FindPrison(v,1)=count
         pAgenda(v)=-1 : pSitAgenda(v)=0 : pTX#(v)=EntityX(limb) : pTZ#(v)=EntityZ(limb)
         If pZ#(v)>240 Then pTZ#(v)=pTZ#(v)+20 Else pTX#(v)=pTX#(v)+20
        EndIf
       Next
      EndIf
      randy=Rnd(0,10000)
      If randy=<1 And gamPrison(count)=0 And gamStory<>36 Then ProduceSound(limb,sPrison,22050,1) : gamPrison(count)=Rnd(1000,10000)
     EndIf 
     If gamPrison(count)>0
      PositionEntity limb,EntityX(limb),-64,EntityZ(limb)
     Else 
      PositionEntity limb,EntityX(limb),-224,EntityZ(limb)
     EndIf
    Next
   EndIf
   ;kaba door
   If gamLocation=14
    open=0
    If gamStory=>52
     For v=1 To no_plays
      If InsideKaba(pX#(v),pY#(v),pZ#(v)) Then open=1
      If gamStory=>52 And (pChar(v)=charStar Or pChar(v)=charJesus)
       If pX#(v)>110 And pX#(v)<145 And pZ#(v)>15 And pZ#(v)<45 And pY#(v)<90 Then open=1
      EndIf
     Next
     If InsideKaba(camX#,camY#,camZ#) Then open=1
    EndIf
    If open=1 And AnimTime(wArchitecture)=<0 
     SetAnimTime wArchitecture,1
     Animate wArchitecture,3,1
    EndIf
    If open=0 And AnimTime(wArchitecture)=>100
     SetAnimTime wArchitecture,99
     Animate wArchitecture,3,-1 
    EndIf
   EndIf

  ;ppppppppppppppppppppp END OF PAUSE LOOP pppppppppppppppppppppppp
  EndIf

  ;CAMERA
  Camera() 
  ;fader
  fadeTarget#=0 : fadeSpeed#=0.01
  If gamPromo=41 Then fadeSpeed#=0.005
  If pAnim(charPlayer(charStar))=162 Or pAnim(charPlayer(charStar))=163 Or pAnim(charPlayer(charStar))=167
   If gamPromo<>41 Then fadeTarget#=1.0 : fadeSpeed#=0.0015 
  EndIf
  If gamStory=61 Then fadeTarget#=1.0 : fadeSpeed#=0.0015 
  If fadeAlpha#<fadeTarget# Then fadeAlpha#=fadeAlpha#+fadeSpeed#
  If fadeAlpha#>fadeTarget# Then fadeAlpha#=fadeAlpha#-fadeSpeed#
  If fadeAlpha#<0 Then fadeAlpha#=0
  If fadeAlpha#>1.0 Then fadeAlpha#=1.0
  PositionEntity dummy,camX#,camY#,camZ#
  RotateEntity dummy,EntityPitch(cam),EntityYaw(cam),EntityRoll(cam)
  MoveEntity dummy,0,0,3
  PositionEntity fader,EntityX(dummy),EntityY(dummy),EntityZ(dummy)
  EntityAlpha fader,fadeAlpha# 
  If fadeAlpha#=>0.99 And fadeTarget#=>1.0 And gamPromo<>41 Then go=-2
  ;music
  ManageMusic()

 ;UPDATE WORLD
 If optPause=0 Then UpdateWorld
 Next

 ;ANIMATION OVERRIDE
 If optPause=0
  For cyc=1 To no_plays
   ;body swaying
   limb=FindChild(p(cyc),"Body")
   RotateEntity limb,EntityPitch(limb)+pBodyXA#(cyc),EntityYaw(limb),EntityRoll(limb)+pBodyZA#(cyc) 
   ;hugging offset
   If pAnim(cyc)=30 Or pAnim(cyc)=31
    v=pHugging(cyc)
    limb=FindChild(p(cyc),"Body")
    offset#=charHeight(pChar(cyc))-charHeight(pChar(v))
    offset#=offset#+PercentOf#(pY#(cyc)-pY#(v),250)
    If offset#>50 Then offset#=50
    If offset#<-40 Then offset#=-40
    RotateEntity limb,EntityPitch(limb)+offset#,EntityYaw(limb),EntityRoll(limb)
   EndIf
   ;pointed arm
   If pAnim(cyc)=25 And pAnimTim(cyc)>5
    If pFoc(cyc)>0 And powerHand(charPower(pChar(cyc)))=<1
     PointArm(cyc,FindChild(p(pFoc(cyc)),"Head"))
    EndIf
   EndIf
   ;pointed heads/eyes
   If HeadViable(cyc)
    PositionEntity dummy,pLookX#(cyc),pLookY#(cyc),pLookZ#(cyc)
    PointHead(cyc,dummy)
    If pFoc(cyc)>0
     LookAtPerson(cyc,pFoc(cyc))
    Else
     LookAtObject(cyc,dummy)
    EndIf
   Else
    RotateEntity FindChild(p(cyc),"L_Eye"),0,0,0
    RotateEntity FindChild(p(cyc),"R_Eye"),0,0,0
   EndIf
   ;boss-eyed
   If pDizzyTim(cyc)>0 Or charMind(pChar(cyc))<0 Or charPower(pChar(cyc))=20 Then LookAtPerson(cyc,cyc) 
   ;hood limitations
   If charHatStyle(pChar(cyc))=4 Or charHatStyle(pChar(cyc))=10
    limb=FindChild(p(cyc),"Head")
    If EntityPitch(limb)<-10 Then RotateEntity limb,-10,EntityYaw(limb),EntityRoll(limb)
    If EntityPitch(limb)>10 Then RotateEntity limb,10,EntityYaw(limb),EntityRoll(limb)
    If EntityYaw(limb)<-20 Then RotateEntity limb,EntityPitch(limb),-20,EntityRoll(limb)
    If EntityYaw(limb)>20 Then RotateEntity limb,EntityPitch(limb),20,EntityRoll(limb) 
   EndIf
   ;chinning rubbing limitations
   If pAnim(cyc)=0 And FindActor(cyc)>0 And pPromoStance(cyc)=3
    If EntityPitch(limb)>10 Then RotateEntity limb,10,EntityYaw(limb),EntityRoll(limb)
    If EntityYaw(limb)<-10 Then RotateEntity limb,EntityPitch(limb),-10,EntityRoll(limb)
   EndIf
  Next
 EndIf

 ;RENDER SCENE
 RenderWorld 1
  
 ;POST-RENDER DETAILS
 For cyc=1 To no_plays
  ;clock true positions
  For limb=1 To 50
   If pLimb(cyc,limb)>0
    pLimbX#(cyc,limb)=EntityX#(pLimb(cyc,limb),1)
    pLimbY#(cyc,limb)=EntityY#(pLimb(cyc,limb),1)
    pLimbZ#(cyc,limb)=EntityZ#(pLimb(cyc,limb),1)
   EndIf
  Next
  ;reset expressions
  ResetExpressions(cyc)
 Next

 ;DISPLAY
 ;chakra map
 If gamPromo=0 And camFoc=charPlayer(charStar)
  cyc=camFoc
  If (pAnim(cyc)=23 And pAnimTim(cyc)>10) Or pAnim(cyc)=24 Or pAnim(cyc)=194 Or pAnim(cyc)=195
   If charSoul(pChar(cyc))=>0 Then DisplayChakraMap(cyc,rX#(660),rY#(300))
  EndIf
 EndIf
 ;meters
 cyc=charPlayer(charStar)
 If charPower(charStar)>0 And charOvershadow(charStar)>0 Then cyc=charPlayer(charOvershadow(charStar))
 If pAnim(cyc)<>162 And pAnim(cyc)<>163 And pAnim(cyc)<>167 And camType<>16 And gamPromo<>48
  DisplayMeters(cyc)
 EndIf
 ;map preview
 If gamNewLocation>0
  PreviewJourney(rX#(400),rY#(85),gamLocation,gamNewLocation)
 EndIf
 ;diagnostics
 ;diagnose=1
 ;If KeyDown(42) Or diagnose=1
  ;SetFont fontStory(2)
  ;Outline("Prison: "+FindPrison(charPlayer(charStar),1),100,100,0,0,0,255,255,255)
  ;Outline("Foc: "+charName$(pChar(pFoc(charPlayer(charJesus))))+" ("+pFocBlock(charPlayer(charJesus))+")",100,120,0,0,0,255,255,255)
  ;Outline("Spouse: "+charSpouse(charJesus)+". "+charName$(charSpouse(charJesus)),100,140,0,0,0,255,255,255)
  ;Outline("Promo: "+charPromo(charJesus),100,160,0,0,0,255,255,255)
  ;Outline("X: "+pX#(camFoc),100,150,0,0,0,255,255,255)
  ;Outline("Y: "+pY#(camFoc),100,165,0,0,0,255,255,255)
  ;Outline("Z: "+pZ#(camFoc),100,180,0,0,0,255,255,255) 
  ;Outline("pA#: "+pA#(camFoc),100,195,0,0,0,255,255,255)
  ;Outline("camX: "+camX#,100,250,0,0,0,255,255,255)
  ;Outline("camY: "+camY#,100,265,0,0,0,255,255,255)
  ;Outline("camZ: "+camZ#,100,280,0,0,0,255,255,255) 
  ;Outline("AtWar: "+AtWar(charPlayer(charJesus)),100,230,0,0,0,255,230,200)
  ;Outline("Quraysh: "+CountInScene(1),100,250,0,0,0,255,230,200)
  ;Outline("Muslims: "+CountInScene(2),100,265,0,0,0,255,230,200)
  ;Outline("Anger: "+charAngerTim(charPilate,charJesus),100,250,0,0,0,255,255,255)
  ;If gamLocation=14
   ;Outline("Purified: "+PurifiedKaba(),100,265,0,0,0,255,255,255)
  ;EndIf
  ;Outline("VidMem: "+GetFigure$(AvailVidMem()),100,285,0,0,0,255,255,255)
  ;Outline("Warrant: "+textCrime$(areaWarrant(gamLocation)),100,300,0,0,0,255,255,255)
 ;EndIf 
 ;promo text
 If gamPromo>0
  DisplayPromo()
 EndIf
 ;paused prompt
 If optPause=1 Then DrawOption(-1,rX#(400),rY#(300),"PAUSED","")
 ;mask shaky start
 If gotim=<0 Then MapLoader("Please Wait","Preparing To Play",3)

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()
 ;save preview shot
 If go=-1
  slotPreview(slot)=CreateImage(GraphicsWidth(),GraphicsHeight())
  GrabImage slotPreview(slot),GraphicsWidth()/2,GraphicsHeight()/2
 EndIf

Wend
;restore sound
If go<>-2 Then Loader("Please Wait","Restoring Sound")
FreeTimer timer
StopChannel chAtmos
If ChannelPlaying(chFire) Then StopChannel chFire
StopChannel chWord
FreeEntity camListener
;remove camera
If go<>-2 Then Loader("Please Wait","Removing Camera")
FreeEntity cam
FreeEntity camPivot
FreeEntity dummy
FreeEntity light
FreeEntity lightPivot
;remove world
If go<>-2 Then Loader("Please Wait","Removing World")
FreeEntity wTerrain
If wArchitecture>0 Then FreeEntity wArchitecture
FreeEntity wSky
FreeEntity wWater
;remove players
For cyc=1 To no_plays
 If go<>-2 Then Loader("Please Wait","Removing Player "+cyc) 
 FreeEntity p(cyc)
 FreeEntity pPivot(cyc)
 FreeEntity pShadow(cyc)
 charX#(pChar(cyc))=pX#(cyc) : charZ#(pChar(cyc))=pZ#(cyc)
 charY#(pChar(cyc))=pY#(cyc) : charA#(pChar(cyc))=pA#(cyc)
 charAnim(pChar(cyc))=pAnim(cyc)
 If charAnim(pChar(cyc))<20 Or charAnim(pChar(cyc))=30 Or charAnim(pChar(cyc))=31 Then charAnim(pChar(cyc))=0
 For limb=1 To 50
  charScar(pChar(cyc),limb)=pScar(cyc,limb)
 Next
 For limb=0 To 5
  charInjured(pChar(cyc),limb)=pInjured(cyc,limb)
 Next
 charDizzyTim(pChar(cyc))=pDizzyTim(cyc)
 charBlindTim(pChar(cyc))=pBlindTim(cyc)
 charHolding(pChar(cyc))=weapID(pHolding(cyc))
Next
;remove weapons
If no_weaps>0
 For cyc=1 To no_weaps
  If go<>-2 Then Loader("Please Wait","Removing Weapons") 
  FreeEntity weap(cyc)
  FreeEntity weapGround(cyc)
  FreeEntity weapWall(cyc) 
  stockHidden(weapID(cyc))=weapHidden(cyc)
  stockScar(weapID(cyc))=weapScar(cyc)
  stockX#(weapID(cyc))=weapX#(cyc)
  stockY#(weapID(cyc))=weapY#(cyc)
  stockZ#(weapID(cyc))=weapZ#(cyc)
  stockA#(weapID(cyc))=weapA#(cyc)
  If weapCarrier(cyc)>0 Then stockCarrier(weapID(cyc))=pChar(weapCarrier(cyc)) Else stockCarrier(weapID(cyc))=0
 Next
EndIf
;remove particles
If optFX>0
 If go<>-2 Then Loader("Please Wait","Removing Effects")
 For cyc=1 To no_particles
  FreeEntity part(cyc)
 Next
 For cyc=1 To no_pools
  FreeEntity pool(cyc)  
 Next
EndIf
;universal flush
ClearWorld 1,1,0
ClearCollisions
;process photo
If go<0 
 If go<>-2 Then Loader("Please Wait","Saving Photo") 
 ResizeImage slotPreview(slot),200,150
 SaveImage(slotPreview(slot),"Data/Slot0"+slot+"/Preview.bmp")
 MaskImage slotPreview(slot),255,0,255
EndIf
;relocate characters
If go<>-2 Then Loader("Please Wait","Preparing To Proceed")
charOvershadow(charStar)=0
gamOldLocation=gamLocation
If go=1 And gamNewLocation>0
 If gamExit=1 Then gamEnter=3
 If gamExit=2 Then gamEnter=4
 If gamExit=3 Then gamEnter=1
 If gamExit=4 Then gamEnter=2
 MoveToLocation(charStar,gamNewLocation)
 charX#(charStar)=areaArriveX#(gamNewLocation,gamEnter)
 charY#(charStar)=areaArriveY#(gamNewLocation,gamEnter)
 charZ#(charStar)=areaArriveZ#(gamNewLocation,gamEnter)
 charA#(charStar)=areaArriveA#(gamNewLocation,gamEnter)
 cammer=gamEnter-1
 If cammer<1 Then cammer=4
 If cammer=1 And areaArriveZ#(gamNewLocation,cammer)=0 Then cammer=3
 If cammer=2 And areaArriveX#(gamNewLocation,cammer)=0 Then cammer=4
 If cammer=3 And areaArriveZ#(gamNewLocation,cammer)=0 Then cammer=1
 If cammer=4 And areaArriveX#(gamNewLocation,cammer)=0 Then cammer=2
 camX#=areaArriveX#(gamNewLocation,cammer)
 camY#=areaArriveY#(gamNewLocation,cammer)
 camZ#=areaArriveZ#(gamNewLocation,cammer)
 If gamNewLocation=1 Then camX#=-200 : camY#=10 : camZ#=100
 If gamNewLocation=3 Then camX#=0 : camY#=15 : camZ#=0
 If gamNewLocation=12 Then camY#=camY#+30
 If gamNewLocation=17 Then camX#=-200 : camY#=10 : camZ#=-200
 If gamNewLocation=18 And gamEnter<>2 Then camX#=-300 : camY#=100 : camZ#=300
 If gamNewLocation=18 And gamEnter=2 Then camX#=300 : camY#=100 : camZ#=200 
 If gamNewLocation=19 And gamEnter=4 Then camY#=areaArriveY#(gamNewLocation,gamEnter)
 If gamNewLocation=19 And gamEnter=1 Then camX#=-200 : camY#=50 : camZ#=0
 RelocateCharacters()
 RefreshItems()
EndIf
;go to trial
If go=2
 If charHolding(charStar)>0 Then stockCarrier(charHolding(charStar))=0 : charHolding(charStar)=0
 MoveToLocation(charStar,15) : charAnim(charStar)=0
 MessUpCharacter(charStar,1)
 If charHealth(charStar)<250 Then charHealth(charStar)=250 
 Repeat
  charBarrabas=Rnd(1,no_chars)
 Until charBarrabas<>charStar And DeathViable(charBarrabas)
 If charHolding(charBarrabas)>0 Then stockCarrier(charHolding(charBarrabas))=0 : charHolding(charBarrabas)=0 
 MoveToLocation(charBarrabas,15) : charAnim(charBarrabas)=0
 MessUpCharacter(charBarrabas,1)
 If charHealth(charBarrabas)<250 Then charHealth(charBarrabas)=250 
 camX#=100 : camY#=50 : camZ#=0
EndIf
;player absolved
If go=3
 If gamSentence=3
  CrucifyCharacter(charBarrabas,Rnd(1,5))
 Else
  ImprisonCharacter(charBarrabas,Rnd(1,6))
 EndIf
EndIf
If go=3 Or go=4
 For area=1 To 32
  areaWarrant(area)=0
 Next
 gamTrial=0
EndIf
;player punished
If go=4
 If gamSentence=0
  ImprisonCharacter(charStar,Rnd(1,6))
  camX#=charX#(charStar)+Rnd(-50,50) : camY#=40 : camZ#=charZ#(charStar)+Rnd(-50,50)
  ;camX#=100 : camY#=50 : camZ#=100
 EndIf
 If gamSentence=3
  CrucifyCharacter(charStar,Rnd(1,5))
  camX#=0 : camY#=60 : camZ#=0
 EndIf
EndIf
;proceed  
screen=50
If go=-1 Then screen=10
If go=-2
 If gamStory=61 Then gamStory=99 Else slotActive(slot)=0
 screen=5
EndIf
SaveUniverse()
SaveProgress(slot)
SaveChars(slot)
;restore resolution
;if screen<>50 then ChangeResolution(optMenuRes,1)
End Function

;-----------------------------------------------------------------
;////////////////////// RELATED FUNCTIONS ////////////////////////
;-----------------------------------------------------------------

;CONTROL PRANA FLOW
Function ControlPrana(cyc)
 If cMeditate(cyc)
  ;natural revert
  pranaSpeed=1
  If (cLeft(cyc)=0 And cRight(cyc)=0) Or charSoul(pChar(cyc))=<0
   If pPranaX(cyc)<0 Then pPranaX(cyc)=pPranaX(cyc)+pranaSpeed
   If pPranaX(cyc)>0 Then pPranaX(cyc)=pPranaX(cyc)-pranaSpeed
  EndIf
  If (cUp(cyc)=0 And cDown(cyc)=0) Or charSoul(pChar(cyc))=<0
   If pPranaY(cyc)>0 Then pPranaY(cyc)=pPranaY(cyc)-pranaSpeed
  EndIf
  ;vertical movement
  If cUp(cyc) And charSoul(pChar(cyc))>0 Then pPranaY(cyc)=pPranaY(cyc)+pranaSpeed
  If cDown(cyc) And charSoul(pChar(cyc))>0 Then pPranaY(cyc)=pPranaY(cyc)-pranaSpeed
  If pPranaY(cyc)<0 Then pPranaY(cyc)=0
  If pPranaY(cyc)>294 Then pPranaY(cyc)=294 
  ;identify chakra level
  pChakra(cyc)=0
  If pPranaY(cyc)=<13 Then pChakra(cyc)=1
  If pPranaY(cyc)=>38 And pPranaY(cyc)=<64 Then pChakra(cyc)=2
  If pPranaY(cyc)=>87 And pPranaY(cyc)=<113 Then pChakra(cyc)=3
  If pPranaY(cyc)=>136 And pPranaY(cyc)=<162 Then pChakra(cyc)=4
  If pPranaY(cyc)=>185 And pPranaY(cyc)=<211 Then pChakra(cyc)=5
  If pPranaY(cyc)=>234 And pPranaY(cyc)=<260 Then pChakra(cyc)=6
  If pPranaY(cyc)=>283 And pPranaY(cyc)=<294 Then pChakra(cyc)=7
  ;horizontal movement
  If pChakra(cyc)>1
   If cLeft(cyc) And charSoul(pChar(cyc))>0 Then pPranaX(cyc)=pPranaX(cyc)-pranaSpeed
   If cRight(cyc) And charSoul(pChar(cyc))>0 Then pPranaX(cyc)=pPranaX(cyc)+pranaSpeed
   If pPranaX(cyc)<-49 Then pPranaX(cyc)=-49
   If pPranaX(cyc)>49 Then pPranaX(cyc)=49
   If pPranaX(cyc)<>0
    If pChakra(cyc)=2 Then pPranaY(cyc)=49
    If pChakra(cyc)=3 Then pPranaY(cyc)=98
    If pChakra(cyc)=4 Then pPranaY(cyc)=147
    If pChakra(cyc)=5 Then pPranaY(cyc)=196
    If pChakra(cyc)=6 Then pPranaY(cyc)=245
    If pChakra(cyc)=7 Then pPranaY(cyc)=294
   EndIf
  EndIf
  ;identify nadi chamber
  pNadi(cyc)=0
  If pPranaX(cyc)=<-37 Then pNadi(cyc)=1
  If pPranaX(cyc)=>-14 And pPranaX(cyc)=<14 Then pNadi(cyc)=2
  If pPranaX(cyc)=>37 Then pNadi(cyc)=3
  ;charge effects 
  If DirPressed(cyc) And charSoul(pChar(cyc))>0 And pChakra(cyc)<>1 Then charSoul(pChar(cyc))=charSoul(pChar(cyc))-Rnd(0,1)
  If pChakra(cyc)=1 Then charSoul(pChar(cyc))=charSoul(pChar(cyc))+Rnd(0,1)
  power=IdentifyPower(pChakra(cyc),pNadi(cyc))
  If power=>2 And powerLearned(power)>0 And charSoul(pChar(cyc))>0
   chWordTargetVol#=1.0
   If power=2 ;nourishment
    charHealth(pChar(cyc))=charHealth(pChar(cyc))+Rnd(0,1)
    charMind(pChar(cyc))=charMind(pChar(cyc))+1
    charSoul(pChar(cyc))=charSoul(pChar(cyc))-Rnd(0,1)
   EndIf
   If power=4
    For v=1 To no_plays
     If cyc<>v Then pAgenda(v)=1 : pFoc(v)=cyc : pFocBlock(v)=100 ;magnetism
    Next
    For v=1 To no_weaps
     If WeaponProximity(cyc,v,10)=0
      PointEntity weap(v),p(cyc)
      weapFlightA#(v)=EntityYaw(weap(v))
      weapA#(cyc)=weapA#(cyc)+1
      RotateEntity weap(v),0,weapA#(cyc),0
      weapFlight#(v)=0.75 : weapGravity#(v)=weapWeight#(weapType(v))+0.05
      For count=1 To no_plays
       weapSting(v,count)=0
      Next
     EndIf
    Next
   EndIf
   If power=7 Then pGravity#(cyc)=0.25 : pWeight#(cyc)=0.01 ;levitation 
   If power=19 ;healing
    HealGradually(cyc)
    charHealth(pChar(cyc))=charHealth(pChar(cyc))+Rnd(0,2)
    charSoul(pChar(cyc))=charSoul(pChar(cyc))-Rnd(0,1)
   EndIf
  EndIf
 Else
  ;trigger power
  power=IdentifyPower(pChakra(cyc),pNadi(cyc))
  If cOldMeditate(cyc)=1 And powerLearned(power)>0 And powerActivate(power)=>0 And charSoul(pChar(cyc))>0 And gamPromo=0 
   ProduceSound(0,sMiracle,22050,1)
   charPower(pChar(cyc))=power : charPowerTim(pChar(cyc))=1000
   If pAnim(cyc)=23 Then ChangeAnim(cyc,24)
   If pAnim(cyc)=194 Then ChangeAnim(cyc,195)
   If charPower(pChar(cyc))=14
    If charOvershadow(pChar(cyc))>0 And charOvershadow(pChar(cyc))<>charStar Then pControl(charPlayer(charOvershadow(pChar(cyc))))=0
    pFoc(cyc)=NearestPerson(cyc,0) 
    If pFoc(cyc)>0 Then charOvershadow(pChar(cyc))=pChar(pFoc(cyc)) Else charOvershadow(pChar(cyc))=0
   EndIf
   If charPower(pChar(cyc))=15
    If optWireFrame=0 Then optWireFrame=1 Else optWireFrame=0
    WireFrame optWireFrame
   EndIf 
   If charPower(pChar(cyc))=16
    If charVisibility#(pChar(cyc))>0 Then charVisibility#(pChar(cyc))=0 Else charVisibility#(pChar(cyc))=1.0
    ChangeVisibility(cyc,charVisibility#(pChar(cyc)))
    EntityAlpha pShadow(cyc),0.5
   EndIf
   If charPower(pChar(cyc))=17 And pHolding(cyc)=0
    ManifestItem(Rnd(1,weapList),pLimbX#(cyc,21),pLimbY#(cyc,21),pLimbZ#(cyc,21),cyc)
    charSoul(pChar(cyc))=charSoul(pChar(cyc))/2
    FindConsequences(cyc,0,3)
   EndIf
   ;If charPower(pChar(cyc))=19 Then HealInstantly(cyc) : charSoul(pChar(cyc))=charSoul(pChar(cyc))/2
  Else
   ;reset meditation
   pPranaX(cyc)=0 : pPranaY(cyc)=0
   pChakra(cyc)=0 : pNadi(cyc)=0
  EndIf
 EndIf
End Function

;IDENTIFY POWER
Function IdentifyPower(chakra,nadi)
 power=0
 If chakra=1 Then power=1
 If chakra=>2 And nadi>0 Then power=((chakra-2)*3)+(nadi+1)
 Return power
End Function

;INSTANT ACTIVATE POWER?
Function InstantActivate(power)
 activate=0
 If power=5 Or power=7 Then activate=1
 Return activate
End Function

;UNIVERSAL MANIPULATION EFFECTS
Function ManipulationEffects(cyc,task) ;0=seated, 1=reach-out
 ;change terrain
 If charPower(pChar(cyc))=8
  If cUp(cyc) And keytim=0
   ProduceSound(0,sMiracle,22050,1) : keytim=20
   ChangeTerrain(pX#(cyc),pZ#(cyc),0.1)
   If pY#(cyc)<TerrainY(wTerrain,pX#(cyc),pY#(cyc),pZ#(cyc)) Then pGravity#(cyc)=2.0
   charSoul(pChar(cyc))=charSoul(pChar(cyc))-10
   FindConsequences(cyc,0,3)
   ;witness=NearestPerson(cyc,0) 
   ;If witness>0 And gamStory=32 And gamPromo=0 And promoBlock(115)=0 Then charPromo(pChar(witness))=115
  EndIf
  If cDown(cyc) And keytim=0
   ProduceSound(0,sMiracle,22050,1) : keytim=20
   ChangeTerrain(pX#(cyc),pZ#(cyc),-0.1)
   charSoul(pChar(cyc))=charSoul(pChar(cyc))-10
   FindConsequences(cyc,0,3)
  EndIf
  If cUp(cyc) Or cDown(cyc) Then chWordTargetVol#=1.0
 EndIf
 ;change time
 If charPower(pChar(cyc))=9
  If cUp(cyc) And keytim=0
   optFrameRate=optFrameRate+1 : keytim=0
   If optFrameRate>120 Then optFrameRate=120
   FreeTimer timer
   timer=CreateTimer(optFrameRate) 
  EndIf
  If cDown(cyc) And keytim=0  
   optFrameRate=optFrameRate-1 : keytim=0
   If optFrameRate<5 Then optFrameRate=5
   FreeTimer timer
   timer=CreateTimer(optFrameRate) 
  EndIf
  If cLeft(cyc) Then gamClock=gamClock-100 : atmosChangeTim=10
  If cRight(cyc) Then gamClock=gamClock+100 : atmosChangeTim=10
  If DirPressed(cyc) Then chWordTargetVol#=1.0 : charSoul(pChar(cyc))=charSoul(pChar(cyc))-Rnd(0,1)
 EndIf
 ;change sea level
 If charPower(pChar(cyc))=10
  If cUp(cyc) And wWaterLevel#<150 
   wWaterLevel#=wWaterLevel#+0.25 : PositionEntity wWater,0,wWaterLevel#,0
   charSoul(pChar(cyc))=charSoul(pChar(cyc))-Rnd(0,1)
   chWordTargetVol#=1.0
  EndIf
  If cDown(cyc) And wWaterLevel#>-100
   wWaterLevel#=wWaterLevel#-0.25 : PositionEntity wWater,0,wWaterLevel#,0
   charSoul(pChar(cyc))=charSoul(pChar(cyc))-Rnd(0,1)
   chWordTargetVol#=1.0
  EndIf
  randy=Rnd(0,10)
  If randy=0 And (cUp(cyc) Or cDown(cyc)) Then ProduceSound(p(cyc),sSplash(Rnd(1,2)),11025,Rnd(0.1,0.3))
 EndIf
 ;change appearance
 If task=0 And charPower(pChar(cyc))=11
  If cLeft(cyc) And keytim=0
   ProduceSound(p(cyc),sMiracle,22050,1) : keytim=5
   charFace(pChar(cyc))=charFace(pChar(cyc))-1
   charSoul(pChar(cyc))=charSoul(pChar(cyc))-1
   FindConsequences(cyc,0,3)
  EndIf
  If cRight(cyc) And keytim=0
   ProduceSound(p(cyc),sMiracle,22050,1) : keytim=5
   charFace(pChar(cyc))=charFace(pChar(cyc))+1
   charSoul(pChar(cyc))=charSoul(pChar(cyc))-1
   FindConsequences(cyc,0,3)
  EndIf
  If cUp(cyc) And keytim=0
   ProduceSound(p(cyc),sMiracle,22050,1) : keytim=5
   charHairStyle(pChar(cyc))=charHairStyle(pChar(cyc))+1
   charSoul(pChar(cyc))=charSoul(pChar(cyc))-1
   FindConsequences(cyc,0,3)
  EndIf
  If cDown(cyc) And keytim=0
   ProduceSound(p(cyc),sMiracle,22050,1) : keytim=5
   charHairStyle(pChar(cyc))=charHairStyle(pChar(cyc))-1
   charSoul(pChar(cyc))=charSoul(pChar(cyc))-1
   FindConsequences(cyc,0,3)
  EndIf
  If DirPressed(cyc) Then chWordTargetVol#=1.0
  CheckLimits(pChar(cyc))
  ApplyCostume(cyc)
 EndIf
 ;change size
 If task=0 And charPower(pChar(cyc))=12
  If cLeft(cyc) Or cDown(cyc) Then charHeight(pChar(cyc))=charHeight(pChar(cyc))-1
  If cRight(cyc) Or cUp(cyc) Then charHeight(pChar(cyc))=charHeight(pChar(cyc))+1
  If DirPressed(cyc)
   charSoul(pChar(cyc))=charSoul(pChar(cyc))-Rnd(0,1)
   FindConsequences(cyc,0,3)
   chWordTargetVol#=1.0 
  EndIf
  CheckLimits(pChar(cyc))
  UpdateSize(cyc)
  If DirPressed(cyc) And EntityY(pPivot(cyc))-(TranslateHeight#(cyc,36)/2)<pLaunchY#(cyc)+1
   PositionEntity pPivot(cyc),EntityX(pPivot(cyc)),pLaunchY#(cyc)+(TranslateHeight#(cyc,36)/2)+1,EntityZ(pPivot(cyc))
  EndIf 
 EndIf
 ;change costume
 If task=0 And charPower(pChar(cyc))=13
  If cLeft(cyc) And keytim=0
   ProduceSound(p(cyc),sMiracle,22050,1) : keytim=5
   charUpperCostume(pChar(cyc))=charUpperCostume(pChar(cyc))-1
   charLowerCostume(pChar(cyc))=charUpperCostume(pChar(cyc))
   charSoul(pChar(cyc))=charSoul(pChar(cyc))-1
   FindConsequences(cyc,0,3)
  EndIf
  If cRight(cyc) And keytim=0
   ProduceSound(p(cyc),sMiracle,22050,1) : keytim=5
   charUpperCostume(pChar(cyc))=charUpperCostume(pChar(cyc))+1
   charLowerCostume(pChar(cyc))=charUpperCostume(pChar(cyc))
   charSoul(pChar(cyc))=charSoul(pChar(cyc))-1
   FindConsequences(cyc,0,3)
  EndIf
  If cUp(cyc) And keytim=0
   ProduceSound(p(cyc),sMiracle,22050,1) : keytim=5
   charUpperRobe(pChar(cyc))=charUpperRobe(pChar(cyc))+1
   charLowerRobe(pChar(cyc))=charUpperRobe(pChar(cyc))
   charSoul(pChar(cyc))=charSoul(pChar(cyc))-1
   FindConsequences(cyc,0,3)
  EndIf
  If cDown(cyc) And keytim=0
   ProduceSound(p(cyc),sMiracle,22050,1) : keytim=5
   charUpperRobe(pChar(cyc))=charUpperRobe(pChar(cyc))-1
   charLowerRobe(pChar(cyc))=charUpperRobe(pChar(cyc))
   charSoul(pChar(cyc))=charSoul(pChar(cyc))-1
   FindConsequences(cyc,0,3)
  EndIf
  If DirPressed(cyc) Then chWordTargetVol#=1.0
  CheckLimits(pChar(cyc))
  ApplyCostume(cyc)
 EndIf
 ;manifestation
 If task=0 And charPower(pChar(cyc))=17 And pHolding(cyc)>0 
  If (cLeft(cyc) Or cDown(cyc)) And keytim=0
   ProduceSound(p(cyc),sMiracle,22050,1) : keytim=10
   item=weapType(pHolding(cyc))-1 : pChangeTim(cyc)=5
   If item<1 Then item=20
   ConvertItem(pHolding(cyc),item)
   charSoul(pChar(cyc))=charSoul(pChar(cyc))-10
   FindConsequences(cyc,0,3)
  EndIf
  If (cRight(cyc) Or cUp(cyc)) And keytim=0
   ProduceSound(p(cyc),sMiracle,22050,1) : keytim=10
   item=weapType(pHolding(cyc))+1 : pChangeTim(cyc)=5
   If item>20 Then item=1
   ConvertItem(pHolding(cyc),item)
   charSoul(pChar(cyc))=charSoul(pChar(cyc))-10
   FindConsequences(cyc,0,3)
  EndIf
  If DirPressed(cyc) Then chWordTargetVol#=1.0
 EndIf
 ;manipulate humans
 If task=1 And powerHand(charPower(pChar(cyc)))=1
  v=pFoc(cyc)
  If v>0 And (InProximity(cyc,v,100) Or pPowerLocked(cyc)>0)
   If (InLine(cyc,p(v),90) Or pPowerLocked(cyc)>0)
    ;backfire
    If (pChar(v)=charJesus Or pChar(v)=charSatan Or pChar(v)=charChrist) And (charPower(pChar(cyc))=3 Or charPower(pChar(cyc))=4 Or charPower(pChar(cyc))=5 Or charPower(pChar(cyc))=18 Or charPower(pChar(cyc))=20)
     ProduceSound(p(v),sMiracle,15000,1)
     pHP(cyc)=0
     charMind(pChar(cyc))=charMind(pChar(cyc))/2
     charSoul(pChar(cyc))=charSoul(pChar(cyc))/2
     pFoc(v)=cyc : pFocBlock(v)=100
     If pChar(v)=charSatan Then charAngerTim(pChar(v),pChar(cyc))=1000
    Else
     ;nourishment
     If charPower(pChar(cyc))=2
      If charHealth(pChar(v))>0 Then charHealth(pChar(v))=charHealth(pChar(v))+1
      charMind(pChar(v))=charMind(pChar(v))+1
      charAngerTim(pChar(v),pChar(cyc))=charAngerTim(pChar(v),pChar(cyc))-1
      randy=Rnd(0,1000)
      If randy=<1 And charAngerTim(pChar(v),pChar(cyc))=<0 Then ChangeRelationship(pChar(v),pChar(cyc),1)
      charSoul(pChar(cyc))=charSoul(pChar(cyc))-Rnd(0,1) 
      chWordTargetVol#=1.0
     EndIf
     ;hypnosis
     If charPower(pChar(cyc))=3
      If pDizzyTim(v)=0 Then ProduceSound(p(v),sMiracle,15000,1)
      pDizzyTim(v)=Rnd(100,500) 
      FindConsequences(cyc,v,3)
      For count=1 To no_plays 
       charAngerTim(pChar(v),pChar(count))=0
      Next
      If charMind(pChar(v))<0 Then charMind(pChar(v))=1000 
      charPromo(pChar(v))=0   
      charSoul(pChar(cyc))=charSoul(pChar(cyc))-Rnd(0,1) 
      chWordTargetVol#=1.0
     EndIf
     ;magnetism
     If charPower(pChar(cyc))=4 
      If pPowerLocked(cyc)=0 Then ProduceSound(p(v),sMiracle,15000,1) : pPowerLocked(cyc)=1
      pAgenda(v)=1 : pFoc(v)=cyc : pFocBlock(v)=100
      If InProximity(cyc,v,10)=0
       PointEntity p(v),p(cyc)
       tA#=CleanAngle#(EntityYaw(p(v)))
       RotateEntity p(v),0,pA#(v),0
       Advance(v,tA#,1.0)
      EndIf
      FindConsequences(cyc,0,3)
      charSoul(pChar(cyc))=charSoul(pChar(cyc))-Rnd(0,1) 
      chWordTargetVol#=1.0
     EndIf
     ;weightless lift
     If charPower(pChar(cyc))=5 And charHealth(pChar(v))>0
      If pPowerLocked(cyc)=0 Then ProduceSound(p(v),sMiracle,15000,1) : pPowerLocked(cyc)=1
      pGravity#(v)=2.0 : charAttacker(pChar(v))=pChar(cyc)
      FindConsequences(cyc,v,3)
      charSoul(pChar(cyc))=charSoul(pChar(cyc))-Rnd(0,1)   
      chWordTargetVol#=1.0
     EndIf
     ;speed push
     If charPower(pChar(cyc))=6 
      If pPowerLocked(cyc)=0 Then ProduceSound(p(v),sMiracle,15000,1) : pPowerLocked(cyc)=1
      Advance(v,(pA#(cyc)+EntityYaw(pLimb(cyc,6)))+10,2.5)
      FindConsequences(cyc,v,3)
      charSoul(pChar(cyc))=charSoul(pChar(cyc))-Rnd(0,1) 
      chWordTargetVol#=1.0
     EndIf
     ;adopt appearance
     If charPower(pChar(cyc))=11 And pPowerLocked(cyc)=0
      ProduceSound(p(v),sMiracle,15000,1)
      charHairStyle(pChar(cyc))=charHairStyle(pChar(v))
      charHair(pChar(cyc))=charHair(pChar(v))
      charFace(pChar(cyc))=charFace(pChar(v))
      charEyes(pChar(cyc))=charEyes(pChar(v))
      ApplyCostume(cyc)
      FindConsequences(cyc,0,3)
      charSoul(pChar(cyc))=charSoul(pChar(cyc))/2
      If charSoul(pChar(cyc))<100 Then charSoul(pChar(cyc))=0
      pPowerLocked(cyc)=1
     EndIf
     ;adopt size
     If charPower(pChar(cyc))=12 And charHeight(pChar(cyc))<>charHeight(pChar(v)) And pPowerLocked(cyc)=0
      ProduceSound(p(v),sMiracle,15000,1)
      charHeight(pChar(cyc))=charHeight(pChar(v))
      UpdateSize(cyc)
      If EntityY(pPivot(cyc))-(TranslateHeight#(cyc,36)/2)<pLaunchY#(cyc)+1
       PositionEntity pPivot(cyc),EntityX(pPivot(cyc)),pLaunchY#(cyc)+(TranslateHeight#(cyc,36)/2)+1,EntityZ(pPivot(cyc))
      EndIf
      FindConsequences(cyc,0,3)
      charSoul(pChar(cyc))=charSoul(pChar(cyc))/2
      If charSoul(pChar(cyc))<100 Then charSoul(pChar(cyc))=0
      pPowerLocked(cyc)=1
     EndIf
     ;adopt costume
     If charPower(pChar(cyc))=13 And pPowerLocked(cyc)=0
      ProduceSound(p(v),sMiracle,15000,1)
      charHatStyle(pChar(cyc))=charHatStyle(pChar(v))
      charUpperTurban(pChar(cyc))=charUpperTurban(pChar(v))
      charLowerTurban(pChar(cyc))=charLowerTurban(pChar(v))
      charUpperCostume(pChar(cyc))=charUpperCostume(pChar(v))
      charLowerCostume(pChar(cyc))=charLowerCostume(pChar(v))
      charUpperRobe(pChar(cyc))=charUpperRobe(pChar(v))
      charLowerRobe(pChar(cyc))=charLowerRobe(pChar(v))
      charTopless(pChar(cyc))=charTopless(pChar(v))
      ApplyCostume(cyc)
      FindConsequences(cyc,0,3)
      charSoul(pChar(cyc))=charSoul(pChar(cyc))/2
      If charSoul(pChar(cyc))<100 Then charSoul(pChar(cyc))=0
      pPowerLocked(cyc)=1
     EndIf
     ;strength destroy
     If charPower(pChar(cyc))=18 
      If pPowerLocked(cyc)=0 And pHP(v)>0 Then ProduceSound(p(v),sMiracle,15000,1) : pPowerLocked(cyc)=1
      pHP(v)=0 : pHurtA#(cyc)=Rnd(0,360) : charAttacker(pChar(v))=pChar(cyc)
      ;ScarLimb(v,Rnd(1,50),0)
      If charHealth(pChar(v))>0 Then charHealth(pChar(v))=charHealth(pChar(v))-1
      FindConsequences(cyc,v,3)
      charSoul(pChar(cyc))=charSoul(pChar(cyc))-1 
      chWordTargetVol#=1.0
     EndIf
     ;healing
     If charPower(pChar(cyc))=19 
      HealGradually(v)
      If (charHealth(pChar(v))=0 Or pAnim(v)=162 Or pAnim(v)=163 Or pAnim(v)=167) And pChar(v)<>charJesus
       ProduceSound(p(cyc),sMiracle,20000,1)
       charHealth(pChar(cyc))=charHealth(pChar(cyc))/2
       charMind(pChar(cyc))=charMind(pChar(cyc))/2
       charSoul(pChar(cyc))=charSoul(pChar(cyc))/2
       If pAnim(v)=167 And DeathViable(pChar(v)) Then charHealth(pChar(v))=charHealth(pChar(v))+250
       pHP(cyc)=0 : pDizzyTim(v)=1000
      EndIf
      If DeathViable(pChar(v)) Or charHealth(pChar(v))>0 Then charHealth(pChar(v))=charHealth(pChar(v))+1
      charAngerTim(pChar(v),pChar(cyc))=charAngerTim(pChar(v),pChar(cyc))-1
      charSoul(pChar(cyc))=charSoul(pChar(cyc))-Rnd(0,1) 
      chWordTargetVol#=1.0
      pPowerLocked(cyc)=1
     EndIf
     ;satan explosion
     If charPower(pChar(cyc))=20
      If pPowerLocked(cyc)=0 
       ProduceSound(p(v),sMiracle,15000,1)
       CreateExplosion(pX#(v),pY#(v)+10,pZ#(v))
       pPowerLocked(cyc)=1
      EndIf
      pHP(v)=0 : pHurtA#(cyc)=Rnd(0,360)
      ScarLimb(v,Rnd(1,50),0) : charAttacker(pChar(v))=pChar(cyc)
      If charHealth(pChar(v))>0 Then charHealth(pChar(v))=charHealth(pChar(v))-1
      FindConsequences(cyc,v,3)
      charSoul(pChar(cyc))=charSoul(pChar(cyc))-1 
      chWordTargetVol#=1.0
     EndIf
    EndIf
    pFocBlock(cyc)=10
   EndIf
  EndIf
 EndIf
 ;clock appearance changes
 If charHairStyle(pChar(cyc))<>charHairStyle(0) And charFace(0)<>charFace(pChar(cyc)) And charLowerCostume(0)<>charLowerCostume(pChar(cyc)) And charLowerRobe(0)<>charLowerRobe(pChar(cyc))
  For area=1 To 32
   If area<>gamLocation Then areaWarrant(area)=0
  Next
 EndIf
End Function

;DISPLAY CHAKRA MAP
Function DisplayChakraMap(cyc,x,y)
 ;base map
 DrawImage gChakraMap,x,y
 ;power icons
 For count=1 To 19
  If powerLearned(count)>0 
   If count=IdentifyPower(pChakra(cyc),pNadi(cyc))
    DrawImage gPowerHighlight(count),x+powerX(count),y+powerY(count)
   Else
    DrawImage gPowerFaded(count),x+powerX(count),y+powerY(count)
   EndIf
  EndIf
 Next 
 ;progress line
 Color 255,200,100
 If pAnim(cyc)=24 Then Color 255,Rnd(150,250),100
 Line x+pPranaX(cyc),(y+147)-pPranaY(cyc),x,(y+147)-pPranaY(cyc)
 Line x,(y+147)-pPranaY(cyc),x,y+147
 Color 255,Rnd(100,250),50
 Plot x+pPranaX(cyc),(y+147)-pPranaY(cyc)
 ;power description
 power=IdentifyPower(pChakra(cyc),pNadi(cyc))
 If power>0 And powerLearned(power)>0
  SetFont font(10)
  Outline(powerName$(IdentifyPower(pChakra(cyc),pNadi(cyc))),x,y-186,0,0,0,255,200,100)
 EndIf
End Function

;DRAW METERS
Function DisplayMeters(cyc)
 ;dimensions
 x=rX#(195) : y=rY#(560)
 width=124 : height=10
 ;health meter
 DrawImage gMeter,x,y+(height/2)
 DrawImage gMeterIcon(1),(x-(width/2))-16,y+(height/2)
 Color 225,0,0 : Rect x-(width/2),y,width,height,1
 Color 125,0,0 : Rect x-(width/2),y,width,height,0
 meter=GetPercent#(charShowHealth(pChar(cyc)),1000)
 If FindInjury(cyc)=0
  Color 0,225,0 : Rect x-(width/2),y,PercentOf#(width,meter),height,1
  Color 0,125,0 : Rect x-(width/2),y,PercentOf#(width,meter),height,0
 Else
  Color Rnd(125,225),0,0 : Rect x-(width/2),y,PercentOf#(width,meter),height,1
  Color 80,0,0 : Rect x-(width/2),y,PercentOf#(width,meter),height,0
 EndIf
 ;mind meter
 x=rX#(405)
 DrawImage gMeter,x,y+(height/2)
 DrawImage gMeterIcon(2),(x-(width/2))-16,y+(height/2)
 Color 225,0,0 : Rect x-(width/2),y,width,height,1
 Color 125,0,0 : Rect x-(width/2),y,width,height,0
 meter=GetPercent#(MakePositive#(charShowMind(pChar(cyc))),1000)
 If charShowMind(pChar(cyc))=>0
  Color 70,70,225 : Rect x-(width/2),y,PercentOf#(width,meter),height,1
  Color 35,35,125 : Rect x-(width/2),y,PercentOf#(width,meter),height,0
 Else
  Color Rnd(125,225),0,0 : Rect x-(width/2),y,PercentOf#(width,meter),height,1
  Color 80,0,0 : Rect x-(width/2),y,PercentOf#(width,meter),height,0
 EndIf
 ;soul meter
 x=rX#(615)
 DrawImage gMeter,x,y+(height/2)
 DrawImage gMeterIcon(3),(x-(width/2))-16,y+(height/2)
 If charPower(pChar(cyc))>0 Then DrawImage gPowerHighlight(charPower(pChar(cyc))),(x-(width/2))-16,y+(height/2)
 Color 225,0,0 : Rect x-(width/2),y,width,height,1
 Color 125,0,0 : Rect x-(width/2),y,width,height,0
 meter=GetPercent#(MakePositive#(charShowSoul(pChar(cyc))),1000)
 If charShowSoul(pChar(cyc))=>0
  Color 255,225,100
  If charPower(pChar(cyc))>0 And charPowerTim(pChar(cyc))>0 Then Color 255,Rnd(100,250),50
  Rect x-(width/2),y,PercentOf#(width,meter),height,1
  Color 200,125,50 : Rect x-(width/2),y,PercentOf#(width,meter),height,0
 Else
  Color Rnd(125,225),0,0 : Rect x-(width/2),y,PercentOf#(width,meter),height,1
  Color 80,0,0 : Rect x-(width/2),y,PercentOf#(width,meter),height,0
 EndIf
End Function

;PREVIEW JOURNEY
Function PreviewJourney(x,y,area,destination)
 ;outlines
 Color 0,0,0
 Rect x-24,y-24,50,50,1
 If areaDestination(area,1)>0 Then Rect x-24,(y-24)-49,50,50,1
 If areaDestination(area,2)>0 Then Rect (x-24)+49,y-24,50,50,1
 If areaDestination(area,3)>0 Then Rect x-24,(y-24)+49,50,50,1 
 If areaDestination(area,4)>0 Then Rect (x-24)-49,y-24,50,50,1
 ;segments
 DrawImage gMapHighlight(area),x,y
 DrawDestination(areaDestination(area,1),destination,x,y-49)
 DrawDestination(areaDestination(area,2),destination,x+49,y)
 DrawDestination(areaDestination(area,3),destination,x,y+49)
 DrawDestination(areaDestination(area,4),destination,x-49,y)
End Function

;DRAW DESTINATION SEGMENT
Function DrawDestination(area,destination,x,y)
 If area>0
  If area=destination Then DrawImage gMapHighlight(area),x,y
  If area<>destination Then DrawImage gMapFaded(area),x,y
  If areaWarrant(area)>0 Then DrawImage gWanted,x,y
  If area=gamTargetLocation Then DrawImage gTarget,x,y
 EndIf
End Function