;//////////////////////////////////////////////////////////////////////////////
;--------------------------------- REACH: DATA --------------------------------
;//////////////////////////////////////////////////////////////////////////////

;------------------------------------------------------------------------
;///////////////////////////// OPTIONS //////////////////////////////////
;------------------------------------------------------------------------

;SAVE OPTIONS
Function SaveOptions()
 fileout=WriteFile("Data/Options.dat")
  ;preferences
  WriteInt fileout,optLevel
  WriteInt fileout,optTrainLevel
  WriteInt fileout,optLength
  WriteInt fileout,optReferee
  WriteInt fileout,optManagers
  ;display
  WriteInt fileout,optGameRes
  WriteInt fileout,optMenuRes
  WriteInt fileout,optDefaultCam
  WriteInt fileout,optFog
  WriteInt fileout,optDetail
  WriteInt fileout,optShadows
  WriteInt fileout,optFX
  WriteInt fileout,optGore
  ;key layout
  WriteInt fileout,keyUpperLeft
  WriteInt fileout,keyUpperRight
  WriteInt fileout,keyLowerLeft
  WriteInt fileout,keyLowerRight
  WriteInt fileout,keySwitch
  WriteInt fileout,keyTaunt
  ;button layout
  WriteInt fileout,buttUpperLeft
  WriteInt fileout,buttUpperRight
  WriteInt fileout,buttLowerLeft
  WriteInt fileout,buttLowerRight
  WriteInt fileout,buttSwitch
  WriteInt fileout,buttTaunt
 CloseFile(fileout)
End Function

;LOAD OPTIONS
Function LoadOptions()
 filein=ReadFile("Data/Options.dat")
  ;preferences
  optLevel=ReadInt(filein)
  optTrainLevel=ReadInt(filein)
  optLength=ReadInt(filein)
  optReferee=ReadInt(filein)
  optManagers=ReadInt(filein)
  ;display
  optGameRes=ReadInt(filein)
  optMenuRes=ReadInt(filein)
  optDefaultCam=ReadInt(filein)
  optFog=ReadInt(filein)
  optDetail=ReadInt(filein)
  optShadows=ReadInt(filein)
  optFX=ReadInt(filein)
  optGore=ReadInt(filein)
  ;key layout
  keyUpperLeft=ReadInt(filein)
  keyUpperRight=ReadInt(filein)
  keyLowerLeft=ReadInt(filein)
  keyLowerRight=ReadInt(filein)
  keySwitch=ReadInt(filein)
  keyTaunt=ReadInt(filein)
  ;button layout
  buttUpperLeft=ReadInt(filein)
  buttUpperRight=ReadInt(filein)
  buttLowerLeft=ReadInt(filein)
  buttLowerRight=ReadInt(filein)
  buttSwitch=ReadInt(filein)
  buttTaunt=ReadInt(filein)
 CloseFile(filein)
End Function

;------------------------------------------------------------------------
;////////////////////////////// UNIVERSE ////////////////////////////////
;------------------------------------------------------------------------

;SAVE UNIVERSE
Function SaveUniverse()
 file=WriteFile("Data/Universe.dat")
  ;slot status
  For cyc=1 To 3
   WriteInt file,slotActive(cyc)
  Next
  ;editor locks
  For cyc=1 To 5
   WriteInt file,fedLocked(cyc)
  Next
  ;tournaments
  For cyc=0 To 10
   WriteInt file,cupSize(cyc)
   WriteInt file,cupControl(cyc)
   WriteInt file,cupFoc(cyc)
   For b=1 To 32 
    WriteInt file,cupChar(cyc,b)
    For count=1 To 2
     WriteInt file,cupBracket(cyc,b,count)
    Next 
    WriteInt file,cupResult(cyc,b)
   Next 
   For char=1 To 200
    WriteInt file,cupCharControl(cyc,char)
    WriteInt file,cupCharHealth(cyc,char)
    For count=1 To 5
     WriteInt file,cupCharInjured(cyc,char,count)
    Next 
   Next
  Next
  ;hi scores
  For cyc=1 To 10
   WriteInt file,hiChar(cyc)
   WriteString file,hiName$(cyc)
   WriteFloat file,hiPhotoHeight#(cyc)
   WriteInt file,hiPhotoR(cyc)
   WriteInt file,hiPhotoG(cyc)
   WriteInt file,hiPhotoB(cyc)
   WriteInt file,hiWealth(cyc)
   WriteInt file,hiTitles(cyc)
   WriteInt file,hiSuccess(cyc)
   WriteInt file,hiTalent(cyc)
   WriteInt file,hiExperience(cyc)
   WriteInt file,hiFed(cyc)
  Next
 CloseFile(file)
End Function

;LOAD UNIVERSE
Function LoadUniverse()
 file=ReadFile("Data/Universe.dat")
  ;slot status
  For cyc=1 To 3
   slotActive(cyc)=ReadInt(file)
   slotPreview(cyc)=LoadImage("Data/Previews/Preview0"+cyc+".bmp")
   MaskImage slotPreview(cyc),255,0,255
  Next
  ;editor locks
  For cyc=1 To 5
   fedLocked(cyc)=ReadInt(file)
  Next 
  ;tournaments
  For cyc=0 To 10
   cupSize(cyc)=ReadInt(file)
   cupControl(cyc)=ReadInt(file)
   cupFoc(cyc)=ReadInt(file)
   For b=1 To 32 
    cupChar(cyc,b)=ReadInt(file)
    For count=1 To 2
     cupBracket(cyc,b,count)=ReadInt(file)
    Next 
    cupResult(cyc,b)=ReadInt(file)
   Next 
   For char=1 To 200
    cupCharControl(cyc,char)=ReadInt(file)
    cupCharHealth(cyc,char)=ReadInt(file)
    For count=1 To 5
     cupCharInjured(cyc,char,count)=ReadInt(file)
    Next 
   Next
  Next
  ;hi scores
  For cyc=1 To 10
   hiChar(cyc)=ReadInt(file)
   hiName$(cyc)=ReadString(file)
   hiPhotoHeight#(cyc)=ReadFloat(file)
   hiPhotoR(cyc)=ReadInt(file)
   hiPhotoG(cyc)=ReadInt(file)
   hiPhotoB(cyc)=ReadInt(file)
   hiPhoto(cyc)=LoadImage("Data/Hall Of Fame/Photo"+Dig$(cyc,10)+".bmp")
   MaskImage hiPhoto(cyc),hiPhotoR(cyc),hiPhotoG(cyc),hiPhotoB(cyc) 
   hiWealth(cyc)=ReadInt(file)
   hiTitles(cyc)=ReadInt(file)
   hiSuccess(cyc)=ReadInt(file)
   hiTalent(cyc)=ReadInt(file)
   hiExperience(cyc)=ReadInt(file)
   hiFed(cyc)=ReadInt(file)
  Next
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
  WriteInt file,gamChar  
  WriteInt file,gamExperience
  WriteInt file,gamTitles
  WriteInt file,gamVariable
  WriteInt file,gamFatality
  WriteInt file,gamMission
  WriteInt file,gamTarget
  WriteInt file,gamDeadline
  ;schedule
  WriteInt file,gamDate
  WriteInt file,gamYear
  For count=1 To 48
   WriteInt file,gamSchedule(count)
   WriteInt file,gamOpponent(count) 
   WriteInt file,gamMatch(count) 
   WriteInt file,gamRounds(count) 
   WriteInt file,gamVenue(count) 
   WriteInt file,gamResult(count)
  Next
  ;negotiation history
  For count=1 To 200
   WriteInt file,gamNegotiated(count)
  Next
  ;editor blocks
  For count=1 To 20
   WriteInt file,gamAgreement(count)
  Next
 CloseFile(file)
End Function

;LOAD PROGRESS
Function LoadProgress(directory)
 If directory<0 Then file=ReadFile("Data/Backup/Progress.dat")
 If directory=>0 Then file=ReadFile("Data/Slot0"+directory+"/Progress.dat")
  ;status
  gamChar=ReadInt(file)
  gamExperience=ReadInt(file)
  gamTitles=ReadInt(file)
  gamVariable=ReadInt(file)
  gamFatality=ReadInt(file)
  gamMission=ReadInt(file)
  gamTarget=ReadInt(file)
  gamDeadline=ReadInt(file)
  ;schedule
  gamDate=ReadInt(file)
  gamYear=ReadInt(file)
  For count=1 To 48
   gamSchedule(count)=ReadInt(file)
   gamOpponent(count)=ReadInt(file) 
   gamMatch(count)=ReadInt(file)
   gamRounds(count)=ReadInt(file)
   gamVenue(count)=ReadInt(file)
   gamResult(count)=ReadInt(file)
  Next
  ;negotiation history
  For count=1 To 200
   gamNegotiated(count)=ReadInt(file)
  Next
  ;editor blocks
  For count=1 To 20
   gamAgreement(count)=ReadInt(file)
  Next
 CloseFile(file)
End Function

;------------------------------------------------------------------------
;////////////////////////////// WORLD ///////////////////////////////////
;------------------------------------------------------------------------

;SAVE WORLD
Function SaveWorld(directory)
 If directory<0 Then file=WriteFile("Data/Backup/World.dat")
 If directory=>0 Then file=WriteFile("Data/Slot0"+directory+"/World.dat") 
  WriteInt file,no_chars
  For cyc=1 To 9
   WriteString file,fedName$(cyc)
   WriteInt file,fedBooker(cyc)
   WriteInt file,fedSize(cyc)
   For count=1 To 50
    WriteInt file,fedRoster(cyc,count)
   Next
  Next
 CloseFile(file)
End Function

;LOAD WORLD
Function LoadWorld(directory)
 If directory<0 Then file=ReadFile("Data/Backup/World.dat")
 If directory=>0 Then file=ReadFile("Data/Slot0"+directory+"/World.dat")
  no_chars=ReadInt(file)
  For cyc=1 To 9
   fedName$(cyc)=ReadString(file)
   fedBooker(cyc)=ReadInt(file)
   fedSize(cyc)=ReadInt(file)
   For count=1 To 50
    fedRoster(cyc,count)=ReadInt(file)
   Next
  Next
 CloseFile(file)
End Function

;------------------------------------------------------------------------
;//////////////////////////// CHARACTERS ////////////////////////////////
;------------------------------------------------------------------------

;SAVE CHARACTERS
Function SaveChars(directory)
 For char=1 To no_chars
  CheckLimits(char)
  If directory<0 Then file=WriteFile("Data/Backup/Character"+Dig$(char,100)+".dat") 
  If directory=>0 Then file=WriteFile("Data/Slot0"+directory+"/Character"+Dig$(char,100)+".dat")
   ;profile
   WriteString file,charName$(char)
   WriteInt file,charAge(char)
   WriteInt file,charHeight(char)
   WriteInt file,charWeight(char)
   WriteInt file,charPopularity(char)
   WriteInt file,charPower(char)
   WriteInt file,charReach(char)
   WriteInt file,charDexterity(char)
   WriteInt file,charAgility(char)
   WriteInt file,charStamina(char)
   WriteInt file,charToughness(char)
   WriteInt file,charOldPopularity(char)
   WriteInt file,charOldPower(char)
   WriteInt file,charOldReach(char)
   WriteInt file,charOldDexterity(char)
   WriteInt file,charOldAgility(char)
   WriteInt file,charOldStamina(char)
   WriteInt file,charOldToughness(char)
   ;manager stats
   WriteInt file,charTraining(char)
   WriteInt file,charMedical(char)
   WriteInt file,charBusiness(char)
   WriteInt file,charInspiration(char)
   WriteInt file,charAttitude(char)
   WriteInt file,charHappiness(char)
   WriteInt file,charOldTraining(char)
   WriteInt file,charOldMedical(char)
   WriteInt file,charOldBusiness(char)
   WriteInt file,charOldInspiration(char)
   WriteInt file,charOldAttitude(char)
   WriteInt file,charOldHappiness(char)
   ;costumes
   For coz=1 To 3
    WriteInt file,charBaggy(char,coz)
    WriteInt file,charHatStyle(char,coz)
    WriteInt file,charHat(char,coz)
    WriteInt file,charSpecs(char,coz)
    WriteInt file,charHairStyle(char,coz)
    WriteInt file,charHair(char,coz)
    WriteInt file,charFace(char,coz)
    WriteInt file,charBody(char,coz)
    WriteInt file,charArms(char,coz)
    WriteInt file,charGloves(char,coz)
    WriteInt file,charShorts(char,coz)
    WriteInt file,charLegs(char,coz)
    WriteInt file,charShoes(char,coz)
   Next
   WriteInt file,charPhotoR(char)
   WriteInt file,charPhotoG(char)
   WriteInt file,charPhotoB(char)
   ;move set
   For count=1 To 10
    WriteInt file,charPunch(char,count)
    WriteInt file,charPunchRange(char,count)
   Next
   ;gimmick
   WriteInt file,charEyes(char)
   WriteInt file,charStance(char)
   WriteInt file,charBeltStyle(char)
   For count=1 To 5
    WriteInt file,charTaunt(char,count)
   Next
   WriteInt file,charTheme(char)
   WriteInt file,charThemePitch(char)
   WriteInt file,charLight(char)
   ;status
   WriteInt file,charFed(char)
   WriteInt file,charManager(char)
   For count=1 To no_chars
    WriteInt file,charRelationship(char,count) 
    WriteInt file,charHistory(char,count)
   Next
   WriteInt file,charWorth(char)
   WriteInt file,charBank(char)
   WriteInt file,charContract(char)
   WriteInt file,charSalary(char)
   For count=1 To 3
    WriteInt file,charClause(char,count)
   Next
   WriteInt file,charRank(char)
   WriteInt file,charOldRank(char)
   WriteInt file,charMatches(char)
   WriteInt file,charWins(char)
   WriteInt file,charHealth(char)
   For count=0 To 5
    WriteInt file,charInjured(char,count)
   Next 
   WriteInt file,charPeaked(char)
   WriteInt file,charWeightChange(char)
  CloseFile(file)
 Next
End Function

;LOAD CHARACTERS
Function LoadChars(directory)
 For char=1 To no_chars
  If directory<0 Then file=ReadFile("Data/Backup/Character"+Dig$(char,100)+".dat") 
  If directory=>0 Then file=ReadFile("Data/Slot0"+directory+"/Character"+Dig$(char,100)+".dat")
   ;profile
   charName$(char)=ReadString(file)
   charAge(char)=ReadInt(file)
   charHeight(char)=ReadInt(file)
   charWeight(char)=ReadInt(file)
   charPopularity(char)=ReadInt(file)
   charPower(char)=ReadInt(file)
   charReach(char)=ReadInt(file)
   charDexterity(char)=ReadInt(file)
   charAgility(char)=ReadInt(file)
   charStamina(char)=ReadInt(file)
   charToughness(char)=ReadInt(file)
   charOldPopularity(char)=ReadInt(file)
   charOldPower(char)=ReadInt(file)
   charOldReach(char)=ReadInt(file)
   charOldDexterity(char)=ReadInt(file)
   charOldAgility(char)=ReadInt(file)
   charOldStamina(char)=ReadInt(file)
   charOldToughness(char)=ReadInt(file)
   ;manager stats
   charTraining(char)=ReadInt(file)
   charMedical(char)=ReadInt(file)
   charBusiness(char)=ReadInt(file)
   charInspiration(char)=ReadInt(file)
   charAttitude(char)=ReadInt(file)
   charHappiness(char)=ReadInt(file)
   charOldTraining(char)=ReadInt(file)
   charOldMedical(char)=ReadInt(file)
   charOldBusiness(char)=ReadInt(file)
   charOldInspiration(char)=ReadInt(file)
   charOldAttitude(char)=ReadInt(file)
   charOldHappiness(char)=ReadInt(file)
   ;costumes
   For coz=1 To 3
    charBaggy(char,coz)=ReadInt(file)
    charHatStyle(char,coz)=ReadInt(file)
    charHat(char,coz)=ReadInt(file)
    charSpecs(char,coz)=ReadInt(file)
    charHairStyle(char,coz)=ReadInt(file)
    charHair(char,coz)=ReadInt(file)
    charFace(char,coz)=ReadInt(file)
    charBody(char,coz)=ReadInt(file)
    charArms(char,coz)=ReadInt(file)
    charGloves(char,coz)=ReadInt(file)
    charShorts(char,coz)=ReadInt(file)
    charLegs(char,coz)=ReadInt(file)
    charShoes(char,coz)=ReadInt(file)
   Next
   charPhotoR(char)=ReadInt(file)
   charPhotoG(char)=ReadInt(file)
   charPhotoB(char)=ReadInt(file)
   ;move set
   For count=1 To 10
    charPunch(char,count)=ReadInt(file)  
    charPunchRange(char,count)=ReadInt(file)
   Next
   ;gimmick
   charEyes(char)=ReadInt(file)
   charStance(char)=ReadInt(file)
   charBeltStyle(char)=ReadInt(file)
   For count=1 To 5
    charTaunt(char,count)=ReadInt(file)
   Next
   charTheme(char)=ReadInt(file)
   charThemePitch(char)=ReadInt(file)
   charLight(char)=ReadInt(file)
   ;status
   charFed(char)=ReadInt(file)
   charManager(char)=ReadInt(file)
   For count=1 To no_chars
    charRelationship(char,count)=ReadInt(file)
    charHistory(char,count)=ReadInt(file)
   Next
   charWorth(char)=ReadInt(file)
   charBank(char)=ReadInt(file)
   charContract(char)=ReadInt(file)
   charSalary(char)=ReadInt(file)
   For count=1 To 3
    charClause(char,count)=ReadInt(file)
   Next
   charRank(char)=ReadInt(file)
   charOldRank(char)=ReadInt(file)
   charMatches(char)=ReadInt(file)
   charWins(char)=ReadInt(file)
   charHealth(char)=ReadInt(file)
   For count=0 To 5
    charInjured(char,count)=ReadInt(file)
   Next  
   charPeaked(char)=ReadInt(file)
   charWeightChange(char)=ReadInt(file)
  CloseFile(file)
  ;check limits
  CheckLimits(char)
 Next 
End Function

;LOAD PHOTOS
Function LoadPhotos(directory)
 For char=0 To no_chars
  If directory<0 Or char=0 Then filer$="Data/Backup/Portraits/"
  If directory=>0 And char>0 Then filer$="Data/Slot0"+slot+"/Portraits/"
  charPhoto(char)=LoadImage(filer$+"Photo"+Dig$(char,100)+".bmp")
  If charPhoto(char)=0
   charPhoto(char)=CopyImage(charPhoto(0))
   SaveImage(charPhoto(char),filer$+"Portraits/Photo"+Dig$(char,100)+".bmp")
   charPhotoR(char)=25 : charPhotoG(char)=5 : charPhotoB(char)=5
  EndIf
  If char=0 Then charPhotoR(char)=25 : charPhotoG(char)=5 : charPhotoB(char)=5
  MaskImage charPhoto(char),charPhotoR(char),charPhotoG(char),charPhotoB(char) 
 Next 
End Function

;SAVE PHOTOS
Function SavePhotos(directory)
 For char=1 To no_chars
  If directory<0 Then SaveImage(charPhoto(char),"Data/Backup/Portraits/Photo"+Dig$(char,100)+".bmp")
  If directory=>0 Then SaveImage(charPhoto(char),"Data/Slot0"+slot+"/Portraits/Photo"+Dig$(char,100)+".bmp")
 Next 
End Function

;-----------------------------------------------------------------
;////////////////////// RELATED FUNCTIONS ////////////////////////
;-----------------------------------------------------------------

;CHECK CHARACTER LIMITS
Function CheckLimits(char)
 ;profile
 If charAge(char)<16 Then charAge(char)=16
 If charAge(char)>70 Then charAge(char)=70
 If charHeight(char)<0 Then charHeight(char)=0
 If charHeight(char)>24 Then charHeight(char)=24
 If charWeight(char)<100 Then charWeight(char)=100
 If charWeight(char)>300 Then charWeight(char)=300 
 If charPopularity(char)<30 Then charPopularity(char)=30
 If charPopularity(char)>99 Then charPopularity(char)=99
 If charPower(char)<30 Then charPower(char)=30
 If charPower(char)>99 Then charPower(char)=99
 If charReach(char)<30 Then charReach(char)=30
 If charReach(char)>99 Then charReach(char)=99
 If charDexterity(char)<30 Then charDexterity(char)=30
 If charDexterity(char)>99 Then charDexterity(char)=99
 If charAgility(char)<30 Then charAgility(char)=30
 If charAgility(char)>99 Then charAgility(char)=99 
 If charStamina(char)<30 Then charStamina(char)=30
 If charStamina(char)>99 Then charStamina(char)=99 
 If charToughness(char)<30 Then charToughness(char)=30
 If charToughness(char)>99 Then charToughness(char)=99
 ;manager stats
 If charTraining(char)<30 Then charTraining(char)=30
 If charTraining(char)>99 Then charTraining(char)=99
 If charMedical(char)<30 Then charMedical(char)=30
 If charMedical(char)>99 Then charMedical(char)=99
 If charBusiness(char)<30 Then charBusiness(char)=30
 If charBusiness(char)>99 Then charBusiness(char)=99
 If charInspiration(char)<30 Then charInspiration(char)=30
 If charInspiration(char)>99 Then charInspiration(char)=99
 If charAttitude(char)<30 Then charAttitude(char)=30
 If charAttitude(char)>99 Then charAttitude(char)=99
 If charHappiness(char)<30 Then charHappiness(char)=30
 If charHappiness(char)>99 Then charHappiness(char)=99
 ;costumes
 For coz=1 To 3
  If charBaggy(char,coz)<0 Then charBaggy(char,coz)=3
  If charBaggy(char,coz)>3 Then charBaggy(char,coz)=0    	
  If charHatStyle(char,coz)<0 Then charHatStyle(char,coz)=no_hatstyles
  If charHatStyle(char,coz)>no_hatstyles Then charHatStyle(char,coz)=0
  If charHat(char,coz)<1 Then charHat(char,coz)=no_hats
  If charHat(char,coz)>no_hats Then charHat(char,coz)=1 
  If charSpecs(char,coz)<0 Then charSpecs(char,coz)=no_specs
  If charSpecs(char,coz)>no_specs Then charSpecs(char,coz)=0  
  If charHairStyle(char,coz)<0 Then charHairStyle(char,coz)=no_hairstyles
  If charHairStyle(char,coz)>no_hairstyles Then charHairStyle(char,coz)=0 
  If charHair(char,coz)<1 Then charHair(char,coz)=no_hairs
  If charHair(char,coz)>no_hairs Then charHair(char,coz)=1	
  If charFace(char,coz)<1 Then charFace(char,coz)=no_faces
  If charFace(char,coz)>no_faces Then charFace(char,coz)=1
  If charBody(char,coz)<1 Then charBody(char,coz)=no_bodies
  If charBody(char,coz)>no_bodies Then charBody(char,coz)=1
  If charArms(char,coz)<1 Then charArms(char,coz)=no_arms
  If charArms(char,coz)>no_arms Then charArms(char,coz)=1
  If charGloves(char,coz)<1 Then charGloves(char,coz)=no_gloves
  If charGloves(char,coz)>no_gloves Then charGloves(char,coz)=1
  If coz=>2 Then charGloves(char,coz)=0
  If charShorts(char,coz)<0 Then charShorts(char,coz)=no_shorts
  If charShorts(char,coz)>no_shorts Then charShorts(char,coz)=0
  If charLegs(char,coz)<1 Then charLegs(char,coz)=no_legs
  If charLegs(char,coz)>no_legs Then charLegs(char,coz)=1
  If charShoes(char,coz)<1 Then charShoes(char,coz)=no_legs
  If charShoes(char,coz)>no_legs Then charShoes(char,coz)=1 
 Next
 ;move set
 For count=1 To 10
  If charPunch(char,count)<((count-1)*10)+1 Then charPunch(char,count)=((count-1)*10)+punchList(count)
  If charPunch(char,count)>((count-1)*10)+punchList(count) Then charPunch(char,count)=((count-1)*10)+1
 Next
 ;gimmick
 If charEyes(char)<1 Then charEyes(char)=3
 If charEyes(char)>3 Then charEyes(char)=1
 If charStance(char)<0 Then charStance(char)=no_stances
 If charStance(char)>no_stances Then charStance(char)=0
 If charBeltStyle(char)<1 Then charBeltStyle(char)=2
 If charBeltStyle(char)>2 Then charBeltStyle(char)=1
 For count=1 To 3
  If charTaunt(char,count)<1 Then charTaunt(char,count)=no_taunts
  If charTaunt(char,count)>no_taunts Then charTaunt(char,count)=1
 Next
 If charTheme(char)<0 Then charTheme(char)=no_themes
 If charTheme(char)>no_themes Then charTheme(char)=0
 If charThemePitch(char)<15000 Then charThemePitch(char)=15000
 If charThemePitch(char)>30000 Then charThemePitch(char)=30000
 If charLight(char)<0 Then charLight(char)=no_lightshows
 If charLight(char)>no_lightshows Then charLight(char)=0
 If charManager(char)<0 Then charManager(char)=no_chars
 If charManager(char)>no_chars Then charManager(char)=0
 If charFed(char)=4 Then charManager(char)=0 
End Function

;COPY CHARACTER DATA
Function CopyChar(source,target)
 ;profile
 charName$(target)=charName$(source)
 charAge(target)=charAge(source)
 charHeight(target)=charHeight(source)
 charWeight(target)=charWeight(source)
 charPopularity(target)=charPopularity(source)
 charPower(target)=charPower(source)
 charReach(target)=charReach(source)
 charDexterity(target)=charDexterity(source)
 charAgility(target)=charAgility(source)
 charStamina(target)=charStamina(source) 
 charToughness(target)=charToughness(source)
 charTraining(target)=charTraining(source)
 charMedical(target)=charMedical(source)
 charBusiness(target)=charBusiness(source)
 charInspiration(target)=charInspiration(source)
 charAttitude(target)=charAttitude(source) 
 charHappiness(target)=charHappiness(source)
 ;costumes
 For coz=1 To 3
  charBaggy(target,coz)=charBaggy(source,coz)
  charHatStyle(target,coz)=charHatStyle(source,coz)
  charHat(target,coz)=charHat(source,coz)
  charSpecs(target,coz)=charSpecs(source,coz)
  charHairStyle(target,coz)=charHairStyle(source,coz)
  charHair(target,coz)=charHair(source,coz)
  charFace(target,coz)=charFace(source,coz)
  charBody(target,coz)=charBody(source,coz)
  charArms(target,coz)=charArms(source,coz)
  charGloves(target,coz)=charGloves(source,coz)
  charShorts(target,coz)=charShorts(source,coz)
  charLegs(target,coz)=charLegs(source,coz)
  charShoes(target,coz)=charShoes(source,coz)
 Next
 ;move set
 For count=1 To 10
  charPunch(target,count)=charPunch(source,count)
  charPunchRange(target,count)=charPunchRange(source,count)
 Next
 ;gimmick
 charEyes(target)=charEyes(source)
 charStance(target)=charStance(source)
 charBeltStyle(target)=charBeltStyle(source)
 For count=1 To 3
  charTaunt(target,count)=charTaunt(source,count)
 Next
 charTheme(target)=charTheme(source)
 charThemePitch(target)=charThemePitch(source)
 charLight(target)=charLight(source)
 charManager(target)=charManager(source)
 ;status
 charFed(target)=charFed(source)
 charHealth(target)=charHealth(source)
 For count=0 To 5
  charInjured(target,count)=charInjured(source,count)
 Next
 ;reset old values
 ResetOldValues(target)
End Function

;MOVE CHARACTER
Function MoveChar(char,target)
 If fedSize(target)<optRosterLim
  ;find spot in current roster
  source=charFed(char)
  spot=0
  For count=1 To fedSize(source)
   If spot=0 And fedRoster(source,count)=char Then spot=count
  Next
  ;delete from source roster
  JumpToRank(char,fedSize(source))
  For count=spot To fedSize(source)-1
   fedRoster(source,count)=fedRoster(source,count+1)
  Next
  fedSize(source)=fedSize(source)-1
  ;add to target roster
  fedSize(target)=fedSize(target)+1
  fedRoster(target,fedSize(target))=char
  charFed(char)=target
  charRank(char)=fedSize(target)
  If target<source And source=<3 Then JumpToRank(char,fedSize(target)/2)
  ;adjust relationships
  If source=4 And target<>4
   For v=1 To no_chars
    If charManager(v)=char Then charManager(v)=0 : GenerateContract(v)
   Next
  EndIf
  ;negate weight missions
  If game=1 And char=gamChar
   If gamMission=11 Or gamMission=13 Then gamMission=0
  EndIf
 EndIf
End Function

;GENERATE NAME
Function GenerateName$()
 Repeat
  ;assign new name
  randy=Rnd(-1,80)
  If randy=-1
   name$="Boxer "+Rnd(1,no_chars)
  Else
   name$=textNickName$(randy)
  EndIf
  ;find conflicts
  conflict=0
  For v=1 To no_chars
   If charName$(v)=name$ Then conflict=1
  Next
 Until conflict=0
 Return name$
End Function

;CALCULATE AVERAGE STATS
Function AverageStats(char)
 value=charPopularity(char)
 If charFed(char)=4
  value=value+charTraining(char)+charMedical(char)+charBusiness(char)+charInspiration(char)+charAttitude(char)
  value=value/6
 Else
  value=value+charPower(char)+charReach(char)+charDexterity(char)+charAgility(char)+charStamina(char)+charToughness(char)
  value=value/7
 EndIf
 If value>99 Then value=99 
 Return value
End Function

;TRANSLATE RANK (within universe)
Function TranslateRank(char,format) ;0=class by class, 1=alternate
 ;class by class
 If format=0
  value=charRank(char)
  If charFed(char)=2 Then value=value+fedSize(3)
  If charFed(char)=1 Then value=value+fedSize(3)+fedSize(2)
  If charFed(char)=4 Then value=value+fedSize(3)+fedSize(2)+fedSize(1)
  If charFed(char)=5 Then value=value+fedSize(3)+fedSize(2)+fedSize(1)+fedSize(4)
 EndIf
 ;alternating
 If format=1
  value=0
  If charFed(char)=<3
   ranker=0
   For finder=1 To 50
    If value=0
     For count=1 To 3
      If value=0
       roster=4-count
       checker=FindRanked(roster,finder)
       If checker>0 Then ranker=ranker+1 
       If checker=char Then value=ranker
      EndIf
     Next
    EndIf
   Next
  EndIf
  If charFed(char)=4 Then value=charRank(char)+fedSize(3)+fedSize(2)+fedSize(1)
  If charFed(char)=5 Then value=charRank(char)+fedSize(3)+fedSize(2)+fedSize(1)+fedSize(4)
 EndIf
 Return value
End Function

;CHECK WHETHER SLOT IS RE-USABLE
Function SlotUsable(checkSlot)
 value=1
 ;negate if files are missing
 If FileType(CurrentDir$()+"Data/Slot0"+checkSlot+"/Progress.dat")=0 Then value=0
 If FileType(CurrentDir$()+"Data/Slot0"+checkSlot+"/World.dat")=0 Then value=0
 If value=1
  For char=1 To no_chars
   If FileType(CurrentDir$()+"Data/Slot0"+checkSlot+"/Character"+Dig$(char,100)+".dat")=0 Then value=0
   If FileType(CurrentDir$()+"Data/Slot0"+checkSlot+"/Portraits/Photo"+Dig$(char,100)+".bmp")=0 Then value=0 
  Next
 EndIf
 Return value
End Function

;SWITCH SLOT
Function SwitchSlot(newSlot)
 If slot<>newSlot 
  ;save current
  SaveProgress(slot)
  SaveWorld(slot)
  SaveChars(slot)
  ;load new
  slot=newSlot
  LoadProgress(slot)
  LoadWorld(slot)
  LoadChars(slot)
  LoadPhotos(slot)
 EndIf
End Function