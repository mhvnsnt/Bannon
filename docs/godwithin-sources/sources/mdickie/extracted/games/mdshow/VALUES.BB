;----------------------------------------------------------------------------------------
;MDICKIE SHOW VALUES
;----------------------------------------------------------------------------------------

;CONSTANTS
.Options
Const FPS=30
Global foc,charfoc,keytim,paused
Global filein,fileout,saver,loader
Global result,newRating,slot,game=1 ;0=exhibition, 1=story
Dim gamActive(3)
Dim gamRating(3)
Dim gamLives(3)
Dim gamTopic(3)
Dim gamPlayed(3,31)
Global completed
;match state
Global no_plays,no_guests,no_inters,no_chars,chosen
Global matchtim,matchstate ;0=delay, 1=entrances, 2=promo, 3=playing, 4=over
Global teams=0,matchtype=1 ;1=KO, 2=injury, 3=OTT, 4=any
Global enterer,winner,player,host,guysleft,guysleft1,guysleft2,multiplayer
;options
Global optHealth=1,maxHealth,optHost=1 ;(0=auto, 1=character)
Global optMeters=1,optAutoFoc=1,optTired=15,optCrowd=1
Global optCage=0,optAtmos,optLight=0 ;0=Normal, 1=Cartoon, 2=Realistic
Global optCensor=1,optSubtitles=1,optBlood=1,optFX=1,optLimbs=1
Global optDiff=5 ;0=Very Easy, 1=Easy, 2=Normal, 3=Hard, 4=Very Hard, 5=unfair
Global optVideo,optDetail=2 ;0=minimal, 1=normal, 2=go nuts!
Global optRes ;0=320, 1=640, 2=800, 3=1028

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
Key$(42)="Left Shift" : Key$(43)="\" : Key$(44)="Z" : Key$(45)="X" : Key$(46)="C" : Key$(47)="V"
Key$(48)="B" : Key$(49)="N" : Key$(50)="M" : Key$(51)="," : Key$(52)="." : Key$(53)="/"
Key$(54)="Right Shift" : Key$(56)="Left Alt" : Key$(157)="Right Ctrl" : Key$(184)="Right Alt"
Key$(57)="Space" : Key$(200)="Cursor Up" : Key$(208)="Cursor Down" 
Key$(203)="Cursor Left" : Key$(205)="Cursor Right"

;ssssssssssssssss SOUNDS ssssssssssssssssssssssssssssssss
.Sfx
;variables
Global chJingle,chJingleVol#,chSample
Global sJingle
Global sStep1
Global sStep2
Global sImpact
Global sShuffle
Global sSwing
Global sBleed
Global sFall
Global sFire
Global sBurn
Global sBlaze
Global sDud
Global sExplode
Global sSample,sCalls
Global sKiss,sCough
Dim sPain(5)
Dim sHit(5)
Global chCrowd
Dim sCrowd(15)
Global sWood
Global sMetal
Global sTrash
Global sMessy
Global sBrick
Global sElectric
Global sGlass
Global sWoodImpact
Global sCaneImpact
Global sMetalImpact
Global sMicImpact
Global sSwordImpact
Global sHammerImpact
Global sLaserImpact
Global sBottleImpact
Global sImpact1
Global sImpact2
Global sImpact3
Global sImpact4
;function
Function LoadSounds()
 sJingle=LoadSound("sfx/jingle.wav")
 sStep1=LoadSound("sfx/step01.wav")
 sStep2=LoadSound("sfx/step02.wav")
 sImpact=LoadSound("sfx/impact.wav")
 sShuffle=LoadSound("sfx/shuffle.wav")
 sSwing=LoadSound("sfx/swing.wav")
 sBleed=LoadSound("sfx/bleed.wav")
 sFall=LoadSound("sfx/fall.wav")
 sFire=LoadSound("sfx/fire_loop.wav")
 sBurn=LoadSound("sfx/fire_ignite.wav")
 sBlaze=LoadSound("sfx/fire_blaze.wav")
 sDud=LoadSound("sfx/fire_dud.wav")
 sExplode=LoadSound("sfx/explode.wav")
 sSample=LoadSound("speech/sample.wav")
 sCalls=LoadSound("speech/calls.wav")
 sKiss=LoadSound("sfx/kiss.wav")
 sCough=LoadSound("sfx/cough.wav")
 sPain(1)=LoadSound("sfx/pain1.wav")
 sPain(2)=LoadSound("sfx/pain2.wav")
 sPain(3)=LoadSound("sfx/pain3.wav")
 sPain(4)=LoadSound("sfx/pain4.wav")
 sHit(1)=LoadSound("sfx/hit1.wav")
 sHit(2)=LoadSound("sfx/hit2.wav")
 sHit(3)=LoadSound("sfx/hit3.wav")
 sHit(4)=LoadSound("sfx/hit4.wav")
 sHit(5)=LoadSound("sfx/hit5.wav")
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
 sImpact1=LoadSound("sfx/impact_generic1.wav")
 sImpact2=LoadSound("sfx/impact_generic2.wav")
 sImpact3=LoadSound("sfx/impact_generic3.wav")
 sImpact4=LoadSound("sfx/impact_generic4.wav")
End Function

;////////////////////////////// PROMOS //////////////////////////////
.Promos
Global promo,promoStage,promoDelay,promoTim,promoDuration
Dim played(4)
Dim reacted(4)
Dim chLine(4)
Dim sLine(4)
;DATA
Global no_promos=35
Dim promoTitle$(no_promos)
Dim promoDir$(no_promos)
Dim promoSummary$(no_promos,2)
Dim promoLineTim(no_promos,4) ;real length X >>>30.3<<<
Dim promoHeel(no_promos)
Dim promoWeapA(no_promos)
Dim promoWeapB(no_promos)
Dim promoCharA(no_promos)
Dim promoCharB(no_promos)
Dim promoGesture(no_promos,4)
Dim promoUnlocked(no_promos)
promoTitle$(0)="None"
;//////////////////////
promoTitle$(1)="Police Force or Police FARCE?"
promoDir$(1)="robbery"
promoSummary$(1,1)="Let down by the boys in blue"
promoSummary$(1,2)="Fed up with moaning taxpayers"
promoHeel(1)=2
promoLineTim(1,1)=955
promoLineTim(1,2)=751
promoLineTim(1,3)=791
promoLineTim(1,4)=464
promoGesture(1,1)=2
promoGesture(1,2)=4
promoGesture(1,3)=1
promoGesture(1,4)=4
promoWeapA(1)=0 : promoWeapB(1)=0
promoCharA(1)=8 : promoCharB(1)=2
;//////////////////////
promoTitle$(2)="Romantic Abnormalities!"
promoDir$(2)="beastiality"
promoSummary$(2,1)="Disturbed by husband's sexual preference"
promoSummary$(2,2)="Too much 'horse play'?"
promoHeel(2)=2
promoLineTim(2,1)=773
promoLineTim(2,2)=882
promoLineTim(2,3)=727
promoLineTim(2,4)=704
promoGesture(2,1)=1
promoGesture(2,2)=4
promoGesture(2,3)=3
promoGesture(2,4)=2
promoWeapA(2)=0 : promoWeapB(2)=0
promoCharA(2)=9 : promoCharB(2)=8
;//////////////////////
promoTitle$(3)="Extreme Homophobia!"
promoDir$(3)="homophobia"
promoSummary$(3,1)="Threatened by homophobic neighbour"
promoSummary$(3,2)="'God created Adam and Eve - not Adam and STEVE!'"
promoHeel(3)=2
promoLineTim(3,1)=691
promoLineTim(3,2)=530
promoLineTim(3,3)=505
promoLineTim(3,4)=712
promoGesture(3,1)=1
promoGesture(3,2)=2
promoGesture(3,3)=3
promoGesture(3,4)=4
promoWeapA(3)=0 : promoWeapB(3)=0
promoCharA(3)=35 : promoCharB(3)=4
;//////////////////////
promoTitle$(4)="Out of the Closet?"
promoDir$(4)="closet"
promoSummary$(4,1)="Gay-dar is on high alert"
promoSummary$(4,2)="Macho smoke screen?"
promoHeel(4)=2
promoLineTim(4,1)=612
promoLineTim(4,2)=394
promoLineTim(4,3)=281
promoLineTim(4,4)=379
promoGesture(4,1)=1
promoGesture(4,2)=3
promoGesture(4,3)=8
promoGesture(4,4)=4
promoWeapA(4)=0 : promoWeapB(4)=15
promoCharA(4)=35 : promoCharB(4)=4
;//////////////////////
promoTitle$(5)="Gimme The Loot!"
promoDir$(5)="gangsters"
promoSummary$(5,1)="Short-changed and short-tempered"
promoSummary$(5,2)="Mo money, mo problems"
promoHeel(5)=2
promoLineTim(5,1)=478
promoLineTim(5,2)=420
promoLineTim(5,3)=430
promoLineTim(5,4)=364
promoGesture(5,1)=1
promoGesture(5,2)=7
promoGesture(5,3)=3
promoGesture(5,4)=6
promoWeapA(5)=16 : promoWeapB(5)=20
promoCharA(5)=22 : promoCharB(5)=20
;//////////////////////
promoTitle$(6)="Get a Life!"
promoDir$(6)="getalife"
promoSummary$(6,1)="Hedonistic lifestyle"
promoSummary$(6,2)="Boring housemate?"
promoHeel(6)=1
promoLineTim(6,1)=697
promoLineTim(6,2)=524
promoLineTim(6,3)=727
promoLineTim(6,4)=132
promoGesture(6,1)=7
promoGesture(6,2)=1
promoGesture(6,3)=2
promoGesture(6,4)=4
promoWeapA(6)=0 : promoWeapB(6)=0
promoCharA(6)=12 : promoCharB(6)=11
;//////////////////////
promoTitle$(7)="Hit & Run Fathers"
promoDir$(7)="hit&run"
promoSummary$(7,1)="Struggling single mother"
promoSummary$(7,2)="Irresponsible father?"
promoHeel(7)=2
promoLineTim(7,1)=341
promoLineTim(7,2)=416
promoLineTim(7,3)=231
promoLineTim(7,4)=348
promoGesture(7,1)=9
promoGesture(7,2)=6
promoGesture(7,3)=3
promoGesture(7,4)=4
promoWeapA(7)=0 : promoWeapB(7)=15
promoCharA(7)=24 : promoCharB(7)=3
;//////////////////////
promoTitle$(8)="The Kid Is Not My Son!"
promoDir$(8)="paternity"
promoSummary$(8,1)="Suspects wife has been cheating"
promoSummary$(8,2)="Likes to spread his seed"
promoHeel(8)=2
promoLineTim(8,1)=515
promoLineTim(8,2)=231
promoLineTim(8,3)=598
promoLineTim(8,4)=424
promoGesture(8,1)=6
promoGesture(8,2)=7
promoGesture(8,3)=1
promoGesture(8,4)=3
promoWeapA(8)=0 : promoWeapB(8)=0
promoCharA(8)=36 : promoCharB(8)=3
;//////////////////////
promoTitle$(9)="Friends of Mass Destruction"
promoDir$(9)="politics"
promoSummary$(9,1)="Wants to go to war again"
promoSummary$(9,2)="'Think before you act!'"
promoHeel(9)=1
promoLineTim(9,1)=455
promoLineTim(9,2)=430
promoLineTim(9,3)=667
promoLineTim(9,4)=545
promoGesture(9,1)=2
promoGesture(9,2)=6
promoGesture(9,3)=1
promoGesture(9,4)=6
promoWeapA(9)=7 : promoWeapB(9)=0
promoCharA(9)=19 : promoCharB(9)=20
;//////////////////////
promoTitle$(10)="United States of Insolence?"
promoDir$(10)="teaching"
promoSummary$(10,1)="Fed up with American students"
promoSummary$(10,2)="Fed up with British teachers"
promoHeel(10)=2
promoLineTim(10,1)=606
promoLineTim(10,2)=455
promoLineTim(10,3)=667
promoLineTim(10,4)=628
promoGesture(10,1)=6
promoGesture(10,2)=7
promoGesture(10,3)=2
promoGesture(10,4)=1
promoWeapA(10)=0 : promoWeapB(10)=4
promoCharA(10)=33 : promoCharB(10)=29
;//////////////////////
promoTitle$(11)="Maniacal Villains"
promoDir$(11)="villain"
promoSummary$(11,1)="Secret agent!"
promoSummary$(11,2)="Wanted criminal!"
promoHeel(11)=2
promoLineTim(11,1)=175
promoLineTim(11,2)=451
promoLineTim(11,3)=284
promoLineTim(11,4)=470
promoGesture(11,1)=1
promoGesture(11,2)=4
promoGesture(11,3)=8
promoGesture(11,4)=2
promoWeapA(11)=0 : promoWeapB(11)=7
promoCharA(11)=20 : promoCharB(11)=10
;//////////////////////
promoTitle$(12)="Abusive Parents"
promoDir$(12)="beatings"
promoSummary$(12,1)="Beaten as a child"
promoSummary$(12,2)="Abusive father"
promoHeel(12)=2
promoLineTim(12,1)=1171
promoLineTim(12,2)=697
promoLineTim(12,3)=636
promoLineTim(12,4)=651
promoGesture(12,1)=3
promoGesture(12,2)=4
promoGesture(12,3)=1
promoGesture(12,4)=2
promoWeapA(12)=0 : promoWeapB(12)=3
promoCharA(12)=17 : promoCharB(12)=21
;//////////////////////
promoTitle$(13)="YOU'RE FIRED!"
promoDir$(13)="fired"
promoSummary$(13,1)="'Don't cross the boss!'"
promoSummary$(13,2)="Job hangs in the balance"
promoHeel(13)=1
promoLineTim(13,1)=591
promoLineTim(13,2)=485
promoLineTim(13,3)=868
promoLineTim(13,4)=879
promoGesture(13,1)=6
promoGesture(13,2)=3
promoGesture(13,3)=2
promoGesture(13,4)=4
promoWeapA(13)=0 : promoWeapB(13)=0
promoCharA(13)=22 : promoCharB(13)=6
;//////////////////////
promoTitle$(14)="Transvestite Confessions!"
promoDir$(14)="transvestite"
promoSummary$(14,1)="Lost his friend to the 'other side'"
promoSummary$(14,2)="Discovered his feminine side"
promoHeel(14)=1
promoLineTim(14,1)=647
promoLineTim(14,2)=671
promoLineTim(14,3)=530
promoLineTim(14,4)=551
promoGesture(14,1)=2
promoGesture(14,2)=1
promoGesture(14,3)=3
promoGesture(14,4)=4
promoWeapA(14)=15 : promoWeapB(14)=0
promoCharA(14)=4 : promoCharB(14)=1 
;//////////////////////
promoTitle$(15)="Who Wears The Trousers?"
promoDir$(15)="machowoman"
promoSummary$(15,1)="Never used to be a man"
promoSummary$(15,2)="Wants the WOMAN he married"
promoHeel(15)=2
promoLineTim(15,1)=303
promoLineTim(15,2)=756
promoLineTim(15,3)=756
promoLineTim(15,4)=258
promoGesture(15,1)=7
promoGesture(15,2)=3
promoGesture(15,3)=2
promoGesture(15,4)=4
promoWeapA(15)=0 : promoWeapB(15)=0
promoCharA(15)=32 : promoCharB(15)=22
;//////////////////////
promoTitle$(16)="Stalkers"
promoDir$(16)="stalking"
promoSummary$(16,1)="Tired of unwanted attention"
promoSummary$(16,2)="'Let's be friends!'"
promoHeel(16)=2
promoLineTim(16,1)=515
promoLineTim(16,2)=160
promoLineTim(16,3)=584
promoLineTim(16,4)=280
promoGesture(16,1)=1
promoGesture(16,2)=8
promoGesture(16,3)=2
promoGesture(16,4)=4
promoWeapA(16)=0 : promoWeapB(16)=0
promoCharA(16)=37 : promoCharB(16)=38
;//////////////////////
promoTitle$(17)="Descrimination At Work"
promoDir$(17)="descrimination"
promoSummary$(17,1)="Tret like an invalid"
promoSummary$(17,2)="Prefers able-bodied employees"
promoHeel(17)=2
promoLineTim(17,1)=345
promoLineTim(17,2)=667
promoLineTim(17,3)=189
promoLineTim(17,4)=464
promoGesture(17,1)=5
promoGesture(17,2)=2
promoGesture(17,3)=5
promoGesture(17,4)=4
promoWeapA(17)=0 : promoWeapB(17)=15
promoCharA(17)=18 : promoCharB(17)=12
;//////////////////////
promoTitle$(18)="Rise Of The Robots!"
promoDir$(18)="robots"
promoSummary$(18,1)="Fears mechanical neighbour"
promoSummary$(18,2)="'I'm not a robot!'"
promoHeel(18)=1
promoLineTim(18,1)=734
promoLineTim(18,2)=252
promoLineTim(18,3)=758
promoLineTim(18,4)=345
promoGesture(18,1)=2
promoGesture(18,2)=5
promoGesture(18,3)=1
promoGesture(18,4)=5
promoWeapA(18)=0 : promoWeapB(18)=0
promoCharA(18)=40 : promoCharB(18)=18
;//////////////////////
promoTitle$(19)="Computer Love"
promoDir$(19)="computerlove"
promoSummary$(19,1)="Losing his touch?"
promoSummary$(19,2)="Mechanical Machismo!"
promoHeel(19)=1
promoLineTim(19,1)=606
promoLineTim(19,2)=303
promoLineTim(19,3)=333
promoLineTim(19,4)=295
promoGesture(19,1)=7
promoGesture(19,2)=5
promoGesture(19,3)=1
promoGesture(19,4)=5
promoWeapA(19)=0 : promoWeapB(19)=0
promoCharA(19)=3 : promoCharB(19)=18
;//////////////////////
promoTitle$(20)="UFO's Uncovered"
promoDir$(20)="ufo"
promoSummary$(20,1)="Prisoner of politics"
promoSummary$(20,2)="Deceiving the public"
promoHeel(20)=2
promoLineTim(20,1)=461
promoLineTim(20,2)=515
promoLineTim(20,3)=314
promoLineTim(20,4)=418
promoGesture(20,1)=1
promoGesture(20,2)=3
promoGesture(20,3)=1
promoGesture(20,4)=4
promoWeapA(20)=21 : promoWeapB(20)=7
promoCharA(20)=23 : promoCharB(20)=19
;//////////////////////
promoTitle$(21)="Public Proposals!"
promoDir$(21)="proposal"
promoSummary$(21,1)="Gonna pop the question!"
promoSummary$(21,2)="Here comes the bride..."
promoHeel(21)=1
promoLineTim(21,1)=485
promoLineTim(21,2)=385
promoLineTim(21,3)=475
promoLineTim(21,4)=341
promoGesture(21,1)=2
promoGesture(21,2)=3
promoGesture(21,3)=6
promoGesture(21,4)=9
promoWeapA(21)=16 : promoWeapB(21)=0
promoCharA(21)=36 : promoCharB(21)=26
;//////////////////////
promoTitle$(22)="Desperate Brides"
promoDir$(22)="scorned"
promoSummary$(22,1)="Hasn't got a clue"
promoSummary$(22,2)="Gonna get her man?"
promoHeel(22)=2
promoLineTim(22,1)=232
promoLineTim(22,2)=470
promoLineTim(22,3)=317
promoLineTim(22,4)=411
promoGesture(22,1)=7
promoGesture(22,2)=9
promoGesture(22,3)=8
promoGesture(22,4)=3
promoWeapA(22)=0 : promoWeapB(22)=16
promoCharA(22)=37 : promoCharB(22)=39
;//////////////////////
promoTitle$(23)="Thug Life"
promoDir$(23)="ghetto"
promoSummary$(23,1)="Disappointed in his friend"
promoSummary$(23,2)="Rough, rugged and raw outlaw"
promoHeel(23)=2
promoLineTim(23,1)=697
promoLineTim(23,2)=742
promoLineTim(23,3)=401
promoLineTim(23,4)=894
promoGesture(23,1)=2
promoGesture(23,2)=1
promoGesture(23,3)=3
promoGesture(23,4)=1
promoWeapA(23)=0 : promoWeapB(23)=10
promoCharA(23)=30 : promoCharB(23)=31
;//////////////////////
promoTitle$(24)="Celebrity Privacy"
promoDir$(24)="privacy"
promoSummary$(24,1)="Frustrated by media intrusion"
promoSummary$(24,2)="'They've got to expect it'"
promoHeel(24)=2
promoLineTim(24,1)=631
promoLineTim(24,2)=636
promoLineTim(24,3)=887
promoLineTim(24,4)=477
promoGesture(24,1)=1
promoGesture(24,2)=2
promoGesture(24,3)=3
promoGesture(24,4)=4
promoWeapA(24)=6 : promoWeapB(24)=8
promoCharA(24)=16 : promoCharB(24)=12
;//////////////////////
promoTitle$(25)="Sibling Rivalry"
promoDir$(25)="competition"
promoSummary$(25,1)="'Nothing compares to me'"
promoSummary$(25,2)="Fed up with competitive brother"
promoHeel(25)=1
promoLineTim(25,1)=525
promoLineTim(25,2)=768
promoLineTim(25,3)=558
promoLineTim(25,4)=394
promoGesture(25,1)=1
promoGesture(25,2)=8
promoGesture(25,3)=2
promoGesture(25,4)=3
promoWeapA(25)=0 : promoWeapB(25)=0
promoCharA(25)=7 : promoCharB(25)=6
;//////////////////////
promoTitle$(26)="Asylum Seekers"
promoDir$(26)="asylum"
promoSummary$(26,1)="Stranger in his own country"
promoSummary$(26,2)="Milking England for all it's worth?"
promoHeel(26)=2
promoLineTim(26,1)=458
promoLineTim(26,2)=295
promoLineTim(26,3)=597
promoLineTim(26,4)=351
promoGesture(26,1)=2
promoGesture(26,2)=7
promoGesture(26,3)=1
promoGesture(26,4)=4
promoWeapA(26)=0 : promoWeapB(26)=20
promoCharA(26)=38 : promoCharB(26)=5
;//////////////////////
promoTitle$(27)="Fight Club"
promoDir$(27)="fightclub"
promoSummary$(27,1)="Looking for a fight!"
promoSummary$(27,2)="Hard fist seeks hard head"
promoHeel(27)=1
promoLineTim(27,1)=689
promoLineTim(27,2)=385
promoLineTim(27,3)=363
promoLineTim(27,4)=353
promoGesture(27,1)=7
promoGesture(27,2)=1
promoGesture(27,3)=8
promoGesture(27,4)=3
promoWeapA(27)=0 : promoWeapB(27)=0
promoCharA(27)=40 : promoCharB(27)=32
;//////////////////////
promoTitle$(28)="Culture Shock"
promoDir$(28)="culture"
promoSummary$(28,1)="Disgusted by violent media"
promoSummary$(28,2)="'It's just entertainment'"
promoHeel(28)=2
promoLineTim(28,1)=621
promoLineTim(28,2)=364
promoLineTim(28,3)=768
promoLineTim(28,4)=546
promoGesture(28,1)=6
promoGesture(28,2)=7
promoGesture(28,3)=2
promoGesture(28,4)=3
promoWeapA(28)=0 : promoWeapB(28)=0
promoCharA(28)=33 : promoCharB(28)=34
;//////////////////////
promoTitle$(29)="King of the Ring"
promoDir$(29)="wrestling"
promoSummary$(29,1)="'Wrestler's are fakers!'"
promoSummary$(29,2)="Mountain of muscle"
promoHeel(29)=1
promoLineTim(29,1)=614
promoLineTim(29,2)=582
promoLineTim(29,3)=500
promoLineTim(29,4)=576
promoGesture(29,1)=1
promoGesture(29,2)=2
promoGesture(29,3)=1
promoGesture(29,4)=1
promoWeapA(29)=18 : promoWeapB(29)=0
promoCharA(29)=17 : promoCharB(29)=15
;//////////////////////
promoTitle$(30)="Nudist or Rudist?"
promoDir$(30)="nudist"
promoSummary$(30,1)="Annoyed by exhibitionists"
promoSummary$(30,2)="How's it hangin'?"
promoHeel(30)=1
promoLineTim(30,1)=1051
promoLineTim(30,2)=1030
promoLineTim(30,3)=439
promoLineTim(30,4)=309
promoGesture(30,1)=2
promoGesture(30,2)=4
promoGesture(30,3)=7
promoGesture(30,4)=9
promoWeapA(30)=0 : promoWeapB(30)=0
promoCharA(30)=4 : promoCharB(30)=25
;//////////////////////
promoTitle$(31)="Heaven & Hell"
promoDir$(31)="heaven"
promoSummary$(31,1)="Master of the Universe"
promoSummary$(31,2)="Leader of the 'opposition'"
promoHeel(31)=2
promoLineTim(31,1)=992
promoLineTim(31,2)=1173
promoLineTim(31,3)=757
promoLineTim(31,4)=925
promoGesture(31,1)=6
promoGesture(31,2)=2
promoGesture(31,3)=8
promoGesture(31,4)=4
promoWeapA(31)=0 : promoWeapB(31)=0
promoCharA(31)=28 : promoCharB(31)=27
;//////////////////////
promoTitle$(32)="MDickie: The Show-Off"
promoDir$(32)="intro"
promoSummary$(32,1)="Hates one-man-show-OFFs"
promoSummary$(32,2)="Fears for the future"
promoHeel(32)=1
promoLineTim(32,1)=614
promoLineTim(32,2)=582
promoLineTim(32,3)=500
promoLineTim(32,4)=576
promoGesture(32,1)=1
promoGesture(32,2)=1
promoGesture(32,3)=1
promoGesture(32,4)=1
promoWeapA(32)=0 : promoWeapB(32)=0
promoCharA(32)=4 : promoCharB(32)=8
;//////////////////////
promoTitle$(33)="MDickie: The Sell-Out"
promoDir$(33)="demo"
promoSummary$(33,1)="Wants everything for nothing"
promoSummary$(33,2)="What's 'publishing'?"
promoHeel(33)=1
promoLineTim(33,1)=614
promoLineTim(33,2)=582
promoLineTim(33,3)=500
promoLineTim(33,4)=576
promoGesture(33,1)=1
promoGesture(33,2)=1
promoGesture(33,3)=1
promoGesture(33,4)=1
promoWeapA(33)=0 : promoWeapB(33)=0
promoCharA(33)=4 : promoCharB(33)=8
;//////////////////////
promoTitle$(34)="Viewer's Choice"
promoDir$(34)="custom"
promoSummary$(34,1)=""
promoSummary$(34,2)=""
promoHeel(34)=2
promoLineTim(34,1)=614
promoLineTim(34,2)=582
promoLineTim(34,3)=500
promoLineTim(34,4)=576
promoGesture(34,1)=1
promoGesture(34,2)=1
promoGesture(34,3)=1
promoGesture(34,4)=1
promoWeapA(34)=0 : promoWeapB(34)=0
promoCharA(34)=0 : promoCharB(34)=0
;//////////////////////
promoTitle$(35)="Gobbledygook!"
promoDir$(35)="custom"
promoSummary$(35,1)=""
promoSummary$(35,2)=""
promoHeel(35)=2
promoLineTim(35,1)=614
promoLineTim(35,2)=582
promoLineTim(35,3)=500
promoLineTim(35,4)=576
promoGesture(35,1)=1
promoGesture(35,2)=1
promoGesture(35,3)=1
promoGesture(35,4)=1
promoWeapA(35)=0 : promoWeapB(35)=0
promoCharA(35)=0 : promoCharB(35)=0

;pppppppppppppppppp PLAYER ARRAYS ppppppppppppppppppppppppp
.Player
Global playLim=10
Dim p(playLim)
Dim pChar(playLim)
Dim pHeel(playLim)
Dim pTeam(playLim)
Dim pJob(playLim) ;0=fighter,1=host,2=friend
Dim pX#(playLim)
Dim pY#(playLim)
Dim pZ#(playLim)
Dim pOldX#(playLim)
Dim pOldY#(playLim)
Dim pOldZ#(playLim)
Dim pFoc(playLim)
Dim pFocTim(playLim)
Dim pXA#(playLim)
Dim pYA#(playLim)
Dim pZA#(playLim)
Dim pTA#(playLim)
Dim pReady(playLim)
Dim pState(playLim)
Dim pOldState(playLim)
Dim pFoc(playLim)
Dim pFriction(playLim)
Dim pStepTim(playLim)
Dim pRunUp(playLim)
Dim pHealth(playLim)
Dim pHP(playLim)
Dim pDT(playLim)
Dim pDazeTim(playLim)
Dim pGrappling(playLim)
Dim pGrappler(playLim)
Dim pCarrying(playLim)
Dim pHolding(playLim)
Dim pFalling(playLim)
Dim pFlight#(playLim)
Dim pFlySpeed#(playLim)
Dim pGround#(playLim)
Dim pBloody(playLim)
Dim pScarred(playLim,18)
Dim pInjured(playLim)
Dim pStatue(playLim)
Dim pBurning(playLim)
Dim pFireChannel(playLim)
;promos
Dim pSpeaking(playLim)
Dim pSpeak(playLim)
Dim pGesture(playLim)
Dim pSitting(playLim)
Dim pRemark(playLim,2)
Dim pRemark(playLim,2)
Dim chRemark(playLim)
;atts
Dim pName$(playLim)
Dim pVoice(playLim)
Dim pSpeed#(playLim)
Dim pDefSpeed#(playLim)
Dim pStr(playLim)
Dim pSkl(playLim)
Dim pAgl(playLim)
Dim pHeat(playLim)
Dim pSpecial(playLim)
Dim pSprite(playLim)
Dim pSpriteX#(playLim)
Dim pSpriteY#(playLim)
Dim pSpriteZ#(playLim)
;matchstate
Dim pRefVerdict(playLim)
Dim pRefVictim(playLim)
Dim pEliminated(playLim)
Dim pChecked(playLim)
Dim pTouched(playLim)
;AI
Dim pTemp(playLim) ;a personal temporary value
Dim pOut(playLim)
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
Dim pProjZ#(playLim)
Dim pOldProjX#(playLim)
Dim pOldProjZ#(playLim)
Dim pExcusedWorld(playLim)
Dim pExcusedEdge(playLim)
Dim pExcusedPlays(playLim)
Dim pExcusedItems(playLim)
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
;animation
Dim pAnim(playLim)
Dim pAnimTim(playLim)
Dim Seq(320)

;ccccccccccccccccccc CREATION cccccccccccccccccccccccccccc
.Chars
Global charLimit=56,no_defaults=41
Global no_models=9,no_hairs=25
Global clipTex=1,clipR=255,clipG=255,clipB=255
;character data
Dim pLimb(playLim,35)
Dim pLimbIntact(playLim,18)
Dim charTex(charLimit,18)
Dim charTexR(charLimit,18)
Dim charTexG(charLimit,18)
Dim charTexB(charLimit,18)
Dim charName$(charLimit)
Dim charModel(charLimit)
Dim charHair(charLimit)
Dim charHat(charLimit)
Dim charHatR(charLimit)
Dim charHatG(charLimit)
Dim charHatB(charLimit)
Dim charSpecs(charLimit)
Dim charSpecsR(charLimit)
Dim charSpecsG(charLimit)
Dim charSpecsB(charLimit)
Dim charVoice(charLimit)
Dim charPhoto(charLimit)
Dim charThumbnail(charLimit)
Dim charSelected(charLimit)
;atts
Dim charStr(charLimit)
Dim charSkl(charLimit)
Dim charAgl(charLimit)
Dim charPunch(charLimit)
Dim charKick(charLimit)
Dim charBigAttack(charLimit)
Dim charRunAttack(charLimit)
Dim charFlyAttack(charLimit)
Dim charStomp(charLimit)
Dim charCrush(charLimit)
Dim charStance(charLimit)
Dim charWalk(charLimit)
Dim charTaunt(charLimit)
Dim charTauntX(charLimit)
;moves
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
Dim charMovX(charLimit)

;--------------- MOVES --------------------------
.Moves
;grappling moves
Global no_moves=31
Dim movAnim(no_moves)
Dim movName$(no_moves)
movAnim(0)=0
movName$(0)="None"
movAnim(1)=10
movName$(1)="Upper Attack"
movAnim(2)=11
movName$(2)="Lower Attack"
movAnim(3)=13
movName$(3)="Running Attack"
movAnim(4)=14
movName$(4)="Big Attack"
movAnim(5)=110
movName$(5)="Throw"
movAnim(6)=111
movName$(6)="Powerbomb"
movAnim(7)=112
movName$(7)="Spear"
movAnim(8)=113
movName$(8)="Headlock Punch"
movAnim(9)=115
movName$(9)="Body Slam"
movAnim(10)=114
movName$(10)="Press Slam"
movAnim(11)=116
movName$(11)="Back Body Drop"
movAnim(12)=117
movName$(12)="Push"
movAnim(13)=118
movName$(13)="Headbutt"
movAnim(14)=119
movName$(14)="Groin Kick"
movAnim(15)=120
movName$(15)="Snapmare"
movAnim(16)=121
movName$(16)="Belly-to-Belly Slam"
movAnim(17)=123
movName$(17)="Belly-to-Belly Suplex"
movAnim(18)=122
movName$(18)="Stunner"
movAnim(19)=124
movName$(19)="DDT"
movAnim(20)=125
movName$(20)="Hurricanranna"
movAnim(21)=126
movName$(21)="Backbreaker"
movAnim(22)=127
movName$(22)="Powerslam"
movAnim(23)=128
movName$(23)="Hug of Death"
movAnim(24)=129
movName$(24)="Throat Toss"
movAnim(25)=130
movName$(25)="Big Chokeslam"
movAnim(26)=131
movName$(26)="Shallow Chokeslam"
movAnim(27)=132
movName$(27)="Leg Trip"
movAnim(28)=133
movName$(28)="Slingshot"
movAnim(29)=134
movName$(29)="Side Slam"
movAnim(30)=135
movName$(30)="Bulldog"
movAnim(31)=136
movName$(31)="Kiss of Death"
;punches
Global no_punches=3
Dim punchName$(no_punches)
punchName$(1)="Hook"
punchName$(2)="Slap"
punchName$(3)="Jab"
;kicks
Global no_kicks=2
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
;big attacks
Global no_bigs=4
Dim bigName$(no_bigs)
Dim bigSpeed#(no_bigs)
Dim bigTravel#(no_bigs)
Dim bigImpactTim(no_bigs)
Dim bigRange(no_bigs)
Dim bigDuration(no_bigs)
Dim bigStyle(no_bigs) ;0=body impact, 1=weapon impact
bigName$(1)="Axe Handle"
bigSpeed#(1)=2.5 : bigTravel#(1)=0.4 : bigImpactTim(1)=20
bigRange(1)=4 : bigDuration(1)=45 : bigStyle(1)=1
bigName$(2)="Uppercut"
bigSpeed#(2)=2.8 : bigTravel#(2)=0.2 : bigImpactTim(2)=17
bigRange(2)=4 : bigDuration(2)=38 : bigStyle(2)=1
bigName$(3)="Side Kick"
bigSpeed#(3)=2.75 : bigTravel#(3)=0.2 : bigImpactTim(3)=18
bigRange(3)=5 : bigDuration(3)=40 : bigStyle(3)=0
bigName$(4)="Flying Kick"
bigSpeed#(4)=2.75 : bigTravel#(4)=0.6 : bigImpactTim(4)=20
bigRange(4)=5 : bigDuration(4)=40 : bigStyle(4)=0
;running attacks
Global no_runs=4
Dim runName$(no_runs)
Dim runSpeed#(no_runs)
Dim runTravel#(no_runs)
Dim runTravelTim(no_runs)
Dim runImpactTim(no_runs)
Dim runRange(no_runs)
Dim runDuration(no_runs)
Dim runStyle(no_runs) ;0=body impact, 1=weapon impact
runName$(1)="Clothesline"
runSpeed#(1)=1.7 : runTravel#(1)=0.5 : runTravelTim(1)=20
runRange(1)=3 : runImpactTim(1)=14 : runDuration(1)=38 : runStyle(1)=1
runName$(2)="Forearm"
runSpeed#(2)=1.7 : runTravel#(2)=0.5 : runTravelTim(2)=20
runRange(2)=2 : runImpactTim(2)=13 : runDuration(2)=37 : runStyle(2)=1
runName$(3)="Body Tackle"
runSpeed#(3)=2 : runTravel#(3)=0.6 : runTravelTim(3)=32
runRange(3)=2 : runImpactTim(3)=15 : runDuration(3)=36 : runStyle(3)=1
runName$(4)="Flying Kick"
runSpeed#(4)=2.6 : runTravel#(4)=0.75 : runTravelTim(4)=35
runRange(4)=5 : runImpactTim(4)=20 : runDuration(4)=43 : runStyle(4)=0
;flying attacks
Global no_flys=5
Dim flyName$(no_flys)
Dim flySpeed#(no_flys)
Dim flyImpactTim(no_flys)
Dim flyRange(no_flys)
Dim flyDuration(no_flys)
Dim flyStyle(no_flys) ;0=body impact, 1=weapon impact
flyName$(1)="Clothesline"
flySpeed#(1)=1.2 : flyRange(1)=3 : flyStyle(1)=1
flyName$(2)="Forearm"
flySpeed#(2)=1.2 : flyRange(2)=3 : flyStyle(2)=1
flyName$(3)="Body Tackle"
flySpeed#(3)=1.3 : flyRange(3)=3 : flyStyle(3)=1
flyName$(4)="Axe Handle"
flySpeed#(4)=2.8 : flyRange(4)=4 : flyStyle(4)=1
flyName$(5)="Flying Kick"
flySpeed#(5)=2.1 : flyRange(5)=5 : flyStyle(5)=0
;stomps
Global no_stomps=2
Dim stompName$(no_stomps)
stompName$(1)="Stomp"
stompName$(2)="Kick"
;crushes
Global no_crushes=3
Dim crushName$(no_crushes)
Dim crushSpeed#(no_crushes)
Dim crushImpactTim(no_crushes)
Dim crushDuration(no_crushes)
Dim crushStyle(no_crushes) ;0=body impact, 1=weapon impact
crushName$(1)="Knee Drop"
crushSpeed#(1)=2 : crushImpactTim(1)=22
crushDuration(1)=50 : crushStyle(1)=0
crushName$(2)="Ground Punch"
crushSpeed#(2)=2.5 : crushImpactTim(2)=18
crushDuration(2)=40 : crushStyle(2)=1
crushName$(3)="Splash"
crushSpeed#(3)=1.5 : crushImpactTim(3)=30
crushDuration(3)=65 : crushStyle(3)=0
;stances
Global no_stances=5
Dim stanceName$(no_stances)
stanceName$(1)="Pensive"
stanceName$(2)="Fighter"
stanceName$(3)="Tall"
stanceName$(4)="Spastic"
stanceName$(5)="Martial Arts"
;walks
Global no_walks=5
Dim walkName$(no_walks)
walkName$(1)="Pensive"
walkName$(2)="Fighter"
walkName$(3)="Stroll"
walkName$(4)="Spastic"
walkName$(5)="Martial Arts"
;taunts
Global no_taunts=13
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
tauntName$(9)="Just Bring It!"
tauntSpeed#(9)=1.5 : tauntLength(9)=73
tauntName$(10)="Calm Down!"
tauntSpeed#(10)=1.5 : tauntLength(10)=80
tauntName$(11)="Exasperated"
tauntSpeed#(11)=1.2 : tauntLength(11)=87
tauntName$(12)="Shake Fist"
tauntSpeed#(12)=1.5 : tauntLength(12)=66
tauntName$(13)="Look Around"
tauntSpeed#(13)=1 : tauntLength(13)=130

;wwwwwwwwwwwwwwwwwwwww WORLD ARRAYS wwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwww
.World
Global arena,stage=1,no_stages=9
Global vidScreen,vid,oldVid
Global arenaWall,arenaGround,arenaStage,arenaOutside=1
Global cage,cageX#,cageY#,cageZ#,cagetim
Global wGround#,wStage#
Global wNorth#,wSouth#,wEast#,wWest#
Global no_blocks
Dim wBlockX1#(15)
Dim wBlockX2#(15)
Dim wBlockZ1#(15)
Dim wBlockZ2#(15)
Dim wBlockY1#(15)
Dim wBlockY2#(15)
Dim wBlockCam(15)
Dim camExcusedBlock(15)
;camera
Global camtim,no_cams=19
Global cam,camFoc,camPoint,camPivot
Global camType,camSpeed#,camAlpha#
Global camExcusedBlocks
Global camX#,camY#,camZ#
Global camTX#,camTY#,camTZ#
Global camOldX#,camOldY#,camOldZ#
Global camXA#,camYA#,camZA#
Global camTemper,camTempFoc,camOldFoc
Global light,lightX#,lightY#,lightZ#
Global lightAmbR,lightAmbG,lightAmbB
Global lightFogR,lightFogG,lightFogB
;dummy pivot
Global dummy,tester
;ghost logs
Dim Ghosted(10)

;////////////////// RELOADABLE MEDIA ////////////////////////////
.Gfx
;2d variables
Global gTile,gMDickie2,gLogo1,gLogo2
Global gTVLogo,gCamera
Global gColour,gShortcuts
Global gNew,gBlackout,gPortrait
Global gHeadlineA,gHeadlineB,gArticle,gArticleEnd
Global gScale,gScaler,gNewTopic
Global gArrowUp,gArrowDown
;role icons
Global gIconGuest1
Global gIconGuest2
Global gIconHost
Global gIconMouth
Global gNameBar
Global gCharBack
Global gHalo
Global gDevil
Global gChairFrame
Global gTape
Dim gDisgraced(3)
Dim gStar(5)
Dim gStage(no_stages)
Dim gTopic(35)
;texture variables
Global tExplosion
Global tFoam
Global tWood
Global tBat
Global tMetal1
Global tMetal2
Global tMetal3
Global tGame
Global tCane
Global tMic
Global tTNT
Global tTape
Global tCamera
Global tDagger
Global tHammer
Global tExting
Global tGold
Global tBottle
Global tGlove
Global tBrick
Global tSabreA
Global tCase
Global tGlass
Global tShards1
Global tShards2
Global tCrowder
Global tCage
Global tSkyDay
Global tSkyNight
Global tBlackCap
Global tBlankCap
Dim tSpeak(5)
Dim tBlood(5)
Dim tScar(6)
Dim tFlames(2)
Dim tWall(10)
Dim tGround(10)
Dim tStage(3)
Dim tVideo(10)
Global no_tex=197
Dim tex(no_tex)
;!!!!!!!!!!!!!! DO IT !!!!!!!!!!!!!!!!
Function LoadImages()
;fonts
font1=LoadFont("helvetica",15,1,0,0)
font2=LoadFont("helvetica",20,1,0,0)
font3=LoadFont("helvetica",28,1,0,0)
font4=LoadFont("helvetica",36,1,0,0)
;gggggggggggggg 2D GRAPHICS gggggggggggggggggggggggg
gTile=LoadImage("gfx\tile.bmp")
gMDickie2=LoadImage("gfx\mdlogo2.bmp")
MaskImage gMDickie2,255,0,255
gLogo1=LoadImage("gfx\logo01.bmp")
gLogo2=LoadImage("gfx\logo02.bmp")
gTVLogo=LoadImage("gfx\logo03.bmp")
MaskImage gTVLogo,255,0,255
gCamera=LoadImage("gfx\camera.bmp")
MaskImage gCamera,255,0,255
gColour=LoadImage("gfx\colour.bmp")
MaskImage gColour,255,0,255
gShortcuts=LoadImage("gfx\shortcuts.bmp")
MaskImage gShortcuts,255,0,255
gNew=LoadImage("gfx\new.bmp")
MaskImage gNew,105,0,0
gBlackout=LoadImage("gfx\blackout.bmp")
MaskImage gBlackout,255,0,255
gPortrait=LoadImage("gfx\character.jpg")
gArticle=LoadImage("gfx\article.png")
MaskImage gArticle,255,0,255
gScale=LoadImage("gfx\scale.bmp")
MaskImage gScale,255,0,255
gScaler=LoadImage("gfx\scaler.bmp")
MaskImage gScaler,255,0,255
gNewTopic=LoadImage("gfx\newtopic.bmp")
MaskImage gNewTopic,255,0,255
gArrowUp=LoadImage("gfx\arrowA.bmp")
MaskImage gArrowUp,255,0,255
gArrowDown=LoadImage("gfx\arrowB.bmp")
MaskImage gArrowDown,255,0,255
;accusations
For count=0 To 2
 gDisgraced(count)=LoadImage("gfx/articles/loss"+count+".jpg")
 MaskImage gDisgraced(count),255,255,255
Next
gDisgraced(3)=LoadImage("gfx/articles/timeup.jpg")
MaskImage gDisgraced(3),255,255,255
;role icons
gIconGuest1=LoadImage("gfx\icon_chair1.bmp")
MaskImage gIconGuest1,255,0,255
gIconGuest2=LoadImage("gfx\icon_chair2.bmp")
MaskImage gIconGuest2,255,0,255
gIconHost=LoadImage("gfx\icon_host.bmp")
MaskImage gIconHost,255,0,255
gIconMouth=LoadImage("gfx\icon_mouth.bmp")
MaskImage gIconMouth,255,0,255
gNameBar=LoadImage("gfx\namebar.bmp")
MaskImage gNameBar,255,0,255
gCharBack=LoadImage("gfx\charback.jpg")
gHalo=LoadImage("gfx\halo.bmp")
gDevil=LoadImage("gfx\devil.bmp")
gChairFrame=LoadImage("gfx\chair_frame.bmp")
MaskImage gChairFrame,255,0,255
gTape=LoadImage("gfx\tape.bmp")
MaskImage gTape,255,0,255
;stars
For count=1 To 5
 gStar(count)=LoadImage("gfx\star"+count+".bmp")
 MaskImage gStar(count),255,0,255
Next
;stage shots
gStage(0)=LoadImage("world/shots/cage.bmp")
For count=1 To no_stages
 gStage(count)=LoadImage("world/shots/stage"+count+".jpg")
Next
;topic images
For count=1 To no_promos
 gTopic(count)=LoadImage("world/videos/video_topic"+count+".jpg")
Next
End Function

;///////// TEXTURES ///////////////
Function LoadTextures()
;speech
tSpeak(0)=LoadTexture("textures/speech/speak00.bmp")
tSpeak(1)=LoadTexture("textures/speech/speak01.bmp")
tSpeak(2)=LoadTexture("textures/speech/speak02.bmp")
tSpeak(3)=LoadTexture("textures/speech/speak03.bmp")
tSpeak(4)=LoadTexture("textures/speech/speak04.bmp")
;blood
tBlood(1)=LoadTexture("textures/blood/bloodmask01.bmp")
tBlood(2)=LoadTexture("textures/blood/bloodmask02.bmp")
tBlood(3)=LoadTexture("textures/blood/bloodmask03.bmp")
tScar(1)=LoadTexture("textures/blood/scarmask01.bmp")
tScar(2)=LoadTexture("textures/blood/scarmask02.bmp")
tScar(3)=LoadTexture("textures/blood/scarmask03.bmp")
tScar(4)=LoadTexture("textures/blood/scarmask04.bmp")
tScar(5)=LoadTexture("textures/blood/scarmask05.bmp")
tScar(6)=LoadTexture("textures/blood/scarmask06.bmp")
;flames
tFlames(0)=LoadTexture("items/coal.bmp")
tFlames(1)=LoadTexture("items/burner1.bmp")
tFlames(2)=LoadTexture("items/burner2.bmp")
tExplosion=LoadTexture("items/exploder.jpg")
tFoam=LoadTexture("items/foam.jpg")
;weapons
tWood=LoadTexture("items/textures/wood.jpg")
tBat=LoadTexture("items/textures/bat.jpg")
tMetal1=LoadTexture("items/textures/metal01.jpg")
tMetal2=LoadTexture("items/textures/metal02.jpg")
tMetal3=LoadTexture("items/textures/metal03.jpg")
tGame=LoadTexture("items/textures/game.jpg")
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
tGlove=LoadTexture("items/textures/glove.jpg")
tBrick=LoadTexture("items/textures/brick.jpg")
tSabreA=LoadTexture("items/textures/sabreA.jpg")
tCase=LoadTexture("items/textures/case.jpg")
;item variations
tGlass=LoadTexture("items/glass.jpg")
tShards1=LoadTexture("items/textures/glass_broken.bmp",4)
tShards2=LoadTexture("items/textures/glass_broken2.bmp",4)
;arena
tCrowder=LoadTexture("world/studio/crowders.bmp",4)
tCage=LoadTexture("world/cage/cage.bmp",4)
tSkyDay=LoadTexture("world/textures/sky_day.jpg")
tSkyNight=LoadTexture("world/textures/sky_night.jpg")
tBlackCap=LoadTexture("model/bodies/capA.jpg")
tBlankCap=LoadTexture("model/bodies/capB.jpg")
tWall(1)=LoadTexture("world/textures/wall01.jpg")
tWall(2)=LoadTexture("world/textures/wall02.jpg")
tWall(3)=LoadTexture("world/textures/wall03.jpg")
tWall(4)=LoadTexture("world/textures/wall04.jpg")
tWall(5)=LoadTexture("world/textures/wall05.jpg")
tWall(6)=LoadTexture("world/textures/wall06.jpg")
tWall(7)=LoadTexture("world/textures/wall07.jpg")
tGround(1)=LoadTexture("world/textures/ground01.jpg")
tGround(2)=LoadTexture("world/textures/ground02.jpg")
tGround(3)=LoadTexture("world/textures/ground03.jpg")
tGround(4)=LoadTexture("world/textures/ground04.jpg")
tGround(5)=LoadTexture("world/textures/ground05.jpg")
tGround(6)=LoadTexture("world/textures/ground06.jpg")
tGround(7)=tWall(7)
tWall(8)=tGround(6)
tStage(1)=LoadTexture("world/textures/stage01.jpg")
tStage(2)=LoadTexture("world/textures/stage02.jpg")
;videos
tVideo(0)=LoadTexture("world/videos/video00.jpg")
tVideo(1)=LoadTexture("world/videos/video01.jpg")
tVideo(2)=LoadTexture("world/videos/video02.jpg")
;3 is for arena shot
tVideo(4)=LoadTexture("world/videos/video04.jpg")
tVideo(5)=CreateTexture(256,256)
tVideo(6)=CreateTexture(256,256)
;7 is for TOPIC
;tv 
tVideo(9)=LoadTexture("items/tv_noise.jpg")
tVideo(10)=LoadTexture("items/tv_scree.jpg")
;ttttttttttttt CHARACTER TEXTURING ttttttttttttttt
tex(0)=LoadTexture("textures/void.bmp",4)
;faces
tex(1)=LoadTexture("textures/face01.jpg")
tex(2)=LoadTexture("textures/face02.jpg")
tex(3)=LoadTexture("textures/face03.jpg")
tex(4)=LoadTexture("textures/face04.jpg")
tex(5)=LoadTexture("textures/face05.jpg")
tex(6)=LoadTexture("textures/face06.jpg")
tex(7)=LoadTexture("textures/face07.jpg")
tex(8)=LoadTexture("textures/face08.jpg")
tex(9)=LoadTexture("textures/face09.jpg")
tex(10)=LoadTexture("textures/face10.jpg")
tex(11)=LoadTexture("textures/face11.jpg")
tex(12)=LoadTexture("textures/face12.jpg")
tex(13)=LoadTexture("textures/face13.jpg")
tex(14)=LoadTexture("textures/face14.jpg")
tex(15)=LoadTexture("textures/face15.jpg")
tex(16)=LoadTexture("textures/face16.jpg")
tex(17)=LoadTexture("textures/face17.jpg")
tex(18)=LoadTexture("textures/face18.jpg")
tex(19)=LoadTexture("textures/face19.jpg")
tex(20)=LoadTexture("textures/face20.jpg")
tex(21)=LoadTexture("textures/face21.jpg")
tex(22)=LoadTexture("textures/face22.jpg")
tex(23)=LoadTexture("textures/face23.jpg")
tex(24)=LoadTexture("textures/face24.jpg")
tex(25)=LoadTexture("textures/face25.jpg")
tex(26)=LoadTexture("textures/face26.jpg")
tex(27)=LoadTexture("textures/face27.jpg")
tex(28)=LoadTexture("textures/face28.jpg")
tex(29)=LoadTexture("textures/face29.jpg")
tex(30)=LoadTexture("textures/face30.jpg")
tex(31)=LoadTexture("textures/face31.jpg")
tex(32)=LoadTexture("textures/face32.jpg")
tex(33)=LoadTexture("textures/face33.jpg")
tex(34)=LoadTexture("textures/face34.jpg")
tex(35)=LoadTexture("textures/face35.jpg")
;tops
tex(36)=LoadTexture("textures/body01.jpg")
tex(37)=LoadTexture("textures/body02.jpg")
tex(38)=LoadTexture("textures/body03.jpg")
tex(39)=LoadTexture("textures/body04.jpg")
tex(40)=LoadTexture("textures/body05.jpg")
tex(41)=LoadTexture("textures/body06.jpg")
tex(42)=LoadTexture("textures/body07.jpg")
tex(43)=LoadTexture("textures/body08.jpg")
tex(44)=LoadTexture("textures/body09.jpg")
tex(45)=LoadTexture("textures/body10.jpg")
tex(46)=LoadTexture("textures/body11.jpg")
tex(47)=LoadTexture("textures/body12.jpg")
tex(48)=LoadTexture("textures/body13.jpg")
tex(49)=LoadTexture("textures/body14.jpg")
tex(50)=LoadTexture("textures/body15.jpg")
tex(51)=LoadTexture("textures/body16.jpg")
tex(52)=LoadTexture("textures/body17.jpg")
tex(53)=LoadTexture("textures/body18.jpg")
tex(54)=LoadTexture("textures/body19.jpg")
tex(55)=LoadTexture("textures/body20.jpg")
tex(56)=LoadTexture("textures/body21.jpg")
tex(57)=LoadTexture("textures/body22.jpg")
tex(58)=LoadTexture("textures/body23.jpg")
tex(59)=LoadTexture("textures/body24.jpg")
tex(60)=LoadTexture("textures/body25.jpg")
tex(61)=LoadTexture("textures/body26.jpg")
tex(62)=LoadTexture("textures/body27.jpg")
tex(63)=LoadTexture("textures/body28.jpg")
tex(64)=LoadTexture("textures/body29.jpg")
tex(65)=LoadTexture("textures/body30.jpg")
tex(66)=LoadTexture("textures/body31.jpg")
tex(67)=LoadTexture("textures/body32.jpg")
tex(68)=LoadTexture("textures/body33.jpg")
tex(69)=LoadTexture("textures/body34.jpg")
tex(70)=LoadTexture("textures/body35.jpg")
;solids
tex(71)=LoadTexture("textures/solid00.jpg")
tex(72)=LoadTexture("textures/solid01.jpg")
tex(73)=LoadTexture("textures/solid02.jpg")
tex(74)=LoadTexture("textures/solid03.jpg")
tex(75)=LoadTexture("textures/solid04.jpg")
tex(76)=LoadTexture("textures/solid05.jpg")
tex(77)=LoadTexture("textures/solid06.jpg")
tex(78)=LoadTexture("textures/solid07.jpg")
tex(79)=LoadTexture("textures/solid08.jpg")
tex(80)=LoadTexture("textures/solid09.jpg")
tex(81)=LoadTexture("textures/solid10.jpg")
tex(82)=LoadTexture("textures/solid11.jpg")
tex(83)=LoadTexture("textures/solid12.jpg")
tex(84)=LoadTexture("textures/solid13.jpg")
tex(85)=LoadTexture("textures/solid14.jpg")
tex(86)=LoadTexture("textures/solid15.jpg")
tex(87)=LoadTexture("textures/solid16.jpg")
tex(88)=LoadTexture("textures/solid17.jpg")
tex(89)=LoadTexture("textures/solid18.jpg")
tex(90)=LoadTexture("textures/solid19.jpg")
tex(91)=LoadTexture("textures/solid20.jpg")
tex(92)=LoadTexture("textures/solid21.jpg")
tex(93)=LoadTexture("textures/solid22.jpg")
tex(94)=LoadTexture("textures/solid23.jpg")
tex(95)=LoadTexture("textures/solid24.jpg")
tex(96)=LoadTexture("textures/solid25.jpg")
tex(97)=LoadTexture("textures/solid26.jpg")
tex(98)=LoadTexture("textures/solid27.jpg")
tex(99)=LoadTexture("textures/solid28.jpg")
tex(100)=LoadTexture("textures/solid29.jpg")
tex(101)=LoadTexture("textures/solid30.jpg")
tex(102)=LoadTexture("textures/solid31.jpg")
tex(103)=LoadTexture("textures/solid32.jpg")
tex(104)=LoadTexture("textures/solid33.jpg")
tex(105)=LoadTexture("textures/solid34.jpg")
;mixes
tex(106)=LoadTexture("textures/mix01.jpg")
tex(107)=LoadTexture("textures/mix02.jpg")
tex(108)=LoadTexture("textures/mix03.jpg")
tex(109)=LoadTexture("textures/mix04.jpg")
tex(110)=LoadTexture("textures/mix05.jpg")
tex(111)=LoadTexture("textures/mix06.jpg")
tex(112)=LoadTexture("textures/mix07.jpg")
tex(113)=LoadTexture("textures/mix08.jpg")
tex(114)=LoadTexture("textures/mix09.jpg")
tex(115)=LoadTexture("textures/mix10.jpg")
tex(116)=LoadTexture("textures/mix11.jpg")
tex(117)=LoadTexture("textures/mix12.jpg")
tex(118)=LoadTexture("textures/mix13.jpg")
tex(119)=LoadTexture("textures/mix14.jpg")
tex(120)=LoadTexture("textures/mix15.jpg")
tex(121)=LoadTexture("textures/mix16.jpg")
tex(122)=LoadTexture("textures/mix17.jpg")
tex(123)=LoadTexture("textures/mix18.jpg")
tex(124)=LoadTexture("textures/mix19.jpg")
tex(125)=LoadTexture("textures/mix20.jpg")
tex(126)=LoadTexture("textures/mix21.jpg")
tex(127)=LoadTexture("textures/mix22.jpg")
tex(128)=LoadTexture("textures/mix23.jpg")
tex(129)=LoadTexture("textures/mix24.jpg")
tex(130)=LoadTexture("textures/mix25.jpg")
tex(131)=LoadTexture("textures/mix26.jpg")
tex(132)=LoadTexture("textures/mix27.jpg")
tex(133)=LoadTexture("textures/mix28.jpg")
tex(134)=LoadTexture("textures/mix29.jpg")
tex(135)=LoadTexture("textures/mix30.jpg")
tex(136)=LoadTexture("textures/mix31.jpg")
tex(137)=LoadTexture("textures/mix32.jpg")
tex(138)=LoadTexture("textures/mix33.jpg")
tex(139)=LoadTexture("textures/mix34.jpg")
tex(140)=LoadTexture("textures/mix35.jpg")
tex(141)=LoadTexture("textures/mix36.jpg")
tex(142)=LoadTexture("textures/mix37.jpg")
tex(143)=LoadTexture("textures/mix38.jpg")
tex(144)=LoadTexture("textures/mix39.jpg")
tex(145)=LoadTexture("textures/mix40.jpg")
;additional
tex(146)=tWood
tex(147)=tMetal1
tex(148)=tMetal2
tex(149)=tMetal3
tex(150)=tGame
tex(151)=tCane
tex(152)=tMic
tex(153)=tDagger
tex(154)=tHammer
tex(155)=tGold
tex(156)=tBottle
tex(157)=tGlove
tex(158)=tSabreA
tex(159)=tBrick
tex(160)=tFlames(0)
tex(161)=tFlames(1)
tex(162)=tFlames(2)
tex(163)=tExplosion
tex(164)=tFoam
tex(165)=tShards1
tex(166)=tCrowder
tex(167)=tCage
tex(168)=tSkyDay
tex(169)=tSkyNight
tex(170)=tBlackCap
tex(171)=tBlankCap
tex(172)=tWall(1)
tex(173)=tWall(2)
tex(174)=tWall(3)
tex(175)=tWall(4)
tex(176)=tWall(5)
tex(177)=tWall(6)
tex(178)=tWall(7)
tex(179)=tGround(1)
tex(180)=tGround(2)
tex(181)=tGround(3)
tex(182)=tGround(4)
tex(183)=tGround(5)
tex(184)=tGround(6)
tex(185)=tStage(1)
tex(186)=tVideo(1)
tex(187)=tVideo(2)
tex(188)=tVideo(4)
tex(189)=LoadTexture("items/leaf.jpg")
tex(190)=LoadTexture("items/seat.jpg")
tex(191)=LoadTexture("items/crate.bmp")
tex(192)=LoadTexture("items/armchair.jpg")
tex(193)=LoadTexture("items/bark.jpg")
tex(194)=LoadTexture("items/railing.jpg")
tex(195)=LoadTexture("gfx/charback.jpg")
tex(196)=LoadTexture("gfx/halo.bmp")
tex(197)=LoadTexture("gfx/devil.bmp")
End Function

;iiiiiiiiiiiiiiiiiiiiiii ITEMS iiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiii
.Items
Global no_items=15,itemLim=50,items_available=20
Global itemSelection=items_available+3,itemLayout=5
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
Dim iDir$(20)
Dim iDimX#(20)
Dim iDimZ#(20)
Dim iElevate#(20)
Dim iSound(20)
Dim iCarryY#(20,2)
Dim iCarryA#(20,2)
Dim iCarryDepth#(20)
Dim iDamage(20)
Dim iFlammable(20)
Dim iExplodable(20)
Dim iClimbable#(20)
Dim iStandard(20)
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
iDamage(1)=4 : iFlammable(1)=1 : iExplodable(1)=0 : iClimbable#(1)=18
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
iCarryY#(3,0)=1 : iCarryY#(3,1)=13 : iCarryDepth#(3)=9
iCarryA#(3,0)=0 : iCarryA#(3,1)=0 : iStandard(3)=1 
iDamage(3)=6 : iFlammable(3)=0 : iExplodable(3)=0 : iClimbable#(3)=33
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
iCarryY#(9,0)=1 : iCarryY#(9,1)=13 : iCarryDepth#(9)=9
iCarryA#(9,0)=0 : iCarryA#(9,1)=0 : iStandard(9)=1 
iDamage(9)=4 : iFlammable(9)=1 : iExplodable(9)=0 : iClimbable#(9)=33
;TV
iDir$(10)="items/TV"
iSound(10)=sElectric
iDimX#(10)=9 : iDimZ#(10)=8 : iElevate#(10)=2
iCarryY#(10,0)=10 : iCarryY#(10,1)=13 : iCarryDepth#(10)=6.5
iCarryA#(10,0)=0 : iCarryA#(10,1)=90 : iStandard(10)=1 
iDamage(10)=6 : iFlammable(10)=1 : iExplodable(10)=1 : iClimbable#(10)=10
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
iDamage(17)=5 : iFlammable(17)=0 : iExplodable(17)=0 : iClimbable#(17)=18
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
iCarryY#(19,0)=1 : iCarryY#(19,1)=10 : iCarryDepth#(19)=14
iCarryA#(19,0)=0 : iCarryA#(19,1)=0 : iStandard(19)=0 
iDamage(19)=4 : iFlammable(19)=1 : iExplodable(19)=0 : iClimbable#(19)=0
;railing
iDir$(20)="items/railing"
iSound(20)=sMetal
iDimX#(20)=13 : iDimZ#(20)=9 : iElevate#(20)=5
iCarryY#(20,0)=3 : iCarryY#(20,1)=10 : iCarryDepth#(20)=9
iCarryA#(20,0)=0 : iCarryA#(20,1)=0 : iStandard(20)=1 
iDamage(20)=4 : iFlammable(20)=1 : iExplodable(20)=0 : iClimbable#(20)=18
End Function

;wwwwwwwwwwwwwwwwwwwwwww WEAPONS wwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwww
.Weapons
Global no_weaps=15,weapLim=50,weaps_available=22
Global no_weapLimbs=34,weapSelection=weaps_available+2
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
Dim weapHit(weapLim,20)
Dim weapBurning(weapLim)
Dim weapBurnt(weapLim)
Dim weapFireChannel(weapLim)
;type
Dim weapDir$(25)
Dim weapLimb(25)
Dim weapSound(25)
Dim weapTex(25)
Dim weapDim#(25)
Dim weapDamage(25)
Dim weapFlammable(25)
Dim weapExplodable(25)
Dim weapStandard(25)
;DATA
Function LoadWeapons()
;2x4
weapDir$(1)="items/weapons/twobyfour.3ds"
weapLimb(1)=19 : weapSound(1)=sWoodImpact : weapTex(1)=tWood : weapStandard(1)=1
weapDim#(1)=10 : weapDamage(1)=3 : weapFlammable(1)=1 : weapExplodable(1)=0
;metal 2x4
weapDir$(2)="items/weapons/twobyfour.3ds"
weapLimb(2)=19 : weapSound(2)=sMetalImpact : weapTex(2)=tMetal2 : weapStandard(2)=1
weapDim#(2)=10 : weapDamage(2)=4 : weapFlammable(2)=0 : weapExplodable(2)=0
;bat
weapDir$(3)="items/weapons/bat.3ds"
weapLimb(3)=20 : weapSound(3)=sWoodImpact : weapTex(3)=tBat : weapStandard(3)=1
weapDim#(3)=10 : weapDamage(3)=3 : weapFlammable(3)=1 : weapExplodable(3)=0
;game
weapDir$(4)="items/weapons/game.3ds"
weapLimb(4)=21 : weapSound(4)=sImpact2 : weapTex(4)=tGame : weapStandard(4)=1
weapDim#(4)=8 : weapDamage(4)=1 : weapFlammable(4)=1 : weapExplodable(4)=0
;cane
weapDir$(5)="items/weapons/cane.3ds"
weapLimb(5)=22 : weapSound(5)=sCaneImpact : weapTex(5)=tCane : weapStandard(5)=1
weapDim#(5)=12 : weapDamage(5)=2 : weapFlammable(5)=1 : weapExplodable(5)=0
;mic
weapDir$(6)="items/weapons/mic.3ds"
weapLimb(6)=23 : weapSound(6)=sMicImpact : weapTex(6)=tMic : weapStandard(6)=1
weapDim#(6)=8 : weapDamage(6)=2 : weapFlammable(6)=1 : weapExplodable(6)=0
;TNT
weapDir$(7)="items/weapons/TNT.3ds"
weapLimb(7)=24 : weapSound(7)=sImpact1 : weapTex(7)=tTNT : weapStandard(7)=0
weapDim#(7)=8 : weapDamage(7)=1 : weapFlammable(7)=0 : weapExplodable(7)=1
;camera
weapDir$(8)="items/weapons/camera.3ds"
weapLimb(8)=25 : weapSound(8)=sImpact1 : weapTex(8)=tCamera : weapStandard(8)=1
weapDim#(8)=8 : weapDamage(8)=2 : weapFlammable(8)=0 : weapExplodable(8)=0
;video tape
weapDir$(9)="items/weapons/game.3ds"
weapLimb(9)=21 : weapSound(9)=sCaneImpact : weapTex(9)=tTape : weapStandard(9)=1
weapDim#(9)=8 : weapDamage(9)=1 : weapFlammable(9)=1 : weapExplodable(9)=0
;knife
weapDir$(10)="items/weapons/dagger.3ds"
weapLimb(10)=26 : weapSound(10)=sSwordImpact : weapTex(10)=tDagger : weapStandard(10)=1
weapDim#(10)=8 : weapDamage(10)=4 : weapFlammable(10)=1 : weapExplodable(10)=0
;sword
weapDir$(11)="items/weapons/sword.3ds"
weapLimb(11)=27 : weapSound(11)=sSwordImpact : weapTex(11)=tDagger : weapStandard(11)=0
weapDim#(11)=10 : weapDamage(11)=5 : weapFlammable(11)=1 : weapExplodable(11)=0
;hammer
weapDir$(12)="items/weapons/hammer.3ds"
weapLimb(12)=28 : weapSound(12)=sHammerImpact : weapTex(12)=tHammer : weapStandard(12)=1
weapDim#(12)=10 : weapDamage(12)=4 : weapFlammable(12)=1 : weapExplodable(12)=0
;extinguisher
weapDir$(13)="items/weapons/extinguisher.3ds"
weapLimb(13)=29 : weapSound(13)=sMetalImpact : weapTex(13)=tExting : weapStandard(13)=1
weapDim#(13)=10 : weapDamage(13)=3 : weapFlammable(13)=0 : weapExplodable(13)=2
;pipe
weapDir$(14)="items/weapons/pipe.3ds"
weapLimb(14)=30 : weapSound(14)=sMetalImpact : weapTex(14)=tMetal1 : weapStandard(14)=1
weapDim#(14)=10 : weapDamage(14)=3 : weapFlammable(14)=0 : weapExplodable(14)=0
;bottle
weapDir$(15)="items/weapons/bottle.3ds"
weapLimb(15)=31 : weapSound(15)=sBottleImpact : weapTex(15)=tBottle : weapStandard(15)=1
weapDim#(15)=8 : weapDamage(15)=3 : weapFlammable(15)=0 : weapExplodable(15)=3
;knucks
weapDir$(16)="items/weapons/knucks.3ds"
weapLimb(16)=32 : weapSound(16)=sSwordImpact : weapTex(16)=tGold : weapStandard(16)=0
weapDim#(16)=6 : weapDamage(16)=3 : weapFlammable(16)=1 : weapExplodable(16)=0
;glove
weapDir$(17)="items/weapons/glove.3ds"
weapLimb(17)=33 : weapSound(17)=sMetalImpact : weapTex(17)=tMetal3 : weapStandard(17)=0
weapDim#(17)=8 : weapDamage(17)=3 : weapFlammable(17)=1 : weapExplodable(17)=0
;boxing glove
weapDir$(18)="items/weapons/glove.3ds"
weapLimb(18)=33 : weapSound(18)=sImpact2 : weapTex(18)=tGlove : weapStandard(18)=0
weapDim#(18)=8 : weapDamage(18)=0 : weapFlammable(18)=1 : weapExplodable(18)=0
;brick
weapDir$(19)="items/weapons/game.3ds"
weapLimb(19)=21 : weapSound(19)=sBrick : weapTex(19)=tBrick : weapStandard(19)=1
weapDim#(19)=8 : weapDamage(19)=4 : weapFlammable(19)=0 : weapExplodable(19)=0
;briefcase
weapDir$(20)="items/weapons/case.3ds"
weapLimb(20)=34 : weapSound(20)=sImpact3 : weapTex(20)=tCase : weapStandard(20)=1
weapDim#(20)=10 : weapDamage(20)=3 : weapFlammable(20)=1 : weapExplodable(20)=0
;green light sabre
weapDir$(21)="items/weapons/sword.3ds"
weapLimb(21)=27 : weapSound(21)=sLaserImpact : weapTex(21)=tSabreA : weapStandard(21)=0
weapDim#(21)=10 : weapDamage(21)=5 : weapFlammable(21)=0 : weapExplodable(21)=0
;glass bottle
weapDir$(22)="items/weapons/bottle.3ds"
weapLimb(22)=31 : weapSound(22)=sBottleImpact : weapTex(22)=tGlass : weapStandard(22)=1
weapDim#(22)=8 : weapDamage(22)=3 : weapFlammable(22)=0 : weapExplodable(22)=4
End Function

;xxxxxxxxxxxxxxxxxxxxxxx EXPLOSIONS xxxxxxxxxxxxxxxxxxxxxxxxxx
.Particles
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
Global no_parts=30,parter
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
;on/off
Dim textOnOff$(1)
textOnOff$(0)="Off"
textOnOff$(1)="On"
;camera names
Dim textCam$(no_cams)
textCam$(0)="Manual (I,J,K,L,Y,H)"
textCam$(1)="Worm's Eye View"
textCam$(2)="Lowered"
textCam$(3)="Intimate"
textCam$(4)="Angled"
textCam$(5)="Sideways"
textCam$(6)="Behind"
textCam$(7)="Normal"
textCam$(8)="Raised"
textCam$(9)="Raised Far"
textCam$(10)="High and Far"
textCam$(11)="Fan's View"
textCam$(12)="Distant Angled"
textCam$(13)="Distant Centre"
textCam$(14)="Distant Static"
textCam$(15)="First Person"
textCam$(16)="Host's View"
textCam$(17)="Head Shot"
textCam$(18)="Bird's Eye View"
textCam$(19)="Building Plan"
;model names
Dim textModel$(15)
textModel$(1)="Thin"
textModel$(2)="Normal"
textModel$(3)="Fat"
textModel$(4)="Muscular"
textModel$(5)="Female"
textModel$(6)="Skirt"
textModel$(7)="Nudist"
textModel$(8)="Alien"
textModel$(9)="Baggy"
;body parts
Dim textLimb$(20)
textLimb$(1)="Face"
textLimb$(2)="Hair"
textLimb$(3)="Neck"
textLimb$(4)="Chest"
textLimb$(5)="Back"
textLimb$(6)="Right Bicep"
textLimb$(7)="Left Bicep"
textLimb$(8)="Right Arm"
textLimb$(9)="Left Arm"
textLimb$(10)="Right Hand"
textLimb$(11)="Left Hand"
textLimb$(12)="Hips"
textLimb$(13)="Right Thigh"
textLimb$(14)="Left Thigh"
textLimb$(15)="Right Shin"
textLimb$(16)="Left Shin"
textLimb$(17)="Right Foot"
textLimb$(18)="Left Foot"
;hair styles
Dim textHair$(25)
textHair$(0)="Bald"
textHair$(1)="Balding"
textHair$(2)="Receding"
textHair$(3)="Normal"
textHair$(4)="Fringe"
textHair$(5)="Quiff"
textHair$(6)="Thick"
textHair$(7)="Afro"
textHair$(8)="Mohican"
textHair$(9)="Full"
textHair$(10)="Bald w/Ponytail"
textHair$(11)="Balding w/Ponytail"
textHair$(12)="Receding w/Ponytail"
textHair$(13)="Normal w/Ponytail"
textHair$(14)="Fringe w/Ponytail"
textHair$(15)="Quiff w/Ponytail"
textHair$(16)="Thick w/Ponytail"
textHair$(17)="Mohican w/Ponytail"
textHair$(18)="Bald w/Length"
textHair$(19)="Balding w/Length"
textHair$(20)="Receding w/Length"
textHair$(21)="Normal w/Length"
textHair$(22)="Fringe w/Length"
textHair$(23)="Quiff w/Length"
textHair$(24)="Thick w/Length"
textHair$(25)="Mohican w/Length"
;hair limbs
Global no_hairLimbs=11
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
;hats
Dim textHat$(5)
textHat$(0)="None"
textHat$(1)="Fedora"
textHat$(2)="Black Cap A"
textHat$(3)="Coloured Cap A"
textHat$(4)="Black Cap B"
textHat$(5)="Coloured Cap B"
;specs
Dim textSpecs$(5)
textSpecs$(0)="None"
textSpecs$(1)="Spectacles"
textSpecs$(2)="Coloured Specs"
textSpecs$(3)="Coloured Shades"
textSpecs$(4)="Solid Shades"
textSpecs$(5)="Dark Shades"
;match type
Dim textMatch$(5)
textMatch$(0)="Aimless"
textMatch$(1)="Knock Out"
textMatch$(2)="Injury"
textMatch$(3)="King of the Hill"
textMatch$(4)="Any Method"
;teams
Dim textTeams$(5)
textTeams$(0)="Individuals"
textTeams$(1)="Teams"
;arena
Dim textArena$(10)
textArena$(1)="Normal"
textArena$(2)="Charred"
textArena$(3)="Dirty"
textArena$(4)="Dull"
textArena$(5)="Craggy"
textArena$(6)="Wooden"
textArena$(7)="Hotwire"
textArena$(8)="Dark"
textArena$(9)="Random"
;atmos
Dim textAtmos$(10)
textAtmos$(0)="Normal"
textAtmos$(1)="Outside (Day)"
textAtmos$(2)="Outside (Dusk)"
textAtmos$(3)="Outside (Night)"
textAtmos$(4)="Cartoon"
textAtmos$(5)="Dark"
textAtmos$(6)="Red"
textAtmos$(7)="Green"
textAtmos$(8)="Blue"
textAtmos$(9)="Disco"
textAtmos$(10)="Random!"
;items selections
Dim textItems$(25)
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
textItems$(10)="TV's"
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
textItems$(items_available+1)="Brick Walls"
textItems$(items_available+2)="One of Each"
textItems$(items_available+3)="Standard"
;weapom selections
Dim textWeaps$(25)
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
textWeaps$(weaps_available+1)="One of Each"
textWeaps$(weaps_available+2)="Standard"
;item layouts
Dim textLayout$(5)
textLayout$(0)="Random"
textLayout$(1)="On Stage"
textLayout$(2)="Backstage"
textLayout$(3)="In The Corridors"
textLayout$(4)="On The Ground"
textLayout$(5)="Standard"

;CENSORING
.Censoring
;censor dir
Dim textCensor$(1)
textCensor$(0)="Uncensored"
textCensor$(1)="Censored"
;cussing
Dim cenAss$(1)
cenAss$(0)="ass"
cenAss$(1)="@$$"
Dim cenPiss$(1)
cenPiss$(0)="piss"
cenPiss$(1)="p***"
Dim cenBitch$(1)
cenBitch$(0)="bitch"
cenBitch$(1)="b****"
Dim cenFuck$(1)
cenFuck$(0)="fuck"
cenFuck$(1)="f***"
Dim cenFaggot$(1)
cenFaggot$(0)="faggot"
cenFaggot$(1)="f*****"
Dim cenBastard$(1)
cenBastard$(0)="bastard"
cenBastard$(1)="b******"
Dim cenShit$(1)
cenShit$(0)="shit"
cenShit$(1)="s***"
Dim cenPrick$(1)
cenPrick$(0)="prick"
cenPrick$(1)="p****"
Dim cenDick$(1)
cenDick$(0)="dick"
cenDick$(1)="d***"
Dim cenCock$(1)
cenCock$(0)="cock"
cenCock$(1)="c***"
Dim cenPussy$(1)
cenPussy$(0)="pussy"
cenPussy$(1)="p****"
Dim cenShag$(1)
cenShag$(0)="shag"
cenShag$(1)="s***"
Dim cenBloody$(1)
cenBloody$(0)="bloody"
cenBloody$(1)="b*****"