;FEDERATION BOOKER - VALUES

LoadingTab("Loading Data...")
;vvvvvvvv CONSTANTS vvvvvvvvv
Global frate=60,grate=60,timer,go,gotim,paused,expert=0,playing
Global cam#=400,camfoc,cammove,pauseMins,pauseSecs,foccer,legendTim
Global optLight=1,lightOn,lightR#,lightG#,lightB#,lightI#,lightTR#,lightTG#,lightTB#,lightType
Const HeadFlip=52,BodyFlip=98,LegsFlip=35,BloodFlip=26,ItemFlip=4
Global charLimit=95,charWorldLimit=250
;progress
Global filein,fileout,loader,saver,no_chars,completed,playslot,game
Global gamestate=1 ;0=initiating, 1=OK, 2=completed
;OPTIONS
Global optDifficulty=2,optChamps=1,optManagers=1,optInters=2,optSpeed,optLength
Global optCage=0,optCrowd=2,optBlood=1,optMeters=1,optEntrances=1,optFocus,optBrawl
Global optRing=1,optGround=1,optBG=1,optApron=2,optRailings=1,optVideo=2,optSigns=1,optTribute
Global tempRing=1,tempGround=1,tempBG=1,tempApron=2,tempRailings=1,tempVideo=2,tempSigns=1
Global optTagControl=1 ;0=player controls legal man, 1=player controls his one guy
Global optMouse=1,optEntertain=0
;reset options
Global resYear
Global resRosters ;0=Scramble, 1=Restore Originals, 2=Preserve Current
Global resWrestlers ;0=Restore Original, 1=Preserve
Global resHistory ;0=Wipe history, 1=Preserve history
Global resProds ;0=Clear productions, 1=Preserve

;pppppppppppppp FEDERATIONS pppppppppppppppppppppppppppppppppp
.Federations
Global oldWorldChamp,oldInterChamp,oldTagChamp1,oldTagChamp2,champLine,oldBooker
Global fed,segment=0,week=0,month=1,year=2003,onair=0
Global trainfoc,retireAge=35,no_events,ppv
Global negChar,negStage,negContract,negPayoff,negSalary,negVerdict,negBuyout,negWorth,negStance,sued
;0=Deceased
;1=Federation Online
;2=USA
;3=UK
;4=Japan
;5=Hollywood
;6=Schools
Dim fedName$(6)
Dim fedShort$(6)
Dim fedRoster(6,95)
Dim fedSize(6)
Dim fedAvailable(6)
Dim fedPop(6)
Dim fedRep(6)
Dim fedMoney(6)
Dim fedBooker(6)
Dim fedChampWorld(6)
Dim fedChampInter(6)
Dim fedChampTag1(6)
Dim fedChampTag2(6)
Dim fedProd(6,20)
Dim fedProducer(6)
Dim fedGym(6,10)
Dim fedTitleHistEntries(6)
Dim fedTitleHistChar(6,101)
Dim fedTitleHistWeek(6,101)
Dim fedTitleHistMonth(6,101)
Dim fedTitleHistYear(6,101)
Dim fedBusHist(6,50)
;menu identifiers
Global no_feddies
Dim fedBox(7),fedBoxX(7),fedBoxY(7)

;PRODUCTIONS
.Productions
Global produced,halted
Global gProdShade=LoadImage("gfx/produce/shaded.bmp")
MaskImage gProdShade,255,0,255
Global gProdTeam=LoadImage("gfx/produce/team.bmp")
MaskImage gProdTeam,255,0,255
Global gProdGuys=LoadImage("gfx/produce/prodguys.bmp")
MaskImage gProdGuys,255,0,255
Global gNetGuys=LoadImage("gfx/produce/network.bmp")
MaskImage gNetGuys,255,0,255
Dim prodGfx(20)
Dim prodTitle$(20)
Dim prodDesc$(20)
Dim prodTime(20)
Dim prodFee(20)
For count=1 To 20
 prodGfx(count)=LoadImage("gfx/produce/prod"+count+".bmp")
 MaskImage prodGfx(count),255,0,255
Next
;data 1
prodTitle$(1)="EMT's"
prodDesc$(1)="Wrestlers recover health quicker in between matches..."
prodTime(1)=3
prodFee(1)=10000
prodTitle$(2)="Physiotherapy"
prodDesc$(2)="Wrestlers recover health whilst injured and injury time is reduced..."
prodTime(2)=3
prodFee(2)=10000
prodTitle$(3)="Health Insurance"
prodDesc$(3)="Injured wrestlers only cost 50% of their regular salary..."
prodTime(3)=3
prodFee(3)=20000
prodTitle$(4)="Steroids"
prodDesc$(4)="Trainees can be prescribed performance enhancing drugs..."
prodTime(4)=1
prodFee(4)=150000
prodTitle$(5)="Blading"
prodDesc$(5)="Wrestlers can shed blood and portray facial damage during matches..."
prodTime(5)=1
prodFee(5)=1000
;data 2
prodTitle$(6)="Stylists"
prodDesc$(6)="Wrestlers can change their facial features..."
prodTime(6)=4
prodFee(6)=15000
prodTitle$(7)="Ring Crew"
prodDesc$(7)="The arena can always be decorated as you wish..."
prodTime(7)=2
prodFee(7)=70000
prodTitle$(8)="Sound System"
prodDesc$(8)="Wrestlers can be assigned entertaining entrance music..."
prodTime(8)=1
prodFee(8)=175000
prodTitle$(9)="Lighting"
prodDesc$(9)="Wrestlers can be assigned entertaining light effects..."
prodTime(9)=1
prodFee(9)=125000
prodTitle$(10)="Video Screen"
prodDesc$(10)="An entertaining video screen can be mounted in the arena..."
prodTime(10)=1
prodFee(10)=150000
;data 3
prodTitle$(11)="Fire Safety"
prodDesc$(11)="Wrestlers can deliberately set fire to items..."
prodTime(11)=1
prodFee(11)=25000
prodTitle$(12)="Pyrotechnics"
prodDesc$(12)="Explosive 'Blast' and 'Gas' gimmicks can be used in matches..."
prodTime(12)=2
prodFee(12)=115000
prodTitle$(13)="Steel Cage"
prodDesc$(13)="A spectacular Steel Cage can be used in matches..."
prodTime(13)=3
prodFee(13)=100000
prodTitle$(14)="Items"
prodDesc$(14)="Additional items can be placed throughout the arena..."
prodTime(14)=2
prodFee(14)=10000
prodTitle$(15)="Weapons"
prodDesc$(15)="Additional weapons can be placed throughout the arena..."
prodTime(15)=2
prodFee(15)=5000
;data 4
prodTitle$(16)="Creative Writing"
prodDesc$(16)="Wrestlers can deliver exciting promos before matches..."
prodTime(16)=3
prodFee(16)=25000
prodTitle$(17)="Lawyers"
prodDesc$(17)="Our rights are upheld, absent/released wrestlers receive reduced pay..."
prodTime(17)=3
prodFee(17)=30000
prodTitle$(18)="Personal Trainers"
prodDesc$(18)="Benefits of training are enhanced, training injuries are reduced..."
prodTime(18)=3
prodFee(18)=15000
prodTitle$(19)="Wrestling Union"
prodDesc$(19)="Opens the door for inter-promotional activity and tribute/charity events..."
prodTime(19)=2
prodFee(19)=5000
prodTitle$(20)="Nothing"
prodDesc$(20)="Take a break from producing..."
prodTime(20)=0
prodFee(20)=0


;tttttttttttt TEXT tttttttttttttttt
.Texty
Dim textOnOff$(2)
textOnOff$(0)="Off"
textOnOff$(1)="On"
Dim textDifficulty$(5)
textDifficulty$(0)="Very Easy"
textDifficulty$(1)="Easy"
textDifficulty$(2)="Normal"
textDifficulty$(3)="Hard"
textDifficulty$(4)="Very Hard"
textDifficulty$(5)="Extremely Hard"
;month text
Dim textMonth$(12)
textMonth$(1)="January"
textMonth$(2)="February"
textMonth$(3)="March"
textMonth$(4)="April"
textMonth$(5)="May"
textMonth$(6)="June"
textMonth$(7)="July"
textMonth$(8)="August"
textMonth$(9)="September"
textMonth$(10)="October"
textMonth$(11)="November"
textMonth$(12)="December"
;week text
Dim textWeek$(4)
textWeek$(1)="1st"
textWeek$(2)="2nd"
textWeek$(3)="3rd"
textWeek$(4)="4th"
;face/heel
Dim textHeel$(2)
textHeel$(0)="Face"
textHeel$(1)="Heel"
;race
Dim textRace$(3)
textRace$(0)="Any"
textRace$(1)="White"
textRace$(2)="Bronze"
textRace$(3)="Black"
;lights
Dim textLight$(10)
textLight$(0)="None"
textLight$(1)="Disco"
textLight$(2)="Red"
textLight$(3)="Green"
textLight$(4)="Blue"
textLight$(5)="Pink"
textLight$(6)="Gold"
textLight$(7)="Bright"
textLight$(8)="Murky"
textLight$(9)="Darkness"
;training
Dim textTrain$(10)
textTrain$(1)="Return Home"
textTrain$(2)="Stamina"
textTrain$(3)="Strength"
textTrain$(4)="Skill"
textTrain$(5)="Agility"
textTrain$(6)="Charisma"
textTrain$(7)="Toughness"
textTrain$(8)="Everything"
textTrain$(9)="Moves"
textTrain$(10)="Sparring"
;GENDER ISSUES
Global g
Dim He$(1),Him$(1),His$(1)
He$(0)="He"
He$(1)="She"
Him$(0)="him"
Him$(1)="her"
His$(0)="His"
His$(1)="Her"

;sssssssssssssssssssssssss SOUNDS sssssssssssssssssssssssssssssssssssssssss
LoadingTab("Loading Sounds...")
.Sound
Global chCrowd,vCrowd#,vTCrowd#,vCrowdMin#,vCrowdMax#,pCrowd#,pTCrowd#
Global sFall=LoadSound("sfx/fall.wav")
Global sChair=LoadSound("sfx/chair.wav")
Global sWood=LoadSound("sfx/wood.wav")
Global sFire=LoadSound("sfx/fire.wav")
Global sBurn=LoadSound("sfx/burn.wav")
Global sGlass=LoadSound("sfx/glass.wav")
Global sTrash=LoadSound("sfx/trash.wav")
Global sStab=LoadSound("sfx/stab.wav")
Global sBleed=LoadSound("sfx/bleed.wav")
Global sMic=LoadSound("sfx/mic.wav")
Global sBike=LoadSound("sfx/bike.wav")
Global sExplode=LoadSound("sfx/explode.wav")
Global sShuffle=LoadSound("sfx/shuffle.wav")
Global sBell=LoadSound("sfx/bell.wav")
Global sClang=LoadSound("sfx/clang.wav")
Global sTacks=LoadSound("sfx/tacks.wav")
Global sDQ=LoadSound("sfx/dq.wav")
Global sClick=LoadSound("sfx/click01.wav")
Global sBank=LoadSound("sfx/cash.wav")
Global sProduce=LoadSound("sfx/produce.wav")
Global sGun=LoadSound("sfx/gun.wav")
Dim sCrowd(11)
sCrowd(0)=LoadSound("sfx/crowd_bored.wav")
sCrowd(1)=LoadSound("sfx/crowd_loop.wav")
sCrowd(2)=LoadSound("sfx/crowd_cheer.wav")
sCrowd(3)=LoadSound("sfx/crowd_boo.wav")
sCrowd(4)=LoadSound("sfx/crowd_count.wav")
sCrowd(5)=LoadSound("sfx/crowd_oh.wav")
sCrowd(6)=LoadSound("sfx/crowd_yay.wav")
sCrowd(7)=LoadSound("sfx/crowd_excite.wav")
sCrowd(8)=LoadSound("sfx/crowd_laugh.wav")
sCrowd(9)=LoadSound("sfx/crowd_murmur.wav")
sCrowd(10)=LoadSound("sfx/crowd_clap.wav")
sCrowd(11)=LoadSound("sfx/crowd_chant.wav")
Dim sHit(5)
sHit(1)=LoadSound("sfx/hit1.wav")
sHit(2)=LoadSound("sfx/hit2.wav")
sHit(3)=LoadSound("sfx/hit3.wav")
sHit(4)=LoadSound("sfx/hit4.wav")
Global sImpact=LoadSound("sfx/impact.wav")
Dim sPain(5)
sPain(1)=LoadSound("sfx/pain1.wav")
sPain(2)=LoadSound("sfx/pain2.wav")
sPain(3)=LoadSound("sfx/pain3.wav")
sPain(4)=LoadSound("sfx/pain4.wav")
Dim sCount(3)
sCount(1)=LoadSound("sfx/count1.wav")
sCount(2)=LoadSound("sfx/count2.wav")
sCount(3)=LoadSound("sfx/count3.wav")
Global sMenuGo=sHit(3)
Global sMenuBack=sImpact
Global sMenuBrowse=sClick
Global sMenuSelect=LoadSound("sfx/click02.wav")
;MUSIC
LoadingTab("Loading Music...")
Global no_themes=36
Dim sTheme(no_themes)
sTheme(0)=LoadSound("music/silence.wav")
sTheme(1)=LoadSound("music/theme01.wav")
sTheme(2)=LoadSound("music/theme02.wav")
sTheme(3)=LoadSound("music/theme03.wav")
sTheme(4)=LoadSound("music/theme04.wav")
sTheme(5)=LoadSound("music/theme05.wav")
sTheme(6)=LoadSound("music/theme06.wav")
sTheme(7)=sSong
sTheme(8)=LoadSound("music/theme07.wav")
sTheme(9)=LoadSound("music/theme08.wav")
sTheme(10)=LoadSound("music/theme09.wav")
sTheme(11)=LoadSound("music/theme10.wav")
sTheme(12)=LoadSound("music/theme11.wav")
sTheme(13)=LoadSound("music/theme12.wav")
sTheme(14)=LoadSound("music/theme13.wav")
sTheme(15)=LoadSound("music/theme14.wav")
sTheme(16)=LoadSound("music/theme15.wav")
sTheme(17)=LoadSound("music/theme16.wav")
sTheme(18)=LoadSound("music/theme17.wav")
sTheme(19)=LoadSound("music/theme18.wav")
sTheme(20)=LoadSound("music/theme19.wav")
sTheme(21)=LoadSound("music/theme20.wav")
sTheme(22)=LoadSound("music/theme21.wav")
sTheme(23)=LoadSound("music/theme22.wav")
sTheme(24)=LoadSound("music/theme23.wav")
sTheme(25)=LoadSound("music/theme24.wav")
sTheme(26)=LoadSound("music/theme25.wav")
sTheme(27)=LoadSound("music/theme26.wav")
sTheme(28)=LoadSound("music/theme27.wav")
sTheme(29)=LoadSound("music/theme28.wav")
sTheme(30)=LoadSound("music/theme29.wav")
sTheme(31)=LoadSound("music/theme30.wav")
sTheme(32)=LoadSound("music/theme31.wav")
sTheme(33)=LoadSound("music/theme32.wav")
sTheme(34)=LoadSound("music/theme33.wav")
sTheme(35)=LoadSound("music/theme34.wav")
sTheme(36)=LoadSound("music/theme35.wav")

;----------------------------- GENERAL GRAPHICS ----------------------------Global
LoadingTab("Loading Graphics...")
.Gfx
Global gFedLogo1=LoadImage("gfx/fedlogo01.bmp")
MaskImage gFedLogo1,0,0,0
Global gFedLogo2=LoadImage("gfx/fedlogo02.bmp")
MaskImage gFedLogo2,0,0,0
Global gMDSmall=LoadImage("gfx/mdlogo02.bmp")
MaskImage gMDSmall,0,0,0
Global gVs=LoadImage("gfx/vs.bmp")
MaskImage gVs,255,0,255
Dim gBubble(5)
gBubble(1)=LoadImage("gfx/bubble01.bmp")
MaskImage gBubble(1),255,0,255
gBubble(2)=LoadImage("gfx/bubble02.bmp")
MaskImage gBubble(2),255,0,255
gBubble(3)=LoadImage("gfx/bubble03.bmp")
MaskImage gBubble(3),255,0,255
Global gBelt1=LoadImage("gfx/belt01.bmp")
MaskImage gBelt1,255,0,255
Global gBelt2=LoadImage("gfx/belt02.bmp")
MaskImage gBelt2,255,0,255
Global gBelt3=LoadImage("gfx/belt03.bmp")
MaskImage gBelt3,255,0,255
Global gBigBelt1=LoadImage("gfx/bigbelt01.bmp")
MaskImage gBigBelt1,255,0,255
Global gBigBelt2=LoadImage("gfx/bigbelt02.bmp")
MaskImage gBigBelt2,255,0,255
Global gBigBelt3=LoadImage("gfx/bigbelt03.bmp")
MaskImage gBigBelt3,255,0,255
Global gMystery=LoadImage("gfx/mystery.bmp")
MaskImage gMystery,255,0,255
Global gOffice=LoadImage("gfx/office.bmp")
MaskImage gOffice,255,0,255
Global gGym=LoadImage("gfx/gym.bmp")
MaskImage gGym,255,0,255
Global gDesk=LoadImage("gfx/desk.bmp")
MaskImage gDesk,255,0,255
Global gBooker=LoadImage("gfx/booker.bmp")
MaskImage gBooker,255,0,255
Global gSteroids=LoadImage("gfx/steroids.bmp")
MaskImage gSteroids,255,0,255
Global gEnemy=LoadImage("gfx/enemy.bmp")
MaskImage gEnemy,255,0,255
Global gTape=LoadImage("gfx/video.bmp")
MaskImage gTape,255,0,255
Global gMouse=LoadImage("gfx/mouse.bmp")
MaskImage gMouse,255,0,255
;thinkers
Dim gThink(3)
For count=1 To 3
 gThink(count)=LoadImage("gfx/think"+count+".bmp")
 MaskImage gThink(count),255,0,255
Next
;stars
Dim gStar(5)
For count=1 To 5
 gStar(count)=LoadImage("gfx/star"+count+".bmp")
 MaskImage gStar(count),255,0,255
next
;calendar
Global gTV=LoadImage("gfx/date00.bmp")
Global gPPV1=LoadImage("gfx/date01.bmp")
Global gPPV2=LoadImage("gfx/date02.bmp")
Global gPPV3=LoadImage("gfx/date03.bmp")
Global gPPV4=LoadImage("gfx/date04.bmp")
Global gPPV5=LoadImage("gfx/date05.bmp")
Global gPPV6=LoadImage("gfx/date06.bmp")
Global gPPV7=LoadImage("gfx/date07.bmp")
Global gPPV8=LoadImage("gfx/date08.bmp")
Global gPPV9=LoadImage("gfx/date09.bmp")
Global gPPV10=LoadImage("gfx/date10.bmp")
Global gPPV11=LoadImage("gfx/date11.bmp")
Global gPPV12=LoadImage("gfx/date12.bmp")
Dim gInterDay(4)
gInterDay(2)=LoadImage("gfx/inter_aaw.bmp")
gInterDay(3)=LoadImage("gfx/inter_ukw.bmp")
gInterDay(4)=LoadImage("gfx/inter_rsp.bmp")
Dim gDate(48)
For cyc=1 To 48
 gDate(cyc)=gTV
Next
gDate(4)=gPPV1
gDate(8)=gPPV2
gDate(12)=gPPV3
gDate(16)=gPPV4
gDate(20)=gPPV5
gDate(24)=gPPV6
gDate(28)=gPPV7
gDate(32)=gPPV8
gDate(36)=gPPV9
gDate(40)=gPPV10
gDate(44)=gPPV11
gDate(48)=gPPV12

;------------------------------- ARENA GRAPHICS ------------------------------------------
LoadingTab("Loading Scenery...")
.Arena
;backgrounds
Global gBG,no_bgs=14
Dim gfxBG(no_bgs)
For count=1 To no_bgs
 If count<10 
  gfxBG(count)=LoadImage("arena/bg0"+count+".png")
 Else
  gfxBG(count)=LoadImage("arena/bg"+count+".png")
 EndIf
 MaskImage gfxBG(count),255,0,255
Next
;grounds
Global gGround,no_grounds=16
Dim gfxGround(no_grounds)
For count=1 To no_grounds
 If count<10
  gfxGround(count)=LoadImage("arena/ground0"+count+".bmp") 
 Else 
  gfxGround(count)=LoadImage("arena/ground"+count+".bmp")
 EndIf
Next
;aprons
Global gApron,no_aprons=21
Dim gfxApron(no_aprons)
For count=0 To no_aprons
 If count<10 
  gfxApron(count)=LoadImage("arena/apron0"+count+".png")
 Else
  gfxApron(count)=LoadImage("arena/apron"+count+".png")
 EndIf
 MaskImage gfxApron(count),255,0,255
Next
;crowds
Global no_crowds=4
Dim gfxCrowd(5)
gfxCrowd(1)=LoadImage("arena/crowd01.png")
gfxCrowd(2)=LoadImage("arena/crowd02.png")
gfxCrowd(3)=LoadImage("arena/crowd03.png")
gfxCrowd(4)=LoadImage("arena/crowd04.png")
For count=1 To no_crowds
 MaskImage gfxCrowd(count),255,0,255
Next
;signs
Global no_signs=39
Dim gSign(10)
Dim signX#(10)
Dim signY#(10)
Global gSigns=LoadAnimImage("arena/signs.png",85,65,0,40)
MaskImage gSigns,255,0,255
;rings
Global gRing,no_rings=8
Dim gfxRing(no_rings)
For count=0 To no_rings
 If count<10 
  gfxRing(count)=LoadImage("arena/ring0"+count+".png")
 Else
  gfxRing(count)=LoadImage("arena/ring"+count+".png")
 EndIf
 MaskImage gfxRing(count),255,0,255
Next
;Fed logos
Dim fedLogo(6)
fedLogo(0)=LoadImage("gfx/logo_fed00.bmp")
fedLogo(1)=LoadImage("gfx/logo_fed01.bmp")
fedLogo(2)=LoadImage("gfx/logo_fed02.bmp")
fedLogo(3)=LoadImage("gfx/logo_fed03.bmp")
fedLogo(4)=LoadImage("gfx/logo_fed04.bmp")
fedLogo(5)=LoadImage("gfx/logo_fed05.bmp")
fedLogo(6)=LoadImage("gfx/logo_fed06.bmp")
;others
Global gRailings=LoadImage("arena/railings.png")
MaskImage gRailings,255,0,255
Global gRailings2=LoadImage("arena/railings2.png")
MaskImage gRailings2,255,0,255
Global gRopes
Global gRopes1=LoadImage("arena/ropes01.png")
MaskImage gRopes1,255,0,255
Global gRopes2=LoadImage("arena/ropes02.png")
MaskImage gRopes2,255,0,255
Global gRopes3=LoadImage("arena/ropes03.png")
MaskImage gRopes3,255,0,255
Global gRopes4=LoadImage("arena/ropes04.png")
MaskImage gRopes4,255,0,255
Global gRopes5=LoadImage("arena/ropes05.png")
MaskImage gRopes5,255,0,255
Global gFocus=LoadImage("arena/focus.png")
MaskImage gFocus,255,0,255
Global gEntrance=LoadImage("arena/entrance01.png")
MaskImage gEntrance,255,0,255
Global gScreen=LoadImage("arena/screen01.png")
MaskImage gScreen,255,0,255
Dim gVideo(6)
Global no_vids=6
gVideo(1)=LoadImage("arena/video01.bmp")
;2 is fed's logo
;* 0 and 3 reserved for footage!
gVideo(4)=LoadImage("arena/video04.bmp")
gVideo(5)=LoadImage("arena/video18.bmp")
;ppv vids
Dim gPPVid(25)
For count=0 To no_aprons
 gPPVid(count)=LoadImage("arena/video05.bmp")
Next
gPPVid(4)=LoadImage("arena/video14.bmp")
gPPVid(5)=LoadImage("arena/video19.bmp")
gPPVid(6)=LoadImage("arena/video21.bmp")
gPPVid(7)=LoadImage("arena/video06.bmp")
gPPVid(8)=LoadImage("arena/video20.bmp")
gPPVid(9)=LoadImage("arena/video10.bmp")
gPPVid(10)=LoadImage("arena/video12.bmp")
gPPVid(11)=LoadImage("arena/video07.bmp")
gPPVid(12)=LoadImage("arena/video08.bmp")
gPPVid(13)=LoadImage("arena/video13.bmp")
gPPVid(14)=LoadImage("arena/video11.bmp")
gPPVid(15)=LoadImage("arena/video15.bmp")
gPPVid(16)=LoadImage("arena/video09.bmp")
gPPVid(17)=LoadImage("arena/video16.bmp")
gPPVid(18)=LoadImage("arena/video17.bmp")
;CAGE
Global cageFrontX=0,cageFrontY=208,cageSidesX=1,cageSidesY=208,cageBackX=1,cageBackY=115,setX,setY
Global gCageFront=LoadImage("arena/cage_front.png")
MaskImage gCageFront,255,0,255
Global gCageSides=LoadImage("arena/cage_sides.png")
MaskImage gCageSides,255,0,255
Global gCageBack=LoadImage("arena/cage_back.png")
MaskImage gCageBack,255,0,255
Global gGas=LoadImage("arena/gas.png")
MaskImage gGas,255,0,255

;---------------------- MATCHES ----------------------------------------------------
.Matches
Global no_plays,no_wrestlers=2,no_refs=1,no_managers,no_inters
Global match=1,matchName$,no_matches=14
Global wintype ;0=no winner, 1=pinfall, 2=submission, 3=DQ, 4=other
Global matchtim,winner,loser,guysleft,guysleft1,guysleft2,guy1,guy2,leader
Global teams=0 ;0=individuals,1=teams,2=tag teams
Global rules=1 ;0=hardcore, 1=normal, 2=strict
Global matchtype=1 ;0=aimless, 1=first fall,2=best of three,3=Ironman,4=elimination
Global timelim=10,rMins,rSecs
Global blasttim,blasted,warzone,gastim,gassed ;disaster gimmicks
Global pins=1,subs=1,bleeds,kos,injs,dqs ;stipulations
Global matchstate=0 ;0=entrances,1=underway,2=over
Global sparring,viewing
Dim textMatchChecks$(2)
textMatchChecks$(0)="Ignore"
textMatchChecks$(1)="Count"
Dim textMatchType$(5)
textMatchType$(0)="Confrontation"
textMatchType$(1)="First Fall Wins"
textMatchType$(2)="Best of Three"
textMatchType$(3)="Most In Time Limit"
textMatchType$(4)="Elimination"
textMatchType$(5)="Last Fall Wins"
Dim textMatchRules$(2)
textMatchRules$(0)="Hardcore"
textMatchRules$(1)="Normal"
textMatchRules$(2)="Strict"
Dim textChamps$(8)
textChamps$(0)="Ignore"
textChamps$(1)="Acknowledge"
textChamps$(2)="Crown New World"
textChamps$(3)="Crown New Inter"
textChamps$(4)="Crown New Tags"
textChamps$(5)="Crown New Booker"
textChamps$(6)="Loser Retires!"
textChamps$(7)="$100'000 Prize!"
textChamps$(8)="Million Dollar Prize!"
Dim pMatchState(30) ;personal state - is his match over?
Dim pOut(30) ;are they in the arena?
Dim pOutTim(30) ;have they settled in the ring?
Dim pEnterPos(30)
;teaming
Dim textTeams$(2)
textTeams$(0)="Individuals"
textTeams$(1)="Teams"
textTeams$(2)="Tag Teams"
Dim pTeam(30)
Dim tmGuys(30)
Dim tmLegal(30) ;legal man
Dim tmFallsFor(30) ;collective falls
Dim tmFallsAgainst(30) ;collective falls
Dim tmPos1(30) ;who's the character at position 1?
Dim tmPos2(30) ;who's the character at position...?
Dim tmPos3(30) ;who's the character at position ..?
Dim tmPos4(30) ;who's the character at position...?
Dim pChaosTim(30);can team members come in?
Dim tmEnemy(30)

;ENTERTAINMENT
.Entertain
Global entScore,entExpect,entHype,entForecast,entCharm
Global entFeud,entChemistry,entClose,entBored,entRating
Global entTotal,entHard,entHardCast,entHardTotal,entHardAv
Global entNightScore,entNightRating,entNightExpect=6
Global entAttendance,entTicket,entRevenue,entWages,entProfit
;interpromotional details
Global interFed,interWeek,interMonth,interResult,interChar
;TV STUFF
Global sheet=1,no_sheets=20
Dim Ranker(10)
Dim showName$(10)
Dim showPop(10)
Dim showOldPop(10)
Dim showPos(10)
Dim showOldPos(10)
Dim showTime(10)
;showName$(1)=fedName$(1)
;showName$(2)=fedName$(2)
;showName$(3)=fedName$(3)
;showName$(4)=fedName$(4)
;showName$(5)="The MDickie Show"
;showName$(6)="Magic League Baseball"
;showName$(7)="Jam Hot Basketball"
;showName$(8)="All American Football"
;showName$(9)="The Soap Rhinos"
;showName$(10)="Police Cops"
;init scores
;For count=5 To 10
 ;showPop(count)=Rnd(5,95)
;Next
;show times
showTime(1)=350
showTime(2)=300
showTime(3)=250
showTime(4)=200
showTime(5)=170
showTime(6)=140
showTime(7)=110
showTime(8)=80
showTime(9)=50
showTime(10)=20

;-------- PROMOS ----------------
.Promos
Global promo=1,promotim,actor1,actor2,promoTrue
Global play1,play2,play3,play4,play5,play6,play7,play8
Global no_promos=46
Dim pSpeaking(30)
Dim promoTitle$(103)
Dim promoDesc$(103)
Dim promoActor1(103) ;0=no-one,-1=bystander,1=P1's team, 2=first rival, 3=referee
Dim promoActor2(103)
Dim promoLength(103)
Dim promoLogic(103) ;0=no matter, 1=turn heel, 2=turn face, 3=friends, 4=enemies, 5=leaving, 6=world champ, 7=inter champ, 8=tag champs
promoTitle$(0)="None"
promoDesc$(0)=""
promoLength(0)=0
promoActor1(0)=0
promoActor2(0)=0
promoLogic(0)=0
promoTitle$(1)="Turn On Fans"
promoDesc$(1)="(Wrestler 1 turns on the fans...)"
promoLength(1)=2300
promoActor1(1)=1
promoActor2(1)=0
promoLogic(1)=1
promoTitle$(2)="Appeal To Fans"
promoDesc$(2)="(Wrestler 1 asks for the fans' support...)"
promoLength(2)=1850
promoActor1(2)=1
promoActor2(2)=0
promoLogic(2)=2
promoTitle$(3)="Turn On Partner"
promoDesc$(3)="(Wrestler 1 turns on Opponent 1 and becomes enemies...)"
promoLength(3)=2450
promoActor1(3)=1
promoActor2(3)=2
promoLogic(3)=3
promoTitle$(4)="Moving On"
promoDesc$(4)="(Wrestler 1 ends team with Wrestler 2 on good terms...)"
promoLength(4)=2100
promoActor1(4)=1
promoActor2(4)=1
promoLogic(4)=3
promoTitle$(5)="Team Formation"
promoDesc$(5)="(Wrestler 1 forms a partnership with Wrestler 2...)"
promoLength(5)=1700
promoActor1(5)=1
promoActor2(5)=1
promoLogic(5)=0
promoTitle$(6)="Team Boast"
promoDesc$(6)="(Members of Team 1 vow to triumph over their opponents...)"
promoLength(6)=1150
promoActor1(6)=1
promoActor2(6)=1
promoLogic(6)=0
promoTitle$(7)="Return To Action"
promoDesc$(7)="(Wrestler 1 vows to make a triumphant return to action...)"
promoLength(7)=1700
promoActor1(7)=1
promoActor2(7)=0
promoLogic(7)=0
promoTitle$(8)="Farewell"
promoDesc$(8)="(Wrestler 1 sincerely says goodbye to the fans...)"
promoLength(8)=2100
promoActor1(8)=1
promoActor2(8)=0
promoLogic(8)=5
promoTitle$(9)="Good Riddence!"
promoDesc$(9)="(Wrestler 1 says good riddence to the company and the fans...)"
promoLength(9)=2200
promoActor1(9)=1
promoActor2(9)=0
promoLogic(9)=5
promoTitle$(10)="New World Champ"
promoDesc$(10)="(Wrestler 1 vows a triumphant new reign as World Champion...)"
promoLength(10)=1850
promoActor1(10)=1
promoActor2(10)=2
promoLogic(10)=6
promoTitle$(11)="New Inter Champ"
promoDesc$(11)="(Wrestler 1 vows a triumphant new reign as Inter Champion...)"
promoLength(11)=1850
promoActor1(11)=1
promoActor2(11)=2
promoLogic(11)=7
promoTitle$(12)="New Tag Champs"
promoDesc$(12)="(Wrestler 1 and Wrestler 2 vow a triumphant new reign as Tag Champions...)"
promoLength(12)=1850
promoActor1(12)=1
promoActor2(12)=1
promoLogic(12)=8
promoTitle$(13)="Vacate World Title"
promoDesc$(13)="(Referee 1 strips Wrestler 1 of the World Championship...)"
promoLength(13)=2050
promoActor1(13)=1
promoActor2(13)=3
promoLogic(13)=6
promoTitle$(14)="Vacate Inter Title"
promoDesc$(14)="(Referee 1 strips Wrestler 1 of the Inter Championship...)"
promoLength(14)=2050
promoActor1(14)=1
promoActor2(14)=3
promoLogic(14)=7
promoTitle$(15)="Vacate Tag Titles"
promoDesc$(15)="(Referee 1 strips Wrestlers 1 and 2 of their Tag Championships...)"
promoLength(15)=2050
promoActor1(15)=1
promoActor2(15)=3
promoLogic(15)=8
promoTitle$(16)="World Title Hunt"
promoDesc$(16)="(Wrestler 1 sends out a warning to the World Champion...)"
promoLength(16)=1350
promoActor1(16)=1
promoActor2(16)=0
promoLogic(16)=0
promoTitle$(17)="Inter Title Hunt"
promoDesc$(17)="(Wrestler 1 sends out a warning to the Inter Champion...)"
promoLength(17)=1350
promoActor1(17)=1
promoActor2(17)=0
promoLogic(17)=0
promoTitle$(18)="Tag Title Hunt"
promoDesc$(18)="(Wrestlers 1 and 2 sends out a warning to the Tag Champions...)"
promoLength(18)=1350
promoActor1(18)=1
promoActor2(18)=1
promoLogic(18)=0
promoTitle$(19)="Don't Mess With ME!"
promoDesc$(19)="(Wrestler 1 confronts Opponent 1 about interfering in a match...)"
promoLength(19)=1300
promoActor1(19)=1
promoActor2(19)=2
promoLogic(19)=0
promoTitle$(20)="You Cheated!"
promoDesc$(20)="(Wrestler 1 confronts Opponent 1 about cheating to win...)"
promoLength(20)=2100
promoActor1(20)=1
promoActor2(20)=2
promoLogic(20)=0
promoTitle$(21)="You Needed Weapons!"
promoDesc$(21)="(Wrestler 1 confronts Opponent 1 about needing weapons to win...)"
promoLength(21)=2100
promoActor1(21)=1
promoActor2(21)=2
promoLogic(21)=0
promoTitle$(22)="The Screw Job"
promoDesc$(22)="(Wrestler 1 confronts Opponent 1 about a dubious 3 count...)"
promoLength(22)=2250
promoActor1(22)=1
promoActor2(22)=2
promoLogic(22)=0
promoTitle$(23)="Fire With Fire"
promoDesc$(23)="(Wrestler 1 vows to become more hardcore...)"
promoLength(23)=1700
promoActor1(23)=1
promoActor2(23)=0
promoLogic(23)=0
promoTitle$(24)="Back To Basics"
promoDesc$(24)="(Wrestler 1 vows to become a technical wrestler...)"
promoLength(24)=1850
promoActor1(24)=1
promoActor2(24)=0
promoLogic(24)=0
promoTitle$(25)="Hardcore Is My Home!"
promoDesc$(25)="(Wrestler 1 claims Opponent 1 couldn't win a hardcore match...)"
promoLength(25)=2000
promoActor1(25)=1
promoActor2(25)=2
promoLogic(25)=0
promoTitle$(26)="The Next Big Thing"
promoDesc$(26)="(Wrestler 1 introduces Wrestler 2 as his latest protoge...)"
promoLength(26)=1850
promoActor1(26)=1
promoActor2(26)=1
promoLogic(26)=0
promoTitle$(27)="Two Become One"
promoDesc$(27)="(Wrestler 1 convinces Wrestler 2 to make peace and join forces...)"
promoLength(27)=1850
promoActor1(27)=1
promoActor2(27)=1
promoLogic(27)=4
promoTitle$(28)="Out Of The Shadows"
promoDesc$(28)="(Wrestler 1 turns on Opponent 1 out of jealousy...)"
promoLength(28)=3600
promoActor1(28)=1
promoActor2(28)=2
promoLogic(28)=3
promoTitle$(29)="Look Who's Here!"
promoDesc$(29)="(Wrestler 1 addresses his arrival at the company...)"
promoLength(29)=2000
promoActor1(29)=1
promoActor2(29)=0
promoLogic(29)=0
promoTitle$(30)="Finisher Boast"
promoDesc$(30)="(Wrestler 1 threatens to hit Opponent 1 with his Special move...)"
promoLength(30)=1700
promoActor1(30)=1
promoActor2(30)=2
promoLogic(30)=0
promoTitle$(31)="Guest Referee"
promoDesc$(31)="(Referee 1 vows to be firm but fair...)"
promoLength(31)=1700
promoActor1(31)=3
promoActor2(31)=0
promoLogic(31)=0
promoTitle$(32)="Corrupt Referee"
promoDesc$(32)="(Referee 1 vows to screw Wrestler 1 over...)"
promoLength(32)=1700
promoActor1(32)=1
promoActor2(32)=3
promoLogic(32)=4
promoTitle$(33)="Insult Name"
promoDesc$(33)="(Wrestler 1 makes fun of Opponent 1's name...)"
promoLength(33)=1450
promoActor1(33)=1
promoActor2(33)=2
promoLogic(33)=0
promoTitle$(34)="Insult Talent"
promoDesc$(34)="(Wrestler 1 makes fun of Opponent 1's lack of talent...)"
promoLength(34)=2200
promoActor1(34)=1
promoActor2(34)=0
promoLogic(34)=0
promoTitle$(35)="Insult Costume"
promoDesc$(35)="(Wrestler 1 makes fun of Opponent 1's ring attire...)"
promoLength(35)=2500
promoActor1(35)=1
promoActor2(35)=2
promoLogic(35)=0
promoTitle$(36)="Answer To ME!"
promoDesc$(36)="(Wrestler 1 hunts down Opponent 1 for attacking his friend...)"
promoLength(36)=1850
promoActor1(36)=1
promoActor2(36)=2
promoLogic(36)=0
promoTitle$(37)="Guest Partner"
promoDesc$(37)="(Wrestler 1 introduces Wrestler 2 as his partner for the night...)"
promoLength(37)=1700
promoActor1(37)=1
promoActor2(37)=2
promoLogic(37)=0
promoTitle$(38)="Career Killer"
promoDesc$(38)="(Wrestler 1 takes satisfaction in the injuries he's caused...)"
promoLength(38)=2100
promoActor1(38)=1
promoActor2(38)=0
promoLogic(38)=0
promoTitle$(39)="Out of Shape"
promoDesc$(39)="(Wrestler 1 claims Opponent 1 only beat him because he was injured...)"
promoLength(39)=2250
promoActor1(39)=1
promoActor2(39)=2
promoLogic(39)=0
promoTitle$(40)="Strictly Business"
promoDesc$(40)="(Wrestler 1 and Opponent 1 agree to give it their all despite being friends...)"
promoLength(40)=1650
promoActor1(40)=1
promoActor2(40)=2
promoLogic(40)=3
promoTitle$(41)="Behind Closed Doors"
promoDesc$(41)="(Wrestler 1 arranges an empty arena match against Opponent 1...)"
promoLength(41)=2200
promoActor1(41)=1
promoActor2(41)=2
promoLogic(41)=0
promoTitle$(42)="Shoot On Enemy"
promoDesc$(42)="(Wrestler 1 breaks keyfabe and acknowledges his real life enemy...)"
promoLength(42)=2800
promoActor1(42)=1
promoActor2(42)=0
promoLogic(42)=0
promoTitle$(43)="Shoot On Friend"
promoDesc$(43)="(Wrestler 1 breaks keyfabe and acknowledges his real life friend...)"
promoLength(43)=2800
promoActor1(43)=1
promoActor2(43)=0
promoLogic(43)=0
;tailers
promoTitle$(no_promos-2)="In Memory Of..."
promoDesc$(no_promos-2)="(Wrestler 1 pays tribute to a deceased wrestler...)"
promoLength(no_promos-2)=2050
promoActor1(no_promos-2)=1
promoActor2(no_promos-2)=0
promoLogic(no_promos-2)=0
promoTitle$(no_promos-1)="Charity Appeal"
promoDesc$(no_promos-1)="(The wrestlers encourage viewers to pledge a donation...)"
promoLength(no_promos-1)=1850
promoActor1(no_promos-1)=1
promoActor2(no_promos-1)=2
promoLogic(no_promos-1)=0
promoTitle$(no_promos)="Match Introduction"
promoDesc$(no_promos)="(The referee summarises the rules of the match...)"
promoLength(no_promos)=2100
promoActor1(no_promos)=3
promoActor2(no_promos)=0
promoLogic(no_promos)=0
;specials
promoTitle$(100)="Inter-promotional Match"
promoDesc$(100)="(Referee introduces 2 foreign competitors...)"
promoLength(100)=2500
promoActor1(100)=3
promoActor2(100)=0
promoLogic(100)=0
promoTitle$(101)="Welcome!"
promoDesc$(101)="(...)"
promoLength(101)=4900
promoActor1(101)=1
promoActor2(101)=2
promoLogic(101)=0
promoTitle$(102)="Victory!"
promoDesc$(102)="(...)"
promoLength(102)=4200
promoActor1(102)=1
promoActor2(102)=2
promoLogic(102)=0

;------------------ BLOOD -------------------------------------
Global no_spurts=20,bloodSlot,goreSlot
Dim Blood(no_spurts)
Dim bloodX#(no_spurts)
Dim bloodY#(no_spurts)
Dim bloodZ(no_spurts)
Dim bloodFrame(no_spurts)
Dim bloodState(no_spurts)
Dim bloodTim(no_spurts)
Dim Gore(no_spurts)
Dim goreX#(no_spurts)
Dim goreY#(no_spurts)
Dim goreFrame(no_spurts)
Dim goreState(no_spurts)
Dim goreTim(no_spurts)
For count=1 To no_spurts
 Blood(count)=LoadAnimImage("gfx/blood01.bmp",30,120,0,2) 
 MaskImage Blood(count),255,0,255
 Gore(count)=LoadAnimImage("gfx/blood02.bmp",85,120,0,3) 
 MaskImage Gore(count),255,0,255
Next
;EXPLOSIONS
Global no_explodes=5,exSlot
Dim Explosion(no_explodes)
Dim exX#(no_explodes)
Dim exY#(no_explodes)
Dim exZ(no_explodes)
Dim exFrame(no_explodes)
Dim exState(no_explodes)
Dim exTim(no_explodes)
For count=1 To no_explodes
 Explosion(count)=LoadAnimImage("items/explosion.bmp",170,120,0,3) 
 MaskImage Explosion(count),255,0,255
Next

;iiiiiiiiiiiiiiiiiiiiiiiiiiiiiii ITEMS iiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiii
LoadingTab("Loading Items...")
.Items
Global items_available=9
;properties
Dim iGfx$(items_available)
Dim iSound(items_available)
Dim iRange(items_available)
Dim iDamage(items_available)
Dim iCarry(items_available)
Dim iCarryOff1(items_available)
Dim iCarryOff2(items_available)
Dim iWidth(items_available)
Dim iTop(items_available)
Dim iBottom(items_available)
iGfx$(0)="items/announce.bmp"
iSound(0)=sWood
iRange(0)=55
iDamage(0)=3
iCarry(0)=70
iCarryOff1(0)=0
iCarryOff2(0)=25
iWidth(0)=75
iTop(0)=15
iBottom(0)=5
iGfx$(1)="items/table.bmp"
iSound(1)=sWood
iRange(1)=55
iDamage(1)=3
iCarry(1)=70
iCarryOff1(1)=0
iCarryOff2(1)=25
iWidth(1)=75
iTop(1)=15
iBottom(1)=5
iGfx$(2)="items/glass.bmp"
iSound(2)=sGlass
iRange(2)=40
iDamage(2)=10
iCarry(2)=70
iCarryOff1(2)=0
iCarryOff2(2)=25
iWidth(2)=40
iTop(2)=10
iBottom(2)=5
iGfx$(3)="items/trash.bmp"
iSound(3)=sTrash
iRange(3)=40
iDamage(3)=2
iCarry(3)=20
iCarryOff1(3)=0
iCarryOff2(3)=25
iWidth(3)=35
iTop(3)=10
iBottom(3)=7
iGfx$(4)="items/crate.bmp"
iSound(4)=sWood
iRange(4)=45
iDamage(4)=3
iCarry(4)=70
iCarryOff1(4)=2
iCarryOff2(4)=28
iWidth(4)=45
iTop(4)=10
iBottom(4)=7
iGfx$(5)="items/wire.bmp"
iSound(5)=sTrash
iRange(5)=50
iDamage(5)=7
iCarry(5)=70
iCarryOff1(5)=35
iCarryOff2(5)=45
iWidth(5)=40
iTop(5)=10
iBottom(5)=5
iGfx$(6)="items/railing.bmp"
iSound(6)=sChair
iRange(6)=45
iDamage(6)=4
iCarry(6)=70
iCarryOff1(6)=8
iCarryOff2(6)=28
iWidth(6)=53
iTop(6)=8
iBottom(6)=5
iGfx$(7)="items/ladder.bmp"
iSound(7)=sChair
iRange(7)=45
iDamage(7)=5
iCarry(7)=70
iCarryOff1(7)=0
iCarryOff2(7)=40
iWidth(7)=55
iTop(7)=20
iBottom(7)=5
iGfx$(8)="items/statue.bmp"
iSound(8)=sWood
iRange(8)=40
iDamage(8)=4
iCarry(8)=20
iCarryOff1(8)=0
iCarryOff2(8)=30
iWidth(8)=40
iTop(8)=10
iBottom(8)=5
iGfx$(9)="items/bike.bmp"
iSound(9)=sBike
iRange(9)=60
iDamage(9)=5
iCarry(9)=70
iCarryOff1(9)=20
iCarryOff2(9)=45
iWidth(9)=80
iTop(9)=10
iBottom(9)=10
;in game
Global no_items=4
Dim i(30)
Dim iType(30)
Dim iFrame(30)
Dim iState(30)
Dim iX#(30)
Dim iY#(30)
Dim iZ(30)
Dim iXOff#(30)
Dim iYOff#(30)
Dim iDir(30)
Dim iCarrier(30)
Dim pCarrying(30)
Dim chFire(30)
;menu
Global optItemLoc=1,no_itemOpts=items_available+2,optItems=no_itemOpts
Dim textItemLoc$(5)
textItemLoc$(0)="Random"
textItemLoc$(1)="Back of the arena"
textItemLoc$(2)="At the entrance"
textItemLoc$(3)="Front of the ring"
textItemLoc$(4)="Inside the ring!"
Dim textItemSet$(20)
textItemSet$(0)="Random"
textItemSet$(1)="All Tables"
textItemSet$(2)="All Glass"
textItemSet$(3)="All Trashcans"
textItemSet$(4)="All Crates"
textItemSet$(5)="All Barbed Wire"
textItemSet$(6)="All Railings"
textItemSet$(7)="All Ladders"
textItemSet$(8)="All Statues"
textItemSet$(9)="All Motorbikes"
textItemSet$(10)="One of Each"
textItemSet$(11)="Standard"

;wwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwww WEAPONS wwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwww
.Weapons
Global weaps_available=12
;properties
Dim weapGfx$(weaps_available)
Dim weapSound(weaps_available)
Dim weapRange(weaps_available)
Dim weapWidth(weaps_available)
Dim weapDamage(weaps_available)
Dim weapFrame(weaps_available)
Dim weapTop(weaps_available)
Dim weapBottom(weaps_available)
Dim weapCrushable(weaps_available)
Dim weapClimbable(weaps_available)
weapGfx$(1)="items/chair.bmp"
weapSound(1)=sChair
weapRange(1)=58
weapDamage(1)=4
weapFrame(1)=500
weapWidth(1)=40
weapTop(1)=20
weapBottom(1)=5
weapCrushable(1)=1
weapClimbable(1)=1
weapGfx$(2)="items/hammer.bmp"
weapSound(2)=sHit(4)
weapRange(2)=58
weapDamage(2)=5
weapFrame(2)=980
weapWidth(2)=40
weapTop(2)=5
weapBottom(2)=10
weapCrushable(2)=0
weapClimbable(2)=1
weapGfx$(3)="items/mic.bmp"
weapSound(3)=sMic
weapRange(3)=45
weapDamage(3)=2
weapFrame(3)=530
weapWidth(3)=25
weapTop(3)=10
weapBottom(3)=10
weapCrushable(3)=1
weapClimbable(3)=1
weapGfx$(4)="items/belt01.bmp"
weapSound(4)=sHit(4)
weapRange(4)=43
weapDamage(4)=4
weapFrame(4)=550
weapWidth(4)=40
weapTop(4)=5
weapBottom(4)=10
weapCrushable(4)=1
weapClimbable(4)=1
weapGfx$(5)="items/belt02.bmp"
weapSound(5)=sHit(4)
weapRange(5)=43
weapDamage(5)=4
weapFrame(5)=590
weapWidth(5)=40
weapTop(5)=5
weapBottom(5)=10
weapCrushable(5)=1
weapClimbable(5)=1
weapGfx$(6)="items/belt03.bmp"
weapSound(6)=sHit(4)
weapRange(6)=43
weapDamage(6)=4
weapFrame(6)=630
weapWidth(6)=40
weapTop(6)=5
weapBottom(6)=10
weapCrushable(6)=1
weapClimbable(6)=1
weapGfx$(7)="items/tnt.bmp"
weapSound(7)=sExplode
weapRange(7)=35
weapDamage(7)=25
weapFrame(7)=670
weapWidth(7)=40
weapTop(7)=15
weapBottom(7)=10
weapCrushable(7)=0
weapClimbable(7)=0
weapGfx$(8)="items/tacks.bmp"
weapSound(8)=sTacks
weapRange(8)=50
weapDamage(8)=6
weapFrame(8)=680
weapWidth(8)=50
weapTop(8)=15
weapBottom(8)=10
weapCrushable(8)=0
weapClimbable(8)=0
weapGfx$(9)="items/bell.bmp"
weapSound(9)=sClang
weapRange(9)=46
weapDamage(9)=5
weapFrame(9)=690
weapWidth(9)=40
weapTop(9)=15
weapBottom(9)=10
weapCrushable(9)=1
weapClimbable(9)=1
weapGfx$(10)="items/cane.bmp"
weapSound(10)=sHit(1)
weapRange(10)=58
weapDamage(10)=3
weapFrame(10)=960
weapWidth(10)=55
weapTop(10)=5
weapBottom(10)=10
weapCrushable(10)=1
weapClimbable(10)=1
weapGfx$(11)="items/barbed2x4.bmp"
weapSound(11)=sStab
weapRange(11)=58
weapDamage(11)=5
weapFrame(11)=970
weapWidth(11)=40
weapTop(11)=5
weapBottom(11)=10
weapCrushable(11)=0
weapClimbable(11)=1
weapGfx$(12)="items/gun.bmp"
weapSound(12)=sGun
weapRange(12)=400
weapDamage(12)=10
weapFrame(12)=520
weapWidth(12)=25
weapTop(12)=10
weapBottom(12)=10
weapCrushable(12)=0
weapClimbable(12)=0
;in game
Global no_weaps=4
Dim weap(40)
Dim weapType(40)
Dim weapX#(40)
Dim weapY#(40)
Dim weapDir(40)
Dim weapCarrier(40)
Dim pHolding(40)
;menu
Global optWeapLoc=1,no_weapOpts=weaps_available+2,optWeaps=no_weapOpts
Dim textWeapSet$(20)
textWeapSet$(0)="Random"
textWeapSet$(1)="All Chairs"
textWeapSet$(2)="All Hammers"
textWeapSet$(3)="All Microphones"
textWeapSet$(4)="All World Belts"
textWeapSet$(5)="All Inter Belts"
textWeapSet$(6)="All Tag Belts"
textWeapSet$(7)="All TNT"
textWeapSet$(8)="All Thumbtacks"
textWeapSet$(9)="All Bells"
textWeapSet$(10)="All Canes"
textWeapSet$(11)="All Barbed 2x4's"
textWeapSet$(12)="All Guns"
textWeapSet$(13)="One of Each"
textWeapSet$(14)="Standard"
Dim weapName$(12)
weapName$(0)="None"
weapName$(1)="Chair"
weapName$(2)="Hammer"
weapName$(3)="Microphone"
weapName$(4)="Fake World Belt"
weapName$(5)="Fake Inter Belt"
weapName$(6)="Fake Tag Belt"
weapName$(7)="TNT"
weapName$(8)="Thumbtacks"
weapName$(9)="Bell"
weapName$(10)="Cane"
weapName$(11)="Barbed 2x4"
weapName$(12)="Gun"

;vvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvv PLAYER VARIABLES vvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvv
.Players
Dim pTurned(30)
Dim pChar(charWorldLimit)
Dim pName$(30)
Dim pTag$(30)
Dim wX#(30)
Dim pX#(30)
Dim pY#(30)
Dim pZ(30)
Dim pOldX#(30)
Dim pOldY#(30)
Dim pFrame(30)
Dim pOldFrame(30)
Dim pStatue(30)
Dim pJob(30)
Dim gfxHead(30)
Dim gfxBody(30)
Dim gfxLegs(30)
Dim pHeadFlip(30)
Dim pBodyFlip(30)
Dim pLegsFlip(30)
Dim pHead(30)
Dim pHeadF(30)
Dim pHeadX#(30)
Dim pHeadY#(30)
Dim pHeadZ(30)
Dim pBody(30)
Dim pBodyF(30)
Dim pBodyX#(30)
Dim pBodyY#(30)
Dim pBodyZ(30)
Dim pLegs(30)
Dim pLegsF(30)
Dim pLegsX#(30)
Dim pLegsY#(30)
Dim pLegsZ(30)
Dim pFallDir(30) ;0=right, 1=left
Dim pDir(30) ;0=facing right, 1=left
Dim pBloody(30)
Dim pTalkHead(30) 
Dim pControl(30) ;0=cpu, 1=keys, 2=pad
Dim pReady(30)
Dim pDazed(30)
Dim pDazeTim(30)
Dim pHurting(30)
Dim pHurtReady(30)
Dim pFriction(30)
Dim pTBFriction(30)
Dim pDown(30)
Dim pDT(30)
Dim pGrappling(30)
Dim pGrappler(30)
Dim pSubmitting(30)
Dim pInjured(30)
Dim pGround(30)
Dim pSpecial(30) ;is it on or off?
Dim pSpecialTim(30)
Dim pSpecLaunch(30)
Dim pHeat(30) 
Dim pWatched(30) ;under a referees gaze?
Dim pWatcher(30)
Dim pHide(30)
;attributes
Dim pHeel(30) ;0=face, 1=heel
Dim pSpeed#(30) 
Dim pDefSpeed#(30) 
Dim pHP(30)
Dim pHealth(30)
Dim pHealthMax(30)
Global maxHealth=200
Dim attPop(30) ;Popularity (affects entertainment and heat)
Dim attEnd(30) ;Endurance (ability to recover)
Dim attTough(30)
Dim attStr(30) ;Strength (affects damage and execution)
Dim attSkl(30) ;Skill (affects execution)
Dim attAgl(30) ;Agility (affects speed and execution)
Dim attHap(30) ;Happiness (loyalty)
Dim attAtt(30) ;Attitude (affects co-operation)
Dim attWeapon(30)
Dim pFriend(30)
Dim pEnemy(30)
Dim pManager(30)
Dim pManaging(30)
;theme music
Dim attTheme(30)
Dim attPitch(30)
Dim chTheme(30)
;animations
Dim pAnim(30)
Dim pLoopTim(30)
Dim pAnimTim(30)
Dim pAnimLim(30)
Dim pBreathe(30)
Dim pTBreathe(30)
Dim pRunFrame(30)
Dim pStandFrame(30)
Dim pCrouchFrame(30)
Dim pDeadFrame(30)
Dim pSellFrameA(30)
Dim pSellFrameB(30)
Dim pTauntFrame(30)
Dim pTauntSpeed(30)
;pinning & regulation
Dim pTapping(30)
Dim pWrenchTim(30)
Dim pPinning(30)
Dim pPinner(30)
Dim pPinFrame(30)
Dim pPinnedFrame(30)
Dim pKickoutFrame(30)
Dim pPinStyle(30)
Dim pCounting(30) ;who the referee is checking
Dim pCounter(30) ;who's their personal ref?
Dim pCount(30) ;the 3 count
Dim pCountSpeed(30)
Dim pFallsFor(30)
Dim pFallsAgainst(30)
Dim pRefsMan(30)
Dim pRefsV(30)
;AI
Global cpuAware=50,cpuIntensity=17
Dim wTX1#(30)
Dim wTX2#(30)
Dim pTY1#(30)
Dim pTY2#(30)
Dim pWalkAtt(30)
Dim pFoc(30) 
Dim pItemFoc(30) 
Dim pWeapFoc(30) 
Dim pTauntAtt(30)
Dim pTaunter(30)
Dim pSatisfied(30)
Dim pNowhere(30)
Dim pInterfereTim(30)
Dim pInterfereSec(30)
Global no_atts=9
Dim cUpTim(30)
Dim cDownTim(30)
Dim cLeftTim(30)
Dim cRightTim(30)
;controllers
Dim cUp(30)
Dim cDown(30)
Dim cLeft(30)
Dim cRight(30)
Dim cPunch(30)
Dim cKick(30)
Dim cBig(30)
Dim cGrab(30)
Dim cPick(30)
Dim cPin(30)
Dim cBurn(30)
Dim cTaunt(30)
Global controller
Dim controlchar(3)
Dim controltim(3)
;move sets
Dim pInitX#(30)
Dim pInitY#(30)
Dim pInitZ(30)
Dim pInitDir(30)
Dim movSpec(30)
Dim movA(30)
Dim movAUp(30)
Dim movADown(30)
Dim movALeft(30)
Dim movARight(30)
Dim movB(30)
Dim movBUp(30)
Dim movBDown(30)
Dim movBLeft(30)
Dim movBRight(30)
Dim movC(30)
Dim movCUp(30)
Dim movCDown(30)
Dim movCLeft(30)
Dim movCRight(30)
Dim subAHead(30)
Dim subBHead(30)
Dim subCHead(30)
Dim subALegs(30)
Dim subBLegs(30)
Dim subCLegs(30)
;world limits
Dim lLeft(30)
Dim lRight(30)
Dim lTop(30)
Dim lBot(30)
Dim pInside(30)

;ssssssssssssssssssssssssssss STYLES ssssssssssssssssssssssssssssssssssssssssssssssssss
.Styles
;run style data
Dim pRunStyle(30)
Dim pStandStyle(30)
Dim pSpecialRun(30)
Dim pSpecialStand(30)
Global no_stances=16
Dim Stance(no_stances)
Stance(1)=1
Stance(2)=50
Stance(3)=30
Stance(4)=60
Stance(5)=70
Stance(6)=80 
Stance(7)=90 
Stance(8)=10
Stance(9)=24
Stance(10)=35 
Stance(11)=45 
Stance(12)=55
Stance(13)=75
Stance(14)=65
Stance(15)=85
Stance(16)=15
;belt style data
Dim pBeltStyle(30)
Dim BeltStance(4)
BeltStance(1)=550
BeltStance(2)=560
BeltStance(3)=570
BeltStance(4)=580 
Dim BeltOff(6)
BeltOff(4)=0
BeltOff(5)=40
BeltOff(6)=80
;punch style data
Dim pPunchStyle(30)
Global no_punches=19
Dim PunchFrameA(no_punches)
Dim PunchFrameB(no_punches)
Dim PunchRange(no_punches)
PunchFrameA(1)=104
PunchFrameB(1)=200
PunchRange(1)=43
PunchFrameA(2)=101
PunchFrameB(2)=201
PunchRange(2)=43
PunchFrameA(3)=102
PunchFrameB(3)=201
PunchRange(3)=43
PunchFrameA(4)=103
PunchFrameB(4)=201
PunchRange(4)=43
PunchFrameA(5)=104
PunchFrameB(5)=201
PunchRange(5)=43
PunchFrameA(6)=99
PunchFrameB(6)=201
PunchRange(6)=43
PunchFrameA(7)=99
PunchFrameB(7)=202
PunchRange(7)=53
PunchFrameA(8)=100
PunchFrameB(8)=200
PunchRange(8)=43
PunchFrameA(9)=101
PunchFrameB(9)=200
PunchRange(9)=43
PunchFrameA(10)=102
PunchFrameB(10)=200
PunchRange(10)=43
PunchFrameA(11)=103
PunchFrameB(11)=200
PunchRange(11)=43
PunchFrameA(12)=36
PunchFrameB(12)=200
PunchRange(12)=43
PunchFrameA(13)=46
PunchFrameB(13)=201
PunchRange(13)=43
PunchFrameA(14)=46
PunchFrameB(14)=200
PunchRange(14)=43
PunchFrameA(15)=56
PunchFrameB(15)=201
PunchRange(15)=43
PunchFrameA(16)=71
PunchFrameB(16)=201
PunchRange(16)=43
PunchFrameA(17)=76
PunchFrameB(17)=201
PunchRange(17)=43
PunchFrameA(18)=76
PunchFrameB(18)=200
PunchRange(18)=43
PunchFrameA(19)=81
PunchFrameB(19)=201
PunchRange(19)=43
;kick style data
Dim pKickStyle(30)
Global no_kicks=21
Dim KickFrameA(no_kicks)
Dim KickFrameB(no_kicks)
Dim KickRange(no_kicks)
KickFrameA(1)=120
KickFrameB(1)=220
KickRange(1)=60
KickFrameA(2)=120
KickFrameB(2)=221
KickRange(2)=60
KickFrameA(3)=120
KickFrameB(3)=222
KickRange(3)=60
KickFrameA(4)=122
KickFrameB(4)=232
KickRange(4)=50
KickFrameA(5)=120
KickFrameB(5)=224
KickRange(5)=60
KickFrameA(6)=124
KickFrameB(6)=224
KickRange(6)=60
KickFrameA(7)=124
KickFrameB(7)=220
KickRange(7)=60
KickFrameA(8)=124
KickFrameB(8)=221
KickRange(8)=60
KickFrameA(9)=124
KickFrameB(9)=222
KickRange(9)=60
KickFrameA(10)=122
KickFrameB(10)=230
KickRange(10)=53
KickFrameA(11)=121
KickFrameB(11)=225
KickRange(11)=53
KickFrameA(12)=121
KickFrameB(12)=226
KickRange(12)=53
KickFrameA(13)=121
KickFrameB(13)=227
KickRange(13)=53
KickFrameA(14)=121
KickFrameB(14)=228
KickRange(14)=53
KickFrameA(15)=122
KickFrameB(15)=231
KickRange(15)=53
KickFrameA(16)=123
KickFrameB(16)=225
KickRange(16)=53
KickFrameA(17)=123
KickFrameB(17)=226
KickRange(17)=53
KickFrameA(18)=123
KickFrameB(18)=227
KickRange(18)=53
KickFrameA(19)=2
KickFrameB(19)=231
KickRange(19)=53
KickFrameA(20)=56
KickFrameB(20)=231
KickRange(20)=53
KickFrameA(21)=61
KickFrameB(21)=231
KickRange(21)=53
;big attack style data
Dim pBigStyle(30)
Dim pFlyStyle(30)
Global no_bigs=25
Dim BigFrameA(no_bigs)
Dim BigFrameB(no_bigs)
Dim BigRange(no_bigs)
Dim BigTravel#(no_bigs)
Dim BigDamage(no_bigs)
Dim BigSound(no_bigs)
;jumping kick1
BigFrameA(1)=140
BigFrameB(1)=254
BigRange(1)=60
BigTravel#(1)=0.7
BigDamage(1)=3
BigSound(1)=sHit(1)
;jumping kick2
BigFrameA(2)=142
BigFrameB(2)=255
BigRange(2)=60
BigTravel#(2)=0.7
BigDamage(2)=3
BigSound(2)=sHit(1)
;jumping kick3
BigFrameA(3)=140
BigFrameB(3)=257
BigRange(3)=60
BigTravel#(3)=0.7
BigDamage(3)=3
BigSound(3)=sHit(1)
;jumping k3ck4
BigFrameA(4)=151
BigFrameB(4)=258
BigRange(4)=60
BigTravel#(4)=0.7
BigDamage(4)=3
BigSound(4)=sHit(1)
;jumping kick5
BigFrameA(5)=142
BigFrameB(5)=259
BigRange(5)=60
BigTravel#(5)=0.7
BigDamage(5)=3
BigSound(5)=sHit(1)
;jumping kick6
BigFrameA(6)=140
BigFrameB(6)=260
BigRange(6)=60
BigTravel#(6)=0.7
BigDamage(6)=3
BigSound(6)=sHit(1)
;jumping kick7
BigFrameA(7)=148
BigFrameB(7)=262
BigRange(7)=60
BigTravel#(7)=0.7
BigDamage(7)=3
BigSound(7)=sHit(1)
;handstand
BigFrameA(8)=153
BigFrameB(8)=251
BigRange(8)=35
BigTravel#(8)=0.1
BigDamage(8)=5
BigSound(8)=sHit(3)
;spear 1
BigFrameA(9)=154
BigFrameB(9)=248
BigRange(9)=50
BigTravel#(9)=0.8
BigDamage(9)=4
BigSound(9)=sHit(3)
;spear 2
BigFrameA(10)=154
BigFrameB(10)=246
BigRange(10)=50
BigTravel#(10)=0.8
BigDamage(10)=4
BigSound(10)=sHit(3)
;elbow1
BigFrameA(11)=142
BigFrameB(11)=241
BigRange(11)=45
BigTravel#(11)=0.6
BigDamage(11)=3
BigSound(11)=sHit(2)
;knee
BigFrameA(12)=145
BigFrameB(12)=253
BigRange(12)=40
BigTravel#(12)=0.7
BigDamage(12)=3
BigSound(12)=sHit(2)
;pants chair
BigFrameA(13)=155
BigFrameB(13)=505
BigRange(13)=65
BigTravel#(13)=0.0
BigDamage(13)=8
BigSound(13)=sChair
;pants brass
BigFrameA(14)=155
BigFrameB(14)=282
BigRange(14)=40
BigTravel#(14)=0.0
BigDamage(14)=8
BigSound(14)=sHit(4)
;big punch1
BigFrameA(15)=102
BigFrameB(15)=203
BigRange(15)=50
BigTravel#(15)=0.5
BigDamage(15)=3
BigSound(15)=sHit(1)
;big punch2
BigFrameA(16)=102
BigFrameB(16)=242
BigRange(16)=50
BigTravel#(16)=0.5
BigDamage(16)=3
BigSound(16)=sHit(1)
;big punch3
BigFrameA(17)=150
BigFrameB(17)=242
BigRange(17)=50
BigTravel#(17)=0.5
BigDamage(17)=3
BigSound(17)=sHit(1)
;big punch7
BigFrameA(18)=147
BigFrameB(18)=242
BigRange(18)=50
BigTravel#(18)=0.6
BigDamage(18)=3
BigSound(18)=sHit(1)
;pants hammer
BigFrameA(19)=155
BigFrameB(19)=985
BigRange(19)=58
BigTravel#(19)=0.0
BigDamage(19)=5
BigSound(19)=sHit(4)
;pants salt
BigFrameA(20)=155
BigFrameB(20)=280
BigRange(20)=60
BigTravel#(20)=0.0
BigDamage(20)=1
BigSound(20)=sShuffle
;pants shard
BigFrameA(21)=155
BigFrameB(21)=281
BigRange(21)=40
BigTravel#(21)=0.0
BigDamage(21)=10
BigSound(21)=sStab
;pants mic
BigFrameA(22)=155
BigFrameB(22)=535
BigRange(22)=45
BigTravel#(22)=0.0
BigDamage(22)=5
BigSound(22)=sMic
;pants bell
BigFrameA(23)=155
BigFrameB(23)=695
BigRange(23)=45
BigTravel#(23)=0.0
BigDamage(23)=5
BigSound(23)=sBell
;pants cane
BigFrameA(24)=155
BigFrameB(24)=965
BigRange(24)=58
BigTravel#(24)=0.0
BigDamage(24)=5
BigSound(24)=sHit(1)
;pants barbed
BigFrameA(25)=155
BigFrameB(25)=975
BigRange(25)=58
BigTravel#(25)=0.0
BigDamage(25)=5
BigSound(25)=sStab
;STOMP style data
Dim pStompStyle(30)
Global no_stomps=14
Dim StompFrameA(no_stomps)
Dim StompFrameB(no_stomps)
StompFrameA(1)=99
StompFrameB(1)=1
StompFrameA(2)=99
StompFrameB(2)=60
StompFrameA(3)=99
StompFrameB(3)=403
StompFrameA(4)=104
StompFrameB(4)=1
StompFrameA(5)=104
StompFrameB(5)=403
StompFrameA(6)=104
StompFrameB(6)=405
StompFrameA(7)=124
StompFrameB(7)=70
StompFrameA(8)=124
StompFrameB(8)=403
StompFrameA(9)=146
StompFrameB(9)=1
StompFrameA(10)=146
StompFrameB(10)=403
StompFrameA(11)=230
StompFrameB(11)=1
StompFrameA(12)=230
StompFrameB(12)=50
StompFrameA(13)=230
StompFrameB(13)=60
StompFrameA(14)=230
StompFrameB(14)=403
;CRUSH style data
Dim pCrushStyle(30)
Dim pSplashStyle(30)
Global no_crushes=48
Dim CrushFrameA(no_crushes)
Dim CrushFrameB(no_crushes)
CrushFrameA(1)=145
CrushFrameB(1)=400
CrushFrameA(2)=145
CrushFrameB(2)=490
CrushFrameA(3)=146
CrushFrameB(3)=263
CrushFrameA(4)=151
CrushFrameB(4)=400
CrushFrameA(5)=151
CrushFrameB(5)=263
CrushFrameA(6)=262
CrushFrameB(6)=400
CrushFrameA(7)=241
CrushFrameB(7)=263
CrushFrameA(8)=241
CrushFrameB(8)=490
CrushFrameA(9)=251
CrushFrameB(9)=475
CrushFrameA(10)=49
CrushFrameB(10)=174
CrushFrameA(11)=257
CrushFrameB(11)=400
CrushFrameA(12)=49
CrushFrameB(12)=176
CrushFrameA(13)=150
CrushFrameB(13)=264
CrushFrameA(14)=159
CrushFrameB(14)=272
CrushFrameA(15)=151
CrushFrameB(15)=265
CrushFrameA(16)=151
CrushFrameB(16)=266
CrushFrameA(17)=160
CrushFrameB(17)=272
CrushFrameA(18)=156
CrushFrameB(18)=268
CrushFrameA(19)=156
CrushFrameB(19)=269
CrushFrameA(20)=157
CrushFrameB(20)=268
CrushFrameA(21)=157
CrushFrameB(21)=269
CrushFrameA(22)=162
CrushFrameB(22)=290
CrushFrameA(23)=162
CrushFrameB(23)=291
CrushFrameA(24)=162
CrushFrameB(24)=292
CrushFrameA(25)=167
CrushFrameB(25)=296
CrushFrameA(26)=163
CrushFrameB(26)=290
CrushFrameA(27)=163
CrushFrameB(27)=291
CrushFrameA(28)=163
CrushFrameB(28)=292
CrushFrameA(29)=169
CrushFrameB(29)=296
CrushFrameA(30)=164
CrushFrameB(30)=290
CrushFrameA(31)=164
CrushFrameB(31)=291
CrushFrameA(32)=171
CrushFrameB(32)=290
CrushFrameA(33)=172
CrushFrameB(33)=296
CrushFrameA(34)=165
CrushFrameB(34)=290
CrushFrameA(35)=165
CrushFrameB(35)=291
CrushFrameA(36)=165
CrushFrameB(36)=292
CrushFrameA(37)=158
CrushFrameB(37)=173
CrushFrameA(38)=166
CrushFrameB(38)=290
CrushFrameA(39)=166
CrushFrameB(39)=291
CrushFrameA(40)=171
CrushFrameB(40)=291
CrushFrameA(41)=171
CrushFrameB(41)=292
CrushFrameA(42)=172
CrushFrameB(42)=290
CrushFrameA(43)=172
CrushFrameB(43)=291
CrushFrameA(44)=172
CrushFrameB(44)=292
CrushFrameA(45)=158
CrushFrameB(45)=174
CrushFrameA(46)=169
CrushFrameB(46)=295
CrushFrameA(47)=170
CrushFrameB(47)=295
CrushFrameA(48)=171
CrushFrameB(48)=295

;TAUNT style data
Dim pTaunt1(30)
Dim pTaunt2(30)
Dim pTaunt3(30)
Dim pTaunt4(30)
Dim pTaunt5(30)
Dim pTauntX(30)
Global no_taunts=25
Dim TauntFrameA(no_taunts)
Dim TauntFrameB(no_taunts)
TauntFrameA(1)=80
TauntFrameB(1)=84
TauntFrameA(2)=83
TauntFrameB(2)=80
TauntFrameA(3)=5
TauntFrameB(3)=70
TauntFrameA(4)=24
TauntFrameB(4)=27
TauntFrameA(5)=90
TauntFrameB(5)=94
TauntFrameA(6)=70
TauntFrameB(6)=74
TauntFrameA(7)=155
TauntFrameB(7)=1000
TauntFrameA(8)=155
TauntFrameB(8)=1001
TauntFrameA(9)=30
TauntFrameB(9)=34
TauntFrameA(10)=15
TauntFrameB(10)=18
TauntFrameA(11)=496
TauntFrameB(11)=497
TauntFrameA(12)=496
TauntFrameB(12)=499
TauntFrameA(13)=35
TauntFrameB(13)=39
TauntFrameA(14)=45
TauntFrameB(14)=49
TauntFrameA(15)=55
TauntFrameB(15)=59
TauntFrameA(16)=75
TauntFrameB(16)=79
TauntFrameA(17)=75
TauntFrameB(17)=83
TauntFrameA(18)=75
TauntFrameB(18)=38
TauntFrameA(19)=45
TauntFrameB(19)=38
TauntFrameA(20)=80
TauntFrameB(20)=35
TauntFrameA(21)=80
TauntFrameB(21)=48
TauntFrameA(22)=53
TauntFrameB(22)=65
TauntFrameA(23)=53
TauntFrameB(23)=85
TauntFrameA(24)=65
TauntFrameB(24)=69
TauntFrameA(25)=85
TauntFrameB(25)=89


;/////////////////////////// BORING MENU STUFF ///////////////////////////////////////
LoadingTab("Loading Characters...")
.Chars
Global copysource,copytarget,copytype,editing,moveAccess
;--------1
Global tempHead1,tempBody1,tempLegs1
Global tempHead2,tempBody2,tempLegs2
Global tempHead3,tempBody3,tempLegs3
Global tempPop,tempEnd,tempStr,tempSkl,tempAgl
Global tempFriend,tempEnemy,tempManager,tempName$,tempTheme,tempPitch
Global tempTough,tempCharm,tempHap,tempAtt,tempSalary,tempAge
Global tempContract,tempRealFriend,tempRealEnemy,tempLight,tempYear
;----------2
Global tempHeel
Global tempRunStyle
Global tempStandStyle
Global tempSpecialRun
Global tempSpecialStand
Global tempBeltStyle
Global tempWeapon
Global tempPunchStyle
Global tempKickStyle
Global tempBigStyle
Global tempStompStyle
Global tempCrushStyle
Global tempFlyStyle
Global tempSplashStyle
Global tempSellFrameA
Global tempSellFrameB
Global tempPinStyle
Global tempTaunt1
Global tempTaunt2
Global tempTaunt3
Global tempTaunt4
Global tempTaunt5
Global tempTauntX
Global tempMovSpec
Global tempMovA
Global tempMovAUp
Global tempMovADown
Global tempMovALeft
Global tempMovARight
Global tempMovB
Global tempMovBUp
Global tempMovBDown
Global tempMovBLeft
Global tempMovBRight
Global tempMovC
Global tempMovCUp
Global tempMovCDown
Global tempMovCLeft
Global tempMovCRight
Global tempSubAHead
Global tempSubBHead
Global tempSubCHead
Global tempSubALegs
Global tempSubBLegs
Global tempSubCLegs

;DATA -----1 (appearance)
Dim charName$(charWorldLimit)
Dim charHead1(charWorldLimit)
Dim charBody1(charWorldLimit)
Dim charLegs1(charWorldLimit)
Dim charHead2(charWorldLimit)
Dim charBody2(charWorldLimit)
Dim charLegs2(charWorldLimit)
Dim charHead3(charWorldLimit)
Dim charBody3(charWorldLimit)
Dim charLegs3(charWorldLimit)
Dim charPop(charWorldLimit) ;Popularity (affects entertainment and heat)
Dim charEnd(charWorldLimit) ;Stamina (ability to recover in the ring)
Dim charStr(charWorldLimit) ;Strength (affects damage and execution)
Dim charSkl(charWorldLimit) ;Skill (affects execution)
Dim charAgl(charWorldLimit) ;Agility (affects speed and execution)
Dim charFriend(charWorldLimit)
Dim charEnemy(charWorldLimit)
Dim charManager(charWorldLimit)
Dim charTheme(charWorldLimit)
Dim charPitch(charWorldLimit)
;----------2 (styles)
Dim charHeel(charWorldLimit) ;0=face, 1=heel
Dim charRunStyle(charWorldLimit)
Dim charStandStyle(charWorldLimit)
Dim charSpecialRun(charWorldLimit)
Dim charSpecialStand(charWorldLimit)
Dim charBeltStyle(charWorldLimit)
Dim charWeapon(charWorldLimit)
Dim charPunchStyle(charWorldLimit)
Dim charKickStyle(charWorldLimit)
Dim charBigStyle(charWorldLimit)
Dim charStompStyle(charWorldLimit)
Dim charCrushStyle(charWorldLimit)
Dim charFlyStyle(charWorldLimit)
Dim charSplashStyle(charWorldLimit)
Dim charSellFrameA(charWorldLimit)
Dim charSellFrameB(charWorldLimit)
Dim charPinStyle(charWorldLimit)
Dim charTaunt1(charWorldLimit)
Dim charTaunt2(charWorldLimit)
Dim charTaunt3(charWorldLimit)
Dim charTaunt4(charWorldLimit)
Dim charTaunt5(charWorldLimit)
Dim charTauntX(charWorldLimit)
Dim charMovSpec(charWorldLimit)
Dim charMovA(charWorldLimit)
Dim charMovAUp(charWorldLimit)
Dim charMovADown(charWorldLimit)
Dim charMovALeft(charWorldLimit)
Dim charMovARight(charWorldLimit)
Dim charMovB(charWorldLimit)
Dim charMovBUp(charWorldLimit)
Dim charMovBDown(charWorldLimit)
Dim charMovBLeft(charWorldLimit)
Dim charMovBRight(charWorldLimit)
Dim charMovC(charWorldLimit)
Dim charMovCUp(charWorldLimit)
Dim charMovCDown(charWorldLimit)
Dim charMovCLeft(charWorldLimit)
Dim charMovCRight(charWorldLimit)
Dim charSubAHead(charWorldLimit)
Dim charSubBHead(charWorldLimit)
Dim charSubCHead(charWorldLimit)
Dim charSubALegs(charWorldLimit)
Dim charSubBLegs(charWorldLimit)
Dim charSubCLegs(charWorldLimit)
;----------3 (additional!)
Dim charHealth(charWorldLimit) ;current health
Dim charFed(charWorldLimit) ;home
Dim charTough(charWorldLimit) ;Toughness (ability to weather injury and blood)
Dim charCharm(charWorldLimit) ;Charisma (ability to attain and maintain popularity)
Dim charHap(charWorldLimit) ;Happiness (loyalty)
Dim charAtt(charWorldLimit) ;Attitude (affects co-operation)
Dim charSalary(charWorldLimit) ;cost per performance
Dim charTrain(charWorldLimit) ;what (if anything) is being trained (1=come home)
Dim charInjury(charWorldLimit) ;injury depth
Dim charVacant(charWorldLimit) ;days out for misc reasons
Dim charAge(charWorldLimit) ;character's experience
Dim charContract(charWorldLimit) ;weeks left with current promotion
Dim charRealFriend(charWorldLimit)
Dim charRealEnemy(charWorldLimit)
Dim charWorked(charWorldLimit) ;used tonight?
Dim charMatches(charWorldLimit) ;experience
Dim charLight(charWorldLimit)
Dim charArrived(charWorldLimit) ;just bought?
;old values
Dim charOldHealth(charWorldLimit)
Dim charOldPop(charWorldLimit)
Dim charOldEnd(charWorldLimit)
Dim charOldStr(charWorldLimit)
Dim charOldSkl(charWorldLimit)
Dim charOldAgl(charWorldLimit)
Dim charOldCharm(charWorldLimit)
Dim charOldTough(charWorldLimit)
Dim charOldHap(charWorldLimit)
Dim charOldAtt(charWorldLimit)
Dim charOldInjury(charWorldLimit)
Dim charOldVacant(charWorldLimit)
Dim charOldFed(charWorldLimit)
;improvements
Dim charNewHealth(charWorldLimit)
Dim charNewPop(charWorldLimit)
Dim charNewEnd(charWorldLimit)
Dim charNewStr(charWorldLimit)
Dim charNewSkl(charWorldLimit)
Dim charNewAgl(charWorldLimit)
Dim charNewCharm(charWorldLimit)
Dim charNewTough(charWorldLimit)
Dim charNewHap(charWorldLimit)
Dim charNewAtt(charWorldLimit)
Dim charEvent(charWorldLimit)
Dim charRoided(charWorldLimit)
Dim charCostumeChange(charWorldLimit)
Dim charStyleChange(charWorldLimit)
Dim charThought(charWorldLimit)

;EVENTS
.Events
Global newArrival,deviant
Dim eChar(charWorldLimit) ;who is the subject?
Dim eEvent(charWorldLimit) ;what is the event?
Dim eFoc(charWorldLimit) ;what is the browser status?

;BODY PARTS
.BodyParts
;Heads
Global no_heads=180
Global gHeads=LoadAnimImage("chars/heads/heads.png",30,30,0,180)
MaskImage gHeads,255,0,255
Global gHeadsFlip=CopyImage(gHeads)
ScaleImage gHeadsFlip,-1,1
Dim dirHead$(no_heads)
For count=1 To no_heads
 If count<10 Then dirHead$(count)="chars/heads/head0"+count+".png" Else dirHead$(count)="chars/heads/head"+count+".png"
Next
;Bodies
Global no_bodies=91
Global gBodies=LoadAnimImage("chars/bodies/bodies.png",105,65,0,91)
MaskImage gBodies,255,0,255
Global gBodiesFlip=CopyImage(gBodies)
ScaleImage gBodiesFlip,-1,1
Dim dirBody$(no_bodies)
For count=1 To no_bodies
 If count<10 Then dirBody$(count)="chars/bodies/body0"+count+".png" Else dirBody$(count)="chars/bodies/body"+count+".png"
Next
;Legs
Global no_legs=80
Global gLegs=LoadAnimImage("chars/legs/legs.png",130,70,0,80)
MaskImage gLegs,255,0,255
;Global gLegsFlip=CopyImage(gLegs)
;ScaleImage gLegsFlip,-1,1
Dim dirLegs$(no_legs)
For count=1 To no_legs
 If count<10 Then dirLegs$(count)="chars/legs/legs0"+count+".png" Else dirLegs$(count)="chars/legs/legs"+count+".png"
Next

;COMPATABILITY (0=any, 1=white, 2=tanned, 3=black)
;gender
Dim headGender(200) ;(0=male, 1=female)
For count=1 To no_heads
 headGender(count)=0
Next
headGender(17)=1 : headGender(18)=1 : headGender(19)=1 : headGender(26)=1 : headGender(156)=1
headGender(133)=1 : headGender(134)=1 : headGender(135)=1 : headGender(136)=1 : headGender(137)=1
;heads 
Dim headRace(200)
For count=1 To no_heads
 headRace(count)=1
Next
headRace(6)=0 : headRace(14)=0 : headRace(16)=0 : headRace(86)=0 : headRace(87)=0
headRace(9)=2 : headRace(22)=2 : headRace(101)=2 : headRace(102)=2
headRace(20)=3 : headRace(21)=3 : headRace(23)=3 : headRace(24)=3 : headRace(26)=3
headRace(48)=3 : headRace(50)=3 : headRace(62)=3 : headRace(83)=3 : headRace(90)=3
headRace(91)=3 : headRace(97)=3 : headRace(98)=3 : headRace(118)=3 : headRace(126)=3
headRace(151)=3 : headRace(152)=3 : headRace(153)=3 : headRace(162)=3 : headRace(173)=3
;bodies
Dim bodyRace(100)
For count=1 To no_bodies
 bodyRace(count)=1
Next
bodyRace(53)=0 : bodyRace(59)=0 : bodyRace(81)=0 : bodyRace(90)=0
bodyRace(10)=2 : bodyRace(11)=2 : bodyRace(27)=2 : bodyRace(35)=2
bodyRace(28)=3 : bodyRace(29)=3 : bodyRace(30)=3 : bodyRace(31)=3 : bodyRace(32)=3 : bodyRace(39)=3
bodyRace(57)=3 : bodyRace(60)=3 : bodyRace(71)=3 : bodyRace(73)=3 : bodyRace(74)=3 : bodyRace(85)=3
;legs
Dim legsRace(100)
For count=1 To no_legs
 legsRace(count)=0
Next
legsRace(1)=1 : legsRace(3)=1 : legsRace(6)=1 : legsRace(7)=1 : legsRace(10)=1 : legsRace(15)=1
legsRace(18)=1 : legsRace(19)=1 : legsRace(20)=1 : legsRace(21)=1 : legsRace(23)=1 : legsRace(27)=1
legsRace(28)=1 : legsRace(29)=1 : legsRace(30)=1 : legsRace(31)=1 : legsRace(32)=1 : legsRace(35)=1
legsRace(36)=1 : legsRace(41)=1 : legsRace(43)=1 : legsRace(50)=1 : legsRace(51)=1 : legsRace(52)=1
legsRace(63)=1 : legsRace(64)=1 : legsRace(65)=1 : legsRace(66)=1 : legsRace(67)=1 : legsRace(69)=1
legsRace(70)=1: legsRace(73)=1 : legsRace(75)=1 : legsRace(78)=1 : legsRace(79)=1 : legsRace(80)=1
legsRace(8)=2 : legsRace(25)=2
legsRace(33)=3 : legsRace(57)=3 : legsRace(58)=3 : legsRace(72)=3 : legsRace(74)=3

;MOVE data
.Moves
Global no_moves=57
Dim movNorm(200)
movNorm(1)=104
movNorm(2)=105
movNorm(3)=106
movNorm(4)=107
movNorm(5)=108
movNorm(6)=109
movNorm(7)=110
movNorm(8)=111
movNorm(9)=112
movNorm(10)=113
movNorm(11)=114
movNorm(12)=115
movNorm(13)=116
movNorm(14)=117
movNorm(15)=118
movNorm(16)=119
movNorm(17)=120
movNorm(18)=121
movNorm(19)=122
movNorm(20)=123
movNorm(21)=300
movNorm(22)=301
movNorm(23)=302
movNorm(24)=303
movNorm(25)=304
movNorm(26)=305
movNorm(27)=124
movNorm(28)=125
movNorm(29)=126
movNorm(30)=127
movNorm(31)=128
movNorm(32)=129
movNorm(33)=130
movNorm(34)=131
movNorm(35)=132
movNorm(36)=133
movNorm(37)=134
movNorm(38)=135
movNorm(39)=136
movNorm(40)=137
movNorm(41)=138
movNorm(42)=139
movNorm(43)=140
movNorm(44)=141
movNorm(45)=142
movNorm(46)=252
movNorm(47)=253
movNorm(48)=264
movNorm(49)=266
movNorm(50)=267
movNorm(51)=143
movNorm(52)=144
movNorm(53)=145
movNorm(54)=146
movNorm(55)=147
movNorm(56)=148
movNorm(57)=149
Global no_specials=56
Dim movSpecial(100)
movSpecial(1)=250
movSpecial(2)=251
movSpecial(3)=252
movSpecial(4)=253
movSpecial(5)=254
movSpecial(6)=255
movSpecial(7)=256
movSpecial(8)=257
movSpecial(9)=258
movSpecial(10)=259
movSpecial(11)=260
movSpecial(12)=261
movSpecial(13)=262
movSpecial(14)=263
movSpecial(15)=264
movSpecial(16)=265
movSpecial(17)=266
movSpecial(18)=267
movSpecial(19)=268
movSpecial(20)=269
movSpecial(21)=270
movSpecial(22)=113
movSpecial(23)=131
movSpecial(24)=130
movSpecial(25)=129
movSpecial(26)=127
movSpecial(27)=126
movSpecial(28)=125
movSpecial(29)=121
movSpecial(30)=116
movSpecial(31)=118
movSpecial(32)=115
movSpecial(33)=109
movSpecial(34)=106
movSpecial(35)=105
movSpecial(36)=300
movSpecial(37)=301
movSpecial(38)=302
movSpecial(39)=303
movSpecial(40)=304
movSpecial(41)=305
movSpecial(42)=133
movSpecial(43)=136
movSpecial(44)=138
movSpecial(45)=140
movSpecial(46)=141
movSpecial(47)=143
movSpecial(48)=144
movSpecial(49)=145
movSpecial(50)=271
movSpecial(51)=272
movSpecial(52)=273
movSpecial(53)=274
movSpecial(54)=146
movSpecial(55)=147
movSpecial(56)=148
Global no_subshead=20
Dim movHead(30)
movHead(1)=401
movHead(2)=402
movHead(3)=403
movHead(4)=404
movHead(5)=405
movHead(6)=406
movHead(7)=407
movHead(8)=408
movHead(9)=409
movHead(10)=410
movHead(11)=411
movHead(12)=412
movHead(13)=413
movHead(14)=414
movHead(15)=415
movHead(16)=416
movHead(17)=417
movHead(18)=418
movHead(19)=419
movHead(20)=420
Global no_subslegs=14
Dim movLegs(30)
movLegs(1)=425
movLegs(2)=426
movLegs(3)=427
movLegs(4)=428
movLegs(5)=429
movLegs(6)=430
movLegs(7)=431
movLegs(8)=432
movLegs(9)=500
movLegs(10)=433
movLegs(11)=434
movLegs(12)=435
movLegs(13)=436
movLegs(14)=437
;move names
Dim movName$(600)
movName$(104)="Body Slam"
movName$(105)="Falling Body Slam"
movName$(106)="Shoulder Breaker"
movName$(107)="Vertical Suplex"
movName$(108)="Snap Suplex"
movName$(109)="Brainbuster"
movName$(110)="Suplex Drop"
movName$(111)="Overhead Belly-to-Belly Suplex"
movName$(112)="DDT"
movName$(113)="Piledriver"
movName$(114)="Piledriver Pancake"
movName$(115)="Standing Powerbomb"
movName$(116)="Sitting Powerbomb"
movName$(117)="Press Slam"
movName$(118)="Gorilla Press Slam"
movName$(119)="Back Breaker"
movName$(120)="Belly-to-Belly Slam"
movName$(121)="Hurricanranna"
movName$(122)="German Suplex"
movName$(123)="Scoop Slam"
movName$(124)="Body Press"
movName$(125)="Spear"
movName$(126)="Spinebuster"
movName$(127)="Squatting Powerbomb"
movName$(128)="Northern Lights Suplex"
movName$(129)="Flapjack"
movName$(130)="Bulldog"
movName$(131)="Neckbreaker"
movName$(132)="Swinging Neckbreaker"
movName$(133)="Powerjack"
movName$(134)="Dragon Screw"
movName$(135)="Leg Takedown"
movName$(136)="Enziguri"
movName$(137)="Side Backbreaker"
movName$(138)="Side Slam"
movName$(139)="Gutwrench"
movName$(140)="Super Shoulder Breaker"
movName$(141)="Canadian Backbreaker"
movName$(142)="Snapmare"
movName$(143)="Step-through Neckbreaker"
movName$(144)="Neckbreak Drop"
movName$(145)="Inverted Powerslam"
movName$(146)="Tornado DDT"
movName$(147)="Reverse Suplex"
movName$(148)="Russian Legsweep"
movName$(149)="Back Body Drop"
;-------------
movName$(300)="Choke Hold"
movName$(301)="Vicious Choke Hold"
movName$(302)="Headbutts"
movName$(303)="Vicious Sleeper Hold"
movName$(304)="Sleeper Hold"
movName$(305)="Bear Hug"
;---------------------
movName$(250)="Stunner!"
movName$(251)="Lemon Crush!"
movName$(252)="Belly-to-belly Brainbuster"
movName$(253)="Pull-driver"
movName$(254)="Bridal Shower!"
movName$(255)="MDKO!"
movName$(256)="Super Press Slam!"
movName$(257)="Arabian Facebuster!"
movName$(258)="Kick-in DDT!"
movName$(259)="Sambo Suplex!"
movName$(260)="Ackrite Driver!"
movName$(261)="Tombstone!"
movName$(262)="Olympic Suplex!"
movName$(263)="Tornado Drop!"
movName$(264)="German Brainbuster"
movName$(265)="Whirlwind Stunner!"
movName$(266)="Chokeslam"
movName$(267)="Kneeling Chokeslam"
movName$(268)="Human Whip!"
movName$(269)="Pouncing MDKO!"
movName$(270)="Rolling MDKO!"
movName$(271)="The Edge!"
movName$(272)="X-Buster!"
movName$(273)="Twisting Stunner!"
movName$(274)="Mexican Driver!"
;-------------------
movName$(401)="Low Camel Clutch"
movName$(402)="Mighty Head Smash"
movName$(403)="Headlock"
movName$(404)="Vicious Headlock"
movName$(405)="Vertical Arm Wrench"
movName$(406)="Vicious Choke Hold"
movName$(407)="Head Smash"
movName$(408)="Kneeling Camel Clutch"
movName$(409)="Crossface"
movName$(410)="Choke Hold"
movName$(411)="Leg Scissors"
movName$(412)="Lying Headlock"
movName$(413)="Dragon Sleeper"
movName$(414)="Horizontal Arm Wrench"
movName$(415)="Knee To Face"
movName$(416)="Headbutt"
movName$(417)="Back Torture"
movName$(418)="Front Facelock"
movName$(419)="Shoulder Hold"
movName$(420)="Misery"
;-----------------
movName$(425)="Ankle Lock"
movName$(426)="Figure 4 Leglock"
movName$(427)="Vertical Leg Wrench"
movName$(428)="Scorpion Lock"
movName$(429)="Kneeling Liontamer"
movName$(430)="Standing Liontamer"
movName$(431)="Thigh Strain"
movName$(432)="Vicious Scorpion Lock"
movName$(433)="Liger Torture"
movName$(434)="Horizontal Leg Wrench"
movName$(435)="Knee Hold"
movName$(436)="Knee Smash"
movName$(437)="Heel Smash"
movName$(500)="Slingshot"

;CONTROLS
Global keyKick=44
Global keyPin=45
Global keyPick=46
Global keyPunch=30
Global keyGrab=31
Global keyTaunt=32
Global buttonKick=1
Global buttonPin=2
Global buttonPick=3
Global buttonPunch=4
Global buttonGrab=5
Global buttonTaunt=6
;arcade elements
Global optArcade=0,keyEscape=1,keyProceed=28
;key names
Dim Key$(255)
For count=0 To 255
 Key$(count)="?" 
Next
Key$(2)="1" : Key$(3)="2" : Key$(4)="3" : Key$(5)="4" : Key$(6)="5" : Key$(7)="6" : Key$(8)="7" : Key$(9)="8" : Key$(10)="9"
Key$(16)="Q" : Key$(17)="W" : Key$(18)="E" : Key$(19)="R" : Key$(20)="T" : Key$(21)="Y"
Key$(22)="U" : Key$(23)="I" : Key$(24)="O" : Key$(25)="P" : Key$(26)="[" : Key$(27)="]"
Key$(29)="Left Ctrl" : Key$(30)="A" : Key$(31)="S" : Key$(32)="D" : Key$(33)="F" : Key$(34)="G"
Key$(35)="H" : Key$(36)="J" : Key$(37)="K" : Key$(38)="L" : Key$(39)=";" : Key$(40)="'"
Key$(42)="Left Shift" : Key$(43)="\" : Key$(44)="Z" : Key$(45)="X" : Key$(46)="C" : Key$(47)="V"
Key$(48)="B" : Key$(49)="N" : Key$(50)="M" : Key$(51)="," : Key$(52)="." : Key$(53)="/"
Key$(54)="Right Shift" : Key$(56)="Left Alt" : Key$(157)="Right Ctrl" : Key$(184)="Right Alt"
Key$(57)="Space" : Key$(200)="Cursor Up" : Key$(208)="Cursor Down" 
Key$(203)="Cursor Left" : Key$(205)="Cursor Right" 

;CHARACTER SELECTION VARIABLES
Global no_slots
Global keysSelected=0,padSelected=0
Dim Slot(100)
Dim slotChar(100) ;who's the character in each slot
Dim slotX(100)
Dim slotY(100)
Dim charSelected(charWorldLimit) ;-1=no,0+=control method
Dim pOrder(30)
;box positions
For count=1 To no_chars
 charSelected(count)=-1
 slotChar(count)=count ;temporary measure!
Next
slotX(1)=82 : slotY(1)=200
slotX(2)=187 : slotY(2)=200
slotX(3)=292 : slotY(3)=200
slotX(4)=397 : slotY(4)=200
slotX(5)=502 : slotY(5)=200
slotX(6)=607 : slotY(6)=200
slotX(7)=82 : slotY(7)=220
slotX(8)=187 : slotY(8)=220
slotX(9)=292 : slotY(9)=220
slotX(10)=397 : slotY(10)=220
slotX(11)=502 : slotY(11)=220
slotX(12)=607 : slotY(12)=220
slotX(13)=82 : slotY(13)=240
slotX(14)=187 : slotY(14)=240
slotX(15)=292 : slotY(15)=240
slotX(16)=397 : slotY(16)=240
slotX(17)=502 : slotY(17)=240
slotX(18)=607 : slotY(18)=240
slotX(19)=82 : slotY(19)=260
slotX(20)=187 : slotY(20)=260
slotX(21)=292 : slotY(21)=260
slotX(22)=397 : slotY(22)=260
slotX(23)=502 : slotY(23)=260
slotX(24)=607 : slotY(24)=260
slotX(25)=82 : slotY(25)=280
slotX(26)=187 : slotY(26)=280
slotX(27)=292 : slotY(27)=280
slotX(28)=397 : slotY(28)=280
slotX(29)=502 : slotY(29)=280
slotX(30)=607 : slotY(30)=280
slotX(31)=82 : slotY(31)=300
slotX(32)=187 : slotY(32)=300
slotX(33)=292 : slotY(33)=300
slotX(34)=397 : slotY(34)=300
slotX(35)=502 : slotY(35)=300
slotX(36)=607 : slotY(36)=300
slotX(37)=82 : slotY(37)=320
slotX(38)=187 : slotY(38)=320
slotX(39)=292 : slotY(39)=320
slotX(40)=397 : slotY(40)=320
slotX(41)=502 : slotY(41)=320
slotX(42)=607 : slotY(42)=320
slotX(43)=82 : slotY(43)=340
slotX(44)=187 : slotY(44)=340
slotX(45)=292 : slotY(45)=340
slotX(46)=397 : slotY(46)=340
slotX(47)=502 : slotY(47)=340
slotX(48)=607 : slotY(48)=340
slotX(49)=82 : slotY(49)=360
slotX(50)=187 : slotY(50)=360
slotX(51)=292 : slotY(51)=360
slotX(52)=397 : slotY(52)=360
slotX(53)=502 : slotY(53)=360
slotX(54)=607 : slotY(54)=360
slotX(55)=82 : slotY(55)=380
slotX(56)=187 : slotY(56)=380
slotX(57)=292 : slotY(57)=380
slotX(58)=397 : slotY(58)=380
slotX(59)=502 : slotY(59)=380
slotX(60)=607 : slotY(60)=380
slotX(61)=82 : slotY(61)=400
slotX(62)=187 : slotY(62)=400
slotX(63)=292 : slotY(63)=400
slotX(64)=397 : slotY(64)=400
slotX(65)=502 : slotY(65)=400
slotX(66)=607 : slotY(66)=400
slotX(67)=82 : slotY(67)=420
slotX(68)=187 : slotY(68)=420
slotX(69)=292 : slotY(69)=420
slotX(70)=397 : slotY(70)=420
slotX(71)=502 : slotY(71)=420
slotX(72)=607 : slotY(72)=420
slotX(73)=82 : slotY(73)=440
slotX(74)=187 : slotY(74)=440
slotX(75)=292 : slotY(75)=440
slotX(76)=397 : slotY(76)=440
slotX(77)=502 : slotY(77)=440
slotX(78)=607 : slotY(78)=440
slotX(79)=82 : slotY(79)=460
slotX(80)=187 : slotY(80)=460
slotX(81)=292 : slotY(81)=460
slotX(82)=397 : slotY(82)=460
slotX(83)=502 : slotY(83)=460
slotX(84)=607 : slotY(84)=460
slotX(85)=82 : slotY(85)=480
slotX(86)=187 : slotY(86)=480
slotX(87)=292 : slotY(87)=480
slotX(88)=397 : slotY(88)=480
slotX(89)=502 : slotY(89)=480
slotX(90)=607 : slotY(90)=480
slotX(91)=82 : slotY(91)=500
slotX(92)=187 : slotY(92)=500
slotX(93)=292 : slotY(93)=500
slotX(94)=397 : slotY(94)=500
slotX(95)=502 : slotY(95)=500
slotX(96)=607 : slotY(96)=500

LoadingTab("Loading Screens...")