;/////////////////////// FEDERATION BOOKER /////////////////////////////////////////
;---------- BOOKING CODE -----------------------

;RESTORE DATA
match=1
GetMatch()
LoadOptions()

;RESTORE OPTIONS
Function LoadOptions()
 ;restore options
 filein=ReadFile("data/config.dat")
  optDifficulty=ReadInt(filein)
  optLength=ReadInt(filein)
  optMeters=ReadInt(filein)
  optBlood=ReadInt(filein)
  optManagers=ReadInt(filein)
  optInters=ReadInt(filein)
  optTagControl=ReadInt(filein)
  optEntrances=ReadInt(filein)
  optSpeed=ReadInt(filein)
  optLight=ReadInt(filein)
  optArcade=ReadInt(filein)
 CloseFile(filein)
 ;restore keys
 filein=ReadFile("data/controls.dat")
  keyKick=ReadInt(filein)
  keyPin=ReadInt(filein)
  keyPick=ReadInt(filein)
  keyPunch=ReadInt(filein)
  keyGrab=ReadInt(filein)
  keyTaunt=ReadInt(filein)
  buttonKick=ReadInt(filein)
  buttonPin=ReadInt(filein)
  buttonPick=ReadInt(filein)
  buttonPunch=ReadInt(filein)
  buttonGrab=ReadInt(filein)
  buttonTaunt=ReadInt(filein)
 CloseFile(filein)
End Function

;SAVE OPTIONS
Function SaveOptions()
 fileout=WriteFile("data/config.dat")
  WriteInt fileout,optDifficulty
  WriteInt fileout,optLength
  WriteInt fileout,optMeters
  WriteInt fileout,optBlood
  WriteInt fileout,optManagers
  WriteInt fileout,optInters
  WriteInt fileout,optTagcontrol
  WriteInt fileout,optEntrances
  WriteInt fileout,optSpeed
  WriteInt fileout,optLight
  WriteInt fileout,optArcade
 CloseFile(fileout)
End Function

;INITIALISE FEDERATIONS
;InitFeds()
Function InitFeds()
no_chars=106
segment=0 
week=1
month=1
year=2003
onair=0
;init names
fedName$(0)="Deceased"
fedName$(1)="Federation Online"
fedName$(2)="All American Wrestling"
fedName$(3)="United Kingdom of Wrestling"
fedName$(4)="Rising Sun Puroresu"
fedName$(5)="Wrestling Schools"
fedName$(6)="Hollywood"
fedShort$(0)="RIP"
fedShort$(1)="FO"
fedShort$(2)="AAW"
fedShort$(3)="UKW"
fedShort$(4)="RSP"
fedShort$(5)="Schools"
fedShort$(6)="Hollywood"
;init rosters
For count=1 To no_chars
 Repeat
  fed=Rnd(0,6)
 Until fedSize(fed)<charLimit
 fedSize(fed)=fedSize(fed)+1
 fedRoster(fed,fedSize(fed))=count
 charFed(count)=fed
Next
;init fed data
For fed=0 To 6
 fedPop(fed)=Rnd(10,50)
 fedRep(fed)=Rnd(40,60)
 fedMoney(fed)=Rnd(10000,100000)
 fedBooker(fed)=fedRoster(fed,1)
 If fed=>1 And fed=<4
  fedChampWorld(fed)=fedRoster(fed,2)
  fedChampInter(fed)=fedRoster(fed,3)
  fedChampTag1(fed)=fedRoster(fed,4)
  fedChampTag2(fed)=fedRoster(fed,5)
 Else
  fedChampWorld(fed)=0
  fedChampInter(fed)=0
  fedChampTag1(fed)=0
  fedChampTag2(fed)=0
 EndIf
 For count=1 To 10
  fedGym(fed,count)=0
 Next
 For count=1 To 100
  fedProd(fed,count)=0
 Next
Next
SaveFeds()
End Function

;RESTORE FEDERATIONS
filein=ReadFile("data/feds.dat")
  no_chars=ReadInt(filein)
  For count=0 To 6
   fedName$(count)=ReadString(filein)
   fedShort$(count)=ReadString(filein)
   fedSize(count)=ReadInt(filein)
   For cyc=1 To fedSize(count)
    fedRoster(count,cyc)=ReadInt(filein)
   Next
   fedPop(count)=ReadInt(filein)
   fedRep(count)=ReadInt(filein)
   fedMoney(count)=ReadInt(filein)
   fedBooker(count)=ReadInt(filein)
   fedChampWorld(count)=ReadInt(filein)
   fedChampInter(count)=ReadInt(filein)
   fedChampTag1(count)=ReadInt(filein)
   fedChampTag2(count)=ReadInt(filein)
   fedProducer(count)=ReadInt(filein)
   For prod=1 To 20
    fedProd(count,prod)=ReadInt(filein) 
   Next
   For gym=1 To 10
    fedGym(count,gym)=ReadInt(filein)  
   Next
  Next
  ;night progress
  segment=ReadInt(filein)
  week=ReadInt(filein)
  month=ReadInt(filein)
  year=ReadInt(filein)
  onair=ReadInt(filein)
  ;current arena
  tempBG=ReadInt(filein)
  tempGround=ReadInt(filein)
  tempRing=ReadInt(filein)
  tempApron=ReadInt(filein)
  optTribute=ReadInt(filein)
  tempRailings=ReadInt(filein)
  tempSigns=ReadInt(filein)
  tempVideo=ReadInt(filein)
  entAttendance=ReadInt(filein)
  entTotal=ReadInt(filein)
  entHardTotal=ReadInt(filein)
  ;inter details
  interFed=ReadInt(filein)
  interWeek=ReadInt(filein)
  interMonth=ReadInt(filein)
  optEntertain=ReadInt(filein)
  gamestate=ReadInt(filein)
CloseFile(filein)
;give CPU productions
For fed=0 To 6
  For count=1 To 19
   If fed<>1 Then fedProd(fed,count)=prodTime(count)
   If fedProd(fed,count)>prodTime(count) Then fedProd(fed,count)=prodTime(count)
  Next
Next
;load ratings & histories
RestoreHistories()
RestoreShows()

;SAVE FEDERATIONS
Function SaveFeds()
 fileout=WriteFile("data/feds.dat")
  WriteInt fileout,no_chars
  For count=0 To 6
   WriteString fileout,fedName$(count)
   WriteString fileout,fedShort$(count)
   WriteInt fileout,fedSize(count)
   For cyc=1 To fedSize(count)
    WriteInt fileout,fedRoster(count,cyc)
   Next
   WriteInt fileout,fedPop(count)
   WriteInt fileout,fedRep(count)
   fedMoney(count)=RoundOff(fedMoney(count),10)
   WriteInt fileout,fedMoney(count)
   WriteInt fileout,fedBooker(count)
   WriteInt fileout,fedChampWorld(count)
   WriteInt fileout,fedChampInter(count)
   WriteInt fileout,fedChampTag1(count)
   WriteInt fileout,fedChampTag2(count)
   WriteInt fileout,fedProducer(count)
   For prod=1 To 20
    WriteInt fileout,fedProd(count,prod) 
   Next
   For gym=1 To 10
    WriteInt fileout,fedGym(count,gym) 
   Next
  Next
  ;night progress
  WriteInt fileout,segment
  WriteInt fileout,week
  WriteInt fileout,month
  WriteInt fileout,year
  WriteInt fileout,onair
  ;current arena
  WriteInt fileout,tempBG
  WriteInt fileout,tempGround
  WriteInt fileout,tempRing
  WriteInt fileout,tempApron
  WriteInt fileout,optTribute
  WriteInt fileout,tempRailings
  WriteInt fileout,tempSigns
  WriteInt fileout,tempVideo
  WriteInt fileout,entAttendance
  WriteInt fileout,entTotal
  WriteInt fileout,entHardTotal
  ;inter details
  WriteInt fileout,interFed
  WriteInt fileout,interWeek
  WriteInt fileout,interMonth
  WriteInt fileout,optEntertain
  WriteInt fileout,gamestate
 CloseFile(fileout)
 SaveHistories()
End Function

;SAVE FEDERATION HISTORIES
Function SaveHistories()
 fileout=WriteFile("data/histories.dat")
  ;title histories
  For count=0 To 6
   WriteInt fileout,fedTitleHistEntries(count)
   For checker=1 To 100
    WriteInt fileout,fedTitleHistChar(count,checker)
    WriteInt fileout,fedTitleHistWeek(count,checker)
    WriteInt fileout,fedTitleHistMonth(count,checker)
    WriteInt fileout,fedTitleHistYear(count,checker)
   Next
   For checker=0 To 48
    WriteInt fileout,fedBusHist(count,checker)
   Next
  Next
 CloseFile(fileout)
End Function

;RESTORE FEDERATION HISTORIES
Function RestoreHistories() 
 filein=ReadFile("data/histories.dat")
  ;title histories
  For count=0 To 6
   fedTitleHistEntries(count)=ReadInt(filein)
   For checker=1 To 100
    fedTitleHistChar(count,checker)=ReadInt(filein)
    fedTitleHistWeek(count,checker)=ReadInt(filein)
    fedTitleHistMonth(count,checker)=ReadInt(filein)
    fedTitleHistYear(count,checker)=ReadInt(filein)
   Next
   For checker=0 To 48
    fedBusHist(count,checker)=ReadInt(filein)
   Next
  Next
 CloseFile(filein)
End Function

;SAVE TV STATUS
Function SaveShows()
 fileout=WriteFile("data/tvshows.dat")
  For count=1 To 10
   WriteString fileout,showName$(count)
   WriteInt fileout,showPop(count)
   WriteInt fileout,showOldPop(count)
   WriteInt fileout,showPos(count)
   WriteInt fileout,showOldPos(count)
  Next
 CloseFile(fileout)
End Function

;RESTORE TV STATUS
Function RestoreShows()
 filein=ReadFile("data/tvshows.dat")
  For count=1 To 10
   showName$(count)=ReadString(filein)
   showPop(count)=ReadInt(filein)
   showOldPop(count)=ReadInt(filein)
   showPos(count)=ReadInt(filein)
   showOldPos(count)=ReadInt(filein)
  Next
 CloseFile(filein)
End Function

;RESTORE CHARACTERS
LoadChars()
VerifyFeds()
VerifyRelations()
HomelessCheck()
;store values prior to training
For count=1 To no_chars
  charOldHealth(count)=charHealth(count)
  charOldPop(count)=charPop(count)
  If charTrain(count)<>2 And charTrain(count)<>8 Then charOldEnd(count)=charEnd(count)
  If charTrain(count)<>3 And charTrain(count)<>8 Then charOldStr(count)=charStr(count)
  If charTrain(count)<>4 And charTrain(count)<>8 Then charOldSkl(count)=charSkl(count)
  If charTrain(count)<>5 And charTrain(count)<>8 Then charOldAgl(count)=charAgl(count)
  If charTrain(count)<>6 And charTrain(count)<>8 Then charOldCharm(count)=charCharm(count)
  If charTrain(count)<>7 And charTrain(count)<>8 Then charOldTough(count)=charTough(count)
  charOldHap(count)=charHap(count)
  charOldAtt(count)=charAtt(count)
Next

;TRADE WRESTLER
Function Trade(who,source,target)
 ;find spot in current roster
 spot=0
 For count=1 To fedSize(source)
  If fedRoster(source,count)=who Then spot=count : Exit
 Next
 ;remove relationships
 charFriend(who)=0
 charEnemy(who)=0
 charManager(who)=0
 For count=1 To fedSize(source)
  If charFriend(fedRoster(source,count))=who Then charFriend(fedRoster(source,count))=0
  If charEnemy(fedRoster(source,count))=who Then charEnemy(fedRoster(source,count))=0
  If charManager(fedRoster(source,count))=who Then charManager(fedRoster(source,count))=0
 Next
 If charTrain(who)>0 Then StopTraining(who)
 ;delete from source roster
 For count=spot To fedSize(source)-1
  fedRoster(source,count)=fedRoster(source,count+1)
 Next
 fedSize(source)=fedSize(source)-1
 ;add to target roster
 fedSize(target)=fedSize(target)+1
 fedRoster(target,fedSize(target))=who
 charFed(who)=target
 ;reassign any title belts
 randy=Rnd(1,fedSize(source))
 If fedBooker(source)=who Then fedBooker(source)=fedRoster(source,randy)
 ;If fedChampWorld(source)=who Then fedChampWorld(source)=fedRoster(source,randy)
 ;If fedChampInter(source)=who Then fedChampInter(source)=fedRoster(source,randy)
 ;If fedChampTag1(source)=who Then fedChampTag1(source)=fedRoster(source,randy)
 ;If fedChampTag2(source)=who Then fedChampTag2(source)=fedRoster(source,randy)
 SaveFeds()
 SaveAllChars()
End Function

;------------------------------- NEW NIGHT! -------------------------------
Function NewNight()
 Charts(0)
 If month=12 And week=4 Then WorldLeaders(0)
 ;progress world
 segment=0
 week=week+1
 If week>4 Then month=month+1 : week=1
 If month>12 Then year=year+1 : month=1
 If week=4 Then ppv=month
 entTotal=0 : entHardTotal=0
 ;PRODUCTIONS
 produced=0 : halted=0
 For fed=1 To 6
  If fedProducer(fed)>0 And fedProducer(fed)<>20
   If fedMoney(fed)>0 
    fedProd(fed,fedProducer(fed))=fedProd(fed,fedProducer(fed))+1 
    fedMoney(fed)=fedMoney(fed)-prodFee(fedProducer(fed))
   Else 
    halted=1
   EndIf
   If fedProd(fed,fedProducer(fed))=>prodTime(fedProducer(fed))
    fedProd(fed,fedProducer(fed))=prodTime(fedProducer(fed))
    If fed=1 Then produced=fedProducer(fed)
    ;auto apply music
    If produced=8
     For count=1 To fedSize(1)
      If charTheme(fedRoster(1,count))=0 Then charTheme(fedRoster(1,count))=Rnd(0,no_themes)
     Next
    EndIf
    ;auto apply light
    If produced=9
     For count=1 To fedSize(1)
      If charLight(fedRoster(1,count))=0 Then charLight(fedRoster(1,count))=Rnd(0,1)
     Next
    EndIf
    fedProducer(fed)=20
   EndIf
  EndIf
 Next
 ;PROGRESS CHARACTERS
 For count=1 To no_chars
  ;store old values
  charOldHealth(count)=charHealth(count)
  charOldPop(count)=charPop(count)
  If charTrain(count)<>2 And charTrain(count)<>8 Then charOldEnd(count)=charEnd(count)
  If charTrain(count)<>3 And charTrain(count)<>8 Then charOldStr(count)=charStr(count)
  If charTrain(count)<>4 And charTrain(count)<>8 Then charOldSkl(count)=charSkl(count)
  If charTrain(count)<>5 And charTrain(count)<>8 Then charOldAgl(count)=charAgl(count)
  If charTrain(count)<>6 And charTrain(count)<>8 Then charOldCharm(count)=charCharm(count)
  If charTrain(count)<>7 And charTrain(count)<>8 Then charOldTough(count)=charTough(count)
  charOldHap(count)=charHap(count)
  charOldAtt(count)=charAtt(count)
  ;experience
  If charArrived(count)=1 Then charContract(count)=charContract(count)-1
  If charContract(count)<0 Then charContract(count)=0
  If week=1 And month=1 And charFed(count)>0 Then charAge(count)=charAge(count)+1
  charCostumeChange(count)=charCostumeChange(count)-1
  If charCostumeChange(count)<0 Then charCostumeChange(count)=0
  charStyleChange(count)=charStyleChange(count)-1
  If charStyleChange(count)<0 Then charStyleChange(count)=0
  ;don't complain if unavailable
  If charInjury(count)>0 Or charTrain(count)>0 Or charVacant(count)>0 Or charHealth(count)<200 Or count=fedBooker(charFed(count)) Then charWorked(count)=1
  ;availablity
  If charTrain(count)>1 Then charHealth(count)=charHealth(count)+Rnd(10,30)
  If charTrain(count)=<1 And charInjury(count)=0 And fedProd(charFed(count),1)<prodTime(1) Then charHealth(count)=charHealth(count)+Rnd(50,80)
  If charTrain(count)=<1 And charInjury(count)=0 And fedProd(charFed(count),1)=prodTime(1) Then charHealth(count)=charHealth(count)+Rnd(80,120)
  If charInjury(count)>0 And fedProd(charFed(count),2)=prodTime(2) Then charHealth(count)=charHealth(count)+Rnd(50,80)
  If charHealth(count)>200 Then charHealth(count)=200 
  If charFed(count)=1
   charOldInjury(count)=charInjury(count)
   charOldVacant(count)=charVacant(count)
   If charInjury(count)>1 Then charInjury(count)=charInjury(count)-1
   If charVacant(count)>1 Then charVacant(count)=charVacant(count)-1
  Else
   charInjury(count)=charInjury(count)-1
   If charInjury(count)<0 Then charInjury(count)=0
   charVacant(count)=charVacant(count)-1
   If charVacant(count)<0 Then charVacant(count)=0
   If charTrain(count)=1 Then StopTraining(count)
  EndIf
  ;training developments
  range=(charAtt(count)/20)
  If fedProd(charFed(count),18)=prodTime(18) Then range=range+1
  If charTrain(count)=2 And charAge(count)<retireAge Then charEnd(count)=charEnd(count)+Rnd(0,range)
  If charTrain(count)=3 And charAge(count)<retireAge Then charStr(count)=charStr(count)+Rnd(0,range)
  If charTrain(count)=4 And charAge(count)<retireAge Then charSkl(count)=charSkl(count)+Rnd(0,range)
  If charTrain(count)=5 And charAge(count)<retireAge Then charAgl(count)=charAgl(count)+Rnd(0,range)
  If charTrain(count)=6 Then charCharm(count)=charCharm(count)+Rnd(0,range)
  If charTrain(count)=7 And charAge(count)<retireAge Then charTough(count)=charTough(count)+Rnd(0,range)
  If fedProd(charFed(count),18)=prodTime(18) Then range=2 Else range=1
  If charTrain(count)=8
   If charAge(count)<retireAge Then charEnd(count)=charEnd(count)+Rnd(0,range)
   If charAge(count)<retireAge Then charStr(count)=charStr(count)+Rnd(0,range)
   If charAge(count)<retireAge Then charSkl(count)=charSkl(count)+Rnd(0,range)
   If charAge(count)<retireAge Then charAgl(count)=charAgl(count)+Rnd(0,range)
   charCharm(count)=charCharm(count)+Rnd(0,range)
   If charAge(count)<retireAge Then charTough(count)=charTough(count)+Rnd(0,range)
  EndIf
  ;steroid bonus
  If charRoided(count)=1
   If charTrain(count)=2 Then charEnd(count)=charEnd(count)+Rnd(1,5)
   If charTrain(count)=3 Then charStr(count)=charStr(count)+Rnd(1,5)
   If charTrain(count)=4 Then charSkl(count)=charSkl(count)+Rnd(1,5)
   If charTrain(count)=5 Then charAgl(count)=charAgl(count)+Rnd(1,5)
   If charTrain(count)=7 Then charTough(count)=charTough(count)+Rnd(1,5)
   If charTrain(count)=8
    charEnd(count)=charEnd(count)+1
    charStr(count)=charStr(count)+1
    charSkl(count)=charSkl(count)+1
    charAgl(count)=charAgl(count)+1
    charTough(count)=charTough(count)+1
   EndIf
  EndIf
  ;popularity wanes with abscence
  If charInjury(count)>0 Or charTrain(count)>0 Or charVacant(count)>0 Or charWorked(count)=0
   If charFed(count)=1 Then charPop(count)=charPop(count)-Rnd(0,1) : charHap(count)=charHap(count)-Rnd(0,1)
  EndIf
  ;deceased blocks
  If charFed(count)=0
   charContract(count)=0 : charInjury(count)=0 : charHealth(count)=0
   charVacant(count)=0 : charTrain(count)=0
  EndIf
  ;BASIC CPU FED SIMULATION
  If charFed(count)=>2 And charFed(count)=<5
   randy=Rnd(0,(5-GetValueRating(count)))
   If randy=0 And charHealth(count)>100 And CheckActive(count)=1 ;fight a match
    charMatches(count)=charMatches(count)+1
    charHealth(count)=charHealth(count)-Rnd(50,200)
    factor=(GetValueRating(count)+1)/2
    rando=Rnd(-(factor+1),factor)
    charPop(count)=charPop(count)+rando : charHap(count)=charHap(count)+rando
    If count=fedChampWorld(charFed(count)) Then charPop(count)=charPop(count)+1 : charHap(count)=charHap(count)+1
    If count=fedChampInter(charFed(count)) Then charPop(count)=charPop(count)+Rnd(0,1) : charHap(count)=charHap(count)+Rnd(0,1)  
    If count=fedChampTag1(charFed(count)) Then charPop(count)=charPop(count)+Rnd(0,1) : charHap(count)=charHap(count)+Rnd(0,1)  
    If count=fedChampTag2(charFed(count)) Then charPop(count)=charPop(count)+Rnd(0,1) : charHap(count)=charHap(count)+Rnd(0,1) 
    randy=Rnd(0,charTough(count)) 
    If randy=<2 ;injury?
     charInjury(count)=Rnd(1,20)
     charEnd(count)=charEnd(count)-Rnd(0,5) : charStr(count)=charStr(count)-Rnd(0,5)
     charSkl(count)=charSkl(count)-Rnd(0,5) : charAgl(count)=charAgl(count)-Rnd(0,5)
     charTough(count)=charTough(count)-Rnd(0,5) : charHap(count)=charHap(count)-Rnd(0,5)
    EndIf  
   EndIf
   randy=Rnd(0,150)
   If randy=0 And CheckActive(count)=1 Then charVacant(count)=Rnd(1,10)
   randy=Rnd(0,80) ;other developments
   If charAge(count)<retireAge Then range=4 Else range=0
   If randy=0 Then charEnd(count)=charEnd(count)+Rnd(-3,range)
   If randy=1 Then charStr(count)=charStr(count)+Rnd(-3,range) 
   If randy=2 Then charSkl(count)=charSkl(count)+Rnd(-3,range)
   If randy=3 Then charAgl(count)=charAgl(count)+Rnd(-3,range)
   If randy=4 Then charCharm(count)=charCharm(count)+Rnd(-3,3)
   If randy=5 Then charTough(count)=charTough(count)+Rnd(-3,range)
   If randy=6 Then charHap(count)=charHap(count)+Rnd(-3,3) 
   If randy=7 Then charAtt(count)=charAtt(count)+Rnd(-3,3)
   ;new relationships
   randy=Rnd(0,300) : rando=fedRoster(charFed(count),Rnd(0,fedSize(charFed(count))))
   If randy=0 Then charFriend(count)=rando : charManager(count)=rando
   If randy=1 Then charEnemy(count)=rando
   If randy=2 Then charManager(count)=0
   randy=Rnd(0,300)
   If randy=0 Then charRealFriend(count)=Rnd(1,no_chars)
   If randy=1 Then charRealEnemy(count)=Rnd(1,no_chars)
   If randy=2 Then charRealFriend(count)=0
   If randy=3 Then charRealEnemy(count)=0
   randy=Rnd(0,300)
   If randy=0 And GetHeels(charFed(count))=GetFaces(charFed(count)) Then charHeel(count)=Rnd(0,1)
   If randy=0 And GetHeels(charFed(count))<GetFaces(charFed(count)) Then charHeel(count)=1
   If randy=0 And GetHeels(charFed(count))>GetFaces(charFed(count)) Then charHeel(count)=0
   ;title changes
   randy=Rnd(0,GetValueRating(count)*3)
   If randy=0 And count=fedChampInter(charFed(count)) Then fedChampInter(charFed(count))=fedRoster(charFed(count),Rnd(1,fedSize(charFed(count))))
   If randy=1 And (count=fedChampTag1(charFed(count)) Or count=fedChampTag2(charFed(count))) Then fedChampTag1(charFed(count))=fedRoster(charFed(count),Rnd(1,fedSize(charFed(count)))) : fedChampTag2(charFed(count))=fedRoster(charFed(count),Rnd(1,fedSize(charFed(count))))
   If charFed(count)<>5
    If fedChampInter(charFed(count))=0 Or charFed(fedChampInter(charFed(count)))<>charFed(count) Then fedChampInter(charFed(count))=fedRoster(charFed(count),Rnd(1,fedSize(charFed(count))))
    If fedChampTag1(charFed(count))=0 Or charFed(fedChampTag1(charFed(count)))<>charFed(count) Then fedChampTag1(charFed(count))=fedRoster(charFed(count),Rnd(1,fedSize(charFed(count))))
    If fedChampTag2(charFed(count))=0 Or charFed(fedChampTag2(charFed(count)))<>charFed(count) Then fedChampTag2(charFed(count))=fedRoster(charFed(count),Rnd(1,fedSize(charFed(count))))
   EndIf
   ;costume changes
   randy=Rnd(0,800)
   If randy=0 Or randy=1
    Repeat
     charBody1(count)=Rnd(1,no_bodies)
    Until bodyRace(charBody1(count))=headRace(charHead1(count)) Or bodyRace(charBody1(count))=0
   EndIf
   If randy=0 Or randy=2
    Repeat
     charLegs1(count)=Rnd(1,no_legs)
    Until legsRace(charLegs1(count))=headRace(charHead1(count)) Or legsRace(charLegs1(count))=0
   EndIf
   ;auto contracts
   randy=Rnd(0,(6-GetValueRating(count)))
   If randy=0 And charContract(count)=0 And charFed(count)<>5
    charContract(count)=Rnd(4,35) : charHap(count)=charHap(count)+Rnd(0,5)
  	charSalary(count)=charSalary(count)+((charSalary(count)/100)*(charContract(count)/2))
  	charSalary(count)=RoundOff(charSalary(count),10)
   EndIf
  EndIf
  ;FIDDLES
  If fedBooker(1)=count And charContract(count)<2 Then charContract(count)=2 ;always on contract
  If fedBooker(1)=0 Or charFed(fedBooker(1))<>1 Then fedBooker(1)=fedRoster(1,Rnd(1,fedSize(1))) ;always a booker
 Next
 VerifyFeds()
 SaveAllChars()
 SaveFeds()
 onair=1 : screen=24
End Function

;STOP TRAINING CODE
Function StopTraining(guy)
   charTrain(guy)=0 : charRoided(guy)=0
   For gym=1 To 10 
    If fedGym(charFed(guy),gym)=guy Then fedGym(charFed(guy),gym)=0
   Next
End Function

;VERIFY FEDERATION
Function VerifyFeds()
 For fed=0 To 6
  For count=1 To fedSize(fed)
   charFed(fedRoster(fed,count))=fed
  Next
 Next
End Function

;VERIFY RELATIONSHIPS
Function VerifyRelations()
 For count=1 To no_chars
  If charFed(charFriend(count))<>charFed(count) Then charFriend(count)=0
  If charFed(charEnemy(count))<>charFed(count) Then charEnemy(count)=0
  If charFed(charManager(count))<>charFed(count) Then charManager(count)=0
  If charFed(charRealEnemy(count))=0 Then charRealEnemy(count)=0 
 Next
End Function

;REHOUSE WRESTLERS
Function HomelessCheck()
 For count=1 To no_chars
  ;find homeless guys
  housed=0
  For fed=0 To 6
   For checker=1 To fedSize(fed)
    If fedRoster(fed,checker)=count Then housed=1
   Next
  Next
  ;place somewhere else
  If housed=0
   Repeat
    If fedSize(5)<charLimit Then fed=5 Else fed=Rnd(1,6)
   Until fedSize(fed)<charLimit
   fedSize(fed)=fedSize(fed)+1
   fedRoster(fed,fedSize(fed))=count
   charFed(count)=fed
  EndIf
 Next
End Function

;CALCULATE WRESTLER VALUE (out of 840)
Function GetValue(guy)
 valPop=charPop(guy)-30
 If valPop<0 Then valPop=0
 valPop=valPop*5
 valEnd=charEnd(guy)-30
 If valEnd<0 Then valEnd=0
 valStr=charStr(guy)-30
 If valStr<0 Then valStr=0
 valSkl=charSkl(guy)-30
 If valSkl<0 Then valSkl=0
 valAgl=charAgl(guy)-30
 If valAgl<0 Then valAgl=0
 valCharm=charCharm(guy)-30
 If valCharm<0 Then valCharm=0
 valTough=charTough(guy)-30
 If valTough<0 Then valTough=0
 value=valPop+valEnd+valStr+valSkl+valAgl+valCharm+valTough
 If charAge(guy)<retireAge Then value=value/7 Else value=value/8
 If value>99 Then value=99
 If value<1 Then value=1
 Return value
End Function

;CALCULATE WRESTLER VALUE RATING (out of 5)
Function GetValueRating(guy)
 value=GetValue(guy)
 rating=1
 If value=>25 And value<45 Then rating=2
 If value=>45 And value<60 Then rating=3
 If value=>60 And value<75 Then rating=4
 If value=>75 Then rating=5
 Return rating
End Function

Function GetFedValue(fedder)
 value=0
 For count=1 To fedSize(fedder)
  value=value+GetValueRating(fedRoster(fedder,count))
 Next
 divider=fedSize(fedder)-(fedSize(fedder)/4)
 value=value/divider
 Return value
End Function

;////////// 19. AFTERMATH ///////////////////////////////////////////////////
Function Aftermath()
 ClsColor 0,0,0
 ;response
 vCrowdMax#=1 : vCrowd#=1
 ;If entRating=1 Then Pop(0,8,0.7)
 ;If entRating=2 Then Pop(0,5,0.7)
 ;If entRating=3 Then Pop(0,10,0.5)
 If entRating=4 Then Pop(0,10,0.5)
 If entRating=5 Then Pop(0,10,1.1)
 ;maintain the pain!
 For count=1 To no_plays
  If optLength=1 Then pHealth(count)=pHealth(count)*2 : pHealthMax(count)=pHealthMax(count)*2
  charHealth(pChar(count))=pHealth(count)
  If count>no_wrestlers
   If charInjury(pChar(count))=>1 And pInjured(count)=2 Then charInjury(pChar(count))=charInjury(pChar(count))+Rnd(1,5) ;made one worse
   If charInjury(pChar(count))=0 And pInjured(count)=1 Then charInjury(pChar(count))=Rnd(1,5) ;picked up a small injury
   If charInjury(pChar(count))=0 And pInjured(count)=2 Then charInjury(pChar(count))=Rnd(4,30) ;picked up a bad injury
  EndIf
 Next
 ;aftermath details
 For cyc=1 To no_wrestlers
  ;init values
  charNewHealth(pChar(cyc))=charHealth(pChar(cyc))
  charNewPop(pChar(cyc))=charPop(pChar(cyc))
  charNewEnd(pChar(cyc))=charEnd(pChar(cyc))
  charNewStr(pChar(cyc))=charStr(pChar(cyc))
  charNewSkl(pChar(cyc))=charSkl(pChar(cyc))
  charNewAgl(pChar(cyc))=charAgl(pChar(cyc))
  charNewCharm(pChar(cyc))=charCharm(pChar(cyc))
  charNewTough(pChar(cyc))=charTough(pChar(cyc))
  charNewHap(pChar(cyc))=charHap(pChar(cyc))
  charNewAtt(pChar(cyc))=charAtt(pChar(cyc))
  ;standard developments
  If fedProd(fed,1)=prodTime(1) And sparring=0 And rMins=>2 Then charNewHealth(pChar(cyc))=charHealth(pChar(cyc))+Rnd(1,25)
  If charNewHealth(pChar(cyc))>pHealthMax(cyc) Then charNewHealth(pChar(cyc))=pHealthMax(cyc)
  If winner=cyc Or pTeam(cyc)=pTeam(winner) ;regular winner
   charNewPop(pChar(cyc))=charPop(pChar(cyc))+Rnd(0,2)
   charNewHap(pChar(cyc))=charHap(pChar(cyc))+Rnd(0,2)
   charNewAtt(pChar(cyc))=charAtt(pChar(cyc))-Rnd(0,1)
   If interWeek=week And interMonth=month Then charNewPop(pChar(cyc))=charPop(pChar(cyc))+10
  EndIf
  If winner=cyc And champLine=4 And wintype<>3 ;book winner
   charNewPop(pChar(cyc))=charNewPop(pChar(cyc))+Rnd(0,5)
   charNewHap(pChar(cyc))=charNewHap(pChar(cyc))+Rnd(1,10)
  EndIf
  If winner=cyc And champLine=5 And wintype<>3 ;retirement winner
   charNewPop(pChar(cyc))=charNewPop(pChar(cyc))+Rnd(0,5)
   charNewHap(pChar(cyc))=charNewHap(pChar(cyc))+Rnd(1,10)
  EndIf
  If (winner=cyc Or pTeam(cyc)=pTeam(winner)) And teams>0 And tmGuys(pTeam(cyc))<tmGuys(tmEnemy(pTeam(cyc))) ;handicap winner
   charNewPop(pChar(cyc))=charNewPop(pChar(cyc))+Rnd(0,5)
   charNewHap(pChar(cyc))=charNewHap(pChar(cyc))+Rnd(0,5)
   charNewAtt(pChar(cyc))=charNewAtt(pChar(cyc))-Rnd(0,3)
  EndIf
  If winner=cyc And matchtype=4 And no_wrestlers>2 ;rumble winner
   charNewPop(pChar(cyc))=charNewPop(pChar(cyc))+Rnd(0,2)
   charNewHap(pChar(cyc))=charNewHap(pChar(cyc))+Rnd(0,3)
   charNewAtt(pChar(cyc))=charNewAtt(pChar(cyc))-Rnd(0,5)
  EndIf
  If winner=cyc And champLine=1 And oldWorldChamp<>pChar(cyc) And wintype<>3 ;World title winner
   charNewPop(pChar(cyc))=charNewPop(pChar(cyc))+Rnd(1,3)
   charNewHap(pChar(cyc))=charNewHap(pChar(cyc))+Rnd(1,5)
   charNewAtt(pChar(cyc))=charNewAtt(pChar(cyc))-Rnd(0,5)
  EndIf
  If winner=cyc And champLine=1 And oldWorldChamp=pChar(cyc) And wintype<>3 ;World title defence
   charNewPop(pChar(cyc))=charNewPop(pChar(cyc))+Rnd(0,2)
   charNewHap(pChar(cyc))=charNewHap(pChar(cyc))+Rnd(1,5)
   charNewAtt(pChar(cyc))=charNewAtt(pChar(cyc))-Rnd(0,3)
  EndIf
  If winner=cyc And champLine=>2 And wintype<>3 ;other title winner
   charNewPop(pChar(cyc))=charNewPop(pChar(cyc))+Rnd(0,2)
   charNewHap(pChar(cyc))=charNewHap(pChar(cyc))+Rnd(0,3)
   charNewAtt(pChar(cyc))=charNewAtt(pChar(cyc))-Rnd(0,3)
  EndIf
  If winner=cyc And wintype<>3 And charInjury(loser)=0 ;squash bonus
   If (optLength=0 And rMins<2) Or charHealth(pChar(cyc))=>charHealth(pChar(loser))+100
    charNewPop(pChar(cyc))=charNewPop(pChar(cyc))+Rnd(0,3)
    charNewHap(pChar(cyc))=charNewHap(pChar(cyc))+Rnd(1,5)
    charNewAtt(pChar(cyc))=charAtt(pChar(cyc))-Rnd(1,5)
   EndIf
  EndIf
  If winner=cyc And pInjured(cyc)>0 Then charNewPop(pChar(cyc))=charNewPop(pChar(cyc))+Rnd(0,3) ;bonus for injured victory
  If winner=cyc And wintype=2 Then charNewPop(pChar(cyc))=charNewPop(pChar(cyc))+Rnd(0,1) ;bonus for submission
  If winner=cyc And wintype=4 Then charNewPop(pChar(cyc))=charNewPop(pChar(cyc))+Rnd(0,2) ;bonus for KO
  If winner=cyc And champLine=6 Then charNewHap(pChar(cyc))=charNewHap(pChar(cyc))+Rnd(1,15) ;money delight
  If winner=cyc And champLine=7 Then charNewHap(pChar(cyc))=charNewHap(pChar(cyc))+Rnd(5,25) ;BIG money delight
  If winner>0 And winner<>cyc And pTeam(cyc)<>pTeam(winner) ;lost
   charNewPop(pChar(cyc))=charPop(pChar(cyc))-Rnd(0,1)
   charNewHap(pChar(cyc))=charHap(pChar(cyc))-Rnd(0,2)
   charNewAtt(pChar(cyc))=charAtt(pChar(cyc))+Rnd(-1,1)
   If interWeek=week And interMonth=month Then charNewPop(pChar(cyc))=charPop(pChar(cyc))-10
  EndIf
  If winner>0 And winner<>cyc And loser=cyc And (teams>0 Or no_wrestlers>2) ;took the fall
   charNewPop(pChar(cyc))=charNewPop(pChar(cyc))-Rnd(0,2)
   charNewHap(pChar(cyc))=charNewHap(pChar(cyc))-Rnd(1,3)
   charNewAtt(pChar(cyc))=charNewAtt(pChar(cyc))+Rnd(0,2)
  EndIf
  If winner>0 And loser=cyc And wintype<>3 ;squashed!
   If rMins<1 Or (optLength=0 And rMins<2) Or charHealth(pChar(winner))=>charHealth(pChar(cyc))+100
    charNewPop(pChar(cyc))=charNewPop(pChar(cyc))-Rnd(1,3)
    charNewHap(pChar(cyc))=charNewHap(pChar(cyc))-Rnd(1,6)
    charNewAtt(pChar(cyc))=charNewAtt(pChar(cyc))+Rnd(0,3)
   EndIf
  EndIf
  If (loser=cyc Or pTeam(cyc)=pTeam(loser)) And teams>0 And tmGuys(pTeam(cyc))>tmGuys(tmEnemy(pTeam(cyc))) ;handicap loser
   charNewPop(pChar(cyc))=charNewPop(pChar(cyc))-Rnd(0,3)
   charNewHap(pChar(cyc))=charNewHap(pChar(cyc))-Rnd(0,3)
   charNewAtt(pChar(cyc))=charNewAtt(pChar(cyc))+Rnd(0,3)
  EndIf
  If loser=cyc And champLine=4 And oldBooker=pChar(cyc) ;book loser
   charNewPop(pChar(cyc))=charNewPop(pChar(cyc))-Rnd(0,5)
   charNewHap(pChar(cyc))=charNewHap(pChar(cyc))-Rnd(1,10)
  EndIf
  If loser=cyc And champLine=5 ;retirement loser
   charNewPop(pChar(cyc))=charNewPop(pChar(cyc))-Rnd(0,5)
   charNewHap(pChar(cyc))=charNewHap(pChar(cyc))-Rnd(1,10)
  EndIf
  If loser=cyc And wintype=2 Then charNewPop(pChar(cyc))=charNewPop(pChar(cyc))-Rnd(0,1) : charNewHap(pChar(cyc))=charNewHap(pChar(cyc))-Rnd(0,1) ;bonus for submission
  If loser=cyc And wintype=4 Then charNewPop(pChar(cyc))=charNewPop(pChar(cyc))-Rnd(0,2) : charNewHap(pChar(cyc))=charNewHap(pChar(cyc))-Rnd(0,1) ;bonus for KO
  If winner=cyc And charPop(winner)<charPop(loser) Then charNewPop(pChar(cyc))=charNewPop(pChar(cyc))+1 : charNewHap(pChar(cyc))=charNewHap(pChar(cyc))+Rnd(0,1) ;underdog bonus
  If loser=cyc And charPop(winner)<charPop(loser) Then charNewPop(pChar(cyc))=charNewPop(pChar(cyc))-1 : charNewHap(pChar(cyc))=charNewHap(pChar(cyc))-Rnd(0,1) ;underdog punishment
  If winner=cyc And charPop(winner)<charPop(loser)-30 Then charNewPop(pChar(cyc))=charNewPop(pChar(cyc))+1 : charNewHap(pChar(cyc))=charNewHap(pChar(cyc))+Rnd(0,1) ;further underdog bonus
  If loser=cyc And charPop(winner)<charPop(loser)-30 Then charNewPop(pChar(cyc))=charNewPop(pChar(cyc))-1 : charNewHap(pChar(cyc))=charNewHap(pChar(cyc))-Rnd(0,1) ;further underdog punishment
  If entRating=1 Then charNewHap(pChar(cyc))=charNewHap(pChar(cyc))-1 : charNewPop(pChar(cyc))=charNewPop(pChar(cyc))-Rnd(0,1) ;bad match blues
  If entRating=5 Then charNewHap(pChar(cyc))=charNewHap(pChar(cyc))+Rnd(0,1) : charNewPop(pChar(cyc))=charNewPop(pChar(cyc))+Rnd(0,1) ;great match bonus
  checker=0
  For count=1 To no_wrestlers
   If pChar(count)=charRealFriend(pChar(cyc)) And pChar(count)<>pChar(cyc) Then checker=pChar(count)
  Next
  If checker=1 Then charNewHap(pChar(cyc))=charNewHap(pChar(cyc))+Rnd(0,1) ;friendship bonus
  ;spontaneous developments
  If charAge(pChar(cyc))=>retireAge range=0 Else range=3 ;old age issues
  If sparring=0 Then rinus=-1 Else rinus=-3
  If rMins=>1 Then randy=Rnd(0,5) Else randy=1
  If randy=0 Then charNewEnd(pChar(cyc))=charEnd(pChar(cyc))+Rnd(-rinus,range)
  If rMins=>1 Then randy=Rnd(0,5) Else randy=1
  If randy=0 Then charNewStr(pChar(cyc))=charStr(pChar(cyc))+Rnd(-rinus,range)
  If rMins=>1 Then randy=Rnd(0,5) Else randy=1
  If randy=0 Then charNewSkl(pChar(cyc))=charSkl(pChar(cyc))+Rnd(-rinus,range)
  If rMins=>1 Then randy=Rnd(0,5) Else randy=1
  If randy=0 Then charNewAgl(pChar(cyc))=charAgl(pChar(cyc))+Rnd(-rinus,range)
  If rMins=>1 Then randy=Rnd(0,5) Else randy=1
  If randy=0 And promo>0 Then charNewCharm(pChar(cyc))=charCharm(pChar(cyc))+Rnd(-rinus,3)
  If rMins=>1 Then randy=Rnd(0,5) Else randy=1
  If randy=0 Then charNewTough(pChar(cyc))=charTough(pChar(cyc))+Rnd(-rinus,range)
  If rMins=>1 Then randy=Rnd(0,5) Else randy=1
  If randy=0 Then charNewAtt(pChar(cyc))=charNewAtt(pChar(cyc))+Rnd(-rinus,3)
  ;evade certain effects when training
  If sparring=1
   charNewPop(pChar(cyc))=charOldPop(pChar(cyc))
   charNewHap(pChar(cyc))=charOldHap(pChar(cyc))
   charNewAtt(pChar(cyc))=charOldAtt(pChar(cyc))
  EndIf
  ;get events - urgent events
  charEvent(pChar(cyc))=0
  If charInjury(pChar(cyc))=0 And pInjured(cyc)=1 Then charEvent(pChar(cyc))=1
  If pInjured(cyc)=2 Then charEvent(pChar(cyc))=2
  randy=Rnd(0,6)
  If pInjured(cyc)=2 And randy=0 Then charEvent(pChar(cyc))=3 ;crippled!
  If pInjured(cyc)=2 And randy=1 And pChar(cyc)<>fedBooker(1) Then charEvent(pChar(cyc))=4 ;dead!!!
  randy=Rnd(0,20)
  If charInjury(pChar(cyc))=0 And pInjured(cyc)>0 And randy=0 Then charEvent(pChar(cyc))=8 ;faking!
  If charEvent(pChar(cyc))=0 And loser=cyc And champLine=5 Then charEvent(pChar(cyc))=13 ;retired!
  ;non-urgent events
  If charEvent(pChar(cyc))=0 And sparring=0
   randy=Rnd(0,charTough(pChar(cyc)))
   If pBloody(cyc)=1 And randy<5 Then charEvent(pChar(cyc))=5 ;excessive bleeding
   randy=Rnd(0,((charHap(pChar(cyc))/3)+(charAtt(pChar(cyc))/2)))
   If loser=cyc And randy=0 Then charEvent(pChar(cyc))=6 ;sulk at loss
   randy=Rnd(0,charAtt(pChar(cyc)))
   If randy=0 Then charEvent(pChar(cyc))=7 ;make enemy
   checker=0
   For count=1 To no_wrestlers
    If pChar(count)=charRealEnemy(pChar(cyc)) And pChar(count)<>pChar(cyc) Then checker=pChar(count)
   Next
   randy=Rnd(0,charAtt(checker)/2)
   If randy=0 And checker>0 Then charEvent(pChar(cyc))=9 ;worked stiff
   randy=Rnd(0,10+(2*no_wrestlers))
   If randy=0 And entRating=>4 Then charEvent(pChar(cyc))=10 ;make friends
   randy=Rnd(0,charTough(pChar(cyc))/2)
   If randy=<1 And entHardCast>100 And charTough(pChar(cyc))<50 Then charEvent(pChar(cyc))=11 ;disgusted
   randy=Rnd(0,50-(charTough(pChar(cyc))/2))
   If randy=<1 And entHardCast<50 And charTough(pChar(cyc))>50 And rMins=>2 Then charEvent(pChar(cyc))=12 ;bored
   randy=Rnd(0,charAtt(pChar(cyc))/2)
   If randy=0 Then charEvent(pChar(cyc))=14 ;gone home early
  EndIf
  ;noteworthy events
  If charEvent(pChar(cyc))=0 And sparring=0
   If charHeel(pChar(cyc))=0 And pHeel(cyc)=1 Then charEvent(pChar(cyc))=20 ;turned heel
   If charHeel(pChar(cyc))=1 And pHeel(cyc)=0 Then charEvent(pChar(cyc))=21 ;turned face   
  EndIf
  ;apply event
  If charEvent(pChar(cyc))=1 ;injured
   charNewEnd(pChar(cyc))=charEnd(pChar(cyc))-Rnd(0,5)
   charNewStr(pChar(cyc))=charStr(pChar(cyc))-Rnd(0,5)
   charNewSkl(pChar(cyc))=charSkl(pChar(cyc))-Rnd(0,5)
   charNewAgl(pChar(cyc))=charAgl(pChar(cyc))-Rnd(1,10)
   charNewTough(pChar(cyc))=charTough(pChar(cyc))-Rnd(0,5)
   charNewHap(pChar(cyc))=charNewHap(pChar(cyc))-Rnd(0,5)
   charInjury(pChar(cyc))=Rnd(1,5)
  EndIf
  If charEvent(pChar(cyc))=2 ;badly injured
   charNewEnd(pChar(cyc))=charEnd(pChar(cyc))-Rnd(10,30)
   charNewStr(pChar(cyc))=charStr(pChar(cyc))-Rnd(10,30)
   charNewSkl(pChar(cyc))=charSkl(pChar(cyc))-Rnd(10,30)
   charNewAgl(pChar(cyc))=charAgl(pChar(cyc))-Rnd(10,30)
   charNewTough(pChar(cyc))=charTough(pChar(cyc))-Rnd(10,30)
   charNewHap(pChar(cyc))=charNewHap(pChar(cyc))-Rnd(10,30)
   charInjury(pChar(cyc))=Rnd(5,20)
   fedRep(1)=fedRep(1)-1
  EndIf
  If charEvent(pChar(cyc))=3 ;crippled
   charNewEnd(pChar(cyc))=1
   charNewStr(pChar(cyc))=1
   charNewSkl(pChar(cyc))=1
   charNewAgl(pChar(cyc))=1
   charNewTough(pChar(cyc))=1
   charNewHap(pChar(cyc))=1
   charInjury(pChar(cyc))=Rnd(10,30)
   fedRep(1)=fedRep(1)-5
  EndIf
  If charEvent(pChar(cyc))=4 ;dead
   Trade(pChar(cyc),fed,0) : charInjury(pChar(cyc))=0
   fedPop(1)=fedPop(1)-5 : fedRep(1)=fedRep(1)-10
  EndIf
  If charEvent(pChar(cyc))=5 ;excessive bleeding
   charInjury(pChar(cyc))=1
   charNewTough(pChar(cyc))=charTough(pChar(cyc))+Rnd(0,3)
  EndIf
  If charEvent(pChar(cyc))=6 ;sulk at loss
   charNewHap(pChar(cyc))=charNewHap(pChar(cyc))-Rnd(0,10)
   charNewAtt(pChar(cyc))=charNewAtt(pChar(cyc))-Rnd(0,10)
   charVacant(pChar(cyc))=Rnd(1,4)
  EndIf
  If charEvent(pChar(cyc))=7 ;make enemy
   Repeat
    randy=Rnd(1,no_wrestlers)
   Until randy<>cyc
   charRealEnemy(pChar(cyc))=pChar(randy)
   charRealEnemy(pChar(randy))=pChar(cyc)
   charNewHap(pChar(cyc))=charNewHap(pChar(cyc))-Rnd(0,10)
  EndIf
  If charEvent(pChar(cyc))=8 ;faking
   charNewHap(pChar(cyc))=charNewHap(pChar(cyc))-Rnd(1,10)
   charNewAtt(pChar(cyc))=charNewAtt(pChar(cyc))-Rnd(1,10)
  EndIf
  If charEvent(pChar(cyc))=9 ;beaten up
   charNewHealth(pChar(cyc))=charHealth(pChar(cyc))-Rnd(10,50)
   charNewEnd(pChar(cyc))=charEnd(pChar(cyc))-Rnd(0,1)
   charNewStr(pChar(cyc))=charStr(pChar(cyc))-Rnd(0,1)
   charNewSkl(pChar(cyc))=charSkl(pChar(cyc))-Rnd(0,1)
   charNewAgl(pChar(cyc))=charAgl(pChar(cyc))-Rnd(0,1)
   charNewTough(pChar(cyc))=charTough(pChar(cyc))-Rnd(0,1)
   charNewHap(pChar(cyc))=charNewHap(pChar(cyc))-Rnd(0,10)
   charInjury(pChar(cyc))=charInjury(pChar(cyc))+1
  EndIf
  If charEvent(pChar(cyc))=10 ;make friends
   Repeat
    randy=Rnd(1,no_wrestlers)
   Until randy<>cyc
   charRealFriend(pChar(cyc))=pChar(randy)
   charRealFriend(pChar(randy))=pChar(cyc)
   charNewHap(pChar(cyc))=charNewHap(pChar(cyc))+Rnd(0,5)
   charNewHap(pChar(randy))=charNewHap(pChar(randy))+Rnd(0,5)
  EndIf
  If charEvent(pChar(cyc))=11 Or charEvent(pChar(cyc))=12 ;disgusted/bored
   charNewHap(pChar(cyc))=charNewHap(pChar(cyc))-Rnd(1,10)
   charNewAtt(pChar(cyc))=charNewAtt(pChar(cyc))-Rnd(0,10)
  EndIf
  If charEvent(pChar(cyc))=13 ;retired
   charNewHap(pChar(cyc))=charNewHap(pChar(cyc))-Rnd(1,10)
   charVacant(pChar(cyc))=8
  EndIf
  If charEvent(pChar(cyc))=14 ;gone home
   charNewHap(pChar(cyc))=charNewHap(pChar(cyc))+Rnd(0,2)
   charNewAtt(pChar(cyc))=charNewAtt(pChar(cyc))-Rnd(0,3)
   charVacant(pChar(cyc))=1
  EndIf
  If charEvent(pChar(cyc))=20 Or charEvent(pChar(cyc))=21 ;turn
   randy=Rnd(-1,1)
   charNewPop(pChar(cyc))=charNewPop(pChar(cyc))+randy
   charNewHap(pChar(cyc))=charNewHap(pChar(cyc))+randy
   charHeel(pChar(cyc))=pHeel(cyc)
   charStyleChange(pChar(cyc))=4
  EndIf
 Next
 CheckNewLimits()
 ;frame rating
 timer=CreateTimer(frate)
 go=0 : gotim=0 : cyc=1 : foc=0
 While go=0
  ;ffffff FRAME RATE LOOP ffffffff 
  frames=WaitTimer(timer)
  For tcount=1 To frames
	Cls
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	gotim=gotim+1
	
	;browse stats
	If gotim>50
	 If foc=0 And keytim=0
	  If charHealth(pChar(cyc))<charNewHealth(pChar(cyc)) Then charHealth(pChar(cyc))=charHealth(pChar(cyc))+1 : keytim=2
	  If charHealth(pChar(cyc))>charNewHealth(pChar(cyc)) Then charHealth(pChar(cyc))=charHealth(pChar(cyc))-1 : keytim=2
	  If charHealth(pChar(cyc))=charNewHealth(pChar(cyc)) And keytim=0 Then foc=foc+1 : keytim=20 : PlaySound sMenuBrowse
	 EndIf
	 If foc=1 And keytim=0
	  If charPop(pChar(cyc))<charNewPop(pChar(cyc)) Then charPop(pChar(cyc))=charPop(pChar(cyc))+1 : PlaySound sMenuSelect : keytim=10
	  If charPop(pChar(cyc))>charNewPop(pChar(cyc)) Then charPop(pChar(cyc))=charPop(pChar(cyc))-1 : PlaySound sMenuSelect : keytim=10
	  If charPop(pChar(cyc))=charNewPop(pChar(cyc)) And keytim=0 Then foc=foc+1 : keytim=20 : PlaySound sMenuBrowse
	 EndIf
	 If foc=2 And keytim=0
	  If charEnd(pChar(cyc))<charNewEnd(pChar(cyc)) Then charEnd(pChar(cyc))=charEnd(pChar(cyc))+1 : PlaySound sMenuSelect : keytim=10
	  If charEnd(pChar(cyc))>charNewEnd(pChar(cyc)) Then charEnd(pChar(cyc))=charEnd(pChar(cyc))-1 : PlaySound sMenuSelect : keytim=10
	  If charEnd(pChar(cyc))=charNewEnd(pChar(cyc)) And keytim=0 Then foc=foc+1 : keytim=20 : PlaySound sMenuBrowse
	 EndIf
	 If foc=3 And keytim=0
	  If charStr(pChar(cyc))<charNewStr(pChar(cyc)) Then charStr(pChar(cyc))=charStr(pChar(cyc))+1 : PlaySound sMenuSelect : keytim=10
	  If charStr(pChar(cyc))>charNewStr(pChar(cyc)) Then charStr(pChar(cyc))=charStr(pChar(cyc))-1 : PlaySound sMenuSelect : keytim=10
	  If charStr(pChar(cyc))=charNewStr(pChar(cyc)) And keytim=0 Then foc=foc+1 : keytim=20 : PlaySound sMenuBrowse
	 EndIf
	 If foc=4 And keytim=0
	  If charSkl(pChar(cyc))<charNewSkl(pChar(cyc)) Then charSkl(pChar(cyc))=charSkl(pChar(cyc))+1 : PlaySound sMenuSelect : keytim=10
	  If charSkl(pChar(cyc))>charNewSkl(pChar(cyc)) Then charSkl(pChar(cyc))=charSkl(pChar(cyc))-1 : PlaySound sMenuSelect : keytim=10
	  If charSkl(pChar(cyc))=charNewSkl(pChar(cyc)) And keytim=0 Then foc=foc+1 : keytim=20 : PlaySound sMenuBrowse
	 EndIf
	 If foc=5 And keytim=0
	  If charAgl(pChar(cyc))<charNewAgl(pChar(cyc)) Then charAgl(pChar(cyc))=charAgl(pChar(cyc))+1 : PlaySound sMenuSelect : keytim=10
	  If charAgl(pChar(cyc))>charNewAgl(pChar(cyc)) Then charAgl(pChar(cyc))=charAgl(pChar(cyc))-1 : PlaySound sMenuSelect : keytim=10
	  If charAgl(pChar(cyc))=charNewAgl(pChar(cyc)) And keytim=0 Then foc=foc+1 : keytim=20 : PlaySound sMenuBrowse
	 EndIf
	 If foc=6 And keytim=0
	  If charCharm(pChar(cyc))<charNewCharm(pChar(cyc)) Then charCharm(pChar(cyc))=charCharm(pChar(cyc))+1 : PlaySound sMenuSelect : keytim=10
	  If charCharm(pChar(cyc))>charNewCharm(pChar(cyc)) Then charCharm(pChar(cyc))=charCharm(pChar(cyc))-1 : PlaySound sMenuSelect : keytim=10
	  If charCharm(pChar(cyc))=charNewCharm(pChar(cyc)) And keytim=0 Then foc=foc+1 : keytim=20 : PlaySound sMenuBrowse
	 EndIf
	 If foc=7 And keytim=0
	  If charTough(pChar(cyc))<charNewTough(pChar(cyc)) Then charTough(pChar(cyc))=charTough(pChar(cyc))+1 : PlaySound sMenuSelect : keytim=10
	  If charTough(pChar(cyc))>charNewTough(pChar(cyc)) Then charTough(pChar(cyc))=charTough(pChar(cyc))-1 : PlaySound sMenuSelect : keytim=10
	  If charTough(pChar(cyc))=charNewTough(pChar(cyc)) And keytim=0 Then foc=foc+1 : keytim=20 : PlaySound sMenuBrowse
	 EndIf
	 If foc=8 And keytim=0
	  If charHap(pChar(cyc))<charNewHap(pChar(cyc)) Then charHap(pChar(cyc))=charHap(pChar(cyc))+1 : PlaySound sMenuSelect : keytim=10
	  If charHap(pChar(cyc))>charNewHap(pChar(cyc)) Then charHap(pChar(cyc))=charHap(pChar(cyc))-1 : PlaySound sMenuSelect : keytim=10
	  If charHap(pChar(cyc))=charNewHap(pChar(cyc)) And keytim=0 Then foc=foc+1 : keytim=20 : PlaySound sMenuBrowse
	 EndIf
	 If foc=9 And keytim=0
	  If charAtt(pChar(cyc))<charNewAtt(pChar(cyc)) Then charAtt(pChar(cyc))=charAtt(pChar(cyc))+1 : PlaySound sMenuSelect : keytim=10
	  If charAtt(pChar(cyc))>charNewAtt(pChar(cyc)) Then charAtt(pChar(cyc))=charAtt(pChar(cyc))-1 : PlaySound sMenuSelect : keytim=10
	  If charAtt(pChar(cyc))=charNewAtt(pChar(cyc)) And keytim=0 Then foc=foc+1 : keytim=20 : PlaySound sMenuBrowse
	 EndIf
	 If KeyDown(keyProceed) Or JoyDown(1) Or MouseClick(1) Or KeyDown(keyEscape)
	  If keytim=0
	   If foc=10 Then foc=0 : cyc=cyc+1 : keytim=20 : PlaySound sMenuBrowse : gotim=0
	   If cyc>no_wrestlers Then cyc=no_wrestlers : foc=10 : go=1
	  Else
	   If foc<10 Then keytim=keytim-8
	  EndIf
	 EndIf
	EndIf
		
  Next
  ;fffff END OF FRAME RATING fffffffff

  ;DISPLAY
  TileImage gFedTile
  DrawImage fedLogo(fed),400,120
  DrawImage gStar(entRating),400,170
  ;office
  DrawImage gOffice,400,320
  ;DrawImage gLegsFlip,460,350,charLegs1(fedBooker(fed))-1
  DrawImage gBodiesFlip,459,296,charBody2(fedBooker(fed))-1
  DrawImage gHeadsFlip,461,292,charHead2(fedBooker(fed))-1
  DrawImage gDesk,450,360
  ;visitor
  If gotim=>0 
   If charEvent(pChar(cyc))<>4
    DrawImage gLegs,330,360,charLegs1(pChar(cyc))-1
    DrawImage gBodies,331,303,charBody1(pChar(cyc))-1
    DrawImage gHeads,329,298,charHead1(pChar(cyc))-1
   EndIf
   DrawStats(pChar(cyc),3)
  EndIf
  ;highlighter
  If gotim=>50
   Color 255,100,0
   If foc=0 Then Rect 64,60,54,9,0
   If foc=1 Then Rect 128,80,80,15,0
   If foc=2 Then Rect 128,95,80,15,0
   If foc=3 Then Rect 128,110,80,15,0
   If foc=4 Then Rect 128,125,80,15,0
   If foc=5 Then Rect 128,140,80,15,0
   If foc=6 Then Rect 219,80,87,15,0
   If foc=7 Then Rect 219,95,87,15,0
   If foc=8 Then Rect 219,110,87,15,0
   If foc=9 Then Rect 219,125,87,15,0
  EndIf
  ;event description
  If foc=10 And gotim>20
   If headGender(charHead1(pChar(cyc)))=1 Then g=1 Else g=0 ;get gender!
   SetFont font2
   Color 255,255,255
   If charEvent(pChar(cyc))=1
    Text 400,487,charName$(pChar(cyc))+" sustained an injury in that match.",1,1
    Text 400,515,He$(g)+" will not be able to wrestle for "+charInjury(pChar(cyc))+" weeks...",1,1
   EndIf
   If charEvent(pChar(cyc))=2
    Text 400,480,charName$(pChar(cyc))+" sustained a serious injury in that match.",1,1
    Text 400,505,He$(g)+" will not be able to wrestle for "+charInjury(pChar(cyc))+" weeks.",1,1
    Text 400,530,"Even then, "+Lower$(He$(g))+" may be a shadow of "+Lower$(His$(g))+" former self...",1,1
   EndIf
   If charEvent(pChar(cyc))=3
    ChannelPitch chSong,22000
    Text 400,480,charName$(pChar(cyc))+" sustained an extremely serious injury in that match.",1,1
    Text 400,505,He$(g)+" has been rushed to hospital, where doctors fear "+Lower$(He$(g))+" may be paralysed.",1,1
    Text 400,530,"His wrestling career is almost certainly over...",1,1
   EndIf
   If charEvent(pChar(cyc))=4
    ChannelPitch chSong,22000
    Text 400,480,charName$(pChar(cyc))+" sustained an extremely serious injury in that match.",1,1
    Text 400,505,"Emergency medics did their best, but they were not able to resuscitate "+Him$(g)+".",1,1
    Text 400,530,charName$(pChar(cyc))+" has died as a result of "+Lower$(His$(g))+" injuries. He was "+charAge(pChar(cyc))+"...",1,1
    SetFont font1
    Color 255,180,255
    Text 400,560,charName$(pChar(cyc))+": "+(year-charAge(pChar(cyc)))+" to "+year,1,1
   EndIf
   If charEvent(pChar(cyc))=5
    Text 400,487,charName$(pChar(cyc))+" got a nasty gash in "+Lower$(His$(g))+" head during that match.",1,1
    Text 400,515,He$(g)+" needs stitches and will be nursing the wound until next week...",1,1
   EndIf
   If charEvent(pChar(cyc))=6
    Text 400,487,charName$(pChar(cyc))+" is upset at the outcome of that match.",1,1
    Text 400,515,He$(g)+"'s walked out on us and will be unavailable until "+Lower$(He$(g))+" returns...",1,1
   EndIf
   If charEvent(pChar(cyc))=7
    Text 400,487,"There's legitimate heat between "+charName$(pChar(cyc))+" and "+charName$(charRealEnemy(pChar(cyc)))+"!",1,1
    Text 400,515,"They've been at each other's throats since that match ended...",1,1
   EndIf
   If charEvent(pChar(cyc))=8
    Text 400,480,"Thankfully, "+charName$(pChar(cyc))+" was faking the injury "+Lower$(He$(g))+" sustained",1,1
    Text 400,505,"during that match (either that or "+Lower$(He$(g))+" over-reacted). There's nothing wrong",1,1
    Text 400,530,"with "+Him$(g)+". He is, however, a little upset that "+Lower$(He$(g))+" got caught out...",1,1
   EndIf
   If charEvent(pChar(cyc))=9
    Text 400,480,charName$(charRealEnemy(pChar(cyc)))+" got personal in that match and hit "+charName$(pChar(cyc)),1,1
    Text 400,505,"with some very stiff shots. It's no secret that they don't like each other. ",1,1
    Text 400,530,charName$(pChar(cyc))+" will need the rest of the week off to recover...",1,1
   EndIf
   If charEvent(pChar(cyc))=10
    Text 400,487,charName$(pChar(cyc))+" and "+charName$(charRealFriend(pChar(cyc)))+" have developed a lot of respect for each other.",1,1
    Text 400,515,"They can't stop talking about how much they enjoyed working that match!",1,1
   EndIf
   If charEvent(pChar(cyc))=11
    Text 400,487,charName$(pChar(cyc))+" was disgusted at the hardcore content of that match.",1,1
    Text 400,515,"In future, "+Lower$(He$(g))+"'d prefer to be booked in a more respectable fashion...",1,1
   EndIf
   If charEvent(pChar(cyc))=12
    Text 400,487,charName$(pChar(cyc))+" was bored with how tame that match was.",1,1
    Text 400,515,"In future, "+Lower$(He$(g))+"'d like to work a more violent style...",1,1
   EndIf
   If charEvent(pChar(cyc))=13
    Text 400,487,"We'll have to keep "+charName$(pChar(cyc))+" off screen for",1,1
    Text 400,515,"a couple of months to sell "+Lower$(His$(g))+" 'retirement'...",1,1
   EndIf
   If charEvent(pChar(cyc))=14
    Text 400,487,charName$(pChar(cyc))+" has packed "+Lower$(His$(g))+" bags and gone home early!",1,1
    Text 400,515,"That was rather unprofessional and presumptuous of "+Him$(g)+"...",1,1
   EndIf
   If charEvent(pChar(cyc))=20
    Text 400,487,charName$(pChar(cyc))+" turned HEEL during that match.",1,1
    Text 400,515,"It remains to be seen how well the turn gets over...",1,1
   EndIf
   If charEvent(pChar(cyc))=21
    Text 400,487,charName$(pChar(cyc))+" turned FACE during that match.",1,1
    Text 400,515,"It remains to be seen how well the turn gets over...",1,1
   EndIf
  EndIf
  ;prompt
  If foc=10 And gotim>70
   SetFont font1
   Color 100,100,100
   ;Text 400,580,"Press ENTER/BUTTON 1 to proceed...",1,1
  EndIf
  ;mouse cursor
  If optMouse=1
   DrawImage gMouse,MouseX()+10,MouseY()+9
  EndIf
 	
  Flip	
  Screenshot()

 Wend
 FreeTimer(timer)
 PlaySound sMenuGo
 ;preserve heel turns
 For count=1 To no_wrestlers
  charHeel(pChar(count))=pHeel(count)
  If sparring=1 And charTrain(pChar(count))=10 Then charTrain(pChar(count))=1
 Next
 SaveAllChars()
 entTotal=entTotal+entForecast
 entHardTotal=entHardTotal+entHardCast
 screen=1
 If interWeek=week And interMonth=month Then entNightRating=entRating : screen=29
 If sparring=1 Then screen=20  
End Function

;////////// 20. TRAINING ///////////////////////////////////////////////////
Function Training()
 ClsColor 0,0,0
 ;frame rating
 timer=CreateTimer(frate)
 foc=trainfoc
 go=0 : gotim=0
 While go=0
  ;ffffff FRAME RATE LOOP ffffffff 
  frames=WaitTimer(timer)
  For tcount=1 To frames
	Cls
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	gotim=gotim+1
	If gotim>20 
	 If KeyDown(keyEscape) Then go=-1
	 If KeyDown(keyProceed) Or JoyDown(1) Or MouseClick(1)
	  If foc=0 Then go=1
	 EndIf
	 ;reset gym
	 If KeyDown(29) And KeyDown(19) And keytim=0
	  PlaySound sTrash : keytim=10
	  For count=1 To 10
	   If charTrain(fedGym(fed,count))>0 Then charTrain(fedGym(fed,count))=0
  	   fedGym(fed,count)=0
 	  Next
	 EndIf
	EndIf
	
	;count trainees
	no_trainees=0
	For count=1 To 10
	 If fedGym(fed,count)>0 Then no_trainees=no_trainees+1
	Next
	
	;configure
	If keytim=0 And gotim>10
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=10 : PlaySound sMenuBrowse
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=10 : PlaySound sMenuBrowse
	 If foc<0 Then foc=10
	 If foc>10 Then foc=0 
	 ;adjust training program
	 If foc>0 And fedGym(fed,foc)>0
	  If KeyDown(203) Or JoyXDir()=-1 Or MouseClick(2) Then charTrain(fedGym(fed,foc))=charTrain(fedGym(fed,foc))-1 : keytim=10 : PlaySound sMenuSelect
	  If KeyDown(205) Or JoyXDir()=1 Or MouseClick(1) Then charTrain(fedGym(fed,foc))=charTrain(fedGym(fed,foc))+1 : keytim=10 : PlaySound sMenuSelect
	  If charTrain(fedGym(fed,foc))<1 Then charTrain(fedGym(fed,foc))=10
	  If charTrain(fedGym(fed,foc))>10 Then charTrain(fedGym(fed,foc))=1
	  ;inject steroids!
	  If KeyDown(57) Or JoyDown(2)
	   If charTrain(fedGym(fed,foc))>1 And charTrain(fedGym(fed,foc))<>6 And charTrain(fedGym(fed,foc))<>9 And charTrain(fedGym(fed,foc))<>10 And fedProd(fed,4)=prodTime(4)
	    keytim=20 : PlaySound sStab
	    If charRoided(fedGym(fed,foc))=1 Then charRoided(fedGym(fed,foc))=0 Else charRoided(fedGym(fed,foc))=1
	   EndIf
	  EndIf
	  If charTrain(fedGym(fed,foc))=1 Or charTrain(fedGym(fed,foc))=6 Or charTrain(fedGym(fed,foc))=9 Or charTrain(fedGym(fed,foc))=10
	   charRoided(fedGym(fed,foc))=0
	  EndIf
	 EndIf
	 ;fill a slot
	 If foc>0 And fedGym(fed,foc)=0 And gotim>20
	  If KeyDown(keyProceed) Or JoyDown(1) Or MouseClick(1) Then trainfoc=foc : go=2
	 EndIf 
	 ;adjust moves
	 If foc>0 And fedGym(fed,foc)>0 And charTrain(fedGym(fed,foc))=9 And gotim>20
	  If KeyDown(keyProceed) Or JoyDown(1) Then go=3
	 EndIf
	 ;go sparring
	 If foc>0 And fedGym(fed,foc)>0 And charTrain(fedGym(fed,foc))=10 And gotim>20 And no_trainees=>3
	  If KeyDown(keyProceed) Or JoyDown(1)
	   pChar(1)=fedGym(fed,foc) : pChar(2)=0 : pChar(3)=0
	   Repeat
	    randy=Rnd(1,10)
	    pChar(2)=fedGym(fed,randy)
	   Until pChar(2)>0 And pChar(2)<>pChar(1)
	   Repeat
	    randy=Rnd(1,10)
	    pChar(3)=fedGym(fed,randy)
	   Until pChar(3)>0 And pChar(3)<>pChar(1) And pChar(3)<>pChar(2)
	   If pChar(2)>0 And pChar(3)>0 Then go=4
	  EndIf
	 EndIf 
	EndIf
		
  Next
  ;fffff END OF FRAME RATING fffffffff

  ;DISPLAY
  TileImage gFedTile
  DrawImage gFedLogo2,400,120
  DrawImage gGym,400,320
  If fedGym(fed,foc)>0
   DrawStats(fedGym(fed,foc),-1)
   ;progress
   SetFont font0
   Color 100,255,100
   If charTrain(fedGym(fed,foc))=2 Or charTrain(fedGym(fed,foc))=8
    Text 212,100,"+"+(charEnd(fedGym(fed,foc))-charOldEnd(fedGym(fed,foc))),1,1
   EndIf
   If charTrain(fedGym(fed,foc))=3 Or charTrain(fedGym(fed,foc))=8
    Text 212,115,"+"+(charStr(fedGym(fed,foc))-charOldStr(fedGym(fed,foc))),1,1
   EndIf
   If charTrain(fedGym(fed,foc))=4 Or charTrain(fedGym(fed,foc))=8
    Text 212,130,"+"+(charSkl(fedGym(fed,foc))-charOldSkl(fedGym(fed,foc))),1,1
   EndIf
   If charTrain(fedGym(fed,foc))=5 Or charTrain(fedGym(fed,foc))=8
    Text 212,145,"+"+(charAgl(fedGym(fed,foc))-charOldAgl(fedGym(fed,foc))),1,1
   EndIf
   If charTrain(fedGym(fed,foc))=6 Or charTrain(fedGym(fed,foc))=8
    Text 307,85,"+"+(charCharm(fedGym(fed,foc))-charOldCharm(fedGym(fed,foc))),1,1
   EndIf
   If charTrain(fedGym(fed,foc))=7 Or charTrain(fedGym(fed,foc))=8
    Text 307,100,"+"+(charTough(fedGym(fed,foc))-charOldTough(fedGym(fed,foc))),1,1
   EndIf
  EndIf
  ;gym members
  x=290 : y=290
  For cyc=1 To 10
   If cyc=6 Then y=y+30 : x=310
   If fedGym(fed,cyc)>0
    DrawImage gLegs,x-1,y+57,charLegs2(fedGym(fed,cyc))-1
    DrawImage gBodies,x,y,charBody2(fedGym(fed,cyc))-1
    DrawImage gHeads,x-2,y-5,charHead2(fedGym(fed,cyc))-1
   EndIf
   x=x+50
  Next
  ;BOXES
  y=260
  For box=1 To 10
   If box=6 Then y=260
   ;left boxes
   If box=<5 Then x=65 Else x=630
   If optMouse=1 And MouseX()=>x-50 And MouseX()<x+150 And MouseY()=>y-7 And MouseY()<y+7 Then foc=box
   If fedGym(fed,box)=0 Then x=x+50
   If foc=box Then Color 60,60,60 Else Color 20,20,20
   Rect x-50,y-7,100,15,1
   If foc=box Then Color 150,150,150 Else Color 100,100,100
   Rect x-50,y-7,100,15,0
   If charRoided(fedGym(fed,box))=1 Then DrawImage gSteroids,x+45,y-15
   ;left text
   SetFont font1
   If foc=box Then Color 255,255,255 Else Color 100,100,100
   If fedGym(fed,box)=0 Then Text x,y,"EMPTY",1,1 Else Text x,y,charName$(fedGym(fed,box)),1,1
   ;right boxes
   If fedGym(fed,box)>0 
    x=x+99
    If foc=box Then Color 0,0,90 Else Color 0,0,60
    Rect x-45,y-7,100,15,1
    If foc=box Then Color 0,0,150 Else Color 0,0,100
    Rect x-45,y-7,100,15,0
    ;right text
    SetFont font1
    If foc=box Then Color 0,0,255 Else Color 0,0,150
    Text x,y,textTrain$(charTrain(fedGym(fed,box))),1,1
   EndIf
   y=y+30
  Next
  ;proceed
  If foc=0 Then Color 155,0,0 Else Color 100,0,0
  Rect 310,492,190,17,1
  If foc=0 Then Color 255,0,0 Else Color 150,0,0
  Rect 310,492,190,17,0
  If foc=0 Color 255,150,0 Else Color 155,155,155
  Text 400,500,"PROCEED",1,1
  If optMouse=1 And MouseX()=>310 And MouseX()<490 And MouseY()=>493 And MouseY()<507 Then foc=0
  ;warning
  If foc>0 And charTrain(fedGym(fed,foc))=10 And no_trainees<3
   Color Rnd(150,250),0,0
   Text 400,460,"At least 3 trainees are required for Sparring!",1,1
  EndIf
  ;inst
  SetFont font1
  Color 100,100,100
  Text 400,570,"UP/DOWN=Select slot, LEFT/RIGHT=Adjust programme, ENTER=Fill slot",1,1
  If fedProd(fed,4)<prodTime(4) Then Text 400,585,"ENTER=Apply Moves or Sparring programme, ESC=Exit",1,1
  If fedProd(fed,4)=prodTime(4) Then Text 400,585,"ENTER=Apply Moves or Sparring programme, SPACE=Inject steroids, ESC=Exit",1,1
  ;mouse cursor
  If optMouse=1
   If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuBrowse 
   DrawImage gMouse,MouseX()+10,MouseY()+9
  EndIf
  	
  Flip	
  Screenshot()

 Wend
 FreeTimer(timer)
 If go=-1 Then PlaySound sMenuBack Else PlaySound sMenuGo
 SaveFeds()
 SaveAllChars()
 screen=1
 If go=2 Then screen=21
 If go=3 Then saver=fedGym(fed,foc) : screen=23
 ;go sparring
 If go=4
  sparring=1 : viewing=0 : optEntrances=0
  no_wrestlers=2 : no_refs=1 : matchtype=1 : rules=0 : teams=0
  pins=1 : subs=1 : kos=0 : injs=0 : bleeds=0 : no_plays=3
  optCage=0 : blasttim=0 : gastim=0 : optChamps=0 : timelim=0
  pControl(1)=3 : pControl(2)=0 : pControl(3)=0 : promo=0
  optBG=12 : optGround=16 : optRing=0 : optApron=0
  optRailings=0 : optCrowd=0 : optSigns=0 : optVideo=0
  no_items=0 : optItems=no_itemOpts : no_weaps=0 : optWeaps=no_weapOpts : optItemLoc=1
  screen=5
 EndIf
End Function

;CHECK NEW ATTRIBUTE LIMITS
Function CheckNewLimits()
 For cyc=1 To no_chars
  If charNewHealth(cyc)>200 Then charNewHealth(cyc)=200
  If charNewHealth(cyc)<0 Then charNewHealth(cyc)=0
  If charNewPop(cyc)>99 Then charNewPop(cyc)=99
  If charNewPop(cyc)<1 Then charNewPop(cyc)=1
  If charNewEnd(cyc)>99 Then charNewEnd(cyc)=99
  If charNewEnd(cyc)<1 Then charNewEnd(cyc)=1
  If charNewStr(cyc)>99 Then charNewStr(cyc)=99
  If charNewStr(cyc)<1 Then charNewStr(cyc)=1
  If charNewSkl(cyc)>99 Then charNewSkl(cyc)=99
  If charNewSkl(cyc)<1 Then charNewSkl(cyc)=1
  If charNewAgl(cyc)>99 Then charNewAgl(cyc)=99
  If charNewAgl(cyc)<1 Then charNewAgl(cyc)=1
  If charNewCharm(cyc)>99 Then charNewCharm(cyc)=99
  If charNewCharm(cyc)<1 Then charNewCharm(cyc)=1
  If charNewTough(cyc)>99 Then charNewTough(cyc)=99
  If charNewTough(cyc)<1 Then charNewTough(cyc)=1
  If charNewHap(cyc)>99 Then charNewHap(cyc)=99
  If charNewHap(cyc)<1 Then charNewHap(cyc)=1
  If charNewAtt(cyc)>99 Then charNewAtt(cyc)=99
  If charNewAtt(cyc)<1 Then charNewAtt(cyc)=1
 Next
End Function

;CHECK AVAILABLE WRESTLERS
Function CountAvailable()
 fedAvailable(fed)=0
 For count=1 To fedSize(fed)
  If charInjury(fedRoster(fed,count))=<2 And charVacant(fedRoster(fed,count))=0 And charTrain(fedRoster(fed,count))=0
   fedAvailable(fed)=fedAvailable(fed)+1  
  EndIf
 Next
End Function

;CHECK WRESTLER IS ACTIVE
Function CheckActive(guy)
 active=0
 If charInjury(guy)=0 And charVacant(guy)=0 And charTrain(guy)=0 Then active=1
 Return active
End Function

;////////// 25. BUY WRESTLER ///////////////////////////////////////////////////
Function BuyWrestler()
 ClsColor 0,0,0
 timer=CreateTimer(frate)
 negSalary=charSalary(negChar)
 negContract=4
 negBuyout=(charContract(negChar)*charSalary(negChar))
 negBuyout=RoundOff(negBuyout,10)
 negPayoff=negBuyout
 adder=GetValueRating(negChar)-1
 If charInjury(negChar)=>5 Or charVacant(negChar)=>5 Then adder=adder-1
 If charInjury(negChar)=>15 Or charVacant(negChar)=>15 Then adder=adder-1
 If adder<1 Then adder=1
 If charFed(negChar)=5 Then negDeserve=GetValue(negChar)*GetValue(negChar) Else negDeserve=charSalary(negChar)
 negDeserve=negDeserve-(negDeserve/3)
 negDeserve=RoundOff(negDeserve,10)
 negWorth=negBuyout*adder
 negChances=charAtt(negChar)/20
 negChances=negChances+(fedPop(1)/20)
 cripple=charInjury(negChar)+charVacant(negChar)
 go=0 : gotim=0 : foc=1 : negStage=0
 While go=0
  ;ffffff FRAME RATE LOOP ffffffff 
  frames=WaitTimer(timer)
  For tcount=1 To frames
	Cls
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	gotim=gotim+1
	If gotim>20 
	 If KeyDown(keyEscape) And negStage=6 Then go=-1
	 If KeyDown(keyEscape) And negStage<>6 Then keytim=20 : gotim=0 : negStage=6 : PlaySound sMenuBack
	 If KeyDown(keyProceed) Or JoyDown(1) Or MouseClick(1)
	  If negStage=5 Then go=1
	  If negStage=6 Then go=-1
	 EndIf
	EndIf
	
	;setup deal
	If keytim=0 And (negStage=1 Or negStage=4) And gotim>20
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=10 : PlaySound sMenuBrowse
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=10 : PlaySound sMenuBrowse
	 If negStage=1
	  If foc<1 Then foc=5
	  If foc>5 Then foc=1
	 EndIf
	 If negStage=4
	  If foc<4 Then foc=5
	  If foc>5 Then foc=4
	 EndIf
	 If KeyDown(203) Or JoyXDir()=-1 Or MouseClick(2)
	   keytim=6 : PlaySound sMenuSelect
	   If foc=1 Then negPayoff=negPayoff-1000
	   If foc=2 Then negSalary=negSalary-50
	   If foc=3 Then negContract=negContract-1 : keytim=10
	 EndIf
	 If KeyDown(205) Or JoyXDir()=1 Or MouseClick(1)
	   keytim=6 : PlaySound sMenuSelect
	   If foc=1 Then negPayoff=negPayoff+1000
	   If foc=2 Then negSalary=negSalary+50
	   If foc=3 Then negContract=negContract+1 : keytim=10
	 EndIf
	 If KeyDown(keyProceed) Or JoyDown(1) Or MouseClick(1)
	  If foc=4 And negStage=1 Then keytim=20 : gotim=0 : negStage=2 : PlaySound sMenuGo
	  If foc=4 And negStage=4
	   keytim=20 : gotim=0 : negStage=5 : PlaySound sMenuGo : PlaySound sBank
	   If negVerdict=1
	    If CheckActive(negChar)=1 Then charVacant(negChar)=Rnd(0,4)
	    charHap(negChar)=charHap(negChar)+Rnd(5,20)
	    fedMoney(1)=fedMoney(1)-negPayoff
        fedMoney(charFed(negChar))=fedMoney(charFed(negChar))+negPayoff
	   EndIf
	   If charHap(negChar)>99 Then charHap(negChar)=99
	  EndIf
	  If foc=5 Then keytim=20 : gotim=0 : negStage=6 : PlaySound sMenuBack
	 EndIf
	EndIf
	;checks
	If negPayoff<negBuyout Then negPayoff=negBuyout
    If negPayoff>fedMoney(1) Then negPayoff=fedMoney(1)
    If negPayoff<0 Then negPayoff=0
    If negSalary<0 Then negSalary=0
    If negSalary>50000 Then negSalary=50000 
    If negContract<1 Then negContract=1
    If negContract>50 Then negContract=50 

    ;THINKING
	If negStage=2 And gotim>100 
	  negVerdict=1 : gotim=0 : negStage=3
	  If negPayoff<negBuyout And charContract(negChar)>0 Then negVerdict=0 ;bad payoff
	  If negPayoff<negWorth And charContract(negChar)>0 Then negVerdict=-1 ;want more
	  If negVerdict=1 And negChar=fedBooker(charFed(negChar)) And negPayoff<negWorth+(negWorth/2) And charFed(negChar)=<4 And charContract(negChar)>0 Then negVerdict=2 ;Booker!
	  If negVerdict=1 And negChar=fedChampWorld(charFed(negChar)) And negPayoff<negWorth+(negWorth/2) And charFed(negChar)=<4 And charContract(negChar)>0 Then negVerdict=3 ;champ
	  If negVerdict=1 And negChar=fedChampInter(charFed(negChar)) And negPayoff<negWorth+(negWorth/3) And charFed(negChar)=<4 And charContract(negChar)>0 Then negVerdict=4 ;inter champ
	  If negVerdict=1 And (negChar=fedChampTag1(charFed(negChar)) Or negChar=fedChampTag2(charFed(negChar))) And negPayoff<negWorth+(negWorth/3) And charFed(negChar)=<4 And charContract(negChar)>0 Then negVerdict=5 ;tag champ
	  If negVerdict=1 And negSalary=<charSalary(negChar) Then negVerdict=6 ;lower salary?!
	  If negVerdict=1 And negSalary<charSalary(negChar)+(charSalary(negChar)/10) Then negVerdict=7 ;unattractive salary
	  If negVerdict=1 And negSalary<negDeserve And charFed(negChar)=5 Then negVerdict=15 ;less than worth
	  If negVerdict=1 And negContract>4 And charFed(negChar)=6 And charCharm(negChar)>80 And charPop(negChar)>90 Then negVerdict=9 ;busy celebrity
	  If negVerdict=1 And negContract>4 And charFed(negChar)<>5 And negSalary<charSalary(negChar)+((charSalary(negChar)/100)*(negContract/2)) Then negVerdict=8 ;unattractive contract
	  If negVerdict=1 And negContract>4 And charFed(negChar)=5 And negSalary<negDeserve+((negDeserve/100)*(negContract/2)) Then negVerdict=8 ;unattractive contract even to trainnee
	  If negVerdict=1 And negPayoff<(charSalary(negChar)*negContract) And charFed(negChar)=6 Then negVerdict=10 ;celebrity payoff
	  If negVerdict=1 And negSalary<charSalary(negChar)*2 And charTough(negChar)<30 And fedRep(1)<30 And charHap(negChar)=>30 Then negVerdict=11 ;disgusted
	  If negVerdict=1 And negSalary<charSalary(negChar)*2 And charTough(negChar)=>80 And fedRep(1)>70 And charHap(negChar)=>30 Then negVerdict=12 ;bored
	  If negVerdict=1 And negSalary<charSalary(negChar)*2 And fedPop(1)<charPop(negChar)-30 And charHap(negChar)=>30 Then negVerdict=13 ;arrogant
	  If negVerdict=1 And negSalary<charSalary(negChar)*2 And fedPop(1)<fedPop(charFed(negChar))-10 And charHap(negChar)=>30 And charFed(negChar)=<4 Then negVerdict=14 ;demotion
	  If negVerdict=1 And charRealFriend(fedBooker(fed))=negChar And negPayoff<negWorth+(negWorth/3) And charContract(negChar)>0 Then negVerdict=18 ;booker loves the guy
	  If negVerdict=1 And charHap(negChar)=>90 And negSalary<charSalary(negChar)*2 Then negVerdict=19 ;happy!
	  ;enemy in the roster
	  enemy=0
	  For count=1 To fedSize(1)
	   If fedRoster(1,count)=charRealEnemy(negChar) Then enemy=1
	  Next
	  If negVerdict=1 And enemy=1 And negSalary<charSalary(negChar)*2 Then negVerdict=20
	  ;friend in current roster
	  friend=0
	  For count=1 To fedSize(charFed(negChar))
	   If fedRoster(charFed(negChar),count)=charRealFriend(negChar) Then friend=1
	  Next
	  If negVerdict=1 And friend=1 And negSalary<charSalary(negChar)*2 Then negVerdict=21
	EndIf
	;proceed from verdict
	If keytim=0 And gotim>20 And negStage=3
	 If KeyDown(keyProceed) Or JoyDown(1) Or MouseClick(1)
	  keytim=20 : gotim=0 : negStage=1
	  negChances=negChances-1
	  If negChances<0 Then negChances=0
	  If negVerdict=1 Then negChances=1 : negStage=4
	  If negVerdict=0 Or negChances=0 Then negStage=6
	 EndIf
	EndIf
	;proceed to negotiations
	If keytim=0 And gotim>20 And negStage=0
	 If KeyDown(keyProceed) Or JoyDown(1) Or MouseClick(1)
	  keytim=20 : gotim=0 : negStage=1
	 EndIf
	EndIf
		
  Next
  ;fffff END OF FRAME RATING fffffffff

  ;DISPLAY
  TileImage gFedTile
  DrawImage gFedLogo2,400,120
  ;office
  DrawImage gOffice,400,320
  DrawImage gBodiesFlip,459,296,charBody2(fedBooker(1))-1
  DrawImage gHeadsFlip,461,292,charHead2(fedBooker(1))-1
  DrawImage gDesk,450,360
  ;visitor stats
  DrawImage gLegs,305,354,charLegs2(fedBooker(charFed(negChar)))-1
  DrawImage gBodies,306,298,charBody2(fedBooker(charFed(negChar)))-1
  DrawImage gHeads,304,293,charHead2(fedBooker(charFed(negChar)))-1
  If negChar<>fedBooker(charFed(negChar))
   DrawImage gLegs,335,359,charLegs2(negChar)-1
   DrawImage gBodies,336,303,charBody2(negChar)-1
   DrawImage gHeads,334,298,charHead2(negChar)-1
  EndIf
  DrawStats(negChar,3)
  ;visiting fed
  If negStage=1 Or negStage=4
   DrawImage fedLogo(fed),120,280
   SetFont font1
   Color 255,180,0
   Text 86,325,"Bank:"
   Text 56,340,"Popularity:"
   Text 52,355,"Reputation:"
   Text 76,370,"Roster:"
   Color 255,255,255
   Text 120,325,"$"+GetFigure$(fedMoney(fed))
   Text 127,347,fedPop(fed),1,1
   Text 127,362,fedRep(fed),1,1
   Text 120,370,fedSize(fed)+" wrestlers" 
   Text 120,385,"($"+GetFigure$(GetWages(fed))+")"
   ;your fed
   DrawImage fedLogo(1),680,280
   SetFont font1
   Color 255,180,0
   Text 641,325,"Bank:"
   Text 611,340,"Popularity:"
   Text 607,355,"Reputation:"
   Text 631,370,"Roster:"
   Color 255,255,255
   Text 675,325,"$"+GetFigure$(fedMoney(1))
   Text 682,347,fedPop(1),1,1
   Text 682,362,fedRep(1),1,1
   Text 675,370,fedSize(1)+" wrestlers"
   Text 675,385,"($"+GetFigure$(GetWages(1))+")"
   ;Text 675,400,"Chances: "+negChances
  EndIf
  ;negotiation display
  If gotim>20
   SetFont font2
   Color 255,255,255
   If headGender(charHead1(negChar))=1 Then g=1 Else g=0 ;get gender!
   If negStage=0 And charContract(negChar)=0
    Text 400,487,charName$(negChar)+" doesn't have a contract with "+fedName$(charFed(negChar))+".",1,1
    Text 400,515,"We are free to negotiate without their intervention...",1,1
   EndIf
   If negStage=0 And charContract(negChar)>0
    Text 400,480,charName$(negChar)+" is tied to "+fedName$(charFed(negChar))+" with a",1,1
    Text 400,505,charContract(negChar)+" week contract that's worth $"+GetFigure$(charSalary(negChar))+" per week.",1,1
    Text 400,530,"It will cost $"+GetFigure$(negBuyout)+" to buy "+Him$(g)+" out of that contract...",1,1
   EndIf
   If negStage=2
    If gotim=>20 And gotim<45 Then DrawImage gThink(1),360,260
    If gotim=>45 And gotim<70 Then DrawImage gThink(2),360,260
    If gotim=>70 Then DrawImage gThink(3),360,260
   EndIf
   ;verdicts ----------------------------------------
   If negStage=3 And negVerdict<>1 Then Color 200,0,0
   If negStage=3 And negVerdict=0
    Text 400,487,fedName$(charFed(negChar))+" have obviously turned down that offer.",1,1
    Text 400,515,"It wasn't enough to buy "+charName$(negChar)+" out of "+Lower$(His$(g))+" contract...",1,1
   EndIf
   If negStage=3 And negVerdict=-1
    Text 400,480,fedName$(charFed(negChar))+" have turned down that offer.",1,1
    Text 400,505,charName$(negChar)+" is a valued member of their roster.",1,1
    Text 400,530,"They want $"+GetFigure$(negWorth+(negWorth/5))+" for "+Him$(g)+"...",1,1
   EndIf
   If negStage=3 And negVerdict=2
    Text 400,480,charName$(negChar)+" has obviously turned down that offer.",1,1
    Text 400,505,He$(g)+"'s the BOOKER of "+fedName$(charFed(negChar))+"!!!",1,1
    Text 400,530,"It'll take a substantial pay-off to secure "+Lower$(His$(g))+" services...",1,1
   EndIf
   If negStage=3 And negVerdict=3
    Text 400,480,fedName$(charFed(negChar))+" have turned down that offer.",1,1
    Text 400,505,charName$(negChar)+" is their World Champion!",1,1
    Text 400,530,"It'll take a substantial pay-off to compensate them...",1,1
   EndIf
   If negStage=3 And negVerdict=4
    Text 400,480,fedName$(charFed(negChar))+" have turned down that offer.",1,1
    Text 400,505,charName$(negChar)+" is their Inter Champion!",1,1
    Text 400,530,"It'll take a substantial pay-off to compensate them...",1,1
   EndIf
   If negStage=3 And negVerdict=5
    Text 400,480,fedName$(charFed(negChar))+" have turned down that offer.",1,1
    Text 400,505,charName$(negChar)+" is one half of their Tag Champions!",1,1
    Text 400,530,"It'll take a substantial pay-off to compensate them...",1,1
   EndIf
   If negStage=3 And negVerdict=6
    Text 400,487,charName$(negChar)+" has obviously turned down that offer.",1,1
    Text 400,515,He$(g)+"'s earning more than that where "+Lower$(He$(g))+" is!",1,1
   EndIf
   If negStage=3 And negVerdict=7
    Text 400,487,charName$(negChar)+" has turned down that offer.",1,1
    Text 400,515,He$(g)+"'d like a better pay rise for jumping ship...",1,1
   EndIf
   If negStage=3 And negVerdict=8
    Text 400,480,charName$(negChar)+" has turned down that offer.",1,1
    Text 400,505,He$(g)+" doesn't want to commit to a "+negContract+" week contract.",1,1
    Text 400,530,"Not unless "+Lower$(His$(g))+" salary is increased accordingly...",1,1
   EndIf
   If negStage=3 And negVerdict=9
    Text 400,480,charName$(negChar)+" has turned down that offer.",1,1
    Text 400,505,He$(g)+"'s far too busy to commit to a "+negContract+" week contract.",1,1
    Text 400,530,"Understandably, "+Lower$(He$(g))+" doesn't see "+Him$(g)+"self as a full-time wrestler...",1,1
   EndIf
   If negStage=3 And negVerdict=10
    Text 400,480,charName$(negChar)+" has turned down that offer.",1,1
    Text 400,505,He$(g)+"'d like a generous pay-off to compensate for all the",1,1
    Text 400,530,"lucrative work he'd be missing by working with you...",1,1
   EndIf
   If negStage=3 And negVerdict=11
    Text 400,480,charName$(negChar)+" has turned down that offer.",1,1
    Text 400,505,He$(g)+"'s disgusted by the hardcore content of "+fedName$(1)+" shows.",1,1
    Text 400,530,"It'll take a substantial pay rise to make "+Him$(g)+" swallow "+Lower$(His$(g))+" pride...",1,1
   EndIf
   If negStage=3 And negVerdict=12
    Text 400,480,charName$(negChar)+" has turned down that offer.",1,1
    Text 400,505,He$(g)+"'s not a fan of "+fedName$(1)+"'s tame style of wrestling.",1,1
    Text 400,530,"It'll take a substantial pay rise to convince "+Him$(g)+" otherwise...",1,1
   EndIf
   If negStage=3 And negVerdict=13
    Text 400,480,charName$(negChar)+" has turned down that offer.",1,1
    Text 400,505,He$(g)+" feels that "+Lower$(He$(g))+"'s too big a star to work for "+fedName$(1)+".",1,1
    Text 400,530,"It'll take a substantial pay rise to make "+Him$(g)+" swallow "+Lower$(His$(g))+" pride...",1,1
   EndIf
   If negStage=3 And negVerdict=14
    Text 400,480,charName$(negChar)+" has turned down that offer.",1,1
    Text 400,505,He$(g)+" thinks leaving "+fedName$(charFed(negChar))+" would be career suicide.",1,1
    Text 400,530,"It'll take a substantial pay rise to make "+Him$(g)+" swallow "+Lower$(His$(g))+" pride...",1,1
   EndIf
   If negStage=3 And negVerdict=15
    Text 400,487,charName$(negChar)+" has turned down that offer.",1,1
    Text 400,515,He$(g)+" feels "+Lower$(He$(g))+" can command a salary of around $"+GetFigure$(negDeserve+(negDeserve/5))+"...",1,1
   EndIf
   If negStage=3 And negVerdict=18
    Text 400,480,fedName$(charFed(negChar))+" have turned down that offer.",1,1
    Text 400,505,"The booker, "+charName$(fedBooker(fed))+", is very fond of "+charName$(negChar)+".",1,1
    Text 400,530,"It'll take a substantial pay-off to persuade "+Him$(g)+" to let go...",1,1
   EndIf
   If negStage=3 And negVerdict=19
    Text 400,480,charName$(negChar)+" has turned down that offer.",1,1
    Text 400,505,He$(g)+"'s blissfully happy with "+Lower$(His$(g))+" role at "+fedName$(charFed(negChar))+".",1,1
    Text 400,530,"It'll take a substantial pay rise to convince "+Him$(g)+" otherwise...",1,1
   EndIf
   If negStage=3 And negVerdict=20
    Text 400,480,charName$(negChar)+" has turned down that offer.",1,1
    Text 400,505,He$(g)+" doesn't want to work for the same company as "+charName$(charRealEnemy(negChar))+"!",1,1
    Text 400,530,"It'll take a substantial pay rise to make "+Him$(g)+" swallow "+Lower$(His$(g))+" pride...",1,1
   EndIf
   If negStage=3 And negVerdict=21
    Text 400,480,charName$(negChar)+" has turned down that offer.",1,1
    Text 400,505,He$(g)+" doesn't want to leave "+Lower$(His$(g))+" friend, "+charName$(charRealFriend(negChar))+".",1,1
    Text 400,530,"It'll take a substantial pay rise to convince "+Him$(g)+" otherwise...",1,1
   EndIf
   ;---------------------------------------------------------
   If negStage=3 And negVerdict=1
    Color 0,200,0
    Text 400,505,charName$(negChar)+" has accepted that offer!!!",1,1
   EndIf
   If negStage=5
    Color 255,255,255
    Text 400,487,charName$(negChar)+" has joined "+fedName$(1)+"!",1,1
    If charVacant(negChar)=0 Then Text 400,515,He$(g)+" is ready to work for us straight away!",1,1
    If charVacant(negChar)=1 Then Text 400,515,He$(g)+" will be ready to work for us next week...",1,1
    If charVacant(negChar)>1 Then Text 400,515,He$(g)+" will be ready to work for us in "+charVacant(negChar)+" weeks...",1,1
   EndIf
   If negStage=6
    Color 255,255,255
    Text 400,505,"Negotiations have broken down for the timebeing...",1,1
   EndIf
  EndIf
  ;boxed display
  If gotim>20 And (negStage=1 Or negStage=4)
   y=460
   For box=1 To 5
    If box=4 Then y=540
    If box=5 Then y=565
    ;left boxes
    If box=<3 Then x=350 Else x=400
    If foc=box Then Color 155,0,0 Else Color 100,0,0
    Rect x-50,y-7,100,15,1
    If foc=box Then Color 255,0,0 Else Color 150,0,0
    Rect x-50,y-7,100,15,0
    ;right boxes
    If box=<3 
     x=x+99
     If foc=box Then Color 60,60,60 Else Color 20,20,20
     Rect x-45,y-7,100,15,1
     If foc=box Then Color 150,150,150 Else Color 100,100,100
     Rect x-45,y-7,100,15,0
    EndIf
    If optMouse=1 And MouseX()=>x-50 And MouseX()<x+50 And MouseY()=>y-7 And MouseY()<y+7
     If negStage=1 Then foc=box
     If negStage=4 And box=>4 Then foc=box
    EndIf
    y=y+25
   Next
   SetFont font1
   If foc=1 Then Color 255,150,0 Else Color 155,155,155
   Text 350,460,"Pay-off",1,1
   If foc=1 Then Color 255,255,255 Else Color 155,155,155
   Text 450,460,"$"+GetFigure$(negPayoff),1,1
   If foc=2 Then Color 255,150,0 Else Color 155,155,155
   Text 350,485,"Salary",1,1
   If foc=2 Then Color 255,255,255 Else Color 155,155,155
   Text 450,485,"$"+GetFigure$(negSalary),1,1
   If foc=3 Then Color 255,150,0 Else Color 155,155,155
   Text 350,510,"Contract",1,1
   If foc=3 Then Color 255,255,255 Else Color 155,155,155
   Text 450,510,negContract+" weeks",1,1
   If foc=4 Then Color 255,150,0 Else Color 155,155,155
   If negStage=1 Then Text 400,540,"OFFER",1,1
   If negStage=4 Then Text 400,540,"CONFIRM",1,1
   If foc=5 Then Color 255,150,0 Else Color 155,155,155
   Text 400,565,"WITHDRAW",1,1
  EndIf
  ;mouse cursor
  If optMouse=1
   If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuBrowse 
   DrawImage gMouse,MouseX()+10,MouseY()+9
  EndIf
 	
  Flip	
  Screenshot()

 Wend
 FreeTimer(timer)
 If go=1 Then PlaySound sMenuGo Else PlaySound sMenuBack
 If go=1 And negVerdict=1
  If charVacant(negChar)=>1 Then charArrived(negChar)=0 Else charArrived(negChar)=1
  charSalary(negChar)=negSalary
  charContract(negChar)=negContract;+charVacant(negChar)
  Trade(negChar,charFed(negChar),1)
 EndIf
 screen=38
End Function

;////////// 31. RENEW WRESTLER ///////////////////////////////////////////////////
Function RenewWrestler()
 ClsColor 0,0,0
 timer=CreateTimer(frate)
 negSalary=charSalary(negChar)
 negWorth=GetValue(negChar)*GetValue(negChar)
 If charInjury(negChar)=>10 Or charVacant(negChar)=>10 Then negWorth=negWorth/2
 negWorth=RoundOff(negWorth,10)
 If negWorth>negSalary Then negExpect=negWorth Else negExpect=negSalary
 If negWorth<negSalary And charAtt(negChar)=>50 Then negExpect=negWorth
 negPayoff=0
 negContract=4
 go=0 : gotim=0 : foc=1 : negStage=0
 While go=0
  ;ffffff FRAME RATE LOOP ffffffff 
  frames=WaitTimer(timer)
  For tcount=1 To frames
	Cls
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	gotim=gotim+1
	If gotim>20 
	 If KeyDown(keyEscape) And negStage=6 Then go=-1
	 If KeyDown(keyEscape) And negStage<>6 Then keytim=20 : gotim=0 : negStage=6 : PlaySound sMenuBack
	 If KeyDown(keyProceed) Or JoyDown(1) Or MouseClick(1)
	  If negStage=5 Then go=1
	  If negStage=6 Then go=-1
	 EndIf
	EndIf
	
	;setup deal
	If keytim=0 And (negStage=1 Or negStage=4) And gotim>20
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=10 : PlaySound sMenuBrowse
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=10 : PlaySound sMenuBrowse
	 If negStage=1
	  If foc<1 Then foc=5
	  If foc>5 Then foc=1
	 EndIf
	 If negStage=4
	  If foc<4 Then foc=5
	  If foc>5 Then foc=4
	 EndIf
	 If KeyDown(203) Or JoyXDir()=-1 Or MouseClick(2)
	   keytim=6 : PlaySound sMenuSelect
	   If foc=1 Then negPayoff=negPayoff-1000
	   If foc=2 Then negSalary=negSalary-50
	   If foc=3 Then negContract=negContract-1 : keytim=10
	 EndIf
	 If KeyDown(205) Or JoyXDir()=1 Or MouseClick(1)
	   keytim=6 : PlaySound sMenuSelect
	   If foc=1 Then negPayoff=negPayoff+1000
	   If foc=2 Then negSalary=negSalary+50
	   If foc=3 Then negContract=negContract+1 : keytim=10
	 EndIf
	 If KeyDown(keyProceed) Or JoyDown(1) Or MouseClick(1)
	  If foc=4 And negStage=1 Then keytim=20 : gotim=0 : negStage=2 : PlaySound sMenuGo
	  If foc=4 And negStage=4
	   keytim=20 : gotim=0 : negStage=5 : PlaySound sMenuGo : PlaySound sBank
	   If negVerdict=1 
	    charHap(negChar)=charHap(negChar)+Rnd(5,20)
	    charSalary(negChar)=negSalary
        charContract(negChar)=negContract
        fedMoney(1)=fedMoney(1)-negPayoff
       EndIf
	   If charHap(negChar)>99 Then charHap(negChar)=99
	  EndIf
	  If foc=5 Then keytim=20 : gotim=0 : negStage=6 : PlaySound sMenuBack
	 EndIf
	EndIf
	;checks
	If negPayoff<0 Then negPayoff=0
    If negPayoff>fedMoney(1) Then negPayoff=fedMoney(1)
    If negPayoff<0 Then negPayoff=0
    If negSalary<0 Then negSalary=0
    If negSalary>50000 Then negSalary=50000 
    If negContract<1 Then negContract=1
    If negContract>50 Then negContract=50 

    ;THINKING
	If negStage=2 And gotim>100 
	  negVerdict=1 : gotim=0 : negStage=3
	  bought=0
	  If negPayoff>negExpect*5 Or negSalary>negExpect*2 Then bought=1
	  If negVerdict=1 And negSalary<negWorth And negWorth<charSalary(negChar) Then negVerdict=2 ;TOO low!
	  If negVerdict=1 And negSalary<charSalary(negChar) And negWorth<charSalary(negChar) And charAtt(negChar)<50 Then negVerdict=3 ;won't take pay cut
	  If negVerdict=1 And negSalary<negWorth And negSalary=>charSalary(negChar) Then negVerdict=4 ;deserves more
	  If negVerdict=1 And negSalary<negWorth And negSalary<charSalary(negChar) Then negVerdict=0 ;far too low
	  If negVerdict=1 And negContract>4 And negSalary<negWorth+((negWorth/100)*(negContract/2)) Then negVerdict=5 ;unattractive contract
	  If negVerdict=1 And negChar=fedChampWorld(charFed(negChar)) And bought=0 Then negVerdict=6 ;champ
	  If negVerdict=1 And negChar=fedChampInter(charFed(negChar)) And bought=0 Then negVerdict=7 ;inter champ
	  If negVerdict=1 And (negChar=fedChampTag1(charFed(negChar)) Or negChar=fedChampTag2(charFed(negChar))) And bought=0 Then negVerdict=8 ;tag champ  
	  enemy=0
	  For count=1 To fedSize(1)
	   If fedRoster(1,count)=charRealEnemy(negChar) Then enemy=1
	  Next
	  If negVerdict=1 And enemy=1 And charHap(negChar)<50 And bought=0 Then negVerdict=10 ;enemy in the roster  
	  friend=0
	  If charRealFriend(negChar)>0 And charFed(charRealFriend(negChar))<>1 Then friend=1
	  If negVerdict=1 And friend=1 And charHap(negChar)<50 And bought=0 Then negVerdict=11 ;friend in other roster	 
	  If negVerdict=1 And charHap(negChar)<50 And bought=0 And charTough(negChar)<30 And fedRep(1)<30 Then negVerdict=12 ;disgusted
	  If negVerdict=1 And charHap(negChar)<50 And bought=0 And charTough(negChar)=>80 And fedRep(1)>70 Then negVerdict=13 ;bored
	  If negVerdict=1 And charHap(negChar)<50 And bought=0 And fedPop(1)<charPop(negChar)-50 Then negVerdict=14 ;arrogant
	  If negVerdict=1 And charHap(negChar)<20 And negSalary<negExpect*2 And bought=0 Then negVerdict=9 ;unhappy  
	  If negVerdict=1 And negContract>4 And charCharm(negChar)>90 And charPop(negChar)>90 And charAtt(negChar)<50 Then negVerdict=15 ;busy celebrity
	EndIf
	;proceed from verdict
	If keytim=0 And gotim>20 And negStage=3
	 If KeyDown(keyProceed) Or JoyDown(1) Or MouseClick(1)
	  keytim=20 : gotim=0 : negStage=1
	  If negVerdict=1 Then negStage=4
	  ;If negVerdict=0 Then negStage=6
	 EndIf
	EndIf
	;proceed to negotiations
	If keytim=0 And gotim>20 And negStage=0
	 If KeyDown(keyProceed) Or JoyDown(1) Or MouseClick(1)
	  keytim=20 : gotim=0 : negStage=1
	 EndIf
	EndIf
		
  Next
  ;fffff END OF FRAME RATING fffffffff

  ;DISPLAY
  TileImage gFedTile
  DrawImage gFedLogo2,400,120
  ;office
  DrawImage gOffice,400,320
  DrawImage gBodiesFlip,459,296,charBody2(fedBooker(1))-1
  DrawImage gHeadsFlip,461,292,charHead2(fedBooker(1))-1
  DrawImage gDesk,450,360
  ;visitor stats
  DrawImage gLegs,335,359,charLegs2(negChar)-1
  DrawImage gBodies,336,303,charBody2(negChar)-1
  DrawImage gHeads,334,298,charHead2(negChar)-1
  DrawStats(negChar,3)
  ;fed data
  If negStage=1 Or negStage=4
   DrawImage fedLogo(1),680,280
   SetFont font1
   Color 255,180,0
   Text 641,325,"Bank:"
   Text 611,340,"Popularity:"
   Text 607,355,"Reputation:"
   Text 631,370,"Roster:"
   Color 255,255,255
   Text 675,325,"$"+GetFigure$(fedMoney(1))
   Text 682,347,fedPop(1),1,1
   Text 682,362,fedRep(1),1,1
   Text 675,370,fedSize(1)+" wrestlers"
   Text 675,385,"($"+GetFigure$(GetWages(1))+")"
  EndIf
  ;negotiation display
  If gotim>20
   SetFont font2
   Color 255,255,255
   If headGender(charHead1(negChar))=1 Then g=1 Else g=0 ;get gender!
   If negStage=0 And charSalary(negChar)>negWorth+(negWorth/10)
    Text 400,487,charName$(negChar)+" is no longer worth "+Lower$(His$(g))+" $"+GetFigure$(charSalary(negChar))+" salary.",1,1
    Text 400,515,"We should attempt to negotiate a more reasonable figure...",1,1
   EndIf
   If negStage=0 And charSalary(negChar)=>negWorth And charSalary(negChar)<negWorth+(negWorth/10)
    Text 400,487,charName$(negChar)+" is earning a perfectly reasonable salary.",1,1
    Text 400,515,"We should attempt to maintain that figure...",1,1
   EndIf
   If negStage=0 And charSalary(negChar)<negWorth
    Text 400,487,charName$(negChar)+"'s value has risen since "+Lower$(He$(g))+" last signed with us.",1,1
    Text 400,515,"We should offer "+Him$(g)+" a considerable pay rise...",1,1
   EndIf
   ;thinking
   If negStage=2
    If gotim=>20 And gotim<45 Then DrawImage gThink(1),360,260
    If gotim=>45 And gotim<70 Then DrawImage gThink(2),360,260
    If gotim=>70 Then DrawImage gThink(3),360,260
   EndIf
   ;verdicts ----------------------------------------
   If negStage=3 And negVerdict<>1 Then Color 200,0,0
   If negStage=3 And negVerdict=0
    Text 400,487,charName$(negChar)+" has obviously turned down that offer.",1,1
    Text 400,515,"It's less than "+Lower$(He$(g))+"'s worth and less than "+Lower$(He$(g))+"'s earning already...",1,1
   EndIf
   If negStage=3 And negVerdict=2
    Text 400,480,charName$(negChar)+" has obviously turned down that offer.",1,1
    Text 400,505,He$(g)+" acknowledges that "+Lower$(He$(g))+"'s not as valuable as "+Lower$(He$(g))+" once was,",1,1
    Text 400,530,"but that salary is still a little insulting...",1,1
   EndIf
   If negStage=3 And negVerdict=3
    Text 400,487,charName$(negChar)+" has turned down that offer.",1,1
    Text 400,515,He$(g)+"'s convinced that "+Lower$(He$(g))+"'s still worth "+Lower$(His$(g))+" current salary...",1,1
   EndIf
   If negStage=3 And negVerdict=4
    Text 400,480,charName$(negChar)+" has turned down that offer.",1,1
    Text 400,505,He$(g)+" feels that "+Lower$(He$(g))+" has improved since "+Lower$(He$(g))+" last signed with us",1,1
    Text 400,530,"and now deserves a salary of around $"+GetFigure$(negWorth+(negWorth/5))+"...",1,1
   EndIf
   If negStage=3 And negVerdict=5
    Text 400,480,charName$(negChar)+" has turned down that offer.",1,1
    Text 400,505,He$(g)+" doesn't want to commit to a "+negContract+" week contract.",1,1
    Text 400,530,"Not unless "+Lower$(His$(g))+" salary is increased accordingly...",1,1
   EndIf
   If negStage=3 And negVerdict=6
    Text 400,487,charName$(negChar)+" has turned down that offer.",1,1
    Text 400,515,"As your World Champion "+Lower$(He$(g))+" feels that "+Lower$(He$(g))+" deserves more money...",1,1
   EndIf
   If negStage=3 And negVerdict=7
    Text 400,487,charName$(negChar)+" has turned down that offer.",1,1
    Text 400,515,"As your Inter Champion "+Lower$(He$(g))+" feels that "+Lower$(He$(g))+" deserves more money...",1,1
   EndIf
   If negStage=3 And negVerdict=8
    Text 400,487,charName$(negChar)+" has turned down that offer.",1,1
    Text 400,515,"As a Tag Champion "+Lower$(He$(g))+" feels that "+Lower$(He$(g))+" deserves more money...",1,1
   EndIf
   If negStage=3 And negVerdict=9
    Text 400,480,charName$(negChar)+" has turned down that offer.",1,1
    Text 400,505,He$(g)+" hasn't enjoyed working for us and can't wait to leave!",1,1
    Text 400,530,"It'll take a substantial sum of money to appease "+Him$(g)+"...",1,1
   EndIf
   If negStage=3 And negVerdict=10
    Text 400,480,charName$(negChar)+" has turned down that offer.",1,1
    Text 400,505,He$(g)+" doesn't want to work for the same company as "+charName$(charRealEnemy(negChar))+"!",1,1
    Text 400,530,"It'll take a substantial pay-off to make "+Him$(g)+" swallow "+Lower$(His$(g))+" pride...",1,1
   EndIf
   If negStage=3 And negVerdict=11
    Text 400,480,charName$(negChar)+" has turned down that offer.",1,1
    Text 400,505,He$(g)+" wants to go and work with "+Lower$(His$(g))+" friend, "+charName$(charRealFriend(negChar))+".",1,1
    Text 400,530,"It'll take a substantial sum of money to keep "+Him$(g)+" here...",1,1
   EndIf
   If negStage=3 And negVerdict=12
    Text 400,480,charName$(negChar)+" has turned down that offer.",1,1
    Text 400,505,He$(g)+"'s disgusted by the hardcore content of "+fedName$(1)+" shows.",1,1
    Text 400,530,"It'll take a substantial pay-off to make "+Him$(g)+" swallow "+Lower$(His$(g))+" pride...",1,1
   EndIf
   If negStage=3 And negVerdict=13
    Text 400,480,charName$(negChar)+" has turned down that offer.",1,1
    Text 400,505,He$(g)+"'s bored with "+fedName$(1)+"'s tame style of wrestling.",1,1
    Text 400,530,"It'll take a substantial sum of money to appease "+Him$(g)+"...",1,1
   EndIf
   If negStage=3 And negVerdict=14
    Text 400,480,charName$(negChar)+" has turned down that offer.",1,1
    Text 400,505,He$(g)+" feels that "+Lower$(He$(g))+"'s too big a star to work for "+fedName$(1)+".",1,1
    Text 400,530,"It'll take a substantial pay-off to make "+Him$(g)+" swallow "+Lower$(His$(g))+" pride...",1,1
   EndIf
   If negStage=3 And negVerdict=15
    Text 400,480,charName$(negChar)+" has turned down that offer.",1,1
    Text 400,505,He$(g)+"'s far too busy to commit to a "+negContract+" week contract.",1,1
    Text 400,530,He$(g)+" doesn't see "+Him$(g)+"self as a full-time wrestler...",1,1
   EndIf   
   ;---------------------------------------------------------
   If negStage=3 And negVerdict=1
    Color 0,200,0
    Text 400,505,charName$(negChar)+" has accepted that offer!",1,1
   EndIf
   If negStage=5
    Color 255,255,255
    Text 400,487,charName$(negChar)+" has renewed "+Lower$(His$(g))+" contract with "+fedName$(1)+"!",1,1
    Text 400,515,He$(g)+" will remain on the roster for the next "+charContract(negChar)+" weeks...",1,1
   EndIf
   If negStage=6
    Color 255,255,255
    Text 400,505,"Negotiations have broken down for the timebeing...",1,1
   EndIf
  EndIf
  ;boxed display
  If gotim>20 And (negStage=1 Or negStage=4)
   y=460
   For box=1 To 5
    If box=4 Then y=540
    If box=5 Then y=565
    ;left boxes
    If box=<3 Then x=350 Else x=400
    If foc=box Then Color 155,0,0 Else Color 100,0,0
    Rect x-50,y-7,100,15,1
    If foc=box Then Color 255,0,0 Else Color 150,0,0
    Rect x-50,y-7,100,15,0
    ;right boxes
    If box=<3 
     x=x+99
     If foc=box Then Color 60,60,60 Else Color 20,20,20
     Rect x-45,y-7,100,15,1
     If foc=box Then Color 150,150,150 Else Color 100,100,100
     Rect x-45,y-7,100,15,0
    EndIf
    If optMouse=1 And MouseX()=>x-50 And MouseX()<x+50 And MouseY()=>y-7 And MouseY()<y+7
     If negStage=1 Then foc=box
     If negStage=4 And box=>4 Then foc=box
    EndIf
    y=y+25
   Next
   SetFont font1
   If foc=1 Then Color 255,150,0 Else Color 155,155,155
   Text 350,460,"Pay-off",1,1
   If foc=1 Then Color 255,255,255 Else Color 155,155,155
   Text 450,460,"$"+GetFigure$(negPayoff),1,1
   If foc=2 Then Color 255,150,0 Else Color 155,155,155
   Text 350,485,"Salary",1,1
   If foc=2 Then Color 255,255,255 Else Color 155,155,155
   Text 450,485,"$"+GetFigure$(negSalary),1,1
   If foc=3 Then Color 255,150,0 Else Color 155,155,155
   Text 350,510,"Contract",1,1
   If foc=3 Then Color 255,255,255 Else Color 155,155,155
   Text 450,510,negContract+" weeks",1,1
   If foc=4 Then Color 255,150,0 Else Color 155,155,155
   If negStage=1 Then Text 400,540,"OFFER",1,1
   If negStage=4 Then Text 400,540,"CONFIRM",1,1
   If foc=5 Then Color 255,150,0 Else Color 155,155,155
   Text 400,565,"WITHDRAW",1,1
  EndIf
  ;mouse cursor
  If optMouse=1
   If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuBrowse 
   DrawImage gMouse,MouseX()+10,MouseY()+9
  EndIf
 	
  Flip	
  Screenshot()

 Wend
 FreeTimer(timer)
 If go=1 Then PlaySound sMenuGo Else PlaySound sMenuBack
 If go=1 And negVerdict=1 
  SaveFeds()
  SaveAllChars()
 EndIf
 screen=38
End Function

;////////// 33. RELEASE WRESTLER ///////////////////////////////////////////////////
Function ReleaseWrestler()
 ClsColor 0,0,0
 timer=CreateTimer(frate)
 negBuyout=charContract(negChar)*charSalary(negChar)
 If fedProd(fed,17)=prodTime(17) Then negBuyout=negBuyout/2
 negBuyout=RoundOff(negBuyout,10)
 go=0 : gotim=0 : foc=1 : negStage=0
 While go=0
  ;ffffff FRAME RATE LOOP ffffffff 
  frames=WaitTimer(timer)
  For tcount=1 To frames
	Cls
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	gotim=gotim+1
	If gotim>20 
	 If KeyDown(keyEscape) And negStage=3 Then go=-1
	 If KeyDown(keyEscape) And negStage<>3 Then keytim=20 : gotim=0 : negStage=3 : PlaySound sMenuBack
	 If KeyDown(keyProceed) Or JoyDown(1) Or MouseClick(1)
	  If negStage=2 Then go=1
	  If negStage=3 Then go=-1
	 EndIf
	EndIf
	
	;setup deal
	If keytim=0 And negStage=1 And gotim>20
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=10 : PlaySound sMenuBrowse
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=10 : PlaySound sMenuBrowse
	 If foc<1 Then foc=2
	 If foc>2 Then foc=1
	 If KeyDown(keyProceed) Or JoyDown(1) Or MouseClick(1)
	  If foc=1
	   keytim=20 : gotim=0 : negStage=2 : PlaySound sMenuGo
	   If negBuyout>0 Then PlaySound sBank
	   fedMoney(1)=fedMoney(1)-negBuyout
	  EndIf
	  If foc=2 Then keytim=20 : gotim=0 : negStage=3 : PlaySound sMenuBack
	 EndIf
	EndIf

	;proceed to negotiations
	If keytim=0 And gotim>20 And negStage=0
	 If KeyDown(keyProceed) Or JoyDown(1) Or MouseClick(1)
	  keytim=20 : gotim=0 : negStage=1
	 EndIf
	EndIf
		
  Next
  ;fffff END OF FRAME RATING fffffffff

  ;DISPLAY
  TileImage gFedTile
  DrawImage gFedLogo2,400,120
  ;office
  DrawImage gOffice,400,320
  DrawImage gBodiesFlip,459,296,charBody2(fedBooker(1))-1
  DrawImage gHeadsFlip,461,292,charHead2(fedBooker(1))-1
  DrawImage gDesk,450,360
  ;visitor stats
  DrawImage gLegs,335,359,charLegs2(negChar)-1
  DrawImage gBodies,336,303,charBody2(negChar)-1
  DrawImage gHeads,334,298,charHead2(negChar)-1
  DrawStats(negChar,3)
  ;visiting fed
  If negStage=1
   ;your fed
   DrawImage fedLogo(1),680,280
   SetFont font1
   Color 255,180,0
   Text 641,325,"Bank:"
   Text 611,340,"Popularity:"
   Text 607,355,"Reputation:"
   Text 631,370,"Roster:"
   Color 255,255,255
   Text 675,325,"$"+GetFigure$(fedMoney(1))
   Text 682,347,fedPop(1),1,1
   Text 682,362,fedRep(1),1,1
   Text 675,370,fedSize(1)+" wrestlers"
   Text 675,385,"($"+GetFigure$(GetWages(1))+")"
  EndIf
  ;negotiation display
  If gotim>20
   SetFont font2
   Color 255,255,255
   If headGender(charHead1(negChar))=1 Then g=1 Else g=0 ;get gender!
   If negStage=0 And charContract(negChar)=0
    Text 400,487,charName$(negChar)+" is no longer contracted to work for us.",1,1
    Text 400,515,"We are free to release "+Him$(g)+"...",1,1
   EndIf
   If negStage=0 And charContract(negChar)>0 And fedProd(fed,17)<>prodTime(17)
    Text 400,487,charName$(negChar)+" has "+charContract(negChar)+" weeks to go on "+Lower$(His$(g))+" $"+GetFigure$(charSalary(negChar))+" per week contract.",1,1
    Text 400,515,"It will cost $"+GetFigure$(negBuyout)+" to buy "+Him$(g)+" out of that contract...",1,1
   EndIf
   If negStage=0 And charContract(negChar)>0 And fedProd(fed,17)=prodTime(17)
    Text 400,480,charName$(negChar)+" has "+charContract(negChar)+" weeks to go on "+Lower$(His$(g))+" $"+GetFigure$(charSalary(negChar))+" per week contract.",1,1
    Text 400,505,"Thanks to our Lawyers, it will only cost a reduced",1,1
    Text 400,530,"$"+GetFigure$(negBuyout)+" to buy "+Him$(g)+" out of that contract...",1,1
   EndIf
   If negStage=2
    Text 400,505,charName$(negChar)+" has agreed to seek employment elsewhere...",1,1
   EndIf
   If negStage=3
    Text 400,505,charName$(negChar)+" will stay with us for the timebeing...",1,1
   EndIf
  EndIf
  ;options
  If gotim>20 And negStage=1
   If foc=1 Then Color 155,0,0 Else Color 100,0,0
   Rect 330,473,140,15,1
   If foc=1 Then Color 255,0,0 Else Color 150,0,0
   Rect 330,473,140,15,0
   SetFont font1
   If foc=1 Then Color 255,150,0 Else Color 155,155,155
   If negBuyout>0 Then Text 400,480,"PAY $"+GetFigure$(negBuyout),1,1
   If negBuyout=0 Then Text 400,480,"RELEASE WRESTLER",1,1
   If foc=2 Then Color 155,0,0 Else Color 100,0,0
   Rect 330,503,140,15,1
   If foc=2 Then Color 255,0,0 Else Color 150,0,0
   Rect 330,503,140,15,0
   SetFont font1
   If foc=2 Then Color 255,150,0 Else Color 155,155,155
   Text 400,510,"KEEP WRESTLER",1,1
   If optMouse=1 And MouseX()=>330 And MouseX()<470 And MouseY()=>473 And MouseY()<487 Then foc=1
   If optMouse=1 And MouseX()=>330 And MouseX()<470 And MouseY()=>496 And MouseY()<510 Then foc=2
  EndIf
  ;mouse cursor
  If optMouse=1
   If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuBrowse 
   DrawImage gMouse,MouseX()+10,MouseY()+9
  EndIf
 	
  Flip	
  Screenshot()

 Wend
 FreeTimer(timer)
 If go=1 Then PlaySound sMenuGo Else PlaySound sMenuBack
 If go=1
  charArrived(negChar)=1 : charContract(negChar)=0
  charSalary(negChar)=GetValue(negChar)*GetValue(negChar)
  Trade(negChar,1,5)
 EndIf
 screen=38
End Function

;////////// 34. SELL WRESTLER ///////////////////////////////////////////////////
Function SellWrestler(task) ;(0=your sell, 1=their buy)
 ClsColor 0,0,0
 timer=CreateTimer(frate)
 If task=0 Then negWorth=charContract(negChar)*(GetValue(negChar)*GetValue(negChar))
 If task=1 Then negWorth=(charContract(negChar)*charSalary(negChar))
 If charInjury(negChar)=>10 Or charVacant(negChar)=>10 Then negWorth=negWorth/2
 negWorth=RoundOff(negWorth,10)
 negPayoff=0
 negStance=GetValueRating(negChar)
 If fedSize(fed)>35 Then negStance=negStance-1 ;too full for losers 
 If task=0 Then negStance=negStance-1 ;your desperate!
 If task=0 And fed=6 And charCharm(negChar)<80 Then negStance=negStance-2 ;hollywood
 If charInjury(negChar)=>5 Or charVacant(negChar)=>5 Then negStance=negStance-1 ;damaged goods
 If charInjury(negChar)=>15 Or charVacant(negChar)=>15 Then negStance=negStance-1 ;damaged goods
 If charContract(negChar)=>20 Then negStance=negStance-1 ;contract too large
 If negStance<0 Then negStance=0
 If fedMoney(fed)<negWorth*GetValueRating(negChar) Then negStance=0
 If task=0 Then negChances=Rnd(0,negStance)
 If task=1 Then negChances=Rnd(1,negStance*2)
 If negStance>0 And negChances=0 Then negChances=1
 go=0 : gotim=0 : foc=1 : negStage=0
 While go=0
  ;ffffff FRAME RATE LOOP ffffffff 
  frames=WaitTimer(timer)
  For tcount=1 To frames
	Cls
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	gotim=gotim+1
	If gotim>20 
	 If KeyDown(keyEscape) And negStage=3 Then go=-1
	 If KeyDown(keyEscape) And negStage<>3 Then keytim=20 : gotim=0 : negStage=3 : PlaySound sMenuBack
	 If KeyDown(keyProceed) Or JoyDown(1) Or MouseClick(1)
	  If negStage=4 Then go=1
	  If negStage=3 Then go=-1
	 EndIf
	EndIf
	
	;setup deal
	If keytim=0 And negStage=2 And gotim>20
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=10 : PlaySound sMenuBrowse
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=10 : PlaySound sMenuBrowse
	 If foc<1 Then foc=3
	 If foc>3 Then foc=1
	 If KeyDown(keyProceed) Or JoyDown(1) Or MouseClick(1)
	  If foc=1
	   keytim=20 : gotim=0 : negStage=4 : PlaySound sMenuGo : PlaySound sBank
	   charVacant(negChar)=Rnd(0,4) : charHap(negChar)=Rnd(10,90)
	   fedMoney(1)=fedMoney(1)+negPayoff
       fedMoney(fed)=fedMoney(fed)-negPayoff
       charContract(negChar)=Rnd(4,25)
  	   charSalary(negChar)=charSalary(negChar)+((charSalary(negChar)/100)*(charContract(negChar)/2))
  	   charSalary(negChar)=RoundOff(charSalary(negChar),10)
	  EndIf
	  If foc=2 
	   keytim=20 : gotim=0 : negStage=1 : PlaySound sMenuGo
	   negChances=negChances-1
	   If negChances<0 Then negChances=0
	  EndIf
	  If foc=3 Then keytim=20 : gotim=0 : negStage=3 : PlaySound sMenuGo
	 EndIf
	EndIf

    ;THINKING
	If negStage=1 And gotim>100 
      gotim=0
	  If negChances>0 
	   adder=Rnd((negWorth/2),negWorth*2)
	   adder=RoundOff(adder,10)
	   negPayoff=negPayoff+adder
	   If negPayoff>fedMoney(fed) Then negPayoff=fedMoney(fed)
	   negStage=2
	  Else
	   negStage=3
	  EndIf
	EndIf
	;proceed from verdict
	If keytim=0 And gotim>20 And negStage=2
	 If KeyDown(keyProceed) Or JoyDown(1) Or MouseClick(1)
	  keytim=20 : gotim=0 : negStage=1
	 EndIf
	EndIf
	;proceed to think
	If keytim=0 And gotim>20 And negStage=0
	 If KeyDown(keyProceed) Or JoyDown(1) Or MouseClick(1)
	  keytim=20 : gotim=0
	  If negStance>0 Then negStage=1 Else negStage=3
	 EndIf
	EndIf
		
  Next
  ;fffff END OF FRAME RATING fffffffff

  ;DISPLAY
  TileImage gFedTile
  DrawImage gFedLogo2,400,120
  ;office
  DrawImage gOffice,400,320
  DrawImage gBodiesFlip,459,296,charBody2(fedBooker(fed))-1
  DrawImage gHeadsFlip,461,292,charHead2(fedBooker(fed))-1
  DrawImage gDesk,450,360
  ;visitor stats
  DrawImage gLegs,305,354,charLegs2(fedBooker(1))-1
  DrawImage gBodies,306,298,charBody2(fedBooker(1))-1
  DrawImage gHeads,304,293,charHead2(fedBooker(1))-1
  If negChar<>fedBooker(charFed(negChar))
   DrawImage gLegs,335,359,charLegs2(negChar)-1
   DrawImage gBodies,336,303,charBody2(negChar)-1
   DrawImage gHeads,334,298,charHead2(negChar)-1
  EndIf
  DrawStats(negChar,3)
  ;visiting fed
  If negStage=2
   DrawImage fedLogo(1),120,280
   SetFont font1
   Color 255,180,0
   Text 86,325,"Bank:"
   Text 56,340,"Popularity:"
   Text 52,355,"Reputation:"
   Text 76,370,"Roster:"
   Color 255,255,255
   Text 120,325,"$"+GetFigure$(fedMoney(1))
   Text 127,347,fedPop(1),1,1
   Text 127,362,fedRep(1),1,1
   Text 120,370,fedSize(1)+" wrestlers" 
   Text 120,385,"($"+GetFigure$(GetWages(1))+")"
   ;Text 120,400,"Chances: "+negChances
   ;your fed
   DrawImage fedLogo(fed),680,280
   SetFont font1
   Color 255,180,0
   Text 641,325,"Bank:"
   Text 611,340,"Popularity:"
   Text 607,355,"Reputation:"
   Text 631,370,"Roster:"
   Color 255,255,255
   Text 675,325,"$"+GetFigure$(fedMoney(fed))
   Text 682,347,fedPop(fed),1,1
   Text 682,362,fedRep(fed),1,1
   Text 675,370,fedSize(fed)+" wrestlers"
   Text 675,385,"($"+GetFigure$(GetWages(fed))+")"
  EndIf
  ;negotiation display
  If gotim>20
   SetFont font2
   Color 255,255,255
   If headGender(charHead1(negChar))=1 Then g=1 Else g=0 ;get gender!
   value=0
   If GetValueRating(negChar)=>3 Then value=1
   If fedChampWorld(1)=negChar Or fedChampInter(1)=negChar Or fedChampTag1(1)=negChar Or fedChampTag2(1)=negChar Then value=2
   If negStage=0 And task=1
    Text 400,480,fedName$(fed)+" are interested in buying "+charName$(negChar)+".",1,1
    Text 400,505,He$(g)+"'s tied to us with a "+charContract(negChar)+" week contract that's worth $"+GetFigure$(negWorth)+".",1,1
    If value=0 Then Text 400,530,He$(g)+" isn't a particularly valuable member of the roster...",1,1
    If value=1 Then Text 400,530,He$(g)+"'s a valuable performer so we should probably hang onto "+Him$(g)+"...",1,1
    If value=2 Then Text 400,530,He$(g)+"'s a decorated member of the roster so we shouldn't sell "+Him$(g)+"...",1,1
   EndIf
   If negStage=0 And task=0 And negStance=0
    Text 400,505,fedShort$(fed)+" aren't interested in buying "+charName$(negChar)+"...",1,1
   EndIf
   If negStage=0 And task=0 And negStance=1
    Text 400,505,fedShort$(fed)+" are mildly interested in buying "+charName$(negChar)+"...",1,1
   EndIf
   If negStage=0 And task=0 And negStance=2
    Text 400,505,fedShort$(fed)+" are interested in buying "+charName$(negChar)+"...",1,1
   EndIf
   If negStage=0 And task=0 And negStance=3
    Text 400,505,fedShort$(fed)+" are interested in buying "+charName$(negChar)+"...",1,1
   EndIf
   If negStage=0 And task=0 And negStance=4
    Text 400,505,fedShort$(fed)+" are very interested in buying "+charName$(negChar)+"...",1,1
   EndIf
   ;thinker
   If negStage=1
    If gotim=>20 And gotim<45 Then DrawImage gThink(1),487,254
    If gotim=>45 And gotim<70 Then DrawImage gThink(2),487,254
    If gotim=>70 Then DrawImage gThink(3),487,254
   EndIf
   ;verdicts ----------------------------------------
   If negStage=2
    Text 400,465,"Will you accept $"+GetFigure$(negPayoff)+"?",1,1
   EndIf
   If negStage=3
    Text 400,505,"Negotiations have broken down for the timebeing...",1,1
   EndIf
   If negStage=4
    Text 400,505,charName$(negChar)+" has joined "+fedName$(fed)+"!",1,1
   EndIf
  EndIf
  ;boxed display
  If gotim>20 And negStage=2
   y=495
   For box=1 To 3
    x=400
    If foc=box Then Color 155,0,0 Else Color 100,0,0
    Rect x-50,y-7,100,15,1
    If foc=box Then Color 255,0,0 Else Color 150,0,0
    Rect x-50,y-7,100,15,0
    If optMouse=1 And MouseX()=>x-50 And MouseX()<x+50 And MouseY()=>y-7 And MouseY()<y+7 Then foc=box
    y=y+25
   Next
   SetFont font1
   If foc=1 Then Color 255,150,0 Else Color 155,155,155
   Text 400,495,"ACCEPT",1,1
   If foc=2 Then Color 255,150,0 Else Color 155,155,155
   Text 400,520,"KEEP TALKING",1,1
   If foc=3 Then Color 255,150,0 Else Color 155,155,155
   Text 400,545,"DECLINE",1,1
  EndIf
  ;mouse cursor
  If optMouse=1
   If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuBrowse 
   DrawImage gMouse,MouseX()+10,MouseY()+9
  EndIf
 	
  Flip	
  Screenshot()

 Wend
 FreeTimer(timer)
 If go=1 Then PlaySound sMenuGo Else PlaySound sMenuBack
 If go=1
  charArrived(negChar)=1
  Trade(negChar,1,fed)
 EndIf
 If task=0 And go=1 Then screen=38
 If task=0 And go=-1 Then screen=37
End Function

;CALCULATE 1'000'000 FIGURE
Function GetFigure$(value)
 If value>0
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
  figure$=mil$+tho$+hun$
 Else
  figure$=value
 EndIf
 Return figure$
End Function

;GET VALUE TO NEAREST 10
Function RoundOff(value,degree)
 floater#=value/degree
 inty=Int(floater#)
 returner=inty*degree
 Return returner
End Function 

;GET WAGE COST
Function GetWages(fedder)
 value=0
 For count=1 To fedSize(fedder)
  payable=1
  If charArrived(fedRoster(fedder,count))=0 Then payable=0
  If charInjury(fedRoster(fedder,count))>0 And fedProd(fedder,3)=prodTime(3) Then payable=-1
  If charVacant(fedRoster(fedder,count))>0 And fedProd(fedder,17)=prodTime(17) Then payable=-1
  If payable=1 Then value=value+charSalary(fedRoster(fedder,count))
  If payable=-1 Then value=value+(charSalary(fedRoster(fedder,count))/2) ;half price!
 Next
 Return value
End Function

;////////// 29. End Night ///////////////////////////////////////////////////
Function EndNight()
 For count=1 To 4
  showOldPop(count)=fedPop(count)
 Next
 ;calc revenues
 If ppv>0 Then entTicket=25 Else entTicket=15
 entGate=entTicket*entAttendance
 entGate=RoundOff(entGate,10)
 entMerchandise=GetValue(fedChampWorld(1))*GetValue(fedChampWorld(1))
 If entMerchandise>entAttendance Then entMerchandise=entAttendance
 entMerchandise=Rnd(entMerchandise/2,entMerchandise)
 If segment=0 Then entAttendance=0 : entGate=0 : entMerchandise=0 ;refunds!
 entRevenue=entGate+(entMerchandise*10)
 entWages=GetWages(1)
 If interWeek=week And interMonth=month Then entWages=charSalary(interChar)
 If interWeek=week And interMonth=month And interResult<>1 Then entRevenue=0 : fedMoney(interFed)=fedMoney(interFed)+entRevenue
 entProfit=entRevenue-entWages
 If optTribute>0 Or tempApron=6 Then entWages=0 : entProfit=0
 ;calculate developments
 newMoney=fedMoney(1)+entProfit
 newPop=fedPop(1) : newRep=fedRep(1)
 vCrowdMax#=1 : vCrowd#=1
 If entNightRating=1 Then fallfactor=(fedPop(1)/9)
 If entNightRating=2 Then fallfactor=(fedPop(1)/18)
 If fallfactor<1 Then fallfactor=1
 If entNightRating=1 Then newPop=fedPop(1)-fallfactor : Pop(0,3,1)
 If entNightRating=2 Then newPop=fedPop(1)-fallfactor : Pop(0,5,1)
 If entNightRating=3 Then newPop=fedPop(1)+1 : Pop(0,6,1)
 If entNightRating=4 Then newPop=fedPop(1)+2 : Pop(0,2,1)
 If entNightRating=5 Then newPop=fedPop(1)+3 : Pop(0,7,1)
 If entHardAv>110 Then newRep=fedRep(1)-5
 If entHardAv=>80 And entHardAv<110 Then newRep=fedRep(1)-3
 If entHardAv=>55 And entHardAv<80 Then newRep=fedRep(1)-1
 If entHardAv=>30 And entHardAv<55 And segment=>1 Then newRep=fedRep(1)+1
 If entHardAv<30 And segment=>1 Then newRep=fedRep(1)+3
 If segment<entNightExpect Then newRep=newRep-1
 If segment=0 Then newRep=fedRep(1)-1
 ;tribute/PPV benefits
 If (optTribute>0 Or tempApron=6) And entProfit>0 Then newRep=newRep+3 : newPop=newPop+1
 If ppv>0
  If newPop>fedPop(1) Then newPop=newPop+1 Else newPop=newPop-1
  If newRep>fedRep(1) Then newRep=newRep+1 Else newRep=newRep-1
 EndIf
 ;inter results
 If interWeek=week And interMonth=month And interResult=1 Then newPop=fedPop(1)+(fedPop(interFed)/18) : fedPop(interFed)=fedPop(interFed)-(fedPop(interFed)/18) : newRep=fedRep(1)+1 : fedRep(interFed)=fedRep(interFed)-1
 If interWeek=week And interMonth=month And interResult=interFed Then newPop=fedPop(1)-(fedPop(1)/18) : fedPop(interFed)=fedPop(interFed)+(fedPop(1)/18) : newRep=fedRep(1)-1 : fedRep(interFed)=fedRep(interFed)+1
 ;check limits
 If newPop<1 Then newPop=1
 If newPop>99 Then newPop=99
 If newRep<1 Then newRep=1
 If newRep>99 Then newRep=99
 ;get factor
 factor=50
 If entProfit>1000 Then factor=100
 If entProfit>10000 Or entProfit<0 Then factor=1000
 If entProfit>100000 Then factor=10000
 If entProfit>1000000 Then factor=100000
 ;store old values
 oldMoney=fedMoney(1)
 oldPop=fedPop(1)
 oldRep=fedRep(1)
 ;/////////
 ClsColor 0,0,0
 timer=CreateTimer(frate)
 go=0 : gotim=0 : foc=1 : subfoc=1
 While go=0
  ;ffffff FRAME RATE LOOP ffffffff 
  frames=WaitTimer(timer)
  For tcount=1 To frames
	Cls
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	gotim=gotim+1
	;If gotim<0 And gotim>-90
	 ;If keydown(keyProceed) Or JoyDown(1) Or MouseClick(1) Or keydown(keyEscape) Then gotim=70
	;EndIf
	
	;browse stats
	If gotim>80
	 If foc=1 And keytim=0
	  If gotim=81 Then PlaySound sBank
	  If fedMoney(1)<newMoney Then fedMoney(1)=fedMoney(1)+factor : keytim=5 : PlaySound sMenuSelect
	  If fedMoney(1)>newMoney Then fedMoney(1)=fedMoney(1)-factor : keytim=5 : PlaySound sMenuSelect
	  If fedMoney(1)>newMoney-(factor+10) And fedMoney(1)<newMoney+(factor+10) Then fedMoney(1)=newMoney : foc=foc+1 : keytim=50 : PlaySound sMenuBrowse
	 EndIf
	 If foc=2 And keytim=0
	  If fedPop(1)<newPop Then fedPop(1)=fedPop(1)+1 : keytim=20 : PlaySound sMenuSelect
	  If fedPop(1)>newPop Then fedPop(1)=fedPop(1)-1 : keytim=20 : PlaySound sMenuSelect
	  If fedPop(1)=newPop And keytim=0 Then foc=foc+1 : keytim=50 : PlaySound sMenuBrowse
	 EndIf
	 If foc=3 And keytim=0
	  If fedRep(1)<newRep Then fedRep(1)=fedRep(1)+1 : keytim=20 : PlaySound sMenuSelect
	  If fedRep(1)>newRep Then fedRep(1)=fedRep(1)-1 : keytim=20 : PlaySound sMenuSelect
	  If fedRep(1)=newRep And keytim=0 Then foc=foc+1 : keytim=40 : PlaySound sMenuBrowse
	 EndIf
	 If KeyDown(keyProceed) Or JoyDown(1) Or MouseClick(1) Or KeyDown(keyEscape) 
	  If foc<4 keytim=keytim-8
	  If foc=4 And keytim=0 Then go=1
	 EndIf
	 If foc=4 And keytim=0
	  If KeyDown(200) Or JoyYDir()=-1 Then subfoc=subfoc-1 : keytim=10 : PlaySound sMenuBrowse
	  If KeyDown(208) Or JoyYDir()=1 Then subfoc=subfoc+1 : keytim=10 : PlaySound sMenuBrowse
	  If subfoc<1 Then subfoc=2
	  If subfoc>2 Then subfoc=1
	 EndIf
	 ;cheats
	 If KeyDown(14) And keytim=0 Then fedPop(1)=Rnd(10,90) : fedRep(1)=Rnd(10,90) : PlaySound sTrash : keytim=20
	 If KeyDown(22) And keytim=0
	  PlaySound sCrowd(10) : keytim=20
	  For count=1 To fedSize(1)
	   charWorked(fedRoster(1,count))=1
	  Next
	 EndIf
	EndIf
		
  Next
  ;fffff END OF FRAME RATING fffffffff

  ;DISPLAY
  TileImage gFedTile
  If tempApron=>4 Then DrawImage gPPVid(tempApron),400,120 Else DrawImage fedLogo(1),400,120
  DrawImage gStar(entNightRating),400,170
  ;SetFont font1
  ;Color 100,100,110
  ;Text 400,190,"("+segment+" segments)",1,1
  ;Color 150,0,0
  ;Text 400,205,"Hardcore: "+entHardAv,1,1
  ;office
  DrawImage gOffice,400,320
  DrawImage gBodiesFlip,459,296,charBody2(fedBooker(fed))-1
  DrawImage gHeadsFlip,461,292,charHead2(fedBooker(fed))-1
  DrawImage gDesk,450,360
  ;data
  Color 255,180,0
  SetFont font1b
  ;Text 160,85,textWeek$(week)+" Week of "+textMonth$(month)+" "+year,1,1
  ;Text 610,85,fedName$(1),1,1
  SetFont font1
  Text 118,85, "Date:"
  Text 78,100, "Attendance:"
  ;charName$(fedChampWorld(1))+
  Text 68,115," Merchandise:"
  Text 93,130, "Revenue:"
  Text 104,145, "Wages:"
  Text 112,160, "Profit:"
  Text 566,100, "Bank:"
  Text 536,115, "Popularity:"
  Text 532,130, "Reputation:"
  Text 556,145, "Roster:"
  Color 255,255,255
  Text 150,85,textWeek$(week)+" Week of "+textMonth$(month)+" "+year
  Text 150,100,GetFigure$(entAttendance)+" x $"+entTicket
  Text 150,115,GetFigure$(entMerchandise)+" x $10"
  If interWeek=week And interMonth=month And interResult<>1
   Text 150,130,"$0 (LOST!)"
  Else
   If segment=0 Then Text 150,130,"$0 (REFUNDED!)"
   If segment>0 Then Text 150,130,"$"+GetFigure$(entRevenue)
  EndIf
  If optTribute=0 And tempApron<>6 Then Text 150,145,"$"+GetFigure$(entWages)
  If optTribute>0 And tempApron<>6 Then Color 200,100,200 : Text 150,145,"In honour of "+charName$(fedRoster(0,optTribute))
  If tempApron=6 Then Color 200,100,200 : Text 150,145,"For charity"
  Color 255,255,255
  If fedPop(1)>oldPop Then Color 0,200,0
  If fedPop(1)<oldPop Then Color 200,0,0
  Text 607,122,fedPop(1),1,1
  Color 255,255,255
  If fedRep(1)>oldRep Then Color 0,200,0
  If fedRep(1)<oldRep Then Color 200,0,0
  Text 607,137,fedRep(1),1,1
  Color 255,255,255
  Text 600,145,fedSize(1)+" wrestlers"
  If entProfit<0 Then Color 200,0,0 Else Color 0,200,0
  If optTribute=0 And tempApron<>6 Then Text 150,160,"$"+GetFigure$(entProfit)
  If optTribute>0 And tempApron<>6 Then Color 200,100,200 : Text 150,160,"In honour of "+charName$(fedRoster(0,optTribute))
  If tempApron=6 Then Color 200,100,200 : Text 150,160,"For charity"
  Color 255,255,255
  If fedMoney(1)>oldMoney Then Color 0,200,0
  If fedMoney(1)<oldMoney Or fedMoney(1)<0 Then Color 200,0,0
  Text 600,100,"$"+GetFigure$(fedMoney(1))
  ;highlighter
  If gotim=>80
   Color 255,100,0
   If foc=1 Then Rect 524,100,150,15,0
   If foc=2 Then Rect 524,115,95,15,0
   If foc=3 Then Rect 524,130,95,15,0
  EndIf
  ;options
  If gotim>80 And foc=4
   If subfoc=1 Then Color 155,0,0 Else Color 100,0,0
   Rect 340,473,120,15,1
   If subfoc=1 Then Color 255,0,0 Else Color 150,0,0
   Rect 340,473,120,15,0
   SetFont font1
   If subfoc=1 Then Color 255,150,0 Else Color 155,155,155
   Text 400,480,"SAVE & CONTINUE",1,1
   If subfoc=2 Then Color 155,0,0 Else Color 100,0,0
   Rect 340,503,120,15,1
   If subfoc=2 Then Color 255,0,0 Else Color 150,0,0
   Rect 340,503,120,15,0
   SetFont font1
   If subfoc=2 Then Color 255,150,0 Else Color 155,155,155
   Text 400,510,"SAVE & QUIT",1,1
   If optMouse=1 And MouseX()=>340 And MouseX()<460 And MouseY()=>473 And MouseY()<487 Then subfoc=1
   If optMouse=1 And MouseX()=>340 And MouseX()<460 And MouseY()=>496 And MouseY()<510 Then subfoc=2
  EndIf
  ;mouse cursor
  If optMouse=1
   If subfoc<>oldfoc Then oldfoc=subfoc : PlaySound sMenuBrowse 
   DrawImage gMouse,MouseX()+10,MouseY()+9
  EndIf
 	
  Flip	
  Screenshot()

 Wend
 FreeTimer(timer)
 PlaySound sMenuGo
 If interWeek=week And interMonth=month
  interFed=0 : interWeek=0 And interMonth=0
  For count=1 To fedSize(1)
	charWorked(fedRoster(1,count))=1
  Next
 EndIf
 If tempApron=6 Then fedMoney(0)=fedMoney(0)+entRevenue
 ;simulate other fed nights
 fedBusHist(1,TransDate(week,month))=entNightScore
 For fed=2 To 4
  entAttendance=GetAttendance(fedPop(fed)) 
  If ppv>0 Then entAttendance=entAttendance*2 : entTicket=25 Else entTicket=15
  entGate=entTicket*entAttendance
  entGate=RoundOff(entGate,10)
  entMerchandise=GetValue(fedChampWorld(fed))*GetValue(fedChampWorld(fed))
  If entMerchandise>entAttendance Then entMerchandise=entAttendance
  ;entMerchandise=Rnd(entMerchandise/2,entMerchandise)
  entRevenue=entGate+entMerchandise
  entWages=GetWages(fed)
  entProfit=entRevenue-entWages
  fedMoney(fed)=fedMoney(fed)+entProfit
  fater=Rnd(-3,GetFedValue(fed)) 
  fedPop(fed)=fedPop(fed)+fater
  fedRep(fed)=fedRep(fed)+Rnd(-3,3)
  If fedPop(fed)<1 Then fedPop(fed)=1
  If fedPop(fed)>99 Then fedPop(fed)=99
  If fedRep(fed)<1 Then fedRep(fed)=1
  If fedRep(fed)>99 Then fedRep(fed)=99
  fater=fater+4
  nightscore=fater*Rnd(60,70)
  fedBusHist(fed,TransDate(week,month))=nightscore
 Next
 SaveAllChars()
 SaveFeds()
 If subfoc=1 Then onair=1 : screen=-1
 If subfoc=2 Then onair=0 : SaveFeds() : screen=0
End Function

;////////// 41. Charts ///////////////////////////////////////////////////
Function Charts(task) ;0=compulsary, 1=reminder
 ClsColor 0,0,0
 showName$(1)=fedName$(1)
 showName$(2)=fedName$(2)
 showName$(3)=fedName$(3)
 showName$(4)=fedName$(4)
 ;progress other shows
 For count=1 To 4
  showPop(count)=fedPop(count)
 Next
 If task=0
  For count=5 To 10
   showOldPop(count)=showPop(count)
   showPop(count)=showPop(count)+Rnd(-2,3)
   If showPop(count)<1 Then showPop(count)=1
   If showPop(count)>99 Then showPop(count)=99
  Next
 EndIf
 For count=1 To 10
  If task=0 Then showOldPos(count)=showPos(count)
  showPos(count)=0
 Next
 ;find order
 For finder=1 To 10
  hi=0 : leader=0
  For count=1 To 10
   If showPop(11-count)>hi And showPos(11-count)=0 Then hi=showPop(11-count) : leader=11-count
  Next
  showPos(leader)=finder : Ranker(finder)=leader
 Next
 If task=0 Then SaveShows()
 timer=CreateTimer(frate)
 go=0 : gotim=0 : foc=1
 While go=0
  ;ffffff FRAME RATE LOOP ffffffff 
  frames=WaitTimer(timer)
  For tcount=1 To frames
	Cls
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	gotim=gotim+1
	If gotim>20 
	 If KeyDown(keyEscape) Or KeyDown(keyProceed) Or JoyDown(1) Or MouseClick(1)
	  If task=1 Then go=1
	  If task=0 
	   If gotim<300 And keytim=0 Then gotim=gotim+10 : keytim=4
	   If gotim>350 And keytim=0 Then go=1
	  EndIf
	 EndIf
	EndIf
	
	;results chime
	For count=1 To 10
	 If gotim=showTime(count) And task=0
	  PlaySound sMenuSelect
	  If Ranker(count)=1
	   PlaySound sMic
	   If count=1 And showPos(count)<showOldPos(count) Then PlaySound sCrowd(7)
	   If count<>1 And showPos(count)<showOldPos(count) Then PlaySound sCrowd(2)
	   If showPos(count)>showOldPos(count) Then PlaySound sCrowd(5)
	  EndIf
	 EndIf
	Next
	;reset rival scores
	If keytim=0 And KeyDown(14)
	 keytim=20 : PlaySound sTrash
	 ;For count=5 To 10
	  ;showPop(count)=Rnd(30,90)
	 ;Next
	 showPop(5)=80 : showOldPop(5)=80
	 showPop(6)=70 : showOldPop(6)=70
	 showPop(7)=55 : showOldPop(7)=55
	 showPop(8)=85 : showOldPop(8)=85
	 showPop(9)=75 : showOldPop(9)=75
	 showPop(10)=45 : showOldPop(10)=45
	 SaveShows()
	EndIf
	;alter TV show names
    If KeyDown(29) And KeyDown(19)
     PlaySound sTrash : keytim=10
	 ;showName$(5)="The MDickie Show"
	 ;showName$(6)="Magic League Baseball"
	 ;showName$(7)="The Big Issue"
	 ;showName$(8)="All American Football"
	 ;showName$(9)="Best Buddies"
	 ;showName$(10)="Animal Rescue"
	 showName$(5)="The Sopranos"
	 showName$(6)="ER"
	 showName$(7)="Sex & The City"
	 showName$(8)="Friends"
	 showName$(9)="The Simpsons"
	 showName$(10)="NYPD Blue"
	 SaveShows()
    EndIf
		
  Next
  ;fffff END OF FRAME RATING fffffffff

  ;DISPLAY
  TileImage gFedTile
  DrawImage gFedLogo2,400,85
  SetFont font2
  Outline("TV Ratings",400,155,150,0,0,200,200,200)
  SetFont font1
  Color 200,200,200
  ;Text 400,170,textWeek$(week)+" Week of "+textMonth$(month)+" "+year,1,1
  ;list
  y=210
  For cyc=1 To 10
   If gotim>showTime(cyc) Or task=1
    SetFont font2
    If Ranker(cyc)=1 Then Color 255,Rnd(130,230),0 Else Color 255,100,0
    Text 205,y,cyc+".",1,1
    If Ranker(cyc)=1 Then Color 255,Rnd(130,230),0 Else Color 255,255,255
    Text 235,y,showName$(Ranker(cyc)),0,1
    If Ranker(cyc)=1 Then Color 255,Rnd(130,230),0 Else Color 190,130,255
    Text 560,y,showPop(Ranker(cyc)),1,1
    SetFont font1
    differ=(showPop(Ranker(cyc))-showOldPop(Ranker(cyc)))
    If differ>0 Then Color 100,255,100 : Text 585,y,"+"+differ,1,1
    If differ<0 Then Color 255,100,100 : Text 585,y,differ,1,1
   EndIf
   y=y+35
  Next
  ;mouse cursor
  If optMouse=1
   DrawImage gMouse,MouseX()+10,MouseY()+9
  EndIf
	
  Flip	
  Screenshot()

 Wend
 FreeTimer(timer)
 PlaySound sMenuGo
 If task=1 Then screen=38
End Function

;////////// 42/46. WORLD LEADERS ///////////////////////////////////////////////////
Function WorldLeaders(task) ;(0=compulsary, 1=optional, 2=local leaders)
 ClsColor 0,0,0
 GetList(task)
 timer=CreateTimer(frate)
 go=0 : gotim=0 : foc=1 : sheet=1
 While go=0
  ;ffffff FRAME RATE LOOP ffffffff 
  frames=WaitTimer(timer)
  For tcount=1 To frames
	Cls
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	gotim=gotim+1
	If gotim>20 
	 If KeyDown(keyEscape) Or KeyDown(keyProceed) Or JoyDown(1) Then go=-1
	EndIf
	
	oldsheet=sheet
	If keytim=0 And gotim>10
	 If KeyDown(203) Or JoyXDir()=-1 Or MouseClick(2) Then sheet=sheet-1 : keytim=10 : PlaySound sMenuSelect
	 If KeyDown(205) Or JoyXDir()=1 Or MouseClick(1) Then sheet=sheet+1 : keytim=10 : PlaySound sMenuSelect
	EndIf
	If sheet<1 Then sheet=no_sheets
	If sheet>no_sheets Then sheet=1
	If sheet<>oldsheet Then GetList(task)
		
  Next
  ;fffff END OF FRAME RATING fffffffff

  ;DISPLAY
  TileImage gFedTile
  If task=2 Then DrawImage fedLogo(fed),400,85 Else DrawImage gFedLogo2,400,85
  ;DrawStats(Ranker(1),3)
  ;list
  y=210
  For cyc=1 To 10
    If task=<1
     If charFed(Ranker(cyc))=1 Then DrawImage gTV,187,y Else DrawImage gInterDay(charFed(Ranker(cyc))),187,y
    EndIf
    If Ranker(cyc)>0
     If cyc=1 
      DrawImage gBodies,187,y-20,charBody1(Ranker(cyc))-1
      DrawImage gHeads,185,y-25,charHead1(Ranker(cyc))-1
     Else
      DrawImage gHeads,187,y,charHead1(Ranker(cyc))-1
     EndIf
    EndIf
    SetFont font2
    If charFed(Ranker(cyc))=1 And task=<1 Then Color 255,Rnd(130,230),0 Else Color 255,100,0
    Text 215,y,cyc+".",1,1
    If charFed(Ranker(cyc))=1 And task=<1 Then Color 255,Rnd(130,230),0 Else Color 255,255,255
    If task=2 Then affix$="" Else affix$=" ("+fedShort(charFed(Ranker(cyc)))+")"
    If Ranker(cyc)>0 Then Text 245,y,charName$(Ranker(cyc))+affix$,0,1 Else Text 245,y,"-",0,1
    If charFed(Ranker(cyc))=1 And task=<1 Then Color 255,Rnd(130,230),0 Else Color 190,130,255
    If Ranker(cyc)>0
     If sheet=1 Then Text 565,y,charPop(Ranker(cyc)),1,1
     If sheet=2 Then Text 565,y,charEnd(Ranker(cyc)),1,1
     If sheet=3 Then Text 565,y,charStr(Ranker(cyc)),1,1
     If sheet=4 Then Text 565,y,charSkl(Ranker(cyc)),1,1
     If sheet=5 Then Text 565,y,charAgl(Ranker(cyc)),1,1
     If sheet=6 Then Text 565,y,charCharm(Ranker(cyc)),1,1
     If sheet=7 Or sheet=10 Then Text 565,y,charTough(Ranker(cyc)),1,1
     If sheet=8 Or sheet=11 Then Text 565,y,charHap(Ranker(cyc)),1,1
     If sheet=9 Or sheet=12 Then Text 565,y,charAtt(Ranker(cyc)),1,1
     If sheet=13 Or sheet=14 Then Text 565,y,"$"+GetFigure$(charSalary(Ranker(cyc))),1,1
     If sheet=15 Then Text 565,y,charContract(Ranker(cyc))+" wks",1,1
     If sheet=16 Then Text 565,y,charMatches(Ranker(cyc))+" matches",1,1
     If sheet=17 Or sheet=18 Then Text 565,y,charAge(Ranker(cyc))+" yrs",1,1
     If sheet=19 Or sheet=20 Then Text 565,y,GetValue(Ranker(cyc)),1,1
    Else
     Text 565,y,"-",1,1
    EndIf
    y=y+35
  Next
  ;headers
  SetFont font2
  If task=0 Then affix$=" of "+year Else affix$=""
  If sheet=1 Then Outline("Most Popular Wrestlers"+affix$,400,155,150,0,0,200,200,200)
  If sheet=2 Then Outline("Fittest Wrestlers"+affix$,400,155,150,0,0,200,200,200)
  If sheet=3 Then Outline("Strongest Wrestlers"+affix$,400,155,150,0,0,200,200,200)
  If sheet=4 Then Outline("Most Skillful Wrestlers"+affix$,400,155,150,0,0,200,200,200)
  If sheet=5 Then Outline("Most Agile Wrestlers"+affix$,400,155,150,0,0,200,200,200)
  If sheet=6 Then Outline("Most Charismatic Wrestlers"+affix$,400,155,150,0,0,200,200,200)
  If sheet=7 Then Outline("Toughest Wrestlers"+affix$,400,155,150,0,0,200,200,200)
  If sheet=8 Then Outline("Happiest Wrestlers"+affix$,400,155,150,0,0,200,200,200)
  If sheet=9 Then Outline("Most Honourable Wrestlers"+affix$,400,155,150,0,0,200,200,200)
  If sheet=10 Then Outline("Most Fragile Wrestlers"+affix$,400,155,150,0,0,200,200,200)
  If sheet=11 Then Outline("Unhappiest Wrestlers"+affix$,400,155,150,0,0,200,200,200)
  If sheet=12 Then Outline("Most Troublesome Wrestlers"+affix$,400,155,150,0,0,200,200,200)
  If sheet=13 Then Outline("Most Expensive Wrestlers"+affix$,400,155,150,0,0,200,200,200)
  If sheet=14 Then Outline("Cheapest Wrestlers"+affix$,400,155,150,0,0,200,200,200)
  If sheet=15 Then Outline("Most Committed Wrestlers"+affix$,400,155,150,0,0,200,200,200)
  If sheet=16 Then Outline("Hardest Working Wrestlers"+affix$,400,155,150,0,0,200,200,200)
  If sheet=17 Then Outline("Oldest Wrestlers"+affix$,400,155,150,0,0,200,200,200)
  If sheet=18 Then Outline("Youngest Wrestlers"+affix$,400,155,150,0,0,200,200,200)
  If sheet=19 Then Outline("Best Overall Wrestlers"+affix$,400,155,150,0,0,200,200,200)
  If sheet=20 Then Outline("Worst Overall Wrestlers"+affix$,400,155,150,0,0,200,200,200)
  ;inst
  SetFont font1
  Color 100,100,100
  Text 400,580,"LEFT/RIGHT=Browse categories, ENTER/ESC=Exit",1,1
  ;mouse cursor
  If optMouse=1
   DrawImage gMouse,MouseX()+10,MouseY()+9
  EndIf
	
  Flip	
  Screenshot()

 Wend
 FreeTimer(timer)
 PlaySound sMenuGo
 If task=1 Then screen=38
 If task=2 Then screen=47
End Function

;GET LIST
Function GetList(task) ;(0/1=world, 2=home)
 For count=1 To no_chars
  charSelected(count)=0
 Next
 For finder=1 To 10
  If sheet=10 Or sheet=11 Or sheet=12 Or sheet=18 Or sheet=20 Then hi=100 Else hi=-1
  If sheet=14 Then hi=50000
  leader=0
  If task=2 Then range=fedSize(fed) Else range=no_chars
  For count=1 To range
   If task=2 Then guy=fedRoster(fed,count) Else guy=count
   listme=0
   If task=<1 And charFed(guy)=>1 And charFed(guy)=<4 Then listme=1
   If task=2 Then listme=1
   If charSelected(guy)=0 And listme=1
    If sheet=1 And charPop(guy)>hi Then hi=charPop(guy) : leader=guy
    If sheet=2 And charEnd(guy)>hi Then hi=charEnd(guy) : leader=guy
    If sheet=3 And charStr(guy)>hi Then hi=charStr(guy) : leader=guy
    If sheet=4 And charSkl(guy)>hi Then hi=charSkl(guy) : leader=guy
    If sheet=5 And charAgl(guy)>hi Then hi=charAgl(guy) : leader=guy
    If sheet=6 And charCharm(guy)>hi Then hi=charCharm(guy) : leader=guy
    If sheet=7 And charTough(guy)>hi Then hi=charTough(guy) : leader=guy
    If sheet=8 And charHap(guy)>hi Then hi=charHap(guy) : leader=guy
    If sheet=9 And charAtt(guy)>hi Then hi=charAtt(guy) : leader=guy
    If sheet=10 And charTough(guy)<hi Then hi=charTough(guy) : leader=guy
    If sheet=11 And charHap(guy)<hi Then hi=charHap(guy) : leader=guy
    If sheet=12 And charAtt(guy)<hi Then hi=charAtt(guy) : leader=guy
    If sheet=13 And charSalary(guy)>hi Then hi=charSalary(guy) : leader=guy
    If sheet=14 And charSalary(guy)<hi Then hi=charSalary(guy) : leader=guy
    If sheet=15 And charContract(guy)>hi Then hi=charContract(guy) : leader=guy
    If sheet=16 And charMatches(guy)>hi Then hi=charMatches(guy) : leader=guy
    If sheet=17 And charAge(guy)>hi Then hi=charAge(guy) : leader=guy
    If sheet=18 And charAge(guy)<hi Then hi=charAge(guy) : leader=guy
    If sheet=19 And GetValue(guy)>hi Then hi=GetValue(guy) : leader=guy
    If sheet=20 And GetValue(guy)<hi Then hi=GetValue(guy) : leader=guy
   EndIf
  Next
  charSelected(leader)=finder : Ranker(finder)=leader
 Next
End Function

;////////// 48. TITLE HISTORY ///////////////////////////////////////////////////
Function TitleHistory()
 ClsColor 0,0,0
 timer=CreateTimer(frate)
 go=0 : gotim=0 : foc=1 : scroller=210 : fed=1
 While go=0
  ;ffffff FRAME RATE LOOP ffffffff 
  frames=WaitTimer(timer)
  For tcount=1 To frames
	Cls
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	gotim=gotim+1
	If gotim>20 
	 If KeyDown(keyEscape) Or KeyDown(keyProceed) Or JoyDown(1) Then go=-1
	EndIf
	
	If keytim=0 And gotim>10
	 If KeyDown(203) Or JoyXDir()=-1 Or MouseClick(2) Then fed=fed-1 : scroller=210 : keytim=10 : PlaySound sMenuSelect
	 If KeyDown(205) Or JoyXDir()=1 Or MouseClick(1) Then fed=fed+1 : scroller=210 : keytim=10 : PlaySound sMenuSelect
	 If fed<1 Then fed=4
	 If fed>4 Then fed=1
	 If fedTitleHistEntries(fed)>10 
	  If KeyDown(200) Or JoyYDir()=-1 Then scroller=scroller+5
	  If KeyDown(208) Or JoyYDir()=1 Then scroller=scroller-5
	  ;caller=MouseYSpeed()
	  ;If MouseClick(1)=1 And MouseX()>200 And MouseX()<600 Then scroller=scroller+caller
	  If scroller>210 Then scroller=210
	  If scroller<(210-(35*(fedTitleHistEntries(fed)-10))) Then scroller=(210-(35*(fedTitleHistEntries(fed)-10)))
	 EndIf
	EndIf
		
  Next
  ;fffff END OF FRAME RATING fffffffff

  ;DISPLAY
  TileImage gFedTile
  ;list
  If fedTitleHistEntries(fed)>0
   y=scroller
   For count=0 To (fedTitleHistEntries(fed)-1)
    If y>180
     cyc=fedTitleHistEntries(fed)-count
     If cyc=fedTitleHistEntries(fed) 
      DrawImage gBodies,202,y-20,charBody1(fedTitleHistChar(fed,cyc))-1
      DrawImage gHeads,200,y-25,charHead1(fedTitleHistChar(fed,cyc))-1
      DrawImage gBelt1,202,y+14
     Else
      DrawImage gHeads,202,y,charHead1(fedTitleHistChar(fed,cyc))-1
     EndIf
     SetFont font2
     Color 255,100,0
     Text 230,y,cyc+".",1,1
     Color 255,255,255
     Text 260,y,charName$(fedTitleHistChar(fed,cyc)),0,1
     SetFont font1
     Color 190,130,255
     Text 555,y,textWeek$(fedTitleHistWeek(fed,cyc))+" Week "+Left$(textMonth$(fedTitleHistMonth(fed,cyc)),3)+" "+fedTitleHistYear(fed,cyc),1,1
    EndIf
    y=y+35
   Next
  EndIf
  ;display
  DrawImage fedLogo(fed),400,85
  SetFont font2
  Outline("Title History",400,155,150,0,0,200,200,200)
  If fedTitleHistEntries(fed)=0
   Outline("No Champions Registered!",400,325,100,0,20,155,145,145)
   DrawImage gBelt1,400,340
  EndIf
  ;inst
  SetFont font1
  Color 100,100,100
  Text 400,580,"LEFT/RIGHT=Change federation, UP/DOWN=Browse entries, ENTER/ESC=Exit",1,1
  ;mouse cursor
  If optMouse=1
   DrawImage gMouse,MouseX()+10,MouseY()+9
  EndIf
	
  Flip	
  Screenshot()

 Wend
 FreeTimer(timer)
 PlaySound sMenuGo
 screen=38
End Function

;////////// 50. BUSINESS HISTORY ///////////////////////////////////////////////////
Function BusinessHistory()
 ClsColor 0,0,0
 For count=0 To 6
  fedBusHist(count,0)=fedBusHist(count,1)-50
  If fedBusHist(count,0)<0 Then fedBusHist(count,0)=0
 Next
 timer=CreateTimer(frate)
 go=0 : gotim=0 : foc=1 : sheet=1
 While go=0
  ;ffffff FRAME RATE LOOP ffffffff 
  frames=WaitTimer(timer)
  For tcount=1 To frames
	Cls
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	gotim=gotim+1
	If gotim>20 
	 If KeyDown(keyEscape) Or KeyDown(keyProceed) Or JoyDown(1) Then go=-1
	EndIf
	 
	If keytim=0 And gotim>10
	 If KeyDown(203) Or JoyXDir()=-1 Or MouseClick(2) Then sheet=sheet-1 : keytim=10 : PlaySound sMenuSelect
	 If KeyDown(205) Or JoyXDir()=1 Or MouseClick(1) Then sheet=sheet+1 : keytim=10 : PlaySound sMenuSelect
	EndIf
	If sheet<1 Then sheet=5
	If sheet>5 Then sheet=1
		
  Next
  ;fffff END OF FRAME RATING fffffffff

  ;DISPLAY
  TileImage gFedTile
  If sheet<5 Then DrawImage fedLogo(sheet),400,85 Else DrawImage gFedLogo2,400,85
  ;graph
  Color 45,60,45
  Line 125,155,125,530 : Line 124,155,124,530
  Line 124,530,725,530 : Line 124,531,725,531
  DrawImage gStar(1),70,530
  DrawImage gStar(2),70,430
  DrawImage gStar(3),70,335
  DrawImage gStar(4),70,240
  DrawImage gStar(5),70,160
  ;list
  x#=150
  For count=1 To 12
   SetFont font1
   Color 200,200,220
   Text x,543,Upper$(Left$(textMonth$(count),3)),1,1
   Color 45,60,45
   Line x+25,530,x+25,540
   x#=x#+50
  Next
  x#=125 : counter=0
  For count=1 To 48
   counter=counter+1 : x#=x#+12.5
   If counter>4 Then counter=1
   If counter=4 Then Color 160,160,170 : Line x#,155,x#,529 Else Color 60,60,70 : Line x#,155,x#,529
   If count<TransDate(week,month)
    If sheet<5
     If sheet=1 Then Color 255,210,0
     If sheet=2 Then Color 0,0,200
     If sheet=3 Then Color 0,200,0
     If sheet=4 Then Color 200,0,0
     Line x#-12.5,530-(fedBusHist(sheet,count-1)/1.6),x#,530-(fedBusHist(sheet,count)/1.6)
    EndIf
    If sheet=5
     For fed=1 To 4
      If fed=1 Then Color 255,Rnd(120,210),0
      If fed=2 Then Color 0,0,200
      If fed=3 Then Color 0,200,0
      If fed=4 Then Color 200,0,0
      Line x#-12.5,530-(fedBusHist(fed,count-1)/1.6),x#,530-(fedBusHist(fed,count)/1.6)
     Next
    EndIf
   EndIf
  Next
  ;legend
  If sheet=5
   Color 255,Rnd(120,210),0 : Line 150,45,250,45 : Line 150,44,250,44 : DrawImage gTV,200,45
   Color 0,0,200 : Line 150,90,250,90 : Line 150,89,250,89 : DrawImage gInterDay(2),200,90
   Color 0,200,0 : Line 550,45,650,45 : Line 550,44,650,44 : DrawImage gInterDay(3),600,45
   Color 200,0,0 : Line 550,90,650,90 : Line 650,89,650,89 : DrawImage gInterDay(4),600,90
  EndIf
  ;inst
  SetFont font1
  Color 100,100,100
  Text 400,580,"LEFT/RIGHT=Browse displays, ENTER/ESC=Exit",1,1
  ;mouse cursor
  If optMouse=1
   DrawImage gMouse,MouseX()+10,MouseY()+9
  EndIf
	
  Flip	
  Screenshot()

 Wend
 FreeTimer(timer)
 PlaySound sMenuGo
 screen=38;51
End Function

;TRANSLATE DATE
Function TransDate(w,m)
 value=0
 value=((m-1)*4)+w
 Return value
End Function