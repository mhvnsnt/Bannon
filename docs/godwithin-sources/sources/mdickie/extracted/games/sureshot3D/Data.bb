;//////////////////////////////////////////////////////////////////////////////
;------------------------------- SURE SHOT: DATA ------------------------------
;//////////////////////////////////////////////////////////////////////////////


;////////////// SAVING AND RESTORING /////////////////

;SAVE OPTIONS
Function SaveOptions()
 fileout=WriteFile("Data/Options.dat")
  WriteInt fileout,optRes
  WriteInt fileout,optDisplay
  WriteInt fileout,optControls
  WriteInt fileout,optLine
  WriteInt fileout,optHealth
  WriteInt fileout,optTags
  WriteInt fileout,optBury
  WriteInt fileout,optBullets
 CloseFile(fileout)
End Function

;LOAD OPTIONS
Function LoadOptions()
 filein=ReadFile("Data/Options.dat")
  optRes=ReadInt(filein)
  optDisplay=ReadInt(filein)
  optControls=ReadInt(filein)
  optLine=ReadInt(filein)
  optHealth=ReadInt(filein)
  optTags=ReadInt(filein)
  optBury=ReadInt(filein)
  optBullets=ReadInt(filein)
 CloseFile(filein)
End Function

;SAVE PROGRESS
Function SaveProgress()
 fileout=WriteFile("Data/Progress.dat")
  WriteInt fileout,gamCompleted
  WriteInt fileout,gamProgress
  WriteInt fileout,gamTime
  For count=1 To 25
   WriteInt fileout,gamHiScore(count)
  Next
 CloseFile(fileout)
End Function

;LOAD PROGRESS
Function LoadProgress()
 filein=ReadFile("Data/Progress.dat")
  gamCompleted=ReadInt(filein)
  gamProgress=ReadInt(filein)
  gamTime=ReadInt(filein)
  For count=1 To 25
   gamHiScore(count)=ReadInt(filein)
  Next
 CloseFile(filein)
End Function

;//////////////// ENEMY PROPERTIES ////////////////
eName$(1)="Trooper"
eHealth(1)=15
eSpeed#(1)=1.75
eEvasion(1)=200
eRange(1)=7
eName$(2)="Armoured Trooper"
eHealth(2)=30
eSpeed#(2)=1.25
eEvasion(2)=400
eRange(2)=7
eName$(3)="Special Trooper"
eHealth(3)=20
eSpeed#(3)=2.25
eEvasion(3)=100
eRange(3)=7
eName$(4)="Traitor"
eHealth(4)=15
eSpeed#(4)=1.75
eEvasion(4)=200
eRange(4)=7
eName$(5)="Officer"
eHealth(5)=15
eSpeed#(5)=2.0
eEvasion(5)=150
eRange(5)=6
eName$(6)="Knifeman"
eHealth(6)=10
eSpeed#(6)=2.25
eEvasion(6)=100
eRange(6)=3
eName$(7)="Muscleman"
eHealth(7)=10
eSpeed#(7)=1.25
eEvasion(7)=400
eRange(7)=3
eName$(8)="Bomber"
eHealth(8)=15
eSpeed#(8)=1.5
eEvasion(8)=200
eRange(8)=3
eName$(9)="Hostage"
eHealth(9)=10
eSpeed#(9)=1.5
eEvasion(9)=200
eRange(9)=3
eName$(10)="Decoy Hostage"
eHealth(10)=10
eSpeed#(10)=1.5
eEvasion(10)=200
eRange(10)=3

;//////////////// ENEMY SELECTIONS ////////////////
Function GetEnemies(choice)
 ;0. random
 If choice=0
  textEnemies$="Random"
  For count=3 To 20
   enemyType(count)=Rnd(0,10)
   If no_plays=<4 Then enemyType(count)=Rnd(0,8)
   If enemyType(count)<1 Then enemyType(count)=1
  Next
 EndIf
 ;1-8. particular unit
 If choice=>1 And choice=<8
  textEnemies$="All "+eName$(choice)+"s"
  If choice=2 Then textEnemies$="All Armoured"
  If choice=3 Then textEnemies$="All Special"
  If choice=6 Then textEnemies$="All Knifemen"
  If choice=7 Then textEnemies$="All Musclemen"
  For count=3 To 20
   enemyType(count)=choice
  Next
 EndIf
 ;9. one of each
 If choice=9
  textEnemies$="One Of Each"
  adder=0
  For count=3 To 20
   adder=adder+1
   If adder>10 Then adder=1
   enemyType(count)=adder
  Next
 EndIf
 ;10. 2 by 2
 If choice=10
  textEnemies$="Two Of Each"
  enemyType(3)=7 : enemyType(4)=7
  enemyType(5)=1 : enemyType(6)=1
  enemyType(7)=2 : enemyType(8)=2
  enemyType(9)=4 : enemyType(10)=4
  enemyType(11)=5 : enemyType(12)=5
  enemyType(13)=9 : enemyType(14)=10
  enemyType(15)=6 : enemyType(16)=6
  enemyType(17)=8 : enemyType(18)=8
  enemyType(19)=3 : enemyType(20)=3
 EndIf
 ;11. Gunners
 If choice=11
  textEnemies$="Gunners"
  For count=3 To 20
   enemyType(count)=Rnd(1,5)
  Next
 EndIf
 ;12. Hand-To-Hand
 If choice=12
  textEnemies$="Hand-To-Hand"
  For count=3 To 20
   enemyType(count)=Rnd(5,8)
  Next
 EndIf
 ;13. hostage parade
 If choice=13
  textEnemies$="Hostage Parade"
  enemyType(3)=5 : enemyType(4)=9
  enemyType(5)=1 : enemyType(6)=10
  enemyType(7)=2 : enemyType(8)=9
  enemyType(9)=4 : enemyType(10)=10
  enemyType(11)=6 : enemyType(12)=9
  enemyType(13)=7 : enemyType(14)=10
  enemyType(15)=8 : enemyType(16)=9
  enemyType(17)=3 : enemyType(18)=10
  enemyType(19)=5 : enemyType(20)=9
 EndIf
 ;14. civil war
 If choice=14
  textEnemies$="Civil War"
  enemyType(3)=4 : enemyType(4)=9 : enemyType(5)=4 : enemyType(6)=9
  enemyType(7)=4 : enemyType(8)=9 : enemyType(9)=4 : enemyType(10)=9
  enemyType(11)=4 : enemyType(12)=9 : enemyType(13)=4 : enemyType(14)=9
  enemyType(15)=4 : enemyType(16)=9 : enemyType(17)=4 : enemyType(18)=9
  enemyType(19)=4 : enemyType(20)=9
 EndIf
 ;15. no hostages
 If choice=15
  textEnemies$="No Hostages"
  For count=3 To 20
   enemyType(count)=Rnd(1,8)
  Next
 EndIf
 ;------------- PRESET ENEMIES: WOODLANDS -----------------
 ;Area 1:1
 If choice=no_enemies+1
  textEnemies$="Area 1:1"
  enemyType(3)=1 : enemyType(4)=7
  enemyType(5)=1 : enemyType(6)=1
  enemyType(7)=7 : enemyType(8)=1
  enemyType(9)=1 : enemyType(10)=1
  enemyType(11)=1 : enemyType(12)=7
  enemyType(13)=1 : enemyType(14)=1
  enemyType(15)=7 : enemyType(16)=1
  enemyType(17)=1 : enemyType(18)=7
  enemyType(19)=1 : enemyType(20)=1
  gamEnemies=10 : gamStance=1 : gamRope=1
 EndIf
 ;Area 1:2
 If choice=no_enemies+2
  textEnemies$="Area 1:2"
  enemyType(3)=7 : enemyType(4)=1
  enemyType(5)=1 : enemyType(6)=1
  enemyType(7)=7 : enemyType(8)=1
  enemyType(9)=1 : enemyType(10)=2
  enemyType(11)=1 : enemyType(12)=7
  enemyType(13)=1 : enemyType(14)=1
  enemyType(15)=7 : enemyType(16)=1
  enemyType(17)=1 : enemyType(18)=7
  enemyType(19)=1 : enemyType(20)=1
  gamEnemies=11 : gamStance=1 : gamRope=1
 EndIf
 ;Area 1:3
 If choice=no_enemies+3
  textEnemies$="Area 1:3"
  enemyType(3)=2 : enemyType(4)=1
  enemyType(5)=1 : enemyType(6)=1
  enemyType(7)=7 : enemyType(8)=2
  enemyType(9)=1 : enemyType(10)=7
  enemyType(11)=1 : enemyType(12)=1
  enemyType(13)=1 : enemyType(14)=1
  enemyType(15)=7 : enemyType(16)=2
  enemyType(17)=1 : enemyType(18)=7
  enemyType(19)=2 : enemyType(20)=1
  gamEnemies=11 : gamStance=0 : gamRope=1
 EndIf
 ;Area 1:4
 If choice=no_enemies+4
  textEnemies$="Area 1:4"
  enemyType(3)=1 : enemyType(4)=1
  enemyType(5)=7 : enemyType(6)=2
  enemyType(7)=1 : enemyType(8)=1
  enemyType(9)=2 : enemyType(10)=5
  enemyType(11)=7 : enemyType(12)=1
  enemyType(13)=1 : enemyType(14)=7
  enemyType(15)=1 : enemyType(16)=2
  enemyType(17)=1 : enemyType(18)=1
  enemyType(19)=2 : enemyType(20)=5
  gamEnemies=10 : gamStance=2 : gamRope=0
 EndIf
 ;Area 1:5
 If choice=no_enemies+5
  textEnemies$="Area 1:5"
  enemyType(3)=1 : enemyType(4)=2
  enemyType(5)=7 : enemyType(6)=5
  enemyType(7)=1 : enemyType(8)=1
  enemyType(9)=6 : enemyType(10)=7
  enemyType(11)=2 : enemyType(12)=1
  enemyType(13)=6 : enemyType(14)=2
  enemyType(15)=1 : enemyType(16)=1
  enemyType(17)=7 : enemyType(18)=6
  enemyType(19)=2 : enemyType(20)=5
  gamEnemies=12 : gamStance=1 : gamRope=2
 EndIf
 ;------------- PRESET ENEMIES: PLAINS -----------------
 ;Area 2:1
 If choice=no_enemies+6
  textEnemies$="Area 2:1"
  enemyType(3)=2 : enemyType(4)=1
  enemyType(5)=6 : enemyType(6)=7
  enemyType(7)=1 : enemyType(8)=5
  enemyType(9)=1 : enemyType(10)=2
  enemyType(11)=6 : enemyType(12)=7
  enemyType(13)=1 : enemyType(14)=1
  enemyType(15)=7 : enemyType(16)=1
  enemyType(17)=2 : enemyType(18)=6
  enemyType(19)=1 : enemyType(20)=1
  gamEnemies=12 : gamStance=1 : gamRope=1
 EndIf
 ;Area 2:2
 If choice=no_enemies+7
  textEnemies$="Area 2:2"
  enemyType(3)=6 : enemyType(4)=1
  enemyType(5)=1 : enemyType(6)=2
  enemyType(7)=5 : enemyType(8)=7
  enemyType(9)=1 : enemyType(10)=6
  enemyType(11)=2 : enemyType(12)=1
  enemyType(13)=1 : enemyType(14)=1
  enemyType(15)=7 : enemyType(16)=2
  enemyType(17)=6 : enemyType(18)=1
  enemyType(19)=5 : enemyType(20)=1
  gamEnemies=12 : gamStance=1 : gamRope=1
 EndIf
 ;Area 2:3
 If choice=no_enemies+8
  textEnemies$="Area 2:3"
  enemyType(3)=7 : enemyType(4)=6
  enemyType(5)=1 : enemyType(6)=2
  enemyType(7)=6 : enemyType(8)=1
  enemyType(9)=7 : enemyType(10)=1
  enemyType(11)=6 : enemyType(12)=7
  enemyType(13)=1 : enemyType(14)=1
  enemyType(15)=5 : enemyType(16)=2
  enemyType(17)=1 : enemyType(18)=6
  enemyType(19)=7 : enemyType(20)=1
  gamEnemies=12 : gamStance=0 : gamRope=0
 EndIf
 ;Area 2:4
 If choice=no_enemies+9
  textEnemies$="Area 2:4"
  enemyType(3)=2 : enemyType(4)=1
  enemyType(5)=6 : enemyType(6)=7
  enemyType(7)=1 : enemyType(8)=1
  enemyType(9)=2 : enemyType(10)=6
  enemyType(11)=5 : enemyType(12)=9
  enemyType(13)=2 : enemyType(14)=1
  enemyType(15)=1 : enemyType(16)=2
  enemyType(17)=6 : enemyType(18)=9
  enemyType(19)=7 : enemyType(20)=5
  gamEnemies=13 : gamStance=2 : gamRope=2
 EndIf
 ;Area 2:5
 If choice=no_enemies+10
  textEnemies$="Area 2:5"
  enemyType(3)=5 : enemyType(4)=9
  enemyType(5)=2 : enemyType(6)=1
  enemyType(7)=6 : enemyType(8)=7
  enemyType(9)=1 : enemyType(10)=1
  enemyType(11)=6 : enemyType(12)=9
  enemyType(13)=2 : enemyType(14)=5
  enemyType(15)=1 : enemyType(16)=6
  enemyType(17)=9 : enemyType(18)=1
  enemyType(19)=2 : enemyType(20)=7
  gamEnemies=14 : gamStance=1 : gamRope=1
 EndIf
 ;------------- PRESET ENEMIES: BASE -----------------
 ;Area 3:1
 If choice=no_enemies+11
  textEnemies$="Area 3:1"
  enemyType(3)=1 : enemyType(4)=7
  enemyType(5)=2 : enemyType(6)=9
  enemyType(7)=5 : enemyType(8)=4
  enemyType(9)=6 : enemyType(10)=1
  enemyType(11)=9 : enemyType(12)=4
  enemyType(13)=1 : enemyType(14)=2
  enemyType(15)=7 : enemyType(16)=1
  enemyType(17)=2 : enemyType(18)=9
  enemyType(19)=4 : enemyType(20)=6
  gamEnemies=14 : gamStance=1 : gamRope=1
 EndIf
 ;Area 3:2
 If choice=no_enemies+12
  textEnemies$="Area 3:2"
  enemyType(3)=7 : enemyType(4)=1
  enemyType(5)=4 : enemyType(6)=6
  enemyType(7)=9 : enemyType(8)=2
  enemyType(9)=5 : enemyType(10)=4
  enemyType(11)=1 : enemyType(12)=7
  enemyType(13)=4 : enemyType(14)=6
  enemyType(15)=2 : enemyType(16)=1
  enemyType(17)=7 : enemyType(18)=4
  enemyType(19)=5 : enemyType(20)=1
  gamEnemies=15 : gamStance=0 : gamRope=2
 EndIf
 ;Area 3:3
 If choice=no_enemies+13
  textEnemies$="Area 3:3"
  enemyType(3)=1 : enemyType(4)=9
  enemyType(5)=7 : enemyType(6)=5
  enemyType(7)=4 : enemyType(8)=6
  enemyType(9)=2 : enemyType(10)=9
  enemyType(11)=1 : enemyType(12)=4
  enemyType(13)=9 : enemyType(14)=7
  enemyType(15)=2 : enemyType(16)=5
  enemyType(17)=1 : enemyType(18)=6
  enemyType(19)=9 : enemyType(20)=1
  gamEnemies=16 : gamStance=1 : gamRope=1
 EndIf
 ;Area 3:4
 If choice=no_enemies+14
  textEnemies$="Area 3:4"
  enemyType(3)=5 : enemyType(4)=2
  enemyType(5)=4 : enemyType(6)=1
  enemyType(7)=7 : enemyType(8)=9
  enemyType(9)=5 : enemyType(10)=1
  enemyType(11)=6 : enemyType(12)=2
  enemyType(13)=4 : enemyType(14)=1
  enemyType(15)=7 : enemyType(16)=5
  enemyType(17)=9 : enemyType(18)=6
  enemyType(19)=2 : enemyType(20)=1
  gamEnemies=13 : gamStance=2 : gamRope=0
 EndIf
 ;Area 3:5
 If choice=no_enemies+15
  textEnemies$="Area 3:5"
  enemyType(3)=9 : enemyType(4)=1
  enemyType(5)=4 : enemyType(6)=10
  enemyType(7)=5 : enemyType(8)=7
  enemyType(9)=2 : enemyType(10)=6
  enemyType(11)=1 : enemyType(12)=4
  enemyType(13)=9 : enemyType(14)=10
  enemyType(15)=1 : enemyType(16)=2
  enemyType(17)=6 : enemyType(18)=5
  enemyType(19)=4 : enemyType(20)=1
  gamEnemies=17 : gamStance=1 : gamRope=1
 EndIf
 ;------------- PRESET ENEMIES: MOUNTAINS -----------------
 ;Area 4:1
 If choice=no_enemies+16
  textEnemies$="Area 4:1"
  enemyType(3)=2 : enemyType(4)=1
  enemyType(5)=10 : enemyType(6)=7
  enemyType(7)=5 : enemyType(8)=9
  enemyType(9)=4 : enemyType(10)=1
  enemyType(11)=6 : enemyType(12)=2
  enemyType(13)=1 : enemyType(14)=9
  enemyType(15)=8 : enemyType(16)=6
  enemyType(17)=2 : enemyType(18)=7
  enemyType(19)=4 : enemyType(20)=1
  gamEnemies=16 : gamStance=1 : gamRope=1
 EndIf
 ;Area 4:2
 If choice=no_enemies+17
  textEnemies$="Area 4:2"
  enemyType(3)=1 : enemyType(4)=6
  enemyType(5)=2 : enemyType(6)=8
  enemyType(7)=4 : enemyType(8)=7
  enemyType(9)=1 : enemyType(10)=9
  enemyType(11)=5 : enemyType(12)=2
  enemyType(13)=10 : enemyType(14)=6
  enemyType(15)=8 : enemyType(16)=1
  enemyType(17)=4 : enemyType(18)=5
  enemyType(19)=7 : enemyType(20)=1
  gamEnemies=17 : gamStance=2 : gamRope=1
 EndIf
 ;Area 4:3
 If choice=no_enemies+18
  textEnemies$="Area 4:3"
  enemyType(3)=6 : enemyType(4)=8
  enemyType(5)=1 : enemyType(6)=4
  enemyType(7)=9 : enemyType(8)=2
  enemyType(9)=10 : enemyType(10)=5
  enemyType(11)=7 : enemyType(12)=9
  enemyType(13)=3 : enemyType(14)=2
  enemyType(15)=8 : enemyType(16)=5
  enemyType(17)=1 : enemyType(18)=4
  enemyType(19)=9 : enemyType(20)=6
  gamEnemies=15 : gamStance=1 : gamRope=0
 EndIf
 ;Area 4:4
 If choice=no_enemies+19
  textEnemies$="Area 4:4"
  enemyType(3)=3 : enemyType(4)=1
  enemyType(5)=2 : enemyType(6)=8
  enemyType(7)=3 : enemyType(8)=9
  enemyType(9)=6 : enemyType(10)=10
  enemyType(11)=5 : enemyType(12)=7
  enemyType(13)=9 : enemyType(14)=1
  enemyType(15)=4 : enemyType(16)=3
  enemyType(17)=2 : enemyType(18)=10
  enemyType(19)=1 : enemyType(20)=6
  gamEnemies=17 : gamStance=0 : gamRope=1
 EndIf
 ;Area 4:5
 If choice=no_enemies+20
  textEnemies$="Area 4:5"
  enemyType(3)=1 : enemyType(4)=10
  enemyType(5)=8 : enemyType(6)=4
  enemyType(7)=3 : enemyType(8)=9
  enemyType(9)=5 : enemyType(10)=7
  enemyType(11)=9 : enemyType(12)=2
  enemyType(13)=3 : enemyType(14)=8
  enemyType(15)=10 : enemyType(16)=6
  enemyType(17)=1 : enemyType(18)=2
  enemyType(19)=7 : enemyType(20)=5
  gamEnemies=18 : gamStance=1 : gamRope=2
 EndIf
 ;------------- PRESET ENEMIES: COAST -----------------
 ;Area 5:1
 If choice=no_enemies+21
  textEnemies$="Area 5:1"
  enemyType(3)=1 : enemyType(4)=10
  enemyType(5)=4 : enemyType(6)=9
  enemyType(7)=5 : enemyType(8)=3
  enemyType(9)=2 : enemyType(10)=6
  enemyType(11)=9 : enemyType(12)=10
  enemyType(13)=7 : enemyType(14)=8
  enemyType(15)=1 : enemyType(16)=3
  enemyType(17)=4 : enemyType(18)=2
  enemyType(19)=5 : enemyType(20)=6
  gamEnemies=19 : gamStance=1 : gamRope=1
 EndIf
 ;Area 5:2
 If choice=no_enemies+22
  textEnemies$="Area 5:2"
  enemyType(3)=3 : enemyType(4)=7
  enemyType(5)=8 : enemyType(6)=6
  enemyType(7)=1 : enemyType(8)=9
  enemyType(9)=5 : enemyType(10)=2
  enemyType(11)=10 : enemyType(12)=4
  enemyType(13)=6 : enemyType(14)=8
  enemyType(15)=1 : enemyType(16)=2
  enemyType(17)=9 : enemyType(18)=3
  enemyType(19)=7 : enemyType(20)=2
  gamEnemies=19 : gamStance=1 : gamRope=1
 EndIf
 ;Area 5:3
 If choice=no_enemies+23
  textEnemies$="Area 5:3"
  enemyType(3)=6 : enemyType(4)=10
  enemyType(5)=4 : enemyType(6)=1
  enemyType(7)=3 : enemyType(8)=8
  enemyType(9)=7 : enemyType(10)=2
  enemyType(11)=9 : enemyType(12)=5
  enemyType(13)=1 : enemyType(14)=10
  enemyType(15)=2 : enemyType(16)=3
  enemyType(17)=6 : enemyType(18)=7
  enemyType(19)=8 : enemyType(20)=1
  gamEnemies=18 : gamStance=0 : gamRope=0
 EndIf
 ;Area 5:4
 If choice=no_enemies+24
  textEnemies$="Area 5:4"
  enemyType(3)=7 : enemyType(4)=7
  enemyType(5)=1 : enemyType(6)=1
  enemyType(7)=2 : enemyType(8)=2
  enemyType(9)=4 : enemyType(10)=4
  enemyType(11)=5 : enemyType(12)=5
  enemyType(13)=9 : enemyType(14)=10
  enemyType(15)=6 : enemyType(16)=6
  enemyType(17)=8 : enemyType(18)=8
  enemyType(19)=3 : enemyType(20)=3
  gamEnemies=20 : gamStance=1 : gamRope=2
 EndIf
 ;Area 5:5
 If choice=no_enemies+25
  textEnemies$="Area 5:5"
  enemyType(3)=5 : enemyType(4)=2
  enemyType(5)=3 : enemyType(6)=8
  enemyType(7)=1 : enemyType(8)=6
  enemyType(9)=9 : enemyType(10)=4
  enemyType(11)=3 : enemyType(12)=5
  enemyType(13)=7 : enemyType(14)=8
  enemyType(15)=1 : enemyType(16)=3
  enemyType(17)=10 : enemyType(18)=5
  enemyType(19)=6 : enemyType(20)=2
  gamEnemies=20 : gamStance=2 : gamRope=0
 EndIf
End Function

;//////////////// ENEMY SEQUENCES ////////////////
Function GetSequence(choice)
 ;0. random
 If choice=0
  textSequence$="Random"
  enemyTim(3)=150
  For count=4 To 20
   enemyTim(count)=enemyTim(count-1)+Rnd(10,500) 
  Next
 EndIf
 ;1. slow flow
 If choice=1
  textSequence$="Slow Flow"
  enemyTim(3)=150
  For count=4 To 20
   enemyTim(count)=enemyTim(count-1)+500
  Next
 EndIf
 ;2. steady flow
 If choice=2
  textSequence$="Steady Flow"
  enemyTim(3)=150
  For count=4 To 20
   enemyTim(count)=enemyTim(count-1)+250
  Next
 EndIf
 ;3. fast flow
 If choice=3
  textSequence$="Fast Flow"
  enemyTim(3)=150
  For count=4 To 20
   enemyTim(count)=enemyTim(count-1)+50
  Next
 EndIf
 ;4. accelerate
 If choice=4
  textSequence$="Accelerate"
  enemyTim(3)=150 : adder=500
  For count=4 To 20
   adder=adder-25
   If adder<10 Then adder=10
   enemyTim(count)=enemyTim(count-1)+adder
  Next
 EndIf
 ;5. decelerate
 If choice=5
  textSequence$="Decelerate"
  enemyTim(3)=150 : adder=50
  For count=4 To 20
   adder=adder+25
   enemyTim(count)=enemyTim(count-1)+adder
  Next
 EndIf
 ;6. 2 by 2
 If choice=6
  textSequence$="Two By Two"
  enemyTim(3)=150 : enemyTim(4)=150
  enemyTim(5)=550 : enemyTim(6)=550
  enemyTim(7)=950 : enemyTim(8)=950
  enemyTim(9)=1350 : enemyTim(10)=1350
  enemyTim(11)=1750 : enemyTim(12)=1750
  enemyTim(13)=2150 : enemyTim(14)=2150
  enemyTim(15)=2550 : enemyTim(16)=2550
  enemyTim(17)=2950 : enemyTim(18)=2950
  enemyTim(19)=3350 : enemyTim(20)=3350
 EndIf
 ;7. one big group
 If choice=7
  textSequence$="One Big Group"
  For count=3 To 20
   enemyTim(count)=150
  Next
 EndIf
 ;8. two big groups
 If choice=8
  textSequence$="Two Big Groups"
  range=(no_plays-2)/2
  For count=3 To (2+range)
   enemyTim(count)=150
  Next
  For count=(3+range) To no_plays
   enemyTim(count)=no_plays*125
  Next
 EndIf
 ;9. 3 groups
 If choice=9
  textSequence$="Three Groups"
  range=(no_plays-2)/3
  For count=3 To (2+range)
   enemyTim(count)=150
  Next
  For count=(3+range) To (2+(range*2))
   enemyTim(count)=no_plays*100
  Next
  For count=(3+(range*2)) To no_plays
   enemyTim(count)=no_plays*200
  Next
 EndIf
 ;------------- PRESET SEQUENCES: WOODLANDS -----------------
 ;Area 1:1
 If choice=no_seqs+1
  textSequence$="Area 1:1"
  enemyTim(3)=150
  For count=4 To 20
   enemyTim(count)=enemyTim(count-1)+250
  Next
 EndIf
 ;Area 1:2
 If choice=no_seqs+2
  textSequence$="Area 1:2"
  enemyTim(3)=150 : adder=50
  For count=4 To 20
   adder=adder+25
   enemyTim(count)=enemyTim(count-1)+adder
  Next
 EndIf
 ;Area 1:3
 If choice=no_seqs+3
  textSequence$="Area 1:3"
  enemyTim(3)=150
  For count=4 To 20
   enemyTim(count)=enemyTim(count-1)+500
  Next
 EndIf
 ;Area 1:4
 If choice=no_seqs+4
  textSequence$="Area 1:4"
  enemyTim(3)=150 : adder=500
  For count=4 To 20
   adder=adder-25
   If adder<10 Then adder=10
   enemyTim(count)=enemyTim(count-1)+adder
  Next
 EndIf
 ;Area 1:5
 If choice=no_seqs+5
  textSequence$="Area 1:5"
  range=(no_plays-2)/3
  For count=3 To (2+range)
   enemyTim(count)=150
  Next
  For count=(3+range) To (2+(range*2))
   enemyTim(count)=no_plays*100
  Next
  For count=(3+(range*2)) To no_plays
   enemyTim(count)=no_plays*200
  Next
 EndIf
 ;------------- PRESET SEQUENCES: PLAINS -----------------
 ;Area 2:1
 If choice=no_seqs+6
  textSequence$="Area 2:1"
  enemyTim(3)=150
  For count=4 To 20
   enemyTim(count)=enemyTim(count-1)+Rnd(10,500) 
  Next
 EndIf
 ;Area 2:2
 If choice=no_seqs+7
  textSequence$="Area 2:2"
  enemyTim(3)=150
  For count=4 To 20
   enemyTim(count)=enemyTim(count-1)+Rnd(10,500) 
  Next
 EndIf
 ;Area 2:3
 If choice=no_seqs+8 
  textSequence$="Area 2:3"
  enemyTim(3)=150
  For count=4 To 20
   enemyTim(count)=enemyTim(count-1)+500
  Next
 EndIf
 ;Area 2:4
 If choice=no_seqs+9
  textSequence$="Area 2:4"
  enemyTim(3)=150 : adder=500
  For count=4 To 20
   adder=adder-25
   If adder<10 Then adder=10
   enemyTim(count)=enemyTim(count-1)+adder
  Next
 EndIf
 ;Area 2:5
 If choice=no_seqs+10
  textSequence$="Area 2:5"
  range=(no_plays-2)/3
  For count=3 To (2+range)
   enemyTim(count)=150
  Next
  For count=(3+range) To (2+(range*2))
   enemyTim(count)=no_plays*100
  Next
  For count=(3+(range*2)) To no_plays
   enemyTim(count)=no_plays*200
  Next
 EndIf
 ;------------- PRESET SEQUENCES: BASE -----------------
 ;Area 3:1
 If choice=no_seqs+11
  textSequence$="Area 3:1"
  enemyTim(3)=150
  For count=4 To 20
   enemyTim(count)=enemyTim(count-1)+Rnd(10,500) 
  Next
 EndIf
 ;Area 3:2
 If choice=no_seqs+12
  textSequence$="Area 3:2"
  enemyTim(3)=150
  For count=4 To 20
   enemyTim(count)=enemyTim(count-1)+500
  Next
 EndIf
 ;Area 3:3
 If choice=no_seqs+13
  textSequence$="Area 3:3"
  enemyTim(3)=150 : enemyTim(4)=150
  enemyTim(5)=550 : enemyTim(6)=550
  enemyTim(7)=950 : enemyTim(8)=950
  enemyTim(9)=1350 : enemyTim(10)=1350
  enemyTim(11)=1750 : enemyTim(12)=1750
  enemyTim(13)=2150 : enemyTim(14)=2150
  enemyTim(15)=2550 : enemyTim(16)=2550
  enemyTim(17)=2950 : enemyTim(18)=2950
  enemyTim(19)=3350 : enemyTim(20)=3350
 EndIf
 ;Area 3:4
 If choice=no_seqs+14
  textSequence$="Area 3:4"
  enemyTim(3)=150
  For count=4 To 20
   enemyTim(count)=enemyTim(count-1)+Rnd(10,500) 
  Next
 EndIf
 ;Area 3:5
 If choice=no_seqs+15
  textSequence$="Area 3:5"
  range=(no_plays-2)/3
  For count=3 To (2+range)
   enemyTim(count)=150
  Next
  For count=(3+range) To (2+(range*2))
   enemyTim(count)=no_plays*100
  Next
  For count=(3+(range*2)) To no_plays
   enemyTim(count)=no_plays*200
  Next
 EndIf
 ;------------- PRESET SEQUENCES: MOUNTAINS -----------------
 ;Area 4:1
 If choice=no_seqs+16
  textSequence$="Area 4:1"
  enemyTim(3)=150 : adder=50
  For count=4 To 20
   adder=adder+25
   enemyTim(count)=enemyTim(count-1)+adder
  Next
 EndIf
 ;Area 4:2
 If choice=no_seqs+17
  textSequence$="Area 4:2"
  enemyTim(3)=150
  For count=4 To 20
   enemyTim(count)=enemyTim(count-1)+Rnd(10,500) 
  Next
 EndIf
 ;Area 4:3
 If choice=no_seqs+18
  textSequence$="Area 4:3"
  enemyTim(3)=150
  For count=4 To 20
   enemyTim(count)=enemyTim(count-1)+500
  Next
 EndIf
 ;Area 4:4
 If choice=no_seqs+19
  textSequence$="Area 4:4"
  enemyTim(3)=150
  For count=4 To 20
   enemyTim(count)=enemyTim(count-1)+Rnd(10,500) 
  Next
 EndIf
 ;Area 4:5
 If choice=no_seqs+20
  textSequence$="Area 4:5"
  range=(no_plays-2)/3
  For count=3 To (2+range)
   enemyTim(count)=150
  Next
  For count=(3+range) To (2+(range*2))
   enemyTim(count)=no_plays*100
  Next
  For count=(3+(range*2)) To no_plays
   enemyTim(count)=no_plays*200
  Next
 EndIf
 ;------------- PRESET SEQUENCES: COAST -----------------
 ;Area 5:1
 If choice=no_seqs+21
  textSequence$="Area 5:1"
  enemyTim(3)=150
  For count=4 To 20
   enemyTim(count)=enemyTim(count-1)+Rnd(10,500) 
  Next
 EndIf
 ;Area 5:2
 If choice=no_seqs+22
  textSequence$="Area 5:2"
  enemyTim(3)=150
  For count=4 To 20
   enemyTim(count)=enemyTim(count-1)+Rnd(10,500) 
  Next
 EndIf
 ;Area 5:3
 If choice=no_seqs+23
  textSequence$="Area 5:3"
  enemyTim(3)=150
  For count=4 To 20
   enemyTim(count)=enemyTim(count-1)+500
  Next
 EndIf
 ;Area 5:4
 If choice=no_seqs+24
  textSequence$="Area 5:4"
  enemyTim(3)=150 : enemyTim(4)=150
  enemyTim(5)=550 : enemyTim(6)=550
  enemyTim(7)=950 : enemyTim(8)=950
  enemyTim(9)=1350 : enemyTim(10)=1350
  enemyTim(11)=1750 : enemyTim(12)=1750
  enemyTim(13)=2150 : enemyTim(14)=2150
  enemyTim(15)=2550 : enemyTim(16)=2550
  enemyTim(17)=2950 : enemyTim(18)=2950
  enemyTim(19)=3350 : enemyTim(20)=3350
 EndIf
 ;Area 5:5
 If choice=no_seqs+25
  textSequence$="Area 5:5"
  range=(no_plays-2)/3
  For count=3 To (2+range)
   enemyTim(count)=150
  Next
  For count=(3+range) To (2+(range*2))
   enemyTim(count)=no_plays*100
  Next
  For count=(3+(range*2)) To no_plays
   enemyTim(count)=no_plays*200
  Next
 EndIf
End Function