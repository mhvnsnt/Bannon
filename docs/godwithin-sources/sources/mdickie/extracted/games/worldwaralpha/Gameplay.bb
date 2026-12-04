;-------------------------------------------------------------------------
;/////////////////////////// WORLD WAR ALPHA /////////////////////////////
;-------------------------------------------------------------------------
;~~~~~~~~~~~~~~~~~~~~~ Copyright © Mat Dickie 2006 ~~~~~~~~~~~~~~~~~~~~~~~
;~~~~~~~~~~ This program may not be re-released under any other ~~~~~~~~~~
;~~~~~~~ identity or sold commercially without express permission. ~~~~~~~
;~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

;FILE STRUCTURE
SeedRnd(MilliSecs())
AppTitle "World War Alpha"                                            
Include "Texts.bb"
Include "Values.bb"
Include "Data.bb"
Include "Functions.bb"
Include "Menus.bb"
Include "Credits.bb"
Include "Campaign.bb"
Include "Quotes.bb"
Include "Promos.bb"
Include "World.bb"
Include "Particles.bb"
Include "Weapons.bb"
Include "Players.bb"
Include "Anims.bb"
Include "AI.bb"
;restore options
LoadOptions()
LoadProgress()

;INITIATE ENGINE 
ChangeResolution(optMenuRes,0)
SetBuffer BackBuffer()
AutoMidHandle True
EnableDirectInput True
MoveMouse 500,500
SeedRnd(MilliSecs())   

;LOADING PROCESS
;intro sequence
Intro()
;load media
LoadImages()
LoadTextures()
LoadWeaponData()
;default deathmatch
battleControl=1
teamUnits(1)=20
teamUnits(2)=21
battleSize=optSize/2
battleWeapons=2
battleLayout=0
battleMap=Rnd(1,no_maps)
battleTerrain=Rnd(1,no_terrains) 
battleContours=Rnd(0,5)
battleArchitect=Rnd(1,no_structures)
battleSky=Rnd(1,4)
battleAtmos=Rnd(1,5)

;SCREEN MANAGEMENT
SeedRnd(MilliSecs())
screen=1
Repeat
 ;load screen
 LoadScreen(screen)
 ;get-out clause
 If KeyDown(56) And KeyDown(45) Then End
Until screen=0
End 

;SCREEN ACCESS
Function LoadScreen(request)
 ;main menus
 If request=1 Then MainMenu()
 If request=2 Then Options()
 If request=3 Then DisplayOptions()
 If request=4 Then RedefineKeys()
 If request=5 Then RedefineGamepad()
 If request=6 Then Credits()
 If request=7 Then Outro()
 ;deathmatch setup
 If request=10 Then BattleSetup()
 If request=11 Then WorldSetup()
 ;campaign setup
 If request=20 Then SlotSelect()
 If request=21 Then SlotSetup()
 If request=22 Then Navigation() 
 ;3D scenes
 If request=50 Then Battle()
 If request=51 Then Cutscene()
End Function

;--------------------------------------------------------------------------
;/////////////////////////// 50. BATTLE //////////////////////////////////
;--------------------------------------------------------------------------
Function Battle()
;adjust resolution
gamQuote=Rnd(1,no_quotes)
gamMonth(0)=Rnd(1,12)
gamYear(0)=Rnd(1000,1500)
ChangeResolution(optGameRes,1)
;load terrain
Loader("Please Wait","Loading Terrain")
LoadWorld()
;load atmosphere
Loader("Please Wait","Loading Atmosphere")
LoadAtmos()
;honour difficulty
For team=1 To optPlayLim
 teamLevel(team)=optLevel
 If teamControl(team)>0 And battleControl=<2
  If optLevel=1 Then teamLevel(team)=4
  If optLevel=2 Then teamLevel(team)=3
  If optLevel=>5 Then teamLevel(team)=3
 EndIf
Next
;risk civil war
If game=1 And optStory(slot)=>1 And gamPromoTim(slot,2)=0
 unit=Rnd(1,9)
 community=AreaUnits(mapSource,unit)
 If gamPromo=0 And mapTurn=1 And community>1 And mapSize(mapSource)>4 And community=>mapSize(mapSource)/3 And community=<mapSize(mapSource)-(mapSize(mapSource)/3)
  battleTraitor=unit
  mapArmy=community
  no_plays=mapSize(mapSource)
  mapTarget=mapSource : mapTurn=2
  gamPromo=2
 EndIf
EndIf
;prepare traitor
If game=1
 If (gamPromo=3 And mapTurn=1) Or (gamPromo=4 And mapTurn=2)
  battleTraitor=mapRoster(mapSource,Rnd(1,mapSize(mapSource)))
  TradeCharacter(battleTraitor,mapSource,mapTarget)
  mapArmy=mapArmy-1
 EndIf 
 If (gamPromo=3 And mapTurn=2) Or (gamPromo=4 And mapTurn=1)
  battleTraitor=mapRoster(mapTarget,Rnd(1,mapSize(mapTarget)))
  TradeCharacter(battleTraitor,mapTarget,mapSource)
  mapArmy=mapArmy+1
 EndIf
EndIf
;determine army sizes
If game=0 Then no_plays=battleSize*no_teams
If game=1 
 If gamPromo<>2 Then no_plays=mapArmy+mapSize(mapTarget)
 While no_plays>optSize
  If mapArmy>1 
   mapArmy=mapArmy-1 : no_plays=no_plays-1
   If mapSize(mapSource)>1
    charDead(mapRoster(mapSource,mapSize(mapSource)))=1
    mapSize(mapSource)=mapSize(mapSource)-1
   EndIf
  EndIf 
  If no_plays>4 Then no_plays=no_plays-1 
 Wend
EndIf
;add barbarians
no_barbs=0
If game=1 And optBarbarians(slot)>0
 randy=Rnd(0,3)
 If randy=0 Then no_barbs=Rnd(1,no_plays/3)
 If no_barbs>optSize-no_plays Then no_barbs=optSize-no_plays
 If no_barbs<0 Then no_barbs=0
 no_plays=no_plays+no_barbs
EndIf
;load players
For cyc=1 To optPlayLim
 pChar(cyc)=0
Next
LoadPlayers()
;determine control
For cyc=1 To no_plays
 If (game=0 And pTeam(cyc)=1) Or (game=1 And battleControl=<2 And pTeam(cyc)=1+gamFormat(slot)) Or (battleControl=3 And pTeam(cyc)=1)
  If battleControl=1 And pControl(cyc)=0 Then pControl(cyc)=3 : pControlTim(cyc)=200 : camFoc(1)=cyc : Exit
  If battleControl=>2 And pControl(cyc)=0 Then pControl(cyc)=1 : pControlTim(cyc)=200 : camFoc(1)=cyc : Exit
 EndIf
Next
If battleControl=>2
 For cyc=1 To no_plays
  If (battleControl=3 And pTeam(cyc)=2) Or (game=0 And battleControl=2 And pTeam(cyc)=1) Or (game=1 And battleControl=2 And pTeam(cyc)=1+gamFormat(slot))
   If pControl(cyc)=0 Then pControl(cyc)=2 : pControlTim(cyc)=200 : camFoc(2)=cyc : Exit
  EndIf 
 Next
EndIf
;force traitor as actor
If game=1 And gamPromo=>3 And gamPromo=<4
 For cyc=1 To no_plays
  If pChar(cyc)=battleTraitor Then promoActor(pTeam(cyc))=cyc
 Next
EndIf
;prepare to confront existing traitors
If game=1 And gamPromo=0
 For cyc=1 To no_plays
  If pTeam(cyc)=2 And charType(pChar(cyc))<10 And gamPromoTim(slot,5)=0 Then gamPromo=5 : promoActor(pTeam(cyc))=cyc
  If pTeam(cyc)=1 And charType(pChar(cyc))=>10 And gamPromoTim(slot,6)=0 Then gamPromo=6 : promoActor(pTeam(cyc))=cyc
 Next
EndIf
;prepare to talk about technology
If game=1 And gamPromo=0
 randy=Rnd(0,5)
 For cyc=1 To no_plays
  If randy=0 And gamPromo=0 And pTeam(cyc)=2 And weapTech(charWeapon(pChar(cyc)))<0 And charType(pChar(cyc))=>10
   If gamPromoTim(slot,9)=0 Then gamPromo=9
  EndIf
  If randy=1 And gamPromo=0 And pTeam(cyc)=1 And weapTech(charWeapon(pChar(cyc)))>0 And charType(pChar(cyc))<10
   If gamPromoTim(slot,10)=0 Then gamPromo=10
  EndIf
 Next
EndIf
;prepare escape routes
If game=1
 For count=1 To 2
  teamRetreat(count)=FindRetreat(count)
  If gamPromo=2 Then teamRetreat(count)=0
 Next
EndIf
;highlighters
If optTags>0
 For cyc=1 To 2
  pTag(cyc)=CreateSprite()
  EntityTexture pTag(cyc),tControl(cyc)
  ScaleSprite pTag(cyc),10,4
  SpriteViewMode pTag(cyc),1
  EntityFX pTag(cyc),1
  EntityAlpha pTag(cyc),0.7
  HideEntity pTag(cyc)
  pHighlight(cyc)=CreateSprite()
  EntityTexture pHighlight(cyc),tHighlight(cyc)
  ScaleSprite pHighlight(cyc),12,12
  RotateEntity pHighlight(cyc),90,0,0
  SpriteViewMode pHighlight(cyc),2
  EntityFX pTag(cyc),1 
  EntityAlpha pHighlight(cyc),0.8
  HideEntity pHighlight(cyc) 
 Next
EndIf
;prepare weapons
no_weaps=0
For v=1 To optWeapLim
 weapType(v)=0
Next
For cyc=1 To no_plays
 If charWeapon(pChar(cyc))>0 And no_weaps<optWeapLim
  no_weaps=no_weaps+1
  weapType(no_weaps)=charWeapon(pChar(cyc))
 EndIf
 If charShield(pChar(cyc))>0 And no_weaps<optWeapLim
  no_weaps=no_weaps+1
  weapType(no_weaps)=charShield(pChar(cyc))
 EndIf
Next
If game=1 And gamPromo=8 
 bombs=no_plays
 If bombs<10 Then bombs=10
 For count=1 To bombs
  If no_weaps<optWeapLim
   no_weaps=no_weaps+1
   weapType(no_weaps)=16
  EndIf
 Next
EndIf
If battleWeapons>0
 adder=(no_plays/6)*battleWeapons
 If adder<1 Then adder=1
 adder=Rnd(0,adder)
 no_weaps=no_weaps+adder
 If no_weaps>optWeapLim Then no_weaps=optWeapLim
EndIf
;load weapons
If no_weaps>0
 Loader("Please Wait","Loading Weapons")
 LoadWeapons()
 Loader("Please Wait","Loading Arrows")
 LoadArrows()
 Loader("Please Wait","Loading Bullets")
 LoadBullets()
EndIf
;distribute weapons
If battleLayout=0
 For cyc=1 To no_plays
  For v=1 To no_weaps
   If weapCarrier(v)=0
    If weapType(v)=charWeapon(pChar(cyc)) And pWeapon(cyc)=0 
     If pScar(cyc,19)=<4 And pScar(cyc,18)=<4 And pScar(cyc,17)=<4 Then AttainWeapon(cyc,v) : pTech(cyc,weapType(v))=1
    EndIf
    If weapType(v)=charShield(pChar(cyc)) And pShield(cyc)=0 
     If pScar(cyc,6)=<4 And pScar(cyc,5)=<4 And pScar(cyc,4)=<4 Then AttainWeapon(cyc,v) : pTech(cyc,weapType(v))=1
    EndIf
   EndIf
  Next
 Next
EndIf
;load particles
If optFX>0
 Loader("Please Wait","Loading Effects")
 no_particles=500 
 If optFX=1 Then no_particles=no_particles/2
 LoadParticles()
EndIf
;load pools
If optGore=>2
 no_pools=50 
 If optFX=<1 Then no_pools=no_pools/2
 LoadPools()
EndIf
;reset battle status
battleState=0 : battlePause=0
battleWinner=0 : battleEndTim=0
promoTim=0
;enable collisions
UpdateWorld
SetCollisions()
;introduce atmosphere
StopChannel chTheme
LoopSound sAtmos
chAtmos=EmitSound(sAtmos,cam(1))
ChannelVolume chAtmos,Rnd(0.1,0.4)
;frame rating
Loader("Please Wait","Finalizing World")
timer=CreateTimer(frameRate(optSpeed))
SeedRnd(MilliSecs())
;MAIN LOOP
go=0 : gotim=-100 : keytim=20
While go=0

 Cls
 screenCall=0

 frames=WaitTimer(timer)
 For framer=1 To frames
	
  ;COUNTERS
  keytim=keytim-1
  If keytim<1 Then keytim=0
  speedTim=speedTim-1
  If speedTim<1 Then speedTim=0   
	
  ;PORTAL
  gotim=gotim+1
  If gotim>40 And keytim=0    
   ;quit deathmatch
   If KeyDown(1) And game=0 And battleState=0 Then go=-1   
   ;proceed
   If battleState=1 And battleEndTim>50 And keytim=0
    If KeyDown(1) Or battleEndTim>250 Then go=1
   EndIf
  EndIf

  ;FIDDLES
  If gotim>40 And keytim=0
   ;adjust game speed
   For count=59 To 61
    If KeyDown(count)
     PlaySound sMenuBrowse : keytim=20
     optSpeed=count-58 : speedTim=200
     FreeTimer timer
     timer=CreateTimer(frameRate(optSpeed)) 
    EndIf
   Next
  EndIf
  
  ;ppppppppppppppppppppppp PAUSE LOOP pppppppppppppppppppppppppppppppp
  ;pause toggle
  If KeyDown(25) And gotim>20 And keytim=0
   PlaySound sMenuBack : keytim=20
   If battlePause=1 Then battlePause=0 Else battlePause=1
  EndIf
  ;pause loop
  If battlePause=0 

   ;BATTLE ANALYSIS
   BattleAnalysis()

   ;PLAYERS
   PlayerCycle()
   DisplayPlayers()
   ;preserve old positions
   For cyc=1 To no_plays
    pOldX#(cyc)=pX#(cyc)
    pOldY#(cyc)=pY#(cyc)
    pOldZ#(cyc)=pZ#(cyc)
   Next 

   ;WEAPONS
   If no_weaps>0
    ;weapon cycle
    WeaponCycle()
    ;arrow cycle
    ArrowCycle()
    ;bullet cycle
    BulletCycle()
   EndIf

   ;PARTICLE EFFECTS
   If optFX>0
    ;particles
    ParticleCycle()
    ;explosions
    ExplosionCycle()
   EndIf
   ;pools
   If optGore=>2
    PoolCycle()
   EndIf
   ;water flow
   wWaterFlow#=wWaterFlow#-0.00075
   PositionTexture tWater,wWaterFlow#,0
 
  ;ppppppppppppppppppppp END OF PAUSE LOOP pppppppppppppppppppppppp
  EndIf

  ;CAMERA(S)
  ;timer
  camTim=camTim-1
  If camTim<0 Then camTim=0
  ;trigger manual
  If KeyDown(21) And CamConflict(21)=0 Then camType=0 : camTim=100
  If KeyDown(23) And CamConflict(23)=0 Then camType=0 : camTim=100
  For count=35 To 38
   If KeyDown(count) And CamConflict(count)=0 Then camType=0 : camTim=100
  Next
  ;operation
  Camera()
	
 If battlePause=0 Then UpdateWorld

 ;OVERRIDE ANIMATION
 For cyc=1 To no_plays
  ;point body/arm
  If pFoc(cyc)>0 And pAnim(cyc)=>60 And pAnim(cyc)=<61
   If DirPressed(cyc)=0 Or pControl(cyc)=0 Then PointBody(cyc,pLimb(pFoc(cyc),3))
   ;If pAnim(cyc)=61 Then PointArm(cyc,pLimb(pFoc(cyc),3)) 
  EndIf
  ;point head
  speaker=0
  If pAnim(cyc)=0 And battleState=-1 And pSpeaking(cyc)=1 Then speaker=1
  If pFoc(cyc)>0 And pAnim(cyc)<20 And pDazed(cyc)=0 And speaker=0
   PointHead(cyc,pLimb(pFoc(cyc),1))
  EndIf
 Next

 Next
 If no_cams=2 Then TileImage gTile
 RenderWorld 1
 
 ;DISPLAY
 ;split-screen
 If no_cams=2
  Color 0,0,0 
  Line rX#(400),rY#(0),rX#(400),GraphicsHeight()
 EndIf
 ;timeline
 If camTim=0 And battleState=>0
  If game=0
   If battleState=<0 Then report=20
   If battleState=1 Then report=21
  EndIf
  If game=1
   If battleState=<0 And gotim<200 Then report=10
   If battleState=<0 And gotim=>200 Then report=11
   If battleState=<0 And gamPromo=2 And promoTim<10000 Then report=30
   If battleState=1 Then report=12 
  EndIf 
  If battlePause=1 Then report=99
  DrawTimeline(60,50,report)
 EndIf
 ;map icon
 If game=1 And speedTim=0 And battleState=>0
  If (battleState=<0 And gotim<200) Or battleState=1 
   x#=795-(mapWidth(mapTarget)/2)
   y#=5+(mapHeight(mapTarget)/2)
   If x#>740 Then x#=740      
   If y#<50 Then y#=50
   DrawImage gArea(mapTarget,mapConquest(mapTarget),1),rX#(x#),rY#(y#) 
  EndIf
 EndIf
 ;camera display
 If camTim>0 And battleState=>0
  DrawImage gCamera,rX#(60),rY#(50)
  SetFont fontTimes(3)
  If optGameRes=<1 Then SetFont fontTimes(2)
  OutlineStraight(textCamera$(camType),rX#(60)+60,rY#(50),0,0,0,250,225,130)
 EndIf
 ;speed icons
 If speedTim>0 And battleState=>0
  If optSpeed=1 Then DrawImage gSpeed,rX#(720),rY#(50)
  If optSpeed=2 Then DrawImage gSpeed,rX#(720)-7,rY#(50) : DrawImage gSpeed,rX#(720)+7,rY#(50)
  If optSpeed=3 Then DrawImage gSpeed,rX#(720)-14,rY#(50) : DrawImage gSpeed,rX#(720),rY#(50) : DrawImage gSpeed,rX#(720)+14,rY#(50)
 EndIf
 ;promo subtitles
 For cyc=1 To no_plays
  ResetExpressions(cyc)
 Next 
 If game=1 And gamPromo>0 And battleState=-1
  DisplayPromo()
 EndIf
 ;diagnostics
 ;SetFont font(1)
 ;Outline("Map: "+battleMap,100,150,0,0,0,255,255,255)
 ;Outline("Terrain: "+battleTerrain,100,165,0,0,0,255,255,255)
 ;y#=50
 ;For count=1 To 4
  ;Outline(count+".: "+teamMen(count)+" men",100,y#,0,0,0,255,255,255)
  ;y#=y#+15
 ;Next
 ;mask shaky start
 If gotim=<0 Then Loader("Please Wait","Finalizing World")

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;restore sound
Loader("Please Wait","Restoring Sound")
If go=1 Then PlaySound sMenuGo Else PlaySound sMenuBack
FreeEntity camListener
StopChannel chAtmos
LoopSound sTheme
chTheme=PlaySound(sTheme)
;remove world
Loader("Please Wait","Removing Terrain")
FreeTimer timer
FreeTexture tTerrain
FreeEntity wTerrain
FreeEntity wSky
FreeEntity wWater
If battleArchitect>0 
 FreeEntity wArchitect
EndIf
;remove atmospherics
Loader("Please Wait","Removing Atmospherics")
For cyc=1 To no_cams
 FreeEntity cam(cyc)
 FreeEntity camPivot(cyc)
Next
FreeEntity light
FreeEntity lightPivot
FreeEntity dummy
;remove players
For cyc=1 To no_plays
 Loader("Please Wait","Removing Players") 
 FreeEntity p(cyc)
 FreeEntity pPivot(cyc)
 FreeEntity pShadow(cyc)
Next
;highlighters
If optTags>0
 For cyc=1 To 2
  FreeEntity pTag(cyc)
  FreeEntity pHighlight(cyc)
 Next
EndIf
;remove weapons
If no_weaps>0
 For cyc=1 To no_weaps
  Loader("Please Wait","Removing Weapons") 
  FreeEntity weap(cyc)
  FreeEntity weapGround(cyc)
  FreeEntity weapWall(cyc) 
 Next
EndIf
;remove arrows
If no_weaps>0
 For cyc=1 To no_arrows
  FreeEntity arrow(cyc) 
 Next
EndIf
;remove bullets
If no_weaps>0
 For cyc=1 To no_bullets
  FreeEntity bullet(cyc) 
 Next
EndIf
;remove particles
If optFX>0
 Loader("Please Wait","Removing Effects")
 For cyc=1 To no_particles
  FreeEntity part(cyc)
 Next
EndIf
;remove pools
If optGore=>2
 Loader("Please Wait","Removing Effects")
 For cyc=1 To no_pools
  FreeEntity pool(cyc)
 Next
EndIf
;clear collisions
ClearCollisions
;character consistency
If game=1
 Loader("Please Wait","Saving Progress")
 For cyc=1 To no_plays
  For limb=1 To 40
   If pScar(cyc,limb)=5 Then charLimb(pChar(cyc),limb)=0 
  Next
  If pWeapon(cyc)>0 Then charWeapon(pChar(cyc))=weapType(pWeapon(cyc))
  If pShield(cyc)>0 Then charShield(pChar(cyc))=weapType(pShield(cyc))
  If charDead(pChar(cyc))=1 And mapTurn=pTeam(cyc) And gamPromo<>2
   TradeCharacter(pChar(cyc),mapSource,0)
  EndIf
 Next
EndIf
;increment time
If game=1
 Loader("Please Wait","Saving Progress")
 EndTurn()
 SaveProgress()
 SaveMap()
 SaveChars()
EndIf
;restore menu resolution
If optGameRes<>optMenuRes 
 ChangeResolution(optMenuRes,1)
EndIf
;proceed
If game=0 Then screen=10
If game=1
 screen=22
 RiskStory()
EndIf
End Function

;-----------------------------------------------------------------
;////////////////////// RELATED FUNCTIONS ////////////////////////
;-----------------------------------------------------------------

;BATTLE ANALYSIS
Function BattleAnalysis()
 ;count men
 For team=0 To no_plays
  teamMen(team)=0
 Next
 For v=1 To no_plays
  If pDeadTim(v)<20 
   teamMen(pTeam(v))=teamMen(pTeam(v))+1
   teamMen(0)=teamMen(0)+1
  EndIf
 Next
 ;identify winner
 If battleState=0 And gotim>100 
  survivor=0
  For team=1 To no_plays
   If teamMen(team)>0 And (team=<2 Or game=0)  
    If battleWinner>0 Then battleWinner=0
    If survivor=0 Then battleWinner=team
    survivor=team
   EndIf
  Next
 EndIf
 ;retreat
 If battleState=0 And gotim>100
  retreat=0
  If battleControl=3
   If KeyDown(1) And teamControl(1)>0 Then retreat=1
   If KeyDown(199) And teamControl(2)>0 Then retreat=2
  EndIf
  For team=1 To 2
   If KeyDown(1) And teamControl(team)>0 And battleControl=<2 Then retreat=team 
   If teamControl(team)=0 And teamMen(team)>0 And gotim>1000
    randy=Rnd(1,30000)
    If mapTurn=team Then randy=Rnd(1,20000)
    If team=1 Then urgency=teamMen(2)/teamMen(1)
    If team=2 Then urgency=teamMen(1)/teamMen(2)
    If urgency=>2 And randy=<urgency Then retreat=team
   EndIf
  Next
  If game=1 And retreat>0 
   If teamRetreat(retreat)>0
    PlaySound sSwing : keytim=20
    If retreat=1 Then battleWinner=2
    If retreat=2 Then battleWinner=1
    battlePause=0
    For v=1 To no_plays
     pControl(v)=0 : pDT(v)=0 
     If pTeam(v)=retreat And charDead(pChar(v))=0 And mapTurn<>retreat
      TradeCharacter(pChar(v),mapTarget,teamRetreat(retreat))   
      mapReceive(teamRetreat(retreat))=pChar(v)   
     EndIf
    Next
   Else
    If (KeyDown(1) Or KeyDown(199)) And keytim=0 Then PlaySound sVoid : keytim=20
   EndIf
  EndIf
 EndIf
 ;celebrate victory
 If battleWinner>0 And gotim>100
  battleEndTim=battleEndTim+1
  If battleState=0
   ;jingle=1
   ;If game=1 And battleWinner=2 Then jingle=2
   ;If game=0 And teamUnits(battleWinner)=>10 And teamUnits(battleWinner)<>20 Then jingle=2
   ;EmitSound(sJingle(jingle),cam(1))
   ;EmitSound(sReaction(1),cam(1))
   ;If teamControl(battleWinner)>0 Then EmitSound(sReaction(1),cam(1))
   ;If teamControl(battleWinner)=0 Then EmitSound(sReaction(2),cam(1))
   EmitSound(sCheer,cam(1))
   EmitSound(sVictory,cam(1))
   battleState=1
   If game=1
    mapConquest(mapTarget)=battleWinner
    mapSize(mapTarget)=0
    For v=1 To no_plays
     If pTeam(v)=battleWinner And charDead(pChar(v))=0
      If mapTurn=pTeam(v) And gamPromo<>2 Then TradeCharacter(pChar(v),mapSource,mapTarget)
      If mapTurn<>pTeam(v) Or gamPromo=2 Then TradeCharacter(pChar(v),0,mapTarget)
     EndIf 
    Next
   EndIf
  EndIf
  For v=1 To no_plays
   If pTeam(v)=battleWinner And pAnim(v)<20 And pDazed(v)=0 Then ChangeAnim(v,90)
  Next
 EndIf
 ;trigger promo 
 If game=1 And gotim>100 And gamPromo>0 And promoTim<10000 And battleState=0 And optStory(slot)>0
  For cyc=1 To no_plays
   For v=1 To no_plays
    If pTeam(cyc)<>pTeam(v) And pTeam(cyc)=<2 And pTeam(v)=<2 And InProximity(cyc,v,100)
     If (cyc=promoActor(pTeam(cyc)) Or promoActor(pTeam(cyc))=0) And (v=promoActor(pTeam(v)) Or promoActor(pTeam(v))=0)
      camOldFoc(1)=camFoc(1) : camType=9
      pFoc(cyc)=v : pFoc(v)=cyc
      promoActor(pTeam(cyc))=cyc
      promoActor(pTeam(v))=v 
      battleState=-1
     EndIf
    EndIf
    If battleState=-1 Then Exit
   Next
   If battleState=-1 Then Exit
  Next
 EndIf
 ;advance promo
 If battleState=-1 
  promoTim=promoTim+1
  If KeyDown(1) Or KeyDown(28) Or ButtonPressed() Or MouseDown(1)
   If promoTim>50 And keytim=0 Then promoTim=promoTim+100 : keytim=10
  EndIf
 EndIf
End Function