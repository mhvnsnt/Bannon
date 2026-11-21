;//////////////////////////////////////////////////////////////////////////////
;----------------------------- REACH: VARIABLES -------------------------------
;//////////////////////////////////////////////////////////////////////////////

;//////////////////////////////////////////////////////
;------------------ STRUCTURE -------------------------
;//////////////////////////////////////////////////////
Global version=1
Global screen,oldScreen
;0=character selection, 1=editing, 2=studying rosters, 3=hiring manager, 4=arrange match, 5=starting career
;10=sparring, 11=tournament, 12=brawl, 13=serving as ref, 14=serving as manager
Global screenSource,screenAgenda 
Global screenCall,callX,callY
Global go,gotim
Global foc,subFoc
Global timer,keytim
Global file

;//////////////////////////////////////////////////////
;------------------- OPTIONS --------------------------
;//////////////////////////////////////////////////////
.Options
;constants
Global optPlayLim=32,optCharLim=100,optRosterLim=40
Global optAutoBlock=1
;game preferences
Global optLevel=5 ;0=extremely easy - 6=extremely hard
Global optTrainLevel=2 ;1-3
Global optLength=1,optOldLength
Global optReferee=1,optManagers=1
;display preferences
Global optGameRes=2,optMenuRes=2
Global optDefaultCam=5,optEntranceCam=1 ;1=in front, 2=behind, 3=spontaneous, 4=first person
Global optFX=1,optShadows=1,optGore=2 ;0=none, 1=scars, 2=pools, 3=limbs
Global optFog=1,optDetail=2 ;0=bare backstage areas, 1=banners removed, 2=maximum
Global optCrowdAnim=1
;keys & buttons
Global keyUpperLeft=30,keyUpperRight=31,keyLowerLeft=44,keyLowerRight=45,keySwitch=29,keyTaunt=57
Global buttUpperLeft=1,buttUpperRight=2,buttLowerLeft=3,buttLowerRight=4,buttSwitch=5,buttTaunt=7

;//////////////////////////////////////////////////////
;------------------- PROGRESS -------------------------
;//////////////////////////////////////////////////////
.Progress
;slot status
Global slot
Dim slotActive(3)
Dim slotPreview(3)
slotActive(0)=1
;career status
Global targetSlot
Global game,gamChar,gamFatality
Global gamDate,gamYear,gamScroll
Global gamExperience,gamTitles
Global gamMission,gamTarget,gamDeadline
Dim gamSchedule(100) ;-1=injured, 0=nothing, 1=rank defend, 2=rank attack, 3=PPV
Dim gamOpponent(100)
Dim gamMatch(100)
Dim gamRounds(100)
Dim gamVenue(100)
Dim gamAttendance(100)
Dim gamResult(100) ;-1=loss, 0=not played, 1=tie, 2=win
Dim gamNegotiated(200)
Dim gamAgreement(20) ;1-10=punches, 11=gestures, 12=entrance, 13=costume, 14=hairstyle, 15=name
Dim gamFinances(10,2)
Global gamTicket
;1=opponent due to lie down, 2=player due to lie down, 3=used steroids, 4=used painkillers
Global gamVariable
;training
Global trainCourse,trainStage ;0=intro, 1=menu, 2=test, 3=stat changes, 4=explanation
Global trainTim,trainInput,trainCPU,trainAnim#
Global trainScore,trainResult,trainProgress
Global trainSoundTim,trainGruntTim#
;negotiations
Global negChar,negSetting,negVariable
Global negTopic,negSubTopic
Global negTim,negStage,negSubStage
Global negWorth,negChances,negVerdict
Global negPayOff,negSalary,negContract
Global negInitialContract,negInitialSalary
Global negContractWorth,negBribes,negInterest
Dim negClause(3),negInitialClause(3)
Dim negFocus(2) ;order of characters in conferences
Dim negTopicUsed(50) ;topics used in conferences
Dim negReaction(5) ;reaction to comment in conferences
;match arrangements
Global negOpponent
Global negDate,negInitialDate
Global negMatch,negInitialMatch
Global negRounds,negInitialRounds
Global negVenue,negInitialVenue
Dim negDatePrefer(50)
Dim negMatchPrefer(10)
Dim negRoundPrefer(2)
Dim negVenuePrefer(30)
;news events
Global no_events
Dim eEvent(200)
Dim eChar(200)
Dim eFoc(200)
Dim eVariable(200)
Dim eCharged(200)
Dim eNewspaper(200)
Dim eBackground(200)
Dim eAdvert(200,2)
;hall of fame
Global hiInduct
Dim hiRank(10)
Dim hiChar(10),hiName$(10)
Dim hiPhoto(10),hiPhotoHeight#(10)
Dim hiPhotoR(10),hiPhotoG(10),hiPhotoB(10)
Dim hiWealth(10),hiTitles(10)
Dim hiSuccess(10),hiTalent(10)
Dim hiExperience(10),hiFed(10)

;//////////////////////////////////////////////////////
;------------------- MATCHES --------------------------
;//////////////////////////////////////////////////////
.Matches
Global no_matches=6
Global matchPreset=1,matchCriteria=2 ;0=first down, 1=knock-out's only, 2=KO's with TKO
Global matchEnter,matchOldState,matchState=2 ;0=intro, 1=entrances, 2=active, 3=rest, 4=over, 5=score delay
Global matchMins,matchSecs=0,matchClock
Global matchRound,matchRounds=4
Global matchPause,matchTim,matchCountTim
Global matchWinner,matchWinStyle ;0=forfeit, 1=points, 2=TKO, 3=KO, 4=DQ
Global matchPlayer,matchMulti,matchReferee
Global matchGloves=1,matchCountOuts=1
Global matchLocation=0 ;0=default, 1=locker room, 2=backstage lounge
Dim matchScore(2,20)
Global roundWinStyle ;1=aggressiveness, 2=accuracy
;tournaments
Global optCupSize,optCupSelect=4 ;0=hand-picked, 1-3=random class, 4=100% random
Global optCupControl=1 ;0=100% CPU, 1=one human, 2=2 scattered humans, 3=100% human 
Global cupSlot ;0-3=exhibitions, 4-6=careers
Dim cupSize(10) ;4,8,16,32 chars, 0=inactive
Dim cupControl(10) ;record of option ^^^
Dim cupChar(10,32) ;characters on list
Dim cupCharHealth(10,200) ;simulated health status
Dim cupCharInjured(10,200,5) ;simulated injury status
Dim cupCharControl(10,200) ;control assigned to character
Dim cupBracket(10,32,2) ;1st and 2nd boxers in each bracket
Dim cupFoc(10) ;bracket selected to play
Dim cupResult(10,32) ;0=not played, 1-2=player advanced
;bracket co-ordinates (offset)
Dim cupX(32),cupY(32) 
cupX(1)=0 : cupY(1)=0
cupX(2)=-400 : cupY(2)=0
cupX(3)=400 : cupY(3)=0
cupX(4)=-625 : cupY(4)=-140
cupX(5)=625 : cupY(5)=-140
cupX(6)=-625 : cupY(6)=140
cupX(7)=625 : cupY(7)=140
cupX(8)=-850 : cupY(8)=-210
cupX(9)=850 : cupY(9)=-210
cupX(10)=-850 : cupY(10)=-70
cupX(11)=850 : cupY(11)=-70
cupX(12)=-850 : cupY(12)=70
cupX(13)=850 : cupY(13)=70
cupX(14)=-850 : cupY(14)=210
cupX(15)=850 : cupY(15)=210
cupX(16)=-1075 : cupY(16)=-245
cupX(17)=1075 : cupY(17)=-245
cupX(18)=-1075 : cupY(18)=-175
cupX(19)=1075 : cupY(19)=-175
cupX(20)=-1075 : cupY(20)=-105
cupX(21)=1075 : cupY(21)=-105
cupX(22)=-1075 : cupY(22)=-35
cupX(23)=1075 : cupY(23)=-35
cupX(24)=-1075 : cupY(24)=35
cupX(25)=1075 : cupY(25)=35
cupX(26)=-1075 : cupY(26)=105
cupX(27)=1075 : cupY(27)=105
cupX(28)=-1075 : cupY(28)=175
cupX(29)=1075 : cupY(29)=175
cupX(30)=-1075 : cupY(30)=245
cupX(31)=1075 : cupY(31)=245
;bracket routes
Dim cupTargetBracket(32),cupTargetSlot(32) 
cupTargetBracket(1)=0 : cupTargetSlot(1)=0
cupTargetBracket(2)=1 : cupTargetSlot(2)=1
cupTargetBracket(3)=1 : cupTargetSlot(3)=2
cupTargetBracket(4)=2 : cupTargetSlot(4)=1
cupTargetBracket(5)=3 : cupTargetSlot(5)=1
cupTargetBracket(6)=2 : cupTargetSlot(6)=2
cupTargetBracket(7)=3 : cupTargetSlot(7)=2
cupTargetBracket(8)=4 : cupTargetSlot(8)=1
cupTargetBracket(9)=5 : cupTargetSlot(9)=1
cupTargetBracket(10)=4 : cupTargetSlot(10)=2
cupTargetBracket(11)=5 : cupTargetSlot(11)=2
cupTargetBracket(12)=6 : cupTargetSlot(12)=1
cupTargetBracket(13)=7 : cupTargetSlot(13)=1
cupTargetBracket(14)=6 : cupTargetSlot(14)=2
cupTargetBracket(15)=7 : cupTargetSlot(15)=2
cupTargetBracket(16)=8 : cupTargetSlot(16)=1
cupTargetBracket(17)=9 : cupTargetSlot(17)=1
cupTargetBracket(18)=8 : cupTargetSlot(18)=2
cupTargetBracket(19)=9 : cupTargetSlot(19)=2
cupTargetBracket(20)=10 : cupTargetSlot(20)=1
cupTargetBracket(21)=11 : cupTargetSlot(21)=1
cupTargetBracket(22)=10 : cupTargetSlot(22)=2
cupTargetBracket(23)=11 : cupTargetSlot(23)=2
cupTargetBracket(24)=12 : cupTargetSlot(24)=1
cupTargetBracket(25)=13 : cupTargetSlot(25)=1
cupTargetBracket(26)=12 : cupTargetSlot(26)=2
cupTargetBracket(27)=13 : cupTargetSlot(27)=2
cupTargetBracket(28)=14 : cupTargetSlot(28)=1
cupTargetBracket(29)=15 : cupTargetSlot(29)=1
cupTargetBracket(30)=14 : cupTargetSlot(30)=2
cupTargetBracket(31)=15 : cupTargetSlot(31)=2
;scroll limits
Dim cupScrollLimit(6)
cupScrollLimit(1)=0
cupScrollLimit(2)=100
cupScrollLimit(3)=325
cupScrollLimit(4)=560
cupScrollLimit(5)=800
cupScrollLimit(6)=1000

;///////////////////////////////////////////////////////
;----------------------- SOUND -------------------------
;///////////////////////////////////////////////////////
.Sound
;effects
Global sMenuBrowse=LoadSound("Sound/Browse.wav")
Global sMenuSelect=LoadSound("Sound/Select.wav")
Global sMenuGo=LoadSound("Sound/Confirm.wav")
Global sMenuBack=LoadSound("Sound/Cancel.wav")
Global sVoid=LoadSound("Sound/Void.wav")
Global sCamera=LoadSound("Sound/Camera.wav")
Global sTrash=LoadSound("Sound/Trash.wav")
Global sPaper=LoadSound("Sound/Paper.wav")
Global sCash=LoadSound("Sound/Cash.wav")
Global sWhistle=LoadSound("Sound/Whistle.wav")
;world
Global sBell=Load3DSound("Sound/Bell.wav")
;movements
Dim sShuffle(3)
For count=1 To 3
 sShuffle(count)=Load3DSound("Sound/Movement/Shuffle0"+count+".wav")
Next
Dim sStep(6)
For count=1 To 6
 sStep(count)=Load3DSound("Sound/Movement/Step0"+count+".wav")
Next
Global sFall=Load3DSound("Sound/Movement/Fall.wav")
Global sThud=Load3DSound("Sound/Movement/Thud.wav")
Global sRope=Load3DSound("Sound/Movement/Rope.wav")
Global sSwing=Load3DSound("Sound/Movement/Swing.wav")
;impacts
Global sBleed=Load3DSound("Sound/Impacts/Bleed.wav")
Dim sImpact(14) ;1-4=upper jab, 5-8=lower jab, 9-10=upper hook, 11-12=lower hook, 13-14=major
For count=1 To 14
 sImpact(count)=Load3DSound("Sound/Impacts/Impact"+Dig$(count,10)+".wav")
Next
;pain
Dim sPain(10)
For count=1 To 8
 sPain(count)=Load3DSound("Sound/Pain/Pain0"+count+".wav")
Next
Dim sAgony(5)
For count=1 To 3
 sAgony(count)=Load3DSound("Sound/Pain/Agony0"+count+".wav")
Next
;referee
Dim sCount(10)
For count=1 To 10
 sCount(count)=Load3DSound("Sound/Speech/Count"+Dig$(count,10)+".wav")
Next
;crowd
Global chCrowd,chAtmos
Global crowdVol#,crowdVolTarget#
Global crowdPitch#,crowdPitchTarget#
Dim sCrowd(12)
sCrowd(0)=LoadSound("Sound/Crowd/Empty.wav")
sCrowd(1)=LoadSound("Sound/Crowd/Loop.wav")
sCrowd(2)=LoadSound("Sound/Crowd/Cheer.wav")
sCrowd(3)=LoadSound("Sound/Crowd/Boo.wav")
sCrowd(4)=LoadSound("Sound/Crowd/Yay.wav")
sCrowd(5)=LoadSound("Sound/Crowd/Groan.wav")
sCrowd(6)=LoadSound("Sound/Crowd/Excitement.wav")
sCrowd(7)=LoadSound("Sound/Crowd/Murmur.wav")
sCrowd(8)=LoadSound("Sound/Crowd/Laughter.wav")
sCrowd(9)=LoadSound("Sound/Crowd/Applause.wav")
sCrowd(10)=LoadSound("Sound/Crowd/Chant.wav")
sCrowd(11)=LoadSound("Sound/Crowd/Bored.wav")
;music
Global chIntro,chTheme,chThemeVol#
Global sIntro=LoadSound("Sound/Intro.wav")
Global sMainTheme=LoadSound("Sound/Theme.wav")
Global no_themes
Dim sTheme(99)
For count=0 To 99
 sTheme(count)=LoadSound("Music/Theme"+Dig$(count,10)+".wav")
 If sTheme(count)>0 Then no_themes=count
Next

;//////////////////////////////////////////////////////
;-------------------- ROSTERS -------------------------
;//////////////////////////////////////////////////////
.Rosters
;properties
Global fed
Dim fedName$(10)
Dim fedBooker(10)
Dim fedSize(10)
Dim fedRoster(10,50)
Dim fedRank(10,optCharLim)
Dim fedLocked(10)
fedName$(1)="Lightweights"
fedName$(2)="Middleweights"
fedName$(3)="Heavyweights"
fedName$(4)="Managers"
fedName$(5)="Legends"

;//////////////////////////////////////////////////////
;-------------------- PLAYERS -------------------------
;//////////////////////////////////////////////////////
.Players
Global no_plays
Dim p(optPlayLim)
Dim pFoc(optPlayLim)
Dim pFocTim(optPlayLim)
Dim pRival(optPlayLim)
Dim pOutTim(optPlayLim)
Dim pX#(optPlayLim)
Dim pY#(optPlayLim)
Dim pZ#(optPlayLim)
Dim pOldX#(optPlayLim)
Dim pOldY#(optPlayLim)
Dim pOldZ#(optPlayLim)
Dim pFistX#(optPlayLim,3)
Dim pFistY#(optPlayLim,3)
Dim pFistZ#(optPlayLim,3)
Dim pHeadX#(optPlayLim)
Dim pHeadY#(optPlayLim)
Dim pHeadZ#(optPlayLim)
Dim pA#(optPlayLim)
Dim pTA#(optPlayLim)
Dim pBlockXA#(optPlayLim)
Dim pBlockZA#(optPlayLim)
Dim pBlockTXA#(optPlayLim)
Dim pBlockTZA#(optPlayLim)
;physics
Dim pDashState(optPlayLim) ;0=none, 1=initiated, 2=released, 3=returned
Dim pDashTim(optPlayLim)
Dim pDashA#(optPlayLim)
Dim pHurtA#(optPlayLim)
Dim pStagger#(optPlayLim)
Dim pHurtTim(optPlayLim)
Dim pVictim(optPlayLim)
Dim pPunchReceipt(optPlayLim)
Dim pSpeed#(optPlayLim)
Dim pFriction(optPlayLim)
Dim pElevation#(optPlayLim)
Dim pPlatform(optPlayLim) ;1=north apron, 2=east apron, 3=south apron, 4=west apron
Dim pExcusedPlays(optPlayLim)
Dim pExcusedWorld(optPlayLim)
;status
Dim pRole(optPlayLim)
Dim pTeam(optPlayLim)
Dim pHeel(optPlayLim)
Dim pRival(optPlayLim)
Dim pSting(optPlayLim)
Dim pHealth(optPlayLim)
Dim pHealthLimit(optPlayLim)
Dim pInjured(optPlayLim,10) ;0=universal, 1=left arm, 2=right arm, 3=ribs, 4=legs, 5=head
Dim pOldInjury(optPlayLim,10)
Dim pImmunity(optPlayLim)
Dim pDazed(optPlayLim)
Dim pHP(optPlayLim)
Dim pShowHP(optPlayLim)
Dim pDizzyTim(optPlayLim)
Dim pConcussed(optPlayLim)
Dim pDT(optPlayLim)
Dim pRestoreTim(optPlayLim)
Dim pRecovered(optPlayLim)
Dim pHeat(optPlayLim)
Dim pShowHeat(optPlayLim)
Dim pSpecial(optPlayLim)
Dim pSpecialFlash(optPlayLim)
Dim pPopularity(optPlayLim)
Dim pPower(optPlayLim)
Dim pReach(optPlayLim)
Dim pDexterity(optPlayLim)
Dim pAgility(optPlayLim)
Dim pStamina(optPlayLim)
Dim pToughness(optPlayLim)
Dim pThrown(optPlayLim)
Dim pLanded(optPlayLim)
Dim pFalls(optPlayLim)
Dim pFellOutside(optPlayLim)
Dim pCount(optPlayLim)
Dim pFouls(optPlayLim)
;input
Dim pControl(optPlayLim)
Dim cUp(optPlayLim)
Dim cDown(optPlayLim)
Dim cLeft(optPlayLim)
Dim cRight(optPlayLim)
Dim cUpTim(optPlayLim)
Dim cDownTim(optPlayLim)
Dim cLeftTim(optPlayLim)
Dim cRightTim(optPlayLim)
Dim cUpperLeft(optPlayLim)
Dim cUpperRight(optPlayLim)
Dim cLowerLeft(optPlayLim)
Dim cLowerRight(optPlayLim)
Dim cSwitch(optPlayLim)
Dim cTaunt(optPlayLim)
Dim cJab(optPlayLim)
;AI
Dim pAgenda(optPlayLim)
Dim pOldAgenda(optPlayLim)
Dim pTX#(optPlayLim)
Dim pTZ#(optPlayLim)
Dim pSubX#(optPlayLim)
Dim pSubZ#(optPlayLim)
Dim pActX#(optPlayLim)
Dim pActZ#(optPlayLim)
Dim pFollow(optPlayLim)
Dim pSatisfied(optPlayLim)
Dim pNowhere(optPlayLim)
Dim pRelocate(optPlayLim)
Dim pRunTim(optPlayLim)
Dim pHugTim(optPlayLim)
Dim pLaunchDistance#(optPlayLim)
Dim pBlockRange(optPlayLim)
Dim pBlockTim(optPlayLim,2)
Dim pRefMan(optPlayLim)
Dim pRefVictim(optPlayLim)
Dim pManager(optPlayLim)
Dim pClient(optPlayLim)
;animation
Dim pSeq(optPlayLim,620)
Dim pState(optPlayLim)
Dim pAnim(optPlayLim)
Dim pOldAnim(optPlayLim)
Dim pAnimTim(optPlayLim)
Dim pAnimSpeed#(optPlayLim)
Dim pStepTim#(optPlayLim)
Dim pHurtDelay(optPlayLim)
Dim pDelayAnim(optPlayLim)
Dim pReacted(optPlayLim)
Dim pHugging(optPlayLim)
Dim pInteract(optPlayLim)
Dim pRefTaunt(optPlayLim,3)
;appearance
Dim pChar(optPlayLim)
Dim pCostume(optPlayLim)
Dim pGloves(optPlayLim)
Dim pChampion(optPlayLim)
Dim pEyes(optPlayLim)
Dim pOldEyes(optPlayLim)
Dim pMouth(optPlayLim)
Dim pSpeaking(optPlayLim)
Dim pLimb(optPlayLim,50)
Dim pScar(optPlayLim,50)
Dim pOldScar(optPlayLim,50)
Dim pShadow(optPlayLim,50)

;///////////////////////////////////////////////////////
;--------------------- CHARACTERS ----------------------
;///////////////////////////////////////////////////////
.Characters
Global no_chars=10
;profile
Dim charName$(optCharLim)
Dim charAge(optCharLim)
Dim charHeight(optCharLim)
Dim charWeight(optCharLim)
Dim charWeightChange(optCharLim)
Dim charEyes(optCharLim)
Dim charPopularity(optCharLim)
Dim charPower(optCharLim)
Dim charReach(optCharLim)
Dim charDexterity(optCharLim)
Dim charAgility(optCharLim)
Dim charStamina(optCharLim)
Dim charToughness(optCharLim)
Dim charOldPopularity(optCharLim)
Dim charOldPower(optCharLim)
Dim charOldReach(optCharLim)
Dim charOldDexterity(optCharLim)
Dim charOldAgility(optCharLim)
Dim charOldStamina(optCharLim)
Dim charOldToughness(optCharLim)
Dim charNewPopularity(optCharLim)
Dim charNewPower(optCharLim)
Dim charNewReach(optCharLim)
Dim charNewDexterity(optCharLim)
Dim charNewAgility(optCharLim)
Dim charNewStamina(optCharLim)
Dim charNewToughness(optCharLim)
;manager stats
Dim charTraining(optCharLim)
Dim charMedical(optCharLim)
Dim charBusiness(optCharLim)
Dim charInspiration(optCharLim)
Dim charAttitude(optCharLim)
Dim charHappiness(optCharLim)
Dim charOldTraining(optCharLim)
Dim charOldMedical(optCharLim)
Dim charOldBusiness(optCharLim)
Dim charOldInspiration(optCharLim)
Dim charOldAttitude(optCharLim)
Dim charOldHappiness(optCharLim)
Dim charNewTraining(optCharLim)
Dim charNewMedical(optCharLim)
Dim charNewBusiness(optCharLim)
Dim charNewInspiration(optCharLim)
Dim charNewAttitude(optCharLim)
Dim charNewHappiness(optCharLim)
;appearance
Dim charBaggy(optCharLim,3) ;0=tight, 1=baggy top, 2=baggy pants, 3=all baggy
Dim charHatStyle(optCharLim,3)
Dim charHat(optCharLim,3)
Dim charSpecs(optCharLim,3)
Dim charHairStyle(optCharLim,3)
Dim charHair(optCharLim,3)
Dim charFace(optCharLim,3)
Dim charBody(optCharLim,3)
Dim charArms(optCharLim,3)
Dim charGloves(optCharLim,3)
Dim charShorts(optCharLim,3)
Dim charLegs(optCharLim,3)
Dim charShoes(optCharLim,3)
;move set
Dim charPunch(optCharLim,10) ;1=left jab, 2=right jab, 3=left hook, 4=right hook, 5=left body jab, 6=right body jab, 7=left body hook, 8=right body hook, 9=left big, 10=right big
Dim charPunchRange(optCharLim,10)
Dim charStance(optCharLim)
Dim charTaunt(optCharLim,5) ;1-2=general, 3=celebration
Dim charBeltStyle(optCharLim) ;1=shoulder, 2=waist
Dim charTheme(optCharLim)
Dim charThemePitch(optCharLim)
Dim charLight(optCharLim)
;status
Dim charPhoto(optCharLim)
Dim charPhotoR(optCharLim)
Dim charPhotoG(optCharLim)
Dim charPhotoB(optCharLim)
Dim charFed(optCharLim)
Dim charManager(optCharLim)
Dim charRelationship(optCharLim,optCharLim) ;-1=enemy, 1=friend
Dim charHistory(optCharLim,optCharLim) ;0=never met, -1=lost, 1=drew, 2=won
Dim charWorth(optCharLim)
Dim charBank(optCharLim)
Dim charContract(optCharLim)
Dim charSalary(optCharLim)
Dim charClause(optCharLim,3)
Dim charRank(optCharLim)
Dim charTranslatedRank(optCharLim)
Dim charOldRank(optCharLim)
Dim charRanked(optCharLim)
Dim charMatches(optCharLim)
Dim charWins(optCharLim)
Dim charHealth(optCharLim)
Dim charOldHealth(optCharLim)
Dim charNewHealth(optCharLim)
Dim charInjured(optCharLim,5)
Dim charOldInjured(optCharLim,5)
Dim charPeaked(optCharLim)
Dim charSelected(optCharLim)
;news handles
Dim charEvent(optCharLim)
Dim charOpponent(optCharLim) 
Dim charFought(optCharLim)
Dim charBracket(optCharLim)
;editor
Global page,no_pages,no_boxes
Dim pageList(10)
Global editChar,editFoc,editModel
Global editScroll,editFilter,editPoints
Global editThemeTest,editExamine
Global advice$,adviceX,adviceY
Global blockData,blockImage
Global no_hatstyles=9,no_specs=8
Global no_hairstyles=46,no_lightshows=11
Global hatX#,hatY#,hatZ#
Global hatXA#,hatYA#,hatZA#
;stat pursuits
Dim statLevel(6)
statLevel(1)=30
statLevel(2)=50
statLevel(3)=70
statLevel(4)=85
statLevel(5)=100
statLevel(6)=100

;///////////////////////////////////////////////////////
;----------------------- PUNCHES -----------------------
;///////////////////////////////////////////////////////
.Punches
Global impactX#,impactY#,impactZ#
Dim punchList(10)
Dim punchName$(100)
Dim punchAnimStart(100)
Dim punchAnimEnd(100)
Dim punchAnimSource(100)
Dim punchSpeed#(100)
Dim punchTransition(100)
Dim punchLength(100)
Dim punchTravel#(100)
Dim punchMomentum(100)
Dim punchActive(100)
Dim punchExpire(100)
Dim punchHand(100) ;1=left, 2=right
Dim punchHeight(100) ;1=high, 2=low
Dim punchRange#(100)
Dim punchPower(100)
Dim punchAngle#(100)
;1-10: left jabs
punchList(1)=5
n=1 : punchName$(n)="Straight Jab"
punchAnimStart(n)=415 : punchAnimEnd(n)=475
punchAnimSource(n)=606 : punchSpeed#(n)=2.6
punchTransition(n)=5 : punchLength(n)=punchTransition(n)+(punchAnimEnd(n)-punchAnimStart(n))
punchTravel#(n)=0.15 : punchMomentum(n)=punchTransition(n)+40
punchActive(n)=punchTransition(n)+10 : punchExpire(n)=punchTransition(n)+30
punchHand(n)=1 : punchHeight(n)=1 : punchRange#(n)=16.0
punchPower(n)=20 : punchAngle#(n)=-5
n=2 : punchName$(n)="Short Jab"
punchAnimStart(n)=910 : punchAnimEnd(n)=960
punchAnimSource(n)=601 : punchSpeed#(n)=2.75
punchTransition(n)=7 : punchLength(n)=punchTransition(n)+(punchAnimEnd(n)-punchAnimStart(n))
punchTravel#(n)=0.175 : punchMomentum(n)=punchTransition(n)+40
punchActive(n)=punchTransition(n)+10 : punchExpire(n)=punchTransition(n)+30
punchHand(n)=1 : punchHeight(n)=1 : punchRange#(n)=14.0
punchPower(n)=25 : punchAngle#(n)=-5
n=3 : punchName$(n)="Hook"
punchAnimStart(n)=325 : punchAnimEnd(n)=390
punchAnimSource(n)=606 : punchSpeed#(n)=2.75
punchTransition(n)=10 : punchLength(n)=punchTransition(n)+(punchAnimEnd(n)-punchAnimStart(n))
punchTravel#(n)=0.225 : punchMomentum(n)=punchTransition(n)+40
punchActive(n)=punchTransition(n)+17 : punchExpire(n)=punchTransition(n)+35
punchHand(n)=1 : punchHeight(n)=1 : punchRange#(n)=14.0
punchPower(n)=30 : punchAngle#(n)=-15
n=4 : punchName$(n)="Uppercut"
punchAnimStart(n)=2145 : punchAnimEnd(n)=2225
punchAnimSource(n)=607 : punchSpeed#(n)=2.2
punchTransition(n)=5 : punchLength(n)=(punchTransition(n)+(punchAnimEnd(n)-punchAnimStart(n)))-10
punchTravel#(n)=0.2 : punchMomentum(n)=punchTransition(n)+40
punchActive(n)=punchTransition(n)+15 : punchExpire(n)=punchTransition(n)+35
punchHand(n)=1 : punchHeight(n)=1 : punchRange#(n)=13.0
punchPower(n)=35 : punchAngle#(n)=-5
n=5 : punchName$(n)="Hammer Blow"
punchAnimStart(n)=325 : punchAnimEnd(n)=380
punchAnimSource(n)=608 : punchSpeed#(n)=2.0
punchTransition(n)=10 : punchLength(n)=punchTransition(n)+(punchAnimEnd(n)-punchAnimStart(n))
punchTravel#(n)=0.2 : punchMomentum(n)=punchTransition(n)+40
punchActive(n)=punchTransition(n)+14 : punchExpire(n)=punchTransition(n)+28
punchHand(n)=1 : punchHeight(n)=1 : punchRange#(n)=13.0
punchPower(n)=35 : punchAngle#(n)=-5
;11-20: right jabs
punchList(2)=5
n=11 : punchName$(n)="Straight Jab"
punchAnimStart(n)=235 : punchAnimEnd(n)=300
punchAnimSource(n)=606 : punchSpeed#(n)=2.6
punchTransition(n)=5 : punchLength(n)=punchTransition(n)+(punchAnimEnd(n)-punchAnimStart(n))
punchTravel#(n)=0.15 : punchMomentum(n)=punchTransition(n)+40
punchActive(n)=punchTransition(n)+10 : punchExpire(n)=punchTransition(n)+30
punchHand(n)=2 : punchHeight(n)=1 : punchRange#(n)=16.0
punchPower(n)=25 : punchAngle#(n)=5
n=12 : punchName$(n)="Short Jab"
punchAnimStart(n)=640 : punchAnimEnd(n)=705
punchAnimSource(n)=601 : punchSpeed#(n)=2.7
punchTransition(n)=10 : punchLength(n)=punchTransition(n)+(punchAnimEnd(n)-punchAnimStart(n))
punchTravel#(n)=0.2 : punchMomentum(n)=punchTransition(n)+40
punchActive(n)=punchTransition(n)+15 : punchExpire(n)=punchTransition(n)+30
punchHand(n)=2 : punchHeight(n)=1 : punchRange#(n)=14.0
punchPower(n)=30 : punchAngle#(n)=5
n=13 : punchName$(n)="Hook"
punchAnimStart(n)=2250 : punchAnimEnd(n)=2315
punchAnimSource(n)=607 : punchSpeed#(n)=2.5
punchTransition(n)=10 : punchLength(n)=punchTransition(n)+(punchAnimEnd(n)-punchAnimStart(n))
punchTravel#(n)=0.225 : punchMomentum(n)=punchTransition(n)+40
punchActive(n)=punchTransition(n)+15 : punchExpire(n)=punchTransition(n)+30
punchHand(n)=2 : punchHeight(n)=1 : punchRange#(n)=13.0
punchPower(n)=35 : punchAngle#(n)=15
n=14 : punchName$(n)="Uppercut"
punchAnimStart(n)=2070 : punchAnimEnd(n)=2135
punchAnimSource(n)=607 : punchSpeed#(n)=2.0
punchTransition(n)=10 : punchLength(n)=(punchTransition(n)+(punchAnimEnd(n)-punchAnimStart(n)))-10
punchTravel#(n)=0.25 : punchMomentum(n)=punchTransition(n)+40
punchActive(n)=punchTransition(n)+15 : punchExpire(n)=punchTransition(n)+35
punchHand(n)=2 : punchHeight(n)=1 : punchRange#(n)=13.0
punchPower(n)=35 : punchAngle#(n)=5
n=15 : punchName$(n)="Hammer Blow"
punchAnimStart(n)=245 : punchAnimEnd(n)=300
punchAnimSource(n)=608 : punchSpeed#(n)=2.0
punchTransition(n)=10 : punchLength(n)=punchTransition(n)+(punchAnimEnd(n)-punchAnimStart(n))
punchTravel#(n)=0.225 : punchMomentum(n)=punchTransition(n)+35
punchActive(n)=punchTransition(n)+14 : punchExpire(n)=punchTransition(n)+28
punchHand(n)=2 : punchHeight(n)=1 : punchRange#(n)=13.0
punchPower(n)=35 : punchAngle#(n)=5
;21-30: left hooks
punchList(3)=7
n=21 : punchName$(n)="Hook"
punchAnimStart(n)=990 : punchAnimEnd(n)=1055
punchAnimSource(n)=601 : punchSpeed#(n)=2.3
punchTransition(n)=15 : punchLength(n)=punchTransition(n)+(punchAnimEnd(n)-punchAnimStart(n))
punchTravel#(n)=0.25 : punchMomentum(n)=punchTransition(n)+47
punchActive(n)=punchTransition(n)+17 : punchExpire(n)=punchTransition(n)+37
punchHand(n)=1 : punchHeight(n)=1 : punchRange#(n)=14.0
punchPower(n)=50 : punchAngle#(n)=-25
n=22 : punchName$(n)="Long Uppercut"
punchAnimStart(n)=605 : punchAnimEnd(n)=680
punchAnimSource(n)=606 : punchSpeed#(n)=2.4
punchTransition(n)=15 : punchLength(n)=(punchTransition(n)+(punchAnimEnd(n)-punchAnimStart(n)))-10
punchTravel#(n)=0.225 : punchMomentum(n)=punchTransition(n)+55
punchActive(n)=punchTransition(n)+16 : punchExpire(n)=punchTransition(n)+38
punchHand(n)=1 : punchHeight(n)=1 : punchRange#(n)=12.0
punchPower(n)=55 : punchAngle#(n)=-15
n=23 : punchName$(n)="Hammer Blow"
punchAnimStart(n)=735 : punchAnimEnd(n)=795
punchAnimSource(n)=607 : punchSpeed#(n)=1.9
punchTransition(n)=17 : punchLength(n)=punchTransition(n)+(punchAnimEnd(n)-punchAnimStart(n))
punchTravel#(n)=0.275 : punchMomentum(n)=punchTransition(n)+45
punchActive(n)=punchTransition(n)+15 : punchExpire(n)=punchTransition(n)+30
punchHand(n)=1 : punchHeight(n)=1 : punchRange#(n)=15.0
punchPower(n)=55 : punchAngle#(n)=-35
n=24 : punchName$(n)="Backhand"
punchAnimStart(n)=1150 : punchAnimEnd(n)=1215
punchAnimSource(n)=607 : punchSpeed#(n)=1.8
punchTransition(n)=17 : punchLength(n)=punchTransition(n)+(punchAnimEnd(n)-punchAnimStart(n))
punchTravel#(n)=0.3 : punchMomentum(n)=punchTransition(n)+50
punchActive(n)=punchTransition(n)+5 : punchExpire(n)=punchTransition(n)+20
punchHand(n)=1 : punchHeight(n)=1 : punchRange#(n)=12.0
punchPower(n)=55 : punchAngle#(n)=15
n=25 : punchName$(n)="Straight Punch"
punchAnimStart(n)=1395 : punchAnimEnd(n)=1455
punchAnimSource(n)=607 : punchSpeed#(n)=1.8
punchTransition(n)=12 : punchLength(n)=punchTransition(n)+(punchAnimEnd(n)-punchAnimStart(n))
punchTravel#(n)=0.25 : punchMomentum(n)=punchTransition(n)+35
punchActive(n)=punchTransition(n)+8 : punchExpire(n)=punchTransition(n)+25
punchHand(n)=1 : punchHeight(n)=1 : punchRange#(n)=16.0
punchPower(n)=45 : punchAngle#(n)=-15
n=26 : punchName$(n)="Short Uppercut"
punchAnimStart(n)=1975 : punchAnimEnd(n)=2045
punchAnimSource(n)=607 : punchSpeed#(n)=1.8
punchTransition(n)=15 : punchLength(n)=(punchTransition(n)+(punchAnimEnd(n)-punchAnimStart(n)))-10
punchTravel#(n)=0.25 : punchMomentum(n)=punchTransition(n)+45
punchActive(n)=punchTransition(n)+15 : punchExpire(n)=punchTransition(n)+35
punchHand(n)=1 : punchHeight(n)=1 : punchRange#(n)=14.0
punchPower(n)=55 : punchAngle#(n)=-15
n=27 : punchName$(n)="Heavy Hook"
punchAnimStart(n)=890 : punchAnimEnd(n)=970
punchAnimSource(n)=606 : punchSpeed#(n)=2.25
punchTransition(n)=15 : punchLength(n)=punchTransition(n)+(punchAnimEnd(n)-punchAnimStart(n))
punchTravel#(n)=0.275 : punchMomentum(n)=punchTransition(n)+45
punchActive(n)=punchTransition(n)+17 : punchExpire(n)=punchTransition(n)+37
punchHand(n)=1 : punchHeight(n)=1 : punchRange#(n)=13.0
punchPower(n)=55 : punchAngle#(n)=-25
;31-40: right hooks
punchList(4)=7
n=31 : punchName$(n)="Hook"
punchAnimStart(n)=820 : punchAnimEnd(n)=885
punchAnimSource(n)=601 : punchSpeed#(n)=2.25
punchTransition(n)=17 : punchLength(n)=punchTransition(n)+(punchAnimEnd(n)-punchAnimStart(n))
punchTravel#(n)=0.25 : punchMomentum(n)=punchTransition(n)+47
punchActive(n)=punchTransition(n)+17 : punchExpire(n)=punchTransition(n)+37
punchHand(n)=2 : punchHeight(n)=1 : punchRange#(n)=14.0
punchPower(n)=55 : punchAngle#(n)=25
n=32 : punchName$(n)="Long Uppercut"
punchAnimStart(n)=500 : punchAnimEnd(n)=580
punchAnimSource(n)=606 : punchSpeed#(n)=2.4
punchTransition(n)=17 : punchLength(n)=(punchTransition(n)+(punchAnimEnd(n)-punchAnimStart(n)))-10
punchTravel#(n)=0.25 : punchMomentum(n)=punchTransition(n)+55
punchActive(n)=punchTransition(n)+16 : punchExpire(n)=punchTransition(n)+38
punchHand(n)=2 : punchHeight(n)=1 : punchRange#(n)=12.0
punchPower(n)=60 : punchAngle#(n)=15
n=33 : punchName$(n)="Hammer Blow"
punchAnimStart(n)=650 : punchAnimEnd(n)=710
punchAnimSource(n)=607 : punchSpeed#(n)=1.85
punchTransition(n)=20 : punchLength(n)=punchTransition(n)+(punchAnimEnd(n)-punchAnimStart(n))
punchTravel#(n)=0.275 : punchMomentum(n)=punchTransition(n)+45
punchActive(n)=punchTransition(n)+15 : punchExpire(n)=punchTransition(n)+30
punchHand(n)=2 : punchHeight(n)=1 : punchRange#(n)=15.0
punchPower(n)=60 : punchAngle#(n)=35
n=34 : punchName$(n)="Backhand"
punchAnimStart(n)=1060 : punchAnimEnd(n)=1125
punchAnimSource(n)=607 : punchSpeed#(n)=1.8
punchTransition(n)=20 : punchLength(n)=punchTransition(n)+(punchAnimEnd(n)-punchAnimStart(n))
punchTravel#(n)=0.275 : punchMomentum(n)=punchTransition(n)+50
punchActive(n)=punchTransition(n)+5 : punchExpire(n)=punchTransition(n)+20
punchHand(n)=2 : punchHeight(n)=1 : punchRange#(n)=12.0
punchPower(n)=60 : punchAngle#(n)=-15
n=35 : punchName$(n)="Straight Punch"
punchAnimStart(n)=1310 : punchAnimEnd(n)=1370
punchAnimSource(n)=607 : punchSpeed#(n)=1.8
punchTransition(n)=15 : punchLength(n)=punchTransition(n)+(punchAnimEnd(n)-punchAnimStart(n))
punchTravel#(n)=0.275 : punchMomentum(n)=punchTransition(n)+35
punchActive(n)=punchTransition(n)+8 : punchExpire(n)=punchTransition(n)+25
punchHand(n)=2 : punchHeight(n)=1 : punchRange#(n)=16.0
punchPower(n)=50 : punchAngle#(n)=15
n=36 : punchName$(n)="Short Uppercut"
punchAnimStart(n)=1880 : punchAnimEnd(n)=1950
punchAnimSource(n)=607 : punchSpeed#(n)=1.65
punchTransition(n)=17 : punchLength(n)=(punchTransition(n)+(punchAnimEnd(n)-punchAnimStart(n)))-10
punchTravel#(n)=0.25 : punchMomentum(n)=punchTransition(n)+45
punchActive(n)=punchTransition(n)+15 : punchExpire(n)=punchTransition(n)+35
punchHand(n)=2 : punchHeight(n)=1 : punchRange#(n)=14.0
punchPower(n)=60 : punchAngle#(n)=15
n=37 : punchName$(n)="Heavy Hook"
punchAnimStart(n)=780 : punchAnimEnd(n)=860
punchAnimSource(n)=606 : punchSpeed#(n)=2.25
punchTransition(n)=17 : punchLength(n)=punchTransition(n)+(punchAnimEnd(n)-punchAnimStart(n))
punchTravel#(n)=0.275 : punchMomentum(n)=punchTransition(n)+45
punchActive(n)=punchTransition(n)+17 : punchExpire(n)=punchTransition(n)+37
punchHand(n)=2 : punchHeight(n)=1 : punchRange#(n)=13.0
punchPower(n)=60 : punchAngle#(n)=25
;41-50: left body jabs
punchList(5)=2
n=41 : punchName$(n)="Underhand Jab"
punchAnimStart(n)=1255 : punchAnimEnd(n)=1320
punchAnimSource(n)=601 : punchSpeed#(n)=2.6
punchTransition(n)=7 : punchLength(n)=punchTransition(n)+(punchAnimEnd(n)-punchAnimStart(n))
punchTravel#(n)=0.25 : punchMomentum(n)=punchTransition(n)+50
punchActive(n)=punchTransition(n)+15 : punchExpire(n)=punchTransition(n)+40
punchHand(n)=1 : punchHeight(n)=2 : punchRange#(n)=13.0
punchPower(n)=30 : punchAngle#(n)=-10
n=42 : punchName$(n)="Straight Punch"
punchAnimStart(n)=1080 : punchAnimEnd(n)=1140
punchAnimSource(n)=606 : punchSpeed#(n)=2.6
punchTransition(n)=7 : punchLength(n)=punchTransition(n)+(punchAnimEnd(n)-punchAnimStart(n))
punchTravel#(n)=0.225 : punchMomentum(n)=punchTransition(n)+45
punchActive(n)=punchTransition(n)+15 : punchExpire(n)=punchTransition(n)+40
punchHand(n)=1 : punchHeight(n)=2 : punchRange#(n)=14.0
punchPower(n)=30 : punchAngle#(n)=-10
;51-60: right body jabs
punchList(6)=2
n=51 : punchName$(n)="Underhand Jab"
punchAnimStart(n)=1085 : punchAnimEnd(n)=1150
punchAnimSource(n)=601 : punchSpeed#(n)=2.5
punchTransition(n)=10 : punchLength(n)=punchTransition(n)+(punchAnimEnd(n)-punchAnimStart(n))
punchTravel#(n)=0.25 : punchMomentum(n)=punchTransition(n)+50
punchActive(n)=punchTransition(n)+20 : punchExpire(n)=punchTransition(n)+40
punchHand(n)=2 : punchHeight(n)=2 : punchRange#(n)=13.0 
punchPower(n)=35 : punchAngle#(n)=10
n=52 : punchName$(n)="Straight Punch"
punchAnimStart(n)=995 : punchAnimEnd(n)=1055
punchAnimSource(n)=606 : punchSpeed#(n)=2.5
punchTransition(n)=10 : punchLength(n)=punchTransition(n)+(punchAnimEnd(n)-punchAnimStart(n))
punchTravel#(n)=0.225 : punchMomentum(n)=punchTransition(n)+45
punchActive(n)=punchTransition(n)+15 : punchExpire(n)=punchTransition(n)+40
punchHand(n)=2 : punchHeight(n)=2 : punchRange#(n)=14.0 
punchPower(n)=35 : punchAngle#(n)=10
;61-70: left body hooks
punchList(7)=3
n=61 : punchName$(n)="Hook"
punchAnimStart(n)=1445 : punchAnimEnd(n)=1510
punchAnimSource(n)=601 : punchSpeed#(n)=2.1
punchTransition(n)=15 : punchLength(n)=punchTransition(n)+(punchAnimEnd(n)-punchAnimStart(n))
punchTravel#(n)=0.25 : punchMomentum(n)=punchTransition(n)+50
punchActive(n)=punchTransition(n)+15 : punchExpire(n)=punchTransition(n)+40
punchHand(n)=1 : punchHeight(n)=2 : punchRange#(n)=13.0 
punchPower(n)=55 : punchAngle#(n)=-35
n=62 : punchName$(n)="Straight Punch"
punchAnimStart(n)=1280 : punchAnimEnd(n)=1360
punchAnimSource(n)=606 : punchSpeed#(n)=2.1
punchTransition(n)=15 : punchLength(n)=punchTransition(n)+(punchAnimEnd(n)-punchAnimStart(n))
punchTravel#(n)=0.2 : punchMomentum(n)=punchTransition(n)+55
punchActive(n)=punchTransition(n)+20 : punchExpire(n)=punchTransition(n)+45
punchHand(n)=1 : punchHeight(n)=2 : punchRange#(n)=16.0 
punchPower(n)=50 : punchAngle#(n)=-20
n=63 : punchName$(n)="Uppercut"
punchAnimStart(n)=1795 : punchAnimEnd(n)=1855
punchAnimSource(n)=607 : punchSpeed#(n)=1.7
punchTransition(n)=20 : punchLength(n)=(punchTransition(n)+(punchAnimEnd(n)-punchAnimStart(n)))-5
punchTravel#(n)=0.25 : punchMomentum(n)=punchTransition(n)+40
punchActive(n)=punchTransition(n)+15 : punchExpire(n)=punchTransition(n)+30
punchHand(n)=1 : punchHeight(n)=2 : punchRange#(n)=13.0 
punchPower(n)=60 : punchAngle#(n)=-35
;71-80: right body hooks
punchList(8)=3
n=71 : punchName$(n)="Hook"
punchAnimStart(n)=1350 : punchAnimEnd(n)=1415
punchAnimSource(n)=601 : punchSpeed#(n)=2.05
punchTransition(n)=17 : punchLength(n)=punchTransition(n)+(punchAnimEnd(n)-punchAnimStart(n))
punchTravel#(n)=0.25 : punchMomentum(n)=punchTransition(n)+50
punchActive(n)=punchTransition(n)+15 : punchExpire(n)=punchTransition(n)+40
punchHand(n)=2 : punchHeight(n)=2 : punchRange#(n)=13.0 
punchPower(n)=60 : punchAngle#(n)=35
n=72 : punchName$(n)="Straight Punch"
punchAnimStart(n)=1170 : punchAnimEnd(n)=1250
punchAnimSource(n)=606 : punchSpeed#(n)=2.05
punchTransition(n)=17 : punchLength(n)=punchTransition(n)+(punchAnimEnd(n)-punchAnimStart(n))
punchTravel#(n)=0.2 : punchMomentum(n)=punchTransition(n)+55
punchActive(n)=punchTransition(n)+20 : punchExpire(n)=punchTransition(n)+45
punchHand(n)=2 : punchHeight(n)=2 : punchRange#(n)=16.0 
punchPower(n)=55 : punchAngle#(n)=20
n=73 : punchName$(n)="Uppercut"
punchAnimStart(n)=1710 : punchAnimEnd(n)=1770
punchAnimSource(n)=607 : punchSpeed#(n)=1.65
punchTransition(n)=20 : punchLength(n)=(punchTransition(n)+(punchAnimEnd(n)-punchAnimStart(n)))-5
punchTravel#(n)=0.25 : punchMomentum(n)=punchTransition(n)+40
punchActive(n)=punchTransition(n)+15 : punchExpire(n)=punchTransition(n)+30
punchHand(n)=2 : punchHeight(n)=2 : punchRange#(n)=13.0 
punchPower(n)=65 : punchAngle#(n)=35
;81-90: left specials
punchList(9)=8
n=81 : punchName$(n)="Big Uppercut"
punchAnimStart(n)=1645 : punchAnimEnd(n)=1720
punchAnimSource(n)=601 : punchSpeed#(n)=1.75
punchTransition(n)=17 : punchLength(n)=punchTransition(n)+(punchAnimEnd(n)-punchAnimStart(n))
punchTravel#(n)=0.25 : punchMomentum(n)=punchTransition(n)+43
punchActive(n)=punchTransition(n)+12 : punchExpire(n)=punchTransition(n)+30
punchHand(n)=1 : punchHeight(n)=1 : punchRange#(n)=14.0
punchPower(n)=75 : punchAngle#(n)=-25
n=82 : punchName$(n)="Heavy Hook"
punchAnimStart(n)=890 : punchAnimEnd(n)=970
punchAnimSource(n)=606 : punchSpeed#(n)=1.85
punchTransition(n)=20 : punchLength(n)=punchTransition(n)+(punchAnimEnd(n)-punchAnimStart(n))
punchTravel#(n)=0.3 : punchMomentum(n)=punchTransition(n)+45
punchActive(n)=punchTransition(n)+17 : punchExpire(n)=punchTransition(n)+37
punchHand(n)=1 : punchHeight(n)=1 : punchRange#(n)=13.0
punchPower(n)=75 : punchAngle#(n)=-25
n=83 : punchName$(n)="Double Axe Handle"
punchAnimStart(n)=1975 : punchAnimEnd(n)=2065
punchAnimSource(n)=606 : punchSpeed#(n)=1.85
punchTransition(n)=25 : punchLength(n)=punchTransition(n)+(punchAnimEnd(n)-punchAnimStart(n))
punchTravel#(n)=0.2 : punchMomentum(n)=punchTransition(n)+50
punchActive(n)=punchTransition(n)+18 : punchExpire(n)=punchTransition(n)+38
punchHand(n)=1 : punchHeight(n)=1 : punchRange#(n)=14.0
punchPower(n)=85 : punchAngle#(n)=-25
n=84 : punchName$(n)="Spinning Punch"
punchAnimStart(n)=430 : punchAnimEnd(n)=555
punchAnimSource(n)=607 : punchSpeed#(n)=2.0
punchTransition(n)=5 : punchLength(n)=punchTransition(n)+(punchAnimEnd(n)-punchAnimStart(n))
punchTravel#(n)=0.2 : punchMomentum(n)=punchTransition(n)+80
punchActive(n)=punchTransition(n)+50 : punchExpire(n)=punchTransition(n)+70
punchHand(n)=1 : punchHeight(n)=1 : punchRange#(n)=15.0
punchPower(n)=80 : punchAngle#(n)=-15
n=85 : punchName$(n)="Hammer Blow"
punchAnimStart(n)=735 : punchAnimEnd(n)=795
punchAnimSource(n)=607 : punchSpeed#(n)=1.6
punchTransition(n)=27 : punchLength(n)=punchTransition(n)+(punchAnimEnd(n)-punchAnimStart(n))
punchTravel#(n)=0.275 : punchMomentum(n)=punchTransition(n)+45
punchActive(n)=punchTransition(n)+15 : punchExpire(n)=punchTransition(n)+30
punchHand(n)=1 : punchHeight(n)=1 : punchRange#(n)=15.0
punchPower(n)=80 : punchAngle#(n)=-35
n=86 : punchName$(n)="Backhand"
punchAnimStart(n)=1150 : punchAnimEnd(n)=1215
punchAnimSource(n)=607 : punchSpeed#(n)=1.5
punchTransition(n)=22 : punchLength(n)=punchTransition(n)+(punchAnimEnd(n)-punchAnimStart(n))
punchTravel#(n)=0.3 : punchMomentum(n)=punchTransition(n)+50
punchActive(n)=punchTransition(n)+5 : punchExpire(n)=punchTransition(n)+20
punchHand(n)=1 : punchHeight(n)=1 : punchRange#(n)=12.0
punchPower(n)=80 : punchAngle#(n)=15
n=87 : punchName$(n)="Wild Hook"
punchAnimStart(n)=1060 : punchAnimEnd(n)=1130
punchAnimSource(n)=608 : punchSpeed#(n)=1.7
punchTransition(n)=22 : punchLength(n)=punchTransition(n)+(punchAnimEnd(n)-punchAnimStart(n))
punchTravel#(n)=0.275 : punchMomentum(n)=punchTransition(n)+45
punchActive(n)=punchTransition(n)+12 : punchExpire(n)=punchTransition(n)+25
punchHand(n)=1 : punchHeight(n)=1 : punchRange#(n)=15.0
punchPower(n)=80 : punchAngle#(n)=-25
n=88 : punchName$(n)="Super Jab"
punchAnimStart(n)=1520 : punchAnimEnd(n)=1600
punchAnimSource(n)=608 : punchSpeed#(n)=1.7
punchTransition(n)=22 : punchLength(n)=punchTransition(n)+(punchAnimEnd(n)-punchAnimStart(n))
punchTravel#(n)=0.275 : punchMomentum(n)=punchTransition(n)+45
punchActive(n)=punchTransition(n)+14 : punchExpire(n)=punchTransition(n)+35
punchHand(n)=1 : punchHeight(n)=1 : punchRange#(n)=17.0
punchPower(n)=75 : punchAngle#(n)=-15
;91-100: right specials
punchList(10)=8
n=91 : punchName$(n)="Big Uppercut"
punchAnimStart(n)=1540 : punchAnimEnd(n)=1615
punchAnimSource(n)=601 : punchSpeed#(n)=1.7
punchTransition(n)=20 : punchLength(n)=punchTransition(n)+(punchAnimEnd(n)-punchAnimStart(n))
punchTravel#(n)=0.25 : punchMomentum(n)=punchTransition(n)+43
punchActive(n)=punchTransition(n)+12 : punchExpire(n)=punchTransition(n)+30
punchHand(n)=2 : punchHeight(n)=1 : punchRange#(n)=14.0
punchPower(n)=80 : punchAngle#(n)=25
n=92 : punchName$(n)="Heavy Hook"
punchAnimStart(n)=780 : punchAnimEnd(n)=860
punchAnimSource(n)=606 : punchSpeed#(n)=1.8
punchTransition(n)=23 : punchLength(n)=punchTransition(n)+(punchAnimEnd(n)-punchAnimStart(n))
punchTravel#(n)=0.3 : punchMomentum(n)=punchTransition(n)+45
punchActive(n)=punchTransition(n)+17 : punchExpire(n)=punchTransition(n)+37
punchHand(n)=2 : punchHeight(n)=1 : punchRange#(n)=13.0
punchPower(n)=80 : punchAngle#(n)=25
n=93 : punchName$(n)="Double Axe Handle"
punchAnimStart(n)=1850 : punchAnimEnd(n)=1945
punchAnimSource(n)=606 : punchSpeed#(n)=1.85
punchTransition(n)=25 : punchLength(n)=punchTransition(n)+(punchAnimEnd(n)-punchAnimStart(n))
punchTravel#(n)=0.2 : punchMomentum(n)=punchTransition(n)+50
punchActive(n)=punchTransition(n)+18 : punchExpire(n)=punchTransition(n)+38
punchHand(n)=2 : punchHeight(n)=1 : punchRange#(n)=14.0
punchPower(n)=90 : punchAngle#(n)=25
n=94 : punchName$(n)="Spinning Punch"
punchAnimStart(n)=290 : punchAnimEnd(n)=410
punchAnimSource(n)=607 : punchSpeed#(n)=2.0
punchTransition(n)=5 : punchLength(n)=punchTransition(n)+(punchAnimEnd(n)-punchAnimStart(n))
punchTravel#(n)=0.2 : punchMomentum(n)=punchTransition(n)+80
punchActive(n)=punchTransition(n)+50 : punchExpire(n)=punchTransition(n)+70
punchHand(n)=2 : punchHeight(n)=1 : punchRange#(n)=15.0
punchPower(n)=85 : punchAngle#(n)=15
n=95 : punchName$(n)="Hammer Blow"
punchAnimStart(n)=650 : punchAnimEnd(n)=710
punchAnimSource(n)=607 : punchSpeed#(n)=1.6
punchTransition(n)=27 : punchLength(n)=punchTransition(n)+(punchAnimEnd(n)-punchAnimStart(n))
punchTravel#(n)=0.275 : punchMomentum(n)=punchTransition(n)+45
punchActive(n)=punchTransition(n)+15 : punchExpire(n)=punchTransition(n)+30
punchHand(n)=2 : punchHeight(n)=1 : punchRange#(n)=15.0
punchPower(n)=85 : punchAngle#(n)=35
n=96 : punchName$(n)="Backhand"
punchAnimStart(n)=1060 : punchAnimEnd(n)=1125
punchAnimSource(n)=607 : punchSpeed#(n)=1.5
punchTransition(n)=24 : punchLength(n)=punchTransition(n)+(punchAnimEnd(n)-punchAnimStart(n))
punchTravel#(n)=0.275 : punchMomentum(n)=punchTransition(n)+50
punchActive(n)=punchTransition(n)+5 : punchExpire(n)=punchTransition(n)+20
punchHand(n)=2 : punchHeight(n)=1 : punchRange#(n)=12.0
punchPower(n)=85 : punchAngle#(n)=-15
n=97 : punchName$(n)="Wild Hook"
punchAnimStart(n)=960 : punchAnimEnd(n)=1030
punchAnimSource(n)=608 : punchSpeed#(n)=1.7
punchTransition(n)=25 : punchLength(n)=punchTransition(n)+(punchAnimEnd(n)-punchAnimStart(n))
punchTravel#(n)=0.275 : punchMomentum(n)=punchTransition(n)+45
punchActive(n)=punchTransition(n)+12 : punchExpire(n)=punchTransition(n)+25
punchHand(n)=2 : punchHeight(n)=1 : punchRange#(n)=15.0
punchPower(n)=85 : punchAngle#(n)=25
n=98 : punchName$(n)="Super Jab"
punchAnimStart(n)=1410 : punchAnimEnd(n)=1490
punchAnimSource(n)=608 : punchSpeed#(n)=1.7
punchTransition(n)=25 : punchLength(n)=punchTransition(n)+(punchAnimEnd(n)-punchAnimStart(n))
punchTravel#(n)=0.275 : punchMomentum(n)=punchTransition(n)+45
punchActive(n)=punchTransition(n)+14 : punchExpire(n)=punchTransition(n)+35
punchHand(n)=2 : punchHeight(n)=1 : punchRange#(n)=17.0
punchPower(n)=80 : punchAngle#(n)=15

;///////////////////////////////////////////////////////
;---------------------- GESTURES -----------------------
;///////////////////////////////////////////////////////
.Gestures
;stances
Global no_stances=3
Dim stanceName$(no_stances)
stanceName$(0)="None"
stanceName$(1)="Normal"
stanceName$(2)="Lowered"
stanceName$(3)="Raised"
;taunts
Global no_taunts=46
Dim tauntName$(no_taunts)
Dim tauntAnimStart(no_taunts)
Dim tauntAnimEnd(no_taunts)
Dim tauntAnimSource(no_taunts)
Dim tauntSpeed#(no_taunts)
Dim tauntTransition(no_taunts)
Dim tauntLength(no_taunts)
Dim tauntLoop(no_taunts)
n=1 : tauntName$(n)="Punch The Air"
tauntAnimStart(n)=665 : tauntAnimEnd(n)=745
tauntAnimSource(n)=603 : tauntSpeed#(n)=1.0 
tauntTransition(n)=10 : tauntLength(n)=80 : tauntLoop(n)=0
n=2 : tauntName$(n)="Get Outta Here"
tauntAnimStart(n)=755 : tauntAnimEnd(n)=840
tauntAnimSource(n)=603 : tauntSpeed#(n)=1.0
tauntTransition(n)=10 : tauntLength(n)=85 : tauntLoop(n)=0
n=3 : tauntName$(n)="Go Ahead"
tauntAnimStart(n)=1090 : tauntAnimEnd(n)=1180
tauntAnimSource(n)=604 : tauntSpeed#(n)=1.25
tauntTransition(n)=15 : tauntLength(n)=100 : tauntLoop(n)=0
n=4 : tauntName$(n)="Count"
tauntAnimStart(n)=850 : tauntAnimEnd(n)=935
tauntAnimSource(n)=603 : tauntSpeed#(n)=1.25
tauntTransition(n)=10 : tauntLength(n)=90 : tauntLoop(n)=0
n=5 : tauntName$(n)="Rule Out"
tauntAnimStart(n)=945 : tauntAnimEnd(n)=1035
tauntAnimSource(n)=603 : tauntSpeed#(n)=1.25
tauntTransition(n)=10 : tauntLength(n)=100 : tauntLoop(n)=0
n=6 : tauntName$(n)="Break"
tauntAnimStart(n)=1140 : tauntAnimEnd(n)=1230
tauntAnimSource(n)=603 : tauntSpeed#(n)=1.25
tauntTransition(n)=10 : tauntLength(n)=100 : tauntLoop(n)=0
n=7 : tauntName$(n)="Resume"
tauntAnimStart(n)=1240 : tauntAnimEnd(n)=1330
tauntAnimSource(n)=603 : tauntSpeed#(n)=1.25
tauntTransition(n)=10 : tauntLength(n)=100 : tauntLoop(n)=0
n=8 : tauntName$(n)="Deep In Thought"
tauntAnimStart(n)=985 : tauntAnimEnd(n)=1065
tauntAnimSource(n)=604 : tauntSpeed#(n)=0.25
tauntTransition(n)=20 : tauntLength(n)=90 : tauntLoop(n)=1
n=9 : tauntName$(n)="Wake Up"
tauntAnimStart(n)=2255 : tauntAnimEnd(n)=2295
tauntAnimSource(n)=603 : tauntSpeed#(n)=1.0
tauntTransition(n)=10 : tauntLength(n)=45 : tauntLoop(n)=0
n=10 : tauntName$(n)="Sore Hand"
tauntAnimStart(n)=210 : tauntAnimEnd(n)=350
tauntAnimSource(n)=604 : tauntSpeed#(n)=1.0
tauntTransition(n)=15 : tauntLength(n)=145 : tauntLoop(n)=0
n=11 : tauntName$(n)="Sore Arm"
tauntAnimStart(n)=270 : tauntAnimEnd(n)=350
tauntAnimSource(n)=604 : tauntSpeed#(n)=1.0
tauntTransition(n)=20 : tauntLength(n)=90 : tauntLoop(n)=0
n=12 : tauntName$(n)="Sore Head"
tauntAnimStart(n)=535 : tauntAnimEnd(n)=670
tauntAnimSource(n)=604 : tauntSpeed#(n)=1.0
tauntTransition(n)=10 : tauntLength(n)=135 : tauntLoop(n)=0
n=13 : tauntName$(n)="Sore Ribs"
tauntAnimStart(n)=695 : tauntAnimEnd(n)=830
tauntAnimSource(n)=604 : tauntSpeed#(n)=1.25
tauntTransition(n)=10 : tauntLength(n)=135 : tauntLoop(n)=0
n=14 : tauntName$(n)="Sore Leg"
tauntAnimStart(n)=860 : tauntAnimEnd(n)=975
tauntAnimSource(n)=604 : tauntSpeed#(n)=1.0
tauntTransition(n)=10 : tauntLength(n)=115 : tauntLoop(n)=0
n=15 : tauntName$(n)="Shake Raised Arms"
tauntAnimStart(n)=1190 : tauntAnimEnd(n)=1250
tauntAnimSource(n)=604 : tauntSpeed#(n)=0.6
tauntTransition(n)=20 : tauntLength(n)=100 : tauntLoop(n)=1
n=16 : tauntName$(n)="Pat Chest"
tauntAnimStart(n)=1275 : tauntAnimEnd(n)=1380
tauntAnimSource(n)=604 : tauntSpeed#(n)=1.0
tauntTransition(n)=10 : tauntLength(n)=105 : tauntLoop(n)=0
n=17 : tauntName$(n)="Shrug Shoulders"
tauntAnimStart(n)=1390 : tauntAnimEnd(n)=1470
tauntAnimSource(n)=604 : tauntSpeed#(n)=0.75
tauntTransition(n)=10 : tauntLength(n)=80 : tauntLoop(n)=0
n=18 : tauntName$(n)="Belt Around Waist"
tauntAnimStart(n)=1620 : tauntAnimEnd(n)=1740
tauntAnimSource(n)=604 : tauntSpeed#(n)=0.5
tauntTransition(n)=20 : tauntLength(n)=120 : tauntLoop(n)=0
n=19 : tauntName$(n)="Belt On Shoulder"
tauntAnimStart(n)=1790 : tauntAnimEnd(n)=1910
tauntAnimSource(n)=604 : tauntSpeed#(n)=0.5
tauntTransition(n)=20 : tauntLength(n)=120 : tauntLoop(n)=0
n=20 : tauntName$(n)="Go Away"
tauntAnimStart(n)=1920 : tauntAnimEnd(n)=2010
tauntAnimSource(n)=604 : tauntSpeed#(n)=0.5
tauntTransition(n)=10 : tauntLength(n)=90 : tauntLoop(n)=1
n=21 : tauntName$(n)="Folded Arms"
tauntAnimStart(n)=2020 : tauntAnimEnd(n)=2080
tauntAnimSource(n)=604 : tauntSpeed#(n)=0.25
tauntTransition(n)=20 : tauntLength(n)=60 : tauntLoop(n)=1
n=22 : tauntName$(n)="Self Abuse"
tauntAnimStart(n)=70 : tauntAnimEnd(n)=210
tauntAnimSource(n)=606 : tauntSpeed#(n)=1.5
tauntTransition(n)=10 : tauntLength(n)=140 : tauntLoop(n)=1
n=23 : tauntName$(n)="Wind Up"
tauntAnimStart(n)=690 : tauntAnimEnd(n)=750
tauntAnimSource(n)=606 : tauntSpeed#(n)=1.5
tauntTransition(n)=10 : tauntLength(n)=120 : tauntLoop(n)=1
n=24 : tauntName$(n)="Disappointment"
tauntAnimStart(n)=1520 : tauntAnimEnd(n)=1620
tauntAnimSource(n)=606 : tauntSpeed#(n)=0.4
tauntTransition(n)=30 : tauntLength(n)=100 : tauntLoop(n)=0
n=25 : tauntName$(n)="Hands On Hips"
tauntAnimStart(n)=1630 : tauntAnimEnd(n)=1690
tauntAnimSource(n)=606 : tauntSpeed#(n)=0.25
tauntTransition(n)=20 : tauntLength(n)=60 : tauntLoop(n)=1
n=26 : tauntName$(n)="Shake Fist"
tauntAnimStart(n)=1730 : tauntAnimEnd(n)=1820
tauntAnimSource(n)=606 : tauntSpeed#(n)=1.0
tauntTransition(n)=20 : tauntLength(n)=90 : tauntLoop(n)=0
n=27 : tauntName$(n)="Point Forwards"
tauntAnimStart(n)=140 : tauntAnimEnd(n)=200
tauntAnimSource(n)=607 : tauntSpeed#(n)=0.5
tauntTransition(n)=15 : tauntLength(n)=60 : tauntLoop(n)=1
n=28 : tauntName$(n)="Point To Side"
tauntAnimStart(n)=210 : tauntAnimEnd(n)=270
tauntAnimSource(n)=607 : tauntSpeed#(n)=0.5
tauntTransition(n)=15 : tauntLength(n)=60 : tauntLoop(n)=1
n=29 : tauntName$(n)="Shake Finger"
tauntAnimStart(n)=70 : tauntAnimEnd(n)=130
tauntAnimSource(n)=607 : tauntSpeed#(n)=0.75
tauntTransition(n)=15 : tauntLength(n)=60 : tauntLoop(n)=1
n=30 : tauntName$(n)="Applause"
tauntAnimStart(n)=565 : tauntAnimEnd(n)=625
tauntAnimSource(n)=607 : tauntSpeed#(n)=0.6
tauntTransition(n)=20 : tauntLength(n)=60 : tauntLoop(n)=1
n=31 : tauntName$(n)="Raised Arm"
tauntAnimStart(n)=805 : tauntAnimEnd(n)=865
tauntAnimSource(n)=607 : tauntSpeed#(n)=0.25
tauntTransition(n)=20 : tauntLength(n)=60 : tauntLoop(n)=1
n=32 : tauntName$(n)="Raised Arms"
tauntAnimStart(n)=875 : tauntAnimEnd(n)=935
tauntAnimSource(n)=607 : tauntSpeed#(n)=0.25
tauntTransition(n)=20 : tauntLength(n)=60 : tauntLoop(n)=1
n=33 : tauntName$(n)="Outstretched Arms"
tauntAnimStart(n)=945 : tauntAnimEnd(n)=1005
tauntAnimSource(n)=607 : tauntSpeed#(n)=0.25
tauntTransition(n)=30 : tauntLength(n)=60 : tauntLoop(n)=1
n=34 : tauntName$(n)="Hang Head Forward"
tauntAnimStart(n)=1465 : tauntAnimEnd(n)=1525
tauntAnimSource(n)=607 : tauntSpeed#(n)=0.5
tauntTransition(n)=20 : tauntLength(n)=60 : tauntLoop(n)=1
n=35 : tauntName$(n)="Rubbing Chin"
tauntAnimStart(n)=2110 : tauntAnimEnd(n)=2170
tauntAnimSource(n)=604 : tauntSpeed#(n)=0.25
tauntTransition(n)=20 : tauntLength(n)=60 : tauntLoop(n)=1
n=36 : tauntName$(n)="Come Here"
tauntAnimStart(n)=390 : tauntAnimEnd(n)=450
tauntAnimSource(n)=608 : tauntSpeed#(n)=0.5
tauntTransition(n)=15 : tauntLength(n)=60 : tauntLoop(n)=1
n=37 : tauntName$(n)="Come On"
tauntAnimStart(n)=560 : tauntAnimEnd(n)=620
tauntAnimSource(n)=608 : tauntSpeed#(n)=1.0
tauntTransition(n)=15 : tauntLength(n)=60 : tauntLoop(n)=1
n=38 : tauntName$(n)="Fancy Footwork"
tauntAnimStart(n)=468 : tauntAnimEnd(n)=550
tauntAnimSource(n)=608 : tauntSpeed#(n)=0.75
tauntTransition(n)=10 : tauntLength(n)=80 : tauntLoop(n)=0
n=39 : tauntName$(n)="Power Stance"
tauntAnimStart(n)=1225 : tauntAnimEnd(n)=1285
tauntAnimSource(n)=607 : tauntSpeed#(n)=0.25
tauntTransition(n)=10 : tauntLength(n)=60 : tauntLoop(n)=1
n=40 : tauntName$(n)="Bicep Flex"
tauntAnimStart(n)=630 : tauntAnimEnd(n)=690
tauntAnimSource(n)=608 : tauntSpeed#(n)=0.5
tauntTransition(n)=15 : tauntLength(n)=60 : tauntLoop(n)=1
n=41 : tauntName$(n)="Wrist Fiddle"
tauntAnimStart(n)=700 : tauntAnimEnd(n)=790
tauntAnimSource(n)=608 : tauntSpeed#(n)=0.5
tauntTransition(n)=15 : tauntLength(n)=90 : tauntLoop(n)=1
n=42 : tauntName$(n)="Prayer"
tauntAnimStart(n)=800 : tauntAnimEnd(n)=860
tauntAnimSource(n)=608 : tauntSpeed#(n)=0.25
tauntTransition(n)=15 : tauntLength(n)=60 : tauntLoop(n)=1
n=43 : tauntName$(n)="Wave"
tauntAnimStart(n)=870 : tauntAnimEnd(n)=930
tauntAnimSource(n)=608 : tauntSpeed#(n)=0.5
tauntTransition(n)=20 : tauntLength(n)=60 : tauntLoop(n)=1
n=44 : tauntName$(n)="Calm Down"
tauntAnimStart(n)=1140 : tauntAnimEnd(n)=1200
tauntAnimSource(n)=608 : tauntSpeed#(n)=0.5
tauntTransition(n)=15 : tauntLength(n)=60 : tauntLoop(n)=1
n=45 : tauntName$(n)="Punch Hand"
tauntAnimStart(n)=1230 : tauntAnimEnd(n)=1290
tauntAnimSource(n)=608 : tauntSpeed#(n)=1.0
tauntTransition(n)=20 : tauntLength(n)=60 : tauntLoop(n)=0
n=46 : tauntName$(n)="Hammer Hand"
tauntAnimStart(n)=1320 : tauntAnimEnd(n)=1380
tauntAnimSource(n)=608 : tauntSpeed#(n)=1.0
tauntTransition(n)=20 : tauntLength(n)=60 : tauntLoop(n)=0

;///////////////////////////////////////////////////////
;--------------------- GRAPHICS ------------------------
;///////////////////////////////////////////////////////
.Images
;variables
Dim font(10)
Dim gIntro(2)
Dim gLogo(3)
Dim gMenu(10)
Global gBackground,gMDickie,gOutro
Global gPortraitBase,gPortraitBorder
Global gMenuPortrait,gMiniBlackout
Global gDateHighlight
Dim gMeter(2)
Dim gHealth(4)
Dim gHeat(2)
Dim gSpecial(2)
Dim gScore(5)
Dim gStat(20)
Dim gList(4)
Dim gLoser(3)
Dim gControl(3)
Dim gPlayer(3)
Dim gMonth(2)
Dim gEvent(10)
Dim gHistory(3)
Dim gBelt(5)
Global gCursor,gSmallPrint
Global gClock,gCrown,gBlackout
Global gInjury,gInjuryDate
Global gMagazine,gPressPhoto
Global gNewspaper,gReport
Global gVersus,gOpponent,gCamera
Dim gNewsIdentity(5)
Dim gNewsScene(13)
Dim gNewsAdvert(10)
Dim gArena(30)
;LOADING PROCESS
Function LoadImages()
 ;main fonts
 font(0)=LoadFont("Times New Roman",12,0,0,0)
 font(1)=LoadFont("Times New Roman",15,1,0,0) ;default
 font(2)=LoadFont("Times New Roman",18,1,0,0)
 font(3)=LoadFont("Times New Roman",20,1,0,0) ;name / scores
 font(4)=LoadFont("Times New Roman",26,1,0,0)
 font(5)=LoadFont("Times New Roman",36,1,0,0) ;clock / subtitle text
 font(6)=LoadFont("Times New Roman",44,1,0,0) ;count / enlarged subtitle Text
 font(7)=LoadFont("Times New Roman",62,1,0,0) ;count pulse
 ;background
 gBackground=LoadImage("Graphics/Background.png")
 MaskImage gBackground,255,0,255
 ResizeImage gBackground,GraphicsWidth(),GraphicsHeight()
 ;logos
 For count=1 To 3
  gLogo(count)=LoadImage("Graphics/Logo0"+count+".png")
  MaskImage gLogo(count),255,0,255
 Next
 gMDickie=LoadImage("Graphics/MDickie.png")
 MaskImage gMDickie,255,0,255
 ;menu boxes
 For count=0 To 6
  gMenu(count)=LoadImage("Graphics/Menus/Menu0"+count+".png")
  MaskImage gMenu(count),255,0,255
 Next
 ;menu icons
 gCursor=LoadImage("Graphics/Cursor.png")
 MaskImage gCursor,255,0,255
 gSmallPrint=LoadImage("Graphics/Smallprint.png")
 MaskImage gSmallPrint,255,0,255
 gInjury=LoadImage("Graphics/Injury.png")
 MaskImage gInjury,255,0,255
 ;portraits
 gPortraitBase=LoadImage("Graphics/Portrait_Base.png")
 MaskImage gPortraitBase,255,0,255
 gPortraitBorder=LoadImage("Graphics/Portrait_Border.png")
 MaskImage gPortraitBorder,255,0,255
 gMenuPortrait=LoadImage("Graphics/Menus/Portrait.png")
 MaskImage gMenuPortrait,255,0,255
 gMiniBlackout=LoadImage("Graphics/Menus/Portrait_Blackout.png")
 MaskImage gMiniBlackout,255,0,255
 ;control icons
 For count=0 To 2
  gControl(count)=LoadImage("Graphics/Control0"+count+".png")
  MaskImage gControl(count),255,0,255
 Next 
 ;stat headers
 For count=1 To 16
  gStat(count)=LoadImage("Graphics/Menus/Stat"+Dig$(count,10)+".png")
  MaskImage gStat(count),255,0,255
 Next 
 ;list browsers
 For count=1 To 4
  gList(count)=LoadImage("Graphics/Menus/List"+Dig$(count,10)+".png")
  MaskImage gList(count),255,0,255
 Next 
 ;calendar
 gDateHighlight=LoadImage("Graphics/Calendar/Highlight.png")
 MaskImage gDateHighlight,255,0,255
 For count=1 To 2
  gMonth(count)=LoadImage("Graphics/Calendar/Month0"+count+".png")
  MaskImage gMonth(count),255,0,255
 Next
 For count=0 To 4
  gEvent(count)=LoadImage("Graphics/Calendar/Event0"+count+".png")
  MaskImage gEvent(count),255,0,255
 Next
 gInjuryDate=LoadImage("Graphics/Calendar/Injured.png")
 MaskImage gInjuryDate,255,0,255 
 For count=0 To 2
  gHistory(count)=LoadImage("Graphics/Calendar/History0"+count+".png")
  MaskImage gHistory(count),255,0,255
 Next 
 ;meters
 For count=1 To 4
  gHealth(count)=LoadImage("Graphics/Meters/Health0"+count+".png")
  MaskImage gHealth(count),255,0,255
  If count=<2
   gMeter(count)=LoadImage("Graphics/Meters/Meter0"+count+".png")
   MaskImage gMeter(count),255,0,255
   gHeat(count)=LoadImage("Graphics/Meters/Heat0"+count+".png")
   MaskImage gHeat(count),255,0,255
   gSpecial(count)=LoadImage("Graphics/Meters/Special0"+count+".png")
   MaskImage gSpecial(count),255,0,255
  EndIf
 Next
 ;score card
 For count=1 To 4
  gScore(count)=LoadImage("Graphics/Meters/Score0"+count+".png")
  MaskImage gScore(count),255,0,255
 Next
 ;in-game icons
 gVersus=LoadImage("Graphics/Versus.png")
 MaskImage gVersus,255,0,255
 gCamera=LoadImage("Graphics/Camera.png")
 MaskImage gCamera,255,0,255
 gCrown=LoadImage("Graphics/Crown.png")
 MaskImage gCrown,255,0,255
 For count=1 To 3
  gBelt(count)=LoadImage("Graphics/Belt0"+count+".png")
  MaskImage gBelt(count),255,0,255
 Next
 gClock=LoadImage("Graphics/Clock.png")
 MaskImage gClock,255,0,255
 gBlackout=LoadImage("Graphics/Blackout.png")
 MaskImage gBlackout,255,0,255 
 For count=1 To 3
  gLoser(count)=LoadImage("Graphics/Loser0"+count+".png")
  MaskImage gLoser(count),255,0,255
 Next
 ;articles
 gMagazine=LoadImage("Graphics/Articles/Magazine.png")
 MaskImage gMagazine,255,0,255
 gNewspaper=LoadImage("Graphics/Articles/Newspaper.png")
 MaskImage gNewspaper,255,0,255
 gReport=LoadImage("Graphics/Articles/Report.png")
 MaskImage gReport,255,0,255
 ;newspaper detail
 For count=1 To 1
  gNewsIdentity(count)=LoadImage("Graphics/Articles/Identity"+Dig$(count,10)+".JPG")
  MaskImage gNewsIdentity(count),255,0,255
 Next
 For count=1 To 12
  gNewsScene(count)=LoadImage("Graphics/Articles/Scene"+Dig$(count,10)+".JPG")
  MaskImage gNewsScene(count),255,0,255
 Next
 For count=1 To 9
  gNewsAdvert(count)=LoadImage("Graphics/Articles/Advert"+Dig$(count,10)+".JPG")
  MaskImage gNewsAdvert(count),255,0,255
 Next
 ;arena previews
 For count=1 To 26
  gArena(count)=LoadImage("Graphics/Arenas/Arena"+Dig$(count,10)+".JPG")
  MaskImage gArena(count),255,0,255
 Next
 ;outro
 gOutro=LoadImage("Graphics/Outro.JPG")
 MaskImage gOutro,255,0,255
End Function

;///////////////////////////////////////////////////////
;--------------------- TEXTURES ------------------------
;///////////////////////////////////////////////////////
.Textures
;count hat textures
Global no_hats=0
folder=ReadDir(CurrentDir$()+"Characters/Headwear/")
 Repeat
  filename$=NextFile$(folder)
  namer$=Upper$(Left$(filename$,3))
  If FileType(CurrentDir$()+"Characters/Headwear/"+filename$)=1 And namer$="HAT" And no_hats<100 Then no_hats=no_hats+1
 Until filename$=""
CloseDir(folder)
;count hair textures
Global no_hairs=0
folder=ReadDir(CurrentDir$()+"Characters/Hair/")
 Repeat
  filename$=NextFile$(folder)
  namer$=Upper$(Left$(filename$,4))
  If FileType(CurrentDir$()+"Characters/Hair/"+filename$)=1 And namer$="HAIR" And no_hairs<100 Then no_hairs=no_hairs+1
 Until filename$=""
CloseDir(folder)
;count face textures
Global no_faces=0
folder=ReadDir(CurrentDir$()+"Characters/Faces/")
 Repeat
  filename$=NextFile$(folder)
  namer$=Upper$(Left$(filename$,4))
  If FileType(CurrentDir$()+"Characters/Faces/"+filename$)=1 And namer$="FACE" And no_faces<100 Then no_faces=no_faces+1
 Until filename$=""
CloseDir(folder)
;count body textures
Global no_bodies=0
folder=ReadDir(CurrentDir$()+"Characters/Bodies/")
 Repeat
  filename$=NextFile$(folder)
  namer$=Upper$(Left$(filename$,4))
  If FileType(CurrentDir$()+"Characters/Bodies/"+filename$)=1 And namer$="BODY" And no_bodies<100 Then no_bodies=no_bodies+1
 Until filename$=""
CloseDir(folder)
;count arm textures
Global no_arms=0
folder=ReadDir(CurrentDir$()+"Characters/Arms/")
 Repeat
  filename$=NextFile$(folder)
  namer$=Upper$(Left$(filename$,3))
  If FileType(CurrentDir$()+"Characters/Arms/"+filename$)=1 And namer$="ARM" And no_arms<100 Then no_arms=no_arms+1
 Until filename$=""
CloseDir(folder)
;count glove textures
Global no_gloves=0
folder=ReadDir(CurrentDir$()+"Characters/Gloves/")
 Repeat
  filename$=NextFile$(folder)
  namer$=Upper$(Left$(filename$,5))
  If FileType(CurrentDir$()+"Characters/Gloves/"+filename$)=1 And namer$="GLOVE" And no_gloves<100 Then no_gloves=no_gloves+1
 Until filename$=""
CloseDir(folder)
;count short textures
Global no_shorts=0
folder=ReadDir(CurrentDir$()+"Characters/Shorts/")
 Repeat
  filename$=NextFile$(folder)
  namer$=Upper$(Left$(filename$,6))
  If FileType(CurrentDir$()+"Characters/Shorts/"+filename$)=1 And namer$="SHORTS" And no_shorts<100 Then no_shorts=no_shorts+1
 Until filename$=""
CloseDir(folder)
;count leg textures
Global no_legs=0
folder=ReadDir(CurrentDir$()+"Characters/Legs/")
 Repeat
  filename$=NextFile$(folder)
  namer$=Upper$(Left$(filename$,4))
  If FileType(CurrentDir$()+"Characters/Legs/"+filename$)=1 And namer$="LEGS" And no_legs<100 Then no_legs=no_legs+1
 Until filename$=""
CloseDir(folder)
;world variables
Global tGirder
Dim tCrowd(5)
Dim tVideo(10)
Dim tPlant(4)
Dim tRope(20)
Dim tBinder(2)
Dim tWall(3)
Dim tCeiling(3)
Dim tGround(3)
Global tApron,tCanvas,tCanvasEdge
Global tPad,tPost,tMatting,tBanner
Global tVideoOverlay
;costume variables
Global tEars,tPony
Dim tEyes(3)
Dim tMouth(5)
Dim tSpecs(3)
Dim tHat(100),tHatAccess(100)
Dim tShaved(4)
Dim tHair(100),tHairAccess(100)
Dim tFace(100),tFaceType(100),tFaceAccess(100)
Dim tBody(100),tBodyType(100),tBodyAccess(100)
Dim tArm(100),tArmType(100),tArmAccess(100)
Dim tGlove(100),tGloveAccess(100)
Dim tShorts(100),tShortsAccess(100)
Dim tLegs(100),tLegType(100),tLegsAccess(100)
Dim tBodyShade(20),tBodyShadeAccess(20)
Dim tArmShade(20),tArmShadeAccess(20)
Dim tLegShade(20),tLegShadeAccess(20)
Dim tFaceScar(5)
Dim tBodyScar(5)
Dim tArmScar(5)
Dim tGloveScar(5)
Dim tLegScar(5)
Dim tBelt(3)
;LOADING PROCESS
Function LoadTextures()
 Loader("Please Wait","Loading Textures")
 ;world
 For count=1 To 5
  tCrowd(count)=LoadTexture("World/Sprites/Crowd0"+count+".png",4)
 Next
 For count=1 To 2
  tPlant(count)=LoadTexture("World/Sprites/Plant0"+count+".png",4)
 Next
 tGirder=LoadTexture("World/Sprites/Girder.png",4)
 ;arena variations
 For count=0 To 8
  tRope(count)=LoadTexture("World/Ring/Ropes/Rope"+Dig$(count,10)+".JPG")
 Next
 For count=1 To 2
  tBinder(count)=LoadTexture("World/Ring/Ropes/Binder"+Dig$(count,10)+".JPG")
 Next
 ;videos
 For count=0 To 4
  tVideo(count)=LoadTexture("World/Videos/Video0"+count+".JPG")
 Next
 tVideo(5)=CreateTexture(512,256) ;live footage 
 tVideo(6)=CreateTexture(512,256) ;static shot
 tVideoOverlay=LoadTexture("World/Videos/Overlay.png")
 ;facial expressions
 Loader("Please Wait","Loading Expressions")
 tEars=LoadTexture("Characters/Expressions/Ears.JPG")
 For count=1 To 3
  tEyes(count)=LoadTexture("Characters/Expressions/Eyes0"+count+".JPG")
 Next
 For count=0 To 5
  tMouth(count)=LoadTexture("Characters/Expressions/Mouth0"+count+".JPG")
 Next
 ;costume variations
 Loader("Please Wait","Loading Accessories") 
 For count=1 To 3
  tSpecs(count)=LoadTexture("Characters/Accessories/Specs"+Dig$(count,10)+".JPG")
 Next
 For count=1 To no_hats
  tHat(count)=LoadTexture("Characters/Headwear/Hat"+Dig$(count,10)+".JPG")
 Next
 tPony=LoadTexture("Characters/Hair/Pony.JPG") 
 For count=1 To 4
  tShaved(count)=LoadTexture("Characters/Hair/Shaved"+Dig$(count,10)+".JPG")
 Next
 For count=1 To no_hairs
  tHair(count)=LoadTexture("Characters/Hair/Hair"+Dig$(count,10)+".JPG")
 Next
 For count=1 To no_faces
  Loader("Please Wait","Loading Face "+Dig$(count,10)+" of "+no_faces)
  tFaceType(count)=0
  For scan=1 To 3
   If FileType("Characters/Faces/Face"+Dig$(count,10)+" ("+scan+").JPG")=1 Then tFaceType(count)=scan
  Next
  tFace(count)=LoadTexture("Characters/Faces/Face"+Dig$(count,10)+""+TextureAffix$(tFaceType(count))+".JPG")
 Next
 For count=1 To no_bodies
  Loader("Please Wait","Loading Body "+Dig$(count,10)+" of "+no_bodies)
  tBodyType(count)=0
  For scan=1 To 20
   If FileType("Characters/Bodies/Body"+Dig$(count,10)+" ("+scan+").JPG")=1 Then tBodyType(count)=scan
  Next
  tBody(count)=LoadTexture("Characters/Bodies/Body"+Dig$(count,10)+""+TextureAffix$(tBodyType(count))+".JPG")
 Next
 For count=1 To no_arms
  Loader("Please Wait","Loading Arm "+Dig$(count,10)+" of "+no_arms)
  tArmType(count)=0
  For scan=1 To 20
   If FileType("Characters/Arms/Arm"+Dig$(count,10)+" ("+scan+").JPG")=1 Then tArmType(count)=scan
  Next
  tArm(count)=LoadTexture("Characters/Arms/Arm"+Dig$(count,10)+""+TextureAffix$(tArmType(count))+".JPG")
 Next
 For count=1 To no_gloves
  Loader("Please Wait","Loading Glove "+Dig$(count,10)+" of "+no_gloves)
  tGlove(count)=LoadTexture("Characters/Gloves/Glove"+Dig$(count,10)+".JPG")
 Next
 For count=1 To no_shorts
  Loader("Please Wait","Loading Shorts "+Dig$(count,10)+" of "+no_shorts)
  tShorts(count)=LoadTexture("Characters/Shorts/Shorts"+Dig$(count,10)+".JPG")
 Next 
 For count=1 To no_legs
  Loader("Please Wait","Loading Legs "+Dig$(count,10)+" of "+no_legs)
  tLegType(count)=0
  For scan=1 To 20
   If FileType("Characters/Legs/Legs"+Dig$(count,10)+" ("+scan+").JPG")=1 Then tLegType(count)=scan
  Next
  tLegs(count)=LoadTexture("Characters/Legs/Legs"+Dig$(count,10)+""+TextureAffix$(tLegType(count))+".JPG")
 Next
 ;racial shades
 Loader("Please Wait","Loading Shades")
 For count=1 To 20
  tBodyShade(count)=LoadTexture("Characters/Bodies/Shading/Body"+Dig$(count,10)+".png") 
 Next
 For count=1 To 20
  tArmShade(count)=LoadTexture("Characters/Arms/Shading/Arm"+Dig$(count,10)+".png") 
 Next
 For count=1 To 20
  tLegShade(count)=LoadTexture("Characters/Legs/Shading/Legs"+Dig$(count,10)+".png") 
 Next
 ;scarring
 Loader("Please Wait","Loading Scars")
 For count=0 To 4
  tFaceScar(count)=LoadTexture("Characters/Scarring/Face"+Dig$(count,10)+".JPG") 
 Next
 For count=0 To 4
  tBodyScar(count)=LoadTexture("Characters/Scarring/Body"+Dig$(count,10)+".JPG") 
 Next
 For count=0 To 4
  tArmScar(count)=LoadTexture("Characters/Scarring/Arm"+Dig$(count,10)+".JPG") 
 Next
 For count=0 To 4
  tGloveScar(count)=LoadTexture("Characters/Scarring/Glove"+Dig$(count,10)+".JPG") 
 Next
 For count=0 To 4
  tLegScar(count)=LoadTexture("Characters/Scarring/Legs"+Dig$(count,10)+".JPG") 
 Next
 ;belts
 For count=1 To 3
  tBelt(count)=LoadTexture("World/Sprites/Belt"+Dig$(count,10)+".JPG") 
 Next
End Function

;RESTORE TEXTURES
Function RestoreTextures()
 For count=1 To no_hats
  If tHat(count)>0 And tHatAccess(count)>0
   FreeTexture tHat(count)
   tHat(count)=LoadTexture("Characters/Headwear/Hat"+Dig$(count,10)+".JPG")
  EndIf
 Next
 For count=1 To no_hairs
  If tHair(count)>0 And tHairAccess(count)>0
   FreeTexture tHair(count)
   tHair(count)=LoadTexture("Characters/Hair/Hair"+Dig$(count,10)+".JPG")
  EndIf
 Next
 For count=1 To no_faces
  If tFace(count)>0 And tFaceAccess(count)>0
   FreeTexture tFace(count)
   tFace(count)=LoadTexture("Characters/Faces/Face"+Dig$(count,10)+""+TextureAffix$(tFaceType(count))+".JPG")
  EndIf
 Next
 For count=1 To no_bodies
  If tBody(count)>0 And tBodyAccess(count)>0
   FreeTexture tBody(count)
   tBody(count)=LoadTexture("Characters/Bodies/Body"+Dig$(count,10)+""+TextureAffix$(tBodyType(count))+".JPG")
  EndIf
 Next
 For count=1 To no_arms
  If tArm(count)>0 And tArmAccess(count)>0
   FreeTexture tArm(count)
   tArm(count)=LoadTexture("Characters/Arms/Arm"+Dig$(count,10)+""+TextureAffix$(tArmType(count))+".JPG")
  EndIf
 Next
 For count=1 To no_gloves
  If tGlove(count)>0 And tGloveAccess(count)>0
   FreeTexture tGlove(count)
   tGlove(count)=LoadTexture("Characters/Gloves/Glove"+Dig$(count,10)+".JPG")
  EndIf
 Next
 For count=1 To no_shorts
  If tShorts(count)>0 And tShortsAccess(count)>0
   FreeTexture tShorts(count)
   tShorts(count)=LoadTexture("Characters/Shorts/Shorts"+Dig$(count,10)+".JPG")
  EndIf
 Next 
 For count=1 To no_legs
  If tLegs(count)>0 And tLegsAccess(count)>0
   FreeTexture tLegs(count)
   tLegs(count)=LoadTexture("Characters/Legs/Legs"+Dig$(count,10)+""+TextureAffix$(tLegType(count))+".JPG")
  EndIf
 Next
 For count=1 To 20
  If tBodyShade(count)>0 And tBodyShadeAccess(count)>0
   FreeTexture tBodyShade(count)
   tBodyShade(count)=LoadTexture("Characters/Bodies/Shading/Body"+Dig$(count,10)+".png") 
  EndIf
 Next
 For count=1 To 20
  If tArmShade(count)>0 And tArmShadeAccess(count)>0
   FreeTexture tArmShade(count)
   tArmShade(count)=LoadTexture("Characters/Arms/Shading/Arm"+Dig$(count,10)+".png") 
  EndIf
 Next
 For count=1 To 20
  If tLegShade(count)>0 And tLegShadeAccess(count)>0
   FreeTexture tLegShade(count)
   tLegShade(count)=LoadTexture("Characters/Legs/Shading/Legs"+Dig$(count,10)+".png") 
  EndIf
 Next
End Function

;GET TEXTURE AFFIX
Function TextureAffix$(mask)
 affix$=""
 If mask>0 Then affix$=" ("+mask+")"
 Return affix$ 
End Function

;RESET TEXTURE RECORD
Function ResetTextures()
 ;costumes
 For count=1 To 100
  tHatAccess(count)=0
  tHairAccess(count)=0
  tFaceAccess(count)=0
  tBodyAccess(count)=0
  tArmAccess(count)=0
  tGloveAccess(count)=0
  tShortsAccess(count)=0
  tLegsAccess(count)=0
 Next
 ;racial shades
 For count=1 To 20
  tBodyShadeAccess(count)=0
  tArmShadeAccess(count)=0
  tLegShadeAccess(count)=0
 Next
End Function

;///////////////////////////////////////////////////////
;----------------------- WORLD -------------------------
;///////////////////////////////////////////////////////
.World
Global world
Global wGround#=1.6,wStage#=26.1
Global meetX#,meetZ#,meetA#
;arena variations
Global no_arenas=26,no_atmos=9,no_ropes=16
Global no_aprons=20,no_canvases=21
Global arenaPreset=1,arenaType=1
Global arenaLight,arenaAtmos=1
Global arenaAttendance=100,arenaCrowd=14
Dim arenaWall(3),arenaCeiling(3),arenaGround(3)
Global arenaApron=2,arenaCanvas=8
Global arenaPads=1,arenaRopes=10,arenaMatting=1
;blocks
Dim blockX1#(100)
Dim blockX2#(100)
Dim blockZ1#(100)
Dim blockZ2#(100)
Dim blockY1#(100)
Dim blockY2#(100)
Dim blockType(100) ;0=inactive,1=humans only, 2=include camera
;videos
Dim videoScreen(10)
Dim videoOldScreen(10)
;ropes
Dim rope(4)
Dim ropeSeq(4,100)
Dim ropeAnim(4)
Dim ropeAnimTim(4)
;crowd
Dim crowdSource#(200)
Dim crowdY#(200)
Dim crowdTY#(200)
;camera 
Global camListener,dummy
Global cam,camPivot
Global camType,camOption
Global camOldType,camTim
Global camFoc,camOldFoc
Global camX#,camY#=75,camZ#
Global camTX#,camTY#,camTZ#
Global camOldX#,camOldY#,camOldZ#
Global camPivX#,camPivY#=100,camPivZ#
Global camPivTX#,camPivTY#,camPivTZ#
Global camA#,camTA#,camAccel
Global camMouseX#,camMouseY#
;smooth co-ordination
Global speedX#,speedY#,speedZ#
;camera names
Dim camName$(20,10) ;0=type, 1-10=variation
n=0 : camName$(n,0)="Manual" ;: camName$(n,1)="(I, J, K, L, Y, H)"
n=1 : camName$(n,0)="Low Follow"
camName$(n,1)="(Close)" : camName$(n,2)="(Average)" : camName$(n,3)="(Far)"
n=2 : camName$(n,0)="Level Follow"
camName$(n,1)="(Close)" : camName$(n,2)="(Average)" : camName$(n,3)="(Far)"
n=3 : camName$(n,0)="Raised Follow"
camName$(n,1)="(Close)" : camName$(n,2)="(Average)" : camName$(n,3)="(Far)"
n=4 : camName$(n,0)="Bird's Eye View"
camName$(n,1)="(Close)" : camName$(n,2)="(Average)" : camName$(n,3)="(Far)"
n=5 : camName$(n,0)="Static"
camName$(n,1)="(North)" : camName$(n,2)="(North East)" : camName$(n,3)="(East)" : camName$(n,4)="(South East)"
camName$(n,5)="(South)" : camName$(n,6)="(South East)" : camName$(n,7)="(West)" : camName$(n,8)="(North West)"
camName$(n,9)="(Rafters)"
n=6 : camName$(n,0)="Fan's View"
camName$(n,1)="(North East)" : camName$(n,2)="(East)" : camName$(n,3)="(South East)"
camName$(n,4)="(South West)" : camName$(n,5)="(West)" : camName$(n,6)="(North West)"
n=7 : camName$(n,0)="Corner View"
camName$(n,1)="(North East)" : camName$(n,2)="(South East)" : camName$(n,3)="(South West)" : camName$(n,4)="(North West)"
n=8 : camName$(n,0)="First Person"
n=9 : camName$(n,0)="Opponent's View"
n=10 : camName$(n,0)="Head Shot"
n=11 : camName$(n,0)="Spontaneous"
n=12 : camName$(n,0)="Head Follow"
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
camShortcut(10)=11
;lighting
Dim light(10)
Global no_lights,lightPivot
Global lightR#,lightG#,lightB#
Global lightTR#,lightTG#,lightTB#
Global ambR#=100,ambG#=100,ambB#=100
Global ambTR#,ambTG#,ambTB#
Global atmosR#=100,atmosG#=100,atmosB#=100
Global atmosTR#,atmosTG#,atmosTB#

;////////////////////////////////////////////////////////
;--------------- PARTICLE EFFECTS -----------------------
;////////////////////////////////////////////////////////
.Particles
Global fader,fadeAlpha#,fadeTarget#
;particles
Global no_particles=500
Dim part(1000)
Dim partType(1000)
Dim partTexture(1000)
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