;//////////////////////////////////////////////////////////////////////////////
;------------------------------- POPSCENE 2: DATA -----------------------------
;//////////////////////////////////////////////////////////////////////////////

;------------------------------------------------------------------------
;///////////////////////////// OPTIONS //////////////////////////////////
;------------------------------------------------------------------------

;SAVE OPTIONS
Function SaveOptions()
 file=WriteFile("Data/Options.dat")
  WriteInt file,optGameRes
  WriteInt file,optMenuRes
  WriteInt file,optFog
  WriteInt file,optShadows
  WriteInt file,optCrowdAnim
  WriteInt file,optEntourage
  WriteInt file,optMusicLoad
  WriteInt file,optGrid
 CloseFile(file)
End Function

;LOAD OPTIONS
Function LoadOptions()
 file=ReadFile("Data/Options.dat")
  optGameRes=ReadInt(file)
  optMenuRes=ReadInt(file)
  optFog=ReadInt(file)
  optShadows=ReadInt(file)
  optCrowdAnim=ReadInt(file)
  optEntourage=ReadInt(file)
  optMusicLoad=ReadInt(file)
  optGrid=ReadInt(file)
 CloseFile(file)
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
  For cyc=1 To 6
   WriteInt file,fedLocked(cyc)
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
   WriteInt file,hiPopularity(cyc)
   WriteInt file,hiReputation(cyc)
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
  For cyc=1 To 6
   fedLocked(cyc)=ReadInt(file)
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
   hiPopularity(cyc)=ReadInt(file)
   hiReputation(cyc)=ReadInt(file)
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
  ;career status
  WriteInt file,gamChar
  WriteInt file,gamFormation
  WriteInt file,gamBank
  WriteInt file,gamSales
  WriteInt file,gamMillionaire
  WriteInt file,gamAwards
  ;schedule
  WriteInt file,gamDate 
  WriteInt file,gamYear
  WriteInt file,gamMission
  WriteInt file,gamMissionAlbum
  WriteInt file,gamTarget
  WriteInt file,gamDeadline
  For date=1 To 48
   WriteInt file,gamSchedule(date)
   WriteInt file,gamVenue(date)
   WriteInt file,gamAttendance(date)
   WriteInt file,gamSet(date)
   WriteInt file,gamPopResult(date)
   WriteInt file,gamArtResult(date)
   WriteInt file,gamResult(date)
   WriteInt file,gamCourtChar(date)
   WriteInt file,gamCourtTopic(date)
   For count=1 To 20
    WriteInt file,negVenueAvailable(count,date)
   Next
  Next
  ;agreements  
  For count=1 To 50
   WriteInt file,gamAgreement(count)
  Next
  ;interactions
  For char=1 To optCharLim
   WriteInt file,gamNegotiated(char)
  Next
  ;library
  WriteInt file,gamAlbum
  For album=1 To 10
   WriteInt file,albumProducing(album)
   WriteInt file,albumProduced(album)
   WriteInt file,albumRelease(album) 
   WriteString file,albumTitle$(album)
   WriteInt file,albumSource(album) 
   WriteInt file,albumState(album) 
   WriteInt file,albumPopValue(album) 
   WriteInt file,albumArtValue(album) 
   WriteInt file,albumSales(album) 
   For song=1 To 14
    WriteString file,songTitle$(album,song)
    WriteInt file,songPop(album,song)
    WriteInt file,songArt(album,song)
    WriteInt file,songStyle(album,song)
    WriteInt file,songTone(album,song)
    WriteInt file,songState(album,song)
    WriteInt file,songPopValue(album,song)
    WriteInt file,songArtValue(album,song)
    WriteInt file,songSales(album,song)
   Next
  Next
  ;charts
  For count=1 To 20
   WriteInt file,chartList(count)
   WriteInt file,chartOldList(count)
  Next
  For count=1 To 50
   WriteInt file,chartChar(count)
   WriteString file,chartTitle$(count)
   WriteInt file,chartPopValue(count)
   WriteInt file,chartArtValue(count)
   WriteInt file,chartSales(count)
   WriteInt file,chartRank(count)
   WriteInt file,chartOldRank(count)
  Next
 CloseFile(file)
End Function

;LOAD PROGRESS
Function LoadProgress(directory)
 If directory<0 Then file=ReadFile("Data/Backup/Progress.dat")
 If directory=>0 Then file=ReadFile("Data/Slot0"+directory+"/Progress.dat")
  ;career status
  gamChar=ReadInt(file)
  gamFormation=ReadInt(file)
  gamBank=ReadInt(file)
  gamSales=ReadInt(file)
  gamMillionaire=ReadInt(file)
  gamAwards=ReadInt(file)
  ;schedule
  gamDate=ReadInt(file)
  gamYear=ReadInt(file)
  gamMission=ReadInt(file)
  gamMissionAlbum=ReadInt(file)
  gamTarget=ReadInt(file)
  gamDeadline=ReadInt(file)
  For date=1 To 48
   gamSchedule(date)=ReadInt(file)
   gamVenue(date)=ReadInt(file)
   gamAttendance(date)=ReadInt(file)
   gamSet(date)=ReadInt(file)
   gamPopResult(date)=ReadInt(file)
   gamArtResult(date)=ReadInt(file)
   gamResult(date)=ReadInt(file)
   gamCourtChar(date)=ReadInt(file)
   gamCourtTopic(date)=ReadInt(file)
   For count=1 To 20
    negVenueAvailable(count,date)=ReadInt(file)
   Next
  Next
  ;agreements  
  For count=1 To 50
   gamAgreement(count)=ReadInt(file)
  Next
  ;interactions
  For char=1 To optCharLim
   gamNegotiated(char)=ReadInt(file)
  Next
  ;library
  gamAlbum=ReadInt(file)
  For album=1 To 10
   albumProducing(album)=ReadInt(file)
   albumProduced(album)=ReadInt(file)
   albumRelease(album)=ReadInt(file)
   albumTitle$(album)=ReadString(file)
   albumSource(album)=ReadInt(file) 
   albumState(album)=ReadInt(file) 
   albumPopValue(album)=ReadInt(file) 
   albumArtValue(album)=ReadInt(file) 
   albumSales(album)=ReadInt(file) 
   For song=1 To 14
    songTitle$(album,song)=ReadString(file)
    songPop(album,song)=ReadInt(file)
    songArt(album,song)=ReadInt(file)
    songStyle(album,song)=ReadInt(file)
    songTone(album,song)=ReadInt(file)
    songState(album,song)=ReadInt(file)
    songPopValue(album,song)=ReadInt(file)
    songArtValue(album,song)=ReadInt(file)
    songSales(album,song)=ReadInt(file)
   Next
  Next
  ;charts
  For count=1 To 20
   chartList(count)=ReadInt(file)
   chartOldList(count)=ReadInt(file)
  Next
  For count=1 To 50
   chartChar(count)=ReadInt(file)
   chartTitle$(count)=ReadString(file)
   chartPopValue(count)=ReadInt(file)
   chartArtValue(count)=ReadInt(file)
   chartSales(count)=ReadInt(file)
   chartRank(count)=ReadInt(file)
   chartOldRank(count)=ReadInt(file)
  Next
 CloseFile(file)
End Function

;LOAD ALBUM COVERS
Function LoadAlbumCovers(directory)
 For album=1 To 10
  albumPhoto(album)=LoadImage("Data/Slot0"+directory+"/Album Covers/Album"+Dig$(album,10)+".JPG")
  MaskImage albumPhoto(album),255,0,255
 Next
End Function

;SAVE ALBUM COVERS
Function SaveAlbumCovers(directory)
 For album=1 To 10
  SaveImage(albumPhoto(album),"Data/Slot0"+directory+"/Album Covers/Album"+Dig$(album,10)+".JPG")
 Next
End Function

;------------------------------------------------------------------------
;////////////////////////////// WORLD ///////////////////////////////////
;------------------------------------------------------------------------

;SAVE WORLD
Function SaveWorld(directory)
 If directory<0 Then file=WriteFile("Data/Backup/World.dat")
 If directory=>0 Then file=WriteFile("Data/Slot0"+directory+"/World.dat") 
  ;universal
  WriteInt file,no_chars
  For cyc=1 To 6
   ;status
   WriteString file,fedName$(cyc)
   WriteInt file,fedBank(cyc)
   WriteInt file,fedPopularity(cyc)
   WriteInt file,fedReputation(cyc)
   WriteInt file,fedOldPopularity(cyc)
   WriteInt file,fedOldReputation(cyc) 
   ;roster
   WriteInt file,fedBooker(cyc)
   WriteInt file,fedSize(cyc)
   For count=1 To 50
    WriteInt file,fedRoster(cyc,count)
   Next
   ;rankings
   WriteInt file,fedList(cyc)
   WriteInt file,fedOldList(cyc)
   WriteInt file,fedRanked(cyc)
   WriteInt file,fedOldRanked(cyc)
  Next
 CloseFile(file)
End Function

;LOAD WORLD
Function LoadWorld(directory)
 If directory<0 Then file=ReadFile("Data/Backup/World.dat")
 If directory=>0 Then file=ReadFile("Data/Slot0"+directory+"/World.dat")
  ;universal
  no_chars=ReadInt(file)
  For cyc=1 To 6
   ;status
   fedName$(cyc)=ReadString(file)
   fedBank(cyc)=ReadInt(file)
   fedPopularity(cyc)=ReadInt(file)
   fedReputation(cyc)=ReadInt(file)
   fedOldPopularity(cyc)=ReadInt(file)
   fedOldReputation(cyc)=ReadInt(file) 
   ;roster
   fedBooker(cyc)=ReadInt(file)
   fedSize(cyc)=ReadInt(file)
   For count=1 To 50
    fedRoster(cyc,count)=ReadInt(file)
   Next
   ;rankings
   fedList(cyc)=ReadInt(file)
   fedOldList(cyc)=ReadInt(file)
   fedRanked(cyc)=ReadInt(file)
   fedOldRanked(cyc)=ReadInt(file)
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
   WriteString file,charBandName$(char)
   WriteInt file,charBand(char)
   For count=1 To 5
    WriteInt file,charRoster(char,count)
   Next
   WriteInt file,charRole(char)
   WriteInt file,charPhotoR(char)
   WriteInt file,charPhotoG(char)
   WriteInt file,charPhotoB(char)
   ;attributes
   WriteInt file,charPopularity(char)
   WriteInt file,charReputation(char)
   WriteInt file,charAttitude(char)
   WriteInt file,charHappiness(char)
   WriteInt file,charProduce(char)
   WriteInt file,charWriting(char)
   WriteInt file,charPerform(char)
   WriteInt file,charTalent(char)
   WriteInt file,charOldPopularity(char)
   WriteInt file,charOldReputation(char)
   WriteInt file,charOldAttitude(char)
   WriteInt file,charOldHappiness(char)
   WriteInt file,charOldProduce(char)
   WriteInt file,charOldWriting(char)
   WriteInt file,charOldPerform(char)
   WriteInt file,charOldTalent(char)
   ;build
   WriteInt file,charAge(char)
   WriteInt file,charHeight(char)
   WriteInt file,charBuild(char)
   WriteInt file,charEyes(char)
   WriteInt file,charHatStyle(char)
   WriteInt file,charHat(char)
   WriteInt file,charSpecs(char)
   WriteInt file,charAccessory(char)
   WriteInt file,charInstrument(char)
   ;clothing
   WriteInt file,charHairStyle(char)
   WriteInt file,charHair(char)
   WriteInt file,charFace(char)
   WriteInt file,charBody(char)
   WriteInt file,charArms(char)
   WriteInt file,charShorts(char)
   WriteInt file,charLegs(char)
   WriteInt file,charShoes(char)
   WriteInt file,charBaggy(char)
   ;career status
   WriteInt file,charFed(char)
   For count=0 To 6
    WriteInt file,charExperience(char,count)
   Next
   WriteInt file,charWorth(char)
   WriteInt file,charContract(char)
   For count=1 To 3
    WriteInt file,charRoyalties(char,count)
   Next
   WriteInt file,charVacant(char)
   ;agreements
   For count=1 To 48
    WriteInt file,charAgreement(char,count) 
   Next
   WriteInt file,charBeard(char)
   WriteInt file,charHands(char)
   ;relationships
   WriteInt file,charTradeReaction(char)
   For count=1 To optCharLim
    WriteInt file,charRelationship(char,count) 
   Next
  CloseFile(file)
End Function

;LOAD ALL CHARACTERS
Function LoadChars(directory)
 ;restore individual data
 For char=1 To no_chars
  LoadChar(char,directory)
 Next 
 ;confirm feds
 For f=1 To 6
  For count=1 To fedSize(f)
   charFed(fedRoster(f,count))=f
  Next
 Next
 ;check limits
 For char=1 To no_chars
  CheckLimits(char)
 Next
End Function

;LOAD INDIVIDUAL CHARACTER
Function LoadChar(char,directory)
  If directory<0 Then file=ReadFile("Data/Backup/Character"+Dig$(char,100)+".dat") 
  If directory=>0 Then file=ReadFile("Data/Slot0"+directory+"/Character"+Dig$(char,100)+".dat")
   ;profile 
   charName$(char)=ReadString(file)
   charBandName$(char)=ReadString(file)
   charBand(char)=ReadInt(file)
   For count=1 To 5
    charRoster(char,count)=ReadInt(file)
   Next
   charRole(char)=ReadInt(file)
   charPhotoR(char)=ReadInt(file)
   charPhotoG(char)=ReadInt(file)
   charPhotoB(char)=ReadInt(file)
   ;attributes
   charPopularity(char)=ReadInt(file)
   charReputation(char)=ReadInt(file)
   charAttitude(char)=ReadInt(file)
   charHappiness(char)=ReadInt(file)
   charProduce(char)=ReadInt(file)
   charWriting(char)=ReadInt(file)
   charPerform(char)=ReadInt(file)
   charTalent(char)=ReadInt(file)
   charOldPopularity(char)=ReadInt(file)
   charOldReputation(char)=ReadInt(file)
   charOldAttitude(char)=ReadInt(file)
   charOldHappiness(char)=ReadInt(file)
   charOldProduce(char)=ReadInt(file)
   charOldWriting(char)=ReadInt(file)
   charOldPerform(char)=ReadInt(file)
   charOldTalent(char)=ReadInt(file)
   ;build
   charAge(char)=ReadInt(file)
   charHeight(char)=ReadInt(file)
   charBuild(char)=ReadInt(file)
   charEyes(char)=ReadInt(file)
   charHatStyle(char)=ReadInt(file)
   charHat(char)=ReadInt(file)
   charSpecs(char)=ReadInt(file)
   charAccessory(char)=ReadInt(file)
   charInstrument(char)=ReadInt(file)
   ;clothing
   charHairStyle(char)=ReadInt(file)
   charHair(char)=ReadInt(file)
   charFace(char)=ReadInt(file)
   charBody(char)=ReadInt(file)
   charArms(char)=ReadInt(file)
   charShorts(char)=ReadInt(file)
   charLegs(char)=ReadInt(file)
   charShoes(char)=ReadInt(file)
   charBaggy(char)=ReadInt(file)
   ;career status
   charFed(char)=ReadInt(file)
   For count=0 To 6
    charExperience(char,count)=ReadInt(file)
   Next
   charWorth(char)=ReadInt(file)
   charContract(char)=ReadInt(file)
   For count=1 To 3
    charRoyalties(char,count)=ReadInt(file)
   Next
   charVacant(char)=ReadInt(file)
   ;agreements
   For count=1 To 48
    charAgreement(char,count)=ReadInt(file) 
   Next
   charBeard(char)=ReadInt(file)
   charHands(char)=ReadInt(file)
   If charHands(char)=0 Then charHands(char)=1
   ;relationships
   charTradeReaction(char)=ReadInt(file)
   For count=1 To optCharLim
    charRelationship(char,count)=ReadInt(file) 
   Next
  CloseFile(file)
End Function

;LOAD PHOTOS
Function LoadPhotos(directory)
 For char=0 To no_chars
  ;Loader("Please Wait","Loading Portrait "+char+" of "+no_chars)
  filer$="Data/Backup/Portraits/"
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
 If charBand(char)<0 Then charBand(char)=no_chars
 If charBand(char)>no_chars Then charBand(char)=0
 If charRole(char)<0 Then charRole(char)=no_roles
 If charRole(char)>no_roles Then charRole(char)=0
 ;attributes
 If charPopularity(char)<30 Then charPopularity(char)=30
 If charPopularity(char)>99 Then charPopularity(char)=99
 If charReputation(char)<30 Then charReputation(char)=30
 If charReputation(char)>99 Then charReputation(char)=99
 If charAttitude(char)<30 Then charAttitude(char)=30
 If charAttitude(char)>99 Then charAttitude(char)=99
 If charHappiness(char)<30 Then charHappiness(char)=30
 If charHappiness(char)>99 Then charHappiness(char)=99
 If charProduce(char)<30 Then charProduce(char)=30
 If charProduce(char)>99 Then charProduce(char)=99
 If charWriting(char)<30 Then charWriting(char)=30
 If charWriting(char)>99 Then charWriting(char)=99
 If charPerform(char)<30 Then charPerform(char)=30
 If charPerform(char)>99 Then charPerform(char)=99 
 If charTalent(char)<30 Then charTalent(char)=30
 If charTalent(char)>99 Then charTalent(char)=99 
 ;build
 If charAge(char)<12 Then charAge(char)=12
 If charAge(char)>75 Then charAge(char)=75
 If charHeight(char)<0 Then charHeight(char)=0
 If charHeight(char)>24 Then charHeight(char)=24
 If charBuild(char)<0 Then charBuild(char)=no_models
 If charBuild(char)>no_models Then charBuild(char)=0 
 If charEyes(char)<1 Then charEyes(char)=3
 If charEyes(char)>3 Then charEyes(char)=1
 If charHatStyle(char)<0 Then charHatStyle(char)=no_hatstyles
 If charHatStyle(char)>no_hatstyles Then charHatStyle(char)=0
 If charHat(char)<1 Then charHat(char)=no_hats
 If charHat(char)>no_hats Then charHat(char)=1 
 If charSpecs(char)<0 Then charSpecs(char)=no_specs
 If charSpecs(char)>no_specs Then charSpecs(char)=0 
 If charAccessory(char)<0 Then charAccessory(char)=no_accessories
 If charAccessory(char)>no_accessories Then charAccessory(char)=0 
 If charInstrument(char)<1 Then charInstrument(char)=no_guitars
 If charInstrument(char)>no_guitars Then charInstrument(char)=1 
 ;costumes
 If charHairStyle(char)<0 Then charHairStyle(char)=no_hairstyles
 If charHairStyle(char)>no_hairstyles Then charHairStyle(char)=0 
 If charHair(char)<1 Then charHair(char)=no_hairs
 If charHair(char)>no_hairs Then charHair(char)=1	
 If charFace(char)<1 Then charFace(char)=no_faces
 If charFace(char)>no_faces Then charFace(char)=1
 If charBeard(char)<0 Then charBeard(char)=no_beards
 If charBeard(char)>no_beards Then charBeard(char)=0 
 If charBody(char)<1 Then charBody(char)=no_bodies
 If charBody(char)>no_bodies Then charBody(char)=1
 If charArms(char)<1 Then charArms(char)=no_arms
 If charArms(char)>no_arms Then charArms(char)=1
 If charHands(char)<1 Then charHands(char)=no_hands
 If charHands(char)>no_hands Then charHands(char)=1
 If charShorts(char)<0 Then charShorts(char)=no_legs
 If charShorts(char)>no_legs Then charShorts(char)=0
 If charLegs(char)<1 Then charLegs(char)=no_legs
 If charLegs(char)>no_legs Then charLegs(char)=1
 If charShoes(char)<1 Then charShoes(char)=no_legs
 If charShoes(char)>no_legs Then charShoes(char)=1 
 If charBaggy(char)<0 Then charBaggy(char)=3
 If charBaggy(char)>3 Then charBaggy(char)=0
End Function

;COPY CHARACTER DATA
Function CopyChar(source,target)
 ;profile
 charName$(target)=charName$(source)
 charBandName$(target)=charBandName$(source)
 charBand(target)=charBand(source)
 charRole(target)=charRole(source)
 ;attributes
 charPopularity(target)=charPopularity(source)
 charReputation(target)=charReputation(source)
 charAttitude(target)=charAttitude(source) 
 charHappiness(target)=charHappiness(source)
 charProduce(target)=charProduce(source)
 charWriting(target)=charWriting(source)
 charPerform(target)=charPerform(source)
 charTalent(target)=charTalent(source) 
 ;build
 charAge(target)=charAge(source)
 charHeight(target)=charHeight(source)
 charBuild(target)=charBuild(source)
 charEyes(target)=charEyes(source)
 charHatStyle(target)=charHatStyle(source)
 charHat(target)=charHat(source)
 charSpecs(target)=charSpecs(source)
 charAccessory(target)=charAccessory(source)
 charInstrument(target)=charInstrument(source)
 ;costumes
 charHairStyle(target)=charHairStyle(source)
 charHair(target)=charHair(source)
 charFace(target)=charFace(source)
 charBeard(target)=charBeard(source) 
 charBody(target)=charBody(source)
 charArms(target)=charArms(source)
 charHands(target)=charHands(source)
 charShorts(target)=charShorts(source)
 charLegs(target)=charLegs(source)
 charShoes(target)=charShoes(source)
 charBaggy(target)=charBaggy(source)
End Function

;MOVE INDIVIDUAL CHARACTER
Function MoveChar(char,target)
 If charFed(char)<>target And fedSize(target)<optRosterLim
  ;queue reactions
  If game=1 Then FindTradeReactions(char,target) 
  ;find spot in current roster
  source=charFed(char)
  spot=0
  For count=1 To fedSize(source)
   If spot=0 And fedRoster(source,count)=char Then spot=count
  Next
  ;delete from source roster
  For count=spot To fedSize(source)-1
   fedRoster(source,count)=fedRoster(source,count+1)
  Next
  fedSize(source)=fedSize(source)-1
  ;add to target roster
  fedSize(target)=fedSize(target)+1
  fedRoster(target,fedSize(target))=char
  charFed(char)=target
  ;adjust costume
  If charBody(char)=>27 And charBody(char)=<32
   charBody(char)=26+target 
   If charBody(char)=27 Or charBody(char)=28 Or charBody(char)=32
    If charArms(char)=>11 And charArms(char)=<17 Then charArms(char)=8
   Else
    If charArms(char)=>8 And charArms(char)=<10 Then charArms(char)=11
   EndIf
  EndIf
  ;negate missions
  If game=1 And char=gamChar Then gamMission=0
 EndIf
End Function

;MOVE WHOLE BAND
Function MoveBand(band,target)
 For count=1 To 5
  char=charRoster(band,count)
  If char>0 And charFed(char)<>target
   If fedSize(target)<optRosterLim
    ;execute move
    MoveChar(char,target)
   Else 
    ;leave behind
    oldBand=charBand(char)
    LeaveBand(char)
    If oldBand=char Then ReconstructBand(oldBand)
   EndIf
  EndIf
 Next
End Function

;JOIN BAND
Function JoinBand(char,band)
 If BandSize(band)<5 Or char=band
  ;leave current band
  oldBand=charBand(char) 
  LeaveBand(char)
  If oldBand=char Then ReconstructBand(oldBand)
  ;switch rosters
  If charFed(char)<>charFed(band) Then MoveChar(char,charFed(band))
  ;add to new band
  If FindInBand(char,band)=0
   For count=1 To 5
    If charRoster(band,count)=0 Then charRoster(band,count)=char : Exit
   Next
  EndIf
  charBand(char)=band
  ;stimulate host
  charBand(band)=band
 EndIf
End Function

;LEAVE BAND
Function LeaveBand(char)
 band=charBand(char)
 If band>0
  If band<>char
   For count=1 To 5
    If charRoster(band,count)=char Then charRoster(band,count)=0
   Next
  EndIf
  charBand(char)=0
 EndIf
End Function

;RECONSTRUCT BAND
Function ReconstructBand(band)
 If BandSize(band)>2
  ;continue with new leader
  leader=0
  For count=1 To 5
   char=charRoster(band,count)
   If char>0 And char<>band
    If leader=0 
     leader=char
     If Right$(charBandName$(band),7)<>"'s Band" Then charBandName$(char)=charBandName$(band)
     charBandName$(band)=charName$(band)+"'s Band"
    EndIf
    JoinBand(char,leader)
   EndIf
  Next
 Else
  ;completely disband
  For count=1 To 5
   char=charRoster(band,count)
   If char<>band Then LeaveBand(char)
  Next
 EndIf
End Function

;COUNT BAND SIZE
Function BandSize(band)
 value=0
 If band>0
  For count=1 To 5
   If charRoster(band,count)>0 Then value=value+1
  Next
 EndIf
 Return value
End Function

;FIND CHARACTER IN BAND
Function FindInBand(char,band)
 value=0
 For count=1 To 5
  If charRoster(band,count)=char Then value=count
 Next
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
  LoadAlbumCovers(slot) 
 EndIf
End Function