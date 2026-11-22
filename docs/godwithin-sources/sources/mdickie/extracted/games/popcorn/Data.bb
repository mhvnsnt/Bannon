;//////////////////////////////////////////////////////////////////////////////
;------------------------------- POPCORN: DATA --------------------------------
;//////////////////////////////////////////////////////////////////////////////

;--------------------------------------------------------
;///////////////////// RESET CAREER /////////////////////
;--------------------------------------------------------
Function ResetCareer()
 ;characterization
 ;Loader("Please Wait","Initializing Career")
 For count=1 To 8
  gamCrew(slot,count)=0
 Next
 gamCrew(slot,1)=saver
 ResetOldValues(gamCrew(slot,1))
 For char=1 To no_chars
  charVariable(char,slot)=0
 Next
 ;status
 gamStudio(slot)=5
 charStudio(gamCrew(slot,1))=5
 charSalary(gamCrew(slot,1))=1000
 charRoyals(gamCrew(slot,1))=10
 charContract(gamCrew(slot,1))=0 
 For count=1 To 6
  gamResource(slot,count)=0
 Next
 gamBank(slot)=100000
 gamMillionaire(slot)=0
 gamExperience(slot)=0
 gamAwards(slot)=0
 ;schedule
 GetRealDate()
 ResetSchedule(1,0)
 ;projects
 For project=1 To 10
  projTitle$(slot,project)="New Project"
  projNamed(slot,project)=0
  projGenre(slot,project)=0
  projState(slot,project)=0
  projChart(slot,project)=0
  projTicketTakings(slot,project)=0
  projDvdTakings(slot,project)=0
  For count=1 To 4
   projSold(slot,project,count)=0
  Next
  For scene=1 To 5
   sceneState(slot,project,scene)=0
   sceneDir(slot,project,scene)=1
   sceneWri(slot,project,scene)=1
   scenePer(slot,project,scene)=1
   sceneAct(slot,project,scene)=1
   If scene=1 Then star=gamCrew(slot,1) Else star=0
   sceneStar(slot,project,scene)=star
   sceneDirector(slot,project,scene)=star
   sceneWriter(slot,project,scene)=star
   sceneMusic(slot,project,scene)=0
  Next
 Next
 ;initial project
 gamProject(slot)=1
 projState(slot,gamProject(slot))=1
 gamDelivered(slot)=0
 LoadScenes(0)
 ;adjust charts
 For count=1 To 80
  If chartChar(slot,count)=gamCrew(slot,1) Then chartValue(slot,count)=0
 Next
 ;save
 SaveProgress()
End Function

;------------------------------------------------------------------------
;///////////////////////////// PROGRESS /////////////////////////////////
;------------------------------------------------------------------------

;LOAD SCENES
Function LoadScenes(project)
 For loader=1 To 5
  If project>0 And sceneState(slot,project,loader)=>2
   sceneShot(loader)=LoadImage("Projects/Career0"+slot+"/Project"+Dig$(project,10)+"/Scene0"+loader+".bmp")
  Else
   sceneShot(loader)=LoadImage("Projects/Default/Scene0"+loader+".bmp")
  EndIf
  MaskImage sceneShot(loader),255,0,255 
 Next 
End Function

;SAVE PROGRESS
Function SaveProgress()
 fileout=WriteFile("Data/Progress.dat")
  For cyc=1 To 3
   ;status
   WriteInt fileout,gamStudio(cyc)
   For count=1 To 8
    WriteInt fileout,gamCrew(cyc,count)
   Next
   For count=1 To 8
    WriteInt fileout,gamResource(cyc,count)
   Next
   WriteInt fileout,gamBank(cyc)
   WriteInt fileout,gamWorth(cyc)
   WriteInt fileout,gamMillionaire(cyc)
   WriteInt fileout,gamExperience(cyc)
   WriteInt fileout,gamAwards(cyc)
   ;schedule
   WriteInt fileout,gamWeek(cyc)
   WriteInt fileout,gamMonth(cyc)
   WriteInt fileout,gamYear(cyc)
   For count=1 To 48
    WriteInt fileout,gamSchedule(cyc,count)
    WriteInt fileout,gamExtras(cyc,count)
    WriteInt fileout,gamCourtTopic(cyc,count)
    WriteInt fileout,gamCourtChar(cyc,count)
    WriteInt fileout,gamCourtProject(cyc,count)
   Next
   WriteInt fileout,gamMission(cyc)
   WriteInt fileout,gamTarget(cyc)
   WriteInt fileout,gamDeadline(cyc)
   ;projects
   WriteInt fileout,gamProject(cyc)
   WriteInt fileout,gamDelivered(cyc)
   For project=1 To 10
    WriteString fileout,projTitle$(cyc,project)
    WriteInt fileout,projNamed(cyc,project)
    WriteInt fileout,projGenre(cyc,project)
    WriteInt fileout,projState(cyc,project)
    WriteInt fileout,projChart(cyc,project)
    WriteInt fileout,projTicketSales(cyc,project)
    WriteInt fileout,projTicketTakings(cyc,project)
    WriteInt fileout,projDvdSales(cyc,project)
    WriteInt fileout,projDvdTakings(cyc,project)
    For count=1 To 4
     WriteInt fileout,projSold(cyc,project,count)
    Next
    For scene=1 To 5
     WriteInt fileout,sceneState(cyc,project,scene)
     WriteInt fileout,sceneDir(cyc,project,scene)
     WriteInt fileout,sceneWri(cyc,project,scene)
     WriteInt fileout,scenePer(cyc,project,scene)
     WriteInt fileout,sceneAct(cyc,project,scene)
     WriteInt fileout,sceneStar(cyc,project,scene)
     WriteInt fileout,sceneDirector(cyc,project,scene)
     WriteInt fileout,sceneWriter(cyc,project,scene)
     WriteInt fileout,sceneMusic(cyc,project,scene)
    Next
   Next
   ;charts
   For count=1 To 80
    WriteString fileout,chartTitle$(cyc,count)
    WriteInt fileout,chartChar(cyc,count)
    WriteInt fileout,chartPop(cyc,count)
    WriteInt fileout,chartValue(cyc,count)
    WriteInt fileout,chartDecline(cyc,count)
    WriteInt fileout,chartSales(cyc,count)
    WriteInt fileout,chartPos(cyc,count)
    WriteInt fileout,chartOldPos(cyc,count)
   Next
  Next
  ;hall of fame
  For count=1 To 10
   WriteString fileout,hallName$(count)
   WriteInt fileout,hallChar(count)
   WriteInt fileout,hallStudio(count)
   WriteInt fileout,hallWealth(count)
   WriteInt fileout,hallBoxOffice(count)
   WriteInt fileout,hallDvdSales(count)
   WriteInt fileout,hallExperience(count)
   WriteInt fileout,hallAwards(count)
   WriteInt fileout,hallTalent(count)
  Next
 CloseFile(fileout)
End Function

;LOAD PROGRESS
Function LoadProgress()
 filein=ReadFile("Data/Progress.dat")
  For cyc=1 To 3
   ;status
   gamStudio(cyc)=ReadInt(filein)
   For count=1 To 8
    gamCrew(cyc,count)=ReadInt(filein)
   Next
   For count=1 To 8
    gamResource(cyc,count)=ReadInt(filein)
   Next
   gamBank(cyc)=ReadInt(filein)
   gamWorth(cyc)=ReadInt(filein)
   gamMillionaire(cyc)=ReadInt(filein)
   gamExperience(cyc)=ReadInt(filein)
   gamAwards(cyc)=ReadInt(filein)
   ;schedule
   gamWeek(cyc)=ReadInt(filein)
   gamMonth(cyc)=ReadInt(filein)
   gamYear(cyc)=ReadInt(filein)
   For count=1 To 48
    gamSchedule(cyc,count)=ReadInt(filein)
    gamExtras(cyc,count)=ReadInt(filein)
    gamCourtTopic(cyc,count)=ReadInt(filein)
    gamCourtChar(cyc,count)=ReadInt(filein)
    gamCourtProject(cyc,count)=ReadInt(filein)
   Next
   gamMission(cyc)=ReadInt(filein)
   gamTarget(cyc)=ReadInt(filein)
   gamDeadline(cyc)=ReadInt(filein)
   ;projects
   gamProject(cyc)=ReadInt(filein)
   gamDelivered(cyc)=ReadInt(filein)
   For project=1 To 10
    projTitle$(cyc,project)=ReadString(filein)
    projNamed(cyc,project)=ReadInt(filein)
    projGenre(cyc,project)=ReadInt(filein)
    projState(cyc,project)=ReadInt(filein)
    projChart(cyc,project)=ReadInt(filein)
    projTicketSales(cyc,project)=ReadInt(filein)
    projTicketTakings(cyc,project)=ReadInt(filein)
    projDvdSales(cyc,project)=ReadInt(filein)
    projDvdTakings(cyc,project)=ReadInt(filein)
    For count=1 To 4
     projSold(cyc,project,count)=ReadInt(filein)
    Next
    For scene=1 To 5
     sceneState(cyc,project,scene)=ReadInt(filein)
     sceneDir(cyc,project,scene)=ReadInt(filein)
     sceneWri(cyc,project,scene)=ReadInt(filein)
     scenePer(cyc,project,scene)=ReadInt(filein)
     sceneAct(cyc,project,scene)=ReadInt(filein)
     sceneStar(cyc,project,scene)=ReadInt(filein)
     sceneDirector(cyc,project,scene)=ReadInt(filein)
     sceneWriter(cyc,project,scene)=ReadInt(filein)
     sceneMusic(cyc,project,scene)=ReadInt(filein)
    Next
   Next
   ;charts
   For count=1 To 80
    chartTitle$(cyc,count)=ReadString(filein)
    chartChar(cyc,count)=ReadInt(filein)
    chartPop(cyc,count)=ReadInt(filein)
    chartValue(cyc,count)=ReadInt(filein)
    chartDecline(cyc,count)=ReadInt(filein)
    chartSales(cyc,count)=ReadInt(filein)
    chartPos(cyc,count)=ReadInt(filein)
    chartOldPos(cyc,count)=ReadInt(filein)
   Next
  Next
  ;hall of fame
  For count=1 To 10
   hallName$(count)=ReadString(filein)
   hallChar(count)=ReadInt(filein)
   hallStudio(count)=ReadInt(filein)
   hallWealth(count)=ReadInt(filein)
   hallBoxOffice(count)=ReadInt(filein)
   hallDvdSales(count)=ReadInt(filein)
   hallExperience(count)=ReadInt(filein)
   hallAwards(count)=ReadInt(filein)
   hallTalent(count)=ReadInt(filein)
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
  For cyc=1 To 6
   WriteString fileout,fedName$(cyc)
   WriteInt fileout,fedOwner(cyc)
   WriteInt fileout,fedSize(cyc)
   For count=1 To 50
    WriteInt fileout,fedRoster(cyc,count)
   Next
   WriteInt fileout,fedUnlocked(cyc)
  Next
 CloseFile(fileout)
End Function

;LOAD WORLD
Function LoadWorld()
 If screen=2 Then filer$="Data/Default" Else filer$="Data"
 filein=ReadFile(filer$+"/World.dat")
  no_chars=ReadInt(filein)
  For cyc=1 To 6
   fedName$(cyc)=ReadString(filein)
   fedOwner(cyc)=ReadInt(filein)
   fedSize(cyc)=ReadInt(filein)
   For count=1 To 50
    fedRoster(cyc,count)=ReadInt(filein)
   Next
   If screen<>2 Then fedUnlocked(cyc)=ReadInt(filein)
   If screen=2 Then void=ReadInt(filein)
  Next
 CloseFile(filein)
End Function

;------------------------------------------------------------------------
;//////////////////////////// CHARACTERS ////////////////////////////////
;------------------------------------------------------------------------

;LOAD PHOTOS
Function LoadPhotos()
 For loader=0 To no_chars
  charPhoto(loader)=LoadImage("Data/Portraits/Photo"+Dig$(loader,100)+".bmp")
  MaskImage charPhoto(loader),25,5,5 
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
   WriteInt fileout,charDir(saver)
   WriteInt fileout,charWri(saver)
   WriteInt fileout,charPer(saver)
   WriteInt fileout,charAct(saver)
   ;old values
   WriteInt fileout,charOldPop(saver)
   WriteInt fileout,charOldRep(saver)
   WriteInt fileout,charOldAtt(saver)
   WriteInt fileout,charOldHap(saver)
   WriteInt fileout,charOldDir(saver)
   WriteInt fileout,charOldWri(saver)
   WriteInt fileout,charOldPer(saver)
   WriteInt fileout,charOldAct(saver)
   ;relationships
   WriteInt fileout,charStudio(saver)
   WriteInt fileout,charFriend(saver)
   WriteInt fileout,charEnemy(saver)
   ;appearance
   WriteInt fileout,charEyes(saver)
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
   WriteInt fileout,charProp(saver)
   WriteInt fileout,charMakeUp(saver)
   ;status
   WriteInt fileout,charSalary(saver)
   WriteInt fileout,charRoyals(saver)
   WriteInt fileout,charContract(saver)
   WriteInt fileout,charVacant(saver)
   WriteInt fileout,charWorked(saver)
   For count=1 To 3
    WriteInt fileout,charNegotiated(saver,count)
    WriteInt fileout,charVariable(saver,count)
   Next
   ;buffer
   For count=1 To 100
    WriteInt fileout,0
   Next
  CloseFile(fileout)
 Next
End Function

;LOAD CHARACTERS
Function LoadChars()
 For loader=1 To no_chars
  If screen=2 And CrewMember(loader,0)=0 Then filer$="Data/Default" Else filer$="Data"
  filein=ReadFile(filer$+"/Character"+Dig$(loader,100)+".dat")
   ;attributes
   charName$(loader)=ReadString(filein)
   charAge(loader)=ReadInt(filein) 
   charPop(loader)=ReadInt(filein)
   charRep(loader)=ReadInt(filein)
   charAtt(loader)=ReadInt(filein)
   charHap(loader)=ReadInt(filein)
   charDir(loader)=ReadInt(filein)
   charWri(loader)=ReadInt(filein)
   charPer(loader)=ReadInt(filein)
   charAct(loader)=ReadInt(filein)
   ;old values
   charOldPop(loader)=ReadInt(filein)
   charOldRep(loader)=ReadInt(filein)
   charOldAtt(loader)=ReadInt(filein)
   charOldHap(loader)=ReadInt(filein)
   charOldDir(loader)=ReadInt(filein)
   charOldWri(loader)=ReadInt(filein)
   charOldPer(loader)=ReadInt(filein)
   charOldAct(loader)=ReadInt(filein)
   ;relationships
   charStudio(loader)=ReadInt(filein)
   charFriend(loader)=ReadInt(filein)
   charEnemy(loader)=ReadInt(filein)
   ;appearance
   charEyes(loader)=ReadInt(filein)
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
   charProp(loader)=ReadInt(filein)
   charMakeUp(loader)=ReadInt(filein)
   ;status
   charSalary(loader)=ReadInt(filein)
   charRoyals(loader)=ReadInt(filein)
   charContract(loader)=ReadInt(filein)
   charVacant(loader)=ReadInt(filein)
   charWorked(loader)=ReadInt(filein)
   For count=1 To 3
    charNegotiated(loader,count)=ReadInt(filein)
    charVariable(loader,count)=ReadInt(filein)
   Next
  CloseFile(filein)
  ;check data
  CheckLimits(loader)
  ResetOldValues(loader)
  ;check relationships
  If charFriend(loader)=loader Then charFriend(loader)=0
  If charEnemy(loader)=loader Then charEnemy(loader)=0
  ;confirm studio
  For studio=1 To 6
   For count=1 To fedSize(studio)
    If fedRoster(studio,count)=loader Then charStudio(loader)=studio
   Next
  Next
 Next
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
 charDir(target)=charDir(source)
 charWri(target)=charWri(source)
 charPer(target)=charPer(source)
 charAct(target)=charAct(source) 
 charEyes(target)=charEyes(source)
 charFriend(target)=charFriend(source)
 charEnemy(target)=charEnemy(source)
 charProp(target)=charProp(source)
 charMakeUp(target)=charMakeUp(source)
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
End Function