;//////////////////////////////////////////////////////////////////////////////
;------------------------ MUHAMMAD PROJECT: STORYLINES ------------------------
;//////////////////////////////////////////////////////////////////////////////

;//////////////////////////////////////////////////////////////////////////////
;----------------------------- DESCRIBE SCENE ---------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function DescribeScene$(story)
 scene$=""
 If story=1 Then scene$="The Night Of Power" : optTargetLocation=18
 If story=2 Then scene$="The Message" : optTargetLocation=14
 If story=3 Then scene$="Take Me Home" : optTargetLocation=14
 If story=4 Then scene$="Comforted By Khadijah" : optTargetLocation=9
 If story=5 Then scene$="Confident Preaching" : optTargetLocation=14
 If story=6 Then scene$="Giving Up" : optTargetLocation=14
 If story=7 Then scene$="Death Of Khadijah" : optTargetLocation=9
 If story=8 Then scene$="Seeing As I Do" : optTargetLocation=18
 If story=9 Then scene$="Learning To Pray" : optTargetLocation=15
 If story=10 Then scene$="Abused Slave" : optTargetLocation=10
 If story=11 Then scene$="Freed Slave" : optTargetLocation=10
 If story=12 Then scene$="Abused Woman" : optTargetLocation=11
 If story=13 Then scene$="Infanticide" : optTargetLocation=8
 If story=14 Then scene$="Invisible Eye" : optTargetLocation=12
 If story=15 Then scene$="Day Of Judgment" : optTargetLocation=15
 If story=16 Then scene$="Uniform Dress" : optTargetLocation=16
 If story=17 Then scene$="Changing Costumes" : optTargetLocation=16
 If story=18 Then scene$="Demand For A Sign" : optTargetLocation=20
 If story=19 Then scene$="Magnetism" : optTargetLocation=20
 If story=20 Then scene$="Wicked Children" : optTargetLocation=19
 If story=21 Then scene$="Seeking Sanctuary" : optTargetLocation=13
 If story=22 Then scene$="Confronting Christians" : optTargetLocation=17
 If story=23 Then scene$="The Satanic Verses" : optTargetLocation=17
 If story=24 Then scene$="Assimilating With Jews" : optTargetLocation=6
 If story=25 Then scene$="Impressed By Jews" : optTargetLocation=6
 If story=26 Then scene$="Inviting Muslims To Medina" : optTargetLocation=14
 If story=27 Then scene$="The Hijrah" : optTargetLocation=10
 If story=28 Then scene$="Call To Prayer" : optTargetLocation=6
 If story=29 Then scene$="Miraculous Water" : optTargetLocation=6
 If story=30 Then scene$="Pledge Of War" : optTargetLocation=2
 If story=31 Then scene$="Necessity Of War" : optTargetLocation=6
 If story=32 Then scene$="Strengthened For War" : optTargetLocation=2
 If story=33 Then scene$="Battle Of Badr" : optTargetLocation=10
 If story=34 Then scene$="Respect The Fallen" : optTargetLocation=10
 If story=35 Then scene$="Prisoners Of War" : optTargetLocation=4
 If story=36 Then scene$="Nature Of Time" : optTargetLocation=3
 If story=37 Then scene$="Confident Quraysh" : optTargetLocation=10
 If story=38 Then scene$="Battle Of Uhud" : optTargetLocation=2
 If story=39 Then scene$="Left For Dead" : optTargetLocation=6
 If story=40 Then scene$="Back From The Dead" : optTargetLocation=2
 If story=41 Then scene$="Near Death Experience" : optTargetLocation=1
 If story=42 Then scene$="The Flood" : optTargetLocation=6
 If story=43 Then scene$="Restoring Balance" : optTargetLocation=11
 If story=44 Then scene$="Multiple Wives" : optTargetLocation=6
 If story=45 Then scene$="Kept Out Of Mecca" : optTargetLocation=10
 If story=46 Then scene$="Biased Treaty" : optTargetLocation=14
 If story=47 Then scene$="Pledge Of Good Pleasure" : optTargetLocation=10
 If story=48 Then scene$="Sleeper Cells" : optTargetLocation=14
 If story=49 Then scene$="Consolidating Power" : optTargetLocation=6
 If story=50 Then scene$="Marching On Mecca" : optTargetLocation=10
 If story=51 Then scene$="Fall Of Quraysh" : optTargetLocation=10
 If story=52 Then scene$="Purifying The Ka'ba" : optTargetLocation=14
 If story=53 Then scene$="Circling The Ka'ba" : optTargetLocation=14
 If story=54 Then scene$="Stoning Satan" : optTargetLocation=15
 If story=55 Then scene$="Atop The Ka'ba" : optTargetLocation=14
 If story=56 Then scene$="Farewell Address" : optTargetLocation=15
 If story=57 Then scene$="Loyalty To Medina" : optTargetLocation=10
 If story=58 Then scene$="Death Of Muhammad" : optTargetLocation=6
 If story=59 Then scene$="Squabbling Disciples" : optTargetLocation=6
 If story=60 Then scene$="The Next Generation" : optTargetLocation=18
 If story=61 Then scene$="Completed" : optTargetLocation=14
 Return scene$
End Function

;//////////////////////////////////////////////////////////////////////////////
;-------------------------- PREPARE STORY ELEMENTS ----------------------------
;//////////////////////////////////////////////////////////////////////////////
Function PrepareStory()
 ;keep population within limits
 ;If areaInhabitable(gamLocation)>1 Then IncreasePopulation(gamLocation,optPopulation/4,-1)
 ReducePopulation(gamLocation,optPopulation,-1)
 ;update role based on costume
 ;For char=1 To no_chars
  ;UpdateRole(char)
 ;Next
 ;ensure quraysh/muslim population
 If gamStory=>16
  While CountPopulation(0,1)<40
   Repeat
    newbie=Rnd(1,no_chars) 
   Until charRole(newbie)=0 And DeathViable(newbie) And newbie<>charStar And newbie<>charJesus
   ChangeRole(newbie,1)
  Wend
  While CountPopulation(0,2)<40
   Repeat
    newbie=Rnd(1,no_chars) 
   Until charRole(newbie)=0 And DeathViable(newbie) And newbie<>charStar And newbie<>charJesus
   ChangeRole(newbie,2)
  Wend
 EndIf
 ;uniform dress
 If gamStory=>17
  For char=1 To no_chars
   If charRole(char)=2 And char<>charStar And char<>charJesus And char<>charChrist And char<>charChristian And char<>charUbbay
    AdoptCostume(char,2)
   EndIf
  Next
 EndIf
 ;1. meditating on Mt. Hira
 If gamStory=1 
  ReducePopulation(18,0,-1)
  char=charJesus : MoveToLocation(char,18) : charX#(char)=-90 : charY#(char)=220 : charZ#(char)=-10 : charA#(char)=135 : charAnim(char)=154
  MessUpCharacter(charJesus,1)
 EndIf
 ;2. preaching in Mecca
 If gamStory=2 Or gamStory=5
  MoveToLocation(charPilate,14)
  IncreasePopulation(14,15,-1)
  For char=1 To no_chars
   If charLocation(char)=14 And char<>charStar
    If charX#(char)<100 Or charZ#(char)<70 Then charX#(char)=Rnd(100,300) : charZ#(char)=Rnd(70,250)
   EndIf
  Next
  char=charJesus : MoveToLocation(char,14) : charX#(char)=130 : charY#(char)=37 : charZ#(char)=37 : charA#(char)=315 : charAnim(char)=21
 EndIf
 If gamStory=3 Then MoveToLocation(charJesus,14)
 ;4. comforted by khadijah
 If gamStory=<6 Then MoveToLocation(charKhadijah,9)
 If gamStory=4
  char=charJesus : MoveToLocation(char,gamLocation)
  If charA#(charStar)=180 Then charX#(char)=charX#(charStar)+5 : charZ#(char)=charZ#(charStar)+15
  If charA#(charStar)=90 Then charX#(char)=charX#(charStar)+15 : charZ#(char)=charZ#(charStar)+5
  If charA#(charStar)=0 Then charX#(char)=charX#(charStar)-5 : charZ#(char)=charZ#(charStar)-15
  If charA#(charStar)=270 Then charX#(char)=charX#(charStar)-15 : charZ#(char)=charZ#(charStar)-5
 EndIf
 ;6/7. death of khadija
 If gamStory=6 Then MoveToLocation(charMuhammad,14) 
 If gamStory=7
  char=charJesus : MoveToLocation(char,9) : charX#(char)=40 : charY#(char)=40 : charZ#(char)=-50 : charA#(char)=200
  char=charKhadijah : MoveToLocation(char,9) : charX#(char)=50 : charY#(char)=40 : charZ#(char)=-70 : charA#(char)=315
  charAnim(char)=163 : charHealth(char)=0 : MessUpCharacter(char,2)
 EndIf
 ;8. seeing as I do
 If gamStory=8
  ReducePopulation(18,0,-1)
  char=charJesus : MoveToLocation(char,18) : charX#(char)=-90 : charY#(char)=220 : charZ#(char)=-10 : charA#(char)=90
 EndIf
 ;9. learning to pray
 If gamStory=9
  char=charJesus : MoveToLocation(char,15) : charX#(char)=-100 : charY#(char)=50 : charZ#(char)=0 : charA#(char)=90 : charAnim(char)=191
 EndIf
 ;10/11. abused slave
 If gamStory=>10 And gamStory=<11
  char=charJesus : MoveToLocation(char,10) : charX#(char)=200 : charY#(char)=50 : charZ#(char)=-200
  char=charSlaveMaster : MoveToLocation(char,10) : charX#(char)=0 : charY#(char)=50 : charZ#(char)=-150 : charA#(char)=225
  char=charSlave : MoveToLocation(char,10) : charX#(char)=20 : charY#(char)=50 : charZ#(char)=-165 : charA#(char)=135 : charAnim(char)=154
  MessUpCharacter(charSlave,4)
 EndIf
 ;12. abused woman
 If gamStory=12
  char=charJesus : MoveToLocation(char,11) : charX#(char)=200 : charY#(char)=50 : charZ#(char)=-200
  char=charWomanAbuser : MoveToLocation(char,11) : charX#(char)=0 : charY#(char)=50 : charZ#(char)=-50 : charA#(char)=225
  char=charWoman : MoveToLocation(char,11) : charX#(char)=20 : charY#(char)=50 : charZ#(char)=-65 : charA#(char)=135 : charAnim(char)=154
  MessUpCharacter(charWoman,4)
 EndIf
 ;13. abused child
 If gamStory=13
  ReducePopulation(8,0,-1)
  char=charJesus : MoveToLocation(char,8) : charX#(char)=-200 : charY#(char)=50 : charZ#(char)=-200
  char=charChildAbuser : MoveToLocation(char,8) : charX#(char)=0 : charY#(char)=50 : charZ#(char)=-50 : charA#(char)=225 : AssignWeapon(char,18)
  char=charChild : MoveToLocation(char,8) : charX#(char)=20 : charY#(char)=50 : charZ#(char)=-65 : charA#(char)=135 : charAnim(char)=154
  MessUpCharacter(charChild,4)
 EndIf
 ;+. capital punishment
 If gamStory=14 And promoUsed(101)=0
  char=charJesus : MoveToLocation(char,4) : charX#(char)=-200 : charY#(char)=50 : charZ#(char)=-200
  char=charVictim : MoveToLocation(char,4) : charX#(char)=50 : charY#(char)=50 : charZ#(char)=150 : charA#(char)=225 : AssignWeapon(char,9)
  char=charCriminal : MoveToLocation(char,4) : charX#(char)=70 : charY#(char)=50 : charZ#(char)=165 : charA#(char)=135 : charAnim(char)=154
  MessUpCharacter(charCriminal,4)
 EndIf 
 ;14. invisible watcher
 If gamStory=14 And promoUsed(101)>0
  ReducePopulation(12,0,-1)
  char=charJesus : MoveToLocation(char,12) : charVisibility#(char)=0
 EndIf
 If gamStory=15 Then IncreasePopulation(12,10,-1)
 ;15. day of judgment
 If gamStory=15 Or gamStory=56
  If gamStory=56
   ReducePopulation(15,0,-1)
   IncreasePopulation(15,15,2)
  Else
   IncreasePopulation(15,15,-1)
  EndIf
  For char=1 To no_chars
   If charLocation(char)=15 And char<>charStar Then charX#(char)=Rnd(-200,0) : charZ#(char)=Rnd(-100,100)
  Next
  char=charJesus : MoveToLocation(char,15) : charX#(char)=-275 : charY#(char)=115 : charZ#(char)=0 : charA#(char)=270
 EndIf
 ;16. uniform dress
 If gamStory=16
  ReducePopulation(16,0,-1)
  IncreasePopulation(16,15,2)
  char=charJesus : MoveToLocation(char,16) : charX#(char)=132 : charZ#(char)=166 : charA#(char)=135
 EndIf
 If gamStory=17 Then char=charJesus : MoveToLocation(char,16)
 ;+. moving mountains
 If gamStory=18 And promoUsed(113)=0
  char=charJesus : MoveToLocation(char,11) : charX#(char)=295 : charZ#(char)=-295 : charA#(char)=45
 EndIf
 ;18/19. demand for a sign
 If (gamStory=18 And promoUsed(113)>0) Or gamStory=19
  IncreasePopulation(20,15,-1)
  char=charJesus : MoveToLocation(char,20)
 EndIf
 ;20. preaching to children
 If gamStory=20
  ReducePopulation(19,0,-1)
  For count=1 To 10
   hi=999 : leader=0
   For char=1 To no_chars
    If charAge(char)<hi And char<>charChild And charLocation(char)<>19 Then hi=charAge(char) : leader=char
   Next
   If leader>0 And charLocation(leader)<>19 And CountPopulation(19,-1)<optPopulation Then MoveToLocation(leader,19)
  Next
  char=charJesus : MoveToLocation(char,19) : charX#(char)=0 : charZ#(char)=200 : charA#(char)=0
 EndIf
 ;21. solace with christians
 If gamStory=21
  char=charJesus : MoveToLocation(char,13) : charX#(char)=66 : charY#(char)=50 : charZ#(char)=-11 : charA#(char)=135
 EndIf
 ;22. meeting the christians
 If gamStory=22
  char=charJesus : MoveToLocation(char,17) : charX#(char)=10 : charY#(char)=15 : charZ#(char)=280 : charA#(char)=180
  char=charChristian : MoveToLocation(char,17) : charX#(char)=170 : charY#(char)=15 : charZ#(char)=-170 : charA#(char)=45
  char=charPilate : MoveToLocation(char,17) : charX#(char)=145 : charY#(char)=15 : charZ#(char)=-145 : charA#(char)=225
 EndIf
 If gamStory=23 Or (gamStory=24 And promoUsed(114)=0)
  char=charJesus : MoveToLocation(char,17)
  char=charChristian : MoveToLocation(char,17)
  char=charPilate : MoveToLocation(char,17)
 EndIf
 ;24. introduced to Jews
 If gamStory=24 And promoUsed(114)>0
  char=charUbbay : MoveToLocation(char,6)
  IncreasePopulation(6,15,-1)
  char=charJesus : MoveToLocation(char,6)
 EndIf
 If gamStory=25 Then char=charJesus : MoveToLocation(char,6)
 ;26. inviting muslims to Medina
 If gamStory=26
  MoveToLocation(charPilate,14)
  MoveToLocation(charSceptic,14)
  IncreasePopulation(14,15,-1)
  For char=1 To no_chars
   If charLocation(char)=14 And charZ#(char)<100 And char<>charStar Then charX#(char)=Rnd(-250,250) : charZ#(char)=Rnd(100,250)
  Next
  char=charJesus : MoveToLocation(char,14) : charX#(char)=0 : charY#(char)=50 : charZ#(char)=335 : charA#(char)=180
 EndIf
 ;27. the hijrah
 If gamStory=27 And charLocation(charJesus)<>10
  ReducePopulation(10,0,-1)
  char=charSceptic : MoveToLocation(char,10)
  IncreasePopulation(10,15,2)
  For char=1 To no_chars
   If charLocation(char)=10 And char<>charStar Then charX#(char)=Rnd(-100,100) : charZ#(char)=Rnd(-330,-310) : charA#(char)=0
  Next
  char=charJesus : MoveToLocation(char,10) : charX#(char)=0 : charY#(char)=60 : charZ#(char)=-300 : charA#(char)=0
 EndIf
 ;28. call to prayer
 If gamStory=28 
  ReducePopulation(6,0,-1)
  IncreasePopulation(6,15,2)
  For char=1 To no_chars
   If charLocation(char)=6 And char<>charStar Then charX#(char)=Rnd(-150,150) : charZ#(char)=Rnd(-250,-140) : charA#(char)=Rnd(160,200)
  Next
  char=charJesus : MoveToLocation(char,6) : charX#(char)=0 : charY#(char)=60 : charZ#(char)=-260 : charA#(char)=0
 EndIf
 ;29. drought / ablutions
 If gamStory=29 And promoUsed(157)=0
  char=charJesus : MoveToLocation(char,5) : charX#(char)=0 : charY#(char)=60 : charZ#(char)=-200 : charA#(char)=90 : charAnim(char)=21
 EndIf
 If (gamStory=29 And promoUsed(157)>0) Or (gamStory=30 And promoUsed(159)=0)
  char=charJesus : MoveToLocation(char,6) : charX#(char)=-115 : charY#(char)=20 : charZ#(char)=140 : charA#(char)=225
 EndIf
 ;30. pledge of war
 If gamStory=30 And promoUsed(159)>0
  char=charJesus : MoveToLocation(char,2) : charX#(char)=20 : charY#(char)=50 : charZ#(char)=-280 : charA#(char)=45
  char=charUbbay : MoveToLocation(char,2) : charX#(char)=-20 : charY#(char)=50 : charZ#(char)=-280 : charA#(char)=315
 EndIf
 ;31. necessity of war
 If gamStory=31
  ReducePopulation(6,0,-1)
  char=charJesus : MoveToLocation(char,6)
  char=charUbbay : MoveToLocation(char,6)
  IncreasePopulation(6,15,2)
 EndIf
 ;32. strengthened for war
 If gamStory=32
  char=charJesus : MoveToLocation(char,2) : charX#(char)=185 : charY#(char)=60 : charZ#(char)=225 : charA#(char)=135 : charAnim(char)=191
 EndIf
 ;33/34. battle of badr
 If gamStory=33
  ReducePopulation(10,0,-1)
  IncreasePopulation(10,4,1)
  IncreasePopulation(10,3,2)
  char=charPilate : MoveToLocation(char,10)
  char=charJesus : MoveToLocation(char,10) 
  char=charUbbay : ChangeRole(char,2) : MoveToLocation(char,10)
  For char=1 To no_chars
   If charLocation(char)=10 And char<>charStar
    If charRole(char)=1 Then charX#(char)=Rnd(-100,100) : charY#(char)=60 : charZ#(char)=Rnd(-50,-25) : charA#(char)=0
    If charRole(char)=2 Then charX#(char)=Rnd(-100,100) : charY#(char)=60 : charZ#(char)=Rnd(25,50) : charA#(char)=180
    If charRole(char)>0 And charHolding(char)=0 
     AssignWeapon(char,Rnd(15,19)) 
     If stockType(charHolding(char))<17 Then stockType(charHolding(char))=22
    EndIf
   EndIf
  Next
  charX#(charJesus)=0 : charZ#(charJesus)=25
  charX#(charPilate)=0 : charZ#(charPilate)=-25
 EndIf
 If gamStory=34
  char=charPilate : MoveToLocation(char,10)
  char=charJesus : MoveToLocation(char,10) 
  char=charUbbay : MoveToLocation(char,10)
 EndIf
 ;35. prisoners of war
 If gamStory=35
  ReducePopulation(4,0,-1)
  char=charPilate : MoveToLocation(char,4)
  IncreasePopulation(4,6,1)
  For char=1 To no_chars
   If charLocation(char)=4 And charRole(char)=1 And char<>charStar Then ImprisonCharacter(char,Rnd(1,6))
  Next
  char=charJesus : MoveToLocation(char,4) : charX#(char)=Rnd(-150,190) : charY#(char)=60 : charZ#(char)=Rnd(-80,200)
 EndIf
 If gamStory=36 And promoUsed(160)=0
  char=charPilate : MoveToLocation(char,4)
  char=charJesus : MoveToLocation(char,4)
 EndIf
 ;36. nature of time
 If gamStory=36 And promoUsed(160)>0 Then char=charJesus : MoveToLocation(char,3)
 ;+. squabbling disciples
 If gamStory=37 And promoUsed(161)=0
  ReducePopulation(6,10,-1)
  char=charJesus : MoveToLocation(char,6) : charX#(char)=-115 : charY#(char)=60 : charZ#(char)=15 : charA#(char)=0
  char=charCriminal : MoveToLocation(char,6) : ChangeRole(char,2) : charX#(char)=-130 : charY#(char)=60 : charZ#(char)=35 : charA#(char)=350 : charAnim(char)=191
  char=charVictim : MoveToLocation(char,6) : ChangeRole(char,2) : charX#(char)=-100 : charY#(char)=60 : charZ#(char)=35 : charA#(char)=10 : charAnim(char)=191
  char=charSceptic : MoveToLocation(char,6) : ChangeRole(char,2)
 EndIf
 If gamStory=37 And promoUsed(161)>0 And promoUsed(162)=0
  char=charJesus : MoveToLocation(char,6)
  char=charSceptic : MoveToLocation(char,6) : ChangeRole(char,2)
 EndIf
 ;37. bolstered quraysh
 If gamStory=37 And promoUsed(161)>0 And promoUsed(162)>0
  char=charJesus : MoveToLocation(char,10) : charX#(char)=0 : charY#(char)=50 : charZ#(char)=300 : charA#(char)=180
  char=charUbbay : MoveToLocation(char,10) : charX#(char)=-20 : charY#(char)=50 : charZ#(char)=310 : charA#(char)=205
 EndIf
 ;38/39. battle of uhud
 If gamStory=38
  ReducePopulation(2,0,-1)
  IncreasePopulation(2,10,1)
  char=charPilate : MoveToLocation(char,2) : charX#(char)=0 : charY#(char)=70 : charZ#(char)=-200 : charA#(char)=180
  char=charJesus : MoveToLocation(char,2) : charX#(char)=0 : charY#(char)=70 : charZ#(char)=-250 : charA#(char)=0  
  For char=1 To no_chars
   If charLocation(char)=2 And char<>charStar
    If char<>charJesus And char<>charPilate Then charX#(char)=Rnd(-100,100) : charY#(char)=70 : charZ#(char)=Rnd(-190,-140) : charA#(char)=180
    If charRole(char)>0 And charHolding(char)=0
     AssignWeapon(char,Rnd(15,19)) 
     If stockType(charHolding(char))<17 Then stockType(charHolding(char))=22
    EndIf
   EndIf
  Next
 EndIf
 If gamStory=39
  ReducePopulation(6,0,-1)
  IncreasePopulation(6,10,2)
  ReducePopulation(2,0,1)
  char=charJesus : MoveToLocation(char,2) : MessUpCharacter(char,4)
  If charAnim(char)<>162 And charAnim(char)<>163 Then charAnim(char)=Rnd(162,163) : charHealth(char)=0
 EndIf
 ;40. resurrected muhammad
 If gamStory=40
  ReducePopulation(2,0,-1)
  char=charJesus : MoveToLocation(char,2) : charX#(char)=185 : charY#(char)=60 : charZ#(char)=225 : charA#(char)=135 : charAnim(char)=0 : charHealth(char)=1000
  For limb=1 To 50
   If charScar(char,limb)>1 Then charScar(char,limb)=1
  Next
 EndIf
 ;41. near death experience
 If gamStory=41
  char=charJesus : MoveToLocation(char,1)
 EndIf
 ;42. the flood
 If gamStory=42
  char=charJesus : MoveToLocation(char,0)
  ReducePopulation(6,0,-1)
  IncreasePopulation(6,15,2)
 EndIf
 ;43. calming the seas
 If gamStory=43
  char=charJesus : MoveToLocation(char,11)
 EndIf
 ;44. multiple wives
 If gamStory=44
  If charLocation(charJesus)<>6
   Repeat
    child=Rnd(1,no_chars)
   Until charAge(child)<18 And child<>charChild And child<>charStar And child<>charJesus
   MoveToLocation(child,6)
  EndIf
  char=charJesus : MoveToLocation(char,6)
  char=charWoman : MoveToLocation(char,6)
 EndIf
 ;+. tree gazing
 If gamStory=45 And promoUsed(167)=0
  char=charJesus : MoveToLocation(char,1) : charX#(char)=155 : charY#(char)=60 : charZ#(char)=60 : charA#(char)=315
 EndIf 
 ;45. kept out of mecca
 If (gamStory=45 And promoUsed(167)>0) Or gamStory=46 Or gamStory=50 Or gamStory=51
  ReducePopulation(10,0,-1)
  IncreasePopulation(10,5,1)
  IncreasePopulation(10,5,2)
  If gamStory<>46
   char=charPilate : MoveToLocation(char,10) : charX#(char)=0 : charY#(char)=70 : charZ#(char)=-250 : charA#(char)=0
   char=charJesus : MoveToLocation(char,10) : charX#(char)=0 : charY#(char)=70 : charZ#(char)=-200 : charA#(char)=180 
   If gamStory=50 Then charZ#(charJesus)=250 
  EndIf
  For char=1 To no_chars
   If charLocation(char)=10 And char<>charStar And char<>charJesus And char<>charPilate
    Repeat
     charX#(char)=Rnd(-50,50)
    Until charX#(char)<-15 Or charX#(char)>15
    If charRole(char)=1 Then charZ#(char)=Rnd(-300,-250) : charA#(char)=0
    If charRole(char)=1 And charHolding(char)=0 
     AssignWeapon(char,Rnd(15,19)) 
     If stockType(charHolding(char))<17 Then stockType(charHolding(char))=22
    EndIf
    If charRole(char)=2 Then charX#(char)=Rnd(-50,50) : charZ#(char)=Rnd(-190,-140) : charA#(char)=180
    If charRole(char)=2 And gamStory=50 Then charZ#(char)=Rnd(250,300)
   EndIf
  Next
 EndIf
 ;46. biased treaty
 If gamStory=46
  char=charPilate : MoveToLocation(char,14) : charX#(char)=40 : charY#(char)=30 : charZ#(char)=145 : charA#(char)=270
  char=charJesus : MoveToLocation(char,14) : charX#(char)=65 : charY#(char)=30 : charZ#(char)=120 : charA#(char)=0  
 EndIf
 ;47. unhappy muslims
 If gamStory=47 And charLocation(charJesus)<>10
  ReducePopulation(10,0,-1)
  IncreasePopulation(10,10,2)
  char=charJesus : MoveToLocation(char,10) : charX#(char)=0 : charY#(char)=70 : charZ#(char)=-400  
  For char=1 To no_chars
   If charLocation(char)=10 And char<>charStar And char<>charJesus Then charX#(char)=Rnd(-150,150) : charZ#(char)=Rnd(-150,150)
  Next
 EndIf
 ;48. secret converts
 If gamStory=48
  For char=1 To no_chars
   If charLocation(char)=14 And char<>charStar
    If charX#(char)<100 Or charZ#(char)<70 Then charX#(char)=Rnd(100,300) : charZ#(char)=Rnd(70,250)
   EndIf
  Next
  char=charJesus : MoveToLocation(char,14) : charX#(char)=105 : charY#(char)=30 : charZ#(char)=175 : charA#(char)=135 : charAnim(char)=191  
 EndIf
 ;49. consolidating power
 If gamStory=49
  ReducePopulation(6,0,-1)
  IncreasePopulation(6,15,2)
  char=charJesus : MoveToLocation(char,6)  
 EndIf
 ;52. purifying kaba
 If gamStory=52
  If charLocation(charJesus)<>14
   For count=1 To 5
    Repeat
     cyc=Rnd(1,weapStock)
    Until weapPurpose(weapType(cyc))<>1 And weapPurpose(weapType(cyc))<>2
    stockLocation(cyc)=14 : stockHidden(cyc)=0
    randy=Rnd(0,10)
    If randy=0 Then stockX#(cyc)=35+Rnd(-10,10) : stockY#(cyc)=60 : stockZ#(cyc)=-90+Rnd(-10,10)
    If randy=1 Then stockX#(cyc)=15+Rnd(-10,10) : stockY#(cyc)=60 : stockZ#(cyc)=-65+Rnd(-10,10)
    If randy=2 Then stockX#(cyc)=45+Rnd(-10,10) : stockY#(cyc)=60 : stockZ#(cyc)=-55+Rnd(-10,10)
    If randy=3 Then stockX#(cyc)=70+Rnd(-10,10) : stockY#(cyc)=60 : stockZ#(cyc)=-35+Rnd(-10,10)
    If randy=4 Then stockX#(cyc)=-50+Rnd(-10,10) : stockY#(cyc)=60 : stockZ#(cyc)=Rnd(-10,10)
    If randy=5 Then stockX#(cyc)=-25+Rnd(-10,10) : stockY#(cyc)=60 : stockZ#(cyc)=5+Rnd(-10,10)
    If randy=6 Then stockX#(cyc)=15+Rnd(-10,10) : stockY#(cyc)=60 : stockZ#(cyc)=65+Rnd(-10,10)
    If randy=7 Then stockX#(cyc)=40+Rnd(-10,10) : stockY#(cyc)=60 : stockZ#(cyc)=40+Rnd(-10,10)
    If randy=>8 And randy=<10 Then stockX#(cyc)=Rnd(-20,80) : stockY#(cyc)=60 : stockZ#(cyc)=Rnd(-60,40)
   Next
  EndIf
  char=charJesus : MoveToLocation(char,14) : charX#(char)=25 : charY#(char)=60 : charZ#(char)=-50 : charA#(char)=315
 EndIf
 ;+. the offering
 If gamStory=53 And promoUsed(169)=0
  For v=1 To weapStock
   If stockLocation(v)=14 And InsideKaba(stockX#(v),stockY#(v),stockZ#(v)) And stockHidden(v)=0
    stockX#(v)=Rnd(150,250) : stockZ#(v)=Rnd(-20,150)
   EndIf
  Next
  char=charJesus : MoveToLocation(char,14)
  If promoUsed(168)=0 Then charX#(char)=110 : charY#(char)=60 : charZ#(char)=20 : charA#(char)=315
  If promoUsed(168)>0 Then charX#(char)=20 : charY#(char)=60 : charZ#(char)=-20 : charA#(char)=270
 EndIf
 ;53. circling kaba
 If gamStory=53 And promoUsed(169)>0
  ReducePopulation(14,0,-1)
  IncreasePopulation(14,20,2)
  char=charJesus : MoveToLocation(char,14) : charX#(char)=180 : charY#(char)=60 : charZ#(char)=55 : charA#(char)=225
 EndIf
 ;death of satan
 If gamStory=54
  IncreasePopulation(15,10,-1)
  For char=1 To no_chars
   If charLocation(char)=15 And char<>charStar And char<>charJesus And char<>charSatan
    Repeat 
     charX#(char)=Rnd(65,265) : charZ#(char)=Rnd(55,255)
    Until ReachedCord(charX#(char),charZ#(char),165,155,50)=0
   EndIf
  Next
  char=charJesus : MoveToLocation(char,15) : charX#(char)=105 : charZ#(char)=105 : charA#(char)=315
  char=charSatan : MoveToLocation(char,15) : charX#(char)=165 : charZ#(char)=155 : charA#(char)=135 : charAnim(char)=0
  If charHealth(char)<250 Then charHealth(char)=250
 EndIf
 ;55. sitting on kaba
 If gamStory=55
  ReducePopulation(14,0,-1)
  IncreasePopulation(14,20,2)
  char=charJesus : MoveToLocation(char,14) : charX#(char)=23 : charY#(char)=180 : charZ#(char)=123 : charA#(char)=0 : charAnim(char)=21
 EndIf
 ;57. loyalty to medina
 If gamStory=57
  ReducePopulation(10,0,-1)
  IncreasePopulation(10,15,2)
  For char=1 To no_chars
   If charLocation(char)=10 And char<>charStar Then charX#(char)=Rnd(-100,100) : charZ#(char)=Rnd(-330,-300) : charA#(char)=0
  Next
  char=charJesus : MoveToLocation(char,10) : charX#(char)=0 : charY#(char)=60 : charZ#(char)=-275 : charA#(char)=0
 EndIf
 ;58. death of muhammad
 If gamStory=58
  If charLocation(charJesus)<>6
   ReducePopulation(6,0,-1)
   IncreasePopulation(6,15,2)
  EndIf
  char=charJesus : MoveToLocation(char,6)
  If promoUsed(171)>0 
   charX#(char)=0 : charY#(char)=60 : charZ#(char)=-185 : charA#(char)=270 : charAnim(char)=162 : charHealth(char)=0
   For char=1 To no_chars
    If charLocation(char)=6 And char<>charStar And char<>charJesus
     Repeat 
      charX#(char)=charX#(charJesus)+Rnd(-125,125) : charZ#(char)=charZ#(charJesus)+Rnd(-125,125)
     Until ReachedCord(charX#(char),charZ#(char),charX#(charJesus),charZ#(charJesus),50)=0
    EndIf
   Next
  EndIf
 EndIf
 ;59. leadership dispute
 If gamStory=59
  ReducePopulation(6,0,-1)
  IncreasePopulation(6,15,2)
  char=charJesus : MoveToLocation(char,0)
 EndIf
 ;60. the next generation
 If gamStory=<59 Then char=charProtege : MoveToLocation(char,0)
 If gamStory=60
  ReducePopulation(18,0,-1)
  char=charProtege : MoveToLocation(char,18) : charX#(char)=-75 : charY#(char)=210 : charZ#(char)=0 : charA#(char)=270
 EndIf

 ;trial
 If gamTrial>0
  If gamStory=>52
   Repeat 
    charPilate=Rnd(1,no_chars)
   Until charRole(charPilate)=1 And charPilate<>charStar And charPilate<>charBarrabas And charAnim(charPilate)<>162 And charAnim(charPilate)<>163 And charAnim(charPilate)<>167
  EndIf
  IncreasePopulation(15,15,-1)
  For char=1 To no_chars
   If charLocation(char)=15 Then charX#(char)=Rnd(-200,0) : charZ#(char)=Rnd(-100,100)
  Next
  char=charStar : MoveToLocation(char,15) : charX#(char)=-275 : charY#(char)=115 : charZ#(char)=-50 : charA#(char)=280 : charAnim(char)=0
  char=charBarrabas : MoveToLocation(char,15) : charX#(char)=-275 : charY#(char)=115 : charZ#(char)=50 : charA#(char)=260 : charAnim(char)=0 
  char=charPilate : MoveToLocation(char,15) : charX#(char)=-330 : charY#(char)=115 : charZ#(char)=0 : charA#(char)=270 : charAnim(char)=0
 EndIf
 ;get target location
 gamTargetLocation=charLocation(charJesus)
 If gamStory=39 Then gamTargetLocation=6
 If gamStory=42 Then gamTargetLocation=6
 If gamStory=59 Then gamTargetLocation=6
 If gamStory=60 Then gamTargetLocation=18
 If gamStory>60 Then gamTargetLocation=0
End Function

;//////////////////////////////////////////////////////////////////////////////
;---------------------------- TRIGGER STORYLINES ------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function FindStorylines()
 cyc=charPlayer(charStar)
 If gotim>50 And gamPromo=0 And gamTrial=0 And gamStoryDelay=0 And charCrucified(charStar)=0 And charVisibility(charStar)>0.5
  ;1. muhammad on mount hira
  If gamStory=1 And gamLocation=18
   If pX#(cyc)>-135 And pX#(cyc)<0 And pZ#(cyc)>-50 And pZ#(cyc)<55 And camX#<-25 And camZ#>-150 And camZ#<150
    If InProximity(cyc,charPlayer(charJesus),50) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0)
   EndIf
  EndIf
  ;2. preaching in mecca
  If gamStory=2 And gamLocation=14
   If ReachedCord(pX#(cyc),pZ#(cyc),pX#(charPlayer(charJesus)),pZ#(charPlayer(charJesus)),100) And (camX#>175 Or camZ#>-10)
    TriggerPromo(gamStory,cyc,charPlayer(charJesus),charPlayer(charPilate)) : AddRandomActors()
   EndIf
  EndIf
  ;3. take me to Khadijah
  If gamStory=3
   If InProximity(cyc,charPlayer(charJesus),50) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0)
  EndIf
  ;4. comforted by Khadijah
  If gamStory=4
   If InProximity(charPlayer(charJesus),charPlayer(charKhadijah),50) And InProximity(cyc,charPlayer(charJesus),50) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),charPlayer(charKhadijah))
  EndIf
  ;5. confident preaching
  If gamStory=5 And gamLocation=14
   If ReachedCord(pX#(cyc),pZ#(cyc),pX#(charPlayer(charJesus)),pZ#(charPlayer(charJesus)),100) And (camX#>175 Or camZ#>-10) 
    TriggerPromo(gamStory,cyc,charPlayer(charJesus),charPlayer(charPilate)) : AddRandomActors()
   EndIf
  EndIf
  ;6. take me back to Khadijah
  If gamStory=6
   If InProximity(cyc,charPlayer(charJesus),50) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0)
  EndIf
  ;7. death of Khadijah
  If gamStory=7 And gamLocation=9
   If InProximity(cyc,charPlayer(charJesus),50) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0)
  EndIf
  ;8. seeing as I do
  If gamStory=8 And gamLocation=18
   If pX#(cyc)>-135 And pX#(cyc)<0 And pZ#(cyc)>-50 And pZ#(cyc)<55 And camX#<0 And camZ#>-50 And camZ#<55
    If InProximity(cyc,charPlayer(charJesus),50) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0)
   EndIf
  EndIf
  ;9. learning to pray
  If gamStory=9 And gamLocation=15
   If InProximity(cyc,charPlayer(charJesus),30) And pAnim(charPlayer(charJesus))=191 Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0)
  EndIf
  ;10. abused slave
  If gamStory=10 And gamLocation=10
   If InProximity(cyc,charPlayer(charSlave),50) And InProximity(charPlayer(charJesus),charPlayer(charSlave),50) And InProximity(charPlayer(charSlaveMaster),charPlayer(charSlave),30) And pFoc(charPlayer(charSlaveMaster))=charPlayer(charSlave)
    TriggerPromo(gamStory,charPlayer(charSlaveMaster),charPlayer(charJesus),cyc)
   EndIf
  EndIf
  ;11. free slave
  If gamStory=11 And gamLocation=10 And pHolding(cyc)>0 And weapType(pHolding(cyc))=20
   If InProximity(cyc,charPlayer(charSlaveMaster),30) And InProximity(charPlayer(charSlaveMaster),charPlayer(charSlave),50) And InProximity(charPlayer(charJesus),charPlayer(charSlave),50)
    TriggerPromo(gamStory,cyc,charPlayer(charJesus),charPlayer(charSlave)) : promoActor(4)=charPlayer(charSlaveMaster)
   EndIf
  EndIf
  ;12. abused woman
  If gamStory=12 And gamLocation=11
   If InProximity(cyc,charPlayer(charWoman),50) And InProximity(charPlayer(charJesus),charPlayer(charWoman),50) And InProximity(charPlayer(charWomanAbuser),charPlayer(charWoman),30) And pFoc(charPlayer(charWomanAbuser))=charPlayer(charWoman)
    TriggerPromo(gamStory,charPlayer(charWomanAbuser),charPlayer(charJesus),charPlayer(charWoman))
   EndIf
  EndIf
  ;13. abused child
  If gamStory=13 And gamLocation=8
   If InProximity(cyc,charPlayer(charChild),50) And InProximity(charPlayer(charJesus),charPlayer(charChild),50) And InProximity(charPlayer(charChildAbuser),charPlayer(charChild),50) And pFoc(charPlayer(charChildAbuser))=charPlayer(charChild)
    TriggerPromo(gamStory,charPlayer(charChildAbuser),charPlayer(charJesus),charPlayer(charChild))
   EndIf
  EndIf
  ;+. capital punishment
  If gamStory=14 And gamLocation=4 And promoUsed(101)=0
   If InProximity(cyc,charPlayer(charCriminal),50) And InProximity(charPlayer(charJesus),charPlayer(charCriminal),50) And InProximity(charPlayer(charVictim),charPlayer(charCriminal),50) And pFoc(charPlayer(charVictim))=charPlayer(charCriminal)
    TriggerPromo(101,charPlayer(charVictim),charPlayer(charJesus),charPlayer(charCriminal))
   EndIf
  EndIf
  ;14. invisible watcher
  If gamStory=14 And gamLocation=12 And promoUsed(101)>0 And charVisibility(charJesus)=0
   If InProximity(cyc,charPlayer(charJesus),50) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0)
  EndIf
  ;15. day of judgment
  If gamStory=15 And gamLocation=15
   If pX#(cyc)>-200 And pX#(cyc)<0 And pZ#(cyc)>-100 And pZ#(cyc)<100 Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0) : AddRandomActors()
  EndIf
  ;16. uniform dress
  If gamStory=16 And gamLocation=16
   If ReachedCord(pX#(cyc),pZ#(cyc),pX#(charPlayer(charJesus)),pZ#(charPlayer(charJesus)),100)
    TriggerPromo(gamStory,cyc,charPlayer(charJesus),0) : AddRandomActors()
   EndIf
  EndIf
  ;17. changing costumes
  If gamStory=17
   If InProximity(cyc,charPlayer(charJesus),50) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0)
  EndIf
  ;+. moving mountains
  If gamStory=18 And promoUsed(113)=0 And gamLocation=11
   If InProximity(cyc,charPlayer(charJesus),50) Then TriggerPromo(113,cyc,charPlayer(charJesus),0)
  EndIf
  ;18. demand for a sign
  If gamStory=18 And promoUsed(113)>0 And gamLocation=20
   If InProximity(cyc,charPlayer(charJesus),50) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0) : AddRandomActors()
  EndIf
  ;19. magnetism
  If gamStory=19 And gamLocation=20
   If InProximity(cyc,charPlayer(charJesus),50) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0)
  EndIf
  ;20. preaching to children
  If gamStory=20 And gamLocation=19
   If InProximity(cyc,charPlayer(charJesus),50) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0) : AddRandomActors()
  EndIf
  ;21. solace with christians
  If gamStory=21 And gamLocation=13
   If InProximity(cyc,charPlayer(charJesus),50) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0)
  EndIf
  ;22. meeting christians
  If gamStory=22 And gamLocation=17
   If InProximity(cyc,charPlayer(charJesus),50) And InProximity(charPlayer(charJesus),charPlayer(charChristian),50) And InProximity(charPlayer(charJesus),charPlayer(charPilate),50)
    TriggerPromo(gamStory,charPlayer(charChristian),charPlayer(charJesus),charPlayer(charPilate))
   EndIf
  EndIf
  ;23. accused of lying
  If gamStory=23
   If InProximity(cyc,charPlayer(charJesus),50) And InProximity(charPlayer(charJesus),charPlayer(charPilate),50) And InProximity(charPlayer(charJesus),charPlayer(charChristian),50)=0
    TriggerPromo(gamStory,cyc,charPlayer(charJesus),charPlayer(charPilate))
   EndIf
  EndIf
  ;+. recommended to Jews
  If gamStory=24 And promoUsed(114)=0
   If InProximity(cyc,charPlayer(charJesus),50) And InProximity(charPlayer(charJesus),charPlayer(charChristian),50) And InProximity(charPlayer(charJesus),charPlayer(charPilate),50)=0
    TriggerPromo(114,cyc,charPlayer(charJesus),charPlayer(charChristian))
   EndIf
  EndIf
  ;24. introduced to Jews
  If gamStory=24 And promoUsed(114)>0 And gamLocation=6
   If InProximity(cyc,charPlayer(charJesus),50) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0) : AddRandomActors()
  EndIf
  ;25. impressed by jews
  If gamStory=25 And gamLocation=6
   If InProximity(cyc,charPlayer(charJesus),50) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0)
  EndIf
  ;26. inviting muslims to leave Mecca
  If gamStory=26 And gamLocation=14
   If InProximity(cyc,charPlayer(charJesus),50) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),charPlayer(charPilate)) : AddRandomActors()
  EndIf
  ;+. reluctant immigrant
  If gamStory=27 And promoUsed(115)=0
   If InProximity(cyc,charPlayer(charSceptic),50)
    TriggerPromo(115,cyc,charPlayer(charSceptic),0)
   EndIf
  EndIf
  ;27. fighting to house prophet
  If gamStory=27 And gamLocation=10
   If InProximity(cyc,charPlayer(charJesus),50) And pZ#(charPlayer(charJesus))>300 Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0) : AddRandomActors()
  EndIf
  ;28. call to prayer
  If gamStory=28 And gamLocation=6
   If InProximity(cyc,charPlayer(charJesus),75) And pZ#(cyc)>-230 Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0) : AddRandomActors()
  EndIf
  ;+. drought
  If gamStory=29 And promoUsed(157)=0 And gamLocation=5 And wWaterLevel#<-20
   If InProximity(cyc,charPlayer(charJesus),50) Then TriggerPromo(157,cyc,charPlayer(charJesus),0)
  EndIf
  ;29. water miracle
  If gamStory=29 And promoUsed(157)>0 And gamLocation=6
   If InProximity(cyc,charPlayer(charJesus),100) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0)
  EndIf
  ;+. ablutions
  If gamStory=30 And promoUsed(159)=0 And gamLocation=6
   If InProximity(cyc,charPlayer(charJesus),50) Then TriggerPromo(159,cyc,charPlayer(charJesus),0) : AddRandomActors()
  EndIf
  ;30. pledge of war
  If gamStory=30 And promoUsed(159)>0 And gamLocation=2
   If InProximity(cyc,charPlayer(charJesus),50) And InProximity(charPlayer(charJesus),charPlayer(charUbbay),50)
    TriggerPromo(gamStory,cyc,charPlayer(charJesus),charPlayer(charUbbay))
   EndIf
  EndIf
  ;31. necessity of war
  If gamStory=31 And gamLocation=6
   If InProximity(cyc,charPlayer(charJesus),50) And InProximity(charPlayer(charJesus),charPlayer(charUbbay),50)
    TriggerPromo(gamStory,cyc,charPlayer(charJesus),charPlayer(charUbbay)) : AddRandomActors()
   EndIf
  EndIf
  ;32. strengthened for war
  If gamStory=32 And gamLocation=2
   If InProximity(cyc,charPlayer(charJesus),50) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0)
  EndIf
  ;33. battle confrontation
  If gamStory=33 And gamLocation=10
   If InProximity(cyc,charPlayer(charJesus),100) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),charPlayer(charPilate))
  EndIf
  ;34. battle ending
  If gamStory=34 And gamLocation=10
   If CountInScene(1)=0 Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),charPlayer(charPilate))
  EndIf
  ;35. prisoners of war
  If gamStory=35 And gamLocation=4
   If (pX#(charPlayer(charJesus))>-150 And pZ#(charPlayer(charJesus))>200) Or (pX#(charPlayer(charJesus))>175 And pZ#(charPlayer(charJesus))>-80) 
    If InProximity(cyc,charPlayer(charJesus),50) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0) : AddRandomActors()
   EndIf
  EndIf
  ;+. ungrateful quraysh
  If gamStory=36 And promoUsed(160)=0 And gamLocation=4
   If InProximity(cyc,charPlayer(charJesus),50) And InProximity(charPlayer(charJesus),charPlayer(charPilate),50) And FindPrison(charPlayer(charPilate),0)=0
    TriggerPromo(160,cyc,charPlayer(charJesus),charPlayer(charPilate))
   EndIf
  EndIf
  ;36. nature of time
  If gamStory=36 And promoUsed(160)>0 And gamLocation=3
   If InProximity(cyc,charPlayer(charJesus),50) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0)
  EndIf
  ;+. squabbling disciples
  If gamStory=37 And promoUsed(161)=0 And gamLocation=6
   If InProximity(cyc,charPlayer(charJesus),50) And InProximity(charPlayer(charJesus),charPlayer(charCriminal),50) And InProximity(charPlayer(charJesus),charPlayer(charVictim),50) 
    TriggerPromo(161,charPlayer(charJesus),charPlayer(charCriminal),charPlayer(charVictim))
   EndIf
  EndIf
  ;+. inane questions
  If gamStory=37 And promoUsed(161)>0 And promoUsed(162)=0 And gamLocation=6
   If InProximity(cyc,charPlayer(charJesus),50) And InProximity(charPlayer(charJesus),charPlayer(charSceptic),50)
    TriggerPromo(162,cyc,charPlayer(charJesus),charPlayer(charSceptic)) : AddRandomActors()
   EndIf
  EndIf
  ;37. bolstered quraysh
  If gamStory=37 And promoUsed(161)>0 And promoUsed(162)>0 And gamLocation=10
   If InProximity(cyc,charPlayer(charJesus),50) And InProximity(charPlayer(charJesus),charPlayer(charUbbay),50)
    TriggerPromo(gamStory,cyc,charPlayer(charJesus),charPlayer(charUbbay))
   EndIf
  EndIf
  ;38. battle of uhud
  If gamStory=38 And gamLocation=2
   If InProximity(cyc,charPlayer(charJesus),50) And InProximity(charPlayer(charJesus),charPlayer(charPilate),100)
    TriggerPromo(gamStory,cyc,charPlayer(charJesus),charPlayer(charPilate))
   EndIf
  EndIf
  ;+. gloating quraysh
  If gamStory=39 And promoUsed(163)=0 And gamLocation=2
   If InProximity(cyc,charPlayer(charJesus),50) And InProximity(charPlayer(charJesus),charPlayer(charPilate),50)
    If pAnim(charPlayer(charJesus))=162 Or pAnim(charPlayer(charJesus))=163
     TriggerPromo(163,cyc,charPlayer(charJesus),charPlayer(charPilate)) : AddRandomActors()
    EndIf
   EndIf
  EndIf
  ;39. death of muhammad?
  If gamStory=39 And gamLocation=6
   If pFoc(cyc)>0 And charRole(pChar(pFoc(cyc)))=2
    If InProximity(cyc,pFoc(cyc),50) Then TriggerPromo(gamStory,cyc,pFoc(cyc),0) : AddRandomActors()
   EndIf
  EndIf
  ;40. resurrected muhammad
  If gamStory=40 And gamLocation=2
   If InProximity(cyc,charPlayer(charJesus),50) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0)
  EndIf
  ;41. near death experience
  If gotim>100 And gamStory=41 And gamLocation=1 And gamPromo=0
   If InProximity(cyc,charPlayer(charJesus),50) Then charHealth(charStar)=0
   If fadeAlpha#>0.9 Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0)
  EndIf
  ;42. the flood
  If gamStory=42 And gamLocation=6 And wWaterLevel#>10
   If pFoc(cyc)>0 And charRole(pChar(pFoc(cyc)))=2
    If InProximity(cyc,pFoc(cyc),50) Then TriggerPromo(gamStory,cyc,pFoc(cyc),0) : AddRandomActors()
   EndIf
  EndIf
  ;43. calming the seas
  If gamStory=43 And gamLocation=11 And wWaterLevel#>10
   If InProximity(cyc,charPlayer(charJesus),50) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0)
  EndIf
  ;44. multiple wives
  If gamStory=44 And gamLocation=6
   If InProximity(cyc,charPlayer(charJesus),50) And InProximity(charPlayer(charJesus),charPlayer(charWoman),50) 
    TriggerPromo(gamStory,cyc,charPlayer(charJesus),charPlayer(charWoman)) : AddRandomActors()
   EndIf
  EndIf
  ;+. tree gazing
  If gamStory=45 And promoUsed(167)=0 And gamLocation=1
   If InProximity(cyc,charPlayer(charJesus),50) Then TriggerPromo(167,cyc,charPlayer(charJesus),0)
  EndIf
  ;45. kept out of mecca
  If gamStory=45 And gamLocation=10
   If InProximity(cyc,charPlayer(charJesus),50) And InProximity(charPlayer(charJesus),charPlayer(charPilate),100)
    TriggerPromo(gamStory,cyc,charPlayer(charJesus),charPlayer(charPilate)) : AddRandomActors()
   EndIf
  EndIf
  ;46. biased treaty
  If gamStory=46 And gamLocation=14
   If InProximity(cyc,charPlayer(charJesus),50) And InProximity(charPlayer(charJesus),charPlayer(charPilate),100)
    TriggerPromo(gamStory,cyc,charPlayer(charJesus),charPlayer(charPilate))
   EndIf
  EndIf
  ;47. unhappy muslims
  If gamStory=47 And gamLocation=10 And pZ#(charPlayer(charJesus))>-100
   If InProximity(cyc,charPlayer(charJesus),50) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0) : AddRandomActors()
  EndIf
  ;48. secret converts
  If gamStory=48 And gamLocation=14
   If InProximity(cyc,charPlayer(charJesus),50)
    For v=1 To no_plays
     If InProximity(v,charPlayer(charJesus),50) And charRole(pChar(v))=0 And gamPromo=0
      TriggerPromo(gamStory,cyc,charPlayer(charJesus),v) : AddRandomActors()
     EndIf
    Next
   EndIf
  EndIf
  ;49. consolidating power
  If gamStory=49 And gamLocation=6 
   If InProximity(cyc,charPlayer(charJesus),50) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0) : AddRandomActors()
  EndIf
  ;50. marching on mecca
  If gamStory=50 And gamLocation=10
   If InProximity(cyc,charPlayer(charJesus),50) And InProximity(charPlayer(charJesus),charPlayer(charPilate),60)
    TriggerPromo(gamStory,cyc,charPlayer(charJesus),charPlayer(charPilate)) : AddRandomActors()
   EndIf
  EndIf
  ;51. death of abu jahl
  If gamStory=51 And gamLocation=10
   If pAnim(charPlayer(charPilate))=162 Or pAnim(charPlayer(charPilate))=163
    TriggerPromo(gamStory,cyc,charPlayer(charJesus),0) : AddRandomActors()
   EndIf
  EndIf
  ;52. purifying kaba
  If gamStory=52 And gamLocation=14
   If pX#(cyc)>110 And pX#(cyc)<145 And pZ#(cyc)>15 And pZ#(cyc)<45 And pY#(cyc)<90
    TriggerPromo(gamStory,cyc,charPlayer(charJesus),0)
   EndIf 
  EndIf
  ;+. the offering
  If gamStory=53 And promoUsed(168)=0 And gamLocation=14 
   If InProximity(cyc,charPlayer(charJesus),50) And pHolding(cyc)=0
    If PurifiedKaba() Then TriggerPromo(168,cyc,charPlayer(charJesus),0)
   EndIf
  EndIf
  If gamStory=53 And promoUsed(168)>0 And promoUsed(169)=0 And gamLocation=14
   If InProximity(cyc,charPlayer(charJesus),30) And pAnim(cyc)<20 And pHolding(cyc)>0 And weapHold(weapType(pHolding(cyc)))<>3
    charPromoVariable(pChar(cyc))=pHolding(cyc)
    TriggerPromo(169,cyc,charPlayer(charJesus),0)
   EndIf
  EndIf 
  ;53. circling kaba
  If gamStory=53 And promoUsed(169)>0 And gamLocation=14 
   If InProximity(cyc,charPlayer(charJesus),50) And InsideKaba(pX#(cyc),pY#(cyc),pZ#(cyc))=0 And InsideKaba(pX#(charPlayer(charJesus)),pY#(charPlayer(charJesus)),pZ#(charPlayer(charJesus)))=0
    TriggerPromo(gamStory,cyc,charPlayer(charJesus),0) : AddRandomActors()
   EndIf
  EndIf
  ;+. satanic protest
  If gamStory=54 And promoUsed(170)=0 And gamLocation=15 
   If InProximity(cyc,charPlayer(charSatan),100)
    TriggerPromo(170,cyc,charPlayer(charJesus),charPlayer(charSatan)) : AddRandomActors()
   EndIf
  EndIf
  ;54. death of satan
  If gamStory=54 And promoUsed(170)>0 And gamLocation=15 
   If InProximity(cyc,charPlayer(charJesus),100) And pAnim(charPlayer(charSatan))=>162 And pAnim(charPlayer(charSatan))=<163
    TriggerPromo(gamStory,cyc,charPlayer(charJesus),charPlayer(charSatan)) : AddRandomActors()
   EndIf
  EndIf
  ;55. sitting on kaba
  If gamStory=55 And gamLocation=14 
   If ReachedCord(pX#(cyc),pZ#(cyc),pX#(charPlayer(charJesus)),pZ#(charPlayer(charJesus)),100)
    TriggerPromo(gamStory,cyc,charPlayer(charJesus),0)
   EndIf
  EndIf
  ;56. farewell address
  If gamStory=56 And gamLocation=15
   If pX#(cyc)>-200 And pX#(cyc)<0 And pZ#(cyc)>-100 And pZ#(cyc)<100 Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0) : AddRandomActors()
  EndIf
  ;57. loyalty to medina
  If gamStory=57 And gamLocation=10 
   If InProximity(cyc,charPlayer(charJesus),50) Then TriggerPromo(gamStory,cyc,charPlayer(charJesus),0) : AddRandomActors()
  EndIf
  ;+. muhammad in decline
  If gamStory=58 And promoUsed(171)=0 And gamLocation=6
   If InProximity(cyc,charPlayer(charJesus),50) Then TriggerPromo(171,cyc,charPlayer(charJesus),0)
  EndIf
  ;58. death of muhammad
  If gamStory=58 And promoUsed(171)>0 And gamLocation=6
   If InProximity(cyc,charPlayer(charJesus),50) And pAnim(charPlayer(charJesus))=>162 And pAnim(charPlayer(charJesus))=<163
    For v=1 To no_plays
     If v<>cyc And v<>charPlayer(charJesus) And InProximity(v,charPlayer(charJesus),50)
      TriggerPromo(gamStory,cyc,charPlayer(charJesus),v) : AddRandomActors()
     EndIf
    Next
   EndIf
  EndIf
  ;59. leadership challenge
  If gamStory=59 And gamLocation=6 And charLocation(charJesus)<>6
   For v=1 To no_plays
    If v<>cyc And InProximity(v,cyc,50) And pFoc(v)>0 And pFoc(v)<>cyc And InProximity(v,pFoc(v),50)
     TriggerPromo(gamStory,cyc,v,pFoc(v)) : AddRandomActors()
    EndIf
   Next
  EndIf
  ;60. next generation
  If gamStory=60 And gamLocation=18
   If pX#(cyc)>-135 And pX#(cyc)<0 And pZ#(cyc)>-50 And pZ#(cyc)<55 And camX#<-25 And camZ#>-150 And camZ#<150
    If InProximity(cyc,charPlayer(charProtege),30) Then TriggerPromo(gamStory,cyc,charPlayer(charProtege),0)
   EndIf
  EndIf

  ;CIRCUMSTANTIAL DISCOURSES
  If gamStory=>10 And InProximity(cyc,charPlayer(charJesus),50) And charHealth(charJesus)>0 And charCrucified(charJesus)=0 And AtWar(charPlayer(charJesus))=0
   ;144. the opposite sex
   If pAnimTim(cyc)=30 And pAnimTim(cyc)>20 And pHugging(cyc)>0 And GetGender(pChar(pHugging(cyc)))<>GetGender(charStar) And pHugging(cyc)<>charPlayer(charJesus)
    If promoUsed(144)=0 Then TriggerPromo(144,cyc,charPlayer(charJesus),pHugging(cyc))
   EndIf
   ;145. let the dead bury the dead
   If promoUsed(145)=0
    For v=1 To no_plays
     If v<>cyc And pAnim(v)=>162 And pAnim(v)=<163 And charAttacker(pChar(v))<>pChar(cyc) And pChar(v)<>charJesus And pChar(v)<>charPilate And pChar(v)<>charSatan
      If InProximity(cyc,v,50) Then TriggerPromo(145,cyc,charPlayer(charJesus),v)
     EndIf
    Next
   EndIf
   ;146. healing offer
   randy=Rnd(0,10000)
   If (randy=<1 Or (randy=<10 And promoUsed(146)=0)) And (FindInjury(cyc)>0 Or MissingLimbs(cyc)>0)
    If promoBlock(146)=0 Then TriggerPromo(146,cyc,charPlayer(charJesus),0)
   EndIf
   ;147. the hem of his garment
   randy=Rnd(0,10000)
   If randy=<1 And InProximity(cyc,charPlayer(charJesus),20) And pAnim(cyc)<20 And pAnim(charPlayer(charJesus))<20
    If promoUsed(147)=0 Then TriggerPromo(147,cyc,charPlayer(charJesus),0) : pHP(charPlayer(charJesus))=0
   EndIf
   ;149/150. forgiveness of sins
   randy=Rnd(0,10000)
   If randy=0 And charSoul(charStar)<-100 And promoUsed(149)=0 And promoBlock(150)=0 Then TriggerPromo(149,cyc,charPlayer(charJesus),0)
   If randy=1 And charSoul(charStar)<-250 And promoUsed(150)=0 And promoBlock(149)=0 Then TriggerPromo(150,cyc,charPlayer(charJesus),0)
   ;151. vegetarian diet
   randy=Rnd(0,1000)
   If randy=<1 And pHolding(cyc)>0 And weapPurpose(weapType(pHolding(cyc)))=1
    If promoUsed(151)=0 Then TriggerPromo(151,cyc,charPlayer(charJesus),0) : charPromoVariable(charStar)=pHolding(cyc)
   EndIf
   ;153. material possessions
   If pHolding(cyc)>0 And weapPurpose(weapType(pHolding(cyc)))=<5 And promoUsed(153)=0
    randy=Rnd(0,10000)
    If randy=<1 Or (randy=<10 And weapType(pHolding(cyc))=20) Then TriggerPromo(153,cyc,charPlayer(charJesus),0) : charPromoVariable(charStar)=pHolding(cyc)
   EndIf
   ;154. live by the sword
   randy=Rnd(0,1000)
   If randy=<1 And pHolding(cyc)>0 And weapPurpose(weapType(pHolding(cyc)))=3
    If promoUsed(154)=0 Then TriggerPromo(154,cyc,charPlayer(charJesus),0) : charPromoVariable(charStar)=pHolding(cyc)
   EndIf
   ;155. alcoholism
   randy=Rnd(0,1000)
   If randy=<1 And pHolding(cyc)>0 And weapPurpose(weapType(pHolding(cyc)))=5
    If promoUsed(155)=0 Then TriggerPromo(155,cyc,charPlayer(charJesus),0) : charPromoVariable(charStar)=pHolding(cyc)
   EndIf
   ;172. eating while others starve
   randy=Rnd(0,100)
   If randy=<1 And pAnim(cyc)=56 And promoUsed(172)=0 Then TriggerPromo(172,cyc,charPlayer(charJesus),0)
   ;173. theft by finding
   randy=Rnd(0,1000)
   If randy=<1 And pAnim(cyc)=>50 And pAnim(cyc)=>51 And pHolding(cyc)>0
    If promoUsed(173)=0 Then TriggerPromo(173,cyc,charPlayer(charJesus),0) : charPromoVariable(charStar)=pHolding(cyc)
   EndIf
   ;175. abandoned muslim dress
   If gamStory=>17
    If promoUsed(175)=0 Then randy=Rnd(0,100) Else randy=Rnd(0,10000)
    If randy=<1 And charUpperCostume(charStar)=9 And pAnim(cyc)<>195
     If promoBlock(175)=0 Then TriggerPromo(175,cyc,charPlayer(charJesus),0)
    EndIf
   EndIf
   ;176. praying full of sin
   randy=Rnd(0,1000)
   If randy=<1 And pAnim(cyc)=194 And charSoul(charStar)<-100
    If promoUsed(176)=0 Then TriggerPromo(176,cyc,charPlayer(charJesus),0)
   EndIf
   ;177. veil wife
   If gamStory=>17
    For v=1 To no_plays
     If cyc<>v And pChar(v)<>charJesus And InProximity(cyc,v,50) And (pChar(v)=charSpouse(charStar) Or pChar(v)=charOffspring(charStar))
      If charUpperCostume(pChar(v))=<4 Or (GetGender(pChar(v))=1 And charHatStyle(pChar(v))<>10)
       If promoUsed(177)=0 Then randy=Rnd(0,1000) Else randy=Rnd(0,100000)
       If randy=<1 And promoBlock(177)=0 Then TriggerPromo(177,cyc,charPlayer(charJesus),v)
      EndIf
     EndIf
    Next
   EndIf
   ;178. dressing modestly
   If gamStory=>17
    If promoUsed(178)=0 Then randy=Rnd(0,1000) Else randy=Rnd(0,100000)
    If randy=<1 And (charUpperCostume(charStar)=<4 Or (GetGender(charStar)=1 And charHatStyle(charStar)<>10)) And pAnim(cyc)<>195
     If promoBlock(178)=0 Then TriggerPromo(178,cyc,charPlayer(charJesus),0)
    EndIf
   EndIf
   ;179. criticize simple dress
   If gamStory=>17 And promoUsed(179)=0
    For v=1 To no_plays
     If cyc<>v And pChar(v)<>charJesus And InProximity(cyc,v,50)
      randy=Rnd(0,1000)
      If randy=<1 And charUpperCostume(pChar(v))=<4 Then TriggerPromo(179,cyc,charPlayer(charJesus),v)
     EndIf
    Next
   EndIf
   ;180. criticize prayer
   If gamStory=>10 And promoUsed(180)=0
    For v=1 To no_plays
     If cyc<>v And pChar(v)<>charJesus And InProximity(cyc,v,50)
      randy=Rnd(0,1000)
      If randy=<1 And pAnim(v)=>193 And pAnim(v)=<196 Then TriggerPromo(180,cyc,charPlayer(charJesus),v)
     EndIf
    Next
   EndIf
  EndIf
 EndIf
 ;NOVELTY SCENES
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
 If pChar(cyc)=>101 And pChar(cyc)=<110
  If charPlayer(charChrist)>0 And charVisibility#(charChrist)>0.5
   randy=Rnd(0,100)
   If randy=<1 And pFocBlock(cyc)=0 Then pAgenda(cyc)=1 : pFoc(cyc)=charPlayer(charChrist) : pFocBlock(cyc)=100
  EndIf
 Else
  If gamStory=>6 And charRole(pChar(cyc))=2 And pChar(cyc)<>charJesus And charPlayer(charJesus)>0 And charVisibility#(charJesus)>0.5
   If InsideKaba(pX#(charPlayer(charJesus)),pY#(charPlayer(charJesus)),pZ#(charPlayer(charJesus)))=0
    randy=Rnd(0,1000)
    If randy=<1 And pFocBlock(cyc)=0 Then pAgenda(cyc)=1 : pFoc(cyc)=charPlayer(charJesus) : pFocBlock(cyc)=100
   EndIf
  EndIf
 EndIf
 If pChar(cyc)=charProtege And promoUsed(60)>0 And charRelationship(pChar(cyc),charStar)>0 And charVisibility#(charStar)>0.5
  If pFocBlock(cyc)=0 Then pAgenda(cyc)=1 : pFoc(cyc)=charPlayer(charStar) : pFocBlock(cyc)=100
 EndIf
 ;haunted by satan
 If pChar(cyc)=charSatan And charVisibility#(charStar)>0.5
  If pFocBlock(cyc)=0 Then pAgenda(cyc)=1 : pFoc(cyc)=charPlayer(charStar) : pFocBlock(cyc)=100
 EndIf
 ;pestered by family!
 If pChar(cyc)<>charJesus And pFocBlock(cyc)=0
  If charSpouse(pChar(cyc))>0 And charPlayer(charSpouse(pChar(cyc)))>0 And charVisibility#(charSpouse(pChar(cyc)))>0.5
   pFoc(cyc)=charPlayer(charSpouse(pChar(cyc)))
   pAgenda(cyc)=1 : pFollow(cyc)=20 : pFocBlock(cyc)=100
  EndIf
  father=charFather(pChar(cyc))
  If charFather(pChar(cyc))>0 And charPlayer(charFather(pChar(cyc)))>0 And charVisibility#(charFather(pChar(cyc)))>0.5
   pFoc(cyc)=charPlayer(charFather(pChar(cyc)))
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
 ;1. muhammad on mount hira
 If gamStory=1 And gamLocation=18
  If pChar(cyc)=charJesus Then pAgenda(cyc)=-1 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
 EndIf
 If gamStory=2 And gamLocation=18
  If pChar(cyc)=charJesus
   If pX#(cyc)>-150 And pX#(cyc)<150 And pZ#(cyc)>300 And pY#(cyc)<90
    pAgenda(cyc)=0 : pSitAgenda(cyc)=0 : pTX#(cyc)=-7 : pTZ#(cyc)=400
   Else
    If pFocBlock(cyc)=0 Then pAgenda(cyc)=1 : pFoc(cyc)=charPlayer(charStar) : pFocBlock(cyc)=100 : pFollow(cyc)=20 : pSitAgenda(cyc)=0
   EndIf
  EndIf
 EndIf
 ;2. preaching in mecca
 If (gamStory=2 Or gamStory=5) And gamLocation=14
  If pChar(cyc)=charJesus
   pAgenda(cyc)=-1 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
  Else
   If pTX#(cyc)<100 Or pTZ#(cyc)<70 Then pAgenda(cyc)=0 : pTX#(cyc)=Rnd(100,300) : pTZ#(cyc)=Rnd(70,250)
   If ReachedCord(pX#(cyc),pZ#(cyc),pX#(charPlayer(charJesus)),pZ#(charPlayer(charJesus)),100)
    If pFocBlock(cyc)=0 Then pFoc(cyc)=charPlayer(charJesus) : pFocBlock(cyc)=100
   EndIf
  EndIf
 EndIf
 ;3/4. finding khadijah
 If gamStory=4
  If pChar(cyc)=charJesus And pFocBlock(cyc)=0 Then pAgenda(cyc)=1 : pFoc(cyc)=charPlayer(charStar) : pFocBlock(cyc)=100 : pFollow(cyc)=20 : pSitAgenda(cyc)=0
  If pChar(cyc)=charKhadijah And pFocBlock(cyc)=0 Then pAgenda(cyc)=1 : pFoc(cyc)=charPlayer(charJesus) : pFocBlock(cyc)=100 : pFollow(cyc)=20 : pSitAgenda(cyc)=0
 EndIf
 If gamStory=5 
  If pChar(cyc)=charKhadijah And charPlayer(charJesus)>0 And pFocBlock(cyc)=0 Then pAgenda(cyc)=1 : pFoc(cyc)=charPlayer(charJesus) : pFocBlock(cyc)=100 : pFollow(cyc)=20 : pSitAgenda(cyc)=0
 EndIf
 ;6/7. speech aftermath
 If gamStory=>6 And gamStory=<7 And gamLocation=14
  If pChar(cyc)=charJesus
   If pFocBlock(cyc)=0 Then pAgenda(cyc)=1 : pFoc(cyc)=charPlayer(charStar) : pFocBlock(cyc)=100 : pFollow(cyc)=20
  Else
   If gamStory=6
    charAngerTim(pChar(cyc),charJesus)=100
    If pFocBlock(cyc)=0 Then pAgenda(cyc)=1 : pFoc(cyc)=charPlayer(charJesus) : pFocBlock(cyc)=100
   EndIf
  EndIf
 EndIf
 ;7. death of Khadijah
 If gamStory=>7 And gamStory=<8 And gamLocation=9
  If pChar(cyc)=charJesus
   pAgenda(cyc)=-1 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
   If pChar(cyc)=charJesus And ReachedCord(pX#(cyc),pZ#(cyc),pTX#(cyc),pTZ#(cyc),10) And pSitAgenda(cyc)<125 Then pSitAgenda(cyc)=125
  EndIf
 EndIf
 ;8. seeing as I do
 If gamStory=8 And gamLocation=18
  If pChar(cyc)=charJesus Then pAgenda(cyc)=-1 : pSitAgenda(cyc)=0 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
 EndIf
 ;9. learning to pray
 If gamStory=9 And gamLocation=15
  If pChar(cyc)=charJesus
   pAgenda(cyc)=-1 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
   If gamPromo<>9 Then pSitAgenda(cyc)=100
  EndIf
 EndIf
 ;10/11. abused slave
 If gamStory=>10 And gamStory=<11 And gamLocation=10 And charPlayer(charSlave)>0
  If pChar(cyc)=charJesus And pFocBlock(cyc)=0 Then pAgenda(cyc)=1 : pFoc(cyc)=charPlayer(charSlave) : pFocBlock(cyc)=100 : pFollow(cyc)=30 : pSitAgenda(cyc)=0
  If pChar(cyc)=charSlaveMaster And pFocBlock(cyc)=0 Then charAngerTim(pChar(cyc),charSlave)=1000 : pAgenda(cyc)=1 : pFoc(cyc)=charPlayer(charSlave) : pFocBlock(cyc)=100 : pFollow(cyc)=20 : pSitAgenda(cyc)=0
  If pChar(cyc)=charSlave Then pAgenda(cyc)=-1 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
 EndIf
 ;12. abused woman
 If gamStory=12 And gamLocation=11 And charPlayer(charWoman)>0
  If pChar(cyc)=charJesus And pFocBlock(cyc)=0 Then pAgenda(cyc)=1 : pFoc(cyc)=charPlayer(charWoman) : pFocBlock(cyc)=100 : pFollow(cyc)=30 : pSitAgenda(cyc)=0
  If pChar(cyc)=charWomanAbuser And pFocBlock(cyc)=0 Then charAngerTim(pChar(cyc),charWoman)=1000 : pAgenda(cyc)=1 : pFoc(cyc)=charPlayer(charWoman) : pFocBlock(cyc)=100 : pFollow(cyc)=20 : pSitAgenda(cyc)=0
  If pChar(cyc)=charWoman Then pAgenda(cyc)=-1 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
 EndIf
 ;13. abused child
 If gamStory=13 And gamLocation=8 And charPlayer(charChild)>0
  If pChar(cyc)=charJesus And pFocBlock(cyc)=0 Then pAgenda(cyc)=1 : pFoc(cyc)=charPlayer(charChild) : pFocBlock(cyc)=100 : pFollow(cyc)=30 : pSitAgenda(cyc)=0
  If pChar(cyc)=charChildAbuser And pFocBlock(cyc)=0 Then charAngerTim(pChar(cyc),charChild)=1000 : pAgenda(cyc)=1 : pFoc(cyc)=charPlayer(charChild) : pFocBlock(cyc)=100 : pFollow(cyc)=20 : pSitAgenda(cyc)=0
  ;If pChar(cyc)=charChild Then pAgenda(cyc)=-1 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
 EndIf
 ;+. capital punishment
 If gamStory=14 And gamLocation=4 And promoUsed(101)=0
  If pChar(cyc)=charJesus And pFocBlock(cyc)=0 Then pAgenda(cyc)=1 : pFoc(cyc)=charPlayer(charVictim) : pFocBlock(cyc)=100 : pFollow(cyc)=30 : pSitAgenda(cyc)=0
  If pChar(cyc)=charVictim And pFocBlock(cyc)=0 Then charAngerTim(pChar(cyc),charCriminal)=1000 : pAgenda(cyc)=1 : pFoc(cyc)=charPlayer(charCriminal) : pFocBlock(cyc)=100 : pFollow(cyc)=20 : pSitAgenda(cyc)=0
  ;If pChar(cyc)=charCriminal Then pAgenda(cyc)=-1 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
 EndIf 
 ;14. invisible
 If gamStory=14 And gamLocation=12 And promoUsed(101)>0
  If gotim>1000 And pChar(cyc)=charJesus And pFocBlock(cyc)=0 Then pAgenda(cyc)=1 : pFoc(cyc)=charPlayer(charStar) : pFocBlock(cyc)=100 : pFollow(cyc)=30 : pSitAgenda(cyc)=0
 EndIf
 ;15. judgement day
 If (gamStory=15 Or gamStory=56) And gamLocation=15
  If pChar(cyc)=charJesus
   pAgenda(cyc)=-1 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
  Else
   If pX#(cyc)>-250
    While pTX#(cyc)>0 Or pTX#(cyc)<-200 Or pTZ#(cyc)<-100 Or pTZ#(cyc)>100
     pAgenda(cyc)=-1 : pTX#(cyc)=Rnd(-200,0) : pTZ#(cyc)=Rnd(-100,100)
    Wend
    If pFocBlock(cyc)=0 Then pFoc(cyc)=charPlayer(charJesus) : pFocBlock(cyc)=100
   EndIf
  EndIf
 EndIf
 ;16. uniform dress
 If gamStory=16 And gamLocation=16
  If pChar(cyc)=charJesus Then pAgenda(cyc)=-1 : pSitAgenda(cyc)=0 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
  If charRole(pChar(cyc))=2 And pChar(cyc)<>charJesus
   If pFocBlock(cyc)=0 And charPlayer(charJesus)>0 Then pAgenda(cyc)=1 : pFoc(cyc)=charPlayer(charJesus) : pFocBlock(cyc)=100
   If ReachedCord(pX#(cyc),pZ#(cyc),pX#(charPlayer(charJesus)),pZ#(charPlayer(charJesus)),50) And pSitAgenda(cyc)<125 Then pSitAgenda(cyc)=125
  EndIf
 EndIf 
 ;18. moving mountains
 If gamStory=18 And promoUsed(113)=0 And gamLocation=11
  If pChar(cyc)=charJesus Then pAgenda(cyc)=-1 : pSitAgenda(cyc)=0 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
 EndIf
 ;19. magnetism
 If gamStory=>19 And gamStory=<20 And gamLocation=20
  If pChar(cyc)<>charJesus
   If pFocBlock(cyc)=0 And charPlayer(charJesus)>0 Then pAgenda(cyc)=1 : pFoc(cyc)=charPlayer(charJesus) : pFocBlock(cyc)=100 : pFollow(cyc)=50
  EndIf
 EndIf 
 ;20/21. preaching to children
 If gamStory=>20 And gamStory=<21 And gamLocation=19
  If pChar(cyc)=charJesus
   If gamStory=21 Then pAgenda(cyc)=-1 : pSitAgenda(cyc)=0 : pTX#(cyc)=0 : pTZ#(cyc)=350
  Else
   If pFocBlock(cyc)=0 And charPlayer(charJesus)>0 And pChar(cyc)<>charStar
    pAgenda(cyc)=1 : pFoc(cyc)=charPlayer(charJesus) : pFocBlock(cyc)=100 : pFollow(cyc)=20
    If gamStory=21 And charRole(pChar(cyc))<2 Then charAngerTim(pChar(cyc),charJesus)=1000 : charAngerTim(pChar(cyc),charStar)=1000
   EndIf
  EndIf
 EndIf  
 ;21. solace with christians
 If gamStory=21 And gamLocation=13
  If pChar(cyc)=charJesus Then pAgenda(cyc)=-1 : pSitAgenda(cyc)=0 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
 EndIf
 If gamStory=22 And gamLocation=13
  If pChar(cyc)=charJesus Then pAgenda(cyc)=-1 : pSitAgenda(cyc)=0 : pTX#(cyc)=-10 : pTZ#(cyc)=-340
 EndIf
 ;22. meeting christians
 If gamStory=22 And gamLocation=17
  If pChar(cyc)=charChristian Or pChar(cyc)=charPilate Then pAgenda(cyc)=-1 : pSitAgenda(cyc)=0 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
  If pChar(cyc)=charJesus Then pAgenda(cyc)=-1 : pSitAgenda(cyc)=0 : pTX#(cyc)=180 : pTZ#(cyc)=-145
 EndIf
 If (gamStory=23 And pChar(cyc)=charPilate) Or (gamStory=24 And promoUsed(114)=0 And pChar(cyc)=charChristian)
  If pFocBlock(cyc)=0 And charPlayer(charJesus)>0 Then pAgenda(cyc)=1 : pFoc(cyc)=charPlayer(charJesus) : pFocBlock(cyc)=100 : pFollow(cyc)=20
 EndIf
 ;25. Jew introduction buzz
 If gamStory=25 And gamLocation=6
  If pChar(cyc)<>charJesus
   If pFocBlock(cyc)=0 And charPlayer(charJesus)>0 Then pAgenda(cyc)=1 : pFoc(cyc)=charPlayer(charJesus) : pFocBlock(cyc)=100 : pFollow(cyc)=50
  EndIf
 EndIf
 ;26. invite muslims to emigrate
 If gamStory=26 And gamLocation=14
  If pChar(cyc)=charJesus
   pAgenda(cyc)=-1 : pSitAgenda(cyc)=0 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
  Else
   If pTZ#(cyc)<100 Then pAgenda(cyc)=0 : pTX#(cyc)=Rnd(-250,250) : pTZ#(cyc)=Rnd(100,250)
  EndIf
 EndIf 
 If gamStory=27 And gamLocation=14
  If pChar(cyc)=charJesus
   pAgenda(cyc)=-1 : pSitAgenda(cyc)=0 : pTX#(cyc)=0 : pTZ#(cyc)=415
  Else
   If pChar(cyc)<>charPilate And (pChar(cyc)<>charSceptic Or promoUsed(115)>0)
    If pFocBlock(cyc)=0 And charPlayer(charJesus)>0 Then pAgenda(cyc)=1 : pFoc(cyc)=charPlayer(charJesus) : pFocBlock(cyc)=100 : pFollow(cyc)=50
   EndIf
  EndIf
 EndIf
 ;27. the hijrah
 If gamStory=27 And gamLocation=10
  If pZ#(cyc)<300 Then pAgenda(cyc)=-1 : pSitAgenda(cyc)=0 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=Rnd(300,350) 
  If pZ#(cyc)=>300 And (pTX#(cyc)<-50 Or pTX#(cyc)>50) Then pTX#(cyc)=Rnd(-50,50)
  If pTZ#(cyc)<300 Then pTZ#(cyc)=Rnd(300,350)
  If pChar(cyc)=charJesus Then pTX#(cyc)=0 : pTZ#(cyc)=350
 EndIf 
 ;28. call to prayer
 If gamStory=28 And gamLocation=6
  pAgenda(cyc)=-1 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
  If pChar(cyc)<>charJesus And pFocBlock(cyc)=0 Then pFoc(cyc)=charPlayer(charJesus) : pFocBlock(cyc)=100
 EndIf
 ;29. drought / ablutions
 If gamStory=29 And promoUsed(157)=0 And gamLocation=5
  If pChar(cyc)=charJesus
   pAgenda(cyc)=-1 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
   If pAnim(cyc)=21 Then pSitAgenda(cyc)=100
  EndIf
 EndIf
 If gamStory=29 And promoUsed(157)>0 And gamLocation=6
  If pChar(cyc)=charJesus Then pAgenda(cyc)=-1 : pSitAgenda(cyc)=0 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
 EndIf
 If gamStory=30 And promoUsed(159)=0 And gamLocation=6
  If pChar(cyc)=charJesus
   pAgenda(cyc)=-1 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
  Else
   If pTX#(cyc)<-215 Or pTX#(cyc)>-15 Or pTZ#(cyc)<40 Or pTZ#(cyc)>240
    pAgenda(cyc)=-1 : pTX#(cyc)=Rnd(-215,-15) : pTZ#(cyc)=Rnd(40,240) 
   EndIf
  EndIf
 EndIf
 ;30. pledge of war
 If gamStory=30 And promoUsed(159)>0 And gamLocation=2
  If pChar(cyc)=charJesus Then pAgenda(cyc)=-1 : pSitAgenda(cyc)=0 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
  If pChar(cyc)=charUbbay Then pAgenda(cyc)=-1 : pSitAgenda(cyc)=0 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
 EndIf
 ;31. necessity of war
 If gamStory=31 And gamLocation=6
  If pChar(cyc)=charUbbay Then pAgenda(cyc)=1 : pFoc(cyc)=charPlayer(charJesus) : pFocBlock(cyc)=100 : pFollow(cyc)=30
 EndIf
 ;32. strengthened for war
 If gamStory=32 And gamLocation=2 And gamPromo<>32
  If pChar(cyc)=charJesus Then pAgenda(cyc)=-1 : pSitAgenda(cyc)=100 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
 EndIf
 ;33. battle of badr
 If gamStory=33 And gamLocation=10
  pAgenda(cyc)=-1 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
 EndIf 
 If gamStory=35 And gamLocation=10
  If AtWar(cyc)=0 And charRole(pChar(cyc))=2
   If pFoc(cyc)>0 And charRole(pChar(pFoc(cyc)))=1 And pAnim(pFoc(cyc))=>162 And pAnim(pFoc(cyc))=<163 
    randy=Rnd(0,1000)
    If randy=<1 And pSitAgenda(cyc)=0 Then pSitAgenda(cyc)=Rnd(100,200)
   EndIf
  EndIf
 EndIf 
 ;35. prisoners of war
 If gamStory=>35 And gamStory=<36 And gamLocation=4
  If pChar(cyc)=charJesus And pFocBlock(cyc)=0
   Repeat
    satisfied=1
    pFoc(cyc)=Rnd(0,no_plays)
    If pFoc(cyc)>0 And FindPrison(pFoc(cyc),1)=0 Then satisfied=0
    If pFoc(cyc)=cyc Then satisfied=0
   Until satisfied=1
   If pFoc(cyc)>0 Then pAgenda(cyc)=1 : pFocBlock(cyc)=Rnd(100,500) : pFollow(cyc)=50
  EndIf
 EndIf
 If gamStory=36 And promoUsed(160)=0
  If pChar(cyc)=charPilate And FindPrison(cyc,1)=0 And charPlayer(charJesus)>0 And pFocBlock(cyc)=0
   pAgenda(cyc)=1 : pFoc(cyc)=charPlayer(charJesus) : pFocBlock(cyc)=100 : pFollow(cyc)=30
  EndIf
 EndIf
 ;+. squabbling disciples
 If gamStory=37 And promoUsed(161)=0 And gamLocation=6
  If pChar(cyc)=charJesus Then pAgenda(cyc)=-1 : pSitAgenda(cyc)=0 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
  If pChar(cyc)=charVictim Or pChar(cyc)=charCriminal Then pAgenda(cyc)=-1 : pSitAgenda(cyc)=100 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
 EndIf
 If gamStory=37 And promoUsed(161)>0 And promoUsed(162)=0 And gamLocation=6
  If pChar(cyc)=charSceptic And charPlayer(charJesus)>0 And pFocBlock(cyc)=0 Then pAgenda(cyc)=1 : pFoc(cyc)=charPlayer(charJesus) : pFocBlock(cyc)=100 : pFollow(cyc)=30
 EndIf
 ;37. bolstered quraysh
 If gamStory=37 And promoUsed(161)>0 And promoUsed(162)>0 And gamLocation=10
  If pChar(cyc)=charJesus Then pAgenda(cyc)=-1 : pSitAgenda(cyc)=0 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
  If pChar(cyc)=charUbbay Then pAgenda(cyc)=-1 : pSitAgenda(cyc)=0 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
 EndIf
 ;38. battle of uhud
 If gamStory=38 And gamLocation=2
  pAgenda(cyc)=-1 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
 EndIf 
 If gamStory=39 And promoUsed(163)=0 And gamLocation=2
  If pAnim(charPlayer(charJesus))=162 Or pAnim(charPlayer(charJesus))=163
   If pChar(cyc)=charPilate And pFocBlock(cyc)=0 Then pAgenda(cyc)=1 : pFoc(cyc)=charPlayer(charJesus) : pFocBlock(cyc)=100 : pFollow(cyc)=30
  EndIf
 EndIf 
 ;44. multiple wives
 If gamStory=44 And gamLocation=6
  If pChar(cyc)=charWoman And charPlayer(charJesus)>0 And pFocBlock(cyc)=0
   pAgenda(cyc)=1 : pFoc(cyc)=charPlayer(charJesus) : pFocBlock(cyc)=100 : pFollow(cyc)=30
  EndIf
 EndIf
 ;+. tree gazing
 If gamStory=45 And gamLocation=1
  If pChar(cyc)=charJesus Then pAgenda(cyc)=-1 : pSitAgenda(cyc)=0 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
 EndIf
 ;45. kept out of mecca
 If ((gamStory=45 And promoUsed(167)>0) Or gamStory=46) And gamLocation=10
  pAgenda(cyc)=-1 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
  If gamStory=46 And pChar(cyc)=charPilate Then pSitAgenda(cyc)=0 : pTZ#(cyc)=-405
  If gamStory=46 And pChar(cyc)=charJesus Then pSitAgenda(cyc)=0 : pTZ#(cyc)=-395
 EndIf
 ;46. biased treaty
 If gamStory=46 And gamLocation=14
  If pChar(cyc)=charJesus Or pChar(cyc)=charPilate
   pAgenda(cyc)=-1 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
  EndIf
 EndIf
 ;47. unhappy muslims
 If gamStory=47 And gamLocation=10
  If pChar(cyc)=charJesus
   pAgenda(cyc)=-1 : pSitAgenda(cyc)=0 : pTX#(cyc)=0 : pTZ#(cyc)=0
  Else
   pAgenda(cyc)=-1 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
   If charPlayer(charJesus)>0 And pFocBlock(cyc)=0 Then pFoc(cyc)=charPlayer(charJesus) : pFocBlock(cyc)=100
  EndIf
 EndIf
 If gamStory=48 And gamLocation=10
  If pChar(cyc)=charJesus Then pAgenda(cyc)=-1 : pSitAgenda(cyc)=0 : pTX#(cyc)=0 : pTZ#(cyc)=-395
 EndIf
 ;48. secret converts
 If gamStory=48 And gamLocation=14
  If pChar(cyc)=charJesus
   pAgenda(cyc)=-1 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
   If gamPromo=0 Then pSitAgenda(cyc)=500
  Else
   If pTX#(cyc)<100 Or pTZ#(cyc)<70 Then pAgenda(cyc)=0 : pTX#(cyc)=Rnd(100,300) : pTZ#(cyc)=Rnd(70,250)
  EndIf
 EndIf
 ;50. marching on mecca
 If gamStory=50 And gamLocation=10
  pAgenda(cyc)=-1 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
  If charRole(pChar(cyc))=2 Then pTZ#(cyc)=-175
  If pChar(cyc)=charJesus Then pTZ#(cyc)=-200
 EndIf
 ;51. death of abu jahl
 If gamStory=51 And gamLocation=10
  If pChar(cyc)<>charPilate And pAnim(charPlayer(charPilate))<>162 And pAnim(charPlayer(charPilate))<>163
   If pFocBlock(cyc)=0 Then pAgenda(cyc)=1 : pFoc(cyc)=charPlayer(charPilate) : pFocBlock(cyc)=100
   charAngerTim(pChar(cyc),charPilate)=100
  EndIf
 EndIf
 If gamStory=52 And gamLocation=10
  If charRole(pChar(cyc))=2 Then pAgenda(cyc)=-1 : pTX#(cyc)=0 : pTZ#(cyc)=-400
 EndIf
 ;52. purifying kaba
 If gamStory=52 And gamLocation=14
  If pChar(cyc)=charJesus
   pAgenda(cyc)=-1 : pSitAgenda(cyc)=0 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
  Else
   If pFocBlock(cyc)=0 Then pFoc(cyc)=charPlayer(charJesus) : pFocBlock(cyc)=100
   If InsideKaba(pTX#(cyc),pY#(cyc),pTZ#(cyc)) Then pAgenda(cyc)=0 : pTX#(cyc)=Rnd(100,300) : pTZ#(cyc)=Rnd(70,250)
  EndIf
 EndIf
 If gamStory=53 And promoUsed(169)=0
  randy=Rnd(0,100)
  If randy=<1 And no_weaps>0 And pHolding(cyc)=0 And pScar(cyc,21)=<4 And pAgenda(cyc)<>20
   If InsideKaba(pX#(cyc),pY#(cyc),pZ#(cyc)) And PurifiedKaba()=0 Then pAgenda(cyc)=20 : pWeapFoc(cyc)=0
  EndIf
  If pChar(cyc)=charJesus
   If PurifiedKaba() And promoUsed(168)=0 Then pAgenda(cyc)=-1 : pTX#(cyc)=110 : pTZ#(cyc)=20
   If promoUsed(168)>0 And promoUsed(169)=0 Then pAgenda(cyc)=-1 : pTX#(cyc)=20 : pTZ#(cyc)=-20
  EndIf
 EndIf
 ;53. circling kaba
 If gamStory=53 And promoUsed(169)>0
  If pChar(cyc)=charJesus And InsideKaba(pX#(cyc),pY#(cyc),pZ#(cyc))
   pAgenda(cyc)=-1 : pSitAgenda(cyc)=0 : pTX#(cyc)=195 : pTZ#(cyc)=95
  EndIf
 EndIf
 If gamStory=>54 And gamStory=<56 And gamLocation=14
  pAgenda(cyc)=-1
  If (pX#(cyc)=>0 And pZ#(cyc)=>0) Or ReachedCord(pX#(cyc),pZ#(cyc),25,250,30) Then pTX#(cyc)=230 : pTZ#(cyc)=-10
  If (pX#(cyc)=>0 And pZ#(cyc)<0) Or ReachedCord(pX#(cyc),pZ#(cyc),230,-10,30) Then pTX#(cyc)=25 : pTZ#(cyc)=-205
  If (pX#(cyc)<0 And pZ#(cyc)<0) Or ReachedCord(pX#(cyc),pZ#(cyc),25,-205,30) Then pTX#(cyc)=-260 : pTZ#(cyc)=40
  If (pX#(cyc)<0 And pZ#(cyc)=>0) Or ReachedCord(pX#(cyc),pZ#(cyc),-260,40,30) Then pTX#(cyc)=25 : pTZ#(cyc)=250
  pFollow(cyc)=25
 EndIf
 ;54. death of satan
 If gamStory=54 And gamLocation=15
  If pChar(cyc)=charSatan Or pChar(cyc)=charJesus 
   pAgenda(cyc)=-1 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
  Else
   If pAnim(charPlayer(charSatan))<>162 And pAnim(charPlayer(charSatan))<>163
    If pFocBlock(cyc)=0 Then pFoc(cyc)=charPlayer(charSatan) : pFocBlock(cyc)=100
    If promoUsed(170)>0;InProximity(charPlayer(charStar),charPlayer(charSatan),100)
     pAgenda(cyc)=1 : charAngerTim(pChar(cyc),charSatan)=100
    Else
     pAgenda(cyc)=-1 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
    EndIf
   EndIf
  EndIf
 EndIf
 ;55. sitting on kaba
 If gamStory=>55 And gamStory=<56 And gamLocation=14 And charLocation(charJesus)=14
  If pChar(cyc)=charJesus 
   pAgenda(cyc)=-1 : pSitAgenda(cyc)=100 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
  Else
   If ReachedCord(pX#(cyc),pZ#(cyc),pX#(charPlayer(charJesus)),pZ#(charPlayer(charJesus)),100)
    If pFocBlock(cyc)=0 Then pFoc(cyc)=charPlayer(charJesus) : pFocBlock(cyc)=100
   EndIf
  EndIf
 EndIf
 ;57. loyalty to medina
 If gamStory=57 And gamLocation=10
  pAgenda(cyc)=-1 : pSitAgenda(cyc)=0 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
 EndIf
 If gamStory=58 And gamLocation=10
  If pChar(cyc)=charJesus Then pAgenda(cyc)=-1 : pTX#(cyc)=0 : pTZ#(cyc)=400
 EndIf
 ;58. death of muhammad
 If gamStory=>58 And gamStory=<59 And promoUsed(171)>0 And gamLocation=6
  If charPlayer(charJesus) And (pAnim(charPlayer(charJesus))=162 Or pAnim(charPlayer(charJesus))=163)
   If pFocBlock(cyc)=0
    pFoc(cyc)=charPlayer(charJesus) : pFocBlock(cyc)=100 
    If gamStory=58 Then pAgenda(cyc)=1 : pFollow(cyc)=50
   EndIf
  EndIf
 EndIf
 ;60. next generation
 If gamStory=>60 And gamStory=<61 And gamPromo<>60 And gamLocation=18
  pAgenda(cyc)=-1 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
  If gamStory=61 Then pSitAgenda(cyc)=100 Else pSitAgenda(cyc)=0
 EndIf

 ;trial positions
 If gamTrial>0 And gamLocation=15
  If pX#(cyc)>-250
   While pTX#(cyc)>0 Or pTX#(cyc)<-200 Or pTZ#(cyc)<-100 Or pTZ#(cyc)>100
    pAgenda(cyc)=-1 : pTX#(cyc)=Rnd(-200,0) : pTZ#(cyc)=Rnd(-100,100)
   Wend
  EndIf
  If pChar(cyc)=charBarrabas Then pAgenda(cyc)=-1 : pTX#(cyc)=charX#(pChar(cyc)) : pTZ#(cyc)=charZ#(pChar(cyc))
  If pChar(cyc)=charPilate Then pAgenda(cyc)=-1 : pTX#(cyc)=-275 : pTZ#(cyc)=0
 EndIf
 ;surround crucifixions
 If gamLocation=8
  If charCrucified(charStar)>0 And charHealth(charStar)>0 And pChar(cyc)<>charStar
   If pFocBlock(cyc)=0 And charPlayer(charStar)>0 Then pAgenda(cyc)=1 : pFoc(cyc)=charPlayer(charStar) : pFocBlock(cyc)=100
  EndIf
  If charCrucified(charBarrabas)>0 And charHealth(charBarrabas)>0 And pChar(cyc)<>charBarrabas
   If pFocBlock(cyc)=0 And charPlayer(charBarrabas)>0 Then pAgenda(cyc)=1 : pFoc(cyc)=charPlayer(charBarrabas) : pFocBlock(cyc)=100
  EndIf
 EndIf
End Function

;DEATH VIABLE?
Function DeathViable(char)
 viable=1
 ;key to story
 If char=charKhadijah And gamStory=<7 Then viable=0
 If char=charSlave And gamStory=<11 Then viable=0
 If char=charSlaveMaster And gamStory=<11 Then viable=0 
 If char=charWoman And gamStory=<12 Then viable=0 
 If char=charWomanAbuser And gamStory=<12 Then viable=0
 If char=charChild And gamStory=<13 Then viable=0 
 If char=charChildAbuser And gamStory=<13 Then viable=0 
 If char=charCriminal And gamStory=<14 Then viable=0 
 If char=charVictim And gamStory=<14 Then viable=0 
 If char=charChristian And gamStory=<25 Then viable=0 
 If char=charSceptic And gamStory=<27 Then viable=0 
 If char=charUbbay And gamStory=<37 Then viable=0 
 If char=charPilate And gamStory=<50 Then viable=0
 If char=charSatan And (gamStory=<53 Or promoUsed(170)=0) Then viable=0
 If char=charJesus And (gamStory=<57 Or promoUsed(171)=0) Then viable=0 
 If char=charProtege And gamStory=<60 Then viable=0 
 If char=charChrist Then viable=0 
 ;protect promos
 If screen=50 And go=0
  If gamPromo>0 Or gamTrial>0 Then viable=0 
 EndIf
 Return viable
End Function

;DESCRIBE DESTINY
Function DescribeDestiny(char,x,y)
 destiny$=""
 If char=charStar Then destiny$="This character is controlled by the player"
 If char=charJesus Then destiny$="This character is destined to be the Prophet"
 If char=charPilate Then destiny$="This character is destined to lead the Quraysh"
 If char=charSatan Then destiny$="This character is destined to be Satan"
 If char=charKhadijah Then destiny$="This character is destined to be the Prophet's wife" 
 If char=charChrist Then destiny$="This character is Jesus from The You Testament"
 If char=>101 And char=<110 Then destiny$="This character is destined to be a Christian"
 If char=charChristian Then destiny$="This character is destined to be a Christian leader"
 If char=charWoman Then destiny$="This character is destined to be an abused spouse"
 If char=charWomanAbuser Then destiny$="This character is destined to abuse his spouse"
 If char=charSlave Then destiny$="This character is destined to be an abused slave" 
 If char=charSlaveMaster Then destiny$="This character is destined to abuse slaves" 
 If char=charChild Then destiny$="This character is destined to be an abused child" 
 If char=charChildAbuser Then destiny$="This character is destined to abuse a child" 
 If char=charCriminal Then destiny$="This character is destined to be a criminal" 
 If char=charVictim Then destiny$="This character is destined to a victim of crime" 
 If char=charSceptic Then destiny$="This character is destined to be a sceptic" 
 If char=charUbbay Then destiny$="This character is destined to be the leader of Medina" 
 If char=charProtege Then destiny$="This character is destined to be your protege" 
 SetFont fontStory(2)
 Outline(destiny$,x,y,0,0,0,255,50,50)
End Function