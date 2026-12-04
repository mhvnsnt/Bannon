;----------------------------------------------------------------------------------------
;WRESTLING MPIRE VALUES
;----------------------------------------------------------------------------------------

;CONSTANTS
.Options
Cls : Text 50,50,"Loading options..." : Flip
Global gamVersion
Global screen=1,oldScreen,destScreen
Const FPS=30
Global foc,oldfoc,charfoc,keytim,gotim,paused
Global filein,fileout,saver,loader
Dim pageFocs(5)
Dim pageFlickRange1(5)
Dim pageFlickRange2(5)
Global no_chars,chosen,needed,no_slots
;match state
Global no_plays,no_wrestlers,no_managers,no_refs=1,no_inters=1
Global no_matches=15,matchPreset=2,matchName$
Global matchChamps=1 ;0=ignore,1=acknowledge,2-4=crown new,5=hair,6=leave town
Global matchTim,matchEnter,matchState ;0=delay, 1=entrances, 2=promo, 3=playing, 4=over
Global matchSecs,matchMins,matchLastMin,matchTimeLim=15
Global matchBlastTim,matchBlasted,matchOfficial,matchQuit
Global matchPlayer,matchRef,matchMulti,matchInvader
Global matchWinner,matchRemaining,matchSurvivor,matchLeader,matchWinStyle
Global matchRules=1 ;0=hardcore, 1=in ring, 2=in ring strict
Global matchType=1 ;0=none, 1=first fall wins, 2=best of 3, 3=ironman, 4=last fall, 5=elimination
Global matchPins=1,matchSubs=1,matchKOs,matchInjs,matchOTT,matchBlood ;stipulations
Global matchTeams ;-1=sequential, 0=individuals, 1=teams, 2=tag teams
;options
Global optHealth=1,maxHealth,optTagControl=1,optHideElim=1
Global optManagers=1,optInters=1,optRef=1 ;(0=auto, 1=character)
Global optMeters=1,optAutoFoc=1,optLimbs=1
Global optCrowdMove,optCrowd=2 ;0=no cut-outs, 1=some, 2=all of one type, 3=full detail
Global optSubtitles=1,optBlood=1,optFX=1,optShadows=1
Global optDiff=5 ;0=Very Easy, 1=Easy, 2=Normal, 3=Hard, 4=Very Hard, 5=unfair
Global optVideo,optDetail=2 ;0=minimal, 1=normal, 2=go nuts!
Global currRes=2,optRes=2 ;0=320, 1=640, 2=800, 3=1028
Global optSpeed=1 ;0=slow,1=normal,2=spritely,3=fast,4=turbo!
Global optTired=10,optOldAge=38
Global optMoveSet ;0=normal, 1=reduced
;career
Global slot,game ;0=exhibition, 1=story
Global gamIncome,gamProfit,gamBalance
Global costLife,costTrain,costGimmick,costManager
Dim gamChar(4)
Dim gamRole(3) ;1=singles wrestler,2=tag wrestler,3=referee!
Dim gamBank(3)
Dim gamSalary(3)
Dim gamContract(3)
Dim gamClauseImage(3) ;0=no control whatsoever, 1=must pay for any changes, 2=all changes paid for
Dim gamClausePerform(3) ;0=losses & no shows go UNPAID, 1=half salary, 2=doesn't matter
Dim gamClauseHealth(3) ;0=no cover, 1=receive half salary, 2=receive full pay 
Dim gamClauseTrain(3) ;0=no assistance, 1=half price, 2=100% paid for
Dim gamGym(3) ;facility of training
Dim gamTraining(3) ;course of training
Dim gamWeek(3)
Dim gamMonth(3)
Dim gamYear(3)
Dim gamSchedule(3,48) ;-1=injured,0=nothing,1=TV,2=PPV,3=tribute,4=charity,5=interpromotional
Dim gamOpponent(3,48)
Dim gamMatch(3,48)
Dim gamAngle(3,48)
Dim gamResult(3,48) ;-2=none,-1=loss,0=tie,1=win
Dim gamNewContract(3) ;needed to offset new contracts
Dim gamMatches(3)
Dim gamWins(3)
Dim gamExperience(3,7)
Dim gamReigns(3,7) ;world reigns 1-6, 7 indicates a tag reign
;MEETING DESTINIES; 1=favourable ref, 2=took steroids, 3=lay down, 4=hustle, 5=advertise, 
;6=forced team, 7=forced injury, 8=power failure!, 9=took painkillers, 10=gang bang
Dim gamVariable(3)
;NEWS DESTINIES; 20=move ban, 21=item ban

;hall of fame
Global hiInductee
Dim Ranked(10),Rank(10)
Dim hiChar(10)
Dim hiName$(10)
Dim hiSuccess(10)
Dim hiExperience(10)
Dim hiWealth(10)
Dim hiDignity(10)
Dim hiTotal(10)
;training
Dim gymCost(5)
gymCost(1)=0
gymCost(2)=50
gymCost(3)=100
gymCost(4)=150
gymCost(5)=200
;entertainment
Global entHardcore,entHardTotal

;KEYS
Global optArcade,keyEscape=1,keyProceed=28
Global keyRun=44,keyPick=45,keySwitch=29
Global keyAttack=30,keyGrab=31,keyTaunt=57
Global buttRun=1,buttPick=2,buttSwitch=3
Global buttAttack=4,buttGrab=5,buttTaunt=6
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
Key$(42)="Left Shift" : Key$(43)="/" : Key$(44)="Z" : Key$(45)="X" : Key$(46)="C" : Key$(47)="V"
Key$(48)="B" : Key$(49)="N" : Key$(50)="M" : Key$(51)="," : Key$(52)="." : Key$(53)="/"
Key$(54)="Right Shift" : Key$(56)="Left Alt" : Key$(157)="Right Ctrl" : Key$(184)="Right Alt"
Key$(57)="Space" : Key$(200)="Cursor Up" : Key$(208)="Cursor Down" 
Key$(203)="Cursor Left" : Key$(205)="Cursor Right"

;ssssssssssssssss SOUNDS ssssssssssssssssssssssssssssssss
.Sfx
Cls : Text 50,50,"Loading sfx..." : Flip
;variables
Global chCrowd,crowdPitch#,crowdPitchT#
Global crowdVol#,crowdVolT#,crowdVolMin#,crowdVolMax#
Dim sCrowd(15)
Global sBell,sDQ,sRopeBreak,sBuzzer
Global sStep1,sStep2,sImpact,sShuffle
Global sSwing,sRopes,sBleed,sFall
Global sFire,sBurn,sBlaze,sCamera
Global sDud,sExplode,sShock
Global sKiss,sCough,sCash,sNoNo
Dim sPain(5)
Dim sHit(5)
Dim sCount(3)
Global sWood,sMetal,sTrash,sMessy
Global sBrick,sElectric,sGlass
Global sWoodImpact,sCaneImpact,sMetalImpact
Global sMicImpact,sSwordImpact,sHammerImpact
Global sLaserImpact,sBottleImpact,sBellImpact
Global sImpact1,sImpact2,sImpact3,sImpact4
;music
Global no_themes=43
Dim sTheme(no_themes)
Global chTheme,chThemeVol#
;LOAD FUNCTION
Function LoadSounds()
 Loader("Please Wait","Loading sound...")
 sBell=LoadSound("sfx/bell.wav")
 sBuzzer=LoadSound("sfx/buzzer.wav")
 sCamera=LoadSound("sfx/camera.wav") 
 sNoNo=LoadSound("sfx/nono.wav")
 sCash=LoadSound("sfx/cash.wav")
 sDQ=LoadSound("sfx/DQ.wav")
 sRopeBreak=LoadSound("sfx/ropebreak.wav")
 sStep1=LoadSound("sfx/step01.wav")
 sStep2=LoadSound("sfx/step02.wav")
 sImpact=LoadSound("sfx/impact.wav")
 sShuffle=LoadSound("sfx/shuffle.wav")
 sSwing=LoadSound("sfx/swing.wav")
 sRopes=LoadSound("sfx/ropes.wav")
 sBleed=LoadSound("sfx/bleed.wav")
 sFall=LoadSound("sfx/fall.wav")
 sFire=LoadSound("sfx/fire_loop.wav")
 sBurn=LoadSound("sfx/fire_ignite.wav")
 sBlaze=LoadSound("sfx/fire_blaze.wav")
 sDud=LoadSound("sfx/fire_dud.wav")
 sExplode=LoadSound("sfx/explode.wav")
 sShock=LoadSound("sfx/electricity.wav")
 sKiss=LoadSound("sfx/kiss.wav")
 sCough=LoadSound("sfx/cough.wav")
 sPain(1)=LoadSound("sfx/pain1.wav")
 sPain(2)=LoadSound("sfx/pain2.wav")
 sPain(3)=LoadSound("sfx/pain3.wav")
 sPain(4)=LoadSound("sfx/pain4.wav")
 sPain(5)=LoadSound("sfx/pain5.wav")
 sHit(1)=LoadSound("sfx/hit1.wav")
 sHit(2)=LoadSound("sfx/hit2.wav")
 sHit(3)=LoadSound("sfx/hit3.wav")
 sHit(4)=LoadSound("sfx/hit4.wav")
 sHit(5)=LoadSound("sfx/hit5.wav")
 ;ref count
 sCount(1)=LoadSound("sfx/count1.wav")
 sCount(2)=LoadSound("sfx/count2.wav")
 sCount(3)=LoadSound("sfx/count3.wav")
 ;crowd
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
 sCrowd(12)=LoadSound("sfx/crowd_bored.wav")
 sCrowd(13)=LoadSound("sfx/crowd_fight.wav")
 sCrowd(14)=LoadSound("sfx/crowd_stir.wav")
 ;items/weapons
 sWood=LoadSound("sfx/smash_wood.wav")
 sMetal=LoadSound("sfx/smash_metal.wav")
 sTrash=LoadSound("sfx/smash_trash.wav")
 sMessy=LoadSound("sfx/smash_messy.wav")
 sBrick=LoadSound("sfx/smash_wall.wav")
 sElectric=LoadSound("sfx/smash_tv.wav")
 sGlass=LoadSound("sfx/smash_glass.wav")
 sWoodImpact=LoadSound("sfx/impact_wood.wav")
 sCaneImpact=LoadSound("sfx/impact_cane.wav")
 sMetalImpact=LoadSound("sfx/impact_metal.wav")
 sMicImpact=LoadSound("sfx/impact_mic.wav")
 sSwordImpact=LoadSound("sfx/impact_sword.wav")
 sHammerImpact=LoadSound("sfx/impact_hammer.wav")
 sLaserImpact=LoadSound("sfx/impact_laser.wav")
 sBottleImpact=LoadSound("sfx/impact_bottle.wav")
 sBellImpact=LoadSound("sfx/impact_bell.wav")
 sImpact1=LoadSound("sfx/impact_generic1.wav")
 sImpact2=LoadSound("sfx/impact_generic2.wav")
 sImpact3=LoadSound("sfx/impact_generic3.wav")
 sImpact4=LoadSound("sfx/impact_generic4.wav")
 ;MUSIC
 Loader("Please Wait","Loading music...")
 sTheme(1)=sSong
 For count=0 To no_themes
  If count<10 Then affix$="0" Else affix$=""
  If count<>1 Then sTheme(count)=LoadSound("music/theme"+affix$+""+count+".wav")
 Next
End Function

;////////////////////////////// PROMOS //////////////////////////////
.Promos
Cls : Text 50,50,"Loading promos..." : Flip
Global matchPromo,promoTim,promoCam,speaker
Dim actor(3)
Dim promoReact(10)
;DATA
Global no_promos=46
Dim promoTitle$(no_promos)
Dim promoDesc$(no_promos)
Dim promoDuration(no_promos)
Dim promoActor(no_promos,3) ;-1=ref,0=none,1=next from team one,2=next from team two
Dim promoLocked(no_promos)
promoTitle$(0)="None"
;//////////////////////
promoTitle$(1)="Mind Your Own Business"
promoDesc$(1)="Wrestler[2] scolds Wrestler[1] for interfering in a match..."
promoDuration(1)=1110
promoActor(1,1)=1 : promoActor(1,2)=2 : promoActor(1,3)=0
promoTitle$(2)="Enjoy The Interference?"
promoDesc$(2)="Wrestler[2] follows up after interfering with Wrestler[1]..."
promoDuration(2)=1110
promoActor(2,1)=1 : promoActor(2,2)=2 : promoActor(2,3)=0
promoTitle$(3)="New Team On The Block"
promoDesc$(3)="Team[2] mock newcomers Team[1]..."
promoDuration(3)=1110
promoActor(3,1)=2 : promoActor(3,2)=1 : promoActor(3,3)=1
promoTitle$(4)="First Day At School"
promoDesc$(4)="Referee introduces Wrestler[1] to the world of wrestling..."
promoDuration(4)=1385
promoActor(4,1)=1 : promoActor(4,2)=-1 : promoActor(4,3)=0
promoTitle$(5)="Hostile Welcome"
promoDesc$(5)="Wrestler[2] takes exception to Wrestler[1]'s arrival..."
promoDuration(5)=1010
promoActor(5,1)=1 : promoActor(5,2)=2 : promoActor(5,3)=0
promoTitle$(6)="Friendly Welcome"
promoDesc$(6)="Wrestler[2] welcomes Wrestler[1] to the company..."
promoDuration(6)=1060
promoActor(6,1)=1 : promoActor(6,2)=2 : promoActor(6,3)=0
promoTitle$(7)="Get Outta Here!"
promoDesc$(7)="Wrestler[2] accuses Wrestler[1] of ruining the company..."
promoDuration(7)=1660
promoActor(7,1)=1 : promoActor(7,2)=2 : promoActor(7,3)=0
promoTitle$(8)="Insult Costume"
promoDesc$(8)="Wrestler[2] insults Wrestler[1]'s costume..."
promoDuration(8)=1110
promoActor(8,1)=1 : promoActor(8,2)=2 : promoActor(8,3)=0
promoTitle$(9)="Insult Name"
promoDesc$(9)="Wrestler[2] insults Wrestler[1]'s name..."
promoDuration(9)=1110
promoActor(9,1)=1 : promoActor(9,2)=2 : promoActor(9,3)=0
promoTitle$(10)="God Bless The Dead"
promoDesc$(10)="Wrestler[1] pays tribute to a recent fatality..."
promoDuration(10)=1110
promoActor(10,1)=1 : promoActor(10,2)=0 : promoActor(10,3)=0
promoTitle$(11)="Charity Appeal"
promoDesc$(11)="Wrestler[1] and Wrestler[2] appeal for donations..."
promoDuration(11)=1385
promoActor(11,1)=1 : promoActor(11,2)=2 : promoActor(11,3)=0
promoTitle$(12)="Inter-Promotional Intro"
promoDesc$(12)="Referee[1] introduces a match between opposing federations..."
promoDuration(12)=1385
promoActor(12,1)=0 : promoActor(12,2)=0 : promoActor(12,3)=-1
promoTitle$(13)="Farewell Speech"
promoDesc$(13)="Wrestler[1] says goodbye to the fans..."
promoDuration(13)=1935
promoActor(13,1)=1 : promoActor(13,2)=0 : promoActor(13,3)=0
promoTitle$(14)="Third Rate Referee"
promoDesc$(14)="Wrestler[2] accuses Wrestler[1] of bad refereeing..."
promoDuration(14)=1110
promoActor(14,1)=1 : promoActor(14,2)=2 : promoActor(14,3)=0
promoTitle$(15)="Corrupt Referee"
promoDesc$(15)="Referee[1] vows to screw Wrestler[1]..."
promoDuration(15)=1385
promoActor(15,1)=1 : promoActor(15,2)=-1 : promoActor(15,3)=0
promoTitle$(16)="Match Summary"
promoDesc$(16)="Referee[1] summarizes the rules of the match..."
promoDuration(16)=1865
promoActor(16,1)=0 : promoActor(16,2)=0 : promoActor(16,3)=-1
promoTitle$(17)="World Title Threat"
promoDesc$(17)="Wrestler[2] vows to win Wrestler[1]'s title..."
promoDuration(17)=1110
promoActor(17,1)=1 : promoActor(17,2)=2 : promoActor(17,3)=-1
promoTitle$(18)="Inter Title Threat"
promoDesc$(18)="Wrestler[2] vows to win Wrestler[1]'s title..."
promoDuration(18)=1110
promoActor(18,1)=1 : promoActor(18,2)=2 : promoActor(18,3)=-1
promoTitle$(19)="Tag Title Threat"
promoDesc$(19)="Team[2] vow to steal Team[1]'s titles..."
promoDuration(19)=1110
promoActor(19,1)=1 : promoActor(19,2)=2 : promoActor(19,3)=2
promoTitle$(20)="World Title Boast"
promoDesc$(20)="Wrestler[2] vows to retain the World title..."
promoDuration(20)=1110
promoActor(20,1)=1 : promoActor(20,2)=2 : promoActor(20,3)=0
promoTitle$(21)="Inter Title Boast"
promoDesc$(21)="Wrestler[2] vows to retain the Inter title..."
promoDuration(21)=1110
promoActor(21,1)=1 : promoActor(21,2)=2 : promoActor(21,3)=0
promoTitle$(22)="Tag Title Boast"
promoDesc$(22)="Team[2] vow to retain the Tag titles..."
promoDuration(22)=1110
promoActor(22,1)=1 : promoActor(22,2)=2 : promoActor(22,3)=2
promoTitle$(23)="Friendly Competition"
promoDesc$(23)="Wrestler[1] and Wrestler[2] feel awkward about fighting..."
promoDuration(23)=1385
promoActor(23,1)=1 : promoActor(23,2)=2 : promoActor(23,3)=0
promoTitle$(24)="The Avenger"
promoDesc$(24)="Wrestler[2] scolds Wrestler[1] for attacking his friend..."
promoDuration(24)=1110
promoActor(24,1)=1 : promoActor(24,2)=2 : promoActor(24,3)=0
promoTitle$(25)="Face Turn"
promoDesc$(25)="Wrestler[1] pledges to change his ways..."
promoDuration(25)=1110
promoActor(25,1)=1 : promoActor(25,2)=2 : promoActor(25,3)=0
promoTitle$(26)="Heel Turn"
promoDesc$(26)="Wrestler[1] turns his back on the fans..."
promoDuration(26)=1110
promoActor(26,1)=1 : promoActor(26,2)=2 : promoActor(26,3)=0
promoTitle$(27)="Injury Return"
promoDesc$(27)="Wrestler[1] is excited to return to action..."
promoDuration(27)=1110
promoActor(27,1)=1 : promoActor(27,2)=2 : promoActor(27,3)=0
promoTitle$(28)="Guest Referee"
promoDesc$(28)="Referee[1] vows that justice will be served..."
promoDuration(28)=1110
promoActor(28,1)=-1 : promoActor(28,2)=0 : promoActor(28,3)=0
promoTitle$(29)="Advertising Campaign"
promoDesc$(29)="Wrestler[1] abuses his position to advertise beer..."
promoDuration(29)=1110
promoActor(29,1)=1 : promoActor(29,2)=2 : promoActor(29,3)=0
promoTitle$(30)="Wedding Ceremony"
promoDesc$(30)="Referee[1] joins Wrestler[1] and Wrestler[2] in marriage..."
promoDuration(30)=1510
promoActor(30,1)=1 : promoActor(30,2)=2 : promoActor(30,3)=-1
promoTitle$(31)="The Odd Couple"
promoDesc$(31)="Wrestler[2] complains about being paired with Wrestler[1]..."
promoDuration(31)=1110
promoActor(31,1)=1 : promoActor(31,2)=1 : promoActor(31,3)=2
promoTitle$(32)="Guest Speaker"
promoDesc$(32)="Wrestler[2] teaches a group of students..."
promoDuration(32)=1110
promoActor(32,1)=2 : promoActor(32,2)=0 : promoActor(32,3)=0
promoTitle$(33)="World Contendership"
promoDesc$(33)="The World champion referees a match to find the #1 contender..."
promoDuration(33)=1110
promoActor(33,1)=0 : promoActor(33,2)=0 : promoActor(33,3)=-1
promoTitle$(34)="Play By The Rules"
promoDesc$(34)="Wrestler[2] accuses Wrestler[1] of being too hardcore..."
promoDuration(34)=1110
promoActor(34,1)=1 : promoActor(34,2)=2 : promoActor(34,3)=0
promoTitle$(35)="Hardcore Heaven"
promoDesc$(35)="Wrestler[2] accuses Wrestler[1] of being too technical..."
promoDuration(35)=1110
promoActor(35,1)=1 : promoActor(35,2)=2 : promoActor(35,3)=0
promoTitle$(36)="Hell in a Cell"
promoDesc$(36)="Wrestler[2] enjoys the Steel Cage stipulation..."
promoDuration(36)=1110
promoActor(36,1)=1 : promoActor(36,2)=2 : promoActor(36,3)=0
promoTitle$(37)="Insult Talent"
promoDesc$(37)="Wrestler[2] makes fun of Wrestler[1]'s career..."
promoDuration(37)=1110
promoActor(37,1)=1 : promoActor(37,2)=2 : promoActor(37,3)=0
promoTitle$(38)="Insult Moves"
promoDesc$(38)="Wrestler[2] belittles Wrestler[1]'s finisher..."
promoDuration(38)=1110
promoActor(38,1)=1 : promoActor(38,2)=2 : promoActor(38,3)=0
promoTitle$(39)="2nd Time Lucky"
promoDesc$(39)="Wrestler[2] claims Wrestler[1] was lucky to win last time..."
promoDuration(39)=1110
promoActor(39,1)=1 : promoActor(39,2)=2 : promoActor(39,3)=0
promoTitle$(40)="Under New Management"
promoDesc$(40)="Wrestler[1] introduces his new manager to the world..."
promoDuration(40)=1110
promoActor(40,1)=1 : promoActor(40,2)=2 : promoActor(40,3)=0
promoTitle$(41)="Inter Contendership"
promoDesc$(41)="The Inter champion referees a match to find the #1 contender..."
promoDuration(41)=1110
promoActor(41,1)=0 : promoActor(41,2)=0 : promoActor(41,3)=-1
promoTitle$(42)="Good Riddence!"
promoDesc$(42)="Wrestler[1] could care less about losing his job..."
promoDuration(42)=1385
promoActor(42,1)=1 : promoActor(42,2)=0 : promoActor(42,3)=0
promoTitle$(43)="Friend Theft Auto"
promoDesc$(43)="Wrestler[2] accuses Wrestler[1] of stealing his friend..."
promoDuration(43)=1110
promoActor(43,1)=1 : promoActor(43,2)=2 : promoActor(43,3)=0
promoTitle$(44)="Three's A Crowd"
promoDesc$(44)="Wrestler[2] scolds Wrestler[1] for finding a new friend..."
promoDuration(44)=1110
promoActor(44,1)=1 : promoActor(44,2)=2 : promoActor(44,3)=0
promoTitle$(45)="Paper Champion"
promoDesc$(45)="Wrestler[2] feels he's not a respected champion..."
promoDuration(45)=1110
promoActor(45,1)=1 : promoActor(45,2)=2 : promoActor(45,3)=0
promoTitle$(46)="Caretaker Champion"
promoDesc$(46)="Wrestler[2] accuses Wrestler[1] of being a lucky champion..."
promoDuration(46)=1385
promoActor(46,1)=1 : promoActor(46,2)=2 : promoActor(46,3)=0

;/////////////////////////// FEDERATIONS ///////////////////////////////////
.Federations
Cls : Text 50,50,"Loading feds..." : Flip
Global oldChampWorld,oldChampInter,oldChampTag1,oldChampTag2
Global fed=1,no_feds=9,charLimit=210,fedLeader,fedOldLeader
Dim charFed(charLimit)
Dim fedName$(9)
Dim fedShort$(9)
Dim fedPop(9)
Dim fedRep(9)
Dim fedOldPop(9)
Dim fedOldRep(9)
Dim fedBank(9)
Dim fedRoster(9,56)
Dim fedSize(9)
Dim fedBooker(9)
Dim fedChampWorld(9)
Dim fedChampInter(9)
Dim fedChampTag1(9)
Dim fedChampTag2(9)
Dim fedUnlocked(9)
;negotiations
Global negStage,negVerdict,negTim,negTopic,negSetting
Global negPayOff,negSalary,negContract,negWorth,negChances
Global negClauseImage,negClausePerform,negClauseHealth,negClauseTrain
;events
Global no_events,eVariable
Dim eEvent(100)
Dim eChar(100)
Dim eFoc(100)

;pppppppppppppppppp PLAYER ARRAYS ppppppppppppppppppppppppp
.Player
Cls : Text 50,50,"Loading player data..." : Flip
Global playLim=30
Dim p(playLim)
Dim pChar(playLim)
Dim pTeam(playLim)
Dim pJob(playLim) ;0=fighter,1=host,2=intruder,3=manager
Dim pX#(playLim)
Dim pY#(playLim)
Dim pZ#(playLim)
Dim pOldX#(playLim)
Dim pOldY#(playLim)
Dim pOldZ#(playLim)
Dim pFoc(playLim)
Dim pFocTim(playLim)
Dim pYA#(playLim)
Dim pTA#(playLim)
Dim pOldA#(playLim)
Dim pReady(playLim)
Dim pState(playLim)
Dim pOldState(playLim)
Dim pFoc(playLim)
Dim pFriction(playLim)
Dim pStepTim(playLim)
Dim pRunUp(playLim)
Dim pMomentum(playLim)
Dim pElevator#(playLim)
Dim pEleTarget#(playLim)
Dim pHealth(playLim)
Dim pHP(playLim)
Dim pDT(playLim)
Dim pDazeTim(playLim)
Dim pGrappling(playLim)
Dim pGrappler(playLim)
Dim pStretched(playLim)
Dim pCarrying(playLim)
Dim pHolding(playLim)
Dim pBloody(playLim)
Dim pScarred(playLim,18)
Dim pInjured(playLim)
Dim pStatue(playLim)
Dim pBurning(playLim)
Dim pFireChannel(playLim)
Dim pSting(playLim)
Dim pManager(playLim)
Dim pManaging(playLim)
;promos
Dim pExpression(playLim)
Dim pSpeaking(playLim)
Dim pSpeak(playLim)
;atts
Dim pWeapon(playLim)
Dim pCostume(playLim)
Dim pName$(playLim)
Dim pPop(playLim)
Dim pStr(playLim)
Dim pSkl(playLim)
Dim pAgl(playLim)
Dim pStam(playLim)
Dim pTough(playLim)
Dim pRep(playLim)
Dim pHeel(playLim)
Dim pHeat(playLim)
Dim pSpecial(playLim)
Dim pSpeed#(playLim)
Dim pDefSpeed#(playLim)
;sprites
Dim pSprite(playLim)
Dim pSpriteX#(playLim)
Dim pSpriteY#(playLim)
Dim pSpriteZ#(playLim)
Dim pShadow(playLim)
;matchstate
Dim pRefVerdict(playLim)
Dim pRefVictim(playLim)
Dim pRefPissed(playLim)
Dim pRefTim(playLim)
Dim pCountSpeed(playLim)
Dim pCount(playLim)
Dim pPinning(playLim)
Dim pPinner(playLim)
Dim pPinStyle(playLim)
Dim pChecked(playLim)
Dim pExamined(playLim)
Dim pTouched(playLim)
Dim pEliminated(playLim)
Dim pFalls(playLim)
;team issues
Dim tmRemaining(playLim)
Dim tmFalls(playLim)
Dim tmLegal(playLim)
;AI
Dim pTemp(playLim) ;a personal temporary value
Dim pOutTim(playLim)
Dim pChaosTim(playLim)
Dim pAppeared(playLim)
Dim pIntensity(playLim)
Dim pSatisfied(playLim)
Dim pAtt(playLim)
Dim pAttRange(playLim)
Dim pTX#(playLim)
Dim pTY#(playLim)
Dim pTZ#(playLim)
Dim cUpTim(playLim)
Dim cDownTim(playLim)
Dim cLeftTim(playLim)
Dim cRightTim(playLim)
Dim cRunTim(playLim)
Dim pNowhere(playLim)
Dim pRouteX#(playLim)
Dim pRouteZ#(playLim)
Dim pRouteSatisfied(playLim)
Dim pCheckPoint(playLim)
Dim pTempX#(playLim)
Dim pTempZ#(playLim)
Dim pItemFoc(playLim)
;translation
Dim pProjection(playLim)
Dim pProjected(playLim)
Dim pProjX#(playLim)
Dim pProjY#(playLim)
Dim pProjZ#(playLim)
Dim pOldProjX#(playLim)
Dim pOldProjZ#(playLim)
Dim pExcusedWorld(playLim)
Dim pExcusedEdge(playLim)
Dim pExcusedPlays(playLim)
Dim pExcusedItems(playLim)
;flying
Dim pFaller#(playLim)
Dim pFallA#(playLim)
Dim pFlyer#(playLim)
Dim pPerch(playLim)
Dim pOldPerch(playLim)
Dim pPerchX#(playLim)
Dim pPerchY#(playLim)
Dim pPerchZ#(playLim)
Dim pGround#(playLim)
;animation
Dim pAnim(playLim)
Dim pOldAnim(playLim)
Dim pAnimTim(playLim)
Dim pSpeeder#(playLim)
Dim Seq(320)
;controllers
Dim pControl(playLim)
Dim cUp(playLim)
Dim cDown(playLim)
Dim cLeft(playLim)
Dim cRight(playLim)
Dim cRun(playLim)
Dim cSwitch(playLim)
Dim cAttack(playLim)
Dim cGrab(playLim)
Dim cPick(playLim)
Dim cTaunt(playLim)

;//////// HEALTH DISPLAY SKELETON ////////////////
Dim healthPosX(30),healthPosY(30)
;TEAM ONE SLOTS (1-15)
x=300 : y=60
;row 1
healthPosX(1)=x : healthPosY(1)=y
healthPosX(2)=x-110 : healthPosY(2)=y
healthPosX(3)=x-220 : healthPosY(3)=y
;row 2
healthPosX(4)=x-165 : healthPosY(4)=y+60
healthPosX(5)=x-55 : healthPosY(5)=y+60
;row 3
healthPosX(6)=x-220 : healthPosY(6)=y+120
healthPosX(7)=x-110 : healthPosY(7)=y+120
healthPosX(8)=x : healthPosY(8)=y+120
;row 4
healthPosX(9)=x-165 : healthPosY(9)=y+180
healthPosX(10)=x-55 : healthPosY(10)=y+180
;row 5
healthPosX(11)=x-220 : healthPosY(11)=y+240
healthPosX(12)=x-110 : healthPosY(12)=y+240
healthPosX(13)=x : healthPosY(13)=y+240
;row 6
healthPosX(14)=x-165 : healthPosY(14)=y+320
healthPosX(15)=x-55 : healthPosY(15)=y+320
;TEAM TWO SLOTS (16-30)
x=500 : y=60
;row 1
healthPosX(16)=x : healthPosY(16)=y
healthPosX(17)=x+110 : healthPosY(17)=y
healthPosX(18)=x+220 : healthPosY(18)=y
;row 2
healthPosX(19)=x+165 : healthPosY(19)=y+60
healthPosX(20)=x+55 : healthPosY(20)=y+60
;row 3
healthPosX(21)=x+220 : healthPosY(21)=y+120
healthPosX(22)=x+110 : healthPosY(22)=y+120
healthPosX(23)=x : healthPosY(23)=y+120
;row 4
healthPosX(24)=x+165 : healthPosY(24)=y+180
healthPosX(25)=x+55 : healthPosY(25)=y+180
;row 5
healthPosX(26)=x+220 : healthPosY(26)=y+240
healthPosX(27)=x+110 : healthPosY(27)=y+240
healthPosX(28)=x : healthPosY(28)=y+240
;row 6
healthPosX(29)=x+165 : healthPosY(29)=y+320
healthPosX(30)=x+55 : healthPosY(30)=y+320

;ccccccccccccccccccc CREATION cccccccccccccccccccccccccccc
.Characters
Cls : Text 50,50,"Loading character data..." : Flip
Global no_models=10,no_hstyles=26,no_hats=7,no_specs=5
Global no_disabilities=8,no_lights=9
Global manipR,manipG,manipB
Global page,warning$,warnX,warnY
Global blockData,blockImage,blockMoves,blockStats
;character data
Dim pLimb(playLim,40)
Dim pLimbIntact(playLim,18)
Dim charPhoto(charLimit)
Dim charSelected(charLimit)
Dim charEvent(charLimit)
Dim charRanked(charLimit)
;status
Dim charHealth(charLimit)
Dim charInjured(charLimit)
Dim charOldInjured(charLimit)
;ATTRIBUTES
Dim charName$(charLimit)
Dim charAge(charLimit)
Dim charHeight(charLimit)
Dim charPop(charLimit)
Dim charStr(charLimit)
Dim charSkl(charLimit)
Dim charAgl(charLimit)
Dim charStam(charLimit)
Dim charTough(charLimit)
Dim charRep(charLimit)
Dim charHeel(charLimit)
Dim charFriend(charLimit)
Dim charEnemy(charLimit)
Dim charManager(charLimit)
Dim charTheme(charLimit)
Dim charThemePitch(charLimit)
Dim charLight(charLimit)
Dim charWeapon(charLimit)
;COSTUMES
Dim charModel(charLimit,3)
Dim charDisability(charLimit)
Dim charHairStyle(charLimit,3)
Dim charHat(charLimit,3)
Dim charHatR(charLimit,3)
Dim charHatG(charLimit,3)
Dim charHatB(charLimit,3)
Dim charSpecs(charLimit,3)
Dim charSpecsR(charLimit,3)
Dim charSpecsG(charLimit,3)
Dim charSpecsB(charLimit,3)
;textures
Dim charHair(charLimit,3)
Dim charHairR(charLimit,3)
Dim charHairG(charLimit,3)
Dim charHairB(charLimit,3)
Dim charFace(charLimit,3)
Dim charFaceR(charLimit,3)
Dim charFaceG(charLimit,3)
Dim charFaceB(charLimit,3)
Dim charBody(charLimit,3)
Dim charBodyR(charLimit,3)
Dim charBodyG(charLimit,3)
Dim charBodyB(charLimit,3)
Dim charArms(charLimit,3)
Dim charArmsR(charLimit,3)
Dim charArmsG(charLimit,3)
Dim charArmsB(charLimit,3)
Dim charLegs(charLimit,3)
Dim charLegsR(charLimit,3)
Dim charLegsG(charLimit,3)
Dim charLegsB(charLimit,3)
;STYLE
Dim charPunch(charLimit)
Dim charKick(charLimit)
Dim charBigAttack(charLimit)
Dim charRunAttack(charLimit)
Dim charFlyAttack(charLimit)
Dim charStomp(charLimit)
Dim charCrush(charLimit)
Dim charRunCrush(charLimit)
Dim charFlyCrush(charLimit)
Dim charStance(charLimit)
Dim charWalk(charLimit)
Dim charTaunt(charLimit)
Dim charTauntX(charLimit)
;moves
Dim charHeadSubA(charLimit)
Dim charHeadSubB(charLimit)
Dim charLegSubA(charLimit)
Dim charLegSubB(charLimit)
Dim charMovA(charLimit)
Dim charMovAUp(charLimit)
Dim charMovADown(charLimit)
Dim charMovASide(charLimit)
Dim charMovB(charLimit)
Dim charMovBUp(charLimit)
Dim charMovBDown(charLimit)
Dim charMovBSide(charLimit)
Dim charMovC(charLimit)
Dim charMovCUp(charLimit)
Dim charMovCDown(charLimit)
Dim charMovCSide(charLimit)
Dim charMovWhip(charLimit)
Dim charMovX(charLimit)
;OLD/NEW VALUES
Dim charOldPop(charLimit)
Dim charOldStr(charLimit)
Dim charOldSkl(charLimit)
Dim charOldAgl(charLimit)
Dim charOldStam(charLimit)
Dim charOldTough(charLimit)
Dim charOldRep(charLimit)
Dim charNewHealth(charLimit)
Dim charNewPop(charLimit)
Dim charNewStr(charLimit)
Dim charNewSkl(charLimit)
Dim charNewAgl(charLimit)
Dim charNewStam(charLimit)
Dim charNewTough(charLimit)
Dim charNewRep(charLimit)
;old costume
Dim charOldTheme(charLimit)
Dim charOldLight(charLimit)
Dim charOldWeapon(charLimit)
Dim charOldModel(charLimit,3)
Dim charOldHairStyle(charLimit,3)
Dim charOldHat(charLimit,3)
Dim charOldSpecs(charLimit,3)
Dim charOldHair(charLimit,3)
Dim charOldFace(charLimit,3)
Dim charOldBody(charLimit,3)
Dim charOldArms(charLimit,3)
Dim charOldLegs(charLimit,3)
;COUNT COSTUME PARTS
;count hair textures
Global no_hairs=0
folder=ReadDir(CurrentDir$()+"Costumes/Hair/")
 Repeat
  file$=NextFile$(folder)
  namer$=Upper$(Left$(file$,4))
  If FileType(CurrentDir$()+"Costumes/Hair/"+file$)=1 And namer$="HAIR" Then no_hairs=no_hairs+1
 Until file$=""
CloseDir(folder)
;count face textures
Global no_faces=0
folder=ReadDir(CurrentDir$()+"Costumes/Faces/")
 Repeat
  file$=NextFile$(folder)
  namer$=Upper$(Left$(file$,4))
  If FileType(CurrentDir$()+"Costumes/Faces/"+file$)=1 And namer$="FACE" Then no_faces=no_faces+1
 Until file$=""
CloseDir(folder)
;count body textures
Global no_bodies=0
folder=ReadDir(CurrentDir$()+"Costumes/Bodies/")
 Repeat
  file$=NextFile$(folder)
  namer$=Upper$(Left$(file$,4))
  If FileType(CurrentDir$()+"Costumes/Bodies/"+file$)=1 And namer$="BODY" Then no_bodies=no_bodies+1
 Until file$=""
CloseDir(folder)
;count arm textures
Global no_arms=0
folder=ReadDir(CurrentDir$()+"Costumes/Arms/")
 Repeat
  file$=NextFile$(folder)
  namer$=Upper$(Left$(file$,3))
  If FileType(CurrentDir$()+"Costumes/Arms/"+file$)=1 And namer$="ARM" Then no_arms=no_arms+1
 Until file$=""
CloseDir(folder)
;count leg textures
Global no_legs=0
folder=ReadDir(CurrentDir$()+"Costumes/Legs/")
 Repeat
  file$=NextFile$(folder)
  namer$=Upper$(Left$(file$,4))
  If FileType(CurrentDir$()+"Costumes/Legs/"+file$)=1 And namer$="LEGS" Then no_legs=no_legs+1
 Until file$=""
CloseDir(folder)

;--------------- MOVES --------------------------
.Moves
Cls : Text 50,50,"Loading move data..." : Flip
;grappling moves
Global no_moves=65
Dim movAnim(no_moves)
Dim movName$(no_moves)
movAnim(0)=0 : movName$(0)="None"
movAnim(1)=10 : movName$(1)="Upper Attack"
movAnim(2)=11 : movName$(2)="Lower Attack"
movAnim(3)=13 : movName$(3)="Running Attack"
movAnim(4)=14 : movName$(4)="Big Attack"
movAnim(5)=120 : movName$(5)="Throw"
movAnim(6)=121 : movName$(6)="Powerbomb*"
movAnim(7)=122 : movName$(7)="Spear"
movAnim(8)=123 : movName$(8)="Headlock Punch"
movAnim(9)=125 : movName$(9)="Body Slam"
movAnim(10)=124 : movName$(10)="Press Slam*"
movAnim(11)=126 : movName$(11)="Back Body Drop"
movAnim(12)=127 : movName$(12)="Push"
movAnim(13)=128 : movName$(13)="Headbutt"
movAnim(14)=129 : movName$(14)="Groin Kick"
movAnim(15)=130 : movName$(15)="Snapmare"
movAnim(16)=131 : movName$(16)="Belly-to-Belly Slam"
movAnim(17)=133 : movName$(17)="Belly-to-Belly Suplex"
movAnim(18)=132 : movName$(18)="Stunner*"
movAnim(19)=134 : movName$(19)="DDT"
movAnim(20)=135 : movName$(20)="Hurricanranna*"
movAnim(21)=136 : movName$(21)="Backbreaker"
movAnim(22)=137 : movName$(22)="Powerslam"
movAnim(23)=138 : movName$(23)="MDKO*"
movAnim(24)=139 : movName$(24)="Throat Toss"
movAnim(25)=140 : movName$(25)="Big Chokeslam*"
movAnim(26)=141 : movName$(26)="Shallow Chokeslam"
movAnim(27)=142 : movName$(27)="Leg Trip"
movAnim(28)=143 : movName$(28)="Slingshot"
movAnim(29)=144 : movName$(29)="Side Slam"
movAnim(30)=145 : movName$(30)="Bulldog"
movAnim(31)=146 : movName$(31)="Kiss of Death"
movAnim(32)=149 : movName$(32)="Snap Suplex"
movAnim(33)=148 : movName$(33)="Regular Suplex"
movAnim(34)=147 : movName$(34)="Stalling Suplex"
movAnim(35)=152 : movName$(35)="Reverse Suplex"
movAnim(36)=151 : movName$(36)="Brainbuster"
movAnim(37)=150 : movName$(37)="Stalling Brainbuster"
movAnim(38)=153 : movName$(38)="Samoan Suplex*"
movAnim(39)=154 : movName$(39)="Underhook Buster*"
movAnim(40)=156 : movName$(40)="Piledriver"
movAnim(41)=155 : movName$(41)="Jumping Piledriver"
movAnim(42)=157 : movName$(42)="German Suplex"
movAnim(43)=158 : movName$(43)="Back Suplex"
movAnim(44)=159 : movName$(44)="Gorilla Press Slam*"
movAnim(45)=160 : movName$(45)="Samoan Drop"
movAnim(46)=161 : movName$(46)="Death Valley Driver"
movAnim(47)=162 : movName$(47)="Atomic Drop"
movAnim(48)=163 : movName$(48)="Spinebuster"
movAnim(49)=164 : movName$(49)="Invert Atomic Drop"
movAnim(50)=165 : movName$(50)="Tombstone*"
movAnim(51)=166 : movName$(51)="Shoulder Slam"
movAnim(52)=167 : movName$(52)="Shoulder Breaker"
movAnim(53)=168 : movName$(53)="Headlock Takedown"
movAnim(54)=170 : movName$(54)="Neckbreaker"
movAnim(55)=169 : movName$(55)="Swing Neckbreaker"
movAnim(56)=171 : movName$(56)="Russian Legsweep"
movAnim(57)=172 : movName$(57)="Sitting Powerbomb"
movAnim(58)=173 : movName$(58)="Jumping DDT"
movAnim(59)=174 : movName$(59)="Rolling DDT"
movAnim(60)=175 : movName$(60)="Reverse DDT"
movAnim(61)=176 : movName$(61)="Head Scissors"
movAnim(62)=177 : movName$(62)="Jackhammer*"
movAnim(63)=178 : movName$(63)="Standing Lariat"
movAnim(64)=179 : movName$(64)="Hip Toss"
movAnim(65)=180 : movName$(65)="Drop Toe Hold"
;head submission moves
Global no_headsubs=8
Dim hsubAnim(no_headsubs)
Dim hsubName$(no_headsubs)
hsubAnim(0)=610 : hsubName$(0)="None"
hsubAnim(1)=611 : hsubName$(1)="Sleeper Hold"
hsubAnim(2)=612 : hsubName$(2)="Choke Hold"
hsubAnim(3)=613 : hsubName$(3)="Head Smash"
hsubAnim(4)=614 : hsubName$(4)="Dragon Sleeper"
hsubAnim(5)=615 : hsubName$(5)="Mounted Punches"
hsubAnim(6)=616 : hsubName$(6)="Camel Clutch"
hsubAnim(7)=617 : hsubName$(7)="Crossface Clutch"
hsubAnim(8)=618 : hsubName$(8)="Arm Bar"
;leg submission moves
Global no_legsubs=8
Dim lsubAnim(no_legsubs)
Dim lsubName$(no_legsubs)
lsubAnim(0)=510 : lsubName$(0)="None"
lsubAnim(1)=511 : lsubName$(1)="Scorpion Lock"
lsubAnim(2)=512 : lsubName$(2)="Boston Crab"
lsubAnim(3)=513 : lsubName$(3)="Half Crab"
lsubAnim(4)=514 : lsubName$(4)="Ankle Lock"
lsubAnim(5)=515 : lsubName$(5)="Figure 4 Leglock"
lsubAnim(6)=516 : lsubName$(6)="Spinning Toe Hold"
lsubAnim(7)=517 : lsubName$(7)="Groin Kick"
lsubAnim(8)=518 : lsubName$(8)="Leg Wrench"
;punches
Global no_punches=5
Dim punchName$(no_punches)
punchName$(1)="Hook"
punchName$(2)="Slap"
punchName$(3)="Jab"
punchName$(4)="Punch"
punchName$(5)="Chop"
;kicks
Global no_kicks=3
Dim kickName$(no_kicks)
Dim kickSpeed#(no_kicks)
Dim kickImpactTim(no_kicks)
Dim kickDuration(no_kicks)
Dim kickStyle(no_kicks) ;0=body impact, 1=weapon impact
kickName$(1)="Kick"
kickSpeed#(1)=5 : kickImpactTim(1)=13
kickDuration(1)=25  : kickStyle(1)=0
kickName$(2)="Body Blow"
kickSpeed#(2)=3.8 : kickImpactTim(2)=13
kickDuration(2)=28  : kickStyle(2)=1
kickName$(3)="Thrust Kick"
kickSpeed#(3)=2.5 : kickImpactTim(3)=9
kickDuration(3)=23  : kickStyle(3)=0
;big attacks
Global no_bigs=10
Dim bigName$(no_bigs)
Dim bigSpeed#(no_bigs)
Dim bigTravel#(no_bigs)
Dim bigImpactTim(no_bigs)
Dim bigBounceTim(no_bigs)
Dim bigRange(no_bigs)
Dim bigDuration(no_bigs)
Dim bigStyle(no_bigs) ;0=body impact, 1=weapon impact
bigName$(0)="Chairshot"
bigSpeed#(0)=2 : bigTravel#(0)=0.4 : bigImpactTim(0)=16 : bigBounceTim(0)=0
bigRange(0)=6 : bigDuration(0)=32 : bigStyle(0)=1
bigName$(1)="Axe Handle"
bigSpeed#(1)=2.5 : bigTravel#(1)=0.4 : bigImpactTim(1)=20 : bigBounceTim(1)=0
bigRange(1)=4 : bigDuration(1)=45 : bigStyle(1)=1
bigName$(2)="Uppercut"
bigSpeed#(2)=2.8 : bigTravel#(2)=0.2 : bigImpactTim(2)=17 : bigBounceTim(2)=0
bigRange(2)=4 : bigDuration(2)=38 : bigStyle(2)=1
bigName$(3)="Side Kick"
bigSpeed#(3)=2.75 : bigTravel#(3)=0.2 : bigImpactTim(3)=18 : bigBounceTim(3)=0
bigRange(3)=5 : bigDuration(3)=40 : bigStyle(3)=0
bigName$(4)="Flying Kick"
bigSpeed#(4)=2.75 : bigTravel#(4)=0.6 : bigImpactTim(4)=20 : bigBounceTim(4)=25
bigRange(4)=5 : bigDuration(4)=45 : bigStyle(4)=0
bigName$(5)="Drop Kick"
bigSpeed#(5)=1.8 : bigTravel#(5)=0.6 : bigImpactTim(5)=22 : bigBounceTim(5)=31
bigRange(5)=5 : bigDuration(5)=69 : bigStyle(5)=0
bigName$(6)="Tornado Punch"
bigSpeed#(6)=2 : bigTravel#(6)=0.4 : bigImpactTim(6)=22 : bigBounceTim(6)=0
bigRange(6)=4 : bigDuration(6)=44 : bigStyle(6)=1
bigName$(7)="Diving Lariat"
bigSpeed#(7)=1.6 : bigTravel#(7)=0.6 : bigImpactTim(7)=22 : bigBounceTim(7)=31
bigRange(7)=4 : bigDuration(7)=62 : bigStyle(7)=1
bigName$(8)="Body Tackle"
bigSpeed#(8)=1.6 : bigTravel#(8)=0.6 : bigImpactTim(8)=22 : bigBounceTim(8)=31
bigRange(8)=4 : bigDuration(8)=62 : bigStyle(8)=1
bigName$(9)="Big Boot"
bigSpeed#(9)=1.5 : bigTravel#(9)=0.3 : bigImpactTim(9)=16 : bigBounceTim(9)=0
bigRange(9)=5 : bigDuration(9)=46 : bigStyle(9)=0
bigName$(10)="Spinning Heel Kick"
bigSpeed#(10)=1.7 : bigTravel#(10)=0.7 : bigImpactTim(10)=26 : bigBounceTim(10)=32
bigRange(10)=4 : bigDuration(10)=82 : bigStyle(10)=0
;running attacks
Global no_runs=8
Dim runName$(no_runs)
Dim runSpeed#(no_runs)
Dim runTravel#(no_runs)
Dim runTravelTim(no_runs)
Dim runImpactTim(no_runs)
Dim runBounceTim(no_runs)
Dim runRange(no_runs)
Dim runDuration(no_runs)
Dim runStyle(no_runs) ;0=body impact, 1=weapon impact
runName$(1)="Clothesline"
runSpeed#(1)=1.7 : runTravel#(1)=0.5 : runTravelTim(1)=20 : runBounceTim(1)=0
runRange(1)=3 : runImpactTim(1)=14 : runDuration(1)=38 : runStyle(1)=1
runName$(2)="Forearm"
runSpeed#(2)=1.7 : runTravel#(2)=0.5 : runTravelTim(2)=20 : runBounceTim(2)=0
runRange(2)=2 : runImpactTim(2)=13 : runDuration(2)=37 : runStyle(2)=1
runName$(3)="Shoulder Block"
runSpeed#(3)=2 : runTravel#(3)=0.6 : runTravelTim(3)=32 : runBounceTim(3)=0
runRange(3)=2 : runImpactTim(3)=15 : runDuration(3)=36 : runStyle(3)=1
runName$(4)="Flying Kick"
runSpeed#(4)=2.6 : runTravel#(4)=0.75 : runTravelTim(4)=38 : runBounceTim(4)=25
runRange(4)=5 : runImpactTim(4)=20 : runDuration(4)=48 : runStyle(4)=0
runName$(5)="Drop Kick"
runSpeed#(5)=1.8 : runTravel#(5)=0.8 : runTravelTim(5)=38 : runBounceTim(5)=31
runRange(5)=5 : runImpactTim(5)=22 : runDuration(5)=69 : runStyle(5)=0
runName$(6)="Diving Lariat"
runSpeed#(6)=1.6 : runTravel#(6)=0.8 : runTravelTim(6)=36 : runBounceTim(6)=31
runRange(6)=4 : runImpactTim(6)=22 : runDuration(6)=62 : runStyle(6)=1
runName$(7)="Body Tackle"
runSpeed#(7)=1.6 : runTravel#(7)=0.8 : runTravelTim(7)=36 : runBounceTim(7)=31
runRange(7)=4 : runImpactTim(7)=22 : runDuration(7)=62 : runStyle(7)=1
runName$(8)="Spinning Heel Kick"
runSpeed#(8)=1.7 : runTravel#(8)=0.85 : runTravelTim(8)=40 : runBounceTim(8)=32
runRange(8)=4 : runImpactTim(8)=26 : runDuration(8)=82 : runStyle(8)=0
;flying attacks
Global no_flys=5
Dim flyName$(no_flys)
Dim flyRange(no_flys)
Dim flyDuration(no_flys)
Dim flyStyle(no_flys) ;0=body impact, 1=weapon impact
Dim flyLand(no_flys) ;0=on feet, 1=on front
flyName$(1)="Clothesline"
flyRange(1)=3 : flyDuration(1)=117 : flyStyle(1)=1 : flyLand(1)=1
flyName$(2)="Axe Handle"
flyRange(2)=4 : flyDuration(2)=100 : flyStyle(2)=1 : flyLand(2)=0
flyName$(3)="Flying Kick"
flyRange(3)=4 : flyDuration(3)=105 : flyStyle(3)=0 : flyLand(3)=0
flyName$(4)="Drop Kick"
flyRange(4)=4 : flyDuration(4)=115 : flyStyle(4)=0 : flyLand(4)=0
flyName$(5)="Spinning Heel Kick"
flyRange(5)=4 : flyDuration(5)=125 : flyStyle(5)=0 : flyLand(5)=0
;stomps
Global no_stomps=2
Dim stompName$(no_stomps)
stompName$(1)="Stomp"
stompName$(2)="Kick"
;crushes
Global no_crushes=5
Dim crushName$(no_crushes)
Dim crushSpeed#(no_crushes)
Dim crushImpactTim(no_crushes)
Dim crushDamage(no_crushes)
Dim crushDuration(no_crushes)
Dim crushStyle(no_crushes) ;0=body impact, 1=weapon impact
crushName$(0)="Conchairto"
crushSpeed#(0)=2 : crushImpactTim(0)=21 : crushDamage(0)=0
crushDuration(0)=40 : crushStyle(0)=1
crushName$(1)="Knee Drop"
crushSpeed#(1)=2 : crushImpactTim(1)=22 : crushDamage(1)=1
crushDuration(1)=50 : crushStyle(1)=0
crushName$(2)="Ground Punch"
crushSpeed#(2)=2.5 : crushImpactTim(2)=18 : crushDamage(2)=1
crushDuration(2)=40 : crushStyle(2)=1
crushName$(3)="Splash"
crushSpeed#(3)=1.5 : crushImpactTim(3)=28 : crushDamage(3)=2
crushDuration(3)=65 : crushStyle(3)=0
crushName$(4)="Leg Drop"
crushSpeed#(4)=1.8 : crushImpactTim(4)=27 : crushDamage(4)=2
crushDuration(4)=61 : crushStyle(4)=1 
crushName$(5)="Elbow Drop"
crushSpeed#(5)=1.5 : crushImpactTim(5)=28 : crushDamage(5)=2
crushDuration(5)=83 : crushStyle(5)=1 
;FLYING crushes
Global no_splashes=11
Dim splashName$(no_splashes)
Dim splashDamage(no_splashes)
Dim splashDrift#(no_splashes)
Dim splashLand(no_splashes) ;1=on front, 2=on back, 3=on front(feet first), 4=on back(head first)
Dim splashDuration(no_splashes) ;time to leave when impact sets time to *75* (75+(lengthafter70/2))
Dim splashStyle(no_splashes) ;0=body impact,1=weapon impact
splashName$(1)="Clumsy Splash"
splashDamage(1)=6 : splashDrift#(1)=0.04
splashLand(1)=1 : splashStyle(1)=0 : splashDuration(1)=112;100
splashName$(2)="Senton Bomb"
splashDamage(2)=10 : splashDrift#(2)=0.035
splashLand(2)=2 : splashStyle(2)=0 : splashDuration(2)=147;115
splashName$(3)="Leg Drop"
splashDamage(3)=8 : splashDrift#(3)=0.055
splashLand(3)=2 : splashStyle(3)=1 : splashDuration(3)=127;102
splashName$(4)="Elbow Drop"
splashDamage(4)=7 : splashDrift#(4)=0.045
splashLand(4)=4 : splashStyle(4)=1 : splashDuration(4)=122;102
splashName$(5)="450 Splash"
splashDamage(5)=10 : splashDrift#(5)=0.04
splashLand(5)=1 : splashStyle(5)=0 : splashDuration(5)=112;94
splashName$(6)="Big Splash"
splashDamage(6)=7 : splashDrift#(6)=0.04
splashLand(6)=1 : splashStyle(6)=0 : splashDuration(6)=112;94
splashName$(7)="Frog Splash"
splashDamage(7)=8 : splashDrift#(7)=0.04
splashLand(7)=1 : splashStyle(7)=0 : splashDuration(7)=117;99
splashName$(8)="Cannon Ball"
splashDamage(8)=10 : splashDrift#(8)=0.04
splashLand(8)=2 : splashStyle(8)=0 : splashDuration(8)=142;110
splashName$(9)="Shooting Star"
splashDamage(9)=10 : splashDrift#(9)=0.045
splashLand(9)=1 : splashStyle(9)=0 : splashDuration(9)=112;95
splashName$(10)="Moonsault"
splashDamage(10)=8 : splashDrift#(10)=0.04
splashLand(10)=3 : splashStyle(10)=0 : splashDuration(10)=112;95
splashName$(11)="Knee Drop"
splashDamage(11)=7 : splashDrift#(11)=0.035
splashLand(11)=2 : splashStyle(11)=1 : splashDuration(11)=160
;RUNNING crushes (*translated from flying version*)
Global no_rushes=no_splashes
Dim rushName$(no_rushes)
Dim rushTravel#(no_rushes)
Dim rushDamage(no_rushes) 
Dim rushDuration(no_rushes)
Dim rushLand(no_rushes)
Dim rushStyle(no_rushes)
For m=1 To no_rushes
 rushName$(m)=splashName$(m)
 rushTravel#(m)=0.8-(splashDrift#(m)*10)
 rushDamage(m)=splashDamage(m)/3
 rushDuration(m)=splashDuration(m)/2.5
 rushLand(m)=splashLand(m)
 rushStyle(m)=splashStyle(m)
Next
;stances
Global no_stances=8
Dim stanceName$(no_stances)
stanceName$(1)="Normal"
stanceName$(2)="Fighter"
stanceName$(3)="Tall"
stanceName$(4)="Spastic"
stanceName$(5)="Martial Arts"
stanceName$(6)="Relaxed"
stanceName$(7)="Pensive"
stanceName$(8)="Nervous"
;walks
Global no_walks=6
Dim walkName$(no_walks)
walkName$(1)="Normal"
walkName$(2)="Fighter"
walkName$(3)="Tall"
walkName$(4)="Spastic"
walkName$(5)="Martial Arts"
walkName$(6)="Swagger"
;taunts
Global no_taunts=40
Dim tauntName$(no_taunts)
Dim tauntSpeed#(no_taunts)
Dim tauntLength(no_taunts)
tauntName$(1)="KO Declare"
tauntSpeed#(1)=2 : tauntLength(1)=125
tauntName$(2)="Rule Out Wave"
tauntSpeed#(2)=2 : tauntLength(2)=60
tauntName$(3)="Point At Ground"
tauntSpeed#(3)=2 : tauntLength(3)=40
tauntName$(4)="Standing Point"
tauntSpeed#(4)=2 : tauntLength(4)=57
tauntName$(5)="Hands On Hips"
tauntSpeed#(5)=1.5 : tauntLength(5)=63
tauntName$(6)="Wave"
tauntSpeed#(6)=1.5 : tauntLength(6)=96
tauntName$(7)="Big Wave"
tauntSpeed#(7)=1.5 : tauntLength(7)=90
tauntName$(8)="Come On!"
tauntSpeed#(8)=1.5 : tauntLength(8)=76
tauntName$(9)="Bring It!"
tauntSpeed#(9)=1.5 : tauntLength(9)=73
tauntName$(10)="Calm Down!"
tauntSpeed#(10)=1.5 : tauntLength(10)=80
tauntName$(11)="Exasperated"
tauntSpeed#(11)=1.2 : tauntLength(11)=87
tauntName$(12)="Shake Fist"
tauntSpeed#(12)=1.5 : tauntLength(12)=66
tauntName$(13)="Look Around"
tauntSpeed#(13)=1 : tauntLength(13)=130
tauntName$(14)="Arms Raised"
tauntSpeed#(14)=1.2 : tauntLength(14)=87
tauntName$(15)="One Arm Raised"
tauntSpeed#(15)=1.2 : tauntLength(15)=87
tauntName$(16)="Bicep Flex"
tauntSpeed#(16)=1.2 : tauntLength(16)=83
tauntName$(17)="Cupped Ear"
tauntSpeed#(17)=1.1 : tauntLength(17)=109
tauntName$(18)="Adjust Wristbands"
tauntSpeed#(18)=1.1 : tauntLength(18)=90
tauntName$(19)="Stretching"
tauntSpeed#(19)=0.75 : tauntLength(19)=66
tauntName$(20)="Self Abuse!"
tauntSpeed#(20)=1 : tauntLength(20)=50
tauntName$(21)="Trash Talk"
tauntSpeed#(21)=0.7 : tauntLength(21)=85
tauntName$(22)="Crotch Chop"
tauntSpeed#(22)=1.3 : tauntLength(22)=65
tauntName$(23)="X Signal"
tauntSpeed#(23)=1.3 : tauntLength(23)=76
tauntName$(24)="Salute"
tauntSpeed#(24)=1.3 : tauntLength(24)=53
tauntName$(25)="Hand on Heart"
tauntSpeed#(25)=1 : tauntLength(25)=70
tauntName$(26)="Prayer"
tauntSpeed#(26)=1.2 : tauntLength(26)=100
tauntName$(27)="Beat Chest"
tauntSpeed#(27)=2 : tauntLength(27)=65
tauntName$(28)="Power From Above"
tauntSpeed#(28)=1.6 : tauntLength(28)=75
tauntName$(29)="Arm Pump"
tauntSpeed#(29)=1.7 : tauntLength(29)=70
tauntName$(30)="Emotional"
tauntSpeed#(30)=1.2 : tauntLength(30)=100
tauntName$(31)="Neck Slice"
tauntSpeed#(31)=1.2 : tauntLength(31)=66
tauntName$(32)="Jig Dance"
tauntSpeed#(32)=1.6 : tauntLength(32)=56
tauntName$(33)="720 Spin"
tauntSpeed#(33)=2 : tauntLength(33)=70
tauntName$(34)="Unbreakable"
tauntSpeed#(34)=0.5 : tauntLength(34)=100
tauntName$(35)="Kick Dance"
tauntSpeed#(35)=2 : tauntLength(35)=52
tauntName$(36)="Moonwalk"
tauntSpeed#(36)=1.2 : tauntLength(36)=50
tauntName$(37)="Front Moonwalk"
tauntSpeed#(37)=2 : tauntLength(37)=30
tauntName$(38)="Side Slide"
tauntSpeed#(38)=1.5 : tauntLength(38)=40
tauntName$(39)="Crossover Spin"
tauntSpeed#(39)=2.5 : tauntLength(39)=70
tauntName$(40)="Fast Feet"
tauntSpeed#(40)=2 : tauntLength(40)=30

;wwwwwwwwwwwwwwwwwwwww WORLD ARRAYS wwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwww
.World
Cls : Text 50,50,"Loading world data..." : Flip
Global arena,arenaPreset,no_arenas=13
Global vid,oldVid
Global arenaAtmos,no_atmos=16
Global arenaCage,arenaCrowd=2,arenaLighting
Global arenaApron=1,arenaCanvas
Global arenaMatting=3,arenaRopes
Global cage,cageX#,cageY#,cageZ#,cagetim
Global wGround#,wStage#
Global wNorth#,wSouth#,wEast#,wWest#
Global no_blocks
Dim wBlockX1#(35)
Dim wBlockX2#(35)
Dim wBlockZ1#(35)
Dim wBlockZ2#(35)
Dim wBlockY1#(35)
Dim wBlockY2#(35)
Dim wBlockCam(35)
Dim camExcusedBlock(35)
;ropes
Global no_ropes=8
Global ropTex,ropFX,arenaRopeType ;0=normal,1=barbed wire,2=electrified,3=burning
Dim rope(12)
Dim ropAnim(12)
Dim ropAnimTim(12)
Dim ropBurning(12)
Dim ropFireChannel(12)
;camera
Global camtim,no_cams=24,camPause
Global cam,camFoc,camPoint,camPivot
Global camType,camSpeed#,camAlpha#
Global camExcusedBlocks
Global camX#,camY#,camZ#
Global camTX#,camTY#,camTZ#
Global camOldX#,camOldY#,camOldZ#
Global camXA#,camYA#,camZA#
Global camTemper,camTempFoc,camOldFoc
;lighting
Global light,lightX#,lightY#,lightZ#
Global lightAmbR,lightAmbG,lightAmbB
Global lightFogR,lightFogG,lightFogB
;dummy pivot
Global dummy,tester
;ghost logs
Dim Ghosted(10)

;wwwwwwwwwwwwwwwwwwwwwwwwwwwww SET WORLD BLOCKS wwwwwwwwwwwwwwwwwwwwwwwwwwwwwwww
.WorldBlocks
Function SetWorldBlocks()
 ;world
 If arenaCrowd=<1 Then no_blocks=28 Else no_blocks=33
 wGround#=2.2 : wStage#=26
 wNorth#=825 : wSouth#=-504
 wEast#=542 : wWest#=-392
 ;ring base
 wBlockX1#(1)=-11
 wBlockX2#(1)=156
 wBlockZ1#(1)=-90
 wBlockZ2#(1)=80
 wBlockY1#(1)=0
 wBlockY2#(1)=25
 wBlockCam(1)=1
 ;ropes left
 wBlockX1#(2)=wBlockX1#(1)
 wBlockX2#(2)=14
 wBlockZ1#(2)=wBlockZ1#(1)
 wBlockZ2#(2)=wBlockZ2#(1)
 wBlockY1#(2)=25
 wBlockY2#(2)=40
 wBlockCam(2)=0
 ;ropes right
 wBlockX1#(3)=131.5
 wBlockX2#(3)=wBlockX2#(1)
 wBlockZ1#(3)=wBlockZ1#(1)
 wBlockZ2#(3)=wBlockZ2#(1)
 wBlockY1#(3)=25
 wBlockY2#(3)=40
 wBlockCam(3)=0
 ;ropes top
 wBlockX1#(4)=wBlockX1#(1)
 wBlockX2#(4)=wBlockX2#(1)
 wBlockZ1#(4)=56
 wBlockZ2#(4)=wBlockZ2#(1)
 wBlockY1#(4)=25
 wBlockY2#(4)=40
 wBlockCam(4)=0
 ;ropes bottom
 wBlockX1#(5)=wBlockX1#(1)
 wBlockX2#(5)=wBlockX2#(1)
 wBlockZ1#(5)=wBlockZ1#(1)
 wBlockZ2#(5)=-64.5
 wBlockY1#(5)=25
 wBlockY2#(5)=40
 wBlockCam(5)=0
 ;barrier left
 wBlockX1#(6)=-71.5
 wBlockX2#(6)=-57
 wBlockZ1#(6)=-175
 wBlockZ2#(6)=155
 wBlockY1#(6)=0
 wBlockY2#(6)=19.5
 wBlockCam(6)=1
 ;barrier right
 wBlockX1#(7)=204.5
 wBlockX2#(7)=221.5
 wBlockZ1#(7)=-175
 wBlockZ2#(7)=155
 wBlockY1#(7)=0
 wBlockY2#(7)=19.5
 wBlockCam(7)=1
 ;barrier bottom
 wBlockX1#(8)=-71
 wBlockX2#(8)=221
 wBlockZ1#(8)=-175
 wBlockZ2#(8)=-158
 wBlockY1#(8)=0
 wBlockY2#(8)=19.5
 wBlockCam(8)=1
 ;barrier upper left
 wBlockX1#(9)=-71
 wBlockX2#(9)=48
 wBlockZ1#(9)=140
 wBlockZ2#(9)=156.5
 wBlockY1#(9)=0
 wBlockY2#(9)=19.5
 wBlockCam(9)=1
 ;barrier upper right
 wBlockX1#(10)=90.5
 wBlockX2#(10)=221
 wBlockZ1#(10)=140
 wBlockZ2#(10)=156.5
 wBlockY1#(10)=0
 wBlockY2#(10)=19.5
 wBlockCam(10)=1
 ;aisle left
 wBlockX1#(11)=31
 wBlockX2#(11)=48
 wBlockZ1#(11)=140
 wBlockZ2#(11)=467
 wBlockY1#(11)=0
 wBlockY2#(11)=19.5
 wBlockCam(11)=1
 ;aisle right
 wBlockX1#(12)=90.5
 wBlockX2#(12)=106
 wBlockZ1#(12)=140
 wBlockZ2#(12)=467
 wBlockY1#(12)=0
 wBlockY2#(12)=19.5
 wBlockCam(12)=1
 ;gorilla left
 wBlockX1#(13)=wWest#-5
 wBlockX2#(13)=48
 wBlockZ1#(13)=465
 wBlockZ2#(13)=562
 wBlockY1#(11)=0
 wBlockY2#(13)=150
 wBlockCam(13)=1
 ;gorilla right
 wBlockX1#(14)=90.5
 wBlockX2#(14)=wEast#+5
 wBlockZ1#(14)=465
 wBlockZ2#(14)=562
 wBlockY1#(14)=0
 wBlockY2#(14)=150
 wBlockCam(14)=1
 ;video leg left
 wBlockX1#(15)=42
 wBlockX2#(15)=61
 wBlockZ1#(15)=436
 wBlockZ2#(15)=459
 wBlockY1#(15)=0
 wBlockY2#(15)=200
 wBlockCam(15)=1
 ;video leg right
 wBlockX1#(16)=76.5
 wBlockX2#(16)=95
 wBlockZ1#(16)=436
 wBlockZ2#(16)=459
 wBlockY1#(16)=0
 wBlockY2#(16)=200
 wBlockCam(16)=1
 ;video screen
 wBlockX1#(17)=42
 wBlockX2#(17)=95
 wBlockZ1#(17)=430
 wBlockZ2#(17)=562
 wBlockY1#(17)=45
 wBlockY2#(17)=200
 wBlockCam(17)=0
 ;backstage wall left
 wBlockX1#(18)=-175
 wBlockX2#(18)=-155
 wBlockZ1#(18)=557
 wBlockZ2#(18)=830
 wBlockY1#(18)=0
 wBlockY2#(18)=200
 wBlockCam(18)=1
 ;backstage wall right
 wBlockX1#(19)=304
 wBlockX2#(19)=345
 wBlockZ1#(19)=557
 wBlockZ2#(19)=830
 wBlockY1#(19)=0
 wBlockY2#(19)=200
 wBlockCam(19)=1
 ;backstage wall top
 wBlockX1#(20)=-175
 wBlockX2#(20)=345
 wBlockZ1#(20)=825
 wBlockZ2#(20)=845
 wBlockY1#(20)=0
 wBlockY2#(20)=200
 wBlockCam(20)=1
 ;office wall bottom
 wBlockX1#(21)=-52
 wBlockX2#(21)=-27
 wBlockZ1#(21)=557
 wBlockZ2#(21)=663
 wBlockY1#(21)=0
 wBlockY2#(21)=200
 wBlockCam(21)=1
 ;office wall top
 wBlockX1#(22)=-52
 wBlockX2#(22)=-27
 wBlockZ1#(22)=672
 wBlockZ2#(22)=830
 wBlockY1#(22)=0
 wBlockY2#(22)=200
 wBlockCam(22)=1
 ;office wall doorway
 wBlockX1#(23)=-52
 wBlockX2#(23)=-27
 wBlockZ1#(23)=661.5
 wBlockZ2#(23)=673.5
 wBlockY1#(23)=45
 wBlockY2#(23)=200
 wBlockCam(23)=0
 ;locker wall bottom
 wBlockX1#(24)=141
 wBlockX2#(24)=166
 wBlockZ1#(24)=557
 wBlockZ2#(24)=715
 wBlockY1#(24)=0
 wBlockY2#(24)=200
 wBlockCam(24)=1
 ;locker wall top
 wBlockX1#(25)=141
 wBlockX2#(25)=166
 wBlockZ1#(25)=727
 wBlockZ2#(25)=830
 wBlockY1#(25)=0
 wBlockY2#(25)=200
 wBlockCam(25)=1
 ;locker wall doorway
 wBlockX1#(26)=141
 wBlockX2#(26)=166
 wBlockZ1#(26)=713.5
 wBlockZ2#(26)=728.5
 wBlockY1#(26)=45
 wBlockY2#(26)=200
 wBlockCam(26)=0
 ;lockers at top
 wBlockX1#(27)=150
 wBlockX2#(27)=345
 wBlockZ1#(27)=806
 wBlockZ2#(27)=845
 wBlockY1#(27)=0
 wBlockY2#(27)=50
 wBlockCam(27)=1
 ;lockers at bottom
 wBlockX1#(28)=150
 wBlockX2#(28)=345
 wBlockZ1#(28)=557
 wBlockZ2#(28)=582
 wBlockY1#(28)=0
 wBlockY2#(28)=50
 wBlockCam(28)=0
 ;left crowd
 wBlockX1#(29)=wWest#
 wBlockX2#(29)=-131
 wBlockZ1#(29)=wSouth#
 wBlockZ2#(29)=465
 wBlockY1#(29)=0
 wBlockY2#(29)=60
 wBlockCam(29)=1
 ;right crowd
 wBlockX1#(30)=284
 wBlockX2#(30)=wEast#
 wBlockZ1#(30)=wSouth#
 wBlockZ2#(30)=470
 wBlockY1#(30)=0
 wBlockY2#(30)=60
 wBlockCam(30)=1
 ;bottom crowd
 wBlockX1#(31)=wWest#
 wBlockX2#(31)=wEast#
 wBlockZ1#(31)=wSouth#
 wBlockZ2#(31)=-235
 wBlockY1#(31)=0
 wBlockY2#(31)=60
 wBlockCam(31)=1
 ;upper left crowd
 wBlockX1#(32)=wWest#
 wBlockX2#(32)=22
 wBlockZ1#(32)=220
 wBlockZ2#(32)=470
 wBlockY1#(32)=0
 wBlockY2#(32)=60
 wBlockCam(32)=1
 ;upper right crowd
 wBlockX1#(33)=118
 wBlockX2#(33)=wEast#
 wBlockZ1#(33)=220
 wBlockZ2#(33)=470
 wBlockY1#(33)=0
 wBlockY2#(33)=60
 wBlockCam(33)=1
End Function

;////////////////// RELOADABLE MEDIA ////////////////////////////
.Gfx
Cls : Text 50,50,"Loading gfx values..." : Flip
;2d variables
Global gTile,gMDickie2,gLogo1,gLogo2
Global gCursor,gColour,gTape,gBlackout
Global gTVLogo,gCamera,gSmallPrint
Global gBooker,gWrestler,gCasual,gReferee
Global gOffice,gDesk,gInjury
Global gWin,gLose,gTie,gVs
Global gGameA,gGameB
Dim gMenuBox(12)
Dim gBeltIcon(6)
Dim gArena(no_arenas)
Dim gFed(9)
Dim gStar(5)
Dim gDate(5)
;texture variables
Global tVoid
Global tExplosion,tFoam,tWood,tCrate
Global tMetal1,tMetal2,tMetal3
Global tBat,tGame1,tGame2,tCane,tMic,tBell
Global tTNT,tTape,tCamera,tDagger
Global tHammer,tExting,tGold
Global tGlove,tBrick,tSabreA
Global tBeltWorld,tBeltInter,tBeltTag
Global tChair,tCase,tBottle,tWater
Global tGlass,tShards1,tShards2
Global tCage1,tCage2,tCage3
Global tBarbs,tElectric
Global tBlackCap,tBlankCap,tHatA,tHatB
Global tagSpecial,tagWarning,tagInjured
Global tagEliminated,tagLegal,tagGetOut
Dim tSpeak(5)
Dim tHeel(2)
Dim tBlood(5)
Dim tScar(6)
Dim tFlames(2)
Dim tVideo(10)
Dim tCrowder(4)
Dim tHair(no_hairs)
Dim tFace(no_faces)
Dim tBody(no_bodies)
Dim tArms(no_arms)
Dim tLegs(no_legs)
;arena components
Global tBackWall,tBackGround,tPicture
Global tArenaWall,tArenaGround,tArenaRoof
Global tArenaApron,tArenaCanvas
;!!!!!!!!!!!!!! DO IT !!!!!!!!!!!!!!!!
Function LoadImages()
;fonts
font0=LoadFont("helvetica",11,1,0,0)
font1=LoadFont("helvetica",15,1,0,0)
font2=LoadFont("helvetica",20,1,0,0)
font2b=LoadFont("helvetica",25,1,0,0)
font3=LoadFont("helvetica",28,1,0,0)
font4=LoadFont("helvetica",36,1,0,0)
;gggggggggggggg 2D GRAPHICS gggggggggggggggggggggggg
gTile=LoadImage("gfx/tile.bmp")
gMDickie2=LoadImage("gfx/mdlogo2.bmp")
gLogo1=LoadImage("gfx/logo01.bmp")
gLogo2=LoadImage("gfx/logo02.bmp")
gTVLogo=LoadImage("gfx/logo03.bmp")
MaskImage gTVLogo,255,0,255
gCursor=LoadImage("gfx/cursor.bmp")
MaskImage gCursor,255,0,255
gCamera=LoadImage("gfx/camera.bmp")
MaskImage gCamera,255,0,255
gColour=LoadImage("gfx/colour.bmp")
MaskImage gColour,255,0,255
gTape=LoadImage("gfx/tape.bmp")
MaskImage gTape,255,0,255
gWrestler=LoadImage("gfx/wrestler.bmp")
MaskImage gWrestler,255,0,255
gCasual=LoadImage("gfx/casual.bmp")
MaskImage gCasual,255,0,255
gReferee=LoadImage("gfx/referee.bmp")
MaskImage gReferee,255,0,255
gOffice=LoadImage("gfx/office.jpg")
gDesk=LoadImage("gfx/desk.bmp")
MaskImage gDesk,255,0,255
gSmallPrint=LoadImage("gfx/smallprint.bmp")
MaskImage gSmallPrint,255,0,255
gVs=LoadImage("gfx/vs.bmp")
MaskImage gVs,255,0,255
gBlackout=LoadImage("gfx/Blackout.png")
MaskImage gBlackout,255,0,255
gInjury=LoadImage("gfx/injury.bmp")
gLose=LoadImage("gfx/date_lose.bmp")
gTie=LoadImage("gfx/date_tie.bmp")
gWin=LoadImage("gfx/date_win.bmp")
gGameA=LoadImage("items/textures/game1.JPG")
MaskImage gGameA,255,0,255
gGameB=LoadImage("items/textures/game2.JPG")
MaskImage gGameB,255,0,255
;menu gfx
gMenuBox(1)=LoadImage("gfx/menu boxes/Menu1A.bmp")
gMenuBox(2)=LoadImage("gfx/menu boxes/Menu1B.bmp")
gMenuBox(3)=LoadImage("gfx/menu boxes/Menu1C.bmp")
gMenuBox(4)=LoadImage("gfx/menu boxes/Menu1D.bmp")
gMenuBox(5)=LoadImage("gfx/menu boxes/Menu2A.bmp")
gMenuBox(6)=LoadImage("gfx/menu boxes/Menu2B.bmp")
gMenuBox(7)=LoadImage("gfx/menu boxes/Menu2C.bmp")
gMenuBox(8)=LoadImage("gfx/menu boxes/Menu2D.bmp")
gMenuBox(9)=LoadImage("gfx/menu boxes/CharA.bmp") ;char select
gMenuBox(10)=LoadImage("gfx/menu boxes/CharB.bmp") ;char highlight
gMenuBox(11)=LoadImage("gfx/menu boxes/FedA.bmp") ;fed select
gMenuBox(12)=LoadImage("gfx/menu boxes/FedB.bmp") ;fed highlight
For count=1 To 12
 MaskImage gMenuBox(count),255,0,255
Next
;fed logos
For count=1 To 9
 gFed(count)=LoadImage("gfx/fed"+count+".bmp")
 MaskImage gFed(count),0,0,0
Next
;belt icons
For count=1 To 6
 gBeltIcon(count)=LoadImage("gfx/belt0"+count+".bmp")
 MaskImage gBeltIcon(count),255,0,255
Next
gBooker=LoadImage("gfx/booker.bmp")
MaskImage gBooker,255,0,255
;stage shots
For count=0 To no_arenas
 gArena(count)=LoadImage("world/shots/stage"+count+".jpg")
 MaskImage gArena(count),255,0,255
Next
;gym stars
For count=1 To 5
 gStar(count)=LoadImage("gfx/star"+count+".bmp")
 MaskImage gStar(count),255,0,255
Next
;date icons
gDate(0)=LoadImage("gfx/date_void.bmp")
gDate(1)=LoadImage("gfx/date_tv.bmp")
gDate(2)=LoadImage("gfx/date_ppv.bmp")
gDate(3)=LoadImage("gfx/date_tribute.bmp")
gDate(4)=LoadImage("gfx/date_charity.bmp")
gDate(5)=LoadImage("gfx/date_ip.bmp")
End Function

;///////// TEXTURES ///////////////
Function LoadTextures()
tVoid=LoadTexture("costumes/void.jpg")
;speech
tSpeak(0)=LoadTexture("costumes/speech/speak00.jpg")
tSpeak(1)=LoadTexture("costumes/speech/speak01.jpg")
tSpeak(2)=LoadTexture("costumes/speech/speak02.jpg")
tSpeak(3)=LoadTexture("costumes/speech/speak03.jpg")
tSpeak(4)=LoadTexture("costumes/speech/speak04.jpg")
;facial expressions
tHeel(0)=LoadTexture("costumes/speech/eyes_face.jpg")
tHeel(1)=LoadTexture("costumes/speech/eyes_heel.jpg")
;blood
tBlood(1)=LoadTexture("costumes/blood/bloodmask01.jpg")
tBlood(2)=LoadTexture("costumes/blood/bloodmask02.jpg")
tBlood(3)=LoadTexture("costumes/blood/bloodmask03.jpg")
tBlood(4)=LoadTexture("costumes/blood/bloodmask04.jpg")
tScar(1)=LoadTexture("costumes/blood/scarmask01.jpg")
tScar(2)=LoadTexture("costumes/blood/scarmask02.jpg")
tScar(3)=LoadTexture("costumes/blood/scarmask03.jpg")
tScar(4)=LoadTexture("costumes/blood/scarmask04.jpg")
tScar(5)=LoadTexture("costumes/blood/scarmask05.jpg")
tScar(6)=LoadTexture("costumes/blood/scarmask06.jpg")
;flames
tFlames(0)=LoadTexture("items/coal.jpg")
tFlames(1)=LoadTexture("items/burner1.jpg")
tFlames(2)=LoadTexture("items/burner2.jpg")
tExplosion=LoadTexture("items/exploder.jpg")
tFoam=LoadTexture("items/foam.jpg")
;weapons
tWood=LoadTexture("items/textures/wood.jpg")
tCrate=LoadTexture("items/crate.jpg")
tBat=LoadTexture("items/textures/bat.jpg")
tMetal1=LoadTexture("items/textures/metal01.jpg")
tMetal2=LoadTexture("items/textures/metal02.jpg")
tMetal3=LoadTexture("items/textures/metal03.jpg")
tGame1=LoadTexture("items/textures/game1.jpg")
tGame2=LoadTexture("items/textures/game2.jpg")
tCane=LoadTexture("items/textures/cane.jpg")
tMic=LoadTexture("items/textures/mic.jpg")
tTNT=LoadTexture("items/textures/TNT.jpg")
tTape=LoadTexture("items/textures/tape.jpg")
tCamera=LoadTexture("items/camera.jpg")
tDagger=LoadTexture("items/textures/dagger.jpg")
tHammer=LoadTexture("items/textures/hammer.jpg")
tExting=LoadTexture("items/textures/exting.jpg")
tGold=LoadTexture("items/textures/gold.jpg")
tBottle=LoadTexture("items/textures/bottle.jpg")
tWater=LoadTexture("items/textures/water.jpg")
tGlove=LoadTexture("items/textures/glove.jpg")
tBrick=LoadTexture("items/textures/brick.jpg")
tSabreA=LoadTexture("items/textures/sabreA.jpg")
tCase=LoadTexture("items/textures/case.jpg")
tChair=LoadTexture("items/textures/chair.bmp",12)
tBell=LoadTexture("items/textures/bell.jpg")
tBeltWorld=LoadTexture("items/textures/belt_world.jpg")
tBeltInter=LoadTexture("items/textures/belt_inter.jpg")
tBeltTag=LoadTexture("items/textures/belt_tag.jpg")
;item variations
tGlass=LoadTexture("items/glass.jpg")
tShards1=LoadTexture("items/textures/glass_broken.bmp",13)
tShards2=LoadTexture("items/textures/glass_broken2.bmp",13)
tBarbs=LoadTexture("world/ropes/barbed.bmp",12)
tElectric=LoadTexture("world/ropes/electric.bmp",12)
tCage1=LoadTexture("world/cage/cage01.bmp",4)
tCage2=LoadTexture("world/cage/cage02.bmp",4)
tCage3=LoadTexture("items/textures/cage.bmp",12)
;arena
tCrowder(1)=LoadTexture("world/crowd/crowder1.bmp",12)
tCrowder(2)=LoadTexture("world/crowd/crowder2.bmp",12)
tCrowder(3)=LoadTexture("world/crowd/crowder3.bmp",12)
tCrowder(4)=LoadTexture("world/crowd/crowder4.bmp",12)
;videos
tVideo(0)=LoadTexture("gfx/tile.bmp")
tVideo(1)=LoadTexture("gfx/logo02.bmp")
tVideo(2)=LoadTexture("gfx/video.jpg");LoadTexture("gfx/mdlogo2.bmp")
;tVideo(3) ;fed logo
;tVideo(4) ;arena
tVideo(5)=CreateTexture(256,256) ;static shot 
tVideo(6)=CreateTexture(256,256) ;real footage
tVideo(9)=LoadTexture("items/tv_noise.jpg")
tVideo(10)=LoadTexture("items/tv_scree.jpg")
;tags
tagSpecial=LoadTexture("world/sprites/tag_special.bmp",12)
tagWarning=LoadTexture("world/sprites/tag_warning.bmp",12)
tagInjured=LoadTexture("world/sprites/tag_injured.bmp",12)
tagEliminated=LoadTexture("world/sprites/tag_eliminated.bmp",12)
tagLegal=LoadTexture("world/sprites/tag_legal.bmp",12)
tagGetOut=LoadTexture("world/sprites/tag_getout.bmp",12)
;ttttttttttttt CHARACTER TEXTURING ttttttttttttttt
tHatA=LoadTexture("model/bodies/hatA.jpg")
tHatB=LoadTexture("model/bodies/hatB.jpg")
tBlackCap=LoadTexture("model/bodies/capA.jpg")
tBlankCap=LoadTexture("model/bodies/capB.jpg")
;Hair Textures
Loader("Please Wait","Loading faces...")
For count=1 To no_hairs
 If count<10 Then affix$="0" Else affix$="" 
 tHair(count)=LoadTexture("costumes/hair/hair"+affix$+""+count+".jpg")
Next
;Face Textures
For count=1 To no_faces
 If count<10 Then affix$="0" Else affix$="" 
 tFace(count)=LoadTexture("costumes/faces/face"+affix$+""+count+".jpg")
Next
;Body Textures
Loader("Please Wait","Loading bodies...")
For count=1 To no_bodies
 If count<10 Then affix$="0" Else affix$="" 
 tBody(count)=LoadTexture("costumes/bodies/body"+affix$+""+count+".jpg")
Next
;Arm Textures
Loader("Please Wait","Loading arms...")
For count=1 To no_arms
 If count<10 Then affix$="0" Else affix$="" 
 tArms(count)=LoadTexture("costumes/arms/arm"+affix$+""+count+".jpg")
Next
;Leg Textures
Loader("Please Wait","Loading legs...")
For count=1 To no_legs
 If count<10 Then affix$="0" Else affix$="" 
 tLegs(count)=LoadTexture("costumes/legs/legs"+affix$+""+count+".jpg")
Next
End Function

;iiiiiiiiiiiiiiiiiiiiiii ITEMS iiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiii
.Items
Cls : Text 50,50,"Loading item data..." : Flip
Global no_items=20,itemLim=50,items_available=21
Global itemSelection=items_available+3,itemLayout
;state
Dim i(itemLim)
Dim iType(itemLim)
Dim iX#(itemLim)
Dim iY#(itemLim)
Dim iZ#(itemLim)
Dim iA#(itemLim)
Dim iState(itemLim)
Dim iCarrier(itemLim)
Dim iBurning(itemLim)
Dim iFireChannel(itemLim)
Dim iAnim(itemLim)
Dim iAnimTim(itemLim)
Dim iGround#(itemLim)
Dim iScreen(itemLim)
Dim iOldScreen(itemLim)
;type
Dim iDir$(items_available)
Dim iDimX#(items_available)
Dim iDimZ#(items_available)
Dim iElevate#(items_available)
Dim iSound(items_available)
Dim iCarryY#(items_available,2)
Dim iCarryA#(items_available,2)
Dim iCarryDepth#(items_available)
Dim iDamage(items_available)
Dim iFlammable(items_available)
Dim iExplodable(items_available)
Dim iClimbable#(items_available)
Dim iStandard(items_available)
;DATA
Function LoadItems()
;brick wall
iDir$(0)="items/wall"
iSound(0)=sBrick
iDimX#(0)=12.5 : iDimZ#(0)=6 : iElevate#(0)=2
iCarryY#(0,0)=-1 : iCarryY#(0,1)=-1 : iCarryDepth#(0)=8
iCarryA#(0,0)=0 : iCarryA#(0,1)=0 : iStandard(0)=0
iDamage(0)=5 : iFlammable(0)=0 : iExplodable(0)=0 : iClimbable#(0)=0
;table
iDir$(1)="items/table"
iSound(1)=sWood
iDimX#(1)=20 : iDimZ#(1)=11 : iElevate#(1)=5
iCarryY#(1,0)=2 : iCarryY#(1,1)=10 : iCarryDepth#(1)=13
iCarryA#(1,0)=0 : iCarryA#(1,1)=0 : iStandard(1)=1 
iDamage(1)=4 : iFlammable(1)=1 : iExplodable(1)=0 : iClimbable#(1)=17
;armchair
iDir$(2)="items/armchair"
iSound(2)=sWood
iDimX#(2)=11.5 : iDimZ#(2)=11.5 : iElevate#(2)=5
iCarryY#(2,0)=1 : iCarryY#(2,1)=13 : iCarryDepth#(2)=13
iCarryA#(2,0)=0 : iCarryA#(2,1)=90 : iStandard(2)=0 
iDamage(2)=3 : iFlammable(2)=1 : iExplodable(2)=0 : iClimbable#(2)=0
;metal ladder
iDir$(3)="items/ladder"
iSound(3)=sMetal
iDimX#(3)=11 : iDimZ#(3)=7 : iElevate#(3)=4
iCarryY#(3,0)=1 : iCarryY#(3,1)=15 : iCarryDepth#(3)=9
iCarryA#(3,0)=0 : iCarryA#(3,1)=0 : iStandard(3)=1 
iDamage(3)=6 : iFlammable(3)=0 : iExplodable(3)=0 : iClimbable#(3)=34
;trash
iDir$(4)="items/trashcan"
iSound(4)=sTrash
iDimX#(4)=10.5 : iDimZ#(4)=10.5 : iElevate#(4)=5
iCarryY#(4,0)=1 : iCarryY#(4,1)=14 : iCarryDepth#(4)=10
iCarryA#(4,0)=0 : iCarryA#(4,1)=0 : iStandard(4)=1 
iDamage(4)=4 : iFlammable(4)=0 : iExplodable(4)=0 : iClimbable#(4)=22
;chair
iDir$(5)="items/chair"
iSound(5)=sMetal
iDimX#(5)=10 : iDimZ#(5)=11 : iElevate#(5)=1
iCarryY#(5,0)=5 : iCarryY#(5,1)=16 : iCarryDepth#(5)=10
iCarryA#(5,0)=90 : iCarryA#(5,1)=0 : iStandard(5)=1 
iDamage(5)=4 : iFlammable(5)=1 : iExplodable(5)=0 : iClimbable#(5)=12
;wooden crate
iDir$(6)="items/crate"
iSound(6)=sWood
iDimX#(6)=12 : iDimZ#(6)=12 : iElevate#(6)=5
iCarryY#(6,0)=1 : iCarryY#(6,1)=10 : iCarryDepth#(6)=14
iCarryA#(6,0)=0 : iCarryA#(6,1)=0 : iStandard(6)=1 
iDamage(6)=4 : iFlammable(6)=1 : iExplodable(6)=0 : iClimbable#(6)=18.5
;plant
iDir$(7)="items/plant"
iSound(7)=sMessy
iDimX#(7)=8 : iDimZ#(7)=8 : iElevate#(7)=1
iCarryY#(7,0)=1 : iCarryY#(7,1)=14 : iCarryDepth#(7)=8
iCarryA#(7,0)=0 : iCarryA#(7,1)=90 : iStandard(7)=1 
iDamage(7)=3 : iFlammable(7)=1 : iExplodable(7)=0 : iClimbable#(7)=0
;cupboard
iDir$(8)="items/cupboard"
iSound(8)=sWood
iDimX#(8)=16 : iDimZ#(8)=9 : iElevate#(8)=5
iCarryY#(8,0)=1 : iCarryY#(8,1)=12 : iCarryDepth#(8)=10
iCarryA#(8,0)=0 : iCarryA#(8,1)=0 : iStandard(8)=0
iDamage(8)=4 : iFlammable(8)=1 : iExplodable(8)=0 : iClimbable#(8)=18
;wooden ladder
iDir$(9)="items/ladder"
iSound(9)=sWood
iDimX#(9)=11 : iDimZ#(9)=7 : iElevate#(9)=4
iCarryY#(9,0)=1 : iCarryY#(9,1)=15 : iCarryDepth#(9)=9
iCarryA#(9,0)=0 : iCarryA#(9,1)=0 : iStandard(9)=1 
iDamage(9)=4 : iFlammable(9)=1 : iExplodable(9)=0 : iClimbable#(9)=34
;TV
iDir$(10)="items/TV"
iSound(10)=sElectric
iDimX#(10)=9 : iDimZ#(10)=8 : iElevate#(10)=2
iCarryY#(10,0)=10 : iCarryY#(10,1)=13 : iCarryDepth#(10)=6.5
iCarryA#(10,0)=0 : iCarryA#(10,1)=90 : iStandard(10)=1 
iDamage(10)=6 : iFlammable(10)=1 : iExplodable(10)=1 : iClimbable#(10)=11.5
;cam stand
iDir$(11)="items/camera"
iSound(11)=sElectric
iDimX#(11)=8 : iDimZ#(11)=8 : iElevate#(11)=2
iCarryY#(11,0)=1 : iCarryY#(11,1)=13 : iCarryDepth#(11)=7
iCarryA#(11,0)=45 : iCarryA#(11,1)=0 : iStandard(11)=1 
iDamage(11)=5 : iFlammable(11)=1 : iExplodable(11)=0 : iClimbable#(11)=0
;mdickie statue
iDir$(12)="items/mdlogo"
iSound(12)=sMetal
iDimX#(12)=18.5 : iDimZ#(12)=5 : iElevate#(12)=3
iCarryY#(12,0)=1 : iCarryY#(12,1)=13 : iCarryDepth#(12)=6
iCarryA#(12,0)=0 : iCarryA#(12,1)=0 : iStandard(12)=1 
iDamage(12)=5 : iFlammable(12)=1 : iExplodable(12)=0 : iClimbable#(12)=20
;glass pane
iDir$(13)="items/glass"
iSound(13)=sGlass
iDimX#(13)=11 : iDimZ#(13)=5 : iElevate#(13)=2
iCarryY#(13,0)=1 : iCarryY#(13,1)=-1 : iCarryDepth#(13)=5
iCarryA#(13,0)=0 : iCarryA#(13,1)=0 : iStandard(13)=0
iDamage(13)=6 : iFlammable(13)=0 : iExplodable(13)=0 : iClimbable#(13)=0
;glass crate
iDir$(14)="items/firmcrate"
iSound(14)=sGlass
iDimX#(14)=12 : iDimZ#(14)=12 : iElevate#(14)=4
iCarryY#(14,0)=1 : iCarryY#(14,1)=-1 : iCarryDepth#(14)=14
iCarryA#(14,0)=0 : iCarryA#(14,1)=0 : iStandard(14)=0 
iDamage(14)=6 : iFlammable(14)=0 : iExplodable(14)=0 : iClimbable#(14)=18.5
;wire crate
iDir$(15)="items/firmcrate"
iSound(15)=sTrash
iDimX#(15)=12 : iDimZ#(15)=12 : iElevate#(15)=4
iCarryY#(15,0)=1 : iCarryY#(15,1)=10 : iCarryDepth#(15)=14
iCarryA#(15,0)=0 : iCarryA#(15,1)=0 : iStandard(15)=0 
iDamage(15)=5 : iFlammable(15)=0 : iExplodable(15)=0 : iClimbable#(15)=18.5
;glass cabinet
iDir$(16)="items/cupboard"
iSound(16)=sWood
iDimX#(16)=16 : iDimZ#(16)=9 : iElevate#(16)=5
iCarryY#(16,0)=1 : iCarryY#(16,1)=12 : iCarryDepth#(16)=10
iCarryA#(16,0)=0 : iCarryA#(16,1)=0 : iStandard(16)=0
iDamage(16)=6 : iFlammable(16)=0 : iExplodable(16)=0 : iClimbable#(16)=18
;metal table
iDir$(17)="items/table"
iSound(17)=sMetal
iDimX#(17)=20 : iDimZ#(17)=11 : iElevate#(17)=5
iCarryY#(17,0)=2 : iCarryY#(17,1)=10 : iCarryDepth#(17)=13
iCarryA#(17,0)=0 : iCarryA#(17,1)=0 : iStandard(17)=1 
iDamage(17)=5 : iFlammable(17)=0 : iExplodable(17)=0 : iClimbable#(17)=17
;lamp
iDir$(18)="items/lamp"
iSound(18)=sMessy
iDimX#(18)=5 : iDimZ#(18)=5 : iElevate#(18)=2
iCarryY#(18,0)=1 : iCarryY#(18,1)=14 : iCarryDepth#(18)=6
iCarryA#(18,0)=45 : iCarryA#(18,1)=0 : iStandard(18)=1 
iDamage(18)=4 : iFlammable(18)=1 : iExplodable(18)=0 : iClimbable#(18)=0
;wooden frame
iDir$(19)="items/firmcrate"
iSound(19)=sWood
iDimX#(19)=12 : iDimZ#(19)=12 : iElevate#(19)=4
iCarryY#(19,0)=1 : iCarryY#(19,1)=13 : iCarryDepth#(19)=14
iCarryA#(19,0)=0 : iCarryA#(19,1)=0 : iStandard(19)=0 
iDamage(19)=4 : iFlammable(19)=1 : iExplodable(19)=0 : iClimbable#(19)=0
;railing
iDir$(20)="items/railing"
iSound(20)=sMetal
iDimX#(20)=13 : iDimZ#(20)=9 : iElevate#(20)=5
iCarryY#(20,0)=3 : iCarryY#(20,1)=13 : iCarryDepth#(20)=9
iCarryA#(20,0)=0 : iCarryA#(20,1)=0 : iStandard(20)=1 
iDamage(20)=4 : iFlammable(20)=1 : iExplodable(20)=0 : iClimbable#(20)=18
;announcer's desk
iDir$(21)="items/announce"
iSound(21)=sWood
iDimX#(21)=18 : iDimZ#(21)=9 : iElevate#(21)=5
iCarryY#(21,0)=3 : iCarryY#(21,1)=12 : iCarryDepth#(21)=11.75
iCarryA#(21,0)=0 : iCarryA#(21,1)=0 : iStandard(21)=1
iDamage(21)=4 : iFlammable(21)=1 : iExplodable(21)=0 : iClimbable#(21)=17
End Function

;wwwwwwwwwwwwwwwwwwwwwww WEAPONS wwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwww
.Weapons
Global no_weaps=20,orig_weaps,weapLim=60,weaps_available=30
Global no_weapLimbs=37,weapSelection=weaps_available+2
;state
Dim weap(weapLim)
Dim weapType(weapLim)
Dim weapX#(weapLim)
Dim weapY#(weapLim)
Dim weapZ#(weapLim)
Dim weapA#(weapLim)
Dim weapCarrier(weapLim)
Dim weapAnim(weapLim)
Dim weapAnimTim(weapLim)
Dim weapGround#(weapLim)
Dim weapFlight#(weapLim)
Dim weapFlySpeed#(weapLim)
Dim weapOldX#(weapLim)
Dim weapOldZ#(weapLim)
Dim weapHit(weapLim,playLim)
Dim weapBurning(weapLim)
Dim weapBurnt(weapLim)
Dim weapFireChannel(weapLim)
;type
Dim weapName$(weaps_available)
Dim weapDir$(weaps_available)
Dim weapLimb(weaps_available)
Dim weapSound(weaps_available)
Dim weapTex(weaps_available)
Dim weapDim#(weaps_available)
Dim weapDamage(weaps_available)
Dim weapFlammable(weaps_available)
Dim weapExplodable(weaps_available)
Dim weapStandard(weaps_available)
Dim weapCost(weaps_available)
;DATA
Function LoadWeapons()
weapName$(0)="None"
;2x4
weapName$(1)="Wooden 2x4" : weapDir$(1)="items/weapons/twobyfour.3ds"
weapLimb(1)=19 : weapSound(1)=sWoodImpact : weapTex(1)=tWood : weapStandard(1)=1
weapDim#(1)=10 : weapDamage(1)=3 : weapFlammable(1)=1 : weapExplodable(1)=0
weapCost(1)=50
;metal 2x4
weapName$(2)="Metal 2x4" : weapDir$(2)="items/weapons/twobyfour.3ds"
weapLimb(2)=19 : weapSound(2)=sMetalImpact : weapTex(2)=tMetal2 : weapStandard(2)=1
weapDim#(2)=10 : weapDamage(2)=4 : weapFlammable(2)=0 : weapExplodable(2)=0
weapCost(2)=75
;bat
weapName$(3)="Baseball Bat" : weapDir$(3)="items/weapons/bat.3ds"
weapLimb(3)=20 : weapSound(3)=sWoodImpact : weapTex(3)=tBat : weapStandard(3)=0
weapDim#(3)=10 : weapDamage(3)=3 : weapFlammable(3)=1 : weapExplodable(3)=0
weapCost(3)=50
;game (fed booker)
weapName$(4)="Federation Booker" : weapDir$(4)="items/weapons/game.3ds"
weapLimb(4)=21 : weapSound(4)=sImpact2 : weapTex(4)=tGame1 : weapStandard(4)=0
weapDim#(4)=8 : weapDamage(4)=1 : weapFlammable(4)=1 : weapExplodable(4)=0
weapCost(4)=15
;cane
weapName$(5)="Cane" : weapDir$(5)="items/weapons/cane.3ds"
weapLimb(5)=22 : weapSound(5)=sCaneImpact : weapTex(5)=tCane : weapStandard(5)=1
weapDim#(5)=12 : weapDamage(5)=2 : weapFlammable(5)=1 : weapExplodable(5)=0
weapCost(5)=50
;mic
weapName$(6)="Microphone" : weapDir$(6)="items/weapons/mic.3ds"
weapLimb(6)=23 : weapSound(6)=sMicImpact : weapTex(6)=tMic : weapStandard(6)=0
weapDim#(6)=8 : weapDamage(6)=2 : weapFlammable(6)=1 : weapExplodable(6)=0
weapCost(6)=100
;TNT
weapName$(7)="TNT" : weapDir$(7)="items/weapons/TNT.3ds"
weapLimb(7)=24 : weapSound(7)=sImpact1 : weapTex(7)=tTNT : weapStandard(7)=0
weapDim#(7)=8 : weapDamage(7)=1 : weapFlammable(7)=0 : weapExplodable(7)=1
weapCost(7)=1000
;camera
weapName$(8)="Camera" : weapDir$(8)="items/weapons/camera.3ds"
weapLimb(8)=25 : weapSound(8)=sImpact1 : weapTex(8)=tCamera : weapStandard(8)=1
weapDim#(8)=8 : weapDamage(8)=2 : weapFlammable(8)=0 : weapExplodable(8)=0
weapCost(8)=100
;game (MD show)
weapName$(9)="The MDickie Show" : weapDir$(9)="items/weapons/game.3ds"
weapLimb(9)=21 : weapSound(9)=sImpact2 : weapTex(9)=tGame2 : weapStandard(9)=0
weapDim#(9)=8 : weapDamage(9)=1 : weapFlammable(9)=1 : weapExplodable(9)=0
weapCost(9)=15
;knife
weapName$(10)="Dagger" : weapDir$(10)="items/weapons/dagger.3ds"
weapLimb(10)=26 : weapSound(10)=sSwordImpact : weapTex(10)=tDagger : weapStandard(10)=0
weapDim#(10)=8 : weapDamage(10)=4 : weapFlammable(10)=1 : weapExplodable(10)=0
weapCost(10)=100
;sword
weapName$(11)="Sword" : weapDir$(11)="items/weapons/sword.3ds"
weapLimb(11)=27 : weapSound(11)=sSwordImpact : weapTex(11)=tDagger : weapStandard(11)=0
weapDim#(11)=10 : weapDamage(11)=5 : weapFlammable(11)=1 : weapExplodable(11)=0
weapCost(11)=200
;hammer
weapName$(12)="Hammer" : weapDir$(12)="items/weapons/hammer.3ds"
weapLimb(12)=28 : weapSound(12)=sHammerImpact : weapTex(12)=tHammer : weapStandard(12)=0
weapDim#(12)=10 : weapDamage(12)=4 : weapFlammable(12)=1 : weapExplodable(12)=0
weapCost(12)=100
;extinguisher
weapName$(13)="Extinguisher" : weapDir$(13)="items/weapons/extinguisher.3ds"
weapLimb(13)=29 : weapSound(13)=sMetalImpact : weapTex(13)=tExting : weapStandard(13)=1
weapDim#(13)=10 : weapDamage(13)=3 : weapFlammable(13)=0 : weapExplodable(13)=2
weapCost(13)=200
;pipe
weapName$(14)="Metal Pipe" : weapDir$(14)="items/weapons/pipe.3ds"
weapLimb(14)=30 : weapSound(14)=sMetalImpact : weapTex(14)=tMetal1 : weapStandard(14)=1
weapDim#(14)=10 : weapDamage(14)=3 : weapFlammable(14)=0 : weapExplodable(14)=0
weapCost(14)=75
;beer bottle
weapName$(15)="Beer Bottle" : weapDir$(15)="items/weapons/bottle.3ds"
weapLimb(15)=31 : weapSound(15)=sBottleImpact : weapTex(15)=tBottle : weapStandard(15)=1
weapDim#(15)=8 : weapDamage(15)=3 : weapFlammable(15)=0 : weapExplodable(15)=3
weapCost(15)=20
;knucks
weapName$(16)="Brass Knucks" : weapDir$(16)="items/weapons/knucks.3ds"
weapLimb(16)=32 : weapSound(16)=sSwordImpact : weapTex(16)=tGold : weapStandard(16)=0
weapDim#(16)=6 : weapDamage(16)=3 : weapFlammable(16)=1 : weapExplodable(16)=0
weapCost(16)=75
;gauntlet
weapName$(17)="Gauntlet" : weapDir$(17)="items/weapons/glove.3ds"
weapLimb(17)=33 : weapSound(17)=sMetalImpact : weapTex(17)=tMetal3 : weapStandard(17)=0
weapDim#(17)=8 : weapDamage(17)=3 : weapFlammable(17)=1 : weapExplodable(17)=0
weapCost(17)=50
;boxing glove
weapName$(18)="Boxing Glove" : weapDir$(18)="items/weapons/glove.3ds"
weapLimb(18)=33 : weapSound(18)=sImpact2 : weapTex(18)=tGlove : weapStandard(18)=0
weapDim#(18)=8 : weapDamage(18)=0 : weapFlammable(18)=1 : weapExplodable(18)=0
weapCost(18)=15
;tape
weapName$(19)="Video Tape" : weapDir$(19)="items/weapons/game.3ds"
weapLimb(19)=21 : weapSound(19)=sCaneImpact : weapTex(19)=tTape : weapStandard(19)=1
weapDim#(19)=8 : weapDamage(19)=2 : weapFlammable(19)=1 : weapExplodable(19)=0
weapCost(19)=15
;briefcase
weapName$(20)="Briefcase" : weapDir$(20)="items/weapons/case.3ds"
weapLimb(20)=34 : weapSound(20)=sImpact3 : weapTex(20)=tCase : weapStandard(20)=1
weapDim#(20)=10 : weapDamage(20)=3 : weapFlammable(20)=1 : weapExplodable(20)=0
weapCost(20)=75
;green light sabre
weapName$(21)="Lazer Sword" : weapDir$(21)="items/weapons/sword.3ds"
weapLimb(21)=27 : weapSound(21)=sLaserImpact : weapTex(21)=tSabreA : weapStandard(21)=0
weapDim#(21)=10 : weapDamage(21)=5 : weapFlammable(21)=0 : weapExplodable(21)=0
weapCost(21)=250
;glass bottle
weapName$(22)="Water Bottle" : weapDir$(22)="items/weapons/bottle.3ds"
weapLimb(22)=31 : weapSound(22)=sBottleImpact : weapTex(22)=tWater : weapStandard(22)=1
weapDim#(22)=8 : weapDamage(22)=3 : weapFlammable(22)=0 : weapExplodable(22)=4
weapCost(22)=20
;steel chair
weapName$(23)="Steel Chair" : weapDir$(23)="items/weapons/board.3ds"
weapLimb(23)=35 : weapSound(23)=sMetal : weapTex(23)=tChair : weapStandard(23)=1
weapDim#(23)=14 : weapDamage(23)=4 : weapFlammable(23)=0 : weapExplodable(23)=0
weapCost(23)=200
;metal sheet
weapName$(24)="Metal Sheet" : weapDir$(24)="items/weapons/board.3ds"
weapLimb(24)=35 : weapSound(24)=sMetal : weapTex(24)=tMetal1 : weapStandard(24)=0
weapDim#(24)=14 : weapDamage(24)=4 : weapFlammable(24)=0 : weapExplodable(24)=0
weapCost(24)=175
;wire board
weapName$(25)="Wire Board" : weapDir$(25)="items/weapons/board.3ds"
weapLimb(25)=35 : weapSound(25)=sTrash : weapTex(25)=tCage3 : weapStandard(25)=0
weapDim#(25)=14 : weapDamage(25)=4 : weapFlammable(25)=0 : weapExplodable(25)=0
weapCost(25)=175
;wooden board
weapName$(26)="Wooden Board" : weapDir$(26)="items/weapons/board.3ds"
weapLimb(26)=35 : weapSound(26)=sWood : weapTex(26)=tCrate : weapStandard(26)=1
weapDim#(26)=14 : weapDamage(26)=3 : weapFlammable(26)=1 : weapExplodable(26)=0
weapCost(26)=150
;ring bell
weapName$(27)="Ring Bell" : weapDir$(27)="items/weapons/bell.3ds"
weapLimb(27)=36 : weapSound(27)=sBellImpact : weapTex(27)=tBell : weapStandard(27)=1
weapDim#(27)=9 : weapDamage(27)=4 : weapFlammable(27)=0 : weapExplodable(27)=0
weapCost(27)=100
;world title
weapName$(28)="World Title Belt" : weapDir$(28)="items/weapons/belt.3ds"
weapLimb(28)=37 : weapSound(28)=sImpact2 : weapTex(28)=tBeltWorld : weapStandard(28)=0
weapDim#(28)=9 : weapDamage(28)=3 : weapFlammable(28)=0 : weapExplodable(28)=0
weapCost(28)=1000
;inter title
weapName$(29)="Inter Title Belt" : weapDir$(29)="items/weapons/belt.3ds"
weapLimb(29)=37 : weapSound(29)=sImpact2 : weapTex(29)=tBeltInter : weapStandard(29)=0
weapDim#(29)=9 : weapDamage(29)=3 : weapFlammable(29)=0 : weapExplodable(29)=0
weapCost(29)=1000
;tag title
weapName$(30)="Tag Title Belt" : weapDir$(30)="items/weapons/belt.3ds"
weapLimb(30)=37 : weapSound(30)=sImpact2 : weapTex(30)=tBeltTag : weapStandard(30)=0
weapDim#(30)=9 : weapDamage(30)=3 : weapFlammable(30)=0 : weapExplodable(30)=0
weapCost(30)=1000
End Function

;xxxxxxxxxxxxxxxxxxxxxxx EXPLOSIONS xxxxxxxxxxxxxxxxxxxxxxxxxx
.Particles
Cls : Text 50,50,"Loading particle data..." : Flip
Global no_explodes=3,exploder
Dim ex(no_explodes)
Dim exX#(no_explodes)
Dim exY#(no_explodes)
Dim exZ#(no_explodes)
Dim exA#(no_explodes)
Dim exTim(no_explodes)
Dim exOut(no_explodes)
Dim exType(no_explodes)
Dim exAlpha#(no_explodes)
;blood
Global no_parts=50,parter
Dim part(no_parts)
Dim partX#(no_parts)
Dim partY#(no_parts)
Dim partZ#(no_parts)
Dim partA#(no_parts)
Dim partType(no_parts)
Dim partTim(no_parts)
Dim partAlpha#(no_parts)
;pools
Global no_pools=10,pooler
Dim pool(no_pools)
Dim poolX#(no_pools)
Dim poolY#(no_pools)
Dim poolZ#(no_pools)
Dim poolA#(no_pools)
Dim poolSz#(no_pools)
Dim poolAlpha#(no_pools)

;ttttttttttttttttttttttttttttttttttt TEXT tttttttttttttttttttttttttttttttt
.Texty
Cls : Text 50,50,"Loading text values..." : Flip
;marque
Global marColour,marScript$,marX#,marY#
;////////// OPTIONS ////////////
Dim textDiff$(6)
textDiff$(0)="Very Easy"
textDiff$(1)="Easy"
textDiff$(2)="Average"
textDiff$(3)="Hard"
textDiff$(4)="Very Hard"
textDiff$(5)="Extremely Hard"
;////// CAMERAS /////////////////
;camera names
Dim textCam$(no_cams)
textCam$(0)="Manual (I,J,K,L,Y,H)"
textCam$(1)="Head Shot"
textCam$(2)="Intimate"
textCam$(3)="Worm's Eye View"
textCam$(4)="Lowered"
textCam$(5)="Angled"
textCam$(6)="Sideways"
textCam$(7)="Behind"
textCam$(8)="Normal"
textCam$(9)="Normal (Static)"
textCam$(10)="Raised"
textCam$(11)="Raised (Static)"
textCam$(12)="Raised Far"
textCam$(13)="High and Far"
textCam$(14)="Distant Centre"
textCam$(15)="Distant Angled"
textCam$(16)="Fan's View"
textCam$(17)="Announcer's View"
textCam$(18)="Referee's View"
textCam$(19)="First Person"
textCam$(20)="Bird's Eye View"
textCam$(21)="Building Plan"
textCam$(22)="Distant Static"
textCam$(23)="Spontaneous"
textCam$(no_cams)="Contain All"
;/////// CHARACTERIZATION //////////
;face/heel
Dim textHeel$(2)
textHeel$(0)="Face"
textHeel$(1)="Heel"
;model names
Dim textModel$(no_models)
textModel$(1)="Thin"
textModel$(2)="Normal"
textModel$(3)="Baggy"
textModel$(4)="Muscular"
textModel$(5)="Plump"
textModel$(6)="Obese"
textModel$(7)="Female"
textModel$(8)="Female Skirt"
textModel$(9)="Male Skirt"
textModel$(10)="Big Jaw"
;disabilities
Dim textDisability$(no_disabilities)
textDisability$(0)="None"
textDisability$(1)="Severed Hand"
textDisability$(2)="Severed Arm"
textDisability$(3)="Missing Arm"
textDisability$(4)="No Arms!"
textDisability$(5)="Severed Foot"
textDisability$(6)="Severed Leg"
textDisability$(7)="Missing Leg!"
textDisability$(8)="War Torn!"
;hair styles
Dim textHair$(no_hstyles)
textHair$(0)="Bald"
textHair$(1)="Balding"
textHair$(2)="Receding"
textHair$(3)="Normal"
textHair$(4)="Fringe"
textHair$(5)="Quiff"
textHair$(6)="Thick"
textHair$(7)="Afro"
textHair$(8)="Spikey"
textHair$(9)="Mohican"
textHair$(10)="Full"
textHair$(11)="Bald w/Ponytail"
textHair$(12)="Balding w/Ponytail"
textHair$(13)="Receding w/Ponytail"
textHair$(14)="Normal w/Ponytail"
textHair$(15)="Fringe w/Ponytail"
textHair$(16)="Quiff w/Ponytail"
textHair$(17)="Thick w/Ponytail"
textHair$(18)="Mohican w/Ponytail"
textHair$(19)="Bald w/Length"
textHair$(20)="Balding w/Length"
textHair$(21)="Receding w/Length"
textHair$(22)="Normal w/Length"
textHair$(23)="Fringe w/Length"
textHair$(24)="Quiff w/Length"
textHair$(25)="Thick w/Length"
textHair$(26)="Mohican w/Length"
;hair limbs
Global no_hairLimbs=12
Dim textHairLimb$(no_hairLimbs)
textHairLimb$(1)="Hair"
textHairLimb$(2)="H_Fringe"
textHairLimb$(3)="H_Quiff"
textHairLimb$(4)="H_Afro"
textHairLimb$(5)="H_Full"
textHairLimb$(6)="H_Mohawk"
textHairLimb$(7)="H_Bald"
textHairLimb$(8)="H_Pony"
textHairLimb$(9)="LongHair"
textHairLimb$(10)="H_Recede"
textHairLimb$(11)="H_Thick"
textHairLimb$(12)="H_Spiky"
;hats
Dim textHat$(no_hats)
textHat$(0)="None"
textHat$(1)="Coloured Hat"
textHat$(2)="Black Cap A"
textHat$(3)="Coloured Cap A"
textHat$(4)="Black Cap B"
textHat$(5)="Coloured Cap B"
textHat$(6)="Horns"
textHat$(7)="Black Hat"
;specs
Dim textSpecs$(no_specs)
textSpecs$(0)="None"
textSpecs$(1)="Spectacles"
textSpecs$(2)="Coloured Specs"
textSpecs$(3)="Coloured Shades"
textSpecs$(4)="Solid Shades"
textSpecs$(5)="Dark Shades"
;entrance lights
Dim textLight$(no_lights)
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
;//////// MATCH SETUP ///////////
;on/off
Dim textOnOff$(1)
textOnOff$(0)="Off"
textOnOff$(1)="On"
;on/off
Dim textCount$(1)
textCount$(0)="Ignore"
textCount$(1)="Count"
;match type
Dim textAim$(5)
textAim$(0)="Aimless"
textAim$(1)="First Fall Wins"
textAim$(2)="Best of Three"
textAim$(3)="Ironman"
textAim$(4)="Last Fall Wins"
textAim$(5)="Elimination"
;match rules
Dim textRules$(5)
textRules$(0)="Hardcore"
textRules$(1)="Normal"
textRules$(2)="Strict"
;teams
Dim textTeams$(2)
textTeams$(0)="Individuals"
textTeams$(1)="Teams"
textTeams$(2)="Tag Teams"
;championships
Dim textChamps$(6)
textChamps$(0)="Ignore"
textChamps$(1)="Acknowledge"
textChamps$(2)="Crown New World"
textChamps$(3)="Crown New Inter"
textChamps$(4)="Crown New Tags"
textChamps$(5)="Hair vs Hair!"
textChamps$(6)="Loser Leaves Town!"
;///// GIMMICK SETUP ///////////
;cages
Dim textCage$(6)
textCage$(0)="Off"
textCage$(1)="Wire Mesh"
textCage$(2)="Steel Bars"
textCage$(3)="Black Steel"
textCage$(4)="Blue Steel"
textCage$(5)="Coloured Steel"
textCage$(6)="Perspex"
;rope types
Dim textRopeType$(5)
textRopeType$(0)="Normal"
textRopeType$(1)="Barbed Wire!"
textRopeType$(2)="Electrified!"
textRopeType$(3)="Burning!"
;items selections
Dim textItems$(items_available+3)
textItems$(0)="Random"
textItems$(1)="Wooden Tables"
textItems$(2)="Armchairs"
textItems$(3)="Metal Ladders"
textItems$(4)="Trash Cans"
textItems$(5)="Fold-up Chairs"
textItems$(6)="Wooden Crates"
textItems$(7)="Plants"
textItems$(8)="Cupboards"
textItems$(9)="Wooden Ladders"
textItems$(10)="TV Monitors"
textItems$(11)="Cameras"
textItems$(12)="MDickie Logos"
textItems$(13)="Panes of Glass"
textItems$(14)="Glass Crates"
textItems$(15)="Wire Crates"
textItems$(16)="Glass Cabinets"
textItems$(17)="Metal Tables"
textItems$(18)="Lamps"
textItems$(19)="Wooden Frames"
textItems$(20)="Roadblocks"
textItems$(21)="Announce Tables"
textItems$(items_available+1)="Brick Walls"
textItems$(items_available+2)="One of Each"
textItems$(items_available+3)="Standard"
;weapom selections
Dim textWeaps$(weaps_available+2)
textWeaps$(0)="Random"
textWeaps$(1)="Wooden 2x4's"
textWeaps$(2)="Metal 2x4's"
textWeaps$(3)="Baseball Bats"
textWeaps$(4)="Game Boxes"
textWeaps$(5)="Wooden Canes"
textWeaps$(6)="Microphones"
textWeaps$(7)="TNT"
textWeaps$(8)="Cameras"
textWeaps$(9)="Video Tapes"
textWeaps$(10)="Daggers"
textWeaps$(11)="Swords"
textWeaps$(12)="Hammers"
textWeaps$(13)="Fire Extinguishers"
textWeaps$(14)="Metal Pipes"
textWeaps$(15)="Beer Bottles"
textWeaps$(16)="Brass Knucks"
textWeaps$(17)="Gauntlets"
textWeaps$(18)="Boxing Gloves"
textWeaps$(19)="Bricks"
textWeaps$(20)="Briefcases"
textWeaps$(21)="Lazer Swords"
textWeaps$(22)="Water Bottles"
textWeaps$(23)="Steel Chairs"
textWeaps$(24)="Metal Sheets"
textWeaps$(25)="Wire Boards"
textWeaps$(26)="Wooden Boards"
textWeaps$(27)="Ring Bells"
textWeaps$(28)="World Title Belts"
textWeaps$(29)="Inter Title Belts"
textWeaps$(30)="Tag Title Belts"
textWeaps$(weaps_available+1)="One of Each"
textWeaps$(weaps_available+2)="Standard"
;item layouts
Dim textLayout$(5)
textLayout$(0)="Standard"
textLayout$(1)="Random"
textLayout$(2)="Inside Ring"
textLayout$(3)="Surrounding Ring"
textLayout$(4)="In Aisle Way"
textLayout$(5)="Backstage"
;/////// ARENA SETUP //////////
;arena
Dim textArena$(no_arenas)
textArena$(0)="MPire Stadium"
textArena$(1)="Dirty Stadium"
textArena$(2)="Dark Stadium"
textArena$(3)="Wooden Stadium"
textArena$(4)="Red Brick Hall"
textArena$(5)="Concrete Hall"
textArena$(6)="Dark Hall"
textArena$(7)="Wooden Hall"
textArena$(8)="Leisure Centre"
textArena$(9)="Desert Hall"
textArena$(10)="Outside (Concrete)"
textArena$(11)="Outside (Yard)"
textArena$(12)="Outside (Beach)"
textArena$(13)="Randomized!"
;atmos
Dim textAtmos$(no_atmos)
textAtmos$(0)="None"
textAtmos$(1)="Fade to Black"
textAtmos$(2)="Bright"
textAtmos$(3)="Dusty"
textAtmos$(4)="Creamy"
textAtmos$(5)="Orange"
textAtmos$(6)="Cola Red"
textAtmos$(7)="Purple Haze"
textAtmos$(8)="Sky Blue"
textAtmos$(9)="Dirty Purple"
textAtmos$(10)="Thick Fog!"
textAtmos$(11)="Dim"
textAtmos$(12)="Pitch Dark"
textAtmos$(13)="Red Tint"
textAtmos$(14)="Green Tint"
textAtmos$(15)="Blue Tint"
textAtmos$(16)="Random!"
;crowd
Dim textCrowd$(5)
textCrowd$(0)="Empty"
textCrowd$(1)="Intimate"
textCrowd$(2)="Sold-Out!"
;apron
Dim textApron$(5)
textApron$(0)="Blank"
textApron$(1)="TV"
textApron$(2)="PPV"
textApron$(3)="Tribute"
textApron$(4)="Charity"
textApron$(5)="Inter-Promotional"
;canvas
Dim textCanvas$(5)
textCanvas$(0)="Grey"
textCanvas$(1)="Blue"
textCanvas$(2)="Cream"
textCanvas$(3)="Federation Specific"
textCanvas$(4)="Wrestling MPire"
;ropes
Dim textRopes$(no_ropes)
textRopes$(0)="Red, White & Blue"
textRopes$(1)="Red"
textRopes$(2)="Blue"
textRopes$(3)="Black"
textRopes$(4)="White"
textRopes$(5)="MDickie"
textRopes$(6)="Black, White & Yellow"
textRopes$(7)="Green, White & Brown"
textRopes$(8)="Red, White & Green"
;matting
Dim textMatting$(5)
textMatting$(0)="None"
textMatting$(1)="White"
textMatting$(2)="Black"
textMatting$(3)="Blue"
textMatting$(4)="Brown"
;////// LIFE //////////
;weeks
Dim textWeek$(4)
textWeek$(1)="1st week"
textWeek$(2)="2nd week"
textWeek$(3)="3rd week"
textWeek$(4)="4th week"
;months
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
;contract clauses
Dim textClauseImage$(3)
textClauseImage$(0)="No control"
textClauseImage$(1)="Changes must be paid for"
textClauseImage$(2)="Full control with no cost!"
Dim textClausePerform$(3)
textClausePerform$(0)="Losses & no-shows are unpaid"
textClausePerform$(1)="Losses & no-shows are 50% less"
textClausePerform$(2)="Unconditional pay!"
Dim textClauseHealth$(3)
textClauseHealth$(0)="No cover"
textClauseHealth$(1)="50% cover"
textClauseHealth$(2)="100% cover!"
Dim textClauseTrain$(3)
textClauseTrain$(0)="No assistance"
textClauseTrain$(1)="50% paid for"
textClauseTrain$(2)="100% paid for!"
;training
Dim textCourse$(6)
textCourse$(0)="Nothing"
textCourse$(1)="Strength"
textCourse$(2)="Skill"
textCourse$(3)="Agility"
textCourse$(4)="Stamina"
textCourse$(5)="Toughness"
textCourse$(6)="Everything"
;GENDER ISSUES
Global g
Dim He$(2),Him$(2),His$(2)
He$(0)="He"
He$(1)="She"
He$(2)="You"
Him$(0)="him"
Him$(1)="her"
Him$(2)="you"
His$(0)="His"
His$(1)="Her"
His$(2)="Your"