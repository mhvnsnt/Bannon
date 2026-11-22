;//////////////////////////////////////////////////////////////////////////////
;------------------------- JESUS PROJECT: STORYLINES --------------------------
;//////////////////////////////////////////////////////////////////////////////

;//////////////////////////////////////////////////////////////////////////////
;----------------------------- DESCRIBE SCENE ---------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function DescribeScene$(story)
 scene$=""
 If story=1 Then scene$="The Baptist Preaches" : optTargetLocation=19
 If story=2 Then scene$="False Prophet" : optTargetLocation=19
 If story=3 Then scene$="Humble Messiah" : optTargetLocation=19
 If story=4 Then scene$="The Temptations" : optTargetLocation=20
 If story=5 Then scene$="The Chosen People" : optTargetLocation=15
 If story=6 Then scene$="Meditation Initiation" : optTargetLocation=11
 If story=7 Then scene$="Water In The Well" : optTargetLocation=18
 If story=8 Then scene$="Not My Time" : optTargetLocation=10
 If story=9 Then scene$="Water Into Wine" : optTargetLocation=10
 If story=10 Then scene$="Attracting A Following" : optTargetLocation=8
 If story=11 Then scene$="Feeding The Masses" : optTargetLocation=8
 If story=12 Then scene$="The Violent Man" : optTargetLocation=7
 If story=13 Then scene$="Mental Illness" : optTargetLocation=7
 If story=14 Then scene$="Message From Mary" : optTargetLocation=14
 If story=15 Then scene$="I Have No Family" : optTargetLocation=6
 If story=16 Then scene$="The Leper" : optTargetLocation=2
 If story=17 Then scene$="Cleansing The Temple" : optTargetLocation=26
 If story=18 Then scene$="Righteous Anger" : optTargetLocation=26
 If story=19 Then scene$="Offering A Sacrifice" : optTargetLocation=26
 If story=20 Then scene$="The Meagre Sacrifice" : optTargetLocation=26
 If story=21 Then scene$="Death Of The Baptist" : optTargetLocation=30
 If story=22 Then scene$="Jesus Imprisoned" : optTargetLocation=29
 If story=23 Then scene$="Paying The Romans" : optTargetLocation=29
 If story=24 Then scene$="Walking On Water" : optTargetLocation=11
 If story=25 Then scene$="Showing Restraint" : optTargetLocation=11
 If story=26 Then scene$="The Possessed Man" : optTargetLocation=16
 If story=27 Then scene$="Evil Spirits" : optTargetLocation=16
 If story=28 Then scene$="Moving Mountains" : optTargetLocation=9
 If story=29 Then scene$="The Clouds Of Heaven" : optTargetLocation=3
 If story=30 Then scene$="The Transfiguration" : optTargetLocation=4
 If story=31 Then scene$="The Flood" : optTargetLocation=8
 If story=32 Then scene$="Calming The Seas" : optTargetLocation=19
 If story=33 Then scene$="Natural Disasters" : optTargetLocation=19
 If story=34 Then scene$="The Stoning" : optTargetLocation=22
 If story=35 Then scene$="He Who Is Without Sin" : optTargetLocation=22
 If story=36 Then scene$="The Missing Hand" : optTargetLocation=22
 If story=37 Then scene$="The Hand Contradiction" : optTargetLocation=22
 If story=38 Then scene$="The Crippled Man" : optTargetLocation=26
 If story=39 Then scene$="The Sabbath" : optTargetLocation=26
 If story=40 Then scene$="The Blind Man" : optTargetLocation=23
 If story=41 Then scene$="Spiritual Blindness" : optTargetLocation=23
 If story=42 Then scene$="The Centurion's Faith" : optTargetLocation=30
 If story=43 Then scene$="Socializing With Sinners" : optTargetLocation=30
 If story=44 Then scene$="The Death Of Lazarus" : optTargetLocation=27
 If story=45 Then scene$="He's Only Sleeping" : optTargetLocation=28
 If story=46 Then scene$="The Raising Of Lazarus" : optTargetLocation=27
 If story=47 Then scene$="The Cost Of Resurrection" : optTargetLocation=27
 If story=48 Then scene$="Near Death Experience" : optTargetLocation=23
 If story=49 Then scene$="Heaven And Hell" : optTargetLocation=23
 If story=50 Then scene$="Cursing The Tree" : optTargetLocation=10
 If story=51 Then scene$="Become As Children" : optTargetLocation=14
 If story=52 Then scene$="Confession Of Christ" : optTargetLocation=15
 If story=53 Then scene$="The Nature Of God" : optTargetLocation=15
 If story=54 Then scene$="The Lord's Prayer" : optTargetLocation=9
 If story=55 Then scene$="Sending Out The Disciples" : optTargetLocation=17
 If story=56 Then scene$="Who Is The Greatest?" : optTargetLocation=17
 If story=57 Then scene$="The Workers Are Few" : optTargetLocation=28
 If story=58 Then scene$="Time Is Running Out" : optTargetLocation=31
 If story=59 Then scene$="The Nature Of Time" : optTargetLocation=31
 If story=60 Then scene$="The Good Samaritan" : optTargetLocation=24
 If story=61 Then scene$="Undercover Jesus" : optTargetLocation=24
 If story=62 Then scene$="Show Us A Sign" : optTargetLocation=19
 If story=63 Then scene$="Belief Without Seeing" : optTargetLocation=20
 If story=64 Then scene$="The Triumphant Entry" : optTargetLocation=27
 If story=65 Then scene$="Call To The Last Supper" : optTargetLocation=26
 If story=66 Then scene$="The Last Supper" : optTargetLocation=21
 If story=67 Then scene$="Agony In The Garden" : optTargetLocation=23
 If story=68 Then scene$="Do What You Have To Do" : optTargetLocation=23
 If story=69 Then scene$="Take Us To Him" : optTargetLocation=26
 If story=70 Then scene$="The Arrest" : optTargetLocation=23
 If story=71 Then scene$="Questioned By Pilate" : optTargetLocation=30
 If story=72 Then scene$="Mocked By Soldiers" : optTargetLocation=29
 If story=73 Then scene$="Carry The Cross" : optTargetLocation=30
 If story=74 Then scene$="The Crucifixion" : optTargetLocation=30
 If story=75 Then scene$="Down From The Cross" : optTargetLocation=30
 If story=76 Then scene$="The Entombment" : optTargetLocation=22
 If story=77 Then scene$="The Sealed Tomb" : optTargetLocation=22
 If story=78 Then scene$="The Empty Tomb" : optTargetLocation=22
 If story=79 Then scene$="The Risen Jesus" : optTargetLocation=25
 If story=80 Then scene$="Appearing To The Disciples" : optTargetLocation=21
 If story=81 Then scene$="The Leadership Challenge" : optTargetLocation=21
 If story=82 Then scene$="The Next Generation" : optTargetLocation=19
 If story=83 Then scene$="The End" : optTargetLocation=19
 Return scene$
End Function

;//////////////////////////////////////////////////////////////////////////////
;-------------------------- PREPARE STORY ELEMENTS ----------------------------
;//////////////////////////////////////////////////////////////////////////////
Function PrepareStory()
 ;keep population within limits
 ;If areaInhabitable(gamLocation)>1 Then IncreasePopulation(gamLocation,optPopulation/4,-1)
 ReducePopulation(gamLocation,optPopulation,-1)
 ;1. john the baptist
 If gamStory=1 
  char=charBaptist : MoveToLocation(char,19) : charX#(char)=100 : charZ#(char)=-20 : charA#(char)=135 : AssignWeapon(char,13)
  char=charFalseProphet : MoveToLocation(char,19) : charX#(char)=-100 : charZ#(char)=50 : charA#(char)=270
  IncreasePopulation(19,10,-1)
  For char=1 To no_chars
   If charLocation(char)=charLocation(charBaptist) And char<>charBaptist
    While ReachedCord(charX#(char),charZ#(char),charX#(charBaptist),charZ#(charBaptist),100)
     charX#(char)=Rnd(areaSpawnX1#(charLocation(char)),areaSpawnX2#(charLocation(char)))
     charZ#(char)=Rnd(areaSpawnZ1#(charLocation(char)),areaSpawnZ2#(charLocation(char)))
    Wend
   EndIf
  Next
 EndIf
 ;2/3. secret jesus
 If gamStory=>1 And gamStory=<3 Then char=charJesus : MoveToLocation(char,19) : charX#(char)=220 : charY#(char)=12 : charZ#(char)=141 : charA#(char)=135
 ;4. the temptations
 If gamStory=4 
  ReducePopulation(20,0,-1)
  char=charJesus : MoveToLocation(char,20) : charX#(char)=0 : charZ#(char)=0
 EndIf
 ;5. the chosen people
 If gamStory=5 
  char=charJesus : MoveToLocation(char,15)
  MoveToLocation(charDisciple(1),charLocation(charJesus))
  MoveToLocation(charDisciple(2),charLocation(charJesus))
 EndIf
 ;6. art of meditation
 If gamStory=6
  char=charJesus : MoveToLocation(char,11)
  MoveToLocation(charDisciple(3),charLocation(charJesus))
  MoveToLocation(charDisciple(4),charLocation(charJesus))
 EndIf
 ;7. water in the well
 If gamStory=7
  char=charJesus : MoveToLocation(char,18) : charX#(char)=30 : charZ#(char)=-30 : charA#(char)=225
  ;Repeat
   ;charX#(char)=Rnd(-60,60) : charZ#(char)=Rnd(-60,60)
  ;Until ReachedCord(charX#(char),charZ#(char),0,0,60) And ReachedCord(charX#(char),charZ#(char),0,0,40)=0
 EndIf
 ;8/9. water into wine
 If gamStory=8
  char=charMary : MoveToLocation(char,10) : charX#(char)=-150 : charZ#(char)=-175 : charA#(char)=25
  IncreasePopulation(8,10,-1)
 EndIf
 If gamStory=>8 And gamStory=<9 Then char=charJesus : MoveToLocation(char,10) : charX#(char)=-175 : charZ#(char)=-150 : charA#(char)=245
 ;10/11. feeding the thousands
 If gamStory=>10 And gamStory=<11
  char=charJesus : MoveToLocation(char,8) : charX#(char)=-166 : charZ#(char)=132 : charA#(char)=192
  If gamStory=11 Then stockCarrier(charHolding(char))=0 : charHolding(char)=0
  For count=1 To 10
   If optPopulation=>count Then MoveToLocation(charDisciple(count),charLocation(charJesus))
  Next
  ;IncreasePopulation(charLocation(charJesus),10,-1)
 EndIf
 ;12. the violent man
 If gamStory=12
  char=charJesus : MoveToLocation(char,7) : charX#(char)=-200 : charZ#(char)=-200 : charA#(char)=315
  char=charViolent : MoveToLocation(char,7) : charX#(char)=0 : charZ#(char)=0 
 EndIf
 ;14/15. message from mary
 If gamStory=>14 And gamStory=<15
  char=charJesus : MoveToLocation(char,6) 
  char=charMary : MoveToLocation(char,14) 
 EndIf
 ;16. the leper
 If gamStory=16
  char=charJesus : MoveToLocation(char,2)
  char=charLeper : MoveToLocation(char,2)
 EndIf
 ;17/18. cleansing the temple
 If gamStory=17
  char=charJesus : MoveToLocation(char,26) : charX#(char)=-260 : charY#(char)=50 : charZ#(char)=275 : charA#(char)=225
  AssignWeapon(char,12)
  IncreasePopulation(26,10,-1)
 EndIf
 ;19/20. sacrifice in the temple
 If gamStory=19 Or gamStory=20
  char=charJesus : MoveToLocation(char,26)
  IncreasePopulation(26,10,0)
 EndIf
 ;21. death of John The Baptist
 If gamStory=21
  If charCrucified(charBaptist)=0 Then CrucifyCharacter(charBaptist,Rnd(1,5))
 EndIf
 ;22/23. Jesus imprisoned
 If gamStory=>22 And gamStory=<23
  If FindCharPrison(charJesus)=0 Then ImprisonCharacter(charJesus,Rnd(1,6))
  prison=FindCharPrison(charJesus)
  char=charGuard : MoveToLocation(char,29)
  If prison=1 Then charX#(char)=-25 : charZ#(char)=-235 : charA#(char)=0
  If prison=2 Then charX#(char)=80 : charZ#(char)=-235 : charA#(char)=0
  If prison=3 Then charX#(char)=-210 : charZ#(char)=-95 : charA#(char)=270
  If prison=4 Then charX#(char)=-200 : charZ#(char)=-205 : charA#(char)=270
  If prison=5 Then charX#(char)=-130 : charZ#(char)=-235 : charA#(char)=0
  If prison=6 Then charX#(char)=-225 : charZ#(char)=50 : charA#(char)=270
 EndIf
 ;24. walking on water
 If gamStory=24 Then char=charJesus : MoveToLocation(char,11) : charX#(char)=350 : charY#(char)=1 : charZ#(char)=-150 : charA#(char)=45
 ;26. the possessed man
 If gamStory=26
  char=charJesus : MoveToLocation(char,16) : charX#(char)=200 : charZ#(char)=-200 : charA#(char)=45 
  char=charPossessed : MoveToLocation(char,16) : charX#(char)=0 : charZ#(char)=0 
 EndIf 
 ;28. moving mountains
 If gamStory=28 Then char=charJesus : MoveToLocation(char,9) ;: charX#(char)=200 : charZ#(char)=-200 : charA#(char)=45 
 ;29. clouds of heaven
 If gamStory=29 Then char=charJesus : MoveToLocation(char,3) : charX#(char)=221 : charY#(char)=165 : charZ#(char)=-38 : charA#(char)=109
 ;30. transfiguration
 If gamStory=30
  ReducePopulation(4,0,-1)
  char=charJesus : MoveToLocation(char,4) : charX#(char)=40 : charY#(char)=210 : charZ#(char)=-40 : charA#(char)=225
 EndIf
 ;31/32. great flood
 If gamStory=31 Then char=charJesus : MoveToLocation(char,0)
 If gamStory=32 Then char=charJesus : MoveToLocation(char,19)
 ;34-37. the stoning
 If gamStory=<36 Then charScar(charHandless,21)=5
 If gamStory=>34 And gamStory=<36
  char=charJesus : MoveToLocation(char,22)
  If gamStory=34 Then charX#(char)=195 : charY#(char)=60 : charZ#(char)=240 : charA#(char)=135
  char=charHandless : MoveToLocation(char,22)
  IncreasePopulation(22,10,-1) 
 EndIf
 ;38. the crippled man
 If gamStory=<38 Then charScar(charCripple,40)=5 : charScar(charCripple,41)=5 : charScar(charCripple,43)=5 : charScar(charCripple,44)=5
 If gamStory=38
  char=charJesus : MoveToLocation(char,26) : charX#(char)=-130 : charY#(char)=50 : charZ#(char)=-160 : charA#(char)=90
  char=charCripple : MoveToLocation(char,26) : charX#(char)=-215 : charY#(char)=50 : charZ#(char)=-120 : charA#(char)=270 : charAnim(char)=154
 EndIf
 ;40. the blind man
 If gamStory=<40 Then charScar(charBlind,45)=5 : charScar(charBlind,46)=5
 If gamStory=40
  char=charJesus : MoveToLocation(char,23)
  char=charBlind : MoveToLocation(char,23)
 EndIf
 ;42. the centurion's faith
 If gamStory=42
  char=charJesus : MoveToLocation(char,30)
  char=charCenturion : MoveToLocation(char,30)
 EndIf
 ;44-6. death of lazarus
 If gamStory=>44 And gamStory=<46
  char=charLazarus : MoveToLocation(char,27) : charX#(char)=415 : charY#(char)=50 : charZ#(char)=155 : charA#(char)=250
  charHealth(char)=0 : MessUpCharacter(char,1) : charAnim(char)=162
  char=charMartha : MoveToLocation(char,27) : charX#(char)=370 : charY#(char)=50 : charZ#(char)=175 : charA#(char)=200
  If gamStory=>44 And gamStory=<45 Then char=charJesus : MoveToLocation(char,28)
  If gamStory=46 Then char=charJesus : MoveToLocation(char,27) : charX#(char)=340 : charY#(char)=50 : charZ#(char)=145 : charA#(char)=290
 EndIf
 ;48. near death experience
 If gamStory=48 Then char=charJesus : MoveToLocation(char,gamLocation)  
 ;50. cursing the tree
 If gamStory=50 Then char=charJesus : MoveToLocation(char,10) : charX#(char)=-155 : charZ#(char)=120 : charA#(char)=25 
 ;51. become as children
 If gamStory=51
  char=charJesus : MoveToLocation(char,14)
  char=charChild : MoveToLocation(char,14)
 EndIf
 ;52. confession of christ
 If gamStory=52 Then char=charJesus : MoveToLocation(char,15)
 ;54. the lord's prayer
 If gamStory=54
  ReducePopulation(9,0,-1)
  char=charJesus : MoveToLocation(char,9) : charX#(char)=50 : charZ#(char)=-100 : charA#(char)=300
  For count=1 To 10
   If optPopulation=>count Then MoveToLocation(charDisciple(count),charLocation(charJesus))
  Next
 EndIf 
 ;55. sending out the disciples
 If gamStory=55
  ReducePopulation(17,0,-1)
  char=charJesus : MoveToLocation(char,17) : charX#(char)=-175 : charZ#(char)=0 : charA#(char)=270
  char=charDisciple(1) : MoveToLocation(char,charLocation(charJesus)) : charX#(char)=-100 : charZ#(char)=10 : charA#(char)=90
  char=charDisciple(2) : MoveToLocation(char,charLocation(charJesus)) : charX#(char)=-100 : charZ#(char)=-10 : charA#(char)=90
  char=charDisciple(3) : MoveToLocation(char,charLocation(charJesus)) : charX#(char)=-110 : charZ#(char)=30 : charA#(char)=100
  char=charDisciple(4) : MoveToLocation(char,charLocation(charJesus)) : charX#(char)=-110 : charZ#(char)=-30 : charA#(char)=80
  char=charDisciple(5) : MoveToLocation(char,charLocation(charJesus)) : charX#(char)=-120 : charZ#(char)=50 : charA#(char)=110
  If optPopulation=>6 Then char=charDisciple(6) : MoveToLocation(char,charLocation(charJesus)) : charX#(char)=-120 : charZ#(char)=-50 : charA#(char)=70
  If optPopulation=>7 Then char=charDisciple(7) : MoveToLocation(char,charLocation(charJesus)) : charX#(char)=-130 : charZ#(char)=70 : charA#(char)=120
  If optPopulation=>8 Then char=charDisciple(8) : MoveToLocation(char,charLocation(charJesus)) : charX#(char)=-130 : charZ#(char)=-70 : charA#(char)=60
  If optPopulation=>9 Then char=charDisciple(9) : MoveToLocation(char,charLocation(charJesus)) : charX#(char)=-140 : charZ#(char)=90 : charA#(char)=130
  If optPopulation=>10 Then char=charDisciple(10) : MoveToLocation(char,charLocation(charJesus)) : charX#(char)=-140 : charZ#(char)=-90 : charA#(char)=50
 EndIf 
 ;57. the workers are few
 If gamStory=57 Then char=charJesus : MoveToLocation(char,28)
 ;58. time is running out
 If gamStory=58
  char=charJesus : MoveToLocation(char,31) : charX#(char)=-70 : charY#(char)=75 : charZ#(char)=60 : charA#(char)=270
  char=charMary : MoveToLocation(char,31) : charX#(char)=-65 : charY#(char)=75 : charZ#(char)=80 : charA#(char)=180
 EndIf
 ;60/61. good samaritan
 If gamStory=60 Or gamStory=61
  If gamSamaritanSwitch=0
   CopyChar(charJesus,no_chars)
   CopyChar(charSamaritan,charJesus)
   gamSamaritanSwitch=1
  EndIf
  MoveToLocation(charSamaritan,0)
  MoveToLocation(no_chars,0)
  char=charJesus : MoveToLocation(char,24)
  charX#(char)=0 : charY#(char)=75 : charZ#(char)=150 : charA#(char)=180
  charAnim(char)=154 : MessUpCharacter(char,1)
 EndIf
 ;62. show us a sign
 If gamStory=62
  char=charJesus : MoveToLocation(char,19)
  IncreasePopulation(19,10,-1)
 EndIf
 ;63. belief without seeing
 If gamStory=63
  ReducePopulation(20,0,-1)
  char=charJesus : MoveToLocation(char,20) : charVisibility#(char)=0
 EndIf
 ;64. triumphant entry
 If gamStory=64
  IncreasePopulation(27,10,-1)
  char=charJesus : MoveToLocation(char,27) : charX#(char)=100 : charY#(char)=50 : charZ#(char)=0 : charA#(char)=90
 EndIf
 ;65. call to the last supper
 If gamStory=65
  char=charJesus : MoveToLocation(char,21)
  char=charDisciple(1) : MoveToLocation(char,26)
 EndIf
 ;66. the last supper
 If gamStory=66
  ReducePopulation(21,0,-1)
  char=charJesus : MoveToLocation(char,21) : charX#(char)=85 : charY#(char)=100 : charZ#(char)=170 : charA#(char)=180 : charAnim(char)=21 : AssignWeapon(char,1)
  char=charDisciple(1) : MoveToLocation(char,charLocation(charJesus)) : charX#(char)=70 : charY#(char)=100 : charZ#(char)=167 : charA#(char)=190 : charAnim(char)=21 : AssignWeapon(char,Rnd(1,6))
  char=charDisciple(2) : MoveToLocation(char,charLocation(charJesus)) : charX#(char)=100 : charY#(char)=100 : charZ#(char)=167 : charA#(char)=170 : charAnim(char)=21 : AssignWeapon(char,Rnd(1,6))
  char=charDisciple(3) : MoveToLocation(char,charLocation(charJesus)) : charX#(char)=55 : charY#(char)=100 : charZ#(char)=164 : charA#(char)=200 : charAnim(char)=21 : AssignWeapon(char,Rnd(1,6))
  char=charDisciple(4) : MoveToLocation(char,charLocation(charJesus)) : charX#(char)=115 : charY#(char)=100 : charZ#(char)=164 : charA#(char)=160 : charAnim(char)=21 : AssignWeapon(char,Rnd(1,6))
  char=charDisciple(5) : MoveToLocation(char,charLocation(charJesus)) : charX#(char)=40 : charY#(char)=100 : charZ#(char)=161 : charA#(char)=210 : charAnim(char)=21 : AssignWeapon(char,Rnd(1,6))
  If optPopulation=>6 Then char=charDisciple(6) : MoveToLocation(char,charLocation(charJesus)) : charX#(char)=135 : charY#(char)=100 : charZ#(char)=161 : charA#(char)=150 : charAnim(char)=21 : AssignWeapon(char,Rnd(1,6))
  If optPopulation=>7 Then char=charDisciple(7) : MoveToLocation(char,charLocation(charJesus)) : charX#(char)=30 : charY#(char)=100 : charZ#(char)=145 : charA#(char)=270 : charAnim(char)=21 : AssignWeapon(char,Rnd(1,6))
  If optPopulation=>8 Then char=charDisciple(8) : MoveToLocation(char,charLocation(charJesus)) : charX#(char)=135 : charY#(char)=100 : charZ#(char)=145 : charA#(char)=90 : charAnim(char)=21 : AssignWeapon(char,Rnd(1,6))
  If optPopulation=>9 Then char=charDisciple(9) : MoveToLocation(char,charLocation(charJesus)) : charX#(char)=30 : charY#(char)=100 : charZ#(char)=130 : charA#(char)=295 : charAnim(char)=21 : AssignWeapon(char,Rnd(1,6))
  If optPopulation=>10 Then char=charDisciple(10) : MoveToLocation(char,charLocation(charJesus)) : charX#(char)=135 : charY#(char)=100 : charZ#(char)=130 : charA#(char)=65 : charAnim(char)=21 : AssignWeapon(char,Rnd(1,6))
 EndIf 
 ;67-70. garden of gethsemane
 If gamStory=>67 And gamStory=<70
  If gamStory=67 Or gamStory=68 Then ReducePopulation(23,0,-1)
  char=charJesus : MoveToLocation(char,23) : charX#(char)=-145 : charZ#(char)=-125 : charA#(char)=315
  For count=1 To 10
   If optPopulation=>count Then MoveToLocation(charDisciple(count),charLocation(charJesus))
  Next
 EndIf 
 ;69/70. take us to him
 If gamStory=69 Then char=charPilate : MoveToLocation(char,26)
 If gamStory=70
  char=charPilate : MoveToLocation(char,gamLocation)
  If charA#(charStar)=180 Then charX#(char)=charX#(charStar)+5 : charZ#(char)=charZ#(charStar)+15
  If charA#(charStar)=90 Then charX#(char)=charX#(charStar)+15 : charZ#(char)=charZ#(charStar)+5
  If charA#(charStar)=0 Then charX#(char)=charX#(charStar)-5 : charZ#(char)=charZ#(charStar)-15
  If charA#(charStar)=270 Then charX#(char)=charX#(charStar)-15 : charZ#(char)=charZ#(charStar)-5
  If gamLocation=23 Then IncreasePopulation(gamLocation,3,1)
 EndIf
 ;71. jesus on trial
 If gamStory=71
  char=charJesus : MoveToLocation(char,30) : charX#(char)=-20 : charY#(char)=115 : charZ#(char)=285 : charA#(char)=225 : charAnim(char)=0
  char=charPilate : MoveToLocation(char,30) : charX#(char)=20 : charY#(char)=115 : charZ#(char)=285 : charA#(char)=135 : charAnim(char)=0
  IncreasePopulation(30,10,-1)
 EndIf
 ;+. thanked for helping
 If gamStory=>72 And promoUsed(136)=0 Then AssignWeapon(charPilate,20)
 ;72. the scourging
 If gamStory=72
  char=charGuard : MoveToLocation(char,29) : charX#(char)=-30 : charY#(char)=100 : charZ#(char)=-80 : charA#(char)=135
  char=charJesus : MoveToLocation(char,29) : charX#(char)=-95 : charY#(char)=100 : charZ#(char)=-145 : charA#(char)=315
  IncreasePopulation(29,4,1)
 EndIf
 ;+. strip jesus
 If gamStory=>72 And gamStory=<77
  char=charJesus
  If charUpperCostume(char)=>5 Then charUpperCostume(char)=1+GetGender(char) : charLowerCostume(char)=charUpperCostume(char)
  charUpperRobe(char)=0
  If charLowerRobe(char)>2 Then charLowerRobe(char)=2
  If charHatStyle(char)=4 Then charHatStyle(char)=0
 EndIf
 ;73. carry the cross
 If gamStory=73
  char=charGuard : MoveToLocation(char,30) : charX#(char)=-400 : charY#(char)=100 : charZ#(char)=220 : charA#(char)=225
  char=charJesus : MoveToLocation(char,30) : charX#(char)=-385 : charY#(char)=100 : charZ#(char)=210 : charA#(char)=225
 EndIf
 ;+.guarantee cross
 If gamStory=>72 And gamStory=<73
  If (stockCarrier(weapStock)>0 And stockCarrier(weapStock)<>charJesus And stockCarrier(weapStock)<>charStar) Or stockType(weapStock)<>21
   charHolding(stockCarrier(weapStock))=0
   stockCarrier(weapStock)=0
  EndIf
  stockType(weapStock)=21 : stockHidden(weapStock)=0
  stockLocation(weapStock)=charLocation(charJesus)
  If gamStory=72 And stockCarrier(weapStock)=0 Then stockX#(weapStock)=-50 : stockY#(weapStock)=100 : stockZ#(weapStock)=-110
  If gamStory=73 And stockCarrier(weapStock)=0 Then stockX#(weapStock)=charX#(charJesus) : stockY#(weapStock)=charY#(charJesus) : stockZ#(weapStock)=charZ#(charJesus)
 EndIf
 ;74. the crucifixion
 If gamStory=74
  CrucifyCharacter(charJesus,1) : charAnim(charJesus)=165
  char=charMary : MoveToLocation(char,30) : charX#(char)=-10 : charY#(char)=100 : charZ#(char)=-225 : charA#(char)=200
  char=charDisciple(10) : MoveToLocation(char,30) : charX#(char)=-20 : charY#(char)=100 : charZ#(char)=-235 : charA#(char)=220 
  char=charDisciple(4) : MoveToLocation(char,30) : charX#(char)=10 : charY#(char)=100 : charZ#(char)=-225 : charA#(char)=160
  char=charJoseph : MoveToLocation(char,30) : charX#(char)=20 : charY#(char)=100 : charZ#(char)=-235 : charA#(char)=140 
 EndIf
 ;75. down from the cross
 If gamStory=75
  charCrucified(charJesus)=0 : charHealth(charJesus)=0
  char=charJesus : MoveToLocation(char,30) : charX#(char)=-10 : charY#(char)=100 : charZ#(char)=-215 : charA#(char)=315 : charAnim(char)=162
  char=charMary : MoveToLocation(char,30) : charX#(char)=10 : charY#(char)=100 : charZ#(char)=-225 : charA#(char)=45 : charAnim(char)=21
  char=charDisciple(10) : MoveToLocation(char,30) : charX#(char)=-40 : charY#(char)=100 : charZ#(char)=-215 : charA#(char)=270 : charAnim(char)=21
  char=charDisciple(4) : MoveToLocation(char,30) : charX#(char)=-20 : charY#(char)=100 : charZ#(char)=-190 : charA#(char)=220 : charAnim(char)=21
  char=charJoseph : MoveToLocation(char,30) : charX#(char)=30 : charY#(char)=100 : charZ#(char)=-200 : charA#(char)=115
 EndIf
 ;76. the entombment
 If gamStory=76
  charCrucified(charJesus)=0 : charHealth(charJesus)=0
  char=charJesus : MoveToLocation(char,22) : charX#(char)=250 : charY#(char)=70 : charZ#(char)=300 : charA#(char)=180 : charAnim(char)=162
  char=charMary : MoveToLocation(char,22) : charX#(char)=165 : charY#(char)=70 : charZ#(char)=255 : charA#(char)=180 : pAnim(char)=21
  char=charJoseph : MoveToLocation(char,22) : charX#(char)=195 : charY#(char)=70 : charZ#(char)=235 : charA#(char)=315
  char=charGuard : MoveToLocation(char,29)
 EndIf
 ;77. the sealed tomb
 If gamStory=77
  charHealth(charJesus)=1000 : charAnim(charJesus)=21
  char=charJesus : MoveToLocation(char,22) : charX#(char)=250 : charY#(char)=70 : charZ#(char)=300 : charA#(char)=180
  char=charGuard : MoveToLocation(char,22) : charX#(char)=190 : charY#(char)=70 : charZ#(char)=230 : charA#(char)=135
  char=charMary : MoveToLocation(char,14)
  char=charJoseph : MoveToLocation(char,21)
 EndIf
 ;78. the empty tomb
 If gamStory=78
  charHealth(charJesus)=1000 : charAnim(charJesus)=0
  char=charGuard : MoveToLocation(char,22) : charX#(char)=155 : charY#(char)=70 : charZ#(char)=235 : charA#(char)=90
  charAnim(char)=154 : MessUpCharacter(char,1)
  char=charJesus : MoveToLocation(char,0)
 EndIf
 ;79. the risen jesus
 If gamStory=79
  CrucifyCharacter(charGuard,Rnd(1,5))
  char=charJesus : MoveToLocation(char,25)
  charHealth(char)=1000 : charAnim(char)=0
  charUpperCostume(char)=5 : charLowerCostume(char)=charUpperCostume(char)
  charUpperRobe(char)=1 : charLowerRobe(char)=charUpperRobe(char)
  charHatStyle(char)=0 : charTopless(char)=0 
  For limb=1 To 50
   charScar(char,limb)=0
  Next
  For limb=0 To 5
   charInjured(char,limb)=0
  Next
 EndIf
 ;80. appearing to the disciples
 If gamStory=80
  ReducePopulation(21,0,-1)
  char=charJesus : MoveToLocation(char,21) : charVisibility#(char)=0
  charX#(char)=85 : charY#(char)=100 : charZ#(char)=175 : charA#(char)=180
  For count=1 To 10
   If optPopulation=>count Then MoveToLocation(charDisciple(count),21)
  Next
 EndIf 
 ;81. the squabbling disciples
 If gamStory=81
  ReducePopulation(21,0,-1)
  char=charJesus : MoveToLocation(char,4)
  For count=1 To 10
   If optPopulation=>count Then MoveToLocation(charDisciple(count),21)
  Next
 EndIf
 ;82. the next generation 
 If gamStory=82 Then char=charProtege : MoveToLocation(char,19) : charX#(char)=220 : charY#(char)=12 : charZ#(char)=141 : charA#(char)=135
 If promoUsed(82)>0 And charRelationship(charProtege,charStar)>0 Then char=charProtege : MoveToLocation(char,gamLocation)

 ;trial
 If gamTrial>0
  char=charStar : MoveToLocation(char,30) : charX#(char)=-50 : charY#(char)=115 : charZ#(char)=275 : charA#(char)=190
  char=charBarrabas : MoveToLocation(char,30) : charX#(char)=50 : charY#(char)=115 : charZ#(char)=275 : charA#(char)=170 
  char=charPilate : MoveToLocation(char,30) : charX#(char)=0 : charY#(char)=115 : charZ#(char)=330 : charA#(char)=180
  IncreasePopulation(30,10,-1)
 EndIf
 ;get target location
 gamTargetLocation=charLocation(charJesus)
 If gamStory=1 Then gamTargetLocation=charLocation(charBaptist)
 If gamStory=14 Then gamTargetLocation=charLocation(charMary)
 If gamStory=21 Then gamTargetLocation=charLocation(charBaptist)
 If gamStory=31 Then gamTargetLocation=0
 If gamStory=44 Then gamTargetLocation=charLocation(charLazarus)
 If gamStory=48 Then gamTargetLocation=0
 If gamStory=65 Then gamTargetLocation=26
 If gamStory=69 Then gamTargetLocation=26
 If gamStory=81 Then gamTargetLocation=21
 If gamStory=82 Then gamTargetLocation=19
 If gamStory>82 Then gamTargetLocation=0
End Function

;//////////////////////////////////////////////////////////////////////////////
;---------------------------- TRIGGER STORYLINES ------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function FindStorylines()
 cyc=charPlayer(charStar)
 If gotim>50 And gamPromo=0 And gamTrial=0 And gamStoryDelay=0 And charCrucified(charStar)=0 And charVisibility(charStar)>0.5
  ;1. john the baptist
  If gamStory=<1 And gamLocation=19
   If InProximity(cyc,charPlayer(charBaptist),100) Then TriggerPromo(gamStory,cyc,charPlayer(charBaptist),0) : AddRandomActors()
  EndIf
  ;2. the false prophet
  If gamStory=>2 And gamStory=<6 And promoUsed(2)=0
   If InProximity(cyc,charPlayer(charFalseProphet),50) Then TriggerPromo(2,cyc,charPlayer(charFalseProphet),0)
  EndIf
  ;+. tribute delivery
  If gamStory=>3 And gamStory=<6 And promoUsed(101)=0
   If InProximity(cyc,charPlayer(charFalseProphet),30) And pAnim(cyc)<20 And pHolding(cyc)>0 And weapHold(weapType(pHolding(cyc)))<>3
    charPromoVariable(pChar(cyc))=pHolding(cyc)
    TriggerPromo(101,cyc,charPlayer(charFalseProphet),0) 
   EndIf
  EndIf
  ;3. in the presence of greatness
  If gamStory=>2 And gamStory=<3 And gamLocation=19 And promoUsed(3)=0
   If InProximity(cyc,charPlayer(charJesus),50) Then TriggerPromo(3,cyc,charPlayer(charJesus),0)
  EndIf
  ;4. the temptations
  If gamStory=4 And gamLocation=20
   If InProximity(cyc,charPlayer(charJesus),50) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0)
  EndIf
  ;5. the chosen people
  If gamStory=5 And gamLocation=15
   If InProximity(cyc,charPlayer(charJesus),50) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0)
  EndIf
  ;6. the art of meditation
  If gamStory=6 And gamLocation=11
   If InProximity(cyc,charPlayer(charJesus),30) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0)
  EndIf
  ;7. water in the well
  If gamStory=7 And gamLocation=18
   If ReachedCord(pX#(cyc),pZ#(cyc),0,0,60) And InProximity(cyc,charPlayer(charJesus),50) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0)
  EndIf
  ;8. not my hour
  If gamStory=8 And gamLocation=10
   If InProximity(cyc,charPlayer(charJesus),50) And InProximity(cyc,charPlayer(charMary),50) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),charPlayer(charMary))
  EndIf 
  ;9. water into wine
  If gamStory=9 And gamLocation=10
   If InProximity(cyc,charPlayer(charJesus),30) And pAnim(cyc)<20 And pHolding(cyc)>0 And weapHold(weapType(pHolding(cyc)))<>3
    charPromoVariable(pChar(cyc))=pHolding(cyc)
    TriggerPromo(gamStory,cyc,charPlayer(charJesus),0)
   EndIf
  EndIf 
  ;10/11. feeding the thousands
  If gamStory=>10 And gamStory=<11 And gamLocation=8
   If InProximity(cyc,charPlayer(charJesus),50) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0)
  EndIf
  ;12. the violent man
  If gamStory=12 And gamLocation=7
   If InProximity(cyc,charPlayer(charViolent),50) And InProximity(charPlayer(charJesus),charPlayer(charViolent),50)
    For v=1 To no_plays
     If pAnim(v)=>90 And pAnim(v)=<109 And charAttacker(pChar(v))=charViolent And pChar(v)<>charViolent And pChar(v)<>charJesus
      TriggerPromo(gamStory,v,charPlayer(charViolent),charPlayer(charJesus))
     EndIf
    Next
   EndIf
  EndIf
  ;13. hypnosis explanation
  If gamStory=13
   If InProximity(cyc,charPlayer(charJesus),50) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0)
  EndIf
  ;14. message from mary
  If gamStory=14 And gamLocation=14
   If InProximity(cyc,charPlayer(charMary),50) Then TriggerPromo(gamStory,cyc,charPlayer(charMary),0)
  EndIf
  ;15. message delivered
  If gamStory=15
   If InProximity(cyc,charPlayer(charJesus),50) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0)
  EndIf
  ;16. healing the leper
  If gamStory=16 And gamLocation=2
   If InProximity(cyc,charPlayer(charJesus),50) And InProximity(charPlayer(charJesus),charPlayer(charLeper),50)
    TriggerPromo(gamStory,cyc,charPlayer(charJesus),charPlayer(charLeper))
   EndIf
  EndIf
  ;17. cleansing the temple
  If gamStory=17 And gamLocation=26
   If InProximity(cyc,charPlayer(charJesus),50) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0) : AddRandomActors()
  EndIf
  ;18. righteous anger
  If gamStory=18 And gamLocation=26
   If InProximity(cyc,charPlayer(charJesus),50) And charMind(charJesus)=>0 Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0)
  EndIf
  ;19. asking for a sacrifice
  If gamStory=19 And gamLocation=26
   If ReachedCord(pX#(cyc),pZ#(cyc),0,0,50) And InProximity(cyc,charPlayer(charJesus),50) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0)
  EndIf
  ;20. ridiculed for the sacrifice
  If gamStory=20 And gamLocation=26
   If ReachedCord(pX#(cyc),pZ#(cyc),0,0,25) And pHolding(cyc)>0
    TriggerPromo(gamStory,cyc,charPlayer(charJesus),0)
    AddRandomActors()
    charPromoVariable(charStar)=pHolding(cyc)
   EndIf
  EndIf
  ;21. death of john the baptist
  If gamStory=21 And gamLocation=30
   If InProximity(cyc,charPlayer(charBaptist),50) And charCrucified(charBaptist)>0 Then TriggerPromo(gamStory,cyc,charPlayer(charBaptist),0)
  EndIf
  ;22. jesus imprisoned
  If gamStory=22 And gamLocation=29
   prison=FindPrison(charPlayer(charJesus),1)
   If prison>0
    If ReachedCord(pX#(cyc),pZ#(cyc),EntityX(FindChild(wArchitecture,"Bars0"+prison),1),EntityZ(FindChild(wArchitecture,"Bars0"+prison),1),30)
     TriggerPromo(gamStory,cyc,charPlayer(charJesus),charPlayer(charGuard))
    EndIf
   EndIf
  EndIf
  ;23. jesus bailed out
  If gamStory=23 And gamLocation=29
   If InProximity(cyc,charPlayer(charGuard),25) And pAnim(cyc)<20 And pHolding(cyc)>0 And weapPurpose(weapType(pHolding(cyc)))=4
    TriggerPromo(gamStory,cyc,charPlayer(charJesus),charPlayer(charGuard))
   EndIf
  EndIf
  ;25. walking on water
  If gamStory=24 And gamLocation=11
   If InProximity(cyc,charPlayer(charJesus),200) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0)
  EndIf
  ;25. importance of restraint
  If gamStory=25
   If InProximity(cyc,charPlayer(charJesus),50) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0)
  EndIf
  ;26. the possessed man
  If gamStory=26 And gamLocation=16
   If InProximity(cyc,charPlayer(charPossessed),50) And InProximity(charPlayer(charJesus),charPlayer(charPossessed),50)
    For v=1 To no_plays
     If pAnim(v)=>90 And pAnim(v)=<109 And charAttacker(pChar(v))=charPossessed And pChar(v)<>charPossessed And pChar(v)<>charJesus
      TriggerPromo(gamStory,v,charPlayer(charPossessed),charPlayer(charJesus))
     EndIf
    Next
   EndIf
  EndIf
  ;27. possession explanation
  If gamStory=27
   If InProximity(cyc,charPlayer(charJesus),50) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0)
  EndIf
  ;28. moving mountains
  If gamStory=28 And gamLocation=9
   If InProximity(cyc,charPlayer(charJesus),50) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0)
  EndIf
  ;29. clouds of heaven
  If gamStory=29 And gamLocation=3
   If ReachedCord(pX#(cyc),pZ#(cyc),pX#(charPlayer(charJesus)),pZ#(charPlayer(charJesus)),100) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0)
  EndIf
  If gamStory=30 And gamLocation=3
   If InProximity(cyc,charPlayer(charJesus),50) And pY#(cyc)>145 And pX#(cyc)>250
    If promoUsed(114)=0 Then TriggerPromo(114,cyc,charPlayer(charJesus),0)
   EndIf
  EndIf
  ;30. transfiguration
  If gamStory=30 And gamLocation=4
   If InProximity(cyc,charPlayer(charJesus),50) And pY#(cyc)=>pY#(charPlayer(charJesus))-10 And pY#(cyc)=<pY#(charPlayer(charJesus))+10
    TriggerPromo(gamStory,cyc,charPlayer(charJesus),0)
   EndIf
  EndIf
  ;31. flood comes
  If gamStory=31 And charPlayer(charJesus)=0 And pFoc(cyc)>0
   If (wWaterLevel#>15 And pY#(cyc)<wWaterLevel#-15 And pY#(cyc)<wWaterLevel#-15) Or wWaterLevel#=>50
    If InProximity(cyc,pFoc(cyc),50) Then TriggerPromo(gamStory,cyc,pFoc(cyc),0) : AddRandomActors()
   EndIf
  EndIf
  ;32. calming the seas
  If gamStory=32
   If InProximity(cyc,charPlayer(charJesus),50) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0)
  EndIf
  ;33. natural disasters
  If gamStory=33
   If InProximity(cyc,charPlayer(charJesus),50) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0)
  EndIf
  ;34. stone him!
  If gamStory=34 And gamLocation=22
   If ReachedCord(pX#(cyc),pZ#(cyc),0,0,100) And pFoc(cyc)>0 And pFoc(cyc)<>charPlayer(charJesus) And charRole(pChar(pFoc(cyc)))<>1
    TriggerPromo(gamStory,cyc,pFoc(cyc),0) : AddRandomActors()
   EndIf
  EndIf
  ;35. he who is without sin
  If gamStory=35 And gamLocation=22
   If InProximity(cyc,charPlayer(charJesus),50) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0) : AddRandomActors()
  EndIf
  ;36. hand healing
  If gamStory=36
   If InProximity(cyc,charPlayer(charJesus),50) And InProximity(charPlayer(charJesus),charPlayer(charHandless),50)
    TriggerPromo(gamStory,cyc,charPlayer(charJesus),charPlayer(charHandless))
   EndIf
  EndIf
  ;37. the hand contradiction
  If gamStory=37
   If InProximity(cyc,charPlayer(charJesus),50) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0)
  EndIf
  ;38. the crippled man
  If gamStory=38 And gamLocation=26
   If InProximity(cyc,charPlayer(charCripple),50) ;And InProximity(charPlayer(charJesus),charPlayer(charCripple),100)
    TriggerPromo(gamStory,cyc,charPlayer(charJesus),charPlayer(charCripple))
   EndIf
  EndIf
  ;39. working on the sabbath
  If gamStory=39
   If InProximity(cyc,charPlayer(charJesus),50) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0)
  EndIf
  ;40. the blind man
  If gamStory=40
   If InProximity(cyc,charPlayer(charBlind),20) And InProximity(charPlayer(charJesus),charPlayer(charBlind),50)
    TriggerPromo(gamStory,cyc,charPlayer(charJesus),charPlayer(charBlind))
   EndIf
  EndIf
  ;41. spiritual blindness
  If gamStory=41
   If InProximity(cyc,charPlayer(charJesus),50) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0)
  EndIf
  ;42. centurion's faith
  If gamStory=42 And gamLocation=30
   If InProximity(cyc,charPlayer(charJesus),50) And InProximity(charPlayer(charJesus),charPlayer(charCenturion),50)
    TriggerPromo(gamStory,cyc,charPlayer(charJesus),charPlayer(charCenturion))
   EndIf
  EndIf
  ;43. socializing with sinners
  If gamStory=43
   If InProximity(cyc,charPlayer(charJesus),50) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0)
  EndIf
  ;44. the death of lazarus
  If gamStory=44 And gamLocation=27
   If InProximity(cyc,charPlayer(charMartha),50) Then TriggerPromo(gamStory,cyc,charPlayer(charMartha),0)
  EndIf
  ;45. he's only sleeping
  If gamStory=45
   If InProximity(cyc,charPlayer(charJesus),50) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0)
  EndIf
  ;46. raising of lazarus
  If gamStory=46 And gamLocation=27
   If InProximity(cyc,charPlayer(charJesus),50) And InProximity(cyc,charPlayer(charMartha),50)
    TriggerPromo(gamStory,charPlayer(charLazarus),charPlayer(charJesus),charPlayer(charMartha))
   EndIf
  EndIf
  ;47. the cost of resurrection
  If gamStory=47
   If InProximity(cyc,charPlayer(charJesus),50) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0)
  EndIf
  ;48. near death experience
  If gotim>100 And gamStory=48 And gamLocation<>27 And gamPromo=0
   If InProximity(cyc,charPlayer(charJesus),50) Then charHealth(charStar)=0
   If fadeAlpha#>0.9 Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0)
  EndIf
  ;49. the afterlife
  If gamStory=49
   If InProximity(cyc,charPlayer(charJesus),50) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0)
  EndIf
  ;50. cursing the fig tree
  If gamStory=50 And gamLocation=10
   limb=FindChild(wArchitecture,"TreeG01")
   If ReachedCord(pX#(cyc),pZ#(cyc),EntityX(limb,1),EntityZ(limb,1),60) And ReachedCord(pX#(charPlayer(charJesus)),pZ#(charPlayer(charJesus)),EntityX(limb,1),EntityZ(limb,1),60)
    TriggerPromo(gamStory,cyc,charPlayer(charJesus),0)
   EndIf
  EndIf
  ;51. become as children
  If gamStory=51
   If InProximity(cyc,charPlayer(charChild),30) And InProximity(cyc,charPlayer(charJesus),50)
    TriggerPromo(gamStory,cyc,charPlayer(charJesus),charPlayer(charChild))
   EndIf
  EndIf
  ;52. confession of christ
  If gamStory=52 And gamLocation=15
   If InProximity(cyc,charPlayer(charJesus),30) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0)
  EndIf
  ;53. nature of God
  If gamStory=53
   If InProximity(cyc,charPlayer(charJesus),50) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0)
  EndIf
  ;54. the lord's prayer
  If gamStory=54 And gamLocation=9
   If InProximity(cyc,charPlayer(charJesus),50) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0) : AddRandomActors()
  EndIf
  ;55. sending out the disciples
  If gamStory=55 And gamLocation=17
   If InProximity(cyc,charPlayer(charJesus),75) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0) : AddRandomActors()
  EndIf 
  ;56. who is the greatest?
  If gamStory=56
   If InProximity(cyc,charPlayer(charJesus),50) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0)
  EndIf
  ;57. the workers are few
  If gamStory=57 And gamLocation=28
   If InProximity(cyc,charPlayer(charJesus),50) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0)
  EndIf
  ;58. time is running out
  If gamStory=58 And gamLocation=31
   If InProximity(cyc,charPlayer(charJesus),50) And InProximity(cyc,charPlayer(charMary),50)
    TriggerPromo(gamStory,cyc,charPlayer(charJesus),charPlayer(charMary))
   EndIf
  EndIf 
  ;59. the nature of time
  If gamStory=59
   If InProximity(cyc,charPlayer(charJesus),50) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0)
  EndIf 
  ;60. the good samaritan
  If gamStory=60 And gamLocation=24
   If InProximity(cyc,charPlayer(charJesus),50) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0)
  EndIf
  ;61. samaritan delivery
  If gamStory=61
   If InProximity(cyc,charPlayer(charJesus),30) And pAnim(cyc)<20 And pHolding(cyc)>0 And weapPurpose(weapType(pHolding(cyc)))=>1 And weapPurpose(weapType(pHolding(cyc)))=<2
    TriggerPromo(gamStory,cyc,charPlayer(charJesus),0) 
   EndIf
  EndIf
  ;62. show us a sign
  If gamStory=62 And gamLocation=19
   If InProximity(cyc,charPlayer(charJesus),50)
    v=pFoc(charPlayer(charJesus))
    If v>0 And v<>cyc And charRelationship(pChar(v),charJesus)=<0
     If InProximity(charPlayer(charJesus),v,50) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),v) : AddRandomActors()
    EndIf
   EndIf
  EndIf 
  ;63. belief without seeing
  If gamStory=63 And gamLocation=20
   If InProximity(cyc,charPlayer(charJesus),50) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0)
  EndIf
  ;64. triumphant entry
  If gamStory=64 And gamLocation=27
   If InProximity(cyc,charPlayer(charJesus),50) And pX#(charPlayer(charJesus))<-100
    TriggerPromo(gamStory,cyc,charPlayer(charJesus),0) : AddRandomActors()
   EndIf
  EndIf
  ;65. call to the last supper
  If gamStory=65 And gamLocation=26
   If InProximity(cyc,charPlayer(charDisciple(1)),50) Then TriggerPromo(gamStory,cyc,charPlayer(charDisciple(1)),0)
  EndIf
  ;66. the last supper
  If gamStory=66 And gamLocation=21
   If InProximity(cyc,charPlayer(charJesus),70) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0) : AddRandomActors()
  EndIf
  ;67. moment of doubt
  If gamStory=67 And gamLocation=23
   If InProximity(cyc,charPlayer(charJesus),50) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0)
  EndIf
  ;68. do what you have to do
  If gamStory=68 And gamLocation=23
   If pAnim(cyc)=11 Or pAnim(cyc)=12
    If InProximity(cyc,charPlayer(charJesus),100)=0 Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0)
   EndIf
  EndIf
  ;69. conspiring with pilate
  If gamStory=69 And gamLocation=26
   If InProximity(cyc,charPlayer(charPilate),50) Then TriggerPromo(gamStory,cyc,charPlayer(charPilate),0)
  EndIf
  ;70. jesus arrested
  If gamStory=70 And gamLocation=23
   If InProximity(charPlayer(charPilate),charPlayer(charJesus),50) And AttackViable(charPlayer(charJesus))=>3
    If InProximity(cyc,charPlayer(charJesus),100) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),charPlayer(charPilate))
   EndIf
  EndIf
  ;71. jesus on trial
  If gamStory=71 And gamLocation=30
   If ReachedCord(pX#(cyc),pZ#(cyc),0,300,150)
    TriggerPromo(gamStory,cyc,charPlayer(charJesus),charPlayer(charPilate))
   EndIf
  EndIf
  ;+. thanked for helping
  If gamStory=>72 And promoUsed(136)=0
   If InProximity(cyc,charPlayer(charPilate),30) And weapType(pHolding(charPlayer(charPilate)))=20
    TriggerPromo(136,cyc,charPlayer(charPilate),0)
   EndIf
  EndIf
  ;72. the scourging
  If gamStory=72 And gamLocation=29
   If InProximity(cyc,charPlayer(charJesus),100) And InProximity(charPlayer(charGuard),charPlayer(charJesus),50) And AttackViable(charPlayer(charJesus))=>3
    For v=1 To no_plays
     If InProximity(v,charPlayer(charJesus),50) And charRole(pChar(v))=1 And pChar(v)<>charJesus And pChar(v)<>charGuard And pChar(v)<>charStar
      TriggerPromo(gamStory,v,charPlayer(charJesus),charPlayer(charGuard))
     EndIf
    Next
   EndIf
  EndIf
  ;73. carry the cross
  If gamStory=73 And gamLocation=30
   If InProximity(cyc,charPlayer(charJesus),50) And InProximity(charPlayer(charGuard),charPlayer(charJesus),50)
    TriggerPromo(gamStory,cyc,charPlayer(charJesus),charPlayer(charGuard))
    pHP(charPlayer(charJesus))=0
   EndIf
  EndIf
  ;+. cross delivery
  If gamStory=74 And gamLocation=30 And promoUsed(137)=0 And charCrucified(charJesus)=0
   If pZ#(charPlayer(charJesus))<-200 And InProximity(cyc,charPlayer(charJesus),50) And InProximity(charPlayer(charGuard),charPlayer(charJesus),50)
    TriggerPromo(137,cyc,charPlayer(charJesus),charPlayer(charGuard))
   EndIf
  EndIf
  ;74. the crucifixion
  If gamStory=74 And gamLocation=30 And charCrucified(charJesus)>0
   If InProximity(cyc,charPlayer(charJesus),50) And InProximity(charPlayer(charMary),charPlayer(charJesus),50)
    TriggerPromo(gamStory,cyc,charPlayer(charJesus),charPlayer(charMary))
   EndIf
  EndIf
  ;75. down from the cross
  If gamStory=75 And gamLocation=30 And charCrucified(charJesus)=0
   If InProximity(cyc,charPlayer(charJesus),50) Then TriggerPromo(gamStory,cyc,charPlayer(charJoseph),charPlayer(charMary))
  EndIf
  ;76. the entombment
  If gamStory=76 And gamLocation=22
   If InProximity(cyc,charPlayer(charJoseph),50) Then TriggerPromo(gamStory,cyc,charPlayer(charJoseph),charPlayer(charMary))
  EndIf
  ;77. the sealed tomb
  If gamStory=77 And gamLocation=22
   If InProximity(cyc,charPlayer(charGuard),50) Then TriggerPromo(gamStory,cyc,charPlayer(charGuard),0)
  EndIf
  ;78. the empty tomb
  If gamStory=78 And gamLocation=22 And charLocation(charJesus)<>22
   If InProximity(cyc,charPlayer(charGuard),50) Then TriggerPromo(gamStory,cyc,charPlayer(charGuard),0)
  EndIf
  ;79. the risen jesus
  If gamStory=79 And gamLocation=25
   If InProximity(cyc,charPlayer(charJesus),50) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0)
  EndIf
  ;80. jesus appears to the disciples
  If gamStory=80 And gamLocation=21
   If pFoc(cyc)>0 And FindDisciple(pChar(pFoc(cyc)))>0 And InProximity(cyc,pFoc(cyc),50)
    TriggerPromo(gamStory,cyc,charPlayer(charJesus),pFoc(cyc))
    AddRandomActors()
   EndIf
  EndIf
  ;81. the squabbling disciples
  If gamStory=81 And gamLocation=21 And charLocation(charJesus)<>21
   If pFoc(cyc)>0 And FindDisciple(pChar(pFoc(cyc)))>0 And InProximity(cyc,pFoc(cyc),50)
    TriggerPromo(gamStory,cyc,pFoc(cyc),0)
    AddRandomActors()
   EndIf
  EndIf
  ;82. the next generation
  If gamStory=82 And gamLocation=19
   If InProximity(cyc,charPlayer(charProtege),30) Then TriggerPromo(gamStory,cyc,charPlayer(charProtege),0)
  EndIf
  ;CIRCUMSTANTIAL DISCOURSES
  If gamStory=>6 And InProximity(cyc,charPlayer(charJesus),50) And charCrucified(charJesus)=0
   ;?. the opposite sex
   If pAnimTim(cyc)=30 And pAnimTim(cyc)>20 And pHugging(cyc)>0 And GetGender(pChar(pHugging(cyc)))<>GetGender(charStar) And pHugging(cyc)<>charPlayer(charJesus)
    If promoUsed(144)=0 Then TriggerPromo(144,cyc,charPlayer(charJesus),pHugging(cyc))
   EndIf
   ;?. let the dead bury the dead
   If promoUsed(145)=0
    For v=1 To no_plays
     If v<>cyc And v<>charPlayer(charJesus) And pAnim(v)=>162 And pAnim(v)=<163 And charAttacker(pChar(v))<>pChar(cyc)
      If InProximity(cyc,v,50) Then TriggerPromo(145,cyc,charPlayer(charJesus),v)
     EndIf
    Next
   EndIf
   ;?. healing offer
   randy=Rnd(0,10000)
   If (randy=<1 Or (randy=<10 And promoUsed(146)=0)) And (FindInjury(cyc)>0 Or MissingLimbs(cyc)>0)
    If promoBlock(146)=0 Then TriggerPromo(146,cyc,charPlayer(charJesus),0)
   EndIf
   ;?. the hem of his garment
   randy=Rnd(0,1000)
   If randy=<1 And InProximity(cyc,charPlayer(charJesus),20) And pAnim(cyc)<20 And pAnim(charPlayer(charJesus))<20
    If promoUsed(147)=0 Then TriggerPromo(147,cyc,charPlayer(charJesus),0) : pHP(charPlayer(charJesus))=0
   EndIf
   ;?. forgiveness of sins
   randy=Rnd(0,10000)
   If randy=0 And charSoul(charStar)<-100 And promoUsed(149)=0 And promoBlock(150)=0 Then TriggerPromo(149,cyc,charPlayer(charJesus),0)
   If randy=1 And charSoul(charStar)<-250 And promoUsed(150)=0 And promoBlock(149)=0 Then TriggerPromo(150,cyc,charPlayer(charJesus),0)
   ;?. vegetarian diet
   randy=Rnd(0,1000)
   If randy=<1 And pHolding(cyc)>0 And weapPurpose(weapType(pHolding(cyc)))=1
    If promoUsed(151)=0 Then TriggerPromo(151,cyc,charPlayer(charJesus),0) : charPromoVariable(charStar)=pHolding(cyc)
   EndIf
   ;?. material possessions
   If pHolding(cyc)>0 And weapPurpose(weapType(pHolding(cyc)))=<5 And promoUsed(153)=0
    randy=Rnd(0,10000)
    If randy=<1 Or (randy=<10 And weapType(pHolding(cyc))=20) Then TriggerPromo(153,cyc,charPlayer(charJesus),0) : charPromoVariable(charStar)=pHolding(cyc)
   EndIf
   ;?. live by the sword
   randy=Rnd(0,1000)
   If randy=<1 And pHolding(cyc)>0 And weapPurpose(weapType(pHolding(cyc)))=3
    If promoUsed(154)=0 Then TriggerPromo(154,cyc,charPlayer(charJesus),0) : charPromoVariable(charStar)=pHolding(cyc)
   EndIf
   ;?. alcoholism
   randy=Rnd(0,1000)
   If randy=<1 And pHolding(cyc)>0 And weapPurpose(weapType(pHolding(cyc)))=5
    If promoUsed(155)=0 Then TriggerPromo(155,cyc,charPlayer(charJesus),0) : charPromoVariable(charStar)=pHolding(cyc)
   EndIf
  EndIf
 EndIf
 ;NOVELTY SCENES
 ;crucified with jesus
 If gotim>200 And gamPromo=0 And gamLocation=30 And charCrucified(charStar)>0 And charCrucified(charJesus)>0 And promoUsed(113)=0
  TriggerPromo(113,cyc,charPlayer(charJesus),0)
 EndIf
 ;trigger trial
 If go=0 And gotim>100 And gamTrial>0 And gamPromo=0
  TriggerPromo(Rnd(111,112),charPlayer(charStar),charPlayer(charBarrabas),charPlayer(charPilate))
  AddRandomActors()
 EndIf
End Function

;//////////////////////////////////////////////////////////////////////////////
;---------------------------- STORY AI OVERRIDE -------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function StoryOverride(cyc)
 ;make disciples follow masters
 If gamStory=>5 And gamStory<>56 And gamStory<>57 And charPlayer(charJesus)>0 And charVisibility#(charJesus)>0.5
  If FindDisciple(pChar(cyc))>0 And pFocBlock(cyc)=0 Then pAgenda(cyc)=1 : pFoc(cyc)=charPlayer(charJesus) : pFocBlock(cyc)=100
 EndIf
 If pChar(cyc)=charProtege And promoUsed(82)>0 And charRelationship(pChar(cyc),charStar)>0 And charVisibility#(charStar)>0.5
  If pFocBlock(cyc)=0 Then pAgenda(cyc)=1 : pFoc(cyc)=charPlayer(charStar) : pFocBlock(cyc)=100
 EndIf
 ;haunted by satan
 If pChar(cyc)=charSatan And gamStory=<82 And charVisibility#(charStar)>0.5
  If pFocBlock(cyc)=0 Then pAgenda(cyc)=1 : pFoc(cyc)=charPlayer(charStar) : pFocBlock(cyc)=100
 EndIf
 ;pestered by family!
 If pFocBlock(cyc)=0
  If charSpouse(pChar(cyc))>0 And charPlayer(charSpouse(pChar(cyc)))>0 And charVisibility#(charSpouse(pChar(cyc)))>0.5
   pFoc(cyc)=charPlayer(charSpouse(pChar(cyc)))
   pAgenda(cyc)=1 : pFollow(cyc)=20 : pFocBlock(cyc)=100
  EndIf
  If charMother(pChar(cyc))>0 And charPlayer(charMother(pChar(cyc)))>0 And charVisibility#(charMother(pChar(cyc)))>0.5
   pFoc(cyc)=charPlayer(charMother(pChar(cyc)))
   pAgenda(cyc)=1 : pFollow(cyc)=20 : pFocBlock(cyc)=100
  EndIf
 EndIf
 ;pursue for promo
 If charPromo(pChar(cyc))>0 And pChar(cyc)<>charStar And charVisibility#(charStar)>0.5
  If pFocBlock(cyc)=0 Then pAgenda(cyc)=1 : pFoc(cyc)=charPlayer(charStar) : pFocBlock(cyc)=100
 EndIf
 ;1. john the baptist
 If gamStory=1 And gamLocation=19
  If charAngerTim(pChar(cyc),charBaptist)>0 Then charAngerTim(pChar(cyc),charBaptist)=0
  If pChar(cyc)=charBaptist Then pAgenda(cyc)=-1 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
  If charRole(pChar(cyc))=0 And pChar(cyc)<>charBaptist And pChar(cyc)<>charFalseProphet
   If pFocBlock(cyc)=0 And charPlayer(charBaptist)>0 Then pAgenda(cyc)=1 : pFoc(cyc)=charPlayer(charBaptist) : pFocBlock(cyc)=100
  EndIf
 EndIf
 ;false prophet following
 If gamStory=>2 And gamStory=<4
  If charRole(pChar(cyc))=0 And pChar(cyc)<>charJesus And pChar(cyc)<>charFalseProphet And pChar(cyc)<>charBaptist
   If pFocBlock(cyc)=0 And charPlayer(charFalseProphet)>0 Then pAgenda(cyc)=1 : pFoc(cyc)=charPlayer(charFalseProphet) : pFocBlock(cyc)=100
  EndIf
 EndIf
 ;2/3. secret jesus
 If gamStory=>1 And gamStory=<3 And gamLocation=19
  If pChar(cyc)=charFalseProphet And pTX#(cyc)>-50 Then pAgenda(cyc)=0 : pTX#(cyc)=Rnd(-350,-50) : pTZ#(cyc)=Rnd(-350,350)
  If pChar(cyc)=charJesus
   pAgenda(cyc)=-1 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
   If ReachedCord(pX#(cyc),pZ#(cyc),pTX#(cyc),pTZ#(cyc),10) And pSitAgenda(cyc)<125 Then pSitAgenda(cyc)=125
  EndIf
 EndIf
 ;4. temptations
 If gamStory=4 And gamLocation=20
  If pChar(cyc)=charJesus
   pAgenda(cyc)=-1 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
   If ReachedCord(pX#(cyc),pZ#(cyc),pTX#(cyc),pTZ#(cyc),10) And pSitAgenda(cyc)<625 Then pSitAgenda(cyc)=625
  EndIf
 EndIf
 ;6. art of meditation
 If gamStory=6 And gamLocation=11
  If pChar(cyc)=charJesus And pSitAgenda(cyc)<125 Then pSitAgenda(cyc)=125
 EndIf
 ;7. water in the well
 If gamStory=7 And gamLocation=18
  If pChar(cyc)=charJesus
   While ReachedCord(pTX#(cyc),pTZ#(cyc),0,0,40) Or ReachedCord(pTX#(cyc),pTZ#(cyc),0,0,60)=0
    pTX#(cyc)=Rnd(-60,60) : pTZ#(cyc)=Rnd(-60,60)
   Wend
   pAgenda(cyc)=-1 : pSitAgenda(cyc)=0
  EndIf
 EndIf
 ;8/9. water into wine
 If gamStory=>8 And gamStory=<9 And gamLocation=10
  If pChar(cyc)=charJesus Then pAgenda(cyc)=-1 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc)) : pSitAgenda(cyc)=0
  If pChar(cyc)=charMary And gamStory=8 Then pAgenda(cyc)=-1 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
 EndIf
 ;10/11. feeding the thousands
 If gamStory=>10 And gamStory=<11 And gamLocation=8
  If pChar(cyc)=charJesus
   pAgenda(cyc)=-1 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
   If ReachedCord(pX#(cyc),pZ#(cyc),pTX#(cyc),pTZ#(cyc),10) And pSitAgenda(cyc)<125 Then pSitAgenda(cyc)=125
  EndIf
  If charRole(pChar(cyc))=0 And pChar(cyc)<>charJesus
   If pFocBlock(cyc)=0 And charPlayer(charJesus)>0 Then pAgenda(cyc)=1 : pFoc(cyc)=charPlayer(charJesus) : pFocBlock(cyc)=100
   If InProximity(cyc,charPlayer(charJesus),50) And pSitAgenda(cyc)<125 Then pSitAgenda(cyc)=125
  EndIf
 EndIf 
 ;12. the violent man
 If gamStory=12 And gamLocation=7
  If pChar(cyc)=charViolent And gamPromo<>12 Then charMind(pChar(cyc))=-1000  
  If pChar(cyc)=charJesus And charPlayer(charViolent)>0 And InProximity(charPlayer(charStar),charPlayer(charViolent),50)
   If pFocBlock(cyc)=0 Then pAgenda(cyc)=1 : pFollow(cyc)=40 : pFoc(cyc)=charPlayer(charViolent) : pFocBlock(cyc)=100 : pSitAgenda(cyc)=0
  EndIf
 EndIf
 ;14/15. message from mary
 If gamStory=14 And gamLocation=14  
  If pChar(cyc)=charMary And pFocBlock(cyc)=0 Then pAgenda(cyc)=1 : pFollow(cyc)=30 : pFoc(cyc)=charPlayer(charStar) : pFocBlock(cyc)=100
 EndIf
 ;16. healing the leper
 If gamStory=16 And gamLocation=2
  If pChar(cyc)=charLeper
   If pFocBlock(cyc)=0 And charPlayer(charJesus)>0 Then pAgenda(cyc)=1 : pFollow(cyc)=40 : pFoc(cyc)=charPlayer(charJesus) : pFocBlock(cyc)=100
  EndIf
 EndIf
 ;17/18. cleansing the temple
 If gamStory=17 And gamLocation=26
  If pChar(cyc)=charJesus Then charMind(pChar(cyc))=-250
  If pChar(cyc)<>charJesus
   If pFocBlock(cyc)=0 And charPlayer(charJesus)>0 Then pAgenda(cyc)=1 : pFoc(cyc)=charPlayer(charJesus) : pFocBlock(cyc)=100
  EndIf
 EndIf
 ;19/20. sacrifice in the temple
 If gamStory=>19 And gamStory=<20 And gamLocation=26
  If pChar(cyc)=charJesus
   While ReachedCord(pTX#(cyc),pTZ#(cyc),0,0,15) Or ReachedCord(pTX#(cyc),pTZ#(cyc),0,0,30)=0
    pTX#(cyc)=Rnd(-30,30) : pTZ#(cyc)=Rnd(-30,30)
   Wend
   pAgenda(cyc)=-1 : pSitAgenda(cyc)=0
  EndIf
 EndIf
 ;22/23. jesus imprisoned
 If gamStory=>22 And gamStory=<23 And gamLocation=29
  If pChar(cyc)=charJesus And gamPromo<>23 And pSitAgenda(cyc)<125 Then pSitAgenda(cyc)=125
  If pChar(cyc)=charGuard Then pAgenda(cyc)=-1 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
 EndIf
 ;24. walking on water
 If gamStory=24 And gamLocation=11
  If pChar(cyc)=charJesus
   If pTX#(cyc)<150 Or pSatisfied(cyc)>0 Then pTX#(cyc)=Rnd(150,400) : pTZ#(cyc)=Rnd(-300,0) : pSatisfied(cyc)=0
   pAgenda(cyc)=0 : pSitAgenda(cyc)=0
  Else
   If pFocBlock(cyc)=0 And charPlayer(charJesus)>0 Then pFoc(cyc)=charPlayer(charJesus) : pFocBlock(cyc)=100
   If pAgenda(cyc)=1 Then pAgenda(cyc)=0
  EndIf 
 EndIf
 ;26. the possessed man
 If gamStory=26 And gamLocation=16
  If pChar(cyc)=charPossessed And gamPromo<>26 Then charMind(pChar(cyc))=-1000 
  If pChar(cyc)=charJesus And charPlayer(charPossessed)>0 And InProximity(charPlayer(charStar),charPlayer(charPossessed),50)
   If pFocBlock(cyc)=0 Then pAgenda(cyc)=1 : pFollow(cyc)=40 : pFoc(cyc)=charPlayer(charPossessed) : pFocBlock(cyc)=100 : pSitAgenda(cyc)=0
  EndIf
 EndIf
 ;28. moving mountains
 If gamStory=28 And gamLocation=9
  ;If pChar(cyc)=charJesus Then pAgenda(cyc)=-1 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
 EndIf
 ;29. clouds of heaven
 If gamStory=>29 And gamStory=<30 And gamLocation=3
  If gamStory=29 And pChar(cyc)=charJesus
   pAgenda(cyc)=-1 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
   If ReachedCord(pX#(cyc),pZ#(cyc),pTX#(cyc),pTZ#(cyc),10) And pSitAgenda(cyc)<125 Then pSitAgenda(cyc)=125
  EndIf
  If gamStory=30 And pChar(cyc)=charJesus
   If pTX#(cyc)<250 Then pAgenda(cyc)=-1 : pTX#(cyc)=Rnd(250,400) : pTZ#(cyc)=Rnd(-250,250)
  EndIf
 EndIf
 ;30. transfiguration
 If gamStory=30 And gamLocation=4
  If pChar(cyc)=charJesus Then pAgenda(cyc)=-1 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
 EndIf
 ;34/35. the stoning
 If gamStory=>34 And gamStory=<35 And gamPromo<>35 And gamLocation=22
  If pChar(cyc)=charJesus
   If gamStory=34
    pAgenda(cyc)=-1 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
    If ReachedCord(pX#(cyc),pZ#(cyc),pTX#(cyc),pTZ#(cyc),10) And pSitAgenda(cyc)<125 Then pSitAgenda(cyc)=125
   EndIf
   If gamStory=35 Then pAgenda(cyc)=1 : pFoc(cyc)=charPlayer(charStar)
  EndIf 
  If pChar(cyc)<>charJesus And charRole(pChar(cyc))<>1
   If ReachedCord(pX#(charPlayer(charStar)),pZ#(charPlayer(charStar)),0,0,100) Or gamStory=35
    pAgenda(cyc)=1 : pFoc(cyc)=charPlayer(charStar)
    If pChar(cyc)<>charJesus Then charAngerTim(pChar(cyc),charStar)=1000
   Else
    pAgenda(cyc)=0
    While ReachedCord(pTX#(cyc),pTZ#(cyc),0,0,100)
     pTX#(cyc)=Rnd(-200,200) : pTZ#(cyc)=Rnd(-200,200)
    Wend
   EndIf
  EndIf
 EndIf
 ;36. hand healing
 If gamStory=36
  If pChar(cyc)=charHandless
   If pFocBlock(cyc)=0 And charPlayer(charJesus)>0 Then pAgenda(cyc)=1 : pFollow(cyc)=40 : pFoc(cyc)=charPlayer(charJesus) : pFocBlock(cyc)=100
  EndIf
 EndIf
 ;38. crippled man
 If gamStory=38 And gamLocation=26
  If pChar(cyc)=charCripple Or pChar(cyc)=charJesus 
   pAgenda(cyc)=-1 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
  EndIf
 EndIf
 ;40. blind man
 If gamStory=40
  If pChar(cyc)=charJesus And charPlayer(charBlind)>0 And InProximity(charPlayer(charStar),charPlayer(charBlind),50)
   If pFocBlock(cyc)=0 Then pAgenda(cyc)=1 : pFollow(cyc)=40 : pFoc(cyc)=charPlayer(charBlind) : pFocBlock(cyc)=100
  EndIf
 EndIf
 ;42. centurion's faith
 If gamStory=42 And gamLocation=30
  If pChar(cyc)=charCenturion And charPlayer(charJesus)>0
   If pFocBlock(cyc)=0 Then pAgenda(cyc)=1 : pFollow(cyc)=40 : pFoc(cyc)=charPlayer(charJesus) : pFocBlock(cyc)=100
  EndIf
 EndIf
 ;44-46. death of lazarus
 If gamStory=>44 And gamStory=<46 And gamLocation=27
  If pChar(cyc)=charMartha Or pChar(cyc)=charLazarus Or (pChar(cyc)=charJesus And gamStory=46)
   pAgenda(cyc)=-1 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
  EndIf
 EndIf
 ;47. the cost of resurrection / lazarus aftermath
 If gamStory=47
  If pChar(cyc)=charJesus And pAnim(cyc)<20
   If gamPromo<>47 Or promoTim<350 Then charHealth(charJesus)=charHealth(charJesus)/2 : pHP(cyc)=0
   pInjured(cyc,5)=1000
  EndIf
  If pChar(cyc)=charLazarus Then pAgenda(cyc)=-1 : pTX#(cyc)=0 : pTZ#(cyc)=200 
  For v=1 To no_plays
   If pChar(cyc)<>charJesus And pChar(cyc)<>charLazarus And charPlayer(charLazarus)>0
    If pFocBlock(v)=0 Then pAgenda(v)=1 : pFoc(v)=charPlayer(charLazarus) : pFocBlock(v)=100
   EndIf
  Next
 EndIf
 ;48. near death experience
 If gamStory=48 And gamLocation<>27
  If pChar(cyc)=charJesus Then pAgenda(cyc)=1 : pFollow(cyc)=40 : pFoc(cyc)=charPlayer(charStar) : pFocBlock(cyc)=100
 EndIf
 ;50. cursing the tree
 If gamStory=50 And gamLocation=10
  If pChar(cyc)=charJesus Then pAgenda(cyc)=-1 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc)) : pSitAgenda(cyc)=0
 EndIf
 ;51. become as children
 If gamStory=51 And charPlayer(charJesus)>0 And gamPromo<>51
  If pChar(cyc)=charChild Or charAge(pChar(cyc))<18 Then pAgenda(cyc)=1 : pFoc(cyc)=charPlayer(charJesus) : pFocBlock(cyc)=100
 EndIf
 ;52. confession of christ
 If gamStory=52 And gamLocation=15
  If pChar(cyc)=charJesus
   pAgenda(cyc)=-1 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
   If ReachedCord(pX#(cyc),pZ#(cyc),pTX#(cyc),pTZ#(cyc),10) And pSitAgenda(cyc)<125 Then pSitAgenda(cyc)=125
  EndIf
 EndIf
 ;54. the lord's prayer
 If gamStory=54 And gamLocation=9
  If pChar(cyc)=charJesus
   pAgenda(cyc)=-1 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
   If ReachedCord(pX#(cyc),pZ#(cyc),pTX#(cyc),pTZ#(cyc),10) And pSitAgenda(cyc)<125 Then pSitAgenda(cyc)=125
  EndIf
  If pChar(cyc)<>charJesus And FindDisciple(pChar(cyc))>0
   If pFocBlock(cyc)=0 And charPlayer(charJesus)>0 Then pAgenda(cyc)=1 : pFoc(cyc)=charPlayer(charJesus) : pFocBlock(cyc)=100
   If InProximity(cyc,charPlayer(charJesus),50) And pSitAgenda(cyc)<125 Then pSitAgenda(cyc)=125
  EndIf
 EndIf 
 ;55. sending out the disciples
 If gamStory=55 And gamLocation=17
  If pChar(cyc)=charJesus Or FindDisciple(pChar(cyc))>0
   pAgenda(cyc)=-1 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc)) : pSitAgenda(cyc)=0
   If pChar(cyc)<>charJesus And pFocBlock(cyc)=0 Then pFoc(cyc)=charPlayer(charJesus) : pFocBlock(cyc)=100
  EndIf
 EndIf
 ;58. time is running out
 If gamStory=58 And gamLocation=31
  If pChar(cyc)=charJesus Or pChar(cyc)=charMary
   pAgenda(cyc)=-1 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
   If pChar(cyc)=charJesus And ReachedCord(pX#(cyc),pZ#(cyc),pTX#(cyc),pTZ#(cyc),10) And pSitAgenda(cyc)<125 Then pSitAgenda(cyc)=125
   If pChar(cyc)=charMary Then pSitAgenda(cyc)=0
  EndIf
 EndIf
 ;60/61. the good samaritan
 If gamStory=>60 And gamStory=<61 And gamLocation=24
  If pChar(cyc)=charJesus
   pAgenda(cyc)=0
   While pTX#(cyc)<-125 Or pTX#(cyc)>125 Or pTZ#(cyc)<80 Or pTZ#(cyc)>135
    pTX#(cyc)=Rnd(-125,125) : pTZ#(cyc)=Rnd(80,135)
   Wend
  EndIf
 EndIf
 ;64. triumphant entry
 If (gamStory=64 Or (gamStory=65 And charPlayer(charJesus)>0)) And gamLocation=27
  If pChar(cyc)=charJesus
   pAgenda(cyc)=0
   While pTX#(cyc)<-300 Or pTX#(cyc)>-150 Or pTZ#(cyc)<-25 Or pTZ#(cyc)>25
    pTX#(cyc)=Rnd(-300,-150) : pTZ#(cyc)=Rnd(-25,25)
   Wend
  Else
   pAgenda(cyc)=-1 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
   If pFocBlock(cyc)=0 Then pFoc(cyc)=charPlayer(charJesus) : pFocBlock(cyc)=100
  EndIf
  pSitAgenda(cyc)=0
 EndIf
 ;65. call to the last supper
 If gamStory=65 And gamLocation=26  
  If pChar(cyc)=charDisciple(1) And pFocBlock(cyc)=0 Then pAgenda(cyc)=1 : pFollow(cyc)=30 : pFoc(cyc)=charPlayer(charStar) : pFocBlock(cyc)=100
 EndIf
 ;66. the last supper
 If gamStory=66 And gamLocation=21
  pAgenda(cyc)=-1 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
  If gamPromo<>66 Or pChar(cyc)<>charJesus
   If ReachedCord(pX#(cyc),pZ#(cyc),pTX#(cyc),pTZ#(cyc),10) Then pSitAgenda(cyc)=125
  EndIf
  If pChar(cyc)<>charJesus And FindDisciple(pChar(cyc))>0
   If pFocBlock(cyc)=0 And charPlayer(charJesus)>0 Then pFoc(cyc)=charPlayer(charJesus) : pFocBlock(cyc)=100
  EndIf
 EndIf
 ;67/68. garden of gethsemane
 If gamStory=>67 And gamStory=<68 And gamLocation=23
  If pChar(cyc)=charJesus
   pAgenda(cyc)=-1 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
   If gamStory=67 And gamPromo<>67 Then pSitAgenda(cyc)=0
   If gamStory=68 And pSitAgenda(cyc)<125 Then pSitAgenda(cyc)=125
  EndIf
  If pChar(cyc)<>charJesus And FindDisciple(pChar(cyc))>0
   If pFocBlock(cyc)=0 And charPlayer(charJesus)>0 Then pAgenda(cyc)=1 : pFoc(cyc)=charPlayer(charJesus) : pFocBlock(cyc)=100
   If InProximity(cyc,charPlayer(charJesus),100) And pSitAgenda(cyc)<125 Then pSitAgenda(cyc)=125
  EndIf
 EndIf
 ;69/70. take us to him
 If gamStory=>69 And gamStory=<70
  If pChar(cyc)=charPilate Or (gamStory=70 And charRole(pChar(cyc))=1) 
   If pFocBlock(cyc)=0
    pAgenda(cyc)=1 : pFoc(cyc)=charPlayer(charStar) : pFocBlock(cyc)=100
    If pChar(cyc)=charPilate Then pFollow(cyc)=30
    If charPlayer(charJesus)>0 Then pFoc(cyc)=charPlayer(charJesus) : charAngerTim(pChar(cyc),charJesus)=100
   EndIf
  EndIf
 EndIf
 ;71. jesus on trial
 If gamStory=71 And gamLocation=30
  If pChar(cyc)=charJesus Or pChar(cyc)=charPilate Then pAgenda(cyc)=-1 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
 EndIf
 ;72. jesus scourged
 If gamStory=72 Or (gamStory=71 And gamLocation<>30)
  If pChar(cyc)=charPilate Or pChar(cyc)=charGuard Or charRole(pChar(cyc))=1
   If pFocBlock(cyc)=0 And charPlayer(charJesus)>0
    pAgenda(cyc)=1 : pFoc(cyc)=charPlayer(charJesus) : pFocBlock(cyc)=100
    charAngerTim(pChar(cyc),charJesus)=100
   EndIf
  Else
   While ReachedCord(pTX#(cyc),pTZ#(cyc),pX#(charPlayer(charJesus)),pZ#(charPlayer(charJesus)),50)
    pTX#(cyc)=Rnd(areaSpawnX1#(gamLocation),areaSpawnX2#(gamLocation))
    pTZ#(cyc)=Rnd(areaSpawnZ1#(gamLocation),areaSpawnZ2#(gamLocation))
    pAgenda(cyc)=0
   Wend
  EndIf
 EndIf
 ;+. thanked for helping
 If gamStory=>72 And promoUsed(136)=0
  If pChar(cyc)=charPilate And weapType(pHolding(cyc))=20
   If pFocBlock(cyc)=0 Then pAgenda(cyc)=1 : pFollow(cyc)=25 : pFoc(cyc)=charPlayer(charStar) : pFocBlock(cyc)=100
  EndIf
 EndIf
 ;73. carrying the cross
 If gamStory=73 Or (gamStory=74 And charCrucified(charJesus)=0)
  If pChar(cyc)=charJesus
   If weapType(pHolding(cyc))=21
    If gamLocation=29 Then pAgenda(cyc)=-1 : pTX#(cyc)=370 : pTZ#(cyc)=25
    If gamLocation=30 Then pAgenda(cyc)=-1 : pTX#(cyc)=115 : pTZ#(cyc)=-215
   Else
    For v=1 To no_weaps
     If weapID(v)=weapStock Then pAgenda(cyc)=-1 : pTX#(cyc)=weapX#(v) : pTZ#(cyc)=weapZ#(v)
    Next
   EndIf
   pSitAgenda(cyc)=0
  EndIf
  If pChar(cyc)=charGuard And charPlayer(charJesus)>0
   If pFocBlock(cyc)=0 Then pAgenda(cyc)=1 : pFollow(cyc)=30 : pFoc(cyc)=charPlayer(charJesus) : pFocBlock(cyc)=100
  EndIf
 EndIf
 ;74. the crucifixion
 If (gamStory=74 And gamLocation=30 And charCrucified(charJesus)>0) Or gamStory=75 Or (gamStory=76 And gamLocation=30)
  If pChar(cyc)=charMary Or pChar(cyc)=charJoseph Or pChar(cyc)=charDisciple(4) Or pChar(cyc)=charDisciple(10)
   pAgenda(cyc)=-1 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
   If pFocBlock(cyc)=0 Then pFoc(cyc)=charPlayer(charJesus) : pFocBlock(cyc)=100
   If (gamStory=75 And gamPromo<>75) Or (gamPromo=75 And pChar(cyc)<>charMary)
    If charCrucified(charJesus)=0 And pChar(cyc)<>charJoseph
     If ReachedCord(pX#(cyc),pZ#(cyc),pTX#(cyc),pTZ#(cyc),10) And pSitAgenda(cyc)<125 Then pSitAgenda(cyc)=125
    EndIf
   EndIf
  EndIf
 EndIf
 ;76. the entombment
 If gamStory=>76 And gamStory=<77 And gamLocation=22
  If pChar(cyc)=charMary Or pChar(cyc)=charJoseph
   pAgenda(cyc)=-1 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
   If pChar(cyc)=charMary And ReachedCord(pX#(cyc),pZ#(cyc),pTX#(cyc),pTZ#(cyc),10) And pSitAgenda(cyc)<125 Then pSitAgenda(cyc)=125
  EndIf
 EndIf
 ;77/78. the sealed tomb
 If gamStory=>77 And gamStory=<78
  If pChar(cyc)=charGuard Then pAgenda(cyc)=-1 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
  If pChar(cyc)=charJesus And pSitAgenda(cyc)<625 Then pSitAgenda(cyc)=625
 EndIf
 ;79. the risen jesus
 If gamStory=79 And gamLocation=25
  If pChar(cyc)=charJesus And pFocBlock(cyc)=0 Then pAgenda(cyc)=1 : pFoc(cyc)=charPlayer(charStar) : pFocBlock(cyc)=100
 EndIf
 ;80. jesus appears to the disciples
 If gamStory=80 And gamLocation=21 
  If pChar(cyc)=charJesus Then pAgenda(cyc)=-1 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
 EndIf
 ;82. the next generation
 If gamStory=>82 And gamStory=<83 And gamPromo<>82 And gamLocation=19
  If pChar(cyc)=charProtege
   pAgenda(cyc)=-1 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
   If ReachedCord(pX#(cyc),pZ#(cyc),pTX#(cyc),pTZ#(cyc),10) Then pSitAgenda(cyc)=125
  EndIf
 EndIf
 ;trial positions
 If gamTrial>0 And gamLocation=30
  If pZ#(cyc)<250
   While pTX#(cyc)<-100 Or pTX#(cyc)>100 Or pTZ#(cyc)<100 Or pTZ#(cyc)>200
    pAgenda(cyc)=-1 : pTX#(cyc)=Rnd(-100,100) : pTZ#(cyc)=Rnd(100,200)
   Wend
  EndIf
  If pChar(cyc)=charBarrabas Then pAgenda(cyc)=-1 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
  If pChar(cyc)=charPilate Then pAgenda(cyc)=-1 : pTX#(cyc)=0 : pTZ#(cyc)=275
 EndIf
 ;surround crucifixions
 If gamLocation=30 And gamStory<>74
  If charCrucified(charStar)>0 And charHealth(charStar)>0 And pChar(cyc)<>charStar
   If pFocBlock(cyc)=0 And charPlayer(charStar)>0 Then pAgenda(cyc)=1 : pFoc(cyc)=charPlayer(charStar) : pFocBlock(cyc)=100
  EndIf
  If charCrucified(charJesus)>0 And charHealth(charJesus)>0 And pChar(cyc)<>charJesus
   If pFocBlock(cyc)=0 And charPlayer(charJesus)>0 Then pAgenda(cyc)=1 : pFoc(cyc)=charPlayer(charJesus) : pFocBlock(cyc)=100
  EndIf 
  If charCrucified(charBarrabas)>0 And charHealth(charBarrabas)>0 And pChar(cyc)<>charBarrabas
   If pFocBlock(cyc)=0 And charPlayer(charBarrabas)>0 Then pAgenda(cyc)=1 : pFoc(cyc)=charPlayer(charBarrabas) : pFocBlock(cyc)=100
  EndIf
  If charCrucified(charBaptist)>0 And charHealth(charBaptist)>0 And pChar(cyc)<>charBaptist
   If pFocBlock(cyc)=0 And charPlayer(charBaptist)>0 Then pAgenda(cyc)=1 : pFoc(cyc)=charPlayer(charBaptist) : pFocBlock(cyc)=100
  EndIf
 EndIf
End Function

;DEATH VIABLE?
Function DeathViable(char)
 viable=1
 ;key to story
 If char=charStar And gamStory=35 Then viable=0 
 If char=charJesus Then viable=0 
 If char=charBaptist And gamStory=<21 Then viable=0 
 If char=charFalseProphet And gamStory=<6 Then viable=0 
 If char=charMary And gamStory=<77 Then viable=0 
 If char=charPilate And gamStory=<78 Then viable=0
 If char=charViolent And gamStory=<13 Then viable=0 
 If char=charLeper And gamStory=<16 Then viable=0 
 If char=charGuard And gamStory=<78 Then viable=0 
 If char=charPossessed And gamStory=<27 Then viable=0 
 If char=charSatan And gamStory=<82 Then viable=0 
 If char=charHandless And gamStory=<36 Then viable=0
 If char=charCripple And gamStory=<38 Then viable=0 
 If char=charBlind And gamStory=<40 Then viable=0 
 If char=charCenturion And gamStory=<42 Then viable=0 
 If char=charMartha And gamStory=<46 Then viable=0 
 If char=charLazarus And gamStory=<46 Then viable=0 
 If char=charChild And gamStory=<51 Then viable=0 
 If char=charSamaritan And gamStory=<61 Then viable=0 
 If char=no_chars And (gamStory=60 Or gamStory=61) Then viable=0 ;samaritan dump
 If char=charLazarus And gamStory=<76 Then viable=0 
 If gamStory=<81
  For count=1 To 10
   If char=charDisciple(count) Then viable=0
  Next
 EndIf
 ;protect promos
 If screen=50 And go=0
  If gamPromo>0 Or gamTrial>0 Then viable=0 
 EndIf
 Return viable
End Function

;DESCRIBE DESTINY
Function DescribeDestiny(char,x,y)
 destiny$=""
 If char=charStar Then destiny$="This character is destined to be the star..."
 If char=charJesus Then destiny$="This character is destined to be the Messiah..."
 If char=charBaptist Then destiny$="This character is destined to be the Baptist..." 
 If char=charFalseProphet Then destiny$="This character is destined to be a false prophet..." 
 If char=charMary Then destiny$="This character is destined to be the parent of "+charName$(charJesus)+"..." 
 If char=charPilate Then destiny$="This character is destined to be the Governor..."
 If char=charViolent Then destiny$="This character is destined to be violent..." 
 If char=charLeper Then destiny$="This character is destined to be a leper..." 
 If char=charGuard Then destiny$="This character is destined to be a Roman guard..." 
 If char=charPossessed Then destiny$="This character is destined to be possessed..." 
 If char=charSatan Then destiny$="This character is destined to be Satan..." 
 If char=charHandless Then destiny$="This character is destined to lose their hand..."
 If char=charCripple Then destiny$="This character is destined to be crippled..." 
 If char=charBlind Then destiny$="This character is destined to be blind..." 
 If char=charCenturion Then destiny$="This character is destined to be the Centurion..." 
 If char=charMartha Then destiny$="This character is destined to lose a parent..." 
 If char=charLazarus Then destiny$="This character is destined to rise from the dead..."  
 If char=charChild Then destiny$="This character is destined to be a child..."  
 If char=charSamaritan Then destiny$="This character is destined to be left for dead..."  
 If char=charJoseph Then destiny$="This character is destined to help bury "+charName$(charJesus)+"..."  
 If char=charProtege Then destiny$="This character is destined to be your protégé..."  
 For count=1 To 10
  If char=charDisciple(count) Then destiny$="This character is destined to be a disciple of "+charName$(charJesus)+"..."
 Next
 SetFont fontStory(2)
 Outline(destiny$,x,y,0,0,0,255,50,50)
End Function

;FIND DISCIPLESHIP
Function FindDisciple(char)
 value=0
 For count=1 To 10
  If char=charDisciple(count) Then value=count
 Next
 Return value
End Function