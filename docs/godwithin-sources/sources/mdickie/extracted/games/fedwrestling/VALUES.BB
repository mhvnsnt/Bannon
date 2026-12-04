;FEDERATION ONLINE - VALUES
;(Attack statistics, items and weapons)

;vvvvvvvv CONSTANTS vvvvvvvvv
Global frate=60,grate=60,timer,go,gotim,paused,expert=0,playing
Global cam#=400,camfoc,cammove,pauseMins,pauseSecs
Const HeadFlip=52,BodyFlip=98,LegsFlip=35,BloodFlip=26,ItemFlip=4
;progress
Global filein,fileout,loader,saver,no_chars,completed,playslot,game
Global destiny ;-1=stay down no matter what | 0=progress if you win | 1=progress no matter what
Dim stage(3),route(3),score(3),player(3)
Global points,pntsSpent,origPop,origEnd,origStr,origSkl,origAgl
;OPTIONS
Global optDifficulty=2,optSigns=1,optChamps=1,optManagers=1,optInters=2
Global optRailings=1,optCage=0,optCrowd=2,optVideo=2,optBlood=1,optMeters=1,optEntrances=1
Global optRing=1,optGround=1,optBG=1,optApron=2,optFocus=0,optBrawl=0,optLength
Global optTagControl=1 ;0=player controls legal man, 1=player controls his one guy

;BUSINESS
Global champWorld=2,champInter=3,champTag1=4,champTag2=5,champLine

;sssssssssssssssssssssssss SOUNDS sssssssssssssssssssssssssssssssssssssssss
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
Dim sCrowd(7)
sCrowd(1)=LoadSound("sfx/crowd1.wav")
sCrowd(2)=LoadSound("sfx/crowd2.wav")
sCrowd(3)=LoadSound("sfx/crowd3.wav")
sCrowd(4)=LoadSound("sfx/crowd4.wav")
sCrowd(5)=LoadSound("sfx/crowd5.wav")
sCrowd(6)=LoadSound("sfx/crowd6.wav")
sCrowd(7)=LoadSound("sfx/crowd7.wav")
Dim sHit(5)
sHit(1)=LoadSound("sfx/hit1.wav")
sHit(2)=LoadSound("sfx/hit2.wav")
sHit(3)=LoadSound("sfx/hit3.wav")
sHit(4)=LoadSound("sfx/hit4.wav")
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
;MUSIC
Global no_themes=23
Dim sTheme(30)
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

;----------------------------- GENERAL GRAPHICS ---------------------------------
.Gfx
Global gFedLogo1=LoadImage("gfx/fedlogo01.bmp")
MaskImage gFedLogo1,0,0,0
Global gFedLogo2=LoadImage("gfx/fedlogo02.bmp")
MaskImage gFedLogo2,0,0,0
Global gMDSmall=LoadImage("gfx/mdlogo02.bmp")
MaskImage gMDSmall,0,0,0
Global gIdigicon=LoadImage("gfx/idigicon.bmp")
MaskImage gIdigicon,255,0,255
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
Global gPaper=LoadImage("gfx/paper.png")
MaskImage gPaper,255,0,255
;calendar
Dim gIcon(13)
gIcon(0)=LoadImage("gfx/date00.bmp")
gIcon(1)=LoadImage("gfx/date01.bmp")
gIcon(2)=LoadImage("gfx/date02.bmp")
gIcon(3)=LoadImage("gfx/date03.bmp")
gIcon(4)=LoadImage("gfx/date04.bmp")
gIcon(5)=LoadImage("gfx/date05.bmp")
gIcon(6)=LoadImage("gfx/date06.bmp")
gIcon(7)=LoadImage("gfx/date07.bmp")
gIcon(8)=LoadImage("gfx/date08.bmp")
gIcon(9)=LoadImage("gfx/date09.bmp")
gIcon(10)=LoadImage("gfx/date10.bmp")
gIcon(11)=LoadImage("gfx/date11.bmp")
gIcon(12)=LoadImage("gfx/date12.bmp")
Dim gDate(52)
For cyc=1 To 52
 gDate(cyc)=0
Next
gDate(4)=1
gDate(8)=7
gDate(12)=5
gDate(14)=8 : gDate(15)=8 : gDate(16)=8
gDate(20)=2
gDate(24)=3
gDate(28)=9
gDate(32)=6
gDate(36)=10
gDate(40)=4
gDate(44)=11
gDate(48)=12

;------------------------------- ARENA GRAPHICS ------------------------------------------
.Arena
;backgrounds
Global gBG,no_bgs=9
Dim gfxBG(10)
gfxBG(1)=LoadImage("arena/bg01.png")
gfxBG(2)=LoadImage("arena/bg02.png")
gfxBG(3)=LoadImage("arena/bg03.png")
gfxBG(4)=LoadImage("arena/bg04.png")
gfxBG(5)=LoadImage("arena/bg05.png")
gfxBG(6)=LoadImage("arena/bg06.png")
gfxBG(7)=LoadImage("arena/bg07.png")
gfxBG(8)=LoadImage("arena/bg08.png")
gfxBG(9)=LoadImage("arena/bg09.png")
For count=1 To no_bgs
 MaskImage gfxBG(count),255,0,255
Next
;grounds
Global gGround,no_grounds=6
Dim gfxGround(10)
gfxGround(1)=LoadImage("arena/ground01.bmp")
gfxGround(2)=LoadImage("arena/ground02.bmp")
gfxGround(3)=LoadImage("arena/ground03.bmp")
gfxGround(4)=LoadImage("arena/ground04.bmp")
gfxGround(5)=LoadImage("arena/ground05.bmp")
gfxGround(6)=LoadImage("arena/ground06.bmp")
;aprons
Global gApron,no_aprons=15
Dim gfxApron(15)
gfxApron(1)=LoadImage("arena/apron01.png")
gfxApron(2)=LoadImage("arena/apron02.png")
gfxApron(3)=LoadImage("arena/apron03.png")
gfxApron(4)=LoadImage("arena/apron04.png")
gfxApron(5)=LoadImage("arena/apron05.png")
gfxApron(6)=LoadImage("arena/apron06.png")
gfxApron(7)=LoadImage("arena/apron07.png")
gfxApron(8)=LoadImage("arena/apron08.png")
gfxApron(9)=LoadImage("arena/apron09.png")
gfxApron(10)=LoadImage("arena/apron10.png")
gfxApron(11)=LoadImage("arena/apron11.png")
gfxApron(12)=LoadImage("arena/apron12.png")
gfxApron(13)=LoadImage("arena/apron13.png")
gfxApron(14)=LoadImage("arena/apron14.png")
gfxApron(15)=LoadImage("arena/apron15.png")
For count=1 To no_aprons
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
Global no_signs=31
Dim gSign(10)
Dim signX#(10)
Dim signY#(10)
Global gSigns=LoadAnimImage("arena/signs.png",85,65,0,32)
MaskImage gSigns,255,0,255
;rings
Global gRing,no_rings=5
Dim gfxRing(6)
gfxRing(0)=LoadImage("arena/ring00.png")
gfxRing(1)=LoadImage("arena/ring01.png")
gfxRing(2)=LoadImage("arena/ring02.png")
gfxRing(3)=LoadImage("arena/ring03.png")
gfxRing(4)=LoadImage("arena/ring04.png")
gfxRing(5)=LoadImage("arena/ring05.png")
For count=0 To no_rings
 MaskImage gfxRing(count),255,0,255
Next
;others
Global gRailings=LoadImage("arena/railings.png")
MaskImage gRailings,255,0,255
Global gRailings2=LoadImage("arena/railings2.png")
MaskImage gRailings2,255,0,255
Global gRopes=LoadImage("arena/ropes.png")
MaskImage gRopes,255,0,255
Global gFocus=LoadImage("arena/focus.png")
MaskImage gFocus,255,0,255
Global gEntrance=LoadImage("arena/entrance01.png")
MaskImage gEntrance,255,0,255
Global gScreen=LoadImage("arena/screen01.png")
MaskImage gScreen,255,0,255
Dim gVideo(6)
Global no_vids=6
gVideo(1)=LoadImage("arena/video01.bmp")
gVideo(2)=LoadImage("arena/video02.bmp")
;* 0 and 3 reserved for footage!
gVideo(4)=LoadImage("arena/video04.bmp")
gVideo(5)=LoadImage("arena/video18.bmp")
;ppv vids
Dim gPPVid(15)
gPPVid(1)=LoadImage("arena/video05.bmp")
gPPVid(2)=LoadImage("arena/video05.bmp")
gPPVid(3)=LoadImage("arena/video06.bmp")
gPPVid(4)=LoadImage("arena/video07.bmp")
gPPVid(5)=LoadImage("arena/video08.bmp")
gPPVid(6)=LoadImage("arena/video09.bmp")
gPPVid(7)=LoadImage("arena/video10.bmp")
gPPVid(8)=LoadImage("arena/video11.bmp")
gPPVid(9)=LoadImage("arena/video04.bmp")
gPPVid(10)=LoadImage("arena/video12.bmp")
gPPVid(11)=LoadImage("arena/video13.bmp")
gPPVid(12)=LoadImage("arena/video14.bmp")
gPPVid(13)=LoadImage("arena/video15.bmp")
gPPVid(14)=LoadImage("arena/video16.bmp")
gPPVid(15)=LoadImage("arena/video17.bmp")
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
Global match,matchName$,no_matches=14
Global matchtim,winner=0,guysleft,guysleft1,guysleft2,guy1,guy2,leader=0
Global teams=0 ;0=individuals,1=teams,2=tag teams
Global rules=1 ;0=hardcore, 1=normal, 2=strict
Global matchtype=1 ;0=aimless, 1=first fall,2=best of three,3=Ironman,4=elimination
Global timelim=10,rMins,rSecs
Global blasttim,blasted,warzone,gastim,gassed ;disaster gimmicks
Global pins=1,subs=1,bleeds,kos,injs,dqs ;stipulations
Global matchstate=0 ;0=entrances,1=underway,2=over
Dim textOnOff$(2)
textOnOff$(0)="Off"
textOnOff$(1)="On"
Dim textDifficulty$(4)
textDifficulty$(0)="Very Easy"
textDifficulty$(1)="Easy"
textDifficulty$(2)="Normal"
textDifficulty$(3)="Hard"
textDifficulty$(4)="Very Hard"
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
textMatchRules$(0)="Hardcore (Falls count anywhere, no DQ's)"
textMatchRules$(1)="Normal (Falls count in ring, no DQ's)"
textMatchRules$(2)="Strict (Falls count in ring, weapons are illegal)"
Dim textChamps$(5)
textChamps$(0)="Ignore"
textChamps$(1)="Acknowledge"
textChamps$(2)="Crown New World"
textChamps$(3)="Crown New Inter"
textChamps$(4)="Crown New Tags"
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

;-------- PROMOS ----------------
.Promos
Global promo=1,promotim,actor1,actor2,no_promos=45
Global play1,play2,play3,play4,play5,play6,play7,play8
Dim pSpeaking(30)
Dim promoTitle$(100)
Dim promoActor1(100) ;0=no-one else, -1=get in a bystander
Dim promoActor2(100)
Dim promoLength(100)
promoTitle$(0)="None"
promoLength(0)=0
promoActor1(0)=0
promoActor2(0)=0
promoTitle$(1)="Introducing Federation Online!"
promoLength(1)=3300
promoActor1(1)=5
promoActor2(1)=0
promoTitle$(2)="Breaking You In"
promoLength(2)=1700
promoActor1(2)=1
promoActor2(2)=2
promoTitle$(3)="Rookie Show-off"
promoLength(3)=2050
promoActor1(3)=1
promoActor2(3)=2
promoTitle$(4)="I'll Be Your Partner"
promoLength(4)=1700
promoActor1(4)=2
promoActor2(4)=3
promoTitle$(5)="Let The Tournament Begin!"
promoLength(5)=2200
promoActor1(5)=-1
promoActor2(5)=0
promoTitle$(6)="This Could Be Awkward"
promoLength(6)=1450
promoActor1(6)=1
promoActor2(6)=2
promoTitle$(7)="'Letting' You Tag"
promoLength(7)=1750
promoActor1(7)=1
promoActor2(7)=2
promoTitle$(8)="I'm Facing The Winner"
promoLength(8)=1750
promoActor1(8)=1
promoActor2(8)=3
promoTitle$(9)="You Don't Need Me"
promoLength(9)=2000
promoActor1(9)=1
promoActor2(9)=2
promoTitle$(10)="Tag Team Ambitions"
promoLength(10)=1450
promoActor1(10)=1
promoActor2(10)=-1
promoTitle$(11)="Tag Team Contenders"
promoLength(11)=850
promoActor1(11)=2
promoActor2(11)=3
promoTitle$(12)="Inter Means International"
promoLength(12)=850
promoActor1(12)=1
promoActor2(12)=2
promoTitle$(13)="Pathetic Tag Contenders"
promoLength(13)=850
promoActor1(13)=3
promoActor2(13)=0
promoTitle$(14)="Get-Out-Of-Jail-Free Cards"
promoLength(14)=2100
promoActor1(14)=2
promoActor2(14)=3
promoTitle$(15)="Real Thugs"
promoLength(15)=1600
promoActor1(15)=2
promoActor2(15)=0
promoTitle$(16)="Give Up The Title"
promoLength(16)=2050
promoActor1(16)=1
promoActor2(16)=2
promoTitle$(17)="Just Like Home"
promoLength(17)=700
promoActor1(17)=2
promoActor2(17)=0
promoTitle$(18)="Dedicated Tag Champ"
promoLength(18)=1450
promoActor1(18)=1
promoActor2(18)=2
promoTitle$(19)="Loyalties Lie"
promoLength(19)=1950
promoActor1(19)=4
promoActor2(19)=3
promoTitle$(20)="I Stand Defeated"
promoLength(20)=1450
promoActor1(20)=1
promoActor2(20)=0
promoTitle$(21)="The People's Choice"
promoLength(21)=1650
promoActor1(21)=3
promoActor2(21)=2
promoTitle$(22)="You Could Be a Star"
promoLength(22)=2300
promoActor1(22)=-1
promoActor2(22)=1
promoTitle$(23)="Killer Instinct"
promoLength(23)=1700
promoActor1(23)=3
promoActor2(23)=2
promoTitle$(24)="Gold Digger"
promoLength(24)=1750
promoActor1(24)=1
promoActor2(24)=2
promoTitle$(25)="Who Wants To Be a Millionaire?"
promoLength(25)=650
promoActor1(25)=5
promoActor2(25)=0
promoTitle$(26)="Something In The Water"
promoLength(26)=2420
promoActor1(26)=1
promoActor2(26)=-1
promoTitle$(27)="Doctor's Opinion"
promoLength(27)=2550
promoActor1(27)=2
promoActor2(27)=3
promoTitle$(28)="It's All a Ruse!"
promoLength(28)=2500
promoActor1(28)=1
promoActor2(28)=2
promoTitle$(29)="I'm Not Selling The MDome!"
promoLength(29)=3250
promoActor1(29)=1
promoActor2(29)=-1
promoTitle$(30)="You Owe Me"
promoLength(30)=1750
promoActor1(30)=1
promoActor2(30)=2
promoTitle$(31)="The Favour"
promoLength(31)=1550
promoActor1(31)=1
promoActor2(31)=2
promoTitle$(32)="The Lethal Draw"
promoLength(32)=2700
promoActor1(32)=1
promoActor2(32)=4
promoTitle$(33)="United You Fall"
promoLength(33)=950
promoActor1(33)=4
promoActor2(33)=1
promoTitle$(34)="Don't Underestimate Me"
promoLength(34)=1950
promoActor1(34)=1
promoActor2(34)=-1
promoTitle$(35)="Get Outta Here!"
promoLength(35)=1900
promoActor1(35)=1
promoActor2(35)=2
promoTitle$(36)="The Martyr"
promoLength(36)=1600
promoActor1(36)=2
promoActor2(36)=3
promoTitle$(37)="A Shared Fate"
promoLength(37)=1400
promoActor1(37)=0
promoActor2(37)=-1
promoTitle$(38)="Media Attention"
promoLength(38)=1750
promoActor1(38)=1
promoActor2(38)=-1
promoTitle$(39)="The Documentary"
promoLength(39)=3400
promoActor1(39)=1
promoActor2(39)=2
promoTitle$(40)="You Ruined Everything!"
promoLength(40)=2200
promoActor1(40)=1
promoActor2(40)=4
promoTitle$(41)="Guilty Conscience"
promoLength(41)=1900
promoActor1(41)=1
promoActor2(41)=-1
promoTitle$(42)="Know Your Role"
promoLength(42)=1700
promoActor1(42)=3
promoActor2(42)=-1
promoTitle$(43)="The Last Resort"
promoLength(43)=3600
promoActor1(43)=1
promoActor2(43)=2
promoTitle$(44)="The Last Request"
promoLength(44)=1950
promoActor1(44)=1
promoActor2(44)=2
promoTitle$(45)="Federation ON-THE-LINE!!!"
promoLength(45)=2800
promoActor1(45)=1
promoActor2(45)=2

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
Global optItems=0,optItemLoc=1,no_itemOpts=10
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
textItemSet$(10)="Standard"

;wwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwww WEAPONS wwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwww
.Weapons
Global weaps_available=11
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
Global optWeaps=0,optWeapLoc=1,no_weapOpts=12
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
textWeapSet$(12)="Standard"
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

;vvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvv PLAYER VARIABLES vvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvv
.Players
Dim pChar(30)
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
Global maxHealth=200
Dim attPop(30) ;Popularity (affects entertainment and heat)
Dim attEnd(30) ;Endurance (ability to recover)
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
Global no_crushes=53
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
CrushFrameA(25)=162
CrushFrameB(25)=293
CrushFrameA(26)=163
CrushFrameB(26)=290
CrushFrameA(27)=163
CrushFrameB(27)=291
CrushFrameA(28)=163
CrushFrameB(28)=292
CrushFrameA(29)=163
CrushFrameB(29)=293
CrushFrameA(30)=164
CrushFrameB(30)=290
CrushFrameA(31)=164
CrushFrameB(31)=291
CrushFrameA(32)=171
CrushFrameB(32)=290
CrushFrameA(33)=164
CrushFrameB(33)=293
CrushFrameA(34)=165
CrushFrameB(34)=290
CrushFrameA(35)=165
CrushFrameB(35)=291
CrushFrameA(36)=165
CrushFrameB(36)=292
CrushFrameA(37)=165
CrushFrameB(37)=293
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
CrushFrameA(45)=172
CrushFrameB(45)=293
CrushFrameA(46)=169
CrushFrameB(46)=295
CrushFrameA(47)=170
CrushFrameB(47)=295
CrushFrameA(48)=171
CrushFrameB(48)=295
CrushFrameA(49)=167
CrushFrameB(49)=296
CrushFrameA(50)=169
CrushFrameB(50)=296
CrushFrameA(51)=172
CrushFrameB(51)=296
CrushFrameA(52)=158
CrushFrameB(52)=173
CrushFrameA(53)=158
CrushFrameB(53)=174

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
.Chars
Global copysource,copytarget,copytype
;--------1
Global tempHead1,tempBody1,tempLegs1
Global tempHead2,tempBody2,tempLegs2
Global tempHead3,tempBody3,tempLegs3
Global tempPop,tempEnd,tempStr,tempSkl,tempAgl
Global tempFriend,tempEnemy,tempManager,tempName$,tempTheme,tempPitch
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
Dim charName$(100)
Dim charHead1(100)
Dim charBody1(100)
Dim charLegs1(100)
Dim charHead2(100)
Dim charBody2(100)
Dim charLegs2(100)
Dim charHead3(100)
Dim charBody3(100)
Dim charLegs3(100)
Dim charPop(100) ;Popularity (affects entertainment and heat)
Dim charEnd(100) ;Endurance (ability to recover)
Dim charStr(100) ;Strength (affects damage and execution)
Dim charSkl(100) ;Skill (affects execution)
Dim charAgl(100) ;Agility (affects speed and execution)
;Dim charHap(100) ;Happiness (loyalty)
;Dim charAtt(100) ;Attitude (affects co-operation)
Dim charFriend(100)
Dim charEnemy(100)
Dim charManager(100)
Dim charTheme(100)
Dim charPitch(100)
;----------2 (styles)
Dim charHeel(100) ;0=face, 1=heel
Dim charRunStyle(100)
Dim charStandStyle(100)
Dim charSpecialRun(100)
Dim charSpecialStand(100)
Dim charBeltStyle(100)
Dim charWeapon(100)
Dim charPunchStyle(100)
Dim charKickStyle(100)
Dim charBigStyle(100)
Dim charStompStyle(100)
Dim charCrushStyle(100)
Dim charFlyStyle(100)
Dim charSplashStyle(100)
Dim charSellFrameA(100)
Dim charSellFrameB(100)
Dim charPinStyle(100)
Dim charTaunt1(100)
Dim charTaunt2(100)
Dim charTaunt3(100)
Dim charTaunt4(100)
Dim charTaunt5(100)
Dim charTauntX(100)
Dim charMovSpec(100)
Dim charMovA(100)
Dim charMovAUp(100)
Dim charMovADown(100)
Dim charMovALeft(100)
Dim charMovARight(100)
Dim charMovB(100)
Dim charMovBUp(100)
Dim charMovBDown(100)
Dim charMovBLeft(100)
Dim charMovBRight(100)
Dim charMovC(100)
Dim charMovCUp(100)
Dim charMovCDown(100)
Dim charMovCLeft(100)
Dim charMovCRight(100)
Dim charSubAHead(100)
Dim charSubBHead(100)
Dim charSubCHead(100)
Dim charSubALegs(100)
Dim charSubBLegs(100)
Dim charSubCLegs(100)
;----------3 (hidden)
Dim charHealth(100) ;current health
Dim charInjury(100) ;days out
Dim charDestiny(100) ;-1=getting worse,0=steady,1=getting better

;BODY PARTS
.BodyParts
;Heads
Global no_heads=67
Global gHeads=LoadAnimImage("chars/heads/heads.png",30,30,0,75)
MaskImage gHeads,255,0,255
Dim dirHead$(no_heads)
dirHead$(1)="chars/heads/head01.png"
dirHead$(2)="chars/heads/head02.png"
dirHead$(3)="chars/heads/head03.png"
dirHead$(4)="chars/heads/head04.png"
dirHead$(5)="chars/heads/head05.png"
dirHead$(6)="chars/heads/head06.png"
dirHead$(7)="chars/heads/head07.png"
dirHead$(8)="chars/heads/head08.png"
dirHead$(9)="chars/heads/head09.png"
dirHead$(10)="chars/heads/head10.png"
dirHead$(11)="chars/heads/head11.png"
dirHead$(12)="chars/heads/head12.png"
dirHead$(13)="chars/heads/head13.png"
dirHead$(14)="chars/heads/head14.png"
dirHead$(15)="chars/heads/head15.png"
dirHead$(16)="chars/heads/head16.png"
dirHead$(17)="chars/heads/head17.png"
dirHead$(18)="chars/heads/head18.png"
dirHead$(19)="chars/heads/head19.png"
dirHead$(20)="chars/heads/head20.png"
dirHead$(21)="chars/heads/head21.png"
dirHead$(22)="chars/heads/head22.png"
dirHead$(23)="chars/heads/head23.png"
dirHead$(24)="chars/heads/head24.png"
dirHead$(25)="chars/heads/head25.png"
dirHead$(26)="chars/heads/head26.png"
dirHead$(27)="chars/heads/head27.png"
dirHead$(28)="chars/heads/head28.png"
dirHead$(29)="chars/heads/head29.png"
dirHead$(30)="chars/heads/head30.png"
dirHead$(31)="chars/heads/head31.png"
dirHead$(32)="chars/heads/head32.png"
dirHead$(33)="chars/heads/head33.png"
dirHead$(34)="chars/heads/head34.png"
dirHead$(35)="chars/heads/head35.png"
dirHead$(36)="chars/heads/head36.png"
dirHead$(37)="chars/heads/head37.png"
dirHead$(38)="chars/heads/head38.png"
dirHead$(39)="chars/heads/head39.png"
dirHead$(40)="chars/heads/head40.png"
dirHead$(41)="chars/heads/head41.png"
dirHead$(42)="chars/heads/head42.png"
dirHead$(43)="chars/heads/head43.png"
dirHead$(44)="chars/heads/head44.png"
dirHead$(45)="chars/heads/head45.png"
dirHead$(46)="chars/heads/head46.png"
dirHead$(47)="chars/heads/head47.png"
dirHead$(48)="chars/heads/head48.png"
dirHead$(49)="chars/heads/head49.png"
dirHead$(50)="chars/heads/head50.png"
dirHead$(51)="chars/heads/head51.png"
dirHead$(52)="chars/heads/head52.png"
dirHead$(53)="chars/heads/head53.png"
dirHead$(54)="chars/heads/head54.png"
dirHead$(55)="chars/heads/head55.png"
dirHead$(56)="chars/heads/head56.png"
dirHead$(57)="chars/heads/head57.png"
dirHead$(58)="chars/heads/head58.png"
dirHead$(59)="chars/heads/head59.png"
dirHead$(60)="chars/heads/head60.png"
dirHead$(61)="chars/heads/head61.png"
dirHead$(62)="chars/heads/head62.png"
dirHead$(63)="chars/heads/head63.png"
dirHead$(64)="chars/heads/head64.png"
dirHead$(65)="chars/heads/head65.png"
dirHead$(66)="chars/heads/head66.png"
dirHead$(67)="chars/heads/head67.png"
;Bodies
Global no_bodies=63
Global gBodies=LoadAnimImage("chars/bodies/bodies.png",105,65,0,63)
MaskImage gBodies,255,0,255
Dim dirBody$(no_bodies)
dirBody$(1)="chars/bodies/body01.png"
dirBody$(2)="chars/bodies/body02.png"
dirBody$(3)="chars/bodies/body03.png"
dirBody$(4)="chars/bodies/body04.png"
dirBody$(5)="chars/bodies/body05.png"
dirBody$(6)="chars/bodies/body06.png"
dirBody$(7)="chars/bodies/body07.png"
dirBody$(8)="chars/bodies/body08.png"
dirBody$(9)="chars/bodies/body09.png"
dirBody$(10)="chars/bodies/body10.png"
dirBody$(11)="chars/bodies/body11.png"
dirBody$(12)="chars/bodies/body12.png"
dirBody$(13)="chars/bodies/body13.png"
dirBody$(14)="chars/bodies/body14.png"
dirBody$(15)="chars/bodies/body15.png"
dirBody$(16)="chars/bodies/body16.png"
dirBody$(17)="chars/bodies/body17.png"
dirBody$(18)="chars/bodies/body18.png"
dirBody$(19)="chars/bodies/body19.png"
dirBody$(20)="chars/bodies/body20.png"
dirBody$(21)="chars/bodies/body21.png"
dirBody$(22)="chars/bodies/body22.png"
dirBody$(23)="chars/bodies/body23.png"
dirBody$(24)="chars/bodies/body24.png"
dirBody$(25)="chars/bodies/body25.png"
dirBody$(26)="chars/bodies/body26.png"
dirBody$(27)="chars/bodies/body27.png"
dirBody$(28)="chars/bodies/body28.png"
dirBody$(29)="chars/bodies/body29.png"
dirBody$(30)="chars/bodies/body30.png"
dirBody$(31)="chars/bodies/body31.png"
dirBody$(32)="chars/bodies/body32.png"
dirBody$(33)="chars/bodies/body33.png"
dirBody$(34)="chars/bodies/body34.png"
dirBody$(35)="chars/bodies/body35.png"
dirBody$(36)="chars/bodies/body36.png"
dirBody$(37)="chars/bodies/body37.png"
dirBody$(38)="chars/bodies/body38.png"
dirBody$(39)="chars/bodies/body39.png"
dirBody$(40)="chars/bodies/body40.png"
dirBody$(41)="chars/bodies/body41.png"
dirBody$(42)="chars/bodies/body42.png"
dirBody$(43)="chars/bodies/body43.png"
dirBody$(44)="chars/bodies/body44.png"
dirBody$(45)="chars/bodies/body45.png"
dirBody$(46)="chars/bodies/body46.png"
dirBody$(47)="chars/bodies/body47.png"
dirBody$(48)="chars/bodies/body48.png"
dirBody$(49)="chars/bodies/body49.png"
dirBody$(50)="chars/bodies/body50.png"
dirBody$(51)="chars/bodies/body51.png"
dirBody$(52)="chars/bodies/body52.png"
dirBody$(53)="chars/bodies/body53.png"
dirBody$(54)="chars/bodies/body54.png"
dirBody$(55)="chars/bodies/body55.png"
dirBody$(56)="chars/bodies/body56.png"
dirBody$(57)="chars/bodies/body57.png"
dirBody$(58)="chars/bodies/body58.png"
dirBody$(59)="chars/bodies/body59.png"
dirBody$(60)="chars/bodies/body60.png"
dirBody$(61)="chars/bodies/body61.png"
dirBody$(62)="chars/bodies/body62.png"
dirBody$(63)="chars/bodies/body63.png"
;Legs
Global no_legs=50
Global gLegs=LoadAnimImage("chars/legs/legs.png",130,70,0,50)
MaskImage gLegs,255,0,255
Dim dirLegs$(no_legs)
dirLegs$(1)="chars/legs/legs01.png"
dirLegs$(2)="chars/legs/legs02.png"
dirLegs$(3)="chars/legs/legs03.png"
dirLegs$(4)="chars/legs/legs04.png"
dirLegs$(5)="chars/legs/legs05.png"
dirLegs$(6)="chars/legs/legs06.png"
dirLegs$(7)="chars/legs/legs07.png"
dirLegs$(8)="chars/legs/legs08.png"
dirLegs$(9)="chars/legs/legs09.png"
dirLegs$(10)="chars/legs/legs10.png"
dirLegs$(11)="chars/legs/legs11.png"
dirLegs$(12)="chars/legs/legs12.png"
dirLegs$(13)="chars/legs/legs13.png"
dirLegs$(14)="chars/legs/legs14.png"
dirLegs$(15)="chars/legs/legs15.png"
dirLegs$(16)="chars/legs/legs16.png"
dirLegs$(17)="chars/legs/legs17.png"
dirLegs$(18)="chars/legs/legs18.png"
dirLegs$(19)="chars/legs/legs19.png"
dirLegs$(20)="chars/legs/legs20.png"
dirLegs$(21)="chars/legs/legs21.png"
dirLegs$(22)="chars/legs/legs22.png"
dirLegs$(23)="chars/legs/legs23.png"
dirLegs$(24)="chars/legs/legs24.png"
dirLegs$(25)="chars/legs/legs25.png"
dirLegs$(26)="chars/legs/legs26.png"
dirLegs$(27)="chars/legs/legs27.png"
dirLegs$(28)="chars/legs/legs28.png"
dirLegs$(29)="chars/legs/legs29.png"
dirLegs$(30)="chars/legs/legs30.png"
dirLegs$(31)="chars/legs/legs31.png"
dirLegs$(32)="chars/legs/legs32.png"
dirLegs$(33)="chars/legs/legs33.png"
dirLegs$(34)="chars/legs/legs34.png"
dirLegs$(35)="chars/legs/legs35.png"
dirLegs$(36)="chars/legs/legs36.png"
dirLegs$(37)="chars/legs/legs37.png"
dirLegs$(38)="chars/legs/legs38.png"
dirLegs$(39)="chars/legs/legs39.png"
dirLegs$(40)="chars/legs/legs40.png"
dirLegs$(41)="chars/legs/legs41.png"
dirLegs$(42)="chars/legs/legs42.png"
dirLegs$(43)="chars/legs/legs43.png"
dirLegs$(44)="chars/legs/legs44.png"
dirLegs$(45)="chars/legs/legs45.png"
dirLegs$(46)="chars/legs/legs46.png"
dirLegs$(47)="chars/legs/legs47.png"
dirLegs$(48)="chars/legs/legs48.png"
dirLegs$(49)="chars/legs/legs49.png"
dirLegs$(50)="chars/legs/legs50.png"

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
Global no_subshead=19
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
Global no_slots,charlimit=95
Global keysSelected=0,padSelected=0
Dim Slot(100)
Dim slotChar(100) ;who's the character in each slot
Dim slotX(100)
Dim slotY(100)
Dim charSelected(100) ;-1=no,0+=control method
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