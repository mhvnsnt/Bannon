;//////////////////////////////////////////////////////////////////////////////
;--------------------------- GRASS ROOTS: DATA --------------------------------
;//////////////////////////////////////////////////////////////////////////////

;------------------------------------------------------------------------
;///////////////////////////// OPTIONS //////////////////////////////////
;------------------------------------------------------------------------

;SAVE OPTIONS
Function SaveOptions()
 fileout=WriteFile("Data/Options.dat")
  ;preferences
  WriteInt fileout,optLevel
  WriteInt fileout,optSpeed
  WriteInt fileout,optLength 
  WriteInt fileout,optShotAssist
  WriteInt fileout,optPassAssist
  WriteInt fileout,optTeamControl
  ;display
  WriteInt fileout,optGameRes
  WriteInt fileout,optMenuRes
  WriteInt fileout,optCamera
  WriteInt fileout,optAtmos
  WriteInt fileout,optFX
  WriteInt fileout,optTags
  WriteInt fileout,optPointers
  ;controls
  WriteInt fileout,keyShoot
  WriteInt fileout,keyPass
  WriteInt fileout,keyLob
  WriteInt fileout,buttShoot
  WriteInt fileout,buttPass
  WriteInt fileout,buttLob
 CloseFile(fileout)
End Function

;LOAD OPTIONS
Function LoadOptions()
 filein=ReadFile("Data/Options.dat")
  ;preferences
  optLevel=ReadInt(filein)
  optSpeed=ReadInt(filein)
  optLength=ReadInt(filein)
  optShotAssist=ReadInt(filein)
  optPassAssist=ReadInt(filein)
  optTeamControl=ReadInt(filein)
  ;display
  optGameRes=ReadInt(filein)
  optMenuRes=ReadInt(filein)
  optCamera=ReadInt(filein)
  optAtmos=ReadInt(filein)
  optFX=ReadInt(filein)
  optTags=ReadInt(filein)
  optPointers=ReadInt(filein)
  ;controls
  keyShoot=ReadInt(filein)
  keyPass=ReadInt(filein)
  keyLob=ReadInt(filein)
  buttShoot=ReadInt(filein)
  buttPass=ReadInt(filein)
  buttLob=ReadInt(filein)
 CloseFile(filein)
End Function

;------------------------------------------------------------------------
;///////////////////////////// PROGRESS /////////////////////////////////
;------------------------------------------------------------------------

;SAVE PROGRESS
Function SaveProgress()
 fileout=WriteFile("Data/Progress.dat")
  ;team status
  WriteInt fileout,gamChar
  WriteInt fileout,gamTeam
  WriteInt fileout,gamSource
  WriteInt fileout,gamTarget
  WriteInt fileout,gamLastTarget
  WriteInt fileout,gamPromo
  WriteInt fileout,gamVenue
  WriteInt fileout,gamAtmos
  WriteInt fileout,gamBall
  WriteInt fileout,gamVariable
  WriteInt fileout,gamOldVariable
  ;map status
  For count=1 To 20
   WriteInt fileout,gamBlocked(count)
   WriteInt fileout,gamConquest(count)
   WriteInt fileout,gamNeglect(count)
   WriteInt fileout,gamAreaVariable(count)
   For story=1 To 50
    WriteInt fileout,gamStory(count,story)
   Next
  Next
  ;date
  WriteInt fileout,gamWeek
  WriteInt fileout,gamMonth
  WriteInt fileout,gamYear
  WriteInt fileout,gamAdvanced
  WriteInt fileout,gamMatches
  WriteInt fileout,gamWins
  WriteInt fileout,gamGoals
  WriteInt fileout,gamComplete
  ;player interaction
  For count=1 To 200
   WriteInt fileout,gamRecruit(count)
  Next
  ;hall of fame
  For count=1 To 10
   WriteInt fileout,hiChar(count)
   WriteString fileout,hiName$(count)
   WriteInt fileout,hiConquest(count)
   WriteInt fileout,hiMatches(count)
   WriteInt fileout,hiWins(count)
   WriteInt fileout,hiGoals(count)
   WriteInt fileout,hiRoster(count)
  Next
 CloseFile(fileout)
End Function

;LOAD PROGRESS
Function LoadProgress()
 filein=ReadFile("Data/Progress.dat")
  ;team status
  gamChar=ReadInt(filein)
  gamTeam=ReadInt(filein)
  gamSource=ReadInt(filein)
  gamTarget=ReadInt(filein)
  gamLastTarget=ReadInt(filein) 
  gamPromo=ReadInt(filein)
  gamVenue=ReadInt(filein)
  gamAtmos=ReadInt(filein)
  gamBall=ReadInt(filein)
  gamVariable=ReadInt(filein)
  gamOldVariable=ReadInt(filein)
  ;map status
  For count=1 To 20
   gamBlocked(count)=ReadInt(filein)
   gamConquest(count)=ReadInt(filein)
   gamNeglect(count)=ReadInt(filein)
   gamAreaVariable(count)=ReadInt(filein)
   For story=1 To 50
    gamStory(count,story)=ReadInt(filein)
   Next
  Next
  ;date
  gamWeek=ReadInt(filein)
  gamMonth=ReadInt(filein)
  gamYear=ReadInt(filein)
  gamAdvanced=ReadInt(filein)
  gamMatches=ReadInt(filein)
  gamWins=ReadInt(filein)
  gamGoals=ReadInt(filein)
  gamComplete=ReadInt(filein)
  ;player interaction
  For count=1 To 200
   gamRecruit(count)=ReadInt(filein)
  Next
  ;hall of fame
  For count=1 To 10
   hiChar(count)=ReadInt(filein)
   hiName$(count)=ReadString(filein)
   hiConquest(count)=ReadInt(filein)
   hiMatches(count)=ReadInt(filein)
   hiWins(count)=ReadInt(filein)
   hiGoals(count)=ReadInt(filein)
   hiRoster(count)=ReadInt(filein)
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
  For cyc=1 To 30
   ;squad status
   WriteString fileout,squadName$(cyc)
   WriteInt fileout,squadSize(cyc)
   For count=1 To 10
    WriteInt fileout,squadRoster(cyc,count)
   Next
   ;defensive formations
   WriteInt fileout,squadFormation(cyc,1)
   For count=1 To 5
    WriteInt fileout,squadDefendX#(cyc,count)
    WriteInt fileout,squadDefendZ#(cyc,count)
   Next
   ;attacking formations
   WriteInt fileout,squadFormation(cyc,2)
   For count=1 To 5
    WriteInt fileout,squadAttackX#(cyc,count)
    WriteInt fileout,squadAttackZ#(cyc,count)
   Next
   ;additional 
   WriteInt fileout,squadLocked(cyc)
  Next
 CloseFile(fileout)
End Function

;LOAD WORLD
Function LoadWorld()
 If screen=19 Then filer$="Data/Default/" Else filer$="Data/"
 filein=ReadFile(filer$+"World.dat")
  no_chars=ReadInt(filein)
  For cyc=1 To 30
   ;squad status
   squadName$(cyc)=ReadString(filein)
   squadSize(cyc)=ReadInt(filein)
   For count=1 To 10
    squadRoster(cyc,count)=ReadInt(filein)
   Next
   ;defensive formations
   squadFormation(cyc,1)=ReadInt(filein)
   For count=1 To 5
    squadDefendX#(cyc,count)=ReadInt(filein)
    squadDefendZ#(cyc,count)=ReadInt(filein)
   Next
   ;attacking formations
   squadFormation(cyc,2)=ReadInt(filein)
   For count=1 To 5
    squadAttackX#(cyc,count)=ReadInt(filein)
    squadAttackZ#(cyc,count)=ReadInt(filein)
   Next
   ;additional 
   If screen<>19 Then squadLocked(cyc)=ReadInt(filein)
   If screen=19 Then void=ReadInt(filein)
  Next
 CloseFile(filein)
End Function

;------------------------------------------------------------------------
;//////////////////////////// CHARACTERS ////////////////////////////////
;------------------------------------------------------------------------

;LOAD PHOTOS
Function LoadPhotos()
 If screen<>19 Then Loader("Please Wait","Loading Portraits")
 ;character portraits
 For loader=0 To no_chars
  If screen<>19 Then charPhoto(loader)=LoadImage("Data/Portraits/Photo"+Dig$(loader,100)+".bmp")
  If screen=19 
   charPhoto(loader)=LoadImage("Data/Default/Portraits/Photo"+Dig$(loader,100)+".bmp")
   SaveImage(charPhoto(loader),"Data/Portraits/Photo"+Dig$(loader,100)+".bmp")
  EndIf
  MaskImage charPhoto(loader),25,5,5 
 Next 
 ;hall of fame portraits
 If screen<>19
  For loader=1 To 10
   hiPhoto(loader)=LoadImage("Data/Portraits/Legends/Photo"+Dig$(loader,100)+".bmp")
   MaskImage hiPhoto(loader),25,5,5 
  Next
 EndIf 
End Function

;SAVE CHARACTERS
Function SaveChars()
 For cyc=1 To no_chars
  CheckLimits(cyc)
  fileout=WriteFile("Data/Character"+Dig$(cyc,100)+".dat")
   ;profile
   WriteString fileout,charName$(cyc)
   WriteInt fileout,charPower(cyc)
   WriteInt fileout,charAccuracy(cyc)
   WriteInt fileout,charSkill(cyc)
   WriteInt fileout,charSpeed(cyc)
   WriteInt fileout,charStamina(cyc)
   WriteInt fileout,charEyes(cyc)
   WriteInt fileout,charFriend(cyc)
   WriteInt fileout,charEnemy(cyc)
   WriteInt fileout,charTaunt(cyc)
   WriteInt fileout,charCelebration(cyc)
   ;appearance
   WriteInt fileout,charHeight(cyc)
   WriteInt fileout,charModel(cyc)
   WriteInt fileout,charHairStyle(cyc)
   WriteInt fileout,charHat(cyc)
   WriteInt fileout,charSpecs(cyc)
   WriteInt fileout,charHair(cyc)
   WriteInt fileout,charFace(cyc)
   WriteInt fileout,charKitPreset(cyc)
   WriteInt fileout,charKitStyle(cyc)
   WriteInt fileout,charLegs(cyc)
   For col=1 To 3
    WriteInt fileout,charHatCol(cyc,col)
    WriteInt fileout,charSpecsCol(cyc,col)
    WriteInt fileout,charHairCol(cyc,col)
   Next
   ;status
   WriteInt fileout,charSquad(cyc)
   WriteInt fileout,charOldSquad(cyc)
   WriteInt fileout,charHealth(cyc)
   WriteInt fileout,charInjured(cyc)
   WriteInt fileout,charTrainCourse(cyc)
   WriteInt fileout,charTrainLevel(cyc)
   WriteInt fileout,charVariable(cyc)
   WriteInt fileout,charOldVariable(cyc)
   WriteInt fileout,charNegotiated(cyc)
   WriteInt fileout,charPlayed(cyc)
   WriteInt fileout,charMatches(cyc)
   WriteInt fileout,charGoals(cyc)
  CloseFile(fileout)
 Next
End Function

;LOAD CHARACTERS
Function LoadChars()
 For loader=1 To no_chars
  If screen=19 Then filer$="Data/Default/" Else filer$="Data/"
  filein=ReadFile(filer$+"Character"+Dig$(loader,100)+".dat")
   ;profile
   charName$(loader)=ReadString(filein)
   charPower(loader)=ReadInt(filein)
   charAccuracy(loader)=ReadInt(filein)
   charSkill(loader)=ReadInt(filein)
   charSpeed(loader)=ReadInt(filein)
   charStamina(loader)=ReadInt(filein)
   charEyes(loader)=ReadInt(filein)
   charFriend(loader)=ReadInt(filein)
   charEnemy(loader)=ReadInt(filein)
   charTaunt(loader)=ReadInt(filein)
   charCelebration(loader)=ReadInt(filein)
   ;appearance
   charHeight(loader)=ReadInt(filein)
   charModel(loader)=ReadInt(filein)
   charHairStyle(loader)=ReadInt(filein)
   charHat(loader)=ReadInt(filein)
   charSpecs(loader)=ReadInt(filein)
   charHair(loader)=ReadInt(filein)
   charFace(loader)=ReadInt(filein)
   charKitPreset(loader)=ReadInt(filein)
   charKitStyle(loader)=ReadInt(filein)
   charLegs(loader)=ReadInt(filein)
   For col=1 To 3
    charHatCol(loader,col)=ReadInt(filein)
    charSpecsCol(loader,col)=ReadInt(filein)
    charHairCol(loader,col)=ReadInt(filein)
   Next
   ;status
   charSquad(loader)=ReadInt(filein)
   charOldSquad(loader)=ReadInt(filein)
   charHealth(loader)=ReadInt(filein)
   charInjured(loader)=ReadInt(filein)
   charTrainCourse(loader)=ReadInt(filein)
   charTrainLevel(loader)=ReadInt(filein)
   charVariable(loader)=ReadInt(filein)
   charOldVariable(loader)=ReadInt(filein)
   charNegotiated(loader)=ReadInt(filein)
   charPlayed(loader)=ReadInt(filein)
   charMatches(loader)=ReadInt(filein)
   charGoals(loader)=ReadInt(filein)
  CloseFile(filein)
  ;check data
  CheckLimits(loader)
  ;confirm squad
  For squad=1 To 30
   For count=1 To squadSize(squad)
    If squadRoster(squad,count)=loader Then charSquad(loader)=squad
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
 charPower(target)=charPower(source)
 charAccuracy(target)=charAccuracy(source)
 charSkill(target)=charSkill(source)
 charSpeed(target)=charSpeed(source)
 charStamina(target)=charStamina(source)
 charEyes(target)=charEyes(source)
 charTaunt(target)=charTaunt(source)
 charCelebration(target)=charCelebration(source) 
 ;appearance
 charHeight(target)=charHeight(source) 
 charModel(target)=charModel(source)
 charHairStyle(target)=charHairStyle(source)
 charHat(target)=charHat(source)
 charSpecs(target)=charSpecs(source)
 charHair(target)=charHair(source)
 charFace(target)=charFace(source)
 charKitPreset(target)=charKitPreset(source)
 charKitStyle(target)=charKitStyle(source)
 charLegs(target)=charLegs(source)
 For col=1 To 3
  charHatCol(target,col)=charHatCol(source,col)
  charSpecsCol(target,col)=charSpecsCol(source,col)
  charHairCol(target,col)=charHairCol(source,col)
 Next
End Function

;TRADE CHARACTER
Function Trade(char,target)
 ;find spot in current roster
 source=charSquad(char)
 charOldSquad(char)=source
 spot=0
 For count=1 To squadSize(source)
  If spot=0 And squadRoster(source,count)=char Then spot=count
 Next
 ;delete from source roster
 For count=spot To squadSize(source)-1
  squadRoster(source,count)=squadRoster(source,count+1)
 Next
 squadSize(source)=squadSize(source)-1
 ;add to target roster
 squadSize(target)=squadSize(target)+1
 squadRoster(target,squadSize(target))=char
 ;conform to current squad
 charSquad(char)=target
 If squadSize(target)>1 Then charKitPreset(char)=charKitPreset(squadRoster(target,1))
 If game=1 And target=gamTeam Then gamRecruit(char)=1
End Function

;CHECK ATTRIBUTE/COSTUME LIMITS
Function CheckLimits(char)
 ;profile
 If charHealth(char)<0 Then charHealth(char)=0
 If charHealth(char)>100 Then charHealth(char)=100
 If charPower(char)<30 Then charPower(char)=30
 If charPower(char)>99 Then charPower(char)=99
 If charAccuracy(char)<30 Then charAccuracy(char)=30
 If charAccuracy(char)>99 Then charAccuracy(char)=99
 If charSkill(char)<30 Then charSkill(char)=30
 If charSkill(char)>99 Then charSkill(char)=99
 If charSpeed(char)<30 Then charSpeed(char)=30
 If charSpeed(char)>99 Then charSpeed(char)=99
 If charStamina(char)<30 Then charStamina(char)=30
 If charStamina(char)>99 Then charStamina(char)=99
 If charEyes(char)<1 Then charEyes(char)=3
 If charEyes(char)>3 Then charEyes(char)=1
 If charTaunt(char)<1 Then charTaunt(char)=no_taunts
 If charTaunt(char)>no_taunts Then charTaunt(char)=1
 If charCelebration(char)<1 Then charCelebration(char)=no_celebs
 If charCelebration(char)>no_celebs Then charCelebration(char)=1
 ;appearance
 If charHeight(char)<0 Then charHeight(char)=0
 If charHeight(char)>25 Then charHeight(char)=25
 If charModel(char)<1 Then charModel(char)=no_models
 If charModel(char)>no_models Then charModel(char)=1
 If charHairStyle(char)<0 Then charHairStyle(char)=no_hstyles
 If charHairStyle(char)>no_hstyles Then charHairStyle(char)=0
 If charHat(char)<0 Then charHat(char)=no_hats
 If charHat(char)>no_hats Then charHat(char)=0
 If charSpecs(char)<0 Then charSpecs(char)=no_specs
 If charSpecs(char)>no_specs Then charSpecs(char)=0
 If charHair(char)<1 Then charHair(char)=no_hairs
 If charHair(char)>no_hairs Then charHair(char)=1
 If charFace(char)<1 Then charFace(char)=no_faces
 If charFace(char)>no_faces Then charFace(char)=1
 If charKitPreset(char)<0 Then charKitPreset(char)=no_kits
 If charKitPreset(char)>no_kits Then charKitPreset(char)=0
 If charKitStyle(char)<1 Then charKitStyle(char)=no_kitstyles
 If charKitStyle(char)>no_kitstyles Then charKitStyle(char)=1
 ;If charKitPreset(char)=0 Then charKitStyle(char)=0
 If charLegs(char)<1 Then charLegs(char)=no_legs
 If charLegs(char)>no_legs Then charLegs(char)=1
 ;colour schemes
 For col=1 To 3
  If charHatCol(char,col)<0 Then charHatCol(char,col)=0
  If charHatCol(char,col)>255 Then charHatCol(char,col)=255
  If charSpecsCol(char,col)<0 Then charSpecsCol(char,col)=0
  If charSpecsCol(char,col)>255 Then charSpecsCol(char,col)=255
  If charHairCol(char,col)<0 Then charHairCol(char,col)=0
  If charHairCol(char,col)>255 Then charHairCol(char,col)=255
 Next
End Function

;PURSUE NEW STATISTIC
Function PursueValue(current,target,limit)
 value=0
 If target<30 Then target=30
 ;climb level 1
 If current<target Then value=1
 If current>target Then value=-1
 ;climb level 2
 If current<target-10 Then value=Rnd(2,4)
 If current>target+10 Then value=-Rnd(2,4)
 ;climb level 3
 If current<target-20 Then value=Rnd(3,7)
 If current>target+20 Then value=-Rnd(3,7)
 ;climb level 4
 If current<target-40 Then value=Rnd(4,10)
 If current>target+40 Then value=-Rnd(4,10)
 ;limit values
 If limit>0
  If value>limit Then value=limit
  If value<-limit Then value=-limit
 EndIf
 Return value
End Function

;CALCULATE CHARACTER VALUE
Function CharValue(char)
 value=charPower(char)+charAccuracy(char)+charSkill(char)+charSpeed(char)+charStamina(char)
 value=value/5
 Return value
End Function

;CALCULATE TEAM QUALITIES
Function TeamValue(t,stat)
 value=0
 If squadSize(t)>0 
  For v=1 To squadSize(t)
   If stat=0 Then value=value+CharValue(squadRoster(t,v))
   If stat=1 Then value=value+charPower(squadRoster(t,v))
   If stat=2 Then value=value+charAccuracy(squadRoster(t,v))
   If stat=3 Then value=value+charSkill(squadRoster(t,v))
   If stat=4 Then value=value+charSpeed(squadRoster(t,v))
   If stat=5 Then value=value+charStamina(squadRoster(t,v)) 
  Next
  value=value/squadSize(t)
 EndIf
 Return value
End Function

;BECOME FRIENDS
Function BecomeFriends(cyc,v,task) ;0=if nobody else, 1=override existing
If cyc<>v
 ;reconsider relationship
 If charEnemy(cyc)=v Then charEnemy(cyc)=0
 If charEnemy(v)=cyc Then charEnemy(v)=0 
 ;assign friends
 If charFriend(cyc)=0 Or task=1 Then charFriend(cyc)=v
 If charFriend(v)=0 Or task=1 Then charFriend(v)=cyc
EndIf
End Function

;BECOME ENEMIES
Function BecomeEnemies(cyc,v,task) ;0=if nobody else, 1=override existing
If cyc<>v
 ;reconsider relationship
 If charFriend(cyc)=v Then charFriend(cyc)=0
 If charFriend(v)=cyc Then charFriend(v)=0 
 ;assign enemies
 If charEnemy(cyc)=0 Or task=1 Then charEnemy(cyc)=v
 If charEnemy(v)=0 Or task=1 Then charEnemy(v)=cyc
EndIf
End Function

;RESET CAREER
Function ResetCareer()
 ;team status
 gamSource=Rnd(1,20)
 gamTarget=gamSource
 gamPromo=0
 gamVenue=9
 gamAtmos=1
 gamBall=Rnd(1,13)
 gamVariable=0
 gamOldVariable=0
 ;map status
 For count=1 To 20
  gamBlocked(count)=0
  gamConquest(count)=0
  gamNeglect(count)=0
  gamAreaVariable(count)=0
  For story=1 To 50
   gamStory(count,story)=0
  Next
 Next
 ;date
 GetRealDate()
 gamAdvanced=0
 gamMatches=0
 gamWins=0
 gamGoals=0
 gamComplete=0
 ;player status
 For char=1 To no_chars
  charMatches(char)=0
  charGoals(char)=0
  charTrainCourse(char)=0
  charNegotiated(char)=0
  charOldSquad(char)=charSquad(char)
  gamRecruit(char)=0
  BecomeFriends(char,Rnd(1,no_chars),1)
  BecomeEnemies(char,Rnd(1,no_chars),1)
 Next
 ;bolster team
 If charSquad(gamChar)<>gamTeam Then Trade(gamChar,gamTeam)
 While squadSize(gamTeam)<5
  leader=0 : hi=99
  For char=1 To no_chars
   If charSquad(char)<>gamTeam And CharValue(char)<hi Then leader=char : hi=CharValue(char)
  Next
  Trade(leader,gamTeam)
 Wend
 ;default formation
 GenerateFormation(gamTeam,1)
 ;default kit
 For count=1 To squadSize(gamTeam)
  charKitPreset(squadRoster(gamTeam,count))=4
  gamRecruit(squadRoster(gamTeam,count))=1
 Next
End Function