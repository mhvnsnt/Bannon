;//////////////////////////////////////////////////////////////////////////////
;------------------------- WORLD WAR ALPHA: PLAYERS ---------------------------
;//////////////////////////////////////////////////////////////////////////////

;-----------------------------------------------------------------
;//////////////////////// LOAD PLAYERS ///////////////////////////
;-----------------------------------------------------------------
Function LoadPlayers()
 For cyc=1 To no_plays
  Loader("Please Wait","Loading Character "+cyc+" of "+no_plays) 
  ;deathmatch characterization
  If game=0
   If cyc=<battleSize Then pTeam(cyc)=1
   If cyc=>battleSize+1 And cyc=<battleSize*2 Then pTeam(cyc)=2
   If cyc=>(battleSize*2)+1 And cyc=<battleSize*3 Then pTeam(cyc)=3
   If cyc=>(battleSize*3)+1 Then pTeam(cyc)=4
   If no_teams=<1 Then pTeam(cyc)=cyc
   pChar(cyc)=cyc
   Repeat
    charType(pChar(cyc))=Rnd(1,19)
    If teamUnits(pTeam(cyc))=20 
     If no_teams=<2 Then charType(pChar(cyc))=Rnd(1,9) Else charType(pChar(cyc))=Rnd(1,8)
    EndIf
    If teamUnits(pTeam(cyc))=21 
     charType(pChar(cyc))=Rnd(5,19)
     If charType(pChar(cyc))<10 Then charType(pChar(cyc))=10 
    EndIf
   Until unitModel$(charType(pChar(cyc)))<>""
   If no_teams>1 Or (no_teams=1 And cyc=1) 
    If teamUnits(pTeam(cyc))<20 Then charType(pChar(cyc))=teamUnits(pTeam(cyc))
   EndIf
   GenerateCharacter(pChar(cyc),charType(pChar(cyc)),0)
  EndIf 
  ;campaign characterization
  If game=1
   If cyc=<mapArmy
    pTeam(cyc)=mapTurn
   Else
    pTeam(cyc)=mapTurn+1
    If pTeam(cyc)>2 Then pTeam(cyc)=1
   EndIf
   If cyc>mapArmy+mapSize(mapTarget)
    pTeam(cyc)=3 : pChar(cyc)=no_chars+(cyc-(mapArmy+mapSize(mapTarget)))
    GenerateCharacter(pChar(cyc),9,mapTarget)
   Else 
    pChar(cyc)=AssignCharacter(cyc,pTeam(cyc))
   EndIf
   If (gamPromo=3 And mapTurn=1) Or (gamPromo=4 And mapTurn=2)
    If cyc=no_plays-no_barbs Then pChar(cyc)=battleTraitor
   EndIf
   If (gamPromo=3 And mapTurn=2) Or (gamPromo=4 And mapTurn=1)
    If cyc=mapArmy Then pChar(cyc)=battleTraitor
   EndIf
   If pTeam(cyc)=<2 Then EquipCharacter(pChar(cyc),1)
   If pTeam(cyc)=3 Then EquipCharacter(pChar(cyc),2)
   If gamPromo=7 And pTeam(cyc)=1 Then charWeapon(pChar(cyc))=0 : charShield(pChar(cyc))=0
   If gamPromo=8 And pTeam(cyc)=2 Then charWeapon(pChar(cyc))=0 : charShield(pChar(cyc))=0
  EndIf 
  ;generate model
  p(cyc)=LoadAnimMesh("Characters/Units/"+unitModel$(charType(pChar(cyc)))+"/"+unitModel$(charType(pChar(cyc)))+".3ds")
  LoadSequences(cyc)
  GetLimbs(cyc)
  ;appearance
  ;charFace(pChar(cyc))=Rnd(9,19)
  ApplyHairstyle(cyc,charHairStyle(pChar(cyc)))
  ApplySkin(cyc,pChar(cyc)) 
  If charType(pChar(cyc))=2
   For limb=3 To 36
    If pLimb(cyc,limb)>0 
     EntityShininess pLimb(cyc,limb),0.35
    EndIf
   Next
  EndIf
  If charType(pChar(cyc))=>2 And charType(pChar(cyc))=<4 Then EntityShininess FindChild(p(cyc),"Helmet"),0.35 
  If charType(pChar(cyc))=8 Then EntityShininess FindChild(p(cyc),"Hat"),0.35 
  ;hide weapons by default
  For v=1 To weapList
   HideEntity FindChild(p(cyc),weapFile$(v))
   pTech(cyc,v)=0
  Next
  ;location
  its=0
  Repeat
   conflict=0 : its=its+1
   If (game=0 And no_teams=1) Or (its>500 And battleArchitect=4)   
    pX#(cyc)=Rnd(-750,750) : pZ#(cyc)=Rnd(-750,750)
   Else
    If pTeam(cyc)=1 Then pX#(cyc)=Rnd(-150,150) : pZ#(cyc)=Rnd(-550,-350)
    If pTeam(cyc)=2 Then pX#(cyc)=Rnd(-150,150) : pZ#(cyc)=Rnd(350,550) 
    If pTeam(cyc)=3 Then pX#(cyc)=Rnd(-550,-350) : pZ#(cyc)=Rnd(-150,150)
    If pTeam(cyc)=4 Then pX#(cyc)=Rnd(350,550) : pZ#(cyc)=Rnd(-150,150)
   EndIf
   If game=1
    If pTeam(cyc)=3
     randy=Rnd(1,2)
     If randy=1 Then pX#(cyc)=Rnd(-750,-550) : pZ#(cyc)=Rnd(-350,350)
     If randy=2 Then pX#(cyc)=Rnd(550,750) : pZ#(cyc)=Rnd(-350,350)
    EndIf
    If gamPromo=>3 And gamPromo=<4 And pChar(cyc)=battleTraitor Then pX#(cyc)=0 : pZ#(cyc)=0
    If (mapTurn=pTeam(cyc) And cyc=mapArmy) Or (mapTurn<>pTeam(cyc) And cyc=no_plays-no_barbs)
     If gamPromo=13 And pTeam(cyc)=2 Then pX#(cyc)=0 : pZ#(cyc)=-450
     If gamPromo=14 And pTeam(cyc)=1 Then pX#(cyc)=0 : pZ#(cyc)=450
    EndIf
   EndIf
   If battleArchitect>0 And its<1000
    If pX#(cyc)>EntityX(wArchitect,1)-250 And pX#(cyc)<EntityX(wArchitect,1)+250 And pZ#(cyc)>EntityZ(wArchitect,1)-250 And pZ#(cyc)<EntityZ(wArchitect,1)+250
     conflict=1
    EndIf
   EndIf  
  Until conflict=0
  pOldX#(cyc)=pX#(cyc) : pOldZ#(cyc)=pZ#(cyc)
  pTX#(cyc)=pX#(cyc) : pTZ#(cyc)=pZ#(cyc)
  pA#(cyc)=Rnd(0,360) : pTA#(cyc)=pA#(cyc)
  pY#(cyc)=400 : pGravity#(cyc)=0
  ;pY#(cyc)=TerrainY(wTerrain,pX#(cyc),0,pZ#(cyc))+200 : pGravity#(cyc)=0
  PositionEntity p(cyc),pX#(cyc),pY#(cyc),pZ#(cyc)
  RotateEntity p(cyc),0,pA#(cyc),0
  scaler#=charHeight(pChar(cyc))*0.0025
  ScaleEntity p(cyc),0.34+scaler#,0.34+scaler#,0.34+scaler#
  Animate p(cyc),1,0.5,pSeq(cyc,1),0
  ;collision detection
  pPivot(cyc)=CreatePivot()
  EntityType pPivot(cyc),1,0
  EntityRadius pPivot(cyc),8,18
  PositionEntity pPivot(cyc),pX#(cyc),pY#(cyc),pZ#(cyc)
  ;reset values
  pAnim(cyc)=0 : pAnimTim(cyc)=0
  pAgenda(cyc)=Rnd(0,2) : pNowhere(cyc)=99
  pEyes(cyc)=2 : pOldEyes(cyc)=-1
  pWeapon(cyc)=0 : pShield(cyc)=0
  For v=1 To no_weaps
   pWeaponTim(cyc,v)=0
  Next
  If unitHealth(charType(pChar(cyc)))=-1 Then pHealth(cyc)=Rnd(optHealth*10,optHealth*20) 
  If unitHealth(charType(pChar(cyc)))=0 Then pHealth(cyc)=Rnd(optHealth*15,optHealth*25)
  If unitHealth(charType(pChar(cyc)))=1 Then pHealth(cyc)=Rnd(optHealth*20,optHealth*30)
  If optLevel=6 And teamControl(pTeam(cyc))>0 And battleControl=<2 Then pHealth(cyc)=pHealth(cyc)-(pHealth(cyc)/4)
  pHealthLimit(cyc)=pHealth(cyc)
  pInjured(cyc)=0 : pHP(cyc)=10
  pDeadTim(cyc)=0 : pHidden(cyc)=0
  pControl(cyc)=0
  ;poisoned
  If game=1 And gamPromo=11 And pTeam(cyc)=1 Then pInjured(cyc)=1 : pHealth(cyc)=pHealth(cyc)/2
  If game=1 And gamPromo=12 And pTeam(cyc)=2 Then pInjured(cyc)=1 : pHealth(cyc)=pHealth(cyc)/2 
  ;reset scars 
  For limb=1 To 40
   pScar(cyc,limb)=0
   If game=1 And pLimb(cyc,limb)>0 And charLimb(pChar(cyc),limb)=0 
    HideEntity pLimb(cyc,limb)
    pScar(cyc,limb)=5
    If MajorLimb(limb) Then pInjured(cyc)=1 : pHealth(cyc)=pHealth(cyc)/2
   EndIf
  Next
  ;shadow
  pShadow(cyc)=LoadSprite("World/Sprites/Shadow.png",12)
  ScaleSprite pShadow(cyc),10,10
  RotateEntity pShadow(cyc),90,0,0
  SpriteViewMode pShadow(cyc),2
  EntityAlpha pShadow(cyc),0.2
  If optShadows=0 Then EntityAlpha pShadow(cyc),0
  PositionEntity pShadow(cyc),pX#(cyc),pY#(cyc),pZ#(cyc) 
 Next
End Function

;-----------------------------------------------------------------
;///////////////////////// PLAYER CYCLE //////////////////////////
;-----------------------------------------------------------------
Function PlayerCycle()
 For cyc=1 To no_plays
 If pHidden(cyc)=0
  ;honour collision detection
  pGround#(cyc)=EntityY(pShadow(cyc))
  pX#(cyc)=EntityX(pPivot(cyc))
  pY#(cyc)=EntityY(pPivot(cyc))-18
  pZ#(cyc)=EntityZ(pPivot(cyc))
  ;enforce blocks
  EnforceBlocks(cyc)
  ;update focus
  If battleState=0 And pAnim(cyc)<>22 And pAnim(cyc)<>32 And pAnim(cyc)<>42 And pAnim(cyc)<>50
   pFoc(cyc)=NearestEnemy(cyc)
  EndIf
  pWeapFoc(cyc)=NearestWeapon(cyc)
  ;down time
  pDT(cyc)=pDT(cyc)-1
  If pDT(cyc)<0 Then pDT(cyc)=0  
  doctor=0
  For v=1 To no_plays
   If pAnim(v)=95 And pDoctor(v)=cyc Then doctor=1
  Next
  If doctor=0
   randy=Rnd(0,500)
   If randy=<2 Then pDT(cyc)=pDT(cyc)-50
   If randy=>3 And randy=<4 Then pDT(cyc)=pDT(cyc)-100
   If randy=5 Then pDT(cyc)=0
  EndIf
  ;dazed state
  pDazed(cyc)=pDazed(cyc)-1
  If Isolated(cyc,30)=0 Then pDazed(cyc)=pDazed(cyc)-1
  If pDazed(cyc)<0 Then pDazed(cyc)=0
  If pDazed(cyc)>0
   randy=Rnd(0,100)
   If randy=<1 And pAnim(cyc)=12 Then pHP(cyc)=pHP(cyc)-1 : ProduceSound(p(cyc),sPain(Rnd(1,4)),22050,0)
   DropWeapon(cyc,0,100)
  EndIf
  ;injury pain
  If pInjured(cyc)>0
   randy=Rnd(0,200)
   If randy=0 Then pHealth(cyc)=pHealth(cyc)-1
   If randy=<1 Then pHP(cyc)=pHP(cyc)-1
  EndIf
  If (pScar(cyc,31)=5 Or pScar(cyc,32)=5) And (pScar(cyc,34)=5 Or pScar(cyc,35)=5) Then pHP(cyc)=0
  ;monitor speed
  health=pHealthLimit(cyc)-pHealth(cyc)
  factor#=charSpeed#(pChar(cyc))/500
  drag#=health*factor#
  pSpeed#(cyc)=charSpeed#(pChar(cyc))-drag#
  If optLevel=6 And teamControl(pTeam(cyc))>0 And battleControl=<2 Then pSpeed#(cyc)=pSpeed#(cyc)-(pSpeed#(cyc)/10)
  If pInjured(cyc)>0 Then pSpeed#(cyc)=pSpeed#(cyc)/2
  If pScar(cyc,31)=5 Or pScar(cyc,32)=5 Or pScar(cyc,34)=5 Or pScar(cyc,35)=5 Then pSpeed#(cyc)=pSpeed#(cyc)/2
  If pDazed(cyc)>0 Then pSpeed#(cyc)=0.5
  ;get input
  If gotim>0
   GetInput(cyc)
   TranslateInput(cyc)
  EndIf
  ;edit terrain
  If KeyDown(56) And pControl(cyc)>0 And keytim=0
   If KeyDown(51) Then MakeCrater(pX#(cyc),pZ#(cyc),1) : keytim=5
   If KeyDown(52) Then MakeCrater(pX#(cyc),pZ#(cyc),2) : pGravity#(cyc)=2.0 : keytim=5  
  EndIf
  ;trigger falls
  If pHP(cyc)=<0 Or pHealth(cyc)=<0 And CollapseViable(cyc)
   randy=Rnd(0,4)
   If randy=<2 Then ChangeAnim(cyc,80)
   If randy=>3 Then ChangeAnim(cyc,83)
   If SatisfiedAngle(pA#(cyc),pHurtA#(cyc),45) And pDazed(cyc)=0 Then ChangeAnim(cyc,86)
   If pDT(cyc)<50 Then pDT(cyc)=150-pHealth(cyc)
  EndIf
  If pY#(cyc)>pGround#(cyc)+5 And pAnim(cyc)<>87 Then ChangeAnim(cyc,87)
  ;manage animations
  Animations(cyc)
  ;adjust angle
  AdjustAngle(cyc)
  ;gravity
  If (pY#(cyc)=>pOldY#(cyc)-0.5 And pY#(cyc)=<pOldY#(cyc)+0.5) Or pY#(cyc)<TerrainY(wTerrain,pX#(cyc),0,pZ#(cyc))+3
   If pGravity#(cyc)<-1.0 Then pGravity#(cyc)=-1.0
  EndIf
  If pGravity#(cyc)>-10.0 Then pGravity#(cyc)=pGravity#(cyc)-0.3
  If KeyDown(201) And pControl(cyc)>0 Then pGravity#(cyc)=Rnd(2.0,10.0)
  MoveEntity pPivot(cyc),0,pGravity#(cyc),0 
  ;footsteps
  speeder#=2.0-pSpeed#(cyc)
  If speeder#<0.2 Then speeder#=0.2
  If pStepTim(cyc)>speeder#*60 
   ProduceSound(p(cyc),sStep(Rnd(1,4)),22050,Rnd(0.15,0.4)) 
   pStepTim(cyc)=0
  EndIf
  ;splashes
  If pY#(cyc)<1.0 And pAnim(cyc)>1 And pAnim(cyc)<>72 And pAnim(cyc)<>73 And pAnim(cyc)<>81 And pAnim(cyc)<>84 And pAnim(cyc)<90
   splashY#=EntityY(pLimb(cyc,1),1)
   If splashY#>-3.0 Then splashY#=-3.0 
   intensity=4
   If optFX=<1 Then intensity=2
   If optFX=<1 And pAnim(cyc)>20 And pAnim(cyc)<>76 Then intensity=0
   If optFX=>2 And pAnim(cyc)>20 And pAnim(cyc)<>76 Then intensity=2
   randy=Rnd(0,8)
   If randy=<intensity Then CreateSpurt(pX#(cyc),splashY#,pZ#(cyc),5,5,6)
   If randy=0 Then ProduceSound(p(cyc),sSplash(Rnd(1,2)),11025,Rnd(0.1,0.3))
  EndIf
  ;laser buzz
  If weapFile$(weapType(pWeapon(cyc)))="Laser"
   EntityFX FindChild(p(cyc),"LaserB"),1
   EntityAlpha FindChild(p(cyc),"LaserB"),Rnd(0.5,1.1)
   If weapColour(pWeapon(cyc))=1 Then EntityColor FindChild(p(cyc),"LaserB"),255,45,0 ;red
   If weapColour(pWeapon(cyc))=2 Then EntityColor FindChild(p(cyc),"LaserB"),55,255,0 ;green
   If weapColour(pWeapon(cyc))=3 Then EntityColor FindChild(p(cyc),"LaserB"),0,175,255 ;blue
  EndIf
  ;arrow state
  tool=FindChild(p(cyc),"Arrow")
  EntityAlpha tool,1
  If pAnim(cyc)=50 And pAnimTim(cyc)>15 Then EntityAlpha tool,0
  If weapStyle(weapType(pWeapon(cyc)))<>5 Or weapAmmo(pWeapon(cyc))=0 Then EntityAlpha tool,0
  If pAnim(cyc)<>50 And LimbProximity(pLimb(cyc,6),EntityX(tool,1),EntityZ(tool,1),5)=0 Then EntityAlpha tool,0
  ;machine gun fire
  If pAnim(cyc)=60 And pAnimTim(cyc)>5
   EntityFX FindChild(p(cyc),"FlameA"),1
   EntityAlpha FindChild(p(cyc),"FlameA"),Rnd(-0.2,1.0) 
  Else 
   EntityAlpha FindChild(p(cyc),"FlameA"),0
  EndIf
  ;pistol fire
  If pAnim(cyc)=61 And (pFireTim(cyc)=>4 Or pFireTim(cyc)=<-4)
   EntityFX FindChild(p(cyc),"FlameB"),1
   EntityAlpha FindChild(p(cyc),"FlameB"),Rnd(0.1,0.8) 
  Else 
   EntityAlpha FindChild(p(cyc),"FlameB"),0
  EndIf
  ;clock weapon use
  For v=1 To no_weaps
   pWeaponTim(cyc,v)=pWeaponTim(cyc,v)-1
   If pWeaponTim(cyc,v)<0 Then pWeaponTim(cyc,v)=0
  Next
  If pWeapon(cyc)>0 Then pWeaponTim(cyc,pWeapon(cyc))=50
  If pShield(cyc)>0 Then pWeaponTim(cyc,pShield(cyc))=50
  ;die off underground
  ;If pY#(cyc)<TerrainY(wTerrain,pX#(cyc),0,pZ#(cyc))-10 Then pHealth(cyc)=pHealth(cyc)-1   
  ;acknowledge death
  If pHealth(cyc)=<0 And pOldHealth(cyc)>0 
   ProduceSound(p(cyc),sDeath(Rnd(1,4)),22050,1)
   If game=1 And battleState=0 Then charDead(pChar(cyc))=1
  EndIf
  pOldHealth(cyc)=pHealth(cyc)
  ;remove body
  If pHealth(cyc)=<0 Then pDeadTim(cyc)=pDeadTim(cyc)+1
  If pDeadTim(cyc)>300 And optDisposal>0 And battleState=>0 And cyc<>camFoc(1) And cyc<>camFoc(2)
   DropWeapon(cyc,1,0) : DropWeapon(cyc,2,0)
   HideEntity p(cyc)
   If optShadows>0 Then HideEntity pShadow(cyc)
   pHidden(cyc)=1
  EndIf
 EndIf
 Next
End Function

;-----------------------------------------------------------------
;////////////////////// RELATED FUNCTIONS ////////////////////////
;-----------------------------------------------------------------

;DISPLAY PLAYERS
Function DisplayPlayers()
 For cyc=1 To no_plays  
 If pHidden(cyc)=0
  ;manage scars
  ManageScars(cyc)
  ;facial expressions
  If GrimaceViable(cyc)
   pSpeaking(cyc)=1
   pEyes(cyc)=1
   If pAnim(cyc)=95 Then pEyes(cyc)=3
  EndIf
  FacialExpressions(cyc) 
  ;update display
  pA#(cyc)=CleanAngle(pA#(cyc))
  RotateEntity p(cyc),0,pA#(cyc),0
  RotateEntity pPivot(cyc),0,pA#(cyc),0
  PositionEntity p(cyc),pX#(cyc),pY#(cyc),pZ#(cyc)
  ;shadow
  ResetEntity pShadow(cyc)
  PositionEntity pShadow(cyc),pX#(cyc),pY#(cyc)+30,pZ#(cyc)
  EntityType pShadow(cyc),2,0
  EntityRadius pShadow(cyc),3,0.75
  MoveEntity pShadow(cyc),0,0,250
  ;highlighters
  player=FindPlayer(cyc)
  If player>0 And optTags>0
   If gotim>0 Then pControlTim(cyc)=pControlTim(cyc)-1
   If pControlTim(cyc)>0 Or optTags=2
    ShowEntity pTag(player)
    PositionEntity pTag(player),pX#(cyc),pY#(cyc)+45,pZ#(cyc)
    ShowEntity pHighlight(player)
    PositionEntity pHighlight(player),pX#(cyc),pGround#(cyc)+0.1,pZ#(cyc)
   Else 
    HideEntity pTag(player)
    HideEntity pHighlight(player)
   EndIf
  EndIf
 EndIf
 Next
End Function

;ASSIGN CHARACTER
Function AssignCharacter(cyc,team)
 its=0
 Repeat
  conflict=0 : its=its+1
  ;pick from source or target
  If team=mapTurn
   char=mapRoster(mapSource,Rnd(1,mapSize(mapSource)))
  Else
   char=mapRoster(mapTarget,Rnd(1,mapSize(mapTarget)))
  EndIf
  ;civil war!
  If gamPromo=2
   char=mapRoster(mapSource,Rnd(1,mapSize(mapSource)))
   If team=1 And charType(char)=battleTraitor Then conflict=1
   If team=2 And charType(char)<>battleTraitor Then conflict=1
  EndIf
  ;force traitor
  If gamPromo=>3 And gamPromo=<4
   If char=battleTraitor And cyc<>mapArmy And cyc<>no_plays-no_barbs Then conflict=1
  EndIf
  ;avoid duplicates
  For v=1 To no_plays
   If pChar(v)=char Then conflict=1
  Next
 Until conflict=0 Or its>1000
 Return char
End Function

;FIND CAMERA'S PLAYER ID
Function FindPlayer(cyc)
 player=0
 If cyc=camFoc(1) Then player=1
 If cyc=camFoc(2) Then player=2
 Return player
End Function

;IDENTIFY LIMBS
Function GetLimbs(cyc)
 ;reset entries
 For count=1 To 40
  pLimb(cyc,count)=0 
 Next
 ;upper body
 pLimb(cyc,1)=FindChild(p(cyc),"Head")
 pLimb(cyc,2)=FindChild(p(cyc),"Neck")
 pLimb(cyc,3)=FindChild(p(cyc),"Body")
 ;left arm
 pLimb(cyc,4)=FindChild(p(cyc),"L_Bicep")
 pLimb(cyc,5)=FindChild(p(cyc),"L_Arm")
 pLimb(cyc,6)=FindChild(p(cyc),"L_Palm")
 pLimb(cyc,7)=FindChild(p(cyc),"L_Thumb01")
 pLimb(cyc,8)=FindChild(p(cyc),"L_Thumb02")
 For count=1 To 8
  pLimb(cyc,8+count)=FindChild(p(cyc),"L_Finger0"+count)
 Next
 ;right arm
 pLimb(cyc,17)=FindChild(p(cyc),"R_Bicep")
 pLimb(cyc,18)=FindChild(p(cyc),"R_Arm")
 pLimb(cyc,19)=FindChild(p(cyc),"R_Palm")
 pLimb(cyc,20)=FindChild(p(cyc),"R_Thumb01")
 pLimb(cyc,21)=FindChild(p(cyc),"R_Thumb02")
 For count=1 To 8
  pLimb(cyc,21+count)=FindChild(p(cyc),"R_Finger0"+count)
 Next
 ;lower body
 pLimb(cyc,30)=FindChild(p(cyc),"Hips")
 pLimb(cyc,31)=FindChild(p(cyc),"L_Thigh")
 pLimb(cyc,32)=FindChild(p(cyc),"L_Leg")
 pLimb(cyc,33)=FindChild(p(cyc),"L_Foot")
 pLimb(cyc,34)=FindChild(p(cyc),"R_Thigh") 
 pLimb(cyc,35)=FindChild(p(cyc),"R_Leg")
 pLimb(cyc,36)=FindChild(p(cyc),"R_Foot")
 ;additional 
 pLimb(cyc,37)=FindChild(p(cyc),"L_Ear")
 pLimb(cyc,38)=FindChild(p(cyc),"R_Ear")
End Function

;DETERMINE RACE
Function GetRace(char) ;0=white, 1=latino, 2=black
 value=0
 If charFace(char)=>21 And charFace(char)=<40 Then value=1
 If charFace(char)=>41 And charFace(char)=<60 Then value=2
 Return value
End Function

;REMOVE ALL HAIR
Function RemoveHair(cyc)
 For limb=1 To 15
  If FindChild(p(cyc),hairFile$(limb))>0
   EntityAlpha FindChild(p(cyc),hairFile$(limb)),0
  EndIf
 Next
End Function

;APPLY HAIRSTYLE
Function ApplyHairstyle(cyc,style)
 ;hide all by default
 RemoveHair(cyc)
 ;determine style
 showA=0 : showB=0
 If style=2 Then hairerA$="Hair_Bald" : hairerB$="" : showA=1 : showB=0
 If style=3 Then hairerA$="Hair_Thin" : hairerB$="" : showA=1 : showB=0
 If style=4 Then hairerA$="Hair_Short" : hairerB$="" : showA=1 : showB=0
 If style=5 Then hairerA$="Hair_Raise" : hairerB$="" : showA=1 : showB=0
 If style=6 Then hairerA$="Hair_Quiff" : hairerB$="" : showA=1 : showB=0
 If style=7 Then hairerA$="Hair_Mop" : hairerB$="" : showA=1 : showB=0
 If style=8 Then hairerA$="Hair_Thick" : hairerB$="" : showA=1 : showB=0
 If style=9 Then hairerA$="Hair_Full" : hairerB$="" : showA=1 : showB=0
 If style=10 Then hairerA$="Hair_Curl" : hairerB$="" : showA=1 : showB=0
 If style=11 Then hairerA$="Hair_Afro" : hairerB$="" : showA=1 : showB=0
 If style=12 Then hairerA$="Hair_Spike" : hairerB$="" : showA=1 : showB=0
 If style=13 Then hairerA$="Hair_Punk" : hairerB$="" : showA=1 : showB=0
 If style=14 Then hairerA$="Hair_Rolls" : hairerB$="" : showA=1 : showB=0
 If style=15 Then hairerA$="Hair_Bald" : hairerB$="Hair_Pony" : showA=1 : showB=1
 If style=16 Then hairerA$="Hair_Thin" : hairerB$="Hair_Pony" : showA=1 : showB=1
 If style=17 Then hairerA$="Hair_Short" : hairerB$="Hair_Pony" : showA=1 : showB=1
 If style=18 Then hairerA$="Hair_Raise" : hairerB$="Hair_Pony" : showA=1 : showB=1
 If style=19 Then hairerA$="Hair_Quiff" : hairerB$="Hair_Pony" : showA=1 : showB=1
 If style=20 Then hairerA$="Hair_Mop" : hairerB$="Hair_Pony" : showA=1 : showB=1
 If style=21 Then hairerA$="Hair_Thick" : hairerB$="Hair_Pony" : showA=1 : showB=1
 If style=22 Then hairerA$="Hair_Curl" : hairerB$="Hair_Pony" : showA=1 : showB=1
 If style=23 Then hairerA$="Hair_Punk" : hairerB$="Hair_Pony" : showA=1 : showB=1
 If style=24 Then hairerA$="Hair_Rolls" : hairerB$="Hair_Pony" : showA=1 : showB=1
 If style=25 Then hairerA$="Hair_Bald" : hairerB$="Hair_Long" : showA=1 : showB=1
 If style=26 Then hairerA$="Hair_Thin" : hairerB$="Hair_Long" : showA=1 : showB=1
 If style=27 Then hairerA$="Hair_Short" : hairerB$="Hair_Long" : showA=1 : showB=1
 If style=28 Then hairerA$="Hair_Raise" : hairerB$="Hair_Long" : showA=1 : showB=1
 If style=29 Then hairerA$="Hair_Quiff" : hairerB$="Hair_Long" : showA=1 : showB=1
 If style=30 Then hairerA$="Hair_Mop" : hairerB$="Hair_Long" : showA=1 : showB=1
 If style=31 Then hairerA$="Hair_Thick" : hairerB$="Hair_Long" : showA=1 : showB=1
 ;tuck hair under turban
 If style=>2 And charHelmet(pChar(cyc))>0 And FindChild(p(cyc),"Hat")>0
  hairerA$="Hair_Bald"
 EndIf
 ;tuck mop under headband
 If hairerA$="Hair_Mop" And charHelmet(pChar(cyc))>0 And FindChild(p(cyc),"BandA")>0
  hairerA$="Hair_Short"
 EndIf
 ;compose hair
 If style>1 And (charHelmet(pChar(cyc))=0 Or FindChild(p(cyc),"Helmet")=0)
  randy=Rnd(1,3)
  If showA=1
   EntityAlpha FindChild(p(cyc),hairerA$),1
   EntityTexture FindChild(p(cyc),hairerA$),tHair(charHair(pChar(cyc)));,0,1
  EndIf
  If showB=1
   EntityAlpha FindChild(p(cyc),hairerB$),1 
   EntityTexture FindChild(p(cyc),hairerB$),tHair(charHair(pChar(cyc)));,0,1
  EndIf
 EndIf
 ;add shaved layer
 If style=1 Or style=14 Or style=24
  EntityTexture FindChild(p(cyc),"Head"),tShaved,0,2
 EndIf
 ;no headwear by default
 If charHelmet(pChar(cyc))=0 
  If FindChild(p(cyc),"Helmet")>0 Then HideEntity FindChild(p(cyc),"Helmet")
  If FindChild(p(cyc),"Hat")>0 Then HideEntity FindChild(p(cyc),"Hat")
  If FindChild(p(cyc),"BandA")>0 Then HideEntity FindChild(p(cyc),"BandA")
  If FindChild(p(cyc),"BandB")>0 Then HideEntity FindChild(p(cyc),"BandB")
  If FindChild(p(cyc),"Feather")>0 Then HideEntity FindChild(p(cyc),"Feather")
 EndIf
 ;tuck headband into hair
 If charHelmet(pChar(cyc))>0 And FindChild(p(cyc),"BandB")>0
  If style=>2 And style<>13 And style<>14 And style<>23 And style<>24
   HideEntity FindChild(p(cyc),"BandB")
  EndIf
 EndIf
 ;tuck ears into helmets
 If charHelmet(pChar(cyc))>0 And FindChild(p(cyc),"Helmet")>0
  EntityAlpha pLimb(cyc,37),0
  EntityAlpha pLimb(cyc,38),0
 Else
  EntityAlpha pLimb(cyc,37),1
  EntityAlpha pLimb(cyc,38),1
 EndIf 
End Function

;APPLY SKIN
Function ApplySkin(cyc,char)
 ;head
 EntityTexture pLimb(cyc,1),tFace(charFace(char)),0,1
 ;neck
 If charType(char)<>12
  EntityTexture pLimb(cyc,2),tFace(charFace(char)),0,1
 EndIf
 ;ears
 For limb=37 To 38
  EntityTexture pLimb(cyc,limb),tFace(charFace(char)),0,1
  EntityTexture pLimb(cyc,limb),tEars,0,3
 Next
 ;body
 limb=3
 If tBodyShade(charType(char),GetRace(char))>0
  EntityTexture pLimb(cyc,limb),tBodyShade(charType(char),GetRace(char)),0,3
 EndIf
 ;arms
 For limb=4 To 29
  If tArmShade(charType(char),GetRace(char))>0
   EntityTexture pLimb(cyc,limb),tArmShade(charType(char),GetRace(char)),0,3
  EndIf
 Next
 ;legs
 For limb=30 To 36
  If tLegShade(charType(char),GetRace(char))>0
   EntityTexture pLimb(cyc,limb),tLegShade(charType(char),GetRace(char)),0,3
  EndIf
 Next
End Function

;SCAR SPECIFIC LIMB
Function ScarLimb(cyc,limb,chance)
 If limb=0 Then chance=chance*2
 randy=Rnd(0,chance)
 If randy=0 And pScar(cyc,limb)=<4
  ;add scarring
  pScar(cyc,limb)=pScar(cyc,limb)+1 
  If pScar(cyc,limb)>4 Then pScar(cyc,limb)=4
  If pScar(cyc,limb)=>2 And limb>0 And pLimb(cyc,limb)>0
   vol#=pScar(cyc,limb)*0.1
   ProduceSound(p(cyc),sBleed,22050,vol#)
   limbX#=EntityX(pLimb(cyc,limb),1)
   limbY#=EntityY(pLimb(cyc,limb),1)
   limbZ#=EntityZ(pLimb(cyc,limb),1)
   ;CreateParticle(limbX#,limbY#-5,limbZ#,3)
   CreatePool(limbX#,limbZ#,Rnd(1.0,5.0),1,1)
   If pScar(cyc,limb)=>3 Then LoseLimb(cyc,limb,chance)
  EndIf
  ;lose accessories?
  If limb=1
   randy=Rnd(0,8)
   If randy=0 And charHelmet(pChar(cyc))>0
    charHelmet(pChar(cyc))=0
    ApplyHairstyle(cyc,charHairStyle(pChar(cyc)))
    limb=pLimb(cyc,1) 
    CreateSpurt(EntityX(limb,1),EntityY(limb,1)+5,EntityZ(limb,1),5,5,4)
   EndIf
   LoseLimb(cyc,37,chance)
   LoseLimb(cyc,38,chance)
   pDazed(cyc)=Rnd(50,200) 
  EndIf
 EndIf
 ;risk blinding
 randy=Rnd(0,100)
 If randy=0 And limb=1 Then pDazed(cyc)=Rnd(50,200)
End Function

;SCAR WHOLE BODY
Function ScarArea(cyc,x#,y#,z#,chance)
 For limb=0 To 40
  If limb=1 Then risk=chance*2 Else risk=chance
  If x#=0 And y#=0 And z#=0 
   ScarLimb(cyc,limb,risk)
  Else
   If pLimb(cyc,limb)>0
    limbX#=EntityX(pLimb(cyc,limb),1)
    limbY#=EntityY(pLimb(cyc,limb),1)
    limbZ#=EntityZ(pLimb(cyc,limb),1)
    If x#>limbX#-10 And x#<limbX#+10 And z#>limbZ#-10 And z#<limbZ#+10 And y#>limbY#-10 And y#<limbY#+10
     ScarLimb(cyc,limb,chance)
    EndIf
   EndIf
  EndIf
 Next
End Function

;LOSE LIMB
Function LoseLimb(cyc,limb,chance)
 ;assess significance
 major=MajorLimb(limb)
 ;risk loss
 If chance<5 Then chance=5
 If major=1 Then chance=chance*2
 If (limbPrecede(limb)>0 And pScar(cyc,limbPrecede(limb))=<1) Or (limbSource(limb)>0 And pScar(cyc,limbSource(limb))=<1)
  chance=chance*2
 EndIf
 randy=Rnd(0,chance)
 If randy=0 And optGore=>3 And limbSource(limb)>0 And pScar(cyc,limbSource(limb))=<4
  If (pScar(cyc,limbPrecede(limb))=>2 Or limbPrecede(limb)=0) And (pScar(cyc,limbSource(limb))=>2 Or limbSource(limb)=0)
   ;pain and mess
   ProduceSound(p(cyc),sBleed,22050,1)
   limbX#=EntityX(pLimb(cyc,limb),1)
   limbY#=EntityY(pLimb(cyc,limb),1)
   limbZ#=EntityZ(pLimb(cyc,limb),1)
   If major=0
    If pHealth(cyc)>0 Then ProduceSound(p(cyc),sPain(Rnd(1,8)),22050,1)
    CreateSpurt(limbX#,limbY#,limbZ#,1,5,3)
    CreatePool(limbX#,limbZ#,Rnd(3.0,10.0),2,1) 
    RiskInjury(cyc,50)
   EndIf
   If major=1
    If pHealth(cyc)>0 Then ProduceSound(p(cyc),sAgony(Rnd(1,3)),22050,1)
    CreateSpurt(limbX#,limbY#,limbZ#,3,15,3)
    CreatePool(limbX#,limbZ#,Rnd(5.0,15.0),5,1) 
    pHealth(cyc)=pHealth(cyc)/2
    pInjured(cyc)=1
   EndIf
   pHP(cyc)=0
   ;remove limb
   pScar(cyc,limb)=5
   If limbPrecede(limb)>0 Then pScar(cyc,limbPrecede(limb))=5
   If limb=>37 And limb=<38 Then EntityTexture pLimb(cyc,1),tSeverEars,0,6
   If limbSource(limb)=>6 And limbSource(limb)=<16 Then EntityTexture pLimb(cyc,limbSource(limb)),tSeverArm(1),0,6
   If limbSource(limb)=>19 And limbSource(limb)=<29 Then EntityTexture pLimb(cyc,limbSource(limb)),tSeverArm(1),0,6
   If limbSource(limb)=5 Or limbSource(limb)=18 Then EntityTexture pLimb(cyc,limbSource(limb)),tSeverArm(2),0,6
   If limbSource(limb)=4 Or limbSource(limb)=17 Then EntityTexture pLimb(cyc,limbSource(limb)),tSeverArm(3),0,6  
   If limbSource(limb)=32 Or limbSource(limb)=35 Then EntityTexture pLimb(cyc,limbSource(limb)),tSeverLegs(1),0,6
   If limbSource(limb)=31 Or limbSource(limb)=34 Then EntityTexture pLimb(cyc,limbSource(limb)),tSeverLegs(2),0,6
   If limbSource(limb)=30 Then EntityTexture pLimb(cyc,limbSource(limb)),tSeverLegs(3),0,6
   If pScar(cyc,4)=5 Then EntityTexture pLimb(cyc,3),tSeverBody(1),0,6
   If pScar(cyc,17)=5 Then EntityTexture pLimb(cyc,3),tSeverBody(2),0,6
   If pScar(cyc,4)=5 And pScar(cyc,17)=5 Then EntityTexture pLimb(cyc,3),tSeverBody(3),0,6
   If limb=>17 And limb=<29 Then DropWeapon(cyc,1,0)
   If limb=>4 And limb=<16 Then DropWeapon(cyc,2,0)
   HideEntity pLimb(cyc,limb)
  EndIf
 EndIf
End Function

;MANAGE SCARS
Function ManageScars(cyc)
 For limb=0 To 40
  If pScar(cyc,limb)=<4 And pLimb(cyc,limb)>0
   ;heal scars
   randy=Rnd(0,20000)
   If randy=0 Or (randy=1 And limb=1) Then pScar(cyc,limb)=pScar(cyc,limb)-1
   If randy=<20 And pScar(cyc,limb)>1 And EntityY(pLimb(cyc,limb),1)<0 Then pScar(cyc,limb)=pScar(cyc,limb)-1
   If pScar(cyc,limb)<0 Then pScar(cyc,limb)=0
   ;prevent gore
   If (optGore=0 Or limb=0) And pScar(cyc,limb)>1 Then pScar(cyc,limb)=1
   ;apply scars (standard)
   If pScar(cyc,limb)<>pOldScar(cyc,limb)
    If limb=1
     EntityTexture pLimb(cyc,1),tFaceScar(pScar(cyc,limb)),0,5
     EntityTexture pLimb(cyc,2),tFaceScar(pScar(cyc,limb)),0,5
     EntityTexture pLimb(cyc,37),tFaceScar(pScar(cyc,limb)),0,5
     EntityTexture pLimb(cyc,38),tFaceScar(pScar(cyc,limb)),0,5
     hatter=pScar(cyc,limb)-1
     If hatter>0 
      If FindChild(p(cyc),"Helmet")>0 Then EntityTexture FindChild(p(cyc),"Helmet"),tBodyScar(hatter),0,5
      If FindChild(p(cyc),"Turban")>0 Then EntityTexture FindChild(p(cyc),"Turban"),tBodyScar(hatter),0,5
     EndIf
    EndIf
    If limb=3 Then EntityTexture pLimb(cyc,limb),tBodyScar(pScar(cyc,limb)),0,5
    If limb=>4 And limb=<29 Then EntityTexture pLimb(cyc,limb),tArmScar(pScar(cyc,limb)),0,5
    If limb=>30 And limb=<36 Then EntityTexture pLimb(cyc,limb),tLegScar(pScar(cyc,limb)),0,5
   EndIf
   ;store status
   pOldScar(cyc,limb)=pScar(cyc,limb)
  EndIf
 Next 
End Function

;COUNT SCARS
Function CountScars(cyc)
 value=0
 For limb=1 To 40
  If pLimb(cyc,limb)>0 And pScar(cyc,limb)=>2 And limbSource(limb)<>6 And limbSource(limb)<>19
   If limb=3 Then value=value+2 Else value=value+1
  EndIf
 Next 
 Return value
End Function

;MAJOR LIMB?
Function MajorLimb(limb)
 major=0
 If limb=>4 And limb=<6 Then major=1
 If limb=>17 And limb=<19 Then major=1
 If limb=>30 And limb=<36 Then major=1
 Return major
End Function

;RISK INJURY
Function RiskInjury(cyc,chance)
 randy=Rnd(0,chance)
 If randy=0 And pInjured(cyc)=0
  If pHealth(cyc)>0 Then ProduceSound(p(cyc),sAgony(Rnd(1,3)),22050,1) 
  pHealth(cyc)=pHealth(cyc)/2
  pInjured(cyc)=1
 EndIf
End Function