;//////////////////////////////////////////////////////////////////////////////
;------------------------ WORLD WAR ALPHA: VARIABLES --------------------------
;//////////////////////////////////////////////////////////////////////////////

;//////////////////////////////////////////////////////
;------------------ STRUCTURE -------------------------
;//////////////////////////////////////////////////////
Global version=1
Global screen,oldScreen
Global screenSource,screenAgenda
Global screenCall,callX,callY
Global go,gotim
Global foc,subfoc
Global timer,keytim
Global filein,fileout
Global saver,loader
Global tester
;frame rating
Dim frameRate(5)
frameRate(1)=30
frameRate(2)=35
frameRate(3)=40

;//////////////////////////////////////////////////////
;------------------- OPTIONS --------------------------
;//////////////////////////////////////////////////////
.Options
;constants
Global optSound=1,optSubtitles=1
Global optPlayLim=100,optCharLim=450
Global optWeapLim=100
;preferences
Global optLevel=4,optSize=30,optHealth=3 ;1=25, 2=50, 3=75, 4=100, 5=125
Global optSpeed=1,speedTim
;display options
Global optGameRes=2,optMenuRes=2
Global optCamera=1,optFog=3,optDetail=2
Global optFX=1,optShadows=1,optTags=1
Global optDisposal=1,optGore=3 ;0=none, 1=scars, 2=pools, 3=limbs
;keys & buttons
Global keyAttack=30,keyDefend=44,keyThrow=31,keyPickUp=45,keyTactic=57,keyChange=29
Global buttAttack=1,buttDefend=3,buttThrow=2,buttPickUp=4,buttTactic=7,buttChange=5

;///////////////////////////////////////////////////////
;--------------------- PROGRESS ------------------------
;///////////////////////////////////////////////////////
.Progress
;promos
Global no_quotes=84,gamQuote=Rnd(1,no_quotes)
Global gamPromo,promoTim
Dim promoActor(2)
;game variables
Global game=1,slot=1
Dim gamControl(3),gamFormat(3) ;0=past versus present, 1=present vs past
Dim gamMonth(3),gamYear(3)
Dim gamStory(3),gamPromoTim(3,30)
Dim optStory(3) ;0=none, 1=battles only, 2=battles & cutscenes
Dim optRegenerate(3) ;0=never, 1=rarely, 2=regularly
Dim optBarbarians(3)
;battle setup
Global battlePause,battleState ;-1=promo, 0=battle, 1=end
Global battleWinner,battleEndTim
Global battleTraitor
Global battleSize=10,battleControl=1 ;0=CPU, 1=1P, 2=1P vs 2P, 3=1p & 2p vs CPU
Global battleWeapons=4,battleLayout=1 ;0=gold rush, 1=scattered, 2=in hand (random), 3=in hand (suitable)
;field setup
Global battleMap=1,battleTerrain=1
Global battleContours=3,battleArchitect=1
Global battleSky=1,battleAtmos=2
;team structure
Global no_teams
Dim teamControl(optPlayLim)
Dim teamLevel(optPlayLim)
Dim teamUnits(optPlayLim)
Dim teamMen(optPlayLim)
Dim teamRetreat(optPlayLim)

;//////////////////////////////////////////////////////
;----------------- MAP STRUCTURE ----------------------
;//////////////////////////////////////////////////////
.Map
;handles
Global mapTurn=2,mapStage ;0=selecting source, 1=selecting target, 2=attack, 3=fortify
Global mapSource,mapTarget
Global mapSourceX#,mapSourceY#
Global mapTargetX#,mapTargetY#
Global mapTempX#,mapTempY#
Global mapMarchX#,mapMarchY#
Global mapArmy,mapFortify
Global mapFortTarget,mapLimit=30
;artificial intelligence
Global cpuFoc,cpuProceed
Global cpuSource,cpuTarget
Global cpuConsiderTim,cpuDecideTim
;area properties
Dim mapName$(30)
Dim mapX(30),mapY(30)
Dim mapWidth(30),mapHeight(30)
Dim mapRoute(30,8) ;1=N, 2=NE, 3=E, 4=SE, 5=S, 6=SW, 7=W, 8=NW
Dim mapUnit(30)
Dim mapRace(30)
Dim mapArchitect(30) ;0=random, 1=european, 2=oriental, 3=arabic, 4=tribal
Dim mapSky(30)
Dim mapClimate(30) ;0=random, 1=icy, 2=green, 3=plains, 4=sandy
;area state
Dim mapConquest(30)
Dim mapSize(30)
Dim mapRoster(30,50)
Dim mapReceive(30)
;1. canada
n=1 : mapName$(n)="Canada"
mapX(n)=-281 : mapY(n)=-145
mapWidth(n)=228 : mapHeight(n)=114
mapRoute(n,1)=0 : mapRoute(n,2)=2 : mapRoute(n,3)=2 : mapRoute(n,4)=0
mapRoute(n,5)=6 : mapRoute(n,6)=0 : mapRoute(n,7)=0 : mapRoute(n,8)=0
mapArchitect(n)=4 : mapSky(n)=3 : mapClimate(n)=1
mapUnit(n)=6 : mapRace(n)=0
;2. greenland
n=2 : mapName$(n)="Greenland"
mapX(n)=-127 : mapY(n)=-172
mapWidth(n)=144 : mapHeight(n)=73
mapRoute(n,1)=0 : mapRoute(n,2)=0 : mapRoute(n,3)=4 : mapRoute(n,4)=3
mapRoute(n,5)=3 : mapRoute(n,6)=1 : mapRoute(n,7)=1 : mapRoute(n,8)=0
mapArchitect(n)=1 : mapSky(n)=3 : mapClimate(n)=1
mapUnit(n)=8 : mapRace(n)=0
;3. england
n=3 : mapName$(n)="Britain"
mapX(n)=-61 : mapY(n)=-123
mapWidth(n)=35 : mapHeight(n)=35
mapRoute(n,1)=2 : mapRoute(n,2)=4 : mapRoute(n,3)=8 : mapRoute(n,4)=7
mapRoute(n,5)=7 : mapRoute(n,6)=0 : mapRoute(n,7)=2 : mapRoute(n,8)=2
mapArchitect(n)=1 : mapSky(n)=2 : mapClimate(n)=2
mapUnit(n)=2 : mapRace(n)=0
;4. sweden
n=4 : mapName$(n)="Scandinavia"
mapX(n)=-6 : mapY(n)=-157
mapWidth(n)=64 : mapHeight(n)=79
mapRoute(n,1)=0 : mapRoute(n,2)=0 : mapRoute(n,3)=5 : mapRoute(n,4)=5
mapRoute(n,5)=8 : mapRoute(n,6)=7 : mapRoute(n,7)=3 : mapRoute(n,8)=2
mapArchitect(n)=1 : mapSky(n)=2 : mapClimate(n)=1
mapUnit(n)=8 : mapRace(n)=0
;5. western russia
n=5 : mapName$(n)="Western Russia"
mapX(n)=98 : mapY(n)=-139
mapWidth(n)=171 : mapHeight(n)=121
mapRoute(n,1)=0 : mapRoute(n,2)=0 : mapRoute(n,3)=21 : mapRoute(n,4)=10
mapRoute(n,5)=9 : mapRoute(n,6)=8 : mapRoute(n,7)=4 : mapRoute(n,8)=0
mapArchitect(n)=1 : mapSky(n)=3 : mapClimate(n)=1
mapUnit(n)=9 : mapRace(n)=0
;6. USA
n=6 : mapName$(n)="America"
mapX(n)=-296 : mapY(n)=-79
mapWidth(n)=162 : mapHeight(n)=83
mapRoute(n,1)=1 : mapRoute(n,2)=1 : mapRoute(n,3)=0 : mapRoute(n,4)=0
mapRoute(n,5)=12 : mapRoute(n,6)=0 : mapRoute(n,7)=0 : mapRoute(n,8)=0
mapArchitect(n)=4 : mapSky(n)=3 : mapClimate(n)=0
mapUnit(n)=6 : mapRace(n)=1
;7. italy
n=7 : mapName$(n)="Western Europe"
mapX(n)=-41 : mapY(n)=-91
mapWidth(n)=80 : mapHeight(n)=54
mapRoute(n,1)=3 : mapRoute(n,2)=4 : mapRoute(n,3)=8 : mapRoute(n,4)=14
mapRoute(n,5)=13 : mapRoute(n,6)=0 : mapRoute(n,7)=0 : mapRoute(n,8)=3
mapArchitect(n)=1 : mapSky(n)=2 : mapClimate(n)=2
mapUnit(n)=3 : mapRace(n)=0
;8. germany
n=8 : mapName$(n)="Eastern Europe"
mapX(n)=7 : mapY(n)=-99
mapWidth(n)=86 : mapHeight(n)=71
mapRoute(n,1)=4 : mapRoute(n,2)=5 : mapRoute(n,3)=5 : mapRoute(n,4)=9
mapRoute(n,5)=14 : mapRoute(n,6)=7 : mapRoute(n,7)=7 : mapRoute(n,8)=3
mapArchitect(n)=1 : mapSky(n)=2 : mapClimate(n)=2
mapUnit(n)=3 : mapRace(n)=0
;9. israel
n=9 : mapName$(n)="The Middle East"
mapX(n)=92 : mapY(n)=-56
mapWidth(n)=155 : mapHeight(n)=126
mapRoute(n,1)=5 : mapRoute(n,2)=5 : mapRoute(n,3)=10 : mapRoute(n,4)=15
mapRoute(n,5)=14 : mapRoute(n,6)=14 : mapRoute(n,7)=8 : mapRoute(n,8)=8
mapArchitect(n)=3 : mapSky(n)=4 : mapClimate(n)=4
mapUnit(n)=5 : mapRace(n)=1
;10. china
n=10 : mapName$(n)="China"
mapX(n)=220 : mapY(n)=-68
mapWidth(n)=157 : mapHeight(n)=115
mapRoute(n,1)=21 : mapRoute(n,2)=21 : mapRoute(n,3)=11 : mapRoute(n,4)=19
mapRoute(n,5)=15 : mapRoute(n,6)=15 : mapRoute(n,7)=9 : mapRoute(n,8)=5
mapArchitect(n)=2 : mapSky(n)=4 : mapClimate(n)=3
mapUnit(n)=1 : mapRace(n)=1
;11. japan
n=11 : mapName$(n)="Japan"
mapX(n)=313 : mapY(n)=-79
mapWidth(n)=28 : mapHeight(n)=52
mapRoute(n,1)=21 : mapRoute(n,2)=0 : mapRoute(n,3)=0 : mapRoute(n,4)=0
mapRoute(n,5)=19 : mapRoute(n,6)=10 : mapRoute(n,7)=10 : mapRoute(n,8)=21
mapArchitect(n)=2 : mapSky(n)=3 : mapClimate(n)=3
mapUnit(n)=1 : mapRace(n)=1
;12. mexico
n=12 : mapName$(n)="Mexico"
mapX(n)=-300 : mapY(n)=-26
mapWidth(n)=147 : mapHeight(n)=86
mapRoute(n,1)=6 : mapRoute(n,2)=0 : mapRoute(n,3)=0 : mapRoute(n,4)=17
mapRoute(n,5)=16 : mapRoute(n,6)=0 : mapRoute(n,7)=0 : mapRoute(n,8)=0
mapArchitect(n)=4 : mapSky(n)=4 : mapClimate(n)=3
mapUnit(n)=6 : mapRace(n)=1
;13. nigeria
n=13 : mapName$(n)="Nigeria"
mapX(n)=-58 : mapY(n)=-17
mapWidth(n)=102 : mapHeight(n)=109
mapRoute(n,1)=7 : mapRoute(n,2)=7 : mapRoute(n,3)=14 : mapRoute(n,4)=18
mapRoute(n,5)=18 : mapRoute(n,6)=0 : mapRoute(n,7)=0 : mapRoute(n,8)=0
mapArchitect(n)=4 : mapSky(n)=4 : mapClimate(n)=3
mapUnit(n)=7 : mapRace(n)=2
;14. egypt
n=14 : mapName$(n)="Egypt"
mapX(n)=32 : mapY(n)=-6
mapWidth(n)=125 : mapHeight(n)=106
mapRoute(n,1)=8 : mapRoute(n,2)=9 : mapRoute(n,3)=9 : mapRoute(n,4)=0
mapRoute(n,5)=18 : mapRoute(n,6)=0 : mapRoute(n,7)=13 : mapRoute(n,8)=7
mapArchitect(n)=3 : mapSky(n)=4 : mapClimate(n)=4
mapUnit(n)=4 : mapRace(n)=1
;15. india
n=15 : mapName$(n)="India"
mapX(n)=195 : mapY(n)=-21
mapWidth(n)=139 : mapHeight(n)=94
mapRoute(n,1)=10 : mapRoute(n,2)=10 : mapRoute(n,3)=19 : mapRoute(n,4)=19
mapRoute(n,5)=19 : mapRoute(n,6)=0 : mapRoute(n,7)=9 : mapRoute(n,8)=9
mapArchitect(n)=3 : mapSky(n)=4 : mapClimate(n)=4
mapUnit(n)=5 : mapRace(n)=1
;16. argentina
n=16 : mapName$(n)="Argentina"
mapX(n)=-248 : mapY(n)=117
mapWidth(n)=99 : mapHeight(n)=176
mapRoute(n,1)=12 : mapRoute(n,2)=17 : mapRoute(n,3)=17 : mapRoute(n,4)=0
mapRoute(n,5)=0 : mapRoute(n,6)=0 : mapRoute(n,7)=0 : mapRoute(n,8)=0
mapArchitect(n)=4 : mapSky(n)=3 : mapClimate(n)=4
mapUnit(n)=6 : mapRace(n)=1
;17. brazil
n=17 : mapName$(n)="Brazil"
mapX(n)=-220 : mapY(n)=71
mapWidth(n)=134 : mapHeight(n)=148
mapRoute(n,1)=12 : mapRoute(n,2)=0 : mapRoute(n,3)=0 : mapRoute(n,4)=0
mapRoute(n,5)=16 : mapRoute(n,6)=16 : mapRoute(n,7)=16 : mapRoute(n,8)=12
mapArchitect(n)=4 : mapSky(n)=3 : mapClimate(n)=3
mapUnit(n)=7 : mapRace(n)=2
;18. south africa
n=18 : mapName$(n)="South Africa"
mapX(n)=30 : mapY(n)=83
mapWidth(n)=126 : mapHeight(n)=120
mapRoute(n,1)=14 : mapRoute(n,2)=14 : mapRoute(n,3)=0 : mapRoute(n,4)=0
mapRoute(n,5)=0 : mapRoute(n,6)=0 : mapRoute(n,7)=0 : mapRoute(n,8)=13
mapArchitect(n)=4 : mapSky(n)=4 : mapClimate(n)=3
mapUnit(n)=7 : mapRace(n)=2
;19. indonesia
n=19 : mapName$(n)="Indonesia"
mapX(n)=303 : mapY(n)=32
mapWidth(n)=185 : mapHeight(n)=100
mapRoute(n,1)=11 : mapRoute(n,2)=0 : mapRoute(n,3)=0 : mapRoute(n,4)=0
mapRoute(n,5)=20 : mapRoute(n,6)=0 : mapRoute(n,7)=15 : mapRoute(n,8)=10
mapArchitect(n)=4 : mapSky(n)=4 : mapClimate(n)=4
mapUnit(n)=7 : mapRace(n)=1
;20. australia
n=20 : mapName$(n)="Australia"
mapX(n)=329 : mapY(n)=147
mapWidth(n)=118 : mapHeight(n)=115
mapRoute(n,1)=19 : mapRoute(n,2)=19 : mapRoute(n,3)=0 : mapRoute(n,4)=0
mapRoute(n,5)=0 : mapRoute(n,6)=0 : mapRoute(n,7)=0 : mapRoute(n,8)=19
mapArchitect(n)=4 : mapSky(n)=3 : mapClimate(n)=3
mapUnit(n)=7 : mapRace(n)=1
;21. eastern russia
n=21 : mapName$(n)="Eastern Russia"
mapX(n)=249 : mapY(n)=-139
mapWidth(n)=170 : mapHeight(n)=100
mapRoute(n,1)=0 : mapRoute(n,2)=0 : mapRoute(n,3)=11 : mapRoute(n,4)=11
mapRoute(n,5)=10 : mapRoute(n,6)=10 : mapRoute(n,7)=5 : mapRoute(n,8)=0
mapArchitect(n)=1 : mapSky(n)=4 : mapClimate(n)=1
mapUnit(n)=9 : mapRace(n)=0

;///////////////////////////////////////////////////////
;----------------------- SOUND -------------------------
;///////////////////////////////////////////////////////
.Sound
;music & atmosphere
Global chTheme,chAtmos
Global sTheme=LoadSound("Sound/Theme.wav")
Global sAtmos=Load3DSound("Sound/Ambience.wav")
;Dim sJingle(2),sReaction(2)
;For count=1 To 2
 ;sJingle(count)=Load3DSound("Sound/Jingle0"+count+".wav")
 ;sReaction(count)=Load3DSound("Sound/Reaction0"+count+".wav")
;Next
Global sCheer=Load3DSound("Sound/Cheer.wav")
Global sVictory=Load3DSound("Sound/Victory.wav")
;menu effects
Global sMenuBrowse=LoadSound("Sound/Browse.wav")
Global sMenuSelect=LoadSound("Sound/Select.wav")
Global sMenuGo=LoadSound("Sound/Confirm.wav")
Global sMenuBack=LoadSound("Sound/Cancel.wav")
Global sVoid=LoadSound("Sound/Void.wav")
Global sTrash=LoadSound("Sound/Trash.wav")
Global sCamera=LoadSound("Sound/Camera.wav")
Global sMarch=LoadSound("Sound/March.wav")
Global sShuttle=LoadSound("Sound/Shuttle.wav")
;movements
Global sFall=Load3DSound("Sound/Movement/Fall.wav")
Global sThud=Load3DSound("Sound/Movement/Thud.wav")
Dim sShuffle(3)
For count=1 To 3
 sShuffle(count)=Load3DSound("Sound/Movement/Shuffle0"+count+".wav")
Next
Dim sStep(6)
For count=1 To 4
 sStep(count)=Load3DSound("Sound/Movement/Step0"+count+".wav")
Next
Dim sSplash(2) 
For count=1 To 2
 sSplash(count)=Load3DSound("Sound/Movement/Splash0"+count+".wav")
Next
;impacts
Global sSwing=Load3DSound("Sound/Movement/Swing.wav")
Global sBleed=Load3DSound("Sound/Weapons/Bleed.wav")
Dim sImpact(6)
For count=1 To 6
 sImpact(count)=Load3DSound("Sound/Movement/Impact0"+count+".wav")
Next
;pain
Global sChoke=Load3DSound("Sound/Pain/Choke.wav")
Dim sPain(10)
For count=1 To 8
 sPain(count)=Load3DSound("Sound/Pain/Pain0"+count+".wav")
Next
Dim sAgony(5)
For count=1 To 3
 sAgony(count)=Load3DSound("Sound/Pain/Agony0"+count+".wav")
Next
Dim sDeath(5)
For count=1 To 4
 sDeath(count)=Load3DSound("Sound/Pain/Death0"+count+".wav")
Next
;weapons
Global sGeneric=Load3DSound("Sound/Weapons/Generic.wav")
Global sBlade=Load3DSound("Sound/Weapons/Blade.wav")
Global sMetal=Load3DSound("Sound/Weapons/Metal.wav")
Global sWood=Load3DSound("Sound/Weapons/Wood.wav")
Global sCane=Load3DSound("Sound/Weapons/Cane.wav")
Global sString=Load3DSound("Sound/Weapons/String.wav")
Global sArrow=Load3DSound("Sound/Weapons/Arrow.wav")
Global sRock=Load3DSound("Sound/Weapons/Rock.wav")
Global sAxe=Load3DSound("Sound/Weapons/Axe.wav")
;technology
Dim sShot(5)
For count=1 To 2
 sShot(count)=Load3DSound("Sound/Weapons/Shot0"+count+".wav")
Next
Dim sRicochet(5)
For count=1 To 3
 sRicochet(count)=Load3DSound("Sound/Weapons/Ricochet0"+count+".wav")
Next
Global sReload=Load3DSound("Sound/Weapons/Reload.wav")
Global sGun=Load3DSound("Sound/Weapons/Gun.wav")
Global sMine=Load3DSound("Sound/Weapons/Mine.wav")
Global sExplosion=Load3DSound("Sound/Weapons/Explosion.wav")
Global sBlaze=Load3DSound("Sound/Weapons/Blaze.wav")
Global sLaser=Load3DSound("Sound/Weapons/Laser.wav")

;//////////////////////////////////////////////////////
;-------------------- PLAYERS -------------------------
;//////////////////////////////////////////////////////
.Players
Global no_plays,no_barbs
Dim p(optPlayLim)
Dim pPivot(optPlayLim)
Dim pFoc(optPlayLim)
Dim pWeapFoc(optPlayLim)
Dim pX#(optPlayLim)
Dim pY#(optPlayLim)
Dim pZ#(optPlayLim)
Dim pOldX#(optPlayLim)
Dim pOldY#(optPlayLim)
Dim pOldZ#(optPlayLim)
Dim pA#(optPlayLim)
Dim pTA#(optPlayLim)
Dim pOrientation#(optPlayLim)
;physics
Dim pGround#(optPlayLim)
Dim pHurtA#(optPlayLim)
Dim pStagger#(optPlayLim)
Dim pSpeed#(optPlayLim)
Dim pGravity#(optPlayLim)
Dim pCharge#(optPlayLim)
;status
Dim pTeam(optPlayLim)
Dim pState(optPlayLim)
Dim pSting(optPlayLim)
Dim pMultiSting(optPlayLim,optPlayLim)
Dim pHealth(optPlayLim)
Dim pHealthLimit(optPlayLim)
Dim pOldHealth(optPlayLim)
Dim pInjured(optPlayLim)
Dim pDazed(optPlayLim)
Dim pHP(optPlayLim)
Dim pDoctor(optPlayLim)
Dim pDT(optPlayLim)
Dim pDeadTim(optPlayLim)
Dim pHidden(optPlayLim)
Dim pWeapon(optPlayLim)
Dim pShield(optPlayLim)
Dim pWeaponTim(optPlayLim,optWeapLim)
Dim pTech(optPlayLim,30)
;triggers
Dim pControl(optPlayLim)
Dim cUp(optPlayLim)
Dim cDown(optPlayLim)
Dim cLeft(optPlayLim)
Dim cRight(optPlayLim)
Dim cUpTim(optPlayLim)
Dim cDownTim(optPlayLim)
Dim cLeftTim(optPlayLim)
Dim cRightTim(optPlayLim)
Dim cAttack(optPlayLim)
Dim cDefend(optPlayLim)
Dim cThrow(optPlayLim)
Dim cPickUp(optPlayLim)
Dim cChange(optPlayLim)
Dim cTactic(optPlayLim)
Dim pFireTim(optPlayLim)
;AI
Dim pAgenda(optPlayLim)
Dim pOldAgenda(optPlayLim)
Dim pTarget(optPlayLim)
Dim pTX#(optPlayLim)
Dim pTZ#(optPlayLim)
Dim pSubX#(optPlayLim)
Dim pSubZ#(optPlayLim)
Dim pActX#(optPlayLim)
Dim pActZ#(optPlayLim)
Dim pFollow(optPlayLim)
Dim pNowhere(optPlayLim)
Dim pRelocate(optPlayLim)
Dim pSatisfied(optPlayLim)
Dim pTacticTim(optPlayLim,4) ;1=attack, 2=defend, 3=follow, 4=tool-up
;animation
Dim pSeq(optPlayLim,620)
Dim pAnim(optPlayLim)
Dim pOldAnim(optPlayLim)
Dim pAnimTim(optPlayLim)
Dim pAnimSpeed#(optPlayLim)
Dim pStepTim(optPlayLim)
;appearance
Dim pChar(optPlayLim)
Dim pEyes(optPlayLim)
Dim pOldEyes(optPlayLim)
Dim pMouth(optPlayLim)
Dim pSpeaking(optPlayLim)
Dim pShadow(optPlayLim)
Dim pControlTim(optPlayLim)
Dim pTag(2)
Dim pHighlight(2)

;///////////////////////////////////////////////////////
;----------------------- LIMBS -------------------------
;///////////////////////////////////////////////////////
.Limbs
;status
Dim pLimb(optPlayLim,40)
Dim pScar(optPlayLim,40)
Dim pOldScar(optPlayLim,40)
;heirarchy
Dim limbPrecede(40)
Dim limbSource(40)
;left arm
limbPrecede(4)=5 : limbSource(4)=3 ;left bicep
limbPrecede(5)=6 : limbSource(5)=4 ;left arm
limbPrecede(6)=0 : limbSource(6)=5 ;left hand
limbPrecede(7)=8 : limbSource(7)=6 ;left thumb01
limbPrecede(8)=0 : limbSource(8)=7 ;left thumb02
limbPrecede(9)=10 : limbSource(9)=6 ;left finger01
limbPrecede(10)=0 : limbSource(10)=9 ;left finger02
limbPrecede(11)=12 : limbSource(11)=6 ;left finger03
limbPrecede(12)=0 : limbSource(12)=11 ;left finger04
limbPrecede(13)=14 : limbSource(13)=6 ;left finger05
limbPrecede(14)=0 : limbSource(14)=13 ;left finger06
limbPrecede(15)=16 : limbSource(15)=6 ;left finger07
limbPrecede(16)=0 : limbSource(16)=15 ;left finger08
;right arm
limbPrecede(17)=18 : limbSource(17)=3 ;right bicep
limbPrecede(18)=19 : limbSource(18)=17 ;right arm
limbPrecede(19)=0 : limbSource(19)=18 ;right hand
limbPrecede(20)=21 : limbSource(20)=19 ;right thumb01
limbPrecede(21)=0 : limbSource(21)=20 ;right thumb02
limbPrecede(22)=23 : limbSource(22)=19 ;right finger01
limbPrecede(23)=0 : limbSource(23)=22 ;right finger02
limbPrecede(24)=25 : limbSource(24)=19 ;right finger03
limbPrecede(25)=0 : limbSource(25)=24 ;right finger04
limbPrecede(26)=27 : limbSource(26)=19 ;right finger05
limbPrecede(27)=0 : limbSource(27)=26 ;right finger06
limbPrecede(28)=29 : limbSource(28)=19 ;right finger07
limbPrecede(29)=0 : limbSource(29)=28 ;right finger08
;legs
limbPrecede(31)=32 : limbSource(31)=30 ;left thigh
limbPrecede(32)=33 : limbSource(32)=31 ;left leg
limbPrecede(33)=0 : limbSource(33)=32 ;left foot
limbPrecede(34)=35 : limbSource(34)=30 ;right thigh
limbPrecede(35)=36 : limbSource(35)=34 ;right leg
limbPrecede(36)=0 : limbSource(36)=35 ;right foot
;additional
limbPrecede(37)=0 : limbSource(37)=1 ;left ear
limbPrecede(38)=0 : limbSource(38)=1 ;right ear

;///////////////////////////////////////////////////////
;--------------------- CHARACTERS ----------------------
;///////////////////////////////////////////////////////
.Characters
Global no_chars
;appearance
Dim charType(optCharLim)
Dim charHeight(optCharLim)
Dim charHelmet(optCharLim)
Dim charHairStyle(optCharLim)
Dim charHair(optCharLim)
Dim charFace(optCharLim)
;status
Dim charDead(optCharLim)
Dim charLimb(optCharLim,40)
Dim charSpeed#(optCharLim)
Dim charWeapon(optCharLim)
Dim charShield(optCharLim)
;unit traits
Dim unitModel$(30)
Dim unitPlural$(30)
Dim unitHealth(30) ;-1=low, 0=standard, 1=high
Dim unitSpeed(30) ;0=random, 1=slow, 2=average, 3=fast
Dim unitRace(30)
Dim unitWeapon(30)
Dim unitShield(30)
;ancients
unitPlural$(0)="None"
unitPlural$(20)="Random Ancients"
n=1 : unitModel$(n)="Samurai" : unitPlural$(n)="Samurai"
unitHealth(n)=0 : unitSpeed(n)=2 : unitRace(n)=1
unitWeapon(n)=7 : unitShield(n)=17
n=2 : unitModel$(n)="Knight" : unitPlural$(n)="Knights"
unitHealth(n)=1 : unitSpeed(n)=1 : unitRace(n)=0
unitWeapon(n)=8 : unitShield(n)=19
n=3 : unitModel$(n)="Roman" : unitPlural$(n)="Romans"
unitHealth(n)=0 : unitSpeed(n)=2 : unitRace(n)=0
unitWeapon(n)=4 : unitShield(n)=20
n=4 : unitModel$(n)="Egyptian" : unitPlural$(n)="Egyptians"
unitHealth(n)=0 : unitSpeed(n)=2 : unitRace(n)=1
unitWeapon(n)=6 : unitShield(n)=20
n=5 : unitModel$(n)="Persian" : unitPlural$(n)="Persians"
unitHealth(n)=1 : unitSpeed(n)=1 : unitRace(n)=1
unitWeapon(n)=6 : unitShield(n)=20
n=6 : unitModel$(n)="Native" : unitPlural$(n)="Natives"
unitHealth(n)=-1 : unitSpeed(n)=3 : unitRace(n)=1
unitWeapon(n)=13 : unitShield(n)=18
n=7 : unitModel$(n)="Zulu" : unitPlural$(n)="Zulus"
unitHealth(n)=-1 : unitSpeed(n)=3 : unitRace(n)=2
unitWeapon(n)=4 : unitShield(n)=18
n=8 : unitModel$(n)="Viking" : unitPlural$(n)="Vikings"
unitHealth(n)=0 : unitSpeed(n)=2 : unitRace(n)=0
unitWeapon(n)=11 : unitShield(n)=19
n=9 : unitModel$(n)="Barbarian" : unitPlural$(n)="Barbarians"
unitHealth(n)=1 : unitSpeed(n)=1 : unitRace(n)=0
unitWeapon(n)=2 : unitShield(n)=17
;military
unitPlural$(21)="Random Military"
n=10 : unitModel$(n)="Trooper" : unitPlural$(n)="Troopers"
unitHealth(n)=0 : unitSpeed(n)=2 : unitRace(n)=0
unitWeapon(n)=15 : unitShield(n)=0
n=11 : unitModel$(n)="Armour" : unitPlural$(n)="Heavy Troopers"
unitHealth(n)=1 : unitSpeed(n)=1 : unitRace(n)=0
unitWeapon(n)=15 : unitShield(n)=0
n=12 : unitModel$(n)="Special" : unitPlural$(n)="Special Forces"
unitHealth(n)=1 : unitSpeed(n)=3 : unitRace(n)=0
unitWeapon(n)=14 : unitShield(n)=0
n=13 : unitModel$(n)="Knife" : unitPlural$(n)="Knifemen"
unitHealth(n)=-1 : unitSpeed(n)=3 : unitRace(n)=0
unitWeapon(n)=5 : unitShield(n)=0
n=14 : unitModel$(n)="Muscle" : unitPlural$(n)="Musclemen"
unitHealth(n)=1 : unitSpeed(n)=1 : unitRace(n)=0
unitWeapon(n)=16 : unitShield(n)=0
n=15 : unitModel$(n)="Officer" : unitPlural$(n)="Officers"
unitHealth(n)=-1 : unitSpeed(n)=2 : unitRace(n)=0
unitWeapon(n)=14 : unitShield(n)=0

;///////////////////////////////////////////////////////
;--------------------- GRAPHICS ------------------------
;///////////////////////////////////////////////////////
.Images
;count contour maps
Global no_maps=0
folder=ReadDir(CurrentDir$()+"World/Maps/")
 Repeat
  file$=NextFile$(folder)
  namer$=Upper$(Left$(file$,3))
  If FileType(CurrentDir$()+"World/Maps/"+file$)=1 And namer$="MAP" Then no_maps=no_maps+1
 Until file$=""
CloseDir(folder)
;count terrain textures
Global no_terrains=0
folder=ReadDir(CurrentDir$()+"World/Terrain/")
 Repeat
  file$=NextFile$(folder)
  namer$=Upper$(Left$(file$,7))
  If FileType(CurrentDir$()+"World/Terrain/"+file$)=1 And namer$="TERRAIN" Then no_terrains=no_terrains+1
 Until file$=""
CloseDir(folder)
;variables
Dim font(10)
Dim fontTimes(10)
Dim gLogo(3)
Dim gMenu(4)
Dim gArea(30,2,2)
Dim gMapPreview(no_maps)
Dim gTerrainPreview(no_terrains)
Global gTile,gMDickie,gOutro
Global gIcon,gCursor
Global gCamera,gSpeed
Global gSea,gMap,gBlackout
;LOADING PROCESS
Function LoadImages()
 ;default fonts
 font(0)=LoadFont("Verdana",12,0,0,0)
 font(1)=LoadFont("Verdana",15,1,0,0)
 font(2)=LoadFont("Verdana",20,0,0,0)
 font(3)=LoadFont("Verdana",28,0,0,0)
 font(4)=LoadFont("Verdana",36,0,0,0)
 font(5)=LoadFont("Verdana",36,0,1,0)
 font(6)=LoadFont("Verdana",48,0,0,0)
 ;times fonts
 fontTimes(0)=LoadFont("Times New Roman",15,0,0,0)
 fontTimes(1)=LoadFont("Times New Roman",20,1,0,0)
 fontTimes(2)=LoadFont("Times New Roman",20,1,1,0)
 fontTimes(3)=LoadFont("Times New Roman",36,1,0,0) 
 ;game logos
 gTile=LoadImage("Graphics/Tile.JPG")
 For count=1 To 3
  gLogo(count)=LoadImage("Graphics/Logo0"+count+".png")
  MaskImage gLogo(count),255,0,255
 Next
 gMDickie=LoadImage("Graphics/MDickie.png")
 MaskImage gMDickie,255,0,255
 gOutro=LoadImage("Graphics/Outro.png")
 MaskImage gOutro,255,0,255
 ;menu boxes
 For count=1 To 4
  gMenu(count)=LoadImage("Graphics/Menu0"+count+".png")
  MaskImage gMenu(count),255,0,255
 Next
 ;menu icons
 Loader("Please Wait","Loading Images")
 gIcon=LoadImage("Graphics/Icon.png") 
 MaskImage gIcon,255,0,255
 gCursor=LoadImage("Graphics/Cursor.png")
 MaskImage gCursor,255,0,255
 ;in-game icons
 gCamera=LoadImage("Graphics/Camera.png") 
 MaskImage gCamera,255,0,255
 gSpeed=LoadImage("Graphics/Speed.png")
 MaskImage gSpeed,255,0,255
 ;map segments
 gSea=LoadImage("Graphics/Map/Sea.JPG")
 MaskImage gSea,255,0,255
 gMap=LoadImage("Graphics/Map/Map.png")
 MaskImage gMap,255,0,255
 gBlackout=LoadImage("Graphics/Blackout.png")
 MaskImage gBlackout,255,0,255
 For area=1 To 21
  For count=1 To 2
   gArea(area,1,count)=LoadImage("Graphics/Map/Area"+Dig$(area,10)+"/Past0"+count+".png")
   MaskImage gArea(area,1,count),255,0,255
   gArea(area,2,count)=LoadImage("Graphics/Map/Area"+Dig$(area,10)+"/Future0"+count+".png")
   MaskImage gArea(area,2,count),255,0,255
  Next
 Next
 ;map previews
 For count=1 To no_maps
  Loader("Please Wait","Loading Map "+Dig$(count,10)+" of "+no_maps)
  gMapPreview(count)=LoadImage("World/Maps/Map"+Dig$(count,10)+".JPG")
  ResizeImage gMapPreview(count),128,128
  MaskImage gMapPreview(count),255,0,255
 Next
 ;terrain previews
 For count=1 To no_terrains
  Loader("Please Wait","Loading Terrain "+Dig$(count,10)+" of "+no_terrains)
  gTerrainPreview(count)=LoadImage("World/Terrain/Terrain"+Dig$(count,10)+".JPG")
  ResizeImage gTerrainPreview(count),128,128
  MaskImage gTerrainPreview(count),255,0,255
 Next
End Function

;///////////////////////////////////////////////////////
;--------------------- TEXTURES ------------------------
;///////////////////////////////////////////////////////
.Textures
;count hair textures
Global no_hairs=0
folder=ReadDir(CurrentDir$()+"Characters/Hair/")
 Repeat
  file$=NextFile$(folder)
  namer$=Upper$(Left$(file$,4))
  If FileType(CurrentDir$()+"Characters/Hair/"+file$)=1 And namer$="HAIR" Then no_hairs=no_hairs+1
 Until file$=""
CloseDir(folder)
;count face textures
Global no_faces=0
folder=ReadDir(CurrentDir$()+"Characters/Faces/")
 Repeat
  file$=NextFile$(folder)
  namer$=Upper$(Left$(file$,4))
  If FileType(CurrentDir$()+"Characters/Faces/"+file$)=1 And namer$="FACE" Then no_faces=no_faces+1
 Until file$=""
CloseDir(folder)
;world variables
Global tTerrain,tSurface
Global tWater
Dim tControl(2),tHighlight(2)
;weapon variables
Dim tShield(5)
Global tMachine,tPistol,tTNT
Global tSamurai,tSword,tDagger
Global tSpear,tHammer,tAxe
Global tCane,tClub,tRock,tMace
;character variables
Global tShaved,tEars,tSeverEars
Dim tEyes(3)
Dim tMouth(5)
Dim tHair(20)
Dim tFace(100)
Dim tBodyShade(20,2)
Dim tArmShade(20,2)
Dim tLegShade(20,2)
Dim tFaceScar(5)
Dim tBodyScar(5)
Dim tArmScar(5)
Dim tLegScar(5)
Dim tSeverBody(3)
Dim tSeverArm(3)
Dim tSeverLegs(3)
;LOADING PROCESS
Function LoadTextures()
 ;tags
 Loader("Please Wait","Loading Textures")
 For count=1 To 2
  tControl(count)=LoadTexture("World/Sprites/Control0"+count+".png",12)
  tHighlight(count)=LoadTexture("World/Sprites/Highlight0"+count+".png",12)
 Next
 ;world
 tSurface=LoadTexture("World/Terrain/Surface.JPG")
 tWater=LoadTexture("World/Water/Water.JPG")
 ;weapons
 For count=1 To 4
  tShield(count)=LoadTexture("Weapons/Textures/Shield0"+count+".JPG")
 Next
 tSamurai=LoadTexture("Weapons/Textures/Samurai.JPG")
 tSword=LoadTexture("Weapons/Textures/Sword.JPG")
 tDagger=LoadTexture("Weapons/Textures/Dagger.JPG")
 tSpear=LoadTexture("Weapons/Textures/Spear.JPG")
 tHammer=LoadTexture("Weapons/Textures/Hammer.JPG")
 tAxe=LoadTexture("Weapons/Textures/Axe.JPG")
 tCane=LoadTexture("Weapons/Textures/Cane.JPG")
 tClub=LoadTexture("Weapons/Textures/Club.JPG")
 tRock=LoadTexture("Weapons/Textures/Rock.JPG")
 tMace=LoadTexture("Weapons/Textures/Mace.JPG") 
 tTNT=LoadTexture("Weapons/Textures/TNT.JPG") 
 tMachine=LoadTexture("Weapons/Textures/Machine.png",4)
 tPistol=LoadTexture("Weapons/Textures/Pistol.png",4)
 ;facial expressions
 Loader("Please Wait","Loading Expressions")
 tEars=LoadTexture("Characters/Expressions/Ears.JPG")
 For count=1 To 3
  tEyes(count)=LoadTexture("Characters/Expressions/Eyes0"+count+".JPG")
 Next
 For count=0 To 5
  tMouth(count)=LoadTexture("Characters/Expressions/Mouth0"+count+".JPG")
 Next
 ;facial variations
 tShaved=LoadTexture("Characters/Hair/Shaved.JPG")
 For count=1 To no_hairs
  tHair(count)=LoadTexture("Characters/Hair/Hair"+Dig$(count,10)+".png",4)
 Next
 For count=1 To no_faces
  Loader("Please Wait","Loading Face "+Dig$(count,10)+" of "+no_faces)
  tFace(count)=LoadTexture("Characters/Faces/Face"+Dig$(count,10)+".JPG")
 Next
 ;racial shading
 Loader("Please Wait","Loading Races")
 For unit=1 To 20
  For count=1 To 2
   tBodyShade(unit,count)=LoadTexture("Characters/Units/"+unitModel$(unit)+"/Shading/Body0"+count+".png")
   tArmShade(unit,count)=LoadTexture("Characters/Units/"+unitModel$(unit)+"/Shading/Arm0"+count+".png")
   tLegShade(unit,count)=LoadTexture("Characters/Units/"+unitModel$(unit)+"/Shading/Legs0"+count+".png")
  Next
 Next
 ;scarring
 Loader("Please Wait","Loading Scars")
 For count=0 To 5
  tFaceScar(count)=LoadTexture("Characters/Scarring/Face"+Dig$(count,10)+".JPG") 
 Next
 For count=0 To 4
  tBodyScar(count)=LoadTexture("Characters/Scarring/Body"+Dig$(count,10)+".JPG") 
 Next
 For count=0 To 4
  tArmScar(count)=LoadTexture("Characters/Scarring/Arm"+Dig$(count,10)+".JPG") 
 Next
 For count=0 To 4
  tLegScar(count)=LoadTexture("Characters/Scarring/Legs"+Dig$(count,10)+".JPG") 
 Next
 ;wounds
 tSeverEars=LoadTexture("Characters/Scarring/Wounds/Ears.JPG")
 For count=1 To 3
  tSeverBody(count)=LoadTexture("Characters/Scarring/Wounds/Body"+Dig$(count,10)+".JPG") 
 Next 
 For count=1 To 3
  tSeverArm(count)=LoadTexture("Characters/Scarring/Wounds/Arm"+Dig$(count,10)+".JPG") 
 Next   
 For count=1 To 3
  tSeverLegs(count)=LoadTexture("Characters/Scarring/Wounds/Legs"+Dig$(count,10)+".JPG") 
 Next   
End Function

;///////////////////////////////////////////////////////
;--------------------- WEAPONS -------------------------
;///////////////////////////////////////////////////////
.Weapons
Global no_weaps=20,weapList=20
;state
Dim weap(optWeapLim)
Dim weapType(optWeapLim)
Dim weapColour(optWeapLim)
Dim weapCarrier(optWeapLim)
Dim weapSting(optWeapLim,optPlayLim)
Dim weapClip(optWeapLim)
Dim weapAmmo(optWeapLim)
Dim weapMineTim(optWeapLim)
Dim weapScar(optWeapLim)
Dim weapOldScar(optWeapLim)
Dim weapState(optWeapLim)
;physics
Dim weapWall(optWeapLim)
Dim weapGround(optWeapLim)
Dim weapX#(optWeapLim)
Dim weapY#(optWeapLim)
Dim weapZ#(optWeapLim)
Dim weapOldX#(optWeapLim)
Dim weapOldY#(optWeapLim)
Dim weapOldZ#(optWeapLim)
Dim weapA#(optWeapLim)
Dim weapFlight#(optWeapLim)
Dim weapFlightA#(optWeapLim)
Dim weapGravity#(optWeapLim)
Dim weapBounce#(optWeapLim)
;type
Dim weapName$(weapList)
Dim weapFile$(weapList)
Dim weapSound(weapList)
Dim weapTex(weapList)
Dim weapSize#(weapList)
Dim weapWeight#(weapList)
Dim weapRange#(weapList)
Dim weapDamage(weapList)
Dim weapShiny#(weapList)
Dim weapStyle(weapList) ;0=hand, 1=sword, 2=shield, 3=pistol, 4=rifle, 5=bow, 6=TNT, 7=stab
Dim weapTech(weapList)
;DATA
Function LoadWeaponData()
 ;rock
 n=1 : weapName$(n)="Rock" : weapFile$(n)="Rock"
 weapSound(n)=sRock : weapTex(n)=tRock : weapShiny#(n)=0
 weapSize#(n)=5 : weapWeight#(n)=0.4
 weapRange#(n)=6 : weapDamage(n)=4
 weapStyle(n)=0 : weapTech(n)=0
 ;wooden club
 n=2 : weapName$(n)="Club" : weapFile$(n)="Club"
 weapSound(n)=sWood : weapTex(n)=tClub : weapShiny#(n)=0
 weapSize#(n)=8 : weapWeight#(n)=0.3
 weapRange#(n)=8 : weapDamage(n)=3
 weapStyle(n)=1 : weapTech(n)=0
 ;cane
 n=3 : weapName$(n)="Cane" : weapFile$(n)="Cane"
 weapSound(n)=sCane : weapTex(n)=tCane : weapShiny#(n)=0
 weapSize#(n)=10 : weapWeight#(n)=0.25
 weapRange#(n)=8 : weapDamage(n)=2
 weapStyle(n)=1 : weapTech(n)=-1
 ;spear
 n=4 : weapName$(n)="Spear" : weapFile$(n)="Spear"
 weapSound(n)=sCane : weapTex(n)=tSpear : weapShiny#(n)=0.25
 weapSize#(n)=12 : weapWeight#(n)=0.25
 weapRange#(n)=9 : weapDamage(n)=3
 weapStyle(n)=7 : weapTech(n)=-1
 ;dagger
 n=5 : weapName$(n)="Dagger" : weapFile$(n)="Dagger"
 weapSound(n)=sBlade : weapTex(n)=tDagger : weapShiny#(n)=1
 weapSize#(n)=6 : weapWeight#(n)=0.25
 weapRange#(n)=6 : weapDamage(n)=3
 weapStyle(n)=7 : weapTech(n)=0
 ;cutlas
 n=6 : weapName$(n)="Cutlas" : weapFile$(n)="Cutlas"
 weapSound(n)=sBlade : weapTex(n)=tSword : weapShiny#(n)=1
 weapSize#(n)=8 : weapWeight#(n)=0.35
 weapRange#(n)=8 : weapDamage(n)=5
 weapStyle(n)=1 : weapTech(n)=-1
 ;samurai sword
 n=7 : weapName$(n)="Samurai Sword" : weapFile$(n)="Samurai"
 weapSound(n)=sBlade : weapTex(n)=tSamurai : weapShiny#(n)=1
 weapSize#(n)=8 : weapWeight#(n)=0.3
 weapRange#(n)=10 : weapDamage(n)=4
 weapStyle(n)=1 : weapTech(n)=-1
 ;long sword
 n=8 : weapName$(n)="Long Sword" : weapFile$(n)="Sword"
 weapSound(n)=sBlade : weapTex(n)=tSword : weapShiny#(n)=1
 weapSize#(n)=12 : weapWeight#(n)=0.4
 weapRange#(n)=11 : weapDamage(n)=5
 weapStyle(n)=1 : weapTech(n)=-1
 ;laser sword
 n=9 : weapName$(n)="Laser Sword" : weapFile$(n)="Laser"
 weapSound(n)=sLaser : weapTex(n)=0 : weapShiny#(n)=1.0
 weapSize#(n)=9 : weapWeight#(n)=0.3
 weapRange#(n)=9 : weapDamage(n)=5
 weapStyle(n)=1 : weapTech(n)=1
 ;mace
 n=10 : weapName$(n)="Mace" : weapFile$(n)="Mace"
 weapSound(n)=sAxe : weapTex(n)=tMace : weapShiny#(n)=0.5
 weapSize#(n)=8 : weapWeight#(n)=0.4
 weapRange#(n)=8 : weapDamage(n)=5
 weapStyle(n)=1 : weapTech(n)=-1
 ;axe
 n=11 : weapName$(n)="Axe" : weapFile$(n)="Axe"
 weapSound(n)=sAxe : weapTex(n)=tAxe : weapShiny#(n)=0.25
 weapSize#(n)=8 : weapWeight#(n)=0.4
 weapRange#(n)=8 : weapDamage(n)=5
 weapStyle(n)=1 : weapTech(n)=-1
 ;hammer
 n=12 : weapName$(n)="Hammer" : weapFile$(n)="Hammer"
 weapSound(n)=sRock : weapTex(n)=tHammer : weapShiny#(n)=0.25
 weapSize#(n)=6 : weapWeight#(n)=0.4
 weapRange#(n)=6 : weapDamage(n)=4
 weapStyle(n)=1 : weapTech(n)=-1
 ;bow
 n=13 : weapName$(n)="Bow & Arrow" : weapFile$(n)="Bow"
 weapSound(n)=sCane : weapTex(n)=0 : weapShiny#(n)=0
 weapSize#(n)=10 : weapWeight#(n)=0.25
 weapRange#(n)=5 : weapDamage(n)=2
 weapStyle(n)=5 : weapTech(n)=-1
 ;pistol
 n=14 : weapName$(n)="Pistol" : weapFile$(n)="Pistol"
 weapSound(n)=sGun : weapTex(n)=tPistol : weapShiny#(n)=0.5
 weapSize#(n)=5 : weapWeight#(n)=0.3
 weapRange#(n)=6 : weapDamage(n)=3
 weapStyle(n)=3 : weapTech(n)=1
 ;machine gun
 n=15 : weapName$(n)="Machine Gun" : weapFile$(n)="Machine"
 weapSound(n)=sGun : weapTex(n)=tMachine : weapShiny#(n)=0.5
 weapSize#(n)=8 : weapWeight#(n)=0.4
 weapRange#(n)=8 : weapDamage(n)=4
 weapStyle(n)=4 : weapTech(n)=1
 ;TNT
 n=16 : weapName$(n)="TNT" : weapFile$(n)="TNT"
 weapSound(n)=sGeneric : weapTex(n)=tTNT : weapShiny#(n)=0
 weapSize#(n)=6 : weapWeight#(n)=0.3
 weapRange#(n)=5 : weapDamage(n)=2
 weapStyle(n)=6 : weapTech(n)=1
 ;wooden shield
 n=17 : weapName$(n)="Wooden Shield" : weapFile$(n)="Shield"
 weapSound(n)=sWood : weapTex(n)=tShield(3) : weapShiny#(n)=0
 weapSize#(n)=8 : weapWeight#(n)=0.3
 weapRange#(n)=5 : weapDamage(n)=3
 weapStyle(n)=2 : weapTech(n)=-1
 ;leather shield
 n=18 : weapName$(n)="Leather Shield" : weapFile$(n)="Shield"
 weapSound(n)=sWood : weapTex(n)=tShield(4) : weapShiny#(n)=0
 weapSize#(n)=8 : weapWeight#(n)=0.3
 weapRange#(n)=5 : weapDamage(n)=3
 weapStyle(n)=2 : weapTech(n)=-1
 ;silver shield
 n=19 : weapName$(n)="Silver Shield" : weapFile$(n)="Shield"
 weapSound(n)=sMetal : weapTex(n)=tShield(1) : weapShiny#(n)=1
 weapSize#(n)=10 : weapWeight#(n)=0.35
 weapRange#(n)=5 : weapDamage(n)=4
 weapStyle(n)=2 : weapTech(n)=-1
 ;golden shield
 n=20 : weapName$(n)="Golden Shield" : weapFile$(n)="Shield"
 weapSound(n)=sMetal : weapTex(n)=tShield(2) : weapShiny#(n)=1
 weapSize#(n)=8 : weapWeight#(n)=0.35
 weapRange#(n)=5 : weapDamage(n)=4
 weapStyle(n)=2 : weapTech(n)=-1
End Function

;///////////////////////////////////////////////////////
;----------------------- WORLD -------------------------
;///////////////////////////////////////////////////////
.World
Global wTerrain,wSky
Global wArchitect,no_structures=8
Global wWater,wWaterFlow#
;camera 
Global camListener,dummy
Global no_cams,camType,camTim
Dim cam(2),camPivot(2)
Dim camFoc(2),camOldFoc(2)
Dim camX#(2),camY#(2),camZ#(2)
Dim camTX#(2),camTY#(2),camTZ#(2)
Dim camOverride(2),camTempX#(2),camTempY#(2),camTempZ#(2)
Dim camPivX#(2),camPivY#(2),camPivZ#(2)
Dim camPivTX#(2),camPivTY#(2),camPivTZ#(2)
Dim camA#(2),camTA#(2)
Global camSpeedX#,camSpeedY#,camSpeedZ#
Global camDiffX#,camDiffY#,camDiffZ#
Global camLead#,camAnchor#,camSpeed
;camera presets
Dim camShortcut(10)
camShortcut(1)=1
camShortcut(2)=2
camShortcut(3)=3
camShortcut(4)=4
camShortcut(5)=5
camShortcut(6)=6
camShortcut(7)=7
camShortcut(8)=8
camShortcut(9)=9
camShortcut(10)=0
;lighting
Global lightPreset,no_lights=13
Global light,lightPivot
Global lightR#=250,lightG#=250,lightB#=250
Global ambR#=250,ambG#=250,ambB#=250
Global atmosR#=250,atmosG#=250,atmosB#=250
Global skyR#=250,skyG#=250,skyB#=250

;////////////////////////////////////////////////////////
;--------------- PARTICLE EFFECTS -----------------------
;////////////////////////////////////////////////////////
.Particles
;particles
Global no_particles=500
Dim part(1000)
Dim partType(1000)
Dim partX#(1000)
Dim partY#(1000)
Dim partZ#(1000)
Dim partA#(1000)
Dim partGravity#(1000)
Dim partFlight#(1000)
Dim partSize#(1000)
Dim partAlpha#(1000)
Dim partFade#(1000)
Dim partTim(1000)
Dim partState(1000)
;explosions
Global no_explodes=20
Dim exType(no_explodes)
Dim exX#(no_explodes)
Dim exY#(no_explodes)
Dim exZ#(no_explodes)
Dim exTim(no_explodes)
Dim exHurt(no_explodes,optPlayLim)
;pools
Global no_pools=50
Dim pool(no_pools)
Dim poolType(no_pools)
Dim poolX#(no_pools)
Dim poolY#(no_pools)
Dim poolZ#(no_pools)
Dim poolA#(no_pools)
Dim poolSize#(no_pools)
Dim poolAlpha#(no_pools)
Dim poolState(no_pools)
;arrows
Global no_arrows=20
Dim arrow(no_arrows)
Dim arrowX#(no_arrows)
Dim arrowY#(no_arrows)
Dim arrowZ#(no_arrows)
Dim arrowOldX#(no_arrows)
Dim arrowOldY#(no_arrows)
Dim arrowOldZ#(no_arrows)
Dim arrowA#(no_arrows)
Dim arrowDip#(no_arrows)
Dim arrowSpin#(no_arrows)
Dim arrowFlight#(no_arrows)
Dim arrowGravity#(no_arrows)
Dim arrowSting(no_arrows,optPlayLim)
Dim arrowVictim(no_arrows)
Dim arrowState(no_arrows)
Dim arrowTim(no_arrows)
;bullets
Global no_bullets=40
Dim bullet(no_bullets)
Dim bulletX#(no_bullets)
Dim bulletY#(no_bullets)
Dim bulletZ#(no_bullets)
Dim bulletXA#(no_bullets)
Dim bulletYA#(no_bullets)
Dim bulletZA#(no_bullets)
Dim bulletState(no_bullets)
Dim bulletTim(no_bullets)