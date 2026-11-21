;//////////////////////////////////////////////////////////////////////////////
;------------------------------ JESUS PROJECT: DATA ---------------------------
;//////////////////////////////////////////////////////////////////////////////

;------------------------------------------------------------------------
;///////////////////////////// OPTIONS //////////////////////////////////
;------------------------------------------------------------------------

;SAVE OPTIONS
Function SaveOptions()
 file=WriteFile("Data/Options.dat")
  ;preferences
  WriteInt file,optGameRes
  WriteInt file,optMenuRes
  WriteInt file,optPopulation
  WriteInt file,optFX
  WriteInt file,optGore 
  WriteInt file,optShadows
  WriteInt file,optFog
  WriteInt file,optMusicVolume
  ;key layout
  WriteInt file,keyAttack
  WriteInt file,keyManipulate
  WriteInt file,keyRun
  WriteInt file,keyPickUp
  WriteInt file,keyMeditate
  ;button layout
  WriteInt file,buttAttack
  WriteInt file,buttManipulate
  WriteInt file,buttRun
  WriteInt file,buttPickUp
  WriteInt file,buttMeditate
 CloseFile(file)
End Function

;LOAD OPTIONS
Function LoadOptions()
 file=ReadFile("Data/Options.dat")
  ;preferences
  optGameRes=ReadInt(file)
  optMenuRes=ReadInt(file)
  optPopulation=ReadInt(file)
  optFX=ReadInt(file)
  optGore=ReadInt(file)
  optShadows=ReadInt(file)
  optFog=ReadInt(file)
  optMusicVolume=ReadInt(file)
  ;key layout
  keyAttack=ReadInt(file)
  keyManipulate=ReadInt(file)
  keyRun=ReadInt(file)
  keyPickUp=ReadInt(file)
  keyMeditate=ReadInt(file)
  ;button layout
  buttAttack=ReadInt(file)
  buttManipulate=ReadInt(file)
  buttRun=ReadInt(file)
  buttPickUp=ReadInt(file)
  buttMeditate=ReadInt(file)
 CloseFile(file)
End Function

;------------------------------------------------------------------------
;////////////////////////////// UNIVERSE ////////////////////////////////
;------------------------------------------------------------------------

;SAVE UNIVERSE
Function SaveUniverse()
 file=WriteFile("Data/Universe.dat")
  For cyc=1 To 3
   WriteInt file,slotActive(cyc)
   WriteString file,slotName$(cyc)
  Next
  WriteInt file,gamCompleted
 CloseFile(file)
End Function

;LOAD UNIVERSE
Function LoadUniverse()
 file=ReadFile("Data/Universe.dat")
  For cyc=1 To 3
   slotActive(cyc)=ReadInt(file)
   slotName$(cyc)=ReadString(file)
   slotPreview(cyc)=LoadImage("Data/Slot0"+cyc+"/Preview.bmp")
   If slotPreview(cyc)>0 Then MaskImage slotPreview(cyc),255,0,255
  Next
  gamCompleted=ReadInt(file)
 CloseFile(file)
End Function

;------------------------------------------------------------------------
;///////////////////////////// PROGRESS /////////////////////////////////
;------------------------------------------------------------------------

;SAVE PROGRESS
Function SaveProgress(directory)
 If directory<0 Then file=WriteFile("Data/Backup/Progress.dat")
 If directory=>0 Then file=WriteFile("Data/Slot0"+directory+"/Progress.dat")
  ;status
  WriteInt file,gamLocation
  WriteInt file,gamClock
  WriteInt file,gamDate
  For count=1 To 6
   WriteInt file,gamPrison(count)
  Next
  For area=1 To 32
   WriteInt file,areaWarrant(area)
  Next
  For count=1 To 20
   WriteInt file,powerLearned(count)
  Next
  ;storylines
  WriteInt file,gamStory
  WriteInt file,gamStoryDelay
  WriteInt file,promoDelay
  For count=1 To 200
   WriteInt file,promoUsed(count)
   WriteInt file,promoBlock(count)
  Next
  WriteInt file,gamSamaritanSwitch
  ;atmosphere
  WriteInt file,camX#
  WriteInt file,camY#
  WriteInt file,camZ#
  WriteInt file,camA#
  WriteInt file,ambR#
  WriteInt file,ambG#
  WriteInt file,ambB#
  WriteInt file,lightR#
  WriteInt file,lightG#
  WriteInt file,lightB#
  WriteInt file,atmosR#
  WriteInt file,atmosG#
  WriteInt file,atmosB#
  WriteInt file,skyR#
  WriteInt file,skyG#
  WriteInt file,skyB#
  WriteInt file,wWaterLevel#
  ;items 
  For cyc=1 To weapStock
   WriteInt file,stockLocation(cyc)
   WriteInt file,stockHidden(cyc)
   WriteInt file,stockType(cyc)
   WriteInt file,stockX#(cyc)
   WriteInt file,stockY#(cyc)
   WriteInt file,stockZ#(cyc)
   WriteInt file,stockA#(cyc)
   WriteInt file,stockCarrier(cyc)
   WriteInt file,stockScar(cyc)
  Next
  ;buffer
  For count=1 To 1000
   WriteInt file,0
  Next
 CloseFile(file)
End Function

;LOAD PROGRESS
Function LoadProgress(directory)
 If directory<0 Then file=ReadFile("Data/Backup/Progress.dat")
 If directory=>0 Then file=ReadFile("Data/Slot0"+directory+"/Progress.dat")
  ;status
  gamLocation=ReadInt(file)
  gamClock=ReadInt(file)
  gamDate=ReadInt(file)
  For count=1 To 6
   gamPrison(count)=ReadInt(file)
  Next
  For area=1 To 32
   areaWarrant(area)=ReadInt(file)
  Next
  For count=1 To 20
   powerLearned(count)=ReadInt(file)
  Next
  ;storylines
  gamStory=ReadInt(file)
  gamStoryDelay=ReadInt(file)
  promoDelay=ReadInt(file)
  For count=1 To 200
   promoUsed(count)=ReadInt(file)
   promoBlock(count)=ReadInt(file)
  Next
  gamSamaritanSwitch=ReadInt(file)
  ;atmosphere
  camX#=ReadInt(file)
  camY#=ReadInt(file)
  camZ#=ReadInt(file)
  camA#=ReadInt(file)
  ambR#=ReadInt(file)
  ambG#=ReadInt(file)
  ambB#=ReadInt(file)
  lightR#=ReadInt(file)
  lightG#=ReadInt(file)
  lightB#=ReadInt(file)
  atmosR#=ReadInt(file)
  atmosG#=ReadInt(file)
  atmosB#=ReadInt(file)
  skyR#=ReadInt(file)
  skyG#=ReadInt(file)
  skyB#=ReadInt(file)
  wWaterLevel#=ReadInt(file)
  ;items 
  For cyc=1 To weapStock
   stockLocation(cyc)=ReadInt(file)
   stockHidden(cyc)=ReadInt(file)
   stockType(cyc)=ReadInt(file)
   stockX#(cyc)=ReadInt(file)
   stockY#(cyc)=ReadInt(file)
   stockZ#(cyc)=ReadInt(file)
   stockA#(cyc)=ReadInt(file)
   stockCarrier(cyc)=ReadInt(file)
   stockScar(cyc)=ReadInt(file)
  Next
 CloseFile(file)
End Function

;------------------------------------------------------------------------
;//////////////////////////// CHARACTERS ////////////////////////////////
;------------------------------------------------------------------------

;SAVE ALL CHARACTERS
Function SaveChars(directory)
 For char=1 To no_chars
  SaveChar(char,directory)
 Next
End Function

;SAVE INDIVIDUAL CHARACTER
Function SaveChar(char,directory)
  CheckLimits(char)
  If directory<0 Then file=WriteFile("Data/Backup/Character"+Dig$(char,100)+".dat") 
  If directory=>0 Then file=WriteFile("Data/Slot0"+directory+"/Character"+Dig$(char,100)+".dat")
   ;profile
   WriteString file,charName$(char)
   WriteInt file,charHome(char)
   WriteInt file,charRole(char)
   WriteInt file,charAge(char)
   WriteInt file,charHeight(char) 
   WriteInt file,charModel(char)
   WriteInt file,charDemeanour(char)
   WriteInt file,charStrength(char)
   WriteInt file,charAgility(char)
   ;appearance
   WriteInt file,charHatStyle(char)
   WriteInt file,charUpperTurban(char)
   WriteInt file,charLowerTurban(char)
   WriteInt file,charHairStyle(char)
   WriteInt file,charHair(char)
   WriteInt file,charFace(char)
   WriteInt file,charEyes(char)
   WriteInt file,charUpperCostume(char)
   WriteInt file,charLowerCostume(char)
   WriteInt file,charUpperRobe(char)
   WriteInt file,charLowerRobe(char)
   WriteInt file,charTopless(char)
   ;location
   WriteInt file,charLocation(char)
   WriteInt file,charX#(char)
   WriteInt file,charY#(char)
   WriteInt file,charZ#(char)
   WriteInt file,charA#(char)
   WriteInt file,charAnim(char)
   WriteInt file,charHolding(char)
   WriteInt file,charCrucified(char)
   ;status
   WriteInt file,charHealth(char)
   WriteInt file,charMind(char)
   WriteInt file,charSoul(char)
   WriteInt file,charPower(char)
   WriteInt file,charPowerTim(char)
   WriteInt file,charVisibility#(char)
   WriteInt file,charHP(char)
   WriteInt file,charDizzyTim(char)
   WriteInt file,charBlindTim(char)
   For limb=0 To 5
    WriteInt file,charInjured(char,limb)
   Next
   For limb=1 To 50
    WriteInt file,charScar(char,limb)
   Next
   ;relationships
   WriteInt file,charPromo(char)
   WriteInt file,charPromoVariable(char)
   For v=1 To optCharLim
    WriteInt file,charRelationship(char,v)
    WriteInt file,charAngerTim(char,v)
   Next
   WriteInt file,charSpouse(char)
   WriteInt file,charPregnant(char)
   WriteInt file,charFather(char)
   WriteInt file,charMother(char)
   WriteInt file,charOffspring(char)
   ;buffer
   For count=1 To 1000
    WriteInt file,0
   Next
  CloseFile(file)
End Function

;LOAD ALL CHARACTERS
Function LoadChars(directory)
 For char=1 To no_chars
  LoadChar(char,directory)
 Next 
End Function

;LOAD INDIVIDUAL CHARACTER
Function LoadChar(char,directory)
  If directory<0 Then file=ReadFile("Data/Backup/Character"+Dig$(char,100)+".dat") 
  If directory=>0 Then file=ReadFile("Data/Slot0"+directory+"/Character"+Dig$(char,100)+".dat")
   ;profile
   charName$(char)=ReadString(file)
   charHome(char)=ReadInt(file)
   charRole(char)=ReadInt(file)
   charAge(char)=ReadInt(file)
   charHeight(char)=ReadInt(file) 
   charModel(char)=ReadInt(file)
   charDemeanour(char)=ReadInt(file)
   charStrength(char)=ReadInt(file)
   charAgility(char)=ReadInt(file)
   ;appearance
   charHatStyle(char)=ReadInt(file)
   charUpperTurban(char)=ReadInt(file)
   charLowerTurban(char)=ReadInt(file)
   charHairStyle(char)=ReadInt(file)
   charHair(char)=ReadInt(file)
   charFace(char)=ReadInt(file)
   charEyes(char)=ReadInt(file)
   charUpperCostume(char)=ReadInt(file)
   charLowerCostume(char)=ReadInt(file)
   charUpperRobe(char)=ReadInt(file)
   charLowerRobe(char)=ReadInt(file)
   charTopless(char)=ReadInt(file)
   ;location
   charLocation(char)=ReadInt(file)
   charX#(char)=ReadInt(file)
   charY#(char)=ReadInt(file)
   charZ#(char)=ReadInt(file)
   charA#(char)=ReadInt(file)
   charAnim(char)=ReadInt(file)
   charHolding(char)=ReadInt(file)
   charCrucified(char)=ReadInt(file)
   ;status
   charHealth(char)=ReadInt(file)
   charMind(char)=ReadInt(file)
   charSoul(char)=ReadInt(file)
   charPower(char)=ReadInt(file)
   charPowerTim(char)=ReadInt(file)
   charVisibility#(char)=ReadInt(file)
   charHP(char)=ReadInt(file)
   charDizzyTim(char)=ReadInt(file)
   charBlindTim(char)=ReadInt(file)
   For limb=0 To 5
    charInjured(char,limb)=ReadInt(file)
   Next
   For limb=1 To 50
    charScar(char,limb)=ReadInt(file)
   Next
   ;relationships
   charPromo(char)=ReadInt(file)
   charPromoVariable(char)=ReadInt(file)
   For v=1 To no_chars
    charRelationship(char,v)=ReadInt(file)
    charAngerTim(char,v)=ReadInt(file)
   Next
   charSpouse(char)=ReadInt(file)
   charPregnant(char)=ReadInt(file)
   charFather(char)=ReadInt(file)
   charMother(char)=ReadInt(file)
   charOffspring(char)=ReadInt(file)
  CloseFile(file)
  ;check received data
  CheckLimits(char)
End Function

;-----------------------------------------------------------------
;////////////////////// RELATED FUNCTIONS ////////////////////////
;-----------------------------------------------------------------

;CHECK WHETHER SLOT IS RE-USABLE
Function SlotUsable(checkSlot)
 value=1
 ;negate if files are missing
 If FileType(CurrentDir$()+"Data/Slot0"+checkSlot+"/Progress.dat")=0 Then value=0
 If value=1
  For char=1 To no_chars
   If FileType(CurrentDir$()+"Data/Slot0"+checkSlot+"/Character"+Dig$(char,100)+".dat")=0 Then value=0
  Next
 EndIf
 Return value
End Function

;SWITCH SLOT
Function SwitchSlot(newSlot)
 If slot<>newSlot 
  ;save current
  SaveProgress(slot)
  SaveChars(slot)
  ;load new
  slot=newSlot
  LoadProgress(slot)
  LoadChars(slot)
 EndIf
End Function

;RESET INCARNATION
Function ResetIncarnation()
 ;storylines
 gamStory=1 : gamTrial=0
 gamStoryDelay=0 : promoDelay=0
 For count=1 To 200
  promoUsed(count)=0
  promoBlock(count)=0
 Next
 gamSamaritanSwitch=0
 ;status
 For area=1 To 32
  areaWarrant(area)=0
 Next
 For count=1 To 20
  powerLearned(count)=0
 Next
 gamDate=0
 ;atmosphere
 If gamInherit=0
  gamClock=0;Rnd(0,20000)
  camX#=0 : camY#=100 : camZ#=0 : camA#=0
  ambR#=0 : ambG#=0 : ambB#=0
  lightR#=0 : lightG#=0 : lightB#=0
  atmosR#=0 : atmosG#=0 : atmosB#=0
  skyR#=0 : skyG#=0 : skyB#=0
  wWaterLevel#=0
  For count=1 To 6
   gamPrison(count)=0
  Next
 EndIf
 ;weapon stock
 If gamInherit=0
  For cyc=1 To weapStock
   GenerateItem(cyc,0)
  Next
 EndIf
 ;characterization
 If gamInherit=0
  For char=1 To no_chars
   If optRandomize>0 Then GenerateCharacter(char,0,0)
   MoveToLocation(char,charHome(char))
  Next 
 EndIf
 GenerateCharacter(charStar,0,0)
 charStrength(charStar)=75
 charAgility(charStar)=75
 charHealth(charStar)=1000
 charMind(charStar)=1000
 charSoul(charStar)=0 
 For char=1 To no_chars
  ChangeRelationship(char,charStar,0)
  ;starting ailments
  If char<>charStar And DeathViable(char) And gamInherit=0
   randy=Rnd(0,100)
   If randy=0 Then ImprisonCharacter(char,Rnd(1,6))
   If randy=1 Then CrucifyCharacter(char,Rnd(1,5))
   If randy=3 Then charLocation(char)=0
   randy=Rnd(0,100)
   If randy=0 Then charInjured(char,Rnd(0,5))=100000 : MessUpCharacter(char,1)
   If randy=1
    Repeat
     limb=Rnd(1,50)
    Until limbSource(limb)>0
    charScar(char,limb)=5
   EndIf
   If randy=2 Then MessUpCharacter(char,1)
   If randy=3 And charCrucified(char)=0 Then charAnim(char)=Rnd(162,163) : charHealth(char)=0
   If randy=4 Then charDizzyTim(char)=Rnd(1000,10000)
   If randy=5 Then charBlindTim(char)=Rnd(1000,10000)
  EndIf
  ;assign weapons
  If char<>charStar And char<>charJesus And charCrucified(char)=0 And gamInherit=0 
   If charRole(char)=1
    randy=Rnd(0,2)
    If randy=0 Then AssignWeapon(char,Rnd(7,20))
    If randy=1 Then AssignWeapon(char,Rnd(17,19))
   Else
    randy=Rnd(0,20)
    If randy=<1 Then AssignWeapon(char,Rnd(1,21))
   EndIf
  EndIf
 Next
End Function

;CHECK CHARACTER LIMITS
Function CheckLimits(char)
 ;profile
 If charHome(char)<1 Then charHome(char)=32
 If charHome(char)>32 Then charHome(char)=1
 If charRole(char)<0 Then charRole(char)=1
 If charRole(char)>1 Then charRole(char)=0
 If charAge(char)<5 Then charAge(char)=5
 If charAge(char)>70 Then charAge(char)=70
 If charHeight(char)<0 Then charHeight(char)=0
 If charHeight(char)>120 Then charHeight(char)=120
 ;ageLimit=(charAge(char)-5)*4
 ;If charAge(char)<18 And charHeight(char)>ageLimit Then charHeight(char)=ageLimit
 If charModel(char)<0 Then charModel(char)=no_models
 If charModel(char)>no_models Then charModel(char)=0
 If charDemeanour(char)<1 Then charDemeanour(char)=3
 If charDemeanour(char)>3 Then charDemeanour(char)=1
 If charStrength(char)<60 Then charStrength(char)=60
 If charStrength(char)>100 Then charStrength(char)=100
 If charAgility(char)<60 Then charAgility(char)=60
 If charAgility(char)>100 Then charAgility(char)=100
 ;appearance
 If charHatStyle(char)<0 Then charHatStyle(char)=no_hatstyles
 If charHatStyle(char)>no_hatstyles Then charHatStyle(char)=0
 If charUpperTurban(char)<1 Then charUpperTurban(char)=no_turbans
 If charUpperTurban(char)>no_turbans Then charUpperTurban(char)=1
 If charLowerTurban(char)<1 Then charLowerTurban(char)=no_turbans
 If charLowerTurban(char)>no_turbans Then charLowerTurban(char)=1
 If charHairStyle(char)<0 Then charHairStyle(char)=no_hairstyles
 If charHairStyle(char)>no_hairstyles Then charHairStyle(char)=0
 If charHair(char)<1 Then charHair(char)=no_hairs
 If charHair(char)>no_hairs Then charHair(char)=1
 If charFace(char)<1 Then charFace(char)=no_faces
 If charFace(char)>no_faces Then charFace(char)=1
 If charEyes(char)<1 Then charEyes(char)=no_eyes
 If charEyes(char)>no_eyes Then charEyes(char)=1
 If charUpperCostume(char)<1 Then charUpperCostume(char)=no_costumes
 If charUpperCostume(char)>no_costumes Then charUpperCostume(char)=1
 If charLowerCostume(char)<1 Then charLowerCostume(char)=no_costumes
 If charLowerCostume(char)>no_costumes Then charLowerCostume(char)=1
 If charUpperRobe(char)<0 Then charUpperRobe(char)=no_robes
 If charUpperRobe(char)>no_robes Then charUpperRobe(char)=0
 If charLowerRobe(char)<0 Then charLowerRobe(char)=no_robes
 If charLowerRobe(char)>no_robes Then charLowerRobe(char)=0
 If charTopless(char)<0 Then charTopless(char)=1
 If charTopless(char)>1 Then charTopless(char)=0 
End Function

;COPY CHARACTER DATA
Function CopyChar(source,target)
 ;profile
 charName$(target)=charName$(source)
 charHome(target)=charHome(source)
 charRole(target)=charRole(source)
 charAge(target)=charAge(source)
 charHeight(target)=charHeight(source)
 charModel(target)=charModel(source)
 charDemeanour(target)=charDemeanour(source)
 charStrength(target)=charStrength(source)
 charAgility(target)=charAgility(source)
 ;appearance
 charHatStyle(target)=charHatStyle(source)
 charUpperTurban(target)=charUpperTurban(source)
 charLowerTurban(target)=charLowerTurban(source)
 charHairStyle(target)=charHairStyle(source)
 charHair(target)=charHair(source)
 charFace(target)=charFace(source)
 charEyes(target)=charEyes(source)
 charUpperCostume(target)=charUpperCostume(source)
 charLowerCostume(target)=charLowerCostume(source)
 charUpperRobe(target)=charUpperRobe(source)
 charLowerRobe(target)=charLowerRobe(source)
 charTopless(target)=charTopless(source)
End Function

;GENERATE CHARACTER
Function GenerateCharacter(char,father,mother)
 ;profile
 randy=Rnd(0,1)
 If randy=0 Then charModel(char)=2 Else charModel(char)=Rnd(1,no_models) 
 randy=Rnd(0,12)
 If char=charMary Or char=charMartha Then randy=Rnd(0,2)
 If randy=<1 Then charModel(char)=0
 charName$(char)=GenerateName$(char)
 randy=Rnd(0,1)
 If randy=0 Then charAge(char)=Rnd(20,40) Else charAge(char)=Rnd(5,70)
 randy=Rnd(0,30)
 If randy=<1 Then charAge(char)=Rnd(5,17)
 If char=charStar Or char=charJesus Or char=charMary Or char=charBaptist Or char=charFalseProphet Or char=charPilate Or char=charGuard Or char=charCenturion Or char=charLazarus
  charAge(char)=Rnd(30,50)
 EndIf
 If father>0 Or mother>0 Or char=charChild Then charAge(char)=Rnd(5,12)
 randy=Rnd(0,2)
 If randy=<1 Then charHeight(char)=Rnd(55,65) Else charHeight(char)=Rnd(50,70) 
 If GetGender(char)=1 Then charHeight(char)=charHeight(char)-5
 If charAge(char)<18 Then charHeight(char)=(charAge(char)-5)*4
 randy=Rnd(0,5)
 If randy=<1 And charModel(char)>0 And charAge(char)=>18 Then charRole(char)=1 Else charRole(char)=0
 If char=charPilate Or char=charGuard Or char=charCenturion Then charRole(char)=1
 If char=charStar Or char=charJesus Or char=charMary Or char=charBaptist Or char=charFalseProphet Then charRole(char)=0
 If FindDisciple(char)>0 Then charRole(char)=0
 charDemeanour(char)=Rnd(1,3)
 ;facial features
 Repeat
  charFace(char)=Rnd(1,no_faces)
  randy=Rnd(0,2)
  If randy=0 And charRole(char)=0 Then charFace(char)=Rnd(32,56)
  If randy=0 And charRole(char)=1 Then charFace(char)=Rnd(1,31)
 Until GetRace(char)=GetRace(mother) Or GetRace(char)=GetRace(father) Or (mother=0 And father=0)
 If father>0 Then charFace(char)=charFace(father)
 If GetGender(char)=1
  If GetRace(char)=1 Then charFace(char)=Rnd(1,4)
  If GetRace(char)=2 Then charFace(char)=Rnd(32,35)
  If GetRace(char)=3 Then charFace(char)=Rnd(57,60)
 Else
  If charFace(char)=>1 And charFace(char)=<3 Then charFace(char)=Rnd(4,31)
  If charFace(char)=>32 And charFace(char)=<34 Then charFace(char)=Rnd(35,56)
  If charFace(char)=>57 And charFace(char)=<59 Then charFace(char)=Rnd(60,78)
 EndIf
 If charAge(char)<18
  If charFace(char)=>11 And charFace(char)=<31 Then charFace(char)=Rnd(2,10)
  If charFace(char)=>41 And charFace(char)=<56 Then charFace(char)=Rnd(35,40)
  If charFace(char)=>66 And charFace(char)=<78 Then charFace(char)=Rnd(60,65)
 EndIf
 randy=Rnd(0,2)
 If randy=<1 Then charEyes(char)=Rnd(1,4) Else charEyes(char)=Rnd(1,no_eyes)
 If randy=<1 And GetRace(char)=3 Then charEyes(char)=Rnd(1,2)
 randy=Rnd(0,1)
 If randy=0 And charAge(char)=<12 Then charEyes(char)=1
 ;hairstyle
 If GetGender(char)=1
  charHairStyle(char)=Rnd(0,no_hairstyles)
  randy=Rnd(0,1)
  If randy=0 Then charHairStyle(char)=Rnd(22,no_hairstyles)
  If charHairStyle(char)=<7 Then charHairStyle(char)=15
  If charHairStyle(char)=22 Then charHairStyle(char)=30 
  If charHairStyle(char)=34 Then charHairStyle(char)=42
 Else
  charHairStyle(char)=Rnd(0,no_hairstyles)
  randy=Rnd(0,1)
  If randy=0 Or charRole(char)=1 Then charHairStyle(char)=Rnd(0,21)
 EndIf
 randy=Rnd(0,1)
 If randy=0 And char=charJesus And GetGender(char)=0
  If GetRace(char)=1 Then charFace(char)=Rnd(15,31)
  If GetRace(char)=2 Then charFace(char)=Rnd(42,56)
  If GetRace(char)=3 Then charFace(char)=Rnd(66,78)
  charHairStyle(char)=Rnd(34,45)
  If charHairStyle(char)=44 Or charHairStyle(char)=45 Then charHairStyle(char)=15
 EndIf
 If charAge(char)<18
  If charHairStyle(char)=>0 And charHairStyle(char)=<2 Then charHairStyle(char)=Rnd(3,4)
  If charHairStyle(char)=>5 And charHairStyle(char)=<6 Then charHairStyle(char)=Rnd(7,21)
  If charHairStyle(char)=22 Then charHairStyle(char)=Rnd(23,33)
  If charHairStyle(char)=34 Then charHairStyle(char)=Rnd(35,45)
 EndIf
 charHair(char)=Rnd(1,no_hairs)
 randy=Rnd(0,2)
 If randy=<1 And charHair(char)=>7 Then charHair(char)=Rnd(1,6)
 If GetRace(char)=2
  If (charHair(char)=>5 And charHair(char)=<9) Or charHair(char)=12 Then charHair(char)=Rnd(1,4)
 EndIf
 If GetRace(char)=3
  If (charHair(char)=>3 And charHair(char)=<9) Or charHair(char)=12 Then charHair(char)=Rnd(1,2)
 EndIf
 If charFace(char)=21 Then charHair(char)=5
 If charFace(char)=30 Or charFace(char)=31 Then charHair(char)=9
 If charFace(char)=56 Or charFace(char)=78 Then charHair(char)=Rnd(10,11) 
 ;costume
 randy=Rnd(0,6)
 If randy=<1 Then charUpperCostume(char)=Rnd(6,8) Else charUpperCostume(char)=Rnd(5,no_costumes)
 If charRole(char)=1 Then charUpperCostume(char)=Rnd(3,4)
 randy=Rnd(0,20)
 If randy=<1 And charRole(char)=0 Then charUpperCostume(char)=1+GetGender(char)
 If charRole(char)=1 Then charUpperRobe(char)=0 Else charUpperRobe(char)=Rnd(-2,no_robes)
 If charUpperRobe(char)<0 Then charUpperRobe(char)=0
 randy=Rnd(0,2)
 If randy=0
  If charUpperCostume(char)=>5 And charUpperCostume(char)=<14 Then charUpperRobe(char)=charUpperCostume(char)-4 
  If charUpperCostume(char)=>15 And charUpperCostume(char)=<16 Then charUpperRobe(char)=11
  If charUpperCostume(char)=>17 And charUpperCostume(char)=<18 Then charUpperRobe(char)=12
 EndIf
 If charUpperRobe(char)=1 And charUpperCostume(char)>5 Then charUpperCostume(char)=5
 If charUpperCostume(char)=5 And charUpperRobe(char)>0 Then charUpperRobe(char)=1
 If char=charLeper Then charUpperCostume(char)=1+GetGender(char) : charUpperRobe(char)=0
 If char=charBaptist Then charUpperCostume(char)=1+GetGender(char) : charUpperRobe(char)=4
 If char=charPilate Then charUpperCostume(char)=4 : charUpperRobe(char)=9
 charLowerCostume(char)=charUpperCostume(char)
 charLowerRobe(char)=charUpperRobe(char) 
 randy=Rnd(0,20)
 If randy=<1 And charRole(char)=0 And GetGender(char)=0 Then charTopless(char)=1 Else charTopless(char)=0
 ;headwear
 If charRole(char)=1 Then charHatStyle(char)=Rnd(-4,4) Else charHatStyle(char)=Rnd(-10,6)
 charLowerTurban(char)=Rnd(1,no_turbans)
 randy=Rnd(0,1)
 If randy=0 
  charLowerTurban(char)=charUpperRobe(char)-1
  If charLowerTurban(char)<1 Then charLowerTurban(char)=1
 EndIf
 charUpperTurban(char)=Rnd(1,no_turbans)
 randy=Rnd(0,2)
 If randy=0
  If charUpperCostume(char)=5 Then charUpperTurban(char)=1
  If charUpperCostume(char)=>6 And charUpperCostume(char)=<14 Then charUpperTurban(char)=charUpperCostume(char)-5 
  If charUpperCostume(char)=>15 And charUpperCostume(char)=<16 Then charUpperTurban(char)=10
  If charUpperCostume(char)=>17 And charUpperCostume(char)=<18 Then charUpperTurban(char)=11
 EndIf
 If randy=1 Then charUpperTurban(char)=charLowerTurban(char)
 If charHatStyle(char)<0 Then charHatStyle(char)=0
 If charHatStyle(char)>4 Then charHatStyle(char)=4
 If charHatStyle(char)>0 And charRole(char)=1 Then charHatStyle(char)=5
 If charHatStyle(char)=4 And charUpperCostume(char)=>3 And charUpperCostume(char)=<4 Then charHatStyle(char)=5
 If charHatStyle(char)=5 And charUpperCostume(char)=>5 Then charHatStyle(char)=4
 If charHatStyle(char)=4 Or charHatStyle(char)=5
  If charUpperCostume(char)=<2 Or charTopless(char) Then charHatStyle(char)=0
 EndIf 
 ;attributes
 charHealth(char)=Rnd(500,1000) : charSoul(char)=Rnd(-1000,1000)
 charMind(char)=Rnd(500,1000) : charOldMind(char)=charMind(char)
 charStrength(char)=Rnd(70,100) : charAgility(char)=Rnd(70,100)
 charPower(char)=0 : charPowerTim(char)=0
 charVisibility(char)=1.0 : charOvershadow(char)=0
 ;ailments
 For limb=0 To 5
  charInjured(char,limb)=0
 Next
 For limb=1 To 50
  charScar(char,limb)=0
 Next
 charDizzyTim(char)=0 : charBlindTim(char)=0 
 ;relationships
 charSpouse(char)=0 : charPregnant(char)=0 : charOffspring(char)=0
 charFather(char)=father : charMother(char)=mother
 If char=charMary Then charSpouse(char)=charJesus
 If char=charMartha Then charMother(char)=charLazarus
 For v=1 To no_chars
  randy=Rnd(0,2)
  If randy=<1
   ChangeRelationship(char,v,0)
  Else
   ChangeRelationship(char,v,Rnd(-1,1))
  EndIf
  If charRole(char)<>charRole(v) And charRelationship(char,v)>0 Then ChangeRelationship(char,v,0)
 Next
 If charFather(char)>0 Then ChangeRelationship(char,charFather(char),1) : charOffspring(charFather(char))=char
 If charMother(char)>0 Then ChangeRelationship(char,charMother(char),1) : charOffspring(charMother(char))=char
 ;location
 If charHolding(char)>0 Then stockCarrier(charHolding(char))=0 : charHolding(char)=0
 charCrucified(char)=0 : charAnim(char)=0
 charLocation(char)=0
 Repeat
  charHome(char)=Rnd(1,32)
 Until areaInhabitable(charHome(char))>0
 If mother>0 Then charHome(char)=charLocation(mother)
 If char=charJesus Or char=charMary Then charHome(char)=14
 If char=charBaptist Or char=charFalseProphet Then charHome(char)=19
 If char=charPilate Or char=charCenturion Then charHome(char)=30
 If char=charGuard Then charHome(char)=29
 If char=charLazarus Or char=charMartha Then charHome(char)=27
 If char=charJoseph Then charHome(char)=21
 MoveToLocation(char,charHome(char))
 If mother>0 Then charX#(char)=charX#(mother)+Rnd(-50,50) : charY#(char)=charY#(mother)+10 : charZ#(char)=charZ#(mother)+Rnd(-50,50)
End Function

;GENERATE NAME
Function GenerateName$(char)
 ;random names
 If GetGender(char)=1
  name$=textFemaleName$(Rnd(1,60))
 Else
  name$=textMaleName$(Rnd(1,130))
 EndIf
 ;predetermined names
 If char=charJesus Then name$="Jesus"
 If char=charBaptist Then name$="John The Baptist" 
 If char=charMary Then name$="Mary" 
 If char=charPilate Then name$="Pontius Pilate"
 If char=charSatan Then name$="Satan" 
 If char=charCenturion Then name$="Centurion" 
 If char=charMartha Then name$="Martha" 
 If char=charLazarus Then name$="Lazarus"  
 Return name$
End Function