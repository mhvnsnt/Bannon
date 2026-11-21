;//////////////////////////////////////////////////////////////////////////////
;------------------------- WORLD WAR ALPHA: DATA ------------------------------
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
  WriteInt fileout,optSize 
  WriteInt fileout,optSpeed
  WriteInt fileout,optCamera
  WriteInt fileout,optFog
  ;display
  WriteInt fileout,optGameRes
  WriteInt fileout,optMenuRes
  WriteInt fileout,optDetail
  WriteInt fileout,optDisposal
  WriteInt fileout,optGore
  WriteInt fileout,optFX
  WriteInt fileout,optTags
  WriteInt fileout,optShadows
  ;key controls
  WriteInt fileout,keyAttack
  WriteInt fileout,keyDefend
  WriteInt fileout,keyThrow
  WriteInt fileout,keyPickUp
  WriteInt fileout,keyTactic
  WriteInt fileout,keyChange
  ;gamepad controls
  WriteInt fileout,buttAttack
  WriteInt fileout,buttDefend
  WriteInt fileout,buttThrow
  WriteInt fileout,buttPickUp
  WriteInt fileout,buttTactic
  WriteInt fileout,buttChange
 CloseFile(fileout)
End Function

;LOAD OPTIONS
Function LoadOptions()
 filein=ReadFile("Data/Options.dat")
  ;preferences
  optLevel=ReadInt(filein)
  optHealth=ReadInt(filein)
  optSize=ReadInt(filein)
  optSpeed=ReadInt(filein)
  optCamera=ReadInt(filein)
  optFog=ReadInt(filein)
  ;display
  optGameRes=ReadInt(filein)
  optMenuRes=ReadInt(filein)
  optDetail=ReadInt(filein)
  optDisposal=ReadInt(filein)
  optGore=ReadInt(filein)
  optFX=ReadInt(filein)
  optTags=ReadInt(filein)
  optShadows=ReadInt(filein)
  ;key controls
  keyAttack=ReadInt(filein)
  keyDefend=ReadInt(filein)
  keyThrow=ReadInt(filein)
  keyPickUp=ReadInt(filein)
  keyTactic=ReadInt(filein)
  keyChange=ReadInt(filein)
  ;gamepad controls
  buttAttack=ReadInt(filein)
  buttDefend=ReadInt(filein)
  buttThrow=ReadInt(filein)
  buttPickUp=ReadInt(filein)
  buttTactic=ReadInt(filein)
  buttChange=ReadInt(filein)
 CloseFile(filein)
End Function

;------------------------------------------------------------------------
;///////////////////////////// PROGRESS /////////////////////////////////
;------------------------------------------------------------------------

;SAVE PROGRESS
Function SaveProgress()
 fileout=WriteFile("Data/Progress.dat")
  For cyc=1 To 3
   WriteInt fileout,gamFormat(cyc)
   WriteInt fileout,gamControl(cyc)
   WriteInt fileout,gamMonth(cyc)
   WriteInt fileout,gamYear(cyc)
   WriteInt fileout,gamStory(cyc)
   WriteInt fileout,optStory(cyc)
   WriteInt fileout,optRegenerate(cyc)
   WriteInt fileout,optBarbarians(cyc)
   For count=1 To 30
    WriteInt fileout,gamPromoTim(cyc,count)
   Next
  Next
 CloseFile(fileout)
End Function

;LOAD PROGRESS
Function LoadProgress()
 filein=ReadFile("Data/Progress.dat")
  For cyc=1 To 3
   gamFormat(cyc)=ReadInt(filein)
   gamControl(cyc)=ReadInt(filein)
   gamMonth(cyc)=ReadInt(filein)
   gamYear(cyc)=ReadInt(filein)
   gamStory(cyc)=ReadInt(filein)
   optStory(cyc)=ReadInt(filein)
   optRegenerate(cyc)=ReadInt(filein)
   optBarbarians(cyc)=ReadInt(filein)
   For count=1 To 30
    gamPromoTim(cyc,count)=ReadInt(filein)
   Next
  Next
 CloseFile(filein)
End Function

;------------------------------------------------------------------------
;/////////////////////////////// MAP ////////////////////////////////////
;------------------------------------------------------------------------

;SAVE MAP
Function SaveMap()
 fileout=WriteFile("Data/Slot0"+slot+"/Map.dat")
  WriteInt fileout,mapTurn
  For area=1 To 30
   WriteInt fileout,mapConquest(area)
   WriteInt fileout,mapSize(area)
   For count=1 To 50
    WriteInt fileout,mapRoster(area,count)
   Next
  Next
 CloseFile(fileout)
End Function

;LOAD MAP
Function LoadMap()
 filein=ReadFile("Data/Slot0"+slot+"/Map.dat")
  mapTurn=ReadInt(filein)
  For area=1 To 30
   mapConquest(area)=ReadInt(filein)
   mapSize(area)=ReadInt(filein)
   For count=1 To 50
    mapRoster(area,count)=ReadInt(filein)
   Next
  Next
 CloseFile(filein)
End Function

;------------------------------------------------------------------------
;//////////////////////////// CHARACTERS ////////////////////////////////
;------------------------------------------------------------------------

;SAVE CHARACTERS
Function SaveChars()
 fileout=WriteFile("Data/Slot0"+slot+"/Characters.dat")
  WriteInt fileout,no_chars
  For char=1 To no_chars
   ;appearance
   WriteInt fileout,charType(char)
   WriteInt fileout,charHeight(char)
   WriteInt fileout,charHelmet(char)
   WriteInt fileout,charHairStyle(char)
   WriteInt fileout,charHair(char)
   WriteInt fileout,charFace(char)
   ;status
   WriteFloat fileout,charSpeed#(char)
   WriteInt fileout,charWeapon(char)
   WriteInt fileout,charShield(char)
   WriteInt fileout,charDead(char)
   For count=1 To 40
    WriteInt fileout,charLimb(char,count)
   Next
  Next
 CloseFile(fileout)
End Function

;LOAD CHARACTERS
Function LoadChars()
 filein=ReadFile("Data/Slot0"+slot+"/Characters.dat")
  no_chars=ReadInt(filein)
  For char=1 To no_chars
   ;appearance
   charType(char)=ReadInt(filein)
   charHeight(char)=ReadInt(filein)
   charHelmet(char)=ReadInt(filein)
   charHairStyle(char)=ReadInt(filein)
   charHair(char)=ReadInt(filein)
   charFace(char)=ReadInt(filein)
   ;status
   charSpeed#(char)=ReadFloat(filein)
   charWeapon(char)=ReadInt(filein)
   charShield(char)=ReadInt(filein)
   charDead(char)=ReadInt(filein)
   For count=1 To 40
    charLimb(char,count)=ReadInt(filein)
   Next
  Next
 CloseFile(filein)
End Function

;////////////////////////////////////////////////////////////////
;---------------------- RELATED FUNCTIONS -----------------------
;////////////////////////////////////////////////////////////////