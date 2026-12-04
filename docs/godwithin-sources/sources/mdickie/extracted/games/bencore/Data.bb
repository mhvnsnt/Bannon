;//////////////////////////////////////////////////////////////////////////////
;-------------------------- BOOKING ENCORE: DATA ------------------------------
;//////////////////////////////////////////////////////////////////////////////

;------------------------------------------------------------------------
;///////////////////////////// OPTIONS //////////////////////////////////
;------------------------------------------------------------------------

;SAVE OPTIONS
Function SaveOptions()
 fileout=WriteFile("Data/Options.dat")
  ;preferences
  WriteInt fileout,optLevel
  WriteInt fileout,optHealth
  WriteInt fileout,optSpeed 
  WriteInt fileout,optRef
  WriteInt fileout,optManagers
  WriteInt fileout,optExtras
  WriteInt fileout,optHideElim
  WriteInt fileout,optTagControl
  ;display
  WriteInt fileout,optGameRes
  WriteInt fileout,optMenuRes
  WriteInt fileout,entDisplay
  WriteInt fileout,optMeters
  WriteInt fileout,optTags
  WriteInt fileout,optFX
  WriteInt fileout,optGore
  WriteInt fileout,optLimbs
  WriteInt fileout,optCrowdAnim	
  WriteInt fileout,optVideo
  WriteInt fileout,optGhost
  WriteInt fileout,optAtmos
  ;key layout
  WriteInt fileout,keyAttack
  WriteInt fileout,keyGrab
  WriteInt fileout,keySwitch
  WriteInt fileout,keyRun
  WriteInt fileout,keyPick
  WriteInt fileout,keyTaunt
  ;button layout
  WriteInt fileout,buttAttack
  WriteInt fileout,buttGrab
  WriteInt fileout,buttSwitch
  WriteInt fileout,buttRun
  WriteInt fileout,buttPick
  WriteInt fileout,buttTaunt
 CloseFile(fileout)
End Function

;LOAD OPTIONS
Function LoadOptions()
 filein=ReadFile("Data/Options.dat")
  ;preferences
  optLevel=ReadInt(filein)
  optHealth=ReadInt(filein)
  optSpeed=ReadInt(filein)
  optRef=ReadInt(filein)
  optManagers=ReadInt(filein)
  optExtras=ReadInt(filein)
  optHideElim=ReadInt(filein)
  optTagControl=ReadInt(filein)
  ;display
  optGameRes=ReadInt(filein)
  optMenuRes=ReadInt(filein)
  entDisplay=ReadInt(filein)
  optMeters=ReadInt(filein)
  optTags=ReadInt(filein)
  optFX=ReadInt(filein)
  optGore=ReadInt(filein)
  optLimbs=ReadInt(filein)
  optCrowdAnim=ReadInt(filein)
  optVideo=ReadInt(filein)
  optGhost=ReadInt(filein)
  optAtmos=ReadInt(filein)
  ;key layout
  keyAttack=ReadInt(filein)
  keyGrab=ReadInt(filein)
  keySwitch=ReadInt(filein)
  keyRun=ReadInt(filein)
  keyPick=ReadInt(filein)
  keyTaunt=ReadInt(filein)
  ;button layout
  buttAttack=ReadInt(filein)
  buttGrab=ReadInt(filein)
  buttSwitch=ReadInt(filein)
  buttRun=ReadInt(filein)
  buttPick=ReadInt(filein)
  buttTaunt=ReadInt(filein)
 CloseFile(filein)
End Function

;------------------------------------------------------------------------
;///////////////////////////// PROGRESS /////////////////////////////////
;------------------------------------------------------------------------

;SAVE PROGRESS
Function SaveProgress()
 fileout=WriteFile("Data/Progress.dat")
  For cyc=1 To 3
   ;status
   WriteInt fileout,gamChar(cyc)
   WriteInt fileout,gamFed(cyc)
   WriteInt fileout,gamEarn(cyc)
   WriteInt fileout,gamBuild(cyc) 
   For count=1 To 15
    WriteInt fileout,gamProd(cyc,count) 
   Next
   WriteInt fileout,gamVariable(cyc)
   WriteInt fileout,gamOldVariable(cyc)
   ;schedule
   WriteInt fileout,gamWeek(cyc)
   WriteInt fileout,gamMonth(cyc)
   WriteInt fileout,gamYear(cyc)
   For count=1 To 48
    WriteInt fileout,gamSchedule(cyc,count)
    WriteInt fileout,gamInterProm(cyc,count)
    WriteInt fileout,gamResult(cyc,count)
    WriteInt fileout,gamCourtChar(cyc,count)
    WriteInt fileout,gamCourtTopic(cyc,count)
   Next
   ;missions
   WriteInt fileout,gamMission(cyc)
   WriteInt fileout,gamTarget(cyc)
   WriteInt fileout,gamDeadline(cyc)
   WriteInt fileout,gamComplete(cyc)
   ;ratings
   WriteInt fileout,gamExperience(cyc)
   WriteInt fileout,gamSegments(cyc)
   For count=1 To 10
    WriteInt fileout,gamMatchScore(cyc,count)
    WriteInt fileout,gamMatchHardcore(cyc,count)
    WriteInt fileout,gamMatchRating(cyc,count)
    WriteInt fileout,gamMatchContent(cyc,count)
    WriteInt fileout,gamMatchWinner(cyc,count)
   Next
   ;venue
   WriteInt fileout,gamArenaPreset(cyc)
   WriteInt fileout,gamArenaCrowd(cyc)
   WriteInt fileout,gamArenaAtmos(cyc)
   WriteInt fileout,gamArenaLight(cyc)
   WriteInt fileout,gamArenaRopes(cyc)
   WriteInt fileout,gamArenaApron(cyc)
   WriteInt fileout,gamArenaCanvas(cyc)
   WriteInt fileout,gamArenaMat(cyc)
   WriteInt fileout,gamAttendance(cyc)
  Next
  ;TV ratings
  WriteInt fileout,fedLeader
  WriteInt fileout,fedOldLeader
  For count=1 To 20
   WriteString fileout,showName$(count)
   WriteString fileout,showGenre$(count)
   WriteInt fileout,showPop(count)
   WriteInt fileout,showOldPop(count)
   WriteInt fileout,showRank(count)
   WriteInt fileout,showOldRank(count)
  Next
  ;hall of fame
  For count=1 To 10
   WriteInt fileout,hiChar(count)
   WriteString fileout,hiName$(count)
   WriteInt fileout,hiFed(count)
   WriteInt fileout,hiTalent(count)
   WriteInt fileout,hiBank(count)
   WriteInt fileout,hiExperience(count)
   WriteInt fileout,hiSuccess(count)
   WriteInt fileout,hiTitles(count)
  Next
 CloseFile(fileout)
End Function

;LOAD PROGRESS
Function LoadProgress()
 filein=ReadFile("Data/Progress.dat")
  For cyc=1 To 3
   ;status
   gamChar(cyc)=ReadInt(filein)
   gamFed(cyc)=ReadInt(filein)
   gamEarn(cyc)=ReadInt(filein) 
   gamBuild(cyc)=ReadInt(filein) 
   For count=1 To 15
    gamProd(cyc,count)=ReadInt(filein) 
   Next
   gamVariable(cyc)=ReadInt(filein)
   gamOldVariable(cyc)=ReadInt(filein)
   ;schedule
   gamWeek(cyc)=ReadInt(filein)
   gamMonth(cyc)=ReadInt(filein)
   gamYear(cyc)=ReadInt(filein)
   For count=1 To 48
    gamSchedule(cyc,count)=ReadInt(filein)
    gamInterProm(cyc,count)=ReadInt(filein)
    gamResult(cyc,count)=ReadInt(filein)
    gamCourtChar(cyc,count)=ReadInt(filein)
    gamCourtTopic(cyc,count)=ReadInt(filein)
   Next
   ;missions
   gamMission(cyc)=ReadInt(filein)
   gamTarget(cyc)=ReadInt(filein)
   gamDeadline(cyc)=ReadInt(filein) 
   gamComplete(cyc)=ReadInt(filein) 
   ;ratings
   gamExperience(cyc)=ReadInt(filein)
   gamSegments(cyc)=ReadInt(filein)
   For count=1 To 10
    gamMatchScore(cyc,count)=ReadInt(filein)
    gamMatchHardcore(cyc,count)=ReadInt(filein)
    gamMatchRating(cyc,count)=ReadInt(filein)
    gamMatchContent(cyc,count)=ReadInt(filein)
    gamMatchWinner(cyc,count)=ReadInt(filein)
   Next
   ;venue
   gamArenaPreset(cyc)=ReadInt(filein)
   gamArenaCrowd(cyc)=ReadInt(filein)
   gamArenaAtmos(cyc)=ReadInt(filein)
   gamArenaLight(cyc)=ReadInt(filein)
   gamArenaRopes(cyc)=ReadInt(filein)
   gamArenaApron(cyc)=ReadInt(filein)
   gamArenaCanvas(cyc)=ReadInt(filein)
   gamArenaMat(cyc)=ReadInt(filein)
   gamAttendance(cyc)=ReadInt(filein)
  Next
  ;TV ratings
  fedLeader=ReadInt(filein)
  fedOldLeader=ReadInt(filein)
  For count=1 To 20
   showName$(count)=ReadString(filein)
   showGenre$(count)=ReadString(filein)
   showPop(count)=ReadInt(filein)
   showOldPop(count)=ReadInt(filein)
   showRank(count)=ReadInt(filein)
   showOldRank(count)=ReadInt(filein)
  Next
  ;hall of fame
  For count=1 To 10
   hiChar(count)=ReadInt(filein)
   hiName$(count)=ReadString(filein)
   hiFed(count)=ReadInt(filein)
   hiTalent(count)=ReadInt(filein)
   hiBank(count)=ReadInt(filein)
   hiExperience(count)=ReadInt(filein)
   hiSuccess(count)=ReadInt(filein)
   hiTitles(count)=ReadInt(filein)
  Next
 CloseFile(filein)
End Function

;------------------------------------------------------------------------
;////////////////////////////// WORLD ///////////////////////////////////
;------------------------------------------------------------------------

;SAVE WORLD
Function SaveWorld()
 fileout=WriteFile("Data/World.dat")
  WriteInt fileout,no_chars
  For cyc=1 To 9
   WriteString fileout,fedName$(cyc)
   WriteString fileout,fedShortName$(cyc)
   WriteInt fileout,fedBank(cyc)
   WriteInt fileout,fedPop(cyc)
   WriteInt fileout,fedRep(cyc)
   WriteInt fileout,fedOldPop(cyc)
   WriteInt fileout,fedOldRep(cyc) 
   WriteInt fileout,fedSize(cyc)
   For count=1 To 50
    WriteInt fileout,fedRoster(cyc,count)
   Next
   WriteInt fileout,fedBooker(cyc)
   WriteInt fileout,fedChampWorld(cyc)
   WriteInt fileout,fedChampInter(cyc)
   For count=1 To 2
    WriteInt fileout,fedChampTag(cyc,count)
   Next
   For count=1 To 10
    WriteInt fileout,fedHistCount(cyc,count)
    WriteInt fileout,fedHistChar(cyc,count)
    WriteInt fileout,fedHistMonth(cyc,count)
    WriteInt fileout,fedHistYear(cyc,count)
   Next
   WriteInt fileout,fedLocked(cyc)
  Next
 CloseFile(fileout)
End Function

;LOAD WORLD
Function LoadWorld()
 If screen=14 Then filer$="Data/Default/" Else filer$="Data/"
 filein=ReadFile(filer$+"World.dat")
  no_chars=ReadInt(filein)
  For cyc=1 To 9
   fedName$(cyc)=ReadString(filein)
   fedShortName$(cyc)=ReadString(filein)
   fedBank(cyc)=ReadInt(filein)
   fedPop(cyc)=ReadInt(filein)
   fedRep(cyc)=ReadInt(filein)
   fedOldPop(cyc)=ReadInt(filein)
   fedOldRep(cyc)=ReadInt(filein)
   fedSize(cyc)=ReadInt(filein)
   For count=1 To 50
    fedRoster(cyc,count)=ReadInt(filein)
   Next
   fedBooker(cyc)=ReadInt(filein)
   fedChampWorld(cyc)=ReadInt(filein)
   fedChampInter(cyc)=ReadInt(filein)
   For count=1 To 2
    fedChampTag(cyc,count)=ReadInt(filein)
   Next
   For count=1 To 10
    fedHistCount(cyc,count)=ReadInt(filein)
    fedHistChar(cyc,count)=ReadInt(filein)
    fedHistMonth(cyc,count)=ReadInt(filein)
    fedHistYear(cyc,count)=ReadInt(filein)
   Next
   If screen<>14 Then fedLocked(cyc)=ReadInt(filein)
   If screen=14 Then void=ReadInt(filein)
  Next
 CloseFile(filein)
End Function

;------------------------------------------------------------------------
;//////////////////////////// CHARACTERS ////////////////////////////////
;------------------------------------------------------------------------

;LOAD PHOTOS
Function LoadPhotos()
 Loader("Please Wait","Loading Portraits")
 For loader=0 To no_chars
  charPhoto(loader)=LoadImage("Data/Portraits/Photo"+Dig$(loader,100)+".bmp")
  MaskImage charPhoto(loader),25,5,5 
 Next 
End Function

;SAVE CHARACTERS
Function SaveChars()
 For cyc=1 To no_chars
  CheckLimits(cyc)
  fileout=WriteFile("Data/Character"+Dig$(cyc,100)+".dat")
   ;profile
   WriteString fileout,charName$(cyc)
   WriteInt fileout,charAge(cyc)
   WriteInt fileout,charHeight(cyc)
   WriteInt fileout,charPop(cyc)
   WriteInt fileout,charStr(cyc)
   WriteInt fileout,charSkl(cyc)
   WriteInt fileout,charAgl(cyc)
   WriteInt fileout,charStam(cyc)
   WriteInt fileout,charTough(cyc)
   WriteInt fileout,charAtt(cyc)
   WriteInt fileout,charHap(cyc)
   WriteInt fileout,charHeel(cyc)
   WriteInt fileout,charEyes(cyc)
   WriteInt fileout,charFriend(cyc)
   WriteInt fileout,charEnemy(cyc)
   WriteInt fileout,charRealFriend(cyc)
   WriteInt fileout,charRealEnemy(cyc)
   WriteInt fileout,charManager(cyc)
   WriteInt fileout,charTheme(cyc)
   WriteInt fileout,charThemePitch(cyc)
   WriteInt fileout,charLight(cyc)
   WriteInt fileout,charWeapon(cyc)
   ;costumes
   For coz=1 To 3
    WriteInt fileout,charModel(cyc,coz)
    WriteInt fileout,charHairStyle(cyc,coz)
    WriteInt fileout,charHat(cyc,coz)
    WriteInt fileout,charSpecs(cyc,coz)
    WriteInt fileout,charHair(cyc,coz)
    WriteInt fileout,charFace(cyc,coz)
    WriteInt fileout,charBody(cyc,coz)
    WriteInt fileout,charLeftArm(cyc,coz)
    WriteInt fileout,charRightArm(cyc,coz)
    WriteInt fileout,charLegs(cyc,coz)
    For col=1 To 3
     WriteInt fileout,charHatCol(cyc,col,coz)
     WriteInt fileout,charSpecsCol(cyc,col,coz)
     WriteInt fileout,charHairCol(cyc,col,coz)
     WriteInt fileout,charFaceCol(cyc,col,coz)
     WriteInt fileout,charBodyCol(cyc,col,coz)
     WriteInt fileout,charLeftArmCol(cyc,col,coz)
     WriteInt fileout,charRightArmCol(cyc,col,coz)
     WriteInt fileout,charLegsCol(cyc,col,coz)
    Next
   Next
   ;limb status
   For limb=1 To 40
    WriteInt fileout,charLimb(cyc,limb)
   Next
   ;move set
   For count=1 To 5
    WriteInt fileout,charAttack(cyc,count)
    WriteInt fileout,charCrush(cyc,count)
   Next
   For count=1 To 2
    WriteInt fileout,charStance(cyc,count)
    WriteInt fileout,charTaunt(cyc,count)
   Next
   For count=1 To 6
    WriteInt fileout,charGroundMove(cyc,count)
   Next
   For count=1 To 15
    WriteInt fileout,charMove(cyc,count)
   Next
   ;status
   WriteInt fileout,charFed(cyc)
   WriteInt fileout,charHealth(cyc)
   WriteInt fileout,charInjured(cyc)
   WriteInt fileout,charVacant(cyc)
   WriteInt fileout,charTrainCourse(cyc)
   WriteInt fileout,charTrainLevel(cyc)
   WriteInt fileout,charSalary(cyc)
   WriteInt fileout,charContract(cyc)
   WriteInt fileout,charVariable(cyc)
   WriteInt fileout,charOldVariable(cyc)
   WriteInt fileout,charWorked(cyc)
   WriteInt fileout,charArrived(cyc)
   WriteInt fileout,charWorth(cyc)
   WriteInt fileout,charNegotiated(cyc)
   ;old values
   WriteInt fileout,charOldPop(cyc)
   WriteInt fileout,charOldStr(cyc)
   WriteInt fileout,charOldSkl(cyc)
   WriteInt fileout,charOldAgl(cyc)
   WriteInt fileout,charOldStam(cyc)
   WriteInt fileout,charOldTough(cyc)
   WriteInt fileout,charOldAtt(cyc)
   WriteInt fileout,charOldHap(cyc)
  CloseFile(fileout)
 Next
End Function

;LOAD CHARACTERS
Function LoadChars()
 For loader=1 To no_chars
  If screen=14 Then filer$="Data/Default/" Else filer$="Data/"
  filein=ReadFile(filer$+"Character"+Dig$(loader,100)+".dat")
   ;profile
   charName$(loader)=ReadString(filein)
   charAge(loader)=ReadInt(filein) 
   charHeight(loader)=ReadInt(filein) 
   charPop(loader)=ReadInt(filein) 
   charStr(loader)=ReadInt(filein) 
   charSkl(loader)=ReadInt(filein) 
   charAgl(loader)=ReadInt(filein) 
   charStam(loader)=ReadInt(filein) 
   charTough(loader)=ReadInt(filein) 
   charAtt(loader)=ReadInt(filein) 
   charHap(loader)=ReadInt(filein) 
   charHeel(loader)=ReadInt(filein) 
   charEyes(loader)=ReadInt(filein) 
   charFriend(loader)=ReadInt(filein) 
   charEnemy(loader)=ReadInt(filein) 
   charRealFriend(loader)=ReadInt(filein) 
   charRealEnemy(loader)=ReadInt(filein) 
   charManager(loader)=ReadInt(filein) 
   charTheme(loader)=ReadInt(filein) 
   charThemePitch(loader)=ReadInt(filein) 
   charLight(loader)=ReadInt(filein) 
   charWeapon(loader)=ReadInt(filein) 
   ;costumes
   For coz=1 To 3
    charModel(loader,coz)=ReadInt(filein) 
    charHairStyle(loader,coz)=ReadInt(filein) 
    charHat(loader,coz)=ReadInt(filein) 
    charSpecs(loader,coz)=ReadInt(filein) 
    charHair(loader,coz)=ReadInt(filein) 
    charFace(loader,coz)=ReadInt(filein) 
    charBody(loader,coz)=ReadInt(filein) 
    charLeftArm(loader,coz)=ReadInt(filein) 
    charRightArm(loader,coz)=ReadInt(filein) 
    charLegs(loader,coz)=ReadInt(filein) 
    For col=1 To 3
     charHatCol(loader,col,coz)=ReadInt(filein) 
     charSpecsCol(loader,col,coz)=ReadInt(filein) 
     charHairCol(loader,col,coz)=ReadInt(filein) 
     charFaceCol(loader,col,coz)=ReadInt(filein) 
     charBodyCol(loader,col,coz)=ReadInt(filein) 
     charLeftArmCol(loader,col,coz)=ReadInt(filein) 
     charRightArmCol(loader,col,coz)=ReadInt(filein) 
     charLegsCol(loader,col,coz)=ReadInt(filein) 
    Next
   Next
   ;limb status
   For limb=1 To 40
    charLimb(loader,limb)=ReadInt(filein) 
   Next
   ;move set
   For count=1 To 5
    charAttack(loader,count)=ReadInt(filein) 
    charCrush(loader,count)=ReadInt(filein) 
   Next
   For count=1 To 2
    charStance(loader,count)=ReadInt(filein) 
    charTaunt(loader,count)=ReadInt(filein) 
   Next
   For count=1 To 6
    charGroundMove(loader,count)=ReadInt(filein) 
   Next
   For count=1 To 15
    charMove(loader,count)=ReadInt(filein) 
   Next
   ;status
   charFed(loader)=ReadInt(filein) 
   charHealth(loader)=ReadInt(filein) 
   charInjured(loader)=ReadInt(filein) 
   charVacant(loader)=ReadInt(filein) 
   charTrainCourse(loader)=ReadInt(filein) 
   charTrainLevel(loader)=ReadInt(filein) 
   charSalary(loader)=ReadInt(filein) 
   charContract(loader)=ReadInt(filein) 
   charVariable(loader)=ReadInt(filein) 
   charOldVariable(loader)=ReadInt(filein) 
   charWorked(loader)=ReadInt(filein)
   charArrived(loader)=ReadInt(filein)
   charWorth(loader)=ReadInt(filein)
   charNegotiated(loader)=ReadInt(filein)
   ;old values
   charOldPop(loader)=ReadInt(filein) 
   charOldStr(loader)=ReadInt(filein) 
   charOldSkl(loader)=ReadInt(filein) 
   charOldAgl(loader)=ReadInt(filein) 
   charOldStam(loader)=ReadInt(filein) 
   charOldTough(loader)=ReadInt(filein) 
   charOldAtt(loader)=ReadInt(filein) 
   charOldHap(loader)=ReadInt(filein) 
  CloseFile(filein)
  ;check data
  CheckLimits(loader)
  ;relationship logic
  If charFriend(loader)=loader Or charFriend(loader)=charEnemy(loader) Then charFriend(loader)=0
  If charEnemy(loader)=loader Then charEnemy(loader)=0
  If charRealFriend(loader)=loader Or charRealFriend(loader)=charEnemy(loader) Then charRealFriend(loader)=0
  If charRealEnemy(loader)=loader Then charRealEnemy(loader)=0 
  If charManager(loader)=loader Or charManager(loader)=charEnemy(loader) Then charManager(loader)=0
  ;confirm fed
  For fed=1 To 9
   For count=1 To fedSize(fed)
    If fedRoster(fed,count)=loader Then charFed(loader)=fed
   Next
  Next
 Next
End Function

;------------------------------------------------------------------------
;///////////////////////// RELATED FUNCTIONS ////////////////////////////
;------------------------------------------------------------------------

;COPY CHARACTER DATA
Function CopyChar(source,target)
 ;attributes
 charName$(target)=charName$(source)
 charAge(target)=charAge(source)
 charHeight(target)=charHeight(source) 
 charPop(target)=charPop(source)
 charStr(target)=charStr(source)
 charSkl(target)=charSkl(source)
 charAgl(target)=charAgl(source)
 charStam(target)=charStam(source)
 charTough(target)=charTough(source) 
 charAtt(target)=charAtt(source)
 charHap(target)=charHap(source)
 charHeel(target)=charHeel(source)
 charEyes(target)=charEyes(source)
 charFriend(target)=charFriend(source)
 charEnemy(target)=charEnemy(source)
 charRealFriend(target)=charRealFriend(source)
 charRealEnemy(target)=charRealEnemy(source)
 charManager(target)=charManager(source)
 charTheme(target)=charTheme(source)
 charThemePitch(target)=charThemePitch(source)
 charLight(target)=charLight(source)
 charWeapon(target)=charWeapon(source) 
 ;costumes
 For coz=1 To 3
  charModel(target,coz)=charModel(source,coz)
  charHairStyle(target,coz)=charHairStyle(source,coz)
  charHat(target,coz)=charHat(source,coz)
  charSpecs(target,coz)=charSpecs(source,coz)
  charHair(target,coz)=charHair(source,coz)
  charFace(target,coz)=charFace(source,coz)
  charBody(target,coz)=charBody(source,coz)
  charLeftArm(target,coz)=charLeftArm(source,coz)
  charRightArm(target,coz)=charRightArm(source,coz)
  charLegs(target,coz)=charLegs(source,coz)
  For col=1 To 3
   charHatCol(target,col,coz)=charHatCol(source,col,coz)
   charSpecsCol(target,col,coz)=charSpecsCol(source,col,coz)
   charHairCol(target,col,coz)=charHairCol(source,col,coz)
   charFaceCol(target,col,coz)=charFaceCol(source,col,coz)
   charBodyCol(target,col,coz)=charBodyCol(source,col,coz)
   charLeftArmCol(target,col,coz)=charLeftArmCol(source,col,coz)
   charRightArmCol(target,col,coz)=charRightArmCol(source,col,coz)
   charLegsCol(target,col,coz)=charLegsCol(source,col,coz)
  Next
 Next
 ;limb structure
 For limb=1 To 40
  charLimb(target,limb)=charLimb(source,limb)
 Next
 ;attacks
 For count=1 To 5
  charAttack(target,count)=charAttack(source,count)
  charCrush(target,count)=charCrush(source,count)
 Next
 ;stances
 For count=1 To 2
  charStance(target,count)=charStance(source,count)
  charTaunt(target,count)=charTaunt(source,count)
 Next
 ;move set
 For count=1 To 15
  charMove(target,count)=charMove(source,count)
 Next
 For count=1 To 6
  charGroundMove(target,count)=charGroundMove(source,count)
 Next
End Function

;CHECK ATTRIBUTE/COSTUME LIMITS
Function CheckLimits(char)
 ;profile
 If charHealth(char)<0 Then charHealth(char)=0
 If charHealth(char)>100 Then charHealth(char)=100
 If charAge(char)<13 Then charAge(char)=13
 If charAge(char)>100 Then charAge(char)=100
 If charHeight(char)<0 Then charHeight(char)=0
 If charHeight(char)>32 Then charHeight(char)=32
 ;---------
 If charPop(char)<30 Then charPop(char)=30
 If charPop(char)>99 Then charPop(char)=99
 If charStr(char)<30 Then charStr(char)=30
 If charStr(char)>99 Then charStr(char)=99
 If charSkl(char)<30 Then charSkl(char)=30
 If charSkl(char)>99 Then charSkl(char)=99
 If charAgl(char)<30 Then charAgl(char)=30
 If charAgl(char)>99 Then charAgl(char)=99
 If charStam(char)<30 Then charStam(char)=30
 If charStam(char)>99 Then charStam(char)=99
 If charTough(char)<30 Then charTough(char)=30
 If charTough(char)>99 Then charTough(char)=99
 If charAtt(char)<30 Then charAtt(char)=30
 If charAtt(char)>99 Then charAtt(char)=99
 If charHap(char)<30 Then charHap(char)=30
 If charHap(char)>99 Then charHap(char)=99
 ;---------
 If charHeel(char)<0 Then charHeel(char)=1
 If charHeel(char)>1 Then charHeel(char)=0
 ;If charHeel(char)=0 Then min=2 : max=3
 ;If charHeel(char)=1 Then min=1 : max=2
 min=1 : max=3
 If charEyes(char)<min Then charEyes(char)=max
 If charEyes(char)>max Then charEyes(char)=min
 If charRealFriend(char)<0 Then charRealFriend(char)=no_chars
 If charRealFriend(char)>no_chars Then charRealFriend(char)=0
 If charRealEnemy(char)<0 Then charRealEnemy(char)=no_chars
 If charRealEnemy(char)>no_chars Then charRealEnemy(char)=0
 If charTheme(char)<0 Then charTheme(char)=no_themes
 If charTheme(char)>no_themes Then charTheme(char)=0
 pitcher=DefaultPitch(charTheme(char))
 If charThemePitch(char)<pitcher/2 Then charThemePitch(char)=pitcher/2
 If charThemePitch(char)>pitcher+(pitcher/3) Then charThemePitch(char)=pitcher+(pitcher/3)
 If charLight(char)<0 Then charLight(char)=no_lights
 If charLight(char)>no_lights Then charLight(char)=0
 If charWeapon(char)<0 Then charWeapon(char)=weapList
 If charWeapon(char)>weapList Then charWeapon(char)=0
 ;appearance
 For coz=1 To 3
  If charModel(char,coz)<1 Then charModel(char,coz)=no_models
  If charModel(char,coz)>no_models Then charModel(char,coz)=1
  If charHairStyle(char,coz)<0 Then charHairStyle(char,coz)=no_hstyles
  If charHairStyle(char,coz)>no_hstyles Then charHairStyle(char,coz)=0
  If charHat(char,coz)<0 Then charHat(char,coz)=no_hats
  If charHat(char,coz)>no_hats Then charHat(char,coz)=0
  If charSpecs(char,coz)<0 Then charSpecs(char,coz)=no_specs
  If charSpecs(char,coz)>no_specs Then charSpecs(char,coz)=0
  If charHair(char,coz)<1 Then charHair(char,coz)=no_hairs
  If charHair(char,coz)>no_hairs Then charHair(char,coz)=1
  If charFace(char,coz)<1 Then charFace(char,coz)=no_faces
  If charFace(char,coz)>no_faces Then charFace(char,coz)=1
  If charBody(char,coz)<1 Then charBody(char,coz)=no_bodies
  If charBody(char,coz)>no_bodies Then charBody(char,coz)=1
  If charLeftArm(char,coz)<1 Then charLeftArm(char,coz)=no_arms
  If charLeftArm(char,coz)>no_arms Then charLeftArm(char,coz)=1
  If charRightArm(char,coz)<1 Then charRightArm(char,coz)=no_arms
  If charRightArm(char,coz)>no_arms Then charRightArm(char,coz)=1
  If charLegs(char,coz)<1 Then charLegs(char,coz)=no_legs
  If charLegs(char,coz)>no_legs Then charLegs(char,coz)=1
  ;colour schemes
  For col=1 To 3
   If charHatCol(char,col,coz)<0 Then charHatCol(char,col,coz)=0
   If charHatCol(char,col,coz)>255 Then charHatCol(char,col,coz)=255
   If charSpecsCol(char,col,coz)<0 Then charSpecsCol(char,col,coz)=0
   If charSpecsCol(char,col,coz)>255 Then charSpecsCol(char,col,coz)=255
   If charHairCol(char,col,coz)<0 Then charHairCol(char,col,coz)=0
   If charHairCol(char,col,coz)>255 Then charHairCol(char,col,coz)=255
   If charFaceCol(char,col,coz)<0 Then charFaceCol(char,col,coz)=0
   If charFaceCol(char,col,coz)>255 Then charFaceCol(char,col,coz)=255
   If charBodyCol(char,col,coz)<0 Then charBodyCol(char,col,coz)=0
   If charBodyCol(char,col,coz)>255 Then charBodyCol(char,col,coz)=255
   If charLeftArmCol(char,col,coz)<0 Then charLeftArmCol(char,col,coz)=0
   If charLeftArmCol(char,col,coz)>255 Then charLeftArmCol(char,col,coz)=255
   If charRightArmCol(char,col,coz)<0 Then charRightArmCol(char,col,coz)=0
   If charRightArmCol(char,col,coz)>255 Then charRightArmCol(char,col,coz)=255
   If charLegsCol(char,col,coz)<0 Then charLegsCol(char,col,coz)=0
   If charLegsCol(char,col,coz)>255 Then charLegsCol(char,col,coz)=255
  Next
 Next
 ;attacks
 For count=1 To 5
  If charAttack(char,count)<1 Then charAttack(char,count)=no_attacks(count)
  If charAttack(char,count)>no_attacks(count) Then charAttack(char,count)=1
  If charCrush(char,count)<1 Then charCrush(char,count)=no_crushes(count)
  If charCrush(char,count)>no_crushes(count) Then charCrush(char,count)=1
 Next
 ;stances
 If charStance(char,1)<1 Then charStance(char,1)=no_stances
 If charStance(char,1)>no_stances Then charStance(char,1)=1
 If charStance(char,2)<1 Then charStance(char,2)=no_walks
 If charStance(char,2)>no_walks Then charStance(char,2)=1
 For count=1 To 2
  If charTaunt(char,count)<1 Then charTaunt(char,count)=no_taunts
  If charTaunt(char,count)>no_taunts Then charTaunt(char,count)=1
 Next
 ;move set
 For count=1 To 12
  If charMove(char,count)<1 Then charMove(char,count)=no_moves
  If charMove(char,count)>no_moves Then charMove(char,count)=1
 Next
 If charMove(char,13)<3 Then charMove(char,13)=no_moves
 If charMove(char,13)>no_moves Then charMove(char,13)=3
 If charMove(char,14)<1 Then charMove(char,14)=no_cornmoves
 If charMove(char,14)>no_cornmoves Then charMove(char,14)=1
 If charMove(char,15)<2 Then charMove(char,15)=no_moves
 If charMove(char,15)>no_moves Then charMove(char,15)=2
 For count=1 To 3
  If charGroundMove(char,count)<1 Then charGroundMove(char,count)=no_headmoves
  If charGroundMove(char,count)>no_headmoves Then charGroundMove(char,count)=1
  If charGroundMove(char,count+3)<1 Then charGroundMove(char,count+3)=no_legmoves
  If charGroundMove(char,count+3)>no_legmoves Then charGroundMove(char,count+3)=1
 Next
End Function