;//////////////////////////////////////////////////////////////////////////////
;------------------------------ POPSCENE: DATA -------------------------------
;//////////////////////////////////////////////////////////////////////////////

;//////////////// INIT CAREER ////////////////
Function InitCareer()
 ;career
 gamStar(slot)=saver
 For count=1 To 5
  gamChar(slot,count)=0
 Next
 gamFormation(slot)=4
 ;real-life schedule!
 gamWeek(slot)=1 : gamMonth(slot)=1
 weeker=Int(Left$(CurrentDate$(),2))
 If weeker=<7 Then gamWeek(slot)=1
 If weeker=>8 And weeker=<15 Then gamWeek(slot)=2
 If weeker=>16 And weeker=<23 Then gamWeek(slot)=3
 If weeker>23 Then gamWeek(slot)=4
 For count=1 To 12
  monther$=Mid$(CurrentDate$(),4,3)
  If monther$=Left$(textMonth$(count),3) Then gamMonth(slot)=count
 Next
 gamYear(slot)=Int(Right$(CurrentDate$(),4))
 ResetSchedule(1)
 ;finances
 gamBank(slot)=50000
 charContract(gamStar(slot))=0
 charRoyalsA(gamStar(slot))=20
 charRoyalsB(gamStar(slot))=50
 charRoyalsC(gamStar(slot))=100
 gamSales(slot)=0
 gamAttendance(slot)=0
 gamEndorsements(slot)=0
 gamExperience(slot)=0
 gamAwards(slot)=0
 gamMillionaire(slot)=0
 ;missions
 gamMission(slot)=0
 gamTarget(slot)=0
 gamDeadline(slot)=0
 ;albums
 For album=1 To 10
  albumProducing(slot,album)=0
  albumRelease(slot,album)=0
  albumTitle$(slot,album)="Album "+album
  albumSource(slot,album)=0
  albumState(slot,album)=0
  albumValue(slot,album)=0
  albumSales(slot,album)=0
  For count=1 To 15
   songTitle$(slot,album,count)="Track "+count
   songPop(slot,album,count)=1
   songArt(slot,album,count)=1
   songStyle(slot,album,count)=0
   songTone(slot,album,count)=3 
   songState(slot,album,count)=0
   songValue(slot,album,count)=0
   songSales(slot,album,count)=0
  Next
 Next
 ;charts
 For count=1 To 50
  If chartChar(slot,count)=gamStar(slot) Then chartValue(slot,count)=0
 Next
 ;begin 1st album
 gamAlbum(slot)=1
 albumProducing(slot,1)=1 
 albumState(slot,1)=1
 albumPhoto(slot,gamAlbum(slot))=LoadImage("Album Covers/Career0"+slot+"/Album"+Dig$(gamAlbum(slot),10)+".jpg")
 MaskImage albumPhoto(slot,gamAlbum(slot)),255,0,255
 ;init characterization
 For char=1 To no_chars
  If charBand(char)=gamStar(slot) Then charBand(char)=0
 Next
 charBand(gamStar(slot))=gamStar(slot)
 charBandSize(gamStar(slot))=1
 gamChar(slot,1)=gamStar(slot)
 ResetOldValues(gamStar(slot))
 ;save
 SaveProgress()
End Function

;/////////////////// ROSTERS ///////////////////
;SAVE WORLD
Function SaveWorld()
 fileout=WriteFile("Data/World.dat")
  WriteInt fileout,no_chars
  For cyc=1 To 6
   WriteString fileout,labName$(cyc)
   WriteInt fileout,labOwner(cyc)
   WriteInt fileout,labPop(cyc)
   WriteInt fileout,labRep(cyc)
   WriteInt fileout,labBank(cyc)
   For count=1 To 50
    WriteInt fileout,labRoster(cyc,count)
   Next
   WriteInt fileout,labSize(cyc)
   WriteInt fileout,labUnlocked(cyc)
  Next
  ;buffer
  For count=1 To 100
   WriteInt fileout,0
  Next
 CloseFile(fileout)
End Function

;LOAD WORLD
Function LoadWorld()
 If screen=7 Then filer$="Data/Backup" Else filer$="Data"
 filein=ReadFile(filer$+"/World.dat")
  no_chars=ReadInt(filein)
  For cyc=1 To 6
   labName$(cyc)=ReadString(filein)
   labOwner(cyc)=ReadInt(filein)
   labPop(cyc)=ReadInt(filein)
   labRep(cyc)=ReadInt(filein)
   labBank(cyc)=ReadInt(filein)
   For count=1 To 50
    labRoster(cyc,count)=ReadInt(filein)
   Next
   labSize(cyc)=ReadInt(filein)
   If screen<>7 Then labUnlocked(cyc)=ReadInt(filein)
   If screen=7 Then void=ReadInt(filein)
  Next
 CloseFile(filein)
End Function

;///////////////// PROGRESS ///////////////////////
;SAVE PROGRESS
Function SaveProgress()
 fileout=WriteFile("Data/Progress.dat")
  For cyc=1 To 3
   ;career data
   WriteInt fileout,gamStar(cyc)
   For char=1 To 5
    WriteInt fileout,gamChar(cyc,char)
   Next
   WriteInt fileout,gamFormation(cyc)
   ;schedule data
   WriteInt fileout,gamWeek(cyc)
   WriteInt fileout,gamMonth(cyc)
   WriteInt fileout,gamYear(cyc)
   For count=1 To 48
    WriteInt fileout,gamSchedule(cyc,count)
    WriteInt fileout,gamLocation(cyc,count)
    WriteInt fileout,gamCommitment(cyc,count)
   Next 
   ;finances
   WriteInt fileout,gamBank(cyc)
   WriteInt fileout,gamSales(cyc)
   WriteInt fileout,gamAttendance(cyc)
   WriteInt fileout,gamEndorsements(cyc)
   WriteInt fileout,gamExperience(cyc)
   WriteInt fileout,gamAwards(cyc)
   WriteInt fileout,gamMillionaire(cyc)
   WriteInt fileout,gamSongSold(cyc)
   ;missions
   WriteInt fileout,gamMission(cyc)
   WriteInt fileout,gamTarget(cyc)
   WriteInt fileout,gamDeadline(cyc)
   ;album data
   WriteInt fileout,gamAlbum(cyc)
   For album=1 To 10
    WriteInt fileout,albumProducing(cyc,album)
    WriteInt fileout,albumRelease(cyc,album)
    WriteString fileout,albumTitle$(cyc,album)
    WriteInt fileout,albumSource(cyc,album)
    WriteInt fileout,albumState(cyc,album)
    WriteInt fileout,albumValue(cyc,album)
    WriteInt fileout,albumSales(cyc,album)
    For count=1 To 15
     WriteString fileout,songTitle$(cyc,album,count)
     WriteInt fileout,songPop(cyc,album,count)
     WriteInt fileout,songArt(cyc,album,count)
     WriteInt fileout,songStyle(cyc,album,count)
     WriteInt fileout,songTone(cyc,album,count)     
     WriteInt fileout,songState(cyc,album,count)
     WriteInt fileout,songValue(cyc,album,count)
     WriteInt fileout,songSales(cyc,album,count)
    Next
   Next
   ;charts
   For count=1 To 50
    WriteInt fileout,chartChar(cyc,count)
    WriteString fileout,chartSong$(cyc,count)
    WriteInt fileout,chartValue(cyc,count)
    WriteInt fileout,chartSales(cyc,count)
    WriteInt fileout,chartPos(cyc,count)
    WriteInt fileout,chartOldPos(cyc,count)
   Next
  Next
 CloseFile(fileout)
End Function

;LOAD PROGRESS
Function LoadProgress()
 filein=ReadFile("Data/Progress.dat")
  For cyc=1 To 3
   ;career data
   gamStar(cyc)=ReadInt(filein)
   For char=1 To 5
    gamChar(cyc,char)=ReadInt(filein)
   Next
   gamFormation(cyc)=ReadInt(filein)
   ;schedule data
   gamWeek(cyc)=ReadInt(filein)
   gamMonth(cyc)=ReadInt(filein)
   gamYear(cyc)=ReadInt(filein)
   For count=1 To 48
    gamSchedule(cyc,count)=ReadInt(filein)
    gamLocation(cyc,count)=ReadInt(filein)
    gamCommitment(cyc,count)=ReadInt(filein)
   Next
   ;finances
   gamBank(cyc)=ReadInt(filein)
   gamSales(cyc)=ReadInt(filein)
   gamAttendance(cyc)=ReadInt(filein)
   gamEndorsements(cyc)=ReadInt(filein)
   gamExperience(cyc)=ReadInt(filein)
   gamAwards(cyc)=ReadInt(filein)
   gamMillionaire(cyc)=ReadInt(filein)
   gamSongSold(cyc)=ReadInt(filein)
   ;missions
   gamMission(cyc)=ReadInt(filein)
   gamTarget(cyc)=ReadInt(filein)
   gamDeadline(cyc)=ReadInt(filein)
   ;album data
   gamAlbum(cyc)=ReadInt(filein)
   For album=1 To 10
    albumProducing(cyc,album)=ReadInt(filein)
    albumRelease(cyc,album)=ReadInt(filein)
    albumTitle$(cyc,album)=ReadString(filein)
    albumSource(cyc,album)=ReadInt(filein)
    albumState(cyc,album)=ReadInt(filein)
    albumValue(cyc,album)=ReadInt(filein)
    albumSales(cyc,album)=ReadInt(filein)
    For count=1 To 15
     songTitle$(cyc,album,count)=ReadString(filein)
     songPop(cyc,album,count)=ReadInt(filein)
     songArt(cyc,album,count)=ReadInt(filein)
     songStyle(cyc,album,count)=ReadInt(filein)
     songTone(cyc,album,count)=ReadInt(filein)
     songState(cyc,album,count)=ReadInt(filein)
     songValue(cyc,album,count)=ReadInt(filein)
     songSales(cyc,album,count)=ReadInt(filein)
    Next
   Next
   ;charts
   For count=1 To 50
    chartChar(cyc,count)=ReadInt(filein)
    chartSong$(cyc,count)=ReadString(filein)
    chartValue(cyc,count)=ReadInt(filein)
    chartSales(cyc,count)=ReadInt(filein)
    chartPos(cyc,count)=ReadInt(filein)
    chartOldPos(cyc,count)=ReadInt(filein)
   Next
  Next
 CloseFile(filein)
End Function

;///////////////// HALL OF FAME ///////////////////////
;SAVE HALL OF FAME
Function SaveLegends()
 fileout=WriteFile("Data/Legends.dat")
  For cyc=1 To 10
   WriteInt fileout,hallChar(cyc)
   WriteString fileout,hallName$(cyc)
   WriteInt fileout,hallLabel(cyc)
   WriteInt fileout,hallWealth(cyc)
   WriteInt fileout,hallExperience(cyc)
   WriteInt fileout,hallSingles(cyc)
   WriteInt fileout,hallAlbums(cyc)
   WriteInt fileout,hallAwards(cyc)
   WriteInt fileout,hallTalent(cyc)
  Next
 CloseFile(fileout)
End Function

;LOAD HALL OF FAME
Function LoadLegends()
 filein=ReadFile("Data/Legends.dat")
  For cyc=1 To 10
   hallChar(cyc)=ReadInt(filein)
   hallName$(cyc)=ReadString(filein)
   hallLabel(cyc)=ReadInt(filein)
   hallWealth(cyc)=ReadInt(filein)
   hallExperience(cyc)=ReadInt(filein)
   hallSingles(cyc)=ReadInt(filein)
   hallAlbums(cyc)=ReadInt(filein)
   hallAwards(cyc)=ReadInt(filein)
   hallTalent(cyc)=ReadInt(filein)
  Next
 CloseFile(filein)
End Function

;////////////////////////// CHARACTERS ///////////////////////////////////////////////

;LOAD PHOTOS
Function LoadPhotos()
 For loader=1 To no_chars
  charPhoto(loader)=LoadImage("Data/Portraits/Photo"+Dig$(loader,100)+".bmp")
  MaskImage charPhoto(loader),25,5,5 
 Next 
End Function

;LOAD CHARACTERS
Function LoadChars()
 For loader=1 To no_chars
  If screen=7 Then filer$="Data/Backup" Else filer$="Data"
  If CharBusy(loader)=0 Or screen<>7 ;only reset if not busy
  filein=ReadFile(filer$+"/Character"+Dig$(loader,100)+".dat")
   ;attributes
   charName$(loader)=ReadString(filein)
   charAge(loader)=ReadInt(filein) 
   charPop(loader)=ReadInt(filein)
   charRep(loader)=ReadInt(filein)
   charAtt(loader)=ReadInt(filein)
   charHap(loader)=ReadInt(filein)
   charPro(loader)=ReadInt(filein)
   charWri(loader)=ReadInt(filein)
   charPer(loader)=ReadInt(filein)
   charTal(loader)=ReadInt(filein)
   charLabel(loader)=ReadInt(filein)
   charFriend(loader)=ReadInt(filein)
   charEnemy(loader)=ReadInt(filein)
   charRole(loader)=ReadInt(filein)
   charEyes(loader)=ReadInt(filein)
   ;appearance
   charHeight(loader)=ReadInt(filein)
   charModel(loader)=ReadInt(filein)
   charHairStyle(loader)=ReadInt(filein)
   charHat(loader)=ReadInt(filein)
   charHatR(loader)=ReadInt(filein)
   charHatG(loader)=ReadInt(filein)
   charHatB(loader)=ReadInt(filein)
   charSpecs(loader)=ReadInt(filein)
   charSpecsR(loader)=ReadInt(filein)
   charSpecsG(loader)=ReadInt(filein)
   charSpecsB(loader)=ReadInt(filein)
   charHair(loader)=ReadInt(filein)
   charHairR(loader)=ReadInt(filein)
   charHairG(loader)=ReadInt(filein)
   charHairB(loader)=ReadInt(filein)
   charFace(loader)=ReadInt(filein)
   charFaceR(loader)=ReadInt(filein)
   charFaceG(loader)=ReadInt(filein)
   charFaceB(loader)=ReadInt(filein)
   charBody(loader)=ReadInt(filein)
   charBodyR(loader)=ReadInt(filein)
   charBodyG(loader)=ReadInt(filein)
   charBodyB(loader)=ReadInt(filein)
   charArms(loader)=ReadInt(filein)
   charArmsR(loader)=ReadInt(filein)
   charArmsG(loader)=ReadInt(filein)
   charArmsB(loader)=ReadInt(filein)
   charLegs(loader)=ReadInt(filein)
   charLegsR(loader)=ReadInt(filein)
   charLegsG(loader)=ReadInt(filein)
   charLegsB(loader)=ReadInt(filein)
   ;additional
   charBand(loader)=ReadInt(filein) 
   charBandName$(loader)=ReadString(filein)
   charContract(loader)=ReadInt(filein)
   charRoyalsA(loader)=ReadInt(filein)
   charRoyalsB(loader)=ReadInt(filein)
   charRoyalsC(loader)=ReadInt(filein)
   charVacant(loader)=ReadInt(filein)
   charGuitar(loader)=ReadInt(filein)
   ;old values
   charOldPop(loader)=ReadInt(filein)
   charOldRep(loader)=ReadInt(filein)
   charOldAtt(loader)=ReadInt(filein)
   charOldHap(loader)=ReadInt(filein)
   charOldPro(loader)=ReadInt(filein)
   charOldWri(loader)=ReadInt(filein)
   charOldPer(loader)=ReadInt(filein)
   charOldTal(loader)=ReadInt(filein)
   charVariable(loader)=ReadInt(filein)
  CloseFile(filein)
  CheckLimits(loader)
  EndIf ;if not exempt from reset
 Next
 ;EXTRA CHECKS
 For loader=1 To no_chars
  ;confirm label
  For cyc=1 To 6
   For count=1 To labSize(cyc)
    If labRoster(cyc,count)=loader Then charLabel(loader)=cyc
   Next
  Next
  ;confirm band sizes
  charBandSize(loader)=GetBandSize(loader)
 Next
End Function

;SAVE CHARACTERS
Function SaveChars()
 For saver=1 To no_chars
  CheckLimits(saver)
  fileout=WriteFile("Data/Character"+Dig$(saver,100)+".dat")
   ;attributes
   WriteString fileout,charName$(saver)
   WriteInt fileout,charAge(saver) 
   WriteInt fileout,charPop(saver)
   WriteInt fileout,charRep(saver)
   WriteInt fileout,charAtt(saver)
   WriteInt fileout,charHap(saver)
   WriteInt fileout,charPro(saver)
   WriteInt fileout,charWri(saver)
   WriteInt fileout,charPer(saver)
   WriteInt fileout,charTal(saver)
   WriteInt fileout,charLabel(saver)
   WriteInt fileout,charFriend(saver)
   WriteInt fileout,charEnemy(saver)
   WriteInt fileout,charRole(saver)
   WriteInt fileout,charEyes(saver)
   ;appearance
   WriteInt fileout,charHeight(saver)
   WriteInt fileout,charModel(saver)
   WriteInt fileout,charHairStyle(saver)
   WriteInt fileout,charHat(saver)
   WriteInt fileout,charHatR(saver)
   WriteInt fileout,charHatG(saver)
   WriteInt fileout,charHatB(saver)
   WriteInt fileout,charSpecs(saver)
   WriteInt fileout,charSpecsR(saver)
   WriteInt fileout,charSpecsG(saver)
   WriteInt fileout,charSpecsB(saver)
   WriteInt fileout,charHair(saver)
   WriteInt fileout,charHairR(saver)
   WriteInt fileout,charHairG(saver)
   WriteInt fileout,charHairB(saver)
   WriteInt fileout,charFace(saver)
   WriteInt fileout,charFaceR(saver)
   WriteInt fileout,charFaceG(saver)
   WriteInt fileout,charFaceB(saver)
   WriteInt fileout,charBody(saver)
   WriteInt fileout,charBodyR(saver)
   WriteInt fileout,charBodyG(saver)
   WriteInt fileout,charBodyB(saver)
   WriteInt fileout,charArms(saver)
   WriteInt fileout,charArmsR(saver)
   WriteInt fileout,charArmsG(saver)
   WriteInt fileout,charArmsB(saver)
   WriteInt fileout,charLegs(saver)
   WriteInt fileout,charLegsR(saver)
   WriteInt fileout,charLegsG(saver)
   WriteInt fileout,charLegsB(saver)
   ;additional
   WriteInt fileout,charBand(saver)
   WriteString fileout,charBandName$(saver)
   WriteInt fileout,charContract(saver)
   WriteInt fileout,charRoyalsA(saver)
   WriteInt fileout,charRoyalsB(saver)
   WriteInt fileout,charRoyalsC(saver)
   WriteInt fileout,charVacant(saver)
   WriteInt fileout,charGuitar(saver)
   ;old values
   WriteInt fileout,charOldPop(saver)
   WriteInt fileout,charOldRep(saver)
   WriteInt fileout,charOldAtt(saver)
   WriteInt fileout,charOldHap(saver)
   WriteInt fileout,charOldPro(saver)
   WriteInt fileout,charOldWri(saver)
   WriteInt fileout,charOldPer(saver)
   WriteInt fileout,charOldTal(saver)
   ;additional
   WriteInt fileout,charVariable(saver)
   ;buffer
   For count=1 To 100
    WriteInt fileout,0
   Next
  CloseFile(fileout)
  ;fiddles
  charBandSize(saver)=GetBandSize(saver)
  If charBand(saver)<>saver Then charBandName$(saver)=charName$(saver)+"'s Band"
 Next
End Function

;//////////////////////////////// DATA FUNCTIONS ////////////////////////////////

;CHECK ATTRIBUTE/COSTUME LIMITS
Function CheckLimits(char)
 If charAge(char)<13 Then charAge(char)=13
 If charAge(char)>100 Then charAge(char)=100
 ;---------
 If charPop(char)<1 Then charPop(char)=1
 If charPop(char)>99 Then charPop(char)=99
 If charRep(char)<1 Then charRep(char)=1
 If charRep(char)>99 Then charRep(char)=99
 If charAtt(char)<1 Then charAtt(char)=1
 If charAtt(char)>99 Then charAtt(char)=99
 If charHap(char)<1 Then charHap(char)=1
 If charHap(char)>99 Then charHap(char)=99
 ;---------
 If charPro(char)<1 Then charPro(char)=1
 If charPro(char)>99 Then charPro(char)=99
 If charWri(char)<1 Then charWri(char)=1
 If charWri(char)>99 Then charWri(char)=99
 If charPer(char)<1 Then charPer(char)=1
 If charPer(char)>99 Then charPer(char)=99
 If charTal(char)<1 Then charTal(char)=1
 If charTal(char)>99 Then charTal(char)=99
 ;---------
 If charBand(char)<0 Then charBand(char)=no_chars
 If charBand(char)>no_chars Then charBand(char)=0
 If charEyes(char)<0 Then charEyes(char)=2
 If charEyes(char)>2 Then charEyes(char)=0
 If charFriend(char)<0 Then charFriend(char)=no_chars
 If charFriend(char)>no_chars Then charFriend(char)=0
 If charEnemy(char)<0 Then charEnemy(char)=no_chars
 If charEnemy(char)>no_chars Then charEnemy(char)=0
 If charRole(char)<0 Then charRole(char)=no_roles
 If charRole(char)>no_roles Then charRole(char)=0
 ;-------- APPEARANCE -------------------
 If charHeight(char)<0 Then charHeight(char)=0
 If charHeight(char)>23 Then charHeight(char)=23
 If charModel(char)<1 Then charModel(char)=no_models
 If charModel(char)>no_models Then charModel(char)=1
 If charHairStyle(char)<0 Then charHairStyle(char)=no_hstyles
 If charHairStyle(char)>no_hstyles Then charHairStyle(char)=0
 ;----------------------------
 If charHat(char)<0 Then charHat(char)=no_hats
 If charHat(char)>no_hats Then charHat(char)=0
 If charHatR(char)<0 Then charHatR(char)=0
 If charHatR(char)>255 Then charHatR(char)=255
 If charHatG(char)<0 Then charHatG(char)=0
 If charHatG(char)>255 Then charHatG(char)=255
 If charHatB(char)<0 Then charHatB(char)=0
 If charHatB(char)>255 Then charHatB(char)=255
 ;----------------------------
 If charSpecs(char)<0 Then charSpecs(char)=no_specs
 If charSpecs(char)>no_specs Then charSpecs(char)=0
 If charSpecsR(char)<0 Then charSpecsR(char)=0
 If charSpecsR(char)>255 Then charSpecsR(char)=255
 If charSpecsG(char)<0 Then charSpecsG(char)=0
 If charSpecsG(char)>255 Then charSpecsG(char)=255
 If charSpecsB(char)<0 Then charSpecsB(char)=0
 If charSpecsB(char)>255 Then charSpecsB(char)=255
 ;----------------------------
 If charHair(char)<1 Then charHair(char)=no_hairs
 If charHair(char)>no_hairs Then charHair(char)=1
 If charHairR(char)<0 Then charHairR(char)=0
 If charHairR(char)>255 Then charHairR(char)=255
 If charHairG(char)<0 Then charHairG(char)=0
 If charHairG(char)>255 Then charHairG(char)=255
 If charHairB(char)<0 Then charHairB(char)=0
 If charHairB(char)>255 Then charHairB(char)=255
 ;----------------------------
 If charFace(char)<1 Then charFace(char)=no_faces
 If charFace(char)>no_faces Then charFace(char)=1
 If charFaceR(char)<0 Then charFaceR(char)=0
 If charFaceR(char)>255 Then charFaceR(char)=255
 If charFaceG(char)<0 Then charFaceG(char)=0
 If charFaceG(char)>255 Then charFaceG(char)=255
 If charFaceB(char)<0 Then charFaceB(char)=0
 If charFaceB(char)>255 Then charFaceB(char)=255
 ;----------------------------
 If charBody(char)<1 Then charBody(char)=no_bodies
 If charBody(char)>no_bodies Then charBody(char)=1
 If charBodyR(char)<0 Then charBodyR(char)=0
 If charBodyR(char)>255 Then charBodyR(char)=255
 If charBodyG(char)<0 Then charBodyG(char)=0
 If charBodyG(char)>255 Then charBodyG(char)=255
 If charBodyB(char)<0 Then charBodyB(char)=0
 If charBodyB(char)>255 Then charBodyB(char)=255
 ;----------------------------
 If charArms(char)<1 Then charArms(char)=no_arms
 If charArms(char)>no_arms Then charArms(char)=1
 If charArmsR(char)<0 Then charArmsR(char)=0
 If charArmsR(char)>255 Then charArmsR(char)=255
 If charArmsG(char)<0 Then charArmsG(char)=0
 If charArmsG(char)>255 Then charArmsG(char)=255
 If charArmsB(char)<0 Then charArmsB(char)=0
 If charArmsB(char)>255 Then charArmsB(char)=255
 ;----------------------------
 If charLegs(char)<1 Then charLegs(char)=no_legs
 If charLegs(char)>no_legs Then charLegs(char)=1
 If charLegsR(char)<0 Then charLegsR(char)=0
 If charLegsR(char)>255 Then charLegsR(char)=255
 If charLegsG(char)<0 Then charLegsG(char)=0
 If charLegsG(char)>255 Then charLegsG(char)=255
 If charLegsB(char)<0 Then charLegsB(char)=0
 If charLegsB(char)>255 Then charLegsB(char)=255
 ;---------------------------
 If charGuitar(char)<1 Then charGuitar(char)=no_guitars
 If charGuitar(char)>no_guitars Then charGuitar(char)=1
End Function

;COPY CHARACTER DATA
Function CopyChar(source,target)
 ;attributes
 charName$(target)=charName$(source)
 charAge(target)=charAge(source)
 charPop(target)=charPop(source)
 charRep(target)=charRep(source)
 charAtt(target)=charAtt(source)
 charHap(target)=charHap(source)
 charPro(target)=charPro(source)
 charWri(target)=charWri(source)
 charPer(target)=charPer(source)
 charTal(target)=charTal(source) 
 charEyes(target)=charEyes(source)
 charFriend(target)=charFriend(source)
 charEnemy(target)=charEnemy(source)
 charRole(target)=charRole(source)
 ;appearance
 charHeight(target)=charHeight(source)
 charModel(target)=charModel(source)
 charHairStyle(target)=charHairStyle(source)
 charHat(target)=charHat(source)
 charHatR(target)=charHatR(source)
 charHatG(target)=charHatG(source)
 charHatB(target)=charHatB(source)
 charSpecs(target)=charSpecs(source)
 charSpecsR(target)=charSpecsR(source)
 charSpecsG(target)=charSpecsG(source)
 charSpecsB(target)=charSpecsB(source) 
 charHair(target)=charHair(source)
 charHairR(target)=charHairR(source)
 charHairG(target)=charHairG(source)
 charHairB(target)=charHairB(source)
 charFace(target)=charFace(source)
 charFaceR(target)=charFaceR(source)
 charFaceG(target)=charFaceG(source)
 charFaceB(target)=charFaceB(source)
 charBody(target)=charBody(source)
 charBodyR(target)=charBodyR(source)
 charBodyG(target)=charBodyG(source)
 charBodyB(target)=charBodyB(source)
 charArms(target)=charArms(source)
 charArmsR(target)=charArmsR(source)
 charArmsG(target)=charArmsG(source)
 charArmsB(target)=charArmsB(source)
 charLegs(target)=charLegs(source)
 charLegsR(target)=charLegsR(source)
 charLegsG(target)=charLegsG(source)
 charLegsB(target)=charLegsB(source)
 charGuitar(target)=charGuitar(source)
End Function

;CALCULATE BAND SIZE
Function GetBandSize(band)
 value=0
 For count=1 To labSize(charLabel(band))
  char=labRoster(charLabel(band),count)
  If charBand(char)=band Then value=value+1
 Next
 Return value
End Function

;RECONSTRUCT BAND
Function ReconstructBand(band)
 ;continue with new leader
 If charBandSize(band)>2
  leader=0
  For count=1 To labSize(charLabel(band))
   char=labRoster(charLabel(band),count)
   If char<>band And charBand(char)=band 
    If leader=0 Then leader=char : charBandName$(char)=charBandName$(band)
    charBand(char)=leader
   EndIf
  Next
 EndIf
 ;completely disband
 If charBandSize(band)=<2
  For count=1 To labSize(charLabel(band))
   char=labRoster(charLabel(band),count)
   If charBand(char)=band Then charBand(char)=0
  Next
 EndIf
End Function

;CHARACTER TIED UP IN CAREER?
Function CharBusy(char)
 value=0
 ;tied to a career?
 For cyc=1 To 3
  For count=1 To 5
   If gamChar(cyc,count)=char Then value=1
  Next
 Next
 ;unavailable boss?
 If game=1 And screenAgenda=5 And char=labOwner(label) Then value=1
 ;novelty characters
 ;If game=1
  ;If char=73 Or char=74 Or char=75 Then value=1
 ;EndIf
 Return value
End Function

;UPDATE BAND VALUES
Function UpdateBandValues()
 gamPop=AssessPop() : gamRep=AssessRep()
 gamAtt=AssessAtt() : gamHap=AssessHap()
 gamPro=AssessPro() : gamWri=AssessWri()
 gamPer=AssessPer() : gamTal=AssessTal()
End Function

;GET WORKING POPULARITY
Function AssessPop()
 value=0
 ;find average
 total=0 : members=0
 For count=1 To 5
  char=gamChar(slot,count)
  If char>0 And charRole(char)>0 And charVacant(char)=0 Then total=total+charPop(char) : members=members+1
 Next
 If members=0 Then total=charPop(gamStar(slot)) : members=1
 value=total/members
 Return value
End Function

;GET WORKING REPUTATION
Function AssessRep()
 value=0
 ;find average
 total=0 : members=0
 For count=1 To 5
  char=gamChar(slot,count)
  If char>0 And charRole(char)>0 And charVacant(char)=0 Then total=total+charRep(char) : members=members+1
 Next
 If members=0 Then total=charRep(gamStar(slot)) : members=1
 value=total/members
 Return value
End Function

;GET WORKING ATTITUDE
Function AssessAtt()
 value=0
 ;find average
 total=0 : members=0
 For count=1 To 5
  char=gamChar(slot,count)
  If char>0 And charVacant(char)=0 Then total=total+charAtt(char) : members=members+1
 Next
 If members=0 Then total=charAtt(gamStar(slot)) : members=1
 value=total/members
 Return value
End Function

;GET WORKING HAPPINESS
Function AssessHap()
 value=0
 ;find average
 total=0 : members=0
 For count=1 To 5
  char=gamChar(slot,count)
  If char>0 And charVacant(char)=0 Then total=total+charHap(char) : members=members+1
 Next
 If members=0 Then total=charHap(gamStar(slot)) : members=1
 value=total/members
 Return value
End Function

;GET WORKING PRODUCTION
Function AssessPro()
 value=0
 ;find dedicated producers
 producers=0
 For count=1 To 5
  char=gamChar(slot,count)
  If charRole(char)=0 And charVacant(char)=0 Then producers=1
 Next
 ;find best producer in band
 If producers=1
  leader=0 : charPro(0)=0
  For count=1 To 5
   char=gamChar(slot,count)
   If char>0 And charRole(char)=0 And charVacant(char)=0 And charPro(char)>charPro(leader)
    leader=char
   EndIf
  Next
  If leader=0 Then leader=gamStar(slot)
  value=charPro(leader)
 EndIf
 ;find average produce
 If producers=0
  total=0 : members=0
  For count=1 To 5
   char=gamChar(slot,count)
   If char>0 And charRole(char)>0 And charVacant(char)=0 Then total=total+charPro(char) : members=members+1
  Next
  If members=0 Then total=charPro(gamStar(slot)) : members=1
  value=total/members
 EndIf
 Return value
End Function

;GET WORKING WRITING
Function AssessWri()
 value=0
 ;find dedicated producers
 producers=0
 For count=1 To 5
  char=gamChar(slot,count)
  If charRole(char)=0 And charVacant(char)=0 Then producers=1
 Next
 ;find best producer in band
 If producers=1
  leader=0 : charWri(0)=0
  For count=1 To 5
   char=gamChar(slot,count)
   If char>0 And charRole(char)=0 And charVacant(char)=0 And charWri(char)>charWri(leader)
    leader=char
   EndIf
  Next
  If leader=0 Then leader=gamStar(slot)
  value=charWri(leader)
 EndIf
 ;find average produce
 If producers=0
  total=0 : members=0
  For count=1 To 5
   char=gamChar(slot,count)
   If char>0 And charRole(char)>0 And charVacant(char)=0 Then total=total+charWri(char) : members=members+1
  Next
  If members=0 Then total=charWri(gamStar(slot)) : members=1
  value=total/members
 EndIf
 Return value
End Function

;GET WORKING PERFORMANCE
Function AssessPer()
 value=0
 ;find best in band
 leader=0 : charPer(0)=0
 For count=1 To 5
  char=gamChar(slot,count)
  If char>0 And charRole(char)>0 And charVacant(char)=0 And charPer(char)>charPer(leader)
   leader=char
  EndIf
 Next
 If leader=0 Then leader=gamStar(slot)
 value=charPer(leader)
 Return value
End Function

;GET WORKING TALENT
Function AssessTal()
 value=0
 ;find best in band
 leader=0 : charTal(0)=0
 For count=1 To 5
  char=gamChar(slot,count)
  If char>0 And charRole(char)>0 And charVacant(char)=0 And charTal(char)>charTal(leader)
   leader=char
  EndIf
 Next
 If leader=0 Then leader=gamStar(slot)
 value=charTal(leader)
 Return value
End Function

;//////////////////////// GENERAL FUNCTIONS /////////////////////////////////////////

;CALCULATE 1'000'000 FIGURE
Function GetFigure$(value)
  minus=0
  If value<0 Then minus=1 : value=value-(value*2)
  ;get segments
  hundreds=0 : thousands=0 : millions=0
  millions=value/1000000
  If millions<0 Then millions=0
  thousands=(value-(millions*1000000))/1000
  If thousands<0 Then thousands=0
  hundreds=value-((millions*1000000)+(thousands*1000))
  If hundreds<0 Then hundreds=0
  ;piece together
  hun$=hundreds
  If thousands>0 Then tho$=thousands Else tho$=""
  If millions>0 Then mil$=millions Else mil$=""
  If (thousands>0 Or millions>0) Then hun$="'"+hundreds
  If (thousands>0 Or millions>0) And hundreds<100 Then hun$="'0"+hundreds
  If (thousands>0 Or millions>0) And hundreds<10 Then hun$="'00"+hundreds
  If millions>0 Then tho$="'"+thousands
  If millions>0 And thousands<100 Then tho$="'0"+thousands
  If millions>0 And thousands<10 Then tho$="'00"+thousands
  ;return
  If minus=0 Then figure$=mil$+tho$+hun$ 
  If minus=1 Then figure$="-"+mil$+tho$+hun$
  Return figure$
End Function

;TRANSLATE NUMBER INTO DIGITS
Function Dig$(value,degree)
 digits$=value
 If value<degree Then digits$="0"+digits$
 If value<degree/10 Then digits$="0"+digits$
 If value=0 And degree=10 Then digits$="00"
 If value=0 And degree=100 Then digits$="000"
 Return digits$
End Function

;GET FIGURE TO NEAREST ???
Function RoundOff(value,degree)
 floater#=value/degree
 inty=Int(floater#)
 returner=inty*degree
 Return returner
End Function 

;GET BEST VALUE CHANGER
Function GetRanger(amount)
 value=100
 If amount=>1000 Then value=100
 If amount=>10000 Then value=1000
 If amount=>100000 Then value=10000
 If amount=>1000000 Then value=50000
 If amount=>10000000 Then value=100000
 Return value
End Function